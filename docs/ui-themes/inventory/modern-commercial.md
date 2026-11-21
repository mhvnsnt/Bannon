# UI Inventory — Modern + Other Commercial Games

**Lane:** Bannon UI pull program · **Date:** 2026-11-20 · **Workdir:**
`~/workspace/bannon-ui-pull/` · **Deliverable:** this file
(`inventory/modern-commercial.md`)

**Scope:** 2K26 (already done — summarised, not redone), 2K19, Def Jam
(Vendetta + Fight for NY), Urban Reign, Tekken 3/5/7, Yakuza 0,
TNA iMPACT!, Backyard Wrestling 1+2, SmackDown vs Raw series, WWE '13,
Day of Reckoning 1+2, WrestleMania XIX. Inventory + theme specs only —
**no engine code, no git touches.**

**Evidence labels (used on every claim):**
- **FILE-VERIFIED** — I read the file on this VM in this run (path given).
- **API-VERIFIED** — I listed/read it via the GitHub API in this run
  (repo + path given).
- **FROM-MEMORY/WEB** — from public web sources (URL given) or general
  knowledge; needs a real-file check before build. Hex values with this
  label are APPROXIMATE — sample from real screenshots before building.

**Standing constraint for every theme:** Bannon's presentation standard
(`docs/presentation/BANNON_PRESENTATION_STANDARD.md` in the Bannon repo)
forbids on-screen text during play — move names appear at most once, in
one small broadcast lower-third, only for finishers, signatures and the
match result. HUD themes below describe each game's *look*; the theme
system must adapt them to that rule (meters/bars/glyphs are fine, text
callouts are not).

