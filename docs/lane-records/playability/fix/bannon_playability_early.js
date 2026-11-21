// === BANNON_PLAYABILITY (early half) — START ===
// BANNON PLAYABILITY, EARLY HALF — make the web game PLAYABLE on a phone.
// (Mars's #1 priority, 2026-11-20; the five phone bugs are documented in the
// late half, before </html>, and in DIAGNOSIS.md.)
//
// WHY TWO HALVES: the first version of this brick lived entirely at the end of
// the file (before </html>) — and the verification run proved that DOES NOT
// WORK. Under phone conditions (SwiftShader, CPU throttling) the 4MB file's
// execution interleaves with GLB parses that block the main thread for 10-120s
// EACH, so the parser took ~1100 SECONDS to reach the end brick. The menu was
// up at 126s, the match started at ~370s — all before the brick existed. The
// gate never opened (gateOpens 0), the fighters bound DURING the fight, and the
// run proved the end-brick-only design is dead on arrival.
//   This half sits right after the vendor scripts (~line 550, seconds into the
// parse) and installs everything via POLLERS: each hook lands the moment its
// target appears, instead of waiting for the whole file. The late half (before
// </html>) only carries the Fighter.update guard, which MUST be outermost.
//   The startFight gate installs ONCE, the moment the base startFight is
// defined (line ~15964) — the later bricks (multi-man spawn ~39661, PERF
// prewarm ~59702) then wrap AROUND it, which is exactly right: they capture my
// gate as their _origStart/sf, so the gate sits just above the base function
// and their post-call code (multi-man spawn, prewarm timers) runs after the
// real start. finish() calls the CURRENT window.startFight with a _passThrough
// flag so the outer wrappers' post-call code runs on the REAL match pair, not
// the preview pair. NEVER re-wrap startFight after install: re-wrapping
// around a brick that captured my wrapper recurses (wrapper -> brick -> wrapper).
//
// DEFENSIVE: works WITH and WITHOUT BANNON_LOAD_GATE / BANNON_GAMEFEEL. Every
// hook is typeof-guarded and poller-capped; if a target never appears the
// poller gives up silently after ~400 attempts, never an error.
// ============================================================================================
(function(){
  'use strict';
  if (window.BANNON_PLAYABILITY) return;   // idempotent — never double-install

  var GATE_TIMEOUT_MS = 120000;  // per match start, then the failure UI offers retry
  var BOOT_CEILING_MS = 75000;   // the boot screen's own last-resort, preserved
  var RESIZE_DEBOUNCE_MS = 150;
  var RESIZE_MIN_CHANGE = 0.02;  // ignore dimension changes under 2% (URL bar)
  var CTX_RELOAD_MS = 8000;      // offer reload if the context isn't back by then
  var POLL_MAX = 400;            // poller attempts before giving up (~100s of free thread)

  var ST = { gateOpens: 0, gateWaits: 0, gateTimeouts: 0, gateProceeds: 0,
             ctxLost: 0, ctxRestored: 0, throws: [], gateInstalled: false,
             cacheBound: 0, cacheJoined: 0 };

  // ── WATCHDOG KNOBS: the engine's _procWatchdog reveals the PROCEDURAL body
  // when a parse exceeds its 60s ceiling (and on 9s of byte-silence) — that IS
  // Mars's bug #1, and it also marks the fighter _modelFailed while its parse
  // is still running. The gate's failure UI (retry / deliberate placeholder /
  // back) replaces the automatic reveal: the PLAYER chooses, per his rule.
  // Raise the knobs so the watchdog only fires on a load hung for 10+ minutes,
  // not a slow parse. Respects an explicit setting (only fills in nulls).
  try{
    if (window.PROC_CEILING_MS == null) window.PROC_CEILING_MS = 600000;
    if (window.PROC_STALL_MS == null) window.PROC_STALL_MS = 600000;
  }catch(e){}

  // ── PARSE CACHE (ported from BANNON_LOAD_GATE #153 — the gate NEEDS it) ──────────
  // Without a cache the gate waits on the PREVIEW pair and startFight's rebuild
  // re-parses both GLBs from scratch (base branch has no cache) — the match
  // still starts invisible, one re-parse later. The cache banks a pristine
  // SkeletonUtils.clone of each parsed scene; a rebuild binds a fresh clone in
  // milliseconds. The helpers are ||-guarded: on the live branch (which already
  // defines them) these are no-ops; on the base branch they define the cache.
  // Clones share geometries/materials with the original — memory cost is
  // Object3D nodes + skeletons only, not buffers. Without THREE.SkeletonUtils
  // the cache stays OFF and loads behave exactly as before (a plain
  // Object3D.clone would share ONE skeleton between two live fighters).
  try{
    window.__MODEL_TIMING = window.__MODEL_TIMING || { requests: [], binds: [],
      cacheHits: 0, cachePuts: 0, preloadDone: 0, preloadQueued: 0, preloadSkipped: 0 };
    window.__glbCacheStore = window.__glbCacheStore || {};
    window.__glbCacheCan = window.__glbCacheCan || function(){
      return (typeof THREE !== 'undefined' && THREE.SkeletonUtils &&
              typeof THREE.SkeletonUtils.clone === 'function');
    };
    window.__glbCachePut = window.__glbCachePut || function(url, gltf){
      if (!url || !gltf || gltf.__fromCache || !window.__glbCacheCan()) return false;
      var C = window.__glbCacheStore;
      if (C[url]) return true;
      try{
        C[url] = { scene: THREE.SkeletonUtils.clone(gltf.scene),
                   at: (typeof performance !== 'undefined' ? performance.now() : Date.now()) };
        window.__MODEL_TIMING.cachePuts++;
        var keys = Object.keys(C);
        if (keys.length > 64){ delete C[keys[0]]; }   // oldest out (insertion-ordered)
        return true;
      }catch(e){ try{ delete C[url]; }catch(_){} return false; }
    };
    window.__glbCacheClone = window.__glbCacheClone || function(url){
      var ent = url && window.__glbCacheStore[url];
      if (!ent || !window.__glbCacheCan()) return null;
      try{ window.__MODEL_TIMING.cacheHits++; return THREE.SkeletonUtils.clone(ent.scene); }
      catch(e){ return null; }
    };
  }catch(e){}

  function now(){ return (typeof performance !== 'undefined' ? performance.now() : Date.now()); }
  // The engine declares `let fighters = []` at the top level (line 3182) — a
  // top-level `let` lives in the declarative environment, NOT on window, so
  // `window.fighters` is ALWAYS undefined. The helper is named getFighters
  // (not fighters) so it doesn't shadow the global it reads. The try/catch
  // covers the temporal dead zone: before line 3182 executes, even `typeof
  // fighters` throws. (Round 5 caught this: the gate read window.fighters,
  // saw no fighters in every run, and took the "nothing to wait for" fallback
  // — the gate NEVER actually gated anything until this fix.)
  function getFighters(){ try{ return (typeof fighters !== 'undefined' && fighters) ? fighters : []; }catch(e){ return []; } }
  function gameStateOf(){ try{ return (typeof gameState !== 'undefined') ? gameState : null; }catch(e){ return null; } }
  function fighterName(f){ try{ return ((f.opts && f.opts.name) || '?').replace(/_/g, ' '); }catch(e){ return '?'; } }

  // A fighter is SETTLED when nothing more is coming for it: bound, deliberately
  // procedural, or GENUINELY failed. _modelFailed ALONE does not mean failed:
  // the engine's _procWatchdog sets it when a parse exceeds its ceiling while
  // the parse is STILL RUNNING (a false alarm — the load lands later and clears
  // it). The discriminator is _modelInFlight: the watchdog never touches it,
  // while every genuine failure path clears it (removeFighterModel) and every
  // bind clears it ("this one landed"). Failed + in-flight = still loading.
  function fighterState(f){
    if (!f) return 'none';
    if (f.model) return 'bound';
    if (f._forceProc) return 'procedural';
    if (f._modelFailed && !f._modelInFlight) return 'failed';
    if (f._modelStalled) return 'stalled';
    if (f._charModelRequested) return 'loading';
    return 'none';
  }
  function allSettled(fs){
    for (var i = 0; i < fs.length; i++){
      var s = fighterState(fs[i]);
      if (s !== 'bound' && s !== 'procedural' && s !== 'failed') return false;
    }
    return true;
  }
  function anyFailed(fs){
    for (var i = 0; i < fs.length; i++) if (fighterState(fs[i]) === 'failed') return true;
    return false;
  }

  // ── LOADING SCREEN (boot-screen visual language; shows BEFORE the bell) ─────────────
  var LS = null, lsBar = null, lsPhase = null, lsRows = null, lsBtns = null;
  var LS_TIPS = [
    'A pin is not a button. Put both shoulders on the mat where the referee can see them.',
    'Weight is real. Lifting someone heavier drains you and can botch the move.',
    'The ropes remember. Momentum off them is real physics, not an animation.'
  ];
  var lsTipTimer = null;
  function buildLoadingScreen(){
    if (LS) return LS;
    var d = document.createElement('div');
    d.id = 'bannonLoadScreen';
    d.style.cssText = 'position:fixed;inset:0;z-index:100001;background:#07080b;color:#e8e2d4;' +
      'display:none;flex-direction:column;align-items:center;justify-content:center;' +
      'font:600 13px/1.5 ui-monospace,SFMono-Regular,Menlo,monospace;-webkit-tap-highlight-color:transparent';
    d.innerHTML =
      '<div style="font:900 42px/1 ui-monospace,monospace;letter-spacing:6px;color:#ffd23f;' +
      'text-shadow:0 0 28px rgba(255,210,63,.35)">BANNON</div>' +
      '<div style="margin-top:6px;font-size:10px;letter-spacing:3px;opacity:.5">OFF THE TOP ROPE</div>' +
      '<div style="margin-top:26px;width:min(74vw,420px);height:5px;border-radius:3px;' +
      'background:rgba(255,255,255,.10);overflow:hidden">' +
      '<div id="bannonLoadBar" style="height:100%;width:0%;border-radius:3px;' +
      'background:linear-gradient(90deg,#7a0000,#ffd23f);transition:width .28s ease"></div></div>' +
      '<div id="bannonLoadPhase" style="margin-top:12px;font-size:11px;letter-spacing:1.5px;opacity:.85">loading wrestlers</div>' +
      '<div id="bannonLoadRows" style="margin-top:14px;font-size:11px;letter-spacing:1px;opacity:.8;text-align:center;line-height:1.9"></div>' +
      '<div id="bannonLoadBtns" style="margin-top:18px;display:none;gap:10px;flex-wrap:wrap;justify-content:center">' +
      '<button id="bannonLoadRetry" style="padding:10px 18px;border-radius:8px;border:1px solid #ff7a1a;background:#2a1408;color:#ffd9a8;font:bold 12px inherit;letter-spacing:1px;cursor:pointer">RETRY</button>' +
      '<button id="bannonLoadPlaceholder" style="padding:10px 18px;border-radius:8px;border:1px solid #666;background:#1a1a1a;color:#ccc;font:bold 12px inherit;letter-spacing:1px;cursor:pointer">USE PLACEHOLDER BODY</button>' +
      '<button id="bannonLoadBack" style="padding:10px 18px;border-radius:8px;border:1px solid #666;background:#1a1a1a;color:#ccc;font:bold 12px inherit;letter-spacing:1px;cursor:pointer">BACK</button>' +
      '</div>' +
      '<div id="bannonLoadTip" style="position:absolute;bottom:34px;left:50%;transform:translateX(-50%);' +
      'max-width:78vw;text-align:center;font-size:11px;line-height:1.6;opacity:.55"></div>';
    document.body.appendChild(d);
    LS = d;
    lsBar = document.getElementById('bannonLoadBar');
    lsPhase = document.getElementById('bannonLoadPhase');
    lsRows = document.getElementById('bannonLoadRows');
    lsBtns = document.getElementById('bannonLoadBtns');
    return LS;
  }
  function showLoading(){
    buildLoadingScreen();
    LS.style.display = 'flex';
    if (lsBtns) lsBtns.style.display = 'none';
    var tip = document.getElementById('bannonLoadTip');
    if (tip){
      var ti = Math.floor(Math.random() * LS_TIPS.length);
      tip.textContent = LS_TIPS[ti];
      if (lsTipTimer) clearInterval(lsTipTimer);
      lsTipTimer = setInterval(function(){ ti = (ti + 1) % LS_TIPS.length; tip.textContent = LS_TIPS[ti]; }, 4200);
    }
    // long frames during a parse are EXPECTED — suppress the systems that would
    // read them as a rendering verdict (tier drops reallocate the composer = black
    // frames) and the roster preload that would compete for the main thread.
    try{ ST._savedPerfAuto = window.BANNON_PERF_AUTO; window.BANNON_PERF_AUTO = false; }catch(e){}
    try{ ST._savedPreload = window.LOAD_GATE_PRELOAD; window.LOAD_GATE_PRELOAD = false; }catch(e){}
  }
  function hideLoading(){
    if (LS) LS.style.display = 'none';
    if (lsTipTimer){ clearInterval(lsTipTimer); lsTipTimer = null; }
    try{ if (ST._savedPerfAuto !== undefined) window.BANNON_PERF_AUTO = ST._savedPerfAuto; }catch(e){}
    try{ if (ST._savedPreload !== undefined) window.LOAD_GATE_PRELOAD = ST._savedPreload; }catch(e){}
  }
  function paintLoading(fs){
    if (!LS) return;
    var settled = 0, rows = [];
    for (var i = 0; i < fs.length; i++){
      var f = fs[i], s = fighterState(f);
      if (s === 'bound' || s === 'procedural' || s === 'failed') settled++;
      var label = (s === 'bound') ? 'READY' : (s === 'procedural') ? 'PLACEHOLDER' :
                  (s === 'failed') ? 'UNAVAILABLE' : (s === 'stalled') ? 'STILL LOADING…' : 'LOADING…';
      var col = (s === 'bound') ? '#7CFC00' : (s === 'failed') ? '#ff6b6b' : '#ffd9a8';
      rows.push('<div><span style="color:' + col + '">\u25CF</span> ' + fighterName(f) + ' — ' + label + '</div>');
    }
    var pct = fs.length ? Math.round(settled / fs.length * 100) : 100;
    if (lsBar) lsBar.style.width = pct + '%';
    if (lsRows) lsRows.innerHTML = rows.join('');
    if (lsPhase) lsPhase.textContent = (settled >= fs.length) ? 'ready' : 'loading wrestlers';
  }
  function showLoadFailure(fs, onRetry, onPlaceholder, onBack){
    paintLoading(fs);
    if (lsPhase) lsPhase.textContent = 'a wrestler could not load';
    if (!lsBtns) return;
    lsBtns.style.display = 'flex';
    var rb = document.getElementById('bannonLoadRetry');
    var pb = document.getElementById('bannonLoadPlaceholder');
    var bb = document.getElementById('bannonLoadBack');
    if (rb) rb.onclick = function(){ if (lsBtns) lsBtns.style.display = 'none'; onRetry(); };
    if (pb) pb.onclick = function(){ onPlaceholder(); };
    if (bb) bb.onclick = function(){ onBack(); };
  }

  // ── MATCH-START GATE ─────────────────────────────────────────────────────────────
  // Wraps startFight: a real match start waits for the fighters' models behind the
  // loading screen. A match NEVER starts with invisible fighters.
  var EDITOR_STATES = { caw:1, models:1, creator:1, studio:1, director:1, lab:1,
                        animBrowser:1, pause_creator:1, menu_creator:1, dir:1 };
  function callerIsSync(){
    // Two callers read fighters SYNCHRONOUSLY right after startFight() and would
    // break if the start deferred: bindEditTarget (CAW — returns fighters[0]) and
    // startBookedMatch (God Within — applyToFighter right after). They pass through
    // ungated; they still benefit from the warm cache + deferred crowd. Stack
    // inspection is defensive: if it fails, default to gating (safe for matches).
    try{
      var st = (new Error()).stack || '';
      return st.indexOf('bindEditTarget') >= 0 || st.indexOf('startBookedMatch') >= 0;
    }catch(e){ return false; }
  }
  function shouldGate(){
    try{
      if (window.__PREVIEW_BUILD) return false;                 // select-screen preview
      if (window.__cawPrevState !== undefined) return false;    // creator mannequin build
      var gs = gameStateOf();
      if (gs && EDITOR_STATES[gs]) return false;                // editors build mannequins
      if (callerIsSync()) return false;                         // sync callers (see above)
      return true;
    }catch(e){ return true; }
  }

  var _origStartFight = null, _gateBusy = false, _passThrough = false, _wrappedFn = null;
  function gateStartFight(){
    if (_gateBusy) return;   // a gate is already open — ignore double taps
    ST.gateOpens++;
    var entryGs = gameStateOf();
    var fromSelect = (entryGs === 'menu_select');
    var fs = getFighters().slice(0, 2);
    // No fighters yet (a path that starts a match cold): build the pair once in
    // preview mode so the GLB requests exist, then wait on them. The loading
    // screen covers the whole thing; gameState is restored below.
    if (!fs.length){
      try{
        var savedGs = entryGs;
        window.__PREVIEW_BUILD = true;
        try{ _origStartFight(); }finally{ window.__PREVIEW_BUILD = false; }
        try{ if (typeof gameState !== 'undefined') gameState = savedGs || 'menu'; }catch(e){}
        try{ if (savedGs === 'menu' && typeof show === 'function') show('mainMenu'); }catch(e){}
      }catch(e){}
      fs = getFighters().slice(0, 2);
    }
    // Make sure the loads are actually requested (the base branch never asks for
    // the menu pair's GLBs at boot — the load gate's init call only exists live).
    try{ if (typeof applyCharModels === 'function') applyCharModels(); }catch(e){}
    fs = getFighters().slice(0, 2);

    // --- shared helpers (defined BEFORE the settled check so the failed-at-tap
    // path can use them too — a fighter that already genuinely failed must get
    // the failure UI, not a silent start) ---
    var t0 = now();
    var timer = null;
    var finish = function(proceed){
      if (timer) clearInterval(timer);
      timer = null;
      _gateBusy = false;
      hideLoading();
      if (proceed){ ST.gateProceeds++; proceedToFight(); }
    };
    var back = function(){
      finish(false);
      try{
        if (fromSelect){
          var cs = document.getElementById('charSelect');
          if (cs) cs.classList.add('show');
          try{ if (typeof gameState !== 'undefined') gameState = 'menu_select'; }catch(e){}
        } else {
          if (typeof show === 'function') show('mainMenu');
          try{ if (typeof gameState !== 'undefined') gameState = 'menu'; }catch(e){}
        }
      }catch(e){}
    };
    var retryCount = 0;
    var retry = function(){
      // FAILED loads are dead — always re-request. STALLED/LOADING loads may
      // still be parsing (a slow parse LOOKS stalled: the watchdog flags it
      // after 9s with no bytes, but the parse is CPU-bound, not network-bound),
      // so the first retry only extends the window and lets the in-flight parse
      // finish; a second retry re-requests (a parse should not take 240s+ —
      // it's probably hung, not slow). Re-requesting a live parse wastes it:
      // the stale guard drops the old parse's bind (new reqId) and the base
      // branch has no parse cache to save it.
      retryCount++;
      try{
        var F = getFighters().slice(0, 2);
        for (var i = 0; i < F.length; i++){
          var f = F[i]; if (!f || f.model || f._forceProc) continue;
          if (f._modelFailed || retryCount >= 2){
            f._modelFailed = false; f._modelStalled = false;
            f._modelInFlight = null; f._modelInFlightAt = 0;
          }
        }
        if (typeof applyCharModels === 'function') applyCharModels();
      }catch(e){}
      t0 = now();   // fresh window after a retry
      paintLoading(getFighters().slice(0, 2));
    };
    var placeholder = function(){
      // DELIBERATE placeholder choice (the owner's rule: procedural only when
      // deliberately chosen). Route it through the attire system so the rebuild
      // inside startFight keeps it: MATCH_SETUP p1Alt/p2Alt = 'PROCEDURAL'.
      try{
        var F = getFighters().slice(0, 2);
        var setup = window.MATCH_SETUP || (window.MATCH_SETUP = {});
        for (var i = 0; i < F.length; i++){
          var f = F[i]; if (!f || f.model) continue;
          f._forceProc = true;
          try{ if (typeof setProcVisible === 'function' && f.seg) setProcVisible(f, true); }catch(e){}
          if (i === 0) setup.p1Alt = 'PROCEDURAL';
          if (i === 1) setup.p2Alt = 'PROCEDURAL';
        }
      }catch(e){}
      finish(true);
    };
    var poll = function(){
      try{
        var F = getFighters().slice(0, 2);
        paintLoading(F);
        if (allSettled(F)){
          // settled — but a FAILED fighter needs the player's call, not a silent start
          if (anyFailed(F)){
            if (timer) clearInterval(timer);
            timer = null;
            showLoadFailure(F, function(){ retry(); timer = setInterval(poll, 250); }, placeholder, back);
            return;
          }
          finish(true);
          return;
        }
        if (now() - t0 > GATE_TIMEOUT_MS){
          ST.gateTimeouts++;
          if (timer) clearInterval(timer);
          timer = null;
          showLoadFailure(F, function(){ retry(); timer = setInterval(poll, 250); }, placeholder, back);
        }
      }catch(e){}
    };

    // --- entry ---
    if (!fs.length){
      // no fighters at all (even the preview build made none) — proceed; there
      // is nothing to wait for and blocking here would brick the match
      ST.gateProceeds++;
      proceedToFight();
      return;
    }
    if (allSettled(fs)){
      if (anyFailed(fs)){
        // A fighter GENUINELY failed before the tap (verified round 2: the old
        // code proceeded silently here and the match started invisible). The
        // player decides — retry / placeholder / back — never a silent start.
        ST.gateWaits++;
        _gateBusy = true;
        showLoading();
        showLoadFailure(fs, function(){ retry(); timer = setInterval(poll, 250); }, placeholder, back);
        return;
      }
      // nothing to wait for — proceed immediately, no loading screen
      ST.gateProceeds++;
      proceedToFight();
      return;
    }
    ST.gateWaits++;
    _gateBusy = true;
    showLoading();
    paintLoading(fs);
    timer = setInterval(poll, 250);
  }

  // Proceed to the real fight: call the CURRENT window.startFight (the outermost
  // wrapper — multi-man spawn + PERF prewarm sit outside my gate) with the
  // _passThrough flag set, so the chain re-enters my wrapper and drops straight
  // through to the base startFight. Their post-call code then runs on the REAL
  // match pair (multi-man entrants spawn onto the real fighters, not the preview
  // pair). If my wrapper IS the outermost, the same path calls _origStartFight.
  function proceedToFight(){
    try{
      _passThrough = true;
      try{
        if (typeof window.startFight === 'function') window.startFight();
        else if (_origStartFight) _origStartFight();
      }finally{ _passThrough = false; }
    }catch(e){
      _passThrough = false;
      try{ if (_origStartFight) _origStartFight(); }catch(_){}
    }
  }

  // Install the gate ONCE, the moment startFight exists. NEVER re-wrap: the later
  // bricks capture this wrapper and sit outside it; re-wrapping around them
  // recurses. The late half calls installGate() again as a fallback if the
  // poller capped out before startFight appeared — the __playability flag + the
  // ST.gateInstalled flag make the second call a no-op in the normal case.
  function installGate(){
    try{
      if (ST.gateInstalled) return true;
      if (typeof window.startFight !== 'function') return false;
      if (window.startFight.__playability) { ST.gateInstalled = true; return true; }
      _origStartFight = window.startFight;
      var wrapped = function(){
        if (_passThrough) return _origStartFight.apply(this, arguments);
        if (!shouldGate()) return _origStartFight.apply(this, arguments);
        gateStartFight();
      };
      wrapped.__playability = true;
      for (var k in _origStartFight){ try{ wrapped[k] = _origStartFight[k]; }catch(e){} }
      _wrappedFn = wrapped;
      window.startFight = wrapped;
      ST.gateInstalled = true;
      try{ console.log('%c[BANNON_PLAYABILITY] match-start gate installed', 'color:#7CFC00'); }catch(e){}
      return true;
    }catch(e){ return false; }
  }

  // ── INSTALL POLLERS (each hook lands the moment its target appears) ───────────────
  function poller(fn, ms){
    var n = 0;
    var t = setInterval(function(){
      try{ if (fn() || ++n >= POLL_MAX) clearInterval(t); }catch(e){ clearInterval(t); }
    }, ms);
    try{ if (fn()) clearInterval(t); }catch(e){ clearInterval(t); }
  }

  // startFight: install the gate the moment the base function is defined.
  poller(installGate, 250);

  // Menu-pair preload: the base branch never requests the menu pair's GLBs at
  // boot (the load gate's init() call only exists live). Ask for them the moment
  // the fighters + applyCharModels exist — minutes before the player taps PLAY.
  // applyCharModels skips fighters that already have a model/request, so this is
  // a no-op on the live branch. (KayKit's deferral also kicks the loads off —
  // belt and braces.)
  poller(function(){
    try{
      var F = getFighters();
      if (F.length < 2) return false;
      if (typeof applyCharModels !== 'function') return false;
      applyCharModels();
      return true;
    }catch(e){ return true; }
  }, 500);

  // Boot screen waits for the menu pair: wrap BOOT.hide the moment the boot
  // screen object appears (line ~1306 — before init). Defer the hide until the
  // pair settles, 75s ceiling preserved, tap-to-skip respected. BOOT.hide is
  // defined once and never reassigned, so one wrap is enough.
  poller(function(){
    try{
      var BOOT = window.BANNON_BOOT_SCREEN;
      if (!BOOT || typeof BOOT.hide !== 'function') return false;
      if (BOOT.hide.__playability) return true;
      var _origHide = BOOT.hide;
      var bootSkipped = false;
      var bootEl = document.getElementById('bootScreen');
      if (bootEl){
        var markSkip = function(){ bootSkipped = true; };
        bootEl.addEventListener('click', markSkip);
        bootEl.addEventListener('touchend', markSkip);
      }
      var hideWrapped = function(){
        try{
          var elapsed = now();   // performance.now(): ms since navigation ≈ boot t0
          try{ if (typeof applyCharModels === 'function') applyCharModels(); }catch(e){}
          var fs = getFighters().slice(0, 2);
          var pending = fs.length > 0 && !allSettled(fs);
          if (!bootSkipped && pending && elapsed < BOOT_CEILING_MS){
            try{ if (typeof BOOT.set === 'function') BOOT.set(97, 'loading wrestlers'); }catch(e){}
            setTimeout(function(){ try{ BOOT.hide(); }catch(e){} }, 500);
            return;
          }
        }catch(e){}
        return _origHide.apply(this, arguments);
      };
      hideWrapped.__playability = true;
      BOOT.hide = hideWrapped;
      return true;
    }catch(e){ return true; }
  }, 250);

  // No reallocs mid-match: debounce composer + bloom setSize the moment they
  // exist (setupBloom, ~line 19133). EffectComposer.setSize reallocates EVERY
  // render target (5 bloom mips) and the frame drawn during it is black. Debounce
  // to one realloc per settle, ignore changes under 2% (a URL bar is not a
  // rotation). The objects are created once and never reassigned.
  function debounceSetSize(obj, method){
    try{
      if (!obj || typeof obj[method] !== 'function' || obj[method].__playability) return true;
      var orig = obj[method];
      var timer = null, pending = null;
      var lastW = (obj._width != null) ? obj._width : 0;
      var lastH = (obj._height != null) ? obj._height : 0;
      var wrapped = function(w, h){
        if (lastW && lastH &&
            Math.abs(w - lastW) / lastW < RESIZE_MIN_CHANGE &&
            Math.abs(h - lastH) / lastH < RESIZE_MIN_CHANGE) return;
        pending = [w, h];
        if (timer) clearTimeout(timer);
        timer = setTimeout(function(){
          timer = null;
          if (!pending) return;
          lastW = pending[0]; lastH = pending[1];
          var p = pending; pending = null;
          try{ orig.call(obj, p[0], p[1]); }catch(e){}
        }, RESIZE_DEBOUNCE_MS);
      };
      wrapped.__playability = true;
      obj[method] = wrapped;
      return true;
    }catch(e){ return true; }
  }
  poller(function(){
    try{
      if (!window.__composer && !window.__bloom) return false;
      var done = true;
      if (window.__composer) done = debounceSetSize(window.__composer, 'setSize') && done;
      if (window.__bloom) done = debounceSetSize(window.__bloom, 'setSize') && done;
      return done;
    }catch(e){ return true; }
  }, 500);

  // WebGL context loss: tell the player, offer recovery. three r128
  // preventDefaults + re-inits on restore, but re-uploading the scene takes
  // seconds of black with no message and the match keeps running unseen.
  var CTX = null;
  function ctxOverlay(show, withReload){
    try{
      if (!CTX){
        var d = document.createElement('div');
        d.id = 'bannonCtxCard';
        d.style.cssText = 'position:fixed;inset:0;z-index:100002;background:rgba(7,8,11,.92);' +
          'display:none;flex-direction:column;align-items:center;justify-content:center;' +
          'font:600 13px/1.6 ui-monospace,monospace;color:#e8e2d4;text-align:center;padding:0 24px';
        d.innerHTML = '<div style="font:900 22px/1.2 ui-monospace,monospace;letter-spacing:3px;color:#ffd23f">GRAPHICS RECOVERING</div>' +
          '<div style="margin-top:10px;opacity:.75">the picture dropped out — bringing it back</div>' +
          '<button id="bannonCtxReload" style="display:none;margin-top:20px;padding:12px 22px;border-radius:8px;' +
          'border:1px solid #ff7a1a;background:#2a1408;color:#ffd9a8;font:bold 13px inherit;letter-spacing:1px;cursor:pointer">RELOAD THE GAME</button>';
        document.body.appendChild(d);
        CTX = d;
        var rb = document.getElementById('bannonCtxReload');
        if (rb) rb.addEventListener('click', function(){ try{ location.reload(); }catch(e){} });
      }
      CTX.style.display = show ? 'flex' : 'none';
      var rb2 = document.getElementById('bannonCtxReload');
      if (rb2) rb2.style.display = (show && withReload) ? 'block' : 'none';
    }catch(e){}
  }
  poller(function(){
    try{
      var cv = document.getElementById('gameCanvas');
      if (!cv) return false;
      if (cv.__playabilityCtx) return true;
      cv.__playabilityCtx = 1;
      var ctxTimer = null;
      cv.addEventListener('webglcontextlost', function(e){
        try{ e.preventDefault(); }catch(_){}
        ST.ctxLost++;
        try{ console.warn('[BANNON_PLAYABILITY] WebGL context lost — showing recovery card'); }catch(_){}
        ctxOverlay(true, false);
        if (ctxTimer) clearTimeout(ctxTimer);
        ctxTimer = setTimeout(function(){ ctxOverlay(true, true); }, CTX_RELOAD_MS);
      }, false);
      cv.addEventListener('webglcontextrestored', function(){
        ST.ctxRestored++;
        if (ctxTimer){ clearTimeout(ctxTimer); ctxTimer = null; }
        ctxOverlay(false, false);
        try{ console.log('[BANNON_PLAYABILITY] WebGL context restored'); }catch(_){}
      }, false);
      return true;
    }catch(e){ return true; }
  }, 500);

  // ── PARSE CACHE WIRING: bank every parse, clone instead of re-parsing ─────────────
  // _bindFighterGltf is never reassigned: one wrap, installed the moment it
  // exists, banks a pristine clone BEFORE bind mutates the scene (stale binds
  // bank too — a dropped parse is never wasted). loadFighterModel IS wrapped
  // later by BANNON_LOADORDER (a counter that delegates) — my wrap installs
  // first and sits inside it, so the cache check still runs. removeFighterModel
  // is wrapped to unmark a URL when its load dies, so a joiner never waits on
  // a dead parse.
  var _inFlightUrls = {};   // url -> Date.now() when a fresh parse started
  var JOIN_WAIT_MS = 120000;      // joiner waits this long for the in-flight parse to bank
  var INFLIGHT_STALE_MS = 600000; // in-flight marks older than this are dead
  function cacheBind(side, url, name){
    // Bind a cached clone through the normal path (same stale guard, same
    // sculpt as a fresh bind — indistinguishable, just fast). Replicates the
    // load gate's pre-steps: clear the old model (keep hidden), hide proc,
    // stamp a fresh reqId. Pure no-op (false, no side effects) on a miss.
    try{
      var scene = window.__glbCacheClone ? window.__glbCacheClone(url) : null;
      if (!scene) return false;
      var f = (typeof fighterFor === 'function') ? fighterFor(side) : null;
      try{ if (typeof removeFighterModel === 'function') removeFighterModel(side, true); }catch(e){}
      try{ if (f && f.seg && typeof setProcVisible === 'function') setProcVisible(f, false); }catch(e){}
      var reqId = f ? (f._modelReqId = (f._modelReqId || 0) + 1) : 0;
      try{ if (typeof setModelStatus === 'function') setModelStatus(side, '✓ "' + (name || 'model') + '" (cached)'); }catch(e){}
      setTimeout(function(){
        try{ _bindFighterGltf(side, url, name, { scene: scene, __fromCache: true }, f, reqId); }catch(e){}
      }, 0);
      ST.cacheBound++;
      return true;
    }catch(e){ return false; }
  }
  poller(function(){
    try{
      if (typeof window._bindFighterGltf !== 'function') return false;
      if (window._bindFighterGltf.__playability) return true;
      var _origBind = window._bindFighterGltf;
      var bindWrapped = function(side, url, name, gltf, reqFighter, reqId){
        try{ if (window.__glbCachePut) window.__glbCachePut(url, gltf); }catch(e){}
        try{ delete _inFlightUrls[url]; }catch(e){}
        return _origBind.apply(this, arguments);
      };
      bindWrapped.__playability = true;
      for (var k in _origBind){ try{ bindWrapped[k] = _origBind[k]; }catch(e){} }
      window._bindFighterGltf = bindWrapped;
      return true;
    }catch(e){ return true; }
  }, 250);
  poller(function(){
    try{
      if (typeof window.loadFighterModel !== 'function') return false;
      if (window.loadFighterModel.__playability) return true;
      var _origLFM = window.loadFighterModel;
      var lfmWrapped = function(side, url, name){
        // 1. cache hit? bind the clone, done — no fetch, no parse.
        try{ if (cacheBind(side, url, name)) return; }catch(e){}
        // 2. a parse for this URL is already running? JOIN it: poll the cache
        // and bind when it banks, instead of starting a duplicate parse (the
        // menu pair + preview pair request the same URLs — without the join
        // the thread parses each GLB twice). Fall through to a fresh load if
        // the in-flight parse never banks.
        try{
          var mark = _inFlightUrls[url];
          if (mark && (Date.now() - mark) < INFLIGHT_STALE_MS){
            ST.cacheJoined++;
            var jt0 = Date.now();
            var self = this, args = arguments;
            (function joinPoll(){
              try{
                if (cacheBind(side, url, name)) return;
                if (Date.now() - jt0 > JOIN_WAIT_MS){
                  try{ delete _inFlightUrls[url]; }catch(e){}
                  _origLFM.apply(self, args);
                  return;
                }
                setTimeout(joinPoll, 500);
              }catch(e){ try{ _origLFM.apply(self, args); }catch(_){} }
            })();
            return;
          }
        }catch(e){}
        // 3. fresh load — mark the URL in-flight and delegate.
        try{ _inFlightUrls[url] = Date.now(); }catch(e){}
        return _origLFM.apply(this, arguments);
      };
      lfmWrapped.__playability = true;
      for (var k2 in _origLFM){ try{ lfmWrapped[k2] = _origLFM[k2]; }catch(e){} }
      window.loadFighterModel = lfmWrapped;
      return true;
    }catch(e){ return true; }
  }, 250);
  poller(function(){
    try{
      if (typeof window.removeFighterModel !== 'function') return false;
      if (window.removeFighterModel.__playability) return true;
      var _origRFM = window.removeFighterModel;
      var rfmWrapped = function(side, keepHidden){
        // A genuine teardown/failure (keepHidden NOT set) kills the load: unmark
        // its URL so a joiner doesn't wait on a dead parse. Read the URL BEFORE
        // delegating — the original clears _modelInFlight. The pre-step call
        // (keepHidden=true) is not a death — skip it.
        try{
          if (!keepHidden && typeof fighterFor === 'function'){
            var f = fighterFor(side);
            if (f && f._modelInFlight) delete _inFlightUrls[f._modelInFlight];
          }
        }catch(e){}
        return _origRFM.apply(this, arguments);
      };
      rfmWrapped.__playability = true;
      for (var k3 in _origRFM){ try{ rfmWrapped[k3] = _origRFM[k3]; }catch(e){} }
      window.removeFighterModel = rfmWrapped;
      return true;
    }catch(e){ return true; }
  }, 250);

  // ── API (set EARLY so probes can see the brick from the first seconds) ────────────
  window.BANNON_PLAYABILITY = {
    version: '1.2.1',
    half: 'early',
    stats: function(){ return { gateOpens: ST.gateOpens, gateWaits: ST.gateWaits,
      gateTimeouts: ST.gateTimeouts, gateProceeds: ST.gateProceeds,
      ctxLost: ST.ctxLost, ctxRestored: ST.ctxRestored,
      gateInstalled: ST.gateInstalled,
      cacheBound: ST.cacheBound, cacheJoined: ST.cacheJoined,
      cacheHits: (window.__MODEL_TIMING || {}).cacheHits || 0,
      cachePuts: (window.__MODEL_TIMING || {}).cachePuts || 0,
      cacheEntries: window.__glbCacheStore ? Object.keys(window.__glbCacheStore).length : 0,
      throws: ST.throws.slice() }; },
    status: function(){
      try{
        var F = getFighters().slice(0, 2);
        return F.map(function(f, i){
          return { side: i === 0 ? 'p1' : 'p2', name: fighterName(f), state: fighterState(f) };
        });
      }catch(e){ return []; }
    },
    // Crowd mode: 'auto' (instanced + progressive KayKit), 'kaykit' (same for now),
    // '2k' (WWE 2K crowd when registered — falls back to 'auto' until then).
    setCrowdMode: function(m){
      if (m === 'auto' || m === 'kaykit' || m === '2k'){ window.BANNON_CROWD_MODE = m; return true; }
      return false;
    },
    crowdMode: function(){ return window.BANNON_CROWD_MODE || 'auto'; },
    // Late-half fallback: install the gate now if the poller capped out.
    _installGate: installGate,
    _throws: ST.throws
  };
  try{ console.log('%c[BANNON_PLAYABILITY] early half live — gate + preload + boot-wait + no-flash + context recovery arming via pollers', 'color:#7CFC00'); }catch(e){}
})();
// === BANNON_PLAYABILITY (early half) — END ===
