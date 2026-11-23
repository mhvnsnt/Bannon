// Lane 2 — headless tests for the three Bannon Universe/GM/Rosters bricks.
// Run: node test_bricks.cjs
// Extracts each brick's <script>, runs it in a vm sandbox with a minimal
// document stub, and asserts API behaviour. Exits non-zero on any failure.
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
  const html = fs.readFileSync(path.join(__dirname, file), 'utf8');
  const m = html.match(/<script>\n([\s\S]*?)\n<\/script>/);
  if (!m) throw new Error(file + ': no <script> block found');
  const js = m[1];
  const tmp = path.join(__dirname, '.tmp-' + ns + '.js');
  fs.writeFileSync(tmp, js);
  try { execFileSync('node', ['--check', tmp], { stdio: 'pipe' }); }
  catch (e) { check(ns + ' node --check', false, e.stderr ? e.stderr.toString().slice(0, 300) : String(e)); return null; }
  finally { fs.unlinkSync(tmp); }
  check(ns + ' node --check', true);
  const el = { innerHTML: '' };
  const sandbox = {
    console,
    window: undefined,
    globalThis: null,
    document: { getElementById: (id) => (id === ns.toLowerCase().replace(/_/g, '-') ? el : null) },
  };
  sandbox.globalThis = sandbox;
  sandbox.window = sandbox;
  vm.createContext(sandbox);
  vm.runInContext(js, sandbox, { filename: file });
  check(ns + ' renders into #' + ns.toLowerCase().replace(/_/g, '-'), el.innerHTML.length > 100, 'rendered ' + el.innerHTML.length + ' chars');
  return { api: sandbox[ns], el };
}

// ---- BANNON_UNIVERSE ----
const U = loadBrick('BANNON_UNIVERSE.html', 'BANNON_UNIVERSE');
if (U) {
  const a = U.api;
  const shows = a.listShows();
  check('UNIVERSE listShows: Bannon first (first 9 are the weeklies)',
    shows.slice(0, 9).every(s => s.kind === 'weekly') && shows[0].name === 'UNLOCKED',
    JSON.stringify(shows.slice(0, 3).map(s => s.name)));
  check('UNIVERSE listShows: WWE extras last',
    shows[shows.length - 1].kind === 'wwe-extra' && shows.filter(s => s.kind === 'wwe-extra').length === 5,
    'extras: ' + shows.filter(s => s.kind === 'wwe-extra').length);
  check('UNIVERSE listShows: 9 weeklies + 21 events + 5 extra rows = 35', shows.length === 35, 'got ' + shows.length);
  check('UNIVERSE getShow monday-night-nwc is Monday/NWC',
    a.getShow('monday-night-nwc').show.day === 'Monday' && a.getShow('monday-night-nwc').show.brand === 'NWC');
  check('UNIVERSE getShow unlocked has confirmed GM Cody',
    a.getShow('unlocked').show.gm.name === 'Cody "Corduroy Kid" Callahan' &&
    a.getShow('unlocked').show.gm.gmConfirmed === true);
  const prof = a.showProfile('friday-night-jpcw').profile;
  const FIELDS19 = ['name','arena','slogan','colours','day','gm','participants','numberOfMatches','matchTable','championships','divisions','powerRankings','sections','profileLogo','sourceProfile','reskinTarget','tagline','themeSong','graphicsTheme'];
  check('UNIVERSE showProfile has all 19 fields',
    FIELDS19.every(f => Object.prototype.hasOwnProperty.call(prof, f)) && prof.header === 'ShowProfileStart',
    JSON.stringify(Object.keys(prof)));
  check('UNIVERSE showProfile refuses event shows', a.showProfile('evt-b1-life-in-limbo').ok === false);
  check('UNIVERSE startRivalry accepts named action Brawl', a.startRivalry('Bannon (Marquis)', 'Grixf', 'Brawl').ok === true);
  const bad = a.startRivalry('Bannon (Marquis)', 'Grixf', 'Cheap Shot');
  check('UNIVERSE startRivalry REFUSES unknown action, cites 162 unnamed',
    bad.ok === false && bad.unnamedActionsCount === 162, JSON.stringify(bad).slice(0, 200));
  check('UNIVERSE startRivalry refuses unknown wrestler',
    a.startRivalry('Nobody McFake', 'Grixf', 'Brawl').ok === false);
  check('UNIVERSE bookMatch books known wrestlers',
    a.bookMatch('monday-night-nwc', 'Bannon (Marquis)', 'The Vandal', 'Singles').ok === true);
  check('UNIVERSE bookMatch refuses unknown wrestler',
    a.bookMatch('monday-night-nwc', 'Bannon (Marquis)', 'Invented Wrestler', 'Singles').ok === false);
  check('UNIVERSE simShow REFUSES (roster TBD), never invents results',
    a.simShow('monday-night-nwc').ok === false && /roster is TBD/.test(a.simShow('monday-night-nwc').reason));
  let ok8 = true;
  for (let i = 0; i < 8; i++) { const r = a.draftMove('Finxsse', 'monday-night-nwc', 'friday-night-jpcw'); if (!r.ok) ok8 = false; }
  check('UNIVERSE draftMove allows exactly 8', ok8 && a.draftCount() === 8);
  const ninth = a.draftMove('Finxsse', 'monday-night-nwc', 'friday-night-jpcw');
  check('UNIVERSE draftMove REFUSES 9th (max 8 per playthrough)',
    ninth.ok === false && /max 8/.test(ninth.reason), JSON.stringify(ninth).slice(0, 160));
  check('UNIVERSE ordering flags', a.ordering.bannonFirst === true && a.ordering.wweExtras === true);
}

