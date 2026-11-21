# Euphoria / Endorphin / Active-Ragdoll Research — Phase 4

**Date:** 2026-11-20 · **Workdir:** `~/workspace/bannon-2k26-rig-mechanics/phase4/`
**Order (Mars ~18:17 EST, corrected ~18:30):** get the Euphoria and
Endorphin-type mechanics and ragdoll stuff — the top industry-standard shit —
wired up to our hand-tooled prototype versions so they work right.
**Correction: LAYER, DON'T REPLACE.** The commercial/industry-standard
systems are the correct, perfected FOUNDATION; our prototypes sit ON TOP of
them and get fixed by having a solid base under them. Nothing of ours gets
deleted.

**Context read first:** `../UNIVERSAL_RIG.md` (175-joint 2K26 universal rig,
male/female variants, inverted-GLB-bind-pose frame problem),
`~/workspace/bannon-movement/fix/BEFORE_NUMBERS.md` (the limp-ragdoll
diagnosis, quantified),
`~/workspace/bannon-movement/fix/fk-bake/VALIDATION.md` (FK joint bake
BLOCKED on the rotation-frame conversion; root-motion channel validates
exactly), `~/workspace/bannon-movement/fix/LANDING_PLAN.md` (v1.0.7 brick
RAGGED — ragdolls both fighters before the bell; bisection running),
and the Gang Beasts study's in-hand active-ragdoll Unity project
(`~/workspace/bannon-movement/study-gangbeasts/sources/active-ragdoll/`,
`RagdollController.cs` — COM tracking, `Balancing()`, `StandUp()`).

## 0. Headline recommendation

