/* ============================================================================
   BANNON PERF FIX P0-2 — kill the roster preload (streaming: on-demand only).
   preloadRoster() queues all 105 CHAR_MODEL_DEFAULTS URLs, 1,023.6 MB,
   serial-parsed on the main thread from 3 s after load (lane A §3b).
   ============================================================================
   ANCHORS (verified in ~/workspace/bannon-animations-live/BANNON_v150.animlive.html):
   - preloadRoster()               L68507-68535. Queue build L68511-68516
     (every defs[k].url not already in CACHE); pump L68519-68531 (one at a
     time, 500 ms gaps, menu only); auto-start L68534-68535 (3 s after load).
   - Kill switch already in the code: `if (window.LOAD_GATE_PRELOAD === false)
     return;` (L68508, L68520) — this fragment uses it, it does not invent one.
   - Parse cache (kept): __glbCacheStore / BANNON_LOAD_GATE.warm(url) L68555
     (preloadOne, cache-checked). A cached URL binds in milliseconds.
   - Menu pair (verified, lane A §2 step 5): assets/models/BANNON_rigged.glb
     (4,203,544 B) + assets/models/VIPER.glb (904,208 B) — fetched at boot by
     applyCharModels(); these two are the ONLY preload allowed besides the
     next match's two fighters.

   STREAMING DESIGN (owner rule 2026-11-23): files live on the server; the
   phone pulls only the match's two fighters + the arena + the clips in play;
   everything else streams on demand, never preloaded as a roster.
   2K26 GROUNDING — NOT IN HAND as a 2K26 streaming behavior. No 2K26
   loader/streaming code or chunk manifest is held; bannon-2k26-streaming.md
   (streaming lane's record) LANDED 2026-11-23 08:15 EST. RECONCILIATION
   DONE (staging lane, 2026-11-23; full write-up in
   PERFORMANCE_NOTES.md §1): P0-2 FOLLOWS the design (§3c/§3g — resident
   = the menu pair at most; one prefetched opponent, fetch only, only
   after the player has picked the match; M-1 resolved the resident set
   as the PAIR). If the streaming record ever contradicts this patch, the
   streaming record wins and this patch is revised.
   Closest verified code we DO hold:
   (a) the extracted 2K26 clip store is per-move individual files
       (clips-manifest.json, 97 clips) — on-demand per-move fetch matches the
       file layout we hold; (b) Bannon's own __glbCache + BANNON_LOAD_GATE.warm
       — parse-once, bind-from-cache, on-pick only; (c) 2K19/VPW2/Tekken
       holdings say nothing about streaming — not cited for it.
   This patch follows the STATED on-demand principle and says so; it does
   not invent a 2K26 streaming behavior.

   APPLY (merge job, before the engine rebuild):
   1. TEXT EDIT — preloadRoster queue build (OLD/NEW below; splice applies):
      OLD:
        var seen = {}, queue = [];
        var defs = (typeof CHAR_MODEL_DEFAULTS !== 'undefined') ? CHAR_MODEL_DEFAULTS : {};
        for (var k in defs){
          var u = defs[k] && defs[k].url;
          if (u && !seen[u] && !CACHE[u]){ seen[u] = true; queue.push(u); }
        }
      NEW:
        // PERF P0-2 (streaming): NEVER queue the roster. At most the menu
        // pair + the two fighters of the next match, from the allowlist the
        // PERF_P02 fragment maintains (window.BANNON_STREAM_ALLOWLIST).
        // Everything else loads on pick only, through the parse cache.
        var seen = {}, queue = [];
        var allow = (typeof window !== 'undefined' && window.BANNON_STREAM_ALLOWLIST) || [];
        allow.forEach(function(u){ if (u && !seen[u] && !CACHE[u]){ seen[u] = true; queue.push(u); } });
   2. SPLICE this fragment before </html> (marker <!-- BANNON · PERF_P02 -->).
      It sets window.LOAD_GATE_PRELOAD = false (the engine's own kill
      switch), maintains the allowlist (menu pair + next-match pair, max 4),
      warms the next match's two fighters when MATCH_SETUP changes, and
      exposes window.BANNON_STREAM.warm(url) for on-pick loads.
   TARGET: 1,023.6 MB background parse -> 0 before a pick; 0 roster GLBs
   fetched in 60 s on the menu. PROOF: test_performance_fixes.cjs
   (allowlist/queue matrix) + network log on the menu + LOAD_GATE.stats().
   ========================================================================== */
