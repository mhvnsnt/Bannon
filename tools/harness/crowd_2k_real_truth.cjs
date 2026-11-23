#!/usr/bin/env node
/* crowd_2k_real_truth.cjs — deterministic checks for the 2K-REAL crowd brick
 * (BANNON_CROWD_2K_REAL). No boot, no browser: the seat-generation + registry
 * + LOD + mode code is extracted from the brick file and evaluated in Node
 * against a minimal THREE stub, and all 32 crowd GLBs are gated on their JSON
 * chunks (meshes/materials/textures/skin/skeleton-anatomy).
 *
 * Usage: node tools/harness/crowd_2k_real_truth.cjs [repo-root]
 * Exit 0 = all checks pass. Every check prints PASS/FAIL with its evidence.
 */
'use strict';
const fs = require('fs');
const path = require('path');

const REPO = process.argv[2] || path.resolve(__dirname, '..', '..');
const BRICK = path.join(REPO, 'tools', 'crowd', 'BANNON_CROWD_2K_REAL.html');
const GLB_DIR = path.join(REPO, 'assets', 'reference', 'wwe2k26', 'glb', 'audience');
const SRC = path.join(REPO, 'BANNON_v150.src.html');
const DIST = path.join(REPO, 'BANNON_v150.html');

let pass = 0, fail = 0;
function check(name, ok, evidence) {
  if (ok) { pass++; console.log('PASS  ' + name + (evidence ? ' — ' + evidence : '')); }
  else { fail++; console.log('FAIL  ' + name + (evidence ? ' — ' + evidence : '')); }
  return ok;
}

// ---------- minimal THREE stub (only what seat generation needs) ----------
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
    // XYZ order (three default)
    this.x = s1*c2*c3 + c1*s2*s3; this.y = c1*s2*c3 - s1*c2*s3;
    this.z = c1*c2*s3 + s1*s2*c3; this.w = c1*c2*c3 - s1*s2*s3;
    return this;
  }
  clone() { return new Quat(this.x, this.y, this.z, this.w); }
}
class Euler { constructor(x, y, z) { this.x = x || 0; this.y = y || 0; this.z = z || 0; } }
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
  decompose(pos, quat, scl) {
    const e = this.elements;
    pos.set(e[12], e[13], e[14]);
    let sx = Math.hypot(e[0], e[1], e[2]), sy = Math.hypot(e[4], e[5], e[6]), sz = Math.hypot(e[8], e[9], e[10]);
    scl.set(sx, sy, sz);
    const m = new M4(); m.elements = this.elements.slice();
    m.elements[0] /= sx; m.elements[1] /= sx; m.elements[2] /= sx;
    m.elements[4] /= sy; m.elements[5] /= sy; m.elements[6] /= sy;
    m.elements[8] /= sz; m.elements[9] /= sz; m.elements[10] /= sz;
    const me = m.elements;
    const t = me[0] + me[5] + me[10];
    if (t > 0) { const s = Math.sqrt(t + 1) * 2; quat.w = 0.25*s; quat.x = (me[6]-me[9])/s; quat.y = (me[8]-me[2])/s; quat.z = (me[1]-me[4])/s; }
    else if (me[0] > me[5] && me[0] > me[10]) { const s = Math.sqrt(1 + me[0]-me[5]-me[10])*2; quat.w = (me[6]-me[9])/s; quat.x = 0.25*s; quat.y = (me[1]+me[4])/s; quat.z = (me[8]+me[2])/s; }
    else if (me[5] > me[10]) { const s = Math.sqrt(1 + me[5]-me[0]-me[10])*2; quat.w = (me[8]-me[2])/s; quat.x = (me[1]+me[4])/s; quat.y = 0.25*s; quat.z = (me[6]+me[9])/s; }
    else { const s = Math.sqrt(1 + me[10]-me[0]-me[5])*2; quat.w = (me[1]-me[4])/s; quat.x = (me[8]+me[2])/s; quat.y = (me[6]+me[9])/s; quat.z = 0.25*s; }
    return this;
  }
}
const THREE = { Matrix4: M4, Vector3: V3, Quaternion: Quat, Euler: Euler };

