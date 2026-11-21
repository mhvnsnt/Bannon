# AKI Family — UI Inventory & Theme Specs

**Program:** Bannon UI pull — wire every game's UI/HUD/menus into Bannon as swappable themes.
**Date:** 2026-11-20. **Scope:** WWF No Mercy, Virtual Pro Wrestling 2, King of Colosseum II,
WWF WrestleMania 2000, WCW/nWo Revenge, WCW vs nWo: World Tour.

**How to read the verdicts:** every claim is tagged **[FILE]** (I saw the file/screenshot/label
myself this session) or **[MEMORY]** (from knowledge of the game, not verified against a file
in-hand). **[FILE]** beats **[MEMORY]** — where they conflict, trust the file. No engine code
was written and no git state was touched.

**One correction to the brief:** the No Mercy UI textures are NOT under
`extracted/ui/` in the `arena_menu`/`attitude_meter`/… layout the task described, and
`extracted/textures/rom-corrected/` is **empty (0 files)**. The real layout is:
`extracted/ui/` = 41 files (text JSONs, fonts, menu backgrounds) and
`extracted/textures/` = 5,036 PNGs including all the UI subdirs named in the brief.
All paths below use the real layout.

---

## 0. Shared AKI UI DNA (all six games)

**[FILE]** — proven by the VPWStudio file tables (MIT, local clone) and the No Mercy extraction:

| Element | Present in | Notes |
|---|---|---|
| AkiLargeFont (24×22) + AkiSmallFont (16×14) | all six | White glyph sheets, tinted at runtime |
| Timer digits 0–9 + `:` (Ci4, own palette) | all six | Same file layout in every game |
| Pinfall 1/2/3, two frames (blurred → clear) | all six | |
| Combo Meter L/R 1–10 | VPW2, No Mercy, WM2000, Revenge, VPW64 | |
| Spirit/Attitude meter (4 palettes: blue/red/green/yellow) | VPW2 (palettes 03B0–03BF), No Mercy (attitude_meter/), Revenge (Options toggle) | |
| Small Messages (time warnings) + Large Messages (Fight/Pinfall/DQ/…) | VPW2, No Mercy, WM2000 | 2-frame flash pairs |
| MenuBackgrounds 320×240, built from ~40 chunk files | VPW2 (8 BGs), No Mercy (21 BGs), WM2000 | `menubg` tool (AKI-Club) converts them |
| Battle Royal results stone BGs (gray/blue/red/green/yellow) | VPW2, WM2000 | Same 5-color set |
| Results scoring categories | Revenge, No Mercy | Strikes/Ground/Grapple/Flying/Reversal/Special/Life/Time/Win/Finisher |

**The No Mercy extraction is the family Rosetta Stone:** it still contains VPW2's combo
meter, points meter and round display as leftovers (`vpw2_combo_meter/`,
`vpw2_points_meter/`, `vpw2_round_display/`), and its text tables 0x39/0x3a/0x6f/0x4476
still hold untranslated VPW2 Japanese strings. Assets were carried forward game to game
with minimal changes — a theme built from No Mercy's files is ~80% correct for VPW2 and
WM2000 too. **[FILE]**

---

## 1. WWF No Mercy (N64, 2000) — BEST DOCUMENTED, BUILDABLE NOW

### 1.1 What is in-hand

**Base:** `~/workspace/no-mercy-reextract/full-rom/extracted/` — 5,036 texture PNGs +
41 UI files. Western-heart teardown confirmed via GitHub API
(`mhvnsnt/western-heart`, `teardown/wwf-no-mercy/TEARDOWN.md` — 5,029 PNGs,
ROM `WWF No Mercy (USA) (Rev-A).z64`, CRC32 `BACEEA13`; the teardown doc has
**no dedicated UI/HUD section**, so everything below comes from the extracted files).

**Text tables — `extracted/ui/akitext.json` (32 tables) [FILE]:**
- `0x2` Default Character Names (360 entries: full name + short name pairs)
- `0x4474` Match Options text (40): `Time Limit, Count Out, Pin, Submission, TKO,
  Rope Break, DQ, Bloodshed, Interference, Tag Help Time, Time Count` + values
  `5/10/15/30/60min., No Limit, 10/20counts, Hardcore, Lose, Yes/No, No Count,
  First Blood, 5/10/20/30/60sec., No Tag` + name-entry keyboard rows
- `0x4475` Mode instructions (11): full help text for every main-menu mode
  (Exhibition, Royal Rumble, Pay Per View, King of the Ring, Guest Referee,
  Ladder Match, Ironman Match, Championship, Survival, Smackdown Mall, Options)
- `0x4476` Various text (164): Controller Pak / Rumble Pak / save / delete /
  `WINNER`/`LOSER` / `Player`/`CPU` strings + VPW2-leftover Japanese rules text
  (rules list, round counts, point values — the VPW2 ruleset in Japanese)
- `0x70` ERROR text, `0x71` Credits (176), `0x1dc–0x1ed` Story Mode text
  (chapter titles + per-belt match info + dialogue, ~2,900 strings)
- `0x6a–0x6e` (old) Move Names 1–5 (2,136 entries)
- `extracted/ui/nogroup.json`: Edit Mode theme-song names (50)
- `extracted/ui/shop.json`: SmackDown Mall shop items with prices + unlock IDs

**Fonts — `extracted/ui/fonts/` [FILE]:**
- `font_4477_akilargefont.png` + `font_447A–4482_akilargefont.png` — AkiLargeFont,
  110 glyphs, 24×22, 10 sheets (color variants; sheet 4477 is 416×168, glyphs white)
- `font_4478/4479_akismallfont.png` — AkiSmallFont, 112 glyphs, 16×14, 288×112
- `story_font_01DA_glyphs.png` + `story_font_01DA.json` — story-mode font (CI4, 24px)
- `fonts.json` manifest with file IDs, glyph counts, char sizes

