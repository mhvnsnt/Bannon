# AKI (No Mercy) → Bannon Retarget Plan

**Date:** 2026-11-19 · **Status:** research only — no repo modified, no branch touched.
**Question answered:** how do WWF No Mercy animation clips become physics-driven
moves in Bannon — the choreography from the clip, the reality from Bannon's physics.
**First proof:** the Gore (running spear) on Wildebeest.

All line numbers below are `index.html` on branch `wwe2k-wireup`
(commit `55ec872`, verified in a read-only sparse clone). `BANNON_v150.html`
is a near-identical frozen snapshot (BPHYS present in both); `index.html` is
the working engine file. The build lane must confirm which file the live
deploy serves before editing either.

---

## 0. The headline finding: Bannon is already built for this

The T3 retarget failed its quality gate because Tekken 3's IK solver
**overwrites** Euler-driven limb slots from IK target channels, and the
converter only drove Euler joints — the AKI FK→IK step was never solved
(`AKI-BAKE-ROCK-2026-10-21.md`, W3c addendum). **That failure mode does not
exist in Bannon**, for a structural reason:

- Bannon's match engine consumes joint **positions**, not joint rotations.
  A clip sets per-frame **position targets** on the fighter's joints
  (`f.J`, `Spring3` targets), and Rapier joint motors chase them
  (`stepAR`, `index.html:14149`). There is no IK solver anywhere that
  could overwrite them. The position targets ARE the interface.
- Bannon already has a working clip pipeline for exactly this shape:
  `assets/moves/clips/*.json` (`{dur, keys:[{t, pose, bones, morphs}]}`,
  973 clips banked), loaded by `loadClipFor` (`index.html:33742`),
  sampled by `samplePose`/`sampleBones` (`index.html:18607/18620`,
  smoothstep interpolation), applied by `studioApplyClipPose`
  (`index.html:18829`), with fade in/out (`clipFadeWeight`, `:18796`)
  and a paired-clip receiver system (`PAIRS`/`driveReceiver`,
  `index.html:54509/54638`).
- Strikes already play clips: `poseAttack` (`index.html:4893`) calls
  `studioApplyClipPose(this, _mc, p)` and returns, skipping the
  procedural strike pose; the phase advances at the clip's own rate
  (clamped to a 0.34–1.50 s combat window, `CLIP_MIN_DUR`/`CLIP_MAX_DUR`).
  Hit/damage registration is independent of the clip, so a clip-driven
  strike still lands through the real physics (`physStrike`,
  `registerHit`).

So the retarget is **not** "solve FK→IK for a new target". It is:
**AKI clip → (approximate FK) → Bannon joint positions → existing clip
format → existing physics**. The work is the FK approximation and its
validation, plus wiring — not a new engine subsystem.

The shared unknown with T3 **does** carry over: the AKI FK composition
itself (pivot semantics, Movement-record role, hinge axes, hierarchy) was
never recovered from the ROM player code (W3b Finding 3). For Bannon that
unknown is downgraded from "unsolved blocker" to "approximate and validate":
an approximate FK produces positions directly, its error is measurable
against the stance control clip, and Bannon's springs + motors forgive
small errors (they low-pass and the physics adds weight). The clean fix —
recovering the player from `ovl_c`/`ovl_d` (Ghidra) or an emulator
watchpoint — remains the right long-term step, but the first proof does
not need it.

### The two physics systems — do not confuse them

| System | Where | What it is | Role in this plan |
|---|---|---|---|
| **Rapier active ragdoll** (`BPHYS`) | `index.html:13908+` | 11 rigid bodies/fighter, impulse joints, velocity-drive motors chasing `animJoint` targets; 1/120 s substeps | **THE match-engine physics. This is what clips drive.** |
| Cannon.js ragdoll (`buildPhysicalWrestler`) | `src/components/BannonSandbox.tsx:336` | 10 box bodies, ConeTwist constraints, poise PD motors | Sandbox demo component only. `index.html` contains zero references to CANNON. Not the match engine; not a retarget target. |

---

## 1. Joint map

### 1.1 Source: AKI 26 joints (authoritative order — `manifest.json["joints"]`)

> ⚠️ **Correction to `FORMAT.md`'s table:** the table in
> `work/FORMAT.md` (and the task brief) lists index 18 as
> `RightLegMovement`, skipping `UpperRightLeg`. The manifest and the v3
> converter (`aki_to_tekken3_v3.py`, `J` dict) agree on the order below.
> Trust the manifest.

