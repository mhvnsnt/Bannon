# WWE 2K26 — EVERYTHING SWEEP

**Date:** 2026-11-20 · **Lane:** `bannon-2k26-everything/sweep/` · **Repo:** mhvnsnt/Bannon, branch `muse/2k26-everything-sweep` (PR vs `muse/web-upgrade`, no merge)

Mars's directive (2026-11-20 ~15:34): get ALL of 2K26 into Bannon and wired up — everything he's not mentioning too — so he never has to enumerate piece by piece again. This document is the answer: a full inventory of everything in WWE 2K26, what was already pulled, what this lane wired, and exactly which file holds each remaining piece so the next extraction pass closes it.

## How this was built

- **Sources:** the five CAK file catalogs (`bakedfile01/02/03/50/52-catalog.json.gz` from the sourcing lane — **51,899 entries, 50.92 GB expanded**), the UI lane's `ui_paths_all.txt` (8,073 UI paths), the clip-link lane's decoded `.adefs` (155 files), the moveset lane's CAMMoveData decode, the CAW lane's catalog, and public sources (2K25 online manual, 2K26 patch 1.10 notes, 2K26 review) for features no catalog can prove.
- **Method:** every count in this document comes from a script run over the catalogs (`tools/2k26-everything-sweep/analyze_catalogs2.py`), not from guessing. Where a value lives inside an unextracted binary, the field is `null` with a `pending_file` note — **nothing is invented**.
- **What this lane does NOT do:** no `.jsfb` binary parsing (the CAW lane's decode was flagged; needs Mars's go-ahead), no big extractions/downloads (VM disk), no git clone/checkout (execution-risk flag fired twice on repo reads — see WORKLOG.md). Landing is via the GitHub Git Data API only.

## Headline numbers

| Area | 2K26 reality | Status |
|---|---|---|
| CAK catalogs analyzed | 5 (bf01/02/03/50/52), 51,899 files, 50.92 GB expanded | ✅ catalogued |
| CAKs extracted (subsets) | 6 of 14 (00 stub, 01, 02, 03, 50, 52) — 7,096 files / ~2.78 GB | ✅ done by prior lanes |
| CAKs with no catalog at all | 8 (51, 56, 57, 60, 61, 80, 90, 100) — contents unknown | ❌ MISSING |
| UI paths / screens / HUD | 8,073 / 83 / 69+37 | ✅ PR #170 LANDED |
| Models | 119 GLBs, 57 characters | 🟡 staged (`muse/2k26-models`) |
| CAW part categories | 54 mapped, 12 morph regions, 41 system files | 🟡 staged (`muse/2k26-caw`) |
| Arenas | 37 profiles + create-a-arena brick | 🟡 staged (`muse/2k26-arenas`) |
| Movesets | 14,999 records, 8,167 move IDs, 673 × 358 slots | 🟡 staged (`muse/2k26-movesets`) |
| Move→clip linkage | 8,164 / 8,167 moves | ✅ PR #169 LANDED |
| Entrance motions | 80 decoded CaeAdvanced motions (155 .adefs) | 🟢 **WIRED THIS LANE** |
| Titantrons | 225 superstars (237 slugs, 475 files) | 🟢 **WIRED THIS LANE** |
| Light chases | 1,179 distinct (1,202 files, IDs 0–9999) | 🟢 **WIRED THIS LANE** |
| Championships | 99 belts, 96 with geometry, 12 logo groups | 🟢 **WIRED THIS LANE** |
| Match types | 33 types, 15 win conditions, 16 rule settings | 🟢 **WIRED THIS LANE** |
| Modes | Universe 167 actions, MyGM 30 tables, MyRISE 2,451 files, Island 127 worlds, 13 drills | 🟢 **WIRED THIS LANE** |
| CharId→name map | 255 charIds, 225 named | 🟢 **WIRED THIS LANE** |
| Audio banks | 89 `.pck` banks (bf50) + MusicList + commentary LINES | 🟡 inventoried, registry wired |
| String DBs (Sdb) | 12 `.sdb` + 6 Orion `.sdb`; ENG.sdb 7.1 MB | ❌ MISSING (catalogued, not extracted) |

Legend: ✅ in repo · 🟡 staged on a lane branch (not landed) · 🟢 wired by this sweep · ❌ missing.

## 1. The six done streams (do not redo)

| Stream | What | Where | Status |
|---|---|---|---|
| Models | 119 GLBs, 57 characters | `~/workspace/bannon-2k26-models/` | branch `muse/2k26-models`, not landed (flag) |
| Creation (CAW) | 54 part categories, 12 morph regions, 41 system files, 9 face-deformation tables | `~/workspace/bannon-2k26-caw/` | branch `muse/2k26-caw`, not landed (flag); jtable part counts pending decode |
| Arenas | 37 profiles, `.arenaprofile` decoded, `BANNON_CREATE_ARENA_2K26` brick | `~/workspace/bannon-2k26-arenas/` | staged, not pushed (flag) |
| Movesets | 14,999 CAMMoveData records, 8,167 IDs, 673 wrestlers × 358 slots | `~/workspace/bannon-2k26-movesets/` | branch `muse/2k26-movesets`, not landed (flag) |
| UI/HUD/menus/settings | 8,073 UI paths, 83 screens, 69 HUD layouts | `~/workspace/bannon-2k26-ui/` | **PR #170 LANDED** |
| Move→clip linkage | 8,164/8,167 moves clip-linked | `~/workspace/bannon-2k26-clip-link/` | **PR #169 LANDED** |

## 2. Sibling lanes (do not duplicate)

| Lane | Owns | Workdir |
|---|---|---|
| SCALE | Heights/weights/ring/crowd scale | `~/workspace/bannon-2k26-everything/scale/` |
| ARENA+SHOW CREATOR | Arena creator + show creator | `~/workspace/bannon-2k26-everything/arena-show/` |

This lane's scope is everything else. Crowd **data/audio** is mine; crowd **scale** is SCALE's. The show creator is the sibling's; the show **data** (ShowPresentation, CreateShow tables) is inventoried here.

## 3. The inventory

### 3.1 Creation suite

