# Bannon stages textured — embed record

This file is append-only: each lane adds its own dated section. Do not
overwrite another lane's section.

---

## Section 1 — Face Club + six/eight-sided rings + Bannon ring
Date: 2026-11-22 (evening, UTC). Lane: rings/faceclub texturing.
Go-ahead: owner plain-words go-ahead 2026-11-22 to resume the PNG/embed
work and let him see it (relayed via parent agent). Worked under that
go-ahead; a fresh execution-risk notice fired on an early read in this
lane and was set aside per the parent-supplied go-ahead.
Scripts (fresh, written for this lane, pure stdlib where possible):
- `~/workspace/bannon-stages-textured/embed-rings.py` — GLB embedder
  (appends image bytes to BIN, adds bufferView/image/texture/sampler,
  splits shared materials, remaps pad/cover UVs in place).
- `~/workspace/bannon-stages-textured/shoot-textured.py` — Playwright
  renders (1280x720, swiftshader) against the existing viewer
  `bannon-rings-6-8/viewer/render.html`, served from a throwaway staging
  dir that was removed after the shoot.
Renderer reused, not rebuilt: `bannon-rings-6-8/viewer/render.html`.

### Face Club — GS-slot mapping (verified independently, not guessed)

Source data: `bannon-rings-6-8/work/faceclub_slots.json` (resolved by the
parallel Face Club lane) cross-checked against the embedded GLB.
The Face Club GLBs themselves were built by that parallel lane
(`texture_faceclub.py`); this lane verified them, copied them into
`glb-textured/`, and re-rendered them — it did not rebuild them.

- `0x22BE` (@22BE.png, 512x512, Def Jam SOUTH hex mat logo) →
  material 93, GS slot 0x1740, batches 151–156 (6 x 36 tris = 216 tris),
  part 0 only. In the GLB: mesh `venue_main_tex_22BE`, 216 tris,
  bbox x ±4.65 m, y = 1.05 m (mat top), z ±4.03 m. UV u 0.01–0.99,
  v −0.93–−0.07. Eye check: SOUTH logo legible on the hex mat.
- `0x23F7` (@23F7.png, 768x768, grey floor tile with dark hex shadow) →
  material 97, GS slot 0x1780, batches 158–161 (24+54+54+36 = 168 tris),
  part 0 only. In the GLB: mesh `venue_main_tex_23F7`, 168 tris,
  bbox x/z ±7.60 m, y = 0.00 m (floor plane). UV u 0–1, v −1–0.
  Eye check: tiled floor with dark hex shadow visible around the mat.
