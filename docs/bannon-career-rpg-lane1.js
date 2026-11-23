
// Bannon Career Mode RPG — Lane 1 draft brick (2026-11-22 owner order).
// Workspace only. Not merged, not appended, not live. Namespace
// BANNON_CAREER_RPG. Builds on BANNON_CAREER_MODE (bannon-career-mode.js):
// that brick proved pick-any-character creation + a basic weekly tick.
// This brick adds the RPG layer: XP/levels + skill points, skills/perks,
// relationships/rivalries, pivotal-choice forks + winner/loser branching,
// weekly calendar on the 9 verified weekly shows + 21 book events (PPVs,
// undated), Performance Center training (13 drills listed, contents
// MISSING), injuries, money/fame, unlocks.
// REFUSE CONTRACT: anything not in hand returns {ok:false,
// status:'MISSING'|'BLOCKED', reason:...} — values are never invented.
// Bannon-defined numbers are labelled Bannon-defined, NOT 2K26 values.
// No 2K26 XP, money, injury, perk or chapter values are in hand.
// Base counts (task base 2026-11-22): 223 fought matches, 104 playable.
// NOTE: bannon-story-mode-all-matches.md counts ~107 class-A; the 104 vs
// ~107 gap is flagged, not resolved here.

var DATA = {
  people: ["Bannon (Marquis)", "Atlas Vance", "Chief Red Cloud", "Lion of Punjab", "Lady Rhiannon", "Agent Canuck", "Celtic Fury", "Rey Fuego", "El Toro de Oro", "Edwin J. Kennedy", "Stan \"Honey\" Combs", "Cain Elias", "Heath", "Astrid", "Captain Unity", "Shaolin Shadow", "Finn Mac", "Ghost of Lahore", "Cody Callahan", "Zenith", "Cold Frost", "Grixf", "Machine Tiger", "Chainmail", "Finance Demon", "Cassian Thorne", "Stick-Up (Jackboy/Andre)", "Mr. Zero Point", "Great White North", "Yorkshire Grit", "Akon", "Sombra Negra", "Raja", "Finxsse", "Kenji Saito", "Kray-Z", "Ronye", "Krusha P", "Warden Jack Slade", "Shinobi (Jaleel)", "Jager", "Masato Iida (The Shogun)", "Triple X", "Hall Nighter", "Vato", "Razor", "Vain Abel Elias", "Commander John Ford", "The Vandal", "El Jefe", "Maime", "President Ronald Slump", "General Vance", "The Boulder", "Agent Smith", "Judas Messiah", "Tightrope", "Tyneshia Hall (Karma, Queen)", "Hikaru Arashi (The Storm)", "Kiko Tanaka", "Ryuji Tatsu", "The Silver Blade", "Shackle III", "Shackle IV (Tank)", "Toxin", "Big Cash", "The Great Oni", "Aaron Reiner", "Spike (Bash Brother)", "Hammer (Bash Brother)", "Jean (The Velveteen Nightmare)", "Pablo (The Minotaur / The Golden Bull)", "Gorgon", "Drake Vane", "Slump Jr.", "Iron Tusk", "Captain Silas", "Big Dawg Titus", "Magdalena (Kali)", "\"Hardcore\" Harry", "The Saint", "The Surrealist", "The Radiant Child", "The Starry Knight", "The Tycoon", "The Guardian / Solari"],
  shows: [{"id": "unlocked", "shortName": "UNLOCKED", "day": "Wednesday (premiere; one later line says Friday \u2014 flagged, Bk4(1):759, unresolved)", "brand": "BANNON", "gm": "Cody \"Corduroy Kid\" Callahan", "era": "Book 4"}, {"id": "cipher", "shortName": "CIPHER", "day": "Friday", "brand": "JPCW", "gm": null, "era": "Book 4"}, {"id": "monday-night-nwc", "shortName": "MONDAY NIGHT NWC", "day": "Monday", "brand": "NWC", "gm": null, "era": "Book 5 Act I (Ch.10) + Pt 2"}, {"id": "wednesday-night-slaughterhouse", "shortName": "WEDNESDAY NIGHT SLAUGHTERHOUSE", "day": "Wednesday", "brand": "STICKUP", "gm": null, "era": "Book 5 Act I (Ch.10)"}, {"id": "friday-night-jpcw", "shortName": "FRIDAY NIGHT JPCW", "day": "Friday", "brand": "JPCW", "gm": null, "era": "Book 5 Act I (Ch.10)"}, {"id": "saturday-night-level-99", "shortName": "SATURDAY NIGHT LEVEL 99", "day": "Saturday", "brand": "SHINOBI", "gm": null, "era": "Book 5 Act I (Ch.10)"}, {"id": "sunday-night-core-unlocked", "shortName": "SUNDAY NIGHT CORE UNLOCKED", "day": "Sunday", "brand": "BUC", "gm": null, "era": "Book 5 Act I (Ch.10-11)"}, {"id": "monday-night-iron", "shortName": "MONDAY NIGHT IRON", "day": "Monday", "brand": "IRONDOJO", "gm": null, "era": "Book 5 post-Crash (Ch.45, Bk5(1) only)"}, {"id": "wednesday-night-vogue", "shortName": "WEDNESDAY NIGHT VOGUE", "day": "Wednesday", "brand": "HOLLYWOOD", "gm": null, "era": "Book 5 post-Crash (Ch.46, Bk5(1) only)"}],
  events: [{"id": "evt-b1-life-in-limbo", "name": "Life in Limbo Match", "book": "Book 1"}, {"id": "evt-b1-purity-of-pain", "name": "I Quit Match \u2014 The Purity of Pain", "book": "Book 1"}, {"id": "evt-b1-awe-whc-triple-threat", "name": "Triple Threat \u2014 AWE World Heavyweight Championship", "book": "Book 1"}, {"id": "evt-b2-ascension", "name": "Ascension Tournament", "book": "Book 2"}, {"id": "evt-b2-crane-match", "name": "Crane match (1h45m)", "book": "Book 2"}, {"id": "evt-b2-tower-of-babel", "name": "Seven-stage Tower of Babel Tournament", "book": "Book 2"}, {"id": "evt-b2-tlc-scaffold", "name": "TLC Scaffold Match atop the Tower", "book": "Book 2"}, {"id": "evt-b3-corporate-six-man", "name": "Corporate Elite Six-Man match", "book": "Book 3"}, {"id": "evt-b3-isolation-tag", "name": "Tag Match of Isolation", "book": "Book 3"}, {"id": "evt-b3-archives-annihilation", "name": "Archives Annihilation Match", "book": "Book 3"}, {"id": "evt-b3-final-test-loyalty", "name": "Final Test of Loyalty \u2014 Loser-Leaves-JPCW-Forever", "book": "Book 3"}, {"id": "evt-b3-architect-vs-nihilist", "name": "Architect vs. Nihilist (inaugural main event)", "book": "Book 3"}, {"id": "evt-b4-labyrinth-gatekeepers", "name": "Labyrinth gatekeeper matches (7 layers, 7 rings)", "book": "Book 4"}, {"id": "evt-b4-war-games-turmoil", "name": "50-person War Games Tournament Turmoil", "book": "Book 4"}, {"id": "evt-b5-the-crash", "name": "THE CRASH \u2014 winner-take-all War Games for the Admin Keys", "book": "Book 5"}, {"id": "evt-b5-king-of-the-pit", "name": "King of the Pit tournament, Cooling Tower", "book": "Book 5"}, {"id": "evt-b5-battle-of-banyan", "name": "The Battle of the Banyan", "book": "Book 5"}, {"id": "evt-b5-last-bell", "name": "Chapter 100 \u2014 The Last Bell & The Kayfabe Protocol", "book": "Book 5"}, {"id": "evt-b6-temple-tag", "name": "Temple tag match", "book": "Book 6"}, {"id": "evt-b6-banyan-ring", "name": "Banyan Ring main event", "book": "Book 6"}, {"id": "evt-b6-elias-chokeslams", "name": "Elias Brothers double chokeslams", "book": "Book 6"}],
  titles: [{"brand": "AWE", "title": "AWE World Heavyweight Championship", "holders": ["Bannon (original/undefeated, stripped by Kennedy & Combs)", "Zenith (Bk1)", "Cain Elias / The Executioner (installed Bk2)", "Bannon (regains in TLC Scaffold Match atop the Tower of Babel, Bk2)"]}, {"brand": "AWE", "title": "AWE Tag Team Championship (name never given beyond 'Tag Team Championship')", "holders": ["Marquis + The Guardian (also called Solari)"]}, {"brand": "JPCW", "title": "JPCW World Championship", "holders": ["Kenji Saito (beaten Ch.1)", "Cain Elias (Bk3)"]}, {"brand": "JPCW", "title": "JPCW Intercontinental Championship", "holders": ["The Great White North (won vacant title vs Cold Frost vs Sombra Negra)"]}, {"brand": "JPCW", "title": "JPCW Openweight Championship", "holders": ["Masato Iida (Bk3 table)", "Machine Tiger (installed Ch.4 \u2014 later wins)"]}, {"brand": "JPCW", "title": "JPCW TV Championship", "holders": ["Captain Unity"]}, {"brand": "JPCW", "title": "JPCW Cruiserweight Championship", "holders": ["Hikaru Arashi (Bk3 table)", "Finn Mac (installed Ch.4 \u2014 later wins)"]}, {"brand": "JPCW", "title": "JPCW Tag Team Championships", "holders": ["The Shaolin Shadow & The Ghost of Lahore (retained vs Arashi & Saito)"]}, {"brand": "JPCW", "title": "JPCW Women's Championship", "holders": ["Astrid (beat Lady Rhiannon)"]}, {"brand": "JPCW", "title": "Unified Title", "holders": ["Emperor Saito (Kenji Saito, Bk5)"]}, {"brand": "JPCW", "title": "Pure Championship", "holders": ["Masato Iida (defends vs The Silver Blade)"]}, {"brand": "BANNON", "title": "Bannon's Crown (Championship)", "holders": ["Bannon"]}],
  drills: ["OUNCE_SJC_Tutorial","PC_BigSlams","PC_Final","PC_FreePlay","PC_Grabs","PC_HighFlying","PC_IQuit","PC_Running","PC_SpecialTechs","PC_Strikes","PC_TechWrestling","PC_ThirdPerson","PC_Weapons"],
  uniActionsNamed: ["Disrespect","Ambush","Attack","Brawl","Reversal"],
  counts: { people: 86, shows: 9, events: 21, titles: 12, drills: 13, uniActionsTotal: 167, uniActionsUnnamed: 162, myriseFiles: 2451, matchPoolFought: 223, matchPoolPlayable: 104, matchPoolPlayableFileCount: 107 }
};
var PEOPLE = DATA.people;
var ATTRS = ['strength','speed','stamina','charisma','technique'];
// Bannon-defined XP rates (NOT 2K26 values — none are in hand).
var XP = { win: 25, loss: 10, training: 10, promo: 15, pivotalChoice: 10, rivalryWinBonus: 10 };
var FAME = { win: 5, loss: 2, promo: 3 };
// Bannon-defined rivalry-action effects on a -100..+100 relationship scale.
var ACTION_EFFECT = { Disrespect: -10, Ambush: -20, Attack: -15, Brawl: -10, Reversal: 5 };
var ERA_LABELS = { 'Bk3': 'Bk3 (cast audit)', 'Bk4': 'Bk4 (UNLOCKED/CIPHER)', 'Bk5 Act I': 'Bk5 Act I (Weekly Grind Ch.10)', 'Bk5 post-Crash': 'Bk5 post-Crash (Ch.45-46, Bk5(1) only)', 'Bk5 Pt 2': 'Bk5 Pt 2 (Sanctuary/NWC war, Grand Prix)' };
// Conservative era->weekly mapping: only shows whose wiring era field
// verifies them for that era. Bk3 and Bk5 Pt 2 have NO verified weekly.
var ERA_SHOWS = {
  'Bk3': [],
  'Bk4': ['unlocked','cipher'],
  'Bk5 Act I': ['monday-night-nwc','wednesday-night-slaughterhouse','friday-night-jpcw','saturday-night-level-99','sunday-night-core-unlocked'],
  'Bk5 post-Crash': ['monday-night-iron','wednesday-night-vogue'],
  'Bk5 Pt 2': []
};
// Book forks P1-P6, career-modification plan SS3.4. P5 is CUT, not built:
// the plan says if the TXT grep finds no decision at P5, P5 is cut.
var FORKS = {
  P1: { book: 'Bk1 L139-140', question: 'After the betrayal: go silent and return as the Heel Broker, or stay and rebuild as a face?',
    options: {
      'heel-broker': { division: 'heel', branch: 'heel-architect', atlasDelta: 0, note: 'Heel Run — title via technicality (Bk1 L147)' },
      'face-rebuild': { division: 'face', branch: 'face-rebuild', atlasDelta: 0, note: 'Face Run — rebuild the tag division' } } },
  P2: { book: 'Bk2 L46', question: 'Atlas Pure Rules title match: low blow / illegal object to retain, or lose clean?',
    options: {
      'low-blow': { division: 'heel', branch: 'heel-champion-hollow', atlasDelta: -15, note: 'Retain the title hollow; Atlas relationship -15' },
      'lose-clean': { division: 'face', branch: 'face-ally-atlas', atlasDelta: 25, note: 'Lose the title, gain Atlas as an ally sooner; Atlas +25' } } },
  P3: { book: 'Bk2 L47-48', question: 'Zero Point debut attack: defend Atlas/the system, or let chaos have him?',
    options: {
      'defend-atlas': { division: null, branch: 'alliance-atlas', atlasDelta: 15, note: 'Alliance with Atlas forms (book)' },
      'let-chaos': { division: null, branch: 'corporate-alone', atlasDelta: -10, note: 'Bannon stays corporate; Atlas -10' } } },
  P4: { book: 'Bk3 L2746; Bk3-fin L524, L545', question: 'JPCW handover: hand JPCW + belt to Saito and found The Core, or keep JPCW?',
    options: {
      'hand-to-saito': { division: null, branch: 'founder-the-core', atlasDelta: 0, note: 'Found The Core (book)' },
      'keep-jpcw': { division: null, branch: 'owner-jpcw-whatif', atlasDelta: 0, note: 'What-if; Career/GM boundary is owner call D8' } } },
  P6: { book: 'Bk5-pt2 L2511, L2563', question: 'Book 5 finale: depose President Slump, or cut a deal with him?',
    options: {
      'depose-slump': { division: null, branch: 'depose-president', atlasDelta: 0, note: 'Depose (book)' },
      'deal-with-slump': { division: null, branch: 'deal-whatif-high-risk', atlasDelta: 0, note: 'What-if — changes the Book 6 setup; high-risk fork' } } }
};
// Book-grounded roles, only where the record pins them. Anyone else is
// 'unclassified' — roles are not inferred.
var ROLES = {
  'Bannon (Marquis)': 'protagonist',
  'Atlas Vance': 'rival',
  'Maime': 'manager/non-wrestler (Show Runner, SUNDAY NIGHT CORE UNLOCKED)',
  'Finxsse': 'multi-roster (AWE -> NWC -> Core/Resistance across eras)'
};
var UNLOCKS_BY_LEVEL = {
  2: 'Training Ground — advanced focus (Bannon-defined)',
  3: 'Title-shot eligibility — no title assigned; title needs an era snapshot + named holder',
  4: 'Rivalry main-event slot (Bannon-defined)',
  5: 'Act 2 access slot — chapter contents MISSING, slot only, not a chapter'
};
var careerSeq = 0;

