# Bannon fighter rig audit + perfection — 2026-11-22

Workspace-only record. Nothing was pushed to any repo. All numbers below were
measured from the files in hand by parsing GLB JSON/BIN chunks, the
`skeleton_ref_26.json` reference, and the decoded clip
`3F4D42E950B75DE4` (Coup De Grace 2, 346 frames, 60 fps, motion 54889).

Sources audited:

- `~/workspace/bannon-list3-work/glb/` — 4 untextured fighter GLBs
- `~/workspace/bannon-list3-work/glb-textured/` — same 4 rigs with textures
- `~/workspace/bannon-modded-move-packs/tools/skeleton_ref_26.json` (166 joints,
  identical copy at `~/workspace/bannon-models-fighting/skeleton_ref_26.json`)
- `~/workspace/bannon-models-fighting/demo.html` + `clips.json` (conversion rules,
  matY, teleports — used as the reference implementation, re-verified here)
- `~/workspace/bannon-modded-move-packs/decoded/raw/3F4D42E950B75DE4.json`

## 0. Inventory — what fighter rigs exist in `~/workspace`

243 GLBs were scanned (JSON chunk only: node names, skins, triangle counts).
**8 contain `J_Hips` — that is 4 unique fighters × 2 copies each**
(untextured `glb/` + textured `glb-textured/`). No other fighter rig exists
in the workspace. No GLB for Cody, Punk, AJ, or Flair exists anywhere in
`~/workspace` (their PR #264 16-influence re-conversion cannot be verified
from files in hand). Every other skinned GLB is an arena/weapon/stage prop
(2–66 skin joints, no `J_Hips`).

| Rig | File | Size | Nodes | Skin joints | Tris | Verts | Meshes | Anims | Images/Textures (untextured copy) |
|---|---|---|---|---|---|---|---|---|---|
| Finn Balor 2019 | `finn_balor_2019.glb` | 3,551,084 B | 195 | 177 | 71,927 | 50,134 | 17 | 0 | 0 / 0, 1 material |
| Big Cass | `big_cass.glb` | 4,040,840 B | 190 | 175 | 90,344 | 57,745 | 14 | 0 | 0 / 0, 1 material |
| Elias | `elias.glb` | 3,706,116 B | 330 | 310 | 72,333 | 48,590 | 19 | 0 | 0 / 0, 1 material |
| Enzo Amore | `enzo_amore.glb` | 3,580,532 B | 483 | 462 | 72,224 | 46,280 | 20 | 0 | 0 / 0, 1 material |

Textured copies are the **same rig**: nodes, skins and accessors are byte-equal
to the untextured copies; only meshes differ (materials/textures added).
Finn textured: 12 images / 12 textures / 17 materials. Enzo textured: 16 / 16 / 20.
The untextured copies are therefore the ones to fix; the textured copies inherit
any rig fix. **No fighter GLB embeds any animation.**

Joint-prefix counts (skin joints):

| Rig | `J_` | `H_` | `Hair_` | other |
|---|---|---|---|---|
| Finn | 100 | 74 | 0 | 3 (`vector`, `YCL_AP_003`, `YCL_AP_004`) |
| Big Cass | 100 | 74 | 0 | 1 (`vector`) |
| Elias | 102 | 74 | 132 | 2 (`vector`, `FA_Comb01`) |
| Enzo | 102 | 74 | 285 | 1 (`vector`) |

All four rigs contain **all 166 `skeleton_ref_26` joints** (0 missing from any
rig). The extra `J_` joints in Elias/Enzo vs Finn/Cass are `J_Hair`/`J_Hair_b`
(the hair roots).

## 1. Verdict table — perfected / not

| Rig | Status | Exact defects |
|---|---|---|
| Finn Balor 2019 | **NOT perfected** | 4-influence skinning only (§5); twist helpers undriven in engine — driver built + tested here, **not yet wired into `demo.html`/engine** (§6); face joints (`J_Jaw`, tongue ×4, teeth ×2, eyes ×2) have no clip tracks and stay at rest (expected — clips carry no face data); `YCL_AP_003/004` carry zero skin weight (harmless dead joints); untextured copy has no textures (textured copy exists). |
| Big Cass | **NOT perfected** | Same core defects as Finn (4-influence; twist driver unwired; face at rest). No `YCL_AP_*` extras. |
| Elias | **NOT perfected** | Same core defects as Finn/Cass, **plus**: `H_Ebw_Out_L` and `H_Ebw_Out_R` rest translations are **1.047 cm off** `skeleton_ref_26` (only rest-pose defect found in any rig, §2); hair rig 100% undriven — every gram of hair skin weight sits on joints no clip ever moves (§8). |
| Enzo Amore | **NOT perfected** | Same core defects, **plus**: hair rig 46.5% undriven (§8). Largest joint count (462) is hair, not body. |

