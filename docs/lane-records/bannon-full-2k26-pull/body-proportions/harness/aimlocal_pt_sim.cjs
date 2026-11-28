// Verify the PARALLEL-TRANSPORT aim (the planned _aimLocal replacement) is
// continuous on the same sweeps where _aimLocal jumps 29-179 deg.
// PT aim: the frame's up is carried from the previous frame (projected onto
// the plane perpendicular to the new target dir), never chosen by a discrete
// least-parallel-axis switch. Rest frame shares the same up, as in _aimLocal.
const THREE = require('/home/hatch/workspace/bannon-full-2k26-pull/body-proportions/local-deploy/bannon-v3/assets/vendor/three.min.js');

const _rbR=new THREE.Vector3(),_rbU=new THREE.Vector3(),_rbF=new THREE.Vector3(),
      _tbR=new THREE.Vector3(),_tbU=new THREE.Vector3(),_tbF=new THREE.Vector3(),
      _upH=new THREE.Vector3(),_rbM=new THREE.Matrix4(),_tbM=new THREE.Matrix4(),
      _rq0=new THREE.Quaternion(),_tq0=new THREE.Quaternion();
function _aimLocalPT(localFwd, targetLocalDir, st, outQ){
  // st = { up: THREE.Vector3, init: bool } — per-bone persistent state.
  _tbF.copy(targetLocalDir); if(_tbF.lengthSq()<1e-9){ outQ.identity(); return outQ; } _tbF.normalize();
  _rbF.copy(localFwd).normalize();
  if(!st.init){
    // Seed: the world axis least parallel to the TARGET dir, skipping any axis
    // near-parallel to the REST fwd (else the rest frame is degenerate at init).
    var _ax=[new THREE.Vector3(1,0,0),new THREE.Vector3(0,1,0),new THREE.Vector3(0,0,1)];
    _ax.sort(function(a,b){ return Math.abs(a.dot(_tbF))-Math.abs(b.dot(_tbF)); });
    st.up.copy(_ax[0]);
    if(Math.abs(st.up.dot(_rbF))>0.9) st.up.copy(_ax[1]);
    if(Math.abs(st.up.dot(_rbF))>0.9) st.up.copy(_ax[2]);
    st.init=true;
  }
  // UNIFIED projection: the seed AND the carried up go through the same
  // project-perpendicular-to-target step before the frames are built, so
  // frame 0 and frame 1 use identical code paths (an earlier version
  // projected only the carried up, and frame 0 -> 1 jumped ~20 deg).
  _upH.copy(st.up).addScaledVector(_tbF, -st.up.dot(_tbF));
  if(_upH.lengthSq()<1e-6){ // up nearly parallel to target — reseed (rare, 1 frame)
    const ax=Math.abs(_tbF.x),ay=Math.abs(_tbF.y),az=Math.abs(_tbF.z);
    if(ay<=ax&&ay<=az) _upH.set(0,1,0); else if(az<=ax&&az<=ay) _upH.set(0,0,1); else _upH.set(1,0,0);
  }
  _upH.normalize();
  _tbR.crossVectors(_upH,_tbF); if(_tbR.lengthSq()<1e-6){ _upH.set(1,0,0); _tbR.crossVectors(_upH,_tbF); } _tbR.normalize(); _tbU.crossVectors(_tbF,_tbR);
  _rbR.crossVectors(_upH,_rbF); if(_rbR.lengthSq()<1e-6){ _upH.set(1,0,0); _rbR.crossVectors(_upH,_rbF); } _rbR.normalize(); _rbU.crossVectors(_rbF,_rbR);
  _tbM.makeBasis(_tbR,_tbU,_tbF); _rbM.makeBasis(_rbR,_rbU,_rbF);
  _tq0.setFromRotationMatrix(_tbM); _rq0.setFromRotationMatrix(_rbM);
  outQ.copy(_tq0).multiply(_rq0.invert());
  st.up.copy(_tbU); // carry the TARGET frame's up forward
  return outQ;
}
function angBetween(q1,q2){
  let d = q1.x*q2.x+q1.y*q2.y+q1.z*q2.z+q1.w*q2.w;
  d = Math.min(1, Math.abs(d));
  return 2*Math.acos(d)*180/Math.PI;
}
const rests = [
  { name: 'arm-down (-Y)', v: new THREE.Vector3(0,-1,0) },
  { name: 'arm-out (-X)', v: new THREE.Vector3(-1,0,0) },
  { name: 'spine (+Y)', v: new THREE.Vector3(0,1,0) },
];
for (const r of rests){
  const qPrev = new THREE.Quaternion(), qNow = new THREE.Quaternion();
  const st = { up: new THREE.Vector3(), init: false };
  let maxJump = 0, maxAt = -1, jumps = [];
  const N = 720;
  const axis = new THREE.Vector3(0.3,0.8,0.5).normalize();
  const base = r.v.clone().normalize();
  const perp = new THREE.Vector3().crossVectors(axis, base).normalize();
  const perp2 = new THREE.Vector3().crossVectors(base, perp).normalize();
  let first = true;
  for (let i = 0; i <= N; i++){
    const th = (i/N)*Math.PI*2;
    const dir = base.clone().multiplyScalar(Math.cos(0.96))
      .addScaledVector(perp, Math.sin(0.96)*Math.cos(th))
      .addScaledVector(perp2, Math.sin(0.96)*Math.sin(th)).normalize();
    _aimLocalPT(r.v, dir, st, qNow);
    if (!first){
      const j = angBetween(qPrev, qNow);
      if (j > maxJump){ maxJump = j; maxAt = i; }
      if (j > 5) jumps.push({ i, deg: +j.toFixed(1) });
    }
    qPrev.copy(qNow); first = false;
  }
  console.log('PT ' + r.name + ': max single-step jump = ' + maxJump.toFixed(3) + ' deg at step ' + maxAt + '; jumps>5deg: ' + jumps.length);
}
console.log('--- straight sweep Y->Z (PT) ---');
{
  const rest = new THREE.Vector3(0,-1,0);
  const st = { up: new THREE.Vector3(), init: false };
  const qPrev = new THREE.Quaternion(), qNow = new THREE.Quaternion();
  let maxJump = 0, maxAt = -1;
  const N = 200;
  let first = true;
  for (let i = 0; i <= N; i++){
    const t = i/N;
    const dir = new THREE.Vector3(0.05, 1-t, t).normalize();
    _aimLocalPT(rest, dir, st, qNow);
    if (!first){
      const j = angBetween(qPrev, qNow);
      if (j > maxJump){ maxJump = j; maxAt = i; }
    }
    qPrev.copy(qNow); first = false;
  }
  console.log('PT max single-step jump = ' + maxJump.toFixed(3) + ' deg at step ' + maxAt + '/200 (old code: 179.82 at step 11)');
}
// Roll-drift check: after a full closed sweep, how far is the final quat from
// the initial quat? (Parallel transport accumulates holonomy on closed loops;
// for limb motion this must stay small.)
console.log('--- closed-loop roll drift (PT) ---');
{
  const rest = new THREE.Vector3(0,-1,0);
  const st = { up: new THREE.Vector3(), init: false };
  const q0 = new THREE.Quaternion(), qN = new THREE.Quaternion();
  const N = 720;
  const axis = new THREE.Vector3(0.3,0.8,0.5).normalize();
  const base = rest.clone().normalize();
  const perp = new THREE.Vector3().crossVectors(axis, base).normalize();
  const perp2 = new THREE.Vector3().crossVectors(base, perp).normalize();
  for (let i = 0; i <= N; i++){
    const th = (i/N)*Math.PI*2;
    const dir = base.clone().multiplyScalar(Math.cos(0.96))
      .addScaledVector(perp, Math.sin(0.96)*Math.cos(th))
      .addScaledVector(perp2, Math.sin(0.96)*Math.sin(th)).normalize();
    _aimLocalPT(rest, dir, st, qN);
    if (i === 0) q0.copy(qN);
  }
  console.log('closed-loop drift after 1 full revolution: ' + angBetween(q0, qN).toFixed(2) + ' deg (same start/end direction)');
}