**Menu backgrounds — `extracted/ui/menubg/` (320×240, [FILE], one viewed):**
- `menubg_44B4_old_background_blue_main_menu_01.png` — **viewed:** near-black blue
  wavy texture, light-blue neon WWF scratch logo center, "world wrestling Federation"
  beneath. This is the main-menu look.
- `menubg_44DC` second menu, `menubg_4504` early character select,
  `menubg_452C` character select (main), `menubg_4554` King of the Ring tournament
- Pre-match BGs, one per show: `46B5` No Mercy, `46DD` SmackDown, `4705` King of the
  Ring, `472D` SummerSlam, `4755` Survivor Series, `477D` Royal Rumble,
  `47A5` WrestleMania, `47CD` Backlash, `47F5` Armageddon (+ `468D` raw)
- `481D` Pay Per View, `ci4bg_4995` mall data, `ci4bg_4997` mall shop,
  `ci4bg_4999` mall superstar options, `ci4bg_4A72` SmackDown Mall superstar select
- `menubg.json` manifest (chunk file IDs per background)

**HUD — `extracted/textures/` [FILE]:**
| Dir | Files | Contents |
|---|---|---|
| `attitude_meter/` | 14 | P1–P4 Left/Right meter frames, 128×16 (viewed P1: dark bar, "1" marker, light segment — fill is palette/procedural) |
| `timer/` | 11 | Digits 0–9 + frame, 16×16 |
| `pinfall/` | 6 | 1/2/3, clear + blurred frames |
| `outside_count/` | 20 | 0–9, clear + blurred frames |
| `royal_rumble_countdown/` | 11 | 00–10 |
| `large_message/` | 28 | 14 messages × 2 frames: Count Out, Count Two, DQ, Double Count Out, Draw, Eliminated, Fight, Game Over, Pinfall, Rope Break, Submit, TKO, Time Up, You Got It |
| `small_message/` | 30 | 1 min left, 30 seconds, Demo, Replay + 11 VPW2-leftover pairs |
| `vpw2_combo_meter/` | 20 | VPW2 leftover: Combo Meter L/R 1–10, 128×16 |
| `vpw2_points_meter/` | 16 | VPW2 leftover: Points Meter 0–15 |
| `vpw2_round_display/` | 30 | VPW2 leftover: Round 1–14 + Final Round, 2 frames each |

