# Donor-Blend Bake Pipeline (PS-4b)

Plain-words version first: the Melissa build proved you can take one
wrestler's body and bake it onto another wrestler as a slider — Stephanie's
body with a Chyna slider on it, outfit and all. That was a one-off build.
This pipeline turns it into a repeatable BAKE STEP: give it any two models
that share a body, and it bakes the donor's body onto the base as a
`Body_<Donor>` morph target. No hand-built geometry, no invented shapes —
the delta between two real bodies IS the morph.

This is a BUILD-TIME tool. It writes GLBs + JSON reports. It does not
touch runtime code (`BANNON_CUSTOMIZE.html`, `BANNON_BODY_MORPHS.html`).

## 0. What it builds from (don't re-derive)

- **The Melissa proof** — `docs/2K26-BODY-MORPHS.md` §4 + the blend GLB
  (`assets/models/2k26/melissa_kennedy/melissa_kennedy_blend.glb`):
  Stephanie↔Chyna, 12,699 shared verts, 5.4 mm mean. The recipe below is
  that build, generalized.
- **The outfit-transfer recipe** — `tools/body-morphs/blend_bodies.py`
  (v3: transfer + smoothing + clearance). `bake_donor_blend.py` IMPORTS
  that module's functions; the recipe is reused, not copied.
- **PS-1's region inventory** — `bannon-working-game/part-swap/ps1-decode/`
  (`casbodyadjustments_groups.json`: 885 groups × 10 channel weights;
  `region_hashes.json`: 120 region hashes, 0/144 resolved). The bake does
  NOT use the region inventory directly: donor blends are whole-body
  (donor-driven), not per-region. The inventory matters for PS-4
  (per-region live sliders), which is a separate lane. **No
  channel→region-name mapping is assumed anywhere in this pipeline** —
  PS-1's 10-channels-vs-12-regions mapping is an open hypothesis (10 leaf
  regions), not a file-stated fact.
- **The donor pool** — the 59 already-DONE universal-rig GLBs (tilt-fix
  44 + Locomotive 7 + Sting 7 + Vader 1) + merged-wave GLBs as their PRs
  land. The 4 static GLBs / 23 donor entries are EXCLUDED (they crash
  three r128's GLTFLoader; W7 owns the fix).

## 1. The recipe

```
check  ->  bake  ->  render-proof  ->  land
```

### 1.1 `check` — shared topology, or refuse

`bake_donor_blend.py check <base.glb> <donor.glb>` auto-detects the body
mesh pair (tries `M_Body`/`M_Tights` combinations in order) and measures:

| Stat | What it means |
|---|---|
| Vertex counts | Must be EQUAL — same vertex = same body point. |
| Per-vertex distance (mean / median / max / p95) | Correspondence gates: mean < 100 mm, median < 50 mm (the Melissa thresholds). |
| UVs identical | Same UV layout = same unwrapping = same body. |
| Shared triangles | Same triangulation family (Melissa: 84.8%). |

If the counts differ, or the gates fail, the check reports `ok: false`
with the reason — and `bake` REFUSES. There is no fallback that invents
correspondence (see §4).

### 1.2 `bake` — the target + the transfer

`bake_donor_blend.py bake <base.glb> <donor.glb> <out.glb>
--target-name Body_<Donor> --weight 0.5`

1. **Body target** — POSITION delta (donor − base) + NORMAL delta from
   the donor's STORED normals (computing normals from triangles mixes
   authored smooth normals with face-averaged ones and inflates the
   delta). 2 Laplacian smoothing passes over the mesh graph take out
   triangulation-mismatch spikes.
2. **Outfit transfer** — the body delta is transferred to every other
   body-worn mesh by nearest-body-vertex lookup with a distance falloff
   (full within 50 mm, fading to zero at 300 mm), PLUS a 4 mm clearance
   push along the body normal so the fabric sits outside the grown skin.
   Head-group meshes (head, hair, eyes, teeth, tongue, eyelashes, …) are
   EXCLUDED — the face stays the base model's. Nails get no clearance
   (they sit glued on the fingertips).
