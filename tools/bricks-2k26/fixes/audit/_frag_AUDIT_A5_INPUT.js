// BANNON AUDIT FIX — A5 (F1): PLAY AS P2 routing.
// Nine input sites hard-code `const p = fighters[0];`, so PLAY AS P2 still
// drives P1. The engine already sets isPlayer reliably in startFight
// (p1Human / p2Human from MATCH_SETUP) and the main loop already gates AI on
// `!f.isPlayer`. This fragment is the single lookup every input site should
// use; the splice script retargets the nine sites (plus the reversal ticker
// and the keyboard reversal) to it.
// CRITICAL: in AI-vs-AI there is NO player fighter, so this returns null —
// never falls back to fighters[0], or taps would hijack P1 in a demo match.
// The input functions already `if (!p) return;`, so null is safe.
(function(){
  'use strict';

  // --- pure decision logic (also exported for the Node harness) ----------------
  // playerFighter: first fighter with isPlayer truthy, else null.
  function playerFighter(fighters){
    if (!fighters || !fighters.length) return null;
    for (var i = 0; i < fighters.length; i++){
      if (fighters[i] && fighters[i].isPlayer) return fighters[i];
    }
    return null;
  }

  var api = { playerFighter: playerFighter };

  // --- runtime install --------------------------------------------------------
  if (typeof window !== 'undefined'){
    try{
      window.__playerFighter = function(){
        try{
          var fs = (typeof fighters !== 'undefined') ? fighters : [];
          return playerFighter(fs);
        }catch(e){ return null; }
      };
    }catch(e){}
  }

  if (typeof module !== 'undefined' && module.exports) module.exports = api;
})();
