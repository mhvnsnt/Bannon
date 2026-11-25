/* ============================================================================
   BANNON PERF FIX P1-6 — far-fan impostors + crowd bob throttle.
   Crowd 203,355 tris at touch-low (measured, r128 math, lane B §0); ~570 KB
   of instance-buffer upload per frame (lane B §3).
   ============================================================================
   PREMISE CORRECTION (verified in the engine):
   - update() ALREADY sets needsUpdate only on visible banks (L71717:
     `if (ims[ui].__vis !== false)`) and arms ALREADY update at 30 Hz
     (L71675: armsThisFrame = _frame % 2 === 0; L71699). The bob writes
     themselves run every frame and the visible banks are flagged every
     frame — that is what this patch throttles.
   - NEAR_R = 16 m already exists (L71140); near fans are fully articulated,
     far fans are torso+head+hair+2 thighs (L71556-71561). The impostor is
     the next step of that same distance-based reduction, not a new idea.

   ANCHORS (BANNON_CROWD_2K brick, live lines 71085-72110; animlive same):
   - QUALITY L71135-71139 (low cap 1500); NEAR_R L71140; PARTS L71473;
     geometry defs L71500-71506 (torso cyl 6-seg, head sphere 6x4, hair
     sphere 6x3, thigh/shin/arm cyl 4-seg, sign plane, phone box);
     fan add L71556-71574; bake L71577+; update(t) L71647-71717;
     needsUpdate L71717; exports L72076-72087 (setQuality, rebuild,
     _debug.getFans/getGroup).
   - Measured per-fan tris (r128, lane B §0): far fan 122 (+~1 phone),
     near fan 186 (+~1 phone); low 1,500 fans (295 near) = 203,355.

   2K26 GROUNDING — NOT IN HAND as a 2K26 behavior. No 2K26 crowd code is
   held; the crowd brick's own grounding is the MEASURED 2K19 bowl profiles
   (BOWL_PROFILES L71117-71126: arstadium00029/00022/00011, from A1-lane GLB
   analysis) and AudienceLab-style CROWD_DEFS (L71129-71134). Billboard
   impostors do not appear in any 2K file we hold — this is Bannon-side
   engineering on top of the brick's own distance rule (far fans already
   lose arms/shins/signs because the row in front hides them at that
   distance; at r > 16 m a 2-tri billboard reads the same from the fight
   camera). Closest verified code: the brick itself (distance-based part
   reduction) + the 2K19 bowl profiles it sits on. The 32 KayKit front-row
   fans are NEVER impostored (kept articulated, amortized 8 mixers/frame).

   APPLY (merge job):
   1. TEXT EDIT A — build(): far fans become one billboard instead of five
      parts (OLD/NEW below; splice applies + asserts x1). The bake loop
      already iterates PARTS, so adding 'billboard' to PARTS + a geometry
      def wires it through the existing instancing, bob (element 13) and
      frustum-culling paths with no new systems.
      OLD (L71473):
        var PARTS = ['torso', 'head', 'hair', 'thigh', 'shin', 'arm', 'sign', 'phone'];
      NEW:
        var PARTS = ['torso', 'head', 'hair', 'thigh', 'shin', 'arm', 'sign', 'phone', 'billboard'];
      OLD (geometry defs, after the phone def — splice matches the torso line):
        torso: new THREE.CylinderGeometry(0.16, 0.19, 0.55, 6),
      NEW:
        torso: new THREE.CylinderGeometry(0.16, 0.19, 0.55, 6),
        billboard: new THREE.PlaneGeometry(0.55, 0.95), // PERF P1-6: far-fan impostor, 2 tris
      OLD (fan adds L71556-71561):
            add('torso', off(0, 0.28, 0), qFor(0.06, 0), s, s, s, shirt, lumT, pattern);
            add('head',  off(0, 0.72, 0.02), qYaw, s, s, s, skin, 0.9 + R()*0.2, 0);
            add('hair',  off(0, 0.75, -0.01), qFor(-0.15, 0), s, s*0.75, s, hairC, 1.0, 0);
            if (bald){ var _h = spec.hair[spec.hair.length-1]; _h.sx = 0.001; _h.sy = 0.001; _h.sz = 0.001; } // bald: shrink the hair instance to nothing
            add('thigh', off(-0.10, -0.02, 0.21), qFor(Math.PI/2, 0), s, s, s, pants, 0.9, 0);
            add('thigh', off( 0.10, -0.02, 0.21), qFor(Math.PI/2, 0), s, s, s, pants, 0.9, 0);
      NEW:
            if (!near){
              // PERF P1-6: far fan (r > 16 m) is ONE billboard quad, 2 tris,
              // shirt-atlas coloured like the torso it replaces. It bobs with
              // the same element-13 write as every other part. Near fans are
              // untouched — articulated arms, shins, signs, phones stay.
              add('billboard', off(0, 0.45, 0), qYaw, s, s, s, shirt, lumT, pattern);
            } else {
              add('torso', off(0, 0.28, 0), qFor(0.06, 0), s, s, s, shirt, lumT, pattern);
              add('head',  off(0, 0.72, 0.02), qYaw, s, s, s, skin, 0.9 + R()*0.2, 0);
              add('hair',  off(0, 0.75, -0.01), qFor(-0.15, 0), s, s*0.75, s, hairC, 1.0, 0);
              if (bald){ var _h = spec.hair[spec.hair.length-1]; _h.sx = 0.001; _h.sy = 0.001; _h.sz = 0.001; }
              add('thigh', off(-0.10, -0.02, 0.21), qFor(Math.PI/2, 0), s, s, s, pants, 0.9, 0);
              add('thigh', off( 0.10, -0.02, 0.21), qFor(Math.PI/2, 0), s, s, s, pants, 0.9, 0);
            }
      NOTE: the billboard material must use the shirt-atlas material (the
      same patchAtlasMaterial path as 'torso' at L71511) with DoubleSide, so
      the quad reads as a shirt-coloured fan from the hard cam and the
      reverse angle. The merge job wires the material in the bake step where
      the torso material is built; if that wiring is not in place, the
      billboard falls back to the plain shirt colour (still correct, just
      unpatterned) — never block the splice on it. Phone adds (L71574, 8%)
      stay for far fans: a phone on a billboard still reads at distance.
   2. TEXT EDIT B — update(): throttle bob to 30 Hz, flag uploads only when
      a write happened (OLD/NEW below; splice applies + asserts x1):
      OLD (L71717):
          for (var ui=0; ui<ims.length; ui++){ if (ims[ui].__vis !== false) ims[ui].instanceMatrix.needsUpdate = true; }
      NEW:
          // PERF P1-6: bob writes run at 30 Hz (every other frame — same rate
          // the arms already use) and a bank is only flagged when a write
          // actually landed in it this frame. Bob at 60 Hz is invisible at
          // crowd distance; the upload every frame was not.
          var _wrote = (_frame % 2 === 0);
          for (var ui=0; ui<ims.length; ui++){ if (_wrote && ims[ui].__vis !== false) ims[ui].instanceMatrix.needsUpdate = true; }
      AND gate the bob write loop itself on the same 30 Hz flag: in update(),
      the per-fan bob section (L71686-71697, `var dy = Math.sin(...)` through
      the parts loop) runs only when (_frame % 2 === 0). The splice applies
      this as edit P16-bob-wrap (wrapping the parts loop in
      `if (armsThisFrame){ ... }` — armsThisFrame IS (_frame % 2 === 0),
      defined just above the fan loop) and asserts x1 — it is NOT a manual
      step anymore (staging lane, 2026-11-23: the section spans two loop
      levels but the exact-string edit matches it x1 in the anim-live
      engine, proven by the splice run).
   3. SPLICE this fragment (marker <!-- BANNON · PERF_P16 -->): projection
      + status only (build/update are brick-inner and cannot be patched from
      outside; window.BANNON_CROWD_2K._debug.getFans() is the read hook).
   TARGET: low crowd 203,355 -> ~58,720 tris with impostors (295 near x 186
   + 1,205 far x 2 + ~120 phones x 12; the fans-plan ~56,550 counts before
   phones). Census crowd group ~30k with impostors at the P1-6 target is
   NOT claimed here — the record's ~56,550 is the honest number before phones.
   PROOF: test file (projection math) + crowd harness crowd.tris + fresh
   phone_play census + wide-shot look-check (impostors must not read as
   flat cards; bowl must not look empty).
   ========================================================================== */
