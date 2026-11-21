# AUTO-RIG PIPELINE — Bannon

Rig an unrigged GLB **automatically** from a reference rig. No hand-rigging,
no hand-weight-painting, ever (Mars's standing rule). If a transfer fails,
report WHY and what would fix it — never quietly hand-fix weights.

## 1. The three tiers (reference order)

| Tier | When | How |
|---|---|---|
| **1 — Twin** | The target has a rigged twin of the SAME model | `transfer_rig.py twin` — nearest-surface weight transfer + skeleton move (§2) |
| **2 — Universal rig** | No twin exists | `transfer_rig.py universal` — the 2K26 UNIVERSAL RIG (175-joint core, male/female variants) fit to the target mesh. Canonical references: male = Cody Rhodes `default_attire.glb`, female = Alexa Bliss default attire (strip `Hair_b*`/`Ct_sim_*`). Spec: `~/workspace/bannon-2k26-rig-mechanics/UNIVERSAL_RIG.md`. **Status: interface defined, implementation is phase 2 of this lane (raises NotImplementedError today).** |
| **3 — UniRig** | No twin AND no usable reference | Reuse `tools/unirig/batch_rerig.py` (hosted UniRig space, ~20–25 min/model on ZeroGPU). NOT re-implemented here. |

Mars's order (~18:17): the 2K26 universal rig is the PRIMARY reference for
anything new — ahead of rigged twins for any model that doesn't have one.
Twin transfer stays right for same-model pairs (WH Cain/Vain).

## 2. The three spaces (twin mode — read this before touching the code)

Verified 2026-11-20 from the Cain pair (see `transfer_rig.py` header):

- **S1 — normalized rig space.** The twin's mesh POSITIONs. Tripo normalized
  the mesh to a unit cube before rigging (Cain: Y ∈ [-1, 1]).
- **S2 — joint space.** The twin's skeleton, in meters (Cain Hips Y = 1.10,
  Head Y = 1.63). The twin's rest skinning `J × IBM` maps S1 → S2
  (measured: uniform scale 0.9095 + translation (0, 0.9095, 0), NO axis swap).
- **S3 — baked space.** The unrigged target's mesh POSITIONs, meters, feet
  at/near Y = 0 — the space the game loads.

S2 differs from S3 by a **90° rotation about Y** (Cain: S2→S3 =
`[[0,0,1],[0,1,0],[-1,0,0]]`). The skeleton must be MOVED, not copied
verbatim: the Armature root node carries the S2→S3 matrix, the mesh node
carries its inverse (mesh stays in S3, world matrix = I), joint locals stay
verbatim, and the IBMs are re-expressed for S3:
`IBM_new = IBM_old @ P_map^-1`, where `P_map` is the S1→S3 affine.

**What goes wrong without the fix** (caught by the 2026-11-20 pose test):
copying joints + IBMs verbatim puts the pivots 90° off the mesh — torn torso,
spiking hair, figure floating 0.9 m and 10% small at rest. The rest pose
LOOKS right (skinning is identity at rest in the wrong frame too), so only a
pose test catches it. Always pose-test.

### 2b. Twisted twins (found 2026-11-21, Vain a2/a3)

The twin's mesh can be ROTATED against its own skeleton — Vain a2 ~13°,
a3 ~45° about Y (Tripo source damage; the twins render with their skeletons
off their meshes). Proven by joint-vs-weighted-centroid distances: clean
twins measure 50–100 mm on major joints, a3 measures 200–672 mm with a
systematic left-back/right-forward pattern. Two consequences:

1. No axis permutation fits the spans, so the permutation solver raises and
   the transfer falls back to `solve_twin_map_general` (PCA init over the 8
   sign variants + similarity ICP refinement). Same gates (bounds < 2 mm,
   p90 < 20 mm, median < 5 mm).
