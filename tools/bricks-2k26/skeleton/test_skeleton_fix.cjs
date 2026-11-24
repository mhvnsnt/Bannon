#!/usr/bin/env node
/* test_skeleton_fix.cjs — headless tests for lane C (F3/F5/F7).
 * Run: node test_skeleton_fix.cjs [engine-path]
 *   engine-path defaults to BANNON_v150.skeleton.html in this dir.
 * No browser, no network. Real engine functions are extracted from the
 * spliced engine (sampleBones, clipFadeWeight, __normBoneKey,
 * __buildBoneNorm, __boneOf); real clip JSONs (CDG2, spinebuster pair)
 * and the real joint-hash map drive the rotation probes.
 * Exit 0 = all pass, 1 = any fail. Counts are printed at the end.
 */
'use strict';
const fs = require('fs');
const path = require('path');

const DIR = __dirname;
const WS = process.env.HOME + '/workspace';
const ENGINE_PATH = process.argv[2] ? path.resolve(process.argv[2])
  : path.join(DIR, 'BANNON_v150.skeleton.html');
const ENGINE = fs.readFileSync(ENGINE_PATH, 'utf8');
const FRAG_PATH = path.join(DIR, '_frag_BANNON_SKELETON_FIX.js');
const SHIM_PATH = WS + '/bannon-animations-live/_frag_BANNON_ANIM_LIVE.js';
const HASH_PATH = WS + '/bannon-424-merge-prep/combined-proof/assets/moves/2k26/clip-joint-hashes.json';
const CDG2_PATH = WS + '/bannon-modded-move-packs/decoded/raw/3F4D42E950B75DE4.json';
const SPINE_ATK_PATH = WS + '/bannon-playtest-fixes-staging/G-sourcing/staged/2k26-priority/5A7CD27FB559D1AE.json';
const SPINE_RECV_PATH = WS + '/bannon-playtest-fixes-staging/G-sourcing/staged/2k26-priority/A552E676C224761D.json';

let PASS = 0, FAIL = 0;
const failures = [];
function check(name, cond, detail){
  if(cond){ PASS++; console.log('  PASS ' + name + (detail ? ' — ' + detail : '')); }
  else { FAIL++; failures.push(name); console.log('  FAIL ' + name + (detail ? ' — ' + detail : '')); }
}
function eq(a, b, eps){ return Math.abs(a - b) <= (eps == null ? 1e-9 : eps); }

/* ---------- extract a real engine function by brace matching ---------- */
/* Skips '...' "..." `...`, // and /* *\/ comments. Safe for the extracted
 * functions (none contains a brace inside a string/regex). */
function extractFunction(src, startIdx){
  let i = src.indexOf('{', startIdx);
  if(i < 0) throw new Error('no { after ' + startIdx);
  let depth = 0, state = null, esc = false;
  for(let j = i; j < src.length; j++){
    const c = src[j], n = src[j + 1];
    if(state === 'sq' || state === 'dq' || state === 'bt'){
      if(esc){ esc = false; continue; }
      if(c === '\\'){ esc = true; continue; }
      if((state === 'sq' && c === "'") || (state === 'dq' && c === '"') ||
         (state === 'bt' && c === '`')) state = null;
      continue;
    }
    if(state === 'lc'){ if(c === '\n') state = null; continue; }
    if(state === 'bc'){ if(c === '*' && n === '/'){ state = null; j++; } continue; }
    if(c === "'") state = 'sq';
    else if(c === '"') state = 'dq';
    else if(c === '`') state = 'bt';
    else if(c === '/' && n === '/') state = 'lc';
    else if(c === '/' && n === '*') state = 'bc';
    else if(c === '{') depth++;
    else if(c === '}'){ depth--; if(depth === 0) return src.slice(startIdx, j + 1); }
  }
  throw new Error('unbalanced braces from ' + startIdx);
}
function extractNamed(src, code){
  const i = src.indexOf(code);
  if(i < 0) throw new Error('not found in engine: ' + code);
  return extractFunction(src, i);
}

/* Real engine pieces (from the SPLICED engine, so the alias + authority
 * edits they interact with are the shipped ones). */
const NORM_SRC = extractNamed(ENGINE, 'window.__normBoneKey = function');
const XCONV_SRC = extractNamed(ENGINE, 'var _XCONV = {');
const BUILDNORM_SRC = extractNamed(ENGINE, 'window.__buildBoneNorm = function');
const BONEOF_SRC = extractNamed(ENGINE, 'window.__boneOf = function');
const FADE_SRC = extractNamed(ENGINE, 'function clipFadeWeight(phase)');
const SAMPLEBONES_SRC = extractNamed(ENGINE, 'function sampleBones(clip, t)');

