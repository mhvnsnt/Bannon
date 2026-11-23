# Bannon-canon retexture — textured arenas/rings

Date: 2026-11-22. Owner direction (2026-11-22): texture them ALL first
straight from the actual games, show them, then retexture as stuff from my
universe — from my books and games and canon. **No WWE/AAA/IMPACT branding
stays.** Brand sources: `~/workspace/bannon-branded-rings-rebrand.md`
(17 brands, palettes, taglines, mapping) and
`~/workspace/bannon-faceclub-shinobi-island.md` (the Shinobi method).
Brand art: `~/workspace/bannon-branding/<brand>/` (logo 01, wordmark 02,
mat-centre 03, apron-front 04 — all three brands used here have all four).

## Status: DONE for the minimum set + verified by eye

Six Bannon-canon GLBs in `~/workspace/bannon-stages-textured/glb-bannon/`,
15 renders at 1280×720 in `~/workspace/bannon-stages-textured/renders-bannon/`
(all shot with zero Playwright errors). Builder (re-runnable):
`~/workspace/bannon-stages-textured/work-bannon/retexture_bannon.py`
(+ `shoot_bannon.py`, `viewer-bannon/render-bannon.html`, staging server
was port 8909, stopped after the shoot). Sources untouched; geometry, UVs
and tri counts unchanged on every file (asserted in the builder).

## What was retextured — GLB → brand

| Output GLB | Source GLB | Brand | Tris | Size | SHA-256 (first 16) |
|---|---|---|---|---|---|
| `bannon_ring_bannon.glb` | `glb-textured/bannon_ring.glb` | **BANNON** #ff7a1a, THE ARCHITECT | 11,610 | 2,378,656 | `abd7da0bd9a98614` |
| `sixsided_lucha.glb` | `glb-textured/sixsided_aaa.glb` | **LUCHA ETERNAL** #e67e22 / #ffd24a | 1,224 | 1,865,424 | `64f2362a834b9fec` |
| `eightsided_octagon.glb` | `glb-textured/eightsided_ring.glb` | **OCTAGON** #11cfff, NO ESCAPE | 1,620 | 1,522,900 | `83bac9b2ad1d135c` |
| `arfloor00062_bannon.glb` | `glb-arena-textured/arfloor00062.glb` | **BANNON** stage/floor/tron | 78,380 | 9,212,720 | `504a5329f22834b2` |
| `arledapron05_bannon.glb` | `glb-arena-textured/arledapron05.glb` | **BANNON** LED apron | 384 | 181,084 | `423ed1af5b1b7a86` |
| `arstadium00029_bannon.glb` | `glb-arena-textured/arstadium00029.glb` | **BANNON** shell (byte copy) | 162,604 | 9,124,352 | `8af2f9b553bc2735` |

## What changed, surface by surface

### Rings (all three)
- **Mat:** brand mat-centre image (2048×2048 JPEG), full-bleed. LUCHA's art
  is an octagon on a white background — the white corners were flood-filled
  with the art's own dark navy so no white shows through the hex mat's
  clipped corners. Mat tint factor set to white (the six-sided mats carried
  a yellow-olive / steel-blue tint; the Bannon ring's mat carried a warm
  tan tint) so the brand mat shows true.
- **Apron/skirt:** brand apron-front art (2048×512 JPEG) on the six- and
  eight-sided rings — LUCHA's 1920×1280 art is offset-cropped to the
  LUCHA+ETERNAL+mask band; BANNON/OCTAGON's 2736×912 banners are
  centre-cropped. The skirt UV wraps the texture once around the ring, so
  the banner reads on the front faces and mirrors on the far faces (same
  behaviour as the original 205 LIVE apron). **Bannon's own ring is the
  exception:** its apron box maps each side face to the centre u-band of a
  different v-quarter, so any banner/text smears into stripes (seen by eye)
  and even a 4-row stacked-wordmark design minifies into stripes (proven
  by a red/green/blue/yellow quadrant debug render). Its skirt is solid
  BANNON orange instead; the legible BANNON mark on that ring is the mat.
