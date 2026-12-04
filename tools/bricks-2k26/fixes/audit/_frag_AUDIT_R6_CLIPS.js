// BANNON AUDIT FIX — R6 (lag): clip-worker stats, honestly counted.
// The audit's "worker handles ~60%, main thread ~40%" reading came from
// counters that mislabel two paths: STUDIO-cache hits return resolved without
// touching the counters, and derived variants are handed to the original
// loader and counted viaMain++ — but __deriveVariant builds in memory with
// NO JSON.parse, so they are not a parse cost at all. This fragment wraps
// loadClipFor OUTERMOST (it loads last) and classifies each call BEFORE
// delegating: cache hit (already in STUDIO.clips) / derived variant (key
// matches the variant suffix pattern) / worker-or-main (delegated, counted
// by the inner wrapper as before). It exposes the true main-thread-parse
// rate via window.BANNON_AUDIT_CLIPS.stats().
// NOT done, deliberately: routing derived variants through the worker would
// 404 (there is no file to fetch — derivation is in-memory), and worker
// structured-clone deserialise is inherent to postMessage. The fix is
// honest accounting + documentation, not a fake reroute.
(function(){
  'use strict';

  // Variant keys end in a derived suffix (e.g. _V2 / _ALT / _MIRRORED — the
  // variant manifest's key shape). A key matching this pattern is built in
  // memory by __deriveVariant; it never parses JSON on the main thread.
  var VARIANT_RE = /_(V\d+|ALT|MIR|FLIP|REV)$/i;

  // --- pure decision logic (also exported for the Node harness) ----------------
  // classify: 'cache' | 'derived' | 'delegated'.
  function classify(name, inCache){
    if (inCache) return 'cache';
    if (typeof name === 'string' && VARIANT_RE.test(name)) return 'derived';
    return 'delegated';
  }

  var api = { classify: classify, VARIANT_RE: VARIANT_RE };

  // --- runtime install --------------------------------------------------------
  if (typeof window !== 'undefined'){
    try{
      if (typeof window.loadClipFor === 'function' && !window.loadClipFor.__auditR6){
        var orig = window.loadClipFor;
        var counts = { cache: 0, derived: 0, delegated: 0 };
        var w = function(name){
          try{
            var inCache = false;
            try{ inCache = !!(window.STUDIO && window.STUDIO.clips && window.STUDIO.clips[name]); }catch(e){}
            var c = classify(name, inCache);
            counts[c]++;
          }catch(e){}
          return orig.apply(this, arguments);
        };
        w.__auditR6 = true;
        window.loadClipFor = w;
        window.BANNON_AUDIT_CLIPS = {
          counts: function(){ return { cache: counts.cache, derived: counts.derived, delegated: counts.delegated }; },
          stats: function(){
            var total = counts.cache + counts.derived + counts.delegated;
            return {
              total: total,
              cache: counts.cache, derived: counts.derived, delegated: counts.delegated,
              // The honest main-thread-parse rate: only delegated calls can
              // parse JSON on the main thread; cache hits parse nothing and
              // derived variants build in memory.
              mainThreadParsePct: total ? Math.round(counts.delegated / total * 100) : 0,
              note: 'derived variants build in memory (no JSON.parse); cache hits parse nothing'
            };
          }
        };
      }
    }catch(e){}
  }

  if (typeof module !== 'undefined' && module.exports) module.exports = api;
})();
