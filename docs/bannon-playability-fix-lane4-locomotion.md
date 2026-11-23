# Bannon playability — LANE 4: locomotion has no weight or stepping
Date: 2026-11-23. Owner playtest 2026-11-23 ~07:49 EST: characters move like
Human Fall Flat ragdoll marionette puppets — held up and shaken around, no
weight, no stepping like WWE 2K26, not walking.

Standing rule applied (owner, 2026-11-23, added to AGENTS.md/MEMORY.md while
this lane ran): **2K26 first, owner's mechanics on top.** The real 2K26
animation is the base layer for every move; physics/mechanics layer on top of
it, hand in hand. Never replace the base 2K26 animation with a stand-in, never
skip the base layer. That rule decides this lane's fix: the base walk/run/idle
must be real 2K26 clips, not the MoMask-generated GEN_ clips and not the
procedural oscillator alone.

Traced on: `~/workspace/bannon-append-wire/sim/repo/BANNON_v150.html`
(6,139,515 B, the append_all sim engine) and
`~/workspace/bannon-animations-live/BANNON_v150.animlive.html`.
The live build (http://132.145.194.139/bannon/BANNON_v150.html, 5,614,597 B,
2026-11-22 16:49 GMT) is stale and was NOT re-read this lane; everything
below is about the engine copies, not a live phone run.

## 1. How locomotion actually works in the engine

### What drives the fighter's position: a scalar integrator, not root motion
- `Fighter.prototype.move2D(ix, iz, dt)` — engine line 13481. It integrates
  two plain numbers: `this.x`, `this.z`.
  - Speed: `1.35 * (running && zone==='RING' ? 1.8 : 1)` (line ~13520).
    `this.running` is a boolean flag set from `runCharge > 0.4`; there is
    **no 'run' state** — a running fighter's `state` stays `'walk'`.
  - `this.x = nx; this.z = nz;` clamped to arena bounds; body-push
    ("forklift") shoves the opponent's `x/z` directly. No velocity, no
    acceleration, no gravity, no ground reaction. `root.position.y` is always
    `RING.floorY + zoneY (+ airLift)` — the body never leaves the floor
    except by scripted airLift.
- The group follows the scalars: `updateProcedural` line 5368
  `this.root.position.set(this.x, RING.floorY + (this.zoneY||0), this.z)`,
  and again at line ~34519
  `if(this.root && !this.airLift) this.root.position.x = this.x,
  this.root.position.z = this.z;`.
- Player input: `readPlayerInput(dt)` line ~14860: if state is idle/walk and
  stick magnitude > 0.06 → `p.state='walk'; p.move2D(mx, mz, dt);` if the
  stick centres → `p.state='idle'`. State is assigned directly everywhere;
  there is no `Fighter.prototype.setState` method in this engine (see §1.4).
- Knockback/rebound also write `this.x/z` directly (`update`, lines
  ~5080–5100: `this.x = this.x + this.vx*dt`, friction decay; rebound
  `this.x + reboundDir.x*5.0*dt`).

### What pose the body holds while moving: a guard stance, frame-0-like
- `updateProcedural` dispatch, line 5387: `case 'walk':
  if(!_clipDriving) this.poseGuard(dt, true);` — walking IS the guard pose.
  There is no `Fighter.prototype.poseIdle` anywhere (the STATE_CLIP header,
  lines 65793–65814, says so; idle falls to `default:
  this.poseGuard(dt, this.style==='CAPOEIRA')`, line 5405).
- `Fighter.prototype.poseGuard(dt, walking)`, line 5675. It pins the body to
  fixed literals: pelvis `(-0.02, 0.88, …)`, chest `(0.08, 1.28, 0)`, head
  `(0.04, 1.63, …)`, hands at chin `haL (0.28, 1.52, 0.14)`,
  `haR (0.24, 1.50, -0.11)` (lines ~5720–5760). The stance = frame 0 of a
  pose, held while the group slides.
- The walking branch (line ~5835) advances `this.walkPhase` by
  `dt * rate * (1 + |wantMove|*spd) * runMul * gait` and adds hip sway/dip
  (`hipSway sin(p)*0.07`, `hipDrop |cos(p)|*0.055`), spine yaw, and an arm
  swing — BUT the arms only swing when the opponent is far away. Lines
  ~5880–5920: `_guardWant = (oppD < 2.6) ? 1 : 0`, smoothed into
  `_guardBlend`; hands blend between GUARD (chin) and STRIDE (waist,
  `y 1.06`, fore/aft swing `±0.30`). In a fight the opponent is almost
  always inside 2.6 m, so `_guardBlend → 1` and the arms stay at the chin
  with only a 0.05 m sideways sway. That is exactly the owner's "no arm
  sway above the waist".
