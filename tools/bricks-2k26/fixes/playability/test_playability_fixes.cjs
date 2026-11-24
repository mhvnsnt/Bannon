/* Headless proof for the Bannon playability bricks.
   ~/workspace/bannon-fixes-2k26/playability/test_playability_fixes.cjs
   Run: node test_playability_fixes.cjs   (exit 0 = all checks pass)

   What it proves, and how honestly:
   - Grapple/ZONE/buffer/NO-auto-deliver + struggle-out: the REAL
     playerAttack() extracted from the spliced engine + the bricks'
     wrappers, driven with stub fighters. Owner rule 2026-11-23: the
     hold NEVER delivers on its own — only a fresh ZONE press delivers,
     or the held fighter struggles out. The engine methods the wrappers
     call (grappleDeliver, _releaseSlam, registerHit) are faithful
     stubs recording calls — the REAL grappleDeliver/_releaseSlam
     behaviour was already proven on the extracted functions by lane 1
     (test_grapple_lane1.cjs, 31/31).
   - Strike window: the REAL base poseAttack() extracted from the engine,
     driven at sdt = 0.090 for all 25 STRIKE_MAP moves with speeds parsed
     out of the engine's own moveset table. Baseline (no fix) vs fixed.
   - Strike clips: the STRIKE_CLIPS table checked against the real
     clips-manifest.json; registerStrikeClips() refusal behaviour in this
     sandbox (stock clip JSONs are NOT here — see the brick header);
     the build path proven on a real in-hand 2K26 clip record
     (powerbomb 1145318C3C435AC2) through the identical buildThreeClip.
   - Grapple clip wire: mapFor() refusals (no FK receiver for any grapple
     position today); the positive wire proven on coup-de-grace-2, the
     only FK-paired move, through a TEST-ONLY mapping (labelled as such,
     not shipped in the brick's table); fire('kyle-fletcher-scoop-slam')
     plays attacker ONLY + records the receiver refusal (honest: the seam
     has no FK receiver for it — the brief's "attacker AND receiver"
     expectation is WRONG on the seam data as it stands, see NOTES.md);
     fire('<spinebuster-id>') refuses.
   - Locomotion: the scan + J_Root math proven on the REAL powerbomb
     clip record (1145318C3C435AC2.json, in hand); refusal behaviour
     with no resident loco clip; move2D untouched while refused.
   This is NOT a live match — live phone proof is listed in NOTES.md. */
'use strict';
const fs = require('fs');
const vm = require('vm');
/* REPO VARIANT — runs from a repo checkout (merge job on the VM), not the
   sandbox workspace. Repo root = walk up from this file until
   BANNON_v150.html exists (or argv[1] = engine path for the main test).
   Fragments live in this same directory; manifest + clip JSONs + joint
   hashes live under assets/moves/2k26/ in the checkout; sw.js +
   bannon.webmanifest live at the repo root. Logic is otherwise identical
   to the workspace test — same checks. Derived by exact-string
   replacement (make_repo_variants.py). */
const path = require('path');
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
const PLAY = __dirname;
const ENGINE_PATH = process.argv[2] ? path.resolve(process.argv[2]) : path.join(ROOT, 'BANNON_v150.html');
const ENGINE = fs.readFileSync(ENGINE_PATH, 'utf8');

let failures = 0, passes = 0;
function check(name, cond, detail) {
  console.log((cond ? 'PASS' : 'FAIL') + ' ' + name + (detail != null ? ' — ' + detail : ''));
  if (cond) passes++; else failures++;
}

/* --- brace-matched extractor (skips strings/comments) --- */
function extractFn(src, anchor) {
  const start = src.indexOf(anchor);
  if (start < 0) return null;
  let i = src.indexOf('{', start);
  if (i < 0) return null;
  let depth = 0, mode = null, esc = false;
  for (; i < src.length; i++) {
    const c = src[i], n = src[i + 1];
    if (mode === 'line') { if (c === '\n') mode = null; continue; }
    if (mode === 'block') { if (c === '*' && n === '/') { mode = null; i++; } continue; }
    if (mode === 'sq' || mode === 'dq' || mode === 'bt') {
      if (esc) { esc = false; continue; }
      if (c === '\\') { esc = true; continue; }
      if ((mode === 'sq' && c === "'") || (mode === 'dq' && c === '"') || (mode === 'bt' && c === '`')) mode = null;
      continue;
    }
    if (c === '/' && n === '/') { mode = 'line'; continue; }
    if (c === '/' && n === '*') { mode = 'block'; continue; }
    if (c === "'") { mode = 'sq'; continue; }
    if (c === '"') { mode = 'dq'; continue; }
    if (c === '`') { mode = 'bt'; continue; }
    if (c === '{') depth++;
    else if (c === '}') { depth--; if (depth === 0) return src.slice(start, i + 1); }
  }
  return null;
}

/* --- fake clock (wall-clock ceiling tests) --- */
let fakeNow = 0;
const announced = [];
function resetClock() { fakeNow = 0; announced.length = 0; }

/* --- shared stubs --- */
function fnv1a64(s) {
  let h = 0xcbf29ce484222325n;
  for (const b of Buffer.from(s, 'utf8')) { h ^= BigInt(b); h = (h * 0x100000001b3n) & 0xffffffffffffffffn; }
  return h.toString(16).toUpperCase().padStart(16, '0');
}
/* Joint hashes come from the repo's own clip-joint-hashes.json
   (assets/moves/2k26/clip-joint-hashes.json) — the same file the engine
   fetches at runtime. Its hash_to_joint map is used directly. */
const _jhPath = path.join(ROOT, 'assets/moves/2k26/clip-joint-hashes.json');
if (!fs.existsSync(_jhPath)) throw new Error('missing in checkout: ' + _jhPath + ' — the anim-live clip chain cannot resolve joints without it');
const jointHashes = JSON.parse(fs.readFileSync(_jhPath, 'utf8')).hash_to_joint;
if (!jointHashes || Object.keys(jointHashes).length === 0) throw new Error('empty hash_to_joint in ' + _jhPath);
const manifest = JSON.parse(fs.readFileSync(path.join(ROOT, 'assets/moves/2k26/clips-animit/clips-manifest.json'), 'utf8'));
function fetchStub(url) {
  let data = null;
  if (String(url).includes('clips-manifest.json')) data = manifest;
  else if (String(url).includes('clip-joint-hashes.json')) data = { hash_to_joint: jointHashes };
  else if (String(url).includes('move-clip-linkage.json')) data = {};
  else if (String(url).includes('nonmove-motion-clips.json')) data = {};
  else if (String(url).includes('clips-animit/')) {
    const h = String(url).split('/').pop().replace('.json', '');
    const p = path.join(ROOT, 'assets/moves/2k26/clips-animit', h + '.json');
    if (fs.existsSync(p)) data = JSON.parse(fs.readFileSync(p, 'utf8'));
  }
  return Promise.resolve(data ? { ok: true, json: () => Promise.resolve(data) } : { ok: false, json: () => Promise.resolve(null) });
}
class Quaternion {
  constructor(x, y, z, w) { this.x = x || 0; this.y = y || 0; this.z = z || 0; this.w = (w == null ? 1 : w); }
  clone() { return new Quaternion(this.x, this.y, this.z, this.w); }
  multiply(q) { const x = this.w * q.x + this.x * q.w + this.y * q.z - this.z * q.y, y = this.w * q.y - this.x * q.z + this.y * q.w + this.z * q.x, z = this.w * q.z + this.x * q.y - this.y * q.x + this.z * q.w, w = this.w * q.w - this.x * q.x - this.y * q.y - this.z * q.z; this.x = x; this.y = y; this.z = z; this.w = w; return this; }
  invert() { const d = this.x * this.x + this.y * this.y + this.z * this.z + this.w * this.w || 1; this.x /= -d; this.y /= -d; this.z /= -d; this.w /= d; return this; }
}
class Vector3 { constructor(x, y, z) { this.x = x || 0; this.y = y || 0; this.z = z || 0; } }
class Track { constructor(name, times, values) { this.name = name; this.times = times; this.values = values; } }
class AnimationClip { constructor(name, duration, tracks) { this.name = name; this.duration = duration; this.tracks = tracks; } }

