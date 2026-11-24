# Bannon — Lane B: GEOMETRY / RENDER census

- Date: 2026-11-23
- Question: why is the live game at <1–2 FPS on the phone?
- Method: read the live build, don't guess. Live HTML fetched by curl from
  `http://132.145.194.139/bannon/BANNON_v150.html` (5,614,597 B,
  sha256 `cb20104b…`, last-modified 2026-11-22 16:49:46 GMT — the same build
  the 2026-11-23 00:04Z census snapshot recorded). GLB tri counts measured
  from the GLB accessors in `~/workspace/bannon-actual-arenas/glb/` and from
  the two fighter GLBs downloaded from the live host. Crowd per-fan tris
  computed with the live vendored THREE r128 itself.
- Labels: **measured** (counted from a file / the live code with the real
  library), **stated** (prose in a handoff doc, no file behind it),
  **arithmetic** (calculation from measured rates — not a measurement).
- Builds on: `bannon-617k-tris-plan.md`, `bannon-fans-implementation-plan.md`,
  `bannon-tris-file-table.md`. Does not redo them; it closes several of
  their open flags (R1, R2, R3-partial, FIX 3) and opens one new gap.

## 0. Headline — FIX 3 is IN the live build, but its "~110 tris/fan" is wrong

**FIX 3: PRESENT in all three files checked, byte-identical.**
The `BANNON_CROWD_2K` brick (live lines 71085–72110) is md5-identical
(`1dad250c2b5e134cd306e674b40f1d4d`) in:

- live `BANNON_v150.html` (fetched 2026-11-23 12:51 EST),
- `~/workspace/bannon-append-wire/sim/repo/BANNON_v150.html`,
- `~/workspace/bannon-animations-live/BANNON_v150.animlive.html`.

Exact constants in the live brick (with its own comment:
"PHONE BUDGET (Claude 2026-11-21…) … ~110 triangles a fan"):

| Part | FIX 3 claim | Live code |
|---|---|---|
| torso | 6 facets | `CylinderGeometry(0.16, 0.19, 0.55, 6)` |
| head | 6×4 | `SphereGeometry(0.11, 6, 4)` |
| hair | 6×3 | `SphereGeometry(0.118, 6, 3, 0, Math.PI*2, 0, 1.9)` |
| thigh / shin / arm | 4 facets | `CylinderGeometry(…, 4)` each |
| sign / phone | — | `PlaneGeometry(1, 0.62)` / `BoxGeometry(1, 1, 1)` |

Touch default: **present**. The brick's quality init returns `'low'`
when `matchMedia('(pointer: coarse)')` matches, or when there are touch
points plus a mobile UA; otherwise `'medium'`. No code anywhere else in
the engine calls `setQuality()` (only the brick's own definition and
export), and there is no localStorage quality override — only the
`bannon_crowd_2k` enable kill-switch and `bannon_crowd_mode`. So a phone
PWA gets low (1,500 fans) by default, desktop gets medium (3,000).

**But the "~110 tris/fan" claim is WRONG — measured ~136 tris/fan.**
Computed with the live vendored THREE r128 (`assets/vendor/three.min.js`,
603,445 B, r128) by constructing the brick's exact geometries and
counting index triangles, using the brick's own per-fan part recipe
(every fan: torso×1, head×1, hair×1, thigh×2; near fans add shin×2,
arm×2, 6% sign; 8% of all fans add a phone):

| Part | Tris (measured, r128) |
|---|---|
| torso (cyl 6-seg, capped) | 24 |
| head (sphere 6×4) | 36 |
| hair (sphere 6×3, partial) | 30 |
| thigh / shin / arm (cyl 4-seg, capped) | 16 each |
| sign (plane) | 2 |
| phone (box) | 12 |
| **far fan** (torso+head+hair+2 thighs) | **122** (+~1 phone avg) |
| **near fan** (far + 2 shins + 2 arms + sign chance) | **186** (+~1 phone avg) |
| **low, 1,500 fans (295 near)** | **203,355 tris — 135.6/fan** |
| **medium, 3,000 fans (581 near)** | **406,134 tris — 135.4/fan** |
| **high, 9,000 fans (1,219 near)** | **1,184,802 tris — 131.6/fan** |

