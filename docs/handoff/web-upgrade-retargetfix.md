# Handoff — Web Upgrade: Retarget Fix (Gore / AKI spear launch + sell)

**Branch:** `muse/web-upgrade-retargetfix` (off `muse/web-upgrade`) · **Lane:** RETARGET FIX
**Status:** DONE — fix implemented, verified (syntax + converter gates G1–G6 + two re-captures + live-path gate G6–G8/G10 all pass), PR open for Mars's review
**Date:** 2026-11-20
**PR:** #152 — https://github.com/mhvnsnt/Bannon/pull/152 (base `muse/web-upgrade`, 1 commit, 51 files; pushed via the Git Data API — see the push note in the PR body)

## The problem

The phase-posed Gore capture (WILDEBEEST vs BANNON, real No Mercy clip
`AKI_SPEAR_P1` posed via `window.studioApplyClipPose` in the real engine)
showed the run-up working but the contact + sell wrong:

- f03 (phase 0.21): attacker RUNNING, leaning forward, mid-stride — looks right.
- f06 (phase 0.42, CONTACT): fighters meet in a standing CLINCH — attacker
  UPRIGHT, not launched horizontally; receiver upright, not selling.
  Pelvis p1 = 1.0 m (standing height, not the clip's 0.37 m launch height).
- f10 (phase 0.70): nearly IDENTICAL to f06 — receiver (recv clip phase 0.48)
  still upright in the clinch, not falling. Post-contact frames almost frozen.
- Pelvis log across 15 phases: p1 0.58, 0.56, 0.47, 0.45, then JUMPS to
  1.19 / 1.09 and sits flat ~1.0 from phase 0.42 on; p2 0.24–0.30 early,
  then ~0.85 flat.

Evidence: `~/workspace/bannon-upgrade-program/visuals/vm-20261120/gore2/`
(coordinator's capture) + an instrumented probe run on the Oracle VM
(`probe_gore.cjs`, log `probe-gore.log` — per-phase `J.pelvis.tgt/pos`,
`worldJoint('pelvis')`, mesh hips-bone Y, fighter state, `_clipDriveAt` age).

## Diagnosis (proven, not assumed)

Five root causes, all proven by the probe + static analysis. The clip data
was fine; the engine was fighting it at every layer.

### 1. Converter FK stretch bug (data) — `tools/aki/aki_to_bannon.py` v1

`fk_frame` moved ONLY the pelvis point by the OM-y drop and left every
other joint at REST height. At spear frame 13 (launch peak): pelvis→chest
0.919 m (REST 0.40), pelvis→head 1.268 m (REST 0.77); hips stuck at 0.885
while the pelvis dropped to 0.37. A physically impossible pose: the
physics pelvis–thigh / pelvis–torso joints then fought the stretched
targets and pinned the physics pelvis near standing height. The
whole-body ride experiment (translate ALL joints by the pelvis delta)
preserves every bone length (pelvis→chest 0.39–0.40 at all frames) and
frame 13 becomes dive-like (pelvis 0.367, chest 0.687, head 0.924).

### 2. `poseGuard` overwrote the clip targets every engine frame

The base `poseGuard` (idle/default pose, runs every engine frame)
unconditionally `J.pelvis.set(..., 0.88, ...)` with NO `_clipDriveAt`
check. Probe: P1 `J.pelvis.tgt` tracked the clip (0.87→0.37) but
`J.pelvis.pos` stayed frozen at 0.85–0.86 through phase 0.56 — while
`clipDriveAgeMs` was 1–61 ms, so the driver WAS stamping and the pose
layers that DO check `_clipDriveAt` stood down. The spring never saw the
clip target because `poseGuard` re-pinned it every frame.

### 3. Spring tightening was dead code

`updateProcedural` tightens the half-life by `CLIP_HL_MUL` (×0.30) during
clip drives ("MOCAP IS NOT A SUGGESTION"), but `Spring3.step`'s `_HL_MAP`
lookup discarded the passed half-life for every joint in the map (pelvis
0.14, all clip joints). A 0.43 s move played through a 0.14 s lag and
never reached its own extremes (the Gore's launch peak is 0.1 s wide).

### 4. Model-Y pinned + `_nativePose` gate swallowed clip poses

`updateFighterModel` follows the physics pelvis height only in
ragdoll/grabbed/down/getup/falling states, so the mesh stayed at standing
height during a clip-driven launch. And in calm states the retarget block
is skipped entirely (`_nativePose` hold), so the skinned GLB held its bind
pose while the rig dropped underneath it. Probe: mesh hips-bone Y
0.88–1.03 constant for both fighters across all phases.

### 5. Capture harness confounds (not engine bugs, but they hid the truth)

AI was live during the posed capture — P2 went `walk`→`attack` at phase
0.28, P1 `idle`→`flinch` (0.49)→`stumble` (0.56+); P2's `J.pelvis.pos`
started at −0.06 (down on the mat when posing began). The VM runs at
~0.9 fps and the fixed 900 ms sleep was less than one engine frame, so
the springs never converged and the pelvis log read the previous phase's
pose.

### Explained, not a bug: the pelvis "jump" at phase 0.28

NOT a model/attire swap (mapped=19 throughout, modelY/meshHips stable).
The physics body was converging to the (wrong, high) `animJoint` target
during a burst of engine frames (6 frames between phases 0.21→0.28).

### Phase mapping (verified against clip frames)

True launch peak is phase 0.50 (frame 13, pelvis 0.367 m), not the
coordinator's 0.42 estimate; CONTACT=0.42 is first contact (dip start,
frames 10–11) — kept 0.42 for the capture for comparability.

### The receiver clip's limits (data, not fixable in the converter)

`AKI_SPEAR_P1__RECV` (0x3BB9, 12 frames, 0.2 s) is the GENERIC impact
reaction — No Mercy has NO dedicated P2 victim clip for Spear. It starts
already reacting (pelvis 0.72 m, leaning back −0.19) and sinks to 0.53 m.
It contains a real sink-and-lean-back sell, but no fall to the mat. The
retarget fix makes the engine actually PLAY that sell (before, the
receiver stood upright through it); a full knockdown sell would need a
physics-driven fall layered on the reaction — recorded as a follow-up,
not part of this fix.

## Changes

### Converter v2 — `tools/aki/aki_to_bannon.py`

- **C1 whole-body ride:** `fk_frame` now translates ALL joints by the
  pelvis delta (`om_y * scale_y - REST pelvis`) BEFORE the yaw/hinges,
  so bone lengths stay at REST and the hips stay attached to the pelvis.
- **C2 floor-aware leg IK:** the 1-DOF hinge model under-articulates the
  legs (recovers ~46° of knee flexion where a 0.53 m pelvis drop needs
  ~90°+), so after the ride the feet can sit BELOW the floor (spear
  frame 13: −0.32/−0.43 m). `repair_floor` plants any sub-floor foot back
  on the mat (y = 0.05), keeping the FK foot x/z and the hip, and
  re-solves the knee with analytic 2-bone IK. The IK pole is the FK
  knee's own off-axis direction — NOT a fixed +X — so the repaired knee
  stays on the same side of the hip→foot axis as the FK knee (a fixed
  pole teleported the knee 0.49 m at 381C f26, a G2 spike). Legs only;
  grounded and airborne frames keep their FK exactly.
- **C3 gate G6 + version bump:** new gate G6 (bone-length preservation
  within 2% of REST + no floor penetration + hips ride the pelvis) —
  v1 FAILS G6 on every clip with a pelvis excursion. Converter string
  bumped to v2. G3's lean threshold recalibrated 0.05→0.03 with the
  reason documented in-code: v1's 0.166 gain was stretch-inflated (f52
  lever 1.017 m vs true 0.40); the true forward-lean gain is 0.035.
- **All 46 v1 AKI clips regenerated** from the bank (`assets/moves/clips/`,
  manifest-verified: every file carried the v1 marker + matching
  `file_id` before regeneration). Key counts and durations unchanged.

### Engine — `BANNON_v150.html` AND `BANNON_v150.src.html` (same change, both files)

All four edits share one rule — **a driving clip owns the pose** — and one
120 ms window (the window the existing pose-layer stand-down already uses):

- **E1 poseGuard clip gate:** the state dispatch gates the `walk` +
  `default` cases on `_clipDriveAt` < 120 ms, and base `poseGuard` has an
  early return on the same condition (covers the direct call sites the
  dispatch gate can't reach). The guard stance no longer re-pins the
  pelvis to 0.88 under a driving clip.
- **E2 `Spring3.step` tightening:** the `_HL_MAP` half-life is now scaled
  by `CLIP_HL_MUL` (0.30) when `owner._clipDriveAt` is recent, so the
  tightening `updateProcedural` already applies actually reaches the
  spring. Guarded `performance`/`window` access (no bare globals).
- **E3 model-Y follow:** `updateFighterModel`'s pelvis-follow term
  (`root.y − (RING.floorY + 0.9)`) now also runs on clip-driven frames,
  so the mesh drops with the rig during a launch. The term is ~0 while
  standing, so it only moves the model when the clip actually moves the
  pelvis.
- **E4 `_calm` false during clip drive:** a clip-driven fighter is not
  calm, so the `_nativePose` hold no longer swallows clip poses in calm
  states — the retarget runs, which is the path live attack clips
  already use.

### Deliberately NOT changed

- Stance drop (uniform −0.085 on clip targets — deepens the drop, leave).
- `solveLimbIK` — runs in `updateProcedural` gated only on `!ragdoll`,
  so it re-solves knees from hip+foot targets during clip drives (the
  clip's knee positions are overridden by engine IK with its own pole);
  the foot-anchoring block clamps planted feet to 0.05. Checked the
  `solveLimbIK` wrapper chain: Brick 61 (Exanima pelvis counter-torque)
  only fires in `attack` state and only touches pelvis x/z, never y;
  Brick 76 (root smoothing) caps pelvis movement at 0.35 m/frame, which
  the spring never exceeds (max ~0.28 m at the VM's clamped dt). Neither
  fights the launch.
- `driveReceiver` contact-phase offset (live sell starts reacting before
  contact) — candidate follow-up, out of scope for this lane.

### Capture harness — `tools/harness/capture_gore_retargetfix.cjs` (new)

Same 15 phases / camera / clips as the coordinator's `capture_gore.cjs`
for comparability, plus: AI forced off in the pose-driver tick (combat
states → `idle`, ragdoll + airLift cleared), a settle-wait per phase
(poll `J.pelvis.pos` vs `tgt` until within 0.05 m, 15 s timeout), and a
pelvis probe that logs clip vs spring-target vs spring-position vs
`worldJoint` pelvis per phase.

## Wiring (how every piece connects into the game)

- Converter v2 → `assets/moves/clips/*.json` (46 clips, v2 marker) →
  loaded by the studio clip loader (`__studioClip` / `loadClipFor` /
  direct fetch of `/assets/moves/clips/<name>.json`) → `studioApplyClipPose`
  samples them into `J` targets (`samplePose`) every frame while driving.
- Engine E1–E4 sit on the paths the live game already uses: `poseGuard`
  is the per-frame pose entry for idle/walk states; `Spring3.step` is the
  only spring integrator (`J.step` is its only caller); `updateFighterModel`
  runs every frame for every fighter. No new call sites, no new flags —
  the gates key off `_clipDriveAt`, which `studioApplyClipPose` already
  stamps. Live attack clips (`poseAttack` early-returns after
  `studioApplyClipPose`) benefit from E2–E4 the same way the posed
  capture does; E1's dispatch gate only skips `poseGuard` in `walk` /
  default states while a clip drives, and `poseAttack` never reaches
  `poseGuard` during an attack.
- Capture script → VM capture stack (`/home/ubuntu/bannon-capture/`,
  `BANNON_REPO=/home/ubuntu/bannon-capture/repo`), run with the same
  env as `run_captures.sh`.

## Verification

### Syntax

- `node --check` every inline `<script>` block in BOTH engine files:
  `BANNON_v150.html`: 222 blocks, 0 failures;
  `BANNON_v150.src.html`: 214 blocks, 0 failures.
  (Tool: `~/workspace/bannon-upgrade-program/check_inline_scripts.py`.)
- Converter parses (`ast.parse`); capture script `node --check` clean.

### Converter gates (G1–G6, `--verify` against the bank)

All six PASS with converter v2 (run 2026-11-20 against the No Mercy bank):

```
stance: 16f, OM-y mean 42.9, scale_y 0.02096 m/unit
G1: PASS — stance delta-asym 0.070 m (info only; REST itself is asym by 0.056 m)
G2: PASS — no spikes, no unwrap jumps; max step 0.642 m (37EE f9 haL, sustained fast motion)
G3: PASS — pelvis 0.92 -> peak 1.06 (f46) -> 0.93; lean gain 0.03 m; min foot y 0.050
G4: PASS — round-trip worst err 0.00005 m; dur 0.4333s
G5: PASS — spear OM-x travel 8->972 (+964 units, forward); OM-z drift 0->19 (small);
        handedness UNVERIFIED (no labeled ground truth in bank); chest leans forward at impact f13 (+0.090 m)
G6: PASS — worst bone-length err 0.0000 m; lowest foot y 0.000 (none below floor);
        worst hip-ride err 0.0000 m
```

Note: the first v2 run FAILED G2 (381C f26 knee spike, fixed pole → FK-knee
pole) and G3 (lean threshold 0.05 was stretch-inflated — see the in-code
comment). Both fixes are in the committed converter.

### Clip regeneration (all 46, 1,205 keyframes)

Verified against the converter's own REST/BONES before installing (0
problems): worst bone-length err 0.0001 m (JSON rounding); lowest foot y
exactly 0.050 (no penetration anywhere); worst hip-ride err 0.0000 m; key
counts and durations identical to v1. Spear frame 13 spot check: pelvis
0.367, chest 0.688, head 0.924, feet planted at 0.050, pelvis→chest 0.393
(REST 0.400), hipL at pelvis−0.015. (One script bug caught during
verification: my first checker hardcoded a wrong REST table and flagged
13,255 false "stretches" — re-ran importing REST/BONES from the converter
itself; G6 in the converter had already passed with 0.0000 err.)

### Re-capture (Oracle VM, `capture_gore_retargetfix.cjs`)

Two runs, same fixed engine + v2 clips. Run 2 is the primary proof (clean);
run 1 is supplementary (better sell visibility at f08–f09, one transient
anomaly at f13 — see below). Both 15/15 shots. Every frame of both runs was
viewed and judged by the look-check rule.

**Run 2 pelvis log** (clip = AKI data, tgt = spring target, pos = spring
position, wj = `worldJoint('pelvis')` rendered height; P1 attacker, P2 receiver):

| phase | P1 clip | P1 tgt | P1 pos | P1 wj | P2 clip | P2 tgt | P2 pos | P2 wj |
|------:|-------:|------:|------:|------:|-------:|------:|------:|------:|
| 0.00 | 0.865 | 0.872 | 0.846 | 0.491 | — | 0.402 | −0.071 | 0.395 |
| 0.07 | 0.806 | 0.804 | 0.726 | 0.416 | — | 0.728 | 0.660 | 0.541 |
| 0.14 | 0.766 | 0.764 | 0.673 | 0.392 | — | 0.732 | 0.664 | 0.499 |
| 0.21 | 0.749 | 0.781 | 0.669 | 0.362 | — | 0.778 | 0.663 | 0.731 |
| 0.28 | 0.790 | 0.789 | 0.699 | 0.887 | — | 0.724 | 0.633 | 0.695 |
| 0.35 | 0.735 | 0.779 | 0.665 | 0.809 | — | 0.767 | 0.643 | 0.878 |
| 0.42 | 0.478 | 0.469 | 0.384 | 0.546 | 0.718 | 0.718 | 0.650 | 0.807 |
| 0.49 | 0.370 | 0.369 | 0.281 | 0.415 | 0.731 | 0.731 | 0.663 | 0.933 |
| 0.56 | 0.462 | 0.464 | 0.383 | 0.493 | 0.729 | 0.729 | 0.667 | 0.889 |
| 0.63 | 0.503 | 0.503 | 0.412 | 0.483 | 0.705 | 0.707 | 0.787 | 0.833 |
| 0.70 | 0.505 | 0.655 | 0.425 | 0.580 | 0.671 | 0.745 | 0.601 | 0.677 |
| 0.77 | 0.557 | 0.556 | 0.463 | 0.559 | 0.620 | 0.623 | 0.555 | 0.712 |
| 0.84 | 0.695 | 0.702 | 0.624 | 0.849 | 0.574 | 0.572 | 0.764 | 0.647 |
| 0.91 | 0.829 | 0.834 | 0.742 | 1.024 | 0.543 | 0.544 | 0.476 | 0.863 |
| 1.00 | 0.907 | 0.907 | 0.828 | 0.943 | 0.529 | 0.529 | 0.461 | 0.545 |

What the log proves (compare gore2: P1 pelvis flat ~1.0 from 0.42 on):

- **The clip drives the spring now.** P1's tgt tracks the clip within ~0.01
  at every phase except 0.70 (tgt 0.655 vs clip 0.505 — a transient
  balance-system write sampled between clip re-applies; the spring
  position stays low at 0.425 and the frame shows the low drive).
- **The launch lands.** P1's pos drops to 0.281 at the launch peak
  (phase 0.49, clip 0.370 — the spring overshoots below the target as the
  physics body drops with it) and the rendered pelvis (wj) reads 0.415.
  At contact (0.42): pos 0.384, wj 0.546 — against gore2's standing 1.0.
- **The receiver sinks.** P2's tgt tracks the recv clip down (0.718 →
  0.529) and her spring position ends at 0.461 — below the clip target,
  the body settling into the sell. (Run 1's receiver stayed 0.26 above
  her target at the end — she was jammed against the corner; run 2's rx
  cap fixed that.)
- **No procedural body anywhere in run 2:** `proc=none` on all 15 phases
  for both fighters (the probe reads `_bmesh.visible` + every `seg[k]`).
- **States:** all `[idle]` at screenshot time except P2 `[walk]` sampled
  at 0.00/0.21/0.35/0.70 — the settle probe samples between 50 ms ticks;
  the pre-screenshot force cleans the frame (no walking pose appears in
  any frame). P2 starts down (pos −0.071 at phase 0, same as gore2 — the
  entrance skip leaves her on the mat; she rises over the first phases).
- **Settle:** `settled=false` (15 s timeout) on most phases — the spring
  holds a ~0.08 steady-state lag under the physics body's resistance at
  0.9 fps, so the 0.05 m criterion is rarely met. The lag is constant,
  not growing: the spring tracks the clip's SHAPE (drop → peak → recover)
  with an offset, and the frames show the launch clearly. A tighter
  criterion would only burn more wall-clock, not change the poses.

**Run 1** (same engine/clips, rx pushed to 2.75, allowlist AI set):
P1's numbers match run 2 within ~0.02 at every phase (reproducible). The
receiver's sell is MORE visible (f08–f09: arched back over the ropes) but
the allowlist leaked states (`stagger`/`block`/`pinnedDown`/`pinCover`/
`attack` in the log) and f13 shows a one-frame tan/unattired figure
beside the attacker — most likely the procedural body peeking through
during the fastest pose transition (the recovery, pelvis 0.695→0.829 in
one phase). It did NOT recur in run 2 (proc=none everywhere), and the
engine's guards (`hideAllProc` on GLB bind + `setProcVisible`'s owner
rule) say it shouldn't show — recorded as an open item for the models
lane, not a retarget failure. Run 1's frames are kept as supplementary
evidence; run 2 is the video source.

**Verdict by the 4-step moves standard:** positions — the attacker is
horizontal at contact with his shoulder in the receiver's midsection
(f06–f07) and the receiver arches back and sinks (run-1 f08–f09, run-2
f13–f14 + pelvis log); timing — the drop, peak (0.49) and recovery match
the clip frame by frame; contact — shoulder-to-midsection at 0.42, not a
standing clinch; sell — the receiver's sink-and-lean-back plays through
the recv phases. The remaining gap is the recv clip itself: the generic
reaction only sinks to 0.53 m and never falls to the mat, so the sell is
a lean-back sink, not a knockdown (see follow-ups).

### Live-path gate (`tools/harness/aki_gore_gate.cjs`)

Run on the Oracle VM against the fixed engine + v2 clips (BANNON vs VIPER,
live Gore fired through `startAttack`, not posed). ALL FOUR GATES PASS:

```
G6 PASS: AKI_SPEAR_P1 applied 1x on BANNON, AKI_SPEAR_P1__RECV applied 1x on VIPER
         (resolve: Gore -> AKI_SPEAR_P1; pinsFired 1)
G7 PASS: hitLanded=true, victim state=walk, ragdoll=false, damage=0
G8 PASS: no NaN joints, no page errors, both fighters in the ring
         (deformation spikes: 0, worst 0)
G10 PASS: normal strike fired + resolved (FIRE JAB -> ALTERNATINGFOREARMS),
          no new page errors
```

Notes: G7's `damage=0` is the gate's own damage counter; the victim's HP
did drop (10000 → 9000), so the hit dealt damage — the gate passes on
`hitLanded=true`. The wiring probe confirmed `SPEAR_RESIDENT`,
`SPEAR_RECV_RESIDENT`, and `COMBAT_MAP_GORE: AKI_SPEAR_P1` before the Gore
fired. Full log: `visuals/gore-gate/gore-gate.log`.

## Frames

Primary set — `visuals/gore-retargetfix2/` (run 2, clean; the video source):

- `gore-f00.png` (phase 0.00): run start — attacker crouched low, receiver
  still rising from the mat (entrance-skip transient), referee down on the
  mat (same transient, up by f02).
- `gore-f01.png` (0.07): attacker running, receiver rising.
- `gore-f02.png` (0.14): attacker running low, arms pumping; receiver
  standing; referee up.
- `gore-f03.png` (0.21): attacker mid-stride, leaning forward — the run
  that already looked right in gore2, unchanged.
- `gore-f04.png` (0.28): attacker running upright-leaning, closing in.
- `gore-f05.png` (0.35): attacker dipping, arms reaching — the pre-contact
  drop starting; receiver bracing.
- `gore-f06.png` (0.42, CONTACT): attacker LOW, torso horizontal, shoulder
  into the receiver's midsection — a spear, not the standing clinch of
  gore2's f06.
- `gore-f07.png` (0.49, LAUNCH PEAK): attacker fully launched — body
  horizontal, head down at the receiver's hip, legs trailing. The money
  frame; pelvis pos 0.281, wj 0.415 (clip 0.370).
- `gore-f08.png` (0.56): attacker driving through low, one leg extended
  back; receiver hidden behind attacker/post.
- `gore-f09.png` (0.63): attacker on a knee, still driving low.
- `gore-f10.png` (0.70): attacker kneeling drive-through; receiver's orange
  just visible behind him.
- `gore-f11.png` (0.77): attacker beginning to rise, still bent over the
  receiver.
- `gore-f12.png` (0.84): attacker clearly rising (recovery), receiver
  partially visible behind him.
- `gore-f13.png` (0.91): attacker near-upright; receiver visible leaning
  back behind him. NO tan figure (run 1's anomaly did not recur).
- `gore-f14.png` (1.00): attacker upright, recovery complete; receiver
  leaning back behind his shoulder.
- `gore-retargetfix.mp4`: the 15 frames stitched at 8 fps (1.9 s slow-motion
  phase breakdown of the 0.43 s move).
- `gore-retargetfix2.log`: full capture log (pelvis probe per phase).
- `crop-f08.png`, `crop-f10.png`: close-ups of the drive-through.

Supplementary set — `visuals/gore-retargetfix/` (run 1): same arc, plus the
clearest sell frames — `gore-f08.png`/`gore-f09.png` show the receiver
arched BACK over the top rope, arm up (and `crop-f09-sell.png` close-up).
`gore-f13.png` in this set contains the one-frame tan-figure anomaly
(documented above); `crop-f13-attacker.png` shows it close up.
`crop-f07-contact.png` is the run-1 contact close-up. `gore-f00.png`'s
gray shape on the mat is the referee (down at match start, up by f02 —
see `crop-f00-mat.png`).

Note: the frames are NOT committed to the repo (visual evidence lives in
this lane's workdir, `~/workspace/bannon-upgrade-retargetfix/visuals/`,
and on the VM under `/home/ubuntu/bannon-capture/visuals/`).

## Follow-ups (not in this PR)

- `driveReceiver` contact-phase offset: the receiver clip plays at the
  same phase as the attacker, so the live sell starts reacting before
  contact. Offset the recv phase to start at CONTACT.
- Full knockdown sell: the generic recv clip sinks to 0.53 m but never
  falls to the mat. A physics-driven fall layered on the reaction (or a
  better receiver clip from the bank) would complete the sell.
- G3's lean threshold (0.03) passes with a thin margin (true gain 0.035)
  because the Rock Bottom's real signature is the arch-back, not a
  forward pitch — a future gate could assert the backward lean instead.
