/* Headless proof for the Bannon root-motion / foot-plant / mixer brick.
   ~/workspace/bannon-playtest-fixes-staging/D-rootmotion/test_rootmotion_fixes.cjs
   Run: node test_rootmotion_fixes.cjs   (exit 0 = all checks pass)

   What it proves, and how honestly:
   - Root motion: rootMotionFromRecord() cross-checked EXACTLY against
     the engine's own toBannonClipFixed() on real 2K26 clips in hand
     (powerbomb 1145318C3C435AC2, spinebuster-4 attacker 5A7CD27FB559D1AE
     + receiver A552E676C224761D, quick jab 78A4A478D2DD68C5 — the last
     three staged by sourcing lane G). A travelling clip moves the
     fighter's logical position by the clip's travel distance
     (powerbomb 0.3787 m, spinebuster attacker 0.4407 m, jab 0.2666 m);
     the receiver does NOT travel on its own root — its height rides
     J_Hips (0.065 -> 0.9658 m on the spinebuster receiver).
   - Feet: computeFootPlant() on the audit's measured idle numbers
     (left toe 0.194 m, right toe 0.097 m) and on floating/travel cases,
     with the two-bone reach check; kneeBendForDrop() against the law
     of cosines; the runtime applyFootPlant()/settleModel() paths on
     fake fighters (pelvis target + foot targets bend, container only
     settles at the splice sites, never lifts to chase a foot).
   - Mixer: a finished LoopOnce action is faded out + stopped when the
     state returns to idle/walk/run, crossfading into the locomotion
     clip when one exists; no action is left enabled at weight 1.0
     after a state change; looped actions and mid-attack actions are
     never touched.
   - Track names: skinned imports (2K J_* / Mixamo) keep source names;
     only unrigged imports get rig_* renaming.
   - Splice: marker x1, both slide edits + both rename guards in the
     spliced output, unguarded anchors gone.
   This is NOT a live match — live phone proof (spinebuster-4 attacker
   AND receiver visibly moving, feet on the mat during travel) is
   listed in RECORD.md. The per-role root/hips choice and the facing
   convention are [INFERRED] until the in-engine render check settles
   them. */
'use strict';
const fs = require('fs');
const vm = require('vm');
const path = require('path');

/* REPO VARIANT — runs from a repo checkout (merge job on the VM), not the
   sandbox workspace. Repo root = walk up from this file until
   BANNON_v150.html exists (or argv[2] = engine path). Fragments live in
   this same directory; clip JSONs + joint hashes + skeleton ref live
   under assets/moves/2k26/ in the checkout (the clip payload — fail
   closed with a clear error when a proof clip is not in the checkout).
   Logic is otherwise identical to the workspace test — same checks.
   Derived by exact-string replacement (make_repo_variant.py). */
function findRepoRoot(start){
  let d = path.resolve(start);
  for (let i = 0; i < 12; i++){
    if (fs.existsSync(path.join(d, 'BANNON_v150.html'))) return d;
    const up = path.dirname(d);
    if (up === d) break;
    d = up;
  }
  throw new Error('repo root not found: no BANNON_v150.html above ' + start);
}
const ROOT = process.argv[2] ? path.dirname(path.resolve(process.argv[2])) : findRepoRoot(__dirname);
const ENGINE_PATH = process.argv[2] ? path.resolve(process.argv[2]) : path.join(ROOT, 'BANNON_v150.html');
const DIR = __dirname;
/* In the repo variant the engine under test IS the spliced file:
   the merge job runs the repo splice in place, then this test
   against the same file. */
const COMBINED = ENGINE_PATH;
const SPLICED = ENGINE_PATH;
const STAGED = path.join(ROOT, 'assets/moves/2k26/clips-animit');
const POWERBOMB = path.join(STAGED, '1145318C3C435AC2.json');

let failures = 0, passes = 0;
function check(name, cond, detail) {
  console.log((cond ? 'PASS' : 'FAIL') + ' ' + name + (detail != null ? ' — ' + detail : ''));
  if (cond) passes++; else failures++;
}
function approx(a, b, tol) { return Math.abs(a - b) <= tol; }

/* --- load the fragment in a vm with a fake window ------------------------ */
function makeFakeAction(clip, loopOnce) {
  return {
    _clip: clip, loop: loopOnce ? 'once' : 'repeat', clampWhenFinished: !!loopOnce,
    time: 0, enabled: true, weight: 1, playing: false, stopped: false, fadedOut: null,
    getClip() { return this._clip; },
    reset() { this.time = 0; this.enabled = true; this.stopped = false; return this; },
    play() { this.playing = true; return this; },
    stop() { this.stopped = true; this.enabled = false; this.playing = false; return this; },
    fadeOut(d) { this.fadedOut = d; this.weight = 0; return this; },
    fadeIn(d) { this.weight = 1; return this; },
    setLoop() { return this; },
    setEffectiveWeight(w) { this.weight = w; return this; },
  };
}