**What this task perfected:** joint-name mapping for all 4 rigs (§4,
`joint_mapping.json`); a twist-helper driver as a tested JS module (§6,
`twist-driver.mjs` + `test-twist-driver.mjs`); a root-motion channel spec (§7);
the FK retarget proof for all 4 rigs (§3). **What is still NOT perfected:**
16-influence skinning (blocked on a re-conversion run, §5 — source files are
in hand, the converter run is not); engine wiring of the twist driver and of
root motion (code exists, integration into `demo.html`/engine not done here);
hair secondary motion; face animation (no source data in any clip).

## 2. Rest pose vs `skeleton_ref_26` — verified, with one defect

Method: for each of the 166 reference joints, compared the GLB node local
translation against `D · t_skel / 100` with `D = diag(1,-1,-1)`, and the GLB
rest rotation against `D · R_skel · Dᵀ`, where `R_skel` is built from the
reference Euler angles `[rx, ry, rz]` as `Rz·Ry·Rx`. Parent links were also
compared (0 mismatches in 164 parented joints).

- Finn: max rotation-matrix diff **0.000086**, max translation diff **0.055 mm**.
- Big Cass: max translation diff **0.024 mm**. Enzo: **0.014 mm**.
- **Elias: `H_Ebw_Out_L` and `H_Ebw_Out_R` differ by 0.01047 m (1.047 cm)** —
  reference local t (21.942, ±0.027, 3.384) cm vs Elias GLB
  (0.22989, ∓0.00027, −0.03384) m. The elbow-out volume helpers sit ~1 cm off
  the template in Elias only. Every other Elias joint matches to <0.06 mm.
- Cross-rig rest world positions: the **body chain is template-identical** in
  all 4 rigs (hips 1.0870 m, head 1.7764 m, foot joints 0.0988–0.0989 m, toe
  joints 0.0379–0.0381 m, all bone lengths equal to 4 decimals — see §3).
  The only cross-rig rest differences are **face joints** (different faces):
  Finn vs Cass max 1.68 cm at `J_Tongue4`; Finn vs Elias max 7.50 cm at
  `J_Eye_R`; Finn vs Enzo max 1.73 cm at `J_LowerTeeth`. Face joints are not
  driven by clips, so this does not affect retargeting.

Rest bone lengths (metres, identical in all 4 rigs):

| Segment | Length | Segment | Length |
|---|---|---|---|
| Hips→Spine1 | 0.0654 | Shoulder_L/R→Elbow_L/R | 0.2820 |
| Spine1→Spine2 | 0.1349 | Elbow_L/R→Wrist_L/R | 0.2810 |
| Spine2→Chest | 0.1349 | Leg_L/R→Knee_L/R | 0.4364–0.4365 |
| Chest→Neck | 0.2259 | Knee_L/R→Foot_L/R | 0.4848–0.4849 |
| Neck→Head | 0.1354 | Foot_L/R→Toe_L/R | 0.1223 |

Sole reference: the lowest bind-pose vertex over all meshes is the shoe sole
at **y = −0.0091 m** (9.1 mm below the root origin). So in rest space the sole
is 0.1079 m below the `J_Foot` joint and 0.0470 m below the `J_Toe` joint.
These offsets are used for the feet-on-mat numbers in §3.

## 3. Retarget check — Coup De Grace 2 on all 4 rigs

Method: full FK in Python following `demo.html` exactly
(`three_t = (x,−y,−z)/100`, `three_q = QD·q·QD⁻¹`, `pos = rest + three_t`,
`q` absolute local; untracked joints keep rest). Mat in engine space is
`y = −1.3332 m` (matY 133.32 cm, independently confirmed: `clips.json` lists
`matY_cm: 133.3` and teleports `[175, 225]` for this clip).

