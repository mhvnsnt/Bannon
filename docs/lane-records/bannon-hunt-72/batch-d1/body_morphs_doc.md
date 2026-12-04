# 2K26 Body Morphs — the unlock + Melissa Kennedy + full edit

Plain-words version first: in WWE 2K you can only reshape the body of a
superstar you create yourself. The real wrestlers' models are locked — you
cannot change their bodies at all. Somebody in the modding community figured
out how to put those body-shaping controls onto the real models anyway, and
Mars wants that in Bannon: every model reshapable, every model editable like
a created superstar, no caps on the artwork you can stack on an attire. The
first use is Melissa Kennedy — she is Stephanie McMahon and Chyna mixed
together, made by morphing Stephanie's body toward Chyna's, not by building
a third character.

This doc records the mod hunt, the file format as we understand it, the
unlock design, the Melissa proof, the full-edit work, and — honestly — what
the morphs alone cannot do.

## 1. The mod hunt (pre-made parts first)

Mars knew somebody made a mod that puts 2K body morphs on real in-game
models. We hunted for it before building anything:

- **prowrestlingmods.io (PWM API):** "morph" returned 7 hits, all
  irrelevant (Power Rangers "Morphin", Xenomorph). "body morph", "Model
  Format", "morph targets": 0 hits each. The mod is not listed on PWM
  under any searchable name.
- **GitHub (repos + releases):** "wwe 2k morph" — 0 repos. "WWE2K" — 66
  repos, mostly 2K14–2K17 recomp projects, nothing on body morphs.
- **Web:** 2K26 itself added body morphing to created superstars (chest,
  arms, stomach, and so on). The community toolchain is the PWM Blender
  Tools / "Model Format" Blender addon (MDL Tools menu, porting tools) —
  but it is distributed through Discord, not on PWM or GitHub, so it cannot
  be pulled in directly.

**Verdict:** the mod itself is unreachable, so the TECHNIQUE + the 2K morph
data is the pull-in — which is what this PR implements. The technique, as
the community understands it: body morphs are vertex offsets (blend
shapes) stored per body region; 2K only applies them to created
superstars, but the same offsets work on any model that shares the body
topology, because the game applies them by vertex number, not by character.

## 2. The morph format (from the real files)

Worked from the 2K26 files in hand (`bakedfile01-CAS/`) and the converted
models:

- **Body_Morph/ (25 files):** 12 regions — Arms, Arms_Lower, Arms_Upper,
  Back, Buttocks, Chest, Legs, Legs_Lower, Legs_Upper, Neck, Shoulders,
  Stomach — each as a `_00000` / `_10000` pair, plus
  `BodyMorphTypes.jsfb` (608 bytes, 13 records, 16-byte hashes). The pairs
  are BYTE-IDENTICAL 112-byte FlatBuffer pointer files: hash references,
  not geometry. The region files say *which* morph, not *what shape*.
- **CASBodyAdjustments.jsfb** (223,224 bytes, 8,850 records) is the
  adjustment data — DECODED 2026-11-21 (see
  `docs/2K26-BODY-MORPHS-MELISSA.md` + `assets/creation/casbodyadjustments_rows.json`):
  it is a weight-adjustment matrix (885 body-type × morph-type pairs ×
  10 steps, weights 0.21–1.0), NOT per-region geometry. It says *how
  much* of a morph applies, never *what shape* it is. The per-region
  morph shapes live behind the 64-bit asset hashes in the region files
  (`assets/creation/body_morph_hashes.json`), which do not resolve to
  any extracted file yet — that is the remaining follow-up before true
  per-region sliders exist.
- **In-game `.mcd` body meshes carry NO morph data.** Stephanie's M_Body
  has only a 28-byte footer after the geometry. Head meshes DO carry data
  (M_Head has ~2.9 MB trailing, first u32 = 375 — likely face morphs).
- **2K19 YOBJ (`.pac`) files DO carry morph targets:** the Ospreay merged
  GLBs have 112 targets on skin meshes (all with empty names). The older
  format kept the blendshapes; the newer `.mcd` format moved them out into
  the CAS adjustment data.
