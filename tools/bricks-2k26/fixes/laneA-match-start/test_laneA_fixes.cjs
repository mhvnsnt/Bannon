/* Headless proof for Bannon lane A (match actually starts).
   ~/workspace/bannon-playtest-fixes-staging/A-match-start/test_laneA_fixes.cjs
   Run: node test_laneA_fixes.cjs   (exit 0 = all checks pass)

   What it proves, and how honestly:
   - Fragment syntax: node --check on both fragments.
   - Bell settle (pure logic, REAL fragment code in a vm): settleFighter
     copies resetForRound's positioning (x/z/facing/dir, root y=0, joints
     snapped to the REAL POSE.stance extracted from the engine) WITHOUT
     touching hp/stamina; ragdoll + interferer skipped; settleAll puts
     index 0 at -1.5 facing 0 and index 1 at +1.5 facing PI; the runtime
     bell listener settles on 'bannon:bell' and the 2.5 s grace path
     force-releases a still-entering fighter via BANNON_WALKOUT.skip().
   - Pin guard (pure logic, REAL fragment code in a vm): pinMayStart
     refuses a standing victim (state idle, shoulders 1.34 m), allows a
     down victim (state), a pinnedDown victim, a ragdoll, and a victim
     whose shoulders read 0.12 m without the state flag; pinCountMayAdvance
     honours the 400 ms grace, then refuses on shoulders-up and on gap
     > 1.15 m, allows covered. The runtime startPin wrapper refuses
     (never calls the wrapped startPin, counts the refusal) and allows.
   - Splice/output: all 13 audit markers + both lane A markers exactly
     once; the LANEA-1 stall edit present; output + twin byte-identical;
     NO NEW unparseable <script> blocks vs the pre-splice combined engine
     (one block, BANNON_ENVIRONMENTS, already fails the naive extraction
     in the base — recorded, not a splice defect).
   This is NOT a live match. The live-phone proof (bell settle on the
   real build, pin refusal in a real match, finite clock ticking) is
   probe/probe_laneA.cjs, run separately against the spliced engine. */
'use strict';
const fs = require('fs');
const vm = require('vm');
const { execFileSync } = require('child_process');
const os = require('os');
const path = require('path');

const WS = process.env.HOME + '/workspace';
const DIR = WS + '/bannon-playtest-fixes-staging/A-match-start';
const ENGINE = WS + '/bannon-424-merge-prep/combined-proof/BANNON_v150.html';
const OUT = DIR + '/BANNON_v150.laneA.html';

let failures = 0, passes = 0;
function check(name, cond, detail) {
  console.log((cond ? 'PASS' : 'FAIL') + ' ' + name + (detail != null ? ' — ' + detail : ''));
  if (cond) passes++; else failures++;
}

/* --- 1. fragment syntax --- */
for (const f of ['_frag_LANEA_BELL_SETTLE.js', '_frag_LANEA_PIN_GUARD.js']) {
  try { execFileSync('node', ['--check', DIR + '/' + f], { stdio: 'pipe' }); check('syntax ' + f, true); }
  catch (e) { check('syntax ' + f, false, String(e.message).slice(0, 200)); }
}

/* --- real POSE.stance extracted from the engine (brace-matched) --- */
function extractStance(src) {
  const anchor = src.indexOf('stance: {');
  if (anchor < 0) return null;
  let i = src.indexOf('{', anchor), depth = 0, start = i;
  for (; i < src.length; i++) {
    const c = src[i];
    if (c === '{') depth++;
    else if (c === '}') { depth--; if (depth === 0) return src.slice(start, i + 1); }
  }
  return null;
}
const engineSrc = fs.readFileSync(ENGINE, 'utf8');
const stanceSrc = extractStance(engineSrc);
check('real POSE.stance extracted from engine', !!stanceSrc);
const POSE = { stance: vm.runInNewContext('(' + stanceSrc + ')', {}) };
const JOINTS = ['pelvis','spineLow','spineMid','chest','head','neck','shL','shR','elL','elR','haL','haR','hipL','hipR','knL','knR','ftL','ftR'];
check('stance shoulders at 1.34 m (standing body)', POSE.stance.shL[1] === 1.34 && POSE.stance.shR[1] === 1.34);
check('stance feet at 0.05 m', POSE.stance.ftL[1] === 0.05 && POSE.stance.ftR[1] === 0.05);