| Idx | AKI joint | Kind | Channels |
|---|---|---|---|
| 0 | Pelvis | PR | [pivot_x s12, rotation u10, pivot_z s10] |
| 1 | OverallMovement | OM | [x s12, y u8, z s12] — root translation |
| 2 | LowerAb | PR | hinge |
| 3 | LowerAbMovement | MV | raw u8 triplet |
| 4 | UpperBody | PR | hinge |
| 5 | UpperBodyMovement | MV | raw u8 triplet |
| 6 | Neck | PR | hinge |
| 7 | Head | PR | hinge |
| 8 | LowerLeftLeg | PR | hinge (shin) |
| 9 | UpperLeftLeg | PR | hinge (thigh) |
| 10 | LeftLegMovement | MV | raw u8 triplet |
| 11 | LeftFoot | PR | hinge |
| 12 | LeftHand | PR | hinge |
| 13 | LeftFingers | PR | hinge |
| 14 | LowerLeftArm | PR | hinge (forearm) |
| 15 | UpperLeftArm | PR | hinge (upper arm) |
| 16 | LeftArmMovement | MV | raw u8 triplet |
| 17 | LowerRightLeg | PR | hinge (shin) |
| 18 | UpperRightLeg | PR | hinge (thigh) |
| 19 | RightLegMovement | MV | raw u8 triplet |
| 20 | RightFoot | PR | hinge |
| 21 | LowerRightArm | PR | hinge (forearm) |
| 22 | RightHand | PR | hinge |
| 23 | RightFingers | PR | hinge |
| 24 | UpperRightArm | PR | hinge (upper arm) |
| 25 | RightArmMovement | MV | raw u8 triplet |

19 PR (1-DOF hinge + pivot offsets) + 1 OM (root) + 6 MV (unknown role).
Rotation is u10, 1024 = full turn; unwrap modulo 1024 (W3c correction —
the old s8 reading truncated the top 2 bits).

### 1.2 Target 1: Bannon engine joints (`JOINTS`, `index.html:2622`)

28 joints. **Core 15** (authored in every pose — `slavePose`,
`POSE`, `authored_clips.json`): `pelvis, chest, head, shL, shR, elL,
elR, haL, haR, hipL, hipR, knL, knR, ftL, ftR`.
**Derived 13** (recomputed from the core by `_fillPose`,
`index.html:8517`, and by `readJoint` from the Rapier bodies,
`index.html:14057`): `spineLow, spineMid, neck, clavL, clavR, scapL,
scapR, faTwL, faTwR, wrL, wrR, ankL, ankR`.

Rest pose (`REST`, `index.html:2647`): pelvis y 0.90, chest 1.30,
head 1.67, shoulders z ±0.22, feet y 0.05. Forward is +X in fighter
local space; +Z is LEFT (confirmed by `tools/unirig/rename_bones.cjs`
and `REST`).

### 1.3 Target 2: Rapier bodies (`BPHYS.SEG`, `index.html:13909`)

11 bodies per fighter: `pelvis, torso, head, uArmL, lArmL, uArmR,
lArmR, uLegL, lLegL, uLegR, lLegR` (cuboid colliders, density 1).
Joints (`buildAR`, `:14111`): pelvis–torso spherical, torso–head
spherical, torso–uArm spherical, uArm–lArm revolute (**elbows forced
spherical** in `buildAR`), pelvis–uLeg spherical, uLeg–lLeg revolute
with limits `[-2.6, 0.15]` rad. No hand, foot, or finger bodies; no
separate neck/pelvis-segment bodies.

`BT` (`index.html:14108`) maps each body to the two engine joints
whose midpoint is its position target and whose direction is its
orientation target, e.g. `uArmL: [shL, elL]`, `torso: [pelvis,
chest]`, `head: [head, head]`.

### 1.4 Target 3: visual skeleton (UniRig → Mixamo names)

`tools/unirig/batch_rerig.py` rigs a raw GLB through the hosted UniRig
space ("real 28-joint skeleton"), then `tools/unirig/rename_bones.cjs`
renames `bone_N` → Mixamo names **by topology** (not index): `Hips,
Spine, Spine1, Spine2, Neck, Head, Left/Right Shoulder, Arm, ForeArm,
Hand, UpLeg, Leg, Foot, ToeBase` (22 named; up to 6 UniRig joints
keep `bone_N` names — see §5, open question 9).

`BONE_MAP_EXACT` (`index.html:16017`) binds each Mixamo bone to a
(fromJoint, toJoint) segment, e.g. `mixamorigLeftArm: shL→elL`,
`mixamorigSpine2: spineMid→chest`, `mixamorigLeftHand: wrL→haL`.
`updateFighterModel` (`index.html:16554`) aims each bone at its
segment with the roll-stable `_aimLocal` — **the GLB skeleton is
driven by joint positions, never by joint rotations**, except for the
optional `clipBones` channel (see §2).

### 1.5 The map: AKI joint → Bannon joint positions (via FK)

The retarget is FK, so one AKI hinge does not map to one Bannon joint:
it **rotates a chain segment**, and the Bannon joint positions are the
FK output. Read the table as "this AKI joint's rotation positions
these Bannon joints".