- **Shared topology — PROVEN:** Stephanie's M_Body and Chyna's M_Tights
  are both 12,699 verts with matching vertex order: mean per-vertex
  distance 5.4 mm, median 1.9 mm, max 51.9 mm, UVs 95.8% identical, 84.8%
  of triangles shared. So the delta between the two real bodies IS a morph
  target — no invented geometry, no third model.
- **The engine ALREADY had morph support:** `window.applyShapeMorphs` +
  `DNA_TO_MORPH` in the engine name-match shape keys to GLB morph targets
  (`Chest_Size`, `Arms_Size`, …). The missing piece was GLBs WITH morph
  targets — the converter exports targets = 0. This PR supplies them.

## 3. The unlock — BANNON_BODY_MORPHS

Brick: `tools/bricks-2k26/BANNON_BODY_MORPHS.html`, appended byte-identically
to `BANNON_v150.html` and `BANNON_v150.src.html`. Data:
`assets/creation/wwe2k26-body-morphs.json`. Kill switch:
`window.BANNON_BODY_MORPHS.enabled = false` disables the whole unlock.
No on-screen UI — the creation UI already owns the sliders (PR #210).

How it works, in three parts:

1. **Donor blends.** A blend GLB carries one morph target (e.g.
   `Body_Chyna`) on the body AND on every body-worn mesh, all under the
   same target name. The brick writes the preset weight into the fighter's
   `shapeMorphs` (by model-URL match); the engine's existing per-frame
   morph apply drives all 7 meshes together. The brick also preserves
   authored GLB default weights for `Body_*` targets — three.js loads them
   as the initial influences, but the per-frame apply would otherwise wipe
   them to 0 on the first frame.
2. **2K26 regions.** The 12 regions are registered with their DNA-key
   mapping (`Chest` → chest, `Arms` → arms, …). `liveGeometry: false`
   until CASBodyAdjustments.jsfb is decoded — registered, not faked.
3. **Full edit — hair swap.** `BANNON_BODY_MORPHS.swapHair(fighter,
   donorUrl)` loads the donor model, fits its `M_Hair` mesh onto the
   fighter's head (uniform scale from the two M_Head heights), remaps its
   skin to the fighter's skeleton BY JOINT NAME, hides the fighter's own
   hair, and attaches the donor hair. Same math as
   `tools/body-morphs/swap_part.py --fit-head`. The runtime path is
   implemented but needs a live-game check; the mesh-level swap is
   render-proven (see §6).

The brick wraps `window.applyShapeMorphs` (the same wrapping the sculpt
module already does) so blends re-apply at model load and on every slider
or restyle. Unit test: `tools/body-morphs/test_brick.cjs` (9 checks: preset, kill switch, override, non-Melissa, default preservation, Chyna-build preset) — all pass.

## 4. The Melissa blend — method

Tool: `tools/body-morphs/blend_bodies.py`. Base: Stephanie McMahon 2002
(JOEMASHUPS 2K26 mod). Donor: Chyna default (JOEMASHUPS 2K26 mod).

1. **Topology check** — equal vertex counts + correspondence check (mean
   < 100 mm, median < 50 mm). Refuses to blend on mismatch.
2. **Body target** — POSITION delta (donor − base) + NORMAL delta from the
   donor's STORED normals (computing normals from triangles instead mixes
   authored smooth normals with face-averaged ones and inflates the delta:
   max normal delta 0.908 stored vs 1.971 computed).
3. **Delta smoothing** — 2 Laplacian passes over the mesh graph. The raw
   delta is rough where the two meshes' triangulations differ, and the
   spikes shade as tiny dark dents at high weights. Smoothing takes the
   peak delta from 50.0 mm to 39.6 mm (max single-vertex change 24.6 mm);
   the overall shape is preserved.
4. **Outfit transfer** — the body delta is transferred to every other
   body-worn mesh (outfit, kneepads, elbow pads, shoes, nails) by
   nearest-body-vertex lookup with a distance falloff (full within 50 mm,
   fading to zero at 300 mm), PLUS a 4 mm clearance push along the body
   normal so the fabric sits outside the grown skin. Head-group meshes
   (head, hair, eyes, teeth, tongue, eyelashes) are excluded — the face
   stays Stephanie's. Nails get no clearance (they sit glued on the
   fingertips).
