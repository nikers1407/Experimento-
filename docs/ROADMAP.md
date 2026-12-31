# Roadmap

1. Android app shell (Kotlin + Jetpack Compose).
2. Media import through Android Storage Access Framework.
3. Frame extraction and video playback/decoding; initial MediaProjection screen-capture service added, device validation pending.
4. Classical image processing baseline (frame difference + coarse bounding box) — implemented; not semantic detection.
5. Local ONNX model loading and inference.
6. Basic IoU box association tracker — implemented; temporal smoothing remains pending.
7. Benchmarking: FPS, frame time, memory and thermal behavior.
8. Optional floating analysis panel, subject to Android overlay permissions.
9. Tests using user-provided sample media and labeled datasets.

## Validation criteria

- Reproducible builds.
- No network requirement for local inference.
- Clear distinction between demo UI and implemented detection.
- Performance measurements on Xiaomi Pad 8.
