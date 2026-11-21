# MENU LAYOUT PICKER — Design

Mars's directive (2026-11-20 ~15:30): make another thing like the UI themes
picker — a full menu layout UI style thing that also gets all the things from
those games, so it's not just the theme. One menu for the theme (DONE — the UI
themes program, `~/workspace/bannon-ui-pull/`, 7 themes), and ANOTHER menu for
the layout, where you can choose the exact menu layout from every one of those
games too.

## Architecture (established from the engine + the themes program, not invented)

- Engine: `BANNON_v150.html` (+ `.src.html`), single-file game in an iframe.
  Bricks are IIFEs injected from canonical sources in `tools/frontend/bricks/*.js`
  via `inject_*.py` scripts into BOTH html files. Never hand-edit the brick
  inside the HTML — edit the canonical file and re-run the injector.
- The themes brick (`BANNON_UI_THEMES`, PR staged) owns colors/fonts/
  backgrounds via `body[data-ui-menu]` / `body[data-ui-hud]`. The layout brick
  owns positions/sizes/arrangement/order via `body[data-ui-layout]`. The two
  compose: layout and theme pick separately, mix and match.
- Engine menu DOM (verified in `BANNON_v150.html`): `#mainMenu`, `#playMenu`,
  `#pauseMenu`, `#winnerMenu`, each with `.menu-inner`; `.menu-logo`,
  `.menu-sub`, `#buildBadge`, `.menu-btn-grid`, `.match-row` (QUICK FIGHT /
  ARENA / DIFFICULTY / OPPONENT), `.hub-title`, `.hub-grid` (3×3 creation
  tiles), `.play-grid` with `.play-mode` tiles, `.pause-title`.
- Layout rules rearrange the EXISTING DOM with CSS only (flex/grid, widths,
  positions, order). They never set colors, fonts or backgrounds — except
  structural elements that ARE part of a game's layout (KoC2's metal title
  plate + silver help bar, Tekken 7's red/blue side panels), each documented
  in the source it came from and noted in the code where used.
- Presentation standard: the layout picker is a MENU overlay (never during
  play). Layouts restyle the menus only — no new on-screen text during play.

## The brick: BANNON_MENU_LAYOUTS

Canonical source: `tools/frontend/bricks/BANNON_MENU_LAYOUTS.js`
Injector: `tools/frontend/inject_menu_layouts.py` (same pattern as
inject_ui_themes.py). Brick order: ... -> FRONTEND -> 2K26_UI -> UI_THEMES
-> MENU_LAYOUTS (this brick goes last).

### Layout registry

Each layout is one object in the registry:

```js
{
  id: 'nomercy',            // stable id (matches the theme id for the same game)
  name: 'No Mercy',         // display name
  game: 'WWF No Mercy (N64, 2000)',
  source: '...',            // provenance — where the layout structure came from
  structure: '...',         // plain-words description of the layout
  menu: 'left-list',        // main/pause menu arrangement
  play: 'left-list'         // play (mode select) menu arrangement
}
```

### The 8 layouts (v1 + WE follow-up)

| Layout | Game | Main/pause menu | Play (mode select) menu | Grounding |
|---|---|---|---|---|
| `2k26` | WWE 2K26 (2026) | Tile grid (stock) | Tile list (stock) | PR #170 catalog: 83 screens, 48 main-menu tiles. Stock Bannon already mirrors 2K26 — the default. |
| `nomercy` | WWF No Mercy (N64, 2000) | Vertical text list, left ~40%, section headers (SINGLE PLAY), text rows only | Vertical text list, title only — no icons, no descriptions | ROM textures + text tables; modes grouped under Single Play / Multi Play / Commissioner headers. |
| `koc2` | King of Colosseum II (PS2, 2004) | Vertical list left ~40%, metal title plate top, silver help bar bottom, emblem right half | Same + help bar ("Choose a mode") | English-ISO screenshots + kactusken screenshots. |
| `wm2008` | Wrestling MPire 2008 (PC, 2008) | Centred vertical stack, twin label/value boxes | Centred stack of boxes | Blitz3D source (Menus.bb): DrawOption twin boxes, 800×600 design space, logo top-centre. |
| `we` | Wrestling Empire (v1.8.0, 2021–2026) | Two-column button grid (2×2 title: Play/Editor/Options/Achievements), logo top-centre | Two-column grid (2×2: Wrestling Career/Booking Career/Training/Exhibition) | WE v1.8.0 decompile (LIPNHOMGGHF.cs screen 1): twin columns at ±200, rows 110–130px, buttons scale 1.5. |
| `wencore` | Wrestling Encore (PC, 2008) | Centred stack, narrow duel boxes split label/value at centre, reduced size | Centred stack, denser rows | Blitz3D source (Menus.bb): duel boxes split at ±87px (ranger), reduced-size variant. |
| `hardtime` | Hard Time (PC, 2007) | Sparse list, big gaps, big gap before the exit item | Sparse list, big gaps | Blitz3D source (Menus.bb): sparse 4-item main menu, big gap before EXIT, 53px rows. |
| `tekken7` | Tekken 7 (2017) | Narrow glass list column left, red/blue side panels | Roster-card grid (96×148 cards) | Measured layout doc (T7-UI-LAYOUT.md): 572×1080 menu column, 96×148 roster cards, P1 red left / P2 blue right panels. |

