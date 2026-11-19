# Bannon arena creator (Unreal): design

Status 2026-11-19: source and data are written. UE 5.8 is not installed on the build box yet, so nothing here has been compiled or rendered in Unreal. The catalog of what is being preserved is in [ARENA_CATALOG.md](ARENA_CATALOG.md).

## 1. How the 2K arena creator is organised (public sources)

Path in game: Options → Creations → Arena, then pick a custom template ([Sportskeeda, 2K24](https://www.sportskeeda.com/esports/how-get-under-construction-trophy-wwe-2k24)). Top-level categories and what each controls:

| 2K category | What it controls | Sources |
|---|---|---|
| Venue | about 10 building shells of different size and capacity | [dgpWEB 2K24 review](https://www.dgpweb.com/wwe2k24_area/) |
| Crowd | audience look, chair back/seat images, crowd-side weapons | dgpWEB |
| Movie | per-surface video: titantron is separate from the stage (wall / mini / header) | [r/WWEGames CAA report, 2K24](https://www.reddit.com/r/WWEGames/comments/1ayyzxi/caa_stuff_report/) |
| Arena Lighting | Ceiling, Ring and Stage lighting; Visual Condition (Hue, Fog, Contrast, Saturation); match vs construction lighting toggle | dgpWEB; CAA report |
| Arena Props | own menu, 128 prop points, placeable anywhere except the ramp, the ring and most of ringside | CAA report |
| Stage | Template, Construction (header → walls, stage panels, titantron, mini-trons), Move Part, LED Display Options (movie / always custom / entrance custom / off) | dgpWEB; CAA report; [2K Support: titantron placement](https://support.2k.com/hc/en-us/community/posts/27881059769747-Difficult-to-Place-Titantron-and-Mini-Trons-in-Create-An-Arena) |
| Ring | LED apron, ring posts (inner LED posts editable per post since 2K25 1.07), aprons labelled Camera/Crowd and Stage/Announce, mat, steel steps, ropes by side (Ringside / Cameraside / Announceside / Crowdside) and by tier, turnbuckle pads by tier | dgpWEB; CAA report; [2K25 patch 1.07](https://support.wwe2k.com/hc/en-us/articles/40180865309203-WWE-2K25-Patch-Notes-1-07) |
| Ring Side | announce table (1 or 2; cover and base separately), barricade (style, images, colour; LED barricades added in 2K26; climbable since 2K25), fence, floor mat (colour/image/pattern), ringside layout (table + timekeeper / square no timekeeper / square with timekeeper) | dgpWEB; CAA report; [2K26 Ringside Report](https://wwe.2k.com/2k26/ringside-report/universe-and-community-creations/); [2K25 Ringside Report](https://wwe.2k.com/2k25/ringside-report/gameplay/) |
| Ribbons / signage | ribbon boards and guardrails take entrance video in Create-an-Entrance | [SGO, 2K23](https://www.sportsgamersonline.com/games/wrestling/wwe-2k23-bulks-up-creation-suite/); [Sportskeeda entrance guide](https://www.sportskeeda.com/esports/how-create-entrance-wwe-2k24) |

Image canvas sizes (2K23 community list, [r/WWEGames](https://www.reddit.com/r/WWEGames/comments/11mrhh7/create_an_arena_sizes/)): titantron, mini-tron, wall and stage panel 1024x512; header, apron/LED apron and announce table 1024x256; electronic billboard and stage other 1024x128.

2K26 adds a built-in library of past-event apron graphics and announce-table tops ([r/WWEGames 2K26 breakdown](https://www.reddit.com/r/WWEGames/comments/1rekky9/2k26_create_an_arena_breakdown/)). One known gap: there is no rope type (cable vs rope), rope thickness, tension or turnbuckle pad style ([r/WWEGames request](https://www.reddit.com/r/WWEGames/comments/1qhzihs/create_a_arena_improvements/)). Bannon's schema adds `ropeType`, `ropeDiameterCm` and `bSingleCornerPad` to cover it, because canon needs steel cable for The Pit.

## 2. Real-world dimensions used (cm)

| Item | Value | Source |
|---|---|---|
| 20ft ring inside ropes / apron / mat height | 609.6 / 30.5 / 101.6 (40in) | [dimensions.com](https://www.dimensions.com/element/professional-wrestling-ring), [WWE.com](https://www.wwe.com/classics/deconstructing-the-wwe-ring) |
| Rope spacing, top rope | 45.7 (18in), top rope 243.8 off the floor → **50.8 / 96.5 / 142.2** above the mat | dimensions.com |
| Rope thickness, post diameter | 2.5–3.8, 15.2 | dimensions.com |
| Ring posts | 8ft tall from the floor | [measuringstuff](https://measuringstuff.com/what-are-the-dimensions-of-a-professional-wrestling-ring/) |
| 18ft ring (WCW/ECW/ROH/Impact) | 548.6 inside, 36in mat, top rope 7ft off the floor, 16in spacing → 40.8 / 81.4 / 122.0 | measuringstuff, [dimensionofstuff](https://dimensionofstuff.com/what-are-the-dimensions-of-a-wrestling-ring/) |
| 16ft ring | 487.7 (WWE tent-tour ring) | WWE.com |
| WWE ropes | real rope, never cable | WWE.com |
| Octagon | 914.4 across (30ft), fence 175.3 (5ft 9in) canvas to top | [UFC](https://www.ufc.com/octagon) |
| Barricade | ≥ 182.9 (6ft) from the ring, ≥ 121.9 (4ft) from the first row, ≥ 106.7 (42in) high | [Missouri 20 CSR 2040-5.030](https://www.law.cornell.edu/regulations/missouri/20-CSR-2040-5-030) |
| Live-event entrance set | 40ft wide x 20ft high (1219 x 610) | [WWE.com 2012](https://www.wwe.com/inside/wwe-debuts-new-live-event-set) |
| Stadium entrance | WrestleMania 26: "8 feet tall and 120 feet wide" (WWE magazine via [wrestlingfigs forum](https://forum.wrestlingfigs.com/thread/166115/wrestlemania-26-stadium-breakdown); posters disagree whether that means the stage or the ramp top) | used as the Stadium stage deck 3658 x 244 |
| Raw titantron | 55 x 25ft (fan model listing, [cults3d](https://cults3d.com/en/3d-model/game/2002-2007-raw-entrance-stage-and-ramp)); weak source | Stadium tron 1676 x 762 |

Design values (no public source, chosen to scale between the cited ends): arena and hall stage decks, ramp widths and lengths, tron sizes below Stadium, barricade distance 244 (8ft, inside the cited ≥ 6ft), light intensities and heights. They live in one table (`SHELL` in `tools/arenas/export_web_arenas.cjs`), so retuning them is a one-line change plus a regenerate.

## 3. Unreal layout

Code lives in the `BannonEngine` module, which already owns the content schema (`UBannonArenaAsset` and the other primary data assets). Nothing existing was changed except two private dependencies (`Json`, `JsonUtilities`) added to `BannonEngine.Build.cs`.

| File | Role |
|---|---|
| `unreal/Source/BannonEngine/Public/Arena/BannonArenaDefinition.h` + `Private/Arena/BannonArenaDefinition.cpp` | `UBannonArenaDefinition : UPrimaryDataAsset` (primary asset type `BannonArena`) holding one `FBannonArenaSpec`. Also `Validate()` and the `ToLinear("#rrggbb")` helper |
| `Public/Arena/BannonArenaJsonLibrary.h` + `.cpp` | JSON ↔ spec through `FJsonObjectConverter`: list, load and save files, and create a transient definition from JSON |
| `Public/Arena/BannonArenaBuilder.h` + `.cpp` | `ABannonArenaBuilder`: assembles the venue at real scale from a definition or a JSON name; editor preview via `OnConstruction` and a `CallInEditor` Rebuild button |
| `unreal/Content/Data/Arenas/*.json` | the 26 preserved arenas, plus `venues/*.json` (6 venue shells) and `_index.json` |
| `tools/arenas/export_web_arenas.cjs` | regenerates the JSON from `BANNON_v150.html` (`--check` fails if the committed JSON is stale) |
| `tools/arenas/validate_arena_json.cjs` | engine-free schema check: parses the header's USTRUCT/UENUM, rejects unknown keys and bad enum values, and enforces the real-world ranges |

The legacy `UBannonArenaAsset` and `ABannonArena` (BannonCore, which owns the rope physics) are untouched. `ABannonArenaBuilder::ApplyToArenaActor()` writes the ring half-extent into an `ABannonArena` by reflection. That way the rope boundary law (`native/include/bannon_arena.h`) and the visual ring read the same number without a new module dependency (BannonCore depends on BannonEngine, not the reverse).

### Slots (2K category → spec field)

| 2K | `FBannonArenaSpec` field | Notes |
|---|---|---|
| Venue | `venue` (`FBannonVenueSlot`) | size class, capacity, floor, ceiling, `shellLevel` (streamed sub-level) |
| Stage: template / construction | `stage` (`FBannonStageSlot`) | deck size, distance from the ring, header, walls[], panels[], entrance portal |
| Titantron | `titantron` (`FBannonTronSlot`) | screen size, bottom height, screen and frame parts, label and tagline |
| Mini-trons | `miniTrons` (`FBannonMiniTronSlot`) | count, size, lateral offset, plus the centre-hung 4-face tron |
| Ramp | `ramp` (`FBannonRampSlot`) | width, heights at stage and ring, gap to apron, surface, LED edges, side parts |
| Ring (posts, ropes, pads, mat, aprons, LED apron, steps) | `ring` (`FBannonRingSlot`) | shape (4/6-sided, octagon, none), all cm sizes, rope type, colours by side (`Stage/Hardcam/Announce/Crowd`) and by tier, aprons per side |
| Ring Side | `ringside` (`FBannonRingsideSlot`) | barricade style (Broadcast / Guardrail / LED / Cage / Rope / None), distance, height, corner radius, segment length, breakable corners, LED, floor mat, layout, announce tables + covers, fence |
| Arena Lighting + Visual Condition | `lighting` (`FBannonLightingSlot`) | Ceiling / Ring / Stage / Rim light groups, truss, hue, fog, contrast, saturation, ambient, fog colour, **mobile dynamic-light budget** |
| Crowd | `crowd` (`FBannonCrowdSlot`) | density, tiers, first-row distance, palette, signs, phone lights, chair images, crowd weapons, standing room |
| Ribbons / signage | `signage` (`FBannonSignageSlot`) | ribbon boards, banners, apron skirt text |
| Arena Props | `props[]` (`FBannonPropPlacement`) | 128 max, mesh or repo GLB source, physics flag for hazards |
| (Bannon) | `branding`, `canon`, `legacyWeb` | promotion colours and tagline; book source; the exact web values and screenshot path for each arena |

Every surface is an `FBannonArenaPart`: enabled flag, soft mesh, soft material, offset, rotation, size, primary/secondary colour, emissive, `FBannonArenaImage` (texture, source path or generator id, native 2K canvas size) and an LED mode. A slot with no mesh builds an engine basic-shape placeholder at the correct real size. Filling the slot with art replaces it without a code change.

### World convention

1 UU = 1 cm. Ring centre is at the origin, the arena floor is Z = 0 and the mat top is Z = `ring.matHeightCm`. The entrance axis runs along −X (stage, tron and ramp), the hard cam is on +Y and announce is on −Y. This matches 2K's side labels.

### Mobile-first notes

- Barricade segments go into one instanced component, as in the web build where ropes, pads and rings were instanced to cut draw calls.
- Only the first `mobileDynamicLightBudget` spot lights (default 4) are movable; the rest are Stationary so they can bake. Moving broadcast heads (`bMoving`) are always movable, and all lights except the ring key ship with shadows off.
- Visual Condition maps to a post-process volume and exponential height fog in the level, not per-light work.
- Stage the JSON folder for Android/iOS with `DirectoriesToAlwaysStageAsNonUFS=(Path="Data/Arenas")` once UE is installed, or import the files to `.uasset` definitions and ship those.

## 4. How each web arena maps in

- **17 `ARENA_PRESETS`** become `<key>.json`. Colours, label, tagline, mood, barricade style and venue type come straight from the web objects. The web `venue` string selects the shell (underground→Club except BUC→Arena, stadium→Stadium, hall→Hall, dojo→Dojo, backyard→Backyard, cage→Cage, warehouse→Warehouse, gym→Gym, neon→Neon; STICKUP→Cathedral per its "cathedral" mood).
- **Ring size per promotion:** 20ft by default. It is 18ft where the real-world parallel used 18ft rings (NWC/WCW, LEGACY/NWA-Crockett, NETFED/indies, STICKUP/ECW, IRONDOJO shoot style) and 16ft for SANDLOT (backyard). OCTAGON becomes a 30ft octagon cage, matching its `cage` barricade style. These are rebuild choices; the web build uses one 7 x 5 m ring for all of them, and that value stays recorded in `legacyWeb.values`.
- **3 base themes** become `theme_fire_pit / theme_ice_cage / theme_void_dojo.json`. VOID keeps the web behaviour: no stage, ramp, crowd, barricades, ropes or posts.
- **5 environments** become `env_*.json`, with ring shape None and the MDickie GLB tiles and props in `props[]` (still as GLB sources until they are imported).
- **6 economy venues** become `venues/*.json` shells.
- **Canon-only:** `canon_the_pit.json` (Book 5 The Pit: warehouse / cooling tower, steel cable ropes, guardrails).

The web arenas themselves are not modified.

## 5. Verification run (without UE)

- `node tools/arenas/export_web_arenas.cjs --check` passes, so the committed JSON matches what the web build defines.
- `node tools/arenas/validate_arena_json.cjs` passes: 18 structs, 8 enums, 26 arenas; every key is a real UPROPERTY, every enum value exists, and every ring, rope, barricade and prop count is inside the real-world limits.
- `node scripts/verify_unreal_modules.cjs` checks the structural wiring. It is not a compile.

## 6. Next, once UE 5.8 is installed

1. Compile `unreal/` (BannonEngine picks up `Public/Arena` automatically) and fix whatever the real compiler flags. This code has never been through UHT or a compiler.
2. Add `+PrimaryAssetTypesToScan=(PrimaryAssetType="BannonArena",AssetBaseClass=/Script/BannonEngine.BannonArenaDefinition,Directories=((Path="/Game/Data/Arenas")))` to `DefaultGame.ini`.
3. Write a small editor utility that runs `UBannonArenaJsonLibrary::ListArenaFiles()` and creates one `UBannonArenaDefinition` asset per file.
4. Make a test map with `ABannonArenaBuilder` + `ArenaJson="buc.json"`, then screenshot every arena from the same two cameras the web capture used, so the before/after pairs line up with `docs/arenas/img/`.
5. Replace placeholders slot by slot with production meshes: ring kit (posts, pads, steps, aprons), stage kits per shell, titantron/mini-tron frames, barricade kits (broadcast, guardrail, LED, cage), announce tables, crowd (instanced, LOD'd), ribbon boards. Render the generated textures (`gen:tron(...)`, `gen:apron(...)`, `gen:ribbon(...)`) to real 1024x512 / 1024x256 / 1024x128 images.
6. Hook Visual Condition to a post-process volume and height fog, the entrance director to `GetStageFrontCm()` / `GetRampEndCm()`, and rope physics to `ApplyToArenaActor()`.
7. Build an in-game arena creator UI over the same spec (category tabs as in §3), saving with `UBannonArenaJsonLibrary::SaveArenaFile`.
8. Any WWE 2K arena-creator files the owner's assigned person supplies drop into the same `FBannonArenaPart` mesh/material/texture slots (see `HANDOFF_OWNER_REQUESTED_SOURCE_INTEGRATION.md`).