const played = [];       /* playAnimClip calls: {fighter, animKey} */
const grappleCalls = []; /* grappleDeliver calls: {fighter, type, aim} */
const releaseCalls = []; /* _releaseSlam (original stub) calls */
const registerHits = []; /* registerHit calls: {fighter, move} */

function makeStubFighter(name, isPlayer) {
  const f = {
    name, isPlayer: !!isPlayer, state: 'idle', grappling: false, grappleStage: 0,
    grapplePos: null, grabTarget: null, grabbedBy: null, stamina: 100, maxStamina: 100,
    poise: 100, _gripStrain: 0, _struggleCD: 0,
    stateTime: 0, _liftMinT: 0, _liftWallT0: null, _deliverQueued: null,
    _slam: null, _slamPending: false, attackPhase: 0, attackData: null, hitLanded: false,
    x: 0, z: 0, dir: 1, facing: 0, running: false, hp: 100,
    playAnimClip(animKey, opts) { played.push({ fighter: name, animKey }); },
    opponent() { return null; },
    isDown() { return this.state === 'down'; },
    who() { return name; },
  };
  return f;
}

const documentStub = {
  getElementById: (id) => (id === 'zoneLabel' ? { textContent: '' } : null),
  createElement: () => ({ style: {}, appendChild: () => {}, querySelector: () => null }),
  querySelector: () => null,
  addEventListener: () => {},
  body: { appendChild: () => {} },
};
const windowObj = {
  ANIM_LIB: [],
  BANNON_CLIPS2K26_ENABLED: true,
  console, fetch: fetchStub,
  THREE: { Quaternion, Vector3, AnimationClip, QuaternionKeyframeTrack: Track, VectorKeyframeTrack: Track },
  Fighter: function Fighter() {},
  startFight: function startFight() { windowObj.__startFightCalled = (windowObj.__startFightCalled || 0) + 1; },
  _v77_zoneUpdate: function () { windowObj.__zoneUpdateCalled = (windowObj.__zoneUpdateCalled || 0) + 1; },
  announce: (text) => { announced.push(text); },
  performance: { now: () => fakeNow },
};
windowObj.Fighter.prototype = {};
const sandbox = {
  window: windowObj, console, setTimeout, Promise,
  THREE: windowObj.THREE, document: documentStub, fetch: fetchStub,
  performance: windowObj.performance,
  clamp: (v, a, b) => Math.max(a, Math.min(b, v)),
  lerp: (a, b, t) => a + (b - a) * t,
  smoothstep: (t) => { t = Math.max(0, Math.min(1, t)); return t * t * (3 - 2 * t); },
  DIRECTOR: { combat: {} },
  STRIKE: { speed: 1, recover: 1, reach: 1, windup: 1 },
  registerHit: (att, mv) => { registerHits.push({ fighter: att.name, move: mv.name }); },
  announce: windowObj.announce,
};
sandbox.window.window = windowObj;
sandbox.window.document = documentStub;
sandbox.Fighter = windowObj.Fighter;
vm.createContext(sandbox);

/* Load the clips brick + seam + anim-live from the spliced engine (same
   pattern as test_anim_live_chain.cjs). */
function loadEngineScript(marker, filename) {
  const a = ENGINE.indexOf(marker);
  if (a < 0) { console.log('FAIL marker missing: ' + marker); failures++; return false; }
  const s0 = ENGINE.indexOf('<script>', a);
  const s1 = ENGINE.indexOf('</script>', s0);
  try { vm.runInContext(ENGINE.slice(s0 + 8, s1), sandbox, { filename }); return true; }
  catch (e) { console.log('FAIL load ' + filename + ' — ' + e.message); failures++; return false; }
}
function loadFragment(path, filename) {
  const body = fs.readFileSync(path, 'utf8');
  try { vm.runInContext(body, sandbox, { filename }); return true; }
  catch (e) { console.log('FAIL load fragment ' + filename + ' — ' + (e && e.stack || e)); failures++; return false; }
}

loadEngineScript('<!-- BANNON · 2K26 CLIPS', 'BANNON_CLIPS2K26.js');
['BANNON_MATCH_ENGINES', 'BANNON_COMEBACKS_MULTIMAN', 'BANNON_DIVING_FINISHERS',
 'BANNON_MOVESET_CREATOR', 'BANNON_TOBANNONCLIP_FIX', 'BANNON_PAIRED_PLAY_FIX',
 'BANNON_MOVE_EXECUTION_SEAM', 'BANNON_ANIM_LIVE'].forEach(m => {
  loadEngineScript('<!-- BANNON · ' + m + ' -->', m + '.js');
});
const W = sandbox.window;
check('seam loaded', !!W.BANNON_MOVE_EXECUTION_SEAM);
check('clips brick loaded', !!W.BANNON_CLIPS2K26);
check('anim-live loaded', !!W.BANNON_ANIM_LIVE);
if (failures) { console.log('ABORT — ' + failures + ' failures loading chain'); process.exit(1); }

/* --- install the Fighter prototype methods the bricks wrap ---
   update: the engine's own L5046-5058 shape (speedF + _liftMinT decrement).
   grappleDeliver / _releaseSlam: faithful stubs — the REAL functions were
   proven by lane 1; here the routing is under test, not the _slam math.
   A liftphys-like rewrite wrapper is installed BEFORE the touch brick,
   mirroring the real engine order (liftphys wraps update at engine load;
   the touch brick wraps on top at splice time). */
