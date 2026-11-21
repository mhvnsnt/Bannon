#!/usr/bin/env python3
"""gen_load_gate.py — apply the LOAD ORDER + LOADING SPEED + PROCEDURAL OPT-IN lane
(web-upgrade, 2026-11-19) to BANNON_v150.html AND BANNON_v150.src.html, identically.

Idempotent: every edit checks for its NEW text first ("already applied") and fails
loudly if its OLD anchor is missing or ambiguous (count != 1). Run from the repo root.

  python3 tools/loadorder/gen_load_gate.py [--check]

--check prints what would change without writing. The brick source lives in
tools/loadorder/load_gate_brick.js (end of file) and tools/loadorder/load_gate_early.js
(parse-cache helpers, right after the vendor scripts — they MUST evaluate before init(),
which runs mid-file and requests the boot pair's GLBs); both are node --check'd here
before injection. The vendored clone helper is assets/vendor/SkeletonUtils.js
(three r128, MIT).

Edits (same in both files):
  S1  setProcVisible: a failed load no longer unblocks the procedural body.
  S2  removeFighterModel: failure records _modelFailed but never reveals proc.
  S3  stall watchdog: flags STALLED for the loading indicator, never reveals proc.
  S4  BBODY.sync: a requested-but-unbound GLB hides the smooth skin (_bmesh) too.
  S5  applyModelChoice: Built-in body sets _forceProc (deliberate); a GLB pick clears it.
  S6  init(): the menu pair (BANNON + VIPER) request their GLBs at boot (the preload).
  S7  restoreActiveFightState: resumed fights get character models, not just chosen ones.
  S8  restore() (gore undo): routes through setProcVisible instead of writing segs directly.
  S9  tag spawn: partners/rivals request their GLB (archetype fallback covers generic names).
  S10 attire label: 'Retro (Procedural)' -> 'Procedural (legacy)' (both alts lists).
  S11 parse cache hooks: cache-hit short-circuit in loadFighterModel; cache-put on bind.
  S12 vendor script tag for SkeletonUtils (+ CDN fallbacks, mirroring GLTFLoader).
  S13 append the BANNON_LOAD_GATE brick before </html> + the early cache half
      after the vendor scripts (before the FBXLoader comment).
  S14 stale wording: failure paths, curModelName, gallery Built-in card.
  S15 portraits share the parse cache (render from cache; bank portrait parses).
"""
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent.parent
FILES = ["BANNON_v150.html", "BANNON_v150.src.html"]
BRICK = ROOT / "tools/loadorder/load_gate_brick.js"
EARLY = ROOT / "tools/loadorder/load_gate_early.js"
EARLY_ANCHOR = "<!-- FBXLoader + fflate — VENDORED LOCALLY"

# (name, old, new) — old must occur exactly once per file, new must be absent
# (unless the edit already applied). Global replaces use count=None handling below.
EDITS = []

EDITS.append(("S1-gate", """      if (f && f._charModelRequested && !f._forceProc && !f._modelFailed){""",
"""      if (f && f._charModelRequested && !f._forceProc){"""))

EDITS.append(("S1-comment", """//   if a GLB has been REQUESTED for this fighter and has not FAILED, the procedural body stays
//   hidden. Full stop. No timeout reveals it, no re-request flashes it, no wrapper overrides it.
//
// The only things that may show it: a fighter with no model requested at all, PROCEDURAL attire
// chosen deliberately (_forceProc), or a load that genuinely failed (_modelFailed, set by the
// error paths in loadFighterModel / _bindFighterGltf).""",
"""//   if a GLB has been REQUESTED for this fighter, the procedural body stays hidden. Full stop.
//   No timeout reveals it, no re-request flashes it, no wrapper overrides it, no failure reveals
//   it. Only a deliberate PROCEDURAL choice shows it.
//
// The only things that may show it: a fighter with no model requested at all, or PROCEDURAL attire
// chosen deliberately (_forceProc). A load that fails does NOT show it any more (load-order lane,
// 2026-11-19): _modelFailed stays as a diagnostic, and the loading indicator tells the player the
// model is unavailable. Slow, stalled or failed — the body never comes back on its own."""))

