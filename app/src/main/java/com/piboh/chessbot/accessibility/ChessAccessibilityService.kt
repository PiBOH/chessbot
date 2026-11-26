package com.piboh.chessbot.accessibility

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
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

        fun isEnabled(context: Context): Boolean {
            val expected = ComponentName(context, ChessAccessibilityService::class.java).flattenToString()
            val enabled = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
            ).orEmpty()
            return enabled.split(':').any { it.equals(expected, ignoreCase = true) }
        }

        fun settingsIntent(): android.content.Intent =
            android.content.Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
    }
}
