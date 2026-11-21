// === BANNON_PLAYABILITY (late half) — START ===
// BANNON PLAYABILITY, LATE HALF — the only piece that MUST live at the end of
// the file: the Fighter.update throw guard, which has to sit OUTSIDE every
// other wrapper (229 Fighter.prototype.update occurrences) to see their throws.
// Everything else lives in the EARLY half (after the vendor scripts) because
// the file takes ~1100s to finish executing under phone conditions — an
// end-brick-only design never installs in time (proven by the 2026-11-20
// verification run: gateOpens 0, brick absent until t=1101s).
//
// THE FIVE PHONE BUGS (Mars, 2026-11-20, on the live build):
//   1. procedural Three.js models STILL first — boot hid at document-complete,
//      not when models bound; base branch never requested the menu pair's GLBs.
//   2. crowd takes FOREVER (KayKit 0/32 at 160s) — 31 GLB parses queued AHEAD
//      of the fighters, wait-for-all before placing anyone.
//   3. screen FLASHES black — every >1200ms parse frame fired a PERF tier drop
//      that reallocated all 5 bloom mips (black frame per parse); undebounced
//      resize reallocs on every URL-bar move; no context-loss handler.
//   4. wrestlers INVISIBLE at match start — startFight had NO gate; the stall
//      watchdog waited FOREVER with no retry/timeout/fallback.
//   5. game FROZES on fight input — main-thread blocks of 60-120s (parses) +
//      the swallowed-exception shape (28 update wrappers, many try/catch).
// MEASURED (phone 412x915, Slow 4G, CPU 2x): boot->menu 98-163s; PLAY->select
// 246-529s; load->live match 10+ min; 12 rAF frames in 160s; 0 black frames in
// 861s of harness video (bug 3 is a real-phone phenomenon — fixed at the
// mechanism level, needs Mars's phone to confirm).
// FIX: match-start gate + real loading screen (early half); fighters-first
// preload + boot wait (early half); progressive/deferred KayKit crowd
// (assets/js/bannon_kaykit.js); debounced reallocs + tier-drop suppression +
// context recovery (early half); throw guard (this half).
// ============================================================================================
(function(){
  'use strict';
  // Fallback: if the early half's poller capped out before startFight appeared
  // (should not happen — 400 attempts — but free to cover), install the gate now.
  try{
    var P = window.BANNON_PLAYABILITY;
    if (P && typeof P._installGate === 'function' && !P.stats().gateInstalled){
      P._installGate();
    }
  }catch(e){}
  if (!window.BANNON_PLAYABILITY){
    try{ console.warn('[BANNON_PLAYABILITY] late half loaded WITHOUT the early half — the gate is missing; inject both halves'); }catch(e){}
  }

  // ── FREEZE DIAGNOSTICS: record swallowed throws in Fighter.update ─────────────────
  // combat_freeze.cjs proved the shape: ~28 monkey-patch wrappers, many with
  // try{}catch(e){}, so a throw per frame stops the sim while the clock runs and
  // the console stays clean. This guard sits OUTSIDE every wrapper (installed
  // last), records the throw (deduped, capped), and re-throws — behaviour
  // unchanged, silence ended.
  try{
    var F = (typeof Fighter !== 'undefined') ? Fighter : null;
    if (F && F.prototype && typeof F.prototype.update === 'function' && !F.prototype.update.__playability){
      var _origUpdate = F.prototype.update;
      var throws = (window.BANNON_PLAYABILITY && window.BANNON_PLAYABILITY._throws) || [];
      var updWrapped = function(){
        try{ return _origUpdate.apply(this, arguments); }
        catch(e){
          try{
            var msg = String((e && e.message) || e).slice(0, 200);
            var hit = null;
            for (var i = 0; i < throws.length; i++) if (throws[i].key === msg){ hit = throws[i]; break; }
            if (hit) hit.n++;
            else if (throws.length < 20) throws.push({ key: msg, n: 1,
              stack: String((e && e.stack) || '').split('\n').slice(1, 4).join(' | ').slice(0, 300) });
            try{ console.error('[BANNON_PLAYABILITY] Fighter.update threw (recorded, re-thrown): ' + msg); }catch(_){}
          }catch(_){}
          throw e;
        }
      };
      updWrapped.__playability = true;
      for (var k in _origUpdate){ try{ updWrapped[k] = _origUpdate[k]; }catch(e){} }
      F.prototype.update = updWrapped;
    }
  }catch(e){}

  try{
    var P2 = window.BANNON_PLAYABILITY;
    if (P2) P2.half = 'early+late';
  }catch(e){}
  try{ console.log('%c[BANNON_PLAYABILITY] late half live — Fighter.update throw guard installed (outermost)', 'color:#7CFC00'); }catch(e){}
})();
// === BANNON_PLAYABILITY (late half) — END ===