EDITS.append(("S2-comment", """// A CLEAR WITH NO REPLACEMENT COMING IS THE FAILURE SIGNAL, and it is the ONLY thing that earns
  // the procedural body its way back on screen now that setProcVisible refuses while a GLB is in
  // flight. Every failure path in loadFighterModel / _bindFighterGltf routes through here without
  // keepHidden, so a real 404 still gets a visible fighter instead of an invisible one — which is
  // the failure mode the old 12-second watchdog existed to prevent, and it is now handled by the
  // thing that actually knows the load failed rather than by a timer that only knows it is slow.""",
"""// A CLEAR WITH NO REPLACEMENT COMING IS THE FAILURE SIGNAL — it records _modelFailed (diagnostic;
  // the models harness fails a case on it) but it NO LONGER reveals the procedural body (load-order
  // lane, 2026-11-19). A real 404 gets a LOADING-indicator "MODEL UNAVAILABLE", not a tube body:
  // the owner never sees the procedural body unless he deliberately chose it."""))

EDITS.append(("S2-comment2", """// The procedural body is now revealed on exactly two occasions: a deliberate clear (no replacement
// coming), and a genuine load failure. Never in the gap between two models.""",
"""// The procedural body is now revealed on exactly ONE occasion: a deliberate procedural choice
// (_forceProc). Never in the gap between two models, never on a failure, never on a stall."""))

EDITS.append(("S2-reveal", """  if(f.seg && !(keepHidden && window.PROC_FLASH!==true)) setProcVisible(f,true);""",
"""  if(f.seg && f._forceProc) setProcVisible(f,true);   // LOAD GATE: only a DELIBERATE procedural choice earns the body back"""))

EDITS.append(("S3-comment", """  //   * arm a WATCHDOG so "invisible forever" is impossible: if the model has not bound within
  //     PROC_FALLBACK_MS the procedural body comes back and says so in the console, and
  //   * _bindFighterGltf's failure path already restores it, so a real 404 is covered immediately.
  // The fighter is therefore either their GLB, or — only after a genuine failure — the procedural
  // body as a declared fallback. Never a flash of one on the way to the other.""",
"""  //   * arm a WATCHDOG so a stuck load is VISIBLE: if the model has not bound, the loading
  //     indicator says STILL LOADING — the watchdog never reveals the procedural body
  //     (load-order lane, 2026-11-19: the old reveal fired on slow PARSES, not failures).
  //   * _bindFighterGltf's failure path records _modelFailed (diagnostic) and the loading
  //     indicator says MODEL UNAVAILABLE — a real 404 is covered without ever showing a tube.
  // The fighter is therefore either their GLB, or — while it loads — invisible with a LOADING
  // indicator. The procedural body appears only when deliberately chosen."""))

EDITS.append(("S3-stall-line", """    //     no bytes for STALL_MS -> hung. show the body so the game is playable, and say so.""",
"""    //     no bytes for STALL_MS -> hung. flag STALLED for the loading indicator and keep waiting —
    //     never show the body (load-order lane, 2026-11-19)."""))

EDITS.append(("S3-clear-stalled", """        if(f.model){ f._modelFailed = false; clearInterval(f._procWatchdog); f._procWatchdog=null; return; }""",
"""        if(f.model){ f._modelFailed = false; f._modelStalled = false; clearInterval(f._procWatchdog); f._procWatchdog=null; return; }"""))

