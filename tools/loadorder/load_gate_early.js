// ============================================================================================
// BANNON_LOAD_GATE, EARLY HALF — the parse cache (defined HERE, not in the end brick).
//
// init() runs MID-FILE and requests the menu pair's GLBs at boot. The end brick evaluates AFTER
// the whole file parses — by which time the pair has already bound. If the cache helpers only
// existed in the end brick, the boot parses would never be banked and the select screen would
// re-parse them cold (measured 2026-11-20: menu pair bound, cache empty, requests 0). So the
// store + put/clone + timing log live HERE, right after the vendor scripts, before any game code
// can load a model. The end brick (BANNON_LOAD_GATE) reuses these same globals.
//
// Banks a PRISTINE SkeletonUtils.clone of each parsed GLB scene (before _bindFighterGltf mutates
// it: re-parenting, auto-rig bones, recentering). Clones share geometries/materials with the
// original, so the memory cost is Object3D nodes + skeletons only — not buffers.
// disposeObject3D frees GPU buffers of shared geometries on fighter teardown; three.js re-uploads
// them on next render, so a disposed cache entry costs an upload, never a re-parse.
// Without THREE.SkeletonUtils the cache stays OFF and loads behave exactly as before (a plain
// Object3D.clone would share ONE skeleton between two live fighters — their poses would fight).
// ============================================================================================
window.__MODEL_TIMING = window.__MODEL_TIMING || { requests: [], binds: [], cacheHits: 0,
  cachePuts: 0, preloadDone: 0, preloadQueued: 0, preloadSkipped: 0 };
window.__glbCacheStore = window.__glbCacheStore || {};
window.__glbCacheCan = window.__glbCacheCan || function(){
  return (typeof THREE !== 'undefined' && THREE.SkeletonUtils &&
          typeof THREE.SkeletonUtils.clone === 'function');
};
window.__glbCachePut = window.__glbCachePut || function(url, gltf){
  if (!url || !gltf || gltf.__fromCache || !window.__glbCacheCan()) return false;
  var C = window.__glbCacheStore;
  if (C[url]) return true;
  try{
    C[url] = { scene: THREE.SkeletonUtils.clone(gltf.scene),
               at: (typeof performance !== 'undefined' ? performance.now() : Date.now()) };
    window.__MODEL_TIMING.cachePuts++;
    var keys = Object.keys(C);
    if (keys.length > 64){ delete C[keys[0]]; }   // oldest out (insertion-ordered)
    return true;
  }catch(e){ try{ delete C[url]; }catch(_){} return false; }
};
window.__glbCacheClone = window.__glbCacheClone || function(url){
  var ent = url && window.__glbCacheStore[url];
  if (!ent || !window.__glbCacheCan()) return null;
  try{ window.__MODEL_TIMING.cacheHits++; return THREE.SkeletonUtils.clone(ent.scene); }
  catch(e){ return null; }
};