- The engine's own comment at lines 5682–5700 admits the walk branch once
  never ran at all (`walking` arrived `undefined` in 51/51 sampled calls);
  it now re-derives `walking` from state/wantMove/running. The branch runs
  now, but it is still a sine oscillator, not a captured gait.

### Foot planting: procedural, oscillator-driven, and fought by later layers
- `Fighter.prototype.solveFootIK(dt, walking)`, line ~5938 (called at the
  end of `poseGuard`). It has a real world-lock: a planted foot's world-X
  anchor is captured (`_anchorL/_anchorR`) and the local target is held at
  `anchor - bodyX`, stride 0.46 m, stance fraction 0.62, swing lift 0.17 m,
  footfall fires `footfall()` (camShake 0.012) on plant, `_stepDip` on land.
  Since v150 it also steps on any real translation (`|vx|/dt > 0.15` →
  `walkPhase += (|vx|/0.32)*PI`, ~one step per 0.32 m) in ANY state.
- But the feet are driven by `walkPhase`, a free-running oscillator, not by
  a clip and not by ground contact. And `updateProcedural` keeps writing
  after `poseGuard` returns: the planted-stance drop (line 5425,
  `STANCE_DROP 0.085`, ×0.8 in walk), the hit-reaction foot plant, the
  per-joint spring step (`J.step(dt, halfLife)`, half-life 0.065 idle/walk,
  lines ~5560), spinal torsion, `solveLimbIK()`, the foot-anchor clamp, and
  a hand-clamp block (lines ~5660) that re-pins `haL/haR` to the guard
  whenever `|pos.z| > 0.31`. A clip that stamps joint targets is one writer
  among many; the springs smear it (see §1.3).

### Idle/walk blend: exists, but only between two procedural poses
- `_blendDurFor(from, to)` lines 30881–30886: `walk←idle 0.10 s`,
  `idle←walk 0.09 s`, `idle←attack 0.12 s`. The blend interpolates joint
  targets between procedural poses. There is no clip-to-clip blend for
  locomotion because no locomotion clip is ever selected (see §1.4).

### Physics vs animation: animation is a follower, physics is a follower too
- `ACTIVE_RAG` defaults `false` (line 3485). Rapier (`window.RK_BODY`,
  `BPHYS.stepAR(this)` line 5118) drives rigid-body motors TOWARD the
  animated targets (`animJoint()`); `worldJoint()` reads the smoothed
  physics bodies for rendering when present. So even with physics on, the
  procedural spring pose is the authority and physics chases it — nothing
  in the chain is driven by weight, momentum, or ground contact. The
  "weight" the owner is missing has no source anywhere in the loop: no
  mass, no ground-reaction force, no root motion, no captured gait.

### 1.4 The two clip paths that look like they should fix this — and why neither does
(a) **Brick 53 / ANIM_LIB / `playAnimClip` — dead on the fighters the owner plays.**
- `window.ANIM_LIB = []` (line 34854); `ANIM_TAXONOMY` (lines 34675–34678)
  defines IDLE/WALK/RUN categories with keywords, but no entry ships in the
  engine — the only population path is the manual FBX/GLB import UI
  (`importFBX`/`importGLTF`, lines ~34860–34940).
- `Fighter.prototype.playAnimClip(categoryKey, opts)` (line 34959) finds an
  ANIM_LIB entry and plays it on `this._animMixer` — but
  `_b53_initMixer` (line 34950) returns early `if(!this.model) return;`,
  and `this.model` is NEVER set by the Fighter constructor: the live body
  is the procedural `this.root` Group + `this.seg` meshes (built in
  `buildMesh`, line ~4256). `this.model` exists only when a GLB is bound
  via `loadFighterModel` (lines 7955–7957, 18153). On a procedural fighter,
  `playAnimClip` silently does nothing.
- The state→category auto-play bridge (lines 35003–35035: MAP
  `idle→IDLE, walk→WALK, run→RUN`, loop for idle/walk/run) is gated on
  `fighter.useAnimBridge = true` (default off; only the Brick-53 UI toggle
  at ~35192 sets it) AND on wrapping a `Fighter.prototype.setState` that
  does not exist: line 35004 `const _origSetState =
  Fighter.prototype.setState;` followed by `if(_origSetState){…}` — the
  only `setState` definition in the file is that wrapper itself (line
  35006). State is assigned directly (`p.state='walk'`, line 14883), so
  the bridge never fires even if enabled.