EDITS.append(("S3-fire", """        clearInterval(f._procWatchdog); f._procWatchdog = null;
        f._modelFailed = true;                                   // unblocks setProcVisible
        try{ if(f.seg && typeof setProcVisible==='function') setProcVisible(f,true); }catch(e){}
        console.warn('[BANNON] model for ' + ((f.opts&&f.opts.name)||'fighter') + ' STALLED — ' +
                     Math.round(quiet) + 'ms with no bytes (' + Math.round(total) + 'ms total). ' +
                     'Showing the built-in body so the match is playable. If the download finishes ' +
                     'it will still take over.');""",
"""        // LOAD GATE: a stall is NOT a failure and NEVER reveals the procedural body — the game
        // waits, the loading indicator says STILL LOADING, and a late model still takes over.
        // (The old code showed the tube here; at phone frame rates a slow PARSE looks exactly
        // like a stall, so this fired on healthy loads.) Keep watching — do not clear.
        if(!f._modelStalled){ f._modelStalled = true;
          console.warn('[BANNON] model for ' + ((f.opts&&f.opts.name)||'fighter') + ' STALLED — ' +
                       Math.round(quiet) + 'ms with no bytes (' + Math.round(total) + 'ms total). ' +
                       'Still waiting — the loading indicator shows it.'); }"""))

EDITS.append(("S4-bbody", """      if(f.model){ hideAllProc(f); return; }   // imported GLB fully REPLACES the procedural body""",
"""      if(f.model || (f._charModelRequested && !f._forceProc)){ hideAllProc(f); return; }   // LOAD GATE: a GLB that is COMING hides the smooth skin too — sync() re-showed _bmesh every frame while loading, which is the procedural body Mars was actually seeing (setProcVisible only ever hid the segmented segs)"""))

EDITS.append(("S5-choice", """  if(!url){ removeFighterModel(side); setModelStatus(side,'Built-in body.'); return; }
  setModelStatus(side,'⏳ Tapped "'+(name||'model')+'" — downloading…');""",
"""  if(!url){ var _f0=fighterFor(side); if(_f0) _f0._forceProc=true; removeFighterModel(side); setModelStatus(side,'Procedural (legacy) — chosen.'); return; }
  var _f1=fighterFor(side); if(_f1) _f1._forceProc=false;   // LOAD GATE: a GLB pick is a deliberate GLB choice
  setModelStatus(side,'⏳ Tapped "'+(name||'model')+'" — downloading…');"""))

EDITS.append(("S6-init", """  // build idle fighters for menu backdrop
  fighters = [
    new Fighter(true, { col:0xcc3311, accent:0xffaa00, skin:0xd9a066, name:'BANNON' }),
    new Fighter(false, { col:OPPONENTS[0].col, accent:OPPONENTS[0].accent, skin:OPPONENTS[0].skin, name:OPPONENTS[0].name, style:OPPONENTS[0].style })
  ];""",
"""  // build idle fighters for menu backdrop
  fighters = [
    new Fighter(true, { col:0xcc3311, accent:0xffaa00, skin:0xd9a066, name:'BANNON' }),
    new Fighter(false, { col:OPPONENTS[0].col, accent:OPPONENTS[0].accent, skin:OPPONENTS[0].skin, name:OPPONENTS[0].name, style:OPPONENTS[0].style })
  ];
  // LOAD GATE (2026-11-19): the menu pair are real wrestlers, not mannequins. Before this, init()
  // NEVER asked for their GLBs, so the first thing on screen at boot was two procedural bodies —
  // and the select screen's first request only started when the player opened it. Asking here makes
  // the menu pair the boot preload: by the time the select screen opens, BANNON + VIPER are parsed
  // and cached, and the preview binds from the cache in milliseconds.
  try{ if(typeof applyCharModels==='function') applyCharModels(); }catch(e){}
  try{ if(typeof applyChosenModels==='function') applyChosenModels(); }catch(e){}"""))

EDITS.append(("S7-resume", """        if (typeof applyChosenModels==='function') applyChosenModels();""",
"""        if (typeof applyCharModels==='function') applyCharModels();   // LOAD GATE: the resume path asked only for per-side chosen models — BANNON came back procedural. Character models first, as in startFight.
        if (typeof applyChosenModels==='function') applyChosenModels();"""))

