# WWE 2K26 Arena Assembly

How 2K26 assembles an arena from its own data. Decoded 2026-11-22 by the
data-code lane (bannon-full-2k26-pull) from the v1.06 FitGirl tables
(bakedfile02 `.jsfb` + bakedfile03 `Environment/` subset). Builds on the
merged ring assembly (PR #312, `docs/2K26-RING-ASSEMBLY.md`) — this doc does
NOT redo the ring; it covers the arena-level chain around it.

## The chain

```
arena number (f2 in ArenaData, 197 distinct)
  └─ ArenaData.jsfb (198 rows, 116–120 fields) — lane (e) arena-files OWNS
  │   the decode; the field labels below are this lane's hash-join findings
  │   for (e) to use.
  │    ├─ f99 → Environment/ArenaDefs/ArenaDefinition_%05d.jsfb (196/196)
  │    ├─ f102 → Environment/PostProcess/PostProcess_%05d.jsfb (196/196)
  │    ├─ f77 → UI universe background (139/139, e.g. bg_0726_MAIN_EVENT_22.jsfb — the show name)
  │    ├─ f78 → UI.jsfb (137/137)
  │    └─ f81 → UI results screen (141/141)
  └─ ArenaDefinition_%05d.jsfb — slot table (32 decoded; see below)
  │    └─ slots → part files (Arena/Main/…, Arena/Common/…, Arena/Global/…)
  └─ PropsSet_*.jsfb (73 files, bf02) — prop placements for the arena
       (struct-heavy; full decode is lane (e)'s program — 2 samples here)
  └─ PropsData_AssetMap.jsfb (859 props) — prop id → .mcd/.mtls/.jsfb/.ycl
```

## Field map: ArenaData.jsfb (hash-join labels)

| Field | Meaning | Resolution |
|---|---|---|
| f2 | arena number | 197 distinct; f2 == f6 in 184/198 rows |
| f3 | 60 distinct small ints | NOT SDB ids (join tested, 0 hits) |
| f77 | UI universe background `.jsfb` | 139/139 — the path carries the show name (`bg_0726_MAIN_EVENT_22`) |
| f78 | UI `.jsfb` | 137/137 |
| f81 | UI results screen `.jsfb` | 141/141 |
| f99 | ArenaDefinition file | 196/196 |
| f102 | PostProcess file | 196/196 |
| f103 | UI/show number | 736 → 735 in one row (off-by-one in one record) |
| f0, f22, f23, f25, f74, f75, f80 | u64 hashes | 0 hits (Tier 4 assets). f22/f23 are constant across rows (440603109 / 2832277220) |

`ArenaList_DefaultDisplayedArenas.jsfb` (17 records): f0 = the displayed
arena numbers (32, 43, 672, 442, 735, …). Record 0 is a parse artifact.

## ArenaDefinition files — the slot table

Each `ArenaDefinition_%05d.jsfb` is a list of slot rows:

| Field | Meaning |
|---|---|
| f0 | slot id |
| f4 | variant: small int (28/32/36 — unresolved, possibly struct sizes/counts) OR a NAME string (e.g. `Modern_PPV1`) |
| f5 | part-file hash (FNV-1a 64 of lowercase path) |
| f6/f7 | empty tables (override blocks, unused when empty) |

**There are NO positions in the slot rows.** Part models are authored in
ring/arena space (same convention as #312's ring: floor y=0, mat top
y=1.067, centre origin). The arena is assembled by loading each part file
at its authored transform.

### Slot ids (earned from resolved part-file paths)

| Slot | Part |
|---|---|
| 3 | Arena_Preload |
| 4 | Barricade |
| 7 | variant-name slot (e.g. `Modern_PPV1`) |
| 8 | Ceiling_Lighting |
| 10 | Floor |
| 11 | Fence |
| 12 | Floor_Mattress |
| 15 | Global_Illumination (ibl) |
| 21 | Skydome |
| 23 | Stadium |
| 26 | Ring (`Ring_Default.jsfb`) |

### Worked example: SummerSlam 2025 (ArenaDefinition_00621, 11 slots)

- slot 3 → `Arena/Main/00621/Arena_Preload.jsfb`
- slot 26 → `Arena/Global/Ring_Default.jsfb` (the ring — #312's assembly data)
- slot 4 → `Arena/Commonness/Barricade/Modern_LED/Barricade_NoCrowdFighting.jsfb`
- slot 8 → Ceiling_Lighting Summer_Slam_2025 Night
- slot 23 → MetLifeStadium extended_crowd
- slot 21 → Skydome Night_04
- slot 12 → Floor_Mattress Smackdown_2024
- slot 11 → Fence Modern_long
- slot 15 → `Arena/Common/Main/00621/ibl/Global_Illumination.jsfb`
- slot 7 → f4 = `Modern_PPV1` (no f5)
- slot 10 → Floor 00166_Summer_Slam_2025

Only **32 of 198** ArenaDefinition files are extracted (bf03 subset). The
rest need bf01 extraction — lane (e)'s program. The 32 decoded ones land in
`assets/data/wwe2k26-arena-definitions.json`.

## PropsSet files — placements (2 structural samples)

PropsSet records are struct-heavy; the table walker misreads some fields.
The shape, from `PropsSet_Gameplay_ClassicAT` (18 rows) and `PropsSet_CAA_1`
(21 rows):

| Field | Meaning |
|---|---|
| f0/f1 | prop id (joins PropsData_AssetMap) |
| f2 | position table — floats in cm (e.g. −682.34, −87.93, −785.14) |
| f3 | rotation table (e.g. 90.0°) |
| f4 | scale table {1.0, 1.0, 1.0} |
| f5 | group code (15000/15007/15010) |
| f6 | 4 |

The two samples share most rows: CAA swaps prop assets but keeps placements.
The full 73-file PropsSet decode needs a struct-aware parser — lane (e)'s
program.

## Props (PropsData_AssetMap.jsfb, 859 rows)

The cleanest table in the game: **100% resolution on model fields**.

| Field | Meaning | Resolution |
|---|---|---|
| f0 | prop id | |
| f2 | NAME string | e.g. `0003_Ringbell`, `0004_Dent_able_Chair_Black`, `0005_table` |
| f4 | prop `.mcd` | 808/808 |
| f5 | prop `.mtls` | 808/808 |
| f6 | prop `.jsfb` (behavior) | 353/353 |
| f7 | prop `.ycl` (collision) | 89/89 |
| f8/f9/f11/f12 | u64 hashes | 0 hits (Tier 4 textures) |

Landed in `assets/data/wwe2k26-props.json`.

## Ring (PR #312 — summary, not a redo)

Slot table (part IDs + `_CM` colour IDs) + parts authored in ring space.
Measured: rope heights 0.46/0.91/1.37 m (derived), apron plane 3.03 m,
stairs at (−1.5, 0, 3.46) (derived). Full data in
`docs/2K26-RING-ASSEMBLY.md` + `docs/2K26-RING-AUDIT.md`.

## What the engine does with this

`BANNON_ASSEMBLY2K26` loads `wwe2k26-arena-definitions.json` +
`wwe2k26-props.json` and exposes:

- `getArenaDefinition(arenaNumber)` → slots [{slot, variant, partFile}]
- `getProp(propId)` → name + model/behavior/collision paths
- `getArenaPaths(arenaNumber)` → ArenaDefinition + PostProcess + UI paths
  (once lane (e) lands the ArenaData decode)

Arena **build** (Create-An-Arena, crowd seating, lighting) belongs to the
crowd + arena program and lane (e); this lane supplies the assembly logic
and the decoded slot tables.

## Open questions

1. ArenaDefinition variant ints (28/32/36) — unresolved.
2. 166/198 ArenaDefinition files unextracted (bf01).
3. PropsSet full decode needs a struct-aware parser (lane (e)).
4. ArenaData f0/f22/f23/f25/f74/f75/f80 hashes — Tier 4.
5. PostProcess file contents (116 extracted, not yet decoded) — lighting
   parameters for the arena program.