/* ---------- minimal quaternion math (three.js formulas, test-side) ---------- */
function qmul(a, b){ /* [x,y,z,w] */
  return [a[3]*b[0]+a[0]*b[3]+a[1]*b[2]-a[2]*b[1],
          a[3]*b[1]-a[0]*b[2]+a[1]*b[3]+a[2]*b[0],
          a[3]*b[2]+a[0]*b[1]-a[1]*b[0]+a[2]*b[3],
          a[3]*b[3]-a[0]*b[0]-a[1]*b[1]-a[2]*b[2]];
}
function eulerXYZToQ(e){ /* three.js Euler 'XYZ' -> quaternion */
  const cx = Math.cos(e[0]/2), sx = Math.sin(e[0]/2);
  const cy = Math.cos(e[1]/2), sy = Math.sin(e[1]/2);
  const cz = Math.cos(e[2]/2), sz = Math.sin(e[2]/2);
  return [sx*cy*cz - cx*sy*sz, cx*sy*cz + sx*cy*sz, cx*cy*sz - sx*sy*cz,
          cx*cy*cz + sx*sy*sz];
}
function qAngle(a, b){ /* angle between two quaternions, radians */
  let d = a[0]*b[0]+a[1]*b[1]+a[2]*b[2]+a[3]*b[3];
  d = Math.min(1, Math.abs(d));
  return 2 * Math.acos(d);
}
const IDENT_Q = [0, 0, 0, 1];

/* ---------- shared fixtures ---------- */
const jointHashes = JSON.parse(fs.readFileSync(HASH_PATH, 'utf8')).hash_to_joint;
const hashByName = {};
Object.keys(jointHashes).forEach(h => { hashByName[jointHashes[h]] = h; });

/* The canonical 52 Mixamo track names in a baked studio clip
 * (audit C5: 52 bone tracks per key). Count check: 6 torso/head +
 * 8 per side x2 limbs + 30 finger tracks = 52. */
const MIXAMO_52 = ['mixamorigHips','mixamorigSpine','mixamorigSpine1','mixamorigSpine2',
  'mixamorigNeck','mixamorigHead',
  'mixamorigLeftShoulder','mixamorigLeftArm','mixamorigLeftForeArm','mixamorigLeftHand',
  'mixamorigLeftHandThumb1','mixamorigLeftHandThumb2','mixamorigLeftHandThumb3',
  'mixamorigLeftHandIndex1','mixamorigLeftHandIndex2','mixamorigLeftHandIndex3',
  'mixamorigLeftHandMiddle1','mixamorigLeftHandMiddle2','mixamorigLeftHandMiddle3',
  'mixamorigLeftHandRing1','mixamorigLeftHandRing2','mixamorigLeftHandRing3',
  'mixamorigLeftHandPinky1','mixamorigLeftHandPinky2','mixamorigLeftHandPinky3',
  'mixamorigRightShoulder','mixamorigRightArm','mixamorigRightForeArm','mixamorigRightHand',
  'mixamorigRightHandThumb1','mixamorigRightHandThumb2','mixamorigRightHandThumb3',
  'mixamorigRightHandIndex1','mixamorigRightHandIndex2','mixamorigRightHandIndex3',
  'mixamorigRightHandMiddle1','mixamorigRightHandMiddle2','mixamorigRightHandMiddle3',
  'mixamorigRightHandRing1','mixamorigRightHandRing2','mixamorigRightHandRing3',
  'mixamorigRightHandPinky1','mixamorigRightHandPinky2','mixamorigRightHandPinky3',
  'mixamorigLeftUpLeg','mixamorigLeftLeg','mixamorigLeftFoot','mixamorigLeftToeBase',
  'mixamorigRightUpLeg','mixamorigRightLeg','mixamorigRightFoot','mixamorigRightToeBase'];

function fakeBone(name, pos){
  return { name: name, isBone: true, position: pos ? pos.slice() : [0, 0, 0],
    quaternion: IDENT_Q.slice(), userData: { restQuat: IDENT_Q.slice() },
    getWorldPosition: function(v){ v.set(this.position[0], this.position[1], this.position[2]); return v; } };
}
class V3 {
  constructor(){ this.x = 0; this.y = 0; this.z = 0; }
  set(x, y, z){ this.x = x; this.y = y; this.z = z; return this; }
}
/* A stub 2K GLB model: boneByName keyed lowercased (as _bindFighterGltf
 * files them), every J_ joint from clip-joint-hashes.json. */
