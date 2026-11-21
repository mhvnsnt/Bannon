# S4 — Gang Beasts Teardown: Floppy Ragdoll Physics, and What Bannon Takes From It

- **Lane:** S4 (study), Bannon verify-and-complete program
- **Date:** 2026-11-19
- **Source game:** Gang Beasts v1.27 (Boneloaf), Unity IL2CPP 2021.3.33f1, on the Oracle VM at `/data/alt-sources/gang-beasts/Gang.Beasts.v1.27/game/` (1.3 GB, sourced by the steam-alt lane; NOT re-downloaded)
- **Method:** Cpp2IL 2022.0.7 recovery of 106 assemblies (12,313 methods mapped by RVA) + ILSpy decompile of `Assembly-CSharp.dll` (1,435 files) + UnityPy asset dumps of the Beast prefab bundle (`core-beasts_assets_all_*.bundle`, typetrees intact) + capstone disassembly of 30 key gameplay methods with RIP-relative float-constant recovery + public sources (dev interviews, patch notes, wiki, Steam guides, Thunderstore mods)
- **Mars directive:** Gang Beasts physics is "very similar to the physics we want but on wrestling moves." Decode/decrypt authorized by Mars 2026-11-19.
- **Labels used throughout:** **OBSERVED** = seen in the game files/dumps; **STATED** = dev/docs/wiki/community said it; **INFERRED** = my read from the evidence (flagged where the assignment of a constant to a meaning is a best-fit, not a proof).

## Evidence (local copies)

- `evidence/decompiled/` — full ILSpy decompile of Assembly-CSharp.dll (method bodies are stubs — Cpp2IL dummy DLLs — but fields, constants, signatures, and RVAs are real)
- `evidence/rva_map.txt` — 12,313 methods, RVA → name
- `evidence/beasts_dump.txt` — Beast prefab hierarchy, rigidbodies, joints, colliders
- `evidence/joints_dump.txt` — joint limits per body part
- `evidence/drives_dump.txt` — joint drives per body part
- `evidence/probe7_out.txt` — PhysicsManager/TimeManager + MonoBehaviour script inventory
- `evidence/probe8_out.txt` — serialized MonoBehaviour values (StatusHandeler, Actor, per-part CollisionHandeler + InteractableObject)
- `evidence/disasm_out.txt` — disassembly summaries (calls + float constants) for 30 methods

---

## 1. Executive summary — the headline findings

1. **The whole character is a 21-rigidbody ragdoll driven by code, not animation.** There are no canned combat animations. Every punch, grab, lift, climb, run step, and get-up is *procedural "physics animation"*: pose targets + torque alignment (`AlignToVector`) + velocity impulses applied to rigidbodies. The skeleton mesh is just skinned to the ragdoll. **This is the single most important takeaway for Bannon:** wrestling moves can be pose-target + torque sequences on a ragdoll, not clips.
2. **The "floppy" recipe is: no joint motors at all.** Every ConfigurableJoint drive in the prefab has spring = 0, damper = 0. The only active joint element is a slerp drive with damper = 1000 and maxForce = 4 — a whisper of angular damping. Pose comes entirely from runtime forces. Floppy vs stiff is a dial on *torque authority*, not joint stiffness.
3. **Gravity is −20, double Earth's.** OBSERVED in PhysicsManager. Combined with 50 Hz fixed timestep and solver iterations 8/5 (above Unity defaults), the sim is snappy and heavy — bodies fall fast and hit hard, which is why throws and slams feel weighty.
4. **Locomotion is a ball.** An invisible 10 kg sphere (r = 0.20 m, zero friction) hangs under the crotch on a spring-loaded vertical joint. To run, the game *rotates the ball* (`RunCycleRotateBall`) and poses the legs around it. The devs said it outright (STATED, MCV interview): short legs because "there's an invisible ball between them, which helps them not only move around, but also helps with collision detection on the ground. They don't have feet because the feet were getting caught on things."
5. **Grab = a runtime joint + a stamina meter.** Grabbing creates a real ConfigurableJoint between hand and target at the contact point. Holding it drains stamina (INFERRED 5/20/50 per second by grab type); at zero stamina the grip auto-releases. Escape is physical: break the joint's force limit, drain the holder, or hit them.
6. **Damage is velocity-based with per-part multipliers, and KO is a two-trigger system.** 100 HP; any single-frame hit over 40 damage instantly KOs; KO time grows +1 s per recent KO (max 6 s) and decays over 60 s awake. Head/stomach/crotch take 5× damage (weak points). A KO'd beast is a *pure* ragdoll — the Unconscious state applies zero forces (OBSERVED in disassembly).
7. **Strikes auto-aim.** A targeting system sphere-casts for upper/lower-body targets (4 m forward, 2 m back) and steers punches/grabs/headbutts at prioritized body parts (head/stomach/crotch = Highest priority). The floppy look hides a generous aim assist — this is what makes the game playable at all.
8. **Getting up is emergent, not animated.** There is no get-up clip. When conscious, `Stand()` torques the torso upright and the spring-ball re-centers under the hips. The same weak torque authority that makes the game floppy is what makes recovery look like a struggle.
9. **The wire-up is a direct map to Bannon's existing systems:** grab joint → grapple resolver; stamina drain → exertion; lift strength vs body weight → BANNON_LIFTPHYS; velocity damage + weak points → damage resolver; KO timer → down/stun states; pose-target torque → the move-animation layer (on top of Bannon's real mocap/game-data animations, not instead of them).

---

## 2. Architecture: the Femur framework

Gang Beasts' character code lives in a namespace called `Femur` — Boneloaf's internal character framework. One `Actor` (the beast) is split into handler components, each owning one concern (OBSERVED, `Femur/*.cs`):

| Handler | Owns |
|---|---|
| `Actor` | Identity, state machine (`ActorState` flags), handler wiring, `liftStrength`, `groundSpeed`, punch modifiers, `TweakAllRBs`/`TweakRB` (runtime rigidbody tuning) |
| `BodyHandeler` (+ `BodyHandeler_HumanoidMediumEctomorphv2`) | Body-part registry (`BodyPart` per part: transform, rigidbody, collider, interactable, collision handler, renderer, buoyancy), grab joints (`leftGrabJoint`/`rightGrabJoint`), solver iterations, setup |
| `ControlHandeler` / `ControlHandeler_Human` / `ControlHandeler_Computer` | Input → intent. The `*Check()` methods: `PunchGrabCheck`, `LiftCheck`, `ClimbCheck`, `KickStompCheck`, `JumpRunCheck`, `DuckCheck`, `FallCheck`, `GroundCheck`, `RunCheck`, `ReviveCheck`, `IdleCheck`, `SwimCheck`, `DriveCheck`, `InputSpamCheck` |
| `MovementHandeler` / `MovementHandeler_HumanoidMediumEctomorph` | Intent → physics. State methods (`Stand`, `Run`, `Jump`, `Fall`, `Climb`, `Swim`, `Drive`, `Idle`, `Dead`, `Unconscious`) + limb actions (`ArmActionPunching/Grabbing/Elbowing`, `HeadActionHeadbutting`, `LegActionKicking`, each with Readying/Resetting phases) + `AlignToVector` |
| `StatusHandeler` | HP, stamina, KO/unconscious timing, damage intake, invincibility, status bars |
| `TargetingHandeler` | Auto-aim: sphere overlap, upper/lower interest colliders, throw targets |
| `CollisionHandeler` (one per body part) | Per-part collision: damage calc, grab attach, ground check, sounds |
| `GrabCollisionHandler` (hands only) | Hand contact → grab attach |
| `GroundCollisionHandler` (legs + ball + waist) | Grounded state |
| `EffectsHandeler` | Impact/KO/grab sounds (light/heavy × foot/limb/body/head), blinking, voice |