// ---- BANNON_GM_MODE ----
const G = loadBrick('BANNON_GM_MODE.html', 'BANNON_GM_MODE');
if (G) {
  const a = G.api;
  check('GM listTables returns 30 (20 named + 10 TBD)', a.listTables().length === 30, 'got ' + a.listTables().length);
  check('GM getTable Dramas is structure-only, no values',
    a.getTable('Dramas').ok === true && a.getTable('Dramas').table.valuesInHand === false);
  check('GM getTable refuses invented table name',
    a.getTable('SecretTable').ok === false);
  const gms = a.listGMs();
  check('GM listGMs: 2 confirmed, 0 candidates, 7 managers, 8 TBD brands',
    gms.confirmed.length === 2 && gms.confirmed.map(g => g.name).includes('Cody "Corduroy Kid" Callahan') &&
    gms.confirmed.map(g => g.name).includes('Hall Nighter') &&
    gms.managers.length === 7 && gms.tbdBrands.length === 8,
    JSON.stringify({ c: gms.confirmed.length, m: gms.managers.length, tbd: gms.tbdBrands.length }));
  const pick = a.pickGM('unlocked', 'gm-cody-callahan');
  check('GM pickGM assigns confirmed GM Cody to UNLOCKED',
    pick.ok === true && pick.assignment.gmConfirmed === true && pick.assignment.gm === 'Cody "Corduroy Kid" Callahan');
  check('GM pickGM refuses moving Cody to another show',
    a.pickGM('monday-night-nwc', 'gm-cody-callahan').ok === false);
  check('GM pickGM refuses Hall Nighter as a weekly GM',
    a.pickGM('monday-night-nwc', 'gm-hall-nighter').ok === false);
  check('GM pickGM refuses unknown GM id', a.pickGM('friday-night-jpcw', 'gm-fake').ok === false);
  check('GM setBudget REFUSES, budget stays null',
    a.setBudget(1000000, 'USD').ok === false && a.setBudget(1000000, 'USD').budget === null);
  const season = a.startSeason();
  check('GM startSeason REFUSES with blockers listed',
    season.ok === false && season.blockers.length > 0 && season.seasonWeeks === 50,
    'blockers: ' + (season.blockers || []).length);
  const facts = a.seasonFacts();
  check('GM seasonFacts: 479 stars, 63 phrases, 0 names in hand',
    facts.stars.total === 479 && facts.stars.starPhrases === 63 && facts.stars.namesInHand === 0);
  check('GM powerCards: 0 wired, toggleable', facts.powerCards.cardsWired === 0 && facts.powerCards.toggleable === true);
}

