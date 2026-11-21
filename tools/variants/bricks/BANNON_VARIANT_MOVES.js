// BANNON_VARIANT_MOVES — the variant system's engine bindings (2026-11-19, variants lane).
//
// CANONICAL SOURCE: this file. Do NOT hand-edit the brick inside
// BANNON_v150.html / BANNON_v150.src.html — edit here and re-run
// tools/variants/inject_variant_wiring.py, which injects this brick into
// both files (plus the CAPTURES/PAIRS entries for the variant clips).
//
// The variant moves are full library entries
// (assets/moves/bannon_move_library.json, wired by
// tools/moves/build_move_variants.py from tools/moves/variant_families.json).
// This brick is the ENGINE side: the grapple positions the variant clips
// drive, the base CHOKESLAM delivery binding (so Chokeslam 1 plays its own
// FBX clip in the grapple flow instead of the procedural fallback), the
// AI-pool registration, and the VARIANT PIN that keeps a variant move from
// being overridden by variety rotation or position defaults. No on-screen
// text of any kind is added here.
//
// VARIANT TABLE — one row per variant. A new family edits this table (and
// the spec) and re-injects; the brick does not hardcode family logic.
(function(){
  'use strict';
  if (typeof window === 'undefined') return;

  var VARIANTS = [
    // { pos, base, label, clip, recv, move, kind, power }
    { pos:'CHOKESLAM_2', base:'CHOKESLAM', label:'CHOKESLAM 2',
      clip:'WRESTLING_CHOKESLAM_2', recv:'WRESTLING_CHOKESLAM_2__RECV',
      move:'Chokeslam 2', kind:'SNAP', power:88 },
    { pos:'CHOKESLAM_3', base:'CHOKESLAM', label:'CHOKESLAM 3',
      clip:'WRESTLING_CHOKESLAM_3', recv:'WRESTLING_CHOKESLAM_3__RECV',
      move:'Chokeslam 3', kind:'DELAYED', power:86 },
    { pos:'CHOKESLAM_4', base:'CHOKESLAM', label:'CHOKESLAM 4',
      clip:'WRESTLING_CHOKESLAM_4', recv:'WRESTLING_CHOKESLAM_4__RECV',
      move:'Chokeslam 4', kind:'MIRROR', power:84 },
    { pos:'CHOKESLAM_5', base:'CHOKESLAM', label:'CHOKESLAM 5',
      clip:'WRESTLING_CHOKESLAM_5', recv:'WRESTLING_CHOKESLAM_5__RECV',
      move:'Chokeslam 5', kind:'SITOUT', power:90 },
    { pos:'CHOKESLAM_6', base:'CHOKESLAM', label:'CHOKESLAM 6',
      clip:'WRESTLING_CHOKESLAM_6', recv:'WRESTLING_CHOKESLAM_6__RECV',
      move:'Chokeslam 6', kind:'HARD', power:92 }
  ];

  // ── 1. VARIANT GRAPPLE POSITIONS ──────────────────────────────────────────
  // Each variant position is a shallow copy of its base position — same
  // grab, same lift, same setup numbers by construction (a future fix to
  // CHOKESLAM's setup flows to the variants on the next load, because the
  // copy is made at runtime from the live base). The ONLY difference is
  // .mocap: the variant's own clip drives the DELIVER stage, and the
  // receiver plays the paired __RECV clip. liftPoses/slave are shared by
  // reference, exactly as the AKI brick borrows them — nothing in the
  // engine mutates liftPoses at runtime, so sharing is safe.
  function addPositions(){
    try{
      if (typeof GRAPPLE_POSITIONS === 'undefined') return false;
      var G = GRAPPLE_POSITIONS;
      var made = 0;
      for (var i = 0; i < VARIANTS.length; i++){
        var v = VARIANTS[i];
        if (G[v.pos] || !G[v.base]) continue;
        var p = {};
        for (var k in G[v.base]) p[k] = G[v.base][k];
        p.label = v.label;
        p.mocap = { DELIVER: v.clip, v: { DELIVER: v.recv } };
        G[v.pos] = p;
        made++;
      }
      // CHOKESLAM 1 — the base position, given its FBX delivery. Only binds
      // when nothing is bound yet: a player's manual equip (localStorage
      // BANNON_GRAPPLES) always wins over this default. Without this, the
      // base chokeslam is fully procedural in the grapple flow while the
      // variants play clips — the family would compare procedural-vs-clip
      // instead of clip-vs-clip, and Mars judges the VARIANT distinction.
      if (G.CHOKESLAM && !G.CHOKESLAM.mocap){
        G.CHOKESLAM.mocap = { DELIVER:'WRESTLING_CHOKESLAM',
          v:{ DELIVER:'WRESTLING_CHOKESLAM__RECV' } };
      }
      return made;
    }catch(e){ return 0; }
  }

  // ── 2. AI POOL ────────────────────────────────────────────────────────────
  // GRAPPLE_POS_NAMES is computed ONCE at load (const, from the positions
  // then present) and the AI's random grapple pool is built from it — so a
  // brick-added position is invisible to AI selection unless it is pushed
  // in. Mutating the const array is legal JS and additive. (The AKI brick
  // did not do this; its positions are not in the AI random pool either.)
  function registerAiPool(){
    try{
      if (typeof GRAPPLE_POS_NAMES === 'undefined') return false;
      var added = 0;
      for (var i = 0; i < VARIANTS.length; i++){
        if (GRAPPLE_POS_NAMES.indexOf(VARIANTS[i].pos) === -1){
          GRAPPLE_POS_NAMES.push(VARIANTS[i].pos);
          added++;
        }
      }
      return added;
    }catch(e){ return 0; }
  }

  var madePos = addPositions();
  var aiAdded = registerAiPool();

  // ── 3. VARIANT PIN ────────────────────────────────────────────────────────
  // Same hazard as the AKI-EXACT PIN: __resolveMoveClip's step 3 (variety
  // rotation) OVERRIDES the combat map's pick whenever the rotated clip
  // fits, and step 1 (position default) can beat the map outright. A
  // variant move has an EXACT authored animation — its own derived clip —
  // and variety must not substitute a different-looking move for it. Pin
  // each variant name to its own clip, UNLESS the player manually equipped
  // a clip for the move's position (the engine's own rule: a manual equip
  // always wins). The manual-equip check reads localStorage
  // bannon_movesets_v1 DIRECTLY, because the public equippedClipFor()
  // cannot distinguish a manual equip from a position default. The pin
  // returns exactly what the combat map would have returned, so
  // residency/lazy-load behaviour is unchanged.
  //
  // CHAINING: this wrapper runs after the AKI brick's (it is injected
  // later), so it wraps the AKI-wrapped resolver and delegates non-variant
  // moves to it. The wrapper propagates __akiPinned so a re-run of either
  // brick in any order stays idempotent.
  var VARIANT_PIN = {};
  for (var i = 0; i < VARIANTS.length; i++){
    VARIANT_PIN[VARIANTS[i].move.toUpperCase().replace(/[^A-Z0-9]+/g, '_')] = VARIANTS[i].clip;
  }
  var _pinCount = 0;
  function _normName(n){ return String(n || '').toUpperCase().replace(/[^A-Z0-9]+/g, '_').replace(/^_+|_+$/g, ''); }
  function _hasManualEquip(f, m){
    try{
      var S = JSON.parse(localStorage.getItem('bannon_movesets_v1') || '{}');
      var ck = ((f && f.opts && f.opts.name) || (f && f.specName) || '');
      var key = String(ck).toUpperCase().replace(/[^A-Z0-9_]/g, '_');
      var per = S[key];
      if (!per) return false;
      var pos = (m && (m.pos || m.grapplePos)) ||
        (window.resolveGrapPos ? window.resolveGrapPos(m) : null);
      return !!(pos && per[pos]);
    }catch(e){ return false; }
  }
  function pinResolver(){
    try{
      if (typeof window.__resolveMoveClip !== 'function') return false;
      if (window.__resolveMoveClip.__variantPinned) return true;
      var orig = window.__resolveMoveClip;
      var w = function(f, m){
        var pinned = (m && m.name) ? VARIANT_PIN[_normName(m.name)] : null;
        if (pinned && !_hasManualEquip(f, m)){ _pinCount++; return pinned; }
        return orig(f, m);
      };
      w.__variantPinned = true;
      if (orig.__akiPinned) w.__akiPinned = true;
      window.__resolveMoveClip = w;
      return true;
    }catch(e){ return false; }
  }
  var okPin = pinResolver();

  window.BANNON_VARIANT_MOVES = {
    positions: madePos, aiPool: aiAdded, pin: okPin,
    variants: VARIANTS.map(function(v){ return v.move; }),
    variantsOf: function(base){
      return VARIANTS.filter(function(v){ return v.base === base; })
        .map(function(v){ return v.move; });
    },
    // Display name per Mars's rule (2026-11-19): the working name, plus the
    // source game in parentheses ONLY when the same base name exists in
    // more than one source game. Computed live from the library (same rule
    // as build_move_variants.py's compute_display_names, data side): find
    // this move's base_name + source_game, count other library entries
    // with the same base_name but a different source_game — a collision
    // means parenthesize. v1 has no collisions, so this returns the name
    // unchanged; the computation is live so the first collision lands
    // without a code change. Falls back to the plain name whenever the
    // library or the fields are absent (unmigrated entries).
    displayName: function(name){
      try{
        var L = window.BANNON_MOVE_LIBRARY;
        if (!L || !L.all) return name;
        var all = L.all();
        var me = null;
        for (var i = 0; i < all.length; i++){
          if (all[i] && all[i].name === name){ me = all[i]; break; }
        }
        if (!me || !me.base_name || !me.source_game) return name;
        for (var j = 0; j < all.length; j++){
          var o = all[j];
          if (o && o !== me && o.base_name === me.base_name &&
              o.source_game && o.source_game !== me.source_game){
            return me.base_name + ' (' + me.source_game + ')';
          }
        }
        return me.base_name;
      }catch(e){ return name; }
    },
    stats: function(){
      var G = (typeof GRAPPLE_POSITIONS !== 'undefined') ? GRAPPLE_POSITIONS : {};
      var out = { resolverPinned: !!(window.__resolveMoveClip && window.__resolveMoveClip.__variantPinned),
                  pinsFired: _pinCount,
                  chokeslamMocap: !!(G.CHOKESLAM && G.CHOKESLAM.mocap &&
                    G.CHOKESLAM.mocap.DELIVER === 'WRESTLING_CHOKESLAM'),
                  aiPool: (typeof GRAPPLE_POS_NAMES !== 'undefined') ?
                    VARIANTS.filter(function(v){ return GRAPPLE_POS_NAMES.indexOf(v.pos) !== -1; }).length : 0 };
      VARIANTS.forEach(function(v){
        out[v.pos.toLowerCase()] = !!(G[v.pos] && G[v.pos].mocap &&
          G[v.pos].mocap.DELIVER === v.clip);
      });
      return out;
    }
  };
  try{ console.log('%c[BANNON_VARIANT_MOVES] ' + VARIANTS.length + ' variant positions bound (Chokeslam 2-6)','color:#7CFC00'); }catch(e){}
})();
