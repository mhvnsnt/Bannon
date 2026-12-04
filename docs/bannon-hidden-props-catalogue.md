# Bannon — WWE 2K26 hidden props catalogue (full `Props/` parse)

- **Date:** 2026-11-22. **Source:** `~/workspace/bannon-2k26-announce-table/extract_props.txt` — the `Props/` listing from `bakedfile01` (4,992 files). This file is a **listing-only parse**: no `.mcd` was converted here, no GLB produced, no mesh opened. Sizes below are `.mcd` file sizes from the listing, not measured triangle counts.
- **Companions:** `bannon-missing-arenas.md` §4 (what was already known — 13 weapon `.mcd` converted, announce table, stairs, cages 2064/2065-2067/2080/2511), `bannon-weapons-cages-matchtypes-menus-part-weapons.md` (§2: the 13 converted weapon meshes; §1.2: `.cak` arena packs).

## 0. Headline numbers

- **821 `Props/` directories in the listing, 819 real props + 2 meta dirs** (`PropsData`, `Shared_PropConfigs` — config/data only, no meshes). The task brief said 819; that count is the real-prop count, confirmed.
- **4,992 files, 3.74 GB total** in the listing (3,740,662,952 B). Of that, **`.mcd` meshes total 422.96 MB** across **809 props with a mesh** (823 `.mcd` entries; a few dirs list the same `.mcd` twice — sizes below dedupe by filename, keeping the largest entry). **2,221 `.dds` textures, 738 `.hkt` Havok files, 278 `.jsfb` PropConfigs, 103 `.ycl`.**
- **533/819 props have Havok `.hkt` collision** (reference only — rebuild colliders in Rapier, do not ship Havok). **252/819 have a `PropConfig.jsfb`** (254 in the full 821).
- **12 props have no `.mcd` at all:** 4 are HIAC collision-only parts (`0193/0194/0199/0200` — `.hkt` + config only), 4 are reskin-only variants (`4044/4132/4225/4327 _RS_Shimmering_Mitochondria` — `.mtls` + textures, no mesh), `0170_table` is a config-only duplicate of `0005_table`, `2974_Naomi_Jacket` is Alembic cloth (21.96 MB `.alembic`, no `.mcd`), plus the 2 meta dirs.
- **14 dirs contain 2 `.mcd` files** (real pairs, e.g. L/R arms, cage + variant): `2838_RipperQueen_Arms`, `2972_AlundraB_Cape`, `2990_Giulia_Mask`, `2991_Penta_Mask`, `3005_Mr_Iguana_La_Yesca_Iguana`, `3018_ElHijoDelVikingo_Helmet`, `3020_Stephanie_McMahon_Crown`, `6081_Rope_And_Cowbell`, `9361_Truck_316`, `9428_ItemBox`, `9435_Shark_Cage`, `9437_Time_Bomb`, `9438_Title_Belt_Pedestal`, `9479_Tarot_Card_Deck`.

### Hidden vs creator-exposed — read this before using the flag

- In 2K26 Create-An-Arena, **128 is the number of prop *placement points***, not the size of the prop library. No `PropsSets` prop-id list (the 88 decoded PropsSets) was in the workspace to check against, so **no per-prop creator-exposure list could be verified here**.
- The `Hidden?` column therefore means: **creator-known** = one of the 19 props prior lanes explicitly name as creator/PropsSet items (stairs `0032/0033/0034`, announce tables `0006/0007/4400/4407/4408/4409`, ring bell `0003`, and the stock weapons `0004/0005/0011/0020/0021/0046/0088/0102/0161`); **hidden** = everything else — **800/819 props are not in any creator list in hand**. That is a lower-bound claim: a prop marked hidden may still appear in the in-game creator library; the exact library needs the PropsSets decode or an in-game menu check. Do not treat 'hidden' as 'confirmed absent from the creator'.
- Conversely, 'creator-known' here means 'named in a prior lane as a creator/PropsSet item', not 'verified in the live creator menu'.

## 1. Counts per category

| Category | Props | Share | .mcd total | With .mcd | With .hkt | With textures |
|---|---:|---:|---:|---:|---:|---:|
| cage/structure | 32 | 3.9% | 58.09 MB | 28 | 13 | 28 |
| ring piece | 14 | 1.7% | 1.90 MB | 14 | 7 | 14 |
| arena furniture | 88 | 10.7% | 78.05 MB | 88 | 71 | 88 |
| backstage dressing | 151 | 18.4% | 51.32 MB | 151 | 117 | 151 |
| vehicle | 59 | 7.2% | 82.26 MB | 59 | 53 | 59 |
| crowd/signage | 19 | 2.3% | 4.95 MB | 19 | 10 | 19 |
| weapon | 149 | 18.2% | 50.65 MB | 148 | 131 | 148 |
| food/drink/misc | 38 | 4.6% | 3.07 MB | 38 | 32 | 38 |
| entrance/costume | 242 | 29.5% | 85.04 MB | 241 | 95 | 233 |
| unknown | 27 | 3.3% | 7.60 MB | 23 | 4 | 23 |
| **Total (819 real props)** | **819** | 100% | **422.96 MB** | **809** | **533** | **801** |

Classification method: name-keyword rules + explicit overrides for ambiguous names (chairs/tables/doors split weapon vs furniture by id; microphones → entrance/costume except `7962` which is already converted as a weapon; staffs/scepters → entrance/costume, swords → weapon). 27 props stay **unknown** — mostly dev/test meshes (shader balls, collision meshes, reference cube, alpha/mirror/floor planes, attack-range/target indicators) and Island/Orion UI markers (`9374 AvailQuest`, `9375 UnDiscoveredQuest`, `9376 Landmark`, `9377 Shop`, `9378 MyBooth`) plus `9226 Mercy` / `9227 Abby` (unidentified, ~1.9/1.4 MB — likely dummies/mannequins, verify before use) and `6094 Upland`, `2910 BW_Entrance`. Full unknown list is in §5.

## 2. Top 30 best finds (arena/show use first)

Ranked for arena/show value, not raw size. All 30 are hidden (none is in the 19 creator-known). Sizes are `.mcd` file sizes.

| # | Dir | .mcd | Category | Why it matters |
|---:|---|---:|---|---|
| 1 | `6058_Arena_Seats` | 45.59 MB | arena furniture | Whole arena seating bowl + VIP/ad/exit dressing in one prop — the single biggest arena piece in the catalogue. 34 textures incl. seat, VIP, ad-board and EXIT textures. Needs heavy decimation before phone use; split by stand if possible. |
| 2 | `6312_Elimination_Chamber2017` | 12.38 MB | cage/structure | Full 2017 Chamber structure, 12.38 MB / 22 textures — the biggest cage mesh. Alternative to the Rev-pack Chamber `.cak` (532 MB, unextracted). |
| 3 | `2067_Hell_in_the_Cell_Rust` | 9.23 MB | cage/structure | Rust-variant HIAC, largest of the three HIAC meshes (9.23 MB). Pick one HIAC (2065/2066/2067) — do not ship all three. |
| 4 | `2754_Goldberg_Backstage` | 7.70 MB | backstage dressing | An entire backstage room in one prop (7.70 MB, 59 textures: carpet, ceiling pipe, cinderblock, lockers, truss, ducting). Backstage-segment set dressing, ready-made. |
| 5 | `9361_Truck_316` | 12.11 MB | vehicle | Stone Cold's truck, 24.21 MB across 2 `.mcd`s, 9 textures, `.hkt` present. Entrance/parking set piece; decimate hard. |
| 6 | `9301_M4_Tank` | 4.33 MB | vehicle | Military tank, 4.33 MB, 10 textures, `.hkt`. Entrance/parking spectacle piece (Shotzi tank `9228` is the smaller alternative). |
| 7 | `2080_Wargames_Cage` | 3.08 MB | cage/structure | War Games cage — the Tower-roof finale structure (Bk 4, two rings + one cage). 3.08 MB, 11 textures. Do not build this from scratch. |
| 8 | `2511_Elimination_Chamber` | 1.80 MB | cage/structure | Stock Chamber, 1.80 MB — the light Chamber option vs 6312's 12.38 MB. Pair with `2818_Elimination_Chamber_with_stair` (1.79 MB, stair built in). |
| 9 | `2064_Real_size_Steel_Cage` | 2.19 MB | cage/structure | Classic steel cage, 2.19 MB. The cage-match structure; no separate cage `.cak` is in hand, this is the source. |
| 10 | `9288_Large_Cage` | 2.98 MB | cage/structure | Generic large cage, 2.98 MB, 12 textures, `.hkt`. Cage-match / animal-cage / Labyrinth gate-cage reuse. |
| 11 | `9234_Balloon_Arch` | 5.04 MB | arena furniture | Balloon arch, 5.04 MB — party/celebration entrance dressing (pair with `9235_Balloon_Pillar`). |
| 12 | `6454_Ambulance` | 3.34 MB | vehicle | Ambulance, 3.34 MB, 11 textures, `.hkt` — ringside/parking storytelling prop (stretcher-match / injury angle). `6513_Ambulance_Decay` is the burnt variant. |
| 13 | `2501_Eddie_Guerrero_Convertible` | 3.35 MB | vehicle | Lowrider convertible, 3.35 MB, 8 textures, `.hkt` (+ `2502` static / `2503` collision variants of the same mesh — ship one). |
| 14 | `9437_Time_Bomb` | 1.61 MB | weapon | Bomb with screen + stand, 3.22 MB across 2 `.mcd` entries, emissive screen textures. Deathmatch / Island-quest set piece. |
| 15 | `6315_Chamber2017_Game` | 4.25 MB | cage/structure | Chamber game variant, 4.25 MB, 14 textures — second Chamber2017 mesh; check against 6312 before picking one. |
| 16 | `9435_Shark_Cage` | 282.9 KB | cage/structure | Shark cage, 283 KB, `.hkt` — small hanging cage; Labyrinth / shark-cage-match dressing. |
| 17 | `6030_Austin_GlassWall` | 1.31 MB | cage/structure | Glass wall, 1.31 MB — entrance/backstage partition (Stone Cold glass-break spot). |
| 18 | `2925_SM_Entrance_Lift` | 139.6 KB | cage/structure | Entrance lift, 140 KB — rising entrance platform for star entrances. |
| 19 | `2926_BL_Platform` | 20.7 KB | cage/structure | Entrance platform, 21 KB — small stage platform / podium base. |
| 20 | `9271_Light_Rig` | 1.35 MB | arena furniture | Light rig, plus `9289_Light_Rig_Light`, `9250_Light_Stand`, `9251_Production_Light`, `9282_Search_Light` — the stage-lighting kit the creator does not expose as props. |
| 21 | `9108_Pyro_Cannon` | 167.8 KB | arena furniture | Pyro cannon (+ `6009_DX_pyro_cannons`, `6070_Goldberg_Pyro_Cannons`, `6041_Blayze_Pyro`, `6050_Kane_Ring_Pyro`) — entrance pyro hardware as arena dressing. |
| 22 | `9343_Throne` | 326.7 KB | arena furniture | Throne (+ `9365_Lexis_King_Throne`) — King of the Ring / coronation set piece. |
| 23 | `9350_Arcade_Machine` | 294.3 KB | arena furniture | Arcade machine (+ `9386_Arcade_Machine_Raze`) — Bannon Arcade / backstage arcade dressing, on-brand. |
| 24 | `6056_Wacky_Tube_Men_Tall` | 442.2 KB | crowd/signage | Inflatable tube men (tall + low, ×2 ids each) — crowd/entrance inflatables, cheap spectacle. |
| 25 | `9363_Crowd_Sign` | 2.8 KB | crowd/signage | Crowd sign prop — fan-sign dressing for crowd shots (pair with `6090_Placard`, `9354_Large_Sign`). |
| 26 | `0049_Vending_Machine` | 161.0 KB | backstage dressing | Vending machine (+ `0050_Shock_Soda_Machine`, `9403_Minute_Maid_Vending_Machine`, `9351_Old_Vending_Machine`) — backstage/hallway dressing. |
| 27 | `2141_Stretcher` | 725.8 KB | backstage dressing | Stretcher — injury-angle / backstage prop, named in the Labyrinth pull list already. |
| 28 | `2155_urn` | 127.5 KB | backstage dressing | Urn (+ 4 broken pieces `9391–9394` + `9398_Urn_Openable`) — Undertaker / Gallery / Labyrinth dressing. |
| 29 | `9438_Title_Belt_Pedestal` | 173.0 KB | backstage dressing | Title-belt pedestal (+ `9232_Belt_Stand`, `9264_Belt_On_Stand`, `9368_Belt_Holder`) — championship-display furniture for backstage / Hall of Fame rooms. |
| 30 | `9310_Elevator` | 4.6 KB | cage/structure | Elevator (+ `9468_Elevator_Doors_Scrapyard`, `9465_Container_Shipping_Doors`) — freight-elevator / scrapyard doors for backstage brawls. |

## 3. Top 150 most usable as arena/show props

Tiered: all cages/structures (32) + all ring pieces (14) first, then the largest arena furniture (38), vehicles (22), backstage dressing (18), all crowd/signage (19), then the 7 largest not-yet-converted weapons. Entrance/costume (242 props) and food/drink/misc are excluded here except where noted — they are character gear, not arena dressing; the full list is in §4. `✅ GLB already` = one of the 13 weapon meshes already converted in `~/workspace/bannon-weapons-glb/glb/`.

