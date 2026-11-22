# WWE 2K26 Table Decode Status

Every `.jsfb` table in bakedfile02 (197 files) + the bf03 `Environment/`
subset, with decode status as of 2026-11-22. Decoder:
`tools/jsfb/jsfb_dump.py` (recursive FlatBuffers walker, no schema) +
`tools/jsfb/params_probe.py` (memoized structural probe for group files).
Survey: `survey-bf02.json` in the data-code workdir
(`bannon-full-2k26-pull/data-code/`).

Status key: **LANDED** = decoded + in the repo on muse/web-upgrade.
**THIS LANE** = decoded by data-code, landing in this program's PRs.
**OTHER LANE** = decoded elsewhere (do not redo). **BLOCKED** = needs
something (named). **TODO** = not yet decoded.

## Decoded by this lane (landing now)

| File(s) | Rows | Landed as |
|---|---|---|
| Characters/CharacterMapping.jsfb | 796 | `assets/data/wwe2k26-character-assembly.json` |
| Characters/CostumesTable.jsfb | 1,846 | `assets/data/wwe2k26-costumes.json` |
| Roster/CharProfileTable.jsfb | 922 | `assets/data/wwe2k26-char-profiles.json` |
| Props/PropsData/PropsData_AssetMap.jsfb | 859 | `assets/data/wwe2k26-props.json` |
| Environment/ArenaDefs/ArenaDefinition_*.jsfb (32 of 198) | 11–18 slots each | `assets/data/wwe2k26-arena-definitions.json` |
| Movies/MovieRegistry.jsfb | 3,582 | `assets/data/wwe2k26-movies.json` |
| Movies/SuperstarTronPackages.jsfb | 524 | `assets/data/wwe2k26-movies.json` |
| Logo/SuperstarLogos.jsfb | 472 | `assets/data/wwe2k26-logos.json` |
| Logo/CrowdSigns.jsfb | 1,549 | `assets/data/wwe2k26-logos.json` |
| Logo/ArenaLogos.jsfb | 383 | `assets/data/wwe2k26-logos.json` |
| Logo/WWEDesigns.jsfb | 698 | `assets/data/wwe2k26-logos.json` |
| Belts/_Jtables/BeltDataTable.jsfb | 112 | `assets/data/wwe2k26-belts.json` |
| Belts/_Jtables/BeltPartsDataTable.jsfb | 159 | `assets/data/wwe2k26-belts.json` |
| Gameplay/GameplayGroup.jsfb | 74 sections | `assets/data/wwe2k26-gameplay-params.json` (structural probe; sections UNLABELED) |
| Gameplay/MotionParameter/MotionParameterGroup.jsfb | 11 sections | `assets/data/wwe2k26-motion-params.json` (structural probe; sections UNLABELED) |
| CAS/SuperstarDataTable.jsfb | 20 nested tables | `assets/data/wwe2k26-superstar-data.json` (structural probe) |
| Roster/TagFinisherData.jsfb | 31 | `assets/data/wwe2k26-misc-tables.json` |
| GMMode/DCGs/StarPhrases.jsfb | 63 | `assets/data/wwe2k26-misc-tables.json` (+SDB text, 59/59) |
| Promo/PromoMicrophoneMapping.jsfb | 5 | `assets/data/wwe2k26-misc-tables.json` |
| CAS/CorrelationControl.jsfb | 110 | `assets/data/wwe2k26-misc-tables.json` |
| Features/MyCAREER/.../SocialMediaThumbnails.jsfb | 25 | `assets/data/wwe2k26-misc-tables.json` |
| BattlePass/BattlePassTable.battlepass.jsfb | 1 + 120 rewards | `assets/data/wwe2k26-misc-tables.json` |
| BattlePass/BattlePassStyleTable.jsfb | 1 | `assets/data/wwe2k26-misc-tables.json` |
| Cutscene/ListData/HideEntranceSubModelData.jsfb | 17 | `assets/data/wwe2k26-misc-tables.json` |
| Sdb/StringDatabases.jsfb | 6 | `assets/data/wwe2k26-misc-tables.json` |
| Cutscene/CutsceneNoRegistry.jsfb | 2,252 | `assets/data/wwe2k26-misc-tables.json` (compact) |

