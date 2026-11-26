package com.piboh.chessbot.engine.chess

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChessTest {

    @Test
    fun startPositionFenRoundTrips() {
        val fen = Position.START.fen()
        assertEquals("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1", fen)
        assertEquals(fen, Position.fromFen(fen)?.fen())
    }

    @Test
    fun startPositionHasTwentyLegalMoves() {
        assertEquals(20, Position.START.legalMoves().size)
        assertTrue(Position.START.legalMoves().any { it.toUci() == "e2e4" })
    }

    @Test
    fun rejectsBoardWithoutTwoKings() {
        assertEquals(null, Position.fromFen("8/8/8/8/8/8/8/8 w - - 0 1"))
        assertEquals(null, Position.fromFen("not a fen"))
    }

    @Test
    fun castlingIsGeneratedWhenAvailable() {
        val position = Position.fromFen("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1") ?: return
        val moves = position.legalMoves().map { it.toUci() }
        assertTrue(moves.contains("e1g1"))
        assertTrue(moves.contains("e1c1"))
    }

    @Test
    fun castlingIsNotGeneratedThroughCheck() {
        val position = Position.fromFen("4r3/8/8/8/8/8/8/R3K2R w KQ - 0 1") ?: return
        assertTrue(position.legalMoves().none { it.toUci() == "e1g1" })
    }

    @Test
    fun searchFindsBackRankMate() {
        val position = Position.fromFen("6k1/5ppp/8/8/8/8/5PPP/R5K1 w - - 0 1")
        assertNotNull(position)
        val result = Searcher.search(position!!, 3, 2_000)
        assertEquals("a1a8", result.bestMove?.toUci())
        assertTrue(result.evalCp > MATE - 100)
    }

    @Test
    fun enPassantCaptureRemovesPawn() {
        val position = Position.fromFen("4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 1") ?: return
        val move = position.legalMoves().firstOrNull { it.toUci() == "e5d6" }
        assertNotNull(move)
        val after = position.after(move!!)
        assertEquals(null, after.typeAt(35))
        assertEquals(PieceType.PAWN, after.typeAt(43))
    }
}
