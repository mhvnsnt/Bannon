# Bannon movement flop — DIAGNOSIS

**Date:** 2026-11-20 · **Lane:** diagnosis only (no fixes, no commits)
**Engine:** `BANNON_v150.html` (65,934 lines, branch `muse/playability-phone`, head e29a01a5)
**Complaint (Mars, 2026-11-20 ~13:20):** "they move like limp rag dolls or puppets on a little rope band flopped around they don't really move like real people or wrestlers."

**Verdict in one line:** Mars is right, and the cause is architectural, not a tuning bug — the
body is held up by *nothing but* per-segment velocity servos chasing laggy position targets
through three serial smoothing stages, with no joint stiffness, no balance controller, no root
motion, and a state-based stiffness system that is dead code. The flop is what this pipeline
*does*; it is not a defect in it.

## Headline measurements (live engine, phone viewport 412×915)

| # | Measurement | Value | What it means |
|---|---|---|---|
| 1 | **Idle torso fold** (physics lean, animated lean steady at ~9°) | **2° → 72° → 0.5°** in ~0.6 real game-s | Standing still, with no input, the torso topples forward until the chest is level with the pelvis, then the servo drags it back. The fold is gravity (0.14 s), the recovery is servo (0.44 s). |
| 2 | **Idle servo error** (Rapier body vs animated target, standing still) | pelvis **0.16 m**, chest **0.18 m**, hand R **0.39 m**, hand L **0.77 m**, foot L **0.33 m** (means) | The servo cannot hold a still pose: the visible body hangs 16–77 cm away from where the animation says it should be, doing nothing. |
| 3 | **Walk pelvis collapse** (animated pelvis height) | median **0.35 m** vs 0.92 m at idle | The GEN walk clip drags the pelvis target to knee height (see cause #7). The walk is a crouch-shuffle. |
| 4 | **Walk servo error** | pelvis **0.46 m**, hands **0.65 m**, feet **0.53 m** (means) | During a walk the visible body is more than half a metre behind its own animation. |
| 5 | **Strike hand lag** (spring error, right hand) | **0.16 m** mean, **0.56 m** p95 | The punching hand is 16 cm behind its target on average, 56 cm at worst — the punch is over before the arm arrives. |
| 6 | **CoM outside support** (walk) | **0.43 m** mean, **0.82 m** p95 | The centre of mass is nearly half a metre outside the feet on average — the body is falling, not walking. |
| 7 | **Foot slide** (planted-foot world speed, walk) | **1.0–1.2 m/s** mean | The planted foot skates at over 1 m/s instead of staying planted. |
| 8 | **Root motion during attacks** | **0.00 m** | Strikes do not move the body at all. |
| 9 | **Launch** (strike phase, vs a frozen opponent) | root **19.4 m** out of the ring, pelvis **10.8 m** in the air | Attacking a passive opponent launched the attacker out of the arena. The physics can explode, not just sag. |
| 10 | **Spring stage** (hand, strike) | **7 ms** lag (measured) vs 8 ms analytic | The spring is NOT the problem — it performs to spec. The servo stage is where the lag lives. |

---

## 1. The pipeline (what actually moves the visible body)

For the GLB model path (the one the player sees):

```
clip / procedural pose
  → Spring3 targets (J)            [critically-damped PD per joint]
  → animJoint                      [local → world via the KINEMATIC root]
  → stepAR velocity servo          [Rapier bodies, setLinvel toward RATE × error]
  → _arV (readJoint)               [Rapier translations + rotations]
  → retarget aim (worldJoint)      [bone aim at _arV positions]
  → bone slerp 0.4 limbs / 0.3 spine per rendered frame
  → visible GLB
```

Key facts about this pipeline:

- **There are no joint motors.** Zero `configureMotor*` calls exist anywhere in the file.
  The pose is held only by per-segment velocity servos (see cause #1).
- **The kinematic root drags everything.** `animJoint = root.localToWorld(J.pos)` — the
  pelvis target is where the *root* says it is, and the root is teleported by `move2D`
  (see cause #5).
- **The visible GLB reads raw physics.** The retarget reads `_arV` directly (L18130) and
  bypasses the `_physBlend` that keeps the procedural body clean during calm states
  (see cause #9).

---

## 2. Ranked flop causes

### #1 — The body is held up by nothing: spherical joints, no limits, no motors
**Location:** `buildAR` L15110–15147; `stepAR` L15148–15236.

Every joint in the Rapier body is SPHERICAL with **no limits and no motors**:
pelvis–torso, torso–head, shoulders, hips — and the elbows too (the code says
revolute but `_elbowSph=("sph"==='sph')` is always true, so elbows are spherical).
**Only the knees are revolute with limits** ([−2.6, 0.15]).

The only thing holding a pose is the per-segment velocity servo in `stepAR`:

| Parameter | Value | Location |
|---|---|---|
| Servo rate (RATE) | 30 /s (servo tau ≈ 33 ms, t90 ≈ 77 ms) | L15148+ |
| Velocity cap (CAP) | 22 m/s | L15148+ |
| Base drive gain k (RK_STAND, live) | **0.85** | L3168 (v42 fix; stepAR's 0.90 default at L15155 never applies) |
| Stagger multiplier | ×0.15 while `_staggerT > 0` | stepAR |
| Grabbed multiplier | ×`_grabHang` (0.45 default) | stepAR |
| Stamina scaling | k sinks toward 0.04 as stamina drains | stepAR |
| Angular servo (AROT) | 18 rad/s, cap 22 rad/s, deadzone 0.06 rad (~3.4°) | L15148+ |
| Linear deadzone | 0.018 m | L15148+ |
| Gravity comp | 0.16 m/s per call | L15148+ |
| Bodies | linear damping 0.8, angular damping 5.0, density 1, friction 0.85, restitution 0 | buildAR |

This is the literal "puppet on strings" Mars described: each body segment is an
independent free-floating rigid body, and the only connection between the
segments is a velocity command toward a target point. There is no muscle tone
(joint stiffness), no joint damping, no torque — nothing a real body has. When
the servo gain drops (stagger ×0.15, grabbed ×0.45, gassed → 0.04), the segment
is essentially free, and with gravity at −30 it falls 3× faster than on Earth
(see cause #8).

**Measured:** the servo cannot hold a still pose. At idle (clean set, staging
transient excluded, n=16): pelvis error 0.159 m mean / 0.228 p95, chest 0.182 /
0.263, right hand 0.391 / 0.603, **left hand 0.773 / 0.902**, left foot 0.333 /
0.574. The left hand's physics body sits on the WRONG SIDE of the torso
(_arV x ≈ +0.4 vs target x ≈ −0.32, a 0.71 m X-offset; not a left/right swap —
it matches neither hand's target) and wanders. The chest sits 0.174 m BELOW its
target (gravity sag). And the torso folds: physics lean swings 2.4° → 71.9° →
0.5° over ~0.6 real game-seconds while the animated lean holds steady at
8–10° — the torso topples forward until the chest is level with the pelvis
(dV goes negative), then the servo drags it back. Frame: `evidence/frames/shot-idle.png`.

### #2 — Three-stage lag cascade: the body is ~150–200 ms behind its own intent
**Location:** Spring3 L3394; stepAR L15148; bone slerp L18130.

Every joint target passes through three serial smoothing stages, each adding lag:

| Stage | Pelvis (tau) | Limbs (tau) |
|---|---|---|
| Spring3 (half-life 0.14 pelvis/chest, 0.05–0.09 limbs) | 22.3 ms | 8–14 ms |
| stepAR velocity servo (RATE 30) | 33.3 ms | 33.3 ms |
| Bone slerp (0.3 spine / 0.4 limbs per frame @60fps) | 46.7 ms | 33.3 ms |
| **Total tau sum** | **~102 ms** | **~74 ms** |
| **Time to 90% of a step target** | **~150–200 ms** | **~130–170 ms** |

A wrestler's jab takes ~150–250 ms from shoulder to extension. The body takes
150–200 ms just to *reach* 90% of where the clip says it should be — the punch
is over before the arm arrives. That is the flop: every motion is a slow,
smeared echo of the authored move.

**Measured:** the spring stage performs TO SPEC (hand spring lag 7 ms measured
vs 8 ms analytic — see §4.3), so the cascade's lag lives in the servo + bone
stages. Cross-correlation of pelvis target → rendered pelvis during walk:
**88 ms lag** (corr 0.654, calibrated). Servo error during walk: pelvis 0.457 m
mean / 1.041 p95, hands 0.653 / 1.288, feet 0.533 / 1.040. During strikes:
right hand 0.699 / 1.122. The visible body is 0.5–1 m behind its targets
during ordinary movement.

### #3 — The state-based stiffness system is dead code
**Location:** `_HL_MAP` L3439 (the killer); state half-lives L5146–5153; `_JHL` L5172+;
`CLIP_HL_MUL` L5155–5162.

The engine *has* a system that would make attacks snappy and stuns loose:

- State-based half-life: attack 0.045, walk/idle 0.065, hurt 0.11, stun 0.16, getup 0.11.
- v114 per-joint gradient `_JHL`.
- `CLIP_HL_MUL` ×0.30 clip tightening, commented "MOCAP IS NOT A SUGGESTION".

**None of it runs.** `_HL_MAP` (L3439) is a FIXED table that overrides everything
passed in for all 18 mapped joints: pelvis/chest 0.14, spineMid/spineLow 0.13,
head/neck 0.10, shoulders/hips 0.09, elbows/knees 0.07, hands/feet 0.05. An
attack moves with exactly the same lag as idle. The snap was designed, built,
and then bypassed by a hardcoded table.

### #4 — No balance controller during normal movement
**Location:** FOOT_PLANT L5087–5115; BALANCE_RECOVER L5122–5134; LIFTPHYS pendulum L11147–11159.

What exists runs **only in reaction states** (flinch/hurt/stun/stumble):

- FOOT_PLANT catch-steps: trigger 0.42 m COM drift.
- BALANCE_RECOVER upright pull: BALANCE_GAIN 0.9.
- The only real CoM-vs-support model is BANNON_LIFTPHYS's balance pendulum —
  **lifts only** (thN/phN normalised by the feet, 1.0 = edge of support polygon).

During walk/run/attack **nothing checks balance at all**. The pelvis is
kinematically placed by the root; the Rapier layer has no balance controller.
Contrast Gang Beasts, whose always-on active ragdoll is playable only because
of a hidden rolling sphere under the body (physics study, principle P5: "Keep
balance simple — a hidden simplification, never a full-body sim"). Bannon has
no hidden simplification — the body stays upright like a puppet because the
root is kinematic and the servo drags it to the target regardless of whether
the feet are under the centre of mass.

**Measured:** CoM-to-support distance (mass-weighted `_arV` CoM vs the segment
between the feet): idle 0.060 m mean / 0.228 p95 (already outside the feet
while standing still), **walk 0.428 / 0.815**, run 0.242 / 0.565, strike 0.194 /
0.334, getup 0.162 / 0.367. Physics lean (chest–pelvis): walk mean 43.7° /
p95 81.2°, run 44.3° / 80.4° — the torso spends locomotion folded far past
any human gait lean (~5–10°).

### #5 — No root motion; translation is a kinematic teleport
**Location:** `studioApplyClipPose` L20426; `move2D` L13107.

Nothing ever applies clip pelvis XZ to `f.x`/`f.z`. `studioApplyClipPose` only
sets Spring3 targets (local). Translation is `move2D`, which teleports the root
at 1.35 m/s walk / 2.43 m/s run (× SIM_PACE 0.88). The pelvis target is dragged
by the kinematic root — the feet don't drive the body, the body drags the feet.
Strikes don't move the body at all (except FLYING moves, which move x/z in
`poseAttack`). A real wrestler's step *is* the motion; here the step is a
cosmetic leg swing under a teleported torso.

**Measured:** root displacement during attacks: **0.000 m** over 6 attack frames
(FIRE JAB, LEO CROSS) — strikes do not move the body. Pelvis local X during
attacks: mean −0.066 m (the windup pull-back; no forward drive reaches the
root). Root speed during walk, once calibrated: ~0.64 m/s average (pacing back
and forth with idle gaps; ~1.1 m/s while actually in the walk state — roughly
the commanded 1.19 m/s, so the root speed itself is NOT the problem; the
problem is that the legs and the root are driven by different clocks — see
§4.6).

### #6 — Gait math: a 0.285 m toe-off snap on every walk step
**Location:** LOCO defaults L26708; `solveFootIK` L5581; walkPhase L5485, L5595–5600.

- Walk speed 1.35 m/s; walkPhase rate 6.2×(1+0.5) = 9.3 rad/s → cycle 0.676 s,
  stance (0.62) 0.419 s, body travel during stance 0.565 m vs LOCO stride 0.28 m
  → **0.285 m toe-off snap per step** (world-lock masks the slide but the leg
  over-extends 0.29 m backward, then the swing target jumps forward).
- Run: stride 0.504 m vs required 0.565 m → 0.061 m snap.
- `walkPhase` advances by TIME in the walk state (L5485), by DISTANCE only in
  the non-walk branch of `solveFootIK` (L5595–5600, π per 0.32 m) — the
  STATE_CLIP comment (L63968) claims distance coupling, but that only applies
  outside the walk state. The gait is a clock, not a walk.

**Measured:** stance-foot world speed (calibrated): walk left 1.03 m/s mean /
5.92 p95, right 1.24 / 4.83; run left 1.57 / 5.92, right 1.01 / 4.95. The
planted foot skates at ~1 m/s on average (p95 is inflated by the 0.26 m/frame
anti-seizure clamp — see cause #12). Step length: walk 0.38 m mean (vs LOCO
stride 0.28 m — the foot plants 0.1 m further apart than the stride parameter,
consistent with the toe-off snap). Cadence: walk 4.04 steps/s, run 3.25
(calibrated; expected ~2.96 for the 0.676 s walk cycle — the pacing direction
changes add extra plants).

### #7 — Mixed clip frames: the locomotion clips are pelvis-relative, everything else is engine-frame
**Location:** `samplePose` L20127; `loadClipFor` L35364; STATE_CLIP L63832+.

Clip survey (400 of 1,414 clips, 2026-11-20):

| Frame | Count |
|---|---|
| Engine-frame pelvis (y ≈ 0.86–0.94) — AKI moves, BOX_IDLE | 282 |
| Pelvis-zero (pelvis = [0,0,0]) — all GEN_ clips | 8 |
| No pose (bones-only) | 101 |
| Other | 9 |

The GEN_ locomotion clips (`GEN_WALK_FWD`, `GEN_RUN_FWD`, `GEN_IDLE_STANCE`,
`GEN_GUARD_HIGH`) are pelvis-relative: pelvis [0,0,0], chest y≈0.40, feet
y≈−1.04…−1.10, Z-swing ±0.48–0.62 (fore/aft in the clip frame = **lateral** in
the engine frame, where X is fore/aft). `samplePose` and `loadClipFor` do **no
frame conversion**. STATE_CLIP applies them at weight 1 via `studioApplyClipPose`.

If applied raw, the walk clip drags the pelvis target to ground level, the feet
1 m underground, with sideways swing. What saves the fighter from collapsing
(verified by inspection; telemetry will confirm which):

- The clip applies only intermittently (STATE_CLIP funnel comment: GEN_WALK_FWD
  applied 26 times in a run whose control had a 249-frame walk bucket).
- The Spring3 velocity cap (7 m/s) and the servo lag smooth the yanks into
  judder rather than collapse.
- `solveLimbIK` may rescue the feet after the springs.

BANNON's idle pick is safe by luck: his deterministic pick
(ACTION_IDLE_TO_STANDING_IDLE) is rejected by the 45° loop gate (338.8° leg
discontinuity), so he falls back to BOX_IDLE (engine-frame). VIPER picks
BOX_IDLE directly.

**Measured:** during walk the clip drives 93.5% of frames (clipFrac 0.935; run
1.000) and the pelvis target height averages **0.568 m** (vs 0.876 m at idle) —
the pelvis target is dragged 0.31 m down by the pelvis-relative clip. The
ANIMATED pelvis (spring position) collapses with it: median height **0.345 m**
during walk, 0.372 m during run (vs 0.958 m median at idle). Spring error
(pelvis): walk 0.199 m mean / 0.408 p95, run 0.223 / 0.417 — the spring spends
the whole walk 20–40 cm behind a target that is itself diving to the floor.
The walk is a crouch-shuffle because the clip says the floor is where the
pelvis belongs. Frame: `evidence/frames/walk.png` (BANNON mid-stride; note the
left arm hanging limp).

### #8 — Gravity −30 (3.1× Earth) accelerates every flop
**Location:** `GRAVITY = -30` L3049; `RAGDOLL_PULL = 0.17`; `MAX_BODY_VEL = 3.8` m/s (Verlet only).

When the servo is weak (stagger ×0.15, grabbed ×0.45, gassed down to k=0.04),
bodies fall 3× faster than on Earth. The gravity is a design choice (snappier
falls), but combined with cause #1 it means every moment of weakness looks like
a collapse, not a sag.

### #9 — The visible GLB shows raw physics; the procedural body shows clean animation
**Location:** `applyMesh` L8338–8370; retarget L18130; `updateFighterModel` L18038.

During CONTROLLED states (idle/walk/run/attack/block/guard/grab/deliver/
grappling) the procedural mesh renders the CLEAN animated skeleton; physics
blends in only via `_physBlend` (set on hits/knockdown, decays ×0.90/frame −
0.01). But the GLB retarget reads `_arV` directly (L18130: `f.worldJoint(mp.fromJ)`
/ `mp.toJ`) — it does **not** use the blend. So the visible model shows the raw
laggy physics during calm states while the procedural body shows clean
animation. The authored pose exists in the engine; the player never sees it.

### #10 — Frame-rate-dependent bone slerp
**Location:** retarget L18130.

The bone slerp is a fixed fraction per rendered frame (0.4 limbs / 0.3 spine),
so its time constant depends on frame rate: tau 33/47 ms at 60 fps, 65/93 ms at
30 fps, 196/280 ms at 10 fps. On a phone running 30 fps the bone stage alone
lags twice as long as at 60 fps — and the harness's ~1 fps makes it lag seconds
(harness caveat: bone-lag numbers from the capture are inflated; the 60 fps
equivalents are the analytic values in cause #2).

### #11 — SIM_PACE 0.88 stretches every motion
**Location:** defaults brick L29443 (`def('SIM_PACE', 0.88)`); main loop L15716.

Combat runs at 0.88× real time ("slightly below real-time for weighted, sim
feel"). A 0.45 game-second jab takes 0.51 wall-seconds. This is a deliberate
weight choice, but it stretches every motion 14% longer than real time, which
compounds the lag cascade's smeared feel. (The 1.8× figure in older notes is
the stale fallback; the live value is 0.88, verified by probe.)

### #12 — Anti-seizure + stretch clamps distort fast moves at low fps
**Location:** `_arV` clamp L15206; stretch clamp 1.12× rest length.

The anti-seizure clamp (0.26 m/frame when not in a "fast" state) is 15.6 m/s at
60 fps (rarely binds) but ~2.9 m/s at the harness's ~1 fps — it WILL bind
during strikes/run in the capture. The 1.12× stretch clamp and the
self-collision pushout (radius 0.15) also reshape the pose. These are harness
caveats more than live-game causes, but the clamp exists in the live game too
and will bind on any frame-rate dip.

**Measured:** the foot-slide p95 (~5–6 m/s) is the clamp's fingerprint: the
_rendered_ foot jumps in 0.26 m steps between samples. The mean slide
(~1 m/s) is real skating, not clamp artifact.

### #13 — The physics can explode: the strike-phase launch
**Location:** strike phase, telemetry + video (no single code location — the
launch is an emergent failure of the servo + gravity + rope coupling).

During the scripted strike phase, P1 (BANNON) threw 4 strikes at P2 (VIPER),
whose AI was frozen — P2 never attacked (P2 states: idle 24, stumble 20,
pinCover 2, ragFrac 0). P1 still ended up staggered, stumbling, falling
(P1 states: attack 6, stagger 4, stumble 10, falling 22, pinnedDown 2), and
was then LAUNCHED out of the ring: root radius max **19.36 m**, animated
pelvis height max **10.83 m**. The video frame at wall 545 s shows BANNON
airborne above the ropes, body flailing, with the "ZONE: IRISH WHIP / TOSS"
label up — the engine treated it as a whip toss. P1 fell back into the ring
during the grapple phase (root radius max 11.87 m, pelvis height max 8.13 m
there). The exact trigger is not established (rope coupling, a strike clip's
pelvis trajectory, and the frozen `_arV` under ragdoll are all candidates) —
but the fact is: **attacking a passive opponent can launch the attacker 19 m
out of the arena**. The flop is not just sag; the same weak-servo + 3× gravity
system can explode. Frame: `evidence/frames/launch.png`.

**Consequence for this diagnosis:** the grapple phase produced NO grapple data
— P1 was ragdolled for its entire duration (ragFrac 1.0, nClean 0) and the
ring was empty (`evidence/frames/grapple.png`). Grapple behaviour is
unmeasured and needs a fresh capture with a non-launched P1.

---

## 3. What is NOT the problem

- **The twist/roll defect** — diagnosed by the rig-fix lane (pure roll in
  `_aimLocal`; guard forearms dRest +97–130°, Gore RightArm twist +41°). A
  different problem; the pole-aware retarget fix is designed. The flop exists
  independently of the twist.
- **The 45 ms `worldJoint` filter** — its actual tau is ~6.5 ms
  (alpha = 1−0.001^(dt/0.045)), not 45 ms. Negligible next to the ~102 ms cascade.
- **The Spring3 velocity cap (7 m/s) and the servo CAP (22 m/s)** — high enough
  not to bind at 60 fps. They are not the lag.
- **Clip loading** — 1,414 clips load fine from local storage; 295 were resident
  by fight start in run 1. The clips are there; the pipeline smears them.
- **The physics engine** — Rapier is fine. The problem is the servo architecture
  built on top of it (velocity servos instead of joint motors), not the solver.
- **Missing anticipation / kinetic chain in the procedural layer** — `poseAttack`
  (L5857) HAS a kinetic chain (hipFire → shoulder → chest whip, weight shift
  0.09×reach, pelvis forward drive 0.038×reach, windup pull-back −0.15 m). The
  chain exists in the authored targets and dies in the lag cascade. Fixing the
  cascade is what would let it show.
- **The getup** — `poseGetup` (L9988) is a 5-stage, ~3.3 s authored sequence with
  wobble jitter and ground-sell lean. It is slow by design, not by flop.

---

## 4. Measured numbers (live engine, phone viewport 412×915)

Harness: `harness/capture.cjs` (Playwright, SwiftShader, POTATO tier, crowd/prop
routes aborted, P2 AI frozen, P1 driven by scripted keys). 668 telemetry
records over 76.56 MV-gt; 0 page errors; 430 clips resident by the last probe;
live constants verified: RK_BODY true, RK_STAND 0.85, RK_AROT 18, SIM_PACE
0.88, GRAVITY −30, RK_GCOMP 0.16, RK_BLEND 1.

**Time calibration (important):** the recorder's clock MV.gt runs at **6× the
engine's real game time** — verified directly against the engine's own clock
(d(stateTime)/d(MV.gt) = 0.167, n=46, median=mean). Cause: the update wrapper
is nested ~6 layers deep (re-arm re-wraps after bricks re-wrap `update`), and
each layer advances MV.gt. All times/speeds/cadences below are calibrated to
REAL game-seconds (×/÷ 6 as appropriate). Error magnitudes (metres), angles
and positions are unaffected. **Consequence: the phases ran 6× shorter than
designed in real game time** — idle 0.53, walk 1.50, run 1.06, strike 1.41,
grapple 2.02, getup 2.02 real game-seconds. The error magnitudes are valid;
time-series coverage is thin (24–58 records/phase, each record duplicated —
see §4.10). Full numbers: `evidence/analysis.json`.

**Clean set:** servo/CoM/lean/foot/gait numbers exclude (a) rag=true records —
when ragdolled, stepAR stops updating `_arV` (it freezes) while the root flies
under Verlet control, so `_arV`-vs-target is meaningless — and (b) the first
2 MV-gt of idle (staging-teleport transient: the Rapier pelvis was 1.59 m from
its target at the first idle record). Spring numbers use the full set (pure
engine state, valid even during ragdoll).

### 4.1 Spring error |J.pos − J.tgt| (m) — P1, full set

| Phase | n | pelvis mean/p95 | chest mean/p95 | hand R mean/p95 | foot L mean/p95 | pelvis target height mean |
|---|---|---|---|---|---|---|
| idle | 24 | 0.023 / 0.027 | 0.042 / 0.046 | 0.106 / 0.121 | 0.015 / 0.016 | 0.876 m |
| walk | 46 | 0.199 / 0.408 | 0.211 / 0.388 | 0.063 / 0.113 | 0.029 / 0.120 | **0.568 m** |
| run | 36 | 0.223 / 0.417 | 0.273 / 0.469 | 0.067 / 0.138 | 0.036 / 0.116 | **0.605 m** |
| strike | 46 | 0.027 / 0.052 | 0.115 / 0.229 | **0.163 / 0.559** | 0.072 / 0.244 | 1.156 m |
| grapple | 58 | 0.000 / 0.000 | 0.123 / 0.180 | 0.047 / 0.142 | 0.026 / 0.058 | 1.496 m |
| getup | 58 | 0.011 / 0.051 | 0.119 / 0.194 | 0.118 / 0.427 | 0.012 / 0.039 | 0.175 m |

Read: the spring tracks well when the target is sane (idle pelvis 2 cm). The
walk/run pelvis errors (20–40 cm) are the GEN-clip frame mismatch (cause #7),
not spring lag — the target itself is diving. The strike hand error (16 cm
mean, 56 cm p95) is genuine spring lag under fast motion. One anomaly: the
idle right-hand error (0.106 m) is a CONSTANT offset ([−0.045, −0.091, −0.029],
steady for the whole idle phase) with a nearly still target — not lag. Likely
mechanism: the post-step `solveLimbIK` anti-stretch daemon (L5248, with
biomechanical hinge clamps wrapped at L32962) pulls J.pos away from the clip
target to satisfy bone lengths. Flagged for the fix lane to confirm (not proven
here).

### 4.2 Servo error |_arV − animJoint| (m) — P1, clean set

| Phase | nClean | pelvis mean/p95 | chest mean/p95 | hand R mean/p95 | foot L mean/p95 |
|---|---|---|---|---|---|
| idle | 16 | 0.159 / 0.228 | 0.182 / 0.263 | 0.391 / 0.603 | 0.333 / 0.574 |
| walk | 46 | 0.457 / 1.041 | 0.321 / 0.675 | 0.653 / 1.288 | 0.533 / 1.040 |
| run | 36 | 0.392 / 0.744 | 0.267 / 0.580 | 0.692 / 1.270 | 0.409 / 0.793 |
| strike | 24 | 0.243 / 0.540 | 0.249 / 0.494 | 0.699 / 1.122 | 0.381 / 0.790 |
| grapple | 0 | — (P1 ragdolled throughout) | | | |
| getup | 18 | 0.237 / 1.152 | 0.388 / 1.178 | 0.550 / 0.885 | 0.742 / 1.553 |

Also idle left hand: **0.773 / 0.902** (worst joint in the body). Cross-check:
P2 standing still during the walk phase: pelvis 0.155, hand R 0.274 — matches
P1's idle numbers, confirming the servo error scales with target motion and the
idle floor (~0.16 m pelvis) is the servo's steady-state error, not noise.

### 4.3 Cross-correlation lag + lag estimates (real game-seconds)

Cross-correlation (target → rendered) was mostly inconclusive (correlations
0.16–0.65, several hits on the ±0.1 s search bound after calibration). The one
solid result: **walk pelvis lag 88 ms** (corr 0.654) — consistent with the
analytic spring+servo tau sum (55 ms) plus clip-dive distortion.

Lag from mean error / mean target speed (calibrated):

| Phase | Joint | mean error | mean target speed | lag |
|---|---|---|---|---|
| strike | hand R | 0.164 m | 24.7 m/s | **7 ms** (spring only; analytic 8 ms ✓) |
| strike | pelvis | 0.027 m | 21.2 m/s | 1 ms |
| walk | hand R | 0.062 m | 2.96 m/s | 21 ms |
| walk | foot L | 0.029 m | 2.06 m/s | 14 ms |
| walk | pelvis | 0.202 m | 0.78 m/s | 259 ms — **not a lag, a constant frame offset** (cause #7) |

Conclusion: the spring stage performs to its analytic spec. The flop's lag is
in the servo stage (§4.2), not the spring.

### 4.4 CoM vs support polygon + lean — P1, clean set

| Phase | CoM-to-support mean / p95 / max (m) | lean mean / p95 / max (deg) | CoM height mean (m) |
|---|---|---|---|
| idle | 0.060 / 0.228 / 0.228 | 38.7 / 71.9 / 71.9 | — |
| walk | 0.428 / 0.815 / 0.837 | 43.7 / 81.2 / 82.4 | 0.597 |
| run | 0.242 / 0.565 / 0.565 | 44.3 / 80.4 / 80.4 | 0.633 |
| strike | 0.194 / 0.334 / 0.334 | 16.9 / 28.9 / 28.9 | 0.869 |
| getup | 0.162 / 0.367 / 0.367 | 48.4 / 81.6 / 81.6 | 0.392 |

The idle lean is the torso fold (§cause 1): physics lean 2.4° → 71.9° → 0.5°
while the animated lean holds 8–10°. A human gait leans ~5–10°; Bannon's torso
spends locomotion folded at 40–80°.

### 4.5 Foot slide (stance-foot world speed, m/s, calibrated) — P1

| Phase | foot L mean / p95 | foot R mean / p95 |
|---|---|---|
| walk | 1.03 / 5.92 | 1.24 / 4.83 |
| run | 1.57 / 5.92 | 1.01 / 4.95 |

A planted foot should move at ~0 m/s. Means of 1.0–1.6 m/s are real skating;
the p95 values are inflated by the 0.26 m/frame anti-seizure clamp (cause #12).
Small n (9–22 stance samples per foot) — treat as order-of-magnitude, not precise.

### 4.6 Gait (calibrated) — P1

| Phase | steps | span (real s) | cadence (/s) | step length mean (m) | body travel (m) | body speed (m/s) |
|---|---|---|---|---|---|---|
| walk | 8 | 1.98 | 4.04 | 0.380 | 1.27 | 0.64 |
| run | 5 | 1.54 | 3.25 | 0.480 | 1.16 | 0.75 |

Expected walk cadence for the 0.676 s cycle: ~2.96 steps/s. Measured 4.04
(the pacing direction changes add extra plants). Body speed 0.64 m/s average
includes idle gaps between key switches; while actually in the walk state the
root moves at ~1.1 m/s — roughly the commanded 1.19 m/s — so root speed is
NOT the problem. The mismatch is between the leg cycle (clock-driven, §cause 6)
and the root (input-driven): they are not coupled.

### 4.7 Root motion during strikes — P1

Attack frames: 6 (FIRE JAB, LEO CROSS). Root drift during attacks: **0.000 m**.
Pelvis local X during attacks: mean −0.066 m (windup pull-back only). Strikes
do not translate the body.

### 4.8 Bone aim lag (degrees)

**NOT MEASURED.** The `__PL_AIM` hook's bone-name regex (`^(Left|Right)(Arm|ForeArm|UpLeg|Leg)$`)
does not match the GLB's Mixamo names (`mixamorig:LeftArm`, etc.), so 0 aim
records were captured. Analytic values stand (cause #2/#10): bone-slerp tau
33 ms limbs / 47 ms spine at 60 fps, doubling at 30 fps. A re-run with a fixed
regex (`/LeftArm|RightArm|LeftForeArm|…/`) would measure it directly.

### 4.9 Clip drive (GEN-frame question) — P1

| Phase | clip-driving fraction | pelvis target height mean | animated pelvis height median |
|---|---|---|---|
| idle | 1.000 (BOX_IDLE, engine-frame) | 0.876 m | 0.958 m |
| walk | 0.935 (GEN_WALK_FWD) | 0.568 m | **0.345 m** |
| run | 1.000 (GEN_RUN_FWD) | 0.605 m | **0.372 m** |
| strike | 0.043 (procedural/AKI) | 1.156 m | — |
| grapple/getup | 0.000 | — | — |

The GEN clips drive locomotion ~100% of the time, and the pelvis collapses
with them. The frame mismatch (cause #7) is not a sometimes thing — it IS the
walk.

### 4.10 Harness conditions + caveats

- Run 2: menu 90.7 s, select 185.5 s, fight 270.2 s, combat live 302.1 s wall;
  714.4 wall-s total, 1960 updates, 177 rAF, 0.25 fps wall, 0 page errors.
- **GT calibration:** MV.gt = 6× real game time (d(stateTime)/d(MV.gt) = 0.167,
  n=46). Phases ran 6× shorter than designed in real game time (see §4 intro).
- **Duplicate records:** each update is recorded twice (identical gt) — the
  wrapper records both fighters on every fighter's update call. Duplicates do
  not bias means but inflate n; unique samples are ~half the stated n.
- **Sparse sampling:** ~1 record per 0.044 real game-s per fighter. Time-series
  analyses (xcorr, foot slide, gait) are coarse; error magnitudes are robust.
- **Anti-seizure clamp:** binds at harness frame rates (cause #12) — servo
  errors and foot-slide p95 are upper bounds; the idle errors (where the clamp
  cannot bind — target speeds ~0) are the clean lower bound and are already damning.
- **Physics substep cap:** BPHYS.step caps at 5×(1/120 s) per call; at harness
  rates physics time falls slightly behind game time. At 60 fps this does not bind.
- **Bone slerp at ~1 fps:** the bone stage lags seconds in the harness; the
  60 fps equivalents are the analytic values in cause #2.
- **Pixel ratio:** the planned 0.5 pixel-ratio reduction did NOT apply
  (`window.renderer` is not a global; log shows `pr n/a -> n/a`). The run
  succeeded anyway (machine load had eased); video is full-resolution.
- **Run 1** (killed): harness `waitGame` deadline bug (deadline checked after
  a null-continue, so a frozen page looped forever) + machine load 27. Fixed in
  run 2 (60 s timeouts, deadline-first check, wall deadlines on all wait loops).
  Run-1 video (boot→idle only) kept at `evidence/run1/boot-idle.webm`.
- **Grapple: no data.** P1 was ragdolled for the entire grapple phase (see
  cause #13). A grapple capture needs a fresh run with a non-launched P1.

---

## 5. Evidence

- Video: `evidence/capture.webm` (run 2, full session 412×915, 710 s, 32.5 MB)
- Key frames (cropped to the ring, 2× upscale): `evidence/frames/`
  - `walk.png` (wall 390 s) — BANNON mid-stride; left arm hanging limp
  - `run.png` (wall 440 s) — run phase
  - `strike-jab.png` (wall 485 s) — jab landing, VIPER recoiling
  - `strike-uppercut.png` (wall 515 s) — clinch during the uppercut
  - `launch.png` (wall 545 s) — BANNON airborne above the ropes, flailing (cause #13)
  - `grapple.png` (wall 600 s) — empty ring; P1 launched out, no grapple happened
  - `getup.png` (wall 670 s) / `getup-late.png` (wall 700 s) — getup sequence
  - `shot-{idle,walk,run,strike-end,grapple-end,getup-end}.png` — cropped phase screenshots
  - `raw-*.png` — the same frames uncropped
- Phase screenshots (full phone frame): `evidence/{idle,walk,run,strike-end,grapple-end,getup-end}.png`
- Telemetry: `evidence/telemetry.jsonl` (668 records), `evidence/aim.jsonl` (empty — regex miss, §4.8)
- Analysis: `evidence/analysis.json` (+ `evidence/capture_report.json`, `evidence/capture.log`)
- Run-1 video (boot→idle only, killed: harness bug + machine load): `evidence/run1/boot-idle.webm`
- Harness: `harness/capture.cjs`, `harness/analyze.cjs`

---

## 6. What the fix lane should know

1. The flop is architectural: velocity servos + no joint motors + three-stage lag
   + no balance + no root motion. Tuning one number won't fix it.
2. The cheapest big win is probably cause #3 (un-bypass the state-based
   half-lives) + cause #9 (let the GLB use the blend during calm states) — both
   are one-line-class changes that surface work already done.
3. The real fix for cause #1 is Rapier joint motors (or PD joint drives) with
   limits — the physics study's principle P2: "The blend is the architecture —
   authored animation + physics perturbation; active ragdoll is the wrong tool
   for a wrestling game."
4. Cause #7 (GEN clip frames) is the highest-leverage data fix: rebase the 8
   pelvis-relative GEN_ clips (or all clips) into the engine frame at load time
   (`loadClipFor` L35364 / `samplePose` L20127), or add the pelvis offset at
   apply time. Until then, every walk and run is a crouch-shuffle.
5. The launch (cause #13) needs its own investigation: find what throws a
   fighter 19 m out of the ring (rope coupling, strike-clip pelvis, and the
   frozen `_arV` under ragdoll are the candidates). Do not assume it is the
   same defect as the flop.
6. Grapple behaviour is UNMEASURED (this capture's grapple phase was
   contaminated by the launch). Re-capture grapples with a non-launched P1
   before designing the grapple fix.
7. Harness notes for the next capture run: fix the `__PL_AIM` regex for Mixamo
   bone names (`mixamorig:` prefix); fix the MV.gt double-count (the wrapper
   advances gt once per layer — accumulate gt in only the outermost layer, or
   read the engine's own clock); the phases ran 6× shorter than designed
   because of the gt bug — with the fix, waitGame durations will be real
   game-seconds.
8. Do not re-diagnose the twist (rig-fix lane owns it) or the playability
   problems (playability lane owns them).
