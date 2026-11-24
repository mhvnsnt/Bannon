# HANDOFF — Arena Rebrand (2K26 corporate/WWE branding → Mars's brands)

**Date:** 2026-11-23/24 · **Lane:** arena rebrand (arcade side)
**Workdir:** `~/workspace/bannon-2k26-arena-rebrand/`
**Status:** COMPLETE — re-skinned set verified, ready for the coordinator to land.

> **THIS HANDOFF SUPERSEDES `ARENA-TEXTURES-HANDOFF.md`.**
> The textures lane's `textured/` set (22 GLBs) is the pre-rebrand source.
> Land THIS set (`rebranded/`, 22 GLBs) instead — it contains the same 22
> GLBs, 2 re-skinned, 20 byte-identical. Do NOT land `textured/` — it still
> carries Minute Maid, Snickers, Visual Concepts, WWE logos, and the
> WrestleMania plate.

## Mars's order (2026-11-23 ~22:31)

Replace ALL corporate + WWE branding in the 2K26 arena with HIS brands,
universe, games, repos, logos, and art. The arena advertises his stuff —
his other games and shows, his repos, his logos, his art — plus NEW art
made for his shows where none exists. No real corporations, no WWE.

## Deliverable

`~/workspace/bannon-2k26-arena-rebrand/rebranded/` — **22 GLBs, 90.2 MB**
(90,172,028 bytes), same filenames as the textures lane's `textured/`
set. Land to `assets/models/2k26/arena/` (same filenames, textures
embedded as PNGs), exactly as the textures handoff specified. Texture
swaps only in the ads GLB; the sign GLB has ONE targeted geometry
repair (the 3D WWE "W" relief flattened — see below), everything else
in it is texture-only. The other 20 are byte-identical to `textured/`.

## Per-GLB re-brand status

### Re-skinned (2 GLBs — the only ones that carried branding)

**1. `fleetcenter_ads__bakedfile01.glb`** (206 KB → 963 KB)
5 ad materials, all `doubleSided: true` (the textures lane's bowl-side
fix is preserved — verified in renders, see below):

| Material | Was (2K26) | Now (Mars) | Texture | Size |
|---|---|---|---|---|
| ad_4 | VISUAL CONCEPTS (red bg) | **BANNON** — steel letters + belt (key art) | `ad_bannon_1024x256` | 1024×256 |
| ad_6 | "Please. Don't try this at home." (WWE safety msg) | **MPersona** — orb + "THE AI THAT LEARNS YOU" | `ad_mpersona_512x128` | 512×128 |
| ad_7 | SNICKERS | **JPCW** — rising sun + "STRONG STYLE" | `ad_jpcw_512x128` | 512×128 |
| ad_8 | Minute Maid (black bg, lemons) | **NWC** — B&W spray logo + "HOSTILE TAKEOVER" | `ad_nwc_1024x256` | 1024×256 |
| ad_WWE | WWE logo (black bg) | **AWE** — gold starburst + "GLOBAL SPECTACLE" | `ad_awe_1024x256` | 1024×256 |

Billboard coverage: BB1/BB3/BB4/BB6 carry BANNON+JPCW; BB1/BB6/BB7/BB8
carry NWC; BB2/BB5 carry MPersona+AWE; BB2/BB3/BB5 carry AWE. Frame
material `alumi_bil1` is unbranded (kept). ad_6 keeps `alphaMode: MASK`
from the source — harmless with the opaque MPersona texture.
Swap verification: all 67 non-image bufferViews hash-identical to the
source; all 5 new images decode at the right size. Also fixed the
source GLB's under-declared `buffers[0].byteLength` (89,844 → true BIN
length) in the rebuild.

