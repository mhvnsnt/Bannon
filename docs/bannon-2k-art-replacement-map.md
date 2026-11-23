# Bannon — 2K's version of all that stuff: exact replacement map

Date: 2026-11-22. Owner direction: "but actually pull in 2K's version of all that stuff so we can know exactly where to replace and what to replace with what with all the different things we're pulling in and wiring up to do that."

## §0 — How to read this file (honesty rules)

- **2K's version = the actual 2K file, slot, path, size and format.** Every row below names the 2K source as it exists in the files in hand, in the repo, or in a catalogued inventory. Where a file is only *catalogued* (named in an inventory, never extracted), the row says CATALOGUED ONLY. Where it is not in hand at all, it says NOT IN HAND. Nothing in this file invents a size, a path, or a format.
- **"Pulled in" has three levels, and they are not the same:** (1) **IN HAND** — file bytes exist in `~/workspace/` or in the repo; (2) **CATALOGUED** — path/name/size known from an inventory, bytes not extracted; (3) **GUIDE-ONLY** — structure known from verified public guides, no 2K file in hand. A replacement can only be built from level 1; levels 2–3 give the slot to fill, not the file to copy.
- **Never ship WWE content.** 2K's files are the *base / slot map* — layout, field order, sizes, formats, timing. Every shipped pixel, video, voice and name is Bannon's (books, generated art, in-game renders). No Punk/Cena/Rey footage, commentary, attires, names, or WWE trademarks.
- **Renders come from in-game, like 2K does.** 2K's wrestlers are photogrammetry scans (166-joint rig, up to 16 skin influences) rendered live from the 3D model — character-select LargeCards/SmallCards are *renders of the model*, not baked portrait PNGs. Bannon does the same: in-engine render pipeline for wrestler portraits/cards. Everything else (UI art, menu art, HUD art, videos, images) is generated / made per slot below.
- Standing rules: branch → PR, CHECKPOINT first, no force, never push to main; every new asset dir goes in BOTH `tools/hosting/build_deploy_tree.py` `WHOLE_DIRS` and `scripts/bundle_apk_assets.cjs` or it 404s on phone/APK; never show a grey/untextured render as finished.

## §1 — What 2K's version actually is, in hand (the pull)

