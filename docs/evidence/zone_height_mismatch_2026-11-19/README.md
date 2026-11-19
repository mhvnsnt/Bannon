# ZONE_HEIGHT_MISMATCH: root cause, fix, and triage of TELEPORT / INTERPENETRATION (2026-11-19)

Base: `main` @ `682cf771`. Live build: `BANNON_v150.html`. The same edits went into `BANNON_v150.src.html` (see the note on build drift below).

## How it was measured (the workflow)
1. `tools/harness/smoke.cjs`, unmodified, run before and after. It is the detector that raised the three flags.
2. `tools/harness/zone_truth.cjs` (new in this PR) does the triage step the failure matrix asked for. Before the first fighter is
   built, it turns `zone` and `zoneY` into accessors on `Fighter.prototype`, so every write, including the constructor's,
   records the source line that made it. It samples zone, zoneY, `_smoothZoneY`, `_zoneHold` and `root.position.y` every frame.
   It also measures the visible symptom: inside the ropes, not ragdoll or airborne, with the body root more than 0.15 m below the mat.
   `--trace-z` attributes every `z` write on a walkout body on the apron, and on a fighter `BANNON_ENTRANCE_SEQ.hold()` parked.
3. Box setup: system Chrome (`--chrome /usr/bin/google-chrome`, ANGLE SwiftShader). Files a sparse checkout lacks come from
   GitHub at HEAD (`--remote`, through `gh api`, cached in the OS temp dir, deleted on exit). For smoke.cjs, the same
   remote serving and Chrome path came from a test-only `node -r` preload that is not committed. The harness file itself was not edited.

## ZONE_HEIGHT_MISMATCH: root cause (measured, writer-attributed)
In `zone_truth_before.txt`, every mismatch episode during a normal match was written by **the walkout (`BANNON_WALKOUT`)**:
- `begin@57181` sets `zone='FLOOR'`. The last `zoneY` write is still the constructor's `0`, so the result is `zone=FLOOR zoneY=0`.
  This is the exact smoke line `BANNON zone=FLOOR expects y=-0.85 but zoneY=0.000`.
- `step@57210` sets `zone='APRON'` while `zoneY` is still the FLOOR `-0.85`.

The walkout writes **`f.y`**, and nothing that places the body reads it: `root.position.y = RING.floorY + zoneY`, eased by the
`_smoothZoneY` delta. Zone and height therefore disagreed until `updateZone` caught up one engine frame later. That is one
sample at 60 fps, but about 3/200 smoke samples at the box's 5 fps.

**Visible consequence:** the height ease started a frame late and from the wrong value. The walkout also keeps walking at 1.6 m/s
during the 6/s ease, and `coupleRopes` treats an APRON body as RING (the v98 zone patch), so its rope spring pulls the body
**inward**. Together, these carried the body **inside the ropes while its root was still 0.63 → 0.15 m under the mat**
(before: about 5 samples every entrance, worst −0.46 to −0.63 across runs). `--trace-z` measured +0.755 m of that inward pull coming from `coupleRopes`.

## Fix (additive, no offsets, no tolerance change)
- The walkout writes the canonical `f.zoneY = zoneY(<zone>)` together with every `f.zone` write (`begin`, RAMP, APRON, RING,
  `release`). The `f.y` writes stay, because two readers use them (the BANNON_FOOTIK airborne test and the combat-phase "fighter is in the ring" test).
- APRON phase: **finish the climb before going through the ropes.** The walker holds on the apron edge until the eased
  height reaches the apron (|_smoothZoneY − ZONE_Y.APRON| ≤ 0.05), and is kept there against the rope spring. Only then does
  it walk in. The existing 12 s entrance ceiling still bounds it.
- The same zone-without-height pattern in three other writers now sets zoneY as well: `BANNON_SHOW` entrance placement,
  its "GET IN THE RING" / "SKIP" handoffs, and the Hell-in-a-Cell roof fall.

## Result
| | before (main 682cf77) | after |
|---|---|---|
| smoke.cjs ZONE_HEIGHT_MISMATCH | 3/198, 3/207 | **0** in 4 of 4 runs |
| zone_truth mismatch episodes, normal match | 2 (walkout begin + APRON step) | **0** from the walkout |
| in-ropes body below the mat (zone_truth) | about 5 samples every entrance, worst −0.46 to −0.63 | **0** |
| walkout APRON climb | crosses the ropes at root −0.46…−0.15 | climbs at z=−2.75 (outside the ropes) and crosses at root ≥ −0.04 |

