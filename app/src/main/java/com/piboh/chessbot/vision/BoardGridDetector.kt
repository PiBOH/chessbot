package com.piboh.chessbot.vision

import kotlin.math.abs

/** Luma image, 0..255, row-major. Pure Kotlin so board detection runs in JVM tests. */
class GrayImage(val width: Int, val height: Int, val luma: IntArray) {
    init {
        require(luma.size == width * height) { "luma must hold width * height samples" }
    }

    operator fun get(x: Int, y: Int): Int = luma[y * width + x]
}

/** Board rectangle found from the edges of the grid, in image pixels. */
data class BoardGrid(val left: Float, val top: Float, val cellX: Float, val cellY: Float) {
    val width: Float get() = cellX * 8f
    val height: Float get() = cellY * 8f
}

/**
 * Finds the board from its contours instead of assuming a centred square, so a board that sits
 * anywhere on the screen — under a toolbar, next to a chat panel, cropped by the edge — still works.
 *
 * Every square boundary is a colour step, so the eight-by-eight grid projects onto nine evenly
 * spaced lines per axis. [detect] keeps the peaks of that projection and fits nine lines to them by
 * least squares.
 *
 * shortcut: axis-aligned, fully visible boards only; perspective, a board drawn over another board
 * or one cut by the screen edge fall back to the centred scan in [BoardRecognizer].
 */
object BoardGridDetector {

    private const val EDGE_DELTA = 18       // luma step that counts as a contour
    private const val EDGE_RATIO = 0.18f    // a line is a peak above this share of the strongest one
    private const val MIN_SPAN = 0.20f      // the grid covers at least a fifth of the axis
    private const val MIN_CELL = 6f         // smaller cells are noise, not a usable board
    private const val MIN_LINES = 7         // of 9: a highlight can hide one or two lines
    private const val LINE_TOLERANCE = 0.30f

    private class Line(val start: Float, val step: Float)

    fun detect(image: GrayImage): BoardGrid? {
        if (image.width < 64 || image.height < 64) return null
        val columns = FloatArray(image.width)
        val rows = FloatArray(image.height)
        for (y in 1 until image.height - 1) {
            for (x in 1 until image.width - 1) {
                val gx = abs(image[x + 1, y] - image[x - 1, y])
                val gy = abs(image[x, y + 1] - image[x, y - 1])
                if (gx >= EDGE_DELTA) columns[x] += gx.toFloat()
                if (gy >= EDGE_DELTA) rows[y] += gy.toFloat()
            }
        }
        val vertical = fit(columns) ?: return null
        val horizontal = fit(rows) ?: return null
        if (vertical.start < 0f || horizontal.start < 0f) return null
        if (vertical.start + vertical.step * 8f > image.width + 1f) return null
        if (horizontal.start + horizontal.step * 8f > image.height + 1f) return null
        val aspect = vertical.step / horizontal.step
        if (aspect < 0.72f || aspect > 1.39f) return null
        return BoardGrid(vertical.start, horizontal.start, vertical.step, horizontal.step)
    }

    /** Best pair of peaks that supports nine evenly spaced lines. */
    private fun fit(profile: FloatArray): Line? {
        val peaks = peaks(profile)
        val count = peaks.size
        if (count < MIN_LINES) return null
        val minSpan = (profile.size * MIN_SPAN).toInt()
        var best: Line? = null
        var bestScore = 0f
        for (a in 0 until count - 1) {
            for (b in a + 1 until count) {
                val span = peaks[b] - peaks[a]
                if (span < minSpan) continue
                val step = span / 8f
                if (step < MIN_CELL) continue
                var matched = 0
                var sumK = 0f
                var sumPos = 0f
                var sumKK = 0f
                var sumKP = 0f
                for (k in 0..8) {
                    val index = nearest(peaks, peaks[a] + k * step, step * LINE_TOLERANCE)
                    if (index < 0) continue
                    matched++
                    sumK += k
                    sumPos += peaks[index].toFloat()
                    sumKK += (k * k).toFloat()
                    sumKP += k * peaks[index].toFloat()
                }
                if (matched < MIN_LINES) continue
                val n = matched.toFloat()
                val denominator = n * sumKK - sumK * sumK
                if (denominator <= 0f) continue
                val slope = (n * sumKP - sumK * sumPos) / denominator
                if (slope < MIN_CELL) continue
                val score = matched / 9f * (span.toFloat() / profile.size)
                if (score > bestScore) {
                    bestScore = score
                    best = Line(start = (sumPos - slope * sumK) / n, step = slope)
                }
            }
        }
        return best
    }

    /** Local maxima above [EDGE_RATIO] of the strongest one, merged when closer than 1/64 of the axis. */
    private fun peaks(profile: FloatArray): IntArray {
        var max = 0f
        for (value in profile) if (value > max) max = value
        if (max <= 0f) return IntArray(0)
        val threshold = max * EDGE_RATIO
        val radius = (profile.size / 64).coerceAtLeast(1)
        val found = ArrayList<Int>()
        for (i in 1 until profile.size - 1) {
            val value = profile[i]
            if (value < threshold || value < profile[i - 1] || value < profile[i + 1]) continue
            val last = found.lastOrNull()
            if (last != null && i - last <= radius) {
                if (value > profile[last]) found[found.size - 1] = i
                continue
            }
            found += i
        }
        return found.toIntArray()
    }

    private fun nearest(peaks: IntArray, target: Float, tolerance: Float): Int {
        var low = 0
        var high = peaks.size - 1
        while (low <= high) {
            val middle = (low + high) / 2
            val value = peaks[middle]
            when {
                value < target - tolerance -> low = middle + 1
                value > target + tolerance -> high = middle - 1
                else -> return middle
            }
        }
        return -1
    }
}
