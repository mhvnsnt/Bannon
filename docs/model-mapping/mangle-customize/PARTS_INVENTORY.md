# Parts inventory — Jack Slade / Mangle / Guy Hate customization

Hunt date: 2026-11-21. Concept art: `~/workspace/bannon-mangle-concepts/`
(all 8 images read; Mangle A-pose, Cactus alternate A-pose, Guy Hate
full-body verified against the parts below).
Workdir: `~/workspace/bannon-mangle-customize/parts-hunt/`
Proof renders: `parts-hunt/renders/` (12 PNGs, Cycles, one per part file).
License note: licenses are recorded for transparency. Mars's verbatim rule
(2026-11-21 ~09:37) — "I don't care about licenses, bro. Get it anyway" —
means licensing never blocks a pull. Nothing was purchased; no paid signup
was used.

## Found-vs-made table

| # | Part | Verdict | Saved file / source |
|---|------|---------|---------------------|
| 1 | Barbed wire (wrap arms/body/boot) | **FOUND** — coil + strands, real barb geometry | `barbed_wire_coil_1designtool_only.glb`, `barbed_wire_strands_grab3d.glb`, `barbed_wire_strands_1designtool.glb` |
| 2 | Spiked wristbands | **BASE FOUND, spikes BUILD** — plain wristband in hand, no spiked one exists in 77 scanned GLBs | `wristband_cactus_base.glb` + build spec §2 |
| 3 | Chains (hip wallet chains) | **PARTIAL** — ball-chain necklace in hand (wrong type + pendant); link chain BUILD | `chain_jeff_hardy.glb` (fallback) + build spec §3 |
| 4 | Sunglasses (Guy Hate) | **FOUND** — complete black sunglasses | `sunglasses_viscera.glb` (primary), `sunglasses_bret_hart.glb` (backup) |
| 5 | Leather mask (Mangle) | **DEFERRED to base model** — Mankind char 246 is 2K26 STOCK; fallback FOUND | Fallback: `mask_abyss_fallback.glb` |
| 6a | Studded leather vest | **BASE FOUND, studs+leather BUILD** — sleeveless vest mesh in hand | `jacket_cactus_nowayout.glb` + build spec §6a |
| 6b | Torn suit (Mangle) | **NOT FOUND as a part** — comes with Mankind base or BUILD | Build spec §6b |
| — | Lita "vest" | **REJECTED after visual check** — pink fuzzy crop top, not a vest | `vest_lita.glb` (kept, do not use as vest) |

## 1. Barbed wire — FOUND (the #1 ask)

Three usable forms, all visually verified (renders in `parts-hunt/renders/`):

### 1a. Concertina coil (BEST for the forearm/boot wrap — already coiled)
- File: `parts/barbed_wire_coil_1designtool_only.glb` (166 KB)
- Mesh: `coil`, 4,848 verts / 1,616 tris, 2.19 × 0.57 × 0.50 m,
  ~10 loops with real 4-point barbs (render verified).
- Source: 1DesignTool "Barbed wire" (Wasteland Outpost set),
  https://1designtool.com/3d/models/wasteland-outpost-barbed-wire
  (direct GLB, no login). Full set also saved as
  `barbed_wire_coil_1designtool.glb` (334 KB, 11 meshes).
- License: 1DesignTool 3D library license — free commercial use, no
  attribution, no resale/redistribution of the file standalone or in a
  model pack. (Moot per Mars's 09:37 license rule; recorded anyway.)
- Use: scale to forearm (~0.11 m coil diameter, ~0.25 m long, 6–7 loops
  per the Mangle A-pose) and to the left boot (~5 loops per the Cactus
  alternate A-pose). See `BUILD_SPECS.md` §1 for the fit procedure.

### 1b. CC0 strands (BEST license + best barb detail, straight runs)
- File: `parts/barbed_wire_strands_grab3d.glb` (2.24 MB)
- Mesh: 4 strands, 33,756 verts / 17,664 tris, 5 m runs at 0.35 / 0.65 /
  0.95 / 1.25 m heights, twisted 2.5 mm wires, 4-point barb every
  12.5 cm, single PBR material (`barbed-wire-fence_body_pbr`, 2K
  textures embedded). Posts removed by positional filter (posts were
  at x = ±1.25 m; verified 0 post verts remain).
- Source: Grab3D "Barbed Wire Fence",
  https://grab3d.com/models/city/barbed-wire-fence/ (direct GLB, no
  login). Full fence also saved as `barbed_wire_fence_grab3d.glb`.
