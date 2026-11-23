# Bannon Branding — every commercial mark off every surface

Mars's order (2026-11-22 ~10:20): generate images for his universe to
replace ALL commercial / advertisement content on every surface —
aprons, LED boards, ring posts, announce tables, barricades,
Titantron. The arena still runs on the real 2K26 meshes underneath;
what the crowd sees is his game, with none of their company stuff.

## The commercial-mark audit (measured from the real 2K26 GLBs)

Every colour texture in every arena GLB was extracted and eye-checked
(2026-11-22). The complete list — marks found AND surfaces checked
clean, because an audit that only lists hits is worthless:

| Surface | GLB / mesh / texture | What it shows | Under a Bannon show |
|---|---|---|---|
| Fabric apron | apron01.glb / M_apron_01 / apron_01_color | **WWE logo + "205 LIVE"** (purple/orange) | Replaced by the hero apron canvas (banded) |
| Fabric apron (SD variant) | apron01_sd2024.glb / M_apron_01 / apron_01_color | **WWE scratch logo + "SMACKDOWN"** | Replaced by the hero apron canvas (banded) |
| Turnbuckle cover | turnbuckle_cover.glb / _tb_cover / tb_cover_color | **WWE scratch logo**, centre | Replaced by the assembly brick's cover art (PR #312) |
| LED apron screens | led_apron.glb / _movie_810, _movie_811 / LED_Bulb_01 | Generic LED dot grid — no mark | Replaced by the hero apron canvas (full) anyway |
| LED apron frame | led_apron.glb / _LED_Apron / LED_display_color | Plain LED dot grid — no mark | Left native (no mark to replace) |
| Titantron screen | titantron.glb / _movie_823_Titan / Stage_Tron_01_color | Black — no mark | Replaced by the hero screen canvas anyway |
| Titantron frame | titantron.glb / Titantron_Mesh / Metal_Painted_Black | Black metal — no mark | Left native |
| Barricade strip | barricade_full_a/b.glb / _movie_842_Barricade / LED_Bulb_01 | Generic LED dot grid — no mark | Replaced by the hero strip canvas + a UV remap (see below) |
| Barricade structure | barricade_modern_led.glb / 24 meshes / T_BarricadeA1, Straight/Curved_Barricade_B | Plain grey/black metal — no mark | Left native |
| LED post strips | led_corner_post.glb / _movie_817, _movie_818 / LED_Bulb_01 | Generic LED dot grid — no mark | Replaced by the post-strip canvas (show colour) |
| LED post body | led_corner_post.glb / LED_Corner_Post / LED_post_color | Near-black — no mark | Left native |
| Classic post | corner_post.glb / _ar_post / rin_pos00_color | Pale grey; faint unreadable micro-text (illegible even at 3x zoom — sub-pixel noise in-game) | Replaced by the post-wrap canvas |
| Floor | floor.glb / _ar_ground* / ent_st01_color | Black panels — no mark | Left native |
| Ramp | floor.glb / Ramp_metal1 / Diamond_Plate_color | Diamond-plate tread — no mark | Left native |
| Ring mat | ring_mat.glb / _ring_mat / ring_mat_color | Plain blue-grey canvas — no mark | Tint only (assembly brick RingMat_CM) |
| Ropes | rope.glb | Red braid (replaced by the assembly brick's canvas braid) | Assembly brick Rope_CM |

**Not found anywhere in the arena kit:** no 2K logo texture, no
Snickers, no Minute Maid, no sponsor or advertisement texture of any
kind. The three WWE marks above are the whole list. (The `_caa_scroll`
overlay and the `GI_*` bake meshes are removed at load by the 2K
brick, so they can never show anything.)

The fabric aprons' real 205 Live / SmackDown textures stay available
ONLY under `setShow('none')` — the unbranded fallback. Under any
Bannon show, no commercial mark shows on any branded surface.

Out of scope for this audit (flagged for a follow-up): the arena
bowl/stadium GLBs (`arstadium*`, `arentrance*`) used by the 2K arena
system — different lane's territory, not ring surfaces.

## The hero art (assets/branding/)

12 generated Bannon-universe images, all text-free by design (the
canvas layer draws every word, so no generated text can garble):

| File | Size | Used for |
|---|---|---|
| emblem_awe.png | 512x512 | AWE promotion emblem (golden eagle) |
| emblem_jpcw.png | 512x512 | JPCW promotion emblem (crossed katanas + rising sun) |
| emblem_nwc.png | 512x512 | NWC promotion emblem (green fist through purple chains) |
| show_bannon_nwc.png | 1024x341 | MONDAY NIGHT NWC key art (purple/green crowd) |
| show_bannon_slaughterhouse.png | 1024x512 | WEDNESDAY NIGHT SLAUGHTERHOUSE key art (blood moon cathedral) |
| show_bannon_jpcw.png | 1024x341 | FRIDAY NIGHT JPCW key art (strong-style clash, cherry blossoms) |
| show_bannon_level99.png | 1024x341 | SATURDAY NIGHT LEVEL 99 key art (neon cyber ninja) |
| show_bannon_core.png | 1024x341 | SUNDAY NIGHT CORE UNLOCKED key art (golden key + vault) |
| show_bannon_iron.png | 1024x341 | MONDAY NIGHT IRON key art (anvil + steel dojo) |
| show_bannon_vogue.png | 1024x341 | WEDNESDAY NIGHT VOGUE key art (Hollywood premiere) |
| keyart_bannon_arena.png | 1024x576 | BANNON default key art (the arena under gold light) |
| keyart_bannon_champion.png | 1024x576 | Promotion key art (champion + gold belt) |

Total 6.7 MB. Only the three promotions have emblems; the other four
shows carry their show art + the show colours, no emblem.

## How it works

The branding brick (`tools/branding/BANNON_BRANDING.html`) layers on
the assembly brick (PR #312) and runs AFTER it — it never modifies
it. Same runtime-swap mechanism: canvas textures swapped onto the
real meshes, originals saved under the SAME userData keys
(`_origMat` / `_origMap`) with first-save-wins, so whichever brick
saves first captures the real 2K value and both bricks' restores land
on it. The real 2K textures are NEVER hand-edited.

**Context:** the assembly brick's `resolveContext` — the same
resolution order (explicit show → promotion → arena preset → its
show → promotion colours → BANNON default). No new rule.

**Generators** (all take `(canvas, ctx, hero)`; `hero` is
`{art, emblem}`, either null while loading — the canvas is still
fully branded without the art):

- `drawHeroApron` (2048x384) — show art behind the show colour, the
  emblem as a watermark behind the name, full show name + BANNON.
  Fabric takes the BANDED canvas ([105, 368] — the measured fabric
  band), LED screens take the full canvas.
- `drawHeroScreen` (1024x512) — Titantron: show art behind the
  assembly brick's own text layout (BANNON, two name lines, slogan).
- `drawHeroStrip` (1024x128) — barricade strip: brand twice per
  tile, emblem at the tile ends when the show has one.
- `drawPostStrip` (128x256) — LED post strips: a solid show colour
  with fine horizontal LED lines. The strips' UVs tile (~2x U, ~23x
  V, measured), so the canvas is seamless on both axes. No text —
  the strip is centimetres wide; the colour IS the branding.

**The strip UV remap.** The barricade strip's native UVs are
per-segment slices (measured from `barricade_full_a.glb`: the same
height carries v 1.00 on one segment and 0.50 on another; every
segment maps u 0..1 on its own) — text drawn on them smears into
horizontal streaks, proven in the render pass (three barricade
close-ups, all streaks, before the remap). So `apply()` box-projects
the strip's UVs from the mesh's own bounds before assigning the
strip material (`remapStripUV`, same pattern as the 2K brick's
`remapMovieUV` for the tron/apron): the side section takes u from
its length, the front section takes u from X, v from height, one
tile per 8.32 m, texture repeating. The strip faces INWARD (measured
face normals avg −0.88 in X) — it plays to the ring, not the crowd.
Like the 2K brick's remap, the UV change is permanent on the
geometry: under `setShow('none')` the real 2K bulb material returns
and still reads as an LED dot grid under the planar UVs.
- `drawPostWrap` (512x512) — classic post: vertical gradient + ring
  bands. The classic post's UVs are an ATLAS, not a perimeter wrap
  (measured: the bulk of the verts sit at U 0.83..0.88), so no
  emblem and no text — a horizontally uniform design is the only
  thing that maps safely. V increases with Y (measured), so the
  gradient lands correctly up the post.
- `drawTableArt` (1024x300) — announce-table skirt: show art dimmed
  behind the show colour, emblem left, show name + BANNON.

**Surfaces** (7): fabric apron, LED apron, Titantron, barricade
strip, LED post strips, classic post, announce table. Ropes, covers,
mat tint and LED glow stay the assembly brick's job — this brick
never touches them, so it can never un-brand them.

**The announce table:** no announce table exists in the engine at
all — the game had no ringside table. This brick builds one (Bannon
dressing, not a 2K part) at ringside on the hard-camera side.
Placement is DERIVED: z 9.3 (outside the barricade line at 8.802,
clear of the hard camera at ~10.3), x -3.6 (off the ring-centre
sightline). It is built once, re-attached on every branded apply,
and REMOVED (not hidden) under `setShow('none')` — a hidden table
would leave a phantom collider. Presence changes re-run
`BPHYS.rebuildRing`, the same call the 2K brick makes after kit
changes.

**Hero loading:** the 12 images load async from `assets/branding/`;
every onload re-applies, so the ring re-brands with each hero as it
lands. Before a hero loads, its surfaces draw without it (text +
colour only) — never a blank surface, never a throw.

## Files

- `tools/branding/BANNON_BRANDING.html` — the brick (table, heroes,
  generators, apply, table builder, API).
- `tools/branding/apply_branding_brick.py` — appends the brick to
  both engine files (EOF append — `</html>` sits mid-file in the
  current heads; later lanes already append after it).
- `tools/harness/branding_truth.cjs` — the truth harness (hero
  files, GLB mesh checks, per-show generator runs with + without
  heroes, banned-mark checks on every drawn string, replaced-mark
  coverage, engine-file regions + order, table placement, context
  passthrough, book-shows JSON match, apply assignments).
- `assets/branding/*.png` — the 12 hero images.
- `data/bannon_book_shows.json` — the 7 shows' data (verbatim from
  PR #324's branch; the harness asserts it matches the assembly
  table).
- `BANNON_v150.html` + `BANNON_v150.src.html` — the branding brick
  appended, byte-identical in both, after the assembly brick.

## Verification status (honest)

- Harness: `branding_truth` — 472 checks, 0 failed (every generator
  for every show with and without heroes; the strip UV remap run
  against a fake strip mesh; see
  `tools/harness/branding_truth.cjs`).
- Blender renders (in the lane workdir, not the repo): 7 full-arena
  wides (one per show) + 7 close-ups (fabric apron, LED apron, LED
  post, classic post, barricade strip, tron, table) — look-checked
  by eye. The branded textures in the renders are drawn by the
  brick's OWN generator functions (run headlessly through a pure-JS
  canvas), not hand-made lookalikes. Renders:
  `~/workspace/bannon-crowd-arena-program/branding-replacement/renders/`.
- **NOT verified in-game.** No v3 deploy + playtest has run for this
  PR yet — the in-game check (pick a show, see hero art on every
  surface; `setShow('none')` restores the real 2K textures and
  removes the table) is owed after the merge, on the v3 deploy.
