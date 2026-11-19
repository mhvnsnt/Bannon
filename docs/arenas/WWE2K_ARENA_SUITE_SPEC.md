# WWE 2K arena + ring creation suite — spec

What the 2K arena/ring creation suite actually consists of: every piece, the
file format each piece lives in, and the data tables the suite needs. Written
2026-11-19 by Lane G (arena suite) from the 2K19 extraction already in
`mhvnsnt/western-heart`, the in-repo PAC/YOBJ format docs, and public modding
knowledge. Nothing here was read out of a 2K25/2K26 install — those files are
Steam-gated (see `ARENA_SUITE_GAP_MAP.md`).

Plain language first, file paths second. Every claim carries an evidence
label: **FETCH-VERIFIED** (bytes fetched or `git ls-tree` answered in this
run), **SEARCH-VERIFIED** (page text seen), **UNVERIFIED** (not confirmed —
do not build on it without checking).

## 0. The suite in one paragraph

In the 2K games, Create-an-Arena (CAA) is one of the twelve creators in the
Creations hub (Options → Creations → Arena, then pick a custom template).
There is no separate "Create-a-Ring" editor — the ring is a section inside
Create-an-Arena. You start from a template arena, then work through nine
categories: Venue, Crowd, Movie, Arena Lighting, Arena Props, Stage, Ring,
Ring Side, and the ribbon/signage pieces that hang off the stage and ring.
Every surface takes a custom image at a fixed canvas size, every LED surface
takes a movie or a custom still, and the finished arena saves into your save
file (not the install) and can be shared through Community Creations.

## 1. The nine categories and every piece in them

### 1.1 Venue — the building shell

- About 10 fixed venue shells of different size and capacity (2K24).
  [SEARCH-VERIFIED: dgpWEB 2K24 review]
- The shell sets the room: floor size, ceiling height, indoor/outdoor,
  crowd-bowl shape. Bannon's equivalent is `FBannonVenueSlot` (12 size
  classes: Club, Backyard, Warehouse, Hall, Gym, Dojo, Arena, Stadium,
  Cage, Cathedral, Neon, Outdoor, Void).
- 2K19 file: one `arstadium#####.pac` per shell in `pac/arena/stadium/`
  (e.g. `arstadium00018.pac` = large open-air arena,
  `arstadium00013.pac` = small open-air arena).
  [SEARCH-VERIFIED: SmackTalks ad-replacement tutorial]
- Each stadium pac carries 6 advertisement slots, 512x512 each, inside a
  `03E8` folder (the packed form is `03E8.oodl`).
  [SEARCH-VERIFIED: SmackTalks]

### 1.2 Crowd — the audience

- Audience look (density, seating tiers), chair back and chair seat images,
  and crowd-side weapons (items fans can hand over the rail).
  [SEARCH-VERIFIED: dgpWEB 2K24 review]
- Crowd textures are "very unique and unlike any other in-game texture" —
  each texture carries mips plus a series of "frames", which are colour
  swaps of the same texture (one crowd texture, many shirt colours).
  [SEARCH-VERIFIED: markum arena-modding notes]
- Bannon's equivalent is `FBannonCrowdSlot` (density, tiers, first-row
  distance, shirt palette, sign/phone-light frequency, chair back/seat
  images, crowd weapons, standing room).

### 1.3 Movie — video on every surface

- Per-surface video: the titantron is separate from the stage (wall / mini /
  header screens each take their own movie).
  [SEARCH-VERIFIED: r/WWEGames CAA report, 2K24, via
  `docs/arenas/ARENA_CREATOR_DESIGN.md` — reddit.com could not be
  re-fetched in this run, blocked by policy]
- Entrance movies also play on the apron, ring posts, barricades, banner and
  ramp (the entrance editor's movie list covers Titantron, banner, stage,
  ramp, apron, ring post, barricade, extra displays).
  [SEARCH-VERIFIED: 2K25 manual via the in-repo teardown report
  `research_notes/wwe2k-moveset-ui-teardown-2026-11-18/report.md`]
