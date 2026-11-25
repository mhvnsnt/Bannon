/* ============================================================================
   BANNON PERF FIX P0-1 — duplicate GLB request + stale-load guard discards
   the finished parse. First successful bind 62.9 s (in-file measurement).
   ============================================================================
   ANCHORS (verified in ~/workspace/bannon-animations-live/BANNON_v150.animlive.html):
   - loadFighterModel()            L18718. In-flight guard exists L18731-18734
     (f._modelInFlight === url, 45 s window) but it is PER-FIGHTER-OBJECT:
     startFight() (L17311-17346) rebuilds Fighter objects, resetting the flag,
     and applyCharModels() + applyChosenModels() both run at the bell
     (L17348-17349). Two call paths can therefore race the guard, each bumps
     f._modelReqId (L18743), and the stale guard in _bindFighterGltf
     (L18533-18535) then DISPOSES the finished parse of the earlier request
     because its reqId is no longer current — even when the newer request is
     for the SAME url on the SAME fighter.
   - _bindFighterGltf()            L18519; stale guard L18533-18535.
   - BANNON_LOAD_GATE parse cache  __glbCacheClone / __glbCachePut (L552+,
     L18749-18753, L18523): a cached URL binds in milliseconds — kept.

   2K26 GROUNDING — NOT IN HAND for this behavior. No 2K26 engine source is
   held, and the decrypted Sdb strings we hold (bannon-cas-sdb-eng.json) are
   commentary/UI strings, not loader code — they say nothing about how 2K26
   dedupes model loads. Do NOT claim this is "how 2K26 loads models".
   Closest verified code we DO hold:
   (a) the 2K26 clip store we extracted IS per-move files
       (clips-manifest.json, 97 clips, 71.1 MB total) — one file per move,
       fetched individually, which is the granularity this fix assumes;
   (b) Bannon's own __glbCache (parse once, bind from cache) — the one
       loader behavior already proven working, kept untouched by this fix.
   The fix itself is loader hygiene (dedupe + never discard a finished parse
   for the same asset), not a 2K26 behavior.

   APPLY (merge job, before the engine rebuild):
   1. TEXT EDIT — _bindFighterGltf stale guard (OLD/NEW below, exact text;
      splice_performance_fixes.py applies + asserts x1):
      OLD:
        if(reqId!=null && (f!==reqFighter || f._modelReqId!==reqId)){
          try{ disposeObject3D(gltf.scene); }catch(e){} return;
        }
      NEW:
        var _sameUrl = false;
        try{ _sameUrl = !!(url && ((f && f.modelUrl === url) ||
          (reqFighter && reqFighter._modelInFlight === url) ||
          (reqFighter && reqFighter._modelUrl === url))); }catch(e){}
        // A finished parse is NEVER discarded when the newer request is for
        // the SAME url on the SAME fighter: the newer request wants exactly
        // this parse. Discard only when a DIFFERENT url superseded it, or
        // the fighter object was replaced.
        if(reqId!=null && (f!==reqFighter || f._modelReqId!==reqId) && !_sameUrl){
          try{ disposeObject3D(gltf.scene); }catch(e){} return;
        }
   2. SPLICE this fragment before </html> (marker <!-- BANNON · PERF_P01 -->).
      It wraps window.loadFighterModel with a MODULE-LEVEL registry keyed on
      side+url, so the dedupe survives Fighter rebuilds. Idempotent, never
      throws, falls through to the original on any doubt.
   TARGET: first bind 62.9 s -> seconds. PROOF: test_performance_fixes.cjs
   (dedupe matrix) + BANNON_LOAD_GATE.stats() / ?boottime on the phone.
   ========================================================================== */
(function(){
'use strict';
var WINDOW_MS = 45000; /* same window as the engine's own guard, L18731 */

var registry = {}; /* key side|url -> { at } — module-level, survives rebuilds */

/* Pure decision logic (headless-testable, no DOM/THREE). */
function keyFor(side, url){ return String(side || '') + '|' + String(url || ''); }
function shouldDedupe(side, url, now){
  if (!url) return false;
  var k = keyFor(side, url), e = registry[k];
  if (!e) return false;
  return (now - e.at) < WINDOW_MS;
}
function record(side, url, now){
  if (!url) return;
  registry[keyFor(side, url)] = { at: now };
  /* a new url for this side supersedes the old one — drop stale keys */
  var prefix = String(side || '') + '|';
  Object.keys(registry).forEach(function(k){
    if (k.indexOf(prefix) === 0 && k !== keyFor(side, url)) delete registry[k];
  });
}
/* Stale-guard decision: may this finished parse bind? */
function staleGuardAllows(reqId, currentReqId, sameUrl, sameFighter){
  if (reqId == null) return true;
  if (sameFighter && currentReqId === reqId) return true;
  if (sameUrl) return true; /* same asset: the newer request wants this parse */
  return false;
}
function status(){
  return { inFlight: Object.keys(registry), windowMs: WINDOW_MS };
}

function install(){
  if (typeof window === 'undefined') return { ok:false, reason:'no window' };
  if (window.BANNON_PERF_FIX_P01 && window.BANNON_PERF_FIX_P01.installed) return { ok:true, already:true };
  try{
    var orig = window.loadFighterModel;
    if (typeof orig !== 'function') return { ok:false, reason:'window.loadFighterModel not found yet — retry after engine load' };
    if (orig.__perfP01) return { ok:true, already:true };
    var wrapped = function(side, url, name){
      var now = Date.now();
      try{
        if (url && shouldDedupe(side, url, now)){
          try{ if (typeof setModelStatus === 'function') setModelStatus(side, 'already loading "' + (name || 'model') + '"…'); }catch(e){}
          return; /* one request per URL per side — the in-flight one finishes */
        }
        record(side, url, now);
      }catch(e){}
      return orig.apply(this, arguments);
    };
    for (var k in orig){ try{ wrapped[k] = orig[k]; }catch(e){} }
    wrapped.__perfP01 = true;
    window.loadFighterModel = wrapped;
    return { ok:true };
  }catch(e){ return { ok:false, reason:String(e && e.message) }; }
}

var API = { version:'1.0.0', installed:false, shouldDedupe:shouldDedupe, record:record,
  staleGuardAllows:staleGuardAllows, status:status, install:install, WINDOW_MS:WINDOW_MS };
try{ var r = install(); API.installed = !!(r && r.ok); API.installResult = r; }catch(e){}
if (typeof window !== 'undefined') window.BANNON_PERF_FIX_P01 = API;
if (typeof module !== 'undefined' && module.exports) module.exports = API;
})();