function fail(reason, extra) { var r = { ok: false, reason: reason }; if (extra) { for (var k in extra) { r[k] = extra[k]; } } return r; }
function missing(reason, extra) { var r = fail(reason, extra); r.status = 'MISSING'; return r; }
function blocked(reason, extra) { var r = fail(reason, extra); r.status = 'BLOCKED'; return r; }
function levelForXp(xp) { var level = 1, need = 0; while (xp >= need + level * 100) { need += level * 100; level += 1; } return { level: level, xpIntoLevel: xp - need, xpForNext: level * 100 }; }
function findShow(id) { for (var i = 0; i < DATA.shows.length; i++) { if (DATA.shows[i].id === id) { return DATA.shows[i]; } } return null; }
function findEvent(id) { for (var i = 0; i < DATA.events.length; i++) { if (DATA.events[i].id === id) { return DATA.events[i]; } } return null; }
function normalizeEra(era) {
  if (!era || typeof era !== 'string') { return null; }
  if (ERA_LABELS[era]) { return era; }
  for (var k in ERA_LABELS) { if (ERA_LABELS[k] === era) { return k; } }
  return null;
}
function gmCheck(show, ownerAppointedGM) {
  if (show.gm) { return { ok: true, gm: show.gm, source: 'book-confirmed' }; }
  if (typeof ownerAppointedGM === 'string' && ownerAppointedGM) {
    return { ok: true, gm: ownerAppointedGM, source: 'caller-supplied owner appointment — NOT book-confirmed' };
  }
  return blocked('no named GM for ' + show.shortName + ' — only 1 of 9 weeklies has a named GM (Cody Callahan, UNLOCKED); supply ownerAppointedGM for an explicit owner appointment',
    { showId: show.id, showsWithNamedGM: '1 of 9' });
}
function rel(career, other) {
  if (!career.relationships[other]) { career.relationships[other] = { score: 0, history: [] }; }
  return career.relationships[other];
}
function adjustRel(career, other, delta, reason) {
  var r = rel(career, other);
  r.score = Math.max(-100, Math.min(100, r.score + delta));
  r.history.push({ delta: delta, score: r.score, reason: reason || '' });
  return r.score;
}
function applyXp(career, amount, reason) {
  var before = career.level;
  career.xp += amount;
  var lv = levelForXp(career.xp);
  career.level = lv.level;
  var gained = lv.level - before;
  if (gained > 0) {
    career.skillPoints += gained;
    for (var l = before + 1; l <= lv.level; l++) {
      var u = UNLOCKS_BY_LEVEL[l] || ('Career unlock slot L' + l + ' (contents TBD)');
      career.unlocks.push({ level: l, unlock: u });
    }
  }
  return { leveled: gained > 0, levelsGained: gained };
}
function checkPromoLines(lines) {
  if (!Array.isArray(lines) || lines.length === 0) { return fail('promo needs lines:[{speaker, line}]'); }
  for (var i = 0; i < lines.length; i++) {
    var ln = lines[i];
    if (!ln || typeof ln.line !== 'string' || !ln.line) { return fail('promo line ' + i + ' has no text'); }
    var sp = ln.speaker || 'Narrator';
    if (sp !== 'Narrator' && PEOPLE.indexOf(sp) === -1 && !ln.customSpeaker) { return fail('unknown promo speaker at line ' + i + ': ' + sp); }
  }
  return { ok: true };
}

