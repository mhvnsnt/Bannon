# Mocap kit — first real video through `video_to_clip.py --clean` (2026-11-22)

Follow-up to `docs/handoff/web-upgrade-mocapkit.md` item 4 ("A real video
through `video_to_clip.py --clean`… No live video capture tested in this
lane"). This closes that item: the first live video capture test ran
2026-11-22 and PASSED, with the cleanup pass confirmed on a real capture.

## Result

```
JUMPING_LUNGE_TEST  <- jumping_lunges.mp4
  596 frames @ 30fps -> 20.43s, 28 keys, 14 bones, visibility 0.87, 45.6 KB
  clean: ./out/JUMPING_LUNGE_TEST.json -> ./out/JUMPING_LUNGE_TEST.json
  clean:   keys 28 · spikes fixed 43 · foot frames locked 0 in 0 runs
  clean:   jitter RMS 0.58944 -> 0.07999 · foot slide 0.000 m -> 0.000 m
  clean:   NOTE: pelvis-relative clip (video_to_clip format): no world foot to pin; smoothing only

1 clip(s) written to ./out
index.json updated — the engine loads these by key with no FBX parse at all
```

- **Clip:** `docs/handoff/evidence/JUMPING_LUNGE_TEST.json` (46,729 B) —
  `{dur: 20.4333, keys: 28}`, 20 pose joints + 14 Mixamo-named bones per key.
  Proof artifact only; not wired into any move table (key `JUMPING_LUNGE_TEST`
  is referenced nowhere in the engine).
- **Clean pass:** 43 spikes fixed; jitter RMS dropped 7.4× (0.589 → 0.080).
  Foot-lock is smoothing-only for pelvis-relative clips (no world foot to pin)
  — as documented in the tool's own note.
- **Quality gate:** passed (visibility 0.87 vs 0.55 floor; the subject moved —
  jumping lunges, 20.4 s of continuous motion).

## Footage

Mixkit 591 — a young man doing jumping lunges at the gym (1.67 MB, 24.5 s,
single person, full-body, free stock, no attribution required):
`https://assets.mixkit.co/videos/591/591-360.mp4`

Sources tried and failed from this VM (recorded so nobody retries them
blindly): mediapipe-assets sample URL (404), Google GTV sample bucket
(AccessDenied), GitHub mediapipe test video path (404), Wikimedia Commons
(429 — the shared egress IP is rate-limited), Pexels (connection cut),
archive.org Muybridge film (a documentary ABOUT Muybridge, no moving subject).
Mixkit + archive.org downloads work from this VM.

## Environment (what it took to run on Ubuntu 24.04)

- `pip install --user --break-system-packages mediapipe`
  → mediapipe 1.2.3, opencv-contrib-python 5.1.0, numpy 2.5.5.
- `pip install --user --break-system-packages --upgrade matplotlib`
  → matplotlib 3.11.2. REQUIRED: numpy 2.x breaks the system matplotlib 3.6.3
  (`numpy.core.multiarray failed to import`); pip's `--upgrade` is needed
  because pip otherwise reports the system copy as satisfying the requirement.
  (Harmless side effect: an Axes3D import warning about dual matplotlib
  installs; 3D projection isn't used.)
- MediaPipe pose landmarker full model (9,398,198 B):
  `https://storage.googleapis.com/mediapipe-models/pose_landmarker/pose_landmarker_full/float16/latest/pose_landmarker_full.task`
  (set `MP_POSE_MODEL` or place next to the script).
- Native libs (MediaPipe's `libmediapipe.so` needs both at load):
  - `libEGL.so.1` — from `~/workspace/.blender-libs/usr/lib/x86_64-linux-gnu/`
    (the KoC2 lanes' local lib; the reboot wipes the system copy).
  - `libGLESv2.so.2` — extracted from the Ubuntu libglvnd .deb
    (`libgles2_1.7.0-1build1_amd64.deb`, `dpkg-deb -x`, no apt lock needed).
    Do NOT use Chromium's `/opt/meta-chromium/libGLESv2.so` — it's a stub
    lacking `glBindBuffer` and MediaPipe fails to load with it.
  - Run with `LD_LIBRARY_PATH=<blender-libs>:<libgles2-dir>`.

## Command

```bash
LD_LIBRARY_PATH=$HOME/workspace/.blender-libs/usr/lib/x86_64-linux-gnu:$PWD/libs \
MP_POSE_MODEL=$PWD/pose_landmarker_full.task \
python3 tools/mocap/video_to_clip.py jumping_lunges.mp4 \
  --name JUMPING_LUNGE_TEST --clean --out ./out --keys 28
```

Runtime: ~7 min wall for the 24.5 s clip on a 1.5-shared-CPU VM (MediaPipe
full model, CPU/XNNPACK). The script prints nothing while processing frames —
silence is normal until the summary lines.