// ---------- load the brick, extract the testable code ----------
check('brick file exists', fs.existsSync(BRICK), BRICK);
if (!fs.existsSync(BRICK)) { console.log(`\n${pass} passed, ${fail} failed`); process.exit(1); }
const brick = fs.readFileSync(BRICK, 'utf8');
const scriptMatch = brick.match(/<script>\n([\s\S]*)\n<\/script>/);
check('brick has exactly one <script> block', !!scriptMatch && (brick.match(/<script>/g) || []).length === 1);
const js = scriptMatch[1];

// Static text checks (the structure #177 laid down must still be there).
check('version is 1.3.0-2kcrowd-real', js.includes("var VERSION = '1.3.0-2kcrowd-real';"));
check('double-load guard present', js.includes('BANNON_CROWD_2K already present'));
check('CROWD_DEFS kept (RAW/SMACKDOWN/WRESTLEMANIA/GENERIC_2K)',
  ['RAW:', 'SMACKDOWN:', 'WRESTLEMANIA:', 'GENERIC_2K:'].every(k => js.includes(k)));
check('BOWL_PROFILES kept (00029/00022/00011)',
  ['arstadium00029', 'arstadium00022', 'arstadium00011'].every(k => js.includes(k)));
check('ramp-clear corridor guard kept in floorSeats',
  js.includes('if (along > 3.0 && Math.abs(cross) < 2.2) continue;'));
check('bowl-transform adoption kept (pollArena2K + updateStageDir)',
  js.includes('function pollArena2K') && js.includes('function updateStageDir'));
check('kill switch kept (setEnabled)', js.includes('function setEnabled(v)'));
check('mode wiring kept (MODE_KEY bannon_crowd_mode)', js.includes("var MODE_KEY = 'bannon_crowd_mode';"));
check('PR #171 hook kept (BANNON_2K_CROWD.init)', js.includes('window.BANNON_2K_CROWD = {'));
check('2k-real mode in normalizeMode/readMode/setCrowdMode',
  js.includes("(m === '2k' ? '2k' : '2k-real')") && js.includes("m !== '2k-real'"));
check('picker first card is the real crowd, honestly labelled (all 14 in hand)',
  js.includes("crowdCardHtml('2k-real', 'Real Crowd', 'Real 2K26 Audience models on the 2K bowl — all 14 bodies, textured and faced, 32 head variants. The default.')"));
check('picker lists the real crowd FIRST (it is the default)',
  js.indexOf("crowdCardHtml('2k-real'") < js.indexOf("crowdCardHtml('2k',"));
check('picker 2k card is the legacy label, never the default',
  js.includes("crowdCardHtml('2k', '2K Crowd (Procedural)'") && js.includes('Legacy option; the real crowd is the default.'));
check('no fake WWE 2K labels in the picker (Bannon branding rule)',
  !js.includes("'WWE 2K") && !js.includes('WWE 2K26 Real Crowd'));
check('default mode is 2k-real (readMode falls back to 2k-real)',
  js.includes("return '2k-real';\n}\nvar crowdMode = readMode();"));
check('real factory present (buildReal + bakeRealBody + poseRealSkeleton)',
  js.includes('function buildReal()') && js.includes('function bakeRealBody') && js.includes('function poseRealSkeleton'));
check('build() dispatches to buildReal() in real mode',
  js.includes('if (modeIsReal()) return buildReal();'));
check('currentKey includes crowdMode', js.includes("crowdMode].join('|')"));
check('disposeCrowd spares shared real materials', js.includes('!im.material.userData.sharedReal'));
check('GLB dir matches the landed path', js.includes("var REAL_GLB_DIR = 'assets/reference/wwe2k26/glb/audience/';"));
check('bakeRealBody detects every head variant (_h0/_h1/_h2)',
  js.includes("/_h[012]/.test(m.name)"));