3. **Append-aware targets** — unlike `blend_bodies.py` (which overwrites
   `mesh['weights']` with `[weight]`, correct only for a first target),
   this script APPENDS: the weights list and `targetNames` grow with the
   target list, so a second donor blend can land on an already-blended
   GLB. Baking a target name that already exists on a mesh is REFUSED.
4. **Report** — a JSON report per blend: topology stats, per-mesh
   transfer stats, flipped-triangle counts on the body at weights 0.5
   and 1.0, output size. `--bake-static` also writes a static bake at
   `--weight` (verified exact: `base + w·delta`, max error 0.00e+00).

### 1.3 `batch` — many pairs, one run

`bake_donor_blend.py batch <pairs.json> --out-dir <dir> --report
summary.json` — pairs file is a JSON list of
`{base, donor, out, target_name, weight, smooth, clearance_mm,
bake_static, base_mesh, donor_mesh}`. Refusals are recorded per pair in
the summary (exit code 1 if any pair refused); successful bakes still
land.

### 1.4 Environment

System Python on this VM has NumPy 2.5.5 against SciPy 1.11.4, which are
binary-incompatible (`numpy.dtype size changed` on `import scipy`) —
`blend_bodies.py` cannot import there. Run the bake in a venv:

```bash
python3 -m venv .venv
.venv/bin/pip install "numpy==1.26.4" "scipy==1.11.4"
.venv/bin/python tools/body-morphs/bake_donor_blend.py bake ...
```

## 2. Proven blends

### 2.1 Melissa Kennedy (the original — `Body_Chyna` on Stephanie)

Base Stephanie McMahon 2002 (JOEMASHUPS 2K26), donor Chyna default
(JOEMASHUPS 2K26). 12,699 verts, mean 5.4 mm / median 1.9 mm / max
51.9 mm, UVs 95.8% identical, 84.8% shared triangles. Target on 7
meshes (body + outfit + pads + shoes + nails). Flips: 1.3% @ 0.5,
2.6% @ 1.0 (legs, hidden under outfit/boots). Full write-up:
`docs/2K26-BODY-MORPHS.md` §4/§6.

### 2.2 Sting havoc89 + Tensai 2012 (PS-4b proof — `Body_Tensai`)

