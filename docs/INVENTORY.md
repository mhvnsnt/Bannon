# Bannon — ACTUAL arenas from the game files (inventory, 2026-11-22)

Owner: "show me the actual arenas and stuff from the game. From the actual files. Not just a document thing here with pictures."

Method: real GLB files pulled from the repo (private `mhvnsnt/Bannon`, head `eb352e4`) — small files via the GitHub read tool (base64), large files from the hosted build `http://132.145.194.139/bannon/` which serves the identical bytes (sizes match the repo SHA records exactly). Every file below was verified: glTF magic `glTF`, declared GLB length == actual file length, and tri counts computed from the GLB accessors match the repo manifests exactly.

## 1. WWE 2K19 arena sets — real geometry, NO textures

`assets/reference/wwe2k19/glb/arenas/` — converted 2026-11-19 from the Modding Militia 2K19 Essential Pack (`pac/arena/`). Geometry only: POSITION + NORMAL + TEXCOORD_0 + indices. **Zero images embedded** — DDS/TextureLibrary textures are indexed in `../arenas/arena-index.json` but not embedded. Renders of these are honest grey/untextured geometry, NOT coloured arenas. Anyone showing them in full colour is inventing the colour.

| File | What it is | Size | Meshes | Verts | Tris |
|---|---|---|---|---|---|
| `arstadium00029.glb` | RAW shell (arenaInfo01) | 7,894,348 | 216 | 191,917 | 162,604 |
| `arstadium00022.glb` | SmackDown shell (arenaInfo00) | 7,893,124 | 215 | 191,917 | 162,603 |
| `arstadium00011.glb` | WrestleMania outdoor bowl | 1,508,824 | 148 | 34,262 | 24,557 |
| `arfloor00062.glb` | Arena 106 floor | 3,625,064 | 75 | 86,123 | 78,380 |
| `arentrance00105.glb` | WrestleMania 31 stage | 7,572,192 | 77 | 137,236 | 83,244 |
| `arentrance00018.glb` | NXT TakeOver: Arrival stage | 3,005,856 | 74 | 72,884 | 60,852 |
| `arceilinglight00007.glb` | WM31 lighting truss rig | 9,874,120 | 57 | 162,168 | 116,237 |
| `arledapron05.glb` | LED apron board (one side) | 58,116 | 4 | 851 | 384 |

Presets (from `docs/arenas/ARENA_2K.md`): **RAW_2K** = arstadium00029 + arfloor00062 = 240,984 tris (this is the boot arena). SmackDown = arstadium00022 + arfloor00062. WrestleMania = arstadium00011 + arentrance00105 + arceilinglight00007. NXT = arentrance00018 + arfloor00062.

## 2. WWE 2K26 ring kit — real geometry WITH real textures

`assets/reference/wwe2k26/glb/arena/` — 17 GLBs converted 2026-11-20 from `bakedfile01.cak`, ~30 MB, textures embedded as JPEG/PNG (64 .dds decoded; 3 normal maps missing: corner post, turnbuckle, shared GI-proxy `654e37cd_nrm` — recorded, not faked). Loaded by `tools/ring/BANNON_RING_2K.html` as the DEFAULT ring in every arena. Placement per the brick: mat 5.959×5.959 m, mat top 1.067 m, posts ±2.943 m, rope span 4.992 m, rope heights 0.46/0.91/1.37 m, barricade at ±6.2 m sides / +8.6 m front / −8.5 m back.

| File | What it is | Size | Meshes | Tris |
|---|---|---|---|---|
| `ring_mat.glb` | Ring mat (textured) | 5,200,276 | 2 | 464 |
| `apron01.glb` | Fabric apron, 205 Live | 2,519,204 | 2 | 3,648 |
| `apron01_sd2024.glb` | Fabric apron, SmackDown 2024 | 2,788,184 | 2 | 3,648 |
| `led_apron.glb` | LED apron (one side, ×4) | 118,736 | 4 | 432 |
| `corner_post.glb` | Classic corner post (one, ×4) | 140,364 | 1 | 2,728 |
| `led_corner_post.glb` | All four LED posts in one GLB | 1,205,620 | 4 | 3,852 |
| `turnbuckle.glb` | Turnbuckle (×12) | 94,644 | 1 | 842 |
| `turnbuckle_cover.glb` | Turnbuckle cover (×12) | 640,216 | 1 | 346 |
| `rope.glb` | Rope span, 25-bone skinned (×12) | 524,680 | 2 | 4,064 |
| `barricade_modern_led.glb` | Full LED barricade ring, one file | 10,537,400 | 24 | 48,448 |
| `barricade_full_a.glb` | Flat barricade strip (NOT a full barricade) | 53,996 | 1 | 38 |
| `barricade_full_b.glb` | Flat barricade strip (NOT a full barricade) | 53,916 | 1 | 40 |
| `arena_chair.glb` | Arena chair (shipped, not placed) | 500,944 | 4 | 352 |
| `stadium_chair.glb` | Stadium chair (shipped, not placed) | 274,820 | 3 | 152 |
| `floor.glb` | FleetCenter RAW 2024 floor | 3,049,264 | 15 | 1,197 |
| `floor_mattress.glb` | Floor mattress | 69,752 | 22 | 1,003 |
| `titantron.glb` | Titantron (textured) | 2,717,960 | 4 | 364 |