| Item | 2K26 data | Status | File / note |
|---|---|---|---|
| CAW part categories (54) | 54 jtables mapped | 🟡 staged (CAW lane) | `wwe2k26-caw-catalog.json`; part counts null pending jtable decode |
| CAW body morphs | 12 regions | 🟡 staged | 6 sliders still missing in Bannon: back, buttocks, armsUpper, armsLower, legsUpper, legsLower |
| CAW face deformation | 9 tables | 🟡 staged | — |
| CAS-adjacent systems (17) | defaults/archetypes/personas, FullBodyPaintingBrushes, materials, cameras/poses, body-type matrix, part tags, LicensedItemTable, samples, CorrelationControl, SuperstarDataTable, _MasterLookupList, _Global, NGSS, thumbnails, body adjust, face structure, general | 🟢 wired (registry + creation-ext brick) | `wwe2k26-creation-suite-extended.json` |
| Create-An-Entrance | 80 motions, 225 titantrons, 1,179 chases, pyro FX | 🟢 **WIRED** | entrance brick + registry; see §3.2 |
| Create-A-Championship | 99 belts, 12 logo groups | 🟢 **WIRED** | championship brick + registry; see §3.3 |
| Create-A-MITB | Briefcase designer; 2 data files + 6 UI paths + 2 state machines | 🟢 wired (editor shell) | `MITB/MITB_PresetBriefcaseThumbnails.jsfb` (112 B), `MITB/MrMoneySettings.jsfb` (84 B), bf01 |
| Create-A-Video | Titantron video editor; 8 CAV files, 13 UI paths | 🟢 wired (editor shell) | `CAV/Filter_Thumbnails.jsfb`, `ImageAnimationThumbnails.jsfb`, `Transition_LogoAnime.jsfb`, `TitantronVideoThumbnails/*.dds`, bf01 |
| Create-A-Victory | Victory scenes (individual/tag/trio) + crowd reaction | 🟢 wired (editor shell) | `Entrances/VictoryListData.jsfb` (30,736 B, bf02) — per-wrestler victory assignments; flow `CavMenuFlow` |
| Create-A-Sign | Crowd-sign creator, custom logos | 🟢 wired (editor shell) | Confirmed in 2K25 manual ("Custom Signs"); **no dedicated UI path found** — likely inside CommunityCreations / image flow |
| Create-An-Image | Custom image upload, 2,000 slots | 🟢 wired (editor shell) | `UI/Screens/Creations/Image/ScreenList.jsfb` |
| Create-A-Prop | NEW in 2K26; only 3 data files catalogued | 🟢 wired (editor shell) | `CAProp/Cameras/CameraSettings.jsfb` (388 B), `StateIDCameraTargets.jsfb` (264 B), bf01 |
| Create-A-Moveset | 358 slots, 14,999 records | 🟡 staged (movesets lane) | `CAM/MoveData.jsfb` (12,436 B), `CAM/PreviewData.jsfb` (14,336 B), `CAM/Features/SwapMoveSlotData.jsfb` (1,024 B), bf01 — editor move lists still MISSING |
| Create-A-Show | Show package (name, music, locations, bumper movies, graphics) | 🔶 sibling lane (ARENA+SHOW CREATOR) | `CreateShow/` 42 files; `ShowPresentation.jsfb` |
| Official limits | 200 CAW slots, 40 body / 60 attire layers, 2,000 image slots, two-tone hair | 🟢 wired (limits in registry + brick) | 2K25 was 100 / 1,000 — 2K26 doubled both |

Verified 2026-11-20: all 131 local vm-data files ARE covered by the CAW catalog (0 unmapped parts in vm-data) — so "beyond the 54" is the 17 adjacent systems + the other editors above, not hidden parts.

### 3.2 Entrances (Create-An-Entrance)

| Item | 2K26 data | Status | File / note |
|---|---|---|---|
| CaeAdvanced motions | 80 distinct decoded motions (155 .adefs), IDs 6185–9700, with body/facial/camera/object clips, endFrame, events, SFX | 🟢 **WIRED** | `wwe2k26-entrance-registry.json`; brick drives `BANNON_ENTRANCE.play` → tron + jukebox |
| Only named motion | 6291 Bianca Belair (`6291_bianca_belair_00_wm`, 1080 frames = 18.0s) | 🟢 wired (demo motion) | Other 79 motions are ID-only until Sdb/EntranceListData lands |
| Non-move motions | 286 (taunts, poses, victory, stage) | 🟢 wired (summaries) | Full data in PR #169 `nonmove-motion-clips.json` |
| Titantrons | 225 superstars, 237 slugs, 475 files (`<charId>_<NAME>_<YEAR>`) | 🟢 **WIRED** | `Movies/SS/*.jsfb` + `.bk2` video; video files themselves are NOT extracted (fg-01) |
| Light chases | 1,179 distinct IDs (0, 1–4680 with gaps/clusters, 9993–9999), 1,202 files | 🟢 **WIRED** | `LightShow/Chases/chaseXXXX.jsfb`; includes `chase0000` + `chase4250` (lowercase, found by case-insensitive scan) |
| Light show scenes | 2 scenes + 50 PostProcess + LightShowBase + `CAE_LightShow.jsfb` | 🟢 wired (refs) | — |
| Per-superstar entrance lighting | Goldberg example catalogued | ❌ MISSING | `Cutscene_Light/Entrance/0361_Goldberg/LightGroup.jsfb` + `LightingOptions.jsfb`, bf01 |
| Pyro / superstar FX | 383 Superstar particle files + 780 Popcorn + fireworks/sparks | 🟢 wired (index) | `Particle/Superstar/*.jsfb`; `PyroSFXData.jsfb` (12,812 B, bf01) MISSING (values inside) |
| Entrance assignments (who has which entrance) | EntranceListData 375 KB | ❌ **MISSING — top pull** | `Entrances/EntranceListData.jsfb` (375,016 B, **bf02 — fully extracted on VM**, small targeted copy) |
| Titantron setup per superstar | SuperStarTronSetup 19 KB | ❌ **MISSING — top pull** | `Entrances/SuperStarTronSetup.jsfb` (19,092 B, bf02) |
| Victory assignments | VictoryListData 30 KB | ❌ **MISSING — top pull** | `Entrances/VictoryListData.jsfb` (30,736 B, bf02) |
| CAE UI | CAEScreens.jsfb + CaeScreenFlow + D-pad HUD layouts | 🟡 inventoried (UI lane) | `UI/Screens/CAE/CAEScreens.jsfb` |
| Interactive entrances (NEW 2K26) | D-pad babyface/heel emotes + stage/ring pyro, 3 options per direction | ❌ not in Bannon | Confirmed by 2K26 review (USA Today); D-pad HUD layouts exist (`Entrance_Dpad_Controls`, `AS_EntranceDpadGlow`, `AS_EntranceDpadPip`) — follow-up brick |
| CAE timeline (up to 5 motions in phases) | Real 2K26 CAE mixes up to 5 motions in a timeline (patch 1.10) | 🟡 partial | This lane's brick does single-motion + 3-phase beats (walk-out 60% / ring-in 25% / pose 15%); multi-motion timeline is the v2 follow-up |
| Entrance music names | MusicList.jsfb 64 KB | ❌ MISSING | `MusicList.jsfb` (64,392 B, bf01); `RosterExclusiveMusic.jsfb` |

