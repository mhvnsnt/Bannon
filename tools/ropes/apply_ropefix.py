#!/usr/bin/env python3
"""Apply the rope-tangle robustness fix (ropefix lane) to BANNON_v150.html and
BANNON_v150.src.html identically. Two components, both in the #152 engine:

A. Rope recovery net (BANNON_ROPES_RAPIER brick): post-step node velocity cap +
   escaped-node snap-back in wrapWorldStep. Bounds the sustained whip oscillation
   (measured 2-36 m/s for 70+ s) that makes a transient tangle permanent.
B. Stuck-body re-anchor (stepAR): rebuild the AR bodies when the pelvis body is
   far from its anim target AND nearly still AND stays that way (wedged against
   the ring/apron after a root move) — the 1.4 m check misses this because body
   and anim pelvis lag the root TOGETHER at low tick rates.

Idempotent: refuses to run if the markers are already present.
"""
import sys

MARK_A = "ROPEFIX"
MARK_B = "_arStuckSince"

OLD_KICK = """  kick: 0.15         // shove per poke: m/s of node velocity per unit of ropeHit power
"""
NEW_KICK = """  kick: 0.15         // shove per poke: m/s of node velocity per unit of ropeHit power
  nodeVMax: 8,       // ROPEFIX: node speed cap (m/s) — a real rope whip peaks ~3-4 m/s; a node past 8 m/s is a flung node feeding the tangle oscillation, not a bow. Capped post-step (recoverRopes).
  escapeDist: 2.0,   // ROPEFIX: displacement (m) past which a node has ESCAPED the rope — no real bow reaches 2 m (the tuned bow is 0.15-0.3 m). An escaped node that stays out is snapped back (recoverRopes).
  escapeTime: 1.0    // ROPEFIX: seconds a node must stay escaped before the snap-back fires (wall clock) — the springs get the first second to bring it home on their own.
"""

OLD_SPRING_COMMENT = """// the springs are evaluated ONCE PER PHYSICS SUBSTEP, at the substep dt —
"""
NEW_RECOVER = """// ROPEFIX — recovery net, run once per physics substep AFTER the step (wrapWorldStep):
// the tension/link springs are stable on their own, but a node flung by a fast body
// (servo-dragged at up to 22 m/s, or a move arc) can enter a sustained violent
// oscillation — measured 2-36 m/s for 70+ s, never settling — because each new body
// impact re-excites it faster than the springs + damping can drain the energy. Two
// bounds, both inert during normal rope motion (bow 0.15-0.3 m, whip peaks ~3-4 m/s):
//   1. velocity cap: a node faster than nodeVMax is scaled back to nodeVMax, so the
//      whip energy is bounded and the springs can win.
//   2. escape snap-back: a node displaced past escapeDist for longer than escapeTime
//      is teleported to its rest position with zero velocity — at 2 m out the rope is
//      already visibly broken, so the snap is strictly better than the tangle, and the
//      link springs cascade the recovery to the neighbours.
function recoverRopes(){
  if(!RP.built) return;
  var vMax = RP.K.nodeVMax!=null?RP.K.nodeVMax:8;
  var eDist = RP.K.escapeDist!=null?RP.K.escapeDist:2.0;
  var eTime = (RP.K.escapeTime!=null?RP.K.escapeTime:1.0)*1000;
  var now = (typeof performance!=='undefined'?performance.now():Date.now());
  for(var i=0;i<RP.ropes.length;i++){
    var r = RP.ropes[i], ch = r.chain, nodes = ch.nodes, n = r.bodies.length;
    for(var j=1;j<n-1;j++){
      var b = r.bodies[j], rest = nodes[j];
      var t = b.translation();
      var dx = t.x-rest.bx, dy = t.y-rest.by, dz = t.z-rest.bz;
      var disp = Math.sqrt(dx*dx+dy*dy+dz*dz);
      if(disp > eDist){
        if(!rest._escSince) rest._escSince = now;
        else if(now - rest._escSince > eTime){
          try{ b.setTranslation({x:rest.bx, y:rest.by, z:rest.bz}, true); b.setLinvel({x:0,y:0,z:0}, true); }catch(e){}
          rest._escSince = 0;
          continue;
        }
      } else { rest._escSince = 0; }
      var v = b.linvel();
      var sp = Math.sqrt(v.x*v.x+v.y*v.y+v.z*v.z);
      if(sp > vMax){ var s = vMax/sp; try{ b.setLinvel({x:v.x*s, y:v.y*s, z:v.z*s}, true); }catch(e){} }
    }
  }
}

// the springs are evaluated ONCE PER PHYSICS SUBSTEP, at the substep dt —
"""

