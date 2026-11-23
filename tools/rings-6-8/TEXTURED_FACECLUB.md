# Face Club — textured (2026-11-22)

Source: Def Jam Vendetta recomp, `THE FACE CLUB SIX SIDES/model.arena`
(DJARENA1, 2,774,816 B, venue 7). Builder: `work/texture_faceclub.py`
(idempotent; re-running reproduces the same files). Slot resolver:
`work/resolve_slots.py` → `faceclub_slots.json`.

## Mapping — proven from the file, not from filenames

`resolve_slots.py` replicates `vendetta_arenas.cpp` `readMesh()` slot
resolution on `model.arena` alone: batch material (VU address) →
slot-table entry → TEX0 (u64 LE) → TBP = TEX0 & 0x3FFF →
`textures/@<TBP hex>.png`. All slot regs are 0x07; every slot resolves
via the slot table; no earlier-batch overwrite occurs in this arena.

| TBP | PNG | Batches (part 0) | Tris | Surface |
|---|---|---|---|---|
| 0x22BE | `@22BE.png` 512×512 RGBA, 451,622 B | 151–156, material 0x5d (93) | 216 | Hexagonal mat top, y = 10.5 dm, x ±46.5 dm, z ±40.2 dm. Beige speckled canvas, dark hex border, "Def Jam SOUTH" logo |
| 0x23F7 | `@23F7.png` 768×768 RGBA, 969,959 B | 158–161, material 0x61 (97) | 168 | Floor tile under the ring, y = 0, x/z ±76 dm. Grey tiled floor with dark hexagonal ring shadow |

Both TEX0s are TFX=MODULATE, so the game's vertex colours still
modulate the texture (near-white on the mat, ~0.42–0.73 grey on the
floor). Both PNGs are fully opaque. Every other batch maps 1:1
material→TBP; no material splits across textures. Parts 98/99 (shadow
floor, kernel 0x10, material 0, UVs 0,0, 556 tris) have no texture —
shadow overlay, correctly left untextured.

Real texture location (a prior lane looked in the wrong copy):
`bannon-rings-6-8/source/defjam-face-club-six-sides/def-jam-vendetta-recomp-master/standard/arenas/THE FACE CLUB SIX SIDES/textures/`.
The `bannon-mods/...` copy has no `textures/` folder.

## Orientation — settled by calibration, not eyeballing

A calibration quad (red TL / green TR / blue BL / yellow BR) rendered
top-down in three.js r160 proves (u=0, v=0) samples the PNG's
top-left. A top-down render of the ring with the **stored (unflipped)
UVs** reads "Def Jam SOUTH" perfectly upright. Flipping v alone mirrors
the logo left-right; flipping both axes rotates it 180°. **Do NOT flip
either axis.** Stored UVs are correct for both GLBs.

## Two real-visibility fixes found while verifying (2026-11-22 21:55–22:00)

1. **Floor winding.** The @23F7 floor batches wind clockwise from
   above (geometric normal (0,−1,0)). The PS2 GS does not cull by
   winding, so the game shows the floor; glTF front-face culling hid
   it (the viewer does not set DoubleSide for the faceclub scenes).
   The builder reverses the winding and negates the derived normals
   for that mesh only. Positions, UVs, colours untouched. The mat
   batches and the big floor batches (materials 95/101) already face up.
2. **floor_plane alpha.** Part 50 (`floor_plane`, 600 tris) is the ONLY
   stride-3 part with non-opaque vertex alpha: 0 on 600 verts, 58/127
   on 150 — a translucent black tint layer, not an opaque black sheet.
   The old `if rgba[3] else 1.0` turned its 0 into opaque and hid the
   @23F7 tile under it. The builder now uses the real alpha for
   stride-3 batches (stride-2 shadow batches keep 1.0 — their rgba is
   filler) and gives `floor_plane` its own `alphaMode: BLEND` material.

## What was textured

- `glb/faceclub_arena.glb` — 2,045,448 B, 10 meshes, 10,856 verts,
  **7,719 tris**. Meshes: 8 vertex-colour meshes +
  `venue_main_tex_22BE` (216 tris) + `venue_main_tex_23F7` (168 tris).
  Materials: `faceclub_vertex_color`, `faceclub_mat_22BE`,
  `faceclub_floor_23F7`, `faceclub_floor_plane_blend` (BLEND).
  md5 `8a7ea3d512c21ba0b4da7e86476b06a8`.
- `glb/faceclub_ring.glb` — 591,072 B, 8 meshes, 3,672 verts,
  **1,224 tris**. `mat_top_tex_22BE` = 6 top-cap tris with @22BE;
  remaining mat 18 tris stay dark `mat_canvas`; skirt/posts/ropes/
  pads/covers/steps untouched. md5
  `b978503c50f9ae8055bb66f8fde06179`.
- **384 tris textured in total** (mat 216 + floor 168). Tri counts
  unchanged by texturing (arena 7,719, ring 1,224).
- Untextured backups kept: `glb/faceclub_arena.untextured.glb`
  (621,240 B), `glb/faceclub_ring.untextured.glb` (98,640 B, original
  864-tri ring, no covers).

## Renders (verified by eye, 2026-11-22 ~22:00 UTC)

three.js r160 GLTFLoader, headless Chromium, 1280×720. Mat logo reads
upright in all views; the tiled floor with hex shadow is visible around
the mat in the arena close view.

- `renders/faceclub_arena_close.png` — 311,824 B
- `renders/faceclub_arena_wide.png` — 190,642 B
- `renders/faceclub_ring_close.png` — 285,555 B
- `renders/faceclub_ring_wide.png` — 197,313 B

No grey/untextured renders are delivered for Face Club any more: the
old grey `faceclub_{arena,ring}_{wide,close}.png` files were overwritten
with these textured renders (owner correction 2026-11-22).

## What is NOT textured — and the exact reason

**29 other GS textures (7,335 of 7,719 tris) remain vertex-coloured
only.** Their texels live only in `model.arena` part 1 (577,536 B of GS
uploads); no PNGs exist for them in `textures/`. Fully texturing them
needs a GS part-1 decoder (replay GIF BITBLTBUF/TRX uploads into GS
memory, unswizzle PSMCT32/PSMT8/PSMT4, apply CLUTs) — not built in this
lane. Notable: the dark pyramid over the ring in the arena renders is
real geometry (venue ceiling/roof feature, near-black vertex colours,
texture from the TBP 0x21A6/0x2227 family, part-1-only) — pre-existing,
not introduced here.

## Branding / canon

@22BE carries "Def Jam SOUTH" branding. Per the rebrand direction it
must be re-skinned to Bannon canon before it ships as a Bannon arena,
or kept labelled as the Def Jam original. Owner decision 2026-11-22:
Face Club → Shinobi Island is the remaining Q13 question.

## Sibling-lane collision (2026-11-22)

A concurrent lane worked in the same directory and wrote
`glb/faceclub_{arena,ring}.textured.glb`,
`renders/faceclub_*_textured_*.png`, and `viewer/glb/*.untextured.glb`.
Those files were left untouched. The ring in this lane is
**byte-identical** to the sibling's `faceclub_ring.textured.glb`
(md5 `b978503c…`). The arena here differs from the sibling's
`faceclub_arena.textured.glb` by the two visibility fixes above (floor
winding, floor_plane BLEND material). `viewer/glb/` still holds the
sibling's copies — do not overwrite without a parent decision.
