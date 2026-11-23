# WWE 2K26 character model spec — measured numbers (2026-11-23)

Measured by parsing the GLB JSON chunk + accessors with a fresh script
(`/tmp/measure_glb.py`), plus the `.mcd` skin-block header via the repo's own
`mcd.py` parser. No guesses; every number below was read from a file on disk.

## 1. Spec table

| File | Size | Meshes | Verts | Tris | Joints | Nodes | Skins | Materials | Images | Accessors |
|---|---|---|---|---|---|---|---|---|---|---|
| referee_f_10 web (`ref_f10_web.glb`) | 4,883,812 | 10 | 10,198 | 16,169 | 177 | 188 | 1 | 10 | 4 | 63 |
| referee_f_10 main (`ref_f10_main.glb`) | 766,436 | 10 | 10,198 | 16,169 | 177 | 188 | 1 | 1 | 0 | 63 |
| referee_2_20 web (`ref_2_20_web.glb`) | 1,781,928 | 9 | 8,547 | 14,736 | 175 | 185 | 1 | 9 | 3 | 57 |
| Finn Balor 2019 textured | 4,998,484 | 17 | 50,134 | 71,927 | 177 | 195 | 1 | 17 | 12 | 108 |
| Big Cass textured | 8,307,960 | 14 | 57,745 | 90,344 | 175 | 190 | 1 | 14 | 11 | 90 |
| Elias textured | 6,729,820 | 19 | 48,590 | 72,333 | 310 | 330 | 1 | 19 | 12 | 121 |
| Enzo Amore textured | 6,977,520 | 20 | 46,280 | 72,224 | 462 | 483 | 1 | 20 | 16 | 126 |

Paths:
- Referees: `~/workspace/bannon-424-merge-prep/referee-check/`
- Wrestlers: `~/workspace/bannon-list3-work/glb-textured/`
- 0 embedded animations in all 7 files. All skins: skeleton root node 2.

## 2. Corrections to the starting claims

- Referee numbers all CONFIRMED as stated (meshes/tris/joints/nodes/images/byte sizes).
- f10 main = identical geometry to f10 web (same 10,198 verts / 16,169 tris / same
  influence distribution); only difference is 0 textures and 1 material
  (`2k26_default`) vs 10 materials. Size delta is texture payload only.
- ref_2_20: 185 nodes (not stated before); no hair mesh, no hair texture (bald).
- "Source .mcd maxes at 8, nothing dropped" — HALF WRONG. The `.mcd` skin-block
  slot count N per mesh is 1–8 (measured: Elias baseModel body N=8, attire N=8;
  Cass attire N=7 and N=6; Finn-era meshes N=1–8), so max-8 as a slot count is
  confirmed. But the GLB DOES drop influences: the converter exports only the
  top 4 by weight as JOINTS_0/WEIGHTS_0 (VEC4), and redistributes dropped weight
  to the dropped bone's nearest kept ancestor (parent walk), renormalizing only
  as a fallback. Source: `bannon-list3-work/mcd2glb/mcd2glb.py` docstring + code.
  Converter's own measurement (Cody/CM Punk): body mean dropped mass 2.3%
  (max 34%), jacket mean 7.7%, 84% of jacket verts affected. The "16-influence"
  converter name is a misnomer, as stated.
- GLB max influences/vertex = 4 in every file (by construction, VEC4).

## 3. Influence distribution (GLB, nonzero weights per vertex)

| File | 1 infl. | 2 | 3 | 4 | Total verts |
|---|---|---|---|---|---|
| ref_f10 web + main | 4,355 | 1,967 | 630 | 3,246 | 10,198 |
| ref_2_20 web | 2,862 | 1,972 | 536 | 3,177 | 8,547 |
| Finn | 25,548 | 8,368 | 3,198 | 13,020 | 50,134 |
| Cass | 27,406 | 20,969 | 2,841 | 6,529 | 57,745 |
| Elias | 18,886 | 9,535 | 5,875 | 14,294 | 48,590 |
| Enzo | 20,237 | 12,475 | 2,921 | 10,647 | 46,280 |

WEIGHTS_0 sums: exactly 1.0000 (min=max=mean) on every vertex checked
(ref_f10, Finn); 0 zero-weight verts.

## 4. Joint inventory (identical base rig on all 6 models)

Base skeleton = 100 `J_` joints + 74 `H_` helpers + `vector` = 175 joints.
Haired models add `J_Hair` + `J_Hair_b` = 177. Elias (310) and Enzo (462)
add ONLY hair-chain joints (`Hair_b00…` chains: Elias +133, Enzo +285).
Finn adds 2 `YCL_AP_003/004` nodes (jacket attach/physics).

- Spine: `J_Hips, J_Spine1, J_Spine2, J_Chest, J_Neck, J_Head` (4-link torso).
- Arms (per side): Clavicle, Shoulder, Elbow, Wrist.
- Fingers (per hand): 19 articulating joints (Index/Middle/Ring/Pinky F0–F3,
  Thumb F1–F3) + 5 tip stubs = 24/hand, 48 total; 38 articulating + 10 stubs.
