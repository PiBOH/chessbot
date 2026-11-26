package com.piboh.chessbot.core

import com.piboh.chessbot.engine.chess.BLACK
import com.piboh.chessbot.engine.chess.WHITE
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MoveLinkTest {

    private val start = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"
    private val afterE4 = "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1"

    @Test
    fun whiteMoveIsLinked() {
        assertEquals(WHITE, MoveLink.movedSide(start, "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR"))
    }

    @Test
    fun blackMoveIsLinked() {
        assertEquals(
            BLACK,
            MoveLink.movedSide(afterE4, "rnbqkbnr/pppp1ppp/8/4p3/4P3/8/PPPP1PPP/RNBQKBNR"),
        )
    }

    @Test
    fun unrelatedBoardIsNotLinked() {
        assertNull(MoveLink.movedSide(start, "3qk3/8/8/8/4P3/8/8/R3K3"))
    }

    @Test
    fun firstBoardUsesStartOrPlayer() {
        assertTrue(MoveLink.initialWhiteToMove(MoveLink.placementOf(start), BLACK))
        assertFalse(MoveLink.initialWhiteToMove("3qk3/8/8/8/4P3/8/8/R3K3", BLACK))
        assertTrue(MoveLink.initialWhiteToMove("3qk3/8/8/8/4P3/8/8/R3K3", WHITE))
    }
}