check('presentBaseCount helper present (32 entries, 14 bases)',
  js.includes('function presentBaseCount()'));

// Extract the evaluable fragment: everything from the bowl profiles through
// the real-model factory (which sits between generateSeats and build()).
function sliceBetween(text, startMarker, endMarker) {
  const a = text.indexOf(startMarker);
  const b = text.indexOf(endMarker, a);
  if (a === -1 || b === -1) return null;
  return text.slice(a, b);
}
const seatsCode = sliceBetween(js, '// --- measured 2K19 bowl profiles',
  '// --- build (the AudienceLab "bake"');
check('seat-generation + factory fragment extractable', !!seatsCode);
check('fragment contains the BODY_REGISTRY', !!(seatsCode && seatsCode.includes('var BODY_REGISTRY')));

// Evaluate in a sandbox with the THREE stub + minimal window.
const windowStub = { localStorage: { getItem: () => null, setItem: () => {} } };
const sandbox = { THREE, window: windowStub, console };
sandbox.window = windowStub;
const vm = require('vm');
vm.createContext(sandbox);
let seatEvalOk = false;
try {
  // The seat fragment references `document` only inside makeShirtAtlas/makeSignAtlas
  // (not called here) and `arenaIdx` only inside currentKey (not called here).
  // `quality`/`defId`/`bowlMatrix`/`stageDir` are vars in the fragment itself.
  vm.runInContext(seatsCode, sandbox);
  seatEvalOk = true;
} catch (e) {
  console.log('seat eval error: ' + (e && e.stack));
}
check('seat + registry code evaluates in Node', seatEvalOk);