Default placed ring total: 120,080 tris / 135 meshes (rope 48,768 + barricade 48,448 + turnbuckles 10,104 = 89.4%).

## 3. WWE 2K26 arena profiles — data only, NO geometry

`assets/reference/wwe2k26/arenas/arenaprofiles-2k26.json` — **37 real `.arenaprofile` files** (single-line CSV, 56/58 fields: part hashes, slot ids, announcer, logo field, show, venue size, era). They carry NO geometry and NO textures — a profile cannot be rendered as a 3D arena by itself. It renders through Bannon's procedural arena or the mapped 2K19 GLB sets above, driven by profile fields.

Packs: 2K26 FREE PACK byRev (7: RAW 2026 RTW/NG/MSG slots 181/186/188, SMACKDOWN 2026 RTW/NG/MSG 182/187/189, ELIMINATION CHAMBER 2026 slot 183), ERAS 26 V4 (24: WrestleMania 1–12, NWA ON TBS, WCW Saturday Night 94/95, WCW MGM, Bash at the Beach 95, World War 3, Halloween Havoc 98/99, Starrcade 93, RAW 93, Boston Garden 88, Collision in Korea 95 — all CLASSIC WWE LOGO, GOLDEN ERA), WrestleMania 42 by MF (4: WM42 Sat/Sun afternoon/night, CURRENT WWE LOGO), JCW Lunacy, GM Construct. Logo field values in the file: NONE / CLASSIC WWE LOGO / CURRENT WWE LOGO.

## 4. Six-sided rings — NO six-sided GLB exists in the repo

- **THE FACE CLUB SIX SIDES** (Def Jam Vendetta recomp, GPL-3.0): `assets/reference/defjam-vendetta-recomp/six-sided-ring/arena.json` — parameters only, in decimetres: 6 sides, rope distance 35, mat height 10.5, rope heights 24.1/19.3/14.5, apron inner 34 / line 38.5 / outer 43, ring side 41, outside wall 77. Plus `vendetta_ring.cpp/.h`, `model.arena`, `picture.png`. No GLB. The Bannon six-sided ring is built procedurally from these parameters (`assets/reference/modhunt/glb/rings/build_sixsided_ring.py`, TNA dimensions, 18 ft corner-to-corner).
- **AAA six-sided (yellow, BARDAHL, teal ropes) and IMPACT six-sided (blue ropes)**: video-only, Oct 14–16 2026 footage, no download found anywhere. There is NO file to render. Any picture of them is a video still, not a game-file render.
- Owner decision 2026-11-22: LUCHA ETERNAL can use a six-sided ring as canon (books never said so — now confirmed). Two or three of the 17 brands can use six-sided. Ring types to support: four-sided, six-sided, eight-sided, UFC-style octagon, any other ring types/sides that exist as mods.

## 5. NOT real 2K arenas — labelled honestly

- `assets/ring/bannon_ring.glb` (817,952 bytes, 60 meshes, 11,610 tris): **Blender-built procedural ring** (Khronos glTF Blender I/O v4.0.44, hand-named nodes), built by `tools/blender/build_bannon_ring.py`. NOT 2K geometry. Included only as a labelled contrast.
- `assets/models/2k26/` (re-converted index set, 119 GLBs, 4,706,222 tris library total): untextured, no textures ever pulled. Same arena pieces as §2 but without textures — not rendered here; the textured reference set in §2 is the one the game actually loads.
- WMXIX arenas: `assets/stages/wmxix/` — 40 OBJ point clouds (0 faces, not playable) + 1,167 PNG textures. Not renderable as arenas.
- WM20 / WM30 / WM42 / ERAS / Arenas Free Pack / Colosseum / Hell in a Cell / TLC 2009 packs in `~/workspace/bannon-mods/`: real archives now landed for some (arenas-free-pack 533 MB, eras 533 MB, WM42 214 MB, TLC 2009 107 MB — downloaded 2026-11-22 by the browser task), others still Drive-HTML failures. Their `.cak` contents are NOT converted to GLBs yet — nothing from them is rendered here.

## 6. What the renders are

Rendered with three.js r160 GLTFLoader in headless Chromium (SwiftShader), from the verified GLBs in `~/workspace/bannon-actual-arenas/glb/`. Each scene is labelled with its exact source file path(s), size, tris, and whether it is textured / untextured / procedural-from-params. 2K19 renders are grey because the files contain no textures — that is the truth of the files, not a rendering failure. The 2K26 ring kit renders are in colour because those files embed real textures.

Render script: `~/workspace/bannon-actual-arenas/render.html` (+ `shoot.py`). GLB downloads: `~/workspace/bannon-actual-arenas/glb/` (25 files, ~70 MB total, all verified). Live-viewer GLB URLs: `~/workspace/bannon-actual-arenas/remote-urls.json` (Muse remote storage, expiring links — see that file for `expires_at`).
