// BANNON AUDIT FIX — A12 (F5): the FINISHER button lies.
// A plain tap on ★ fires the biggest strike, NOT a finisher. A real finisher
// needs MOD+★ at 100 momentum, or a banked finisher (MOD+jab at 50+ banks
// one, max 3). The button says "FINISHER" either way and the #finisherReady
// flash only shows at momentum ≥98. This fragment tells the truth on the
// button itself, ~4×/s. It changes NO behaviour — only the label.
//   momentum >= 100 or banked > 0  -> "FINISHER READY" (armed, gold)
//   otherwise                      -> "FINISHER — HOLD MOD" (plain tap = strike)
// The label element is the button's .lbl-sub span, per the button HTML.
(function(){
  'use strict';

  // --- pure decision logic (also exported for the Node harness) ----------------
  // labelFor: returns { text, ready } for the given momentum (0-100+) and
  // banked finisher count.
  function labelFor(momentum, banked){
    var mom = (typeof momentum === 'number') ? momentum : 0;
    var bank = (typeof banked === 'number') ? banked : 0;
    if (mom >= 100 || bank > 0) return { text: 'FINISHER READY', ready: true };
    return { text: 'FINISHER — HOLD MOD', ready: false };
  }

  var api = { labelFor: labelFor };

  // --- runtime install --------------------------------------------------------
  if (typeof window !== 'undefined' && typeof document !== 'undefined'){
    try{
      setInterval(function(){
        try{
          var btn = document.querySelector('[data-btn="special"]');
          if (!btn) return;
          var p = null;
          try{ p = (typeof window.__playerFighter === 'function') ? window.__playerFighter() : null; }catch(e){}
          if (!p) { try{ p = (typeof fighters !== 'undefined' && fighters[0]) ? fighters[0] : null; }catch(e){} }
          if (!p) return;
          var mom = (typeof p.momentum === 'number') ? p.momentum : 0;
          var bank = (typeof p._finBank === 'number') ? p._finBank : 0;
          var lab = labelFor(mom, bank);
          var span = btn.querySelector('.lbl-sub');
          if (span && span.textContent !== lab.text){
            span.textContent = lab.text;
            span.style.color = lab.ready ? '#ffd700' : '';
          }
          btn.classList.toggle('fin-ready', !!lab.ready);
        }catch(e){}
      }, 250);
    }catch(e){}
  }

  if (typeof module !== 'undefined' && module.exports) module.exports = api;
})();
