package com.piboh.chessbot.vision

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class BoardGridDetectorTest {

    @Test
    fun findsBoardAwayFromTheCentre() {
        val grid = BoardGridDetector.detect(board(480, 800, left = 40, top = 260, cell = 40))
        assertNotNull(grid)
        assertEquals(40f, grid!!.left, 2.5f)
        assertEquals(260f, grid.top, 2.5f)
        assertEquals(40f, grid.cellX, 1.5f)
        assertEquals(40f, grid.cellY, 1.5f)
    }

    @Test
    fun findsSmallBoardNearTheRightEdge() {
        val grid = BoardGridDetector.detect(board(360, 300, left = 140, top = 20, cell = 25))
        assertNotNull(grid)
        assertEquals(140f, grid!!.left, 2.5f)
        assertEquals(20f, grid.top, 2.5f)
        assertEquals(25f, grid.cellX, 1.5f)
    }

    @Test
    fun rejectsPlainImage() {
        assertNull(BoardGridDetector.detect(GrayImage(200, 200, IntArray(40_000) { 120 })))
    }

    /** Checkerboard on a flat background: every square boundary is a contour. */
    private fun board(width: Int, height: Int, left: Int, top: Int, cell: Int): GrayImage {
        val luma = IntArray(width * height) { 100 }
        for (row in 0 until 8) {
            for (col in 0 until 8) {
                val value = if ((row + col) % 2 == 0) 230 else 60
                for (y in top + row * cell until top + (row + 1) * cell) {
                    for (x in left + col * cell until left + (col + 1) * cell) {
                        if (y in 0 until height && x in 0 until width) luma[y * width + x] = value
                    }
                }
            }
        }
        return GrayImage(width, height, luma)
    }
}