- Legs (per side): Leg, Knee, Foot, Toe + toe stub. Plus `J_FootIK_L/R`.
- Face: Eye_L/R, Jaw, Tongue1–4, lower/upper Teeth (+ Hair, Hair_b if haired).
- Rig/control: `J_Root, J_Dock, J_Opponent, J_Cam_Offset, J_Cam1/2 (+fov),
  J_anim_origin, vector`.
- Helpers (74, all models identical): twist (Elbow tw01/02, Neck tw, Bicep,
  Delt, Shoulder pad), jiggle (Lat_Jig, Pec_Jig, Gut_Jig, Quad_Jig — 9),
  collar RBF (8 `J_Collar_RBF` + 8 `H_Collar_RBF`), volume (`H_Leg_Vol` ×8:
  B/S/F/C per leg), knee/hip offset + lat/pec/neck chains.

## 5. Texture sets

All materials use baseColorTexture ONLY. No normal, metallicRoughness,
emissive, or occlusion map is referenced in any of the 7 files (checked
`pbrMetallicRoughness` + top-level slots). The converter notes source `_nrm`
normal maps exist but are NOT wired yet (`texture_glbs.py`).

Referee f10 web (4 images): body_color PNG 2048×2048, 1,258,062 B;
hair_color PNG 2048×1024, 2,824,891 B; eye_color JPEG 64×64, 1,115 B;
head_caruncle_color JPEG 512×512, 25,047 B. ref_2_20 (3): body PNG
2048×2048, 1,076,232 B; eye JPEG 64×64, 1,152 B; caruncle JPEG 512×512,
28,354 B. `jm_body` and `jm_hair` are alphaMode MASK; mouthbag/teeth/
tongue/u_acce/eyelash materials are flat (no texture).

Wrestlers (per-garment maps, mostly JPEG 1024–2048): Finn 12 images —
eye 512×512, eyelash PNG 512×256, body JPEG 2048×1024, head JPEG 2048×2048,
shoes/r_wrist/elbowpad/underwear/kneepads/jacket/l_wrist; Cass 11 —
adds bottoms, combinations PNG 1024×512, hair PNG 1024×1024 (1,247,491 B),
u_acce PNG; Elias 12; Enzo 16 (adds socks, pierce, outfit, arm accessories).
Finn's hair material is FLAT (`jm_hair_flat`, no texture) despite a 9,001-vert
hair mesh; Cass/Enzo share the same hair_color bytes (1,247,491 B).

Texture layout (seen own-eyes on both referee body sheets + f10 hair sheet):
- body_color 2048×2048: striped referee shirt laid flat across most of the
  sheet (vertical black/white stripes, front/back/sleeves), skin-tone panels
  down the right side (arms/legs), dark collar/shoe regions across the top,
  WWE badge on the chest (f10: blue circle, gold W; ref_2_20: gold/black
  square badge). Skin tone differs per referee (f10 lighter tan, ref_2_20
  darker brown); layout identical.
- hair_color 2048×1024: vertical hair-strand card strips across the sheet,
  bun whorls (3 circular swirls + fan shapes) down the right edge,
  transparent background, MASK alpha.

## 6. Wrestler vs referee

- Same rig family: identical 175/177 base skeleton and 74 helpers.
- Wrestlers carry 4.5–5.5× the tris (72–90k vs 14.7–16.2k), driven by attire:
  body mesh identical 23,168 tris (Finn/Cass/Enzo), head ~8,312–8,323,
  teeth 7,898, hair 6,872–9,596, jacket 9,242 (Finn), shoes 27,760 (Cass —
  single biggest mesh, exceeds a whole referee), bottoms 7,326–8,012.
- Wrestlers split textures per garment (10–16 maps); referees pack the whole
  outfit into one body_color sheet + 3 small maps.

## 7. NOT obtained

- `assets/models/2k26/aj_styles/aj_styles_default.glb` (6,674,324 B, SHA
  78ab51a1…, repo mhvnsnt/Bannon, main ref 4f02c164…) — confirmed to exist
  via the GitHub connector, but the connector withholds binary fetches
  (tokenized download URL is redacted in this sandbox) and anonymous
  raw.githubusercontent.com returns 404 (private repo). Needs a signed-in
  browser download. No true 2K26 wrestler GLB was measured.
- Provenance caveat: Finn/Cass/Elias/Enzo GLBs are 2K19-era mod ports
  (`FinnBalorEntrancePort`, `EnzoAndCassPorts`, `EliasPorts` .mcd stage),
  converted with the same pipeline as the 2K26 referees. Their rig matches
  the 2K26 referees joint-for-joint, so the rig spec carries over, but their
  tri/texture counts are 2K19-era, not verified 2K26.
