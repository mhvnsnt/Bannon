# STUDY_2K — How WWE 2K26 makes characters move, and what Bannon should wire in

**Lane:** 2K26 movement study for the Bannon movement fix (Mars's order: fighters
move like real wrestlers — 2K files mixed with Gang Beasts + Human Fall Flat).
**Date:** 2026-11-20. **Status:** study + inventory only. Nothing committed, pushed,
or modified in the engine. No git touched. No downloads beyond web reads.
**Method:** decoded REAL 2K26 clips from the in-hand samples with Aurora's codec,
measured the numbers, and cross-checked against public teardowns. Where the files
in hand can't answer a question, this says so instead of guessing.

## TL;DR — the one-paragraph answer

2K26 characters are **animation-driven, not physics-driven**. Every move is a
60 fps mocap clip whose **root motion is baked in**: a `J_Root` bone carries the
character's planar (XZ) travel + yaw, a `J_Hips` bone carries height above the
mat, and the other ~22 joints carry rotations only. The game places the clip's
root in the world and plays it; physics (Havok, fully implemented since 2K22)
handles **props, weapons, barricades, hair and cloth — not the wrestlers' bodies**.
Weight and intention come from the mocap itself: anticipation holds,
counter-rotation wind-ups, peak-velocity bursts, friction-like deceleration,
ground-contact dips and settle-and-hold tails — all measurable in the clip data
(see §3 for the frame-by-frame numbers). Two wrestlers stay connected because
grapple clips are **authored as pairs** on a shared root frame, aligned at
runtime by `J_Dock` / `J_Opponent` anchor nodes, with feet pinned by
`J_FootIK_L/R` effectors. Bannon's fix should therefore **drive its Rapier
bodies from 2K's baked root + hips curves** (positions, which is exactly what
Bannon's pipeline consumes) and reserve physics for perturbation, balance
recovery and contact response — the same split 2K uses.

---

## 0. What was already in hand (pre-made parts first)

| Asset | Path | What it gave this study |
|---|---|---|
| Move → clip linkage (PR #169) | `~/workspace/bannon-2k26-clip-link/` (`move-clip-linkage.json`, `clip-catalog.json`, `nonmove-motion-clips.json`, `adefs-catalog.json`, `motion-areas.json`) | 8,164/8,167 move IDs → clip file; 8,015 parsed clip records; 286 non-move motions (locomotion/idles) |
| AuroraForge NT100 Animation Toolchain + Converter 2.1.14 source | `~/workspace/bannon-2k26-clip-link/aurora/` | The working `.clips` codec (`clips-layout.js`, `clips-codec/parse-clips-record.js`, `eval-group.js`) and `.adefs` parser — **the** pre-made part; this study's decodes run on it verbatim |
| Sample clips actually on disk | `~/workspace/bannon-2k26-clip-link/samples/MotionArea_00023_00028.clips`, `samples/1008407.clips`, `samples/1008407.adefs` | The only `.clips` files on this VM — 5 match clips (motions 23–27) + 1 entrance clip (motion 8407). All measurements below come from these |
| Moveset library | `~/workspace/bannon-2k26-movesets/out/library/` + `~/workspace/moveset-library-2k/SPEC.md` | 14,999 CAMMoveData records, 673×358 slots, per-move field survey (§1.5) |
| 2K26 models (119 GLBs) | `~/workspace/bannon-2k26-models/converted/` | The full 2K26 skeleton (175-joint skin) incl. `J_Root`, `J_FootIK_*`, `J_Dock`, `J_Opponent`, `J_anim_origin` — used to identify clip track IDs |
| Bannon engine | `~/workspace/bannon-upgrade/BANNON_v150.src.html` (4.15 MB) | `Spring3` (line 3337), `stepAR` (line 15056), `studioApplyClipPose` call sites — the pipeline this study wires into |

**What is NOT in hand (do not go re-fetching):** the remaining ~353 MotionArea
files (disk-blocked on the Oracle VM; the GameDrive CAKs are gutted ~12%),
`MoveData/AttackData.jsfb` (damage/stamina per move, 473 KB, SPEC gap G1),
`reversals.clips` names (`ENG.sdb` outer-encrypted, SPEC gap G3), and the
Create-A-Moveset UI files (SPEC gap G2). The wiring list in §6 is built only
from what exists.

**Public sources checked:** AuroraForge NT100 docs/site (auroraforge.live;
free Stable line is open source), 2KLive/Genesis on GitHub (2K19 moveset/pofo
tooling — the format lineage), SmackTalks tutorials, LastGenModz Yuke's
`.Anim` teardown (ERM391/Hanleys/PWM), WWE 2K22 Ringside Report #1 coverage
(SportsGamersOnline, Fightful, ScreenRacer), Shacknews interview with 2K25
lead gameplay designer Derek Donahue, Technicolor Games (2K22 mocap clean-up).
**No GDC talk or dev paper specifically on 2K's animation/blending system was
found** — the Ringside Report is the closest primary source. GitHub search
found no independent 2K26 `.clips`/MotionArea teardown beyond AuroraForge,
which is already in hand.

---

## 1. How 2K26 blends mocap with physics (Q1)

**Short answer: it barely blends them at all for the body. Animation owns the
wrestler; physics owns the world around him.**

Evidence:

- **2K22 Ringside Report #1** (Visual Concepts, Feb 2022 — the engine 2K26
  still builds on): principal designer Jason Vandiver presents "the new
  animation system" — locomotion, character alignment, connectivity between
  moves, better contextual animations. In the same report: "the full
  implementation of the Havok physics engine. Before, it was confined to just
  hair and cloth. Now, it's been fully implemented to allow things like
  breakable props, including barricades." Kendo sticks fray, tables and
  barricades break dynamically. **Nothing in the report puts Havok inside the
  wrestler's body.** The character pipeline is mocap clips + alignment +
  transitions; Havok is props/environment/hair/cloth.
