# WMXIX arenas — reference staging (point clouds, NOT playable stages)

**Bannon locations:** `assets/stages/wmxix/obj/` (40 OBJs),
`assets/stages/wmxix/textures/` (1,167 PNGs, 19 per-arena dirs),
`assets/stages/wmxix/TEX-MANIFEST.txt`, `assets/stages/wmxix/ARENA-MAP.md`.
Landed 2026-11-19 by the wrestling full-pull wiring lane.

**BLOCKED ON FACES — do not wire as stages.** All 40 OBJs are point
clouds (324,425 verts, 0 faces, verified). Bannon's arena creator
(`src/components/ArenaCustomizer.tsx`) and reskin pipeline
(`src/data/arena_reskin.ts`) need meshes; a point cloud is neither.
Unblockers, in order: (a) finish the face-index extraction (one 20-byte
record pattern cracked; more block variants needed); (b) Blender Poisson
reconstruction. Either is a separate lane. `ring.obj` (809 verts, 14
textures incl. the verified apron banner) is the smallest, highest-value
first facing target.

**Mapping needs Mars's call (two unconfirmed steps):**
`docs/ARENA_MAP_WWE.md` is explicit that every Bannon-arena ↔ WWE-arena
row is unconfirmed, and the XIX side is itself only "likely" (00 ≈ RAW,
01 ≈ SmackDown, 02 ≈ WrestleMania XIX per the WH doc). Do not wire
`00.obj` → Fire etc. as fact. When faces exist, present the mapping to
Mars with both uncertainty layers named.

**Textures carry WWE branding** (e.g. the WWF.com apron banner) — Bannon's
reskin pipeline strips WWE logos before anything ships; that step still
has to run on these.

---


**Headline: all 40 arena OBJs are POINT CLOUDS — vertices only, zero faces
(324,425 verts total, verified this lane).** They cannot drop into Bannon's
arena creator as renderable meshes until faces exist — either by finishing
the face-index extraction (one 20-byte record pattern is cracked, covering
one material group; 249 validated triangles in bg/00) or by Blender Poisson
reconstruction on the point clouds. See `arenas/ARENA-FORMAT.md` in
western-heart. The textures below are decoded and staged, but with no faces
there is nothing to texture yet.

## What the names mean — and what they don't

- The identities in the table below come from
  `teardown/wmxix/ARENA-UNIVERSE-MAP.md` and
  `teardown/wwe-wrestlemania-xix/REVENGE-MODE-ARENAS.md`. Where the docs say
  "Likely Identity", this map says **likely** too — those are the docs'
  guesses, not measured facts. **No arena number is proven to be a specific
  WWE show.** The DOL string table contains stage names (CONSTRUCTION SITE,
  SHOPPING MALL, PARKING LOT, WAREHOUSE, WRESTLEMANIA XIX) but no mapping
  from those names to arena numbers exists in the repo.
- Bannon's own mapping (`docs/ARENA_MAP_WWE.md`) is explicit that every
  Bannon-arena ↔ WWE-arena row is **unconfirmed — needs Mars's call**. So
  the XIX arenas reach Bannon in two unconfirmed steps: (1) which WWE show
  is `00`/`01`/`02`, (2) which Bannon arena that show feeds. Do not present
  either step as decided.
- The WH canon targets (Helix Palace etc.) in `ARENA-UNIVERSE-MAP.md` are
  Western Heart's Eastern Mind stages, not Bannon's. They are not repeated
  here except where they clarify what a piece is.

## Main show arenas (`bg/00`, `bg/01`, `bg/02`)

| OBJ | Verts | Textures | What the repo establishes |
|---|---|---|---|
| `00.obj` | 16,831 | 75 PNGs (`textures/00/`) | Primary weekly show arena. Doc's likely identity: RAW. Full enclosed arena bowl — point-cloud render verified by eye (bg/00 = full arena bowl). Has `.ent` (entrance), `.gt`, `.light`, `.scr` variants on disc (not extracted as OBJs). |
| `01.obj` | 13,792 | NONE (`bg/01.tex` absent on disc) | Secondary weekly show arena. Doc's likely identity: SmackDown. No textures — shares the 00/02 set or untextured. |
| `02.obj` | 10,995 | 54 PNGs (`textures/02/`) | PPV main arena. Doc's likely identity: WrestleMania XIX. |

## Ring + arena structure

| OBJ | Verts | Textures | What the repo establishes |
|---|---|---|---|
| `ring.obj` | 809 | 14 PNGs (`textures/ring/`) | The wrestling ring (posts/ropes) — point-cloud render verified by eye. One texture eye-verified: `ring/ar_a3.png` = WWF.com ring-apron banner. The single most Bannon-ready piece (small, iconic, textured) once it has faces. |
| `kaijo_x8.obj` | 14,170 | 55 PNGs (`textures/kaijo_x8/`) | Arena structure (`kaijo` = venue). Point-cloud render verified by eye. WH stages.json leaves it unassigned pending geometry review. |

## Backstage / Revenge Mode areas (`bg/bs/`, `N_M` = location_variant)