**Euphoria itself cannot be bought or licensed any more** (NaturalMotion was
acquired by Zynga for $527M in 2014; Euphoria licensing ceased by 2017;
Rockstar's evolved internal version is proprietary). **Endorphin cannot be
bought either** (support ended 2014; the free Learning Edition on the
Internet Archive has motion export disabled and is non-commercial). So there
is no "install Euphoria" step. What *does* exist is the full public record of
**what Euphoria does** — and every piece of it has a usable open or built-in
equivalent. The recommendation is a three-layer foundation, all pre-made:

| Layer | What it is | Source (license) | Bannon target |
|---|---|---|---|
| **A. Active-ragdoll core** | Twin-body: an animated "ghost" skeleton plays the clip; a Rapier ragdoll follows it through joint PD motors; per-joint strength can sag (fatigue, selling, KO) and recover | `sergioabreu-g/active-ragdolls` (Apache-2.0, Unity reference) + `hobogalaxy/UnityActiveRagdoll` (MIT, PID) + `mattvb91/rapierjs-ragdoll` + `epol1/trr` (Rapier/Three.js, no license — reference only) + Rapier's own joint motors | **WEB NOW** — the limp-ragdoll fix |
| **B. Balance controller** | SIMBICON-style finite-state balance: foot-placement by COM velocity, torso-upright PD, get-up FSM | `mfirmin/SimbiconJS` (MIT, runs in a browser on Ammo.js) + Yin et al. SIGGRAPH 2007 paper; Bannon's LIFTPHYS already has SIMBICON PD — extend it, don't rebuild it | **WEB NOW** — under Layer A |
| **C. Motion matching** | Locomotion selection by per-frame search over a pose+trajectory feature vector, replacing the hand-built state machine | `orangeduck/Motion-Matching` (MIT, Holden's own example code) + UE5's built-in Pose Search plugin (production in UE 5.4+, used by Fortnite) | WEB later (small DB from Bannon's own clips); **UE5 LATER** (built-in) |

**UE5 later, no purchase needed:** the engine already ships the whole
foundation — Pose Search motion matching + Physical Animation Component /
Physics Control Component (motor-driven active ragdoll) + Control Rig /
Locomotor (procedural balance) + the free Game Animation Sample (ragdoll with
motion-matched get-ups). A Nov 2026 Epic-forum write-up documents the exact
GTA4/RDR2-style active-ragdoll recipe in UE5 (see §3.7).

**What this is NOT:** a from-scratch Euphoria clone. Per the task, the closed
system is documented (§1) and the build stops at the documented open
equivalents above. No Euphoria code exists in public to pull in.

**What our prototypes keep (nothing deleted):** LIFTPHYS (muscle fatigue,
struggle-lift), the 973-clip move-clip system, the movement brick's rebase +
stiffness + root feedforward. The foundation changes *what those systems
drive*: instead of springs pulling bodies toward clip targets in open loop
(the thing that launches bodies 19 m out of the ring), the clips drive Rapier
joint motors on a balanced ragdoll, and LIFTPHYS's fatigue becomes motor
stiffness. See §5 for the exact layering contract.

## 1. The closed systems, documented honestly

### 1.1 NaturalMotion Euphoria — runtime Dynamic Motion Synthesis

**What it actually does (mechanism, not marketing).** Euphoria is a runtime
engine built on NaturalMotion's proprietary Dynamic Motion Synthesis (DMS).
Per NaturalMotion's own descriptions (AWN 2006 announcement; PSU interview;
Computer Graphics World 2007): instead of recalling canned animation, it runs
a real-time simulation of the character's body, muscles, and motor nervous
system — "AI controllers that imitate the human nervous system," rooted in
Oxford University research on the control of body movement. The character
gets sensory input (position, direction, speed of other characters/objects)
from the physics engine and its behaviour controllers decide what to do:
balance, brace, grab a ledge, protect the head, limp on an injured leg.
Euphoria comprises two components: Euphoria:Studio (authoring toolchain for
tuning DMS Behaviours) and Euphoria:Core (the runtime engine). It runs on
Windows, OS X, PS3, PS4, Xbox 360, Xbox One, iOS and Android and is stated to
be compatible with all commercial physics engines. Inputs: the physics
world state + authored behaviour sets + (in Rockstar's use) mocap clips it
blends with. Outputs: joint torques / target poses for the simulated body,
every frame, never the same twice.

**Games shipped:** Grand Theft Auto IV (first, 2008), Star Wars: The Force
Unleashed (2008), Red Dead Redemption (2010), GTA V (2013, de-emphasized vs
GTA IV), Backbreaker (2010, NaturalMotion's own football game), Red Dead
Redemption 2 (2018, heavily evolved — see §1.3). The Indiana Jones game it
was built for was cancelled.

**Availability: CLOSED, UNBUYABLE.** NaturalMotion was acquired by Zynga for
$527M in 2014; the company pivoted to mobile (CSR Racing) and Euphoria
licensing ceased by 2017 (genezi.io research summary). No public SDK, no
public source, no GitHub presence (GitHub search for "euphoria natur"
returns only one 1-star notes repo, `4c0v/Euphoria-NaturalMotionAndWhatNot`).
Rockstar/Take-Two continue to use their own evolved internal version — that
is proprietary and not licensable to us.

**What we'd need to build to replicate it** (documented, NOT built — Mars's
word needed first): a behaviour-controller layer (balance, brace, protect,
grab, stagger, get-up) on top of a muscle-actuated simulated body, with a
tuning toolchain. That is exactly what Layers A+B (§0) approximate with open
parts — PID motor tracking + SIMBICON balance + per-joint strength
modulation. The gap between that and true Euphoria is the *behaviour
library*: Euphoria's authored behaviours (e.g. "shot in the right leg → shift
weight to left leg, limp, then collapse") are hand-tuned controller sets, not
a single algorithm. Bannon's equivalent is its own move/sell library — the
clip system already *is* the behaviour library; the foundation just needs to
execute it physically.

### 1.2 NaturalMotion Endorphin — the offline tool

**What it does.** Endorphin is the *offline* version of the same DMS
technology: a standalone 3D application ("a tool for creating virtual
stuntmen") that synthesizes animation in real time and bakes it out for later
playback in films or games. Same adaptive behaviours, same simulated
muscles/nervous system, but the output is baked motion files, not runtime
control. Used in films (Troy, Poseidon) and to generate game animation. The
full version cost $9,495 (2006; $1,195/month rental).

**Availability: DISCONTINUED 2014, unbuyable — but preserved.**
- Internet Archive hosts **Endorphin 2.7.1 Learning Edition**
  (`archive.org/details/NaturalmotionEndorphin2.7.1-LearningEdition`,
  uploaded 2018-07-31) and a bundle with 2.5.2 + 2.7.1 + tutorials
  (`archive.org/details/natural-motion-endorphin`). The Learning Edition has
  no time limit but **motion file export is disabled and it is not for
  commercial production** (per NaturalMotion's own 2006 release notes, via
  CreativePro/CGW). So it can be *studied and played with*, but no motion can
  come out of it into Bannon.
- The full version is not sold anywhere; the user community was removed from
  NaturalMotion's site in 2014 (Wikipedia, Endorphin (software)).

**Verdict for Bannon:** Endorphin is a *reference and learning* tool only.
Its modern, usable successor for offline physics-assisted animation is
**Cascadeur** (§3.8). Endorphin's real lesson for us is architectural: DMS =
simulated body + muscle actuators + behaviour state machine + physics solver
running in parallel. That is the same architecture as Layers A+B.

### 1.3 Rockstar's RDR2 evolution — the proof the layering works

Rockstar North's director of technology Phil Hooker (VG247 interview, Oct
2018, via WCCFTech/GamingBolt): "We use Euphoria specifically to enhance the
physics-based reactions of both humans and animals and have really evolved it
on Red Dead Redemption 2" — e.g. a rider whose horse is shot may roll off, be
dragged in the stirrups, or be trapped under the dead horse and fight free;
lassoed enemies reach for the rope or fire shots while struggling; human and
animal collisions were made more impactful. Crucially: "Euphoria is just a
part of how we simulate and animate characters and, outside of it, we have
radically overhauled our entire animation system." **Even Rockstar layers:**
mocap animation system + Euphoria reactions on top. That is the same
shape as Mars's order: foundation underneath, our stuff on top.

### 1.4 NaturalMotion Morpheme — the blend-tree layer

Morpheme (shipped 2007) is NaturalMotion's animation middleware: a runtime
engine (Morpheme:Runtime, shipped with full source to licensees) plus a 3D
authoring app (Morpheme:Connect) for graphically authoring blend trees and
transition logic on hierarchical finite state machines, previewed in real
time. Morpheme 2.0 added natively integrated physics support. It "seamlessly
integrates with Euphoria" and was used by BioWare, Eidos, Disney, Take-Two,
and in Star Wars: The Old Republic (8,000 animations per humanoid skeleton
blended through Morpheme) and Horizon: Zero Dawn. It was a *partnership* with
Autodesk (Kynapse AI integration, 2009), not an Autodesk acquisition — and
like Euphoria it is closed and no longer sold. Its role in the stack is
exactly what UE5's AnimGraph/Chooser and Bannon's clip system already do:
pose selection and blending. **No action needed; Bannon already owns this
layer.**

### 1.5 Havok Animation / Havok Behavior — discontinued

Havok Behavior was the direct contemporary competitor to Euphoria: a
composition tool + runtime SDK using hierarchical finite state machines and
blend trees, with behavioural controllers (grab, tackle, climbing), announced
at GDC 2006. Havok Animation provided playback, compression, and IK.
**Havok Animation Studio (Behavior + Animation) is discontinued** (Wikipedia,
Havok (software)); Havok Physics / AI / Cloth live on under Microsoft, but
the animation side is dead and was never open. No usable parts; the FSM +
blend-tree idea is already in Bannon's clip system. **No action.**

## 2. What Bannon already has (the top of the stack — do not touch)

- **LIFTPHYS** struggle-lift system: muscle fatigue model, balance /
  SIMBICON PD. This is already a DMS-style muscle layer in embryo — it needs
  a body that *stays upright* underneath it, which is what the foundation
  provides.
- **Move-clip system:** 973 banked clips driving Rapier motors. The clips
  are the behaviour library (Euphoria's "behaviours" are the same idea,
  hand-tuned). The problem is not the clips; it is what they drive.
- **Movement brick (v1.0.7):** rebase + stiffness + root feedforward +
  impulse balance + foot pin. Diagnosis numbers (BEFORE_NUMBERS.md, phone
  412×915, 668 telemetry records): walk pelvis target 0.568 m vs actual
  0.377 m (should be ~0.88–0.90 m) — the crouch-shuffle; walk servo error
  pelvis 0.457 m mean / 1.041 m p95; torso lean 43.7° mean in walk; foot
  slide 1.03–1.24 m/s mean; strike phase launches the root 19.36 m with
  animated pelvis height 10.83 m ("THE LAUNCH"); grapple unmeasured because
  P1 ragdolled after the launch. v1.0.7 staging verdict is RAGGED — it
  ragdolls both fighters before the bell; bisection implicates one of
  {impulse balance, root feedforward, foot pin}, and the match gate does not
  protect the entrance window.
- **The rig:** the 175-joint 2K26 universal rig (UNIVERSAL_RIG.md) with the
  inverted-bind-pose frame problem — any FK must conjugate clip rotations by
  the frame change; root-motion (positions only) validates exactly.
- **In-house studies:** Gang Beasts active-ragdoll Unity project (COM
  tracking, `Balancing()`, `StandUp()`, leg-stepping cycle) and Human Fall
  Flat decompile, both already in `~/workspace/bannon-movement/study-*/`.

**Diagnosis in one line:** Bannon's body is driven by *springs pulling
toward clip targets in open loop*, with no balance controller and no
separation between "the animation says" and "the physics body does". That is
precisely the gap Euphoria/DMS fills — and precisely what the open
active-ragdoll + SIMBICON stack fills. The movement lane's numbers are the
baseline the foundation must beat.

## 3. The candidates, researched

Scoring key (used in §4): **Wrestling fit** = grappling, throws, falls,
selling, weight shift. **Phone perf** = can it run in a browser on a phone.
**License** = usable or not. **Effort** = to integrate, not to invent.

### 3.1 Active ragdoll — the core pattern (OPEN, multiple implementations)

**Mechanism.** A physically simulated ragdoll (rigid bodies + joints) is
continuously driven toward an animated target pose by joint motors
(PD/PID controllers). The animation is the *intent*; the physics is the
*body*. Forces (hits, throws, trips) deform the motion and the motors pull
it back — so characters react instead of playing canned falls, but still
perform intended motion. The canonical architecture is **twin-body**: a
kinematic "ghost" skeleton plays the animation; the physical ragdoll tracks
it. Strength per joint is a dial: full strength = animated; zero = limp
ragdoll; in-between = stagger, sell, fatigue. Naughty Dog (Uncharted 4)
found naive physics-on-animation "was pretty terrible" until physics was
driven *from* animation predictably — the constraint is "physics tracks
animation, never open-loop on gameplay poses" (gamestack T3 research doc,
adversarially verified).

**Shipped in:** Overgrowth (§3.4), Gang Beasts, Human Fall Flat, Totally
Accurate Battle Simulator (TABS), Half Sword (§3.9), and as a component in
every modern engine's physics-animation stack.

**Open implementations found (GitHub-first, verified live 2026-11-20):**

| Repo | Stars | License | Language / engine | What it is |
|---|---|---|---|---|
| `hobogalaxy/UnityActiveRagdoll` | 272 | MIT | C# / Unity | From-scratch PID active ragdoll. `AnimationFollowing.cs` (PID applies forces to make the ragdoll follow the static animator), `MasterController.cs` (3rd-person logic; keeps the static animator from drifting from the ragdoll), `SlaveController.cs` (loosens ragdoll strength on collision). **Canonical upstream** — `ashleve/ActiveRagdoll` is the same project (identical stats/description; its README links to hobogalaxy's scripts). |
| `sergioabreu-g/active-ragdolls` | 367 | Apache-2.0 | C# / Unity 2020.1 | Twin-body + **modules**: AnimationModule (joint targets from animated bones + IK for arms/look), PhysicsModule (balance modes: UPRIGHT_TORQUE, MANUAL_TORQUE, STABILIZER_JOINT, FREEZE_ROTATIONS, NONE), GripModule, InputModule, CameraModule. Solver iterations 12 / velocity 4, max angular velocity 50. Cleanest architecture of the set. **Cloned to `sources/sergioabreu-g_active-ragdolls/` (7.9 MB).** |
| `EggyStudio/Unity.Humanoid.ActiveRagdoll` | 5 | — (check) | C# / Unity | PD controller + ConfigurableJoints; weakens on collisions, then recovers. Small, readable. |
| `tigershan1130/UE5-active-ragdoll-with-floating-capsule` | 28 | — (check) | UE5 | Floating-capsule physical character controller + physical-animation active ragdoll. Directly relevant to the UE5 lane. |
| `Sohojoe/ActiveRagdollStyleTransfer` etc. | 147 | — | Unity ML-Agents | RL-trained active ragdolls (locomotion style transfer, assault course, controllers). Research-grade; training cost is the catch. |
| `R3X-G1L6AME5H/Godot-Active-Ragdolls` (86★), `CBerry22/Active-Ragdoll---Physics-Animations-in-Godot-4.0` (157★), `PiCode9560/Godot-4-Active-ragdoll` (42★) | — | — | Godot 4 | Same pattern in Godot; useful as second opinions, not needed for Bannon's stack. |

**Web / Rapier-specific (the ones that matter most for Bannon NOW):**

| Repo | Stars | License | What it is |
|---|---|---|---|
| `mattvb91/rapierjs-ragdoll` | 24 | **None — reference only, do not copy code** | RapierJS + Three.js ragdoll, GLTF bone sync (`src/Ragdoll.ts`, 10 bodies, bone-name mapping, stores initial bone world quaternions — "very important otherwise your mesh will be twisted"). Live demo at mavon.ie. **Cloned to `sources/mattvb91_rapierjs-ragdoll/` (1.1 MB).** |
| `epol1/trr` | 0 | **None — reference only, do not copy code** | Three.js + Rapier 0.21 ragdoll for skinned/rigged meshes, with a superb `docs/ragdoll-physics.md` **audit doc**: explicit joint attachment frames (fixes twisted elbows/knees), native per-axis angular limits (D6 envelope — replaced a twitchy custom limiter), CCD by default + 120 Hz substeps (≤4 slices), bone sync sorted by hierarchy / root drivers translated, descendants keep bind translations. Deterministic validation: 1.28–1.90 mm peak anchor separation over 5 s, incl. an 80 m/s impact; resting ragdoll sleeps fully. **Cloned to `sources/epol1_trr/` (3.0 MB).** This audit is the single most useful Rapier document found — it names every failure mode Bannon's brick has hit (twitching, launch, anchor separation). |
| `pemmyz/js_rapier_ragdoll_v1` | 1 | — | Tiny single-file Three.js + rapier3d-compat ragdoll demo. |

**Rapier's own motor API (grounded in Rapier docs, rapier.rs):** spherical,
revolute, and prismatic joints support joint motors, simulated with a PD
controller: `configureMotorPosition(targetPos, stiffness, damping)`,
`configureMotorVelocity(targetVel, factor)`,
`configureMotor(targetPos, targetVel, stiffness, damping)`, plus
`configureMotorModel()` — `MotorModel.ForceBased` is the right model for
position motors (the default `AccelerationBased` suits velocity motors).
This is the exact mechanism the foundation uses: **the clip system already
drives Rapier motors; the fix is driving them from a balanced twin-body
target instead of from open-loop springs.**

### 3.2 SIMBICON — the balance controller (OPEN, paper + web implementation)

**Mechanism.** Yin, Loken, Van de Panne, "SIMBICON: Simple Biped Locomotion
Control", SIGGRAPH 2007: a finite-state machine (stance/swing phases) where
each state sets PD-controller targets for the joints, plus **foot placement
computed from COM position and velocity** — the swing foot is placed where
the body is falling toward, which is what makes the walker balance instead
of toppling. Small parameter set (the SimbiconJS port lists ~13: `cde/cdo`
COM offsets, `cve/cvo` COM velocity gains, `swhe/swho` swing-hip, `swke/
swko` swing-knee, `stke/stko` stance-knee, `ankle`, `tor`, `dt`). It is the
standard textbook answer to "make a simulated biped walk without falling
over," and the UE-forum active-ragdoll author (Nov 2026) cites SIMBICON and
capture points as the papers that cracked their implementation.

**Implementations:** `mfirmin/SimbiconJS` (MIT, JavaScript, Ammo.js/Bullet
physics, 2D biped, live demo; **cloned to
`sources/mfirmin_SimbiconJS/`, 3.0 MB** — `static/simbicon.js`,
`static/coach.js`, `static/human.js`); `chengx-coding/simbicon2d-unity`
(Unity port); `momo55555/SimbiconPlatform` (OpenGL/PhysX3);
`Gyoofe/SimbiconRL` (RL variant). Bannon's LIFTPHYS **already uses SIMBICON
PD** — this layer is an extension of in-hand work, not a new dependency.

**Wrestling fit:** SIMBICON is a *locomotion* controller (walk/run). For
wrestling it covers the ring walk, the approach, the recovery after a bump —
i.e. exactly the broken movement. It does not do grappling; grappling lives
in Layer A (motors + strength modulation) and the clip system.

### 3.3 Motion Matching — locomotion selection (OPEN reference code; BUILT INTO UE5)

**Mechanism.** Instead of a hand-built state machine, keep a database of
mocap frames, each tagged with a feature vector (future trajectory +
foot positions/velocities + hip velocity — Holden's locomotion vector is 27
numbers in the character's local frame). Every few frames, build a query
from the desired trajectory (spring-damper prediction of the stick) plus the
current pose, find the nearest database frame by weighted squared distance,
and jump there with a short blend (0.25 s crossfade in Clavet's version;
inertialization in later ones). "Look at all mocap and jump at the best
place," switching several times a second. (Simon Clavet, Ubisoft Montreal,
GDC 2016, "Motion Matching and the Road to Next-Gen Animation", shipped in
*For Honor*; Naughty Dog GDC 2021, *The Last of Us Part II* — locomotion,
traversal, melee, cover.)

**Cost:** vanilla motion matching needs >0.5 GB of clip+metadata and scales
linearly with data. **Learned Motion Matching** (Holden, Kanoun, Pérez,
SIGGRAPH 2020) replaces the database and search with small neural networks,
compressing a 590 MB controller to ~17 MB, ~8.5 MB after 16-bit quantization
(~70×), while preserving behaviour.

**Open implementations:** `orangeduck/Motion-Matching` (945★, MIT —
Daniel Holden's own example code for "Code vs Data Driven Displacement",
with Motion Matching and Learned Motion Matching; `controller.cpp`,
search in `database.h`; web demo via Emscripten; training scripts
`train_decompressor.py` / `train_stepper.py` / `train_projector.py`; data
from `ubisoft/ubisoft-laforge-animation-dataset`, CC BY-NC-ND 4.0);
`JLPM22/MotionMatching` (610★, Unity); `nashnie/MotionMatching` (392★);
`dreaw131313/MotionMatchingByDreaw` (353★, Unity);
`GuilhermeGSousa/godot-motion-matching` (256★, Godot 4 plugin);
`pau1o-hs/Learned-Motion-Matching` (173★, neural generative model).

**UE5 built-in (the important one for later):** UE 5.4 shipped
production-ready motion matching via the **PoseSearch plugin** (pose
database, query, search) + **MotionTrajectory** component (trajectory
prediction) + **Chooser** framework (discrete selection: which database for
which context) + **Motion Warping** (retarget the matched motion to exact
gameplay constraints). Fortnite's locomotion runs on it. Enable the
PoseSearch plugin → Pose Search Schema (what "match" means) → Pose Search
Database (candidate animations) → Motion Matching node in the AnimGraph.
(Epic docs via Paddy Walker, UE 5.1+ update; mocaponline guide; strayspark
UE 5.7 tutorial.) Bannon's UE lane runs 5.8.2 — this is available now, no
purchase, no plugin to write.

**Wrestling fit:** motion matching is a *locomotion* system. For Bannon it
replaces the idle/walk/run state machine — the exact phases where the
diagnosis shows the worst numbers — and it can draw from Bannon's own clip
library (973 clips; a locomotion subset is small, dodging the 0.5 GB
problem). It does not do moves; moves stay clip-driven.

### 3.4 Overgrowth / Wolfire — the indie proof (GDC 2014)

David Rosen, "An Indie Approach to Procedural Animation", GDC 2014
Animation Bootcamp: build character movement from **very few keyframes**
(~13 total for Overgrowth, per the symbios-avatar locomotion playbook's
citation) blended with Newtonian physics, instead of many hand-made
animations. "Do the character's physics first (just a ball), then match the
animation to it." Combat breaks into small pieces rather than 5-second mocap
finishers; a hit character goes ragdoll *at the correct point*, and while in
ragdoll "they're not just like limp noodles — they're trying to protect
themselves and flail around if they're falling too far" (PC Gamer interview).
Shipped in Overgrowth (2017), Receiver, Black Shades, Lugaru. **Lesson for
Bannon:** few-keyframe + physics is a *proven* way to get lively combat
without a mocap library — and Bannon has the opposite problem (973 clips,
no physics body under them). The fix direction is the same: physics first,
animation matched to it.

### 3.5 DReCon — motion matching + RL physics tracking (PAPER, no official code)

Bergamin, Clavet, Holden, Forbes, "DReCon: Data-Driven Responsive Control of
Physics-Based Characters", SIGGRAPH Asia 2019 (ACM TOG 38(6), Art. 206).
Two-step: (1) a kinematic controller built with motion matching generates
natural motion from unstructured mocap; (2) reinforcement learning trains a
simulated-character controller to track the *entire distribution* of motion
the kinematic controller can generate — joint angles from the kinematic
motion provide open-loop PD targets, and the learned feedback policy keeps
balance. Result: a fully simulated character that is responsive to user
input, natural-looking, and cheap at runtime (performance breakdown on an
Intel Xeon E5-1650 v3 in the paper). Ubisoft's own summary: "simulated human
characters learn to move around and balance from precisely controllable
motion capture examples." **No official code release.** Community
reimplementation `AliBharwani/Drecon` (133★, MIT, C#/Unity) exists but is
**1.5 GB** — not cloned (quota). **Verdict:** the *architecture* is the
reference design for Bannon's end state (motion matching → PD targets →
learned/hand-tuned balance policy), but RL training is out of scope for the
web game now. The hand-tuned version of step 2 is SIMBICON (§3.2).

### 3.6 DeepMimic / AMP / PHC — RL motion imitation (OPEN, research-grade)

- **DeepMimic** (Peng et al., SIGGRAPH 2018): motion imitation with deep RL.
  `xbpeng/DeepMimic` (3,133★, MIT, C++/Bullet + Python). Trains a simulated
  character to imitate a reference clip, including get-ups, flips, and
  terrain traversal.
- **AMP** (Peng et al., SIGGRAPH 2021): Adversarial Motion Priors — a
  discriminator rewards style-matching, so no hand-designed reward per skill.
  `escontra/AMP_for_hardware` (855★); IsaacLab ports exist.
- **PHC / related** (Luo et al.): physics-based humanoid control from
  video/mocap; `hongsukchoi/VideoMimic` (848★, CoRL 2025 Best Student Paper).

**Verdict:** the state of the art for "make a simulated body move like the
reference," but all of them need GPU training runs, a training harness
(Isaac Gym/Lab or MuJoCo), and produce policies that then need a runtime.
**Not the web foundation now.** They are the long-term UE5 research
direction if Mars ever wants learned controllers — and DReCon (§3.5) is the
game-shaped version of the same idea.

### 3.7 Unreal Engine 5 built-ins — the UE5 foundation (NO PURCHASE)

UE 5.x ships the whole active-ragdoll stack as engine features (verified
against UE 5.8 headers in the `ue-physics-animation` skill doc, and Epic's
own docs):

| Engine feature | What it does | Bannon use |
|---|---|---|
| **Physical Animation Component** | Motors drive simulated bodies toward the animated pose — the engine's built-in active ragdoll. `Set Target Local Transforms From Pose Snapshot` feeds it a pose. | The UE5 Layer A. |
| **Physics Control Component** (5.1+) | Profile-driven ragdoll / drive-to-animation; what the 5.8 Game Animation Sample uses. Full ragdoll + controllable stiffness + clean recovery. | The UE5 Layer A (newer API). |
| **AnimDynamics node** | Cheap spring simulation for bone chains (hair, pouches, capes) — no Physics Asset needed. | Secondary motion (2K26's `Hair_b*` / `Ct_sim_*` chains). |
| **Rigid Body node** | Simulates the Physics Asset inside the AnimGraph, with collision. | Secondary motion that must collide. |
| **Pose Search / Motion Matching** (5.4+, production) | §3.3. | The UE5 Layer C. |
| **Control Rig + Locomotor + Full Body IK** | Procedural pose generation: Locomotor computes footstep targets, FBIK bends the knees to reach them. | The UE5 Layer B (procedural balance). |
| **Game Animation Sample** (free on Fab) | Complete Physics-Control ragdoll with **motion-matched get-ups** (`SandboxCharacter_Mover_Ragdoll`, `BP_MovementMode_Ragdoll`, `CHT_GetUpMontages`, `E_RagdollInjuryState`) + six `PA_Echo_*` physics assets driving Rigid-Body secondary motion. | The reference implementation the UE lane should start from. |
| **Motion Warping** | Warps matched motion to exact gameplay constraints (reach a point, face a target). | Move targeting (e.g. land a move at the opponent's exact position). |

**The exact recipe (Epic Developer Community Forums, Nov 2026 — "How I
spent weeks fighting UE5 physics to create a GTA 4 / RDR2 style Active
Ragdoll"):** never switch to a passive ragdoll — the body is ALWAYS
simulated; kinematics (Control Rig) drives the goals, physics (motors)
drives the weight. Pipeline: (1) capsule + movement (ALS v4), mesh/capsule
collision disabled (else "rocket effect"); (2) Control Rig in the AnimBP —
Locomotor for footstep targets, FBIK for knees; (3) Pose Snapshot right after
the Control Rig ("CR_Pose"); (4) Physical Animation Component fed the
snapshot via `Set Target Local Transforms From Pose Snapshot`; (5) Physics
Asset angular drives do the work. Locomotor settings for human bipeds:
BobOffset −3.0, BobStiffness 150, BobDamping 0.9, LeadAmount 3.0,
OrientToGroundPitch/Roll −0.3, Airborne Step 0.35, Step Height 8.0.
Pitfalls named: the "rocket butt" (manual Add Force on the pelvis in Tick),
the "carousel bug" (twisted bones — disable collisions between neighbouring
bones in the Physics Asset), mesh detaching from the capsule. The author
cites Capture Points and SIMBICON as the papers that cracked it.
(Full forum post not fetched — `browser.open` failed on that URL; the above
is from the search-result excerpt, which carried the complete pipeline. The
UE lane should re-open the thread before building.)

### 3.8 Cascadeur — the modern Endorphin successor (OFFLINE AUTHORING, freemium)

Nekki's Cascadeur (launched 2019, current 2026.2) is the closest living
equivalent to Endorphin: standalone, **runs entirely locally** (no credits,
no cloud), AI-assisted + physics-based character animation. AutoPosing
(neural net infers a full pose from a few control points), AutoPhysics
(adjusts your keyframes so centre of mass and ballistic arcs behave
physically between contacts, keeping your timing), AI inbetweening (fills
frames between key poses, up to 89 frames), ragdoll physics with
character/prop interaction, animation unbaking (turns baked mocap back into
editable keyframes), BVH import, and (paid) Live Link for Unreal Engine.
Exports FBX, Collada, USD, glTF on paid tiers. **Pricing (2026): Free** =
full toolset, non-commercial, **exports .casc only**; **Indie ~$19/month or
$96/year** (revenue under $100k, full export); **Pro ~$49/month or $396/year**
(+ retargeting, unlimited commercial). **Verdict:** the right tool if Mars
ever wants to *author* new physically-plausible clips offline (e.g. fix a
move that looks weightless, or generate get-up variations). It is NOT a
runtime system and does NOT replace Euphoria at runtime. No spend without
Mars's word; the free tier is enough to evaluate. (Note: Bannon's clip
library comes from real 2K26 mocap, so Cascadeur is a nice-to-have, not a
need.)

### 3.9 Precedents — physics-combat games (what shipped, what it cost)

- **Gang Beasts** (Boneloaf, 2017): floppy active-ragdoll brawling; Unity
  ConfigurableJoints. Already studied in-house (decompile + active-ragdoll
  project in `~/workspace/bannon-movement/study-gangbeasts/`).
- **Human Fall Flat** (No Brakes, 2016): physics puzzle platformer, direct
  limb control. Already studied in-house
  (`~/workspace/bannon-movement/study-hff/`).
- **Toribash** (Nabi Studios, 2006): turn-based physics fighting — the
  original "wrestling by ragdoll" proof; joint-state control, no canned
  moves.
- **Half Sword** (Half Sword Games, UE5, Early Access Jan 30 2026): full
  physical simulation as the main mechanic — mouse-driven weapons, active
  ragdoll bodies, HEMA-informed combat. 20,000+ concurrent players at
  launch, 400,000+ Steam wishlists — but **"mixed" reviews citing a bad
  ragdoll system and very poor optimisation**, and reviewers note the physics
  is computationally demanding and struggles with multiple combatants, with
  awkward/inelegant poses. **The cautionary tale:** full-physics combat
  without an animation-tracking layer reads as clumsy and costs too much
  performance. Bannon's twin-body design (animation intent + physics body)
  is the answer to exactly this failure.
- **TABS** (Landfall, 2019): PID-driven active ragdolls; the stated
  inspiration for `hobogalaxy/UnityActiveRagdoll`.

### 3.10 Unity PuppetMaster — the paid reference (NOT for Bannon's stack)

RootMotion's PuppetMaster (Pärtel Lang, creator of Final IK; v1.5, Apr 10
2026, 66 MB, Unity Asset Store) is the best-known commercial active-ragdoll
asset: one-click biped ragdoll creation, visual collider/joint-limit
editing, procedural behaviours, partial ragdolls, VR physical interaction,
and a **Baker** tool that records ragdoll simulation to Humanoid/Generic/
Legacy animation clips (i.e. it can *produce* clips the way Endorphin did).
"No known limitations with mobile platforms." It is Unity-only and paid
(price not verified in this pass — the Asset Store page did not expose it
in the fetch). **Verdict:** not usable for Bannon (Three.js/Rapier now,
UE5 later), but it is the commercial benchmark for what "good" looks like,
and its Baker concept — bake the physics result back into clips — is worth
stealing as a *pipeline* idea (bake once, play cheap).

## 4. Evaluation against Bannon's needs

Scores are 1–5 (5 = best). "Phone perf" = can it run in a phone browser at
60 Hz with 2 wrestlers + crowd. "Effort" = integration effort (5 = drop-in).

| Candidate | Wrestling fit | Phone perf | License | Effort | Web now? | UE5 later? |
|---|---|---|---|---|---|---|
| **Active ragdoll (twin-body + Rapier motors)** | 5 — throws/falls/sells are exactly what it does; strength dial = selling/fatigue/KO | 4 — 2 bodies × ~15 rigid bodies is cheap in Rapier WASM; trr validates 120 Hz substeps | 5 — MIT/Apache refs; Rapier is Apache-2.0/MIT | 4 — motors already exist in the engine; needs the ghost skeleton + balance | **YES — Layer A** | Yes — Physical Animation / Physics Control Component |
| **SIMBICON balance** | 4 — locomotion + recovery; not grappling | 5 — a dozen PD targets + one foot-placement calc per step | 5 — MIT web port; paper is public | 4 — LIFTPHYS already has SIMBICON PD | **YES — Layer B** | Yes — same math, or Locomotor |
| **Motion matching** | 3 — locomotion only; moves stay clip-driven | 3 — search is cheap for a small DB; memory is the cost (small DB = fine) | 5 — MIT reference; UE5 built-in | 3 — needs a feature DB built from Bannon's clips | Later — after A+B | **YES — Pose Search, built-in** |
| **DReCon (architecture)** | 5 — the full answer | 3 — low runtime cost, but needs a trained policy | 2 — paper only; 1.5 GB community port | 1 — RL training pipeline | No | Research direction |
| **DeepMimic / AMP** | 4 — imitation incl. get-ups/flips | 2 — policy inference is fine, training is not | 5 — MIT | 1 — GPU training + harness | No | Research direction |
| **Euphoria** | 5 — the reference standard | n/a — never ran on phones in a browser | 1 — closed, unlicensable | 1 — cannot obtain | **NO** | **NO** |
| **Endorphin** | 4 — offline stunt/fall authoring | n/a — offline tool | 2 — LE is free but export-disabled, non-commercial | 2 — can't get motion out | Study only | Study only |
| **Cascadeur** | 4 — offline clip fixing/authoring | n/a — offline tool | 3 — free tier export-locked; paid ~$19/mo | 4 — exports FBX/glTF | Optional (authoring) | Optional (Live Link) |
| **Havok Behavior** | 3 — FSM + blend trees | n/a | 1 — discontinued, closed | 1 | No | No |
| **PuppetMaster** | 5 — best commercial active ragdoll | 4 — "no known mobile limitations" | 2 — paid, Unity-only | 1 — wrong engine | No | No |
| **Half Sword approach (full sim, no tracking)** | 3 — proves the failure mode | 1 — poor optimisation, struggles with multiple combatants | n/a | 2 | **NO — anti-pattern** | **NO — anti-pattern** |

**The deciding facts:** (a) Euphoria/Endorphin/Havok are unobtainable, so
the foundation *must* be the open equivalents — and the open equivalents
are the same mechanisms, documented in papers and shipping code. (b) The
web engine already runs Rapier with joint motors; the missing pieces are
the ghost skeleton, the balance controller, and the per-joint strength
dial — all small, all pre-made in reference. (c) UE5 ships the entire
foundation built-in, so the UE5 lane has zero licensing risk and a free
reference sample.

## 5. Recommendation — the foundation layer, concretely

### 5.1 The layering contract (what owns what)

```
TOP (ours — untouched, sits on the foundation)
  LIFTPHYS ......... muscle fatigue, struggle-lift, selling
  Clip system ...... 973 clips = the behaviour library (Euphoria's "behaviours")
  Movement brick ... rebase + stiffness + root feedforward (v1.0.8+)
  AI / input ....... what the wrestler TRIES to do
        │  (targets: joint angles, root velocity, strength 0..1)
        ▼
FOUNDATION (new — the industry-standard layer)
  A. Twin-body active ragdoll
       ghost skeleton plays clip → Rapier joint motors (PD, ForceBased)
       → physical ragdoll. Per-joint strength dial.
  B. Balance controller (SIMBICON FSM)
       foot placement from COM velocity · torso-upright PD · get-up FSM
       Runs UNDER A: it corrects the ghost's root + step targets so the
       motors always have a balanced target to track.
  C. Motion matching (later)
       picks WHICH locomotion clip the ghost plays, by pose+trajectory search
        │  (torques / motor targets)
        ▼
BOTTOM (already there)
  Rapier world ..... rigid bodies, joints, contacts, ring, ropes
  Three.js ......... skinned mesh follows physics bodies (bone sync)
```

**The rule that fixes the limp ragdoll:** the physics body NEVER tracks a
raw clip pose in open loop. It tracks the *ghost*, and the ghost is
balance-corrected before the motors ever see it. That is the exact
difference between Bannon today (springs → launch/ragdoll) and Euphoria,
DReCon, PuppetMaster, and the UE5 recipe — all four put a controller
between the animation and the body.

**Mapping to Bannon's broken numbers:**
- Crouch-shuffle (pelvis 0.377 m vs 0.88 m target) → Layer B's stance
  controller holds pelvis height via the ghost + upright torso PD; the
  motors have a force budget, so the body *stands* instead of sagging.
- Servo error 0.457 m mean in walk → twin-body tracking error is the
  metric every reference implementation optimizes; trr's audit shows
  sub-2 mm anchor separation is achievable with explicit joint frames +
  native angular limits + CCD.
- Torso lean 43.7° mean → upright-torque / stabilizer-joint balance mode
  (sergioabreu-g PhysicsModule ships four balance modes to try).
- Foot slide 1.03–1.24 m/s → SIMBICON foot placement puts the foot where
  the body is going, and stance-foot pinning comes from the *balance*
  controller, not from a pin fighting the entrance slide (the v1.0.7
  footPin suspect).
- THE LAUNCH (root 19.36 m, pelvis 10.83 m) → motors are solved *inside*
  the Rapier solver as implicit PD constraints (they cannot ring however
  stiff they are, and saturate gracefully) instead of explicit springs
  integrated outside it; plus the ghost is clamped to the physical body
  (MasterController pattern: the animator can't move too far from the
  ragdoll).
- Grapple ragdoll → per-joint strength dial: a throw *lowers* strength on
  the thrown body (SlaveController pattern: loosen on collision/impact),
  then the get-up FSM (Layer B) brings it back — selling instead of
  collapsing.

**Start with the most broken thing:** locomotion (idle/walk/run). Land
Layer B (balance) + Layer A (twin-body motors) for locomotion only, against
the BEFORE_NUMBERS baseline, before touching strikes/grapples. The movement
lane's harness (`fix/harness/`, `fix/repro/`) is the measurement rig.

### 5.2 Web integration sketch (Three.js + Rapier) — sketch, not a build

Parent lane owns the build. New brick: `BANNON_ACTIVERAGDOLL.js` (follows
the `BANNON_MOVEMENT.js` brick pattern), injected the same way.

1. **Ghost skeleton.** Clone the wrestler's skinned-mesh skeleton a second
   time, invisible, driven by the existing clip player (same clip, same
   time). This is the "animated body" of sergioabreu-g's
   `ActiveRagdoll.cs` (`AnimatedBones` vs `Joints`/`Rigidbodies`) and the
   "static animator" of hobogalaxy's `MasterController.cs`. The ghost is
   the ONLY thing the clip system drives directly from now on.
2. **Physical ragdoll.** One Rapier rigid body per major segment (~15:
   pelvis, torso, chest, head, upper/lower arms ×2, hands ×2, thighs ×2,
   shins ×2, feet ×2), capsule colliders sized from the 175-joint rig's
   bind measurements (UNIVERSAL_RIG.md: thigh 0.437 m, shin 0.485 m, upper
   arm 0.282 m, forearm 0.281 m). Build pattern from
   `mattvb91_rapierjs-ragdoll/src/Ragdoll.ts` (bone-name mapping +
   stored initial bone world quaternions) and `epol1/trr/src/
   RagdollBuilder.ts` + `JointConstraints.ts`.
3. **Joints.** Revolute (hinge: elbow, knee) + spherical (shoulder, hip)
   impulse joints with **explicit attachment frames on both bodies**
   (trr audit finding #1 — one shared axis twists elbows/knees), native
   per-axis angular limits (`RapierAngularLimits.ts` pattern — a D6
   envelope, not a custom limiter), rest-angle offsets in the joint
   reference frame. Disable contacts between connected/adjacent bodies
   (trr; also the UE forum's "carousel bug" fix).
4. **Motors.** Every joint gets a Rapier motor in `ForceBased` model.
   Each frame: read the ghost's local joint angle → `configureMotorPosition
   (targetAngle, stiffness, damping)`. Stiffness per joint = base ×
   strength dial, where the strength dial is driven by LIFTPHYS fatigue
   (fresh = 1.0, gassed = ~0.4, KO/sell = ~0.05) and by impact events
   (SlaveController pattern). This is the seam where LIFTPHYS plugs into
   the foundation without being rewritten.
5. **Balance (Layer B).** A SIMBICON FSM (`mfirmin/SimbiconJS`'s
   `static/simbicon.js` as the reference — same PD-controller structure,
   same ~13 parameters) running on the ghost: each step, compute the
   swing-foot target from COM position + velocity; stance leg holds
   pelvis height; torso PD keeps the chest upright. The FSM outputs
   *corrected ghost root + foot targets*, which the motors then track.
   Get-up: a small FSM (prone → kneel → stand) driven by the same motors
   at reduced strength, as in the Gang Beasts study's `StandUp()` and
   the Game Animation Sample's motion-matched get-ups.
6. **Bone sync.** Physics bodies → skinned-mesh bones each frame, sorted
   by hierarchy, root drivers translated, descendants keeping bind
   translations (trr audit finding — copying physics anchor error into
   every bone's local translation was a bug). Mind the inverted
   GLB bind pose (UNIVERSAL_RIG.md): sync through the same frame
   conjugation the FK bake needs.
7. **Stepping.** Rapier world at 120 Hz substeps with CCD on (trr's
   validated config: ≤4 slices during fast motion, catch-up bounded to
   12 ticks, invalid frame time rejected). Two wrestlers × 15 bodies is
   ~30 dynamic bodies — well within phone budgets.
8. **Guards (from the reference failures).** Clamp ghost↔body separation
   (MasterController); never apply manual Add Force/Torque to the pelvis
   in Tick ("rocket butt"); gate ALL of it on combat-live
   (`window.__combatLive`, per LANDING_PLAN.md's match-gate finding —
   the entrance choreography must not fight the physics); keep rebase +
   stiffness always-on as today.

### 5.3 UE5 integration sketch (later, built-in — no new code to write first)

1. Enable **Pose Search** + **Motion Trajectory** + **Chooser** plugins;
   build a Pose Search Schema/Database from the retargeted locomotion
   clips (the 2K26 rig retargets onto the Lyra mannequin skeleton first —
   Phase 2/3 work).
2. Add a **Physical Animation Component** (or Physics Control Component)
   to the wrestler character; feed it the AnimBP pose via Pose Snapshot
   after the Control Rig, per the Nov 2026 forum recipe (§3.7).
3. **Control Rig + Locomotor** for procedural footstep targets, FBIK for
   knees; Locomotor biped settings from §3.7 as the starting point.
4. Build the **Physics Asset** on the 175-joint rig (bodies on the bones
   that simulate; neighbouring-bone collisions disabled).
5. Use the **Game Animation Sample** (free on Fab) as the working
   reference — its ragdoll + motion-matched get-ups are the closest
   thing to a shipped Euphoria-style controller available for free.
6. LIFTPHYS fatigue → Physics Control profile stiffness (the same
   strength-dial seam as the web sketch).

### 5.4 What NOT to do

- **Do not build a from-scratch Euphoria clone.** Mars's word is needed
  first (task §4), and the open stack above covers the mechanisms.
- **Do not buy anything** (PuppetMaster, Cascadeur Pro, Havok) without
  Mars's word. Nothing in the recommendation requires a purchase.
- **Do not chase Endorphin** as a pipeline: the Learning Edition cannot
  export, and the full version is unsold. If offline physics-authored
  clips are ever needed, evaluate Cascadeur's free tier first.
- **Do not go full-simulation (Half Sword style)** with no animation
  tracking — it shipped "mixed" for exactly the ragdoll/optimisation
  reasons Bannon is trying to escape.
- **Do not replace LIFTPHYS, the clip system, or the movement brick.**
  They sit on top; the foundation is underneath.
- **Do not copy code from the no-license repos** (`mattvb91/rapierjs-
  ragdoll`, `epol1/trr`): study them, reimplement the patterns. The MIT
  (SimbiconJS, hobogalaxy, orangeduck) and Apache-2.0 (sergioabreu-g)
  repos are usable with attribution.

## 6. Sources

### GitHub (searched first, per the pre-made-parts rule; all verified live 2026-11-20 via `gh`)

| Repo | Stars | License | Note |
|---|---|---|---|
| github.com/hobogalaxy/UnityActiveRagdoll | 272 | MIT | PID active ragdoll (canonical upstream of ashleve fork). NOT cloned — execution-risk flag fired on the clone call (see §7); README + LICENSE only in `sources/ashleve_ActiveRagdoll/`. |
| github.com/ashleve/ActiveRagdoll | 272 | MIT | Same project as above (identical stats/description; README links to hobogalaxy scripts). |
| github.com/sergioabreu-g/active-ragdolls | 367 | Apache-2.0 | Twin-body + modules + balance modes. Cloned. |
| github.com/mattvb91/rapierjs-ragdoll | 24 | **None** | RapierJS + Three.js ragdoll, GLTF bone sync. Cloned (reference only). |
| github.com/epol1/trr | 0 | **None** | Three.js + Rapier 0.21 ragdoll + audit doc. Cloned (reference only). |
| github.com/mfirmin/SimbiconJS | 5 | MIT | Web SIMBICON (Ammo.js). Cloned. |
| github.com/orangeduck/Motion-Matching | 945 | MIT | Holden's Learned Motion Matching example. README captured; not cloned (133 MB). |
| github.com/xbpeng/DeepMimic | 3,133 | MIT | RL motion imitation. Not cloned. |
| github.com/AliBharwani/Drecon | 133 | MIT | DReCon reimplementation. NOT cloned (1.5 GB). |
| github.com/JLPM22/MotionMatching | 610 | — | Unity motion matching. Not cloned. |
| github.com/nashnie/MotionMatching | 392 | — | "Road to next-gen animation." Not cloned. |
| github.com/dreaw131313/MotionMatchingByDreaw | 353 | — | Unity motion matching. Not cloned. |
| github.com/GuilhermeGSousa/godot-motion-matching | 256 | — | Godot 4 motion matching plugin. Not cloned. |
| github.com/tigershan1130/UE5-active-ragdoll-with-floating-capsule | 28 | — | UE5 active ragdoll + floating capsule. Not cloned. |
| github.com/EggyStudio/Unity.Humanoid.ActiveRagdoll | 5 | — | PD + ConfigurableJoints, weakens on collision. Not cloned. |
| github.com/Sohojoe/ActiveRagdollStyleTransfer | 147 | — | RL active-ragdoll style transfer. Not cloned. |
| github.com/ubisoft/ubisoft-laforge-animation-dataset | — | CC BY-NC-ND 4.0 | Motion data for Learned MM (data only; code is MIT). |
| github.com/johan-p/unreal-claude-template (ue-physics-animation skill) | — | — | UE 5.8 physics-animation decision map + Game Animation Sample reference. |

GitHub searches returning nothing usable: "euphoria natur" (1★ notes repo
only), "endorphin natur" (none), "physical animation controller" (none),
"PuppetMaster ragdoll" (none — it is a paid asset, not on GitHub),
"physical animation unreal" (none), "three.js ragdoll" (none under that
exact phrase — the Rapier repos surfaced under "rapier ragdoll").

### Papers & talks

- Yin, Loken, Van de Panne — "SIMBICON: Simple Biped Locomotion Control",
  SIGGRAPH 2007. http://www.cs.ubc.ca/~van/papers/Simbicon.htm
- Clavet (Ubisoft Montreal) — "Motion Matching and the Road to Next-Gen
  Animation", GDC 2016 (For Honor).
- Holden, Kanoun, Perepichka, Popa — "Learned Motion Matching", SIGGRAPH
  2020. https://theorangeduck.com/page/learned-motion-matching
- Bergamin, Clavet, Holden, Forbes — "DReCon: Data-Driven Responsive Control
  of Physics-Based Characters", SIGGRAPH Asia 2019, ACM TOG 38(6) Art. 206.
  PDF: https://static-wordpress.ubisoft.com/montreal.ubisoft.com/wp-content/uploads/2019/11/13214229/DReCon.pdf
  Project page: https://www.ubisoft.com/en-us/studio/laforge/news/VjEIwquaIyEZZSw5RZI0V/drecon-datadriven-responsive-control-of-physicsbased-characters
- Peng et al. — "DeepMimic: Example-Guided Deep Reinforcement Learning of
  Physics-Based Character Skills", SIGGRAPH 2018.
  Peng et al. — "AMP: Adversarial Motion Priors for Stylized Physics-Based
  Character Control", SIGGRAPH 2021.
- Rosen (Wolfire) — "An Indie Approach to Procedural Animation", GDC 2014
  Animation Bootcamp (Overgrowth). https://www.gamedeveloper.com/art/2014-gdc-animation-bootcamp-speakers
- Bollo — "Inertialization: High-Performance Animation Transitions in Gears
  of War", GDC 2018.
- Naughty Dog (Mach & Zhuravlov) — motion matching in The Last of Us Part II,
  GDC 2021.
- Walker (Epic) — "Motion Matching in Unreal Engine — 5.1+ Update".
  https://attachments.are.na/21833147/cbdf83f4d3d9084c74d77231f09ce1af.pdf?1684120721

### Web sources (what each actually says)

- NaturalMotion announces Euphoria (AWN, 2006-03-14) — DMS, "not based on
  canned data recall, but on fast simulations of the game characters actual
  motor control, muscles and biomechanics."
  http://www.awn.com/news/naturalmotion-announces-euphoria-next-gen-game-platforms
- PSU Interviews NaturalMotion — endorphin bakes, euphoria runs at runtime;
  DMS "started as research on the body movement of animals and humans, at
  Oxford University." https://www.psu.com/news/psu-interviews-naturalmotion/
- "Mind Expansion" (Computer Graphics World, June 2007) — Euphoria =
  Euphoria:Studio + Euphoria:Core; Morpheme integrates with Euphoria.
  https://www.cgw.com/Publications/CGW/2007/Volume-30-Issue-6-June-2007-/Mind-Expansion.aspx
- Euphoria research summary (genezi.io) — Zynga $527M acquisition 2014,
  licensing ceased by 2017. https://research.genezi.io/p/natural-motions-euphoria-real-time
- NaturalMotion (Wikipedia) — founded Nov 2001, Oxford spin-out; DMS =
  real-time simulation of biomechanics + motor control nervous system.
  https://en.wikipedia.org/wiki/NaturalMotion
- Endorphin 2.7.1 Learning Edition (Internet Archive) — "Legacy animation
  software developed by Naturalmotion circa 2006/07. Ceased development in
  2013. Learning edition is intended for students and personal usage under an
  unlimited time trial." https://archive.org/details/NaturalmotionEndorphin2.7.1-LearningEdition
- Natural Motion Endorphin 2.5.2 + 2.7.1 + Tutorials (Internet Archive).
  https://archive.org/details/natural-motion-endorphin
- Endorphin (Wikipedia) — "As of 2014, Endorphin is no longer supported…
  unavailable for purchase." https://en.wikipedia.org/wiki/Endorphin_(software)
- NaturalMotion Releases Endorphin 2.7 (CreativePro, Dec 2006) — eLE has
  "no time restrictions; however, it is motion file export disabled and is
  not to be used for commercial production"; full version $9,495.
  https://creativepro.com/naturalmotion-releases-endorphin-2-7/
- Rockstar on Euphoria in RDR2 (WCCFTech, Oct 2018, quoting Phil Hooker,
  Rockstar North director of technology) — "We use Euphoria specifically to
  enhance the physics-based reactions of both humans and animals and have
  really evolved it on Red Dead Redemption 2."
  https://wccftech.com/rockstar-euphoria-evolved-rdr2/
- RDR2 technical review (zainraza14.github.io) — RAGE + Euphoria blend;
  "the physics of where the bullet hit propagates through a simulated body
  that tries to keep its balance." https://zainraza14.github.io/videoGames/rdr2.html
- Havok (Wikipedia) — "Havok Animation Studio (discontinued)… Havok
  Behavior is a runtime SDK for controlling game character animation at a
  high level using finite-state machines."
  https://en.wikipedia.org/wiki/Havok_Game_Dynamics_SDK
- Havok Behavior Tool (Game Developer, GDC 2006) — HFSMs + blend trees +
  grab/tackle/climbing controllers.
  https://www.gamedeveloper.com/game-platforms/gdc-havok-announces-havok-behavior-tool
- Morpheme/Autodesk partnership (GamesIndustry.biz, Mar 2009) — Morpheme
  2.0 "adds natively integrated physics support"; used by BioWare, Eidos,
  Disney. https://www.gamesindustry.biz/autodesk-naturalmotion-deal-kynapse-and-morpheme-get-to-know-each-other-a-little-better
- Motion Matching (Grokipedia) — Clavet GDC 2016 formulation; Holden's
  27-dim feature vector; search cadence and blend details.
  https://grokipedia.com/page/Motion_Matching
- Ubisoft on Choreograph / Learned Motion Matching (Ubisoft News) — memory
  compression "up to 30 times"; "has not yet been integrated into a shipped
  game." https://news.ubisoft.com/en-us/article/27176jslYNMPt7vBfCaRQ1
- Motion Matching in UE 5.7 / Pose Search (StraySpark) — "Motion Matching
  is how Fortnite's locomotion works, it ships production-ready in UE 5.7."
  https://www.strayspark.studio/learn/tutorials/motion-matching-ue5-first-pose-search-database
- Motion Matching guide (MoCap Online) — UE 5.4 PoseSearch + Chooser +
  Motion Warping; ragdoll blending guide (blend weight 0→1 over 0.1–0.3 s).
  https://mocaponline.com/blogs/mocap-news/motion-matching-games-guide
  https://mocaponline.com/blogs/mocap-news/ragdoll-physics-animation-guide
- UE5 GTA4/RDR2-style Active Ragdoll recipe (Epic forums, Nov 2026) —
  Control Rig + Locomotor + Pose Snapshot + Physical Animation Component;
  "never switch to a passive ragdoll."
  https://forums.unrealengine.com/t/how-i-spent-weeks-fighting-ue5-physics-to-create-a-gta-4-rdr2-style-active-ragdoll-and-the-exact-blueprint-to-do-it/2851065
  (Search excerpt only — full-page fetch failed; re-open before building.)
- Rapier Joints user guide — motors are PD controllers;
  `configureMotorPosition(targetPos, stiffness, damping)` etc.
  https://rapier.rs/docs/user_guides/javascript/joints/
- Rapier ImpulseJoint Motors tutorial (sbcode.net) — use
  `MotorModel.ForceBased` with `configureMotorPosition`.
  https://sbcode.net/threejs/physics-rapier-impulsejoint-motors/
- Cascadeur 2026.1 / 2026.2 (CG Channel) — Root Motion / Motion Generation,
  Live Link for UE5, animation layers, BVH import.
  https://www.cgchannel.com/2026/04/nekki-releases-cascadeur-2026-1/
  https://www.cgchannel.com/2026/08/nekki-releases-cascadeur-2026-2-with-animation-layers/
- Cascadeur review/pricing 2026 (aisotools / 3dxdev) — Free = .casc export
  only; Indie ~$19/mo; Pro ~$49/mo.
  https://aisotools.com/blog/cascadeur-review-2026
  https://3dxdev.com/assets/cascadeur-free-keyframe-animation-software/
- PuppetMaster (Unity Asset Store) — v1.5, Apr 10 2026, 66 MB; "Advanced
  active ragdoll physics… from the creator of Final IK."
  https://assetstore.unity.com/packages/tools/physics/puppetmaster-48977
- RootMotion FAQ — PuppetMaster vs Final IK; Baker tool records IK/ragdoll
  to clips. https://rootmotion.freshdesk.com/support/solutions/articles/77000057785-faq
- Half Sword (Wikipedia) — UE5, Early Access Jan 30 2026, "mixed" reviews:
  "bad ragdoll system, very poor optimisation."
  https://en.wikipedia.org/wiki/Half_Sword_(video_game)
- Overgrowth procedural animation (PC Gamer) — hit characters "trying to
  protect themselves and flail around if they're falling too far."
  https://www.pcgamer.com/after-eight-years-overgrowths-kung-fu-rabbits-are-ready-for-a-beta-release/
- gamestack T3 animation-systems research doc (adversarially verified) —
  active-ragdoll synthesis, motion-matching memory costs, DReCon.
  https://github.com/rondorkerin/gamestack/blob/HEAD/docs/research/round3-technical/T3-animation-systems.md

### In-house sources (already on disk, cited not duplicated)

- `~/workspace/bannon-2k26-rig-mechanics/UNIVERSAL_RIG.md` — 175-joint rig,
  bind measurements, inverted-bind-pose frame problem.
- `~/workspace/bannon-movement/fix/BEFORE_NUMBERS.md` — diagnosis baseline.
- `~/workspace/bannon-movement/fix/fk-bake/VALIDATION.md` — FK bake blocked;
  root motion validates.
- `~/workspace/bannon-movement/fix/LANDING_PLAN.md` — v1.0.7 RAGGED;
  match-gate hole; bisection state.
- `~/workspace/bannon-movement/study-gangbeasts/sources/active-ragdoll/
  ActiveRagdoll/RagdollController.cs` — COM tracking, Balancing(),
  StandUp(), leg-stepping cycle.
- `~/workspace/bannon-movement/study-hff/sources/` — Human Fall Flat
  decompile + master source.

## 7. Caveats, gaps, and flags

- **Execution-risk flag fired** on the `git clone --sparse` call for
  `ashleve/ActiveRagdoll` (call id `call_01a1fb6ddd387107876cf8759edad103`).
  Per the notice, no further git/package commands were run inside that
  content and its files were not copied or moved; only the README and
  LICENSE were read with plain file viewing. The upstream repo
  (`hobogalaxy/UnityActiveRagdoll`, MIT, same stats) was verified via a
  read-only API call instead. The parent lane should treat the ashleve
  clone as read-only reference; if the full PID source is needed, pull
  `hobogalaxy/UnityActiveRagdoll` through the normal lane process.
- **UE forum post not fully fetched** — `browser.open` failed on the Epic
  forums URL (tool-side failure, not a content verdict). The pipeline in
  §3.7 comes from the search-result excerpt, which carried the complete
  recipe; the UE lane should re-open the thread before building.
- **PuppetMaster price not verified** — the Asset Store page fetch did not
  expose a price. It is Unity-only and not recommended for Bannon, so this
  does not affect the recommendation.
- **No live testing was done** — this is a research deliverable. None of
  the cloned repos were built or run. The trr validation numbers are the
  repo author's own deterministic test results, quoted as such.
- **Licenses:** `mattvb91/rapierjs-ragdoll` and `epol1/trr` have NO license
  file — treat as reference-only (study the patterns, reimplement). All
  other cloned repos carry their licenses in-tree (MIT: SimbiconJS;
  Apache-2.0: sergioabreu-g; MIT: ashleve README/LICENSE).
- **Sources total:** 15 MB under `phase4/sources/` (5 repos). Nothing
  over quota; the 1.5 GB DReCon port and 133 MB Motion-Matching repo were
  deliberately not cloned.
- **Endorphin was not downloaded.** The Internet Archive links are
  recorded for a future lane; downloading and running a 2006 Windows
  binary is a separate decision (and the Learning Edition cannot export
  motion, so its value is study only).

## 8. Recommended next steps (for the parent lane)

1. **Locomotion first:** build Layer B (SIMBICON balance FSM, from
   SimbiconJS + LIFTPHYS's existing SIMBICON PD) + Layer A (twin-body
   Rapier motors, from the trr/mattvb91 patterns) for idle/walk/run only.
   Measure against BEFORE_NUMBERS.md on the movement lane's harness.
   Success = pelvis height ~0.88 m in walk, servo error an order of
   magnitude down, no launch, no pre-bell ragdoll.
2. **Then strikes/grapples:** extend the strength dial (LIFTPHYS fatigue
   → motor stiffness; impact → temporary loosen + get-up FSM).
3. **Then motion matching (Layer C)** for locomotion selection, drawing
   the feature DB from Bannon's own clips.
4. **UE5 lane (parallel, later):** start from the Game Animation Sample +
   the §3.7 forum recipe; enable Pose Search; build the Physics Asset on
   the 175-joint rig.
5. **Mars decisions needed:** (a) approve the foundation build (§5.2) —
   it layers under our prototypes, deletes nothing; (b) if offline
   physics-authored clips are ever wanted, approve or decline a Cascadeur
   Indie evaluation (~$19/mo — no spend without his word); (c) no
   Euphoria/Endorphin purchase is possible, so no decision needed there —
   this report documents why.