EDITS.append(("S8-restore", """      try{ for(var k2 in MAP){ var s=MAP[k2].seg; if(f.seg&&f.seg[s]) f.seg[s].visible=true; } }catch(e){}""",
"""      // LOAD GATE: the old loop set segs visible DIRECTLY, bypassing setProcVisible — a heal/new
      // match flashed the procedural body back onto a fighter whose GLB was loading or bound.
      // Route through the one gate: it stays hidden unless procedural was deliberately chosen.
      try{ if(typeof setProcVisible==='function') setProcVisible(f,true);
        else if(f.seg && !f.model && (!f._charModelRequested || f._forceProc)){ for(var k2 in MAP){ var s=MAP[k2].seg; if(f.seg&&f.seg[s]) f.seg[s].visible=true; } } }catch(e){}"""))

EDITS.append(("S9-tag", """          fighters.push(f);
          // render their mesh seamlessly mid-match""",
"""          fighters.push(f);
          // LOAD GATE: tag partners used to spawn as procedural bodies — nothing ever asked for
          // their GLB (the archetype fallback gives a real base body for a generic name).
          try{ if(typeof requestCharModel==='function') requestCharModel(f); }catch(e){}
          // render their mesh seamlessly mid-match"""))

EDITS.append(("S11a-cache-hit", """  const reqId = (f._modelReqId = (f._modelReqId||0) + 1);""",
"""  const reqId = (f._modelReqId = (f._modelReqId||0) + 1);
  // LOAD GATE — PARSE CACHE: a URL parsed once is never parsed again. The preview -> match rebuild
  // used to re-parse every GLB (~12s at phone frame rates); a cached URL binds a fresh
  // SkeletonUtils.clone in milliseconds. The clone goes through the normal bind (same stale-load
  // guard, same sculpt), so a cache bind is indistinguishable from a fresh one — just fast.
  try{
    if(window.__glbCacheClone){
      var _cached = window.__glbCacheClone(url);
      if(_cached){ setModelStatus(side,'✓ "'+(name||'model')+'" (cached)'); setTimeout(function(){ _bindFighterGltf(side,url,name,{scene:_cached,__fromCache:true},f,reqId); },0); return; }
    }
  }catch(_e){}"""))

EDITS.append(("S11b-cache-put", """function _bindFighterGltf(side, url, name, gltf, reqFighter, reqId){""",
"""function _bindFighterGltf(side, url, name, gltf, reqFighter, reqId){
  // LOAD GATE — PARSE CACHE: bank a pristine clone BEFORE bind mutates this scene (bind re-parents
  // meshes, adds auto-rig bones, recenters). Stale binds still bank — a dropped parse is never
  // wasted, which is what makes rapid select taps cheap. Cache binds (__fromCache) skip re-banking.
  try{ if(window.__glbCachePut) window.__glbCachePut(url, gltf); }catch(_e){}"""))

# S14 — stale wording: three failure paths still said "Built-in body kept." (no body is kept
# any more), the model lab's current-model label called every unbound fighter "Built-in body",
# and the gallery's deliberate procedural card was labeled just "Built-in".
EDITS.append(("S14-cur-name", """function curModelName(side){
  const f=fighterFor(side); const url=f&&f.modelUrl;
  if(!url) return 'Built-in body';""",
"""function curModelName(side){
  const f=fighterFor(side); const url=f&&f.modelUrl;
  if(!url){   // LOAD GATE: unbound no longer means "built-in body" — say what is actually true
    if(f && f._forceProc) return 'Procedural (legacy)';
    if(f && f._charModelRequested) return f._modelFailed ? 'Model unavailable' : 'Loading model\\u2026';
    return 'No model';
  }"""))

EDITS.append(("S14-builtin-row", """  { name:'Built-in', url:null, builtin:true },""",
"""  { name:'Procedural (legacy)', url:null, builtin:true },"""))

