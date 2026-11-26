package com.piboh.chessbot.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.core.content.FileProvider
import com.piboh.chessbot.BuildConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class UpdateInfo(val version: String, val notes: String, val apkUrl: String, val size: Long)

sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data object UpToDate : UpdateState
    data class Available(val info: UpdateInfo) : UpdateState
    data class Downloading(val percent: Int) : UpdateState
    data class Ready(val apk: File) : UpdateState
    data object Failed : UpdateState
}

/** The only network call in the app: the official GitHub repository releases. */
class UpdateManager(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    val state = MutableStateFlow<UpdateState>(UpdateState.Idle)

    fun check() {
        if (state.value is UpdateState.Checking || state.value is UpdateState.Downloading) return
        state.value = UpdateState.Checking
        scope.launch {
            val result = runCatching { fetchLatest() }
            state.value = result.fold(
                onSuccess = { info -> if (info == null) UpdateState.UpToDate else UpdateState.Available(info) },
                onFailure = { UpdateState.Failed },
            )
        }
    }

    fun download(info: UpdateInfo) {
        if (state.value is UpdateState.Downloading) return
        scope.launch {
            state.value = UpdateState.Downloading(0)
            val result = runCatching {
                val directory = File(context.cacheDir, "updates").apply { mkdirs() }
                val target = File(directory, "ChessBOT-${info.version}.apk")
                val connection = open(info.apkUrl)
                connection.inputStream.use { input ->
                    target.outputStream().use { output ->
                        val buffer = ByteArray(64 * 1024)
                        var total = 0L
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            output.write(buffer, 0, read)
                            total += read
                            if (info.size > 0) {
                                state.value = UpdateState.Downloading((total * 100 / info.size).toInt().coerceIn(0, 100))
                            }
                        }
                    }
                }
                target
            }
            state.value = result.fold({ UpdateState.Ready(it) }, { UpdateState.Failed })
        }
    }

    fun install(apk: File) {
        val uri: Uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apk)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun canInstallPackages(): Boolean = context.packageManager.canRequestPackageInstalls()

    fun requestInstallPermission() {
        val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES)
            .setData(Uri.parse("package:${context.packageName}"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }

    /**
     * The releases list, not `/releases/latest`: that endpoint skips prereleases, which is every
     * build this repository publishes today.
     */
    private fun fetchLatest(): UpdateInfo? {
        val connection = open("https://api.github.com/repos/PiBOH/chessbot/releases?per_page=20")
        val body = connection.inputStream.bufferedReader().use { it.readText() }
        val releases = JSONArray(body)
        for (index in 0 until releases.length()) {
            val json = releases.getJSONObject(index)
            if (json.optBoolean("draft")) continue
            val version = json.optString("tag_name").removePrefix("v")
            if (version.isEmpty() || !isNewer(version, BuildConfig.VERSION_NAME)) continue
            val asset = apkAsset(json.optJSONArray("assets")) ?: continue
            return UpdateInfo(
                version = version,
                notes = json.optString("body"),
                apkUrl = asset.optString("browser_download_url"),
                size = asset.optLong("size"),
            )
        }
        return null
    }

    /** The signed asset when the release has one, the debug fallback otherwise. */
    private fun apkAsset(assets: JSONArray?): JSONObject? {
        if (assets == null) return null
        var fallback: JSONObject? = null
        for (index in 0 until assets.length()) {
            val asset = assets.getJSONObject(index)
            val name = asset.optString("name")
            if (!name.endsWith(".apk", ignoreCase = true)) continue
            if (!name.contains("debug", ignoreCase = true)) return asset
            if (fallback == null) fallback = asset
        }
        return fallback
    }

    private fun open(url: String): HttpURLConnection =
        (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 10_000
            readTimeout = 20_000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "ChessBOT")
        }

    companion object {
        fun isNewer(candidate: String, current: String): Boolean {
            val left = numbers(candidate)
            val right = numbers(current)
            for (index in 0 until maxOf(left.size, right.size)) {
                val a = left.getOrElse(index) { 0 }
                val b = right.getOrElse(index) { 0 }
                if (a != b) return a > b
            }
            // Same core: stable > rc > beta > nightly.
            return channel(candidate) > channel(current)
        }

        private fun numbers(version: String): List<Int> =
            version.substringBefore('-').split(".").map { it.toIntOrNull() ?: 0 }

        private fun channel(version: String): Int = when {
            !version.contains('-') -> 4
            version.substringAfter('-').startsWith("rc") -> 3
            version.substringAfter('-').startsWith("beta") -> 2
            else -> 1
        }
    }
}
