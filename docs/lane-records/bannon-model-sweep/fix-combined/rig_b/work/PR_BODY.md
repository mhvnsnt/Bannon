## sweep rig-b: reframe flipped-frame rigs + UV remap on 10 referee bases

**10/10 fixed, 0 unfixable.** Every file: flipped-frame rig reframed to canonical, IBMs recomputed from actual world bind, one-sided UV mis-map remapped, crush gates PASS→PASS, front+threeq idle renders eye-checked (normal standing referee, matching striped legs).

### Method correction — the brief's uniform PS-6 flip (Fix A) is WRONG for the full body

The brief specified F(x,y,z) = (−x, C−y, z) uniformly. Measured on referee_2_10: legs follow F, but **arms follow the mirror G (x preserved)** — F puts the left wrist 1380mm from its nearest mesh vertex, on the wrong side of the body. A Fix A render confirms it: torso/head/legs fixed, arms stretch sideways in long thin strands across the frame. Fix A still PASSES the brief's stated checks (J_Head y=1.776, IBM 0/175) — those checks cannot catch it; only the wrist-side check + the posed render do.

**Fix B (used for all 10):** restore the canonical skeleton from `referee_2_00/base.glb` (same M_Body point set, 0.00mm NN) — copy local rotation (+ translation for non-face joints) by joint name; face joints keep their own translation (faces genuinely differ). IBMs recomputed as inverse(world bind). 12 origin-anchored utility joints (J_Root, J_Dock, J_Cam*, J_FootIK, etc.) untouched. Renders perfect.

> ⚠️ **rig_a lane: do NOT apply the uniform PS-6 flip** — it ships broken arms. Use Fix B (canonical-reference restore) or equivalent per-limb handling.

### diag_flip.py MAT4 transpose bug (fixed in place)

`scan-gap193/diag_flip.py` read MAT4 accessors row-major; glTF MAT4 is column-major. The S2 report's "163/175 IBM failures" was an artifact — with the fix, flipped AND canonical files both show **0/175 IBM failures**. IBM consistency alone cannot distinguish a correct reframe from a broken one.

### Per-file results

| file | C | rot+transl copied | J_Head y | IBM fail | UV | gate C1/C2/C3 | eye-check |
|---|---|---|---|---|---|---|---|
| `referee_2_10` | 2.1741 | 134+1 | 0.398→1.776 | 0→0 | fixed (995 u, edge 0.0429→0.0528) | 0→0 | PASS |
| `referee_2_50` | 2.1741 | 134+1 | 0.398→1.776 | 0→0 | fixed_v2 (973 u, edge 0.0340→0.0528) | 0→0 | PASS |
| `referee_2_90_blocklogo2` | 2.1741 | 133+5 | 0.398→1.776 | 0→0 | fixed (993 u, edge 0.0429→0.0528) | 0→0 | PASS |
| `referee_40_2019` | 2.1741 | 133+1 | 0.398→1.776 | 0→0 | fixed (994 u, edge 0.0429→0.0528) | 0→0 | PASS |
| `referee_60_2019` | 2.1741 | 134+1 | 0.398→1.776 | 0→0 | fixed_v2 (972 u, edge 0.0340→0.0528) | 0→0 | PASS |
| `referee_10_ecw_oldschool_2` | 2.1741 | 133+5 | 0.398→1.776 | 0→0 | fixed_v2 (994 u, edge 0.0429→0.0528) | 0→0 | PASS |
| `referee_2_20` | 2.1741 | 133+1 | 0.398→1.776 | 0→0 | fixed (994 u, edge 0.0429→0.0528) | 0→0 | PASS |
| `referee_2_80_scratchlogo2` | 2.1741 | 134+5 | 0.398→1.776 | 0→0 | fixed_v2 (994 u, edge 0.0429→0.0528) | 0→0 | PASS |
| `referee_30_2019` | 2.1741 | 134+1 | 0.398→1.776 | 0→0 | fixed (995 u, edge 0.0429→0.0528) | 0→0 | PASS |
| `referee_70_2019` | 2.1741 | 133+1 | 0.398→1.776 | 0→0 | fixed (994 u, edge 0.0429→0.0528) | 0→0 | PASS |

