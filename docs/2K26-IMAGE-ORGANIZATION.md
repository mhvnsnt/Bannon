# How 2K26 organizes its logos + custom images — and how Bannon mirrors it

Grounded in the extracted 2K26 data in hand + 2K's own docs. Every claim below
names its source file; nothing here is guessed from memory.

## 1. What 2K26 does

### 1.1 In-game logo files: `Logo/CAC/<slot>/<id>/Textures/`
Source: `tools/2k26-everything-sweep/extracts/extract_logo_cac.txt` (PR #174,
4,232 files). Championship-logo slots (Create-A-Championship):

| Slot | IDs | Count |
|---|---|---|
| `LBC0_CenterPlate_Logo` | 20011–29801 | 178 ids |
| `LBS0_SidePlateCommon` | 20012–30144 | 142 ids |
| `LBS1_SidePlateL_Logo` | 20011–29403 | 58 ids |
| `LBS2_SidePlateR_Logo` | 20011–29402 | 38 ids |
| `LGB7_Pattern_Logo` | 0–56 | 57 ids |
| `LGB9_CSPCenterPlate_Logo` | 100–181 | 19 ids |
| `LGB8_Material_Logo` | 0–16 | 17 ids |
| `LGB2/3/4/5/6` (D-center / D-side plates) | 100–180 | 9–10 ids each |

Each ID folder holds the same set: `Textures/design_{color,mask,metal,normal,
roughness,blur}.dds` + `design_thum.dds` (thumbnail) + `design.mskinfo`.
Pattern: **slot directory → 5-digit numeric ID → texture set + thumbnail.**

