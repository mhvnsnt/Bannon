# Measurement note — 2026-12-06 (blood lane, #595 leftovers)

## 40944 Rope Walk — feet-offset refinement: DONE, staging confirmed unchanged

Root-path analysis of the retargeted clips (`assets/moves/2k26/clips-animit-retargeted/moves/animit_40944__030.json`,
`__040.json`) under the CSV corrected staging (origin `[1.581, 0, 1.981]`, solver yaw 130, glTF yaw 230):

- Attacker root t=0 at ring `(1.235, 2.542)`, y=1.468 — on the top pad (pad top 1.45). Drops to the mat by t=0.33.
- In-ring phase t=0.33–1.93: attacker on the mat at the rope line, dRope **0.02–0.15 m**.
- t=2.07+: exits past the apron (z to 3.43), standing on the floor.
- Receiver root stays in-ring on the mat, (1.56–1.79, 1.66–2.07), y=0 throughout. Both variants near-identical.
- CSV "feet-to-pad 1.176 m" is CONFIRMED as a number (root-based 1.20 m) but is the **wrong metric** for a rope walk:
  the feet belong on the rope, and 1.2 m along the rope from the corner pad IS the walk itself. Correct metric
  (feet-to-rope-line) passes at 0.02–0.19 m in-ring. No staging change.
- Deliverable: `pairs-animit/animit_40944__030.json` and `__040.json` with `_staging.ring` (zone
  CORNER-TURNBUCKLE, origin `[1.581, 0, 1.981]`, yaw 130), and the two `ring_staging.csv` rows' fix field
  annotated with the refinement.

## 4022 residual 39 bad frames: STANDS, no change

Pair file `pairs-animit/animit_2k26_suplex_8.json` `_staging.ring.fit.rec_strip`: bad_joint_frames 39,
frames_with_bad 13, x_min 2.894, x_max 6.064; pair body span 3.17 m exceeds the strip width 3.06 m by 0.11 m.
The measure lane's FK pipeline (`measure_ring.py`, `source_fk`, `MEASUREMENTS.md`) is not recoverable from
either repo (code search 0 hits) and the pair files carry no foot positions, so the FK optimisation cannot be
re-run from what is in hand. Moving the origin on a hunch would be guessing. Follow-up: re-run the FK
optimisation when the tooling is recovered, or non-rigid engine carry-steering per the #595 note on 55257.

## Announce-table / ring-steps / ladder / ramp slope: STILL UNMEASURED

Re-verification searches run 2026-12-06 (all negative, recorded in `2k26-staging.json` gaps_and_caveats):
arena dir full listing, ArenaDefinition `.jsfb` files, arena-defs JSONs, `wwe2k26-game-area-collisions.json`
(field semantics unverified — refused to build on it), move-map table moves (33 rows, file-known but no
ring-anchored staging), bf52 catalog (no ladder, no table placement), entrance GLBs probed (Bray Wyatt house
scenery, a vertical lift bucket, a curtain — no ramp). `arena2k26.glb` is not in either repo.

Ramp chord constraint (endpoints only, NOT the walk-surface slope): stage deck top y 0.355 at z -13.0,
ramp foot y~0 at z -6.05, run 6.95 m, rise 0.355 m → chord slope 0.051 (2.9°). `ramp_slope` stays UNMEASURED.