Method validation: the same computation on the OLD v1.1.0 geometry
(torso 10, head 7×5, hair 7×5, limbs 6) reproduces the measured harness
numbers almost exactly — computed low **340,295** vs harness-measured
**340,294**; computed medium **679,726** vs measured **679,662**
(0.009% — near-count / random-draw jitter). The method is sound, so
~136/fan is the honest FIX 3 rate, not ~110. The "~110" in the brick
comment and the docs is 19% optimistic. (Bald fans' hair is scaled to
0.001, not removed — its 30 degenerate tris still count in
`renderer.info.render.triangles`.)

Consequence: Wave 5's stated crowd of **198,000 now fits** — it is the
FIX 3 low crowd (203,355 computed, 2.6% gap, plausibly rounding or a
slightly different near mix), NOT the old 340k low or 680k medium.
The crowd is 203,355 tris, 32 instanced meshes, 0 skinned, in the live
touch-default frame.

## 1. The 617k reconciled — as far as it can be from here

### 1a. Ring kit — rendered, not file totals (measured)

The brick loads `assets/reference/wwe2k26/glb/arena/` and its `dress()`
**removes** GI bake proxies (`/_GI_|^GI_/`, `GI_Mat`, `GI_Proxy`),
`_caa_scroll`, and `/_low$/` meshes at load. Measured mesh names per GLB:

| GLB | File tris | Removed at load | Rendered |
|---|---|---|---|
| `ring_mat` | 464 (`_ring_mat` 232 + `GI_Mat` 232) | `GI_Mat` 232 | 232 |
| `led_apron` | 432 (`_LED_Apron` 300 + 2× `_movie` 44 + `_caa_scroll` 44) | `_caa_scroll` 44 | 388 |
| `led_corner_post` | 3,876 (3,756 + 2× `_movie` 48 + `_caa_scroll` 24) | `_caa_scroll` 24 | 3,852 |
| `rope` | 4,145 (`_rope` 4,064 + `_rope_low` 81) | `_rope_low` 81 | 4,064 |
| `floor` | 1,197 (incl. `GI_Proxy` 168) | `GI_Proxy` 168 | 1,029 |
| `titantron` | 364 (148 + 72 + `GI_Proxy` 72 + `_caa_scroll` 72) | 144 | 220 |
| `barricade_modern_led` | 48,448 | none | 48,448 |
| `turnbuckle` / `turnbuckle_cover` | 842 / 346 | none | 842 / 346 |
| `floor_mattress` | 1,003 | none | 1,003 |

Note: the repo index's per-file numbers (464, 432, 3,852, 4,064, 1,197,
364) are the **rendered** numbers, not file totals — the index already
excludes the removed meshes. The reference set and the re-converted set
have identical rendered counts, which **closes R1's cross-set doubt**.

Default placement (variants `led` / `modern` / `led` — confirmed as the
brick defaults in the live file), from the live `buildPosts` /
`buildBarricade` / `buildAprons` / `buildTurnbuckles` / `buildRopes`:

| Placed item | × count | Rendered tris | Skinned meshes |
|---|---|---|---|
| `barricade_modern_led` | ×1 | 48,448 | 0 |
| `rope` | ×12 (4 sides × 3 heights) | 48,768 | 12 (1 per span — `_rope` only) |
| `turnbuckle` | ×12 | 10,104 | 12 |
| `turnbuckle_cover` | ×12 | 4,152 | 12 |
| `led_corner_post` | ×1 (all 4 posts) | 3,852 | 3 |
| `led_apron` | ×4 | 1,552 | 12 |
| `floor` | ×1 | 1,029 | 0 |
| `floor_mattress` | ×1 | 1,003 | 0 |
| `ring_mat` | ×1 | 232 | 1 |
| `titantron` | ×1 | 220 | 0 |
| **Ring kit rendered total** | | **119,360** | **52** |

Ropes + barricade = 97,216 tris, **81.5% of the ring**. Every placed
skinned mesh gets its **own skeleton** (`cloneSkinned` rebinds a fresh
`THREE.Skeleton` per clone) — 52 separate skeletons updated per frame.
(Fabric-apron variant, for reference: rendered apron is 1,824 per side
after `M_apron_GI_Bake` removal, so 4× fabric = 7,296, not 14,592.)

### 1b. Raw arena — rendered, after collapsed-fixture hiding (measured)