/* --- vm harness: real fragment code, fake window/fighters --- */
function fakeFighter(name) {
  const J = {};
  JOINTS.forEach(j => { J[j] = { pos: { x: 0, y: 0, z: 0 }, snap(x, y, z) { this.pos = { x, y, z }; } }; });
  return {
    opts: { name }, state: 'walk', stateTime: 5, x: 0.1, z: -0.83, zone: 'FLOOR', zoneY: -0.85, y: -0.85,
    facing: 2.1, dir: 1, vx: 1.2, vz: 0.5, airLift: 0.3, hp: 5000, stamina: 40, maxHp: 10000,
    _entering: true, _entryPhase: 'RAMP', ragdoll: false, _interferer: false,
    J,
    root: { position: { x: 0, y: 0, z: 0, set(x, y, z) { this.x = x; this.y = y; this.z = z; } },
            rotation: { x: 0, y: 0, z: 0, set(x, y, z) { this.x = x; this.y = y; this.z = z; } },
            scale: { x: 1, y: 1, z: 1, set() {} } },
    ftTgtL: { set(x, y, z) { this.v = [x, y, z]; } },
    ftTgtR: { set(x, y, z) { this.v = [x, y, z]; } },
    isDown() { return !!this.ragdoll || this.state === 'down' || this.state === 'pinnedDown'; },
    worldJoint(n) { const p = this.J[n] ? this.J[n].pos : { x: 0, y: 1.34, z: 0 }; return { x: p.x, y: p.y, z: p.z }; },
  };
}
function poseDown(f) { // procedural pinnedDown pose: shoulders 0.12 m (engine L27902)
  ['pelvis','spineLow','spineMid','chest'].forEach(j => f.J[j].snap(0, 0.12, 0));
  f.J.shL.snap(-0.25, 0.12, 0.35); f.J.shR.snap(-0.25, 0.12, -0.35);
}

const listeners = {};
const timeouts = [];
const sandbox = {
  console,
  window: {
    ZONE_Y: { RING: 0, FLOOR: -0.85 },
    addEventListener(ev, fn) { (listeners[ev] = listeners[ev] || []).push(fn); },
    BANNON_WALKOUT: { _skipCalls: 0, active() { return true; }, skip() { this._skipCalls++; return true; } },
  },
  setTimeout(fn) { timeouts.push(fn); return timeouts.length; },
  POSE, JOINTS,
};
sandbox.window.window = sandbox.window;
sandbox.globalThis = sandbox;
vm.createContext(sandbox);
vm.runInContext(fs.readFileSync(DIR + '/_frag_LANEA_BELL_SETTLE.js', 'utf8'), sandbox);
const LA = sandbox.window.__laneA;
check('bell fragment installs window.__laneA', !!LA && typeof LA.settleFighter === 'function');

/* --- 2a. bell settle pure logic --- */
{
  const f = fakeFighter('BANNON');
  const ok = LA.settleFighter(f, -1.5);
  check('settleFighter settles', ok === true);
  check('settled at home spot (-1.5, 0)', f.x === -1.5 && f.z === 0);
  check('settled facing opponent (0)', f.facing === 0 && f.dir === 1);
  check('settled state idle, zone RING, zoneY 0, root y 0',
    f.state === 'idle' && f.zone === 'RING' && f.zoneY === 0 && f.root.position.y === 0);
  check('settled clears entering', f._entering === false && f._entryPhase === null);
  check('settled clears velocity + airLift', f.vx === 0 && f.vz === 0 && f.airLift === 0);
  check('settled snaps joints to stance (pelvis 0.90, shoulders 1.34)',
    f.J.pelvis.pos.y === 0.90 && f.J.shL.pos.y === 1.34 && f.J.ftL.pos.y === 0.05);
  check('settled does NOT touch hp/stamina', f.hp === 5000 && f.stamina === 40);
  const rag = fakeFighter('RAG'); rag.ragdoll = true;
  check('settleFighter skips ragdoll', LA.settleFighter(rag, -1.5) === false && rag.x === 0.1);
  const inf = fakeFighter('INT'); inf._interferer = true;
  check('settleFighter skips interferer', LA.settleFighter(inf, -1.5) === false);
}
{
  const a = fakeFighter('BANNON'), b = fakeFighter('VIPER');
  const done = LA.settleAll([a, b]);
  check('settleAll places both men', done.length === 2 && a.x === -1.5 && b.x === 1.5 && a.z === 0 && b.z === 0);
  check('settleAll faces them at each other', a.facing === 0 && b.facing === Math.PI);
}
/* --- 2b. bell listener + grace force-release (runtime install) --- */
{
  const a = fakeFighter('BANNON'), b = fakeFighter('VIPER');
  b.x = 0.1; b.z = -0.83; b.state = 'attack'; // probe2's post-bell VIPER position
  sandbox.fighters = [a, b];
  (listeners['bannon:bell'] || []).forEach(fn => fn({}));
  check('bell listener settles both men', a.x === -1.5 && b.x === 1.5 && b.state === 'idle' && b.zone === 'RING');
  check('bell listener records settledAt', LA.settledAt > 0 && LA.settled.length === 2);
  // grace path: a man still entering 2.5 s after the bell
  const c = fakeFighter('LATE'); c._entering = true; c._entryPhase = 'RAMP'; c.x = 0; c.z = -6;
  sandbox.fighters = [a, c];
  const before = sandbox.window.BANNON_WALKOUT._skipCalls;
  timeouts.forEach(fn => fn());
  check('grace force-release calls WALKOUT.skip', sandbox.window.BANNON_WALKOUT._skipCalls === before + 1);
  check('grace force-release settles the stuck man', c.x === 1.5 && c.z === 0 && c._entering === false);
  check('grace force-release counted', LA.forced >= 1);
}