- Format: Bink Video `.bk2`. 2K19 titantrons live in
  `movies/titantron/` as `ent_xxxx_0_0_Y.bk2`, where `xxxx` is the
  wrestler id and `Y` is the screen shape: `0` = long format (Raw arena),
  `1` = long format (SmackDown / current PPV arenas), `2` = square 4:3
  (classic arenas).
  [SEARCH-VERIFIED: SmackTalks assetconv tutorial]
- Which tron a wrestler gets is assigned by `pac/audio/assetconv_p30.pac`.
  [SEARCH-VERIFIED: SmackTalks assetconv tutorial]

### 1.4 Arena Lighting — ceiling, ring, stage + the look

- Three light groups: Ceiling (crowd side), Ring (around the ring), Stage
  (entrance side). Plus Visual Condition: Hue, Fog, Contrast, Saturation.
  A match-vs-construction lighting toggle switches between the show look
  and a flat work light while you build.
  [SEARCH-VERIFIED: dgpWEB 2K24 review; r/WWEGames CAA report via the
  design doc]
- 2K25 patch 1.07 fixed the lighting rig being hidden by venue-feature
  preferences, and the revert dialog not appearing when cancelling out of
  Arena Lighting.
  [FETCH-VERIFIED: 2K Support patch notes 1.07]
- Bannon's equivalent is `FBannonLightingSlot` (Ceiling / Ring / Stage /
  Rim groups, truss, hue/fog/contrast/saturation, mobile dynamic-light
  budget) plus Lane A's `ABannonArenaLightingRig` (per-arena light list,
  pyro cue points, per-post LED colours, mobile tier culling).

### 1.5 Arena Props — placeable objects

- Its own menu. 128 prop points, placeable anywhere except the ramp, the
  ring, and most of ringside.
  [SEARCH-VERIFIED: r/WWEGames CAA report, 2K24, via the design doc]
- Bannon's equivalent is `FBannonPropPlacement` (`props[]`, max 128, mesh
  or repo GLB source, physics flag for hazards). Bannon already has
  placeable props in-repo: the KayKit arena-props set
  (`assets/models/arena_props/`, 23 GLBs + manifest) and the MDickie
  world props.
- 2K19 prop files live in `pac/prop/` (numbered `.pac` files, e.g.
  `6387.pac`).
  [SEARCH-VERIFIED: SmackTalks arena-conversion thread]

### 1.6 Stage — template, construction, move part, LED options

- **Template:** a preset stage (the whole entrance set in one pick).
- **Construction:** header → walls, stage panels, titantron, mini-trons —
  each piece placed and dressed.
- **Move Part:** move a placed piece (2K24 lets you move the giant screen
  anywhere, including above the ring and above the audience seats).
  [SEARCH-VERIFIED: dgpWEB 2K24 review]
- **LED Display Options:** per screen — movie / always custom / entrance
  custom / off.
  [SEARCH-VERIFIED: dgpWEB 2K24 review]
- **Customize:** up/down settings, A (upper) / B (lower) settings.
  [SEARCH-VERIFIED: dgpWEB 2K24 review]
- 2K19 files: entrance sets and stages are `arentrance#####.pac` files in
  `pac/arena/entrance/` (e.g. `arentrance00021.pac`). The in-game CAA
  stage parts live in further subfolders: `trons`, `minitrons`, `walls`,
  `headers`, `floors`, `misc objects`.
  [SEARCH-VERIFIED: markum arena-modding notes; SmackTalks]
- 2K Support documents that titantron and mini-tron placement is fiddly
  (placement thread, linked in the design doc).
- Bannon's equivalent is `FBannonStageSlot` (deck size, distance from
  ring, header, walls[], panels[], entrance portal) +
  `FBannonTronSlot` + `FBannonMiniTronSlot` (including the centre-hung
  4-face tron).

### 1.7 Ring — posts, ropes, pads, mat, aprons, LED apron, steps

- **Ring posts:** inner LED posts editable per post since 2K25 patch
  1.07 ("inner LED ringposts could not be individually customized" —
  fixed). [FETCH-VERIFIED: 2K Support patch notes 1.07]
