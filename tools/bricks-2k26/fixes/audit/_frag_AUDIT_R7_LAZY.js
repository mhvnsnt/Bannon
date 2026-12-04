// BANNON AUDIT FIX — R7 (lag): lazy-load the 4 eager JSONs (2.04 MB).
// Four JSONs fetch at script eval, on the critical boot path:
//   assets/moves/clips/core.json           1,284,691 B
//   assets/moves/moveset_sources.json        570,149 B
//   assets/moves/variant_manifest.json       127,606 B
//   assets/moves/clips_available.json         62,231 B
// The splice script converts each eager load into an exposed ensure function
// (__ensureCoreClips / __ensureMovesetSources / __ensureVariantManifest /
// __ensureClipAvail) that is NOT called at eval. This fragment wires the
// first-use triggers: the first call that actually needs each registry calls
// its ensure function first. Fail-open everywhere: if a registry is not in
// yet, the caller's existing fallback (roster defaults / allow-through /
// individual clip fetch) runs exactly as it does today.
//   core clips     -> first loadClipFor call
//   clips avail    -> first __clipExists call (the manifest gate)
//   moveset sources-> first BANNON_ROSTER_MOVESETS.slot/pick call
//   variant manifest-> first BANNON_MOVE_VARIANTS.of/label/count call
// Note: __clipExists is synchronous and AVAIL loads async, so the first call
// after ensure still returns true (fail-open, as today) and AVAIL populates
// for subsequent calls.
(function(){
  'use strict';

  // --- pure decision logic (also exported for the Node harness) ----------------
  function ensureNeeded(loaded){
    return !loaded;
  }

  var api = { ensureNeeded: ensureNeeded };

  // --- runtime install --------------------------------------------------------
  if (typeof window !== 'undefined'){
    try{
      var ensure = function(name){
        try{
          var fn = window[name];
          if (typeof fn === 'function') fn();
        }catch(e){}
      };
      // core clips + clip avail: first clip load.
      if (typeof window.loadClipFor === 'function' && !window.loadClipFor.__auditR7){
        var origLoad = window.loadClipFor;
        var wLoad = function(name){
          ensure('__ensureCoreClips');
          ensure('__ensureClipAvail');
          return origLoad.apply(this, arguments);
        };
        wLoad.__auditR7 = true;
        window.loadClipFor = wLoad;
      }
      // moveset sources: first roster slot/pick.
      var R = window.BANNON_ROSTER_MOVESETS;
      if (R){
        ['slot', 'pick'].forEach(function(m){
          try{
            if (typeof R[m] === 'function' && !R[m].__auditR7){
              var o = R[m];
              var w = function(){ ensure('__ensureMovesetSources'); return o.apply(this, arguments); };
              w.__auditR7 = true;
              R[m] = w;
            }
          }catch(e){}
        });
      }
      // variant manifest: first variant lookup.
      var V = window.BANNON_MOVE_VARIANTS;
      if (V){
        ['of', 'label', 'count'].forEach(function(m){
          try{
            if (typeof V[m] === 'function' && !V[m].__auditR7){
              var o2 = V[m];
              var w2 = function(){ ensure('__ensureVariantManifest'); return o2.apply(this, arguments); };
              w2.__auditR7 = true;
              V[m] = w2;
            }
          }catch(e){}
        });
      }
    }catch(e){}
  }

  if (typeof module !== 'undefined' && module.exports) module.exports = api;
})();
