# Texture Catalogue — Textures Already In Hand for the Grey 2K19 Arenas

Date: 2026-11-22. Purpose: catalogue every real texture already on disk (or already in the Bannon repo) that could texture the 7 grey 2K19 arena GLBs, so the texturing step can pick from real files instead of generating new ones.

## The grey targets (what needs texturing)

7 GLBs in `~/workspace/bannon-actual-arenas/glb/`, geometry only — **0 embedded images in all 7** — but all have `TEXCOORD_0` and material extras (`yobj_shader`, `yobj_material`, `yobj_part`). Material counts verified from the GLB JSON:

| GLB | Materials | Meshes | Shaders present |
|---|---|---|---|
| arstadium00029.glb | 216 | 216 | yPBR (majority) + yIllumination (light/emissive parts) |
| arstadium00022.glb | 215 | 215 | yPBR + yIllumination |
| arstadium00011.glb | 148 | 148 | yPBR + yIllumination |
| arentrance00105.glb | 77 | 77 | yPBR + yIllumination + **yModelMovie (9+ — video screens)** |
| arentrance00018.glb | 74 | 74 | yPBR + yIllumination + yModelMovie |
| arfloor00062.glb | 75 | 75 | yPBR + yIllumination + yModelMovie (8) |
| arceilinglight00007.glb | 57 | 57 | yPBR (47) + yIllumination (9) — mostly light fixtures |

Total: **862 material slots** across the 7 grey GLBs, all untextured. `yModelMovie` slots are video-screen surfaces (entrance/floor) — they need a still frame or looping video, not a static texture. `yIllumination` slots are emissive/light surfaces.

## A. WWE 2K26 ring-kit textures — extracted (on disk, ready to use)

Source: 17 `2k26_*.glb` files in `~/workspace/bannon-actual-arenas/glb/`. Extracted 2026-11-22 by parsing each GLB's JSON + BIN chunk and writing every embedded image out with its real `images[].name`.

Extracted to: `~/workspace/bannon-stages-textured/textures-2k26/` (file prefix = source GLB, then real image name, then original extension). Index CSV alongside: `textures-2k26/_index.csv`.

**Totals: 56 image files, 42 unique blobs (14 are byte-identical duplicates shared across GLBs — e.g. `LED_Bulb_01` in 4 GLBs, `caa_ptn_1_color` in 3, `LED_Bake_Proxy_emissive` in 2), 26,422,726 bytes (~25.2 MB). Split: 28 colour maps (`*_color.jpg`), 21 normal maps (`*_nrm.png`), 7 emissive maps (`*_emissive.jpg`).**

One GLB has no textures at all: `2k26_floor_mattress.glb` (0 images, 1 material) — nothing to extract from it.

Average colours below are measured from the extracted files (8×8 downsample) — a quick guide to what each map actually looks like without opening it.

| Source GLB | Image name | Extracted file | Bytes | Dimensions | Role | Avg colour / notes |
|---|---|---|---|---|---|---|
| 2k26_apron01.glb | apron_01_color | 2k26_apron01__apron_01_color.jpg | 207314 | 2048x512 RGB | colour | #50294b Ring apron (purple-grey in apron01; dark grey in sd2024 variant) |
| 2k26_apron01.glb | apron_01_nrm | 2k26_apron01__apron_01_nrm.png | 2136759 | 2048x512 RGB | normal | #73947a Normal map for apron_01 |
| 2k26_apron01.glb | apron_01_GI_color | 2k26_apron01__apron_01_GI_color.jpg | 11512 | 256x256 RGB | colour (GI/lightmap, tiny) | #1a1a1a  |
| 2k26_apron01_sd2024.glb | apron_01_color | 2k26_apron01_sd2024__apron_01_color.jpg | 476294 | 2048x2048 RGB | colour | #313439 Ring apron (purple-grey in apron01; dark grey in sd2024 variant) |
| 2k26_apron01_sd2024.glb | apron_01_nrm | 2k26_apron01_sd2024__apron_01_nrm.png | 2136759 | 2048x512 RGB | normal | #73947a Normal map for apron_01 |
| 2k26_apron01_sd2024.glb | apron_01_GI_color | 2k26_apron01_sd2024__apron_01_GI_color.jpg | 11512 | 256x256 RGB | colour (GI/lightmap, tiny) | #1a1a1a  |
| 2k26_arena_chair.glb | PChair01_color | 2k26_arena_chair__PChair01_color.jpg | 14890 | 512x512 RGB | colour | #2b2a2b Arena chair (plastic) — dark grey |
| 2k26_arena_chair.glb | PChair016fdfee98_nrm | 2k26_arena_chair__PChair016fdfee98_nrm.png | 414354 | 512x512 RGB | normal | #7c8176 Normal map for PChair016fdfee98 |
| 2k26_barricade_full_a.glb | LED_Bulb_01_color | 2k26_barricade_full_a__LED_Bulb_01_color.jpg | 2105 | 256x256 RGB | colour | #161616 LED bulb strip colour (dark; glow is in emissive) |
| 2k26_barricade_full_a.glb | LED_Bulb_0176d02104_nrm | 2k26_barricade_full_a__LED_Bulb_0176d02104_nrm.png | 43979 | 256x256 RGB | normal | #546872 Normal map for LED_Bulb_0176d02104 |
| 2k26_barricade_full_a.glb | LED_Bulb_01_emissive | 2k26_barricade_full_a__LED_Bulb_01_emissive.jpg | 3148 | 256x256 RGB | emissive | #0e0e0e LED bulb glow |
| 2k26_barricade_full_b.glb | LED_Bulb_01_color | 2k26_barricade_full_b__LED_Bulb_01_color.jpg | 2105 | 256x256 RGB | colour | #161616 LED bulb strip colour (dark; glow is in emissive) |
| 2k26_barricade_full_b.glb | LED_Bulb_019af3b19e_nrm | 2k26_barricade_full_b__LED_Bulb_019af3b19e_nrm.png | 43979 | 256x256 RGB | normal | #546872 Normal map for LED_Bulb_019af3b19e |
| 2k26_barricade_full_b.glb | LED_Bulb_01_emissive | 2k26_barricade_full_b__LED_Bulb_01_emissive.jpg | 3148 | 256x256 RGB | emissive | #0e0e0e LED bulb glow |
| 2k26_barricade_modern_led.glb | T_BarricadeA1_color | 2k26_barricade_modern_led__T_BarricadeA1_color.jpg | 31808 | 512x512 RGB | colour | #656464 Barricade panel A — mid grey |
| 2k26_barricade_modern_led.glb | T_BarricadeA1e869d40f_nrm | 2k26_barricade_modern_led__T_BarricadeA1e869d40f_nrm.png | 453609 | 512x512 RGB | normal | #ab9b58 Normal map for T_BarricadeA1e869d40f |
| 2k26_barricade_modern_led.glb | Straight_Barricade_B_color | 2k26_barricade_modern_led__Straight_Barricade_B_color.jpg | 146536 | 2048x2048 RGB | colour | #29292a Straight barricade — dark grey, 2048² |
| 2k26_barricade_modern_led.glb | Straight_Barric82cb642a_nrm | 2k26_barricade_modern_led__Straight_Barric82cb642a_nrm.png | 5666116 | 2048x2048 RGB | normal | #7e8f80 Normal map for Straight_Barric82cb642a |
| 2k26_barricade_modern_led.glb | Curved_Barricade_B_color | 2k26_barricade_modern_led__Curved_Barricade_B_color.jpg | 57866 | 1024x1024 RGB | colour | #292829 Curved barricade — dark grey |
| 2k26_barricade_modern_led.glb | Curved_Barricadc71adb20_nrm | 2k26_barricade_modern_led__Curved_Barricadc71adb20_nrm.png | 1399127 | 1024x1024 RGB | normal | #7b987a Normal map for Curved_Barricadc71adb20 |
| 2k26_corner_post.glb | rin_pos00_color | 2k26_corner_post__rin_pos00_color.jpg | 7096 | 512x512 RGB | colour | #abb5b6 Corner post — light silver-grey |
| 2k26_floor.glb | ent_st01_color | 2k26_floor__ent_st01_color.jpg | 11067 | 1024x1024 RGB | colour | #0e0e0e Entrance/stage floor — near-black |
| 2k26_floor.glb | Wall_Painted_Blfc38feb8_nrm | 2k26_floor__Wall_Painted_Blfc38feb8_nrm.png | 695456 | 512x512 RGB | normal | #788395 Normal map for Wall_Painted_Blfc38feb8 |
| 2k26_floor.glb | LED_Bake_Proxy_emissive | 2k26_floor__LED_Bake_Proxy_emissive.jpg | 118110 | 1024x1024 RGB | emissive | #0a0a0a Baked LED glow (shared floor + titantron) |
| 2k26_floor.glb | ent_st01_nrm | 2k26_floor__ent_st01_nrm.png | 12376 | 1024x1024 RGB | normal | #45578a Normal map for ent_st01 |
| 2k26_floor.glb | Diamond_Plate_color | 2k26_floor__Diamond_Plate_color.jpg | 172607 | 1024x1024 RGB | colour | #a4a3a3 Diamond-plate metal floor — light grey |
| 2k26_floor.glb | Diamond_Plate119ba698_nrm | 2k26_floor__Diamond_Plate119ba698_nrm.png | 1959555 | 1024x1024 RGB | normal | #af935f Normal map for Diamond_Plate119ba698 |
| 2k26_led_apron.glb | LED_display_color | 2k26_led_apron__LED_display_color.jpg | 14278 | 256x256 RGB | colour | #171819 LED apron display face — dark |
| 2k26_led_apron.glb | flat5020025d_nrm | 2k26_led_apron__flat5020025d_nrm.png | 374 | 128x128 RGB | normal | #755389 Normal map for flat5020025d |
| 2k26_led_apron.glb | LED_Bulb_01_color | 2k26_led_apron__LED_Bulb_01_color.jpg | 2105 | 256x256 RGB | colour | #161616 LED bulb strip colour (dark; glow is in emissive) |
| 2k26_led_apron.glb | LED_Bulb_0110e78928_nrm | 2k26_led_apron__LED_Bulb_0110e78928_nrm.png | 43979 | 256x256 RGB | normal | #546872 Normal map for LED_Bulb_0110e78928 |
| 2k26_led_apron.glb | LED_Bulb_01_emissive | 2k26_led_apron__LED_Bulb_01_emissive.jpg | 3148 | 256x256 RGB | emissive | #0e0e0e LED bulb glow |
| 2k26_led_apron.glb | caa_ptn_1_color | 2k26_led_apron__caa_ptn_1_color.jpg | 3356 | 1024x512 RGB | colour | #f1f1f1 White pattern tile (near-white #f1f1f1) |
| 2k26_led_corner_post.glb | LED_Bulb_01_color | 2k26_led_corner_post__LED_Bulb_01_color.jpg | 2105 | 256x256 RGB | colour | #161616 LED bulb strip colour (dark; glow is in emissive) |
| 2k26_led_corner_post.glb | LED_Bulb_01_nrm | 2k26_led_corner_post__LED_Bulb_01_nrm.png | 43979 | 256x256 RGB | normal | #546872 Normal map for LED_Bulb_01 |
| 2k26_led_corner_post.glb | LED_Bulb_01_emissive | 2k26_led_corner_post__LED_Bulb_01_emissive.jpg | 3148 | 256x256 RGB | emissive | #0e0e0e LED bulb glow |
| 2k26_led_corner_post.glb | LED_post_color | 2k26_led_corner_post__LED_post_color.jpg | 4791 | 1024x512 RGB | colour | #000001 LED corner-post face — black |
| 2k26_led_corner_post.glb | LED_post_nrm | 2k26_led_corner_post__LED_post_nrm.png | 933626 | 1024x512 RGB | normal | #868b77 Normal map for LED_post |
| 2k26_led_corner_post.glb | caa_ptn_1_color | 2k26_led_corner_post__caa_ptn_1_color.jpg | 290 | 32x32 RGB | colour | #f1f1f1 White pattern tile (near-white #f1f1f1) |
| 2k26_ring_mat.glb | ring_mat_color | 2k26_ring_mat__ring_mat_color.jpg | 305195 | 2048x2048 RGB | colour | #687d8c Ring canvas — grey-blue, the mat surface itself |
| 2k26_ring_mat.glb | ring_mat_nrm | 2k26_ring_mat__ring_mat_nrm.png | 4865515 | 2048x2048 RGB | normal | #6b8878 Normal map for ring_mat |
| 2k26_ring_mat.glb | ring_mat_GI_color | 2k26_ring_mat__ring_mat_GI_color.jpg | 307 | 64x64 RGB | colour (GI/lightmap, tiny) | #5f5f5f  |
| 2k26_rope.glb | rope_color | 2k26_rope__rope_color.jpg | 25293 | 512x256 RGB | colour | #b51413 Ring rope — red (#b51413) |
| 2k26_rope.glb | rope02e16366_nrm | 2k26_rope__rope02e16366_nrm.png | 327294 | 512x256 RGB | normal | #99816c Normal map for rope02e16366 |
| 2k26_stadium_chair.glb | sta_chair_color | 2k26_stadium_chair__sta_chair_color.jpg | 1894 | 512x256 RGB | colour | #303233 Stadium chair — dark grey |
| 2k26_stadium_chair.glb | sta_chaircb244e8e_nrm | 2k26_stadium_chair__sta_chaircb244e8e_nrm.png | 247944 | 512x256 RGB | normal | #6a8075 Normal map for sta_chaircb244e8e |
| 2k26_titantron.glb | Metal_Painted_Black_color | 2k26_titantron__Metal_Painted_Black_color.jpg | 138637 | 1024x1024 RGB | colour | #262626 Black painted metal (titantron frame/truss) |
| 2k26_titantron.glb | Metal_Painted_B5e50eff1_nrm | 2k26_titantron__Metal_Painted_B5e50eff1_nrm.png | 2074784 | 1024x1024 RGB | normal | #5c9793 Normal map for Metal_Painted_B5e50eff1 |
| 2k26_titantron.glb | Stage_Tron_01_color | 2k26_titantron__Stage_Tron_01_color.jpg | 6428 | 1024x1024 RGB | colour | #1c1c1c Titantron screen surround — near-black |
| 2k26_titantron.glb | Stage_Tron_4x4b2abeb5b_nrm | 2k26_titantron__Stage_Tron_4x4b2abeb5b_nrm.png | 355321 | 1024x1024 RGB | normal | #6a768e Normal map for Stage_Tron_4x4b2abeb5b |
| 2k26_titantron.glb | LED_Bulb_01_emissive | 2k26_titantron__LED_Bulb_01_emissive.jpg | 3148 | 256x256 RGB | emissive | #0e0e0e LED bulb glow |
| 2k26_titantron.glb | LED_Bake_Proxy_emissive | 2k26_titantron__LED_Bake_Proxy_emissive.jpg | 118110 | 1024x1024 RGB | emissive | #0a0a0a Baked LED glow (shared floor + titantron) |
| 2k26_titantron.glb | caa_ptn_1_color | 2k26_titantron__caa_ptn_1_color.jpg | 3356 | 1024x512 RGB | colour | #f1f1f1 White pattern tile (near-white #f1f1f1) |
| 2k26_turnbuckle.glb | turnbuckle_color | 2k26_turnbuckle__turnbuckle_color.jpg | 35984 | 512x512 RGB | colour | #402f2c Turnbuckle — dark brown-grey |
| 2k26_turnbuckle_cover.glb | tb_cover_color | 2k26_turnbuckle_cover__tb_cover_color.jpg | 23092 | 512x512 RGB | colour | #282827 Turnbuckle cover/pad — near-black |
| 2k26_turnbuckle_cover.glb | tb_cover_nrm | 2k26_turnbuckle_cover__tb_cover_nrm.png | 596058 | 512x512 RGB | normal | #7e8777 Normal map for tb_cover |

