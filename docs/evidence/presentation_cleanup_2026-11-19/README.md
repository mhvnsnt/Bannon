# Evidence: presentation cleanup (2026-11-19)

Standard: [`docs/presentation/BANNON_PRESENTATION_STANDARD.md`](../../presentation/BANNON_PRESENTATION_STANDARD.md).

## How it was captured
- **Script:** `tools/harness/hud_presentation_capture.cjs`. It boots `BANNON_v150.html` through the repo's own `harness_lib` server and instrumentation.
- **Setup:** STICK_UP vs GOLEM. P2 is human-controlled with no input, the same no-AI setup `lift_truth.cjs` uses. The bell is rung with `BANNON_PHASE.ringBell()`.
- **Browser:** headless system Chrome 156 (`/usr/bin/google-chrome`, `--use-angle=swiftshader`), 960×540.
- **Input:** real keyboard input via Playwright `page.keyboard`, which sends trusted CDP key events into the game's own `keydown` handler:
  - J, K, L strikes;
  - **G, then W+J**: a Fallaway Slam lift (clean-lift fixture, 110 kg vs 80 kg);
  - **MOD+J** at 55 momentum: signature;
  - **MOD+SPACE** at 100 momentum: finisher;
  - **G, then W+J** with a gassed lifter (`lift_truth` botch fixture: 100 vs 100 kg, 40% tank). The lift model's own outcome was `collapse`, i.e. "THE LEGS GIVE OUT", in both runs.
- **What the scan records:** for every shot, every visible text element ≥22 px or inside the central 60% of the screen (`hud_scan_*.json`).
- **Both runs:**
  - BEFORE is `main` at 8075e7d;
  - AFTER is this branch;
  - the script, fixture and keys are identical.
  - Attempts where the lockup didn't take were thrown away and rerun: AFTER passed on attempt 1 of its final loop, BEFORE on attempt 3 (the failed attempts got no lockup, so no lift; see `capture_*.log`).

## Result (from `hud_scan_*.json`)
| | BEFORE (main) | AFTER (this PR) |
|---|---|---|
| Shots with big (≥22 px) or centre-screen text, scored by the scan | **28 / 28**. Every frame has the 56 px "∞" clock; the centre banners are below. | **0 / 29** |
| Lift (G, W+J) | "FALLAWAY SLAM" **twice**: 86 px yellow centre banner + 26 px cyan label over the bodies | small 12 px hold hint at the bottom edge only |
| Botch | "BOTCH! THE LEGS GIVE OUT", 86 px, centre | no text. The bodies fall; camera shake/hit-stop and the event log carry it. |
| Finisher | "THE OPTIMIZATION DRIVE" 86 px **plus** a cyan "GERMAN SUPLEX" label at the same time | one lower-third: "THE OPTIMIZATION DRIVE · STICK_UP · FINISHER" |
| Entrance / bell | "STICK UP — PYRO-BLAST / ENTRANCE", "FIGHT", "RING THE BELL" banners | silent |
| Calls routed to the lower-third | n/a | 2 (SIGNATURE, THE OPTIMIZATION DRIVE). Every other call is logged with `shown: none`. |

## Files
- `hud_key_moments_before_after.jpg`: lift, botch and finisher, before | after, full frames.
- `hud_before_after_strip.jpg`: entrance, bell, jab, lift, botch, signature, finisher, with each frame's scan verdict printed under it.
- `hud_before_after_side_by_side.mp4`: both runs side by side (86.7 s, 2167 frames, 1280×360). The two runs are not frame-synced; each beat is triggered by the same script.
- `hud_before.mp4`, `hud_after.mp4`: full runs (960×540).
- `before_clip_sheet.jpg`, `after_clip_sheet.jpg`: one frame every 6 s from each clip.
- `hud_scan_before.json`, `hud_scan_after.json`, `capture_*.log`: the raw readings.

## Not checked
- The renders use the sparse checkout. GLB models outside it fall back to the procedural bodies, so the visuals are the legacy web look. This evidence is about the text layer only.
- The self-improve kit's `pair_compare.py` / `pre_delivery_checklist.py` live in mhvnsnt/physics-playground-pwa and were not run here. The verdict above comes from the DOM scan plus looking at the frames myself (key-moments sheet and both clip sheets).
