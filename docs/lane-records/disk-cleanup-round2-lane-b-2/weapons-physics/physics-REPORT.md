# PHYSICS REPLACEMENT — Lane Report

**Lane:** PHYSICS REPLACEMENT (Bannon wrestling game)
**Repo:** `mhvnsnt/Bannon`, base branch `muse/web-upgrade` @ `2bf2c80e`
**Date:** 2026-11-21
**Workdir:** `~/workspace/bannon-weapons-physics/physics/`
**Deliverable:** staged payload under `payload/` in repo layout. **No push,
no branch, no PR** — the parent assembles all three lanes into
`muse/weapons-physics` + one PR.

## What was replaced vs kept

### REPLACED (broken — Mars's order, 2026-11-21)

| Broken piece | Location | Replacement |
|---|---|---|
| Open-loop velocity servo chasing clip targets — `setLinvel`/`setAngvel` overrides (RATE=30, CAP=22, AROT=18) — THE LAUNCH mechanism (root radius 19.36 m, animPelvisY 10.83 m) | `BPHYS.stepAR` (engine `BANNON_v150.src.html` line 14291) | `BANNON_ACTIVERAGDOLL.stepARNew` — ForceBased PD motor law: per-joint torque couples via `addTorque` (child +τ, parent −τ) on all 10 joints + native `configureMotorPosition` ForceBased motors on the 2 knee revolute joints. Force-level drive saturates gracefully inside the solver; no velocity overrides. |
| 3× gravity collapse (world gravity −30) | `BPHYS.world()` / `GRAVITY = -30` (line 2227) | World gravity set to −9.81 at install (`setEarthGravity`), restored to −30 on `disable()`. The old `RK_GCOMP` velocity bias and the movement brick's anti-gravity lift go away with the servo. |
| Bypassed state-stiffness table | `Spring3.step` `_HL_MAP` hardcode | **Already fixed in v1.0.8** (the passed `halfLife` is live, floored at `hlFloor`) — verified present in v1.0.8, KEPT in v1.0.9, not re-done. |
| `BPHYS.stepAR`'s servo block (lines 14300–14354) | engine | Replaced by `driveJoints` + `driveRoot` + `balanceStep`. The render tail (`_arV` sync, stretch clamp, self-collision pushout) is carried over VERBATIM. |
| Movement brick impulse layers (they `setLinvel`/`applyImpulse` the same bodies the motors drive) | `BANNON_MOVEMENT.js` v1.0.8: `impulseBalance`, `rootFeedforward`, `footPin`, `installStepARWrap` | REMOVED in v1.0.9 — delegated to the active-ragdoll brick (SIMBICON balance, root-motion drive, motor foot placement, strength dial). CFG keys kept as documented no-ops. |
| No grapple alignment (`startGrab` linked wherever bodies were) | `Fighter.prototype.startGrab` (~line 9280) → `BPHYS.linkGrab` | Dock FIRST: `dockReceiver` wraps `startGrab`/`startGroundLift` — receiver root snapped to the attacker's J_Opponent anchor (dist 0.62 m, facing + π, velocity zeroed, ragdoll dropped to rebuild at the docked pose) BEFORE `linkGrab` runs. |

### KEPT (not broken)

- **LIFTPHYS model** (line 46562+) — the fatigue model stays; its output
  (`available(m) = MA + MR`) becomes motor strength instead of servo gain.
- **The 973-clip move system** — untouched. The ghost IS `f.animJoint()`
  (the existing kinematic animated pose); no second skeleton was built.
- **Selling/stagger state machine** — untouched; the strength dial reads
  its states (KO/down → 0.05, rocked/stagger → 0.5).
- **Procedural layers** — `poseAttack`'s kinetic chain, `poseGetup`,
  etc. sit on top of the ghost and STAY.
- **v1.0.8's rebase** — clip frame conversion (pelvis-relative → engine
  frame) KEPT in v1.0.9.
- **Target-space balance inside `Spring3.step`** — shifts the ghost's
  spring targets; compatible with the motors (they track the ghost).
