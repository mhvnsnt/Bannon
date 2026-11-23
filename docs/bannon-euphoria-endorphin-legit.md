# Bannon — Euphoria / Endorphin, the legitimate path to 100% wired in

- Repo: `mhvnsnt/Bannon` (private), head `eb352e4` (PR #357, 2026-11-22)
- Date: 2026-11-22
- Method: repo read tools (`docs/rig-mechanics/EUPHORIA_ENDORPHIN_RESEARCH.md`, `docs/physics-pullin/README.md`) + public web search, 2026-11-22. No code changed, no downloads, no purchases, no pirated/cracked material sought or used.
- Owner direction: get the top industry-standard commercial versions of Endorphin and Euphoria pulled in and wired up 100%.
- **Headline, up front: the actual NaturalMotion Euphoria / Endorphin cannot be bought, licensed, or pulled in — by anyone, at any price, through any public route. There is no store, no SDK, no licence to buy.** What *can* be done legitimately, 100%, is build the same behaviour with the industry-standard commercial systems that *are* licensable (UE5's built-in stack, free with the engine) plus open equivalents on the web — and that is what this file plans. This is not a softening of the owner's ask; it is the documented fact the repo's own Phase 4 research (2026-11-20) already established, re-verified here against current sources.

## 0. Status labels

- **CLOSED / UNBUYABLE** — no public sale, SDK, or licensing route exists.
- **LICENSABLE COMMERCIAL** — can be bought / used under a public licence today, price given where verified.
- **FREE / OPEN** — open-source licence, usable with attribution.
- **REFERENCE ONLY** — study the pattern, do not copy the code (no licence file).
- **NOT USABLE** — pirated / cracked / leaked material. Flagged, never a pull-in step.

## 1. What Euphoria and Endorphin actually are, who owns them now, and the licensing route

### 1.1 Euphoria — runtime Dynamic Motion Synthesis (DMS)

- **What it does:** a runtime engine, not canned animation. It simulates the character's body, muscles, and motor nervous system in real time (NaturalMotion's Dynamic Motion Synthesis, rooted in Oxford University research on body-movement control). The character gets sensory input from the physics engine and behaviour controllers decide what to do: balance, brace, grab a ledge, protect the head, limp on an injured leg. Two parts: Euphoria:Studio (authoring/tuning behaviours) and Euphoria:Core (runtime). Shipped in GTA IV (2008, first), Star Wars: The Force Unleashed (2008), Red Dead Redemption (2010), GTA V (2013), Backbreaker (2010), Red Dead Redemption 2 (2018, heavily evolved).
- **Who owns it now:** NaturalMotion Ltd, founded Nov 2001 as an Oxford spin-out. **Acquired by Zynga in Jan 2014 for US$527 million.** **Take-Two Interactive acquired 100% of Zynga in May 2022** (enterprise value ~$12.7 billion, per SEC filings). So NaturalMotion now sits under Take-Two, the same parent as Rockstar. Rockstar's version inside RAGE is its own evolved internal build — proprietary, not a separate licensable product.
- **Licensing route: none exists.** Zynga closed NaturalMotion's Oxford office in Oct 2017, pivoted the company to mobile (CSR Racing), and **Euphoria licensing ceased by 2017** (genezi.io research summary, re-verified 2026-11-22). There is no public SDK, no public source, no GitHub presence (GitHub search for "euphoria natur" returns only a 1-star notes repo), no price list, no licensing contact page. Rockstar/Take-Two do not license RAGE or its Euphoria integration to anyone — RAGE is never licensed to non-Rockstar games.
- **The only theoretical route, labelled as such:** a cold enterprise inquiry to Take-Two corporate licensing. This is **not a plan step** — there is no public route, no published contact for this, and no reason to expect a reply, let alone a licence for a competing wrestling game. Do not budget time or money on it. If the owner ever wants it attempted, it is a business-development letter, not an engineering task.

### 1.2 Endorphin — the offline tool

- **What it does:** the *offline* version of the same DMS technology — a standalone app ("a tool for creating virtual stuntmen") that synthesizes animation in real time and bakes it out for films/games. Used in Troy, Poseidon, and to generate game animation. Full version cost **$9,495** (2006; $1,195/month rental).
- **Availability: DISCONTINUED 2014, unbuyable.** Support ended 2014; the user community was removed from NaturalMotion's site in 2014; it is not sold anywhere (Wikipedia, Endorphin (software)).
- **Preserved copy, with hard limits:** the Internet Archive hosts **Endorphin 2.7.1 Learning Edition** (`archive.org/details/NaturalmotionEndorphin2.7.1-LearningEdition`, uploaded 2018-07-31) and a bundle with 2.5.2 + 2.7.1 + tutorials. The Learning Edition has **no time limit but motion file export is disabled and it is not for commercial production** (NaturalMotion's own 2006 release notes). So it can be *studied and played with*, but **no motion can come out of it into Bannon**. The full version is not sold anywhere.
- **Verdict:** Endorphin is a *reference and learning* tool only. Its modern, usable successor for offline physics-assisted animation is Cascadeur (§2.3).

### 1.3 Morpheme and Havok Behavior — the same story

- **Morpheme** (NaturalMotion's blend-tree / FSM animation middleware, used in Star Wars: The Old Republic, Horizon: Zero Dawn): closed, no longer sold. Its job — pose selection and blending — is already done in Bannon by the clip system and, in UE5, by AnimGraph/Chooser. **No action.**
- **Havok Behavior / Havok Animation Studio** (the direct contemporary competitor: HFSMs + blend trees + grab/tackle/climbing controllers): **discontinued**, closed, never open. Havok Physics/AI/Cloth live on under Microsoft, the animation side is dead. **No action.**

### 1.4 What "I don't care that they're licensed" cannot change

The owner said to pull them in regardless of licensing. The constraint here is not a preference — it is a fact about availability: **there is no Euphoria binary, SDK, or licence to pull in, licensed or otherwise, through any legitimate channel.** The only copies in circulation would be pirated/cracked binaries, leaked SDKs, or torrents. Those are **NOT USABLE** for Bannon: no verified source for them was found or sought, they carry no licence, they cannot be shipped in a commercial game, and using them would expose the project legally and could not be wired into a clean build (no source, no support, no phone/Web build). This file flags that class of source as not usable and does not list any such link. The legitimate way to get "Euphoria-level" behaviour is §2–§4: the same mechanisms, rebuilt from licensable parts.

## 2. The licensable commercial versions — what CAN be bought / used today

These are the top industry-standard commercial systems that deliver the same behaviour and *are* obtainable. Ranked by fit for Bannon.

### 2.1 Unreal Engine 5 built-ins — the closest thing to "commercial Euphoria", free with the engine (LICENSABLE COMMERCIAL)

UE5 ships the whole active-ragdoll stack as engine features. Bannon's UE lane runs 5.8.2, so all of this is available now, no purchase, no plugin to write.

| Engine feature | What it does | Bannon use |
|---|---|---|
| **Physical Animation Component** | Motors drive simulated bodies toward the animated pose — the engine's built-in active ragdoll. `Set Target Local Transforms From Pose Snapshot` feeds it a pose. | UE5 Layer A. |
| **Physics Control Component** (5.1+) + **Physics Control Asset** | Profile-driven ragdoll / drive-to-animation; what the 5.8 Game Animation Sample uses. Full ragdoll + controllable stiffness + clean recovery. Profiles let a character have a different physical response for a hit vs a fall from height. | UE5 Layer A (newer API). |
| **Game Animation Sample (GASP), UE 5.8** — **free on Fab** | 500+ game-ready animations, full motion-matching locomotion, and a new **Ragdoll Pawn** (`SandboxCharacter_Mover_Ragdoll`) — powered ragdoll with fall protection, injury, flailing, and rolling, all driving joint motors via the Physics Control Component. Dedicated RagdollLevel with an obstacle course. **This is the final 5.8 update** (Epic is winding down UE5 toward UE6); it remains free and fully functional, 4.8★ across hundreds of reviews. | **The reference implementation the UE lane should start from.** |
| **Pose Search / Motion Matching** (5.4+, production) + Motion Trajectory + Chooser + Motion Warping | Locomotion selection by pose+trajectory search; warps matched motion to exact gameplay constraints (reach a point, face a target). Fortnite's locomotion runs on it. | UE5 Layer C; move targeting (land a move at the opponent's exact position). |
| **Control Rig + Locomotor + Full Body IK** | Procedural pose generation: Locomotor computes footstep targets, FBIK bends knees to reach them. | UE5 Layer B (procedural balance). |
| **AnimDynamics / Rigid Body nodes** | Cheap spring simulation for bone chains; simulate the Physics Asset inside the AnimGraph. | Secondary motion (2K26 `Hair_b*` / `Ct_sim_*` chains). |

**The exact recipe (Epic Developer Community Forums, Nov 2026, "How I spent weeks fighting UE5 physics to create a GTA 4 / RDR2 style Active Ragdoll"):** never switch to a passive ragdoll — the body is ALWAYS simulated; kinematics (Control Rig) drives the goals, physics (motors) drives the weight. Pipeline: (1) capsule + movement (ALS v4), mesh/capsule collision disabled (else "rocket effect"); (2) Control Rig in the AnimBP — Locomotor for footstep targets, FBIK for knees; (3) Pose Snapshot right after the Control Rig ("CR_Pose"); (4) Physical Animation Component fed the snapshot; (5) Physics Asset angular drives do the work. Locomotor biped starting point: BobOffset −3.0, BobStiffness 150, BobDamping 0.9, LeadAmount 3.0, OrientToGroundPitch/Roll −0.3, Airborne Step 0.35, Step Height 8.0. Pitfalls named: "rocket butt" (manual Add Force on the pelvis in Tick), "carousel bug" (twisted bones — disable collisions between neighbouring bones), mesh detaching from the capsule. The author cites Capture Points and SIMBICON as the papers that cracked it. (Full forum post not re-fetched here — search excerpt carried the complete pipeline; the UE lane should re-open the thread before building: https://forums.unrealengine.com/t/how-i-spent-weeks-fighting-ue5-physics-to-create-a-gta-4-rdr2-style-active-ragdoll-and-the-exact-blueprint-to-do-it/2851065)

**Licence:** included in Unreal Engine (Epic's standard UE licence — 5% royalty above $1M gross revenue per product, per Epic's public terms; no separate payment for these components). This is the legitimate commercial route to Euphoria-level behaviour.

### 2.2 Cascadeur — the modern Endorphin successor, offline authoring (LICENSABLE COMMERCIAL)

Nekki's Cascadeur (current 2026.2) is the closest living equivalent to Endorphin: standalone, runs entirely locally, AI-assisted + physics-based character animation. AutoPosing, AutoPhysics (adjusts keyframes so centre of mass and ballistic arcs behave physically), AI inbetweening (up to 89 frames), ragdoll physics with character/prop interaction, animation unbaking, BVH import, paid Live Link for Unreal Engine. Exports FBX, Collada, USD, glTF on paid tiers.

- **Pricing, verified 2026-09-30 (vendor page, via three review sources agreeing):** Free $0 — full toolset, **non-commercial, exports .casc only**; **Indie $19/mo month-to-month or $8/mo billed annually ($96/yr)** — commercial use under $100k/yr revenue, FBX/DAE/USD/glTF export, perpetual licence builds on yearly purchase; **Pro $49/mo or $33/mo billed annually ($396/yr)** — unlimited commercial, retargeting, environment interaction, scene linking, quadruped AutoPosing. (One catalogue source lists Indie $29 / Pro $121 — not re-checked; the $8/$33 annual figures are the vendor-checked ones.)
- **Verdict:** the right tool if Bannon ever wants to *author* new physically-plausible clips offline (fix a move that looks weightless, generate get-up variations). It is **NOT a runtime system** and does NOT replace Euphoria at runtime. Bannon's clip library comes from real 2K26 mocap, so Cascadeur is a nice-to-have, not a need. **No spend without the owner's word** — the free tier is enough to evaluate.

### 2.3 RootMotion PuppetMaster — the best commercial active-ragdoll asset (LICENSABLE COMMERCIAL, wrong engine)

- **What it is:** Unity Asset Store, v1.5 (Apr 10 2026), from the creator of Final IK. One-click biped ragdoll creation, visual collider/joint-limit editing, procedural behaviours, partial ragdolls, VR physical interaction, and a **Baker** tool that records ragdoll simulation to animation clips (i.e. it can *produce* clips the way Endorphin did). 4.7★ (221 reviews), 5,665 favourites. "No known limitations with mobile platforms."
- **Price, verified 2026-11-22:** **$90 list, $45 on sale** (Black Friday 2026 sale, ends 9 Dec 2026; price history $90 ↔ $45 through 2026).
- **Verdict:** **not usable for Bannon** (Unity-only; Bannon is Three.js/Rapier now, UE5 later). It is the commercial benchmark for what "good" looks like, and its Baker concept — bake the physics result back into clips — is worth stealing as a *pipeline* idea. Do not buy it for Bannon's stack.

### 2.4 What is NOT a route

- **Havok, Morpheme, Euphoria, Endorphin full version:** discontinued / closed, §1. No purchase exists.
- **Pirated/cracked NaturalMotion binaries, torrents, leaked SDKs:** NOT USABLE, §1.4. No links are given here, deliberately.

## 3. Open-source / freely licensed equivalents — the web foundation

These are the same mechanisms Euphoria uses, in public code. The repo's Phase 4 research verified each live on 2026-11-20; this file re-states the table, it does not re-verify every star count.

| Layer | What it is | Source (licence) | Bannon target |
|---|---|---|---|
| **A. Active-ragdoll core** | Twin-body: an animated "ghost" skeleton plays the clip; a Rapier ragdoll follows it through joint PD motors; per-joint strength can sag (fatigue, selling, KO) and recover | `sergioabreu-g/active-ragdolls` (Apache-2.0, Unity reference, twin-body + modules: Animation/Physics/Grip/Input/Camera, balance modes UPRIGHT_TORQUE / MANUAL_TORQUE / STABILIZER_JOINT / FREEZE_ROTATIONS / NONE) + `hobogalaxy/UnityActiveRagdoll` (MIT, PID, canonical upstream) + Rapier's own joint motors | **WEB NOW** — the limp-ragdoll fix |
| **B. Balance controller** | SIMBICON-style finite-state balance: foot placement by COM velocity, torso-upright PD, get-up FSM | `mfirmin/SimbiconJS` (MIT, runs in a browser on Ammo.js) + Yin et al. SIGGRAPH 2007 paper; Bannon's LIFTPHYS already has SIMBICON PD — extend it, don't rebuild it | **WEB NOW** — under Layer A |
| **C. Motion matching** | Locomotion selection by per-frame search over a pose+trajectory feature vector, replacing the hand-built state machine | `orangeduck/Motion-Matching` (MIT, Holden's own example code) + UE5's built-in Pose Search plugin (production in UE 5.4+, used by Fortnite) | WEB later (small DB from Bannon's own clips); **UE5 LATER** (built-in) |
| **Rapier motors (the mechanism)** | Spherical/revolute/prismatic joints support joint motors, simulated with a PD controller: `configureMotorPosition(targetPos, stiffness, damping)`, `configureMotorVelocity`, `configureMotor`, `configureMotorModel()` — `MotorModel.ForceBased` is the right model for position motors | Rapier, Apache-2.0/MIT, https://rapier.rs/docs/user_guides/javascript/joints/ — **already in Bannon, pinned at 0.14.0 (DI-04), do NOT bump to 0.21.0** | The exact mechanism the foundation uses: the clip system already drives Rapier motors; the fix is driving them from a balanced twin-body target instead of from open-loop springs |
| **Rapier reference implementations** | RapierJS + Three.js ragdoll, GLTF bone sync; Three.js + Rapier ragdoll + audit doc (explicit joint attachment frames, native per-axis angular limits, CCD + 120 Hz substeps, 1.28–1.90 mm peak anchor separation over 5 s incl. an 80 m/s impact) | `mattvb91/rapierjs-ragdoll` (24★) and `epol1/trr` — **NO LICENCE FILE on either: reference only, do not copy code**; study the patterns, reimplement | Web Layer A patterns |
| **Jolt Physics 5.7.0** | Native C++ physics engine | MIT — native lane already vendoring it (325M); **not for web** | Native/UE side only |
| **MuJoCo / Bullet / PhysX** | Physics engines / articulations | Apache-2.0 / zlib / BSD 3-Clause (PhysX source is OPEN, not closed) | Teardown/study only; second engine serves no moves-standard need on web; PhysX articulations noted for native/UE side |
| **DeepMimic / AMP / PHC** | RL motion imitation (get-ups, flips, terrain) | MIT (`xbpeng/DeepMimic`, 3,133★) | Research-grade only — needs GPU training runs + harness; long-term UE5 direction, not the web foundation now |
| **DReCon** | Motion matching + RL physics tracking (the reference design for Bannon's end state) | Paper only; community port `AliBharwani/Drecon` (MIT, 1.5 GB — not cloned) | Architecture reference; RL training out of scope for web now; hand-tuned version of step 2 is SIMBICON |

## 4. What Bannon ALREADY has — and the gap to Euphoria-level

### 4.1 Already there (do not touch, do not re-pull)

From Phase 4 (2026-11-20) and the physics-pullin lane (2026-11-19, `BANNON_GAMEFEEL` brick, 43-check smoke test):

- **LIFTPHYS** struggle-lift system: muscle fatigue model, balance / SIMBICON PD. Already a DMS-style muscle layer in embryo — it needs a body that *stays upright* underneath it.
- **Move-clip system:** 973 banked clips driving Rapier motors (2K26: 169 decoded, 97 landed; 2K19: 973 in Bannon format). The clips *are* the behaviour library — Euphoria's "behaviours" are the same idea, hand-tuned. The problem is not the clips; it is what they drive.
- **Movement brick (v1.0.7):** rebase + stiffness + root feedforward + impulse balance + foot pin.
- **Game-feel laws (pulled in, measured):** trauma-based camera shake (Eiserloh — 33× smoother than old white noise, mean frame jump 0.0126 vs 0.4189); hit-stop law `min(12, 2 + damage×slope + finisher?4 + ko?3)` frames; one impact router `routeImpact(damage, impactVelMs, finisher, koBlow)`; DI-06 victim resistance (fresh victim → 0.70× slam arc, gassed → 1.0×); slow-mo finisher-KO (timeScale 0.08).
- **Already present before that lane:** `triggerHitStop`, `camShake`, squash & stretch, `poseFlinch` / `visceralImpact`, per-joint under-damped springs + `kickWobble`, Rapier grapple joints (`BPHYS.linkGrab`, `stepGrapple`, `launchSlam`, `PHYS_GRAPPLE`/`PHYS_STRIKE` on by default), `physStrike` force vectors, two-bone analytic IK + vendored `CCDIKSolver` (MIT) + `BANNON_GRIPIK`, exhaustion motors, `BIOMECH_LIMITS` (v72), Tekken-style juggle, `BANNON_CLOTH` / `BANNON_ROPES`, 5-stage getup + 0.55s invuln, `crowdReaction`, `traumaBuffer`.
- **In-house studies:** Gang Beasts active-ragdoll Unity project (COM tracking, `Balancing()`, `StandUp()`, leg-stepping cycle) and Human Fall Flat decompile, both already in `~/workspace/bannon-movement/study-*/`.
- **UE direction (owner ask, 2026-11-21):** laws keep (native/include, euphoria-style active ragdoll, LIFTPHYS struggle/botched lifts), data ports as data, presentation replaced with UE 5.8.2 production systems (PoseSearch motion matching + `PhysicsControl` driven by the native poise law = the euphoria-style active ragdoll). **Blocker: UE never compiled — Phase 0 = a UE 5.8 build machine (owner hardware/licence).**

### 4.2 The gap — measured, not vibes

Phase 4 diagnosis (BEFORE_NUMBERS.md, phone 412×915, 668 telemetry records):

- Walk pelvis target 0.568 m vs actual 0.377 m (should be ~0.88–0.90 m) — the crouch-shuffle.
- Walk servo error pelvis 0.457 m mean / 1.041 m p95; torso lean 43.7° mean in walk; foot slide 1.03–1.24 m/s mean.
- Strike phase launches the root **19.36 m** with animated pelvis height 10.83 m ("THE LAUNCH"); grapple unmeasured because P1 ragdolled after the launch.
- **v1.0.7 staging verdict is RAGGED** — it ragdolls both fighters before the bell; bisection implicates one of {impulse balance, root feedforward, foot pin}, and the match gate does not protect the entrance window.
- The rig: the 175-joint 2K26 universal rig with the inverted-GLB-bind-pose frame problem — any FK must conjugate clip rotations by the frame change; root-motion (positions only) validates exactly.

**Diagnosis in one line:** Bannon's body is driven by *springs pulling toward clip targets in open loop*, with no balance controller and no separation between "the animation says" and "the physics body does". That is precisely the gap Euphoria/DMS fills — and precisely what the open active-ragdoll + SIMBICON stack fills.

### 4.3 The conflict the owner has to settle

`docs/physics-pullin/README.md` records that full active ragdoll was **REJECTED** for Bannon per the Casual Pro Wrestling study ("controls… extremely clunky"), and Bannon's validated model is classical animation + ragdoll at incapacitation. CPW and Neckbreaker both *use* ragdoll as the core feel. Phase 4's correction is **LAYER, DON'T REPLACE**: the commercial/industry-standard systems are the foundation; Bannon's prototypes sit ON TOP of them and get fixed by having a solid base under them — nothing of ours gets deleted.

The owner's current direction (wire Euphoria-level in 100%) is compatible with LAYER, DON'T REPLACE — but it **does** reverse the physics-pullin rejection of full active ragdoll as the *foundation*. That reversal should be recorded as an explicit owner decision, not silently assumed. This file does not reverse it on its own; it plans the build on the assumption the owner has reversed it, because the owner has now said so twice (Phase 4 order + this task). If the owner wants the classical-animation core kept as the *only* model, §5 does not apply.

## 5. The build plan — 100% wired in, legitimately

### 5.1 Layering contract (what owns what)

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

**The rule that fixes the limp ragdoll:** the physics body NEVER tracks a raw clip pose in open loop. It tracks the *ghost*, and the ghost is balance-corrected before the motors ever see it. That is the exact difference between Bannon today (springs → launch/ragdoll) and Euphoria, DReCon, PuppetMaster, and the UE5 recipe — all four put a controller between the animation and the body.

### 5.2 Web integration sketch (Three.js + Rapier) — sketch, not a build

Parent lane owns the build. New brick: `BANNON_ACTIVERAGDOLL.js` (follows the `BANNON_MOVEMENT.js` brick pattern), injected the same way.

1. **Ghost skeleton.** Clone the wrestler's skinned-mesh skeleton a second time, invisible, driven by the existing clip player (same clip, same time). This is the "animated body" of sergioabreu-g's `ActiveRagdoll.cs` and the "static animator" of hobogalaxy's `MasterController.cs`. The ghost is the ONLY thing the clip system drives directly from now on.
2. **Physical ragdoll.** One Rapier rigid body per major segment (~15: pelvis, torso, chest, head, upper/lower arms ×2, hands ×2, thighs ×2, shins ×2, feet ×2), capsule colliders sized from the 175-joint rig's bind measurements (thigh 0.437 m, shin 0.485 m, upper arm 0.282 m, forearm 0.281 m). Build pattern from `mattvb91_rapierjs-ragdoll/src/Ragdoll.ts` (bone-name mapping + stored initial bone world quaternions) and `epol1/trr/src/RagdollBuilder.ts` + `JointConstraints.ts` — **study only, do not copy code (no licence)**.
3. **Joints.** Revolute (hinge: elbow, knee) + spherical (shoulder, hip) impulse joints with **explicit attachment frames on both bodies** (trr audit finding #1 — one shared axis twists elbows/knees), native per-axis angular limits (D6 envelope, not a custom limiter), rest-angle offsets in the joint reference frame. Disable contacts between connected/adjacent bodies (trr; also the UE forum's "carousel bug" fix).
4. **Motors.** Every joint gets a Rapier motor in `ForceBased` model. Each frame: read the ghost's local joint angle → `configureMotorPosition(targetAngle, stiffness, damping)`. Stiffness per joint = base × strength dial, where the strength dial is driven by LIFTPHYS fatigue (fresh = 1.0, gassed = ~0.4, KO/sell = ~0.05) and by impact events (SlaveController pattern: loosen on collision/impact). This is the seam where LIFTPHYS plugs into the foundation without being rewritten.
5. **Balance (Layer B).** A SIMBICON FSM (`mfirmin/SimbiconJS`'s `static/simbicon.js` as the reference — same PD-controller structure, same ~13 parameters) running on the ghost: each step, compute the swing-foot target from COM position + velocity; stance leg holds pelvis height; torso PD keeps the chest upright. The FSM outputs *corrected ghost root + foot targets*, which the motors then track. Get-up: a small FSM (prone → kneel → stand) driven by the same motors at reduced strength, as in the Gang Beasts study's `StandUp()` and the Game Animation Sample's motion-matched get-ups.
6. **Bone sync.** Physics bodies → skinned-mesh bones each frame, sorted by hierarchy, root drivers translated, descendants keeping bind translations (trr audit finding — copying physics anchor error into every bone's local translation was a bug). Mind the inverted GLB bind pose: sync through the same frame conjugation the FK bake needs.
7. **Stepping.** Rapier world at 120 Hz substeps with CCD on (trr's validated config: ≤4 slices during fast motion, catch-up bounded to 12 ticks, invalid frame time rejected). Two wrestlers × 15 bodies is ~30 dynamic bodies — well within phone budgets.
8. **Guards (from the reference failures).** Clamp ghost↔body separation (MasterController); never apply manual Add Force/Torque to the pelvis in Tick ("rocket butt"); gate ALL of it on combat-live (`window.__combatLive`, per LANDING_PLAN.md's match-gate finding — the entrance choreography must not fight the physics); keep rebase + stiffness always-on as today.

**Mapping to Bannon's broken numbers:** crouch-shuffle (pelvis 0.377 m vs 0.88 m target) → Layer B's stance controller holds pelvis height via the ghost + upright torso PD; servo error 0.457 m mean → twin-body tracking error is the metric every reference implementation optimizes; trr's audit shows sub-2 mm anchor separation is achievable; torso lean 43.7° mean → upright-torque / stabilizer-joint balance mode; foot slide 1.03–1.24 m/s → SIMBICON foot placement puts the foot where the body is going; THE LAUNCH (root 19.36 m, pelvis 10.83 m) → motors are solved *inside* the Rapier solver as implicit PD constraints (they cannot ring however stiff they are, and saturate gracefully) instead of explicit springs integrated outside it, plus the ghost is clamped to the physical body; grapple ragdoll → per-joint strength dial: a throw *lowers* strength on the thrown body, then the get-up FSM brings it back — selling instead of collapsing.

**Start with the most broken thing:** locomotion (idle/walk/run). Land Layer B (balance) + Layer A (twin-body motors) for locomotion only, against the BEFORE_NUMBERS baseline, before touching strikes/grapples. The movement lane's harness (`fix/harness/`, `fix/repro/`) is the measurement rig. Success = pelvis height ~0.88 m in walk, servo error an order of magnitude down, no launch, no pre-bell ragdoll.

### 5.3 UE5 integration sketch (later, built-in — no new code to write first)

1. Enable **Pose Search** + **Motion Trajectory** + **Chooser** plugins; build a Pose Search Schema/Database from the retargeted locomotion clips (the 2K26 rig retargets onto the Lyra mannequin skeleton first — Phase 2/3 work).
2. Add a **Physical Animation Component** (or Physics Control Component) to the wrestler character; feed it the AnimBP pose via Pose Snapshot after the Control Rig, per the Nov 2026 forum recipe (§2.1).
3. **Control Rig + Locomotor** for procedural footstep targets, FBIK for knees; Locomotor biped settings from §2.1 as the starting point.
4. Build the **Physics Asset** on the 175-joint rig (bodies on the bones that simulate; neighbouring-bone collisions disabled).
5. Use the **Game Animation Sample** (free on Fab) as the working reference — its ragdoll + motion-matched get-ups are the closest thing to a shipped Euphoria-style controller available for free.
6. LIFTPHYS fatigue → Physics Control profile stiffness (the same strength-dial seam as the web sketch).
7. **Blocker first:** UE never compiled — Phase 0 is a UE 5.8 build machine (owner hardware/licence). No UE5 ragdoll work can be proved until that exists.

### 5.4 Then strikes / grapples, then motion matching

1. **Locomotion first** (§5.2 step 8 success criteria).
2. **Then strikes/grapples:** extend the strength dial (LIFTPHYS fatigue → motor stiffness; impact → temporary loosen + get-up FSM). Paired moves aligned by `J_Opponent`; engine attack timing from the clip impact frame.
3. **Then motion matching (Layer C)** for locomotion selection, drawing the feature DB from Bannon's own clips (973-clip library; a locomotion subset is small, dodging the 0.5 GB problem of vanilla motion matching).
4. **Cascadeur evaluation (optional, owner word needed):** free tier first, to author/fix physically-plausible clips offline. No spend without the owner's word; Indie is $8/mo annual / $19/mo monthly if it ever becomes needed.

### 5.5 What NOT to do

- **Do not build a from-scratch Euphoria clone.** The open stack above covers the mechanisms; a from-scratch DMS behaviour library is a multi-year project, not a lane.
- **Do not buy anything** (PuppetMaster, Cascadeur Pro, Havok) without the owner's word. Nothing in the recommendation requires a purchase — the UE5 stack is included in the engine, the web stack is open-source.
- **Do not chase Endorphin** as a pipeline: the Learning Edition cannot export, and the full version is unsold. If offline physics-authored clips are ever needed, evaluate Cascadeur's free tier first.
- **Do not go full-simulation (Half Sword style)** with no animation tracking — it shipped "mixed" for exactly the ragdoll/optimisation reasons Bannon is trying to escape (bad ragdoll system, very poor optimisation, struggles with multiple combatants, awkward poses).
- **Do not replace LIFTPHYS, the clip system, or the movement brick.** They sit on top; the foundation is underneath.
- **Do not copy code from the no-licence repos** (`mattvb91/rapierjs-ragdoll`, `epol1/trr`): study them, reimplement the patterns. The MIT (SimbiconJS, hobogalaxy, orangeduck) and Apache-2.0 (sergioabreu-g) repos are usable with attribution.
- **Do not seek, download, or use pirated/cracked NaturalMotion binaries, torrents, or leaked SDKs.** No such source is listed here, and none should be added by a later lane.

## 6. Sources

- Repo: `docs/rig-mechanics/EUPHORIA_ENDORPHIN_RESEARCH.md` (Phase 4, 2026-11-20 — the full study this file builds on; read it first for the complete candidate tables, sources list, and §7 caveats), `docs/physics-pullin/README.md` (2026-11-19), `~/workspace/bannon-systems-physics-mechanics.md` (2026-11-22).
- NaturalMotion (Wikipedia): https://en.wikipedia.org/wiki/NaturalMotion — founded Nov 2001, Oxford spin-out; acquired by Zynga Jan 2014 for $527M; owner Take-Two Interactive; parent Zynga; Oxford office closed Oct 2017.
- Euphoria licensing ceased by 2017 (genezi.io research summary): https://research.genezi.io/p/natural-motions-euphoria-real-time
- Take-Two / Zynga acquisition, RAGE not licensed: https://www.youtube.com/watch?v=4yjhSqTsFaE ; https://www.wikigtavi.com/guides/gta-6-rage-engine ; https://www.digitalfoundry.net/forums/games-tech/grand_theft_auto_6_engine
- Endorphin (Wikipedia): https://en.wikipedia.org/wiki/Endorphin_(software) — "As of 2014, Endorphin is no longer supported… unavailable for purchase."
- Endorphin 2.7.1 Learning Edition (Internet Archive): https://archive.org/details/NaturalmotionEndorphin2.7.1-LearningEdition — export disabled, non-commercial.
- Cascadeur pricing, vendor-checked 2026-09-30: https://aisotools.com/blog/cascadeur-review-2026 ; https://www.rfp.wiki/design-multimedia/media-entertainment/3d-animation-vfx-software/cascadeur ; https://useaiforx.com/tool/cascadeur/
- PuppetMaster (Unity Asset Store, v1.5, Apr 10 2026): https://assetstore.unity.com/packages/tools/physics/puppetmaster-48977 — $90 list, $45 sale (Nov 2026).
- Game Animation Sample UE 5.8 (Epic, free on Fab): https://www.unrealengine.com/tech-blog/download-the-latest-game-animation-sample-project-now-updated-for-ue-5-8 ; https://www.arttechpost.com/blog/animgen-and-the-final-game-animation-sample-for-unreal-engine-5-8
- UE5 GTA4/RDR2-style active-ragdoll recipe (Epic forums, Nov 2026): https://forums.unrealengine.com/t/how-i-spent-weeks-fighting-ue5-physics-to-create-a-gta-4-rdr2-style-active-ragdoll-and-the-exact-blueprint-to-do-it/2851065
- Rapier joints / motors: https://rapier.rs/docs/user_guides/javascript/joints/
- Papers: Yin et al. SIMBICON, SIGGRAPH 2007; Clavet, Motion Matching, GDC 2016; Holden et al., Learned Motion Matching, SIGGRAPH 2020; Bergamin et al., DReCon, SIGGRAPH Asia 2019; Peng et al., DeepMimic, SIGGRAPH 2018 / AMP, SIGGRAPH 2021.

## 7. Caveats

- **No live testing was done** — this is a research deliverable. None of the repos were built or run here.
- **Prices move:** Cascadeur $8/$33 annual and PuppetMaster $45 sale are as verified 2026-11-22; re-check before any spend. No spend is recommended in this file without the owner's word.
- **The UE forum recipe** comes from a search excerpt that carried the complete pipeline; the UE lane should re-open the thread before building.
- **Licences:** `mattvb91/rapierjs-ragdoll` and `epol1/trr` have NO licence file — reference only. All other named open repos carry MIT or Apache-2.0 in-tree.
- **Endorphin was not downloaded.** The Internet Archive links are recorded for study only; downloading and running a 2006 Windows binary is a separate decision, and the Learning Edition cannot export motion, so its value is study only.
