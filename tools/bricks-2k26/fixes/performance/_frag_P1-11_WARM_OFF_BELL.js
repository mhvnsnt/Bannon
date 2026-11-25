/* ============================================================================
   BANNON PERF FIX P1-11 — compile + clip warm off the bell; defer eager JSONs.
   Measured: 240 fetches in the first 30 s of play; 71.1 MB clip corpus;
   renderer.compile() at the bell + watchers at 300/900/2000/4000 ms
   (lane A §3a/§6, BANNON_PREWARM's own measurement).
   ============================================================================
   PREMISE CORRECTION (verified in the engine):
   - BANNON_WARM (L59226-59392) ALREADY scopes to the match: combatTargets()
     + rosterTargets() (the two fighters' equipped slot clips), and its arm()
     ALREADY kicks warm() BEFORE the original startFight runs (L59365) with
     a second pass 400 ms later (L59369) — inside the entrance window, not
     mid-match. What is still wrong: combatTargets() sweeps the GLOBAL combat
     map (BANNON_COMBAT_MOCAP.distinct() L59280-59282 + __combatMapRaw.map
     L59286-59292 — every capture any move could ever reach), which is what
     turns a per-match warm into a corpus warm. This patch cuts the two
     global sweeps and keeps the match-scoped pools (zone/walkout/taunts)
     + the two fighters' roster clips. The lazy per-move fallback
     (loadClipFor guard, L59240-59242) is kept — a clip fetched at the
     moment it is needed is the old bug; the warm covers the match, the
     lazy fetch covers the long tail.
   - BANNON_PREWARM (L59637-59770) already moved compile off mid-play, but
     its arm() still compiles AT THE BELL (prewarm('at the bell') L59743)
     plus 4 timed watchers (300/900/2000/4000 ms, L59744-59746) that recompile
     DURING the opening exchange. This patch moves the compile into the
     entrance (400 ms, aligned with BANNON_ENTRANCE.play at L17377) and
     replaces the 4 timed watchers with ONE settle compile when the mesh
     count stabilises after the fighters land.
   - roster_movesets.json (2,075,928 B) is fetched EAGERLY at script
     evaluation: load() called at L55501, fetch at L55492. It is only needed
     by the moveset editor / move browser (slot()/defaults(), L55503-55515).
     This patch defers it to first use.

   ANCHORS: BANNON_WARM L59226-59392 (warm L59319-59348, arm L59359-59377);
   BANNON_PREWARM L59637-59770 (prewarm L59676-59711, arm L59734-59755);
   BANNON_ROSTER_MOVESETS load L55489-55501, slot L55509-55515;
   startFight L17304 (entrance at L17377, 400 ms).
   NOT AUTHORED HERE (anchors cited, call-site context not verified in this
   pass — merge job gates these at their call sites, see NOTES P1-11):
   mdickie_moves.json fetch L42575 (`await fetch('assets/moves/mdickie_moves.json')`)
   and move_variants.json fetch L51924 — both ~0.7 MB combined with the
   move_* tables, both only needed by the moveset editor / move browser.
   Do NOT present them as deferred until the gating edit is verified.

   2K26 GROUNDING — MIXED, stated per piece:
   (a) IN HAND for per-move granularity: the extracted 2K26 clip store is
       individual per-move files (clips-manifest.json, 97 clips, 71.1 MB) —
       warming / fetching per move matches the file layout we hold. The
       streaming principle (only the match's clips, lazy per-move fetch with
       the cache) follows that layout.
   (b) NOT IN HAND for compile timing: no 2K26 engine/loading code is held,
       so there is no 2K26 "compile during the entrance" behavior to copy.
       The entrance-window compile is Bannon-side scheduling (the entrance
       is on screen and a hitch costs nothing — PREWARM's own reasoning,
       L59655-59659). Closest verified code: BANNON_PREWARM itself.
   (c) NOT IN HAND for the JSON deferral: no 2K26 data-loading behavior
       held. Closest verified: moveset_schema.json (148,261 B) is ALREADY
       lazy in this engine (fetched at moveset-screen open, lane A §3b) —
       this patch extends the engine's own lazy pattern to the two tables.

   APPLY (merge job):
   1. TEXT EDIT — WARM combatTargets: drop the two global sweeps (OLD/NEW):
      OLD:
            try{
              var M = window.BANNON_COMBAT_MOCAP;
              var list = (M && M.distinct && M.distinct()) || null;
              if(list) list.forEach(function(c){ if(c) out[c] = 1; });
            }catch(e){}
            // the module does not expose its list in every build, so read the manifest too
            try{
              if(window.__combatMapRaw && window.__combatMapRaw.map){
                for(var mv in window.__combatMapRaw.map){
                  var v = window.__combatMapRaw.map[mv];
                  var c = (typeof v === 'string') ? v : (v && v.clip);
                  if(c) out[c] = 1;
                }
              }
            }catch(e){}
      NEW:
            // PERF P1-11: the two global sweeps above warmed EVERY capture the
            // combat map can reach — the corpus, not the match. Cut. The
            // match-scoped pools (zone/walkout/taunts, above) + rosterTargets
            // (the two fighters' own slot clips) are the warm set. Anything
            // else arrives via the lazy per-move fetch with the cache.
            try{ // global combat-map sweep removed — see above
            }catch(e){}
   2. TEXT EDIT — PREWARM arm: compile in the entrance, one settle compile
      (OLD/NEW):
      OLD:
              try{ prewarm('at the bell'); }catch(e){}
              [300, 900, 2000, 4000].forEach(function(d){
                setTimeout(function(){ try{ watch(); }catch(e){} }, d);
              });
      NEW:
              // PERF P1-11: NO compile at the bell. The entrance is on screen
              // (BANNON_ENTRANCE.play fires at 400 ms in startFight) and a
              // hitch there costs nothing; at the bell it costs the opening
              // exchange. One compile in the entrance, then ONE settle compile
              // when the mesh count stops moving (fighters landed) — not four
              // timed recompiles during play.
              setTimeout(function(){ try{ prewarm('entrance'); }catch(e){} }, 400);
              setTimeout(function(){ try{ watch(); }catch(e){} }, 4000);
   3. TEXT EDIT — roster_movesets defer (OLD/NEW):
      OLD:
          load();
      NEW:
          // PERF P1-11: NOT fetched at script evaluation. First use (slot /
          // defaults / editor open) triggers ensureLoaded() below. The
          // moveset editor is the only consumer; a match never needs it.
          // load() is unchanged — only its trigger moved.
      AND in slot() (L55509), first line: add `ensureLoaded();` — splice
      applies this as a second edit on the same brick:
      OLD:
          function slot(name, slotId){
            var p = player(name);
      NEW:
          var _loadStarted = false;
          function ensureLoaded(){ if (_loadStarted) return; _loadStarted = true; try{ load(); }catch(e){} }
          function slot(name, slotId){
            ensureLoaded();
            var p = player(name);
      (defaults() at L55506 reads DB the same way; slot() covers every
      consumer path the brick exposes — pick() calls slot(), defaultsFor is
      exposed for the editor, which calls slot() first. If the merge job
      finds a direct defaultsFor() consumer, add ensureLoaded() there too.)
   4. SPLICE this fragment (marker <!-- BANNON · PERF_P111 -->): scope +
      budget checks + status via BANNON_WARM.stats() / PREWARM.stats().
   TARGET: 240 fetches in first 30 s -> <40; bell-to-first-input down.
   PROOF: test file (warm-scope + budget matrix) + fetch count in first
   30 s of play before/after + BANNON_WARM.stats().
   ========================================================================== */
