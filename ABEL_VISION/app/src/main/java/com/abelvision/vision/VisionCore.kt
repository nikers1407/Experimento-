package com.abelvision.vision

import android.graphics.Bitmap
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/** Normalized image-space rectangle: all coordinates are in [0, 1]. */
data class Detection(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
    val confidence: Float,
    val label: String
) {
    init {
        require(left in 0f..1f && top in 0f..1f)
        require(right in left..1f && bottom in top..1f)
        require(confidence in 0f..1f)
    }
}

data class TrackedObject(
    val id: Long,
    val detection: Detection,
    val ageFrames: Int,
    val missedFrames: Int
)

interface FrameSource : AutoCloseable {
    /** Returns the next decoded frame, or null at end of media. Caller owns the bitmap. */
    suspend fun nextFrame(): Bitmap?
}

interface Detector {
    suspend fun detect(frame: Bitmap): List<Detection>
}

interface MultiObjectTracker {
    fun update(detections: List<Detection>): List<TrackedObject>
    fun reset()
}

/**
 * Lightweight baseline tracker for offline footage. Greedy IoU matching is deliberately
 * simple; later benchmarks can compare it with Hungarian/Kalman implementations.
 */
class GreedyIouTracker(
    private val iouThreshold: Float = 0.20f,
    private val maxMissedFrames: Int = 8
) : MultiObjectTracker {
    private data class Track(var id: Long, var box: Detection, var age: Int = 1, var missed: Int = 0)
    private val tracks = mutableListOf<Track>()
    private var nextId = 1L

    override fun update(detections: List<Detection>): List<TrackedObject> {
        val unmatched = detections.toMutableList()
        tracks.forEach { track ->
            val candidate = unmatched.maxByOrNull { iou(track.box, it) }
            if (candidate != null && iou(track.box, candidate) >= iouThreshold) {
                track.box = candidate
                track.age++
                track.missed = 0
                unmatched.remove(candidate)
            } else {
                track.missed++
            }
        }
        unmatched.forEach { tracks += Track(nextId++, it) }
        tracks.removeAll { it.missed > maxMissedFrames }
        return tracks.filter { it.missed == 0 }.map {
            TrackedObject(it.id, it.box, it.age, it.missed)
        }
    }

    override fun reset() {
        tracks.clear()
        nextId = 1L
    }

    private fun iou(a: Detection, b: Detection): Float {
        val x1 = max(a.left, b.left)
        val y1 = max(a.top, b.top)
        val x2 = min(a.right, b.right)
        val y2 = min(a.bottom, b.bottom)
        val intersection = max(0f, x2 - x1) * max(0f, y2 - y1)
        val areaA = (a.right - a.left) * (a.bottom - a.top)
        val areaB = (b.right - b.left) * (b.bottom - b.top)
        val union = areaA + areaB - intersection
        return if (union <= 0f) 0f else intersection / union
    }
}

/** Basic luminance frame differencing for controlled offline experiments. */
class FrameDifferenceDetector(
    private val threshold: Int = 24,
    private val minChangedPixels: Int = 80
) {
    private var previous: IntArray? = null
    private var previousWidth = 0
    private var previousHeight = 0

    fun detect(frame: Bitmap): List<Detection> {
        val width = frame.width
        val height = frame.height
        val pixels = IntArray(width * height)
        frame.getPixels(pixels, 0, width, 0, 0, width, height)
        val old = previous
        previous = pixels
        if (old == null || previousWidth != width || previousHeight != height) {
            previousWidth = width
            previousHeight = height
            return emptyList()
        }

        var minX = width
        var minY = height
        var maxX = -1
        var maxY = -1
        var changed = 0
        for (i in pixels.indices) {
            val p = pixels[i]
            val q = old[i]
            val lp = ((p shr 16 and 255) * 30 + (p shr 8 and 255) * 59 + (p and 255) * 11) / 100
            val lq = ((q shr 16 and 255) * 30 + (q shr 8 and 255) * 59 + (q and 255) * 11) / 100
            if (abs(lp - lq) >= threshold) {
                val x = i % width
                val y = i / width
                minX = min(minX, x); minY = min(minY, y)
                maxX = max(maxX, x); maxY = max(maxY, y)
                changed++
            }
        }
        if (changed < minChangedPixels || maxX <= minX || maxY <= minY) return emptyList()
        return listOf(
            Detection(
                minX.toFloat() / width, minY.toFloat() / height,
                (maxX + 1).toFloat() / width, (maxY + 1).toFloat() / height,
                1f, "movement"
            )
        )
    }

    fun reset() {
        previous = null
        previousWidth = 0
        previousHeight = 0
    }
}
