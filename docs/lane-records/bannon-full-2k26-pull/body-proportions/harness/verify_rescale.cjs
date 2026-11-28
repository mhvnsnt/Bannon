// (B) unit verification: the second _cj rescale pass restores exact model lengths
// after the effect blocks corrupt them. Uses the REAL segment lengths measured from
// the Sting GLB (evidence/glb_sting.txt) and the REAL HIT FOLLOW-THROUGH head-shot
// shift factors from applyShape (head 1.35, chest 0.55, shoulders 0.5, elbows 0.8,
// hands 0.95, pelvis -0.12) at a realistic magnitude. The _rescaleModel loop below
// is copied verbatim from the patched engine (same _LK order, same math).
const ms = { chest: 0.334, head: 0.355, shL: 0.200, elL: 0.2820, haL: 0.2810,
  shR: 0.200, elR: 0.2820, haR: 0.2810, hipL: 0.107, knL: 0.4365, ftL: 0.4848,
  hipR: 0.107, knR: 0.4365, ftR: 0.4848 };
// A standing _cj built from the Sting rest pose (Y-up meters, from glb_sting.txt)
const C0 = {
  pelvis: {x:0, y:1.087, z:0}, chest: {x:0, y:1.421, z:-0.019}, head: {x:0, y:1.776, z:0.021},
  shL: {x:0.200, y:1.552, z:0}, elL: {x:0.472, y:1.479, z:0.001}, haL: {x:0.727, y:1.412, z:0.098},
  shR: {x:-0.200, y:1.552, z:0}, elR: {x:-0.472, y:1.479, z:0.001}, haR: {x:-0.727, y:1.412, z:0.098},
  hipL: {x:0.107, y:1.016, z:-0.001}, knL: {x:0.145, y:0.582, z:0.014}, ftL: {x:0.187, y:0.099, z:-0.003},
  hipR: {x:-0.107, y:1.016, z:-0.001}, knR: {x:-0.145, y:0.582, z:0.014}, ftR: {x:-0.187, y:0.099, z:-0.003},
};
const LK = [['chest','pelvis'],['head','chest'],['shL','chest'],['elL','shL'],['haL','elL'],
  ['shR','chest'],['elR','shR'],['haR','elR'],['hipL','pelvis'],['knL','hipL'],['ftL','knL'],
  ['hipR','pelvis'],['knR','hipR'],['ftR','knR']];
function ratios(C){
  const out = {};
  for (const [c, p] of LK){
    const a = C[p], b = C[c];
    out[c] = Math.hypot(b.x-a.x, b.y-a.y, b.z-a.z) / ms[c];
  }
  return out;
}
function rescaleModel(C){ // verbatim engine loop
  for (let _li = 0; _li < LK.length; _li++){
    const _cj2 = LK[_li][0], _pj = LK[_li][1], _len = ms[_cj2];
    const _a = C[_pj], _b = C[_cj2];
    if (!_a || !_b || !(_len > 0)) continue;
    const _dx = _b.x-_a.x, _dy = _b.y-_a.y, _dz = _b.z-_a.z, _d = Math.hypot(_dx,_dy,_dz);
    if (_d < 1e-6) continue; const _k = _len/_d;
    _b.x = _a.x+_dx*_k; _b.y = _a.y+_dy*_k; _b.z = _a.z+_dz*_k;
  }
}
const clone = o => JSON.parse(JSON.stringify(o));
const fmt = r => Object.entries(r).map(([k,v]) => k+'='+v.toFixed(3)).join(' ');
console.log('BEFORE effects (rest, after 1st pass):', fmt(ratios(C0)));
// Apply the REAL HIT FOLLOW-THROUGH head-shot shifts (hk.reg='h', mag m=0.05m, dx=1)
// sh(v,f,dy): v.x += dx*m*f; if(dy) v.y += m*dy
const C = clone(C0);
const m = 0.05, dx = 1;
const sh = (v, f, dy) => { v.x += dx*m*f; if (dy) v.y += m*dy; };
sh(C.head, 1.35, -0.35); sh(C.chest, 0.55); sh(C.shL, 0.5); sh(C.shR, 0.5);
sh(C.elL, 0.8); sh(C.elR, 0.8); sh(C.haL, 0.95); sh(C.haR, 0.95); sh(C.pelvis, -0.12);
// + REAL WEIGHT sway/dip (_ws=0.02, _sd=0.015) and mvLean 0.01
C.pelvis.z += 0.02; C.chest.z += 0.011; C.head.z += 0.006;
C.pelvis.y -= 0.015; C.chest.y -= 0.0105; C.head.y -= 0.0075;
C.pelvis.x += 0.004; C.chest.x += 0.01; C.head.x += 0.0125;
const corrupted = ratios(C);
console.log('AFTER effects, NO 2nd pass (the #333 bug):', fmt(corrupted));
const worst = Object.entries(corrupted).sort((a,b) => Math.abs(1-a[1]) - Math.abs(1-b[1]));
console.log('worst corrupted:', worst[worst.length-1][0], '=', worst[worst.length-1][1].toFixed(3),
  '| haL =', corrupted.haL.toFixed(3), '(gate measured 0.676 in-game at FIGHT30)');
// The whip DIRECTION survives: head is still displaced +x vs chest (the lean intent)
console.log('whip direction before rescale: head.x - chest.x =', (C.head.x - C.chest.x).toFixed(4));
rescaleModel(C);
const fixed = ratios(C);
console.log('AFTER 2nd pass (this fix):              ', fmt(fixed));
const maxDev = Math.max(...Object.values(fixed).map(v => Math.abs(1-v)));
console.log('max |ratio-1| after 2nd pass:', maxDev.toExponential(2));
console.log('whip direction after rescale:  head.x - chest.x =', (C.head.x - C.chest.x).toFixed(4),
  '(lean intent preserved — only the stretch is removed)');
console.log(maxDev < 1e-9 ? '(B) UNIT VERIFY: PASS' : '(B) UNIT VERIFY: FAIL');