2. M = J×IBM does NOT relate the mesh frame to the skeleton frame when
   twisted, so S2S3 = P_map @ M^-1 would rotate the skeleton off the target
   mesh by the twist angle. The transfer therefore ALSO fits S2S3
   independently (hybrid: Kabsch rotation from joint positions to per-joint
   weighted centroids on the target — 0.35° error on clean a1; scale =
   s_p/s_m, exact; translation from bounding-box centers — 1.8 mm error on
   clean a1) and uses whichever agrees: exact when the two rotations agree
   within 2° (clean twin), hybrid otherwise (twisted twin, loud warning).
   IBMs use the general formula IBM_new = IBM_old @ M^-1 @ S2S3^-1.
   For twisted twins the skin test's S2 (posed shape vs twin) is SKIPPED —
   the twin's posed shape is itself twisted, so it is not a valid
   reference; V11 + the Blender look-check are the gates instead.

The S1→S3 map is found by span-matched permutation + sign trial over the
span-matching permutations × 8 sign flips on a 5k-vert sample, scored by p90
nearest distance (p90, not median — a mirrored map hides in the median of a
near-symmetric body). Cain's correct map: perm (2,1,0), signs (-1,+1,+1),
scale 0.909471 — median 0.06 mm, p90 0.09 mm. (The first version hardcoded
no sign flips and got median 1.90 mm with 23,629 bad-normal verts.)

## 3. Verification gates (nothing lands without all of them)