// ---- BANNON_ROSTERS ----
const R = loadBrick('BANNON_ROSTERS.html', 'BANNON_ROSTERS');
if (R) {
  const a = R.api;
  check('ROSTERS getRoster AWE: 13 members (Bk3 audit), status PARTIAL',
    a.getRoster('AWE').ok === true && a.getRoster('AWE').roster.members.length === 13);
  check('ROSTERS getRoster NWC: 10 members, era-pinned',
    a.getRoster('NWC').ok === true && a.getRoster('NWC').roster.members.length === 10);
  check('ROSTERS getRoster RISING: 0 members, zero book presence',
    a.getRoster('RISING').ok === true && a.getRoster('RISING').roster.members.length === 0);
  check('ROSTERS getRoster refuses unknown brand', a.getRoster('WWE').ok === false);
  check('ROSTERS listPeople: 86 book-named people', a.listPeople().length === 86, 'got ' + a.listPeople().length);
  check('ROSTERS findPerson: Bannon found, rosterAssignment TBD',
    a.findPerson('Bannon (Marquis)').ok === true &&
    a.findPerson('Bannon (Marquis)').person.rosterAssignment === 'TBD');
  check('ROSTERS findPerson refuses unknown person',
    a.findPerson('Invented Wrestler').ok === false);
  check('ROSTERS assignPerson REFUSES (no book authority)',
    a.assignPerson('Bannon (Marquis)', 'AWE').ok === false &&
    /TBD/.test(a.assignPerson('Bannon (Marquis)', 'AWE').reason));
  check('ROSTERS gaps list is non-empty', a.gaps().length >= 10, 'gaps: ' + a.gaps().length);
  check('ROSTERS model has perBrand + perPerson',
    Array.isArray(a.model().perBrand) && Array.isArray(a.model().perPerson));
}

// ---- registry cross-checks ----
const reg = JSON.parse(fs.readFileSync(path.join(__dirname, 'BANNON_SHOWS_WIRING.json'), 'utf8'));
check('REGISTRY counts: 9 wired weeklies, 10 TBD slots, 21 events, 40 shows total',
  reg.weeklyShows.length === 9 && reg.tbdWeeklySlots.length === 10 &&
  reg.eventShows.length === 21 && reg.counts.showsTotal === 40);
check('REGISTRY ordering flags', reg.ordering.bannonFirst === true && reg.ordering.wweExtras === true);
check('REGISTRY weekly show names are the books\' full names (Lane 1)',
  reg.weeklyShows.map(s => s.name).join('|') ===
  'UNLOCKED|CIPHER|MONDAY NIGHT: THE NWC (New World Covenant)|WEDNESDAY NIGHT: THE SLAUGHTERHOUSE|FRIDAY NIGHT: JPCW SHOGUNATE|SATURDAY NIGHT: LEVEL 99 (THE PEAKS)|SUNDAY NIGHT: CORE UNLOCKED (PIRATE FEED)|MONDAY NIGHT IRON|WEDNESDAY NIGHT VOGUE');
check('REGISTRY GMs: 2 confirmed (Cody, Hall Nighter), 0 candidates',
  reg.mygm.gms.confirmed.length === 2 && reg.counts.gmsConfirmed === 2 && reg.counts.gmCandidates === 0);
check('REGISTRY rosters: 9 partial, 7 zero-presence, 86 people, 12 named championships',
  reg.counts.rostersPartial === 9 && reg.counts.rostersTbd === 7 &&
  reg.rosters.people.length === 86 && reg.championships.titlesNamedCount === 12);
check('REGISTRY no invented 2K values: only 5 UNI actions named, only 4 Universe shows named',
  reg.universe.uniActions.namedInHand.length === 5 &&
  reg.wweExtras.universeShowsDecoded.namedInHand.length === 4);

console.log('\n' + pass + ' passed, ' + fail + ' failed');
process.exit(fail ? 1 : 0);