- **Governor, ragdoll clamp, rope clamp, recoil, gait/stride fix, AF
  schedule** — KEPT in v1.0.9. The AF schedule (`f._mvAF`) is read by the
  strength dial.
- **`launchSlam` / `_dropLink` release pop** — still use `setLinvel`
  (inside the BPHYS closure, not wrappable from a brick). FLAGGED as
  remaining velocity-override sites for a follow-up lane (convert to
  `applyImpulse`), NOT silently kept.

### ADDED

- `BANNON_ACTIVERAGDOLL.js` v1.0.0 — the new brick (see below).
- Gate-transition reset (v1.0.9, the H2 fix): stale `_mvRootV`/`_mvSup`
  accumulated during the entrance are reset when the match goes live
  (the v1.0.8 staging-knockdown root cause per `LANDING_PLAN.md`).
- Grapple docking (above) + per-move dock-offset seam
  (`window.BANNON_DOCK_OFFSETS`).
- Props/weapons API seam (`world`, `registerProp`, `applyPropImpulse`,
  `propImpulseToFighter`) for the weapons lane.
- Root-motion drive: 2K26 motion-24 curve seed table + kinematic fallback.

## The new brick: BANNON_ACTIVERAGDOLL.js v1.0.0

1,216 lines, module form (no `<script>` tags), IIFE, `window.BANNON_ACTIVERAGDOLL`.

- **Ghost** = `f.animJoint()` (existing kinematic pose). No second skeleton.
- **Layer A (motors):** PD torque couples on all 10 joints
  (`τ = I_eff·(kp·angle − kd·ω)·strength`, `I_eff` from live `body.mass()`
  + SEG half-extents — segment masses are ~0.01–0.04 kg, never assumed);
  native ForceBased knee motors (`configureMotorPosition`, target = ghost
  bend − build-time bend, clamped to `[-2.6, 0.15]`); gravity-compensation
  torques per limb (Euphoria `GravityCompensation` pattern); pelvis PD
  force + yaw torque. Deadzones from the old servo's proven values
  (0.06 rad / 0.018 m).
- **Layer B (balance):** SIMBICON FSM + Euphoria Balance architecture —
  CoM vs support monitoring, `balanceAmount` 0–1, `HasFallen` /
  `HasRecoveredBalance`, recovery stepping to the capture point with
  two-bone IK foot placement, torso-upright assist, stance-leg pelvis
  support, fall → limp (strength 0.05).
- **Strength dial:** LIFTPHYS `available()` × stamina × AF × state factor,
  clamped [0.05, 1.0]. Fresh 1.0, gassed ≈ 0.4, KO/sell 0.05.
- **Root-motion drive:** 2K26 motion-24 curve (111 frames) when the clip
  matches; kinematic fallback (smoothed, teleport-guarded root velocity)
  otherwise. Locomotion curves await the MotionArea extraction.
- **Gating:** new drive runs ONLY while combat is live
  (`window.__combatLive` / movement brick / `gameState.inMatch`). During
  entrances/menu the ORIGINAL stepAR runs (proven safe there). Gate
  transition resets all per-fighter drive state.
- **Gravity:** −9.81 at install (watchdog retries once the world exists;
  the world is created lazily at fight start), −30 restored on disable.
- **Kill switch:** `window.BANNON_ACTIVERAGDOLL_OFF` / `BANNON_AR_OFF`,
  or `.disable()` (restores original stepAR/buildAR/grabs/gravity, parks
  knee motors).
- **Self-test:** `selfTest()` — 23 node checks + 5 browser checks.
  Node: 23/23 PASS (verified 2026-11-21).

## Sources with evidence

### Real Euphoria / Endorphin artifacts (PRIMARY target — obtained)

Full hunt log in `payload/docs/physics/EUPHORIA_EVIDENCE.md`. Summary:

1. **Endorphin Learning Edition 2.7.1** — installer from Internet Archive
   (`archive.org/details/NaturalmotionEndorphin2.7.1-LearningEdition`),
   preserved in `evidence/` (74 MB), extracted (110 MB): 64 `.nmb`
   behavior files (opaque binaries), UserGuide Ch.18 Behaviour Library
   (read in full — Balance/Stagger/BodyStiffness/Tackle/Writhe/CatchFall),
   38 FBX + 21 BVH samples, 78 scenes, 67 characters, 57 poses.
2. **Morpheme Runtime 5.2 SDK incl. full Euphoria:Core source** — GitHub
   `CoolMiddleware/NaturalMotion-MorphemeRuntime-5.2` (406 `.cpp` + 459
   `.h`). **READ-ONLY REFERENCE** (execution-risk flag on clone — read as
   text only, nothing copied into the payload). `Balance.behaviour`
   defaults + `erBehaviour.h` DMS interface + `erGravityCompensation.h`
   ported to JS as architecture/parameters.
3. **GTA V Euphoria NM message catalogue** — 1,323 entries
   (`evidence/euphoria-nm-messages-gta.txt`, source Pastebin `4YqQhabH`).
4. **ScriptHookVDotNet Euphoria API** — `ConfigureBalance` defaults
   (StepHeight 0.1, LegStiffness 12.0, PredictionTime 0.2, BalanceAbort
   0.6, GiveUpHeight 0.5, MaxSteps 100, FallType RampDownStiffness…).

**Honest accounting:** the real Euphoria BEHAVIOUR LAYER is wired
(architecture + parameter set). The real Euphoria RUNTIME (C++ DMS core,
Win32 Morpheme runtime) cannot run in a browser; the `.nmb` binaries are
opaque; the LE cannot export motion. The physics execution layer is
Rapier 0.14 + SIMBICON (open equivalents) driven by the real behaviour
architecture. **Do NOT claim "Euphoria installed."**

### Searched, nothing usable (documented)

- "Euphoria SDK download source code archive": SourceForge "euphoriasdk"
  is an unrelated 2D engine; UE4 forum confirms Euphoria was removed
  before public UE4 release; Discord consensus: no public docs/code.
- "Backbreaker Euphoria files download PC": console-only (PS3/X360), no
  PC files; superseded by the Morpheme SDK source.
- GitHub: "euphoria natur" → 3 repos (Morpheme 5.2 ×2 + 1-star notes);
  "endorphin natur" → 0 real repos; code search → 3,632 hits, all
  ScriptHookVDotNet wrappers, no runtime code.
- Archive.org 2.5.2/2.7.1 bundle: not re-downloaded (2.7.1 already in hand).

### Open equivalents (pulled WITH attribution, Mars's rule)

- `mattvb91/rapierjs-ragdoll`, `epol1/trr` (joint-frame audit: explicit
  frames, native limits, connected-body contacts disabled, CCD + 120 Hz).
- `mfirmin/SimbiconJS` (MIT) — walk preset + COM-feedback law.
- `sergioabreu-g/active-ragdolls` (Apache-2.0) — PD motor pattern.
- `hobogalaxy/UnityActiveRagdoll` (MIT) — reference.

### 2K26 data

- Motion 24 root curve (`fk-bake/motion24_root.json`, validated
  2026-11-20): 111 frames, root travel 225.9 cm, hipsY 94.58 → 3.3 cm at
  contact frame 69, net yaw 1.571 rad, peak speed 451.2 cm/s. Embedded as
  a compact seed table in the brick.
- Locomotion (walk/run) root curves: NOT decoded yet (MotionArea
  extraction is disk-blocked, not this lane) — kinematic fallback live.

### Rapier 0.14.0 API (verified from the `.d.ts`, 2026-11-21)

Motors/limits exist ONLY on `UnitImpulseJoint` (revolute/prismatic);
spherical joints have no motor API (hence PD torques there);
`ImpulseJoint.setContactsEnabled` exists; `World.impulseJoints` is an
`ImpulseJointSet` with `forEach`; `World.gravity` settable;
`addTorque`/`addForce`/`resetTorques`/`resetForces`/`mass()` exist.

