// BANNON AUDIT FIX — R5 (lag): DIRECTOR idle gate.
// _loopStep calls DIRECTOR.update(dt) unconditionally. update() builds 30
// worldJoint() calls (fresh vectors) + fresh opt/imp objects + scans all 700
// slots — every frame, even when nothing is pouring. Blood/sweat only spawn
// when D.pouring (panel POUR button only). This fragment wraps update: when
// not pouring, it scans the slots for any live entry (breaking early) and
// returns without the 30 worldJoint allocations when there is none. A scan
// of 700 nulls is trivial against 30 allocations + objects per frame.
(function(){
  'use strict';

  // --- pure decision logic (also exported for the Node harness) ----------------
  // hasLiveSlots: true when any slot entry is live (non-null). Breaks early.
  function hasLiveSlots(slots){
    if (!slots) return false;
    for (var i = 0; i < slots.length; i++){ if (slots[i]) return true; }
    return false;
  }
  // shouldRunUpdate: pouring always runs; otherwise only when a slot is live.
  function shouldRunUpdate(pouring, slots){
    if (pouring) return true;
    return hasLiveSlots(slots);
  }

  var api = { hasLiveSlots: hasLiveSlots, shouldRunUpdate: shouldRunUpdate };

  // --- runtime install --------------------------------------------------------
  if (typeof window !== 'undefined'){
    try{
      var D = window.DIRECTOR;
      if (D && typeof D.update === 'function' && !D.update.__auditR5){
        var orig = D.update;
        var w = function(dt){
          try{
            if (!shouldRunUpdate(!!this.pouring, this.slots)) return;
          }catch(e){}
          return orig.call(this, dt);
        };
        w.__auditR5 = true;
        D.update = w;
      }
    }catch(e){}
  }

  if (typeof module !== 'undefined' && module.exports) module.exports = api;
})();