**Result: PASS on all 4 rigs, with identical numbers** — because the driven
body skeletons are template-identical (§2), the same clip produces the same
pose on every rig. Per-rig pass/fail is therefore the same; the only per-rig
differences are the Elias `H_Ebw_Out` offset and the hair rigs (§8), neither
of which is in the driven chain.

| Check (346 frames) | Finn | Big Cass | Elias | Enzo |
|---|---|---|---|---|
| Bone-length spread, all 15 segments (max−min) | 0.0000 m | 0.0000 m | 0.0000 m | 0.0000 m |
| Hips height above mat: min / mean / max | 0.797 / 1.686 / 2.760 m | same | same | same |
| Hips height, last 25% mean / final frame | 0.963 / 1.026 m | same | same | same |
| Hips height, frame 0 (top-rope perch) | 2.325 m | same | same | same |
| Foot-joint height above mat: min / last-25% mean | 0.082 / 0.101 m | same | same | same |
| Toe-joint height above mat: min / last-25% mean | 0.017 / 0.034 m | same | same | same |
| Root world path: XZ / XYZ length | 4.529 / 7.183 m | same | same | same |
| Root max 1-frame step | 0.947 m @ f224 | same | same | same |

Why bone lengths are exactly rigid: **only 6 of the 73 clip tracks carry any
translation at all** — `J_Root` (max 423.0 cm), `J_Hips` (108.7 cm), `J_Dock`
(435.42 cm), `J_Opponent` (302.91 cm), `J_anim_origin` (435.42 cm), `vector`
(137.19 cm). All 67 other tracks are rotation-only (`t = 0` exactly,
including wrist/elbow/knee/foot/chest), so no limb segment can stretch.
Bone-length spread 0.0000 m is exact, not rounding.

Feet on mat (sole-corrected, using §2 offsets): the soles sit **0.7–1.3 cm
below the mat plane on average in the landing segment** (foot-joint mean
0.101 m − 0.1079 m sole offset = −0.007 m; toe mean 0.034 m − 0.0470 m =
−0.013 m) and dip to **2.6–3.0 cm below at worst** over the whole clip
(impact). With the demo's existing +1 cm group lift (`MAT_LEVEL = 0.01`),
the standing segment soles sit within ~0–3 mm of the mat and the worst dip
is ~2 cm under at the landing impact. Verdict: feet-on-mat PASS with a
~1 cm systematic penetration that the demo's lift already mostly absorbs;
no retarget fix needed, but do not remove the lift.

## 4. Joint-name mapping to `skeleton_ref_26`

Full mapping (mapped list + unmapped list per rig) is in
`joint_mapping.json`. Summary:

| Rig | Skin joints | Mapped | Coverage | Unmapped (count) |
|---|---|---|---|---|
| Finn | 177 | 166 | **93.79%** | 11 |
| Big Cass | 175 | 166 | **94.86%** | 9 |
| Elias | 310 | 166 | **53.55%** | 144 |
| Enzo | 462 | 166 | **35.93%** | 296 |

Coverage is low on Elias/Enzo only because of the hair rigs (132 / 285
`Hair_*` joints), which are not in `skeleton_ref_26` at all. **Every one of
the 166 reference joints is present in every rig** — mapping coverage of the
reference itself is 100% on all four. Unmapped joints:

- Finn (11): `J_Jaw`, `J_Tongue1–4`, `J_lowerTeeth`, `J_Eye_L`, `J_Eye_R`,
  `J_upperTeeth`, `YCL_AP_003`, `YCL_AP_004`.
- Big Cass (9): `vector` is mapped; unmapped are `J_Jaw`, `J_Tongue1–4`,
  `J_lowerTeeth`, `J_Eye_L`, `J_Eye_R`, `J_upperTeeth`. (Note: `vector` is a
  reference joint — `skeleton_ref_26` has 166 entries including `vector`.)
- Elias (144): the 11 face joints above + `J_Hair`, `J_Hair_b`, `FA_Comb01`,
  + 132 `Hair_b*` joints.
- Enzo (296): the 9 face joints above + `J_Hair`, `J_Hair_b` + 285 `Hair_b*`
  joints.

Unmapped joints are all either face (no clip tracks exist for them — clips
carry no face data) or hair (no clip tracks exist for them either). Nothing
a clip could drive is unmapped.

