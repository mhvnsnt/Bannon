// BANNON_MOVESET_SOURCES — per-source-game movesets (2026-11-19, workstream 3).
//
// CANONICAL SOURCE: this file. Do NOT hand-edit the brick inside
// BANNON_v150.html / BANNON_v150.src.html — edit here and re-run
// tools/aki/inject_bricks.py, which injects this brick into both files.
//
// Mars's rule: one moveset per source game, mix-and-match with any model.
// The registry (assets/moves/moveset_sources.json) holds the four's No Mercy
// sets and Pantera/Yukihyō's Tekken + western_heart sets. This brick loads it,
// exposes the picker API, and wraps BANNON_ROSTER_MOVESETS.slot()/pick() so
// the ACTIVE moveset's clips enter the variety pools. Precedence (unchanged):
//   1. what the PLAYER equipped (localStorage) — the wrapped slot() checks first
//   2. the ACTIVE per-game moveset (this brick)
//   3. the roster default (roster_movesets.json)
//   4. the engine's procedural fallback
// 'CLASSIC' (frontend lane, 2026-11-19) is a stored pick, not a registry
// source: it means "no per-game set" — the wrapped slot()/pick() fall through
// to steps 3-4, so the wrestler fights on the roster default + procedural
// moves. That is the legacy option the moveset picker offers last.
// No on-screen text of any kind is added here.
(function(){
  'use strict';
  if (typeof window === 'undefined') return;
  var REG = null, loaded = false, active = {};  // wrestler key -> source key
  var DEFAULTS = { STONE_CORE:'no_mercy', PERK_SPANGLED:'no_mercy',
    O_GODD_DAMME:'no_mercy', WILDEBEEST:'no_mercy',
    PANTERA:'tekken3', YUKIHYO:'tekken3' };
  var COARSE = { run_strike:'ST_F_RUN_H', stand_heavy_neutral:'ST_F_HEAVY',
    stand_light_neutral:'ST_F_LIGHT', grapple_front_heavy:'ST_F_HGRAP',
    grapple_front_light:'ST_F_LGRAP', grapple_back_heavy:'ST_R_HGRAP',
    grapple_back_light:'ST_R_LGRAP', ground_up_strike:'GS_UP_ATK',
    dive_top_grounded:'DV_TR_H', hold_limb_leg:'SUB_T_LEG',
    hold_ground_sub_1:'SUB_LOWER', corner_running:'CN_F_RUN_H',
    corner_strike:'CN_F_HEAVY', carry_slam:'CARRY_PB_DROP' };

  function key(n){ return String(n || '').toUpperCase().replace(/[^A-Z0-9]/g, '_'); }
  function wrestlerKey(n){ return key(n).toLowerCase(); }
  function movesetFor(who){
    if (!REG) return null;
    var w = REG.wrestlers && REG.wrestlers[wrestlerKey(who)];
    if (!w) return null;
    var src = active[key(who)] || DEFAULTS[key(who)] || Object.keys(w.movesets)[0];
    return w.movesets[src] || null;
  }
  // the active moveset's clips for one coarse slot (variety pool)
  function poolFor(who, slotId){
    var ms = movesetFor(who);
    if (!ms) return null;
    var out = [];
    (ms.moves || []).forEach(function(mv){
      if (!mv.clip) return;
      if (COARSE[mv.slot] === slotId) out.push(mv.clip);
    });
    // signatures/finishers also seed the SIG/FIN pools
    if (slotId === 'SIG_RING' || slotId === 'FIN_RING'){
      var kind = slotId === 'SIG_RING' ? 'signature' : 'finisher';
      (ms.moves || []).forEach(function(mv){
        if (mv.clip && mv.kind === kind && out.indexOf(mv.clip) < 0) out.push(mv.clip);
      });
    }
    return out.length ? out : null;
  }

  // background warmer: bounded concurrency (4), signatures first. A clip the
  // variety pool wants must be RESIDENT to be picked, so the active set warms
  // in the background after selection instead of all at once at boot.
  var warmQueue = [], warming = 0, warmed = {};
  function warmNext(){
    while (warming < 4 && warmQueue.length){
      var c = warmQueue.shift();
      if (warmed[c]) continue;
      warmed[c] = 1; warming++;
      try{
        if (window.loadClipFor) window.loadClipFor(c);
      }catch(e){}
      // loadClipFor is fire-and-forget; release the slot on a short timer so
      // the queue drains steadily instead of stalling on one slow fetch.
      setTimeout(function(){ warming--; warmNext(); }, 250);
    }
  }
  function warmMoveset(who){
    var ms = movesetFor(who);
    if (!ms) return 0;
    var sig = [], rest = [];
    (ms.moves || []).forEach(function(mv){
      if (!mv.clip || warmed[mv.clip]) return;
      if (mv.kind === 'signature' || mv.kind === 'finisher') sig.push(mv.clip);
      else rest.push(mv.clip);
    });
    warmQueue = warmQueue.concat(sig, rest);
    warmNext();
    return sig.length + rest.length;
  }

  function wrapSlot(){
    try{
      var R = window.BANNON_ROSTER_MOVESETS;
      if (!R || !R.slot || !R.pick) return false;
      // NOTE: pick() closes over the IIFE-local slot(), NOT the exposed one —
      // wrapping the exposed slot() alone would leave pick() unwrapped. Both
      // are wrapped, each guarded by its own marker.
      if (!R.slot.__movesetSources){
        var origSlot = R.slot;
        var wrappedSlot = function(name, slotId){
          var r = origSlot.apply(this, arguments);
          if (r) return r;
          var pool = poolFor(name, slotId);
          if (pool) return pool;
          return r;
        };
        wrappedSlot.__movesetSources = true;
        R.slot = wrappedSlot;
      }
      if (!R.pick.__movesetSources){
        var origPick = R.pick;
        var wrappedPick = function(name, slotId){
          var r = origPick.apply(this, arguments);
          if (r) return r;
          var pool = poolFor(name, slotId);
          if (pool) return pool[(Math.random() * pool.length) | 0];
          return r;
        };
        wrappedPick.__movesetSources = true;
        R.pick = wrappedPick;
      }
      return true;
    }catch(e){ return false; }
  }

  function load(){
    var cdn = window.MODEL_CDN_BASE || 'https://raw.githubusercontent.com/mhvnsnt/Bannon/main/';
    var urls = ['assets/moves/moveset_sources.json', cdn + 'assets/moves/moveset_sources.json'];
    (function next(i){
      if (i >= urls.length){ console.warn('[BANNON_MOVESET_SOURCES] registry unreachable — roster defaults stand'); return; }
      fetch(urls[i]).then(function(r){ return r.ok ? r.json() : Promise.reject(); })
        .then(function(j){
          REG = j; loaded = true;
          wrapSlot();
          console.log('%c[BANNON_MOVESET_SOURCES] ' + Object.keys(j.wrestlers || {}).length +
            ' wrestlers, per-game movesets live','color:#7CFC00');
        }).catch(function(){ next(i + 1); });
    })(0);
  }
  load();
  // the roster module may load after this brick; retry the wrap until it sticks
  (function tryWrap(n){ if (wrapSlot() || n > 40) return; setTimeout(function(){ tryWrap(n + 1); }, 300); })(0);

  window.BANNON_MOVESET_SOURCES = {
    loaded: function(){ return loaded; },
    wrestlers: function(){ return REG ? Object.keys(REG.wrestlers || {}) : []; },
    sourcesFor: function(who){
      if (!REG) return [];
      var w = REG.wrestlers[wrestlerKey(who)];
      return w ? Object.keys(w.movesets) : [];
    },
    moveset: movesetFor,
    activeMoveset: function(who){ return active[key(who)] || DEFAULTS[key(who)] || null; },
    // the moveset the brick uses when the player has picked nothing: the
    // per-wrestler DEFAULTS entry, else the registry's first source for
    // that wrestler. (Frontend lane, 2026-11-19 — the picker needs it.)
    defaultMoveset: function(who){
      if (DEFAULTS[key(who)]) return DEFAULTS[key(who)];
      if (!REG) return null;
      var w = REG.wrestlers[wrestlerKey(who)];
      return w ? (Object.keys(w.movesets)[0] || null) : null;
    },
    setActiveMoveset: function(who, src){
      var w = REG && REG.wrestlers[wrestlerKey(who)];
      if (!w) return false;
      // 'CLASSIC' is the legacy pick: no per-game set, so movesetFor returns
      // null for it (w.movesets['CLASSIC'] does not exist) and the wrapped
      // slot()/pick() fall through to the roster default + procedural. It
      // persists like any other pick and restores the same way.
      if (src !== 'CLASSIC' && !w.movesets[src]) return false;
      active[key(who)] = src;
      try{ localStorage.setItem('bannon_moveset_source_' + key(who), src); }catch(e){}
      if (src !== 'CLASSIC') warmMoveset(who);
      return true;
    },
    poolFor: poolFor,
    warmMoveset: warmMoveset,
    stats: function(){ return { loaded: loaded, queued: warmQueue.length,
      warming: warming, warmed: Object.keys(warmed).length }; }
  };
  // restore the player's per-wrestler moveset picks
  try{
    Object.keys(DEFAULTS).forEach(function(k){
      var s = localStorage.getItem('bannon_moveset_source_' + k);
      if (s) active[k] = s;
    });
  }catch(e){}
})();
