// BANNON LANE A (match actually starts) — (b) PIN-INITIATION GUARD + COUNT-INTEGRITY STALL.
// Defect D14: a pin must not START or COMPLETE unless the victim is actually
// down. A2 makes pins END the match; nothing guarded a pin starting — or its
// 3-count completing — while both men stood 2 m apart with bodies showing
// nothing. The playtest saw exactly that: a pin called while both stood apart,
// a winner declared while nobody was ever down.
//
// GROUNDING (Bannon engine code in hand — this is NOT 2K26 behaviour):
// - The down test is BANNON_PINS' own: shoulders within SHOULDER_H = 0.15 m
//   of the mat, read off the verlet ragdoll (V.shL / V.shR) else worldJoint
//   ('shL'/'shR') — the engine's own truth about where a body actually is,
//   not a state flag (combined engine L53446 comment + probe). The guard
//   reuses that test and that 0.15 m number, and the 1.15 m REACH the
//   procedural probe uses for "the attacker is covering them".
// - The state-flag pass uses Fighter.prototype.isDown() (L10449):
//   ragdoll || state 'down' || state 'pinnedDown'. That is what makes
//   ROLL-UPS pass honestly: rollup() sets v.state = 'down' BEFORE calling
//   startPin (L53684-53692), and the pinnedDown pose then drops the
//   shoulders to 0.12 m (posePinnedDown, L27902 — inside the 0.15 m test).
//   Roll-ups are exempt by design, and they pass through the state flag,
//   not through a special case.
// - The count stall is a TEXT EDIT in the splice script, inserted into
//   startPin's own 20 ms tick right after the referee-sightline stall
//   (the LoS block: `if (refSees){ refTimer += ... }`). Same pattern as
//   the existing stall: when the victim's shoulders leave the mat or the
//   attacker leaves reach, the count holds where it was instead of
//   advancing. If this fragment is ever absent the edit's typeof guard
//   skips the stall and the old behaviour stands.
// - The guard wraps window.startPin OUTSIDE BANNON_PINS' own wrapper
//   (wrapStartPin, L53642 — legal() + catalogue pick), so a refused pin
//   never reaches the catalogue or the meter, and an allowed pin flows
//   through the existing legal/pick path untouched. A2's 3-count finish
//   wiring is not touched.
// - SAFETY, verified in the code before authoring: the procedural down /
//   pinnedDown poses put worldJoint shoulders at ~0.12 m (posePinnedDown
//   sets shL/shR y=0.12; worldJoint's fallback reads the rig J positions
//   via root.localToWorld, L4495), inside the 0.15 m test — so a genuinely
//   down body passes and the guard cannot make legitimate pins impossible.
//   A standing body reads ~1.34 m (POSE.stance shoulders) and fails.
// - What is NOT in hand: 2K26's own pin / fall state-machine code. Same
//   exact blocker as the bell settle (see that fragment's header):
//   inside the 15 game CAKs; unlock = AuroraForge CAK Foundry extraction
//   from the owner's 2K26 install (CAK lane). This guard is Bannon engine
//   code, labelled as such.
//
// BEHAVIOUR:
// - startPin(a, v) is refused unless the victim isDown() OR his shoulders
//   are within 0.15 m of the mat. Refusal announces 'NO FALL — still on
//   his feet' and counts in __laneA.pinRefusals; the meter never activates.
// - Once a pin is running, each tick holds the count while the victim's
//   shoulders are off the mat or the attacker is more than 1.15 m away.
//   The first 400 ms after pin start are grace — a roll-up's pinnedDown
//   pose needs one frame to drop the shoulders from standing.
(function(){
  'use strict';

  var SHOULDER_H = 0.15;   // BANNON_PINS SHOULDER_H — metres above the mat
  var REACH = 1.15;        // BANNON_PINS REACH — attacker covering distance
  var GRACE_MS = 400;      // pose needs one frame to drop after startPin
  var _pinStartPerf = 0;   // performance.now() at the last allowed startPin

  function shoulderY(v, side){
    try{
      if (v.V && v.V[side] && v.V[side].pos) return v.V[side].pos.y;
    }catch(e){}
    try{
      if (v.worldJoint){
        var w = v.worldJoint(side);
        if (w && typeof w.y === 'number') return w.y;
      }
    }catch(e){}
    return null;
  }

  // shouldersDown(v) — both shoulder proxies within 15 cm of the mat.
  // Same source BANNON_PINS.probe reads. Null when unreadable (no pass).
  function shouldersDown(v){
    if (!v) return false;
    var l = shoulderY(v, 'shL'), r = shoulderY(v, 'shR');
    if (l == null || r == null) return false;
    return l <= SHOULDER_H && r <= SHOULDER_H;
  }

  function isDown(v){
    try{ if (v && typeof v.isDown === 'function') return !!v.isDown(); }catch(e){}
    if (!v) return false;
    return !!v.ragdoll || v.state === 'down' || v.state === 'pinnedDown';
  }

  // pinMayStart(a, v) — the initiation guard. State-flag pass first
  // (covers roll-ups: state 'down' is set before startPin is called),
  // shoulders pass second (covers a body down without the flag).
  function pinMayStart(a, v){
    if (!a || !v) return { ok: false, reason: 'no fighters' };
    if (isDown(v)) return { ok: true, via: 'state' };
    if (shouldersDown(v)) return { ok: true, via: 'shoulders' };
    return { ok: false, reason: 'victim still on his feet' };
  }

  function gap(a, v){
    try{ return Math.hypot((a.x || 0) - (v.x || 0), (a.z || 0) - (v.z || 0)); }catch(e){ return Infinity; }
  }

  // pinCountMayAdvance(a, v, nowMs) — the per-tick stall test, called from
  // startPin's tick by the splice's text edit. Grace window first (the
  // pinnedDown pose needs one frame to drop the shoulders), then shoulders
  // down AND attacker still in reach.
  function pinCountMayAdvance(a, v, nowMs){
    if (!a || !v) return { ok: false, reason: 'no fighters' };
    var now = (typeof nowMs === 'number') ? nowMs : 0;
    if (_pinStartPerf > 0 && (now - _pinStartPerf) < GRACE_MS) return { ok: true, via: 'grace' };
    if (!shouldersDown(v)) return { ok: false, reason: 'shoulders off the mat' };
    if (gap(a, v) > REACH) return { ok: false, reason: 'attacker out of reach' };
    return { ok: true, via: 'covered' };
  }

  var api = {
    shouldersDown: shouldersDown,
    pinMayStart: pinMayStart,
    pinCountMayAdvance: pinCountMayAdvance,
    SHOULDER_H: SHOULDER_H,
    REACH: REACH,
    GRACE_MS: GRACE_MS,
    _setPinStartPerf: function(t){ _pinStartPerf = t; }
  };

  // --- runtime install --------------------------------------------------------
  if (typeof window !== 'undefined'){
    window.__laneA = window.__laneA || {};
    window.__laneA.shouldersDown = shouldersDown;
    window.__laneA.pinMayStart = pinMayStart;
    window.__laneA.pinCountMayAdvance = pinCountMayAdvance;
    window.__laneA._setPinStartPerf = function(t){ _pinStartPerf = t; };
    window.__laneA.pinRefusals = window.__laneA.pinRefusals || 0;

    var _tries = 0;
    (function installPinGuard(){
      try{
        if (typeof window.startPin !== 'function'){
          if (_tries++ < 40) setTimeout(installPinGuard, 250);   // same race retry as BANNON_PINS
          return;
        }
        if (window.startPin.__laneA) return;                    // never double-wrap
        var orig = window.startPin;
        var wrapped = function(a, v){
          var chk = pinMayStart(a, v);
          if (!chk.ok){
            window.__laneA.pinRefusals++;
            try{
              if (typeof announce === 'function'){
                var nm = '?';
                try{ nm = (v && v.opts && v.opts.name) || (v && v.name) || '?'; }catch(e){}
                announce('NO FALL', nm + ' is still on his feet');
              }
            }catch(e){}
            return;
          }
          try{ _pinStartPerf = (typeof performance !== 'undefined' && performance.now) ? performance.now() : Date.now(); }catch(e){ _pinStartPerf = Date.now(); }
          try{ window.__laneA_pinStart = Date.now(); }catch(e){}
          return orig.apply(this, arguments);
        };
        wrapped.__laneA = true;
        window.startPin = wrapped;
      }catch(e){}
    })();
  }

  if (typeof module !== 'undefined' && module.exports) module.exports = api;
})();