## 5. Skinning — 16-influence: PROVEN NOT RECOVERABLE from these GLBs

Measured on every primitive of every rig:

- **No `JOINTS_1`, `JOINTS_2`, `JOINTS_3` (and no `WEIGHTS_1–3`) accessor
  exists in any rig.** Every primitive carries exactly `JOINTS_0` +
  `WEIGHTS_0`, both `VEC4`: `JOINTS_0` is `UNSIGNED_BYTE` (5121) on
  Finn/Big Cass and `UNSIGNED_SHORT` (5123) on Elias/Enzo (they need >255
  joint indices); `WEIGHTS_0` is `FLOAT` (5126) on all four.
- Influences actually used per vertex (non-zero weights):

| Rig | 1 infl. | 2 infl. | 3 infl. | 4 infl. | Verts |
|---|---|---|---|---|---|
| Finn | 25,548 | 8,368 | 3,198 | **13,020 (26.0%)** | 50,134 |
| Big Cass | 27,406 | 20,969 | 2,841 | **6,529 (11.3%)** | 57,745 |
| Elias | 18,886 | 9,535 | 5,875 | **14,294 (29.4%)** | 48,590 |
| Enzo | 20,237 | 12,475 | 2,921 | **10,647 (23.0%)** | 46,280 |

- **Every vertex's weights sum to exactly 1.0000** (min = max = mean = 1.0;
  0 verts below 0.99, 0 above 1.01, 0 zero-weight verts). The converter
  renormalised after truncation: the dropped 5th–16th influences are gone
  and their weight was redistributed into the kept 4. There is no trace of
  them left in the file to reconstruct — no second accessor, no residual,
  no un-normalised sum to solve for.
- Distinct joints that ever receive weight: Finn 124/177, Cass 121/175,
  Elias 249/310, Enzo 408/462. The never-weighted joints (Finn 53, Cass 54,
  Elias 61, Enzo 54) are the root/camera/dock/IK markers, the finger/toe
  stubs, the `H_Foot`/`H_Toe` helpers, the jiggle helpers (`H_Lat_Jig`,
  `H_Pec_Jig`, `H_Gut_Jig`, `H_Quad_Jig` — 9 joints carry `jig_index != -1`
  in `skeleton_ref_26` and are physics-driven, not skinned), the collar RBF
  joints, `J_Neck` (Finn/Cass) and `J_Shoulder_L/R` (Finn/Cass/Elias — the mesh is weighted
  to the helpers around them instead), and the dead extras
  (`YCL_AP_003/004`, `FA_Comb01`, `J_Hair_b`/`Hair_b18` in Elias,
  `J_Hair`/`J_Hair_b` in Enzo).

That is the proof: 13,020 Finn vertices already fill all 4 slots, weights
are renormalised to 1.0, and no second joint set exists. **16-influence
cannot be produced from these GLBs. It requires re-conversion from the
source `.mcd` files.** This is NOT claimed done anywhere in this audit.

### Re-conversion recipe (landing-ready)

Per `bannon-how-2k-builds-it.md` §(skin weights): the old converter kept 4
of up to 16 influences per vertex — body mean 2.3% of weight lost, jacket
mean 7.7%, max 34% — real stretching at elbows/shoulders/jackets. Only Cody,
Punk, AJ, Flair were re-converted (PR #264); no GLB of theirs is in hand to
verify, and this audit does not verify that claim.

**Correction to the handoff premise:** the source `.mcd` files for these four
fighters are NOT "on the VM, not here" — they are in this workspace under
`~/workspace/bannon-list3-work/mcd-stage/` and contain the joint names
(verified: `J_Hips`, `J_Elbow_L`, `H_Elbow_L_tw01` present as strings).
Exact files:

| Rig | Base model `.mcd` | Attire `.mcd` |
|---|---|---|
| Finn Balor 2019 | `FinnBalorEntrancePort/Files/Characters/576_Finn_Balor_2019/BaseModel/baseModel.mcd` (6.5 MB) | `FinnBalorEntrancePort/Files/Characters/576_Finn_Balor_2019/576_Default_Attire/576_Attire.mcd` (12 MB) |
| Big Cass | `EnzoAndCassPorts/Characters/BigCass/BaseModel/baseModel.mcd` (6.5 MB) | `EnzoAndCassPorts/Characters/BigCass/Attire/Attire.mcd` |
| Enzo Amore | `EnzoAndCassPorts/Characters/EnzoAmore/BaseModel/baseModel.mcd` (6.3 MB) | `EnzoAndCassPorts/Characters/EnzoAmore/575_Default_Attire/575_Attire.mcd` |
| Elias | `EliasPorts/Characters/Elias/BaseModel/baseModel.mcd` (6.8 MB) | `EliasPorts/Characters/Elias/Attire/Attire.mcd` |

(All paths under `~/workspace/bannon-list3-work/mcd-stage/`.)

Recipe:

1. Take the converter (or converter version) used for PR #264 — the one that
   emits `JOINTS_0–3` + `WEIGHTS_0–3` (4× `VEC4`, up to 16 influences).
   The converter identity/invocation was not in the files in hand; it must
   be taken from PR #264 itself. Do not use the old 4-influence converter
   and do not route through Blender's default glTF exporter (it caps at 4
   influences per vertex — the same bug in another form).
