// ============================================================================================
// BANNON_LOAD_GATE — the procedural body is NEVER what you see first, and the real models
// load FAST. (Web-upgrade load-order lane, 2026-11-19. Owner, verbatim: "I don't want to see
// procedural models unless that attire is selected" + "the GLBs take FOREVER to appear".)
//
// WHAT WAS WRONG (measured, not guessed):
//   1. init() built the menu-backdrop fighters (BANNON + VIPER) and NEVER asked for their
//      GLBs — the first thing on screen at boot was two procedural mannequins. Fixed at the
//      source: init() now calls applyCharModels(), so the menu pair IS the boot preload.
//   2. BBODY.sync() re-showed the smooth procedural skin (_bmesh) EVERY FRAME while a GLB
//      loaded — setProcVisible only ever hid the segmented segs, so the gate everyone
//      trusted never covered the body Mars was actually seeing. Fixed at the source: sync()
//      now hides _bmesh while a model is requested.
//   3. The stall watchdog revealed the procedural body after 9s with no bytes — and a slow
//      PARSE looks exactly like a stall (no progress events while parsing), so it fired on
//      healthy loads. It now flags STALLED for the loading indicator and keeps waiting.
//   4. A load failure revealed the procedural body. It no longer does: _modelFailed stays
//      as a diagnostic, and the loading indicator says MODEL UNAVAILABLE.
//   5. Every startFight rebuild RE-PARSED every GLB (GLTFLoader.parse is the slow part —
//      ~12s at phone frame rates; the fetch is under a second on local files). A parse
//      cache now banks a pristine SkeletonUtils.clone per URL; preview -> match rebinds
//      from the cache in milliseconds. The cache helpers live in the EARLY half
//      (tools/loadorder/load_gate_early.js, right after the vendor scripts): init() runs
//      mid-file and the boot pair binds before this end brick evaluates, so helpers
//      defined only here would miss the boot parses entirely (measured 2026-11-20).
//   6. Nothing told the player a model was coming — fighters were just invisible. A small
//      LOADING chip now rides the select screen, and the in-match name plates carry a
//      "· LOADING" suffix until the model binds. Both are edge/menu furniture, never
//      centre-screen text (BANNON_PRESENTATION_STANDARD).
//
// THE RULE (one place, enforced by setProcVisible + BBODY.sync + removeFighterModel):
//   the procedural body shows ONLY when deliberately chosen (_forceProc: the Procedural
//   (legacy) attire, or the model lab's Built-in body). Never while loading, never on a
//   stall, never on a failure, never as a default.
// ============================================================================================
(function(){
  'use strict';
  if (window.BANNON_LOAD_GATE) return;
  // The timing log + parse cache live in the EARLY half (right after the vendor scripts — see
  // tools/loadorder/load_gate_early.js): init() runs mid-file and the boot pair binds before this
  // end brick evaluates, so helpers defined only here would miss the boot parses entirely.
  var TIMING = window.__MODEL_TIMING || (window.__MODEL_TIMING = { requests: [], binds: [],
    cacheHits: 0, cachePuts: 0, preloadDone: 0, preloadQueued: 0, preloadSkipped: 0 });
  var CACHE = window.__glbCacheStore || (window.__glbCacheStore = {});
  var now = function(){ return (typeof performance !== 'undefined' ? performance.now() : Date.now()); };

  // ── PARSE CACHE (helpers are the early half's; this brick only reads the shared store) ─────
  function canCache(){
    if (typeof window.__glbCacheCan === 'function') return window.__glbCacheCan();
    return (typeof THREE !== 'undefined' && THREE.SkeletonUtils &&
            typeof THREE.SkeletonUtils.clone === 'function');
  }

  // ── TIMING (request -> bind per side, fetch vs parse split) ──────────────────────────────
  var REQ = {};   // side -> { url, t }
  function fetchTiming(url){
    try{
      var abs = (new URL(url, location.href)).href;
      var es = performance.getEntriesByName(abs);
      if (!es || !es.length) return null;
      var r = es[es.length - 1];
      return { fetchMs: Math.round(r.responseEnd - r.startTime),
               fetchEnd: r.responseEnd,
               transferKB: Math.round((r.transferSize || 0) / 1024) };
    }catch(e){ return null; }
  }
  function armWrappers(n){
    n = n || 0;
    try{
      if (typeof window.loadFighterModel === 'function' && !lfWrapped){
        var lf = window.loadFighterModel;
        var wrapped = function(side, url, name){
          try{ REQ[side] = { url: url, t: now() };
            TIMING.requests.push({ side: side, url: url, t: Math.round(now()) }); }catch(e){}
          return lf.apply(this, arguments);
        };
        for (var k in lf){ try{ wrapped[k] = lf[k]; }catch(e){} }   // keep BANNON_LOADORDER's __lo flag
        wrapped.__lg = true;
        window.loadFighterModel = wrapped;
        lfWrapped = true;
      }
      if (typeof window._bindFighterGltf === 'function' && !bfWrapped){
        var bf = window._bindFighterGltf;
        var wrappedB = function(side, url, name, gltf, reqFighter, reqId){
          var tBind = now();
          var fromCache = !!(gltf && gltf.__fromCache);
          var r = bf.apply(this, arguments);
          try{
            var f = (typeof fighterFor === 'function') ? fighterFor(side) : null;
            var bound = !!(f && f.model && f.modelUrl === url);
            if (bound){
              if (f.model.userData) f.model.userData.isGLB = true;   // the isGLB flag (no more guessing)
              f._modelKind = 'glb';
              f._modelStalled = false;
            }
            var rq = REQ[side];
            var ft = fromCache ? null : fetchTiming(url);
            TIMING.binds.push({ side: side, url: url, fromCache: fromCache, bound: bound,
              msSinceRequest: (rq && rq.url === url) ? Math.round(tBind - rq.t) : null,
              fetchMs: ft ? ft.fetchMs : null,
              // parse ≈ bind-start minus fetch-end: the onLoad -> bind gap is ~0 (synchronous
              // call), so this is parse-dominated. Includes bind traversal; approximate, honest.
              parseMs: (ft && ft.fetchEnd != null) ? Math.round(tBind - ft.fetchEnd) : null,
              transferKB: ft ? ft.transferKB : null });
          }catch(e){}
          return r;
        };
        for (var k2 in bf){ try{ wrappedB[k2] = bf[k2]; }catch(e){} }
        wrappedB.__lg = true;
        window._bindFighterGltf = wrappedB;
        bfWrapped = true;
      }
    }catch(e){}
    if (n < 100 && (!lfWrapped || !bfWrapped)){
      setTimeout(function(){ armWrappers(n + 1); }, 200);
    }
  }
  var lfWrapped = false, bfWrapped = false;   // closure flags, not function props: BANNON_LOADORDER
  // wraps loadFighterModel too, and a later outer wrap would hide our __lg flag and double-wrap.
  armWrappers(0);

  // ── LOADING INDICATOR ────────────────────────────────────────────────────────────────────
  // Select screen: one small chip under the plates (menu furniture, same absolute positioning
  // the csMulti bar already uses — never centre-screen, never over the play area). In a match:
  // a "· LOADING" suffix on the edge name plates, restored the moment the model binds.
  function sideState(f){
    if (!f) return null;
    if (f._forceProc) return 'procedural';
    if (f.model) return 'bound';
    if (f._modelFailed) return 'failed';
    if (f._modelStalled) return 'stalled';
    if (f._charModelRequested) return 'loading';
    return 'none';
  }
  function fighterName(f){
    try{ return ((f.opts && f.opts.name) || '?').replace(/_/g, ' '); }catch(e){ return '?'; }
  }
  function ensureChip(){
    try{
      var root = document.getElementById('charSelect'); if (!root) return null;
      var chip = document.getElementById('csModelStatus');
      if (chip) return chip;
      var top = document.getElementById('csTop') || root;
      chip = document.createElement('div');
      chip.id = 'csModelStatus';
      chip.style.cssText = 'position:absolute;left:50%;transform:translateX(-50%);bottom:-52px;' +
        'display:none;gap:8px;z-index:5;pointer-events:none;white-space:nowrap;' +
        'font:bold 11px var(--f-ui, sans-serif);color:#ffd9a8;letter-spacing:1px;' +
        'background:#140b07dd;border:1px solid #ff7a1a66;border-radius:6px;padding:4px 10px;';
      top.appendChild(chip);
      return chip;
    }catch(e){ return null; }
  }
  var NAME_SUFFIX = ' · LOADING';
  function updatePlates(){
    try{
      var gs = null; try{ gs = gameState; }catch(e){}   // top-level let, same global scope
      var F = (typeof fighters !== 'undefined') ? fighters : [];
      var inMatch = (gs === 'fight' || gs === 'pause');
      for (var i = 0; i < 2; i++){
        var el = document.getElementById(i === 0 ? 'p1-name' : 'p2-name');
        if (!el) continue;
        var cur = el.textContent || '';
        var orig = el.getAttribute('data-loadgate-orig');
        if (orig === null){ orig = cur; el.setAttribute('data-loadgate-orig', orig); }
        // the game rewrites the plate on every new match — a stored name from the last match
        // would clobber the new one on restore, so re-learn it whenever it changed externally.
        else if (cur !== orig && cur !== orig + NAME_SUFFIX){
          orig = cur; el.setAttribute('data-loadgate-orig', orig);
        }
        var f = F[i];
        var loading = inMatch && f && sideState(f) === 'loading';
        var stalled = inMatch && f && sideState(f) === 'stalled';
        if (loading || stalled){
          var want = orig + NAME_SUFFIX;
          if (el.textContent !== want) el.textContent = want;
        } else if (el.textContent !== orig){
          el.textContent = orig;
        }
      }
    }catch(e){}
  }
  function updateChip(){
    try{
      var chip = ensureChip(); if (!chip) return;
      var root = document.getElementById('charSelect');
      var open = !!(root && root.classList.contains('show'));
      if (!open){ chip.style.display = 'none'; return; }
      var F = (typeof fighters !== 'undefined') ? fighters : [];
      var parts = [];
      for (var i = 0; i < Math.min(4, F.length); i++){
        var f = F[i]; if (!f) continue;
        var st = sideState(f);
        if (st === 'loading') parts.push('\u23F3 ' + fighterName(f) + ' \u2014 LOADING MODEL\u2026');
        else if (st === 'stalled') parts.push('\u23F3 ' + fighterName(f) + ' \u2014 STILL LOADING\u2026');
        else if (st === 'failed') parts.push('\u26A0 ' + fighterName(f) + ' \u2014 MODEL UNAVAILABLE');
      }
      if (parts.length){ chip.textContent = parts.join('   ·   '); chip.style.display = 'block'; }
      else { chip.textContent = ''; chip.style.display = 'none'; }   // clear the text too — a hidden chip with stale LOADING text reads as "stuck" to any harness that samples textContent
    }catch(e){}
  }
  setInterval(function(){ updateChip(); updatePlates(); }, 300);

  // ── BACKGROUND ROSTER PRELOAD ────────────────────────────────────────────────────────────
  // Parses the rest of the roster's default GLBs into the cache while the player idles on the
  // MAIN MENU, one at a time, never while a fighter load is in flight and never during a match.
  // The menu pair (BANNON + VIPER) is already covered by init()'s applyCharModels call; this is
  // the rest of the roster, so browsing the select screen binds from cache. window.LOAD_GATE_PRELOAD=false disables.
  function preloadOne(url){
    return new Promise(function(resolve){
      try{
        fetch(url, { cache: 'force-cache' }).then(function(res){
          if (!res.ok) throw new Error('HTTP ' + res.status);
          return res.arrayBuffer();
        }).then(function(buf){
          try{
            var loader = new THREE.GLTFLoader();
            loader.parse(buf, '', function(gltf){
              try{ if (window.__glbCachePut) window.__glbCachePut(url, gltf); }catch(e){}
              TIMING.preloadDone++;
              resolve(true);
            }, function(){ resolve(false); });
          }catch(e){ resolve(false); }
        }).catch(function(){ resolve(false); });
      }catch(e){ resolve(false); }
    });
  }
  function preloadRoster(){
    if (window.LOAD_GATE_PRELOAD === false) return;
    if (!canCache()) return;   // no SkeletonUtils, no cache — preloading would parse for nothing
    try{
      var seen = {}, queue = [];
      var defs = (typeof CHAR_MODEL_DEFAULTS !== 'undefined') ? CHAR_MODEL_DEFAULTS : {};
      for (var k in defs){
        var u = defs[k] && defs[k].url;
        if (u && !seen[u] && !CACHE[u]){ seen[u] = true; queue.push(u); }
      }
      TIMING.preloadQueued = queue.length;
      var i = 0;
      (function pump(){
        if (window.LOAD_GATE_PRELOAD === false) return;
        if (i >= queue.length) return;
        // only on the main menu, only when no fighter load owns the machine
        var gs = null;
        try{ gs = gameState; }catch(e){}
        var busy = false;
        try{ busy = !!(window.BANNON_LOADORDER && window.BANNON_LOADORDER.busy()); }catch(e){}
        if (gs !== 'menu' || busy){ setTimeout(pump, 5000); return; }
        var url = queue[i++];
        if (CACHE[url]){ TIMING.preloadSkipped++; setTimeout(pump, 50); return; }
        preloadOne(url).then(function(){ setTimeout(pump, 500); });
      })();
    }catch(e){}
  }
  if (document.readyState === 'complete') setTimeout(preloadRoster, 3000);
  else window.addEventListener('load', function(){ setTimeout(preloadRoster, 3000); });

  window.BANNON_LOAD_GATE = {
    stats: function(){ return { cached: Object.keys(CACHE).length, cacheHits: TIMING.cacheHits,
      cachePuts: TIMING.cachePuts, preloadDone: TIMING.preloadDone,
      preloadQueued: TIMING.preloadQueued, preloadSkipped: TIMING.preloadSkipped,
      requests: TIMING.requests.length, binds: TIMING.binds.length,
      skeletonUtils: canCache() }; },
    status: function(){
      try{
        var F = (typeof fighters !== 'undefined') ? fighters : [];
        return ['p1', 'p2', 'p3', 'p4'].map(function(sd, i){
          var f = F[i]; if (!f) return { side: sd, state: 'none' };
          return { side: sd, name: fighterName(f), state: sideState(f),
            url: f.modelUrl || null,
            waitingMs: (f._procHiddenAt != null && !f.model) ?
              Math.round(now() - f._procHiddenAt) : 0 };
        });
      }catch(e){ return []; }
    },
    warm: function(url){ if (url && canCache()) preloadOne(url); }
  };
  console.log('%c[BANNON_LOAD_GATE] procedural is opt-in only; GLBs preload + cache (parse once, bind from cache)','color:#7CFC00');
})();
