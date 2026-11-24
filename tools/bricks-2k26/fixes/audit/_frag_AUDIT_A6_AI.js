// BANNON AUDIT FIX — A16 (C6): the AI never pins or submits.
// startPin / _v77StartSubmission are called only from the player's ZONE
// paths. No AI caller exists, so the AI can never finish a match by fall —
// and since A2 makes falls end matches, the AI needs a path to them.
// This fragment wraps Fighter.prototype.updateAI: after the original runs,
// if this AI fighter is standing, the opponent is down, close, and the
// per-fighter cooldown has expired, it attempts a pin (preferring a pin; a
// submission when the opponent's HP is high but stamina is low, i.e. a long
// grind is the better play). All attempts go through the existing entry
// points — no new minigame code, no faked outcomes.
// Cooldown is per-fighter (~8 s) so the AI does not pin-spam every frame.
(function(){
  'use strict';

  var PIN_RANGE_M = 1.1;
  var COOLDOWN_MS = 8000;

  // --- pure decision logic (also exported for the Node harness) ----------------
  // shouldAttempt: returns 'PIN' | 'SUB' | null.
  // ctx: { selfDown, oppDown, dist, nowMs, lastAttemptMs, oppHpPct,
  //        oppStamPct, selfState, gameState, meterActive }
  function shouldAttempt(ctx){
    if (!ctx) return null;
    if (ctx.gameState !== 'fight') return null;
    if (ctx.meterActive) return null;          // a minigame is already running
    if (ctx.selfDown) return null;             // AI must be standing
    if (!ctx.oppDown) return null;             // opponent must be down
    if (typeof ctx.dist === 'number' && ctx.dist > PIN_RANGE_M) return null;
    if (typeof ctx.nowMs === 'number' && typeof ctx.lastAttemptMs === 'number'
        && (ctx.nowMs - ctx.lastAttemptMs) < COOLDOWN_MS) return null;
    // Prefer the submission when the opponent is healthy but gassed — a pin
    // on a fresh opponent is a waste of the attempt; prefer the pin otherwise.
    if (typeof ctx.oppHpPct === 'number' && typeof ctx.oppStamPct === 'number'
        && ctx.oppHpPct > 55 && ctx.oppStamPct < 30) return 'SUB';
    return 'PIN';
  }

  var api = {
    shouldAttempt: shouldAttempt,
    PIN_RANGE_M: PIN_RANGE_M,
    COOLDOWN_MS: COOLDOWN_MS
  };

  // --- runtime install --------------------------------------------------------
  if (typeof window !== 'undefined'){
    try{
      if (typeof Fighter === 'function' && Fighter.prototype
          && typeof Fighter.prototype.updateAI === 'function'
          && !Fighter.prototype.updateAI.__auditA16){
        var orig = Fighter.prototype.updateAI;
        var wrapped = function(dt){
          var r = orig.call(this, dt);
          try{
            if (this.isPlayer) return r;
            if (typeof gameState !== 'undefined' && gameState !== 'fight') return r;
            var fs = (typeof fighters !== 'undefined') ? fighters : [];
            var opp = null;
            for (var i = 0; i < fs.length; i++){ if (fs[i] && fs[i] !== this){ opp = fs[i]; break; } }
            if (!opp) return r;
            var meter = (typeof document !== 'undefined') ? document.getElementById('subMeter') : null;
            var dx = (this.x || 0) - (opp.x || 0), dz = (this.z || 0) - (opp.z || 0);
            var dec = shouldAttempt({
              gameState: (typeof gameState !== 'undefined') ? gameState : null,
              meterActive: !!(meter && meter._subActive),
              selfDown: (this.state === 'down' || this.state === 'pinned' || !!this.ragdoll),
              oppDown: (opp.state === 'down' || opp.state === 'pinned' || !!opp.ragdoll),
              dist: Math.sqrt(dx * dx + dz * dz),
              nowMs: Date.now(),
              lastAttemptMs: this._auditLastPinAttempt || 0,
              oppHpPct: (typeof opp.hp === 'number' && typeof opp.maxHp === 'number' && opp.maxHp)
                ? (opp.hp / opp.maxHp * 100) : 100,
              oppStamPct: (typeof opp.stamina === 'number') ? opp.stamina : 100
            });
            if (dec){
              this._auditLastPinAttempt = Date.now();
              if (dec === 'PIN' && typeof startPin === 'function'){
                try{ startPin(this, opp); }catch(e){}
              } else if (dec === 'SUB' && typeof window._v77StartSubmission === 'function'){
                try{ window._v77StartSubmission(this, opp, 'SUBMISSION'); }catch(e){}
              }
            }
          }catch(e){}
          return r;
        };
        wrapped.__auditA16 = true;
        Fighter.prototype.updateAI = wrapped;
      }
    }catch(e){}
  }

  if (typeof module !== 'undefined' && module.exports) module.exports = api;
})();
