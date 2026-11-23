# Wave 3f — Conversion report (Lane 4)

28 GLBs, 4 characters, 2 pipelines. All gates PASS (A0–A4 + A5/A6 on
the .mcd models, JBOY gate on the Edge models). All renders
look-checked (front + back + posed on every default; front on every
coat variant).

## The models

### .mcd/.mdl — tools/mcd2glb (PR #221's converter + wave-3f fixes)

| GLB | Source | Meshes | Verts | Tris | Joints | Bytes |
|-----|--------|--------|-------|------|--------|-------|
| bret_hart_1997.glb | JOEMASHUPS Bret '97, slot 177, .mcd | 18 | 61,362 | 97,214 | 308 | 6,239K textured |
| bret_hart_wrestlemania_12_96.glb | Kaleb2k WM12 '96, slot 177, .mdl | 20 | 45,238 | 72,366 | 301 | 4,198K textured |
| goldberg_default.glb | shad Goldberg '98, slots 104+110, .mcd | 14 | 31,084 | 54,221 | 235 | 3,067K textured |
| shane_mcmahon_king_of_the_ring_99.glb | Jeb Shane KOTR '99, slot 184, .mcd | 13 | 46,931 | 69,813 | 175 | 4,257K textured |

Gates: A0–A4 4/4 PASS, A5/A6 4/4 PASS (normal/winding 99.63–99.76%;
worst mesh M_Teeth ~2.5% flipped — the known pre-existing cosmetic
inside-mouth issue, same as prior waves). Zero `unresolved_grey`;
flats are intentional only (tongue/teeth/mouthbag/eyeshadow/hair).

### Edge .pac — tools/yobj2glb (PR #216's JBOY pipeline + wave-3f tools)

| GLB | Source | Meshes | Joints | Bytes |
|-----|--------|--------|--------|-------|
| edge_00_default.glb | JOEMASHUPS Edge '00, ch34902+ch34904 | 26 | 780 | 13,740,368 |
| edge_00_coat.glb | JOEMASHUPS Edge '00 + coat + glasses | 28 | 780 | 14,528,532 |
| edge_9pack_{green,blue,red,yellow,purple,black,white,lightblue,fuschia,silver}_default.glb | MopeLovesAsians 9-pack (10 colors) | 25 each | 716 | ~10.7–10.8M each |
| edge_9pack_{...}_coat.glb | 9-pack + coat + glasses | 29 each | 716 | ~11.5M each |
| edge_camo_default.glb | WolfDanz white/gray camo, ch11002 | 23 | 712 | 10,425,076 |
| edge_camo_jacket.glb | WolfDanz camo, ch11004 (+jacket) | 25 | 712 | 11,390,008 |