These are the out-of-ring fighting environments — the template for Bannon's
backstage brawl areas. Each has a base mesh + an `_ad2` detail/LOD variant
(the `_ad2` files share the base textures). Exact location identities
(construction site vs parking lot vs mall) are **open teardown work** — the
letter/number-to-location mapping was never established.

| OBJ | Verts | Textures | Notes |
|---|---|---|---|
| `0_0.obj` / `0_0_ad2.obj` | 21,763 / 1,803 | 63 PNGs | Backstage set 0, variant 0 |
| `0_1.obj` / `0_1_ad2.obj` | 15,733 / 288 | 66 PNGs | Backstage set 0, variant 1 |
| `0_2.obj` / `0_2_ad2.obj` | 25,838 / 1,905 | 73 PNGs | Backstage set 0, variant 2 — largest single OBJ |
| `0_3.obj` / `0_3_ad2.obj` | 18,122 / 420 | 69 PNGs | Backstage set 0, variant 3 |
| `1_0.obj` / `1_0_ad2.obj` | 13,729 / 1,506 | 63 PNGs | Backstage set 1, variant 0 |
| `1_1.obj` / `1_1_ad2.obj` | 17,882 / 4,858 | 76 PNGs | Backstage set 1, variant 1 |
| `1_2.obj` / `1_2_ad2.obj` | 14,406 / 4,566 | 76 PNGs | Backstage set 1, variant 2 |
| `1_3.obj` / `1_3_ad2.obj` | 15,129 / 4,566 | 76 PNGs | Backstage set 1, variant 3 |
| `1_4.obj` / `1_4_ad2.obj` | 15,769 / 4,858 | 76 PNGs | Backstage set 1, variant 4 |
| `2_0.obj` / `2_0_ad.obj` / `2_0_ad2.obj` | 22,184 / 136 / 2,150 | 109 PNGs | Backstage set 2, variant 0 (+ tiny `_ad` piece) |
| `2_1.obj` / `2_1_ad2.obj` | 22,306 / 3,350 | 110 PNGs | Backstage set 2, variant 1 |
| `2_2.obj` / `2_2_ad2.obj` | 17,035 / 2,901 | 98 PNGs | Backstage set 2, variant 2 |
| `5_0.obj` | 2,869 | 2 PNGs | Backstage set 5, variant 0 — small; WH leaves unassigned pending review |
| `5_1.obj` | 2,751 | 8 PNGs | Backstage set 5, variant 1 — small; WH leaves unassigned pending review |

## Small pieces

| OBJ | Verts | Textures | What it is (per repo docs) |
|---|---|---|---|
| `f01.obj` | 2,042 | 4 PNGs | Miscellaneous arena piece (`bg/f0` family) |
| `eff_x8.obj` | 1,742 | none | Effects piece (untextured) |
| `s2_ad2.obj` | 4,939 | none | Detail/LOD variant (base `s2` not in the extract set) |
| `gt_x8.obj` | 108 | none | Ground/terrain piece (untextured) |
| `add_x8.obj` | 50 | none | Additional detail piece (untextured) |
| `scr_x8.obj` | 68 | none | Screen overlay piece (untextured) |
| `scr_wm.obj` | 26 | none | WrestleMania screen piece (untextured) |
| `post.obj` | 30 | none | Post piece (untextured) |
| `2_0_ad.obj` | 136 | none | Small add-on for backstage set 2_0 (see above) |

## NOT extracted — do not expect these

- **Steel cage (`bg/cage/cage.pac`) and Hell in a Cell (`bg/cage/hell.pac`)**:
  `.pac` package format never decoded; no OBJ exists. (WH stages.json lists
  both as NOT EXTRACTED.)
- **35 Revenge Mode environment packages** (`bg/A0`–`A4`, `C0`–`C2`,
  `F1`–`F6`, `H3`–`H9`, `P0`–`P3`, `S0`–`S5`, `T0`–`T3`, ~1.1 MB each):
  `.pac` packages, never decoded; no OBJs exist. The `bs/` sets above are
  the only extracted out-of-ring geometry.
- **Props / weapons / placards** (`bg/object/` 61, `bg/weapon/` 61,
  `bg/placard/` 51): mapped in the FST listing only; no geometry extracted.
- **3 zero-vertex files**: `c_mat.ymg`, `dummy_x8.ymg`, `mat.ymg` contain
  no vertices (material/dummy files) — correctly absent from the OBJ set.
  The 43-file filter matched 43 `.ymg` files; 40 have geometry.

## Texture notes

- 1,167 PNGs total, decoded from GameCube TPL inside `bg/*.tex` with
  `decode_tpl.py` (all 11 TPL formats + palettes). Validated against the
  artist's source `.tga` left on disc (mean abs diff 4.2/255).
- 19 of 43 arenas have same-basename `.tex` companions; the rest have none
  on disc (see `TEX-MANIFEST.txt`, staged alongside). `_ad2` LOD variants
  share their base arena's textures.
- Textures are staged per arena under `textures/<arena>/`, matching the
  repo layout. They carry WWE branding (e.g. the WWF.com apron banner) —
  Bannon's reskin pipeline (`src/data/arena_reskin.ts`) strips WWE logos
  before anything ships; that step still has to run on these.