| # | Dir | Category | .mcd | Tex | .hkt | Usable how | Wire-up step |
|---:|---|---|---:|---:|---:|---|---|
| 1 | `6312_Elimination_Chamber2017` | cage/structure | 12.38 MB | 22 | — | arena piece — match structure | mcd2glb → GLB → arena JSON (cage variant) + Rapier cage collision (rebuild from .hkt ref) → arena_parts_2k.ts → deploy lists |
| 2 | `2067_Hell_in_the_Cell_Rust` | cage/structure | 9.23 MB | 7 | — | arena piece — match structure | mcd2glb → GLB → arena JSON (cage variant) + Rapier cage collision (rebuild from .hkt ref) → arena_parts_2k.ts → deploy lists |
| 3 | `2066_Hell_in_the_Cell_Classic` | cage/structure | 7.23 MB | 4 | — | arena piece — match structure | mcd2glb → GLB → arena JSON (cage variant) + Rapier cage collision (rebuild from .hkt ref) → arena_parts_2k.ts → deploy lists |
| 4 | `2065_Hell_in_the_Cell` | cage/structure | 7.23 MB | 4 | — | arena piece — match structure | mcd2glb → GLB → arena JSON (cage variant) + Rapier cage collision (rebuild from .hkt ref) → arena_parts_2k.ts → deploy lists |
| 5 | `6315_Chamber2017_Game` | cage/structure | 4.25 MB | 14 | — | arena piece — match structure | mcd2glb → GLB → arena JSON (cage variant) + Rapier cage collision (rebuild from .hkt ref) → arena_parts_2k.ts → deploy lists |
| 6 | `2080_Wargames_Cage` | cage/structure | 3.08 MB | 11 | — | arena piece — match structure | mcd2glb → GLB → arena JSON (cage variant) + Rapier cage collision (rebuild from .hkt ref) → arena_parts_2k.ts → deploy lists |
| 7 | `9288_Large_Cage` | cage/structure | 2.98 MB | 12 | Y (1) | arena piece — match structure | mcd2glb → GLB → arena JSON (cage variant) + Rapier cage collision (rebuild from .hkt ref) → arena_parts_2k.ts → deploy lists |
| 8 | `2064_Real_size_Steel_Cage` | cage/structure | 2.19 MB | 7 | — | arena piece — match structure | mcd2glb → GLB → arena JSON (cage variant) + Rapier cage collision (rebuild from .hkt ref) → arena_parts_2k.ts → deploy lists |
| 9 | `2511_Elimination_Chamber` | cage/structure | 1.80 MB | 14 | — | arena piece — match structure | mcd2glb → GLB → arena JSON (cage variant) + Rapier cage collision (rebuild from .hkt ref) → arena_parts_2k.ts → deploy lists |
| 10 | `2818_Elimination_Chamber_with_stair` | cage/structure | 1.79 MB | 14 | — | arena piece — match structure | mcd2glb → GLB → arena JSON (cage variant) + Rapier cage collision (rebuild from .hkt ref) → arena_parts_2k.ts → deploy lists |
| 11 | `6316_Chamber2017_Pod` | cage/structure | 1.44 MB | 6 | — | arena piece — match structure | mcd2glb → GLB → arena JSON (cage variant) + Rapier cage collision (rebuild from .hkt ref) → arena_parts_2k.ts → deploy lists |
| 12 | `6030_Austin_GlassWall` | cage/structure | 1.31 MB | 21 | — | arena piece — match structure | mcd2glb → GLB → arena JSON (cage variant) + Rapier cage collision (rebuild from .hkt ref) → arena_parts_2k.ts → deploy lists |
| 13 | `9338_Riser` | cage/structure | 589.5 KB | 2 | Y (1) | arena piece — match structure | mcd2glb → GLB → arena JSON (cage variant) + Rapier cage collision (rebuild from .hkt ref) → arena_parts_2k.ts → deploy lists |
| 14 | `9465_Container_Shipping_Doors` | cage/structure | 569.1 KB | 2 | Y (1) | arena piece — match structure | mcd2glb → GLB → arena JSON (cage variant) + Rapier cage collision (rebuild from .hkt ref) → arena_parts_2k.ts → deploy lists |
| 15 | `9435_Shark_Cage` | cage/structure | 282.9 KB | 2 | Y (1) | arena piece — match structure | mcd2glb → GLB → arena JSON (cage variant) + Rapier cage collision (rebuild from .hkt ref) → arena_parts_2k.ts → deploy lists |
| 16 | `6029_Survivor_Series_Gate` | cage/structure | 260.1 KB | 11 | — | arena piece — match structure | mcd2glb → GLB → arena JSON (cage variant) + Rapier cage collision (rebuild from .hkt ref) → arena_parts_2k.ts → deploy lists |
| 17 | `6349_Metal_Support_Scaffold` | cage/structure | 241.7 KB | 2 | — | arena piece — match structure | mcd2glb → GLB → arena JSON (cage variant) + Rapier cage collision (rebuild from .hkt ref) → arena_parts_2k.ts → deploy lists |
| 18 | `9121_Candle_Wall` | cage/structure | 232.7 KB | 3 | Y (2) | arena piece — match structure | mcd2glb → GLB → arena JSON (cage variant) + Rapier cage collision (rebuild from .hkt ref) → arena_parts_2k.ts → deploy lists |
| 19 | `9383_Chain_Link_Fence` | cage/structure | 186.3 KB | 6 | Y (2) | arena piece — match structure | mcd2glb → GLB → arena JSON (cage variant) + Rapier cage collision (rebuild from .hkt ref) → arena_parts_2k.ts → deploy lists |
| 20 | `9285_Small_Cage_02` | cage/structure | 182.3 KB | 2 | — | arena piece — match structure | mcd2glb → GLB → arena JSON (cage variant) + Rapier cage collision (rebuild from .hkt ref) → arena_parts_2k.ts → deploy lists |
| 21 | `9284_Small_Cage_01` | cage/structure | 182.3 KB | 2 | — | arena piece — match structure | mcd2glb → GLB → arena JSON (cage variant) + Rapier cage collision (rebuild from .hkt ref) → arena_parts_2k.ts → deploy lists |
| 22 | `2925_SM_Entrance_Lift` | cage/structure | 139.6 KB | 2 | — | arena piece — match structure | mcd2glb → GLB → arena JSON (cage variant) + Rapier cage collision (rebuild from .hkt ref) → arena_parts_2k.ts → deploy lists |
| 23 | `9318_Hollywood_Star_Entrance_Door` | cage/structure | 104.6 KB | 2 | — | arena piece — match structure | mcd2glb → GLB → arena JSON (cage variant) + Rapier cage collision (rebuild from .hkt ref) → arena_parts_2k.ts → deploy lists |
| 24 | `9388_Gate_Arm` | cage/structure | 99.6 KB | 2 | — | arena piece — match structure | mcd2glb → GLB → arena JSON (cage variant) + Rapier cage collision (rebuild from .hkt ref) → arena_parts_2k.ts → deploy lists |
| 25 | `9248_Garage_Door` | cage/structure | 66.8 KB | 2 | Y (2) | arena piece — match structure | mcd2glb → GLB → arena JSON (cage variant) + Rapier cage collision (rebuild from .hkt ref) → arena_parts_2k.ts → deploy lists |
| 26 | `2926_BL_Platform` | cage/structure | 20.7 KB | 2 | — | arena piece — match structure | mcd2glb → GLB → arena JSON (cage variant) + Rapier cage collision (rebuild from .hkt ref) → arena_parts_2k.ts → deploy lists |
| 27 | `9310_Elevator` | cage/structure | 4.6 KB | 2 | Y (1) | arena piece — match structure | mcd2glb → GLB → arena JSON (cage variant) + Rapier cage collision (rebuild from .hkt ref) → arena_parts_2k.ts → deploy lists |
| 28 | `9468_Elevator_Doors_Scrapyard` | cage/structure | 4.6 KB | 2 | Y (1) | arena piece — match structure | mcd2glb → GLB → arena JSON (cage variant) + Rapier cage collision (rebuild from .hkt ref) → arena_parts_2k.ts → deploy lists |
| 29 | `0193__HIC_Top_CellFrame` | cage/structure | 0 B | 0 | Y (1) | arena piece — match structure | mcd2glb → GLB → arena JSON (cage variant) + Rapier cage collision (rebuild from .hkt ref) → arena_parts_2k.ts → deploy lists |
| 30 | `0194_0195_0196_0197__HIC_Top_SeparateMesh` | cage/structure | 0 B | 0 | Y (1) | arena piece — match structure | mcd2glb → GLB → arena JSON (cage variant) + Rapier cage collision (rebuild from .hkt ref) → arena_parts_2k.ts → deploy lists |
| 31 | `0199__HIC_Door_Frame` | cage/structure | 0 B | 0 | Y (1) | arena piece — match structure | mcd2glb → GLB → arena JSON (cage variant) + Rapier cage collision (rebuild from .hkt ref) → arena_parts_2k.ts → deploy lists |
| 32 | `0200_0201_0202_203__HIC_Break_Fence0` | cage/structure | 0 B | 0 | Y (1) | arena piece — match structure | mcd2glb → GLB → arena JSON (cage variant) + Rapier cage collision (rebuild from .hkt ref) → arena_parts_2k.ts → deploy lists |
| 33 | `0032_silver_stair` | ring piece | 444.1 KB | 2 | Y (2) | arena piece — ring part | mcd2glb → GLB → arena_parts_2k.ts ring slot → deploy lists |
| 34 | `0034_silver_lower_berth_stair` | ring piece | 255.1 KB | 2 | Y (2) | arena piece — ring part | mcd2glb → GLB → arena_parts_2k.ts ring slot → deploy lists |
| 35 | `0158_Tag_Rope` | ring piece | 250.5 KB | 2 | — | arena piece — ring part | mcd2glb → GLB → arena_parts_2k.ts ring slot → deploy lists |
| 36 | `6081_Rope_And_Cowbell` | ring piece | 239.4 KB | 2 | — | arena piece — ring part | mcd2glb → GLB → arena_parts_2k.ts ring slot → deploy lists |
| 37 | `0033_silver_upper_stair` | ring piece | 187.0 KB | 2 | Y (1) | arena piece — ring part | mcd2glb → GLB → arena_parts_2k.ts ring slot → deploy lists |
| 38 | `9231_Apron` | ring piece | 147.1 KB | 4 | — | arena piece — ring part | mcd2glb → GLB → arena_parts_2k.ts ring slot → deploy lists |
| 39 | `9331_Turnbuckle_Cover` | ring piece | 81.1 KB | 6 | Y (1) | arena piece — ring part | mcd2glb → GLB → arena_parts_2k.ts ring slot → deploy lists |
| 40 | `9434_Rappel_Rope` | ring piece | 67.0 KB | 2 | Y (1) | arena piece — ring part | mcd2glb → GLB → arena_parts_2k.ts ring slot → deploy lists |
| 41 | `0003_Ringbell` | ring piece | 42.1 KB | 2 | — | arena piece — ring part | mcd2glb → GLB → arena_parts_2k.ts ring slot → deploy lists |
| 42 | `9323_Ringbell_blue` | ring piece | 42.1 KB | 2 | — | arena piece — ring part | mcd2glb → GLB → arena_parts_2k.ts ring slot → deploy lists |
| 43 | `9324_Ringbell_black` | ring piece | 42.1 KB | 2 | — | arena piece — ring part | mcd2glb → GLB → arena_parts_2k.ts ring slot → deploy lists |
| 44 | `9325_Ringbell_Black_Blue` | ring piece | 42.1 KB | 2 | — | arena piece — ring part | mcd2glb → GLB → arena_parts_2k.ts ring slot → deploy lists |
| 45 | `9449_Hole_In_Ring_Mat` | ring piece | 35.7 KB | 2 | Y (1) | arena piece — ring part | mcd2glb → GLB → arena_parts_2k.ts ring slot → deploy lists |
| 46 | `9286_Stairs` | ring piece | 25.8 KB | 4 | Y (1) | arena piece — ring part | mcd2glb → GLB → arena_parts_2k.ts ring slot → deploy lists |
| 47 | `6058_Arena_Seats` | arena furniture | 45.59 MB | 34 | — | prop — arena/stage/ringside dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] → PropsSet placement → deploy lists |
| 48 | `9234_Balloon_Arch` | arena furniture | 5.04 MB | 2 | — | prop — arena/stage/ringside dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] → PropsSet placement → deploy lists |
| 49 | `9213_4k_Camera_01b` | arena furniture | 1.91 MB | 2 | Y (1) | prop — arena/stage/ringside dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] → PropsSet placement → deploy lists |
| 50 | `9235_Balloon_Pillar` | arena furniture | 1.74 MB | 2 | — | prop — arena/stage/ringside dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] → PropsSet placement → deploy lists |
| 51 | `9271_Light_Rig` | arena furniture | 1.35 MB | 4 | Y (1) | prop — arena/stage/ringside dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] → PropsSet placement → deploy lists |
| 52 | `9289_Light_Rig_Light` | arena furniture | 1.23 MB | 2 | Y (1) | prop — arena/stage/ringside dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] → PropsSet placement → deploy lists |
| 53 | `9250_Light_Stand` | arena furniture | 1.19 MB | 2 | Y (1) | prop — arena/stage/ringside dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] → PropsSet placement → deploy lists |
| 54 | `9282_Search_Light` | arena furniture | 1.18 MB | 6 | Y (1) | prop — arena/stage/ringside dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] → PropsSet placement → deploy lists |
| 55 | `4406_Massage_Table` | arena furniture | 1.04 MB | 2 | Y (2) | prop — arena/stage/ringside dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] → PropsSet placement → deploy lists |
| 56 | `9251_Production_Light` | arena furniture | 962.5 KB | 3 | Y (1) | prop — arena/stage/ringside dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] → PropsSet placement → deploy lists |
| 57 | `9373_Park_Bench` | arena furniture | 961.3 KB | 2 | Y (2) | prop — arena/stage/ringside dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] → PropsSet placement → deploy lists |
| 58 | `9304_Wedding_Bower` | arena furniture | 888.6 KB | 6 | Y (1) | prop — arena/stage/ringside dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] → PropsSet placement → deploy lists |
| 59 | `9293_Chair_Podcast` | arena furniture | 804.6 KB | 2 | Y (1) | prop — arena/stage/ringside dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] → PropsSet placement → deploy lists |
| 60 | `9365_Lexis_King_Throne` | arena furniture | 764.9 KB | 2 | — | prop — arena/stage/ringside dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] → PropsSet placement → deploy lists |
| 61 | `4407_AT_22` | arena furniture | 626.8 KB | 8 | Y (2) | prop — arena/stage/ringside dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] → PropsSet placement → deploy lists |
| 62 | `0013_Cart` | arena furniture | 597.9 KB | 4 | Y (1) | prop — arena/stage/ringside dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] → PropsSet placement → deploy lists |
| 63 | `2794_Blake_Monroe_Vanity` | arena furniture | 580.5 KB | 4 | Y (1) | prop — arena/stage/ringside dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] → PropsSet placement → deploy lists |
| 64 | `9462_Rey_Fenix_Pyro_Stand` | arena furniture | 568.8 KB | 2 | Y (1) | prop — arena/stage/ringside dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] → PropsSet placement → deploy lists |
| 65 | `0006_Announcer_Table` | arena furniture | 534.1 KB | 8 | Y (3) | prop — arena/stage/ringside dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] → PropsSet placement → deploy lists |
| 66 | `4400_Announcer_Table_19` | arena furniture | 533.8 KB | 8 | Y (2) | prop — arena/stage/ringside dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] → PropsSet placement → deploy lists |
| 67 | `9386_Arcade_Machine_Raze` | arena furniture | 520.0 KB | 7 | Y (1) | prop — arena/stage/ringside dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] → PropsSet placement → deploy lists |
| 68 | `9311_Comfortable_Chair` | arena furniture | 501.6 KB | 4 | Y (1) | prop — arena/stage/ringside dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] → PropsSet placement → deploy lists |
| 69 | `0012_Commentators_chair` | arena furniture | 466.3 KB | 2 | — | prop — arena/stage/ringside dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] → PropsSet placement → deploy lists |
| 70 | `6009_DX_pyro_cannons` | arena furniture | 453.6 KB | 2 | Y (2) | prop — arena/stage/ringside dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] → PropsSet placement → deploy lists |
| 71 | `9416_Penta_Pyro_Stand` | arena furniture | 452.4 KB | 2 | — | prop — arena/stage/ringside dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] → PropsSet placement → deploy lists |
| 72 | `9422_Announcer_Table_WM41` | arena furniture | 449.1 KB | 4 | Y (2) | prop — arena/stage/ringside dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] → PropsSet placement → deploy lists |
| 73 | `6504_Damians_Chair` | arena furniture | 411.8 KB | 2 | Y (3) | prop — arena/stage/ringside dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] → PropsSet placement → deploy lists |
| 74 | `9343_Throne` | arena furniture | 326.7 KB | 2 | Y (1) | prop — arena/stage/ringside dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] → PropsSet placement → deploy lists |
| 75 | `9003_Treasure_Chest` | arena furniture | 325.7 KB | 2 | Y (2) | prop — arena/stage/ringside dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] → PropsSet placement → deploy lists |
| 76 | `9350_Arcade_Machine` | arena furniture | 294.3 KB | 2 | Y (1) | prop — arena/stage/ringside dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] → PropsSet placement → deploy lists |
| 77 | `9345_Cauldron` | arena furniture | 246.7 KB | 2 | Y (1) | prop — arena/stage/ringside dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] → PropsSet placement → deploy lists |
| 78 | `0112_InterviewTV` | arena furniture | 228.9 KB | 3 | Y (1) | prop — arena/stage/ringside dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] → PropsSet placement → deploy lists |
| 79 | `9290_Fog_Cannon` | arena furniture | 210.0 KB | 2 | Y (1) | prop — arena/stage/ringside dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] → PropsSet placement → deploy lists |
| 80 | `9456_Chair_Stool` | arena furniture | 209.2 KB | 2 | Y (1) | prop — arena/stage/ringside dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] → PropsSet placement → deploy lists |
| 81 | `9237_Handrail_A` | arena furniture | 203.5 KB | 2 | Y (2) | prop — arena/stage/ringside dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] → PropsSet placement → deploy lists |
| 82 | `6050_Kane_Ring_Pyro` | arena furniture | 198.9 KB | 2 | — | prop — arena/stage/ringside dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] → PropsSet placement → deploy lists |
| 83 | `9369_Office_Chair` | arena furniture | 198.9 KB | 4 | — | prop — arena/stage/ringside dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] → PropsSet placement → deploy lists |
| 84 | `6070_Goldberg_Pyro_Cannons` | arena furniture | 195.4 KB | 2 | — | prop — arena/stage/ringside dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] → PropsSet placement → deploy lists |
| 85 | `9361_Truck_316` | vehicle | 12.11 MB | 9 | Y (2) | prop — exterior/parking/entrance set piece | mcd2glb → GLB → arena_parts_2k.ts Props[] (exterior slot) → deploy lists; decimate first — multi-MB meshes |
| 86 | `9301_M4_Tank` | vehicle | 4.33 MB | 10 | Y (1) | prop — exterior/parking/entrance set piece | mcd2glb → GLB → arena_parts_2k.ts Props[] (exterior slot) → deploy lists; decimate first — multi-MB meshes |
| 87 | `2501_Eddie_Guerrero_Convertible` | vehicle | 3.35 MB | 8 | Y (2) | prop — exterior/parking/entrance set piece | mcd2glb → GLB → arena_parts_2k.ts Props[] (exterior slot) → deploy lists; decimate first — multi-MB meshes |
| 88 | `2502_EG_Convertible_Static` | vehicle | 3.35 MB | 8 | Y (1) | prop — exterior/parking/entrance set piece | mcd2glb → GLB → arena_parts_2k.ts Props[] (exterior slot) → deploy lists; decimate first — multi-MB meshes |
| 89 | `2503_EG_BS_Collision` | vehicle | 3.35 MB | 8 | Y (1) | prop — exterior/parking/entrance set piece | mcd2glb → GLB → arena_parts_2k.ts Props[] (exterior slot) → deploy lists; decimate first — multi-MB meshes |
| 90 | `6454_Ambulance` | vehicle | 3.34 MB | 11 | Y (1) | prop — exterior/parking/entrance set piece | mcd2glb → GLB → arena_parts_2k.ts Props[] (exterior slot) → deploy lists; decimate first — multi-MB meshes |
| 91 | `9316_Mini_Cart` | vehicle | 3.16 MB | 16 | — | prop — exterior/parking/entrance set piece | mcd2glb → GLB → arena_parts_2k.ts Props[] (exterior slot) → deploy lists; decimate first — multi-MB meshes |
| 92 | `6433_Sedan_Base` | vehicle | 2.99 MB | 12 | Y (1) | prop — exterior/parking/entrance set piece | mcd2glb → GLB → arena_parts_2k.ts Props[] (exterior slot) → deploy lists; decimate first — multi-MB meshes |
| 93 | `6444_SedanAlt_Base` | vehicle | 2.99 MB | 12 | Y (1) | prop — exterior/parking/entrance set piece | mcd2glb → GLB → arena_parts_2k.ts Props[] (exterior slot) → deploy lists; decimate first — multi-MB meshes |
| 94 | `6513_Ambulance_Decay` | vehicle | 2.67 MB | 8 | Y (1) | prop — exterior/parking/entrance set piece | mcd2glb → GLB → arena_parts_2k.ts Props[] (exterior slot) → deploy lists; decimate first — multi-MB meshes |
| 95 | `6438_Sedan_Car_V2` | vehicle | 2.65 MB | 10 | Y (1) | prop — exterior/parking/entrance set piece | mcd2glb → GLB → arena_parts_2k.ts Props[] (exterior slot) → deploy lists; decimate first — multi-MB meshes |
| 96 | `6409_Sedan_Car` | vehicle | 2.65 MB | 10 | Y (1) | prop — exterior/parking/entrance set piece | mcd2glb → GLB → arena_parts_2k.ts Props[] (exterior slot) → deploy lists; decimate first — multi-MB meshes |
| 97 | `6374_Sports_Car` | vehicle | 2.60 MB | 13 | Y (1) | prop — exterior/parking/entrance set piece | mcd2glb → GLB → arena_parts_2k.ts Props[] (exterior slot) → deploy lists; decimate first — multi-MB meshes |
| 98 | `6453_SemiTrailer_Lita` | vehicle | 2.31 MB | 6 | Y (1) | prop — exterior/parking/entrance set piece | mcd2glb → GLB → arena_parts_2k.ts Props[] (exterior slot) → deploy lists; decimate first — multi-MB meshes |
| 99 | `6440_SemiTrailer` | vehicle | 2.31 MB | 4 | Y (1) | prop — exterior/parking/entrance set piece | mcd2glb → GLB → arena_parts_2k.ts Props[] (exterior slot) → deploy lists; decimate first — multi-MB meshes |
| 100 | `0126_SUV` | vehicle | 2.31 MB | 10 | Y (1) | prop — exterior/parking/entrance set piece | mcd2glb → GLB → arena_parts_2k.ts Props[] (exterior slot) → deploy lists; decimate first — multi-MB meshes |
| 101 | `6376_Bus` | vehicle | 1.93 MB | 6 | Y (1) | prop — exterior/parking/entrance set piece | mcd2glb → GLB → arena_parts_2k.ts Props[] (exterior slot) → deploy lists; decimate first — multi-MB meshes |
| 102 | `2540_Chuck_bike` | vehicle | 1.64 MB | 2 | Y (2) | prop — exterior/parking/entrance set piece | mcd2glb → GLB → arena_parts_2k.ts Props[] (exterior slot) → deploy lists; decimate first — multi-MB meshes |
| 103 | `6439_Limousine` | vehicle | 1.62 MB | 8 | Y (1) | prop — exterior/parking/entrance set piece | mcd2glb → GLB → arena_parts_2k.ts Props[] (exterior slot) → deploy lists; decimate first — multi-MB meshes |
| 104 | `9038_WL_Hot_Rod` | vehicle | 1.61 MB | 8 | Y (1) | prop — exterior/parking/entrance set piece | mcd2glb → GLB → arena_parts_2k.ts Props[] (exterior slot) → deploy lists; decimate first — multi-MB meshes |
| 105 | `6031_T2_Bike` | vehicle | 1.57 MB | 2 | — | prop — exterior/parking/entrance set piece | mcd2glb → GLB → arena_parts_2k.ts Props[] (exterior slot) → deploy lists; decimate first — multi-MB meshes |
| 106 | `0150_Audi` | vehicle | 1.55 MB | 4 | Y (2) | prop — exterior/parking/entrance set piece | mcd2glb → GLB → arena_parts_2k.ts Props[] (exterior slot) → deploy lists; decimate first — multi-MB meshes |
| 107 | `2754_Goldberg_Backstage` | backstage dressing | 7.70 MB | 59 | — | prop — backstage room dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] (backstage slot) → deploy lists |
| 108 | `9000_Tombstone` | backstage dressing | 3.54 MB | 4 | Y (3) | prop — backstage room dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] (backstage slot) → deploy lists |
| 109 | `9470_BeadsParticles_in_Bag` | backstage dressing | 2.13 MB | 2 | — | prop — backstage room dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] (backstage slot) → deploy lists |
| 110 | `9351_Old_Vending_Machine` | backstage dressing | 1.99 MB | 6 | Y (1) | prop — backstage room dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] (backstage slot) → deploy lists |
| 111 | `0317_Belt` | backstage dressing | 1.92 MB | 6 | — | prop — backstage room dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] (backstage slot) → deploy lists |
| 112 | `9366_Chain_Lock` | backstage dressing | 1.70 MB | 2 | — | prop — backstage room dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] (backstage slot) → deploy lists |
| 113 | `9270_Heritage_Cup` | backstage dressing | 1.36 MB | 2 | Y (1) | prop — backstage room dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] (backstage slot) → deploy lists |
| 114 | `9467_Bracelet_Pouch` | backstage dressing | 1.19 MB | 2 | Y (2) | prop — backstage room dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] (backstage slot) → deploy lists |
| 115 | `9469_Scattered_Beads` | backstage dressing | 1.11 MB | 2 | — | prop — backstage room dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] (backstage slot) → deploy lists |
| 116 | `9408_Belt_101` | backstage dressing | 923.6 KB | 2 | Y (1) | prop — backstage room dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] (backstage slot) → deploy lists |
| 117 | `9455_Link_Chain` | backstage dressing | 837.0 KB | 2 | Y (1) | prop — backstage room dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] (backstage slot) → deploy lists |
| 118 | `9264_Belt_On_Stand` | backstage dressing | 824.2 KB | 2 | Y (1) | prop — backstage room dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] (backstage slot) → deploy lists |
| 119 | `9459_Wooden_Crate_Medium` | backstage dressing | 783.3 KB | 2 | Y (2) | prop — backstage room dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] (backstage slot) → deploy lists |
| 120 | `9362_Kiana_James_Bag` | backstage dressing | 782.1 KB | 2 | Y (1) | prop — backstage room dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] (backstage slot) → deploy lists |
| 121 | `9458_Wooden_Crate_Large` | backstage dressing | 781.9 KB | 2 | Y (2) | prop — backstage room dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] (backstage slot) → deploy lists |
| 122 | `9305_Game_Controller` | backstage dressing | 775.5 KB | 2 | Y (1) | prop — backstage room dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] (backstage slot) → deploy lists |
| 123 | `9300_Dumpster` | backstage dressing | 736.7 KB | 4 | Y (1) | prop — backstage room dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] (backstage slot) → deploy lists |
| 124 | `9312_Wreath` | backstage dressing | 731.1 KB | 6 | Y (1) | prop — backstage room dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] (backstage slot) → deploy lists |
| 125 | `6059_SID_sign` | crowd/signage | 1.59 MB | 4 | — | prop — crowd/signage dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] (signage/ribbon slot) → deploy lists |
| 126 | `9223_Wacky_Tube_Men_Tall` | crowd/signage | 443.3 KB | 4 | — | prop — crowd/signage dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] (signage/ribbon slot) → deploy lists |
| 127 | `6056_Wacky_Tube_Men_Tall` | crowd/signage | 442.2 KB | 4 | Y (1) | prop — crowd/signage dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] (signage/ribbon slot) → deploy lists |
| 128 | `6057_Wacky_Tube_Men_Low` | crowd/signage | 439.6 KB | 4 | Y (1) | prop — crowd/signage dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] (signage/ribbon slot) → deploy lists |
| 129 | `9224_Wacky_Tube_Men_Low` | crowd/signage | 407.8 KB | 4 | — | prop — crowd/signage dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] (signage/ribbon slot) → deploy lists |
| 130 | `9055_Flag_American` | crowd/signage | 282.7 KB | 2 | — | prop — crowd/signage dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] (signage/ribbon slot) → deploy lists |
| 131 | `6071_Iranian_Flag` | crowd/signage | 243.9 KB | 2 | — | prop — crowd/signage dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] (signage/ribbon slot) → deploy lists |
| 132 | `0047_Pedestrians_Sign` | crowd/signage | 243.1 KB | 2 | Y (1) | prop — crowd/signage dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] (signage/ribbon slot) → deploy lists |
| 133 | `6101_Canadian_Flag_Sim` | crowd/signage | 242.0 KB | 2 | Y (1) | prop — crowd/signage dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] (signage/ribbon slot) → deploy lists |
| 134 | `2648_US_flag` | crowd/signage | 241.6 KB | 2 | Y (2) | prop — crowd/signage dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] (signage/ribbon slot) → deploy lists |
| 135 | `9265_Wet_Floor_Sign` | crowd/signage | 140.6 KB | 2 | Y (1) | prop — crowd/signage dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] (signage/ribbon slot) → deploy lists |
| 136 | `9233_WCW_Nitro` | crowd/signage | 106.3 KB | 2 | — | prop — crowd/signage dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] (signage/ribbon slot) → deploy lists |
| 137 | `9255_Promo_Logo` | crowd/signage | 39.1 KB | 4 | — | prop — crowd/signage dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] (signage/ribbon slot) → deploy lists |
| 138 | `2929_Chase_U_Flag` | crowd/signage | 38.4 KB | 2 | — | prop — crowd/signage dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] (signage/ribbon slot) → deploy lists |
| 139 | `9354_Large_Sign` | crowd/signage | 20.1 KB | 2 | Y (1) | prop — crowd/signage dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] (signage/ribbon slot) → deploy lists |
| 140 | `6090_Placard` | crowd/signage | 13.5 KB | 2 | Y (1) | prop — crowd/signage dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] (signage/ribbon slot) → deploy lists |
| 141 | `4322_Stop_Sign` | crowd/signage | 13.4 KB | 2 | Y (2) | prop — crowd/signage dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] (signage/ribbon slot) → deploy lists |
| 142 | `9363_Crowd_Sign` | crowd/signage | 2.8 KB | 2 | — | prop — crowd/signage dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] (signage/ribbon slot) → deploy lists |
| 143 | `9360_Mutiny_Sign` | crowd/signage | 2.7 KB | 2 | Y (1) | prop — crowd/signage dressing | mcd2glb → GLB → arena_parts_2k.ts Props[] (signage/ribbon slot) → deploy lists |
| 144 | `6014_Tyler_Breeze_shelfie_stick_with_phone` | weapon | 3.79 MB | 6 | Y (1) | weapon (BANNON_WEAPONS) | mcd2glb → GLB → BANNON_WEAPONS entry + Rapier collider (rebuild, do not ship .hkt) → under-ring slot → deploy lists |
| 145 | `4411_Table_Mocap` | weapon | 1.90 MB | 2 | Y (3) | weapon (BANNON_WEAPONS) | mcd2glb → GLB → BANNON_WEAPONS entry + Rapier collider (rebuild, do not ship .hkt) → under-ring slot → deploy lists |
| 146 | `4410_Stackable_Table` | weapon | 1.67 MB | 2 | Y (3) | weapon (BANNON_WEAPONS) | mcd2glb → GLB → BANNON_WEAPONS entry + Rapier collider (rebuild, do not ship .hkt) → under-ring slot → deploy lists |
| 147 | `9437_Time_Bomb` | weapon | 1.61 MB | 9 | Y (1) | weapon (BANNON_WEAPONS) | mcd2glb → GLB → BANNON_WEAPONS entry + Rapier collider (rebuild, do not ship .hkt) → under-ring slot → deploy lists |
| 148 | `4100_Kendo_Stick_Mocap` | weapon | 1.07 MB | 2 | Y (3) | weapon (BANNON_WEAPONS) | mcd2glb → GLB → BANNON_WEAPONS entry + Rapier collider (rebuild, do not ship .hkt) → under-ring slot → deploy lists |
| 149 | `9326_Ladder_Orange` | weapon | 979.4 KB | 2 | Y (2) | weapon (BANNON_WEAPONS) | mcd2glb → GLB → BANNON_WEAPONS entry + Rapier collider (rebuild, do not ship .hkt) → under-ring slot → deploy lists |
| 150 | `2952_AlbaF_Staff` | weapon | 948.9 KB | 2 | Y (1) | weapon (BANNON_WEAPONS) | mcd2glb → GLB → BANNON_WEAPONS entry + Rapier collider (rebuild, do not ship .hkt) → under-ring slot → deploy lists |

