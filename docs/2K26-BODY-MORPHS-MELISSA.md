# Melissa Kennedy — the Chyna build (2K26 body-morph decode + morph)

Mars's ruling, 2026-11-21 ~19:01: Chyna is her OWN character now.
Melissa Kennedy STAYS Stephanie — but with a Chyna-type build, done
through 2K26's own body morphing, figured out from the 2K files.

This doc records what 2K26's body-morph system turned out to be (the
`CASBodyAdjustments.jsfb` decode — verified, interpreted, and honestly
limited), how Melissa's new default model was built from it, and the
proof renders. Companion to `docs/2K26-BODY-MORPHS.md` (the PR #268
unlock + the 50/50 blend); the decode summary is also folded into that
doc's §2.

## 1. What CASBodyAdjustments.jsfb turned out to be

**Verified decode.** The file (`bakedfile01-CAS/CASBodyAdjustments.jsfb`,
223,224 bytes) is a FlatBuffer holding a vector of 8,850 records. Each
record has 5 fields, decoded by
`tools/body-morphs/decode_casbodyadjustments.py` (reproduces the saved
rows exactly; re-run 2026-11-21, same output):

| Field | Meaning (best read) | Values |
|---|---|---|
| f0 | body type id | 30 values: 15 male (0, 1, 10, 12, 22, 23, 27, 28, 32, 33, 34, 43, 51, 52, 53) + 15 female (10000, 10001, 10010, 10014, 10015, 10020, 10024, 10026, 10027, 10028, 10031, 10032, 10041, 10051, 10052) |
| f1 | morph type id | 59 values (male + female ranges, same numbering family as f0) |
| f2 | step index | 2..11 — 10 steps |
| f4 | weight multiplier | float, 0.2087..1.0 (312 distinct values; 1,233 of 8,850 rows ≠ 1.0) |
| f5 | adjustment flag | 0/1 — 1 on 3,005 rows; 1,215 of the 1,233 non-1.0 weights carry f5=1 |

**Structure.** The table is a clean grid: 885 (body type, morph type)
pairs × 10 steps = 8,850 rows, zero duplicate keys. It is
gender-segregated — male body types pair only with male morph types,
female only with female. Every pair has all 10 steps. The diagonal
pairs (e.g. (1,1), (10052,10052)) are all weights 1.0: a body type
needs no adjustment against its own morph.

**What it IS.** A weight-adjustment matrix: for a given body type
combined with a given morph type, how much of each morph step applies.
Most combinations apply at full strength (weight 1.0); the exceptions
scale steps down (e.g. body type 0 × morph 30 scales steps 2/4/5/6 to
0.6/0.8/0.4/0.5 — that morph is damped hard on that body).

**What it is NOT — said plainly.** It contains NO vertex data and NO
per-region geometry. It cannot, by itself, drive a chest-only or
arms-only slider: it says *how much* of a morph applies, never *what
shape* the morph is. The 10 steps (f2 = 2..11) are slider steps, not
body regions — they do not map onto the 12 `Body_Morph` regions.

## 2. Where the real per-region geometry lives (still unresolved)

The 12 regions (`Body_Morph/<Region>/<Region>_00000.jsfb` +
`_10000.jsfb`) are 112-byte FlatBuffer pointer files, each holding a
vector of **10 u64 asset hashes** — one per step, matching the 10 f2
steps. `assets/creation/body_morph_hashes.json` carries all 12 × 10
hashes (verified against the source bytes, e.g. Arms_00000's first hash
`0xa964d82c74c9944f`).

