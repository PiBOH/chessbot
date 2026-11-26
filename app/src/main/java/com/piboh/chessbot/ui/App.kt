package com.piboh.chessbot.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.piboh.chessbot.data.Settings
import com.piboh.chessbot.update.UpdateInfo
import com.piboh.chessbot.update.UpdateState
import java.io.File

@Composable
fun ChessBotApp(
    permissions: PermissionSnapshot,
    running: Boolean,
    settings: Settings,
    engineLabel: String,
    updateState: UpdateState,
    onUpdateSettings: (Settings) -> Unit,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onEnableCapture: () -> Unit,
    onEnableAccessibility: () -> Unit,
    onEnableOverlay: () -> Unit,
    onOpenAssistant: () -> Unit,
    onOpenRepository: () -> Unit,
    onCheckUpdates: () -> Unit,
    onDownloadUpdate: (UpdateInfo) -> Unit,
    onInstallUpdate: (File) -> Unit,
) {
    var screen by rememberSaveable { mutableStateOf(Screen.Home) }
    BackHandler(enabled = screen != Screen.Home) { screen = Screen.Home }
    val back: () -> Unit = { screen = Screen.Home }

    Box(
        Modifier
            .fillMaxSize()
            // Neutral studio backdrop: the glass panes take their light from it, not from a tint.
            .background(Brush.verticalGradient(listOf(Color(0xFF191920), Ink, Color(0xFF050507))))
            .safeDrawingPadding(),
    ) {
        Crossfade(targetState = screen, animationSpec = tween(180), label = "screen") { target ->
            when (target) {
                Screen.Home -> HomeScreen(
                    permissions = permissions,
                    running = running,
                    onStart = onStart,
                    onStop = onStop,
                    onNavigate = { screen = it },
                    onEnableCapture = onEnableCapture,
                    onEnableAccessibility = onEnableAccessibility,
                    onEnableOverlay = onEnableOverlay,
                )

                Screen.Overlay -> OverlaySettingsScreen(settings, onUpdateSettings, back)
                Screen.Engine -> EngineScreen(settings, onUpdateSettings, back)
                Screen.Game -> GameSettingsScreen(
                    settings = settings,
                    engineLabel = engineLabel,
                    permissions = permissions,
                    onUpdate = onUpdateSettings,
                    onEnableAccessibility = onEnableAccessibility,
                    onEnableOverlay = onEnableOverlay,
                    onBack = back,
                )

                Screen.Activation -> ActivationScreen(onOpenAssistant, back)
                Screen.Language -> LanguageScreen(back)
                Screen.About -> AboutScreen(onOpenRepository, onOpenLicense = { screen = Screen.License }, back)
                Screen.License -> LicenseScreen(back)
                Screen.Updates -> UpdatesScreen(updateState, onCheckUpdates, onDownloadUpdate, onInstallUpdate, back)
            }
        }
    }
}