if (seatEvalOk) {
  // --- registry checks ---
  const reg = vm.runInContext('BODY_REGISTRY', sandbox);
  const ids = Object.keys(reg);
  check('registry has 32 entries (14 bodies + 18 head variants)', ids.length === 32, ids.join(','));
  const present = vm.runInContext('presentBodies()', sandbox);
  const baseCount = vm.runInContext('presentBaseCount()', sandbox);
  check('registry: all 32 present, all 14 base bodies present (0 missing)',
    present.length === 32 && baseCount === 14, 'present=' + present.length + ', bases=' + baseCount);
  check('registry: every entry names a _textured.glb file',
    ids.every(id => typeof reg[id].glb === 'string' && reg[id].glb.endsWith('_textured.glb')));
  check('registry: variant weights split equally within each body',
    ['M_00','M_01','M_02','M_03','M_04','M_05','M_06'].every(m =>
      reg[m].weight === reg[m + '_h1'].weight && reg[m].weight === reg[m + '_h2'].weight &&
      Math.abs(reg[m].weight * 3 - 7.0) < 1e-9) &&
    ['F_00','F_01','F_02','F_03'].every(f =>
      reg[f].weight === reg[f + '_h1'].weight &&
      Math.abs(reg[f].weight * 2 - 9.0) < 1e-9));
  const weightSum = ids.reduce((a, id) => a + reg[id].weight, 0);
  check('registry weights sum to 94.9 (decoded Crowd00)', Math.abs(weightSum - 94.9) < 1e-9, 'sum=' + weightSum);
  check('registry heights match the decoded defs',
    reg.M_00.hMin === 165 && reg.M_00.hMax === 185 &&
    reg.F_00.hMin === 155 && reg.F_00.hMax === 180 &&
    reg.C_00.hMin === 110 && reg.C_00.hMax === 130);
  check('registry LOD thresholds are (52,40,28,16,4)',
    JSON.stringify(vm.runInContext('LOD_THRESHOLDS', sandbox)) === '[52,40,28,16,4]');
  check('FILE_HEIGHT_M is 2.016', vm.runInContext('FILE_HEIGHT_M', sandbox) === 2.016);

  // --- assignBody: weighted pick over PRESENT bodies only ---
  const picks = vm.runInContext(
    '(function(){ var R = mulberry32(42); var c = {}; for (var i=0;i<10000;i++){ var b = assignBody(R); c[b] = (c[b]||0)+1; } return c; })()', sandbox);
  const pickedIds = Object.keys(picks);
  const classMix = { man: 0, woman: 0, child: 0 };
  pickedIds.forEach(id => { classMix[reg[id].cls] += picks[id]; });
  check('assignBody picks only present bodies (all 32 in the mix)',
    pickedIds.length === 32 && pickedIds.every(id => present.includes(id)),
    pickedIds.length + ' ids picked');
  check('assignBody class mix matches the decoded Crowd00 weights (~52/38/10)',
    Math.abs(classMix.man / 100 - 51.6) < 3 && Math.abs(classMix.woman / 100 - 37.9) < 3 &&
    Math.abs(classMix.child / 100 - 10.4) < 2,
    JSON.stringify(classMix));

  // --- LOD thresholds ---
  const lodCases = [[0,0],[3.9,0],[4,1],[15.9,1],[16,2],[27.9,2],[28,3],[39.9,3],[40,4],[51.9,4],[52,5],[100,5]];
  const lodOk = lodCases.every(([d, want]) => vm.runInContext(`lodForDistance(${d})`, sandbox) === want);
  check('lodForDistance matches the decoded thresholds at every boundary', lodOk,
    lodCases.map(([d, w]) => d + '->' + w).join(' '));

  // --- mode normalization ---
  const modeCases = [['2k','2k'],['kaykit','kaykit'],['2k-real','2k-real'],['auto','2k-real'],['bogus','2k-real'],['','2k-real']];
  const modeOk = modeCases.every(([inp, want]) =>
    vm.runInContext(`normalizeMode(${JSON.stringify(inp)})`, sandbox) === want);
  check('normalizeMode: 2k/kaykit/2k-real kept, anything else -> 2k-real (the default)', modeOk);

  // --- seat generation + ramp-clear (the #177 deterministic check) ---
  for (const [defId, quality] of [['RAW','medium'], ['WRESTLEMANIA','medium'], ['RAW','high']]) {
    vm.runInContext(`defId = ${JSON.stringify(defId)}; quality = ${JSON.stringify(quality)}; crowdMode = '2k-real'; bowlMatrix = computeBowlMatrix(); updateStageDir();`, sandbox);
    const seats = vm.runInContext('generateSeats()', sandbox);
    const sd = vm.runInContext('stageDir', sandbox);
    // Entrance corridor: along the stage direction, |cross| < 2.2, beyond 3 m.
    // Only seats a fan could stand on (world y < 3 m) can block the ramp —
    // upper-bowl seats above the ramp's ground projection do not.
    const violators = seats.filter(s => {
      const along = s.x*sd.x + s.z*sd.z;
      const cross = -s.x*sd.z + s.z*sd.x;
      return along > 3.0 && Math.abs(cross) < 2.2 && s.y < 3.0;
    });
    const tiers = {};
    seats.forEach(s => { tiers[s.tier] = (tiers[s.tier] || 0) + 1; });
    check(`ramp-clear (${defId}/${quality}/2k-real): 0 fans in the entrance corridor`,
      violators.length === 0,
      seats.length + ' seats ' + JSON.stringify(tiers) + ', stageDir=(' + sd.x.toFixed(2) + ',' + sd.z.toFixed(2) + ')');
    // Real-mode cap respected.
    const cap = quality === 'high' ? 3000 : 1500;
    check(`real-mode cap respected (${defId}/${quality}): <= ${cap} fans`,
      seats.length <= cap, seats.length + ' seats');
  }
  // Procedural mode keeps the #177 caps (3000 medium / 9000 high).
  vm.runInContext(`defId = 'RAW'; quality = 'medium'; crowdMode = '2k'; bowlMatrix = computeBowlMatrix(); updateStageDir();`, sandbox);
  const procSeats = vm.runInContext('generateSeats()', sandbox);
  check('procedural mode keeps the #177 medium cap (3000)', procSeats.length === 3000, procSeats.length + ' seats');

  // --- seat pose: every named bone must exist in the C_00 GLB ---
  const pose = vm.runInContext('SEAT_POSE', sandbox);
  check('SEAT_POSE has 14 bone entries', pose.length === 14, pose.map(p => p[0]).join(','));
  check('SEAT_POSE angles are sane (|angle| <= 90)', pose.every(p => Math.abs(p[4]) <= 90));
  var poseBones = pose.map(p => p[0]);
}

