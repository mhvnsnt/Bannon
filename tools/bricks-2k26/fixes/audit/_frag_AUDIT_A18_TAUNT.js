// BANNON AUDIT FIX — A18 (C9): a taunt with no resident clip still shows.
// Today a pure taunt does momentum/poise/announce/crowd and NO pose: the
// BANNON_TAUNTS brick's begin() returns false when the clip is not resident
// (measured: none of the 19 taunt clips resident after a full match) and the
// fighter just stands there. The real clip is still fetched for next time by
// begin() itself — this fragment does NOT fake a clip. It plays a PROCEDURAL
// pose (arms-wide flex) through the engine's own studioApplyClipPose, in the
// engine's own {keys,dur} pose format, on the 11 J11 joints. When the real
// clip IS resident, begin() plays it and this fragment does nothing.
// Order safety: the taunts brick wraps performTaunt first (at engine eval);
// this fragment wraps the already-wrapped performTaunt, so by the time its
// post-check runs, begin() has already had its synchronous chance. The
// 100 ms grace timer covers the reverse order as well.
(function(){
  'use strict';

  // --- procedural pose (one tunable table; angles are J11 joint rotations) -----
  // keys: t in seconds; pose: joint -> [x, y, z]. A flex: arms out and up,
  // chest arched, chin up, then ease back to neutral. This is a procedural
  // stand-in pose, clearly labelled — never presented as a 2K26 clip.
  var PROC_DUR = 0.8;
  var PROC_CLIP = {
    dur: PROC_DUR,
    keys: [
      { t: 0.0, pose: { pelvis: [0,0,0], chest: [0,0,0], head: [0,0,0], shL: [0,0,0], haL: [0,0,0], shR: [0,0,0], haR: [0,0,0], hipL: [0,0,0], ftL: [0,0,0], hipR: [0,0,0], ftR: [0,0,0] } },
      { t: 0.35, pose: { pelvis: [0,0,0], chest: [0.18,0,0], head: [-0.18,0,0], shL: [0,0,-1.15], haL: [0,0,-0.35], shR: [0,0,1.15], haR: [0,0,0.35], hipL: [0,0,0], ftL: [0,0,0], hipR: [0,0,0], ftR: [0,0,0] } },
      { t: 0.8, pose: { pelvis: [0,0,0], chest: [0,0,0], head: [0,0,0], shL: [0,0,0], haL: [0,0,0], shR: [0,0,0], haR: [0,0,0], hipL: [0,0,0], ftL: [0,0,0], hipR: [0,0,0], ftR: [0,0,0] } }
    ]
  };

  // --- pure decision logic (also exported for the Node harness) ----------------
  // shouldFallback: a pure taunt ran (tauntT > 0) and no clip is playing
  // (tauntPlay null) — the procedural pose is the only visible taunt.
  function shouldFallback(tauntT, tauntPlay, procPlay){
    if (procPlay) return false;             // already playing the fallback
    if (tauntPlay) return false;            // real clip is playing
    return (typeof tauntT === 'number' && tauntT > 0);
  }

  var api = {
    shouldFallback: shouldFallback,
    PROC_CLIP: PROC_CLIP,
    PROC_DUR: PROC_DUR
  };

  // --- runtime install --------------------------------------------------------
  if (typeof window !== 'undefined'){
    try{
      // 1. Wrap performTaunt: after the original (and the taunts brick's
      // wrapper) runs, a pure taunt with no _tauntPlay gets a 100 ms grace
      // timer; if no clip has started by then, begin the procedural pose.
      if (typeof window.performTaunt === 'function' && !window.performTaunt.__auditA18){
        var orig = window.performTaunt;
        var w = function(dir){
          var fs = null, p = null;
          try{ fs = (typeof fighters !== 'undefined') ? fighters : []; p = (typeof window.__playerFighter === 'function') ? window.__playerFighter() : (fs[0] || null); }catch(e){}
          var r = orig.apply(this, arguments);
          try{
            if (p && p._tauntT > 0){
              setTimeout(function(){
                try{
                  if (shouldFallback(p._tauntT, p._tauntPlay, p._auditTauntPlay)){
                    p._auditTauntPlay = { t: 0, dur: PROC_DUR, label: 'PROCEDURAL FLEX (no clip resident)' };
                  }
                }catch(e){}
              }, 100);
            }
          }catch(e){}
          return r;
        };
        w.__auditA18 = true;
        window.performTaunt = w;
      }
      // 2. Tick the procedural pose from updateProcedural (same hook point
      // the taunts brick uses), so it advances with the fighter, not a timer.
      if (typeof Fighter === 'function' && Fighter.prototype
          && typeof Fighter.prototype.updateProcedural === 'function'
          && !Fighter.prototype.updateProcedural.__auditA18){
        var o2 = Fighter.prototype.updateProcedural;
        var w2 = function(dt){
          var r = o2.call(this, dt);
          try{
            var play = this._auditTauntPlay;
            if (play && !this.ragdoll){
              play.t += Math.min(dt || 0.016, 0.05);
              var k = Math.min(1, play.t / play.dur);
              try{
                if (typeof window.studioApplyClipPose === 'function'){
                  window.studioApplyClipPose(this, PROC_CLIP, k, 1);
                }
              }catch(e){}
              try{ this._tauntT = Math.max(0, play.dur - play.t); }catch(e){}
              if (k >= 1) this._auditTauntPlay = null;
            }
          }catch(e){}
          return r;
        };
        w2.__auditA18 = true;
        Fighter.prototype.updateProcedural = w2;
      }
    }catch(e){}
  }

  if (typeof module !== 'undefined' && module.exports) module.exports = api;
})();