`ActorState` is a flags enum (OBSERVED): `Dead = 1, Unconscious = 2, Stand = 4, Run = 8, Jump = 16, Fall = 32, Climb = 64, Swim = 128, Drive = 256, Idle = 512`.

**Bannon mapping:** this handler split is a good shape to mirror — resolver (control), physics animation (movement), health/stamina (status), targeting (aim assist) as separate systems with a flags state machine on top. Bannon's resolver/stamina/physics-laws split already rhymes with it.

---

## 3. Global physics settings (OBSERVED, `globalgamemanagers` typetree)

| Setting | Value | Note |
|---|---|---|
| Gravity | (0, −20, 0) | **Double Earth gravity.** The single biggest feel number. |
| Fixed timestep | 0.02 s (50 Hz) | Max allowed timestep 0.04 |
| Solver iterations | 8 | Unity default is 6 |
| Solver velocity iterations | 5 | Unity default is 1 — much stiffer joint solving |
| Contact offset | 0.01 | |
| Sleep threshold | 0.01 | Bodies sleep easily when still |
| Bounce threshold | 2.0 m/s | Impacts below this don't bounce |
| Max depenetration velocity | 10 | |
| Max angular speed | 7 rad/s | Caps spin — prevents wild ragdoll pinwheels |
| Adaptive force | ON | |
| Solver type | 0 (Projected Gauss-Seidel) | |

**Why it matters:** −20 gravity + 50 Hz + strong solver iterations = heavy, fast-settling bodies that still resolve joint chains without exploding. The 7 rad/s angular cap is a quiet hero: it keeps thrown bodies from spinning absurdly. **Wire-up note:** Bannon in UE5/Chaos should start from these as tuning targets (gravity scale ~2×, substeps on, angular velocity cap), then tune to taste — don't copy blindly, since Chaos ≠ PhysX.

---

## 4. Body structure — the ragdoll (OBSERVED, `core-beasts` bundle)

Three prefabs share one structure: `actor_humanoidMediumEctomorph` (normal), `(Big)` (root scale 1.2×), `(Tiny)` (root scale 1.0 in the bundle — its small size is applied at runtime, mechanism not recovered).

### 4.1 Parts and masses (one beast = 21 rigidbodies)

| Part | Mass (kg) | Collider | Notes |
|---|---|---|---|
| hips (root) | 10 | Capsule r0.178 h0.49, horizontal | No joint — the root body |
| waist | 10 | Capsule r0.18 h0.49, horizontal | |
| stomach | 5 | Capsule r0.116 h0.437, horizontal | Weak point |
| chest | 10 | Capsule r0.193 h0.55, horizontal | |
| head | 5 | Sphere r0.212, center (0, 0.165, 0.057) | Weak point; big sphere, no neck |
| crotch | 5 | Capsule r0.10 h0.35, horizontal | Weak point |
| arm L/R | 5–10 (varies by prefab instance) | Capsule r0.066 h0.404, vertical | |
| forearm L/R | 5 | Capsule r0.049 h0.409, vertical | |
| hand L/R | 5–10 (varies by prefab instance) | Sphere r0.04 | Tiny grab spheres |
| thigh L/R | 5 | Capsule r0.06 h0.30, vertical | Short — the ball does the work |
| leg L/R | 5 | Capsule r0.05 h0.20, vertical | |
| foot L/R | 5 | Sphere r0.01 | Effectively no feet (STATED: feet got caught on things) |
| ball (+ ball_proxy) | 10 | Sphere r0.20, **ZeroFriction** | The invisible locomotion ball |
| spring_helper | 10 | Sphere r0.10 | Spring mount between crotch and ball |

- **Total mass ≈ 130–145 kg** (INFERRED sum; per-part values vary slightly across the three prefab instances, so the total is a range, not exact).
- **All rigidbodies:** drag 1.0 in prefab → **1.6 at runtime** (`RigidbodySettings`; confirmed by 1.13 patch notes: "Adjusted character drag to 1.6 (from 2)"), angular drag 0.5, interpolate on, discrete collision detection, no constraints, gravity on, non-kinematic.
- **ZeroFriction material** (OBSERVED): dynamic friction 0, static friction 0, bounciness 0 — on the ball proxy. The ball rolls/slides with no grip of its own; all traction is code.
- **Meshes are separate:** `actor_body_skinnedMesh` + `actor_head_skinnedMesh` are skinned to the ragdoll; the visible body is a sock over the physics skeleton. Finger/thumb helpers exist as mesh-only transforms (no physics).
- **Per-part extras:** every part carries a `CollisionHandeler`, an `InteractableObject`, a `SimpleBuoyancy`, a `SegmentSuppressor` (velocity clamp, threshold 100 m/s — anti-explosion), and network sync components. Arms also carry `DominantRigidbody`.

### 4.2 The ball and spring — the core trick

- `ball_collider` / `ball_proxy` (10 kg, r0.20, zero friction) hangs from `spring_helper` (10 kg) on a **fully free** joint.
- `spring_helper` hangs from `crotch` on a joint with **Y linear motion free, linear limit 0.1 m** — the spring travel is 10 cm vertically; X/Z locked, all angular locked.
- The ball sits between the short legs, touching the ground. It is the beast's real "foot": ground collision, rolling locomotion, and a self-righting keel (a heavy ball under the hips wants to hang straight down).
- **There is no joint spring on the spring joint in the prefab** (all drives 0) — the "spring" behavior is code-driven forces at runtime (INFERRED; the Y-free joint just permits the travel).

### 4.3 Joint topology and limits (OBSERVED)

All joints are `ConfigurableJoint`, `breakForce = breakTorque = ∞` (never break), projection off, preprocessing off, no limit bounciness. Motion enum: 0 = Locked, 1 = Limited, 2 = Free.

| Joint (child → parent) | Linear | Angular | Limits |
|---|---|---|---|
| waist → hips | Locked | Limited all | X ±40°, Y/Z 20° |
| stomach → waist | Locked | **Locked** | — (rigid torso segment) |
| chest → waist | Locked | Limited all | X ±40°, Y/Z 20° |
| head → chest | Locked | Limited all | X ±40°, Y/Z 40° |
| arm → chest | Locked | Limited all | X −64°..90° (R) / ±90° (L), Y 20°, Z 80° (R) / 120° (L) |
| forearm → arm | Locked | X Limited, YZ Locked | X 0..120° (one-way hinge — elbow) |
| hand → forearm | Locked | **Free** | Left ±5°/10°; right reads 0° (quirk, §10) |
| thigh → hips | Locked | Limited all | X ±80°, Y/Z 20° |
| leg → thigh | Locked | X Limited, YZ Locked | X −90..0° (one-way hinge — knee) |
| foot → leg | Locked | **Locked** | — (feet are dead weight) |
| crotch → hips | Locked | **Locked** | — |
| spring → crotch | **Y Free** (limit 0.1 m), XZ Locked | Locked | The vertical spring |
| ball → spring | Locked | **Free** | Rolls freely |

