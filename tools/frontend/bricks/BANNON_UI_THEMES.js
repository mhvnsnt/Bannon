// BANNON_UI_THEMES — swappable UI/HUD/menu themes from every game.
//
// UI/HUD/MENU PULL PROGRAM (Mars, 2026-11-20 ~14:35): pull the menus, layouts,
// submenus, UIs, HUDs, settings and accessibility from all the commercial
// games + modding communities + fan-made stuff, wire them into Bannon, and make
// them SWAPPABLE — different menu styles, UI types, setups, layouts, mix and
// match all of it.
//
// CANONICAL SOURCE: this file. Do NOT hand-edit the brick inside
// BANNON_v150.html / BANNON_v150.src.html — edit here and re-run
// tools/frontend/inject_ui_themes.py, which injects this brick into both files.
//
// What this brick does (all additive; nothing existing moves):
//   1. THEME REGISTRY — one object per game. Each theme carries its real
//      colors (sampled from the game's own files where in hand), fonts, menu
//      layout, HUD layout, and provenance. A theme only ships when its look
//      is grounded in the real game — no generic/procedural UI.
//   2. TWO SLOTS (mix-and-match) — MENU theme and HUD theme are picked
//      independently, one live at a time per slot (same shape as the moveset
//      version picker). Default: both 2k26. "Match menu" syncs HUD to menu.
//   3. APPLICATION — one injected <style id="bannonUiThemes"> + body
//      attributes body[data-ui-menu="<id>"] / body[data-ui-hud="<id>"].
//      Themes override the engine's own CSS vars (--fire/--gold/--blood/
//      --ice/--f-display/--f-ui/...) and add scoped layout rules. Theme
//      textures live in the repo under assets/ui/themes/<id>/ (same-origin).
//   4. PICKER — a menu overlay (never during play) opened from the play menu
//      (UI THEMES tile) and the pause menu (UI THEMES button). Theme cards
//      show name, game, provenance, color swatches. Escape closes.
//   5. ACCESSIBILITY — global toggles in the picker: high contrast, large
//      text, reduce motion. Applied as body classes; they compose with any
//      theme.
//   6. PERSISTENCE + PARENT SYNC — localStorage bannon_ui_theme_menu /
//      bannon_ui_theme_hud / bannon_ui_a11y_*; posts BANNON_UI_THEME to the
//      parent frame so GameClient's HUD2K can retheme too.
//   7. KILL SWITCH — window.BANNON_UI_THEMES.enabled = false removes the
//      style element + body attributes (instant revert to the stock look).
//
// Presentation standard: the picker is a menu overlay; HUD themes restyle
// the existing HUD only — no new on-screen text during play.
(function(){
  'use strict';
  if (typeof window === 'undefined') return;
  if (window.BANNON_UI_THEMES) return;

  function lsGet(k){ try{ return window.localStorage.getItem(k); }catch(e){ return null; } }
  function lsSet(k, v){ try{ window.localStorage.setItem(k, v); }catch(e){} }

  // ── theme registry ─────────────────────────────────────────────────────────
  // colors.sampled: where the palette came from (honest provenance).
  var THEMES = {
    '2k26': {
      id: '2k26', name: 'WWE 2K26', game: 'WWE 2K26 (2026)',
      source: 'PR #170 brick + 2K26 UI catalog (wwe2k26_ui_catalog.json)',
      colors: {
        fire: '#e31837', gold: '#ffd700', blood: '#8b0000', ember: '#ff6b35',
        ice: '#00bfff', white: '#f5f5f7', ash: '#0a0a0f', smoke: '#16161f',
        accent: '#e31837', panel: '#16161f', panel2: '#0d0d14',
        text: '#f5f5f7', muted: '#9a9aa8', border: 'rgba(255,255,255,.08)',
        hp: '#e31837', stamina: '#ffd700', meter: '#00bfff'
      },
      fonts: { display: "'Bebas Neue', Impact, sans-serif",
               ui: "'Rajdhani', 'Segoe UI', system-ui, sans-serif" },
      menu: { layout: 'tiles',
              background: 'linear-gradient(180deg,#14141f 0%,#0a0a0f 55%,#050508 100%)' },
      hud: { layout: '2k26-two-meter',
             note: 'Two-meter HUD: Vitality + Resiliency, Signature/Finisher stocks' }
    },
    'nomercy': {
      id: 'nomercy', name: 'No Mercy', game: 'WWF No Mercy (N64, 2000)',
      source: 'Extracted ROM textures (no-mercy-reextract/full-rom/extracted/ui/); palette PIL-sampled from real files',
      colors: {
        fire: '#9cdeff', gold: '#9cdeff', blood: '#004b85', ember: '#4da6e0',
        ice: '#9fdcff', white: '#ffffff', ash: '#000203', smoke: '#001018',
        accent: '#6fb7e8', panel: '#001018', panel2: '#000203',
        text: '#ffffff', muted: '#7fa3c8', border: 'rgba(111,183,232,.35)',
        hp: '#2bee2a', stamina: '#ffd94d', meter: '#9cdeff'
      },
      fonts: { display: "'Arial Narrow', 'Helvetica Neue', Arial, sans-serif",
               ui: "'Trebuchet MS', Verdana, sans-serif" },
      menu: { layout: 'list',
              background: 'assets/ui/themes/nomercy/menubg_main.png',
              backgroundNote: 'Real No Mercy main-menu texture (menubg_44B4), 320x240, pixelated upscale' },
      hud: { layout: 'aki-spirit',
             note: 'AKI spirit meter: health bar + attitude/spirit meter below' }
    },
    'koc2': {
      id: 'koc2', name: 'King of Colosseum II', game: 'King of Colosseum II (PS2, 2004)',
      source: 'KoC2 English ISO screenshots (koc2-english/pcsx2/shots/); palette PIL-sampled from real screens',
      colors: {
        fire: '#ff8246', gold: '#ffb075', blood: '#801010', ember: '#ff9a3d',
        ice: '#35c8e8', white: '#e8f4ff', ash: '#002846', smoke: '#0a1e3c',
        accent: '#35c8e8', panel: '#004193', panel2: '#010a2f',
        text: '#e8f4ff', muted: '#8fb8d8', border: 'rgba(53,200,232,.4)',
        hp: '#be555c', stamina: '#ffb075', meter: '#35c8e8'
      },
      fonts: { display: "'Arial Black', 'Helvetica Neue', Arial, sans-serif",
               ui: "'Trebuchet MS', Verdana, sans-serif" },
      menu: { layout: 'list',
              background: 'linear-gradient(180deg,#0a1e3c 0%,#061224 100%)',
              backgroundNote: 'Deep-blue KoC2 mode-select look; selected row = gold/orange gradient' },
      hud: { layout: 'koc2',
             note: 'PROVISIONAL — no in-match KoC2 HUD screenshot in hand; AKI layout (timer top, spirit meters bottom) carried to PS2, low confidence' }
    },
    'wm2008': {
      id: 'wm2008', name: 'Wrestling MPire 2008', game: 'Wrestling MPire 2008 (PC, 2008)',
      source: 'MDickie Blitz3D source (godwithin-sources/.../wm2008ce/Menus.bb + Gameplay.bb); every color FILE-verified from code. Font: Comic Book Normal substituted (game-bundled TTF not in hand)',
      colors: {
        fire: '#e10000', gold: '#fff064', blood: '#7d0000', ember: '#ff9600',
        ice: '#c8c8ff', white: '#ffffff', ash: '#0a0a0a', smoke: '#1e1e24',
        accent: '#fff064', panel: '#323232', panel2: '#1e1e24',
        text: '#ffffff', muted: '#c8c8c8', border: 'rgba(255,240,100,.4)',
        hp: '#00e100', stamina: '#ffff00', meter: '#ffff00'
      },
      fonts: { display: "'Comic Sans MS', 'Chalkboard SE', 'Comic Neue', cursive",
               ui: "'Comic Sans MS', 'Chalkboard SE', 'Comic Neue', cursive" },
      menu: { layout: 'stack',
              background: 'linear-gradient(180deg,#1e1e24 0%,#0a0a0a 100%)',
              backgroundNote: 'Centred vertical stack; white comic text, black outline; gold selected glow' },
      hud: { layout: 'mdickie-meters',
             note: 'Top meter grid: name + green health on red + yellow heat bar beneath (Gameplay.bb DrawMeter)' }
    },
    'we': {
      id: 'we', name: 'Wrestling Empire', game: 'Wrestling Empire (v1.8.0, 2021–2026)',
      source: 'WE v1.8.0 decompile (godwithin-we-devilwithin/sources/we-decompile/): palette FILE-verified from LIPNHOMGGHF.cs color constants + DLNHHGFNIIG.cs HUD meters + AKFIIKOMPLL.cs button states; menu structure from LIPNHOMGGHF.cs screen 1; look checked vs MDickie Google Play screenshots. Font: Arial Black substituted (game font not in hand)',
      colors: {
        fire: '#ff4d4d', gold: '#ffe61a', blood: '#7d0000', ember: '#ff8040',
        ice: '#ccd9e6', white: '#ffffff', ash: '#05070d', smoke: '#101019',
        accent: '#ffe61a', panel: '#c8ccd2', panel2: '#8a8f98',
        text: '#ffffff', muted: '#bfbfbf', border: 'rgba(255,230,26,.45)',
        hp: '#00ff00', stamina: '#ffcc00', meter: '#ffcc00'
      },
      fonts: { display: "'Arial Black', 'Helvetica Neue', Arial, sans-serif",
               ui: "Arial, 'Helvetica Neue', sans-serif" },
      menu: { layout: 'two-col-grid',
              background: 'radial-gradient(ellipse at 50% 115%,#1a3a5c 0%,#0a1428 42%,#05070d 100%)',
              backgroundNote: 'Earth-from-space title screen: dark space, blue atmospheric glow low (the real title shows Earth from space; no image asset in hand — gradient evokes it). Metallic silver buttons, rope-orange borders, yellow selected border' },
      hud: { layout: 'we-meters',
             note: 'Name + green health bar + amber spirit bar beneath, top corners (DLNHHGFNIIG.cs: health (0,1,0) green shifting to red when hurt; spirit (1,0.8,0) amber). Bannon\'s round clock stays top-centre (the real WE puts it bottom-centre; no theme relocates it)' }
    },
    'wencore': {
      id: 'wencore', name: 'Wrestling Encore', game: 'Wrestling Encore (PC, 2008)',
      source: 'MDickie Blitz3D source (godwithin-sources/.../wencore/Menus.bb + Gameplay.bb); colors FILE-verified. Uses the built-in Encore dark scheme (optMenu=1); MPire light scheme noted in docs',
      colors: {
        fire: '#ffff82', gold: '#ffc864', blood: '#640000', ember: '#ff82e8',
        ice: '#c3c3e6', white: '#ffffff', ash: '#0a0a0a', smoke: '#14141c',
        accent: '#ffff82', panel: '#1c1c28', panel2: '#101018',
        text: '#ffffff', muted: '#967850', border: 'rgba(255,255,130,.35)',
        hp: '#ffc864', stamina: '#ffc864', meter: '#c3c3e6'
      },
      fonts: { display: "Verdana, 'Segoe UI', system-ui, sans-serif",
               ui: "Verdana, 'Segoe UI', system-ui, sans-serif" },
      menu: { layout: 'stack',
              background: 'linear-gradient(180deg,#14141c 0%,#0a0a0a 100%)',
              backgroundNote: 'Pale-yellow/white Verdana text, dark-red/navy outline; duel label/value boxes' },
      hud: { layout: 'minimal-no-bars',
             note: 'NO health bars by design (the real game has none — health reads from behaviour). Names + clock only.' }
    },
    'hardtime': {
      id: 'hardtime', name: 'Hard Time', game: 'Hard Time (PC, 2007)',
      source: 'MDickie Blitz3D source (godwithin-sources/.../hardtime/Menus.bb + Gameplay.bb); colors FILE-verified. Font: Kristen ITC substituted (game-bundled TTF not in hand)',
      colors: {
        fire: '#e6fa82', gold: '#ffe664', blood: '#820000', ember: '#dcd223',
        ice: '#a0ffc8', white: '#ffffff', ash: '#0a0a08', smoke: '#16161a',
        accent: '#00ff82', panel: '#1a1a1e', panel2: '#101014',
        text: '#ffffff', muted: '#878787', border: 'rgba(0,255,130,.35)',
        hp: '#5ac832', stamina: '#dcd223', meter: '#00ff82'
      },
      fonts: { display: "'Segoe Print', 'Bradley Hand', 'Comic Sans MS', cursive",
               ui: "Verdana, 'Segoe UI', system-ui, sans-serif" },
      menu: { layout: 'stack',
              background: 'linear-gradient(180deg,#16161a 0%,#0a0a08 100%)',
              backgroundNote: 'Sparse 4-item menu, handwritten text, black outline; terminal-green dossier accent' },
      hud: { layout: 'status-cluster',
             note: 'Status cluster: green health bar + yellow happiness bar + digital clock (Gameplay.bb DisplayStatus)' }
    },
    'tekken7': {
      id: 'tekken7', name: 'Tekken 7', game: 'Tekken 7 (2017)',
      source: 'Measured from the real extraction (western-heart teardown/tekken7-steam-ui/T7-UI-LAYOUT.md + 622 flash UI textures); CSS-skin pattern proven by game/t7-skin.css',
      colors: {
        fire: '#e0182a', gold: '#ffffff', blood: '#7a0e1a', ember: '#ff2d55',
        ice: '#1a8cff', white: '#ffffff', ash: '#04060a', smoke: '#0d1322',
        accent: '#e0182a', panel: '#1b2740', panel2: '#0d1322',
        text: '#ffffff', muted: '#8a9ab8', border: 'rgba(26,140,255,.4)',
        hp: '#e0182a', stamina: '#1a8cff', meter: '#1a8cff'
      },
      fonts: { display: "'Arial Narrow', Impact, 'Helvetica Neue', sans-serif",
               ui: "'Segoe UI', system-ui, sans-serif" },
      menu: { layout: 'glass-list',
              background: 'linear-gradient(180deg,#1b2740 0%,#0d1322 55%,#04060a 100%)',
              backgroundNote: 'Dark glass vertical list, soft blue core; P1 red / P2 blue side panels' },
      hud: { layout: 'tekken-bars',
             note: 'Top health bars L/R mirrored, round counters, centre timer; no stamina bar (T7 has none); Rage frame at low health (not yet conditional)' }
    }
  };

  var THEME_ORDER = ['2k26', 'nomercy', 'koc2', 'wm2008', 'we', 'wencore', 'hardtime', 'tekken7'];
  var LS_MENU = 'bannon_ui_theme_menu';
  var LS_HUD = 'bannon_ui_theme_hud';
  var LS_A11Y = 'bannon_ui_a11y';
  var STYLE_ID = 'bannonUiThemes';

  var enabled = true;
  var state = {
    menu: lsGet(LS_MENU) || '2k26',
    hud: lsGet(LS_HUD) || '2k26',
    a11y: (function(){ try{ return JSON.parse(lsGet(LS_A11Y) || '{}'); }catch(e){ return {}; } })()
  };
  if (!THEMES[state.menu]) state.menu = '2k26';
  if (!THEMES[state.hud]) state.hud = '2k26';

  // ── stylesheet generation ──────────────────────────────────────────────────
  function themeVars(t){
    var c = t.colors;
    return [
      '--fire:' + c.fire + ';', '--gold:' + c.gold + ';', '--blood:' + c.blood + ';',
      '--ember:' + c.ember + ';', '--ice:' + c.ice + ';', '--white:' + c.white + ';',
      '--ash:' + c.ash + ';', '--smoke:' + c.smoke + ';',
      '--f-display:' + t.fonts.display + ';', '--f-ui:' + t.fonts.ui + ';'
    ].join('');
  }
  function buildCss(){
    var m = THEMES[state.menu], h = THEMES[state.hud];
    var css = '';
    // Menu theme drives the global vars (menus are what the player sees most).
    css += ':root{' + themeVars(m) + '}';
    // Menu backgrounds + button skins per theme.
    css += 'body[data-ui-menu="nomercy"] #mainMenu,body[data-ui-menu="nomercy"] #playMenu,body[data-ui-menu="nomercy"] #pauseMenu{'
      + 'background:#050810 url(assets/ui/themes/nomercy/menubg_main.png) center/cover no-repeat;'
      + 'image-rendering:pixelated;}';
    css += 'body[data-ui-menu="nomercy"] .menu-btn{border-color:#6fb7e8;color:#ffffff;'
      + 'background:linear-gradient(90deg,rgba(0,16,24,.85),rgba(0,75,133,.6));'
      + 'text-shadow:0 0 8px #6fb7e8;}';
    css += 'body[data-ui-menu="nomercy"] .menu-btn:hover,body[data-ui-menu="nomercy"] .menu-btn:active{'
      + 'background:linear-gradient(90deg,#004b85,#6fb7e8);color:#fff;}';
    // No Mercy title sits over the bright WWF scratch logo — drop-shadow
    // keeps the gradient glyphs readable (text-shadow bleeds through
    // background-clip:text, drop-shadow follows the glyph shape).
    css += 'body[data-ui-menu="nomercy"] .menu-logo{filter:drop-shadow(0 2px 6px rgba(0,0,0,.95)) drop-shadow(0 0 28px rgba(0,0,0,.85));}';
    css += 'body[data-ui-menu="nomercy"] .menu-sub{color:#9cdeff;text-shadow:0 1px 4px #000,0 0 12px #000;}';
    css += 'body[data-ui-menu="koc2"] #mainMenu,body[data-ui-menu="koc2"] #playMenu,body[data-ui-menu="koc2"] #pauseMenu{'
      + 'background:linear-gradient(180deg,#002846 0%,#010a2f 100%);}';
    css += 'body[data-ui-menu="koc2"] .menu-btn{border-color:#35c8e8;color:#35c8e8;'
      + 'background:linear-gradient(90deg,#004193,#010a2f);border-radius:0;'
      + 'text-shadow:0 0 6px rgba(53,200,232,.6);}';
    css += 'body[data-ui-menu="koc2"] .menu-btn:hover,body[data-ui-menu="koc2"] .menu-btn:active{'
      + 'background:linear-gradient(90deg,#ffb075,#ff8246);color:#1a0d00;'
      + 'text-shadow:none;}';
    css += 'body[data-ui-menu="wm2008"] #mainMenu,body[data-ui-menu="wm2008"] #playMenu,body[data-ui-menu="wm2008"] #pauseMenu{'
      + 'background:linear-gradient(180deg,#1e1e24 0%,#0a0a0a 100%);}';
    css += 'body[data-ui-menu="wm2008"] .menu-btn{border-color:#9696b9;color:#ffffff;'
      + 'background:linear-gradient(90deg,#323232,#646464);'
      + 'text-shadow:1px 1px 0 #000,-1px -1px 0 #000,1px -1px 0 #000,-1px 1px 0 #000;}';
    css += 'body[data-ui-menu="wm2008"] .menu-btn:hover,body[data-ui-menu="wm2008"] .menu-btn:active{'
      + 'background:linear-gradient(90deg,#9696b9,#e65a55);border-color:#fff064;color:#fff;}';
    // Wrestling Empire: Earth-from-space title (dark space, blue glow low),
    // metallic silver buttons with the rope-orange border; selected = yellow
    // border (AKFIIKOMPLL.cs: selected title (1,0.9,0.1); Google Play shots
    // show silver panels, orange rope borders, yellow selected border).
    css += 'body[data-ui-menu="we"] #mainMenu,body[data-ui-menu="we"] #playMenu,body[data-ui-menu="we"] #pauseMenu{'
      + 'background:radial-gradient(ellipse at 50% 115%,#1a3a5c 0%,#0a1428 42%,#05070d 100%);}';
    css += 'body[data-ui-menu="we"] .menu-btn{border:2px solid #b35c17;color:#1a1a22;'
      + 'background:linear-gradient(180deg,#eef0f3 0%,#c8ccd2 45%,#9a9faa 100%);'
      + 'box-shadow:inset 0 1px 0 rgba(255,255,255,.9),inset 0 -2px 4px rgba(0,0,0,.25),0 2px 6px rgba(0,0,0,.5);'
      + 'text-shadow:none;font-weight:900;}';
    css += 'body[data-ui-menu="we"] .menu-btn:hover,body[data-ui-menu="we"] .menu-btn:active{'
      + 'background:linear-gradient(180deg,#ffffff 0%,#dde0e5 45%,#b9bdc6 100%);'
      + 'border-color:#ffe61a;color:#000;}';
    css += 'body[data-ui-menu="we"] .play-mode,body[data-ui-menu="we"] .hub-tile{'
      + 'border:2px solid #b35c17;color:#1a1a22;'
      + 'background:linear-gradient(180deg,#eef0f3 0%,#c8ccd2 45%,#9a9faa 100%);'
      + 'box-shadow:inset 0 1px 0 rgba(255,255,255,.9),inset 0 -2px 4px rgba(0,0,0,.25),0 2px 6px rgba(0,0,0,.5);'
      + 'text-shadow:none;}';
    css += 'body[data-ui-menu="we"] .play-mode .pm-t,body[data-ui-menu="we"] .hub-tile .hub-lbl{color:#1a1a22;}';
    css += 'body[data-ui-menu="we"] .play-mode .pm-d{color:#3a3a44;}';
    // The engine's .menu-logo is gradient text (background-clip:text + transparent
    // fill), so a plain color: does nothing — the fill + clip must be neutralised
    // or the logo renders black on the dark space background.
    css += 'body[data-ui-menu="we"] .menu-logo{background:none;-webkit-background-clip:border-box;'
      + 'background-clip:border-box;color:#ffffff;-webkit-text-fill-color:#ffffff;'
      + 'text-shadow:0 2px 0 #000,0 0 24px rgba(26,58,92,.9);}';
    css += 'body[data-ui-menu="we"] .menu-sub{color:#ccd9e6;text-shadow:0 1px 4px #000;}';
    css += 'body[data-ui-menu="wencore"] #mainMenu,body[data-ui-menu="wencore"] #playMenu,body[data-ui-menu="wencore"] #pauseMenu{'
      + 'background:linear-gradient(180deg,#14141c 0%,#0a0a0a 100%);}';
    css += 'body[data-ui-menu="wencore"] .menu-btn{border-color:#967850;color:#ffff82;'
      + 'background:linear-gradient(90deg,#1c1c28,#101018);'
      + 'text-shadow:1px 1px 0 #640000,-1px -1px 0 #640000,1px -1px 0 #640000,-1px 1px 0 #640000;}';
    css += 'body[data-ui-menu="wencore"] .menu-btn:hover,body[data-ui-menu="wencore"] .menu-btn:active{'
      + 'background:linear-gradient(90deg,#640000,#000078);color:#ffffff;border-color:#ffff82;}';
    css += 'body[data-ui-menu="hardtime"] #mainMenu,body[data-ui-menu="hardtime"] #playMenu,body[data-ui-menu="hardtime"] #pauseMenu{'
      + 'background:linear-gradient(180deg,#16161a 0%,#0a0a08 100%);}';
    css += 'body[data-ui-menu="hardtime"] .menu-btn{border-color:#878787;color:#ffffff;'
      + 'background:linear-gradient(90deg,#1a1a1e,#101014);'
      + 'text-shadow:1px 1px 0 #000,-1px -1px 0 #000,1px -1px 0 #000,-1px 1px 0 #000;}';
    css += 'body[data-ui-menu="hardtime"] .menu-btn:hover,body[data-ui-menu="hardtime"] .menu-btn:active{'
      + 'background:linear-gradient(90deg,#00331a,#00ff82);border-color:#00ff82;color:#e6fa82;}';
    css += 'body[data-ui-menu="tekken7"] #mainMenu,body[data-ui-menu="tekken7"] #playMenu,body[data-ui-menu="tekken7"] #pauseMenu{'
      + 'background:linear-gradient(180deg,#1b2740 0%,#0d1322 55%,#04060a 100%);}';
    css += 'body[data-ui-menu="tekken7"] .menu-btn{border-color:rgba(26,140,255,.5);color:#ffffff;'
      + 'background:linear-gradient(90deg,rgba(27,39,64,.92),rgba(13,19,34,.92));'
      + 'border-radius:0;font-style:italic;letter-spacing:.06em;}';
    css += 'body[data-ui-menu="tekken7"] .menu-btn:hover,body[data-ui-menu="tekken7"] .menu-btn:active{'
      + 'background:linear-gradient(90deg,#7a0e1a,#e0182a 45%,#7a0e1a);border-color:#e0182a;color:#fff;}';
    css += 'body[data-ui-menu="tekken7"] .menu-logo{font-style:italic;}';
    css += 'body[data-ui-menu="2k26"] #mainMenu,body[data-ui-menu="2k26"] #playMenu,body[data-ui-menu="2k26"] #pauseMenu{'
      + 'background:linear-gradient(180deg,#14141f 0%,#0a0a0f 55%,#050508 100%);}';
    css += 'body[data-ui-menu="2k26"] .menu-btn{border-color:#e31837;color:#f5f5f7;'
      + 'background:linear-gradient(90deg,rgba(22,22,31,.9),rgba(13,13,20,.9));}';
    css += 'body[data-ui-menu="2k26"] .menu-btn:hover,body[data-ui-menu="2k26"] .menu-btn:active{'
      + 'background:linear-gradient(90deg,#c8102e,#e31837 45%,#b3122c);color:#fff;}';
    // HUD themes: bar colors + name colors follow the HUD theme's palette.
    css += 'body[data-ui-hud="nomercy"] #p1-wrap .hp-fill{background:linear-gradient(90deg,#0f5c2e,#2bee2a);box-shadow:0 0 14px #2bee2a;}';
    css += 'body[data-ui-hud="nomercy"] #p2-wrap .hp-fill{background:linear-gradient(90deg,#004b85,#9cdeff);box-shadow:0 0 14px #9cdeff;}';
    css += 'body[data-ui-hud="nomercy"] #p1-wrap .fighter-name{color:#2bee2a;}';
    css += 'body[data-ui-hud="nomercy"] #p2-wrap .fighter-name{color:#9cdeff;}';
    // AKI attitude meter is a thin metallic silver-blue bar — slim the
    // frame and give it a metallic border.
    css += 'body[data-ui-hud="nomercy"] .bar-frame{border-color:#9cdeff;background:linear-gradient(180deg,#5a5a73,#242424);}';
    css += 'body[data-ui-hud="koc2"] #p1-wrap .hp-fill{background:linear-gradient(90deg,#801010,#be555c);box-shadow:0 0 14px #be555c;}';
    css += 'body[data-ui-hud="koc2"] #p2-wrap .hp-fill{background:linear-gradient(90deg,#010a2f,#35c8e8);box-shadow:0 0 14px #35c8e8;}';
    css += 'body[data-ui-hud="koc2"] #p1-wrap .fighter-name{color:#ffb075;}';
    css += 'body[data-ui-hud="koc2"] #p2-wrap .fighter-name{color:#35c8e8;}';
    css += 'body[data-ui-hud="wm2008"] #p1-wrap .hp-fill{background:linear-gradient(90deg,#007d00,#00e100);box-shadow:0 0 10px #00e100;}';
    css += 'body[data-ui-hud="wm2008"] #p2-wrap .hp-fill{background:linear-gradient(90deg,#007d00,#00e100);box-shadow:0 0 10px #00e100;}';
    css += 'body[data-ui-hud="wm2008"] #p1-wrap .fighter-name{color:#ffffff;text-shadow:1px 1px 0 #c80000;}';
    css += 'body[data-ui-hud="wm2008"] #p2-wrap .fighter-name{color:#ffffff;text-shadow:1px 1px 0 #0000c8;}';
    css += 'body[data-ui-hud="wm2008"] .bar-frame{border-color:#7d0000;background:#e10000;}';
    // Wrestling Empire HUD: name + green health + amber spirit, top corners
    // (DLNHHGFNIIG.cs: health (0,1,0), spirit (1,0.8,0); meters at the four
    // corners, main two top-left/top-right). Both bars green when healthy —
    // the real game shifts them to red as damage accumulates (not conditional
    // in CSS; green is the healthy state).
    css += 'body[data-ui-hud="we"] #p1-wrap .hp-fill{background:linear-gradient(90deg,#007d00,#00ff00);box-shadow:0 0 10px #00ff00;}';
    css += 'body[data-ui-hud="we"] #p2-wrap .hp-fill{background:linear-gradient(90deg,#007d00,#00ff00);box-shadow:0 0 10px #00ff00;}';
    css += 'body[data-ui-hud="we"] #p1-wrap .fighter-name{color:#ffffff;font-style:italic;text-shadow:1px 1px 0 #000;}';
    css += 'body[data-ui-hud="we"] #p2-wrap .fighter-name{color:#ffffff;font-style:italic;text-shadow:1px 1px 0 #000;}';
    // Lost health shows RED under the green fill — the real WE bar is green
    // remaining + red lost (Google Play shot 2: CAST green + red tail,
    // STORMER red + green). Same pattern as the wm2008 rule below.
    css += 'body[data-ui-hud="we"] .bar-frame{border-color:#4a4a55;'
      + 'background:linear-gradient(90deg,#7d0000,#e10000);}';
    // WEncore has NO health bars — the real game reads condition from
    // behaviour. Bars hidden, names in match-status gold.
    css += 'body[data-ui-hud="wencore"] .bar-frame{display:none;}';
    css += 'body[data-ui-hud="wencore"] .stam-frame{display:none;}';
    css += 'body[data-ui-hud="wencore"] #p1-wrap .fighter-name{color:#ffc864;}';
    css += 'body[data-ui-hud="wencore"] #p2-wrap .fighter-name{color:#ffc864;}';
    css += 'body[data-ui-hud="hardtime"] #p1-wrap .hp-fill{background:linear-gradient(90deg,#008200,#5ac832);box-shadow:0 0 10px #5ac832;}';
    css += 'body[data-ui-hud="hardtime"] #p2-wrap .hp-fill{background:linear-gradient(90deg,#008200,#5ac832);box-shadow:0 0 10px #5ac832;}';
    css += 'body[data-ui-hud="hardtime"] #p1-wrap .fighter-name{color:#e6fa82;}';
    css += 'body[data-ui-hud="hardtime"] #p2-wrap .fighter-name{color:#e6fa82;}';
    css += 'body[data-ui-hud="hardtime"] .bar-frame{border-color:#820000;background:#96504b;}';
    css += 'body[data-ui-hud="tekken7"] #p1-wrap .hp-fill{background:linear-gradient(90deg,#7a0e1a,#e0182a);box-shadow:0 0 14px #e0182a;}';
    css += 'body[data-ui-hud="tekken7"] #p2-wrap .hp-fill{background:linear-gradient(90deg,#0a3a66,#1a8cff);box-shadow:0 0 14px #1a8cff;}';
    css += 'body[data-ui-hud="tekken7"] #p1-wrap .fighter-name{color:#e0182a;font-style:italic;}';
    css += 'body[data-ui-hud="tekken7"] #p2-wrap .fighter-name{color:#1a8cff;font-style:italic;}';
    css += 'body[data-ui-hud="tekken7"] .bar-frame{border-color:#1a8cff;background:linear-gradient(180deg,#1b2740,#04060a);}';
    // Tekken 7 has no stamina/second bar — health only.
    css += 'body[data-ui-hud="tekken7"] .stam-frame{display:none;}';
    // Second bar (stamina/momentum line under the health bar) follows each
    // game's own second meter: WM2008 heat (yellow), WE spirit (amber),
    // Hard Time happiness (yellow), AKI spirit (silver-blue / cyan),
    // 2K26 momentum (gold).
    css += 'body[data-ui-hud="wm2008"] .stam-fill{background:#ffff00;box-shadow:0 0 8px #ffff00;}';
    css += 'body[data-ui-hud="we"] .stam-fill{background:#ffcc00;box-shadow:0 0 8px #ffcc00;}';
    css += 'body[data-ui-hud="hardtime"] .stam-fill{background:#dcd223;box-shadow:0 0 8px #dcd223;}';
    css += 'body[data-ui-hud="nomercy"] .stam-fill{background:#6fb7e8;box-shadow:0 0 8px #6fb7e8;}';
    css += 'body[data-ui-hud="koc2"] .stam-fill{background:#35c8e8;box-shadow:0 0 8px #35c8e8;}';
    css += 'body[data-ui-hud="2k26"] .stam-fill{background:#ffd700;box-shadow:0 0 8px #ffd700;}';
    css += 'body[data-ui-hud="2k26"] #p1-wrap .hp-fill{background:linear-gradient(90deg,#8b0000,#e31837,#ffd700);box-shadow:0 0 14px #e31837;}';
    css += 'body[data-ui-hud="2k26"] #p2-wrap .hp-fill{background:linear-gradient(90deg,#003a5c,#00bfff);box-shadow:0 0 14px #00bfff;}';
    css += 'body[data-ui-hud="2k26"] #p1-wrap .fighter-name{color:#e31837;}';
    css += 'body[data-ui-hud="2k26"] #p2-wrap .fighter-name{color:#00bfff;}';
    // Accessibility classes (compose with any theme).
    if (state.a11y.highContrast){
      css += 'body.ui-a11y-hc .menu-btn,body.ui-a11y-hc .play-mode{border-width:2px !important;}';
      css += 'body.ui-a11y-hc .fighter-name,body.ui-a11y-hc .panel-title{text-shadow:0 0 2px #000,0 0 2px #000 !important;}';
      css += 'body.ui-a11y-hc .bar-frame{border-color:#fff !important;}';
    }
    if (state.a11y.largeText){
      css += 'body.ui-a11y-lg .menu-btn{font-size:clamp(22px,4.2vw,30px) !important;}';
      css += 'body.ui-a11y-lg .fighter-name{font-size:clamp(18px,3.2vw,28px) !important;}';
      css += 'body.ui-a11y-lg .play-mode .pm-t{font-size:26px !important;}';
    }
    if (state.a11y.reduceMotion){
      css += 'body.ui-a11y-rm *,body.ui-a11y-rm *::before,body.ui-a11y-rm *::after{transition:none !important;animation:none !important;}';
    }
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

  function apply(){
    if (!enabled){
      var old = document.getElementById(STYLE_ID);
      if (old) old.remove();
      document.body.removeAttribute('data-ui-menu');
      document.body.removeAttribute('data-ui-hud');
      document.body.classList.remove('ui-a11y-hc','ui-a11y-lg','ui-a11y-rm');
      return;
    }
    styleEl().textContent = buildCss();
    document.body.setAttribute('data-ui-menu', state.menu);
    document.body.setAttribute('data-ui-hud', state.hud);
    document.body.classList.toggle('ui-a11y-hc', !!state.a11y.highContrast);
    document.body.classList.toggle('ui-a11y-lg', !!state.a11y.largeText);
    document.body.classList.toggle('ui-a11y-rm', !!state.a11y.reduceMotion);
    lsSet(LS_MENU, state.menu);
    lsSet(LS_HUD, state.hud);
    lsSet(LS_A11Y, JSON.stringify(state.a11y));
    try{
      if (window.parent && window.parent !== window){
        window.parent.postMessage({ type:'BANNON_UI_THEME', v:1,
          menu: state.menu, hud: state.hud, a11y: state.a11y }, '*');
      }
    }catch(e){}
  }

  function set(slot, id){
    if (slot !== 'menu' && slot !== 'hud') return false;
    if (!THEMES[id]) return false;
    state[slot] = id;
    apply();
    return true;
  }
  function setA11y(key, val){
    if (['highContrast','largeText','reduceMotion'].indexOf(key) < 0) return false;
    state.a11y[key] = !!val;
    apply();
    return true;
  }
  function list(){
    return THEME_ORDER.map(function(id){
      var t = THEMES[id];
      return { id: t.id, name: t.name, game: t.game, source: t.source,
               colors: t.colors, menu: t.menu.layout, hud: t.hud.layout };
    });
  }

  // ── theme picker (menu overlay, never during play) ─────────────────────────
  var PANEL_ID = 'bannonUiThemesPanel';
  var _from = null;
  function panelEl(){
    var el = document.getElementById(PANEL_ID);
    if (el) return el;
    el = document.createElement('div');
    el.id = PANEL_ID;
    el.style.cssText = 'display:none;position:fixed;inset:0;z-index:99991;background:linear-gradient(180deg,#14141f 0%,#0a0a0f 55%,#050508 100%);color:#f5f5f7;font-family:system-ui,sans-serif;overflow-y:auto;padding:28px 20px 40px;box-sizing:border-box;';
    el.innerHTML =
      '<div style="max-width:680px;margin:0 auto;">' +
      '<div style="font-size:11px;font-weight:900;letter-spacing:.22em;text-transform:uppercase;color:#9a9aa8;"><span style="color:#e31837;">Bannon</span> &nbsp;UI Themes</div>' +
      '<h1 style="font-size:26px;font-weight:900;text-transform:uppercase;letter-spacing:.04em;margin:6px 0 4px;">UI Themes</h1>' +
      '<div style="font-size:12px;color:#9a9aa8;margin-bottom:18px;">Every game\'s look, swappable. Menu and HUD pick separately — mix and match.</div>' +
      '<div id="bUITMenuSec"></div><div id="bUITHudSec" style="margin-top:18px;"></div>' +
      '<div id="bUITA11ySec" style="margin-top:18px;"></div>' +
      '<button id="bUITBack" type="button" style="margin-top:20px;background:linear-gradient(90deg,#c8102e,#e31837 45%,#b3122c);color:#fff;border:1px solid rgba(255,255,255,.35);border-radius:6px;padding:11px 22px;font-size:13px;font-weight:900;letter-spacing:.14em;text-transform:uppercase;cursor:pointer;">Back</button>' +
      '</div>';
    document.body.appendChild(el);
    el.querySelector('#bUITBack').addEventListener('click', closePicker);
    return el;
  }
  function swatches(t){
    var c = t.colors;
    return ['fire','gold','ice','accent'].map(function(k){
      return '<span style="display:inline-block;width:16px;height:16px;border-radius:3px;border:1px solid rgba(255,255,255,.3);background:' + c[k] + ';margin-right:4px;vertical-align:middle;"></span>';
    }).join('');
  }
  function cardHtml(slot, t){
    var active = state[slot] === t.id;
    return '<button type="button" data-slot="' + slot + '" data-theme="' + t.id + '" style="display:block;width:100%;text-align:left;background:' + (active ? '#23232f' : '#16161f') + ';border:2px solid ' + (active ? t.colors.accent : 'rgba(255,255,255,.08)') + ';border-radius:6px;padding:12px 14px;margin-bottom:8px;cursor:pointer;color:#f5f5f7;">' +
      '<div style="display:flex;justify-content:space-between;align-items:center;gap:10px;">' +
      '<div><div style="font-size:15px;font-weight:900;text-transform:uppercase;letter-spacing:.05em;">' + t.name + (active ? ' <span style="color:' + t.colors.accent + ';">● LIVE</span>' : '') + '</div>' +
      '<div style="font-size:11px;color:#9a9aa8;font-weight:700;">' + t.game + '</div></div>' +
      '<div style="flex-shrink:0;">' + swatches(t) + '</div></div>' +
      '<div style="font-size:11px;color:#9a9aa8;margin-top:6px;">' + t.source + '</div></button>';
  }
  function sectionHtml(slot, title, sub){
    var h = '<div style="font-size:11px;font-weight:900;letter-spacing:.22em;text-transform:uppercase;color:#9a9aa8;margin-bottom:8px;"><span style="color:#e31837;">■</span> ' + title + '</div>' +
      '<div style="font-size:11px;color:#9a9aa8;margin-bottom:10px;">' + sub + '</div>';
    THEME_ORDER.forEach(function(id){ h += cardHtml(slot, THEMES[id]); });
    return h;
  }
  function a11yHtml(){
    var rows = [
      ['highContrast', 'High Contrast', 'Thicker borders, stronger text shadows'],
      ['largeText', 'Large Text', 'Bigger menu + HUD text'],
      ['reduceMotion', 'Reduce Motion', 'No transitions or animations in the UI']
    ];
    var h = '<div style="font-size:11px;font-weight:900;letter-spacing:.22em;text-transform:uppercase;color:#9a9aa8;margin-bottom:8px;"><span style="color:#e31837;">■</span> Accessibility</div>' +
      '<div style="font-size:11px;color:#9a9aa8;margin-bottom:10px;">Works with any theme.</div>';
    rows.forEach(function(r){
      var on = !!state.a11y[r[0]];
      h += '<div style="display:flex;align-items:center;justify-content:space-between;gap:12px;background:#16161f;border:1px solid rgba(255,255,255,.08);border-radius:6px;padding:12px 14px;margin-bottom:8px;">' +
        '<div><div style="font-size:14px;font-weight:900;text-transform:uppercase;letter-spacing:.05em;">' + r[1] + '</div>' +
        '<div style="font-size:11px;color:#9a9aa8;font-weight:700;">' + r[2] + '</div></div>' +
        '<button type="button" data-a11y="' + r[0] + '" style="background:' + (on ? '#e31837' : '#0d0d14') + ';color:' + (on ? '#fff' : '#9a9aa8') + ';border:1px solid rgba(255,255,255,' + (on ? '.35' : '.08') + ');border-radius:5px;padding:7px 14px;font-size:12px;font-weight:900;letter-spacing:.1em;text-transform:uppercase;cursor:pointer;flex-shrink:0;">' + (on ? 'On' : 'Off') + '</button></div>';
    });
    return h;
  }
  function renderPicker(){
    var el = panelEl();
    el.querySelector('#bUITMenuSec').innerHTML = sectionHtml('menu', 'Menu Style', 'Main menu, play menu, pause menu, buttons.');
    el.querySelector('#bUITHudSec').innerHTML = sectionHtml('hud', 'HUD Style', 'Health bars, names, meters during a match.');
    el.querySelector('#bUITA11ySec').innerHTML = a11yHtml();
    el.querySelectorAll('[data-slot]').forEach(function(b){
      b.addEventListener('click', function(){
        set(b.getAttribute('data-slot'), b.getAttribute('data-theme'));
        renderPicker();
      });
    });
    el.querySelectorAll('[data-a11y]').forEach(function(b){
      b.addEventListener('click', function(){
        var k = b.getAttribute('data-a11y');
        setA11y(k, !state.a11y[k]);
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
      if (cur === 'pause') gameState = 'pause_ui_themes';
      else if (cur === 'menu') gameState = 'menu_ui_themes';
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
  // Play-menu UI THEMES tile + pause-menu UI THEMES button (same retry
  // pattern as the 2K26 UI brick's SETTINGS install).
  (function installButtons(n){
    var wired = 0;
    try{
      var pm = document.querySelector('#pauseMenu .menu-btn-grid');
      if (pm && !document.getElementById('btnPauseUiThemes')){
        var b = document.createElement('button');
        b.className = 'menu-btn'; b.id = 'btnPauseUiThemes';
        b.innerHTML = 'UI THEMES <span class="arrow">▶</span>';
        pm.appendChild(b);
        b.addEventListener('click', openPicker);
        wired++;
      } else if (document.getElementById('btnPauseUiThemes')) wired++;
    }catch(e){}
    try{
      var grid = document.querySelector('#playMenu .play-grid');
      if (grid && !document.getElementById('pmUiThemes')){
        var t = document.createElement('button');
        t.className = 'play-mode'; t.id = 'pmUiThemes';
        t.innerHTML = '<span class="pm-ico">🎨</span><span class="pm-t">UI THEMES</span>' +
          '<span class="pm-d">Every game\'s look — menus, HUD, mix and match</span>';
        grid.appendChild(t);
        t.addEventListener('click', openPicker);
        wired++;
      } else if (document.getElementById('pmUiThemes')) wired++;
    }catch(e){}
    if (wired < 2 && (n || 0) < 80) setTimeout(function(){ installButtons((n || 0) + 1); }, 300);
  })(0);

  // ── inbound messages from the parent frame (GameClient) ────────────────────
  window.addEventListener('message', function(ev){
    var d = ev && ev.data;
    if (!d || typeof d !== 'object' || typeof d.type !== 'string') return;
    try{
      if (d.type === 'BANNON_SET_UI_THEME'){
        if (d.menu) set('menu', d.menu);
        if (d.hud) set('hud', d.hud);
        if (d.a11y && typeof d.a11y === 'object'){
          Object.keys(d.a11y).forEach(function(k){ setA11y(k, d.a11y[k]); });
        }
      }
    }catch(e){}
  });

  // ── boot ───────────────────────────────────────────────────────────────────
  apply();

  // ── public API ─────────────────────────────────────────────────────────────
  window.BANNON_UI_THEMES = {
    list: list, get: function(){ return { menu: state.menu, hud: state.hud, a11y: state.a11y }; },
    set: set, setA11y: setA11y, openPicker: openPicker, closePicker: closePicker,
    get enabled(){ return enabled; },
    set enabled(v){
      enabled = !!v;
      apply();
    },
    status: function(){
      return {
        enabled: enabled, menu: state.menu, hud: state.hud, a11y: state.a11y,
        themes: THEME_ORDER.slice(),
        pauseButton: !!document.getElementById('btnPauseUiThemes'),
        playTile: !!document.getElementById('pmUiThemes'),
        panelOpen: (function(){ var e = document.getElementById(PANEL_ID); return !!(e && e.style.display === 'block'); })()
      };
    }
  };
  try{ console.log('%c[BANNON_UI_THEMES] live — ' + THEME_ORDER.length + ' themes, menu=' + state.menu + ' hud=' + state.hud, 'color:#7CFC00'); }catch(e){}
})();
