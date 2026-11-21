# Human Fall Flat — Movement Study for the Bannon Movement Fix

**Lane:** HFF sourcing + study · **Date:** 2026-11-20 · **Workdir:** `~/workspace/bannon-movement/study-hff/`
**Verdict up front:** No game download was needed. The complete decompiled source of Human: Fall Flat's
`Assembly-CSharp.dll` is on GitHub, and it answers every study question from the real code — including
exact constants. This document is written from that code, not from guesswork.

---

## 1. What was sourced

| # | Item | Source | Local path / hash |
|---|------|--------|-------------------|
| 1 | **Full decompiled HFF source** — ILSpy decompilation of `Assembly-CSharp.dll`, Windows branch (master), last push 2020-07-11. 1,595 `.cs` files, 20 MB extracted. Repo README: code under GPLv3, copyright belongs to No Brakes Games, research/modding use. | GitHub `2837164889/HumanFallFlat` — https://github.com/2837164889/HumanFallFlat (tarball via codeload, no git used) | `sources/hff-decompiled.tar.gz` (4,690,013 bytes) — SHA256 `f7422ed89d539b2f71808ad5f71364356fa69efb42a3ae64e65bdeb196aee1b3` · extracted at `sources/HumanFallFlat-master/` |
| 2 | Per-file hashes of the 17 movement-critical files | computed locally | `sources/KEY_FILES.sha256` |
| 3 | DeepWiki technical overview of the same repo | https://deepwiki.com/2837164889/HumanFallFlat | web only (corroboration) |
| 4 | "How to make Active Ragdolls in Unity" — Sergio Abreu, Medium, Dec 4 2020 (active-ragdoll technique, solver iterations > 8, max angular speed > 20, 3 balance methods) | https://sergioabreu-g.medium.com/how-to-make-active-ragdolls-in-unity-35347dcb952d | web only |
| 5 | "The Physics of Frustration: Deconstructing the 'Drunken Ragdoll' Mechanics in Human: Fall Flat" — h5tide.com | https://h5tide.com/blog/the-physics-of-frustration--deconstructing-the--drunken-ragdoll--mechanics-in-human--fall-flat | web only |
| 6 | "FMP Limbs of the Sneaky Dead Pt.1" — UAL student case study of HFF/Octodad limb control (active ragdoll + IK blend, per-arm buttons, torso follows camera) | https://collaborative.myblog.arts.ac.uk/2021/07/20/fmp-limbs-of-the-sneaky-dead-pt-1-initial-concept-and-ideas/ | web only |
| 7 | Steam forum "Core mods" — HFF developer (FlatHuman): *"I have nothing against people adding plugins and modding the core. In the long run I want to open as much of the game as possible for modding."* | https://steamcommunity.com/app/477160/discussions/0/1290690926865195392/ | web only |

**Not sourced, deliberately:** the game itself (~2–3 GB) — the decompiled code answered everything, so no
download was justified. Steam routes were never attempted (known-broken on this VM). Nothing was
downloaded to the Oracle VM. No git command was run anywhere in this lane.

**Coverage gaps in the source (be honest about these):**
- `HumanAPI.dll` (the `HumanBase` class, some level systems) is shipped only as a binary in
  `reference/` — not decompiled in this repo. The movement code that matters is all in `Assembly-CSharp`.
- Prefab/scene data is NOT in the code: limb joint limits, per-body masses, the ball's `SpringJoint`
  parameters, ball radius, and friction values live in Unity prefabs. Code-visible mass facts: arm
  segments are 5 kg each by default, 20 kg in "heavy arms" mode (`Ragdoll.ToggleHeavyArms`).
- The decomp is a July 2020 build; later HFF updates may have retuned constants. The architecture
  (ball + three muscle groups) is the shipped design and matches all public write-ups.

**Key files (all under `sources/HumanFallFlat-master/src/`):**

