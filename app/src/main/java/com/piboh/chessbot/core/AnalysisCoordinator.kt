package com.piboh.chessbot.core

import android.content.Context
import android.graphics.Bitmap
import android.os.SystemClock
import com.piboh.chessbot.accessibility.MoveGestureDriver
import com.piboh.chessbot.data.Settings
import com.piboh.chessbot.engine.EngineThought
import com.piboh.chessbot.engine.chess.BLACK
import com.piboh.chessbot.engine.chess.Move
import com.piboh.chessbot.engine.chess.WHITE
import com.piboh.chessbot.vision.BoardRecognizer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * frame → board → FEN → engine → gesture/hint.
 *
 * shortcut: the first recognised position is assumed to be White to move; afterwards the side flips
 * whenever the board changes. Castling rights are unknown (always "-" in the generated FEN).
 */
class AnalysisCoordinator(private val context: Context) {
    private val recognizer = BoardRecognizer()
    private var candidateKey: String? = null
    private var hits = 0
    private var analysedKey: String? = null
    private var whiteToMove = true
    private var job: Job? = null

    fun start(scope: CoroutineScope) {
        if (job != null) return
        val settings = AppGraph.settings.settings.stateIn(scope, SharingStarted.Eagerly, Settings())
        job = scope.launch {
            SessionBus.frames.collect { frame ->
                runCatching { handle(frame, settings.value) }
            }
        }
    }

    fun stop() {
        job?.cancel()
        job = null
    }

    private suspend fun handle(frame: Bitmap, settings: Settings) {
        val flipped = settings.playerColor == BLACK
        val recognized = withContext(Dispatchers.Default) {
            recognizer.recognize(frame, flipped, whiteToMove)
        } ?: return

        val key = recognized.fen.substringBefore(" w ").substringBefore(" b ").trim()
        if (key != candidateKey) {
            candidateKey = key
            hits = 1
            return
        }
        if (hits < 2) {
            hits++
            return
        }
        if (key == analysedKey) return

        if (analysedKey != null) whiteToMove = !whiteToMove
        analysedKey = key

        val fen = fenWithTurn(recognized.fen, whiteToMove)
        SessionBus.fen.value = fen
        SessionBus.board.value = recognized.geometry

        val ourTurn = whiteToMove == (settings.playerColor == WHITE)
        SessionBus.ourTurn.value = ourTurn
        if (!ourTurn) {
            SessionBus.hint.value = null
            SessionBus.thought.value = EngineThought(engineName = AppGraph.engine.engineLabel)
            return
        }

        SessionBus.status.value = MatchStatus.ANALYSING
        SessionBus.thought.value = EngineThought(engineName = AppGraph.engine.engineLabel, thinking = true)
        val thought = AppGraph.engine.analyse(fen, settings.depth)
        SessionBus.thought.value = thought
        SessionBus.status.value = MatchStatus.CAPTURING

        val move = thought.bestMove?.let { Move.fromUci(it) } ?: return
        if (move.from !in 0..63 || move.to !in 0..63) return

        SessionBus.hint.value = if (settings.showArrow) Hint(move.from, move.to) else null
        if (!settings.autoMove) return

        val geometry = recognized.geometry
        MoveGestureDriver.play(
            geometry.centerX(move.from),
            geometry.centerY(move.from),
            geometry.centerX(move.to),
            geometry.centerY(move.to),
        )
    }

    private fun fenWithTurn(fen: String, white: Boolean): String {
        val parts = fen.split(" ")
        if (parts.size < 2) return fen
        return parts.toMutableList().apply { this[1] = if (white) "w" else "b" }.joinToString(" ")
    }
}

/** 1300 ms debounce for the assistant long-press. */
object ActivationGate {
    private const val DEBOUNCE_MS = 1_300L
    private var lastShown = 0L

    @Synchronized
    fun allow(): Boolean {
        val now = SystemClock.elapsedRealtime()
        if (now - lastShown < DEBOUNCE_MS) return false
        lastShown = now
        return true
    }
}
