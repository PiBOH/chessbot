package com.piboh.chessbot.vision

import android.graphics.Bitmap
import android.util.Log
import com.piboh.chessbot.core.BoardGeometry
import com.piboh.chessbot.engine.chess.BLACK
import com.piboh.chessbot.engine.chess.PieceType
import com.piboh.chessbot.engine.chess.Position
import com.piboh.chessbot.engine.chess.WHITE
import com.piboh.chessbot.engine.chess.pieceCode
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt

data class RecognizedBoard(val fen: String, val geometry: BoardGeometry, val confidence: Float)

/**
 * Turns a screenshot into a FEN string, entirely on the device.
 *
 * The board rectangle comes from contour detection in [BoardGridDetector]; the centred scan is only
 * the fallback for boards that are cut by the screen edge or partly covered by an overlay.
 *
 * shortcut: piece types come from blob geometry, not a trained model. Swapping [classifyCell] for a
 * bundled classifier is the upgrade path once the heuristic miss rate on real boards matters.
 */
class BoardRecognizer(private val maxSide: Int = 960) {

    private data class Grid(
        val left: Float,
        val top: Float,
        val cellX: Float,
        val cellY: Float,
        val score: Float,
    ) {
        val width: Float get() = cellX * 8f
        val height: Float get() = cellY * 8f
    }

    fun recognize(source: Bitmap, flippedHint: Boolean, whiteToMove: Boolean): RecognizedBoard? {
        if (source.width < 64 || source.height < 64) return null
        val bitmap = downscale(source)
        val image = grayImage(bitmap)
        val grid = detectGrid(image) ?: return null
        val screenSquares = readSquares(image, grid)
        val flipped = boardIsFlipped(screenSquares, flippedHint)
        val squares = IntArray(64)
        for (row in 0..7) {
            for (col in 0..7) {
                squares[squareIndex(row, col, flipped)] = screenSquares[row * 8 + col]
            }
        }
        val fen = fenOf(squares, whiteToMove)
        Log.d("ChessBOT", "grid=$grid flipped=$flipped fen=$fen")
        val position = Position.fromFen(fen)
        if (position == null) {
            Log.d("ChessBOT", "fen rejected")
            return null
        }
        if (position.legalMoves().isEmpty()) {
            Log.d("ChessBOT", "no legal moves")
            return null
        }

        val scale = source.width.toFloat() / bitmap.width
        return RecognizedBoard(
            fen = fen,
            geometry = BoardGeometry(
                left = (grid.left * scale).roundToInt(),
                top = (grid.top * scale).roundToInt(),
                size = (grid.width + grid.height) / 2f * scale,
                flipped = flipped,
            ),
            confidence = grid.score,
        )
    }

    private fun downscale(source: Bitmap): Bitmap {
        val longest = maxOf(source.width, source.height)
        if (longest <= maxSide) return source
        val ratio = maxSide.toFloat() / longest
        return Bitmap.createScaledBitmap(source, (source.width * ratio).toInt(), (source.height * ratio).toInt(), true)
    }

    private fun grayImage(bitmap: Bitmap): GrayImage {
        val pixels = IntArray(bitmap.width * bitmap.height)
        bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        val luma = IntArray(pixels.size) { index ->
            val color = pixels[index]
            (299 * ((color shr 16) and 0xFF) + 587 * ((color shr 8) and 0xFF) + 114 * (color and 0xFF)) / 1000
        }
        return GrayImage(bitmap.width, bitmap.height, luma)
    }

    private fun detectGrid(image: GrayImage): Grid? {
        BoardGridDetector.detect(image)?.let { board ->
            val grid = Grid(
                left = board.left,
                top = board.top,
                cellX = board.cellX,
                cellY = board.cellY,
                score = checkerScore(image, board.left, board.top, board.cellX, board.cellY),
            )
            if (grid.score >= MIN_CONFIDENCE) return grid
        }
        return centredGrid(image)
    }