Those hashes point into 2K26's packed baked-file asset system. They do
**not** resolve to any file extracted on disk: `bakedfile02-CAS`
contains only 3 `.jsfb` files + `jtables`, and no hash→path index was
found in the extracted data. Resolving them needs the baked-file hash
index (or the game's runtime asset table) — that is the remaining
follow-up before true per-region sliders exist. `liveGeometry` stays
`false` in `assets/creation/wwe2k26-body-morphs.json`, now with the
corrected reason (hashes unresolved, not "file undecoded").

Related files, decoded alongside:

- `BodyTypeMatrixData.jsfb` (31,120 bytes, 39 records): body-type ids
  with a constant second field (4). The id family matches f0/f1.
- `BODY_TYPE.jsfb` (`jtables/`, 125 records, ids 1..10085): per-type
  records with a 20-element vector of descending u32 values (offsets,
  not yet interpreted) and small integer fields (60/64, 48/52, 36/40).
- `BodyMorphTypes.jsfb` (608 bytes, 13 records): each a 3-element
  vector `[0, 0, <u32 hash>]` — 12 non-zero hashes + a zero record.
  The 13th record vs 12 regions is unexplained; the hashes do not
  match the region-file hashes.
- `CASBodySetDefinitions.jsfb` (3,196 bytes, 2 records): small integer
  triples (167/224/186 and 155/203/165), meaning not established.

## 3. How Melissa's build was made (donor blend, weight tuned)

Because the decoded matrix carries weights but no geometry, the morph
itself uses the proven donor-blend technique from PR #268
(`tools/body-morphs/blend_bodies.py`, v3: outfit transfer + 2-pass
delta smoothing + 4 mm clearance) — with the weight tuned toward
Chyna's BUILD instead of the 50/50 midpoint:

- **Base:** Stephanie McMahon RAW 2002 (JOEMASHUPS 2K26 mod,
  `stephanie_mcmahon_raw_2002.glb`, M_Body, 12,699 verts).
- **Donor:** Chyna default (JOEMASHUPS 2K26 mod, `chyna_default.glb`,
  M_Tights, 12,699 verts — same topology, mean distance 5.4 mm).
- **Weight: 0.7.** 70% of the way from Stephanie's body to Chyna's:
  broader shoulders, thicker upper arms and torso, thicker thighs —
  Chyna's frame, Stephanie's identity (face, hair, outfit, height all
  stay Stephanie's; the head group is excluded from the morph, same as
  the 50/50). 0.5 read as "both women"; 1.0 is the full Chyna body
  and strains Stephanie's outfit at the waist/hips. 0.7 is the build
  without the strain.
- **Output:** `assets/models/2k26/melissa_kennedy/melissa_kennedy_chyna_build.glb`
  — `Body_Chyna` morph target on M_Body + the 6 body-worn meshes
  (outfit, kneepads, elbow pads ×2, shoes, nails), default weight 0.7.
  The 50/50 blend GLB is untouched and stays as an attire option.
- **Rig check:** skins, nodes, and animations are identical to the
  base GLB (398 joints, 15 skinned nodes, all morph-target accessor
  counts match their POSITION counts). The morph adds targets only;
  it does not touch the skeleton or the skinning.

The full 0.0–1.0 slider still works in-engine (the GLB carries the
whole target); 0.7 is the shipped default, enforced by the
`melissa_kennedy_chyna_build` preset in the `BANNON_BODY_MORPHS`
brick (v1.1.0).

## 4. Render log (look-checked, textured only)

Blender 4.0.2, Cycles CPU, 32 samples, 768×1024, straight front +
straight side, FIXED camera (framing computed once from the 0.7 model,
feet-aligned, so the three figures are at true relative scale — the
#268 renderer re-framed per render, which hides width changes).
Script: `tools/body-morphs/render_chyna_build.py`.

Render-side quirk, fixed here: Blender's glTF importer adds a stray
~1 m `Icosphere` object that is NOT in the GLB (15 meshes in the file,
16 objects in the scene). It is invisible in the render, but its
bounds pollute any auto-framing — the #268 renders carry the same
loose framing for this reason. The script excludes it by name prefix
(`Icosphere`, `Icosphere.001`, … — on the second import in one session
Blender renames it, so an exact-match check silently stops working
after the first frame).

| Render | Verdict |
|---|---|
| `melissa_chyna_build_front.png` (Stephanie 0.0 / Melissa 0.7 / Chyna, front) | PASS — the 0.7 reads as Stephanie with a Chyna-type build: visibly broader shoulders, thicker arms and thighs than 0.0, Stephanie's face + hair + outfit. Clearly short of Chyna's full frame |
| `melissa_chyna_build_side.png` (same three, side) | PASS — thicker chest/torso depth and thigh at 0.7, Stephanie's profile kept, still short of Chyna |
| `melissa_chyna_build_050_vs_070.png` (50/50 vs 0.7, front) | PASS — 0.7 is visibly broader/thicker than the 50/50 on shoulders, arms, and thighs; not the same render |
| `melissa_chyna_build_070_front.png` / `_070_side.png` (solo 0.7) | PASS — outfit whole, no breakthrough, no speckles, no pinholes at 0.7 |

Known limits (same family as the 50/50 blend): some body triangles
flip at high weights (295 at 0.5, 602 at 1.0 — all on the legs, hidden
under the outfit and boots; 0.7 sits between); the morph moves the
body only — height, face, and voice stay Stephanie's.

## 5. Wiring

- `MELISSA_KENNEDY` default (this branch): `CHAR_MODEL_DEFAULTS` in
  `BANNON_v150.html` / `BANNON_v150.src.html` + `default_model` in
  `src/data/model_sources.json` now point at the chyna-build GLB.
  Attires: ring1 = Chyna Build (new default), ring2 = the 50/50 blend
  (kept as an option), entrance1 = hairswap (unchanged, still built on
  the 50/50 blend).
- Brick preset: `melissa_kennedy_chyna_build` → `Body_Chyna` @ 0.7
  (`tools/bricks-2k26/BANNON_BODY_MORPHS.html` v1.1.0, appended
  byte-identically to both engine files; brick unit test extended:
  9 checks, all pass).
- The `STEPHANIE_MCMAHON` follow-up on PR #262's branch is documented
  in `docs/2k26-body-morphs/WIRING_NOTE.md` — that branch is owned by
  another lane; this PR does not touch it.

## 6. Files

- `assets/models/2k26/melissa_kennedy/melissa_kennedy_chyna_build.glb`
- `assets/creation/casbodyadjustments_rows.json` (8,850 decoded rows)
- `assets/creation/body_morph_hashes.json` (12 regions × 10 hashes)
- `assets/creation/wwe2k26-body-morphs.json` (new preset + corrected
  regions note)
- `docs/2K26-BODY-MORPHS-MELISSA.md` (this file)
- `docs/2K26-BODY-MORPHS.md` (§2/§7 updated, render log extended)
- `docs/2k26-body-morphs/WIRING_NOTE.md`
- `docs/2k26-body-morphs/renders/melissa_chyna_build_*.png` (5 renders)
- `tools/bricks-2k26/BANNON_BODY_MORPHS.html` (v1.1.0)
- `tools/body-morphs/test_brick.cjs` (9 checks)
- `tools/body-morphs/render_chyna_build.py`
- `tools/body-morphs/decode_casbodyadjustments.py`

## 7. Reproduce

```bash
# Decode (reads the 2K26 file, writes the rows JSON)
python3 tools/body-morphs/decode_casbodyadjustments.py \
  bakedfile01-CAS/CASBodyAdjustments.jsfb \
  assets/creation/casbodyadjustments_rows.json

# Blend at 0.7 (base + donor + mesh names + out)
python3 tools/body-morphs/blend_bodies.py \
  stephanie_mcmahon_raw_2002.glb chyna_default.glb \
  M_Body M_Tights melissa_kennedy_chyna_build.glb \
  --target-name Body_Chyna --weight 0.7

# Renders (Blender 4.0.2 + the two env fixes from AGENTS.md)
blender -b --python tools/body-morphs/render_chyna_build.py

# Brick test
node tools/body-morphs/test_brick.cjs
```