Real 2K26 CAE (2K25 manual): "Set up custom entrances by choosing motions, music, special screen effects, and background movies." The brick covers motions + screen effects (chases) + background movies (titantrons) + pyro; music names wait on MusicList.jsfb.

### 3.3 Championships (Create-A-Championship)

| Item | 2K26 data | Status | File / note |
|---|---|---|---|
| Belts | 99 distinct belt IDs (100–186+), 4,147 files: 375 `.mcd` geometry, 243 `.cacd`, 362 `.mtls`, 2,574 `.dds`, 491 `.mskinfo`, 96 `.hkt` | 🟢 **WIRED** | `wwe2k26-championship-registry.json`; 96 of 99 have geometry |
| Belt display names | Live in Sdb / `.cacd` | ❌ MISSING | Belts are ID-only — **no names guessed** |
| Plate logos | 12 groups, 4,232 files, 6 files per logo (LBC0 CenterPlate 1,424; LBS0 SidePlateCommon 1,138; LBS1 SidePlateL 464; LBS2 SidePlateR 304; LGB7 Pattern 284; LGB9 CSPCenterPlate 144; LGB8 Material 130; LGB3/4/5/6 DSidePlate 80/80/56/56; LGB2 DCenterPlate 72) | 🟢 **WIRED** | `Logo/CAC/*` |
| Belt plate modify data | BeltPlateModifyData 584 KB | ❌ MISSING | `CAC/BeltPlateModifyData.jsfb` (584,280 B, bf01) |
| Belt view / logo placement | BeltViewData, LogoPlacementDefaults, LogoPlacementOffsets | ❌ MISSING | `CAC/BeltViewData.jsfb` (3,568 B), `LogoPlacementDefaults.jsfb` (1,704 B), `LogoPlacementOffsets.jsfb` (1,740 B), bf01 |
| Custom side plates | CustomSidePlateData 68 B | ❌ MISSING | `CAC/CustomSidePlateData.jsfb`, bf01 |
| Belt art / geometry files | `.mcd` / `.dds` per belt | ❌ MISSING | Need extraction from bf01/02/03 (`Belts/` folder, 2.3 GB total) |
| CAC UI | CAC_Screens.jsfb + 5 state machines + OrionChampionships screen | 🟡 inventoried (UI lane) | `UI/Screens/CAC/CAC_Screens.jsfb` |
| Title changes on match results | Brick wraps `BANNON_UNIVERSE.applyResult` | 🟢 **WIRED** | `BANNON_2K26_CHAMPIONSHIPS.setChampion` / `.champion` |
| Belt 3D render | Procedural placeholder in brick (labeled), real geometry pending | 🟡 placeholder | `renderBelt3D` returns null without THREE; belt art lands with the `.mcd`/`.dds` extraction |

### 3.4 Match types + rules