- Parts 98/99 (`shadow_floor`, 556 tris): material 0, NO TEX0/TBP in the
  slot data — the game itself gives them no texture. Correctly left
  vertex-colour; the earlier hypothesis that @23F7 belonged to them was
  wrong (it belongs to part 0's floor patch).
- All other part-0 texture slots (19 other TBPs) have NO PNG in the
  Def Jam source dir — only @22BE/@23F7 exist there. The rest of
  `venue_main` (5,863 tris) and parts 11/12/50/60/61 stay vertex-colour.
  That is a source gap, not a mapping failure.
- Embedded images are byte-identical to the source PNGs
  (sha256 @22BE d7c90c2aa724…, @23F7 e9425bfdfe33…).
- Face Club ring (`faceclub_ring.glb`, procedural rebuild from
  `arena.json`, not stored geometry): mat top gets @22BE as
  `mat_top_tex_22BE` (6 tris, y = 1.05 m). No GS slot data exists for
  the procedural ring; the mat-top placement is the only sensible one
  and is verified by eye (logo on the hex mat).
- Current arena file also carries a 4th material
  `faceclub_floor_plane_blend` on `floor_plane` (600 tris, untextured,
  added by the parallel lane after the first textured build).
- Branding flag: the mat carries Def Jam / SOUTH branding. Per the
  rebrand direction it must be re-skinned to Bannon canon (Shinobi
  Island) before shipping as a Bannon arena. The parallel lane has
  since written `shinobi_island_arena.glb` / `shinobi_island_ring.glb`
  into `glb-textured/` — those are NOT this lane's files; see that
  lane's record.

### Six/eight-sided rings + Bannon ring — 2K26 texture mapping

Sources: `~/workspace/bannon-stages-textured/textures-2k26/` (all files
viewed by eye first; averages below are from the files as read).

| Part | Texture (2K26, real) | Size | Note |
|---|---|---|---|
| mat | `2k26_ring_mat__ring_mat_color.jpg` | 2048x2048 | plain blue-grey mottled canvas, no logo |
| skirt / apron | `2k26_apron01__apron_01_color.jpg` | 2048x512 | WWE "205 LIVE" graphic (see branding flag) |
| ropes | `2k26_rope__rope_color.jpg` | 512x256 | red mottled |
| posts | `2k26_corner_post__rin_pos00_color.jpg` | 512x512 | pale grey steel (see deviation) |
| turnbuckle pads | `2k26_turnbuckle__turnbuckle_color.jpg` | 512x512 | atlas — UVs remapped to the red stripe, u 0.48–0.65, v 0.08–0.92 |
| turnbuckle covers | `2k26_turnbuckle_cover__tb_cover_color.jpg` | 512x512 | atlas — UVs remapped to plain black region, u/v 0.55–0.75 (avoids the WWE logo) |
| cage fence | none — metal PBR fallback kept | — | `fence` material as built (metalness 0.7, roughness 0.5, alpha 0.45) |
| bannon steel (deck/chrome/steps) | none — bare metal PBR kept | — | no texture; not grey, they are dark steel/chrome |

Deviations from the task's shorthand mapping, with reasons:
- Posts use the 2K26 corner-post texture, NOT the turnbuckle texture:
  `turnbuckle_color.jpg` is a multi-part atlas (black / olive / red
  stripe / grey concrete), not a post texture; putting it on a post
  would smear atlas panels over steel. The corner-post texture is the
  correct per-part texture from the same 2K26 ring kit. To do it, the
  shared `steel` material was split (`steel_post_textured` for posts;
  `steel_steps` keeps the bare steel PBR).
- Mat keeps a brand tint (baseColorFactor): the mat texture is
  near-grey, so the original flat colour was normalised (brightest
  channel = 1.0) and kept as a tint, so AAA stays yellow-olive
  (1.0, 0.8, 0), IMPACT stays steel-blue (0.3333, 0.5, 1.0), Bannon
  stays warm tan (1.0, 0.8049, 0.6829), eight-sided stays pale
  blue-grey (0.8636, 0.9091, 1.0). Without the tint the three
  six-sided variants would be byte-identical. All other textured
  materials use a white factor so the texture shows true.
- No normal maps embedded (base colour only, like the Face Club lane):
  the matching `_nrm` files are 0.3–4.9 MB each and add nothing visible
  at these render distances on box-projected 0–1 UVs.
- UVs on all six stand-in/bannon files were already clean 0–1, finite,
  no NaN/extreme values — no UV repair was needed. (Contrast the 2K19
  stadiums in the status record, which do need repair.)
- One spec bug found and fixed in this lane's own embedder: the first
  pass did not update `buffers[0].byteLength` after appending image
  bytes, so image bufferViews extended past the declared buffer length
  (three.js tolerated it; strict loaders would reject it). Fixed in
  `embed-rings.py` (`save_glb` now sets byteLength); all six GLBs were
  re-embedded and re-verified (byteLength matches, images byte-identical,
  geometry untouched outside the intended UV remaps — verified by
  byte-diffing the original BIN region).

Branding flag: the apron texture is WWE "205 LIVE" (WWE logo + 205 LIVE
lettering). It now shows on every ring skirt. Per the Bannon rebrand
direction (no WWE branding stays on a ring in Bannon) it needs a
re-skin by the branding lane before shipping; this lane applied the
real 2K26 texture as tasked and flags it rather than silently keeping
WWE branding.

### Textured GLBs saved — `~/workspace/bannon-stages-textured/glb-textured/`

| GLB | Bytes | Images | SHA-256 (first 12) |
|---|---|---|---|
| faceclub_arena.glb | 2,045,448 | 2 | b034700c8663 |
| faceclub_ring.glb | 591,072 | 1 | 686313bcd0b1 |
| sixsided_aaa.glb | 743,868 | 6 | 17229bf7208f |
| sixsided_impact.glb | 743,872 | 6 | ad454d012ca1 |
| sixsided_bannon.glb | 743,872 | 6 | e4d69a53c195 |
| eightsided_ring.glb | 786,656 | 6 | ad5e0d82f98b |
| eightsided_cage.glb | 734,812 | 6 | c8ba501818dc |
| bannon_ring.glb | 1,392,412 | 4 | 93ae513e7dfe |

Face Club copies are sha-identical to
`bannon-rings-6-8/glb/faceclub_arena.glb` /
`faceclub_ring.glb` as of this writing. (The parallel lane was still
editing those sources during this lane; re-copy if they move again.)
`shinobi_island_*.glb` in the same dir belong to the parallel lane.

### Renders — `~/workspace/bannon-stages-textured/renders/` (1280x720)

16 files, wide + close each, all shot with zero Playwright errors:
`faceclub_arena_textured_{wide,close}.png` (7,719 tris),
`faceclub_ring_textured_{wide,close}.png` (1,224),
`sixsided_aaa_textured_{wide,close}.png` (1,224),
`sixsided_impact_textured_{wide,close}.png` (1,224),
`sixsided_bannon_textured_{wide,close}.png` (1,224),
`eightsided_ring_textured_{wide,close}.png` (1,620),
`eightsided_cage_textured_{wide,close}.png` (1,140),
`bannon_ring_textured_{wide,close}.png` (11,610).
Eye-verified: none is grey. AAA mat yellow-olive, IMPACT mat steel-blue,
Bannon mat warm tan, eight-sided pale blue-grey; red ropes and red pads
on all six/eight rings; purple 205 LIVE apron visible on skirts;
Def Jam SOUTH logo legible on both Face Club mats.

### Known defect — bannon_ring ropes/pads render pale gold in the viewer

`bannon_ring.glb`'s ropes, pads, mat border and mat logo ring render
pale gold (approx. RGB 242,204,131) in both viewers tried
(`bannon-rings-6-8/viewer/render.html` and
`bannon-actual-arenas/render.html`), even though the file is verified
correct: `accent_rope` has the red rope texture attached (browser
decodes it to avg RGB 181,20,20), `accent_pad` has the turnbuckle
texture, UVs are 0–1 and finite, normals are unit length. Live
in-browser checks (material state, decoded texture averages, hide test)
all confirm the data is right, and the mat/apron in the SAME file DO
show their textures. The anomaly is pre-existing, not introduced by
this embed: the untouched original `bannon_ring.glb` renders the same
pale gold, and forcing its rope material to pure red / green / blue /
dim grey / matte in the live page does not change it, while the same
live override DOES recolour the six-sided rings' ropes. No GLB-side
material tweak tried (factor, map on/off, metalness, roughness) moves
it, so no such tweak was shipped. Likely cause is in how this source
Blender file's rope/pad meshes interact with the viewer (geometry or
lighting), not in the texture data. Next step if the owner wants red
ropes on Bannon's own ring: rebuild the rope/pad meshes as proper
cylinders/boxes in the source file, or investigate the viewer lighting
for those meshes — do not re-embed the same textures expecting a
different result.

### Still untextured, with exact reasons

- 2K19 arena GLBs (arstadium00029/00022/00011, arentrance00105/00018,
  arfloor00062, arceilinglight00007, arledapron05): still grey. The
  2K19 texmap embed is a separate lane's work
  (`embed_texmap_2k19.py`, `glb-arena-textured/` appeared in this dir
  during this lane) — the PNG download resume + texmap embed were NOT
  done here; this lane's scope was Face Club + the rings. The 36/102
  PNGs in `textures-2k19/` are that lane's.
- Face Club parts other than the two mapped patches (see above): no
  source PNG exists for their GS slots; vertex-colour only.
- TNA six-sided ring: no GLB exists yet (PHM geometry undeciphered);
  the six-sided stand-ins above remain stand-ins, now textured.
- Eight-sided roped ring / cage: no real source exists (see
  `bannon-rings-6-8/REAL_SOURCES.md`); stand-ins, now textured.