Deduplication note (same bytes, different GLBs — use one copy): `LED_Bulb_01_color/nrm/emissive` ×4 GLBs (barricade_full_a/b, led_apron, led_corner_post; emissive also in titantron); `apron_01_nrm` + `apron_01_GI_color` shared by apron01 + apron01_sd2024; `caa_ptn_1_color` shared by led_apron + led_corner_post + titantron; `LED_Bake_Proxy_emissive` shared by floor + titantron.

## B. WrestleMania XIX (WMXIX) textures — in the Bannon repo, NOT downloaded

Location in repo: `mhvnsnt/Bannon` → `assets/stages/wmxix/textures/` (branch ref `eb352e4b…`, listed 2026-11-22 via GitHub `get_file_contents`). **1,167 PNGs, all `.png`, total 17,593,904 bytes (~16.8 MB).** Listed via the API only — nothing was downloaded here; dimensions are unknown until a file is fetched.

Structure: 19 subdirectories, no deeper nesting. Per-directory counts:

| Subdir | Files | What it looks like (by name) |
|---|---|---|
| `00` | 75 | Arena shell: `ar_*`, `rw*` (ring-wall?), `rr_*`, `kan*` (signs), `rope.png`, `kage` (shadow), `st_au_*` (audience?) |
| `02` | 54 | Same family as `00`: `ar_*`, `ss*` (seats?), `rope.png`, `st_au_*` |
| `0_0` | 63 | Backstage/building: `kabe_*` (wall), `yuka_*` (floor), `hasira*` (pillar), `ita_*` (board), `kaidan*` (stairs), `katen_*` (curtain), `biru_*` (building), `door_02`, `tekin_*` (ceiling?) |
| `0_1` | 66 | Same building set, variant B: + `haikei*` (backdrop), `light_01–03` |
| `0_2` | 73 | Building set, variant C: + `dramu_*` (drum), `logo_02/03`, `dono`, `kaku` |
| `0_3` | 69 | Building set, variant D: + `haikei04–06`, `light_07` |
| `1_0` | 63 | Sewer/industrial: `s01–s41` series, `gesui_*` (drain), `paipu_*` (pipe), `mizu_*` (water), `dramu_*`, `kage_*` (shadow), `obuje_*` (object) |
| `1_1` | 76 | Same industrial set + `OBJ_24/25/29`, `kami_*` (paper), `kemuri01` (smoke), `trakku` (truck) |
| `1_2` | 76 | **Identical file list to `1_1`** (same 76 names) |
| `1_3` | 76 | **Identical file list to `1_1`** |
| `1_4` | 76 | **Identical file list to `1_1`** |
| `2_0` | 109 | Street/exterior: `yuka_*` (floor/ground), `kabe_*`, `fuku_*` (cloth), `mado_*` (window), `moji_*` (lettering/signs), `tenjo_*` (ceiling), `yane_*` (roof), `sky.png`, `parking1`, `shop_01`, `car` absent here |
| `2_1` | 110 | Same street set + `s41.png` |
| `2_2` | 98 | Same street set + `car_00.png`, `car_000.png`, `logo.png` |
| `5_0` | 2 | `setumai.png`, `test_wall.png` — test/odds and ends |
| `5_1` | 8 | `gake.png`, `h_1/h_2`, `t_1/t_2/t3`, `ten_1`, `zigoku.png` — small set |
| `f01` | 4 | `f01.png`, `f01s.png`, `f02.png`, `tei__grow.png` |
| `kaijo_x8` | 55 | Arena variant: `ar_*`, `x8_01–12`, `wm_gt_*`, `wm_dm_*`, `fen_*` (fence), `rope.png`, `sc_01` |
| `ring` | 14 | Ring-only: `ar_00/02/05/06/07/08/a3/b3/c3/d3`, `l_lan02`, `l_phon`, `rope.png`, `sc_01` |

### Arena/stage vs wrestler textures — verdict: ALL stage/arena, NO wrestler textures

