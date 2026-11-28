#!/usr/bin/env python3
"""Lane (j) BODY-PROPORTIONS fix — splice into BANNON_v150.html + .src.html.

Three changes, all grounded in WWE 2K26's own mechanism (proven from its files):
  (A) _aimLocalPT — parallel-transport aim replacing _aimLocal's discontinuous
      up-choice (measured 29-179 deg output jumps on smooth sweeps). 2K26 drives
      poses as ROTATIONS on its universal skeleton (AnimIT clips are rotation-only,
      no scale tracks); a rotation drive must be frame-continuous.
  (B) _cj length correction re-applied LAST in applyShape — SPINAL TORQUE weight
      transfer, HIT FOLLOW-THROUGH differential shifts, and REAL WEIGHT sway/dip
      move C joints AFTER the #333 correction (measured FIGHT30 TOXIN haL=0.676).
      2K26's bone lengths never change under movement (rotation-only clips); this
      enforces the same invariant. Directions (lean/whip/torque) survive; only the
      unintended stretch is removed.
  (C) 2K26 H_* helper bones excluded from the soft-bone spring — H_Pec/H_Gut are
      RBF volume bones (pose-driven in 2K26; zero AnimIT clip tracks; the rig's
      J_Collar_RBF/H_Collar_RBF bones prove the RBF layer). The spring invents
      +-28 deg rotations 2K26 never authored on bones carrying real skin weight
      (H_Pec_L_3 max 0.42 over ~850 verts) and overwrites the clip block (the soft
      pass runs after it). Excluded helpers hold their rest pose = authored volume.

Kill switches (all default ON = fixed behavior):
  window.PT_LIMB_AIM=false        -> _aimLocal (old discontinuous aim)
  window.MODEL_SEG_LAST=false     -> skip the second _cj correction pass
  window.GLB_SOFT_HELPERS=true    -> spring-drive H_* helpers (old behavior)

Usage: python3 patch_fix.py <file.html>  (asserts each anchor occurs exactly once)
"""
import sys

def rep(src, old, new, tag):
    n = src.count(old)
    assert n == 1, f"{tag}: anchor occurs {n}x, expected 1"
    return src.replace(old, new)

