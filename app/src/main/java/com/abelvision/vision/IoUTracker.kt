package com.abelvision.vision

import kotlin.math.max
import kotlin.math.min

data class TrackedDetection(
    val id: Long,
    val box: DetectionBox,
    val missedFrames: Int = 0
)

/**
 * Greedy IoU tracker for offline visual analysis.
 * It associates each new box with the best unused prior track above threshold.
 */
class IoUTracker(
    private val iouThreshold: Float = 0.25f,
    private val maxMissedFrames: Int = 8
) {
    init {
        require(iouThreshold in 0f..1f)
        require(maxMissedFrames >= 0)
    }

    private var nextId = 1L
    private var tracks = emptyList<TrackedDetection>()

    fun update(detections: List<DetectionBox>): List<TrackedDetection> {
        val usedTrackIds = mutableSetOf<Long>()
        val updated = mutableListOf<TrackedDetection>()

        for (box in detections) {
            val candidate = tracks
                .asSequence()
                .filter { it.id !in usedTrackIds }
                .map { it to intersectionOverUnion(it.box, box) }
                .filter { it.second >= iouThreshold }
                .maxByOrNull { it.second }

            if (candidate != null) {
                usedTrackIds += candidate.first.id
                updated += TrackedDetection(candidate.first.id, box, 0)
            } else {
                updated += TrackedDetection(nextId++, box, 0)
            }
        }

        for (old in tracks) {
            if (old.id !in usedTrackIds) {
                val missed = old.missedFrames + 1
                if (missed <= maxMissedFrames) {
                    updated += old.copy(missedFrames = missed)
                }
            }
        }

        tracks = updated
        return tracks
    }

    fun reset() {
        tracks = emptyList()
        nextId = 1L
    }

    private fun intersectionOverUnion(a: DetectionBox, b: DetectionBox): Float {
        val left = max(a.left, b.left)
        val top = max(a.top, b.top)
        val right = min(a.right, b.right)
        val bottom = min(a.bottom, b.bottom)
        val intersection = if (right < left || bottom < top) 0L
            else (right - left + 1L) * (bottom - top + 1L)
        val areaA = a.width.coerceAtLeast(0).toLong() * a.height.coerceAtLeast(0)
        val areaB = b.width.coerceAtLeast(0).toLong() * b.height.coerceAtLeast(0)
        val union = areaA + areaB - intersection
        return if (union <= 0L) 0f else intersection.toFloat() / union.toFloat()
    }
}