function stub2KModel(){
  const BN = {};
  Object.keys(jointHashes).forEach(h => {
    const n = jointHashes[h];
    BN[n.toLowerCase()] = fakeBone(n);
  });
  return { userData: { boneByName: BN, mapped: [], rig2k: true } };
}

console.log('== §A fragment loads ==');
const frag = require(FRAG_PATH);
check('A1 fragment exports API v1.0.0', frag.VERSION === '1.0.0', 'v' + frag.VERSION);
check('A2 18 retarget joints incl J_Hips', frag.JOINTS_18.length === 18 && frag.JOINTS_18[0] === 'J_Hips',
  frag.JOINTS_18.length + ' joints, first=' + frag.JOINTS_18[0]);
check('A3 alias table present', Object.keys(frag.MIXAMO_J_ALIAS).length >= 20,
  Object.keys(frag.MIXAMO_J_ALIAS).length + ' entries');
check('A4 status() fail-closed with no window', (function(){
  try{ const s = frag.status(); return s.live === false && s.installs.boneNormAlias === false; }
  catch(e){ return false; }
})());

console.log('== §B splice output ==');
check('B1 marker x1', ENGINE.split('<!-- BANNON · BANNON_SKELETON_FIX -->').length - 1 === 1);
check('B2 fragment is last brick before </html>',
  ENGINE.lastIndexOf('</html>') > ENGINE.lastIndexOf('BANNON_SKELETON_FIX'));
check('B3 helper call sites x6', (ENGINE.match(/BANNON_SKELETON_FIX\.__clipDriving/g) || []).length === 6);
check('B4 J_Hips row present',
  ENGINE.indexOf("[['J_Hips','mixamorigHips','Hips','hips'], 'pelvis','spineLow'],") >= 0);
check('B5 spine rows fixed',
  ENGINE.indexOf("['mixamorigSpine','Spine','spine_01','J_Spine1'],   'pelvis','spineLow'],") >= 0 &&
  ENGINE.indexOf("['mixamorigSpine1','Spine1','spine_02','J_Spine2'], 'spineLow','spineMid'],") >= 0 &&
  ENGINE.indexOf("['mixamorigSpine2','Spine2','spine_03','Chest','J_Chest'], 'spineMid','chest'],") >= 0);
check('B6 old spine rows gone (no pelvis->spineMid / spineLow->chest left)',
  ENGINE.indexOf("'pelvis','spineMid']") < 0 && ENGINE.indexOf("'spineLow','chest']") < 0);
check('B7 old standalone 120ms authority lines gone (fallbacks keep the text inline, guarded)',
  ENGINE.indexOf("const _clipDriving = !!(this._clipDriveAt") < 0 &&
  ENGINE.indexOf("if (this._clipDriveAt && (performance.now() - this._clipDriveAt) < 120) return;") < 0 &&
  ENGINE.indexOf("var _clipDriving = !!(f._clipDriveAt") < 0 &&
  ENGINE.indexOf("if (owner && owner._clipDriveAt && ((typeof performance") < 0);
check('B8 native-pose hold is opt-in only',
  ENGINE.indexOf('window.GLB_NATIVE_POSE===true') >= 0 &&
  ENGINE.indexOf('window.GLB_NATIVE_POSE!==false') < 0);
check('B9 old 60ms crossfade line replaced (fallback keeps the text inline, guarded)',
  ENGINE.indexOf("        if (!(this._clipDriveAt && (performance.now() - this._clipDriveAt) < 60)){") < 0);
check('B10 12ms higher-layer gate deliberately untouched',
  ENGINE.indexOf("(now - f._clipDriveAt) < 12") >= 0);
