package com.piboh.chessbot.core

import android.content.Context
import android.graphics.Bitmap
import android.os.SystemClock
import android.util.Log
import com.piboh.chessbot.accessibility.MoveGestureDriver
import com.piboh.chessbot.data.Settings
import com.piboh.chessbot.engine.EngineConfig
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
 * The side to move follows the legal move that connects two boards (see [MoveLink]), so transition
 * frames and misreads cannot flip the turn. Castling rights and en passant are unknown (always "-").
 */
class AnalysisCoordinator(private val context: Context) {
    private val recognizer = BoardRecognizer()
    private var candidateKey: String? = null
    private var hits = 0
    private var lastKey: String? = null
    private var lastFen: String? = null
    private var sideToMove = true
    private var playerColor: Int? = null
    private var pendingMove: Move? = null
    private var attempts = 0
    private var lastPlayAt = 0L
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
        if (playerColor != settings.playerColor) {
            playerColor = settings.playerColor
            candidateKey = null
            hits = 0
            lastKey = null
            lastFen = null
            pendingMove = null
            SessionBus.hint.value = null
        }

        val recognized = withContext(Dispatchers.Default) {
            recognizer.recognize(frame, settings.playerColor == BLACK, sideToMove)
        }
        if (recognized == null) {
            Log.d(TAG, "no board in ${frame.width}x${frame.height}")
            return
        }
        Log.d(TAG, "board ${recognized.fen} flipped=${recognized.geometry.flipped} conf=${recognized.confidence}")
        // The pieces at the bottom of the screen are the player's, whatever the setting says.
        val playerIsWhite = !recognized.geometry.flipped

        val key = MoveLink.placementOf(recognized.fen)
        if (key == lastKey) {
            retryDroppedMove(settings)
            return
        }

        val mover = MoveLink.movedSide(lastFen, key)
        if (key != candidateKey) {
            candidateKey = key
            hits = 1
            // The old arrow is captured by MediaProjection, so it goes away as soon as the board moves.
            SessionBus.hint.value = null
            return
        }
        hits++
        if (mover == null && lastFen != null) {
            // Usually a piece caught mid-drag: wait much longer before accepting an unreachable board.
            if (hits < UNLINKED_HITS) return
        } else if (hits < LINKED_HITS) {
            return
        }

        sideToMove = when {
            mover != null -> mover != WHITE
            lastFen == null -> MoveLink.initialWhiteToMove(key, if (playerIsWhite) WHITE else BLACK)
            else -> !sideToMove
        }
        lastKey = key
        val fen = fenWithTurn(recognized.fen, sideToMove)
        lastFen = fen
        SessionBus.fen.value = fen
        SessionBus.board.value = recognized.geometry

        val ourTurn = sideToMove == playerIsWhite
        Log.d(TAG, "turn=${if (sideToMove) "w" else "b"} playerIsWhite=$playerIsWhite ourTurn=$ourTurn")
        SessionBus.ourTurn.value = ourTurn
        pendingMove = null
        if (!ourTurn) {
            SessionBus.hint.value = null
            SessionBus.thought.value = EngineThought(engineName = AppGraph.engine.engineLabel)
            SessionBus.status.value = MatchStatus.CAPTURING
            return
        }

        SessionBus.status.value = MatchStatus.ANALYSING
        SessionBus.thought.value = EngineThought(engineName = AppGraph.engine.engineLabel, thinking = true)
        val config = EngineConfig(settings.engineMode, settings.apiUrl, settings.apiModel, settings.apiKey)
        val thought = withContext(Dispatchers.Default) { AppGraph.engine.analyse(fen, settings.depth, config) }
        Log.d(TAG, "move=${thought.bestMove} from=${thought.engineName} depth=${thought.depth}")
        SessionBus.thought.value = thought
        SessionBus.status.value = MatchStatus.CAPTURING

        val move = thought.bestMove?.let { Move.fromUci(it) } ?: return
        if (move.from !in 0..63 || move.to !in 0..63) return

        SessionBus.hint.value = if (settings.showArrow) Hint(move.from, move.to) else null
        if (!settings.autoMove) return

        pendingMove = move
        attempts = 1
        lastPlayAt = SystemClock.elapsedRealtime()
        play(move, recognized.geometry)
    }

    /** A drag the board ignored is replayed once or twice before the hint stays on screen. */
    private fun retryDroppedMove(settings: Settings) {
        val move = pendingMove ?: return
        if (!settings.autoMove || !SessionBus.ourTurn.value || attempts >= MAX_ATTEMPTS) return
        val geometry = SessionBus.board.value ?: return
        if (SystemClock.elapsedRealtime() - lastPlayAt < RETRY_MS) return
        attempts++
        lastPlayAt = SystemClock.elapsedRealtime()
        play(move, geometry)
    }

    private fun play(move: Move, geometry: BoardGeometry) {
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

    private companion object {
        const val TAG = "ChessBOT"
        const val LINKED_HITS = 3
        const val UNLINKED_HITS = 6
        const val RETRY_MS = 2_500L
        const val MAX_ATTEMPTS = 2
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