### 3a. What the top 150 does NOT include (deliberately)

- **Entrance/costume (242 props):** towels/caps/masks/jackets/outfits per wrestler. Arena-relevant exceptions already in the top 150 via other categories: none — but for tron/stage dressing, the pick-ups are `2816_Bray_Wyatt_Lantern`, `9171_Fiend_Lantern`, `2071_Taker_hat`, scepters/swords (`2666/2667/2675`, `2674_DM_Sword`), `0308_Shader_Ball` (dev — do not use).
- **Vehicle part dirs (21):** `6434–6451` Sedan/SedanAlt doors/hoods/trunks/glass + `6455/6456/6458/6459` Ambulance doors/lights/backseat are *parts* of the base vehicles, not standalone props — convert the base (`6433/6444_Sedan_Base`, `6454_Ambulance`) and take parts from the same conversion. They are in the §4 vehicle table, not the top 150.
- **Duplicate variants:** `2502/2503` (convertible static/collision), `2065/2066` (HIAC twin meshes, near-identical sizes), `6056/6057` vs `9223/9224` (tube men, two id ranges), `4400–4409` announcer-table year variants — convert one per look, not every id.

## 4. Full catalogue — all 819 props, by category

`.mcd` = deduped mesh size (largest entry per filename). `Tex` lists `.dds` basenames (first 6 + count). `.hkt` = Havok collision present (count). `Hidden?` per the §0 definition.

### 4.1 cage/structure (32)

| Dir | .mcd | Tex (basenames) | .hkt | Hidden? |
|---|---|---|---:|---|
| `6312_Elimination_Chamber2017` | 12.38 MB | MLight16_color.dds, MLight16_nrm.dds, alumi_color.dds, alumi_nrm.dds, bk_panel_color.dds, chamb01_color.dds (+16 more) | — | hidden |
| `2067_Hell_in_the_Cell_Rust` | 9.23 MB | CAmi_color.dds, CAmi_nrm.dds, CFlame_color.dds, CFlame_f_nrm.dds, CFlame_nrm.dds, Truss_color.dds (+1 more) | — | hidden |
| `2066_Hell_in_the_Cell_Classic` | 7.23 MB | CAmi_color.dds, CAmi_nrm.dds, CFlame_color.dds, CFlame_nrm.dds | — | hidden |
| `2065_Hell_in_the_Cell` | 7.23 MB | CAmi_color.dds, CAmi_nrm.dds, CFlame_color.dds, CFlame_nrm.dds | — | hidden |
| `6315_Chamber2017_Game` | 4.25 MB | alumi_color.dds, alumi_nrm.dds, bk_panel_color.dds, chamb01_color.dds, chamb01_nrm.dds, flat_nrm.dds (+8 more) | — | hidden |
| `2080_Wargames_Cage` | 3.08 MB | CAmi_color.dds, CAmi_nrm.dds, CFlame_01_color.dds, CFlame_02_color.dds, CFlame_nrm.dds, Truss_color.dds (+5 more) | — | hidden |
| `9288_Large_Cage` | 2.98 MB | CAmi_color.dds, CAmi_nrm.dds, CFlame_01_color.dds, CFlame_02_color.dds, CFlame_nrm.dds, Truss_color.dds (+6 more) | Y (1) | hidden |
| `2064_Real_size_Steel_Cage` | 2.19 MB | cami_color.dds, cami_nrm.dds, cflame_01_color.dds, cflame_02_color.dds, default_nrm.dds, truss_color.dds (+1 more) | — | hidden |
| `2511_Elimination_Chamber` | 1.80 MB | ar_stair1_color.dds, ar_stair1_nrm.dds, chamb01_color.dds, chamb01_nrm.dds, chamb03_color.dds, chamb03_nrm.dds (+8 more) | — | hidden |
| `2818_Elimination_Chamber_with_stair` | 1.79 MB | ar_stair1_color.dds, ar_stair1_nrm.dds, chamb01_color.dds, chamb01_nrm.dds, chamb03_color.dds, chamb03_nrm.dds (+8 more) | — | hidden |
| `6316_Chamber2017_Pod` | 1.44 MB | bk_panel_color.dds, flat_nrm.dds, lb_glass_color.dds, lb_glass_nrm.dds, metal_color.dds, metal_nrm.dds | — | hidden |
| `6030_Austin_GlassWall` | 1.31 MB | Fleet_seat_color.dds, Fleet_seat_nrm.dds, Light_Bar_color.dds, Light_Bar_nrm.dds, SS98_logo2_color.dds, ar_curtain_color.dds (+15 more) | — | hidden |
| `9338_Riser` | 589.5 KB | riser_color.dds, riser_nrm.dds | Y (1) | hidden |
| `9465_Container_Shipping_Doors` | 569.1 KB | Container_Shipping_color.dds, Container_Shipping_nrm.dds | Y (1) | hidden |
| `9435_Shark_Cage` | 282.9 KB | cage_color.dds, cage_nrm.dds | Y (1) | hidden |
| `6029_Survivor_Series_Gate` | 260.1 KB | Fleet_seat_color.dds, Fleet_seat_nrm.dds, SS96_Door_color.dds, SS96_Door_nrm.dds, flat_nrm.dds, gallery_color.dds (+5 more) | — | hidden |
| `6349_Metal_Support_Scaffold` | 241.7 KB | Scaffold_color.dds, Scaffold_nrm.dds | — | hidden |
| `9121_Candle_Wall` | 232.7 KB | Candle_Wall_color.dds, Candle_Wall_emissive.dds, Candle_Wall_nrm.dds | Y (2) | hidden |
| `9383_Chain_Link_Fence` | 186.3 KB | CAmi_color.dds, CAmi_nrm.dds, CFlame_01_color.dds, CFlame_nrm.dds, Truss_color.dds, Truss_nrm.dds | Y (2) | hidden |
| `9285_Small_Cage_02` | 182.3 KB | Small_Cage_02_color.dds, Small_Cage_02_nrm.dds | — | hidden |
| `9284_Small_Cage_01` | 182.3 KB | Small_Cage_color.dds, Small_Cage_nrm.dds | — | hidden |
| `2925_SM_Entrance_Lift` | 139.6 KB | Lift_color.dds, Lift_nrm.dds | — | hidden |
| `9318_Hollywood_Star_Entrance_Door` | 104.6 KB | Door_color.dds, Door_nrm.dds | — | hidden |
| `9388_Gate_Arm` | 99.6 KB | Parking_Arm_color.dds, Parking_Arm_nrm.dds | — | hidden |
| `9248_Garage_Door` | 66.8 KB | design_color.dds, design_nrm.dds | Y (2) | hidden |
| `2926_BL_Platform` | 20.7 KB | Platform_color.dds, Platform_nrm.dds | — | hidden |
| `9310_Elevator` | 4.6 KB | elevatorB_color.dds, elevator_nrm.dds | Y (1) | hidden |
| `9468_Elevator_Doors_Scrapyard` | 4.6 KB | elevatorB1_color.dds, elevatorB1_nrm.dds | Y (1) | hidden |
| `0193__HIC_Top_CellFrame` | — no .mcd | — | Y (1) | hidden |
| `0194_0195_0196_0197__HIC_Top_SeparateMesh` | — no .mcd | — | Y (1) | hidden |
| `0199__HIC_Door_Frame` | — no .mcd | — | Y (1) | hidden |
| `0200_0201_0202_203__HIC_Break_Fence0` | — no .mcd | — | Y (1) | hidden |

### 4.2 ring piece (14)

| Dir | .mcd | Tex (basenames) | .hkt | Hidden? |
|---|---|---|---:|---|
| `0032_silver_stair` | 444.1 KB | ar_stair1_color.dds, ar_stair1_nrm.dds | Y (2) | creator-known |
| `0034_silver_lower_berth_stair` | 255.1 KB | ar_stair1_color.dds, ar_stair1_nrm.dds | Y (2) | creator-known |
| `0158_Tag_Rope` | 250.5 KB | rope_color.dds, rope_nrm.dds | — | hidden |
| `6081_Rope_And_Cowbell` | 239.4 KB | Cowbell_color.dds, Cowbell_nrm.dds | — | hidden |
| `0033_silver_upper_stair` | 187.0 KB | ar_stair1_color.dds, ar_stair1_nrm.dds | Y (1) | creator-known |
| `9231_Apron` | 147.1 KB | Under_Ring_color.dds, Under_Ring_nrm.dds, apron_01_color.dds, apron_01_nrm.dds | — | hidden |
| `9331_Turnbuckle_Cover` | 81.1 KB | Cover_color.dds, Cover_nrm.dds, Foam_padding_color.dds, Foam_padding_nrm.dds, Turnbuckle_Cover_color.dds, Turnbuckle_Cover_nrm.dds | Y (1) | hidden |
| `9434_Rappel_Rope` | 67.0 KB | rope_color.dds, rope_nrm.dds | Y (1) | hidden |
| `0003_Ringbell` | 42.1 KB | 1030_bell_color.dds, 1030_bell_nrm.dds | — | creator-known |
| `9323_Ringbell_blue` | 42.1 KB | 1030_bell_color.dds, 1030_bell_nrm.dds | — | hidden |
| `9324_Ringbell_black` | 42.1 KB | 1030_bell_color.dds, 1030_bell_nrm.dds | — | hidden |
| `9325_Ringbell_Black_Blue` | 42.1 KB | 1030_bell_color.dds, 1030_bell_nrm.dds | — | hidden |
| `9449_Hole_In_Ring_Mat` | 35.7 KB | floor_color.dds, floor_nrm.dds | Y (1) | hidden |
| `9286_Stairs` | 25.8 KB | Alum_Brushed_color.dds, Alum_Brushed_nrm.dds, Rubber_01_color.dds, Rubber_01_nrm.dds | Y (1) | hidden |

### 4.3 arena furniture (88)

| Dir | .mcd | Tex (basenames) | .hkt | Hidden? |
|---|---|---|---:|---|
| `6058_Arena_Seats` | 45.59 MB | Ad_4x1_01_color.dds, Ad_4x1_02_color.dds, Ad_4x1_04_color.dds, EXIT_color.dds, Fleet_seat_color.dds, Fleet_seat_nrm.dds (+28 more) | — | hidden |
| `9234_Balloon_Arch` | 5.04 MB | Balloon_Arch_color.dds, Balloon_Arch_nrm.dds | — | hidden |
| `9213_4k_Camera_01b` | 1.91 MB | 4K_Camera_01a_color.dds, 4K_Camera_01a_nrm.dds | Y (1) | hidden |
| `9235_Balloon_Pillar` | 1.74 MB | Balloon_Pillar_color.dds, Balloon_Pillar_nrm.dds | — | hidden |
| `9271_Light_Rig` | 1.35 MB | Light_Rig_color.dds, Light_Rig_nrm.dds, Stage_Lights_01a_color.dds, Stage_Lights_01a_nrm.dds | Y (1) | hidden |
| `9289_Light_Rig_Light` | 1.23 MB | Stage_Lights_01a_color.dds, Stage_Lights_01a_nrm.dds | Y (1) | hidden |
| `9250_Light_Stand` | 1.19 MB | LightStand_01a_color.dds, LightStand_01a_nrm.dds | Y (1) | hidden |
| `9282_Search_Light` | 1.18 MB | Search_Light_Trailer_color.dds, Search_Light_Trailer_nrm.dds, Search_Light_Wheels_color.dds, Search_Light_Wheels_nrm.dds, Searchlight_color.dds, Searchlight_nrm.dds | Y (1) | hidden |
| `4406_Massage_Table` | 1.04 MB | design_color.dds, design_nrm.dds | Y (2) | hidden |
| `9251_Production_Light` | 962.5 KB | Production_Light_color.dds, Production_Light_emissive.dds, Production_Light_nrm.dds | Y (1) | hidden |
| `9373_Park_Bench` | 961.3 KB | Park_Bench_color.dds, Park_Bench_nrm.dds | Y (2) | hidden |
| `9304_Wedding_Bower` | 888.6 KB | Bower_color.dds, Bower_nrm.dds, Wedding_Bower_Flower_color.dds, Wedding_Bower_Flower_nrm.dds, Wedding_Bower_Leaf_color.dds, Wedding_Bower_Leaf_nrm.dds | Y (1) | hidden |
| `9293_Chair_Podcast` | 804.6 KB | chair_podcast_01_color.dds, chair_podcast_01_nrm.dds | Y (1) | hidden |
| `9365_Lexis_King_Throne` | 764.9 KB | Throne_color.dds, Throne_nrm.dds | — | hidden |
| `4407_AT_22` | 626.8 KB | ji_bl_color.dds, ji_bl_nrm.dds, ji_desk_color.dds, ji_desk_nrm.dds, ji_meta_color.dds, ji_meta_nrm.dds (+2 more) | Y (2) | creator-known |
| `0013_Cart` | 597.9 KB | Cart02_color.dds, Cart02_nrm.dds, cart_sheet_color.dds, cart_sheet_nrm.dds | Y (1) | hidden |
| `2794_Blake_Monroe_Vanity` | 580.5 KB | Mirror_nrm.dds, Vanity_color.dds, Vanity_emissive.dds, Vanity_nrm.dds | Y (1) | hidden |
| `9462_Rey_Fenix_Pyro_Stand` | 568.8 KB | pyro_color.dds, pyro_nrm.dds | Y (1) | hidden |
| `0006_Announcer_Table` | 534.1 KB | ji_bl_color.dds, ji_bl_nrm.dds, ji_desk_color.dds, ji_desk_nrm.dds, ji_meta_color.dds, ji_meta_nrm.dds (+2 more) | Y (3) | creator-known |
| `4400_Announcer_Table_19` | 533.8 KB | ji_bl_color.dds, ji_bl_nrm.dds, ji_desk_color.dds, ji_desk_nrm.dds, ji_meta_color.dds, ji_meta_nrm.dds (+2 more) | Y (2) | creator-known |
| `9386_Arcade_Machine_Raze` | 520.0 KB | ArcadeCabinet_02_color.dds, ArcadeCabinet_02_nrm.dds, ArcadeCabinet_02_screen_color.dds, design_color.dds, design_nrm.dds, glass_color.dds (+1 more) | Y (1) | hidden |
| `9311_Comfortable_Chair` | 501.6 KB | Chair_b_color.dds, Chair_nrm.dds, ji_chair_color.dds, ji_chair_nrm.dds | Y (1) | hidden |
| `0012_Commentators_chair` | 466.3 KB | ji_chair_color.dds, ji_chair_nrm.dds | — | hidden |
| `6009_DX_pyro_cannons` | 453.6 KB | Pyros_color.dds, Pyros_nrm.dds | Y (2) | hidden |
| `9416_Penta_Pyro_Stand` | 452.4 KB | pyro_color.dds, pyro_nrm.dds | — | hidden |
| `9422_Announcer_Table_WM41` | 449.1 KB | table_curved_color.dds, table_curved_emissive.dds, table_curved_nrm.dds, table_curveda4ee95fa_nrm.dds | Y (2) | hidden |
| `6504_Damians_Chair` | 411.8 KB | design_color.dds, design_nrm.dds | Y (3) | hidden |
| `9343_Throne` | 326.7 KB | 9343_Throne_color.dds, 9343_Throne_nrm.dds | Y (1) | hidden |
| `9003_Treasure_Chest` | 325.7 KB | Treasure_Chest_color.dds, Treasure_Chest_nrm.dds | Y (2) | hidden |
| `9350_Arcade_Machine` | 294.3 KB | ArcadeCabinet_05_color.dds, ArcadeCabinet_05_nrm.dds | Y (1) | hidden |
| `9345_Cauldron` | 246.7 KB | Cauldron_color.dds, Cauldron_nrm.dds | Y (1) | hidden |
| `0112_InterviewTV` | 228.9 KB | Monitor_Promo_color.dds, Monitor_Promo_nrm.dds, design_color.dds | Y (1) | hidden |
| `9290_Fog_Cannon` | 210.0 KB | Fog_Cannon_color.dds, Fog_Cannon_nrm.dds | Y (1) | hidden |
| `9456_Chair_Stool` | 209.2 KB | stool_color.dds, stool_nrm.dds | Y (1) | hidden |
| `9237_Handrail_A` | 203.5 KB | Handrail_color.dds, Handrail_nrm.dds | Y (2) | hidden |
| `6050_Kane_Ring_Pyro` | 198.9 KB | Kane_Ring_Pyro_color.dds, Kane_Ring_Pyro_nrm.dds | — | hidden |
| `9369_Office_Chair` | 198.9 KB | Chair_Lobby_Red_colorc.dds, Chair_Lobby_Red_nrm.dds, Metal_Brushed_01_color.dds, Metal_Brushed_01_nrm.dds | — | hidden |
| `6070_Goldberg_Pyro_Cannons` | 195.4 KB | 6070_color.dds, 6070_nrm.dds | — | hidden |
| `9342_Fog_Machine` | 177.4 KB | fog_machine_color.dds, fog_machine_nrm.dds | Y (1) | hidden |
| `4403_AT_Classic` | 169.3 KB | ji_classic_color.dds, ji_classic_nrm.dds | Y (2) | hidden |
| `9108_Pyro_Cannon` | 167.8 KB | Pyro_Cannon_color.dds, Pyro_Cannon_nrm.dds | Y (2) | hidden |
| `9321_Bench` | 150.8 KB | WorkBench_color.dds, WorkBench_nrm.dds | Y (1) | hidden |
| `9315_Padded_Chair` | 146.0 KB | 9315_Padded_Chair_color.dds, 9315_Padded_Chair_nrm.dds | Y (1) | hidden |
| `9370_Shelf` | 141.1 KB | Metal_Shelf_color.dds, Metal_Shelf_nrm.dds | Y (2) | hidden |
| `4003_Torch` | 140.2 KB | Torch_color.dds, Torch_emissive.dds, Torch_nrm.dds | Y (2) | hidden |
| `6361_Miz_TV_Setup` | 139.1 KB | Miz_TV_set_color.dds, Miz_TV_set_nrm.dds | — | hidden |
| `9105_Director_Chair` | 139.0 KB | Director_Chair_color.dds, Director_Chair_nrm.dds | Y (1) | hidden |
| `9451_Chair_Open` | 134.3 KB | chair_color.dds, chair_nrm.dds | Y (1) | hidden |
| `9238_Handrail_B` | 134.2 KB | Handrail_color.dds, Handrail_nrm.dds | Y (2) | hidden |
| `6327_Mini_Trampoline` | 130.7 KB | trampoline_color.dds, trampoline_nrm.dds | Y (2) | hidden |
| `9322_Stool` | 118.3 KB | Stool_color.dds, Stool_nrm.dds | Y (1) | hidden |
| `9188_Tall_Barstool` | 116.7 KB | Tall_Barstool_color.dds, Tall_Barstool_nrm.dds | Y (2) | hidden |
| `0007_Announcer_Table_Cover` | 112.9 KB | ji_mon_color.dds, ji_mon_nrm.dds, ji_top_bl_color.dds, ji_top_bl_nrm.dds, ji_top_color.dds, ji_top_nrm.dds | Y (2) | creator-known |
| `9297_Monitor` | 111.6 KB | Monitor_color.dds, Monitor_nrm.dds, Screen_color.dds, default_nrm.dds | Y (1) | hidden |
| `9313_Easel` | 109.1 KB | Easel_color.dds, Easel_nrm.dds, Wedding_Bower_Flower_color.dds, Wedding_Bower_Flower_nrm.dds, Wedding_Bower_Leaf_color.dds, Wedding_Bower_Leaf_nrm.dds (+2 more) | Y (1) | hidden |
| `9134_Disco_Ball` | 108.4 KB | Disco_Ball_color.dds, Disco_Ball_nrm.dds | Y (2) | hidden |
| `9346_Glass_Case` | 98.6 KB | Stand_color.dds, Stand_nrm.dds | Y (2) | hidden |
| `0099_Camera` | 96.1 KB | Light_color.dds, Light_nrm.dds, camera_color.dds, camera_nrm.dds | Y (1) | hidden |
| `9239_Handrail_C` | 93.8 KB | Handrail_color.dds, Handrail_nrm.dds | Y (2) | hidden |
| `9424_Mic_Tripod` | 84.4 KB | Tripod_color.dds, Tripod_nrm.dds | Y (1) | hidden |
| `2722_CA_Curtain` | 83.6 KB | CA_Curtain_color.dds, CA_Curtain_nrm.dds | — | hidden |
| `4409_AT_Monitor_22` | 81.7 KB | ji_mon_color.dds, ji_mon_nrm.dds | Y (1) | creator-known |
| `9274_Podcast_Desk` | 73.0 KB | Podcast_Desk_color.dds, Podcast_Desk_nrm.dds | Y (1) | hidden |
| `9319_Applause_Button` | 72.9 KB | Button_color.dds, Button_nrm.dds | — | hidden |
| `2704_MOB_Chair` | 71.9 KB | MOB_Chair_color.dds, MOB_Chair_nrm.dds | — | hidden |
| `9404_Announcer_Table` | 67.3 KB | table835789b6_nrm.dds, table_color.dds, table_emissive.dds, table_nrm.dds | Y (2) | hidden |
| `9409_Announcer_Table` | 67.3 KB | table_color.dds, table_emissive.dds, table_nrm.dds | Y (2) | hidden |
| `2703_MOB_Table` | 65.6 KB | MOB_Table_color.dds, MOB_Table_nrm.dds | — | hidden |
| `9450_Camera` | 63.2 KB | Camera_color.dds, Camera_nrm.dds | Y (1) | hidden |
| `9283_Bar_Stool` | 62.7 KB | Bar_Stool_color.dds, Bar_Stool_nrm.dds | Y (1) | hidden |
| `6362_stool` | 62.6 KB | Stool_nrm.dds, stool_color.dds | — | hidden |
| `6041_Blayze_Pyro` | 61.5 KB | Blayze_Pyro_color.dds, Blayze_Pyro_nrm.dds | — | hidden |
| `2795_Blake_Monroe_Stool` | 61.1 KB | Stool_color.dds, Stool_nrm.dds | Y (1) | hidden |
| `9280_Microphone_Boom_Arm` | 41.0 KB | default_nrm.dds | Y (1) | hidden |
| `9292_Search_Light_Glass` | 38.4 KB | Search_Light_Glass_color.dds, Search_Light_Glass_nrm.dds | Y (2) | hidden |
| `9344_Podium` | 35.1 KB | Podium_color.dds, Podium_emissive.dds, Podium_nrm.dds | Y (1) | hidden |
| `9341_Button` | 33.6 KB | button_color.dds, button_nrm.dds | Y (1) | hidden |
| `9423_AT_Cover_WM41` | 32.9 KB | cover_curved_color.dds, cover_curved_emissive.dds, cover_curved_nrm.dds, cover_curvedb2e17799_nrm.dds | Y (1) | hidden |
| `4401_AT_Cover_19` | 31.5 KB | ji_top_bl_color.dds, ji_top_bl_nrm.dds, ji_top_color.dds, ji_top_nrm.dds | Y (1) | hidden |
| `4408_AT_Cover_22` | 31.4 KB | ji_top_bl_color.dds, ji_top_bl_nrm.dds, ji_top_color.dds, ji_top_nrm.dds | Y (1) | creator-known |
| `4417_AT_Cover_25` | 31.4 KB | ji_top_bl_color.dds, ji_top_bl_nrm.dds, ji_top_color.dds, ji_top_nrm.dds | Y (1) | hidden |
| `4402_AT_Monitor_19` | 27.0 KB | ji_mon_color.dds, ji_mon_nrm.dds | Y (1) | hidden |
| `4405_AT_Monitor_Classic` | 12.9 KB | ji_mon_color.dds, ji_mon_nrm.dds | Y (1) | hidden |
| `4404_AT_Cover_Classic` | 12.7 KB | ji_top_bl_color.dds, ji_top_bl_nrm.dds, ji_top_color.dds, ji_top_logo_color.dds, ji_top_logo_nrm.dds, ji_top_nrm.dds | Y (1) | hidden |
| `9415_Penta_Pyro_Spinner` | 10.8 KB | pyro_color.dds, pyro_nrm.dds | — | hidden |
| `9387_Pedestal` | 6.9 KB | Stand_color.dds, Stand_nrm.dds | Y (1) | hidden |
| `6093_Turn_Table` | 6.6 KB | Turn_Table_color.dds, Turn_Table_nrm.dds | Y (2) | hidden |
| `9314_Framed_Napkin` | 5.7 KB | Frame_color.dds, Frame_nrm.dds, Glass_Clean_01_color.dds, Glass_Clean_01_nrm.dds | Y (1) | hidden |