Default preset `RAW_2K` = `arstadium00029` + `arfloor00062`, attached by
the `BANNON_ARENA_2K` brick (appears twice in the live file, lines
~76054 and ~80820). File totals: shell 162,604 / 216 meshes, floor
78,380 / 75 meshes = **240,984**. The brick's `finishAttach` hides
skinned meshes that are small (<3 m max dimension) and at the ring
centre — the 2K19 converter's collapsed 2710/2711/2712 light fixtures
with identity bone joints. Replaying that exact rule against the GLB
accessor bounds (local space; the attach group only shifts y by −0.85,
no scale):

| File | Skinned prims | Hidden (collapsed fixtures) | Visible skinned | Hidden tris | Visible tris |
|---|---|---|---|---|---|
| `arstadium00029` | 32 | 15 (4,132 tris) | **17** | 4,132 | 22,019 skinned |
| `arfloor00062` | 18 | 12 (3,321 tris) | **6** | 3,321 | 7,051 skinned |
| **Raw preset** | **50** | **27** | **23** | **7,453** | **29,070 skinned** |

**Visible skinned = 23 — exactly the stated "23 skinned pieces".**
Rendered arena tris = 240,984 − 7,453 = **233,531** (stated 233,000 —
0.2% gap, i.e. rounding). **R2 closed, and the "23" is now measured,
not stated.** The hidden fixtures are all named `2710/2711/2712_sub…`,
matching the brick comment exactly. `applyMaterials` hides nothing —
it only assigns a fresh `MeshStandardMaterial` per mesh (see §2).

### 1c. Fighters + ref — measured from the live host (GLBs exist there)

Default match is Toxin vs Locomotive (wave-3 note). Model resolution in
the live engine:

- **LOCOMOTIVE** is bound in `CHAR_MODEL_DEFAULTS`:
  `assets/models/2k26/locomotive/locomotive_albert_1999.glb` —
  downloaded from the live host (200, 3,567,656 B), measured:
  **61,277 tris, 20 meshes, 20 skinned prims**, one 203-joint skeleton.
  Biggest parts: `M_Body` 23,168, `M_Teeth` 7,898, `M_Head` 7,652,
  `M_Outfit` 6,058, `M_Shoes` 3,672.
- **TOXIN** is NOT bound → falls to `archetypeBodyFor`, archetype
  `striker` → `assets/models/KOBRA.glb` — downloaded from the live host
  (200, 926,340 B), measured: **18,000 tris exactly** (the
  `decimate_rigs --target 18000` target), **1 mesh, 1 skinned prim**
  (`body_xfer` — a weight-transferred single-mesh body).
- **Ref:** `BANNON_REF` is a JS entity (LoS-gated counts, ref bumps) —
  no referee model URL or visible ref body was found in the live engine
  by this lane. Ref tris/skinned: **unknown**.

The procedural fighter body (`_bmesh`) is a plain `THREE.Mesh`
(CPU-morphed tubes), **not skinned** — procedural fighters contribute
0 skinned meshes. The only `new THREE.Skeleton` in the engine outside
GLB loading is the ring brick's `cloneSkinned`.

### 1d. The reconciliation table

| Group | Tris | Skinned | Basis |
|---|---|---|---|
| Ring kit (2K26, LED defaults, rendered) | 119,360 | 52 | measured |
| Raw arena (2K19 shell+floor, rendered) | 233,531 | 23 | measured |
| Crowd (FIX 3, touch-low, 1,500 fans) | 203,355 | 0 | measured (r128 math) |
| **Subtotal, ring+arena+crowd** | **556,246** | **75** | arithmetic |
| Wave 5 stated total | 617,185 | 77 | stated |
| **Unattributed remainder** | **60,939** | **2** | arithmetic |
| Fighters if KOBRA + Locomotive both loaded | 79,277 | 21 | measured (live-host GLBs) |
| Subtotal with both fighters | 635,523 | 96 | arithmetic — **exceeds Wave 5** |

**What this proves:** Locomotive's 61,277-tri / 20-mesh body **cannot
have been in the Wave 5 frame** — with it, the total would be 635,523
tris / 96 skinned before any props, already over Wave 5's 617,185 / 77.
The Wave 5 frame has exactly **2 skinned meshes outside ring+arena**
(77 − 75) and 60,939 unattributed tris. Candidates for those 2: two
single-mesh bodies (KOBRA-class, 1 skinned each — KOBRA itself is
18,000/1), or one single-mesh fighter + one visible ref body, or two
procedural fighters plus something else skinned. The 60,939 remainder
also has to cover everything else in the scene not in the three groups
(Sketchfab scene was 17,936 tris in the Nov 21 census; ring steps,
props, stage leftovers). **Only a fresh `phone_play` census with its
`fighters` list and `heaviest` names settles which bodies those were.**

