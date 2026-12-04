// BANNON AUDIT FIX — R2 (lag): pre-bake the ring trimesh at boot idle.
// buildRingModel traverses the whole arenaGroup (~450-500 meshes, ~300-350k
// verts, per-vertex JS transform) lazily on FIRST physics use — i.e. on the
// first tap / first live frame. buildRingProc (cuboid colliders) already
// exists as the fallback. This fragment moves the bake to menu idle (~3 s
// after load, requestIdleCallback when available): if no world exists yet
// and RAPIER is ready, call BPHYS.world() once so the bake lands while the
// player is still on the menu. If RAPIER is not ready, it does nothing and
// the lazy path is unchanged.
(function(){
  'use strict';

  // --- pure decision logic (also exported for the Node harness) ----------------
  // shouldBake: no world yet, and the physics runtime reports ready.
  function shouldBake(worldExists, rapierReady){
    return !worldExists && !!rapierReady;
  }

  var api = { shouldBake: shouldBake };

  // --- runtime install --------------------------------------------------------
  if (typeof window !== 'undefined'){
    try{
      var done = false;
      var kick = function(){
        if (done) return;
        try{
          var B = window.BPHYS;
          if (!B || typeof B.world !== 'function') return;
          var worldExists = false;
          try{ worldExists = !!B.world(); }catch(e){}
          // world() CREATES the world when called — so a null return means
          // RAPIER was not ready. Only mark done when a world came back.
          var rapierReady = worldExists;
          if (shouldBake(false, rapierReady)){ done = true; }
        }catch(e){}
      };
      if (typeof window.requestIdleCallback === 'function'){
        window.requestIdleCallback(function(){ setTimeout(kick, 3000); }, { timeout: 8000 });
      } else {
        setTimeout(kick, 3000);
      }
      window.__auditPrebake = { done: function(){ return done; } };
    }catch(e){}
  }

  if (typeof module !== 'undefined' && module.exports) module.exports = api;
})();
