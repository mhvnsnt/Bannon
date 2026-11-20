# MENU LAYOUT PICKER — Worklog

Mars's directive (2026-11-20 ~15:30): a second picker like the UI themes
picker, but for the exact menu LAYOUT from each game. One menu for the theme
(DONE — UI themes program), another menu for the layout.

## What was built

- `brick/BANNON_MENU_LAYOUTS.js` — the brick (7 layouts, picker, persistence,
  parent sync, kill switch). `node --check` clean.
- `brick/inject_menu_layouts.py` — injector (same pattern as inject_ui_themes.py).
- `DESIGN.md` — architecture + the 7 layouts with grounding.
- `capture_layouts.cjs` — Playwright/CDP capture harness (resume + subset
  selection: BANNON_MENU_ONLY / BANNON_PLAY_ONLY / BANNON_NO_* / BANNON_RESHOOT).
- `evidence/` — 16 screenshots, all look-checked with my own eyes:
  7 main menus + 7 play menus + picker + mix-and-match proof.
- `repo-files/` — the landing payload (brick + injector + docs + evidence).
- `LANDING_PLAN.md` — landing steps + PR body + cleanup.

## Layout grounding (all FILE/API-verified, no MEMORY builds)

- 2k26: PR #170 catalog (83 screens, 48 main-menu tiles) — tile grid, stock.
- nomercy: ROM textures + text tables — vertical list left ~40%, section
  headers (Single Play / Multi Play / Commissioner).
- koc2: English-ISO screenshots + kactusken screenshots — vertical list left
  ~40%, metal title plate top, silver help bar bottom, button hints
  bottom-right, emblem art right half.
- wm2008: Blitz3D source Menus.bb — centred stack, twin label/value boxes
  (DrawOption), 800×600 design space, logo top-centre.
- wencore: Blitz3D source Menus.bb — duel boxes split label/value at ±87px,
  reduced-size variant, denser rows.
- hardtime: Blitz3D source Menus.bb — sparse 4-item menu, big gap before
  EXIT, 53px rows.
- tekken7: T7-UI-LAYOUT.md (measured) — 572×1080 menu column, 96×148
  roster cards, P1 red left / P2 blue right side panels.

## Fixes found by look-checking (3)

1. KoC2 help bar hidden behind the engine's bottom-left CREATE shortcut
   (z-index 99990 < engine HUD up to 100060) → raised to 100100, re-shot,
   verified: "Choose an option" + "○ OK × Back △ Random" now fully visible.
2. KoC2 emblem invisible — first too faint (fill .07 → .12, stroke .25 → .45),
   then hidden BEHIND the menu overlay (z-index 90 < overlay 100) → raised
   to 101, re-shot, verified: vertical BANNON emblem visible on the right half.
3. (No third fix — the other 14 shots passed first look-check.)

## Capture runs (CDP screenshots under load are flaky — each shot takes 1–3 attempts)

- Full run (16 shots): killed by runtime at ~36 min, 4 menu shots landed.
- A1 (menu wm2008/hardtime/tekken7): OK, 2/3 (tekken7 failed 3x, transient).
- A2: brick-gate timeout (600s, load) — no shots, re-run.
- A2b (menu koc2/tekken7 + mix + picker): tekken7 + mix OK; koc2 + picker failed 3x.
- B1 (menu koc2 + picker + play 2k26/nomercy/koc2): koc2 + picker OK;
  play-2k26 failed 3x; run interrupted by a runtime restart.
- B2a (menu koc2 + play 2k26/nomercy/koc2/wm2008): all 5 OK.
- B2b (play wencore/hardtime/tekken7): all 3 OK.
- Final: 16/16 screenshots, 0 page errors across all capture runs.

## Landing

Branch `muse/menu-layouts` vs `muse/web-upgrade`, no merges. See
LANDING_PLAN.md. Cleanup after the PR is verified live (Mars, 2026-11-20
~15:36): delete the local workdir — everything is in the PR.