5. **Bake check** — a static bake at weight 0.5 matches `base + 0.5·delta`
   exactly (max error 0.00e+00).

Why the transfer matters: v1 of the blend put the target on the body only.
At any weight above 0 the bigger body broke through the Stephanie-sized
outfit — the elbow pads, knee pads, and one-piece looked torn. The
transfer fixed it (see the render log).

### Known limits of the blend (measured, not guessed)

- **Flipped triangles:** 295 of 23,166 body triangles flip at weight 0.5
  (1.3%), 602 at weight 1.0 (2.6%) — all on the legs (inner thigh/calf,
  y < 0.77), hidden under the outfit and boots. Not visible in any render.
- **The 1.0 end** is the extreme: Stephanie's outfit was never made for a
  full Chyna body. Small pinholes can show at the waist/hips at 1.0; the
  shipped default is now the 0.7 Chyna build (clean — see
  `docs/2K26-BODY-MORPHS-MELISSA.md`), and the 0.5 blend is an attire option.
- **Body only:** height, face, and voice stay Stephanie's. A full Chyna
  read would need her face too — that is a head swap, not a body morph.
- **Smoothing cost:** the 1.0 end reaches ~80% of the raw donor difference
  at the most extreme vertices (peak 39.6 mm vs 50.0 mm raw).

## 5. Full edit

Mars, 2026-11-21: every model editable like a created superstar in 2K26 —
hairstyles and beards swappable, body type changeable — and the image +
layer caps removed.

### Hair: swappable (proven)