- **Aprons:** labelled Camera/Crowd and Stage/Announce — each side takes
  its own image. The apron files carry two separate textures for the
  perpendicular sides of the ring; the apron *object* (mesh) is shared
  between every apron in the game — the numbered apron pacs hold textures
  only. Aprons live in the `apron` subfolder.
  [SEARCH-VERIFIED: markum arena-modding notes; design doc]
- **Mat:** the ring canvas + centre logo.
- **Steel steps:** the ringside steps.
- **Ropes:** by side (Ringside / Cameraside / Announceside / Crowdside)
  and by tier (top / middle / bottom) — each side × tier takes its own
  colour. Rope/ringpost/turnbuckle pacs carry extra textures so
  individual posts, ropes and pads can be different colours.
  [SEARCH-VERIFIED: markum arena-modding notes; design doc]
- **Turnbuckle pads:** by tier.
- **LED apron:** the apron as a video screen.
- **Known gap in 2K (no rope type):** there is no rope type (cable vs
  rope), rope thickness, tension, or turnbuckle pad style in 2K's
  creator. Bannon's schema adds `ropeType`, `ropeDiameterCm` and
  `bSingleCornerPad` to cover it (canon needs steel cable for The Pit).
  [SEARCH-VERIFIED: r/WWEGames request thread via the design doc]
- 2K19 files: ring parts are numbered pacs under `pac/arena/` — ropes,
  ringposts, ringmats, fences, commentary seats, steps, turnbuckles.
  The exact subfolder name for each ring-part type is **UNVERIFIED**
  (the modding notes list the part types, not their folder names — the
  download lane must list `pac/arena/` and record the real names).
  Unlike most arena assets (shared objects, per-asset textures), the
  barricade pacs DO contain their own object files.
  [SEARCH-VERIFIED (part types + barricade exception): markum notes]
- Bannon's equivalent is `FBannonRingSlot` (shape 4/6-sided/octagon/none,
  all cm sizes, rope type, colours by side and by tier, aprons per side,
  LED apron, steps, fence height).

### 1.8 Ring Side — tables, barricades, fence, floor, layout

- **Announce table:** 1 or 2 tables; cover and base separately
  customizable (2K25 1.07 fixed covers/bases not being individually
  customizable). 2K26 adds modern announce-table styles and a built-in
  library of past-event announce-table tops.
  [FETCH-VERIFIED (1.07); SEARCH-VERIFIED (2K26 Ringside Report +
  r/WWEGames 2K26 breakdown via the design doc)]
- **Barricade:** style, images, colour. Images on the barricade corners
  (movable left/right since 2K25 1.07). LED barricades added in 2K26.
  Barricades climbable since 2K25; 2K26 adds fighting on top of the
  barricade (strikes + grapples, barricade dives).
  [FETCH-VERIFIED (1.07); SEARCH-VERIFIED (2K26 Ringside Report)]
- **Fence:** crowd-side fence behind the barricade.
- **Floor mat:** colour / image / pattern.
- **Ringside layout:** three presets — announce table + timekeeper,
  square without timekeeper, square with timekeeper.
  [SEARCH-VERIFIED: design doc]
- **Venue features:** extra venue dressing toggleable from any screen
  (added in 2K25 1.07; venue features turn off while in the ring menu
  so they don't block the mat, then return).
  [FETCH-VERIFIED: 2K Support patch notes 1.07]
- 2K19 files: barricades in the `barricade` subfolder (numbered pacs
  contain the object files). Retro barricades (e.g. steel) used in a
  modern arena misalign at the corners — corners are per-arena geometry,
  fixed by modelling custom corner pacs.
  [SEARCH-VERIFIED: markum arena-modding notes]
- Bannon's equivalent is `FBannonRingsideSlot` (barricade style incl.
  LED, distance/height/corner radius/segment length, breakable corners,
  LED, floor mat, layout, announce tables + covers, fence).

### 1.9 Ribbons / signage