OLD_WRAP = """  w.step = function(){ try{ applySprings(SUBSTEP_DT); }catch(e){} return _step.apply(w, arguments); };
"""
NEW_WRAP = """  w.step = function(){ try{ applySprings(SUBSTEP_DT); }catch(e){} var _r=_step.apply(w, arguments); try{ recoverRopes(); }catch(e){} return _r; };
"""

OLD_REANCHOR = """    else { const p=f._ar.byName.pelvis.translation(); if(Math.hypot(p.x-pel.x,p.y-pel.y,p.z-pel.z)>1.4) buildAR(f); }   // re-anchor after a teleport (round reset / getup spot)
"""
NEW_REANCHOR = """    else { const p=f._ar.byName.pelvis.translation(); if(Math.hypot(p.x-pel.x,p.y-pel.y,p.z-pel.z)>1.4) buildAR(f); }   // re-anchor after a teleport (round reset / getup spot)
    // ROPEFIX — stuck-body re-anchor: the 1.4 m check above compares the body to the ANIM
    // pelvis, but after a root move (entrance walk-in, zone re-anchor) the J springs lag the
    // root for seconds at low tick rates, so body and anim pelvis lag TOGETHER and the error
    // stays under 1.4 m while the body sits wedged against the ring/apron at the rope line,
    // servo-dragged for 5+ s and hammering the ropes (probe_reanchor 2026-11-20: body at
    // z=-2.94, y=-0.38 for ~8 s while the root stood at the bell). A body that is far from
    // its anim target AND nearly still AND stays that way is stuck, not lagging — a lagging
    // body is moving toward its target, a stumbling body is falling, a grabbed body is held
    // by the grip joint. Rebuild it at the anim pelvis (which tracks the root) instead of
    // letting the servo drag it through the ropes. Gated to locomotion states only, never
    // while grabbed, never in ragdoll (stepAR does not run there anyway — the Gore launch
    // is untouched). Thresholds: 0.9 m (above the worst measured stumble sag, 0.69 m),
    // 0.3 m/s (a stuck body creeps at ~0.02 m/s), 0.5 s sustained (wall clock).
    if(f._ar){ const _pp=f._ar.byName.pelvis.translation(), _pv=f._ar.byName.pelvis.linvel();
      const _perr=Math.hypot(_pp.x-pel.x,_pp.y-pel.y,_pp.z-pel.z);
      const _pspd=Math.hypot(_pv.x,_pv.y,_pv.z);
      const _loco=(f.state==='idle'||f.state==='walk'||f.state==='guard'||f.state==='block');
      const _grabbed=!!(f.grabbedBy||f.grabTarget||(f._grabHang>0));
      if(_perr>0.9 && _pspd<0.3 && _loco && !_grabbed){
        const _now=(typeof performance!=='undefined'?performance.now():Date.now());
        if(!f._arStuckSince) f._arStuckSince=_now;
        else if(_now-f._arStuckSince>500){ buildAR(f); f._arStuckSince=0; }
      } else { f._arStuckSince=0; } }
"""


def patch(path):
    with open(path, encoding="utf-8") as fh:
        s = fh.read()
    if MARK_A in s or MARK_B in s:
        print(f"{path}: already patched, skipping")
        return False
    for old, new, name in [
        (OLD_KICK, NEW_KICK, "RP.K keys"),
        (OLD_SPRING_COMMENT, NEW_RECOVER, "recoverRopes"),
        (OLD_WRAP, NEW_WRAP, "wrapWorldStep"),
        (OLD_REANCHOR, NEW_REANCHOR, "stuck-body re-anchor"),
    ]:
        n = s.count(old)
        assert n == 1, f"{path}: {name}: expected 1 occurrence, found {n}"
        s = s.replace(old, new)
    with open(path, "w", encoding="utf-8") as fh:
        fh.write(s)
    print(f"{path}: patched OK")
    return True


if __name__ == "__main__":
    ok = True
    for p in sys.argv[1:]:
        ok = patch(p) and ok
    sys.exit(0 if ok else 1)