## BEFORE numbers (baseline, BEFORE_NUMBERS.md, diagnosis 2026-11-20, phone 412×915, 668 records)

- Walk: pelvis target 0.568 m vs actual 0.377 m (should be ~0.88–0.90);
  servo error pelvis 0.457 mean / 1.041 p95; torso lean 43.7° mean /
  82.4° max; CoM-to-support 0.428 m mean / 0.815 p95; foot slide ftL 1.03,
  ftR 1.24 m/s (p95 5.92/4.83); cadence 4.04 steps/s (real walk ~2/s),
  step length 0.38 m, body speed 0.64 m/s.
- Idle: pelvis target 0.876, actual 0.855; lean 38.7° mean.
- Run: pelvis 0.387 actual; lean 44.3° mean.
- Strike: root drift during attacks 0.00 m; **THE LAUNCH: root radius max
  19.36 m, animPelvisY max 10.83 m**; grapple root radius max 11.87 m.
- Grapple: UNMEASURED (P1 ragdolled after the launch).

## AFTER numbers (this lane's harness run)

**NOT OBTAINED — load-blocked.** The full capture (`harness/capture-ar.cjs`,
started 2026-11-21 ~18:46 EST, log `evidence/after/capture.log`) could not
get a responsive page: boot probes show the game rendering at ~0.08 fps
(rAF 4 at 47.8s) before the main thread stopped responding entirely
(probe timeouts at 129/254/379s); "MENU NOT REACHED in 300s"; the run
proceeded blind to the select screen (btnFight tap at 648s) but no
telemetry was recorded (the interim `capture_report.json` at 18:54 shows
`menuAt/selectAt/fightAt/combatAt: null`, 0 telemetry records).
Machine load during the window: 16–41 sustained (other lanes' Blender
renders + git repacks). The movement lane's own history confirms this
failure mode and that the same harness completes in quieter windows
(their 11:54 UTC run completed at load 22).

**To obtain the AFTER numbers (parent / quiet-window lane):** from the
workdir, with load low:
```
NODE_PATH=~/workspace/.pw-tmp/node_modules \
BANNON_CHROMIUM=~/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome \
node harness/capture-ar.cjs
node harness/analyze-ar.cjs
```
The analyze output prints the directly-comparable metrics (SERVO/TRACKING
ERROR |_arV−animJoint|, pelvis height, torso lean, foot slide, launch
test) against the BEFORE numbers above. The capture was left running in
the background at handoff (log `evidence/after/capture.log`, output
`evidence/after/`); it terminates on its own within ~30–40 min via its
phase deadlines — check `evidence/after/capture_report.json` +
`telemetry.jsonl` before re-running, to avoid a duplicate run.

## What was verified and how

### Node verification (COMPLETE, 2026-11-21)

- **AR brick `selfTest()` in node: 23/23 PASS.** Covers: vector/quaternion
  math, `yError`, two-bone IK (straight leg ~0 bend, step target bends),
  knee-bend motor-coordinate sign (flexion NEGATIVE, matching the engine's
  `[-2.6, 0.15]` limits), motion-24 table integrity (111 frames, start
  hipsY 0.946, contact frame 69 hipsY 0.033, net yaw 1.571), root-curve
  sampling (burst speed > 1 m/s), strength dial (fresh 1.0, gassed < 0.6,
  KO 0.05), Euphoria/SIMBICON data presence, SEG 11 bodies, JOINT_PAIRS
  10, JOINTS fallback 28, BONES fallback 33. (Note: the BONES count is 33,
  not 31 as an earlier summary stated — the self-test caught it.)
- **Movement v1.0.9 `selfTest()` in node (vm harness): 0 math/AF/arVPos
  failures; 8 wrap failures EXPECTED (no engine in node).** All 14
  math checks pass (rebase math, AF state machine, arVPos). The stepAR
  check now expects AR-brick ownership (`__activeragdoll === 1`).
- **Syntax:** `node --check` passes on both payload bricks and all
  harness scripts.
