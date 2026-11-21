// BANNON_AKI_MOVES — the AKI retarget's engine bindings (2026-11-19, workstream 3).
//
// CANONICAL SOURCE: this file. Do NOT hand-edit the brick inside
// BANNON_v150.html / BANNON_v150.src.html — edit here and re-run
// tools/aki/inject_bricks.py, which injects this brick into both files.
//
// The No Mercy clips are DATA (assets/moves/clips/AKI_*.json, wired through
// the maps + CAPTURES/PAIRS). This brick is the ENGINE side: the grapple
// positions the clips drive, the dive type the Frog Splash routes to, the
// SPINEBUSTER delivery binding, and the AKI-EXACT PIN that keeps the six
// combat-map AKI moves from being overridden by variety rotation or position
// defaults. No on-screen text of any kind is added here.
//
// EASY-MOVE LANE (2026-11-20): the FALLAWAY_SLAM delivery binding (same
// bind-only-if-empty pattern as SPINEBUSTER) + the punch-family pins. Only
// the clips that PASSED the frame verdicts are pinned/bound (successor
// lane, PR #156 commit 655606d2: 5 PASS + 2 BORDERLINE-ship). The 9 FAIL
// strikes have no binding here — v2 does NOT fix their folds (the v1/v2
// frames agree; the fold is in the clip data), so their positions bind
// only when a YAW-CAPABLE converter (v3) lands fixed clips. See
// docs/handoff/web-upgrade-easymoves.md.
(function(){
  'use strict';
  if (typeof window === 'undefined') return;

  // ── 1. NEW GRAPPLE POSITIONS ──────────────────────────────────────────────
  // Each new position borrows the liftPoses + slave of the nearest existing
  // position (the grab-phase poses are procedural; the DELIVERY is the AKI
  // clip, bound via .mocap). The borrow is by reference — one definition,
  // two positions — so a future fix to the source pose fixes both. Nothing
  // in the engine mutates liftPoses at runtime, so sharing the array is safe.
  function addPositions(){
    try{
      if (typeof GRAPPLE_POSITIONS === 'undefined') return false;
      var G = GRAPPLE_POSITIONS;
      function borrow(key, model, over){
        if (G[key] || !G[model]) return false;
        var p = { label: over.label, off: over.off, oppYaw: over.oppYaw,
                  delivery: over.delivery, basePow: over.basePow,
                  lift0: over.lift0, land: over.land, liftDur: over.liftDur,
                  liftPoses: G[model].liftPoses, slave: G[model].slave,
                  mocap: { DELIVER: over.clip, v: { DELIVER: over.recv } } };
        if (over.rear) p.rear = true;
        if (over.back) p.back = true;
        G[key] = p;
        return true;
      }
      // STUNNER — instant (isInstantMove matches STUNNER), snap drop. DDT's
      // facelock grab is the nearest setup.
      borrow('STUNNER', 'DDT', { label:'STUNNER', off:0.18, oppYaw:Math.PI,
        delivery:'drop', basePow:106, lift0:-0.45, land:'back', liftDur:0.70,
        clip:'AKI_STUNNER_P1', recv:'AKI_STUNNER_P1__RECV' });
      // PILEDRIVER — carry + spike. BRAINBUSTER's hoist is the nearest setup.
      borrow('PILEDRIVER', 'BRAINBUSTER', { label:'PILEDRIVER', off:0.14, oppYaw:Math.PI,
        delivery:'spike', basePow:112, lift0:0.0, land:'head', liftDur:0.72,
        clip:'AKI_PILEDRIVER_P1', recv:'AKI_PILEDRIVER_P1__RECV' });
      // GERMAN_PIN — rear bridge pin. REAR_SUPLEX's arm-trap setup; the
      // 'german' delivery bridges (poseDeliver's suplex-bridge branch).
      borrow('GERMAN_PIN', 'REAR_SUPLEX', { label:'GERMAN SUPLEX PIN', off:-0.04, oppYaw:0,
        delivery:'german', basePow:104, lift0:0.5, land:'neck', liftDur:0.90,
        rear:true, back:true,
        clip:'AKI_GERMAN_SUPLEX_PIN_P1', recv:'AKI_GERMAN_SUPLEX_PIN_P1__RECV' });
      // ANGLE_SLAM — front lift + slam. VERTICAL_SUPLEX's overhead hoist.
      borrow('ANGLE_SLAM', 'VERTICAL_SUPLEX', { label:'ANGLE SLAM', off:0.14, oppYaw:Math.PI,
        delivery:'slam', basePow:110, lift0:0.0, land:'back', liftDur:0.68,
        clip:'AKI_ANGLE_SLAM_P1', recv:'AKI_ANGLE_SLAM_P1__RECV' });
      // ROLLING_GERMANS — rear toss sequence. REAR_SUPLEX's setup; the clip
      // is the looped cycle (AKI_ROLLING_GERMANS_REPEAT), not the 10-frame setup.
      borrow('ROLLING_GERMANS', 'REAR_SUPLEX', { label:'ROLLING GERMANS', off:-0.04, oppYaw:0,
        delivery:'toss', basePow:106, lift0:0.5, land:'neck', liftDur:0.90,
        rear:true, back:true,
        clip:'AKI_ROLLING_GERMANS_REPEAT', recv:'AKI_ROLLING_GERMANS_REPEAT__RECV' });
      // SPINEBUSTER — the existing position, given its AKI delivery. Only
      // binds when nothing is bound yet: a player's manual equip (localStorage
      // BANNON_GRAPPLES) always wins over this default.
      if (G.SPINEBUSTER && !G.SPINEBUSTER.mocap){
        G.SPINEBUSTER.mocap = { DELIVER:'AKI_SPINEBUSTER_P1',
          v:{ DELIVER:'AKI_SPINEBUSTER_P1__RECV' } };
      }
      // FALLAWAY_SLAM (easy-move lane) — the existing position, given its
      // AKI delivery. Same bind-only-if-empty rule as SPINEBUSTER. The
      // position hosts exactly Comet Fallaway + Fallaway Slam, so binding
      // it cannot misfire onto another move.
      if (G.FALLAWAY_SLAM && !G.FALLAWAY_SLAM.mocap){
        G.FALLAWAY_SLAM.mocap = { DELIVER:'AKI_FALLAWAY_SLAM_P1',
          v:{ DELIVER:'AKI_FALLAWAY_SLAM_P1__RECV' } };
      }
      return true;
    }catch(e){ return false; }
  }

  // ── 2. FROG SPLASH DIVE TYPE ──────────────────────────────────────────────
  // The library's Frog Splash carries dive key FROG_SPLASH, but DIVE_TYPES
  // only had SPLASH (label 'FROG SPLASH') — startDive fell back to CROSSBODY.
  // FROG_SPLASH takes SPLASH's numbers + the AKI clip. SPLASH is untouched.
  // NOTE: poseDive is fully procedural and never consults .clip — the clip
  // field is metadata + the PAIRS hook until a dive-clip player exists.
  function addFrogSplash(){
    try{
      if (typeof DIVE_TYPES === 'undefined' || DIVE_TYPES.FROG_SPLASH) return true;
      var s = DIVE_TYPES.SPLASH;
      if (!s) return false;
      DIVE_TYPES.FROG_SPLASH = { label:'FROG SPLASH', dur:s.dur, spin:s.spin,
        pow:s.pow, arc:s.arc, clip:'AKI_FROG_SPLASH_P1' };
      return true;
    }catch(e){ return false; }
  }

  var okPos = addPositions();
  var okDive = addFrogSplash();

  // ── 3. AKI-EXACT PIN ──────────────────────────────────────────────────────
  // __resolveMoveClip's step 3 (variety rotation) OVERRIDES the combat map's
  // pick whenever the rotated clip fits — and step 1 (position default) can
  // beat the map outright. MEASURED 2026-11-19 (headless gate): the Gore
  // resolved to 'ShoulderBag' instead of the map's AKI_SPEAR_P1, because the
  // move bucketed to ST_F_RUN_L (BANNON's pool there is ShoulderBag alone)
  // and ShoulderBag's STRIKE_RUN engine fits a running shoulder strike.
  // These six moves have an EXACT authored AKI animation; variety must not
  // substitute a different-looking move for them. Pin them — UNLESS the
  // player manually equipped a clip for the move's position (the engine's
  // own rule: a manual equip always wins). The manual-equip check reads
  // localStorage bannon_movesets_v1 DIRECTLY, because the public
  // equippedClipFor() cannot distinguish a manual equip from a position
  // default. The pin returns exactly what the combat map would have
  // returned, so residency/lazy-load behaviour is unchanged.
  var AKI_PIN = {
    'GORE': 'AKI_SPEAR_P1',
    'SPEAR': 'AKI_SPEAR_P1',
    'LOU_THESZ_PRESS': 'AKI_LOU_THESZ_PRESS_P1',
    'SENTON_SPLASH': 'AKI_SENTON_SPLASH_P1',
    'ROLLING_THUNDER': 'AKI_SENTON_SPLASH_P1',   // substitute, labelled in the maps
    'VAN_DAMINATOR': 'AKI_SPINNING_HEEL_KICK',   // substitute, labelled in the maps
    // EASY-MOVE LANE (2026-11-20) — the shipping punch families (jab, hook,
    // uppercut) + the shipping library strikes. Same rule as above: these
    // moves have an EXACT authored AKI animation and variety rotation must
    // not substitute a different-looking move for them. Jab/uppercut are
    // BORDERLINE-ship per the frame verdicts (655606d2); the cross and the
    // 9 FAIL strikes are NOT pinned — their clips failed the frame check.
    'FIRE_JAB': 'AKI_JAB',
    'BODY_JAB': 'AKI_JAB',
    'FLICKER_JAB': 'AKI_JAB',
    'GINGA_JAB': 'AKI_JAB',
    'DOUBLE_JAB': 'AKI_JAB',
    'PISTON_JAB': 'AKI_JAB',
    'SCORPIO_HOOK': 'AKI_HOOK_PUNCH',
    'LEFT_HOOK': 'AKI_HOOK_PUNCH',
    'GAZELLE_HOOK': 'AKI_HOOK_PUNCH',
    'BODY_HOOK': 'AKI_HOOK_PUNCH',
    'CHECK_HOOK': 'AKI_HOOK_PUNCH',
    'SHOVEL_HOOK': 'AKI_HOOK_PUNCH',
    'LIVER_SHOT': 'AKI_HOOK_PUNCH',
    'RIGHT_HOOK': 'AKI_HOOK_PUNCH',
    'RIGHT_BODY_HOOK': 'AKI_HOOK_PUNCH',
    'LEAD_HOOK': 'AKI_HOOK_PUNCH',
    'HAYMAKER': 'AKI_HOOK_PUNCH',
    'RIGHT_RIP': 'AKI_UPPERCUT',
    'LEAD_UPPERCUT': 'AKI_UPPERCUT',
    'BODY_UPPERCUT': 'AKI_UPPERCUT',
    'GAZELLE_UPPERCUT': 'AKI_UPPERCUT',
    'HELLHOOK_UPPERCUT': 'AKI_UPPERCUT',
    'JAB': 'AKI_JAB',
    'HOOK_PUNCH_01': 'AKI_HOOK_PUNCH',
    'UPPERCUT_01': 'AKI_UPPERCUT'
  };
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
      if (window.__resolveMoveClip.__akiPinned) return true;
      var orig = window.__resolveMoveClip;
      var w = function(f, m){
        var pinned = (m && m.name) ? AKI_PIN[_normName(m.name)] : null;
        if (pinned && !_hasManualEquip(f, m)){ _pinCount++; return pinned; }
        return orig(f, m);
      };
      w.__akiPinned = true;
      window.__resolveMoveClip = w;
      return true;
    }catch(e){ return false; }
  }
  var okPin = pinResolver();

  window.BANNON_AKI_MOVES = {
    positions: okPos, dive: okDive, pin: okPin,
    stats: function(){
      var G = (typeof GRAPPLE_POSITIONS !== 'undefined') ? GRAPPLE_POSITIONS : {};
      return { stunner: !!G.STUNNER, piledriver: !!G.PILEDRIVER,
               germanPin: !!G.GERMAN_PIN, angleSlam: !!G.ANGLE_SLAM,
               rollingGermans: !!G.ROLLING_GERMANS,
               spinebusterMocap: !!(G.SPINEBUSTER && G.SPINEBUSTER.mocap),
               fallawayMocap: !!(G.FALLAWAY_SLAM && G.FALLAWAY_SLAM.mocap),
               frogSplash: !!(typeof DIVE_TYPES !== 'undefined' && DIVE_TYPES.FROG_SPLASH),
               resolverPinned: !!(window.__resolveMoveClip && window.__resolveMoveClip.__akiPinned),
               pinsFired: _pinCount };
    }
  };
  try{ console.log('%c[BANNON_AKI_MOVES] AKI positions + Frog Splash dive bound','color:#7CFC00'); }catch(e){}
})();
