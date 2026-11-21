# The Island folds into God Within — fold-in map

**Status: v1 wired — 2026-11-20.** Engine brick `BANNON_GODWITHIN_ISLAND` (v1.0.0)
in `BANNON_v150.html` + `BANNON_v150.src.html`. Data in
`assets/data/godwithin/island.json` + `island-files.txt` (896 catalog paths).
Headless harness: 127/127 pass (`tools/godwithin-island/harness.cjs`).

**The rule (Mars, 2026-11-20): the Island is NOT a separate mode.** There is no
Island menu entry, no Island mode select, no separate Island game. The Island's
open hub and all of its stuff fold into God Within — you walk out of the locker
room, through the arena and the parking lot, onto the street, and the Island is
there, as part of the same world.

**What this is:** WWE 2K26's Island mode (internal name **Orion**) was studied
from the game's file catalogs — the 2K26-everything sweep (PR #174) inventoried
it from the five CAK catalogs (51,899 entries). **No code was copied from 2K26
and no .jsfb file was decoded.** Everything in the brick is Bannon's own
original code, built on the modules that already ship. Every Island value below
is either a real catalog fact (file names, counts, folder structure) or a
**Bannon assignment** — a choice we made, labelled as such. Where the real
content lives inside an unextracted .jsfb, the brick wires the STRUCTURE and
says the content is pending. Nothing is invented as 2K26 fact.

## The design choice: a new brick that plugs into PR #186

PR #186 (`muse/godwithin-we-dw`, open + mergeable) built the God Within
foundation brick `BANNON_GODWITHIN_WE_DW` (v1.0.0): the canonical hub path
(locker room → arena → parking lot → street → junction → suburbs/trailer park),
the daemon core, backstage-as-space, the Devil Within gauntlet, Evil Symbols,
camera selector, and the `bannon_godwithin_v1` save.

This lane ships a **new brick, `BANNON_GODWITHIN_ISLAND`, that plugs into it**
— not an edit of the PR #186 file. Three reasons:

1. **The branches are independent.** This PR is vs `muse/web-upgrade`, which
   does not contain PR #186 (unmerged). Editing a file that isn't in our base
   would make the two PRs conflict by construction. Separate bricks merge
   cleanly; the deploy coordinator lands both.
2. **The established pattern.** Every Bannon brick is a standalone IIFE that
   feature-detects the modules it layers on. This brick feature-detects WE_DW:
   when present it extends WE_DW's hub path (`fullPath()` prepends WE_DW's
   seven hub steps and continues the Island from Main Hub) and travels through
   `WE_DW.goHub` (vehicles, plane fare); when absent it runs standalone on
   `BANNON_LIFE` with its own spine.
3. **Reviewability.** The Island is a big surface (30 zones, 16 quests,
   factions, towers, shops, props). Its own file keeps both bricks readable.

**Save split (deliberate).** The Island keeps its own key,
`bannon_godwithin_island_v1`, and mirrors a summary into
`bannon_godwithin_v1.island` **only when that key already exists** — it never
creates it. Reason: WE_DW's `load()` returns any parsed `v:1` object verbatim,
so a fresh Island-shaped object would leave WE_DW without `gauge`/`form` and
its `gain()` would go NaN. The saves lane (God Within expansion stream 3)
snapshots both keys per person.

## The walkable flow — locker room → arena → parking lot → street → the Island

The spine is PR #186's hub path. The Island attaches at the street. The full
walkable path is 30 zones:

```
locker room → arena → parking lot → street → Main Hub
  → Anarchy district → Ring of Anarchy → Anarchy shop
  → Malice district → Ring of Malice
  → Shadows district → Ring of Shadows → Shadows shop
  → Tradition district → Ring of Tradition → Tradition shop
  → arcade → Barber → Face Paint → Ink → CAS booth
  → Driporium → Mask → Nike → Truthwear
  → Fanatics → Jordan → Hurricane → Limited Edition → My Booth
```

It is walkable on foot, not a menu: `BANNON_LIFE`'s exit graph links every
place to the transit hubs + its neighbours, and the edge-walk exits (walk past
the edge, keep walking) move you between places. The brick proves it instead of
assuming it: `walkable()` runs a BFS over the live LIFE exit graph from the
first resolved place and reports whether every distinct place on the path is
reachable. The harness asserts it against a stub graph mirroring the real one.

