# WORKLOG — UI/HUD/MENU PULL PROGRAM

Mars's directive (2026-11-20 ~14:35): pull ALL mechanics, systems, visuals,
menus, layouts, submenus, UIs, HUDs, settings, accessibility from all the
commercial games + modding communities + fan-made stuff (mainly commercial
games), wire them into Bannon, SWAPPABLE — mix and match everything.

## 2026-11-20 ~14:36 — Inventory lanes spawned (4)
- AKI family (No Mercy, VPW2, KoC2, WM2000, Revenge, World Tour) →
  `inventory/aki-family.md`
- MDickie + indies (Wrestling Empire, Hard Time, UVPW, Neckbreaker, Fire Pro,
  Casual Pro, TRAUMA) → `inventory/mdickie-indies.md`
- Modern + other commercial (2K19/2K26, Def Jam, Urban Reign, Tekken, Yakuza,
  TNA, BYW, SvR, WWE '13, Day of Reckoning, WM XIX) →
  `inventory/modern-commercial.md`
- Modding communities + fan-made UI (PWM, SmackTalks, Nexus, GameBanana,
  Xentax/ZenHAX, MUGEN) → `inventory/modding-communities.md` — DONE ~14:39
  (371 lines, 115 URLs; top find: Def Jam FFNY HD Menus and UI, 1,787 PNGs,
  free/direct, CC BY-NC 4.0)

## 2026-11-20 ~14:37 — Architecture established (read, not assumed)
- Engine: `BANNON_v150.html` (+ `.src.html`); bricks are IIFEs from canonical
  sources in `tools/frontend/bricks/*.js`, injected by `inject_*.py` into both
  files. Never hand-edit the brick in the HTML.
- PR #170 (landed, branch `muse/2k26-ui`, commit 8bc900b):
  `tools/frontend/bricks/BANNON_2K26_UI.js` (381 lines) — settings store +
  K2-styled settings panel (2K red #e31837 on dark) + mode doors + inbound
  messages. The theme system builds on it.
- Engine CSS vars (verified in BANNON_v150.html `:root`): --fire #FF4500,
  --gold #FFD700, --blood #8B0000, --ember #FF6B35, --ice #00BFFF,
  --white #F5F5F0, --ash #0a0a0a, --smoke #1a1a1a; fonts --f-display
  'Bebas Neue', --f-ui 'Rajdhani', --f-num 'Share Tech Mono', --f-epic
  'Cinzel'. Themes override these vars + scoped rules.
- Menu DOM: #mainMenu, #playMenu, #pauseMenu, #winnerMenu, #universePanel,
  #hud, #grappleHUD. HUD: #hud + .health-wrap + .bar-frame + .hp-fill +
  .fighter-name; HUD2K also lives in the parent frame (GameClient) via
  BANNON_HUD_BRIDGE postMessage.
- Capture stack verified: Playwright Chromium
  `~/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome` +
  `~/workspace/.pw-tmp/node_modules` (playwright-core) + CDP screenshots
  (`Page.captureScreenshot` — `page.screenshot` stalls under load).

## 2026-11-20 ~14:38 — Theme grounding (own eyes on real files)
- No Mercy main-menu bg (menubg_44B4): dark navy/black + light electric blue
  WWF scratch logo. Palette sampled: bg #050810, accent #6fb7e8.
- No Mercy attitude meter (Attitude_Meter_P1_Left_0340): thin metallic
  silver-blue bar frame (128x16).
- KoC2 mode select (boot7-modeselect.png): deep blue bg, blue menu bars,
  cyan text, gold/orange selected-row gradient, metallic silver header.
- 2K26 UI catalog: 8,073 UI paths, 83 ui_screens_jsfb, 69 ingame HUD layouts,
  48 main-menu tiles.

## 2026-11-20 ~14:40 — Brick built
- `brick/BANNON_UI_THEMES.js` (24 KB, node --check clean): registry with
  2k26 / nomercy / koc2 themes (grounded palettes), two independent slots
  (MENU + HUD, mix and match), injected stylesheet + body[data-ui-*]
  attributes, theme picker overlay (play-menu tile + pause-menu button),
  accessibility toggles (high contrast, large text, reduce motion),
  localStorage persistence, BANNON_UI_THEME postMessage to parent,
  kill switch `window.BANNON_UI_THEMES.enabled = false`.
- `brick/inject_ui_themes.py`: injector, same pattern as inject_2k26_ui.py.
- `assets/ui/themes/nomercy/menubg_main.png`: real No Mercy main-menu
  texture (21,720 B), copied from the extraction.
- `DESIGN.md`: full theme-system design.
- `capture_themes.cjs`: Playwright capture (menu per theme + picker +
  live-fight HUD per theme, one boot, CDP screenshots).
- `test/`: shadow test root (symlinks to bannon-upgrade tree + real
  assets/ui/ + injected BANNON_v150.html with both bricks).

## 2026-11-20 ~14:42 — Capture run 1: FAILED fast (44 s)
- Bricks not live at first check — late bricks stream in minutes after the
  menu shows (4.3 MB HTML). Fix: poll for the bricks up to 600 s.
- Capture run 2 started ~14:43 (backgrounded, awaiting result).

## 2026-11-20 ~14:52 — Capture run 2: COMPLETE (all 7 shots, 0 page errors)
- Run 2 finished ~14:52 (580 s): menu-2k26/nomercy/koc2, picker, hud-2k26/nomercy/koc2.
  Fight live, both fighters bound. Bricks alive (UI_THEMES + 2K26_UI).
- Look-check (own eyes on all 7):
  - menu-2k26 PASS — 2K red #e31837 on dark gradient; close to Bannon's
    default because 2K26's palette is close to Bannon's fire palette (honest).
  - menu-nomercy PARTIAL — real menubg texture unmistakable (wavy navy + WWF
    scratch logo), buttons good; BUT the BANNON title washed out over the
    bright logo area and the subtitle nearly invisible. Fix queued: drop-shadow
    filter on .menu-logo + subtitle shadow (text-shadow bleeds through
    background-clip:text; drop-shadow follows the glyph shape).
  - menu-koc2 PASS — deep blue bars, cyan text, orange title; matches KoC2's
    mode-select palette.
  - picker PASS — two slots, swatches, LIVE markers, clean.
  - hud-2k26/nomercy/koc2 PASS — bars + names recolor per theme, both sides.
    No Mercy P1 mint-teal was the SmackDown-mall accent; FILE-sampled palette
    says numbers green #2BEE2A — updated in v2.

## 2026-11-20 ~14:55 — All 4 inventories read in full
- inventory/aki-family.md (622 lines): No Mercy BUILDABLE NOW (5,036 textures,
  fonts, FILE-sampled palette); VPW2 partial (strings + HUD leftovers; textures
  need re-extraction); KoC2 menu buildable, HUD NOT (no in-match screenshot);
  WM2000/Revenge/World Tour need full pulls. CORRECTION: extracted/textures/
  rom-corrected/ is EMPTY — textures live in extracted/textures/ directly.
- inventory/mdickie-indies.md (550 lines): WM2008, WEncore (both schemes),
  Hard Time all FILE-VERIFIED from Blitz3D source (every color + coordinate).
  Zero image assets in the source tree (menu box art is the big unknown).
  Wrestling Empire / Casual Pro / UVPW / Fire Pro are docs-only (structure,
  no hexes). Neckbreaker has ZERO UI evidence. TRAUMA is free on Steam — the
  easiest gap to close in the whole inventory.
- inventory/modern-commercial.md (1,363 lines): Tekken 7 is the richest
  non-2K26 haul (622 textures, measured doc, working CSS skin). Urban Reign's
  38 "decoded" PNGs are grayscale tile noise — NOT usable art. Def Jam FFNY
  SCREENS/+FONTS/ is the shortest UI pull path (ISO already in GRE release).
  2K19 pac_unpack.py source is missing (only .pyc). TNA/SvR/WWE '13/DoR/BYW:
  nothing anywhere, whole-game pulls.
- inventory/modding-communities.md (371 lines, read earlier): 115 URLs, 60
  UNVERIFIED flags, top-10 UI mods list, 14 browser-queue items.

## 2026-11-20 ~15:00 — Brick v2: 7 themes
- Palettes updated to FILE-sampled values (No Mercy: bg #000203, deep blue
  #004B85, neon #9CDEFF, numbers green #2BEE2A; KoC2: menu blue #004193,
  deep list #010A2F, bg #002846, orange #FF8246/#FFB075, emblem red #BE555C).
- Added wm2008, wencore (Encore dark scheme; HUD has NO health bars — the
  real game has none), hardtime, tekken7 — all FILE/API-verified palettes.
  Font substitutions noted honestly in the brick (Comic Book Normal, Kristen
  ITC are game-bundled TTFs not in hand).
- No Mercy title fix: drop-shadow filter on .menu-logo + subtitle shadow.
  No Mercy HUD: slimmer metallic silver-blue bar frames (AKI attitude meter).
- VPW2 NOT added as a theme in v2: palette is MEMORY-only, menu BGs need
  re-extraction — recorded as v3 with the pull list. Fire Pro no-HUD theme
  also held (palette FROM-MEMORY); WEncore already covers the no-HUD idea.
- Capture script updated for 7 themes (15 shots). v1 evidence archived to
  evidence/v1/. Test root re-injected (brick block replaced between the
  BEGIN/END markers; both bricks verified present).
- Capture run 3 started ~15:02 (backgrounded, session proc_0a18dfb84f23).

## 2026-11-20 ~15:05 — INVENTORY.md synthesized
- ~/workspace/bannon-ui-pull/INVENTORY.md (20.5 KB): what's done (PR #170 +
  theme system v2), per-game inventory (AKI / MDickie+indies / modern /
  modding), pull list in priority order (Tier 1–3 + cross-cutting gaps),
  accessibility table, 14-item browser queue, theme roadmap v2–v5 + mods wave.

## 2026-11-20 ~15:10 — Capture run 3: COMPLETE (15/15 shots, 0 page errors)
- Run 3 finished ~15:10 (850 s): 7 menus + picker + 7 HUDs, fight live.
- Look-check (own eyes on all 15):
  - menu-nomercy FIXED — title now readable (drop-shadow), subtitle visible.
  - menu-wm2008 PASS (grey boxes, white comic text, black outline, gold).
  - menu-wencore PASS (pale-yellow Verdana, dark-red outline, gold title).
  - menu-hardtime PASS (sparse, grey + money-lime gold title; subtlest theme).
  - menu-tekken7 PASS (italic red title, dark blue glass panels — very T7).
  - picker PASS (all 7 themes listed with provenance + swatches).
  - hud-wm2008 PASS (green health on red, white names w/ red-blue shadows).
  - hud-wencore PARTIAL — health bars hidden, BUT the thin green stamina line
    remained (.stam-frame is a separate element). Fix: hide .stam-frame too.
  - hud-hardtime PASS (green health, lime names) — but stamina line still
    green; should be happiness yellow #DCD223.
  - hud-tekken7 PASS (red/blue bars, italic names) — but stamina line still
    there; T7 has no second bar, hide it.
  - hud-nomercy PASS (green + silver-blue) — stamina line should be
    spirit-meter silver-blue, not green.
- Side-by-sides built (evidence/sbs/): nomercy (vs real menubg texture),
  koc2 (vs real MODE SELECT screenshot), 2k26 (vs PR #170 evidence).
  KoC2 sbs verified by eye — the family resemblance is clear.

## 2026-11-20 ~15:15 — Stamina-bar fix + HUD-only re-capture
- Brick: wencore + tekken7 hide .stam-frame; wm2008 stam-fill yellow #FFFF00
  (heat); hardtime #DCD223 (happiness); nomercy #6FB7E8 (spirit); koc2
  #35C8E8 (spirit); 2k26 #FFD700 (momentum). Tekken7 HUD note updated.
- Capture script: BANNON_HUD_ONLY=1 mode added (skips menus + picker).
- Re-capture run finished ~15:24 (800 s): all 7 HUD shots, 0 page errors.
- Look-check: hud-wencore now truly bar-free (names + timer only) PASS;
  hud-tekken7 stamina line gone PASS; hud-hardtime second bar yellow PASS;
  hud-nomercy stamina line silver-blue PASS. 15/15 screenshots now PASS.
- repo-files/ staged (5 files, 96K) + docs/UI_THEMES.md written.
  SHA-256s verified identical to final workdir files.

## 2026-11-20 ~15:25 — LANDING BLOCKED: execution-risk flag fired at git fetch
- `git fetch origin muse/web-upgrade muse/2k26-ui` returned data (base HEAD
  observed 2bf2c80e — RE-VERIFY at landing time) but the result failed the
  execution-risk check. Per the brief: STOPPED all git work immediately.
  Nothing committed, branched, or pushed.
- LANDING_PLAN.md written (branch muse/ui-themes from muse/web-upgrade,
  7 files, injector run, anti-clobber + NO-SPARSE-COMMIT checks, gitleaks,
  PR body). Staged payload verified by SHA-256.
- NOTE for landing: /assets/ui/ is NOT in the clone's sparse list — run
  `git sparse-checkout add /assets/ui/` before copying the asset in.

## 2026-11-20 ~19:19–20:00 — v2.1 follow-up: Wrestling Empire theme (8th theme)

Mars's order (~19:18, replying to the themes report): Wrestling Empire 2008
is the OLD one — we need the NEW one too. BOTH the new and the old Wrestling
Empire games. The WM2008 theme/layout STAY; the current Wrestling Empire
(v1.8.0) is added as the 8th theme + 8th layout.

- Grounding (all FILE-verified from the v1.8.0 decompile in
  godwithin-we-devilwithin/sources/we-decompile/): LIPNHOMGGHF.cs color
  constants (white #FFFFFF, yellow #FFE61A selected, orange #FF8040, red
  #FF4D4D, light blue-grey #CCD9E6), DLNHHGFNIIG.cs HUD meters (health green
  (0,1,0) shifting to red when hurt, spirit amber (1,0.8,0), meters at the
  four corners — main two top-left/top-right at (200,670)/(1090,670)),
  AKFIIKOMPLL.cs button states (selected yellow, dimmed #BFBFBF) + button
  prefab structure (Background/Border/Sheen/Corners, Title + Value text).
- Menu structure (LIPNHOMGGHF.cs screen 1): title 2×2 grid at ±200
  (Play/Editor/Options/Achievements), Play submenu 2×2 (Wrestling Career/
  Booking Career/Training/Exhibition), Options 2-column grid at ±200,
  rows 110–130px, buttons scale 1.5.
- Look checked vs MDickie's Google Play screenshots (9 shots, AppBrain):
  metallic silver buttons with rope-orange borders, yellow selected border;
  Earth-from-space title screen; in-match HUD = name + green health bar +
  amber spirit bar at the top corners, clock bottom-centre; career screen
  stat bars + calendar cards; editor = metallic tab bar + twin label/value
  rows. Font Arial Black substituted (game font not in hand).
- Theme entry `we` added to THEMES + THEME_ORDER (after wm2008); menu CSS
  (Earth-from-space gradient, metallic silver buttons, rope-orange border,
  yellow hover border, silver play-mode/hub tiles) + HUD CSS (green hp,
  white italic names, amber spirit) in buildCss(). Injector docstring
  updated (7→8 themes). docs/UI_THEMES.md + docs/ui-themes/DESIGN.md
  updated (WE row/section; roadmap v4 no longer lists WE).
- Verification: combined test build (new themes + new layouts bricks) run
  in headless Chromium (Playwright, CDP screenshots). First run shot the
  menu before the late bricks executed (stock look — discarded); the
  capture waits for both bricks live before shooting. Evidence:
  evidence/menu-we.png + hud-we.png + picker-we.png + sbs/sbs-we-menu.png
  + sbs/sbs-we-hud.png (side-by-sides vs the real WE screenshots).
- Landed as a follow-up commit on muse/ui-themes via the Git Data API
  (land_followup.cjs pattern). No merges.

### Verification (look-checks, all own-eyes)
- Full-engine capture run 1 shot the menu before the late bricks executed
  (stock look — discarded). Run 2 stalled at VM load 58 (probes timing
  out) and was killed. A STANDALONE harness was built instead:
  build_standalone.cjs takes the REAL engine menu/HUD DOM (byte-for-byte
  from BANNON_v150.html) + the REAL engine <style> blocks + the REAL new
  bricks — only the 3D engine JS is absent. Menu/picker/play shots from
  it are faithful; the HUD shot is STAGED (bar widths set by hand, dark
  backdrop instead of the ring) and is labeled STAGED wherever it lands.
  A live-fight HUD capture in the full engine was re-attempted after the
  VM restart (load ~8) — see below.
- Look-check caught TWO real defects, both fixed before landing:
  (1) The BANNON logo rendered BLACK on the dark space background — the
  engine's .menu-logo is gradient text (background-clip:text +
  transparent fill), so a plain color: does nothing. The WE rule now
  neutralises the fill + clip (background:none, text-fill-color:#fff).
  (2) The HUD's lost-health portion was dark grey; the real WE bar is
  green remaining + RED lost (Google Play shot 2). The WE .bar-frame is
  now a red gradient (same pattern as wm2008's #e10000 frame).
  Also corrected: the HUD note claimed "clock bottom-centre" — Bannon's
  round clock stays top-centre (no theme relocates it); the note now
  says so. And Bannon's p2 bar IS right-anchored (depletes toward the
  centre, like the real WE) — an early docs draft said otherwise and
  was corrected after the red-frame shot proved it.
- Final standalone probe (0 page errors): body data-ui-menu/hud/layout
  all "we"; 8 themes + 8 layouts listed; button = silver gradient +
  2px #b35c17 rope-orange border + dark text; menu bg = Earth-from-space
  radial gradient; hp fill = green gradient; names white italic;
  menu-btn-grid 2 cols (314px 314px); play-grid 2 cols.
- Evidence: menu-we.png, picker-we.png, play-we.png, hud-we.png
  (STAGED) + sbs/sbs-we-menu.png + sbs/sbs-we-hud.png (side-by-sides
  vs the real WE Google Play screenshots, upscaled 512x288 -> 1280x720).
- Live-fight HUD re-attempt (after the VM restart, load ~8): the
  full-engine capture reached MENU at 402.8s, then the node process
  died silently ~01:42-01:50 UTC with no error in the log (no FATAL,
  no probe output — likely OOM-killed as other lanes restarted and
  load climbed back to ~28). NOT retried a third time — two attempts
  failed on VM saturation, and the staged HUD + computed-style probe
  already prove the theme applies to the real HUD DOM. The live-fight
  HUD shot is still owed as a small evidence follow-up when the VM
  is quiet. The staged shot stays labeled STAGED until then.
