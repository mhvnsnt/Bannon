# WWE 2K26 UI / HUD / Menus / Settings — pulled into Bannon

Workstream 4 of the FULL 2K26 PULL (Mars, 2026-11-20 ~10:07). Branch
`muse/2k26-ui`, vs `muse/web-upgrade`.

## What 2K26's UI actually is (from the files, not from memory)

2K26's interface lives in the CAK baked files as `.jsfb` (FlatBuffers)
screen/project/flow definitions plus `.dds`/`.tex` art. The inventory
below was pulled from the bakedfile **catalogs** on the Oracle VM — no new
CAK extraction, because the VM disk is at 2.2 GB free (99% full) and the
remaining 8 CAKs are disk-blocked.

- **8,073 unique UI paths** across bakedfile01/02/03/50/52 catalogs.
  Full list: `tools/frontend/data/wwe2k26_ui_paths.txt`.
  Compact summary: `tools/frontend/data/wwe2k26_ui_catalog.json`
  (regenerate with `tools/frontend/gen_2k26_ui_catalog.py`).
- **83 screen files** (`UI/Screens/*_Screens.jsfb`): MainMenu, Exhibition,
  MatchSelect, MatchCreator, PauseMenu, Career, MyGM, MyFaction, Universe,
  Showcase, Tournament, OnlineMenu, CommunityCreations, FTUE/Performance
  Center, all eleven creators (CAS/CAA/CAC/CAE/CAM/CAMITB/CAVID/CAVictory/
  CreateShow/Image), and **Orion** — The Island's eleven screens
  (Orion_Screens, SuperstarMenu, PauseMenu, StoreMenu, Towers, EventsMenu,
  CompetitiveMenu, WhosOnlineMenu, Championships, Taunts, CharacterBuilder).
- **96 project groups** (`UI/Projects/*`), including `ingame_HUD` (69
  layouts, one per match type — 1on1 through 8-man, tag, triple threat,
  fatal 4-way, Royal Rumble, Chamber, Iron Man, WarGames, Gauntlet — each
  with a `_managers` variant, plus `Super_Finisher_Prompt`,
  `referee_meter`, `inferno_meter`, `Quit_Match_Minigame`,
  `MITB_CashIn_Notification_Layout`), `2k22_HUD` (38), `2K21_CREATE`
  (97: create_moveset, create_superstar, create_championship, create_show,
  create_mitb, custom_match, gimmick), `2K23_CharacterSelect` (LargeCards /
  SmallCards, MatchSelectHome / MatchCategory / MatchOptions / MatchRule /
  Arena / Belt), `MatchUp` (match-card themes), `replay`, `match_result`,
  `nameplate`, `locator`, `ShowAssets` (485).
- **29 state-machine UI flows** (`StateMachine/UI/*`): CAA, CAC, CAEntrance,
  CAMITB, CAS, CAVID, CAVictory, HUD (HUDTest), MyGM, Orion, Performance26,
  plus `MatchupLoadingScreenFlow`, `PopupInformationMenuFrame`, `SmartMenuBG`.
- **The main menu is tile-based** (`UI/Assets/MainMenu/TileAssets/MM_Tile_*`,
  48 tiles). The tile names ARE the menu structure:
  - HOME: Play, MyRise, MyGM, TheIsland, Showcase, MyFaction, RingsidePass
  - CREATE: Superstar, Moveset, Entrance, Arena, Championship, Show, MITB,
    Victory, Video, Image, Sign
  - EXTRAS: Gameplay, Controls, Audio, Jukebox, LockerCodes, PC
    (Performance Center), Roster + GraphicSettings, InputSettings,
    Benchmark, Credits, DeletionUtility
  - ONLINE: CC, Leaderboards, Lobbies, OnlineOptions
