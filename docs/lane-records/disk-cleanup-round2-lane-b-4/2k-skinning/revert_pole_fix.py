#!/usr/bin/env python3
"""Revert the POLE retarget (edits 2-5 of apply_engine_fix.py) from both HTMLs.

Why: the pole fix did NOT validate. Replica measurements (retarget_replica_pole.cjs,
stance-noshoulder + blended pole):
  * Held poses: baseline static twist is small (guard forearms ~0-5 deg) and the
    Blender renders confirm NO visible defect at held poses; the pole produces no
    visible improvement (render_guard_pole_front.png vs render_guard_front.png,
    render_gore45_pole_34.png vs render_gore45_34.png — nearly identical).
  * Gore sweep: the pole made XvsFwd jumps WORSE (LeftForeArm 13.8 -> 24.2 deg,
    LeftHand 13.7 -> 27.7 deg) instead of killing the roll snaps.
  * Gore right arm twist explodes 41 -> 86-104 deg with the pole (even blended).
  * FIX_DESIGN.md's calibration has two proven flaws: the degenerate-bind fallback
    pole is arbitrary (~42 deg off anatomical), and the shoulder pole is
    geometrically wrong (shoulder aim dir is near-parallel to the arm pole).
The pole work lives in the workdir (replica + renders + diagnosis) for a
follow-up; the real _aimLocal defect is the DYNAMIC snapping, which needs a
different fix (temporal roll filter or proper IK), not a per-frame pole.

KEPT: the 2K bone mapping (BONE_MAP_EXACT J_ candidates + comment) — proven:
2K-rig models matched ZERO bones and held bind pose as frozen statues.
"""
import sys

FILES = [
    "/home/hatch/workspace/bannon-2k-skinning/BANNON_v150.web-upgrade.html",
    "/home/hatch/workspace/bannon-2k-skinning/BANNON_v150.src.web-upgrade.html",
]

# --- Revert edit 2: pole temps ---
TEMPS_NEW = """
const _plA=new THREE.Vector3(), _plB=new THREE.Vector3(), _plN=new THREE.Vector3(), _plP=new THREE.Vector3(); // pole-fix temps (see _aimPole)"""

# --- Revert edit 3: _aimPole helper (whole block) ---
AIMPOLE_BLOCK = """// POLE-AWARE LIMB AIM (BANNON_POLE_RETARGET, default ON — fixes the twist _aimLocal cannot see):
// _aimLocal builds rest/target frames sharing one up reference (the world axis least parallel to
// the aim), so the roll about the aim axis is arbitrary — measured +97..+130 deg on guard forearms
// and hands (see ~/workspace/bannon-rigfix/analysis/DIAGNOSIS.md). _aimPole instead pins the roll
// to the limb's BEND PLANE: restPole is the bend-plane normal at bind (calibrated per chain), and
// targetPole is the same normal computed from the physics skeleton's S/E/W joints this frame.
// When the limb is straight (no bend plane yet) the caller passes restPole as targetPole, which
// keeps the rest roll. Toggle window.BANNON_POLE_RETARGET=false to restore _aimLocal.
const _apF=new THREE.Vector3(), _apP=new THREE.Vector3(), _apR=new THREE.Vector3(),
      _apM=new THREE.Matrix4(), _apQ=new THREE.Quaternion();
function _aimPole(restFwd, targetDir, restPole, targetPole, outQ){
  _apF.copy(targetDir).normalize();
  _apR.crossVectors(targetPole, _apF);
  if(_apR.lengthSq()<1e-6){
    // Pole parallel to the aim (only when a straight limb has rotated far from rest): fall back
    // to the world axis least parallel to the aim, the _aimLocal rule — deterministic, never NaN.
    const ax=Math.abs(_apF.x),ay=Math.abs(_apF.y),az=Math.abs(_apF.z);
    if(ay<=ax&&ay<=az) _apP.set(0,1,0); else if(az<=ax&&az<=ay) _apP.set(0,0,1); else _apP.set(1,0,0);
    _apR.crossVectors(_apP,_apF);
  }
  _apR.normalize(); _apP.crossVectors(_apF, _apR);
  _apM.makeBasis(_apR, _apP, _apF);
  _apQ.setFromRotationMatrix(_apM);                  // target frame
  _apF.copy(restFwd).normalize();
  _apR.crossVectors(restPole, _apF).normalize();     // rest pole is perpendicular to rest fwd by construction
  _apP.crossVectors(_apF, _apR);
  _apM.makeBasis(_apR, _apP, _apF);
  outQ.copy(_apQ);                                    // out = targetFrame * restFrame^-1
  _apQ.setFromRotationMatrix(_apM).invert();
  outQ.multiply(_apQ);
  return outQ;
}
"""