- License: **CC0 1.0, public domain** — cleanest license of the three.
- Use: cut a strand section and lay it on a helix curve around the
  forearm/body (Curve modifier), or use as the barb-geometry reference
  for the build. See `BUILD_SPECS.md` §1.
- Caveat: the mesh is unwelded (8,922 loose parts) — do NOT
  separate-by-loose; use the positional filter in
  `parts-hunt/grab3d_filter.py` if re-doing.

### 1c. 1DesignTool strands (clean separate strand objects)
- File: `parts/barbed_wire_strands_1designtool.glb` (144 KB)
- Meshes: `strand-1..4`, ~1,032–1,080 verts each, ~2.38 m long.
- Source/license: same as 1a.

### 1d. 2K26's own barbed wire — EXISTS in game, NOT in hand
- `Props/4118_Barbed_Wire_Bat` (`.mcd` + `.mtls` + textures) and
  `Arena/Commonness/Misc_Objects/Barbed_Wire_Stop_02a` are in the
  bakedfile01 catalog (`bannon-2k26-boltin/coverage/` + `pull-tiers/`),
  but the `.mcd` is NOT in any local pull: `bf02-full/Props/` holds
  only `PropsData`, `mcd-pull/all/bakedfile01/` holds 5 files, none
  of them 4118. Recovery = the FitGirl unpack lane (bakedfile01.cak
  is in its queue). When it lands, the bat's wire wrap is the
  most authentic source — but the parts above already cover the need.
- In-hand low-poly alternative (NOT recommended): MDickie
  `bannon-upgrade/assets/models/props/weapons/barbwire_bat.glb`
  (1.4 MB, meshes `Bar_Joined_Wrap_0`/`Metal`/`Nails`/`Wood`) and
  `.../env/mdickie/world/{ht3,il}/Barbed_Bat.glb` (86 KB, single
  unnamed mesh). Quality is far below the CC0/1DT parts; listed
  only so the hunt is complete.

## 2. Spiked wristbands — BASE FOUND, spikes BUILD
- File: `parts/wristband_cactus_base.glb` (134 KB)
- Mesh: `M_L_Wrist`, 166 verts / 244 tris, 0.100 × 0.112 × 0.094 m.
  Render-verified: plain WHITE ribbed wristband/tape wrap, no spikes.
- Source: extracted from `bannon-mangle-customize/base/cactus_jack_default.glb`
  (wave 3a Cactus Jack, JOEMASHUPS 2K mod convert).
- License: game-mod-derived (2K modding community part; same
  provenance as the rest of the Bannon roster).
- Search evidence: all 77 GLBs in `joemashups-convert-wave*/converted-textured/`
  + `bannon-mangle-customize/base/` + `bannon-2k26-models/converted/`
  were mesh-name scanned — 30+ plain `M_L/R_Wrist` meshes, ZERO spiked
  or studded wrist meshes. Best plain bases: Cactus default (this one),
  Jericho WM28 (`M_L/R_Wrists`), Priest, Miz, Benoit (all plain).
- Build: add spike cones to this base — see `BUILD_SPECS.md` §2.

## 3. Chains — PARTIAL (wrong type in hand), link chain BUILD
- File: `parts/chain_jeff_hardy.glb` (139 KB, clean mesh-only re-export)
- Mesh: `M_Chain`, 1,889 verts / 2,405 tris, 0.187 × 0.199 × 0.125 m.
  Render-verified: it is a BALL-CHAIN NECKLACE with a large "H"
  (Hardy Boyz) pendant — not a link chain, and it is neck-worn.
- Source: extracted from
  `joemashups-convert-wave3e/converted-textured/jeff_hardy_default.glb`.
- License: game-mod-derived (as §2).
- Verdict: the ball-chain strand is real chain geometry and can serve
  as a fallback (pendant deleted, strand re-laid), but the concept art
  shows LINK wallet chains on both hips. No link-chain mesh exists in
  any scanned GLB, and Poly Haven has no chain (only a pull-chain
  light socket). Build the link chain — see `BUILD_SPECS.md` §3.

## 4. Sunglasses — FOUND
- Primary: `parts/sunglasses_viscera.glb` (50 KB)
  - Mesh: `M_Glasses`, 963 verts / 1,182 tris, 0.178 × 0.164 × 0.037 m.
  - Render-verified: COMPLETE black sunglasses — two lenses, frames,
    temple arms. Very close to the Guy Hate concept art (black
    wraparound shades). Use as-is, re-parent to the head.
  - Source: `joemashups-convert-wave3d/converted-textured/gorgon_viscera_1999.glb`.