- C derived per file from the J_Head pair (0.398 + 1.776 = 2.1741), verified on J_Neck (0.527 + 1.647 = 2.1741) in every file; hips y = 1.087 = C/2.
- UV: bad leg = L in all 10; mirror axis 0.65656 (dominant cluster 1.3131). 6 files fixed by the stock uv-lane tool; **4 needed `uv_fix_v2`** (stock refused): 2_50 + 60_2019 (global UV edge 0.55–0.61 from a single isolated false-positive stage-B remap, e.g. an elbow vertex — v2 reverts remaps with no remapped triangle-neighbour), 10_ecw + 2_80 (final sweep left 1–2 mirror-island verts — v2 closes them). All v2 files pass the stock gates unchanged (legs dStripe ≤ 0.004, global edge ≤ 0.0528 vs 0.054 limit).
- Dedupe: 8 unique geometries among the 10 (40_2019 = 2_20, 2_10 = 30_2019 by mesh+skin+skeleton hash); each file fixed independently.
- Touched per file: skeleton node rotations/translations + IBM accessor + bad-leg/straggler U values only. Mesh positions, weights, textures, and all other accessors byte-identical (audited per file).

### Verification

- Base: main @ `61a17460` (PR #575 merged during the lane; all 10 batch blobs re-verified unchanged on the new head before pushing).
- 3 commits, 10/10 blobs verified on origin via the compare API.
- Renders (before/after front+threeq per file, incl. Fix A vs Fix B proof for 2_10): `~/workspace/bannon-model-sweep/fix-combined/rig_b/renders/`
- Lane records: `~/workspace/bannon-model-sweep/fix-combined/rig_b/results.jsonl`

---

## Update — conformed to C-RIG-A's method (commit `c4dac9cf`)

Per the steer, the branch now carries rig_a's proven fix exactly, not rig_b's broader canonical-copy:

- **Rig:** first pass copied canonical locals for 133–134 joints per file. rig_a transplants exactly 19 J_* rotations (hips, clavicles, shoulders, legs, 8 finger joints, 2 thumbs) and leaves helpers/face joints untouched. The posed mesh is identical either way (leaf locals cancel in skinning — verified: merged renders are pixel-identical in content to the first pass), but conformance matters for per-character face/helper data (e.g. eye frames differ 120° and are per-character, not defect). Diff first-pass vs rig_a output was exactly 41 joints/file (eyes, J_Tongue1, 2 finger joints ≤0.21°, 36 H_* helpers) + 1–5 H_* helper translations — no transplant joint differed, no non-helper translation differed, accessor diff was IBM + TEXCOORD_0 only. Merged files = `rig_a/work/reframe.py` output + the rig_b UV accessor (`work/merge_riga.py`, asserted per file).
- **Verification (rig_a's own tools, all 10):** `diag_fixed.py` J_Head y=1.776, IBM 0/175 (worst 1.01e-07); `verify_fix.py` rest vs canonical worst 0.25mm, idle-pose FK worst 0.16mm, medians 0.00mm; gates PASS→PASS; after renders re-rendered from the merged files and eye-checked front+threeq.
- **UV:** kept the rig_b UV work (uv-lane tool + v2), but verified it against rig_a's three catches with `work/uv_check.py` instead of re-doing it — all 10 pass:

| file | leg brown L / R (expanded sel.) | waistband brown tris | seam-twin max |dv| | check |
|---|---|---|---|---|
| `2_10` | 0.0141 / 0.0131 | 0/154 | 0.0024 | PASS |
| `2_50` | 0.0165 / 0.0176 | 0/171 | 0.0024 | PASS |
| `2_90_blocklogo2` | 0.0120 / 0.0120 | 0/161 | 0.0024 | PASS |
| `40_2019` | 0.0110 / 0.0099 | 0/149 | 0.0024 | PASS |
| `60_2019` | 0.0088 / 0.0077 | 0/168 | 0.0024 | PASS |
| `10_ecw_oldschool_2` | 0.0076 / 0.0066 | 0/154 | 0.0024 | PASS |
| `2_20` | 0.0110 / 0.0099 | 0/149 | 0.0024 | PASS |
| `2_80_scratchlogo2` | 0.0065 / 0.0055 | 0/154 | 0.0024 | PASS |
| `30_2019` | 0.0141 / 0.0131 | 0/154 | 0.0024 | PASS |
| `70_2019` | 0.0077 / 0.0066 | 0/149 | 0.0024 | PASS |

- Leg brown fractions are equal L vs R on every file (0.0055–0.0176, both legs sampling the same stripes); waistband 0 brown triangles on 149–171 triangles/file; seam twins v-matched to 0.0024. No UV rework was needed: the uv-lane tool's stage-B mirror-island sweep had already caught the H_Hip-dominated thigh verts, and the waistband verts were on mirror clusters.
- 4 commits on the branch now; all 10 blobs re-verified on origin via the compare API after the conformance commit.
