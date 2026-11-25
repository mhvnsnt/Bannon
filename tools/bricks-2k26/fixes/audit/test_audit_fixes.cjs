// BANNON AUDIT FIXES — headless test harness.
// Loads each _frag_*.js fragment's exported decision logic (pure, no DOM)
// and proves it with stubs; tests the runtime install of the key fragments
// with a stubbed window; then runs splice_audit_fixes.py and verifies the
// spliced engine (markers x1, expected strings present/absent).
// Run: node test_audit_fixes.cjs   (exit 0 = all pass)
'use strict';
const fs = require('fs');
const path = require('path');
const { execSync, spawnSync } = require('child_process');

const HERE = __dirname;
const LIVE = path.join(process.env.HOME, 'workspace/bannon-audit-live/BANNON_v150.live.html');
const OUT = path.join(HERE, 'BANNON_v150.auditfix.html');
const OUT_SRC = path.join(HERE, 'BANNON_v150.auditfix.src.html');

let pass = 0, fail = 0;
const failures = [];
function check(name, cond) {
  if (cond) { pass++; }
  else { fail++; failures.push(name); console.log('  FAIL: ' + name); }
}
function section(name) { console.log('\n== ' + name + ' =='); }
function freshRequire(file) {
  const p = path.join(HERE, file);
  delete require.cache[require.resolve(p)];
  return require(p);
}
function sleep(ms) { return new Promise(r => setTimeout(r, ms)); }