- **Ropes:** solid brand-accent texture (LUCHA #e67e22, OCTAGON #11cfff,
  BANNON #ff7a1a). **Pads:** solid accent (LUCHA gold #ffd24a, OCTAGON
  #11cfff, BANNON #ff7a1a). **Covers** (six/eight rings): solid near-black.
- **Kept:** the 2K26 corner-post steel texture (unbranded steel), the steel
  steps, the deck/chrome. The WWE "205 LIVE" apron texture, the red rope
  texture and the turnbuckle-atlas pad/cover textures are gone from all
  three rings.

### Stadium arena (BANNON set = shell + floor + LED apron + ring)
- `arfloor00062` (the RAW stage/floor — the ring itself is NOT in the 2K19
  arena GLBs; the ring in the arena set is `bannon_ring_bannon.glb`):
  - `28_raw02.png` (1024² white side-panel atlas, stage side wall + header):
    multiplied by BANNON orange — panels turn orange, panel lines stay.
  - `28_raw02_ti.png` (1024×512 dark backdrop atlas, the 16.6 m stage
    backdrop wall): BANNON wordmark tiled 4× over the same dark panels +
    orange frame stripes.
  - `baddblood3_3.png` (1024² stage-front panel): full BANNON tron image
    (dark bg, orange frame, BANNON / THE ARCHITECT, composed from the
    mat-centre + PIL text — titantron art, surface 11, does not exist yet
    for BANNON/LUCHA/OCTAGON, same as the Shinobi lane did).
  - Normal maps and all other textures kept byte-identical.
- `arledapron05`: `led_frame.png` → solid BANNON orange. (Text smeared
  into a maze on the first pass — the mesh tiles the texture many times
  along its length; a slatted version moiréd at render distance. Solid
  cannot alias.)
- `arstadium00029` shell: **byte copy.** Its 16 textures carry no readable
  WWE branding — exit signs, curtains (`sta_maku0`), doors, chairs, roof,
  trashcan, fence truss — verified by reading the textures and by the
  inside render. Note: this copy is of the UV-repaired file (7 NaN-UV
  meshes planar-repaired by the repair lane, 22:21), not the raw embed.

### Face Club → Shinobi — VERIFIED, not redone
`shinobi_island_arena.glb` + `shinobi_island_ring.glb` already existed.
Eye-checked this lane: `shinobi_ring_wide.png` (six-sided ring, SHINOBI 99
mat, neon-green ropes/pads, black covers/skirt, no Def Jam branding) and
`shinobi_arena_inside.png` (dark neon-green club, SHINOBI / LEVEL 99
hanging banners, glowing shuriken centrepiece, glowing green mat,
tables/chairs/people silhouettes, green-grid floor, no grey anywhere).
The mat reads "SHINOBI 99" upright from the top; the wide-view reversal is
just the far side of the mat, normal for a ring mat.

## Eye-verification (1280×720, headless Chromium + swiftshader)

| Render | Verdict |
|---|---|
| `six_lucha_top.png` | PASS — LUCHA ETERNAL + mask upright, papel picado border intact, no white corners, orange ropes, gold pads, black covers |
| `six_lucha_wide.png` | PASS — LUCHA apron on the skirt, orange ropes, gold pads, black covers, LUCHA mat |
| `eight_octagon_top.png` | PASS — OCTAGON / NO ESCAPE upright, cyan cage border, cyan ropes, black covers |
| `eight_octagon_wide.png` | PASS — cyan ropes/pads, OCTAGON mat, OCTAGON apron fragments on the skirt |
| `bannon_ring_top.png` | PASS — BANNON blueprint mat upright, orange logo ring (see caveat) |
| `bannon_ring_wide.png` / `bannon_ring_skirt.png` | PASS — clean solid-orange skirt, blueprint mat; ropes/pads pale gold in the viewer (see caveat) |
| `bannon_ring_close.png` | PASS — blueprint mat + logo ring; pads pale gold (caveat) |
| `bannon_arena_inside.png` | PASS — BANNON ring in the bowl, orange stage side panels + header, BANNON tron panel under the big screen, teal seating, dark shell |
| `bannon_arena_stage.png` | MIXED, honest — orange stage elements read, but the backdrop wordmark and tron-panel text fragment across the atlas islands (see §Branding remaining) |
| `bannon_arena_wide.png` | Not usable as verification — the closed bowl reads as a dark slab from outside; inside/stage are the verification views |
| `led_apron_bannon_wide.png` | PASS — clean solid-orange LED bar (white bar is the procedural screen, see below) |

## Branding remaining / un-replaced — and why

1. **Procedural video screens (0320–0330, `yModelMovie`) in `arfloor00062`
   and `arledapron05`.** They carry no static texture — the big black
   screen in the stage renders is one of them (white in the LED-apron
   solo render). At runtime the Bannon loader feeds these procedurally;
   they need a Bannon screen feed, not a texture swap. Out of scope for
   this lane.
2. **Stage wordmarks fragment on the 2K19 atlases.** `28_raw02_ti`
   (backdrop) and `baddblood3_3` (stage-front panel) are atlases whose
   islands split any text into fragments — the stage reads as BANNON
   orange/black, but the wordmark is not legible at render distance.
   Fixing it properly means re-UVing those stage meshes (or rebuilding
   the stage front as a clean quad with the tron image), not another
   texture swap.
3. **Bannon ring ropes/pads render pale gold in the viewer, not orange.**
   Pre-existing, documented in the embed record, and also present in the
   untouched original: the embedded rope/pad images in the shipped file
   are verified solid #ff7a1a (avg RGB 254,121,26 read back from the GLB),
   but the viewer renders them pale gold (~242,204,131) and no GLB-side
   material tweak moves it. Likely the Blender source's rope/pad meshes
   vs the viewer, not the texture data. Next step if the owner wants
   orange ropes on Bannon's own ring: rebuild the rope/pad meshes as
   proper cylinders/boxes in the source file.
4. **Bannon ring logo ring crosses the mat text.** The pale-gold `mat_logo_ring`
   torus sits over the centre of the mat and crosses "BANNON". Pre-existing
   geometry (also in the original); the text is fully legible in the top view.
5. **Apron wrap mirroring.** On the six/eight-sided rings the apron
   texture wraps once around the skirt, so far-side faces show the banner
   mirrored/upside-down. Same behaviour as the original 205 LIVE apron.
6. **The other 14 brands / other stadiums NOT done.** This lane did the
   minimum set: BANNON stadium + ring, LUCHA six-sided, OCTAGON
   eight-sided, Shinobi verified. Remaining per the rebrand file: SD →
   JPCW, WM → AWE/HOLLYWOOD, NXT → PROVING GROUND (and the other 13
   brands' rings), plus the `.arenaprofile` logo-field hygiene and the
   2K26 ring-kit GLB branding audit. The 37 2K26 arena profiles still
   carry the WWE logo enum in preset data (not rendered in v1).
7. **Titantron art (surface 11) missing for BANNON/LUCHA/OCTAGON** (and
   12 other brands' surfaces) in `bannon-branding/` — the tron images
   used here are composed, not generated brand art. The branding lane
   stopped at 97/340 images on the HTTP 429 rate-limit hard stop.
8. **Barricade / announce table / stage-ramp branding images** (surfaces
   08/09/13/14) do not exist for BANNON/LUCHA/OCTAGON yet, and the Face
   Club geometry has no barricade/announce-table meshes at all — those
   come from the 2K26 kit at wiring time.
9. **Crowd signs / shirts.** Out of scope for the ring rebrand (crowd
   lane); the 2K19 `crowdseats` textures carry no people.