2. Re-convert each rig from its baseModel + attire `.mcd` above (base +
   attire both — the GLBs' meshes span both, e.g. Finn's jacket/attire).
3. Verify the output before landing, per rig: `JOINTS_1–3` accessors exist
   on every skinned primitive; per-vertex influence histogram shows
   5+ influence verts; weight sums are 1.0; joint count / rest pose /
   `skeleton_ref_26` match unchanged (max translation diff ≤ 0.1 mm,
   same check as §2); textured copy re-derived from the same conversion.
4. Land as new GLBs next to the current ones (do not overwrite in place
   until the checks pass); the textured `glb-textured/` copies must be
   regenerated from the same run, not hand-patched.

## 6. Twist-helper driver — built and headless-tested

### Why a driver is needed

The clip carries **zero `H_*` tracks** (73 tracks: 72 named, 0 `H_*`,
0 `Hair_*`, 0 face). The 5 twist helpers (`H_Elbow_L/R_tw01/02`,
`H_Neck_tw`) therefore sit at rest while the full twist is applied at the
single `J_Wrist`/`J_Head` joint — even though the forearm skin is genuinely
weighted to them (Finn L: tw01 total weight 267.9 over 1,105 verts, tw02
536.7 over 1,294 verts; R: 140.3 / 611 and 398.5 / 858; `H_Neck_tw` 102.0
over 1,059 verts; similar on all four rigs). That is the candy-wrapper
defect, and it is in the engine, not in the files: the helpers exist, are
weighted, and are correctly placed — nothing drives them.

### Fractions — measured from rest geometry, not guessed

Each helper sits exactly on its bone axis in the GLB rest pose
(perpendicular distance 0.0000 m; verified on Finn and Elias — all four rigs
share the template rest pose). Fraction = rest position projected onto the
parent→child bone segment:

| Helper | Fraction along bone | Rest offset |
|---|---|---|
| `H_Elbow_L_tw01` / `H_Elbow_R_tw01` | **0.3463** | 0.0973 m of 0.2810 m elbow→wrist |
| `H_Elbow_L_tw02` / `H_Elbow_R_tw02` | **0.6822** | 0.1917 m of 0.2810 m elbow→wrist |
| `H_Neck_tw` | **0.4953** | 0.0670 m of 0.1354 m neck→head |

Helpers are children of `J_Elbow_L/R` / `J_Neck`, rest rotation identity
(to ~1e-6), so a helper's local rotation is a pure axis-angle about the
bone axis.

### Driver design (`twist-driver.mjs`)

Per frame, after the clip pose is applied to the `J_` joints:

1. Take the source joint's clip quaternion (`J_Wrist_L/R` for the forearm,
   `J_Head` for the neck), convert to engine space
   (`three_q = QD·q·QD⁻¹`, `QD` = 180° about X).
2. Extract its **signed twist angle about the bone axis**
   (`2·atan2(v·a, w)`), and subtract the **rest twist** — this is essential:
   the wrist rest orientation is itself twisted **exactly 90.00°** about the
   forearm axis (both sides), so the absolute clip twist (54–103°) would
   rotate the helpers even in bind pose. Head rest twist is 0.01° (≈0) but
   the same subtraction is applied.