EDITS.append(("S14-keep-hidden-comment", """  // keepHidden: we are about to bind a replacement, so the procedural body must not be flashed back
  // on in the gap. Every failure path below calls removeFighterModel(side) with NO flag, which does
  // reveal it — which is correct, because at that point there is no model coming.""",
"""  // keepHidden: we are about to bind a replacement, so the procedural body must not be flashed back
  // on in the gap. Every failure path below calls removeFighterModel(side) with NO flag, which
  // records _modelFailed but no longer reveals the body (load-order lane) — the loading indicator
  // covers the failure instead."""))

# S15 — portraits share the parse cache. pumpGLB used its own GLTFLoader, so the same GLB was
# fetched + parsed TWICE (once for the fighter, once for the card thumbnail), and the portrait
# parse competed with the fighter bind for main-thread CPU. Now: render from the cache when the
# fighter's parse already banked it, and bank a portrait parse so a later fighter bind is instant.
EDITS.append(("S15-portrait-put", """    const render=(gltf)=>{ try{
      clearScene(); const obj=gltf.scene;""",
"""    const render=(gltf)=>{ try{
      try{ if(window.__glbCachePut) window.__glbCachePut(url, gltf); }catch(_e){}   // LOAD GATE: a portrait parse warms the fighter cache too (banked BEFORE render mutates the scene)
      clearScene(); const obj=gltf.scene;"""))

EDITS.append(("S15-portrait-hit", """    L.load(url, render, undefined, ()=>{ L.load(cdn+url, render, undefined, done); });""",
"""    // LOAD GATE — PARSE CACHE: the fighter's parse already banked this model — render the cached
    // clone instead of fetching + parsing the same multi-megabyte GLB a second time.
    try{ if(window.__glbCacheClone){ var _pc=window.__glbCacheClone(url); if(_pc){ render({scene:_pc}); return; } } }catch(_e){}
    L.load(url, render, undefined, ()=>{ L.load(cdn+url, render, undefined, done); });"""))

SKELETON_TAG_OLD = """<script>if(typeof THREE!=='undefined'&&!THREE.GLTFLoader){document.write('<script src="https://unpkg.com/three@0.128.0/examples/js/loaders/GLTFLoader.js"><\\/script>');}</script>"""
SKELETON_TAG_NEW = SKELETON_TAG_OLD + """
<!-- SkeletonUtils (three r128, MIT, vendored — same treatment as GLTFLoader) — the parse cache
     clones skinned GLBs through it. Without it the cache stays off and loads behave as before. -->
<script src="assets/vendor/SkeletonUtils.js"></script>
<script>if(typeof THREE!=='undefined'&&!THREE.SkeletonUtils){document.write('<script src="https://cdn.jsdelivr.net/npm/three@0.128.0/examples/js/utils/SkeletonUtils.js"><\\/script>');}</script>
<script>if(typeof THREE!=='undefined'&&!THREE.SkeletonUtils){document.write('<script src="https://unpkg.com/three@0.128.0/examples/js/utils/SkeletonUtils.js"><\\/script>');}</script>"""