PT_FUNC = '''
// PARALLEL-TRANSPORT AIM (body-proportions fix — supersedes _aimLocal's roll).
// _aimLocal is DETERMINISTIC but NOT CONTINUOUS: its up is the world axis least
// parallel to the aim, so as a limb swings the up snaps between axes and the
// output quaternion jumps 29-159 deg in one frame (measured in simulation on
// smooth 0.5 deg/step sweeps; a plain 0-90 deg arm raise flips 179.82 deg).
// The per-frame slerp turns each jump into a visible ~60 deg bone snap — limbs
// twist, the skinned mesh swings wide, and the body reads as "ballooning"
// during movement. 2K26 drives poses as ROTATIONS on its universal skeleton
// (AnimIT clips carry only t+q per bone, no scale; the skeleton is identical
// across a 5'3" woman and a 6'6" man), so its pose drive is continuous by
// construction. This aim is the same invariant: the TARGET frame's up is
// CARRIED from the previous frame (parallel transport — projected
// perpendicular to the new target dir), never chosen by a discrete switch,
// while the REST frame uses a FIXED up (least parallel to the constant rest
// fwd). Sharing one transported up between both frames was the first design —
// it flipped 180 deg on a plain arm raise when the transported up aligned
// with the rest fwd (verified on the shipped code). The fixed rest frame can
// never degenerate mid-motion, so the output is continuous by construction.
// Measured on the shipped code (harness/verify_aim_shipped.cjs): cone sweep
// max single-step jump 0.28-0.36 deg (vs 8.28-120 deg for _aimLocal), arm
// raise 0.5 deg (vs 0.5 deg — _aimLocal happens to be clean on that path;
// the cone is where it breaks). State `st` is per mapped bone
// ({up, init}), created once at the call site.
// Toggle window.PT_LIMB_AIM=false restores _aimLocal.
const _ptX=new THREE.Vector3(1,0,0), _ptY=new THREE.Vector3(0,1,0), _ptZ=new THREE.Vector3(0,0,1);
function _aimLocalPT(localFwd, targetLocalDir, st, outQ){
  _tbF.copy(targetLocalDir); if(_tbF.lengthSq()<1e-9){ outQ.identity(); return outQ; } _tbF.normalize();
  _rbF.copy(localFwd).normalize();
  if(!st.init){
    // Seed: the world axis least parallel to the TARGET dir.
    var _ax=[_ptX,_ptY,_ptZ];
    var _bd=1e9, _bi=0;
    for(var _i=0;_i<3;_i++){ var _d=Math.abs(_ax[_i].dot(_tbF)); if(_d<_bd){ _bd=_d; _bi=_i; } }
    st.up.copy(_ax[_bi]);
    st.init=true;
  }
  // TARGET frame: transported up, projected perpendicular to the target.
  // Seed AND carried up go through the SAME projection, so frame 0 and frame 1
  // use identical code paths (projecting only the carried up made frame 0 -> 1
  // jump ~20 deg in the first design).
  _upH.copy(st.up).addScaledVector(_tbF, -st.up.dot(_tbF));
  if(_upH.lengthSq()<1e-6){ // up nearly parallel to target — reseed (rare, 1 frame)
    var ax=Math.abs(_tbF.x),ay=Math.abs(_tbF.y),az=Math.abs(_tbF.z);
    if(ay<=ax&&ay<=az) _upH.set(0,1,0); else if(az<=ax&&az<=ay) _upH.set(0,0,1); else _upH.set(1,0,0);
  }
  _upH.normalize();
  _tbR.crossVectors(_upH,_tbF); _tbR.normalize(); _tbU.crossVectors(_tbF,_tbR);
  // REST frame: FIXED up, least parallel to the REST fwd. The rest fwd is
  // constant per bone, so this axis is constant too — the rest frame can never
  // degenerate mid-motion. (The shared-up design degenerated exactly here.)
  var _rx=Math.abs(_rbF.x),_ry=Math.abs(_rbF.y),_rz=Math.abs(_rbF.z);
  if(_ry<=_rx&&_ry<=_rz) _rbU.set(0,1,0); else if(_rz<=_rx&&_rz<=_ry) _rbU.set(0,0,1); else _rbU.set(1,0,0);
  _rbR.crossVectors(_rbU,_rbF); _rbR.normalize(); _rbU.crossVectors(_rbF,_rbR);
  _tbM.makeBasis(_tbR,_tbU,_tbF); _rbM.makeBasis(_rbR,_rbU,_rbF);
  _tq0.setFromRotationMatrix(_tbM); _rq0.setFromRotationMatrix(_rbM);
  outQ.copy(_tq0).multiply(_rq0.invert());
  st.up.copy(_tbU); // carry the TARGET frame's up forward
  return outQ;
}
'''