### 4.4 backstage dressing (151)

| Dir | .mcd | Tex (basenames) | .hkt | Hidden? |
|---|---|---|---:|---|
| `2754_Goldberg_Backstage` | 7.70 MB | Carpet_01_color.dds, Carpet_01_nrm.dds, Carpet_04_color.dds, Carpet_04_nrm.dds, Ceiling_Pipe_color.dds, Ceiling_Pipe_nrm.dds (+53 more) | — | hidden |
| `9000_Tombstone` | 3.54 MB | Des_Tombstone_color.dds, Des_Tombstone_nrm.dds, Tombstone_color.dds, Tombstone_nrm.dds | Y (3) | hidden |
| `9470_BeadsParticles_in_Bag` | 2.13 MB | beads_color.dds, beads_nrm.dds | — | hidden |
| `9351_Old_Vending_Machine` | 1.99 MB | 9351_Old_Vending_Machine_01_color.dds, 9351_Old_Vending_Machine_01_nrm.dds, 9351_Old_Vending_Machine_02_color.dds, 9351_Old_Vending_Machine_02_nrm.dds, Glass_Thick_03_nrm.dds, Glass_color.dds | Y (1) | hidden |
| `0317_Belt` | 1.92 MB | Belt_color.dds, Belt_nrm.dds, Faceplates_color.dds, Faceplates_nrm.dds, Sideplate_color.dds, Sideplate_nrm.dds | — | hidden |
| `9366_Chain_Lock` | 1.70 MB | cflame_color.dds, cflame_f_nrm.dds | — | hidden |
| `9270_Heritage_Cup` | 1.36 MB | Heritage_Cup_color.dds, Heritage_Cup_nrm.dds | Y (1) | hidden |
| `9467_Bracelet_Pouch` | 1.19 MB | bag_color.dds, bag_nrm.dds | Y (2) | hidden |
| `9469_Scattered_Beads` | 1.11 MB | beads_color.dds, beads_nrm.dds | — | hidden |
| `9408_Belt_101` | 923.6 KB | belt_color.dds, belt_nrm.dds | Y (1) | hidden |
| `9455_Link_Chain` | 837.0 KB | link_color.dds, link_nrm.dds | Y (1) | hidden |
| `9264_Belt_On_Stand` | 824.2 KB | belt_color.dds, belt_nrm.dds | Y (1) | hidden |
| `9459_Wooden_Crate_Medium` | 783.3 KB | Crate_color.dds, Crate_nrm.dds | Y (2) | hidden |
| `9362_Kiana_James_Bag` | 782.1 KB | 9362_Kiana_James_Bag_color.dds, 9362_Kiana_James_Bag_nrm.dds | Y (1) | hidden |
| `9458_Wooden_Crate_Large` | 781.9 KB | Crate_color.dds, Crate_nrm.dds | Y (2) | hidden |
| `9305_Game_Controller` | 775.5 KB | controller_color.dds, controller_nrm.dds | Y (1) | hidden |
| `9300_Dumpster` | 736.7 KB | dumpster_01_color.dds, dumpster_01_nrm.dds, trash_color.dds, trash_nrm.dds | Y (1) | hidden |
| `9312_Wreath` | 731.1 KB | Wedding_Bower_Flower_color.dds, Wedding_Bower_Flower_nrm.dds, Wedding_Bower_Leaf_color.dds, Wedding_Bower_Leaf_nrm.dds, Wreath_color.dds, Wreath_nrm.dds | Y (1) | hidden |
| `2141_Stretcher` | 725.8 KB | 2141_color.dds, 2141_nrm.dds | — | hidden |
| `6078_Skull` | 671.0 KB | Skull_01_color.dds, Skull_01_nrm.dds, Skull_02_color.dds, Skull_02_nrm.dds, skull_03_color.dds, skull_03_nrm.dds | Y (1) | hidden |
| `9380_Belt_113` | 632.5 KB | belt_color.dds, belt_nrm.dds | Y (1) | hidden |
| `6086_Skull_multiply` | 627.7 KB | Skull_01_color.dds, Skull_01_nrm.dds, Skull_02_color.dds, Skull_02_nrm.dds, Skull_03_color.dds, Skull_03_nrm.dds | Y (2) | hidden |
| `9267_Dumpster` | 623.3 KB | dumpster_01_color.dds, dumpster_01_nrm.dds | Y (1) | hidden |
| `6302_Dusty_Rhodes_Tag_Team_Classic_Trophy` | 614.5 KB | Trophy_color.dds, Trophy_nrm.dds | Y (1) | hidden |
| `9460_Wooden_Crate_Small` | 578.9 KB | Crate_color.dds, Crate_nrm.dds | Y (2) | hidden |
| `2906_TS_Purse` | 571.8 KB | TS_Purse_Fur_color.dds, TS_Purse_Fur_nrm.dds, TS_Purse_Tileable_color.dds, TS_Purse_Tileable_nrm.dds | — | hidden |
| `2731_Boogeymans_Worms` | 563.7 KB | Boogeymans_Worms_color.dds, Boogeymans_Worms_nrm.dds | — | hidden |
| `6510_Abyss_Chain` | 543.7 KB | chain_color.dds, chain_nrm.dds | — | hidden |
| `6344_Dana_Clipboard` | 519.7 KB | Dana_color.dds, Dana_nrm.dds | — | hidden |
| `2924_DH_Trophy` | 510.6 KB | Trophy_color.dds, Trophy_nrm.dds | Y (1) | hidden |
| `6345_Kairi_Ship_Wheel` | 500.6 KB | 6345_color.dds, 6345_nrm.dds | — | hidden |
| `2742_TS_Battle_Royal_Trophy` | 487.1 KB | TS_BattleRoyal_Trophy_color.dds, TS_BattleRoyal_Trophy_nrm.dds | Y (1) | hidden |
| `2793_Alexa_Bliss_Lilly_Doll` | 446.1 KB | Lilly_color.dds, Lilly_nrm.dds | Y (1) | hidden |
| `2791_Kairi_Sanes_Monocular` | 381.5 KB | scope_color.dds, scope_nrm.dds | Y (1) | hidden |
| `9172_Business_Case` | 376.4 KB | Business_Case_color.dds, Business_Case_nrm.dds | Y (2) | hidden |
| `9232_Belt_Stand` | 375.1 KB | Belt_Stand_Alpha_color.dds, Belt_Stand_Alpha_nrm.dds, Belt_Stand_color.dds, Belt_Stand_emissive.dds, Belt_Stand_nrm.dds | Y (1) | hidden |
| `9229_Generic_Trophy` | 374.3 KB | Generic_Trophy_color.dds, Generic_Trophy_nrm.dds | — | hidden |
| `9252_Electrical_Bin` | 371.8 KB | Electrical_Bin_color.dds, Electrical_Bin_nrm.dds | Y (1) | hidden |
| `9120_Suitcase_Plain` | 355.7 KB | Suitcase_Plain_color.dds, Suitcase_Plain_nrm.dds | Y (1) | hidden |
| `9119_Suitcase` | 355.7 KB | Suitcase_color.dds, Suitcase_nrm.dds | Y (2) | hidden |
| `9053_Gym_Bag` | 342.3 KB | Gym_Bag_color.dds, Gym_Bag_nrm.dds | Y (2) | hidden |
| `4040_Manikin_Arm` | 341.9 KB | Manikin_Arm_color.dds, Manikin_Arm_nrm.dds | Y (1) | hidden |
| `2771_AB_Lilly` | 340.4 KB | Lilly_color.dds, Lilly_nrm.dds | Y (1) | hidden |
| `0048_Rockin_Chair` | 314.4 KB | Rocking_Chair_color.dds, Rocking_Chair_nrm.dds | Y (2) | hidden |
| `9479_Tarot_Card_Deck` | 305.7 KB | card_9481_color.dds, card_9481_nrm.dds | Y (1) | hidden |
| `9050_Handcuffs` | 302.0 KB | Handcuffs_color.dds, Handcuffs_nrm.dds | Y (2) | hidden |
| `9399_Handcuffs` | 298.7 KB | Handcuffs_color.dds, Handcuffs_nrm.dds | Y (1) | hidden |
| `9303_Amulet` | 291.1 KB | Amulet_color.dds, Amulet_nrm.dds | — | hidden |
| `2708_Slammy_Award` | 284.9 KB | Slammy_Award_color.dds, Slammy_Award_nrm.dds | — | hidden |
| `0162_EquipBox` | 276.4 KB | Flight_Case_nrm.dds, flight_case_color.dds | Y (1) | hidden |
| `4314_Cassette_Tape` | 250.3 KB | Cassette_Tape_color.dds, Cassette_Tape_nrm.dds | Y (2) | hidden |
| `6343_MITB_Senor` | 250.2 KB | MITB_Senor_color.dds, MITB_Senor_nrm.dds | Y (1) | hidden |
| `9372_Ula_Necklace` | 245.6 KB | u_acce_color.dds, u_acce_nrm.dds | Y (1) | hidden |
| `2706_MOB_Flowers` | 235.4 KB | MOB_Flowers_color.dds, MOB_Flowers_nrm.dds | — | hidden |
| `2550_snake` | 231.0 KB | snake_color.dds, snake_nrm.dds | Y (2) | hidden |
| `9268_Bank_Safe` | 181.0 KB | Bank_Safe_color.dds, Bank_Safe_nrm.dds | Y (1) | hidden |
| `9438_Title_Belt_Pedestal` | 173.0 KB | pedestal_color.dds, pedestal_nrm.dds | Y (2) | hidden |
| `2551_snake_bag` | 170.8 KB | snake_bag_color.dds, snake_bag_nrm.dds | Y (1) | hidden |
| `9394_Urn_Broken_Piece_4` | 163.5 KB | urn_color.dds, urn_nrm.dds | Y (1) | hidden |
| `0049_Vending_Machine` | 161.0 KB | design_color.dds, design_emissive.dds, design_nrm.dds | Y (1) | hidden |
| `9403_Minute_Maid_Vending_Machine` | 161.0 KB | design_color.dds, design_emissive.dds, design_nrm.dds | Y (1) | hidden |
| `0160_Attache_Case_Black` | 157.2 KB | mib_case_color.dds, mib_case_nrm.dds | Y (1) | hidden |
| `2709_KK_Hourglass` | 155.9 KB | KK_Hourglass_color.dds, KK_Hourglass_nrm.dds | — | hidden |
| `2845_Duffle_Bag` | 152.7 KB | Duffle_Bag_color.dds, Duffle_Bag_nrm.dds | — | hidden |
| `2909_WC_Pillow` | 141.1 KB | WC_Pillow_color.dds, WC_Pillow_nrm.dds | — | hidden |
| `2728_Boogeymans_Clock` | 141.0 KB | Boogeymans_Clock_color.dds, Boogeymans_Clock_nrm.dds | Y (1) | hidden |
| `6080_Beefcake_Clippers` | 137.3 KB | Beefcake_color.dds, Beefcake_nrm.dds | Y (2) | hidden |
| `6350_Ice_Pack` | 131.6 KB | 6350_color.dds, 6350_nrm.dds | — | hidden |
| `0050_Shock_Soda_Machine` | 130.8 KB | design_color.dds, design_emissive.dds, design_nrm.dds | Y (1) | hidden |
| `9398_Urn_Openable` | 127.5 KB | urn_color.dds, urn_nrm.dds | Y (1) | hidden |
| `2155_urn` | 127.5 KB | urn_color.dds, urn_nrm.dds | Y (1) | hidden |
| `9308_Flowers` | 126.9 KB | Flowers_color.dds, Flowers_nrm.dds, Wedding_Bower_Leaf_color.dds, Wedding_Bower_Leaf_nrm.dds, Wreath_color.dds, Wreath_nrm.dds (+2 more) | Y (1) | hidden |
| `2969_WC_Pillow` | 124.4 KB | WC_Pillow_color.dds, WC_Pillow_nrm.dds | — | hidden |
| `9179_Sword_Stand` | 122.4 KB | Sword_Stand_color.dds, Sword_Stand_nrm.dds | Y (2) | hidden |
| `2913_WC_Pillow` | 122.4 KB | WC_Pillow_color.dds, WC_Pillow_nrm.dds | — | hidden |
| `6082_The_Model_Sprayer` | 119.4 KB | Sprayer_color.dds, Sprayer_nrm.dds | Y (1) | hidden |
| `9287_Lock_Necklace_W` | 118.4 KB | Lock_Necklace_color.dds, Lock_Necklace_nrm.dds | — | hidden |
| `0168_Distribution_Board` | 113.7 KB | distribution_color.dds, distribution_nrm.dds | Y (1) | hidden |
| `9272_Lock_Necklace` | 112.0 KB | Lock_Necklace_color.dds, Lock_Necklace_nrm.dds | Y (1) | hidden |
| `6307_Police_Clipboard` | 110.7 KB | Clipboard_color.dds, Clipboard_nrm.dds | Y (1) | hidden |
| `9368_Belt_Holder` | 110.0 KB | himo01_color.dds, himo01_nrm.dds | — | hidden |
| `9209_Laptop_01a` | 100.4 KB | Laptop_01a_color.dds, Laptop_01a_nrm.dds | Y (1) | hidden |
| `9194_Cardboard_Boxes` | 95.4 KB | Cardboard_Boxes_color.dds, Cardboard_Boxes_nrm.dds | Y (1) | hidden |
| `9276_Hair_Clippers` | 91.2 KB | 9276_Hair_Clippers_color.dds, 9276_Hair_Clippers_nrm.dds | Y (1) | hidden |
| `9457_Handheld_Rag` | 90.4 KB | Rag_color.dds, Rag_nrm.dds | Y (1) | hidden |
| `6338_Aleister_Black_Lifting_Device` | 81.5 KB | Lift_color.dds, Lift_nrm.dds | — | hidden |
| `9273_Neck_Brace` | 81.0 KB | Neck_Brace_color.dds, Neck_Brace_nrm.dds | Y (1) | hidden |
| `6097_Peyton_Royce_Flower` | 77.7 KB | Flower_color.dds, Flower_nrm.dds | Y (1) | hidden |
| `9157_Old_Phone` | 77.0 KB | Old_Phone_color.dds, Old_Phone_emissive.dds, Old_Phone_nrm.dds, default_nrm.dds | Y (2) | hidden |
| `9428_ItemBox` | 76.0 KB | ItemBox_color.dds, ItemBox_nrm.dds | Y (2) | hidden |
| `9320_Magnifying_Glass` | 64.2 KB | Glass_T_color.dds, Glass_T_nrm.dds, Magnifying_Glass_color.dds, Magnifying_Glass_nrm.dds | — | hidden |
| `6015_Film_Clapboard` | 63.5 KB | 6015_color.dds, 6015_nrm.dds | Y (2) | hidden |
| `9307_Slate` | 61.0 KB | Slate_color.dds, Slate_nrm.dds | — | hidden |
| `9391_Urn_Broken_Piece_1` | 59.9 KB | urn_color.dds, urn_nrm.dds | Y (1) | hidden |
| `9421_Jar_Fire_Fly` | 56.6 KB | cap_color.dds, cap_nrm.dds | — | hidden |
| `2560_Money_in_the_Bank_hook_and_line` | 55.8 KB | mib_hk_rop2_a_color.dds, mib_hk_rop2_nrm.dds | — | hidden |
| `0094_Contract` | 55.2 KB | Clip_color.dds, Clip_nrm.dds, board_color.dds, board_nrm.dds | Y (2) | hidden |
| `9279_VHS_Tape` | 52.8 KB | VHS_Tape_color.dds, VHS_Tape_nrm.dds | Y (1) | hidden |
| `9150_Game_Box` | 52.3 KB | Game_Box_color.dds, Game_Box_nrm.dds | Y (2) | hidden |
| `2743_GG_Rose` | 50.5 KB | GG_Flower_color.dds, GG_Flower_nrm.dds | Y (1) | hidden |
| `9149_Cyber_Calculator` | 49.1 KB | Cyber_Calculator_color.dds, Cyber_Calculator_emissive.dds, Cyber_Calculator_nrm.dds | Y (2) | hidden |
| `9210_Tablet_01b` | 44.0 KB | Tablet_01a_color.dds, Tablet_01a_nrm.dds | Y (2) | hidden |
| `9263_Tablet_01c` | 44.0 KB | Tablet_01a_color.dds, Tablet_01a_emissive.dds, Tablet_01a_nrm.dds | Y (1) | hidden |
| `9260_Box_B` | 43.3 KB | Cardboard_Boxes_color.dds, Cardboard_Boxes_nrm.dds | Y (1) | hidden |
| `9393_Urn_Broken_Piece_3` | 41.7 KB | urn_color.dds, urn_nrm.dds | Y (1) | hidden |
| `9357_Medium_Box` | 39.7 KB | default_color.dds, default_nrm.dds | Y (2) | hidden |
| `9167_Black_Pen` | 38.7 KB | Black_Pen_color.dds, Black_Pen_nrm.dds | Y (2) | hidden |
| `9400_The_Rock_Bull_Flame` | 31.0 KB | Bull_color.dds, Bull_nrm.dds | — | hidden |
| `0070_Laptop` | 29.4 KB | laptop_PC_color.dds, laptop_PC_nrm.dds | Y (2) | hidden |
| `2739_AT_Cell_Phone` | 28.6 KB | AT_Cell_Phone_color.dds, AT_Cell_Phone_nrm.dds | Y (1) | hidden |
| `2470_Cell_Phone` | 28.6 KB | selfie_phone_color.dds, selfie_phone_emissive.dds, selfie_phone_nrm.dds | — | hidden |
| `9247_Cell_Phone_Cracked` | 28.6 KB | Phone_color.dds, Phone_nrm.dds | — | hidden |
| `9098_Folded_Paper` | 28.4 KB | Folded_Paper_color.dds, Folded_Paper_nrm.dds | — | hidden |
| `9392_Urn_Broken_Piece_2` | 28.0 KB | urn_color.dds, urn_nrm.dds | Y (1) | hidden |
| `9261_Box_C` | 27.1 KB | Cardboard_Boxes_color.dds, Cardboard_Boxes_nrm.dds | Y (1) | hidden |
| `9259_Box_A` | 26.9 KB | Cardboard_Boxes_color.dds, Cardboard_Boxes_nrm.dds | Y (1) | hidden |
| `9356_Large_Box` | 25.3 KB | default_color.dds, default_nrm.dds | Y (2) | hidden |
| `9443_Medallion_Temple_of_the_Ancestors` | 24.9 KB | med_color.dds, med_nrm.dds | Y (1) | hidden |
| `9444_Medallion_Deadlands` | 24.9 KB | medallion_color.dds, medallion_nrm.dds | Y (1) | hidden |
| `9442_Medallion_Hero_HQ` | 24.9 KB | Hero_color.dds, Hero_nrm.dds | Y (1) | hidden |
| `9445_Medallion_Arcade_of_Tomorrow` | 24.9 KB | med_color.dds, med_nrm.dds | Y (1) | hidden |
| `9396_Small_Box` | 24.5 KB | box_color.dds, box_nrm.dds | Y (1) | hidden |
| `9087_Script` | 23.7 KB | Script_color.dds, Script_nrm.dds | Y (2) | hidden |
| `9487_Orb` | 23.3 KB | orb_color.dds, orb_nrm.dds | Y (1) | hidden |
| `2908_AC_Paper` | 22.4 KB | AC_Paper_color.dds, AC_Paper_nrm.dds | Y (1) | hidden |
| `9348_Tripwire` | 20.6 KB | Tripwire_color.dds, Tripwire_nrm.dds | Y (1) | hidden |
| `6091_Holder` | 19.3 KB | holder_color.dds, holder_nrm.dds | Y (1) | hidden |
| `9452_Bracelet_Bead_Star` | 18.6 KB | beads_color.dds, beads_nrm.dds | Y (1) | hidden |
| `0075_Desk_Light` | 18.0 KB | Light_color.dds, Light_nrm.dds | Y (1) | hidden |
| `2752_bunch_of_Money` | 15.7 KB | dollar_color.dds, dollar_nrm.dds | Y (2) | hidden |
| `9454_Bracelet_Bead_Circle` | 15.3 KB | beads_color.dds, beads_nrm.dds | Y (1) | hidden |
| `9358_Small_Box` | 14.6 KB | default_color.dds, default_nrm.dds | Y (2) | hidden |
| `6051_Magic_Stone` | 14.5 KB | 6051_color.dds, 6051_nrm.dds | — | hidden |
| `0115_Distribution_Board` | 14.3 KB | distribution_color.dds, distribution_nrm.dds | Y (2) | hidden |
| `9159_Four_Fold_Paper` | 14.1 KB | Four_Fold_Paper_color.dds, Four_Fold_Paper_nrm.dds | Y (1) | hidden |
| `9359_XSmall_Box` | 12.6 KB | default_color.dds, default_nrm.dds | Y (2) | hidden |
| `9405_Medallion` | 11.6 KB | medallion_color.dds, medallion_nrm.dds | Y (1) | hidden |
| `9355_Tall_box` | 9.8 KB | default_color.dds, default_nrm.dds | Y (2) | hidden |
| `9453_Bracelet_Bead_Square` | 7.7 KB | beads_color.dds, beads_nrm.dds | Y (1) | hidden |
| `9110_List_2029` | 7.6 KB | List_2029_color.dds, List_2029_nrm.dds, default_nrm.dds | Y (2) | hidden |
| `9111_List_2023` | 7.6 KB | List_2023_color.dds, List_2023_nrm.dds | Y (2) | hidden |
| `2947_Sandman_Blood` | 7.5 KB | headprop_color.dds, headprop_nrm.dds | — | hidden |
| `9486_Picture_Frame` | 7.0 KB | picture_frame_color.dds, picture_frame_nrm.dds | Y (1) | hidden |
| `2751_bunch_of_Money` | 7.0 KB | dollar_color.dds, dollar_nrm.dds | Y (2) | hidden |
| `9446_Tarot_Card` | 4.9 KB | card_color.dds, card_nrm.dds | Y (1) | hidden |
| `9480_Tarot_Card_HangedMan` | 4.9 KB | card_color.dds, card_nrm.dds | Y (1) | hidden |
| `9481_Tarot_Card_Hierophant` | 4.9 KB | card_color.dds, card_nrm.dds | Y (1) | hidden |
| `9482_Tarot_Card_Justice` | 4.9 KB | card_color.dds, card_nrm.dds | Y (1) | hidden |
| `9483_Tarot_Card_Moon` | 4.9 KB | card_color.dds, card_nrm.dds | Y (1) | hidden |
| `9484_Tarot_Card_Temperance` | 4.9 KB | card_color.dds, card_nrm.dds | Y (1) | hidden |
| `9485_Tarot_Card_Tower` | 4.9 KB | card_color.dds, card_nrm.dds | Y (1) | hidden |