// ---------- all-32 GLB gate ----------
// The registry is the source of truth for which GLBs must exist: every
// present entry names its file. Each file is gated on its JSON chunk —
// meshes, materials, textures, skin, skeleton anatomy (the Euler-order
// regression gate, now per GLB). Falls back to the hardcoded list if the
// seat fragment did not evaluate (so a brick failure does not silently
// skip the GLB gates).
var glbFiles = [];
try {
  glbFiles = vm.runInContext('presentBodies().map(function(id){ return BODY_REGISTRY[id].glb; })', sandbox);
} catch (e) { glbFiles = []; }
if (!glbFiles.length) {
  glbFiles = ['C_00_textured.glb', 'C_01_textured.glb', 'C_02_textured.glb',
    'F_00_textured.glb', 'F_00_h1_textured.glb', 'F_01_textured.glb', 'F_01_h1_textured.glb',
    'F_02_textured.glb', 'F_02_h1_textured.glb', 'F_03_textured.glb', 'F_03_h1_textured.glb',
    'M_00_textured.glb', 'M_00_h1_textured.glb', 'M_00_h2_textured.glb',
    'M_01_textured.glb', 'M_01_h1_textured.glb', 'M_01_h2_textured.glb',
    'M_02_textured.glb', 'M_02_h1_textured.glb', 'M_02_h2_textured.glb',
    'M_03_textured.glb', 'M_03_h1_textured.glb', 'M_03_h2_textured.glb',
    'M_04_textured.glb', 'M_04_h1_textured.glb', 'M_04_h2_textured.glb',
    'M_05_textured.glb', 'M_05_h1_textured.glb', 'M_05_h2_textured.glb',
    'M_06_textured.glb', 'M_06_h1_textured.glb', 'M_06_h2_textured.glb'];
}
check('registry names 32 GLB files', glbFiles.length === 32, glbFiles.length + ' files');
// Joint world-Y from the node chain (shared by the anatomy gate).
function jointWorldY(nodes) {
  const q2m = (q) => {
    const [x, y, z, w] = q;
    return [[1-2*(y*y+z*z), 2*(x*y-z*w), 2*(x*z+y*w)],
            [2*(x*y+z*w), 1-2*(x*x+z*z), 2*(y*z-x*w)],
            [2*(x*z-y*w), 2*(y*z+x*w), 1-2*(x*x+y*y)]];
  };
  const mulM = (A, B) => A.map((row, i) => B[0].map((_, j) => row.reduce((s, v, k) => s + v * B[k][j], 0)));
  const nodeMat = (n) => {
    const R = q2m(n.rotation || [0, 0, 0, 1]);
    const t = n.translation || [0, 0, 0];
    return [[R[0][0], R[0][1], R[0][2], t[0]],
            [R[1][0], R[1][1], R[1][2], t[1]],
            [R[2][0], R[2][1], R[2][2], t[2]],
            [0, 0, 0, 1]];
  };
  const parentOf = {};
  nodes.forEach((n, i) => (n.children || []).forEach(c => { parentOf[c] = i; }));
  const worldCache = {};
  const worldMat = (i) => {
    if (worldCache[i]) return worldCache[i];
    let M = nodeMat(nodes[i]);
    if (parentOf[i] !== undefined) M = mulM(worldMat(parentOf[i]), M);
    worldCache[i] = M;
    return M;
  };
  const out = {};
  nodes.forEach((n, i) => { if (n.name) out[n.name] = worldMat(i)[1][3]; });
  return out;
}
function gateGlb(file) {
  const p = path.join(GLB_DIR, file);
  const m = file.match(/^([CMF]_\d\d)(?:_(h[12]))?_textured\.glb$/);
  if (!m) { check(file + ': filename parses as <PRE>[_h1|_h2]_textured.glb', false, file); return; }
  const pre = m[1], hv = m[2] || 'h0', preL = pre.toLowerCase();
  if (!check(file + ' exists at the repo path', fs.existsSync(p), p)) return;
  const buf = fs.readFileSync(p);
  const magic = buf.toString('ascii', 0, 4);
  const jlen = buf.readUInt32LE(12);
  let glb = null;
  try { glb = JSON.parse(buf.toString('utf8', 20, 20 + jlen)); } catch (e) {}
  if (!check(file + ': GLB magic + JSON chunk parse', magic === 'glTF' && !!glb)) return;
  const meshNames = (glb.meshes || []).map(x => x.name);
  check(file + ': 2 meshes (C0 body + C0 ' + hv + ' head)',
    meshNames.length === 2 && meshNames.includes('C0_' + pre + '_b0') && meshNames.includes('C0_' + pre + '_' + hv),
    meshNames.join(', '));
  const allIndexed = (glb.meshes || []).every(x => x.primitives.every(pr => pr.indices !== undefined));
  check(file + ': every mesh indexed', allIndexed);
  const vertsOk = (glb.meshes || []).every(x => x.primitives.every(pr => {
    const pos = glb.accessors[pr.attributes.POSITION];
    return pr.indices !== undefined || pos.count % 3 === 0;
  }));
  check(file + ': verts % 3 == 0 OR indexed (no triangle soup)', vertsOk);
  check(file + ': TEXCOORD_0 on both meshes',
    (glb.meshes || []).every(x => x.primitives.every(pr => pr.attributes.TEXCOORD_0 !== undefined)));
  check(file + ': COLOR_0 stripped (region tints would corrupt the texture)',
    (glb.meshes || []).every(x => x.primitives.every(pr => pr.attributes.COLOR_0 === undefined)));
  const matNames = (glb.materials || []).map(x => x.name);
  check(file + ': material split ' + preL + '_b0 + ' + preL + '_' + hv + ' (matches the .mtls)',
    matNames.join(',') === preL + '_b0,' + preL + '_' + hv, matNames.join(', '));
  const bodyMat = (glb.materials || []).find(x => x.name === preL + '_b0');
  const headMat = (glb.materials || []).find(x => x.name === preL + '_' + hv);
  check(file + ': body material carries the baseColorTexture',
    !!(bodyMat && bodyMat.pbrMetallicRoughness && bodyMat.pbrMetallicRoughness.baseColorTexture));
  check(file + ': head material carries baseColorTexture + normalTexture',
    !!(headMat && headMat.pbrMetallicRoughness && headMat.pbrMetallicRoughness.baseColorTexture &&
       headMat.normalTexture));
  const imgNames = (glb.images || []).map(x => x.name);
  check(file + ': embeds exactly 3 PNGs (body color + head color + head normal)',
    imgNames.length === 3 && imgNames.join(',') === preL + '_b0_color,' + preL + '_' + hv + '_color,' + preL + '_' + hv + '_nrm' &&
    (glb.images || []).every(x => x.mimeType === 'image/png'),
    imgNames.join(', '));
  check(file + ': 1 skin, 0 animations', (glb.skins || []).length === 1 && (glb.animations || []).length === 0);
  check(file + ': skeleton has the 101-bone rig', (glb.skins[0].joints || []).length === 101,
    (glb.skins[0].joints || []).length + ' joints');
  // Mesh -> material assignment BY NAME (mesh order varies by .mcd).
  const matByMesh = {};
  (glb.meshes || []).forEach(x => {
    matByMesh[x.name] = (glb.materials[x.primitives[0].material] || {}).name;
  });
  check(file + ': body mesh -> ' + preL + '_b0, head mesh -> ' + preL + '_' + hv,
    matByMesh['C0_' + pre + '_b0'] === preL + '_b0' && matByMesh['C0_' + pre + '_' + hv] === preL + '_' + hv,
    JSON.stringify(matByMesh));
  const nodeNames = (glb.nodes || []).map(n => n.name);
  if (typeof poseBones !== 'undefined') {
    const missing = poseBones.filter(b => !nodeNames.includes(b));
    check(file + ': every SEAT_POSE bone exists in the GLB skeleton', missing.length === 0,
      missing.length ? 'missing: ' + missing.join(', ') : poseBones.length + ' bones');
  }
  // Skeleton anatomy gate (REGRESSION test for the converter Euler-order
  // bug, 2026-11-21: the old Rx*Ry*Rz composition scrambled the joints —
  // spine below the hips, knees above the hips — while the bind pose still
  // rendered fine, because the IBMs were self-consistent. Any bone rotation
  // then deformed around wrong pivots. The fixed ZYX converter puts the
  // joints where anatomy says. All 14 bodies share the 2.016 m rig, so the
  // measured values are the same for every GLB (head 1.78, hips 1.09,
  // shoulder 1.55, foot 0.10).)
  const jointY = jointWorldY(glb.nodes || []);
  const anatOk =
    jointY.J_Head > jointY.J_Neck && jointY.J_Neck > jointY.J_Chest &&
    jointY.J_Chest > jointY.J_Hips &&
    jointY.J_Hips > jointY.J_Knee_L && jointY.J_Knee_L > jointY.J_Foot_L &&
    jointY.J_Hips > jointY.J_Knee_R && jointY.J_Knee_R > jointY.J_Foot_R &&
    jointY.J_Shoulder_L > 1.4 && jointY.J_Shoulder_L < 1.7;
  check(file + ': skeleton anatomy: spine goes UP, legs go DOWN (Euler-order gate)', anatOk,
    'head=' + (jointY.J_Head || 0).toFixed(2) + ' hips=' + (jointY.J_Hips || 0).toFixed(2) +
    ' kneeL=' + (jointY.J_Knee_L || 0).toFixed(2) + ' footL=' + (jointY.J_Foot_L || 0).toFixed(2) +
    ' shoulderL=' + (jointY.J_Shoulder_L || 0).toFixed(2));
}
glbFiles.forEach(gateGlb);

