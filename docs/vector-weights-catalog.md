# `vector` Skin Weights — Full-Roster Catalog

**Sweep date:** 2026-11-24/25 · **Ref:** main `61a17460d786fbf2c5d33ddfd4ab49a904613490`
**Scope:** every `.glb` under `assets/models/` — **1,351 files, 0 errors**
**Full machine-readable catalog:** `vector-weights-catalog.tsv` (this directory — 1,351 rows)

## The hazard, in one paragraph

`vector` is a root-level bone pinned at the origin: skin joint slot 0, parented to
the scene root (not under `J_Root`), bind = identity, IBM = identity. No retargeted
clip drives it, so under root motion it stays at the origin while the body moves —
and any vert weighted to it stays at its bind position while the body walks away.
The mesh tears into a spike/streak on the ground. The engine strips these weights
at load (`BANNON_v150.src.html` / `BANNON_v150.html`, VECTOR-WEIGHT STRIP patch
next to the meshopt patch) — see the render proof below.

## Result: 10 carriers, all 2k26, all garment meshes

| File | Mesh | Vector-weighted verts | >0.5 weight | Mean | Max |
|---|---|---:|---:|---:|---:|
| `2k26/auditor_prime/auditor_prime_masked.glb` | M_Shoes | 2,231 | 2,231 | 0.84 | 1.0 |
| `2k26/auditor_second/auditor_second_morph.glb` | M_Shoes | 2,231 | 2,231 | 0.84 | 1.0 |
| `2k26/cm_punk/bad_blood_2024__bakedfile01.glb` | M_L/R_Kneepad | 957 | 134 | 0.18 | 1.0 |
| `2k26/cm_punk/default_attire__bakedfile01.glb` | M_L/R_Kneepad | 958 | 134 | 0.18 | 1.0 |
| `2k26/cm_punk/mutiny_faction__bakedfile01.glb` | M_L/R_Kneepad | 958 | 134 | 0.18 | 1.0 |
| `2k26/cm_punk/raw_netflix_2025__bakedfile01.glb` | M_L/R_Kneepad | 957 | 134 | 0.18 | 1.0 |
| `2k26/cm_punk/wm41_2025__bakedfile01.glb` | M_L/R_Kneepad | 957 | 134 | 0.18 | 1.0 |
| `2k26/cody_rhodes/default_attire__bakedfile01.glb` | M_Shoes | 2,192 | 2,192 | 0.86 | 1.0 |
| `2k26/nia_jax_2019/queen_of_the_ring_2024.glb` | M_Shoes | 3,189 | 3,189 | 0.86 | 1.0 |
| `2k26/roman_reigns/wm41_2025__bakedfile01.glb` | M_Shoes | 1,947 | 1,947 | 0.86 | 1.0 |
| **Total** | | **16,577** | **12,462** | | |

- **M_Shoes: 11,790 verts** (5 files, mean weight 0.84–0.86 — the shoes are *mostly*
  vector, so they shred almost entirely under root motion).
- **M_Kneepads: 4,787 verts** (CM Punk's 5 bakedfile01 attires, mean 0.18 — partial,
  still tears visibly).
- **The other 1,341 files are clean.** `vector` is slot 0 of the standard 2K rig and
  the joint exists in 637 files, but in the clean files it appears in the JOINTS
  arrays only as a **zero-weight filler** for unused influence slots.

## CORRECTION — the clip-verification lane's roster numbers were false positives

The clip-verification lane (`bannon-clip-verification`, 2026-11-24) reported
Abyss 17,874 · Jericho 2018 21,514 · AJ Styles 25,963 · KoC2 Hashimoto 2,043
vector-weighted verts. **Those numbers are wrong.** Its `work/vector_check.py` maps
glTF componentType **5123 (unsigned short) to numpy dtype `'I'` (uint32, 4 bytes)**
with size 2 — it reads JOINTS accessors as 4-byte ints from 2-byte data, producing
garbage joint indices. Its counts for every 5123-jointed file are meaningless.
(The XFER body's 1,763 was real only because that file uses 5121 ubyte JOINTS,
which the buggy decoder handles correctly.)

