package com.piboh.chessbot.core

import com.piboh.chessbot.engine.EngineThought
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import android.graphics.Bitmap

enum class MatchStatus { IDLE, CAPTURING, ANALYSING }

/** Board grid in screen pixels, so the arrow layer can map squares to the screen. */
data class BoardGeometry(val left: Int, val top: Int, val size: Float, val flipped: Boolean) {
    fun centerX(square: Int): Float {
        val file = square % 8
        val rank = square / 8
        return left + (if (flipped) 7 - file else file) * cell + cell / 2
    }

    fun centerY(square: Int): Float {
        val file = square % 8
        val rank = square / 8
        return top + (if (flipped) rank else 7 - rank) * cell + cell / 2
    }

    val cell: Float get() = size / 8f
}

/** A suggested move in board coordinates (0 = a1). */
data class Hint(val from: Int, val to: Int)

/** The only coupling between services. No service references another service directly. */
object SessionBus {
    val frames = MutableSharedFlow<Bitmap>(extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)
    val thought = MutableStateFlow(EngineThought())
    val status = MutableStateFlow(MatchStatus.IDLE)
    val ourTurn = MutableStateFlow(false)
    val board = MutableStateFlow<BoardGeometry?>(null)
    val hint = MutableStateFlow<Hint?>(null)
    val fen = MutableStateFlow("")

    fun reset() {
        thought.value = EngineThought()
        status.value = MatchStatus.IDLE
        ourTurn.value = false
        hint.value = null
        fen.value = ""
        board.value = null
    }
}
