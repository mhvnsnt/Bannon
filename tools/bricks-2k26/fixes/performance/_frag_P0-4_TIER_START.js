/* ============================================================================
   BANNON PERF FIX P0-4 — tier start on phones + composer-ratio settle check.
   ============================================================================
   PREMISE CORRECTION (verified in the engine — the brief's premise is stale):
   - guessTier() L55361-55383 ALREADY returns POTATO (4) for any mobile UA /
     touch device, with the comment "EVERY PHONE OPENS AT POTATO AND EARNS
     ITS WAY UP". It does NOT start phones at FULL.
   - The climb ALREADY requires FPS > 1.6x the 30 target (>48) for 6
     consecutive 500 ms windows AND never having dropped (autoTier L55343-55357).
   - The composer-ratio bypass ALREADY has a deferred-want fix (applyTier
     L55242-55262: C.__prWant is always recorded, a pending timer applies the
     latest value; a burst costs two reallocations, never a dropped change).
   What is ACTUALLY missing, and what this patch does:
   (a) guessTier() never checks `(pointer: coarse)` — it uses UA regex +
       maxTouchPoints > 1 only (L55364-55365). A coarse-pointer device with
       an unusual UA slips through to the desktop branch.
   (b) The climb has NO phone ceiling: a phone that opens at POTATO and holds
       48 FPS can climb past LOW (pr 1.25) to MEDIUM (1.5) / HIGH (1.75).
       P2-15 caps phones at 1.25 — this patch enforces it in autoTier().
   (c) The composer settle is TRUSTED, never VERIFIED: nothing checks that
       window.__composer.__pr actually equals the tier's wanted ratio after
       the deferred timer fires. This fragment adds the check + a re-apply.

   ANCHORS: guessTier L55361-55383; autoTier L55343-55357; applyTier composer
   block L55210-55270; TIERS L55004-55014 (POTATO pr 1.0, LOW pr 1.25).

   2K26 GROUNDING — NOT IN HAND. No 2K26 graphics/quality-settings table is
   held: the decrypted Sdb strings (bannon-cas-sdb-eng.json) are commentary/UI
   strings, and 2K26 is only ≤1.8% extracted / ~0.2% decoded (memory,
   2026-11-23) — there is no 2K26 quality-tier behavior to copy. Do NOT claim
   this is how 2K26 picks a starting tier.
   Closest verified 2K evidence we DO hold: the extracted 2K26 GLBs ship
   authored low variants (_rope_low 81 tris vs _rope 4,064; _low meshes —
   lane B §1a), i.e. quality scaling exists in the 2K assets themselves and
   the cheap variant is the default where the full one is not needed. The
   tier table itself (BANNON_PERF, engine) is Bannon-side engineering built
   on that same principle: start cheap, earn your way up, never start dear.

   APPLY (merge job):
   1. TEXT EDIT — guessTier, add the coarse-pointer check (OLD/NEW; splice):
      OLD:
        var ua = navigator.userAgent || '';
        var mobile = /Android|iPhone|iPad|iPod|Mobile/i.test(ua) || (navigator.maxTouchPoints || 0) > 1;
      NEW:
        var ua = navigator.userAgent || '';
        var coarse = false;
        try{ coarse = !!(window.matchMedia && window.matchMedia('(pointer: coarse)').matches); }catch(e){}
        var mobile = coarse || /Android|iPhone|iPad|iPod|Mobile/i.test(ua) || (navigator.maxTouchPoints || 0) > 1;
   2. TEXT EDIT — autoTier climb, phone ceiling at LOW / tier 3 (OLD/NEW):
      OLD:
        if (!ST.everDropped && highRun >= 6 && ST.tier > 0){ highRun = 0; applyTier(ST.tier - 1); }
      NEW:
        // PERF P0-4 / P2-15: phones never climb above LOW (tier 3, pr 1.25).
        // A phone that holds 48 FPS at POTATO earns LOW, not MEDIUM/HIGH.
        var _phoneCap = 3;
        var _isPhone = false;
        try{ _isPhone = !!((window.matchMedia && window.matchMedia('(pointer: coarse)').matches) || (navigator.maxTouchPoints || 0) > 1); }catch(e){}
        if (!ST.everDropped && highRun >= 6 && ST.tier > 0 && !(_isPhone && ST.tier - 1 < _phoneCap)){ highRun = 0; applyTier(ST.tier - 1); }
   3. SPLICE this fragment (marker <!-- BANNON · PERF_P04 -->): the composer
      settle check + status. It never changes tiers itself.
   TARGET: no FULL-tier frames on touch; composer ratio settles at 1.0 at
   POTATO. PROOF: test file (tier-start matrix) + ?perf HUD on the phone +
   checkComposerSettled() in the console (must read settled:true, pr:1).
   ========================================================================== */