check('B11 src twin identical', (function(){
  /* The twin lives next to the ENGINE under test, not next to this
     file: in the workspace it is BANNON_v150.skeleton.src.html next to
     BANNON_v150.skeleton.html; in the merge job it is
     BANNON_v150.src.html next to BANNON_v150.html (the playtest
     driver writes it byte-identical — see §I I4, which proves the
     splice writes the twin in place). A missing twin fails the check,
     never crashes the harness. */
  const twinPath = path.join(path.dirname(ENGINE_PATH),
    path.basename(ENGINE_PATH).replace(/\.html$/, '.src.html'));
  if (!fs.existsSync(twinPath)) return false;
  return fs.readFileSync(twinPath, 'utf8') === ENGINE;
})());
check('B12 earlier bricks still x1',
  ENGINE.split('<!-- BANNON · BANNON_ANIM_LIVE -->').length - 1 === 1 &&
  ENGINE.split('<!-- BANNON · BANNON_TOUCH_DELIVER -->').length - 1 === 1 &&
  ENGINE.split('<!-- BANNON · BANNON_STRUGGLE_OUT -->').length - 1 === 1);

/* ---------- build a stub window with the REAL engine functions ---------- */
const win = {
  fighters: [],
  THREE: { Vector3: V3 },
  CLIP_FADE_FLOOR: undefined,
  BANNON_YAW_DETECT: undefined,
  GLB_NATIVE_POSE: undefined,
};
global.window = win;
/* Evaluate the real engine sources into the stub window — in ONE shared
 * scope, because __buildBoneNorm closes over the engine's var _XCONV. */
const _enginePieces = [NORM_SRC, XCONV_SRC, BUILDNORM_SRC, BONEOF_SRC, FADE_SRC, SAMPLEBONES_SRC].join('\n');
const _engineOut = new Function('window',
  _enginePieces + '\n;return { clipFadeWeight: clipFadeWeight, sampleBones: sampleBones };')(win);
const fadeFn = _engineOut.clipFadeWeight;
win.__clipFadeWeight = fadeFn;
const sampleBones = _engineOut.sampleBones;

/* Fake studioApplyClipPose (the REAL one stamps _clipDriveAt and sets
 * clipBones/clipW — this fake does exactly those two observable things
 * so the wrapper's stamp + floor can be measured). */
let lastDrive = null;
win.studioApplyClipPose = function(f, clip, phase, weight){
  const w = (weight == null) ? fadeFn(phase) : Math.max(0, Math.min(1, weight));
  f._clipDriveAt = (typeof performance !== 'undefined' ? performance.now() : Date.now());
  if(f.model){
    const b = sampleBones(clip, phase * (clip.dur || 1));
    if(b) f.model.userData.clipBones = b;
    f.model.userData.clipW = w;
  }
  lastDrive = { weight: w, phase: phase };
  return { weight: w };
};
/* Fake _bindFighterGltf: adopts the stub container as the fighter model. */
win._bindFighterGltf = function(side, url, name, gltf, reqFighter, reqId){
  if(reqFighter && reqFighter._stubModel) reqFighter.model = reqFighter._stubModel;
  return true;
};
/* Fake Fighter with a playAnimClip the fragment can wrap. */
function FakeFighter(){ this.state = 'idle'; this.name = 'TEST'; this._clipDriveAt = null; }
FakeFighter.prototype.playAnimClip = function(categoryKey, opts){ return { played: categoryKey }; };
win.Fighter = FakeFighter;
win.ANIM_LIB = [{ category: 'MOD_test', clip: { name: 'MOD_test', duration: 2.0 }, fighter: null }];

/* Now load the fragment against the stub window (installers run). */
delete require.cache[FRAG_PATH];
const fragW = require(FRAG_PATH);

console.log('== §C Mixamo<->J_ alias: 52 tracks on a 2K model ==');
check('C1 fragment installed boneNorm alias in stub window',
  win.BANNON_SKELETON_FIX && win.BANNON_SKELETON_FIX.status().installs.boneNormAlias === true);
