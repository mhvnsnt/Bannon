# Gate A2-texture — ring-kit textures, look-checked 2026-11-21

Renders: `renders2/` (fixed framing script `render_ring_glb.py` — frames on the
widest dimension, 16 EEVEE samples) + `renders/corner_post__bakedfile01.png`
and `renders/led_apron__bakedfile01.png` from the first batch (framing OK).

## PASS (texture on the right mesh, look-checked)

| Part | Render | What the eye confirms |
|---|---|---|
| ring_mat | renders2/ring_mat.png | Blue-grey canvas + quilted tuft normal (strong under raking light; faithful — the 2K mat IS quilted) |
| apron01 (205 Live) | renders2/apron01.png | "205 LIVE" reads correctly, not mirrored; purple/orange graphic |
| rope | renders2/rope.png | Solid red mottled cord, braid normal reads |
| corner_post | renders/corner_post__bakedfile01.png | White/silver post, rounded cap, base plate, 3 turnbuckle nubs |
| turnbuckle_cover | renders2/turnbuckle_cover.png | Dark cover, texture mapped (31/255 verts sample the logo region; logo too small to resolve at 640px — see known items) |
| led_apron | renders/led_apron__bakedfile01.png | LED dot grid on the big panel + bulb strip on top — display is on the right part |
| led_corner_post | renders2/led_corner_post.png | LED bulb grid on the posts |
| barricade | renders2/barricade.png, barricade_close.png | Full ring shape + ramp gap; dark padded panels; close-up shows distinct surface treatments along the run (split confirmed; close-up framing weak — top rim only) |
| floor | renders2/floor.png, floor_detail.png | 70×115m dark arena floor, stage+ramp shape reads; detail is black + normal speckle (ent_st01_color is near-black by source) |
| floor_mattress | renders2/floor_mattress.png | Flat dark pad with ring cutout — no textures in source BY DESIGN (76-byte .mtls, single material, zero maps) |
| titantron | renders2/titantron2.png | Dark panel wall + portal notch + LED RGB dots; white slab GONE after hiding _caa_scroll |

## Fixes found by look-checking (all in the brick + render script, NOT by editing textures)

1. **GI bake-proxy meshes z-fight/occlude** — `M_apron_GI_Bake` is coplanar
   with `M_apron_01` (first apron render was pure speckle noise); `GI_Proxy`
   sits 30mm IN FRONT of the titantron screen; floor `GI_Proxy` floats 2–4cm
   above the stage. The brick REMOVES all meshes matching /GI/i at load.
   They are light-bake data, not visible surfaces in 2K.
2. **`_caa_scroll` renders as an opaque white slab** over the LED/movie
   surfaces (first titantron render was a white box). It is 2K's
   arena-creator scrolling-pattern layer; without 2K's shader it is a white
   tile. The brick REMOVES `_caa_scroll` meshes at load.
3. **Movie-screen UVs tile** (tron v spans −1.75..1.75, apron UVs 0..4) —
   correct for the tiling LED-bulb pattern, wrong for BANNON screen art.
   The brick REMAPS the tron + apron `_movie` UVs to planar 0..1 (tron:
   u from width, v from height; apron: same) before applying the Bannon
   canvas texture. Corner-post movie strips keep the real bulb texture
   (too narrow for text).

## Still missing (one honest attempt done — recorded, NOT faked)

- `rin_pos00c88de552_nrm.dds` (corner post normal) — post renders with color only.
- `turnbuckleb46b8d93_nrm.dds` (turnbuckle normal) — turnbuckle renders with color only.
- `654e37cd_nrm.dds` (shared GI-proxy normal; no path in cak-known-paths.json).
  Only referenced by GI materials — moot now that GI meshes are removed.
- No neutral fabric apron extracted (the `Black` apron variant exists in the
  CAK but is unextracted). Default apron is the LED apron (brand-neutral).

## Known items (flagged in the PR, not hand-edited)

- `apron01` carries the real "205 LIVE" + WWE logo texture (2K-authentic
  variant, selectable; default is the LED apron).
- `tb_cover_color` carries a small WWE logo (real 2K texture; Bannon-branded
  cover art is follow-up for the show-images lane — the real texture is NOT
  hand-edited).
- Barricade close-up framing was weak (top rim only); the in-game screenshot
  is the real proof of the barricade split.
- Normal maps read strong under Blender's raking sun (mat quilt, floor
  speckle, barricade speckle); in-game arena lighting is more overhead.
  The in-game screenshots (Step 4) are the final word.
- NOTE on measurement: hand-rolled numpy GLB reads in this session returned
  permuted axes — all placement numbers in the brick come from the
  Blender-measured / summary placement map (Three.js coords), verified by
  the renders above. Do not re-derive placement from numpy reads.