# --- Revert edit 4: bind-time calibration (whole block) ---
CAL_BLOCK = """
      // POLE CALIBRATION (BANNON_POLE_RETARGET): for each limb chain, compute the bend-plane
      // normal at bind (rest) and store it per bone in that bone's PARENT space, plus the
      // physics-joint chain the loop uses to recompute the plane every frame. Runs once per
      // model at bind; chains with a missing entry or no child-defined axis are skipped (those
      // bones keep _aimLocal). See ~/workspace/bannon-rigfix/analysis/FIX_DESIGN.md.
      try{
        const _bySeg={}; for(const _mp of mapped){ if(_mp.fromJ && _mp.toJ) _bySeg[_mp.fromJ+'>'+_mp.toJ]=_mp; }
        const _chains=[
          {up:_bySeg['shL>elL'], fore:_bySeg['elL>haL'], shoulder:_bySeg['chest>shL'], hand:_bySeg['wrL>haL'], joints:['shL','elL','haL']},
          {up:_bySeg['shR>elR'], fore:_bySeg['elR>haR'], shoulder:_bySeg['chest>shR'], hand:_bySeg['wrR>haR'], joints:['shR','elR','haR']},
          {up:_bySeg['hipL>knL'], fore:_bySeg['knL>ftL'], foot:_bySeg['ankL>ftL'], joints:['hipL','knL','ftL']},
          {up:_bySeg['hipR>knR'], fore:_bySeg['knR>ftR'], foot:_bySeg['ankR>ftR'], joints:['hipR','knR','ftR']}
        ];
        for(const _c of _chains){
          if(!_c.up || !_c.fore) continue;
          const _ru=_c.up.bone.userData.restQuat, _rf=_c.fore.bone.userData.restQuat;
          if(!_ru || !_rf || !_c.up.localFwd || !_c.fore.localFwd) continue;
          // rest fwd of upper + fore, both in the UPPER's parent space
          const _fu=new THREE.Vector3().copy(_c.up.localFwd).applyQuaternion(_ru);
          const _ff=new THREE.Vector3().copy(_c.fore.localFwd).applyQuaternion(_rf).applyQuaternion(_ru);
          const _n=new THREE.Vector3().crossVectors(_fu,_ff);
          if(_n.lengthSq()<1e-6){
            // degenerate bind (upper and fore collinear — a straight-limbed bind): pick any axis
            // perpendicular to the upper's rest fwd so the pole still pins the roll
            const _ax=new THREE.Vector3(1,0,0).applyQuaternion(_ru);
            _n.crossVectors(_fu,_ax);
            if(_n.lengthSq()<1e-6){ _ax.set(0,0,1).applyQuaternion(_ru); _n.crossVectors(_fu,_ax); }
            if(_n.lengthSq()<1e-6) continue;
          }
          _n.normalize();
          // walk the pole into each bone's parent space (rest quats are bind-time constants)
          _c.up.poleRest=_n.clone(); _c.up.chain=_c.joints;
          const _iu=_ru.clone().invert();
          _c.fore.poleRest=_n.clone().applyQuaternion(_iu); _c.fore.chain=_c.joints;
          if(_c.shoulder && _c.shoulder.bone.userData.restQuat){
            _c.shoulder.poleRest=_n.clone().applyQuaternion(_c.shoulder.bone.userData.restQuat);
            _c.shoulder.chain=_c.joints;
          }
          if(_c.hand){
            const _if=_rf.clone().invert();
            _c.hand.poleRest=_n.clone().applyQuaternion(_iu).applyQuaternion(_if); _c.hand.chain=_c.joints;
          }
          if(_c.foot){
            const _if=_rf.clone().invert();
            _c.foot.poleRest=_n.clone().applyQuaternion(_iu).applyQuaternion(_if); _c.foot.chain=_c.joints;
          }
        }
      }catch(_pe){ if(window.__PL_POLE_ERR) window.__PL_POLE_ERR(_pe); }"""

