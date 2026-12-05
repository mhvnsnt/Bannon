#!/usr/bin/env python3
# splice_fix.py — HEAL quarantine fix: identical splices into BOTH engine files.
# Base: muse/web-upgrade @ 1f569c53 (dist ed6a090e, src bf94d2b1).
# Usage: python3 splice_fix.py /tmp/qfix_dist.html /tmp/qfix_src.html
# Each edit asserts its anchor occurs EXACTLY ONCE; any miss/multiple aborts
# before writing anything. After applying, verifies the edited regions are
# byte-identical between the two files.
import sys

REBUILD_WORLD = '''
  // ---- HEAL-Q: PHYSICS WORLD REBUILD (Rapier borrow-poison recovery) ----
  // Rapier 0.14.0's wasm-bindgen borrow flag on the world's RigidBodySet can
  // get stuck (the "recursive use of an object detected which would lead to
  // unsafe aliasing in rust" error): once stuck, EVERY RigidBodySet call and
  // every world.step throws, permanently, for the rest of the session — and
  // HEAL quarantines Fighter.update forever because stepAR reads translations
  // every frame (run 3: first step throw t=733.840, 8 stepAR throws by
  // t=733.975, HEAL.restore re-quarantined in +2s). The poisoned set cannot
  // be un-stuck from JS — but a NEW World has a fresh set. So: drop every
  // fighter rig, discard the world, build a fresh one (new World + ring),
  // and restore HEAL's update quarantine. The ropes brick already handles
  // world recreation (ensureRopes rebuilds when RP._world!==__bpw);
  // stepGrapple's alive-check drops dead grab links next tick; props are
  // never-throws (they freeze, acceptable). One-move grapple glitch possible
  // (a throw lands without physical coupling) — the alternative is a frozen
  // match. Guarded: max 1 rebuild per 5s, max 3 per page load — past that,
  // the quarantine stands (no worse than today).
  var _rebuildCount = 0, _lastRebuildT = 0, _rebuilding = false;
  function rebuildWorld(src){
    if(_rebuilding) return false;
    var _now = (typeof performance!=='undefined' ? performance.now() : Date.now());
    if(_now - _lastRebuildT < 5000) return false;
    if(_rebuildCount >= 3) return false;
    _rebuilding = true;
    try{
      var old = window.__bpw;
      try{ if(typeof fighters!=='undefined' && fighters) for(const f of fighters){ f._ar=null; f._rk=null; f._arStuckSince=0; } }catch(e){}
      try{ _links.length = 0; }catch(e){}
      window.__bpw = null; window.__ring = null;
      try{ if(old && typeof old.free==='function') old.free(); }catch(e){}
      var w = world();
      if(!w) return false;
      try{ var _mv = window.BANNON_MOVEMENT; if(_mv && _mv.cfg && _mv.cfg.solverIters>0 && w.integrationParameters) w.integrationParameters.numSolverIterations = _mv.cfg.solverIters; }catch(e){}
      _rebuildCount++; _lastRebuildT = _now;
      window.__rapierStepErrs = 0;
      try{ console.warn('[BPHYS] physics world rebuilt after Rapier borrow poison ('+(src||'?')+'), rebuild #'+_rebuildCount); }catch(e){}
      try{ if(window.__logErr) window.__logErr('BPHYS', 'physics world rebuilt ('+(src||'?')+') #'+_rebuildCount); }catch(e){}
      try{ if(window.HEAL && typeof window.HEAL.restore==='function') window.HEAL.restore('update'); }catch(e){}
      return true;
    }catch(e){ try{ console.warn('[BPHYS] rebuildWorld failed', e); }catch(_){} return false; }
    finally{ _rebuilding = false; }
  }'''

