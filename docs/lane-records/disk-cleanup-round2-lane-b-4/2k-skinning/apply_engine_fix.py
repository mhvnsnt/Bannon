#!/usr/bin/env python3
"""Apply the 2K skinning engine fix to BOTH BANNON_v150.html and .src.html identically.

Fixes (see ~/workspace/bannon-rigfix/analysis/FIX_DESIGN.md + the skinning diagnosis):
  1. _aimPole: pole-aware limb aim (bend-plane roll) — kills the +97..+130 deg guard twist.
  2. Bind-time pole calibration per limb chain (rest pole in each bone's parent space).
  3. Loop change: limb branch uses _aimPole when mp.chain && mp.poleRest (kill switch
     window.BANNON_POLE_RETARGET=false restores _aimLocal).
  4. 2K rig mapping: J_ candidates appended to every BONE_MAP_EXACT entry (2K models
     previously matched ZERO bones and held bind pose as frozen statues).

Every anchor is asserted count==1 in each file before replacing; any mismatch aborts
without writing. Run: python3 apply_engine_fix.py
"""
import sys

FILES = [
    "/home/hatch/workspace/bannon-2k-skinning/BANNON_v150.web-upgrade.html",
    "/home/hatch/workspace/bannon-2k-skinning/BANNON_v150.src.web-upgrade.html",
]

# --- Edit 1: 2K candidates in BONE_MAP_EXACT (candidate-array literals, each unique) ---
MAP_2K = [
    ("['mixamorigLeftShoulder','LeftShoulder','shoulder_l','clavicle_l','L_Clavicle']",
     "['mixamorigLeftShoulder','LeftShoulder','shoulder_l','clavicle_l','L_Clavicle','J_Clavicle_L']"),
    ("['mixamorigRightShoulder','RightShoulder','shoulder_r','clavicle_r','R_Clavicle']",
     "['mixamorigRightShoulder','RightShoulder','shoulder_r','clavicle_r','R_Clavicle','J_Clavicle_R']"),
    ("['mixamorigLeftArm','LeftArm','upperarm_l','UpperArm_L']",
     "['mixamorigLeftArm','LeftArm','upperarm_l','UpperArm_L','J_Shoulder_L']"),
    ("['mixamorigRightArm','RightArm','upperarm_r','UpperArm_R']",
     "['mixamorigRightArm','RightArm','upperarm_r','UpperArm_R','J_Shoulder_R']"),
    ("['mixamorigLeftForeArm','LeftForeArm','lowerarm_l','ForeArm_L']",
     "['mixamorigLeftForeArm','LeftForeArm','lowerarm_l','ForeArm_L','J_Elbow_L']"),
    ("['mixamorigRightForeArm','RightForeArm','lowerarm_r','ForeArm_R']",
     "['mixamorigRightForeArm','RightForeArm','lowerarm_r','ForeArm_R','J_Elbow_R']"),
    ("['mixamorigLeftHand','LeftHand','hand_l','Hand_L']",
     "['mixamorigLeftHand','LeftHand','hand_l','Hand_L','J_Wrist_L']"),
    ("['mixamorigRightHand','RightHand','hand_r','Hand_R']",
     "['mixamorigRightHand','RightHand','hand_r','Hand_R','J_Wrist_R']"),
    ("['mixamorigLeftUpLeg','LeftUpLeg','thigh_l','UpLeg_L']",
     "['mixamorigLeftUpLeg','LeftUpLeg','thigh_l','UpLeg_L','J_Leg_L']"),
    ("['mixamorigRightUpLeg','RightUpLeg','thigh_r','UpLeg_R']",
     "['mixamorigRightUpLeg','RightUpLeg','thigh_r','UpLeg_R','J_Leg_R']"),
    ("['mixamorigLeftLeg','LeftLeg','calf_l','Leg_L']",
     "['mixamorigLeftLeg','LeftLeg','calf_l','Leg_L','J_Knee_L']"),
    ("['mixamorigRightLeg','RightLeg','calf_r','Leg_R']",
     "['mixamorigRightLeg','RightLeg','calf_r','Leg_R','J_Knee_R']"),
    ("['mixamorigLeftFoot','LeftFoot','foot_l','Foot_L']",
     "['mixamorigLeftFoot','LeftFoot','foot_l','Foot_L','J_Foot_L']"),
    ("['mixamorigRightFoot','RightFoot','foot_r','Foot_R']",
     "['mixamorigRightFoot','RightFoot','foot_r','Foot_R','J_Foot_R']"),
    ("['mixamorigSpine','Spine','spine_01']",
     "['mixamorigSpine','Spine','spine_01','J_Spine1']"),
    ("['mixamorigSpine1','Spine1','spine_02']",
     "['mixamorigSpine1','Spine1','spine_02','J_Spine2']"),
    ("['mixamorigSpine2','Spine2','spine_03','Chest']",
     "['mixamorigSpine2','Spine2','spine_03','Chest','J_Chest']"),
    ("['mixamorigNeck','Neck','neck_01']",
     "['mixamorigNeck','Neck','neck_01','J_Neck']"),
    ("['mixamorigHead','Head','head_01']",
     "['mixamorigHead','Head','head_01','J_Head']"),
]