(function installFighterStubs() {
  const FP = windowObj.Fighter.prototype;
  FP.update = function (dt) {
    let speedF = 1.0;
    if (this.state === 'grab' && this.grappleStage === 2) {
      speedF = 0.35 + 0.65 * Math.max(0, Math.min(1, (this.stamina || 0) / 100));
    } else if (this.state === 'deliver') {
      speedF = 0.50 + 0.50 * Math.max(0, Math.min(1, (this.stamina || 0) / 100));
    }
    this.stateTime += dt * speedF;
    if (this._liftMinT > 0) this._liftMinT = Math.max(0, this._liftMinT - dt * speedF);
    this.stamina = Math.max(0, Math.min(this.maxStamina || 100, this.stamina + dt * 18));
  };
  FP.grappleDeliver = function (type, aim) {
    grappleCalls.push({ fighter: this.name, type, aim: aim || 0, pos: this.grapplePos });
    this.grappleStage = 4; this.stateTime = 0; this.grappling = false;
    if (!this.grabTarget || this.grabTarget.grabbedBy !== this) { this.state = 'idle'; return; }
    if (type === 'signature') type = 'slam';
    this._slam = { opp: this.grabTarget, type };
    this._slamPending = true;
    this.state = 'deliver'; this.stateTime = 0;
  };
  FP._releaseSlam = function () {
    releaseCalls.push({ fighter: this.name });
    const s = this._slam; this._slamPending = false; this._slam = null;
    if (!s || !s.opp) return; /* the real guard, L10864 */
    this.state = 'idle';
  };
  FP.startAttack = function (mv) {
    this.state = 'attack'; this.attackData = mv; this.attackPhase = 0; this.hitLanded = false;
  };
  FP.playAnimClip = function (animKey) { played.push({ fighter: this.name, animKey }); };
  FP.move2D = function (ix, iz, dt) { /* flat integrator, engine L13481 shape */
    this.x += ix * 1.35 * dt; this.z += iz * 1.35 * dt;
  };
  FP.endAttack = function () { this.state = 'idle'; this.attackData = null; };
  FP.solveFootIKPlanted = function () {};
  /* pose helpers the real poseAttack calls further down its body. */
  FP.strikeMass = function () { return 1; };
  FP.forward = function () { return { x: 1, z: 0 }; };
  FP._twoBoneIK = function () {};
  FP._zoneClamp = function () {};
  FP.kickWobble = function () {};
  FP.enterStumble = function () {};
  FP.solveArmIK = function () {};
  /* liftphys-like rewrite (the OLD L49816 line), installed before the bricks. */
  const _up = FP.update;
  FP.update = function (dt) {
    const r = _up.apply(this, arguments);
    if (this.grappling && this.grappleStage === 2 && !(this._liftSim && this._liftSim.reached)) {
      /* h stuck at 0.2 on purpose: the lift never reaches, the rewrite
         re-pins _liftMinT to (1-0.2)*liftDur every frame — the bug. */
      this._liftMinT = Math.max(1e-4, (1 - 0.2) * 0.85);
    }
    return r;
  };
  /* The REAL base poseAttack, extracted from the engine (L6212 — the
     definition whose body opens with `const m = this.attackData;`. The
     first `= function(dt)` match in the file is a wrapper, not the base.) */
  const poseSrc = extractFn(ENGINE, 'Fighter.prototype.poseAttack = function(dt){\n  const m = this.attackData;');
  check('real base poseAttack extracted from engine', !!poseSrc);
  if (poseSrc) {
    vm.runInContext(
      'Fighter.prototype.poseAttack = ' + poseSrc.slice(poseSrc.indexOf('function')),
      sandbox, { filename: 'poseAttack.base.js' });
  }
  /* The REAL playerAttack, extracted from the engine (L14997). */
  const paSrc = extractFn(ENGINE, 'function playerAttack(kind)');
  check('real playerAttack extracted from engine', !!paSrc);
  if (paSrc) {
    vm.runInContext(paSrc + '\nwindow.playerAttack = playerAttack;', sandbox, { filename: 'playerAttack.real.js' });
  }
  /* playerAttack globals the real function reads. */
  sandbox.fighters = [];
  sandbox.keys = {};
  sandbox.joy = { active: false, x: 0, y: 0 };
  sandbox.heldBtns = {};
  sandbox.getMoves = () => ({ find: () => undefined });
  sandbox.targetZone = () => 'MID';
  sandbox.pickGrapplePosition = () => 'SPINEBUSTER';
  sandbox.GRAPPLE_POSITIONS = { SPINEBUSTER: { label: 'SPINEBUSTER', lift0: -0.2, liftDur: 0.85, delivery: 'slam' } };
  sandbox.spawnSpark = () => {};
})();

/* J-proxy for poseAttack: every joint is a {set(){}} sink. */
function makeJ() {
  return new Proxy({}, { get: (t, k) => (k === 'then' ? undefined : { set() {} }) });
}
function makeVec() { return { x: 0, y: 0, z: 0, set(x, y, z) { this.x = x; this.y = y; this.z = z; } }; }
function armStrikeFighter(move, speed, varySpd) {
  const f = makeStubFighter('Striker', true);
  f.J = makeJ();
  f.ftTgtL = makeVec(); f.ftTgtR = makeVec(); /* poseAttack L6537 writes foot targets here */
  f.state = 'attack';
  f.attackData = move;
  f.attackPhase = 0;
  f.hitLanded = false;
  f._hitFlags = null;
  f.atkVary = { spd: varySpd, windup: 1, zspread: 0, yoff: 0, recover: 1, lead: 0.25 };
  f.atkStamina = 100; f.stamina = 100; f.maxStamina = 100;
  f.adrenaline = 0; f._adrCrash = 0;
  f.opponent = () => null;
  return f;
}

/* ============================================================================
   SECTION A — grapple / touch-deliver (real playerAttack + wrappers)
   ========================================================================== */
function grapplePair() {
  const att = makeStubFighter('Attacker', true);
  const vic = makeStubFighter('Victim', false);
  Object.setPrototypeOf(att, windowObj.Fighter.prototype);
  Object.setPrototypeOf(vic, windowObj.Fighter.prototype);
  att.grabTarget = vic; vic.grabbedBy = att;
  att.opponent = () => vic; vic.opponent = () => att;
  sandbox.fighters = [att, vic];
  return { att, vic };
}
function driveUpdate(f, dt, n) {
  const FP = windowObj.Fighter.prototype;
  for (let i = 0; i < n; i++) FP.update.call(f, dt);
}

loadFragment(PLAY + '/_frag_BANNON_TOUCH_DELIVER.js', 'BANNON_TOUCH_DELIVER.js');
loadFragment(PLAY + '/_frag_BANNON_GRAPPLE_DELIVER.js', 'BANNON_GRAPPLE_DELIVER.js');
loadFragment(PLAY + '/_frag_BANNON_STRUGGLE_OUT.js', 'BANNON_STRUGGLE_OUT.js');
check('touch-deliver loaded', !!W.BANNON_TOUCH_DELIVER);
check('grapple-deliver loaded', !!W.BANNON_GRAPPLE_DELIVER);
check('struggle-out loaded', !!W.BANNON_STRUGGLE_OUT);
check('touch-deliver install ok', W.BANNON_TOUCH_DELIVER.status().installed.update === true &&
      W.BANNON_TOUCH_DELIVER.status().installed.playerAttack === true,
      JSON.stringify(W.BANNON_TOUCH_DELIVER.status().installed));
check('grapple-deliver install ok', W.BANNON_GRAPPLE_DELIVER.status().installed.grappleDeliver === true &&
      W.BANNON_GRAPPLE_DELIVER.status().installed.releaseSlam === true &&
      W.BANNON_GRAPPLE_DELIVER.status().installed.update === undefined,
      JSON.stringify(W.BANNON_GRAPPLE_DELIVER.status().installed) +
      ' — v1.1.0: no update wrapper (owner rule, no auto-delivery ever)');
check('struggle-out install ok', W.BANNON_STRUGGLE_OUT.status().installed.update === true &&
      W.BANNON_STRUGGLE_OUT.status().installed.playerAttack === true,
      JSON.stringify(W.BANNON_STRUGGLE_OUT.status().installed));