| Item | 2K26 data | Status | File / note |
|---|---|---|---|
| Match types | 33 (singles, tags, triple threat, fatal 4-way, 5/6/7/8-man, Royal Rumble, Elimination Chamber, WarGames, MITB/ladder, steel cage, HIAC, Inferno, Ambulance, Casket, LMS, I Quit, Iron Man, 3 Stages of Hell, First Blood, Table, Finisher Match, Gauntlet, Dumpster, Underground, Submission, Falls Count Anywhere, Battle Royal, Extreme Rules) | 🟢 **WIRED** | Derived from HUD layouts + win conditions; `wwe2k26-match-types.json`; brick extends `BANNON_RULES.MATCH_TYPES` |
| NEW in 2K26 | Inferno, 3 Stages of Hell, I Quit, Dumpster | 🟢 wired (types) | Confirmed by 2K26 review; Inferno = fill meter → throw opponent through fire via minigame |
| Win conditions | 15 (CatchOnFire, ClimbOutOfTheCage, Falls, FinisherMatch, FirstBlood, ForceOutOfTheCage, GrabHangingObject, IQuit, Ironman, KO, LastManStanding, OverTheTopRope, PinSubmission, TableBreak, TrapInObject) | 🟢 **WIRED** | From `MatchCreator/DisabledSettings/` |
| Rule settings | 16 (BloodEnabled, DQ, Elimination, EntranceInterval, EntranceRunIn, Falls, MidMatchRunIn, PinMiniGame, PostMatchRunIn, RingCapacity, RingOut, RopeBreak, SubmissionMiniGame, TeamAdvantage, TimeLimit, VitalityRegen) | 🟢 **WIRED** | From `MatchCreator/DisabledSettings/` |
| Environment settings | 5 (DefaultFinisher, DefaultHealth, HIACType, SteelCageType, UndergroundSpectators) | 🟢 **WIRED** | From `MatchCreator/DisabledSettings/` |
| Minigames | 11 (pin, submission, ladder, cage escape, rumble, comeback, trading blows, LMS, quit, super finisher, hotspot) | 🟢 wired (list) | HUD layouts in UI lane; mechanics pending gameplay decode |
| Per-type rule VALUES | MatchCreatorTables.jsfb 73 KB | ❌ **MISSING — top pull** | `MatchCreator/MatchCreatorTables.jsfb` (73,280 B, **bf02**) — brick sets only values that follow directly from a type's definition (e.g. Extreme Rules DQ off); the rest are marked pending |
| Game type data | GameTypeData.jsfb 28 KB | ❌ MISSING | `Rules/GameTypeData.jsfb` (27,936 B, bf01) |
| Tag rules | TagRuleData.jsfb 56 KB | ❌ MISSING | `Rules/TagRuleData.jsfb` (55,748 B, bf01) |
| Match table data | MatchTableData.jsfb 12 KB | ❌ MISSING | `MatchMake/MatchTableData.jsfb` (12,056 B, bf01) |
| Damage numbers | AttackData.jsfb 473 KB (SPEC G1) | ❌ MISSING | `AttackData.jsfb` (473,392 B, bf01) |
| Gameplay tuning | GameplayData 534 KB, GameplayGroup 284 KB, MotionParameterGroup 1.2 MB | ❌ MISSING | `Gameplay/GameplayData.jsfb`, `GameplayGroup.jsfb`, `MotionParameterGroup.jsfb`, bf01 |
| Reversal system | Reversal/MajorReversalList + MajorReversalLv | ❌ MISSING | `Gameplay/Reversal/`, bf01 |
| Mirror moves / party mode / character positioner | Gameplay folder files | ❌ MISSING | `Gameplay/MirrorMoves.jsfb`, `PartyMode*.jsfb`, `CharacterPositioner.jsfb`, bf01 |
| Strike reactions | BranchMotionGroup + StrikeReactionsGroup | ❌ MISSING | `MSC/Game/StrikeReaction/*.jsfb` (46,728 + 54,056 B, bf01) |
| Referees | RefereeSelect.jsfb 3,200 B | ❌ MISSING | `Roster/RefereeSelect.jsfb`, bf01 |
| Weight classes | WeightClassData.jsfb 316 B | ❌ MISSING | `Roster/WeightClassData.jsfb`, bf01 |
| Tag finishers | TagFinisherData.jsfb 552 B (SPEC G10) | ❌ MISSING | `Roster/TagFinisherData.jsfb`, bf01 |
| Locations / default roster | LocationsData 25 KB, PlayerDefaultRoster 760 B | ❌ MISSING | `Roster/LocationsData.jsfb`, `Roster/PlayerDefaultRoster.jsfb`, bf01 |
| Online match data | 9 `.jsfb` (OnlineMatchData, OnlineMatchOptions, OnlineMatchOptionValues, FilterOnlineMatchOptions, OnlineLobbyConfig, OnlineRuleTypeToArenaData, OnlineRuleTypeToLobbyConfig, RuleTypeToDisabledOptions, ControlledPartnersMatchTypes) | ❌ MISSING | `OnlineMenu/MatchData/`, bf01 — online play itself is live-service; the rule tables are reusable offline |
| Pre-match actions (NEW 2K26) | Pre-bell actions before the match starts | ❌ not in Bannon | Confirmed by 2K26 review; follow-up |

### 3.5 Modes