| AKI joint | Drives (FK) | Bannon joint(s) positioned | Rapier body oriented | Mixamo bone aimed |
|---|---|---|---|---|
| Pelvis | root orientation + position | `pelvis` (position) + whole-body frame | `pelvis` | `Hips` (via root follow) |
| OverallMovement | root translation | `pelvis` position (see §5 Q4 — OM-x/z handling undecided) | `pelvis` | — |
| LowerAb | pelvis→abdomen hinge | `spineLow` | `torso` (lower) | `Spine` |
| UpperBody | abdomen→chest hinge | `spineMid`, `chest` | `torso` (upper) | `Spine1`, `Spine2` |
| Neck | chest→neck hinge | `neck` (derived; FK value overrides the lerp) | `head` (lower) | `Neck` |
| Head | neck→head hinge | `head` | `head` | `Head` |
| UpperLeftArm | shoulder hinge | `elL` | `uArmL` | `LeftArm` |
| LowerLeftArm | elbow hinge | `haL` (via `wrL`) | `lArmL` | `LeftForeArm` |
| LeftHand | wrist hinge | hand orientation only — no Bannon position joint beyond `haL` | — (endpoint) | `LeftHand` (aim wrL→haL; rotation only via optional `bones` channel) |
| LeftFingers | finger curl | **NO counterpart** — no finger joints, no finger bones in `BONE_MAP` | — | — |
| UpperLeftLeg | hip hinge | `knL` | `uLegL` | `LeftUpLeg` |
| LowerLeftLeg | knee hinge | `ftL` (via `ankL`) | `lLegL` | `LeftLeg` |
| LeftFoot | ankle hinge | foot orientation only — `ftL` is the endpoint | — (endpoint) | `LeftFoot` (aim ankL→ftL; rotation only via optional `bones` channel) |
| UpperRightArm | shoulder hinge | `elR` | `uArmR` | `RightArm` |
| LowerRightArm | elbow hinge | `haR` | `lArmR` | `RightForeArm` |
| RightHand | wrist hinge | hand orientation only | — | `RightHand` |
| RightFingers | finger curl | **NO counterpart** | — | — |
| UpperRightLeg | hip hinge | `knR` | `uLegR` | `RightUpLeg` |
| LowerRightLeg | knee hinge | `ftR` | `lLegR` | `RightLeg` |
| RightFoot | ankle hinge | foot orientation only | — | `RightFoot` |
| LowerAbMovement, UpperBodyMovement, LeftLegMovement, LeftArmMovement, RightLegMovement, RightArmMovement (6× MV) | **UNKNOWN** — raw u8 triplets; role never recovered (W3b Finding 2) | If they are joint-local offsets, they perturb the FK; if they are something else, ignoring them may still be fine | — | — |

### 1.6 Mismatches, complete

**AKI joints with no Bannon counterpart**
- `LeftFingers`, `RightFingers` — dropped. Nothing in Bannon
  (engine joints, Rapier bodies, or `BONE_MAP`) has fingers. No
  visual loss at match camera distance; note it and move on.
- The 6 MV joints — role unknown; see §5 Q2. The first proof runs
  with them ignored and measures whether the stance control still
  reproduces a standing human.
- `LeftHand`/`RightHand`, `LeftFoot`/`RightFoot` rotations — no
  position expression (they sit at chain endpoints). Their rotation
  can only reach the model through the optional `bones` channel
  (`clipBones`, Euler per bone). Proof 1 omits them; they are polish,
  not blocking.

**Bannon joints/bones with no AKI source**
- `clavL/R`, `scapL/R`, `faTwL/R`, `wrL/R`, `ankL/R` — all derived
  by `_fillPose` lerps from the core 15. No AKI source needed.
- `spineLow`/`spineMid` — AKI has 2 spine hinges (LowerAb,
  UpperBody) for Bannon's 4 spine points (pelvis, spineLow, spineMid,
  chest). FK yields pelvis + 2 hinge endpoints; `spineMid` is the
  lerp between them (or the UpperBody hinge point — the converter
  picks one and the stance check validates it).
- `ToeBase` (Mixamo) — no AKI source; stays at rest. Harmless.
- Up to 6 unnamed UniRig joints (`bone_N`) — identity unknown until
  a rigged GLB is inspected; if they are fingers/twist bones they
  stay unbound (see §5 Q9).

**Resolution losses (honest)**
- AKI's 1-DOF hinges become 3-DOF position targets: the FK must
  **assume** each hinge's axis (anatomical plausibility — e.g.
  shoulder ≈ Z-ish swing, elbow/knee ≈ single-axis flexion). The
  axis assumption is validated by the stance + Rock Bottom checks,
  not proven from the ROM.
- AKI has no separate shoulder-girdle or twist joints; Bannon's
  derived clavicle/scapula/forearm-twist joints come from lerps, so
  shoulder shrugs and forearm rolls in the source are approximated,
  not transferred.

---

## 2. How a clip drives Bannon's physics (the chain, verified)

There is no per-joint torque API for clips and no pose-keyframe
playback on the ragdoll. The mechanism is **position targets through
two smoothing layers into velocity-drive motors**:

```
AKI clip (.npy)
  → [offline converter] → Bannon clip JSON {dur, keys:[{t, pose:{joint:[x,y,z]}}]}
  → assets/moves/clips/AKI_<NAME>.json
  → loadClipFor(name)                    index.html:33742  (lazy fetch into STUDIO.clips)
  → move.clip (via combat_clip_map.json / move_clip_map.json / equippedClipFor)
  → poseAttack(dt)                       index.html:4893   (strike path; grapple path §2.1)
      phase p advances at the CLIP's rate (CLIP_RATE clamp 0.34–1.50 s combat time)
      → studioApplyClipPose(f, clip, p)  index.html:18829
          → samplePose(clip, p*dur)      index.html:18607  (smoothstep between keys)
          → f.J[j].set(x,y,z)            — sets Spring3 TARGETS (not positions)
          → sampleBones → f.model.userData.clipBones (optional rotation channel)
  → Spring3.step(sdt)                    index.html:2464   (critically-damped PD "muscle torque";
      half-lives: pelvis/chest 0.14 s, spine 0.13 s, head/neck 0.10 s,
      shoulders/hips 0.09 s, elbows/knees 0.07 s, hands/feet 0.05 s;
      stamina-scaled; trauma-buffered)
  → f.J[j].pos → animJoint(j)            index.html:3224   ("the ANIMATED target pose
      (what the motors pull the physical body toward)")
  → BPHYS.stepAR(f)                      index.html:14149  (every Fighter.update, on sdt)
      per Rapier body: velocity drive toward targetFor() (segment-midpoint),
        RATE=30, CAP=22 m/s, gain k≈0.90 (stamina/grab/stagger-scaled);
        orientation drive aligning body +Y to bone direction (AROT=18,
        0.06 rad deadzone); distal-end pull; gravity feedforward 0.16
  → Rapier world step                    BPHYS.step, index.html:14233
      fixed 1/120 s substeps (max 5/frame), gravity −30, on the paced clock
  → worldJoint(j)                        index.html:3183   (reads physics bodies,
      45 ms critically-damped smoothing for render)
  → updateFighterModel                   index.html:16554  (aims GLB bones from
      worldJoint positions; clipBones override per bone with weight fade)
```

**Timing clocks (all matter for the retarget):**
- Render loop: `requestAnimationFrame`, `dt` clamped to 0.05 s
  (`index.html:14717`).
- Combat/physics run on `sdt = dt * SIM_PACE`, default **SIM_PACE =
  1.8** (`index.html:14741`). Fighters update on `sdt`
  (`index.html:14810`); Rapier steps on the same paced clock
  (`index.html:14755`). So a clip's `dur` is in **combat seconds** —
  a 1.0 s clip plays in ~0.56 s of wall time at default pace.
- Hit-stop freezes the sim but keeps rendering (`index.html:14763`).

**What "drives physics" means here, precisely:** the clip never sets a
body position or applies a force. It sets where the motors *want* the
body to be; Rapier's solver, gravity, contacts, joint limits, and the
grip joints decide where it *actually* goes. A clip that demands an
impossible pose gets a strained, sagging, colliding approximation —
which is exactly Mars's principle (choreography from the clip, reality
from the physics), and exactly why the FK output must be
physically plausible (no teleporting joints, no inside-out limbs) or
the motors will fight it visibly.

### 2.1 The grapple path (for later moves, not the Gore)

- `execGrappleMove` (`index.html:8455`) → `resolveGrapPos` (`:8417`)
  picks a `GRAPPLE_POSITIONS` key (`:7766`); `isInstantMove` splits
  carry moves (lift → hold → deliver) from instant moves (snap).
- The **victim** is posed by `liftPoses`/`slave` keyframes
  (`index.html:10547` — smoothstep between phases, pitched by the
  hoist arc) or by a victim-side mocap clip if the position defines
  `.mocap = {v: {LIFT, CARRY}}` (`index.html:10533`), with the
  clip-rate rule applied (`__clipPhase`, `:18819`, window clamped
  0.45–2.2 s).