MAP_COMMENT = """// 2K RIG (BANNON_2K_RIG_MAP): the converted WWE 2K26 models ride the 175-joint universal rig with
// J_ names (J_Shoulder_L, J_Elbow_L, ...). Each entry's candidate list ends with its 2K bone, so the
// same retarget drives 2K models and Mixamo models — before this, a 2K model matched ZERO bones and
// held its bind pose as a frozen statue while the physics skeleton moved. The 2K spine maps
// J_Spine1->Spine, J_Spine2->Spine1, J_Chest->Spine2 (PR #217's retarget map).
"""

# --- Edit 2: pole temps (after the loop-temp consts) ---
TEMPS_ANCHOR = """const _mUp=new THREE.Vector3(0,1,0), _mDir=new THREE.Vector3(), _mQ=new THREE.Quaternion(), _mPQ=new THREE.Quaternion();
const _invP=new THREE.Quaternion(), _dl=new THREE.Vector3(), _rfl=new THREE.Vector3(), _qd=new THREE.Quaternion(), _qw=new THREE.Quaternion(), _idQ=new THREE.Quaternion();"""
TEMPS_NEW = TEMPS_ANCHOR + """
const _plA=new THREE.Vector3(), _plB=new THREE.Vector3(), _plN=new THREE.Vector3(), _plP=new THREE.Vector3(); // pole-fix temps (see _aimPole)"""

# --- Edit 3: _aimPole helper (after _aimLocal, before updateFighterModel) ---
AIMPOLE_ANCHOR = """  outQ.copy(_tq0).multiply(_rq0.invert());
  return outQ;
}
function updateFighterModel(f){"""
AIMPOLE_NEW = """  outQ.copy(_tq0).multiply(_rq0.invert());
  return outQ;
}
// POLE-AWARE LIMB AIM (BANNON_POLE_RETARGET, default ON — fixes the twist _aimLocal cannot see):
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
function updateFighterModel(f){"""

# --- Edit 4: bind-time pole calibration (after the restQuat capture line) ---
CAL_ANCHOR = """      for(var _bk in bones){ bones[_bk].userData.restQuat=bones[_bk].quaternion.clone(); bones[_bk].userData.restScale=bones[_bk].scale.clone(); }"""
CAL_NEW = CAL_ANCHOR + """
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

# --- Edit 5: loop change (limb branch uses _aimPole when calibrated) ---
LOOP_ANCHOR = """          if(mp.isLimb && window.STABLE_LIMB_AIM!==false){
            // roll-stable aim: deterministic frame-to-frame roll -> no spiral-collapse. _dl is in
            // parent space; localFwd is bone-local (== parent-space at rest for identity restQuat).
            _rfl.copy(mp.localFwd).applyQuaternion(_rlq);
            _aimLocal(_rfl, _dl, _qd);
            _qw.copy(_qd).multiply(_rlq);
          } else {"""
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


def replace_once(text, old, new, label, path):
    n = text.count(old)
    if n != 1:
        print(f"ABORT: {label} in {path}: anchor count {n} (expected 1)")
        sys.exit(1)
    return text.replace(old, new, 1)


def main():
    for path in FILES:
        text = open(path, encoding="utf-8").read()
        # Edit 1a: comment above BONE_MAP_EXACT
        text = replace_once(text, "const BONE_MAP_EXACT = [",
                            MAP_COMMENT + "const BONE_MAP_EXACT = [",
                            "MAP_COMMENT", path)
        # Edit 1b: 2K candidates
        for i, (old, new) in enumerate(MAP_2K):
            text = replace_once(text, old, new, f"MAP_2K[{i}]", path)
        # Edit 2: pole temps
        text = replace_once(text, TEMPS_ANCHOR, TEMPS_NEW, "TEMPS", path)
        # Edit 3: _aimPole helper
        text = replace_once(text, AIMPOLE_ANCHOR, AIMPOLE_NEW, "AIMPOLE", path)
        # Edit 4: bind-time calibration
        text = replace_once(text, CAL_ANCHOR, CAL_NEW, "CALIBRATION", path)
        # Edit 5: loop change
        text = replace_once(text, LOOP_ANCHOR, LOOP_NEW, "LOOP", path)
        open(path, "w", encoding="utf-8").write(text)
        print(f"OK: {path} ({len(text)} bytes)")


if __name__ == "__main__":
    main()
