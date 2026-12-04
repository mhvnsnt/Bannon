# Bannon — WWE 2K quality bar, and making it phone / PWA-ready

Owner direction, 2026-11-22: the current rings/arenas are "okay but a lot aren't fully
correct". They gotta be **as good as the WWE 2K files — not any worse, just as good
quality — but made to work on phones and on the PWA web app**.

Owner correction, 2026-11-22 (applied throughout this study): **stop showing things
gray and without textures — stop showing untextured renders.** The texture bar is
part of the quality bar: 2K26 GLBs embed real JPEG/PNG textures; 2K19 GLBs have zero
embedded textures and render grey — that grey is NOT acceptable to show. **Every
render delivered must be textured from real sources first.**

Date: 2026-11-22. Method: measured the GLBs on disk in
`~/workspace/bannon-actual-arenas/glb/` (25 files, ~70 MB) and
`~/workspace/bannon-rings-6-8/glb/` (7 files, ~1.2 MB) with a Python glTF parser
(JSON chunk + BIN chunk, per-mesh tri/vert counts, embedded-image dimensions,
material/skin/joint counts, accessor bounding boxes). Numbers below are those
measurements, not the repo index. Prior plans read:
`bannon-617k-tris-plan.md`, `bannon-ring-kit-plan.md`, `bannon-tris-file-table.md`,
`bannon-crowd-plan.md`, `bannon-branding-measurements.md`,
`bannon-rings-6-8/INVENTORY.md`, `bannon-rings-6-8/REAL_SOURCES.md`.