### Slots (mix-and-match, per Mars)

Layout is ONE independent slot. Theme (menu), HUD theme, and layout are all
picked separately — any combination works (e.g. No Mercy layout + Tekken 7
theme + 2K26 HUD). Default layout: `2k26`.

### Application

- One injected `<style id="bannonMenuLayouts">` + `body[data-ui-layout="<id>"]`.
- Structural elements injected once at boot (shown/hidden per layout by CSS):
  `#bannonLayoutHelpbar` (KoC2 silver help bar, text updates with the visible
  menu), `#bannonLayoutEmblem` (KoC2 right-half emblem wordmark),
  `#bannonLayoutPanelL` / `#bannonLayoutPanelR` (Tekken 7 red/blue side panels).
- Persistence: `localStorage` `bannon_ui_layout`.
- Parent frame: posts `{type:'BANNON_UI_LAYOUT', layout}` on change; accepts
  `BANNON_SET_UI_LAYOUT` inbound.
- Kill switch: `window.BANNON_MENU_LAYOUTS.enabled = false` removes the style
  element + body attribute + injected structural elements (instant revert to
  the stock layout).
- Public API: `window.BANNON_MENU_LAYOUTS = { list(), get(), set(id),
  openPicker(), closePicker(), status() }`.

### Picker UI

Menu overlay (same pattern as the theme picker): opened from the play menu
(MENU LAYOUTS tile) and the pause menu (MENU LAYOUTS button). Shows layout
cards (name, game, layout description, provenance). Closes back to wherever
it came from. Escape closes. Never openable during a live match.

## Proof (visual-QA rule)

- Screenshot each layout live in Bannon (main menu + play menu) via the repo
  harness (`tools/harness/harness_lib.cjs`, Playwright Chromium at
  `~/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome`,
  `NODE_PATH=$HOME/workspace/.pw-tmp/node_modules`). CDP screenshots only
  (`Page.captureScreenshot` — `page.screenshot` stalls under load).
- Look-check EVERY layout against the real game's menus before showing
  anything. If it doesn't LOOK and FLOW like the real game's menus, fix it,
  don't send it.
- Mix-and-match proof: one screenshot with a layout from one game and a theme
  from another (nomercy layout + tekken7 theme).
- Reference screens: KoC2 PCSX2 shots (in hand), No Mercy textures (in hand),
  2K26 evidence (bannon-2k26-ui/evidence/), MDickie source (in hand),
  T7-UI-LAYOUT.md (in the western-heart repo).

## Landing

Branch + PR vs `muse/web-upgrade`, no merges. The layouts brick is
runtime-independent of the UI THEMES brick (it makes no reference to
`window.BANNON_UI_THEMES`) — it lands cleanly on `muse/web-upgrade` and
composes with the themes PR whenever both land. Do NOT stack on
`muse/ui-themes` — that would drag the themes diff into this PR.
If the execution-risk flag fires at the git/push step: STOP, stage everything
with a landing plan, report back. Do NOT route around it.

## Cleanup (Mars, 2026-11-20 ~15:36)

Everything lands in the repo (brick + injector + docs + evidence screenshots
under `docs/menu-layouts/evidence/`), then the local workdir copies are
deleted. The test build (`test/`, a copy of the repo tree + injected bricks)
is deleted after landing — it is a duplicate of repo content.
