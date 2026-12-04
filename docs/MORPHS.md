# BANNON_MORPHS — pulled-in face/body sculpt

The morph pull (Phase 2 pull lane, 2026-11-21). Brick:
`tools/bricks-2k26/BANNON_MORPHS.html`. Data:
`assets/creation/morph-taxonomy.json`,
`assets/creation/morphs/makehuman/` (26 `.target` files),
`assets/creation/morphs/dd2/` (4 preset `.ini` files).

## What it delivers

Real face/body sculpt sliders, wired as `face` + `body` providers on
`BANNON_CUSTOMIZE` (`registerProvider`). Two drive paths:

- **Deform sliders** — Forge3D's 6 semantic body morphs
  (`bulk`, `height`, `shoulder_width`, `belly`, `arm_bulk`, `leg_bulk`)
  plus 3 head deforms derived from the same region-mask method
  (`headWidth`, `headLength`, `jawWidth`). They displace the loaded
  GLB's bind-pose vertices directly, so they work on **any** humanoid
  mesh — including 2K26 `.mcd` GLBs, which carry no morph targets.
  Positions are always recomputed from a pristine copy: sliders never
  drift, and `reset()` restores the shipped mesh exactly.
- **Target sliders** — FACS blendshapes (`jawOpen`, `mouthFunnel`, …),
  `Body_*` blends, MakeHuman / CharMorph names. They drive a morph
  target of that name on the GLB (`morphTargetInfluences` + `morphStore`).
  On a GLB without that target they return
  `{ ok:false, reason:'no-morph-targets' }` — honest, never faked.

The brick no-ops honestly when `BANNON_CUSTOMIZE` isn't loaded yet
(`register()` returns `{ ok:false, reason:'engine-not-loaded' }`; call
it again after the engine lands, or rely on the DOMContentLoaded retry).
Kill switch: `BANNON_MORPHS.enabled = false`. Every public op returns
`{ ok, reason }` and never throws.

## Sources (all verified live 2026-11-21)

| Source | What was pulled | License facts |
|---|---|---|
| MakeHuman (`makehumancommunity/makehuman`, `makehuman/data/targets`) | Full taxonomy of all **1,280** `.target` morph names (23 groups) + 26 real `.target` files (face + body + 1 full-body macro, ~1.0 MB) | Data is **CC0 1.0** (`LICENSE.ASSETS.md`; each file carries a CC0 header). Code is **AGPL-3.0** (`LICENSE.CODE.md`) — studied, not pulled. |
| CharMorph (`Upliner/CharMorph` + `CharMorph-db` + `CharMorph-Vitruvian`) | Morph taxonomy, names only: **Reom** L1 1 / L2 111 / L3 51; **Vitruvian** L1 3 / L2 154 / L3 149 (incl. FACS + visemes). Realtime clothing-fitting design pattern (combined masks). | CharMorph code **GPLv3** (tool only). Reom **CC-BY** (`config.yaml`). Vitruvian **CC0** (`config.yaml`: "Vitruvian (CC0)"). MB-Lab characters in CharMorph-db are **AGPL-3.0** (`license.txt`) — not pulled. |
| Forge3D (`mhvnsnt/Forge3D`, `forge3d/body/morphs.py`) | `morphs.py` only (4,944 bytes): 6 semantic morphs as authored deformation fields. The brick carries a JS port of its region-mask math. | Own repo. The file documents that SMPL-X/FLAME/STAR carry non-commercial research terms; its morphs use no statistical model. Forge3D generation itself is frozen pending Mars's review — morphs.py only was pulled. |
| Dragon's Dogma 2 auto-creator (`Mx772/dragons-dogma-2-auto-character-creator`) | 4 default preset `.ini` files (human/beastren × male/female, 510 keys total); sculpt subset is **115 sliders** in `body_*` + `head_*` sections; DD2→Bannon mapping in the taxonomy. | Repo **Apache-2.0**, archived but readable. DD2 game assets are Capcom's; only the community preset files + slider design were pulled. |

No purchases were made. No files were bought.

## How the JS port relates to morphs.py

`_regionMasks` + the six `_DEFORMS` fields are a function-for-function
port of `region_masks` + `_bulk` / `_height` / `_shoulder_width` /
`_belly` / `_arm_bulk` / `_leg_bulk`, including `_height`'s double-Y-scale
quirk. Verified numerically against the real Python code on a 600-point
humanoid cloud: max abs diff 1.0e-8 across all six morphs at ±values and
a combined run (the residual is float32 mask quantization; positions in
Three.js are float32 anyway).

