/* ============================================================================
   BANNON PERF FIX P2-15 — camera on phones: keep the broadcast look, cheapest
   settings. Pixel ratio 1.0 on phones (renderer AND composer), shadows OFF
   on phones permanently, bloom OFF on phones permanently, KEEP the
   broadcast-grade pass, far plane 100 -> 40, drop only the two far crowd
   bands on phones if still slow — never near bands or the KayKit front row.
   ============================================================================
   ANCHORS (verified in ~/workspace/bannon-animations-live/BANNON_v150.animlive.html):
   - camera = new THREE.PerspectiveCamera(50, aspect, 0.1, 100) L13561.
     Stage at ~12 m, crowd at ~18 m (lane C §5) — far 40 keeps everything in
     frame with room. Honest note: the far-plane change alone buys little
     (depth precision only); the real win is the culling fix in P1-10.
   - setupBloom L20600-20613: composer pxRatio mobile 1.5 at setup.
     BANNON_PERF owns it after arm (applyTier L55210-55270).
   - TIERS L55004-55014: POTATO pr 1.0 / bloom off / shadows off; LOW pr 1.25.
   - Broadcast grade pass L20621-20653 (one fullscreen shader — KEPT).
   - Phone climb cap: implemented by the P0-4 text edit (autoTier, tier 3
     ceiling). This fragment does NOT duplicate that edit; it enforces and
     reports the phone settings at runtime.

   2K26 GROUNDING — NOT IN HAND for camera/render settings. No 2K26 camera,
   render, or post-processing configuration is held. Do NOT claim 2K26 runs
   pr 1.0 / far 40 / bloom off on any platform.
   Closest verified code we DO hold: (a) the broadcast-grade pass itself is
   ported from the palmier shader suite in the engine (L20621-20624) and is
   the WWE/UFC look the owner asked to protect — one pass, no mips, cheap;
   (b) the engine's own measurement (FULL -> POTATO is 82% fewer
   post-process pixels and 6.7x frame rate — render_cost.cjs, quoted in
   guessTier L55376-55377) is the evidence for pixels-first; (c) the 2K26
   GLB _low variants (lane B §1a) are the asset-side precedent for
   spending render budget only where the camera can see it.
   The far-band crowd drop (if still slow) is Bannon-side and is gated on
   the phone check — it is NOT in this splice (see NOTES P2-15: only the
   two far bands, 70 far + 55 mid, never near/side bands or KayKit 32).

   APPLY (merge job):
   1. TEXT EDIT — camera far (OLD/NEW; splice applies + asserts x1):
      OLD: camera = new THREE.PerspectiveCamera(50, window.innerWidth/window.innerHeight, 0.1, 100);
      NEW: camera = new THREE.PerspectiveCamera(50, window.innerWidth/window.innerHeight, 0.1, 40); // PERF P2-15: far 100 -> 40 (stage 12 m, crowd 18 m still in frame)
   2. TEXT EDIT — setupBloom mobile setup ratio 1.5 -> 1.0 (OLD/NEW):
      OLD: const pxRatio = Math.min(window.devicePixelRatio||1, /Android|iPhone|iPad/i.test(navigator.userAgent)?1.5:2.0);
      NEW: const pxRatio = Math.min(window.devicePixelRatio||1, /Android|iPhone|iPad/i.test(navigator.userAgent)?1.0:2.0); // PERF P2-15: phones start the composer at 1.0; BANNON_PERF owns it after arm
   3. Phone climb cap: see P0-4 text edit 2 (shared — do not apply twice).
   4. SPLICE this fragment (marker <!-- BANNON · PERF_P215 -->): runtime
      report + a narrow enforcer (composer/renderer ratio only — it never
      touches tiers, shadows, or bloom, which the tier system owns).
   TARGET: ?perf HUD — FPS at settled POTATO/LOW; look-check that the
   palette survives (grade + folded ambient keep it). PROOF: test file
   (phone-settings matrix) + ?perf on the owner's phone.
   ========================================================================== */