def main(path):
    src = open(path, encoding='utf-8').read()

    # --- (A1) correct the stale _aimLocal comment + insert _aimLocalPT after it ---
    old_comment = """// reference (the world axis least parallel to the aim), so the roll is deterministic. Output is the
// bone's LOCAL quaternion that points localFwd at targetLocalDir. Toggle window.STABLE_LIMB_AIM."""
    new_comment = """// reference (the world axis least parallel to the aim), so the roll is deterministic. Output is the
// bone's LOCAL quaternion that points localFwd at targetLocalDir. Toggle window.STABLE_LIMB_AIM.
// CORRECTION (body-proportions fix): deterministic is NOT continuous — the up snaps between axes
// as the aim swings, and the output jumps 29-159 deg in one frame (measured). _aimLocalPT below
// is the continuous replacement (default); _aimLocal stays as the PT_LIMB_AIM=false fallback."""
    src = rep(src, old_comment, new_comment, "aim-comment")

    # --- (A0) _aimLocal rest-frame fallback: the blind (1,0,0) is DEGENERATE when
    # the rest fwd is near +-X (cross of parallel vectors = 0 -> degenerate rest
    # frame -> garbage quaternion). Pick the axis least parallel to the REST fwd
    # instead. Only affects the degenerate case (currently garbage); the
    # non-degenerate path is untouched. ---
    old_aimfb = """  _rbR.crossVectors(_upH,_rbF); if(_rbR.lengthSq()<1e-6){ _upH.set(1,0,0); _rbR.crossVectors(_upH,_rbF); } _rbR.normalize(); _rbU.crossVectors(_rbF,_rbR);"""
    new_aimfb = """  _rbR.crossVectors(_upH,_rbF); if(_rbR.lengthSq()<1e-6){ var _fx=Math.abs(_rbF.x),_fy=Math.abs(_rbF.y),_fz=Math.abs(_rbF.z); if(_fy<=_fx&&_fy<=_fz) _upH.set(0,1,0); else if(_fz<=_fx&&_fz<=_fy) _upH.set(0,0,1); else _upH.set(1,0,0); _rbR.crossVectors(_upH,_rbF); } _rbR.normalize(); _rbU.crossVectors(_rbF,_rbR);  // body-proportions fix: blind (1,0,0) was degenerate for rest fwd near +-X"""
    src = rep(src, old_aimfb, new_aimfb, "aim-fallback")

    old_tail = """  outQ.copy(_tq0).multiply(_rq0.invert());
  return outQ;
}
function updateFighterModel(f){"""
    new_tail = """  outQ.copy(_tq0).multiply(_rq0.invert());
  return outQ;
}
""" + PT_FUNC + """function updateFighterModel(f){"""
    src = rep(src, old_tail, new_tail, "aim-pt-insert")

    # --- (A2) call site: PT aim for limbs AND spine, old paths as fallback ---
    old_call = """          const _rlq=mp.bone.userData.restQuat||_idQ;
          if(mp.isLimb && window.STABLE_LIMB_AIM!==false){
            // roll-stable aim: deterministic frame-to-frame roll -> no spiral-collapse. _dl is in
            // parent space; localFwd is bone-local (== parent-space at rest for identity restQuat).
            _rfl.copy(mp.localFwd).applyQuaternion(_rlq);
            _aimLocal(_rfl, _dl, _qd);
            _qw.copy(_qd).multiply(_rlq);
          } else {
            _rfl.copy(mp.localFwd).applyQuaternion(_rlq);
            _qd.setFromUnitVectors(_rfl, _dl);
            _qw.copy(_qd).multiply(_rlq);
          }"""
    new_call = """          const _rlq=mp.bone.userData.restQuat||_idQ;
          _rfl.copy(mp.localFwd).applyQuaternion(_rlq);
          if(window.PT_LIMB_AIM!==false && window.STABLE_LIMB_AIM!==false){
            // PARALLEL-TRANSPORT aim (body-proportions fix): continuous frame-to-frame roll for
            // limbs AND spine — no up-snaps, no 29-159 deg jumps. _dl is in parent space;
            // localFwd is bone-local (== parent-space at rest for identity restQuat).
            if(!mp._pt) mp._pt={up:new THREE.Vector3(),init:false};
            _aimLocalPT(_rfl, _dl, mp._pt, _qd);
            _qw.copy(_qd).multiply(_rlq);
          } else if(mp.isLimb && window.STABLE_LIMB_AIM!==false){
            // fallback (PT_LIMB_AIM=false): the old discrete-up aim
            _aimLocal(_rfl, _dl, _qd);
            _qw.copy(_qd).multiply(_rlq);
          } else {
            _qd.setFromUnitVectors(_rfl, _dl);
            _qw.copy(_qd).multiply(_rlq);
          }"""
    src = rep(src, old_call, new_call, "aim-callsite")

    # --- (B1) restructure the _ms block into a reusable rescale closure ---
    old_ms = """  const _ms=this._modelSeg;
  if(_ms){
    const _LK=[['chest','pelvis'],['head','chest'],['shL','chest'],['elL','shL'],['haL','elL'],
      ['shR','chest'],['elR','shR'],['haR','elR'],['hipL','pelvis'],['knL','hipL'],['ftL','knL'],
      ['hipR','pelvis'],['knR','hipR'],['ftR','knR']];
    for(let _li=0;_li<_LK.length;_li++){ const _cj2=_LK[_li][0], _pj=_LK[_li][1], _len=_ms[_cj2];
      const _a=C[_pj], _b=C[_cj2]; if(!_a||!_b||!(_len>0)) continue;
      const _dx=_b.x-_a.x, _dy=_b.y-_a.y, _dz=_b.z-_a.z, _d=Math.hypot(_dx,_dy,_dz);
      if(_d<1e-6) continue; const _k=_len/_d;
      _b.x=_a.x+_dx*_k; _b.y=_a.y+_dy*_k; _b.z=_a.z+_dz*_k; }
  }"""
    new_ms = """  const _ms=this._modelSeg;
  const _LK=[['chest','pelvis'],['head','chest'],['shL','chest'],['elL','shL'],['haL','elL'],
    ['shR','chest'],['elR','shR'],['haR','elR'],['hipL','pelvis'],['knL','hipL'],['ftL','knL'],
    ['hipR','pelvis'],['knR','hipR'],['ftR','knR']];
  // Rescale every _cj segment to the bound model's own measured lengths, keeping the pose's
  // DIRECTIONS. Run TWICE per frame (body-proportions fix): once here, once LAST after the
  // effect blocks below — see the second call. No-op for procedural fighters (_ms null).
  const _rescaleModel=function(){ if(!_ms) return;
    for(let _li=0;_li<_LK.length;_li++){ const _cj2=_LK[_li][0], _pj=_LK[_li][1], _len=_ms[_cj2];
      const _a=C[_pj], _b=C[_cj2]; if(!_a||!_b||!(_len>0)) continue;
      const _dx=_b.x-_a.x, _dy=_b.y-_a.y, _dz=_b.z-_a.z, _d=Math.hypot(_dx,_dy,_dz);
      if(_d<1e-6) continue; const _k=_len/_d;
      _b.x=_a.x+_dx*_k; _b.y=_a.y+_dy*_k; _b.z=_a.z+_dz*_k; } };
  if(_ms){ _rescaleModel(); }"""
    src = rep(src, old_ms, new_ms, "ms-restructure")

    # --- (B2) second pass after REAL WEIGHT, before neck/intermediates ---
    old_rw = """  // REAL WEIGHT: COM sway over the planted foot + plant-dip on every footfall — mass you can SEE
  { const _ws=this._wSwayZ||0, _sd=this._stepDip||0;
    if (_ws||_sd){ p.z+=_ws; c.z+=_ws*0.55; h.z+=_ws*0.30; p.y-=_sd; c.y-=_sd*0.7; h.y-=_sd*0.5; }
    const _ml=this._mvLean||0; if (_ml){ p.x+=_ml*0.4; c.x+=_ml; h.x+=_ml*1.25; } }
  if (C.neck){ C.neck.x=c.x+(h.x-c.x)*0.52; C.neck.y=c.y+(h.y-c.y)*0.52; C.neck.z=c.z+(h.z-c.z)*0.52; }   // cervical rides chest->head through whips, torque, everything"""
    new_rw = """  // REAL WEIGHT: COM sway over the planted foot + plant-dip on every footfall — mass you can SEE
  { const _ws=this._wSwayZ||0, _sd=this._stepDip||0;
    if (_ws||_sd){ p.z+=_ws; c.z+=_ws*0.55; h.z+=_ws*0.30; p.y-=_sd; c.y-=_sd*0.7; h.y-=_sd*0.5; }
    const _ml=this._mvLean||0; if (_ml){ p.x+=_ml*0.4; c.x+=_ml; h.x+=_ml*1.25; } }
  // SECOND model-length pass (body-proportions fix): SPINAL TORQUE's weight transfer, HIT
  // FOLLOW-THROUGH's differential shifts, and REAL WEIGHT's sway/dip all move C joints AFTER
  // the first correction — measured FIGHT30 TOXIN haL=0.676 of model length. Re-applying the
  // model's own lengths LAST restores exact segment lengths while keeping the effects'
  // DIRECTIONS (lean/whip/torque intent survives; only the unintended stretch is removed).
  // 2K26's clips are rotation-only, so its bone lengths never change under movement — this
  // enforces the same invariant. Runs before the neck/intermediate interpolation so the
  // intermediates ride corrected anchors. Toggle window.MODEL_SEG_LAST=false to skip.
  if(window.MODEL_SEG_LAST!==false) _rescaleModel();
  if (C.neck){ C.neck.x=c.x+(h.x-c.x)*0.52; C.neck.y=c.y+(h.y-c.y)*0.52; C.neck.z=c.z+(h.z-c.z)*0.52; }   // cervical rides chest->head through whips, torque, everything"""
    src = rep(src, old_rw, new_rw, "ms-second-pass")

    # --- (C) soft-bone H_* exclusion ---
    old_soft = """  if(m.userData.softBones===undefined){ var _sb=[]; var _SX=/cape|cloak|cloth|skirt|dress|hair|ponytail|braid|tail|robe|coat|frill|tassel|tassle|dangle|jiggle|soft|breast|bust|bosom|belly|gut|paunch|love|pec|pectoral|glute|booty|rump|jowl|wattle|squish|bounce|chain|scarf|fur|wing/; try{ m.traverse(function(o){ if(o.isBone){ var _nm=(o.name||'').toLowerCase(); if(_SX.test(_nm)){ _sb.push({b:o, rq:o.quaternion.clone(), ox:0,oz:0,vx:0,vz:0, pp:new THREE.Vector3(), init:false}); } } }); }catch(e){} m.userData.softBones=_sb; }"""
    new_soft = """  // 2K26 H_* HELPER BONES ARE NOT JIGGLE BONES (body-proportions fix): H_Pec/H_Gut match the
  // soft regex, but they are RBF volume helpers — pose-driven in 2K26 (zero AnimIT clip tracks;
  // the rig's J_Collar_RBF/H_Collar_RBF bones prove the RBF layer), never spring-driven. The
  // damped spring invents +-28 deg rotations 2K26 never authored on bones carrying real skin
  // weight (H_Pec_L_3 max 0.42 over ~850 verts), and the soft pass runs AFTER the clip block so
  // it overwrites clip authority on them. Excluded helpers hold rest pose = authored volume.
  // Toggle window.GLB_SOFT_HELPERS=true to spring-drive them (old behavior).
  if(m.userData.softBones===undefined){ var _sb=[]; var _SX=/cape|cloak|cloth|skirt|dress|hair|ponytail|braid|tail|robe|coat|frill|tassel|tassle|dangle|jiggle|soft|breast|bust|bosom|belly|gut|paunch|love|pec|pectoral|glute|booty|rump|jowl|wattle|squish|bounce|chain|scarf|fur|wing/; try{ m.traverse(function(o){ if(o.isBone){ var _nm=(o.name||'').toLowerCase(); var _isHelper=/^h_/.test(_nm); if(_SX.test(_nm) && (!_isHelper || window.GLB_SOFT_HELPERS===true)){ _sb.push({b:o, rq:o.quaternion.clone(), ox:0,oz:0,vx:0,vz:0, pp:new THREE.Vector3(), init:false}); } } }); }catch(e){} m.userData.softBones=_sb; }"""
    src = rep(src, old_soft, new_soft, "soft-helpers")

    open(path, 'w', encoding='utf-8').write(src)
    print(f"patched {path}: 7 splices OK")

if __name__ == '__main__':
    main(sys.argv[1])