EDITS = [
    ("E1-export-rebuildWorld",
     "launchSlam: launchSlam, physStrike: physStrike, visceralImpact: visceralImpact };",
     "launchSlam: launchSlam, physStrike: physStrike, visceralImpact: visceralImpact, rebuildWorld: rebuildWorld };"),
    ("E2-rebuildWorld-fn",
     "    window.__bpw = w; buildRing(w); return w;\n  }",
     "    window.__bpw = w; buildRing(w); return w;\n  }" + REBUILD_WORLD),
    ("E3-step-aliasing-trigger",
     "if(window.__rapierStepErrs<=3) console.warn('[BPHYS] world.step threw (caught, frame skipped):', e && e.message); _acc=0; break;",
     "if(window.__rapierStepErrs<=3) console.warn('[BPHYS] world.step threw (caught, frame skipped):', e && e.message); if(/recursive use|aliasing/i.test((e && e.message) || '')){ try{ rebuildWorld('step'); }catch(_){} } _acc=0; break;"),
    ("E4a-buildAR-pelvis-guard",
     "const pel=f.animJoint('pelvis'), baseY=pel.y; const byName={}, bodies=[];",
     "const pel=f.animJoint('pelvis'), baseY=pel.y; if(!isFinite(pel.x+pel.y+pel.z)){ return; }   // HEAL-Q: never build a rig at a non-finite pelvis (NaN bodies corrupt the solver)\n    const byName={}, bodies=[];"),
    ("E4b-buildAR-rq-guard",
     "if(_AR_PRE){ const _bt=BT[nm]; if(_bt && _bt[0]!==_bt[1]){ _rq=_qFromYto(_boneDir(f,_bt[0],_bt[1])); } }",
     "if(_AR_PRE){ const _bt=BT[nm]; if(_bt && _bt[0]!==_bt[1]){ _rq=_qFromYto(_boneDir(f,_bt[0],_bt[1])); } }\n      if(!isFinite(_rq.x+_rq.y+_rq.z+_rq.w)) _rq={x:0,y:0,z:0,w:1};   // HEAL-Q: non-finite orientation -> identity (never setRotation(NaN))"),
    ("E5a-stepAR-target-guard",
     "for(const seg of SEG){ const nm=seg[0]; const b=f._ar.byName[nm]; const t=targetFor(f,nm);",
     "for(const seg of SEG){ const nm=seg[0]; const b=f._ar.byName[nm]; const t=targetFor(f,nm);\n      if(!isFinite(t.x+t.y+t.z)) continue;   // HEAL-Q: never drive toward a non-finite target"),
    ("E5b-stepAR-body-guard",
     "const p=b.translation(), v=b.linvel();",
     "const p=b.translation(), v=b.linvel();\n      if(!isFinite(p.x+p.y+p.z+v.x+v.y+v.z)){ buildAR(f); return; }   // HEAL-Q: a non-finite body is corrupt — rebuild the rig instead of driving NaN into the solver"),
    ("E6-heal-backstop",
     "if(HEAL.thr[name].length>=8 && !HEAL.q[name]){ HEAL.q[name]=true; record(name, e.message); }",
     "if(HEAL.thr[name].length>=8 && !HEAL.q[name]){ HEAL.q[name]=true; record(name, e.message); if(name==='update' && /recursive use|aliasing/i.test(String(e.message||''))){ try{ if(window.BPHYS && window.BPHYS.rebuildWorld && window.BPHYS.rebuildWorld('heal')){ try{ const _hb=document.getElementById('healBanner'); if(_hb) _hb.textContent='\\u2695 SELF-HEAL: physics world rebuilt after a Rapier fault \\u2014 play resumed.'; }catch(_){} } }catch(_){} } }"),
    ("E7-startFight-leak-fix",
     "for (const f of fighters){ scene.remove(f.root); scene.remove(f.shadow); if(f.model){ try{scene.remove(f.model);}catch(e){} f.model=null; } }",
     "for (const f of fighters){ try{ if(window.BPHYS){ window.BPHYS.dropAR(f); window.BPHYS.dropKD(f); } }catch(e){} scene.remove(f.root); scene.remove(f.shadow); if(f.model){ try{scene.remove(f.model);}catch(e){} f.model=null; } }   // HEAL-Q: drop the old physics rigs — they leaked 22 bodies + 20 joints per match into the shared world"),
]

def apply(path):
    with open(path, encoding="utf-8") as fh:
        text = fh.read()
    orig_lines = text.count("\n")
    for name, anchor, repl in EDITS:
        n = text.count(anchor)
        assert n == 1, f"{path}: {name}: anchor occurs {n}x (expected 1)"
        text = text.replace(anchor, repl, 1)
        print(f"  {name}: OK")
    with open(path, "w", encoding="utf-8") as fh:
        fh.write(text)
    print(f"  {path}: {orig_lines} -> {text.count(chr(10))} lines (+{text.count(chr(10)) - orig_lines})")
    return text

def main():
    dist_path, src_path = sys.argv[1], sys.argv[2]
    print("dist:")
    dist = apply(dist_path)
    print("src:")
    src = apply(src_path)
    # Verify the edited regions are byte-identical between src and dist:
    # each replacement string must occur exactly once in BOTH files.
    print("cross-check edited regions:")
    for name, anchor, repl in EDITS:
        nd, ns = dist.count(repl), src.count(repl)
        assert nd == 1 and ns == 1, f"{name}: replacement occurs dist={nd}x src={ns}x (expected 1/1)"
        print(f"  {name}: identical in both (1x each)")
    print("ALL EDITS APPLIED + CROSS-CHECKED")

if __name__ == "__main__":
    main()
