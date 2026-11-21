# UI/HUD/MENU PULL PROGRAM — Theme System Design

Mars's directive (2026-11-20 ~14:35): pull ALL the mechanics, systems, visuals,
menus, layouts, submenus, UIs, HUDs, everything from all the commercial games +
modding communities + fan-made stuff (mainly commercial games), wire them straight
into Bannon, and make it SWAPPABLE — different menu styles, UI types, setups,
layouts, settings, accessibility settings — mix and match all of it.

## Architecture (established from the engine, not invented)

- Engine: `BANNON_v150.html` (+ `.src.html`), single-file game in an iframe.
  Bricks are IIFEs injected from canonical sources in `tools/frontend/bricks/*.js`
  via `inject_*.py` scripts into BOTH html files. Never hand-edit the brick
  inside the HTML — edit the canonical file and re-run the injector.
- PR #170 (landed, branch `muse/2k26-ui`, commit 8bc900b) is the 2K26 UI base:
  `tools/frontend/bricks/BANNON_2K26_UI.js` — settings store + K2-styled settings
  panel (2K red #e31837 on dark) + mode doors + inbound messages. The theme
  system BUILDS ON IT, does not redo it.
- The engine's own HUD lives in-DOM (`#hud`, `.health-wrap`, `updateHUD()`,
  `#grappleHUD`). A second HUD (HUD2K) lives in the parent frame (GameClient);
  `BANNON_HUD_BRIDGE` posts live match state to it. v1 themes the engine DOM;
  the parent-frame HUD2K retheme is driven by a posted `BANNON_UI_THEME` message
  (parent-side work is a follow-up, not in this brick).
- Engine menu DOM (verified in `BANNON_v150.html`): `#mainMenu`, `#playMenu`,
  `#pauseMenu`, `#winnerMenu`, `#universePanel`, `#hud`, `#grappleHUD`,
  `#btnPlay`, `#pauseBtn`. No CSS custom properties are in use — themes inject
  their own stylesheet with override rules.
- Presentation standard: the theme picker is a MENU overlay (never during play).
  HUD themes restyle the existing HUD only — no new on-screen text during play.
  All on-screen calls go through `announce()` → `BANNON_PRESENT` as before.

## The brick: BANNON_UI_THEMES

Canonical source: `tools/frontend/bricks/BANNON_UI_THEMES.js`
Injector: `tools/frontend/inject_ui_themes.py` (same pattern as inject_2k26_ui.py)

### Theme registry

Each theme is one object in the registry:

```js
{
  id: 'nomercy',            // stable id
  name: 'No Mercy',         // display name
  game: 'WWF No Mercy (N64, 2000)',
  source: 'extracted ROM textures + layout',  // provenance, honest
  colors: { bg, panel, panel2, accent, accent2, text, muted, border,
            hp, hpLow, stamina, meter, meterFill, ... },
  fonts: { display, body }, // font stacks; real game fonts only if in hand
  menu: { layout: 'list'|'tiles'|'grid', background: <asset path|null>,
          buttonStyle, headerStyle },
  hud: { layout: 'aki-spirit'|'2k26-two-meter'|'...', namePlate, meterStyle },
  settings: [ ...rows this theme adds... ],
  accessibility: { highContrast, largeText, reduceMotion, colorblind, ... }
}
```

### Slots (mix-and-match, per Mars)

Two independent slots, each pickable:
- MENU theme — main menu, play menu, pause menu, winner menu, settings panel skin.
- HUD theme — in-match HUD (`#hud`, health/stamina/momentum bars, timer, names).

Default: both `2k26`. A "Match menu" toggle syncs HUD to the menu theme.
One theme live at a time per slot — same shape as the moveset version picker
from the controls spec (CONTROLS_SPEC.md §5).

### Application

- One injected `<style id="bannonUiThemes">` + `body[data-ui-menu="<id>"]`
  and `body[data-ui-hud="<id>"]` attributes. Rules are scoped by those
  attributes so themes never leak into each other.
- Theme assets (textures) live in the repo under `assets/ui/themes/<id>/`
  and are referenced by relative path (same-origin; the engine serves from
  the repo root). No cross-origin images.
- Persistence: `localStorage` `bannon_ui_theme_menu` / `bannon_ui_theme_hud`.
- Parent frame: posts `{type:'BANNON_UI_THEME', menu, hud}` on change.
- Kill switch: `window.BANNON_UI_THEMES.enabled = false` removes the style
  element + body attributes (instant revert to stock look).
- Public API: `window.BANNON_UI_THEMES = { list(), get(), set(slot,id),
  openPicker(), closePicker(), status() }`.

### Picker UI

Menu overlay (same pattern as the 2K26 settings panel): opened from the play
menu (UI THEMES tile) and the pause menu (UI THEMES button). Shows theme cards
(name, game, provenance, color swatches) per slot. Closes back to wherever it
came from. Escape closes. Never openable during a live match.

## v2 themes (SHIPPED this session — all FILE/API-verified palettes)

1. `2k26` — WWE 2K26. From PR #170 (settings panel already 2K-styled).
   Formalize as a theme + HUD two-meter layout. DEFAULT.
