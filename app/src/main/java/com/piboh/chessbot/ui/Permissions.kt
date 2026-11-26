package com.piboh.chessbot.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import com.piboh.chessbot.accessibility.ChessAccessibilityService
import com.piboh.chessbot.core.MatchStatus
import com.piboh.chessbot.core.SessionBus

data class PermissionSnapshot(
    val capture: Boolean,
    val accessibility: Boolean,
    val overlay: Boolean,
)

fun readPermissions(context: Context): PermissionSnapshot = PermissionSnapshot(
    capture = SessionBus.status.value != MatchStatus.IDLE,
    accessibility = ChessAccessibilityService.isEnabled(context),
    overlay = Settings.canDrawOverlays(context),
)

fun accessibilityIntent(context: Context): Intent = ChessAccessibilityService.settingsIntent()

fun overlayIntent(context: Context): Intent = Intent(
    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
    Uri.parse("package:${context.packageName}"),
)

fun assistantIntent(): Intent = Intent(Settings.ACTION_VOICE_INPUT_SETTINGS)

fun repositoryIntent(): Intent =
    Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/PiBOH/chessbot"))
