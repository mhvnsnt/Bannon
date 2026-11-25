// BANNON AUDIT FIX — A13 (F6/F7): silent failures get an answer.
// Two inputs fail silently today:
//  F6 — a mistimed reversal returns false with no feedback; the player cannot
//       tell "too early" from "no attack incoming".
//  F7 — a failed grab returns false with no reason; the player cannot tell
//       "too far" from "opponent is down".
// This fragment wraps both entry points. On a failure it announces the reason
// (and only for the player fighter, so AI misses stay silent). It changes NO
// timing, NO windows, NO ranges — only the feedback.
// Reversal mistime (from the engine's own window): an attack IS incoming
// (attacker state 'attack', phase inside the 0.06–0.42 window, in range,
// no lockout) but __tryReversal returned false — that is a mistime, not a
// "nothing to reverse". Grab reasons mirror startGrab's own guards.
(function(){
  'use strict';

  // --- pure decision logic (also exported for the Node harness) ----------------
  // reversalWasMistimed: orig returned false, but an attack was incoming in
  // the window — the press was a mistime, not a no-op.
  function reversalWasMistimed(origResult, incoming){
    if (origResult !== false) return false;
    if (!incoming) return false;
    return !!(incoming.inWindow && incoming.inRange && !incoming.lockedOut);
  }
  // grabReason: classify a failed startGrab. ctx mirrors startGrab's guards.
  // Returns a short player-facing reason string, or null when no reason fits.
  function grabReason(ctx){
    if (!ctx) return null;
    if (ctx.wrongState) return 'CANNOT GRAB NOW';
    if (ctx.oppDown) return 'OPPONENT IS DOWN';
    if (ctx.oppInvuln) return 'OPPONENT IS INVULNERABLE';
    if (ctx.oppGrabbed) return 'OPPONENT IS ALREADY GRABBED';
    if (ctx.blockingRunnerSprawl) return 'BLOCKED — RUNNER SPRAWLS';
    if (typeof ctx.dist === 'number' && ctx.dist > 1.6) return 'TOO FAR TO GRAB';
    return 'CANNOT GRAB';
  }

  var api = {
    reversalWasMistimed: reversalWasMistimed,
    grabReason: grabReason
  };

  // --- runtime install --------------------------------------------------------
  if (typeof window !== 'undefined'){
    try{
      // F6: wrap __tryReversal.
      if (typeof window.__tryReversal === 'function' && !window.__tryReversal.__auditA13){
        var origRev = window.__tryReversal;
        var wRev = function(def){
          var pre = null;
          try{
            var fs = (typeof fighters !== 'undefined') ? fighters : [];
            var me = (typeof window.__playerFighter === 'function') ? window.__playerFighter() : (fs[0] || null);
            var opp = null;
            for (var i = 0; i < fs.length; i++){ if (fs[i] && fs[i] !== me){ opp = fs[i]; break; } }
            if (me && opp){
              var atk = opp.state === 'attack';
              var ph = (typeof opp.stateTime === 'number') ? opp.stateTime : 0;
              var cw = 1; // window width scale; the engine's own 0.06–0.42 phase band
              var dx = (me.x || 0) - (opp.x || 0), dz = (me.z || 0) - (opp.z || 0);
              pre = {
                inWindow: atk && ph >= 0.06 && ph <= 0.42,
                inRange: Math.sqrt(dx * dx + dz * dz) <= 1.9,
                lockedOut: !!(def && def._revLock && def._revLock > 0)
              };
            }
          }catch(e){}
          var r = origRev.apply(this, arguments);
          try{
            if (reversalWasMistimed(r, pre)){
              if (typeof announce === 'function') announce('REVERSAL MISTIMED', 'too early — wait for the strike');
            }
          }catch(e){}
          return r;
        };
        wRev.__auditA13 = true;
        window.__tryReversal = wRev;
      }
      // F7: wrap Fighter.prototype.startGrab.
      if (typeof Fighter === 'function' && Fighter.prototype
          && typeof Fighter.prototype.startGrab === 'function'
          && !Fighter.prototype.startGrab.__auditA13){
        var origGrab = Fighter.prototype.startGrab;
        var wGrab = function(opp){
          var r = origGrab.apply(this, arguments);
          try{
            if (r === false && this && this.isPlayer){
              var dx = (this.x || 0) - ((opp && opp.x) || 0);
              var dz = (this.z || 0) - ((opp && opp.z) || 0);
              var reason = grabReason({
                wrongState: !(this.state === 'idle' || this.state === 'walk' || this.state === 'run'),
                oppDown: !!(opp && (opp.state === 'down' || opp.state === 'pinned')),
                oppInvuln: !!(opp && opp.invuln),
                oppGrabbed: !!(opp && opp.grabbedBy),
                blockingRunnerSprawl: !!(opp && opp.blocking && this.running),
                dist: Math.sqrt(dx * dx + dz * dz)
              });
              if (reason && typeof announce === 'function') announce(reason, '');
            }
          }catch(e){}
          return r;
        };
        wGrab.__auditA13 = true;
        Fighter.prototype.startGrab = wGrab;
      }
    }catch(e){}
  }

  if (typeof module !== 'undefined' && module.exports) module.exports = api;
})();