check('C2 MIXAMO_52 fixture really is 52', MIXAMO_52.length === 52, MIXAMO_52.length + ' names');
(function(){
  const model = stub2KModel();
  const resolved = [], missed = [];
  MIXAMO_52.forEach(nm => {
    const b = win.__boneOf(model, nm);
    (b ? resolved : missed).push(nm);
  });
  check('C3 22 of 52 Mixamo tracks resolve on a 2K GLB (was 0)',
    resolved.length === 22, resolved.length + ' resolved, ' + missed.length + ' missed');
  check('C4 every core bone resolves (hips/spine/arms/legs/feet)',
    ['mixamorigHips','mixamorigSpine','mixamorigSpine1','mixamorigSpine2','mixamorigNeck','mixamorigHead',
     'mixamorigLeftArm','mixamorigLeftForeArm','mixamorigLeftHand','mixamorigLeftUpLeg','mixamorigLeftLeg',
     'mixamorigLeftFoot','mixamorigLeftToeBase','mixamorigRightShoulder'].every(nm => resolved.indexOf(nm) >= 0));
  check('C5 only finger tracks miss (30, no finger bones in the rig)',
    missed.length === 30 && missed.every(nm => /Thumb|Index|Middle|Ring|Pinky/.test(nm)),
    missed.length + ' missed, all fingers: ' + missed.every(nm => /Thumb|Index|Middle|Ring|Pinky/.test(nm)));
  check('C6 J_ names still resolve directly (no regression)',
    ['J_Hips','J_Spine1','J_Spine2','J_Chest','J_Neck','J_Head','J_Shoulder_L','J_Elbow_L',
     'J_Wrist_L','J_Leg_L','J_Knee_L','J_Foot_L'].every(nm => !!win.__boneOf(model, nm)));
  check('C7 a Mixamo-model lookup still works the other way (J_ query on Mixamo bones)',
    (function(){
      const BN = {};
      MIXAMO_52.forEach(nm => { BN[nm.toLowerCase()] = fakeBone(nm); });
      const mixModel = { userData: { boneByName: BN } };
      return !!win.__boneOf(mixModel, 'J_Shoulder_L') && !!win.__boneOf(mixModel, 'J_Spine1');
    })());
})();

console.log('== §D J_Hips rotation tracking probe (studio path, strike) ==');
(function(){
  /* Synthetic strike clip in baked studio format: 2 keys, 0.5 s.
   * Hips rotate (rx ramp 0 -> 0.6 rad), left arm swings, spine twists.
   * Bones are Mixamo-named, exactly as core.json bakes them. */
  const clip = { dur: 0.5, keys: [
    { t: 0, pose: {}, bones: {
      mixamorigHips: { rx: 0, ry: 0, rz: 0 },
      mixamorigLeftArm: { rx: 0, ry: 0, rz: 0 },
      mixamorigSpine: { rx: 0, ry: 0, rz: 0 } } },
    { t: 0.5, pose: {}, bones: {
      mixamorigHips: { rx: 0.6, ry: 0.25, rz: 0 },
      mixamorigLeftArm: { rx: -1.1, ry: 0, rz: 0.4 },
      mixamorigSpine: { rx: 0.3, ry: -0.2, rz: 0 } } }
  ]};
  const model = stub2KModel();
  const fighter = { state: 'attack', model: model, _clipDriveAt: null };
  /* Drive at phase 0.25 and 0.75 through the REAL sampleBones +
   * REAL __boneOf, then the clip block's own composition (copied
   * verbatim from updateFighterModel: absolute branch copies _qq,
   * offset branch is restQuat * _qq). The studio clip here is OFFSET
   * family (clipAbs false), so rest * clip. */
  function driveAt(phase){
    win.studioApplyClipPose(fighter, clip, phase, undefined);
    const cb = model.userData.clipBones;
    const out = {};
    Object.keys(cb).forEach(trackName => {
      const b = win.__boneOf(model, trackName);
      if(!b) return;
      const c = cb[trackName];
      const qq = eulerXYZToQ([c.rx || 0, c.ry || 0, c.rz || 0]);
      out[trackName] = qmul(b.userData.restQuat, qq); /* rest * clip */
      b.quaternion = out[trackName];
    });
    return out;
  }
  const q25 = driveAt(0.25);
  const hips25 = q25['mixamorigHips'];
  const q75 = driveAt(0.75);
  const hips75 = q75['mixamorigHips'];
  check('D1 J_Hips bone resolves in the strike clip (was: dropped)',
    !!hips25 && !!hips75, 'J_Hips quaternion present at both phases');
  check('D2 J_Hips rotation tracks the clip (angle grows with phase)',
    hips25 && hips75 && qAngle(hips75, IDENT_Q) > qAngle(hips25, IDENT_Q) + 0.05,
    'angle@0.25=' + (hips25 ? qAngle(hips25, IDENT_Q).toFixed(3) : 'n/a') +
    ' angle@0.75=' + (hips75 ? qAngle(hips75, IDENT_Q).toFixed(3) : 'n/a'));
  check('D3 J_Hips rotation equals the clip value (rest is identity)',
    hips75 && eq(qAngle(hips75, eulerXYZToQ([0.50625, 0.2109375, 0])), 0, 1e-6),
    'sampled rx 0.50625/ry 0.21094 at phase 0.75 (smoothstep 0.84375 x clip 0.6/0.25)');
  check('D4 spine + arm bones also driven in the same strike',
    !!q75['mixamorigSpine'] && !!q75['mixamorigLeftArm']);
  check('D5 clipW recorded on the model (fade weight flows through)',
    typeof model.userData.clipW === 'number' && model.userData.clipW > 0,
    'clipW=' + model.userData.clipW);
})();

