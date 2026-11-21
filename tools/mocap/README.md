# tools/mocap/ — capture, convert, clean, match

The pipeline doc is `docs/MOCAP_PIPELINE.md`. This is the tool index.

## Capture (video / text → clip-JSON)
- `video_to_clip.py` — video → MediaPipe pose → engine clip-JSON, one or two
  bodies. `--clean` runs the cleanup pass on every clip banked.
- `verify_capture.py` — LOOK at the detection sheet before banking.
- `text_to_clip.py` — text prompt → MoMask/MDM/MotionGPT → clip-JSON.
  Setup: `setup_motion_models.sh`.
- `segment_match.py`, `harvest.py` — cut one long video into many clips;
  mirror / retime / amplitude-scale / splice variants from one capture.

## Convert (datasets → clip-JSON)
- `ingest_dataset.cjs` — one converter, per-source adapters, licence as a
  first-class field. `--list` shows the registry. BVH sources convert in
  Node; SMPL (`.npz`) sources shell out to
  `tools/generative/retarget/smpl_to_clip.py`. `--clean` cleans each clip.
- `fetch_datasets.sh` — download the open sets with licence gating
  (100STYLE, CMU BVH, LaFAN1; ACCAD is manual — no bulk URL).
- `ingest.cjs` — drop `.fbx`/`.bvh`/`.glb` in `assets/mocap/`, index them
  into `assets/moves/fbx_move_map.json`, re-run the mappers.

## Clean / connect / query (mocap kit, 2026-11-19)
- `clean_clip.py` — denoise + despike + foot-lock for clip-JSON.
- `inbetween.py` — transition frames between two clips, with easing + arc.
- `motion_match.py` — index the clip library, query best continuation.
- `mocapkit_smoke.py` — all four kit tools' synthetic tests, one command.

## Everything else
- `bake_clips.cjs`, `move_sheet.py`, `render_clip.py`, `scrape_clips.py`,
  `auto_map_moves.cjs`, `map_combat_moves.cjs`, `gen_drive_manifest.cjs`,
  `gen_ring_styles.sh`, `gen_zone_transitions.sh` — see each file's header.
