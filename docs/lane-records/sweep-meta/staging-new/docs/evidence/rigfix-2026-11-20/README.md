# RigFix evidence — 2026-11-20 (SNAPSHOT, lane still running)

Mars (2026-11-20 ~08:47): the models/rigs' arms, legs, and bodies are
twisted around in the wrong direction. The fix must come from LOOKING at
the models, finding the actual cause, fixing it industry-standard for the
WHOLE roster, and SHOWING him the fix.

This is a snapshot of the rigfix lane's completed evidence as of the
2026-11-20 repo sweep (~15:05 UTC). The lane is STILL RUNNING — `after/`
renders and the fix do not exist yet. A follow-up sweep lands those when
the lane finishes.

## What's here

- `analysis/DIAGNOSIS.md` — rest-pose findings (work in progress).
- `analysis/FIX_DESIGN.md` — fix design (draft, pending repro
  confirmation).
- `before/` — rest-pose renders (front + side) + bone-data JSON for 6
  in-game defaults spanning the rig families: BANNON (UniRig 58-joint),
  VIPER (58), Titan (52-joint Tripo), WILDEBEEST (22-joint Numbered),
  cain_elias_attire01 (Tripo 50-joint Mixamo), pantera_attire03 (53-joint
  + tail).
- `repro/` — repro harness + replica results + run logs.
- `scripts/` — Blender probe scripts + step-1 script.

## Key finding so far

Rest poses are CLEAN for all 6 models — the GLBs are not the problem. The
suspect is the engine's per-bone retarget in `updateFighterModel()`
(BANNON_v150.html ~L17273), which the engine's own comments admit mangles
the models. Empirical confirmation was pending from the repro lane at
snapshot time.

## NOT included

- `decompressed/` GLBs (6 files, 133 MB; pantera 68 MB + cain 58 MB exceed
  GitHub's 50 MB warning threshold) — intermediate working files, stay in
  `~/workspace/bannon-rigfix/decompressed/`. The renders + bone JSONs here
  carry the evidence.
- `after/` renders + the fix itself — don't exist yet; follow-up sweep.