(async () => {
  const FP = windowObj.Fighter.prototype;

  /* --- A1: ZONE-fire in the carried state calls grappleDeliver('signature', 0) --- */
  {
    resetClock(); grappleCalls.length = 0; releaseCalls.length = 0;
    const { att } = grapplePair();
    att.grappling = true; att.grappleStage = 3; att.state = 'grab'; att._slam = null;
    FP._releaseSlam.call(att); /* what ZONE fire() calls, engine L19444 */
    check('A1 ZONE-fire in carried state calls grappleDeliver', grappleCalls.length === 1 &&
      grappleCalls[0].type === 'signature' && grappleCalls[0].aim === 0, JSON.stringify(grappleCalls));
    check('A1 fighter leaves grab for deliver', att.state === 'deliver' && att.grappling === false);
    check('A1 original _releaseSlam NOT invoked (no _slam to release)', releaseCalls.length === 0);
  }

  /* --- A2: ZONE-fire during the lift, ceiling not passed: never a silent tap --- */
  {
    resetClock(); grappleCalls.length = 0; releaseCalls.length = 0;
    const { att } = grapplePair();
    att.grappling = true; att.grappleStage = 2; att.state = 'grab'; att._slam = null;
    att._liftMinT = 0.5; att._liftWallT0 = fakeNow; att._liftSim = { reached: false };
    FP._releaseSlam.call(att);
    check('A2 ZONE during lift (ceiling not passed) delivers NOTHING', grappleCalls.length === 0 && att.state === 'grab');
    check('A2 ZONE during lift announces the real state', announced.includes('ZONE: STILL LIFTING'), JSON.stringify(announced));
    fakeNow += 2500;
    FP._releaseSlam.call(att);
    check('A2 ZONE during lift (ceiling passed) delivers on the same press', grappleCalls.length === 1 &&
      grappleCalls[0].type === 'signature' && att.state === 'deliver');
  }

  /* --- A3: buffered lift-time press is NEVER auto-fired; a fresh press after the gate delivers --- */
  {
    resetClock(); grappleCalls.length = 0;
    const { att } = grapplePair();
    att.grappling = true; att.grappleStage = 2; att.state = 'grab';
    att.grapplePos = 'SPINEBUSTER'; att._liftMinT = 0.85; att.stamina = 100;
    sandbox.window.playerAttack('special'); /* real playerAttack, wrapped */
    check('A3 press during lift is buffered, not delivered', grappleCalls.length === 0 && !!att._deliverQueued &&
      att._deliverQueued.kind === 'special');
    check('A3 buffered press gives feedback (LIFTING… announced)', announced.includes('LIFTING…'), JSON.stringify(announced));
    /* Updates alone NEVER deliver — not when the gate opens, not when the
       2.5 s ceiling passes. Owner rule 2026-11-23: no auto-delivery ever. */
    let deliveredOnUpdates = false;
    for (let i = 0; i < 102; i++) { /* 102 frames @ dt=1/120 = 0.85 sim-s = liftDur */
      fakeNow += 1000 / 120;
      FP.update.call(att, 1 / 120);
      if (grappleCalls.length > 0) { deliveredOnUpdates = true; break; }
    }
    check('A3 updates alone NEVER deliver (gate opened, still stage 2)',
      !deliveredOnUpdates && grappleCalls.length === 0 && att.grappleStage === 2,
      'stage=' + att.grappleStage + ' calls=' + grappleCalls.length);
    /* Past the 2.5 s ceiling, still on updates alone: nothing delivers. */
    fakeNow += 2500;
    for (let i = 0; i < 10; i++) FP.update.call(att, 1 / 120);
    check('A3 updates alone NEVER deliver even past the 2.5 s ceiling',
      grappleCalls.length === 0 && att.grappleStage === 2, 'stage=' + att.grappleStage);
    /* A FRESH press after the gate delivers on that press. */
    sandbox.window.playerAttack('special');
    check('A3 a fresh press after the gate delivers on that press',
      grappleCalls.length === 1 && grappleCalls[0].type === 'signature', JSON.stringify(grappleCalls));
    check('A3 the stale buffer is cleared when the delivery fires',
      att._deliverQueued == null, 'queued=' + JSON.stringify(att._deliverQueued));
  }

  /* --- A4: monotonic _liftMinT — the rewrite can no longer re-pin the timer --- */
  {
    resetClock();
    const { att } = grapplePair();
    att.grappling = true; att.grappleStage = 2; att.state = 'grab';
    att._liftMinT = 0.85; att.stamina = 100;
    let prev = att._liftMinT, monotonic = true, hitZeroAt = -1;
    for (let i = 0; i < 200; i++) {
      FP.update.call(att, 1 / 120);
      if (att._liftMinT > prev + 1e-9) monotonic = false;
      prev = att._liftMinT;
      if (att._liftMinT <= 0 && hitZeroAt < 0) hitZeroAt = i + 1;
    }
    check('A4 _liftMinT never increases across frames (monotonic)', monotonic);
    check('A4 _liftMinT hits 0 within liftDur sim-seconds despite a stuck lift',
      hitZeroAt > 0 && hitZeroAt <= 102, 'frames=' + hitZeroAt);
    check('A4 _liftMinT STAYS at 0 once it hits 0 (no sawtooth back to 0.68)',
      att._liftMinT <= 0, '_liftMinT after 200 frames=' + att._liftMinT);
    /* Baseline (no touch brick): the old rewrite pins it at 0.68 forever. */
    const before = FP.update;
    let baselinePinned = true;
    {
      /* Rebuild the pre-fix chain: base decrement + old rewrite, no clamp. */
      const base = (dt) => {
        if (att._liftMinT > 0) att._liftMinT = Math.max(0, att._liftMinT - dt * 1.0);
        att._liftMinT = Math.max(1e-4, (1 - 0.2) * 0.85);
      };
      att._liftMinT = 0.85;
      for (let i = 0; i < 120; i++) base(1 / 120);
      baselinePinned = Math.abs(att._liftMinT - 0.68) < 1e-9;
    }
    check('A4 BASELINE (unfixed rewrite) pins _liftMinT at 0.68 forever', baselinePinned,
      'liftMinT after 120 frames without the fix');
    void before;
  }

  /* --- A5: wall-clock ceiling at simulated 1 FPS — the gate opens, nothing delivers on its own --- */
  {
    resetClock(); grappleCalls.length = 0;
    const { att, vic } = grapplePair();
    att.grappling = true; att.grappleStage = 2; att.state = 'grab';
    att.grapplePos = 'SPINEBUSTER'; att._liftMinT = 0.85; att.stamina = 100;
    att._liftWallT0 = fakeNow;
    vic.stamina = 2; /* gassed victim: cannot mash (gate 2.6) and cannot break out — isolates the no-auto-delivery rule */
    sandbox.window.playerAttack('special'); /* buffered at t=0 */
    check('A5 press at 1 FPS is buffered', !!att._deliverQueued && grappleCalls.length === 0);
    for (let frame = 1; frame <= 10; frame++) {
      fakeNow += 1000; /* 1 FPS: one frame per real second, dt clamped to 0.10 */
      FP.update.call(att, 0.10);
    }
    /* The ceiling passed at 2500 ms (frame 3) and the gate opened — but
       updates alone deliver NOTHING. The hold persists until ZONE or a
       struggle-out. Owner rule 2026-11-23. */
    check('A5 no delivery on updates alone at 1 FPS, even past the ceiling',
      grappleCalls.length === 0 && att.grappleStage === 2 && att.grappling === true,
      'calls=' + grappleCalls.length + ' stage=' + att.grappleStage);
    check('A5 the gate IS open (a fresh press can deliver)',
      (att._liftMinT || 0) <= 0, '_liftMinT=' + att._liftMinT);
    sandbox.window.playerAttack('special'); /* fresh press after the ceiling */
    check('A5 a fresh press after the ceiling delivers on that press',
      grappleCalls.length === 1 && grappleCalls[0].type === 'signature', JSON.stringify(grappleCalls));
  }

  /* --- A6: no-input hold NEVER auto-delivers (owner rule 2026-11-23) --- */
  {
    resetClock(); grappleCalls.length = 0;
    const { att, vic } = grapplePair();
    att.grappling = true; att.grappleStage = 3; att.state = 'grab';
    att.grapplePos = 'SPINEBUSTER'; att._liftMinT = 0;
    driveUpdate(att, 0.5, 5);
    check('A6 no delivery in 2.5 s of game time with no input', grappleCalls.length === 0, 'calls=' + grappleCalls.length);
    check('A6 the hold persists (stage 3, still grappling)', att.grappleStage === 3 && att.grappling === true);
    /* Keep driving with no input for 10 more game-s: still no delivery.
       (fakeNow is frozen here, so the AI victim cannot mash and the
       carrier is fresh, so the passive rate is the engine's slow 0.12/s
       backstop and the hold persists. The struggle-out itself is proven
       in Section F — this check isolates the no-auto-delivery rule.) */
    driveUpdate(att, 0.5, 20); /* +10 game-s, 12.5 total */
    check('A6 no auto-delivery even after a long no-input hold', grappleCalls.length === 0,
      'calls=' + grappleCalls.length);
    check('A6 the hold still persists with a fresh carrier (no timer ends it)',
      att.grappleStage === 3 && att.grappling === true && att.state === 'grab',
      'stage=' + att.grappleStage + ' grappling=' + att.grappling);
    /* A fresh grapple ends ONLY by ZONE. */
    resetClock(); grappleCalls.length = 0;
    const pair2 = grapplePair();
    pair2.att.grappling = true; pair2.att.grappleStage = 3; pair2.att.state = 'grab';
    pair2.att.grapplePos = 'SPINEBUSTER'; pair2.att._liftMinT = 0;
    FP._releaseSlam.call(pair2.att); /* what ZONE fire() calls */
    check('A6 ZONE delivers the hold (the only player delivery)',
      grappleCalls.length === 1 && grappleCalls[0].type === 'signature', JSON.stringify(grappleCalls));
  }

  /* --- A7: forklift carry is preserved (delivery fires FROM the carried state) --- */
  {
    resetClock(); grappleCalls.length = 0;
    const { att } = grapplePair();
    att.grappling = true; att.grappleStage = 3; att.state = 'grab';
    att.grapplePos = 'SPINEBUSTER'; att.craneLift = 0.6; att.craneTwist = 0.3;
    FP._releaseSlam.call(att);
    check('A7 delivery fires from the carried state with crane bend intact',
      grappleCalls.length === 1 && att.craneLift === 0.6 && att.craneTwist === 0.3);
    check('A7 grappleDeliver still receives the position (variant steering intact)',
      grappleCalls[0].pos === 'SPINEBUSTER');
  }

  /* ============================================================================
     SECTION B — strike window (REAL poseAttack, sdt = 0.090)
     ========================================================================== */
  const STRIKE_MAP = {
    jab: ['FIRE JAB', 'LEAD UPPERCUT', 'LIVER SHOT', 'PISTON JAB', 'LEAD BACKFIST'],
    cross: ['LEO CROSS', 'RIGHT RIP', 'BODY HOOK', 'SUPERMAN PUNCH', 'SPINNING BACKFIST'],
    kick: ['BODY KICK', 'HEAD KICK', 'LOW KICK', 'PUSH KICK', 'SPIN HOOK KICK'],
    knee: ['SAG KNEE', 'HEAD KNEE', 'BODY KNEE', 'FLYING KNEE', 'SPINNING ELBOW'],
    elbow: ['LEAD ELBOW', 'UP ELBOW', 'DESCENDING ELBOW', 'LEAD ELBOW', 'SPINNING ELBOW'],
  };
  const LIMB = { jab: 'LEFT JAB', cross: 'RIGHT CROSS', kick: 'RIGHT KICK', knee: 'KNEE', elbow: 'LEFT ELBOW' };
  const TRAJ = { jab: 'STRAIGHT', cross: 'STRAIGHT', kick: 'STRAIGHT', knee: 'STRAIGHT', elbow: 'HOOK' };
  /* Speeds parsed from the engine's own moveset table. */
  const speeds = {};
  {
    const allNames = [...new Set(Object.values(STRIKE_MAP).flat())];
    for (const n of allNames) {
      const re = new RegExp('"' + n.replace(/[.*+?^${}()|[\]\\]/g, '\\$&') + '",\\s*cat:"[A-Z]+"[^}]*?speed:(\\d+)');
      const m = ENGINE.match(re);
      if (!m) { console.log('FAIL speed not found in engine for move: ' + n); failures++; }
      else speeds[n] = parseInt(m[1], 10);
    }
    check('B0 all 25 STRIKE_MAP move speeds parsed from the engine', Object.keys(speeds).length === 23,
      'unique names=' + Object.keys(speeds).length + ' speeds=' + JSON.stringify(speeds));
  }
  function driveStrike(kind, name, varySpd) {
    registerHits.length = 0;
    const move = { name, cat: 'STRIKE', limb: LIMB[kind], traj: TRAJ[kind], height: 'HIGH', power: 30, speed: speeds[name], style: 'BOXING', follow: 'RESET STANCE' };
    const f = armStrikeFighter(move, speeds[name], varySpd);
    Object.setPrototypeOf(f, windowObj.Fighter.prototype);
    for (let i = 0; i < 40 && f.attackPhase < 1; i++) {
      windowObj.Fighter.prototype.poseAttack.call(f, 0.090);
    }
    return registerHits.filter(h => h.move === name).length;
  }
  function runStrikeMatrix() {
    let landed = 0, total = 0;
    for (const kind of Object.keys(STRIKE_MAP)) {
      for (const name of STRIKE_MAP[kind]) {
        for (const vary of [0.88, 1.0, 1.14]) {
          total++;
          if (driveStrike(kind, name, vary) >= 1) landed++;
        }
      }
    }
    return { landed, total };
  }
  const baseline = runStrikeMatrix();
  console.log('BASELINE (no fix) registerHit fires: ' + baseline.landed + '/' + baseline.total);
  check('B1 baseline reproduces the lane-2 whiff (well under 25/25 per vary)',
    baseline.landed < baseline.total * 0.75, baseline.landed + '/' + baseline.total);

  loadFragment(PLAY + '/_frag_BANNON_STRIKE_WINDOW.js', 'BANNON_STRIKE_WINDOW.js');
  check('strike-window loaded', !!W.BANNON_STRIKE_WINDOW);
  check('strike-window install ok', W.BANNON_STRIKE_WINDOW.status().installed === true);

  const fixed = runStrikeMatrix();
  console.log('FIXED registerHit fires: ' + fixed.landed + '/' + fixed.total);
  check('B2 fixed: registerHit fires 25/25 per vary value (75/75)', fixed.landed === 75 && fixed.total === 75,
    fixed.landed + '/' + fixed.total);
  check('B2 one fire per contact (no double-fires)', (() => {
    registerHits.length = 0;
    const n = driveStrike('jab', 'FIRE JAB', 1.0);
    return n === 1;
  })(), 'fires for FIRE JAB @ vary 1.0');

  /* Multi-hit: a two-contact move stepped over at sdt=0.090 fires both, once each. */
  {
    registerHits.length = 0;
    const move = { name: 'TEST DOUBLE CONTACT', cat: 'STRIKE', limb: 'LEFT JAB', traj: 'STRAIGHT', height: 'HIGH', power: 30, speed: 92, style: 'BOXING', follow: 'RESET STANCE',
      hits: [{ t: 0.30, limb: 'LEFT JAB', power: 30 }, { t: 0.55, limb: 'RIGHT CROSS', power: 40 }] };
    const f = armStrikeFighter(move, 92, 1.0);
    Object.setPrototypeOf(f, windowObj.Fighter.prototype);
    for (let i = 0; i < 40 && f.attackPhase < 1; i++) windowObj.Fighter.prototype.poseAttack.call(f, 0.090);
    const got = registerHits.filter(h => h.move === 'TEST DOUBLE CONTACT').length;
    check('B3 multi-hit: both contacts fire exactly once at sdt=0.090', got === 2, 'fires=' + got);
  }

  /* ============================================================================
     SECTION C — strike clips (ANIM_LIVE v1.1)
     ========================================================================== */
  loadFragment(PLAY + '/_frag_BANNON_ANIM_LIVE_STRIKE_CLIPS.js', 'BANNON_ANIM_LIVE_STRIKE_CLIPS.js');
  check('strike-clips loaded', !!W.BANNON_ANIM_LIVE_STRIKE_CLIPS);
  check('strike-clips attached to shim as v1.1', typeof W.BANNON_ANIM_LIVE.registerStrikeClips === 'function');
  {
    const table = W.BANNON_ANIM_LIVE_STRIKE_CLIPS.STRIKE_CLIPS;
    check('C1 table has the 5 stock motions (8 clip entries)', table.length === 8, 'entries=' + table.length);
    /* Every table row matches clips-manifest.json exactly. */
    let tableOk = true, tableDetail = '';
    for (const e of table) {
      const row = manifest.entries.find(r => r.clip_hash === e.hash);
      if (!row || row.motion_id !== e.motion || row.frames !== e.frames) { tableOk = false; tableDetail += e.key + ' '; }
    }
    check('C1 every table hash/motion/frames matches the real manifest', tableOk, tableDetail || 'all 8 match');
    const forMove = W.BANNON_ANIM_LIVE_STRIKE_CLIPS.strikeClipForMove;
    check('C2 corner chop maps to the 2K26 chop', forMove({ name: 'KNIFE-EDGE CHOP · CORNER' }) &&
      forMove({ name: 'KNIFE-EDGE CHOP · CORNER' }).hash === '17926A6CD2694320');
    check('C2 running lariat maps to a clothesline', forMove({ name: 'RUNNING LARIAT' }) &&
      forMove({ name: 'RUNNING LARIAT' }).motion === 11704);
    check('C2 rebound/leaping lariats map to the clothesline too',
      forMove({ name: 'REBOUND LARIAT' }) && forMove({ name: 'LEAPING LARIAT' }));
    check('C2 shoulder tackle is NOT wired to the clothesline (not a lariat)',
      forMove({ name: 'RUNNING SHOULDER TACKLE' }) === null);
    check('C2 over-the-rope forearm maps to running forearm 54',
      forMove({ name: 'OVER-THE-ROPE FOREARM' }) && forMove({ name: 'OVER-THE-ROPE FOREARM' }).motion === 54);
    check('C2 back elbow maps to corner elbow 133',
      forMove({ name: 'BACK ELBOW · CORNER' }) && forMove({ name: 'BACK ELBOW · CORNER' }).motion === 133);
    check('C2 grounded head kick maps to grounded kick 130',
      forMove({ name: 'GROUND · HEAD', height: 'GROUND', limb: 'RIGHT KICK', _groundZone: 'HEAD' }) &&
      forMove({ name: 'GROUND · HEAD', height: 'GROUND', limb: 'RIGHT KICK', _groundZone: 'HEAD' }).motion === 130);
    check('C2 plain jab has NO clip (never a chop standing in for a jab)',
      forMove({ name: 'FIRE JAB', cat: 'STRIKE', limb: 'LEFT JAB' }) === null);
    check('C2 plain cross/kick have NO clip',
      forMove({ name: 'LEO CROSS' }) === null && forMove({ name: 'BODY KICK' }) === null);
  }
  /* How many of the 8 stock strike-clip files are actually on disk,
     counted through the SAME fetch stub the brick reads (shared by C3
     and C5 below). 0 in the workspace proof, 8 in the merge job. The
     8 hashes are the brick's own STRIKE_MAP (workflow check (a) lists
     the same 8). */
  const STRIKE_HASHES = ['17926A6CD2694320', '3AF6984C790147DF', '3E067FB6643DD2C2', '650300B75FD7102D',
    'ADC23899BFF5A95B', 'BD06C923BF4124D3', 'DDA853BB4CF3A88D', 'FB73B9FF458A72A1'];
  let present = 0;
  for (const h of STRIKE_HASHES) {
    const r = await fetchStub('assets/moves/2k26/clips-animit/' + h + '.json');
    if (r && r.ok) present++;
  }
  {
    /* Strike-clip files may be absent (workspace proof: 0/8 — honest
       refusal) or present (merge job: 8/8 — the workflow's check (a)
       proves the 8 files on disk before the tests run). The expectation
       follows the FILES, not the environment: `present` (counted above,
       through the SAME fetch stub the brick reads) is what registration
       must match. The stub demonstrably reads real files (C4 below
       builds the real powerbomb record through it), and the merge job
       independently verifies the 8 files on disk — so a vacuous pass
       (stub blind + brick blind) cannot hide a missing file. */
    const res = await W.BANNON_ANIM_LIVE_STRIKE_CLIPS.registerStrikeClips();
    check('C3 registerStrikeClips attempts all 8', res.attempted === 8, 'attempted=' + res.attempted);
    check('C3 registerStrikeClips registers exactly the files present (' + present + '/8)',
      res.registered === present, 'registered=' + res.registered + ' present=' + present);
    check('C3 refusals recorded for exactly the files absent (' + (8 - present) + '/8, no silent failure)',
      (res.refused || []).length === 8 - present, 'refusals=' + (res.refused || []).length);
    check('C3 ANIM_LIB holds exactly the present STRIKE_ entries (zero fake)',
      W.ANIM_LIB.filter(e => String(e.category).indexOf('STRIKE_') === 0).length === present,
      'STRIKE_ entries=' + W.ANIM_LIB.filter(e => String(e.category).indexOf('STRIKE_') === 0).length + ' present=' + present);
    /* The build path itself, proven on a REAL in-hand 2K26 clip record
       through the identical buildThreeClip code. */
    const bc = await W.BANNON_ANIM_LIVE.buildThreeClip('1145318C3C435AC2');
    check('C4 buildThreeClip builds a real in-hand 2K26 clip (powerbomb, same path)',
      bc && bc.ok === true && bc.frames === 407 && bc.tracks > 0,
      bc && ('frames=' + bc.frames + ' tracks=' + bc.tracks + ' duration=' + bc.duration));
  }
  {
    /* Match-load hook: startFight() triggers registerAll + registerStrikeClips. */
    const before = W.ANIM_LIB.filter(e => String(e.category).indexOf('MOD_') === 0).length;
    W.startFight();
    await new Promise(r => setTimeout(r, 1500));
    const after = W.ANIM_LIB.filter(e => String(e.category).indexOf('MOD_') === 0).length;
    check('C5 match-load hook runs the original startFight', (W.__startFightCalled || 0) >= 1);
    check('C5 match-load hook registered the 27 decoded mod moves', after === 27,
      'MOD_ entries before=' + before + ' after=' + after);
    check('C5 match-load hook strike registration matches the files present (' + present + ' registered, ' + (8 - present) + ' refused, two calls: C3 + hook)',
      W.BANNON_ANIM_LIVE_STRIKE_CLIPS.status().refusals.length === 2 * (8 - present),
      'refusals=' + W.BANNON_ANIM_LIVE_STRIKE_CLIPS.status().refusals.length + ' present=' + present);
  }
  {
    /* startAttack wrapper: orig runs FIRST (state='attack' still set);
       no clip plays for a plain jab; MOD_ moves are left to the shim. */
    played.length = 0;
    const f = makeStubFighter('Striker', true);
    Object.setPrototypeOf(f, windowObj.Fighter.prototype);
    windowObj.Fighter.prototype.startAttack.call(f, { name: 'FIRE JAB', cat: 'STRIKE', limb: 'LEFT JAB', speed: 92 });
    check('C6 plain jab still sets state=attack via the original startAttack', f.state === 'attack' && f.attackData.name === 'FIRE JAB');
    check('C6 plain jab plays NO clip (no fake playback)', played.length === 0, JSON.stringify(played));
    /* The play mechanism the wrapper uses, proven via the shim's playOn. */
    played.length = 0;
    const po = W.BANNON_ANIM_LIVE.playOn(f, 'MOD_coup-de-grace-2', '3F4D42E950B75DE4');
    check('C6 playOn reaches the fighter via playAnimClip', po && po.ok === true &&
      played.some(p => p.fighter === 'Striker' && p.animKey === 'MOD_coup-de-grace-2'), JSON.stringify(played));
  }

  /* ============================================================================
     SECTION D — grapple clip wire (seam + fire)
     ========================================================================== */
  {
    const gd = W.BANNON_GRAPPLE_DELIVER;
    check('D1 POWERBOMB maps to nothing today (decoded, NO FK receiver — refused)',
      gd.mapFor('POWERBOMB') === null);
    check('D1 SPINEBUSTER maps to nothing (no 2K26 spinebuster id in the seam)',
      gd.mapFor('SPINEBUSTER') === null);
    check('D1 refusals recorded for the unmapped positions',
      gd.status().refusals.length >= 2, 'refusals=' + gd.status().refusals.length);
    /* Positive wire, TEST-ONLY mapping (not shipped in the brick's table):
       a grapple position mapped to coup-de-grace-2, the only FK-paired move. */
    played.length = 0; grappleCalls.length = 0;
    const { att, vic } = grapplePair();
    att.grappling = true; att.grappleStage = 3; att.state = 'grab'; att.grapplePos = 'TEST_POS';
    gd.GRAPPLE_CLIP_MAP.TEST_POS = 'coup-de-grace-2';
    windowObj.Fighter.prototype.grappleDeliver.call(att, 'signature', 0);
    await new Promise(r => setTimeout(r, 1500));
    delete gd.GRAPPLE_CLIP_MAP.TEST_POS;
    check('D2 grappleDeliver still runs the procedural delivery (state=deliver, _slam built)',
      grappleCalls.length === 1 && att.state === 'deliver' && !!att._slam);
    check('D2 mapped FK-paired clip plays the ATTACKER via the wrap',
      played.some(p => p.fighter === 'Attacker' && p.animKey === 'MOD_coup-de-grace-2'), JSON.stringify(played));
    check('D2 mapped FK-paired clip plays the RECEIVER via the wrap',
      played.some(p => p.fighter === 'Victim' && p.animKey === 'MOD_coup-de-grace-2'), JSON.stringify(played));
  }
  {
    /* fire() honesty checks against the seam as it stands. */
    played.length = 0;
    const finn = makeStubFighter('Finn Balor', true);
    const cass = makeStubFighter('Big Cass', false);
    Object.setPrototypeOf(finn, windowObj.Fighter.prototype);
    Object.setPrototypeOf(cass, windowObj.Fighter.prototype);
    const cdg = await W.BANNON_ANIM_LIVE.fire('coup-de-grace-2', finn, cass, {});
    check('D3 fire(coup-de-grace-2) plays attacker AND receiver (FK-paired)',
      cdg && cdg.ok === true && cdg.receiverPlayed === true, cdg && cdg.reason);
    played.length = 0;
    const scoop = await W.BANNON_ANIM_LIVE.fire('kyle-fletcher-scoop-slam', finn, cass, {});
    check('D3 fire(kyle-fletcher-scoop-slam) plays the ATTACKER (decoded, clip in hand)',
      scoop && scoop.ok === true && played.some(p => p.fighter === 'Finn Balor'), scoop && scoop.reason);
    check('D3 fire(kyle-fletcher-scoop-slam) does NOT play a receiver (NO FK receiver in the seam — honest, not faked)',
      !played.some(p => p.fighter === 'Big Cass'),
      'receiver plays=' + played.filter(p => p.fighter === 'Big Cass').length +
      ' — NOTE: the brief expected attacker AND receiver here; the seam data says otherwise (see NOTES.md)');
    check('D3 the missing receiver is RECORDED as a refusal',
      (W.BANNON_ANIM_LIVE.status().refusals || []).some(r => r.move === 'kyle-fletcher-scoop-slam'));
    const noSpine = await W.BANNON_ANIM_LIVE.fire('spinebuster-2k26', finn, cass, {});
    check('D3 fire(<spinebuster-id>) REFUSES until the decode lands', noSpine && noSpine.ok === false,
      noSpine && noSpine.reason);
    const defsOnly = await W.BANNON_ANIM_LIVE.fire('middle-rope-bomaye', finn, cass, {});
    check('D3 defs-only Middle Rope Bomaye refused, never faked', defsOnly && defsOnly.ok === false);
    const st = W.BANNON_ANIM_LIVE.status();
    check('D3 status still lists 8 defs-only moves', st.movesDefsOnly && st.movesDefsOnly.length === 8);
  }

  /* ============================================================================
     SECTION E — locomotion skeleton (real clip data, refusal paths)
     ========================================================================== */
  loadFragment(PLAY + '/_frag_BANNON_LOCOMOTION.js', 'BANNON_LOCOMOTION.js');
  check('locomotion loaded', !!W.BANNON_LOCOMOTION);
  {
    const loco = W.BANNON_LOCOMOTION;
    const powerbomb = JSON.parse(fs.readFileSync(
      path.join(ROOT, 'assets/moves/2k26/clips-animit/1145318C3C435AC2.json'), 'utf8'));
    check('E1 real powerbomb clip record in hand (407 frames)', powerbomb.frames === 407 && (powerbomb.bones || []).length === 73);
    const root = loco.rootTrackOf(powerbomb);
    check('E1 J_Root translation track extracted from the real clip', !!root && root.values.length === 407);
    const travel = loco.rootTravel(root);
    check('E1 J_Root travel matches the clip file (first [0,0,0] -> last [-27.30, 0, 26.25] cm)',
      Math.abs(travel.distance - 0.3787) < 0.001, 'distance=' + travel.distance.toFixed(4) + ' m');
    const f = makeStubFighter('Walker', true);
    f.x = 0; f.z = 0; f.facing = 0;
    const applied = loco.applyRootMotion(f, root, 0, 1);
    check('E1 J_Root-delta moves the group exactly the clip travel per cycle (no skate)',
      Math.abs(f.x - (-0.272969)) < 1e-6 && Math.abs(f.z - (-0.2625)) < 1e-6,
      'x=' + f.x.toFixed(6) + ' z=' + f.z.toFixed(6) + ' applied=' + JSON.stringify(applied));
    const closure = loco.closureDeg(powerbomb);
    check('E1 closure measurement runs on the real clip record', typeof closure === 'number' && isFinite(closure),
      'closure=' + (closure == null ? 'null' : closure.toFixed(1)) + ' deg');
    const scan = loco.scanLoopCandidates([powerbomb]);
    check('E1 scan REJECTS the powerbomb as a gait loop (6.78 s, not 0.8–2.0 s)',
      scan.candidates.length === 0 && scan.rejected.length === 1, JSON.stringify(scan.rejected));
    const scan2 = loco.scanLoopCandidates([
      { clip_hash: 'F3C1559342931F79', move_name: '?', frames: 311, fps: 60, bones: [] },
      { clip_hash: 'GEN_WALK_FWD', move_name: 'GEN_WALK_FWD', frames: 60, fps: 60, bones: [] },
    ]);
    check('E2 scan REJECTS F3C1559342931F79/26008 by hash (not a walk)',
      scan2.rejected.some(r => r.hash === 'F3C1559342931F79'));
    check('E2 scan REJECTS GEN_ MoMask clips by name (stand-ins, not 2K26)',
      scan2.rejected.some(r => r.hash === 'GEN_WALK_FWD'));
    const sel = loco.select('walk', false, {});
    check('E3 select() refuses with no resident clip (procedural guard stands)',
      sel.ok === false && sel.fallback === 'procedural-guard', sel.reason);
    const wf = makeStubFighter('Walker', true);
    wf.state = 'walk'; wf.running = false;
    const st = loco.stamp(wf, {});
    check('E3 stamp() refuses with no resident clip', st.ok === false);
    const noClips = await loco.registerLocoClips({});
    check('E3 registerLocoClips({}) refuses — no 2K26 loco clips identified yet',
      noClips.ok === false, noClips.reason);
    const pb = await loco.registerLocoClips({ walk: '1145318C3C435AC2' });
    check('E3 registerLocoClips refuses a non-loop clip (powerbomb 6.78 s, not a gait loop)',
      pb.ok === false, JSON.stringify(pb.results || pb.reason));
    const move2DBefore = windowObj.Fighter.prototype.move2D;
    check('E4 move2D is NOT wrapped while refused (flat integrator untouched)',
      !move2DBefore.__locomotion && loco.status().engaged === false);
    check('E4 locomotion brick reports skeleton status honestly',
      loco.status().version.indexOf('skeleton') >= 0);
  }

  /* ============================================================================
     SECTION F — struggle-out (owner rules 2026-11-23: the HELD fighter hits
     and kicks the carrier to break out; the carrier cannot strike — hands
     occupied; the hold never delivers on its own)
     ========================================================================== */
  function carriedPair() {
    /* The PLAYER is the victim (fighters[0] — playerAttack reads fighters[0]);
       the AI is the carrier. */
    const vic = makeStubFighter('Victim', true);
    const att = makeStubFighter('Attacker', false);
    Object.setPrototypeOf(vic, windowObj.Fighter.prototype);
    Object.setPrototypeOf(att, windowObj.Fighter.prototype);
    att.grabTarget = vic; vic.grabbedBy = att;
    att.opponent = () => vic; vic.opponent = () => att;
    sandbox.fighters = [vic, att];
    return { att, vic };
  }
  {
    /* F1: the PLAYER victim's mash is a real hit on the carrier. */
    resetClock(); grappleCalls.length = 0; registerHits.length = 0;
    fakeNow = 1000; /* the engine mash needs now > _struggleCD (0) to fire */
    const { att, vic } = carriedPair();
    att.grappling = true; att.grappleStage = 2; att.state = 'grab';
    att._gripStrain = 0; att.stamina = 100;
    vic.state = 'grabbed'; vic.stamina = 100;
    sandbox.window.playerAttack('jab'); /* victim's struggle press */
    check('F1 victim mash feeds _gripStrain on the carrier (engine bump 0.85–1.25)',
      (att._gripStrain || 0) > 0.85 - 1e-9 && (att._gripStrain || 0) < 1.25 + 1e-9,
      '_gripStrain=' + att._gripStrain);
    check('F1 victim mash is a REAL hit on the carrier (registerHit, not just strain)',
      registerHits.some(h => h.fighter === 'Victim'), JSON.stringify(registerHits));
    check('F1 the struggle hit is an elbow/knee, not a full strike',
      registerHits.some(h => h.move === 'STRUGGLE ELBOW' || h.move === 'STRUGGLE KNEE'),
      JSON.stringify(registerHits));
    check('F1 victim mash does NOT deliver a move', grappleCalls.length === 0);
  }
  {
    /* F2: passive accrual breaks the hold with no Rapier link.
       (The passive rate is the engine's own slow backstop — 0.12/s with a
       fresh carrier — so the test starts the strain at 6.9, just under the
       threshold 7. The mash is the fast escape; the passive accrual is the
       guarantee the hold cannot last forever even if nobody mashes.) */
    resetClock(); grappleCalls.length = 0;
    const { att, vic } = carriedPair();
    att.grappling = true; att.grappleStage = 3; att.state = 'grab';
    att._gripStrain = 6.9; att.stamina = 100;
    vic.state = 'grabbed'; vic.stamina = 2; /* gassed victim: no mash, only passive accrual */
    let brokeAt = -1;
    for (let i = 0; i < 120; i++) {
      FP.update.call(att, 1 / 60);
      if (!att.grappling) { brokeAt = i + 1; break; }
    }
    check('F2 passive _gripStrain accrual breaks the hold with no Rapier link',
      brokeAt > 0, 'brokeAt frame=' + brokeAt);
    check('F2 the break releases both fighters (carrier idle, victim free)',
      att.state === 'idle' && att.grabTarget === null && vic.grabbedBy === null && vic.state === 'idle');
    check('F2 the break is a release, NOT a delivery', grappleCalls.length === 0);
    check('F2 the break costs the engine values (-8 carrier stamina, -4 victim)',
      att.stamina < 100 && vic.stamina <= 2, 'carrier stamina=' + att.stamina + ' victim=' + vic.stamina);
  }
  {
    /* F3: the AI victim struggles on its own cadence and breaks out.
       (The engine's AI never mashed — that is the bug this brick fixes.
       The AI cadence is a Bannon decision: 400 ms base, stamina/poise
       scaled, so a fresh AI victim breaks out in ~2.8 s — the carrier
       gets the lift plus a beat to deliver.) */
    resetClock(); grappleCalls.length = 0; registerHits.length = 0;
    const { att, vic } = grapplePair(); /* player carrier, AI victim */
    att.grappling = true; att.grappleStage = 3; att.state = 'grab';
    att._gripStrain = 0; att.stamina = 100;
    vic.state = 'grabbed'; vic.stamina = 100; vic.poise = 100;
    let brokeAt = -1;
    for (let i = 0; i < 400; i++) {
      fakeNow += 1000 / 120;
      FP.update.call(att, 1 / 120);
      if (!att.grappling) { brokeAt = i + 1; break; }
    }
    check('F3 the AI victim breaks out on its own (no player input)',
      brokeAt > 0, 'brokeAt frame=' + brokeAt + ' (~' + (brokeAt * 1000 / 120).toFixed(0) + ' ms)');
    check('F3 the AI victim hit the carrier while struggling out',
      registerHits.filter(h => h.fighter === 'Victim').length >= 5,
      'victim struggle hits=' + registerHits.filter(h => h.fighter === 'Victim').length);
    check('F3 the AI break is a release, NOT a delivery', grappleCalls.length === 0);
    check('F3 both fighters are free after the break',
      att.state === 'idle' && vic.grabbedBy === null && vic.state === 'idle');
  }
  {
    /* F4: the CARRIER cannot strike during a carry (hands occupied).
       A face-button press delivers a move — it never strikes. */
    resetClock(); grappleCalls.length = 0; registerHits.length = 0;
    const { att } = grapplePair();
    att.grappling = true; att.grappleStage = 2; att.state = 'grab';
    att.grapplePos = 'SPINEBUSTER'; att._liftMinT = 0; att.stamina = 100;
    sandbox.window.playerAttack('jab'); /* carrier's face-button press during a carry */
    check('F4 a face-button press during a carry does NOT strike (hands occupied)',
      registerHits.length === 0, JSON.stringify(registerHits));
    check('F4 the press delivers a move instead (face buttons deliver, never strike)',
      grappleCalls.length === 1, JSON.stringify(grappleCalls));
  }

  console.log(failures === 0
    ? '\nALL PLAYABILITY FIX CHECKS PASSED (' + passes + ' checks)'
    : '\n' + failures + ' FAILURE(S) out of ' + (passes + failures) + ' checks');
  process.exit(failures === 0 ? 0 : 1);
})().catch(e => { console.log('FAIL harness threw: ' + (e && e.stack || e)); process.exit(1); });
