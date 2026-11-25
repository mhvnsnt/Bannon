// Headless tests for the four Def Jam / indie wiring bricks.
// Run: node test_bricks.cjs
// Loads each brick in a vm sandbox (window stub), node --check first.
// Exits non-zero on any failure.
'use strict';
const fs = require('fs');
const path = require('path');
const vm = require('vm');
const { execFileSync } = require('child_process');

let pass = 0, fail = 0;
function check(name, cond, extra) {
  if (cond) { pass++; console.log('  PASS ' + name); }
  else { fail++; console.log('  FAIL ' + name + (extra ? ' — ' + extra : '')); }
}
function loadBrick(file, ns) {
  const js = fs.readFileSync(path.join(__dirname, file), 'utf8');
  const tmp = path.join(__dirname, '.tmp-' + ns + '.js');
  fs.writeFileSync(tmp, js);
  try { execFileSync('node', ['--check', tmp], { stdio: 'pipe' }); }
  catch (e) { check(ns + ' node --check', false, e.stderr ? e.stderr.toString().slice(0, 300) : String(e)); return null; }
  finally { fs.unlinkSync(tmp); }
  check(ns + ' node --check', true);
  const sandbox = { console, window: undefined, globalThis: null, module: { exports: {} } };
  sandbox.globalThis = sandbox;
  sandbox.window = sandbox;
  vm.createContext(sandbox);
  vm.runInContext(js, sandbox, { filename: file });
  const api = sandbox[ns] || sandbox.module.exports;
  check(ns + ' exposes API', !!api && typeof api === 'object');
  return api;
}

const F = loadBrick('BANNON_DEFJAM_FACECLUB.js', 'BANNON_DEFJAM_FACECLUB');
const B = loadBrick('BANNON_DEFJAM_BRAWL.js', 'BANNON_DEFJAM_BRAWL');
const W = loadBrick('BANNON_WRESTLING_EMPIRE_RESOLVER.js', 'BANNON_WRESTLING_EMPIRE_RESOLVER');
const D = loadBrick('BANNON_INDIE_DEATHMATCH.js', 'BANNON_INDIE_DEATHMATCH');

// --- Face Club ---
if (F) {
  check('faceclub arena.json validates', F.validateArenaJson({ ring: { sides: 6, 'rope distance': 35, 'mat height': 10.5, 'rope heights': [24.1, 19.3, 14.5] } }).ok === true);
  check('faceclub arena.json rejects 4 sides', F.validateArenaJson({ ring: { sides: 4, 'rope distance': 35, 'mat height': 10.5, 'rope heights': [24.1, 19.3, 14.5] } }).ok === false);
  const cov = F.textureCoverage().coverage;
  check('faceclub coverage 6563/7719 = 85.0%', cov.texturedTris === 6563 && cov.totalTris === 7719 && cov.pct === 85.0);
  check('faceclub untextured-by-design sums to 1156', cov.untexturedByDesign === 1156 && cov.untexturedBreakdown.shadowFloor + cov.untexturedBreakdown.floorPlaneTint === 1156);
  check('faceclub ring is 1224 tris, hand-built', F.ringGeometry().glbs.faceclubRing.tris === 1224);
  check('faceclub ring side 4.041m / corner-corner 8.083m', F.arenaParams().dims.sideM === 4.041 && F.arenaParams().dims.cornerToCornerM === 8.083);
  check('faceclub wiring checklist flags build as BLOCKED', F.wiringChecklist().steps.some(s => s.status === 'BLOCKED'));
  check('faceclub stale 2-texture build flagged', F.ringGeometry().glbs.faceclubArenaStale.status === 'STALE_SUPERSEDED');
}

// --- Def Jam brawl ---
if (B) {
  check('brawl has 5 styles', B.styles().styles.length === 5 && B.styles().styles.indexOf('Submissions') !== -1);
  check('brawl style pick 1-3 ok, 4 rejected', B.validateStylePick(['Wrestling', 'Submissions']).ok === true && B.validateStylePick(['Kickboxing', 'Streetfighting', 'Martial Arts', 'Wrestling']).ok === false);
  const f = B.newFighter(100, 80);
  check('brawl two-layer health created', f.ok === true);
  const d = B.applyDamage(f.fighter, 30, 10);
  check('brawl damage: consciousness 50, wellness 90', d.ok === true && d.fighter.consciousness === 50 && d.fighter.wellness === 90);
  const r = B.recoverConsciousness(d.fighter, 100);
  check('brawl consciousness recovers but caps at wellness', r.ok === true && r.fighter.consciousness === 90);
  const m = B.newMeter(0.5);
  const m2 = B.addMomentum(m.meter, 2);
  check('brawl full meter = Blazin', m2.ok === true && m2.meter.blazin === true);
  check('brawl Blazin grab = signature finisher', B.blazinGrab(m2.meter).ok === true);
  check('brawl non-Blazin grab refused', B.blazinGrab(m.meter).ok === false);
  check('brawl Def Jam clip guard returns MISSING', B.defJamClip('x').ok === false && B.defJamClip('x').status === 'MISSING');
}