Evidence: 408 unique basenames across the 1,167 files; 246 of them repeat in more than one subdir (shared stage library, not per-character files). A keyword sweep for wrestler-like names (`face`, `body`, `skin`, `hair`, `wrestler`, `chara`, `costume`, `tattoo`, `boot`, `glove`, `mask`, `pants`, `shirt`) returned **0 hits**. Every name is a stage/architecture term. Japanese glossary (names are romanised Japanese): `kabe` = wall (135 files), `yuka` = floor/ground (87), `nuki` = beam/penetration (60), `tekin` = ceiling (43), `hasira` = pillar/post (23), `ita` = board/plank (12), `kaidan` = stairs (26), `katen` = curtain (12), `fuku` = cloth/fabric (21), `ami` = net/mesh (22), `haikei` = backdrop (several), `kage` = shadow (28), `mado` = window, `tenjo` = ceiling, `yane` = roof, `gesui` = drain/gutter, `paipu` = pipe, `mizu` = water, `biru` = building, `dramu` = drum/barrel, `moji` = lettering/sign text, `light`/`spot` = light fixtures, `saku` = fence, `fence`/`fen` = fence, `sky` = sky backdrop, `logo` = logos.

### Full WMXIX file list (all 1,167 — dir/name, size in bytes in the source list)

