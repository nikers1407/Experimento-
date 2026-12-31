# Live screen capture — implementation status

## Added

- Android MediaProjection permission flow initiated from the foreground Activity.
- Foreground service declared with the mediaProjection service type.
- ImageReader receives RGBA frames on a dedicated HandlerThread.
- Frames are converted to ARGB and passed to the classical frame-difference detector.
- The IoU tracker receives the coarse motion box when one is returned.
- User can stop the capture from the app.

## Important limitations

The current detector merges all changed pixels into one coarse region. It is not a person, player, enemy, or object classifier. Screen transitions, camera movement, effects, UI animations and compression can dominate the result. The tracker currently receives at most one coarse box per frame. It is therefore not yet meaningful enemy tracking.

No floating bounding-box overlay is implemented in this step. No touch injection, aim movement, firing or game-control automation is implemented.

## Next engineering tasks

1. Build the app with the exact Android Gradle Plugin and SDK configuration and fix any compile/runtime issues.
2. Add lifecycle and rotation handling for MediaProjection and ImageReader.
3. Add frame downsampling and pacing to bound CPU and memory use.
4. Add a user-visible diagnostic preview with frame rate and motion regions.
5. Integrate a properly licensed, compatible ONNX object-detection model for generic offline visual datasets, with documented preprocessing and class labels.
6. Add multi-object tracking, confidence gating, smoothing and unit tests.
7. Validate capture permission, privacy indicators, thermal behavior and performance on the Xiaomi Pad 8.

## Privacy

Capture starts only after the Android system consent dialog. Android may show its screen-capture indicator. The implementation does not upload captured frames.