### 4.5 vehicle (59)

| Dir | .mcd | Tex (basenames) | .hkt | Hidden? |
|---|---|---|---:|---|
| `9361_Truck_316` | 12.11 MB | 9361_Truck_316_Alphas_color.dds, 9361_Truck_316_Alphas_nrm.dds, 9361_Truck_316_Body_and_interior_color.dds, 9361_Truck_316_Body_and_interior_nrm.dds, 9361_Truck_316_Tire_color.dds, 9361_Truck_316_Tire_nrm.dds (+3 more) | Y (2) | hidden |
| `9301_M4_Tank` | 4.33 MB | Tank_Acc_color.dds, Tank_Acc_nrm.dds, Tank_Alpha_color.dds, Tank_Alpha_nrm.dds, Tank_Body_color.dds, Tank_Body_nrm.dds (+4 more) | Y (1) | hidden |
| `2501_Eddie_Guerrero_Convertible` | 3.35 MB | V_Shadow_color.dds, V_Shadow_nrm.dds, lrider_00_color.dds, lrider_00_nrm.dds, lrider_color.dds, lrider_gl_color.dds (+2 more) | Y (2) | hidden |
| `2502_EG_Convertible_Static` | 3.35 MB | V_Shadow_color.dds, V_Shadow_nrm.dds, lrider_00_color.dds, lrider_00_nrm.dds, lrider_color.dds, lrider_gl_color.dds (+2 more) | Y (1) | hidden |
| `2503_EG_BS_Collision` | 3.35 MB | V_Shadow_color.dds, V_Shadow_nrm.dds, lrider_00_color.dds, lrider_00_nrm.dds, lrider_color.dds, lrider_gl_color.dds (+2 more) | Y (1) | hidden |
| `6454_Ambulance` | 3.34 MB | Ambulance_Decal_color.dds, Ambulance_Decal_nrm.dds, Ambulance_Trye_color.dds, Ambulance_Trye_nrm.dds, Glass_color.dds, Glass_nrm.dds (+5 more) | Y (1) | hidden |
| `9316_Mini_Cart` | 3.16 MB | Curtain_BS_color.dds, Curtain_BS_nrm.dds, Dolly_color.dds, Dolly_nrm.dds, Fiberglass_White_color.dds, Fiberglass_White_nrm.dds (+10 more) | — | hidden |
| `6433_Sedan_Base` | 2.99 MB | V_Engine_color.dds, V_Engine_nrm.dds, V_Exterior_color.dds, V_Exterior_nrm.dds, V_Glass_color.dds, V_Glass_nrm.dds (+6 more) | Y (1) | hidden |
| `6444_SedanAlt_Base` | 2.99 MB | V_Engine_color.dds, V_Engine_nrm.dds, V_Exterior_color.dds, V_Exterior_nrm.dds, V_Glass_color.dds, V_Glass_nrm.dds (+6 more) | Y (1) | hidden |
| `6513_Ambulance_Decay` | 2.67 MB | Ambulance_color.dds, Ambulance_nrm.dds, Glass_color.dds, Glass_nrm.dds, Interior_color.dds, Interior_nrm.dds (+2 more) | Y (1) | hidden |
| `6438_Sedan_Car_V2` | 2.65 MB | V2_Exterior_color.dds, V2_Exterior_nrm.dds, V2_Glass_color.dds, V2_Glass_nrm.dds, V2_Interior_color.dds, V2_Interior_nrm.dds (+4 more) | Y (1) | hidden |
| `6409_Sedan_Car` | 2.65 MB | V_Exterior_color.dds, V_Exterior_nrm.dds, V_Glass_color.dds, V_Glass_nrm.dds, V_Interior_color.dds, V_Interior_nrm.dds (+4 more) | Y (1) | hidden |
| `6374_Sports_Car` | 2.60 MB | Broken_Glass_color.dds, Broken_Glass_nrm.dds, V_Exterior_color.dds, V_Exterior_nrm.dds, V_Glass_color.dds, V_Glass_nrm.dds (+7 more) | Y (1) | hidden |
| `6453_SemiTrailer_Lita` | 2.31 MB | 0130_photo_V2_color.dds, 0130_photo_V2_nrm.dds, SemiTrailer_V2_color.dds, SemiTrailer_V2_nrm.dds, Spray_Paint_color.dds, Spray_Paint_nrm.dds | Y (1) | hidden |
| `6440_SemiTrailer` | 2.31 MB | 0130_Photo_V2_color.dds, 0130_Photo_V2_nrm.dds, SemiTrailer_V2_color.dds, SemiTrailer_V2_nrm.dds | Y (1) | hidden |
| `0126_SUV` | 2.31 MB | V_Exterior_color.dds, V_Exterior_nrm.dds, V_Glass_color.dds, V_Glass_nrm.dds, V_Interior_color.dds, V_Interior_nrm.dds (+4 more) | Y (1) | hidden |
| `6376_Bus` | 1.93 MB | Bus_body_02_color.dds, Bus_body_02_nrm.dds, Bus_glass_color.dds, Bus_glass_nrm.dds, Bus_wheel_color.dds, Bus_wheel_nrm.dds | Y (1) | hidden |
| `2540_Chuck_bike` | 1.64 MB | Chuck_Bike_color.dds, Chuck_Bike_nrm.dds | Y (2) | hidden |
| `6439_Limousine` | 1.62 MB | Exterior_V2_color.dds, Exterior_V2_nrm.dds, Interior_V2_color.dds, Interior_V2_nrm.dds, design_color.dds, design_nrm.dds (+2 more) | Y (1) | hidden |
| `9038_WL_Hot_Rod` | 1.61 MB | V_Exterior_color.dds, V_Exterior_nrm.dds, V_Glass_color.dds, V_Glass_nrm.dds, V_Wheel_A_color.dds, V_Wheel_A_nrm.dds (+2 more) | Y (1) | hidden |
| `6031_T2_Bike` | 1.57 MB | bike_color.dds, bike_nrm.dds | — | hidden |
| `0150_Audi` | 1.55 MB | Audi_color.dds, Audi_nrm.dds, design_color.dds, design_nrm.dds | Y (2) | hidden |
| `9340_Wheelchair` | 1.52 MB | wheelchair_color.dds, wheelchair_nrm.dds | Y (1) | hidden |
| `6503_JBL_Limo` | 1.43 MB | limousine_color.dds, limousine_nrm.dds | Y (1) | hidden |
| `2500_car_jbl` | 1.43 MB | Limousine_color.dds, Limousine_nrm.dds | Y (1) | hidden |
| `0135_Ambulance` | 1.18 MB | Ambulance_color.dds, Ambulance_nrm.dds | Y (1) | hidden |
| `9228_Shotzi_Tank` | 1.06 MB | Shotzi_Tank_color.dds, Shotzi_Tank_nrm.dds | — | hidden |
| `2701_Austin_ATV` | 1.04 MB | Buggy_color.dds, Buggy_nrm.dds | Y (1) | hidden |
| `2755_Austin_ATV_Camo` | 1.04 MB | buggy_color.dds, buggy_nrm.dds | Y (1) | hidden |
| `2756_Austin_ATV_Camo_2` | 1.04 MB | buggy_color.dds, buggy_nrm.dds | Y (1) | hidden |
| `4313_Motorcycle_Chair` | 692.5 KB | Motorcycle_Chair_color.dds, Motorcycle_Chair_nrm.dds | Y (3) | hidden |
| `6437_Sedan_Door_Pas` | 674.2 KB | V_Interior_color.dds, V_Interior_nrm.dds, design_color.dds, design_nrm.dds | Y (1) | hidden |
| `6448_SedanAlt_Door_Pas` | 674.2 KB | V_Interior_color.dds, V_Interior_nrm.dds, design_color.dds, design_nrm.dds | Y (1) | hidden |
| `9339_Shopping_Cart` | 575.8 KB | 9339_Shopping_Cart_color.dds, 9339_Shopping_Cart_nrm.dds | Y (1) | hidden |
| `6434_Sedan_Door` | 513.7 KB | V_Interior_color.dds, V_Interior_nrm.dds, design_color.dds, design_nrm.dds | Y (1) | hidden |
| `6445_SedanAlt_Door` | 513.7 KB | V_Interior_color.dds, V_Interior_nrm.dds, design_color.dds, design_nrm.dds | Y (1) | hidden |
| `9269_Dolly` | 476.5 KB | Dolly_color.dds, Dolly_nrm.dds | Y (1) | hidden |
| `2734_MR_Scooter` | 447.3 KB | MR_Scooter_color.dds, MR_Scooter_nrm.dds | Y (1) | hidden |
| `2797_Tank_Ledger` | 286.4 KB | Helmet_color.dds, Helmet_nrm.dds | Y (1) | hidden |
| `6435_Sedan_Hood` | 155.5 KB | design_color.dds, design_nrm.dds | Y (1) | hidden |
| `6446_SedanAlt_Hood` | 155.5 KB | design_color.dds, design_nrm.dds | Y (1) | hidden |
| `2769_CJ_Skateboard` | 125.1 KB | CJ_Skateboard_color.dds, CJ_Skateboard_nrm.dds | Y (1) | hidden |
| `3016_Sol_Ruca_Skateboard` | 125.1 KB | skateboard_color.dds, skateboard_nrm.dds | Y (1) | hidden |
| `6436_Sedan_Trunk` | 91.4 KB | V_Glass_color.dds, V_Glass_nrm.dds, design_color.dds, design_nrm.dds | Y (1) | hidden |
| `6447_SedanAlt_Trunk` | 87.2 KB | V_Glass_color.dds, V_Glass_nrm.dds, design_color.dds, design_nrm.dds | Y (1) | hidden |
| `6459_Car_Backseat` | 73.5 KB | V2_Interior_color.dds, V2_Interior_nrm.dds | Y (1) | hidden |
| `9093_Steering_Wheel` | 71.5 KB | V_Interior_color.dds, V_Interior_nrm.dds | Y (1) | hidden |
| `2904_Carmelo_Glasses` | 50.6 KB | glasses_color.dds, glasses_nrm.dds | Y (1) | hidden |
| `2985_Carmelo_Glasses` | 50.4 KB | glasses_color.dds, glasses_nrm.dds | — | hidden |
| `6456_Ambulance_Door_R` | 43.2 KB | ambulance_color.dds, ambulance_nrm.dds | Y (1) | hidden |
| `6455_Ambulance_Door_L` | 43.1 KB | ambulance_color.dds, ambulance_nrm.dds | Y (1) | hidden |
| `6442_Sedan_Door_Glass_Pas` | 37.7 KB | V_Glass_color.dds, V_Glass_nrm.dds | Y (3) | hidden |
| `6450_SedanAlt_Door_Glass_Pas` | 37.7 KB | V_Glass_color.dds, V_Glass_nrm.dds | Y (3) | hidden |
| `6441_Sedan_Door_Glass` | 32.2 KB | V_Glass_color.dds, V_Glass_nrm.dds | Y (3) | hidden |
| `6449_SedanAlt_Door_Glass` | 32.2 KB | V_Glass_color.dds, V_Glass_nrm.dds | Y (3) | hidden |
| `6443_Sedan_Windshield` | 27.0 KB | design_color.dds, design_nrm.dds | Y (2) | hidden |
| `6451_SedanAlt_Windshield` | 27.0 KB | design_color.dds, design_nrm.dds | Y (2) | hidden |
| `6328_WWE_Card` | 8.5 KB | card_color.dds, card_nrm.dds | — | hidden |
| `6458_Ambulance_Lights` | 3.0 KB | Ambulance_Lights_color.dds | — | hidden |

### 4.6 crowd/signage (19)

| Dir | .mcd | Tex (basenames) | .hkt | Hidden? |
|---|---|---|---:|---|
| `6059_SID_sign` | 1.59 MB | Black_Truss_color.dds, Black_Truss_nrm.dds, Truss_color.dds, flat_nrm.dds | — | hidden |
| `9223_Wacky_Tube_Men_Tall` | 443.3 KB | fan_color.dds, fan_nrm.dds, tube_men_tall_color.dds, tube_men_tall_nrm.dds | — | hidden |
| `6056_Wacky_Tube_Men_Tall` | 442.2 KB | fan_color.dds, fan_nrm.dds, tube_men_tall_color.dds, tube_men_tall_nrm.dds | Y (1) | hidden |
| `6057_Wacky_Tube_Men_Low` | 439.6 KB | fan_color.dds, fan_nrm.dds, tube_men_low_color.dds, tube_men_low_nrm.dds | Y (1) | hidden |
| `9224_Wacky_Tube_Men_Low` | 407.8 KB | fan_color.dds, fan_nrm.dds, tube_men_low_color.dds, tube_men_low_nrm.dds | — | hidden |
| `9055_Flag_American` | 282.7 KB | Flag_American_color.dds, Flag_American_nrm.dds | — | hidden |
| `6071_Iranian_Flag` | 243.9 KB | 6071_color.dds, 6071_nrm.dds | — | hidden |
| `0047_Pedestrians_Sign` | 243.1 KB | Pedestrians_Sign_color.dds, Pedestrians_Sign_nrm.dds | Y (1) | hidden |
| `6101_Canadian_Flag_Sim` | 242.0 KB | canada_flag_color.dds, canada_flag_nrm.dds | Y (1) | hidden |
| `2648_US_flag` | 241.6 KB | US_flag_color.dds, US_flag_nrm.dds | Y (2) | hidden |
| `9265_Wet_Floor_Sign` | 140.6 KB | Wet_Floor_Sign_color.dds, Wet_Floor_Sign_nrm.dds | Y (1) | hidden |
| `9233_WCW_Nitro` | 106.3 KB | WCW_Nitro_color.dds, WCW_Nitro_nrm.dds | — | hidden |
| `9255_Promo_Logo` | 39.1 KB | WWE_logo_color.dds, WWE_logo_nrm.dds, pc_chain_color.dds, pc_chain_nrm.dds | — | hidden |
| `2929_Chase_U_Flag` | 38.4 KB | Flag_color.dds, Flag_nrm.dds | — | hidden |
| `9354_Large_Sign` | 20.1 KB | Large_Sign_color.dds, Large_Sign_nrm.dds | Y (1) | hidden |
| `6090_Placard` | 13.5 KB | Placard_color.dds, Placard_nrm.dds | Y (1) | hidden |
| `4322_Stop_Sign` | 13.4 KB | design_color.dds, design_nrm.dds | Y (2) | hidden |
| `9363_Crowd_Sign` | 2.8 KB | Crowd_Sign_color.dds, Crowd_Sign_nrm.dds | — | hidden |
| `9360_Mutiny_Sign` | 2.7 KB | Mutiny_Sign_color.dds, Mutiny_Sign_nrm.dds | Y (1) | hidden |

### 4.7 weapon (149)

