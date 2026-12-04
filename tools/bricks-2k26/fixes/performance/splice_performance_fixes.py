#!/usr/bin/env python3
"""Splice the Bannon performance fixes into a WORKSPACE copy of the engine.

Input : <repo-root>/BANNON_v150.html (the merged engine, playability
        bricks already spliced in by splice_playability.py — see the marker
        guard in main())
Output: <repo-root>/BANNON_v150.html IN PLACE (+ BANNON_v150.src.html twin)

REPO VARIANT — runs on the VM merge job (runner oracle-bannon) against
the merged tree, after splice_playability.py, then the merge job rebuilds,
tests, and pushes; the owner clicks Merge once; deploy-vm auto-deploys.
Derived from the workspace splice_performance_fixes.py by exact-string
replacement (make_repo_variants.py) — logic unchanged.

Two kinds of change, in order:
  1. TEXT_EDITS — exact-string replacements against verified anchors in the
     engine (each asserted to occur EXACTLY ONCE before replacing; any miss
     fails loudly with the edit id — never a silent partial splice).
     P1-10's edits are read from _frag_P1-10_SHADOW_CASTERS.js itself
     (its exported TEXT_EDITS, via node) so the fragment stays the single
     source of truth for that patch.
  2. FRAGMENTS — the nine _frag_*.js files, each node --check clean,
     inserted before the LAST </html> with markers, in dependency order:
       P01 dedupe -> P02 streaming -> P03 lambert -> P04 tier start ->
       P16 crowd -> P110 shadows -> P111 warm -> P212 PWA -> P215 camera
     Rerun is a no-op (markers already present are skipped).

MANUAL steps the splice does NOT do (see PERFORMANCE_NOTES.md):
  - P1-6: wire the billboard material to the shirt atlas in the bake step
    (the bob wrap IS in the splice now — edit P16-bob-wrap, 25/25).
  - P1-11: mdickie_moves.json (L42575) / move_variants.json (L51924) deferral
    (call-site context not verified in this pass — merge job gates them).
  - P1-10: L48534 traverse is UNCLASSIFIED — merge job classifies before touching.
  - P2-12: sw.js + bannon.webmanifest are separate files to push, not spliced.
"""
import hashlib, json, os, re, subprocess, sys

def find_repo_root(start):
    d = os.path.abspath(start)
    for _ in range(12):
        if os.path.exists(os.path.join(d, 'BANNON_v150.html')):
            return d
        up = os.path.dirname(d)
        if up == d:
            break
        d = up
    raise SystemExit('repo root not found: no BANNON_v150.html above ' + start)

PERF = os.path.dirname(os.path.abspath(__file__))
# argv[1] = engine path (the merge job passes the merged engine); default =
# repo-root BANNON_v150.html, derived by walking up from this file.
BASE = os.path.abspath(sys.argv[1]) if len(sys.argv) > 1 else os.path.join(find_repo_root(PERF), 'BANNON_v150.html')
OUT = BASE  # IN PLACE: the merged engine file itself
OUT_SRC = BASE[:-len('.html')] + '.src.html'  # BANNON_v150.src.html

