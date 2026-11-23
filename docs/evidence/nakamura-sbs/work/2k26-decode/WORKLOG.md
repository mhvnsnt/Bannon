# WORKLOG — 2K26 Kinshasa/Landslide clip decode

Workdir: `~/workspace/nakamura-side-by-side/work/2k26-decode/`
Date: 2026-11-20. Task: decode the 2K26 Kinshasa 1/2/3 + Landslide `.clips`
records to per-frame keyframes (Nakamura side-by-side video).
No repo pushes. No VM work (all local).

## 1. Bone-name hash check — DONE, 100% MATCH

- Bone names from CM Punk's converted GLB
  (`bannon-2k26-models/payload/assets/models/2k26/cm_punk/default_attire.glb`,
  194 nodes / 175 skin joints). FNV-1a-64 over the RAW name (case-sensitive,
  `J_` prefix kept).
- Result: **72/73 distinct track IDs match raw GLB bone names**; the 73rd
  (`0x9A7CE19BAA54C278`, track 0 in every record) brute-forced to the name
  **`base`** (dictionary hit). **73/73 = 100%** with `base` included.
- `noJ` / lowercased variants match 0–1. The join key is confirmed: raw
  `.mcd`/GLB bone name → FNV-1a-64 → clip track ID.
- Track sets: 26-track records animate 25 bones + `base` (core body:
  hips→head, arms to wrists, legs to toes, `vector`, `J_Root`,
  `J_anim_origin`); 73-track records add all 38 finger bones + `J_Dock`,
  `J_Opponent`, `J_FootIK_R/L`, `J_Cam1/2` + fov, `J_Cam_Offset`. The
  26-set is a strict subset of the 73-set. All records of one motion share
  one track set. 103/175 GLB joints are never animated (all `H_*` helper /
  twist / jiggle bones, face bones, finger stubs) — those hold bind pose.
- `base` track is all zeros in every record (static identity anchor).
  Root motion lives in `J_Root` (XZ travel, Y always 0) + `J_anim_origin`.
- Output: `output/bone-hash-check.json`.

## 2. Whole-record decode driver — DONE, validated bit-identical

- `scripts/decode-record.js` (~200 lines incl. comments): lightweight
  container parse (no `clips-layout` raw-entry blowup on the 53 MB file) +
  Aurora `BitReader` / `parseTimingGroup` / `evalGroup` + a CORRECT
  rot-vec→quat (see below). Emits per-record JSON: frames × joints of
  `pos` + `rot` (rot-vec) + `quat`, with bone names.
- `scripts/validate-driver.js`: my driver vs Aurora's own
  `parseClipsRecordBuffer` + `evalGroup` path on Kinshasa 3 rec4 —
  **bit-identical** (max |pos diff| = 0, max |rot diff| = 0).
- **Aurora `rot-to-quat.js` is DEAD CODE (never required anywhere in either
  2.1.14 zip) and its small-angle branch is wrong as transcribed**
  (`s = 0.003000020980834961 + len^2` where sin(len)/len → 1 as len → 0;
  it would flatten sub-1-radian rotations and emit non-unit quats). The
  driver uses the correct quaternion log-map exp: s = sin(len)/len
  (series 1 − len²/6 near 0), w = cos(len), then normalizes. The len > 1
  branch of Aurora's formula agrees with this.
- Bit consumption: no record is exactly `consumed == totalBits`, but every
  record is within 5–63 bits (padding to the 8-byte group90 unit; Aurora's
  own parser reports the same inexactness). Treated as padding-OK.
  maxSegments ≤ 5 everywhere (no 15-segment-cap issue).
- Positions: only `J_Hips`, `J_Root`, `J_anim_origin` (+ `base`/`vector`
  when they move) have non-skipped position groups. All other bones'
  position groups are skipped (rest = 0) — their local translations come
  from the skeleton rest offsets, NOT the clip. Units are **cm**
  (standing hips ~93–108, mat ~2.6).

## 3. All records decoded — DONE, 37 records, 9,177 frames

- `scripts/decode-all.js` → `output/records/m<motion>_<name>_rec<idx>.json`
  (19 MB total) + `output/summary.json` (per-track stats).