| Dir | .mcd | Tex (basenames) | .hkt | Hidden? |
|---|---|---|---:|---|
| `6014_Tyler_Breeze_shelfie_stick_with_phone` | 3.79 MB | selfie_fur_color.dds, selfie_fur_nrm.dds, selfie_phone_color.dds, selfie_phone_nrm.dds, selfie_stick_color.dds, selfie_stick_nrm.dds | Y (1) | hidden |
| `4411_Table_Mocap` | 1.90 MB | design_color.dds, design_nrm.dds | Y (3) | hidden |
| `0005_table` | 1.67 MB | design_color.dds, design_nrm.dds | Y (3) | creator-known |
| `4410_Stackable_Table` | 1.67 MB | design_color.dds, design_nrm.dds | Y (3) | hidden |
| `9437_Time_Bomb` | 1.61 MB | Red_Dot_emissive.dds, bomb_color.dds, bomb_emissive.dds, bomb_nrm.dds, screen_color.dds, screen_emissive.dds (+3 more) | Y (1) | hidden |
| `9431_Thumbtacks_Pouch` | 1.19 MB | bag_color.dds, bag_nrm.dds | Y (2) | hidden |
| `4100_Kendo_Stick_Mocap` | 1.07 MB | design_color.dds, design_nrm.dds | Y (3) | hidden |
| `9326_Ladder_Orange` | 979.4 KB | design_color.dds, design_nrm.dds | Y (2) | hidden |
| `4412_Large_Door_Breakable` | 959.2 KB | design_color.dds, design_nrm.dds | Y (3) | hidden |
| `9299_Casket` | 959.1 KB | casket_color.dds, casket_nrm.dds, cloth_color.dds, cloth_nrm.dds | Y (1) | hidden |
| `2952_AlbaF_Staff` | 948.9 KB | AlbaF_Staff_color.dds, AlbaF_Staff_nrm.dds | Y (1) | hidden |
| `2718_MGK_Guitar` | 936.1 KB | MGK_Guitar_color.dds, MGK_Guitar_nrm.dds | — | hidden |
| `2717_Table_CS` | 929.2 KB | design_break_color.dds, design_break_nrm.dds, design_color.dds, design_nrm.dds | — | hidden |
| `9336_Ladder_2x` | 926.6 KB | design_color.dds, design_nrm.dds | Y (1) | hidden |
| `4120_CJ_Kendo_Stick` | 865.3 KB | 4120_CJ_Kendo_Stick_color.dds, 4120_CJ_Kendo_Stick_nrm.dds | Y (3) | hidden |
| `4112_Kendo_Stick` | 861.9 KB | Destruction_color.dds, Destruction_nrm.dds, design_color.dds, design_nrm.dds | Y (3) | hidden |
| `2953_HonkyT_Guitar` | 846.8 KB | design_color.dds, design_nrm.dds | Y (3) | hidden |
| `6333_Elias_Samson_Guitar` | 784.4 KB | design_color.dds, design_nrm.dds | Y (3) | hidden |
| `4418_Dynamic_Table` | 700.4 KB | design_color.dds, design_nrm.dds | Y (1) | hidden |
| `9063_Franken_Table` | 656.8 KB | Franken_Table_color.dds, Franken_Table_nrm.dds | Y (1) | hidden |
| `4323_Steel_Chair_Mocap` | 624.4 KB | design_color.dds, design_nrm.dds | Y (3) | hidden |
| `2775_Ivar_Shield` | 605.9 KB | shield_color.dds, shield_nrm.dds | Y (1) | hidden |
| `2996_Abyss_Janice` | 604.1 KB | Janice_color.dds, Janice_nrm.dds | Y (1) | hidden |
| `9065_Wood_Pallet` | 600.8 KB | Wood_Pallet_color.dds, Wood_Pallet_nrm.dds | Y (1) | hidden |
| `9066_Wood_Pallet_Burnt` | 600.8 KB | Wood_Pallet_color.dds, Wood_Pallet_nrm.dds | Y (1) | hidden |
| `4111_Battery_Stick` | 590.2 KB | Battery_Stick_color.dds, Battery_Stick_emissive.dds, Battery_Stick_nrm.dds | Y (1) | hidden |
| `9447_Table_Castle` | 571.9 KB | Banner_ROS_color.dds, TableCastle_color.dds, TableCastle_nrm.dds, TakerTable1_color.dds, TakerTable1_nrm.dds, TakerTable_color.dds (+2 more) | Y (1) | hidden |
| `4118_Barbed_Wire_Bat` | 564.8 KB | Bat_color.dds, Bat_nrm.dds | Y (1) | hidden |
| `6072_Chainsaw` | 564.1 KB | Chainsaw_color.dds, Chainsaw_nrm.dds, c_blade_color.dds, default_nrm.dds | Y (2) | hidden |
| `9440_Backstage_Double_Door` | 554.8 KB | Alum_Brushed_color.dds, Alum_Brushed_nrm.dds, Door_02_color.dds, Door_02_nrm.dds, Glass_color.dds, Glass_nrm.dds | Y (1) | hidden |
| `0004_Dent_able_Chair_Black` | 545.5 KB | design_color.dds, design_nrm.dds | Y (4) | creator-known |
| `2729_Xia_Li_Horn_Knives` | 506.4 KB | Xia_Li_Horn_Knives_color.dds, Xia_Li_Horn_Knives_nrm.dds | Y (1) | hidden |
| `4328_Royal_Rumble_Chair` | 503.2 KB | design_color.dds, design_nrm.dds | Y (3) | hidden |
| `3003_Seth_Rollins_Flamethrower` | 497.6 KB | flame_color.dds, flame_nrm.dds | Y (1) | hidden |
| `0011_Ladder` | 483.6 KB | design_color.dds, design_nrm.dds | Y (2) | creator-known |
| `9176_WL_Ladder` | 483.6 KB | Ladder_color.dds, Ladder_nrm.dds | — | hidden |
| `4129_Mech_Sword` | 459.8 KB | sword_color.dds, sword_emissive.dds, sword_nrm.dds | Y (1) | hidden |
| `4600_Barrel_01` | 457.4 KB | Barrel_02_color.dds, Barrel_02_nrm.dds | Y (4) | hidden |
| `4601_Barrel_02` | 457.4 KB | barrel_02_color.dds, barrel_02_nrm.dds | Y (4) | hidden |
| `4602_Barrel_03` | 457.4 KB | barrel_02_color.dds, barrel_02_nrm.dds | Y (4) | hidden |
| `4001_Tribal_Skull_Staff` | 446.7 KB | Triball_Skull_Staff_color.dds, Triball_Skull_Staff_nrm.dds | Y (1) | hidden |
| `4210_JackHammer` | 439.4 KB | JackHammer_color.dds, JackHammer_nrm.dds | Y (1) | hidden |
| `0152_Dent_able_Chair_Grey` | 411.9 KB | design_color.dds, design_nrm.dds | Y (3) | hidden |
| `4324_Chair_Beige` | 411.8 KB | design_color.dds, design_nrm.dds | Y (3) | hidden |
| `4325_Chair_Blue` | 411.8 KB | design_color.dds, design_nrm.dds | Y (3) | hidden |
| `4102_Tripod` | 404.8 KB | Tripod_color.dds, Tripod_nrm.dds | Y (1) | hidden |
| `4007_Crash_Dummy_Bat` | 397.6 KB | Crash_Dummy_Bat_color.dds, Crash_Dummy_Bat_nrm.dds | Y (1) | hidden |
| `9385_Glass_004` | 373.1 KB | design_color.dds, design_nrm.dds | Y (3) | hidden |
| `9406_Barber_Glass` | 372.6 KB | design_color.dds, design_nrm.dds | Y (3) | hidden |
| `9379_Glass_001` | 368.4 KB | design_color.dds, design_nrm.dds | Y (3) | hidden |
| `9466_Parking_lot_Glass_CS` | 365.9 KB | design_color.dds, design_nrm.dds | Y (1) | hidden |
| `6079_Vodoo_Stick` | 354.9 KB | stick_01_color.dds, stick_01_nrm.dds, stick_02_color.dds, stick_02_nrm.dds | Y (1) | hidden |
| `4002_JackO_Lantern_Staff` | 340.3 KB | JackO_Lantern_Staff_color.dds, JackO_Lantern_Staff_nrm.dds | Y (1) | hidden |
| `2796_Karmen_Petrovic_Katana` | 323.8 KB | Katana_color.dds, Katana_nrm.dds | Y (1) | hidden |
| `9016_Steam_Punk_Pipe` | 322.5 KB | Steam_Punk_Pipe_color.dds, Steam_Punk_Pipe_nrm.dds | Y (2) | hidden |
| `4108_Fish_Pole_Stick` | 312.1 KB | Fish_Pole_Stick_color.dds, Fish_Pole_Stick_nrm.dds | Y (1) | hidden |
| `0161_Ladder_12ft` | 310.6 KB | ladder_color.dds, ladder_nrm.dds | Y (2) | creator-known |
| `4219_Engine_Hammer` | 292.8 KB | Engine_Hammer_color.dds, Engine_Hammer_nrm.dds | Y (1) | hidden |
| `9353_Wood_Casket_Archives` | 271.0 KB | Coffin_lid_color.dds, Coffin_lid_nrm.dds | Y (2) | hidden |
| `9254_Trash_Bin` | 265.5 KB | Trash_Bin_color.dds, Trash_Bin_nrm.dds | Y (1) | hidden |
| `9433_Pocket_Knife` | 263.3 KB | knife_color.dds, knife_nrm.dds | Y (1) | hidden |
| `6340_Money_in_the_bank_case` | 261.9 KB | mib_case_color.dds, mib_case_nrm.dds | Y (2) | hidden |
| `6341_Money_in_the_bank_case` | 261.5 KB | mib_case_color.dds, mib_case_nrm.dds | Y (2) | hidden |
| `4109_Light_Stick` | 255.5 KB | Light_Stick_color.dds, Light_Stick_emissive.dds, Light_Stick_nrm.dds | Y (1) | hidden |
| `2674_DM_Sword` | 242.0 KB | DM_Sword_color.dds, DM_Sword_nrm.dds | — | hidden |
| `4115_Crutch` | 215.5 KB | design_color.dds, design_nrm.dds | Y (2) | hidden |
| `4033_Shock_Bat` | 204.3 KB | Shock_Bat_color.dds, Shock_Bat_nrm.dds | Y (1) | hidden |
| `9381_Glass_002` | 191.1 KB | design_color.dds, design_nrm.dds | Y (3) | hidden |
| `9430_Stun_Grenade` | 188.2 KB | Grenade_color.dds, Grenade_nrm.dds | Y (2) | hidden |
| `9425_Punching_Bag` | 186.1 KB | Bag_color.dds, Bag_nrm.dds | Y (1) | hidden |
| `9249_Trash_Can` | 178.6 KB | TrashCan_color.dds, TrashCan_nrm.dds | Y (1) | hidden |
| `4104_Plush_Sword` | 177.6 KB | Plush_Sword_color.dds, Plush_Sword_nrm.dds | Y (2) | hidden |
| `4213_Tribal_Hammer` | 174.3 KB | Tribal_Hammer_color.dds, Tribal_Hammer_nrm.dds | Y (1) | hidden |
| `4114_Hockey_Stick` | 170.4 KB | Hockey_Stick_color.dds, Hockey_Stick_nrm.dds | Y (3) | hidden |
| `9253_Trash_Can_Wheeled` | 169.0 KB | Trash_Can_Wheeled_color.dds, Trash_Can_Wheeled_nrm.dds | Y (1) | hidden |
| `6346_Bludgeon_Bro_Hammer` | 167.8 KB | Hammer_color.dds, Hammer_nrm.dds | Y (2) | hidden |
| `4125_Clown_Shoe` | 164.6 KB | shoe_color.dds, shoe_nrm.dds | Y (1) | hidden |
| `0167_Trash_Can` | 163.0 KB | Trash_Can_color.dds, Trash_Can_nrm.dds | Y (4) | hidden |
| `4217_Debris_Hammer` | 161.5 KB | Debris_Hammer_color.dds, Debris_Hammer_nrm.dds | Y (1) | hidden |
| `0020_Money_in_the_bank_case` | 157.2 KB | mib_case_color.dds, mib_case_nrm.dds | Y (1) | creator-known |
| `6339_Money_in_the_bank_case` | 157.2 KB | mib_case_color.dds, mib_case_nrm.dds | Y (2) | hidden |
| `9401_Gold_Briefcase` | 157.2 KB | mib_case_color.dds, mib_case_nrm.dds | Y (1) | hidden |
| `9417_Blayze_Trash_Can` | 157.0 KB | can_color.dds, can_nrm.dds, plastic_color.dds, plastic_nrm.dds | — | hidden |
| `9382_Glass_003` | 152.3 KB | design_color.dds, design_nrm.dds | Y (3) | hidden |
| `2727_Boogeymans_Staff` | 147.1 KB | Boogeymans_Staff_color.dds, Boogeymans_Staff_nrm.dds | — | hidden |
| `4330_Cinderblock` | 142.3 KB | CinderStack_color.dds, CinderStack_nrm.dds | Y (2) | hidden |
| `4127_Carnival_Hammer` | 139.4 KB | Hammer_color.dds, Hammer_nrm.dds | Y (1) | hidden |
| `0139_Fire_Extinguisher` | 138.3 KB | Extinguisher_color.dds, Extinguisher_nrm.dds | Y (2) | hidden |
| `4220_Boom_Box_Hammer` | 130.4 KB | Boom_Box_Hammer_color.dds, Boom_Box_Hammer_nrm.dds | Y (1) | hidden |
| `9337_Double_Door` | 128.0 KB | hw_door_color.dds, hw_door_nrm.dds | Y (1) | hidden |
| `6389_CABriefcase` | 126.1 KB | base_mask.dds, belt_color.dds, belt_metal.dds, belt_normal.dds, belt_roughness.dds | Y (1) | hidden |
| `9329_Table` | 125.5 KB | Glass_Thick_03_color.dds, Glass_Thick_03_nrm.dds, Paint_Gray_02_color.dds, Paint_Gray_02_nrm.dds | Y (1) | hidden |
| `2293_brass_knuckle` | 115.7 KB | Brass_Knuckle_color.dds, Brass_Knuckle_nrm.dds | Y (1) | hidden |
| `2294_brass_knuckles_small` | 115.6 KB | Brass_Knuckle_color.dds, Brass_Knuckle_nrm.dds | Y (1) | hidden |
| `9302_Tazer` | 113.8 KB | Tazer_color.dds, Tazer_nrm.dds | Y (1) | hidden |
| `6356_Eric_Rowans_Hammer` | 113.2 KB | Hammer_color.dds, Hammer_nrm.dds | Y (1) | hidden |
| `4116_Light_Tube` | 108.4 KB | LightTube_color.dds, LightTube_nrm.dds | Y (3) | hidden |
| `9306_Ding_Dong_Hello_Door` | 104.6 KB | Door_color.dds, Door_nrm.dds | — | hidden |
| `4131_Rounded_Shovel_Bow` | 100.6 KB | Bow_color.dds, Bow_nrm.dds, shovel_color.dds, shovel_nrm.dds | Y (1) | hidden |
| `0021_Bat` | 87.1 KB | Bat_color.dds, Bat_nrm.dds | Y (2) | creator-known |
| `4023_Femur_Bone` | 79.1 KB | Femur_Bone_color.dds, Femur_Bone_nrm.dds | Y (1) | hidden |
| `4130_Rounded_Shovel` | 75.4 KB | shovel_color.dds, shovel_nrm.dds | Y (1) | hidden |
| `0072_Knuckle_duster` | 74.8 KB | 1720_suck_color.dds, 1720_suck_nrm.dds | — | hidden |
| `9448_Wrench` | 73.6 KB | wrench_color.dds, wrench_nrm.dds | Y (1) | hidden |
| `2673_RH_Blackjack` | 73.5 KB | RH_Blackjack_nrm.dds, rh_blackjack_color.dds | — | hidden |
| `4004_Bat_Mocap` | 72.6 KB | Bat_Mocap_color.dds, Bat_Mocap_nrm.dds | — | hidden |
| `0123_Door` | 72.5 KB | hw_door_color.dds, hw_door_nrm.dds, plate_color.dds, plate_nrm.dds | Y (2) | hidden |
| `0088_Shinai` | 70.3 KB | Shinai_color.dds, Shinai_nrm.dds | Y (2) | creator-known |
| `4113_Shovel` | 66.9 KB | Shovel_color.dds, Shovel_nrm.dds | Y (1) | hidden |
| `9042_Trash_Can` | 65.2 KB | Trash_Can_color.dds, Trash_Can_nrm.dds | Y (1) | hidden |
| `2966_Fatu_Samu_Bamboo_Staff` | 62.7 KB | Staff_color.dds, Staff_nrm.dds | — | hidden |
| `4124_Clown_Horn` | 61.8 KB | Clown_Horn_color.dds, Clown_Horn_nrm.dds | Y (1) | hidden |
| `4022_Aggro_Bat` | 57.5 KB | Aggro_Bat_color.dds, Aggro_Bat_nrm.dds | Y (1) | hidden |
| `0046_Safety_Cone` | 57.4 KB | Safety_Cone_color.dds, Safety_Cone_nrm.dds | Y (1) | creator-known |
| `2671_Big_BossMan_Knight_Stick` | 53.8 KB | Night_Stick_color.dds, Night_Stick_nrm.dds | Y (2) | hidden |
| `4128_Juggling_Pin` | 53.6 KB | Pin_color.dds, Pin_nrm.dds | Y (1) | hidden |
| `9429_Silly_Hammer` | 50.0 KB | Silly_Hammer_color.dds, Silly_Hammer_nrm.dds | Y (2) | hidden |
| `6083_Cane` | 46.2 KB | Cane_color.dds, Cane_nrm.dds | Y (2) | hidden |
| `4326_Trash_Lid` | 43.3 KB | TrashCan_color.dds, TrashCan_nrm.dds | Y (1) | hidden |
| `4126_Rodeo_Barrel` | 40.9 KB | Barrel_color.dds, Barrel_nrm.dds | Y (1) | hidden |
| `2770_AF_Bat` | 40.5 KB | AF_Bat_color.dds, AF_Bat_nrm.dds | Y (1) | hidden |
| `4029_Baseball_Bat` | 40.4 KB | Baseball_Bat_color.dds, Baseball_Bat_nrm.dds | Y (1) | hidden |
| `6098_Curt_Hawkins_pole` | 38.0 KB | pole_color.dds, pole_nrm.dds | Y (2) | hidden |
| `2741_S_Cane` | 36.1 KB | S_Cane_color.dds, S_Cane_nrm.dds | Y (1) | hidden |
| `2988_Bull_Nakano_Nunchucks` | 36.1 KB | chucks_color.dds, chucks_nrm.dds | — | hidden |
| `6011_Fire_Stick` | 34.6 KB | 6011_color.dds, 6011_nrm.dds | Y (2) | hidden |
| `4038_Nightstick` | 33.0 KB | Nightstick_color.dds, Nightstick_nrm.dds | Y (1) | hidden |
| `4119_Chancla` | 33.0 KB | Chancla_color.dds, Chancla_nrm.dds | Y (1) | hidden |
| `2559_Short_Lead_Pipe` | 31.8 KB | 2559_SLPipe_color.dds, 2559_SLPipe_nrm.dds | — | hidden |
| `9334_Glass_Breakable` | 30.6 KB | design_color.dds, design_nrm.dds | Y (2) | hidden |
| `9258_Glass_Breakable` | 29.9 KB | design_color.dds, design_nrm.dds | Y (2) | hidden |
| `9257_Glass_Breakable` | 29.9 KB | design_color.dds, design_nrm.dds | Y (2) | hidden |
| `2967_Peter_Maivia_Spear` | 28.1 KB | Spear_color.dds, Spear_nrm.dds | — | hidden |
| `9384_Push_Broom` | 26.0 KB | broom_color.dds, broom_nrm.dds | Y (1) | hidden |
| `2989_HHH_Sledgehammer` | 25.5 KB | hammer_color.dds, hammer_nrm.dds | Y (1) | hidden |
| `0102_Sledgehammer` | 25.4 KB | hammer_color.dds, hammer_nrm.dds | Y (2) | creator-known |
| `9461_Match_Stick` | 22.4 KB | match_color.dds, match_nrm.dds | Y (1) | hidden |
| `9463_Jump_Pad` | 22.4 KB | jump_color.dds, jump_nrm.dds | Y (1) | hidden |
| `9256_Trash_Bag` | 22.0 KB | Trash_Bag_color.dds, Trash_Bag_nrm.dds | Y (1) | hidden |
| `2617_Crowbar` | 20.8 KB | Crowbar_color.dds, Crowbar_nrm.dds | — | hidden |
| `6073_Chainsaw_Blade` | 16.5 KB | c_blade_color.dds, default_nrm.dds | — | hidden |
| `6074_Chainsaw_Blade_Rotation` | 16.5 KB | c_blade_color.dds, default_nrm.dds | — | hidden |
| `9352_Trash_Can` | 13.3 KB | Trash_Can_color.dds, Trash_Can_nrm.dds | Y (1) | hidden |
| `0151_2x4` | 11.2 KB | 2X4_color.dds, 2X4_nrm.dds | Y (1) | hidden |
| `0114_Cardboard_Box` | 11.1 KB | lr_cbox_color.dds, lr_cbox_nrm.dds | Y (1) | hidden |
| `2740_H_Truncheon` | 7.3 KB | default_nrm.dds | Y (1) | hidden |
| `9044_Brick` | 5.8 KB | Brick_color.dds, Brick_nrm.dds | Y (1) | hidden |
| `9426_Thumbtack` | 3.8 KB | tac_color.dds, tac_nrm.dds | Y (1) | hidden |
| `0170_table` | — no .mcd | — | — | hidden |

### 4.8 food/drink/misc (38)

| Dir | .mcd | Tex (basenames) | .hkt | Hidden? |
|---|---|---|---:|---|
| `9006_Lince_Dorado_Pinata` | 244.2 KB | Lince_Dorado_Pinata_color.dds, Lince_Dorado_Pinata_nrm.dds | Y (2) | hidden |
| `9004_Gran_Metalik_Pinata` | 234.1 KB | Gran_Metalik_Pinata_color.dds, Gran_Metalik_Pinata_nrm.dds | Y (2) | hidden |
| `9397_Prime_Bottle_Small` | 226.6 KB | Bottle_color.dds, Bottle_nrm.dds | Y (1) | hidden |
| `9005_Kalisto_Pinata` | 209.9 KB | Kalisto_Pinata_color.dds, Kalisto_Pinata_nrm.dds | Y (2) | hidden |
| `0059_Plastic_bottle` | 198.8 KB | bottle_color.dds, bottle_nrm.dds | Y (2) | hidden |
| `9002_Foldable_Fan` | 175.0 KB | Foldable_Fan_color.dds, Foldable_Fan_nrm.dds | Y (2) | hidden |
| `4041_Generic_Bottle` | 147.3 KB | bottle_color.dds, bottle_nrm.dds | Y (1) | hidden |
| `4121_Apple` | 139.5 KB | Apple_Skin_color.dds, Apple_Skin_nrm.dds, apple_inner_color.dds, apple_inner_nrm.dds | Y (3) | hidden |
| `4413_Keg` | 95.1 KB | Keg_color.dds, Keg_nrm.dds | Y (3) | hidden |
| `4329_New_Day_Pancake_Tray` | 95.0 KB | Tray_color.dds, Tray_nrm.dds | Y (2) | hidden |
| `9019_Rusty_Bucket` | 94.4 KB | Rusty_Bucket_color.dds, Rusty_Bucket_nrm.dds | Y (1) | hidden |
| `0058_HHH_water_bottle` | 92.6 KB | bottle_color.dds, bottle_nrm.dds | Y (1) | hidden |
| `9277_Coffee_Cup` | 85.4 KB | Coffee_Cup_color.dds, Coffee_Cup_nrm.dds | Y (1) | hidden |
| `2705_MOB_Mug` | 85.4 KB | MOB_Mug_nrm.dds, Mob_Mug_color.dds | — | hidden |
| `9410_Basketball` | 84.0 KB | basketball_color.dds, basketball_nrm.dds | Y (1) | hidden |
| `2907_WC_Thermos` | 77.4 KB | Thermos_color.dds, Thermos_nrm.dds | Y (1) | hidden |
| `6342_Montez_Cup` | 72.0 KB | Montez_Cup_color.dds, Montez_Cup_nrm.dds | — | hidden |
| `4414_Baking_Tray` | 65.7 KB | Tray_color.dds, Tray_nrm.dds | Y (3) | hidden |
| `9294_Mug_A` | 62.0 KB | Mug_A_color.dds, Mug_A_nrm.dds | Y (1) | hidden |
| `9295_Mug_B` | 62.0 KB | Mug_B_color.dds, Mug_B_nrm.dds | Y (1) | hidden |
| `9296_Mug_C` | 62.0 KB | Mug_C_color.dds, Mug_C_nrm.dds | Y (1) | hidden |
| `6371_Tray_Of_Pancakes` | 49.8 KB | Tray_color.dds, Tray_nrm.dds | Y (1) | hidden |
| `9007_Noise_Maker` | 44.2 KB | Noise_Maker_color.dds, Noise_Maker_nrm.dds | Y (2) | hidden |
| `9278_Beer_Can` | 40.5 KB | Beer_Can_color.dds, Beer_Can_nrm.dds | Y (1) | hidden |
| `9464_Crushed_Can_Kickable` | 40.3 KB | Beer_Can_color.dds, Beer_Can_nrm.dds | Y (1) | hidden |
| `9062_Beverage_Can` | 37.6 KB | Beverage_Can_color.dds, Beverage_Can_nrm.dds | Y (1) | hidden |
| `9472_Rock_Kickable` | 36.5 KB | rock_color.dds, rock_nrm.dds | Y (1) | hidden |
| `9011_Spray_Can` | 32.6 KB | Spray_Can_color.dds, Spray_Can_nrm.dds | Y (1) | hidden |
| `6391_Pancake` | 29.7 KB | pancake_low_color.dds, pancake_low_nrm.dds | — | hidden |
| `4123_Football` | 29.1 KB | Football_color.dds, Football_nrm.dds | Y (1) | hidden |
| `4103_Giant_Lollipop` | 28.5 KB | Giant_Lollipop_color.dds, Giant_Lollipop_nrm.dds | Y (1) | hidden |
| `9471_Soccer_Ball` | 21.6 KB | ball_color.dds, ball_nrm.dds | Y (1) | hidden |
| `2971_Jakara_lollipop` | 20.1 KB | candy_color.dds, candy_nrm.dds | — | hidden |
| `6369_Cereal_Box` | 19.3 KB | Cereal_Box_color.dds, Cereal_Box_nrm.dds | Y (2) | hidden |
| `6044_Mr_Perfect_Gum` | 15.7 KB | Gum_color.dds, Gum_nrm.dds | Y (2) | hidden |
| `9335_Liquid` | 8.8 KB | Liquid_color.dds, Liquid_nrm.dds | — | hidden |
| `4122_Apple_Chunk` | 7.6 KB | Apple_Skin_color.dds, Apple_Skin_nrm.dds, apple_inner_color.dds, apple_inner_nrm.dds | Y (1) | hidden |
| `6300_Razor_Ramon_Toothpick` | 3.4 KB | pierce_color.dds, pierce_nrm.dds | — | hidden |

### 4.9 entrance/costume (242)

