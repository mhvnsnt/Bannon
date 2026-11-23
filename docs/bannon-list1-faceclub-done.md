# Face Club texturing — DONE (List 1, Task 1) — 2026-11-22

Def Jam Vendetta's Face Club arena is now fully textured from real sources, and
re-skinned to Bannon canon as **Shinobi Island / Level 99**. Both builds are
rendered 1280×720 and eye-checked. No grey/untextured surface ships as finished.

## Tris textured now

| | tris | note |
|---|---|---|
| Arena total | 7,719 | geometry, UVs, tri counts unchanged |
| **Textured with real textures** | **6,563 (85.0%)** | all 32 GS textures, one material per TBP |
| of which, shipped PNGs (`@22BE` mat, `@23F7` floor) | 384 | the 2-texture build's tris, kept |
| of which, **newly textured from GS decodes** | **6,179** | 30 TBPs decoded from `model.arena` part 1 this lane |
| Untextured by design — shadow floor (parts 98/99) | 556 | no texture exists; real black shadow, correct as-is |
| Untextured by design — `floor_plane` tint (part 50) | 600 | translucent black tint layer, `BLEND`, no texture; texturing it with its slot TBP (`@2238` stereo) would be wrong |
| **Left untextured that has a real texture** | **0** | nothing decodable remains untextured |

Ring: 6/1,224 top-cap tris textured (the mat — the only textured part of the
ring in the game); the rest is procedural flat PBR, as built before. Ring GLBs
were **not** rebuilt this lane (already full/verified).

## Files

Work root: `~/workspace/bannon-rings-6-8/`

### Shipped GLBs (`glb/`)

| file | size | md5 | |
|---|---|---|---|
| `faceclub_arena.glb` | 2,318,572 B | `61544469aedc2c43465c34855cbfb9b7` | Def Jam original, fully textured, 36 meshes, 33 images, 35 materials |
| `shinobi_island_arena.glb` | 2,853,124 B | `437bf311bb849387806ab4c3a3c3fc79` | Shinobi Island v2 reskin, same geometry/counts |
| `faceclub_ring.glb` | 591,072 B | `b978503c50f9ae8055bb66f8fde06179` | unchanged this lane (mat top textured) |
| `shinobi_island_ring.glb` | 1,668,060 B | `7841a461e5f664870a5574afc7c245d3` | unchanged this lane (Shinobi ring, verified) |

`faceclub_arena.textured.glb` on disk is the sibling lane's older **2-texture**
build (md5 `2b8503ff…`) — now stale; the full build is `faceclub_arena.glb`.
Parent decision needed on whether to refresh/remove it. Backups of the
pre-existing `viewer/glb/` Face Club + Shinobi copies are in
`work/gs/viewer-backup/` (made before this lane placed the new builds there).

### Builder & decoder (`work/`)

- `work/texture_faceclub_full.py` — the builder for BOTH arena GLBs. Splits
  every part's batches per (part, TBP), one mesh per group; embeds all 32
  textures; `MASK` + `alphaCutoff 0.5` for alpha textures (fence, bars, people
  cutouts); `floor_plane` stays `BLEND` untextured; `@23F7` winding fix kept;
  asserts arena = 7,719 tris. Deterministic: re-running reproduces
  `faceclub_arena.glb` byte-identically.
- `work/gs/gs_decode.py` — the GS part-1 decoder. Replays all 310 GIF
  `BITBLTBUF`/`TRX` uploads into a 4 MB VRAM image, unswizzles PSMCT32/PSMT8/
  PSMT4 with the `BlockTable`/`ColumnTable`/`PageId` tables ported exactly from
  the PS2Recomp framework (`ps2_gs_memory.h/.cpp`, parsed out of the file, not
  hand-transcribed), applies CLUTs (read = inverse of the game's own CLUT
  write). Fixed a nibble-RMW bug that zeroed half the PSMT4 texels (two
  passes, shift 0 then shift 4 — see the comment in the file).
- `work/gs/parse_uploads.py`, `work/gs/uploads.json`, `work/gs/decoded.json`,
  `work/gs/textures/@<TBP>.png` (32 decoded textures).
- `work/gs/render.py` — Playwright render script (1280×720, waits for
  `document.title == 'READY'`, `viewer/render.html` over local HTTP).

### Shinobi reskin treatment (`shinobi_island_arena.glb`)

- Mat (`@22BE`) → SHINOBI 99 / LEVEL 99 mat-centre image; floor (`@23F7`) →
  re-tinted dark + neon-green hex shadow; venue sign (part 60) → Shinobi logo;
  backdrop (part 61) → Shinobi titantron.
- All other real venue textures re-graded to near-black + neon green
  (`#39ff14` on `#0a0a0a`): `tex×0.25 + green×(1-lum)`. Crowd-billboard people
  (parts 11/12) kept real, ungraded.