/* --- 2c. pin guard pure logic --- */
sandbox.window.startPin = function() { sandbox.window.__startPinCalls = (sandbox.window.__startPinCalls || 0) + 1; };
vm.runInContext(fs.readFileSync(DIR + '/_frag_LANEA_PIN_GUARD.js', 'utf8'), sandbox);
const PG = sandbox.window.__laneA;
check('pin fragment extends window.__laneA', typeof PG.pinMayStart === 'function' && typeof PG.pinCountMayAdvance === 'function');
{
  const att = fakeFighter('BANNON');
  const standing = fakeFighter('VIPER'); // state walk, shoulders at stance 1.34
  standing.state = 'idle';
  // settle shoulders to stance so worldJoint reads 1.34
  LA.settleFighter(standing, 1.5);
  check('standing victim: shoulders read 1.34 m', Math.abs(standing.worldJoint('shL').y - 1.34) < 1e-9);
  const r1 = PG.pinMayStart(att, standing);
  check('pin refused: victim standing, state idle', r1.ok === false && /feet/.test(r1.reason));
  const down = fakeFighter('VIPER'); down.state = 'down'; poseDown(down);
  const r2 = PG.pinMayStart(att, down);
  check('pin allowed: victim down (state pass)', r2.ok === true && r2.via === 'state');
  const pinned = fakeFighter('VIPER'); pinned.state = 'pinnedDown'; poseDown(pinned);
  check('pin allowed: victim pinnedDown', PG.pinMayStart(att, pinned).ok === true);
  const rag = fakeFighter('VIPER'); rag.ragdoll = true;
  check('pin allowed: victim ragdolled', PG.pinMayStart(att, rag).ok === true);
  const flatNoFlag = fakeFighter('VIPER'); flatNoFlag.state = 'idle'; poseDown(flatNoFlag);
  const r5 = PG.pinMayStart(att, flatNoFlag);
  check('pin allowed: shoulders 0.12 m without state flag', r5.ok === true && r5.via === 'shoulders');
  check('shouldersDown true at 0.12 m', PG.shouldersDown(flatNoFlag) === true);
  check('shouldersDown false at 1.34 m', PG.shouldersDown(standing) === false);
  const vOnly = fakeFighter('VIPER');
  vOnly.V = { shL: { pos: { y: 0.10 } }, shR: { pos: { y: 0.14 } } };
  check('shouldersDown reads verlet V first', PG.shouldersDown(vOnly) === true);
  vOnly.V.shR.pos.y = 0.5;
  check('shouldersDown false when one shoulder up (verlet)', PG.shouldersDown(vOnly) === false);
  check('pin refused: null victim', PG.pinMayStart(att, null).ok === false);
}
{
  const att = fakeFighter('BANNON'), vic = fakeFighter('VIPER');
  att.x = -1.5; vic.x = 1.5; // 3 m apart
  vic.state = 'pinnedDown'; poseDown(vic);
  PG._setPinStartPerf(1000);
  const g1 = PG.pinCountMayAdvance(att, vic, 1200); // inside 400 ms grace
  check('count advances in 400 ms grace even 3 m apart', g1.ok === true && g1.via === 'grace');
  const g2 = PG.pinCountMayAdvance(att, vic, 2000); // past grace, gap 3 m
  check('count stalls past grace when attacker 3 m away', g2.ok === false && /reach/.test(g2.reason));
  att.x = 1.4; att.z = 0; vic.x = 1.5; vic.z = 0; // gap 0.1 m, shoulders down
  const g3 = PG.pinCountMayAdvance(att, vic, 2000);
  check('count advances when covered (shoulders down, gap 0.1 m)', g3.ok === true && g3.via === 'covered');
  const up = fakeFighter('VIPER'); up.state = 'idle'; LA.settleFighter(up, 1.5);
  att.x = 1.4;
  const g4 = PG.pinCountMayAdvance(att, up, 2000);
  check('count stalls when shoulders leave the mat', g4.ok === false && /shoulders/.test(g4.reason));
}
/* --- 2d. startPin wrapper (runtime install) --- */
{
  const att = fakeFighter('BANNON');
  const standing = fakeFighter('VIPER'); standing.state = 'idle'; LA.settleFighter(standing, 1.5);
  sandbox.window.__startPinCalls = 0;
  const before = PG.pinRefusals || 0;
  sandbox.window.startPin(att, standing); // wrapped version
  check('wrapper refuses standing-victim pin (orig not called)', sandbox.window.__startPinCalls === 0);
  check('wrapper counts the refusal', PG.pinRefusals === before + 1);
  const down = fakeFighter('VIPER'); down.state = 'down'; poseDown(down);
  sandbox.window.startPin(att, down);
  check('wrapper allows down-victim pin (orig called)', sandbox.window.__startPinCalls === 1);
  check('wrapper is idempotent (no double-wrap)', sandbox.window.startPin.__laneA === true);
}