The old stated split (323k + 233k + 198k = 754k) is dead: the real
rendered ring is 119,360, not 323,000 — the 323k was a file total that
counted unplaced variants and removed GI/low meshes. The 233k and 198k
both check out as rendered numbers. New gap: 60,939 tris / 2 skinned
unattributed, not 137k over.

For reference, the Nov 21 hosted census (945,734 tris / 224 skinned)
vs Wave 5 (617,185 / 77): the −328,549 / −147 is now explained in
part — KayKit crowd gone (−208k, 223 skinned) and crowd medium→low
FIX 3 (−476k at the old rate, −203k at the new rate) — but the exact
composition still needs the fresh census (see §5).

**Census vs drawn:** `phone_play` counts every mesh in a visible
ancestor chain — it does NOT frustum-cull. `renderer.info.render.triangles`
(drawn) is much lower: an in-code measurement (BANNON_PERF tier brick)
records a live match at POTATO tier with **176k visible/drawn
triangles** vs the 617k census-style count. Both numbers are real;
they measure different things. Frame cost follows the drawn number
plus per-fragment work, not the census number.

## 2. Shader programs — 75 (hosted census) vs <60 budget

Wave 5 reports no program count; the hosted census reported **75**.
Program inventory from the live engine (three r128 keys programs on
material type + feature combo: map / normalMap / emissiveMap /
roughnessMap / metalnessMap / aoMap / envMap / skinning / morphs /
vertexColors / flatShading / DoubleSide / shadows-received / light
count):

| System | What creates programs | Count driver |
|---|---|---|
| Arena `applyMaterials` | One **new `MeshStandardMaterial` per mesh** (291 meshes), combos of map / normalMap / emissiveMap, all DoubleSide, plus a `screen` variant (map+emissive, intensity 1.1) and a fallback. Each distinct combo × skinned/non-skinned = a program. | ~6–10 programs |
| Ring kit GLBs | Authored 2K materials (map + normalMap, some emissive LED) on **skinned** meshes (52 skinned) — skinned variants are separate programs from the same combo unskinned. | ~6–8 programs |
| Fighters | Skinned Standard with map+normalMap (+ morph targets on 2K bodies → morph programs). Locomotive's 20 part meshes carry several material combos. | ~4–6 programs |
| Crowd | `MeshBasicMaterial` (unlit) + **2 `onBeforeCompile` patches** (`patchAtlasMaterial` on torso + sign — each patched material is its own program). | ~3 programs |
| Procedural body | `_bmesh` Standard, vertexColors + map + normalMap + emissive (cheap SSS) + DoubleSide. | 1–2 programs |
| Procedural arena/stage/ramp/trons, props | 78 `MeshStandardMaterial` constructor sites in the file, 25 Basic, 2 Phong, 1 Lambert, 3 LineBasic, 1 Points — most are one-off materials with distinct combos. | ~10–15 programs |
| Lights | 16 forward lights built by the arena; three.js keys programs on **light count**, so every light-set change recompiles materials. Tier system folds dropped lights into ambient by zeroing intensity (not visibility) precisely to avoid recompiles. | multiplies the above |
| Shadows | `PCFSoftShadowMap` (most expensive filter); skinned casters need skinned depth-material variants. | ~2–4 programs |
| Post-processing | `EffectComposer` + `UnrealBloomPass` (luminosity + 5 mip blurs ×2 + composite) + 3 ShaderPasses (broadcast grade / vignette / tone curve). | ~6–8 programs |
| **Total** | | **~75 (hosted census)** |

Cheapest cuts (no visual change, in order):

1. **Bloom off on touch / below HIGH — already built, verify it fires.**
   The tier system disables the bloom pass below HIGH and the composer
   pixel ratio now follows the tier (a previous bypass where the composer
   stayed at 2.5× while the tier said POTATO is fixed in this code).
   Saves ~5–6 programs + the whole multi-mip blur chain. File:
   cinematic module `setupBloom` (~line 20600) + `BANNON_PERF`
   `applyTier` (~line 55267). Cost if it doesn't fire: the composer
   renders at up to 2.5× linear = **6.25× screen pixels** plus five
   bloom mips blurred twice each.
