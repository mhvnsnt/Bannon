# 2K Skinning Diagnosis — what 2K does vs what Bannon did

**Lane:** 2K skinning/weighting pull-in (Mars's order 2026-11-21 ~07:19).
**Workdir:** `~/workspace/bannon-2k-skinning/`. **Branch:** `muse/2k-skinning-fix`
vs `muse/web-upgrade`. **Date:** 2026-11-21.

## TL;DR

Mars's models looked broken in motion — floating gloves, rigid jackets,
forearms that bent the wrong way, fighters at the wrong height — while
every bind-pose render and gate check passed. The cause was not the skin
weights. It was three converter defects, all invisible at bind pose:

1. **Wrong Euler order (XYZ instead of ZYX)** — the skeleton of EVERY 2K
   GLB ever converted was built upside-down (head joint at 0.40 m, feet
   at −2.07 m). Every pose, every retarget aim, and the engine's height
   estimate read the inverted joints. **This is the big one.**
2. **`pal > 512` guard dropped entire skins** — any `.mcd` with more than
   512 bones lost ALL its skin data. AJ Styles' attire (525 bones) shipped
   12 of 19 meshes with no skinning at all: gloves, jacket, hood, tights,
   kneepads, shoes, hair — all frozen at bind pose while the body moved.
3. **Top-4 truncation dropped weight** — 2K stores up to 16 influences
   per vertex; the converter kept 4 and threw the rest away (body mean
   2.3%, jacket mean 7.7%, max 34% on single verts). Fixed by
   redistributing the dropped weight to kept ancestors.

Plus an engine-side fix: 2K-rig models matched **zero** bones in the
deployed builds (no `J_` entries in the bone map at all), so a 2K model
in-game held its bind pose while the procedural skeleton moved. The 2K
mapping is added (19/19 verified) with two bind bugs fixed.

All four fixes are in this PR, with re-converted models, posed renders
(old vs new, same pose), and a new gate check (A7) that catches defect 2
— the old gate passed the broken AJ model because A1 only checks meshes
that HAVE weights.

## What 2K does (measured from the files, not from memory)

### Skin format (`.mcd` skin block, trailing block per mesh)

```
[u16 pal] [u16 N] [nv*N u16 bone-index] [nv*N u8 weight] [nv*4 u8 aux]
```

- `pal` = skin palette size (bone count the skin may reference).
- `N` = influences per vertex, up to 16 (8 on body/jacket, 3 on shoes).
- Weights are u8 and sum to **exactly 255** per vertex in the source
  (verified on 4,353 verts of AJ's M_Combinations and across Cody/Punk).
- The `aux` block (nv×4 u8) is likely morph/region metadata — purpose
  unknown, deferred (the converter ignores it, correctly).
- Skin indices are palette indices into the `.mcd` bone list, remapped
  through bone names when base + attire skeletons unify.

### Skeleton (`.mcd` BONE chunk)

```
[size][f32 2.0][f32 0.1][u32 count][records ~33B: u32 flags, u16 idx,
 u16 parent, 6f pos+euler, u8]
```

- Units are cm, Y-down, facing −Z. glTF conversion is
  `pos = (x, −y, −z) × 0.01` (180° about X + cm→m).
- **Rest rotations are ZYX Euler** (`R = Rz·Ry·Rx`) — proven by FK
  against the mesh (see §1). The clip animation Eulers are YZX
  (ROTATION_FRAME.md) — rest and clip Eulers are DIFFERENT conventions.
- One 175-joint universal rig (PR #217); extras are per-attire hair
  (`Hair_b*`) + cloth-sim (`Ct_sim_*`) chains appended after the core.
  AJ's attire file has 525 bones (the full 175 + 350 attire/hair/cloth).
- **The bind pose is a T-pose** — arms horizontal, wrists at 1.40 m,
  fingertips at x = ±0.83 m (measured from the mesh vertex centroids).
  Not an A-pose. Every posed render in this lane is defined from the
  T-pose rest.
- H_ helpers (twist/RBF bones) carry 26% of body skin weight and 48%
  of jacket weight. They follow J_ parents; Bannon lacks only their
  local corrective motion (follow-up, not guessed here).

### How 2K's engine applies weights

Standard linear blend skinning: `v' = Σ w_i · (M_i · IBM_i) · v`,
up to 16 influences, weights normalized to 1.0. Nothing exotic — the
format is the system, and the system is lossless in the source.

## What Bannon did (the defects)

### Defect 1 — Euler order: XYZ instead of ZYX (ALL 2K GLBs)

**The bug.** `mcd2glb.py` converted bone rest Eulers with
`euler_xyz_to_quat(rx, −ry, −rz)` — R = Rx·Ry·Rz. The `.mcd` rest
Eulers are ZYX (R = Rz·Ry·Rx).

**The proof.** FK from the raw `.mcd` bone records (Flair baseModel,
175 bones), all six Euler orders, against the mesh vertex centroids:

| Order | Head (want 1.78 m) | Foot (want 0.10 m) | Wrist err | Mean err |
|-------|-------------------|-------------------|-----------|----------|
| XYZ (converter) | 0.40 m | −2.07 m | — | broken |
| YZX | 1.78 m | 0.10 m | 31.6 cm | 19.3 cm |
| **ZYX** | **1.78 m** | **0.10 m** | **2.3 cm** | **6.1 cm** |
| ZXY | 1.78 m | 0.10 m | 49.0 cm | 26.5 cm |

ZYX wins decisively (wrist 2.3 cm, finger 1.7 cm from the mesh
centroids). The spine chain shows why: `J_Hips` rot = (π, 0, −π/2);
under XYZ the spine extends DOWN (+Y in Y-down), under ZYX it extends
UP. The converter's own docstring said "the convention only matters
for future animation retargeting" — wrong: it mattered for every pose,
every retarget aim, and the height estimate, from day one.

**Why nothing caught it.** The IBMs are computed from the SAME wrong
matrices, so `jointWorld × IBM = identity` at bind: every bind-pose
render is pixel-correct, every bind check passes. The defect is only
visible in motion — which is exactly what Mars reported ("models move
wrong") and what the bind-pose gates never tested.

**What it broke, concretely:**
- Blender posing: an "elbow flex" swung the forearm sideways; close-up
  cameras aimed at joint positions framed the thigh instead of the elbow.
- The engine's `_aimLocal` retarget: aim directions computed from
  inverted joint positions (the 2K mapping was also missing — see §4 —
  so this compounded).
- The engine's height estimate: bone span 2.151 m → estimate 2.54 m
  for a 1.98 m mesh (PR #178's bone-span bug — the doc describes the
  symptom exactly: "head joint at 0.40 m, toe stubs at 2.15 m" — but
  attributes it to "a rotated frame" rather than the Euler bug).
- The Sting lane's "naive posing looks wrong (Y-down frame artifact)"
  was this bug, not a frame artifact.

**The fix.** `euler_zyx_to_quat(rx, −ry, −rz)` — R = Rz(−rz)·Ry(−ry)·
Rx(rx), the X180 conjugation applied to the correct order. Verified:
all four re-converted GLBs now read J_Hips (0, 1.09, 0), J_Head (0,
1.78, 0.02), J_Foot (0.19, 0.10, 0), J_Wrist (0.73, 1.41, 0.10) —
matching the mesh centroids. Bind renders are unchanged (IBMs
recomputed consistently — still identity at rest).

**Blast radius.** EVERY 2K GLB in every repo was converted with the
XYZ bug and needs re-conversion to pose correctly. The four models in
this PR are re-converted; the rest are a re-conversion wave (the
converter fix is the deliverable — re-running it is mechanical).

**Residual.** With the correct skeleton the engine's height estimate
improves (2.54 m → 2.31 m) but is still wrong: the ×1.18 padding is
calibrated for ankle→neck spans (Mixamo), while the 2K bone span
already covers the full body (0.00–1.96 m vs mesh 0.00–1.98 m), so
the padding overshoots by 18% and a 2K fighter still renders ~14%
short without the scale brick. The brick's mesh-based correction
remains necessary and remains correct. See the scale section of
`play/DEFECT_CATALOG.md`.

### Defect 2 — `pal > 512` guard dropped entire skins (AJ Styles)

**The bug.** `mcd.py` `_parse_skin` rejected any skin whose palette
exceeded 512 bones: `if pal > 512: skip`. AJ Styles' `610_Attire.mcd`
has 525 bones and a VALID skin (pal=525, N=8, all 4,353
M_Combinations verts sum exactly 255, indices in range). The guard
dropped the skin of all 19 attire meshes — 12 of the 19 meshes in the
shipped AJ GLB had NO `JOINTS_0`/`WEIGHTS_0` at all.

**What it looked like.** The old posed render shows it plainly: the
gloves float detached in mid-air ~0.3 m from the hands, the jacket
hangs rigid, the tights/kneepads/shoes/hair don't follow the body.
The skinned meshes (body, head) move; the unskinned ones freeze at
bind pose. This is the "broken joints / detached parts" look.

**Why the gate missed it.** A1 (structure) only checks meshes that
HAVE weights — an unskinned mesh passes vacuously. The old AJ GLB
passed A0–A4.

**The fix.** The guard is now `pal > len(self.bones)` — a palette
can't exceed the file's own skeleton (the 0xFFFF `.mdl` sentinel is
handled before). New gate check **A7 (skin-complete)**: every mesh
in a skinned GLB must HAVE `JOINTS_0`/`WEIGHTS_0`. Negative control:
the old AJ GLB fails A7 on 12/19 meshes; the new one passes 19/19.

**Blast radius.** Scanned all local `.mcd` files (extracted/ +
bannon-2k26-models/): ONLY AJ's attire exceeds 512 bones. Miz +
Anderson (same wave) verified skinned OK in the repo GLBs. Arena
`.mcd` files with 0 bones are legitimately unskinned static props —
A7 only applies when the GLB has a skin. (Note: wave 3b's lane found
the same defect class independently on Abyss (0/12 skinned) and
fixed gate A1 to reject it — the two gate changes overlap; the merge
reconciles them. My A7 is the dedicated check with the pal>512
provenance.)

### Defect 3 — Top-4 truncation dropped weight (all 2K GLBs)

**The bug.** 2K stores up to 16 influences/vertex; glTF carries 4.
The converter kept the top 4 by weight and DISCARDED the rest, then
renormalized — silently moving up to 34% of a vertex's weight onto
the wrong bones. Measured loss: body mean 2.3% (max 34%),
jacket mean 7.7% (84% of verts affected). H_ helpers carry 26–48%
of the weight, so the truncation disproportionately deleted helper
influence — the exact weights that keep elbows/shoulders smooth.

**The fix.** Parent-redistribution: dropped weight flows to the
nearest KEPT ancestor of the dropped bone (helpers redistribute to
their J_ parent), duplicates merged, then renormalize. All new weight
sums are exactly 1.0000. Measured redistribution matches the loss
exactly (body 1.5% redistributed + 0.8% unassigned = 2.3% total).
The visible difference at a single elbow flex is sub-visual (AJ's
redistribution is 0.6% on the body) — the fix matters cumulatively
across a match, and the numbers are exact.

### Defect 4 — Engine: 2K models matched ZERO bones (engine-side)

**The bug.** The engine's `BONE_MAP_EXACT` had no `J_` entries at
all — a 2K-rig model in-game matched zero bones, so the retarget
drove nothing and the model held its T-pose bind while the
procedural skeleton moved underneath. Verified 0 hits for
`J_Shoulder_L`/`jshoulderl`/`J_Clavicle_L` in both deployed builds.

**The fix.** 2K candidate lists added to `BONE_MAP_EXACT` in both
HTMLs (src + dist, identically). Two bind bugs found by the replica
bind test (`bind_replica.cjs`, which replicates the engine's bind
exactly) and fixed:
- Clavicle alias theft: the clavicle entries' `shoulder_l`/`shoulder_r`
  candidates alias-matched `J_Shoulder_L/R` (the alias strips the
  leading `j`), STEALING the shoulder bone — upper arms missed.
  Fix: `J_Clavicle_L/R` moved to the FRONT of the clavicle lists.
- Pass-2 `neck` substring matched H_ helpers (`H_Neck_L_2`,
  `H_Neck_tw`), adding a duplicate neck aim on a twist helper.
  Fix: pass 2 skips bones starting with `h_`.
- Verified 19/19 on Cody, AJ, and Flair GLBs, all pass 1, pass 2
  adds 0. localFwd child-order verified ALL OK on Cody.

**Still owed:** in-game verification — stage the fixed HTMLs + a 2K
GLB in a headless browser and prove a 2K model drives instead of
holding bind pose. (The local headless route is blocked: the sandbox
proxy returns ERR_BLOCKED_BY_CLIENT for ALL Chromium traffic, even
example.com. The VM route works — the scale probe ran there. The
in-game check needs the VM route + a deploy that includes the fixed
HTMLs, which is a v3-deploy job, not this PR.)

### Also fixed in this PR (found by look-check)

**Hair colours.** `texture_glbs.py`'s `HAIR_COLOR` table had no
entries for the wave-3c wrestlers — any re-texture fell back to
near-black (0.08, 0.06, 0.05) and Flair came out dark-haired. Added
ric_flair (blond 0.82, 0.66, 0.38), aj_styles / the_miz (dark brown
0.12, 0.09, 0.07), karl_anderson (0.09, 0.07, 0.05) — values match
the shipped wave-3c GLBs. (The wave-3c lane's GLBs carry the right
colours but the table never had the entries — the fix makes the
re-texture reproducible.)

## What was investigated and NOT shipped

- **Pole retarget fix** (`_aimPole` + calibration): implemented,
  validated, REVERTED. Baseline static twist is small (0–5°) and
  renders show no visible defect at held poses; pole made Gore sweep
  jumps WORSE (13.8°→24.2°) and the right-arm twist exploded
  (41°→86–104°). The real `_aimLocal` defect is DYNAMIC snapping
  (roll snaps 90–180° in unit tests) — needs a temporal roll filter
  or proper IK, a different fix. Evidence in workdir
  (`retarget_replica_pole.cjs`, `replica_results_pole*.json`).
- **H_ helper drivers:** exact 2K fractions/RBF behavior can't be
  measured from the files in hand (0 playable 2K26 clips; whether
  clips carry H_ tracks is unknown). Documented as follow-up; the
  redistribution fix covers the skin-weight side.
- **M_Shoes anomaly:** N=3, sums 0.63–1.26, 76% on bone 0 `vector`.
  Open, NOT proven a defect — the converter renormalizes, so the
  exported GLBs are bind-correct. Noted, not fixed blind.

## Verification (this lane)

- Gate Stage A (A0–A7): AJ + Flair Clash PASS all checks; Cody/Punk
  pass A0+A1+A7 (untextured by design — A2 needs textures).
  Old AJ GLB FAILS A7 (12/19 unskinned) — the negative control.
- Posed renders (Cycles, 640×853): elbow90 full+close, twist90 close,
  old vs new, same pose, same script. AJ new: forearms flex forward
  90°, gloves attached, elbow crease smooth. AJ old: gloves floating
  detached, forearms wrong. Flair new: correct flex, blond hair,
  robe follows. Renders in `renders/ovn2_*`.
- FK validation: ZYX puts the head at 1.78 m / wrist within 2.3 cm
  of the mesh wrist; XYZ puts the head at 0.40 m / feet at −2.07 m.
- Scale probe (live v2, VM Playwright): brick live, ring rescaled
  (deck/mat/posts/ropes at 2K values), ref ×1.0811, crowd ×1.08,
  3000 fans. Two live coverage gaps CONFIRMED: cap balls floating at
  the old corners (±3.35, 2.21, ±2.35) and the skirt unscaled
  (7.1×0.5×5.1 overhanging the 5.96 m deck). See the scale section
  of `play/DEFECT_CATALOG.md`.
- Bind replica: 19/19 on three GLBs (see §4).

## Files in this PR

- `tools/mcd2glb/` (6 files — new on `muse/web-upgrade`, add it):
  `mcd.py` (pal-guard fix), `mcd2glb.py` (ZYX Euler + redistribution
  + duplicate-merge), `texture_glbs.py` (wave-3c hair colours),
  `verify_gate.py` (A7 skin-complete), `dds_load.py`,
  `render_fixed.py` (unchanged from #221, included for completeness).
- Engine: `BANNON_v150.html` + `BANNON_v150.src.html` (2K bone map +
  two bind fixes, identical edits in shared regions).
- Re-converted GLBs (canonical paths `assets/models/2k26/...`):
  Cody + CM Punk defaults, AJ Styles default, Ric Flair Clash robe.
- `renders/ovn2_*` (12 posed renders) + this diagnosis +
  `play/DEFECT_CATALOG.md` (updated with scale section + the three
  defects as catalog entries).
- `pose_deform.py`, `bind_replica.cjs`, `scale_probe.cjs`,
  `scale_probe_vm.cjs`, `render_old_vs_new.py` (tooling, workdir —
  land or keep in workdir per reviewer call; the diagnosis references
  them).

## Merge notes

- Overlaps PR #211 (same-path GLBs — whoever merges second rebases),
  #213/#215/#221 (converter lineage — this PR's `tools/mcd2glb/` is
  #221's version + the three fixes), #259 (gate A1 vs A7 overlap on
  the unskinned-mesh class). RENUMBERED AT MERGE: the skin-complete
  check was A5 in this lane's numbering, but web-upgrade's gate
  (via #213/integration) already has A5/A6 as the JBOY normals +
  torso checks — so it landed as A7, keeping both. #246 (wave 3g)
  has yet another A5/A6 (weight-sum percentages) — the gate numbering
  across lanes still needs one owner to unify it.
- The Euler fix INVALIDATES every 2K GLB in the repo for posing
  purposes (bind renders unaffected). A re-conversion wave for all
  2K GLBs is owed after this lands — mechanical, run the fixed
  converter over the catalog.
- `src/dist` drift: the committed pair on `muse/web-upgrade` was
  already desynced by 2,782 lines before this lane; this PR edits
  both files identically in the shared regions and does not change
  the drift.
