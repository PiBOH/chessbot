package com.piboh.chessbot.accessibility

/** Small entry point so vision and overlay code never hold a service reference. */
object MoveGestureDriver {
    fun isReady(): Boolean = ChessAccessibilityService.instance != null

    fun play(fromX: Float, fromY: Float, toX: Float, toY: Float): Boolean {
        val service = ChessAccessibilityService.instance ?: return false
        val dispatched = runCatching { service.playMove(fromX, fromY, toX, toY) { } }.getOrDefault(false)
        if (dispatched) return true
        return runCatching { service.tapMove(fromX, fromY, toX, toY) { } }.getOrDefault(false)
    }
}