function FakeFighter(name) {
  this.name = name; this.x = 0; this.z = 0; this.facing = 0; this.state = 'idle';
  this.model = null; this._animActions = {}; this._animCurrent = null;
  this._animMixer = { update: () => {} };
  this.J = { pelvis: { tgt: { x: 0, y: 0.9, z: 0 }, pos: { x: 0, y: 0.9, z: 0 } } };
  this.ftTgtL = { x: 0.05, y: 0.05, z: 0.15 };
  this.ftTgtR = { x: 0.05, y: 0.05, z: -0.15 };
  this.vx = 0; this.vz = 0; this.wantMove = 0; this.running = false;
}
FakeFighter.prototype.playAnimClip = function (categoryKey, opts) {
  const o = opts || {};
  const lib = (global.window && global.window.ANIM_LIB) || [];
  const entry = lib.find(e => e.category === categoryKey);
  if (!entry) return;
  let a = this._animActions[entry.clip.name];
  if (!a) { a = makeFakeAction(entry.clip, !o.loop); this._animActions[entry.clip.name] = a; }
  a.loop = o.loop ? 'repeat' : 'once';
  a.clampWhenFinished = !o.loop;
  a.reset().setEffectiveWeight(o.weight != null ? o.weight : 1).fadeIn(o.fadeIn != null ? o.fadeIn : 0.12).play();
  this._animCurrent = entry.clip.name;
};
FakeFighter.prototype.update = function (dt) {
  for (const k in this._animActions) {
    const a = this._animActions[k];
    if (a.playing && a.enabled && !a.stopped) a.time += dt;
  }
};
FakeFighter.prototype.setState = function (s) { this.state = s; };
FakeFighter.prototype.worldJoint = function (j) {
  if (j === 'ftL') return { x: 0.05, y: this._toeL != null ? this._toeL : 0.097, z: 0.15 };
  if (j === 'ftR') return { x: 0.05, y: this._toeR != null ? this._toeR : 0.194, z: -0.15 };
  if (j === 'pelvis') return { x: this.x, y: 0.9, z: this.z };
  return { x: 0, y: 0, z: 0 };
};

const sandboxWindow = {
  ANIM_LIB: [],
  THREE: { LoopOnce: 2200, LoopRepeat: 2201 },
  Fighter: FakeFighter,
};
sandboxWindow.window = sandboxWindow;
/* The fake Fighter (node side) reads window.ANIM_LIB through the
   node global — point it at the same sandbox window the fragment sees. */
global.window = sandboxWindow;
const sandbox = {
  window: sandboxWindow,
  module: { exports: {} },
  console: console,
  performance: performance,
};
sandbox.global = sandbox;
vm.createContext(sandbox);
vm.runInContext(fs.readFileSync(DIR + '/_frag_BANNON_ROOTMOTION_FIX.js', 'utf8'), sandbox, { filename: 'rootmotion.js' });
const RM = sandbox.window.BANNON_ROOTMOTION;
const FRAG = sandbox.module.exports;

check('fragment loads + exposes API', !!(RM && FRAG && typeof RM.applyRootMotionDelta === 'function' && typeof RM.computeFootPlant === 'function'), 'version ' + (RM && RM.version));
check('fragment installed wrappers', !!FakeFighter.prototype.playAnimClip.__rootmotion && !!FakeFighter.prototype.update.__rootmotion && !!FakeFighter.prototype.setState.__rootmotion, 'play/update/setState wrapped x1');

/* --- real clips + the engine's own toBannonClipFixed for cross-check ----- */
const ENGINE = fs.readFileSync(COMBINED, 'utf8');
function extractScriptBlock(src, marker) {
  const i = src.indexOf(marker);
  if (i < 0) return null;
  const s = src.indexOf('<script>', i);
  const e = src.indexOf('</script>', s);
  return src.slice(s + 8, e);
}
const fixBlock = extractScriptBlock(ENGINE, '<!-- BANNON · BANNON_TOBANNONCLIP_FIX -->');
check('toBannonClipFixed block extractable from engine', !!fixBlock);
const fixSandbox = { window: {}, module: { exports: {} }, console: console };
fixSandbox.window = fixSandbox.window;
vm.createContext(fixSandbox);
vm.runInContext(fixBlock, fixSandbox, { filename: 'tobannonclip.js' });
const TOFIX = fixSandbox.window.BANNON_TOBANNONCLIP_FIX;
check('toBannonClipFixed loads', !!(TOFIX && typeof TOFIX.toBannonClipFixed === 'function'));

