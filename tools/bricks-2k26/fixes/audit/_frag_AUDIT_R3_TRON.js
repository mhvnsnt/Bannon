// BANNON AUDIT FIX — R3 (lag): throttle the titantron to 10 Hz.
// BANNON_TRON.draw(t) runs EVERY rendered frame: drawImage/fillRect +
// createRadialGradient + scanlines + tex.needsUpdate = a 524,288 B texture
// upload per frame. The tron is a backdrop — 10 Hz is plenty. This fragment
// wraps draw: skips the redraw AND the upload when <100 ms since the last
// draw. The entrance banner fillText rides the same 10 Hz — acceptable for
// a backdrop banner.
(function(){
  'use strict';

  var MIN_GAP_MS = 100;

  // --- pure decision logic (also exported for the Node harness) ----------------
  function shouldDraw(nowMs, lastMs){
    return (nowMs - lastMs) >= MIN_GAP_MS;
  }

  var api = { shouldDraw: shouldDraw, MIN_GAP_MS: MIN_GAP_MS };

  // --- runtime install --------------------------------------------------------
  if (typeof window !== 'undefined'){
    try{
      var T = window.BANNON_TRON;
      if (T && typeof T.draw === 'function' && !T.draw.__auditR3){
        var orig = T.draw;
        var last = 0;
        var w = function(t){
          var now = (typeof performance !== 'undefined' && performance.now) ? performance.now() : Date.now();
          if (!shouldDraw(now, last)) return;
          last = now;
          return orig.apply(this, arguments);
        };
        w.__auditR3 = true;
        T.draw = w;
      }
    }catch(e){}
  }

  if (typeof module !== 'undefined' && module.exports) module.exports = api;
})();
