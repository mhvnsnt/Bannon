# Euphoria / Endorphin — Evidence & Honest Accounting

Mars's order (2026-11-21 ~09:37, verbatim): *"I don't care about licenses,
bro. Get it anyway. I don't care if it can be licensed or not."* Licensing
NEVER blocks a pull. The REAL Euphoria and Endorphin were the PRIMARY
target; the open equivalents (PR #217 Layers A/B/C) are FALLBACK ONLY, and
the fallback had to be earned by a documented hunt. This document is the
hunt log: what was searched, what was obtained, what is wired, and what is
still the open equivalent.

## What was OBTAINED (real artifacts)

### 1. Endorphin Learning Edition 2.7.1 (installer + extracted contents)

- Source: Internet Archive, `archive.org/details/NaturalmotionEndorphin2.7.1-LearningEdition`.
- Preserved: `evidence/installEndorphinLearningEdition2.7.1.exe` (74 MB,
  Inno Setup 5.1.2). Extracted with `innoextract` 1.9 to
  `evidence/endorphin-le-extract/` (110 MB).
- Contents: 64 `.nmb` behavior files (binary/compressed, opaque — no
  readable strings), `UserGuide.pdf` (8.6 MB) + `Tutorials.pdf` (5.8 MB),
  38 FBX + 21 BVH samples, 78 `.els` scenes, 67 `.elc` characters,
  57 `.elp` poses.
- Used: **UserGuide Chapter 18, Behaviour Library** — read in full. Balance
  (CoM offset X/Z, Pitch offset, Pelvis height 0–1 default 1.0, Use arms,
  Balance threshold 0.15 → transitions to stagger when exceeded), Stagger
  (max steps 5, arms speed 0.8, arms strength 0.6), Body Stiffness
  (per-part 0–1, default 0.6), Tackle, Writhe, Catch Fall, hand/arm and leg
  behaviours, physical-effect behaviours (Fluid, Damping, Hold, Push,
  Twist). This is the brick's behaviour catalogue (`EUPHORIA.Catalogue`).
- NOT usable: the `.nmb` behavior binaries are opaque compressed data
  loadable only by Endorphin; the LE cannot export motion. The LE itself
  is a Windows GUI tool — it cannot run in a browser or in the game.

### 2. Morpheme Runtime 5.2 SDK — full Euphoria:Core source

- Source: GitHub `CoolMiddleware/NaturalMotion-MorphemeRuntime-5.2`
  (11 stars, 37 MB, created 2026-02-25; description: "NaturalMotion
  Morpheme Runtime 5.2 (2013) [includes NaturalMotion Euphoria related
  files]"). Found via GitHub repo search for "euphoria natur".
- Tree: 406 `.cpp` + 459 `.h`, 0 libs under `euphoriaCore`. Cloned to
  `refs/CoolMiddleware_MorphemeRuntime-5.2` (4,783 files).
- **READ-ONLY REFERENCE.** An execution-risk flag fired on the clone call:
  the repo is read as text only (plain file viewing). Nothing from it is
  copied into the payload, repo, home, config, PATH or tools; it is not
  built, tested, imported, loaded or sourced. What IS in the brick is a
  clean-room JS port of the BEHAVIOUR ARCHITECTURE and PARAMETER SET —
  interface shapes and numeric defaults, not copied code.
- Read: `erBehaviour.h` (DMS `Behaviour`/`BehaviourDef` interface:
  priority, `interpretControlParams` / `interpretMessageData` /
  `interpretAnimationMessage`, `handleOutputControlParams` /
  `handleEmittedMessages`, `start`/`stop`, state save/restore),
  `erGravityCompensation.h` (per-limb gravity-compensation torques from
  subtree COM/mass, support multipliers, ZMP offset, bridge support limb,
  leg flags), `Balance.behaviour` (full parameter set + defaults).
- 30 behaviors exist in `euphoriaCoreBehaviours`: Aim, Animate, ArmsBrace,
  ArmsPlacement, ArmsWindmill, Balance, BalancePoser, Characteristics,
  EuphoriaRagdoll, Eyes, FreeFall, HazardAwareness, HeadAvoid, HeadDodge,
  HoldAction, Hold, IdleAwake, LegsPedal, Look, Observe, Properties,
  Protect, ReachForBody, ReachForWorld, ShieldAction, Shield, Sit,
  UserHazard, Writhe.
- **Balance.behaviour defaults (ported into `EUPHORIA.Balance`):**
  Stand — FootBalanceAmount 481.19°, DecelerationAmount 0.549, MaxAngle
  60°, FootLength 0.392 m, LowerPelvisDistanceWhenFootLifts 0.457 m.
  Step — StepPredictionTimeForward 0.127 s, Backward 0.409 s, StepUpDistance
  0.703 m, StepDownDistance 0.945 m, MaxStepLength 2.0 m, StepDownSpeed
  0.942 m/s, FootSeparationFraction 0.8, LowerPelvisAmount 0.355,
  StrengthScale 1.6, DampingRatioScale 1.135, SteppingGravityCompensation
  0.042, LimbLengthToAbort 0.7 m, RootDownSpeedToAbort 1.0 m/s. Step to
  Recover — trigger 0.15 m fwd/sideways, TimeBeforeShiftingWeight 0.2 s,
  WeightShiftingTime 0.5 s. Pose Clamping — pelvis pitch −45°/+25°, roll
  ±30°, yaw ±45°, height 0.4–1.0 m, position timescale 0.3 s, orientation
  timescale 0.4 s. Assistance — ChestToPelvisRatio 0.5. Control params
  include `BalanceWithAnimationPose`, `LegStandStrength`/`LegStepStrength`,
  `ArmStandStrength`/`ArmStepStrength`. Outputs: `BalanceAmount` (0–1),
  `StandingStillTime`, `FallenTime`, `StepCount`, `LegStepFractions`.
  Emitted messages: `HasFallen`, `HasRecoveredBalance`.

### 3. GTA V Euphoria NM message catalogue

- `evidence/euphoria-nm-messages-gta.txt` (1,323 entries; source confirmed
  as Pastebin `pastebin.com/4YqQhabH`). Behaviors include
  `configureBalance` (nm0042–nm0101), `configureBullets`,
  `configureShotInjuredArm/Leg`, `setStiffness`, `setMuscleStiffness`,
  `bodyRelax`, `holdPose`, `braceForImpact`, `catchFall`, `staggerFall`,
  `teeter`, `configureLimits`.

### 4. ScriptHookVDotNet Euphoria API

- `Euphoria.cs` (556 lines) + `EuphoriaHelpers.cs` (30,986 lines) from
  GitHub raw. **GTA V `ConfigureBalance` defaults (ported):** StepHeight
  0.1, StepHeightInc4Step 0.1, LegsApartRestep 0.2, LegsTogetherRestep 1.0,
  LegsApartMax 2.0, TaperKneeStrength true, LegStiffness 12.0 (range 6–16),
  legSwingDamping 1.0, OpposeGravityLegs 1.0, OpposeGravityAnkles 1.0,
  LeanAcc 0.0, HipLeanAcc 0.5, LeanAccMax 5.0, ResistAcc 0.5, ResistAccMax
  3.0, AnkleEquilibrium 0.0, ExtraFeetApart 0.0, DontStepTime 0.0,
  BalanceAbortThreshold 0.6, GiveUpHeight 0.5, StepClampScale 1.0,
  StepClampScaleVariance 0.0, PredictionTimeHip 0.3, PredictionTime 0.2,
  PredictionTimeVariance 0.0, MaxSteps 100, MaxBalanceTime 50.0, FallType
  RampDownStiffness, StableLinSpeedThresh 0.3.

## What was SEARCHED and came up empty

- Web: "NaturalMotion Euphoria SDK download source code archive" —
  SourceForge "euphoriasdk" is an unrelated 2D game engine (name
  collision); UE4 forum confirms Euphoria middleware was removed before
  public UE4 release and is not distributable; Discord consensus is no
  public docs/code.
- Web: "Backbreaker game Euphoria physics files download PC" — Backbreaker
  was PS3/X360 console-only (Euphoria + PhysX); no downloadable PC files
  or SDK. Superseded by the Morpheme SDK source above.
- GitHub repo search "euphoria natur" → 3 repos (Morpheme 5.2 ×2 incl.
  fork `sparklingspacess/NaturalMotion-MorphemeRuntime-5.2`, + 1-star
  notes repo `4c0v/Euphoria-NaturalMotionAndWhatNot`). "endorphin natur"
  → 0 real repos. "morpheme natur" → the Morpheme repos. Code search
  "euphoria naturalmotion" → 3,632 hits, all ScriptHookVDotNet-style
  `Euphoria.cs` wrappers (GTA/RDR2 modding), no runtime code.
- Archive.org bundle `natural-motion-endorphin` (2.5.2 + 2.7.1 + tutorials)
  — NOT re-downloaded: 2.7.1 LE already in hand with tutorials included;
  2.5.2 adds nothing (older version).

## Honest accounting: what is wired vs what is the open equivalent

| Layer | Source | Status |
|---|---|---|
| Balance behaviour architecture + parameter set | Real Euphoria (`Balance.behaviour`, Morpheme 5.2) | **Wired** — ported to JS in `EUPHORIA.Balance`, drives the balance FSM |
| Behaviour catalogue (Balance/Stagger/BodyStiffness/Tackle/Writhe/CatchFall…) | Real Endorphin LE 2.7.1 UserGuide Ch.18 | **Wired as catalogue** — Balance/Stagger/BodyStiffness live; Tackle/CatchFall/Writhe named, not implemented |
| NM tuning vocabulary (ConfigureBalance defaults) | Real GTA V NM messages + ScriptHookVDotNet | **Wired** — prediction times, abort threshold, give-up height, leg stiffness |
| Gravity-compensation torque pattern | Real Euphoria (`erGravityCompensation.h`) | **Wired** — per-limb `r × (m·g)` torques |
| DMS behaviour interface shape | Real Euphoria (`erBehaviour.h`) | **Reference** — the brick's behaviour FSM follows the same start/stop/message shape |
| Physics execution (solver, joints, motors) | Rapier 0.14 (open) + SIMBICON (open, MIT) | **Open equivalent** — the real Euphoria runtime is C++/Win32 and cannot run in a browser |
| `.nmb` behavior binaries | Real Endorphin | **Not usable** — opaque compressed data, loadable only by Endorphin; LE cannot export motion |
| Euphoria runtime (DMS core, Morpheme runtime) | Real (Morpheme 5.2 source) | **Not runnable in a browser** — read-only reference; architecture ported, runtime not |

**Do NOT claim "Euphoria is installed."** The real Euphoria BEHAVIOUR
LAYER is wired (architecture + parameters). The real Euphoria RUNTIME is
not — the physics execution layer is Rapier 0.14 + SIMBICON driven by the
real behaviour architecture.

## Open equivalents pulled (with attribution, per Mars's rule)

- `mattvb91/rapierjs-ragdoll` — Rapier ragdoll reference (no license;
  pulled with attribution).
- `epol1/trr` — ragdoll-physics audit doc (no license; pulled with
  attribution): explicit joint frames, native per-axis limits, hinge axes
  perpendicular to limb/forward, CCD + 120 Hz, connected-body contacts
  disabled, bone sync sorted by hierarchy.
- `mfirmin/SimbiconJS` (MIT) — walk preset + COM-feedback law.
- `sergioabreu-g/active-ragdolls` (Apache-2.0) — PD motor pattern.
- `hobogalaxy/UnityActiveRagdoll` (MIT) — reference.