console.log('== §E clip authority: state-based, not 120 ms ==');
(function(){
  const fighter = { state: 'attack', model: { userData: {} }, _clipDriveAt: null };
  const clip = { dur: 2.0, keys: [{ t: 0, pose: {}, bones: {} }, { t: 2.0, pose: {}, bones: {} }] };
  const t0 = performance.now();
  win.studioApplyClipPose(fighter, clip, 0.5, undefined);
  const stamp = fighter._clipDriveAt;
  check('E1 drive stamps state + backstop',
    fighter._clipDriveState === 'attack' && fighter._clipDriveUntil > stamp,
    'state=' + fighter._clipDriveState + ' until-stamp=+' + Math.round(fighter._clipDriveUntil - stamp) + 'ms (remaining 1.0s + 500ms)');
  /* 5 s later, same state, clip still has time left (6 s clip driven at
   * phase 0.1 -> backstop = stamp + 5.9 s): old 120 ms rule says dead;
   * new rule says driving. This is the owner's phone: frame gaps of
   * seconds must not kill a clip mid-play. */
  const longClip = { dur: 6.0, keys: [{ t: 0, pose: {}, bones: {} }, { t: 6.0, pose: {}, bones: {} }] };
  win.studioApplyClipPose(fighter, longClip, 0.1, undefined);
  const stamp2 = fighter._clipDriveAt;
  check('E2 authority survives a 5 s frame gap while state is unchanged (owner phone)',
    fragW.__clipDriving(fighter, stamp2 + 5000) === true &&
    (stamp2 + 5000 - fighter._clipDriveAt) >= 120);
  check('E3 authority ends the moment the state changes',
    (function(){ const f2 = Object.assign({}, fighter, { state: 'idle' }); return fragW.__clipDriving(f2, stamp + 100) === false; })());
  check('E4 backstop ends authority after remaining time + 500 ms with no state change',
    fragW.__clipDriving(fighter, fighter._clipDriveUntil + 1) === false);
  check('E5 no stamp at all -> not driving',
    fragW.__clipDriving({ state: 'attack' }) === false);
  /* Fade floor through the wrapped applier. */
  const f2 = { state: 'attack', model: { userData: {} }, _clipDriveAt: null };
  win.studioApplyClipPose(f2, clip, 0.95, undefined);
  check('E6 fade floor: phase 0.95 keeps weight >= 0.35 (old fade ~0.21)',
    lastDrive.weight >= 0.35, 'weight=' + lastDrive.weight.toFixed(3) + ' (old ' + fadeFn(0.95).toFixed(3) + ')');
  win.studioApplyClipPose(f2, clip, 0.5, undefined);
  check('E7 mid-clip weight still 1.0', eq(lastDrive.weight, 1.0, 1e-9), 'weight=' + lastDrive.weight);
  win.studioApplyClipPose(f2, clip, 0, undefined);
  check('E8 phase 0 still starts at 0 (fade kept)', eq(lastDrive.weight, 0, 1e-9), 'weight=' + lastDrive.weight);
  win.CLIP_FADE_FLOOR = 0;
  win.studioApplyClipPose(f2, clip, 0.95, undefined);
  check('E9 CLIP_FADE_FLOOR=0 restores the old fade',
    eq(lastDrive.weight, fadeFn(0.95), 1e-9), 'weight=' + lastDrive.weight.toFixed(3));
  win.CLIP_FADE_FLOOR = undefined;
  /* playAnimClip stamp (mixer path). */
  const ff = new FakeFighter();
  ff.state = 'attack';
  ff.playAnimClip('MOD_test', { loop: false });
  check('E10 mixer play stamps authority (one-shot: dur + 500 ms)',
    ff._clipDriveState === 'attack' && ff._clipDriveUntil > performance.now(),
    'until-now=+' + Math.round(ff._clipDriveUntil - performance.now()) + 'ms');
  const ff2 = new FakeFighter();
  ff2.state = 'idle';
  ff2.playAnimClip('MOD_test', { loop: true });
  check('E11 mixer loop owns the pose until state change (long backstop)',
    ff2._clipDriveUntil - performance.now() > 3600000 - 1000);
})();