2. `nomercy` — WWF No Mercy. Real menubg texture in hand
   (`no-mercy-reextract/full-rom/extracted/ui/` + `extracted/textures/`,
   5,036 PNGs) + PIL-sampled palette. Attitude/spirit meter HUD, thin
   metallic bar frames.
3. `koc2` — King of Colosseum II. Palette PIL-sampled from real KoC2
   English ISO screenshots (`koc2-english/pcsx2/shots/`). HUD PROVISIONAL
   (no in-match HUD screenshot in hand).
4. `wm2008` — Wrestling MPire 2008. Every color FILE-verified from the
   Blitz3D source (`godwithin-sources/.../wm2008ce/`). Comic text, gold
   glow; HUD = top meter grid (green health on red + yellow heat).
   Font Comic Book Normal substituted (game-bundled TTF not in hand).
5. `we` — Wrestling Empire (v1.8.0). SHIPPED as the v2.1 follow-up
   (Mars ~19:18: both the new and the old Wrestling Empire). Palette
   FILE-verified from the v1.8.0 decompile
   (`godwithin-we-devilwithin/sources/we-decompile/`): `LIPNHOMGGHF.cs`
   color constants (white `#FFFFFF`, yellow `#FFE61A` selected, orange
   `#FF8040`, red `#FF4D4D`, light blue-grey `#CCD9E6`), `DLNHHGFNIIG.cs`
   HUD meters (health green `(0,1,0)` → red when hurt, spirit amber
   `(1,0.8,0)`, meters at the four corners), `AKFIIKOMPLL.cs` button
   states (selected yellow, dimmed `#BFBFBF`). Menu: Earth-from-space
   title (dark space, blue glow low — gradient evokes it, no image asset
   in hand); metallic silver buttons with rope-orange borders, yellow
   selected border (checked vs MDickie Google Play screenshots). HUD:
   name + green health + amber spirit, top corners; lost health shows
   red under the green fill (real WE shot 2). Bannon's round clock
   stays top-centre (the real WE puts it bottom-centre; no theme
   relocates it). Bannon's p2 bar is right-anchored, so it depletes
   toward the centre — the same as the real WE's right-hand bar.
   Logo: solid white — the engine's gradient-clip logo rule must be
   neutralised or it renders black on the dark background.
   Font Arial Black substituted (game font not in hand).
6. `wencore` — Wrestling Encore. FILE-verified from source
   (`godwithin-sources/.../wencore/`), Encore dark scheme (`optMenu=1`).
   HUD has NO health bars — the real game has none.
7. `hardtime` — Hard Time. FILE-verified from source
   (`godwithin-sources/.../hardtime/`). Handwritten menu, terminal-green
   accent; HUD = status cluster (green health + yellow happiness).
   Font Kristen ITC substituted.
8. `tekken7` — Tekken 7. Measured doc `T7-UI-LAYOUT.md` + 622 flash UI
   textures + working CSS skin (`game/t7-skin.css`). Dark glass list;
   P1 red `#e0182a` / P2 blue `#1a8cff` HUD.

Held for v3+ (see INVENTORY.md): `vpw2` (palette MEMORY-only, textures need
re-extraction), `firepro` (palette FROM-MEMORY; WEncore covers the no-HUD
idea), `defjam` (SCREENS//FONTS/ pull is Tier 1), `urbanreign` (docs only,
PNGs are tile noise), `tekken5` (7 pixels), `tna`/`byw`/`smackdown`/`xix`/
`yakuza`/`2k19` (no UI files in hand).

## Proof (visual-QA rule)

- Screenshot each theme live in Bannon (menu + HUD) via the repo harness
  (`tools/harness/harness_lib.cjs`, Playwright Chromium at
  `~/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome`,
  `NODE_PATH=$HOME/workspace/.pw-tmp/node_modules`). CDP screenshots only
  (`Page.captureScreenshot` — `page.screenshot` stalls under load).
- Look-check EVERY theme against the real game's screens before showing
  anything. If it doesn't LOOK like the real game, fix it, don't send it.
- Reference screens: KoC2 PCSX2 shots (in hand), No Mercy textures (in hand),
  2K26 evidence (bannon-2k26-ui/evidence/), MDickie source (in hand).

## Landing

Branch + PR vs `muse/web-upgrade`, no merges. Base: the `muse/2k26-ui` branch
content (PR #170) must be present for the 2K26 theme to compose — the theme
branch is cut from `muse/web-upgrade` + the 2K26 UI brick merged in (or the
theme PR is stacked on PR #170's branch; decide at landing time).
If the execution-risk flag fires at the git/push step: STOP, stage everything
with a landing plan, report back. Do NOT route around it.

## Inventory (children, running 2026-11-20 ~14:36)

- `inventory/aki-family.md` — No Mercy, VPW2, KoC2, WM2000, Revenge, World Tour.
- `inventory/mdickie-indies.md` — Wrestling Empire, Hard Time, UVPW, Neckbreaker,
  Fire Pro, Casual Pro, TRAUMA.
- `inventory/modern-commercial.md` — 2K19/2K26, Def Jam, Urban Reign, Tekken,
  Yakuza, TNA, BYW, SvR, WWE '13, Day of Reckoning, WM XIX.
- `inventory/modding-communities.md` — PWM, SmackTalks, Nexus, GameBanana,
  Xentax/ZenHAX, fan-made UI.