- **The clip files agree.** A `.clips` record is pure keyframe data: per-track
  position/rotation curves at 60 fps, no mass, no inertia, no joint-limit, no
  ragdoll parameters anywhere in the format (verified against the Aurora
  `clips-layout.js` section map: header + track IDs + group38/60/78/90 curve
  data — nothing else). If the runtime simulated the body, the clips would
  carry physical parameters. They don't.
- **Mocap volume is the quality budget.** 2K22 captured "over 4,800 new
  animations" on a 2× bigger stage (Operation Sports / Patrick Gilmore);
  "virtually every move is meticulously referenced from real matches." 2K15
  shot "over six times more animation than was shot in any previous year"
  (Mark Little). The weight you feel is captured human weight, not simulated.

**So what drives what:**

| Thing | Driver in 2K26 |
|---|---|
| Where the character goes (travel, turning) | **Baked root motion** — `J_Root` XZ translation + yaw, authored in the clip (measured §2) |
| How high the body sits / falls | **Baked hips curve** — `J_Hips` Y above the root plane (measured §2–3) |
| Limb poses | **Baked joint rotations** (Euler, radians) |
| Feet staying planted | **Baked mocap + `J_FootIK_L/R` effectors** on the skeleton (see §2) |
| Two wrestlers staying connected in a grapple | **Paired clips on a shared root frame + `J_Dock`/`J_Opponent` anchors** (see §3) |
| What perturbs the animation | **Gameplay state, not physics**: hit reactions swap to a different clip; stamina scales playback; reversals branch to `reversals.clips`. The body never goes ragdoll in normal play |
| What physics actually simulates | Weapons, tables, barricades, ropes(?), hair, cloth, particles |

**Implication for Bannon:** Bannon's architecture is the *inverse* of 2K's —
Rapier bodies chased by clip position-targets (`studioApplyClipPose` →
`Spring3` → `stepAR`). That is fine and is in fact the right hybrid for a
physics-forward game, **but the targets must come from 2K-style root+hips
curves, and the motors must be tuned so the physics *follows* the clip
instead of fighting it**. The Gang Beasts / Human Fall Flat half of this
program supplies the wobble; the 2K half must supply the *authority* — the
root trajectory and the timing. §6 turns this into a wiring list.

---

## 2. Locomotion: root motion, feet, turning, weight shift (Q2)

### 2.1 The clip format, decoded from real files

All 8,015 catalogued 2K26 clip records run at **60 fps**. A `.clips` record is
a fixed 0xA0 header + sections: track identifiers (u64 each — **FNV-1a-64 of
the bone name**, verified this lane), group38/60/78 descriptors, group90
packed keyframe stream. Each bone track has **6 descriptors: 3 position + 3
rotation channels**, decoded by Aurora's `parse-clips-record.js` +
`eval-group.js` (dense or entropy-coded keys, linear interpolation between
keys). Units are **centimetres**, rotations are **radians (Euler)** — proven by
the numbers: standing hip height 94.58 cm, a 90° turn reads exactly 1.571 rad.

Track-count families (8,015 records): **26 tracks ×3,732** (match body),
**73 ×2,128** (body + fingers + face), **64 ×1,066** (body + fingers),
small-track families (2–32) are camera/object/facial clips.

### 2.2 The 26-track match rig — identified this lane

By brute-forcing track IDs against FNV-1a-64 of bone names and verifying
against the CM Punk GLB skeleton (`converted/cm_punk__default_attire.glb`,
175-joint skin), 24 of 26 tracks are now named:

```
[0]  base (or 0x4914E7A0F409752C — variant, static, unidentified)
[1]  J_Hips        [2] J_Spine1  [3] J_Spine2  [4] J_Chest
[5]  J_Neck        [6] J_Head
[7]  J_Clavicle_L  [8] J_Shoulder_L  [9] J_Elbow_L  [10] J_Wrist_L
[11] J_Clavicle_R  [12] J_Shoulder_R [13] J_Elbow_R [14] J_Wrist_R
[15] J_Leg_L  [16] J_Knee_L  [17] J_Foot_L  [18] J_Toe_L
[19] J_Leg_R  [20] J_Knee_R  [21] J_Foot_R  [22] J_Toe_R
[23] vector        [24] J_Root   [25] J_anim_origin
```

64-track adds 38 finger joints; 73-track adds 9 facial joints
(jaw/tongue×4/teeth×2/eyes×2). The full GLB hierarchy:

```
model root ─┬─ vector
            └─ J_Root ─┬─ J_Dock, J_Opponent, J_Cam_Offset, J_Cam1, J_Cam2,
                       │  J_FootIK_R, J_FootIK_L, J_anim_origin
                       └─ J_Hips ── spine ── chest ── neck/head, arms, legs
```

### 2.3 Root motion storage and application — measured

Decoded with `decode-root2.js` / `decode-root3.js` (in this workdir) from
`MotionArea_00023_00028.clips` (motions 23–27) and the entrance clip
`1008407.clips` (motion 8407, 1,361 frames):

| Property | Measured value |
|---|---|
| Only tracks with animated **position** | Exactly 3: `J_Hips`, `J_Root`, `J_anim_origin`. Every other joint is **rotation-only** |
| Tracks with animated rotation | 25/26 (all but `base`) |
| `J_Root` position in match clips | **Planar XZ only, Y always 0**; starts at (0,0,0), yaw 0 — clips are authored in clip-local space |
| `J_Root` Y in the entrance clip | Constant **106.9 cm** — the root Y carries the **floor height** of the performance surface (stage/ramp level); match clips sit at mat level 0 |
| `J_Root` rotation | **Yaw only** (X=Z=0); range up to 2.443 rad (140°) in one clip |
| `J_Hips` position | **Local to root: X=Z=0 always**; Y = height above root plane: **94.58 cm standing**, **~3.3 cm at mat contact**, **~9.4 cm settled lying down** |
| `J_anim_origin` | The **inverse node**: position mirrors the root in a rotated frame, yaw = **−root yaw**. It re-expresses the clip-local origin as the root moves — the mechanism that lets clip-local mocap play in world space |
| `vector` | Rotation follows root yaw (+1.57 in motion 24) — the facing/direction node |
| Root travel, match clips | 33.6 cm (motion 23, 0.8 s) to **225.9 cm** (motion 24, 1.85 s) |
| Peak root speed | **451–514 cm/s (4.5–5.1 m/s)** in fall/slide reactions; **138 cm/s (1.38 m/s)** max in the entrance walk |
| Entrance walk (motion 8407) | 916.6 cm path over 22.7 s, avg ~40 cm/s (walk with pauses/poses) |