def apply_edits(text, fname, check):
    changed = []
    for name, old, new in EDITS:
        if new in text:
            continue  # already applied
        n = text.count(old)
        if n != 1:
            raise SystemExit(f"{fname}: edit {name}: anchor found {n}x (need exactly 1) — ABORTED, no files written")
        text = text.replace(old, new)
        changed.append(name)
    # S10: global label replace (2 occurrences per file)
    old_label, new_label = "label:'Retro (Procedural)'", "label:'Procedural (legacy)'"
    n_old = text.count(old_label)
    if n_old:
        text = text.replace(old_label, new_label)
        changed.append(f"S10-label(x{n_old})")
    # S14a: failure paths no longer keep a built-in body — say so (3 occurrences per file)
    n_kept = text.count("Built-in body kept.")
    if n_kept:
        text = text.replace("Built-in body kept.", "No model bound.")
        changed.append(f"S14a-kept(x{n_kept})")
    # S12: SkeletonUtils script tag
    if "assets/vendor/SkeletonUtils.js" not in text:
        n = text.count(SKELETON_TAG_OLD)
        if n != 1:
            raise SystemExit(f"{fname}: S12 tag anchor found {n}x (need exactly 1) — ABORTED")
        text = text.replace(SKELETON_TAG_OLD, SKELETON_TAG_NEW)
        changed.append("S12-tag")
    # S13-early: parse-cache helpers BEFORE init() (mid-file) requests the boot pair's GLBs.
    # The end brick evaluates after the whole file parses — by which time the pair has already
    # bound and the boot parses would never be banked (measured 2026-11-20: menu pair bound,
    # cache empty). Inserted as a <script> block immediately before the FBXLoader comment
    # (right after the vendor script tags); refreshed when the early source changed.
    early = EARLY.read_text(encoding="utf-8")
    early_block = "<script>\n" + early + "\n</script>"
    if "BANNON_LOAD_GATE, EARLY HALF" not in text:
        n = text.count(EARLY_ANCHOR)
        if n != 1:
            raise SystemExit(f"{fname}: S13-early anchor found {n}x (need exactly 1) — ABORTED")
        text = text.replace(EARLY_ANCHOR, early_block + "\n" + EARLY_ANCHOR, 1)
        changed.append("S13-early")
    else:
        anchor_idx = text.index(EARLY_ANCHOR)
        script_idx = text.rindex("<script>", 0, anchor_idx)
        end_idx = text.index("</script>", script_idx) + len("</script>")
        old_block = text[script_idx:end_idx]
        if "BANNON_LOAD_GATE, EARLY HALF" not in old_block:
            raise SystemExit(f"{fname}: early block not found immediately before FBXLoader anchor — ABORTED")
        if old_block != early_block:
            text = text[:script_idx] + early_block + text[end_idx:]
            changed.append("S13-early-refresh")
    # S13: brick before </html> — insert on first run, refresh when the brick source changed
    brick = BRICK.read_text(encoding="utf-8")
    block = "<script>\n" + brick + "\n</script>"
    if "BANNON_LOAD_GATE" not in text:
        n = text.count("</html>")
        if n != 1:
            raise SystemExit(f"{fname}: </html> found {n}x (need exactly 1) — ABORTED")
        text = text.replace("</html>", block + "\n</html>")
        changed.append("S13-brick")
    else:
        html_idx = text.rindex("</html>")
        script_idx = text.rindex("<script>", 0, html_idx)
        end_idx = text.index("</script>", script_idx) + len("</script>")
        old_block = text[script_idx:end_idx]
        if "BANNON_LOAD_GATE" not in old_block:
            raise SystemExit(f"{fname}: brick block not found immediately before </html> — ABORTED")
        if old_block != block:
            text = text[:script_idx] + block + text[end_idx:]
            changed.append("S13-brick-refresh")
    return text, changed


def main():
    check = "--check" in sys.argv
    # fail fast if either injected source has a syntax error
    for src in (BRICK, EARLY):
        r = subprocess.run(["node", "--check", str(src)], capture_output=True, text=True)
        if r.returncode != 0:
            raise SystemExit(f"{src.name} syntax error:\n" + r.stderr)
    for fname in FILES:
        p = ROOT / fname
        text = p.read_text(encoding="utf-8")
        new_text, changed = apply_edits(text, fname, check)
        if not changed:
            print(f"{fname}: already applied (no changes)")
            continue
        print(f"{fname}: {'would apply' if check else 'applied'}: {', '.join(changed)}")
        if not check:
            p.write_text(new_text, encoding="utf-8")
    print("OK — brick node --check clean" + (" (dry run)" if check else ""))


if __name__ == "__main__":
    main()