// --- Wrestling Empire resolver ---
if (W) {
  const w = W.newWrestler().wrestler;
  check('WE max HP is 10000', w.hp === 10000 && w.pain === 0);
  const d = W.applyDamage(w, 2500, 'leftArm');
  check('WE damage: hp 7500, pain 2.5, limb 2.5', d.ok === true && d.wrestler.hp === 7500 && d.wrestler.pain === 2.5 && d.wrestler.limbs.leftArm === 2.5);
  const a = W.addAdrenaline(d.wrestler, 1);
  check('WE full adrenaline = finisher ready, +10%, uncounterable', a.ok === true && a.wrestler.finisherReady === true && a.wrestler.damageBonus === 0.10 && a.wrestler.uncounterable === true);
  check('WE DQ only if ref sees it', W.dqWitness(true).dq === true && W.dqWitness(false).dq === false);
  check('WE ref bias friend fast / enemy slow', W.pinCountTicks('friend').countSpeed === 'fast' && W.pinCountTicks('enemy').countSpeed === 'slow');
  check('WE grapple grammar is 12 moves', W.grappleGrammar().movesPerGrapple === 12 && W.grappleMove('up', 'A').ok === true);
  check('WE grapple rejects bad direction', W.grappleMove('diagonal', 'A').ok === false);
  check('WE clip guard returns BLOCKED', W.wrestlingEmpireClip('x').ok === false && W.wrestlingEmpireClip('x').status === 'BLOCKED');
  check('WE WECCL rules listed (14)', W.wecclRules().rules.length === 14);
}

// --- Indie deathmatch ---
if (D) {
  check('indie escape system starts UNSET', D.getEscapeSystem().ok === false && D.getEscapeSystem().status === 'BLOCKED');
  check('indie escape pick timed-press ok, second pick refused', D.pickEscapeSystem('timed-press').ok === true && D.pickEscapeSystem('button-mash').ok === false);
  check('indie untie works once timed-press is picked', D.untieBriefcase().ok === true);
  D.resetEscapeSystem();
  check('indie untie blocked when escape UNSET', D.untieBriefcase().ok === false);
  check('indie ragdoll dial defaults to A', D.ragdollDial().dial.setting === 'A');
  check('indie ragdoll dial B needs owner decision', D.setRagdollDial('B').ok === false && D.setRagdollDial('B').status === 'BLOCKED');
  const wp = D.newWeapon({ durability: 100, breakThreshold: 0 });
  const hit = D.strikeWeapon(wp.weapon, 120);
  check('indie weapon breaks past threshold, spawns fragment', hit.ok === true && hit.weapon.broken === true && hit.weapon.fragments.length === 1);
  check('indie lift botch rate UNSET until tuned', D.liftOutcome({}).ok === false && D.liftOutcome({}).status === 'BLOCKED');
  check('indie lift 10% is in the 5-15% band', D.liftOutcome({ botchRate: 0.10 }).ok === true && D.liftOutcome({ botchRate: 0.10 }).inTargetBand === true);
  const ring = D.newRingSurface();
  const torn = D.tearRingLayer(D.tearRingLayer(ring.surface).surface);
  check('indie ring destruction mat->boards->wire netting', torn.ok === true && torn.surface.name === 'barbed-wire-netting');
  check('indie ring cannot tear past last layer', D.tearRingLayer(torn.surface).ok === false);
  check('indie per-side rope: side 0 barbed wire ok', D.setSideRope(0, 'barbed-wire').ok === true);
  check('indie per-side rope rejects side 6', D.setSideRope(6, 'barbed-wire').ok === false);
  const t = D.tangleInRopes(D.newTangle().tangle);
  check('indie rope tangle then free', t.ok === true && D.freeFromTangle(t.tangle).ok === true);
  const cm = D.crowdMomentum({ value: 0.5 }, 0.6);
  check('indie crowd momentum clamps at 1', cm.ok === true && cm.meter.value === 1);
  const lodged = D.lodgeObject({ lodged: [] }, 'wooden spike');
  check('indie lodged object persists, then removable', lodged.ok === true && D.removeLodgedObject(lodged.body, 'wooden spike').body.lodged.length === 0);
  const rules = D.buildMatchRules({ win: ['pin', 'submission'], entry: 'every-x-seconds', entrySeconds: 30, participants: 4 });
  check('indie CPW rule builder accepts pin+sub, timed entry, 4 participants', rules.ok === true && rules.rules.participants === 4);
  check('indie rule builder rejects unknown win condition', D.buildMatchRules({ win: ['knockout'] }).ok === false);
  check('indie paired move needs attacker+receiver clips', D.pairedMoveCheck({ attackerClip: 'a' }).ok === false && D.pairedMoveCheck({ attackerClip: 'a', receiverClip: 'b' }).ok === true);
  check('indie free deathmatch packs listed (6)', D.freeDeathmatchPacks().packs.length === 6);
  check('indie games: CPW not bought, Neckbreaker unreleased, UV dormant, UPW do-not-copy', D.games().games.casualProWrestling.ownedCopy === false && D.games().games.neckbreaker.status === 'UNRELEASED_NO_BUILD' && D.games().games.ultraProWrestling.status === 'UNRELEASED_DO_NOT_COPY');
}

console.log('\n' + pass + ' passed, ' + fail + ' failed.');
process.exit(fail ? 1 : 0);
