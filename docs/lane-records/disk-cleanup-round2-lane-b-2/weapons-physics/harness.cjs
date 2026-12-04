// Harness for src/modules/ladder_finishers.js — loads the REAL module in a
// stubbed engine (node:vm) and tests the gate, both executions, the
// signature path, and all three hooks. Run: node verify/harness.cjs
// Exits 0 only if every test passes.
const fs = require('fs');
const path = require('path');
const vm = require('vm');

const MOD_SRC = fs.readFileSync(
  path.join(__dirname, '..', 'payload', 'src', 'modules', 'ladder_finishers.js'), 'utf8');

let PASS = 0, FAIL = 0;
const results = [];
function t(name, cond, extra) {
  if (cond) { PASS++; results.push('PASS  ' + name); }
  else { FAIL++; results.push('FAIL  ' + name + (extra ? ' — ' + extra : '')); }
}
function approx(a, b, eps) { return Math.abs(a - b) <= (eps || 0.001); }

// ---------- stubbed engine ----------
function makeContext() {
  const calls = { applyDamage: [], announce: [], startDive: [], knockdown: [], playerAttack: [] };
  const sandbox = {
    console,
    DMG_SCALE: 8.0,
    difficulty: 1,
    camShake: 0,
    chromAb: 0,
    keys: {},
    heldBtns: {},
    fighters: [],
    CHAR_FINISHERS: {
      DRAKE_VANE: { sig: 'RK-OUT', fin: 'RKO' },
      TEST_FLYER: { sig: 'FLYING ELBOW', fin: 'SWANTON BOMB 1' },
      BOULDER: { sig: 'PEOPLE\'S ELBOW', fin: 'ROCK BOTTOM' },
    },
    FINISHER_MOVES: {},
    DIVE_TYPES: {
      CROSSBODY: { label: 'CROSS BODY', dur: 0.72, spin: 0, pow: 92, arc: 0.7 },
      SPLASH: { label: 'FROG SPLASH', dur: 0.78, spin: 6.0, pow: 104, arc: 0.85 },
      SWANTON: { label: 'SWANTON BOMB', dur: 0.84, spin: 8.4, pow: 108, arc: 0.95 },
      MOONSAULT: { label: 'MOONSAULT', dur: 0.82, spin: -7.5, pow: 110, arc: 0.95 },
    },
    BANNON_PROPS: { standHeight: (p) => (p.type === 'ladder' && p.state === 'leaned') ? 1.4 : 2.4 },
    clamp: (v, lo, hi) => Math.max(lo, Math.min(hi, v)),
    announce: (text, sub, opts) => { calls.announce.push({ text, sub, opts }); },
    fname: (f) => (f.opts && f.opts.name) || f.specName || '',
    flashScreen: () => {},
    triggerHitStop: () => {},
    spawnDust: () => {},
    applyDamage: (opp, dmg, attacker, move, forceDown) => {
      calls.applyDamage.push({ opp, dmg, attacker, move, forceDown });
      opp.hp = Math.max(0, (opp.hp || 100) - dmg);
    },
    pickEquipped: () => null,
    playerAttack: function (kind) { calls.playerAttack.push(kind); return 'ORIGINAL'; },
  };
  sandbox.window = sandbox;

  // Fighter test double: the module wraps prototype diveImpact/diveCrash/exitAerial.
  function Fighter(specName, archetype) {
    this.specName = specName;
    this.opts = { name: specName, archetype: archetype || 'brawler' };
    this.x = 0; this.z = 0; this.dir = 1;
    this.hp = 100; this.maxHp = 100;
    this.state = 'idle'; this.stateTime = 0;
    this.airLift = 0; this._onProp = null; this._onTop = false;
    this._finBank = 0; this.momentum = 0;
    this.ragdoll = false; this.grappling = false;
    this.diveType = null;
  }
  Fighter.prototype.isDown = function () { return !!(this.ragdoll || this.state === 'down' || this.state === 'pinnedDown'); };
  Fighter.prototype.opponent = function () {
    const fs = sandbox.fighters;
    return (this === fs[0]) ? fs[1] : fs[0];
  };
  Fighter.prototype.startDive = function (type, sb) {
    calls.startDive.push({ type, sb, who: this.specName });
    this.state = 'dive'; this.stateTime = 0; this.diveType = type;
  };
  Fighter.prototype.diveImpact = function (opp) {
    // Mimics the real diveImpact's observable contract: dive damage, land, idle.
    const d = sandbox.DIVE_TYPES[this.diveType] || sandbox.DIVE_TYPES.CROSSBODY;
    sandbox.applyDamage(opp, d.pow * (0.6 + sandbox.difficulty * 0.05) * sandbox.DMG_SCALE / 2.0,
      this, { power: d.pow, follow: 'KNOCKDOWN', height: 'HIGH', traj: 'DIVING' }, true);
    this.airLift = 0; this.state = 'idle'; this.stateTime = 0; this.diveType = null;
  };
  Fighter.prototype.diveCrash = function () {
    this.airLift = 0; this.state = 'idle'; this.diveType = null;
  };
  Fighter.prototype.exitAerial = function () {
    this.state = 'idle'; this.airLift = 0; this.diveType = null;
  };
  Fighter.prototype.triggerKnockdown = function (dir, mag) {
    calls.knockdown.push({ who: this.specName, dir, mag });
    this.ragdoll = true; this.state = 'falling';
  };
  sandbox.Fighter = Fighter;
  sandbox.__calls = calls;
  return sandbox;
}