3. Set each helper's local quaternion to
   `axisAngle(boneAxis, fraction × Δtwist)`. The wrist/head keep their full
   clip rotation — total twist at the end of the bone is unchanged, only
   spread: elbow 0% → tw01 34.63% → tw02 68.22% → wrist 100%.

### Headless test (`test-twist-driver.mjs`, `node test-twist-driver.mjs`)

Run on the real clip + Finn rest fixture (`rest_fixture_finn.json`).
Result: **PASS**. Bind-pose check: helper quats exactly identity
(max |w−1| = 0.00e+0). 0 unit-quaternion violations over 346 frames.
Dynamic twist (Δ from rest) and helper angles carried:

| Source joint | Δtwist max \|·\| | Δtwist mean \|·\| | Helpers (max deg carried) |
|---|---|---|---|
| `J_Wrist_L` | 35.55° | 17.84° | tw01 **12.31°**, tw02 **24.25°** (was 0.00°) |
| `J_Wrist_R` | 32.70° | 12.49° | tw01 **11.32°**, tw02 **22.31°** (was 0.00°) |
| `J_Head` | 31.64° | 5.84° | `H_Neck_tw` **15.67°** (was 0.00°) |

Candy-wrap, numerically — largest single twist step between adjacent joints:

| Chain | BEFORE (driver off) | AFTER (driver on) | Reduction |
|---|---|---|---|
| Forearm L | **35.55° in one step** (all at wrist) | **12.31°** max step (0 → 12.31 → 24.25 → 35.55) | 65.4% |
| Forearm R | **32.70° in one step** | **11.32°** max step (0 → 11.32 → 22.31 → 32.70) | 65.4% |
| Neck | **31.64° in one step** (all at head) | **15.67°** max step (0 → 15.67 → 31.64) | 50.5% |

Status: driver **built and tested, NOT wired in**. Wiring it means calling
`createTwistDriver(rest).solveFrame(...)` per frame in `demo.html`/engine
after the clip pose is applied and assigning the five helper quats. That
integration was not done in this task (workspace record only, no engine
changes). The other 69 `H_*` helpers (volume/jiggle/RBF) are not twist
helpers and are out of scope for this driver — the 9 `*_Jig_*` joints carry
`jig_index != -1` in `skeleton_ref_26` and need a jiggle/physics driver,
not a twist fraction.

## 7. Root-motion wiring — channel spec for the engine

Measured from the clip (`J_Root` track, engine/three space, metres):

- Root world path: **XZ 4.529 m, XYZ 7.183 m** over 346 frames (5.77 s).
  Start (0, 0, 0) → end (0.701, −1.333, 4.226) — the dive travels 4.23 m
  along +Z and ends on the mat.
- Root Y range −1.333 m (mat) to +1.426 m (2.76 m above the mat at the perch).
  X range −0.047…0.701 m, Z range 0…4.230 m.
- **Segment cuts (teleports, do NOT play as motion):** f174→175 **0.687 m**,
  f224→225 **0.947 m** in one frame. `clips.json` independently lists
  teleports `[175, 225]` for this clip. Largest non-cut step is **0.132 m**
  (mean step 2.08 cm/frame in clip space).
- `J_Opponent` world position is **static**: (0.076, −1.330, 3.029) for all
  346 frames, total path 0.01 m, max step 0.0 m. Its local track cancels the
  root motion exactly. The receiver anchor is a fixed point on the mat,
  3.03 m in +Z from the attacker start.

Spec for the engine (per frame `f`, clip space cm → engine m with
`three_t = (x, −y, −z)/100`):

```
rootMotion[f] = {
  delta: three_t(J_Root)[f] - three_t(J_Root)[f-1],   // apply to fighter group position
  teleport: f in {175, 225} for this clip,             // general: |delta| > 0.25 m in one frame
        //  => snap group to three_t(J_Root)[f] instead of integrating delta; never lerp across it
  matY: 133.32 cm (per-clip; clips.json matY_cm, or mode of J_Root Y over last 25% of frames)
  opponentAnchor: world(J_Opponent)[f]                // static here; in general read per frame
        //  => place receiver group at this world transform
}
```

Currently the engine does not wire root motion at all (known fact): the
fighter group stays at its spawn point and the clip's `J_Root` translation
moves the body relative to the group. Wiring = per-frame group position
update from `rootMotion.delta` with the teleport snap rule above. The
per-clip teleport list already exists in `clips.json` (`teleports` field) —
use it, do not re-derive it per frame at runtime.