**How 2K applies it (reconstructed from the data + Aurora's tooling):**
the game takes the clip-local root curve, places its origin at the character's
world position/orientation ("setplace" — Aurora has a whole tool family for
this: `analyze-setplace-root-segments.js`, `rebase-root-by-setplace-segments.js`,
`scan-jsfb-setplace-selector-root.js`), and the character's world transform
*is* the root curve for the clip's duration. There is no separate locomotion
controller moving the character while the clip plays in place — **the clip
moves the character**. Locomotion clips are the same format in the same files:
the 286 non-move motions (`nonmove-motion-clips.json`, motions 0–19 etc. in
`MotionArea_00000_00020.clips`) are idles/walks/runs in the same 26-track rig
(frame counts 21–2,001; e.g. motion 7 is a 2,001-frame / 33.4 s clip), but
their files are **not extracted locally**, so their root curves are not yet
decoded — see §6 item 8.

### 2.4 Foot planting / IK

- The skeleton carries **explicit foot-IK effectors: `J_FootIK_L` and
  `J_FootIK_R`, children of `J_Root`** (GLB nodes 10–11). They are *not*
  animated tracks in the 26-track match clips — they are runtime IK targets
  in root space. 2K's foot planting is therefore: **mocap gives the feet
  approximately-correct motion, and a runtime two-bone IK pass pins the
  stance foot to its `J_FootIK` target** while the root translates. No foot
  sliding is visible because the root motion and the foot motion were
  captured together from the same performance.
- Bannon cannot copy the mocap part directly (its clips are retargeted
  position targets), so it must do the IK part explicitly: see §6 item 3.

### 2.5 Turning, acceleration, weight shift

All three are **baked into the root + hips curves**, and motion 24 shows the
shape (§3). Turning is a yaw curve on `J_Root` (up to 90° inside a single
1.85 s clip, with a counter-rotation wind-up first). Acceleration /
deceleration is the root speed curve: burst to ~4 m/s, then a smooth
friction-like decay to 0 over ~1 s (§3 table). Weight shift is the hips
curve: the hips Y trace *is* the centre-of-mass trace — 94.6 cm standing,
controlled descent, impact dip, rebound settle. There is no separate
"weight shift" parameter; **the mocap performer's mass transfer is the data**.

---

## 3. Strikes and grapples: weight transfer, heaviness (Q3)

**Honesty note:** no strike clip and no suplex/slam clip is extracted on this
VM — the in-hand match clips are motions 23–27 (ground-attack reversals /
downed reactions) plus one entrance. The timing anatomy below is measured on
motion 24, "Ground Attack Reversal – Head" (111 frames, 1.85 s), which is a
full-body weight-transfer event (standing → launched backward → mat). The
grapple-sync mechanism is established from the skeleton + clip-variant data,
not from a decoded grapple pair.

### 3.1 The anatomy of weight transfer — motion 24, frame by frame

Decoded with `decode-root3.js`. 60 fps, so frame ÷ 60 = seconds.

| Phase | Frames | Time | What the curves do |
|---|---|---|---|
| **Anticipation / wind-up** | 0–15 | 0–0.25 s | Root drifts slowly backward (0→28 cm, ~110–180 cm/s); **yaw counter-rotates to −0.35 rad** (winds *against* the coming turn); hips dead steady at ~94.5 cm. The body gathers itself before anything happens |
| **Snap** | 15–18 | 0.25–0.30 s | Yaw flips −0.87 → +0.70 rad (see Euler caveat below); hips start to drop. The turn *commits* |
| **Burst / launch** | 18–24 | 0.30–0.40 s | Peak vertical velocity **−277 cm/s** (frame 21); peak root speed **396 cm/s** (frame 24). This is the "hit" — all the energy is spent in ~0.1 s |
| **Controlled fall + slide** | 24–69 | 0.40–1.15 s | Root speed decays smoothly 396 → 91 cm/s (friction-like, roughly exponential); hips descend at a steady −70 to −110 cm/s; yaw completes to exactly **+1.571 rad (90°)** by frame 57 and locks |
| **Ground contact** | 69 | 1.15 s | Hips Y bottoms at **3.3 cm** — the body is *on* the mat, not hovering above it |
| **Settle (mat rebound)** | 69–96 | 1.15–1.60 s | Hips rebound 3.3 → 9.4 cm (the mat pushes back); root glides to a full stop by frame 96 |
| **Hold tail** | 96–111 | 1.60–1.85 s | **15 frames of dead stillness.** The clip *ends* on a held pose — the game never has to freeze a moving body |

Full per-3-frame table (root X/Z, root speed, yaw, hips Y, hips velocity) is
in the `decode-root3.js` output; the script is in this workdir and re-runnable.

**What makes it look heavy and intentional instead of floaty:**

1. **Anticipation before action** — 15 frames (0.25 s) of near-stillness with
   a counter-rotation wind-up. Floaty animation skips this; 2K never does.
2. **One sharp energy peak, then decay** — the velocity curves have a single
   peak and a long smooth tail. Nothing accelerates twice; nothing moves at
   constant speed.
3. **The body goes all the way to the floor** — hips 94.6 → 3.3 cm. The mat
   contact frame is real (frame 69), and there is a visible rebound after it.
4. **The clip ends at rest** — a 15-frame hold tail means blends out of the
   move start from zero velocity. No popping, no sliding into the next move.
5. **Mirrored variants, not flipped playback** — motions 25/27 are authored
   mirrors (±211 cm X, ∓45° yaw). 2K authors both sides so weight transfer
   always reads correctly; it doesn't mirror at runtime and hope.

### 3.2 Grapples: paired clips on a shared root frame

- **One motion ID → many clip records.** Motion 100 ("Waist Lock Grab &
  Lockup") has **95 distinct clips** (190 records across the bf01/bf03
  copies); motion 170 has 60, motion 40 has 54. The variants are the
  attacker clip, the receiver clip, male/female versions, and weight-class
  versions. (Variant *roles* are not labelled in the files — the @0x40 header
  field and the track-count families are the open lead; the clip-link lane's
  brute-force name search found MotionArea names don't follow the CaeAdvanced
  `{motion}_{letter}_{nn}_{suffix}` template.)
- **Sync anchors on the skeleton:** `J_Dock` and `J_Opponent` are children
  of `J_Root`. The attacker's clip and the receiver's clip are authored
  against the same root frame; at runtime the receiver is placed so his
  `J_Dock` meets the attacker's `J_Opponent` (this is the "character
  alignment" the 2K22 Ringside Report calls out as a headline improvement).
  Aurora's `analyze-2k26-animation-pair.js` exists precisely to study these
  pairs.
- **Weight transfer in a suplex/slam** (reconstructed from the mechanism +
  the motion-24 anatomy): the lift is the attacker's hips curve rising while
  the receiver's clip is docked to him; the throw is the attacker's root yaw
  + the receiver's root curve; impact is the receiver's hips curve hitting
  its 3.3 cm floor. The receiver's weight is never simulated — it is
  *performed* by his clip, and the two clips agree because they were
  captured/authored as one event.

### 3.3 Euler caveat (for the fix lane)

The yaw channel shows a −0.873 → +0.698 jump across frames 15–18 — a 1.571
rad step in 3 frames. That is almost certainly an **Euler representation
discontinuity** (the mocap crossing a pole), not a real 1800°/s snap. When
differentiating yaw from decoded clips, **unwrap modulo 2π first**. Net yaw
change (0 → +1.571) is trustworthy; the per-frame spike at 15–18 is not.

---

## 4. Per-move data that carries movement quality (Q4)

| Datum | Where it lives | Status |
|---|---|---|
| Clip identity + file | `move-clip-linkage.json` (PR #169): move ID → `MotionArea_*.clips` file + clip ID(s) | **In hand** — 8,164/8,167 IDs linked |
| Clip length (frames @ 60 fps) | `clip-catalog.json`: 8,015 records, `frameValue` | **In hand** — median 263 f (4.38 s); MotionArea median is shorter (entrances/victories inflate the overall median) |
| Root trajectory (XZ + yaw per frame) | Inside the `.clips` record, `J_Root` track — decode with Aurora's codec | **Decodable now** for the 202 verified moves + 286 non-move motions with extracted clips; the rest need extraction (disk-blocked) |
| Hips/CoM height curve | `J_Hips` Y per frame, same decode | Same as above |
| Full joint rotations | All 26/64/73 tracks, same decode | Same as above |
| Event timings (SFX, camera cuts, body-part hits) | `.adefs` payloads: states have `nodeEndFrame` + `events[]` (guid, value1, flag, value2, value3, triggers with hash + f32 value, argument indices into joint/part-name strings like `J_Foot_L`, `AttackPart_LeftFoot`, `Hit_LeftArm`, `Sell_LeftLeg`) | **Format decoded** (`adefs-payload.js`); event *counts* catalogued in `adefs-catalog.json` (e.g. motion 6185 body state: 53 events, end frame 1488); per-event frame numbers need one more decode pass on the 155 decoded `.adefs` |
| Move record (56 fields) | `CAMMoveData.jsfb` → `2k26-moves.json`: f1 move ID, f3 record UID, f4 second ID (clip/variant candidate), f5 family hash, **f10 7-vector, f15 2-vector, f18 1-vector** (flags/small ints), **f32 sub-table** (largest block, shapes (10,16,3)/(10,12,3)/(12,20,4) — likely animation/damage core), f54/f55 (percentages/weights: 35/40/90/75/50/100) | **Surveyed, not decoded** — the clip-link lane proved CAMMoveData stores **no clip IDs at all** (full-field survey vs all 6,240 clip IDs: 0 matches). f32 is the prime suspect for per-move timing/weight data |
| Damage / stamina per move | `MoveData/AttackData.jsfb` (473 KB) + `DamageLevelPresets` + `HPDamagePresets` | **NOT pulled** (SPEC gap G1) — the numbers that would scale hit reactions |
| Character weight / height / attributes | `.pofo` / `CharProfileTable`: weight at 0x28, height 2-byte at 0x06–0x07, 35 attributes, HP per body part | **Format known** (Genesis docs / SPEC §1.6); 2K26 values live in `CharProfileTable.jsfb` (pulled for the moveset library — see its `work/` dir) |
| Reversal / reaction clips | `reversals.clips` (2,432 records, no header motion IDs) | **File in hand in the catalog; names unknown** — joinable only via `ENG.sdb`, which is outer-encrypted (SPEC gap G3) |
| Timing schema (Bannon side) | SPEC §4.1 `timing`: `damage_frame_start/end`, `first_vulnerable_frame`, `reversal_frame`, `breakaway_frame` | **Schema exists, values unpopulated** (0/255 placeholders) — the fix lane should fill these from decoded clips + adefs events, not invent them |

**The honest summary:** the movement-quality data is *in the clips*
(root/hips curves + length + events), not in the move table. The move table
carries identity, linkage and (probably, in f32) tuning. Bannon's per-move
timing should be **derived by decoding each clip** (anticipation/contact/
settle/hold boundaries, as §3 does for motion 24), not looked up in a table.

---

## 5. What 2K does that Bannon currently doesn't (gap list for the fix lane)

1. **No root-motion drive.** Bannon's `stepAR` drives Rapier segment centres
   toward joint-position targets (`RATE=30, CAP=22 m/s, k≈0.90`) with an
   orientation drive (`AROT=18`) and a distal-end pull — but nothing drives
   the character's *travel* from a root curve. The root trajectory is the
   single biggest missing piece: it is what makes a wrestler cross the ring
   with purpose instead of skating.
2. **No hips/CoM height authority.** Bannon's pelvis is one spring among many
   (`Spring3` half-life map: pelvis 0.14 s, chest 0.14, spine 0.13,
   head/neck 0.10, shoulders/hips 0.09, elbows/knees 0.07, hands/feet 0.05).
   In 2K the hips curve is the master weight signal (94.6 cm stand, 3.3 cm
   mat). Bannon's balance controller should treat the decoded hips curve as
   its target, not as one more joint.
3. **No foot IK / stance pinning.** 2K has `J_FootIK_L/R` effectors; Bannon
   has a mat clamp (`ny < floorY → floorY`) and a 0.26 m anti-seizure step
   cap in `stepAR`, but nothing that holds a planted foot still while the
   root translates — the classic foot-slide source.
4. **No paired-clip grapple sync.** Bannon's grab path loosens the grabbed
   fighter's drive (`k *= _grabHang`) so "the grip joint leads (real
   hang/drag)" — a physics approximation of docking. 2K docks two authored
   clips via `J_Dock`/`J_Opponent`. Bannon should keep its physics flavour
   (Mars wants Gang Beasts in the mix) but *start* the grab from the 2K
   docked alignment instead of from wherever the bodies happen to be.
5. **No per-move phase timing.** Bannon's `studioApplyClipPose(fighter, clip,
   phase)` takes a 0–1 phase; nothing in the engine knows where a clip's
   anticipation ends, its contact frame lands, or its hold tail begins. The
   decoded §3-style phase tables are the fix.
6. **No weight-class scaling of movement.** 2K has per-character weight
   (`.pofo` 0x28) and per-move variant selection by size/style (ID 155 =
   Giant/Quick/Normal/Slow rope climbs). Bannon's stamina scaling of spring
   frequency (`freq × √stamina`) is the right *shape* — extend the same idea
   to mass: heavier wrestler → slower root, longer anticipation, lower
   motor gains.

---

## 6. Concrete wiring list — what Bannon should pull in (Q5)

Ordered by value. Every item names the source file and the Bannon touch point.
**Nothing here needs new extraction, new downloads, or the Oracle VM.**

### 1. Root-motion drive from decoded `J_Root` curves [highest value]
- **Source:** decode any extracted `.clips` record with the Aurora codec and
  read track `J_Root` (index 24 in 26-track clips, 62 in 64-track):
  XZ position + yaw per frame, 60 fps, cm.
- **Seed code:** `~/workspace/bannon-movement/study-2k/decode-root2.js`
  (already decodes root/hips/feet for any sample file) — the fix lane should
  grow this into a `clips → root-motion JSON` converter producing, per clip:
  `frames`, `rootXZ[f]`, `yaw[f]`, `hipsY[f]` (and optionally all-joint FK
  positions, item 5).
- **Wire into:** `stepAR` (`BANNON_v150.src.html:15056`) — add a root drive:
  each frame, set the pelvis/root Rapier body's target velocity from the
  root curve's per-frame delta (ΔXZ × 60 = cm/s → m/s), with yaw driven the
  same way. Start with the two measured profiles as test vectors: motion 24
  (peak 4.51 m/s, 90° turn, 2.26 m travel) and the entrance walk (max
  1.38 m/s). Keep the existing `RATE=30/CAP=22` joint drive for the limbs;
  the root drive is a *separate* channel so the body travels with authority
  while the limbs stay soft.
- **Numbers to use:** root speeds 0–5.1 m/s (fall/slide) and 0–1.4 m/s
  (walk); yaw rates up to ~90° per 0.5 s in turns; root Y = 0 on the mat,
  106.9 cm on the stage (entrance) — the fix lane's ring/stage heights
  should match these constants.

### 2. Hips/CoM height curve as the balance-controller target
- **Source:** `J_Hips` Y per frame from the same decode (X=Z=0 always — it
  is a 1-D curve). Standing 94.58 cm; mat contact ~3.3 cm; lying settle
  ~9.4 cm.
- **Wire into:** the balance controller the fix lane is adding — the hips
  curve *is* the centre-of-mass target. Feed it to the pelvis `Spring3`
  (half-life 0.14 s is already the slowest in the map — keep it) and use
  hips-velocity (peak −277 cm/s in a fall) to scale impact response. The
  settle rebound (3.3 → 9.4 cm over ~27 frames) is the mat's spring-back —
  reproduce it as a damped spring on the pelvis, not as a hard floor clamp.

### 3. Foot IK with `J_FootIK_L/R` targets
- **Source:** skeleton nodes `J_FootIK_L`, `J_FootIK_R` (children of
  `J_Root`) in every 2K26 GLB, e.g.
  `~/workspace/bannon-2k26-models/converted/cm_punk__default_attire.glb`
  (nodes 10–11).
- **Wire into:** `stepAR`'s per-joint drive — add a stance-foot pin: when a
  foot is the support foot (lowest foot, or the foot under the hips' ground
  projection), hold its world XZ fixed while the root translates, solving
  the leg by two-bone IK from the pinned foot through the knee target. This
  is the single most visible anti-float fix after root motion. Bannon's
  existing mat clamp (`_fy = floorY + zoneY + 0.015`) stays as the floor;
  the IK adds the *horizontal* pin it lacks.

### 4. Per-move phase tables (anticipation / contact / settle / hold)
- **Source:** derive from each decoded clip the way §3 derives motion 24:
  anticipation end (first frame root speed exceeds ~200 cm/s or hips
  velocity exceeds −50 cm/s), contact frame (hips Y minimum / root-speed
  peak), settle end (root speed < 10 cm/s), hold tail (trailing static
  frames). Motion 24: anticipation 0–15, contact 69, settle 69–96, hold
  96–111.
- **Wire into:** SPEC §4.1 `timing` (`damage_frame_start/end`,
  `first_vulnerable_frame`, `reversal_frame`, `breakaway_frame`) in the
  moveset library, and `studioApplyClipPose`'s phase mapping — the fix lane
  should replace linear 0–1 phase with phase *segments* so hit sparks,
  damage application and reversal windows land on the clip's real contact
  frames. Build the tables for the 202 verified moves + 286 non-move
  motions first (their clips are extracted); the other 7,962 file-known
  moves get tables when their MotionArea files are extracted after disk
  relief.
- **Also:** pull event timings from the 155 decoded `.adefs` files
  (`adefs-catalog.json` has counts + end frames; `adefs-payload.js` decodes
  full events) — the `AttackPart_*` / `Hit_*` / `Sell_*` argument strings
  are the game's own contact-frame annotations.

### 5. Full-clip retarget: `.clips` → Bannon position targets
- **Source:** Aurora codec (`clips-codec/parse-clips-record.js` +
  `eval-group.js`) + the GLB skeleton (bind poses in
  `~/workspace/bannon-2k26-models/converted/*.glb`).
- **Pipeline:** decode per-track rotations → forward-kinematics on the GLB
  skeleton (rotations are Euler radians; bone order is the track order in
  §2.2) → per-frame **joint world positions** → Bannon's clip format
  (Bannon consumes positions, not rotations — this FK bake is the required
  bridge, and it is also why 2K's rotation-only joints map cleanly onto
  Bannon's position-target pipeline). Retargeting to Bannon's rig is a
  joint-name map: `J_Hips→pelvis`, `J_Chest→chest`, `J_Head→head`,
  `J_Wrist_L/R→haL/haR`, `J_Foot_L/R→ftL/ftR`, etc. (Bannon joint names
  from the `Spring3` half-life map + `stepAR`'s `SEG` table).
- **Priority clips:** the 286 non-move motions (locomotion/idles — the
  fix lane's daily bread) and the 202 verified move clips, starting with
  motion 24 as the reference implementation. The 973 banked Bannon clips
  stay as fallback; 2K clips replace them move by move via the PR #169
  linkage (`src/data/moveClipLink2k26.ts` resolves move ID → clip file →
  clip ID).

### 6. Grapple docking via `J_Dock` / `J_Opponent`
- **Source:** GLB nodes `J_Dock`, `J_Opponent` (children of `J_Root`);
  paired-clip evidence: motion 100's 95 variants; Aurora's
  `analyze-2k26-animation-pair.js`.
- **Wire into:** the grab path in `stepAR` (the `_grabHang` loosen) —
  before loosening, snap the receiver's root to the attacker's
  `J_Opponent` anchor (position + yaw) so the pair starts aligned the way
  2K authors it; *then* let Rapier + the Gang Beasts wobble take over.
  Docking first, physics second — that ordering is what keeps grapples
  looking intentional instead of accidental.

### 7. Weight-class movement scaling
- **Source:** character weight (`.pofo` 0x28 / `CharProfileTable.jsfb`,
  pulled with the moveset library) + variant selection evidence (ID 155
  Giant/Quick/Normal/Slow rope climbs; 2,429 move IDs have >1 record).
- **Wire into:** `Spring3.step`'s stamina scaling (same shape, new input):
  root-drive speed and motor gains scale down with weight class; anticipation
  phase lengthens. Heavyweights should read heavy before they ever throw a
  punch — 2K does this by *selecting different clips per size*, and Bannon
  should do the same once variants are decoded (variant roles are the open
  question in the clip-link lane: @0x40 header field + track-count families).

### 8. Later, after VM disk relief (do NOT start now)
- Extract the remaining ~353 MotionArea files → re-run the clip-link
  catalog scripts → `build_linkage.py` → all 7,962 file-known moves become
  verified with decodable clips. Then decode the locomotion set
  (`MotionArea_00000_00020.clips`, motions 0–19) for real walk/run/idle
  root curves — the one locomotion measurement this study could *not* make
  from in-hand files.
- Pull `MoveData/AttackData.jsfb` (SPEC gap G1) for damage/stamina per move.
- Decode `CAMMoveData` f32 (the largest undecoded per-move block) — prime
  suspect for per-move timing/weight tuning.
- Resolve `reversals.clips` names (needs `ENG.sdb` decryption, SPEC gap G3).

### 9. Do NOT do
- Do not re-extract from the GameDrive CAKs (gutted, ~12% present).
- Do not treat `Spring3`'s velocity cap (7 m/s) as too low — measured 2K
  root peaks are 5.1 m/s; the cap has headroom. If Bannon motion looks
  floaty it is a *target* problem (no root curve), not a cap problem.
- Do not mirror clips at runtime to get left/right variants — 2K authors
  both sides (motions 25/27); mirrored playback flips the weight transfer.
- Do not differentiate raw yaw without unwrapping modulo 2π (§3.3).

---

## 7. Open questions (for later lanes, not blockers)

1. Track 0's second variant ID `0x4914E7A0F409752C` (records for motions 23,
   24, 26; the other variant is `base`) — static in all decoded clips, so
   low value, but unidentified. It is *not* a GLB node name.
2. Variant roles in MotionArea files (attacker/receiver, M/F, weight class):
   the @0x40 header field families ((26 tracks, 24) ×3,732; (73, 1) ×2,128;
   (64, 62) ×1,066) are the lead.
3. `CAMMoveData` f32/f54/f55 semantics (per-move timing/weights?).
4. Whether 2K26's ropes use Havok or animation (ropes weren't in the
   Ringside Report's physics list; the arenas lane may know).
5. Locomotion root curves for walk/run/idle (blocked on extraction, §6.8).

---

## 8. Sources

**Files (all verified by reading/decoding this lane):**
- `~/workspace/bannon-2k26-clip-link/docs-README.md` (linkage method + counts)
- `~/workspace/bannon-2k26-clip-link/clip-catalog.json` (8,015 records)
- `~/workspace/bannon-2k26-clip-link/nonmove-motion-clips.json` (286 motions)
- `~/workspace/bannon-2k26-clip-link/adefs-catalog.json` (155 `.adefs`)
- `~/workspace/bannon-2k26-clip-link/motion-areas.json` (393 ranges)
- `~/workspace/bannon-2k26-clip-link/aurora/.../tools/clips-layout.js`,
  `clips-codec/parse-clips-record.js`, `clips-codec/eval-group.js`,
  `adefs-payload.js`, `analyze-root-coordinate-transform.js`
- `~/workspace/bannon-2k26-clip-link/samples/MotionArea_00023_00028.clips`,
  `samples/1008407.clips`
- `~/workspace/moveset-library-2k/SPEC.md` (§1.4–1.6, §4.1, §5 gaps)
- `~/workspace/bannon-2k26-models/converted/cm_punk__default_attire.glb`
  (skeleton), `~/workspace/bannon-2k26-models/LANDING.md`
- `~/workspace/bannon-upgrade/BANNON_v150.src.html` (`Spring3` L3337,
  `stepAR` L15056)

**This lane's scripts (in this workdir):**
- `decode-root.js` — first-pass root/hips decode + bone-name brute force
- `decode-root2.js` — J_Root/J_anim_origin/feet decode, both sample files
- `decode-root3.js` — animated-track survey + motion 24 frame table

**Public:**
- WWE 2K22 Ringside Report #1 coverage: SportsGamersOnline
  (sportsgamersonline.com), Fightful (fightful.com), ScreenRant
  (screenrant.com) — new animation system; Havok fully implemented for
  props/barricades/weapons (was hair/cloth only)
- Operation Sports, "Behind the Scenes with WWE 2K22 Motion Capture Team"
  — 4,800+ new animations, 2× bigger stage, every move referenced from real
  matches (Patrick Gilmore)
- Shacknews, "WWE 2K25's Derek Donahue on designing gameplay systems"
- Technicolor Games, "WWE 2K22: It Hits Different" — mocap clean-up
- AuroraForge NT100 — auroraforge.live (free Stable line, open source);
  Patreon (dgranletmwo) for the Development line
- 2KLive/Genesis — github.com/2KLive/Genesis (2K19 moveset/pofo tooling)
- LastGenModz, "Decoding the Art of Animation in WWE Games" (tapatalk.com)
  — Yuke's `.Anim`/`.ACTS` format lineage, ERM391, Hanleys/PWM
- SmackTalks.org tutorials (charactermapping.jsfb, 2K22 data structures)
