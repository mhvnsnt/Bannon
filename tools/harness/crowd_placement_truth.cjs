#!/usr/bin/env node
/* crowd_placement_truth.cjs — deterministic checks for the crowd placement fix
 * (BANNON_CROWD_PLACEMENT). No boot, no browser: the brick's placement
 * functions are evaluated in Node against a minimal THREE stub, the #266 seat
 * generator is extracted from the ENGINE file and run under both bowl
 * transforms, and the fix is applied to the generated seats.
 *
 * The two key properties (Mars's order: the ramp must be CLEAR):
 *   (a) the OLD layout FAILS the ramp-clear rule — the harness reproduces the
 *       live bug (adopted-transform seats inside the measured -Z ramp volume).
 *       If this ever reads 0, the crowd brick changed and the diagnosis needs
 *       revisiting — the check fails loudly rather than silently passing.
 *   (b) the FIXED layout PASSES — after relocateSeat, ZERO seats remain in
 *       the volume, in every def/quality/transform combination.
 *
 * Usage: node tools/harness/crowd_placement_truth.cjs [repo-root]
 * Exit 0 = all checks pass. Every check prints PASS/FAIL with its evidence.
 */
'use strict';
const fs = require('fs');
const path = require('path');
const vm = require('vm');

const REPO = process.argv[2] || path.resolve(__dirname, '..', '..');
const BRICK = path.join(REPO, 'tools', 'crowd', 'BANNON_CROWD_PLACEMENT_FIX.html');
const SRC = path.join(REPO, 'BANNON_v150.src.html');
const DIST = path.join(REPO, 'BANNON_v150.html');

let pass = 0, fail = 0;
function check(name, ok, evidence) {
  if (ok) { pass++; console.log('PASS  ' + name + (evidence ? ' — ' + evidence : '')); }
  else { fail++; console.log('FAIL  ' + name + (evidence ? ' — ' + evidence : '')); }
  return ok;
}