- Ribbon boards and guardrails take entrance video in Create-an-Entrance.
  [SEARCH-VERIFIED: Sports Gamers Online 2K23; Sportskeeda entrance
  guide, via the design doc]
- Bannon's equivalent is `FBannonSignageSlot` (ribbon boards, banners,
  apron skirt text).

## 2. Image canvas sizes (what every custom image must be)

From the 2K23 community size list (r/WWEGames, via the design doc —
reddit.com could not be re-fetched in this run):

| Surface | Canvas |
|---|---|
| Titantron, mini-tron, wall, stage panel | 1024x512 |
| Header, apron / LED apron, announce table | 1024x256 |
| Electronic billboard, stage other, ribbon | 1024x128 |
| Arena advertisement (in-stadium ad boards) | 512x512 (6 per arena) |

Bannon's `FBannonArenaImage.NativeResolution` already carries these
sizes per surface. The mat logo in Bannon's JSONs uses 1024x1024
(Bannon's own choice — no 2K source states a mat canvas size;
**UNVERIFIED** as a 2K value).

## 3. File formats (what each piece is on disk)

### 3.1 2K19 era — loose `.pac` files

The whole 2K19 install is a loose `pac/` tree. Arena pieces live in
`pac/arena/` (subfolders below) plus the config pacs.

| Path (2K19 install) | Contents |
|---|---|
| `pac/arena/entrance/arentrance#####.pac` | Entrance sets / stages (objects + textures) |
| `pac/arena/stadium/arstadium#####.pac` | Venue shells (incl. 6 ad slots, 512x512, in `03E8`) |
| `pac/arena/barricade/*.pac` | Barricades (numbered pacs contain the objects) |
| `pac/arena/apron/*.pac` | Apron textures (2 per file, perpendicular sides; object shared) |
| `pac/arena/trons/` , `minitrons/` , `walls/` , `headers/` , `floors/` , `misc objects/` | In-game CAA stage parts |
| `pac/arena/` (ring parts) | Ropes, ringposts, ringmats, fences, commentary seats, steps, turnbuckles — exact subfolder names **UNVERIFIED** |
| `pac/prop/*.pac` | Props (incl. arena props) |
| `pac/audio/assetconv_p30.pac` | Titantron assignment table |
| `pac/root/createmode.pac` , `createmode_p20.pac` | Create-mode strings + hex codes |
| `movies/titantron/ent_xxxx_0_0_Y.bk2` | Titantron videos (Bink) |
| `misc01_start.pac` , `misc04_arena.pac` | Arena assignment/config — the "misc file" modders edit to assign parts to arenas (misc01: hex region "STG" to "COS"; misc04: values editable in WrestleMINUS) |

[SEARCH-VERIFIED: markum notes + SmackTalks threads, except where marked
UNVERIFIED.]

Inside a `.pac`, the container family is documented in
`tools/wwe/docs/PAC-FORMAT.md` (western-heart, verified against real 2K19
PACs by the PAC toolchain lane): **HSPC** (2K17+ primary),
**SHDC** (secondary), **EPK8** (2K15/16), **EPAC**, **PACH**, plus
**YANMPack** animation containers. Compression wrappers: **ZLIB**,
**BPE** (Yukes BPE), **OODL** (Oodle Kraken). The in-repo unpacker is
`tools/wwe/pac_unpack.py` — it already unpacks arena pacs the same way
it unpacks character and motion pacs (same containers; the arena
contents are YOBJ + DDS + `.bin`, not YANM).

### 3.2 Models — YOBJ

Arena geometry is YOBJ (`JBOY` magic, big-endian), the same format as
character models: documented in `tools/wwe/docs/YOBJ-YANM.md`
(western-heart). Units are centimetres. Textures for an arena pac sit
in the `0E38` texture archive inside the pac; YOBJ files are typically
numbered first in the PACH/SDHC. [SEARCH-VERIFIED: markum notes]
The in-repo converter is `tools/wwe/yobj_to_gltf.py` (YOBJ → glTF;
v1 limits: joint rotations unknown, no textures embedded, morph-target
normals not emitted — arena YOBJs are static, so the skinning limits
do not apply to them).