- **CommonUI tables** (`CommonUI/*`): color palettes per mode
  (`GameModeColorPaletteTable`, `MatchTypeColorPaletteTable`,
  `MyRiseColorPaletteTable`, `PlayerPipColorPaletteTable`,
  `ShowcaseColorPaletteTable`), `MatchSelect/TournamentMatchOptions`,
  `CommunityCreations/MovesCategoryData`, `FancySpriteLibrary`.
- **HUD animation states** (`UI/Assets/Animations/Gameplay_Hud/*`):
  Finisher_Meter, Limb_Damage, Kick_Out_Meter, Pin_Button_Mash,
  Button_Prompts (incl. Reversal_Prompt_Pulse), Buffs_Debuffs, Cage_Escape,
  Ladder_Minigame, I_Quit_Match_Minigame, Guest_Referee (Referee_Meter),
  Inferno_meter, Manager_Gauge, FiredUp_Glow.

### The one UI file actually extracted and parsed

`bakedfile02/UI/Screens/CAS/CAS_Screens.jsfb` (159,872 B) — the only UI
`.jsfb` in the extracted subsets. Parsed with the moveset lane's
`jsfb_walk.py`: file id `CasS`, 199 root entries, 332 strings. The screen
vocabulary confirms the K2 kit already mirrors 2K's real CAS layout system:
`create_button_list`, `create_button_list_no_indent\create_category\title`,
`create_body_height_weight`, `create_body_template`,
`create_block_body_head/torso/appendage`, `create_paybacks`,
`superstar_statistics`, `edit_superstar_abilities/skills/hit_point_ratio`,
`parts_placement`, `color_picker_left_layout`, `single_slider_layout`,
`scrolling_list_layout`, `common_cas_grid_layout`, `custom_images`,
`gimmick_select`, `gimmick_hub`, `persona_select`, `create_onboarding`,
`create_tall_grid`, `create_toggle_list`, `superstar_image_tile_layout`.

### Pre-made parts checked first (GitHub first, per the standing rule)

- **Genesis (2KLive/Genesis)** — the 2K19 all-in-one modding suite
  (moveset editor with 18 categories, string editor for menu labels,
  GFX importer). FETCH-VERIFIED: the repo holds **no source** — README +
  `Genesis User Guide.pdf` only (961,920 B, sha256 `293f76dafc…`). The
  guide documents the 2K19 moveset editor (300+ slots per wrestler, fixed
  positions; Pre-Match Warmup slots 1–5 are entrance-only idle animations
  — combat moves there crash the game) and is the SPEC §5 G2 fallback
  cross-check for the slot layout. Closed tool, binary-only; nothing to
  pull in as code.
- **CakeView** — the 2K mod installer is Patreon-gated (per Operation
  Sports); the GitHub repo of that name (MrDini123/cakeview) is an
  unrelated Kodi helper app (AGPL-3.0). No public 2K CakeView source.
- **GitHub repo search** for `wwe 2k jsfb` / `wwe 2k caketools`: 0 repos.
  No public jsfb parser for 2K files exists on GitHub; the moveset lane's
  `jsfb_walk.py` (already in-hand) is the tool.
- **2K26 Options structure** (SEARCH-VERIFIED, public guides): Options >
  Gameplay (Difficulty, Weight Detection, Stamina Mode, Submission/Pin
  Mini-Game, Trading Blows, Chain Wrestling, Rope Break, Blood, Stun,
  Subtitles, Tutorial Tips…), Presentation (camera, HUD displays,
  Superstar HUD, Control Help, Referee Counts, Camera Cuts/Shakes, Super
  Finisher VFX, Vibration), Balancing (AI reversal sliders, stamina
  recovery, pin/kickout difficulty…), Controls, Audio. Options hub tiles:
  STORE, ROSTER, EXTRAS, JUKEBOX, CONTROLS, GAMEPLAY, PERFORMANCE CENTER,
  AUDIO VOLUME.

## What is wired into Bannon (this lane)

### Data — `src/data/wwe2k26_ui.ts`