### 4.4 The floppy recipe (OBSERVED — the most important table in this report)

Every joint drive in the prefab:

| Drive | positionSpring | positionDamper | maximumForce |
|---|---|---|---|
| X / Y / Z linear | 0 | 0 | ∞ (3.4e38) |
| Angular X / Angular YZ | 0 | 0 | ∞ |
| **Slerp** | 0 (a few instances: 10) | **1000** | **4** |

**There are no joint motors.** The ragdoll holds no pose by itself. All posture comes from runtime code forces (`AlignToVector` torques + direct rigidbody forces/velocities). The slerp drive's damper 1000 / maxForce 4 is just enough angular damping to stop infinite spin — a whisper, not a motor.

**What makes it floppy vs stiff (INFERRED from the above, stated plainly):**
- Floppy = zero joint springs + weak torque authority (slerp maxForce 4) + heavy parts (5–10 kg) + high drag (1.6) + strong gravity (−20). Limbs lag behind the body and overshoot.
- To stiffen a Gang Beast you'd raise slerp spring/maxForce and torque authority. To make Bannon's wrestlers *less* floppy than Gang Beasts but still physical, the dial is the same: torque authority + joint drive strength, per body part, per state (e.g. full authority during a move's "pose" phase, near-zero during the "reaction/sell" phase).

---

## 5. Locomotion — running on a ball (OBSERVED code structure + INFERRED constants)

- **Run** (`Movement.Run`, RVA 0x44B720): calls `RunCycleRotateBall()` + `RunCyclePoseBody()` + `RunCyclePoseArm/Leg(Side, Pose)`. Float constants in `Run`: 0.15, 0.2 (INFERRED: cycle timing/phase).
- **RunCycleRotateBall** (RVA 0x452550): applies torque/velocity to the ball to roll it in the move direction. Constants: 0.01, 2.5, ×5, 15, 20, ÷40, 180 (INFERRED: ball drive params; 180 likely a degrees clamp).
- **Run cycle poses:** `leftLegPose/rightLegPose/leftArmPose/rightArmPose` (`Pose` = position + rotation targets), advanced by `cycleTimer`/`cycleSpeed` with a `_cycleModifer`. Legs and arms are posed around the rolling ball — the legs don't propel; they mime running while the ball rolls.
- **Stand** (`Movement.Stand`, RVA 0x452F30): `AlignToVector` torques on parts to hold upright. Constants 0.1, 2.5, 3, 4, 5 (INFERRED: stability/speed args per part).
- **`AlignToVector(part, alignmentVector, targetVector, stability, speed)`** (RVA 0x4672C0) is the core primitive: torque a body part so one of its axes points at a target vector, with stability (how hard it holds) and speed (how fast it turns). Uses 57.2958 (rad→deg) and clamps 0.2 / 10 (INFERRED: angle clamp / max torque).
- **Grounding:** `GroundCollisionHandler` on legs + ball (+ waist in one prefab). `onGround`/`offGroundDelay`/`groundCheckDelay` in `ControlHandeler`. Movement only applies run forces when grounded; `airSpeed` governs air control.
- **Swim** has its own cycle (`swimCycleTimer/speed`, swim poses) — same architecture, different poses. **Drive** is a separate state (vehicles).
- **Fields (OBSERVED):** `Actor.groundSpeed`, `Movement.runForce`, static `runVectorForce10/5/2`, `counterForce` (INFERRED: run force scaled by something in 3 tiers, with a counter-force for stopping/turning). Values are set at runtime, not in the prefab — **not recovered** (§11).

---

## 6. Grab mechanics (OBSERVED structure + INFERRED numbers)

### 6.1 How a grab attaches
- Only the hands can grab: `grabCheck = 1` on hand colliders only (OBSERVED, all other parts 0). `GrabCollisionHandler` sits on both hands and fires on `OnCollisionStay`.
- On hand contact while the grab button is held, `CollisionHandeler.GrabCheck` → `LeftGrab`/`RightGrab` creates a **runtime `ConfigurableJoint`** (`BodyHandeler.leftGrabJoint` / `rightGrabJoint`) between the hand and the grabbed rigidbody at the contact point (OBSERVED signatures + fields).
- `CheckIGrabTarget` validates the target (implements the grab interface / interactable check). `GrabEvent` components on grabbable objects fire `Grab(Joint)`; `GrabSyncTrigger` syncs it over the network.
- `GrabCheck` disassembly contains a `mulss 15000` — **INFERRED: grab joint break force ≈ 15,000** (× some factor — possibly mass or `grabStrengthMul`). Treat as a starting value for Bannon, not gospel.
- `LeftGrab`/`RightGrab` constants: 0.4, 0.9, 1.1, 180 (INFERRED: joint anchor/drive setup values; 180 likely an angular parameter).
- **Grab targeting (aim assist):** `TargetingHandeler` sphere-overlaps colliders (array of 64) around upper/lower targeters; reach: forward-upper 4 m, backward-upper 2 m, forward-lower 2 m, backward-lower 2 m, broad 4 m (OBSERVED constants). Targets are ranked by `InteractableObject.Priority`: head/stomach/crotch = Highest (5), chest/waist/hips/leftHand = High (4), everything else = Medium (3) (OBSERVED prefab values). The game steers your hands at the good targets — without this, grabbing with floppy arms would be unplayable.
- **Grab while moving:** 1.13 patch notes (STATED) — "Adjusted force and attraction distances when grabbing to help reaching close targets", "Added slightly more force to the arms in the stage just before punch and grabs", "Adjusted targeting to be slightly more weighted to the players input direction." The reach is a magnet: arms get extra force toward the target just before contact.
- `ArmActionGrabbing` (RVA 0x43D540) is the biggest limb method (1,392 instructions): reach targeting + `AlignToVector` + attraction forces. Constants include ÷100, ÷800, ×200 (INFERRED: attraction force falloff by distance).

### 6.2 Holding, stamina, and escape
- **Holding drains stamina, always** — even with feet on the floor (STATED, 1.13 patch notes: "Stamina now always drains when grabbing… to prevent people from getting into exploitable positions where they can hang on forever… reduce stalemates where someone can hang on to another player indefinitely").
- **Drain rates (INFERRED):** `StatusHandeler.UpdateGrab` contains `mulss 5 / 20 / 50` — mapping cleanly onto the `Grab` enum `DrainSlow / DrainMedium / DrainFast`. All beast body parts are `DrainSlow` (OBSERVED prefab), so holding a beast drains **~5 stamina/s** (100 stamina ≈ 20 s max hold on a fresh meter — but see §8: climbing/lifting also drains). `UpdateGrab` also references 0.05 / 0.1 (INFERRED: tick/timing) and −20.
- **At zero stamina the grip releases:** `UpdateGrab` calls `ResetLeftGrab`/`ResetRightGrab` (OBSERVED calls).
- **Escape routes (OBSERVED + STATED):** (a) exceed the joint break force by struggling/momentum; (b) outlast the holder's stamina; (c) hit the holder — damage can KO them, and KO drops grabs (`UpdateHealth` → `ResetLeftGrab`/`ResetRightGrab`, OBSERVED); (d) grab back — a grabbed victim who grabs the holder's hair halves their lift height (STATED, community guide); (e) the holder releases voluntarily.
- **Grabbed objects get heavier/lighter on demand:** `OnGrabSetRigidValues` overrides a grabbed object's mass and inertia tensor while held (`GrabMass`, `GrabInertia`, `SetInertia`) and restores defaults on release (OBSERVED). This is how lifting a dumpster vs a cone can feel different without changing the objects.
- **Grab types** (`InteractableObject.Grab`, OBSERVED enum): `Ignore, Break, DrainSlow, DrainMedium, DrainFast, Perminant`. `Break` = grip breaks immediately (used for breakable/unsuitable targets); `Perminant` = never drains (ledges/rails presumably).
- **Punch vs grab — same button:** tap = punch, hold = grab. `ControlHandeler_Human.PunchGrab` (RVA 0x461220) discriminates via `IsThisArmHeldDown / IsThisArmJustUp / IsThisArmJustDown` + timers (`armActionDelay`, `armActionTimer`, `left/rightPunchTimer`, `punchTimer`). Constants 0.1 / 0.2 / 0.3 / 0.5 / 0.8 / 1 / 1.2 (INFERRED: tap/hold windows and punch cooldowns) and 35 / 40 / 80 (INFERRED: punch forces). Both-mouse-buttons / both-bumpers = double grab or double punch (STATED).

### 6.3 What Bannon needs to build (grab)
- Per-hand grab joints (runtime ConfigurableJoint equivalent in Chaos: `PhysicsConstraint` created at runtime) attached at the contact point, with a break-force limit.
- A per-target grab-type table (ignore/break/drain-slow/medium/fast/permanent) + a priority table for aim assist.
- Stamina drain while holding, scaled by grab type; auto-release at zero.
- Reach magnetism: steer the grabbing limb toward the best target in range before contact.
- Tap-vs-hold discrimination on the grapple input, with the same button doing strike on tap.

---

## 7. Lift / carry / throw (OBSERVED structure + STATED timings)

- **Lift** (`ControlHandeler_Human.LiftCheck`, RVA 0x460C50): hold the lift button (Triangle/Y/Shift) while grabbing. Sets `lift`/`liftTimer`; plays a voice grunt (`VoiceBox`). Constants 0.1 / 1 / 4 (INFERRED: lift timing/force staging).
- **`Actor.liftStrength`** exists as a field but is **0 in the prefab** — set at runtime (value not recovered, §11). Lift takes **1–2 seconds** depending on the victim's wiggling (STATED, controls guide). Releasing lift drops the victim.
- **Carrying:** the victim hangs from the grab joints overhead; the carrier's own balance is affected (the extra 130+ kg on top shifts the center of mass — emergent, no special code needed beyond the joint + masses). Lifting while the victim grabs back halves lift height (STATED).
- **Throw:** release the grab buttons while moving/spinning. Throw direction = movement input; running + jumping extends range; spinning adds rotational velocity (STATED). `GameplayModifiers.throwStrengthMul` scales it. `TargetingHandeler` maintains a `throwTarget` and rescans throw points every 0.25 s (OBSERVED const `RequiredThrowPointRescanTime`), with `_throwPoints` around the arena (INFERRED: AI throw targeting; may also feed the player's throw assist).
- **Throw strength was increased slightly in 1.13** (STATED patch notes), and grip break threshold increased slightly in the same patch — the devs tune throw vs grip as a pair.
- **Slam variant (STATED, community "Dirt Feeder"):** grab legs, lift so the victim hangs upside down, release lift to slam them into the ground — damage comes from the fall velocity (see §9), not a slam animation.
- **Suplex (STATED, community):** grab + jump + mid-air lie-down moving backward. Emergent — no suplex code exists. This is the proof that wrestling moves can emerge from grab + lift + body positioning + physics.
- **Piggyback:** `Piggyback` component (`hipJoint` ConfigurableJoint, `AttachToSeat`, `MakeWeak`, `OnJointBreak`) — carrying on the back, used for seats/vehicles. Same joint-carry pattern as the grab.

### What Bannon needs to build (lift/throw)
- Lift = sustained upward force on the grabbed body vs its weight, gated by `liftStrength` vs victim mass, over ~1–2 s, costing stamina/exertion (this is BANNON_LIFTPHYS territory — see §12).
- Struggle: victim input applies counter-force / reduces effective lift (the "wiggling" factor).
- Throw = release with inherited velocity + an impulse along the input direction; no throw animation needed.
- Carry shifts carrier balance physically (mass on top of the ragdoll) — don't fake it with an animation penalty.

---

## 8. Stamina (OBSERVED prefab values + INFERRED rates)

| Field (StatusHandeler, prefab) | Value |
|---|---|
| maxStamina | 100 |
| staminaRegeneration | 2/s |
| healthRegeneration | 5/s (for reference) |
| alwaysDrain | flag exists (per-interactable + status) |

- `UpdateStamina` (RVA 0x469740): constants 0.01 / 0.1 / 0.2 / 0.5 / 0.8 / 1, ×80, −100 (INFERRED: regen/drain staging, low-stamina vibration at some threshold — it calls `SetVibration`).
- `staminaVibrateTimer` — controller vibrates as stamina runs low (OBSERVED field).
- Stamina is the anti-stall resource: it bounds how long you can hold someone, hang from a ledge, or climb. It regenerates slowly (2/s = 50 s for a full refill from empty), so exertion has long consequences.
- 1.13 fixed a bug where a character could float when grabbing overhead after stamina fully drained (STATED) — i.e. stamina-zero must cut the *lift force*, not just the grip.

### What Bannon needs (stamina → exertion)
- One stamina pool per wrestler, drained by holding/lifting/climbing/struggling, slow regen. Bannon's exertion system is the same shape with wrestling moves as the drain events. The Gang Beasts numbers (100 pool, 2/s regen, 5/20/50 drain tiers) are a sane starting tune.

---

## 9. Strikes — punch / headbutt / kick / dropkick (OBSERVED + STATED)

### 9.1 How a strike works mechanically
- **No animation clips.** Each limb action is a 3-phase state machine: `Readying` (wind the limb back / aim) → `Punching`/`Headbutting`/`Kicking`/`Elbowing` (drive the limb at the target with forces) → `Resetting` (return to neutral). The limb is a rigidbody being pushed, so the hit's power is its *actual velocity at contact* — leaning in, running, and jumping all add real momentum (STATED, tutorial creators: "leaning into a swing adds power").
- **Auto-aim:** strikes steer at the `TargetingHandeler`'s upper/lower interest colliders (see §6.1). 1.13 (STATED): "Increased punch velocity for close targets", "Adjusted how grab and punch's resolve target vectors… significantly improve how often they reach the intended target."
- **Method constants (INFERRED force/timing values):**
  - `ArmActionPunching`: 0.5, 20, 30, 40, 50
  - `HeadActionHeadbutting`: 0.5, 10, 20, 30
  - `LegActionKicking`: 0.01, 2, 4, 10, 20, 25, 30, 100
  - `Jump` (includes dive/dropkick/backflip branches — 19 KB, the biggest movement method): ×40, ×90
  - `PunchGrab` (control side): forces 35, 40, 80
- **Elbows exist** (`ArmActionElbowing` + `ElbowResetting`) — a close-range arm action distinct from punching.
- **Combos are emergent (STATED):** Super Punch (headbutt, then immediately punch — the headbutt windup whips the fist), Charged Headbutt (jump, tap headbutt, hold headbutt), Dropkick (jump + kick mid-air), Super/Mega Dropkick (dropkick + headbutt / + lift), Flipkick (repeated jump + held kick = spinning kicks), Knockout Headbutt (grab both shoulders, then headbutt — "cannot be blocked"), Playing Possum (lie down, then punch on approach). **None of these are coded moves** — they're all input sequences over the same physics. This is the strongest evidence for Bannon's approach: a small set of physical primitives composes into a large move space.

### 9.2 Damage — velocity in, HP out
- **Damage types** (`InteractableObject.Damage`, OBSERVED enum): `Ignore, Default, Object, Punch, Kick, DivingKick, Headbutt, DivingHeadbutt, Knockout, Special_Road, Special_Train, DamageVolume, Critter, CritterAttack`.
- **Damage is computed per collision** in `CollisionHandeler.DamageCheck` (RVA 0x434F80, 1,521 instructions — the biggest combat method): inputs are the collision's relative velocity + velocity magnitude, the two parts' interactables, and the part's `damageModifier`. It calls `StatusHandeler.AddDamage(type, damage, causer)` and `SetVibration` (haptics).
- **Minimum velocity 1.0 m/s** — collisions slower than this deal no damage (OBSERVED, every body part).
- **Per-part damage multipliers (OBSERVED prefab)** — damage taken when *this* part is hit:
  - Head 5, stomach 5, crotch 5 (weak points — matches the wiki)
  - Chest 4, hips 4, waist 4
  - Arms 3, forearms 3, legs 3, left thigh 3, hands 2
  - **Right thigh 1** (quirk — all 3 prefabs; see §10)
  - Ball/spring/feet: `damageCheck = 0` (can't take damage)
- **DamageCheck float constants (INFERRED formula pieces):** fractional multipliers 0.2, 0.3, 0.4, 0.6, 0.7, 0.8, 0.85 (plausibly per-damage-type multipliers, e.g. Punch vs Kick vs Diving variants), integers 4, 5, 10, 20, 25, 30, 40, 70, 80, 140, 200, ÷1100, 1e6. The exact formula (which constant multiplies what) was **not fully recovered** — the velocity→damage mapping needs one more RE pass or live testing (§11).
- **Received-damage modifiers (STATED, wiki):** mid-strike = minor increase; diving attack = major increase; airborne = increase; KO'd = zero damage; waking up = reduced damage fading over 4 s.
- **Strikes apply a damage multiplier to the striking body part** (STATED, wiki): the fist/head/foot that deals damage gets a multiplier — so damage = f(impact velocity × striker multiplier × victim part multiplier × type multiplier).
- **Headshots deal the most damage; kicks the least; dropkicks can one-shot** (STATED, community). The diving headbutt only counts if it hits the opponent's *body*, not their head (STATED, dev note in Steam thread).
- **Self-damage is real:** headbutts can self-KO (STATED). The same velocity rule applies to your own head.
- **Impact feedback:** light/heavy impact sounds per part type (Foot/Limb/Body/Head — `PartType` enum, OBSERVED), haptics (`DAMAGE_HAPTIC_DURATION = 0.2 s`), KO sound, grab enter/exit sounds.

### What Bannon needs (strikes → resolver)
- Strike = limb rigidbody driven at a target; damage from impact velocity × striker multiplier × victim part multiplier × move-type multiplier. Bannon's resolver already has the shape; Gang Beasts supplies the tuning philosophy (weak points at 5×, torso 4×, limbs 3×, hands 2×) and the proof that velocity-driven damage makes "leaning in" and "running start" real mechanics.
- Keep self-damage for headbutts/dives — it balances the strongest moves for free.

---

## 10. KO / unconscious system (OBSERVED fields + STATED rules)

| Field (StatusHandeler, prefab) | Value |
|---|---|
| maxHealth | 100 |
| healthRegeneration | 5/s |
| painThreshold | 5 |
| knockoutThreshold | **40** |
| canDie | false (HP never kills — elimination is only by hazards/falls) |
| _damageModifer | 1.0 |
| kInvincibleTime (const) | 2 s |

**Rules (STATED, dev post on official Discord via Steam forums + wiki — consistent with the OBSERVED fields):**
1. KO triggers two ways: HP reaches 0, **or** a single frame deals more than 40 damage (instant KO regardless of current HP).
2. On entering unconscious: `maxUnconsciousTime` += 1 s (cap 6 s); `unconsciousTime` = `maxUnconsciousTime`. Stronger finishing hits also lengthen the KO.
3. `unconsciousTime` ticks down 1/s. `maxUnconsciousTime` decays 0.1/s while awake (60 s to fully reset). So repeat KOs keep you down longer, and staying alive slowly restores your resilience.
4. Revive when `unconsciousTime` hits 0 **or** health reaches 100% — always on full HP.
5. No damage can be taken while unconscious. Button-mashing (attack/jump) wakes you slightly faster (`InputSpamCheck`, `inputSpamForceModifier`).
6. Post-wake damage reduction fading over ~4 s (STATED, wiki); `kInvincibleTime = 2 s` (OBSERVED const — plausibly the same window's implementation).
7. KO drops all grabs (OBSERVED calls in `UpdateHealth`).
8. KO is signified by a sound + eyes closing (STATED); `Unconscious()` applies **zero forces** — the body is a pure ragdoll (OBSERVED disassembly: 230 instructions, only call is a null-check helper).

**Practical KO windows (STATED):** roughly 3–6 s; the community "2-second rule" says only attempt a throw after the victim has been out for 2 s, or they may wake mid-air and grab you.

### What Bannon needs (KO → down/stun states)
- Two-trigger down system (accumulated damage OR one huge hit), escalating down-time with repeat downs, decay while active, mash-to-recover, invulnerability while down, full restore on wake. This maps directly onto Bannon's down/stun/pin states — the numbers (100 HP, 40 spike threshold, +1 s/KO, 6 s cap, 60 s decay) are a tested starting tune.

---

## 11. Climbing (OBSERVED structure + STATED controls)

- **Input (STATED):** hold both grabs on a surface + hold jump (PS: L1+R1 + X; Xbox: LB+RB + A; PC: both mouse + Space). Leap-up climb: double-tap jump while holding both grabs. Swing-up: hold kick + headbutt + direction.
- **`ClimbCheck`** (RVA 0x45CE90): gates the Climb state on `leftCanClimb`/`rightCanClimb` + grab state; releasing grabs exits (calls `ResetLeftGrab`/`ResetRightGrab`).
- **`Climb()`** (RVA 0x4401A0, 1,608 instructions): pull-up forces + `AlignToVector` body alignment + analog input steering. Constants: 0.1, 0.5, 0.6, 0.7, 1.5 (×1.5), 3, 4, 5, 6, 10, ×−24, ×−32 (INFERRED: the −24/−32 multiplies are climb pull forces; the fractions are alignment/timing).
- **1.13 improvements (STATED):** "Added a slight alignment force to the body when climbing, the character should be more likely to face input direction while climbing now" + "Slightly increased self lift strength on characters when climbing."
- **Ledges are grab targets:** `LedgeHelper` spawns grab-target objects along ledge start/end points (OBSERVED) — climbing works because ledges are *grabbable*, not because of special climb geometry. `liftSelf` flag in `ControlHandeler` covers pulling yourself up onto a ledge.
- **Climbing costs stamina** (grab drain applies — §6.2/§8), which caps hang time and prevents infinite ledge stalls.
- **Climb + grab interplay:** climbing with a grabbed opponent is possible but the combined weight + stamina cost usually ends it (emergent).

### What Bannon needs (climbing → ropes/apron/turnbuckle)
- Ropes, apron, turnbuckles, and cage walls as *grabbable surfaces* (Perminant grab type, no stamina drain — or slow drain) with pull-up forces and body alignment to input. The LedgeHelper pattern (spawn grab targets along an edge) maps directly to ring ropes and the apron edge. Climbing out of the ring / to the top rope is the same system as climbing a wall.

---

## 12. Balance recovery — how a knocked-down body gets up (OBSERVED + INFERRED)

There is **no get-up animation and no get-up code path**. Recovery is the ordinary `Stand()` state re-asserting itself:
1. `CheckConscious` / `ReviveCheck` flip the state from Unconscious back to Stand once the KO timer expires or health refills (mash input shortens it).
2. `Stand()` applies `AlignToVector` torques to the torso/head/limbs to re-erect the body. Torque authority is weak (slerp maxForce 4), so the body wobbles up instead of snapping up — the struggle *is* the recovery.
3. The spring-ball re-centers under the hips (heavy ball on a free joint seeks straight down), giving the body a rolling base to stand on.
4. `RunCyclePoseBody` resumes the idle/stand posing once upright.

**Design lesson for Bannon:** don't build a get-up animation. Build a *recovery state* that re-applies pose torques with ramping authority (weak at first, stronger as the wrestler "finds their feet"), driven by stamina/health. The wobble is the feature — it reads as selling the damage. The same mechanism covers: knocked down → getting up, staggered → re-balancing, thrown → landing and recovering.

---

## 13. Arena interaction — hazards, ring-outs, escalation (OBSERVED + STATED)

- **Win condition (STATED):** be the last beast standing — elimination by throwing/pushing/knocking opponents out of the arena or into hazards. There is no pinfall; the environment is the finisher.
- **Kill volumes:** `CollisionHandeler.KillVolumeCheck` (killVolumeLayer) — falling out of the arena kills. `DespawnTimer` (delay) + `TrainDespawnZone` clean up.
- **Hazard damage types** (OBSERVED enum): `Special_Road` (traffic), `Special_Train` (trains), `DamageVolume` (fire, fans, machinery, water), plus critters (`Critter`, `CritterAttack` — birds, rats, sharks, fish as stage actors).
- **Escalation** (`EscalationSystem`, OBSERVED): arenas escalate over time — `min/maxMinorTriggerTime`, `min/maxMajorTriggerTime`, `min/maxFinalTriggerTime` (minor → major → final events). The devs described "escalation" as a deliberate design pillar (STATED, EGX 2015 interview). Stalemates get broken by the arena itself.
- **Breakable environment:** `BendableBreakJoint`, `VariableBreakJoint`, `JointBreak`, `BreakSettings`, `Fracture`/`FractureShard` (SuperGenius fracture system), `BulbBreaker`, `BurgerBreak`, `ElevatorBreak` — joints with break forces; things snap under load. `PlaySoundOnJointBreak`, `EnableOnBreak`.
- **Moving platforms:** `movingPlatform` flag on interactables; `onMovingPlatform` + `currentMovingPlatform` in `ControlHandeler`; `ConvayorBelt`, `MovePlatform`, `Crane`, `Elevators_*`, `Gondola_*`, `Train`, `Truck` — the arena is itself a physics actor.
- **Buoyancy:** `SimpleBuoyancy` on every body part + `BuoyancyManager` — water stages (aquarium, trawler) float bodies; `Swim` state takes over.
- **Throws out of the ring** work because: lift (1–2 s) + carry (balance tax) + release-with-momentum + no air recovery except grabbing a ledge on the way down (climb system). The whole game is a ring-out engine.

### What Bannon needs (arena)
- The ring as a physics actor: ropes that give (breakable/flexible joints), apron/turnbuckle grab targets, outside-the-ring as a fall zone with its own hazards (tables, steps, barricade). Escalation maps to match pacing (e.g. the match "heats up" — crowd, interference, weapons appearing). The key lesson: **the environment should be able to finish a match**, not just decorate it.

---

## 14. Data quirks found (OBSERVED — worth knowing, not worth copying)

1. **Right thigh takes 1/3 the damage of the left thigh** (`damageModifier` 1.0 vs 3.0, all 3 prefabs). Almost certainly a data-entry slip that shipped. Don't copy it; do note that a 3× asymmetry shipped unnoticed in a game this physical — per-part tuning is hard to notice in play.
2. **Left arm is not flagged `partOfRagdoll`** (0 vs 1 everywhere else, all 3 prefabs). Effect unknown — possibly affects damage routing or the "part of ragdoll" checks. Flag, don't copy.
3. **Right hand joint limits read 0** while left hand reads ±5°/10°. May be a real asymmetry or a first-instance read artifact across the 3 prefabs (the dumps dedupe by name, first instance wins). Treat as uncertain.
4. **Hand/arm masses vary 5↔10 kg across prefab instances** (normal/Big/Tiny don't share identical masses). The mass table in §4.1 is the union; a wire-up lane building one beast should pick one consistent set.
5. **Tiny prefab has root scale 1.0** in the bundle (same as normal); Big is 1.2. Tiny's size must come from runtime scaling (`GameplayModifiers.bodyScaleMul` is the likely path — `BodyHandeler.ApplyGameplayModifiers` exists).
6. **Waist `groundCheck` is 1 in only one prefab instance.** Variant noise.
7. **Spelling:** `Handeler` (not Handler), `Perminant` (not Permanent), `applyedForce`, `_punchDamageModifer`. Boneloaf's codebase has its own dialect; the wire-up spec below uses correct spelling.

---

## 15. What translates directly to wrestling moves

| Gang Beasts mechanic | Wrestling translation | Bannon system |
|---|---|---|
| Grab = runtime joint at contact point | Grapple attach (collar-and-elbow, headlock, wristlock) — attach point = the hold | Resolver (grapple states) |
| Hold drains stamina; zero = release | Hold/exertion economy — a hold you can't maintain breaks | Stamina / exertion |
| Lift vs weight over 1–2 s, victim wiggle resists | **BANNON_LIFTPHYS, directly**: suplex/powerbomb/piledriver lifts are lift-strength vs body-weight + struggle, over time | Lift/struggle/exertion (applies to EVERY move per Mars 2026-11-19) |
| Throw = release + momentum | Irish whip, toss, throw-out-of-ring | Resolver + physics laws |
| Velocity damage × part multipliers | Strike damage; weak points (head 5×) = selling | Resolver (damage) |
| KO: spike threshold 40 + escalating down-time | Down/stun/pin-precursor states; finishers as spike damage | Status / down states |
| Unconscious = zero forces, pure ragdoll | Selling: the receiver goes limp for the move's duration, then recovers | Ragdoll blend |
| Pose-target torque (AlignToVector) | Move animation as pose sequences on the ragdoll — **layered under/over Bannon's real game-data animations**, not replacing them | Move animation / IK |
| Auto-aim targeting (upper/lower, priority) | Move targeting: the deliverer's hands find the receiver's head/torso; the receiver's body is steered into position | Resolver (positioning) |
| Climb = grab targets on edges + pull force | Ropes/apron/turnbuckle/cage climbing; top-rope moves | Arena / ropes |
| Ball + spring locomotion | Wrestler locomotion base (a rolling, self-righting root beats a capsule for physicality) — adapt, don't copy literally: Bannon's wrestlers need real legs/feet for the mocap layer | Physics laws / locomotion |
| No joint motors; torque authority is the stiffness dial | Ragdoll blend dial: full authority during posed move phases, near-zero during sells/reactions | Ragdoll blend |
| Escalation (arena gets dangerous) | Match pacing/heat; weapons/hazards appearing late | Match flow |
| Emergent combos (super punch, suplex, dropkick) | Move discovery: primitives compose — don't hand-code every variant; let lift + jump + position produce suplexes, and save discovered ones as named moves (Mars's variant rule: every new animation/tweak = a NEW MOVE with a NEW NAME) | Move library |

---

## 16. Wire-up spec (for the wire-up lane — build from this)

Each spec item: what to build, starting parameters (from the teardown), and what it connects to. Parameters marked [GB] are observed Gang Beasts values to start from; tune for wrestling feel.

### W1 — Global physics baseline [GB]
- Gravity scale 2× Earth (≈ −20 m/s² equivalent); fixed timestep 0.02 s (50 Hz); solver iterations ≥ 8 / velocity ≥ 5 (or Chaos equivalent: substeps + high solver quality); angular velocity cap ≈ 7 rad/s; sleep threshold low (0.01) so still bodies sleep.
- Connects to: physics laws.

### W2 — Wrestler ragdoll (21 bodies) [GB]
- Bodies: hips (root), waist, stomach, chest, head, crotch, 2× (arm, forearm, hand, thigh, leg, foot), plus a locomotion root (see W3).
- Masses [GB]: torso pieces 10/10/5/10/5 (hips/waist/stomach/chest/head), crotch 5, limbs 5, hands 5. Total ≈ 130 kg. (Bannon may scale per wrestler size/weight class — keep the *ratios*.)
- Colliders [GB]: capsules for torso (horizontal) and limbs (vertical), spheres for head (r≈0.21) and hands (r≈0.04). Hands are small grab spheres — the grab point, not the fist.
- Drag 1.6, angular drag 0.5, interpolate on. No joint break (∞) for body joints.
- Connects to: physics laws, ragdoll blend.

### W3 — Locomotion root (adapted ball-and-spring) [GB, adapted]
- A heavy, low-friction rolling root under the hips (GB: 10 kg sphere r0.20, zero friction, on a Y-free joint with 0.1 m travel) that the run cycle rotates; legs pose around it.
- **Adaptation for Bannon:** wrestlers need visible feet/legs for the mocap layer, so keep real leg bodies with ground contact AND a low-friction root ball as the drive/contact stabilizer (the ball can be smaller/lighter than GB's). Run = roll the root + cycle leg poses; stand = align torques.
- Connects to: physics laws, locomotion, move animation (run cycles).

### W4 — The floppy dial: zero joint motors + torque authority [GB]
- Body joints: no springs/dampers (0/0); slerp damper 1000, maxForce 4 as the only joint damping.
- All posture from a torque-align primitive: `AlignToVector(part, axis, target, stability, speed)` — torque the part's axis toward the target vector, clamped (GB clamps ≈ 0.2 / 10; rad→deg 57.2958 in the loop).
- Joint limits [GB]: shoulders X −64..90, Y 20, Z 80–120; elbows X 0..120 (one-way); knees X −90..0 (one-way); hips X ±80, Y/Z 20; spine X ±40, Y/Z 20; neck X ±40, Y/Z 40; wrists free (±5–10).
- **Ragdoll blend = torque authority per state:** full authority during posed move phases; near-zero during sells, downs, and KO (pure ragdoll).
- Connects to: ragdoll blend, physics laws, move animation.

### W5 — Grab joints [GB]
- Per-hand runtime constraint (Chaos `PhysicsConstraint`) created at the hand's contact point when grab input is held; break force starting value ≈ 15,000 [GB, INFERRED — tune live].
- Grab types per target: Ignore / Break / DrainSlow / DrainMedium / DrainFast / Permanent.
- Aim assist: sphere query around upper/lower targeters (reach 4 m forward-upper, 2 m elsewhere), ranked by target priority (head/stomach/crotch highest). Steer the grabbing limb toward the best target pre-contact (reach magnetism).
- Tap = strike, hold = grab on the same input; discrimination windows ≈ 0.1–0.3 s (GB constants 0.1/0.2/0.3).
- Connects to: resolver (grapple), stamina.

### W6 — Stamina / exertion [GB]
- Pool 100; regen 2/s; drain while holding: Slow 5/s, Medium 20/s, Fast 50/s [GB, INFERRED rates]; auto-release at zero; zero stamina also cuts lift force (not just grip).
- Controller/visual feedback as stamina runs low.
- Connects to: stamina, exertion, BANNON_LIFTPHYS.

### W7 — Lift / struggle / throw [GB → BANNON_LIFTPHYS]
- Lift: hold-to-raise over ~1–2 s; effective lift = `liftStrength` vs victim mass; victim struggle input applies counter-force and slows the lift; costs stamina/exertion continuously.
- Carry: victim hangs from the grab joints; carrier balance shifts physically (mass above the hips) — no scripted wobble.
- Throw: release inherits carrier + limb velocity, plus an impulse along input direction (scaled by a throw-strength multiplier); spinning adds rotational velocity.
- **Per Mars 2026-11-19, this lift/struggle/exertion model applies to EVERY move, not just lifts/suplexes** — every move has a strength-vs-weight-vs-struggle phase.
- Connects to: BANNON_LIFTPHYS, resolver, stamina.

### W8 — Strikes: velocity damage + weak points [GB]
- Strike = limb rigidbody driven at a target (Readying → Strike → Resetting phases); damage from impact velocity (min 1.0 m/s) × striker multiplier × victim part multiplier × move-type multiplier.
- Victim part multipliers [GB]: head/stomach/crotch 5, chest/hips/waist 4, limbs 3, hands 2.
- Damage types: Punch, Kick, DivingKick, Headbutt, DivingHeadbutt, Object, Default (+ arena specials). Diving variants deal more and *take* more (diving = major received-damage increase).
- Self-damage on headbutts/dives (same velocity rule on your own head).
- Strike forces [GB, INFERRED starting values]: punch 20–50, headbutt 10–30, kick 10–100 (by phase), dive ×40/×90.
- Connects to: resolver (damage), stamina (strike cost — GB doesn't charge stamina per strike; Bannon may).

### W9 — Down / KO states [GB]
- HP 100, regen 5/s. Down triggers: HP ≤ 0 **or** single-frame damage > 40 (spike threshold).
- Down time: +1 s per recent down (cap 6 s), decays 0.1/s while active (60 s to reset); revive at timer end or full HP; wake on full HP; invulnerable while down; mash input to wake faster; brief post-wake damage reduction (~2–4 s).
- Down = zero control forces (pure ragdoll); down drops all grabs.
- Connects to: status/down states, pins (a downed wrestler is pinnable — GB has no pins; Bannon adds them).

### W10 — Recovery (getting up) [GB]
- No get-up animation. Recovery state re-applies pose torques with ramping authority (weak → strong over ~1–2 s, scaled by stamina/health); the root ball re-centers under the hips.
- Connects to: ragdoll blend, stamina.

### W11 — Climbing: ropes / apron / turnbuckle / cage [GB]
- Edges carry grab targets (spawn along the edge, LedgeHelper pattern); grab type Permanent (or slow drain); both-hands + jump to climb; pull-up forces (≈ −24/−32 scale in GB units, INFERRED) + body alignment toward input; double-tap jump for a leap-up.
- Connects to: arena, ropes, resolver (top-rope moves).

### W12 — Arena as a finisher [GB]
- Kill/fall zones outside the ring; hazard damage types (road/train/volume analogues: tables, steps, barricade, crowd barrier); breakable joints on props (tables, ladders); escalation timer (minor → major → final) for match pacing.
- Connects to: arena, match flow.

### W13 — Global tuning multipliers [GB]
- Ship a `GameplayModifiers`-style static tuning table: punchStrengthMul, punchForceMul, grabStrengthMul, headScaleMul, bodyScaleMul, jumpForceMul, moveSpeedMul, damageTakenMul, throwStrengthMul, isSticky, gravity override. Custom matches / difficulty / weight classes all hang off this one table.
- AI difficulty curves (GB `AIProfile`): punch delay, lift timer, reach distance, punch follow time, move speed, punch force/damage, windup, revival start time, received damage — all as curves over match progress. Bannon's AI can reuse the shape.

---

## 17. Gaps — what I could NOT recover (honest list)

1. **Exact damage formula.** `DamageCheck`'s constants are observed (0.2–0.85 fractions; 4–200 integers; ÷1100), but which constant multiplies what (velocity bands? per-type table?) needs a deeper RE pass (full annotated disassembly or live memory inspection). The wire-up lane should treat §9.2's formula as a shape with starting values, then tune live.
2. **Runtime-assigned force values:** `liftStrength`, `groundSpeed`, `runForce`, punch force scalars, grab break force (15,000 is INFERRED from one `mulss`), climb forces (−24/−32 INFERRED), stamina drain rates (5/20/50 INFERRED from enum + constants). All are set in code whose bodies are stubs in the Cpp2IL output; the float scans give candidates, not assignments. A Cpp2IL *analysis* run (pseudocode) on the ~10 setter methods would pin these down — flagged for a follow-up, not blocking: the spec's starting values are good enough to build against and tune.
3. **Tiny prefab scaling mechanism** (root scale reads 1.0; size must be runtime).
4. **Right-hand joint limits reading 0** — uncertain whether real or a read artifact.
5. **Netcode specifics** (CoreNet sync, `RigidbodySyncRouter` per part, `LazySyncModel`) — out of scope for the physics teardown; Bannon's networking is a separate problem.
6. **Arena-by-arena hazard tuning** (per-stage trigger times, hazard damage) — the systems are mapped (§13) but individual stage values weren't dumped. The stage bundles are in the same `aa/` folder if a later lane wants them.

---

## 18. Sources

**From the game files (primary):**
- `GameAssembly.dll` (56 MB) + `global-metadata.dat` (12.8 MB) → Cpp2IL 2022.0.7 → 106 assemblies → ILSpy 8.2 decompile of Assembly-CSharp.dll
- `Gang Beasts_Data/StreamingAssets/aa/StandaloneWindows64-LocalBundles/core-beasts_assets_all_57dd2a42f2fd5ac221cf3d9512103099.bundle` + scripts bundle `5bc3b817c341dd2d856f685e7d48240d.bundle` → UnityPy 1.25.4 dumps (typetrees intact)
- `Gang Beasts_Data/globalgamemanagers` → PhysicsManager + TimeManager typetrees
- Capstone disassembly of 30 methods (calls + float constants)

**Public sources (secondary, used for what the files don't show):**
- MCV/DEVELOP interview with Michael Brown (Boneloaf) — physics-first design, invisible ball, no feet, three rebuilds: https://mcvuk.com/business-news/when-we-first-started-we-didnt-really-know-what-we-were-doing-how-gang-beasts-became-an-international-success/
- bit-tech interview (2014, Rezzed) — Unity + PhysX, climbing changes everything: https://bit-tech.net/reviews/gaming/pc/interview-gang-beasts/1/
- Gang Beasts Wiki (Fandom), "K.O. mechanic" — HP/KO rules, weak points, damage modifiers: https://gangbeasts.fandom.com/wiki/K.O._mechanic
- Steam forums — dev's KO rules quoted from official Discord (40-damage threshold, +1 s/KO, 6 s cap, 0.1/s decay, mash-to-wake): https://steamcommunity.com/app/285900/discussions/0/1730963192547138040/
- Gang Beasts 1.13 (Aquarium) patch notes — drag 1.6, stamina-always-drains, grip break threshold, climb lift strength, punch/grab targeting: https://games-manuals.com/updates-patchnotes/gang-beasts-285900/gang-beasts-aquarium-update-build-113-3879252510628415885
- OutsiderGaming controls guide (all platforms, incl. super punch / KO headbutt / climbs): https://outsidergaming.com/gang-beasts-complete-controls-guide-for-xbox-one-ps4-and-pc/
- TheGamer, "Every Combo Attack Move In Gang Beasts" (emergent combos): https://www.thegamer.com/gang-beasts-all-best-combo-attacks-ranked/
- Steam Community Guide, "A Tomato's Guide to Gang Beasts" (grab punching, back-grab meta, throw tips): https://steamcommunity.com/sharedfiles/filedetails/?id=2974207949
- Thunderstore Gang Beasts mods (PowerLift — configurable lift strength; OnePunchGB; WeakerNpcGB — confirms the tunable values modders target): https://thunderstore.io/c/gang-beasts/

**Deliberately not copied:** no game binaries, ROMs, or whole-file assets are committed anywhere — only extracted data (numbers, names, structures) and my own analysis, per the lane guardrails. No copyrighted text was reproduced verbatim; public-source claims are paraphrased with links.
