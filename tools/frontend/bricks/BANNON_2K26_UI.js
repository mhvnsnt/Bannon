// BANNON_2K26_UI — 2K26 UI/HUD/menus/settings, wired into the engine.
//
// 2K26 UI pull (workstream 4 of the FULL 2K26 PULL), 2026-11-20.
//
// CANONICAL SOURCE: this file. Do NOT hand-edit the brick inside
// BANNON_v150.html / BANNON_v150.src.html — edit here and re-run
// tools/frontend/inject_2k26_ui.py, which injects this brick into both files.
//
// What this brick does (all additive; nothing existing moves):
//   1. SETTINGS — the engine's first real settings surface. BANNON_SETTINGS_MENU
//      already held settings (volume, blood, cameraShake, hardcore, matchMusic,
//      graphicsQuality) but had NO panel and NO button, and nothing consumed
//      volume/blood/cameraShake/hardcore/graphicsQuality at all. This brick
//      adds the missing applications + the 2K26-mapped rows:
//        difficulty   -> the engine's `difficulty` global (0/1/2 =
//                        ROOKIE/VETERAN/LEGEND) + #diffName + saveMatchState()
//                        (the engine's own persistence). Real: damage, AI
//                        block chance, AI aggression all read it.
//        musicVolume  -> BANNON_SETTINGS.volume + BANNON_JUKEBOX.setVolume.
//                        The stored volume finally does something.
//        matchMusic   -> BANNON_JUKEBOX.setMatchMusic (already applied by the
//                        settings menu itself; this brick adds set semantics).
//        lowerThird / subtitles -> BANNON_PRESENT.set (own persistence).
//        blood / cameraShake / hardcore / graphicsQuality -> stored in
//                        BANNON_SETTINGS, shown in the panel as STORED-ONLY
//                        (no engine system reads them yet — honest, not hidden).
//   2. SETTINGS PANEL — a K2-styled overlay (2K red, dark panels) opened from
//      the pause menu (new SETTINGS button) and from the play menu (new
//      SETTINGS tile, the same pattern as the saves brick's SAVES tile).
//      A menu, not a during-play element — the presentation standard's
//      no-text-during-play rule does not apply to menus, and the panel never
//      shows while a match is live (it only opens from pause/menu states).
//   3. MODE DOORS — BANNON_OPEN_MODE (from GameClient's 2K26 tile menu) clicks
//      the engine's real play-menu mode buttons (pmExhibition/pmCareer/
//      pmUniverse/pmGodWithin/pmFreeRoam/pmTraining). The saves brick makes
//      the first click reload into the mode's save when needed, so the brick
//      leaves a pending-mode flag in localStorage and finishes the entry on
//      the next boot; when no reload happens the flag is cleared 1.5 s after
//      the click, once the mode is visibly entered.
//   4. MESSAGE IN — BANNON_SET_SETTINGS {settings} from GameClient applies
//      each key through set(); BANNON_OPEN_MODE {mode} opens a mode. This is
//      the brick's own listener (the frontend brick has its own — multiple
//      listeners are fine).
//
// Presentation standard: this brick adds NO on-screen text during play.
// The panel is a menu overlay; the only in-match effect of any setting is
// the lower-third/subtitles toggles, which go through BANNON_PRESENT.
(function(){
  'use strict';
  if (typeof window === 'undefined') return;
  if (window.BANNON_2K26_UI) return;

  var LS_PENDING_MODE = 'bannon_2k26_pending_mode';
  function lsGet(k){ try{ return window.localStorage.getItem(k); }catch(e){ return null; } }
  function lsSet(k, v){ try{ window.localStorage.setItem(k, v); }catch(e){} }
  function lsDel(k){ try{ window.localStorage.removeItem(k); }catch(e){} }

  // ── the settings store (extends BANNON_SETTINGS_MENU, never replaces it) ──
  function SM(){ return window.BANNON_SETTINGS_MENU || null; }
  function settingsMenuGet(){
    try{ var sm = SM(); if (sm && sm.get) return sm.get(); }catch(e){}
    return {};
  }
  function settingsMenuSave(){
    try{ var sm = SM(); if (sm && sm.save) sm.save(); }catch(e){}
  }
  function settingsMenuToggle(key){
    try{ var sm = SM(); if (sm && sm.toggle) sm.toggle(key); }catch(e){}
  }
  function diffNames(){
    try{ return (typeof DIFF_NAMES !== 'undefined') ? DIFF_NAMES : ['ROOKIE','VETERAN','LEGEND']; }catch(e){ return ['ROOKIE','VETERAN','LEGEND']; }
  }
  function getDifficulty(){
    try{ return (typeof difficulty !== 'undefined') ? difficulty : 1; }catch(e){ return 1; }
  }
  function presentOpts(){
    try{ return (window.BANNON_PRESENT && window.BANNON_PRESENT.opts) ? window.BANNON_PRESENT.opts() : { lowerThird:true, subtitles:false }; }catch(e){ return { lowerThird:true, subtitles:false }; }
  }

  function get(){
    var sm = settingsMenuGet();
    var pr = presentOpts();
    return {
      difficulty: diffNames()[getDifficulty()] || 'VETERAN',
      musicVolume: Math.round(100 * (typeof sm.volume === 'number' ? sm.volume : 0.8)),
      matchMusic: !!sm.matchMusic,
      lowerThird: !!pr.lowerThird,
      subtitles: !!pr.subtitles,
      blood: !!sm.blood,
      cameraShake: !!sm.cameraShake,
      hardcore: !!sm.hardcore,
      graphicsQuality: sm.graphicsQuality || 'High'
    };
  }

  // Apply one setting. Returns true when the value changed something real.
  function set(key, value){
    var sm = SM();
    if (key === 'difficulty'){
      var names = diffNames();
      var ix = (typeof value === 'number') ? value : names.indexOf(String(value).toUpperCase());
      if (ix < 0 || ix > 2) return false;
      try{
        if (typeof difficulty === 'undefined') return false;
        difficulty = ix;
        var dn = document.getElementById('diffName');
        if (dn) dn.textContent = names[ix];
        if (typeof saveMatchState === 'function') saveMatchState();
        return true;
      }catch(e){ return false; }
    }
    if (key === 'musicVolume'){
      var v = Math.max(0, Math.min(100, Number(value) || 0)) / 100;
      try{ if (sm && sm.get) sm.get().volume = v; settingsMenuSave(); }catch(e){}
      try{ var J = window.BANNON_JUKEBOX; if (J && J.setVolume) J.setVolume(v); }catch(e){}
      return true;
    }
    if (key === 'matchMusic'){
      var want = !!value;
      try{
        if (sm && sm.get && sm.get().matchMusic !== want) settingsMenuToggle('matchMusic');
        else { var J2 = window.BANNON_JUKEBOX; if (J2 && J2.setMatchMusic) J2.setMatchMusic(want); }
      }catch(e){}
      return true;
    }
    if (key === 'lowerThird' || key === 'subtitles'){
      try{ if (window.BANNON_PRESENT && window.BANNON_PRESENT.set) window.BANNON_PRESENT.set(key, !!value); }catch(e){}
      return true;
    }
    // stored-only rows: persisted through the settings menu, applied by
    // nobody (yet). The panel labels them honestly.
    if (key === 'blood' || key === 'cameraShake' || key === 'hardcore'){
      try{ if (sm && sm.get && !!sm.get()[key] !== !!value) settingsMenuToggle(key); }catch(e){}
      return true;
    }
    if (key === 'graphicsQuality'){
      var q = ['Low','Medium','High'];
      if (q.indexOf(value) < 0) return false;
      try{
        if (sm && sm.get){
          var guard = 0;
          while (sm.get().graphicsQuality !== value && guard++ < 3) settingsMenuToggle('graphicsQuality');
        }
      }catch(e){}
      return true;
    }
    return false;
  }

  // ── boot: apply the stored settings that nothing else applies ─────────────
  // The stored music volume never reached the jukebox before (nothing read
  // BANNON_SETTINGS.volume). Difficulty + presentation toggles restore
  // themselves through their own systems; the volume needs this push.
  (function bootApply(){
    try{
      var sm = settingsMenuGet();
      var J = window.BANNON_JUKEBOX;
      if (J && J.setVolume && typeof sm.volume === 'number') J.setVolume(sm.volume);
    }catch(e){}
    try{
      var dn = document.getElementById('diffName');
      if (dn) dn.textContent = diffNames()[getDifficulty()] || dn.textContent;
    }catch(e){}
  })();

  // ── mode doors ─────────────────────────────────────────────────────────────
  var MODE_BUTTONS = {
    EXHIBITION: 'pmExhibition', CAREER: 'pmCareer', UNIVERSE: 'pmUniverse',
    GOD_WITHIN: 'pmGodWithin', FREE_ROAM: 'pmFreeRoam', TRAINING: 'pmTraining'
  };
  function gs(){
    try{ return (typeof gameState !== 'undefined') ? gameState : null; }catch(e){ return null; }
  }
  function openMode(mode){
    var id = MODE_BUTTONS[String(mode || '').toUpperCase()];
    if (!id) return false;
    var el = document.getElementById(id);
    if (!el) return false;
    // The saves brick's capture-phase handler reloads into the mode's save
    // on the first click when the current save is a different mode. Leave
    // the flag so the boot check below finishes the entry after reload.
    lsSet(LS_PENDING_MODE, String(mode).toUpperCase());
    try{ el.click(); }catch(e){ lsDel(LS_PENDING_MODE); return false; }
    // No reload happened (already in the mode's save): the mode is entered
    // within ~1.5 s — clear the flag so the next boot doesn't re-enter it.
    setTimeout(function(){
      try{ if (gs() !== 'menu') lsDel(LS_PENDING_MODE); }catch(e){}
    }, 1500);
    return true;
  }
  // Boot check: finish a mode entry whose first click reloaded the page.
  (function finishPendingMode(n){
    var pend = lsGet(LS_PENDING_MODE);
    if (!pend) return;
    var curMode = null;
    try{ curMode = window.BANNON_SAVES && window.BANNON_SAVES.current ? (window.BANNON_SAVES.current() || {}).mode : null; }catch(e){}
    if (curMode && curMode !== pend){
      // still in the wrong save — the reload already happened once; don't loop.
      lsDel(LS_PENDING_MODE);
      return;
    }
    var id = MODE_BUTTONS[pend];
    var el = id ? document.getElementById(id) : null;
    if (el && gs() === 'menu'){
      try{ el.click(); }catch(e){}
      lsDel(LS_PENDING_MODE);
      return;
    }
    if ((n || 0) < 40) setTimeout(function(){ finishPendingMode((n || 0) + 1); }, 500);
    else lsDel(LS_PENDING_MODE);
  })(0);

  // ── settings panel ─────────────────────────────────────────────────────────
  // K2-styled (2K red #e31837 on dark panels, same as the React K2 kit).
  // Opens from pause (SETTINGS button in pauseMenu) and from the play menu
  // (SETTINGS tile). Closes back to wherever it came from.
  var PANEL_ID = 'bannon2k26Settings';
  var _from = null; // { gs, overlay }
  function panelEl(){
    var el = document.getElementById(PANEL_ID);
    if (el) return el;
    el = document.createElement('div');
    el.id = PANEL_ID;
    el.style.cssText = 'display:none;position:fixed;inset:0;z-index:99990;background:linear-gradient(180deg,#14141f 0%,#0a0a0f 55%,#050508 100%);color:#f5f5f7;font-family:system-ui,sans-serif;overflow-y:auto;padding:28px 20px 40px;box-sizing:border-box;';
    el.innerHTML =
      '<div style="max-width:640px;margin:0 auto;">' +
      '<div style="font-size:11px;font-weight:900;letter-spacing:.22em;text-transform:uppercase;color:#9a9aa8;"><span style="color:#e31837;">Bannon</span> &nbsp;Extras / Options</div>' +
      '<h1 style="font-size:26px;font-weight:900;text-transform:uppercase;letter-spacing:.04em;margin:6px 0 4px;">Options</h1>' +
      '<div style="font-size:12px;color:#9a9aa8;margin-bottom:18px;">2K26 Options, mapped onto what Bannon actually has. Dimmed rows are stored, not applied yet.</div>' +
      '<div id="b2k26Rows" style="display:flex;flex-direction:column;gap:8px;"></div>' +
      '<button id="b2k26Back" type="button" style="margin-top:20px;background:linear-gradient(90deg,#c8102e,#e31837 45%,#b3122c);color:#fff;border:1px solid rgba(255,255,255,.35);border-radius:6px;padding:11px 22px;font-size:13px;font-weight:900;letter-spacing:.14em;text-transform:uppercase;cursor:pointer;">Back</button>' +
      '</div>';
    document.body.appendChild(el);
    el.querySelector('#b2k26Back').addEventListener('click', closeSettings);
    return el;
  }
  function rowHtml(key, label, sub, control, dim){
    return '<div data-row="' + key + '" style="display:flex;align-items:center;justify-content:space-between;gap:12px;background:#16161f;border:1px solid rgba(255,255,255,.08);border-radius:6px;padding:12px 14px;' + (dim ? 'opacity:.55;' : '') + '">' +
      '<div><div style="font-size:14px;font-weight:900;text-transform:uppercase;letter-spacing:.05em;">' + label + '</div>' +
      '<div style="font-size:11px;color:#9a9aa8;font-weight:700;">' + sub + '</div></div>' +
      '<div style="flex-shrink:0;">' + control + '</div></div>';
  }
  function toggleBtn(key, on){
    return '<button type="button" data-toggle="' + key + '" style="background:' + (on ? '#e31837' : '#0d0d14') + ';color:' + (on ? '#fff' : '#9a9aa8') + ';border:1px solid rgba(255,255,255,' + (on ? '.35' : '.08') + ');border-radius:5px;padding:7px 14px;font-size:12px;font-weight:900;letter-spacing:.1em;text-transform:uppercase;cursor:pointer;">' + (on ? 'On' : 'Off') + '</button>';
  }
  function cycleBtn(key, val){
    return '<button type="button" data-cycle="' + key + '" style="background:#0d0d14;color:#fff;border:1px solid rgba(255,255,255,.08);border-radius:5px;padding:7px 14px;font-size:12px;font-weight:900;letter-spacing:.1em;text-transform:uppercase;cursor:pointer;">' + val + ' &#9656;</button>';
  }
  function renderPanel(){
    var el = panelEl();
    var v = get();
    var rows = el.querySelector('#b2k26Rows');
    rows.innerHTML =
      '<div style="font-size:11px;font-weight:900;letter-spacing:.22em;text-transform:uppercase;color:#9a9aa8;margin-top:6px;"><span style="color:#e31837;">&#9632;</span> Gameplay</div>' +
      rowHtml('difficulty', 'Difficulty', 'Damage, AI block chance, AI aggression', cycleBtn('difficulty', v.difficulty), false) +
      rowHtml('blood', 'Blood', 'Stored — no engine system reads it yet', toggleBtn('blood', v.blood), true) +
      rowHtml('hardcore', 'Hardcore Rules', 'Stored — no engine system reads it yet', toggleBtn('hardcore', v.hardcore), true) +
      '<div style="font-size:11px;font-weight:900;letter-spacing:.22em;text-transform:uppercase;color:#9a9aa8;margin-top:10px;"><span style="color:#e31837;">&#9632;</span> Presentation</div>' +
      rowHtml('lowerThird', 'Finisher / Signature Lower-Third', 'The one small lower-third, finishers/signatures/result only', toggleBtn('lowerThird', v.lowerThird), false) +
      rowHtml('subtitles', 'Commentary Subtitles', 'Subtitle lines under the action', toggleBtn('subtitles', v.subtitles), false) +
      rowHtml('cameraShake', 'Camera Shake', 'Stored — no engine system reads it yet', toggleBtn('cameraShake', v.cameraShake), true) +
      rowHtml('graphicsQuality', 'Graphics Quality', 'Stored — no engine system reads it yet', cycleBtn('graphicsQuality', v.graphicsQuality), true) +
      '<div style="font-size:11px;font-weight:900;letter-spacing:.22em;text-transform:uppercase;color:#9a9aa8;margin-top:10px;"><span style="color:#e31837;">&#9632;</span> Audio</div>' +
      rowHtml('musicVolume', 'Music Volume', 'Menu + jukebox volume', '<span style="display:flex;align-items:center;gap:8px;"><input type="range" min="0" max="100" value="' + v.musicVolume + '" data-slider="musicVolume" style="width:110px;accent-color:#e31837;"><span style="font-size:12px;font-weight:900;width:28px;text-align:right;">' + v.musicVolume + '</span></span>', false) +
      rowHtml('matchMusic', 'Match Music', 'Music during matches (off: crowd + commentary)', toggleBtn('matchMusic', v.matchMusic), false);
    rows.querySelectorAll('[data-toggle]').forEach(function(b){
      b.addEventListener('click', function(){ var k = b.getAttribute('data-toggle'); set(k, !get()[k]); renderPanel(); });
    });
    rows.querySelectorAll('[data-cycle]').forEach(function(b){
      b.addEventListener('click', function(){
        var k = b.getAttribute('data-cycle');
        var opts = k === 'difficulty' ? diffNames() : ['Low','Medium','High'];
        var cur = get()[k];
        set(k, opts[(opts.indexOf(cur) + 1) % opts.length]);
        renderPanel();
      });
    });
    rows.querySelectorAll('[data-slider]').forEach(function(s){
      s.addEventListener('input', function(){ set(s.getAttribute('data-slider'), Number(s.value)); var n = s.parentNode.querySelector('span'); if (n) n.textContent = s.value; });
    });
  }
  function visibleOverlay(){
    var ids = ['pauseMenu','playMenu','mainMenu'];
    for (var i = 0; i < ids.length; i++){
      var e = document.getElementById(ids[i]);
      if (e && !e.classList.contains('hidden') && e.style.display !== 'none') return ids[i];
    }
    return null;
  }
  function openSettings(){
    _from = { gs: gs(), overlay: visibleOverlay() };
    renderPanel();
    var el = panelEl();
    el.style.display = 'block';
    try{
      var cur = gs();
      if (cur === 'pause') gameState = 'pause_settings';
      else if (cur === 'menu') gameState = 'menu_settings';
    }catch(e){}
    try{ if (typeof hideAll === 'function') hideAll(); }catch(e){}
    el.style.display = 'block';
  }
  function closeSettings(){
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
  // Escape closes the panel (the engine's own key handler ignores
  // pause_settings/menu_settings, so there is no double-handling).
  window.addEventListener('keydown', function(e){
    if ((e.key === 'Escape' || e.key === 'Esc')){
      var el = document.getElementById(PANEL_ID);
      if (el && el.style.display === 'block'){ closeSettings(); }
    }
  });
  // Pause-menu SETTINGS button (first grid, after MAIN MENU) + play-menu
  // SETTINGS tile (same pattern as the saves brick's SAVES tile).
  (function installButtons(n){
    var wired = 0;
    try{
      var pm = document.querySelector('#pauseMenu .menu-btn-grid');
      if (pm && !document.getElementById('btnPauseSettings')){
        var b = document.createElement('button');
        b.className = 'menu-btn'; b.id = 'btnPauseSettings';
        b.innerHTML = 'SETTINGS <span class="arrow">▶</span>';
        pm.appendChild(b);
        b.addEventListener('click', openSettings);
        wired++;
      } else if (document.getElementById('btnPauseSettings')) wired++;
    }catch(e){}
    try{
      var grid = document.querySelector('#playMenu .play-grid');
      if (grid && !document.getElementById('pmSettings')){
        var t = document.createElement('button');
        t.className = 'play-mode'; t.id = 'pmSettings';
        t.innerHTML = '<span class="pm-ico">⚙️</span><span class="pm-t">SETTINGS</span>' +
          '<span class="pm-d">Difficulty, presentation, audio — 2K26 Options</span>';
        grid.appendChild(t);
        t.addEventListener('click', openSettings);
        wired++;
      } else if (document.getElementById('pmSettings')) wired++;
    }catch(e){}
    if (wired < 2 && (n || 0) < 80) setTimeout(function(){ installButtons((n || 0) + 1); }, 300);
  })(0);

  // ── inbound messages from the parent frame (GameClient) ────────────────────
  window.addEventListener('message', function(ev){
    var d = ev && ev.data;
    if (!d || typeof d !== 'object' || typeof d.type !== 'string') return;
    try{
      if (d.type === 'BANNON_SET_SETTINGS' && d.settings && typeof d.settings === 'object'){
        Object.keys(d.settings).forEach(function(k){ set(k, d.settings[k]); });
      }
      else if (d.type === 'BANNON_OPEN_MODE' && d.mode){ openMode(d.mode); }
    }catch(e){}
  });

  // ── public API ─────────────────────────────────────────────────────────────
  window.BANNON_2K26_UI = {
    get: get, set: set, openSettings: openSettings, closeSettings: closeSettings,
    openMode: openMode,
    status: function(){
      return {
        settingsMenu: !!SM(), present: !!window.BANNON_PRESENT,
        jukebox: !!window.BANNON_JUKEBOX, saves: !!window.BANNON_SAVES,
        pauseButton: !!document.getElementById('btnPauseSettings'),
        playTile: !!document.getElementById('pmSettings'),
        panelOpen: (function(){ var e = document.getElementById(PANEL_ID); return !!(e && e.style.display === 'block'); })(),
        pendingMode: lsGet(LS_PENDING_MODE),
        values: get()
      };
    }
  };
  try{ console.log('%c[BANNON_2K26_UI] live — 2K26 settings + panel + mode doors','color:#7CFC00'); }catch(e){}
})();