- `00/RW01.png	20345`
- `00/add.png	30089`
- `00/ar_00.png	21820`
- `00/ar_04.png	11949`
- `00/ar_06.png	377`
- `00/ar_07.png	7687`
- `00/ar_08.png	4687`
- `00/ar_09.png	4312`
- `00/ar_a3.png	63872`
- `00/kage.png	733`
- `00/kan01.png	4121`
- `00/kan04.png	949`
- `00/kan05.png	3420`
- `00/kan06.png	155`
- `00/l_phon.png	807`
- `00/rope.png	1341`
- `00/rr_16.png	374`
- `00/rr_23.png	230`
- `00/rr_31.png	2506`
- `00/rr_32.png	458`
- `00/rr_38.png	3268`
- `00/rr_54.png	2639`
- `00/rr_57.png	2138`
- `00/rr_66.png	755`
- `00/rr_71.png	2229`
- `00/rr_76.png	1944`
- `00/rr_78.png	4972`
- `00/rw02.png	1877`
- `00/rw03.png	2482`
- `00/rw05.png	14674`
- `00/rw06.png	16783`
- `00/rw07.png	2148`
- `00/rw08.png	2331`
- `00/rw09.png	16767`
- `00/rw10.png	1421`
- `00/rw11.png	10308`
- `00/rw12.png	4732`
- `00/rw13.png	20129`
- `00/rw14.png	13653`
- `00/rw16.png	5556`
- `00/rw18.png	94562`
- `00/rw19.png	1268`
- `00/rw20.png	532`
- `00/rw21.png	25288`
- `00/rw22.png	1222`
- `00/rw23.png	230`
- `00/rw24.png	1573`
- `00/rw25.png	1081`
- `00/rw26.png	2440`
- `00/rw27.png	27039`
- `00/rw28.png	19567`
- `00/rw29.png	2009`
- `00/rw30.png	41892`
- `00/rw31.png	14459`
- `00/rw32.png	18420`
- `00/rw33.png	5095`
- `00/rw34.png	6820`
- `00/rw35.png	9404`
- `00/rw36.png	4701`
- `00/rw37.png	1906`
- `00/rw38.png	4432`
- `00/rw39.png	4286`
- `00/rw40.png	788`
- `00/rw41.png	5665`
- `00/rw42.png	23435`
- `00/rw43.png	8039`
- `00/rw45.png	657`
- `00/rw46.png	1451`
- `00/rw47.png	458`
- `00/st_au_01.png	67292`
- `00/st_au_02.png	66351`
- `00/st_au_03.png	72622`
- `00/st_au_04.png	44053`
- `00/st_au_05.png	46651`
- `00/st_au_06.png	49766`
- `02/add.png	30089`
- `02/ar_00.png	22520`
- `02/ar_04.png	7198`
- `02/ar_06.png	377`
- `02/ar_07.png	7687`
- `02/ar_08.png	4687`
- `02/ar_09.png	14042`
- `02/ar_a3.png	69189`
- `02/kage.png	733`
- `02/kan01.png	4121`
- `02/kan04.png	949`
- `02/kan05.png	3229`
- `02/l_phon.png	807`
- `02/rope.png	1196`
- `02/ss01.png	9686`
- `02/ss02.png	4732`
- `02/ss03.png	54782`
- `02/ss04.png	58415`
- `02/ss06.png	12845`
- `02/ss07.png	12726`
- `02/ss08.png	5095`
- `02/ss09.png	19823`
- `02/ss10.png	6282`
- `02/ss11.png	1208`
- `02/ss12.png	879`
- `02/ss13.png	3583`
- `02/ss14.png	2782`
- `02/ss15.png	4259`
- `02/ss17.png	4857`
- `02/ss18.png	954`
- `02/ss19.png	3174`
- `02/ss20.png	4958`
- `02/ss21.png	4219`
- `02/ss22.png	5598`
- `02/ss23.png	803`
- `02/ss24.png	187`
- `02/ss25.png	1003`
- `02/ss26.png	28619`
- `02/ss27.png	1222`
- `02/ss28.png	483`
- `02/ss29.png	1573`
- `02/ss30.png	2401`
- `02/ss31.png	1451`
- `02/ss32.png	458`
- `02/ss33.png	10195`
- `02/ss35.png	1906`
- `02/ss36.png	4710`
- `02/ss37.png	24578`
- `02/ss38.png	10271`
- `02/st_au_01.png	67292`
- `02/st_au_02.png	66351`
- `02/st_au_03.png	72622`
- `02/st_au_04.png	44053`
- `02/st_au_06.png	49766`
- `0_0/ami_01.png	569`
- `0_0/ami_03.png	525`
- `0_0/ami_05.png	762`
- `0_0/bg.png	55477`
- `0_0/biru_05.png	86`
- `0_0/door_02.png	10300`
- `0_0/hasira01.png	7446`
- `0_0/hasira02.png	3896`
- `0_0/ita_01.png	4126`
- `0_0/ita_02.png	14970`
- `0_0/ita_03.png	4172`
- `0_0/kabe_02.png	124102`
- `0_0/kabe_03.png	1399`
- `0_0/kabe_04.png	2101`
- `0_0/kabe_05.png	1929`
- `0_0/kabe_06.png	4222`
- `0_0/kabe_07.png	933`
- `0_0/kabe_08.png	684`
- `0_0/kabe_09.png	18257`
- `0_0/kabe_10.png	853`
- `0_0/kabe_11.png	10647`
- `0_0/kabe_12.png	25886`
- `0_0/kabe_13.png	28309`
- `0_0/kaidan01.png	566`
- `0_0/kaidan02.png	793`
- `0_0/kaidan03.png	6067`
- `0_0/katen_01.png	22772`
- `0_0/katen_02.png	5757`
- `0_0/katen_03.png	75472`
- `0_0/kodo_01.png	948`
- `0_0/kodo_02.png	2215`
- `0_0/light_09.png	30010`
- `0_0/light_10.png	2645`
- `0_0/logo_01.png	49566`
- `0_0/nuki_02.png	1358`
- `0_0/nuki_03.png	1124`
- `0_0/nuki_04.png	128`
- `0_0/nuki_05.png	826`
- `0_0/saku_01.png	1695`
- `0_0/saku_02.png	588`
- `0_0/san.png	20411`
- `0_0/san_02.png	7187`
- `0_0/spot_01.png	1243`
- `0_0/tekin_01.png	13497`
- `0_0/tekin_02.png	3444`
- `0_0/tekin_03.png	2784`
- `0_0/tekin_04.png	4391`
- `0_0/tekin_05.png	1965`
- `0_0/tekin_06.png	2208`
- `0_0/tekin_07.png	36486`
- `0_0/tekin_08.png	4599`
- `0_0/tekin_09.png	1631`
- `0_0/tekin_10.png	1866`
- `0_0/tekin_11.png	13284`
- `0_0/yuka_01.png	30519`
- `0_0/yuka_07.png	12588`
- `0_0/yuka_08.png	106961`
- `0_0/yuka_09.png	28816`
- `0_0/yuka_10.png	29215`
- `0_0/yuka_11.png	111058`
- `0_0/yuka_12.png	32703`
- `0_0/yuka_15.png	33822`
- `0_0/yuka_17.png	35841`
- `0_1/ami_01.png	569`
- `0_1/ami_02.png	1739`
- `0_1/ami_03.png	525`
- `0_1/ami_04.png	30744`
- `0_1/bg.png	1587`
- `0_1/biru_01.png	3263`
- `0_1/biru_02.png	1419`
- `0_1/biru_04.png	2414`
- `0_1/biru_05.png	86`
- `0_1/biru_06.png	9247`
- `0_1/biru_07.png	8363`
- `0_1/haikei03.png	75379`
- `0_1/haikei06.png	12456`
- `0_1/hasira01.png	7826`
- `0_1/hasira02.png	3898`
- `0_1/ita_01.png	4126`
- `0_1/ita_02.png	15010`
- `0_1/ita_03.png	4171`
- `0_1/kabe_02.png	30059`
- `0_1/kabe_03.png	1387`
- `0_1/kabe_04.png	2102`
- `0_1/kabe_05.png	1929`
- `0_1/kabe_06.png	4502`
- `0_1/kabe_07.png	930`
- `0_1/kabe_08.png	687`
- `0_1/kabe_09.png	18451`
- `0_1/kabe_10.png	894`
- `0_1/kabe_11.png	10638`
- `0_1/kabe_12.png	25855`
- `0_1/kabe_13.png	28415`
- `0_1/kaidan01.png	566`
- `0_1/kaidan02.png	792`
- `0_1/kaidan03.png	6085`
- `0_1/katen_01.png	23590`
- `0_1/katen_02.png	5791`
- `0_1/kodo_01.png	948`
- `0_1/kodo_02.png	2215`
- `0_1/light_01.png	32493`
- `0_1/light_02.png	32424`
- `0_1/light_03.png	22075`
- `0_1/logo_01.png	49783`
- `0_1/nuki_02.png	1237`
- `0_1/nuki_03.png	1134`
- `0_1/nuki_04.png	119`
- `0_1/nuki_05.png	907`
- `0_1/saku_01.png	862`
- `0_1/saku_02.png	586`
- `0_1/spot_01.png	1187`
- `0_1/tekin_01.png	2810`
- `0_1/tekin_02.png	3407`
- `0_1/tekin_03.png	2784`
- `0_1/tekin_04.png	4414`
- `0_1/tekin_05.png	1965`
- `0_1/tekin_06.png	2210`
- `0_1/tekin_07.png	35780`
- `0_1/tekin_08.png	4622`
- `0_1/tekin_09.png	1631`
- `0_1/yuka_01.png	30479`
- `0_1/yuka_07.png	12588`
- `0_1/yuka_08.png	107482`
- `0_1/yuka_09.png	28817`
- `0_1/yuka_10.png	29229`
- `0_1/yuka_11.png	111436`
- `0_1/yuka_12.png	32752`
- `0_1/yuka_14.png	9526`
- `0_1/yuka_15.png	33720`
- `0_2/ami_01.png	569`
- `0_2/ami_03.png	525`
- `0_2/ami_05.png	762`
- `0_2/bg.png	55477`
- `0_2/biru_05.png	86`
- `0_2/dono.png	5312`
- `0_2/door_02.png	10300`
- `0_2/dramu_11.png	7440`
- `0_2/dramu_12.png	5743`
- `0_2/hasira01.png	7446`
- `0_2/hasira02.png	3896`
- `0_2/ita_01.png	4126`
- `0_2/ita_02.png	14970`
- `0_2/ita_03.png	4172`
- `0_2/kabe_02.png	124102`
- `0_2/kabe_03.png	1399`
- `0_2/kabe_04.png	2101`
- `0_2/kabe_05.png	1929`
- `0_2/kabe_06.png	4222`
- `0_2/kabe_07.png	933`
- `0_2/kabe_08.png	684`
- `0_2/kabe_09.png	18257`
- `0_2/kabe_10.png	853`
- `0_2/kabe_11.png	10647`
- `0_2/kabe_12.png	25886`
- `0_2/kabe_13.png	28309`
- `0_2/kabe_14.png	308`
- `0_2/kaidan01.png	566`
- `0_2/kaidan02.png	793`
- `0_2/kaidan03.png	6067`
- `0_2/kaku.png	338`
- `0_2/katen_01.png	22772`
- `0_2/katen_02.png	5757`
- `0_2/katen_03.png	75472`
- `0_2/kodo_01.png	948`
- `0_2/kodo_02.png	2215`
- `0_2/light_09.png	30010`
- `0_2/light_10.png	2645`
- `0_2/logo_01.png	49566`
- `0_2/logo_02.png	24076`
- `0_2/logo_03.png	971`
- `0_2/nuki_02.png	1358`
- `0_2/nuki_03.png	1124`
- `0_2/nuki_04.png	128`
- `0_2/nuki_05.png	826`
- `0_2/saku_01.png	1695`
- `0_2/saku_02.png	588`
- `0_2/san.png	20411`
- `0_2/san_02.png	7187`
- `0_2/spot_01.png	1243`
- `0_2/tekin_01.png	13497`
- `0_2/tekin_02.png	3444`
- `0_2/tekin_03.png	2784`
- `0_2/tekin_04.png	4391`
- `0_2/tekin_05.png	1965`
- `0_2/tekin_06.png	2208`
- `0_2/tekin_07.png	36486`
- `0_2/tekin_08.png	4599`
- `0_2/tekin_09.png	1631`
- `0_2/tekin_10.png	1866`
- `0_2/tekin_11.png	13284`
- `0_2/tekin_12.png	7511`
- `0_2/tekin_14.png	8371`
- `0_2/turu.png	18195`
- `0_2/yuka_01.png	30519`
- `0_2/yuka_07.png	12588`
- `0_2/yuka_08.png	117127`
- `0_2/yuka_09.png	28816`
- `0_2/yuka_10.png	29215`
- `0_2/yuka_11.png	111058`
- `0_2/yuka_12.png	32703`
- `0_2/yuka_15.png	33822`
- `0_2/yuka_17.png	35841`
- `0_3/ami_01.png	569`
- `0_3/ami_02.png	1745`
- `0_3/ami_03.png	525`
- `0_3/ami_05.png	302`
- `0_3/biru_01.png	3257`
- `0_3/biru_02.png	1422`
- `0_3/biru_04.png	2387`
- `0_3/biru_05.png	86`
- `0_3/biru_06.png	9211`
- `0_3/biru_07.png	8519`
- `0_3/door_02.png	10300`
- `0_3/haikei03.png	72669`
- `0_3/haikei04.png	207745`
- `0_3/haikei05.png	16710`
- `0_3/haikei06.png	12463`
- `0_3/hasira01.png	7824`
- `0_3/hasira02.png	3896`
- `0_3/ita_01.png	4126`
- `0_3/ita_02.png	14970`
- `0_3/ita_03.png	4172`
- `0_3/kabe_02.png	30042`
- `0_3/kabe_03.png	1399`
- `0_3/kabe_04.png	2101`
- `0_3/kabe_05.png	1929`
- `0_3/kabe_06.png	4222`
- `0_3/kabe_07.png	933`
- `0_3/kabe_08.png	684`
- `0_3/kabe_09.png	18257`
- `0_3/kabe_10.png	853`
- `0_3/kabe_11.png	10647`
- `0_3/kabe_12.png	25886`
- `0_3/kabe_13.png	28309`
- `0_3/kaidan01.png	566`
- `0_3/kaidan02.png	793`
- `0_3/kaidan03.png	6067`
- `0_3/katen_01.png	23546`
- `0_3/katen_02.png	5757`
- `0_3/kodo_01.png	948`
- `0_3/kodo_02.png	2215`
- `0_3/light_01.png	27603`
- `0_3/light_02.png	28178`
- `0_3/light_03.png	23389`
- `0_3/light_07.png	2659`
- `0_3/logo_01.png	49566`
- `0_3/nuki_02.png	1358`
- `0_3/nuki_03.png	1124`
- `0_3/nuki_04.png	128`
- `0_3/nuki_05.png	826`
- `0_3/saku_01.png	875`
- `0_3/saku_02.png	588`
- `0_3/spot_01.png	1243`
- `0_3/tekin_01.png	2803`
- `0_3/tekin_02.png	3405`
- `0_3/tekin_03.png	2784`
- `0_3/tekin_04.png	4391`
- `0_3/tekin_05.png	1965`
- `0_3/tekin_06.png	2208`
- `0_3/tekin_07.png	36486`
- `0_3/tekin_08.png	4599`
- `0_3/tekin_09.png	1631`
- `0_3/tekin_10.png	1866`
- `0_3/yuka_01.png	30519`
- `0_3/yuka_07.png	12588`
- `0_3/yuka_08.png	106961`
- `0_3/yuka_09.png	28816`
- `0_3/yuka_10.png	29215`
- `0_3/yuka_11.png	111058`
- `0_3/yuka_12.png	32703`
- `0_3/yuka_15.png	33822`
- `1_0/dramu_1.png	8090`
- `1_0/dramu_3.png	7864`
- `1_0/dramu_4.png	5910`
- `1_0/dramu_9.png	7714`
- `1_0/gesui_01.png	35756`
- `1_0/kabe_01.png	12239`
- `1_0/kabe_03.png	25848`
- `1_0/kabe_04.png	102967`
- `1_0/kage_01.png	2139`
- `1_0/kage_02.png	1494`
- `1_0/kage_03.png	1555`
- `1_0/kage_04.png	139`
- `1_0/kage_05.png	639`
- `1_0/kaidan01.png	5790`
- `1_0/kaidan02.png	24117`
- `1_0/mizu_01.png	26442`
- `1_0/obuje_01.png	20173`
- `1_0/obuje_02.png	6751`
- `1_0/obuje_03.png	5273`
- `1_0/paipu_01.png	6365`
- `1_0/paipu_02.png	533`
- `1_0/s01.png	191868`
- `1_0/s02.png	9215`
- `1_0/s03.png	188287`
- `1_0/s04.png	2862`
- `1_0/s05.png	69348`
- `1_0/s06.png	669`
- `1_0/s07.png	1291`
- `1_0/s08.png	7621`
- `1_0/s09.png	14749`
- `1_0/s11.png	156601`
- `1_0/s12.png	2823`
- `1_0/s13.png	6295`
- `1_0/s14.png	1711`
- `1_0/s15.png	74224`
- `1_0/s16.png	4710`
- `1_0/s17.png	5853`
- `1_0/s18.png	4214`
- `1_0/s19.png	4324`
- `1_0/s20.png	1499`
- `1_0/s21.png	5558`
- `1_0/s22.png	134`
- `1_0/s23.png	2927`
- `1_0/s24.png	48300`
- `1_0/s25.png	259`
- `1_0/s26.png	24069`
- `1_0/s27.png	742`
- `1_0/s28.png	56767`
- `1_0/s29.png	946`
- `1_0/s30.png	7412`
- `1_0/s31.png	903`
- `1_0/s32.png	134`
- `1_0/s34.png	2857`
- `1_0/s35.png	1342`
- `1_0/s36.png	7897`
- `1_0/s37.png	35700`
- `1_0/s40.png	526`
- `1_0/s41.png	5248`
- `1_0/s_00.png	275763`
- `1_0/san.png	20411`
- `1_0/warp.png	61916`
- `1_0/yuka_01.png	55465`
- `1_0/yuka_02.png	21644`
- `1_1/OBJ_24.png	5380`
- `1_1/OBJ_25.png	2980`
- `1_1/OBJ_29_1.png	7210`
- `1_1/OBJ_29_2.png	5821`
- `1_1/ami_01.png	569`
- `1_1/ami_03.png	525`
- `1_1/dramu_1.png	8090`
- `1_1/dramu_9.png	7714`
- `1_1/gesui_02.png	123177`
- `1_1/gesui_03.png	3807`
- `1_1/haikei01.png	17629`
- `1_1/kabe_01.png	1380`
- `1_1/kabe_03.png	25848`
- `1_1/kabe_04.png	7459`
- `1_1/kage_01.png	2139`
- `1_1/kage_02.png	1494`
- `1_1/kage_03.png	1153`
- `1_1/kage_04.png	139`
- `1_1/kage_05.png	639`
- `1_1/kaidan01.png	7039`
- `1_1/kaidan02.png	24117`
- `1_1/kami_01.png	1089`
- `1_1/kami_02.png	1255`
- `1_1/kemuri01.png	8432`
- `1_1/light_01.png	1703`
- `1_1/light_02.png	2154`
- `1_1/mizu_01.png	17056`
- `1_1/nuki_01.png	1494`
- `1_1/nuki_02.png	79`
- `1_1/obuje_01.png	20173`
- `1_1/obuje_02.png	6751`
- `1_1/obuje_03.png	5273`
- `1_1/paipu_01.png	6365`
- `1_1/paipu_02.png	533`
- `1_1/s01.png	191868`
- `1_1/s03.png	182117`
- `1_1/s04.png	2862`
- `1_1/s05.png	4998`
- `1_1/s06.png	686`
- `1_1/s07.png	1291`
- `1_1/s08.png	7699`
- `1_1/s09.png	14749`
- `1_1/s11_02.png	29386`
- `1_1/s12.png	3320`
- `1_1/s13.png	6295`
- `1_1/s14.png	1711`
- `1_1/s15.png	18173`
- `1_1/s16.png	5160`
- `1_1/s17.png	5853`
- `1_1/s18.png	4214`
- `1_1/s19.png	4324`
- `1_1/s20.png	1499`
- `1_1/s21.png	5558`
- `1_1/s22.png	134`
- `1_1/s23.png	2872`
- `1_1/s24.png	27853`
- `1_1/s25.png	259`
- `1_1/s26.png	16017`
- `1_1/s27.png	753`
- `1_1/s28.png	56767`
- `1_1/s29.png	946`
- `1_1/s30.png	2564`
- `1_1/s31.png	903`
- `1_1/s32.png	134`
- `1_1/s34.png	2857`
- `1_1/s35.png	1342`
- `1_1/s36.png	9550`
- `1_1/s37.png	41222`
- `1_1/s40.png	526`
- `1_1/s41.png	5248`
- `1_1/s_00.png	278640`
- `1_1/san.png	3703`
- `1_1/trakku.png	5060`
- `1_1/warp.png	61916`
- `1_1/yuka_01.png	55465`
- `1_1/yuka_02.png	21644`
- `1_2/OBJ_24.png	5380`
- `1_2/OBJ_25.png	2980`
- `1_2/OBJ_29_1.png	7210`
- `1_2/OBJ_29_2.png	5821`
- `1_2/ami_01.png	569`
- `1_2/ami_03.png	525`
- `1_2/dramu_1.png	8090`
- `1_2/dramu_9.png	7714`
- `1_2/gesui_02.png	123177`
- `1_2/gesui_03.png	3807`
- `1_2/haikei01.png	17629`
- `1_2/kabe_01.png	1380`
- `1_2/kabe_03.png	25848`
- `1_2/kabe_04.png	7459`
- `1_2/kage_01.png	2139`
- `1_2/kage_02.png	1494`
- `1_2/kage_03.png	1153`
- `1_2/kage_04.png	139`
- `1_2/kage_05.png	639`
- `1_2/kaidan01.png	7039`
- `1_2/kaidan02.png	24117`
- `1_2/kami_01.png	1089`
- `1_2/kami_02.png	1255`
- `1_2/kemuri01.png	8432`
- `1_2/light_01.png	1703`
- `1_2/light_02.png	2154`
- `1_2/mizu_01.png	17056`
- `1_2/nuki_01.png	1494`
- `1_2/nuki_02.png	79`
- `1_2/obuje_01.png	20173`
- `1_2/obuje_02.png	6751`
- `1_2/obuje_03.png	5273`
- `1_2/paipu_01.png	6365`
- `1_2/paipu_02.png	533`
- `1_2/s01.png	191868`
- `1_2/s03.png	182117`
- `1_2/s04.png	2862`
- `1_2/s05.png	4998`
- `1_2/s06.png	686`
- `1_2/s07.png	1291`
- `1_2/s08.png	7699`
- `1_2/s09.png	14749`
- `1_2/s11_02.png	29386`
- `1_2/s12.png	3320`
- `1_2/s13.png	6295`
- `1_2/s14.png	1711`
- `1_2/s15.png	18173`
- `1_2/s16.png	5160`
- `1_2/s17.png	5853`
- `1_2/s18.png	4214`
- `1_2/s19.png	4324`
- `1_2/s20.png	1499`
- `1_2/s21.png	5558`
- `1_2/s22.png	134`
- `1_2/s23.png	2872`
- `1_2/s24.png	27853`
- `1_2/s25.png	259`
- `1_2/s26.png	16017`
- `1_2/s27.png	753`
- `1_2/s28.png	56767`
- `1_2/s29.png	946`
- `1_2/s30.png	2564`
- `1_2/s31.png	903`
- `1_2/s32.png	134`
- `1_2/s34.png	2857`
- `1_2/s35.png	1342`
- `1_2/s36.png	9550`
- `1_2/s37.png	41222`
- `1_2/s40.png	526`
- `1_2/s41.png	5248`
- `1_2/s_00.png	278640`
- `1_2/san.png	3703`
- `1_2/trakku.png	5060`
- `1_2/warp.png	61916`
- `1_2/yuka_01.png	55465`
- `1_2/yuka_02.png	21644`
- `1_3/OBJ_24.png	5380`
- `1_3/OBJ_25.png	2980`
- `1_3/OBJ_29_1.png	7210`
- `1_3/OBJ_29_2.png	5821`
- `1_3/ami_01.png	569`
- `1_3/ami_03.png	525`
- `1_3/dramu_1.png	8090`
- `1_3/dramu_9.png	7714`
- `1_3/gesui_02.png	123177`
- `1_3/gesui_03.png	3807`
- `1_3/haikei01.png	17629`
- `1_3/kabe_01.png	1380`
- `1_3/kabe_03.png	25848`
- `1_3/kabe_04.png	7459`
- `1_3/kage_01.png	2139`
- `1_3/kage_02.png	1494`
- `1_3/kage_03.png	1153`
- `1_3/kage_04.png	139`
- `1_3/kage_05.png	639`
- `1_3/kaidan01.png	7039`
- `1_3/kaidan02.png	24117`
- `1_3/kami_01.png	1089`
- `1_3/kami_02.png	1255`
- `1_3/kemuri01.png	8432`
- `1_3/light_01.png	1703`
- `1_3/light_02.png	2154`
- `1_3/mizu_01.png	17056`
- `1_3/nuki_01.png	1494`
- `1_3/nuki_02.png	79`
- `1_3/obuje_01.png	20173`
- `1_3/obuje_02.png	6751`
- `1_3/obuje_03.png	5273`
- `1_3/paipu_01.png	6365`
- `1_3/paipu_02.png	533`
- `1_3/s01.png	191868`
- `1_3/s03.png	182117`
- `1_3/s04.png	2862`
- `1_3/s05.png	4998`
- `1_3/s06.png	686`
- `1_3/s07.png	1291`
- `1_3/s08.png	7699`
- `1_3/s09.png	14749`
- `1_3/s11_02.png	29386`
- `1_3/s12.png	3320`
- `1_3/s13.png	6295`
- `1_3/s14.png	1711`
- `1_3/s15.png	18173`
- `1_3/s16.png	5160`
- `1_3/s17.png	5853`
- `1_3/s18.png	4214`
- `1_3/s19.png	4324`
- `1_3/s20.png	1499`
- `1_3/s21.png	5558`
- `1_3/s22.png	134`
- `1_3/s23.png	2872`
- `1_3/s24.png	27853`
- `1_3/s25.png	259`
- `1_3/s26.png	16017`
- `1_3/s27.png	753`
- `1_3/s28.png	56767`
- `1_3/s29.png	946`
- `1_3/s30.png	2564`
- `1_3/s31.png	903`
- `1_3/s32.png	134`
- `1_3/s34.png	2857`
- `1_3/s35.png	1342`
- `1_3/s36.png	9550`
- `1_3/s37.png	41222`
- `1_3/s40.png	526`
- `1_3/s41.png	5248`
- `1_3/s_00.png	278640`
- `1_3/san.png	3703`
- `1_3/trakku.png	5060`
- `1_3/warp.png	61916`
- `1_3/yuka_01.png	55465`
- `1_3/yuka_02.png	21644`
- `1_4/OBJ_24.png	5380`
- `1_4/OBJ_25.png	2980`
- `1_4/OBJ_29_1.png	7210`
- `1_4/OBJ_29_2.png	5821`
- `1_4/ami_01.png	569`
- `1_4/ami_03.png	525`
- `1_4/dramu_1.png	8090`
- `1_4/dramu_9.png	7714`
- `1_4/gesui_02.png	123177`
- `1_4/gesui_03.png	3807`
- `1_4/haikei01.png	17629`
- `1_4/kabe_01.png	1380`
- `1_4/kabe_03.png	25848`
- `1_4/kabe_04.png	7459`
- `1_4/kage_01.png	2139`
- `1_4/kage_02.png	1494`
- `1_4/kage_03.png	1153`
- `1_4/kage_04.png	139`
- `1_4/kage_05.png	639`
- `1_4/kaidan01.png	7039`
- `1_4/kaidan02.png	24117`
- `1_4/kami_01.png	1089`
- `1_4/kami_02.png	1255`
- `1_4/kemuri01.png	8432`
- `1_4/light_01.png	1703`
- `1_4/light_02.png	2154`
- `1_4/mizu_01.png	17056`
- `1_4/nuki_01.png	1494`
- `1_4/nuki_02.png	79`
- `1_4/obuje_01.png	20173`
- `1_4/obuje_02.png	6751`
- `1_4/obuje_03.png	5273`
- `1_4/paipu_01.png	6365`
- `1_4/paipu_02.png	533`
- `1_4/s01.png	191868`
- `1_4/s03.png	182117`
- `1_4/s04.png	2862`
- `1_4/s05.png	4998`
- `1_4/s06.png	686`
- `1_4/s07.png	1291`
- `1_4/s08.png	7699`
- `1_4/s09.png	14749`
- `1_4/s11_02.png	29386`
- `1_4/s12.png	3320`
- `1_4/s13.png	6295`
- `1_4/s14.png	1711`
- `1_4/s15.png	18173`
- `1_4/s16.png	5160`
- `1_4/s17.png	5853`
- `1_4/s18.png	4214`
- `1_4/s19.png	4324`
- `1_4/s20.png	1499`
- `1_4/s21.png	5558`
- `1_4/s22.png	134`
- `1_4/s23.png	2872`
- `1_4/s24.png	27853`
- `1_4/s25.png	259`
- `1_4/s26.png	16017`
- `1_4/s27.png	753`
- `1_4/s28.png	56767`
- `1_4/s29.png	946`
- `1_4/s30.png	2564`
- `1_4/s31.png	903`
- `1_4/s32.png	134`
- `1_4/s34.png	2857`
- `1_4/s35.png	1342`
- `1_4/s36.png	9550`
- `1_4/s37.png	41222`
- `1_4/s40.png	526`
- `1_4/s41.png	5248`
- `1_4/s_00.png	278640`
- `1_4/san.png	3703`
- `1_4/trakku.png	5060`
- `1_4/warp.png	61916`
- `1_4/yuka_01.png	55465`
- `1_4/yuka_02.png	21644`
- `2_0/densyoku.png	3050`
- `2_0/door_01.png	4052`
- `2_0/exit_01.png	751`
- `2_0/fence_03.png	1400`
- `2_0/fuku_01.png	2514`
- `2_0/fuku_02.png	1492`
- `2_0/fuku_03.png	2567`
- `2_0/fuku_04.png	2561`
- `2_0/fuku_05.png	1462`
- `2_0/fuku_06.png	1687`
- `2_0/fuku_07.png	1733`
- `2_0/hasira01.png	9902`
- `2_0/hasira03.png	5280`
- `2_0/hasira04.png	6385`
- `2_0/hasira06.png	2467`
- `2_0/hasira07.png	4663`
- `2_0/kabe_03.png	5171`
- `2_0/kabe_04.png	6900`
- `2_0/kabe_05.png	16264`
- `2_0/kabe_06.png	3639`
- `2_0/kabe_07.png	1946`
- `2_0/kabe_09.png	776`
- `2_0/kabe_10.png	3244`
- `2_0/kabe_14.png	5483`
- `2_0/kabe_16.png	2860`
- `2_0/kabe_17.png	716`
- `2_0/kabe_18.png	10471`
- `2_0/kabe_20.png	14916`
- `2_0/kabe_21.png	3992`
- `2_0/kabe_22.png	1684`
- `2_0/kabe_23.png	7373`
- `2_0/kabe_24.png	1140`
- `2_0/kabe_28.png	6290`
- `2_0/kabe_29.png	3884`
- `2_0/kabe_30.png	2114`
- `2_0/kabe_34.png	8309`
- `2_0/kabe_36.png	17761`
- `2_0/kabe_37.png	6483`
- `2_0/kabe_40.png	6561`
- `2_0/kabe_42.png	5247`
- `2_0/kabe_45.png	6913`
- `2_0/kage_02.png	1416`
- `2_0/kaidan02.png	1071`
- `2_0/kaidan03.png	1213`
- `2_0/katen_01.png	7777`
- `2_0/l_01.png	217`
- `2_0/l_02.png	997`
- `2_0/light01g.png	79`
- `2_0/light_01.png	756`
- `2_0/light_04.png	167`
- `2_0/light_05.png	180`
- `2_0/light_t.png	30343`
- `2_0/light_u.png	30852`
- `2_0/mado_02.png	1249`
- `2_0/mado_03.png	19640`
- `2_0/moji_01.png	1326`
- `2_0/moji_02.png	1068`
- `2_0/moji_03.png	1597`
- `2_0/moji_04.png	236`
- `2_0/moji_05.png	546`
- `2_0/moji_06.png	1091`
- `2_0/nuki_01.png	261`
- `2_0/nuki_02.png	78`
- `2_0/nuki_03.png	1061`
- `2_0/nuki_04.png	862`
- `2_0/nuki_05.png	1058`
- `2_0/nuki_07.png	4072`
- `2_0/nuki_08.png	2064`
- `2_0/nuki_09.png	2817`
- `2_0/nuki_10.png	3737`
- `2_0/nuki_12.png	1051`
- `2_0/nuki_15.png	2362`
- `2_0/nuki_16.png	202`
- `2_0/obuje_04.png	10229`
- `2_0/obuje_05.png	838`
- `2_0/obuje_07.png	1113`
- `2_0/obuje_11.png	1717`
- `2_0/parking1.png	1465`
- `2_0/posta_01.png	12506`
- `2_0/posta_02.png	3314`
- `2_0/posta_03.png	9308`
- `2_0/s09.png	14749`
- `2_0/saku_01.png	577`
- `2_0/shop_01.png	23042`
- `2_0/sky.png	20408`
- `2_0/spot_01.png	507`
- `2_0/tenjo_01.png	1133`
- `2_0/tenjo_02.png	1028`
- `2_0/tenjo_05.png	897`
- `2_0/tenjo_06.png	1268`
- `2_0/test_01.png	78`
- `2_0/tetsu_01.png	4697`
- `2_0/warp.png	61916`
- `2_0/yane_01.png	2046`
- `2_0/yuka_03.png	6925`
- `2_0/yuka_04.png	6294`
- `2_0/yuka_05.png	5104`
- `2_0/yuka_06.png	5067`
- `2_0/yuka_07.png	475`
- `2_0/yuka_08.png	14575`
- `2_0/yuka_09.png	5882`
- `2_0/yuka_10.png	8775`
- `2_0/yuka_11.png	8730`
- `2_0/yuka_12.png	7352`
- `2_0/yuka_13.png	6566`
- `2_0/yuka_16.png	8158`
- `2_0/yuka_18.png	30800`
- `2_0/yuka_19.png	21059`
- `2_0/yuka_20.png	7003`
- `2_1/densyoku.png	3050`
- `2_1/door_01.png	4052`
- `2_1/exit_01.png	751`
- `2_1/fence_03.png	1400`
- `2_1/fuku_01.png	2514`
- `2_1/fuku_02.png	1492`
- `2_1/fuku_03.png	2567`
- `2_1/fuku_04.png	2561`
- `2_1/fuku_05.png	1462`
- `2_1/fuku_06.png	1687`
- `2_1/fuku_07.png	1733`
- `2_1/hasira01.png	9902`
- `2_1/hasira03.png	5280`
- `2_1/hasira04.png	6385`
- `2_1/hasira06.png	2467`
- `2_1/hasira07.png	4663`
- `2_1/kabe_03.png	5171`
- `2_1/kabe_04.png	6900`
- `2_1/kabe_05.png	16264`
- `2_1/kabe_06.png	3639`
- `2_1/kabe_07.png	1946`
- `2_1/kabe_09.png	776`
- `2_1/kabe_10.png	3244`
- `2_1/kabe_14.png	5483`
- `2_1/kabe_16.png	2860`
- `2_1/kabe_17.png	716`
- `2_1/kabe_18.png	10471`
- `2_1/kabe_20.png	14916`
- `2_1/kabe_21.png	3992`
- `2_1/kabe_22.png	1684`
- `2_1/kabe_23.png	7373`
- `2_1/kabe_24.png	1140`
- `2_1/kabe_28.png	6290`
- `2_1/kabe_29.png	3884`
- `2_1/kabe_30.png	2114`
- `2_1/kabe_34.png	8309`
- `2_1/kabe_36.png	17761`
- `2_1/kabe_37.png	6483`
- `2_1/kabe_40.png	6561`
- `2_1/kabe_42.png	5247`
- `2_1/kabe_45.png	6913`
- `2_1/kage_02.png	1416`
- `2_1/kaidan02.png	1071`
- `2_1/kaidan03.png	1213`
- `2_1/katen_01.png	7777`
- `2_1/l_01.png	217`
- `2_1/l_02.png	997`
- `2_1/light01g.png	79`
- `2_1/light_01.png	756`
- `2_1/light_04.png	167`
- `2_1/light_05.png	180`
- `2_1/light_t.png	30343`
- `2_1/light_u.png	30852`
- `2_1/mado_02.png	1249`
- `2_1/mado_03.png	19640`
- `2_1/moji_01.png	1326`
- `2_1/moji_02.png	1068`
- `2_1/moji_03.png	1597`
- `2_1/moji_04.png	236`
- `2_1/moji_05.png	546`
- `2_1/moji_06.png	1091`
- `2_1/nuki_01.png	261`
- `2_1/nuki_02.png	78`
- `2_1/nuki_03.png	1061`
- `2_1/nuki_04.png	862`
- `2_1/nuki_05.png	1058`
- `2_1/nuki_07.png	4072`
- `2_1/nuki_08.png	2064`
- `2_1/nuki_09.png	2817`
- `2_1/nuki_10.png	3737`
- `2_1/nuki_12.png	1051`
- `2_1/nuki_15.png	2362`
- `2_1/nuki_16.png	202`
- `2_1/obuje_04.png	10229`
- `2_1/obuje_05.png	838`
- `2_1/obuje_07.png	1113`
- `2_1/obuje_11.png	1717`
- `2_1/parking1.png	1465`
- `2_1/posta_01.png	12506`
- `2_1/posta_02.png	3314`
- `2_1/posta_03.png	9308`
- `2_1/s09.png	14749`
- `2_1/s41.png	5248`
- `2_1/saku_01.png	577`
- `2_1/shop_01.png	23042`
- `2_1/sky.png	20408`
- `2_1/spot_01.png	507`
- `2_1/tenjo_01.png	1133`
- `2_1/tenjo_02.png	1028`
- `2_1/tenjo_05.png	897`
- `2_1/tenjo_06.png	1268`
- `2_1/test_01.png	78`
- `2_1/tetsu_01.png	4697`
- `2_1/warp.png	61916`
- `2_1/yane_01.png	2046`
- `2_1/yuka_03.png	6925`
- `2_1/yuka_04.png	6294`
- `2_1/yuka_05.png	5104`
- `2_1/yuka_06.png	5067`
- `2_1/yuka_07.png	475`
- `2_1/yuka_08.png	14575`
- `2_1/yuka_09.png	5882`
- `2_1/yuka_10.png	8775`
- `2_1/yuka_11.png	8730`
- `2_1/yuka_12.png	7352`
- `2_1/yuka_13.png	6566`
- `2_1/yuka_16.png	8158`
- `2_1/yuka_18.png	30800`
- `2_1/yuka_19.png	21059`
- `2_1/yuka_20.png	7003`
- `2_2/car_00.png	51047`
- `2_2/car_000.png	54616`
- `2_2/densyoku.png	3050`
- `2_2/door_01.png	4052`
- `2_2/exit_01.png	751`
- `2_2/fence_03.png	1400`
- `2_2/fuku_01.png	2514`
- `2_2/fuku_02.png	1492`
- `2_2/fuku_03.png	2567`
- `2_2/fuku_04.png	2561`
- `2_2/fuku_05.png	1462`
- `2_2/fuku_06.png	1687`
- `2_2/fuku_07.png	1733`
- `2_2/hasira01.png	9902`
- `2_2/hasira03.png	5280`
- `2_2/hasira04.png	6385`
- `2_2/hasira06.png	2467`
- `2_2/hasira07.png	4663`
- `2_2/kabe_03.png	5171`
- `2_2/kabe_04.png	6900`
- `2_2/kabe_05.png	16264`
- `2_2/kabe_09.png	776`
- `2_2/kabe_10.png	3244`
- `2_2/kabe_14.png	5483`
- `2_2/kabe_16.png	2860`
- `2_2/kabe_17.png	716`
- `2_2/kabe_18.png	10471`
- `2_2/kabe_21.png	3992`
- `2_2/kabe_22.png	1684`
- `2_2/kabe_23.png	7373`
- `2_2/kabe_24.png	1140`
- `2_2/kabe_28.png	6290`
- `2_2/kabe_29.png	3884`
- `2_2/kabe_30.png	2114`
- `2_2/kabe_34.png	8309`
- `2_2/kabe_36.png	17761`
- `2_2/kabe_37.png	6483`
- `2_2/kabe_42.png	5247`
- `2_2/kabe_45.png	6913`
- `2_2/kage_02.png	1416`
- `2_2/l_01.png	217`
- `2_2/l_02.png	997`
- `2_2/light01g.png	79`
- `2_2/light_04.png	167`
- `2_2/light_05.png	180`
- `2_2/light_t.png	30343`
- `2_2/light_u.png	30852`
- `2_2/logo.png	51560`
- `2_2/mado_02.png	1249`
- `2_2/mado_03.png	19640`
- `2_2/moji_01.png	1326`
- `2_2/moji_02.png	1068`
- `2_2/moji_03.png	1597`
- `2_2/moji_04.png	236`
- `2_2/moji_05.png	546`
- `2_2/moji_06.png	1091`
- `2_2/nuki_01.png	261`
- `2_2/nuki_02.png	78`
- `2_2/nuki_03.png	1061`
- `2_2/nuki_04.png	862`
- `2_2/nuki_05.png	1058`
- `2_2/nuki_07.png	4072`
- `2_2/nuki_08.png	2064`
- `2_2/nuki_09.png	2817`
- `2_2/nuki_10.png	3737`
- `2_2/nuki_12.png	1051`
- `2_2/nuki_15.png	2362`
- `2_2/nuki_16.png	202`
- `2_2/obuje_04.png	10229`
- `2_2/obuje_05.png	838`
- `2_2/obuje_07.png	1113`
- `2_2/obuje_11.png	1717`
- `2_2/posta_01.png	12506`
- `2_2/posta_02.png	3314`
- `2_2/posta_03.png	9308`
- `2_2/s09.png	14749`
- `2_2/shop_01.png	23042`
- `2_2/sky.png	20408`
- `2_2/spot_01.png	507`
- `2_2/tenjo_01.png	1133`
- `2_2/tenjo_02.png	1028`
- `2_2/tenjo_05.png	897`
- `2_2/test_01.png	78`
- `2_2/tetsu_01.png	4697`
- `2_2/warp.png	61916`
- `2_2/yane_01.png	2046`
- `2_2/yuka_03.png	6925`
- `2_2/yuka_05.png	5104`
- `2_2/yuka_06.png	5067`
- `2_2/yuka_08.png	14575`
- `2_2/yuka_09.png	5882`
- `2_2/yuka_10.png	8775`
- `2_2/yuka_11.png	8730`
- `2_2/yuka_13.png	6566`
- `2_2/yuka_16.png	8158`
- `2_2/yuka_18.png	30800`
- `2_2/yuka_19.png	21059`
- `2_2/yuka_20.png	7003`
- `5_0/setumai.png	14379`
- `5_0/test_wall.png	228`
- `5_1/gake.png	120556`
- `5_1/h_1.png	71167`
- `5_1/h_2.png	35481`
- `5_1/t3.png	18933`
- `5_1/t_1.png	76072`
- `5_1/t_2.png	37724`
- `5_1/ten_1.png	15772`
- `5_1/zigoku.png	127848`
- `f01/f01.png	84260`
- `f01/f01s.png	22207`
- `f01/f02.png	1227`
- `f01/tei__grow.png	247`
- `kaijo_x8/RR_53.png	8343`
- `kaijo_x8/add.png	21410`
- `kaijo_x8/ar_00.png	276495`
- `kaijo_x8/ar_02.png	54032`
- `kaijo_x8/ar_04.png	10112`
- `kaijo_x8/ar_05.png	15918`
- `kaijo_x8/ar_06.png	215`
- `kaijo_x8/ar_07.png	8946`
- `kaijo_x8/ar_08.png	4816`
- `kaijo_x8/ar_15_2.png	16556`
- `kaijo_x8/ar_a3.png	68913`
- `kaijo_x8/ar_b3.png	68913`
- `kaijo_x8/ar_c3.png	4495`
- `kaijo_x8/ar_d3.png	4495`
- `kaijo_x8/au_all.png	21471`
- `kaijo_x8/au_all2.png	5633`
- `kaijo_x8/eixtw.png	137`
- `kaijo_x8/fen_01.png	25087`
- `kaijo_x8/fen_02.png	564`
- `kaijo_x8/fen_03.png	1219`
- `kaijo_x8/fen_03s.png	147`
- `kaijo_x8/fen_03s2.png	122`
- `kaijo_x8/l_lan01.png	2667`
- `kaijo_x8/l_lan02.png	1525`
- `kaijo_x8/l_phon.png	1941`
- `kaijo_x8/li01_01.png	2395`
- `kaijo_x8/li01_02.png	1167`
- `kaijo_x8/rope.png	1607`
- `kaijo_x8/rr_05.png	21290`
- `kaijo_x8/rr_08.png	4250`
- `kaijo_x8/rr_43.png	5879`
- `kaijo_x8/sc_01.png	4502`
- `kaijo_x8/st_au_01.png	35825`
- `kaijo_x8/st_au_02.png	33272`
- `kaijo_x8/st_au_03.png	38128`
- `kaijo_x8/st_au_04.png	29773`
- `kaijo_x8/wm_dm_01.png	6526`
- `kaijo_x8/wm_dm_02.png	7070`
- `kaijo_x8/wm_gt_04.png	8609`
- `kaijo_x8/wm_gt_08.png	37721`
- `kaijo_x8/wm_gt_09.png	3001`
- `kaijo_x8/wm_gt_10.png	22305`
- `kaijo_x8/wm_gt_13.png	167`
- `kaijo_x8/x8_01.png	9108`
- `kaijo_x8/x8_01_2.png	6478`
- `kaijo_x8/x8_02.png	57405`
- `kaijo_x8/x8_03.png	2257`
- `kaijo_x8/x8_04.png	3844`
- `kaijo_x8/x8_05.png	32579`
- `kaijo_x8/x8_06.png	3069`
- `kaijo_x8/x8_07.png	63611`
- `kaijo_x8/x8_08.png	708`
- `kaijo_x8/x8_09.png	167`
- `kaijo_x8/x8_11.png	5424`
- `kaijo_x8/x8_12.png	23995`
- `ring/ar_00.png	245767`
- `ring/ar_02.png	54032`
- `ring/ar_05.png	15918`
- `ring/ar_06.png	215`
- `ring/ar_07.png	7235`
- `ring/ar_08.png	4552`
- `ring/ar_a3.png	54093`
- `ring/ar_b3.png	51236`
- `ring/ar_c3.png	1672`
- `ring/ar_d3.png	1569`
- `ring/l_lan02.png	587`
- `ring/l_phon.png	685`
- `ring/rope.png	1260`
- `ring/sc_01.png	1495`