- `K26_MAIN_MENU`: all 31 tiles in HOME / CREATE / EXTRAS / ONLINE, each
  with its literal `MM_Tile_*` name, its Bannon target (GameClient screen,
  app route, or engine mode), and an honest status (`wired` /
  `bannon-analogue` / `planned` / `not-in-bannon`).
- `K26_SCREEN_GROUPS`: the 83 screens grouped (MainMenu, Exhibition,
  Game, Creations, Career, Modes, Orion, Online, Other).
- `K26_HUD_LAYOUTS`: the 30 ingame_HUD layouts by match type (the map for
  multi-man HUD work; HUD2K covers the 1v1 shape today).
- `K26_SETTINGS_SCHEMA`: 2K26's Options rows with their Bannon binding.
  Wired: difficulty, lowerThird, subtitles, hudVisible, musicVolume,
  matchMusic. Stored-only (in `BANNON_SETTINGS`, no engine consumer yet):
  blood, cameraShake, hardcore, graphicsQuality. Not in Bannon:
  weightDetection, staminaMode, pin/submission minigames, tradingBlows,
  chainWrestling, ropeBreak, cameraCuts, balancing sliders, targeting,
  vibration.

### React — the menu, the options screen, the 2K26 HUD

- `src/components/wwe2k/K2MainMenu.tsx` — the main menu rebuilt as 2K26's
  tile menu in the K2 kit (K2Shell + k2Theme red). Live tiles are bright
  and clickable; tiles Bannon has no version of are dimmed with their
  honest note. Replaces the old four-button menu, whose Career / Universe /
  God Within buttons all dumped the player into a bare match.
- `src/components/wwe2k/K2Options.tsx` — the Options screen: Gameplay /
  Presentation / Balancing / Controls / Audio tabs from the schema. Wired
  rows are live controls; the rest are dimmed with their reason.