console.log('== §F yaw: measured front, canon fallback ==');
(function(){
  check('F1 front -X measures +PI', eq(fragW.measureYawOffset([-1, 0]), Math.PI, 1e-9));
  check('F2 front +X measures 0', eq(fragW.measureYawOffset([1, 0]), 0, 1e-9));
  check('F3 front -Z measures -PI/2', eq(fragW.measureYawOffset([0, -1]), -Math.PI / 2, 1e-9));
  check('F4 no front -> null', fragW.measureYawOffset(null) === null);
  check('F5 canon batch fallback: BANNON.glb -> PI',
    fragW.canonBatchYaw('assets/models/BANNON.glb', 'BANNON.glb') === Math.PI);
  check('F6 canon batch fallback: MAIME_tattered -> PI',
    fragW.canonBatchYaw('assets/models/MAIME_tattered.glb', null) === Math.PI);
  check('F7 non-canon file -> null (no guessing)',
    fragW.canonBatchYaw('assets/models/VIPER.glb', 'VIPER.glb') === null);
  /* Full bind path through the wrapped _bindFighterGltf: a 2K model
   * authored front-on -X (jaw + toes at -X of head/feet). */
  const model = stub2KModel();
  model.userData.mapped = [{ bone: fakeBone('J_Hips'), fromJ: 'pelvis', toJ: 'spineLow', isLimb: true }];
  model.userData.boneByName['j_head'].position = [0, 1.7, 0];
  model.userData.boneByName['j_jaw'] = fakeBone('J_Jaw', [-0.021, 1.68, 0]);
  model.userData.boneByName['j_foot_l'].position = [0, 0.1, 0.12];
  model.userData.boneByName['j_toe_l'] = fakeBone('J_Toe_L', [-0.08, 0.1, 0.12]);
  model.userData.boneByName['j_foot_r'].position = [0, 0.1, -0.12];
  model.userData.boneByName['j_toe_r'] = fakeBone('J_Toe_R', [-0.08, 0.1, -0.12]);
  const fighter = { state: 'idle', _stubModel: model, model: null };
  win._bindFighterGltf('p1', 'assets/models/TEST_2K.glb', 'TEST', null, fighter, 1);
  check('F8 bind sets yawOffset=+PI for a -X-front 2K model',
    eq(model.userData.yawOffset, Math.PI, 0.001), 'yawOffset=' + model.userData.yawOffset);
  check('F9 bind marks the J_Hips entry spine-like (isLimb=false)',
    model.userData.mapped[0].isLimb === false);
  check('F10 bind records the measurement', model.userData.yawMeasured === true);
  /* A +X-front model measures 0 — no change from the old behaviour. */
  const model2 = stub2KModel();
  model2.userData.mapped = [];
  model2.userData.boneByName['j_head'].position = [0, 1.7, 0];
  model2.userData.boneByName['j_jaw'] = fakeBone('J_Jaw', [0.021, 1.68, 0]);
  const fighter2 = { state: 'idle', _stubModel: model2, model: null };
  win._bindFighterGltf('p1', 'assets/models/TEST_2K.glb', 'TEST', null, fighter2, 2);
  check('F11 +X-front model measures yawOffset=0 (no-op)',
    eq(model2.userData.yawOffset, 0, 0.001), 'yawOffset=' + model2.userData.yawOffset);
})();

