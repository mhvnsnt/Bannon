// BANNON AUDIT FIX — R4 (lag): BBODY dirty check.
// BBODY.update(f) re-morphs ~8,638 verts from scratch every substep
// (~25,900 allocations, full normal recompute, ~202 KB upload per fighter
// per substep). sync() already returns early when a GLB is bound/requested,
// so this only runs for procedural/no-model fighters — but in menus and
// idle states it still re-morphs an unchanged pose every frame. This fragment
// is the skip helper the splice edit gates sync() on: it hashes the pose
// inputs and skips update(f) when nothing changed. Roughness/paint lines stay
// outside the skip (they are cheap and must stay live).
// Hash inputs: state, stateTime bucketed to 0.5 s, x, z, zone, attackPhase
// rounded to 0.01, grappleStage, _tauntT>0, _gripPts presence. The grip
// exception: a grabbed fighter with grip points has a time-varying pulse, so
// it never skips. Idle sway still updates ~2x/s in-match (stateTime bucket);
// menus calling f.update(0) (dt=0, stateTime frozen) skip fully.
(function(){
  'use strict';

  // --- pure decision logic (also exported for the Node harness) ----------------
  function poseHash(f){
    if (!f) return '';
    var parts = [
      f.state || '',
      Math.floor(((typeof f.stateTime === 'number') ? f.stateTime : 0) * 2),
      (typeof f.x === 'number') ? f.x.toFixed(3) : '',
      (typeof f.z === 'number') ? f.z.toFixed(3) : '',
      f.zone || '',
      (typeof f.attackPhase === 'number') ? f.attackPhase.toFixed(2) : '',
      (typeof f.grappleStage === 'number') ? f.grappleStage : '',
      (f._tauntT > 0) ? 'taunt' : '',
      (f._gripPts && f._gripPts.length) ? 'grip' : ''
    ];
    return parts.join('|');
  }
  // shouldSkip: true when the pose hash is unchanged since the last update
  // AND the fighter is not in the grabbed-with-grip-points pulse case.
  function shouldSkip(f, prevHash){
    if (!f) return false;
    if (f._gripPts && f._gripPts.length) return false; // time-varying pulse
    if (f.state === 'grabbed' || f.state === 'grappled') return false;
    var h = poseHash(f);
    return h !== '' && h === prevHash;
  }

  var api = { poseHash: poseHash, shouldSkip: shouldSkip };

  // --- runtime install --------------------------------------------------------
  if (typeof window !== 'undefined'){
    try{
      // __bbodySkipUpdate(f): returns true when sync() should skip update(f).
      // Stores the last hash on the fighter; first call for a fighter never
      // skips (no previous hash to compare against).
      window.__bbodySkipUpdate = function(f){
        try{
          if (!f) return false;
          if (f._gripPts && f._gripPts.length) return false;
          if (f.state === 'grabbed' || f.state === 'grappled') return false;
          var h = poseHash(f);
          if (h === f._auditBbodyHash) return true;
          f._auditBbodyHash = h;
          return false;
        }catch(e){ return false; }
      };
    }catch(e){}
  }

  if (typeof module !== 'undefined' && module.exports) module.exports = api;
})();