| File | Lines | What it is |
|------|-------|------------|
| `HumanMotion2.cs` | 68 | The muscle dispatcher + the two universal steering functions (`AlignLook`, `AlignToVector`) |
| `TorsoMuscles.cs` | 241 | **The balance controller.** Spine pose, anti-gravity lift, `StabilizeHorizontal` |
| `LegMuscles.cs` | 302 | Gait, stand, jump, walk force, ball rolling, slide/friction |
| `HandMuscles.cs` | 536 | Direct arm control, hand targets, grab/climb/lift, aim assist |
| `Human.cs` | 607 | State machine, momentum, knockdown, velocity governor |
| `HumanControls.cs` | 376 | Input incl. `FilterAxisAcceleration` (stick inertia) |
| `Ragdoll.cs` | ~280 | 17 body segments, anti-stretch joints, self-collision ignore pairs |
| `Ball.cs` | ~130 | The hidden drive-ball: step-up impulse conversion |
| `CollisionSensor.cs` | ~330 | Grab joint creation (fully locked joint, break 20,000) |
| `ConstantAccelerationControl.cs` | ~130 | Time-optimal hand-placement solver (self-contained, portable) |
| `GrabManager.cs` / `GroundManager.cs` | 162 / 263 | Reaction-force distribution (Newton's 3rd law, both directions) |
| `HumanState.cs` | 13 | 10-state enum: Idle, Walk, Climb, Jump, Slide, Fall, FreeFall, Unconscious, Dead, Spawning |

---

## 2. The big picture: what HFF actually is

**Bob is a ball with a ragdoll draped over it.** That is the whole secret, and the code proves it:

- The character is **17 rigidbodies**: head, chest, waist, hips, 2× (arm, forearm, hand, thigh, leg,
  foot), plus a hidden sphere, `partBall`, at the feet, tethered to the hips by a `SpringJoint`
  (`Ragdoll.BindBall`).
- **Locomotion is the ball, not the legs.** `LegMuscles.RotateBall()` sets the ball's angular velocity
  directly (`2.5 / ballRadius` while walking, `1.2 / ballRadius` otherwise) and `AddWalkForce()` pushes
  the ball with **300 N** in the walk direction. The legs mostly *follow* — they are animated
  procedurally to look like walking, but propulsion comes from the rolling ball.
- **There are NO joint motors on the character.** A grep across the whole codebase finds zero joint
  drives (`angularXDrive`/`slerpDrive`/`targetRotation`) touching the ragdoll — the only drives in the
  game are on level props (candy canes, doors, catapults). Every "muscle" in HFF is a **force or torque
  applied directly to a rigidbody**. The limb joints (in the prefab, not code) are just limits.
- **There are NO animation clips for the body.** No walk cycle, no idle animation asset. Every pose is
  computed per-frame from a handful of steering functions. HFF is 100% procedural.
- The per-frame update order is fixed (`HumanMotion2.OnFixedUpdate`): **hands → torso → legs**, with
  the torso's `feedbackForce` (the reaction of everything the torso did) passed down into the legs.
  That ordering is itself a design decision: arms act, torso balances against them, legs pay for it.

### The three steering primitives (everything is built from these)

1. **`AlignToVector(body, alignmentVector, targetVector, spring)`** — torque that rotates one body
   axis toward a target direction. Torque = `spring × asin(|cross|)` along the cross-product axis,
   **with a 0.1 s angular-velocity lookahead**: the alignment vector is pre-rotated by
   `angularVelocity × 0.1 s` before the cross product is taken, so the torque anticipates where the
   body is *going*, not where it is. Max torque is clamped to `spring`.
2. **`AlignLook(segment, targetRotation, accelSpring, damping)`** — a PD torque controller:
   `torque = axis × angle × accelSpring − angularVelocity × damping`, applied as
   `ForceMode.Acceleration` (mass-independent). Angle is wrapped to ±180°.
3. **`ConstantAccelerationControl.Solve(offset, velocity, maxAccel, deadZone)`** — a small
   time-optimal-ish controller: given a position offset and current velocity, it computes the constant
   acceleration that arrives at the target and stops, splitting acceleration into on-axis and
   off-axis components over 5 iterations, with a dead zone (0.1 m for hands) inside which max
   acceleration scales down linearly. This is what makes hands arrive with weight instead of snapping.

---

## 3. Study findings

### 3.1 Physics-based wobbly movement — what makes the wobble, what keeps it upright

**What produces the wobble:**
- **Soft springs, heavy damping, graded down the spine.** `TorsoMuscles.ApplyTorsoPose` steers
  head/chest/waist/hips toward the camera pitch/yaw with `AlignLook` at very different gains:
  head spring 2 / damping 10, chest 2 / 10, waist 1 / 15, hips 0.5 / 20 (all × tonus, tonus doubled
  internally). Damping-to-spring ratios run 5:1 at the head to **40:1 at the hips**. The head leads
  crisply; the hips lag and slosh. That gradient *is* the wobble — the body ripples instead of moving
  as a rigid stick.
- **The torso bend is distributed, not uniform:** chest gets the full bend (up to 40°), waist half,
  hips none. Bending propagates down the spine like a wave.
- **Legs are steered, never posed.** `StandAnimation` aligns thighs/shins toward world-up at spring
  10 — soft enough that the legs visibly hunt for vertical. `AnimateLeg` steers each leg through a
  5-phase gait (below) with springs of only 1–3× tonus (tonus × 20 internally, so 20–60 effective —
  still soft for a body this size).
- **Input itself has inertia** (`HumanControls.FilterAxisAcceleration`): the walk vector ramps to full
  over **1 second**, reversals snap to zero first, and above 0.8 deflection the ramp is 3× slower.
  The stick feels heavy before physics even starts.

**What keeps it upright and purposeful:**
- **~80% anti-gravity lift.** `ApplyTorsoPose` applies upward force totalling `weight × 0.8 × lift`
  distributed along the spine (head 20%→0, chest 60%→0, waist 20%→50%, hips 0→50%, shifting with
  `targetDirection.y`). Bob is perpetually *almost* falling — only ~20% of his weight actually loads
  his legs, so the balance controller is always visibly working. This is the single most important
  number in the game: **lift = 0.8 × weight**.
- **The balance controller is `StabilizeHorizontal`** (see §3.3).
- **The ball is a gyroscope.** `StandAnimation` zeroes the ball's angular velocity every frame while
  standing (a brake), and `RotateBall` drives it while walking. A rolling sphere is inherently stable;
  the ragdoll hangs off it.
- **The velocity governor** (`Human.FixedUpdate`): per-body change-in-velocity is clamped to
  `1000 × dt` per frame — but with a deliberate asymmetry: changes that *decelerate* the body pass
  through unclamped; only *accelerations* are limited. Impacts still hurt; explosions can't happen.
- **Global caps:** `maxAngularVelocity = 10 rad/s` on every body; drag 0.05 in play.

### 3.2 Direct arm control — how it works, why arms feel weighty

- **One analog input per arm.** `leftExtend` / `rightExtend` (0–1, trigger or mouse button) both
  *extends* the arm and, above 0, engages grab (`leftGrab = leftExtend > 0`). There is no separate
  "grab button" — reach and grip are the same input.
- **The hand target is a POSITION in space, not a joint angle.** Each frame, `HandMuscles` computes a
  world target: `anchor + lookRotation × (0, 0, extend × handLength)`, where `handLength` is the
  measured arm+forearm length. The anchor depends on mode — Shoulder / Chest / Hips / **Ball**
  (grab mode forces Ball). In Ball mode the anchor is `ballPos + yawRot × (±0.2, 0.7, z)`, and as the
  player looks up, `z` grows (`0.4 × pitch/90` on ground) — **looking up literally raises the reach**.
  This is why "look up to climb" works: the camera *is* the arm controller.
- **Hands are force-driven to the target** by `PlaceHand` + `ConstantAccelerationControl.Solve`:
  max force 300 N free, mass 20 kg (the `armMass` used in the solver) → max acceleration 15 m/s²,
  plus a constant **+100 N upward gravity compensation** so arms don't dangle dead. The solver's
  dead zone (0.1 m) makes hands settle softly instead of vibrating on target.
- **Newton's third law is the weight.** When the hand is free, the *exact opposite* force is applied
  to the hips (`partHips.AddForce(-force)`). Reach forward and your hips get pushed back — the body
  counter-moves, so every reach shifts your balance. When the hand is *grabbed*, the force is instead
  redistributed: part to the chest, part to the ball, part back to the hand — so the same input now
  **pulls the body toward the hand** (climbing) instead of moving the hand. One mechanism, two
  meanings, switched by contact. Vertical force while grabbed is capped at 600 N.
- **Climb strength scales with look pitch:** grabbed max force lerps 450 N → **800 N** as camera
  pitch goes 50° → 80°, and the climb multiplier is `clamp01((pitch − 10)/60)`. Looking up while
  holding on is mechanically stronger — the game rewards the "reach up and pull" posture.
- **Grab is a real joint, with rules.** On contact (while `grab` is true), `CollisionSensor` adds a
  `ConfigurableJoint` with **all 6 DOF locked**, break force/torque **20,000**. But it only latches if:
  the hand is within 0.5 m of its target position, the surface normal faces the hand
  (dot > 0.7 for static objects, > 0.4 for rigidbodies), and a **grab delay** has elapsed —
  0.1 s + up to 0.14 s more, scaled by how much the camera pitch changed since the last grab.
  That delay is why grabs feel deliberate rather than magnetic. Hand-to-hand climbing rule: on the
  same object, the second hand can't grab more than 0.2 m above the first — forces alternating hands.
- **Aim assist makes grabs feel generous** (`FindTarget`): a 0.5 m-radius capsule sweep along the
  shoulder→target ray, then sphere-casts at radii 0.05–0.5 m in 0.05 m steps; the target *snaps* to
  a valid grab point within 0.2–0.3 m, or is *pulled* toward the surface (InverseLerp zones
  0.5→0.3 m and 0.2→0.1 m). "Target"-tagged points get a 100× scoring bonus.
- **Carrying is force-based, not parenting** (`LiftBody`): a grabbed object gets up to 200 N
  horizontal push + 500 N vertical lift along `targetLiftDirection`, scaled by a mass factor
  (`0.5 + 0.5 × inverseLerp(0, 100, mass)`) and a distance falloff
  (`halfDistance / (halfDistance + dist)`). The reaction is split −50% to the hand, −50% to the
  chest, and the object gets angular damping (0.1 linear + 0.1 quadratic) so it stops spinning.
  **If the object is heavier than Bob, Bob moves toward the object** — the same code, no special case.
- **When arms are idle they still live:** walking swings them in anti-phase with the legs
  (`AnimateHand`, tonus = 50 × walkSpeed, opposite arm to leg); standing holds them down with
  `AlignToVector` spring 20; free-fall splays them (spring 2).
- **Anti-stretch:** `ConfigurableJoint`s with `Limited` linear motion (limit = rest distance) connect
  hand↔chest and foot↔hips — limbs can't separate under load, but rotation stays free.
- **Reach cutoff:** a hand more than √6 ≈ 2.45 m from the chest can't grab.
- **Self-collision:** 22 `IgnoreCollision` pairs between adjacent segments (chest↔head, chest↔arms,
  hips↔legs, arm↔forearm↔hand, thigh↔leg, …) — the body never fights itself.

### 3.3 Balance — is there an explicit balance controller? Yes: `StabilizeHorizontal`

```csharp
// TorsoMuscles.StabilizeHorizontal(top, bottom, multiplier)
Vector3 a = bottom.position + bottom.velocity * dt
          - top.position - top.velocity * dt * 3f;   // note: 3x velocity prediction on top
a.y = 0f;
Vector3 force = a * top.mass / dt * multiplier;
top.AddForce(force);
bottom.AddForce(-force);
```

- Applied twice per frame: **hips→ball at 1.0 × lift**, **head→ball at 0.2 × lift** (both scaled down
  as `|targetDirection.y|` grows — leaning forward weakens the stabilizer, which is why leaning
  commits you).
- This is a **velocity-predictive inverted-pendulum stabilizer**: it doesn't just pull the top back
  over the base, it predicts where both will be next frame — and predicts the top body's motion **3×
  further ahead** than the base's, i.e. it leans *into* the fall direction early. The equal/opposite
  force on the ball means the base scoots under the body — the "step to catch yourself" is the ball
  rolling underneath.
- It is *not* a formal CoM/ZMP controller — there is no ground-contact polygon or capture-point math.
  It is a spring with prediction, and it works because the lift (§3.1) keeps the effective weight low.
- **Recovery from stumbles** is emergent from three layers: (1) `StabilizeHorizontal` re-centres the
  hips over the ball; (2) `StandAnimation` re-aligns the legs to vertical at spring 10 and zeroes the
  ball's spin (brake); (3) the idle **step-to-align**: if the hips face more than 90° away from the
  camera yaw (75° while grabbing), the legs run the walk animation at half tonus for 0.5 s to shuffle
  the feet around. There is no explicit "stumble" state — falling over is just the controller losing,
  and getting up is the controller winning again, with strength ramping back over 3 s after
  unconsciousness (`lift ×= clamp01(timeSinceUnconscious / 3)`).
- **Slide:** a 60-frame rolling average of ground-contact angle; average > 45° → Slide state, ball
  and foot friction set to **0**; re-grip below 37°. The hysteresis (45/37) prevents chatter.

### 3.4 Weight shift + momentum — how the body commits weight

- **The feedback loop is the weight shift.** `ApplyTorsoPose` returns `-(lift forces)` as
  `feedbackForce`; `LegMuscles` receives it and pushes it into the ground: standing splits it
  20% ball / 40% each foot; during gait, the stance foot gets 20% during plant phases and the
  *reaction* (−20 N of the swing foot's lift force) is returned up the chain. Every upper-body action
  has a priced cost paid through the feet.
- **Jump is momentum-aware, not a fixed impulse** (`LegMuscles.JumpAnimation`): target height 0.75 m,
  airtime `t = sqrt(2h/g)`, `upImpulse = t × weight − momentum.y`, `forwardImpulse =
  walkSpeed × 2 × mass − momentum·walkDir`, both clamped ≥ 0. Existing momentum is *subtracted* —
  jumping while already moving up costs less; you can't double-count velocity. The impulse is then
  distributed across **all 17 bodies** (0.1 each to head/chest/waist/hips/ball, 0.05 each limb) and
  the reaction is pushed into the ground (`GroundManager.DistributeForce`). Standing on a grabbed
  object multiplies the impulse by 0.75. Air control: up to 500 N on the chest toward the walk
  direction while airborne.
- **Walking pushes the world back.** `AddWalkForce` applies −300 N to the ground (or −150 N split
  across grabbed objects when airborne). `GroundManager.DistributeForce` splits reaction forces
  across all ground rigidbodies, clamped per body to `mass/dt × 10`. **Nothing in HFF moves without
  something else moving the other way.**
- **Climbing commits the whole body:** while climbing, torso tonus drops to 1 only if *both* hands
  are engaged, otherwise 0 — one-handed hanging is a dead hang; two hands re-engage the torso.
  The climb lift multiplier ramps with look pitch (0.2 → 1.0 over pitch 10° → 70°).
- **Momentum is a first-class value:** `Human.momentum` = Σ `velocity × mass` over all bodies;
  `Human.velocity` = momentum / mass. The whole-body momentum (not any single part's velocity) drives
  jump, walk, and knockdown decisions.
- **Knockdown:** if the summed hit impulse over two frames exceeds **30**, the human goes unconscious
  for 3 s and releases all grabs. Waking takes 2 s, full strength returns over 3 s.
- **Step-up:** `Ball.HandleCollision` detects a step with paired raycasts (7 cm probes) and converts
  horizontal impact into a vertical impulse (×1.5) — Bob steps up ledges instead of face-planting.
- **Free-fall flail:** random torque (0.01 × 100 N·m on every body) plus anti-phase sinusoidal forces
  on hips vs chest — the body never goes limp-dead, it *struggles*.

### 3.5 What makes the wobble feel like a PERSON (not a puppet) — the specific techniques

1. **Forces, not poses.** Nothing is ever *placed*; everything is *pushed*. Momentum, overshoot, and
   recovery are emergent, so no two stumbles are alike. A puppet repeats; a pushed mass doesn't.
2. **Graded stiffness down the spine** (head 2/10 → hips 0.5/20). The body ripples head-first, like a
   real person leading with their gaze.
3. **The head leads everything.** Head/chest/waist/hips all steer toward the *camera* — i.e. toward
   where the person is *looking*. Intention is visible before motion starts.
4. **80% weight support.** The body is always slightly too weak for gravity, so balance is a visible,
   continuous effort — the "trying" is what reads as alive.
5. **Newton's third law everywhere.** Reach, lift, jump, walk — every action has an equal opposite
   reaction on another body part or the world. Weight is *felt* because it is *paid for*.
6. **Prediction, not reaction.** The 0.1 s lookahead in `AlignToVector` and the 3× velocity prediction
   in `StabilizeHorizontal` make corrections arrive *before* the error peaks — like a person's reflexes.
7. **Input inertia.** The 1-second stick ramp means intent builds gradually; the body is never
   yanked by a digital edge.
8. **Asymmetric failure.** The velocity governor lets decelerations through but caps accelerations —
   the body can be *stopped* hard (impacts feel real) but never *launched* by a glitch.
9. **Idle life.** A 3-second breathing sway (torso bend 1 → −0.5), arm swing tied to gait phase,
   free-fall flailing, and a 3-second strength ramp after waking. The body is never still, never
   instant.
10. **Generous hands, strict physics.** Aim-assist snap + grab delay make *intent* easy; the locked
    joint + force redistribution make the *consequence* physical. The hands feel smart, the body
    feels dumb — exactly like a real person fumbling.
11. **The ball.** A rolling-sphere base is inherently stable yet directionless — it goes where pushed
    and keeps rolling. The "drunk" feel is largely the ball: the body is a passenger on a wheel.

---

## 4. Constant table (from code — use these as starting values)

| Constant | Value | Where |
|---|---|---|
| Torso lift (anti-gravity) | **0.8 × weight** | `TorsoMuscles.ApplyTorsoPose` |
| Head AlignLook spring / damping | 2 / 10 (× tonus, tonus ×2) | `TorsoMuscles` |
| Chest AlignLook spring / damping | 2 / 10 | `TorsoMuscles` |
| Waist AlignLook spring / damping | 1 / 15 | `TorsoMuscles` |
| Hips AlignLook spring / damping | 0.5 / 20 | `TorsoMuscles` |
| Torso bend (chest / waist / hips) | 40° / 20° / 0° | `TorsoMuscles` |
| StabilizeHorizontal: hips→ball / head→ball | 1.0× / 0.2× lift | `TorsoMuscles` |
| StabilizeHorizontal velocity prediction | 3× on top body, 1× on base | `TorsoMuscles` |
| AlignToVector lookahead | 0.1 s | `HumanMotion2` |
| Stand leg align spring | 10 × tonus | `LegMuscles` |
| Gait phase rate | 1.5 /s (≈0.67 s cycle), legs 0.5 out of phase | `LegMuscles` |
| Gait leg springs | 1–3 × tonus (tonus ×20) | `LegMuscles` |
| Swing-foot lift force | 20 N up | `LegMuscles` |
| Walk force on ball | 300 N | `LegMuscles` |
| Ball angular velocity (walk / other) | 2.5 / 1.2 ÷ ballRadius | `LegMuscles` |
| Jump target height | 0.75 m; forward factor 2 × mass | `LegMuscles` |
| Jump impulse split | 0.1 core bodies / 0.05 limbs | `LegMuscles` |
| Air-control force (chest) | ≤ 500 N | `LegMuscles` |
| Hand max force free / grab / climb | 300 / 450→800 N (pitch 50–80°) | `HandMuscles` |
| Hand solver mass / gravity comp | 20 kg / +100 N up | `HandMuscles` |
| Hand solver dead zone | 0.1 m | `HandMuscles` |
| Grabbed vertical force cap | 600 N | `HandMuscles` |
| Carry lift / push | 500 N / 200 N | `HandMuscles` |
| Grab joint break force/torque | 20,000 / 20,000 | `CollisionSensor` |
| Grab delay | 0.1 s + ≤0.14 s (pitch-change scaled) | `HandMuscles` |
| Grab latch range / normal dot | 0.5 m / >0.7 static, >0.4 dynamic | `CollisionSensor` |
| Aim-assist capsule / snap radii | 0.5 m / 0.2–0.3 m | `HandMuscles` |
| Hand-to-hand climb step | 0.2 m | `CollisionSensor` |
| Arm segment mass (normal / heavy) | 5 kg / 20 kg | `Ragdoll` |
| Knockdown impulse threshold | 30 over 2 frames → 3 s unconscious | `Human` |
| Wake-up / strength ramp | 2 s / 3 s | `Human`, `TorsoMuscles` |
| Velocity-change governor | 1000 × dt per frame (accel only) | `Human` |
| Max angular velocity (all bodies) | 10 rad/s | `Human` |
| Drag (play / menu) | 0.05 / 0.1 | `Human` |
| Slide angle (enter / exit) | >45° / <37° (60-frame avg) | `Human` |
| Step-to-align angle (free / grabbing) | 90° / 75°, 0.5 s | `LegMuscles` |
| Idle breathing cycle | 3 s, torso bend 1 → −0.5 | `TorsoMuscles` |
| Stick ramp to full deflection | 1 s (3× slower above 0.8) | `HumanControls` |
| Camera pitch clamp | ±80° | `HumanControls` |
| Step-up impulse factor | 1.5× horizontal impact | `Ball` |

---

## 5. CONCRETE WIRING LIST for Bannon

Bannon's pipeline is different from HFF's — Bannon consumes joint **positions** from 973 banked 2K
clips (`studioApplyClipPose → Spring3 → stepAR`, Rapier motors chase position targets) while HFF has
no clips at all. So the wiring is **blend, not replace**: keep the clips as the pose authority, and
add an HFF-style *force layer* underneath/around them. Ranked by value for the movement fix:

### Tier 1 — do these first (highest leverage, directly portable)

1. **Port `StabilizeHorizontal` verbatim as the balance controller.** Force between the support point
   (feet midpoint / ring contact) and the hips, and a second, weaker one to the head:
   `F = (supportPos + supportVel·dt − topPos − topVel·dt·3) × topMass/dt`, equal/opposite on the
   support. Gains: hips 1.0×, head 0.2×, scaled by a `lift` factor per state. This is the single
   piece that makes a ragdoll stand up without looking nailed to the floor. *Evidence: `TorsoMuscles.cs`
   `StabilizeHorizontal`, `ApplyTorsoPose`.*
2. **Graded spine PD (retune motors per segment).** Replace any uniform motor stiffness with HFF's
   gradient: head stiffest, hips loosest — spring/damping roughly head 2/10, chest 2/10, waist 1/15,
   hips 0.5/20 (scaled to Bannon's units; preserve the *ratios*, especially damping 5:1 → 40:1 down
   the chain). In Bannon terms: per-joint Spring3 stiffness decreasing down the spine, damping
   increasing. This produces the ripple instead of the rigid-stick look. *Evidence: `TorsoMuscles.cs`
   `ApplyTorsoPose`.*
3. **Anti-gravity lift: 0.8 × weight, distributed along the spine.** Apply upward force totalling
   80% of body weight, split head 20% / chest 60% / waist 20% / hips 0% shifting toward the hips as
   the body leans forward. Scale by state: 1.0 idle/walk, 0.3 falling, ramp `clamp01(t/3s)` after
   knockdown. This is what lets clips drive pose while the body still feels light and alive instead
   of either floaty (100%) or dead (0%). *Evidence: `TorsoMuscles.cs` `ApplyTorsoPose`.*
4. **Port `ConstantAccelerationControl.Solve` for hand/grapple targets.** It's ~130 lines, self-contained,
   no Unity dependencies beyond Vector3 math. Use it to drive hands toward grapple targets with a
   max-acceleration budget (`maxForce / effectiveMass`, dead zone 0.1) instead of snapping hands to
   clip positions. Hands arrive with weight and settle softly. *Evidence: `ConstantAccelerationControl.cs`,
   `HandMuscles.cs` `PlaceHand`.*
5. **Newton's-third-law reactions on every upper-body force.** Whatever force the arms/torso apply,
   apply the negative to the hips when free, or redistribute to chest + support point when holding
   something. Implement the `feedbackForce` pattern: torso returns its net applied force; legs
   receive it and push it into the ground (stand: 20% support / 40% each foot; gait: 20% to the
   stance foot). This is what makes weight *visible*. *Evidence: `HumanMotion2.OnFixedUpdate`,
   `TorsoMuscles.ApplyTorsoPose` return value, `LegMuscles.StandAnimation`/`AnimateLeg`.*

### Tier 2 — the feel layer

6. **Momentum-aware jumps/strikes.** Compute jump/strike impulses from target height/airtime minus
   *existing whole-body momentum* (`momentum = Σ v·m`), never a fixed number; distribute the impulse
   across all bodies (0.1 core / 0.05 limbs) and push the reaction into the ground. *Evidence:
   `LegMuscles.JumpAnimation`, `Human.momentum`.*
7. **Grapple = HFF grab.** A grab is a fully locked 6-DOF joint with break force 20,000 (scale to
   Bannon units), gated by: hand within 0.5 m of target, surface normal facing the hand, and a
   0.1–0.24 s engagement delay. While grabbed, arm force pulls the *body* toward the hand (climb
   mode: force lerp 450→800 N with reach height), capped at 600 N vertical. Releasing one hand
   mid-swing preserves momentum — that's the HFF swing, and it's the Irish-whip physics for free.
   *Evidence: `CollisionSensor.GrabCheck`, `HandMuscles.PlaceHand`.*
8. **Aim-assist snap for grapples.** Capsule sweep (0.5 m radius) along shoulder→target, snap to a
   valid grab point within 0.2–0.3 m, pull toward surfaces otherwise. Makes grapples feel intentional
   without feeling magnetic. *Evidence: `HandMuscles.FindTarget`.*
9. **Procedural gait blended under clips.** 5-phase leg cycle at 1.5 Hz, legs 0.5 out of phase:
   lift (thigh toward walk+down, shin back, foot +20 N up) → swing → plant (stance foot takes 20% of
   torso feedback) → push-back → trail. Use it to *fill between* clip keyframes during ring movement
   so feet stop skating, and as the fallback when no clip covers a transition. *Evidence:
   `LegMuscles.AnimateLeg`, `RunAnimation`.*
10. **Input inertia.** Ramp walk input to full over 1 s, snap to zero on reversal, 3× slower above
    0.8 deflection. Apply to ring movement so direction changes have weight. *Evidence:
    `HumanControls.FilterAxisAcceleration`.*
11. **Knockdown/stun from impulse.** Summed hit impulse > 30 over 2 frames → drop holds, ragdoll
    3 s, 2 s wake, strength ramps over 3 s. Directly maps to Bannon's stun/knockdown states — and
    the ramp is what sells "getting up hurt" instead of popping back to full strength.
    *Evidence: `Human.FixedUpdate`, `ProcessUnconscious`, `TorsoMuscles` lift ramp.*

### Tier 3 — stability + polish (cheap, high value)

12. **Velocity-change governor.** Clamp per-body Δv to `1000 × dt` per frame, but let decelerations
    pass unclamped. Prevents physics explosions from big slams while keeping impacts hard.
    *Evidence: `Human.FixedUpdate` velocity-limit loop.*
13. **Global caps:** max angular velocity 10 rad/s per body; drag 0.05. *Evidence: `Human.InitializeBodies`,
    `LimitFallSpeed`.*
14. **Anti-stretch limited joints** hand↔chest and foot↔hips at rest length (linear-limited, rotation
    free) so limbs can't separate under slam loads. *Evidence: `Ragdoll.AddAntistretch`.*
15. **Self-collision ignore pairs** between adjacent segments (22 pairs in HFF). *Evidence:
    `Ragdoll.SetupColliders`.*
16. **Slide/hysteresis for ring-edge and apron:** 60-frame rolling average of ground angle; >45°
    friction 0 (slide), re-grip <37°. *Evidence: `Human.ProcessFall`, `LegMuscles.OnFixedUpdate`.*
17. **Step-up impulse:** convert horizontal impact into vertical impulse (×1.5) when a step is
    detected — for ring steps / apron / barricade traversal. *Evidence: `Ball.HandleCollision`.*
18. **Idle life:** 3 s breathing sway on the torso; arm swing anti-phase to legs, tonus ∝ walk speed;
    free-fall flail (small random torque + anti-phase sine on hips/chest). Never let the body go
    dead still. *Evidence: `TorsoMuscles.IdleAnimation`/`FreeFallAnimation`, `HandMuscles.AnimateHand`.*
19. **Step-to-align:** if hips face >90° from facing direction (75° while holding), run the gait at
    half tonus for 0.5 s to shuffle feet around. Kills the "feet planted, torso twisted" look.
    *Evidence: `LegMuscles.OnFixedUpdate` Idle case.*
20. **Look-driven posture.** Head/chest/waist/hips steer toward the *look/facing* direction with the
    graded springs (§4) — in Bannon, "look" = facing the opponent. Intention reads before motion.
    *Evidence: `TorsoMuscles.ApplyTorsoPose`.*

### What NOT to take from HFF

- **The ball.** HFF's hidden rolling sphere is why Bob feels drunk — great for a comedy puzzle game,
  wrong for wrestlers who must plant, pivot, and sell. Bannon should keep feet-grounded locomotion
  and take the *balance controller and force layer*, not the drive-ball. (If ring movement ever needs
  a cheat for smooth gliding, the ball is the documented fallback — `RotateBall` + 300 N — but it
  should not be the default.)
- **No clips at all.** HFF's 100%-procedural approach is why its characters can't do a convincing
  punch. Bannon's 973 clips are the advantage — HFF's layer adds life *around* them, it must not
  replace them.
- **The 0.1–0.24 s grab delay and 0.5 m latch range** are tuned for comedy fumbling; tighten both
  for wrestling (grapples must connect fast) but keep the *mechanism* (delay + range + normal check).
- **Tonus 0 one-handed hang** (torso goes limp unless both hands engage) is a climbing rule, not a
  wrestling rule — don't import it; one-armed carries and holds must keep torso tone.

---

## 6. How the fix lane should use this

1. Start with Tier 1 items 1–3 (balance controller + graded spine + lift) — they are one coherent
   subsystem (`TorsoMuscles.ApplyTorsoPose` + `StabilizeHorizontal`) and can be prototyped against a
   single standing wrestler before touching clips.
2. Then item 4 (hand solver) + item 7 (grapple-as-grab) together — they share `PlaceHand`'s
   free-vs-grabbed force routing, which is the core of making holds feel physical.
3. Then item 5 (feedback forces) to connect the upper body to the legs — this is the weight-shift
   piece, and it only works once 1–4 exist.
4. Tier 2/3 items are independent and can land in any order after that.
5. All constants in §4 are starting values from a ~70 kg-ish Unity character at 1× gravity scale;
   rescale forces by Bannon's body masses (HFF forces are in newtons against masses of 5 kg/limb —
   the *ratios* matter more than the raw numbers).

## 7. Sources & provenance

- Primary: decompiled HFF source, GitHub `2837164889/HumanFallFlat`, master branch, pushed
  2020-07-11 (ILSpy decompilation of `Assembly-CSharp.dll`). Local copy:
  `sources/HumanFallFlat-master/`, tarball SHA256
  `f7422ed89d539b2f71808ad5f71364356fa69efb42a3ae64e65bdeb196aee1b3`. Key-file hashes:
  `sources/KEY_FILES.sha256`. Repo README states the code is GPLv3 and HFF's copyright belongs to
  No Brakes Games; this study uses it for research only, per Mars's standing teardown method
  (study public sources, build original equivalents — no HFF code is copied into Bannon, only
  techniques and tuned constants are referenced).
- Corroborating write-ups: Abreu (Medium, 2020), h5tide (2026), UAL case study (2021), Steam
  developer quote — URLs in §1.
- No game files were downloaded, no purchase was made, no account was created, no git command was
  run, nothing was committed or pushed, the engine was not modified.