// ---------- minimal THREE stub (what seat generation + relocation need) ----------
class V3 {
  constructor(x, y, z) { this.x = x || 0; this.y = y || 0; this.z = z || 0; }
  set(x, y, z) { this.x = x; this.y = y; this.z = z; return this; }
  applyMatrix4(m) {
    const e = m.elements, x = this.x, y = this.y, z = this.z;
    this.x = e[0]*x + e[4]*y + e[8]*z + e[12];
    this.y = e[1]*x + e[5]*y + e[9]*z + e[13];
    this.z = e[2]*x + e[6]*y + e[10]*z + e[14];
    return this;
  }
  applyQuaternion(q) {
    const x = this.x, y = this.y, z = this.z, qx = q.x, qy = q.y, qz = q.z, qw = q.w;
    const ix = qw*x + qy*z - qz*y, iy = qw*y + qz*x - qx*z, iz = qw*z + qx*y - qy*x, iw = -qx*x - qy*y - qz*z;
    this.x = ix*qw + iw*-qx + iy*-qz - iz*-qy;
    this.y = iy*qw + iw*-qy + iz*-qx - ix*-qz;
    this.z = iz*qw + iw*-qz + ix*-qy - iy*-qx;
    return this;
  }
}
class Quat {
  constructor(x, y, z, w) { this.x = x || 0; this.y = y || 0; this.z = z || 0; this.w = (w === undefined) ? 1 : w; }
  setFromEuler(e) {
    const c1 = Math.cos(e.x/2), c2 = Math.cos(e.y/2), c3 = Math.cos(e.z/2);
    const s1 = Math.sin(e.x/2), s2 = Math.sin(e.y/2), s3 = Math.sin(e.z/2);
    this.x = s1*c2*c3 + c1*s2*s3; this.y = c1*s2*c3 - s1*c2*s3;
    this.z = c1*c2*s3 + s1*s2*c3; this.w = c1*c2*c3 - s1*s2*s3;
    return this;
  }
  multiply(q) {
    const x = this.x, y = this.y, z = this.z, w = this.w;
    this.x = w*q.x + x*q.w + y*q.z - z*q.y;
    this.y = w*q.y - x*q.z + y*q.w + z*q.x;
    this.z = w*q.z + x*q.y - y*q.x + z*q.w;
    this.w = w*q.w - x*q.x - y*q.y - z*q.z;
    return this;
  }
  premultiply(q) { return this.copy(new Quat(q.x, q.y, q.z, q.w).multiply(this)); }
  copy(q) { this.x = q.x; this.y = q.y; this.z = q.z; this.w = q.w; return this; }
  clone() { return new Quat(this.x, this.y, this.z, this.w); }
}
class Euler { constructor(x, y, z) { this.x = x || 0; this.y = y || 0; this.z = z || 0; } set(x, y, z) { this.x = x; this.y = y; this.z = z; return this; } }
class M4 {
  constructor() { this.elements = [1,0,0,0, 0,1,0,0, 0,0,1,0, 0,0,0,1]; }
  compose(p, q, s) {
    const e = this.elements, x = q.x, y = q.y, z = q.z, w = q.w;
    const x2 = x+x, y2 = y+y, z2 = z+z;
    const xx = x*x2, xy = x*y2, xz = x*z2, yy = y*y2, yz = y*z2, zz = z*z2, wx = w*x2, wy = w*y2, wz = w*z2;
    e[0] = (1-(yy+zz))*s.x; e[4] = (xy-wz)*s.y; e[8] = (xz+wy)*s.z; e[12] = p.x;
    e[1] = (xy+wz)*s.x; e[5] = (1-(xx+zz))*s.y; e[9] = (yz-wx)*s.z; e[13] = p.y;
    e[2] = (xz-wy)*s.x; e[6] = (yz+wx)*s.y; e[10] = (1-(xx+yy))*s.z; e[14] = p.z;
    e[3] = 0; e[7] = 0; e[11] = 0; e[15] = 1;
    return this;
  }
  clone() { const m = new M4(); m.elements = this.elements.slice(); return m; }
  equals(o) { return this.elements.every((v, i) => v === o.elements[i]); }
  fromArray(a, o) { o = o || 0; for (let i = 0; i < 16; i++) this.elements[i] = a[o+i]; return this; }
  toArray(a, o) { o = o || 0; for (let i = 0; i < 16; i++) a[o+i] = this.elements[i]; return a; }
  decompose(pos, quat, scl) {
    const e = this.elements;
    pos.set(e[12], e[13], e[14]);
    const sx = Math.hypot(e[0], e[1], e[2]), sy = Math.hypot(e[4], e[5], e[6]), sz = Math.hypot(e[8], e[9], e[10]);
    scl.set(sx, sy, sz);
    const me = this.elements.slice();
    me[0] /= sx; me[1] /= sx; me[2] /= sx; me[4] /= sy; me[5] /= sy; me[6] /= sy; me[8] /= sz; me[9] /= sz; me[10] /= sz;
    const t = me[0] + me[5] + me[10];
    if (t > 0) { const s = Math.sqrt(t + 1) * 2; quat.w = 0.25*s; quat.x = (me[6]-me[9])/s; quat.y = (me[8]-me[2])/s; quat.z = (me[1]-me[4])/s; }
    else if (me[0] > me[5] && me[0] > me[10]) { const s = Math.sqrt(1 + me[0]-me[5]-me[10])*2; quat.w = (me[6]-me[9])/s; quat.x = 0.25*s; quat.y = (me[1]+me[4])/s; quat.z = (me[8]+me[2])/s; }
    else if (me[5] > me[10]) { const s = Math.sqrt(1 + me[5]-me[0]-me[10])*2; quat.w = (me[8]-me[2])/s; quat.x = (me[1]+me[4])/s; quat.y = 0.25*s; quat.z = (me[6]+me[9])/s; }
    else { const s = Math.sqrt(1 + me[10]-me[0]-me[5])*2; quat.w = (me[1]-me[4])/s; quat.x = (me[8]+me[2])/s; quat.y = (me[6]+me[9])/s; quat.z = 0.25*s; }
    return this;
  }
}
const THREE = { Matrix4: M4, Vector3: V3, Quaternion: Quat, Euler: Euler };