Arena slots are hard-coded: modded arenas must replace an existing
in-game arena slot. But NOT all arena assets must be overwritten —
new assets with custom asset numbers can be created and assigned to
arenas through the misc file. [SEARCH-VERIFIED: markum notes]

### 3.3 Textures — DDS

Arena textures are DDS. The community's render-swap tutorial notes
BC7 (DXGI) textures. Which DDS variant each arena surface uses
(DXT1 / DXT5 / BC7) is **UNVERIFIED** per surface — the download lane
must record the real DDS headers from the extracted files. DDS ↔ PNG
conversion is part of Aurora Forge (2K26) and the CCT/CakeTools
workflows.

### 3.4 Video — Bink `.bk2`

Titantrons and cutscenes are Bink `.bk2` (Bink Video SDK detected on
SteamDB for 2K22/2K25/2K26). Bannon does not need the `.bk2` codec to
use the suite — the movies are referenced by id, and Bannon's own
videos come from the Video Creator. The `.bk2` files are a reference
for length/format only.

### 3.5 2K25/2K26 era — `.cak` archives

2K25 and 2K26 ship no loose `.pac` tree. All game data lives in 15
`.cak` archives (`bakedfile00/01/02/03/50/51/52/56/57/60/61/62/80/90/
100.cak`, 82.04 GiB in 2K25) plus 93 `.pck` Wwise audio banks
(19.92 GiB — excluded from any pull). The inner layout of the CAKs
is **UNVERIFIED** for arena paths: the 2K20/2K22-era knowledge is that
`bakedfile00.cak` holds `Characters/charactermapping.jsfb` and
per-character folders spread across the baked files. The arena-side
inner paths (whether the old `pac/arena/` tree survives inside the
CAKs, and in which baked file) must be listed at extraction time with
the CAK browser — do not guess them.
[SEARCH-VERIFIED: SteamDB figures via the in-repo creation-suite
targets doc; CAK inner layout UNVERIFIED.]

The game still reads loose `.pac` overrides via the `_mods` folder
(CakeTools/CakeHook injection path), which confirms the inner format
remains `.pac`-family. Custom arenas in 2K25 modding are installed by
numeric slot id through the Tribute installer (example ids 608/609/611
seen in a 2K25 arena-mod listing — single source, treat as an example
not a table). [SEARCH-VERIFIED]

### 3.6 Where created arenas live — the save, not the install

A player's created arena is stored in the save file (Steam userdata
folder), not in the game install. On PS3-era 2K14 the created-arena
save files were `CAA.00`–`CAA.49` + `CAA.HED` + `CAA.LST`
(`CAAHED.DAT` when decompressed). The PC 2K25/2K26 save layout for
created arenas is **UNVERIFIED** — the download lane should capture
the userdata save layout alongside the install, because the save is
where the finished CAA data tables (part picks + colours + placements)
actually live. [SEARCH-VERIFIED (2K14 layout); UNVERIFIED (2K25/26)]

## 4. Data tables the suite needs

These are the tables a working arena/ring creation suite reads. Bannon
already has the UE side of most of them (the `FBannonArenaSpec` slots);
the 2K-side rows are what the Steam downloads must fill.

