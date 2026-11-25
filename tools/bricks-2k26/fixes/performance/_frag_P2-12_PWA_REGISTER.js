/* ============================================================================
   BANNON PERF FIX P2-12 — real PWA: service-worker registration + real manifest.
   Today: sw.js 404, service-worker.js 404, zero occurrences of
   `serviceWorker` in the live file, and the <link rel="manifest"> points at
   a 370,136 B deploy inventory (3,861 files, 4.48 GB) with no name /
   short_name / start_url / display / icons (lane C §4).
   ============================================================================
   ANCHORS: <link rel="manifest" href="manifest.json"> (live file L250, per
   lane C); icons return 200 on the host: assets/icons/icon-192.png,
   icon-512.png, apple-touch-icon.png (lane C §4 — sizes for 192/512 are
   from the filenames; apple-touch-icon is listed at 180x180, the standard
   Apple touch size — VERIFY on the VM, see NOTES P2-12).
   New files (this folder, connector-pushable text): sw.js (same folder in
   the repo: bannon/sw.js) + bannon.webmanifest (bannon/bannon.webmanifest).
   The deploy-inventory manifest.json is NOT overwritten — tooling reads
   engine_sha256 / files from it.

   2K26 GROUNDING — NOT APPLICABLE. A service worker / Web App Manifest is
   a web-platform behavior; 2K26 is a console/PC game and has no PWA. Do
   NOT dress this up as "how 2K does it". The streaming principle it serves
   (files live on the server, the phone pulls only what the match needs and
   keeps it cached) is the owner's stated streaming rule; the mechanism is
   standard web (Cache Storage, cache-first for immutable assets).
   Closest verified code we DO hold: Bannon's own __glbCache (in-memory,
   per-session) + the browser HTTP cache warming in BANNON_LOADORDER —
   this extends the same "parse once, reuse" idea across visits.

   APPLY (merge job):
   1. Push sw.js + bannon.webmanifest as new text files (connector-pushable).
   2. TEXT EDIT — manifest link (OLD/NEW; splice applies + asserts x1):
      OLD: <link rel="manifest" href="manifest.json">
      NEW: <link rel="manifest" href="bannon.webmanifest">
   3. SPLICE this fragment (marker <!-- BANNON · PERF_P212 -->): registers
      sw.js on load (guarded: https or localhost only; file: / APK skip —
      BANNON_OTA already owns the APK path and is gated the same way).
   TARGET: repeat visits skip re-download + re-parse of the shell; "Add to
   Home Screen" install prompt on Android; offline shell loads.
   PROOF: test file (manifest parses, sw precache list) + repeat-visit load
   time before/after + install prompt on Android + offline shell load.
   ========================================================================== */
(function(){
'use strict';
function canRegister(){
  try{
    if (typeof window === 'undefined' || !('serviceWorker' in navigator)) return false;
    var proto = (typeof location !== 'undefined') ? location.protocol : '';
    if (proto !== 'https:' && proto !== 'http:' ) return false;
    if (typeof window.BannonNative !== 'undefined' && window.BannonNative) return false; /* APK: OTA owns it */
    return true;
  }catch(e){ return false; }
}
function register(){
  if (!canRegister()) return Promise.resolve({ ok:false, reason:'service worker not available here (needs https/localhost, web build)' });
  return navigator.serviceWorker.register('sw.js').then(function(reg){
    try{ console.log('%c[BANNON PWA] service worker registered: ' + (reg.scope || ''), 'color:#7CFC00'); }catch(e){}
    return { ok:true, scope: reg.scope || null };
  }).catch(function(e){
    return { ok:false, reason:'registration failed: ' + (e && e.message) };
  });
}
function status(){
  var sw = null;
  try{ if (typeof navigator !== 'undefined' && navigator.serviceWorker && navigator.serviceWorker.controller) sw = { state: navigator.serviceWorker.controller.state }; }catch(e){}
  var manifestLink = null;
  try{ var l = document.querySelector('link[rel="manifest"]'); manifestLink = l ? l.getAttribute('href') : null; }catch(e){}
  return { canRegister: canRegister(), controller: sw, manifestLink: manifestLink };
}
var API = { version:'1.0.0', canRegister:canRegister, register:register, status:status };
try{
  if (typeof window !== 'undefined'){
    window.BANNON_PERF_FIX_P212 = API;
    if (document.readyState === 'complete') register();
    else window.addEventListener('load', function(){ register(); });
  }
}catch(e){}
if (typeof module !== 'undefined' && module.exports) module.exports = API;
})();