This sweep's decoder was validated three ways:
1. **Accessor min/max:** 24/24 JOINTS/WEIGHTS accessors in Abyss + 32/32 in Jericho
   match the exporter-declared min/max exactly.
2. **Blender 4.0.2 ground truth:** Abyss **0**, Jericho 2018 **0**, XFER body **1,763**
   (exactly the arcade's flag), Cody bakedfile01 M_Shoes **2,192** (exactly this sweep).
3. **Engine-view cross-check:** the engine (three.js r128) reads only JOINTS_0/
   WEIGHTS_0; the Cody shoes' vector weights are all in JOINTS_0, so the engine
   sees the full hazard — and the JS strip's orphan count (17) matches Blender's
   exactly, bone for bone (J_Knee_R 1, J_Foot_R 7, J_Foot_L 7, J_Toe_R 1, J_Toe_L 1).

## Method

Range-based, JSON-first: fetch only the JSON chunk of each GLB; if no skin has a
joint named `vector`, the file is clean (no buffer read needed). Only vector-joint
files get their JOINTS/WEIGHTS bufferViews range-fetched — both JOINTS_0 and
JOINTS_1, unique-vertex counts, max/mean weight, per-mesh breakdown. One file,
`ATLAS_VANCE_rigged.glb`, is meshopt-compressed and could not be range-decoded;
it was scanned after `gltfpack` decompression — **0 vector-weighted verts**.
Script: `~/workspace/bannon-vector-strip/work/sweep_vector.py`.

## Render proof (Blender, Cody Rhodes default_attire__bakedfile01 + Jericho 2018, Suplex 8 / clip 4022)

- **BEFORE (strip disabled):** the shoes shred into a silver spike pile on the
  floor at every frame (0, 300, 600) — the vector-weighted verts stay at the
  origin while Cody's feet move.
- **AFTER (strip on):** clean white boots on the feet at every frame. The strip
  removed the vector weights, renormalized the rest, and reassigned the 17
  orphan verts (100% vector) to their nearest weighted neighbours' bones.
- Sheets: `~/workspace/bannon-vector-strip/renders/sheets/` (`f0000`, `f0300`,
  `f0600`, `all_before_after.png`).

Unrelated pre-existing artifact visible in both runs: thin stretched brown lines
near Cody's left hand (likely a wrist/jacket accessory with stray weights) —
identical before/after, not caused or fixed by the vector strip; follow-up for
the model sweep, not this lane.

## The engine fix

`BANNON_v150.src.html` + `BANNON_v150.html` (identical patch in both — the dist
has pre-existing drift from src, so the build was not re-run; the patch is
spliced byte-identically into both files, adding zero new drift): a
`VECTOR-WEIGHT STRIP` IIFE right after the meshopt patch patches
`THREE.GLTFLoader.prototype` (`load`/`parse`/`loadAsync`/`parseAsync`) so every
loaded scene is stripped — all 17+ call sites, the boot pair, the parse cache.
Per mesh: zero vector weights, renormalize the rest, orphans take the dominant
bone of their nearest weighted neighbour (rest positions, KD-tree), fallback
`J_Hips`; `skinIndex` upgrades to Uint16 when a target bone index exceeds 255.
No-op on clean files; idempotent; kill switch `window.BANNON_VECTOR_STRIP_OFF`;
diagnostics in `window.__VECTOR_STRIP_STATS` (`{scenes, meshes, verts, orphans}`).

Node unit tests (`~/workspace/bannon-vector-strip/work/nodetest/test_strip.js`,
real three.js r128 + real Cody/Abyss skin data): all pass — 2,192 verts / 17
orphans on Cody, clean no-op on Abyss, loader-patch wiring through all four
methods.