### 1A. UI — the whole menu system
| 2K asset | Slot / path | Format / size | Status |
|---|---|---|---|
| UI path inventory | `tools/frontend/data/wwe2k26_ui_paths.txt`, `tools/frontend/data/wwe2k26_ui_catalog.json` (`docs/2K26_UI_PULL.md`) | **8,073 paths, 83 screens, 96 projects, 29 state machines** | IN HAND (repo) — inventory only, not the screen files |
| Main menu | `UI/Assets/MainMenu/TileAssets/MM_Tile_*`, `MainMenu_Screens.jsfb` | **48 tiles** — HOME: Play / MyRise / MyGM / TheIsland / Showcase / MyFaction / RingsidePass; CREATE: Superstar / Moveset / Entrance / Arena / Championship / Show / MITB / Victory / Video / Image / Sign; EXTRAS: Gameplay / Controls / Audio / Jukebox / LockerCodes / PC / Roster + GraphicSettings / InputSettings / Benchmark / Credits / DeletionUtility; ONLINE: CC / Leaderboards / Lobbies / OnlineOptions | CATALOGUED ONLY (screen file not extracted). Bannon map exists: `src/data/wwe2k26_ui.ts` `K26_MAIN_MENU`, 31/48 tiles mapped, 17 unmapped; React `K2MainMenu.tsx` (PR #170, merged, not appended) |
| Play / Exhibition / MatchSelect | `Exhibition_Screens.jsfb`, `MatchSelect_Screens.jsfb`, `MatchCreator_Screens.jsfb`; `UI/Projects/2K23_CharacterSelect` (LargeCards / SmallCards, MatchSelectHome / MatchCategory / MatchOptions / MatchRule / Arena / Belt); `CommonUI/MatchSelect/TournamentMatchOptions` | `.jsfb` screen files; LargeCards/SmallCards are **live 3D-model renders**, not static PNGs | CATALOGUED ONLY |
| Match creation | `MatchCreator_Screens.jsfb`; `MatchCreatorTables.jsfb` 73,280 B (Tier 0, bf02) | 33 types / 15 win / 16 rules / 5 env / 11 minigames | Tables CATALOGUED (Tier 0, VM-only decode); screen file CATALOGUED ONLY |
| Pause menu | `PauseMenu_Screens.jsfb` (main) + Orion `PauseMenu` (Island); HUD pause flows in `StateMachine/UI/HUD` | `.jsfb` | CATALOGUED ONLY |
| Results / replay / Highlight Reel | `UI/Projects/match_result`, `replay`; Highlight Reel **189 files**; HUD states `Finisher_Meter`, `Limb_Damage`, `Kick_Out_Meter`, `Pin_Button_Mash`, `Button_Prompts` / `Reversal_Prompt_Pulse`, `Cage_Escape`, `Ladder_Minigame`, `I_Quit_Match_Minigame`, `Guest_Referee`, `Inferno_meter`, `Manager_Gauge`, `FiredUp_Glow` (`UI/Assets/Animations/Gameplay_Hud/*`) | `.jsfb` + animation assets | CATALOGUED ONLY; `MyStats_Database.db` 139 KB missing |
| Options / Settings | Gameplay (Difficulty, Weight Detection, Stamina Mode, Submission/Pin Mini-Game, Trading Blows, Chain Wrestling, Rope Break, Blood, Stun, Subtitles, Tutorial Tips…), Presentation (camera, HUD, Superstar HUD, Control Help, Referee Counts, Camera Cuts/Shakes, Super Finisher VFX, Vibration), Balancing (AI reversal sliders, stamina recovery, pin/kickout difficulty…), Controls, Audio | Schema in `src/data/wwe2k26_ui.ts` `K26_SETTINGS_SCHEMA`; React `K2Options.tsx` (PR #170) | CATALOGUED ONLY (screen files not extracted). Wired in Bannon: difficulty, musicVolume, matchMusic, lowerThird/subtitles. Stored-only, no engine consumer: blood, cameraShake, hardcore, graphicsQuality. Not in Bannon: weightDetection, staminaMode, pin/submission minigames, tradingBlows, chainWrestling, ropeBreak, cameraCuts, balancing sliders, targeting, vibration |
| In-match HUD | `UI/Projects/ingame_HUD`: **69 layouts, one per match type** — 1v1 through 8-man, tag, triple threat, fatal 4-way, Royal Rumble, Chamber, Iron Man, WarGames, Gauntlet, each with a `_managers` variant, plus `Super_Finisher_Prompt`, `referee_meter`, `inferno_meter`, `Quit_Match_Minigame`, `MITB_CashIn_Notification_Layout`; `2k22_HUD` (38 layouts) | `.jsfb` layout files | CATALOGUED ONLY. Bannon: React `HUD2K.tsx`, 2K26 two-meter layout on ONE engine momentum number + 3-stock `_finBank`; `K26_HUD_LAYOUTS` maps 30/69 by match type; only 1v1 shape covered |
| Creation Suite | 11 creators — CAS / CAA / CAC / CAE / CAM / CAMITB / CAVID / CAVictory / CreateShow / Image (+ Sign, Moveset) — each `UI/Screens/*_Screens.jsfb`; **29 state-machine flows** (`StateMachine/UI/*`: CAA, CAC, CAEntrance, CAMITB, CAS, CAVID, CAVictory, HUD, MyGM, Orion, Performance26…); `UI/Projects/2K21_CREATE` (97: create_moveset, create_superstar, create_championship, create_show, create_mitb, custom_match, gimmick) | `.jsfb`; CAS slots 200, Create-an-Image slots 2,000, 60 attire layers + 40 head/body, 40+ body templates; CAE advanced timeline (champion, double champion, MITB, default, teams); Quad/Quint stables | Only ONE screen file ever parsed: `bakedfile02/UI/Screens/CAS/CAS_Screens.jsfb` (159,872 B, file id `CasS`, 199 root entries, 332 strings). All others CATALOGUED ONLY. `create_moveset/*.jsfb` 13 files incl. `moveset_mainmenu.jsfb` 1,052,040 B — in neither extracted subset; verify PR #384 first |
| Show graphics pickers | `UI/Projects/MatchUp` (match-card themes) | `.jsfb` | CATALOGUED ONLY |

### 1B. Showcase / Story — the mode this whole map serves
| 2K asset | Slot / path | Format / size | Status |
|---|---|---|---|
| 2K26 Showcase "Punked" | 89 files, 56 distinct: `PNK000/PNK010/PNK020…` + `ShowcaseMaster` + `ShowcaseModeConfig` | `.jsfb` chapter files, one per match, step 10; **21 matches** (10 historical + 11 What-If/Fantasy) + 20-person Gauntlet; unlocks 33 superstars, 17 arenas, 7 alternate attires | IN HAND as files, **values MISSING, subtitles MISSING** (`Subtitle_Showcase.jsfb` 17 KB, bf01, not extracted) |
| 2K22 Rey Mysterio | 12 matches (11 + bonus tag, gated behind all objectives) | Chapter files like `PNK###` | NOT IN HAND — guide-only |
| 2K23 Cena "Never Give Up" | 14 + 3 bonus = 17 (you play Cena's opponents — the precedent for pick-a-character / loser path) | Chapter files | NOT IN HAND — guide-only |
| 2K24 Forty Years of WrestleMania | 21 (Slingshot gameplay ↔ real footage) | Chapter files | NOT IN HAND — guide-only |
| 2K25 Bloodline's Dynasty | 17 (5 Relive + 6 Change + 5 Create + 1 bonus; WarGames base; Heyman host) | Chapter files | NOT IN HAND — guide-only |
| **All five Showcase modes** | **85 core matches, 88 total chapter slots** | — | **1 of 5 in hand.** Pulling 2K22–25 files exactly needs owning the games on PC (Steam) + extracting them, or the modding community. Otherwise the chapter schema is a rebuild from guides, labelled as such |
| MyRISE chapter contents | 2,451 CurrentYear files + CareerChapters + CareerPivotalChoiceOverride (M/F) + Prototype 26 + PreviousYear 24 + CareerHUB/InGame screens | `.jsfb` | CATALOGUED ONLY |
| Cutscene assembly | CutsceneAssembly 3,610 files + Cdef/Csa databases + Lights 246 + Sequences 19 + ListData 35 (Cutscene/ total 12,728 files) | refs only wired today | CATALOGUED ONLY |
| GhostWriter (story system) | 22 files: CameraPresets, CameraZooms, Cameras, Costumes, GlobalFlagOption, HubPresets, Locations, MatchIDs, StorySystemAnimations; Talk DataTables; MoveSlotPresets | `.jsfb` | CATALOGUED ONLY — extract + decode first (small, 22 files) |

### 1C. Videos — the non-RTR cutscenes
| 2K asset | Slot / path | Format / size | Status |
|---|---|---|---|
| Pre-rendered videos | bf90: **219 `.bk2`, 5.45 GB** — titantron movies, show graphics, entrance movies, Showcase live-action footage, intro movies, menu loops | **Bink Video 2 (`.bk2`, magic `KB2`)**, proprietary RAD/Epic, up to 4K, optional alpha. **NOT MP4.** FFmpeg decodes Bink 1, **not Bink 2**; Bink tools are licensed, not free | CATALOGUED ONLY, unextracted. **Do not ship `.bk2`.** Bannon plays MP4 (H.264) / WebM natively in HTML5 `<video>` |
| Subtitle files (dialogue text for videos/cutscenes) | `Subtitle_Universe.jsfb` 118 KB, `Subtitle_Promo.jsfb` 329 KB (biggest), `Subtitle_Career.jsfb` 19 KB, `Subtitle_Showcase.jsfb` 17 KB (all bf01); `Subtitle_Orion.jsfb` — **not found anywhere** | `.jsfb` | CATALOGUED ONLY |

### 1D. Audio / voice
| 2K asset | Slot / path | Format / size | Status |
|---|---|---|---|
| Audio in repo | `assets/audio/2k26/` — **75 entries, 35,637,111 B**: `theme_2k26_01–20.ogg`, `vo_1–6.ogg`, `comm_1–28.ogg`, chant/pop/hit/bed OGGs, `clips-manifest.json` | OGG | IN HAND, not wired — verify per-file wiring before claiming any clip is live. Audio v4: PR #375 added 8 commentary lines (pool 20 → 28), merged to web-upgrade |
| Music track list | `MusicList.jsfb` 64 KB | `.jsfb` | CATALOGUED ONLY — do not invent a track list |
| Sound banks | 90 loose `.pck` sound banks, 27.16 GB | Wwise `.pck` | CATALOGUED ONLY, not decoded |
| Commentary desk | `assets/data/commentary_teams.json`; Cole 554, Graves 555, Callahan, Rome 684 | GLB models + JSON | PR #371 MERGED but broken (field-name mismatch); fix open as PR #387 |

### 1E. Characters / renders — how 2K does created people
| 2K asset | Slot / path | Format / size | Status |
|---|---|---|---|
| Wrestler models | Photogrammetry scan → 166-joint rig → up to 16 skin influences → twist helpers driven. 2K22: 85% facially scanned, 3,400+ new animations | GLB (converted) | **936 charIds audited** (waves 1+2 merged to web-upgrade #358/#385); **80 stock GLBs to texture** (queue #359–#367 not re-verified); only Cody/Punk/AJ/Flair re-converted to 16 influences; twist helpers undriven |
| Character registries | `assets/data/wwe2k26-charid-names.json` (32 KB, 255 charIds, 225 named), `wwe2k26-char-profiles.json` (2,041,579 B), `wwe2k26-gameplay-params.json` (897,251 B), `wwe2k26-logos.json` (914,940 B), `wwe2k26-movies.json`, `wwe2k26-props.json`, `wwe2k26-belts.json`, `wwe2k26-costumes.json`, `wwe2k26-sdb/` (dir), `wwe2k26-tier23-tables.json`, `wwe2k26-arena-definitions.json`, `weapons-2k26.json` — 24 top-level entries in `assets/data/`, 8,983,839 B | JSON | IN HAND (repo) |
| Names (Sdb) | 12 main `.sdb` + 6 Orion `.sdb`, whole-file outer-layer encrypted | `.sdb` | **0 decoded.** Blocks: 5,596 TBD + 887 unnamed move records, 99 belt display names, all UI strings, entrance motion names, Island dialogue. PR #385 "247 slots unmasked" is a name-join table, NOT "Sdb decoded" — verify before citing |
| Character-select cards | `UI/Projects/2K23_CharacterSelect` LargeCards / SmallCards | **Live 3D-model renders** (no static portrait PNGs in hand — 2K renders the model at runtime) | CATALOGUED ONLY — and this is the point: Bannon's cards are in-engine renders too, not generated portraits |

### 1F. Arenas / rings / textures — the surfaces the art lands on
| 2K asset | Slot / path | Format / size | Status |
|---|---|---|---|
| Ring kit | 17 real 2K26 GLBs (PR #351, live on main) | GLB; mat 5.959×5.959 m, top 1.067 m, posts ±2.943 m, ropes 0.46/0.91/1.37 m; placed total 121,076 tris | IN HAND, LIVE |
| Ring-kit textures | `bannon-stages-textured/textures-2k26/` — **56 files, 42 unique blobs, ~25.2 MB** + `_index.csv` (28 colour, 21 normal, 7 emissive) | JPG colour / PNG normal / JPG emissive; mat colour 2048², apron 2048×512, rope 512×256, barricade 2048², tron 1024² + LED emissive 256² | IN HAND (workspace) |
| 2K19 arena GLBs | `assets/reference/wwe2k19/glb/arenas/` — arstadium00029 RAW 162,604 tris, arstadium00022 SD 162,603, arstadium00011 WM bowl 24,557, arfloor00062 78,380, arentrance00105 WM31 stage 83,244, arentrance00018 NXT stage 60,852, arceilinglight00007 WM31 truss 116,237, arledapron05 384 | GLB, geometry only, **ZERO embedded textures** (grey until textured) | IN HAND (repo) |
| 2K19 arena textures | `assets/reference/wwe2k19/textures/` — **102 PNGs + `texmap.json`** (11,253,848 B; 775 keys match real mesh names, 0 orphans, 46 mesh names unmapped) | PNG + JSON `{map, normalMap, emissiveMap}` + 39 `{"procedural": "screen"}` entries | IN HAND (repo); 36/102 downloaded locally in workspace (downloader stopped, retry `fleet_roof1_n.png` owed) |
| Arena profiles | `assets/reference/wwe2k26/arenas/arenaprofiles-2k26.json` (94,566 B) — **37 profiles**, 56/58 fields, `ProfileStart`, slot_id, template, name, 7 part_hashes (NOT decoded), part_slots, menu_image, announcer, logo, show, venue_size, era, logo_position | JSON (community mod-pack files — byRev FREE PACK 7, ERAS 26 V4 24, WM42 MF 4, JCW Lunacy, GM Construct — NOT CAK data) | IN HAND (repo); 0/37 live |
| PropsSets | `assets/reference/wwe2k26/arenas/wwe2k26-arena-propsets.json` (1,066,622 B) — **88 PropsSets**, Prop 32 stairs, 28/88 place two stairs at (+304.4, 0, ±304.4) cm | JSON | IN HAND (repo); PR #369 merged to web-upgrade only |
| Hidden props | `Props/` 819 dirs, 4,992 files, bakedfile01 — `.mcd` + `.mtls` + `PropConfig.jsfb` + `.dds` (+ `.hkt`) | `.mcd` 422.96 MB total, 2,221 `.dds` | CATALOGUED; 13 weapon `.mcd` → GLB converted in workspace only (20.5 MB, 470,729 tris — INVENTORY.md's 20,543,216 B is wrong by 3,564,508 B) |
| WMXIX / TNA / Def Jam textures | WMXIX 1,167 PNG names (in-repo, not downloaded); TNA 160 TIM PNGs (64 ring-canvas tiles, 12 floor mats, 10 aprons, 10 turnbuckle/pads, 10 posts, 7 barricades, 16 posters, 3 mat edge/straps, 1 ring-steps); Face Club `@22BE.png` 512² (SOUTH hex mat logo) + `@23F7.png` 768² (floor/shadow tile) | PNG | IN HAND (workspace, TNA/Def Jam decoded; WMXIX names only) |
| Belts | 99 belts, 12 logo groups; registry `assets/creation/wwe2k26-championship-registry.json` (20 KB); brick `BANNON_2K26_CHAMPIONSHIPS.html` (12.1 KB, PR #174, merged, not appended) | JSON + brick; belt art/geometry **2.3 GB in bf01/02/03, not extracted** | Registry IN HAND; geometry CATALOGUED ONLY; display names blocked on Sdb |
| Post effects / palettes | bf01 (8Bit, 16Bit, BadVHS, Sepia, Vignette, CrossLensFilter, etc.) + `CommonUI/*ColorPaletteTable` (GameMode / MatchType / MyRise / PlayerPip / Showcase) | — | CATALOGUED ONLY |

### 1G. Modes — Universe / Island / MyGM (the other modes the same replacement applies to)
| 2K asset | Slot / path | Format / size | Status |
|---|---|---|---|
| Universe data | `Universe/DataTables/UniverseData.jsfb` 238,456 B (Tier 0, bf02) | `.jsfb` | CATALOGUED (VM-only decode) |
| MyGM tables | 30 tables — Brands, Booking, Dramas 358,372 B, PowerCards 70 KB, Perks, ShakeUps, Scouting, Trades, HallOfFame, Logistics, Managers, CommissionerGoalData, DCGs, stars.jsfb 59 KB | `.jsfb`; registry `assets/modes/wwe2k26-modes-registry.json` (16.5 KB) | Inventory decoded, values not |
| Island / Orion | 808 files (127 worlds, 21 quests, 396 Features/Orion, 178 UI); **408 `.jsfb` decoded** → 637 KB compact tables (`assets/data/godwithin/island/`); Quest `Story_*.jsfb` (16) NO SOURCE; ranks/towers/events/badges NO SOURCE | `.jsfb` + JSON | Partially IN HAND; subtitles/Sdb BLOCKED |
| 28 systems table | 16 at score 0, 12 at score 1, **0 at score 2** | — | See `bannon-hidden-systems-catalogue.md` §F |

## §2 — The replacement map: 2K asset → Bannon replacement → tool that does it

Rule for every row: **2K slot stays, 2K content goes.** Layout, field order, size, format and timing come from 2K; pixels, video, voice and names come from Bannon.

### 2A. Main menu + mode hub
| 2K asset → slot | Bannon replacement | Tool that does it | Deploy path |
|---|---|---|---|
| `MM_Tile_*` (48 tiles) → `K26_MAIN_MENU` in `src/data/wwe2k26_ui.ts` | Bannon tile art per tile (brand logo / mode art, generated, at tile size) + Bannon target per tile; 17 unmapped tiles get mapped first | Image generation (same tool as branding — media generation, target px in prompt, PIL-verify) | `assets/images/` + registry `assets/images/bannon_show_images.json`; both deploy lists |
| `MainMenu_Screens.jsfb` → screen/field order | Bannon main menu, same order, Bannon-only 8 layouts × 7 themes kept as a separate slot on top | Extract (VM, jsfb-walk) → check 31-tile map → wire | `src/components/wwe2k/K2MainMenu.tsx` |
| Mode doors (`BANNON_OPEN_MODE` → pmExhibition/pmCareer/pmUniverse/pmGodWithin/pmFreeRoam/pmTraining) | Same doors, Bannon mode art per door | In-engine + generated art | Engine DOM `#mainMenu` / `#playMenu` |

### 2B. Character select + create-a-wrestler renders (the "renders come from in-game" rule)
| 2K asset → slot | Bannon replacement | Tool that does it | Deploy path |
|---|---|---|---|
| `2K23_CharacterSelect` LargeCards / SmallCards | **In-engine render of the Bannon model** (same camera/framing as 2K's LargeCard), captured to PNG at card size, per wrestler | In-engine render pipeline (Three.js / game renderer, not a generator) — model + attire + arena lighting, screenshot → card | `assets/images/cards/<wrestler>_large.png` / `_small.png`; registry per wrestler |
| CAS portrait / render (200 CAS slots) | Same: in-engine render of the created wrestler, on save | Same pipeline, triggered on CAS save | Same dir, per creation |
| `create_superstar` / `create_moveset` / `create_championship` / `create_show` / `create_mitb` / `custom_match` / `gimmick` (97 `2K21_CREATE` files) | Bannon creators (12 K2-kit creators, `src/components/wwe2k/`, `K2Shell`/`K2CategoryList`/`K2SearchSort`/`K2Prompts`/`K2Counters`) — same screen/field order, Bannon data | Extract screen/state-machine files per creator (VM) → check against K2 creators → fix order | `src/components/wwe2k/*`, saves `bannon_<kind>_v1` |
| Entrance / Victory (CAE timeline, `EntranceListData.jsfb` 375,016 B, `SuperStarTronSetup.jsfb` 19,092 B, `VictoryListData.jsfb` 30,736 B — Tier 0) | Bannon entrances/victories: same timeline structure, Bannon motions + Bannon tron per superstar | Tier 0 decode (A1.3–A1.5) → wire assignments → `BANNON_ENTRANCE` / `BANNON_TRON` | `assets/data/` compact JSON + bricks |

### 2C. HUD
| 2K asset → slot | Bannon replacement | Tool that does it | Deploy path |
|---|---|---|---|
| `ingame_HUD` 69 layouts (one per match type) | Bannon HUD per match type, same meter/prompt placement, Bannon colours/fonts; 1v1 first, then tag / triple threat / fatal 4-way | Extract layouts per match type (VM) → copy placement into `HUD2K.tsx` | `src/components/HUD2K.tsx`, `K26_HUD_LAYOUTS` (30/69 mapped today) |
| HUD states (`Finisher_Meter`, `Limb_Damage`, `Kick_Out_Meter`, `Pin_Button_Mash`, `Cage_Escape`, `Ladder_Minigame`, `I_Quit_Match_Minigame`, `Guest_Referee`, `Inferno_meter`, `Manager_Gauge`, `FiredUp_Glow`) | Same states, Bannon art per meter/prompt | Generated art at HUD size + in-engine meters | HUD art dir + `HUD2K.tsx` |
| `MITB_CashIn_Notification_Layout.jsfb` | Same notification, Bannon briefcase art | Extract → copy layout into cash-in flow | Cash-in flow + `BANNON_UNIVERSE` |

### 2D. Showcase / Story Mode — chapter by chapter
| 2K asset → slot | Bannon replacement | Tool that does it | Deploy path |
|---|---|---|---|
| `PNK###` chapter file → `STY_B<book>_<nnn>` (step 10, 10 spare slots per book) | Bannon chapter file per book match (≥34 floor, true total = TXT grep; 88 base slots, 54 spare) | Chapter schema from `bannon-story-mode-objectives-count.md` §3b; TXT grep fills file+line per chapter | `assets/story/STY_B<book>_<nnn>.json` (proposed) |
| `ShowcaseMaster` → `StoryMaster` | Same master structure, Bannon chapters, TXT file+line per chapter | Decode Master/Config (VM) → rebuild as `StoryMaster` | `assets/story/StoryMaster.json` (proposed) |
| `ShowcaseModeConfig` → `StoryModeConfig` | Same config, Bannon values | Same decode | `assets/story/StoryModeConfig.json` (proposed) |
| Gated objectives (WWE 2K22: 10–15 per match) | **3–5 required + 1–2 optional per path** (books rarely describe 10 spots) — winner path "Relive" (book spots in order), loser path "Change History" (survive the book spot → turn it around → finisher first → win; WHAT-IF cutscene, rejoins canon next chapter) | Objectives from TXT grep, per playable character | Per-chapter file, `objectives[]` per path |
| Chapter-select timeline (lock/tick/highlight) + chapter cards (match/event/arena/rewards split) + Relive/Change/Create tabs + objective list + unlock splash | Same menu setup, Bannon chapter art / portraits / arenas / belts per card | Generated art (chapter art 1024×1536 poster size, see §2H) + in-game renders | Story Mode hub UI |
| RTR cutscenes (in-engine, game models, Slingshot cuts) | **In-engine RTR** — Bannon models/arenas/attires, book's spots in book order (shine → heat → comeback → finish), same slots/camera cuts/timing as WWE's RTRs; mid-match RTR triggers when a gated objective is done, then control returns; Slingshot's live-action half becomes RTR ↔ book-text/comic-panel hard cuts | RTR engine (clips pipeline: 932 verified moves, 4,779 clips still undecoded — RTR is gated on clips) | In-engine, per chapter |
| Non-RTR in-between movies (WWE: `.bk2`, 219 files, 5.45 GB) | **Generated MP4s** — 3 per chapter (intro / in-between / post-match), 8 s each, 720p H.264; floor 34 chapters × 3 = **102 clips, ~816 s, ~800 MB** | **Google Flow (Veo 3.1 Lite)** — quality pick, 50 credits/day = 5×8 s/day, 720p, native audio, no on-frame watermark; **Seedance 2.0** — volume pick, ~100 credits/day, 1080p, up to 10 s, verify on seedance.tv first; **Wan 2.2 local** — unlimited, Apache 2.0, 720p/24fps, ~6 clips/hour on one consumer GPU (~24 GB VRAM for 14B). Assemble in **CapCut desktop** (free, no watermark). **Never generate match action** (AI mangles hands/faces/holds) — movies only: establishing shots, backstage, promos, post-match | `assets/story/cutscenes/STY_B<book>_<nnn>_<slot>.mp4` + registry `assets/story/cutscenes/CUTSCENES.json` (chapter, slot, prompt, generator, model, seed, reference image, duration, resolution, status, book file+line) |
| Unlocks (WWE 2K26: 33 superstars, 17 arenas, 7 attires) | Bannon unlocks per chapter: arena, attire, debuting wrestler, next chapter, readable book chapter | Unlock wiring in chapter file | Per-chapter file |
| 2K22–25 Showcase files (NOT IN HAND) | Rebuild from verified guides (labelled as rebuild, not a pull) until owned on PC (Steam) + extracted, or community-sourced | Own games on Steam → extract with Aurora CAK Foundry / jsfb tooling (VM) | Same chapter schema |

### 2E. Universe
| 2K asset → slot | Bannon replacement | Tool that does it | Deploy path |
|---|---|---|---|
| `UniverseData.jsfb` 238,456 B (Tier 0) → `BANNON_UNIVERSE` | Same data structure, Bannon shows/rivalries/divisions/power rankings as data | Tier 0 decode (A1.1) → compact JSON → wire | `assets/data/` + Universe brick |
| `Subtitle_Universe.jsfb` 118 KB + `Subtitle_Promo.jsfb` 329 KB + 11 promo files (Self, Callout, SelfPromoInterrupt, IssueOpenChallenge, AcceptOpenChallenge, PostMatchInterview, PostMatchInterviewInterrupt + Talk screens) | Bannon dialogue, cleaned writer voice, from the books | Decode subtitles (bf01) → wire text into Universe/promos; **voiceover per promo** (see §2J) | Universe/promo bricks |
| `MatchUp` project (match-card themes) | Bannon match-card themes per show (generated art at card size) | Extract `MatchUp` first → per-screen pickers only from what those files do not cover | Show graphics pickers |
| `TournamentFlow_Screens` + TournamentMatchOptions/Values (16 files) | Same bracket flow/values, Bannon tournaments (Ascension, Babel, King of the Pit, THE CRASH) | Extract → build bracket flow | Tournament brick |
| Weekly shows (7 defined, 0 shipped) + `.showprofile` (19 fields, Bannon-defined — **no 2K format exists**) | Bannon shows per brand, same 9-section Create-A-Show structure | Show brick `BANNON_CREATE_SHOW_2K26` (append) → RUN SHOW + SIM SHOW proof per show | `assets/shows/*.showprofile` |

### 2F. Island / God Within
| 2K asset → slot | Bannon replacement | Tool that does it | Deploy path |
|---|---|---|---|
| Orion 808 files (127 worlds, 21 quests, 396 Features/Orion, 178 UI); 408 `.jsfb` decoded → 637 KB compact tables | Same structure, Bannon Island (folds into God Within — **not a separate mode**, no Island menu entry) | Append `BANNON_GODWITHIN_ISLAND` (PR #196, merged, not appended) → Sdb first → pull NO SOURCE files | `assets/data/godwithin/island/` (637 KB compact tables; path list `assets/data/godwithin/island-files.txt`, 896 paths) |
| Island quest markers `9374–9378` + medallions `9442–9445` + tarot cards `9446/9479–9485` | Same markers, Bannon quest art | Wire to Island, not the arena picker | Island brick |
| Island ranks/prestige/XP, towers, events, badges (`Orion/Ranks/*`, `Orion/Prestige/*`, `Orion/*XPDataTable.jsfb`, `Orion/TowerMode/*`, `Orion/Events/*`, `Orion/Badges/*`, `Orion/Boosts/*`, `Orion/ModsAndStips/*`, `QuestStoryLines.jsfb`) | Bannon ranks/prestige/XP/towers/events/badges, same structure | Further CAK extraction (not found in any extracted subset) | Island brick |
| MyTAG / Ranked Play (Bronze 4 → Platinum 1) / Ringside Pass | **Bannon offline equivalents**, not server replication | Build-only, on the decoded structure | Island brick |

### 2G. Create suite — art per creator
| 2K asset → slot | Bannon replacement | Tool that does it | Deploy path |
|---|---|---|---|
| CAS (200 slots, 60 attire layers + 40 head/body, 40+ body templates, two-tone hair, body morphing) | Bannon CAS, same slots, Bannon parts (1,617 Available / 1,096 Purchasable / 122 Rewards / 2 DLC from Island decode) | Tier 0 decode (A1.3–A1.5) + Island CAS parts → wire | `src/components/wwe2k/` creators |
| CAA (37 `.arenaprofile` files, 56/58 fields) | Bannon arenas, same 58-field round-trip, Bannon reskin (logo → NONE on export) | Append CAA brick (PR #188, merged, not appended) | `assets/reference/wwe2k26/arenas/`, brick `BANNON_CREATE_ARENA_2K26.html` |
| CAC (99 belts, 12 logo groups) | Bannon belts, same registry, Bannon belt art (canvas preview, labelled stand-in until real geometry lands) | Sdb (names) + bf01/02/03 extraction (geometry) → GLB → wire | `assets/creation/wwe2k26-championship-registry.json`, brick `BANNON_2K26_CHAMPIONSHIPS.html` |
| CAMITB (`MITB_PresetBriefcaseThumbnails.jsfb` 112 B + `MrMoneySettings.jsfb` 84 B) | Bannon briefcase designer, same thumbnails/settings slots | Walker (A1/A4) → wire into `MITBCreator.tsx` | MITB creator |
| CAVID / CAVictory / Create-A-Image (2,000 slots) / Create-A-Sign | Bannon video/victory/image/sign creators, same slots | Extract screen/state-machine files per creator | `src/components/wwe2k/*` |
| `MatchUp` / show graphics (see §2E) | Bannon per-screen pickers | Extract `MatchUp` first | Show graphics |

### 2H. Arena / ring branding — the 20 surfaces (measured canvases)
Target px is what the file must be made/resized to. Authority: `bannon-branding-measurements.md` §4.

| # | Surface | 2K slot / canvas | Target px | Bannon replacement | Tool that does it |
|---|---|---|---|---|---|
| 01 | logo-primary | Registry logo slot | **512×512** PNG transparent (+ SVG) | Bannon brand logo per brand (17 brands) | Image generation, PIL-verify; 15/16 keep (resize 1600²→512²), RISING re-make |
| 02 | wordmark-lockup | Bannon-defined, no 2K slot | **2048×512** (4:1) | Bannon wordmark per brand | Re-generate all 16 (all wrong aspect on disk) |
| 03 | mat-centre | CANVAS mat (Bannon; no 2K source states a mat size) — full mat 5.959×5.959 m, 172 px/m | **1024×1024** | Bannon mat art per brand | 11/16 keep (resize), 5 re-make (BUC, MAPLE, NETFED, SANDLOT, SHINOBI) |
| 04 | apron-front | CANVAS apron (ruling C1: 1024×256, NOT 1024×128) — apron face 5.77–5.86 × 1.09 m | **1024×256** (4:1) | Bannon apron-front per brand | Re-generate all 16 |
| 05 | apron-side | Same canvas, Stage/Announce side | **1024×256** | Bannon apron-side per brand | Re-generate all 9 (worst: STICKUP portrait 1280×1920) |
| 06 | apron-back | Same canvas, Crowd side | **1024×256** | Bannon apron-back per brand | Re-generate all 8 |
| 07 | turnbuckle-pads | Bannon-defined; pad cover face 0.249×0.231 m, 12 pads | **512×512** | Bannon pads per brand | Re-generate all 8 |
| 08 | announce-table-front | CANVAS announceTable; table cover front 2.40×0.76 m (Bannon UE slot default 240×75×76 cm — **not** a 2K26 mesh measurement; mesh step in §4) | **1024×256** | Bannon table-front per brand | Re-generate all 8 |
| 09 | announce-table-side | Same canvas shared front/side; side face 0.75×0.76 m | **1024×256** | Bannon table-side per brand | Generate (243 missing total, surfaces 09–20) |
| 10 | floor | Registry floor slot; ringside mattress 12.10×16.78 m | **1024×1024** | Bannon floor per brand | Generate |
| 11 | titantron | CANVAS titantron + registry; display size per arena | **1024×512** (2:1) | Bannon tron per brand/arena | Generate |
| 12 | led-apron | CANVAS ledApron; LED face 5.56×1.056 m | **1024×256** | Bannon LED apron per brand | Generate |
| 13 | stage-ramp | Bannon-defined from stagePanel canvas; stage deck 12.19×6.10 m, ramp 3.66 m wide | **1024×512** | Bannon stage/ramp per brand | Generate |
| 14 | barricade | Bannon-defined, no 2K canvas; per-segment 1.50×1.07 m | **1024×768** (4:3) | Bannon barricade per brand | Generate |
| 15 | banner-arena | Bannon-defined; hanging banner face | **1024×512** | Bannon arena banner per brand | Generate |
| 16 | banner-light-rig | Bannon-defined; ceiling banner unit 8.41×5.76 m | **1024×768** | Bannon light-rig banner per brand | Generate |
| 17 | poster-promo-1 | Bannon-defined; standard poster ratio | **1024×1536** (2:3) | Bannon poster per brand | Generate |
| 18 | poster-promo-2 | Same | **1024×1536** | Bannon poster per brand | Generate |
| 19 | crowd-sign-1 | Bannon-defined; hand-held sign board ratio (NOT the 60.6 m `wmmr26_sign_01` venue sign) | **1024×1280** (4:5) | Bannon crowd sign per brand | Generate |
| 20 | crowd-sign-2 | Same | **1024×1280** | Bannon crowd sign per brand | Generate |

**Branding status on disk (measured with PIL, 2026-11-22):** 127 PNGs on disk (97 counted in the branding lane, 127 by disk count — use 127). **26 keep** (resize only: 15 logos, 11 mat-centres). **71 re-make** at target aspect. **243 not yet generated** (surfaces 09–20). **0 at target px exactly.** No brand complete (target 20 × 17 = 340). STICKUP only 1/20 (apron-side; logo/mat/apron-front failed first). Generate in batches of 4 (HTTP 429 hit the branding lane). Registry: 17 registry apron PNGs at 1024×128 are wrong height vs ruled 1024×256 — re-make or file a correction with a cited source. Registry logo (512²), titantron (1024×512), floor/wall (1024²) already match — no change.

**Ring/arena textures that are 2K's, not generated:** the 56 2K26 kit textures (§1F) and the 102 2K19 PNGs + `texmap.json` are *real 2K textures* embedded per texmap (`baseColorTexture` / `normalTexture` / `emissiveTexture`, the layout `BANNON_ARENA_2K` already consumes) — they are not re-generated, they are embedded. 39 procedural screens go to the procedural screen. 46 unmapped mesh names + NaN/extreme-UV meshes get the industry-standard fix (re-harvest from YOBJ `textures[]` lists, or documented flat-PBR fallback — never grey).

### 2I. Videos / tron / show graphics
| 2K asset → slot | Bannon replacement | Tool that does it | Deploy path |
|---|---|---|---|
| bf90 `.bk2` (219, 5.45 GB) → titantron / show videos / entrance movies | Generated MP4s (see §2D) + in-engine tron (real 2K26 tron textures: `Stage_Tron_01_color` 1024², `LED_Bake_Proxy_emissive`, `LED_Bulb_01_emissive`) | Flow / Seedance / Wan 2.2 for MP4s; extract → transcode for any `.bk2` studied (Bink tools on VM, then MP4 — never ship `.bk2`) | `BANNON_TRON` / show graphics; `assets/story/cutscenes/` |
| `MatchUp` match-card themes | Bannon match-card art per show | Generated art at card size | Show graphics pickers |
| Loading screens / Credits / Gamepad (LightBar/TriggerEffect/Vibration) / Color palettes | Bannon loading screens (generated art), credits (Bannon names), palettes from `CommonUI/*ColorPaletteTable` | Extract palettes → wire; generate loading art | Presentation polish |

### 2J. Audio / voiceover — what replaces 2K's voices
| 2K asset → slot | Bannon replacement | Tool that does it | Deploy path |
|---|---|---|---|
| `theme_2k26_01–20.ogg` (entrance themes) | Bannon entrance themes per wrestler/show (generated music or licensed-free tracks — **not** WWE themes) | Music generation / free music library (pick verified in the BK2/voiceover lane — **not yet landed in a file as of this map; see §4**) | `assets/audio/bannon/` + `BANNON_JUKEBOX` |
| `vo_1–6.ogg` / `comm_1–28.ogg` (voice / commentary) | Bannon voiceover: narration + dialogue in the cleaned writer voice, per chapter/promo; commentary lines per match | **Free top-quality TTS / voice generation — pick not yet landed in a file; do not invent a tool here.** The BK2/voiceover lane (spawned 2026-11-22) is the lane that names it. Until it lands, voiceover is a GAP with a named slot, not a tool | `assets/audio/bannon/vo/` + registry per chapter |
| `MusicList.jsfb` 64 KB → `BANNON_JUKEBOX` | Bannon track list, same jukebox structure | Decode `MusicList.jsfb` → wire track list (Bannon tracks, not 2K's) | `BANNON_JUKEBOX` |
| Chant/pop/hit/bed OGGs (75 entries total in `assets/audio/2k26/`) | Bannon crowd audio per arena (generated / recorded crowd beds) | Wire per-file, verify before claiming live | `assets/audio/2k26/` (2K files, study/reference) → `assets/audio/bannon/` (shipped) |

### 2K. Belts / titles / MITB
| 2K asset → slot | Bannon replacement | Tool that does it | Deploy path |
|---|---|---|---|
| 99 belts (12 logo groups) → CAC editor | Bannon belts, same registry slots, Bannon belt art (canvas preview labelled stand-in until real geometry lands) | Sdb (display names) + bf01/02/03 extraction (2.3 GB geometry) → GLB | `assets/creation/wwe2k26-championship-registry.json`, brick `BANNON_2K26_CHAMPIONSHIPS.html` |
| MITB briefcase geometry (in bf01/02/03, unextracted) | Bannon briefcase, same designer slots (`MITB_PresetBriefcaseThumbnails.jsfb` 112 B, `MrMoneySettings.jsfb` 84 B) | Extract, do not model a briefcase | MITB creator + ladder match |
| `Ladder_Minigame.jsfb` + `MatchCreatorTables.jsfb` (A1.2) | Same minigame/rules, Bannon values | Tier 0 decode → wire into `applyToMatch` | Match types brick |

### 2L. Removed features — last game they were in (pull from that game, not from 2K26)
From `bannon-removed-features-ladder-cage.md` / `bannon-removed-features-modes.md` (2026-11-22):
| Feature | Last game as OMG / full version | Last verified present | Pull from |
|---|---|---|---|
| OMG Moments system (37 in 2K20) | **WWE 2K20 (2019)** — label, Skills/Abilities screen and finisher-cost gate removed in 2K22; most spots survived as ordinary moves | — | 2K20 files (OMG system) + 2K22+ ordinary-move forms |
| Diving finisher off a ladder (Frog Splash / Swanton / Super Stomp / RKO off ladder, through table) | **2K20** as finisher; **absent 2K22–2K24**; **returned in 2K25** | 2K25 | **2K25 form** (not just 2K20 OMG form) |
| Break-Out Finisher (throw opponent through cage wall with a finisher, instant win) | **2K20** — never returned as a finisher (cage walls break in 2K25 by accumulated damage/slams, not finisher instant-win) | 2K20 | 2K20 files |
| Finishers off the top of the cage | **Never removed** — verified in 2K22, 2K23, 2K24, 2K25 (what was lost was the OMG prompt/cost, not the spot) | 2K25 | 2K26 banks first (clip-name search, undecoded) |
| Paired ladder finishers, ladder-bridge powerbombs, HIAC wall breaks, throwing opponents off the cell, Ring Breaker, Pod People, Outside/Apron Superplex | — | 2K23 (most also 2K22) | 2K23/2K25 guides + 2K26 banks |

## §3 — The free best stuff, attached to its job (so it never needs re-describing)

| Tool / thing | Free terms (verify on vendor page on the day of use) | Attached to (job) | Where it lives in the repo/plan |
|---|---|---|---|
| Google Flow — Veo 3.1 Lite | 50 credits/day = 5×8 s clips/day, 720p, native audio, no on-frame watermark (invisible SynthID only); Fast/Quality retire 2026-12-05, Quality costs 100 credits (more than a free day) | **Quality pick — hero cutscene MP4s** (chapter intros, post-match, backstage promos) | §2D; registry `assets/story/cutscenes/CUTSCENES.json` (`generator: flow-veo-3.1-lite`) |
| Seedance 2.0 (ByteDance) | ~100 credits/day, 1080p, up to 10 s, no watermark per seedance.tv guide — **VERIFY on seedance.tv first** (a reseller says free = 5 credits once) | **Volume pick — bulk cutscene MP4s** (mid + post for most chapters) | §2D; registry (`generator: seedance-2.0`) |
| Wan 2.2 (Alibaba, local) | Unlimited, $0/clip, Apache 2.0, no watermark, full commercial rights; 720p/24fps, ~6 clips/hour on one consumer GPU (~24 GB VRAM for 14B). **Do not use Wan 2.6 local — no official 2.6 weights exist** | **Unlimited pick — "a whole bunch"** (bulk MP4s, unattended, ~17 hrs for the 102-clip floor) | §2D; registry (`generator: wan-2.2-local`) |
| CapCut desktop | Free editor, no watermark, up to 4K export | **Assembly/editing** (trim, audio, fade) — not generation | Per-chapter workflow step 5 |
| Image generation (media generation, same tool as `bannon-branding/`) | Per-brand prompts, target px in every prompt, PIL-verify before counting done; batches of 4 (HTTP 429) | **All generated art** — branding surfaces 01–20, menu tiles, chapter art, HUD art, match-card art, loading screens | `bannon-branding/` (127 PNGs on disk) + per-area dirs; registry `assets/images/bannon_show_images.json` (73 slots, 17 brands) |
| In-engine render pipeline | No generator — Three.js / game renderer, model + attire + arena lighting, screenshot → PNG | **All wrestler renders** — character-select LargeCards/SmallCards, CAS portraits, chapter-card portraits | `assets/images/cards/` (proposed) |
| 2K26 files themselves (extracted base) | Owner's own 2K26 files / public mods only; proprietary code is used per owner direction ("this is a mod — copy/use the proprietary code and files, build on top of them") | **The slot map for everything** — layout, field order, sizes, formats, timing | `assets/reference/wwe2k26/`, `assets/data/`, `tools/2k26-*` |
| Voiceover / TTS | **NOT YET PICKED — see §4.** Do not invent a tool here | Narration + dialogue + commentary | GAP — named slot, no tool attached yet |
| Music generation | **NOT YET PICKED — see §4** | Entrance themes / jukebox tracks | GAP — named slot, no tool attached yet |

**Style block (paste into every generated-video prompt):** Cinematic sports-documentary style, 35mm, shallow depth of field, arena tungsten + neon, film grain, no text on screen, no logos, no watermark, 16:9, 24 fps, photorealistic, consistent with the reference image. Per-brand palette from the books (SHINOBI #39ff14 on #0a0a0a, etc.) — never WWE red/black, never a WWE logo, never a real wrestler's face or attire. Image-to-video from Bannon reference stills for character consistency; one character sheet per wrestler before generating their chapters.

## §4 — What is still missing (exact pull steps, in order)

1. **TXT grep** — no OTTR `.txt` is on disk in this workspace; repo is private, raw/API fetch 404s unauthenticated. Get the TXTs from a git-authed checkout or Drive copy, then run the grep in `bannon-story-mode-showcase-base.md` §1c. Until then every book count is the floor (27 named, ≥34 playable) and every chapter file is a slot, not a filled chapter.
2. **2K22–2K25 Showcase files** — not in hand. Own the games on PC (Steam) and extract them with Aurora CAK Foundry / jsfb tooling (VM), or community-source the Showcase chapter data. Until then, guide-only rebuilds, labelled as such.
3. **Tier 0 bf02 decode (Batch A1)** — 8 files, ~1.1 MB, VM-only (`jsfb-walk.js`; inputs + walker lib live on the Oracle VM only). Unlocks Universe, match-type rule values, Stables, MyGM, entrances. Branch `muse/tier0-bf02-decodes` from `muse/web-upgrade`; prep sheet `bannon-batch-A1-prep.md`.
4. **Sdb decode** — 12 main + 6 Orion `.sdb`, encrypted, 0 decoded. Check the sibling SDB lane's result first; do not start a fresh crack from scratch. Blocks every name (moves, belts, UI strings, Island dialogue).
5. **`.cak` extraction** — 8 arena `.cak`s unextracted (~3.36 GB: Rev, HIAC, TLC, WM42, WM20, WM30, Colosseum, ERAS); 7 unknown CAKs (95.94 GB) + 15th Steam CAK (~12 GB) not even catalogued. Aurora CAK Foundry is Windows/VM-only and its dir here is empty; `unrar`/WinRAR first for RARv5 packs (ERAS, WM42, WM20, TLC unreadable by 7z 23.01 here); ERAS is truncated (533 MB on disk vs 1,588 MB physical, ~1.06 GB short — resume with `curl -C -` first). Never extract a `.cak` into `/tmp` (512 MB tmpfs filled twice). OG Chamber zip is a dead 1,652 B HTML doc — do not re-attempt.
6. **UI screen-file extraction** — only 1/83 screens parsed. Extract `MainMenu_Screens.jsfb`, `MatchSelect_Screens.jsfb`, `ingame_HUD` layouts (1v1/tag/triple/fatal-4-way first), `create_moveset/*.jsfb` (verify PR #384 first), `CreateShow/` + `ShowPresentation.jsfb`, `MatchUp`, GhostWriter 22 files, `MusicList.jsfb`, `MyStats_Database.db`, `director2_wwe.iff`, HideCtrlData, TutorialModes/FTUE.
7. **`.bk2` study (not shipping)** — 219 files, 5.45 GB, unextracted. Decode with Bink tools on the VM, transcode to MP4 for study only. Never ship `.bk2`.
8. **Voiceover + music picks** — the BK2/voiceover lane (spawned 2026-11-22) had **no file landed** when this map was written (`bannon-bk2-videos-voiceovers-all-modes.md` does not exist). That lane is the one that names the free TTS/voice tool and the free music tool. Do not invent them here; attach them to §2J when that lane lands.
9. **Announce-table mesh measurement** — `Props/0006_Announcer_Table/0006_Announcer_Table.mcd` (534,088 B) + `0007_Announcer_Table_Cover` (112,928 B) in bakedfile01; extract → `tools/mcd2glb/mcd.py` → `tools/scale/measure_glb.py` (VM). Until then quote 240×75×76 cm as "Bannon UE slot default", never as "2K26 mesh measured".
10. **Append + sync + census** — web-upgrade is ~20 merges ahead of main (`eb352e4`); append (`append_bricks.py` + modes + creation, in order) has not run on main; 0/28 systems at score 2; fresh `phone_play` census blocked (needs real checkout + hosted build). Merge queue: #387 → #389 → #388 → #198 → #148 → #130 → #147; PR #391 (rings wiring) needs Mars review.

## §5 — Naming, registry and deploy rules (so the replacement is findable)

- Cutscene MP4s: `assets/story/cutscenes/STY_B<book>_<nnn>_<slot>.mp4` (`intro` / `mid` / `post`), registry `assets/story/cutscenes/CUTSCENES.json`.
- Chapter files: `assets/story/STY_B<book>_<nnn>.json`; `StoryMaster` + `StoryModeConfig` at `assets/story/`.
- Branding art: `bannon-branding/<brand>/media-generation-<nn>-<surface>-*.png` + JSON sidecar; registry `assets/images/bannon_show_images.json`.
- Cards/renders: `assets/images/cards/<wrestler>_large.png` / `_small.png` (in-engine renders, not generated portraits).
- Voiceover: `assets/audio/bannon/vo/<chapter>_<line>.ogg|mp3` (format set when the voice tool lands).
- Every new dir goes in BOTH deploy lists in the same PR. One chapter, one proof, one PR. CHECKPOINT first.

## Sources

- `bannon-hidden-systems-catalogue.md` (§A–§G: jsfb, UI, arenas, characters, systems, music/videos/belts)
- `bannon-hidden-assets-unhidden.md` + `bannon-hidden-props-catalogue.md` (819 props, 219 `.bk2`, 99 belts)
- `bannon-story-mode-showcase-base.md` (§0–§5: TXT inventory, five Showcase modes, replacement map)
- `bannon-story-mode-cutscene-videos.md` (§1–§6: Bink 2, Flow/Seedance/Wan 2.2, 102-clip floor, style block)
- `bannon-story-mode.md` + `bannon-story-mode-objectives-count.md` (Story Mode plan, pick-a-character paths)
- `bannon-branding-measurements.md` (§4 spec sheet 01–20, §5 verdict 26 keep / 71 re-make / 243 missing)
- `bannon-2k26-show-universe-island.md` (Universe/Island/MyGM, 28 systems)
- `bannon-removed-features-ladder-cage.md` + `bannon-removed-features-modes.md` (OMG 2K20, diving ladder finisher back in 2K25, Break-Out Finisher 2K20, cage-top finishers never removed)
- `bannon-how-2k-builds-it.md` + `bannon-2k-quality-phone-pwa.md` (photogrammetry, 16 influences, texture sizes, 1:1 m scale)
- `bannon-stages-textured/textures-2k26/_index.csv` (56 textures, 42 blobs) + `bannon-2k19-texture-hunt.md` (102 PNGs, texmap 775 keys)
- `bannon-everything-wired-done.md` (PR #391, Batch A2, merge queue)