- Backup: `parts/sunglasses_bret_hart.glb` (6.9 KB)
  - Mesh: `M_Glasses`, 64 verts / 62 tris, 0.172 × 0.141 × 0.056 m.
  - Render-verified: a single dark wraparound visor strip (Bret's
    shades as one curved band, no separate lenses/arms). Cruder;
    use only if Viscera's doesn't fit.
  - Source: `joemashups-convert-wave3f/converted-textured/bret_hart_1997.glb`.
- Also exist (not extracted): `M_Glasses` in
  `gorgon_viscera_ministry.glb` and `bret_hart_wrestlemania_12_96.glb`.
- Lost mid-hunt: `scott_steiner_default.glb` (wave 3a, also had
  `M_Glasses`) — the entire `joemashups-convert-wave3a/` directory
  was deleted by another lane between the mesh scan (~14:05) and the
  extraction (~14:35). Recoverable from the repo (PR #222); the two
  extracted pairs above already cover the need.
- License: game-mod-derived (as §2).

## 5. Leather mask — DEFERRED to the Mankind base; fallback FOUND
- Stock audit (`bannon-2k26-stock-audit/coverage.json`, PR #234):
  Mick Foley char 144 STOCK, and per PR #234 all four personas are
  stock — Cactus Jack 245, **Mankind 246 (= Mangle)**, Dude Love 247
  (= Guy Hate). The Mankind base model (FitGirl unpack lane) should
  carry the leather mask. Per the task, no standalone mask hunt was
  run beyond a fallback.
- Fallback: `parts/mask_abyss_fallback.glb` (346 KB, clean mesh-only
  re-export)
  - Meshes: `M_Mask` 3,557 verts / 5,003 tris + `M_Mask2` 96 verts
    (red mouth detail), 0.177 × 0.253 × 0.252 m.
  - Render-verified: full black mask with eye holes, side straps,
    red mouth grille. Usable as-is if the Mankind base arrives
    mask-less (retexture brown + stitch detail per `BUILD_SPECS.md` §5).
  - Source: `joemashups-convert-wave3b/converted-textured/abyss_default.glb`.
  - Other mask meshes in hand (not extracted): Muta `M_Mask`/`M_Mask2`,
    Penta `M_Mask`.
- License: game-mod-derived (as §2).

## 6a. Studded leather vest — BASE FOUND, studs + leather BUILD
- File: `parts/jacket_cactus_nowayout.glb` (345 KB, clean mesh-only
  re-export)
- Mesh: `M_Jacket`, 4,395 verts / 7,571 tris, 0.575 × 0.472 × 0.823 m.
- Render-verified: a SLEEVELESS red/black flannel vest — button
  front, collar, chest pockets. Right topology for the studded
  leather vest (front opening, collar, pockets); needs a black
  leather retexture + instanced studs. See `BUILD_SPECS.md` §6a.
- Source: `bannon-mangle-customize/base/cactus_jack_nowayout.glb`.
- Other jacket meshes in hand (not extracted): Jericho WM28, Sting
  (×7), Animal, Ric Flair, CM Punk, Titus suit, Viscera (`M_Jacket` +
  `M_Jacket1`), Muta (`M_Jacket2`).
- License: game-mod-derived (as §2).

## 6b. Torn suit (Mangle) — NOT FOUND as a part
- No torn-suit mesh exists in any scanned GLB. The closest suit is
  `titus_oneil_suit.glb` (`M_Jacket`, clean suit, not extracted).
- Expected source: the Mankind base model (char 246) — Mankind's
  stock attire IS the torn suit + shirt + tie. If the base arrives
  clean, build the tears — see `BUILD_SPECS.md` §6b.

## Rejected after visual check
- `parts/vest_lita.glb` (1.23 MB) — `M_Vest`, 14,371 verts. Render
  shows a PINK FUZZY CROP TOP (female-fit sports-bra style), not a
  vest. Kept in the parts dir for the record; DO NOT use as the
  studded vest. Source: `joemashups-convert-wave3e/.../lita_default.glb`.

## Searched, nothing usable (evidence)
- GitHub API repo search `barbed wire gltf OR barbed wire 3d model`:
  0 results. Broader `barbed wire`: 33 repos, none a usable model
  (recursion-schemes jokes, a DayZ mod's source, a Factorio mod, a
  Unity Area 51 game). `gh` CLI is not authed on this VM; the
  public API was used instead.
- Poly Haven API (full asset list, 2,391 assets): `barb` → only
  `BarberShopChair_01` (false positive); `wire` → chainlink fence +
  pliers; `chain` → pull-chain light socket + chainlink fence;
  `sunglass` → none; `spike` → no usable part. No barbed wire
  texture or model on Poly Haven.
- Sketchfab "Barbed Wire Fence" by Grishmanovskij Anton
  (https://sketchfab.com/3d-models/barbed-wire-fence-f323b78140bd4ceba2a34dfd3d4b473e,
  low-poly, GLB/FBX/OBJ) — download requires a Sketchfab login;
  not pulled (the no-login CC0/1DT parts already cover the need).
  Backup only.
- Quixel/Megascans — requires an Epic account; not attempted (same
  reason as Sketchfab).
- Workspace-wide grep for `barb` (text + filenames): only hits were
  the MDickie bats (§1d), memory snapshots, and unrelated
  (Barbados/Barbarian). No 2K19 `.yobj` sample, Tekken convert, or
  crowd file carries barbed wire.
- CAK catalogs (`bakedfile00/01/02/03/90`): only barbed entries are
  the 4118 bat + Barbed_Wire_Stop_02a arena prop (§1d).

## File manifest (`parts/`)
| File | Bytes | Mesh(es) | Tris | Status |
|------|-------|----------|------|--------|
| barbed_wire_coil_1designtool.glb | 334,004 | full fence set (11) | — | source set |
| barbed_wire_coil_1designtool_only.glb | 166,460 | coil | 1,616 | **USE — forearm/boot wrap** |
| barbed_wire_fence_grab3d.glb | 2,398,428 | fence body | 20,544 | source set (CC0) |
| barbed_wire_strands_grab3d.glb | 2,237,220 | 4 strands | 17,664 | **USE — CC0 strands** |
| barbed_wire_strands_1designtool.glb | 143,724 | strand-1..4 | 1,408 | USE — clean strands |
| chain_jeff_hardy.glb | 138,920 | M_Chain | 2,405 | fallback (ball chain + pendant) |
| jacket_cactus_nowayout.glb | 345,360 | M_Jacket | 7,571 | **USE — vest base** |
| mask_abyss_fallback.glb | 346,196 | M_Mask, M_Mask2 | 5,131 | fallback mask |
| sunglasses_bret_hart.glb | 6,916 | M_Glasses | 62 | backup shades |
| sunglasses_viscera.glb | 50,176 | M_Glasses | 1,182 | **USE — Guy Hate shades** |
| vest_lita.glb | 1,226,572 | M_Vest | 27,684 | REJECTED (pink crop top) |
| wristband_cactus_base.glb | 134,072 | M_L_Wrist | 244 | **USE — spiked-band base** |

All extracted parts are clean mesh-only GLBs (no skeleton, no skins),
in original character space (Y-up, metres). Skinned v1 exports are
kept at `parts-hunt/skinned-v1/` for the record.

## Pipeline notes (for the customize lane)
- Blender 4.0.2 here has NO OpenImageDenoiser — Cycles renders must
  set `use_denoising = False` or they fail. EEVEE is broken (libEGL);
  use Cycles CPU. Env fixes per AGENTS.md (XDG_RUNTIME_DIR,
  LD_LIBRARY_PATH, xvfb-run).
- Blender's glTF importer spawns a phantom 2 m `Icosphere` mesh when
  importing the skinned 2K-converted GLBs, and ops-based
  select-all+delete does NOT remove it — use
  `bpy.data.objects.remove(o, do_unlink=True)`. This inflated
  render bboxes until diagnosed; all parts here are re-exported
  mesh-only so the customize lane will not hit it.
- Extract scripts: `parts-hunt/extract_parts.py` (v1),
  `extract_parts2.py` (v2), `grab3d_filter.py` (post removal),
  `clean_parts.py` (mesh-only re-export), `render_parts3.py`
  (proof renders, render_fixed.py framing).
- `joemashups-convert-wave3a/` was deleted mid-hunt by another lane
  (disk-clear suspected). Wave 3a GLBs survive in the repo (PR #222)
  and the Cactus pair survives in `bannon-mangle-customize/base/`.