Duplication warning: `1_1`, `1_2`, `1_3`, `1_4` have identical 76-file name lists (likely the same set copied 4× — verify by hash before assuming 4 distinct variants). Same for the heavy overlap between `0_0`–`0_3` and `2_0`–`2_2`. Unique basenames overall: 408.

## C. TNA Impact TIM textures — decoded PNGs on disk

Location: `~/workspace/bannon-rings-6-8/tim/` — **160 PNG files** (159 textures + `contact_sheet.png`, 1040×900, 838,330 B). Decoded from TNA Impact PS2 TIMs. All are low-res PS2-era textures (mostly 128×256 / 256×128); the `_big` variants are upscales (768×384, 384×384).

### By surface type

| Surface type | Count | Dimensions | Notes |
|---|---|---|---|
| Ring-canvas tile (`MAT1–8` / `RING1–8`) | 64 | 128×256 | 8 tiles per arena × 8 arenas (ARMORY, ENGLAND, FREEDOM, JAPAN, MEXICO, ORLANDO, VEGAS + shared EG). These are the ring-mat canvas pieces — the closest thing in hand to a ring-mat texture for the grey arenas. |
| Floor mat (`FMAT`, `FMAT2`) | 12 | 256×128 (ENGLAND FMAT is 256×256) | Mats/flooring around the ring, per arena. |
| Ring apron (`APRON1`, `APRON2`) | 10 | 256×128 | Per arena (ARMORY, ENGLAND, FREEDOM, JAPAN, VEGAS). |
| Turnbuckle / pad (`TURN1–3`, `TBKT`, `TURNPAD`) | 10 | 128×128 (TURNPAD 128×64) | Turnbuckle pads; `EG_TBKT_big.png` is a 384×384 upscale. |
| Ring post / pole (`POST`, `POLE`, `RINGPOST`, `TURNPOST`) | 10 | 32×64 – 256×128 | Posts; JAPAN `RINGPOST` 256×128, VEGAS `POST` 64×256. |
| Rope/post detail (`RP`) | 4 | 128×64 | Small rope/ring-post detail strips. |
| Barricade | 7 | 32×64 – 256×128 | MEXICO 1–3 are 256×128; ARMORY/FREEDOM/ORLANDO share a 32×64 one (same 5,738 B file). |
| Poster / sign (`POSTER*`) | 16 | 64×64 – 64×128 | Arena posters/signage, per arena. |
| Mat edge / strap (`MATEDGE1–2`, `MATSTRAP`) | 3 | 256×128 / 64×64 | MEXICO only. |
| Ring steps (`RINGSTEPS`) | 1 | 256×128 | ENGLAND only — the only ring-steps texture in hand. |
| Canvas / hook / mat-print (`CNV`, `HOOK`, `MPT`) | 3 | 128×128 / 64×64 / 256×128 (`MPT_big` 768×384) | Shared EG (TNA) pieces. |
| TNA sign (`TNASIGN_raw`) | 1 | 32×128 | Raw decode only. |
| Raw / unswizzled decode intermediates (`_raw`, `_unswz`) | 17 | same as source | Decode intermediates — prefer the clean (non-`_raw`) version unless the clean one is missing. |
| Upscaled variants (`_big`) | 2 | 768×384, 384×384 | `EG_MPT_big`, `EG_TBKT_big` — use these where a larger tile is needed. |

