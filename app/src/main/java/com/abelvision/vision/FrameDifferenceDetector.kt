package com.abelvision.vision

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/** A bounding box in source-frame pixel coordinates. */
data class DetectionBox(
    val left: Int,
    val top: Int,
    val right: Int,
    val bottom: Int,
    val score: Float,
    val changedPixels: Int
) {
    val width: Int get() = right - left + 1
    val height: Int get() = bottom - top + 1
}

/**
 * Lightweight frame-difference baseline.
 *
 * Compares two same-sized ARGB frames and returns one coarse box around all
 * changed sample points. This is motion-change detection, NOT semantic object
 * detection. Call off the UI thread for large frames.
 */
object FrameDifferenceDetector {
    fun detect(
        previousArgb: IntArray,
        currentArgb: IntArray,
        width: Int,
        height: Int,
        channelThreshold: Int = 28,
        sampleStep: Int = 2,
        minChangedSamples: Int = 12
    ): DetectionBox? {
        require(width > 0 && height > 0)
        require(previousArgb.size == width * height)
        require(currentArgb.size == width * height)
        require(channelThreshold in 0..255)
        require(sampleStep >= 1)
        require(minChangedSamples >= 1)

        var minX = width
        var minY = height
        var maxX = -1
        var maxY = -1
        var changed = 0

        for (y in 0 until height step sampleStep) {
            val row = y * width
            for (x in 0 until width step sampleStep) {
                val index = row + x
                val a = previousArgb[index]
                val b = currentArgb[index]
                val delta = maxOf(
                    abs(((a ushr 16) and 0xff) - ((b ushr 16) and 0xff)),
                    abs(((a ushr 8) and 0xff) - ((b ushr 8) and 0xff)),
                    abs((a and 0xff) - (b and 0xff))
                )
                if (delta >= channelThreshold) {
                    changed++
                    minX = min(minX, x)
                    minY = min(minY, y)
                    maxX = max(maxX, x)
                    maxY = max(maxY, y)
                }
            }
        }

        if (changed < minChangedSamples || maxX < minX || maxY < minY) return null
        val sampledArea = ((width + sampleStep - 1) / sampleStep) *
            ((height + sampleStep - 1) / sampleStep)
        val score = (changed.toFloat() / sampledArea.coerceAtLeast(1)).coerceIn(0f, 1f)
        return DetectionBox(
            left = minX,
            top = minY,
            right = min(width - 1, maxX + sampleStep - 1),
            bottom = min(height - 1, maxY + sampleStep - 1),
            score = score,
            changedPixels = changed
        )
    }
}
