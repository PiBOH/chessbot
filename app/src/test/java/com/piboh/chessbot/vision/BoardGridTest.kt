package com.piboh.chessbot.vision

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BoardGridTest {

    /** A 8x8 checkerboard with [cell] pixel squares, starting at ([left], [top]). */
    private fun board(
        width: Int,
        height: Int,
        left: Int,
        top: Int,
        cell: Int,
    ): GrayImage {
        val luma = IntArray(width * height) { 30 }
        for (row in 0..7) {
            for (col in 0..7) {
                val value = if ((row + col) % 2 == 0) 235 else 110
                for (y in 0 until cell) {
                    for (x in 0 until cell) {
                        val px = left + col * cell + x
                        val py = top + row * cell + y
                        if (px in 0 until width && py in 0 until height) luma[py * width + px] = value
                    }
                }
            }
        }
        return GrayImage(width, height, luma)
    }

    @Test
    fun findsBoardThatFillsTheScreen() {
        // The outer grid lines sit on the image border, where there is no colour step to detect.
        val image = board(width = 480, height = 480, left = 0, top = 0, cell = 60)
        val grid = BoardGridDetector.detect(image)
        assertNotNull("a board touching every edge must still be found", grid)
        assertEquals(0f, grid!!.left, 2f)
        assertEquals(0f, grid.top, 2f)
        assertEquals(60f, grid.cellX, 3f)
    }

    @Test
    fun findsBoardTouchingTheSidesOnly() {
        // chess.com fills the width and leaves toolbars above and below.
        val image = board(width = 480, height = 900, left = 0, top = 210, cell = 60)
        val grid = BoardGridDetector.detect(image)
        assertNotNull(grid)
        assertEquals(0f, grid!!.left, 2f)
        assertEquals(210f, grid.top, 4f)
        assertEquals(60f, grid.cellY, 3f)
    }

    @Test
    fun ignoresAnImageWithoutABoard() {
        val image = GrayImage(300, 300, IntArray(300 * 300) { 128 })
        assertTrue(BoardGridDetector.detect(image) == null)
    }
}