2. **Unify arena materials.** `applyMaterials` makes 291 separate
   materials; collapse to a handful of shared combos (e.g. drop
   `normalMap` on the phone tier — the bowl is 6–100 m away — and drop
   `emissiveMap` where it is only white). Each combo removed is a
   program removed, and fewer programs also means fewer recompiles when
   the light set changes. File: `BANNON_ARENA_2K` `applyMaterials`
   (~line 76165, duplicated ~80931).
3. **Fix the `cheapMaterials` exemption.** The Lambert swap (LOW/POTATO)
   refuses any material carrying `metalnessMap / roughnessMap /
   normalMap / aoMap / envMap` — which is nearly every arena and ring
   material. In-code measurement: after the tiers walked all the way to
   POTATO, still **1.4 FPS with 853 meshes / 815 MeshStandardMaterial /
   8 lit lights / 176k drawn triangles**. The swap as written cannot
   reach the materials that matter. Fix: allow the swap to carry `map`
   (it already does) and drop the PBR maps at LOW/POTATO instead of
   refusing. File: `BANNON_PERF` `applyMaterialTier` (~line 55100).
4. **Shadow type + casters — already built, verify.** Below HIGH the
   tiers drop `PCFSoftShadowMap` → plain `PCF` and restrict casters to
   fighters-only; at POTATO shadows go off entirely. Saves the shadow
   depth programs + the shadow re-render of the arena/ring. File:
   `applyTier` (~line 55280+).
5. **Light count.** 16 forward lights; every lit fragment evaluates
   all of them. The tiers already fold dropped lights into ambient
   (maxLights 8/5/3/2 by tier). Do not add lights; a phone should never
   see 16.

Target: **<60 programs** via (1)+(2) alone should remove ~8–12; (3)
is the one that moves FPS, not just the program count.

## 3. Ranked frame-cost causes (with numbers)

Rank is by frame cost, not by census tris — the census number is not
what the GPU draws (see §1d). #1 is the killer: the in-code POTATO
measurement (1.4 FPS at 176k drawn tris) proves tris alone do not
explain the freeze.

