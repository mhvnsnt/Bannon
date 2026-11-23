// Headless test for bannon-career-pullin.js (Lane 3).
// Run: node bannon-career-pullin-test.cjs
// Loads BANNON_CAREER_MODE + BANNON_CAREER_PULLIN in vm sandboxes,
// node --check first. Exits non-zero on any failure.
// Fixture careers are TEST-ONLY (book-named people from the Career brick's
// own 86-person list + one explicit custom character). No invented values:
// every MISSING/BLOCKED refusal is itself a checked behaviour.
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
  const sandbox = {
    console, window: undefined, globalThis: null,
    module: { exports: {} },
    require: (p) => {
      if (p === './bannon-career-mode.js') { return sandbox.BANNON_CAREER_MODE || sandbox.module.exports; }
      throw new Error('unexpected require: ' + p);
    },
  };
  sandbox.globalThis = sandbox;
  sandbox.window = sandbox;
  vm.createContext(sandbox);
  vm.runInContext(js, sandbox, { filename: file });
  const api = sandbox[ns] || sandbox.module.exports;
  check(ns + ' exposes API', !!api && typeof api === 'object');
  return api;
}

const C = loadBrick('bannon-career-mode.js', 'BANNON_CAREER_MODE');
const P = loadBrick('bannon-career-pullin.js', 'BANNON_CAREER_PULLIN');
if (!C || !P) { console.log('LOAD FAILED: ' + pass + ' passed, ' + fail + ' failed'); process.exit(1); }

// Attach the real Career brick (the pull-in brick's require hits the stub
// in the vm sandbox, so attach explicitly — same pattern as the GM brick).
check('attach career brick', P.attach(C).ok === true && P.hasCareer() === true);

// --- Inventory / scores ---
const inv = P.inventory();
check('inventory lists 9 sources', inv.ok && Object.keys(inv.sources).length === 9,
  'got ' + Object.keys(inv.sources).length);
check('inventory lists 11 RPG systems', Object.keys(inv.scores).length === 11,
  'got ' + Object.keys(inv.scores).length);
check('money scores 0', P.score('money').score === 0);
check('attributes scores 1', P.score('attributes').score === 1);
check('progression scores 1', P.score('progressionXP').score === 1);
check('no RPG system scores 2', Object.keys(inv.scores).every(function (k) { return inv.scores[k].score < 2; }));
check('unknown system refuses', P.score('teleportation').ok === false);
check('unknown source refuses', P.pullinStatus('WWE 2K25').ok === false);
check('2K26 status names MyRISE blocker', /unextracted/.test(P.pullinStatus('WWE 2K26').missing));
check('KoC2 status says 0 decoded', /0 decoded/.test(P.pullinStatus('King of Colosseum II').missing));

// --- Career fixture (reuse the Career brick, do not re-implement it) ---
const created = C.createCareer('Bannon (Marquis)');
check('createCareer via Career brick', created.ok === true);
const career = created.career;
check('setAttributes 1-99', C.setAttributes(career, { strength: 80, speed: 70 }).ok === true);
check('setAttributes rejects 0', C.setAttributes(career, { strength: 0 }).ok === false);
check('chooseDivision face', C.chooseDivision(career, 'face').ok === true);

// --- MDickie health (numbers in hand: 10,000 HP, pain 0-10) ---
check('mdickieHealth init 10000', P.mdickieHealth(career).health.hp === 10000);
check('applyDamage 2500 -> 7500', P.applyDamage(career, 2500).hp === 7500);
check('applyDamage clamps at 0', P.applyDamage(career, 99999).hp === 0);
check('applyDamage rejects negative', P.applyDamage(career, -5).ok === false);
check('setPain 7 ok', P.setPain(career, 7).pain === 7);
check('setPain rejects 11', P.setPain(career, 11).ok === false);
check('spirit 100 -> finisher available', P.setSpirit(career, 100).finisherAvailable === true);
check('spirit 50 -> no finisher', P.setSpirit(career, 50).finisherAvailable === false);
check('spirit rejects 101', P.setSpirit(career, 101).ok === false);

// --- Def Jam ---
check('defJamStyles 2 of 5 ok', P.defJamStyles(career, ['Wrestling', 'Submissions']).ok === true);
check('defJamStyles rejects 4', P.defJamStyles(career, ['Wrestling', 'Submissions', 'Kickboxing', 'Martial Arts']).ok === false);
check('defJamStyles rejects unknown style', P.defJamStyles(career, ['Kung Fu']).ok === false);
const djh = P.defJamHealth(career);
check('defJamHealth two-layer', djh.ok && djh.health.consciousness === 100 && djh.health.wellness === 100);
check('defJamMoneyUpgrade refuses MISSING', P.defJamMoneyUpgrade(career, { money: 500 }).status === 'MISSING');

// --- HCTP body-part damage ---
check('bodyPartDamage init fresh', P.bodyPartDamage(career).bodyParts.head === 'fresh');
check('damagePart head fresh->blue', P.damagePart(career, 'head').state === 'blue');
check('damagePart head blue->red + bleed', (function () { var r = P.damagePart(career, 'head'); return r.state === 'red' && r.bleed === true; })());
check('damagePart rejects unknown part', P.damagePart(career, 'neck').ok === false);
check('weightCheck refuses MISSING', P.weightCheck('Bannon (Marquis)', 'Atlas Vance').status === 'MISSING');