console.log('== §G toBannonClipBones on real 2K26 clips ==');
(function(){
  const cdg2 = JSON.parse(fs.readFileSync(CDG2_PATH, 'utf8'));
  const atk = JSON.parse(fs.readFileSync(SPINE_ATK_PATH, 'utf8'));
  const recv = JSON.parse(fs.readFileSync(SPINE_RECV_PATH, 'utf8'));
  [['CDG2 attacker', cdg2], ['Spinebuster attacker (motion 50179)', atk],
   ['Spinebuster receiver (FK-evidenced)', recv]].forEach(([label, clip]) => {
    const r = fragW.toBannonClipBones(clip, jointHashes, { sampleCount: 24 });
    check('G1 ' + label + ': ok, 18 joints', r.ok === true && r.stats.mappedJoints === 18,
      'mapped=' + (r.stats && r.stats.mappedJoints) + ' frames=' + r.frames);
    check('G2 ' + label + ': 24 sampled keys, all Euler finite',
      r.keys.length === 24 && r.keys.every(k =>
        Object.keys(k.bones).every(j => isFinite(k.bones[j].rx) && isFinite(k.bones[j].ry) && isFinite(k.bones[j].rz))));
    check('G3 ' + label + ': J_Hips rotation varies across the clip (tracking)',
      (function(){
        const angs = r.keys.map(k => {
          const b = k.bones['J_Hips'];
          return Math.hypot(b.rx, b.ry, b.rz);
        });
        const spread = Math.max.apply(null, angs) - Math.min.apply(null, angs);
        return spread > 0.1;
      })());
    check('G4 ' + label + ': marked absolute (copy, not rest*clip)', r.absolute === true);
  });
  check('G5 bad shape refuses', fragW.toBannonClipBones({}, jointHashes).ok === false);
  check('G6 no mappable joints refuses',
    fragW.toBannonClipBones({ bones: [{ hash: 'deadbeef', q: [[1, 0, 0, 0]] }], frames: 1 }, jointHashes).ok === false);
})();

console.log('== §H mixer path already carries J_Hips (anim-live shim) ==');
(function(){
  const clip = JSON.parse(fs.readFileSync(CDG2_PATH, 'utf8'));
  const byHash = {};
  Object.keys(jointHashes).forEach(h => { byHash[h.toUpperCase()] = jointHashes[h]; });
  win.BANNON_CLIPS2K26 = {
    trackName: function(hash){ return byHash[String(hash).toUpperCase().replace(/^0X/, '')] || null; },
    loadClipAnim: function(h){ return Promise.resolve({ ok: true, clip: clip }); }
  };
  /* The stub window carries a minimal THREE (Vector3, for the bind test).
   * The shim's no-THREE branch returns plain-object tracks, which is what
   * this probe wants — so drop THREE for the shim call. */
  win.THREE = null;
  delete require.cache[SHIM_PATH];
  const shim = require(SHIM_PATH);
  shim.buildThreeClip('3F4D42E950B75DE4').then(function(bc){
    check('H1 shim builds the CDG2 clip', bc.ok === true, 'tracks=' + bc.tracks + ' joints=' + bc.joints);
    const names = bc.clip.tracks.map(t => t.name);
    check('H2 J_Hips.quaternion track present (rotation copy)',
      names.indexOf('J_Hips.quaternion') >= 0);
    check('H3 J_Hips.position track present',
      names.indexOf('J_Hips.position') >= 0);
    check('H4 all 18 retarget joints have quaternion tracks',
      fragW.JOINTS_18.every(j => names.indexOf(j + '.quaternion') >= 0));
    check('H5 vector track excluded (tear fix kept)',
      names.every(n => n.indexOf('vector.') !== 0));
    check('H6 J_Root position excluded, root motion stays with the group',
      names.indexOf('J_Root.position') < 0 && names.indexOf('J_Root.quaternion') >= 0);
    finish();
  }).catch(function(e){
    check('H1 shim builds the CDG2 clip', false, 'threw: ' + (e && e.message));
    finish();
  });
})();

console.log('== §I splice in-place mode (repo variant) ==');
(function(){
  const os = require('os'), cp = require('child_process');
  const tmp = fs.mkdtempSync(path.join(os.tmpdir(), 'skel-inplace-'));
  const copy = path.join(tmp, 'BANNON_v150.html');
  fs.copyFileSync(ENGINE_PATH, copy);
  const before = fs.readFileSync(copy, 'utf8');
  const r = cp.spawnSync('python3', [path.join(DIR, 'splice_skeleton_fix.py'), copy],
    { encoding: 'utf8' });
  check('I1 in-place run exits 0', r.status === 0, (r.stderr || '').slice(0, 200));
  const after = fs.readFileSync(copy, 'utf8');
  check('I2 in-place run is a no-op on an already-spliced engine', after === before);
  check('I3 in-place run reports skips', /SKIP/.test(r.stdout));
  check('I4 src twin written in place (BANNON_v150.src.html)',
    fs.existsSync(path.join(tmp, 'BANNON_v150.src.html')));
  fs.rmSync(tmp, { recursive: true, force: true });
})();

function finish(){
  console.log('\n== RESULT ==');
  console.log('PASS ' + PASS + '  FAIL ' + FAIL);
  if(failures.length) console.log('failed: ' + failures.join(', '));
  process.exitCode = FAIL ? 1 : 0;
  process.exit(process.exitCode);
}