(function(){
'use strict';
var MENU_PAIR = ['assets/models/BANNON_rigged.glb', 'assets/models/VIPER.glb'];
var MAX_PRELOAD = 4; /* menu pair (2) + next-match pair (2) — never more */

/* Pure decision logic (headless-testable, no DOM). */
function queueFor(menuPair, matchPair){
  var seen = {}, out = [];
  (menuPair || []).concat(matchPair || []).forEach(function(u){
    if (u && !seen[u]){ seen[u] = true; out.push(u); }
  });
  return out.slice(0, MAX_PRELOAD);
}
function isAllowed(url, allowlist){
  return (allowlist || []).indexOf(url) >= 0;
}
function rosterQueuedBeforePick(queue){
  /* the gate: how many non-allowlisted roster GLBs are queued before a pick */
  return (queue || []).filter(function(u){ return MENU_PAIR.indexOf(u) < 0; }).length;
}

var allowlist = MENU_PAIR.slice();
var matchPair = [];
var watcher = null;

function refreshAllowlist(){
  allowlist = queueFor(MENU_PAIR, matchPair);
  try{ window.BANNON_STREAM_ALLOWLIST = allowlist.slice(); }catch(e){}
  return allowlist.slice();
}
function resolveMatchPair(){
  /* Read the next match's two fighters from MATCH_SETUP when present.
     charModelFor / CHAR_MODEL_DEFAULTS are engine top-level names; guarded —
     if they are not reachable, the allowlist stays the menu pair only. */
  var pair = [];
  try{
    var setup = (typeof window !== 'undefined') ? window.MATCH_SETUP : null;
    var names = [];
    if (setup){ if (setup.p1Name) names.push(setup.p1Name); if (setup.p2Name) names.push(setup.p2Name); }
    names.forEach(function(nm){
      var url = null;
      try{ if (typeof charModelFor === 'function'){ var cm = charModelFor(String(nm).toUpperCase()); if (cm && cm.url) url = cm.url; } }catch(e){}
      try{ if (!url && typeof CHAR_MODEL_DEFAULTS !== 'undefined'){ var d = CHAR_MODEL_DEFAULTS[String(nm).toUpperCase()]; if (d && d.url) url = d.url; } }catch(e){}
      if (url) pair.push(url);
    });
  }catch(e){}
  return pair;
}
function warm(url){
  try{
    if (typeof window !== 'undefined' && window.BANNON_LOAD_GATE && typeof window.BANNON_LOAD_GATE.warm === 'function'){
      window.BANNON_LOAD_GATE.warm(url); return { ok:true, via:'LOAD_GATE.warm', url:url };
    }
  }catch(e){}
  return { ok:false, reason:'BANNON_LOAD_GATE.warm not available' };
}
function warmMatch(){
  matchPair = resolveMatchPair();
  refreshAllowlist();
  var out = [];
  matchPair.forEach(function(u){ out.push(warm(u)); });
  return { ok:true, matchPair: matchPair.slice(), warmed: out };
}
function status(){
  var stats = null;
  try{ if (window.BANNON_LOAD_GATE) stats = window.BANNON_LOAD_GATE.stats(); }catch(e){}
  return { preloadKilled: (typeof window !== 'undefined' ? window.LOAD_GATE_PRELOAD === false : false),
    allowlist: allowlist.slice(), matchPair: matchPair.slice(), maxPreload: MAX_PRELOAD, gate: stats };
}

function install(){
  if (typeof window === 'undefined') return { ok:false, reason:'no window' };
  if (window.BANNON_PERF_FIX_P02 && window.BANNON_PERF_FIX_P02.installed) return { ok:true, already:true };
  try{
    window.LOAD_GATE_PRELOAD = false; /* the engine's own kill switch, L68508 */
    refreshAllowlist();
    /* Warm the next match's pair when the selection changes. Same poller
       shape the engine itself uses (tryArm, 250-300 ms); 1000 ms here —
       selection changes are human-speed, not frame-speed. */
    if (!watcher){
      var lastKey = '';
      watcher = setInterval(function(){
        try{
          var setup = window.MATCH_SETUP || null;
          var key = setup ? String(setup.p1Name || '') + '|' + String(setup.p2Name || '') + '|' + String(setup.p1Alt || '') + '|' + String(setup.p2Alt || '') : '';
          if (key && key !== lastKey){ lastKey = key; warmMatch(); }
        }catch(e){}
      }, 1000);
    }
    return { ok:true };
  }catch(e){ return { ok:false, reason:String(e && e.message) }; }
}

var API = { version:'1.0.0', installed:false, MENU_PAIR:MENU_PAIR, MAX_PRELOAD:MAX_PRELOAD,
  queueFor:queueFor, isAllowed:isAllowed, rosterQueuedBeforePick:rosterQueuedBeforePick,
  warm:warm, warmMatch:warmMatch, status:status, install:install };
try{ var r = install(); API.installed = !!(r && r.ok); API.installResult = r; }catch(e){}
if (typeof window !== 'undefined'){ window.BANNON_PERF_FIX_P02 = API; window.BANNON_STREAM = { warm:warm, warmMatch:warmMatch, status:status }; }
if (typeof module !== 'undefined' && module.exports) module.exports = API;
})();