/* Joint hashes + skeleton ref come from the repo's own
   assets/moves/2k26/ — the same files the engine fetches at
   runtime. The skeleton ref is an owed deploy item (the
   anim-live kit already needs it for patchToBannonClip); fail
   closed when it is absent. */
const _jhPath = path.join(ROOT, 'assets/moves/2k26/clip-joint-hashes.json');
if (!fs.existsSync(_jhPath)) throw new Error('missing in checkout: ' + _jhPath);
const jointHashes = JSON.parse(fs.readFileSync(_jhPath, 'utf8')).hash_to_joint;
const _skelPath = path.join(ROOT, 'assets/moves/2k26/skeleton_ref_26.json');
if (!fs.existsSync(_skelPath)) throw new Error('missing in checkout: ' + _skelPath + ' — skeleton_ref_26.json is an owed deploy item (see RECORD.md)');
const skel = JSON.parse(fs.readFileSync(_skelPath, 'utf8'));

function loadClip(p) {
  if (!fs.existsSync(p)) throw new Error('missing proof clip in checkout: ' + p + ' — the clip payload rides the deploy (see RECORD.md)');
  return JSON.parse(fs.readFileSync(p, 'utf8'));
}
const powerbomb = loadClip(POWERBOMB);
const spineAtt = loadClip(STAGED + '/5A7CD27FB559D1AE.json');
const spineRecv = loadClip(STAGED + '/A552E676C224761D.json');
const jab = loadClip(STAGED + '/78A4A478D2DD68C5.json');