var API = {
  version: '0.1.0-draft-lane1',
  bannonFirst: true,
  source: 'MyRISE 2,451 files (structure only) + OTTR books; 223 fought / 104 playable matches (task base); 9 verified weekly shows; 13 Performance Center drills (list only).',
  matchPool: function () {
    return { ok: true, fought: 223, playable: 104, buildableChapter: 91, notYet: 29,
      note: 'Task base 2026-11-22: 223/104. bannon-story-mode-all-matches.md counts ~107 class-A — 104 vs ~107 gap flagged, not resolved; class B ~91 / C ~29 are approximate (Book 5 ~73, ±few).',
      source: 'bannon-story-mode-all-matches.md' };
  },
  listPickableCharacters: function () {
    return { ok: true, count: PEOPLE.length, people: PEOPLE.slice(),
      note: 'Any of the 86 book-named people can be picked — MDickie style. Custom via {name, custom:true}. No WWE roster names are in hand.' };
  },
  roleOf: function (name) {
    if (PEOPLE.indexOf(name) === -1) { return fail('unknown character: ' + name); }
    return { ok: true, character: name, role: ROLES[name] || 'unclassified — role not inferred from the books' };
  },
  createCareer: function (ref) {
    var name = null, custom = false, home = null;
    if (typeof ref === 'string') { name = ref; }
    else if (ref && typeof ref === 'object' && typeof ref.name === 'string') { name = ref.name; custom = !!ref.custom; home = ref.home || null; }
    else { return fail('createCareer needs a name string or {name, custom?}'); }
    if (!name) { return fail('createCareer needs a non-empty character name'); }
    if (!custom && PEOPLE.indexOf(name) === -1) {
      return fail('unknown character: ' + name + ' — not one of the 86 book-named people, and no WWE roster names are in hand',
        { hint: 'pass {name, custom:true} for a caller-created custom character' });
    }
    careerSeq += 1;
    var career = { id: 'career-' + careerSeq, character: name, custom: custom, home: home,
      role: ROLES[name] || (custom ? 'custom character' : 'unclassified'),
      division: null, branch: 'undecided', arc: 'unstarted',
      level: 1, xp: 0, skillPoints: 0, week: 0, status: 'created',
      attributes: { strength: null, speed: null, stamina: null, charisma: null, technique: null },
      record: { w: 0, l: 0 }, fame: 0, money: null, moneySource: null,
      injuredWeeks: 0, injuries: [], relationships: {}, rivalries: [],
      pivotalChoices: [], acts: [], trainingLog: [], promosPlayed: [],
      unlocks: [], perks: [], assignments: [], showId: null, era: null };
    return { ok: true, career: career };
  },
  setAttributes: function (career, attrs) {
    if (!career) { return fail('setAttributes needs a career'); }
    if (!attrs || typeof attrs !== 'object') { return fail('setAttributes needs {attribute: 1-99}'); }
    var keys = Object.keys(attrs);
    for (var i = 0; i < keys.length; i++) {
      if (ATTRS.indexOf(keys[i]) === -1) { return fail('unknown attribute: ' + keys[i], { attributes: ATTRS }); }
      var v = attrs[keys[i]];
      if (typeof v !== 'number' || v < 1 || v > 99) { return fail('attribute ' + keys[i] + ' must be 1-99', { value: v }); }
      career.attributes[keys[i]] = v;
    }
    return { ok: true, career: career, attributes: career.attributes };
  },
  chooseDivision: function (career, division) {
    if (!career) { return fail('chooseDivision needs a career'); }
    if (division !== 'face' && division !== 'heel') { return fail('division must be face or heel (2K26 MyRISE division-based storylines)', { division: division }); }
    career.division = division;
    return { ok: true, career: career, division: division };
  },
  // --- Skills / perks ---
  // Skills are the 5 attributes; a skill point is earned per level-up
  // (Bannon-defined). 2K26 perk values (SuperstarPerkLibrary) are MISSING.
  getSkills: function (career) {
    if (!career) { return fail('getSkills needs a career'); }
    return { ok: true, skills: career.attributes, skillPoints: career.skillPoints,
      note: 'Skills = the 5 attributes (1-99). 1 skill point per level-up, Bannon-defined.' };
  },
  spendSkillPoint: function (career, attr) {
    if (!career) { return fail('spendSkillPoint needs a career'); }
    if (ATTRS.indexOf(attr) === -1) { return fail('unknown attribute: ' + attr, { attributes: ATTRS }); }
    if (career.skillPoints < 1) { return fail('no skill points to spend — earn 1 per level-up', { skillPoints: career.skillPoints, level: career.level, xp: career.xp }); }
    if (career.attributes[attr] === null) { return fail('attribute ' + attr + ' is unset — setAttributes first (1-99)'); }
    if (career.attributes[attr] >= 99) { return fail('attribute ' + attr + ' is already 99 (cap)'); }
    career.skillPoints -= 1;
    career.attributes[attr] += 1;
    return { ok: true, career: career, attribute: attr, value: career.attributes[attr], skillPointsLeft: career.skillPoints };
  },
  getPerk: function (name) {
    return missing('2K26 perk values MISSING — SuperstarPerkLibrary / Perks tables are inside unextracted .jsfb; 0 perk values wired',
      { perk: name || null });
  },
  unlockCallerPerk: function (career, perk) {
    if (!career) { return fail('unlockCallerPerk needs a career'); }
    if (!perk || typeof perk.id !== 'string' || typeof perk.name !== 'string') { return fail('perk needs {id, name} — caller-supplied Bannon content (2K26 perk values are MISSING)'); }
    career.perks.push({ id: perk.id, name: perk.name, effect: perk.effect || '', source: 'caller-supplied — NOT a 2K26 perk value' });
    return { ok: true, career: career, perks: career.perks.length };
  },
  // --- Relationships / rivalries (only the 5 named UNI_Actions) ---
  adjustRelationship: function (career, other, delta, reason) {
    if (!career) { return fail('adjustRelationship needs a career'); }
    if (PEOPLE.indexOf(other) === -1) { return fail('unknown character: ' + other + ' — relationships only track the 86 book-named people'); }
    if (typeof delta !== 'number' || delta < -100 || delta > 100) { return fail('relationship delta must be -100..100'); }
    var score = adjustRel(career, other, delta, reason || '');
    return { ok: true, career: career, other: other, score: score };
  },
  applyUniAction: function (career, other, action) {
    if (!career) { return fail('applyUniAction needs a career'); }
    if (PEOPLE.indexOf(other) === -1) { return fail('unknown character: ' + other); }
    if (DATA.uniActionsNamed.indexOf(action) === -1) {
      return missing('UNI_Action "' + action + '" is not one of the 5 named actions — 162 of 167 UNI_Action names are not in hand',
        { namedActions: DATA.uniActionsNamed, unnamed: 162 });
    }
    var score = adjustRel(career, other, ACTION_EFFECT[action], 'UNI_Action: ' + action + ' (Bannon-defined effect)');
    return { ok: true, career: career, other: other, action: action, score: score, effect: ACTION_EFFECT[action] };
  },
  startRivalry: function (career, other, action) {
    if (!career) { return fail('startRivalry needs a career'); }
    if (PEOPLE.indexOf(other) === -1) { return fail('unknown character: ' + other); }
    if (DATA.uniActionsNamed.indexOf(action) === -1) {
      return missing('UNI_Action "' + action + '" is not one of the 5 named actions — 162 of 167 names not in hand', { namedActions: DATA.uniActionsNamed });
    }
    for (var i = 0; i < career.rivalries.length; i++) {
      if (career.rivalries[i].opponent === other && career.rivalries[i].status === 'active') { return fail('rivalry with ' + other + ' is already active'); }
    }
    adjustRel(career, other, ACTION_EFFECT[action], 'rivalry start: ' + action);
    career.rivalries.push({ opponent: other, action: action, wins: 0, losses: 0, status: 'active' });
    return { ok: true, career: career, rivalry: career.rivalries[career.rivalries.length - 1], relationship: career.relationships[other].score };
  },
  recordRivalryMatch: function (career, m) {
    if (!career) { return fail('recordRivalryMatch needs a career'); }
    if (!m || typeof m.opponent !== 'string' || typeof m.won !== 'boolean') { return fail('rivalry match needs {opponent, won:true/false}'); }
    var r = null;
    for (var i = 0; i < career.rivalries.length; i++) { if (career.rivalries[i].opponent === m.opponent && career.rivalries[i].status === 'active') { r = career.rivalries[i]; } }
    if (!r) { return fail('no active rivalry with ' + m.opponent + ' — startRivalry first'); }
    if (m.won) { r.wins += 1; adjustRel(career, m.opponent, -5, 'rivalry win — heat grows (Bannon-defined)'); }
    else { r.losses += 1; adjustRel(career, m.opponent, 5, 'rivalry loss — respect grows (Bannon-defined)'); }
    return { ok: true, career: career, rivalry: r, relationship: career.relationships[m.opponent].score };
  },
  // --- Pivotal choices + branching ---
  listPivotalForks: function () {
    var out = {};
    for (var id in FORKS) { out[id] = { book: FORKS[id].book, question: FORKS[id].question, options: Object.keys(FORKS[id].options) }; }
    out.P5 = { book: 'plan SS3.4', question: 'THE CRASH: chase the Admin Keys, or walk away from the Island?', options: [], status: 'CUT — choice not confirmed in TXT, not built' };
    return { ok: true, forks: out };
  },
  makePivotalChoice: function (career, choice) {
    if (!career) { return fail('makePivotalChoice needs a career'); }
    if (!choice || typeof choice.id !== 'string' || typeof choice.option !== 'string') { return fail('pivotal choice needs {id, option}'); }
    if (choice.id === 'P5') {
      return blocked('P5 is CUT, not built — the TXT grep has not confirmed a decision exists at THE CRASH; a choice is only built where the book shows a decision being made (plan SS3.4)',
        { id: 'P5' });
    }
    var fork = FORKS[choice.id];
    if (!fork) { return fail('unknown pivotal fork: ' + choice.id, { forks: Object.keys(FORKS).concat(['P5']) }); }
    var opt = fork.options[choice.option];
    if (!opt) { return fail('unknown option "' + choice.option + '" for ' + choice.id, { options: Object.keys(fork.options) }); }
    for (var i = 0; i < career.pivotalChoices.length; i++) {
      if (career.pivotalChoices[i].id === choice.id) { return fail(choice.id + ' was already chosen (' + career.pivotalChoices[i].option + ') — a pivotal choice is once per career'); }
    }
    if (opt.division) { career.division = opt.division; }
    career.branch = opt.branch;
    if (opt.atlasDelta) { adjustRel(career, 'Atlas Vance', opt.atlasDelta, choice.id + ' ' + choice.option); }
    career.pivotalChoices.push({ id: choice.id, option: choice.option, branch: opt.branch, book: fork.book, note: opt.note, source: 'book fork (plan SS3.4); effects Bannon-defined' });
    applyXp(career, XP.pivotalChoice, 'pivotal choice ' + choice.id);
    return { ok: true, career: career, branch: career.branch, division: career.division, xp: career.xp, level: career.level,
      atlasRelationship: career.relationships['Atlas Vance'] ? career.relationships['Atlas Vance'].score : 0 };
  },
  recordBookMatch: function (career, m) {
    if (!career) { return fail('recordBookMatch needs a career'); }
    if (!m || typeof m.opponent !== 'string' || typeof m.won !== 'boolean') { return fail('book match needs {opponent, won:true/false}'); }
    if (PEOPLE.indexOf(m.opponent) === -1 && !m.customOpponent) { return fail('unknown opponent: ' + m.opponent); }
    if (m.eventId && !findEvent(m.eventId)) { return fail('unknown event: ' + m.eventId + ' — events are the 21 book events, undated'); }
    if (m.won) { career.record.w += 1; career.fame = Math.min(100, career.fame + FAME.win); career.arc = 'winner-path'; }
    else { career.record.l += 1; career.fame = Math.min(100, career.fame + FAME.loss); career.arc = 'loser-path'; }
    applyXp(career, m.won ? XP.win : XP.loss, 'book match vs ' + m.opponent);
    return { ok: true, career: career, arc: career.arc, record: career.record, xp: career.xp, level: career.level };
  },
  getObjectives: function (career) {
    if (!career) { return fail('getObjectives needs a career'); }
    var o = [];
    if (career.branch === 'heel-architect') { o.push('Rule through control — keep the title by technicality (book beat Bk1 L147)'); }
    if (career.branch === 'face-rebuild') { o.push('Rebuild the tag division as a face'); }
    if (career.branch === 'heel-champion-hollow') { o.push('Defend the title without defending it — avoid a sanctioned defence (Bk2 L9)'); }
    if (career.branch === 'face-ally-atlas') { o.push('Fight beside Atlas — the alliance forms sooner'); }
    if (career.branch === 'founder-the-core') { o.push('Found The Core after handing JPCW to Saito (Bk3 L2746)'); }
    if (career.branch === 'depose-president') { o.push('Remove President Slump (Bk5-pt2 L2511)'); }
    if (career.arc === 'winner-path') { o.push('Defend what you won on your next weekly show'); o.push('Pick a rival for the next book event (21 events, undated — no PPV date in hand)'); }
    else if (career.arc === 'loser-path') { o.push('COMEBACK: win 2 matches in a row to earn a rematch'); o.push('Cut a promo to rebuild fame'); }
    else { o.push('Win your first weekly match'); o.push('Train one attribute (generic focus only — drill contents MISSING)'); }
    return { ok: true, branch: career.branch, arc: career.arc, objectives: o, note: 'Objectives are Bannon-defined templates on book beats; they are not 2K26 chapter objectives (chapter contents MISSING).' };
  },
  // --- Weekly calendar: 9 verified shows + 21 undated events ---
  getCalendar: function (era) {
    var e = normalizeEra(era);
    if (!e) { return fail('getCalendar needs an era snapshot — one of: ' + Object.keys(ERA_LABELS).join(', '), { era: era }); }
    var ids = ERA_SHOWS[e];
    if (ids.length === 0) {
      return blocked('no verified weekly show for era ' + e + ' — the 9 weeklies are verified only for Bk4 (UNLOCKED, CIPHER), Bk5 Act I (5 shows) and Bk5 post-Crash (IRON, VOGUE); era snapshot pick is an owner call',
        { era: e });
    }
    var shows = [];
    for (var i = 0; i < ids.length; i++) { var s = findShow(ids[i]); shows.push({ id: s.id, name: s.shortName, day: s.day, brand: s.brand, gm: s.gm }); }
    return { ok: true, era: e, eraLabel: ERA_LABELS[e], shows: shows,
      events: DATA.events.map(function (ev) { return { id: ev.id, name: ev.name, book: ev.book, date: null }; }),
      eventsNote: '21 book events (PPVs) are listed but UNDATED — no PPV date is in hand; do not assign one.',
      note: 'Two Mondays / two Wednesdays are era-different lineups (Act I vs post-Crash), not the same week.' };
  },
  getShow: function (showId) {
    var s = findShow(showId);
    if (!s) { return fail('unknown show: ' + showId, { shows: DATA.shows.map(function (x) { return x.id; }) }); }
    return { ok: true, show: s };
  },
  getGM: function (showId) {
    var s = findShow(showId);
    if (!s) { return fail('unknown show: ' + showId); }
    if (!s.gm) { return missing('no named GM for ' + s.shortName + ' — 8 of 9 weeklies have no named GM in the books', { showId: showId }); }
    return { ok: true, showId: showId, gm: s.gm, source: 'book-confirmed' };
  },
  getRoster: function (showId, era) {
    return blocked('rosters: 0 of 18 brands fully named — every roster assignment is TBD pending an era snapshot (Bk3 / Bk4 / Bk5 Act I / Bk5 post-Crash / Bk5 Pt 2); 13 people sit on two-plus rosters across eras',
      { showId: showId || null, era: era || null });
  },
  assignToShow: function (career, showId, era, opts) {
    if (!career) { return fail('assignToShow needs a career'); }
    var s = findShow(showId);
    if (!s) { return fail('unknown show: ' + showId); }
    var e = normalizeEra(era);
    if (!e) { return fail('assignToShow needs an era snapshot — one of: ' + Object.keys(ERA_LABELS).join(', ')); }
    if (ERA_SHOWS[e].indexOf(showId) === -1) {
      return blocked(showId + ' is not a verified weekly for era ' + e + ' — getCalendar(' + e + ') lists the verified shows for that era', { showId: showId, era: e });
    }
    var g = gmCheck(s, opts && opts.ownerAppointedGM);
    if (!g.ok) { return g; }
    career.showId = showId; career.era = e;
    career.assignments.push({ showId: showId, era: e, gm: g.gm, gmSource: g.source });
    return { ok: true, career: career, show: s.shortName, era: e, gm: g.gm, gmSource: g.source };
  },
  // --- Training / Performance Center ---
  listDrills: function () {
    return { ok: true, count: DATA.drills.length, drills: DATA.drills.map(function (n) { return { name: n, contents: 'MISSING — drill contents not extracted' }; }),
      note: '13 drills, 26 files (2K26 Performance Center). List only — contents missing for all 13.' };
  },
  getDrill: function (name) {
    if (DATA.drills.indexOf(name) === -1) { return fail('unknown drill: ' + name, { drills: DATA.drills }); }
    return missing('drill contents MISSING for ' + name + ' — all 13 Performance Center drill contents are unextracted', { drill: name });
  },
  runDrill: function (career, name) {
    if (DATA.drills.indexOf(name) === -1) { return fail('unknown drill: ' + name, { drills: DATA.drills }); }
    return missing('cannot run drill ' + name + ' — drill contents MISSING (all 13); generic training focus is the only working training',
      { drill: name });
  },
  train: function (career, focus) {
    if (!career) { return fail('train needs a career'); }
    if (ATTRS.indexOf(focus) === -1) { return fail('training focus must be one of ' + ATTRS.join(', ')); }
    career.trainingLog.push({ week: career.week + 1, focus: focus });
    applyXp(career, XP.training, 'training: ' + focus + ' (Bannon-defined +10 XP)');
    return { ok: true, career: career, xp: career.xp, level: career.level, focus: focus };
  },
  playPromo: function (career, script) {
    if (!career) { return fail('playPromo needs a career'); }
    if (!script || typeof script.id !== 'string' || !script.id) { return fail('promo needs {id, lines:[{speaker, line}]}'); }
    var c = checkPromoLines(script.lines);
    if (!c.ok) { return c; }
    career.promosPlayed.push({ id: script.id, lines: script.lines.length, source: 'caller-supplied Bannon script — Subtitle_Promo.jsfb 329 KB MISSING' });
    career.fame = Math.min(100, career.fame + FAME.promo);
    applyXp(career, XP.promo, 'promo ' + script.id + ' (Bannon-defined +15 XP)');
    return { ok: true, career: career, xp: career.xp, level: career.level, fame: career.fame };
  },
  // --- Injuries ---
  reportInjury: function (career, injury) {
    if (!career) { return fail('reportInjury needs a career'); }
    if (!injury || typeof injury.type !== 'string' || !injury.type) { return fail('injury needs {type, weeksOut} — caller-supplied (no 2K26 injury values in hand)'); }
    if (typeof injury.weeksOut !== 'number' || injury.weeksOut < 1 || injury.weeksOut > 52) { return fail('weeksOut must be 1-52'); }
    career.injuredWeeks = injury.weeksOut;
    career.injuries.push({ type: injury.type, weeksOut: injury.weeksOut, source: 'caller-supplied' });
    career.status = 'injured';
    return { ok: true, career: career, injuredWeeks: career.injuredWeeks };
  },
  getInjuryRisk: function () {
    return missing('injury risk values MISSING — no 2K26 injury table is in hand; injuries are caller-reported only', {});
  },
  // --- Money / fame ---
  setMoney: function (career, amount, source) {
    if (!career) { return fail('setMoney needs a career'); }
    if (source !== 'owner-set') { return fail('money source must be "owner-set" — no 2K26 currency/budget values are in hand', { source: source }); }
    if (typeof amount !== 'number' || amount < 0) { return fail('money amount must be a number >= 0'); }
    career.money = amount; career.moneySource = 'owner-set';
    return { ok: true, career: career, money: career.money };
  },
  getBudget: function () {
    return missing('MyGM/career budget MISSING — no budget/currency values exist in any source in hand; setMoney with source "owner-set" is the only way money exists', {});
  },
  spendMoney: function (career, amount, what) {
    if (!career) { return fail('spendMoney needs a career'); }
    if (career.money === null) { return missing('no money to spend — budget MISSING until an owner-set amount is supplied via setMoney', { what: what || null }); }
    if (typeof amount !== 'number' || amount < 0) { return fail('spend amount must be a number >= 0'); }
    if (amount > career.money) { return fail('cannot spend ' + amount + ' — only ' + career.money + ' in hand'); }
    career.money -= amount;
    return { ok: true, career: career, money: career.money };
  },
  earnMoney: function (career, amount, what) {
    if (!career) { return fail('earnMoney needs a career'); }
    if (career.money === null) { return missing('no money ledger — budget MISSING until an owner-set amount is supplied via setMoney', { what: what || null }); }
    if (typeof amount !== 'number' || amount < 0) { return fail('earn amount must be a number >= 0'); }
    career.money += amount;
    return { ok: true, career: career, money: career.money };
  },
  // --- Weekly tick (Bannon engine week, NOT a 2K26 chapter) ---
  tickWeek: function (career, week) {
    if (!career) { return fail('tickWeek needs a career'); }
    week = week || {};
    var s = findShow(week.showId);
    if (!s) { return fail('tickWeek needs week.showId — one of the 9 verified weekly shows', { showId: week.showId }); }
    var e = normalizeEra(week.era);
    if (!e) { return fail('tickWeek needs week.era — an era snapshot, one of: ' + Object.keys(ERA_LABELS).join(', ')); }
    if (ERA_SHOWS[e].indexOf(week.showId) === -1) {
      return blocked(week.showId + ' is not a verified weekly for era ' + e, { showId: week.showId, era: e });
    }
    var g = gmCheck(s, week.ownerAppointedGM);
    if (!g.ok) { return g; }
    if (week.drill) { return missing('tickWeek cannot run drill ' + week.drill + ' — all 13 Performance Center drill contents MISSING', { drill: week.drill }); }
    if (week.cost !== undefined && career.money === null) {
      return missing('tickWeek cost cannot be charged — budget MISSING until an owner-set amount is supplied', { cost: week.cost });
    }
    if (week.trainingFocus !== undefined && ATTRS.indexOf(week.trainingFocus) === -1) {
      return fail('trainingFocus must be one of ' + ATTRS.join(', '));
    }
    if (Array.isArray(week.matches)) {
      for (var i = 0; i < week.matches.length; i++) {
        var m = week.matches[i];
        if (!m || typeof m.opponent !== 'string') { return fail('week match ' + i + ' needs an opponent'); }
        if (PEOPLE.indexOf(m.opponent) === -1 && !m.customOpponent) { return fail('unknown opponent in week match ' + i + ': ' + m.opponent); }
        if (m.won !== true && m.won !== false) { return fail('week match ' + i + ' needs won:true/false'); }
      }
      if (career.injuredWeeks > 0) {
        return blocked('injured — ' + career.injuredWeeks + ' week(s) out; matches are blocked until the injury clears (tick weeks without matches to recover)',
          { injuredWeeks: career.injuredWeeks });
      }
    }
    if (week.promo) { var pc = checkPromoLines(week.promo.lines); if (!pc.ok) { return pc; } }
    career.week += 1;
    if (career.injuredWeeks > 0) { career.injuredWeeks -= 1; if (career.injuredWeeks === 0) { career.status = 'active'; } }
    var xpGain = 0, results = [];
    if (week.trainingFocus) { career.trainingLog.push({ week: career.week, focus: week.trainingFocus }); xpGain += XP.training; }
    if (week.promo) {
      career.promosPlayed.push({ id: week.promo.id, lines: week.promo.lines.length, source: 'caller-supplied Bannon script' });
      career.fame = Math.min(100, career.fame + FAME.promo); xpGain += XP.promo;
    }
    if (Array.isArray(week.matches)) {
      for (var j = 0; j < week.matches.length; j++) {
        var mm = week.matches[j];
        var rival = null;
        for (var k = 0; k < career.rivalries.length; k++) { if (career.rivalries[k].opponent === mm.opponent && career.rivalries[k].status === 'active') { rival = career.rivalries[k]; } }
        if (mm.won === true) {
          career.record.w += 1; xpGain += XP.win; career.fame = Math.min(100, career.fame + FAME.win);
          if (rival) { rival.wins += 1; xpGain += XP.rivalryWinBonus; adjustRel(career, mm.opponent, -5, 'rivalry win (Bannon-defined)'); }
          results.push({ opponent: mm.opponent, result: 'win' });
        } else {
          career.record.l += 1; xpGain += XP.loss; career.fame = Math.min(100, career.fame + FAME.loss);
          if (rival) { rival.losses += 1; adjustRel(career, mm.opponent, 5, 'rivalry loss (Bannon-defined)'); }
          results.push({ opponent: mm.opponent, result: 'loss' });
        }
      }
    }
    if (week.cost !== undefined) { career.money -= week.cost; }
    var r = applyXp(career, xpGain, 'week ' + career.week + ' tick (Bannon-defined rates)');
    return { ok: true, career: career, week: career.week, show: s.shortName, era: e, gm: g.gm, gmSource: g.source,
      xpGained: xpGain, xp: career.xp, level: career.level, leveledUp: r.leveled, skillPoints: career.skillPoints,
      record: career.record, fame: career.fame, money: career.money, injuredWeeks: career.injuredWeeks, results: results,
      unlocks: career.unlocks.map(function (u) { return u.unlock; }) };
  },
  // --- 2K26 values: all refuse ---
  getMyRiseChapter: function (chapterId) {
    return missing('MyRISE chapter contents in unextracted .jsfb — 2,451 files inventoried, chapter values not decoded', { chapterId: chapterId });
  },
  getSubtitle: function (key) {
    return missing('Subtitle_Career.jsfb 19 KB missing — no 2K26 career subtitle strings in hand', { key: key });
  },
  playRTR2K26: function (career, slotId) {
    return missing('2K26 RTR playback unavailable — CutsceneAssembly contents missing (12,728 files, refs only); GhostWriter 22 files missing', { slotId: slotId });
  },
  careerSummary: function (career) {
    if (!career) { return fail('careerSummary needs a career'); }
    var lv = levelForXp(career.xp);
    return { ok: true, id: career.id, character: career.character, custom: career.custom, role: career.role,
      division: career.division, branch: career.branch, arc: career.arc,
      level: career.level, xp: career.xp, xpIntoLevel: lv.xpIntoLevel, xpForNext: lv.xpForNext,
      skillPoints: career.skillPoints, week: career.week, record: career.record,
      fame: career.fame, money: career.money, moneySource: career.moneySource,
      injuredWeeks: career.injuredWeeks, showId: career.showId, era: career.era,
      assignments: career.assignments.length, rivalries: career.rivalries.length,
      relationshipsTracked: Object.keys(career.relationships).length,
      pivotalChoices: career.pivotalChoices.length, unlocks: career.unlocks.length,
      perks: career.perks.length, promosPlayed: career.promosPlayed.length, status: career.status };
  },
  missing: function () {
    return {
      myriseChapters: 'MISSING — contents in unextracted .jsfb (2,451 files)',
      subtitlesCareer: 'Subtitle_Career.jsfb 19 KB MISSING',
      subtitlesPromo: 'Subtitle_Promo.jsfb 329 KB MISSING',
      cutsceneAssembly: '12,728 files — refs only, contents missing',
      ghostWriter: '22 files missing entirely',
      performanceCenterDrills: '13 drills listed, contents missing for all 13',
      perks2K26: 'SuperstarPerkLibrary / Perks values MISSING (unextracted .jsfb)',
      uniActions: '162 of 167 UNI_Action names not in hand (5 named)',
      rosters: '0 of 18 brands fully named — era snapshot is an owner call',
      gms: '8 of 9 weeklies have no named GM',
      budget: 'No budget/currency values in any source in hand',
      ppvDates: '21 book events listed, 0 dates in hand',
      myStats: 'MyStats_Database.db 139 KB missing',
      storyNote: 'Story Mode (Showcase renamed, OTTR books, 223 fought / 104 playable) is a SEPARATE lane — Career reuses its match pool as data, it does not rebuild Story Mode here'
    };
  }
};

(function (root, api) {
  if (typeof module !== 'undefined' && module.exports) { module.exports = api; }
  if (root) { root.BANNON_CAREER_RPG = api; }
})(typeof window !== 'undefined' ? window : globalThis, API);
