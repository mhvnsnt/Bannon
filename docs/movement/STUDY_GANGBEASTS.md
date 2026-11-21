# Gang Beasts — Movement Study for the Bannon Movement Fix

**Lane:** Gang Beasts sourcing + study · **Date:** 2026-11-20 · **Workdir:** `~/workspace/bannon-movement/study-gangbeasts/`
**Verdict up front:** No game download was needed. We have **the actual Gang Beasts code from two eras**: a byte-exact reconstruction of the original 0.0.3 pre-alpha (Boneloaf's own C#/UnityScript, verified IL-identical to the shipped game), and a Rust port of the **current** game's logic reverse-engineered from its shipping binary (`GameAssembly.dll`, with RVAs). Between them they answer every study question from real code, with exact constants. This document is written from that code, not from guesswork or gameplay impressions.

**The one-sentence answer:** a Gang Beast is a ragdoll draped over a hidden drive-ball, held upright by *virtual forces* — opposing force pairs and alignment torques applied every physics step, all scaled by a single master gain (`applyedForce`) that fades when the beast is hurt or airborne and rebuilds when it's grounded and healthy. There are **no joint motors at all** in the 0.0.3 rig (every joint drive is zero); the modern game still does all of its control with forces and torques. The flop is intentional because the control layer never stops running — it just gets weaker, never absent — and every action is a timed phase with built-in action–reaction.

---

## 1. What was sourced

| # | Item | Source | Local path / hash |
|---|------|--------|-------------------|
| 1 | **Gang Beasts 0.0.3 decompiled — byte-exact reconstruction.** All four script assemblies rebuilt by hand until compiling with Unity 4.3.2 reproduces the shipped DLLs byte-for-byte (repo's `ildiff dist` reports distance 0 for every method). Includes the full Unity project: code + scenes with the player rig (joint limits, masses, scene-tuned constants). | GitHub `mada-02/Gang-Beasts` — https://github.com/mada-02/Gang-Beasts (tarball via codeload, no git used) | `sources/gb-decompiled-003/` (tarball was 66,179,260 bytes, SHA256 `ae55bf41…f2467ff`; deleted after extraction, hash recorded here). Extracted 146 MB, trimmed to 102 MB by deleting audio clips (not needed for a movement study). |
| 2 | **Modern game logic ported from the shipping binary.** Rust/Bevy/PhysX reimplementation (`gb-rust`); `gb_logic` ports `Femur.Actor`, `MovementHandeler_HumanoidMediumEctomorph`, `ControlHandeler_Human`, `BodyHandeler` from `GameAssembly.dll` with RVAs next to each function. Contains no game assets — original code only. | GitHub `muffinmxn/gang-beasts-rust` — https://github.com/muffinmxn/gang-beasts-rust (tarball via codeload) | `sources/gang-beasts-rust/` (tarball 350,067 bytes, SHA256 `b5b25094…afeb`) |
| 3 | **Active-Ragdoll** — multiplayer Unity project implementing Gang Beasts mechanics (Photon). Ragdoll controller + hand grab/climb. Student-grade; useful as a contrast, not as ground truth. | GitHub `utochka228/Active-Ragdoll` — https://github.com/utochka228/Active-Ragdoll (tarball via codeload) | `sources/active-ragdoll/` (tarball 31,966 bytes, SHA256 `0a1d1834…8b36`) |
| 4 | **GangBeasts-PunchMod** — MelonLoader mod with a write-up of the modern game's class layout (`Femur.Actor`, `Femur.MovementHandeler`, `Femur.ControlHandeler`, `_punchForceModifer`, `_punchDamageModifer`, `groundSpeed`, `liftStrength`). Confirms IL2CPP runtime + MelonLoader (not BepInEx) as the modern modding route. | GitHub `0xpel/GangBeasts-PunchMod` — https://github.com/0xpel/GangBeasts-PunchMod (tarball via codeload) | `sources/punch-mod/` (tarball 4,276 bytes, SHA256 `a7de02a1…b4bc`) |
| 5 | **Gang-Beasts-Clone** (simonisfiction) — beginner Unity learning project. Skimmed: direct velocity setting, no ragdoll, no GB-specific physics. Low value; kept for completeness. | GitHub `simonisfiction/Gang-Beasts-Clone` — https://github.com/simonisfiction/Gang-Beasts-Clone (tarball via codeload) | `sources/gb-clone-simonisfiction/` (tarball 8,709,486 bytes, SHA256 `5bf569bf…9b6`) |
| 6 | **GangBeasts.GameLibs** (CementGB) — IL2CPP proxy-assembly packaging repo. Contains only packaging files (no class data in the repo itself); the class names it would expose are already covered by item 4 and the gb-rust port. | GitHub `CementGB-4-0/GangBeasts.GameLibs` — https://github.com/CementGB-4-0/GangBeasts.GameLibs (tarball via codeload) | `sources/gb-gamelibs/` (tarball 3,803 bytes, SHA256 `85230c3e…f`) |
| 7 | Per-file SHA256 of the 20 movement-critical files | computed locally | `KEY_FILES.sha256` |
| 8 | Boneloaf dev blog (gangbeasts.game/posts) — Unity 5 port notes: break-force values "important for grabbing, lifting, pulling, and climbing"; joint-instability fixes in 0.2.4 | https://gangbeasts.game/posts | web only (corroboration) |
| 9 | Unreal Engine forum — "Gang Beasts uses 'virtual forces', i.e. forces that are not related to how the character is in contact with the ground, but applied so that when not disturbed they will allow a character to stand up and stay balanced" + pointer to the Boneloaf Unity 5 2015 talk | https://forums.unrealengine.com/t/character-animation-with-physics/70080 | web only (corroboration; the talk itself was not transcribed — the code supersedes it) |
| 10 | MCV/Develop Boneloaf interview — "we don't have an animator, we can't make smooth animations — so let's try it with physics"; rebuilt three times (JS → C# → Unity 5/PhysX 3.3) | https://mcvuk.com/business-news/when-we-first-started-we-didnt-really-know-what-we-were-doing-how-gang-beasts-became-an-international-success/ | web only (corroboration) |
| 11 | Steam forum — grab mechanic explained: "creating a joint at the exact spot you touched the enemy/object" | https://steamcommunity.com/app/285900/discussions/0/483368526577841388/ | web only (corroboration) |

**Not sourced, deliberately:** the game itself (~2–4 GB). The two code sources above answer every study question, so no download was justified. Steam routes were never attempted (known-broken on this VM). Nothing was downloaded to the Oracle VM. **No git command was run anywhere in this lane** (tarballs via `codeload.github.com` only).

**Not sourced, considered and rejected:** `hck509/GangBiscuit` (656 MB repo — mostly built assets, not worth the quota); the Boneloaf 2015 Unity talk video (no transcript found; the code is a better source than the talk); the CementGB modding API source (mod-loading boilerplate, not movement).

**Key files (all under `sources/`):**

| File | Lines | What it is |
|------|-------|------------|
| `gb-decompiled-003/reconstruction/src/Assembly-CSharp/Scripts/28 Gang Beasts/Player/Movement.cs` | 243 | **0.0.3 movement core.** `Straighten`, `AlignToVector`, 6-phase gait, ball drive, turn torque |
| `gb-decompiled-003/reconstruction/src/Assembly-CSharp/Scripts/28 Gang Beasts/Player/PunchAndGrab.cs` | 209 | 0.0.3 punch phases, grab reach, lift, taunt |
| `gb-decompiled-003/reconstruction/src/Assembly-CSharp/Scripts/28 Gang Beasts/Player/Player.cs` | 506 | 0.0.3 state machine, `force`/`applyedForce`, input (tap=punch / hold=grab), ground detection |
| `gb-decompiled-003/reconstruction/src/Assembly-CSharp/Scripts/28 Gang Beasts/Player/Jump.cs` | 151 | 0.0.3 jump charge, air control, in-air posture |
| `gb-decompiled-003/reconstruction/src/Assembly-CSharp/Scripts/28 Gang Beasts/Player/Targeting.cs` | 95 | 0.0.3 target selection (FOV 120°, priority offsets) |
| `gb-decompiled-003/reconstruction/src/Assembly-CSharp/Scripts/28 Gang Beasts/Player/CollisionEvent.cs` | 228 | 0.0.3 grab-joint creation (HingeJoint, break 150), damage, ground check |
| `gb-decompiled-003/reconstruction/src/Assembly-CSharp/Scripts/28 Gang Beasts/Player/HealthAndStamina.cs` | 227 | 0.0.3 health/stamina/stun |
| `gb-decompiled-003/reconstruction/src/Assembly-UnityScript/Scripts JS/02 Player/Actor.js` | 255 | **Earliest prototype.** The minimal original: ball + 2 body parts + health-scaled speed |
| `gb-decompiled-003/reconstruction/src/Assembly-UnityScript/Scripts JS/02 Player/Grab.js` | 90 | Earliest grab: HingeJoint on collision |
| `gb-decompiled-003/reconstruction/GangBeasts/Assets/Scenes/Ring.unity` | — | **0.0.3 player rig as shipped:** joint types/limits, masses, drags, scene-tuned constants (parsed, §3) |
| `gang-beasts-rust/crates/gb_logic/src/actor.rs` | ~2,800 | **Modern game, ported from the binary.** Stand/run/jump/fall/climb/swim/idle, punch/kick/headbutt, grab/lift/throw, damage/KO, targeting |
| `gang-beasts-rust/crates/gb_logic/src/movement.rs` | 30 | Modern `AlignToVector` — torque controller with angular-velocity prediction |
| `gang-beasts-rust/crates/gb_logic/src/beast.rs` | ~150 | Modern body: 21 parts, rigidbody setup (drag 1.6, inertia ×10), joint projection |
| `gang-beasts-rust/crates/gb_phys/src/world.rs` | — | Force-mode semantics (0 Force / 1 Impulse / 2 VelocityChange / 5 Acceleration) — needed to read the numbers correctly |

---

## 2. The big picture: what Gang Beasts actually is

**A Beast is a ball with a ragdoll draped over it.** That is the whole secret, and the code proves it in both eras:

- **0.0.3 (2014):** 16 rigidbodies — head, chest, hips, stomach, groin, 2× (arm, forearm, hand, thigh, leg), plus a hidden sphere, `ball`, under the feet, connected to the hips through a `ball spring` body. Every part is mass 10 (ball spring 5), drag 0.5, angular drag 0.05. All joints are ConfigurableJoints with **all drives set to zero** — there is no joint motor anywhere in the rig. All control is external forces.
- **Modern (current shipping build):** 21 parts — adds waist, crotch, feet, and a ball proxy. Same ball + spring architecture. Rigidbody setup is now explicit in code: drag 1.6, angular drag 1.6, max angular velocity 20, solver iterations 8 position / 10 velocity, **inertia ×10**, and every joint gets projection mode PositionAndRotation (distance 0.1, angle 180°).

**Locomotion is rolling the ball, not moving the root.** The character walks by torquing the ball under itself (`RunCycleRotateBall` / `Movement.Running`). The legs are decoration driven by a phase machine — they do not propel the character. The ball is frozen (`freezeRotation` / angular velocity zeroed) whenever the beast stands still or is airborne.

**Balance is virtual forces, not joints.** Two primitives do all the work, in both eras:
1. **Straighten** — an opposing force pair (one part pulled up, another pushed down) that tensions the spine into a vertical line.
2. **AlignToVector** — a torque that rotates one body axis toward a target direction.

**Everything is gated by one scalar, `applyedForce`.** (Yes, Boneloaf's spelling, in both eras.) It is the master gain on every control force. Healthy and grounded = full strength; knocked out = near zero (limp); airborne = half. It fades fast when hurt and rebuilds slowly — that fade/rebuild curve *is* the difference between "floppy but intentional" and "limp puppet."

**The HFF cross-check:** the sibling study lane found Human: Fall Flat uses the *same* architecture (hidden drive-ball on a spring tether, force-pair balance, fully locked grab joints). Two independent games converging on the same design is a strong signal for the fix lane.

---

## 3. Joint motors + balance

### 3.1 The headline: there are no joint motors

In the 0.0.3 rig (parsed from `Ring.unity`, player root `New`), **every ConfigurableJoint drive is zero** — X/Y/Z drives and Slerp/Angular drives all have `positionSpring: 0, positionDamper: 0`. The joints are purely passive: free or limited rotation inside hard limits (limit springs/dampers also 0), break force/torque Infinity. The modern port's control code likewise applies **only forces and torques** — no joint-drive manipulation anywhere in `actor.rs` / `movement.rs`. (Whether the modern *prefab* carries small drives is not established from available sources — the prefab data comes from the user's own game copy via the gb-rust extractor, which we did not run. The ported logic needs no drives to work.)

What the joints *do* provide is the flop envelope — wide, loose limits that let limbs swing, with hard stops at anatomical extremes:

### 3.2 The 0.0.3 joint map (from `Ring.unity`)

Motion enum: 0 = Locked, 1 = Limited, 2 = Free. Linear motion is Locked on every joint except the ball spring.

| Joint | Angular (X / Y / Z) | Limits | Role |
|-------|---------------------|--------|------|
| ball → ball spring | Free / Free / Free | — | The drive wheel spins freely |
| ball spring → hips | Locked | Y linear Limited ±0.2 m | **Suspension:** the body bounces on a 0.2 m vertical strut |
| chest → hips | Limited / Limited / Limited | X −90°..0°, Y ±40°, Z ±20° | Spine bends forward only, twists ±40° |
| head → chest | Locked / Limited / Locked | Y ±45° | Head yaws only |
| arm → chest | Locked / Limited / Limited | Y ±120°, Z ±90° | **Very loose shoulders** — the floppy arms |
| forearm → arm | Limited / Locked / Locked | X 0°..90° | Elbow, one-way hinge |
| hand → forearm | Free / Free / Free | — | Floppy wrist |
| thigh → hips | Limited / Locked / Limited | X −50°..+120°, Z ±20° | Hip swings far forward, little sideways |
| leg → thigh | Limited / Locked / Locked | X −90°..0° | Knee, one-way hinge |
| groin → hips, stomach → hips | Locked | — | Rigid torso filler |

Other rig facts (0.0.3): all parts reparented flat to the root at runtime (`Player.Awake`) and set non-kinematic (they are kinematic in the scene); self-collision ignored between chest ↔ stomach/hips/groin/thighs/arms; the ball gets `useConeFriction = true` and `maxAngularVelocity = movementSpeed` at runtime; every part mass 10 (uniform — no heavy/light limbs, so every part responds equally to the virtual forces).

### 3.3 The modern rigidbody setup (from the binary port)

`BodyHandeler.SetupRigidbodys`, applied to every part except the ball proxy (`beast.rs`):
- drag **1.6**, angular drag **1.6** (vs 0.5/0.05 in 0.0.3 — the modern game is far more damped)
- max angular velocity **20**
- solver iterations **8**, velocity iterations **10**
- **inertia ×10** — limbs resist spinning; this is the single biggest anti-jitter, pro-weight knob
- joint projection **PositionAndRotation** on every joint (distance 0.1, angle 180°) — set at runtime by `ServerEnableProjectionMode`; keeps joints from stretching or separating under the big virtual forces

### 3.4 AlignToVector — the balance torque (both eras)

**0.0.3 (`Movement.cs`):** a force couple. Two unit forces applied at points ±`applyedForce` metres from the origin along the target direction — a lever arm of ~80 m, so the resulting torque is ∝ sin(angle between the part's axis and the target). Crude, but it is exactly a cross-product alignment torque. Used to aim head/chest/hips (chest and hips at ×10 force).

**Modern (`movement.rs`, ported from `MovementHandeler.AlignToVector`, RVA 0x46A2C0):** a proper torque with **angular-velocity prediction**:
```
predictAngle = |ω| × 57.29578 × stability / speed        (radians; stability = 0.1)
predictedAlignment = rotate(alignment, predictAngle around ω axis)
torque = (predictedAlignment × target × 10) × speed²
```
The prediction rotates the alignment vector ahead by where the spin is taking it, so the torque brakes the spin instead of chasing it — this is what stops the perpetual wobble. Torque scales with **speed²**, so the `speed` parameter is a strong dial: head 2.5, chest/waist 4–8, hips 3–8 (× `applyedForce`).

### 3.5 Straighten — the spine tension pair

**0.0.3:** `partA.AddForce(direction × applyedForce)`, `partB.AddForce(−direction × applyedForce)` — equal and opposite impulses. Standing: chest↑ / ball↓ at full force; thigh/leg pairs at ¼ force. **Modern:** the same idea as VelocityChange pairs — Stand applies chest +(0,8,0) and each foot −(0,8,0); Run applies chest +(0,16,0), hips −(0,8,0), ball −(0,8,0). Note the pairs are **net-zero on the whole body** — they create internal tension through the joints, not net acceleration. That is why the magnitudes look huge (16 m/s Δv per step): the joint solver converts them into posture, and the center of mass barely moves. (See §9 on translating these numbers to Rapier — copy the structure and ratios, not the raw magnitudes.)

### 3.6 applyedForce — the master gain

| | 0.0.3 (`Player.cs`) | Modern (`actor.rs`) |
|---|---|---|
| Scale | 0..`force` (80 code default, **100** in the Ring scene) | 0..1 (normalized) |
| Dead / unconscious | decays at `force`/2 per s (~2 s to limp) | set to **0.1** |
| Jumping / falling | decays at `force`/2 per s | set to **0.5** (0.2 inside `jump()`) |
| Grounded & healthy | recovers at `force`/6 per s (~6 s to full) | recovers **+0.5/s** |
| Gating | `Running()` only if `applyedForce > force/4`; ball unfrozen only at full force | `RunCheck`: `applyedForce ≤ 0.5` → STAND; all align/force calls multiply by it |
| Hit reaction | — | damage types 5/6/7/9/10 (dropkick, headbutt, throws) set it to **0.5** instantly — the "rocked" state |

There is also a second gain, `input_spam_force_modifier` (modern): multiplies punch/kick/headbutt/grab forces, recovers +0.5/s — an anti-mash governor so button-mashing weakens strikes.

### 3.7 Stand — the balance controller, spelled out (modern `stand()`)

Every fixed step while standing, with `af = applyedForce`:
- Head: forward → `look_direction` at 2.5×af; up → world Y at 2.5×af
- Chest, waist: forward → movement direction at 4×af; up → world Y at 4×af
- Hips: up → world Y at 3×af
- Each thigh, leg (unless kicking): up → world Y at 3×af
- Counter-force pair: chest +(0,8,0)×af, each foot −(0,8,0)×af
- **Ball angular velocity zeroed every frame** — the beast stands on a parked ball
- Ducking: instead, chest/waist/hips forward → straight down at 5×af (the fold), hips +(0,8,0), feet −(0,8,0)

The head aims at `look_direction`, which is the current target's closest point when one is targeted, else the movement direction + slight up. The head leads; the body follows. That head-first targeting is a large part of why the beasts look purposeful.

---

## 4. Locomotion: the ball, the gait machine, the air

### 4.1 The drive ball

**0.0.3:** `ball.AddTorque(perpendicular(input) × movementSpeed)` (40, scene value), only while the chest faces within 30° of the input direction; at wider angles the torque is divided by 10. Ball frozen while standing, while `applyedForce < force`, and while ducking. Turn: ±100,000 impulse torque on chest + hips, choosing the shorter way around (compare angle to ±chest.right).

**Modern (`run_cycle_rotate_ball`):** subtler and better:
- Axis = `(dir.z/a, 0, −dir.x/a)` where `a = angle(hipsForward, dir)/40` (angle clamped ≥ 0.01°) — the torque axis scales with how far off-course the body is.
- Applied as a **VelocityChange torque** (angular-velocity change) of `k` rad/s, but **only while ball linear speed < applyedForce × threshold × cycleModifier**, and `maxAngularVelocity` is capped at `modifier × k`. So the ball's spin is effectively *set* to ~k each step — a speed governor, not an accelerator.
- `k` / threshold: walk **15** / 5.0, run **20** / 5.0, crouched **2.5** / 2.5. (`cycleModifier` is the body-type speed factor; 1.0 for the standard beast.)

### 4.2 The gait phase machine

Both eras drive the legs (and arms) with a **timed pose cycle, not keyframed animation**. Poses are targets for the AlignToVector/force primitives.

**0.0.3:** 6 poses (0–5), legs offset by 3 (antiphase), advancing every `animationSpeed` = **0.2 s** (scene value; code default 0.1) → 1.2 s full cycle. Random starting foot each run. Phase 4 plants the foot (leg pushed down, chest pushed down — weight commit); phase 5 bounces the chest up. Leg swing torques ±20 impulse; arms swing in antiphase with the legs.

**Modern:** 4 poses — **0 Bent, 1 Forward, 2 Straight, 3 Behind** — 0.2 s/step walking, **0.15 s/step running**, legs and arms offset by 2 (antiphase), random start side on state entry. Per-pose leg work (`run_cycle_pose_leg`, speeds × `applyedForce`):
- 0 Bent: thigh −up → dir, leg up → dir (×2 walk / ×3 run)
- 1 Forward: thigh/leg −up → dir − hipsUp×0.5 (×4); thigh pulled back, foot pushed forward (±0.5 walk, ±2.0×af run)
- 2 Straight: thigh/leg up → world Y (×2); thigh pushed up along hipsUp, foot pushed down (−hipsUp ×2, plus foot −(0,4,0)) — the plant
- 3 Behind: thigh up → dir×2, leg −up → −dir×2; running adds hips +(0,4,0), ball −(0,4,0), foot pushed back — the push-off

Arm poses (`run_cycle_pose_arm`, all aligns at 4×af) swing opposite the same-side leg; when running/ducking ("pumping") they add alternating ±dir / ±Y forces on arm vs hand.

### 4.3 Run body pose (modern `run_cycle_pose_body`)

- `run_force` ramps **0 → 1 at 1/s** while the run button is held (and decays at 1/s otherwise) — weight commits gradually; you cannot instantly sprint.
- Chest: `(direction × run_force + (0,16,0)) × af`; hips: `(−(direction × run_force) − (0,8,0)) × af`; ball: `−(0,8,0) × af` — the lean-into-motion pair.
- Chest forward → lean vector (`direction × 0.25 − Y`) at 4×af, chest up → Y at **8×af**; waist same; hips forward → direction at 8×af, hips up → Y at 8×af. The 8× speeds on the torso are what keep a running beast upright while its legs flail.
- Crouch-walk ("scoot") and lying-down (kick held) are separate branches with `applyedForce` forced to 0.5.
- Dive: run 0.8 s + duck/kick → Jump state with an upward velocity change of 20 on chest/waist/hips.

### 4.4 Jump and fall

**Jump (modern):** on state entry only — torso pushed along input (`dir × 0.6`, ×0.8 if running, × input-spam modifier), then an upward velocity change of `ism × 90 × k / 3` split across chest/waist/hips, where `k` = 1.0 upright, 0.5 upside-down, 1.5/1.0 for a grab-jump (leaping off a held ledge) — and only if the hips' vertical velocity is under 2. `applyedForce` is forced to **0.2** during the jump. Air control: torso pushed along input each step; tucked posture via aligns at 4.0 (limbs) and 10.0 (torso). Duck/kick in the air = drop kick / backflip branch (relative torque −X ×2 on the torso, legs aligned backward).
**0.0.3 jump:** a charge — `jumpStrength` (800, scene) regenerates at ×5/s and drains at ×40/s, so the jump is one brief burst, not sustained thrust; `airSpeed` 5; the character keeps straightening and aligning while airborne as long as `applyedForce > force/4`.

**Fall (modern):** weak aligns only (2.0–4.0) — the beast goes ragdoll-loose but still orients head-first toward the input direction; air drift is a tiny chest push (dir × 0.2). Fall state begins after 0.6 s airborne (0.1–0.6 s is still Jump state). Ground check: legs, ball, or waist touching with a contact normal within **50°** of up (45° in 0.0.3).

---

## 5. Grabbing, climbing, lifting, throwing

### 5.1 The grab joint

**0.0.3 (`CollisionEvent.GrabCheck`):** on collision while the grab button is held, add a **HingeJoint** to the hand, `useLimits = true`, `breakForce = 150`, connected to the hit rigidbody (or null for static geometry). Released by destroying the joint. Boneloaf's own blog confirms break force was the hard part of the Unity 5 port ("approximating the break force values used in the previous Unity 4.x builds (which is important for grabbing, lifting, pulling, and climbing)").

**Modern (`grab_check`):** on contact while grabbing, add a **fully locked ConfigurableJoint** — all angular motion Locked, projection PositionAndRotation (0.1 / 180°), **breakForce = breakTorque = 15,000** (× `GameplayModifiers.grabStrengthMul`, default 1). The joint anchors at the hand's position — the exact contact point, which is why grabs look like they grip a specific spot instead of magnetizing. Requirements: the thing touched must be an InteractableObject with `grabModifier ≠ 0`; a broken joint is detected every FixedUpdate and clears the grab.

### 5.2 Grab input and reach

Same button does punch and grab in both eras: **tap (≤0.2 s) = punch on release; hold (>0.2 s) = grab**. Modern delays: `arm_action_delay` 0.4 s and `action_delay` 0.5 s after a punch; `grab_delay` 0.2 s after releasing a grab (0.4 s after a climb jump-off).

While grabbing but empty-handed, the hand *reaches* (`arm_action_grabbing`):
- With a target: hand pulled toward the target's closest point at **10 / 15 / 30** by distance (>1.0 m / >0.8 m / close) — but only **10** if stamina ≤ 10 (an exhausted beast reaches weakly); the arm gets the equal-and-opposite −10. In Climb state the reach adds +Y.
- Without a target: hand pushed along the movement direction ×5, arm −×5 — but only if the chest faces within 45° of the direction.
- 0.0.3 equivalent: hand toward the target centre ×4, chest −×4 (or chest-forward ×2 with −×2 reaction when no target).

### 5.3 Lift, throw, stamina

**Lift (modern, while holding + Lift button):** force `f = clamp(sin(mass/800) × 200, 0, 25)` — heavier objects need more, capped at 25; **ragdoll parts (other beasts) always f = 80**. Applied as impulses: held body +f up, lifting arm −f down, chest +(f/100 + f) up, ball −(f/100 + f) down — the whole body braces against the lift. Only while grounded. (0.0.3: `liftForce` 20, ×2 with both hands, same up/down pair on hand vs chest.)
**Throw:** on release while grounded, the held body gets a VelocityChange of its own velocity ×0.5 (clamped 35) for props, or **×80 (clamped 40)** for ragdoll parts — throwing a beast uses its own momentum, amplified.
**Stamina drain while holding** (modern, per second): grabModifier 1 = slips out immediately; 2 = 5/s; 3 = 20/s; anything else = **50/s**. At stamina ≤ 0 the beast drops what it holds and stamina goes to −20. Stamina regens 80/s when not draining. (0.0.3: flat 1.1/frame while holding, lift cost 5.)

### 5.4 Climb (modern `climb()`)

A dedicated state entered when airborne with a grab that `can_climb`. Jump held = `lift_self` (pull up):
- Base pull: head (or hips if ducking) +Y × (k × 6), where k = **1.5** lifting, 0.7 ducking, 0.6 otherwise.
- Per holding hand: the *opposite* foot kicks up the wall (foot +dir, thigh −dir); if stamina > 5, head +Y × (k × 3) [hips ×(k × 1.5) if ducking] while the held body is pushed down ×(k × 24) [×(k × 32) if ducking] — pulling yourself up by pushing the wall down.
- Stick swings the hanging body: the held body gets dir × airSpeed × 4, chest/hips get dir × 0.5 × air, waist gets −dir × air, torso aligned toward the stick at 6.0.
- Releasing Jump while hanging = grab-jump: both grabs release, `grab_delay` 0.4 s, launch into Jump state (with the 1.5× jump bonus above).

---

## 6. Punching, kicking, headbutting — timed phases with recoil

Every strike is a **fixed-duration phase machine** with the same skeleton: wind up, strike (brief window where the limb is "harmful"), reset. The strike window is short (0.1 s) and the whole move is 0.5–0.6 s. Forces always come in action–reaction pairs: the striking limb goes one way, the arm/torso goes the other — that recoil *is* the weight.

### 6.1 Punch

| Phase | 0.0.3 (0.6 s total) | Modern (0.5 s total) |
|---|---|---|
| Wind-up | 0–0.2 s: forearm pulled back −30, hand up+forward 20 | 0–0.1 s `ArmActionReadying`: arm up → sideways, forearm up → backward, align speed 20 |
| Strike | 0.2–0.4 s: hand tagged "Body Part (Harmful)"; hand **+80** toward target (60 with no target); arm, forearm, chest each **−num/4** | 0.2–0.3 s `ArmActionPunching`: hand **+50** (target ≤1.2 m), **+40** (target farther), **+30** (no target); arm **−20**; hand+forearm switch to **ContinuousDynamic** collision detection (CCD) so the hand can't tunnel at punch speed |
| Reset | 0.6 s: tag restored, stamina cost, punch flag cleared | 0.3–0.5 s `ArmActionPunchResetting`: CCD off, arm/forearm realigned at speed 2.0; punch flag cleared at 0.5 s |

All punch forces scale with the input-spam modifier (modern) or stamina/100 (0.0.3, when `useStamina` is on — it was off in the Ring scene). The punch aims at the target's **closest point** (modern) or the target's bounds centre (0.0.3); with no target it aims at a point ahead of and above the chest. AI profiles scale punch force: Tiny 0.3×, Normal 1×, Big 10× (`_punchForceModifer`).

### 6.2 Kick and headbutt (modern; 0.0.3 had neither)

- **Kick** (0.5 s): ready 0–0.2 s (thigh+leg aligned backward, speed 10); strike 0.2–0.3 s — foot **+30** forward, thigh **−20** (both legs at once in the air: foot +25); leg marked hit-type 4. Kick held >0.5 s grounded (>0.2 s airborne) becomes `kick_duck` (lie down / drop kick). The kicking leg is random when untargeted.
- **Headbutt** (duck tapped <0.5 s): wind-up 0–0.2 s — chest +8 toward the target point, head −10 (the head pulls back); strike 0.2–0.3 s — chest **−20**, head **+30**, head marked hit-type 6. Same shape as the punch, on the head.
- **Drop kick / diving headbutt:** airborne + kick/duck held — hit-types 5/7, damage ×4 / +100% (see §7).

### 6.3 Targeting (modern `find_targets`, every 0.5 s)

- Candidates: interactable colliders within **2 m** of the head collider (distance-squared filter 4.0).
- **FOV 90°** from head forward (0.0.3: 120° from chest forward); out-of-FOV targets still count at close range with a score penalty.
- Two interests: **upper** (head) for punches/grabs, **lower** (hips) for kicks; the upper reference point shifts sideways depending on which hand is grabbing (so the free hand aims across the body).
- Priority weights subtract from the distance score: 0.25 / 0.5 / 1.0 / 1.5 / **10.0** by priority class; the head must be within −1 m..+3 m vertically of the target.
- The head's `look_direction` points at the upper interest's closest point — the aim assist is the head, and the arms follow the head.

---

## 7. Weight, momentum, recovery

### 7.1 Momentum is earned, not instant

- `run_force` ramps 0→1 over **1 second** of holding run; the forward lean force is `direction × run_force`, so a beast accelerates into its run.
- The ball drive is speed-gated (only pushes while below the speed cap) — momentum plateaus instead of accumulating forever.
- Jump force depends on posture (`k` = 1.0 upright, 0.5 upside-down) and on whether the hips are already rising (no double-push above 2 m/s vertical).
- Throws amplify the held body's *existing* velocity (×80 for beasts) — momentum you built is momentum you keep.

### 7.2 Damage and knockback (modern `damage_check`)

Base damage: `|mass × (relativeVelocity · normal) / 1100| × partDamageModifier`, other-body mass clamped to ≤40, static objects counted as 40. Then:
- State multipliers: **FALL ×4**, JUMP ×2, drop kick ×4, diving headbutt +100%.
- Hit-type multipliers (the striking part's `damageModifier`): punch **70**, kick **140**, headbutt **80**, drop kick **200**, body slam 40, hazard 1,000,000.
- Each hit type also applies a **knockback velocity change** to the victim: punch = up×10 + normal×25; kick = normal×20 + up×10; headbutt = normal×20 + up×10; drop kick = normal×30 + up×10. Types 5/6/7/9/10 also set the victim's `applyedForce` to 0.5.
- 0.0.3 equivalent: damage only above relative velocity 15 (×10 if the hitter is tagged Harmful); `dot(normal, relVel) × mass / 100`, ×2 on weak points (head); static mass 1000.

### 7.3 Health, stamina, knockout, recovery

| | 0.0.3 | Modern |
|---|---|---|
| Health / max | 100 | 100 |
| Health regen | 5/s | 5/s |
| Stamina regen | 100/s, capped at current health | 80/s when not draining |
| KO trigger | damage > threshold (18) adds damage/10 s stun (max 10 s); health 0 → full stun (if `canDie` off) | single-update health damage ≥ pain (5) **and** ≥ knockout (40), or health ≤ 0 |
| KO duration | up to `maxStunTime` 10 s | `max_unconscious_time` grows **+1.5 s per KO** (cap 20 s, decays slowly); wake → FALL state, health refilled |
| While KO'd | `applyedForce` decays to 0 (full limp); inputs cleared; grabs released | `applyedForce` = 0.1; grabs released; hit types reset |
| Revive | — (timer only) | button mashing: −5 health damage and −0.05 s unconscious per press (0.5 s lockout) |
| Damage ramp | — | `dmg_modifier` ramps 0→1 at 0.25/s after a KO — a freshly woken beast takes reduced damage briefly |

The recovery arc is the whole feel: hit → `applyedForce` cut to 0.5 or 0.1 (instantly loose) → KO timer → wake in FALL → `applyedForce` rebuilds at +0.5/s (2 s to full control) → grounded, standing, dangerous again. Bannon's existing exertion/stamina lanes should map onto this shape, not invent a new one.

---

## 8. What makes the flop INTENTIONAL (vs Bannon's limp puppets)

Eight specific techniques, each evidenced above. Bannon's flop (per the task brief) is limp because the control layer is thin and uniform; GB's flop is intentional because the control layer is **always on, layered, and state-aware**:

1. **A master gain that never hits zero except when KO'd.** `applyedForce` is 1.0 grounded, 0.5 airborne, 0.1 unconscious — the beast is *always* being driven toward a pose, just with varying authority. Limp puppets have no gain schedule at all.
2. **Balance runs every step, in every state** — stand, run, jump, fall, climb, swim, idle each have their own alignment set. Even falling beasts orient head-first. There is no state where the body is left to pure physics except unconscious/dead.
3. **Prediction in the alignment torque.** The modern `AlignToVector` rotates the target by the current spin before computing torque, so it brakes overshoot instead of chasing it. Without prediction, alignment torques oscillate — that oscillation reads as "drunk" rather than "floppy-but-trying."
4. **Opposing force pairs (net-zero virtual muscles).** Chest-up/foot-down, hand/arm, lift ball-down/chest-up: the body is *tensioned* into shape from the inside. A puppet has no internal tension; a GB beast is a tensed spring that happens to be loose-jointed.
5. **The head leads.** Head alignment runs first and aims at the target or the movement direction; the torso follows the head. Intention is legible because the head telegraphs it 100 ms before the body acts.
6. **Timed phases, not continuous effort.** Gait is a 4-pose cycle; strikes are 0.5 s wind-up/strike/reset; grabs have delays. Phases make motion *readable* — the viewer sees a wind-up and anticipates the hit. Continuous PD-chasing reads as mush.
7. **Action–reaction on every action.** Every limb force has its equal opposite on the torso or the other limb. The recoil is what sells weight: the punch looks heavy because the chest jerks back.
8. **Speed governors, not just forces.** Ball drive gated by speed; `run_force` ramp; jump gated by vertical velocity; stamina gating reach strength; input-spam governor. The beast can never do something *instantly* — everything has a ramp, which reads as mass.

And the structural enablers underneath: **inertia ×10** (limbs resist spin), **drag 1.6** (motion decays instead of ringing), **solver iterations 8/10 + joint projection** (joints don't stretch under the big virtual forces), **loose joint limits** (shoulders ±120°/±90°, free wrists — the flop envelope), **uniform mass** (no limb dominates the dynamics).

---

## 9. Concrete wiring list for Bannon

Bannon context (verified in `~/workspace/bannon-upgrade/BANNON_v150.html`, 4,363,414 bytes, 2026-11-20): Rapier physics, revolute + spherical joints, `Spring3` critically-damped PD chasing per-frame position targets from clips (`studioApplyClipPose` → `Spring3` → `stepAR`), 973 banked clips. The fix lane will retune motors/damping, add a balance controller + weight shift, and blend 2K animation with physics. **Do not delete Bannon's motors** — GB has no joint motors because it has no animation to blend; Bannon has 973 clips, so the GB layer goes *on top of* the clip-driven motors as a force/torque layer, not instead of them.

### Priority 1 — the balance controller + master gain (the core fix)

1. **Port `AlignToVector` as a per-step torque in `stepAR`, with prediction.** For head, chest, waist, hips (and thighs/legs when standing): `torque = (predictedAxis × target × 10) × speed²`, prediction angle `|ω| × 57.3 × 0.1 / speed`. In Rapier, apply as `applyTorqueImpulse(torque × dt)` (GB uses continuous Force mode; per-step impulse = torque × dt). Start speeds: head 2.5, chest/waist 4 (up-axis 8 when running), hips 3–8 — all × `applyedForce`. Targets: head forward → look direction (opponent / movement), head/chest/waist/hips up → world Y, chest/waist/hips forward → movement direction (lean vector `dir × 0.25 − Y` when running).
2. **Add the `applyedForce` scalar (0..1) per fighter.** 1.0 grounded & healthy; 0.5 airborne or "rocked" (set instantly on any big hit — GB sets 0.5 on dropkick/headbutt/throw-class hits); 0.1 KO'd; recover +0.5/s when grounded. Multiply **every** control input by it: clip-pose motor stiffness, balance torques, gait forces. This one scalar is the difference between intentional and limp — implement it before tuning anything else.
3. **Add the Straighten pair.** Each step: chest +(0,8,0)-equivalent up, feet/ball −(0,8,0) down (stand); chest +(0,16,0), hips −(0,8,0), ball −(0,8,0) (run) — all × `applyedForce`. In Rapier these are **velocity changes**: `applyImpulse(v × mass)` on each body, or direct `setLinvel` deltas. Start at **10% of GB's magnitudes** and tune up — GB's numbers assume PhysX + 8/10 solver iterations + inertia ×10 + drag 1.6; Rapier's solver will respond differently, and Bannon's Spring3 motors are already pulling toward the clip pose. The *structure* (opposing, net-zero, af-scaled) is the portable part; the magnitudes are a tuning knob.
4. **Head leads.** Compute a look target (opponent chest, or movement direction) and align the head first each step; let the torso follow. Cheap, and it is the largest single contributor to "looks intentional."

### Priority 2 — weight, momentum, recovery

5. **Action–reaction on strikes.** When a clip throws a punch/kick, apply the recoil impulse to the torso: GB's ratio is hand +50 / arm −20 (modern) or hand +80 / arm+forearm+chest −20 each (0.0.3). In Bannon: on the strike window, `applyImpulse` the fist along the punch direction and the chest the opposite way at ~40% magnitude. Same for kicks (foot +30 / thigh −20) and headbutts (head +30 / chest −20).
6. **Timed strike windows.** Gate the "harmful" flag and the strike impulse to a 0.1 s window inside the move (GB: 0.2–0.3 s of a 0.5 s move), with a wind-up phase (0–0.1 s) that pulls the limb back first. Map onto the clip timeline in `studioApplyClipPose`: wind-up = limb target pulled back, strike = impulse + harmful flag, reset = limb target returns. Add **CCD on the striking hand/foot during the strike window only** (Rapier `ccdEnabled`) — GB does exactly this, because without it the hand tunnels and PhysX's depenetration throws the target.
7. **Run-force ramp + speed governor.** Add a `runForce` 0→1 ramp at 1/s while moving, scaling the forward lean force; gate locomotion force by current speed (only push while below the cap) instead of applying constant force. This kills the "ice-skating" feel and makes weight commit visible.
8. **Recovery model.** On a big hit: `applyedForce` → 0.5 instantly (rocked) or 0.1 (KO), grabs released, then rebuild +0.5/s. KO duration grows +1.5 s per KO in a match (cap 20 s). Wire into Bannon's existing exertion/stamina systems rather than building a parallel one.
9. **Input-spam governor.** A second gain (recovers +0.5/s) multiplying strike/grab forces, decaying on rapid repeated inputs — stops mash-to-win and makes committed strikes feel heavier than spammed ones.

### Priority 3 — the ball (biggest change, biggest payoff)

10. **Add a hidden drive-ball under each fighter**, tethered to the hips with ~0.2 m of vertical travel (Rapier: a ball collider + a prismatic/spherical joint with limited Y, or a spring). Torque it for locomotion (axis perpendicular to input, speed-gated, capped angular velocity ~15 walk / 20 run rad/s scaled to Bannon's scale); **zero its angular velocity every step while standing**. The ball replaces root translation for locomotion; clips keep driving limb poses. This is the change that makes fighters "move like real wrestlers" — weight transfers through a rolling contact point instead of the root sliding. Flag: this interacts with Bannon's clip root motion and needs the fix lane's judgment on blending (ball for locomotion, clip root for move-specific translation like dives).
11. **Gait phase machine.** Replace/augment the walk-cycle clip blending with a 4-pose cycle (Bent / Forward / Straight / Behind), 0.2 s/step walk, 0.15 s/step run, antiphase legs, arms swinging opposite — driving *pose targets* into the existing `studioApplyClipPose` pipeline rather than torques. The 2K walk clips become the pose *reference* the phase machine steers toward; the phase machine supplies the timing and the weight-shift forces (plant = foot down + hips/ball counter-push; push-off = hips up + ball down).

### Priority 4 — grabs and targeting

12. **Grab = locked joint at the contact point.** On hand contact while grabbing: create a Rapier fixed joint (or spherical with locked axes) between the hand body and the grabbed body, anchored at the contact point. Break threshold: GB modern = 15,000 force/torque (0.0.3 HingeJoint = 150 — the two engines' scales differ; treat as "very hard to break by struggling, breaks on big impacts"). **Rapier has no native joint breakForce** — emulate by reading the joint's applied impulse each step and removing the joint above threshold. Release on button release, KO, or stamina-out; add a 0.2 s re-grab delay.
13. **Lift/throw.** While holding: lift force on the held body with the equal opposite on the lifting arm + a chest-up/ball-down brace pair; on release, throw = held body's velocity ×80 clamped to 40 (for fighters) — i.e., throws amplify momentum the player built.
14. **Targeting assist.** Every 0.5 s, pick the nearest interactable within 2 m and 90° FOV of the head; aim the head (then the punching hand, then the grabbing hand) at its closest point. Grab reach scales 10/15/30 by distance; exhausted fighters (stamina ≤10) only get the weak 10 pull.

### Priority 5 — solver and rig tuning (cheap, do early)

15. **Raise solver quality for the match world:** GB uses 8 position / 10 velocity iterations (Rapier: `IntegrationParameters.numSolverIterations` — default 4; raise toward 8 and measure). **Inertia ×10** on limbs (Rapier: scale `additionalMassProperties` principal angular inertia) — the single biggest anti-jitter knob. **Drag 1.6 / 1.6** as a starting point (Bannon currently uses 0.05–0.5 linear, 0.08–0.7 angular in places — GB is far more damped, and the damping is load-bearing for the virtual forces).
16. **Joint limits:** adopt GB's flop envelope where Bannon's rig allows — loose shoulders (Y ±120°, Z ±90°), free wrists, one-way elbow (0–90°) and knee (−90–0°), spine forward-only (X −90–0°) with ±40° twist. Keep Bannon's existing limits where 2K data says otherwise; GB's numbers are the fallback.
17. **What NOT to copy:** GB's uniform mass-10 bodies (keep 2K-derived masses — wrestlers are not uniform blobs); GB's 0.0.3 turn torque of 100,000 (an artifact of tiny masses and Impulse mode — copy the *shorter-way-around* logic, not the number); GB's lack of joint motors (Bannon keeps Spring3 — the GB layer is additive); GB's grab breakForce 150 vs 15,000 (different eras/engines — tune by feel, starting high).

### Suggested implementation order for the fix lane

1. `applyedForce` scalar + recovery model (#2, #8) — one day, transforms everything downstream.
2. `AlignToVector` balance torques + Straighten pair + head-leads (#1, #3, #4) — the core fix.
3. Solver/inertia/damping (#15) + joint limits (#16) — cheap stability.
4. Strike windows + recoil + CCD (#5, #6) + run-force ramp (#7) — weight in combat.
5. Grabs (#12–#14) — needs the joint-break emulation.
6. Drive-ball (#10) + gait machine (#11) — the locomotion rebuild; biggest, last.

---

## 10. Coverage gaps (be honest about these)

- **The modern prefab is not in hand.** Joint limits, masses, collider shapes, and any joint drives in the *current* beast prefab live in Unity prefab data that only the gb-rust extractor (run against a owned copy of the game) can produce. The 0.0.3 rig is fully documented here (§3.2); the modern rig's *code-visible* setup (drag, inertia, projection, solver iterations) is documented (§3.3); modern joint limits are **not** established. The 0.0.3 limits are the best available proxy, and the architecture is unchanged between eras.
- **The gb-rust port is a port, not the binary.** It is derived from Ghidra/Il2CppDumper output of the author's own copy, with RVAs cited per function. A few branches are marked "not ported yet" (emotes, some dive/backflip variants, moving-platform push, kick targeting). The ported core (stand/run/jump/fall/climb, punch/kick/headbutt, grab/lift/throw, damage/KO) is complete and self-consistent, and its numbers match the 0.0.3 originals in structure. Where the port says "not ported," this document says so or omits the branch.
- **0.0.3 is a pre-alpha.** The 0.0.3 numbers (force 80/100, punch 80, grab break 150) are the *original* tuning, not the shipped tuning. The modern numbers (normalized 0..1 gains, punch 30–50, grab break 15,000) are the shipped tuning. Both are given; prefer the modern ones.
- **Force magnitudes are engine-relative.** GB's VelocityChange values (16, 8, 30, 50…) assume PhysX, 50 Hz fixed step, drag 1.6, inertia ×10, and 8/10 solver iterations. They will not transfer 1:1 to Rapier. §9 says this explicitly wherever a number is given for Bannon: copy structure and ratios, tune magnitudes.
- **The Boneloaf 2015 Unity talk was not transcribed.** No transcript was found; the code supersedes it. The GDC Europe 2014 showcase video is similarly unviewed. Neither is needed given the code evidence.
- **The input-spam decay side is not fully visible in the port.** The port shows `input_spam_force_modifier` recovering at +0.5/s and multiplying strike/grab forces; the exact decay-on-spam path was not in the ported sections read. Treat the governor as "recovers 0.5/s, decays when inputs are spammed" and tune the decay in Bannon.

---

## 11. Source index (where every claim lives)

- 0.0.3 balance/gait/ball: `sources/gb-decompiled-003/reconstruction/src/Assembly-CSharp/Scripts/28 Gang Beasts/Player/Movement.cs` (§3–4)
- 0.0.3 punch/grab/lift: `.../Player/PunchAndGrab.cs` (§5–6)
- 0.0.3 state machine / applyedForce / input: `.../Player/Player.cs` (§3.6, §5.2)
- 0.0.3 jump/air: `.../Player/Jump.cs` (§4.4)
- 0.0.3 targeting: `.../Player/Targeting.cs` (§6.3)
- 0.0.3 grab joint / damage / ground: `.../Player/CollisionEvent.cs` (§5.1, §7.2)
- 0.0.3 health/stamina/stun: `.../Player/HealthAndStamina.cs` (§7.3)
- 0.0.3 joint map / masses / scene constants: `sources/gb-decompiled-003/reconstruction/GangBeasts/Assets/Scenes/Ring.unity` (parsed with `/tmp/parse7.py` — rerun from the scene file if needed) (§3.2)
- Earliest prototype (ball + health-scaled speed): `sources/gb-decompiled-003/reconstruction/src/Assembly-UnityScript/Scripts JS/02 Player/Actor.js` (§2)
- Modern AlignToVector: `sources/gang-beasts-rust/crates/gb_logic/src/movement.rs` (§3.4)
- Modern everything else: `sources/gang-beasts-rust/crates/gb_logic/src/actor.rs` (§3–7); rigidbody setup: `.../gb_logic/src/beast.rs` (§3.3); force modes: `.../gb_phys/src/world.rs` (§9 note)
- Modern class names / modding route: `sources/punch-mod/WRITEUP.md`, `sources/punch-mod/Class1.cs` (§1)
- Sibling lane (HFF — same ball architecture): `~/workspace/bannon-movement/study-hff/STUDY_HFF.md`
- Bannon engine (grounding for §9): `~/workspace/bannon-upgrade/BANNON_v150.html` (`stepAR`, `Spring3`, `studioApplyClipPose`, Rapier revolute/spherical joints)

*No game was downloaded. No Steam tooling was attempted. No Oracle VM access was used. No git command was run. No commit or push was made. Nothing in the Bannon engine was modified.*