- `startAttack` (line 39841) fires `playAnimClip` only for moves with
  `source:'FBX' + animKey` — the chop path. Nothing equivalent exists for
  locomotion.

(b) **BANNON_STATECLIP — the one path that DOES drive locomotion clips, but with the wrong clips.**
- Module at lines 65793–66010. Catalogue (lines 65841–65843):
  `IDLE: [BOX_IDLE, GEN_IDLE_STANCE, GEN_GUARD_HIGH,
  ACTION_IDLE_TO_STANDING_IDLE]`, `WALK: [GEN_WALK_FWD]`,
  `RUN: [GEN_RUN_FWD]`. Its own comment: "BOX_IDLE is a full 52-bone
  capture; the GEN_ entries are 17-bone MoMask-generated stances."
- It wraps `poseGuard` (lines ~65970–65995): after the base pose runs, it
  calls `stamp()`, which picks a clip per fighter (deterministic hash of
  name+category, overridable via the `bannon_moveset_slots` store) and
  plays it through `window.studioApplyClipPose(f, clip, phase, weight)`
  (line 21245) — which writes joint targets (`J.set(...)`) and stamps
  `_clipDriveAt`. Walk phase comes from the engine's own stride:
  `ph = (walkPhase / 2PI) % 1` (lines ~65950), i.e. distance-matched, not
  wall-clock — the right idea. It has a measured loop gate (`loops()`,
  lines ~65860: max first↔last joint delta ≤ 45°, `LOOP_MAX_DEG`) that
  already rejected `ACTION_IDLE_TO_STANDING_IDLE` (338.8° closure).
  It reports residency/applied counts in `BANNON_STATECLIP.stats()`.
- Why the owner still sees no stepping: (i) the GEN_ clips are
  MoMask-generated 17-bone stand-ins, NOT 2K26 — under the owner's new
  rule they cannot be the base layer; (ii) residency is not guaranteed —
  clips come from `STUDIO.clips`, fed by a boot fetch of
  `assets/moves/clips/core.json` (or the GitHub-raw CDN copy) plus
  on-demand `loadClipFor` (lines 36183+, 47600) and a `warm()` at +4 s;
  if a clip is not resident, `clipFor` returns null, `ST.missing++`, and
  the procedural guard stands — no error, no visible fallback; (iii) the
  clip only owns the 17 bones it carries, and the layers after the stamp
  (spring step, stance drop, `solveLimbIK`, foot-anchor clamp, hand-clamp)
  keep writing. This lane did NOT headless-prove residency or applied
  counts in a match — that is an open measurement, not an assumption.
  The fix in §3 replaces the catalogue, it does not re-derive this module.

### Why it looks weightless — ranked causes
1. **No real walk/run/idle clip on the live path.** Stance is the guard
   pose held at frame 0 (poseGuard literals); the only locomotion clips
   referenced anywhere are the MoMask GEN_ names via STATE_CLIP, and their
   residency in a real match is unproven.
2. **Position is a scalar integrator, not root motion.** The body translates
   at a constant 1.35 m/s (×1.8 running) while the pose is static; stride
   and displacement are coupled only by a sine oscillator.
3. **The guard wins near the opponent.** Arm swing exists only when the
   opponent is > 2.6 m away; in a fight the hands stay at the chin.
4. **Everything is smeared by springs.** Per-joint half-lives (0.065 s
   idle/walk, feet 0.38×) mean joint targets are chased, never reached
   instantly; the 120 ms clip-authority window (`_clipDriveAt`) is shorter
   than most gait events.
5. **Physics chases the pose, never leads it.** Rapier/active-ragdoll (off
   by default) motors toward procedural targets; there is no weight source.

## 2. Inventory: what walk/run/idle clips actually exist

### 2K26 stock — NO verified walk/run/idle. The flagged 0x1F79 is NOT a walk.
- Decoded MotionArea bank: 959 files in
  `~/workspace/bannon-2k26-extract-batch/motionarea/decoded/` (manifest
  974 rows / 959 unique, `motionarea/clips-manifest.json`). The manifest
  states the motion-id→move-name join is UNRESOLVED: entries are identified
  by motion_id only, no names. **No named walk/run/idle clip has been
  identified in 2K26 stock this lane.**
