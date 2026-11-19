# WMXIX CAW parts + No Mercy mesh pool — creation-suite data

**Bannon locations:** `assets/creation/wmxix-caw-catalog.tsv` (XIX
catalog, 2,690 rows), `assets/creation/wmxix-caw-index.json` (XIX
by-category index), `assets/creation/nomercy-mesh-pool-index.json`
(No Mercy mesh-pool index, 3,570 entries). Landed 2026-11-19 by the
wrestling full-pull wiring lane.

## What the creation suite can use today

**The catalogs and the index — not the meshes.** Bannon's creation suite
(`src/components/wwe2k/BodyPartsScreen.tsx`, `UpperBodyScreen.tsx`,
`LowerBodyScreen.tsx`, `docs/CREATION_SUITE.md`) works with GLB models
and DNA payloads.

- **XIX CAW parts:** catalog only. The 1,200 part meshes + 1,470 textures
  are still on the ISO. What the catalog gives the suite today is the part
  taxonomy (10 categories × Man/Woman × styles) to mirror in the
  part browser, and the scope reference for a future ISO extraction lane.
- **No Mercy mesh pool:** the 2,700 OBJs live in
  `mhvnsnt/wwe-wrestler-models` under `no-mercy/models/` (unlabeled 2,431,
  body_parts 220, face 48, attire_parts 1) — they are NOT copied into
  Bannon. This index lets the suite browse the pool by file id, label,
  verts/faces, and category, and fetch a mesh from the source repo when a
  part is actually needed. 870 further entries (backstage/arena/stage/
  lobby/weapon) are indexed but their meshes are not in that repo tree.
  Most unlabeled entries have no label yet — part identification is open
  work; do not guess a part identity from a file id.

---

# WMXIX CAW parts — catalog only (the parts themselves are still on the ISO)

## Files

| File | What it is |
|---|---|
| `files.tsv` | Full per-file catalog: 2,690 rows (`path`, `size`, `bytes`, `type`). Copy of `teardown/wmxix/caw-parts/files.tsv`. |
| `CATALOG.md` | Human-readable summary: counts by extension, content signature, and top-level dir. Copy of `teardown/wmxix/caw-parts/CATALOG.md`. |
| `mat-legends-caw.json` | Western Heart's wiring index for the same catalog (by extension + by category). Copy of `customization/mat-legends-caw.json`. The by-category counts are the quickest way to see what the library holds. |

## What the library holds (from the catalog)

- **2,690 files, 54.3 MB total** (streamed from the ISO 2026-10-13).
  1,470 `.tex` part textures, 1,200 `.ymg` part meshes, 8 `.ycg`, plus
  artist working files (2 `.tga`, 2 `.psd`, 2 `.tpl`, 1 `.tm2`, 1 `.tpg`,
  1 `.txt`).
- **Layout:** `edit_data/MODEL/{Man,Woman}/{Category}/{style}_{variant}/{l0,r0}.ymg`
  — 10 categories: Elbow, Face, Gears, Gloves, Hair, Knee, Lower_Body,
  Shoes, Upper_Body, Wrist. Style counts (Man): Face 77, Hair 76, Gears
  140, Upper_Body 62, Lower_Body 25, Shoes 22, Gloves 12, Knee 6, Elbow 5,
  Wrist 4. Woman similar (Face 76, Hair 77, Lower_Body 23, Shoes 28).
  Textures live in `edit_data/TEX/64gara/` (1,469 files). `edit_data/COL/`
  holds 8 `.ycg` (2 × 2,356 B skeleton-size + 6 small palette/override
  files, content not decoded).
- **Formats:** part meshes are YOBJ (v00030001 ×754, v00040001 ×175,
  v00040002 ×32, v00040003 ×31, + small counts of other versions) — the
  same YOBJ family as the wrestler models. 202 files are DUMY placeholders
  (no geometry). Part textures are GameCube TPL / `.tex` — decodable with
  the proven `decode_tpl.py`.
- **One part was actually decoded:** the elbow CAW part
  (`objs/elbow_me0_000_l0.obj`, 148 verts, 113 tris) renders coherent —
  the rigid-part YOBJ decode is proven. The other 1,199 part meshes were
  cataloged, not extracted.

## What Bannon's creation suite can use today

**The catalog, not the parts.** Bannon's creation suite
(`src/components/wwe2k/BodyPartsScreen.tsx`, `UpperBodyScreen.tsx`,
`LowerBodyScreen.tsx`, `docs/CREATION_SUITE.md`) works with GLB models and
DNA payloads. The XIX CAW parts are YOBJ meshes on the ISO — they cannot
drop into the suite until they are extracted to OBJ/GLB. What the catalog
gives the suite today:

- A **part taxonomy** (10 categories × Man/Woman × styles) to mirror in
  the creation-suite part browser — the category structure is directly
  reusable.
- A **count/scope reference** for a future extraction lane (1,200 meshes
  + 1,470 textures is the size of the job).
- The **style-id scheme** (`m{C}0_{NNN}`, C = category letter) as the
  dictionary a created-wrestler save's part ids index into.

## Blocked

- **Part extraction needs the ISO.** The ISO (1.46 GB) is not on this VM
  and not on Mars's TeraBox — it lives in another agent's local working
  copy. The extraction path is proven (`extract_wrestlers.py` pattern +
  `decode_tpl.py`), but it cannot run here.
- **The created-wrestler SAVE layout is blocked** on a real Dolphin
  `.gci` memory-card dump (create a CAW with known values → export the
  save → diff against the part-id tables). Without it, field order,
  string encoding, and stats layout cannot be determined from the ISO
  alone. See `teardown/wwe-wrestlemania-xix/docs/CAW-EDIT-DATA-WMXIX.md`.
- **No part is wired into Bannon's suite by this lane.** The WH index
  (`mat-legends-caw.json`) is explicit that its own game consumer does not
  read the catalog yet either — part-level consumption is future creation
  suite work in both games.

---

# CAW edit_data catalog

**2690 files, 54.3 MB total** (streamed from ISO, 2026-10-13)

## By extension

| ext | count |
|---|---|
| .tex | 1470 |
| .ymg | 1200 |
| .ycg | 8 |
| .ymm | 3 |
| .tga | 2 |
| .psd | 2 |
| .tpl | 2 |
| .tm2 | 1 |
| .tpg | 1 |
| .txt | 1 |

## By content signature (first bytes)

| type | count |
|---|---|
| RAW (02000000) | 781 |
| YOBJ v00030001 | 754 |
| RAW (01000000) | 259 |
| DUMY placeholder | 202 |
| YOBJ v00040001 | 175 |
| RAW (04000000) | 105 |
| RAW (0e000000) | 92 |
| RAW (07000000) | 67 |
| RAW (06000000) | 50 |
| YOBJ v00040002 | 32 |
| YOBJ v00040003 | 31 |
| RAW (0a000000) | 26 |
| RAW (08000000) | 26 |
| RAW (03000000) | 20 |
| RAW (05000000) | 13 |
| RAW (26000000) | 12 |
| RAW (10000000) | 9 |
| YOBJ v00030002 | 3 |
| YOBJ v00000000 | 3 |
| RAW (09000000) | 3 |
| RAW (0c000000) | 3 |
| RAW (0000002a) | 2 |
| RAW (00000004) | 2 |
| RAW (00000006) | 2 |
| RAW (00000005) | 2 |
| YOBJ v00040004 | 2 |
| TGA image | 2 |
| PSD photoshop | 2 |
| TPL texture | 2 |
| RAW (0b000000) | 2 |
| YOBJ v00030000 | 1 |
| TM2 (PS2 TIM2) | 1 |
| RAW (00000002) | 1 |
| TXT-ish | 1 |
| RAW (0d000000) | 1 |
| RAW (1a000000) | 1 |

## By top-level dir

| dir | count |
|---|---|
| Man/ | 670 |
| Woman/ | 543 |
| Face/ | 351 |
| Upper_Body/ | 218 |
| Face_op/ | 208 |
| Gears/ | 149 |
| Lower_Body/ | 142 |
| Shoes/ | 84 |
| Hair/ | 70 |
| Wrist/ | 60 |
| Gloves/ | 50 |
| common/ | 50 |
| 64gara/ | 41 |
| Knee/ | 24 |
| Elbow/ | 22 |
| 000_0.ycg/ | 1 |
| 000_1.ycg/ | 1 |
| 000_2.ycg/ | 1 |
| 000_3.ycg/ | 1 |
| 001_0.ycg/ | 1 |
| 001_1.ycg/ | 1 |
| 001_2.ycg/ | 1 |
| 001_3.ycg/ | 1 |

## Notable finds

- `MODEL/Woman/Face/tq0_417/` contains the ARTIST WORKING FILES: .tga source art, .tm2 (PS2 TIM2), 2 .psd (Japanese filenames), .tpg, and `tq0_417_TPL/` with 2 .tpl + `script.txt` revealing the build path `D:\MAX_Wwfgc2\edit\woman1\edit_face_woman\mouth\tex\`
- `.tpl` files carry the standard GameCube TPL magic `0020AF30`
- 3 `.ymm` files (Yukes material?) under `MODEL/Woman/Hair/`
- `COL/` 8 `.ycg`: 2x 2,356 B skeleton-size + 6 small palette/override files

Full per-file listing: `files.tsv`
