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
    private const val EDGE_SLACK = 0.35f

    internal class Line(val start: Float, val step: Float)

    fun detect(image: GrayImage): BoardGrid? {
        if (image.width < 64 || image.height < 64) return null
        val columns = FloatArray(image.width)
        val rows = FloatArray(image.height)
        // The projection includes the first and last row/column: a board that fills the screen has
        // its outer grid lines exactly on the edge, and skipping them dropped two of the nine lines.
        for (y in 0 until image.height) {
            val up = (y - 1).coerceAtLeast(0)
            val down = (y + 1).coerceAtMost(image.height - 1)
            for (x in 0 until image.width) {
                val left = (x - 1).coerceAtLeast(0)
                val right = (x + 1).coerceAtMost(image.width - 1)
                val gx = abs(image[right, y] - image[left, y])
                val gy = abs(image[x, down] - image[x, up])
                if (gx >= EDGE_DELTA) columns[x] += gx.toFloat()
                if (gy >= EDGE_DELTA) rows[y] += gy.toFloat()
            }
        }
        val vertical = fit(columns) ?: return null
        val horizontal = fit(rows) ?: return null
        // A board that fills the screen puts its outer lines on the edge, where the fitted start can
        // land a pixel outside the image.
        val slackX = vertical.step * EDGE_SLACK
        val slackY = horizontal.step * EDGE_SLACK
        if (vertical.start < -slackX || vertical.start + vertical.step * 8f > image.width + slackX) return null
        if (horizontal.start < -slackY || horizontal.start + horizontal.step * 8f > image.height + slackY) return null
        val aspect = vertical.step / horizontal.step
        if (aspect < 0.72f || aspect > 1.39f) return null
        return BoardGrid(
            left = vertical.start.coerceAtLeast(0f),
            top = horizontal.start.coerceAtLeast(0f),
            cellX = vertical.step,
            cellY = horizontal.step,
        )
    }

    /** Best pair of peaks that supports nine evenly spaced lines. */
    internal fun fit(profile: FloatArray): Line? {
        val peaks = peaks(profile)
        val count = peaks.size
        if (count < MIN_LINES) return null
        val minSpan = (profile.size * MIN_SPAN).toInt()
        var best: Line? = null
        var bestMatched = 0
        var bestStep = Float.MAX_VALUE
        for (a in 0 until count - 1) {
            for (b in a + 1 until count) {
                val span = peaks[b] - peaks[a]
                if (span < minSpan) continue
                // The outermost lines can sit exactly on the screen edge, where there is no colour
                // step to detect, so a pair of peaks may span six, seven or eight cells.
                for (gap in MIN_LINES - 1..8) {
                    val step = span.toFloat() / gap
                    if (step < MIN_CELL) continue
                    val tolerance = step * LINE_TOLERANCE
                    for (anchor in 0..(8 - gap)) {
                        var matched = 0
                        var sumK = 0f
                        var sumPos = 0f
                        var sumKK = 0f
                        var sumKP = 0f
                        for (k in 0..8) {
                            val index = nearest(peaks, peaks[a] + (k - anchor) * step, tolerance)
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
                        val start = (sumPos - slope * sumK) / n
                        // A lattice that runs off the image cannot be the eight-by-eight grid.
                        val slack = slope * EDGE_SLACK
                        if (start < -slack || start + slope * 8f > profile.size + slack) continue
                        // Matched lines decide; a wider lattice can match as many lines by skipping
                        // every other one, so between equal candidates the denser grid wins.
                        if (matched > bestMatched || (matched == bestMatched && slope < bestStep)) {
                            bestMatched = matched
                            bestStep = slope
                            best = Line(start = start, step = slope)
                        }
                    }
                }
            }
        }
        return best
    }

    /** Local maxima above [EDGE_RATIO] of the strongest one, merged when closer than 1/64 of the axis. */
    internal fun peaks(profile: FloatArray): IntArray {
        var max = 0f
        for (value in profile) if (value > max) max = value
        if (max <= 0f) return IntArray(0)
        val threshold = max * EDGE_RATIO
        val radius = (profile.size / 64).coerceAtLeast(1)
        val found = ArrayList<Int>()
        for (i in 0 until profile.size) {
            val value = profile[i]
            val before = if (i > 0) profile[i - 1] else -1f
            val after = if (i < profile.size - 1) profile[i + 1] else -1f
            if (value < threshold || value < before || value < after) continue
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