function loadModule(sandbox) {
  vm.createContext(sandbox);
  vm.runInContext(MOD_SRC, sandbox, { filename: 'ladder_finishers.js' });
  return sandbox.BANNON_LADDER_FINISHERS;
}

function ladderProp(state) {
  return { type: 'ladder', x: 0, z: 0, state: state || 'upright', obj: null, onFire: false };
}

function onTop(fighter, prop) {
  fighter._onProp = prop; fighter._onTop = true;
  fighter.x = prop.x; fighter.z = prop.z; fighter.airLift = 2.4; fighter.state = 'climb';
}
function onRungs(fighter, prop) {
  fighter._onProp = prop; fighter._onTop = false;
  fighter.x = prop.x; fighter.z = prop.z; fighter.airLift = 1.5; fighter.state = 'climb';
}

// ---------- main context ----------
const sb = makeContext();
const LF = loadModule(sb);
const F = sb.Fighter;
t('module loads and exposes API', !!LF && typeof LF.tryLadderFinisher === 'function'
  && typeof LF.canLadderFinisher === 'function' && LF.SOURCE_GAME === 'WWE 2K25');
t('playerAttack wrapped once', sb.window.playerAttack.__ladderFinishers === true);
t('diveImpact wrapped once', F.prototype.diveImpact.__ladderFinishers === true);

function freshPair() {
  const a = new F('Drake Vane', 'technician');
  const b = new F('Test Flyer', 'highFlyer');
  sb.fighters = [a, b];
  return { a, b };
}

// ---- gate tests ----
{
  const { a, b } = freshPair();
  a._finBank = 1;
  t('gate: NOT_ON_LADDER on the ground', LF.canLadderFinisher(a).reason === 'NOT_ON_LADDER');
}
{
  const { a, b } = freshPair();
  const p = ladderProp(); onRungs(a, p); a._finBank = 1;
  t('gate: NOT_ON_TOP on the rungs', LF.canLadderFinisher(a).reason === 'NOT_ON_TOP');
}
{
  const { a, b } = freshPair();
  const p = ladderProp('leaned'); onTop(a, p); a._finBank = 1;
  t('gate: LADDER_LEANED', LF.canLadderFinisher(a).reason === 'LADDER_LEANED');
}
{
  const { a, b } = freshPair();
  const p = ladderProp(); onTop(a, p); a._finBank = 0; a.momentum = 0;
  t('gate: NO_FINISHER without bank or momentum', LF.canLadderFinisher(a).reason === 'NO_FINISHER');
}
{
  const { a, b } = freshPair();
  const p = ladderProp(); onTop(a, p); a._finBank = 1; onTop(b, p);
  const g = LF.canLadderFinisher(a);
  t('gate: ON_LADDER when opp shares the ladder', g.ok && g.variant === 'ON_LADDER' && g.opp === b);
}
{
  const { a, b } = freshPair();
  const p = ladderProp(); onTop(a, p); a._finBank = 1;
  b.state = 'down'; b.x = 1.5; b.z = 0;
  const g = LF.canLadderFinisher(a);
  t('gate: DIVE when opp prone in range', g.ok && g.variant === 'DIVE' && g.opp === b);
}
{
  const { a, b } = freshPair();
  const p = ladderProp(); onTop(a, p); a._finBank = 1;
  b.state = 'down'; b.x = 5; b.z = 0;
  t('gate: TARGET_OUT_OF_RANGE when opp prone 5m away',
    LF.canLadderFinisher(a).reason === 'TARGET_OUT_OF_RANGE');
}
{
  const { a, b } = freshPair();
  const p = ladderProp(); onTop(a, p); a._finBank = 1;
  b.x = 1; b.z = 0; // standing, not on ladder
  t('gate: NO_TARGET when opp standing off-ladder', LF.canLadderFinisher(a).reason === 'NO_TARGET');
}
{
  const { a, b } = freshPair();
  const p = ladderProp(); onTop(a, p); a._finBank = 1; a.ragdoll = true;
  t('gate: ATTACKER_BUSY when ragdolled', LF.canLadderFinisher(a).reason === 'ATTACKER_BUSY');
}
{
  const { a, b } = freshPair();
  const p = ladderProp(); onTop(a, p); a.momentum = 60;
  b.state = 'down'; b.x = 1; b.z = 0;
  t('gate: signature OK at 60 momentum', LF.canLadderFinisher(a, { signature: true }).ok === true);
  a.momentum = 40;
  t('gate: NO_SIGNATURE at 40 momentum',
    LF.canLadderFinisher(a, { signature: true }).reason === 'NO_SIGNATURE');
}
{
  const { a, b } = freshPair();
  const p = ladderProp(); onTop(a, p); a.momentum = 100; // full momentum, no bank
  b.state = 'down'; b.x = 1; b.z = 0;
  t('gate: full momentum counts as a finisher', LF.canLadderFinisher(a).ok === true);
}

