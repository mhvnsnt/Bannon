// Verify the SHIPPED _aimLocal / _aimLocalPT code (extracted verbatim from the
// engine files, not a reimplementation) for frame-to-frame continuity.
// Runs in Node with the real three.js vendor build — no browser, no memory
// pressure, seconds instead of 22 minutes. The in-page probe (probe_aim.cjs)
// could not complete: the environment OOM-kills/reaps Chromium mid-boot.
// Usage: node harness/verify_aim_shipped.cjs
const fs = require('fs');
const THREE = require('/home/hatch/workspace/bannon-full-2k26-pull/body-proportions/local-deploy/bannon-v3/assets/vendor/three.min.js');

// Extract a top-level function body verbatim by brace matching.
function extractFn(src, name){
  const idx = src.indexOf('function ' + name + '(');
  if (idx < 0) return null;
  const open = src.indexOf('{', idx);
  let depth = 0;
  for (let i = open; i < src.length; i++){
    if (src[i] === '{') depth++;
    else if (src[i] === '}'){ depth--; if (depth === 0) return src.slice(idx, i + 1); }
  }
  throw new Error('unbalanced braces in ' + name);
}
function angDeg(a, b){
  let d = a.x*b.x + a.y*b.y + a.z*b.z + a.w*b.w;
  d = Math.min(1, Math.abs(d));
  return 2*Math.acos(d)*180/Math.PI;
}
// Temps (identical to the engine's module temps).
const _tbF=new THREE.Vector3(), _rbF=new THREE.Vector3(), _upH=new THREE.Vector3(),
  _tbR=new THREE.Vector3(), _tbU=new THREE.Vector3(), _rbR=new THREE.Vector3(),
  _rbU=new THREE.Vector3(), _tbM=new THREE.Matrix4(), _rbM=new THREE.Matrix4(),
  _tq0=new THREE.Quaternion(), _rq0=new THREE.Quaternion();
const _ptX=new THREE.Vector3(1,0,0), _ptY=new THREE.Vector3(0,1,0), _ptZ=new THREE.Vector3(0,0,1);

function loadAim(file){
  const src = fs.readFileSync(file, 'utf8');
  const aimSrc = extractFn(src, '_aimLocal');
  const ptSrc = extractFn(src, '_aimLocalPT');
  // eval in this scope so the functions see the temps above
  const aim = eval('(' + aimSrc.replace(/^function _aimLocal/, 'function') + ')');
  const pt = ptSrc ? eval('(' + ptSrc.replace(/^function _aimLocalPT/, 'function') + ')') : null;
  return { aim, pt, aimSrc };
}
function sweep(fn, isPT, restFwd, kind){
  const fwd = new THREE.Vector3(...restFwd);
  const outQ = new THREE.Quaternion();
  const st = { up: new THREE.Vector3(), init: false };
  let maxJump = 0, jumps5 = 0, prev = null;
  const steps = kind === 'cone' ? 720 : 180;
  for (let s = 0; s <= steps; s++){
    const a = s * 0.5 * Math.PI / 180;
    let t;
    if (kind === 'cone'){ // 30-deg cone around +Y, full revolution
      const tilt = 30 * Math.PI / 180;
      t = new THREE.Vector3(Math.sin(tilt)*Math.cos(a), Math.cos(tilt), Math.sin(tilt)*Math.sin(a));
    } else { // 0-90 deg raise: +X -> +Y
      t = new THREE.Vector3(Math.cos(a), Math.sin(a), 0);
    }
    if (isPT) fn(fwd, t, st, outQ); else fn(fwd, t, outQ);
    if (prev){ const j = angDeg(prev, outQ); if (j > maxJump) maxJump = j; if (j > 5) jumps5++; }
    prev = outQ.clone();
  }
  return { maxJump: +maxJump.toFixed(3), jumpsOver5deg: jumps5 };
}
const W = '/home/hatch/workspace/bannon-full-2k26-pull/body-proportions/';
const before = loadAim(W + 'head7_BANNON_v150.html');   // BEFORE engine (c1ad11da-era in local-deploy is equivalent for _aimLocal; head7 is the patch base)
const after = loadAim(W + 'fixed_BANNON_v150.html');    // AFTER engine
console.log('_aimLocal identical before/after (fix does not touch it):', before.aimSrc === after.aimSrc);
console.log('_aimLocalPT present in BEFORE engine:', before.pt !== null);
console.log('_aimLocalPT present in AFTER engine:', after.pt !== null);
console.log('--- cone sweep, rest fwd +Y (spine), 0.5 deg/step, full revolution ---');
console.log('BEFORE _aimLocal:  ', JSON.stringify(sweep(before.aim, false, [0,1,0], 'cone')));
console.log('AFTER  _aimLocal:  ', JSON.stringify(sweep(after.aim, false, [0,1,0], 'cone')));
console.log('AFTER  _aimLocalPT:', JSON.stringify(sweep(after.pt, true, [0,1,0], 'cone')));
console.log('--- 0-90 deg arm raise, rest fwd +X, 0.5 deg/step ---');
console.log('BEFORE _aimLocal:  ', JSON.stringify(sweep(before.aim, false, [1,0,0], 'raise')));
console.log('AFTER  _aimLocal:  ', JSON.stringify(sweep(after.aim, false, [1,0,0], 'raise')));
console.log('AFTER  _aimLocalPT:', JSON.stringify(sweep(after.pt, true, [1,0,0], 'raise')));
console.log('--- cone sweep, rest fwd +X (limb) ---');
console.log('BEFORE _aimLocal:  ', JSON.stringify(sweep(before.aim, false, [1,0,0], 'cone')));
console.log('AFTER  _aimLocalPT:', JSON.stringify(sweep(after.pt, true, [1,0,0], 'cone')));