Gate: JBOY gate 24/24 PASS (A1/A2/A3/A4/A5/A6). A5
normal/winding 100.00% on all 24 (the JBOY converter's normals are
essentially perfect); A6 torso-outward 98.4%; A2 thigh/chest/shin
100%, face 97–99%. A3 pixel comparison ran where the DDS sources
still exist (Edge '00, Blue, camo — diffs 0.0–2.5, bar is 8);
structural A3 on the rest (their pac-outs were deleted for disk
discipline — the renders verify the textures).

## Converter fixes landed in this PR (Mars's "fix it permanently" rule)

### 1. .mdl BONE third layout variant — tools/mcd2glb/mcd.py

Bret WM12's `.mdl` uses a third BONE layout the #221 converter didn't
know (mdl-28B: count at b+8, 28-byte records from b+12, no flags
field, size == 4 + n*28). The old code read the count at b+12, which
in this variant is `0xFFFF0000` (4,294,901,760), and looped
`range(4.29B)` until the OOM killer fired (twice). The fix
discriminates by exact size arithmetic + first-record sanity across
all three known variants (mdl-32B Anderson 2K23, mdl-28B Bret WM12,
mdl-33B Titus 2K24) and raises `ValueError` with file + offsets if
none matches, instead of looping on garbage. The `.mcd` branch got
the same sanity guard (0 <= n <= 10000). Regression check: all 4
.mcd/.mdl conversions re-run with the fixed converter are
BYTE-IDENTICAL to the shipped GLBs.

### 2. A3 last-wins texture comparison — verify_gate.py + verify_gate_a5a6.py

The gate compared the embedded head texture against the FIRST matching
source DDS (base), but texture_glbs.py embeds by LAST-wins (attire
overrides base). Goldberg failed A3 (diff 5.3 > 5) because the attire
ships its own head texture (embedded vs attire = 1.14, vs base =
5.26). The model was correct; the gate compared the wrong file. Both
gate copies now compare against the LAST match, mirroring the texture
script's rule.

### 3. JBOY param-record decode — tools/yobj2glb/probe_yobj_tex.py (new)

The texture bindings live in each yobj's own material params: a
pointer table at param_off+8 (param_count counts 2 header u32s + the
pointers), each pointer aiming at a 0x18-byte record [u32 kind][u32
value][16-byte name]. Kind 0x000F0018 = texture (value = texture
table index), 0x000A0018 = float. The record NAMES are shifted +1 vs
their values — 'g_mDiffusePrm' names the NEXT record's texture — so
the diffuse is the value of the record AFTER the one named
g_mDiffusePrm. The probe decodes this per yobj; batch_edge.py turns
it into the texture map automatically.

### 4. The 000C texture dir — batch_edge.py + texture_jboy_edge.py

The 9-pack + camo .pacs split textures across TWO dirs: 000A (parts)
and 000C (all_color/head/head_f). The first Blue attempt mapped the
body onto 000A's color.dds — a COMBINED atlas (face+body+tights+
boots+hair in one texture, different layout) — and rendered a
green-masked face. The fix: the driver scans ALL texture dirs and
the texture script takes repeatable --dds-dir (later dirs win).
There is deliberately NO head/all_color → color fallback.

### 5. Generalized JBOY merge — tools/yobj2glb/jboy_merge_part.py (new)

Replaces the Gangrel one-shot scripts (jboy_merge_hair/gear, kept
for reference) with a single CLI tool: name-based joint remap
(order-independent), part-only joints appended ONLY if the part's
vertices weight to them (plus ancestor closure — the boots' skeleton
lists Rig_Group/Skel/shoulder/breast/hair joints it never uses),
sequential merging (body + hair + eyelash + gear...). Part morph
targets are dropped (the body's own morphs live in the main GLB).

### 6. Rigid-accessory fallback — dump_unskinned.py --skin-to-joint

The 9-pack necklace chain (yobj 2716) uses a Biped rig whose weight
data is garbage (joint indices up to 176M — the converter crashes
packing them as USHORT). The fallback emits the part skinned to a
single joint (J_Neck, weight 1.0), so the merge remaps it by name
and the chain follows the neck rigidly under pose. The camo 2922
yobj (shader yCS_nodisp — never displayed in-game) is skipped by
design, not converted.

### 7. Merge-script fixes — tools/models/merge_wave3f_models.py

Two fixes vs the wave-3c script it adapts: (a) derive_meta now
carries attire_order through — 3c documented the order feature but
dropped the key, so the order was silently ignored (alphabetical
tail). Without this fix Edge's slots would be blue/blue_coat/camo/
camo_jacket instead of edge_00 first. (b) repo_glb passes through
ANY assets/ path — 3c prepended assets/models/2k26/ to anything not
already starting with it, which would mangle the 2k19 Edge paths.

## Findings (source facts, not flaws)

- **Goldberg is ONE attire, not two.** 104_Attire.mcd and
  110_Attire.mcd are byte-identical (same sha256) AND their Textures
  dirs are identical (diff exit 0). One GLB covers slots 104 + 110.
- **Edge 9-pack Green is self-contained.** The flag (Green has only
  ch34904.pac, no ch34902 partner) resolved on unpack: Green's
  ch34904 contains the FULL yobj set (body + hair + chain + eyelash
  + coat + glasses). No missing base file. (Same pattern as Edge
  '00's ch34904, which contains everything ch34902 has plus the coat
  + glasses.)
- **ch34904.pac collision (kept distinct).** 9-pack Green ch34904.pac
  (37,017,600 B) vs JOEMASHUPS Edge '00 ch34904.pac (39,743,488 B)
  are different files in different source dirs; never confused.
- **The 9-pack shares one body geometry.** All 10 colors have
  identical mesh/vert/tri counts (25 meshes, 34,945 verts, 58,609
  tris default) — only the tights/head DDS bytes differ per color.
- **Camo has TWO different bodies.** ch11002's 0000 (21 subs) and
  ch11004's 0000 (23 subs — +coat outer + front panel) are different
  files, not base+extras. Camo ships as 2 attires (default + jacket),
  each with its own body.
- **Camo 2922 is a nodisp mesh.** Shader yCS_nodisp, 1,245 verts,
  never displayed in-game. Skipped by design.
- **Eyelash texture:** the 9-pack ships eyelash.dds (real texture);
  Edge '00 + camo do not (flat dark fallback, same class as the
  mouth fallback — the texture is a shared game file, not in the
  mod).