- `F3C1559342931F79` (motion_id 26008, bank
  `MotionArea_26000_26500.clips`, 311 frames @ 60 fps = 5.183 s, 64 tracks)
  — VERIFIED PRESENT, **NOT verified as a walk, and the data argues
  against it**: a walk loop is ~1–2 s with small net travel and first≈last
  closure; this is 5.18 s long with translation ranges up to ~183 units on
  some bone tracks (e.g. bone `1F4DA262FC146772`: x range 69.9, z range
  40.8, end `[-45.14, 0, 38.97]`). That is a long move/sequence, not a
  gait loop. Do NOT use it as the walk.
- Likely source of the flag: an ID collision. **VPW2 clip `0x1F79` is a
  different clip** (see below) — a 16-frame walk-candidate. The "0x1F79
  walk candidate" almost certainly conflated the VPW2 file_id with the
  tail of the 2K26 clip hash `…1F79`.
- 2K26 AnimIT bank (per `bannon-all-animations-clips-sources.md:103`):
  932 moves / 4,829 clips, 169 decoded, 97 clips / 26 motions landed
  (PR #231). The same line states the standing fact this lane confirms:
  **only chop 4662 is proven live in a match (PR #353), and stance =
  frame 0 of the chop.** Idle/walk/run is listed there as the FIRST pull
  still to do (`pull-animit-*.sh` on VM; land per-clip JSON in
  `assets/moves/2k26/clips-animit/`), not done.
- 2K19: no decoded locomotion clips found in the workspace this lane.
  The 2K19 work present is textures/stages, not motion.

### VPW2 — 6,291 converted, candidates exist, NONE verified as a loop, and they cannot drive the rig yet
- Converted dir: `~/workspace/bannon-vpw2-batch/clips/` (6,291 files) and
  `~/workspace/bannon-big-batch/vpw2/clips/` (6,291); manifest
  `bannon-big-batch/vpw2/vpw2-manifest.json`: total 6291, passed 6291,
  failed 0. Converter `tools/aki/aki_to_bannon.py` v3.2 (per-clip `_aki`
  header: "VPW2 W2 decode, 6,291 clips").
- Format (verified on `VPW2_1F79.json`, `VPW2_1A90.json`): `{dur, keys:
  [{t, pose: {pelvis, spineLow, …, ftL, ftR: [x,y,z]}}]}` — **position
  poses only, no rotations/quaternions.** The `_aki` header states
  `root: OM-y pelvis height, whole body rides; OM-x/z dropped (v1)`.
  So a VPW2 clip carries NO root motion (travel was dropped at conversion)
  and NO joint rotations. It cannot be played on the rig as-is: the
  position-to-rig IK retarget build is still owed (stated honestly — that
  build does not exist yet), and locomotion additionally needs root-motion
  reconstruction from the NPY source (OM-x/z), i.e. a re-conversion, not
  just a retarget.
- Locomotion scan (`bannon-all-clips-100/vpw2-locomotion.json`, 1,478
  system clips only — NOT all 6,291; classes are heuristic OM-travel
  labels, NOT verified identities): 140 idle-candidate, 374
  walk-candidate, 763 run-candidate, 201 other.
  - Idle, strongest (≥20 frames, 0 net travel): 12 — `0x1A94, 0x1A95,
    0x1A96, 0x1A97, 0x1E95, 0x1E97, 0x1F74, 0x1F75, 0x1F77, 0x1F78,
    0x1F7D, 0x1F7E`. Candidates only; none eye-checked.
  - Walk, plausible (15–40 f, 1–6 units/frame, net > 30): 16, including
    `0x1C69, 0x1CC0, 0x1D40, 0x1E78, 0x1E96, 0x1F09, 0x1F30, 0x1F31`.
    `0x1F79` itself: 16 f, net 104.1, 7.33 u/f — walk-candidate by travel,
    but 16 f at 60 fps is 0.27 s, far short of a gait cycle; it is a
    fragment, not a loop.
  - Run loops (`vpw2-locomotion-loops.json`): 20 entries, ALL
    `run-loop?`, ZERO walk-loop entries. Best closure: `0x2011`–`0x2018`
    (24 f, straight 0.89, closure_max 19.0 u10) — but 2011–2018 carry
    IDENTICAL stats, i.e. one motion repeated across slots: count it as
    ONE motion, not eight. Next: `0x2015/0x2016` (30 f, closure_max 35.0).
    All still `?` — loop-closure measured on OM only, never rendered.
- Bottom line for VPW2: candidates to verify, zero verified loops, and
  unplayable on rigs until the IK retarget (+ root-motion re-conversion)
  lands. VPW2 is the SECOND locomotion source, not the first.

### What IS verified as real and playable today (for contrast)
- The 27 decoded 2K26 mod moves via the anim-live wire (RECORD.md):
  quaternion tracks, `buildThreeClip` → `THREE.AnimationClip` →
  `ANIM_LIB` `MOD_<id>` → `playAnimClip` (headless-proven 27/27).
  That proves the 2K26 quaternion path works. Locomotion needs the same
  path with locomotion clips — the clips are the missing piece, not the
  player.
- STATE_CLIP's own loop-gate measurements (engine lines ~65850):
  BOX_IDLE 0.0° closure, GEN_IDLE_STANCE 18.0°, GEN_GUARD_HIGH 35.9°,
  ACTION_IDLE_TO_STANDING_IDLE 338.8° (rejected). These are the only
  loop-closure numbers measured on clips that ship in the engine.

## 3. The concrete fix

### Order (owner rule): 2K26 locomotion first, VPW2 after its retarget, procedural layers stay on top
1. **Identify the real 2K26 locomotion motions.** Resolve the
   motion-id→move-name join for the MotionArea banks, or scan the 959
   decoded clips for the loop signature (duration 0.8–2.0 s, net travel
   consistent with speed, first≈last pose closure ≤ 45° — the same
   `loops()` gate STATE_CLIP already uses). Pick ONE walk, ONE run, ONE
   idle. Expected home: `assets/moves/2k26/clips-animit/` + manifest
   refresh (the AnimIT pull the sources doc already lists as next).
   Explicitly NOT `F3C1559342931F79`/26008 (5.18 s, huge travel — not a
   gait loop) and NOT the GEN_ MoMask clips (stand-ins, not 2K26).
2. **New brick in the anim-live kit: `BANNON_LOCOMOTION`** (new file,
   same kit as `BANNON_ANIM_LIVE`, same splice pattern). It reuses the
   proven anim-live conversion, it does not invent a new one:
   - `buildThreeClip(hash)` from `_frag_BANNON_ANIM_LIVE.js` lines
     40–90: `convertQ` (clip `[w,x,y,z]` → three, D-conjugated about X),
     `convertT` (`(x,-y,-z)` cm → m), skip `'vector'` entirely (tear
     fix), skip `J_Opponent/J_Cam1/J_Dock`, skip `J_Root` **position**
     (root motion = group).
   - Register the three clips in `ANIM_LIB` as categories `WALK`,
     `RUN`, `IDLE` (the taxonomy keys already exist at lines
     34675–34678), pre-built at match load via `registerAll()`-style
     warm-up so there is no first-step hitch.
3. **Root motion drives the group; the clip drives the body.**
   - Extract the `J_Root` translation track separately (it is skipped
     from the pose tracks for a reason — see RECORD.md: "J_Root
     translation lives on the fighter GROUP not the bone"). Per frame,
     apply the clip's J_Root delta (converted, cm→m) to the fighter's
     `x/z` (the same scalars `move2D` writes), instead of `move2D`'s
     flat 1.35/×1.8 integrator. `move2D` becomes intent + speed input
     (direction, walk-vs-run target speed); the clip's stride sets the
     actual displacement. That is the distance-matching STATE_CLIP
     already does for phase (`ph = walkPhase/2PI`); this fix makes it
     true for displacement too, so feet cannot skate.
   - Hips-driven movement: the pelvis height/bob and lateral sway come
     from the clip's pelvis track (via `studioApplyClipPose`, which
     writes `J` targets), NOT from the `hipDrop`/`hipSway` sine in
     `poseGuard`. The oscillator stands down while a loco clip drives.
4. **Wire it where movement actually happens — the procedural path, not the dead bridges.**
   - Do NOT wire through Brick 53's `setState` bridge (no `setState`
     method exists; `useAnimBridge` defaults off; `playAnimClip` is a
     no-op without `this.model`). Do NOT wire through `playAnimClip`
     for the fighters the owner plays (procedural, no `this.model`).
   - Wire through **STATE_CLIP's `stamp()` path** (lines ~65920–65965):
     replace its `CAT` catalogue (`IDLE/WALK/RUN` at 65841–65843) with
     the real 2K26 clip names once they are resident in `STUDIO.clips`
     (via `core.json` or `loadClipFor`), keeping its loop gate, its
     per-fighter deterministic pick, and its `stats()` counters
     (`appliedBy.IDLE/WALK/RUN`, `missing`, `rejectedNoLoop`) as the
     proof channel. `studioApplyClipPose` (line 21245) already writes
     `J` targets and stamps `_clipDriveAt`, which makes `poseGuard`
     stand down for 120 ms — that authority window is the mechanism,
     keep it.
   - Gate the layers that fight the clip, only while a loco clip drives:
     `solveFootIK`'s oscillator must take foot targets FROM the clip's
     foot tracks (planted foot keeps the world-lock anchor logic, but
     the anchor comes from the clip plant, not from `walkPhase`);
     the hand-clamp block (~5660) must not re-pin hands to guard during
     stride; the stance-drop block stays (it is the on-top weight layer).
     Footfall/`_stepDip`/camShake fire from the clip's planted→swing
     transitions, not from the oscillator.
   - Idle↔walk↔run blending: keep `_blendDurFor` (walk↔idle 0.10/0.09 s,
     lines 30885–30886) and the `loops()` 45° closure gate so only true
     loops loop; run is a speed state of the same walk path
     (`this.running` flag, state stays `'walk'`), so the run clip is
     selected by `running`, exactly as `stamp()` already does
     (`walking ? (f.running ? 'RUN' : 'WALK') : 'IDLE'`).
   - GLB-model fighters (if/when bound): the same three clips registered
     in `ANIM_LIB` CAN then play via `playAnimClip` with a real mixer —
     but only after a state poll is added, because state is assigned
     directly and the `setState` hook never fires. Secondary; the
     procedural path is the fix for the build the owner plays.
5. **Weight (on top of the 2K26 base, per the owner rule):** keep the
   existing procedural layers as the on-top layer — stance drop
   (0.085), foot world-lock, hip dip per footfall, `_stepDip`, footfall
   camShake — but drive their TIMING from the clip (foot plant events),
   not from the oscillator. Do not add new physics first; Rapier stays a
   follower until the base gait reads right.

### What is provable headless now vs what needs work first
- Provable headless NOW (same harness style as
  `test_anim_live_chain.cjs`): the `BANNON_LOCOMOTION` brick loads;
  `buildThreeClip` builds WALK/RUN/IDLE from already-decoded 2K26
  hashes; `ANIM_LIB` holds the three entries; `stamp()` selects them by
  state/running and `stats().appliedBy` counts them; the J_Root-delta →
  `x/z` mapping moves the group exactly the clip's travel per cycle
  (distance-match check: |group travel − clip travel| ≈ 0, no skate).
- Needs work FIRST: (a) identifying the real 2K26 walk/run/idle motion
  IDs (join unresolved; §2); (b) landing those clip JSONs in
  `assets/moves/2k26/clips-animit/` + manifest (VM pull, per the sources
  doc); (c) a live phone check that STATE_CLIP's `stats()` shows the
  clips resident and applied in a real match (residency is the open
  measurement — `core.json` fetch + `warm()`).
- Needs the IK retarget build first: ANY VPW2 locomotion (position-only
  poses, OM-x/z dropped). VPW2 walk/run/idle is phase 2 of this lane,
  after the 2K26 base lands — do not block the 2K26 fix on it.

## 4. Merge-job bucket
- **Anim-live kit: `tools/bricks-2k26/anim-live/`** — the same bucket the
  owner already decided for the 11 small kit files (PR #424 Q4). New
  brick file alongside `BANNON_ANIM_LIVE` (e.g.
  `BANNON_LOCOMOTION.html` / `_frag_BANNON_LOCOMOTION.js`), spliced by
  the same `splice_anim_live.py` pattern into the appended engine. NOT a
  new top-level brick family, NOT a new merge job.
- Touching points outside the kit file: the STATE_CLIP `CAT` catalogue
  (engine lines 65841–65843 — a small, named edit, not a rewrite) and
  `assets/moves/clips/core.json` (clip residency for the three 2K26
  clips) + the clips-animit manifest. No push/merge/redeploy was done by
  this lane; the live build is still stale (see header).

## Open questions / measurements owed
- `BANNON_STATECLIP.stats()` in a live match: are `GEN_WALK_FWD` /
  `BOX_IDLE` resident and applied at all, or is `missing` climbing?
  (Decides whether the owner ever saw the existing STATE_CLIP path.)
- Real 2K26 walk/run/idle motion IDs (join or loop-scan, §3 step 1).
- VPW2 IK retarget + root-motion re-conversion (phase 2).