One deliberate improvement over the Python: masks are computed from the
**whole model's bounds** (union over meshes) instead of per-mesh bounds,
so a multi-mesh GLB (body + outfit + shoes) deforms as one body. (The
Python computes bounds per geometry, which would treat each part as its
own full body.) Verified in the harness: shoe vertices are untouched by
`bulk`.

The three head deforms (`headWidth`, `headLength`, `jawWidth`) are
**derived**, not pulled: same mask machinery, new fields, documented as
such in the brick and the taxonomy. Their height-only bands are gated
by a centerline factor (`1 - smoothstep(0.15, 0.30, radial)`): without
it, a raised hand in an A-pose sits at head height and catches the head
mask — the first render proof caught `headWidth` moving the hands, and
the gate fixed it (regression-tested in the node harness).

## Honest limits

- **Target face sliders do nothing visible on 2K26 `.mcd` GLBs** — those
  GLBs carry no morph targets. The face morphs live in the undecoded
  `M_Head` trailing data / `CASBodyAdjustments.jsfb` (a separate decode
  job). The deform sliders are the path that moves those bodies today.
- **MakeHuman `.target` deltas index the MakeHuman base mesh** (vertex
  index + dx/dy/dz in 0.1mm steps). They cannot be applied to a 2K26 GLB
  directly — a bake step (transfer onto a Bannon base body) is follow-up
  work. Same for CharMorph `.npy`/`.npz` deltas (Reom/Vitruvian bases).
  Only the names were pulled for CharMorph, not the delta files.
- **Deforms assume a roughly T/A-pose humanoid, feet at the bottom of
  the model bounds, Y-up** — the same assumption Forge3D's Python makes.
- **Full-strength `bulk` lengthens outstretched arms**: the X-scale is
  about the body centerline, so in an A-pose the hands move outward as
  well as the torso widening (visible in `deform_100.png`). That is the
  pulled Forge3D behavior, faithfully ported — mid-range slider values
  read naturally; the extreme corner is broad by design.
- **Vitruvian's full character** (610 MB repo incl. 4K textures) was not
  downloaded — disk is tight and the taxonomy is what this lane needed.
  The bake lane can fetch `Upliner/CharMorph-Vitruvian` when it needs the
  base mesh + deltas.

## Proof

`proof/` (Blender Cycles, same setup as the body-morphs lane):

- `morph_000.png` / `morph_100.png` — Body_Chyna shape key 0 vs 1 on the
  Melissa blend GLB (the morph-target path moves the body).
- `deform_000.png` / `deform_100.png` — Forge3D `bulk=1` + `belly=1` on
  the baked50 GLB, which has **no** morph targets (the deform path moves
  a morph-less body; M_Body width + depth measured in the render log).
- `head_000.png` / `head_100.png` — `headWidth=1` close-up (the derived
  head deform moves the face region).

Node verification (lane workdir `verify/`, not landed): JS-vs-Python
numeric equivalence 16/16 (13 morph cases + head/jaw/gate checks);
brick harness 28/28 (providers, deform behavior, honest no-target path,
kill switch, never-throws, pristine restore, union bounds).

## For the EDIT screens

- `BANNON_MORPHS.listFaceSliders()` / `listBodySliders()` — the slider
  list (each: `id, label, group, source, drive, min, max, neutral`).
- `BANNON_MORPHS.setFaceMorph(f, id, v)` / `setBodyMorph(f, id, v)` —
  direct calls. Deform values: Forge3D morphs `-1..1`, head deforms
  `0..1`; target values `0..1` influence.
- Through the engine: `BANNON_CUSTOMIZE.setFaceMorph(f, name, v)` reaches
  the face provider when the GLB lacks the target; `setBodyBlend(f,
  target, w)` reaches the body provider when `BANNON_BODY_MORPHS` is
  absent. `listMorphs(f)` includes the face provider's sliders.
- Full taxonomy (1,280 MakeHuman names, CharMorph L1/L2/L3, DD2 sections,
  mappings): `BANNON_MORPHS.loadTaxonomy()` then `BANNON_MORPHS.taxonomy`,
  or fetch `assets/creation/morph-taxonomy.json` directly.