| Dir | .mcd | Tex (basenames) | .hkt | Hidden? |
|---|---|---|---:|---|
| `2838_RipperQueen_Arms` | 17.77 MB | Arms_Lower_color.dds, arms_lower_nrm.dds, arms_upper_color.dds, arms_upper_nrm.dds | — | hidden |
| `2591_Fandango_ENT` | 3.12 MB | Truss_color.dds, default_nrm.dds, fandango_s01_color.dds, fandango_s01_nrm.dds, fandango_s03_color.dds, fandango_s03_nrm.dds (+8 more) | — | hidden |
| `2592_Fandango_ENT` | 2.66 MB | 2592Flame2_color.dds, 2592Flame2_nrm.dds, 2592Flame_color.dds, 2592Flame_nrm.dds, 2592obj_color.dds, 2592obj_nrm.dds | — | hidden |
| `3022_BeckyLynch_Wings` | 1.53 MB | u_acce_color.dds, u_acce_nrm.dds | — | hidden |
| `3008_Fallon_Jacket` | 1.35 MB | jacket_color.dds, jacket_nrm.dds | — | hidden |
| `9367_SE_Fiend_Lantern` | 1.28 MB | SE_Fiend_Lantern_color.dds, SE_Fiend_Lantern_emissive.dds, SE_Fiend_Lantern_nrm.dds | Y (1) | hidden |
| `3017_CharlotteFlair_2k26_Robe` | 1.25 MB | jacket_color.dds, jacket_nrm.dds | — | hidden |
| `9152_Charlottes_Robe` | 1.20 MB | jacket_color.dds, jacket_nrm.dds | — | hidden |
| `9171_Fiend_Lantern` | 1.09 MB | Fiend_Lantern_color.dds, Fiend_Lantern_nrm.dds, Glow_color.dds, Glow_nrm.dds, Glow_pm.dds | Y (1) | hidden |
| `2920_BD_Jacket` | 1.08 MB | jacket_color.dds, jacket_nrm.dds | — | hidden |
| `2956_LexL_Bottoms` | 1.08 MB | bottoms_color.dds, bottoms_nrm.dds | — | hidden |
| `3000_Montez_Jacket` | 1.06 MB | jacket_color.dds, jacket_nrm.dds | — | hidden |
| `2694_Gunther_Jacket` | 896.1 KB | jacket_color.dds, jacket_nrm.dds | — | hidden |
| `2946_Triple_H_Jacket` | 847.7 KB | jacket_color.dds, jacket_nrm.dds | — | hidden |
| `2923_WB_Jacket` | 845.8 KB | jacket_color.dds, jacket_nrm.dds | — | hidden |
| `2697_G_Jacket_2` | 762.6 KB | jacket_color.dds, jacket_nrm.dds | — | hidden |
| `2916_HR_Cape` | 755.1 KB | jacket_color.dds, jacket_nrm.dds | — | hidden |
| `2712_Shotzi_Helmet` | 702.3 KB | h_other_color.dds, h_other_nrm.dds | — | hidden |
| `2980_Erick_Mask` | 694.6 KB | h_other_color.dds, h_other_nrm.dds | — | hidden |
| `6068_Xavier_Trombone` | 678.4 KB | trombone_color.dds, trombone_nrm.dds | Y (2) | hidden |
| `9008_Io_Shira_Mask` | 676.7 KB | mask_color.dds, mask_nrm.dds | Y (2) | hidden |
| `2788_Stardust_Shoulder_Pad` | 662.0 KB | jacket_color.dds, jacket_nrm.dds | Y (1) | hidden |
| `6387_Undertaker_Jacket` | 657.3 KB | Jacket_color.dds, Jacket_nrm.dds | — | hidden |
| `2959_Jade_C_Jacket` | 648.9 KB | jacket_color.dds, jacket_nrm.dds | — | hidden |
| `2963_Maivia_Fly_Whisk` | 645.7 KB | Fly_Whisk_color.dds, Fly_Whisk_nrm.dds | — | hidden |
| `2945_Hogan_Shirt_WM3` | 623.0 KB | tops_color.dds, tops_nrm.dds | — | hidden |
| `2973_Hogan_KOTR_Shirt` | 623.0 KB | tops_color.dds, tops_nrm.dds | — | hidden |
| `9153_Hogan_WM5_Shirt` | 623.0 KB | tops_color.dds, tops_nrm.dds | — | hidden |
| `9298_Hollywood_Hogans_Shirt` | 623.0 KB | tops_color.dds, tops_nrm.dds | — | hidden |
| `2994_Jesse_Boa` | 589.1 KB | u_acce_color.dds, u_acce_nrm.dds | — | hidden |
| `9125_Boas` | 588.9 KB | u_acce_color.dds, u_acce_nrm.dds | — | hidden |
| `6423_Rowe_Helmet` | 583.0 KB | h_other_color.dds, h_other_nrm.dds | Y (1) | hidden |
| `2986_Dexter_WyattSickMask` | 573.4 KB | h_other_color.dds, h_other_nrm.dds | — | hidden |
| `3005_Mr_Iguana_La_Yesca_Iguana` | 557.8 KB | Iguana_color.dds, Iguana_nrm.dds | Y (1) | hidden |
| `6505_Shawn_Spear_Mask` | 554.0 KB | h_other_color.dds, h_other_nrm.dds, jacket_color.dds, jacket_nrm.dds | — | hidden |
| `6017_Feather_Scarf` | 524.0 KB | Feather_Scarf_color.dds, Feather_Scarf_nrm.dds | Y (2) | hidden |
| `3018_ElHijoDelVikingo_Helmet` | 512.6 KB | h_other_color.dds, h_other_nrm.dds | — | hidden |
| `6100_Asuka_Mask` | 508.3 KB | mask_color.dds, mask_nrm.dds | — | hidden |
| `9333_Megaphone` | 496.9 KB | Megaphone_01a_color.dds, Megaphone_01a_nrm.dds | Y (1) | hidden |
| `9407_Megaphone_Hart_93` | 496.9 KB | Megaphone_01a_color.dds, Megaphone_01a_nrm.dds | Y (1) | hidden |
| `9371_Queen_of_the_Ring_Crown` | 475.1 KB | Crown_color.dds, Crown_nrm.dds | Y (1) | hidden |
| `2943_BiancaB_Hair` | 472.2 KB | h_acce_color.dds, h_acce_nrm.dds, hair_flow.dds, hair_rai.dds | — | hidden |
| `2723_Mago_Mask` | 459.3 KB | mask_color.dds, mask_nrm.dds | — | hidden |
| `2930_BB_Hair` | 453.7 KB | — | — | hidden |
| `3002_Rey_Mask` | 452.4 KB | mask1_color.dds, mask1_nrm.dds, mask_color.dds, mask_nrm.dds | — | hidden |
| `2955_LexL_Tops` | 430.8 KB | tops_color.dds, tops_nrm.dds | — | hidden |
| `2715_IoShirais_Hood` | 414.0 KB | jacket_color.dds, jacket_nrm.dds | — | hidden |
| `9309_Headset` | 396.3 KB | Headset_color.dds, Headset_nrm.dds | Y (1) | hidden |
| `2721_EM_Hood` | 396.1 KB | jacket_color.dds, jacket_nrm.dds | — | hidden |
| `2798_Wyatt_Sicks_Mask` | 388.1 KB | mask_color.dds, mask_nrm.dds | Y (1) | hidden |
| `3013_IoShirai_2k22_Hood` | 385.6 KB | jacket_color.dds, jacket_nrm.dds | — | hidden |
| `2972_AlundraB_Cape` | 379.1 KB | jacket_color.dds, jacket_nrm.dds | — | hidden |
| `9364_VR_Headset` | 367.5 KB | Headset_color.dds, Headset_emissive.dds, Headset_nrm.dds | — | hidden |
| `2970_Lyra_Valkyria_Wings` | 365.4 KB | u_acce_color.dds, u_acce_nrm.dds | — | hidden |
| `2710_Miss_WWE_Crown` | 364.8 KB | Miss_WWE_Crown_color.dds, Miss_WWE_Crown_nrm.dds | — | hidden |
| `2941_WWE_Women_New` | 364.5 KB | belt_color.dds, belt_nrm.dds | Y (2) | hidden |
| `3012_AngelGarza_Pants` | 323.9 KB | bottoms_color.dds, bottoms_nrm.dds | — | hidden |
| `2948_Triple_H_Crown` | 305.4 KB | cap_color.dds, cap_nrm.dds | — | hidden |
| `2745_ChelseaG_Skirt` | 305.2 KB | jacket_color.dds, jacket_nrm.dds | — | hidden |
| `9236_Chicken_Mask` | 301.0 KB | Chicken_Mask_color.dds, Chicken_Mask_nrm.dds | — | hidden |
| `2927_CG_Skirt` | 290.7 KB | jacket_color.dds, jacket_nrm.dds | — | hidden |
| `2965_Xavier_Woods_Trombone` | 287.8 KB | Trombone_color.dds, Trombone_nrm.dds | — | hidden |
| `2819_Pompom` | 286.2 KB | u_acce_color.dds, u_acce_nrm.dds | Y (2) | hidden |
| `2934_BronB_Outfit` | 286.1 KB | — | — | hidden |
| `2998_BronBreakker_BlackSinglet` | 286.1 KB | — | — | hidden |
| `3006_Shinsuke_Helmet` | 278.0 KB | cap_color.dds, cap_nrm.dds | — | hidden |
| `2917_TW_Jacket` | 276.9 KB | jacket_color.dds, jacket_nrm.dds | — | hidden |
| `2816_Bray_Wyatt_Lantern` | 272.5 KB | 2816_01_color.dds, 2816_01_nrm.dds, 2816_02_color.dds, 2816_02_nrm.dds, blue_emissive.dds | Y (1) | hidden |
| `2901_QZ_Crown` | 271.6 KB | QZ_Crown_color.dds, QZ_Crown_nrm.dds | Y (1) | hidden |
| `2666_Scepter` | 267.8 KB | Scepter_color.dds, Scepter_nrm.dds | — | hidden |
| `2780_JC_Towel_16_Folded` | 265.1 KB | Cena_Towel_color.dds, Cena_Towel_nrm.dds | — | hidden |
| `2786_JC_Towel_23_Folded` | 265.1 KB | Cena_Towel_color.dds, Cena_Towel_nrm.dds | — | hidden |
| `2937_Big_E_Outfit` | 264.9 KB | outfit_color.dds, outfit_nrm.dds | — | hidden |
| `6416_Hanson_Helmet` | 264.8 KB | h_other_color.dds, h_other_nrm.dds | Y (2) | hidden |
| `2692_AT_Jacket` | 256.8 KB | jacket_color.dds, jacket_nrm.dds | — | hidden |
| `2912_HR_Crown` | 255.6 KB | h_other_color.dds, h_other_nrm.dds | — | hidden |
| `2902_QZ_Scepter` | 255.0 KB | QZ_Scepter_color.dds, QZ_Scepter_nrm.dds | Y (1) | hidden |
| `2933_KurtA_Outfit` | 253.9 KB | outfit_color.dds, outfit_nrm.dds | — | hidden |
| `2801_John_Cena_Towel_2015_Folded` | 251.8 KB | Towel_color.dds, Towel_nrm.dds | — | hidden |
| `6385_John_Cena_Towel` | 251.8 KB | Cena_Towel_color.dds, Cena_Towel_nrm.dds | — | hidden |
| `6512_John_Cena_Towel_Red_Closed` | 251.8 KB | Cena_Towel_color.dds, Cena_Towel_nrm.dds | — | hidden |
| `2958_Mr_Perfect_Outfit` | 249.2 KB | outfit_color.dds, outfit_nrm.dds | — | hidden |
| `2698_KurtAngle_Outfit` | 249.0 KB | outfit_color.dds, outfit_nrm.dds | — | hidden |
| `2928_CG_Hat` | 246.9 KB | cap_color.dds, cap_nrm.dds | — | hidden |
| `2932_KurtA_Outfit` | 246.4 KB | outfit_color.dds, outfit_nrm.dds | — | hidden |
| `3014_KurtAngle_WM35_Outfit` | 246.4 KB | outfit_color.dds, outfit_nrm.dds | — | hidden |
| `2716_Rey_JR_Mask` | 236.7 KB | mask_color.dds, mask_nrm.dds | — | hidden |
| `2696_BC_Towel` | 236.2 KB | BC_Towel_color.dds, BC_Towel_nrm.dds | — | hidden |
| `2960_The_Great_Muta_Hood` | 231.8 KB | h_other_color.dds, h_other_nrm.dds | — | hidden |
| `2968_Rock_Weight_Belt` | 231.7 KB | belt_color.dds, belt_nrm.dds | — | hidden |
| `3021_TylerBate_PrebakeTowel` | 230.0 KB | u_acce_color.dds, u_acce_nrm.dds | — | hidden |
| `2992_Penta_Glove_L` | 228.7 KB | l_a_acce_color.dds, l_a_acce_nrm.dds | — | hidden |
| `2777_JC_Towel_14_Folded` | 226.6 KB | Cena_Towel_color.dds, Cena_Towel_nrm.dds | — | hidden |
| `2783_JC_Towel_21_Folded` | 226.6 KB | Cena_Towel_color.dds, Cena_Towel_nrm.dds | — | hidden |
| `2938_JuliusC_Outfit` | 225.2 KB | outfit_color.dds, outfit_nrm.dds | — | hidden |
| `2939_ChadG_Outfit` | 223.4 KB | outfit_color.dds, outfit_nrm.dds | — | hidden |
| `2957_ChadG_Outfit` | 223.4 KB | outfit_color.dds, outfit_nrm.dds | — | hidden |
| `2993_Penta_Glove_R` | 223.4 KB | r_a_acce_color.dds, r_a_acce_nrm.dds | — | hidden |
| `2720_Walter_Jacket` | 222.8 KB | jacket_color.dds, jacket_nrm.dds | — | hidden |
| `2982_RickS_Outfit` | 222.4 KB | outfit_color.dds, outfit_nrm.dds | — | hidden |
| `6095_Vader_Mask` | 222.3 KB | h_other_color.dds, h_other_nrm.dds | Y (2) | hidden |
| `2981_ScottS_Outfit` | 221.7 KB | outfit_color.dds, outfit_nrm.dds | — | hidden |
| `6062_Asuka_Mask` | 221.2 KB | mask_color.dds, mask_nrm.dds | — | hidden |
| `2997_Tyler_Bates_Towel_Twirl` | 219.0 KB | u_acce_color.dds, u_acce_nrm.dds | — | hidden |
| `3023_TavionHeights_Prebake_Outfit` | 214.5 KB | — | — | hidden |
| `6065_Braun_Mask` | 214.3 KB | h_other_color.dds, h_other_nrm.dds | — | hidden |
| `3007_Shinsuke_Mask` | 209.6 KB | h_other_color.dds, h_other_nrm.dds | — | hidden |
| `2979_D_Angelo_Mutiny_Mask` | 208.2 KB | mask_color.dds, mask_nrm.dds | — | hidden |
| `2911_MY_Bandana` | 207.3 KB | h_other_color.dds, h_other_nrm.dds | — | hidden |
| `4039_KC_Scepter` | 205.8 KB | KC_Scepter_color.dds, KC_Scepter_nrm.dds | Y (1) | hidden |
| `2919_UH_Hat` | 196.7 KB | cap_color.dds, cap_nrm.dds | Y (1) | hidden |
| `2667_KC_Scepter` | 196.2 KB | KC_Scepter_color.dds, KC_Scepter_nrm.dds | — | hidden |
| `2931_Undertaker_Top` | 193.1 KB | tops_color.dds, tops_nrm.dds | — | hidden |
| `3015_Undertaker_WM29_Singlet` | 193.1 KB | — | — | hidden |
| `6318_Nikki_Breakable_Shirt` | 190.4 KB | tops_color.dds, tops_nrm.dds | — | hidden |
| `9161_Nikkis_Shirt` | 188.5 KB | — | — | hidden |
| `2732_Xia_Li_Hat` | 187.8 KB | cap_color.dds, cap_nrm.dds | — | hidden |
| `2975_Tatum_Hood` | 187.3 KB | jacket_color.dds, jacket_nrm.dds | — | hidden |
| `2693_V_Scarf` | 186.8 KB | u_acce_color.dds, u_acce_nrm.dds | — | hidden |
| `2987_Damian_Shirt` | 186.4 KB | — | — | hidden |
| `3020_Stephanie_McMahon_Crown` | 175.5 KB | Crown_color.dds, Crown_nrm.dds | — | hidden |
| `2830_EricRowan_SheepMask` | 170.7 KB | SheepMask_color.dds, SheepMask_nrm.dds | Y (2) | hidden |
| `2695_SS_Towel` | 170.5 KB | SS_Towel_color.dds, SS_Towel_nrm.dds | — | hidden |
| `6048_Samoa_Joe_Towel_2` | 168.8 KB | u_acce_color.dds, u_acce_nrm.dds | Y (2) | hidden |
| `2744_VM_Scarf` | 159.3 KB | u_acce_color.dds, u_acce_nrm.dds | — | hidden |
| `2918_JG_Mask` | 152.2 KB | mask_color.dds, mask_nrm.dds, mask_pm.dds | Y (1) | hidden |
| `9275_Podcast_Microphone` | 149.8 KB | Podcast_Microphone_color.dds, Podcast_Microphone_emissive.dds, Podcast_Microphone_nrm.dds | Y (1) | hidden |
| `6396_Attacker_Mask` | 149.7 KB | Mask_color.dds, Mask_nrm.dds | — | hidden |
| `2942_TerryF_Towel` | 144.9 KB | u_acce_color.dds, u_acce_nrm.dds | Y (1) | hidden |
| `9395_Orion_Mask` | 141.5 KB | mask_color.dds, mask_nrm.dds | — | hidden |
| `6410_Shayna_Towel` | 136.7 KB | u_acce_color.dds, u_acce_nrm.dds | — | hidden |
| `2978_Joe_Wyatt_Mask` | 132.4 KB | h_other_color.dds, h_other_nrm.dds | — | hidden |
| `6043_Mr_Perfect_Towel` | 131.5 KB | Towel_color.dds, Towel_nrm.dds | Y (2) | hidden |
| `9012_Toni_Strom_Glasses` | 130.5 KB | glasses_color.dds, glasses_nrm.dds | — | hidden |
| `2984_KelaniJ_Towel_Ball` | 128.7 KB | Towel_color.dds, Towel_nrm.dds | — | hidden |
| `2702_MOB_Microphone` | 123.3 KB | MOB_Microphone_color.dds, MOB_Microphone_nrm.dds | — | hidden |
| `2772_AG_Mask` | 123.1 KB | AG_mask_color.dds, AG_mask_nrm.dds | Y (1) | hidden |
| `2773_HC_Mask` | 123.1 KB | HC_mask_color.dds, HC_mask_nrm.dds | Y (1) | hidden |
| `2774_SE_Mask` | 123.1 KB | SE_mask_color.dds, SE_mask_nrm.dds | Y (1) | hidden |
| `9281_Pro_Headphones` | 122.7 KB | 9281_Pro_Headphones_color.dds, 9281_Pro_Headphones_nrm.dds | Y (1) | hidden |
| `2776_JC_Towel_14_Open` | 122.3 KB | Cena_Towel_color.dds, Cena_Towel_nrm.dds | — | hidden |
| `2785_JC_Towel_23_Open` | 122.3 KB | Cena_Towel_color.dds, Cena_Towel_nrm.dds | — | hidden |
| `2800_John_Cena_Towel_2015_Open` | 122.3 KB | Towel_color.dds, Towel_nrm.dds | — | hidden |
| `6384_John_Cena_Towel` | 122.3 KB | Cena_Towel_color.dds, Cena_Towel_nrm.dds | — | hidden |
| `6511_John_Cena_Towel_Red_Open` | 122.3 KB | Cena_Towel_color.dds, Cena_Towel_nrm.dds | — | hidden |
| `2799_John_Cena_Towel_26_Open` | 122.3 KB | — | — | hidden |
| `6010_John_Cena_Towel` | 120.5 KB | Cena_Towel_color.dds, Cena_Towel_nrm.dds | Y (2) | hidden |
| `6424_Trents_Towel` | 118.6 KB | u_acce_color.dds, u_acce_nrm.dds | Y (1) | hidden |
| `6016_Big_E_Towel` | 116.5 KB | big_e_towel_color.dds, big_e_towel_nrm.dds | Y (1) | hidden |
| `2711_Camerons_Hat` | 116.0 KB | cap_color.dds, cap_nrm.dds | — | hidden |
| `6411_Tyler_Bate_Towel` | 115.8 KB | u_acce_color.dds, u_acce_nrm.dds | Y (1) | hidden |
| `9245_KOTR_Crown` | 113.6 KB | cap_color.dds, cap_nrm.dds | — | hidden |
| `2962_Andrade_Mask` | 112.8 KB | mask_color.dds, mask_nrm.dds | — | hidden |
| `6427_Socko` | 112.6 KB | r_a_acce_color.dds, r_a_acce_nrm.dds | Y (1) | hidden |
| `2999_Alba_Fyre_Glasses` | 112.3 KB | glasses_nrm.dds | — | hidden |
| `2790_John_Cena_Towel_25_Open` | 111.8 KB | Cena_Towel_color.dds, Cena_Towel_nrm.dds | — | hidden |
| `2779_JC_Towel_16_Open` | 110.8 KB | Cena_Towel_color.dds, Cena_Towel_nrm.dds | — | hidden |
| `2782_JC_Towel_21_Open` | 110.8 KB | Cena_Towel_color.dds, Cena_Towel_nrm.dds | — | hidden |
| `2954_Dijak_Glasses` | 107.3 KB | glasses_color.dds, glasses_nrm.dds | Y (1) | hidden |
| `3001_Rey_Hood` | 106.5 KB | jacket_color.dds, jacket_nrm.dds | — | hidden |
| `2726_Biancas_Glasses` | 104.8 KB | glasses_color.dds, glasses_nrm.dds | Y (1) | hidden |
| `2403_JBL_hat` | 102.3 KB | cap_color.dds, cap_nrm.dds | Y (1) | hidden |
| `2538_Headset` | 102.1 KB | head_mic_color.dds, head_mic_nrm.dds | — | hidden |
| `2528_head_mic` | 102.0 KB | head_mic_color.dds, head_mic_nrm.dds | — | hidden |
| `2529_Headset` | 101.9 KB | head_mic_color.dds, head_mic_nrm.dds | — | hidden |
| `2537_Headset` | 101.9 KB | head_mic_color.dds, head_mic_nrm.dds | — | hidden |
| `6035_Headset` | 101.9 KB | head_mic_color.dds, head_mic_nrm.dds | — | hidden |
| `6034_Headset` | 101.8 KB | head_mic_color.dds, head_mic_nrm.dds | — | hidden |
| `6045_John_Cena_Towel` | 98.5 KB | Cena_Towel_color.dds, Cena_Towel_nrm.dds | Y (1) | hidden |
| `9009_Jerry_Lawler_Crown` | 97.8 KB | Jerry_Lawler_Crown_color.dds, Jerry_Lawler_Crown_nrm.dds | Y (1) | hidden |
| `2789_JohnC_Cap_24` | 97.5 KB | cap_color.dds, cap_nrm.dds | Y (1) | hidden |
| `2922_BD_Hood` | 96.4 KB | jacket_color.dds, jacket_nrm.dds | — | hidden |
| `2736_JJ_Hat` | 96.3 KB | cap_color.dds, cap_nrm.dds | Y (1) | hidden |
| `2071_Taker_hat` | 94.8 KB | cap_color.dds, cap_nrm.dds | Y (2) | hidden |
| `2590_John_Cena_Dog_Tag_with_Chain` | 94.3 KB | 2590_color.dds, 2590_nrm.dds | — | hidden |
| `2944_CodyR_Hood` | 93.8 KB | jacket_color.dds, jacket_nrm.dds | — | hidden |
| `2977_Nikki_Mask` | 90.4 KB | mask_color.dds, mask_nrm.dds | — | hidden |
| `6063_Backy_Lynch_Goggles` | 89.1 KB | h_other_color.dds, h_other_nrm.dds | — | hidden |
| `3009_Fallon_Hat` | 87.7 KB | cap_color.dds, cap_nrm.dds | — | hidden |
| `2730_AR_Crown` | 87.3 KB | Crown_color.dds, Crown_nrm.dds | — | hidden |
| `2714_KC_Crown` | 86.8 KB | Crown_color.dds, Crown_nrm.dds | — | hidden |
| `2812_Cena_cap_BG1` | 86.6 KB | cap_color.dds, cap_nrm.dds | Y (1) | hidden |
| `2778_JC_Cap_14` | 86.6 KB | cap_color.dds, cap_nrm.dds | Y (1) | hidden |
| `2781_JC_Cap_16` | 86.6 KB | cap_color.dds, cap_nrm.dds | Y (1) | hidden |
| `2784_JC_Cap_21` | 86.6 KB | cap_color.dds, cap_nrm.dds | Y (1) | hidden |
| `2787_JC_Cap_23` | 86.6 KB | cap_color.dds, cap_nrm.dds | Y (1) | hidden |
| `2990_Giulia_Mask` | 84.9 KB | h_other_color.dds, h_other_nrm.dds | — | hidden |
| `4415_Andre_the_Giant_Boots` | 83.2 KB | shoes_color.dds, shoes_nrm.dds | Y (1) | hidden |
| `2823_Rock's_Elbow_pad` | 81.6 KB | — | Y (1) | hidden |
| `2725_Kushidas_Glasses` | 80.8 KB | glasses_color.dds, glasses_nrm.dds | Y (1) | hidden |
| `6303_Sami_Zayn_Hat` | 80.4 KB | cap_color.dds, cap_nrm.dds | Y (2) | hidden |
| `2936_ShawnM_Glasses` | 80.2 KB | glasses_color.dds, glasses_nrm.dds | Y (1) | hidden |
| `9010_Flip_Flops` | 78.9 KB | Flip_Flops_color.dds, Flip_Flops_nrm.dds | Y (1) | hidden |
| `2719_AJ_Hood` | 77.9 KB | jacket_color.dds, jacket_nrm.dds | — | hidden |
| `2837_Nikki_Cap` | 75.2 KB | cap_color.dds, cap_nrm.dds | Y (2) | hidden |
| `2983_KelaniJ_Towel` | 74.7 KB | Towel_color.dds, Towel_nrm.dds | — | hidden |
| `2738_GG_Hat` | 72.5 KB | cap_color.dds, cap_nrm.dds | Y (1) | hidden |
| `4416_Andre_the_Giant_Boot_L` | 69.7 KB | shoes_color.dds, shoes_nrm.dds | Y (1) | hidden |
| `2903_Mansoor_Glasses` | 68.1 KB | glasses_color.dds, glasses_nrm.dds | Y (1) | hidden |
| `2976_Rock_Glasses` | 67.4 KB | glasses_color.dds, glasses_nrm.dds | Y (1) | hidden |
| `2735_JJ_Glasses` | 67.1 KB | glasses_color.dds, glasses_nrm.dds | Y (1) | hidden |
| `2915_TrickWilliams_Glasses` | 63.7 KB | glasses_color.dds, glasses_nrm.dds | Y (1) | hidden |
| `0143_NXT_UK_Mic` | 62.2 KB | Microphone_color.dds, Microphone_nrm.dds | Y (1) | hidden |
| `6502_NXT_Microphone` | 62.2 KB | Microphone_color.dds, Microphone_nrm.dds | Y (1) | hidden |
| `0141_WWE_Microphone` | 62.2 KB | Microphone_color.dds, Microphone_nrm.dds | Y (1) | hidden |
| `0154_Saturday_Night_Main_Event_Microphone` | 62.2 KB | Microphone_color.dds, Microphone_nrm.dds | Y (1) | hidden |
| `6507_Mutiny_Mic` | 62.2 KB | Microphone_color.dds, Microphone_nrm.dds | — | hidden |
| `2995_Jesse_Sunglasses` | 61.1 KB | glasses_color.dds, glasses_nrm.dds | — | hidden |
| `6055_Gabel_Towel` | 60.4 KB | Gabel_Towel_color.dds, Gabel_Towel_nrm.dds | Y (1) | hidden |
| `2675_Apollos_Scepter` | 58.7 KB | Scepter_color.dds, Scepter_nrm.dds | Y (1) | hidden |
| `2949_KairiS_Umbrella` | 58.7 KB | Umbrella_color.dds, Umbrella_nrm.dds | Y (1) | hidden |
| `6314_Undertaker_Microphone` | 54.1 KB | microphone_color.dds, microphone_nrm.dds | Y (1) | hidden |
| `6509_Raw_Microphone` | 53.4 KB | mic_color.dds, mic_nrm.dds | Y (1) | hidden |
| `6501_Miz_Microphone_b` | 52.2 KB | Microphone_color.dds, Microphone_nrm.dds | Y (1) | hidden |
| `6506_Smackdown_Mic` | 52.2 KB | Microphone_color.dds, Microphone_nrm.dds | Y (1) | hidden |
| `6508_NXT_Mic_Silver` | 52.2 KB | Microphone_color.dds, Microphone_nrm.dds | Y (1) | hidden |
| `9163_Microphone` | 52.2 KB | microphone_color.dds, microphone_nrm.dds | Y (2) | hidden |
| `9327_Microphone` | 52.2 KB | Microphone_color.dds, Microphone_nrm.dds | Y (1) | hidden |
| `0159_WWE_Microphone` | 52.2 KB | Microphone_color.dds, Microphone_nrm.dds | Y (2) | hidden |
| `6007_TBD_Microphone` | 52.2 KB | microphone_color.dds, microphone_nrm.dds | Y (1) | hidden |
| `6313_Miz_Microphone` | 52.2 KB | Microphone_color.dds, Microphone_nrm.dds | Y (2) | hidden |
| `9439_WWE_Microphone_Blank` | 52.2 KB | Microphone_color.dds, Microphone_nrm.dds | Y (1) | hidden |
| `2900_Holland_Cap` | 51.5 KB | cap_color.dds, cap_nrm.dds | Y (1) | hidden |
| `2914_WC_Facemask` | 50.5 KB | h_other_color.dds, h_other_nrm.dds | — | hidden |
| `2991_Penta_Mask` | 50.2 KB | h_other_color.dds, h_other_nrm.dds | — | hidden |
| `3004_Vikingo_Mask` | 47.7 KB | mask_color.dds, mask_nrm.dds | Y (1) | hidden |
| `9165_NXT_Microphone` | 47.4 KB | NXT_Microphone_color.dds, NXT_Microphone_nrm.dds | Y (2) | hidden |
| `2950_BubbaD_Glasses` | 44.4 KB | glasses_color.dds, glasses_nrm.dds | Y (1) | hidden |
| `0142_WWE_Microphone` | 41.0 KB | 2038_mic_01_color.dds, 2038_mic_01_nrm.dds | Y (1) | hidden |
| `6005_WWE_Microphone` | 41.0 KB | Microphone_color.dds, Microphone_nrm.dds | — | hidden |
| `6006_WWE_Microphone` | 41.0 KB | Microphone_color.dds, Microphone_nrm.dds | — | hidden |
| `6422_Lacey_Evans_Skirt` | 38.9 KB | bottoms_color.dds, bottoms_nrm.dds | Y (1) | hidden |
| `6432_Sashas_MB_Glasses` | 37.9 KB | glasses_color.dds, glasses_nrm.dds | Y (1) | hidden |
| `2905_Mace_Glasses` | 36.6 KB | glasses_color.dds, glasses_nrm.dds | Y (1) | hidden |
| `2951_DVonD_Glasses` | 36.5 KB | glasses_color.dds, glasses_nrm.dds | Y (1) | hidden |
| `2733_LP_Glasses` | 33.6 KB | glasses_color.dds, glasses_nrm.dds | Y (1) | hidden |
| `2713_SB_Mouthguard` | 32.6 KB | h_other_color.dds, h_other_nrm.dds | — | hidden |
| `2737_GG_Glasses` | 32.0 KB | GG_Glasses_color.dds, GG_Glasses_nrm.dds | Y (1) | hidden |
| `6304_Naomi_Glasses` | 30.0 KB | glasses_color.dds, glasses_nrm.dds | Y (1) | hidden |
| `2921_TH_Megaphone` | 28.9 KB | Megaphone_color.dds, Megaphone_cut_color.dds, Megaphone_cut_nrm.dds, Megaphone_nrm.dds | Y (1) | hidden |
| `2792_El_Grande_Americano_Steel_Plate` | 13.4 KB | steel_color.dds, steel_nrm.dds | Y (1) | hidden |
| `2974_Naomi_Jacket` | — no .mcd | jacket_color.dds, jacket_nrm.dds, jacket_pm.dds | — | hidden |