// ---- execution: variant A ----
{
  const { a, b } = freshPair();
  const p = ladderProp(); onTop(a, p); onTop(b, p);
  a._finBank = 1; a.momentum = 30;
  sb.__calls.applyDamage.length = 0; sb.__calls.announce.length = 0; sb.__calls.knockdown.length = 0;
  const ok = LF.tryLadderFinisher(a);
  t('exec A: returns true', ok === true);
  t('exec A: bank spent (1->0)', a._finBank === 0);
  t('exec A: momentum zeroed', a.momentum === 0);
  t('exec A: opp knocked OFF the ladder', b._onProp === null && b._onTop === false);
  t('exec A: opp triggerKnockdown called', sb.__calls.knockdown.length === 1
    && sb.__calls.knockdown[0].who === 'Test Flyer');
  t('exec A: finisher damage 325 (100-power + 1.25 height)',
    sb.__calls.applyDamage.length === 1 && approx(sb.__calls.applyDamage[0].dmg, 325)
    && sb.__calls.applyDamage[0].move.power === 100 && sb.__calls.applyDamage[0].forceDown === true);
  t('exec A: attacker stays on top', a._onTop === true && a._onProp === p);
  t('exec A: announces RKO for Drake Vane',
    sb.__calls.announce.length === 1 && sb.__calls.announce[0].text === 'RKO'
    && sb.__calls.announce[0].opts.kind === 'finisher');
}

// ---- execution: variant B (dive) ----
{
  const { a, b } = freshPair();
  // Attacker is the high-flyer this time: swap roles so the dive type resolves from Swanton.
  const flyer = b, victim = a;
  const p = ladderProp(); onTop(flyer, p);
  flyer._finBank = 1;
  victim.state = 'down'; victim.x = 1.2; victim.z = 0; victim.hp = 100;
  sb.__calls.applyDamage.length = 0; sb.__calls.startDive.length = 0; sb.__calls.announce.length = 0;
  const ok = LF.tryLadderFinisher(flyer);
  t('exec B: returns true', ok === true);
  t('exec B: bank spent', flyer._finBank === 0);
  t('exec B: startDive called with SWANTON (from Swanton Bomb finisher)',
    sb.__calls.startDive.length === 1 && sb.__calls.startDive[0].type === 'SWANTON');
  t('exec B: attacker leaves the ladder', flyer._onProp === null && flyer._onTop === false);
  t('exec B: flag set pre-impact', !!flyer._ladderFinisher && flyer._ladderFinisher.type === 'SWANTON');
  // Land the dive: stub diveImpact (damage) + wrapper top-up.
  flyer.diveImpact(victim);
  t('exec B: impact applies dive damage + finisher top-up (2 applyDamage calls)',
    sb.__calls.applyDamage.length === 2);
  const diveDmg = 108 * 0.65 * 4; // 280.8
  const topup = diveDmg * 0.5;    // 140.4
  t('exec B: dive damage 280.8', approx(sb.__calls.applyDamage[0].dmg, diveDmg, 0.01));
  t('exec B: top-up 140.4 (+50%)', approx(sb.__calls.applyDamage[1].dmg, topup, 0.01)
    && sb.__calls.applyDamage[1].move.power === 100);
  t('exec B: flag consumed at impact', flyer._ladderFinisher === null);
  // A later normal dive must NOT inherit the premium.
  sb.__calls.applyDamage.length = 0;
  flyer.state = 'dive'; flyer.diveType = 'SPLASH';
  flyer.diveImpact(victim);
  t('exec B: next normal dive has no top-up (1 call)', sb.__calls.applyDamage.length === 1);
}