async function main() {
  /* === A. Root motion from real clips, cross-checked ==================== */
  const pb = RM.rootMotionFromRecord(powerbomb);
  check('A1 powerbomb rootMotionFromRecord ok', pb.ok === true, 'frames ' + pb.frames + ' dur ' + pb.duration.toFixed(2) + 's');
  check('A2 powerbomb total travel 0.3787 m', approx(RM.totalTravel(pb.rootMotion), 0.3787, 0.001), RM.totalTravel(pb.rootMotion).toFixed(4) + ' m');
  const pbFix = TOFIX.toBannonClipFixed(JSON.parse(JSON.stringify(powerbomb)), jointHashes, skel);
  check('A3 toBannonClipFixed agrees on powerbomb', pbFix.ok === true && approx(RM.totalTravel(pbFix.rootMotion), 0.3787, 0.001), 'fix travel ' + (pbFix.ok ? RM.totalTravel(pbFix.rootMotion).toFixed(4) : pbFix.reason));
  let maxDiff = 0;
  if (pbFix.ok) {
    for (let i = 0; i < pb.rootMotion.length; i++) {
      for (let c = 0; c < 3; c++) maxDiff = Math.max(maxDiff, Math.abs(pb.rootMotion[i][c] - pbFix.rootMotion[i][c]));
    }
  }
  check('A4 rootMotionFromRecord == toBannonClipFixed per-frame', maxDiff < 1e-9, 'max diff ' + maxDiff.toExponential(1));
  const hipsRange = (tr) => { let mn = 1e9, mx = -1e9; tr.forEach(t => { if (t) { mn = Math.min(mn, t[1]); mx = Math.max(mx, t[1]); } }); return [mn, mx]; };
  check('A5 powerbomb J_Hips: rest offset at first+last, height/bob mid-clip', approx(pb.hipsTrack[0][1], 6.4844, 1e-9) && approx(pb.hipsTrack[pb.hipsTrack.length - 1][1], 6.4844, 1e-9) && hipsRange(pb.hipsTrack)[1] > 27,
    'first/last 6.4844 cm, mid-clip range ' + hipsRange(pb.hipsTrack).map(v => v.toFixed(2)).join('..') + ' cm');

  const sb = RM.rootMotionFromRecord(spineAtt);
  check('A6 spinebuster-4 attacker travel 0.4407 m', sb.ok && approx(RM.totalTravel(sb.rootMotion), 0.4407, 0.001), sb.ok ? RM.totalTravel(sb.rootMotion).toFixed(4) + ' m' : sb.reason);
  check('A7 spinebuster attacker J_Hips: rest offset at first+last, height/bob mid-clip', approx(sb.hipsTrack[0][1], 6.5, 1e-9) && approx(sb.hipsTrack[sb.hipsTrack.length - 1][1], 6.5, 1e-9) && hipsRange(sb.hipsTrack)[1] > 36,
    'first/last 6.5 cm, mid-clip range ' + hipsRange(sb.hipsTrack).map(v => v.toFixed(2)).join('..') + ' cm');
  const sbFix = TOFIX.toBannonClipFixed(JSON.parse(JSON.stringify(spineAtt)), jointHashes, skel);
  check('A8 toBannonClipFixed agrees on spinebuster', sbFix.ok === true && approx(RM.totalTravel(sbFix.rootMotion), 0.4407, 0.001), sbFix.ok ? RM.totalTravel(sbFix.rootMotion).toFixed(4) + ' m' : sbFix.reason);

  const sr = RM.rootMotionFromRecord(spineRecv);
  check('A9 spinebuster receiver root exists (0.3402 m) but is NOT the anchor', sr.ok && approx(RM.totalTravel(sr.rootMotion), 0.3402, 0.001), sr.ok ? RM.totalTravel(sr.rootMotion).toFixed(4) + ' m' : sr.reason);
  check('A10 receiver J_Hips rises 0.065 -> 0.9658 m (the lift)', approx(RM.hipsHeightAt(sr.hipsTrack, 0), 0.065, 0.0001) && approx(RM.hipsHeightAt(sr.hipsTrack, 1), 0.9658, 0.0001), 'hips 0.065 -> ' + RM.hipsHeightAt(sr.hipsTrack, 1).toFixed(4) + ' m');

  const jb = RM.rootMotionFromRecord(jab);
  check('A11 quick jab travel 0.2666 m in 1.05 s', jb.ok && approx(RM.totalTravel(jb.rootMotion), 0.2666, 0.001), jb.ok ? RM.totalTravel(jb.rootMotion).toFixed(4) + ' m' : jb.reason);

  check('A12 no J_Root track refuses', RM.rootMotionFromRecord({ bones: [{ hash: 'F4043B2D54A71FC8', t: [[0, 6, 0]] }] }).ok === false, 'no J_Root -> ok:false');

  /* === B. Apply step: a travelling clip moves the fighter ============ */
  function stepFighter(f, dt, steps) {
    for (let i = 0; i < steps; i++) f.update(dt);
  }
  // B1: full powerbomb, facing 0
  {
    const f = new FakeFighter('B1');
    f.state = 'attack';
    const att = RM.attachRootMotion(f, pb, pb.duration, 'attacker');
    check('B1a attach powerbomb attacker ok', att.ok === true && att.mode === 'root' && approx(att.travelM, 0.3787, 0.001), 'travel ' + att.travelM + ' m mode ' + att.mode);
    const x0 = f.x, z0 = f.z;
    stepFighter(f, 1 / 60, 407);
    const moved = Math.hypot(f.x - x0, f.z - z0);
    check('B1b full powerbomb moves fighter 0.3787 m', approx(moved, 0.3787, 0.002), 'moved ' + moved.toFixed(4) + ' m (dx ' + (f.x - x0).toFixed(4) + ', dz ' + (f.z - z0).toFixed(4) + ')');
    check('B1c powerbomb direction matches J_Root (dx -0.2625, dz +0.2730)', approx(f.x - x0, -0.2625, 0.002) && approx(f.z - z0, 0.2730, 0.002), 'dx ' + (f.x - x0).toFixed(4) + ' dz ' + (f.z - z0).toFixed(4));
    check('B1d root motion stops at clip end (no further travel)', (() => { const a = f.x, b = f.z; stepFighter(f, 1 / 60, 60); return f.x === a && f.z === b; })(), 'frozen after end');
  }
  // B2: facing rotates the travel
  {
    const f = new FakeFighter('B2');
    f.state = 'attack'; f.facing = Math.PI / 2;
    RM.attachRootMotion(f, pb, pb.duration, 'attacker');
    stepFighter(f, 1 / 60, 407);
    check('B2 facing PI/2 rotates travel (dx -0.2730, dz -0.2625)', approx(f.x, -0.2730, 0.002) && approx(f.z, -0.2625, 0.002), 'dx ' + f.x.toFixed(4) + ' dz ' + f.z.toFixed(4));
  }
  // B3: spinebuster attacker full clip
  {
    const f = new FakeFighter('B3');
    f.state = 'deliver';
    RM.attachRootMotion(f, sb, sb.duration, 'attacker');
    stepFighter(f, 1 / 60, 313);
    const moved = Math.hypot(f.x, f.z);
    check('B3 spinebuster attacker travels 0.4407 m', approx(moved, 0.4407, 0.002), 'moved ' + moved.toFixed(4) + ' m');
  }
  // B4: receiver does not travel, hips rise
  {
    const f = new FakeFighter('B4');
    f.state = 'grabbed';
    const att = RM.attachRootMotion(f, sr, sr.duration, 'receiver');
    check('B4a receiver attach mode hips', att.ok === true && att.mode === 'hips', 'mode ' + att.mode);
    stepFighter(f, 1 / 60, 313);
    check('B4b receiver x/z unmoved by own root', f.x === 0 && f.z === 0, 'x ' + f.x + ' z ' + f.z);
    check('B4c receiver hips height rides to 0.9658 m', approx(f._rmHipsY, 0.9658, 0.001), 'hipsY ' + (f._rmHipsY != null ? f._rmHipsY.toFixed(4) : f._rmHipsY));
  }
  // B5: no clip -> no movement, recorded refusal
  {
    const f = new FakeFighter('B5');
    f.state = 'attack';
    const att = RM.attachRootMotion(f, { ok: false, reason: 'no J_Root translation track' }, 0, 'attacker');
    check('B5a attach with no track refuses', att.ok === false, att.reason);
    stepFighter(f, 1 / 60, 60);
    check('B5b fighter does not move without a clip', f.x === 0 && f.z === 0, 'x ' + f.x + ' z ' + f.z);
  }
  // B6: locomotion yield — skeleton owns loco clips, never double-applied
  {
    const f = new FakeFighter('B6');
    f.state = 'walk'; f._locoTrack = { values: [[0, 0, 0], [0.1, 0, 0]] };
    sandboxWindow.ANIM_LIB = [{ category: 'WALK', clip: { name: 'WALK_CLIP', duration: 1.0 } }];
    f.playAnimClip('WALK', { loop: true });
    check('B6 locomotion clip yields to skeleton (no root-motion attach)', f._rmActive !== true, '_rmActive ' + f._rmActive);
    sandboxWindow.ANIM_LIB = [];
  }
  // B7: per-frame clamp
  {
    const f = new FakeFighter('B7');
    const jump = [[0, 0, 0], [1, 0, 0], [1, 0, 0]];
    const d = RM.applyRootMotionDelta(f, jump, 0, 0.5);
    check('B7 1 m jump in one frame clamped to 0.06 m', approx(Math.hypot(d.dx, d.dz), 0.06, 1e-9) && d.clamped === true, 'applied ' + Math.hypot(d.dx, d.dz).toFixed(4) + ' m');
  }
  // B8: async resolve path via clips brick (spinebuster hash)
  {
    sandboxWindow.BANNON_CLIPS2K26 = {
      loadClipAnim: (h) => Promise.resolve({ ok: true, clip: h === '5A7CD27FB559D1AE' ? spineAtt : null }),
    };
    const res = await RM.resolveRootMotion('5A7CD27FB559D1AE');
    check('B8 resolveRootMotion via clips brick', res.ok === true && approx(RM.totalTravel(res.rootMotion), 0.4407, 0.001), res.ok ? RM.totalTravel(res.rootMotion).toFixed(4) + ' m' : res.reason);
    const res2 = await RM.resolveRootMotion('5A7CD27FB559D1AE');
    check('B8b resolveRootMotion cached (same object)', res2 === res, 'cache hit');
    delete sandboxWindow.BANNON_CLIPS2K26;
  }
  // B9: playAnimClip entry.rootMotion branch
  {
    sandboxWindow.ANIM_LIB = [{ category: 'MOD_spinebuster-4', clip: { name: 'MOD_5A7CD27FB559D1AE', duration: sb.duration }, clipHash: '5A7CD27FB559D1AE', rootMotion: sb.rootMotion, hipsTrack: sb.hipsTrack }];
    const f = new FakeFighter('B9');
    f.state = 'deliver';
    f.playAnimClip('MOD_spinebuster-4', { loop: false });
    check('B9 playAnimClip attaches entry.rootMotion', f._rmActive === true && f._rmMode === 'root', 'mode ' + f._rmMode + ' role ' + f._rmRole);
    stepFighter(f, 1 / 60, 313);
    check('B9b fighter travels 0.4407 m via playAnimClip', approx(Math.hypot(f.x, f.z), 0.4407, 0.002), 'moved ' + Math.hypot(f.x, f.z).toFixed(4) + ' m');
    sandboxWindow.ANIM_LIB = [];
  }

  /* === C. Feet ========================================================= */
  // C1: audit idle numbers — left toe 0.194, right toe 0.097, floor 0, sole 0.10
  {
    const p = RM.computeFootPlant({ toeL: 0.194, toeR: 0.097 }, { floorY: 0, sole: 0.10, hipFootL: 0.76, hipFootR: 0.76 });
    check('C1a audit idle: settle is a 3 mm rise, not a lift to the low foot', p.ok && approx(p.dropM, -0.003, 0.001), 'dropM ' + p.dropM + ' m');
    check('C1b audit idle: left leg residual 0.097 m (the bend that leg needs)', approx(p.residL, 0.097, 0.001) && approx(p.residR, 0, 0.001), 'residL ' + p.residL + ' residR ' + p.residR);
    check('C1c audit idle: within 2 cm after the leg bend', p.withinTol === true, 'withinTol ' + p.withinTol + ' postGap ' + p.postGapM);
  }
  // C2: both feet floating
  {
    const p = RM.computeFootPlant({ toeL: 0.25, toeR: 0.26 }, { floorY: 0, sole: 0.10, hipFootL: 0.77, hipFootR: 0.77 });
    check('C2 both feet 0.25 m up: settle capped at 0.15 m', approx(p.dropM, 0.15, 0.001), 'dropM ' + p.dropM);
    check('C2b within 2 cm after settle + bend', p.withinTol === true, 'withinTol ' + p.withinTol);
  }
  // C3: one foot sunk — rise capped at 3 cm, never a full lift
  {
    const p = RM.computeFootPlant({ toeL: 0.05, toeR: 0.10 }, { floorY: 0, sole: 0.10 });
    check('C3 sunk foot: rise capped at 0.03 m', approx(p.dropM, -0.03, 0.001), 'dropM ' + p.dropM);
  }
  // C4: knee bend math (law of cosines)
  {
    const straight = RM.kneeBendForDrop(0.436, 0.43, (0.436 + 0.43) * 0.999); /* engine's own straight-leg clamp (a+b)*0.999 */
    const bent = RM.kneeBendForDrop(0.436, 0.43, 0.70);
    check('C4a straight leg bends ~5 deg (the engine clamp floor)', approx(straight.flexionDeg, 5.13, 0.5), straight.flexionDeg + ' deg — (a+b)*0.999 clamp, same as _twoBoneIK, never perfectly straight');
    check('C4b crouched leg (d 0.70) bends ~72 deg', approx(bent.flexionDeg, 72.1, 0.5), bent.flexionDeg + ' deg');
    check('C4c knee sits forward when bent', bent.kneeForwardM > 0.2, bent.kneeForwardM + ' m');
  }
  // C5: leg cannot reach even straight -> extra pelvis drop, no stretch
  {
    const p = RM.computeFootPlant({ toeL: 0.20, toeR: 0.10 }, { floorY: 0, sole: 0.10, hipFootL: 0.85, hipFootR: 0.85 });
    check('C5 short leg: extra drop instead of stretch', p.extraDropL > 0.08 && approx(p.extraDropL, 0.084, 0.002) && approx(p.dropM, 0.084, 0.002), 'extraDropL ' + p.extraDropL + ' m dropM ' + p.dropM);
    check('C5b within 2 cm after extra drop', p.withinTol === true, 'withinTol ' + p.withinTol);
  }
  // C6: runtime apply — legs bend, container untouched (post-pass path)
  {
    const f = new FakeFighter('C6');
    f.state = 'idle'; f.model = { position: { x: 0, y: 0, z: 0 }, userData: {} };
    f._toeL = 0.194; f._toeR = 0.097;
    const yBefore = f.model.position.y, pelvisBefore = f.J.pelvis.tgt.y, ftLBefore = f.ftTgtL.y;
    const plan = RM.applyFootPlant(f, f.model, {});
    check('C6a applyFootPlant returns the audit plan', plan.ok && approx(plan.residL, 0.097, 0.001), 'residL ' + plan.residL);
    check('C6b container NOT moved by the post-pass', f.model.position.y === yBefore, 'y ' + f.model.position.y);
    check('C6c pelvis target drops by the settle', approx(f.J.pelvis.tgt.y, pelvisBefore - plan.dropM, 1e-9), 'pelvis tgt ' + f.J.pelvis.tgt.y.toFixed(4));
    check('C6d high foot target pulled down by its residual', approx(f.ftTgtL.y, ftLBefore - 0.097, 1e-9), 'ftTgtL.y ' + f.ftTgtL.y.toFixed(4));
  }
  // C7: settleModel at the splice site — container settles down, bounded
  {
    const f = new FakeFighter('C7');
    f.state = 'idle'; f.model = { position: { x: 0, y: 0, z: 0 }, userData: {}, updateMatrixWorld() {} };
    f._toeL = 0.25; f._toeR = 0.26;
    const plan = RM.settleModel(f, f.model, 0.25, 0, 0.10);
    check('C7 settleModel drops the container by the capped 0.15 m', plan.ok && approx(f.model.position.y, -0.15, 0.001), 'container y ' + f.model.position.y.toFixed(4) + ' path ' + plan.path);
  }
  // C8: settleModel fallback when no toe bones are readable
  {
    const f = new FakeFighter('C8');
    f.state = 'idle'; f.model = { position: { x: 0, y: 0, z: 0 }, userData: {}, updateMatrixWorld() {} };
    f.worldJoint = () => null;
    const plan = RM.settleModel(f, f.model, 0.30, 0, 0.10);
    check('C8 single-foot fallback settles by the capped 0.15 m', plan.ok && plan.fallback === 'single-foot' && approx(f.model.position.y, -0.15, 0.001), 'y ' + f.model.position.y.toFixed(4));
  }

  /* === D. Mixer lifecycle ============================================== */
  function strikeFighter() {
    const f = new FakeFighter('D');
    f.model = { position: { x: 0, y: 0, z: 0 }, userData: {} };
    sandboxWindow.ANIM_LIB = [
      { category: 'STRIKE_LIGHT', clip: { name: 'STRIKE_CLIP', duration: 1.0 } },
      { category: 'IDLE', clip: { name: 'IDLE_CLIP', duration: 4.0 } },
    ];
    f.state = 'attack';
    f.playAnimClip('STRIKE_LIGHT', { loop: false });
    return f;
  }
  // D1: finished strike + return to idle -> faded out + stopped
  {
    const f = strikeFighter();
    const a = f._animActions['STRIKE_CLIP'];
    f.update(1.05); /* strike finishes (dur 1.0) while still in attack */
    check('D1a finished strike NOT released mid-attack', RM.sweepFinishedClips(f, 'test').released === 0 && a.enabled === true, 'still enabled in attack');
    f.setState('idle'); /* wrapped setState sweeps on the transition */
    check('D1b finished strike released on return to idle', a.fadedOut === 0.18, 'fadeOut ' + a.fadedOut);
    check('D1c crossfaded into the IDLE loop', f._animCurrent === 'IDLE_CLIP', 'current ' + f._animCurrent);
    f._rmPendingStops[0].stopAt = 0; /* fake clock: fade window over */
    RM.processPendingStops(f);
    check('D1d strike action stopped + disabled after the fade', a.stopped === true && a.enabled === false, 'stopped ' + a.stopped + ' enabled ' + a.enabled);
    check('D1e no action still enabled at weight 1.0 after the state change',
      !Object.values(f._animActions).some(x => x.enabled && x.weight === 1.0 && x.loop === 'once'),
      'once-actions enabled@1.0: ' + Object.values(f._animActions).filter(x => x.enabled && x.weight === 1.0 && x.loop === 'once').length);
    sandboxWindow.ANIM_LIB = [];
  }
  // D2: no locomotion clip -> still stopped, guard resumes, no crash
  {
    const f = new FakeFighter('D2');
    f.model = { position: { x: 0, y: 0, z: 0 }, userData: {} };
    sandboxWindow.ANIM_LIB = [{ category: 'STRIKE_LIGHT', clip: { name: 'STRIKE_CLIP', duration: 1.0 } }];
    f.state = 'attack';
    f.playAnimClip('STRIKE_LIGHT', { loop: false });
    const a = f._animActions['STRIKE_CLIP'];
    f.update(1.05);
    f.setState('idle');
    check('D2 no loco clip: finished strike still faded + current cleared', a.fadedOut === 0.18 && f._animCurrent === null, 'fadeOut ' + a.fadedOut + ' current ' + f._animCurrent);
    sandboxWindow.ANIM_LIB = [];
  }
  // D3: looped idle action never released
  {
    const f = new FakeFighter('D3');
    f.model = { position: { x: 0, y: 0, z: 0 }, userData: {} };
    sandboxWindow.ANIM_LIB = [{ category: 'IDLE', clip: { name: 'IDLE_CLIP', duration: 4.0 } }];
    f.state = 'idle';
    f.playAnimClip('IDLE', { loop: true });
    const a = f._animActions['IDLE_CLIP'];
    f.update(5.0);
    check('D3 looped idle action never released', RM.sweepFinishedClips(f, 'test').released === 0 && a.enabled === true && a.fadedOut === null, 'still playing');
    sandboxWindow.ANIM_LIB = [];
  }
  // D4: unfinished strike not released
  {
    const f = strikeFighter();
    const a = f._animActions['STRIKE_CLIP'];
    f.update(0.5);
    f.setState('idle');
    check('D4 unfinished strike not released', a.fadedOut === null && a.enabled === true, 'time ' + a.time.toFixed(2) + 's of 1.0s');
    sandboxWindow.ANIM_LIB = [];
  }
  // D5: release recorded once only
  {
    const f = strikeFighter();
    const a = f._animActions['STRIKE_CLIP'];
    f.update(1.05);
    f.setState('idle');
    const n1 = RM.status().releases.length;
    f.setState('idle');
    const n2 = RM.status().releases.length;
    check('D5 finished action released exactly once', n1 === n2 && a.fadedOut === 0.18, 'releases ' + n1 + ' -> ' + n2);
    sandboxWindow.ANIM_LIB = [];
  }

  /* === E. Track names =================================================== */
  {
    const mk = (names) => ({ name: 'x', tracks: names.map(n => ({ name: n })) });
    const t2k = mk(['J_Hips.quaternion', 'J_Leg_L.quaternion', 'J_Foot_R.position']);
    const r2k = RM.renameTracks(t2k, ['J_Root', 'J_Hips', 'J_Leg_L', 'J_Foot_R']);
    check('E1 skinned 2K import keeps J_* names', r2k.renamed === 0 && r2k.mode === 'keep-2k' && t2k.tracks[0].name === 'J_Hips.quaternion', 'mode ' + r2k.mode + ' renamed ' + r2k.renamed);
    const tmx = mk(['mixamorigLeftArm.quaternion', 'mixamorigHips.position']);
    const rmx = RM.renameTracks(tmx, ['mixamorigHips', 'mixamorigLeftArm']);
    check('E2 Mixamo import keeps Mixamo names', rmx.renamed === 0 && rmx.mode === 'keep-mixamo' && tmx.tracks[0].name === 'mixamorigLeftArm.quaternion', 'mode ' + rmx.mode);
    const trg = mk(['mixamorigLeftArm.quaternion', 'mixamorigHips.position', 'mixamorigRightFoot.quaternion']);
    const rrg = RM.renameTracks(trg, []);
    check('E3 unrigged import renames to rig_* only', rrg.mode === 'rig' && rrg.renamed === 3 &&
      trg.tracks[0].name === 'rig_shL.quaternion' && trg.tracks[1].name === 'rig_pelvis.position' && trg.tracks[2].name === 'rig_ftR.quaternion',
      trg.tracks.map(t => t.name).join(', '));
    check('E4 keepSourceNames predicate', RM.keepSourceNames(['J_Hips']) === true && RM.keepSourceNames([]) === false && RM.keepSourceNames(null) === false, 'skinned true, unrigged false');
  }

  /* === F. Splice ======================================================== */
  {
    const out = fs.readFileSync(SPLICED, 'utf8');
    check('F1 spliced output has the brick marker x1', (out.match(/<!-- BANNON · BANNON_ROOTMOTION_FIX -->/g) || []).length === 1, 'marker x1');
    check('F2 E1 native-pose slide replaced by guarded settleModel', out.includes('window.BANNON_ROOTMOTION.settleModel(f, m, mfy, floorY, sole)') &&
      !out.includes('var sole=(window.GLB_SOLE!=null?window.GLB_SOLE:0.10); m.position.y += (floorY + sole - mfy); }'), 'E1 guarded');
    check('F3 E2 rig2k slide replaced by guarded settleModel', out.includes('window.BANNON_ROOTMOTION.settleModel(f, m, _lo2, _fl2 + _zy2') && !out.includes('        m.position.y += (_fl2 + _zy2'), 'E2 guarded (original line gone, fallback kept inside else)');
    check('F4 E3 rename guard present x2 (importFBX + importGLTF)', (out.match(/window\.BANNON_ROOTMOTION\.keepSourceNames\(boneNames\)/g) || []).length === 2, 'guard x2');
    check('F5 unguarded rename line gone', !out.includes("          if(map[raw]) t.name = 'rig_' + map[raw] + '.' + parts[1];"), 'no bare rename left');
    check('F6 playability bricks still x1 after splice', (out.match(/<!-- BANNON · BANNON_LOCOMOTION -->/g) || []).length === 1 && (out.match(/<!-- BANNON · BANNON_STRUGGLE_OUT -->/g) || []).length === 1, 'locomotion + struggle-out intact');
    /* REPO VARIANT: ENGINE and the spliced output are the SAME file
       (the merge job splices in place), so growth is measured
       in BYTES against the combined-proof base size instead. */
    check('F7 spliced output size grew by the brick', fs.statSync(SPLICED).size > 6622245, fs.statSync(SPLICED).size + ' B (base 6,622,245 B)');
  }

  /* === G. Refusals + status ============================================= */
  {
    const res = await RM.resolveRootMotion('DEADBEEF');
    check('G1 resolve with no clips brick refuses + records it', res.ok === false && res.reason.indexOf('clips brick missing') >= 0, res.reason);
    const st = RM.status();
    check('G2 status flags role settlement as render-check-owed', st.roleSettlement === 'render-check-owed' && st.roleMode.attacker === 'root' && st.roleMode.receiver === 'hips', JSON.stringify(st.roleMode) + ' / ' + st.roleSettlement);
    check('G3 status blockers name the loco gap + Low Kick question', st.blockers.some(b => b.indexOf('10676') >= 0) && st.blockers.some(b => b.indexOf('Low Kick') >= 0), st.blockers.length + ' blockers');
    check('G4 setRoleMode flips without a code change', (() => { const r = RM.setRoleMode({ receiver: 'root' }); const back = RM.setRoleMode({ receiver: 'hips' }); return r.ok && r.roleMode.receiver === 'root' && back.roleMode.receiver === 'hips'; })(), 'receiver root -> hips');
  }

  console.log('\n' + passes + '/' + (passes + failures) + ' PASS');
  if (failures) { console.log(failures + ' FAILURES'); process.exit(1); }
}

main().catch(e => { console.error('TEST CRASH', e); process.exit(1); });