### By arena (prefix)

| Arena | Files | Has mat tiles? | Has apron? |
|---|---|---|---|
| EG (shared / TNA) | 31 | yes (`EG_RING1–8`) | no |
| MEXICO (`EM`) | 26 | yes (`EM_RING1–8`) | no (has MATEDGE/MATSTRAP instead) |
| JAPAN (`EJ`) | 21 | yes (`EJ_RING1–8`) | yes |
| ARMORY (`EA`) | 19 | yes (`EA_MAT1–8`) | yes |
| ENGLAND (`EE`) | 17 | yes (`EE_MAT1–8`) | yes |
| ORLANDO (`EG`) | 16 | yes (`EG_RING1–8`, same bytes as shared EG set) | no |
| VEGAS (`EV`) | 15 | yes (`EV_MAT1–8`) | yes |
| FREEDOM (`EF`) | 14 | yes (`EF_RING1–8`) | yes |

Note: ORLANDO's `EG_RING1–8` are byte-identical to the shared EG set (same sizes) — one set, not two. Full per-file list with sizes/dimensions is in the directory itself (`~/workspace/bannon-rings-6-8/tim/`); every file follows the `<ARENA>1_E<X>_<SURFACE><n>.png` naming, so the surface is readable from the name.

## D. Def Jam: Vendetta — Face Club (six-sided ring) textures