(function(){
'use strict';
var FETCH_BUDGET_30S = 40;
var DEFER_TABLES = ['roster_movesets.json', 'mdickie_moves.json', 'move_variants.json'];

/* Pure decision logic (headless-testable). */
function warmScope(rosterClips, zoneClips, walkoutClips, tauntClips, globalCombatClips){
  /* The warm set is ONLY the match-scoped pools. Global combat-map clips
     are excluded by construction — they arrive via lazy per-move fetch. */
  var out = {};
  (rosterClips || []).concat(zoneClips || [], walkoutClips || [], tauntClips || []).forEach(function(c){ if (c) out[c] = 1; });
  return { warm: Object.keys(out), excludedGlobal: (globalCombatClips || []).filter(function(c){ return !out[c]; }) };
}
function fetchBudgetOk(fetches30s){ return fetches30s < FETCH_BUDGET_30S; }
function shouldDeferTable(name){
  return DEFER_TABLES.some(function(t){ return String(name || '').indexOf(t) >= 0; });
}
function status(){
  var out = { warm:null, prewarm:null, rosterLoaded:null };
  try{ if (typeof window !== 'undefined' && window.BANNON_WARM) out.warm = window.BANNON_WARM.stats(); }catch(e){}
  try{ if (typeof window !== 'undefined' && window.BANNON_PREWARM) out.prewarm = window.BANNON_PREWARM.stats(); }catch(e){}
  try{ if (typeof window !== 'undefined' && window.BANNON_ROSTER_MOVESETS) out.rosterLoaded = window.BANNON_ROSTER_MOVESETS.loaded(); }catch(e){}
  return out;
}
var API = { version:'1.0.0', FETCH_BUDGET_30S:FETCH_BUDGET_30S, DEFER_TABLES:DEFER_TABLES,
  warmScope:warmScope, fetchBudgetOk:fetchBudgetOk, shouldDeferTable:shouldDeferTable, status:status };
if (typeof window !== 'undefined') window.BANNON_PERF_FIX_P111 = API;
if (typeof module !== 'undefined' && module.exports) module.exports = API;
})();