### 4.10 unknown (27)

| Dir | .mcd | Tex (basenames) | .hkt | Hidden? |
|---|---|---|---:|---|
| `9226_Mercy` | 1.92 MB | Mercy_Box_color.dds, Mercy_Box_nrm.dds, Mercy_color.dds, Mercy_nrm.dds | — | hidden |
| `6320_Shader_Ball_for_TEST` | 1.69 MB | Ball01_color.dds, Ball01_nrm.dds, chromeBall_color.dds, chromeBall_nrm.dds, cube01_color.dds, cube01_nrm.dds (+8 more) | Y (1) | hidden |
| `9227_Abby` | 1.41 MB | Abby_Alpha_color.dds, Abby_Alpha_nrm.dds, Abby_color.dds, Abby_nrm.dds | — | hidden |
| `0308_Shader_Ball` | 1.16 MB | 0308_Shader_Ball_color.dds, 0308_Shader_Ball_nrm.dds | — | hidden |
| `6049_Barricade_Collision` | 484.2 KB | — | — | hidden |
| `0312_Char_StandIn` | 329.1 KB | default_nrm.dds | — | hidden |
| `2910_BW_Entrance` | 129.7 KB | Door_color.dds, Door_nrm.dds, Wall_Painted_Black_color.dds, Wall_Painted_Black_nrm.dds | Y (1) | hidden |
| `6094_Upland` | 91.7 KB | Upland_color.dds, Upland_nrm.dds | Y (1) | hidden |
| `6354_Attack_Range` | 70.7 KB | Attack_Range_i_color.dds, default_nrm.dds, ttack_Range2_i_color.dds | — | hidden |
| `9378_MyBooth` | 48.9 KB | MyBooth_color.dds, MyBooth_nrm.dds | — | hidden |
| `6331_Apron_Collision` | 43.3 KB | — | — | hidden |
| `6332_SS_Collision` | 43.3 KB | — | — | hidden |
| `6046_TurnBuckle_Collision` | 38.0 KB | — | — | hidden |
| `9375_UnDiscoveredQuest` | 31.2 KB | UnDiscoveredQuest_color.dds, UnDiscoveredQuest_nrm.dds | — | hidden |
| `9374_AvailQuest` | 31.2 KB | AvailQuest_color.dds, AvailQuest_nrm.dds | — | hidden |
| `9376_Landmark` | 27.4 KB | Landmark_color.dds, Landmark_nrm.dds | — | hidden |
| `9225_Target_Indicator` | 18.9 KB | design_color.dds | — | hidden |
| `9377_Shop` | 17.1 KB | Shop_color.dds, Shop_nrm.dds | — | hidden |
| `0173_Reference_Cube` | 2.5 KB | cube_color.dds, cube_nrm.dds | — | hidden |
| `0300_Alpha_Emissive` | 1.3 KB | Alpha_Emissive_color.dds | — | hidden |
| `0309_Mirror_Plane` | 1.2 KB | 0309_Mirror_Plane_color.dds, 0309_Mirror_Plane_nrm.dds | — | hidden |
| `9402_Archive_Collision` | 1.2 KB | default_nrm.dds | Y (1) | hidden |
| `0310_Floor_Plane` | 1.1 KB | 0310_Floor_Plane_nrm.dds, 0310_Shader_Ball_color.dds | — | hidden |
| `4044_Bat_RS_Shimmering_Mitochondria` | — no .mcd | Bat_color.dds, Bat_nrm.dds | — | hidden |
| `4132_Kendo_RS_Shimmering_Mitochondria` | — no .mcd | design_color.dds, design_nrm.dds | — | hidden |
| `4225_Sledgehammer_RS_Shimmering_Mitochondria` | — no .mcd | hammer_color.dds, hammer_nrm.dds | — | hidden |
| `4327_Chair_RS_Shimmering_Mitochondria` | — no .mcd | design_color.dds, design_nrm.dds | — | hidden |

## 5. Unknown / do-not-use yet (27)

| Dir | .mcd | Note |
|---|---:|---|
| `0173_Reference_Cube` | 2.5 KB | Dev reference cube (2.5 KB). |
| `0300_Alpha_Emissive` | 1.3 KB | Dev emissive test plane (1.3 KB). |
| `0308_Shader_Ball` | 1.16 MB | Dev shader ball (1.16 MB) — named in the old Labyrinth pull list; it is a test mesh, do not dress with it. |
| `0309_Mirror_Plane` | 1.2 KB | Dev mirror plane (1.2 KB). |
| `0310_Floor_Plane` | 1.1 KB | Dev floor plane (1.1 KB). |
| `0312_Char_StandIn` | 329.1 KB | Character stand-in mannequin (329 KB) — dev, possibly useful as a crowd/pose dummy after ID. |
| `2910_BW_Entrance` | 129.7 KB | Unidentified entrance piece (130 KB) — open the .mcd before use. |
| `4044_Bat_RS_Shimmering_Mitochondria` | — no .mcd | Reskin only, no mesh — pairs with 0021 Bat. |
| `4132_Kendo_RS_Shimmering_Mitochondria` | — no .mcd | Reskin only, no mesh — pairs with 4112 Kendo. |
| `4225_Sledgehammer_RS_Shimmering_Mitochondria` | — no .mcd | Reskin only, no mesh — pairs with 0102 Sledgehammer. |
| `4327_Chair_RS_Shimmering_Mitochondria` | — no .mcd | Reskin only, no mesh — pairs with 0004/4328 chairs. |
| `6046_TurnBuckle_Collision` | 38.0 KB | Turnbuckle collision mesh (38 KB) — collision reference, not a visible prop. |
| `6049_Barricade_Collision` | 484.2 KB | Barricade collision mesh (484 KB) — collision reference for the already-extracted barricade GLB. |
| `6094_Upland` | 91.7 KB | Unidentified (92 KB). |
| `6320_Shader_Ball_for_TEST` | 1.69 MB | Dev shader ball (1.69 MB). |
| `6331_Apron_Collision` | 43.3 KB | Apron collision mesh (43 KB). |
| `6332_SS_Collision` | 43.3 KB | Collision mesh (43 KB, same size as 6331 — likely a duplicate). |
| `6354_Attack_Range` | 70.7 KB | Dev attack-range visual (71 KB). |
| `9225_Target_Indicator` | 18.9 KB | Dev target indicator (19 KB). |
| `9226_Mercy` | 1.92 MB | Unidentified (1.92 MB) — large; likely a dummy/character; verify before use. |
| `9227_Abby` | 1.41 MB | Unidentified (1.41 MB) — likely a dummy/character; verify before use. |
| `9374_AvailQuest` | 31.2 KB | Island/Orion quest marker (31 KB) — UI marker, not arena dressing. |
| `9375_UnDiscoveredQuest` | 31.2 KB | Island/Orion quest marker (31 KB). |
| `9376_Landmark` | 27.4 KB | Island/Orion landmark marker (27 KB). |
| `9377_Shop` | 17.1 KB | Island/Orion shop marker (17 KB). |
| `9378_MyBooth` | 48.9 KB | Island/Orion booth marker (49 KB). |
| `9402_Archive_Collision` | 1.2 KB | Collision mesh (1.2 KB). |

## 6. Wire-up steps (per use type)

Common chain for every prop: **`python3 tools/mcd2glb/mcd.py <file>.mcd -o <file>.glb`** (VM-only — no `.mcd` is converted in this lane) → **`tools/scale/measure_glb.py`** (tri count + dimensions; decimate if it threatens the 617k-tri live-build budget — `6058_Arena_Seats` at 45.59 MB `.mcd` and `9361_Truck_316` at 24.21 MB are the prime suspects) → **`.dds` → WebP** (texconv / ToFromDDS; `.dds` totals ~3.4 GB across the catalogue — convert per prop, not in bulk) → **`.hkt` → Rapier collider rebuilt** (never ship Havok) → **PropConfig decode** with `tools/2k26-pull-tiers/jsfb-walk.js` where a `.jsfb` exists (254 props) for placement/config → **register + deploy**.

| Use | Destination | Deploy lists (BOTH, same PR, or it 404s on phone/APK) |
|---|---|---|
| Arena/stage/ringside prop | `assets/reference/wwe2k26/glb/props/<id>_<name>.glb` + entry in `src/data/arena_parts_2k.ts` `Props[]` + PropsSet placement row | Bannon deploy lists (both) |
| Cage / match structure | Same GLB path + arena JSON cage variant (e.g. `dynasty_labyrinth.json` Tower-roof variant for `2080_Wargames_Cage`) + Rapier cage collision | Both deploy lists |
| Ring piece | `arena_parts_2k.ts` ring slot (steps/bell/rope/apron/turnbuckle) | Both deploy lists |
| Weapon | `BANNON_WEAPONS` entry + under-ring slot (chair/table/kendo/sledgehammer/bat) + Rapier collider | Both deploy lists |
| Backstage dressing | `arena_parts_2k.ts` `Props[]` (backstage slot) — backstage rooms are separate arena variants | Both deploy lists |
| Vehicle / exterior | `arena_parts_2k.ts` `Props[]` (exterior slot) — parking/entrance apron | Both deploy lists |
| Entrance/costume | Entrance/costume prop library (not `Props[]`) — tron/stage dressing only by exception | Both deploy lists |

Already converted — do not reconvert: the 13 weapon GLBs in `~/workspace/bannon-weapons-glb/glb/` (`0005_table`, `0046_safety_cone`, `4112_kendo_stick`, `4124_icepick`, `4125_clown_shoe`, `4128_crowbar`, `4328_rr_chair`, `4412_large_door`, `6333_guitar`, `7962_microphone`, `9299_casket`, `9426_thumbtack`, `9431_thumbtacks_pouch`). Still owed on those 13: `.dds` → WebP, `.hkt` → Rapier, decimation for phone (0046 + 4412 are each ~23% of the 617k budget).

## 7. Missing-arenas pull list — updated from this parse

Supersedes the first-pass ids in `bannon-missing-arenas.md` §4b where this parse adds ids. Pull order: cages first, then the Labyrinth/Tower set, then per-arena dressing.

| Missing arena | Props to pull (ids) |
|---|---|
| Dynasty's Labyrinth | `2080_Wargames_Cage`, `2064_Real_size_Steel_Cage`, `0032/0033/0034` stairs, `2141_Stretcher`, `2155_urn` + `9391–9394/9398` urn pieces, `0317_Belt`, `0049/0050` machines, `0070_Laptop`, `0115_Distribution_Board`, `9288_Large_Cage` (gate-cage), `9383_Chain_Link_Fence`, `9465_Container_Shipping_Doors`, `9338_Riser`, `2754_Goldberg_Backstage` (backstage-room template) |
| Masterpiece rings | `2071_Taker_hat`, scepters/swords (`2666/2667/2675`, `2674_DM_Sword`), `2816_Bray_Wyatt_Lantern`, `9171_Fiend_Lantern`, `9313_Easel`, `9486_Picture_Frame`, `9345_Cauldron`, `9343_Throne` |
| Tower Roof War Games | `2080_Wargames_Cage`, `2065/2066/2067` HIAC (pick one), `2511_Elimination_Chamber` or `6312_Elimination_Chamber2017`, `0161_Ladder_12ft`, `0123_Door`, `0005_table`, `2925_SM_Entrance_Lift` |
| Citadel | `2064_Steel_Cage`, `2648_US_flag`, `2708_Slammy_Award`, `0150_Audi`, `0126_SUV`, `9301_M4_Tank`, `6058_Arena_Seats` |
| Gallery | `2155_urn`, `2071_Taker_hat`, `0317_Belt`, `9343_Throne`, `9313_Easel`, `9486_Picture_Frame`, `9121_Candle_Wall`, `9345_Cauldron` |
| Noise | `0047_Pedestrians_Sign`, `0167_Trash_Can`, `0151_2x4`, `2617_Crowbar`, `2559_Short_Lead_Pipe`, `2540_Chuck_bike`, `9267_Dumpster`, `9384_Push_Broom` |
| Temple | `0317_Belt`, `2550_snake` + `2551_snake_bag`, `2674_DM_Sword`, `9343_Throne`, `9405_Medallion` + `9442–9445` medallions, `9479_Tarot_Card_Deck` |
| Administration | `0094_Contract`, `0070_Laptop`, `0075_Desk_Light`, `2648_US_flag`, `2708_Slammy_Award`, `0150_Audi`, `6439_Limousine`, `9274_Podcast_Desk` |
| Sanctuary / Rebels | `2141_Stretcher`, `0048_Rockin_Chair`, `0160_Attache_Case_Black`, `0099_Camera`, `9321_Bench`, `9373_Park_Bench`, `0049_Vending_Machine` |
| Heaven / Mainland | `0112_InterviewTV`, `0099_Camera`, headsets `2528/2529/2537/2538`, `2501_Eddie_Guerrero_Convertible`, `2701_Austin_ATV`, `9318_Hollywood_Star_Entrance_Door`, `9350_Arcade_Machine` |
| Level 99 Arena | `9271_Light_Rig` + `9289/9250/9251/9282` lights, `9108_Pyro_Cannon` + `6009/6070/6041/6050` pyro, `9290_Fog_Cannon`, `9342_Fog_Machine`, `9134_Disco_Ball`, `0006/0007` announce tables, `6056/6057` tube men |

## 8. Caveats and what this parse does NOT establish

- **No mesh was opened.** Categories come from directory names + prior-lane knowledge. A name can mislead (e.g. `4313_Motorcycle_Chair` is a chair shaped like a motorcycle part, filed under vehicle; `6093_Turn_Table` is a DJ turntable, filed under arena furniture). Spot-check each prop's GLB after conversion before placing it.
- **`.mcd` size ≠ triangle count or quality.** It is a file-size proxy only. `measure_glb.py` after conversion is the real number; the 617k-tri budget is judged on GLB tris, not `.mcd` bytes.
- **Hidden flag is provisional** (§0). The exact Create-An-Arena prop library needs the 88 PropsSets decoded to prop ids or an in-game menu check.
- **No PropConfig was decoded here** — placement/config values (including which props are breakable, climbable, or weapon-pickup) need `jsfb-walk.js` per prop.
- **Duplicate/near-duplicate ids are common** (year variants of announcer tables, colourways of chairs/towels, twin HIAC meshes, sedan part dirs). Dedupe at conversion time; the catalogue lists every id so nothing is silently dropped.
- **WWE branding:** every prop ships with WWE/brand textures (e.g. `6058_Arena_Seats` ad boards, `9233_WCW_Nitro`). Reskin to Bannon canon before use — no WWE/AAA/IMPACT branding stays on a Bannon ring or arena (owner rule).

## Sources

- `~/workspace/bannon-2k26-announce-table/extract_props.txt` (4,992 files, 2026-11-22 listing).
- `~/workspace/bannon-missing-arenas.md` §4 (prior highlights + missing-arena mapping).
- `~/workspace/bannon-weapons-cages-matchtypes-menus-part-weapons.md` §2 (13 converted weapon `.mcd`s) and §1.2 (`.cak` packs).
- Scratch/parse: `~/workspace/.scratch-props/props_class.json` (per-dir parse + classification, kept for re-runs).