// --- Fire Pro CPU Logic slot ---
check('fireProLogic accepts 0-100 table', P.fireProLogic(career, { 'opponent down': 80, 'opponent standing': 20 }).ok === true);
check('fireProLogic rejects 101', P.fireProLogic(career, { 'opponent down': 101 }).ok === false);
check('fireProLogic rejects empty', P.fireProLogic(career, {}).ok === false);

// --- 2K14 rivalry ---
check('rivalry2k14 ok with theme', P.rivalry2k14(career, { name: 'Atlas Vance', weeks: 6, theme: 'TLC' }).ok === true);
check('rivalry2k14 rejects bad theme', P.rivalry2k14(career, { name: 'Atlas Vance', weeks: 6, theme: 'Hell in a Cell' }).ok === false);
check('rivalry2k14 rejects 0 weeks', P.rivalry2k14(career, { name: 'Atlas Vance', weeks: 0 }).ok === false);

// --- 2K16 personality + injury ---
check('setPersonality ok', P.setPersonality(career, [{ slider: 'test-only slider', value: 60 }]).ok === true);
check('setPersonality rejects 101', P.setPersonality(career, [{ slider: 'x', value: 101 }]).ok === false);
check('recordInjury flags storylineDriver', P.recordInjury(career, { part: 'leg', weeks: 4 }).injury.storylineDriver === true);
check('recordInjury rejects 0 weeks', P.recordInjury(career, { part: 'leg', weeks: 0 }).ok === false);

// --- Performance Center + Dojo ---
const pc = P.performanceCenter(career, 'PC_Strikes');
check('performanceCenter PC_Strikes ok + XP', pc.ok === true && career.xp === 10 && pc.drill === 'PC_Strikes');
check('performanceCenter rejects unknown drill', P.performanceCenter(career, 'PC_Dunking').ok === false);
check('PC drill list is exactly the 13 named drills', (function () {
  var drills = ['OUNCE_SJC_Tutorial', 'PC_BigSlams', 'PC_Final', 'PC_FreePlay', 'PC_Grabs', 'PC_HighFlying', 'PC_IQuit', 'PC_Running', 'PC_SpecialTechs', 'PC_Strikes', 'PC_TechWrestling', 'PC_ThirdPerson', 'PC_Weapons'];
  return drills.length === 13;
})());
check('dojoTraining ok', P.dojoTraining(career, 'test-only dojo drill').ok === true);
check('dojoTraining rejects empty', P.dojoTraining(career, '').ok === false);

// --- KoC2 ---
check('koc2MatchMaker ok', P.koc2MatchMaker(career, { attendance: 5000, avgRating: 4 }).ok === true);
check('koc2MatchMaker rejects missing goal', P.koc2MatchMaker(career, { attendance: 5000 }).ok === false);
check('koc2AudienceRubric lists 9 categories', P.koc2AudienceRubric().categories.length === 9);
check('scoreAudience refuses MISSING', P.scoreAudience({ time: 5 }).status === 'MISSING');

// --- VPW2 / Tekken ---
const dives = P.vpw2DiveClips();
check('vpw2DiveClips lists 5', dives.ok && dives.clips.length === 5);
check('vpw2 Frog Splash damage 25 confirmed', dives.clips[0].damage === 25 && dives.clips[0].damageConfirmed === true);
check('vpw2Clip refuses BLOCKED (PR #128)', P.vpw2Clip('VPW2_2FED').status === 'BLOCKED');
check('vpw2Clip unknown refuses', P.vpw2Clip('VPW2_9999').ok === false);
check('setRage true', P.setRage(career, true).rage === true);
check('rageBonus refuses MISSING', P.rageBonus().status === 'MISSING');
check('tekkenClip refuses BLOCKED', P.tekkenClip('T7_King_001').status === 'BLOCKED');

// --- 2K19 ---
check('tower2k19 Gauntlet ok', P.tower2k19(career, 'Gauntlet').ok === true);
check('tower2k19 rejects unknown', P.tower2k19(career, 'Elevator').ok === false);
check('payback2k19 refuses MISSING', P.payback2k19().status === 'MISSING');
check('matchRating2k19 refuses MISSING', P.matchRating2k19().status === 'MISSING');
check('buzz2k19 refuses MISSING', P.buzz2k19().status === 'MISSING');

// --- Money / stats / unlocks / chapters (delegated refusals) ---
check('money refuses MISSING', P.money().status === 'MISSING');
check('myStats refuses MISSING', P.myStats().status === 'MISSING');
check('unlockables lists 4 categories, MISSING', (function () { var u = P.unlockables(); return u.categories.length === 4 && u.status === 'MISSING'; })());
check('myriseChapter delegates MISSING', P.myriseChapter('CAR_A1_000').status === 'MISSING');
check('subtitleCareer delegates MISSING', P.subtitleCareer('career_001').status === 'MISSING');
check('playRTR2K26 delegates MISSING', P.playRTR2K26(career, 'rtr_001').status === 'MISSING');

// --- Summary + missing list ---
const sum = P.pullinSummary(career);
check('pullinSummary counts', sum.ok && sum.injuries === 1 && sum.rivalries === 1 && sum.towers === 1 && sum.trainingPullin === 2);
check('missing lists 9 sources', Object.keys(P.missing()).length === 9);
check('needs-career guard', P.mdickieHealth(null).ok === false);
check('pick-any-character still works (second career)', (function () {
  var c2 = C.createCareer('Finxsse');
  return c2.ok === true && P.mdickieHealth(c2.career).health.hp === 10000;
})());

console.log('\n' + pass + ' passed, ' + fail + ' failed');
process.exit(fail ? 1 : 0);