| # | Table | What it holds | Bannon home | 2K source |
|---|---|---|---|---|
| 1 | Venue shells | Shell id, size class, capacity, floor/ceiling, indoor/outdoor | `FBannonVenueSlot` + `unreal/Content/Data/Arenas/venues/*.json` (6 shells) | `arstadium#####.pac` / CAK inner (UNVERIFIED) |
| 2 | Stage templates | Template id, deck size, header/wall/panel part lists | `FBannonStageSlot.TemplateId` | `arentrance#####.pac` / CAK inner (UNVERIFIED) |
| 3 | Tron parts | Screen sizes, frame parts, LED modes | `FBannonTronSlot` + `FBannonMiniTronSlot` | `trons/` + `minitrons/` pacs |
| 4 | Ring parts | Posts, ropes (side × tier), pads (tier), mat, aprons (side), LED apron, steps — part id, mesh, texture set, colour slots | `FBannonRingSlot` | `pac/arena/` ring pacs (subfolders UNVERIFIED) |
| 5 | Ringside parts | Barricade styles, floor mats, announce tables + covers, fence, layouts | `FBannonRingsideSlot` | `barricade/` pacs + table pacs (UNVERIFIED) |
| 6 | Lighting presets | Ceiling/Ring/Stage groups (colour, intensity, count, height, cone, moving, shadows) + Visual Condition | `FBannonLightingSlot` + Lane A `FArenaLight` list | `misc04_arena.pac` values (UNVERIFIED layout) |
| 7 | Crowd configs | Density, tiers, palette, chair images, weapons, standing | `FBannonCrowdSlot` | Crowd textures in arena pacs (`0E38`) |
| 8 | Prop catalog | Prop id, mesh, physics flag, placement rules (not on ramp/ring/most of ringside) | `FBannonPropPlacement` (max 128) | `pac/prop/` |
| 9 | Movie assignments | Screen → movie id (tron/banner/stage/ramp/apron/post/barricade) | `FBannonArenaPart.Movie` + `Led` mode | `assetconv_p30.pac` + `movies/titantron/*.bk2` |
| 10 | Arena assignment | Arena slot id → stage/tron/ring/barricade part ids | `misc` equivalent: `ArenaId` + spec JSON | `misc01_start.pac` + `misc04_arena.pac` |
| 11 | Image canvases | Surface → canvas size (see §2) | `FBannonArenaImage.NativeResolution` | Community size list |
| 12 | Reskin map | WWE arena slot → Bannon arena target + palette/logo/name/trim swaps | `src/data/arena_reskin.ts` (`WWE_ARENA_SLOTS`, `BANNON_ARENA_TARGETS`) | Owner call (Mars) — the current WWE→Bannon pairs are explicitly UNCONFIRMED in `docs/ARENA_MAP_WWE.md` |

The machine-readable form of tables 1–10 for the 2K side is
`unreal/Content/Bannon/Data/DT_BannonArenaParts_2K.json` (this lane,
push 2) — one row per known part slot, in the same shape as Lane A's
`DT_BannonCreationParts_2K19.json`. Rows whose source path is known
from modding docs carry it; rows whose path is not yet confirmed carry
`DecodeStatus: "Cataloged"` and no invented path.

## 5. What 2K26 adds over 2K25 (creation-suite deltas that touch arenas)

- LED barricades in Create-an-Arena.
- Expanded customisation for ring aprons and announce tables; modern
  announce-table styles; new WWE-themed show and PLE textures.
- Built-in library of past-event apron graphics and announce-table tops.
- CAW slots doubled to 200; Create-an-Image slots doubled to 2,000
  (matters for arenas because arena images draw from the same pool).
- Advanced timeline for all entrance motions (champion, double champion,
  MITB, default) — touches the tron/stage movie side.
- Barricade combat: fighting on top of the barricade (strikes + grapples),
  expanded crowd combat to more match types.
[SEARCH-VERIFIED: 2K newsroom Ringside Report (Feb 17, 2026); MKAU
Gaming 2K26 review; SmackDown Hotel 2K26 page; r/WWEGames 2K26
breakdown via the design doc]

## 6. Sources

Evidence labels are per-claim in the text above. Full list:

- dgpWEB 2K24 arena-creator review (Japanese; categories, placement
  freedom): https://www.dgpweb.com/wwe2k24_area/ — FETCH-VERIFIED
  (page text read 2026-11-19)
- 2K Support, WWE 2K25 Patch Notes 1.07 (per-post LED, table cover/base,
  barricade-corner images, venue-features toggle):
  https://support.wwe2k.com/hc/en-us/articles/40180865309203-WWE-2K25-Patch-Notes-1-07
  — FETCH-VERIFIED (page text read 2026-11-19)