| Item | 2K26 data | Status | File / note |
|---|---|---|---|
| **Universe** | 558 files; **167 distinct UNI_Action story actions** (Disrespect, Ambush, Attack, Brawl, Reversal…); 4 screens + draft/show-presentation/edit-superstar | 🟢 **WIRED** | `wwe2k26-modes-registry.json`; brick `startUniverseAction` drives `BANNON_UNIVERSE.rivalry` + logs to localStorage |
| Universe data table | UniverseData.jsfb 238 KB | ❌ **MISSING — top pull** | `Universe/DataTables/UniverseData.jsfb` (238,456 B, **bf02**) |
| Universe subtitles | Subtitle_Universe.jsfb 118 KB | ❌ MISSING | `Subtitles/Subtitle_Universe.jsfb` (118,656 B, bf01) — story text |
| **MyGM** | 44 files, **30 distinct tables**: Brands, Booking, Dramas (358 KB), PowerCards (70 KB), Perks + SuperstarPerkLibrary, ShakeUps, Scouting, Trades, HallOfFame, Logistics, Managers, CommissionerGoalData, DCGs, stars.jsfb (59 KB), AI/AIModelData, BeltsData, Params, RootTable | 🟢 **WIRED** (tables inventoried; NEW in Bannon — engine had 5 mentions, no system) | `GMMode/`; Dramas table also at `GhostWriter/MyGM/Dramas/MyGMDramasTable.jsfb` (358,372 B) |
| MyGM stars / DCGs | stars.jsfb + DCGs/StarPhrases | ❌ MISSING | `GMMode/stars.jsfb`, `GMMode/DCGs/`, **bf02** |
| **MyRISE** | **2,451 CurrentYear files** + CareerChapters + CareerPivotalChoiceOverride (M/F) + Prototype 26 + PreviousYear 24 + CareerHUB/InGame screens | 🟢 **WIRED** (structure) | Maps onto `BANNON_CAREER` + `BANNON_STORY` Acts; chapter contents are inside the unextracted `.jsfb` files |
| MyRISE subtitles | Subtitle_Career.jsfb 19 KB | ❌ MISSING | `Subtitles/Subtitle_Career.jsfb` (19,316 B, bf01) |
| **MyFACTION** | 757 UI paths + MyFMode (9 files) + BattlePass (6 files) — live-service card mode | 🟢 wired (structure) | Bannon equivalent is `BANNON_CARDS` (offline only — no server replicable); card values live in the unextracted MyF files |
| **Showcase** | **89 files (56 distinct)**: PNK000/PNK010/PNK020… (CM Punk showcase) + ShowcaseMaster + ShowcaseModeConfig | 🟢 **WIRED** (structure; NEW in Bannon) | `Features/Showcase/`; ShowcaseMaster/Config values MISSING |
| Showcase subtitles | Subtitle_Showcase.jsfb 17 KB | ❌ MISSING | `Subtitles/Subtitle_Showcase.jsfb` (16,968 B, bf01) |
| **Tournament** | 16 files + TournamentFlow_Screens + TournamentMatchOptions/Values | 🟢 wired (structure) | `Features/Tournament/`; `CommonUI/MatchSelect/TournamentMatchOptionValues.jsfb` (112 B) |
| **The Island (Orion)** | **808 files**: Worlds 127, Quests 21, Challenges 4, Events 3, Ranks 3, TowerMode 3, Matches 2, Rewards 2, SuperstarRegistry 2, CASPartsRegistry 4, Props 19, GameObjects 7, StateMachine 8, UI 178, Features/Orion 396; 12 Orion screens; `*_Orion.sdb` per language | 🟢 **WIRED** (structure) | Maps onto God Within free roam (Mars 2026-11-20 ~10:07: The Island mixes into God Within); world/quest contents MISSING |
| **Performance Center** | **13 drills** (26 files): OUNCE_SJC_Tutorial, PC_BigSlams, PC_Final, PC_FreePlay, PC_Grabs, PC_HighFlying, PC_IQuit, PC_Running, PC_SpecialTechs, PC_Strikes, PC_TechWrestling, PC_ThirdPerson, PC_Weapons + Master + DrillsList | 🟢 **WIRED** (list) | Tutorial content for `BANNON_WARM`/training; drill contents MISSING |
| **Promos** | 11 files: Self, Callout, SelfPromoInterrupt, IssueOpenChallenge, AcceptOpenChallenge, PostMatchInterview, PostMatchInterviewInterrupt + Talk screens | 🟢 wired (structure) | `Features/MyCAREER/Promo/` |
| Promo subtitles | Subtitle_Promo.jsfb 329 KB | ❌ MISSING | `Subtitles/Subtitle_Promo.jsfb` (329,536 B, bf01) — the biggest subtitle file |
| **GhostWriter (story system)** | 22 files: StorySystem DataTables (CameraPresets, CameraZooms, Cameras, Costumes, GlobalFlagOption, HubPresets, Locations, MatchIDs, StorySystemAnimations), Talk DataTables (Animations, DialogAnimations, DialogColors…), MoveSlotPresets | ❌ MISSING | `GhostWriter/` — 2K's story/cutscene authoring system; high value for God Within story work |
| **Cutscene engine** | CutsceneAssembly 3,610 files + CdefDatabase + CsaDatabase + Lights 246 + Sequences 19 + ListData 35 | 🟢 wired (refs) | `Cutscene/` total 12,728 files; assembly contents MISSING |
| **Highlight Reel** | 189 files | 🟢 wired (refs) | `Features/HighlightReel/` |
| **Stables / tag teams** | TeamsTable.jsfb 14 KB + StableAnnounceStrings 5.5 KB | ❌ **MISSING — top pull** | `Stable/TeamsTable.jsfb` (14,608 B, **bf02**); `Stable/StableAnnounceStrings.jsfb` (5,552 B, bf01) |
| **Jukebox** | 19 UI paths + CustomPlaylists.jsfb (52 B) + Soundtracks.jsfb | 🟢 wired (refs) | Engine already has `BANNON_JUKEBOX`; 2K26 track list MISSING (`MusicList.jsfb`) |
| **MyStats** | MyStats_Database.db 139 KB | ❌ MISSING | `MyStatsDB/MyStats_Database.db` (139,264 B, bf01) |
| **Store / DLC** | Purchasables 66 files + PurchaseDLCTable | N/A (live service) | `Store/`; DLC purchase flow is not replicable offline |
| **Locker codes** | 28 UI paths | N/A (live service) | — |
| **Director (camera)** | director2_wwe.iff 1.78 MB | ❌ MISSING | `Director/director2_wwe.iff` (1,783,272 B, bf01) |
| **Post effects** | 8Bit, 16Bit, BadVHS, BadVHS90s, Sepia, Vignette, CrossLensFilter, OvalBlur, ScreenFilters + Light (ColorizeByShowSetting, LightColorSetting) + TitanUVScroll | ❌ MISSING | `Program/Parameter/`, `Program/PostEffect/`, bf01 |
| **Hide/culling** | HideCtrlData.hidelink.jsfb 6.8 MB | ❌ MISSING | `Hide/HideCtrlData.hidelink.jsfb` (6,866,656 B, bf01) |
| **Credits** | CreditsTable.jsfb 144 KB | ❌ MISSING | `MSC/Credits/CreditsTable.jsfb` (144,328 B, bf01) |
| **Gamepad** | LightBarData, TriggerEffectData, VibrationData | ❌ MISSING | `MSC/Global/GamePad/`, bf01 |
| **Loading screens** | LoadScreenTips, LoadScreensControlData | ❌ MISSING | `MSC/Global/Loading/`, bf01 |
| **Tutorials** | TutorialModes.jsfb 4,492 B + FTUE subtitles | ❌ MISSING | `CommonUI/TutorialSequences/TutorialModes.jsfb`, `Subtitles/Subtitle_FTUE.jsfb`, bf01 |
| **Color palettes** | Per-mode palettes (GameMode, MatchType, MyRise, PlayerPip, Showcase) | ❌ MISSING | `CommonUI/StyleComponentData/ColorPaletteTables/`, bf01 |
| **Community Creations** | 27 files + MovesCategoryData + image flow | ❌ MISSING | `CommonUI/CommunityCreations/`; upload/download is live-service, the category data is reusable |
| **Online** | 94 files (OnlineMenu, lobbies, matchmaking) | ❌ MISSING (tables) | Online play itself is live-service; rule/lobby config tables are reusable offline |

### 3.6 Audio / commentary

| Item | 2K26 data | Status | File / note |
|---|---|---|---|
| Music list | MusicList.jsfb 64 KB | ❌ MISSING | `MusicList.jsfb` (64,392 B, bf01) |
| Move audio | AudioMoveData.jsfb 479 KB | ❌ MISSING | `AudioMoveData.jsfb` (479,324 B bf01 / 481,580 B bf03) |
| Commentary banks | LINES_* `.adb2` listings (Lines 1.36 MB, Lines_PS 2.2 MB, LINES_MS/PSES/PSMS/SS/BS/TS/TSES/TSMS) | ❌ MISSING | `Audio/LINES_*.adb2`; actual audio in bf50 `.pck` banks |
| Commentator booths / subtitles | CommentatorBooths, CommentatorSubtitleAssetIds | ❌ MISSING | `Audio/` |
| Crowd chants | CROWDCHANTS_LINES (+_PS) | ❌ MISSING | `Audio/` |
| Ring announcer | RA_LINES_* | ❌ MISSING | `Audio/` |
| Superstar VO | SSVO_LINES | ❌ MISSING | `Audio/` |
| Voice types / Wwise events | VoiceTypes, WwiseEvents, bank_config, BnkPckData | ❌ MISSING | `Audio/` |
| Sound banks | 89 `sound/*.pck` Wwise banks (bf50, external payloads in fg-03, not extracted) | ❌ MISSING | ~24.9 GB expanded audio total; the banks are the bulk of it |
| Pyro SFX | PyroSFXData.jsfb 12,812 B | ❌ MISSING | `Audio/PyroSFXData.jsfb`, bf01 |
| Creation SFX | AudioCAB, CASSoundIds | ❌ MISSING | `Audio/` |
| Havok sound tags | HavokSoundTags | ❌ MISSING | `Audio/` |
| ACM / Voltage | ACM (4 files), VoltageData | ❌ MISSING | `Audio/`, `Features/` |