| # | Cause | Number | Concrete fix + target | Lands in |
|---|---|---|---|---|
| 1 | **Full per-fragment PBR on ~815 MeshStandardMaterial instances** — the tier system caps lights/shadows/pixels but never touched the shader; at POTATO still 1.4 FPS / 176k drawn tris. The Lambert swap exempts every material with a PBR map. | 815 Standard materials; 16 lights → 8 lit at POTATO; 176k drawn tris still 1.4 FPS | Extend `applyMaterialTier` to swap map-carrying non-fighter materials to Lambert at LOW/POTATO (keep `map`, drop normal/rough/metal/ao/env). Target: non-fighter PBR fragments → 0 at LOW/POTATO; fighters stay PBR. | `BANNON_v150.html` + `.src.html`, `BANNON_PERF` brick (~line 55100) |
| 2 | **Pixel ratio + bloom: phone starts at FULL** (pr 2.0, bloom on, 99 lights, all casters) and only steps down after seconds of bad frames. Composer renders up to 2.5× linear = 6.25× pixels; bloom = luminosity + 5 mip blurs ×2 + composite + 3 ShaderPasses, every frame. | 412×915 @ pr 2.0 ≈ 1.51M px/frame through the chain (vs 377k at pr 1.0); ~6–8 bloom/post programs | Start `(pointer: coarse)` / touch devices at MEDIUM (pr 1.5, bloom off) or LOW (pr 1.25, bloom off, cheapMaterials on). Target: first-frame pixels ≤ ~850k, bloom passes 0 on touch. | `BANNON_PERF` tier init + cinematic `setupBloom` (~line 20600) |
| 3 | **Crowd: 203,355 tris (33% of census) + full instance-buffer re-upload every frame.** FIX 3 is in but ~136/fan, not ~110. `update()` rewrites bob for all 1,500 fans and sets `needsUpdate` on every visible InstancedMesh every frame (~570 KB/frame upload at low; ~1.1 MB at medium), plus a 1,500-fan JS loop with per-part writes. | 203,355 tris; 32 draw calls; ~570 KB/frame upload; 1,500 fans × ~7 part writes/frame | (a) Far-fan impostors: far fans (r > 16 m) to 2-tri billboards — low goes 203,355 → ~56,550 (fans-plan arithmetic); (b) only set `needsUpdate` when bob actually changed, or throttle bob to 30 Hz. Target: crowd ≤ 30k tris (impostors) or ≤ 60k (impostors at low). | `BANNON_CROWD_2K` brick (live lines 71085–72110), both HTML files byte-identical |
| 4 | **Raw arena: 233,531 tris (38% of census), 291 meshes, 23 visible skinned** — the biggest group; the bowl surrounds the camera so most of it is processed every frame; every mesh carries its own Standard material (program variants). | 233,531 tris; shell 162,604 + floor 78,380 − 7,453 hidden fixtures | `optimize_gltf --mode=simplify` on the two static GLBs (bake the 23 visible skinned pieces static first, or let simplify carry JOINTS_0/WEIGHTS_0). Target: arena ≤ 30k tris, 0 skinned (shell → ~20k, floor → ~10k). Look-check from the fight camera; ceiling/fence are above/behind it. | `assets/reference/wwe2k19/glb/arenas/arstadium00029.glb`, `arfloor00062.glb`; loader `BANNON_ARENA_2K` |
| 5 | **Ring kit: 119,360 tris, 52 skinned meshes with 52 separate skeletons** — ropes 48,768 + barricade 48,448 = 81.5% of the ring; every clone gets its own skeleton updated per frame, and 12 rope spans × 25 bones are re-posed from the chains every frame. | 119,360 tris; 52 skeletons; 300 rope bones/frame | `optimize_gltf --mode=simplify`: `barricade_modern_led` 48,448 → ~8,000 (static, 0 skinned — the safest big cut in the game); rope 4,064/span → ~1,000/span (12 spans → ~12k). Target: ring ≤ 40k tris. Re-run `tools/harness/ring_2k_truth.cjs` after (Rapier colliders bake from the meshes). | `assets/reference/wwe2k26/glb/arena/barricade_modern_led.glb`, `rope.glb`; brick `BANNON_RING_2K` |
| 6 | **Fighters: 2K bodies are heavy and multi-mesh.** Locomotive 61,277 tris / 20 skinned part meshes (M_Teeth 7,898 alone); KOBRA is the model citizen at 18,000 / 1 mesh. (Locomotive was NOT in the Wave 5 frame — see §1d — but it IS the default Locomotive body, so it will be in the next run.) | 61,277 tris / 20 meshes vs 18,000 / 1 | `tools/assets/decimate_rigs.cjs --target 18000` on the Locomotive attires actually used; cap teeth/head detail first (M_Teeth 7,898 + M_Head 7,652 = 15,550). Target: fighters+ref ≤ 54k tris total (18k each). | `tools/assets/decimate_rigs.cjs` on `assets/models/2k26/locomotive/*.glb` |
| 7 | **Load-time amplifier (not FPS, but why it feels dead for ~5 min):** GLB parse spreads across frames — the code notes a 12.6 s parse at phone frame rates for one fighter GLB. At <1 FPS everything (parse, tier stepping, input) moves at <1 Hz. Fixing FPS fixes load; there is no separate load fix that matters while FPS is <2. | 12.6 s single-GLB parse at phone FPS (in-code note); 5.6 MB HTML + ~30 MB ring textures + 8.5 MB ENG.strings | No separate fix — re-measure load after #1–#3. If still slow, the next lever is lazy-loading fighter GLBs after first input, not more parse optimisation. | — (measure after #1–#3) |

Budget check (617k-plan targets, updated with measured numbers):
fighters+ref 54k + ring 40k + arena 30k + crowd 30k (impostors) ≈
**154k** — at budget, with no slack. Without impostors the crowd
alone is 203k at touch-low, so **the 150k budget is unreachable by
decimation alone; far-fan impostors (or a much smaller near radius)
are required**, not optional. Do not promise 150k from FIX 3 +
decimation without them.

## 4. What the tiers already do (do not rebuild)

- Phone starts at FULL and auto-steps down on sustained low FPS
  (target 30), with a hard-stall path that jumps multiple steps at
  once. Bloom off below HIGH, composer pixel ratio now follows the
  tier (the old bypass is fixed in this code), shadows PCFSoft→PCF
  below HIGH and off at POTATO, casters fighters-only below FULL,
  lights folded into ambient by zeroing intensity (not visibility —
  hiding a light does not remove its shader cost).