- Catalog (`scripts/catalog.js` → `output/catalog.json`): records selected
  by header motion ID (u32 @ payload+0x08):
  - Kinshasa 1 (33025): 14 records, all 26 tracks, header40=24
  - Kinshasa 3 (33400): 8 records, all 26 tracks, header40=24
  - Kinshasa 2 (42582): 5 records, all 73 tracks, header40=1
  - Landslide (50821): 10 records, all 26 tracks, header40=24
  - All 60 fps. Track-count/header40 families are PER-MOTION, not per-role.
- Sanity: **0 non-finite values**; quat norms in [0.999999, 1.000001];
  max |rot-vec| 2.999 rad (< π); max |pos| 403 cm (root travel).
- Clip-name recovery FAILED: 1.1M+ FNV-1a candidates across the known
  `{motion}_{letter}_{num}_{gender}` templates, name-first templates, and
  role-word templates — 0 hits, including for other motions in the same
  files (33000, 33100, 33200, 42550, 50375). These high-numbered
  MotionArea files use an unknown naming scheme. (Calibration confirmed
  the tool works: `273_a_00_M_facial` → `0xC93E7DDB8B7141E1`.)
  Within-motion ID families share bytes 0/3/4 and differ in bytes 1–2 +
  low bytes → names share a long prefix, differ in the last ~2 chars.
  Scripts: `scripts/fnv-brute2.js` (+ the clip-link lane's `fnv-brute.js`).

## 4. Role guesses — GUESSES, see `output/role-guesses.json`

- Evidence used (frame-independent only): clip `J_Hips` Y trajectory
  (~93 standing, ~2.6 on mat), root travel, frame-count clusters, clip-ID
  families. FK pitch/head/foot NOT used (rotation frame unresolved, §5).
- Family pattern (consistent across all 4 motions): one clip-ID family
  per motion mostly ENDS STANDING, the other mostly ENDS DOWN:
  K1 `[46..]` up / `[91..]` down; K3 `[66..]` up / `[47..]` down;
  K2 `[45..]` up / `[A6..]` down; Landslide `[FA..]` up / `[2E..]` down.
  GUESS: up-family = attacker-side, down-family = receiver-side.
  The families are NOT gender variants (trajectory shapes differ).
- Per-record phase guesses (fall / get-up / down+slide / hold / run-in)
  in `output/role-guesses.json`. Conflicts flagged: K1 rec563 ([46] but
  falls), K3 rec21 ([47] but stays up + biggest travel) and rec25 ([66]
  but falls) — phase evidence beats family there; or attacker-stumble
  variants.
- Frame-count equality does NOT pair attacker↔receiver (paired records
  have opposite trajectories, e.g. K1 rec333 rises while rec563 falls).
  Durations look like standardized segment lengths instead.
- Best attacker picks for the video (GUESSES, confirm after §5 resolves):
  K1 rec518 (226f) or rec561 (127f); K2 rec207 (186f);
  K3 rec21 (171f) or rec4/rec23 (421f); Landslide rec1263 (263f) or
  rec310 (491f).
- Note: K2's 73-track records include camera tracks (`J_Cam1/2` + fov) —
  K2 looks like the cinematic/finisher version; K1/K3/Landslide are
  gameplay (body-only) clips.

## 5. Rotation frame / FK — INVESTIGATED, NOT FULLY SOLVED (key gap)

Internal stick renders only (never move proof). Scripts: `scripts/fk.py`,
`fk_game.py`, `fk_side.py`, `brute_rotation.py`, `compare_variants.py`,
`compare_h1a_h1b.py`, `fk_roles.py`. Renders in `output/*.png`.

PROVEN along the way:
- **`.mcd` euler order is R = Rz·Ry·Rx** (extrinsic XYZ), NOT mcd2glb.py's
  assumed Rx·Ry·Rz. Proven by FK on Punk's `cm_punk_baseModel.mcd`:
  Rz·Ry·Rx gives a standing pose (head −178, feet ~0 in Y-down cm);
  Rx·Ry·Rz gives an upside-down skeleton. **This means all 80 converted
  GLBs have wrong joint orientations** (bind-pose skinning is still exact
  — inverse bind matrices use the same wrong quats — but any animation
  retarget using GLB node rotations is broken). The GLB conversion needs
  a fix (or the retarget must use corrected quats).
- Clip rotations are ABSOLUTE, in the `.mcd` frame, half-angle (Q1):
  elbow/toe/chest/clavicle clip quats match `.mcd` rest quats to 0.3–1.1°
  under Q1 with NO conjugation (e.g. elbow rest angle 0.349 rad, stored
  rot-vec magnitude 0.173 ≈ half). Full-angle (Q2) gives 10–96° errors
  on the same joints. Q1 confirmed; Euler-angle interpretation ruled out
  (stored value is exactly half the rest angle).
- Positions are Y-up cm; rotations need NO conjugation (elbow/toe
  evidence). So the naive correct combo is H1a: Q1 quats as-is + clip
  pos negated (x,−y,−z) into game space.

UNSOLVED: under H1a (and every other combo tried — 144 combos in
`brute_rotation.py`: Q1/Q2 × 6 axis perms × 4 conjugations × abs/delta,
plus 90°-about-X conjugations), the FK poses are NOT plausible: torsos
come out ~horizontal even for standing-height holds, some joints go
below the floor (up to ~110 cm), feet rarely plant. Best metric combo
(Q2+none: 6.2% floor violations, 38% foot contact) still renders as
impossible poses. The ~90°-about-X hips corrections seen in several
frames suggest a systematic frame offset, but no constant correction
fits all frames.
- Leading hypothesis: clip rotations are absolute in the game's SKEL
  `.jsfb` animation-skeleton frames, whose rest orientations differ
  PER-JOINT from the `.mcd` model skeleton (identity for elbows/toes/
  chest/clavicle, ~90° about X for hips/legs?). Needs the Skel rest
  transforms — not available locally; `inspect-wwe-skeleton-jsfb.js`
  does not interpret rest transforms yet.
- The decoded JSONs keep the raw `rot` (rot-vec) column as ground truth,
  so any future quat conversion can be recomputed from it.

## 6. What remains for rendering on the Nakamura GLB

1. **Resolve the rotation frame (§5)** — the blocker. Needs Skel `.jsfb`
   rest transforms (find which `.jsfb` holds the wrestler skeleton; extend
   the inspector to read rest orientations) or another structural insight.
   Until then, no clip can be posed correctly on ANY rig.
2. **Fix `mcd2glb.py`'s euler order** (Rz·Ry·Rx) and reconvert the GLBs
   (or apply corrected quats at animation time) — current GLB node
   rotations are wrong for animation.
3. **Nakamura's `.mcd`** — not found yet. Once found: same bone names as
   Punk (shared rig) expected; verify by hash; convert to GLB with the
   fixed converter.
4. **FBX/GLB animation export** — does not exist anywhere in Aurora.
   Needs a new writer (or a Blender applier: import GLB, set per-frame
   rotation keyframes per mapped joint + hip/root location, 60 fps).
   Per-joint map is DONE (73/73 tracks named); unanimated joints (103)
   hold bind pose.
5. **Coordinate handling for the applier**: clip pos in cm Y-up → GLB
   meters Y-up is just /100; rotations need §5 resolved first. Root
   motion: `J_Root` XZ + yaw is the world travel; `J_Hips` local pos is
   the body height; `base` is identity; `vector`/`J_Opponent`/
   `J_Dock`/cameras are anchors, not body joints.
6. **Confirm attacker picks** (role guesses, §4) once §5 resolves —
   render the candidates and check against real 2K26 Kinshasa footage
   (visual-proof rule) before showing Mars.
7. Clip-name recovery (1.1M candidates, 0 hits) is a nice-to-have lead,
   not a blocker — roles are guessable from motion evidence.

## Files
- `scripts/catalog.js`, `bone-hash-check.js`, `decode-record.js`,
  `validate-driver.js`, `decode-all.js`, `analyze-roles.js`,
  `fk.py`, `fk_game.py`, `fk_game_render.py`, `fk_side.py`,
  `brute_rotation.py`, `compare_variants.py`, `compare_h1a_h1b.py`,
  `fk_roles.py`, `fnv-brute2.js`
- `output/catalog.json`, `bone-hash-check.json`, `summary.json`,
  `role-guesses.json`, `fk-role-evidence.json`,
  `records/` (37 per-record JSONs, 19 MB),
  `*.png` (internal FK diagnostic renders — NOT move proof)
- `logs/role-analysis.txt`, `logs/fk-roles.txt`
