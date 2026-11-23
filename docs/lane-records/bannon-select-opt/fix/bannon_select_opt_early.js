// ============================================================================
// BANNON_SELECT_OPT (early half) — pre-fight select optimization, v1.0.1
// OWNER 2026-11-20: "I like the live preview of the ring showing the opponents
// in the ring — KEEP it, but OPTIMIZE it to play smoother." A future move
// toward a WWE-style select menu is NOT decided; this brick keeps our select
// exactly as it looks and makes it cheaper to run. It touches NOTHING outside
// the pre-fight select: every lever engages when the select screen opens and
// disengages the moment it closes. The fight itself is untouched.
//
// WHAT THE SELECT COSTS (profiled 2026-11-20, phone 412x915, Slow 4G, CPU 2x):
// the sim is already paused during select (physics, ropes, cloth all gated on
// _live), but every frame still runs: Fighter.update(0) x2 — a full procedural
// solve + applyShape + applyMesh on two FROZEN stance poses, producing an
// identical result every frame; updateArenaAnim — KayKit mixers, the instanced
// crowd bob (per-member instanceMatrix writes + a full buffer re-upload on
// every visible bank, every frame), tron canvas redraw, FX; and a full
// renderer.render (composer + shadows + lights) at 60fps of a scene that
// barely changes. PERF also keeps measuring during select: a phone that boots
// clean can CLIMB tiers on the frozen sim's high FPS, then start the fight
// heavier than it can sustain.
//
// THE FOUR LEVERS (all select-only, all reversible, all counted):
//   1. RENDER DECIMATION — render on every other ~33 ms time bucket during
//      select (30fps effective). The preview is nearly static; 30fps is
//      visually identical and halves the GPU cost (fill rate is the
//      bottleneck on phones).
//   2. FROZEN-POSE FIGHTER SKIP — during select, Fighter.update(0) runs once
//      per pose, then repeats are skipped while the pose key (state, position,
//      model identity, mapped-bone count) is unchanged. A new pose, a new
//      model binding, or a character tap (which rebuilds the fighters) runs
//      the real update again. Gated to select ONLY — the same dt=0 path serves
//      the creators, where live morph edits need every-frame updates.
//   3. ARENA-ANIM DECIMATION — updateArenaAnim runs on every other ~33 ms
//      time bucket during select, in step with the render (same buckets).
//      The crowd bob is a slow sine, the tron a slow rotate; 30 Hz updates
//      are visually identical and halve the instanceMatrix GPU re-uploads.
//      (The 2K crowd's own update, if present, gets the same treatment.)
//      Time buckets, not a frame counter: nested wrappers (from self-healing
//      re-wraps) read the same bucket and agree; a shared counter broke
//      under nesting (v1.0.0 froze the arena — see the BUCKET_MS note below).
//   4. PERF TIER PIN — while select is open, BANNON_PERF_AUTO is off, so the
//      tier cannot climb on the frozen sim's FPS and cannot churn the post
//      chain (each applyTier reallocates it). The tier at select-open is
//      already settled by the boot phase; the fight starts at that tier and
//      auto-tiering re-arms the moment the select closes.
//
// PLACEMENT: EARLY half (after the fflate vendor tag), same as the
// BANNON_PLAYABILITY early half. The select opens long before the 4 MB file
// finishes executing on a phone, so an end-brick-only design would not exist
// yet when the select needs it. All targets are installed by pollers and
// SELF-HEAL: the engine wraps Fighter.prototype.update and renderer.render
// repeatedly as the file executes, so every 500ms this brick re-wraps above
// whatever is newest, keeping the skips outermost. The wraps are pure
// pass-throughs outside select, and any wrap failure falls back to calling
// the original — the brick can only make the select cheaper, never break it.
// Kill switch: window.BANNON_SELECT_OPT_OFF = true disables all four levers.
// ============================================================================
(function(){
  'use strict';
  if (window.BANNON_SELECT_OPT) return;
  var VERSION = '1.0.1';

  // ---- state ----------------------------------------------------------------
  var SELECT_OPEN = false;          // set by the watcher, read by the wraps
  var PERF_PINNED = false;
  var PERF_PRIOR = undefined;       // BANNON_PERF_AUTO value before the pin
  var STATS = { renders: 0, rendersSkipped: 0,
                fighterCalls: 0, fighterSkipped: 0,
                arenaCalls: 0, arenaSkipped: 0,
                kaykitCalls: 0, kaykitSkipped: 0,
                crowd2kCalls: 0, crowd2kSkipped: 0,
                selectOpens: 0, wrapsHealed: 0 };
  // DECIMATION IS TIME-BASED, not counter-based. An earlier version used a
  // shared FRAME counter incremented by the arena wrap — but the self-healing
  // re-wrap nests wrappers, and nested arena wrappers EACH incremented the
  // counter, so the inner wrapper always saw the opposite parity and the
  // arena froze entirely (verified 2026-11-20: arena benchmark 0.002 ms/call
  // and 16/16 renders skipped). Time buckets are nesting-safe: wrappers in
  // the same call read the same bucket and agree. 33.333 ms buckets = every
  // other ~30 fps window runs, ~30 fps effective.
  var BUCKET_MS = 33.333;
  function tickEven(){
    try{ return (Math.floor(performance.now() / BUCKET_MS) % 2) === 0; }
    catch(e){ return true; }        // clock failure: run, never skip
  }
  // Per-fighter frozen-pose cache: WeakMap so rebuilt fighters (every
  // character tap builds new Fighter objects) start fresh and old entries GC.
  var POSE_CACHE = (typeof WeakMap !== 'undefined') ? new WeakMap() : null;
  var POSE_FALLBACK = [];           // WeakMap-less fallback (never expected)

  function off(){ try{ return window.BANNON_SELECT_OPT_OFF === true; }catch(e){ return false; } }

  // The select screen is #charSelect with the 'show' class: openSelect adds it,
  // the FIGHT tap removes it before startFight(). gameState is a second signal
  // when it is readable; the DOM class alone is authoritative.
  var _csEl = null;
  function selectOpenNow(){
    try{
      if (!_csEl || !_csEl.isConnected) _csEl = document.getElementById('charSelect');
      if (_csEl && _csEl.classList && _csEl.classList.contains('show')) return true;
    }catch(e){}
    return false;
  }

  // ---- PERF tier pin --------------------------------------------------------
  function pinPerf(){
    if (PERF_PINNED) return;
    try{
      PERF_PRIOR = window.BANNON_PERF_AUTO;
      window.BANNON_PERF_AUTO = false;
      PERF_PINNED = true;
    }catch(e){}
  }
  function unpinPerf(){
    if (!PERF_PINNED) return;
    try{
      if (PERF_PRIOR === undefined) delete window.BANNON_PERF_AUTO;
      else window.BANNON_PERF_AUTO = PERF_PRIOR;
    }catch(e){ try{ window.BANNON_PERF_AUTO = true; }catch(e2){} }
    PERF_PINNED = false;
  }

  // ---- select transitions ---------------------------------------------------
  function onSelectOpen(){
    STATS.selectOpens++;
    pinPerf();
  }
  function onSelectClose(){
    unpinPerf();
    // Clear the pose cache: the next select entry re-runs each fighter once.
    try{ if (POSE_CACHE) { /* WeakMap has no clear; entries die with fighters */ } POSE_FALLBACK = []; }catch(e){}
  }

  // ---- the wraps ------------------------------------------------------------
  // Each wrap is a named function with a __selopt marker so the watcher can
  // tell whether it is still outermost. Re-wrapping above a newer engine
  // wrapper leaves the older copy buried in the chain — dormant, because the
  // outermost skip returns before reaching it.

  var _arenaWrap = null, _renderWrap = null, _fighterWrap = null, _crowd2kWrap = null;

  function makeArenaWrap(orig){
    var w = function(t){
      STATS.arenaCalls++;
      if (!off() && SELECT_OPEN && !tickEven()){ STATS.arenaSkipped++; return; }
      return orig.apply(this, arguments);
    };
    w.__selopt = 1; w.__seloptOrig = orig;
    return w;
  }

  function makeRenderWrap(orig){
    var w = function(){
      STATS.renders++;
      if (!off() && SELECT_OPEN && !tickEven()){ STATS.rendersSkipped++; return; }
      return orig.apply(this, arguments);
    };
    w.__selopt = 1; w.__seloptOrig = orig;
    return w;
  }

  function poseKey(f){
    try{
      var m = f.model, mapped = 0;
      if (m && m.userData && Array.isArray(m.userData.mapped)) mapped = m.userData.mapped.length;
      return (f.state || '') + '|' + (f.x || 0) + '|' + (f.z || 0) + '|' +
             (m ? m.uuid : 'nomodel') + '|' + mapped + '|' +
             (f._charModelRequested ? 1 : 0) + '|' + (f._forceProc ? 1 : 0);
    }catch(e){ return null; }
  }
  function cacheGet(f){
    try{ if (POSE_CACHE) return POSE_CACHE.get(f) || null; }catch(e){}
    for (var i = 0; i < POSE_FALLBACK.length; i++) if (POSE_FALLBACK[i].f === f) return POSE_FALLBACK[i].k;
    return null;
  }
  function cacheSet(f, k){
    try{ if (POSE_CACHE){ POSE_CACHE.set(f, k); return; } }catch(e){}
    for (var i = 0; i < POSE_FALLBACK.length; i++) if (POSE_FALLBACK[i].f === f){ POSE_FALLBACK[i].k = k; return; }
    POSE_FALLBACK.push({ f: f, k: k });
  }

  function makeFighterWrap(orig){
    var w = function(dt){
      STATS.fighterCalls++;
      if (!off() && SELECT_OPEN && !dt){
        // Frozen stance pose, dt=0: the solve result is identical every
        // frame unless the pose key changed (new model, new state, new spot).
        var k = poseKey(this);
        if (k !== null && cacheGet(this) === k){ STATS.fighterSkipped++; return; }
        var r = orig.apply(this, arguments);
        if (k !== null) cacheSet(this, k);
        return r;
      }
      // Outside select, or a live dt: always run, and clear the cached key so
      // the next select entry re-runs once instead of trusting a stale pose.
      try{ if (POSE_CACHE) POSE_CACHE.delete(this); }catch(e){}
      return orig.apply(this, arguments);
    };
    w.__selopt = 1; w.__seloptOrig = orig;
    // Preserve any enumerable props the engine's wrappers attached.
    try{ for (var p in orig){ try{ w[p] = orig[p]; }catch(e){} } }catch(e){}
    return w;
  }

  // 2K crowd (PR #177): its own per-frame update, if it exists, gets the same
  // every-2nd-frame treatment during select. Absent in builds without it.
  function makeCrowd2kWrap(orig){
    var w = function(){
      STATS.crowd2kCalls++;
      if (!off() && SELECT_OPEN && !tickEven()){ STATS.crowd2kSkipped++; return; }
      return orig.apply(this, arguments);
    };
    w.__selopt = 1; w.__seloptOrig = orig;
    return w;
  }

  // ---- install + self-heal --------------------------------------------------
  // Runs every 500ms: installs each wrap when its target first exists, and
  // re-wraps above any newer engine wrapper so the skips stay outermost.
  function heal(){
    try{
      if (typeof window.updateArenaAnim === 'function' && window.updateArenaAnim !== _arenaWrap){
        _arenaWrap = makeArenaWrap(window.updateArenaAnim);
        window.updateArenaAnim = _arenaWrap;
        STATS.wrapsHealed++;
      }
    }catch(e){}
    try{
      var R = null;
      try{ R = new Function('return (typeof renderer!=="undefined") ? renderer : null')(); }catch(e){}
      if (R && typeof R.render === 'function' && R.render !== _renderWrap){
        _renderWrap = makeRenderWrap(R.render);
        R.render = _renderWrap;
        STATS.wrapsHealed++;
      }
    }catch(e){}
    try{
      var F = null;
      try{ F = new Function('return (typeof Fighter!=="undefined") ? Fighter : null')(); }catch(e){}
      if (F && F.prototype && typeof F.prototype.update === 'function' && F.prototype.update !== _fighterWrap){
        _fighterWrap = makeFighterWrap(F.prototype.update);
        F.prototype.update = _fighterWrap;
        STATS.wrapsHealed++;
      }
    }catch(e){}
    try{
      var C = window.BANNON_2K_CROWD;
      if (C && typeof C.update === 'function' && C.update !== _crowd2kWrap){
        _crowd2kWrap = makeCrowd2kWrap(C.update);
        C.update = _crowd2kWrap;
        STATS.wrapsHealed++;
      }
    }catch(e){}
  }

  // ---- watcher: select state + PERF pin + healing, every 500ms --------------
  function watch(){
    var open = selectOpenNow();
    if (open && !SELECT_OPEN){ SELECT_OPEN = true; onSelectOpen(); }
    else if (!open && SELECT_OPEN){ SELECT_OPEN = false; onSelectClose(); }
    // If the kill switch is on, the wraps pass through — but the PERF pin
    // still lifts, so a killed brick leaves no trace on the tier system.
    if (off() && PERF_PINNED) unpinPerf();
    heal();
  }
  setInterval(watch, 500);
  try{ watch(); }catch(e){}

  // ---- status API (harness + owner) -----------------------------------------
  window.BANNON_SELECT_OPT = {
    version: VERSION,
    status: function(){
      var s = { version: VERSION, selectOpen: SELECT_OPEN, perfPinned: PERF_PINNED,
                killed: off(), bucketEven: tickEven() };
      for (var k in STATS) s[k] = STATS[k];
      s.wrapped = { arena: !!_arenaWrap, render: !!_renderWrap,
                    fighter: !!_fighterWrap, crowd2k: !!_crowd2kWrap };
      try{ s.tier = (window.BANNON_PERF && window.BANNON_PERF.tier) ? window.BANNON_PERF.tier() : null; }catch(e){ s.tier = null; }
      return s;
    }
  };
  try{ console.log('%c[BANNON_SELECT_OPT] v' + VERSION + ' armed — select preview optimizer (render/fighter/arena decimation + PERF pin, select-only)','color:#7CFC00'); }catch(e){}
})();