`M_Hair` is a separate skinned mesh on every converted 2K26 model, and the
CAS catalog has 734 HAIR parts. The swap (tool + runtime, §3) copies the
donor hair geometry + material, remaps its skin joints by name, and fits
it to the target head. Proof: the Melissa blend wearing Chyna's hair
(`melissa_kennedy_hairswap.glb`, shipped as Melissa's entrance attire) —
renders in `docs/2k26-body-morphs/renders/`.

Limit: donor hair-bone chains (Chyna's hair uses 140 joints:
`Hair_b00`–`Hair_b17` chains) do not exist in the target skeleton, so they
fall back to the head bone — the swapped hair moves rigidly with the head
instead of swaying. Copying the donor's hair-bone chain into the target
skeleton is a follow-up. At bind pose the swap is exact.

### Beard: no separate mesh exists (said plainly)

2K26 has NO swappable beard mesh anywhere:

- 0 beard / facial-hair / goatee / moustache meshes across ALL converted
  2K26 GLBs (every model checked).
- 0 facial-hair parts in the 14,440-part CAS catalog — there is no
  FACIAL or BEARD category at all (HAIR has 734 parts; BODY_HAIR_* are
  chest/arm/back/leg hair decals, not beards).
- `CASFacialParts.jsfb` (55,640 bytes) is face-deformation data, not
  separate meshes.
- `M_Hair2` (on Bradshaw Acolytes '99 and Jeff Hardy) is a second HAIR
  layer (top of the head), not a beard — verified by vertex bounds.

In 2K26, beards are baked into the head mesh + face texture. A beard change
therefore goes through the head/face system: swapping the whole head
changes the face too, and a texture-only beard swap needs the face-texture
pipeline (mapping the beard area in head-texture UV space). That pipeline
is the follow-up; this PR documents the gap rather than faking a mesh swap.

### Body type: changeable (proven)

Donor blends (§4) + the engine's DNA sliders via `applyShapeMorphs` once
per-region targets exist (§2 follow-up).

### No caps (lifted)

The caps lived in `src/data/layers.ts` + the counters UI:

| Cap | Before | After |
| --- | --- | --- |
| Layers, body | 40 | none (Infinity) |
| Layers, per attire | 60 | none (Infinity) |
| Uploaded images | 96 | 2,000 (2K26's image-registry size, PR #208) |
| Parts (equipped pieces) | 128 | 128 — NOT a layer/image cap, unchanged |

Changes: constants in `layers.ts` + a `formatCount()` helper (an uncapped
counter shows just the number, never "/ Infinity", never red);
`K2Counters.tsx` and `AttireScreen.tsx` use it. `addLayerToStack`'s
full-stack check stays but never fires with an infinite cap. Verified: all
three files parse clean (TypeScript transpile), and a behaviour test adds
80 layers to an attire stack — the old cap would have stopped at 60.
Proof render: 80 numbered logo layers on one attire, front + back
(`melissa_layers80_front.png`, `melissa_layers80_back.png`).

## 6. Render log (look-checked, textured only)

All renders: Blender 4.0.2, Cycles CPU, 32 samples, 768×1024, 3/4 front
unless noted. Every render below was viewed by the lane. Final geometry:
blend v4 (outfit transfer + 2-pass delta smoothing + 4mm clearance).

| Render | Verdict |
| --- | --- |
| `melissa_morph_000_front.png` (weight 0.0 = pure Stephanie) | PASS — clean baseline, no artifacts |
| `melissa_morph_050_front.png` (weight 0.5 = THE BLEND, the shipped default) | PASS — reads as both women: broader shoulders, bigger chest/arms/thighs than Stephanie, Stephanie's face + hair. Outfit whole, no speckles, no pinholes |
| `melissa_morph_100_front.png` (weight 1.0 = full Chyna body) | PASS — outfit holds across the whole slider; no breakthrough, no speckles |
| `melissa_bodyonly_050_front.png` (0.5, outfit hidden) | PASS — the bare morphed body is clean and smooth; the blue patches are the source texture's own censor paint |
| `melissa_baked50_front.png` (static bake at 0.5) | PASS — identical to the 0.5 morph render (math verified exact: max error 0.00e+00) |
| `melissa_hairswap_000_front.png` (Chyna's hair, slim body) | PASS — the hair fits: sits on the head, frames the face, no floating/clipping |
| `melissa_hairswap_050_front.png` (Chyna's hair + morphed body) | PASS — hair swap + body change together, the full-edit proof |
| `melissa_layers80_front.png` (80 logos, front) | PASS — the torso is covered in numbered logo patches; numbers past 60 visible (#69, #76, #77, #78) |
| `melissa_layers80_back.png` (80 logos, back) | PASS — logos on the back too, including #80 (the highest number) |
| `melissa_sidebyside.png` (0.0 / 0.5 / 1.0 / body-only composite) | PASS — the blend progression in one sheet |
| `melissa_fulledit_sidebyside.png` (hair swap / hair+body / 80 logos) | PASS — the full-edit proof in one sheet |

### Chyna-build renders (2026-11-21, Melissa's new default @ 0.7)

Same Blender setup, straight front + side, FIXED camera (framing
computed once from the 0.7 model, feet-aligned, so the three figures
are at true relative scale). Full notes in
`docs/2K26-BODY-MORPHS-MELISSA.md` §4.

| Render | Verdict |
| --- | --- |
| `melissa_chyna_build_front.png` (Stephanie 0.0 / Melissa 0.7 / Chyna, front) | PASS — 0.7 reads as Stephanie with a Chyna-type build, clearly short of Chyna's full frame |
| `melissa_chyna_build_side.png` (same three, side) | PASS — thicker chest/torso depth and thigh at 0.7, Stephanie's profile kept |
| `melissa_chyna_build_050_vs_070.png` (50/50 vs 0.7, front) | PASS — 0.7 visibly broader/thicker than the 50/50; not the same render |
| `melissa_chyna_build_070_front.png` / `_070_side.png` (solo 0.7) | PASS — outfit whole, no breakthrough, no speckles, no pinholes at 0.7 |

History (why v4 exists): v1 put the target on the body only — at any
weight above 0 the bigger body tore through the Stephanie-sized outfit
(elbow pads, knee pads, one-piece all shredded). v2 added the outfit
transfer (fixed the tearing) but left dark dents on the arms at high
weights (delta spikes from triangulation mismatch) and skin pinholes
through the one-piece at 1.0 (nearest-vertex transfer underestimates the
bulge). v3 added delta smoothing (dents gone) + a wider falloff.
v4 added the 4mm clearance push (pinholes gone). The layers proof's first
version put the logos on the briefs (UV flip: Blender's importer flips
glTF UVs; the script now uses y = v·H — see `make_layer_proof.py`).

## 7. What the morphs alone can't do

- **Faces.** Body morphs do not touch the head. Melissa reads as
  Stephanie's face on a blended body — that is the order, and it is what
  the renders show. A face blend is a different job.
- **Height.** The blend moves vertices; it does not rescale the skeleton.
  Melissa is Stephanie's height. (The engine's bone-scale path covers
  height separately via `applyShapeMorphs`.)
- **Per-region sliders.** Chest-only, arms-only, and the other 2K26 region
  sliders need the per-region morph GEOMETRY, which lives behind the
  region files' asset hashes (unresolved — see §2). CASBodyAdjustments.jsfb
  is decoded, but it is a weight matrix, not geometry. The regions stay
  registered, not faked.
- **Beards.** See §5 — no mesh exists to swap.
- **Hair physics.** Swapped hair moves rigidly with the head until the
  donor's hair-bone chain is transferred too.

## 8. Files in this PR

- `tools/bricks-2k26/BANNON_BODY_MORPHS.html` — the brick (source).
- `BANNON_v150.html`, `BANNON_v150.src.html` — brick appended + Melissa
  wired as `CHAR_MODEL_DEFAULTS.MELISSA_KENNEDY`.
- `assets/creation/wwe2k26-body-morphs.json` — regions, presets, full-edit
  findings.
- `assets/models/2k26/melissa_kennedy/melissa_kennedy_blend.glb` —
  Melissa's 50/50 blend (Stephanie → Chyna, `Body_Chyna` @ 0.5), now
  her ring2 attire option.
- `assets/models/2k26/melissa_kennedy/melissa_kennedy_chyna_build.glb` —
  Melissa's NEW default (Stephanie → Chyna build, `Body_Chyna` @ 0.7).
  See `docs/2K26-BODY-MORPHS-MELISSA.md`.
- `assets/creation/casbodyadjustments_rows.json` — the decoded
  CASBodyAdjustments.jsfb rows (8,850).
- `assets/creation/body_morph_hashes.json` — the 12 regions × 10
  asset hashes.
- `docs/2k26-body-morphs/WIRING_NOTE.md` — the PR #262
  STEPHANIE_MCMAHON follow-up (pending both merges).
- `assets/models/2k26/melissa_kennedy/melissa_kennedy_hairswap.glb` —
  Melissa's entrance attire (blend + Chyna's hair).
- `src/data/model_sources.json` — MELISSA_KENNEDY character entry.
- `src/data/layers.ts`, `src/components/wwe2k/K2Counters.tsx`,
  `src/components/wwe2k/AttireScreen.tsx` — the cap lift.
- `tools/body-morphs/blend_bodies.py` — the blend tool (v3: transfer +
  smoothing + clearance).
- `tools/body-morphs/swap_part.py` — the part-swap tool.
- `tools/body-morphs/render_morph.py`, `render_full_edit.py`,
  `make_layer_proof.py` — the render + proof scripts.
- `tools/body-morphs/test_brick.cjs` — brick unit test (9 checks, pass).
- `tools/body-morphs/render_chyna_build.py` — the Chyna-build render script.
- `tools/body-morphs/decode_casbodyadjustments.py` — the CAS decode script.
- `docs/2K26-BODY-MORPHS.md` — this file.
- `docs/2k26-body-morphs/renders/*.png` — the proof renders + composites.

## 9. Reproduce

```bash
# Blend (base + donor + mesh names + out)
python3 tools/body-morphs/blend_bodies.py \
  stephanie_mcmahon_raw_2002.glb chyna_default.glb \
  M_Body M_Tights melissa_kennedy_blend.glb \
  --target-name Body_Chyna --weight 0.5 \
  --bake-static melissa_kennedy_baked50.glb

# Hair swap (base blend + donor + mesh + out)
python3 tools/body-morphs/swap_part.py \
  melissa_kennedy_blend.glb chyna_default.glb \
  M_Hair melissa_hairswap.glb --fit-head

# Renders (Blender 4.0.2 + the two env fixes from AGENTS.md)
blender -b --python tools/body-morphs/render_morph.py
blender -b --python tools/body-morphs/render_full_edit.py

# Brick test
node tools/body-morphs/test_brick.cjs
```