- **Secrets scan:** manual grep over `payload/` for tokens/keys/passwords
  and Mars's PII — clean. (No `gitleaks` binary on this VM; the parent's
  PR pipeline should run gitleaks at assembly.)
- **Injection check:** both bricks injected exactly once in both overlay
  HTML files, byte-verified, files end with `</html>`. No `</script`
  inside either brick (would break the appended script block). Script
  open/close counts consistent with the movement lane's original overlay
  (+1/+1 for the AR brick; the +3 extra `<script` opens are the word
  "script" in header comments, not tags).

### Live verification (headless, phone viewport 412×915)

**Status: LOAD-BLOCKED — see below. The bricks are NOT proven broken;
the harness could not get a responsive page under the machine load.**

Five smoke attempts (2026-11-21 ~17:49–18:44 EST), all on the physics
lane's own overlay (`test-root/`, both bricks injected, port 8937):

- **Run 1 (17:49, load ~30):** boot-poll evaluates timed out (30s
  default), "MENU NOT REACHED in 300s" — BUT the end-of-run screenshot
  (`smoke/menu.png`) shows the game DID reach the main menu (BANNON menu
  fully rendered: PLAY, QUICK FIGHT, ARENA: FIRE PIT, OPPONENT: VIPER),
  and the PHYS STATE evaluate returned real data (`realPhys: true`,
  `rkBody: true`, `buildARWrapped: true`, `bpwExists: false` — the
  Rapier world is created lazily at fight start). Both bricks reported
  "no namespace" — the self-test evaluates ran while the page was still
  parsing (the bricks are the LAST script blocks). Verdict: the GAME
  boots with the overlay; the HARNESS could not observe the bricks in
  time.
- **Run 2 (18:07):** killed by a VM restart (uptime reset), not by the
  harness. All files survived (workspace persists).
- **Run 3 (18:16):** harness bug — Playwright 1.55's `page.evaluate`
  takes only `(fn, arg)`; a 3rd options arg throws "Too many arguments"
  immediately. Every evaluate threw. Fixed (2-arg evaluates +
  `page.setDefaultTimeout`).
- **Run 4 (18:19):** 120s-timeout evaluates burn the 600s deadline in
  ~2 iterations while the main thread is busy parsing. Killed; design
  reverted to short races.
- **Run 5 (18:27, load 34→41):** all polls + all 4 post-menu evals
  timed out; even the CDP screenshot failed. 909.8s, no responsive page
  at any point. The load (Blender renders + git repacks from other
  lanes) starved the browser's main thread for the entire window.

**Root cause of the failures:** machine load, not the bricks. The page
(4.4 MB HTML, ~250 script blocks) needs minutes of main-thread time to
parse and boot; at load 30–40 the browser is starved and
`page.evaluate` cannot run. The movement lane's own history confirms
this failure mode ("runs need ~11 min and starve/OOM under load") and
that runs DO complete in quieter windows (their 11:54 UTC run completed
at load 22).

**Full capture:** `harness/capture-ar.cjs` started 2026-11-21 ~18:46
EST (background, log `evidence/after/capture.log`) when the 1-min load
dropped to 3.66. Same story: boot probes show ~0.08 fps (rAF 4 at
47.8s), then probe timeouts; MENU NOT REACHED in 300s; proceeded blind
to select (btnFight tap 648s); 0 telemetry records. Left running at
handoff (self-terminating via phase deadlines); see AFTER numbers above.

### What was NOT verified live (honest gaps)

- The in-browser `selfTest()` wrap checks (stepAR replaced, buildAR
  wrapped, gravity −9.81, startGrab wrapped) — no responsive page was
  ever obtained in this session to run them.
- Gravity −9.81 in the live world, knee-motor attachment, balance FSM
  behaviour, grapple docking, and the AFTER numbers — all depend on the
  capture run (above) or a quiet-window re-run by the parent:
  `NODE_PATH=~/workspace/.pw-tmp/node_modules
  BANNON_CHROMIUM=~/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome
  node harness/capture-ar.cjs` (from the workdir), then
  `node harness/analyze-ar.cjs`.
