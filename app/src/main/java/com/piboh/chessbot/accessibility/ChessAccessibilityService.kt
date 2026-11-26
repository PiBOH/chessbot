package com.piboh.chessbot.accessibility

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.accessibilityservice.GestureDescription
import android.view.accessibility.AccessibilityManager
import android.content.ComponentName
import android.content.Context
import android.graphics.Path
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent

class ChessAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        if (instance === this) instance = null
        super.onDestroy()
    }

    fun playMove(fromX: Float, fromY: Float, toX: Float, toY: Float, onResult: (Boolean) -> Unit): Boolean {
        val path = Path().apply {
            moveTo(fromX, fromY)
            lineTo(toX, toY)
        }
        val drag = GestureDescription.StrokeDescription(path, 0, 280)
        return dispatchGesture(
            GestureDescription.Builder().addStroke(drag).build(),
            callback(onResult),
            null,
        )
    }

    /** Falls back to tap-source, tap-target for boards that ignore slow drags. */
    fun tapMove(fromX: Float, fromY: Float, toX: Float, toY: Float, onResult: (Boolean) -> Unit): Boolean {
        val first = GestureDescription.StrokeDescription(Path().apply { moveTo(fromX, fromY) }, 0, 60)
        val second = GestureDescription.StrokeDescription(Path().apply { moveTo(toX, toY) }, 380, 60)
        return dispatchGesture(
            GestureDescription.Builder().addStroke(first).addStroke(second).build(),
            callback(onResult),
            null,
        )
    }

    private fun callback(onResult: (Boolean) -> Unit) = object : GestureResultCallback() {
        override fun onCompleted(gestureDescription: GestureDescription?) = onResult(true)
        override fun onCancelled(gestureDescription: GestureDescription?) = onResult(false)
    }

    companion object {
        @Volatile
        var instance: ChessAccessibilityService? = null
            private set

        /**
         * Asks the accessibility manager instead of reading the secure setting: some ROMs strip that
         * value for apps that installed themselves, which made the status read "missing" while the
         * service was actually enabled.
         */
        fun isEnabled(context: Context): Boolean {
            val manager = context.getSystemService(AccessibilityManager::class.java) ?: return false
            val expected = ComponentName(context, ChessAccessibilityService::class.java)
            return manager.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
                .any { service ->
                    val info = service.resolveInfo?.serviceInfo ?: return@any false
                    ComponentName(info.packageName, info.name) == expected
                }
        }

        fun settingsIntent(): android.content.Intent =
            android.content.Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
    }
}