    /** Last resort only: a centred square on the short side, nudged vertically. */
    private fun centredGrid(image: GrayImage): Grid? {
        val base = min(image.width, image.height)
        var best: Grid? = null
        for (fraction in floatArrayOf(0.98f, 0.94f, 0.9f, 0.86f, 0.8f, 0.72f, 0.64f)) {
            val size = (base * fraction).toInt()
            if (size < 64) continue
            val left = (image.width - size) / 2
            val band = image.height - size
            for (step in 0..4) {
                val cell = size / 8f
                val top = band * step / 4
                val score = checkerScore(image, left.toFloat(), top.toFloat(), cell, cell)
                val current = best
                if (current == null || score > current.score) {
                    best = Grid(left.toFloat(), top.toFloat(), cell, cell, score)
                }
            }
        }
        return best?.takeIf { it.score >= MIN_CONFIDENCE }
    }

    private fun checkerScore(image: GrayImage, left: Float, top: Float, cellX: Float, cellY: Float): Float {
        val values = FloatArray(64)
        var firstSum = 0f
        var secondSum = 0f
        for (row in 0..7) {
            for (col in 0..7) {
                val value = meanLuma(image, left + col * cellX, top + row * cellY, cellX, cellY)
                values[row * 8 + col] = value
                if ((row + col) % 2 == 0) firstSum += value else secondSum += value
            }
        }
        val firstMean = firstSum / 32f
        val secondMean = secondSum / 32f
        val contrast = abs(firstMean - secondMean)
        if (contrast < 6f) return 0f
        var deviation = 0f
        for (row in 0..7) {
            for (col in 0..7) {
                val expected = if ((row + col) % 2 == 0) firstMean else secondMean
                deviation += abs(values[row * 8 + col] - expected)
            }
        }
        return (contrast / (deviation / 64f + 12f)).coerceIn(0f, 3f) / 2f
    }

    private fun readSquares(image: GrayImage, grid: Grid): IntArray {
        val squares = IntArray(64)
        // Piece colour cannot be judged against the square under it: a white piece on a light square
        // is darker than the square, which used to flip the colour on every other column. The two
        // square colours give the board's own mid-tone, and pieces are compared to that.
        val parity = FloatArray(2)
        val counts = IntArray(2)
        val bases = FloatArray(64)
        for (row in 0..7) {
            for (col in 0..7) {
                val left = grid.left + col * grid.cellX
                val top = grid.top + row * grid.cellY
                val base = cellBase(image, left, top, grid.cellX, grid.cellY)
                bases[row * 8 + col] = base
                val index = (row + col) % 2
                parity[index] += base
                counts[index]++
            }
        }
        val mid = (parity[0] / counts[0].coerceAtLeast(1) + parity[1] / counts[1].coerceAtLeast(1)) / 2f
        for (row in 0..7) {
            for (col in 0..7) {
                val left = grid.left + col * grid.cellX
                val top = grid.top + row * grid.cellY
                squares[row * 8 + col] = classifyCell(
                    image, left, top, grid.cellX, grid.cellY, bases[row * 8 + col], mid,
                )
            }
        }
        return squares
    }

    /**
     * The player's pieces sit at the bottom of the screen, so the bottom two rows decide the board
     * orientation; a tie (an almost empty edge) keeps the caller's hint.
     */
    private fun boardIsFlipped(screenSquares: IntArray, hint: Boolean): Boolean {
        var white = 0
        var black = 0
        for (row in 6..7) {
            for (col in 0..7) {
                val code = screenSquares[row * 8 + col]
                if (code > 0) white++ else if (code < 0) black++
            }
        }
        return when {
            black > white -> true
            white > black -> false
            else -> hint
        }
    }

    /**
     * Empty square colour from the four corners, which a piece almost never covers, so piece colour
     * is decided per square instead of against a global light/dark reference.
     */
    private fun cellBase(image: GrayImage, left: Float, top: Float, cellX: Float, cellY: Float): Float {
        val patch = 0.10f
        val inset = 0.06f
        var sum = 0f
        for (cornerX in intArrayOf(0, 1)) {
            for (cornerY in intArrayOf(0, 1)) {
                val baseX = left + cellX * (if (cornerX == 0) inset else 1f - inset - patch)
                val baseY = top + cellY * (if (cornerY == 0) inset else 1f - inset - patch)
                sum += meanLuma(image, baseX, baseY, cellX * patch, cellY * patch)
            }
        }
        return sum / 4f
    }