**Menus — `extracted/textures/` [FILE]:**
| Dir | Files | Contents |
|---|---|---|
| `main_menu/` | 14 | One texture per mode: Exhibition, Royal Rumble, Pay Per View, King of the Ring, Guest Referee, Ladder Match, Ironman Match, Championship, Survival, Smackdown Mall, Options, Records + header border + Z Instructions background |
| `section_header/` | 3 | Single Play, Multi Play, Commissioner |
| `sub-header/` | 11 | One per mode (incl. "Royal Ramble" typo in filename) |
| `exhibition_menu/` | 5 | Single, Tag, Triple Threat, Handicap, Cage Match |
| `battle_royal_menu/` | 3 | Random, Select, Team Battle |
| `guest_referee_menu/` | 3 | Referee Single/Triple Threat/Handicap |
| `ironman_match_menu/` | 4 | Ironman Single/Tag/Triple Threat/Handicap |
| `ladder_match_menu/` | 4 | Ladder Single/Tag/Triple Threat/Handicap |
| `arena_menu/` | 70 | Per-PPV arena names + 6 pics each |
| `character_select/` | 26 | 1P–4P + CPU markers (+ glow variants), glowing/gray character squares, champion banner |
| `character_portrait/` | 101 | One per wrestler (incl. AKI man/woman) |
| `character_icon/` | 102 | Small icons, one per wrestler |
| `player_select/` | 3 | CPU/P1–P4, Watch/Ref combos |
| `pause_menu/` | 28 | Continue Match, Quit Match, Rematch, Restart match, Attitude On/Off, Camera On/Off, Replay On/Off, Controller 1–4, Cancel, Change, Select, Set, Yes/No, A button, Start+B, up/down arrows, cursor, Pause header (+ VPW2 Skip leftovers) |
| `results/` | 4 | P1–P4 result backgrounds (64×64, blue gradient) |
| `vs_screen/` + `vs_screen_-_*/` | 13 | Green VS icon (32×32) + per-show VS screens (Raw, SmackDown, No Mercy, Armageddon, Backlash, Royal Rumble, SummerSlam, WrestleMania) |
| `nameplate_-_*/` | 16 | Per-show nameplates (Raw, No Mercy, Armageddon, Backlash, KotR, Royal Rumble, SummerSlam, Survivor Series, WrestleMania) |
| `title_match_logo/` | 10 | Per-belt title-match logos |
| `menu_belts/` | 9 | Belt renders (World, Tag, IC, European, Hardcore, Light HW, Women's, Brahma Bull, Smoking Skull) |
| `championship_menu/` | 10 | Belt select (World, Tag, IC, European, Hardcore, Light HW, Women's, GBC, Complete) |
| `belt_menu/` | 2 | Non-Title Match + championship subdir |
| `ppv/` | 8 | PPV setup: Arena, Event, Place, Number of Matches, category BGs, VS Black |
| `king_of_the_ring/` | 1 | Tournament bracket |
| `tournament/` | 1 | MAN/COM indicators |
| `team_battle/` | 1 | Team background |
| `number_of_superstars/` | 1 | Green numbers strip, 32×480 |
| `options/` | 2 | Controller menu cursor + player icons |
| `data/` | 8 | Save/data screens: Championship, KotR, PPV, Game Pak BG, Mem Pak BGs, Wrestler Entry BGs (blue/purple) |
| `menu_item_background/` | 3 | Blue button (Continue), Red button (Save), Yellow button (Cancel) — 64×16 |
| `story_mode/` | 1 | Chapter blocks/paths map |
| `edit_mode_tabs/` | 6 | ProfileMusic, Appearance, Moves, Fighting Style, Parameter, AllyEnemy |
| `moveset_edit/` | 3 | Bleed/Feature bar, Power/KO bar, move name BG |
| `shop_tabs/` | 2 | Costume, Etc |
| `mall/` + `smackdown_mall/` + `sd_mall/` | 14+ | Mall superstar-select headers, portrait frames/glows, stables names |
| `title_screen/` | 2 | Game logo + Press Start |
| `splash/` | 6 | AKI, Asmik, Jakks, Legal Info, THQ, WWF |
| `intro/` | 50 | Intro-movie stills (Austin in truck, Chyna bazooka, HHH/Steph, fire, electricity…) |
| `rules/options_select/` | 1+ | Rules/options select |
| `lobby/`, `lobby_tv_screen/` | 41 | Backstage lobby textures + TV screens |
| `misc/` | 1,124 | Unsorted textures (lens flare, blood/mist, Socko, etc.) — needs a UI sweep; some UI pieces may hide here |

### 1.2 No Mercy theme spec

- **Palette [FILE — PIL-sampled from the actual PNGs + one viewed image]:**
  - Background near-black blue `#000203` / `#001018`
  - Deep menu blue `#004B85`, `#00466F` (pre-match BG dominant)
  - Results gradient `#00294A` → `#002139` → `#083152` → `#215A94`
  - Neon logo highlight `#9CDEFF` (light cyan-blue glow)
  - VS green `#00E739` (with `#00CE31`/`#08B531` shades); numbers green `#2BEE2A`
  - Font white `#FFFFFF`; button blue-gray `#5A5A73`, red-gray `#6B5A63`, yellow-gray `#736B52`
  - Character-select squares: grayscale `#212121`–`#E7E7E7` (glow = white, unselected = `#8C8C8C`)
- **Font [FILE]:** AKI large (24×22, caps-heavy display) + small (16×14, body). White,
  tinted per context. All-caps menu labels.
- **Menu layout [FILE filenames + MEMORY layout]:** vertical text list on the dark blue
  WWF-logo background; modes grouped under Single Play / Multi Play / Commissioner
  section headers **[FILE]**; each mode has its own sub-header texture. Character
  select is a **grid** of portrait squares with 1P–4P/CPU markers **[FILE]** (squares +
  markers exist; grid arrangement is **[MEMORY]**).
- **HUD layout [MEMORY — no in-match screenshots in-hand]:** timer top-center; one
  attitude meter per wrestler along the bottom (P1 bottom-left, P2 bottom-right in
  singles); no numeric health bar — damage reads through body state, blood, and the
  attitude meter fill; pinfall counts and event calls flash as large center-screen
  messages; time warnings as small messages. The meter/HUD *art* is all **[FILE]**;
  the *positions* are **[MEMORY]** and should be confirmed against gameplay footage
  before final layout.
- **Settings/options [FILE partial + MEMORY]:** Match Options are fully file-verified
  (see 0x4474 list above). Pause menu toggles: Attitude, Camera, Replay **[FILE]**.
  Main Options mode contents are **not** in the extracted files (only 2 controller
  textures) — **[MEMORY]**: difficulty, sound (stereo/mono), music, controller
  settings, Rumble Pak. Needs verification.
- **Accessibility [MEMORY]:** none beyond difficulty setting and Attitude-meter
  on/off toggle. No colorblind mode, no subtitles toggle found in files.
- **Buildability: BUILDABLE NOW.** Fonts, backgrounds, all HUD art, all menu art,
  all strings in-hand. Only gaps: exact HUD screen positions (memory-only) and the
  main Options screen contents.

---

## 2. Virtual Pro Wrestling 2 (N64, 2000, Japan-only) — TEXT COMPLETE, TEXTURES NEED RE-EXTRACTION

### 2.1 What is in-hand

**ROM [FILE]:** `~/workspace/grok-declined-items/lane-jp-sourcing/vpw2-rom/` —
`Virtual Pro Wrestling 2 - Oudou Keishou (Japan).z64`, 33,554,432 B,
SHA-1 `82dd25a044689eab57ab362fe10c0da6388c217a` (+ `vpw2-clean.zip`).
**No extraction was performed for this inventory** (per task instruction).

**Full extraction was already done once — but the files are NOT here [FILE]:**
Lane D extracted the whole ROM 2026-11-19 (13,090 files: 2,146 PNG textures
incl. UI, 8 menu-background PNGs 320×240, 19 AkiText files = 5,848 strings,
fonts) — documented in `~/workspace/grok-declined-items/lane-jp-sourcing/vpw2/FILE-TABLE-CATALOGUE.md`.
The push to western-heart **timed out on the approval card and nothing was pushed**
(`lane-jp-sourcing/WORKLOG.md`), and the extracted tree is no longer in this
workspace (only the catalogue + `.pyc` tool remnants survive). **Re-extraction is
needed** — but the tools exist: AKI-Club `akitext`/`akiarc`/`menubg`
(local clones in `~/workspace/koc2-vpw2-moveside/sources/aki/github/`),
VPWStudio format docs (MIT), and the catalogue's verified offsets
(file table `0x1310F40`, data base `0x152DF0`, 1-based IDs).

**English translation COMPLETE [FILE]:**
`~/workspace/vpw2-english-complete/` — Beta 3 fan patch (S.K. Stylez / AKIClub64)
+ 634 completion translations; patched ROM built 2026-11-19
(SHA-1 `303c699157e8489c7f9eae47503f2b7427113606`), pushed to western-heart
branch `muse/vpw2-english-complete`. Local text dumps:
`work/beta3-text/*.txt` + `work/clean-text/*.txt` (19 AkiText files each).
Note: `translations/` locally is empty — the completion tables live on that branch.
Beta 3 redrew **82 UI/menu textures in English** (per its ROM diff) — those live
inside the Beta 3 ROM, not as loose files.

**Menu structure [FILE — Beta 3 English text, file 0008]:**
- **Exhibition** — Single / Tag / 3 Way / Battle Royal / Elimination
- **Royal Road Succession** — guide a wrestler through one AJPW year; Triple Crown
  Heavyweight, World Tag Team, All Asia Tag championships; schedule: Super Power
  Series (May), Summer Action Series (Jul/Aug), October Giant Series, World's
  Strongest Tag Determination League (Nov), New Year Giant Series (Jan),
  Excite Series (Feb), Champion Carnival (Mar)
- **League** — round-robin, 3–12 wrestlers/teams; Win 2 pts / Draw 1 / Loss 0
- **Tournament** — knockout, 3–16
- **Event mode** — create a show (name/date/venue/matches); attendance announced
  after; goal is a SOLD OUT
- **King Road Succession** — rank-ladder tournament, 3–16; beating a higher-ranked
  wrestler swaps ranks
- **Edit Mode** + **Options** (file 000A = 32 Options Help screens; file 000B = 28
  Parameters Help screens; file 0005 = Edit Mode strings, 437)
- System strings (file 000C): Controller Pak menu, Rumble Pak, save/delete,
  `Congratulations!!`, `See you again....`, `Please try again.`
- File 006C (290): default strings — wrestler names, stables, arenas, mic appeal

**UI file map [FILE — VPWStudio `FileTableDB/VPW2.txt`, 13,090 labeled files]:**
- Fonts: `0001` AkiLargeFont (3,260 glyphs, 24×21), `0002` AkiSmallFont
  (3,264 glyphs, 16×13), `0003` Font characters (3,253 Shift_JIS codes)
- Splash: `0011` Asmik, `0012` AKI, `0013` AJPW, `0015` Title Screen Logo,
  `0017` Press Start; `000F` Buttons (I4, 24×256)
- Menu backgrounds (8, each 40 chunk files, 320×240): `0105` Main Menu,
  `012D` Event, `0155` Secondary/Blue, `017D` Royal Road Succession,
  `01A5` Edit Mode, `01CD` Options, `01F5` Pre-Match, `021D` Post-Match
  (Pre/Post are byte-identical per the catalogue)
- HUD: `035F–036A` Timer (palette + 0–9 + `:`), `036B–0372` Pinfall (2 frames),
  `03B0–03BF` Spirit Meter palettes (blue/red/green/yellow × normal/dark/bright/
  brightest), `039B–03AF` Combo Meter L/R 1–10, `0416–0427` MMA Points Meter
  (Red/Blue palettes, 0–15), `0460+` Large Message Round 1–15, `03D4+` Small
  Messages (5 min / 1 min / 30 sec / 10 sec left; elapsed-time callouts),
  `0101/0102/0104` Announcement messages + fire
- Menus: `0014` main rectangle cursor, `001A/001B` Menu Controls,
  `0010` VS Screen Control, `0018` League Result, `0049–0051` Battle Royal
  Results stone BGs + 1P–4P, `0059` Battle Royal wrestler-count numbers,
  `0060` CPU/MAN icons, `0019` Controller Settings player icons,
  arena-select archives `0088–009A` (Budokan, Tokyo Dome, AKI Hall, Stadium)
- Rules options [FILE — Beta 3 text 000A is still Japanese locally, but the
  No Mercy 0x4476 leftovers + the translated completion tables document the set]:
  Pro Wrestling vs MMA rules, time limit (3–60 min / no limit), count-out
  (10/20/Lumberjack/Anywhere/None), Pin, Give Up, Pin-fall (seconds), Rope Break,
  seconds-kill (flash pin), referee stop, time-up decision, interference,
  belt movement on count-out, round system (1–15 rounds), points (1/2/3/5/10/15),
  tag format (touch / no-touch), tag help time. **[FILE]** for the option list
  (via No Mercy leftover Japanese strings + completion lane notes); English
  wording lives on the `muse/vpw2-english-complete` branch.

**VPW2 HUD art ALREADY in-hand locally [FILE]:** No Mercy's leftovers —
`extracted/textures/vpw2_combo_meter/` (20 PNGs), `vpw2_points_meter/` (16),
`vpw2_round_display/` (30). Same engine, same art lineage; usable as the VPW2
theme's HUD until the real VPW2 textures are re-extracted.

### 2.2 VPW2 theme spec

- **Palette [NEEDS EXTRACTION]:** no VPW2 textures are loose locally, so no hex
  values are file-verified. **[FILE]** anchors: spirit-meter palettes come in
  blue/red/green/yellow (file-table labels). **[MEMORY]:** dark blue/black menus
  with gold/orange accents and AJPW red; very close to No Mercy's palette but
  warmer. Treat all VPW2 hex as TBD until re-extraction.
- **Font [FILE]:** same AKI font system as No Mercy (large 24×21 / small 16×13),
  but the glyph set is Japanese (3,260 kanji/kana glyphs); the English patch
  reuses the same font files with ASCII mapped in. English font sheets would
  come from the Beta 3 ROM extraction.
- **Menu layout [MEMORY + FILE structure]:** same AKI vertical-list layout as
  No Mercy (menu backgrounds + rectangle cursor **[FILE]**); RRS mode has its
  own background and a calendar/schedule UI **[FILE — text describes the
  schedule; layout MEMORY]**.
- **HUD layout [MEMORY]:** same AKI layout — timer top-center, spirit meters
  bottom corners, combo meter on combo hits, points meter + round banners in
  MMA/shoot rules. Art for combo/points/rounds is **[FILE]** via No Mercy
  leftovers; positions **[MEMORY]**.
- **Settings/options [FILE]:** the deepest ruleset in the family — Pro vs MMA
  rules, rounds, points, flash pins, referee stop, tag formats (see list above).
- **Accessibility [MEMORY]:** none known.
- **Buildability: PARTIALLY BUILDABLE.** All strings + menu structure + HUD
  art (via No Mercy leftovers) in-hand. Menu backgrounds, fonts, splash/title
  art and the English-redrawn menu textures need re-extraction from the ROM
  (tools exist; ~1 lane-day). English menu textures additionally exist inside
  the Beta 3 ROM.

---

## 3. King of Colosseum II (PS2, 2004) — MENUS VERIFIED FROM SCREENSHOTS, HUD NOT IN-HAND

### 3.1 What is in-hand

**Strings — `~/workspace/koc2-english/data/koc2-strings.json` [FILE]:**
4,021 strings (file header; 4,023 physical segments) in 25 categories from
`KC2FIRE.000` file 02010. **Correction to the brief: these are NOT menu strings.**
Sampling all 25 categories shows they are almost entirely Edit Mode data:
wrestler names (cats 0 + 15), fighting styles (1), body types (2), sizes (3),
attire categories (4), body/costume part enums (6–14), entrance gear (16–18),
belts/titles (19), weapons (20), nicknames/catchphrases (21–22), music themes
(23), entrance narration (24). `~/workspace/koc2-english/docs/TEARDOWN.md`
confirms: *"Menus proper are NOT in the string table… Main menu/mode/option text
is almost certainly TIM2 texture images (which is why the community's English mod
is a texture-replacement pack)."*

**Menu text (real location) — kactusken English patch [FILE]:**
local clone at `~/workspace/koc2-vpw2-moveside/sources/koc2/github-kactusken/`:
- `translation/text/matches.txt` — match types, title matches, leagues,
  tournaments (`.000` 1445): Exhibition Match, Elimination Match, Title Match,
  Series Mode, Single Match, Tag Match, Handicap Match, Triple Threat Match,
  Battle Royal (+ leagues: G1 Climax, Best of the Super Juniors, Champion
  Carnival, Fire Festival, Tenkaichi Jr., GHC leagues)
- `translation/text/messages.txt` — system messages, title history, belt names,
  weight classes (`.000` 1441)
- `translation/text/actions.txt` — Dojo mode categories/lessons/goals/controls
- `translation/text/mmtalk.txt` / `mmdata.txt` / `teamdata.csv` — Match Maker
  briefings, show names, venues, promotions, Secret Shop items
- `translation/text/elf.txt` — executable strings (fixed slots)
- `translation/graphics.csv` — **10,254 rows, the authoritative UI-graphics
  catalog**: 8,894 textures, 412 portraits, 289 logos, 245 art, 139 labels,
  108 titles, 69 atlases, 50 dialog, 38 menu, 6 number, 3 button, 1 credit.
  Status: 9,925 keep, 262 todo, 30 done, 37 dup. Key rows: `000_01474` help-bar
  font atlas (Menu/End Entry/OK/Start Match/Change Block/Back/Exit/Random/Next/
  Auto Mode/Shuffle/Delete/Red Corner/Blue Corner/Champion/Challenger/Player 1–4/
  COM/Rankings/Cancel/Info/View Moves/Awards/Colors/Help/Title History/Load Data/
  None/Team Edit + ○×△□ glyphs), `000_01456–01460` loading-screen art (orange
  light-streak banner, KC emblem, NOW LOADING, barbed-wire strip),
  `000_01462–01465` blue menu backgrounds + panel frames, `000_01483` VS emblem,
  `000_01482` red/blue corner bars, `000_01499` Pro Wrestling Dojo title.
- `docs/screenshots/` — 16 English-patch screenshots (exhibition, wrestler
  select, survival road, match maker, computer logic, dojo, options, guides)

**Screenshots — `~/workspace/koc2-english/pcsx2/shots/` (138 PNGs) [FILE — 5 viewed]:**
- `boot7-modeselect.png` — **MODE SELECT viewed:** 9 items, vertical list left:
  EXHIBITION MATCH (selected, orange/yellow glow), SURVIVAL ROAD, MATCH MAKER,
  TITLE MATCH, SERIES MODE, EDIT, DO-JO, OPTION, SAVE/LOAD. Blue stone/metal
  background, big red/white "W" (World Japan) emblem right, metal title plate
  top, Japanese help line on a silver bar at bottom.
- `boot8-exhibition.png` — **EXHIBITION MATCH viewed:** Single Match (selected,
  red/orange gradient), Single Match (Second), Tag Match, Handicap Match,
  Triple Threat Match, Battle Royal, Elimination Match; big silver KC emblem
  right; `○ 決定` (OK) / `× 戻る` (Back) hints bottom-right; help line bottom.
- `boot10-rosterselect.png` — **corner select viewed:** glassy rounded panel
  right with Red Corner 1P / Blue Corner COM (yellow ◀ ▶ arrows).
- `m3-hybrid-en-match1.png` / `match4.png` — **loading screens only:**
  black screen, "NOW LOADING..." + KC emblem + orange light-streak banner.
  **All `m3-hybrid-en-match*.png` shots checked are loading screens — no in-match
  HUD screenshot exists in the local set.**
- kactusken `docs/screenshots/wrestler-select.png` — **SELECT WRESTLER viewed:**
  metal title plate; promotion filter bar top-left ("New Japan Jr.", yellow
  arrows); red PLAYER 1 plate top-right; vertical name list left (Liger selected,
  red/brown gradient; Samurai, Kanemoto, AKIRA, Tanaka, Naruse, Kakihara);
  3D model center on a white curved panel; info panel right (orange/brown
  gradient, NJPW lion logo) with NICK NAME / NAME / HEIGHT/WEIGHT / BIRTHDAY /
  SPECIAL MOVES; `○ OK` `× Back` `△ Random` hints; "Choose a wrestler" help bar.
- kactusken `docs/screenshots/options-pancrase-rules.png` — **CONFIGURATION
  viewed:** two-column layout — settings categories left ("Rules" selected),
  values right (Pro Wrestling Rules, Vale Tudo Rules, [selected blank],
  Ultimate Crush Rules, U Rules, American Rules, Muga Rules, Free); same blue
  stone background + metal title plate + `○ OK` `× Back` + help line
  ("Pancrase's official hybrid vale tudo rules").

**Tools in-hand [FILE]:** `~/workspace/koc2-english/tools/tim2_decode.py`
(TIM2 → PNG, KoC2 quirks handled) — the decode path for the menu textures
exists; the encode path (for re-translation) is a later phase per TEARDOWN.md.
No extracted KoC2 TIM2 menu textures are loose locally.

### 3.2 KoC2 theme spec

- **Palette [FILE — PIL-sampled from the viewed screenshots; emulator captures,
  so treat as ±5% approximate]:**
  - Menu-item blue `#004193`; deep list blue `#010A2F`
  - Background dark blue `#002846`; title-plate teal-blue `#2D829C` / `#44849E`
  - Selected orange glow `#FF8246` / `#FFB075`; selected red-brown `#481F1E`
  - Emblem red `#BE555C`; PLAYER 1 red `#801010`
  - Info-panel orange-brown `#BD5224` / `#A96833` / `#9C7B5B`
  - Help-bar pale silver-blue `#CEE3E8`; text white `#FFFFFF`
- **Font [FILE]:** menu labels/titles are **redrawn images** (serif caps for
  titles, bold sans for list items) — not a runtime font; help lines and
  messages use the game's proportional PS2 font (full-width Shift-JIS storage;
  kactusken `tools/font.py` can preview renders). Help-bar atlas: graphics.csv
  `000_01474`.
- **Menu layout [FILE — screenshots]:** vertical list, left ~40% of screen,
  on a blue stone/metal background; large emblem/logo art on the right half;
  metal title plate across the top; silver help bar across the bottom; button
  hints (○/×/△) bottom-right above the help bar. Wrestler select adds a center
  3D-model stage + right info panel. Options/Configuration is two-column
  (category | values).
- **HUD layout [MEMORY + GAP]:** no in-match screenshot in-hand. **[MEMORY]**
  (low confidence): timer top-center, spirit meters bottom corners — the AKI
  layout carried to PS2. **Needs:** a real in-match capture (PCSX2 run or
  kactusken's screenshots, which have none of live play).
- **Settings/options [FILE partial]:** Configuration screen confirmed with a
  Rules category offering 7 rulesets (Pro Wrestling, Vale Tudo, Ultimate Crush,
  U Rules, American Rules, Muga Rules, Free). The left column has ~10 category
  rows; only "Rules" is legible in the shots in-hand — full options list is a
  **gap** (mine `graphics.csv` labels or capture more screens).
- **Modes [FILE]:** Exhibition, Survival Road, Match Maker, Title Match,
  Series Mode, Edit, Do-Jo, Option, Save/Load.
- **Accessibility [MEMORY]:** none known.
- **Buildability: MENU THEME BUILDABLE, HUD NOT.** Mode select, exhibition,
  wrestler select, configuration, loading screen are fully specified from
  screenshots + the graphics.csv catalog. In-match HUD needs a capture session;
  the actual menu textures (TIM2) need extraction from the ISO with
  `tim2_decode.py` (decode path exists; no loose textures in-hand today).

---

## 4. WWF WrestleMania 2000 (N64, 1999) — FILE MAP ONLY, NOTHING EXTRACTED

### 4.1 What is in-hand

**No ROM and no extracted files locally.** Everything below is from the
VPWStudio file table (`FileTableDB/WM2K-J.txt`, 6,587 files — the **Japanese**
release; the US table is not in the local clone) **[FILE]**:

- Fonts: `0001` AkiLargeFont, `0002` AkiSmallFont, `0003` Font characters (English)
- Splash: `000B` WWF, `000C` THQ, `000D` Jakks, `000E` Asmik, `000F` AKI;
  `0012` Title Logo, `0014` Press Start, `0008` Buttons (I4, 24×256)
- Menu: `0010` main rectangle cursor, `0050/0051` Menu Controls,
  `0047` Controller Settings player icons, `0084` CPU/MAN icons
- Backgrounds: `00A7` Unused 01, `00B1` Cage 1, `00BB` old Options,
  `00CF` Edit Mode, `00D9` Options (+ chunk files each)
- Arena select (left/right pairs): `0085–0092` Raw is War, Royal Rumble,
  King of the Ring, Survivor Series, WrestleMania, SummerSlam, Sunday Night Heat
- HUD: `0480–048B` Timer, `048C–0493` Pinfall (2 frames),
  `0504–0507` Two Count (2 frames), `058B–059F` Combo Meter L/R 1–10
- Results: `006C–0074` Battle Royal stone BGs (5 colors) + 1P–4P,
  `0015` League Result, `007C` Battle Royal wrestler-count numbers,
  `007F` King of the Ring icon, `0080` VS emblem, `0009` VS Screen Control
- Text: `0004` Edit Mode, `0005` Story Mode, `0006` (unlabeled), `0007` Credits,
  `0099` Edit Mode move categories
- **No `[Main Menu]` labels exist in the WM2K-J table** — the main-menu items
  are not file-verified. No `[Spirit Meter]` label either (only Combo Meter).

### 4.2 WM2000 theme spec

- **Palette [NEEDS PULLING]:** nothing in-hand. **[MEMORY]:** Attitude-era
  WWF — dark backgrounds, red/black/silver. No hex to give.
- **Font [FILE]:** same AKI font system (large/small + English font chars).
- **Menu layout [MEMORY — low confidence]:** AKI vertical list; modes include
  Exhibition, Championship (Road to WrestleMania story), Royal Rumble,
  Create-A-Wrestler, Options. **Verify against the real game before building.**
- **HUD layout [MEMORY]:** same AKI layout (timer top-center, meters bottom).
  Timer/pinfall/combo art is **[FILE]**-proven to exist in-ROM; spirit meter
  presence is **unverified**.
- **Settings/options [MEMORY]:** same family set (difficulty, sound, controller).
  Not verified.
- **Accessibility:** none known.
- **Buildability: NOT BUILDABLE from in-hand assets.** Needs a ROM pull +
  extraction (same No Mercy/VPW2 tooling applies — file table + akitext +
  texture decoders all transfer). The file map above is the pull list.

---

## 5. WCW/nWo Revenge (N64, 1998) — FILE MAP ONLY, OPTIONS FULLY MAPPED

### 5.1 What is in-hand

**No ROM and no extracted files locally.** From VPWStudio
`FileTableDB/Revenge.txt` (7,657 files) **[FILE]**:

- Fonts: `0001` AkiSmallFont, `0002` AkiLargeFont
- Splash: `0003` Legal, `0004` THQ, `0005` Asmik, `0006` AKI;
  `0009` Title Screen Logo, `000B` Press Start, `0008` green selection box,
  `0007` diamond plating, `000C/0022–0024` Credits BGs + logos
- **Main menu [FILE]:** `009B` Exhibition, `009C` Championship,
  `009D` Special Match, `009E` Costume Change, `009F` Option
- **Options [FILE — the most completely labeled options screen in the family]:**
  `0048` On, `0049` Off, `004A` Easy, `004B` Medium, `004C` Hard,
  `004D` Stereo, `004E` Mono, `004F` Difficulty, `0050` Spirit Meter,
  `0051` Referee, `0052` Realism, `0053` Music, `0054` Sound,
  `0055` Controller Setting, `0056` Score Ranking, `0057` Replay,
  `0058` Player Control Icons
- **Match Options [FILE]:** `006B` Yes, `006C` No, `006D` No Limit,
  `006E–0072` 5/10/30/60/15 Minutes, `0073/0074` 10/20 Counts,
  `0075` Lumberjack, `0076` No, `0077` Lose, `0078` Tag format,
  `0079` No tag format
- Results: `00CC–00CF` 1P–4P headers; scoring categories `00D0–00D9`
  (Striking Move, Ground Attack, Grapple, Flying Attack, Reversal, Special Move,
  Life Bonus, Time Limit, Win Bonus, Finishing Move); Battle Royal results
  `00DA–00E3` (Wins/Losses/Falls/Submissions/TKOs/Ring outs); `00E4` Rank in!
- Championship mode: `00FF–0104` Victory screens (Congratulations! + 5 belts:
  U.S. Heavyweight, Cruiserweight, Tag Team, World Heavyweight, TV Title),
  `0105–010A` Defense screens, `010B` "You've unlocked a secret character"
- HUD: `0227–0232` Timer, `0233–023A` Pinfall (blurred + clear frames),
  `024F–0263` Combo Meter; `00EB` Battle Royal wrestler-count numbers
- Ranking Modes: `00A8` Exhibition, `00AB` Championship, `00B1` Special Match

### 5.2 Revenge theme spec

- **Palette [NEEDS PULLING]:** nothing in-hand. **[FILE]** anchors: "green
  selection box" (file 0008) and "diamond plating" (0007) — the selection
  highlight is green. **[MEMORY]:** nWo black-and-white + WCW red on dark
  backgrounds. No hex to give.
- **Font [FILE]:** same AKI font system.
- **Menu layout [MEMORY]:** AKI vertical list; 5-item main menu **[FILE]**.
- **HUD layout [MEMORY]:** same AKI layout; spirit meter exists and is an
  **options toggle** **[FILE — file 0050]**.
- **Settings/options [FILE]:** Difficulty (Easy/Medium/Hard), Spirit Meter
  on/off, Referee, Realism, Music, Sound (Stereo/Mono), Controller Setting,
  Score Ranking, Replay — the full list above.
- **Accessibility:** none known.
- **Buildability: NOT BUILDABLE from in-hand assets.** Needs a ROM pull +
  extraction. The options/match-options structure is fully specified from
  labels, so the theme's *structure* can be built now; the *art* cannot.

---

## 6. WCW vs nWo: World Tour (N64, 1997) — FILE MAP VIA JAPANESE TWIN ONLY

### 6.1 What is in-hand

**No ROM, no extracted files, and no VPWStudio file table for World Tour
itself.** Its Japanese twin **Virtual Pro Wrestling 64** has a full table
(`FileTableDB/VPW64.txt`, 9,357 files) **[FILE]** — same engine, same UI
system, different roster/branding. World Tour-specific claims below are
therefore **[MEMORY]** unless noted:

- Fonts: `0001` AkiSmallFont, `0002` AkiLargeFont
- **Main menu is ICON-based [FILE — VPW64]:** `0003` Elimination icon,
  `0004` Exhibition icon, `0005` Champion Road icon, `0006` Battle Royal icon,
  `0007` Tournament icon, `0008` League icon, `0009` Wrestler Edit icon,
  `000A` Training icon (unused?), `000B` Option icon — the distinguishing
  feature of the first AKI game: icons, not a text list
- Match icons: `0011` Single, `0012` Tag, `0013` Handicap;
  `0017/0018` Player Control Select (Single/Tag)
- Champion Road group icons `0027–002D` (NSW, EWF, WOU, DAW, ILW, WCW, nWo)
  + group logos `002E–0035` (WCW, NSW, nWo, EWF, WOU, DAW, ILW, Legend, Jr. Heavy)
- `003D` Title Screen, `0048` Game Logo, `004F/0050` Controller icons/buttons,
  `007D/007E` AKI/Asmik logos
- I4 headers: `0059` Mode Select (112×24), `005A` Wrestler Select (128×24),
  `005D` Options (64×24); `000D` Control Tags
- HUD: `0214–021F` Timer, `023C–0246` Combo Meter 1–10 + palette,
  `0247/0248` Referee Pinfall frames 1–2

### 6.2 World Tour theme spec

- **Palette [NEEDS PULLING]:** nothing in-hand. **[MEMORY]:** dark blue/black
  with WCW/nWo branding. No hex to give.
- **Font [FILE — VPW64]:** same AKI font system.
- **Menu layout [FILE — VPW64 / MEMORY — World Tour]:** **icon grid/row**,
  not a vertical text list — the earliest AKI menu style. Modes: Exhibition,
  Champion Road (WCW/nWo story), Battle Royal, Tournament, League, Wrestler
  Edit, Option (+ Elimination as a match type).
- **HUD layout [MEMORY]:** earliest AKI HUD — timer top-center, combo meter;
  no spirit meter in this generation (none in the VPW64 table).
- **Settings/options [MEMORY]:** basic set (difficulty, sound, controller).
  Not verified.
- **Accessibility:** none known.
- **Buildability: NOT BUILDABLE from in-hand assets.** Needs a ROM pull +
  extraction. The VPW64 table is the pull list, and the icon-menu concept is
  the theme's defining feature.

---

## 7. Buildability summary

| Theme | Strings | Fonts | Menu art | HUD art | Layout verified | Verdict |
|---|---|---|---|---|---|---|
| **No Mercy** | ✅ in-hand | ✅ in-hand | ✅ in-hand | ✅ in-hand | Partial (positions MEMORY) | **BUILDABLE NOW** |
| **VPW2** | ✅ in-hand (EN complete) | ❌ needs re-extraction | ❌ needs re-extraction | ⚠️ via No Mercy leftovers | Partial (MEMORY) | **PARTIALLY BUILDABLE** — strings + HUD now; backgrounds/fonts need a re-extract (tools exist) |
| **KoC2** | ⚠️ edit-data only; menu text is TIM2 images | ⚠️ image-based labels | ⚠️ cataloged, not extracted | ❌ no HUD capture in-hand | ✅ menus from screenshots | **MENU THEME BUILDABLE** (from screenshots + graphics.csv); HUD + textures need ISO work |
| **WM2000** | ❌ | ❌ | ❌ | ❌ | ❌ | **NEEDS FULL PULL** (file map exists) |
| **Revenge** | ❌ | ❌ | ❌ | ❌ | Structure only (labels) | **NEEDS FULL PULL** (options structure fully specified) |
| **World Tour** | ❌ | ❌ | ❌ | ❌ | Via VPW64 twin (labels) | **NEEDS FULL PULL** (icon-menu concept specified) |

### Pull list (what to fetch next, in priority order)
1. **VPW2 re-extraction** — highest value: ROM + tools + file map all in-hand;
   recovers 2,146 PNGs incl. 8 menu BGs + fonts + 82 English-redrawn menu
   textures (from the Beta 3 ROM). The Lane D extraction already proved the
   pipeline; it just needs re-running and landing somewhere durable.
2. **KoC2 in-match HUD capture** — one PCSX2 session past the loading screen
   (the local `m3-hybrid-en-match*.png` set never gets into a match), plus
   TIM2 extraction of the menu textures cataloged in `graphics.csv`
   (`tim2_decode.py` exists; encode path is a later phase).
3. **KoC2 full options list** — mine `graphics.csv` label rows or capture the
   Configuration screen's other ~9 categories.
4. **WM2000 / Revenge / World Tour ROM pulls** — same No Mercy tooling
   (file table + akitext + CI4/CI8 decoders) transfers directly; VPWStudio
   tables give the exact file IDs to pull. Revenge's options are already
   fully specified, so its theme structure can be built before art lands.
5. **No Mercy HUD position verification** — confirm meter/timer placement
   against gameplay footage (all art is in-hand; only positions are MEMORY).

### Key source paths (all verified to exist this session)
- No Mercy extraction: `~/workspace/no-mercy-reextract/full-rom/extracted/`
  (`ui/` 41 files, `textures/` 5,036 PNGs, `textures/manifest.json`)
- VPW2 ROM: `~/workspace/grok-declined-items/lane-jp-sourcing/vpw2-rom/`
- VPW2 catalogue: `~/workspace/grok-declined-items/lane-jp-sourcing/vpw2/FILE-TABLE-CATALOGUE.md`
- VPW2 English: `~/workspace/vpw2-english-complete/` (text dumps in `work/`,
  patched ROM + zip at top level, completion tables on western-heart branch
  `muse/vpw2-english-complete`)
- VPWStudio file tables (all six N64 games):
  `~/workspace/koc2-vpw2-moveside/sources/aki/github/VPWStudio/VPWStudio/VPWStudio/FileTableDB/`
  (`VPW2.txt` 13,090 / `NoMercy.txt` / `Revenge.txt` 7,657 / `WM2K-J.txt` 6,587 /
  `VPW64.txt` 9,357)
- AKI-Club tools (akitext/akiarc/menubg/vpw2-decomp):
  `~/workspace/koc2-vpw2-moveside/sources/aki/github/`
- KoC2 strings + docs: `~/workspace/koc2-english/data/koc2-strings.json`,
  `~/workspace/koc2-english/docs/TEARDOWN.md`,
  screenshots `~/workspace/koc2-english/pcsx2/shots/` (138 PNGs)
- KoC2 English patch (kactusken, MIT):
  `~/workspace/koc2-vpw2-moveside/sources/koc2/github-kactusken/`
  (`translation/graphics.csv` 10,254 rows, `translation/text/*.txt`,
  `docs/screenshots/` 16 PNGs)
- Western-heart teardown (via GitHub API): `mhvnsnt/western-heart`
  `teardown/wwf-no-mercy/TEARDOWN.md` (no UI section — files are the source)