async function main() {
  // ------------------------------------------------------------------
  // 0. node --check on every fragment (syntax).
  // ------------------------------------------------------------------
  section('0. fragment syntax (node --check)');
  for (const f of fs.readdirSync(HERE).filter(x => x.startsWith('_frag_') && x.endsWith('.js'))) {
    try {
      execSync('node --check ' + JSON.stringify(path.join(HERE, f)), { stdio: 'pipe' });
      check(f + ' parses', true);
    } catch (e) { check(f + ' parses', false); }
  }

  // ------------------------------------------------------------------
  // 1. Pure decision logic (no window/document globals set yet).
  // ------------------------------------------------------------------
  section('1. A1 bell gate');
  {
    const A1 = freshRequire('_frag_AUDIT_A1_BELL.js');
    check('stuck: fight+NONE>10s unannounced -> true',
      A1.shouldAnnounceStuck('fight', 'NONE', 0, 10001, false) === true);
    check('stuck: exactly 10s -> false', A1.shouldAnnounceStuck('fight', 'NONE', 0, 10000, false) === false);
    check('stuck: already announced -> false', A1.shouldAnnounceStuck('fight', 'NONE', 0, 99999, true) === false);
    check('stuck: OFFICIAL -> false', A1.shouldAnnounceStuck('fight', 'OFFICIAL', 0, 99999, false) === false);
    check('stuck: menu -> false', A1.shouldAnnounceStuck('menu', 'NONE', 0, 99999, false) === false);
    check('reset: 1 stray tick does not reset', A1.shouldReset(A1.resetVisits(0, false)) === false);
    check('reset: 3 consecutive ticks reset', A1.shouldReset(A1.resetVisits(A1.resetVisits(A1.resetVisits(0, false), false), false)) === true);
    check('reset: a fight tick clears the count', A1.resetVisits(2, true) === 0);
    check('ceiling: 60s running still rings', A1.shouldRingDespiteRunning(60000, 60000) === true);
    check('ceiling: 59.9s running does not ring yet', A1.shouldRingDespiteRunning(59999, 60000) === false);
  }

  section('2. A2 fall finish');
  {
    const A2 = freshRequire('_frag_AUDIT_A2_FALLS.js');
    const dw = function () {};
    const base = { attacker: {}, victim: {}, kind: 'PIN', gameState: 'fight', matchActive: true, victimFallen: false, declareWinnerFn: dw };
    check('decide: live fall -> ok + 1.6s delay', A2.decideFall(base).ok === true && A2.decideFall(base).delayMs === 1600);
    check('decide: already fallen -> refuse', A2.decideFall({ ...base, victimFallen: true }).ok === false);
    check('decide: quit to menu -> refuse', A2.decideFall({ ...base, gameState: 'menu' }).ok === false);
    check('decide: match not active -> refuse', A2.decideFall({ ...base, matchActive: false }).ok === false);
    check('decide: no declareWinner -> refuse', A2.decideFall({ ...base, declareWinnerFn: null }).ok === false);
    check('decide: no fighters -> refuse', A2.decideFall({ ...base, attacker: null }).ok === false);
  }

  section('3. A5 player fighter lookup');
  {
    const A5 = freshRequire('_frag_AUDIT_A5_INPUT.js');
    const p1 = { name: 'P1', isPlayer: false }, p2 = { name: 'P2', isPlayer: true };
    check('P2 isPlayer -> returns P2', A5.playerFighter([p1, p2]) === p2);
    check('P1 isPlayer -> returns P1', A5.playerFighter([{ ...p1, isPlayer: true }, p2]) !== p2);
    check('AI-vs-AI -> null (never hijacks P1)', A5.playerFighter([p1, { name: 'P2b', isPlayer: false }]) === null);
    check('empty -> null', A5.playerFighter([]) === null);
    check('no fighters -> null', A5.playerFighter(null) === null);
  }

  section('4. A6 AI pin/sub decision');
  {
    const A6 = freshRequire('_frag_AUDIT_A6_AI.js');
    const base = { gameState: 'fight', meterActive: false, selfDown: false, oppDown: true, dist: 0.8, nowMs: 20000, lastAttemptMs: 0, oppHpPct: 40, oppStamPct: 80 };
    check('opp down + close + cooled -> PIN', A6.shouldAttempt(base) === 'PIN');
    check('opp healthy but gassed -> SUB', A6.shouldAttempt({ ...base, oppHpPct: 80, oppStamPct: 20 }) === 'SUB');
    check('meter active -> null', A6.shouldAttempt({ ...base, meterActive: true }) === null);
    check('not fight -> null', A6.shouldAttempt({ ...base, gameState: 'pause' }) === null);
    check('opp not down -> null', A6.shouldAttempt({ ...base, oppDown: false }) === null);
    check('too far -> null', A6.shouldAttempt({ ...base, dist: 1.2 }) === null);
    check('cooldown -> null', A6.shouldAttempt({ ...base, nowMs: 5000, lastAttemptMs: 1000 }) === null);
    check('self down -> null', A6.shouldAttempt({ ...base, selfDown: true }) === null);
  }

  section('5. A12 finisher label');
  {
    const A12 = freshRequire('_frag_AUDIT_A12_FINISHER.js');
    check('momentum 100 -> READY', A12.labelFor(100, 0).ready === true && A12.labelFor(100, 0).text === 'FINISHER READY');
    check('banked 1 -> READY', A12.labelFor(40, 1).ready === true);
    check('momentum 50, none banked -> HOLD MOD', A12.labelFor(50, 0).ready === false && /HOLD MOD/.test(A12.labelFor(50, 0).text));
    check('momentum 0 -> HOLD MOD', A12.labelFor(0, 0).ready === false);
  }

  section('6. A13 feedback classifiers');
  {
    const A13 = freshRequire('_frag_AUDIT_A13_FEEDBACK.js');
    check('reversal: mistimed (in window, in range, no lock) -> true',
      A13.reversalWasMistimed(false, { inWindow: true, inRange: true, lockedOut: false }) === true);
    check('reversal: orig succeeded -> false', A13.reversalWasMistimed(true, { inWindow: true, inRange: true, lockedOut: false }) === false);
    check('reversal: no attack incoming -> false', A13.reversalWasMistimed(false, null) === false);
    check('reversal: locked out -> false', A13.reversalWasMistimed(false, { inWindow: true, inRange: true, lockedOut: true }) === false);
    check('reversal: out of window -> false', A13.reversalWasMistimed(false, { inWindow: false, inRange: true, lockedOut: false }) === false);
    check('grab: too far', A13.grabReason({ dist: 2.0 }) === 'TOO FAR TO GRAB');
    check('grab: opp down', A13.grabReason({ oppDown: true, dist: 1.0 }) === 'OPPONENT IS DOWN');
    check('grab: wrong state', A13.grabReason({ wrongState: true }) === 'CANNOT GRAB NOW');
    check('grab: already grabbed', A13.grabReason({ oppGrabbed: true }) === 'OPPONENT IS ALREADY GRABBED');
    check('grab: invulnerable', A13.grabReason({ oppInvuln: true }) === 'OPPONENT IS INVULNERABLE');
    check('grab: blocking runner sprawl', A13.grabReason({ blockingRunnerSprawl: true }) === 'BLOCKED — RUNNER SPRAWLS');
  }

  section('7. A18 procedural taunt fallback');
  {
    const A18 = freshRequire('_frag_AUDIT_A18_TAUNT.js');
    check('fallback: pure taunt, no clip -> true', A18.shouldFallback(0.8, null, null) === true);
    check('fallback: real clip playing -> false', A18.shouldFallback(0.8, { clip: {} }, null) === false);
    check('fallback: already playing proc -> false', A18.shouldFallback(0.8, null, { t: 0 }) === false);
    check('fallback: not a taunt -> false', A18.shouldFallback(0, null, null) === false);
    check('proc clip: 3 keys, dur 0.8', A18.PROC_CLIP.keys.length === 3 && A18.PROC_CLIP.dur === 0.8);
    const mid = A18.PROC_CLIP.keys[1].pose;
    const joints = ['pelvis', 'chest', 'head', 'shL', 'haL', 'shR', 'haR', 'hipL', 'ftL', 'hipR', 'ftR'];
    check('proc clip: all 11 J11 joints posed', joints.every(j => Array.isArray(mid[j]) && mid[j].length === 3));
    check('proc clip: arms raised out (shL/shR opposite z)', mid.shL[2] < 0 && mid.shR[2] > 0);
    check('proc clip: returns to neutral', A18.PROC_CLIP.keys[2].pose.shL[2] === 0 && A18.PROC_CLIP.keys[2].pose.shR[2] === 0);
  }

  section('8. R2 pre-bake gate');
  {
    const R2 = freshRequire('_frag_AUDIT_R2_PREBAKE.js');
    check('bake: no world + ready -> true', R2.shouldBake(false, true) === true);
    check('bake: world exists -> false', R2.shouldBake(true, true) === false);
    check('bake: RAPIER not ready -> false', R2.shouldBake(false, false) === false);
  }

  section('9. R3 tron throttle');
  {
    const R3 = freshRequire('_frag_AUDIT_R3_TRON.js');
    check('draw: 100ms gap -> true', R3.shouldDraw(1000, 900) === true);
    check('draw: 50ms gap -> false', R3.shouldDraw(950, 900) === false);
    check('draw: exactly 100ms -> true', R3.shouldDraw(1000, 900) === true);
    check('draw: 0ms gap -> false', R3.shouldDraw(900, 900) === false);
  }

  section('10. R4 BBODY dirty check');
  {
    const R4 = freshRequire('_frag_AUDIT_R4_BBODY.js');
    const f = { state: 'idle', stateTime: 1.0, x: 0, z: 0, zone: 'RING', attackPhase: 0, grappleStage: 0, _tauntT: 0 };
    const h1 = R4.poseHash(f);
    check('hash: stable for unchanged pose', R4.poseHash(f) === h1);
    check('hash: x change -> different', R4.poseHash({ ...f, x: 0.5 }) !== h1);
    check('hash: stateTime within 0.5s bucket -> same', R4.poseHash({ ...f, stateTime: 1.4 }) === h1);
    check('hash: stateTime next bucket -> different', R4.poseHash({ ...f, stateTime: 1.6 }) !== h1);
    check('skip: unchanged hash -> true', R4.shouldSkip(f, h1) === true);
    check('skip: first sight (no prev) -> false', R4.shouldSkip(f, undefined) === false);
    check('skip: grabbed with grip points never skips', R4.shouldSkip({ ...f, state: 'grabbed', _gripPts: [1] }, h1) === false);
    check('skip: grip points present never skips', R4.shouldSkip({ ...f, _gripPts: [1] }, R4.poseHash({ ...f, _gripPts: [1] })) === false);
  }

  section('11. R5 DIRECTOR idle gate');
  {
    const R5 = freshRequire('_frag_AUDIT_R5_DIRECTOR.js');
    check('slots: all null -> false', R5.hasLiveSlots([null, null, null]) === false);
    check('slots: one live -> true', R5.hasLiveSlots([null, {}, null]) === true);
    check('slots: empty -> false', R5.hasLiveSlots([]) === false);
    check('run: pouring -> true', R5.shouldRunUpdate(true, [null]) === true);
    check('run: idle + no live slots -> false', R5.shouldRunUpdate(false, [null, null]) === false);
    check('run: idle + live slot -> true', R5.shouldRunUpdate(false, [null, {}]) === true);
  }

  section('12. R6 clip-worker stats');
  {
    const R6 = freshRequire('_frag_AUDIT_R6_CLIPS.js');
    check('classify: cache hit', R6.classify('anything', true) === 'cache');
    check('classify: _V2 derived', R6.classify('move_V2', false) === 'derived');
    check('classify: _ALT derived', R6.classify('move_ALT', false) === 'derived');
    check('classify: plain -> delegated', R6.classify('plain_move', false) === 'delegated');
    check('classify: cache beats variant suffix', R6.classify('move_V2', true) === 'cache');
  }

  section('13. R7 lazy-load gate');
  {
    const R7 = freshRequire('_frag_AUDIT_R7_LAZY.js');
    check('ensure: not loaded -> true', R7.ensureNeeded(false) === true);
    check('ensure: loaded -> false', R7.ensureNeeded(true) === false);
  }

  // ------------------------------------------------------------------
  // 2. Runtime installs with stubs (window present now).
  // ------------------------------------------------------------------
  section('14. runtime: A5 __playerFighter');
  {
    global.window = global;
    global.fighters = [{ name: 'P1', isPlayer: false }, { name: 'P2', isPlayer: true }];
    freshRequire('_frag_AUDIT_A5_INPUT.js');
    check('__playerFighter returns P2', global.__playerFighter() === global.fighters[1]);
    global.fighters = [{ name: 'P1', isPlayer: false }, { name: 'P2b', isPlayer: false }];
    check('__playerFighter null in AI-vs-AI', global.__playerFighter() === null);
    delete global.fighters;
  }

  section('15. runtime: A2 __bannonFallFinish');
  {
    let dwCalls = [];
    global.declareWinner = function (w, l) { dwCalls.push([w, l]); };
    global.gameState = 'fight';
    global.window.BANNON_PHASE = { officialMatch: function () { return true; } };
    freshRequire('_frag_AUDIT_A2_FALLS.js');
    const att = { name: 'ATT' }, vic = { name: 'VIC', hp: 0 };
    check('fallFinish: schedules (returns true)', global.__bannonFallFinish(att, vic, 'PIN') === true);
    check('fallFinish: _fallen set immediately', vic._fallen === true);
    check('fallFinish: _koTriggered cleared', vic._koTriggered === false);
    check('fallFinish: 1 pending', global.__bannonFallPending() === 1);
    await sleep(1750);
    check('fallFinish: declareWinner called once after 1.6s', dwCalls.length === 1 && dwCalls[0][0] === att && dwCalls[0][1] === vic);
    // Second fall on the same victim is refused (already fallen).
    check('fallFinish: second fall refused', global.__bannonFallFinish(att, vic, 'PIN') === false);
    // Cancel path.
    const vic2 = { name: 'VIC2', hp: 0 };
    global.__bannonFallFinish(att, vic2, 'SUBMISSION');
    global.__bannonFallCancel();
    await sleep(1750);
    check('fallFinish: cancel prevents declareWinner', dwCalls.length === 1);
    // Menu guard.
    global.gameState = 'menu';
    const vic3 = { name: 'VIC3', hp: 0 };
    check('fallFinish: menu refuses', global.__bannonFallFinish(att, vic3, 'PIN') === false);
    delete global.declareWinner; delete global.gameState; delete global.window.BANNON_PHASE;
  }

  section('16. runtime: R4 __bbodySkipUpdate');
  {
    global.window = global;
    freshRequire('_frag_AUDIT_R4_BBODY.js');
    const f = { state: 'idle', stateTime: 1.0, x: 0, z: 0, zone: 'RING', attackPhase: 0, grappleStage: 0, _tauntT: 0 };
    check('skipUpdate: first call -> false', global.__bbodySkipUpdate(f) === false);
    check('skipUpdate: unchanged -> true', global.__bbodySkipUpdate(f) === true);
    check('skipUpdate: still true on 3rd call', global.__bbodySkipUpdate(f) === true);
    f.x = 0.25;
    check('skipUpdate: moved -> false', global.__bbodySkipUpdate(f) === false);
    check('skipUpdate: unchanged again -> true', global.__bbodySkipUpdate(f) === true);
    f._gripPts = [1];
    check('skipUpdate: grip points -> false', global.__bbodySkipUpdate(f) === false);
  }

  section('17. runtime: R3 tron throttle');
  {
    let draws = 0;
    let fakeNow = 1000;
    global.performance = { now: function () { return fakeNow; } };
    global.window.BANNON_TRON = { draw: function () { draws++; } };
    freshRequire('_frag_AUDIT_R3_TRON.js');
    global.window.BANNON_TRON.draw(0);
    global.window.BANNON_TRON.draw(0);
    global.window.BANNON_TRON.draw(0);
    check('tron: 3 rapid draws -> 1 real draw', draws === 1);
    fakeNow += 150;
    global.window.BANNON_TRON.draw(0);
    check('tron: after 150ms -> 2nd real draw', draws === 2);
    fakeNow += 50;
    global.window.BANNON_TRON.draw(0);
    check('tron: 50ms later -> still 2', draws === 2);
    delete global.performance; delete global.window.BANNON_TRON;
  }

  section('18. runtime: R5 DIRECTOR idle gate');
  {
    let runs = 0;
    global.window.DIRECTOR = { pouring: false, slots: [null, null], update: function () { runs++; } };
    freshRequire('_frag_AUDIT_R5_DIRECTOR.js');
    global.window.DIRECTOR.update(0.016);
    check('director: idle + no live slots -> orig not run', runs === 0);
    global.window.DIRECTOR.slots[1] = {};
    global.window.DIRECTOR.update(0.016);
    check('director: live slot -> orig runs', runs === 1);
    global.window.DIRECTOR.slots = [null, null];
    global.window.DIRECTOR.pouring = true;
    global.window.DIRECTOR.update(0.016);
    check('director: pouring -> orig runs', runs === 2);
    delete global.window.DIRECTOR;
  }

  section('19. runtime: R6 clip stats');
  {
    global.window.STUDIO = { clips: { cached_move: { dur: 1 } } };
    global.window.loadClipFor = function (name) { return Promise.resolve(name); };
    freshRequire('_frag_AUDIT_R6_CLIPS.js');
    global.window.loadClipFor('cached_move');
    global.window.loadClipFor('strike_V2');
    global.window.loadClipFor('plain_move');
    const st = global.window.BANNON_AUDIT_CLIPS.stats();
    check('clips: cache counted', st.cache === 1);
    check('clips: derived counted', st.derived === 1);
    check('clips: delegated counted', st.delegated === 1);
    check('clips: main-thread-parse rate is delegated/total', st.mainThreadParsePct === 33);
    delete global.window.STUDIO; delete global.window.loadClipFor; delete global.window.BANNON_AUDIT_CLIPS;
  }

  section('20. runtime: R7 lazy triggers');
  {
    let ensured = { core: 0, avail: 0, sources: 0, variants: 0 };
    global.window.__ensureCoreClips = function () { ensured.core++; };
    global.window.__ensureClipAvail = function () { ensured.avail++; };
    global.window.__ensureMovesetSources = function () { ensured.sources++; };
    global.window.__ensureVariantManifest = function () { ensured.variants++; };
    global.window.loadClipFor = function (n) { return n; };
    global.window.BANNON_ROSTER_MOVESETS = { slot: function () { return 'slot'; }, pick: function () { return 'pick'; } };
    global.window.BANNON_MOVE_VARIANTS = { of: function () { return []; }, label: function () { return 'x'; }, count: function () { return 0; } };
    freshRequire('_frag_AUDIT_R7_LAZY.js');
    global.window.loadClipFor('x');
    check('lazy: clip load triggers core ensure', ensured.core === 1);
    check('lazy: clip load triggers avail ensure', ensured.avail === 1);
    global.window.BANNON_ROSTER_MOVESETS.slot('a', 'b');
    check('lazy: roster slot triggers sources ensure', ensured.sources === 1);
    global.window.BANNON_MOVE_VARIANTS.of('base');
    check('lazy: variant lookup triggers manifest ensure', ensured.variants === 1);
    delete global.window.__ensureCoreClips; delete global.window.__ensureClipAvail;
    delete global.window.__ensureMovesetSources; delete global.window.__ensureVariantManifest;
    delete global.window.loadClipFor; delete global.window.BANNON_ROSTER_MOVESETS;
    delete global.window.BANNON_MOVE_VARIANTS;
  }

  section('21. runtime: A18 taunt fallback drives the pose');
  {
    let poses = [];
    global.window.studioApplyClipPose = function (f, clip, k, w) { poses.push({ clip: clip, k: k, w: w }); };
    global.window.performTaunt = function (dir) { const p = global.fighters[0]; p._tauntT = 0.8; return true; };
    function Fighter() {}
    Fighter.prototype.updateProcedural = function (dt) { return true; };
    global.Fighter = Fighter;
    const p = { _tauntT: 0, _tauntPlay: null, J: {} };
    global.fighters = [p];
    global.window.__playerFighter = function () { return p; };
    const A18api = freshRequire('_frag_AUDIT_A18_TAUNT.js');
    global.window.performTaunt('up');
    await sleep(160);
    check('taunt: fallback starts when no clip plays', !!p._auditTauntPlay);
    for (let i = 0; i < 60; i++) Fighter.prototype.updateProcedural.call(p, 0.016);
    check('taunt: pose driven through studioApplyClipPose', poses.length > 0);
    check('taunt: pose used the procedural clip (not a 2K26 clip)', poses.every(x => x.clip === A18api.PROC_CLIP));
    check('taunt: fallback clears after its duration', p._auditTauntPlay === null);
    // A real clip playing must NOT start the fallback.
    const p2 = { _tauntT: 0, _tauntPlay: { clip: {} }, J: {} };
    global.fighters = [p2];
    global.window.__playerFighter = function () { return p2; };
    global.window.performTaunt('up');
    await sleep(160);
    check('taunt: real clip playing -> no fallback', !p2._auditTauntPlay);
    delete global.Fighter; delete global.fighters;
    delete global.window.studioApplyClipPose; delete global.window.performTaunt;
    delete global.window.__playerFighter;
  }

  section('22. runtime: A6 AI pin attempt');
  {
    let pins = 0;
    global.gameState = 'fight';
    global.startPin = function () { pins++; };
    global.document = { getElementById: function () { return null; } };
    function Fighter2() {}
    Fighter2.prototype.updateAI = function (dt) { return 'orig'; };
    global.Fighter = Fighter2;
    const me = new Fighter2();
    me.isPlayer = false; me.state = 'idle'; me.x = 0; me.z = 0; me.hp = 100; me.maxHp = 100; me.stamina = 80;
    const opp = { state: 'down', x: 0.5, z: 0, hp: 40, maxHp: 100, stamina: 80 };
    global.fighters = [me, opp];
    freshRequire('_frag_AUDIT_A6_AI.js');
    me.updateAI(0.016);
    check('AI: pin attempted when opp down + close', pins === 1);
    me.updateAI(0.016);
    check('AI: cooldown blocks the immediate retry', pins === 1);
    delete global.gameState; delete global.startPin; delete global.document;
    delete global.Fighter; delete global.fighters;
  }

  section('23. runtime: A13 feedback wraps');
  {
    let announced = [];
    global.announce = function (t, s) { announced.push(t); };
    global.window.__tryReversal = function (def) { return false; };
    const me = { isPlayer: true, state: 'idle', x: 0, z: 0, stateTime: 0 };
    const opp = { state: 'attack', attackPhase: 0.2, stateTime: 0.2, x: 1.0, z: 0 };
    me.opponent = function () { return opp; };
    global.fighters = [me, opp];
    global.window.__playerFighter = function () { return me; };
    function Fighter3() {}
    Fighter3.prototype.startGrab = function (o) { return false; };
    global.Fighter = Fighter3;
    freshRequire('_frag_AUDIT_A13_FEEDBACK.js');
    global.window.__tryReversal({});
    check('feedback: mistimed reversal announces', announced.indexOf('REVERSAL MISTIMED') >= 0);
    const me2 = new Fighter3();
    me2.isPlayer = true; me2.state = 'idle'; me2.x = 0; me2.z = 0;
    const oppDown = { state: 'down', x: 0.5, z: 0 };
    me2.startGrab(oppDown);
    check('feedback: failed grab on downed opp announces', announced.indexOf('OPPONENT IS DOWN') >= 0);
    const oppFar = { state: 'idle', x: 5, z: 0 };
    me2.startGrab(oppFar);
    check('feedback: failed grab too far announces', announced.indexOf('TOO FAR TO GRAB') >= 0);
    delete global.announce; delete global.window.__tryReversal;
    delete global.Fighter; delete global.fighters; delete global.window.__playerFighter;
  }

  // ------------------------------------------------------------------
  // 3. Splice run + output verification.
  // ------------------------------------------------------------------
  section('24. splice run');
  {
    const r = spawnSync('python3', [path.join(HERE, 'splice_audit_fixes.py')], { encoding: 'utf-8' });
    console.log(r.stdout);
    if (r.status !== 0) console.log(r.stderr);
    check('splice exits 0', r.status === 0);
    check('splice reports all checks passed', /ALL AUDIT SPLICE CHECKS PASSED/.test(r.stdout || ''));
    check('splice output exists', fs.existsSync(OUT));
    check('splice twin exists', fs.existsSync(OUT_SRC));
    const out = fs.readFileSync(OUT, 'utf-8');
    const outSrc = fs.readFileSync(OUT_SRC, 'utf-8');
    check('twin matches output', out === outSrc);
    check('output larger than base', out.length > fs.readFileSync(LIVE, 'utf-8').length);
    const markers = ['AUDIT A1 BELL', 'AUDIT A2 FALLS', 'AUDIT A5 INPUT', 'AUDIT A6 AI',
      'AUDIT A12 FINISHER', 'AUDIT A13 FEEDBACK', 'AUDIT A18 TAUNT', 'AUDIT R2 PREBAKE',
      'AUDIT R3 TRON', 'AUDIT R4 BBODY', 'AUDIT R5 DIRECTOR', 'AUDIT R6 CLIPS', 'AUDIT R7 LAZY'];
    for (const m of markers) {
      check('marker exactly once: ' + m, out.split('<!-- BANNON AUDIT · ' + m + ' -->').length - 1 === 1);
    }
    const mustHave = [
      '__bannonFallFinish', '__playerFighter', '__ensureCoreClips', '__ensureMovesetSources',
      '__ensureVariantManifest', '__ensureClipAvail', 'resetSeen', '_SPRING_ZERO', '_SPRING_HL_MAP',
      '__bbodySkipUpdate', '__auditBell', 'FINISHER — HOLD MOD', 'TIME IT — TAP ZONE WHEN THE NEEDLE IS IN THE GREEN',
      'TAG MATCHES ARE NOT IN THE GAME YET', '_softDotTex', 'setOldCrowdVisible(true)',
      'BANNON v160', '__auditCamPos', 'ST._lastCensus', '__ERRLOG_LAST'
    ];
    for (const s of mustHave) check('output contains: ' + s, out.indexOf(s) >= 0);
    const mustNotHave = [
      'function startEntrance(fighter)', 'function updateEntrance(fighter)',
      'BANNON_ITEMS (salvaged from rescue branch)', "vb.textContent='BANNON v77'", "vb.textContent = 'BANNON v78'",
      "vb.textContent='BANNON v118'", 'TAP ZONE BUTTON RAPIDLY TO ESCAPE',
      'live:false },\n    { id:\'LADDER\'', "class=\"hub-tile soon\""
    ];
    for (const s of mustNotHave) check('output lacks: ' + s.slice(0, 40), out.indexOf(s) < 0);
    check('C15: exactly one BANNON_ITEMS definition left',
      (out.match(/window\.BANNON_ITEMS = \(function\(\)\{/g) || []).length === 1);
    check('A6: LADDER live:true', /id:'LADDER'[^}]*live:true/.test(out));
    check('A6: CASKET live:true', /id:'CASKET'[^}]*live:true/.test(out));
    check('A6: INFERNO live:true', /id:'INFERNO'[^}]*live:true/.test(out));
    check('A6: TAG still live:false', /id:'TAG'[^}]*live:false/.test(out));
    check('A5: no bare fighters[0] player input left (pre-fragment engine)',
      (out.split('<!-- BANNON AUDIT ·')[0].match(/const p = fighters\[0\];/g) || []).length === 0);
  }

  // ------------------------------------------------------------------
  // Summary.
  // ------------------------------------------------------------------
  console.log('\n========================================');
  console.log('AUDIT FIX TESTS: ' + pass + ' passed, ' + fail + ' failed');
  if (failures.length) console.log('failures:\n  - ' + failures.join('\n  - '));
  console.log('========================================');
  delete global.window;
  process.exit(fail ? 1 : 0);
}

main().catch(function (e) {
  console.error('HARNESS ERROR: ' + (e && e.stack || e));
  process.exit(1);
});
