package com.piboh.chessbot.core

import com.piboh.chessbot.engine.chess.BLACK
import com.piboh.chessbot.engine.chess.Position
import com.piboh.chessbot.engine.chess.WHITE

/**
 * Whose turn it is, read from the board alone.
 *
 * A new board is accepted only when a legal move of the previous one produces it, so a piece caught
 * mid-drag or a misread square cannot hand the move to the wrong side.
 */
object MoveLink {

    fun placementOf(fen: String): String = fen.substringBefore(' ').trim()

    /** Side that played the move leading to [placement], or null when no legal move explains it. */
    fun movedSide(previousFen: String?, placement: String): Int? {
        if (previousFen == null) return null
        val previous = Position.fromFen(previousFen) ?: return null
        val side = if (previous.whiteToMove) WHITE else BLACK
        for (move in previous.legalMoves()) {
            if (placementOf(previous.after(move).fen()) == placement) return side
        }
        return null
    }

    /**
     * Side to move on the first board of a session: White on the standard start position, otherwise
     * the player, who started the match expecting help on their own turn.
     */
    fun initialWhiteToMove(placement: String, playerColor: Int): Boolean =
        if (placement == placementOf(Position.START.fen())) true else playerColor == WHITE
}
