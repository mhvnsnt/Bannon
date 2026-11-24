// BANNON AUDIT FIX — A1 (M0): bell gate.
// The BANNON_PHASE poll lives in a closure setInterval and cannot be wrapped at
// runtime, so the reset-persistence and running-branch ceiling are TEXT EDITS
// (see splice_audit_fixes.py). This fragment covers what CAN be wrapped:
//  1. breakout() feedback — the engine silently returns false when the match is
//     not ACTIVE; the player deserves to know the bell never rang.
//  2. A watchdog that announces (once) when gameState==='fight' but the combat
//     phase has been 'NONE' for >10 s — the exact freeze the audit saw.
//  3. A status handle so a live check can read the phase state directly.
// The watchdog announces; it never auto-rings and never auto-starts a match.
// (Owner rule: no auto-delivery, no auto-anything — the bell is a player-visible
// event, not something the engine does on its own.)
(function(){
  'use strict';

  // --- pure decision logic (also exported for the Node harness) ----------------
  // shouldAnnounceStuck: gameState is 'fight', combat phase is 'NONE', and it
  // has been that way longer than the threshold, and we have not announced yet.
  function shouldAnnounceStuck(gameState, combatPhase, noneSinceMs, nowMs, announced){
    if (gameState !== 'fight') return false;
    if (combatPhase !== 'NONE') return false;
    if (announced) return false;
    return (nowMs - noneSinceMs) > 10000;
  }
  // shouldLogReset: the phase poll wants to reset an ACTIVE match because the
  // gameState left 'fight'/'pause'. Only log/allow after 3 consecutive ticks
  // (300 ms at the poll's 100 ms cadence) — a single stray read must not nuke
  // a live match. Returns the new consecutive count.
  function resetVisits(prev, stillActive){
    return stillActive ? 0 : (prev + 1);
  }
  function shouldReset(visits){
    return visits >= 3;
  }
  // runningCeiling: the running branch must ring the bell even while a
  // sequence claims to be running, once the ceiling passes.
  function shouldRingDespiteRunning(elapsedMs, ceilMs){
    return elapsedMs >= ceilMs;
  }

  var api = {
    shouldAnnounceStuck: shouldAnnounceStuck,
    resetVisits: resetVisits,
    shouldReset: shouldReset,
    shouldRingDespiteRunning: shouldRingDespiteRunning,
    STUCK_AFTER_MS: 10000,
    RESET_TICKS: 3,
    CEIL_MS: 60000
  };

  // --- runtime install --------------------------------------------------------
  if (typeof window !== 'undefined'){
    try{
      var PH = window.BANNON_PHASE;
      // 1. breakout() feedback: wrap the exposed breakout so a call while the
      // match is not ACTIVE announces instead of silently returning false.
      if (PH && typeof PH.breakout === 'function' && !PH.breakout.__auditA1){
        var origBreakout = PH.breakout;
        var wrapped = function(){
          var st = null;
          try{ st = PH.state ? PH.state() : null; }catch(e){}
          var r = origBreakout.apply(this, arguments);
          if (r === false && st && st.matchState !== 'ACTIVE'){
            try{
              if (typeof announce === 'function') announce('THE BELL NEVER RANG', 'the match is not active — start a match first');
            }catch(e){}
            try{ if (PH.log) PH.log('breakout refused: match=' + st.matchState + ' pres=' + st.presentationState + ' combat=' + st.combatPhase); }catch(e){}
          }
          return r;
        };
        wrapped.__auditA1 = true;
        PH.breakout = wrapped;
      }
      // 2. Watchdog: poll twice a second; announce once when fight+NONE>10s.
      var noneSince = 0, announced = false;
      var st = window.__auditBell = { noneSince: 0, announced: false, lastCheck: 0 };
      setInterval(function(){
        try{
          var gs = (typeof gameState !== 'undefined') ? gameState : null;
          var cp = 'NONE';
          try{ if (PH && PH.state) cp = PH.state().combatPhase || 'NONE'; }catch(e){}
          var now = Date.now();
          st.lastCheck = now;
          if (gs === 'fight' && cp === 'NONE'){
            if (!noneSince) noneSince = now;
            st.noneSince = noneSince;
            if (shouldAnnounceStuck(gs, cp, noneSince, now, announced)){
              announced = true; st.announced = true;
              try{ if (typeof announce === 'function') announce('MATCH STUCK — BELL NEVER RANG', 'entrance finished but combat never started'); }catch(e){}
              try{ if (PH && PH.log) PH.log('WATCHDOG: fight+NONE for >10s, bell never rang'); }catch(e){}
            }
          } else {
            noneSince = 0; announced = false;
            st.noneSince = 0; st.announced = false;
          }
        }catch(e){}
      }, 500);
    }catch(e){}
  }

  if (typeof module !== 'undefined' && module.exports) module.exports = api;
})();
