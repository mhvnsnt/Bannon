# retarget/ — mocap onto the Bannon 58-bone skeleton

Two complementary inputs, one output (glTF animation on `mixamorig:` bones):

- `mediapipe_to_glb.py` — video → BlazePose 33 landmarks (MediaPipe Pose
  Landmarker, Apache-2.0) → per-bone direction solve → GLB. `--synthetic-test`
  proves the solve without a camera. Real video needs
  `pip install mediapipe opencv-python`; the 9MB model auto-downloads.
- `bvh_retarget.py` — stdlib BVH parser → `mixamo_map.json` joint map → GLB.
  Feed it CMU-database, Mixamo-pack, or itch.io BVH captures.
- `smpl_to_clip.py` — SMPL `.npz` (AMASS / WHAM / GVHMR / 4D-Humans output) →
  engine clip-JSON. FK through the SMPL 24-joint tree with our own rest offsets;
  never reads an SMPL model file. Most SMPL motion is research-only — the clip
  is stamped with its licence and `--ship-safe` refuses non-shippable ones.
  `--synthetic-test` proves the FK without any dataset. Wired into
  `ingest_dataset.cjs`, which shells out to it for every `format:'smpl'` source.

This writes **GLB animations** (three.js/web builds, previews). The engine's
clip-JSON path (`tools/mocap/video_to_clip.py`, `text_to_clip.py`) is the
sibling system for the UE5/HTML runtime — same sources, different output.
