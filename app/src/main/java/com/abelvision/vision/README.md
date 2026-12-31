# Vision engine integration contract

Implement these interfaces in the next milestone:

- `FrameSource`: emits timestamped RGB frames from a user-selected local file.
- `Detector`: returns normalized bounding boxes, class labels and confidence.
- `ClassicMotionDetector`: background subtraction / frame differencing with morphology.
- `OnnxObjectDetector`: loads a compatible `.onnx` model from app-private storage.
- `MultiObjectTracker`: associates detections across frames; IDs and track age.
- `OverlayRenderer`: draws boxes and trajectories only in the app's own preview.

The sliders should map to documented algorithm parameters; do not treat percentages as
universal physical units. Calibrate them with recorded sample clips.