TEXT_EDITS = [
    ('P01-bind-guard',
     "  if(reqId!=null && (f!==reqFighter || f._modelReqId!==reqId)){\n    try{ disposeObject3D(gltf.scene); }catch(e){} return;\n  }",
     "  var _sameUrl = false;\n  try{ _sameUrl = !!(url && ((f && f.modelUrl === url) || (reqFighter && reqFighter._modelInFlight === url) || (reqFighter && reqFighter._modelUrl === url))); }catch(e){}\n  // PERF P0-1: a finished parse is NEVER discarded when the newer request is\n  // for the SAME url on the SAME fighter — the newer request wants exactly\n  // this parse. Discard only when a DIFFERENT url superseded it, or the\n  // fighter object was replaced.\n  if(reqId!=null && (f!==reqFighter || f._modelReqId!==reqId) && !_sameUrl){\n    try{ disposeObject3D(gltf.scene); }catch(e){} return;\n  }"),
    ('P02-preload-queue',
     "      var seen = {}, queue = [];\n      var defs = (typeof CHAR_MODEL_DEFAULTS !== 'undefined') ? CHAR_MODEL_DEFAULTS : {};\n      for (var k in defs){\n        var u = defs[k] && defs[k].url;\n        if (u && !seen[u] && !CACHE[u]){ seen[u] = true; queue.push(u); }\n      }",
     "      // PERF P0-2 (streaming): NEVER queue the roster. At most the menu pair +\n      // the two fighters of the next match, from the allowlist the PERF_P02\n      // fragment maintains (window.BANNON_STREAM_ALLOWLIST). Everything else\n      // loads on pick only, through the parse cache.\n      var seen = {}, queue = [];\n      var allow = (typeof window !== 'undefined' && window.BANNON_STREAM_ALLOWLIST) || [];\n      allow.forEach(function(u){ if (u && !seen[u] && !CACHE[u]){ seen[u] = true; queue.push(u); } });"),
    ('P03-lambert-refusal',
     "        // a material carrying PBR maps is carrying them for a reason — swapping it changes the look\n        if (m.metalnessMap || m.roughnessMap || m.normalMap || m.aoMap || m.envMap) return;",
     "        // PERF P0-3: a material carrying PBR maps is NOT exempt. At LOW/POTATO the\n        // swap keeps `map` (and emissiveMap — the texture IS the look) and DROPS\n        // normal/roughness/metalness/AO/env maps instead of refusing. Refusing left\n        // 815 Standard materials at full per-fragment PBR at POTATO = 1.4 FPS.\n        // Fighters stay exempt (isPrincipalMesh, skinned) and stay PBR.\n        if (m.metalnessMap || m.roughnessMap || m.normalMap || m.aoMap || m.envMap){\n          try{ n.userData.__pbrDroppedMaps = ['metalnessMap','roughnessMap','normalMap','aoMap','envMap'].filter(function(k){ return !!m[k]; }); }catch(e){}\n        }"),
    ('P04-guesstier-coarse',
     "      var ua = navigator.userAgent || '';\n      var mobile = /Android|iPhone|iPad|iPod|Mobile/i.test(ua) || (navigator.maxTouchPoints || 0) > 1;",
     "      var ua = navigator.userAgent || '';\n      var coarse = false;\n      try{ coarse = !!(window.matchMedia && window.matchMedia('(pointer: coarse)').matches); }catch(e){}\n      // PERF P0-4: (pointer: coarse) is a first-class phone signal, not just UA.\n      var mobile = coarse || /Android|iPhone|iPad|iPod|Mobile/i.test(ua) || (navigator.maxTouchPoints || 0) > 1;"),
    ('P04-autotier-phonecap',
     "    if (!ST.everDropped && highRun >= 6 && ST.tier > 0){ highRun = 0; applyTier(ST.tier - 1); }",
     "    // PERF P0-4 / P2-15: phones never climb above LOW (tier 3, pr 1.25). A phone\n    // that holds 48 FPS at POTATO earns LOW, not MEDIUM/HIGH.\n    var _phoneCap = 3;\n    var _isPhone = false;\n    try{ _isPhone = !!((window.matchMedia && window.matchMedia('(pointer: coarse)').matches) || (navigator.maxTouchPoints || 0) > 1); }catch(e){}\n    if (!ST.everDropped && highRun >= 6 && ST.tier > 0 && !(_isPhone && ST.tier - 1 < _phoneCap)){ highRun = 0; applyTier(ST.tier - 1); }"),
    ('P16-parts',
     "var PARTS = ['torso', 'head', 'hair', 'thigh', 'shin', 'arm', 'sign', 'phone'];",
     "var PARTS = ['torso', 'head', 'hair', 'thigh', 'shin', 'arm', 'sign', 'phone', 'billboard']; // PERF P1-6: far-fan impostor part"),
    ('P16-billboard-geo',
     "    torso: new THREE.CylinderGeometry(0.16, 0.19, 0.55, 6),",
     "    torso: new THREE.CylinderGeometry(0.16, 0.19, 0.55, 6),\n    billboard: new THREE.PlaneGeometry(0.55, 0.95), // PERF P1-6: far-fan impostor, 2 tris"),
    ('P16-far-fan',
     "    add('torso', off(0, 0.28, 0), qFor(0.06, 0), s, s, s, shirt, lumT, pattern);\n    add('head',  off(0, 0.72, 0.02), qYaw, s, s, s, skin, 0.9 + R()*0.2, 0);\n    add('hair',  off(0, 0.75, -0.01), qFor(-0.15, 0), s, s*0.75, s, hairC, 1.0, 0);\n    if (bald){ var _h = spec.hair[spec.hair.length-1]; _h.sx = 0.001; _h.sy = 0.001; _h.sz = 0.001; } // bald: shrink the hair instance to nothing\n    add('thigh', off(-0.10, -0.02, 0.21), qFor(Math.PI/2, 0), s, s, s, pants, 0.9, 0);\n    add('thigh', off( 0.10, -0.02, 0.21), qFor(Math.PI/2, 0), s, s, s, pants, 0.9, 0);",
     "    if (!near){\n      // PERF P1-6: far fan (r > 16 m) is ONE billboard quad, 2 tris, shirt-atlas\n      // coloured like the torso it replaces. Bobs with the same element-13 write.\n      // Near fans are untouched — articulated arms, shins, signs, phones stay.\n      add('billboard', off(0, 0.45, 0), qYaw, s, s, s, shirt, lumT, pattern);\n    } else {\n      add('torso', off(0, 0.28, 0), qFor(0.06, 0), s, s, s, shirt, lumT, pattern);\n      add('head',  off(0, 0.72, 0.02), qYaw, s, s, s, skin, 0.9 + R()*0.2, 0);\n      add('hair',  off(0, 0.75, -0.01), qFor(-0.15, 0), s, s*0.75, s, hairC, 1.0, 0);\n      if (bald){ var _h = spec.hair[spec.hair.length-1]; _h.sx = 0.001; _h.sy = 0.001; _h.sz = 0.001; }\n      add('thigh', off(-0.10, -0.02, 0.21), qFor(Math.PI/2, 0), s, s, s, pants, 0.9, 0);\n      add('thigh', off( 0.10, -0.02, 0.21), qFor(Math.PI/2, 0), s, s, s, pants, 0.9, 0);\n    }"),
    ('P16-bob-wrap',
     "    var parts = f.parts;\n    for (var kind in parts){\n      var list = parts[kind];\n      for (var pi=0; pi<list.length; pi++){\n        var rec = list[pi];\n        if (rec.im.__vis === false) continue;\n        rec.im.instanceMatrix.array[rec.i*16+13] = rec.baseY + dy;\n      }\n    }",
     "    var parts = f.parts;\n    // PERF P1-6: bob writes run at 30 Hz (every other frame — same rate the\n    // arms already use via armsThisFrame). The needsUpdate edit below gates\n    // the FLAG on the same frame; this wrap gates the WRITES, so no upload\n    // is queued on odd frames at all. Bob at 60 Hz is invisible at crowd\n    // distance; the upload was not. Far-fan billboards bob through the same\n    // element-13 write, so the wrap covers them too.\n    if (armsThisFrame){\n      for (var kind in parts){\n        var list = parts[kind];\n        for (var pi=0; pi<list.length; pi++){\n          var rec = list[pi];\n          if (rec.im.__vis === false) continue;\n          rec.im.instanceMatrix.array[rec.i*16+13] = rec.baseY + dy;\n        }\n      }\n    }"),
    ('P16-needsupdate',
     "  for (var ui=0; ui<ims.length; ui++){ if (ims[ui].__vis !== false) ims[ui].instanceMatrix.needsUpdate = true; }",
     "  // PERF P1-6: bob writes run at 30 Hz (every other frame — same rate the arms\n  // already use) and a bank is only flagged when a write actually landed in it\n  // this frame. Bob at 60 Hz is invisible at crowd distance; the upload was not.\n  var _wrote = (_frame % 2 === 0);\n  for (var ui=0; ui<ims.length; ui++){ if (_wrote && ims[ui].__vis !== false) ims[ui].instanceMatrix.needsUpdate = true; }"),
    ('P111-warm-scope',
     "    try{\n      var M = window.BANNON_COMBAT_MOCAP;\n      var list = (M && M.distinct && M.distinct()) || null;\n      if(list) list.forEach(function(c){ if(c) out[c] = 1; });\n    }catch(e){}\n    // the module does not expose its list in every build, so read the manifest too\n    try{\n      if(window.__combatMapRaw && window.__combatMapRaw.map){\n        for(var mv in window.__combatMapRaw.map){\n          var v = window.__combatMapRaw.map[mv];\n          var c = (typeof v === 'string') ? v : (v && v.clip);\n          if(c) out[c] = 1;\n        }\n      }\n    }catch(e){}",
     "    // PERF P1-11: the two global sweeps above warmed EVERY capture the combat map\n    // can reach — the corpus, not the match. Cut. The match-scoped pools\n    // (zone/walkout/taunts, above) + rosterTargets (the two fighters' own slot\n    // clips) are the warm set. Anything else arrives via lazy per-move fetch.\n    try{ /* global combat-map sweep removed — see above */ }catch(e){}"),
    ('P111-prewarm-bell',
     "      try{ prewarm('at the bell'); }catch(e){}\n      [300, 900, 2000, 4000].forEach(function(d){\n        setTimeout(function(){ try{ watch(); }catch(e){} }, d);\n      });",
     "      // PERF P1-11: NO compile at the bell. The entrance is on screen\n      // (BANNON_ENTRANCE.play fires at 400 ms in startFight) and a hitch there\n      // costs nothing; at the bell it costs the opening exchange. One compile\n      // in the entrance, then ONE settle compile when the mesh count stops\n      // moving (fighters landed) — not four timed recompiles during play.\n      setTimeout(function(){ try{ prewarm('entrance'); }catch(e){} }, 400);\n      setTimeout(function(){ try{ watch(); }catch(e){} }, 4000);"),
    ('P111-roster-defer',
     "    })(0);\n  }\n  load();\n\n  function player(name){",
     "    })(0);\n  }\n  // PERF P1-11: NOT fetched at script evaluation. First use (slot / defaults /\n  // editor open) triggers ensureLoaded() below. The moveset editor is the only\n  // consumer; a match never needs it. load() is unchanged — only its trigger moved.\n\n  function player(name){"),
    ('P111-roster-ensure',
     "  function slot(name, slotId){\n    var p = player(name);",
     "  var _loadStarted = false;\n  function ensureLoaded(){ if (_loadStarted) return; _loadStarted = true; try{ load(); }catch(e){} }\n  function slot(name, slotId){\n    ensureLoaded();\n    var p = player(name);"),
    ('P212-manifest-link',
     '<link rel="manifest" href="manifest.json">',
     '<link rel="manifest" href="bannon.webmanifest"> <!-- PERF P2-12: real Web App Manifest (was the 4.48 GB deploy inventory) -->'),
    ('P215-camera-far',
     "camera = new THREE.PerspectiveCamera(50, window.innerWidth/window.innerHeight, 0.1, 100);",
     "camera = new THREE.PerspectiveCamera(50, window.innerWidth/window.innerHeight, 0.1, 40); // PERF P2-15: far 100 -> 40 (stage 12 m, crowd 18 m still in frame)"),
    ('P215-bloom-setup',
     "const pxRatio = Math.min(window.devicePixelRatio||1, /Android|iPhone|iPad/i.test(navigator.userAgent)?1.5:2.0);",
     "const pxRatio = Math.min(window.devicePixelRatio||1, /Android|iPhone|iPad/i.test(navigator.userAgent)?1.0:2.0); // PERF P2-15: phones start the composer at 1.0; BANNON_PERF owns it after arm"),
]

