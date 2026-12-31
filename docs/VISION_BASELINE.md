# Vision baseline implementation

This increment adds a deterministic classical-motion baseline and a simple IoU tracker.

## FrameDifferenceDetector

- Input: two ARGB frames of identical dimensions.
- Output: one coarse bounding box covering changed sample points, or null.
- `channelThreshold`: per-channel RGB difference threshold (0–255).
- `sampleStep`: spatial sampling stride; 1 checks every pixel, 2 checks every second pixel.
- `minChangedSamples`: rejects small amounts of image noise.

This is **frame-change detection**, not an object/person/enemy detector. Camera movement, effects, lighting changes and compression artifacts can produce large boxes. It does not identify semantic classes.

## IoUTracker

Associates boxes between frames using greedy intersection-over-union matching. Tracks expire after `maxMissedFrames`. It is a baseline, not a Kalman/DeepSORT tracker.

## Integration contract

Run frame decoding and detection on a background dispatcher. Keep only the previous frame needed for comparison; avoid retaining unbounded full-resolution bitmaps. Convert decoder output to ARGB consistently before comparison.

## Validation still required

- Add unit tests for empty frames, exact threshold boundaries, size mismatch, and track expiration.
- Connect Media3 frame extraction.
- Benchmark on the Xiaomi Pad 8 at multiple resolutions.
- Add an actual ONNX model and preprocessing/postprocessing before describing the AI mode as functional.
