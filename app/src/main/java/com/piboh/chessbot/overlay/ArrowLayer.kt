package com.piboh.chessbot.overlay

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.view.View
import androidx.compose.ui.graphics.toArgb
import com.piboh.chessbot.core.BoardGeometry
import com.piboh.chessbot.core.Hint
import com.piboh.chessbot.ui.Accent
import kotlin.math.hypot

/** Full-screen, non-touchable layer that draws the suggested move over the board. */
class ArrowLayer(context: Context) : View(context) {
    var hint: Hint? = null
    var geometry: BoardGeometry? = null

    private val arrow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        color = Accent.copy(alpha = 0.95f).toArgb()
        setShadowLayer(20f, 0f, 6f, 0x99000000.toInt())
    }
    private val halo = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = Accent.copy(alpha = 0.55f).toArgb()
        setShadowLayer(16f, 0f, 0f, 0x99000000.toInt())
    }

    init {
        setLayerType(LAYER_TYPE_SOFTWARE, null)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val board = geometry ?: return
        val move = hint ?: return

        val startX = board.centerX(move.from)
        val startY = board.centerY(move.from)
        val endX = board.centerX(move.to)
        val endY = board.centerY(move.to)
        val dx = endX - startX
        val dy = endY - startY
        val length = hypot(dx, dy).coerceAtLeast(1f)
        val ux = dx / length
        val uy = dy / length

        arrow.strokeWidth = (board.cell * 0.14f).coerceAtLeast(7f)
        halo.strokeWidth = (board.cell * 0.30f).coerceAtLeast(12f)

        canvas.drawCircle(startX, startY, board.cell * 0.30f, halo)
        canvas.drawLine(
            startX + ux * board.cell * 0.24f,
            startY + uy * board.cell * 0.24f,
            endX - ux * board.cell * 0.18f,
            endY - uy * board.cell * 0.18f,
            arrow,
        )

        val headLength = (board.cell * 0.40f).coerceAtMost(length * 0.6f)
        val halfWidth = headLength * 0.60f
        val baseX = endX - ux * headLength
        val baseY = endY - uy * headLength
        val head = Path().apply {
            moveTo(endX, endY)
            lineTo(baseX - uy * halfWidth, baseY + ux * halfWidth)
            lineTo(baseX + uy * halfWidth, baseY - ux * halfWidth)
            close()
        }
        arrow.style = Paint.Style.FILL
        canvas.drawPath(head, arrow)
        arrow.style = Paint.Style.STROKE
    }
}
