Creator practice play v14 (arcade fight/move program, Lane C2) — `_staging` support. Catches the repo up to the live VM deploy (http://132.145.194.139/moveset/, app.js?v=14).

SEQUENCING: this applies AFTER the v13 PR merged. Base is the v13 file (md5 `bb0f0bf68b2b38629cd6ec1a92be0797`, 178,525 B). This lands the full v14 file (181,165 B, md5 `d359a7df206b101935045390c49c9340`, verified on disk AND in served bytes).

The practice player now reads a clip's `_staging` block (lane B paired moves) and stages the receiver at the move's TRUE offset instead of the hardcoded spot. Motion 4022 "Suplex 8" stages at 1.27 m / yaw 0 (x1.223 body scale = 1.554 m in the ring), grips, lifts the receiver inverted over the shoulder with contact, ends receiver flat / attacker standing — matching lane B's staged renders. Clips without `_staging` (the whole 4,831-clip bank) play exactly as v13. Also: two-performer late-load re-stage (re-asserts attacker at clip home before placing the receiver).

Verification (live, CDP harness, eye-checked shots): verify-v14.js run 4: 49 PASS, 0 FAIL, 0 JS exceptions; 0 regressions vs v13.

KNOWN GAP (disclosed, NOT a player defect — lane B2 tasked): the receiver SITS UP for the final ~2 s instead of lying flat (clip Hips quats are 175-bind-relative; needs a Mixamo-rest clip variant). The v14 player code is correct as landed; the variant lands as a follow-up clip-data update.

Source handoff: `handoffs/HANDOFF-fight-move-proof-v14-2026-11-23.md`. Full detail: `~/workspace/arcade-fight-move-2k26/lane-proof-v14/HANDOFF.md`.

Mirror standing: renders are L/R-mirrored vs the real games; Mars's ruling + proof sign-off still pending. Nothing was flipped.