### 1.2 Show logos: `CreateShow/`
Source: `extract_createshow.txt` (PR #174, 42 files). The show creator's
logo/presentation data: `LogoInfoData.jsfb`, `LogoAnime.jsfb`,
`TransitionLogoAnimeData.jsfb`, `NameplateData.jsfb`, `NameplateAnimeData.jsfb`,
`WatermarkDisplayAreaMenuAssetData.jsfb`, `MatchUpScreenAsset.jsfb`,
`UIPresentationElementsData.jsfb`, plus menu-asset companions (`*MenuAssetData`).
A show's logo is a data record (info + animation + transition + watermark),
not a loose image.

### 1.3 UI + arena textures: `.dds` + `.tex` pairs
Source: `ui_paths_all.txt` (8,073 UI paths, `bannon-2k26-ui/research/`).
Every UI texture ships as a `.dds` + `.tex` pair
(`UI/Assets/CommonUI/Common/WWE2K26_Logo_FullColor_Large.dds/.tex`,
`wwe_logo.dds/.tex`, `CM_2K26_Logo_01.dds/.tex`, …).
Arena dressing lives under `UI/Assets/Arena/Commonness/<surface>/<id>_<SHOW>_<YEAR>/`
with a `<surface>_Thumbnail.dds` inside; surfaces seen: **Floor, Header,
Titantron, Wall_L, Wall_R** (e.g. `Titantron/00128_RAW_2024/Titantron_Thumbnail.dds`).

### 1.4 Custom images: the uploader + Image Manager
Sources: 2K Support, "WWE 2K: Image Uploader Tool and Community Creations"
(support.wwe2k.com, updated 2026-07-08); WWE 2K26 image-upload guides.

- Upload at wwe2k.com (Image Uploader Tool), then collect in-game at
  **Online → Community Creations → Image Manager → Incoming**.
- **JPG or PNG, under 1 MB each** (hard limit — a file at/over 1 MB is rejected).
- **PNG for logos/branding** (transparency — no white box on a jersey or mat);
  JPG for photos/face scans.
- Uploader size menu: **512×512, 256×256, 128×128, 1024×1024, 1024×512,
  1024×256, 1024×128**, Face Photo 512×512, Custom Portrait 1024×1024,
  Crowd Sign 128×128.
- **2,000 Create-An-Image slots** (2K Ringside Report, via
  `bannon-2k26-caw/payload/docs/2K26-CAW.md` §1.3); 200 CAW save slots;
  60 attire layers + 40 head/body layers per wrestler.
- In-game the same surfaces take custom images: ring mat ("Ring → Mat →
  Add New Image → Custom Images"), attire, Titantron, arena parts.

## 2. How Bannon mirrors it

| 2K26 | Bannon (this PR) |
|---|---|
| `Logo/CAC/<slot>/<5-digit id>/` | `assets/images/shows/<show>/` + 5-digit slot IDs in the registry (logo 20011+, apron 20111+, titantron 20211+, floor 20311+, wall 20411+, tattoo 20511+, clothing 20611+) |
| `design_thum.dds` thumbnail per item | Image Manager renders live `<img>` thumbnails from the same files |
| `CreateShow/LogoInfoData` etc. | `assets/images/bannon_show_images.json` — the slot registry (id, surface, show, name, path, size, format, method, bytes) + `window.BANNON_IMAGE_SLOTS` in the engine |
| `Commonness/Floor|Titantron|Wall_*` | `floor.png` / `wall.png` / `titantron.*` per show (2K26 surface names kept) |
| Uploader sizes | logos 512×512 · aprons 1024×128 · Titantron 1024×512 · floor/wall 1024×1024 · tattoos/clothing 512×512 — every size is a 2K26 uploader size |
| JPG/PNG under 1 MB | all 73 raster files are PNG/JPG and under 1 MB (largest ≈ 340 KB); JPG only for the 6 opaque AI-photo Titantrons (2K26's DDS is compressed too) |
| 2,000-image cap | `BANNON_IMAGE_CAP = 2000`; 73 used in v1 |
| Image Manager (Online → Community Creations) | **🖼️ IMAGES hub tile** → `BANNON_IMAGE_MANAGER` panel (`window.openImageManager()`): browse by surface, tap a show image to apply it to the current arena, tap a tattoo/shirt to pick it for a fighter |
| PNG transparency for logos | logos, tattoos, clothing are transparent PNGs; SVG vector sources kept next to the rasters (`logo.svg` beside `logo.png`) |

## 3. The shows + the weekly-show mapping

The 17 shows are the game's `ARENA_PRESETS` (colors/taglines copied from
`ARENA_PRESETS` + `PROMO_VIBES` in `BANNON_v150.src.html`). The shows
workstream's 7 weekly shows (Book 5, ch. 25–29 + 45–46) map onto them:

| Weekly show (Book 5) | Preset | Brand color |
|---|---|---|
| Monday Night NWC | NWC | `#22ff88` |
| Wednesday Night Slaughterhouse | STICKUP | `#ff2222` |
| Friday Night JPCW | JPCW | `#33ccff` |
| Saturday Night Level 99 | SHINOBI | `#39ff14` |
| Sunday Night Core Unlocked | BUC | `#ffcf33` |
| Monday Night Iron | IRONDOJO | `#8895a5` |
| Wednesday Night Vogue | HOLLYWOOD | `#d4af37` |

The other 10 presets (BANNON, AWE, LUCHA, RISING, MAPLE, SANDLOT, OCTAGON,
LEGACY, NETFED, PROVING) are the rest of the universe's promotions, each with
the same full image set.

## 4. Coverage (v1)

Per show: logo (SVG + PNG) · apron · Titantron. Flagship shows
(BUC, BANNON, AWE, SHINOBI, STICKUP, LUCHA) also get arena floor + wall
textures. Shared CAS-adjacent decals: 6 tattoos + 4 shirt graphics.
Methods: (a) generative/PIL — aprons, Titantrons (11), floors, walls;
(b) vector/SVG — all 17 logos (PNG rendered from the SVG via headless
Chromium, so raster can never drift from vector); (c) AI-generated —
6 Titantron hero backgrounds (logo composited over), 6 tattoos, 4 shirts
(white-keyed to transparent). Every image was look-checked before landing;
the fixes (LUCHA mask, MAPLE leaf, PROVING check, STICKUP hood, BUC
chevrons, SANDLOT contrast, floor watermark strength) are recorded in the
lane worklog.

## 5. Wiring (what the engine does with the images)

- Presets carry `logo` / `apron` / `titantron` / `floor` / `wall` paths.
  The Titantron, apron, and mat-center logo draw the image over the
  procedural canvas fallback once it loads — a missing file never blanks
  a surface. `BANNON_TRON.draw` (the animated tron) uses the Titantron
  image as its base and keeps the pulse glow, scanline sweep, and
  entrance banner on top.
- The arena floor takes the show's `floor.png` where one exists
  (flagships); other shows keep the plain color floor.
- `BANNON_IMAGES` API: `list(surface)` / `byShow(show)` / `get(slot)` /
  `textureFor(slot)` / `applyTattoo(slot, side)` / `applyShirt(slot, side)` /
  `setShowSurface(show, surface, slot)`.

## 6. Known gaps (follow-up, not hidden)

- **Wall textures have no mesh yet.** The web engine's arenas are open
  (no wall geometry), so `wall.png` is registered + selectable but not
  rendered — it lands with the arenas workstream's `*_2K` arena builds,
  which have wall surfaces.
- **Floor/wall for the other 11 shows** — generated on demand with the
  same generator (`gen_textures.py`, `FLAGSHIPS` set); not shipped in v1
  to keep the PR small.
- **Tattoo/shirt application onto bodies.** The choice is stored on the
  fighter profile (`MATCH_SETUP.tattooDecal` / `shirtDecal`) and is
  selectable in the Image Manager, but the procedural bodies paint
  tattoos as vertex colours, not textures — applying the decal image
  onto GLB bodies is follow-up work for the CAW/model lane.
- **`_2K` preset keys.** The arenas sibling is building `BUC_2K`…
  `SHINOBI_2K` + `THE_PIT_2K` presets; when those land, the same images
  apply via `setShowSurface` (or the presets inherit the base show's
  image fields — the arenas lane's call).
