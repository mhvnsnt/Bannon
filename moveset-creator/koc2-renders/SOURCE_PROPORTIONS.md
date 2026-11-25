# KoC2 Source Proportions — findings (2026-11-21, in progress)

Mars's order (~18:55 EST): get the CORRECT proportions from the KoC2 source
game files — head scale, shoulder width, arm width — and bring them in
correct. The 13.2% head fix was a render calibration; he wants the game's
own numbers.

## 1. HEAD — the 13.2% rule MATCHES the game. No change.

Evidence (all from the game's own data + the real game's own screenshot):
- .mdl files contain NO runtime face scale. Face/body loaders in the ELF
  (0x106cc0 / 0x106dc0) only compute the file index and load the file —
  no float math, no scale. The .mdl format has no scale field.
- The game pre-fits faces by FILE SELECTION: Nakamura face_id 179 has
  variants 2148/2149/2150 differing by exactly 0.093 units of height per
  body_size (width unchanged), 2151/2154 differing by width per
  body_type. If the game scaled faces at runtime, the variants would be
  pointless.
- Bodies are pre-authored per height class (5 classes, mesh heights
  15.62/15.94/16.25/16.56/16.94 units tracking rosterdb heights) — no
  runtime body scaling either.
- ELF function 0x1071a8 reads per-body_size float tables (0x32FAA8 /
  0x32FAD0) and writes (0.0, ~-2.7, ~0.07) into a model-slot record via
  0x295688 (a matrix-row writer). The values are NOT scale-like; exact
  meaning unconfirmed (head-bone offset vs camera framing vs other).
  NOT a face scale.
- DECISIVE: real in-game screenshot (GameSpot KoC2 review, select screen,
  Big John Tenta, 195cm) measured with visual grounding:
  visible head (top->chin/beard) = 10.2-11.8% of total height.
  Pipeline (13.2% rule) renders Tenta at 11.9% visible. MATCH.
  Scale 1.0 (raw .mdl face) would give 15.3% — WRONG, too big.
  So the 13.2% top-to-neck-joint rule IS the game's own number,
  expressed as a fraction. The 0.65 face scale was too small; 1.0 is
  too big; 13.2% is what the game actually renders.

## 2. SHOULDERS/ARMS — real defect, found and fixed.

What Mars saw ("shoulders and arms squashed into his torso"):
- The .mdl shoulder joint (vec2) is at x=+/-0.82 — BURIED inside the
  torso (chest half-width 1.81 Nakamura / 2.19 Tenta).
- The pipeline rotates the shoulder bone 80 deg about that buried
  joint. The elbow lands at x~+/-1.13 — INSIDE the torso silhouette.
  The deltoid cap verts (upper-arm section, 60% arm-weighted per the
  game's own w2 skinning) rotate 60% of 80 deg = 48 deg down-and-in.
  Result: sloped shoulders, no deltoid cap, arms pressed into the
  torso. Measured on the pipeline's Tenta render: elbows 250 wide
  vs shoulders 296 wide (elbows 8% inset per side).
- The real game (same Tenta screenshot): elbows DIRECTLY below the
  shoulder points (elbow x == shoulder x within 2%), deltoid caps
  present, upper arm ~3 deg from vertical.
- The game's own standing pose (MVS file 21, static stand) confirms
  the target: shoulder angles ~0-11 deg from the arms-down rest,
  elbows -10/-16 deg. The pipeline's 80 deg / -15 deg pose angles
  already match the game's pose — the defect is the PIVOT, not the
  angles or the (game's own) skinning weights.

FIX (applied 2026-11-21 ~20:2x EST, build_pose_render_tex.py +
build_pose_render.py): move the shoulder bones' rotation pivot to the
deltoid center = midpoint between the .mdl joint and the upper-arm
section's outer extent, both from the game's own mesh data
(Nakamura: +/-1.60; Tenta: +/-1.64). Bind-pose mesh untouched; only
the pivot moves. Elbow then lands at ~+/-1.85, below the shoulder
point, as in the game.

## 3. Batch status (updated ~21:15 EST)
- Full-color batch PAUSED (SIGSTOP, process group 29549) ~18:57 EST at
  26 renders. The 26 completed renders used the OLD (collapsed-shoulder)
  pipeline and were STALE — all deleted except the 5 verified-fixed
  re-renders below.
- THE PAUSED DRIVERS DIED: process group 29549 is gone (killed by the
  same backend/daemon instability that killed the ring/disk/481/
  customization lanes tonight) — the batch was dead, not paused, when
  I went to relaunch it. Nothing to resume; fresh drivers launched.
- Test re-renders with the fix, ALL VERIFIED by eye + measurement:
  Nakamura, Tenta, Black Tiger, Akitoshi Saito, Gigantes (bs1-bs4,
  masked + unmasked). Tenta elbow inset 7.8% -> 2.6% (game: ~2%);
  head fractions UNCHANGED (Tenta 11.9%, Nakamura 10.4% — both in the
  game's 10-12% rendered range). Before-fix copies: /tmp/nak_before_fix.png,
  /tmp/tenta_before_fix.png.
- BATCH RELAUNCHED ~21:05 EST with the fixed pipeline: driver 0 (PID
  40033, 75 wrestlers) + driver 1 (PID 40749, 74 wrestlers). Both
  confirmed rendering. ETA ~2.5-3h, finishing ~00:30-01:00 EST.
- ORPHAN RENDERER: the 21:05 deploy cron's agent also rendered 3
  wrestlers (wataru-inoue, shinya-hashimoto, katsuhiko-nakajima) with
  the FIXED pipeline (verified: wataru-inoue has square shoulders).
  Its parent is dead, so it stops after the current render. 2 harmless
  duplicates will occur (driver 1 re-renders shinya-hashimoto +
  katsuhiko-nakajima over identical outputs). Coverage is complete:
  75 + 74 + wataru-inoue (orphan) + 5 keepers = 155.
- DEPLOY VERDICT: the batch the 21:05 deploy cron would deploy does
  NOT have correct proportions yet (only 8/155 fixed as of ~21:15)
  and MUST WAIT for the re-run (~00:30-01:00 EST). The cron self-gates
  on 155/155/155, so it cannot deploy a partial batch — but the parent
  must re-trigger the deploy step after the batch completes.

## 4. Known small deviation (out of scope, noted)
- SCALE = 1.88/17.88 bakes in the old 0.65 face scale: Nakamura's GLB
  is 18.283 units x 0.1051 = 1.923 m (real: 1.88 m, +2%). The game's
  world scale is 0.10 m/unit (converter's root scale), which would
  give 1.828 m with the current face scale. Neither is exact without
  the game's exact per-face scale; proportions (ratios) are
  unaffected. LEFT ALONE deliberately; flag for a follow-up if Mars
  wants GLB meters exact.

## Reference files
- GameSpot screenshots: reference/koc2-gamespot/63553*.jpg (Tenta
  select screen = 635532-921208_20050124_004.jpg)
- Probes: probe_proportions.py/.json, probe_tenta.py
- ELF notes: see session summary (tables 0x32FAA8/0x32FAD0, fn 0x1071a8,
  0x295688 matrix-row writer, slots at 0x4065E0)
