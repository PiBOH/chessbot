package com.piboh.chessbot.ui

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.PowerManager
import android.provider.Settings
import com.piboh.chessbot.accessibility.ChessAccessibilityService
import com.piboh.chessbot.core.MatchStatus
import com.piboh.chessbot.core.SessionBus

data class PermissionSnapshot(
    val capture: Boolean,
    val accessibility: Boolean,
    val overlay: Boolean,
    val battery: Boolean,
)

fun readPermissions(context: Context): PermissionSnapshot = PermissionSnapshot(
    capture = SessionBus.status.value != MatchStatus.IDLE,
    accessibility = ChessAccessibilityService.isEnabled(context),
    overlay = Settings.canDrawOverlays(context),
    battery = context.getSystemService(PowerManager::class.java)
        ?.isIgnoringBatteryOptimizations(context.packageName) == true,
)

/** Aggressive ROMs kill an overlay plus screen capture app as soon as memory gets tight. */
fun batteryIntent(context: Context): Intent = Intent(
    Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
    Uri.parse("package:${context.packageName}"),
)

/**
 * Pages that can enable the touch service, in order of usefulness: the ChessBOT service page, the
 * accessibility list, then the app info page where Android's "allow restricted settings" lives for
 * an app installed outside a store.
 */
fun accessibilityIntents(context: Context): List<Intent> {
    val component = ComponentName(context, ChessAccessibilityService::class.java)
    val details = Intent("android.settings.ACCESSIBILITY_DETAILS_SETTINGS")
        .putExtra(Intent.EXTRA_COMPONENT_NAME, component.flattenToString())
    return listOf(details, ChessAccessibilityService.settingsIntent(), appDetailsIntent(context))
}

fun appDetailsIntent(context: Context): Intent = Intent(
    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
    Uri.parse("package:${context.packageName}"),
)

fun overlayIntent(context: Context): Intent = Intent(
    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
    Uri.parse("package:${context.packageName}"),
)

fun assistantIntent(): Intent = Intent(Settings.ACTION_VOICE_INPUT_SETTINGS)

fun repositoryIntent(): Intent =
    Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/PiBOH/chessbot"))