**Addendum, same day (optimizer-trials lane):** the per-mesh dump the ring-kit
plan called "Step 0" is now done (see §1c — the `_rope_low` split and the
barricade's heavy meshes are named), and `tools/assets/optimize_gltf.cjs`
was run for real on copies in `/tmp/opt-test/` (toolchain installed fresh in
`/tmp/gltftools`: `@gltf-transform/*`, `sharp`, `meshoptimizer`; tool fetched
read-only from the repo). Results are in §4h. Originals were not modified.
One census-script bug was caught and fixed during this lane: the first
image-decode pass mis-read the BIN chunk length and reported the ring-mat GI
image (valid 64×64 JPEG) and both curved-barricade images (valid 1024×1024)
as 0-byte/unreadable. They are **not** broken — the corrected parse decodes
them. No other tri/geometry number was affected (those come from the JSON chunk).

## 0. The quality rule, stated once

A Bannon arena/ring piece is at 2K quality only when ALL of these hold:

1. **Real geometry** — converted from a real game file / real community model,
   not hand-built from parameters. Hand-built = stand-in, labelled as such,
   never presented as a real asset.
2. **Real textures, embedded** — colour + normal (+ emissive where the 2K file
   has one), at 2K resolutions (see §1). A file with 0 embedded images is
   **below the bar and must not be rendered/shown** until it is textured
   from a real source. Grey = not finished.
3. **2K scale, 1:1 metres** — mat top 1.067 m, posts ±2.943 m, ropes
   0.46 / 0.91 / 1.37 m, barricade ±6.2 / +8.6 / −8.5 m (see §1).
4. **Correct placement** — centred on the ring origin, mat top at the right
   height, ropes/posts/turnbuckles at the 2K positions, steps tall-end
   toward the ring centre.
5. **Phone/PWA-ready without dropping below the bar** — the look stays 2K;
   the cost is cut by decimation of invisible/over-tessellated geometry,
   texture compression, instancing and LOD — never by deleting the textures,
   the normal maps, or the visible detail (§4).

## 1. The 2K quality bar, measured from the 2K26 files

### 1a. 2K26 ring kit — the canonical ring (17 GLBs, reference set, measured here)

| Part | Tris (measured, this lane) | Meshes | Textures embedded (measured) | Materials / skins |
|---|---|---|---|---|
| `2k26_ring_mat.glb` | 464 | 2 | `ring_mat_color` 2048×2048 JPEG (305 KB) + `ring_mat_nrm` 2048×2048 PNG (4.87 MB) + GI 64×64 | 2 / 1 skin, 19 joints |
| `2k26_apron01.glb` | 3,648 | 2 | `apron_01_color` 2048×512 JPEG + `apron_01_nrm` 2048×512 PNG (2.14 MB) + GI 256×256 | 2 / 1 skin, 66 joints |
| `2k26_apron01_sd2024.glb` | 3,648 | 2 | colour 2048×2048 JPEG + normal 2048×512 PNG (2.14 MB) + GI 256×256 | 2 / 1 skin, 66 joints |
| `2k26_rope.glb` | **4,145** | 2 | `rope_color` 512×256 JPEG + normal 512×256 PNG (327 KB) | 1 / 1 skin, **26 joints** |
| `2k26_barricade_modern_led.glb` | **48,448** | 24 | 6 images: colours 512² / 2048² / 1024² JPEG + normals 512² / 2048² (5.67 MB) / 1024² PNG | 3 / 0 skins |
| `2k26_turnbuckle.glb` | 842 | 1 | colour 512×512 JPEG | 1 / 1 skin, 3 joints |
| `2k26_turnbuckle_cover.glb` | 346 | 1 | colour 512×512 JPEG + normal 512×512 PNG (596 KB) | 1 / 1 skin, 2 joints |
| `2k26_led_corner_post.glb` | **3,876** | 4 | LED bulb colour/normal/emissive 256² + post colour/normal 1024×512 + CAA 32×32 | 3 / 1 skin, 5 joints |
| `2k26_corner_post.glb` | 2,728 | 1 | colour 512×512 JPEG | 1 / 1 skin, 2 joints |
| `2k26_led_apron.glb` | 432 | 4 | LED display 256² + bulb colour/normal/emissive 256² + CAA 1024×512 | 3 / 1 skin, 2 joints |
| `2k26_floor.glb` | 1,197 | 15 | 6 images: 1024² colour/normal/emissive, diamond plate 1024² | 4 / 0 skins |
| `2k26_floor_mattress.glb` | 1,003 | 22 | **0 images** (flat material only) | 1 / 0 skins |
| `2k26_titantron.glb` | 364 | 4 | 7 images: metal 1024² colour/normal, tron 1024², LED emissive 1024², CAA 1024×512 | 4 / 0 skins |
| `2k26_arena_chair.glb` | **632** | 4 | colour 512×512 JPEG + normal 512×512 PNG (414 KB) | 1 / 0 skins |
| `2k26_stadium_chair.glb` | **212** | 3 | colour 512×256 JPEG + normal 512×256 PNG (248 KB) | 1 / 0 skins |
| `2k26_barricade_full_a/b.glb` | 38 / 40 | 1 | LED bulb colour/normal/emissive 256² | 1 / 0 skins |

**What makes them that quality — the bar, per part:**

- **Every visible part carries colour + normal maps.** The normal maps are
  where the surface detail lives (canvas weave on the mat, diamond plate on
  the floor, LED bulb relief on the barricade). Deleting a normal map to save
  bytes is a visible quality drop, not a free win — compress it instead (§4).
- **Texture resolutions are part of the spec, not decoration:** mat 2048²,
  apron 2048×512, barricade straight panel 2048², titantron 1024², rope
  512×256, turnbuckle/cover 512², LED bulb 256². A re-made texture at a lower
  resolution than this is below the bar unless the phone budget forces it
  and the look-check passes (§4).
- **Emissive maps where the part glows:** LED barricade / LED apron / LED
  posts / titantron all carry an emissive texture + `emissiveFactor`. A
  flat-colour LED panel is not 2K quality — it is a missing emissive.
- **Skinning is part of the geometry:** apron 66 joints, rope 26 joints
  (25 bones + root), mat 19 joints, turnbuckle 3, cover 2, LED posts 5.
  Any decimation must carry JOINTS_0/WEIGHTS_0 through (meshopt simplify,
  `lockBorder: true`, fingerprint verify — see the ring-kit plan). A
  decimation that drops skinning drops the part below the bar.
- **Scale, measured (accessor bboxes, this lane):** mat 5.959×5.959 m,
  top 1.067 m; apron 5.774×1.092 m per side; LED apron 0.144×1.056×5.560 m;
  rope span 5.032 m, Ø 0.032 m; barricade 12.438×1.101×17.361 m;
  titantron face 19.544×5.954 m; floor 70.4×115.444 m; turnbuckle cover
  0.249×0.231×0.253 m. Posts ±2.943 m, rope heights 0.46/0.91/1.37 m
  (from `BANNON_RING_2K.html`, verified by the 68/68 truth harness).
- **Placed ring total, recomputed from the measured reference set:**
  rope 12×4,145 = 49,740 + barricade 48,448 + turnbuckles 12×842 = 10,104 +
  covers 12×346 = 4,152 + LED posts 3,876 + LED apron 4×432 = 1,728 +
  mat 464 + floor 1,197 + mattress 1,003 + titantron 364 = **121,076 tris /
  ~135 meshes** (default LED, file tris × placement). The ring-kit plan's 120,080 was borrowed
  from the re-converted index set; the measured reference set is **996 tris
  heavier**, and per-file discrepancies exist (see §1c).
- **Rendered placed total (after the brick's `dress()` removals, §1c):
  119,360 tris.** `dress()` strips GI proxies, `_caa_scroll` overlays and
  `_rope_low` before assembly, so 1,716 file tris never render. 119,360 is the
  number decimation targets must be measured against, not 121,076.

### 1b. 2K19 arena shells — real geometry, zero textures: BELOW the bar as shown

| File | Tris | Meshes | Materials | Skins / joints | Images |
|---|---|---|---|---|---|
| `arstadium00029.glb` (RAW) | 162,604 | 216 | 216 | 18 skins / 27 joints | **0** |
| `arstadium00022.glb` (SmackDown) | 162,603 | 215 | 215 | 18 / 27 | **0** |
| `arstadium00011.glb` (WrestleMania bowl) | 24,557 | 148 | 148 | 12 / 12 | **0** |
| `arfloor00062.glb` | 78,380 | 75 | 75 | 11 / 29 | **0** |
| `arentrance00105.glb` | 83,244 | 77 | 77 | 22 / 40 | **0** |
| `arentrance00018.glb` (NXT) | 60,852 | 74 | 74 | 12 / 48 | **0** |
| `arceilinglight00007.glb` | 116,237 | 57 | 57 | 31 / 52 | **0** |

- **Why they render grey:** 0 embedded images in every one. The geometry is
  real 2K19 geometry — the bowl, the floor, the entrance, the lighting truss
  are all real shapes at real scale (stadium bbox 172×54×206 m) — but with no
  textures they read as grey clay. **Per the owner's correction, do not show
  these renders again until they are textured from a real source.**
- **Where the textures are:** 2K19 PAC texture files (the 2K19 teardown has
  the textures; the GLB conversion dropped them). The fix is to re-attach
  the real 2K19 textures (or the 2K26 equivalents where the surface is the
  same), not to hand-paint new ones. Until then: **no render, no show.**
- **Other 2K19 problems, separate from texture:** 148–216 meshes/materials
  per shell (one material per mesh — a draw-call problem on phone, §4),
  11–31 skins per shell (the arena is skinned — bake to static, §4), and
  the ceiling light alone is 116,237 tris (bigger than the whole placed
  2K26 ring). The 2K19 shells are the heaviest thing in the arena set and
  the least finished.

### 1c. Reference set vs index set — the numbers drift, and the per-mesh dump is now done

Measured reference-set tri counts differ from `assets/models/2k26/index.json`
(re-converted set) on: rope **4,145 vs 4,064 (+81)**, LED corner post
**3,876 vs 3,852 (+24)**, arena chair **632 vs 352 (+280)**, stadium chair
**212 vs 152 (+60)**. The index-borrowed placed total (120,080) therefore
**understates** the reference placed total (121,076). Any decimation target
computed from the index must be re-based on the measured reference manifest
before it is claimed.

**Per-mesh dump of the reference set (done this lane — the ring-kit plan's
Step 0, previously un-done):**

| File | Meshes (rendered / removed by `dress()`) |
|---|---|
| `2k26_rope.glb` | `_rope` **4,064** / `_rope_low` 81 removed. The `_rope_low` question is closed: it is 81 tris, not the driver — the rope's 4,064 is one mesh, a 32 mm tube at ~10× an 8-sided tube with one ring per bone (~400 tris). |
| `2k26_ring_mat.glb` | `_ring_mat` 232 / `GI_Mat` 232 removed |
| `2k26_apron01.glb` (+ SD2024, same split) | `M_apron_01` 1,824 / `M_apron_GI_Bake` 1,824 removed |
| `2k26_led_apron.glb` | `_LED_Apron` 300 + `_movie_810/811` 44+44 / `_caa_scroll` 44 removed → 388/side |
| `2k26_led_corner_post.glb` | `LED_Corner_Post` 3,756 + `_movie_817/818` 48+48 / `_caa_scroll` 24 removed → 3,852 |
| `2k26_floor.glb` | 1,029 after `GI_Proxy` 168 removed (15 meshes, `_ar_ground*` 8–204 tris each, `Stage` 314, `Carpet02` 204) |
| `2k26_titantron.glb` | 220 after `GI_Proxy` 72 + `_caa_scroll` 72 removed |
| `2k26_barricade_modern_led.glb` | All 24 meshes render, no GI. No single driver: `polySurface52` 5,698, `Straight_Barricade_Steel1` 5,394, `Straight_Barricade_Steel` 4,650, `_Barricade_i` / `_Barricade_i1` 4,558 each, then 3,302 / 3,098 / 3,098 / 1,552 / 1,552 / 1,546 and smaller. The LED look is texture + geometry (bulb strips are meshes). |
| `2k26_arena_chair.glb` | `_arena_chair_high` 352 + middle 148 + low1 112 + low2 20 = 632 (the index's 352 is only the high mesh) |
| `2k26_turnbuckle_cover.glb` | `_tb_cover` 346, single mesh |

Rendered placed ring (default LED), from the dump: mat 232 + LED apron
388×4 = 1,552 + LED posts 3,852 + turnbuckles 842×12 = 10,104 + covers
346×12 = 4,152 + rope 4,064×12 = 48,768 + barricade 48,448 + floor 1,029 +
mattress 1,003 + titantron 220 = **119,360 tris / ~114 meshes**. Fabric
variant rendered: 125,416 (LED aprons → fabric 1,824×4). Classic posts
rendered: 126,908 (LED 3,852 → classic 2,728×4). LED stays the cheaper default.

### 1d. What 2K does that Bannon must copy (the quality recipe)

- **One hero texture per surface, high-res, plus a normal map.** Not a flat
  colour. Not a procedural gradient.
- **Emissive for anything that lights up** (LED apron, LED posts, LED
  barricade, titantron, tron).
- **Skinning on anything that moves** (ropes, apron, mat, turnbuckles) —
  and the skin survives optimisation.
- **Real scale, real placement** — every part measured in metres from the
  game files, not eyeballed.
- **The arena is a set of pieces, not one blob:** mat, apron, posts,
  turnbuckles, ropes, barricade, floor, tron are separate GLBs with
  separate materials, so each can be swapped, re-skinned, decimated and
  LOD'd independently. Bannon's arena-piece model must stay that way.

## 2. Audit — what is below 2K quality, and what exactly is wrong

### 2a. Hand-built six/eight-sided rings — below the bar (stand-ins, correctly labelled)

| GLB | Tris | Images | Materials | Bbox (measured) | Verdict |
|---|---|---|---|---|---|
| `sixsided_aaa.glb` | 864 | **0** | 6 flat `baseColorFactor` only | 6.369×2.536×5.361 m, x −3.095…+3.274 (centre off +0.09 m) | HAND-BUILT STAND-IN |
| `sixsided_impact.glb` | 864 | **0** | 6 flat colours | same | HAND-BUILT STAND-IN |
| `sixsided_bannon.glb` | 864 | **0** | 6 flat colours | same | HAND-BUILT STAND-IN |
| `eightsided_ring.glb` | 1,140 | **0** | 6 flat colours | 10.034×2.587×9.803 m, x −4.902…+5.132 (centre off +0.23 m) | HAND-BUILT STAND-IN |
| `eightsided_cage.glb` | 660 | **0** | 6 flat colours, fence alpha 0.45 | 10.034×3.467×9.803 m, same x offset | HAND-BUILT STAND-IN |
| `faceclub_ring.glb` | 864 | **0** | 5 flat colours | 9.93×2.57×8.6 m | HAND-BUILT from real parameters (Def Jam ring is procedural code, no stored mesh) |

**What is not fully correct, per item:**

1. **No textures at all.** 0 embedded images, 0 normal maps, 0 emissive
   maps. The mat is a single flat yellow / blue / dark colour; the ropes
   are a single flat colour; the apron has no art, no logo, no canvas
   weave. Against §1a, this is the single biggest quality gap — it is
   exactly why they read as "made by hand" and "not good enough". A flat
   `baseColorFactor` is not a texture.
2. **No skinning.** 0 joints on every one. The 2K rope is a 26-joint skinned
   span; these ropes are rigid tubes. They cannot bow, whip, or be posed
   from the live rope chains — the visual rope and the physics rope will
   disagree, or the rope stays frozen while the chains move.
3. **Wrong / inconsistent scale.** The six-sided stand-ins are 6.369 m wide
   (corner-to-corner) — the TNA/AAA six-sided ring is 18 ft / 5.486 m
   corner-to-corner, 2.7432 m/side. The stand-ins are ~0.9 m too wide and
   their mat is at the wrong height relative to the 2K ring (mat top is
   not 1.067 m in the file's own frame — the bbox starts at y=0, i.e. the
   mat top is baked into the geometry, not placed at 1.067 m by the
   loader). The eight-sided rings are 10.034 m wide vs the UFC 9.144 m
   corner-to-corner they claim. The cage fence is 2.40 m tall in the
   stand-in vs the Bannon spec 1.753 m / UFC regulation 1.676 m.
4. **Off-centre.** The six-sided bbox is centred at x ≈ +0.09 m, the
   eight-sided at x ≈ +0.23 m (steps extend one side). A ring that is not
   centred on the origin will not line up with the posts, the ropes, the
   barricade, or the cameras.
5. **Rope heights are TNA, not 2K** (0.508/0.965/1.422 m vs 0.46/0.91/1.37 m)
   — up to 5 cm off the 2K ropes the chains build. Either build the chains
   at TNA heights or rescale the ropes; record which.
6. **Turnbuckle pads / apron art / barricade are missing as pieces.**
   The stand-ins bake the whole ring into 6 meshes; there is no separate
   turnbuckle, apron, barricade, or floor piece to swap, re-skin, or LOD.
   That breaks the §1d piece model.

**Fix, in order (real sources first, per REAL_SOURCES.md):**
- Replace the six-sided stand-ins with the **real TNA ring** (PHM decode,
  Ghidra on the VM — geometry locked, 160 TIM textures already decoded as
  real PNGs) or the **real ChucketCharls64 mod** (owner call, $5/mo Patreon
  — do not bypass). Until either lands, the stand-ins stay labelled and
  **are not shown as finished renders**.
- Replace the eight-sided cage with the **real Sketchfab MMA Octagon**
  (wesamtufail, CC-BY, 3.7k tris — needs a free Sketchfab login, browser
  task), rescaled to 9.144 m / fence 1.753 m, re-skinned to OCTAGON canon.
- The eight-sided **roped** ring has no real source anywhere found — it
  stays hand-built and labelled Bannon-original, but it still needs
  textures (real 2K26 rope/apron/mat textures, §3), skinning (26-joint
  rope spans, §3), centring, and the 2K scale fix before it is shown.
- Texture every stand-in that remains, from real sources only: TNA TIM
  PNGs for the six-sided mat/apron/turnbuckles, 2K26 rope/apron/mat
  textures for the eight-sided ring, 2K26 LED/barricade textures for the
  cage panels. No hand-painted textures.

### 2b. Def Jam Face Club arena — real geometry, untextured: below the bar as shown

- `faceclub_arena.glb`: **7,719 tris, 8 meshes, 1 material, vertex colours
  only (COLOR_0), 0 images.** The geometry is real (converted from
  `model.arena` DJARENA1 via `vendetta_arenas.cpp`) — that part is at the
  bar. The texture part is not: the real textures exist as `@22BE.png`
  (512×512, Def Jam SOUTH hexagonal mat logo) and `@23F7.png` (768×768,
  tiled floor with hex ring shadow), but they are **not yet mapped** —
  the recomp maps textures by GS slot, not by filename, and
  `djarena_to_glb.py` drops the batch material field.
- **Fix:** read the batch material slots from `faceclub_batches.pkl`, match
  to GS addresses 0x22BE / 0x23F7, split into one material per GS texture,
  embed the PNGs, re-render and verify by eye (SOUTH logo on the mat,
  tiled floor with hex shadow on the floor). Do not guess the mapping from
  filenames. Re-skin the Def Jam SOUTH logo to Bannon canon before it
  ships as a Bannon arena (per the rebrand direction), or keep it labelled
  as the Def Jam original. **Do not show the Face Club renders again until
  this mapping is done** — the grey/vertex-colour renders already shown
  are the "okay but not fully correct" ones the owner flagged.
- Scale: Face Club keeps its **authentic** scale (side 4.041 m,
  corner-to-corner 8.083 m, mat 1.05 m, ropes 1.36/0.88/0.40 m) — do not
  rescale real geometry. Gameplay adaptation is DJV_SCALE ×1.20, labelled
  as such. Correction to the earlier claim: Face Club is materially bigger
  than TNA dimensions (side 4.041 m vs 2.743 m) — the "agrees with TNA"
  claim was wrong.

### 2c. Bannon's own ring — below the bar

- `bannon_ring.glb`: **11,610 tris, 60 meshes, 8 materials, 0 images.**
  Flat colours only. Bbox **7.1×6.7×5.1 m, centred at the origin with
  y −3.35…+3.35 m** — a ring that is 6.7 m tall in its own frame is not
  placed at 2K scale (a 2K ring is ~1.4 m from floor to post top, mat top
  1.067 m). Either the file's frame is wrong or it was built around a
  different origin; either way it does not drop into the 2K placement
  (posts ±2.943 m, ropes 0.46/0.91/1.37 m) without a re-frame.
- **Fix:** re-frame to the 2K origin (mat top 1.067 m, centred), texture
  from the real 2K26 kit textures, and split into the §1d pieces
  (mat / apron / posts / turnbuckles / ropes / barricade). Or retire it in
  favour of the 2K26 kit as the canonical four-sided ring and keep the
  Bannon ring as a canon reskin of that kit, not a separate geometry.

### 2d. 2K19 shells — below the bar as shown (see §1b)

- Real geometry, 0 textures, 148–216 meshes/materials each, 11–31 skins
  each, ceiling light 116,237 tris. **Do not show again until textured.**
  Texture source: the real 2K19 PAC textures. Also: bake the skins to
  static, merge materials, decimate the ceiling light (see §4).

### 2e. What IS at the bar already

- **The 2K26 ring kit itself** (17 GLBs, §1a) — real geometry, real
  textures, real scale, real skinning. This is the canonical ring
  everything else scales to. It is the only ring in the set that is
  already at 2K quality. Its problems are phone-cost problems (§4), not
  quality problems.
- **Face Club arena geometry** (7,719 tris, real) — quality geometry,
  missing only the texture mapping (§2b).
- **TNA TIM textures** (160 real PNGs) and **2K26 weapon `.mcd` meshes**
  (13) — real sources in hand, waiting for their geometry to land.

## 3. The correction plan — per part: 2K bar, current state, fix

| Part | 2K quality bar | Current state | Fix (exact) |
|---|---|---|---|
| 2K26 ring kit (4-sided) | §1a: colour+normal+emissive, skinned, 1.067 m mat | AT BAR (121,076 tris placed, measured) | No quality fix. Phone-cost fix only (§4). Re-base targets on the measured 121,076, not the index 120,080. |
| Six-sided ring | Real TNA/ChucketCharls64 geometry + real TNA textures + 2K scale + skinned ropes | 864-tris flat-colour stand-in, 0 textures, 0 joints, 0.9 m too wide, off-centre +0.09 m | Replace with TNA PHM decode (VM/Ghidra) or ChucketCharls64 mod (owner call). Interim: texture from TNA TIM PNGs, add 26-joint rope spans, centre, rescale to 5.486 m corner-to-corner / mat 1.067 m. Label stand-in until replaced. |
| Eight-sided cage | Real MMA octagon (Sketchfab CC-BY 3.7k tris) + real textures + 9.144 m / fence 1.753 m | 660-tris flat-colour stand-in, fence 2.40 m, off-centre +0.23 m | Download MMA Octagon (free Sketchfab login, browser task), rescale fence 2.40→1.753 m, re-skin to OCTAGON, centre. |
| Eight-sided roped ring | 2K-quality ropes/apron/mat textures + skinned ropes + 9.144 m | 1,140-tris flat-colour stand-in, 0 textures, 0 joints, 10.034 m wide | No real source — Bannon-original, labelled. Texture from real 2K26 textures, add 26-joint rope spans, centre, rescale to 9.144 m. |
| Face Club arena | Real geometry + mapped GS textures (@22BE mat logo, @23F7 floor) + authentic scale | Real geometry, 1 vertex-colour material, 0 images, unmapped | Map GS slots → textures (§2b), embed PNGs, re-render, verify by eye. Re-skin SOUTH logo to Bannon canon or label as Def Jam original. |
| Face Club ring | Real parameters (procedural in Def Jam) + real textures | 864-tris flat-colour rebuild, 0 textures | Texture from the Face Club / TNA texture sets; keep authentic scale (8.083 m corner-to-corner). |
| Bannon's own ring | 2K kit quality, 2K scale, textured pieces | 11,610 tris, 60 meshes, 0 textures, bbox 6.7 m tall, wrong frame | Re-frame to 2K origin, texture from 2K26 kit, split into pieces — or retire in favour of the 2K26 kit as the canonical ring. |
| 2K19 shells (RAW/SD/WM/NXT) | Real geometry + real 2K19 textures + baked static + merged materials | Real geometry, **0 textures**, 148–216 materials, 11–31 skins, ceiling 116k tris | Re-attach real 2K19 PAC textures first (no render until then). Then bake skins, merge materials, decimate ceiling (§4). |
| Titantron / stage / ramp | 2K26 tron 19.544×5.954 m, colour+normal+emissive 1024² | 2K26 tron GLB is AT BAR (364 tris, 7 images). Stage/ramp from 2K19 entrances are untextured (see 2K19 shells) | Tron: no fix. Stage/ramp: texture from the 2K19/2K26 entrance textures before showing. |
| Announce table | 2K26 `.mcd` props (0006 table + 0007 cover, separate meshes) + 1024×256 canvas, 240×75×76 cm slot default | Bannon UE slot default only; `.mcd` meshes not extracted to GLB yet | Extract bakedfile01 with Aurora → `tools/mcd2glb/mcd.py` → `measure_glb.py` → decode PropConfig.jsfb (see the announce-table note). Quote 240×75×76 as "Bannon UE slot default", never as "2K26 mesh measured", until that step runs. |
| Crowd | 2K-style: articulated near fans, impostors far, instanced, 32 draw calls | Procedural fans on real 2K19 bowl profiles; FIX 3 (110 tris/fan) unverified; no impostor code exists | See §4 + the crowd plan. Do not show a grey crowd either — fans need the 24-colour shirt palette + pattern atlas, not flat grey. |

## 4. Phone / PWA-ready WITHOUT dropping below 2K quality

### 4a. The budget (measured, from the 617k plan — do not exceed it)

- **Current measured phone state:** 617,185 tris / 77 skinned (Wave 5,
  412×915 phone). Budget: **~150k tris total, skinned = wrestlers + ref,
  <60 shader programs** (hosted census: 75 programs — already over).
  Cut needed: ~467k (~76%). The stated 323k + 233k + 198k = 754k does
  **not** add up to 617k — do not allocate from 754k. Re-run
  `phone_play.cjs` first and read `census.groups` + `census.heaviest`;
  that is the only honest per-group breakdown.
- **Proposed allocation (to be reset from the fresh census):**
  fighters + ref 54k (18k each, `decimate_rigs.cjs --target 18000`) +
  ring kit ≤40k + Raw arena ≤30k + crowd ≤30k ≈ **154k** — already at
  budget with no slack for UI / props / stage. If the fresh census shows
  fighters are already low-poly in the phone run, reallocate that
  headroom to the ring/arena instead of cutting them further.

### 4b. Ring kit — cut cost, keep the look

| File | Now (placed, measured) | Phone target | How — without dropping quality |
|---|---|---|---|
| Rope (12 spans) | 49,740 (12×4,145) | **4,800** (400/span) | `optimize_gltf --mode=simplify --tris=400`, error 0.001, `lockBorder: true`, fingerprint verify (26 joints, 2 prims, `_root` identity). Fallback: procedural 8-sided rebuild, 25 rings, same bones. **Measured this lane (§4h): `--tris=1000` gives 980/span, not 400 — the 400/span target is NOT reached at error 0.001. Either accept ~980/span (11,760 total) or retry with a looser error / the procedural rebuild.** The per-mesh dump is done (§1c): `_rope_low` is 81 tris, so the rendered rope is 48,768 and the target does not change. |
| Barricade (modern LED) | 48,448 | **8,000** | `optimize_gltf --mode=simplify --tris=8000` — **only after the per-mesh dump names the heavy meshes**. Do NOT swap in `barricade_full_a/b` (38/40 tris) — those are a flat LED strip, not a barricade; swapping is a content change, not an optimisation. Colliders bake from the decimated mesh — playtest a body thrown into it (no tunnelling / phantom edge). **Measured this lane (§4h): `--tris=12000` gives 35,551, not 12,000 — the 8,000 target is NOT reached at error 0.001. The per-mesh dump is done (§1c): no single driver mesh, top mesh 5,698. Next: looser error, per-mesh simplify, or an instanced-segment rebuild.** |
| Turnbuckles (12) | 10,104 | 3,600 (300 each) | simplify, keep the small logo texture readable. |
| Turnbuckle covers (12) | 4,152 | 1,800 (150 each) | simplify. |
| LED corner posts | 3,876 | 2,000 | simplify only if needed; LED strips are the show. |
| LED apron / mat / floor / mattress / titantron | 1,728 / 464 / 1,197 / 1,003 / 364 | **keep** | Already small; mat and floor are colliders fighters stand on — do not decimate them. LED apron UVs are remapped by `applyScreenArt()` — decimation that moves its bounds moves the canvas. |
| **Ring total** | **121,076 file-placed / 119,360 rendered** | **~25k** | **Measured this lane (§4h): rope + barricade simplify at the tool's default error saves 49,905, taking the rendered ring 119,360 → 69,455 — not ~36k. The ~25k ring target needs the barricade at ~12k *plus* turnbuckle/cover/post cuts (§4h table). Turnbuckles/covers/posts are headroom, not the whole gap.** |

- **Mesh count does not fall with simplify** (primitive count preserved):
  the ring stays ~135 meshes. Draw-call / skinned-mesh reduction is a
  separate plan (fewer clones, merged static meshes, non-skinned rope) —
  do not claim a draw-call win from decimation alone.
- **Variants loaded but never placed cost load time, not drawn tris:**
  fabric apron ×4, classic posts ×4, `apron01_sd2024` (tri count in the
  reference set still unmeasured), chairs (never placed by the ring
  brick). Lazy-load or exclude them on phone; do not "fix" them by
  decimating.
- **Rapier:** `BPHYS.buildRingModel` bakes trimesh colliders from every
  mesh except InstancedMesh and `rope_*`. Rope decimation cannot break
  rope collision (chains own it) but can break visual–physics agreement
  (bone rest positions, `_root` identity, `rope_2k_*` naming). Barricade /
  turnbuckle / post / apron / mat decimation **does** change the collider —
  re-run `ring_2k_truth.cjs` (68/68) + `rope_2k_truth.cjs` + a live fight
  check after every decimation.

### 4c. Textures — the phone cost nobody budgeted

The 2K26 kit's embedded images are the biggest phone payload after the
geometry, and the normal maps dominate:

- `ring_mat_nrm` 2048×2048 PNG = **4.87 MB** (colour JPEG is 305 KB).
- Barricade straight-panel normal 2048×2048 PNG = **5.67 MB**.
- Apron normal 2048×512 PNG = 2.14 MB; LED post normal 1024×512 = 934 KB;
  floor diamond-plate normal 1024² = 1.96 MB; titantron metal normal
  1024² = 2.07 MB.
- Total embedded image bytes in the 17 kit GLBs (measured): ~30 MB of
  file, most of it normal-map PNGs. The 2K19 shells carry 0 bytes of
  texture — which is why they are grey, not why they are light.

**Phone/PWA texture rules (keep the look, cut the bytes):**

1. **`optimize_gltf --mode=texture --max=1024` on the shipped GLBs**
   (WebP, geometry untouched, safe on rigs). That is the tool that exists;
   **KTX2 is not wired** in it (WebP only) — either accept WebP or add a
   KTX2 pass as a separate item. Do not claim KTX2 until it is wired.
2. **Normal maps: downscale to 1024 max on phone, keep 2048 for
   desktop/Unreal.** A 2048² normal at phone screen size (412×915) is
   invisible detail at 4× the bytes. The mat and barricade normals are
   the first two to cut — together they are ~10.5 MB of PNG.
3. **Colour JPEGs stay** — they are already small (mat 305 KB, apron
   207 KB, barricade straight 147 KB). Do not downscale the colour below
   the §1a resolutions on the hero surfaces (mat, apron, tron) — the
   branding canvases (mat 1024×1024, apron 1024×256, tron 1024×512)
   are the floor, not the ceiling.
4. **Emissive maps stay at 256²** (LED bulb emissive is already 256², 3 KB)
   — they are cheap and they are the LED look.
5. **GI-bake proxies (`_GI_`, `_caa_scroll`, `_rope_low`) are removed by
   `dress()` already** — do not ship them to the phone at all; they cost
   download bytes for zero rendered pixels.
6. **PWA:** the PWA web app loads these GLBs over the network and caches
   them (service worker / deploy tree). Every new GLB dir must be added
   to **both** `tools/hosting/build_deploy_tree.py` WHOLE_DIRS and
   `scripts/bundle_apk_assets.cjs` in the same PR, or it 404s on phone/APK
   while working locally. **Deploy-list discrepancy, still open:**
   `WHOLE_DIRS` at head `eb352e4` is still just
   `["assets/moves/clips", "assets/mocap"]` — neither the 2K26 kit dir nor
   any rings dir is listed, despite HANDOFF/CLAUDE.md claiming "all six
   dirs" were added. The wiring patch adds the rings dir; the 2K kit gap
   is flagged, not fixed. Ship the phone GLBs as a **separate, decimated
   set** (e.g. `assets/models/2k26/phone/`), not as an overwrite of the
   full-quality reference set — desktop/Unreal keeps the full 2K files.
7. **Shader programs 75 → <60:** the census counts programs, not files.
   The 2K19 shells' 148–216 materials each are a program problem — merge
   materials when the shells are textured (one material per surface type,
   not per mesh). The hand-built rings' 5–6 flat materials each are cheap
   in programs but cost everything in look — merging them is not the fix;
   texturing them is.

### 4d. Arena shells (2K19) — phone plan

- **Bake the 23 skinned pieces to static** (curtains, cloth, LED rigs) —
  that alone takes skinned 77 → ~54. Baking loses their motion; accept
  as a phone trade-off, gate on look-check, keep full versions for
  desktop/Unreal.
- **Decimate the big static pieces** with `optimize_gltf --mode=simplify`
  (static, so `--mode=full` is also allowed): ceiling light 116,237,
  `fleetcenter_new` 43,092, fence 37,102, curtain 10,872, header 8,784 —
  mostly above/behind the fight camera. **Target: arena ≤30k tris,
  0 skinned.** Decimating ceiling/fence can open holes visible from high
  cameras — look-check from the broadcast camera and the high camera.
- **Drop or LOD anything never visible from the fight camera.** No LOD
  system exists in the game (`lod_chain.py` is generative-pipeline only,
  not wired in) — LODs must be built + wired, not assumed.

### 4e. Crowd — phone plan (from the crowd plan, unchanged)

- Crowd is instanced (32 instanced meshes, 0 skinned in the hosted
  census), so per-fan cost multiplies by fan count. FIX 3
  (~110 tris/fan, touch default low 1,500) is **unverified in the live
  brick** — measure per-fan tris from the next census, don't trust the
  bullet. Medium→low saves 339,368 tris at 227/fan, ~165,000 at
  110/fan. Far fans: impostors/billboards (~20 tris/fan) instead of
  articulated humanoids; near fans (r ≤ 16 m) stay articulated.
  **Target: crowd ≤30k tris.** No impostor/billboard code exists today —
  it must be built. And the crowd must be textured (24-colour shirt
  palette + 4×4 pattern atlas, 8 skin tones, 7 hair colours) — a grey
  crowd is the same failure as a grey arena.

### 4f. Fighters / ref — phone plan (unchanged from the 617k plan)

- `tools/assets/decimate_rigs.cjs --target 18000`, skinqa + validate,
  Toxin-vs-Locomotive probe, resolve the rope-skinned question with the
  owner (if "skinned = wrestlers + ref" is strict, the 12 skinned ropes
  must become segmented rigid meshes driven by the live chain transforms).
  Target: 2 fighters + ref ≤54k tris. Never decimate the whole
  80-attire library in one PR; do the match bodies first.

### 4g. The phone gate — prove it, don't claim it

1. Re-run `tools/harness/phone_play.cjs` on the hosted build (412×915),
   save `report.json`, read `census.groups` + `census.heaviest`.
2. Compare totals, groups, heaviest, draws/frame, shader programs,
   stick-control time, attacks-landing (Wave 5 baseline: 8.66 s to stick
   control, 4 tapped attacks hurt, 0 page errors).
3. Live phone look-check: ropes, LED apron, mat, crowd distance, tron —
   **textured, at 2K look, on the phone screen**. A phone render that
   looks grey, flat, or faceted fails the gate even if the tris are under
   budget.
4. **Do not merge on a local census alone** — the deploy tree only ships
   literally-named / listed folders, and the last two regressions were
   deploy-only (404s).

### 4h. Optimizer trials run this lane — measured, on copies, NOT shipped (addendum)

Tool: `tools/assets/optimize_gltf.cjs` (fetched read-only from the repo). The
`--mode=simplify` path **does** exist in the shipped file even though its usage
line only advertises `texture|full`: `MODE` is taken verbatim, and simplify runs
`dedup()` + `prune()` + `weld()` + `simplify({simplifier: MeshoptSimplifier,
ratio: TRIBUDGET/drawnTris, error: 0.001, lockBorder: true})` + WebP texture
compression, then re-reads the output and verifies joints/skins/anims/morphs/
nodes/prims. Files under the default `--min=1` MB are skipped — the rope
(0.51 MB) needed `--min=0`. Prior lanes noted 0 invocations of `--mode=simplify`
in the repo; that was not re-verified this lane (the repo code-search call
returned a validation error) — these are the first measured invocations in this
workspace, on copies in `/tmp/opt-test/` only. Originals were not modified.

| Trial (copy) | Command | Result (measured) | Verdict |
|---|---|---|---|
| Rope | `--mode=simplify --tris=1000 --min=0` | 0.51 → 0.15 MB (−70%); **4,064 → 980 tris/span** (file 4,145 → 1,061); 26 joints, 29 nodes, `JOINTS_0`/`WEIGHTS_0` preserved; `_rope_low` stayed 81 (removed by `dress()` anyway, so rendered 980/span). Rendered rope total 48,768 → **11,760** | ✅ PASS — first proven simplify on a skinned 2K26 part. Needs a textured look-check (bow at full whip) + `rope_2k_truth.cjs` + Rapier re-check before shipping. The §4b 400/span target was **not** reached at error 0.001. |
| Barricade modern LED | `--mode=simplify --tris=12000 --min=0` | 10.0 → 3.32 MB (−67%); **48,448 → 35,551 tris** (−27% geometry; most of the byte win is WebP textures); 24 meshes/nodes preserved; all 6 images present as WebP, all 3 materials keep colour+normal | ⚠ PARTIAL — the 12,000 target (and the §4b 8,000 target) were **not** reached at error 0.001. The error bound, not the ratio, is the limiter. |
| Ring mat | `--mode=texture --max=1024 --min=0` | 5.0 → 0.53 MB (−89%); tris unchanged 464; colour+normal → WebP 1024²; **GI texture (valid 64×64 JPEG) dropped** — GI material now has no base texture | ✅ PASS with a note — the GI mesh is removed by `dress()`, so no rendered loss; verify in the look-check. The drop itself is a tool defect to note (see titantron). |
| Fabric apron | `--mode=texture --max=1024 --min=0` | 2.4 → 0.26 MB (−89%); tris unchanged 3,648; colour/normal 2048×512 → WebP 1024×256; all 3 images kept | ✅ PASS |
| Titantron | `--mode=texture --max=1024 --min=0` | 2.6 → 1.13 MB (−56%); tris unchanged 364; **Stage_Tron_01 baseColorTexture silently dropped (the tron screen image is gone from the file) and `caa_ptn_1` base texture dropped**; tool reported success | ❌ DO NOT SHIP — the tool's verify only checks that *some* texture survives, not that every material kept its slots. Caught by a per-material texture-slot diff (JSON dump, not the tool's output). Needs a tool fix or a per-slot hand pass. |
| LED corner post | `--mode=texture --max=1024 --min=0` | **REJECTED by the tool's own verify** (primitive count 4 → 3); original kept | ⚠ SAFE FAILURE — texture mode is not safe on all files; the verify step saved it. Investigate which primitive `prune()` dropped before retrying. |
| RAW shell `arstadium00029` | `--mode=simplify --tris=30000 --min=0 --dry` | **REJECTED** (renderable nodes 216 → 201 — `prune()` drops nodes in simplify mode too); original kept, 0 bytes saved | ❌ FAIL — this tool cannot simplify the 2K19 shells as-is. Bake skins to static first, fix `prune()`, or decimate per-part with `decimate_mesh.cjs`. |

**What the measured trials buy (rendered tris, file-level — not a phone saving):**

| Change | Before | After (measured) |
|---|---|---|
| Rope simplify → 980/span | 48,768 | **11,760** (−37,008) |
| Barricade simplify → 35,551 | 48,448 | **35,551** (−12,897) |
| Rope + barricade together | 97,216 | **47,311** → ring rendered **119,360 → 69,455** |
| + turnbuckles 842→250, covers 346→150, LED posts 3,852→1,200 (targets, NOT run) | 18,108 | ~6,000 → ring ~57,347. Still over any ≤40k ring target. |
| + barricade at 12k (target, NOT measured) | — | ring ~33,796 — under 36k. **The whole ring budget hinges on the unproven barricade 12k.** |

**Revised phone allocation (from the measured ring, replacing §4a's 154k
allocation, which is already over budget before UI/props):** fighters+ref
≤54k + ring ≤36k + arena ≤25k (stretch) / ≤30k (accept) + crowd ≤25k +
UI/props/slack 10k = **150k at the stretch arena target, 155k at the accept
target — over by 5k, take it from the crowd or the arena, not the ring.**
No saving above is a measured phone saving: no fresh `phone_play` census was
run this lane, and no renders are delivered with this report (per §0.1) —
the look-checks are still owed.

## 5. What is still not done / blocked / owner decisions

- **Per-mesh dump of the reference ring set** (Step 0, ring-kit plan) —
  **DONE this lane (§1c).** Rope `_rope_low` = 81 tris, barricade heavy meshes
  named, `apron01_sd2024` confirmed same 1,824/1,824 split as bf01. No longer blocking.
- **Barricade to 12k / rope to 400/span — UNPROVEN.** Measured floors with the
  current tool at error 0.001 are barricade 35,551 and rope 980/span (§4h).
  Try error 0.01, per-mesh simplify, or an instanced-segment rebuild. The
  ring's ≤36k budget hinges on the barricade 12k.
- **Optimizer defects found this lane (§4h):** titantron texture pass silently
  drops the screen texture (do not ship); LED corner post texture pass is
  rejected by the tool's own verify; RAW shell simplify is rejected
  (nodes 216 → 201). All three need a fix or a different tool before those
  files are optimized.
- **Fresh `phone_play` census** — no Wave 5 `report.json` in the repo;
  323k/233k/198k do not sum to 617k. Blocks every budget claim.
- **Face Club texture mapping** (§2b) — GS-slot match, not run (needs a
  VM / go-ahead lane; a tool result in the REAL_SOURCES lane failed an
  execution-risk check and that lane did no processing).
- **TNA PHM decode** — Ghidra on the VM against `TNAPOV.ELF`; the single
  highest-value real six-sided geometry still locked. Fallback: PCSX2 +
  Ninja Ripper frame capture.
- **Sketchfab downloads** — MMA Octagon (wesamtufail, CC-BY, 3.7k tris),
  WWE Raw Ring (FoxnomBoy, CC-BY, 15.5k tris) — need a free Sketchfab
  login, browser task (parent lane).
- **`.cak` extraction lane** — Rev Chamber first, then HIAC → TLC →
  WM42/20/30 → Colosseum → ERAS resume (`curl -C -`, ~1.06 GB left).
  Aurora CAK Foundry on the VM.
- **2K19 texture re-attach** — the PAC textures for the shells; no lane
  has done it yet. Until it is done, the shells stay unshown.
- **Hex scale — blocking owner decision:** true 18 ft hex does not contain
  the 7×5 m gameplay rect (rect corner 4.30 m vs hex apothem 2.376 m).
  Options: scale ×1.75 (31.5 ft), ×1.20 (DJV), or shrink the gameplay
  rect. Recommendation: ship two variants (true-scale authentic +
  ×1.75 playable) rather than one silent compromise.
- **ChucketCharls64 six-sided mod — owner call:** $5/mo Patreon + Discord.
  Do not bypass, do not buy unasked.
- **Deploy-list gap** (§4c.6) — 2K26 kit dir not in WHOLE_DIRS; rings dir
  only in a draft patch, not pushed.
- **Rope-skinned question** — owner call before building the segmented-rope
  version (§4f).
- **No LOD system, no impostor code, no KTX2** — all three must be built /
  wired; none exists today. Do not claim any of them as done.

## Sources (measured this lane, plus the prior plans)

- GLB measurements, this lane: `bannon-actual-arenas/glb/` (25 files) and
  `bannon-rings-6-8/glb/` (7 files) — tri/vert/image/material/skin/joint
  counts, embedded-image dimensions, accessor bboxes. Placed ring total
  recomputed from the measured reference set: **121,076 tris**.
- `bannon-617k-tris-plan.md` — Wave 5 census 617,185/77, budget ~150k /
  <60 programs, allocation, tools, risks.
- `bannon-ring-kit-plan.md` — per-file ring targets (rope 400/span,
  barricade 8,000, turnbuckle 300, cover 150, posts 2,000), Rapier
  collider rules, verification gates, per-mesh dump Step 0.
- `bannon-tris-file-table.md`, `bannon-crowd-plan.md` — per-GLB table,
  crowd FIX 3 / placement / impostors.
- `bannon-branding-measurements.md` — branding canvases (mat 1024×1024,
  apron 1024×256, tron 1024×512, LED apron 1024×256, turnbuckle 512×512,
  announce table 1024×256, floor 1024×1024, barricade 1024×768).
- `bannon-rings-6-8/REAL_SOURCES.md` — real-vs-hand-built audit, Face Club
  texture identification (@22BE mat logo, @23F7 floor tile), Sketchfab
  sources, scale reconciliation, execution-risk note.
- `bannon-rings-6-8/INVENTORY.md`, `bannon-actual-arenas/INVENTORY.md` —
  prior inventories and render lists.