(function(){
'use strict';
var PHONE = { pr:1.0, maxPr:1.25, shadows:false, bloom:false, far:40, keepGrade:true };

/* Pure decision logic (headless-testable). */
function phoneCameraSettings(){ return { pr:PHONE.pr, maxPr:PHONE.maxPr, shadows:PHONE.shadows, bloom:PHONE.bloom, far:PHONE.far, keepGrade:PHONE.keepGrade }; }
function climbAllowedPhone(fps, goodWindows, everDropped, tier){
  /* Same rule as P0-4 climbAllowed, phone branch: >48 FPS for 6 windows,
     never dropped, and never above LOW (tier 3, pr 1.25). */
  if (everDropped) return false;
  if (fps <= 48) return false;
  if (goodWindows < 6) return false;
  if (tier <= 0) return false;
  if ((tier - 1) < 3) return false;
  return true;
}
function isPhone(){
  try{
    if (typeof window === 'undefined') return false;
    if (window.matchMedia && window.matchMedia('(pointer: coarse)').matches) return true;
    if ((navigator.maxTouchPoints || 0) > 1) return true;
    return /Android|iPhone|iPad|iPod|Mobile/i.test(navigator.userAgent || '');
  }catch(e){ return false; }
}
/* Runtime report + narrow enforcer (ratios only). */
function report(){
  var out = { isPhone: isPhone(), rendererPr:null, composerPr:null, composerWant:null,
    shadowsEnabled:null, bloomEnabled:null, far:null, gradeOn:null };
  try{
    var r = (typeof renderer !== 'undefined') ? renderer : (typeof window !== 'undefined' ? window.renderer : null);
    var c = (typeof camera !== 'undefined') ? camera : (typeof window !== 'undefined' ? window.camera : null);
    var C = (typeof window !== 'undefined') ? window.__composer : null;
    if (r && r.getPixelRatio) out.rendererPr = r.getPixelRatio();
    if (r && r.shadowMap) out.shadowsEnabled = !!r.shadowMap.enabled;
    if (c) out.far = c.far;
    if (C){ out.composerPr = (C.__pr != null) ? C.__pr : null; out.composerWant = (C.__prWant != null) ? C.__prWant : null;
      try{ (C.passes || []).forEach(function(p){ if (p && p.constructor && /BloomPass/.test(p.constructor.name || '')) out.bloomEnabled = !!p.enabled; }); }catch(e){} }
    try{ out.gradeOn = (typeof window !== 'undefined' && window.BROADCAST_GRADE != null) ? !!window.BROADCAST_GRADE : null; }catch(e){}
  }catch(e){ out.error = String(e && e.message); }
  return out;
}
function enforce(){
  /* Phones only, ratios only: if the composer drifted above the phone max
     (1.25) while the tier system says otherwise, pull it back. Never
     touches tiers, shadows, bloom, or the grade pass. */
  if (!isPhone()) return { ok:false, reason:'not a phone' };
  try{
    var C = (typeof window !== 'undefined') ? window.__composer : null;
    if (!C || !C.setPixelRatio) return { ok:false, reason:'no composer' };
    var want = (C.__prWant != null) ? C.__prWant : null;
    var pr = (C.__pr != null) ? C.__pr : null;
    if (want != null && want > PHONE.maxPr) return { ok:false, reason:'wanted ratio above phone max — tier climb cap (P0-4) must be checked, not overridden here' };
    if (pr != null && pr > PHONE.maxPr && want != null){ C.setPixelRatio(want); C.__pr = want; return { ok:true, reapplied:want }; }
    return { ok:true, already:true, pr:pr, want:want };
  }catch(e){ return { ok:false, reason:String(e && e.message) }; }
}
var API = { version:'1.0.0', PHONE:PHONE, phoneCameraSettings:phoneCameraSettings,
  climbAllowedPhone:climbAllowedPhone, isPhone:isPhone, report:report, enforce:enforce };
if (typeof window !== 'undefined') window.BANNON_PERF_FIX_P215 = API;
if (typeof module !== 'undefined' && module.exports) module.exports = API;
})();
