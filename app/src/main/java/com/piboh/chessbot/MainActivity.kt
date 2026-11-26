package com.piboh.chessbot

import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import android.provider.Settings
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.piboh.chessbot.capture.ScreenCaptureService
import com.piboh.chessbot.core.AppGraph
import com.piboh.chessbot.core.MatchStatus
import com.piboh.chessbot.core.SessionBus
import com.piboh.chessbot.data.Settings as AppSettings
import com.piboh.chessbot.overlay.OverlayService
import com.piboh.chessbot.ui.ChessBotApp
import com.piboh.chessbot.ui.ChessBotTheme
import com.piboh.chessbot.ui.accessibilityIntents
import com.piboh.chessbot.ui.appDetailsIntent
import com.piboh.chessbot.ui.batteryIntent
import com.piboh.chessbot.ui.assistantIntent
import com.piboh.chessbot.ui.overlayIntent
import com.piboh.chessbot.ui.readPermissions
import com.piboh.chessbot.ui.repositoryIntent
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_START_MATCH = "com.piboh.chessbot.START_MATCH"
    }

    private val projectionLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            val data = result.data
            if (result.resultCode == RESULT_OK && data != null) {
                ScreenCaptureService.start(this, result.resultCode, data)
                if (Settings.canDrawOverlays(this)) {
                    OverlayService.start(this)
                } else {
                    // The floating bar drives the analysis, so the missing permission comes next.
                    open(overlayIntent(this))
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // The bar icons follow the light or dark Material theme instead of always being white.
        enableEdgeToEdge()
        setContent {
            ChessBotTheme {
                val context = LocalContext.current
                val scope = rememberCoroutineScope()
                val status by SessionBus.status.collectAsState()
                val settings by AppGraph.settings.settings.collectAsState(initial = AppSettings())
                val updateState by AppGraph.updates.state.collectAsState()
                var permissions by remember { mutableStateOf(readPermissions(context)) }
                val lifecycle = LocalLifecycleOwner.current.lifecycle
                val running = status != MatchStatus.IDLE

                DisposableEffect(lifecycle) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) {
                            permissions = readPermissions(context)
                            // Coming back from the overlay settings after a capture consent.
                            if (Settings.canDrawOverlays(context) && SessionBus.status.value != MatchStatus.IDLE) {
                                OverlayService.start(context)
                            }
                        }
                    }
                    lifecycle.addObserver(observer)
                    onDispose { lifecycle.removeObserver(observer) }
                }

                ChessBotApp(
                    permissions = permissions.copy(capture = running),
                    running = running,
                    settings = settings,
                    engineLabel = AppGraph.engine.engineLabel,
                    updateState = updateState,
                    onUpdateSettings = { updated -> scope.launch { AppGraph.settings.save(updated) } },
                    onStart = ::startMatch,
                    onStop = { OverlayService.stop(this) },
                    onEnableCapture = ::requestCapture,
                    onEnableAccessibility = { openFirst(accessibilityIntents(context)) },
                    onEnableBattery = { open(batteryIntent(context)) },
                    onOpenAppInfo = { open(appDetailsIntent(context)) },
                    onEnableOverlay = { open(overlayIntent(context)) },
                    onOpenAssistant = { open(assistantIntent()) },
                    onOpenRepository = { open(repositoryIntent()) },
                    onCheckUpdates = { AppGraph.updates.check() },
                    onDownloadUpdate = { AppGraph.updates.download(it) },
                    onInstallUpdate = { file ->
                        if (AppGraph.updates.canInstallPackages()) AppGraph.updates.install(file)
                        else AppGraph.updates.requestInstallPermission()
                    },
                )
            }
        }

        if (intent?.getBooleanExtra(EXTRA_START_MATCH, false) == true) {
            intent.removeExtra(EXTRA_START_MATCH)
            window.decorView.post { startMatch() }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra(EXTRA_START_MATCH, false)) {
            intent.removeExtra(EXTRA_START_MATCH)
            startMatch()
        }
    }

    private fun startMatch() {
        if (!Settings.canDrawOverlays(this)) {
            open(overlayIntent(this))
            return
        }
        requestCapture()
    }

    /** The system consent dialog for the screen capture permission. */
    private fun requestCapture() {
        val manager = getSystemService(MediaProjectionManager::class.java)
        projectionLauncher.launch(manager.createScreenCaptureIntent())
    }

    private fun open(intent: Intent): Boolean = runCatching { startActivity(intent) }.isSuccess

    /** A page that does not exist on this build throws SecurityException: try the next one. */
    private fun openFirst(intents: List<Intent>) {
        intents.any { open(it) }
    }
}