// ---- missed dive clears the flag ----
{
  const { a, b } = freshPair();
  const p = ladderProp(); onTop(a, p); a._finBank = 1;
  b.state = 'down'; b.x = 1; b.z = 0;
  LF.tryLadderFinisher(a);
  t('miss: flag set after trigger', !!a._ladderFinisher);
  a.diveCrash();
  t('miss: diveCrash clears the flag', a._ladderFinisher === null);
  t('miss: finisher still spent (bank 0)', a._finBank === 0);
}

// ---- signature execution ----
{
  const { a, b } = freshPair();
  const p = ladderProp(); onTop(a, p); a.momentum = 60; a._finBank = 0;
  b.state = 'down'; b.x = 1; b.z = 0;
  sb.__calls.announce.length = 0;
  const ok = LF.tryLadderFinisher(a, { signature: true });
  t('sig: executes', ok === true);
  t('sig: momentum 60->10', a.momentum === 10);
  t('sig: banks a finisher (0->1)', a._finBank === 1);
  t('sig: announces as signature', sb.__calls.announce.length === 1
    && sb.__calls.announce[0].opts.kind === 'signature');
}

// ---- playerAttack hook ----
{
  const { a, b } = freshPair();
  const p = ladderProp(); onTop(a, p); a._finBank = 1; onTop(b, p);
  sb.heldBtns.mod = true;
  sb.__calls.playerAttack.length = 0;
  const r = sb.window.playerAttack('special');
  t('hook: MOD+special on ladder top runs ladder finisher, original NOT called',
    sb.__calls.playerAttack.length === 0 && a._finBank === 0);
}
{
  const { a, b } = freshPair();
  a._finBank = 1; // on the ground
  sb.heldBtns.mod = true;
  sb.__calls.playerAttack.length = 0;
  const r = sb.window.playerAttack('special');
  t('hook: MOD+special on the ground delegates to original',
    sb.__calls.playerAttack.length === 1 && r === 'ORIGINAL');
}
{
  const { a, b } = freshPair();
  const p = ladderProp(); onTop(a, p); a._finBank = 1; onTop(b, p);
  sb.heldBtns.mod = false; sb.keys.shift = false;
  sb.__calls.playerAttack.length = 0;
  sb.window.playerAttack('special');
  t('hook: special WITHOUT mod delegates (no ladder finisher)',
    sb.__calls.playerAttack.length === 1 && a._finBank === 1);
}
{
  const { a, b } = freshPair();
  const p = ladderProp(); onTop(a, p); a.momentum = 60;
  b.state = 'down'; b.x = 1; b.z = 0;
  sb.heldBtns.mod = true;
  sb.__calls.playerAttack.length = 0;
  sb.window.playerAttack('jab');
  t('hook: MOD+jab on ladder top runs ladder signature',
    sb.__calls.playerAttack.length === 0 && a.momentum === 10 && a._finBank === 1);
}

// ---- double-install guard ----
{
  const before = sb.window.playerAttack;
  vm.runInContext(MOD_SRC, sb, { filename: 'ladder_finishers.js' });
  t('install: second load does not re-wrap playerAttack', sb.window.playerAttack === before);
}

// ---- bare-context safety (no Fighter, no playerAttack) ----
{
  const bare = { console, window: null };
  bare.window = bare;
  vm.createContext(bare);
  let threw = null;
  try { vm.runInContext(MOD_SRC, bare, { filename: 'ladder_finishers.js' }); }
  catch (e) { threw = e; }
  t('safety: loads without throwing in a bare context', threw === null
    && !!bare.BANNON_LADDER_FINISHERS && typeof bare.BANNON_LADDER_FINISHERS.tryLadderFinisher === 'function');
}

// ---- name resolution ----
{
  const { a, b } = freshPair();
  t('names: Drake Vane -> RKO', LF.ladderFinisherName(a) === 'RKO');
  const rock = new F('Boulder', 'powerhouse');
  t('names: Boulder -> ROCK BOTTOM', LF.ladderFinisherName(rock) === 'ROCK BOTTOM');
  const flyer = new F('Test Flyer', 'highFlyer');
  t('names: dive type SWANTON for Swanton finisher', LF.diveTypeForFinisher(flyer, false) === 'SWANTON');
  const plain = new F('Nobody', 'brawler');
  t('names: default dive SPLASH, default finisher LADDER SLAM',
    LF.diveTypeForFinisher(plain, false) === 'SPLASH' && LF.ladderFinisherName(plain) === 'LADDER SLAM');
  LF.assign('NOBODY', 'POWERBOMB');
  t('names: assign() override works', LF.ladderFinisherName(plain) === 'POWERBOMB');
}

console.log(results.join('\n'));
console.log(`\n${PASS} passed, ${FAIL} failed`);
process.exit(FAIL ? 1 : 0);