## What this does NOT fix (measured, left open on purpose)
1. **The drawn GLB ignores zone height in standing states.** `updateFighterModel` places the model at an absolute ring-mat
   height, and the native-pose snap aims at `RING.floorY`, not `RING.floorY + zoneY`. Standing on the FLOOR (x=4.8), the
   body root is at −0.85 and the GLB feet are at **+0.10 to +0.52**, so he floats beside the apron
   (`floor_stand_side_before.png`). CLAUDE.md already notes this as a latent bug. A prototype that added the zone height to
   the model fixed the floor case (GLB feet −0.75 = floor + 0.10 sole). It was **withdrawn from this PR** because the
   entrance ramp (top ≈ −0.13) and stage deck (top ≈ +0.80) sit in zone `FLOOR` (−0.85). With the model following the zone,
   every walkout would draw him 0.72 m into the ramp. That fix needs a real surface height for the entrance set first.
2. **Animated apron climbs** (`poseApronTransition`, from `zoneAction` / run-ins) commit `zone` to the destination at the
   start and ease `zoneY` over the climb. zone_truth caught this for 1–8 frames on a run-in (ZEPHYR) and on a scripted floor
   stand. This is a designed animation, not a desync, but smoke.cjs will flag it whenever a climb lands on a sample. The
   check was **not** changed. The owner decides whether the check learns `state==='apron'` or the transition commits zone at the end.

## TELEPORT: mostly legitimate placements, plus one real defect
Every jump was correlated with state, held, entering and phase (`zone_truth_*.txt`):
- `(−2.2,0) → (0,−10.7)`: `BANNON_ENTRANCE_SEQ.hold()` parks the waiting man behind the curtain. This is a deliberate set.
- `(0,−1.93) → (0,−10.7)` with `entering=true`: walkout `begin()` places him on the stage. This is a deliberate set.
- `(0,−1.95) → (±2.2,0)`: hold released and the corner restored. This is a deliberate set.
- **`(0,−10.7) → (0,−2.16)` while still held: REAL DEFECT.** `--trace-z` shows `Fighter.updateZone@32296`, the v98 ring
  boundary clamp, yanking the parked man back to the rope line one frame later (dz +16.46 across two holds). `hold()` leaves
  `zone='RING'` and does not set `_entering`, so the clamp applies. `coupleRopes` then pulls him in to z≈−1.93 (40 writes).
  The "waiting behind the curtain" man is actually standing, **invisible**, at the near ropes.
- Run-in moves (ZEPHYR) and the harness's own scripted floor placements make up the rest.

So the check is wrong for the deliberate sets, and the engine is wrong for the clamp yank. Neither is fixed here.

## INTERPENETRATION: the same root as the clamp yank, plus pins
- `0.000 m` at the walkout start: `begin()` puts the walker at (0, stageZ) on the same frame `hold()` parks the other man
  there. It lasts one sample.
- `0.03–0.15 m` as the walker enters: he walks **through the invisible held man** the clamp left at z≈−1.93. This is real,
  and it is caused by the hold/clamp defect above.
- `pinCover` samples: a pin cover is a two-body state the check does not treat as a grapple, so the check is wrong here.

## Build drift found on the way (not changed)
`node scripts/build_web.cjs --check` **already fails on main**. `BANNON_v150.html` has 62,605 lines and a fresh build from
`BANNON_v150.src.html` has 60,065, because about 2,540 lines of newer work were committed straight into the built file.
Rebuilding would delete that work, so this PR applies the identical edit to both files and does not rebuild. `dist/BANNON.html`
is not tracked; `android.yml` copies the stamped `BANNON_v150.html` to it at release time.

## Files
- `zone_truth_before.txt/.json`, `zone_truth_after.txt/.json`: full triage output (writers, episodes, teleports, series).
- `smoke_before.txt/.json`, `smoke_after.txt/.json`, `smoke_runs_summary.txt`: smoke.cjs before and after. The "rust aliasing"
  page errors are a flaky box/WASM effect: 714 of them on an unmodified-build run, 0 on others, and they are filtered from the `.txt`.
- `floor_stand_side_before.png`: open defect 1 (GLB floating on the FLOOR), side camera pinned for the frame only.