Audio has no separate brick — it is folded into the entrance brick (jukebox/pyro hooks) + `wwe2k26-audio-registry.json`. No audio samples were pulled (all inside unextracted `.pck` banks).

### 3.7 Strings (Sdb) — the key to everything unnamed

| Item | 2K26 data | Status | File / note |
|---|---|---|---|
| String DBs | 12 `.sdb` + 6 Orion `.sdb`; 6 languages (ARA/ENG/FRA/GER/ITA/SPA) in bf01 and bf03 | ❌ **MISSING — top pull** | `Sdb/ENG.sdb` 7,103,601 B (bf01) / 7,170,379 B (bf03) |
| What Sdb unlocks | TBD move names (SPEC G3: 5,596 TBD + 887 unnamed records), belt display names, all UI strings, entrance motion names | ❌ MISSING | Sdb decode is the single highest-value decode after the bf02 tables |
| Orion strings | `*_Orion.sdb` per language | ❌ MISSING | `Sdb/` |

### 3.8 Characters / props / crowd / environment (bulk data)

| Item | 2K26 data | Status | File / note |
|---|---|---|---|
| Character models | 5,194 files / 7.8 GB (Characters/ + model data) | 🟡 staged (models lane: 119 GLBs, 57 chars) | Full pull needs the remaining CAKs; charId→name map (255 charIds, 225 named) is 🟢 **WIRED THIS LANE** |
| Props | 4,992 files / 3.09 GB (Elimination Chamber, Goldberg backstage, Austin glass wall, sports car, sedan, Mini Cart…) | ❌ MISSING | `Props/`; engine has `BANNON_PROPS` + `BANNON_WEAPONS` — prop geometry lands with extraction |
| Audience / crowd | 880 files / 3.8 GB (Man_00.., Female_.., Child_.. variants) | ❌ MISSING (data); scale = sibling | `Audience/`; crowd SCALE is the SCALE lane's; crowd data/audio is this lane's (inventoried, not pulled) |
| Environment | 701 files (all `.jsfb`) | ❌ MISSING | `Environment/` |
| Animation clips | 697 files / 3.0 GB (691 `.clip`) | ❌ MISSING | `Animation/`; clip *linkage* is PR #169, the clip *files* are not pulled |
| UI general | 4,100 files / 3.2 GB | ✅ PR #170 (paths/screens) | Art assets (`.dds`, `.bk2`) inside UI not pulled |
| Movies | 482 files (titantrons + bumper movies) | 🟢 titantron slugs wired; videos MISSING | `Movies/SS/` slugs → 225 superstars; `.bk2` video files not extracted |
| LightShow | 1,255 files | 🟢 chases wired; chase file contents MISSING | `LightShow/Chases/*.jsfb` (values inside) |
| Particle | 1,167 files | 🟢 index wired; FX contents MISSING | `Particle/` |
| Logo | 5,285 files | 🟢 CAC logos wired; the rest MISSING | `Logo/` (non-CAC: show logos, etc.) |
| Belts | 4,147 files / 2.3 GB | 🟢 registry wired; art/geometry MISSING | `Belts/` |

### 3.9 Settings + accessibility

| Item | 2K26 data | Status | File / note |
|---|---|---|---|
| Settings panel | 149 files (UI lane) | ✅ PR #170 | Options screens + `MSC/Global/DefaultOptions.jsfb` (380 B, bf01) MISSING (default values) |
| Accessibility | Subtitles per mode (13 files), color palettes | ❌ MISSING | `Subtitles/*.jsfb`, bf01 |
| Language | 6 languages in Sdb | ❌ MISSING | Sdb decode |

## 4. What this lane wired

### 4.1 Bricks (`tools/bricks-2k26/`)

| Brick | Window API | Hooks into engine | What it does |
|---|---|---|---|
| `BANNON_2K26_ENTRANCE.html` (18.5 KB) | `BANNON_2K26_ENTRANCE` | wraps `BANNON_ENTRANCE.play`; drives `BANNON_TRON.entrance` + `BANNON_TRON.set` + `BANNON_JUKEBOX.playEntrance`; extends `BANNON_ENTRANCE_EDITOR.open2K26` | 80 motions, 225 titantrons, 1,179 chases; `motionFor` / `assign` / `timeline` (3-phase beats from real duration); menu-only editor panel |
| `BANNON_2K26_CHAMPIONSHIPS.html` (12.1 KB) | `BANNON_2K26_CHAMPIONSHIPS` | wraps `BANNON_UNIVERSE.applyResult` for title changes | 99 belts, 12 logo groups; `setChampion` / `champion`; CAC editor with canvas belt preview (procedural stand-in, labeled); `renderBelt3D` placeholder |
| `BANNON_2K26_MATCHTYPES.html` (9.4 KB) | `BANNON_2K26_MATCHTYPES` | extends `BANNON_RULES.MATCH_TYPES` (handles both array and object shapes) | 33 types, 15 win conditions, 16 rule settings; `applyToMatch` sets only rule values that follow directly from a type's definition |
| `BANNON_2K26_CREATION_EXT.html` (8.8 KB) | `BANNON_2K26_CREATION_EXT` | — (standalone) | 17 CAS-adjacent systems, 6 editor shells (MITB/Video/Victory/Sign/Image/Prop) with pending labels, official limits, 6 missing morph sliders |
| `BANNON_2K26_MODES.html` (13.3 KB) | `BANNON_2K26_MODES` | drives `BANNON_UNIVERSE.rivalry` + localStorage log | 167 Universe actions, 30 MyGM tables, drills, promos, modes hub panel |