- **But:** the in-code measurement says POTATO still ran 1.4 FPS.
  The tiers pull three levers (lights, shadows, pixels) and not the
  heaviest one (the PBR fragment shader). That is why cause #1 is
  ranked first and why starting the phone at FULL is cause #2.

## 5. What cannot be measured from here (name the exact measurement)

No `phone_play` run is possible in this sandbox (no checkout, no
Playwright/Chromium against the live host, no phone). Each of these
needs a real run; the tool exists at
`tools/harness/phone_play.cjs` (workspace copy:
`~/workspace/bannon-list5-opt/phone-play/phone_play.cjs`):

1. **Fresh `phone_play` census `report.json`** — the one measurement
   that closes everything: `census.groups` (top 25 by tris),
   `census.heaviest` (top 20 meshes **with names**), total tris,
   skinned count, `renderer.programs`, draws/frame median/p90,
   `census.fighters` (names + model present), fan count + quality,
   stick-control time, attacks landing, page errors. Command:
   `node tools/harness/phone_play.cjs --out <dir> --url
   http://132.145.194.139/bannon/BANNON_v150.html`.
   Settles: the 60,939-tri / 2-skinned remainder (§1d), which
   fighters were in the Wave 5 frame, the real program count on the
   phone, and whether the tiers actually stepped down.
2. **`renderer.info.render.triangles` + `calls` at the fight camera**
   (drawn, after frustum culling) vs the 617,185 census count — the
   census overstates drawn tris; the POTATO measurement says 176k
   drawn. Needed to size the fragment-shading fix (#1).
3. **Per-frame CPU profile on the phone** (or `BANNON_PERF.report()`
   output): skeleton-update time for the 52 ring + 23 arena + fighter
   skeletons, crowd `update()` time + instance-buffer upload time,
   Rapier step time with trimesh colliders baked from the ring/arena
   meshes, animation clip evaluation time. No sandbox run can produce
   this; a headless run without a phone GPU does not reproduce it.
4. **Tier trace on the owner's phone**: starting tier, tier steps over
   time, composer pixel ratio actually applied, bloom on/off,
   `cheapMaterials` down-count from `applyMaterialTier`, and the FPS
   at each tier. Settles whether cause #2's "starts at FULL" is what
   the owner actually experiences, and whether #1's swap engages.
5. **Look-checks after any cut** (live phone): empty seats at low
   crowd, impostor flatness on the wide shot, decimated barricade /
   arena shell from the fight camera, LED apron / mat after rope
   decimation. A census cannot pass these.

## Appendix — verification log (so this can be re-checked)

- Live HTML: `curl http://132.145.194.139/bannon/BANNON_v150.html`
  → 5,614,597 B, sha256 `cb20104b3f5313ac6cca4bdb8cc1bb73f1859137f78256b4b730e61d02698d5c`,
  matches the 2026-11-23 00:04Z snapshot. Crowd brick md5 identical
  across live / sim-repo / animlive files.
- Crowd tris: live vendored `three.min.js` (r128) loaded in node;
  exact brick geometries constructed; index counts divided by 3.
  Old-geometry cross-check reproduced the harness (340,295 vs 340,294).
- GLB counts: node script parsing the GLB JSON chunk (accessors,
  index counts, `JOINTS_0`, accessor min/max); run over
  `~/workspace/bannon-actual-arenas/glb/` (26 files) and the two
  fighter GLBs from the live host. Note: one earlier counting script
  undercounted non-indexed primitives (counted 0 instead of
  position-count/3) — the mesh-name dump is authoritative; file
  totals in §1a/§1b use it.
- Fighter GLBs: both return HTTP 200 on the live host
  (`locomotive_albert_1999.glb` 3,567,656 B; `KOBRA.glb` 926,340 B).
- Ring placement: read from the live `BANNON_RING_2K` brick
  (`buildPosts`/`buildBarricade`/`buildAprons`/`buildTurnbuckles`/
  `buildRopes`, live lines ~83210–83360), not from the standalone
  tool file. Arena hiding rule: read from the live `BANNON_ARENA_2K`
  brick `finishAttach` (~line 76300). Tier/bloom/shadow/material
  claims: read from the live `BANNON_PERF` tier brick (~lines
  55000–55420) and cinematic module (~lines 20522–20760).
- Nothing was pushed, merged, redeployed, or edited. No engine or
  GLB file was modified. `/tmp` holds only the fetched live HTML,
  the two fighter GLBs, THREE r128, and the counting scripts.