**Zone resolution — by env id, not by LIFE role.** `BANNON_LIFE.roleOf` never
returns `BACKSTAGE` or `PARKING` (both fall to `STREET`), so PR #186's hub
resolves those two spine steps to `null` in the base. This brick resolves by
**env id first** (exact match in `LIFE.places()`), then name pattern, then the
curated fallback chain, then LIFE role, then the nearest STREET place. The
fallback chain comes before the role step on purpose: the role step would
return the first STREET place — the locker room — as a district's fallback,
which is the wrong place. Fallbacks matter because `BANNON_WORLD` loads the
MDickie venues asynchronously: `LIFE.start()` rebuilds the place graph on every
roam entry, so the venues are normally in the graph by then, but if the fetch
races or fails, every zone still lands somewhere sensible (district → street,
ring → arena, shop → its district or the street).

## Fold-in map 1 — Island zone → God Within zone

| Island world (2K26 catalog path) | God Within zone | Resolves to | How |
|---|---|---|---|
| God Within spine (PR #186 hub) | Locker Room | `BACKSTAGE` | exact env id |
| God Within spine (PR #186 hub) | Arena | `ARENA` | exact env id |
| God Within spine (PR #186 hub) | Parking Lot | `PARKING` | exact env id |
| God Within spine (PR #186 hub) | Street | `CITY` | exact env id |
| `Overworld_26/Main_Hub` (4 files) | Main Hub | `LOC_SQUARE`, fallback `CITY` | exact / fallback |
| `Overworld_26/Ring_Of_Anarchy` (4) | Anarchy District | `LOC_BLOCK_SOUTH`, fallback `CITY` | Bannon assignment |
| `Overworld_26/Ring_Of_Malice` (4) | Malice District | `LOC_BLOCK_NORTH`, fallback `CITY` | Bannon assignment |
| `Overworld_26/Ring_Of_Shadows` (5) | Shadows District | `LOC_BLOCK_EAST`, fallback `CITY` | Bannon assignment |
| `Overworld_26/Ring_Of_Tradition` (4) | Tradition District | `LOC_BLOCK_WEST`, fallback `CITY` | Bannon assignment |
| `Interiors/RingOfAnarchy` (7) | Ring of Anarchy | `LOC_RING_SQUARE`, fallback `ARENA` | Bannon assignment |
| `Interiors/RingOfMalice` (5) | Ring of Malice | `LOC_ARENA`, fallback `ARENA` | Bannon assignment |
| `Interiors/RingOfShadows` (7) | Ring of Shadows | `LOC_CINEMA`, fallback `ARENA` | Bannon assignment |
| `Interiors/RingOfTradition` (8) | Ring of Tradition | `ARENA` | Bannon assignment |
| `Overworld_26/Global` (7) | — (shared systems) | engine lights/FX/culling | not a zone |
| `Shops/Anarchy` (3) | Anarchy Shop | `LOC_BLOCK_SOUTH` (in its district) | Bannon assignment |
| `Shops/Barber` (3) | Barber | `LOC_BARBER_SHOP` | exact match |
| `Shops/Driporium` (3) | Driporium | `LOC_STORE_CLOTHES` | Bannon assignment |
| `Shops/FacePaint` (3) | Face Paint | `LOC_BARBER_SHOP` (shared w/ Barber) | Bannon assignment |
| `Shops/Fanatics` (3) | Fanatics | `LOC_STORE_SPORTS` | Bannon assignment |
| `Shops/Hurricane` (3) | Hurricane | `LOC_STORE_SPORTS` (shared) | Bannon assignment |
| `Shops/Ink` (3) | Ink | `LOC_STUDIO` (tattoo studio) | Bannon assignment |
| `Shops/Jordan` (3) | Jordan | `LOC_STORE_SPORTS` (shared) | Bannon assignment |
| `Shops/LimitedEdition` (3) | Limited Edition | `LOC_STORE_TECH` | Bannon assignment |
| `Shops/Mask` (3) | Mask Store | `LOC_STORE_CLOTHES` (shared) | Bannon assignment |
| `Shops/Nike` (3) | Nike | `LOC_STORE_CLOTHES` (shared) | Bannon assignment |
| `Shops/Shadows` (3) | Shadows Shop | `LOC_BLOCK_EAST` (in its district) | Bannon assignment |
| `Shops/Tradition` (3) | Tradition Shop | `LOC_BLOCK_WEST` (in its district) | Bannon assignment |
| `Shops/Truth` (3) | Truthwear | `LOC_STORE_CLOTHES` (shared) | Bannon assignment |
| `Shops/Common` (3) | — (shop framework) | `LIFE.buy` / `LIFE.stock` | not a place |
| `Booths/CAS` (4) | CAS Booth | `LOC_STUDIO` (creation space) | Bannon assignment |
| `Booths/MyBooth` (3) | My Booth | `LOC_HOTEL` (your space; HOME) | Bannon assignment |
| `Booths/Common` (2) | — (booth framework) | shared booth systems | not a place |
| `TALK_Arcade` background | Arcade | `LOC_ARCADE` (talk/interact spot) | Bannon assignment |
| `Testing/DCSTestLevel` + `TestLevel` (14) | — (excluded) | dev-only test levels | not player content |
| `Overworld/ibl` (1) | — (excluded) | leftover 2K25 illumination | superseded by Overworld_26 |

Several Island shops share one Bannon storefront until the world grows more
storefronts — the shop's identity (name, stock theme, faction) is the Island's;
the floor it stands on is Bannon's. Malice has no faction shop world file in
2K26 (only Anarchy/Shadows/Tradition do) — its district shop is the district's
shared storefront.

## Fold-in map 2 — Island quest → God Within quest / story beat

21 files under `Orion/Quests`: **16 story quests** + `QuestStoryLines` /
`QuestMessages` / `QuestReleaseDates` / `quests.jsfb` (system) + `DCSQuestTest`
(test). Story **text** lives inside the unextracted `Story_*.jsfb` files and
`Subtitles/Subtitle_Orion.jsfb` — the brick wires the chains (real IDs, real
file footprints, district/faction assignment) with **Bannon stand-in
objectives** (talk in the district, win in the faction ring, visit the faction
shop) until the text is extracted. The stand-ins are the Island quest shape
(talk / fight / explore), not invented story beats.

| Island quest file | God Within quest | Series → faction (Bannon assignment) | Content footprint |
|---|---|---|---|
| `Story_5A.jsfb` | 5A — the intro quest (open at start) | intro (no faction) | `Features/Orion/5A` — 14 files |
| `Story_101A.jsfb` | 101A | 101 → Anarchy | 15 files |
| `Story_102A.jsfb` | 102A | 101 → Anarchy | 15 files |
| `Story_103A.jsfb` | 103A | 101 → Anarchy | 15 files |
| `Story_110A.jsfb` | 110A | 110 → Malice | 11 files |
| `Story_111A.jsfb` | 111A | 110 → Malice | 3 files |
| `Story_112A.jsfb` | 112A | 110 → Malice | 18 files |
| `Story_120A.jsfb` | 120A | 120 → Shadows | 11 files |
| `Story_121A.jsfb` | 121A | 120 → Shadows | 3 files |
| `Story_122A.jsfb` | 122A | 120 → Shadows | 18 files |
| `Story_130A.jsfb` | 130A | 130 → Tradition | 9 files |
| `Story_131A.jsfb` | 131A | 130 → Tradition | 3 files |
| `Story_132A.jsfb` | 132A | 130 → Tradition | 25 files |
| `Story_400B.jsfb` | 400B | 400B (no faction) | no Features folder |
| `Story_410B.jsfb` | 410B | 400B (no faction) | no Features folder |
| `Story_420B.jsfb` | 420B | 400B (no faction) | no Features folder |

**Progression (Bannon rule — real gating is in `QuestStoryLines.jsfb`):**
5A is open at start; clearing it opens the four series openers (101A/110A/120A/
130A); each quest opens the next in its series; clearing all 12 faction quests
opens the 400B chain (400B → 410B → 420B). Completion pays $100, +500 faction
XP, +200 RPG XP, and a hall record.

**Quest content still to land:** `Features/Orion/GhostwriterMatches` (25 files)
are the story matches for quest chains — run as challenge matches in the
quest's faction ring. `Features/Orion/Data` (70 files) + `OrionMaster.jsfb` is
shared quest data. The 22 `Features/Orion` folders with no matching quest file
(201A–234A, 300A–350A, 132 files) are quest-step content (cutscenes/matches)
unassigned until extraction. `Features/Orion/10000IntroVideo` (4 files) is the
intro video — the God Within intro announce covers it for now.

## Fold-in map 3 — Island mechanic → God Within system

| Island system (2K26 files) | God Within system | Status |
|---|---|---|
| Factions — Anarchy / Malice / Shadows / Tradition (+ Scrapyard XP table only) | `chooseFaction` / `addXp` / `factions()` — allegiance + per-faction XP; your faction pays +25% quest XP (Bannon rule) | wired |
| XP tables — `XPDataTable` + 5 faction tables | Per-faction XP tracks + global Island XP; a slice mirrors to `BANNON_RPG.grantXP` | wired (values pending) |
| Ranks — `BaseRankSystem` / `RankSystemsTable` / `RankIconTable` | Numbered rank tiers 1–10, **tunable** thresholds (real names/thresholds in the unextracted .jsfb) | wired (structure) |
| Prestige — `PrestigeLevelTable` / `PrestigeIcons` | Prestige levels past rank 10 (tunable) | wired (structure) |
| TowerMode — `TowerModeConfigurations` / `NodeDisplayInfoList` / `OptionList` + `OrionTowersMachine` | Tower engine: 4 towers (one per faction ring), 5 nodes each, node options (heal / XP Rush / gamble), opponents are real roster bodies, KO-detected progression | wired (tower/node counts are Bannon defaults until extraction) |
| Matches — `OrionMatches` / `OrionMatchParts` | Island challenge matches: 1v1 vs a roster NPC in a faction ring (`startIslandMatch`) | wired |
| Rewards — `OrionRewards` / `OrionRewardInfoTable` | `grantReward`: LIFE money + RPG XP + CAS-part unlocks + badges | wired |
| Badges — `BadgeData` / `BadgeBoostData` | Badge framework + 6 **Bannon** badges (First Steps, District Regular, Tower Climber, Tarot Reader, Faction Max, Island Tour) | wired (real list pending) |
| Boosts — `BoostDataTable` / `BoostEffects` | Boost framework + 2 **Bannon** boosts (XP Rush +25% XP, Heavy Hands +10% damage) | wired (real list pending) |
| Mods & Stips — `EnumModsData` / `EnumStipsData` | Tower nodes carry mod ids; the framework honours them once the enums are extracted | framework only |
| Events — `EventTable` / `EventRewardModifiers` / `EventTriggerLocationsData` | Event scheduler: register/trigger/check against the LIFE clock + zone entry. **Zero events ship** — the list is in `EventTable.jsfb` | framework only |
| Championships — `ChampionshipDefinitionTable` | 4 faction championships, one per ring — defended by clearing the faction tower | wired |
| Superstar Registry — `RewardsOrionSuperstarRegistry` / `NonRewardedOrionSuperstarRegistry` | Island NPC registry: Becky Lynch, Maxxine Dupri, R-Truth (grounded in `Orion/GameObjects`) + MyCAS/BotCAS; bodies come from `LIFE.populate`; TALK routes through `OPEN_WORLD.startQuestTalk` | wired (registry contents pending) |
| CAS Parts Registry — Available / DLC / Purchasable / Rewards (4 files) | Shop stock (purchasable) + reward unlocks; shops sell through `LIFE.buy`/`LIFE.stock` until extraction | wired (part lists pending) |
| Weapon Prop Registry — `RewardsOrionWeaponPropRegistry` | Reward weapons | pending |
| Props — 19 files under `Orion/Props` | Held weapons (fire extinguisher, push broom, table, chair stool, spray can) + interactables (apple, phone, camera, rag, match stick) | wired |
| Tarot cards — 7 named + deck | Collectibles: walk-near pickup (Evil Symbol pattern), 8 total; the deck appears in the locker room once the other seven are found | wired |
| Orion Mask — `Props/9395_Orion_Mask` (.mcd + .mtls + 2 textures) | CAS part — mask shop stock ($150), unlock recorded in save (wearable via the CAW lane) | wired |
| Character Builder — `FactionIconsTable` + `OrionCharacterBuilder` state machine | Faction choice (`chooseFaction`); builder flow belongs to the roster-select lane (stream 2) | split |
| State machines — `OrionSyncAttributes` / `OrionTowersMachine` | Attribute sync → `BANNON_RPG` stats; towers machine → the tower engine | wired |
| Hall of Fame — `HallOfFameDataTable` | Records — cleared towers/quests in the save; the hall UI lists them | wired |
| Banners — `Banners.jsfb` | Player banner (cosmetic, in save) | wired |
| Leaderboards — `Leaderboards_Orion.jsfb` | Local bests only (tower bests, quest times) — no server offline | wired (offline) |
| Paybacks — `PaybacksTable.jsfb` | Engine payback system (`BANNON_PAYBACKS` when present; the engine has 40 payback mentions) | hooked |
| DLC Entitlements — `EntitlementsGroupTable.jsfb` | N/A offline (live-service entitlements) | not replicable |
| VC — `OR_GetVC` (premium currency) | Does not exist offline — purchases cost LIFE money | mapped to money |
| Locations — `OrionLocations` / `QuestStepLocations` | The brick's zone table is the Bannon equivalent until extraction | pending |
| Strings — `Subtitle_Orion.jsfb` + `Sdb/*_Orion.sdb` (6 languages) | **Top extraction target** — the Island's dialogue + quest text | pending |
| Havok — `Orion_Arena.hkt` + `Orion_Blockout.hkt` | Island arena collision | physics lane |
| Particles — `Orion_amb_FX` (39 files: butterflies, fireflies, teleport, lava, torches, volcano, smoke) | Ambient Island FX | FX lane |
| UI — 12 Orion screens + 103 Projects + 63 Assets | Every screen folds into a God Within panel (see below) — no separate Island menu | wired |

## The 12 Orion screens → God Within panels

| 2K26 screen | God Within surface |
|---|---|
| `Orion_Screens` (main) | Island panel — `☰ ISLAND` in the God Within banner |
| `OrionPauseMenu_Screens` | existing pause menu |
| `OrionPauseCharacterEdit_Screens` | character edit — roster-select lane (stream 2) |
| `OrionStoreMenu_Screens` | shop panel (per-shop, from the Island panel) |
| `OrionChampionships_screen` | faction championships panel (4 faction titles) |
| `OrionTowers_Screens` | tower panel (from the Island panel) |
| `OrionEventsMenu_Screens` | events panel (from the Island panel; empty until `EventTable` extraction) |
| `OrionCompetitiveMenu_Screens` | ranks panel (faction ranks + prestige, from the Island panel) |
| `OrionSuperstarMenu_Screens` | Island NPC registry (in the Island panel) |
| `OrionTaunts_screen` | `BANNON_TAUNTS` (engine taunt system) |
| `OrionWhosOnlineMenu_Screens` | who's here — `LIFE.whoIsHere` (offline equivalent; no server) |
| `CharacterBuilder/OrionCharacterBuilder_Screens` | MyCAS builder — the CAW lane + roster-select lane |

## What the engine already had (do not redo)

| System | Already wired | Where |
|---|---|---|
| Roam clock, needs, money, travel, edge-walk exits | `BANNON_LIFE` | `BANNON_v150.src.html` ~49122–50030 |
| God Within spine (roam, TALK/CHALLENGE/LEAVE) | `BANNON_GODWITHIN` | ~43320 |
| Open world (brawl, quest talk) | `BANNON_GODWITHIN_OPEN_WORLD` | ~44367 |
| Hub path, daemon core, gauntlet, Evil Symbols, camera | `BANNON_GODWITHIN_WE_DW` (PR #186) | `tools/godwithin-we-dw/` |
| NPC schedules, NPC bodies, contracts, promos, rivalries | `BANNON_LIFE` / `BANNON_UNIVERSE` | see PR #186 doc |
| Training, meetings | `BANNON_LEGACY` | see PR #186 doc |
| RPG XP | `BANNON_RPG` | ~43863 |
| Environments (ARENA, BACKSTAGE, PARKING, CITY, JAIL, GYM) + 54 MDickie venues | `BANNON_ENVIRONMENTS` / `BANNON_WORLD` | ~43709 / ~43814 |
| Taunts, paybacks | `BANNON_TAUNTS` / payback system | engine |
| 2K26 modes structure (incl. Island counts) | `BANNON_2K26_MODES` (PR #174, unmerged) | `tools/bricks-2k26/` |

## What this build adds

1. **The Island hub, walkable** — 30 zones on the spine + Main Hub + four
   districts + four rings + fourteen shops + two booths + the arcade, resolved
   to real LIFE places by env id with a curated fallback chain; `walkable()`
   proves the path is connected over the live exit graph.
2. **The 16 Island quests as God Within chains** — real IDs + file footprints,
   series gating, district/ring/shop objectives tracked live (TALK wrap, KO
   poll, zone poll, buy wrap), rewards + hall records on clear.
3. **Factions, XP, ranks, prestige** — five XP tracks, numbered rank tiers
   (tunable), prestige, faction choice with a +25% own-faction bonus.
4. **Towers** — four node-climbs against real roster bodies, with node options,
   KO-detected progression, and tower clears defending the faction titles.
5. **Island matches** — challenge matches in the faction rings, with quest
   progress + rewards on the win.
6. **Shops** — fourteen shops selling through `LIFE.buy`/`LIFE.stock`, plus the
   Orion Mask as a buyable CAS part.
7. **Props + tarot** — five held weapons (registry + pickup/drop + Bannon
   damage values for the roam-combat lane), five interactables, and the 8-card
   tarot collectible set.
8. **Events framework, badges, boosts, NPC registry, championships, hall,
   banner** — all live as systems; the content tables that are still inside
   unextracted .jsfb files are labelled pending, never invented.
9. **The Island panel** — `☰ ISLAND` in the God Within banner: walk the path,
   pick a faction, start quests, run towers, use props, track tarot/zones/badges.

## Limits — what v1 does NOT claim

1. **No .jsfb contents.** Quest text, dialogue, rank names/thresholds, tower
   configs, the event list, registry contents, badge/boost/mod lists, match
   rules, and reward tables all live inside unextracted .jsfb files. The brick
   wires structure and labels every stand-in. Extraction order (by
   player-facing value) is in `assets/data/godwithin/island.json`
   (`pending_extraction`) — `Subtitle_Orion.jsfb` + `ENG_Orion.sdb` first.
2. **Rank thresholds, tower/node counts, quest gating, and series→faction
   assignment are Bannon defaults**, not 2K26 facts. They are labelled as such
   in the code, the data file, and this doc, and they change when extraction
   lands the real tables.
3. **No live-game verification.** The brick is verified headless (127/127)
   against stubs mirroring the real engine signatures — not yet played in the
   live game. The panel is a browser-only surface (the harness can't exercise
   DOM/rAF). Live verification (walk the path, run a tower, clear a quest) is
   owed before any claim that it plays right.
4. **The roam-combat lane owns the hit path.** This brick exposes the weapon
   registry + `heldProp()` + `propDamage()`; the combat lane (stream 5) wires
   held weapons into strikes. Same split as PR #186's `canHit()`.
5. **The roster-select lane owns character picking** (stream 2) and the saves
   lane owns per-person saves (stream 3). This brick's save key is one of the
   keys the saves lane snapshots.
6. **The arenas lane grows the rings.** With 3 ARENA-role places in the base
   world, the four faction rings resolve to `LOC_RING_SQUARE` / `LOC_ARENA` /
   `LOC_CINEMA` / `ARENA`. When the arenas lane lands more arenas, rings can
   get distinct arena places — the resolver picks them up by env id.

## API (window.BANNON_GODWITHIN_ISLAND)

`VERSION`, `enabled`/`setEnabled`, `save`/`load`/`state`/`resetSave`/`status`,
`zones`/`resolveZone`/`here`/`hereZone`,
`path`/`fullPath`/`walkable`/`walkTo`/`exitsHere`,
`faction`/`factions`/`chooseFaction`/`addXp`/`rankOf`/`prestigeOf`/`xpMult`/`dmgMult`,
`applyBoost`/`boosts`,
`quests`/`questStatus`/`startQuest`/`completeQuest`/`noteTalk`/`noteMatchWon`/`noteZone`,
`grantReward`/`checkBadges`,
`towers`/`towerState`/`startTower`/`endTower`/`nodeOptions`/`chooseNodeOption`,
`matchState`/`startIslandMatch`/`endMatch`,
`shops`/`shopsHere`/`shopStock`/`buyFromShop`,
`props`/`propsHere`/`heldProp`/`propDamage`/`pickupProp`/`dropProp`/`useProp`,
`tarot`/`collectTarot`,
`events`/`registerEvent`/`checkEvents`,
`islandNpcs`/`talkTo`,
`championships`/`hall`/`banner`/`setBanner`,
`panel`/`togglePanel`/`renderPanel`/`tick`,
`data` (factions, zones, path, quests, towers, nodeOptions, props, tarot, npcs,
badges, boosts, rankXp, prestigeXp).

Kill switch: `window.BANNON_GODWITHIN_ISLAND_ENABLED = false`.