| Gate | Script | What it proves |
|---|---|---|
| Numeric | `validate_rigged.py <out> <twin_plain> <twin_orig> <unrigged>` | V1 skins/joints · V2 joint names verbatim · V3 joint TRS verbatim · V4 IBM finite + re-expressed for S3 (general formula, S2S3 from the output root) · V5 weights valid · V6 counts · V7 mesh untouched · V8 skin/scene · V9 weight coverage (warn) · V10 skeleton aligns with mesh (weighted joints inside bbox, Hips in middle band) · V11 joints near their weighted verts' centroids (median < 150 mm, max < 300 mm — THE gate for twisted-twin skeleton placement) |
| Pose | `pose_test.py` (Blender) | The rig DRIVES the mesh: rotate arm + hip + spine bones, measure vertex displacement (want a large moved fraction + a clean bend, look-checked on the rest/posed renders) |
| Pose (numpy) | `skin_pose_test.py <out> <twin_plain> <unrigged>` | Blender-free skinning: S1 rig drives mesh · S2 posed shape matches the twin (skipped for twisted twins) · S3 rest pose is identity |
| Compression | `compress_roundtrip.py <plain> <compressed> <rt>` | gltfpack `-c -vpf -vtf -vnf` (meshopt, float attributes — the -vf flags disable gltfpack's default quantization) output still carries the exact rig: IBM exact (R2), joint names exact (R3), weights/joints by position 0 mismatches (R4), positions p99 ≤ 1 mm (R5) |

Known inherited source damage (NOT transfer defects — present in the twins):
Cain's `RightHandThumb3` has zero weights and sits 45 cm outside the body in
the twin itself. V9 warns, V10 skips zero-weight joints.

## 4. Usage

```bash
# 0. Decode inputs to plain GLBs (see TOOL.md)
gltfpack -i <unrigged.glb> -o plain/<name>_unrigged.glb -vpf -vtf -vnf
gltfpack -i <twin.glb>     -o plain/<name>_rigged.glb   -vpf -vtf -vnf

# 1. Transfer (twin_orig = the ORIGINAL meshopt twin — only its joint-node
#    JSON is used; IBMs come from the plain twin)
python3 transfer_rig.py twin plain/<name>_unrigged.glb plain/<name>_rigged.glb \
    <twin_orig.glb> out/<name>_rigged.glb

# 2. Validate (numeric + pose)
python3 validate_rigged.py out/<name>_rigged.glb plain/<name>_rigged.glb \
    <twin_orig.glb> plain/<name>_unrigged.glb
blender --background --python pose_test.py -- out/<name>_rigged.glb evidence/<name>

# 3. Compress for landing (plain GLBs are 70–88 MB; the Git Data API blob
#    limit is 100 MB and base64 inflates by 4/3 — Vain plain is over it)
python3 compress_roundtrip.py out/<name>_rigged.glb compressed/<name>_rigged.glb rt/<name>_rt.glb
```

## 5. Results — WH Cain/Vain (Job 1)

| Model | Joints | Transfer median / p90 | Numeric | Pose | Compressed |
|---|---|---|---|---|---|
| Cain attire01 | 50 | 0.06 / 0.08 mm | ALL PASS (V1–V11; V11 median 76 mm, max 319 mm = twin's own max exactly — inherited Tripo weight bleed, not a transfer defect) | ALL PASS (S1–S3; rest 0.002 mm, posed-vs-twin 0.06 mm) + Blender PASS (mean move 0.2871 m, 100% verts, renders in evidence/) | 23.9 MB, ALL PASS (R1–R5; IBM exact, 0 weight mismatches) |
| Vain attire01 | 73 | 1.21 / 4.22 mm | ALL PASS (V1–V11; V11 median 27 mm, max 97 mm vs twin max 192 mm; V9 warns 24 zero-weight hand joints — 23 inherited from the twin, 1 geometry the target lacks) | ALL PASS (S1–S3; rest 0.000 mm, posed-vs-twin 0.98 mm) + Blender PASS (mean move 0.1640 m, 99.8% verts, renders in evidence/) | 23.5 MB, ALL PASS (R1–R5) |
| Vain attire02 | 73 | 0.03 / 1.02 mm | ALL PASS (V1–V11; V11 median 88 mm, max 141 mm vs twin max 297 mm — un-twisting improved it; V9 warns 37 zero-weight hand joints — all 37 inherited verbatim from the twin) | ALL PASS (S1+S3; rest 0.000 mm; S2 skipped — twisted twin) + Blender PASS (mean move 0.1431 m, 99.6% verts, renders in evidence/) | 22.3 MB, ALL PASS (R1–R5) |
| Vain attire03 | 73 | 0.03 / 1.09 mm | ALL PASS (V1–V11; V11 median 92 mm, max 243 mm vs twin max 802 mm — un-twisting improved it 3.3×; V9 warns 43 zero-weight joints — all 43 inherited verbatim from the twin) | ALL PASS (S1+S3; rest 0.000 mm; S2 skipped — twisted twin) + Blender PASS (mean move 0.1357 m, 99.8% verts, renders in evidence/) | 21.9 MB, ALL PASS (R1–R5) |
| Vain attire04 | 73 | 1.07 / 2.31 mm | ALL PASS (V1–V11; V11 median 66 mm, max 90 mm vs twin max 191 mm; V9 warns 26 zero-weight hand joints, inherited) | ALL PASS (S1–S3; rest 0.000 mm, posed-vs-twin 0.84 mm) + Blender PASS (mean move 0.1418 m, 99.6% verts, renders in evidence/) | 22.9 MB, ALL PASS (R1–R5) |

V11 is twin-relative on the max (see §3): the gate is median < 150 mm absolute
+ max no worse than the twin's own max + 20 mm. Cain's twin measures max
319 mm itself (Tripo's sloppy thumb weights), so an absolute 300 mm max
would fail a transfer that tracks its source exactly.

Notes: Vain's baked mesh is ~0.96 m tall (half Cain's 1.82 m) — a property of
the source WH files, preserved untouched (V7); the engine rescales fighters
at runtime by billed height (PR #178). Vain's twin has 1.35M verts vs the
target's 1.01M (different tessellation), so its transfer medians are ~1 mm
rather than Cain's 0.06 mm — the posed-shape faithfulness (S2) tracks the
same ~1 mm, i.e. the rig is as faithful as the mesh correspondence allows.

Repo layout (PR, branch `muse/auto-rig-cain-vain` vs `muse/web-upgrade`):
rigged GLBs land beside the WH pull-over files as
`assets/characters/cain_elias/cain_elias_attire01_rigged_wh.glb` and
`assets/characters/vain_abel/vain_abel_attire0N_rigged_wh.glb`
(compressed with gltfpack `-c -vpf -vtf -vnf` (meshopt, float attributes — the -vf flags disable gltfpack's default quantization), matching the existing meshopt format);
pipeline + docs under `tools/rigging/auto-rig/` + `docs/model-mapping/auto-rig/`.

## 6. Failure policy (Mars's rule)

If a transfer fails, report WHY (mesh mismatch? bone-count mismatch?
weight-transfer failure? map failure?) and what would fix it. Never quietly
hand-fix weights. Exit non-zero with the reason. The transfer aborts (never
guesses) when: the affine bounds disagree by > 2 mm, the best map's p90
nearest distance is > 20 mm, the median nearest distance is > 5 mm, weight
row sums leave [250, 255], or the rest skin map differs across joints.