- Vertex colours whitened on textured meshes (otherwise TFX=MODULATE would
  grey the textures out ~0.3×); real vertex colours kept on shadow/floor_plane.
- Two eye-check fixes made during this lane (see below): `@247B` pyramid
  graded near-black; sign panel UVs remapped to the full logo.

## Decoder validation

- All 32 decoded textures are coherent real images (contact sheet checked):
  Def Jam SOUTH mat, tiled floor + hex shadow, mottled brown walls, window
  grid + speaker, stereo stack, grey brick, green blackjack tables, chain-link
  fence, spotlight circle, vented panels, railings, 10 full-body crowd people.
- Shipped PNGs vs GS decodes do **not** match pixel-for-pixel, and that is
  expected: MAE 23.05 (`@22BE`) / 27.20 (`@23F7`), exact pixels 0.8% / 0.0%,
  no shift/flip fixes it. The shipped PNGs are artist-made host replacements
  by the recomp authors (per `vendetta_arenas.cpp`: "a PNG at any size needs
  host images"), not literal GS texels — `@23F7.png` is 768×768 square for a
  256×128 texture. Decision: keep the shipped PNGs for `@22BE`/`@23F7` in the
  GLBs (proven in renders, higher-res, same content) and use GS decodes for
  the other 30 TBPs.
- Alpha is binary 0/255 on all alpha-bearing textures → `MASK` 0.5 is correct.
- Extra uploads in part 1 that no arena batch references (e.g. `@2059`,
  `@2062`, `@2008`/`@202C` 64×32 CT32) are decoded into VRAM but not used —
  likely crowd-people-model textures (arena parts 1000–1045 have 0 batches in
  the scene parse). Not arena tris; not part of this count.

## Renders (1280×720, eye-checked 2026-11-22)

`renders/` — this lane's 11 (timestamps 22:37–22:47):

- `faceclub_arena_wide.png`, `faceclub_arena_close.png`, `faceclub_arena_inside.png`
- `faceclub_ring_wide.png`, `faceclub_ring_close.png`
- `shinobi_arena_wide.png`, `shinobi_arena_close.png`, `shinobi_arena_inside.png`
- `shinobi_ring_wide.png`, `shinobi_ring_close.png`, `shinobi_ring_top.png`

Eye-check results: Face Club — brick walls + window grids, concrete floor,
crowd billboards show real people (not black rectangles), green blackjack
tables, chain-link fence cuts out correctly, mat reads "Def Jam SOUTH"
upright, dark pyramid sign hangs over the ring (authentic). Shinobi — dark
neon-green venue, mat reads "SHINOBI 99 / LEVEL 99" upright (top view),
sign panel reads SHINOBI 99, lasers/truss/crowd/HUD from the viewer rig,
no Def Jam branding on any shipped Shinobi surface.

Two defects found by eye-checking and fixed in this lane:

1. **Glowing pixel pyramid (Shinobi).** The venue's centrepiece is a flat
   triangular sign panel (part 60, 7.5 m wide × 5.7 m tall, z≈0) whose stored
   UVs sample only a 0.11×0.14 patch of its texture. With whitened vertex
   colours the logo patch magnified into hard bright-green blocks that
   swallowed the ring. Fix: (a) the `@247B` upper-wall/pyramid-apex texture
   is now graded near-black (`×0.08`, faint green) instead of the standard
   grade; (b) part 60's UVs are remapped planar onto the full Shinobi sign
   image (image top at panel top) in the Shinobi build only — the full mask
   logo + SHINOBI 99 now reads on the panel. The Face Club original keeps
   the stored UVs (authentic dark pyramid).
2. **Port collisions while rendering.** Sibling lanes hold http.servers on
   8901/8903–8907; this lane rendered on 8902/8931–8936. The `*_lit.png`
   renders in `renders/` (22:43) are a sibling lane's, not this lane's.

Known nits (accepted, not defects): the sign's "SHINOBI 99" text is slightly
clipped at the triangular panel's edges (mask reads fully); crowd billboards
read as dark silhouettes under the Shinobi rig's dim green light (real colours
show in the Face Club rig); a rig laser crosses the close frame (viewer rig,
not the GLB).

## What remains (NOT done — wiring is out of scope for this task)

Per `~/workspace/bannon-faceclub-shinobi-island.md` §6–§7, still to do in the
Bannon repo (`mhvnsnt/Bannon`): physics/Rapier wiring, `arenas/
shinobi_island.json`, the SATURDAY NIGHT LEVEL 99 `.showprofile`, creator
picker entry, both deploy lists, branch → PR. CHECKPOINT first, then the
`phone_play` census. None of that was started here; no files were published
or pushed, no PR/branch work done.
