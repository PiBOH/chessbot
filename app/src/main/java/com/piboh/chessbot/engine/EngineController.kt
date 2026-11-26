package com.piboh.chessbot.engine

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

class EngineController(private val context: Context) {
    private val mutex = Mutex()
    private var uci: ChessEngine? = null
    private var uciPath: String? = null

    /** A binary shipped in jniLibs (installed by the package manager) or downloaded into app storage. */
    fun localBinary(): File? = listOf(
        File(context.applicationInfo.nativeLibraryDir, "libstockfish.so"),
        File(context.filesDir, "engine/stockfish"),
    ).firstOrNull { it.isFile && it.canExecute() }

    val engineLabel: String get() = if (localBinary() != null) "uci" else FallbackEngine.name

    /** Answers only if the selected engine really replied; a silent fallback would hide the failure. */
    suspend fun probe(config: EngineConfig): EngineThought? = mutex.withLock {
        when (config.mode) {
            EngineConfig.MODE_API -> ApiEngine.analyse(TEST_FEN, config)
            EngineConfig.MODE_UCI -> localBinary()?.let { binary ->
                runCatching { engineFor(binary).analyse(TEST_FEN, 8) }.getOrNull()
            }

            else -> FallbackEngine.analyse(TEST_FEN, 6)
        }
    }

    suspend fun analyse(fen: String, depth: Int, config: EngineConfig): EngineThought = mutex.withLock {
        if (config.mode == EngineConfig.MODE_API) {
            ApiEngine.analyse(fen, config)?.let { return@withLock it }
        }
        val binary = if (config.mode == EngineConfig.MODE_BUILTIN) null else localBinary()
        val fromUci = binary?.let { runCatching { engineFor(it).analyse(fen, depth) }.getOrNull() }
        fromUci ?: FallbackEngine.analyse(fen, depth)
    }

    /** Downloads a UCI binary for Android and makes it executable; returns false on any failure. */
    suspend fun downloadBinary(url: String): Boolean = withContext(Dispatchers.IO) {
        if (url.isBlank()) return@withContext false
        runCatching {
            val target = File(context.filesDir, "engine/stockfish")
            target.parentFile?.mkdirs()
            val connection = (URL(url).openConnection() as HttpURLConnection).apply {
                connectTimeout = 15_000
                readTimeout = 60_000
                instanceFollowRedirects = true
                setRequestProperty("Accept", "application/octet-stream")
            }
            connection.inputStream.use { input -> target.outputStream().use { input.copyTo(it) } }
            target.setExecutable(true)
            target.isFile && target.length() > 0 && target.canExecute()
        }.getOrDefault(false)
    }

    private fun engineFor(binary: File): ChessEngine {
        val cached = uci
        if (cached != null && uciPath == binary.absolutePath) return cached
        cached?.close()
        return UciEngine(binary).also {
            uci = it
            uciPath = binary.absolutePath
        }
    }

    fun close() {
        uci?.close()
        uci = null
        uciPath = null
    }

    private companion object {
        const val TEST_FEN = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"
    }
}