- `src/components/wwe2k/HUD2K.tsx` — the 2K26 two-meter layout
  (`meterModel: '2k26'`): an independent Signature meter bar next to the
  Finisher stocks, closing the header TODO from the wwe2k-wireup lane. The
  engine still has ONE momentum number + the 3-stock bank, so the layout
  maps honestly onto it — the signature meter IS momentum (a signature
  costs 50, exactly the engine's threshold) and the stocks ARE `_finBank`.
  Same data, 2K26 presentation; nothing invented. (2K26 proper runs 5+5
  on independent meters — the layout is ready when the engine grows a
  second meter.)
- `src/pages/GameClient.tsx` — the tile menu is the `main_menu` screen;
  a new `options` screen hosts K2Options; settings persist to this
  origin's localStorage (`bannon_2k26_settings`) and engine-side changes
  post to the iframe as `BANNON_SET_SETTINGS`; engine-mode tiles queue a
  `BANNON_OPEN_MODE` flushed on iframe load (same pattern as the queued
  match start); HUD2K renders in `2k26` meter mode, gated by the Options >
  Presentation HUD toggle. CREATE tiles navigate to `/creation-suite`
  (plain `location.assign` — this file has no react-router import, and the
  repo's package.json does not install it).

### Engine — `tools/frontend/bricks/BANNON_2K26_UI.js`

Injected into BOTH engine files by `tools/frontend/inject_2k26_ui.py`
(idempotent, `node --check` first; canonical source is the brick file,
never hand-edit the HTML). Runs last, after the frontend brick.

- **Settings**: `BANNON_2K26_UI.get()/set()` over the real hooks —
  difficulty drives the engine `difficulty` global + `#diffName` +
  `saveMatchState()`; musicVolume drives `BANNON_SETTINGS.volume` +
  `BANNON_JUKEBOX.setVolume` (the stored volume finally does something —
  nothing read it before); matchMusic drives the jukebox; lowerThird /
  subtitles drive `BANNON_PRESENT.set`. Invalid values are rejected.
- **Settings panel**: K2-styled overlay with all 9 rows (3 gameplay, 4
  presentation, 2 audio), opened from the pause menu (new SETTINGS button
  in the first button grid) and the play menu (new SETTINGS tile, the same
  pattern as the saves brick's SAVES tile). Closes back to wherever it
  came from (`pause_settings`/`menu_settings` states; Escape closes).
  A menu, not a during-play element — the presentation standard's
  no-text-during-play rule does not apply, and the panel never shows
  while a match is live.
- **Mode doors**: `BANNON_OPEN_MODE` clicks the engine's real play-menu
  buttons (`pmExhibition`/`pmCareer`/`pmUniverse`/`pmGodWithin`/
  `pmFreeRoam`/`pmTraining`). The saves brick reloads into the mode's save
  on the first click when needed, so the brick leaves a pending-mode flag
  and finishes the entry on the next boot; when no reload happens the flag
  clears 1.5 s after the click.
- **Messages in**: `BANNON_SET_SETTINGS`, `BANNON_OPEN_MODE` (the brick's
  own listener; the frontend brick has its own).

### What was already in hand (not redone)

HUD2K + the K2 kit (`K2Shell`, `k2Theme`, `K2CategoryList`, `K2Counters`,
`K2Prompts`, `K2SearchSort`, the creation screens) from the wwe2k-wireup
branch, and the frontend lane's HUD bridge (`BANNON_HUD_BRIDGE`) +
GameClient HUD wiring — all already on `muse/web-upgrade`. This lane
builds on them; it does not rebuild them.

## What is blocked (honest)

- **The create_moveset UI files are NOT pulled.** `UI/Projects/2K21_CREATE/
  create_moveset/*.jsfb` (13 files incl. `moveset_mainmenu.jsfb`,
  1,052,040 B) exist in bakedfile01 AND bakedfile03 catalogs but in
  neither extracted subset. They hold the authoritative slot→situation
  map (moveset SPEC §5 G2). Pulling them needs a CAK re-extraction, which
  needs VM disk. **VM disk: 2.2 GB free, 99% full** (down from 14 GB at
  ~10:00 — another lane's runner re-checked-out 12 GB for a running job;
  do not clean while it runs). This lane extracted nothing and wrote
  nothing large to the VM; its only VM pulls were the catalog UI-path
  lists + the 160 KB CAS file (~1.7 MB total).
- **All other UI/Projects + UI/Screens files are catalogued, not
  extracted** — same disk block. The inventory (paths + counts) is in the
  repo; the files themselves land after disk relief (volume expansion or
  moving 2K sources to TeraBox — needs Mars's Oracle sign-in +
  Authenticator code).
- **2K26's 5-signature + 5-finisher independent meters** need a second
  engine meter; the HUD layout is ready, the engine is not. The 2K26
  layout currently presents the engine's single momentum + 3-stock bank.
- **No full GameClient-in-browser visual check** (pre-existing limitation,
  same as the frontend lane): the React app has no servable entry in this
  repo. The menu/options/HUD2K-2K26 visuals are proven by the standalone
  render check (real Tailwind CSS, Playwright screenshots); the engine
  panel/pause visuals are proven in the live engine by `ui2k26_verify`.

## Verification

- Syntax sweep: `node --check` over ALL inline `<script>` blocks in both
  engine files after injection (see the handoff for counts).
- Scoped `tsc --noEmit` over the touched TS files (0 errors).
- `tools/harness/ui2k26_verify.cjs`: boots the live engine, checks the
  brick, the settings round-trips through the real hooks, the panel from
  both doors, the mode doors, a live match + pause, and the HUD bridge.
- `tools/harness/ui2k26_render.tsx` + `ui2k26_shot.cjs`: standalone
  renders of K2MainMenu, K2Options, HUD2K-2K26 live + sim.

See `docs/handoff/web-upgrade-2k26-ui.md` for the run results.