**Theme infrastructure already in place (build on it, don't rebuild):**
- K2 kit: `src/components/wwe2k/k2Theme.ts`, `K2Shell.tsx`,
  `K2CategoryList.tsx`, `K2Counters.tsx`, `K2Prompts.tsx`,
  `K2SearchSort.tsx` (+ creation screens) — FILE-VERIFIED in
  `~/workspace/bannon-2k26-ui/repo/src/components/wwe2k/`.
- 2K26 data + React + engine brick — see §1.
- Western Heart CSS-skin precedent: `mhvnsnt/western-heart` `game/t7-skin.css`
  (5,828 B), `game/menu-t7.css`, `game/select-t7.css`, `game/select-t8.css`,
  `game/ui_sources.json` — API-VERIFIED listing. The T7/T8 skins prove the
  "measured rules → CSS" pattern works without shipping Namco pixels.

## 0. Summary table

| Game | UI assets in hand | Theme buildable? | Biggest missing piece |
|---|---|---|---|
| 2K26 | Full catalog + wired React/engine UI | ✅ DONE (PR #170) | 13 create_moveset .jsfb + fonts (CAKs gutted) |
| Tekken 7 | 622 textures incl. flash UI set, 80 SW_UI layout bins, measured color/size doc, CSS skin exists | ✅ YES — best in hand | SW_UI .bin format decode (layout semantics) |
| Urban Reign | UI-SYSTEM.md, VGS format doc, 38 "decoded" PNGs, raw .vgs/.ppk | ⚠️ PARTIAL — docs strong, pixels garbled | VGS tile-payload decode (PNGs are grayscale noise) |
| Tekken 5 | 6 TIM2 PNGs + title-bg, ISO acquisition recorded | ⚠️ PARTIAL — 7 pixels + docs | Full ISO UI pull (status of Oct 23 download unknown) |
| Tekken 3 | 11 TIM PNGs (menus/fonts/title/char-art), 8,556-texture inventory | ⚠️ PARTIAL — small set | More TIM pulls; owner law: T3 is last-resort fallback |
| Tekken 8 | Full char-select decode + owner ref captures + select-t8.css | ⚠️ PARTIAL — select screen only | Everything except char-select |
| Def Jam FFNY | XML data model, GCONFIG audio vols, full ISO in GRE release | ❌ NO UI pixels yet | Extract SCREENS/ + FONTS/ from the ISO (short path) |
| Def Jam Vendetta | Recomp mod-kit docs only | ❌ NO | ISO + UI extraction |
| Yakuza 0 | Battle/motion PARs only; PAR unpacker exists | ❌ NO UI files | Extract UI PARs from Steam depot 638971 |
| 2K19 | 597 CAW DDS, Genesis guide, ref screenshots; NO UI files | ❌ NO UI files | UI PAC pull; pac_unpack.py source missing (only .pyc) |
| TNA iMPACT! | Nothing | ❌ NO — web-only spec | Whole-game pull; no teardown exists anywhere in repos |
| Backyard Wrestling 1+2 | Move-data FAQs only | ❌ NO — web-only spec | GAMEDATA.WAD extraction (ResHax login-gated scripts) |
| SmackDown vs Raw | Nothing | ❌ NO — web-only spec | Whole-game pull; no teardown exists |
| WWE '13 | Nothing | ❌ NO — web-only spec | Whole-game pull; no teardown exists |
| Day of Reckoning 1+2 | Nothing | ❌ NO — web-only spec | GameCube ISO teardown (WM XIX tools may partly apply) |
| WrestleMania XIX | Deep non-UI teardown; NO UI files | ❌ NO UI files | UI/menu archives still on the ISO (menu.mpq known) |

---

## 1. WWE 2K26 — ALREADY DONE (Bannon PR #170, landed) — DO NOT REDO

**Source:** local branch clone `~/workspace/bannon-2k26-ui/repo/`,
branch `muse/2k26-ui`, commit `8bc900b` ("2K26 UI: tile menu, options,
two-meter HUD, engine settings brick + pull manifest") — FILE-VERIFIED.
Docs: `docs/2K26_UI_PULL.md` (224 lines), `docs/2K26_CREATE_MOVESET_PULL.md`
(384 lines). Research: `~/workspace/bannon-2k26-ui/research/`
(`ui_paths_all.txt` 8,073 lines, `CAS_Screens.jsfb` + `.walk.json`,
`genesis-user-guide.pdf`, per-bakedfile path lists).

### 1.1 What PR #170 covers

**Catalogued (paths + counts in repo, files NOT extracted):**
- **8,073 unique UI paths** across bakedfile01/02/03/50/52 catalogs —
  `tools/frontend/data/wwe2k26_ui_paths.txt`,
  `tools/frontend/data/wwe2k26_ui_catalog.json`
  (regenerator: `tools/frontend/gen_2k26_ui_catalog.py`).
- **83 screen files** (`UI/Screens/*_Screens.jsfb`): MainMenu, Exhibition,
  MatchSelect, MatchCreator, PauseMenu, Career, MyGM, MyFaction, Universe,
  Showcase, Tournament, OnlineMenu, CommunityCreations, FTUE/Performance
  Center, all eleven creators (CAS/CAA/CAC/CAE/CAM/CAMITB/CAVID/CAVictory/
  CreateShow/Image), and **Orion** — The Island's eleven screens.
- **96 project groups** (`UI/Projects/*`): `ingame_HUD` (69 layouts, one
  per match type — 1on1 through 8-man, tag, triple threat, fatal 4-way,
  Royal Rumble, Chamber, Iron Man, WarGames, Gauntlet — each with a
  `_managers` variant, plus `Super_Finisher_Prompt`, `referee_meter`,
  `inferno_meter`, `Quit_Match_Minigame`, `MITB_CashIn_Notification_Layout`),
  `2k22_HUD` (37), `2K21_CREATE` (97: create_moveset, create_superstar,
  create_championship, create_show, create_mitb, custom_match, gimmick),
  `2K23_CharacterSelect` (LargeCards/SmallCards, MatchSelectHome/
  MatchCategory/MatchOptions/MatchRule/Arena/Belt), `MatchUp`,
  `replay`, `match_result`, `nameplate`, `locator`, `ShowAssets` (485).
- **29 state-machine UI flows** (`StateMachine/UI/*`): CAA, CAC,
  CAEntrance, CAMITB, CAS, CAVID, CAVictory, HUD (HUDTest), MyGM, Orion,
  Performance26, `MatchupLoadingScreenFlow`, `PopupInformationMenuFrame`,
  `SmartMenuBG`.
- **48 main-menu tiles** (`UI/Assets/MainMenu/TileAssets/MM_Tile_*`).
  Tile names ARE the menu structure — HOME: Play, MyRise, MyGM,
  TheIsland, Showcase, MyFaction, RingsidePass; CREATE: Superstar,
  Moveset, Entrance, Arena, Championship, Show, MITB, Victory, Video,
  Image, Sign; EXTRAS: Gameplay, Controls, Audio, Jukebox, LockerCodes,
  PC (Performance Center), Roster + GraphicSettings, InputSettings,
  Benchmark, Credits, DeletionUtility; ONLINE: CC, Leaderboards,
  Lobbies, OnlineOptions.
- **CommonUI tables** (`CommonUI/*`): per-mode color palettes
  (`GameModeColorPaletteTable`, `MatchTypeColorPaletteTable`,
  `MyRiseColorPaletteTable`, `PlayerPipColorPaletteTable`,
  `ShowcaseColorPaletteTable`), `MatchSelect/TournamentMatchOptions`,
  `CommunityCreations/MovesCategoryData`, `FancySpriteLibrary`.
- **HUD animation states** (`UI/Assets/Animations/Gameplay_Hud/*`):
  Finisher_Meter, Limb_Damage, Kick_Out_Meter, Pin_Button_Mash,
  Button_Prompts (incl. Reversal_Prompt_Pulse), Buffs_Debuffs,
  Cage_Escape, Ladder_Minigame, I_Quit_Match_Minigame, Guest_Referee
  (Referee_Meter), Inferno_meter, Manager_Gauge, FiredUp_Glow.

**Wired into Bannon (this PR):**
- **Data** — `src/data/wwe2k26_ui.ts`: `K26_MAIN_MENU` (31 tiles, each
  with literal `MM_Tile_*` name, Bannon target, honest status —
  FILE-VERIFIED counts: 29 wired, 8 bannon-analogue, 8 planned,
  22 not-in-bannon), `K26_SCREEN_GROUPS` (83 screens grouped),
  `K26_HUD_LAYOUTS` (30 ingame_HUD layouts by match type),
  `K26_SETTINGS_SCHEMA` (2K26 Options rows with Bannon binding).
- **React** — `src/components/wwe2k/K2MainMenu.tsx` (tile menu, live
  tiles bright, unmapped tiles dimmed with honest note),
  `K2Options.tsx` (Gameplay / Presentation / Balancing / Controls /
  Audio tabs; wired rows live, rest dimmed with reason), `HUD2K.tsx`
  (`meterModel: '2k26'` — independent Signature meter bar next to
  Finisher stocks; maps onto the engine's single momentum + 3-stock
  bank honestly: signature IS momentum at cost 50, stocks ARE
  `_finBank`), `src/pages/GameClient.tsx` (tile menu = `main_menu`
  screen; new `options` screen; settings persist to localStorage
  `bannon_2k26_settings`; `BANNON_SET_SETTINGS` / `BANNON_OPEN_MODE`
  posted to the engine iframe).
- **Engine brick** — `tools/frontend/bricks/BANNON_2K26_UI.js` (381
  lines, FILE-VERIFIED — read in full): `get()/set()` over real hooks
  (difficulty → engine `difficulty` global + `#diffName` +
  `saveMatchState()`; musicVolume → `BANNON_SETTINGS.volume` +
  `BANNON_JUKEBOX.setVolume`; matchMusic → jukebox; lowerThird /
  subtitles → `BANNON_PRESENT.set`); settings panel (9 rows: 3 gameplay,
  4 presentation, 2 audio) opened from pause menu (SETTINGS button) and
  play menu (SETTINGS tile), closes back to origin
  (`pause_settings`/`menu_settings` states, Escape closes); mode doors
  (`BANNON_OPEN_MODE` clicks `pmExhibition`/`pmCareer`/`pmUniverse`/
  `pmGodWithin`/`pmFreeRoam`/`pmTraining`, with pending-mode flag across
  saves-brick reloads). Injected into both engine files by
  `tools/frontend/inject_2k26_ui.py` (idempotent, `node --check` first).
  Stored-only rows (honestly labelled in-panel, no engine consumer yet):
  blood, cameraShake, hardcore, graphicsQuality.
- **2K26 Options structure** (SEARCH-VERIFIED in the PR doc, from public
  guides): Options > Gameplay (Difficulty, Weight Detection, Stamina
  Mode, Submission/Pin Mini-Game, Trading Blows, Chain Wrestling, Rope
  Break, Blood, Stun, Subtitles, Tutorial Tips…), Presentation (camera,
  HUD displays, Superstar HUD, Control Help, Referee Counts, Camera
  Cuts/Shakes, Super Finisher VFX, Vibration), Balancing (AI reversal
  sliders, stamina recovery, pin/kickout difficulty…), Controls, Audio.
  Options hub tiles: STORE, ROSTER, EXTRAS, JUKEBOX, CONTROLS, GAMEPLAY,
  PERFORMANCE CENTER, AUDIO VOLUME.

**The one UI file actually extracted and parsed:**
`bakedfile02/UI/Screens/CAS/CAS_Screens.jsfb` (159,872 B) — the only UI
`.jsfb` in the extracted subsets. Local:
`~/workspace/bannon-2k26-ui/research/CAS_Screens.jsfb` +
`CAS_Screens.jsfb.walk.json` (file id `CasS`, 199 root entries, 332
strings). Vocabulary: `create_button_list`,
`create_button_list_no_indent\create_category\title`,
`create_body_height_weight`, `create_body_template`,
`create_block_body_head/torso/appendage`, `create_paybacks`,
`superstar_statistics`, `edit_superstar_abilities/skills/hit_point_ratio`,
`parts_placement`, `color_picker_left_layout`, `single_slider_layout`,
`scrolling_list_layout`, `common_cas_grid_layout`, `custom_images`,
`gimmick_select`, `gimmick_hub`, `persona_select`, `create_onboarding`,
`create_tall_grid`, `create_toggle_list`, `superstar_image_tile_layout`.

**Reference screenshots (local):** `~/workspace/bannon-2k-reference/` —
`attire-screen.webp`, `body-parts-2k26.jpg`, `caw-main.jpg`,
`lower-body.png`, `moveset-menu.jpg`, `personas-screen.jpg`,
`upper-body-2k26.webp` — FILE-VERIFIED (7 files, 940 KB total). These
are the visual references the K2 creation screens were built from.

### 1.2 2K26 theme spec (the baseline every other theme plugs into)

- **Palette (FILE-VERIFIED from `k2Theme.ts` + the brick):** primary red
  `#e31837` (gradient `#c8102e` → `#e31837` → `#b3122c`, deep red
  `#a8122a`); background gradient `#14141f` → `#0a0a0f` → `#050508`;
  panels `#16161f` / `#1e1e2b`; text `#f5f5f7` / `#e8e8ec`; muted
  `#9a9aa8` / `#6b6b78`; accents gold `#f5c518`, green `#3fae5a`, blue
  `#2e9bd6`.
- **Font style (FILE-VERIFIED, catalogued not extracted):** 14 Slug
  FontPacks in `UI/Assets/Slug/FontPacks/` — Hyperspace Bold/Heavy/
  Regular (+ Gameplay variants), Proxima Nova Black / Bold Gameplay /
  Bold Menu / Regular Menu / Regular FTUE, Dharma Gothic Ex Bold,
  Connor Black, Tactic Sans Ext Exd, Atomic (~124 MB expanded total).
  No `.ttf`/`.otf` in the UI catalog. The wired UI uses system-ui as
  stand-in (see brick) — the real fonts are a pull item, not a build item.
- **Menu layout:** tile grid (48 tiles, 4 groups HOME/CREATE/EXTRAS/
  ONLINE) — see K2MainMenu.tsx.
- **HUD layout:** two-meter (Signature bar + Finisher stocks), per-match-
  type layouts (69 catalogued; 1v1 wired via HUD2K).
- **Settings:** 5 tabs (Gameplay/Presentation/Balancing/Controls/Audio);
  9 rows wired in-engine (see §1.1). Not in Bannon: weightDetection,
  staminaMode, pin/submission minigames, tradingBlows, chainWrestling,
  ropeBreak, cameraCuts, balancing sliders, targeting, vibration.
- **Accessibility (FILE-VERIFIED):** subtitles toggle (wired),
  lower-third toggle (wired), HUD visibility toggle (wired via Options >
  Presentation). No colorblind mode, no text-size option in the wired set.
- **What is still blocked (do NOT treat as done):** the 13
  create_moveset `.jsfb` files + 18 create_common layouts + 6 tile
  textures + 14 font packs (144 MB with fonts, ~20.4 MB without) are
  catalogued, NOT extracted — the GameDrive CAKs on the VM are gutted
  (~12% physically present; all 13 create_moveset payload spans are
  holes). Needs: disk relief + a complete CAK source (re-complete the
  GameDrive torrent, 2 seeders, or unpack the 108 GB FitGirl repack).
  Full detail: `docs/2K26_CREATE_MOVESET_PULL.md` §5. The 2K26
  5-signature + 5-finisher independent meters also need a second engine
  meter (layout ready, engine not).

---

## 2. WWE 2K19

### 2.1 Did any 2K19 UI come with the arena PACs (PR #141)? NO.

**FILE-VERIFIED** — checked `~/workspace/bannon-verify-and-complete/lanes/arenas-a1/arena-index.json`
(173 PACs, 7,624 files) directly:
- Internal dirs are `SGSN`, `MVSR`, and hash-named dirs only — no UI/menu/
  GFX dirs.
- 2,165 DDS/library names are arena-geometry textures (aprons, Titantron,
  ladders, logos). The only "screen" hits (8: `screen.dds`,
  `screen_n.dds`, `screen_g.dds`, `screen_r.dds`, `screen_SC.dds`,
  `bg_screen.dds`, `screen_Taker.dds`, `screen_Vince.dds`) are
  **Titantron/arena screen textures**, not menus.
- Zero GFX/UI entries. The A1 lane doc (`A1_2K19_ARENAS.md`, via
  `~/workspace/bannon-2k-arena/BRIEF.md`) confirms: 163 arena PACs
  indexed, 8 GLBs converted, **untextured** (textures indexed, not
  embedded). **No 2K19 UI textures or menus came with the arena pull.**

### 2.2 What 2K19 material IS in hand

- **Extracted 2K19 content** (API-VERIFIED listing of
  `mhvnsnt/western-heart/teardown/wwe2k19/` + FILE-VERIFIED local
  inventory `~/workspace/wrestling-full-pull/other-games/INVENTORY.md`
  §1): 1,678 files, 719 MB — `extracted/ch/` (2 full character models,
  YOBJ), `extracted/edit/ch/` (597 CAW DDS textures + 5 CNPC/CNCT pairs),
  `extracted/edit/fullbody_type|body|head|hair/` (34 undecoded blobs),
  `extracted/ingame/motion/body/50_mpc/` (1,000 motion `.bin` blocks).
  **No UI dir, no menu/HUD files.** Staged locally:
  `~/workspace/wrestling-full-pull/other-games/wwe2k19/` (48 files,
  67 MB — docs + both `ch/` dirs + CNPC/CNCT + full `INDEX.csv`).
- **Genesis guide** (FILE-VERIFIED):
  `~/workspace/bannon-2k26-ui/research/genesis-user-guide.pdf`
  (961,920 B) + `genesis-guide.txt` — documents the **2K19 moveset
  editor** (300+ slots per wrestler, fixed positions; Pre-Match Warmup
  slots 1–5 are entrance-only idle animations — combat moves there crash
  the game) and Genesis's **string editor for menu labels**. Genesis
  itself is closed source (README + guide only). This is the best in-hand
  documentation of 2K19's editor UI structure.
- **2K19 docs** (FILE-VERIFIED, staged at
  `~/workspace/wrestling-full-pull/other-games/notes/wwe-2k/`):
  `WWE2K-SELECTIVE-EXTRACTION.md` — the owner directive to pull
  creation-suite files only (`pac/edit/`, CAW, face scan, tattoos, **UI**)
  — i.e. UI PACs were always on the shopping list, never pulled.
- **Reference screenshots:** `~/workspace/bannon-2k-reference/` is 2K26,
  not 2K19 (filenames say 2K26). No 2K19 UI screenshots in the workspace.

### 2.3 What would need pulling

- 2K19 UI PACs from the game: Steam app 817130 / depot 817131 (owner
  license) on the Oracle VM, or the 51 GB 2K19 CSF copy on archive.org
  (per `WWE2K-SELECTIVE-EXTRACTION.md` / `WWE2K15-23-ACQUISITION.md`).
- **Tooling gap (FILE-VERIFIED):** `pac_unpack.py` source is NOT in the
  workspace — `~/workspace/pac-toolchain/` holds only
  `__pycache__/pac_unpack.cpython-312.pyc` (bytecode) plus
  `yobj`/`yuke_bpe`/`yanm` `.pyc` files and `push_tools.py`. The A1
  BRIEF.md cites `~/workspace/pac-toolchain/pac_unpack.py` as the
  unpacker, but the `.py` file itself is gone. Recovery = decompile the
  `.pyc`, or re-port from WrestleMINUS (see
  `~/workspace/pac-toolchain/wrestleminus/` + `yukesbpe/`). The
  other-games inventory already flagged this as the single biggest
  2K19 tooling gap; it is still open.

### 2.4 2K19 theme spec (FROM-MEMORY/WEB — no real UI files in hand)

Sources: GameSpot/GamesRadar/GamerTemple 2K19 reviews, WhatCulture
options guide, Facebook main-menu screenshot description
(see Appendix). All hexes APPROXIMATE.

- **Palette:** white/light main menu background (2K19's distinctive
  bright menu — "a nice white background… easy on the eyes" per
  GamerTemple) with dark text and red 2K accents; in-ring HUD dark with
  red/yellow Payback circles. Approximate: menu bg `#f2f2f4`, ink
  `#14141f`, 2K red `#e31837` (shared lineage with 2K26), Payback yellow
  `#f5c518`, Payback red `#e31837`.
- **Font style:** same Yuke's/Visual Concepts lineage as 2K26
  (condensed bold uppercase headers); no 2K19 font files in hand.
- **Menu layout:** top tab bar — WWE, 2K CENTRAL, MyPLAYER, UNIVERSE,
  CREATIONS, COMMUNITY CREATIONS, ONLINE, MY WWE, OPTIONS — with a large
  randomizing wrestler render + particle effect per tab; PLAY section
  lists match types down the left (ONE ON ONE, TWO ON TWO, TRIPLE
  THREAT, FATAL 4-WAY…). Modes: Showcase (Daniel Bryan), MyCareer,
  2K Towers, Universe, Road to Glory. In-game currency display
  (CODEX/VC) top-right.
- **HUD layout:** 2K-era two-meter HUD (momentum + finisher stocks)
  plus **Payback circles** — two small circles on the HUD, one yellow,
  one red, that fill as you take damage and unlock comeback moves
  (instant recovery, possum pin, extra finisher, auto-reverse). Reversal
  meters (small orange→yellow bars) under the HUD.
- **Settings/options structure:** Options > Gameplay > **Game Balancing**
  (full AI/gameplay sliders incl. CPU reversal frequency), reversal
  limitations toggle (on/off), control types, audio, graphics. MyCareer
  skill tree (sphere-grid style: main tree + sub-style tree +
  Overcharge tree).
- **Accessibility:** subtitles (standard 2K option); nothing
  2K19-specific documented — none claimed.
- **Build status:** theme can be *specified* from the above, but no
  real 2K19 UI asset backs any element — every hex/layout claim needs a
  screenshot check or the UI PAC pull before build.

---

## 3. Def Jam — Vendetta (2003) + Fight for NY (2004)

AKI Corporation engine lineage (Gen 2 — "streamlined No Mercy engine").
FFNY is the deep one; Vendetta is thin.

### 3.1 What's in hand

**Fight for NY — data model + config, NO UI pixels (FILE-VERIFIED):**
- Staged: `~/workspace/wrestling-full-pull/other-games/def-jam/`
  (501 files, 8.4 MB) — all docs/tools/XMLs/DATs, 306 `.orl` bone tracks,
  143 `.mnl` headers, 1 fighter sample, INDEX CSVs. Full detail:
  `~/workspace/wrestling-full-pull/other-games/INVENTORY.md` §3.
- `surgical/xml/` (FILE-VERIFIED, read): `FIGHTER.XML` (142 fighters →
  78 models, 5 styles), `VENUE.XML` (48 venues), `COMBS.XML` (combo
  chains as skill-ID sequences — contains `HUD_2HIT` / `HUD_3HIT` combo
  names, the only HUD strings in the XMLs), `ENTITY.XML`,
  `GAMEDATA.XML` (character stats), `GCONFIG.XML` (global config),
  `AKI_CFG.XML`, `CHARS.XML`, `TAUNT.XML`, `SYSTEM.CNF`.
- `GCONFIG.XML` (FILE-VERIFIED) holds **real audio-options data**:
  `Music_Vol` 45, `Master_Vol` 32767, `FESFX_Vol` 20000, plus ~40
  per-channel volumes (`CrowdCheer_Vol`, `BlazinSFX_Vol`,
  `BodyCollide_Vol`, `FallConcrete_Vol`, `FeetWood_Vol`, …), `audio` 1,
  `MCAutoload`/`MCAutosave` 1, `buildtype` 1 (Main FE). This is the
  volume model a Def Jam options screen maps onto.
- `surgical/motion/MAIN_ALL.DAT` (283 KB — WAZA move DB, 676 named
  moves), `ANIMTAGS.DAT` (1,919 animation tags), `CAMERA.XML`.
- Recomp research (FILE-VERIFIED):
  `~/workspace/expanded-moves-pull/sources/defjam/ffny-recomp-vyanhursky/`
  (28 files, ~444 KB — full animation-format docs, MIT) and
  `vendetta-recomp-jcsix694/` (7 files — README/CHANGELOG/LICENSE/tools/
  mod.json, GPL-3.0). **Animation format only — no UI docs in either.**

**What exists but was never extracted:**
- The FFNY ISO root has **`SCREENS/` and `FONTS/` dirs**
  (API-VERIFIED — `mhvnsnt/game-reverse-engineering/teardown/def-jam-fight-for-ny/INVENTORY.md`,
  attributed to the WH teardown's disc layout). No file from either dir
  was ever pulled — the WH surgical extraction (2026-10-13, ~450 MB via
  HTTP Range) took XMLs, motion, models and audio only.
- **The full ISO is already in-repo:** GRE release
  `def-jam-ffny-20261107` — `Def Jam - Fight for NY (USA).zip`,
  2,267,857,941 bytes, sha256
  `776e9737c1d85c78d1ab38a35e250726fe3cc251d58c18d99bb5656c222a6b16`
  (source: archive.org `def-jam-fight-for-ny-usa`). Two wire-up
  re-download attempts (2026-11-08) died on this VM's disk-quota wall
  mid-write (1.76 GB / 1.44 GB of 2.27 GB) — the fetcher is resumable
  and the release is canonical. **This is the shortest UI pull path in
  the whole inventory:** finish the fetch → unzip → `SCREENS/` +
  `FONTS/` are right there. Extractors already in hand: WH `tools/`
  (`bigf_extract.py`, `eabig_extract.py`, `iso_tree.py`, `assemble.py`)
  — FILE-VERIFIED in the staged `def-jam/tools/` dir.
- Vendetta: no ISO in any repo; the jcsix694 recomp (GPL-3.0, v0.6.2)
  documents the game but its clone failed on disk quota — full repo
  available on the Oracle VM later. No Vendetta UI files anywhere.

### 3.2 Def Jam theme spec (mixed: config FILE-VERIFIED, look FROM-MEMORY/WEB)

Sources: Wikipedia (FFNY gameplay), GameSpot updated hands-on,
GameFAQs Rice_Boi_510 FAQ (meters section), sorceress.games guide
(see Appendix). Hexes APPROXIMATE except where noted.

- **Palette:** hip-hop street — black base, Def Jam red, gold chains.
  Approximate: bg `#0a0a0a`, panels `#161616`, Def Jam red `#d31145`
  (brand red, approximate), gold `#d4af37`, health light green
  `#7ed957` / dark green `#1e5c2e` (two-bar system, see HUD),
  Blazin' fire orange `#ff6b00` → `#ffb300`, danger red `#e0182a`.
- **Font style:** bold condensed street/graffiti-adjacent display type
  for headers (Def Jam logo style), clean sans for stats. No font files
  in hand — `FONTS/` on the ISO is the pull.
- **Menu layout:** story-mode hub flow — main menu → Story (create your
  fighter, then gym / shops / fights), Exhibition, Multiplayer (up to
  4 players). Shops as menu destinations: Stapleton Athletics (Blazin'
  moves), clothing stores (Reebok, Phat Farm, Air Jordan, Sean John),
  barber, tattoo, Jacob Arabo jewelry. Create-a-fighter: clothes /
  tattoos / jewelry set **Charisma** (drives momentum gain — the more
  expensive the gear, the faster the meter fills); gym (Henry Rollins)
  spends development points on stats, Blazin' moves, +2 extra styles.
  Created fighter learns every Blazin' move but equips max 4.
- **HUD layout:** top-corner health bars — **two-layer health**: opaque
  light-green consciousness bar over semi-transparent dark-green
  physical-wellness bar; consciousness drains faster and recovers up to
  current wellness; bar turns **red** at very low consciousness (KO
  danger). **Momentum bar** directly under the health bar; fills from
  landing moves / counters / taunts (rate = Charisma stat); when full
  it **blinks rapidly + plays a sound**; flick right stick to enter
  Blazin' mode — **whole screen takes a fiery orange tint** for 20–30 s;
  grapple + right-stick direction fires one of 4 equipped Blazin' moves;
  just before the finish the action pauses, screen takes a **green
  hue**, camera swings to the best view. Win by KO or submission only
  (submit = deplete one body part's health in a hold). 5 style icons
  (Streetfighting / Kickboxing / Martial Arts / Wrestling /
  Submissions); crowd double-team prompts in bar/club venues.
- **Settings/options structure:** audio volumes per GCONFIG.XML
  (Music/Master/FE SFX/Ambience/Crowd/Blazin SFX/Body/Foley channels —
  the real channel list is in the file); memory-card autoload/autosave;
  controls (Square kick, Triangle punch, X grapple, L1 strong modifier,
  R1 block/counter + Blazin' activate, O run, R2/L2 target switch).
  Difficulty/options menu structure not documented in-hand — needs the
  SCREENS pull or the manual.
- **Accessibility:** none documented for either game — none claimed.
- **Build status:** the HUD + options *data* is real (GCONFIG vols,
  two-bar health + momentum rules from docs); the *look* (screens,
  fonts, menu art) needs the SCREENS//FONTS pull from the GRE release
  ISO. Vendetta theme = FFNY theme minus the style system (Vendetta is
  wrestling-only, 44 fighters, 82 Blazin' moves) — no separate pull
  justified until FFNY lands.

---

## 4. Urban Reign (Namco, PS2, 2005)

The deepest teardown in the program (~95% complete) — but the UI story
is docs-rich and pixel-poor. Read the caveat in §4.2 before ranking it.

### 4.1 What's in hand

- **UI-SYSTEM.md (FILE-VERIFIED):**
  `~/workspace/wrestling-full-pull/other-games/urban-reign/docs/UI-SYSTEM.md`
  — full UI inventory: 54 screen layouts (`ui/screens/`, ~19 MB, VGS),
  18 menu data files (`ui/menus/`, ~2 MB, VGS/DCM/VMD), 4 menu PPKs
  (`select.ppk`, `main.ppk`, `main_in.ppk`, `mainx.ppk`), 256 mission
  definitions, 100 mission PPKs, 35 cutscene PPKs.
- **VGS format documented (FILE-VERIFIED, same doc):** Namco UI texture
  atlas — header magic `03 08`, type `04 00`, grid width/height in
  tiles, then offset/size table + tile data. Named screens:
  `title.vgs` 5×5 grid (303 KB), `charaprofile.v` 10×10 (483 KB),
  `face.vgs` 4×4 (115 KB), `menu.vgs` 1×11 (309 KB, vertical 11-item
  menu), `modesel.vgs`, `option.vgs`, `win_icon.vgs`,
  `cong00`–`cong12.vgs` + `congCommon.vgs` (victory),
  `end_challenge_*`, `end_free_mode.*`, `end_single_mod*`,
  `unlockMoveSS` / `unlockOtherSS` (unlock notifications),
  `mc_stage00`–`mc_stage06.vgs` (mission stage art), `memcard.vgs`,
  `common.vgs`, `namco.vgs`, `cri.vgs`, `title_US.vgs`,
  `title_wide.vgs`. DCM layout tables: `dcm_pause.dcm` (17 KB, pause
  menu — table of increasing 16-bit offsets, likely widget positions),
  `dc_info.dcm`, `dc_mess.dcm`, `dcm_progress.dcm`.
- **Raw UI files in-repo (API-VERIFIED):**
  `mhvnsnt/western-heart/teardown/urban-reign/ui/` — README +
  `character-select/`, `menus/`, `screens/`, `title-screens/` dirs;
  per the README: `title_US.vgs` (304 KB), `menu.vgs` (310 KB),
  `face.vgs` (116 KB), `select.ppk` (108 KB), range-fetched from GitHub
  Release `urban-reign-iso-v1` (DVD000.AFS offsets recorded).
  `vgs/decoded/` holds **38 decoded PNGs** (API-VERIFIED listing):
  title/title_US/title_wide, modesel, multi_mode, free_mode, option,
  menu, tutorial, memcard, cong00–12, mc_stage00–06, face, common,
  win_icon, screenShot, load, effect0617, 8h, namco_wide.
- **VGS-FORMAT.md + PPK-FORMAT.md + tools (FILE-VERIFIED, staged):**
  `urban-reign/docs/VGS-FORMAT.md`, `PPK-FORMAT.md`, `tools/`
  (11 tools incl. `ppk_probe.py`, `ur_decode.py`, `ur_gyu.py`).
  `afs-map/dvd000_afs_map.json` — all 2,431 DVD000 entries with offsets.
- **Game-side context (FILE-VERIFIED, expanded-moves INVENTORY §1):**
  combat = Circle strike (3-press string, third hit juggles), Triangle
  grapple, Square timed dodge/deflect (no block), R1 target lock, X
  run/wall run-up; **SPA meter**: Circle+Triangle (neutral = knockback,
  Up = big charged attack, Left/Right = multi-hit combo, Down = status
  buff); double-team attacks; 30+ weapons; body-region damage.

### 4.2 Caveat — the "decoded" PNGs are NOT usable screens (FILE-VERIFIED)

I downloaded `data_kageTest_vgs_title_US.png` (101,541 B) from the
public western-heart repo and viewed it: it is a **320×460 8-bit
grayscale image of garbled tile noise** — no legible title art, no
layout, no color. The other decoded PNGs are the same shape (320 px
wide, grayscale, L mode — verified for modesel 320×646 and option
320×1002). This matches the inventory's own note: "VGS tile payload —
undecodable (layout reference only)". **Do not present the 38 PNGs as
Urban Reign UI art — they are tile-dump references, not screens.** The
VGS tile texture payload (proprietary Namco encoding, no TIM2/PNG
signatures) is still open RE. A real UR theme therefore builds from
UI-SYSTEM.md's screen list + grid dimensions + the DCM/PPK layout data
+ web/screenshot references — not from sampled pixels.

### 4.3 Urban Reign theme spec (docs FILE-VERIFIED, look FROM-MEMORY/WEB)

- **Palette:** gritty night-city street — asphalt black, concrete grey,
  hazard orange, neon signage. Approximate (NOT sampled — no color art
  in hand): bg `#0c0c0e`, panels `#1a1a1e`, concrete `#6b6b70`, hazard
  orange `#ff5a00`, steel blue-grey `#7a8a99`, health green `#7ed957`,
  SPA meter amber `#ffb300`, text `#e8e8e8`. **Sample from real
  screenshots before build.**
- **Font style:** bold condensed industrial/stencil-adjacent display
  type (UR's title treatment), monospace-ish data readouts for mission
  text. No font files in hand.
- **Menu layout:** vertical 11-item main menu (`menu.vgs` 1×11 grid);
  mode select (`modesel.vgs`): Single (Story/Missions), Free Mode,
  Challenge, Practice, Tutorial, Multi; character select via
  `select.ppk` + `face.vgs` portrait grid (72 fighters); options
  (`option.vgs`); mission select with stage art (`mc_stage00`–06);
  victory/congratulations screens (`cong00`–12); unlock notifications
  (`unlockMoveSS`/`unlockOtherSS`); memory-card screen.
- **HUD layout:** health bars top (per fighter), SPA meter, target-lock
  indicator (R1), weapon indicator, enemy count in crowd fights,
  mission objective text. Body-region damage display (per the combat
  system). FROM-MEMORY/WEB: UR's HUD is minimal — bars + lock-on
  diamond, no big text.
- **Settings/options structure:** `option.vgs` exists but its contents
  are not decoded — structure unknown from in-hand material. Standard
  PS2-era options (difficulty, controls, sound, screen) assumed;
  verify from a screenshot or the manual before specifying.
- **Accessibility:** none documented — none claimed.
- **Build status:** the most *documented* non-Tekken UI (screen list,
  grid dims, pause layout offsets, menu containers) but zero usable
  pixels. Buildable as a docs-driven theme; the VGS decode is the open
  RE job that would unlock real art. The full ISO is on GitHub Release
  `urban-reign-iso-v1` (8×500 MB parts, 4.14 GB) if a fresh extraction
  is ever needed.

---

## 5. Tekken — 3 (1997) / 5 (2005) / 7 (2017) / 8 (2024, note)

### 5.1 Tekken 7 — the richest UI haul in the inventory

**In hand (API-VERIFIED unless noted):**
- **Flash UI textures** — `mhvnsnt/game-reverse-engineering/teardown/tekken7-steam/pakchunk0/textures/UI_common/flash/`,
  7 dirs: `SW_UI_CharacterSelect`, `SW_UI_HUD_Gauge`, `SW_UI_MainMenu`,
  `SW_UI_Makuai`, `SW_UI_Result_Lightning`, `SW_UI_Result_RankPromotion`,
  `SW_UI_StageSelect`. Per the GRE README (API-VERIFIED content):
  **622 textures** total from pakchunk0, "character textures plus the UI
  flash textures for CharacterSelect, StageSelect, HUD_Gauge, Makuai,
  Title, MainMenu and Result". Sampled listings: CharacterSelect holds
  `Rep_CS_CH_PANEL_00..09.png` (96×148 roster cards),
  `SlotRed_OnGradient.png` / `SlotBlue_OnGradient.png` (208×336),
  `PanelRed_Full_Base.png` / `PanelBlue_Full_Base.png` (108×292),
  `Hatena_Red.png` / `Hatena_Blue.png` (68×68 random "?"),
  `HistoryNumber_*` digits, `FlashLight.png`, `FrontPanel.png`;
  HUD_Gauge holds `Rep_HUD_GAU_LIFE_BACK_NORMAL_L/R.png`,
  `Rep_HUD_GAU_LIFE_FRAME_RAGE_L/R.png`, `RNDCounter_on/off.png`.
  Source: owner's Steam app 389730, DepotDownloader + repak + UModel
  (UE4 pak V3, AES key public via TekkenMods; convert script
  `tools/extract/t7/convert.py` turns UI TGAs into PNGs).
- **80 SW_UI layout files** — `teardown/tekken7-steam/tkdata/list/SW_UI_*.bin`
  (API-VERIFIED full listing, 80 files of 209 in `list/`): the complete
  screen set — `SW_UI_Title`, `SW_UI_MainMenu`, `SW_UI_Option`,
  `SW_UI_Option_Windows`, `SW_UI_HUD`, `SW_UI_HUD_Gauge`,
  `SW_UI_HUD_Assist`, `SW_UI_HUD_ControlGuide`,
  `SW_UI_CharacterSelect`, `SW_UI_CharacterSelect_Simple`,
  `SW_UI_StageSelect`, `SW_UI_StageSelect_Blue`,
  `SW_UI_CharacterCustomize`, `SW_UI_PlayerCustomize`,
  `SW_UI_PauseMenu`, `SW_UI_PauseMenu_Replay`, `SW_UI_PauseMenu_VR`,
  `SW_UI_Result`, `SW_UI_Result_RankGauge`, `SW_UI_Practice`,
  `SW_UI_Practice_CommandList`, `SW_UI_Practice_Frames`,
  `SW_UI_Practice_Counterattack`, `SW_UI_JukeBox`,
  `SW_UI_ControllerSetup`, `SW_UI_ButtonMapping`,
  `SW_UI_ButtonHelp*`, `SW_UI_LeaderBoard`,
  `SW_UI_Leaderboard_Stats`, `SW_UI_StoryMode`,
  `SW_UI_StoryMode_Episode`, `SW_UI_StoryMode_Option`,
  `SW_UI_Gallery`, `SW_UI_ChatWindow`, `SW_UI_Dialog*` (9 variants),
  `SW_UI_Makuai*` (6), `SW_UI_OnlineTournament_*` (8),
  `SW_UI_PlayerMatch_*`, `SW_UI_RankMatch_*`, `SW_UI_Bowling_HUD`,
  `SW_UI_Bowling_Result`, `SW_UI_AttackData`, `SW_UI_BattleLog`,
  `SW_UI_Profile`, `SW_UI_PlayerInformation`, `SW_UI_PlayingStats`,
  `SW_UI_PlaySideSelect`, `SW_UI_InformationBar`,
  `SW_UI_Information_Blink`, `SW_UI_LoadingIcon`, `SW_UI_ChapterTitle`,
  `SW_UI_OpeningMovie`, `SW_UI_PictureStory`, `SW_UI_RevengeMessage`,
  `SW_UI_Online_SetOption`, `SW_UI_Online_PlayerList`. Plus
  `tkdata/dictionary/` (text tables) and `tkdata/list/` character /
  character_panel_list (select-screen layout) / customization tables.
  **Caveat:** the `.bin` layout semantics are NOT decoded — file names
  + sizes are in hand, field meanings are not. The textures + the
  layout doc below carry the theme; the bins are the follow-up decode.
- **Measured layout doc (API-VERIFIED content):**
  `mhvnsnt/western-heart/teardown/tekken7-steam-ui/T7-UI-LAYOUT.md`
  (1,830 B) — sizes, colours and layout rules measured from the
  extraction (no Namco pixels in the public repo): roster card aspect
  96:148, portrait bust, number bottom-right; P1 cursor red `#e0182a`
  double frame, gradient up from bottom; P2 blue `#1a8cff`; side panels
  P1 red left / P2 blue right; stage info panel navy→black gradient,
  red 1px rim, notched corner; win screen vertical blue-white bolt
  behind huge italic WIN; main menu dark glass vertical list, soft blue
  core. **Panel gradient sampled from InfoRed_Base: `#1b2740` (top) →
  `#0d1322` (55%) → `#04060a`.**
- **CSS skin already implemented (API-VERIFIED):** WH `game/t7-skin.css`
  (5,828 B) reproduces the T7 rules in CSS for the public build;
  `game/menu-t7.css`, `game/select-t7.css` likewise. Private builds load
  the real files via `game/js/t7-ui-private.js` (`__WH_PRIVATE_ASSETS`).
  **This is the template for how every theme in this inventory should
  ship: measured rules → CSS, real pixels optional/private.**

**Tekken 7 theme spec (colors/sizes FILE/API-VERIFIED from T7-UI-LAYOUT.md):**
- **Palette:** P1 red `#e0182a`, P2 blue `#1a8cff`; panel gradient
  `#1b2740` → `#0d1322` → `#04060a`; dark glass menu with soft blue
  core; white text; win-screen blue-white lightning. Rage state: red
  frame (`Rep_HUD_GAU_LIFE_FRAME_RAGE_*`).
- **Font style:** heavy italic condensed uppercase for headers/WIN;
  clean sans for data. (From the layout doc's "huge italic WIN" +
  measured textures; no font files named in the extraction.)
- **Menu layout:** main menu = dark glass vertical list column
  (572×1080 `Base_OnlineMenu.png`); character select = roster card grid
  (96×148 cards, portrait bust, number bottom-right), P1 red left /
  P2 blue right side panels (108×292), cursor = 208×336 double-frame
  gradient slot; stage select = info panel (420×656) + selected stage
  panel (1180×696) with red rim + glow, notched corner; result = win
  screen with vertical bolt.
- **HUD layout:** top health bars (L/R mirrored life backs +
  frames), round counters (`RNDCounter_on/off`), timer centre, Rage
  frame swap at low health, control guide + assist overlays
  (`SW_UI_HUD_ControlGuide`, `SW_UI_HUD_Assist`), attack data /
  battle log panels. (FROM-MEMORY/WEB for the in-match arrangement:
  angled bars, red/blue sides, central timer — the texture names
  confirm the components, not the positions.)
- **Settings/options structure:** `SW_UI_Option` + `SW_UI_Option_Windows`
  + `SW_UI_ControllerSetup` + `SW_UI_ButtonMapping` exist as layout
  files; contents not decoded. T7's known options (FROM-MEMORY/WEB):
  Game Options (difficulty, round count, timer), Controller Setup,
  Button Mapping, Sound, Display/Graphics (PC), Jukebox. Decode the
  bins to specify exactly.
- **Accessibility:** T7 has no colorblind mode documented in-hand;
  button-help overlays (`SW_UI_ButtonHelp*`) and control guide are the
  assistive surfaces. None claimed beyond that.
- **Build status:** ✅ most buildable non-2K26 theme. Textures +
  measured rules + working CSS skin in hand. Missing: SW_UI .bin field
  decode (nice-to-have, not blocking — the textures + doc carry the
  theme).

### 5.2 Tekken 5 — 7 pixels + a full ISO pull waiting

**In hand (API-VERIFIED):**
- `mhvnsnt/western-heart/teardown/tekken5/ui/UI-EXTRACTION-STATUS.md`
  (1,528 B, content read): ISO `SLUS_210.59.Tekken 5.ISO`, 4,039,974,912
  bytes, USA SLUS-21059, Internet Archive `slus-210.59.-tekken-5`
  (md5 `5bce17ccabacea46d621d195c4600ebb`); 16-segment parallel fetch
  via `~/workspace/tekken5-extract/dl_segments.sh` was running
  2026-10-23 ~20:06 UTC (sibling lane). Releases `tekken5-ps2-v1` /
  `tekken5-ps2-extract-v1`. **Current status of that download is NOT
  established in this run — verify before assuming the ISO is on disk.**
- **6 TIM2-extracted PNGs + `title-bg.png` in WH `game/assets/ui/`**
  (landed via PR #811, 2026-10-23) — proof the TIM2→PNG path works for
  T5 menu art. Filenames per the doc: `tim_0947_off_001E6950.p000.png`
  etc.
- T5 menu art = **TIM2 textures** inside the game data files;
  `~/workspace/tekken5-extract/t5_survey.py` fingerprints TIM2/VAGp/
  PSS/ELF. Pull list (from the doc): title/menu background art,
  character-select portraits (32 fighters), versus screen art, HUD
  elements, font glyphs (TIM2), navigation sounds (VAGp/PS-ADPCM).
  "T5's menus are the closest pre-T7 Tekken feel reference and the
  Devil Within mode's UI lives here too."
- Devil Within data (API-VERIFIED listing of `teardown/tekken5/`):
  `DEVIL-WITHIN-DATA.md`, `DW-DECODE-LOG.md` (68,940 B), `DW-STORY-SCRIPT.md`,
  `ROMD-FORMAT.md`, motion banks — gameplay data, not UI, but the DW
  mode's UI lives in the same ISO pull.

**Tekken 5 theme spec (FROM-MEMORY/WEB — only 7 pixels in hand):**
- **Palette:** T5's look is dark metallic with red accents (the T5
  logo/title treatment is silver/red on black). Approximate: bg
  `#0a0a0c`, steel `#8a8f98`, T5 red `#c8102e`, gold trim `#c9a227`,
  text `#e8e8e8`. **Sample from the 7 in-hand PNGs + real screenshots
  before build — no hex here is measured.**
- **Font style:** heavy beveled metallic display type (T5 logo style);
  font glyphs are TIM2 textures in the pull list.
- **Menu layout:** PS2-era Tekken: title → main menu (Story Battle,
  Arcade, VS, Time Attack, Survival, Practice, Customize, Theater,
  Options); character select = portrait grid (32 fighters); versus
  screen with fighter portraits + stage; Devil Within has its own
  action-adventure HUD (health, stage map). All FROM-MEMORY/WEB.
- **HUD layout:** classic Tekken top health bars + round pips + timer;
  Devil Within: health bar + enemy indicators. FROM-MEMORY/WEB.
- **Settings/options:** standard PS2 Tekken options (difficulty,
  rounds, timer, controls, sound, vibration). FROM-MEMORY/WEB.
- **Accessibility:** none documented — none claimed.
- **Build status:** ⚠️ partial — 7 pixels + a documented pull path.
  The theme spec above is a scaffold; the ISO pull (if the Oct 23
  download finished) + `t5_survey.py` + TIM2 extraction would make it
  real. Check `~/workspace/tekken5-extract/` state first.

### 5.3 Tekken 3 — small TIM set, owner-law caveat

**In hand (API-VERIFIED):**
- `mhvnsnt/western-heart/teardown/tekken3/ui/` — README + 4 dirs:
  `title-screens/`, `character-art/`, `fonts-text/`, `menus/`.
  Sampled contents: `menus/` 6 TIM PNGs (+ .tim sources),
  `fonts-text/` 3 TIM PNGs (+ .tim), `character-art/` 1 PNG
  (`tim_8550_off_023B387C.p000.png`, 38,550 B),
  `title-screens/` 1 PNG (`tim_8549_off_023A4D04.p000.png`, 35,679 B).
  Extracted from TEKKEN3.BNS TIM textures via
  `tools/local/tim_extract.py`; full inventory `tim-inventory.json`
  (10,022,608 B — **8,556 textures**).
- **Owner law (FILE-VERIFIED, other-games INVENTORY §10): "T3 is
  last-resort fallback."** A T3 theme is buildable but deprioritised by
  standing owner direction — do not lead with it.

**Tekken 3 theme spec (FROM-MEMORY/WEB — 11 pixels in hand):**
- **Palette:** PS1-era Tekken: dark backgrounds, red/orange arcade
  energy, chrome logo. Approximate: bg `#0a0a0a`, T3 red `#d21f2c`,
  orange `#ff6b00`, chrome `#c0c0c8`, text `#ffffff`. Sample from the
  in-hand TIM PNGs before build.
- **Font style:** chunky PS1 display type; font glyphs are among the
  extracted TIMs (`fonts-text/`).
- **Menu layout:** arcade-style: title → mode select (Arcade, VS,
  Team Battle, Time Attack, Survival, Practice, Theater, Options);
  character select = portrait strips; versus screen. FROM-MEMORY/WEB.
- **HUD layout:** PS1 Tekken health bars (angled, top), round pips,
  timer. FROM-MEMORY/WEB.
- **Settings/options:** PS1 standard (difficulty, rounds, timer,
  controls, sound). FROM-MEMORY/WEB.
- **Accessibility:** none documented — none claimed.
- **Build status:** ⚠️ partial — 11 pixels + the 8,556-texture
  inventory + a working TIM extractor. The pull path is proven; the
  owner-law caveat caps its priority.

### 5.4 Tekken 8 — character select only (API-VERIFIED)

- `mhvnsnt/western-heart/teardown/tekken8/ui/CHARACTER-SELECT.md`
  (1,831 B, content read) — full decode from owner reference captures
  (`refs/t8-select-ref-1..3.png`, supplied by the owner, 2026-10-23):
  full-bleed dark stage, red wash left (P1) / blue wash right (P2),
  cool light top centre; large 3D model per side in idle stance, faded
  portrait art behind; huge italic condensed uppercase name at outer
  edge, glow in player colour; facts chips **Fighting Style /
  Nationality / Height / Weight** (white value under each, "Unknown"
  for unset); compact centred grid of small square face cards, no
  names, ~12 per row; P1 cursor red `#ff2d55`, P2 blue `#2f9dff`;
  random = black card with white "?" (bottom row); hints bottom-left
  ("✕ Confirm ◯ Back ▢ Customized Slots"); countdown top centre, no
  screen title. Implemented in WH `game/select-t8.css` (API-VERIFIED
  listing). **Select screen only — no T8 menus, HUD, or options
  material exists.** A T8 theme = char-select skin only, today.

---

## 6. Yakuza 0 (2015)

### 6.1 What's in hand — battle/motion only, NO UI

- **GRE teardown (API-VERIFIED):**
  `mhvnsnt/game-reverse-engineering/teardown/yakuza-0/` — `PULL.md`,
  `SOURCE-SHA256.txt`, `UNPACKED-SHA256.txt` (1.8 MB),
  `UNPACKED-HACT-SHA256.txt` (1.4 MB), `fl.txt`, manifest, `raw/` +
  `unpacked/` dirs. Source: Steam app 638970, depot 638971, manifest
  1004322381902797484 (owner license), DepotDownloader `-filelist`.
  Pulled 2026-10-28.
- **Unpacked contents (API-VERIFIED listing of
  `unpacked/media/data/`): exactly 3 dirs — `battlepar/`, `hact/`,
  `motion_w64/`.** Per PULL.md: 10 PARs → 11,629 files (176 MB) +
  hact.par → 12,477 files (670 MB). Battle params, Heat-action
  trigger/condition tables (`hact.chp`, `hactpre.chh`), style movesets
  (GMT) for Kiryu + Majima, behaviour/action-set tables. **No UI dir,
  no menu/texture/font files, no HUD assets.** The unpacker exists:
  `tools/yakuza-par/par.py` (pure-Python PARC + SLLZ v1/v2 — ParTool
  failed on the box with a CoreCLR error, so this was written instead).
- **Yakuza-kiwami** (API-VERIFIED): exists in both GRE and WH teardowns;
  WH side is README-only (1 KB, per other-games INVENTORY §5/§8).
- **YAKUZA_TEARDOWN.md (API-VERIFIED content, WH):** 38 KB design
  analysis (style-switching, Heat Moves, trainers-as-tutorial) — no UI
  assets, no UI spec. Its only UI-relevant line: style-switching on the
  D-pad gives tactical depth "in 1 second of input — no pause menus, no
  skill trees in the moment."

### 6.2 What would need pulling

- UI PARs from Steam depot 638971 (owner license) on the Oracle VM:
  the Yakuza 0 data layout puts UI in `media/data/` PARs alongside the
  battle/motion ones already pulled (exact UI PAR filenames not
  established — the `fl.txt` filelist + manifest in the GRE dir are the
  starting point). Unpack with the existing `tools/yakuza-par/par.py`.
  Disk: the depot pull needs VM headroom (VM disk state is a standing
  blocker for all pulls — see §1.2 note).

### 6.3 Yakuza 0 theme spec (FROM-MEMORY/WEB — zero UI files in hand)

Sources: GameFAQs CyricZ walkthrough (Menus section), Yakuza Wiki
(Heat Actions), MobyGames, reviews (see Appendix). Hexes APPROXIMATE.

- **Palette:** 1988 Kamurocho neon — black streets, neon pink/cyan/
  gold signage. Approximate: bg `#0a0a10`, neon pink `#ff2e88`, neon
  cyan `#00e5ff`, gold `#ffb300`, Kiryu grey suit `#3a3a3f`, Majima
  snakeskin `#8a8f5a` (approximate). **Heat colors are documented per
  style (Yakuza Wiki):** Brawler/Thug heat **blue**, Beast/Slugger
  heat **yellow**, Rush/Breaker heat **pink**, Legend heat **white**
  (Kiryu) / **dark purple** (Majima). Approximate hexes: blue `#2f9dff`,
  yellow `#ffd400`, pink `#ff5da2`, white `#ffffff`, dark purple
  `#5b2a86`.
- **Font style:** bold condensed Japanese-urban display type with
  English sub-labels; neon-sign glow on headers. No font files in hand.
- **Menu layout:** title menu — New Game (difficulty select + "assign
  upgrades automatically?" option), Continue, 2-Player Vs. Minigames
  (Darts, Pool, Bowling, Disco), Settings. Pause menu — Equipment (up
  to 15 weapons/gear/accessories), Abilities (per-style upgrade grids,
  money-spent), Pager (10-digit messages), Business (Real Estate Royale
  / Cabaret Club Czar), Notebook/Help (Characters dramatis personae +
  Tips), Settings. In-world: phone/pager UI, minigame UIs, substory
  trackers.
- **HUD layout:** health bar top-left with **3-segment Heat gauge
  beneath it** (fills as you land attacks/grabs; color = current
  style, see palette); at least 1 bar needed for a Heat Action;
  higher Heat = speed/power aura + stat boost. Style indicator
  (D-pad switch, mid-combo with the Quick-Change Clothes CP item).
  **Minimap lower-left** (toggleable, optional rotation). Enemy
  health appears on lock/engage. Heat Action prompt appears
  contextually near the target.
- **Settings/options structure (FROM-MEMORY/WEB, GameFAQs Menus):**
  Difficulty (in-game only, not from main menu), Display Tips (levels
  of intrusiveness), Camera Control (Vertical / Horizontal /
  First-Person, Normal/Inverted), Minimap Display (on/off), Minimap
  Rotation (on/off), Subtitles (on/off), Summaries (on by default —
  cutscene recap on character switch), Display Language (Director's
  Cut only).
- **Accessibility (FROM-MEMORY/WEB):** subtitles toggle, minimap
  toggle, tip-display levels, difficulty switchable mid-game
  (including temporarily on spikes). No colorblind mode documented.
- **Build status:** spec is well-documented from public sources but
  zero UI files back it. The pull path is clear (depot + par.py) and
  the unpacker already exists — this is a clean "next pull" after
  Def Jam.

---

## 7. TNA iMPACT! (Midway, 2008)

### 7.1 What's in hand — NOTHING

- **Verified absent:** no `tna` / `impact` dir in `mhvnsnt/western-heart/teardown/`
  (API-VERIFIED full listing) or `mhvnsnt/game-reverse-engineering/teardown/`
  (API-VERIFIED full listing). No files in `~/workspace/expanded-moves-pull/`,
  `~/workspace/wrestling-full-pull/`, or `~/workspace/godwithin-sources/`.
  No TNA material anywhere in the program's repos or workspace.
- **Public doc available (not pulled):** the PS2 instruction booklet on
  archive.org — `TNA_Impact_USA_text.pdf` (see Appendix). The manual's
  table of contents covers Getting Started, controls, TNA Superstars,
  Pre-Match Setup, modes, TNA Entertainment, options. Worth pulling as
  the spec source if a TNA theme is ever built.

### 7.2 TNA theme spec (FROM-MEMORY/WEB — no files at all)

Sources: IGN review (via smacktalks.org), CheatCC Xbox 360 review,
2008 preview blog, MobyGames (see Appendix). Hexes APPROXIMATE.

- **Palette:** TNA brand — black, red, silver/chrome, six-sided-ring
  hexagon motifs. Approximate: bg `#0a0a0a`, TNA red `#d31145`,
  silver `#c0c0c8`, iMPACT yellow `#ffd400`, stun red `#e0182a`,
  body-damage green→red `#7ed957` → `#e0182a`.
- **Font style:** bold industrial sans, hexagon-framed headers. No
  font files in hand.
- **Menu layout:** main menu → Exhibition (1v1, Tag, Free For All
  4-way, Submission, Falls Count Anywhere, Handicap, Ultimate X,
  Ultimate X Free For All), Story Mode (as Suicide — create your
  fighter at the start), Online, Create-a-Player (360/PS3 only; PS2/
  Wii lack CAW + online), Options. 7–8 arenas (iMPACT! Zone Orlando,
  armory, outdoor ring in Mexico), 25 wrestlers.
- **HUD layout (well-documented, IGN + CheatCC agree on structure):**
  **three-part HUD per wrestler** — (1) **body silhouette** showing
  limb damage, parts change **green → red** as damage lands (head /
  midsection / legs); (2) **iMPACT! meter above the name**, fills
  **yellow** as you land moves — when full, strong grapple executes
  your one finisher (or press both sticks for iMPACT! Mode); (3)
  **stun meter behind the name**, fills as you take damage. ⚠️
  **Conflict:** IGN says the stun meter fills **red**; the 2008
  preview blog says it fills **blue** and the wrestler is stunned
  until the blue line dissipates. **Do not pick one — verify against
  a screenshot before building.** Submission = button-sequence
  prompts pop up below each HUD; reversal = shoulder-button prompt
  appears under your HUD; pin kickout = rock-the-stick meter;
  Ultimate X = small sweet-spot meter (arrow sweeps back and forth,
  tap in the zone to unhook the X).
- **Settings/options structure:** not documented in the sources read —
  standard Midway-era options assumed; the manual PDF is the
  verification source. Create-a-player limits (CheatCC): skin tone,
  hairstyles, clothing, masks, tattoos, wrestler type; **no move
  customization**; same height/weight locked; max 5 created characters.
- **Accessibility:** none documented — none claimed.
- **Build status:** ❌ web-only spec. Needs a whole-game pull (PS2/
  PS3/360) with no existing teardown, no tools, no repo presence.
  Lowest build priority in this inventory; the HUD's three-part
  structure is the one distinctive, well-sourced element worth keeping.

---

## 8. Backyard Wrestling 1 + 2 (Paradox / Eidos, 2003–2004)

### 8.1 What's in hand — move DATA only, NO UI

- **FILE-VERIFIED:** `~/workspace/expanded-moves-pull/sources/backyard-wrestling/faqs/` —
  `byw1-faq-dragonlord893.txt` (26 KB, via Wayback) and
  `byw2-strategy-guide-mysticweirdo.txt` (147 KB, via Wayback; §4.8
  Moves). Move data + mode lists only. Full detail:
  `~/workspace/expanded-moves-pull/INVENTORY.md` §3.
- **ResHax scripts (NOT downloaded, login-gated):** GAMEDATA.WAD
  unpacker (QuickBMS, PS2 + Xbox), texture extractor (BMS + Noesis,
  `.TEX`, all PS2 versions), static-mesh extractor (BYW1, `.MESH` →
  `.3ds`), skeletal-mesh extractor (Blender 2.49b Python). Direct curl
  returned sign-in pages / 403. **Flagged BROWSER-GATED in the
  expanded-moves inventory — needs a ResHax account; none was created.**
  The `.TEX` texture script is the UI-relevant one (menu textures live
  in GAMEDATA.WAD).
- **Models Resource:** nearly all BYW1+2 models (Henchman800,
  2022–2024) in .dae/.obj + textures — characters/CAW/weapons/maps,
  not UI.
- **Animation gap (FILE-VERIFIED, expanded-moves INVENTORY §3c):**
  animations live per-level in `.rtt` files; the debug-menu animation
  player is the fresh-work lead. Not UI, but it means a BYW pull is a
  full fresh-RE job, not a fetch.

### 8.2 Backyard Wrestling theme spec (FROM-MEMORY/WEB — no UI files)

Sources: BYW2 PS2 manual (ManualMachine), GameFAQs DragonLord893 FAQ,
GameSpot BYW1 review, NeoSeeker cheats (see Appendix). Hexes APPROXIMATE.

- **Palette:** hardcore backyard — grunge, spray-paint, blood.
  Approximate: bg `#111110`, grunge khaki `#6b6b4a`, blood red
  `#a41212`, spray orange `#ff5a00`, hazard yellow `#ffd400`, text
  `#e8e4d8`. Sample from real screenshots before build.
- **Font style:** ransom-note / spray-stencil display type, distressed
  textures. No font files in hand.
- **Menu layout (BYW2 manual TOC, FILE-VERIFIED via search result):**
  Main Menu → PLAY GAME → CAREER (up to 10 career slots) /
  EXHIBITION; CREATE/MODIFY WRESTLER (up to 5 CAW slots; Main CAW
  screen → NAME via virtual keyboard, BODY TYPE, outfit styles/colors,
  moves, tattoos, custom logo); MEDIA ROOM; GAME OPTIONS; cheats menu
  at options (unlocked by title-screen code: hold L1, X/Triangle/X/
  Triangle/Circle). BYW1: TALK SHOW MODE (story — 7 levels: Backyard
  Bedlam, Truckstop Turmoil, Meatlocker Mash, Club Beatdown, Shopping
  Spree, Mansion Mayhem, Talkshow Terror), Exhibition, bonus games
  (king-of-the-hill, tag), CAW.
- **HUD layout:** life meter (flashes **red** at low health — grapple
  + both strike buttons then performs the special move); **Turbo
  meter** (BYW2 manual §8 — exact behaviour not established from the
  sources read); L1+L2 cycles match music in-game. HUD detail is thin
  in every source — the manual's combat/turbo pages are the
  verification source.
- **Settings/options structure:** Game Options (manual p.12); BYW1
  difficulty settings incl. Normal / Hard / **"Porn Star"**. Controls:
  D-pad/stick move, R1 run, R2 Donkey Kick/Finisher, Square punch,
  X kick, Circle grapple, Triangle pick up weapon.
- **Accessibility:** none documented — none claimed.
- **Build status:** ❌ web-only spec, and a thin one. Needs: ResHax
  account → GAMEDATA.WAD scripts → owned ISO → `.TEX` extraction.
  The manual (ManualMachine BYW2) should be pulled first as the spec
  source — it is the cheapest verification step.

---

## 9. SmackDown vs Raw series (Yuke's / THQ, 2004–2011)

### 9.1 What's in hand — NOTHING

- **Verified absent:** no `smackdown` / `svr` / `raw` dir in
  `mhvnsnt/western-heart/teardown/` or
  `mhvnsnt/game-reverse-engineering/teardown/` (API-VERIFIED full
  listings). No files in any local workdir.
- **Closest in-hand analogues (lineage, not files):** 2K19/2K26 are
  the direct Yuke's descendants (same engine family, same menu/HUD
  DNA — the 2K26 catalog + Genesis 2K19 editor docs in §1–2 are the
  nearest real material); WM XIX / Day of Reckoning are the
  GameCube-branch cousins (see §11–12). An SvR theme built today is
  really a 2K19-theme variant with SvR-era menu structure — say so
  honestly.
- **Public doc available (not pulled):** SvR 2011 PS2 manual on
  archive.org — `WWE_SmackDown_vs._Raw_2011_USA_text.pdf` (see
  Appendix). TOC: Getting Started, Controls, The Game Screen,
  Superstar Selection, Main Menu, WWE Universe, Road to WrestleMania,
  match controls, Superstar Abilities. Worth pulling as the spec source.

### 9.2 SmackDown vs Raw theme spec (FROM-MEMORY/WEB — no files)

Sources: SvR 2011 manual TOC, GamerNode hands-on preview, GameFAQs
PSP review, Just Push Start review (see Appendix). Focused on SvR
2011 (the series peak / final entry); earlier entries differ in
details. Hexes APPROXIMATE.

- **Palette:** Raw red vs SmackDown blue split branding on dark.
  Approximate: bg `#0c0c12`, Raw red `#d31145`, SmackDown blue
  `#1a5cff`, silver `#c0c0c8`, gold `#f5c518`, text `#f5f5f7`.
- **Font style:** bold condensed WWE broadcast type (the SvR-era
  SmackDown/Raw logo treatments). No font files in hand.
- **Menu layout:** boot → **practice arena** (tutorial vs a standing
  opponent, skippable with Start — doubles as the loading screen);
  main menu → Play, Create, My WWE, Online, WWE Universe, Road to
  Wrestlemania. Play → match types 1v1 → Royal Rumble (80+ match
  modes incl. TLC, Elimination Chamber, Inferno, Championship
  Scramble, backstage brawls in GM office / parking lot / corridor /
  interview area / locker room), then match options incl. **weapons
  available under the ring**. Road to WrestleMania menus use a
  **phone-app layout** (receive updates, save, change settings).
  WWE Universe mode debuted here (2011). Menus praised as "very easy
  to navigate… picking an option instantly opens a host of further
  options" (Just Push Start).
- **HUD layout (GamerNode, verbatim substance):** "The HUD and
  controls are exactly the same as 2010. Each superstar's momentum
  will appear underneath them, with the **'S' popping up underneath
  for a special move and 'F' for a finishing move**. The rest remains
  clear so players can enjoy the action unhindered." — i.e. minimal
  floating momentum + S/F glyphs, no persistent bars. (Note: this
  "underneath the wrestler" floating HUD conflicts with Bannon's
  presentation standard if rendered as text — adapt to glyphs/bars.)
- **Settings/options structure:** Control Type A (default) / B
  (reverses directional buttons + left stick) in game options;
  standard THQ-era options (difficulty, audio, display). Full
  structure needs the manual.
- **Accessibility:** on-screen tutorial instructions in the practice
  arena (opt-in, ignorable); nothing else documented — none claimed.
- **Build status:** ❌ web-only spec. Needs a whole-game pull with no
  existing teardown. The honest build path is: 2K19 theme first (real
  files exist), SvR as a reskin of its menu structure + the S/F
  floating HUD idea.

---

## 10. WWE '13 (Yuke's / THQ, 2012)

### 10.1 What's in hand — NOTHING

- **Verified absent:** no `wwe13` / `wwe-13` dir in either teardown
  tree (API-VERIFIED full listings). No files in any local workdir.
- **Public docs available (not pulled):** PS3 online manual at
  thesmackdownhotel.com (`wwe13_ps3_onlineman.pdf`) and the Xbox 360
  manual text on archive.org (`WWE '13 (545108B4)_djvu.txt`).
  Manual TOC: Getting Started, Controller, Controls, **The Game
  Screen (p.15)**, Superstar Selection, Main Menu, WWE Universe,
  "Attitude Era", WWE Creations, OMG! Moments, Limb Target System,
  match controls. **The Game Screen section (p.15) is the HUD
  verification source — pull it before specifying the HUD.**

### 10.2 WWE '13 theme spec (FROM-MEMORY/WEB — no files)

Sources: WWE '13 manuals (TOC), Wikipedia, WrestleZone review
(see Appendix). Hexes APPROXIMATE.

- **Palette:** Attitude Era presentation — late-90s WWF TV graphics,
  scratch-logo era: black, red, silver, gritty. Approximate: bg
  `#0a0a0a`, Attitude red `#c8102e`, silver `#c0c0c8`, gold
  `#d4af37`, text `#f5f5f7`. The Attitude Era mode recreates
  period-accurate entrances, arenas and **television graphics**.
- **Font style:** Attitude Era WWF broadcast type (scratch-logo era
  treatments). No font files in hand.
- **Menu layout:** main menu → WWE Universe (Paul Heyman-assisted;
  created arenas usable on any show; six championships per show),
  **Attitude Era mode** (35 superstars, 60+ cutscenes, 20 video
  packages, 65 matches over a two-year season, **Monday Night War
  ratings chart** tracking progress, 100+ unlockables via recreated
  moments), WWE Creations (superstar / title / show / entrance —
  "loaded with options"), Play (incl. new King of the Ring, "I Quit",
  Special Referee match types), Online (test creations before
  downloading), Options. **OMG! Moments** (new — arena-breaking
  spots).
- **HUD layout:** Yuke's lineage — momentum + signature/finisher
  indicators as in SvR/2K (see §9.2); **limb target system** UI
  (manual p.19); Predator Technology 2.0 contextual animations.
  ⚠️ The exact '13 HUD arrangement is NOT established from the
  sources read — pull manual p.15 ("The Game Screen") before
  specifying. Do not copy the SvR HUD claim over without that check.
- **Settings/options structure:** Control Type A/B (as SvR);
  Universe customization options (show/match-type probabilities,
  championships); standard options. Full structure needs the manual.
- **Accessibility:** none documented — none claimed.
- **Build status:** ❌ web-only spec. Needs a whole-game pull (PS3/
  360/Wii) with no existing teardown. The Attitude Era mode's
  period-graphics + ratings-chart UI is its one distinctive element;
  everything else is SvR/2K lineage.

---

## 11. Day of Reckoning 1 + 2 (Yuke's / THQ, GameCube, 2004–2005)

### 11.1 What's in hand — NOTHING

- **Verified absent:** no `day-of-reckoning` / `reckoning` / `dor`
  dir in either teardown tree (API-VERIFIED full listings). No files
  in any local workdir.
- **Nearest in-hand analogue:** WrestleMania XIX (§12) — same Yuke's
  GameCube lineage, same engine family, and the WM XIX teardown tools
  (YANM decode, TPL texture decode, `.pac` containers) may partly
  apply to a DoR ISO. DoR2 succeeded WM XIX directly.

### 11.2 Day of Reckoning theme spec (FROM-MEMORY/WEB — no files)

Sources: GameSpot DoR2 hands-on + first look + review, Wikipedia
(DoR2), GameFAQs review (see Appendix). DoR2 is the fuller spec; DoR1
lacks stamina + the 4-choice submission system. Hexes APPROXIMATE.

- **Palette:** GameCube-era WWE — dark arena blues with red Raw /
  blue SmackDown accents. Approximate: bg `#0c0c14`, momentum yellow
  `#ffd400`, momentum red `#e0182a`, danger blue `#2f7fd0`, stamina
  green `#7ed957`, blood dark red `#8a0f0f`, text `#f5f5f7`.
- **Font style:** bold condensed WWE broadcast type (GameCube-era).
  No font files in hand.
- **Menu layout:** main menu → Exhibition, Story Mode (direct
  continuation of DoR1's story; branching choices: tag partner,
  match type at set points — "nothing that affects the story" per
  GameFAQs), Create-a-Wrestler (deep — 1–9 finishers per wrestler,
  one per opponent position), Options, match types incl. all major
  PPV/TV arenas (no Elimination Chamber). 45 wrestlers (DoR2).
- **HUD layout (well-documented):** **momentum meter** — starts
  **yellow**, goes **red** when on a roll (easier reversals, more
  damage), drops to **blue** when losing; at the bottom you enter a
  **"danger" state with 20 seconds to land a Momentum Shift**
  (steals the opponent's momentum, puts them in danger — **once per
  match**). **Three momentum containers** (DoR2): fill the first to
  use your finisher; bank the second/third for more trademark-move
  chances + better camera angles. **Stamina meter** (DoR2): drains
  on strenuous moves, regens on rest/inaction; empty = winded, doubled
  over, can't move for seconds; heavyweights lose more on high-flying
  moves, lightweights more on heavy grapples; bleeding (3 levels)
  slows stamina recovery. Standard health + **location-specific
  damage indicator**. **Submission mini-menu** (DoR2): on applying a
  submission, a 4-choice menu appears — **Submit** (more powerful
  hold) / **Drain** (drains opponent stamina) / **Rest Hold** (regain
  your stamina) / **Taunt** (raise your momentum) — chosen on the
  C-stick; the defender picks blind, then tug-of-war button-mashing
  to break. Assisted defense stances (L/R trigger) for beginners.
- **Settings/options structure:** not documented in the sources read
  — standard GameCube-era options assumed; verify from the manual.
- **Accessibility:** assisted defense controls (simplified
  counter/strike-defense stances) are the documented assistive
  feature — a genuine accessibility-adjacent design (beginner
  on-ramp). Nothing else documented.
- **Build status:** ❌ web-only spec, but the HUD (momentum colors +
  danger state + stamina + 4-choice submissions) is the
  best-documented HUD in the web-only group. Needs a GameCube ISO
  teardown; WM XIX tooling is the starting point.

---

## 12. WrestleMania XIX (Yuke's / THQ, GameCube, 2003)

### 12.1 What's in hand — deep NON-UI teardown, NO UI files

- **FILE-VERIFIED:** `~/workspace/wrestling-full-pull/xix/INVENTORY.md`
  — 1,856 files, ~68.5 MB across
  `mhvnsnt/western-heart/teardown/wmxix/` (1,568 files),
  `teardown/wwe-wrestlemania-xix/` (160 files),
  `mhvnsnt/wwe-wrestler-models/wmxix/` (128 files). Staged locally:
  `~/workspace/wrestling-full-pull/xix/` (1,244 files, 30 MB).
- **What it holds:** 170 YANM entrance/taunt/win clips (decoded to
  JSON); 111 wrestler slots, 77 with geometry (126 OBJs, 62,034
  verts); 70-bone skeleton (decoded); 40 arena point-cloud OBJs +
  **1,167 arena PNG textures** (TPL-decoded, 17.6 MB); CAW catalog
  (2,690 files catalogued, 1 mesh extracted); move DBs (WPRM 1,149
  named records, MPC index 870 IDs → 1,905 clips, 99 named specials
  via `menu.mpq` profile blocks + 177 EMotName pairs).
- **NO UI dir, NO menu/HUD files (API-VERIFIED):** the
  `teardown/wmxix/` listing is animations / arenas / caw-parts /
  textures / wrestlers / docs / tools — no `ui/`, `menu/`, `hud/`,
  or `screens/` dir. The `menu.mpq` file is known (profile blocks
  were read from it for the move survey) but its UI art was never
  extracted. The ISO is not on this VM (lives in another agent's
  local working copy, per the xix INVENTORY).
- **Not extracted:** steel cage + Hell in a Cell `.pac` packages, 35
  Revenge Mode `.pac` environment packages, 61 objects + 61 weapons
  + 51 placards (FST listing only), wrestler textures, gameplay move
  clips (1,905 in `//motion/move.mpc` — index only).

### 12.2 WrestleMania XIX theme spec (teardown FILE-VERIFIED, look FROM-MEMORY/WEB)

Sources: WorthPlaying review, GameFAQs review, Metacritic summary,
Prima eGuide (archive.org), Wikipedia (see Appendix). Hexes APPROXIMATE.

- **Palette:** Ruthless Aggression era — dark arena, red/blue brand
  split, AKI spirit-meter colors. Approximate: bg `#0c0c12`, spirit
  green `#2fae4e`, spirit red `#e0182a`, spirit blue `#2f7fd0`,
  special gold `#f5c518`, text `#f5f5f7`.
- **Font style:** bold condensed WWE broadcast type (2003 era). No
  font files in hand.
- **Menu layout:** main menu → Exhibition (arena + match-type +
  wrestler select; ~69 wrestlers), **Revenge Mode** (mission-based
  story: 5 stages, 25+ missions across backstage locations —
  construction site, barge, mall, parking lot; objectives: dispatch
  guards, destroy items, reach points; unlocks locations as
  exhibition minigames), **Create-a-Superstar** (deep: name, body
  sliders — eyes/nose/head/thighs/chest sizes — clothes, fighting
  stances, wrestler templates, custom shirt designs, **timed
  entrance pyros + camera views**, 100+ standing grapples to assign),
  **ShopZone** (spend revenge money on CAW attribute points, moves,
  extra attire, taunts, entrance pyros, wrestler templates),
  Tutorial, King of the Ring, Options. No conventional season mode.
- **HUD layout (well-documented, WorthPlaying + GameFAQs agree):**
  **AKI-style spirit bar** — starts **green**, shifts toward **red**
  as you dominate, turns **blue** when you're taking the beating;
  beneath it a **special meter** that fills to grant a special state
  (activate with A+B, then A+B in front of the opponent for the
  finisher) — **up to 3 special states banked**. Body damage
  locations + blood. Health bar described as "a glowing bar at the
  top of your name" (Metacritic user review). The spirit-meter color
  language is shared with No Mercy / the AKI line — a Bannon theme
  could reuse the AKI HUD work if any exists (check the No Mercy /
  VPW2 lanes before building this one from scratch).
- **Settings/options structure:** not documented in the sources read
  — standard GameCube-era options assumed; the Prima eGuide's menu
  navigation section (p.3) is the verification source.
- **Accessibility:** tutorial mode present; nothing else documented —
  none claimed.
- **Build status:** ❌ no UI files, but the deepest surrounding
  teardown in the web-only group — the ISO is the only missing input,
  and the extraction tooling (YANM, TPL, `.pac`) already exists in
  the repos. `menu.mpq` + the UI archives on the ISO are the named
  pull targets. The 1,167 arena PNGs are already staged and give the
  theme real XIX art for backgrounds even before any UI pull.

---

## 13. Priority — the 3 most buildable non-2K26 themes

Ranked by **in-hand UI assets only** (not by how good the game is).

### #1 — Tekken 7 ✅ buildable now
- **In hand:** 622 textures incl. the full flash UI set
  (CharacterSelect / StageSelect / HUD_Gauge / Makuai / Title /
  MainMenu / Result), 80 SW_UI layout bins, a measured color/size
  doc (T7-UI-LAYOUT.md), and a working CSS skin
  (`game/t7-skin.css` + `menu-t7.css` + `select-t7.css`) proving the
  pattern. P1 `#e0182a` / P2 `#1a8cff` / panel gradient
  `#1b2740 → #0d1322 → #04060a` are measured, not guessed.
- **To build:** port the WH CSS skin into Bannon's theme system;
  wire HUD_Gauge textures (or CSS equivalents) to the HUD bridge;
  map SW_UI_Option / ControllerSetup / ButtonMapping onto Bannon's
  settings rows. The SW_UI `.bin` field decode is a follow-up, not a
  blocker.
- **Exact paths:** GRE `teardown/tekken7-steam/pakchunk0/textures/UI_common/flash/`
  + `teardown/tekken7-steam/tkdata/list/SW_UI_*.bin`; WH
  `teardown/tekken7-steam-ui/T7-UI-LAYOUT.md`, `game/t7-skin.css`,
  `game/menu-t7.css`, `game/select-t7.css`.

### #2 — Urban Reign ⚠️ buildable as a docs-driven theme
- **In hand:** UI-SYSTEM.md (full screen list, VGS grid dims,
  DCM pause layout, PPK menu containers), raw `title_US.vgs` /
  `menu.vgs` / `face.vgs` / `select.ppk`, VGS + PPK format docs,
  the full ISO on release `urban-reign-iso-v1`.
- **Honest limit:** the 38 "decoded" PNGs are grayscale tile noise
  (viewed one — §4.2), NOT usable art. The theme builds from the
  docs + web/screenshot references; no pixel is sampled from a real
  UR screen today.
- **To build:** spec the vertical 11-item menu, mode select, face-grid
  char select, SPA-meter HUD from UI-SYSTEM.md; sample colors from
  real UR screenshots (none in-hand — fetch 2–3 reference captures
  first). The VGS tile-payload decode is the open RE job that would
  unlock real art.
- **Exact paths:** staged `~/workspace/wrestling-full-pull/other-games/urban-reign/docs/UI-SYSTEM.md`,
  `VGS-FORMAT.md`, `PPK-FORMAT.md`; WH `teardown/urban-reign/ui/`,
  `teardown/urban-reign/vgs/`.

### #3 — Tekken 5 ⚠️ buildable as a small-pixel theme
- **In hand:** 6 TIM2-extracted PNGs + `title-bg.png` (WH
  `game/assets/ui/`, PR #811), the TIM2→PNG path proven, ISO
  acquisition recorded (SLUS-21059, 4.04 GB, archive.org), pull list
  written (title/menu bg, 32 char-select portraits, versus screen,
  HUD, font glyphs, nav sounds), Devil Within data alongside.
- **Honest limit:** 7 pixels is a mood board, not a theme. The spec
  in §5.2 is FROM-MEMORY/WEB until the ISO pull lands.
- **To build:** verify the Oct 23 ISO download state in
  `~/workspace/tekken5-extract/`; run `t5_survey.py`; TIM2-extract
  the pull list; sample the palette from the 7 in-hand PNGs first.
- **Exact paths:** WH `teardown/tekken5/ui/UI-EXTRACTION-STATUS.md`,
  `game/assets/ui/`; `~/workspace/tekken5-extract/` (verify state).

### First pull targets (not top-3, but shortest path to real UI)
1. **Def Jam FFNY** — full ISO already in GRE release
   `def-jam-ffny-20261107` (2.27 GB zip, sha-verified); `SCREENS/` +
   `FONTS/` dirs known; BIGF extractors in hand. Finish the resumable
   fetch (needs ~2.3 GB disk headroom) → unzip → extract.
2. **Yakuza 0** — Steam depot 638971 (owner license) + the existing
   `tools/yakuza-par/par.py` unpacker; UI PAR filenames TBD from
   `fl.txt`/manifest. Needs Oracle VM disk headroom.
3. **WrestleMania XIX** — ISO in another agent's working copy;
   `menu.mpq` + UI archives are the named targets; YANM/TPL/`.pac`
   tooling already exists in the repos.
4. **2K19** — UI PACs via Steam depot 817131 or the 51 GB CSF copy;
   blocked first on recovering `pac_unpack.py` (only `.pyc` remains
   in `~/workspace/pac-toolchain/__pycache__/`).

### What's missing for the rest
| Game | Missing (exact) |
|---|---|
| Tekken 3 | More TIM pulls from the 8,556-texture inventory; owner law caps priority (last-resort fallback) |
| Tekken 8 | Everything except char-select (no menus/HUD/options material) |
| Def Jam Vendetta | ISO + any UI extraction (no repo presence; recomp clone failed on disk quota) |
| TNA iMPACT! | Everything — no teardown, no tools, no repo presence; manual PDF is the $0 first step |
| Backyard Wrestling 1+2 | ResHax account → GAMEDATA.WAD scripts → owned ISO → `.TEX` extraction; manual pull first |
| SmackDown vs Raw | Everything — no teardown; honest path is 2K19-theme reskin + SvR menu structure |
| WWE '13 | Everything — no teardown; pull manual p.15 ("The Game Screen") before any HUD claim |
| Day of Reckoning 1+2 | GameCube ISO teardown; WM XIX tooling is the starting point |
| 2K26 (done) | 13 create_moveset .jsfb + fonts — needs disk relief + complete CAK source (see §1.2) |

### Cross-cutting gaps
- **No font files in hand for any game except 2K26's catalogued
  (unextracted) Slug FontPacks.** Every other theme spec's font is
  descriptive only. T5's TIM2 font glyphs and Def Jam's `FONTS/` are
  the two nearest font pulls.
- **No accessibility inventory beyond what each section states.**
  Subtitles toggles are confirmed for 2K26 and Yakuza 0; DoR's
  assisted defense is the only assistive mechanic documented. No
  colorblind mode was found documented for any game in this set —
  do not claim one.
- **VM disk is the standing blocker for every pull** (Oracle VM has
  been at 99–100% all day; see MEMORY.md). Every "pull" above needs
  disk relief first — none of it runs on this VM's quota either
  (EDQUOT trips on big writes).
- **2K19 PAC tooling:** `pac_unpack.py` source missing (only
  `__pycache__/pac_unpack.cpython-312.pyc`); recovery or re-port
  gates any 2K19 UI PAC work.

---

## Appendix — web sources used (FROM-MEMORY/WEB claims)

- 2K19: WhatCulture "WWE 2K19: 8 Forgotten Things" —
  https://whatculture.com/gaming/wwe-2k19-8-forgotten-things-you-can-still-do ·
  GamesRadar 2K19 review — https://www.gamesradar.com/uk/wwe-2k19-review/ ·
  GamerTemple 2K19 review —
  https://www.gamerstemple.com/game-reviews/xbox-one/11395/wwe-2k19-review ·
  MobyGames — https://www.mobygames.com/game/114789/wwe-2k19/
- Def Jam FFNY: Wikipedia — https://en.wikipedia.org/wiki/Def_Jam_Fight_For_NY ·
  GameSpot hands-on —
  https://www.gamespot.com/articles/def-jam-fight-for-ny-updated-hands-on/1100-6105957/ ·
  GameFAQs Rice_Boi_510 FAQ —
  https://gamefaqs.gamespot.com/xbox/920170-def-jam-fight-for-ny/faqs/32715
- Yakuza 0: GameFAQs CyricZ Menus —
  https://gamefaqs.gamespot.com/ps4/816306-yakuza-0/faqs/74451/menus ·
  Yakuza Wiki Heat Actions — https://yakuza.fandom.com/wiki/Heat_Actions ·
  MobyGames — https://www.mobygames.com/game/83460/yakuza-0/
- TNA iMPACT!: IGN review (smacktalks mirror) —
  https://smacktalks.org/forums/topic/24694-ign-review/ ·
  Manual PDF —
  https://archive.org/download/ps2_TNA_Impact_USA/TNA_Impact_USA_text.pdf ·
  CheatCC review —
  https://www.cheatcc.com/articles/tna-impact-review-for-xbox-360-x360-xbox360/
- Backyard Wrestling: BYW2 manual (ManualMachine) —
  https://manualmachine.com/gamesps2/backyardwrestling2/1116259-user-manual/ ·
  GameFAQs DragonLord893 FAQ —
  https://gamefaqs.gamespot.com/ps2/589371-backyard-wrestling-dont-try-this-at-home/faqs/32652 ·
  GameSpot BYW1 review —
  https://www.gamespot.com/reviews/backyard-wrestling-review/1900-6076882/
- SmackDown vs Raw 2011: manual PDF —
  https://ia800101.us.archive.org/18/items/ps2_WWE_SmackDown_vs._Raw_2011_USA/WWE_SmackDown_vs._Raw_2011_USA_text.pdf ·
  GamerNode hands-on —
  http://www.gamernode.com/wwe-smackdown-vs-raw-2011-hands-on-preview/ ·
  Just Push Start review —
  https://www.justpushstart.com/blog/2010/11/05/wwe-smackdown-vs-raw-2011-review/
- WWE '13: PS3 manual —
  https://www.thesmackdownhotel.com/manuals/wwe13_ps3_onlineman.pdf ·
  Xbox 360 manual text —
  https://archive.org/stream/xbox-360-marketplace-game-manuals/WWE%20%2713%20%28545108B4%29_djvu.txt ·
  Wikipedia — https://en.wikipedia.org/wiki/WWE_%2713
- Day of Reckoning 2: GameSpot hands-on —
  https://www.gamespot.com/articles/wwe-day-of-reckoning-2-hands-on/1100-6127438/ ·
  GameSpot review —
  https://www.gamespot.com/reviews/wwe-day-of-reckoning-2-review/1900-6132175/ ·
  Wikipedia — https://en.wikipedia.org/wiki/WWE_Day_of_Reckoning_2
- WrestleMania XIX: WorthPlaying review —
  https://worthplaying.com/article/2003/11/3/reviews/13527-gamecube-review-wwe-wrestlemania-xix/ ·
  GameFAQs review —
  https://gamefaqs.gamespot.com/gamecube/589726-wwe-wrestlemania-xix/reviews/60517 ·
  Prima eGuide —
  https://ia600704.us.archive.org/15/items/Tekken3PrimasOfficialStrategyGuide1998/WweWrestlemaniaXixprimasOfficialStrategyGuide-2004.pdf ·
  Wikipedia — https://en.wikipedia.org/wiki/WWE_WrestleMania_XIX_(video_game)
