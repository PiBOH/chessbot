package com.piboh.chessbot.pipeline

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.piboh.chessbot.core.AnalysisCoordinator
import com.piboh.chessbot.core.SessionBus
import com.piboh.chessbot.engine.chess.Position
import com.piboh.chessbot.vision.BoardRecognizer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Capture → recognition → move on a rendered board that is deliberately not centred, so the contour
 * detector, the FEN builder and the engine are exercised together.
 */
@RunWith(AndroidJUnit4::class)
class BoardPipelineTest {

    private val fen = "3qk3/8/8/8/4P3/8/8/R3K3 w - - 0 1"

    @Test
    fun captureRecognitionAndMoveStayOnDevice() = runBlocking {
        val frame = TestBoard.render(fen, width = 1080, height = 1920, left = 120, top = 380, cell = 90)
        SessionBus.reset()
        val coordinator = AnalysisCoordinator(ApplicationProvider.getApplicationContext())
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        coordinator.start(scope)
        try {
            val deadline = System.currentTimeMillis() + 20_000
            while (SessionBus.fen.value.isBlank() && System.currentTimeMillis() < deadline) {
                SessionBus.frames.emit(frame)
                delay(120)
            }
        } finally {
            coordinator.stop()
            scope.cancel()
        }

        val recognised = SessionBus.fen.value
        assertTrue("unexpected board: $recognised", recognised.startsWith("3qk3/8/8/8/4P3/8/8/R3K3"))

        val geometry = SessionBus.board.value
        assertNotNull("no board geometry", geometry)
        assertEquals(120f, geometry!!.left.toFloat(), 12f)
        assertEquals(380f, geometry.top.toFloat(), 12f)
        assertEquals(720f, geometry.size, 16f)

        val hint = SessionBus.hint.value
        assertNotNull("no move suggested", hint)
        val position = Position.fromFen(recognised)
        assertNotNull("FEN not playable", position)
        assertTrue(
            "suggested move is not legal",
            position!!.legalMoves().any { it.from == hint!!.from && it.to == hint.to },
        )
        assertTrue(SessionBus.thought.value.bestMove != null)
    }

    @Test
    fun detectsBoardOffsetFromTheCentre() {
        val frame = TestBoard.render(fen, width = 1440, height = 1440, left = 620, top = 80, cell = 80)
        val result = BoardRecognizer().recognize(frame, flippedHint = false, whiteToMove = true)
        assertNotNull(result)
        assertEquals(620f, result!!.geometry.left.toFloat(), 10f)
        assertEquals(80f, result.geometry.top.toFloat(), 10f)
        assertEquals(640f, result.geometry.size, 14f)
    }
}

/** Draws a FEN on a canvas: square colours plus simple silhouettes for the piece types used above. */
private object TestBoard {

    fun render(fen: String, width: Int, height: Int, left: Int, top: Int, cell: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.rgb(96, 96, 96))

        val light = Color.rgb(240, 217, 181)
        val dark = Color.rgb(181, 136, 99)
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        for (row in 0 until 8) {
            for (col in 0 until 8) {
                fill.color = if ((row + col) % 2 == 0) light else dark
                canvas.drawRect(
                    (left + col * cell).toFloat(),
                    (top + row * cell).toFloat(),
                    (left + (col + 1) * cell).toFloat(),
                    (top + (row + 1) * cell).toFloat(),
                    fill,
                )
            }
        }
        val frame = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = cell * 0.05f
            color = Color.rgb(40, 40, 40)
        }
        canvas.drawRect(left.toFloat(), top.toFloat(), (left + 8 * cell).toFloat(), (top + 8 * cell).toFloat(), frame)

        for ((row, rank) in fen.substringBefore(' ').split('/').withIndex()) {
            var col = 0
            for (char in rank) {
                if (char.isDigit()) {
                    col += char.digitToInt()
                    continue
                }
                drawPiece(canvas, char, left + col * cell, top + row * cell, cell)
                col++
            }
        }
        return bitmap
    }

    private fun drawPiece(canvas: Canvas, char: Char, x: Int, y: Int, cell: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = if (char.isUpperCase()) Color.rgb(255, 255, 255) else Color.rgb(24, 24, 24)
        }
        val size = cell.toFloat()
        fun body(widthFraction: Float, heightFraction: Float) {
            val width = size * widthFraction
            val height = size * heightFraction
            canvas.drawRoundRect(
                RectF(
                    x + (size - width) / 2f,
                    y + (size - height) / 2f,
                    x + (size + width) / 2f,
                    y + (size + height) / 2f,
                ),
                width * 0.35f,
                width * 0.35f,
                paint,
            )
        }
        when (char.lowercaseChar()) {
            'p' -> canvas.drawCircle(x + size * 0.5f, y + size * 0.62f, size * 0.16f, paint)
            'k' -> body(0.26f, 0.88f)
            'q' -> body(0.68f, 0.56f)
            'b' -> body(0.34f, 0.62f)
            'r' -> body(0.52f, 0.62f)
            else -> body(0.46f, 0.62f)
        }
    }
}
