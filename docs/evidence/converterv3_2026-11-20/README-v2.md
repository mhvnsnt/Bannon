# tools/aki — the AKI (WWF No Mercy / VPW2) retarget

Workstream 3 (PHYSICS MOVES), 2026-11-19. Converts decoded No Mercy animation
clips into Bannon clip JSONs, where they drive the physics: clips set per-frame
POSITION targets on joints and the Rapier motors chase them. Not canned
animation — the match engine consumes joint positions, not rotations.

## Files

- `aki_to_bannon.py` — the converter. Rotation-only FK: per-joint rotation
  DELTA from the stance clip (0x2DD9), applied as 1-DOF hinges about assumed
  axes on top of Bannon REST. Root pelvis height from the OM-y channel.
  Outputs 19 joints per key; the engine's `_fillPose` derives the rest.
  See the module docstring for the full decode archaeology (OM-x/z flag bits,
  pivot top-bit classes, the [1,2,1]/4 smoothing pass, and what is still
  unrecovered: the pivot/MV channels' geometric role).
- `signature_manifest.json` — the 46-clip signature batch: Bannon clip name
  -> No Mercy file_id (hex).
- `build_aki_wiring.py` — wires the converted clips into the engine's data
  (combat_clip_map, move_clip_map, move library, fbx_move_map catalog).
  Idempotent; re-run after changing the wiring tables.
- `inject_bricks.py` — injects the CAPTURES/PAIRS entries + the two engine
  bricks into BOTH BANNON_v150.html and BANNON_v150.src.html. Idempotent;
  verifies every injected script with `node --check`.
- `bricks/BANNON_AKI_MOVES.js` — canonical source of the AKI engine brick
  (new GRAPPLE_POSITIONS, SPINEBUSTER mocap binding, FROG_SPLASH dive type).
- `bricks/BANNON_MOVESET_SOURCES.js` — canonical source of the per-game
  moveset brick (registry loader + slot()/pick() wrapper). Edit here, never
  in the HTML; re-run `inject_bricks.py`.

## Inputs (NOT in this repo — never commit the ROM)

- The corrected No Mercy bank (5,787 NPY clips, W3c-corrected decode) in
  western-heart `teardown/wwf-no-mercy/animations/` (clips/ + manifest.json
  + FORMAT.md + MOVE-ANIM-MAP.md). The bank lives in the push staging area,
  not on western-heart main (main still holds the old shifted decode).
- `~/workspace/no-mercy-rom/` is read-only reference. Do not copy it anywhere.

## Re-running

```bash
# verify the converter (gates G1–G5, offline numeric)
python3 tools/aki/aki_to_bannon.py <bank-dir> --verify

# convert the signature batch
python3 tools/aki/aki_to_bannon.py <bank-dir> --batch tools/aki/signature_manifest.json --outdir assets/moves/clips

# re-wire the data + re-inject the bricks
python3 tools/aki/build_aki_wiring.py
python3 tools/aki/inject_bricks.py
```

## Gates G1–G5 (offline, all PASS 2026-11-19)

- G1 heights/floor. Deviation: the plan's 0.03 m symmetry bar is
  unsatisfiable — Bannon REST is itself asymmetric (0.056 m at the elbows)
  and the AKI stance is a fighting stance, asymmetric by design.
- G2 temporal smoothness. Deviation: the plan's absolute 0.25 m/frame bar
  does not survive the data (source OM-y drops 0.27–0.36 m/frame in
  sit-outs; hand whips reach 0.86 m/frame from real multi-joint motion).
  G2 now gates on SPIKES (out-and-back within 2 frames) + teleports ≥1.0 m
  + unwrap jumps >180°/frame. One documented exception: the spinning heel
  kick trips the spike check from genuine spin dynamics (verified in source).
- G3 Rock Bottom lift arc (pelvis 0.92 → 1.06 → 0.93).
- G4 samplePose round-trip (worst err 0.00005 m).
- G5 forward axis (OM-x travel +964 units; chest leans forward at impact).
  Handedness UNVERIFIED — no left/right labels exist in the AKI bank; the
  mapping is identity by construction (AKI Left → Bannon L/+Z). The Tekken
  converter verified handedness with labeled ground truth (T5); the AKI
  side still needs a footage/browser check.

## Gates G6–G10 (in-engine)

Run `tools/harness/aki_gore_gate.cjs` (headless Playwright harness — see its
header for the exact command). G9 (reads at full speed) is Mars's own test;
the gate saves screenshots + the report under `dist/playtest/`.

## Substitutes (labelled, never hidden)

No Mercy has no Rolling Thunder and no Van Daminator. Rolling Thunder →
Senton Splash 01 (0xD8C); Van Daminator → Back Spinning Heel Kick (0x835),
per MOVE-ANIM-MAP.md. Both carry `"substitute": true` in the maps, the
registry, and the library descriptions.
