# UI Inventory — MDickie + Indies

**Program:** Bannon UI pull — wire every game's UI/HUD/menus into Bannon as swappable themes
**Date:** 2026-11-20
**Games covered:** Wrestling MPire 2008 · Wrestling Encore · Hard Time · Wrestling Empire (modern) · UVPW · Neckbreaker · Fire Pro Wrestling World/Returns · Casual Pro Wrestling · TRAUMA Pro Wrestling
**Scope:** inventory + theme specs only. No engine code. No git.

## Verification legend

- **FILE-VERIFIED** — read directly from a file in the workspace (Blitz3D source, research doc, or fetched official manual). Path + line/function cited.
- **WEB-VERIFIED** — read from a live web source during this pass (official manual PDF, official manual site, reviews). URL cited.
- **FROM-MEMORY** — general knowledge, not verified against a file or page in this pass. Treat as a placeholder until checked against screenshots.

---

## 0. What the MDickie source tree actually contains

**Base path:** `~/workspace/godwithin-sources/sources/mdickie/extracted/games/`

28 games of complete released Blitz3D source. The wrestling/life-sim games relevant here:

| Dir | Game | Menus.bb | Notes |
|---|---|---|---|
| `wm2008ce/` | Wrestling MPire 2008 (Community Edition) | 2,603 lines | Richest UI source in the tree |
| `wm2008me/` | Wrestling MPire 2008 (Mike's Edition?) | 2,815 lines | Variant of the above |
| `wencore/` | Wrestling Encore | 2,043 lines | Two menu colour themes built in |
| `remix_ce/` / `remix_me/` | Wrestling MPire Remix | 2,674 / 2,883 lines | Same font stack as WM2008 |
| `hardtime/` | Hard Time | 730 lines | Prison life-sim HUD |
| `bmpire/` | Booking MPire | MENUS.BB | Booker sim (not read in detail this pass) |

**What is NOT in the tree (FILE-VERIFIED by `find`):**

- **Zero image assets** — no `.png`/`.jpg`/`.bmp` anywhere in the extracted tree. The code references `Graphics/Background.png`, `Graphics/Logo01-03.png`, `Graphics/Menus/Menu01-08.png`, `Graphics/Menus/Blackout01-02.png`, `Graphics/Menus/Portrait.png`, `Graphics/Menus/Stat01-11.png`, `Graphics/Menus/Scroll01-04.png`, `Graphics/Cursor01.png`, `Graphics/Camera.png`, `Graphics/Clock.png`, `Graphics/Versus.png`, `Graphics/Face.png`, `Graphics/Heel.png`, `Graphics/Crown.png`, `Graphics/Cup.png`, `Graphics/Injured.png`, `Graphics/Vacant.png`, `Graphics/Training.png`, fed/arena/belt/news graphics — **none of these files are in hand**. Menu box art, backgrounds and logos must be recreated from screenshots or pulled from a game install.
- **Zero font files** — no `.ttf` in the tree. Font *names* are in the code (see per-game specs); several are bundled game fonts (`Comic Book Normal.ttf`, `Kristen ITC.ttf`, `Digital Readout Upright.ttf`) that are not system fonts and would need sourcing or substitution. `Verdana`, `Tahoma`, `Times New Roman` are system fonts.
- **Wrestling Empire (the modern game, 2021) source is NOT released and NOT in the tree.** Its UI below comes from the official manual (web) only.
- All MDickie games design at **800×600** and scale via `rX#()`/`rY#()` helpers. All coordinates in this doc are design-space (800×600) unless noted.

**Shared MDickie menu DNA (FILE-VERIFIED, all games):** 30 fps menu timer (`CreateTimer(30)`); `foc` focus index with wrap-around; arrow keys / d-pad move focus, left/right change values; Enter / joy button / mouse-click confirms; Esc goes back; `keytim` input-repeat debounce; F12 screenshot (`Screenshot()`); menu sounds `sMenuBrowse` / `sMenuSelect` / `sMenuGo` / `sMenuBack` / `sVoid`; `DrawOption()` draws a menu row as an image box + outlined text; `SqueezeFont()` shrinks the font until the label fits the box; mouse hover sets focus via hotspot rects.

---
## 1. Wrestling MPire 2008 (wm2008ce) — the flagship MDickie theme

Source: `~/workspace/godwithin-sources/sources/mdickie/extracted/games/wm2008ce/`. All claims FILE-VERIFIED.

### 1.1 Fonts

`Values.bb:455-472` (`LoadImages()`):

| Use | Font | Sizes |
|---|---|---|
| Menus / HUD names | `Comic Book Normal.ttf` | 17 sizes, 8pt–40pt step 2 (`font(0..16)`) |
| News / promos / headlines | `Times New Roman`, bold | 15pt–45pt step 3 (`fontNews(1..11)`); `fontNews(0)` = 12pt regular; comment in code: "3=news, 8=promo, 10=headline" |
| Stats / numbers | `Tahoma.ttf` | 13 regular; 16/20/24/28/32/36 bold (`fontStat(0..6)`) |

### 1.2 Palette (RGB from code → hex)

| Element | RGB | Hex | Source |
|---|---|---|---|
| Menu text, inactive | 200,200,200 | `#C8C8C8` | `Menus.bb:2090` (`DrawOption`) |
| Menu text, focused | 255,255,255 | `#FFFFFF` | `Menus.bb:2091` |
| Text outline | 0,0,0 | `#000000` | everywhere (`Outline()` first 3 args) |
| Health bar background | 225,0,0 | `#E10000` | `Gameplay.bb:1343` (`DrawMeter`) |
| Health bar border | 125,0,0 | `#7D0000` | `Gameplay.bb:1347` |
| Health fill | 0,225,0 | `#00E100` | `Gameplay.bb:1351` |
| Health fill border | 0,125,0 | `#007D00` | `Gameplay.bb:1355` |
| Injured health fill (flashing) | Rnd(130–220),0,0 | `#820000`–`#DC0000` | `Gameplay.bb:1350` |
| Heat/momentum bar background | 140,140,140 | `#8C8C8C` | `Gameplay.bb:1357` |
| Heat bar border | 70,70,70 | `#464646` | `Gameplay.bb:1360` |
| Heat fill | 255,255,0 | `#FFFF00` | `Gameplay.bb:1363` |
| Heat fill, special ready (flashing) | 255,Rnd(150–250),0 | `#FF9600`–`#FFFA00` | `Gameplay.bb:1363` |
| Heat fill border | 125,85,5 | `#7D5505` | `Gameplay.bb:1365` |
| Player 1 highlight | 200,0,0 | `#C80000` | `Menus.bb:1279` |
| Player 2 highlight | 0,0,200 | `#0000C8` | `Menus.bb:1280` |
| Player 3 highlight | 175,0,175 | `#AF00AF` | `Menus.bb:1281` |
| Enemy relationship | 225,0,0 | `#E10000` | `Menus.bb:1282` |
| Friend relationship | 0,225,0 | `#00E100` | `Menus.bb:1283` |
| Clone marker | 255,245,0 | `#FFF500` | `Menus.bb:1286` |
| Training (in progress) | 50,120,250 | `#3278FA` | `Menus.bb:1295` |
| Training border | 5,70,190 | `#0546BE` | `Menus.bb:1297` |
| Selected-box glow | 255,240,100 | `#FFF064` | `Menus.bb:1364` |
| Commentary rope lines | 255,25,25 / 190,190,190 / 35,90,220 | `#FF1919` / `#BEBEBE` / `#235ADC` | `Gameplay.bb:1197-1202` |
| Commentary suffix (gold flash) | 255,Rnd(175–225),100 | `#FFAF64`–`#FFE164` | `Gameplay.bb:1218` |
| Stat box, focused (cat ≤9) bg/border | 150,150,185 / 230,90,85 | `#9696B9` / `#E65A55` | `Menus.bb:2226-2233` |
| Stat box, unfocused (cat ≤9) bg/border | 115,115,135 / 170,70,55 | `#737387` / `#AA4637` | `Menus.bb:2228-2234` |
| Stat box, focused (cat >9) bg/border | 100,100,100 / 230,230,230 | `#646464` / `#E6E6E6` | `Menus.bb:2227-2233` |
| Stat box, unfocused (cat >9) bg/border | 50,50,50 / 180,180,180 | `#323232` / `#B4B4B4` | `Menus.bb:2229-2234` |
| Version text | 100,100,100 | `#646464` | `Credits.bb` (`MainMenu`) |
| Credits headings gradient | 255,250,50 → 205,10,0 | `#FFFA32` → `#CD0A00` | `Credits.bb:252+` (yellow fades to red down the scroll) |
| Mask/transparent colour on all sprites | 255,0,255 | `#FF00FF` | `Values.bb` (`MaskImage` calls) |

### 1.3 Main menu

`Credits.bb:252` (`MainMenu()`). Full-screen background image (`gBackground`, stretched to screen), logo `gLogo(1)` at (400,135), 8 centred solo options starting y=290, 35px spacing (40px before EDITOR/DISPLAY/CREDITS groups):

1. CAREER → screen 10 (career) · 2. TOURNAMENT → screen 10 agenda 11 · 3. EXHIBITION → screen 10 · 4. EDITOR → screen 10 agenda 1 · 5. PREFERENCES → screen 2 · 6. DISPLAY → screen 3 · 7. CREDITS → screen 7 · 8. `<<< EXIT <<<` at y=560. Version string `v1.999` in grey `font(2)` at logo +165,+62. Custom cursor image `gCursor` follows the mouse.

### 1.4 Options / settings

**Preferences** — `Menus.bb:8` (`Options()`), 13 rows from y=140, 32px spacing, twin-box layout (label left, value right, `DrawOption` with `scriptA$`/`scriptB$`):

| # | Option | Values (from `Texts.bb`) |
|---|---|---|
| 1 | CPU Level | Extremely Easy / Very Easy / Easy / Average / Hard / Very Hard / Extremely Hard (0–6) |
| 2 | Training System | 0–3 (`textTrainLevel$`) |
| 3 | Match Length | Short / Average / Long (1–3) |
| 4 | Game Speed | Normal / Swift / Fast / Turbo! (1–4) |
| 5 | Entrances | Never Used / Only In Small Matches / … (0–2) |
| 6 | Referees | 0–3 · 7. Managers 0–3 · 8. Interferences 0–3 |
| 9 | Eliminations | 0–2 · 10. Tag Control 0–2 (wraps) |
| 11 | REDEFINE KEYS → screen 4 · 12. REDEFINE GAMEPAD → screen 5 · 13. `<<< SAVE & EXIT <<<` | |

**Display options** — `Menus.bb:138` (`DisplayOptions()`), 12 rows from y=150: Game Resolution (6 presets), Menu Resolution, Default Camera (34 cameras!), Fog Effect (on/off), Arena Detail (0–2), Career Content (0–2), Particle FX (0–2), Shadows (0–2), Gore (0–4), Health Meters (0–2 — **this is the HUD on/off/density toggle**), Character Selection (list/grid), `<<< SAVE & EXIT <<<`.

**Redefine Keys / Gamepad** — `Menus.bb:271/378`: per-action key/button capture (`AssignKey`/`AssignButton`, `Menus.bb:2153/2167`); Esc cancels, keeps current binding.

**Accessibility (such as it is):** no dedicated accessibility menu. Closest features: full key/gamepad remapping; Health Meters toggle (HUD density); Gore slider (0–4, content control); Fog/Particles/Shadows toggles (visual-load reduction); resolution options. No colour-blind mode, no text-size option, no subtitle toggle in this game (subtitles exist in WEncore — see §2).

### 1.5 Match setup flow

`SelectSlot()` (`Menus.bb:484`, save slots with photo frames: black/red/black nested rects) → `SelectRoster()` (`Menus.bb:650`, 11-fed roster pick) → `SelectCharacter()` (`Menus.bb:891`, grid or list per `optGrid`, name boxes with per-player colour chips, relationship colouring, health bars, rank-scaled news font) → `MatchSetup()` (`Menus.bb:1522`) → `GimmickSetup()` (`Menus.bb:1683`) → `ArenaSetup()` (`Menus.bb:1905`, arena preview rect at (400,306) 200×100).

### 1.6 In-match HUD

`Gameplay.bb:1227` (`DisplayMeters()`) + `Gameplay.bb:1327` (`DrawMeter()`):

- **Health meters:** top of screen, base y=30, 35px row spacing. Layout adapts to headcount: 1 wrestler centred (400); 2 at x=250/550; 3–5 at 200/400/600; 4+ at 115/305/495/685, second row at y=65. Teams split left (x=280/110) / right (x=520/690). Max 8 individual / 5 per team.
- **Each meter:** name in squeezed Comic Book font above the bar (white; light blue 200,200,255 if it's the human player's character during `controlTim`; dimmed ×¾ if not the legal man); 100×8 health bar (red bg, green fill, % of `5000 × optLength`); 100×3 heat/momentum bar directly beneath (grey bg, yellow fill; flashes orange when special is ready); crown icon (`gCrown`) above the leader in falls/elimination matches; falls count / out-count in Tahoma 20 (`fontStat(2)`) at x+54 (light blue for falls, light red 255,200,200 for count-outs); **portrait photo** of the wrestler revealed from the bottom under the bar (`DrawImageRect charPhoto`, reveal tied to head position).
- **Commentary ticker:** `Gameplay.bb:1186` (`DisplayCommentary()`), bottom-left at (62, screenH−30): fed logo `gLogo(3)` + three "rope" lines (red/silver/blue) that wipe in left-to-right as the message types out character-by-character, white main text + grey affix + gold suffix. When paused it reads `Paused (Press 'P' to resume play)`.
- **Match clock:** no separate on-screen clock widget in WM2008 — time is tracked internally (`matchTim`, `matchMins`/`matchSecs`) and surfaced via commentary/falls text. (WEncore *does* draw a clock — see §2.5.)
- **No stamina bar.** No finisher queue widget. No damage-location display.

### 1.7 Editor / profile screens

`DrawStatBox()` (`Menus.bb:2223`): 26×26 stat boxes, colour-coded by category (≤9 = warm red-brown theme, >9 = grey theme), yellow `#FFF064` border when a sub-value is focused. `DrawProfile()` (`Menus.bb:2265`): full character profile card. `DisplayBelts()` (`Menus.bb:2389`), `DrawFedProfile()` (`Menus.bb:2403`). Editor proper in `Editor.bb` (not read in detail this pass — same `DrawOption`/`DrawStatBox` vocabulary).

### 1.8 What's in source vs what needs screenshots

- **In source:** every colour, font, size, coordinate, option list, HUD layout rule, navigation rule.
- **Needs screenshots / asset pull:** the actual look of `Menu01-08.png` boxes (rounded? bevelled? what colour?), `Background.png`, the three logos, `Portrait.png` frame, `Stat01-11.png` headers, `Scroll01-04.png`, cursor, crown, face/heel icons — all referenced, none in the tree. The `gMenu` box art is the single biggest visual unknown: `DrawOption` draws `gMenu(1)`/`gMenu(2)` for solo boxes and `gMenu(3)`/`gMenu(4)` for twin boxes (highlighted/unhighlighted), `gMenu(5)`/`gMenu(6)` for reduced-size boxes — but their pixels are unknown.

### THEME SPEC — Wrestling MPire 2008

- **Palette:** black-outlined white `#FFFFFF` / grey `#C8C8C8` comic text on image boxes; HUD green `#00E100` health on red `#E10000`, yellow `#FFFF00` heat; accents gold `#FFF064`, red `#E10000`, blue `#0000C8`, purple `#AF00AF`.
- **Fonts:** Comic Book Normal (menus/HUD), Times New Roman Bold (news/promos), Tahoma (stats).
- **Menu layout:** centred vertical stack, 800×600 design space, twin label/value boxes for settings, `<<< SAVE & EXIT <<<` footer at y=560, logo top-centre.
- **HUD layout:** top-centre adaptive meter grid (name + 100×8 health + 100×3 heat + photo); bottom-left typewriter commentary ticker with tricolour rope wipe.
- **Settings structure:** Preferences (10 gameplay + keys/pad) / Display (11 video/content incl. Health Meters + Gore) / Redefine Keys / Redefine Gamepad.
- **Accessibility:** remapping + HUD-density + gore + visual-FX toggles only; no colour-blind/text-size/subtitle options.
- **Backing files:** `wm2008ce/Menus.bb`, `wm2008ce/Gameplay.bb:1186-1400`, `wm2008ce/Values.bb:418-530`, `wm2008ce/Texts.bb:116-144`, `wm2008ce/Credits.bb:252+`.

---
## 2. Wrestling Encore (wencore) — the two-theme game

Source: `~/workspace/godwithin-sources/sources/mdickie/extracted/games/wencore/`. All claims FILE-VERIFIED.

### 2.1 Fonts

`Values.bb` (`LoadImages`): main font is **Verdana** — 12 regular, 15 bold, 20, 28, 36, 36 italic, 48 (`font(0..6)`). News font **Times New Roman** bold 12/15/20/45 (`fontNews(0..3)`). No Tahoma stat font; numbers use Verdana bold.

### 2.2 The built-in menu theme switch — `optMenu`

`Values.bb:94`: `Global optSound=1,optSubtitles=1,optMenu=0 ;0=MPire, 1=Encore`. This is a genuine in-game theme toggle — two complete colour schemes for the same `DrawOption()` (`Menus.bb:1616`):

| Element | Theme 0 "MPire" (light) | Theme 1 "Encore" (dark) |
|---|---|---|
| Active label (outline / fill) | 190,190,190 / 200,0,0 → `#BEBEBE` / `#C80000` | 100,0,0 / 255,255,130 → `#640000` / `#FFFF82` |
| Active value | 190,190,190 / 75,75,75 → `#BEBEBE` / `#4B4B4B` | 0,0,120 / 255,255,255 → `#000078` / `#FFFFFF` |
| Inactive label | 120,120,120 / 100,0,0 → `#787878` / `#640000` | 20,0,0 / 150,120,80 → `#140000` / `#967850` |
| Inactive value | 120,120,120 / 0,0,0 → `#787878` / `#000000` | 0,0,20 / 140,140,140 → `#000014` / `#8C8C8C` |

Note the inversion: MPire theme = dark-red text with light-grey outline (light boxes); Encore theme = pale-yellow/white text with dark-red/navy outline (dark boxes). `DrawOption` also takes `style` (0=solo, 1=duel) and `size` (0=normal, 2=reduced) parameters — box images `gMenu(1+size)`/`gMenu(2+size)` solo, `gMenu(5+size)`/`gMenu(6+size)` duel. `SqueezeFont()` here is simpler: Verdana 15 bold, dropping to 12 if the label exceeds the width (`Menus.bb:1690`).

### 2.3 Options

`Menus.bb:8` (`Options()`): CPU Level, Match Length, Game Speed, Referees, Managers, Interferences, Eliminated Wrestlers, Tag Control, then DISPLAY OPTIONS / REDEFINE KEYS / REDEFINE GAMEPAD / `<<< SAVE & EXIT <<<` (y=550). `DisplayOptions()` (`Menus.bb:145`) includes Game/Menu Resolution and the same Fog/Detail/Content/FX/Shadows/Gore/Meters/Grid family as WM2008. **Subtitles toggle exists here** (`optSubtitles`, `Values.bb:94`) — the only MDickie game in this pass with one. Sound toggle (`optSound`) also present.

### 2.4 Menu structure

Same screen-number system as WM2008: `MatchSetup()` (`Menus.bb:531`), `GimmickSetup()` (693), `ArenaSetup()` (896), `SelectRoster()` (1026), `SelectCharacter()` (1301). `DrawProfile()` (1696), `DrawFedProfile()` (1799), `GetStatColour()` (1858), `ChampLogic()` (1951). Editor warnings inline in `DrawOption` (e.g. "(This value is beyond your control)", "(Not available at school)").

### 2.5 In-match HUD — NO health meters

**FILE-VERIFIED absence:** there is no `DisplayMeters()`/`DrawMeter()` in wencore — grep for meter/health display drawing finds nothing. Health exists internally (`pHealth`, `pHP`, `pDT` in `Anims.bb`/`Attacks.bb`) but is expressed through behaviour (tired animations at `pHealth <= optTired`, `Anims.bb:226`) rather than bars. What *is* drawn in-match (`Gameplay.bb:504-605`):

- Fed logo bottom-left (56,571) when not in match state 2.
- Belt + winner name top-centre (400,80) in flashing gold (255, Rnd(130–230), 100 → `#FF82xx64`–`#FFE664`).
- **Match clock bottom-centre (400,580):** `matchMins + " : " + Dig$(matchSecs,10)`, colour shifts by time (r,g,b computed just above — red as the limit approaches).
- Leader/falls status lines under the clock ("X is leading with N falls…", "N Vs N", "N Wrestlers Remaining") in dark-gold outline (100,50,0) / pale gold fill (255,200,100 → `#FFC864`).
- Marquee/ticker text (`marScript$`) scrolling across.
- Camera indicator top-left: `gCamera` icon at (55,40) + camera name in blue-grey (outline 0,0,150 / fill 195,195,230 → `#C3C3E6`) + green status line (20,50,20 / 150,180,120 → `#96B478`); "(Press TAB to assume control)" in grey (140,140,140) when spectating.
- Debug coordinate readout exists in code (`Outline("pX#: "…)` at 100,50) — presumably dev-only.

### THEME SPEC — Wrestling Encore

- **Palette:** two switchable schemes — MPire light (dark-red `#C80000` text, grey `#BEBEBE` outline) / Encore dark (pale-yellow `#FFFF82` / white text, dark-red `#640000` / navy `#000078` outline). Gold `#FFC864` for match-status text; blue-grey `#C3C3E6` for camera UI.
- **Fonts:** Verdana (everything), Times New Roman Bold (news).
- **Menu layout:** same centred-stack vocabulary as WM2008; duel boxes split label/value at ±87px (`ranger`); reduced-size variant for dense screens.
- **HUD layout:** deliberately minimal — logo + clock + status lines only, NO health bars. The "no-HUD" ancestor of Fire Pro's approach.
- **Settings structure:** as WM2008, plus sound + subtitles toggles.
- **Accessibility:** subtitles toggle (unique in this set), full remapping, sound toggle.
- **Backing files:** `wencore/Menus.bb` (esp. 1616-1695), `wencore/Values.bb:94`, `wencore/Gameplay.bb:504-605`.

---

## 3. Hard Time (hardtime) — prison life-sim HUD

Source: `~/workspace/godwithin-sources/sources/mdickie/extracted/games/hardtime/`. All claims FILE-VERIFIED.

### 3.1 Fonts

`Values.bb` (`LoadImages`): main font **Kristen ITC** (handwritten/comic style) 13/16/20/24/36/42/48 (`font(0..6)`); **Digital Readout Upright** 26 bold for the clock (`fontClock`); **Small Fonts** 16 for the computer/file screen (`fontComputer`); **Times New Roman** 32 bold for money (`fontMoney`); **Verdana** 15 bold for stat numbers (`fontNumber`).

### 3.2 Palette

| Element | RGB | Hex | Source |
|---|---|---|---|
| Menu text, inactive | 135,135,135 | `#878787` | `Menus.bb:578` (`DrawOption`) |
| Menu text, focused | 255,255,255 | `#FFFFFF` | `Menus.bb:578` |
| Text outline | 0,0,0 | `#000000` | `Menus.bb:578` |
| Money, normal | 230,250,130 | `#E6FA82` | `Gameplay.bb:729` (`DisplayStatus`) |
| Money, negative | 220,100,100 | `#DC6464` | `Gameplay.bb:729` |
| Money, gaining | 255,230,100 | `#FFE664` | `Gameplay.bb:729` |
| Health bar bg | 150,80,75 | `#96504B` | `Gameplay.bb:729` |
| Health bar border | 130,0,0 | `#820000` | `Gameplay.bb:729` |
| Health fill | 90,200,50 | `#5AC832` | `Gameplay.bb:729` |
| Health fill border | 0,130,0 | `#008200` | `Gameplay.bb:729` |
| Injured fill (flashing) | Rnd(130–220),0,0 | `#820000`–`#DC0000` | `Gameplay.bb:729` |
| Happiness fill | 220,210,35 | `#DCD223` | `Gameplay.bb:729` |
| Happiness border | 130,120,0 | `#827800` | `Gameplay.bb:729` |
| Clock digits | 200,50,50 | `#C83232` | `Gameplay.bb:780` (`DisplayTime`) |
| Clock digits, urgent | 255,0,0 | `#FF0000` | `Gameplay.bb:780` |
| File screen labels | 0,255,130 | `#00FF82` | `Gameplay.bb:804` (`DisplayFile`) |
| File screen values | 160,255,200 | `#A0FFC8` | `Gameplay.bb:804` |

### 3.3 Main menu & options

`Menus.bb:8` (`MainMenu()`): tiled background (`TileImage gTile` — not a stretched image), logo halves centre (`DrawMainLogo`, 568), MDickie logo at (400,515), 4 options: PLAY (75) / OPTIONS (130) / CREDITS (185) / `<<< EXIT <<<` (415). Version string `Version 1.x` in dark grey (20,20,20) at logo +310,+20.

`Menus.bb:76` (`Options()`), 9 rows from y=120, 53px spacing: Resolution (5 presets), Population ("N Characters", 40–100 step 5), Fog Effect, Shadows, Particle FX, Gore (0–3), REDEFINE KEYS, REDEFINE GAMEPAD, `<<< BACK <<<`. Note: no separate Display screen — resolution lives in the single Options screen. `SlotSelect()` (380) and `EditSelect()` (490) follow. `DisplayMap()` (662) draws the prison map on loading screens.

### 3.4 In-match HUD (life-sim status cluster)

`DisplayStatus()` (`Gameplay.bb:729`): money icon + amount in big Times New Roman; **health bar** 200×10 (green fill, `charHealth × 2` px, icon `gHealth` at left); **happiness bar** 200×10 directly below (yellow fill, icon `gHappiness`); four attribute readouts around the bars — Strength / Agility / Intelligence / Reputation as `%` numbers in Verdana bold, coloured by `GetStatColour()` (green/red by trend). `DisplayTime()` (`Gameplay.bb:780`): digital clock `HH:MM` in Digital Readout font (red, flashing bright red when the schedule timer is active) + sentence days remaining below ("Days" + number). `DisplayFile()` (`Gameplay.bb:804`): the green-on-black terminal dossier — mugshot photo (or `gPhoto` placeholder) with black frame, FILE / NAME / AREA lines, then context-sensitive data by location: medical ward shows HEALTH/STRENGTH/AGILITY, psychiatrist shows HAPPINESS/INTELLIGENCE/REPUTATION, warden's office shows SENTENCE/CRIME/GANG. Labels `#00FF82`, values `#A0FFC8`, `Small Fonts`, divider line (0,255,130).

### THEME SPEC — Hard Time

- **Palette:** handwritten-menu greys (`#878787`→`#FFFFFF` on black outline) + money lime `#E6FA82` + health green `#5AC832` + happiness yellow `#DCD223` + terminal green `#00FF82`/`#A0FFC8` + clock red `#C83232`.
- **Fonts:** Kristen ITC (menus), Digital Readout Upright (clock), Small Fonts (terminal), Times New Roman Bold (money), Verdana Bold (numbers).
- **Menu layout:** tiled background, logo-centre, sparse 4-item main menu with a big gap before EXIT; single-screen options, 53px rows.
- **HUD layout:** status cluster (money + 2× 200px bars + 4 attribute %) + digital clock + sentence counter; dossier screen is a full green-terminal panel.
- **Settings structure:** one Options screen (Resolution, Population, Fog, Shadows, FX, Gore, keys, pad). No subtitles/HUD-density toggles.
- **Accessibility:** remapping only, plus Gore slider. No text-size/colour-blind options.
- **Backing files:** `hardtime/Menus.bb` (esp. 8-183, 568-610), `hardtime/Gameplay.bb:729-860`, `hardtime/Values.bb` (fonts).

---

## 4. Wrestling Empire (modern, 2021) — manual-verified, NO source in hand

**Source status:** NOT in the released-source tree. Everything below is WEB-VERIFIED from the official instruction manual (MDickie, Wrestling Empire v1.8.0, `http://mdickie.com/guides/wempire.pdf`, fetched 2026-11-20) plus a fan guide (`page.genspark.site` Wrestling Empire Ultimate Guide, iOS). No hex colours are documented anywhere found — palette is descriptive only; screenshots needed.

### 4.1 Menu system (manual, "Menus" §)

- **Touch/mouse-first:** any option tappable directly; tap either side of a value to change it. Controller: directions highlight, face buttons change value, back button goes back (may be reversed on some controllers). **Tabbed screens:** L/R shoulder buttons browse tabs. Any controller can become "host" at any moment with its input. On PC, using a controller hides the mouse cursor until clicked.
- **Controllers screen:** appears automatically on first boot with a controller; pick Xbox vs PlayStation button maps; saved; re-accessible from the "Cast" tab of options or by pressing C at the titles. "Calibration" option maps unrecognised controllers.
- **Resolutions:** starts fullscreen/high-res by default; CTRL+W or ALT+ENTER toggles windowed at any moment.
- **Character selection:** highlight a name box once to investigate, press again to choose. Shoulder buttons (or clicking either side of the logo) browse all **11 rosters**. Re-rank by name/health/contract/any stat. Hold over a slot until "unplugged" to swap characters. **Colour coding (manual, verbatim): green = Face, purple = Heel, pink = female, black = non-wrestler.** Some characters locked until encountered in career mode.
- **Casting ("Cast" screen):** + icon/button adds a random character, − removes one; hold either for the hand-pick screen. Real-time 3D setup: tap a character to replace them; hold + direction to reposition. Inside ring = wrestler; outside = secondary role (e.g. announcer top-right); rear centre = referee. In team matches, left/right of centre = teams. Drop one cast member over another to swap.
- **Scripting:** swipe from one character to another to set who starts a conversation vs who receives it.
- **Multiplayer ("Play" screen):** each controller picks a character with directions + any button except back; back cancels. Controllers can join mid-match with + (random character, changeable by holding one shoulder trigger + pressing the other). Re-pressing "Play" lets you watch instead of participating.
- **Editing:** colour-palette screens (costume/ring editor) — navigate left (or click) to change the colour of the last material touched; Copy/Paste colour via commands or shoulder triggers; swipe the model or right stick to rotate preview. **3 outfits per character** — select from the "Costumes" home page first; re-select a tab (or back button) to return to its home page; hold over an arrow (or shoulder trigger) to clone a costume.
- **Promotion Editor:** unlocked by taking a promotion to top ratings (golden pen) or winning every title everywhere; change brand name, territory & background colour (palette), belt names and colours.
- **Universes:** restore default universe / back up / restore a backed-up universe between careers (must press TWICE to confirm); change "Era" (year offset, title histories adjust); Aging on/off.
- **Save Data:** `Save.bytes` — PC `%User%\AppData\LocalLow\MDickie\Wrestling Empire\Save.bytes`; Android `InternalStorage/Android/data/com.MDickie.WrestlingEmpire/files/Save.bytes`.
- **Pause menu:** only shows options relevant to the current mode (manual v-history note). Control guides only in tutorials.

### 4.2 In-match HUD (manual + fan guide)

- **Health meter:** red bar under the wrestler's name (fan guide: "The red bar under your wrestler's name shows current health. When it's depleted, you're vulnerable to pins and submissions."). Tap either side of the health meter to switch which character you control.
- **Adrenaline meter:** "the thinner yellow meter under a wrestler's health indicates how much positive momentum they have" (manual, "Adrenaline" §). When full → "adrenaline rush": +10% stronger in every respect; next move is a special/finisher or a stronger version of an existing move.
- **Spirit meter (roaming mode):** yellow meter = mental health; high spirit can trigger an adrenaline rush, low spirit risks a nervous breakdown (fan guide).
- **Match rating:** 5-star rating, top-right of screen (fan guide), toggleable in amount/detail via the "Display" options tab or by tapping it in-game (manual, "Entertainment" §). Rating rises with actions/dramatic moments (scaled by combined Popularity) and decays over time. Factor icons: **Skull** = hardcore violence seen (fills solid = diminishing returns from weapons, audience desensitised; drains if you wrestle clean); **Clock** = audience patience (hands approach midnight as boredom grows; no boredom in the final minute of a time limit); **Chemistry** = Face (green meters) vs Heel (purple meters) conflict, enflamed by rivalries; **Balance** = how close the contest is (one-sided squashes bore the crowd).
- **Touch controls (mobile):** virtual joystick left (double-tap to dash); buttons A (attack), G (grapple/release), R (run), P (pick-up/drop); right stick / Taunt button (taunt/pin/referee); L/R switch focus. Control size adjustable under Display options (fan guide).
- **Money display:** career HUD shows cash (e.g. $52,955 seen in footage summaries).

### 4.3 Colours — descriptive only (needs screenshots)

Face green / Heel purple / female pink / non-wrestler black (character coding, manual-verified). Health red, adrenaline yellow (manual-verified). No hex values published anywhere found. FROM-MEMORY: the game's menus use the classic MDickie light-box style with a blue-grey tint; do not build a palette from that — pull screenshots from the Steam page / gameplay video first.

### THEME SPEC — Wrestling Empire (modern)

- **Palette:** red health / yellow adrenaline / green Face / purple Heel / pink female / black non-wrestler. **Hexes unknown — screenshots required.**
- **Fonts:** unknown (no source, no manual mention). FROM-MEMORY: a rounded sans similar to the mobile-era MDickie look; verify from screenshots.
- **Menu layout:** tabbed, touch-first; tap-to-select, tap-sides-to-change-value; 11-roster character select with investigate-then-confirm; 3D drag-and-drop casting screen; colour-palette editors with copy/paste.
- **HUD layout:** name + red health + thin yellow adrenaline per wrestler; 5-star rating top-right with Skull/Clock/Chemistry/Balance factor icons; spirit meter in roam mode.
- **Settings structure:** Options tabs incl. Cast (controller setup/calibration), Display (HUD detail, control size, performance tone-downs), Universe (restore/backup/era/aging), Mods tab (PC, per Steam Workshop pages).
- **Accessibility:** controller calibration + remappable inputs; adjustable touch-control size; HUD-detail toggle; no documented colour-blind/text-size/subtitle options.
- **Backing files:** none local. Web: `http://mdickie.com/guides/wempire.pdf` (official manual v1.8.0); fan guide `https://page.genspark.site/page/toolu_01FmVNvSbYVPd2S8YU8zCCmp/wrestling_empire_guide.html`.
- **Gap:** no source, no palette hexes, no font names. Next pull: Steam store screenshots + gameplay captures; the game is a paid Steam title (app id not recorded here — look up before pulling).

---
## 5. Ultra Violence Pro Wrestling (UVPW) — docs/video only, NO public game files

**Source status (FILE-VERIFIED):** `~/workspace/uvpw-reverse-engineering/FILE_HUNT_LOG.md` (2026-11-19): "No files exist anywhere public for either game. No build, demo, alpha, beta, asset pack, source code, or leaked file… was found on any source checked — 30+ distinct sources." `files/` is intentionally empty. A private Steam build exists (Gackdaw, Dec 25 2025) but has never been shared; Mars has contacted Gackdaw, no files delivered. **Every UI claim below comes from interview transcripts / video descriptions in the research docs — no UI code, no screenshots in hand, no hex colours.**

Sources: `UVPW_DESIGN.md` §§6–9, 11, 15; `UVPW_RESEARCH.md` §§A.1–A.2, A.9; transcripts in `sources/transcripts/` (esp. `kq_transcript.txt` — Kenny Bomb reaction to the SmackTalks Sep 2021 reveal; `dre41_2_transcript.txt`).

### 5.1 In-match HUD (SmackTalks Sep 2021 reveal, via Kenny Bomb transcript)

- **Red bar = health; blue bar = stamina** — "the Red Bar indicates the player's Health with the blue bar being a stamina bar that you'll see drain when performing moves." Stamina is GAS-based (Gackdaw tweets Jun 8 2025, "gameplay attributes for stamina based stuff"); down-state duration is stamina/health-driven (Dec 2025).
- **Yellow reversal meter, five segments** — each successful reversal uses one slot; slots refill over time; performing moves speeds the refill (WWE 2K-like). Corner grapples show a brief counter-button window.
- **Combo/XP scoring (Tony Hawk model):** moves earn XP; combos of moves + taunts build multipliers — examples shown ×2, ×3, ×5; one combo totalling **7,537 XP × 5**; confirmed on-screen strings "386 X 2" and "+100 PERFECT COUNTER". Counter timing bonus: more XP for countering near the END of the window (Gears-of-War active-reload style). Weapon bonuses: 2,000 XP for "The Razzle Dazzle"; even more if light tubes are placed on the opponent first. **Bannon note (from the design doc): Mars's rule is no big flashing score / obstructive HUD — Bannon's Flow scorer implements this in the commercial style; the numbers above are source values, not a HUD spec.**
- **Three bars in the center of the screen** — a "super secret feature" Gackdaw had not revealed (Sep 2021). Never publicly explained afterwards. Possibly ghoul/spot-related — speculation only.
- **Ghoul meter** — sits alongside the normal finisher slots; fills from deathmatch spots / weapon use; when full, a signature "ghoul spot" (weed whacker, kenzans, needles) with the camera pulling in close for "body horror work".
- **Finisher buckets: two buckets × three slots each** (hard-coded but expandable) — normal finishers (F5, Rock Bottom…) and ghoul finishers. Ghoul meter fills by weapon-related actions; normal meter fills as normal.
- **Shot Caller / spot caller bar** — a bar at the top of the screen holds **three shared slots** for pre-called spots; both fighters build match points into a **shared bucket**; at a threshold the called spots "dynamically load in and place these spots around the world"; pulling a spot off pays a "promoter bonus" to everybody; a missed spot is "just gone".
- **Trajectory arc + UI prompt** — aimed throws (rooftop spots) draw a trajectory arc with a "press [button]" prompt (Jan 2020; ancestor of the May 2021 "helping hand" aim assist).
- **Grapple targeting:** red lines show the grapple search/targeting (Jan 2021 dev diary).

### 5.2 Menus / creation suite (design descriptions only)

- **Pre-match spot-caller loadout menu** — call premade spots before the match (example: scaffold leading to four stacked tables with items on top). Gackdaw "originally hoped for a THPS-like level editor to build spots and load them in".
- **Create-A-Deathmatch** — "if you imagine like Tony Hawk's skatepark… it's that but Create-A-Deathmatch": a palette of all items, **searchable**; place tables, scaffolds, set things below scaffolds, remove/change ropes, put things on the ropes. Save as a **preset**; presets shareable ("here's my deathmatch preset, bring it in and you play it"). "Full customization of your deathmatch stipulations" (The Movement FIRST LOOK, Sep 2021).
- **Create-A-Weapon** — composite construction: templates of boxes you fill with light tubes, carpet strips, plyboards, fire, barbed wire ("put light tubes on chairs… bulbs on chairs… fire, absolutely").
- **Create-A-Ring (per-side)** — choose each set of ropes (front/back/left/right) independently: barbed wire / light tubes / flaming / exploding / none; change rope colours; attach things to ropes. No Create-A-Venue.
- **Pre-match weapon placement** — "before a match you'll be able to place the weapons where you want them".
- **Tournament builder** — build your own tournament of any length, set each match's stipulation (match 1 barbed-wire ropes, match 2 scaffold, match 3 flaming).
- **Tape library / Tapes** — historic tournaments as a VHS tape library; lightweight story mode playing through classic deathmatches with goals to hit the iconic spots.
- **XP store** — spend earned XP to unlock content, "similar how you can unlock content in the SmackDown Mall".
- **Modes menu (planned):** tournament, tapes/story (dialogue boxes, no voice acting), Create-A-Belt (easy), CAW explicitly NOT for first release (later: import FBX/GLTF instead), no GM/promoter mode in game 1.
- **Entrances:** No Mercy-style (stage + short walk); Spotify integration prototyped for entrance music.

### 5.3 Colours / fonts — unknown

Only qualitative colours exist: red health, blue stamina, yellow reversal meter, red grapple-target lines. No hexes, no font names, no menu screenshots in hand. The Sep 2021 SmackTalks reveal video is the reference to pull frames from (video id in `sources/video-metadata/`).

### THEME SPEC — UVPW

- **Palette:** red health / blue stamina / yellow 5-segment reversal / ghoul meter (colour unknown). **Hexes unknown — pull frames from the Sep 2021 reveal.**
- **Fonts:** unknown.
- **Menu layout:** pre-match spot-caller loadout (3 shared slots); THPS-park-style creation palette with search; per-side ring configurator; tournament builder with per-match stipulation rows; XP store.
- **HUD layout:** health + stamina bars; 5-segment yellow reversal meter; combo XP multiplier readout; top-of-screen 3-slot Shot Caller bar; ghoul meter beside 2×3 finisher slots; trajectory arc + button prompt for aimed throws; red grapple-target lines.
- **Settings structure:** not documented. Nothing known about options/accessibility.
- **Accessibility:** not documented.
- **Backing files:** `~/workspace/uvpw-reverse-engineering/UVPW_DESIGN.md` §§6–9, 11, 15; `UVPW_RESEARCH.md`; `FILE_HUNT_LOG.md` (no-files verdict).
- **Gap:** everything visual. Needs: frames from the SmackTalks Sep 2021 reveal + The Movement FIRST LOOK; or Gackdaw handing over the private build (Mars owns that relationship — do not contact directly).

---

## 6. Neckbreaker: Visceral Pro Wrestling — almost nothing UI-documented

**Source status (FILE-VERIFIED):** same file-hunt verdict as UVPW — no public files of any kind. Solo dev Steve Masson. Steam app 3083730: `coming_soon`, release "To be announced", `last_modified` 16 Jul 2024, no depots, no build ever uploaded (re-checked 2026-11-19, `FILE_HUNT_LOG.md` §3). Mars has talked to Masson on Twitter about helping; no files delivered.

Sources: `~/workspace/uvpw-reverse-engineering/NECKBREAKER_RESEARCH.md` (220 lines), `UVPW_DESIGN.md` §24.

### 6.1 What is documented

- **Active-ragdoll game** (the ragdoll one; UVPW is animation-first). The differentiator vs UVPW.
- **Impalement mechanic — "Spike"**: Cope's spiked wooden plank from AEW Dynamite Mar 19 2025 (Cope vs Moxley street fight); Masson added a feature mimicking the spot — spiked objects get stuck in a wrestler's back. No released wrestling game has that. (Identification high-confidence; exact mechanic wording rests on a gist.ly AI summary — second-hand, flagged in the research doc.)
- **No UI/HUD/menu evidence at all** in any source checked this round: the research doc explicitly lists "stamina meter UI" among the items with "**no new evidence**… in any source checked this round. The gaps listed in the deep-dive remain gaps." (`NECKBREAKER_RESEARCH.md:48`).
- Footage exists only as short clips shared on social (Lucha Joe posts Sep 11 / Oct 14 2026 reuse March 2025 footage; the Oct screenshot shows a cow-print-trunks wrestler vs a green-boots wrestler). No HUD is described from any clip.
- barter.vg confirms Neckbreaker is Masson's only Steam title.

### THEME SPEC — Neckbreaker

- **Palette / fonts / menu layout / HUD layout / settings / accessibility:** ALL UNKNOWN. No theme spec can be written from in-hand material — any spec now would be invented.
- **Backing files:** `~/workspace/uvpw-reverse-engineering/NECKBREAKER_RESEARCH.md`; `FILE_HUNT_LOG.md`.
- **Gap (biggest in this inventory):** needs a fresh footage pull — Masson's X/Twitter clips + the SmackTalks Apr 2025 news video + Lucha Joe posts — with frame-by-frame HUD reading, or a build from Masson (Mars owns the relationship).

---

## 7. Fire Pro Wrestling World / Returns — the no-HUD game with the deepest edit menus

**Source status:** no Fire Pro material exists in the workspace (searched `~/workspace` — only passing mentions in memory snapshots). Everything below is WEB-VERIFIED from the official manual (Scribd copy of the PS4 manual), reviews (oprainfall, Gaming Nexus, Jump Dash Roll, PlayStation Country, EIP, Tech-Gaming), a GameFAQs edit-mode guide, and an Instagram screenshot description of the Edit Mode screen. Mark all palette claims FROM-MEMORY unless noted.

### 7.1 In-match HUD — there is (almost) none

WEB-VERIFIED, four independent reviews agree:

- oprainfall: "There is no HUD to speak of. No health bars, no stamina gauges, no signature or finisher queues, nothing. There are mechanics like stamina and damage at work, but they're primarily shown by the wrestler's behavior, breathing heavily after doing a series of moves or favoring their arm if it's taken too much damage."
- Gaming Nexus: "There are no HUDs in the game so after performing moves, you will need to take a breather."
- Jump Dash Roll: "There are no health bars, no damage indicators on screen, no spirit gauge and no cues for hitting specials or reversing. There are certainly no minigames to escape pins or submissions."
- What *does* appear on screen: flying text for criticals/TKOs/stolen finishers ("anime-esque sound effects"); pinfall counts, occasionally flashing a **"2.9"** count for near-falls; wrestler sprites visibly gassed/tired, holding injured body parts; breathing (L1) as the stamina-regen action; ukemi (hold breathe in a grapple to sell and build a hidden spirit meter).
- **Match rating 0–100%** awarded post-match for entertainment (not a live HUD element). Fighting Road story mode grades bouts and branches on rating.
- Presentation: ¾ isometric view, 2D sprites in a 3D ring, heavy-rock soundtrack loop, no commentary, few voice clips.

### 7.2 Menu structure (official manual)

Title screen → Main Menu: **Offline Play** (6 gameplay modes) · **Online Play** · **Edit Mode** · **Fighting Road** · **Options** · **Return To Title** · **Quit**. Manual colour convention: white text = menu controls, blue text = match controls. Touch-pad tap toggles a description of the menu on/off (PS4).

**Match setup:** red corner / blue corner wrestler slots (cursor toggles between them); inner box → Wrestler Select screen (d-pad/left stick navigate, right stick up/down toggles teams); left/right changes outfit (4 costumes per wrestler); Settings pull-downs: Win Condition (3 count / 2 count / Fall Only / Give Up / Escape in Cage Deathmatch), Over-Top Rope elimination toggle, CPU Level 1–10, Speed 100%–800%. Title-belt select from belts created in Edit Mode.

**Options menu:** controller vibration on/off (manual p.57); further options not enumerated in the sources read — needs the manual's options pages.

### 7.3 Edit Mode — the interesting part (WEB-VERIFIED)

Left vertical menu (Instagram screenshot description, 2025-08-02): **Save · Wrestler Name and Profile · Wrestler Appearance · Skill · Parameter · Moveset (highlighted in red) · CPU Logic · Delete Wrestler · Return**. Right pane: wrestler profile — nickname, **edit points (e.g. 305/350)**, country/region, DOB, height, weight; small 3D model preview; Finishing Move + Signature Moves list. Controller prompts along the bottom (Confirm / Cancel-Return / Move Cursor / Information). Background: game logo + fiery graphics.

- **Appearance:** 9 layers per body part, layered piece-by-piece (masks etc.); 4 costumes per wrestler; thousands of parts; hundreds of moves.
- **Skill / Parameter:** stats, skills, wrestler rank (drives crowd reactions), weight class, fighting stance, voice clips.
- **Moveset:** full move assignment incl. finishers/signatures; **Move Rename** (rename signature moves).
- **CPU Logic:** fully customisable AI — frequency and situation for each move. "Getting stats, skills, movesets, and CPU Logic down accurately… is what really makes an Edit shine" (GameFAQs guide).
- **Team Edit:** create Promotion → Stables underneath (listed in red); stable alignment Babyface / Heel / Neutral; organise edits; downloaded wrestlers land as "Retired" and must be transferred to an active team before they appear on select screens.
- **Also editable:** referees, rings, championship belts (name, weight class, participation, match type, design, belt + faceplate colour).
- **FPW NET (sharing):** on PS4, launching FPW NET opens the Fire Pro website in the PS4 browser (not an in-game UI); subscribe there, content downloads on next boot. Steam Workshop on PC.

### 7.4 Palette / fonts — FROM-MEMORY + partial web evidence

- WEB-VERIFIED: highlighted edit-menu item is red; stables listed in red; manual uses white (menu) / blue (match) text convention; edit screens have a fiery logo background.
- FROM-MEMORY (verify against screenshots): Fire Pro World's menus are dark (near-black/navy) with white text, red selection highlights, and orange/yellow fire accents; font is a condensed bold sans. **Do not build the palette from memory — pull screenshots first.** Fire Pro Returns (PS2) used a similar dark-blue menu scheme with white text.

### THEME SPEC — Fire Pro Wrestling World

- **Palette:** dark menus, white text, red selection highlight, fire orange/yellow accents. **Hexes FROM-MEMORY/unverified — screenshots required.**
- **Fonts:** condensed bold sans (FROM-MEMORY — verify).
- **Menu layout:** left vertical edit menu + right profile pane with 3D preview + bottom controller prompts; red/blue corner match setup with pull-down settings; edit-points budget (e.g. 305/350) as a core UI element.
- **HUD layout:** NONE by design — the "invisible HUD" theme: condition readable only from sprite behaviour (breathing, favouring limbs, gassed animation); flying text for criticals; "2.9" near-fall flashes; post-match 0–100% rating.
- **Settings structure:** Options (vibration toggle confirmed; rest needs manual pp. 57+); match rules as per-match pull-downs, not global settings.
- **Accessibility:** not documented in sources read. No HUD to toggle; no subtitle/content options found. (Community mods can disable blood — Steam discussion.)
- **Backing files:** none local. Web: official manual `https://www.scribd.com/document/714258495/PS4-FPW-en`; reviews oprainfall/gamingnexus/jumpdashroll/playstationcountry; GameFAQs `https://gamefaqs.gamespot.com/boards/206703-fire-pro-wrestling-world/76846367`; Instagram `https://www.instagram.com/p/DM4OY0lOMuq/`.
- **Gap:** palette hexes, font names, full Options list, Returns-specific differences (Returns is the PS2 predecessor — same vocabulary, older presentation). Screenshots + manual options pages needed.

---
## 8. Casual Pro Wrestling — official-manual-verified

**Source status:** no CPW material in the workspace. Everything below is WEB-VERIFIED from the official manual at `casualprowrestling.com/manual/` (fetched 2026-11-20) and store listings. Dev: Patrick Dinklage (pdinklag). PC/Steam, Early Access 2023. Ragdoll physics + genre-classic controls; couch + online multiplayer.

### 8.1 In-match HUD (manual, "Attributes & Stats" + "Settings")

- **HUD position:** bottom of the screen during a match (toggleable in settings). Shows a **profile picture + the Stats of current participants**.
- **Three bars per wrestler** (manual, verbatim): "The top bar (cross icon) shows the Health, the middle bar (battery icon) shows the Energy and the bottom bar (muscle man icon) shows the Momentum."
- **Match Timer:** bottom-left corner, toggleable.
- **Target Indicators:** visual indicator when you change target (toggleable).
- **Counter Feedback:** when pressing block to counter, an indicator shows whether you pressed too early, too late, or perfectly in time — same as the tutorial (toggleable).
- **Messages:** on-screen messages (e.g. wrestler eliminated, free wrestler selection used) — toggleable.
- **"NOPE" text:** the game indicates an impossible action with text saying *NOPE*.
- Bar colours: **not stated in the manual text — screenshots required.** (FROM-MEMORY: health reads red/green in footage; do not build from that.)

### 8.2 Settings (manual, "Settings" — full structure)

Settings Screen, categorised; some also available mid-match via the pause menu (Start / ESC):

| Category | Settings |
|---|---|
| **Interface** | Target Indicators · Counter Feedback · HUD (on/off) · Match Timer · Messages |
| **Audio** | SFX Volume (SFX + announcer + entrance themes) · Menu Music Volume · Match Music Volume |
| **Graphics** | Vertical Synchronisation · Anti-Aliasing (MSAA samples) · Audience Detail (Balanced = 3D near ring + 2D billboard cheap seats / Full 3D / 2D Billboards) · Audience Shadows |
| **Input** | Gamepad Vibration (vibrates on damage or failed action) |
| **Gameplay** | Match Speed: Normal / Faster (+10%) / Light Speed (+20%) / Ridiculous Speed (+30%) / Ludicrous Speed (+50%) — with a warning that higher speeds may intensify ragdoll glitches |
| **Pause menu only** | Camera (choose camera; F1/F2… on keyboard) · Music (match background music) |

Recommended low-spec settings are documented in the manual (AA off, 2D billboards).

### 8.3 Other UI

- **Wrestler Selection screen** shows an **Overall rating** per wrestler. Six attributes govern abilities (manual, "Attributes & Stats").
- Customisation is a selling point ("a plethora of possibilities for customization" — store text); the creation UI is not detailed in the manual pages read.
- Gamepad vibration as feedback channel (damage / impossible action).

### THEME SPEC — Casual Pro Wrestling

- **Palette:** unknown — manual gives structure, not colours. **Screenshots required.**
- **Fonts:** unknown — screenshots required.
- **Menu layout:** categorised settings screen (Interface / Audio / Graphics / Input / Gameplay) + pause menu with Camera + Music.
- **HUD layout:** bottom-of-screen participant cards (portrait + 3 icon-labelled bars: Health ✚ / Energy 🔋 / Momentum 💪); match timer bottom-left; target-change indicators; counter-timing feedback (early/late/perfect); event messages; "NOPE" for impossible actions.
- **Settings structure:** as table above — the cleanest, most modern settings taxonomy in this inventory; a good template for Bannon's own settings screen.
- **Accessibility:** every HUD element individually toggleable (HUD, timer, messages, indicators, counter feedback); gamepad vibration toggle; match-speed options; graphics scalability for weak hardware. No documented colour-blind/text-size/subtitle options.
- **Backing files:** none local. Web: `http://casualprowrestling.com/manual/gameplay/settings/` and `http://casualprowrestling.com/manual/gameplay/stats/`.
- **Gap:** all colours/fonts/layout pixels. The game is on Steam — screenshots + a manual sitemap crawl (creation UI pages) would close it.

---

## 9. TRAUMA Pro Wrestling — thin; pullable (free on Steam)

**Source status:** no TRAUMA material in the workspace. WEB-VERIFIED from the Steam store page (app 2836630) and itch.io devlogs. Dev/publisher: Nuskadamo. Released May 6 2024; now **free to play** on Steam (was $12.99); Steam Deck Playable; single-player + shared/split-screen PvP + Remote Play Together; English interface/audio/subtitles.

### 9.1 What is known

- **14 match types**, customisable with steel cages, electric barbed wire & more; cage / last man standing / electric barbed-wire / ironman named.
- **Deep Career mode** (heel/face/mix alignment); **Booker mode**; **character editor** ("create your dream superstar from head to toe").
- **"Complete control over the game's rules, physics and AI"** — rules/physics/AI customisation is a headline feature, which implies a deep settings/customisation UI, but no screen-by-screen description exists in the sources found.
- **Trauma Bar** (first post-launch update, itch.io devlog): "a bar that needs to be filled in order to stun your opponent" — the game's signature HUD element.
- 20+ wrestlers, 10+ arenas. "Trauma Pets" update Jun 15 2026 (latest).
- Mature content note: adult jokes/implications, nothing shown on screen.
- **No HUD description, no menu description, no colours, no fonts** found in any source. Steam page screenshots exist but were not readable via text fetch.

### THEME SPEC — TRAUMA Pro Wrestling

- **Palette / fonts / menu layout / HUD layout / settings / accessibility:** ALL UNKNOWN except: a Trauma Bar (stun meter) exists; rules/physics/AI are user-customisable; career + booker + editor modes exist.
- **Backing files:** none local. Web: `https://store.steampowered.com/app/2836630/TRAUMA_Pro_Wrestling/`; `https://Itch.Io/t/3451273/trauma-pro-wrestling` (devlogs).
- **Gap:** everything visual. **But this is the easiest gap to close in the whole inventory: the game is FREE on Steam** — download on the Oracle VM (Steam downloads don't work on this VM per AGENTS.md; use the Oracle VM + DepotDownloader route), screenshot every menu + HUD, and read the UI directly. No creator permission needed.

---

## 10. Cross-game comparison

| Game | Source in hand? | HUD style | Health display | Momentum/2nd bar | Menu font | Palette hexes? |
|---|---|---|---|---|---|---|
| Wrestling MPire 2008 | ✅ Full source | Top meter grid + commentary ticker | Green bar on red | Yellow heat bar | Comic Book Normal | ✅ Full |
| Wrestling Encore | ✅ Full source | Minimal: clock + status lines | **None** (behaviour only) | None | Verdana | ✅ Full (2 themes) |
| Hard Time | ✅ Full source | Status cluster + terminal dossier | Green 200px bar | Happiness bar (yellow) | Kristen ITC | ✅ Full |
| Wrestling Empire | ❌ Manual only | Name + red health + yellow adrenaline; ★ rating top-right | Red bar | Yellow adrenaline; spirit (roam) | Unknown | ❌ |
| UVPW | ❌ Docs/video only | Bars + XP score + 3-slot spot bar | Red bar | Blue stamina; yellow 5-seg reversal | Unknown | ❌ |
| Neckbreaker | ❌ Nothing | Unknown | Unknown | Unknown | Unknown | ❌ |
| Fire Pro World | ❌ Web only | **None by design** | Sprite behaviour only | Hidden spirit | Unknown | ❌ |
| Casual Pro | ❌ Manual only | Bottom cards: portrait + 3 bars | Top bar (✚) | Energy (🔋) + Momentum (💪) | Unknown | ❌ |
| TRAUMA | ❌ Web only | Unknown (+ Trauma Bar stun meter) | Unknown | Trauma Bar | Unknown | ❌ |

**Design patterns worth stealing for Bannon themes:**
1. **MDickie `DrawOption` twin-box** (label left / value right, highlight = brighter text + different box image) — the cheapest readable settings row in the set.
2. **MDickie `SqueezeFont`** — shrink-to-fit labels instead of truncation.
3. **WEncore `optMenu`** — a one-flag two-theme switch is the proof that Bannon's swappable-theme idea already exists in this lineage.
4. **Fire Pro / WEncore no-HUD** — condition read from the body, not bars; the "immersive" theme option.
5. **Casual Pro settings taxonomy** — Interface/Audio/Graphics/Input/Gameplay + per-element HUD toggles; the best settings structure in the set.
6. **UVPW Shot Caller bar** — a shared, top-of-screen 3-slot objective bar; a HUD element no other game here has.
7. **Hard Time terminal dossier** — green-on-black file screen; a distinctive theme skin for career/stats screens.
8. **Wrestling Empire entertainment icons** (Skull/Clock/Chemistry/Balance) — a live match-quality readout with personality.

---

## 11. Buildability verdict

### Buildable NOW from in-hand assets (theme spec complete; only raster art missing)

| Theme | Status | Missing piece |
|---|---|---|
| **Wrestling MPire 2008** | ✅ Spec complete — every colour, font, coordinate, option list FILE-VERIFIED | Menu box art (`Menu01-08.png`), background, logos — recreate from screenshots or a game install; `Comic Book Normal.ttf` needs sourcing/substitution |
| **Wrestling Encore** (both themes) | ✅ Spec complete incl. the built-in light/dark theme switch | Same raster art gap; Verdana is a system font ✅ |
| **Hard Time** | ✅ Spec complete — status cluster + terminal dossier fully specified | Same raster art gap; `Kristen ITC` + `Digital Readout Upright` TTFs need sourcing/substitution |

### Buildable from docs (structure complete; palette/fonts need screenshots)

| Theme | Status | Missing piece |
|---|---|---|
| **Wrestling Empire** | ⚠️ Structure + behaviour fully specified from the official manual | All hexes + font names — pull Steam/gameplay screenshots |
| **Casual Pro Wrestling** | ⚠️ HUD + full settings taxonomy from the official manual | All hexes + fonts + creation-UI pages — pull screenshots / crawl the manual |
| **UVPW** | ⚠️ HUD systems fully specified from transcripts | All hexes/fonts/menu pixels — pull frames from the SmackTalks Sep 2021 reveal + FIRST LOOK videos |
| **Fire Pro Wrestling World** | ⚠️ Edit-mode structure + no-HUD philosophy verified | Palette hexes, font names, full Options list — pull screenshots + manual options pages |

### Needs more pulling (no usable theme spec yet)

| Theme | Status | Next pull |
|---|---|---|
| **Neckbreaker** | ❌ Zero UI evidence in any source | Fresh footage pull: Masson's X clips, SmackTalks Apr 2025 video, Lucha Joe posts — frame-by-frame HUD reading; or a build from Masson (Mars owns the relationship) |
| **TRAUMA Pro Wrestling** | ❌ Only the Trauma Bar + mode list known | **Easiest close in the inventory:** free on Steam (app 2836630) — download on the Oracle VM, screenshot every menu + HUD |

### Global gaps (all themes)

1. **No MDickie raster assets in hand** — every `Graphics/*.png` referenced by the source is missing. The menu-box art is the biggest single visual unknown across the three FILE-VERIFIED themes. Fix: screenshots from gameplay videos, or a game install (WM2008/WEncore/Hard Time are sold on Steam as the MDickie classics — check availability before pulling).
2. **Bundled fonts** — `Comic Book Normal.ttf`, `Kristen ITC.ttf`, `Digital Readout Upright.ttf` are game-bundled, not system fonts. Either source the TTFs or pick lookalike substitutes (comic-book style / handwritten / digital-readout) and note the substitution in the theme.
3. **No screenshot reference set exists yet** for any game in this inventory. A single screenshot pass (Steam pages + YouTube gameplay) would close the palette/font gaps for Wrestling Empire, Fire Pro, Casual Pro, UVPW and TRAUMA in one go.