- 2K newsroom, 2K26 Universe + Community Creations Ringside Report
  (Feb 17, 2026): https://newsroom-anz.2k.com/news/players-creativity-takes-center-stage-as-wwer-2k26-universe-and-community-creations-details-revealed-in-ringside-report-narrated-by-bayley
  — SEARCH-VERIFIED
- SmackDown Hotel, WWE 2K26 page: https://www.thesmackdownhotel.com/games/wwe-2k26
  — SEARCH-VERIFIED
- MKAU Gaming, WWE 2K26 PS5 review: https://www.mkaugaming.com/all-review-list/wwe-2k26-playstation-5-review/
  — SEARCH-VERIFIED
- markum arena-modding notes (pac/arena layout, 0E38 texture archive,
  shared objects, misc file): https://markum.weebly.com/wwe-3d-render-fan.html
  — FETCH-VERIFIED (page text read 2026-11-19)
- SmackTalks, "Get The F Back In 2K19!" full arena conversion mod
  (misc01/misc04, arentrance00021.pac, pac/prop):
  https://smacktalks.org/forums/topic/70699-triple-h-00stone-cold-99jerry-lawler-updatethe-undertakerv2ken-shamrockkane-98the-rock-03-98v2-get-the-f-back-in-2k19-full-arena-conversion-mod1998-2003-preview-pics-on-pages-4-6golden-era-conversion-modwwf-championship-belts/
  — SEARCH-VERIFIED
- SmackTalks, "How to change/replace advertisements in Arenas"
  (arstadium00018/00013.pac, 03E8, 512x512):
  https://smacktalks.org/forums/topic/72727-how-to-changereplace-advertisements-in-arenas/
  — SEARCH-VERIFIED
- SmackTalks, assetconv.pac titantron tutorial (assetconv_p30.pac,
  movies/titantron/ent_xxxx_0_0_Y.bk2) — SEARCH-VERIFIED via search
  results (leaderboard excerpts); direct thread URL not captured in
  this run
- r/WWEGames CAA report (2K24), CAA sizes (2K23), 2K26 CAA breakdown,
  CAA improvements request — cited via
  `docs/arenas/ARENA_CREATOR_DESIGN.md` (PR #102); reddit.com could
  not be re-fetched in this run (blocked by policy)
- Operation Sports, "How To Download Mods In WWE 2K26" (Pro Wrestling
  Mods, Tribute/CakeView paywalls — March 2026, pre-dates the free
  Aurora Forge extractor): https://www.operationsports.com/how-to-download-mods-in-wwe-2k26/
  — SEARCH-VERIFIED
- SteamDB, WWE 2K26 depot 3717071 (142.03 GiB, build 25975975):
  https://steamdb.info/depot/3717071/ — SEARCH-VERIFIED
- In-repo: `docs/arenas/ARENA_CREATOR_DESIGN.md` + `ARENA_CATALOG.md`
  (PR #102); `unreal/Source/BannonEngine/Public/Arena/BannonArenaDefinition.h`;
  western-heart `tools/wwe/docs/PAC-FORMAT.md` + `YOBJ-YANM.md`
  (PR #1763); western-heart
  `docs/research/WWE2K-CREATION-SUITE-TARGETS-2026-10-23.md` (2K25
  SteamDB layout); western-heart
  `docs/research/WWE2K22-CREATION-SUITE-2026-10-23.md` (pac/ch,
  CakeHook, Genesis); `research_notes/wwe2k-moveset-ui-teardown-2026-11-18/report.md`
  (12-creator hub, 2K25 manual) — FETCH-VERIFIED (read in this run)
- Aurora Forge v1.7.5 (free CAK Foundry; get it from auroraforge.live —
  the GitHub repo
  `davegranlet/AuroraForge_WWE_PC-Game_Modding_Tool` 404s as of
  2026-11-19): — SEARCH-VERIFIED via Patreon announcement
  (https://www.patreon.com/dgranletmwo/posts/aurora-cak-v1-7-168370678);
  SHA-256 `9616EFF638E195763CE6260DA5416F6902BC58684C7F3A0D789381F2B65F3748`
  as published there (re-verify from the site at download time)