// ---------- engine files (after the applier runs) ----------
for (const [label, file] of [['src', SRC], ['dist', DIST]]) {
  if (!fs.existsSync(file)) { check(label + ' engine file exists', false, file); continue; }
  const data = fs.readFileSync(file, 'utf8');
  const count = (data.match(/BANNON_CROWD_2K_REAL/g) || []).length;
  check(label + ': 2K-REAL brick present', data.includes('BANNON_CROWD_2K_REAL') || data.includes('2K-REAL (CROWD lane, 2026-11-21)'), count + ' mentions');
  check(label + ': old-crowd ramp fix applied (guards -Z)',
    data.includes('if(pz<-3.0 && Math.abs(px)<2.2)'));
  check(label + ': old ramp bug gone (no pz>3.0 guard)', !data.includes('if(pz>3.0 && Math.abs(px)<2.2)'));
}
if (fs.existsSync(SRC) && fs.existsSync(DIST)) {
  const a = fs.readFileSync(SRC, 'utf8'), b = fs.readFileSync(DIST, 'utf8');
  const marker = '<!-- BANNON · 2K CROWD (web-upgrade workstream';
  const ia = a.indexOf(marker), ib = b.indexOf(marker);
  if (ia !== -1 && ib !== -1) {
    const ra = a.slice(ia, a.indexOf('</script>', ia) + '</script>'.length);
    const rb = b.slice(ib, b.indexOf('</script>', ib) + '</script>'.length);
    check('brick byte-identical in src and dist', ra === rb, ra.length + ' bytes');
  } else {
    check('brick byte-identical in src and dist', false, 'marker missing in one file');
  }
}

console.log(`\n${pass} passed, ${fail} failed`);
process.exit(fail ? 1 : 0);