Location (only 2 textures in this arena folder): `~/workspace/bannon-rings-6-8/source/defjam-face-club-six-sides/def-jam-vendetta-recomp-master/standard/arenas/THE FACE CLUB SIX SIDES/textures/`

| File | Bytes | Dimensions | Avg colour | What it is / fits |
|---|---|---|---|---|
| `@22BE.png` | 451,622 | 512×512 RGBA | #a89e83 (tan/beige) | **Mat logo** — the Face Club ring-mat logo/centre art. Best in-hand candidate for a six-sided ring mat centre/logo. |
| `@23F7.png` | 969,959 | 768×768 RGBA | #7d7c76 (grey) | **Floor / shadow** — arena floor with shadow/baked shading. Best in-hand candidate for a large arena floor/ground plane. |

These are the highest-resolution ring-mat/floor textures in hand (512² and 768², RGBA) — higher res than any single TNA tile (128×256).

## E. Best texture candidates per surface type (for the 7 grey 2K19 arenas)

Honest gaps first: **there is no true concrete, wood, or carpet texture in hand anywhere in A–D.** The candidates below are the closest real files; concrete/wood/carpet would need new sourcing or procedural generation. Seating, metal, LED and floor/ground are well covered.

| Surface needed | Best candidate(s) | Source | Why / caveat |
|---|---|---|---|
| **Concrete** (stadium bowl, concourse) | `Diamond_Plate_color.jpg` (1024²) as a hard-floor stand-in; WMXIX `yuka_*` (floor/ground) files in `0_*`/`2_*` once downloaded | A / B | No real concrete in hand. Diamond plate is metal, not concrete — acceptable grey hard-surface placeholder. WMXIX `yuka` (floor) + `kabe` (wall) sets are the most likely real concrete/plaster once fetched and eyeballed. |
| **Metal / truss** | `Metal_Painted_Black_color.jpg` (1024²) + normal map; `Diamond_Plate_color.jpg` (1024²) + normal; `rin_pos00_color.jpg` (silver post, 512²) | A | Direct hits: black painted metal for truss/frame, diamond plate for walkways/platforms. Both have matching `_nrm` normal maps. |
| **Seating** | `PChair01_color.jpg` (512², arena chair) + normal; `sta_chair_color.jpg` (512×256, stadium chair) + normal | A | Direct hits for the stadium seating bowls in arstadium00029/00022/00011. Both dark grey; recolour as needed. WMXIX `ss*` files in `02/` may be seat textures too (unverified, not downloaded). |
| **Floor / ground** | `@23F7.png` (768², Def Jam floor/shadow) — top pick for a big floor plane; `ent_st01_color.jpg` (1024², near-black entrance floor) + normal; TNA `FMAT` files (256×128) for mats; WMXIX `yuka_*` (87 files) once downloaded | D / A / C / B | Def Jam floor is the largest single floor texture in hand. `ent_st01` is the 2K26 entrance-stage floor. |
| **Curtain** | WMXIX `katen_*` (12 files, in `0_0`–`0_3`) and `fuku_*` (21 files, cloth, in `2_0`–`2_2`) | B | Not downloaded yet — names say curtain/cloth, but content unverified. No curtain texture in A/C/D. |
| **LED / screen** | `LED_Bulb_01_emissive.jpg` + `LED_Bulb_01_color.jpg` (256², ×5 copies); `LED_Bake_Proxy_emissive.jpg` (1024²); `LED_display_color.jpg` (256²); `Stage_Tron_01_color.jpg` (1024², titantron surround); `caa_ptn_1_color.jpg` (1024×512, white pattern) | A | Direct hits for LED strips, apron displays and titantron. For the grey GLBs' `yModelMovie` (video-screen) slots, these are stills — a video/animated loop is still needed for a true screen. |
| **Wood** | *None in hand* — nearest: WMXIX `ita_*` (board/plank, 12 files, in `0_0`–`0_3`) once downloaded | B | `ita` = board/plank in Japanese; likely wood planks. Unverified until fetched. TNA/2K26/Def Jam have no wood. |
| **Carpet** | *None in hand* — nearest: TNA `FMAT` floor mats (256×128) as a soft-floor stand-in; WMXIX `yuka_*` once downloaded | C / B | No carpet texture anywhere in A–D. FMATs are ring-side mats, not carpet. |
| Ring mat / canvas (bonus — not a grey-arena surface, but the ring that sits in them) | `ring_mat_color.jpg` (2048²) + `ring_mat_nrm.png` (2048²); TNA `MAT/RING 1–8` tiles (128×256 ×64); Def Jam `@22BE.png` mat logo (512²) | A / C / D | 2K26 ring mat is the highest-res canvas in hand (2048²). TNA tiles are the per-arena variants. |
| Ring apron | `apron_01_color.jpg` (2048×512; sd2024 variant is 2048²) + normal; TNA `APRON1/2` (256×128 ×10) | A / C | 2K26 apron is far higher res than TNA's. |
| Turnbuckle / post / rope | `turnbuckle_color.jpg`, `tb_cover_color.jpg`, `rin_pos00_color.jpg`, `rope_color.jpg` (red, 512×256) | A | All direct 2K26 hits, with normal maps except turnbuckle/post. |
| Barricade | `Straight_Barricade_B_color.jpg` (2048²) + normal; `Curved_Barricade_B_color.jpg` (1024²) + normal; `T_BarricadeA1_color.jpg` (512²); TNA barricades (7, low-res) | A / C | 2K26 modern-LED barricade set is the strong pick. |