**2. `wmmr26_sign_01__bakedfile01.glb`** (2.79 MB → 1.48 MB)
The hanging WrestleMania sign. Color + emissive (2048×2048) rebuilt as
the **BANNON marquee**: dark plate, gold top rule, gold-gradient
"BANNON", orange triangle (Bannon's mark) on the diamond peak, "OFF THE
TOP ROPE" subline (64px, tex y 1180) below BANNON. Removed: gold
WRESTLEMANIA plate + wings + diamond, WWE logo (top-right), yellow
WrestleMania sunburst blob, olive bottom ornament — all painted out
(housing grey / black) with fringe + halo passes verified at zoom
(0 yellow-ish pixels remain outside the plate). The bottom gold rule
was DELETED (it leaked onto the sign's back — see render notes). Normal
map untouched (unbranded). Swap verification: all 6 non-image
bufferViews hash-identical; both new images decode at 2048×2048.

**Geometry repair on the sign (the ONE exception to texture-only):**
the WWE "W" is a 3D relief MODELED INTO the mesh (87 verts protruding
to z=0.157 above the z=0.121 diamond surface — proven by a flat-grey
render where the W was still visible as relief). Mars's order ("replace
ALL WWE branding") outranks the texture-only constraint here: the 87
verts were flattened to z=0.121 and the 32 W-top verts re-UV'd to a
dark-plate point (0.5, 0.34) so no grey W-shaped patch remains
(`tools/flatten_w.py`). POSITION max z is now 0.1269 (a surface vert,
not the W); no vert exceeds z=0.13 anywhere on the sign. The normal map
at the W's UV region is flat, so no normal-map fix was needed.

### Passed through byte-identical (20 GLBs — no branding found)

fleetcenter_new bf01 + bf03 (shells), modern_ceiling_lighting, fence,
curtain, header, wall_l, wall_r, fleetcenter_ads is re-skinned (above),
9 lights (00/02/03/04/11/16/17/20/22), double/single banner, banner
ceiling lighting. Every texture in these 20 was eye-checked: generic
materials only (dark curtain, blank/off tron screens, grey panels, LED
dots, dark metal, wood/marble, concrete, dark glass). The red "EXIT"
sign is generic safety signage, NOT corporate branding — kept.
Checked and CLEAR: VIP_TV, sta_maku0, Stage_Tron_01 (pure black —
blank/off screen, available surface for future show content, not in
scope to fill), msg_score0/1, LED_Curtain_01, Fleet_roof2,
Wall_Vip_Room, Concete_Exit, Glass_Luxury_Box.

Copies verified by md5 against the textures lane's `textured/` set.

## Render verification

All renders in `renders/` (Blender 4.0.2 EEVEE). Every re-skinned GLB
was re-rendered and eye-checked by the lane. **All PASS.**

### Billboards (`fleetcenter_ads`) — PASS
- `billboard_1_front.png` — BANNON + JPCW + NWC all read correctly
  (not mirrored) from the bowl side.
- `billboard_2_front.png` — MPersona + AWE read correctly from the
  bowl side.
- No corporate/WWE mark remains on any billboard. The textures lane's
  `doubleSided` fix is preserved (all 5 ad materials still double-sided).

### Sign (`wmmr26_sign_01`) — PASS (front v7 + back v7)
- `wmmr26_sign_front_v7.png` — BANNON reads correctly (gold gradient),
  orange triangle on the diamond peak, "OFF THE TOP ROPE" fully visible
  below BANNON (no clipping), no W, no WWE, no sunburst, no yellow.
- `wmmr26_sign_back_v7.png` — black, like the ORIGINAL sign's back
  (verified against `wmmr26_sign_orig_back.png`): no gold "P", no gold
  rule line, no fragments. The back is intentionally blank — the back
  UVs don't sample the plate art by design.

### How the sign got there (7 texture versions + 1 geometry fix)
- **v1–v4:** plate build + debrand (WWE logo, sunburst blob, gold
  WRESTLEMANIA lockup, olive ornament) + fringe/halo passes.
- **v5:** the front render showed a grey **"W" on the diamond peak**
  and the back render showed a gold **"P"** + a gold rule line.
  A flat-grey render proved the W is 3D geometry (relief), not texture
  → flattened (see above). A black-texture render proved the P is
  texture, not geometry/normal. The P's source took full UV forensics:
  **the glTF V axis was the trap — glTF v=0 is the TOP of the image
  (`tex_y = v*2048`), not the bottom.** Every early forensic pass used
  the inverted formula and found nothing. With the correct mapping:
  the P is the ROPE-P, sampled by the peak-back faces 1210–1213, and
  the back's gold line is the BOTTOM rule (24 back faces), not the top
  rule (0 back faces). Back faces sample NOTHING in tex-y 352–1408.
  Fix: subline moved out of the back-sampled band (y 1420 → 1320),
  bottom rule deleted. Top rule stays (back-safe).
- **v6:** subline at y 1320 (mesh Y 0.57–1.22) was occluded by the
  sign's bottom ornament (tops out ~mesh Y 1.0) → moved to y 1210.
- **v7 (final):** the 92px subline at y 1210 still had its feet clipped
  by the ornament (tops out ~mesh Y 1.3) → shrunk to 64px at y 1180
  (mesh Y ~1.4–1.6: above the ornament, below BANNON's ink bottom at
  tex y 1170, 23px gap). Fully visible, no clipping. Back re-rendered
  at v7 to confirm (unchanged — no back face samples tex-y 1180–1245).

### The 20 pass-through GLBs
Not re-rendered (byte-identical to the textures lane's set, which the
textures lane rendered + eye-checked 29/29 PASS). Their textures were
eye-checked individually during this lane's inventory — no branding.

## V-mapping lesson (for future lanes)

glTF UVs: **v=0 is the TOP of the image** — `tex_y = v * height`.
Blender's UVs are v=0 at the BOTTOM, but Blender's glTF importer
handles the flip; the UVs STORED in the GLB follow the glTF
convention. Any Python UV forensics on a GLB must use `tex_y = v*h`,
not `(1-v)*h`. Getting this backwards silently inverts every
texture-region conclusion (it cost this lane a full diagnostic round
on the back "P").

## Art sources (pre-made parts first)

**Repo-pulled** (from `~/workspace/google-pro-max/images/`, the source the
repo's `assets/branding/` copies were landed from — the local
`bannon-upgrade` clone's `assets/branding/` is empty/stale):
- `bannon-key-art.png` → BANNON ad + books ad background
- `awe-logo.png` → AWE ad (starburst + wordmark + tagline)
- `jpcw-logo.png` → JPCW ad (rising sun + wordmark + tagline)
- `nwc-logo-bw.png` → NWC ad (APPROVED B&W logo; green = alternate)
- `concretedragon-itch/screenshots/03-mid-fight.png` → Concrete Dragon ad

**Generated by this lane** (no repo art exists — this lane is the SOLE
generator of new ad art per the Bannon deconfliction):
- MPersona ad (dark void + colorful orb — MPersona's design language)
- Western Heart ad (desert sunset + mesas)
- Shinobi 99 / Level 99 ad (neon grid)
- WMMR26 sign plate (PIL: gold-gradient BANNON + triangle + subline)

No Western Heart / MPersona / books / Level 99 image art exists anywhere
in the workspace (searched 2026-11-23) — generation was the genuine gap.

## Brand-art kit (for the Bannon ring re-brand lane)

**`~/workspace/bannon-2k26-arena-rebrand/brand-kit/`** — see
`brand-kit/INDEX.md` for the full index.
- `generated/ads-1024x256/` + `generated/ads-512x128/` — all 9 brand ads
  in both sizes (BANNON, NWC, AWE, JPCW, MPersona, Western Heart,
  Concrete Dragon, Off the Top Rope books, Shinobi 99).
- `pulled/logos/` — Bannon key art, AWE/JPCW/NWC logos (B&W NWC = main).
- `pulled/arenas/` — approved arena images, incl. the LOCKED NWC
  boombox arena.
- `pulled/games/` — Concrete Dragon screenshot.
The ring lane uses repo-pulled art ONLY and generates NOTHING — anything
it can't cover from the repos comes from this kit. If it needs an ad for
a show not in the kit, flag it to the arcade side (this lane) instead of
generating a competing version.

## Flagged for Bannon (not my scope — do NOT land from here)

- **13 ring pieces + 4 ring-kit overlaps** (apron01 ×2,
  barricade_modern_led ×3, corner_post, floor_mattress, led_apron,
  led_corner_post, ring_mat, rope, turnbuckle ×2; floor, titantron,
  arena_chair, stadium_chair): Bannon's ring re-brand lane owns these.
  Their branding was NOT inventoried by this lane — the ring lane
  inventories + re-skins them from the repos + this kit.
- **Soup-flagged ring-kit files** (from the textures lane, unchanged):
  arena_chair (3/4 prims), stadium_chair (2/3), led_corner_post (1/4),
  rope (1/2) — same `fix_indices.py` approach as the fleetcenter fix.
- **Wiring lane:** use the ring-kit versions for the 4 overlaps (floor,
  titantron, arena_chair, stadium_chair). The re-skinned set slots in
  under the same loader as the textured set — same filenames, same
  geometry, same material names. The fleetcenter shells still need
  decimation before slotting in (302k/324k tris true LOD0 each — the
  textures lane's flag stands).
- **Stage_Tron screens are blank/off** (pure black texture) — available
  surfaces for future show content; not in this lane's scope to fill.

## Tools (all in `~/workspace/bannon-2k26-arena-rebrand/tools/`)

- `build_ads.py` — the 5 arena ads (v1)
- `fix_ads.py` — AWE/JPCW/NWC recomposites (band detection + soft masks)
- `build_sign.py` / `fix_sign.py` / `fix_sign2.py` — sign plate v1/v2/v3
  (+ a patch step: logo-rect grey re-fill, emissive black-outs, yellow
  desaturation)
- `fix_sign3.py` — v5: subline y 1420 → 1320, bottom rule deleted
  (back-P + back-line fix, correct V mapping)
- `fix_sign4.py` — v6: subline y 1320 → 1210 (ornament occlusion)
- `fix_sign5.py` — v7: subline 92px → 64px at y 1180 (final)
- `flatten_w.py` — flatten the 3D WWE "W" relief + re-UV the W verts
  (must re-run after every `swap_textures.py` run — the swap rebuilds
  from the textures-lane source)
- `render_sign_closeup.py` — front/back closeup renders (dist span×1.3)
- `render_sign_black.py` — black-texture diagnostic (proved the P is
  texture, not geometry/normal)
- `render_sign_grey.py` — flat-grey diagnostic (proved the W is geometry)
- `swap_textures.py` — GLB texture swap + verification + 20-file copy
- `build_kit.py` — kit assembly + the 4 generated ads + MPersona 1024
- `art/ads/` — the 5 arena ads · `art/sign/` — sign color + emissive
  (v4 backups kept as `*_v4.png`)
- `renders/` — verification renders of the 2 re-skinned GLBs
  (billboards + sign front/back v5/v6/v7 + diagnostics)

## Landing notes for the coordinator

- Land `rebranded/` (22 GLBs) to `assets/models/2k26/arena/`, same
  filenames. This SUPERSEDES the textures lane's `textured/` set — do
  not land both.
- `brand-kit/` should ALSO land (suggested: `assets/branding/kit/` or
  `docs/brand-kit/` — coordinator's call) so the Bannon ring lane and
  future lanes can pull from it. The kit's pulled art duplicates some
  `assets/branding/` files by design (it is the working kit).
- `HANDOFF.md` (this file) + the kit `INDEX.md` land with the set.
- Nothing was pushed to the repo by this lane — coordinator owns landing.
