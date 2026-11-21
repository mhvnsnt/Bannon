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

## 2026-11-20 ~19:19–20:00 — v1.1 follow-up: Wrestling Empire layout (8th layout)

Mars's order (~19:18): both the new and the old Wrestling Empire games.
The WM2008 layout STAYS; the current Wrestling Empire (v1.8.0) is added
as the 8th layout.

- Grounding (FILE-verified from the v1.8.0 decompile): LIPNHOMGGHF.cs
  screen 1 — title 2×2 grid at ±200 (Play/Editor/Options/Achievements),
  Play submenu 2×2 (Wrestling Career/Booking Career/Training/Exhibition),
  Options 2-column grid at ±200, rows 110–130px, buttons scale 1.5.
  The signature WE layout is the TWIN-COLUMN button grid — distinct from
  WM2008's centred single stack and WEncore's duel boxes.
- Layout entry `we` added to LAYOUTS + LAYOUT_ORDER (after wm2008);
  CSS: menu-btn-grid 1→2 cols, play-grid flex column→2-col grid,
  hub-grid 3→2 cols, max-width 640px centred, centred buttons.
  (Engine defaults verified in BANNON_v150.html: menu-btn-grid 1fr/340px,
  play-grid flex column/460px, hub-grid 3 cols/420px — the WE rules are a
  real change on all three.) Injector docstring updated (7→8 layouts).
  docs/menu-layouts/DESIGN.md updated (WE row in the layouts table).
- Verification: combined test build with the new themes brick, headless
  Chromium (Playwright, CDP screenshots). Evidence:
  evidence/menu-we.png + play-we.png.
- Landed as a follow-up commit on muse/menu-layouts via the Git Data API
  (land_followup.cjs pattern). No merges.

### Verification (look-checks, all own-eyes)
- Verified on the combined build (new themes brick + new layouts brick)
  via the standalone harness (real engine DOM + CSS + real bricks —
  see UI_WORKLOG.md for why the full engine was too slow under load)
  and a full-engine capture re-attempt after the VM restart.
  menu-we.png: main menu renders in the WE 2-column grid (PLAY /
  QUICK FIGHT span rules from the engine still apply; ARENA +
  DIFFICULTY sit side by side; Creation Suite 3x2). play-we.png: the
  mode grid is a true 2-column grid (EXHIBITION/CAREER, PROMOTER/
  GOD WITHIN, ...) — the WE Play-submenu 2x2 structure extended to
  Bannon's 11 modes. Evidence: evidence/menu-we.png + play-we.png.
  The full-engine re-attempt reached MENU at 402.8s, then its node
  process died silently (no error logged) as VM load climbed back
  to ~28 — not retried; the standalone evidence stands.