Also decoded structurally (not landed as data — findings in the assembly
docs): Arena/ArenaData.jsfb (198 rows — hash-join field labels; the decode
itself is lane (e)'s), Arena/ArenaList_DefaultDisplayedArenas.jsfb (17),
Movies/MovieDataTable.jsfb (parent of MovieRegistry + TronPackages),
Environment/PropsSet samples (ClassicAT + CAA_1 — struct shape).

## Already decoded elsewhere (DO NOT redo)

| File(s) | Rows | Where |
|---|---|---|
| CAS/jtables/*.jsfb (54 tables) | 14,440 parts | PR #224 / #257 — `assets/creation/wwe2k26-caw-parts*.json` |
| CAS part names | 14,404 | PR #258 — `assets/creation/wwe2k26-caw-part-names.json` |
| Sdb/* (6 languages × main + Orion) | 112,310 ENG strings | PR #257 — `assets/data/wwe2k26-sdb/` |
| Roster/CharMoveSetDataTable.jsfb | 673 movesets | movesets lane — lane (c) owns |
| MoveData/CAMMoveData.jsfb | 14,999 moves | movesets lane — lane (c) owns |
| Roster/MoveSetPatch.jsfb | 9 | lane (c) owns |
| Orion/* (408 files incl. registries, quests, rewards) | — | island-jsfb lane, PR #197 — `assets/data/godwithin/island/*` |
| Entrances/*, MatchCreator/*, Universe/*, Stable/TeamsTable, GMMode/stars | — | PR #174 / #257 |
| CAS/SampleData.sample.jsfb | 1,018 | CAW lane (sample data) |

## Owned by sibling lanes (in progress)

| File(s) | Owner |
|---|---|
| Arena/ArenaData.jsfb + ArenaList (decode) | lane (e) arena-files |
| Environment/PropsSet/*.jsfb (73 files, full decode) | lane (e) arena-files (needs struct-aware parser) |
| Environment/ArenaDefs/ArenaDefinition_*.jsfb (remaining 166) | lane (e) arena-files (needs bf01 extraction) |
| Environment/PostProcess/PostProcess_*.jsfb (116) | lane (e) / arena program (not yet decoded) |
| Roster/CharMoveSetDataTable + CAMMoveData + MoveSetPatch | lane (c) moves |

## TODO (not yet decoded, no owner)

| File(s) | Rows | Notes |
|---|---|---|
| CreateShow/*MenuAssetData.jsfb (6 files) | 32–311 | Create-A-Show menus; hash-joinable against catalogs |
| Entrances/EntranceListData.jsfb, VictoryListData.jsfb | 6 each | group files (root records are headers) |
| Entrances/SuperStarTronSetup.jsfb | 302 | tron setup per superstar |
| Features/MyCAREER/.../RISEMatchLists.jsfb | 1 | group file |
| UI/Screens/CAS/CAS_Screens.jsfb | 199 | CAS screen definitions |
| Environment/PropsSet/Deprecated_PropSets/*.jsfb (6) | 34–46 | deprecated sets; decode with the 73-file program |

## Survey anomalies

- `MatchCreator/MatchCreatorTables.jsfb`: root count reads garbage
  (4,294,939,390) — group file, already decoded elsewhere.
- `Universe/DataTables/UniverseData.jsfb` + `Orion/WeaponPropRegistry/
  RewardsOrionWeaponPropRegistry.jsfb`: nonstandard roots, survey errors —
  both already decoded elsewhere.
- `CAS/SuperstarDataTable.jsfb`: survey count 6 is the root record count;
  the real content is 20 nested tables (see the probe).

## Blockers (see BLOCKED.md in the data-code workdir)

1. **Tier 4 CAKs** (bf51 corrupt in FitGirl; bf52/60/61/80 unreachable;
   fg-02 unextracted) — every unresolved hash in the tables above points
   here. DODI pull queued behind the Oracle +200 GB expansion, blocked on
   the locked Oracle account (Mars's password-reset call).
2. **Params section semantics unlabeled** — no schema ships with the game;
   GameplayGroup's 74 sections and MotionParameterGroup's 11 sections need
   experimental mapping by the working-game program.
3. **CharProfile field semantics unlabeled** — same cause.
4. **PropsSet full decode** needs a struct-aware parser (lane (e)).
5. **15th CAK number** unidentified publicly (see `docs/2K26-CAK-CATALOG.md`).
