// Simulate _aimLocal (copied verbatim from BANNON_v150.src.html ~19247)
// over a smooth target-direction sweep and measure output-quaternion jumps.
// Proves/disproves the roll-discontinuity hypothesis for dynamic ballooning.
const THREE = require('/home/hatch/workspace/bannon-full-2k26-pull/body-proportions/local-deploy/bannon-v3/assets/vendor/three.min.js');

const _rbR=new THREE.Vector3(),_rbU=new THREE.Vector3(),_rbF=new THREE.Vector3(),
      _tbR=new THREE.Vector3(),_tbU=new THREE.Vector3(),_tbF=new THREE.Vector3(),
      _upH=new THREE.Vector3(),_rbM=new THREE.Matrix4(),_tbM=new THREE.Matrix4(),
      _rq0=new THREE.Quaternion(),_tq0=new THREE.Quaternion();
function _aimLocal(localFwd, targetLocalDir, outQ){
  _tbF.copy(targetLocalDir); if(_tbF.lengthSq()<1e-9){ outQ.identity(); return outQ; } _tbF.normalize();
  _rbF.copy(localFwd).normalize();
  const ax=Math.abs(_tbF.x),ay=Math.abs(_tbF.y),az=Math.abs(_tbF.z);
  if(ay<=ax&&ay<=az) _upH.set(0,1,0); else if(az<=ax&&az<=ay) _upH.set(0,0,1); else _upH.set(1,0,0);
  _tbR.crossVectors(_upH,_tbF); if(_tbR.lengthSq()<1e-6){ _upH.set(1,0,0); _tbR.crossVectors(_upH,_tbF); } _tbR.normalize(); _tbU.crossVectors(_tbF,_tbR);
  _rbR.crossVectors(_upH,_rbF); if(_rbR.lengthSq()<1e-6){ _upH.set(1,0,0); _rbR.crossVectors(_upH,_rbF); } _rbR.normalize(); _rbU.crossVectors(_rbF,_rbR);
  _tbM.makeBasis(_tbR,_tbU,_tbF); _rbM.makeBasis(_rbR,_rbU,_rbF);
  _tq0.setFromRotationMatrix(_tbM); _rq0.setFromRotationMatrix(_rbM);
  outQ.copy(_tq0).multiply(_rq0.invert());
  return outQ;
}
function angBetween(q1,q2){ // angle in degrees between two quats
  let d = q1.x*q2.x+q1.y*q2.y+q1.z*q2.z+q1.w*q2.w;
  d = Math.min(1, Math.abs(d));
  return 2*Math.acos(d)*180/Math.PI;
}
// Rest forward for a 2K26 upper arm in bind: child (elbow) is roughly -Y from shoulder in local space.
// Use a few plausible rest axes; sweep target dir smoothly on a cone (like a walking arm swing).
const rests = [
  { name: 'arm-down (-Y)', v: new THREE.Vector3(0,-1,0) },
  { name: 'arm-out (-X)', v: new THREE.Vector3(-1,0,0) },
  { name: 'spine (+Y)', v: new THREE.Vector3(0,1,0) },
];
for (const r of rests){
  const qPrev = new THREE.Quaternion(), qNow = new THREE.Quaternion();
  let maxJump = 0, maxAt = -1, jumps = [];
  const N = 720; // 0.5-degree steps over a full circle
  // sweep: target direction rotates on a cone of 60 deg half-angle around the rest axis,
  // tilted so it crosses up-boundaries (|y|=|z| etc.) repeatedly.
  const axis = new THREE.Vector3(0.3,0.8,0.5).normalize();
  const base = r.v.clone().normalize();
  const perp = new THREE.Vector3().crossVectors(axis, base).normalize();
  const perp2 = new THREE.Vector3().crossVectors(base, perp).normalize();
  let first = true;
  for (let i = 0; i <= N; i++){
    const th = (i/N)*Math.PI*2;
    // target = base rotated by 55 deg around an axis that itself precesses -> smooth closed sweep
    const dir = base.clone().multiplyScalar(Math.cos(0.96))
      .addScaledVector(perp, Math.sin(0.96)*Math.cos(th))
      .addScaledVector(perp2, Math.sin(0.96)*Math.sin(th)).normalize();
    _aimLocal(r.v, dir, qNow);
    if (!first){
      const j = angBetween(qPrev, qNow);
      if (j > maxJump){ maxJump = j; maxAt = i; }
      if (j > 5) jumps.push({ i, deg: +j.toFixed(1) });
    }
    qPrev.copy(qNow); first = false;
  }
  console.log(r.name + ': max single-step (0.5deg sweep) output jump = ' + maxJump.toFixed(2) + ' deg at step ' + maxAt + '; jumps>5deg: ' + jumps.length + ' ' + JSON.stringify(jumps.slice(0,8)));
}
// Second test: a straight-line sweep of target direction through an up-boundary,
// e.g. target moving from mostly-Y to mostly-Z (arm swinging forward past 45 deg).
console.log('--- straight sweep Y->Z ---');
{
  const rest = new THREE.Vector3(0,-1,0);
  const qPrev = new THREE.Quaternion(), qNow = new THREE.Quaternion();
  let maxJump = 0, maxAt = -1;
  const N = 200;
  let first = true;
  for (let i = 0; i <= N; i++){
    const t = i/N; // 0..1
    const dir = new THREE.Vector3(0.05, 1-t, t).normalize(); // y falls, z rises; crosses |y|=|z| at t=0.5
    _aimLocal(rest, dir, qNow);
    if (!first){
      const j = angBetween(qPrev, qNow);
      if (j > maxJump){ maxJump = j; maxAt = i; }
    }
    qPrev.copy(qNow); first = false;
  }
  console.log('max single-step jump = ' + maxJump.toFixed(2) + ' deg at step ' + maxAt + '/200 (boundary at 100)');
}