FRAGMENTS = [
    ('PERF_P01', '_frag_P0-1_DEDUPE_GLB.js'),
    ('PERF_P02', '_frag_P0-2_STREAMING_PRELOAD.js'),
    ('PERF_P03', '_frag_P0-3_LAMBERT_SWAP.js'),
    ('PERF_P04', '_frag_P0-4_TIER_START.js'),
    ('PERF_P16', '_frag_P1-6_CROWD_IMPOSTORS.js'),
    ('PERF_P110', '_frag_P1-10_SHADOW_CASTERS.js'),
    ('PERF_P111', '_frag_P1-11_WARM_OFF_BELL.js'),
    ('PERF_P212', '_frag_P2-12_PWA_REGISTER.js'),
    ('PERF_P215', '_frag_P2-15_CAMERA_PHONE.js'),
]

def load_p110_edits():
    frag = os.path.join(PERF, '_frag_P1-10_SHADOW_CASTERS.js')
    code = ("const f=require(%r);"
            "console.log(JSON.stringify(f.TEXT_EDITS));" % frag)
    r = subprocess.run(['node', '-e', code], capture_output=True, text=True)
    assert r.returncode == 0, 'node require of P1-10 fragment failed: ' + r.stderr
    edits = json.loads(r.stdout)
    return [('P110-' + e['id'], e['old'], e['now']) for e in edits]