- The **attacker** is posed procedurally during the grapple
  (`poseGrab`, PD coupling to the victim's load — "two-body
  telemetry", `index.html:10525`); an attacker clip can ride the
  same `studioApplyClipPose` path.
- Real coupling: `BPHYS.linkGrab` (`index.html:14271`) ties the
  attacker's grabbing limb to the victim with Rapier spherical
  impulse joints (`gripPlan` per position); `stepGrapple` /
  `launchSlam` run the delivery. The victim's `_grabHang` loosens
  his own motors so the grip leads.
- Paired clips: `BANNON_OWNER_MOVES` wraps `studioApplyClipPose`
  (`index.html:54662`) so an attacker clip with a `PAIRS` entry
  drives the victim's `__RECV` clip **at the same phase**
  (`driveReceiver`, `:54638`). The victim stops being clip-driven
  once `v.ragdoll` is true — "the move ends when the physics says
  it ends".

---

## 3. Proposed pipeline

### 3.1 Stages

```
Stage 0 — RE-EXTRACT (prerequisite, western-heart side)
  ROM (TeraBox /western-heart/teardown-source-binaries/, WWF No Mercy
  (USA) (Rev-A).z64, 32 MB) + W3c extractors
  (work/extract_all_anims_w3c.py + work/anim_extract_w3c.py)
  → game-exact NPYs for the clips the build needs.
  ONLY the 11 Rock clips are re-extracted today (manifest entries carry
  "w3c_reextract"); everything else in the bank is still the old
  shifted decode and MUST NOT be used. The stance control 0x2DD9 was
  NOT re-extracted — it is needed for FK validation.

Stage 1 — AKI FK (new, offline, Python/numpy)
  Input: re-extracted NPY (nframes, 26, 3), int16.
  1a. Unwrap PR rotation channels modulo 1024 (W3c rule; reuse the
      v3 converter's approach, aki_to_tekken3_v3.py).
  1b. Assumed hierarchy (the approximation — see §5 Q1):
      Pelvis (root) → LowerAb → UpperBody → Neck → Head;
      UpperBody → UpperArm L/R → LowerArm L/R → Hand L/R;
      Pelvis → UpperLeg L/R → LowerLeg L/R → Foot L/R.
      Each PR joint = 1-DOF rotation about an ASSUMED hinge axis
      (anatomical default, recorded per joint in the converter).
  1c. Bone lengths from Bannon REST proportions (the output is Bannon
      joint positions, so the target's proportions are the right
      ruler): pelvis→chest 0.40, chest→head 0.37, upper arm 0.34,
      forearm 0.34, thigh 0.45, shin 0.40 (read off REST; the
      converter computes them from the REST table, not literals).
  1d. PivotX/PivotZ: first approximation = fixed per-joint local
      offset (they are constant per joint in the stance control —
      W3b Finding 2). If the stance check fails, try ignoring them.
      Record which choice the build used.
  1e. MV joints: ignored in v1. If the stance check fails, try
      treating them as small joint-local offsets.
  1f. Root: OM → pelvis position. OM-y (vertical) maps to pelvis
      height via the scale calibration (§3.3); OM-x/z handling is
      open (§5 Q4) — v1 uses OM-y only.
  Output: per-frame Bannon joint positions (core 15 + neck), in
  fighter-local space, meters. Plus a per-frame root yaw from the
  pelvis rotation channel (needed so a spinning move faces correctly
  — the engine's f.facing is separate from the clip; see §5 Q5).

Stage 2 — CLIP AUTHOR (new, offline, Python)
  Input: Stage 1 positions + clip metadata (name, fps assumption).
  Output: Bannon clip JSON, same schema as assets/moves/clips/*.json:
    { "dur": <seconds, combat time>,
      "keys": [ {"t": <s>, "pose": {pelvis:[x,y,z], chest:[...], ...}} ] }
  - One key per AKI frame (samplePose smoothsteps between keys; the
    engine already handles dense keys — mocap clips carry per-frame
    keys). Decimate only if file size becomes a problem.
  - pose carries the core 15 + neck; _fillPose derives the rest at
    runtime. (Authored clips in authored_clips.json already follow
    this shape.)
  - bones channel OMITTED in v1 (pose-only proof). v2 may add hand/
    foot rotations as clipBones for the GLB.
  - dur = nframes / fps_assumed. fps_assumed is RECORDED in the
    clip JSON (e.g. "_aki": {"file_id": "0x3BBA", "fps": 60}) so a
    later timing correction is a one-line change, not a re-derive.
  - The converter MUST run the Stage 1 validation gates (§6.1)
    before writing anything.

Stage 3 — WIRE (Bannon repo, data only for the strike proof)
  - Clip file → assets/moves/clips/AKI_SPEAR_P1.json (naming: AKI_
    prefix keeps the source visible; the loader normalises names
    via __studioClip, index.html:15953).
  - Move wiring: Gore entry in assets/moves/bannon_move_library.json
    (strikes, from RUNNING) gains the clip via
    assets/moves/combat_clip_map.json (the strike-name → clip map
    poseAttack consults through __combatClipFor) — the same route
    the existing mocap strikes use. No engine-code change needed
    for the strike proof.
  - For later grapples: P2 clip → assets/moves/clips/AKI_<NAME>__RECV.json
    + entry in PAIRS (index.html:54509) and/or the position's
    .mocap field (index.html:10533).

Stage 4 — RIG (prerequisite for the GLB visual, NOT for the physics proof)
  - HF_TOKEN=… python3 tools/unirig/batch_rerig.py --dropins
    rigs the four drop-ins (incl. WILDEBEEST.glb) → 
    assets/models/WILDEBEEST_rigged.glb; gate with
    tools/model_diag/skinqa.cjs; attach in the Creation Suite
    (numbered_roster.ts already points Wildebeest's modelPath at
    assets/models/WILDEBEEST_rigged.glb).
  - The physics proof can run on the procedural body first: it reads
    the same f.J joint positions (applyMesh), so a clip that drives
    the physics reads on the procedural body too. The rig only
    changes what the body looks like, not whether the move works.
    ~20–25 min/model on the free UniRig queue; needs HF_TOKEN.

Stage 5 — VERIFY (see §6)
```

### 3.2 File paths (proposed — build lane confirms)

| Piece | Path |
|---|---|
| W3c extractors (exist) | `~/workspace/no-mercy-reextract/work/extract_all_anims_w3c.py`, `anim_extract_w3c.py` |
| Re-extracted NPYs (exist: 11 Rock) | `~/workspace/no-mercy-reextract/work/rock-npy/` |
| AKI FK + clip author (new) | Bannon repo `tools/aki/aki_to_bannon.py` (vendored W3c decode with citation — no cross-repo import) |
| Clip JSON output | Bannon repo `assets/moves/clips/AKI_<NAME>.json` (+ `__RECV` for P2) |
| Strike wiring | Bannon repo `assets/moves/combat_clip_map.json` |
| Pair wiring (grapples) | `index.html` `PAIRS` (`:54509`); position `.mocap` (`:10533`) |
| Move catalog | Bannon repo `assets/moves/bannon_move_library.json` (Gore entry exists; no change needed unless the clip is wired on the entry itself) |
| Rig tool (exists) | Bannon repo `tools/unirig/batch_rerig.py --dropins` |
| Research (this plan) | `~/workspace/no-mercy-reextract/retarget-research/RETARGET-PLAN.md` |

### 3.3 Scale calibration (must be measured, not guessed)

- AKI units are unknown. Rock Bottom OM range is −2044…1105 (raw
  int16 units). The scale factor comes from the stance control:
  pelvis height in AKI units (from OM-y at rest, or from the FK
  pelvis height) vs Bannon's 0.90 m.
- If OM-y and the pivot offsets share units, one scale factor serves
  both; if not, two factors (translation scale, pivot scale) must be
  fitted separately. The converter fits and records both.
- Axis calibration: AKI forward/up axes are unknown. Determine them
  empirically — the Running system clip (0x2E3F, "[Running]
  Running") should advance along the forward axis; the stance clip
  gives up. Record the axis mapping in the converter.

---

## 4. First proof: the Gore on Wildebeest

**Why the Gore is the right first move:** it is a strike, not a
grapple — one body, one clip, no paired-clip sync problem, no
lift/hold/deliver state machine. The victim's side is already solved
by Bannon (hit → `physStrike` → knockdown ragdoll). It is also
Wildebeest's finisher ("The Stampede", `numbered_roster.ts:465`:
"the running spear — the Gore-style charge"), and the move-library
Gore entry already exists (`bannon_move_library.json`, strikes,
from RUNNING, power 88).

**The source clip:** `[Running Attack] Spear P1` — MK-2200, file
`0x3BBA`, anim_id 2200 (`mat-kings-move-database.json`). Old-bank
frame count 17 — **true frame count unknown until re-extraction**.
There is NO plain "Spear P2" clip in the database (only the Reversal
pair, MK-2198/2199) — the victim's reaction for a running attack in
No Mercy is a generic knockdown, not a paired clip. That matches the
Bannon strike model exactly.

**Scope (deliberately small):**
1. Re-extract `0x3BBA` (Spear P1) + `0x2DD9` (stance control) with
   the W3c extractors. Record true frame counts + Toki2 headers.
2. Build the Stage 1 FK (assumed hierarchy/axes, Bannon REST bone
   lengths, pivots as fixed offsets, MV ignored, OM-y only).
   Validate on the stance control (§6.1 gates) and on Rock Bottom
   (0x37FA, already re-extracted — the lift arc must appear).
3. Author `assets/moves/clips/AKI_SPEAR_P1.json` (pose-only,
   60 fps assumption recorded in the file).
4. Wire the Gore to the clip via `combat_clip_map.json`.
5. Run it in a match on the procedural body first (no rig needed):
   Wildebeest runs, fires the Gore, hit registers, victim goes
   down through physics. Screenshot/video the lunge frames.
6. Then rig WILDEBEEST and repeat on the GLB.
7. Report the gates (§6) honestly — including what still looks
   wrong.

**Explicitly out of scope for proof 1:** the `bones` channel, P2
clips, grapples, the player-code FK recovery, any engine-code change,
any timing change to `CLIP_MIN/MAX_DUR` or `SIM_PACE`.

---

## 5. Open questions / unknowns / risks (ranked)

1. **FK composition unrecovered (THE central risk).** Pivot
   semantics, MV role, hinge axes, and hierarchy all live in the
   unrecovered player code (W3b Finding 3). Mitigation: approximate
   FK + stance-control validation (§6.1). Clean fix: Ghidra-import
   `ovl_c`/`ovl_d` (RAM-blocked in W3b — needs the Oracle VM) or an
   emulator watchpoint on the stance file's RAM copy. If the stance
   check fails under every reasonable approximation, STOP and do the
   player recovery — do not ship a broken FK.
2. **MV joints' role unknown.** If they are per-joint offsets, the
   FK without them is systematically wrong in a way the stance check
   may or may not catch (stance MV values may be near-constant).
   Test: compare stance FK with MV ignored vs MV-as-offset; pick the
   one that reproduces the standing pose.
3. **AKI clip frame rate unknown.** No fps anywhere in the teardown
   docs; Toki2 gives frame count only. Assumption for proof 1: 60
   fps (N64 display rate). Calibration: time a spear in real No
   Mercy gameplay footage and compare against the clip's frame
   count. A 17-frame clip is 0.28 s at 60 fps, 0.57 s at 30 fps —
   the difference decides whether the move reads or blurs.
   Compounding it: the strike path clamps play time to 0.34–1.50 s
   combat (0.19–0.83 s wall at SIM_PACE 1.8), and the Spring3
   half-lives (pelvis 0.14 s) low-pass anything shorter than ~0.3 s
   hard. A 0.28 s move may arrive at the physics as a shrug.
   Measure, don't assume.
4. **Root motion (OM-x/z).** In Bannon the fighter root moves by
   locomotion + physics, not by the clip. The AKI OM horizontal
   travel is the character's world movement during the move. V1
   drops OM-x/z (the run carries the body) and keeps OM-y (pelvis
   height). If the spear doesn't read as a lunge, the fallback is
   root-motion: convert OM-x/z into a root-velocity nudge during
   the strike (an engine change — flag it, don't build it in proof 1).
5. **Facing / root yaw.** The clip poses the body in fighter-local
   space; `f.facing` is engine-owned. A spinning move (e.g. Spinning
   DDT) needs the pelvis yaw from the clip to reach `f.facing`, or
   the body will spin in place against a fixed root. The Gore
   doesn't spin, so proof 1 ignores it — but the converter should
   already emit per-frame pelvis yaw so the data exists when a
   spinning move needs it.
6. **Left/right mirror.** Bannon's +Z is LEFT. If the AKI axis
   mapping flips Z, every move plays mirrored (a right-hand punch
   becomes a left-hand punch). The stance clip can't detect this
   (symmetric). Validate with an asymmetric clip whose handedness is
   known (a one-handed strike) before trusting the mapping.
7. **P1/P2 sync for later grapples.** P1 and P2 clips have different
   frame counts (e.g. Spear Reversal: P1 12f, P2 17f, old counts).
   Bannon's `PAIRS` sync is by shared **phase** (each clip plays
   over its own `dur`), not by frame — so the two bodies stay in
   step in wall time but the move's internal beats may drift from
   No Mercy's frame-locked timing. For grapples, measure whether
   phase sync reads correctly; if not, frame-locked sync (drive the
   victim by the attacker's frame index) is an engine change.
8. **Bank state.** Only 11 clips re-extracted; the other 5,751 are
   the old shifted decode. Every clip the build touches must be
   re-extracted first (ROM is on TeraBox; extractors exist). The
   manifest's `nframes` for non-reextracted clips are wrong — never
   trust them.
9. **UniRig's unnamed joints.** UniRig outputs 28 joints; the rename
   maps 22 by topology. The other ~6 keep `bone_N` names and are not
   bound by `BONE_MAP`. Inspect a rigged GLB's joint list: if they
   are fingers, they stay static (fine); if they are twist/extra
   spine joints, the rename may need extending (later).
10. **Clip-count / size.** One key per AKI frame at 60 fps is fine
    for one move; 5,762 clips × ~20–100 keys would be a large asset
    pack. Decimation + key reduction is a later batch problem, not a
    proof-1 problem.
11. **Two engine files.** `index.html` and `BANNON_v150.html` are
    near-identical; confirm which is served before any engine edit.

---

## 6. What "working" means (gates)

### 6.1 Offline gates (must pass before any in-engine test)

| # | Check | Pass bar |
|---|---|---|
| G1 | Stance FK reproduces a standing human | Feet y 0.05 ± 0.05 m, pelvis y 0.90 ± 0.05 m, head y 1.64 ± 0.08 m, bilateral symmetry \|L−R\| < 0.03 m on all paired joints, no joint below the floor |
| G2 | FK is temporally sane | Max per-frame joint step < 0.25 m at 60 fps on every clip (no teleporting); rotation unwraps contain no ±1024 jumps |
| G3 | Rock Bottom FK shows the move | Pelvis height arcs up then down (lift signature); chest pitches forward through the lift; the two bodies' relative geometry is plausible at every frame |
| G4 | Clip JSON round-trips | `samplePose` re-implemented in the converter reproduces the FK positions within 1 mm; keys monotonic in `t`; `dur` = nframes/fps_assumed; fps + file_id recorded in the file |
| G5 | Axis/mirror check | An asymmetric clip's handedness matches its known handedness (no mirror flip); forward axis confirmed via the Running clip |

### 6.2 In-engine gates (the proof)

| # | Check | Pass bar |
|---|---|---|
| G6 | The clip plays | Wildebeest's running Gore shows the clip (not the procedural strike pose, not a T-pose): shoulder down, body leaned forward, arms wrapping — visible in captured frames at full speed |
| G7 | The hit lands through physics | `hitLanded` true, damage applied, victim knocked down via `physStrike` + knockdown ragdoll (not via a canned fall) |
| G8 | The physics stays healthy | No NaN, no body leaves the ring, no velocity-cap thrash sustained, no joint explosion; the move ends when the physics says it ends |
| G9 | It reads at full speed | A human watching at default SIM_PACE recognises a spear/Gore (Mars's own test — show him the capture) |
| G10 | No regressions | Other strikes/grapples unaffected; no console errors from clip loading; the clip loads lazily without blocking the match |

### 6.3 What is NOT required for proof 1

Pixel-perfect match to No Mercy; the `bones` channel; finger
motion; P2 clips; grapple wiring; player-code FK recovery; any
engine-code change.

---

## 7. Source index (everything above was read, not assumed)

- `~/workspace/no-mercy-reextract/work/FORMAT.md` — clip format
  (with the §1.1 table correction noted).
- `~/workspace/no-mercy-reextract/work/AKI-BAKE-ROCK-2026-10-21.md`
  (W3b/W3c addenda) — the extraction-window fix, 12/10/10 record
  split, FK unrecovered, T3 gate failure on true data.
- `~/workspace/no-mercy-reextract/work/AKI-TEKKEN3-RETARGET.md` +
  `retarget-research/aki_to_tekken3_v3.py` — the v1–v3 converter
  pattern (overlay, u10 unwrap, root handling) and its joint map.
- `retarget-research/manifest.json` (western-heart HEAD) — 5,762
  clips; only the 11 Rock clips carry `w3c_reextract`.
- `retarget-research/mat-kings-move-database.json` (western-heart
  HEAD) — move labels + AnimIDs; Spear P1 = MK-2200 / 0x3BBA.
- Bannon `index.html` (wwe2k-wireup @55ec872): `JOINTS` :2622,
  `REST` :2647, `Spring3` :2464, `worldJoint`/`animJoint` :3183,
  `BPHYS` (SEG :13909, `buildAR` :14111, `stepAR` :14149,
  `step` :14233, `linkGrab` :14254), `GRAPPLE_POSITIONS` :7766,
  `slavePose`/`_fillPose` :7756/:8517, `resolveGrapPos` :8417,
  `execGrappleMove` :8455, `poseAttack` :4893,
  `studioApplyClipPose` :18829, `samplePose`/`sampleBones` :18607,
  `clipFadeWeight` :18796, `__clipPhase` :18810,
  `updateFighterModel` :16556, `BONE_MAP_EXACT` :16017,
  grapple lift block :10547, victim mocap :10533, `PAIRS`/
  `driveReceiver` :54509/:54638, game loop :14717 (SIM_PACE 1.8,
  sdt, BPHYS.step :14755), clip loading :33742/:15953.
- Bannon `src/components/BannonSandbox.tsx:336` — cannon ragdoll
  (sandbox only; not the match engine).
- Bannon `tools/unirig/batch_rerig.py`, `rename_bones.cjs` —
  UniRig 28-joint rig, topology-based Mixamo rename.
- Bannon `docs/CREATION_SUITE.md` — drop-in → auto-rig → attach flow.
- Bannon `assets/moves/bannon_move_library.json` — Gore entry
  (strikes, RUNNING, power 88); `clip_conventions.json`,
  `move_clip_map.json`, `combat_clip_map.json`, `authored_clips.json`
  (pose-key clip format), `clips/` (973 clips).
- Bannon `src/data/numbered_roster.ts:434-514` — Wildebeest
  (finishers: The Stampede = running spear; modelPath
  `assets/models/WILDEBEEST_rigged.glb`, dropinPath
  `assets/models/dropins/WILDEBEEST.glb`).
- Bannon `src/data/moveset2k.ts`, `moveLibrary.ts` — 2K slots,
  catalog loading.
- Drop-in GLBs verified: 4 × 22 mesh nodes, **0 skins, 0 joints,
  0 animations** — unrigged statics; node transforms are all
  (0, 0, 0.092), so segment lengths are NOT readable from node
  transforms (mesh bounding boxes would be needed).
- `~/workspace/no-mercy-reextract/work/rock-npy/` — the 11
  re-extracted Rock NPYs (e.g. Rock Bottom 0x37FA: (70, 26, 3)).
  Stance 0x2DD9 NOT re-extracted.

## 8. Handoff notes for the build lane

- Do not start from the `.npy` bank as-is: re-extract first (§3,
  Stage 0). The manifest tells you which clips are safe (look for
  `w3c_reextract`).
- Do not trust `FORMAT.md`'s joint table for indices 18–25; use
  `manifest.json["joints"]`.
- The T3 converter (`aki_to_tekken3_v3.py`) is the pattern to copy
  for decode + unwrap + root handling — but its *output* (49-channel
  T3 pose vectors + stance overlay) is T3-specific and must NOT be
  reused. Bannon wants FK positions, not Euler overlays.
- The fastest honest validation loop is offline (G1–G5) before any
  browser work. If G1 fails, the FK approximation is wrong — fix it
  there, not in the engine.
- The procedural body is a valid first proof target; the UniRig rig
  is not on the critical path for proving the physics.