## 8. Hair rigs — driven by nothing

The clip has **zero `Hair_*` tracks**, so every hair joint keeps its rest
local pose and the hair moves rigidly with the head (plus whatever the
`J_Head`-weighted vertices do). Visual consequence: no secondary motion —
long hair will not swing, lag, or settle; during the Coup De Grace dive and
landing it stays frozen in its rest shape relative to the head, and will
clip through the shoulders/back on fast head motion instead of following.

| Rig | Hair joints | `M_Hair` verts | Weight on `Hair_*` joints | Weight on other joints | Consequence |
|---|---|---|---|---|---|
| Finn | 0 | 9,001 | 0.0 (none exist) | 8,999.7 on `J_Head` (~100%) | Hair is rigidly head-locked by construction. Correct for short hair; nothing to drive. |
| Big Cass | 0 | 9,277 | 0.0 (none exist) | 9,277.0 on `J_Head` (100%) | Same as Finn. |
| Elias | 132 | 8,685 | 5,046.9 (**58.1%**) | 3,638.1 on `J_Hair` (41.9%, itself undriven) | **100% of hair weight is on undriven joints.** Hair is a rigid helmet in its rest shape. |
| Enzo | 285 | 7,101 | 3,302.1 (**46.5%**) | 3,798.9 on `J_Head` (53.5%) | 46.5% rigid in rest shape; 53.5% rigidly head-locked. The big `Hair_b157` chain alone carries 1,273.4 total weight and never moves. |

No hair driver was built in this task: there is no clip data to drive it
from, so it needs either a procedural secondary-motion (spring/jiggle)
driver or authored hair tracks. The `J_Hair`/`J_Hair_b` roots are themselves
undriven (zero total skin weight on `J_Hair_b` in Elias, on `J_Hair` and
`J_Hair_b` in Enzo — the roots exist but carry no vertices).

## 9. Clip notes (for the record)

Clip `3F4D42E950B75DE4`: 73 tracks, 72 named via FNV-1a-64 against
`skeleton_ref_26`, 1 unknown hash `9A7CE19BAA54C278` — static identity
(`t = 0`, `q = [1,0,0,0]`) on all 346 frames, nameable from no table in
hand, harmless whether skipped or applied. 8 tracks are fully static:
the unknown hash + `J_FootIK_L/R`, `J_Cam1`, `J_Cam1_fov`, `J_Cam2`,
`J_Cam2_fov`, `J_Cam_Offset`. Tracked body joints: all fingers, both arms
and legs, spine, neck, head, hips, root, opponent, dock, anim origin,
cameras. No `H_*`, no hair, no face. `J_Hips` local rotation angle runs
156.8–179.9° (the hips rest orientation is near-flipped in this
parameterisation — that is the rest pose, not an error).

## 10. Files delivered in `~/workspace/bannon-models-perfected/`

- `rig-audit.md` — this file.
- `joint_mapping.json` — per-rig mapped/unmapped joint lists + coverage %.
- `twist-driver.mjs` — the twist-helper driver (`createTwistDriver`).
- `test-twist-driver.mjs` — headless test; run `node test-twist-driver.mjs`.
- `rest_fixture_finn.json` — rest local pos/quat for the twist-chain joints
  (extracted from `finn_balor_2019.glb`; template-identical on all 4 rigs).

## 11. Open work (not done here)

1. **16-influence re-conversion** for Finn, Big Cass, Elias, Enzo (§5 recipe;
   source `.mcd` files are in hand, converter run + PR #264 reference needed).
2. **Wire the twist driver** into `demo.html`/engine (code tested, integration
   not done); verify visually on the Coup De Grace clip.
3. **Wire root motion** per the §7 spec (delta integration + teleport snap);
   use `clips.json` `teleports`/`matY_cm` per clip.
4. **Hair secondary motion** for Elias/Enzo (procedural spring driver or
   authored tracks — no clip data exists to drive it from).
5. **Elias `H_Ebw_Out_L/R`** 1.05 cm rest offset — either accept as a
   per-model variation or correct to the template at re-conversion time.
6. Face animation — no source data in any clip; out of scope until face
   tracks exist.
