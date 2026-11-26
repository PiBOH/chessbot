package com.piboh.chessbot.ui

import android.content.ComponentName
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

/**
 * The ChessBOT service page, where the toggle is, instead of the long system list the user has to
 * search through. The action is system API: fall back to the list when no Settings app handles it.
 */
fun accessibilityIntent(context: Context): Intent {
    val component = ComponentName(context, ChessAccessibilityService::class.java)
    val details = Intent("android.settings.ACCESSIBILITY_DETAILS_SETTINGS")
        .putExtra(Intent.EXTRA_COMPONENT_NAME, component.flattenToString())
    return if (details.resolveActivity(context.packageManager) != null) details
    else ChessAccessibilityService.settingsIntent()
}

fun overlayIntent(context: Context): Intent = Intent(
    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
    Uri.parse("package:${context.packageName}"),
)

fun assistantIntent(): Intent = Intent(Settings.ACTION_VOICE_INPUT_SETTINGS)

fun repositoryIntent(): Intent =
    Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/PiBOH/chessbot"))