Base `assets/models/2k26/sting/sting_havoc89.glb` (DONE pool, PR #315),
donor `assets/models/2k26/locomotive/locomotive_tensai_2012.glb` (DONE
pool, PR #302). Output:
`assets/models/2k26/sting/sting_havoc89_tensai_blend.glb`
(proof artifact — NOT wired as an attire; wiring is the coordinator's
call).

| Stat | Value |
|---|---|
| Body mesh pair | M_Body ↔ M_Body (auto-detected) |
| Verts | 12,755 each |
| Correspondence | mean 26.2 mm / median 30.0 mm / max 109.4 mm / p95 60.1 mm; 90.9% of verts < 50 mm |
| UVs identical | 92.4% |
| Shared triangles | 80.4% (23,166 tris) |
| Heights | 1.977 m (Sting) vs 1.975 m (Tensai) — the delta is BULK, not height |
| Target on | 6 meshes: M_Body, M_Jacket, M_R_A_Acce, M_Shoes, M_Tights, M_U_Acce |
| Excluded (head group) | M_Head, M_Hair, M_EYE, M_Teeth, M_Tongue, M_MouthBag, M_Head_Caruncle, M_transB_eyeshadow, M_transB_eyelash |
| Smoothing | 2 passes; peak component delta 108.0 mm → 69.0 mm smoothed (the 109.4 mm vector-norm max is a single foot vertex, smoothed out) |
| Flips | 4/23,166 @ 0.5 (0.017%), 67/23,166 @ 1.0 (0.29%) |
| Static bake | exact (max error 0.00e+00 on all checked meshes) |
| Output size | 4,938,776 bytes |

Renders (`docs/2k26-donor-blend-bake/renders/`, Blender Cycles, 32
samples, 768×1024, 3/4 front; posed = elbow 90° + knee 90°, the
`render_sting.py` pose; posed2 adds shoulder 45° + spine 20°, the
`pose_universal.py` set): bind 0.0 / 0.5 / 1.0, posed 0.0 / 1.0,
posed2 0.0 / 1.0, body-only 0.5, baked-static 0.5. All 9 eye-checked —
see the render log in §3.

**Why this pair:** same-person era pairs in the DONE pool are USELESS as
blends — Locomotive albert_1999/2000/kanetaru (12,725 verts) and Sting
havoc89/havoc93/poster (12,755 verts) have IDENTICAL bodies (0.0 mm
delta). The cross-person Tensai↔Sting pair is the first DONE-pool pair
found with shared topology AND a real body difference.

### 2.3 Pairs that REFUSE (documented, not failures)

- **Sting havoc89 vs Locomotive albert_1999:** 12,755 vs 12,725 verts —
  different male base bodies (2K26 in-game vs an older base). Refused
  with the counts in the report.
- **Sting havoc89 vs Locomotive giant_bernard:** no `M_Body`/`M_Tights`
  in the donor at all (2K19 `.pac` source, `subNN_yCS_*` naming) —
  refused; different topology family.
- **Lita vs Tensai:** 12,699 (female) vs 12,755 (male) — refused.
  Female and male 2K26 bodies are different base meshes.

## 3. Render log (look-checked, textured only)

| Render | Verdict |
|---|---|
| `sting_tensai_000_bind.png` (weight 0.0 = pure Sting) | PASS — clean baseline, Sting havoc89 as shipped |
| `sting_tensai_050_bind.png` (weight 0.5 = the blend) | PASS — visibly broader chest/shoulders/arms than Sting, Sting's face + jacket + tights intact, no breakthrough |
| `sting_tensai_100_bind.png` (weight 1.0 = full Tensai body) | PASS — outfit holds across the whole slider; no breakthrough, no speckles, face unchanged |
| `sting_tensai_000_posed.png` (0.0, elbow + knee bent) | PASS — pose baseline clean (fringe artifact noted below) |
| `sting_tensai_100_posed.png` (1.0, elbow + knee bent) | PASS — morphed body + outfit hold under pose; no new defects vs the 0.0 posed render |
| `sting_tensai_000_posed2.png` (0.0, + shoulder + spine twist) | PASS — twist/shoulder baseline clean |
| `sting_tensai_100_posed2.png` (1.0, + shoulder + spine twist) | PASS — jacket holds over the bigger chest under the twist; no tears at chest/shoulder |
| `sting_tensai_050_bodyonly.png` (0.5, outfit hidden) | PASS — the bare morphed body is clean and smooth (the wrist tape + briefs are paint on the body texture, not geometry) |
| `sting_tensai_baked50.png` (static bake at 0.5) | PASS — identical to the 0.5 morph render (math verified exact: max error 0.00e+00) |

Disclosed (pre-existing, NOT a morph defect): under the naive poses the
jacket fringe sticks out behind the left shoulder instead of hanging —
identical at weight 0.0 and 1.0. It is the source skinning under the
Y-down naive pose (documented in `pose_universal.py`'s frame note), not
something the blend introduces. The posed check is comparative by
design: 0.0 vs 1.0 under the identical pose, and they match.

## 4. Limits (measured, not guessed)

- **Shared topology is REQUIRED.** The bake refuses on any mismatch
  (different counts, failed correspondence gates, missing body mesh).
  There is no nearest-surface / re-topology fallback in this step — that
  is follow-up work, not a silent degradation. What to do with a
  mismatched pair: find a donor from the same base-body family
  (2K26 male in-game 12,755, 2K26 female in-game 12,699, and the other
  families the audit finds), or re-topologize — out of scope here.
- **Same-person era pairs usually have ZERO delta.** The era attires of
  one wrestler share one body mesh byte-for-byte. A blend needs two
  DIFFERENT bodies on one topology.
- **The 1.0 end is the extreme.** The base's outfit was never made for
  the full donor body. The Sting blend holds at 1.0 (0.29% flips); the
  Melissa blend shows small pinholes at the waist/hips at 1.0. The
  shipped default (0.5) is the safe end.
- **Body only.** Height, face, and voice stay the base's. The blend
  moves vertices; it does not rescale the skeleton. (Sting↔Tensai are
  the same height, so this doesn't bite here; a donor of a different
  height would stretch the skin away from the joints at high weights —
  check heights before baking, and treat a big height gap as a warning
  sign, not a gate.)
- **Head group never follows.** The face/hair stay the base model's by
  design. A full donor read needs a head swap, not a body morph.
- **Clearance applies even with a zero-delta donor.** The 4 mm push is
  not scaled by the delta magnitude, so baking an identical-body donor
  still pushes garments out 4 mm at weight 1.0. Harmless, but don't be
  surprised by it.
- **Smoothing costs the extreme.** The 1.0 end reaches ~80–90% of the
  raw donor difference at the most extreme vertices (Melissa: peak
  39.6 mm vs 50.0 mm raw).
- **Flipped triangles are a report signal, not a gate.** Small counts
  (sub-1%) on covered areas are invisible; check the renders, not just
  the number.
- **No region awareness.** A donor blend is whole-body. Per-region
  sliders (chest-only, arms-only) need PS-1's decode to land geometry
  (PS-4's job) — the bake step does not invent region splits, and it
  does not assume any channel→region-name mapping.

## 5. Wiring a baked blend into the game (NOT this lane)

A baked GLB is inert until the runtime knows about it. The wiring is
one preset entry in `assets/creation/wwe2k26-body-morphs.json`
(`Body_<Donor>` preset weight, matched by model URL — the Melissa
pattern in `BANNON_BODY_MORPHS.html`), plus the usual model wiring if
the blend becomes an attire. That wiring belongs to the coordinator /
the central wiring lane, not the bake step — this lane lands the blend
GLB as a proof artifact, unwired.

## 6. Files

- `tools/body-morphs/bake_donor_blend.py` — the bake pipeline
  (check / bake / batch). Imports `blend_bodies.py`.
- `tools/body-morphs/render_ps4b.py` — the proof render script
  (Blender; bind + posed at 0.0 / 0.5 / 1.0).
- `docs/2K26-DONOR-BLEND-BAKE.md` — this file.
- `assets/models/2k26/sting/sting_havoc89_tensai_blend.glb` — the
  PS-4b proof blend (Body_Tensai @ 0.5, 6 meshes).
- `docs/2k26-donor-blend-bake/renders/*.png` — the proof renders.
- `docs/2k26-donor-blend-bake/sting_tensai_bake_report.json` — the
  machine-readable bake report for the proof blend.

## 7. Reproduce

```bash
# Environment (system numpy/scipy are binary-incompatible — use a venv)
python3 -m venv .venv
.venv/bin/pip install "numpy==1.26.4" "scipy==1.11.4"

# Check a pair (no output GLB)
.venv/bin/python tools/body-morphs/bake_donor_blend.py check \
  assets/models/2k26/sting/sting_havoc89.glb \
  assets/models/2k26/locomotive/locomotive_tensai_2012.glb

# Bake the proof blend
.venv/bin/python tools/body-morphs/bake_donor_blend.py bake \
  assets/models/2k26/sting/sting_havoc89.glb \
  assets/models/2k26/locomotive/locomotive_tensai_2012.glb \
  assets/models/2k26/sting/sting_havoc89_tensai_blend.glb \
  --target-name Body_Tensai --weight 0.5 \
  --bake-static /tmp/sting_havoc89_tensai_baked50.glb \
  --report docs/2k26-donor-blend-bake/sting_tensai_bake_report.json

# Batch
.venv/bin/python tools/body-morphs/bake_donor_blend.py batch pairs.json \
  --out-dir out/ --report out/summary.json

# Renders (Blender 4.0.2 + the two env fixes from AGENTS.md; Ubuntu's
# Blender has no OpenImageDenoiser, so the script renders with denoising
# off. GLB paths come from env vars when the script runs from the repo.)
PS4B_MORPH_GLB=assets/models/2k26/sting/sting_havoc89_tensai_blend.glb \
  blender -b --python tools/body-morphs/render_ps4b.py
```
