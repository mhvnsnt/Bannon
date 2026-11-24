// BANNON AUDIT FIX — A2 (C1/C2): a pinfall or submission ENDS the match.
// Today the pin 3-count and the tapout set the victim's hp to 0 and announce,
// but never call declareWinner — so the match never ends, the loser regenerates
// (4.5%/s above 0) and the "win" evaporates. The in-file MATCHRULES comment
// states the rule: "Falls, submissions and count-outs finish matches — not the
// meter". This fragment is the finish path; the text edits in the splice script
// wire the call sites (pin 3-count, sub tapout, PIN-type 3-count) and guard the
// regen + resetForRound paths.
// Owner question, flagged not decided: the finish route itself (pin/sub finish
// per the MATCHRULES comment) is authored here but flagged for owner
// confirmation in RECORD.md.
// Timing: 1.6 s deferral, matching the existing KO sites, so the fall
// celebration plays before the winner screen. The guard in declareWinner
// (C4/A4) covers quitting during that window.
(function(){
  'use strict';

  var FALL_DELAY_MS = 1600;

  // --- pure decision logic (also exported for the Node harness) ----------------
  // decideFall: returns a finish record, or null with a reason when the fall
  // must NOT finish the match.
  function decideFall(ctx){
    // ctx: { attacker, victim, kind, gameState, matchActive, victimFallen,
    //        victimHp, declareWinnerFn }
    if (!ctx || !ctx.attacker || !ctx.victim) return { ok: false, reason: 'no-fighters' };
    if (ctx.victimFallen) return { ok: false, reason: 'already-fallen' };
    if (ctx.gameState === 'menu') return { ok: false, reason: 'quit-to-menu' };
    if (ctx.matchActive === false) return { ok: false, reason: 'match-not-active' };
    if (typeof ctx.declareWinnerFn !== 'function') return { ok: false, reason: 'no-declareWinner' };
    return { ok: true, delayMs: FALL_DELAY_MS, kind: ctx.kind || 'PIN' };
  }

  var api = {
    decideFall: decideFall,
    FALL_DELAY_MS: FALL_DELAY_MS
  };

  // --- runtime install --------------------------------------------------------
  if (typeof window !== 'undefined'){
    try{
      var pending = []; // {attacker, victim, kind, timer}
      window.__bannonFallFinish = function(attacker, victim, kind){
        try{
          var ctx = {
            attacker: attacker, victim: victim, kind: kind,
            gameState: (typeof gameState !== 'undefined') ? gameState : null,
            matchActive: (window.BANNON_PHASE && window.BANNON_PHASE.officialMatch)
              ? !!window.BANNON_PHASE.officialMatch() : true,
            victimFallen: !!(victim && victim._fallen),
            declareWinnerFn: (typeof declareWinner === 'function') ? declareWinner : null
          };
          var d = decideFall(ctx);
          if (!d.ok){
            try{ console.log('[AUDIT A2] fall finish refused: ' + d.reason); }catch(e){}
            return false;
          }
          // Mark the fall NOW so regen (guarded by the splice edit) cannot
          // resurrect the loser during the 1.6 s celebration window.
          try{ victim._fallen = true; }catch(e){}
          try{ victim._koTriggered = false; }catch(e){}
          var rec = { attacker: attacker, victim: victim, kind: d.kind, timer: null };
          rec.timer = setTimeout(function(){
            try{
              // Re-check the quit guard at fire time (C4's declareWinner guard
              // is the second line of defence; this is the first).
              if ((typeof gameState !== 'undefined') && gameState === 'menu') return;
              if (typeof declareWinner === 'function') declareWinner(attacker, victim);
            }catch(e){}
            var i = pending.indexOf(rec); if (i >= 0) pending.splice(i, 1);
          }, d.delayMs);
          pending.push(rec);
          return true;
        }catch(e){ return false; }
      };
      window.__bannonFallPending = function(){ return pending.length; };
      // Cancel any pending fall (used when a round is reset mid-window).
      window.__bannonFallCancel = function(){
        try{ pending.forEach(function(r){ clearTimeout(r.timer); }); pending.length = 0; }catch(e){}
      };
    }catch(e){}
  }

  if (typeof module !== 'undefined' && module.exports) module.exports = api;
})();