(function(){
'use strict';
/* Measured with the live vendored THREE r128 (lane B §0). */
var TRIS = { torso:24, head:36, hair:30, thigh:16, shin:16, arm:16, sign:2, phone:12,
  farFan:122, nearFan:186, billboard:2 };
var NEAR_R = 16;

/* Pure decision logic (headless-testable). */
function fanTris(kind){ return TRIS[kind] || 0; }
function projectedCrowd(nearCount, farCount, phoneCount){
  var before = nearCount * TRIS.nearFan + farCount * TRIS.farFan + (phoneCount || 0) * TRIS.phone;
  var after = nearCount * TRIS.nearFan + farCount * TRIS.billboard + (phoneCount || 0) * TRIS.phone;
  return { before:before, after:after, saved:before - after, near:nearCount, far:farCount };
}
function shouldWriteBob(frame){ return (frame % 2) === 0; } /* 30 Hz bob */
function isFarFan(rWorld){ return rWorld > NEAR_R; }

/* Runtime status via the crowd brick's own debug hook. Never mutates. */
function status(){
  try{
    var C = (typeof window !== 'undefined') ? window.BANNON_CROWD_2K : null;
    if (!C || !C._debug || typeof C._debug.getFans !== 'function') return { ok:false, reason:'BANNON_CROWD_2K._debug.getFans not available' };
    var fans = C._debug.getFans() || [];
    var near = fans.filter(function(f){ return f.near; }).length;
    var far = fans.length - near;
    var phones = fans.filter(function(f){ return f.parts && f.parts.phone && f.parts.phone.length; }).length;
    var proj = projectedCrowd(near, far, phones);
    return { ok:true, fans:fans.length, near:near, far:far, phones:phones,
      projected:proj, billboardsLive: fans.some(function(f){ return !f.near && f.parts && f.parts.billboard; }) };
  }catch(e){ return { ok:false, reason:String(e && e.message) }; }
}

var API = { version:'1.0.0', TRIS:TRIS, NEAR_R:NEAR_R, fanTris:fanTris,
  projectedCrowd:projectedCrowd, shouldWriteBob:shouldWriteBob, isFarFan:isFarFan, status:status };
if (typeof window !== 'undefined') window.BANNON_PERF_FIX_P16 = API;
if (typeof module !== 'undefined' && module.exports) module.exports = API;
})();