- **Glasses frames:** 001A's frame mesh has no texture binding (the
  lenses use glasses.dds). Flat near-black — sunglasses frames are
  black plastic.

## Posed-render findings (the skinning defect)

See docs/SKINNING_FINDING.md (shipped in this PR). Summary:

- The .mcd models deform WRONG under the stress pose (Bret '97
  jacket sleeves stay in T-pose; Goldberg's torso rips open;
  Shane's head detaches). Bind pose is perfect; the defect is in
  the .mcd converter's skin-weight path (weights mis-assigned to
  bones). The .mdl model (Bret WM12) posed cleanly. This is the
  systematic defect Mars named 2026-11-21 ~07:19; the 2K skinning
  lane owns the converter fix, and these renders are evidence FOR
  that lane. Wave 3f lands with full disclosure — the models are
  correct as bind-pose assets, identical in quality to everything
  already landed.
- The JBOY models pose CLEANLY (Edge '00 default under the same
  stress pose: arms bent/raised, torso intact, head attached). The
  .mcd defect does not affect the JBOY pipeline. One caveat: the
  long entrance COAT twists into a spiral under the stress pose (a
  loose garment weighted to 335 joints) — the body underneath poses
  fine. In 2K the coat is entrance-only wear (removed before the
  match), so the coat GLBs are flagged entrance-only, not
  full-match attires.

## Gangrel GFX (entrance media)

`assets/models/2k20/gangrel/entrance/` (the character's model home
from PR #216; layout follows wave 3g's
`assets/models/2k26/titus_oneil/entrance/` precedent): Apron.bk2,
Banner.bk2, Barricade.bk2, Stage_ThunderDomeNXT.bk2,
ent_XXXX_0_0_3.bk2 (entrance video, 51.4 MB),
"Blood (Gangrel).wem" (entrance theme). No model — not sent through
any model pipeline. .bk2/.wem are source files (Bink video / Wwise
audio) — they need a decoder to play in the browser; they land as
archived source media, not web-playable assets.

## Files landed

- `assets/models/2k26/{bret_hart,goldberg,shane_mcmahon}/*.glb` (4)
- `assets/models/2k19/edge/*.glb` (24)
- `assets/models/2k20/gangrel/entrance/*` (6 media files)
- `assets/models/2k26/wave3f-index.json`,
  `assets/models/2k26/roster-meta-wave3f.json`
- `tools/mcd2glb/` (full set, WITH the BONE fix + A3 gate fix —
  the base has no mcd2glb; PR #221's branch is the source)
- `tools/yobj2glb/` (full set incl. the new merge/texture/probe
  tools — the base has no yobj2glb; PR #216's branch is the source)
- `tools/models/merge_wave3f_models.py`,
  `tools/models/gen_model_wiring.py` (the refreshing version — the
  base has the old skipping version, which is why PR #198's
  characters never got defaults rows)
- `docs/WAVE3F_CANON.md`, `docs/WAVE3F_CONVERSION.md`,
  `docs/SKINNING_FINDING.md`
- `src/data/model_sources.json` (merged: 4 new entries, 28 models)
- `BANNON_v150.html` + `BANNON_v150.src.html` (regenerated wiring)