def main():
    engine = open(BASE, encoding='utf-8', errors='replace').read()
    base_sha = hashlib.sha256(engine.encode('utf-8', errors='replace')).hexdigest()
    print(f'base: {len(engine.encode("utf-8", errors="replace"))} B sha256 {base_sha[:12]}...')
    # Marker guard (replaces the workspace sha assert — the merged engine's
    # sha is unknowable in advance). The playability markers are required
    # too: this splice runs AFTER splice_playability.py, and the guard
    # enforces that order.
    assert engine.count('<!-- BANNON · BANNON_ANIM_LIVE -->') == 1, 'anim-live brick marker missing — run splice_anim_live.py first — STOP'
    assert 'BANNON_CLIPS2K26 v1.1.0' in engine, 'anim-live clips v1.1.0 not present — STOP'
    assert 'BANNON_CLIPS2K26 v1.0.0' not in engine, 'anim-live clips v1.0.0 still present (stale) — STOP'
    assert engine.count('<!-- BANNON · BANNON_TOUCH_DELIVER -->') == 1, 'playability bricks missing — run splice_playability.py first — STOP'
    assert engine.count('<!-- BANNON · BANNON_STRUGGLE_OUT -->') == 1, 'struggle-out brick missing — run splice_playability.py first — STOP'
    if base_sha.startswith('ea566b3e'):
        print('WARNING: base sha is the workspace anim-live output (ea566b3e…) — '
              'expected the merged engine; continuing only because the marker guard passed')
    edits = list(TEXT_EDITS) + load_p110_edits()
    for eid, old, new in edits:
        c = engine.count(old)
        assert c == 1, f'TEXT_EDIT {eid}: old text occurs x{c}, expected x1 — STOP (anchor moved or already applied)'
        engine = engine.replace(old, new)
        print(f'text edit applied x1: {eid}')
    fragments = []
    for name, fname in FRAGMENTS:
        marker = f'<!-- BANNON · {name} -->'
        if engine.count(marker) != 0:
            print(f'SKIP {name}: marker already present x{engine.count(marker)}')
            continue
        path = os.path.join(PERF, fname)
        body = open(path, encoding='utf-8').read()
        r = subprocess.run(['node', '--check', path], capture_output=True, text=True)
        assert r.returncode == 0, f'node --check FAILED for {name}: {r.stderr}'
        print(f'node --check clean: {name} ({len(body.encode())} B)')
        fragments.append(marker + '\n<script>\n' + body + '\n</script>')
    if fragments:
        idx = engine.rfind('</html>')
        assert idx > 0, 'no </html> in engine'
        engine = engine[:idx] + '\n'.join(fragments) + '\n' + engine[idx:]
    for name, _ in FRAGMENTS:
        marker = f'<!-- BANNON · {name} -->'
        # Count only the standalone marker line the splice inserts (each
        # fragment's own header comment also mentions its marker text).
        c = engine.count(marker + '\n<script>')
        assert c == 1, f'marker {name}: count {c}, expected 1'
        print(f'marker x1: {name}')
    assert engine.rfind('</html>') > engine.rfind('PERF_P215'), 'perf bricks must sit before </html>'
    data = engine.encode('utf-8', errors='replace')
    open(OUT, 'wb').write(data)
    open(OUT_SRC, 'wb').write(data)
    sha = hashlib.sha256(data).hexdigest()
    print(f'OUT: {OUT}  {len(data)} B  sha256 {sha}')
    print(f'OUT_SRC: {OUT_SRC}')

if __name__ == '__main__':
    main()