/* --- 3. splice / output checks --- */
const outSrc = fs.readFileSync(OUT, 'utf8');
const twinSrc = fs.readFileSync(DIR + '/BANNON_v150.laneA.src.html', 'utf8');
check('output + twin byte-identical', outSrc === twinSrc);
const AUDIT_MARKERS = ['AUDIT A1 BELL','AUDIT A2 FALLS','AUDIT A5 INPUT','AUDIT A6 AI','AUDIT A12 FINISHER','AUDIT A13 FEEDBACK','AUDIT A18 TAUNT','AUDIT R2 PREBAKE','AUDIT R3 TRON','AUDIT R4 BBODY','AUDIT R5 DIRECTOR','AUDIT R6 CLIPS','AUDIT R7 LAZY'];
for (const m of AUDIT_MARKERS) {
  const marker = '<!-- BANNON AUDIT \u00b7 ' + m + ' -->';
  check('audit marker exactly once: ' + m, outSrc.split(marker).length - 1 === 1);
}
for (const m of ['LANEA BELL SETTLE', 'LANEA PIN GUARD']) {
  const marker = '<!-- BANNON LANEA \u00b7 ' + m + ' -->';
  check('laneA marker exactly once: ' + m, outSrc.split(marker).length - 1 === 1);
}
check('LANEA-1 stall edit present', outSrc.includes("pinCountMayAdvance(attacker, victim, _pnow)"));
check('LANEA-1 stall edit present exactly once', outSrc.split('pinCountMayAdvance(attacker, victim, _pnow)').length - 1 === 1);
check('bell settle listener present', outSrc.includes("addEventListener('bannon:bell'"));
check('output larger than audit-combined input', outSrc.length > fs.readFileSync(DIR + '/BANNON_v150.auditfix-combined.html', 'utf8').length);

/* --- 4. every <script> block in the spliced engine parses ---
   Bar: NO NEW bad blocks vs the pre-splice combined engine. One block
   (BANNON_ENVIRONMENTS) already fails node --check in the base — the
   naive regex extraction truncates it, it is not a splice defect — so
   the check compares bad-block content keys, not a raw zero count. */
function badBlockKeys(src) {
  const tmp = fs.mkdtempSync(path.join(os.tmpdir(), 'lanea-check-'));
  const re = /<script[^>]*>([\s\S]*?)<\/script>/g;
  let m, i = 0; const bad = new Map();
  while ((m = re.exec(src)) !== null) {
    if (!m[1].trim()) continue;
    const f = path.join(tmp, 'block' + i + '.js');
    fs.writeFileSync(f, m[1]);
    try { execFileSync('node', ['--check', f], { stdio: 'pipe' }); }
    catch (e) { bad.set(m[1].slice(0, 200), i); }
    i++;
  }
  fs.rmSync(tmp, { recursive: true, force: true });
  return { count: i, bad };
}
{
  const outBlocks = badBlockKeys(outSrc);
  const baseBlocks = badBlockKeys(engineSrc);
  const newBad = [...outBlocks.bad.keys()].filter(k => !baseBlocks.bad.has(k));
  check('no NEW unparseable <script> blocks vs base engine', newBad.length === 0,
    outBlocks.count + ' blocks in output, ' + outBlocks.bad.size + ' bad (base: ' +
    baseBlocks.count + ' blocks, ' + baseBlocks.bad.size + ' bad); new bad: ' + newBad.length);
  check('spliced engine keeps every base block parseable-or-previously-bad',
    outBlocks.bad.size <= baseBlocks.bad.size,
    'output bad ' + outBlocks.bad.size + ' vs base bad ' + baseBlocks.bad.size);
}

console.log('\nLANEA TESTS: ' + passes + ' passed, ' + failures + ' failed');
process.exit(failures ? 1 : 0);
