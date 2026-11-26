package com.piboh.chessbot.engine

import com.piboh.chessbot.engine.chess.MATE
import com.piboh.chessbot.engine.chess.Position
import com.piboh.chessbot.engine.chess.Searcher
import java.io.Closeable

/** What the overlay bar shows. Everything here is produced on the device. */
data class EngineThought(
    val evalCp: Int = 0,
    val mateIn: Int? = null,
    val depth: Int = 0,
    val bestMove: String? = null,
    val pv: String = "",
    val engineName: String = "",
    val thinking: Boolean = false,
) {
    /** Centipawns from White's point of view, so the bar reads the same regardless of the mover. */
    val whiteEval: Int get() = if (mateIn != null) (if (mateIn > 0) MATE else -MATE) / 100 else evalCp

    val evalLabel: String
        get() = when {
            mateIn != null && mateIn > 0 -> "M$mateIn"
            mateIn != null -> "-M${-mateIn}"
            else -> "%+.1f".format(evalCp / 100.0)
        }
}

interface ChessEngine : Closeable {
    val name: String

    suspend fun analyse(fen: String, depth: Int): EngineThought
}

/** Always available, pure Kotlin, bounded by depth so it never blocks the UI for long. */
object FallbackEngine : ChessEngine {
    override val name = "built-in"
    private const val MAX_DEPTH = 4

    override suspend fun analyse(fen: String, depth: Int): EngineThought {
        val position = Position.fromFen(fen) ?: return EngineThought(engineName = name)
        val result = Searcher.search(position, depth.coerceIn(1, MAX_DEPTH), timeBudgetMs = 900)
        val signed = if (position.whiteToMove) result.evalCp else -result.evalCp
        return EngineThought(
            evalCp = signed,
            mateIn = if (kotlin.math.abs(result.evalCp) >= MATE - 100) {
                val moves = (MATE - kotlin.math.abs(result.evalCp)) / 2
                if (result.evalCp > 0) moves else -moves
            } else null,
            depth = result.depth,
            bestMove = result.bestMove?.toUci(),
            pv = result.bestMove?.toUci().orEmpty(),
            engineName = name,
        )
    }

    override fun close() = Unit
}