## F. Counts summary

| Source | Count | Location | Downloaded / on disk? |
|---|---|---|---|
| 2K26 ring-kit GLB embedded images | **56 files (42 unique)** — 28 colour, 21 normal, 7 emissive; ~25.2 MB | `~/workspace/bannon-stages-textured/textures-2k26/` | Yes — extracted 2026-11-22 |
| WMXIX stage textures | **1,167 PNGs** in 19 subdirs; ~16.8 MB; 408 unique basenames | `mhvnsnt/Bannon: assets/stages/wmxix/textures/` | **No** — listed via GitHub API only |
| TNA Impact TIM decodes | **160 PNGs** (159 textures + contact sheet) | `~/workspace/bannon-rings-6-8/tim/` | Yes |
| Def Jam Face Club | **2 PNGs** | `…/def-jam-vendetta-recomp-master/standard/arenas/THE FACE CLUB SIX SIDES/textures/` | Yes |
| **Total real textures in hand** | **1,385 files** (56 + 1,167 + 160 + 2) | | 218 on disk locally; 1,167 in-repo, fetch as needed |

## G. Recommended next steps (not done here)

1. Fetch a sample of WMXIX textures (start with `ring/` (14 files), `0_0/katen_*`, `0_0/ita_*`, `2_0/yuka_*`, `02/ss*`) and eyeball them — they are the only source for curtain/wood/carpet/concrete candidates, and their content is unverified from names alone.
2. Decide the `yModelMovie` screen treatment for arentrance00105/00018 and arfloor00062 (still frame from LED textures vs. looping video) — no video texture exists in hand.
3. Deduplicate the 2K26 set to the 42 unique blobs before wiring materials (14 files are byte-identical copies).
4. The grey GLBs' `yobj_material` indices do not name textures — mapping a texture to a material slot still needs the original 2K19 texture assignments or a per-part visual pass; this catalogue only supplies the palette to pick from.