All five bricks: IIFE, `window.BANNON_2K26_*` namespace, localStorage kill switch (`bannon_2k26_*`), `status()` method, console banner, menu-only panels (no in-play text — complies with the repo PRESENTATION STANDARD). Install hooks run immediately when the base brick exists, with DOMContentLoaded + 1.5s retries as fallback (a harness bug proved the deferred-only pattern missed the demo's calls — fixed 2026-11-20).

**Bricks land as standalone files in this PR, NOT appended to the engine.** Appending via the API would require reading the 4.3 MB `BANNON_v150.html` — the `get_file_contents` call that flagged the models lane. `tools/bricks-2k26/append_bricks.py` appends all five bricks byte-identically to `BANNON_v150.html` + `BANNON_v150.src.html` (idempotent via marker check) for the landing agent to run after the flag clears.

### 4.2 Registries (JSON payloads)

| File | Size | Contents |
|---|---|---|
| `assets/creation/wwe2k26-entrance-registry.json` | 147 KB | 80 motions (clips, end_frame, seconds, events, SFX), 286 non-move motions, 225 titantrons, lightshow (1,179 chases), pyro index, CAE UI refs |
| `assets/data/wwe2k26-charid-names.json` | 32 KB | 255 charIds, 225 named (Movies/SS slugs + models-lane source paths) |
| `assets/creation/wwe2k26-championship-registry.json` | 20 KB | 99 belts (files, mcd, cacd, has_geometry), 12 logo groups, CAC UI/state machines, MITB block |
| `assets/matchtypes/wwe2k26-match-types.json` | 22 KB | 33 match types, 15 win conditions, 16 rule settings, 5 env settings, online match data paths, 11 minigames, mechanics, gameplay/roster file lists |
| `assets/creation/wwe2k26-creation-suite-extended.json` | 7.5 KB | 17 CAS-adjacent systems, 6 other editors, official limits |
| `assets/modes/wwe2k26-modes-registry.json` | 16.5 KB | Universe (167 actions), MyGM (30 tables), MyRISE (2,451 files), MyFACTION, Showcase (89 files / 56 distinct), tournament, Orion/Island (127 worlds, 21 quests), Performance Center (13 drills), promo, highlight reel, stables, cutscene engine |
| `assets/audio/wwe2k26-audio-registry.json` | 7.3 KB | Music, move audio, commentary banks, crowd, ring announcer, superstar VO, pyro SFX, creation SFX, Havok, ACM, Voltage, 89 sound banks |
| `assets/reference/wwe2k26/catalog-area-summary.json` | 16 KB | Per-area file counts + sizes from the five catalogs |

### 4.3 Proof

- **Logic tests:** `tools/2k26-everything-sweep/test_bricks.cjs` — Node VM sandbox with stubbed engine surfaces. **ALL TESTS PASS.** Caught and fixed 1 real bug (`fighterKey` inconsistent when a fighter carried both `charId2k26` and `slug`).
- **Harness screenshots** (`docs/2k26-everything/img/`, 7 shots, all look-checked by the lane):
  - `shot-dashboard.png` — all five bricks live, hook log shows the full chain (ENTRANCE.play → TRON.entrance motion=6291 18s → TRON.set → JUKEBOX.playEntrance → UNIVERSE.applyResult → rivalry via UNI_Action_0002_Ambush → champion belt 100 now cm_punk → MATCH_TYPES 33 entries)
  - `shot-entrance-editor.png` — Motion 6291 Bianca Belair 18s, THE ROCK titantron, chase input, pyro, timeline bar
  - `shot-championship-editor.png` — Belt 100, LBC0 logos, strap/plate colors, procedural belt preview (labeled)
  - `shot-match-creator.png` — 33 types with win conditions
  - `shot-creation-hub.png` — 6 editors + limits + missing sliders
  - `shot-modes-hub.png` — all 9 modes with real counts
  - `shot-dashboard-phone.png` — phone layout (390×844)
- **Honest labeling:** the harness is a standalone page with stubbed engine surfaces — every shot and the harness page itself say **"HARNESS — NOT IN-GAME"**. In-game proof is owed after the flag clears and the bricks are appended; it is not faked here.

### 4.4 What this lane did NOT wire (and why)

- **No `.jsfb` parsing** — the CAW lane's decode was flagged; needs Mars's go-ahead. All derivation is from text sources (catalogs, decoded `.adefs`, UI paths, prior lanes' JSONs).
- **No per-wrestler entrance/music assignments** — they live in `Entrances/EntranceListData.jsfb` + `MusicList.jsfb`, both unextracted. The brick takes user picks until those tables land.
- **No belt names** — they live in Sdb/`.cacd`. Belts are ID-only.
- **No per-type rule values** — they live in `MatchCreatorTables.jsfb`. The brick sets only definition-implied values.
- **No audio samples, no `.bk2` videos, no `.mcd`/`.dds` art** — all inside unextracted binaries/banks.
- **No in-game proof** — blocked by the flag on repo content (see WORKLOG.md).

## 5. Extraction shopping list (next pass, in value order)

### Tier 0 — bf02 targeted pulls (NO new CAK extraction — bf02 is fully extracted on the VM, 197 files; small copies only, ~1.1 MB total)

| File | Size | Unlocks |
|---|---|---|
| `Entrances/EntranceListData.jsfb` | 375,016 B | Per-wrestler entrance motion assignments |
| `Entrances/SuperStarTronSetup.jsfb` | 19,092 B | Per-superstar titantron setup |
| `Entrances/VictoryListData.jsfb` | 30,736 B | Per-wrestler victory assignments |
| `MatchCreator/MatchCreatorTables.jsfb` | 73,280 B | Per-type rule values (the match-creator's missing half) |
| `Universe/DataTables/UniverseData.jsfb` | 238,456 B | Universe mode data table |
| `Stable/TeamsTable.jsfb` | 14,608 B | Tag teams / stables |
| `GMMode/stars.jsfb` + `GMMode/DCGs/` | ~59 KB + | MyGM star ratings + DCG phrases |
| `CharProfileTable.jsfb` + `CharMoveSetDataTable.jsfb` | (bf02) | Character profiles + moveset table (movesets lane's missing half) |
| `Sdb/StringDatabases/` (bf02 copies) | — | String tables (see Tier 1) |

### Tier 1 — Sdb strings (the names key)

| File | Size | Unlocks |
|---|---|---|
| `Sdb/ENG.sdb` (bf01) | 7,103,601 B | TBD move names (G3), belt names, UI strings, entrance motion names |
| `Sdb/ENG.sdb` (bf03) | 7,170,379 B | Same, newer build — diff for the delta |
| `Sdb/*_Orion.sdb` | — | Island strings |

### Tier 2 — gameplay + rules values

| File | Size | Unlocks |
|---|---|---|
| `AttackData.jsfb` (bf01) | 473,392 B | Damage numbers (SPEC G1) |
| `Rules/GameTypeData.jsfb` + `Rules/TagRuleData.jsfb` (bf01) | 27,936 + 55,748 B | Game-type + tag-rule data |
| `Gameplay/GameplayData.jsfb` + `GameplayGroup.jsfb` + `MotionParameterGroup.jsfb` (bf01) | 533,856 + 283,840 + 1,202,184 B | Gameplay tuning |
| `MatchMake/MatchTableData.jsfb` (bf01) | 12,056 B | Match table data |
| `Roster/RefereeSelect.jsfb` + `WeightClassData.jsfb` + `TagFinisherData.jsfb` + `LocationsData.jsfb` (bf01) | 3,200 + 316 + 552 + 25,744 B | Referees, weight classes, tag finishers, locations |
| `MSC/Game/StrikeReaction/*.jsfb` (bf01) | 46,728 + 54,056 B | Strike reactions |

### Tier 3 — creation data tables

| File | Size | Unlocks |
|---|---|---|
| `CAC/BeltPlateModifyData.jsfb` (bf01) | 584,280 B | Belt plate modification data |
| `MusicList.jsfb` (bf01) | 64,392 B | Entrance music names |
| `AudioMoveData.jsfb` (bf01) | 479,324 B | Move audio |
| `Subtitles/Subtitle_Promo.jsfb` + `Subtitle_Universe.jsfb` + `Subtitle_Career.jsfb` + `Subtitle_Showcase.jsfb` (bf01) | 329,536 + 118,656 + 19,316 + 16,968 B | Story/promo/universe/career text |
| `GhostWriter/` (22 files, bf01) | ~500 KB | Story system tables (God Within) |
| `CAM/MoveData.jsfb` + `CAM/PreviewData.jsfb` (bf01) | 12,436 + 14,336 B | Moveset editor move lists |
| `CAA/CAAParameters.jsfb` (bf01) | 75,568 B | Arena parameters (arenas lane) |
| `Cutscene_Light/Entrance/*/` (bf01) | ~3 KB per superstar | Per-superstar entrance lighting |

### Tier 4 — bulk art / media (needs disk + the remaining CAKs)

- `Belts/` `.mcd`/`.dds` (2.3 GB) — belt art + geometry
- `Movies/SS/` `.bk2` (titantron videos) + bumper movies
- `LightShow/Chases/*.jsfb` (chase file contents)
- `Animation/*.clip` (691 clips, 3.0 GB)
- `Props/` (3.09 GB), `Audience/` (3.8 GB), `Characters/` (7.8 GB)
- bf50 `sound/*.pck` (89 banks, ~24.9 GB) — audio samples
- **The 8 uncatalogued CAKs (51, 56, 57, 60, 61, 80, 90, 100)** — catalog first (contents unknown), then extract by the same priority

## 6. New in 2K26 (from public sources, grounded)

- **New match types:** Inferno, 3 Stages of Hell, I Quit, Dumpster (2K26 review, USA Today Wrestling Junkie, 2026-03-05). Inferno: fill a meter (slams spike it), flames grow, win by throwing the opponent through the fire via a minigame.
- **Interactive entrances:** D-pad babyface/heel emotes + stage/ring pyro at the player's control, 3 options per direction (same review). Every wrestler has the same options; options become unavailable at certain points.
- **Pre-match actions:** actions before the bell rings (same review).
- **CAE/CAV patch 1.10 (2026-05-14):** CAE timeline supports up to 5 motions; pyro timeline placement; titantron preview prompts; tag motions; "save changes to multiple modes" prompt (Operation Sports patch notes).
- **The Island:** rendered dialogue interactions + real voices (same review).
- **Creation limits doubled vs 2K25:** 200 CAW slots (was 100), 2,000 image slots (was 1,000).

## 7. Follow-ups (ordered)

1. **Tier 0 bf02 pulls** (§5) — the cheapest unlock in the whole program; ~1.1 MB, no CAK work.
2. **Sdb decode** — closes G3 (TBD move names), belt names, motion names.
3. **Interactive entrances brick** — D-pad emotes + pyro during entrances (2K26 feature, not in Bannon).
4. **CAE multi-motion timeline** — up to 5 motions in phases (v2 of the entrance brick).
5. **Pre-match actions** — new 2K26 feature.
6. **In-game proof** — append bricks to the engine after the flag clears; shoot real in-game screenshots.
7. **MyGM playable loop** — tables are inventoried; the booking/draft loop is a build, not a pull.
8. **Showcase playable** — PNK chapters + objectives once ShowcaseMaster/Config decode.
9. **The 8 uncatalogued CAKs** — catalog, then extract by §5 priorities.
10. **Belt art + titantron videos** — bulk extraction when disk allows.

## 8. Landing notes

- Branch: `muse/2k26-everything-sweep` vs `muse/web-upgrade`. PR, no merge.
- Route: GitHub Git Data API (blobs → tree → commit → ref → PR) — the route that did NOT trigger the execution-risk flag for PR #169 / #172.
- Bricks land as files under `tools/bricks-2k26/`; engine append is a follow-up commit via `append_bricks.py` after the flag clears (appending via API would need a flagged read of the 4.3 MB engine file).
- Proof screenshots under `docs/2k26-everything/img/`; builders + harness under `tools/2k26-everything-sweep/`.
- No secrets in the payload (IDs, counts, code, docs only). gitleaks run before landing.
- `catalog_by_area.txt` (3.6 MB raw dump) is NOT landed — the summary + `analyze_catalogs2.py` regenerate it.

---

*Counts verified by `tools/2k26-everything-sweep/analyze_catalogs2.py` over the five CAK catalogs. Where a value lives inside an unextracted binary, it is `null` with a `pending_file` note — nothing is invented.*
