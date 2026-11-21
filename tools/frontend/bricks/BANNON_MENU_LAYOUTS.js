// BANNON_MENU_LAYOUTS — swappable menu LAYOUTS from every game.
//
// MENU LAYOUT PICKER (Mars, 2026-11-20 ~15:30): a second picker like the UI
// themes picker, but for the exact menu LAYOUT from each game — not just the
// theme. One menu for the theme (BANNON_UI_THEMES, done), another menu for the
// layout. Theme and layout pick SEPARATELY and mix and match (No Mercy layout
// with a Tekken 7 theme, etc.).
//
// CANONICAL SOURCE: this file. Do NOT hand-edit the brick inside
// BANNON_v150.html / BANNON_v150.src.html — edit here and re-run
// tools/frontend/inject_menu_layouts.py, which injects this brick into both
// files.
//
// What this brick does (all additive; nothing existing moves):
//   1. LAYOUT REGISTRY — one object per game. Each layout carries the real
//      menu structure of that game (screen structure, button arrangement,
//      menu hierarchy, navigation flow) grounded in the pulled sources —
//      2K26's 83 screens + 48 main-menu tiles (PR #170 catalog), No Mercy's
//      ROM textures + text tables, KoC2's screenshots, MDickie Blitz3D
//      source with every coordinate, Tekken 7's measured layout doc.
//      A layout only ships when its structure is grounded in the real game.
//   2. ONE SLOT, INDEPENDENT OF THEME — layout is picked on its own
//      (body[data-ui-layout="<id>"]); it composes with any theme
//      (body[data-ui-menu]) and any HUD theme (body[data-ui-hud]).
//      Default: 2k26 (the stock tile layout already mirrors 2K26).
//   3. APPLICATION — one injected <style id="bannonMenuLayouts"> + the body
//      attribute. Layout rules rearrange the EXISTING menu DOM (flex/grid,
//      widths, positions, order) — they never set colors, fonts or
//      backgrounds (the theme's job), except for structural elements that
//      ARE part of a game's layout (KoC2's metal title plate + silver help
//      bar, Tekken 7's red/blue side panels — all documented in the sources
//      and noted where used).
//   4. PICKER — a menu overlay (never during play) opened from the play menu
//      (MENU LAYOUTS tile) and the pause menu (MENU LAYOUTS button). Layout
//      cards show name, game, provenance, and the layout description.
//   5. PERSISTENCE + PARENT SYNC — localStorage bannon_ui_layout; posts
//      BANNON_UI_LAYOUT to the parent frame.
//   6. KILL SWITCH — window.BANNON_MENU_LAYOUTS.enabled = false removes the
//      style element + body attribute + injected structural elements
//      (instant revert to the stock layout).
//
// Presentation standard: the picker is a menu overlay; layouts restyle the
// menus only — no new on-screen text during play.
(function(){
  'use strict';
  if (typeof window === 'undefined') return;
  if (window.BANNON_MENU_LAYOUTS) return;

  function lsGet(k){ try{ return window.localStorage.getItem(k); }catch(e){ return null; } }
  function lsSet(k, v){ try{ window.localStorage.setItem(k, v); }catch(e){} }

  // ── layout registry ────────────────────────────────────────────────────────
  // structure: how this game's menus are actually laid out (grounded, see source).
  var LAYOUTS = {
    '2k26': {
      id: '2k26', name: 'WWE 2K26', game: 'WWE 2K26 (2026)',
      source: 'PR #170 catalog (wwe2k26_ui_catalog.json: 83 screens, 48 main-menu tiles) — tile main menu, mode doors',
      structure: 'Tile grid — big PLAY button, match row, 3×3 creation hub, mode tiles. The stock Bannon layout already mirrors 2K26; this is the default.',
      menu: 'tiles', play: 'tile-list'
    },
    'nomercy': {
      id: 'nomercy', name: 'No Mercy', game: 'WWF No Mercy (N64, 2000)',
      source: 'Extracted ROM textures + text tables (no-mercy-reextract/); vertical text list, modes grouped under Single Play / Multi Play / Commissioner section headers',
      structure: 'Vertical text list down the left ~40% of the screen. Section headers. Text rows only — no icons, no descriptions.',
      menu: 'left-list', play: 'left-list'
    },
    'koc2': {
      id: 'koc2', name: 'King of Colosseum II', game: 'King of Colosseum II (PS2, 2004)',
      source: 'KoC2 English ISO screenshots (koc2-english/pcsx2/shots/) + kactusken screenshots: vertical list left ~40%, metal title plate top, silver help bar bottom, button hints bottom-right, emblem art right half',
      structure: 'Vertical list left ~40%, metal title plate across the top, silver help bar across the bottom, emblem on the right half.',
      menu: 'left-list-plate', play: 'left-list-plate'
    },
    'wm2008': {
      id: 'wm2008', name: 'Wrestling MPire 2008', game: 'Wrestling MPire 2008 (PC, 2008)',
      source: 'MDickie Blitz3D source (godwithin-sources/.../wm2008ce/Menus.bb): centred vertical stack, 800×600 design space, twin label/value boxes (DrawOption), logo top-centre',
      structure: 'Centred vertical stack. Settings rows are twin boxes — label left, value right. Logo top-centre.',
      menu: 'centred-twin', play: 'centred-stack'
    },
    'we': {
      id: 'we', name: 'Wrestling Empire', game: 'Wrestling Empire (v1.8.0, 2021–2026)',
      source: 'WE v1.8.0 decompile (godwithin-we-devilwithin/sources/we-decompile/): LIPNHOMGGHF.cs screen 1 — title 2×2 grid at ±200 (Play/Editor/Options/Achievements), Play submenu 2×2 (Wrestling Career/Booking Career/Training/Exhibition), Options 2-column grid at ±200, rows 110–130px; buttons scale 1.5',
      structure: 'Two-column button grid. Title: 2×2 (Play/Editor/Options/Achievements). Play: 2×2 (Wrestling Career/Booking Career/Training/Exhibition). Options: two-column option rows. Logo top-centre.',
      menu: 'two-col-grid', play: 'two-col-grid'
    },
    'wencore': {
      id: 'wencore', name: 'Wrestling Encore', game: 'Wrestling Encore (PC, 2008)',
      source: 'MDickie Blitz3D source (godwithin-sources/.../wencore/Menus.bb): same centred-stack vocabulary; duel boxes split label/value at ±87px (ranger); reduced-size variant for dense screens',
      structure: 'Centred stack, narrower duel boxes split label/value at the centre, reduced size, denser rows.',
      menu: 'centred-duel', play: 'centred-duel'
    },
    'hardtime': {
      id: 'hardtime', name: 'Hard Time', game: 'Hard Time (PC, 2007)',
      source: 'MDickie Blitz3D source (godwithin-sources/.../hardtime/Menus.bb): sparse 4-item main menu, logo-centre, big gap before EXIT, 53px option rows',
      structure: 'Sparse list, big gaps between rows, a big gap before the exit item. Logo centre.',
      menu: 'sparse', play: 'sparse'
    },
    'tekken7': {
      id: 'tekken7', name: 'Tekken 7', game: 'Tekken 7 (2017)',
      source: 'Measured layout doc (western-heart teardown/tekken7-steam-ui/T7-UI-LAYOUT.md): main menu = dark glass vertical list column (572×1080); character select = roster card grid (96×148 cards); P1 red left / P2 blue right side panels',
      structure: 'Narrow glass list column on the left, red/blue side panels. Mode select as a roster-card grid.',
      menu: 'glass-column', play: 'card-grid'
    }
  };

  var LAYOUT_ORDER = ['2k26', 'nomercy', 'koc2', 'wm2008', 'we', 'wencore', 'hardtime', 'tekken7'];
  var LS_LAYOUT = 'bannon_ui_layout';
  var STYLE_ID = 'bannonMenuLayouts';
  var HELP_ID = 'bannonLayoutHelpbar';
  var PANEL_L_ID = 'bannonLayoutPanelL';
  var PANEL_R_ID = 'bannonLayoutPanelR';
  var EMBLEM_ID = 'bannonLayoutEmblem';

  var enabled = true;
  var state = { layout: lsGet(LS_LAYOUT) || '2k26' };
  if (!LAYOUTS[state.layout]) state.layout = '2k26';

  // ── stylesheet generation ──────────────────────────────────────────────────
  // Layout rules only: positions, sizes, arrangement, order. No colors,
  // fonts or backgrounds except structural elements documented as part of a
  // game's layout (noted inline where used).
  function buildCss(){
    var css = '';
    var L = '[data-ui-layout="';

    // ── No Mercy: vertical text list, left ~40%, section headers ──
    css += 'body' + L + 'nomercy"] .menu-overlay{justify-content:flex-start;padding-left:5vw;}';
    css += 'body' + L + 'nomercy"] .menu-inner{max-width:40vw;min-width:300px;text-align:left;}';
    css += 'body' + L + 'nomercy"] .menu-logo{text-align:left;font-size:clamp(40px,7vw,64px);}';
    css += 'body' + L + 'nomercy"] .menu-sub{text-align:left;margin-bottom:18px;}';
    css += 'body' + L + 'nomercy"] .menu-btn-grid{max-width:100%;margin:0;}';
    css += 'body' + L + 'nomercy"] .menu-btn{text-align:left;border-radius:0;}';
    css += 'body' + L + 'nomercy"] .match-row{grid-template-columns:1fr;max-width:100%;margin:8px 0 0;}';
    // Section header above the match row (AKI groups modes under headers).
    css += 'body' + L + 'nomercy"] .match-row::before{content:"SINGLE PLAY";display:block;font-family:var(--f-ui);font-size:11px;font-weight:900;letter-spacing:4px;color:var(--gold);text-align:left;padding:10px 2px 4px;}';
    css += 'body' + L + 'nomercy"] .hub-title{text-align:left;margin:16px 0 0;}';
    css += 'body' + L + 'nomercy"] .hub-grid{grid-template-columns:1fr;max-width:100%;gap:6px;margin:8px 0 0;}';
    css += 'body' + L + 'nomercy"] .hub-tile{flex-direction:row;justify-content:flex-start;aspect-ratio:auto;min-height:0;padding:10px 14px;border-radius:4px;text-align:left;}';
    css += 'body' + L + 'nomercy"] .hub-tile .hub-ico{display:none;}';
    css += 'body' + L + 'nomercy"] .hub-tile .hub-lbl{font-size:clamp(14px,2.6vw,18px);letter-spacing:3px;}';
    // Play menu: text rows only — no icons, no descriptions (AKI has neither).
    css += 'body' + L + 'nomercy"] .play-grid{max-width:100%;margin:12px 0 0;}';
    css += 'body' + L + 'nomercy"] .play-mode{display:block;text-align:left;padding:11px 14px;}';
    css += 'body' + L + 'nomercy"] .play-mode .pm-ico{display:none;}';
    css += 'body' + L + 'nomercy"] .play-mode .pm-d{display:none;}';
    css += 'body' + L + 'nomercy"] .play-mode .pm-t{font-size:clamp(17px,3vw,22px);}';
    css += 'body' + L + 'nomercy"] #playMenu .hub-title{text-align:left;}';
    css += 'body' + L + 'nomercy"] .pause-title{text-align:left;font-size:clamp(32px,6vw,56px);}';
    css += 'body' + L + 'nomercy"] #winnerMenu .menu-logo{text-align:left;}';

    // ── KoC2: left list + metal title plate + silver help bar + emblem right ──
    css += 'body' + L + 'koc2"] .menu-overlay{justify-content:flex-start;padding-left:5vw;padding-bottom:64px;}';
    css += 'body' + L + 'koc2"] .menu-inner{max-width:40vw;min-width:300px;text-align:left;}';
    // Metal title plate across the top (structural: KoC2 titles are metal plates).
    css += 'body' + L + 'koc2"] .menu-logo{background:linear-gradient(180deg,#5a7d94 0%,#2d829c 45%,#1a4a63 100%);-webkit-background-clip:border-box;background-clip:border-box;color:#fff;-webkit-text-fill-color:#fff;text-shadow:0 2px 4px rgba(0,0,0,.6);border:1px solid #8fb8d8;border-radius:2px;font-size:clamp(30px,5vw,48px);letter-spacing:8px;text-align:left;padding:8px 16px;margin-bottom:14px;}';
    css += 'body' + L + 'koc2"] .menu-sub{display:none;}';
    css += 'body' + L + 'koc2"] .menu-btn-grid{max-width:100%;margin:0;}';
    css += 'body' + L + 'koc2"] .menu-btn{text-align:left;border-radius:0;}';
    css += 'body' + L + 'koc2"] .match-row{grid-template-columns:1fr;max-width:100%;margin:8px 0 0;}';
    css += 'body' + L + 'koc2"] .hub-title{text-align:left;margin:16px 0 0;}';
    css += 'body' + L + 'koc2"] .hub-grid{grid-template-columns:1fr;max-width:100%;gap:6px;margin:8px 0 0;}';
    css += 'body' + L + 'koc2"] .hub-tile{flex-direction:row;justify-content:flex-start;aspect-ratio:auto;min-height:0;padding:10px 14px;border-radius:2px;text-align:left;}';
    css += 'body' + L + 'koc2"] .hub-tile .hub-ico{display:none;}';
    css += 'body' + L + 'koc2"] .hub-tile .hub-lbl{font-size:clamp(14px,2.6vw,18px);letter-spacing:3px;}';
    css += 'body' + L + 'koc2"] .play-grid{max-width:100%;margin:12px 0 0;}';
    css += 'body' + L + 'koc2"] .play-mode{display:block;text-align:left;padding:11px 14px;}';
    css += 'body' + L + 'koc2"] .play-mode .pm-ico{display:none;}';
    css += 'body' + L + 'koc2"] .play-mode .pm-d{display:none;}';
    css += 'body' + L + 'koc2"] #playMenu .hub-title{text-align:left;}';
    css += 'body' + L + 'koc2"] .pause-title{text-align:left;font-size:clamp(32px,6vw,56px);background:linear-gradient(180deg,#5a7d94 0%,#2d829c 45%,#1a4a63 100%);color:#fff;text-shadow:0 2px 4px rgba(0,0,0,.6);border:1px solid #8fb8d8;border-radius:2px;padding:6px 14px;}';
    css += 'body' + L + 'koc2"] #winnerMenu .menu-logo{text-align:left;}';
    // Help bar + emblem (injected elements, shown only for koc2).
    css += '#' + HELP_ID + '{display:none;}';
    css += 'body' + L + 'koc2"] #' + HELP_ID + '{display:flex;}';
    css += '#' + EMBLEM_ID + '{display:none;}';
    css += 'body' + L + 'koc2"] #' + EMBLEM_ID + '{display:block;}';

    // ── WM2008: centred stack, twin label/value boxes ──
    css += 'body' + L + 'wm2008"] .menu-inner{max-width:520px;text-align:center;}';
    css += 'body' + L + 'wm2008"] .menu-btn-grid{max-width:100%;margin:0;}';
    css += 'body' + L + 'wm2008"] .match-row{grid-template-columns:1fr;max-width:100%;gap:12px;margin:12px 0 0;}';
    // Twin boxes: label left, value right (DrawOption with scriptA$/scriptB$).
    css += 'body' + L + 'wm2008"] .menu-btn{display:flex;justify-content:space-between;align-items:center;text-align:left;border-radius:4px;padding:12px 16px;}';
    css += 'body' + L + 'wm2008"] .menu-btn span{margin-left:auto;}';
    css += 'body' + L + 'wm2008"] .menu-btn .arrow{float:none;margin-left:12px;}';
    css += 'body' + L + 'wm2008"] .hub-grid{grid-template-columns:1fr;max-width:100%;gap:10px;margin:12px 0 0;}';
    css += 'body' + L + 'wm2008"] .hub-tile{flex-direction:row;justify-content:flex-start;aspect-ratio:auto;min-height:0;padding:11px 16px;border-radius:4px;text-align:left;gap:12px;}';
    css += 'body' + L + 'wm2008"] .hub-tile .hub-ico{font-size:20px;}';
    css += 'body' + L + 'wm2008"] .play-grid{max-width:100%;gap:12px;}';
    css += 'body' + L + 'wm2008"] .play-mode{padding:13px 16px;}';

    // ── WE: two-column button grid (±200 twin columns, 2×2 title) ──
    // Engine defaults are single-column (menu-btn-grid 1fr, play-grid flex
    // column) and 3-col hub — WE's twin columns are a real change.
    css += 'body' + L + 'we"] .menu-inner{max-width:640px;text-align:center;}';
    css += 'body' + L + 'we"] .menu-btn-grid{display:grid;grid-template-columns:1fr 1fr;gap:12px;max-width:100%;margin:0;}';
    css += 'body' + L + 'we"] .match-row{grid-template-columns:1fr 1fr;gap:12px;max-width:100%;margin:12px 0 0;}';
    css += 'body' + L + 'we"] .menu-btn{text-align:center;border-radius:3px;padding:13px 16px;}';
    css += 'body' + L + 'we"] .hub-title{margin:16px 0 0;}';
    css += 'body' + L + 'we"] .hub-grid{grid-template-columns:1fr 1fr;gap:12px;max-width:100%;margin:12px 0 0;}';
    css += 'body' + L + 'we"] .hub-tile{flex-direction:row;justify-content:flex-start;aspect-ratio:auto;min-height:0;padding:11px 16px;border-radius:3px;text-align:left;gap:12px;}';
    css += 'body' + L + 'we"] .play-grid{display:grid;grid-template-columns:1fr 1fr;gap:12px;max-width:100%;margin:12px 0 0;}';
    css += 'body' + L + 'we"] .play-mode{padding:13px 16px;}';
    css += 'body' + L + 'we"] .pause-title{text-align:center;}';

    // ── WEncore: centred stack, narrow duel boxes, reduced size, denser ──
    css += 'body' + L + 'wencore"] .menu-inner{max-width:400px;text-align:center;}';
    css += 'body' + L + 'wencore"] .menu-logo{font-size:clamp(44px,9vw,72px);}';
    css += 'body' + L + 'wencore"] .menu-btn-grid{max-width:100%;margin:0;gap:7px;}';
    css += 'body' + L + 'wencore"] .match-row{grid-template-columns:1fr;max-width:100%;gap:7px;margin:7px 0 0;}';
    // Duel boxes: label left half, value right half, centre divider (±87px split).
    css += 'body' + L + 'wencore"] .menu-btn{display:flex;justify-content:space-between;align-items:center;text-align:left;border-radius:3px;padding:9px 13px;font-size:clamp(15px,2.8vw,20px);}';
    css += 'body' + L + 'wencore"] .menu-btn span{margin-left:auto;padding-left:12px;border-left:1px solid rgba(255,255,255,.25);}';
    css += 'body' + L + 'wencore"] .menu-btn .arrow{float:none;margin-left:10px;}';
    css += 'body' + L + 'wencore"] .hub-grid{grid-template-columns:1fr;max-width:100%;gap:7px;margin:9px 0 0;}';
    css += 'body' + L + 'wencore"] .hub-tile{flex-direction:row;justify-content:flex-start;aspect-ratio:auto;min-height:0;padding:9px 13px;border-radius:3px;text-align:left;gap:10px;}';
    css += 'body' + L + 'wencore"] .hub-tile .hub-ico{font-size:18px;}';
    css += 'body' + L + 'wencore"] .play-grid{max-width:100%;gap:7px;}';
    css += 'body' + L + 'wencore"] .play-mode{padding:10px 13px;}';
    css += 'body' + L + 'wencore"] .play-mode .pm-t{font-size:19px;}';
    css += 'body' + L + 'wencore"] .play-mode .pm-ico{font-size:24px;}';

    // ── Hard Time: sparse list, big gaps, big gap before the exit item ──
    css += 'body' + L + 'hardtime"] .menu-inner{max-width:460px;text-align:center;}';
    css += 'body' + L + 'hardtime"] .menu-btn-grid{max-width:100%;margin:0;gap:22px;}';
    css += 'body' + L + 'hardtime"] .match-row{grid-template-columns:1fr;max-width:100%;gap:22px;margin:22px 0 0;}';
    css += 'body' + L + 'hardtime"] .menu-btn{padding:15px 18px;}';
    css += 'body' + L + 'hardtime"] .hub-title{margin:44px auto 0;}';
    css += 'body' + L + 'hardtime"] .hub-grid{grid-template-columns:1fr;max-width:100%;gap:18px;margin:22px 0 0;}';
    css += 'body' + L + 'hardtime"] .hub-tile{flex-direction:row;justify-content:flex-start;aspect-ratio:auto;min-height:0;padding:13px 16px;border-radius:6px;text-align:left;gap:12px;}';
    css += 'body' + L + 'hardtime"] .play-grid{max-width:100%;gap:22px;}';
    css += 'body' + L + 'hardtime"] .play-mode{padding:15px 16px;}';
    // Big gap before the exit item on pause (MAIN MENU is the exit).
    css += 'body' + L + 'hardtime"] #btnToMain{margin-top:34px;}';
    css += 'body' + L + 'hardtime"] #pauseMenu .menu-btn-grid{margin-top:6px;}';

    // ── Tekken 7: narrow glass column left + red/blue side panels ──
    css += 'body' + L + 'tekken7"] .menu-overlay{justify-content:flex-start;padding-left:4vw;}';
    css += 'body' + L + 'tekken7"] .menu-inner{max-width:320px;min-width:280px;text-align:left;}';
    css += 'body' + L + 'tekken7"] .menu-logo{text-align:left;font-size:clamp(36px,6vw,56px);font-style:italic;}';
    css += 'body' + L + 'tekken7"] .menu-sub{text-align:left;margin-bottom:16px;}';
    css += 'body' + L + 'tekken7"] .menu-btn-grid{max-width:100%;margin:0;}';
    css += 'body' + L + 'tekken7"] .menu-btn{text-align:left;border-radius:0;font-style:italic;}';
    css += 'body' + L + 'tekken7"] .match-row{grid-template-columns:1fr;max-width:100%;margin:8px 0 0;}';
    css += 'body' + L + 'tekken7"] .hub-title{text-align:left;margin:16px 0 0;}';
    css += 'body' + L + 'tekken7"] .hub-grid{grid-template-columns:1fr;max-width:100%;gap:6px;margin:8px 0 0;}';
    css += 'body' + L + 'tekken7"] .hub-tile{flex-direction:row;justify-content:flex-start;aspect-ratio:auto;min-height:0;padding:10px 14px;border-radius:0;text-align:left;}';
    css += 'body' + L + 'tekken7"] .hub-tile .hub-ico{display:none;}';
    css += 'body' + L + 'tekken7"] .pause-title{text-align:left;font-size:clamp(32px,6vw,56px);font-style:italic;}';
    // Mode select as a roster-card grid (T7 character select: 96×148 cards).
    css += 'body' + L + 'tekken7"] #playMenu .menu-inner{max-width:640px;}';
    css += 'body' + L + 'tekken7"] #playMenu .hub-title{text-align:left;}';
    css += 'body' + L + 'tekken7"] .play-grid{display:grid;grid-template-columns:repeat(auto-fill,minmax(110px,1fr));gap:10px;max-width:100%;margin:12px 0 0;}';
    css += 'body' + L + 'tekken7"] .play-mode{display:flex;flex-direction:column;align-items:center;justify-content:space-between;aspect-ratio:96/148;text-align:center;padding:12px 8px;}';
    css += 'body' + L + 'tekken7"] .play-mode .pm-ico{font-size:34px;}';
    css += 'body' + L + 'tekken7"] .play-mode .pm-t{font-size:15px;letter-spacing:1px;}';
    css += 'body' + L + 'tekken7"] .play-mode .pm-d{display:none;}';
    // Side panels (structural: P1 red left / P2 blue right, from the layout doc).
    css += '#' + PANEL_L_ID + ',#' + PANEL_R_ID + '{display:none;}';
    css += 'body' + L + 'tekken7"] #' + PANEL_L_ID + '{display:block;}';
    css += 'body' + L + 'tekken7"] #' + PANEL_R_ID + '{display:block;}';

    return css;
  }

  function styleEl(){
    var el = document.getElementById(STYLE_ID);
    if (el) return el;
    el = document.createElement('style');
    el.id = STYLE_ID;
    document.head.appendChild(el);
    return el;
  }

  // ── injected structural elements (KoC2 help bar + emblem, T7 side panels) ──
  function structuralEls(){
    if (!document.getElementById(HELP_ID)){
      var hb = document.createElement('div');
      hb.id = HELP_ID;
      // Silver help bar across the bottom (KoC2: pale silver-blue #CEE3E8).
      // z-index 100100: above the engine's HUD elements (top out at 100060 —
      // the bottom-left CREATE shortcut sits above 99990) and below the
      // engine's critical overlays (2147482000+). pointer-events none so it
      // never blocks clicks.
      hb.style.cssText = 'position:fixed;left:0;right:0;bottom:0;z-index:100100;align-items:center;justify-content:space-between;gap:12px;background:linear-gradient(180deg,#e8f4f8,#cee3e8);color:#06283d;font-family:Verdana,system-ui,sans-serif;font-size:12px;font-weight:700;padding:9px 16px;box-sizing:border-box;border-top:2px solid #8fb8d8;pointer-events:none;';
      hb.innerHTML = '<span id="bannonLayoutHelpText">Choose an option</span>' +
        '<span style="white-space:nowrap;letter-spacing:.06em;">○ OK &nbsp;× Back &nbsp;△ Random</span>';
      document.body.appendChild(hb);
    }
    if (!document.getElementById(EMBLEM_ID)){
      var em = document.createElement('div');
      em.id = EMBLEM_ID;
      // Large emblem wordmark on the right half (KoC2: big emblem/logo art right).
      // z-index 101: above the menu overlay (z-index 100, near-opaque
      // background) so the emblem is actually visible in the empty right half.
      em.style.cssText = 'position:fixed;right:3vw;top:50%;transform:translateY(-50%);z-index:101;font-family:Impact,"Arial Black",sans-serif;font-size:clamp(72px,11vw,150px);font-weight:900;letter-spacing:.08em;color:rgba(255,255,255,.12);-webkit-text-stroke:2px rgba(53,200,232,.45);pointer-events:none;user-select:none;writing-mode:vertical-rl;';
      em.textContent = 'BANNON';
      document.body.appendChild(em);
    }
    if (!document.getElementById(PANEL_L_ID)){
      var pl = document.createElement('div');
      pl.id = PANEL_L_ID;
      pl.style.cssText = 'position:fixed;left:0;top:0;bottom:0;width:6px;z-index:99990;background:linear-gradient(180deg,#e0182a,#7a0e1a);pointer-events:none;';
      document.body.appendChild(pl);
    }
    if (!document.getElementById(PANEL_R_ID)){
      var pr = document.createElement('div');
      pr.id = PANEL_R_ID;
      pr.style.cssText = 'position:fixed;right:0;top:0;bottom:0;width:6px;z-index:99990;background:linear-gradient(180deg,#1a8cff,#0a3a66);pointer-events:none;';
      document.body.appendChild(pr);
    }
  }
  function removeStructural(){
    [HELP_ID, EMBLEM_ID, PANEL_L_ID, PANEL_R_ID].forEach(function(id){
      var e = document.getElementById(id);
      if (e) e.remove();
    });
  }
  function updateHelpbar(){
    var t = document.getElementById('bannonLayoutHelpText');
    if (!t) return;
    var vis = null;
    ['playMenu', 'pauseMenu', 'winnerMenu', 'mainMenu'].forEach(function(id){
      var e = document.getElementById(id);
      if (!vis && e && !e.classList.contains('hidden') && e.style.display !== 'none') vis = id;
    });
    t.textContent = vis === 'playMenu' ? 'Choose a mode' :
      vis === 'pauseMenu' ? 'Paused — choose an option' :
      vis === 'winnerMenu' ? 'Match result' : 'Choose an option';
  }

  function apply(){
    if (!enabled){
      var old = document.getElementById(STYLE_ID);
      if (old) old.remove();
      document.body.removeAttribute('data-ui-layout');
      removeStructural();
      return;
    }
    structuralEls();
    styleEl().textContent = buildCss();
    document.body.setAttribute('data-ui-layout', state.layout);
    lsSet(LS_LAYOUT, state.layout);
    updateHelpbar();
    try{
      if (window.parent && window.parent !== window){
        window.parent.postMessage({ type:'BANNON_UI_LAYOUT', v:1,
          layout: state.layout }, '*');
      }
    }catch(e){}
  }

  function set(id){
    if (!LAYOUTS[id]) return false;
    state.layout = id;
    apply();
    return true;
  }
  function list(){
    return LAYOUT_ORDER.map(function(id){
      var t = LAYOUTS[id];
      return { id: t.id, name: t.name, game: t.game, source: t.source,
               structure: t.structure, menu: t.menu, play: t.play };
    });
  }

  // ── layout picker (menu overlay, never during play) ────────────────────────
  var PANEL_ID = 'bannonMenuLayoutsPanel';
  var _from = null;
  function panelEl(){
    var el = document.getElementById(PANEL_ID);
    if (el) return el;
    el = document.createElement('div');
    el.id = PANEL_ID;
    el.style.cssText = 'display:none;position:fixed;inset:0;z-index:99991;background:linear-gradient(180deg,#14141f 0%,#0a0a0f 55%,#050508 100%);color:#f5f5f7;font-family:system-ui,sans-serif;overflow-y:auto;padding:28px 20px 40px;box-sizing:border-box;';
    el.innerHTML =
      '<div style="max-width:680px;margin:0 auto;">' +
      '<div style="font-size:11px;font-weight:900;letter-spacing:.22em;text-transform:uppercase;color:#9a9aa8;"><span style="color:#e31837;">Bannon</span> &nbsp;Menu Layouts</div>' +
      '<h1 style="font-size:26px;font-weight:900;text-transform:uppercase;letter-spacing:.04em;margin:6px 0 4px;">Menu Layouts</h1>' +
      '<div style="font-size:12px;color:#9a9aa8;margin-bottom:18px;">Every game\'s menu structure, swappable. Layout picks separately from theme — mix and match.</div>' +
      '<div id="bUMLLayoutSec"></div>' +
      '<button id="bUMLBack" type="button" style="margin-top:20px;background:linear-gradient(90deg,#c8102e,#e31837 45%,#b3122c);color:#fff;border:1px solid rgba(255,255,255,.35);border-radius:6px;padding:11px 22px;font-size:13px;font-weight:900;letter-spacing:.14em;text-transform:uppercase;cursor:pointer;">Back</button>' +
      '</div>';
    document.body.appendChild(el);
    el.querySelector('#bUMLBack').addEventListener('click', closePicker);
    return el;
  }
  function cardHtml(t){
    var active = state.layout === t.id;
    return '<button type="button" data-layout="' + t.id + '" style="display:block;width:100%;text-align:left;background:' + (active ? '#23232f' : '#16161f') + ';border:2px solid ' + (active ? '#e31837' : 'rgba(255,255,255,.08)') + ';border-radius:6px;padding:12px 14px;margin-bottom:8px;cursor:pointer;color:#f5f5f7;">' +
      '<div style="font-size:15px;font-weight:900;text-transform:uppercase;letter-spacing:.05em;">' + t.name + (active ? ' <span style="color:#e31837;">● LIVE</span>' : '') + '</div>' +
      '<div style="font-size:11px;color:#9a9aa8;font-weight:700;">' + t.game + '</div>' +
      '<div style="font-size:12px;color:#f5f5f7;margin-top:6px;">' + t.structure + '</div>' +
      '<div style="font-size:11px;color:#9a9aa8;margin-top:4px;">' + t.source + '</div></button>';
  }
  function renderPicker(){
    var el = panelEl();
    var h = '<div style="font-size:11px;font-weight:900;letter-spacing:.22em;text-transform:uppercase;color:#9a9aa8;margin-bottom:8px;"><span style="color:#e31837;">■</span> Menu Layout</div>' +
      '<div style="font-size:11px;color:#9a9aa8;margin-bottom:10px;">Main menu, play menu, pause menu, winner menu.</div>';
    LAYOUT_ORDER.forEach(function(id){ h += cardHtml(LAYOUTS[id]); });
    el.querySelector('#bUMLLayoutSec').innerHTML = h;
    el.querySelectorAll('[data-layout]').forEach(function(b){
      b.addEventListener('click', function(){
        set(b.getAttribute('data-layout'));
        renderPicker();
      });
    });
  }
  function gs(){
    try{ return (typeof gameState !== 'undefined') ? gameState : null; }catch(e){ return null; }
  }
  function visibleOverlay(){
    var ids = ['pauseMenu','playMenu','mainMenu'];
    for (var i = 0; i < ids.length; i++){
      var e = document.getElementById(ids[i]);
      if (e && !e.classList.contains('hidden') && e.style.display !== 'none') return ids[i];
    }
    return null;
  }
  function openPicker(){
    // Never during a live match.
    if (gs() === 'fight' || gs() === 'intro' || gs() === 'entrance') return false;
    _from = { gs: gs(), overlay: visibleOverlay() };
    renderPicker();
    var el = panelEl();
    el.style.display = 'block';
    try{
      var cur = gs();
      if (cur === 'pause') gameState = 'pause_ui_layouts';
      else if (cur === 'menu') gameState = 'menu_ui_layouts';
    }catch(e){}
    try{ if (typeof hideAll === 'function') hideAll(); }catch(e){}
    el.style.display = 'block';
    return true;
  }
  function closePicker(){
    var el = document.getElementById(PANEL_ID);
    if (el) el.style.display = 'none';
    var f = _from || { gs: 'menu', overlay: null };
    _from = null;
    try{
      if (f.gs === 'pause'){ gameState = 'pause'; if (typeof show === 'function') show('pauseMenu'); }
      else if (f.overlay && typeof show === 'function'){ gameState = f.gs || 'menu'; show(f.overlay); }
      else { gameState = 'menu'; if (typeof show === 'function') show('mainMenu'); }
    }catch(e){}
  }
  window.addEventListener('keydown', function(e){
    if (e.key === 'Escape' || e.key === 'Esc'){
      var el = document.getElementById(PANEL_ID);
      if (el && el.style.display === 'block'){ closePicker(); }
    }
  });
  // Keep the KoC2 help bar text in step with the visible menu.
  document.addEventListener('click', function(){ setTimeout(updateHelpbar, 60); }, true);
  // Play-menu MENU LAYOUTS tile + pause-menu MENU LAYOUTS button (same retry
  // pattern as the UI THEMES brick's install).
  (function installButtons(n){
    var wired = 0;
    try{
      var pm = document.querySelector('#pauseMenu .menu-btn-grid');
      if (pm && !document.getElementById('btnPauseMenuLayouts')){
        var b = document.createElement('button');
        b.className = 'menu-btn'; b.id = 'btnPauseMenuLayouts';
        b.innerHTML = 'MENU LAYOUTS <span class="arrow">▶</span>';
        pm.appendChild(b);
        b.addEventListener('click', openPicker);
        wired++;
      } else if (document.getElementById('btnPauseMenuLayouts')) wired++;
    }catch(e){}
    try{
      var grid = document.querySelector('#playMenu .play-grid');
      if (grid && !document.getElementById('pmMenuLayouts')){
        var t = document.createElement('button');
        t.className = 'play-mode'; t.id = 'pmMenuLayouts';
        t.innerHTML = '<span class="pm-ico">🗂️</span><span class="pm-t">MENU LAYOUTS</span>' +
          '<span class="pm-d">Every game\'s menu structure — pick a layout, any theme</span>';
        grid.appendChild(t);
        t.addEventListener('click', openPicker);
        wired++;
      } else if (document.getElementById('pmMenuLayouts')) wired++;
    }catch(e){}
    if (wired < 2 && (n || 0) < 80) setTimeout(function(){ installButtons((n || 0) + 1); }, 300);
  })(0);

  // ── inbound messages from the parent frame (GameClient) ────────────────────
  window.addEventListener('message', function(ev){
    var d = ev && ev.data;
    if (!d || typeof d !== 'object' || typeof d.type !== 'string') return;
    try{
      if (d.type === 'BANNON_SET_UI_LAYOUT'){
        if (d.layout) set(d.layout);
      }
    }catch(e){}
  });

  // ── boot ───────────────────────────────────────────────────────────────────
  apply();

  // ── public API ─────────────────────────────────────────────────────────────
  window.BANNON_MENU_LAYOUTS = {
    list: list, get: function(){ return { layout: state.layout }; },
    set: set, openPicker: openPicker, closePicker: closePicker,
    get enabled(){ return enabled; },
    set enabled(v){
      enabled = !!v;
      apply();
    },
    status: function(){
      return {
        enabled: enabled, layout: state.layout,
        layouts: LAYOUT_ORDER.slice(),
        pauseButton: !!document.getElementById('btnPauseMenuLayouts'),
        playTile: !!document.getElementById('pmMenuLayouts'),
        panelOpen: (function(){ var e = document.getElementById(PANEL_ID); return !!(e && e.style.display === 'block'); })()
      };
    }
  };
  try{ console.log('%c[BANNON_MENU_LAYOUTS] live — ' + LAYOUT_ORDER.length + ' layouts, layout=' + state.layout, 'color:#7CFC00'); }catch(e){}
})();