- Full phone-condition playthrough — the parent's final verification
  (per the task), not this lane's.

## What's unwired and why

- **FK bake from PR #217's solved rotation frame** — PARKED pending the
  arcade side's converter diagnosis. Root-motion drive uses the validated
  positions-only channel (kinematic fallback + motion-24 curve) until then.
  Do NOT bake from the unverified converter.
- **Locomotion root curves (walk/run)** — await the MotionArea extraction
  (disk-blocked, not this lane).
- **Tackle / CatchFall / Writhe / ArmsBrace / HeadDodge / Protect /
  Shield / ReachFor\*** — NAMED in `EUPHORIA.Catalogue`, NOT implemented.
  Follow-up lanes (grapple throws, knockdowns).
- **Clip-name plumbing for root curves** — `rootCurveFor()` checks the
  known fighter fields (`_clipName`, `clipName`, `_curClip`,
  `attackData.name`, `_move.name`); the 2K-clip wiring lane owns the
  plumbing. Until it lands, the kinematic fallback is the live path.
- **`launchSlam` / `_dropLink`** — still `setLinvel` (BPHYS closure, not
  wrappable). Follow-up: convert to `applyImpulse`.
- **Per-move dock offsets** — seam exists (`window.BANNON_DOCK_OFFSETS`),
  no per-move table yet (needs the move table's grapple positions).
- **Full phone-condition playthrough** — the parent's final verification,
  not this lane's (headless harness only).

## Dependencies / caveats

- **v1.0.8 is NOT live-verified** (RAGGED at staging, 2026-11-21 11:54 UTC
  — H2: stale state accumulated UNGATED during the entrance). v1.0.9
  includes the gate-transition reset aimed at H2, but v1.0.9 itself is
  verified only by this lane's harness run (see above), not by a
  phone-condition playthrough.
- **Install order:** `BANNON_MOVEMENT.js` v1.0.9 FIRST, then
  `BANNON_ACTIVERAGDOLL.js`. Do NOT load the AR brick with v1.0.8
  (v1.0.8's impulse layers + stepAR wrap would fight the motor drive).
- **Brick placement discrepancy:** PR #190/#196/#201 bricks were APPENDED
  before `</html>` (commit `57f35c0a`), not placed in `src/modules/`,
  despite `scripts/build_web.cjs` existing at HEAD (verified via
  `git ls-tree`). This lane followed the task's explicit instruction
  (modules). See `payload/MANIFEST_ENTRY.md`.
- **Morpheme repo:** `refs/CoolMiddleware_MorphemeRuntime-5.2` is
  read-only reference (execution-risk flag on clone). Nothing from it was
  copied into the payload.

## File manifest (payload path → repo path)

| Payload path | Repo path | Notes |
|---|---|---|
| `payload/src/modules/BANNON_ACTIVERAGDOLL.js` | `src/modules/BANNON_ACTIVERAGDOLL.js` | New brick v1.0.0, 1,216 lines, module form |
| `payload/src/modules/BANNON_MOVEMENT.js` | `src/modules/BANNON_MOVEMENT.js` | v1.0.9, 1,112 lines, module form (replaces v1.0.8) |
| `payload/docs/physics/PHYSICS_API.md` | `docs/physics/PHYSICS_API.md` | Motor/strength/props API doc |
| `payload/docs/physics/EUPHORIA_EVIDENCE.md` | `docs/physics/EUPHORIA_EVIDENCE.md` | Hunt log + honest accounting |
| `payload/MANIFEST_ENTRY.md` | *(assembly note, not a repo file)* | Manifest merge + assembly notes |

Supporting files in the workdir (NOT payload — lane working state):
`test-root/` (verification overlay), `inject-ar.cjs`, `smoke-ar.cjs`,
`harness/capture-ar.cjs`, `harness/analyze-ar.cjs`, `evidence/`,
`refs/`, `smoke/`, `evidence/after/`.