    private fun classifyCell(
        image: GrayImage,
        left: Float,
        top: Float,
        cellX: Float,
        cellY: Float,
        base: Float,
        boardMid: Float,
    ): Int {
        val insetX = cellX * INSET
        val insetY = cellY * INSET
        val spanX = cellX - 2f * insetX
        val spanY = cellY - 2f * insetY
        val stepX = (cellX / 10f).coerceAtLeast(1f)
        val stepY = (cellY / 10f).coerceAtLeast(1f)
        var count = 0
        var deviating = 0
        var sum = 0f
        var pieceSum = 0f
        var minX = Float.MAX_VALUE
        var maxX = -1f
        var minY = Float.MAX_VALUE
        var maxY = -1f

        var x = left + insetX
        while (x < left + cellX - insetX) {
            var y = top + insetY
            while (y < top + cellY - insetY) {
                val luma = image[x.toInt().coerceIn(0, image.width - 1), y.toInt().coerceIn(0, image.height - 1)]
                    .toFloat()
                sum += luma
                count++
                if (abs(luma - base) > DEVIATION) {
                    deviating++
                    pieceSum += luma
                    if (x < minX) minX = x
                    if (x > maxX) maxX = x
                    if (y < minY) minY = y
                    if (y > maxY) maxY = y
                }
                y += stepY
            }
            x += stepX
        }
        if (count == 0) return 0

        val mean = sum / count
        val ratio = deviating.toFloat() / count
        if (ratio <= 0.12f && abs(mean - base) <= DEVIATION / 2f) return 0

        // Sizes are normalised to the sampled window, so the inset never squeezes a tall king flat.
        val width = ((maxX - minX) / spanX).coerceIn(0f, 1f)
        val height = ((maxY - minY) / spanY).coerceIn(0f, 1f)
        val type = when {
            height < 0.62f && width < 0.62f -> PieceType.PAWN
            width > 0.78f -> PieceType.QUEEN
            height > 0.92f && width < 0.62f -> PieceType.KING
            width < 0.58f -> PieceType.BISHOP
            ratio > 0.5f -> PieceType.ROOK
            else -> PieceType.KNIGHT
        }
        // Only the pixels that differ from the square are the piece: averaging the whole cell dragged
        // a white pawn's colour towards the dark square under it.
        val pieceMean = if (deviating > 0) pieceSum / deviating else mean
        val color = if (pieceMean > boardMid) WHITE else BLACK
        return pieceCode(type, color)
    }

    private fun meanLuma(image: GrayImage, left: Float, top: Float, width: Float, height: Float): Float {
        var sum = 0f
        for (dy in 1..3) {
            for (dx in 1..3) {
                val x = (left + width * dx / 4f).toInt().coerceIn(0, image.width - 1)
                val y = (top + height * dy / 4f).toInt().coerceIn(0, image.height - 1)
                sum += image[x, y]
            }
        }
        return sum / 9f
    }

    private fun squareIndex(row: Int, col: Int, flipped: Boolean): Int =
        if (flipped) row * 8 + (7 - col) else (7 - row) * 8 + col

    private fun fenOf(squares: IntArray, whiteToMove: Boolean): String = buildString {
        for (rank in 7 downTo 0) {
            var empty = 0
            for (file in 0..7) {
                val code = squares[rank * 8 + file]
                if (code == 0) {
                    empty++
                    continue
                }
                if (empty > 0) {
                    append(empty)
                    empty = 0
                }
                val letter = PieceType.entries[abs(code) - 1].letter
                append(if (code > 0) letter.uppercaseChar() else letter)
            }
            if (empty > 0) append(empty)
            if (rank > 0) append('/')
        }
        append(if (whiteToMove) " w - - 0 1" else " b - - 0 1")
    }

    private companion object {
        const val MIN_CONFIDENCE = 0.18f
        const val INSET = 0.14f
        const val DEVIATION = 22f
    }
}
