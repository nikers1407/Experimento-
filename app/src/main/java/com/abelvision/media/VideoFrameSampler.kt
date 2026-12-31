package com.abelvision.media

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class VideoSamplingResult(
    val durationMs: Long,
    val sampledFrames: Int,
    val requestedIntervalMs: Long
)

/**
 * Bounded-memory video sampler for offline analysis.
 *
 * The callback receives a temporary Bitmap valid only for the duration of the
 * callback. Do not retain it without making a copy. Sampling runs on IO.
 */
object VideoFrameSampler {
    suspend fun sample(
        context: Context,
        uri: Uri,
        intervalMs: Long = 250L,
        maxFrames: Int = 600,
        onFrame: (timestampMs: Long, bitmap: Bitmap) -> Unit
    ): VideoSamplingResult = withContext(Dispatchers.IO) {
        require(intervalMs > 0L) { "intervalMs must be positive" }
        require(maxFrames > 0) { "maxFrames must be positive" }

        val retriever = MediaMetadataRetriever()
        var count = 0
        var durationMs = 0L
        try {
            retriever.setDataSource(context, uri)
            durationMs = retriever.extractMetadata(
                MediaMetadataRetriever.METADATA_KEY_DURATION
            )?.toLongOrNull() ?: 0L

            var timestampMs = 0L
            while (timestampMs <= durationMs && count < maxFrames) {
                val bitmap = retriever.getFrameAtTime(
                    timestampMs * 1_000L,
                    MediaMetadataRetriever.OPTION_CLOSEST
                )
                if (bitmap != null) {
                    try {
                        onFrame(timestampMs, bitmap)
                        count++
                    } finally {
                        if (!bitmap.isRecycled) bitmap.recycle()
                    }
                }
                if (Long.MAX_VALUE - timestampMs < intervalMs) break
                timestampMs += intervalMs
            }
        } finally {
            retriever.release()
        }

        VideoSamplingResult(
            durationMs = durationMs,
            sampledFrames = count,
            requestedIntervalMs = intervalMs
        )
    }
}