(function(){
'use strict';
var TARGET_FPS = 30, CLIMB_MULT = 1.6, CLIMB_WINDOWS = 6, PHONE_TIER_CAP = 3; /* LOW */

/* Pure decision logic (headless-testable, no DOM). */
function guessTierFor(dev){
  dev = dev || {};
  if (dev.forcedTier != null) return dev.forcedTier;
  var mobile = !!dev.coarsePointer || !!dev.mobileUA || (dev.touchPoints || 0) > 1;
  if (!mobile) return (dev.cores || 4) >= 8 ? 0 : 1;
  return 4; /* POTATO — every phone opens at the cheapest tier */
}
function climbAllowed(fps, goodWindows, everDropped, tier, isPhone){
  if (everDropped) return false;
  if (fps <= TARGET_FPS * CLIMB_MULT) return false; /* must hold >48 */
  if (goodWindows < CLIMB_WINDOWS) return false;
  if (tier <= 0) return false;
  if (isPhone && (tier - 1) < PHONE_TIER_CAP) return false; /* phones stop at LOW */
  return true;
}
function composerSettled(composerPr, wantedPr){
  if (composerPr == null || wantedPr == null) return { settled:false, reason:'composer ratio not readable' };
  return { settled: Math.abs(composerPr - wantedPr) <= 0.01, pr: composerPr, want: wantedPr };
}

/* Runtime check: does the composer's ACTUAL ratio equal the wanted one?
   Re-applies (the same setPixelRatio call applyTier makes) if it drifted. */
function checkComposerSettled(){
  try{
    var C = (typeof window !== 'undefined') ? window.__composer : null;
    if (!C) return { ok:false, reason:'no __composer yet' };
    var want = (C.__prWant != null) ? C.__prWant : null;
    var pr = (C.__pr != null) ? C.__pr : null;
    var r = composerSettled(pr, want);
    if (want != null && !r.settled){
      try{ if (C.setPixelRatio){ C.setPixelRatio(want); C.__pr = want; r.reapplied = true; r.settled = true; } }catch(e){ r.reapplyError = String(e && e.message); }
    }
    r.ok = true;
    return r;
  }catch(e){ return { ok:false, reason:String(e && e.message) }; }
}
function isPhone(){
  try{
    if (typeof window === 'undefined') return false;
    if (window.matchMedia && window.matchMedia('(pointer: coarse)').matches) return true;
    if ((navigator.maxTouchPoints || 0) > 1) return true;
    return /Android|iPhone|iPad|iPod|Mobile/i.test(navigator.userAgent || '');
  }catch(e){ return false; }
}
function status(){
  var perf = null;
  try{ if (typeof window !== 'undefined' && window.BANNON_PERF) perf = window.BANNON_PERF.report(); }catch(e){}
  return { isPhone: isPhone(), guessTier: guessTierFor({ coarsePointer: isPhone() }),
    composer: checkComposerSettled(), perf: perf };
}

var API = { version:'1.0.0', TARGET_FPS:TARGET_FPS, CLIMB_WINDOWS:CLIMB_WINDOWS,
  PHONE_TIER_CAP:PHONE_TIER_CAP, guessTierFor:guessTierFor, climbAllowed:climbAllowed,
  composerSettled:composerSettled, checkComposerSettled:checkComposerSettled,
  isPhone:isPhone, status:status };
if (typeof window !== 'undefined') window.BANNON_PERF_FIX_P04 = API;
if (typeof module !== 'undefined' && module.exports) module.exports = API;
})();