# --- Revert edit 5: loop change (restore the original limb branch) ---
LOOP_NEW = """          if(mp.isLimb && window.STABLE_LIMB_AIM!==false){
            // roll-stable aim: deterministic frame-to-frame roll -> no spiral-collapse. _dl is in
            // parent space; localFwd is bone-local (== parent-space at rest for identity restQuat).
            _rfl.copy(mp.localFwd).applyQuaternion(_rlq);
            if(window.BANNON_POLE_RETARGET!==false && mp.chain && mp.poleRest){
              // POLE-AWARE AIM: pin the roll to the limb's bend plane (S/E/W joints), not to an
              // arbitrary world axis — this is what kills the +97..+130 deg guard twist _aimLocal
              // produces. Straight limb (no bend plane yet): aim at the rest pole, keeping rest roll.
              const _s=f.worldJoint(mp.chain[0]), _e=f.worldJoint(mp.chain[1]), _w=f.worldJoint(mp.chain[2]);
              _plA.set(_e.x-_s.x,_e.y-_s.y,_e.z-_s.z); _plB.set(_w.x-_s.x,_w.y-_s.y,_w.z-_s.z);
              _plN.crossVectors(_plA,_plB);
              if(_plN.lengthSq()<0.0025){ _aimPole(_rfl, _dl, mp.poleRest, mp.poleRest, _qd); }
              else { _plN.normalize(); if(par) _plP.copy(_plN).applyQuaternion(_invP); else _plP.copy(_plN); _aimPole(_rfl, _dl, mp.poleRest, _plP, _qd); }
            } else {
              _aimLocal(_rfl, _dl, _qd);
            }
            _qw.copy(_qd).multiply(_rlq);
          } else {"""
LOOP_ORIG = """          if(mp.isLimb && window.STABLE_LIMB_AIM!==false){
            // roll-stable aim: deterministic frame-to-frame roll -> no spiral-collapse. _dl is in
            // parent space; localFwd is bone-local (== parent-space at rest for identity restQuat).
            _rfl.copy(mp.localFwd).applyQuaternion(_rlq);
            _aimLocal(_rfl, _dl, _qd);
            _qw.copy(_qd).multiply(_rlq);
          } else {"""


def remove_once(text, old, label, path):
    n = text.count(old)
    if n != 1:
        print(f"ABORT: {label} in {path}: count {n} (expected 1)")
        sys.exit(1)
    return text.replace(old, "", 1)


def main():
    for path in FILES:
        text = open(path, encoding="utf-8").read()
        text = remove_once(text, TEMPS_NEW, "TEMPS", path)
        text = remove_once(text, AIMPOLE_BLOCK, "AIMPOLE", path)
        text = remove_once(text, CAL_BLOCK, "CALIBRATION", path)
        n = text.count(LOOP_NEW)
        if n != 1:
            print(f"ABORT: LOOP in {path}: count {n} (expected 1)")
            sys.exit(1)
        text = text.replace(LOOP_NEW, LOOP_ORIG, 1)
        # verify: no pole traces left, 2K mapping still present
        for bad in ("_aimPole", "POLE_RETARGET", "poleRest", "_plA", "_apF"):
            assert bad not in text, f"{bad} still in {path}"
        for good in ("J_Shoulder_L", "J_Clavicle_L", "BANNON_2K_RIG_MAP"):
            assert good in text, f"{good} missing from {path}"
        open(path, "w", encoding="utf-8").write(text)
        print(f"OK (pole reverted, 2K map kept): {path} ({len(text)} bytes)")


if __name__ == "__main__":
    main()