// ---------- load the brick, evaluate it in Node ----------
check('brick file exists', fs.existsSync(BRICK), BRICK);
if (!fs.existsSync(BRICK)) { console.log(`\n${pass} passed, ${fail} failed`); process.exit(1); }
const brick = fs.readFileSync(BRICK, 'utf8');
const scriptMatch = brick.match(/<script>\n([\s\S]*)\n<\/script>/);
check('brick has exactly one <script> block', !!scriptMatch && (brick.match(/<script>/g) || []).length === 1);
check('version is 1.0.0-crowd-placement-fix', brick.includes("var VERSION = '1.0.0-crowd-placement-fix';"));
check('double-install guard present', brick.includes('BANNON_CROWD_PLACEMENT already present'));
check('kill switch present (setEnabled)', brick.includes('function setEnabled(v)'));
check('no fake WWE 2K labels in user-visible strings (console log)',
  (() => { const m = brick.match(/console\.log\('%c\[BANNON_CROWD_PLACEMENT\][^']*'/); return !!m && !/WWE/.test(m[0]); })());

const windowStub = { localStorage: { getItem: () => null, setItem: () => {}, removeItem: () => {} } };
const sandbox = { THREE, window: windowStub, console };
sandbox.window = windowStub;
vm.createContext(sandbox);
let brickEvalOk = false;
try {
  vm.runInContext(scriptMatch[1], sandbox);
  brickEvalOk = true;
} catch (e) {
  console.log('brick eval error: ' + (e && e.stack));
}
check('brick evaluates in Node', brickEvalOk);
const P = brickEvalOk ? vm.runInContext('window.BANNON_CROWD_PLACEMENT', sandbox) : null;
check('public API installed (window.BANNON_CROWD_PLACEMENT)', !!P);
const D = P ? P._debug : null;

// ---------- RAMP constants (measured values — see docs/crowd/CROWD_PLACEMENT_FIX.md) ----------
if (P) {
  const R = P.RAMP;
  check('corridor volume matches the measured 2K19 ramp (xHalf 2.2, z -39..-1, pushX 2.6)',
    R.corridor.xHalf === 2.2 && R.corridor.zMin === -39 && R.corridor.zMax === -1.0 &&
    R.corridor.yMax === 3.0 && R.corridor.pushX === 2.6, JSON.stringify(R.corridor));
  check('deck volume matches the measured 2K19 stage deck (xHalf 9.2, z -39..-8.4, pushX 9.6)',
    R.deck.xHalf === 9.2 && R.deck.zMin === -39 && R.deck.zMax === -8.4 &&
    R.deck.yMax === 3.0 && R.deck.pushX === 9.6, JSON.stringify(R.deck));
}

// ---------- inRampVolume unit checks ----------
if (D) {
  const cases = [
    // [x, y, z, want, why]
    [0, 0, -5, 'corridor', 'dead centre on the procedural ramp'],
    [0, 0, -20, 'corridor', 'mid 2K19 ramp walkway'],
    [1.9, 1.0, -15, 'corridor', 'on the 2K19 ramp surface'],
    [5, 0, -12, 'deck', 'on the 2K19 stage deck'],
    [-8.5, 1.5, -30, 'deck', 'on the stage deck, far end'],
    [0, 0, -1.0, 'corridor', 'ramp mouth at the ring (boundary in)'],
    [0, 0, -0.9, null, 'past the ramp mouth (boundary out)'],
    [2.2, 0, -5, 'corridor', 'corridor edge (boundary in)'],
    [2.3, 0, -5, null, 'just outside the corridor'],
    [9.2, 0, -12, 'deck', 'deck edge (boundary in)'],
    [9.3, 0, -12, null, 'just outside the deck'],
    [0, 3.0, -5, null, 'upper-bowl height above the ramp (y boundary out)'],
    [0, 2.99, -5, 'corridor', 'just under the height cap'],
    [0, 0, -39, 'corridor', 'far end at the tron (boundary in)'],
    [0, 0, -39.1, null, 'behind the stage (boundary out)'],
    [-5, 0, 0, null, '-X side: the bowl gap, NOT the ramp (must stay seated)'],
    [0, 0, 5, null, '+Z hard-cam side: not the ramp'],
    [12, 0, -12, null, 'bowl seats beside the stage: not the ramp'],
  ];
  let allOk = true;
  const bad = [];
  for (const [x, y, z, want, why] of cases) {
    const got = D.inRampVolume(x, y, z);
    if (got !== want) { allOk = false; bad.push(`(${x},${y},${z})->${got} want ${want} [${why}]`); }
  }
  check('inRampVolume: 18 boundary cases', allOk, bad.join(' | ') || 'all 18 correct');

  // ---------- relocateSeat unit checks ----------
  const rcases = [
    [0, 0, -5, 2.6, 'centre-ramp fan steps +X to the corridor edge'],
    [-1, 0, -5, -2.6, 'fan keeps its own side (-X)'],
    [1.5, 0, -5, 2.6, 'near-edge fan goes to the edge, not across'],
    [0, 0, -20, 9.6, 'deep-ramp fan: corridor push lands in the deck, deck push follows'],
    [5, 0, -12, 9.6, 'deck fan steps to the deck edge'],
    [-8, 0, -30, -9.6, 'deck fan keeps its side'],
    [0, 2.9, -25, 9.6, 'low tier fan above the ramp goes beside the stage'],
    [3, 0, -5, 3, 'already-clear seat is untouched'],
    [0, 3.5, -5, 0, 'high seat is untouched (y cap)'],
  ];
  let rOk = true;
  const rBad = [];
  for (const [x, y, z, wantX, why] of rcases) {
    const t = D.relocateSeat(x, y, z);
    if (t.x !== wantX) { rOk = false; rBad.push(`(${x},${y},${z})->${t.x} want ${wantX} [${why}]`); }
    if (t.moved !== (wantX !== x)) { rOk = false; rBad.push(`(${x},${y},${z}) moved=${t.moved}`); }
    if (D.inRampVolume(t.x, y, z)) { rOk = false; rBad.push(`(${x},${y},${z})->${t.x} STILL in volume`); }
  }
  check('relocateSeat: 9 cases (side kept, deck chain, untouched when clear)', rOk, rBad.join(' | ') || 'all 9 correct');
}

// ---------- seat generation from the ENGINE file (the live code) ----------
// NOTE: the standalone tools/crowd/BANNON_CROWD_2K_REAL.html is STALE (it lacks
// the device-quality default, the hard-cam wedge and the phone-budget geometry
// the engine region carries) — the harness reads the engine file, like the
// live build does.
const srcText = fs.readFileSync(SRC, 'utf8');
const seatStart = srcText.indexOf('// --- measured 2K19 bowl profiles');
const seatEnd = srcText.indexOf('// --- build (the AudienceLab "bake"', seatStart);
const seatsCode = (seatStart !== -1 && seatEnd !== -1) ? srcText.slice(seatStart, seatEnd) : null;
check('seat-generation fragment extractable from the ENGINE file', !!seatsCode);
let seatEvalOk = false;
if (seatsCode) {
  try { vm.runInContext(seatsCode, sandbox); seatEvalOk = true; }
  catch (e) { console.log('seat eval error: ' + (e && e.stack)); }
}
check('seat + registry code evaluates in Node', seatEvalOk);

if (seatEvalOk && D) {
  const ADOPTED = 'bowlMatrix = new THREE.Matrix4().compose(new THREE.Vector3(0,-0.85,0), new THREE.Quaternion().setFromEuler(new THREE.Euler(0,0,0)), new THREE.Vector3(1,1,1)); bowlSource = "arena2k"; updateStageDir();';
  const DEFAULT = 'bowlMatrix = computeBowlMatrix(); updateStageDir();';
  const combos = [
    ['RAW', 'medium', ADOPTED, 'adopted', true],
    ['RAW', 'low', ADOPTED, 'adopted', true],
    ['WRESTLEMANIA', 'medium', ADOPTED, 'adopted', true],
    ['RAW', 'medium', DEFAULT, 'default', false],
    ['WRESTLEMANIA', 'medium', DEFAULT, 'default', false],
  ];
  for (const [defId, quality, setup, label, mustReproduce] of combos) {
    vm.runInContext(`defId = ${JSON.stringify(defId)}; quality = ${JSON.stringify(quality)}; crowdMode = '2k';`, sandbox);
    vm.runInContext(setup, sandbox);
    const seats = vm.runInContext('generateSeats()', sandbox);
    const sd = vm.runInContext('stageDir', sandbox);
    const viol = seats.filter(s => D.inRampVolume(s.x, s.y, s.z));
    // (a) OLD layout: the bug reproduces on the adopted transform (the live
    // RAW_2K state). On the default transform the crowd brick's own -Z guard
    // mostly holds — only the stage-deck corners leak.
    if (mustReproduce) {
      check(`OLD layout FAILS ramp-clear (${defId}/${quality}/${label}): bug reproduced`,
        viol.length > 0, viol.length + ' fans in the -Z ramp volume of ' + seats.length +
        ', stageDir=(' + sd.x.toFixed(2) + ',' + sd.z.toFixed(2) + ')');
    } else {
      check(`old layout (${defId}/${quality}/${label}): violators counted`,
        true, viol.length + ' fans in the volume of ' + seats.length +
        ' (default transform: the -Z guard holds except the deck corners)');
    }
    // (b) FIXED layout: apply relocateSeat to every violator — ZERO remain.
    let fixed = 0, maxDx = 0, outOfArena = 0, maxMovedX = 0;
    const moved = seats.map(s => {
      if (!D.inRampVolume(s.x, s.y, s.z)) return s;
      const t = D.relocateSeat(s.x, s.y, s.z);
      fixed++;
      maxDx = Math.max(maxDx, Math.abs(t.x - s.x));
      const ns = { x: t.x, y: s.y, z: s.z, tier: s.tier };
      maxMovedX = Math.max(maxMovedX, Math.abs(ns.x));
      if (Math.abs(ns.x) > 40 || Math.hypot(ns.x, ns.z) > 65) outOfArena++;
      return ns;
    });
    const still = moved.filter(s => D.inRampVolume(s.x, s.y, s.z));
    check(`FIXED layout PASSES ramp-clear (${defId}/${quality}/${label}): 0 in the volume`,
      still.length === 0, fixed + ' moved, ' + still.length + ' remaining, max |dx| ' +
      maxDx.toFixed(2) + ' m');
    check(`relocated seats stay in the arena (${defId}/${quality}/${label})`,
      outOfArena === 0, 'max moved |x| ' + maxMovedX.toFixed(1));
    // z and y never change; tier never changes.
    const zyOk = seats.every((s, i) => moved[i].z === s.z && moved[i].y === s.y && moved[i].tier === s.tier);
    check(`relocation keeps row + height + tier (${defId}/${quality}/${label})`, zyOk);
  }
}

// ---------- relocateFan unit tests (fake fans + stub THREE matrices) ----------
if (D) {
  function fakeIM(matrix) {
    const arr = new Float32Array(16);
    matrix.toArray(arr, 0);
    return { instanceMatrix: { array: arr, needsUpdate: false } };
  }
  function composeAt(x, y, z, yaw, sx, sy, sz) {
    const m = new M4();
    const q = new Quat().setFromEuler(new Euler(0, yaw, 0));
    m.compose(new V3(x, y, z), q, new V3(sx, sy, sz));
    return m;
  }
  // Procedural fan on the ramp: seat (0,0,-5), hip (0,0.42,-5), yaw 0.
  // Torso at the hip +0.28 up, head +0.72 up, arm shoulder at (+0.22, +0.50).
  const torsoIM = fakeIM(composeAt(0, 0.70, -5, 0, 1, 1, 1));
  const headIM = fakeIM(composeAt(0, 1.14, -4.98, 0, 1, 1, 1));
  const armIM = fakeIM(composeAt(0.22, 0.92, -5, 0, 1, 0.55, 1));
  const fan = {
    seat: { x: 0, y: 0, z: -5, tier: 'floor' },
    hip: new V3(0, 0.42, -5),
    yaw: 0, qYaw: new Quat().setFromEuler(new Euler(0, 0, 0)),
    angle: Math.atan2(-5, 0), near: true,
    parts: {
      torso: [{ im: torsoIM, i: 0, baseY: 0.70 }],
      head: [{ im: headIM, i: 0, baseY: 1.14 }],
    },
    armL: { pos: new V3(0.22, 0.92, -5), im: armIM, i: 0, baseY: 0.92, side: 1, lastAng: -0.35, lastSpl: 0.20 },
    armR: null,
    shoulderL: new V3(0.22, 0.92, -5), shoulderR: new V3(-0.22, 0.92, -5),
  };
  const movedFan = D.relocateFan(fan);
  const wantYaw = Math.atan2(-2.6, 5);
  check('relocateFan moves a ramp fan (procedural)', movedFan === true);
  check('seat + hip moved to x=2.6', fan.seat.x === 2.6 && fan.hip.x === 2.6,
    'seat.x=' + fan.seat.x + ' hip.x=' + fan.hip.x);
  check('yaw re-aimed at the ring', Math.abs(fan.yaw - wantYaw) < 1e-9,
    'yaw=' + fan.yaw.toFixed(4) + ' want ' + wantYaw.toFixed(4));
  check('wave angle updated', Math.abs(fan.angle - Math.atan2(-5, 2.6)) < 1e-9);
  check('torso matrix translated to the new seat (element 12)',
    Math.abs(torsoIM.instanceMatrix.array[12] - 2.6) < 1e-6,
    'x=' + torsoIM.instanceMatrix.array[12].toFixed(4));
  check('bob Y untouched (element 13 = baseY)',
    Math.abs(torsoIM.instanceMatrix.array[13] - 0.70) < 1e-6 &&
    Math.abs(headIM.instanceMatrix.array[13] - 1.14) < 1e-6);
  check('part matrices rotated about the hip (torso yaw = new fan yaw)',
    (() => {
      const m = new M4().fromArray(torsoIM.instanceMatrix.array, 0);
      const p = new V3(), q = new Quat(), s = new V3();
      m.decompose(p, q, s);
      // Euler(0, wantYaw, 0) -> q = (0, sin(wantYaw/2), 0, cos(wantYaw/2))
      return Math.abs(q.y - Math.sin(wantYaw / 2)) < 1e-6 &&
             Math.abs(q.w - Math.cos(wantYaw / 2)) < 1e-6 &&
             Math.abs(q.x) < 1e-6 && Math.abs(q.z) < 1e-6;
    })(),
    'torso quaternion matches yaw ' + wantYaw.toFixed(4));
  check('off-axis parts swing around the hip (head x off the seat axis)',
    Math.abs(headIM.instanceMatrix.array[12] - 2.6) > 0.005,
    'head x=' + headIM.instanceMatrix.array[12].toFixed(4) + ' (seat x 2.6)');
  check('arm shoulder pos moved + matrix translated',
    Math.abs(fan.armL.pos.x - 2.6 - 0.22 * Math.cos(wantYaw)) < 0.05 &&
    Math.abs(armIM.instanceMatrix.array[12] - fan.armL.pos.x) < 1e-6,
    'shoulder x=' + fan.armL.pos.x.toFixed(3));
  check('instance matrices flagged for upload',
    torsoIM.instanceMatrix.needsUpdate && headIM.instanceMatrix.needsUpdate &&
    armIM.instanceMatrix.needsUpdate);
  // Real fan (2k-real): body + head parts, no arms.
  const bodyIM = fakeIM(composeAt(0, 0.5, -12, 0, 0.6, 0.6, 0.6));
  const headIM2 = fakeIM(composeAt(0, 1.3, -12, 0, 0.6, 0.6, 0.6));
  const realFan = {
    seat: { x: 0, y: 0.5, z: -12, tier: 'lower' },
    hip: new V3(0, 0.55, -12),
    yaw: 0, qYaw: new Quat().setFromEuler(new Euler(0, 0, 0)),
    angle: Math.atan2(-12, 0), near: true,
    parts: { body: [{ im: bodyIM, i: 0, baseY: 0.5 }], head: [{ im: headIM2, i: 0, baseY: 1.3 }] },
    armL: null, armR: null,
  };
  const movedReal = D.relocateFan(realFan);
  check('relocateFan moves a deck fan (2k-real, no arms)', movedReal === true &&
    realFan.seat.x === 9.6 && Math.abs(bodyIM.instanceMatrix.array[12] - 9.6) < 1e-6,
    'seat.x=' + realFan.seat.x);
  // A fan already in the audience is untouched.
  const okFan = {
    seat: { x: 5, y: 0, z: -5, tier: 'floor' },
    hip: new V3(5, 0.42, -5), yaw: Math.atan2(-5, 5),
    qYaw: new Quat(), angle: Math.atan2(-5, 5), parts: {}, armL: null, armR: null,
  };
  check('relocateFan leaves an audience fan alone', D.relocateFan(okFan) === false &&
    okFan.seat.x === 5);
}

// ---------- engine-file checks ----------
const MARKER = '<!-- BANNON · CROWD PLACEMENT FIX';
for (const [label, file] of [['src', SRC], ['dist', DIST]]) {
  const data = fs.readFileSync(file, 'utf8');
  const count = (data.match(new RegExp(MARKER.replace(/[.*+?^${}()|[\]\\]/g, '\\$&'), 'g')) || []).length;
  check(`${label}: placement-fix brick present exactly 1x`, count === 1, 'found ' + count);
  check(`${label}: old-crowd ramp fix kept (guards -Z)`,
    data.includes('if(pz<-3.0 && Math.abs(px)<2.2)'));
  check(`${label}: old ramp bug gone (no pz>3.0 guard)`,
    !data.includes('if(pz>3.0 && Math.abs(px)<2.2)'));
}
// Brick regions byte-identical between src + dist, matching the brick file.
function brickRegion(data) {
  const i = data.indexOf(MARKER);
  if (i === -1) return null;
  const j = data.indexOf('</script>', i) + '</script>'.length;
  return data.slice(i, j);
}
const srcData = fs.readFileSync(SRC, 'utf8');
const distData = fs.readFileSync(DIST, 'utf8');
const rSrc = brickRegion(srcData), rDist = brickRegion(distData);
check('brick region present in both engine files', !!rSrc && !!rDist);
if (rSrc && rDist) {
  check('brick region byte-identical in src + dist', rSrc === rDist);
  const fileRegion = brick.trim().replace(/^\n/, '');
  check('engine brick region matches the brick file', rSrc === fileRegion,
    'region ' + rSrc.length + ' B, file ' + fileRegion.length + ' B');
}
// The arena-systems brick is still there (this fix builds on its seating).
check('arena-systems brick still present (src)', srcData.includes('BANNON_ARENA_SYSTEMS'));
check('arena-systems brick still present (dist)', distData.includes('BANNON_ARENA_SYSTEMS'));
check('crowd brick still present (src)', srcData.includes('BANNON_CROWD_2K'));

console.log(`\n${pass} passed, ${fail} failed`);
process.exit(fail ? 1 : 0);
