// BANNON · Wrestling Empire port — Character
// Port of Character.cs + Characters.cs constants + NAEEIFNFBBO helpers from the
// Wrestling Empire decompile (ilspycmd 8.2; source: mhvnsnt/game-reverse-engineering
// teardown/wrestling-empire/decompiled/Assembly-CSharp/, commit a27f6f1e30).
//
// Method names in the decompile are obfuscated (e.g. FOOLOEEKEAJ); each ported
// function names its C# source in the comment above it so the mapping is checkable.
// Unity-only behaviour (live match-fighter sync, scene transitions, audio/UI calls)
// is NOT ported — those lines are noted where they were dropped. Pure data + rules
// are ported faithfully, including the exact constants and clamps.
//
// Brick pattern: append-only module, kill switch (WE_CHARACTER.enabled), never-throws
// {ok, reason} contract on the mutating ops. No DOM, no THREE, no fetch — pure logic.
// Works standalone in Node or in the browser (window.WE_CHARACTER / module.exports).
(function (root) {
'use strict';
if (root.WE_CHARACTER) return; // idempotent — never double-install

// ---------------------------------------------------------------- constants
// Characters.cs:10-72
var STAT_NAMES = ['', 'Popularity', 'Strength', 'Skill', 'Agility', 'Stamina', 'Attitude'];
var NO_CHARS = 350;
var NO_COSTUMES = 3;      // costumes are 1-based: 1..3 (+0 unused template slot)
var NO_FEDS = 10;
var SCHOOL_FED = 9;       // the training school is fed 9
var FED_LIMIT = 48;       // max roster size per fed
var STAT_MIN = 50, STAT_MAX = 99, HEALTH_MAX = 100;
// Characters.cs:10 — the decompiled code itself carries latestVersion = 1.8f.
// (The brief's "v1.8.0" label is NOT claimed; this is the literal in-code value.)
var WE_LATEST_VERSION = 1.8;

// Relationship slots (Character.relationship[1..6], 1-based, values are char ids):
//   [1] partner (in-ring partner / tag partner)   [2] tag-team mate
//   [3] friend (in-ring)                          [4] enemy (in-ring)
//   [5] friend (out of ring / backstage)          [6] enemy (out of ring)
// DADEOGCFAAN writes slots 3/4 when scope=1 (in-ring) and 5/6 when scope=0.
var REL = { PARTNER: 1, TEAMMATE: 2, FRIEND: 3, ENEMY: 4, FRIEND_OUT: 5, ENEMY_OUT: 6 };

// Injury ids 1..16 are limbs (LHHLFJJGHBB); 21..30 map via MBAJGNCDJBA.
var LIMB_NAMES = { 1: 'Hip', 2: 'Rib', 3: 'Head', 4: 'Thigh', 5: 'Shin', 6: 'Thigh',
  7: 'Shin', 8: 'Shoulder', 9: 'Forearm', 10: 'Hand', 11: 'Shoulder', 12: 'Forearm',
  13: 'Hand', 14: 'Foot', 15: 'Foot', 16: 'Neck' };
var RIGHT_LIMBS = { 4: 1, 5: 1, 8: 1, 9: 1, 10: 1, 14: 1 };
var LEFT_LIMBS = { 6: 1, 7: 1, 11: 1, 12: 1, 13: 1, 15: 1 };
var INJURY_NAMES = { 21: 'Head', 22: 'Neck', 23: 'Neck', 24: 'Shoulder', 25: 'Rib',
  26: 'Back', 27: 'Rib', 28: 'Groin', 29: 'Leg', 30: 'Leg' };

// Default movesets (HLCNIAPDBLG) — the stock move ids a fresh character gets.
var DEFAULT_MOVES = {
  front: [237, 240, 263, 263, 295, 241, 215, 216, 214, 280, 242, 242, 214, 280, 280, 280, 512],
  back:  [330, 317, 330, 317, 331, 317, 330, 331, 330],
  ground: [0, 412, 412, 413, 452, 452, 452],       // ground[0] unused in C#
  attack: [0, 1002, 1051, 1103, 1103, 1307, 1307, 1307, 1311],
  crush:  [0, null, null, 1213, 1213, 1352, 1311, 1352, 1352] // crush[1]=crush[2]=rand 1201..1205
};

// Name-generator pools (HIJCAIAJJGJ) — verbatim from the decompile.
var MALE_FIRST = ['Vic','Eddie','Matt','Liam','Stuart','Scott','Mike','Gez','Adam','Joe','Lee','Alan','Dennis','Peter','Leon','Andy','Theo','Dan','Henry','Grant','Anton','Desmond','Arnie','Tom','Paul','Tony','Nick','Steve','Vince','John','Gordon','Chris','Rob','Ray','Mick','Rick','Abe','Nate','Dave','David','Ian','Trent','Fred','Kanye','Sean','Shawn','Nasir','George','Obie','Robin','Keith','Tyler','Theo','Tim','Jerry','Larry','Ted','Lance','Gareth','Kevin','Frank','Bruce','Gavin','Cody','Noel','Simon','Raul','Patrick','Martin','Michael','Eric','James','Pedro','Jordan','Kristoff','Kendrick','Jose','Luvy','Jay','Ollie','Marshall','Nicholas','Christopher','Jesus','Muhammad','Will','William','Bill','Todd','Toby','Thomas','Arthur','Howard','Rupert','Harold','Phil','Philip','Jonathan','Wyatt','Jeremiah','Jim','Jimmy','Vincent','Ross','Raymond','Pete','Tommy','Billy','Danny','Matty','Matthew','Perry','Douglas','Leondre','Leon','Victor','Andrew','Silvio','Edward','Wayne','Dwayne','Randy','Brian','Barney','Alfonso'];
var FEMALE_FIRST = ['Vivian','Elizabeth','Deborah','Rachel','Ruth','Mary','Miriam','Esther','Sarah','Jessica','Leah','Delilah','Judith','Veronica','Catherine','Emma','Rebecca','Vannessa','Clara','Naomi','Nicola','Monica','Jezebel','Victoria','Jane','Louisa','Louise','Emily','Dawn','Sharon','Wendy','Helen','Samantha','Heather','Sheila','Beth','Rose','Cassandra','Laura','Angelina','Caroline','Helen','Karen','Pamela','Penelope','Lisa','Eliza','Beatrice','Fanny','Jennifer','Lucy','Fay','Amy','Margaret','Nancy','Sally','Sandra','Claire','Clare','Lauren','Tamara','Jenny','Trish','Patricia','Matilda','Tawny','Carmela','Susan','Kay','Janet','Deborah','Debbie','Stacey','Linda','Imogen','Ruth'];
var LAST_NAMES = ['Aceveda','Sanders','Grimm','Clark','Evans','Bryant','Madison','Jackson','Mackey','Rooney','Trump','Collins','Dickin','Loveday','Atkins','Luther','Walsch','Vessey','Osborne','Diaz','Sipowicz','Taylor','Jones','Smith','McCall','Neeson','Samson','Simpson','McMahon','Hardass','Compton','Clapson','Walker','Kiljoy','Cameron','Blair','Hawksbee','Galloway','Madden','Austin','Simmons','Medavoy','Lister','Rimmer','Bishop','Hogan','Duggan','Lawler','Brown','Keaton','Steiner','Combs','Carter','Bush','Nixon','Mathers','Schwarz','Foster','Robson','Manson','Pearce','Epton','Dearden','Mitchell','Mendoza','Sayers','Silva','Calhoun','Claudio','Malinov','Swanson','Meekin','Dickie','James','Zhmayev','Beattie','Milan','MacDonald','Wishnowski','Santos','Zimmermann','Lindley','Dones','Martins','Pedroso','Law','Corrigan','Wright','Kadir','Perry','Lopez','Horn','Hinkles','Johnson','Soprano','Drebin','Dufresne','Dante','Cena','Orton','Brooks','Michaels','Nash','Honda','Heyman','Delgado','McMahon','Chan','Ambrose','White','Lamar','McIntyre','Bryan','Stinson','Stanson','McCarthy','Clinton','Thatcher','Hitchens','Kaufman','Lawler','McQueen','Bronson','Manson','Tookey','Lector','Denker'];

// Pronoun swap table (POOMHHMDABP) — applied when gender > 0 (female).
var PRONOUNS = { 'He': 'She', 'he': 'she', 'His': 'Her', 'Him': 'Her', 'his': 'her',
  'him': 'her', 'Male': 'Female', 'male': 'female', 'Man': 'Woman', 'man': 'woman',
  'Guy': 'Girl', 'guy': 'girl', 'Boy': 'Girl', 'boy': 'girl', 'Son': 'Daughter',
  'son': 'daughter', 'Husband': 'Wife', 'husband': 'wife', 'Father': 'Mother',
  'father': 'mother', 'Dad': 'Mum', 'dad': 'mum' };

// ------------------------------------------------------------------ helpers
// NAEEIFNFBBO.PMEEFNOLAGF(min, max) — inclusive int random (Unity Range(min, max+1)).
// The C# also scales max by the global timescale when flag>0; the port takes the
// plain form — callers pass already-scaled bounds. rng is injectable for tests.
function randInt(min, max, rng) {
  var r = rng || Math.random;
  return Math.floor(r() * (max - min + 1)) + min;
}
function randRange(min, max, rng) { // Unity Random.Range(float, float)
  var r = rng || Math.random;
  return min + r() * (max - min);
}
// NAEEIFNFBBO.HCAHNIBLCMI(v, step) — round to the nearest multiple of step.
function roundTo(v, step) {
  if (!step || step <= 0) return Math.round(v);
  return Math.round(v / step) * step;
}
function clamp(v, lo, hi) { return v < lo ? lo : (v > hi ? hi : v); }
function lerp(a, b, t) { return a + (b - a) * t; }

// ------------------------------------------------------------------- schema
// Character.cs:7-143 — every field, with C# defaults. Arrays are 1-based where
// the C# is (stat[0]=health mirror, stat[1..6] the six stats; costume[1..3]).
// costume slots hold WECostume objects when the costume module is loaded,
// otherwise plain nulls (the character module never requires the costume one).
function createCharacter(id) {
  return {
    id: id || 0,
    player: 0,
    name: '',
    voice: 1,
    role: 1,            // 1 = wrestler; 2/3 = non-wrestler roles (see BENEBMIOFBD/FBIIPBMKAGK use)
    heel: 0,            // 0 = face, 1 = heel
    team: 0,
    teamName: '',
    music: 2,
    light: 0,
    prop: 0,
    pyro: 0,
    musicSpeed: 1,
    gender: 0,          // 0 = male, 1 = female
    height: 1,          // scale: 1.0 = 6ft 2in (see heightText)
    age: 18,
    headSize: 0,        // computed by headSizeFactor() when generated
    bodyMass: 0,        // -100..100
    muscleMass: 0,      // 0..100
    armMass: 0,         // -100..100
    legMass: 0,
    costume: [null, null, null, null], // [0] unused; [1..3] WECostume
    scar: new Array(17).fill(0),      // scar[1..16], <0 = present scar
    costumeChange: 1,
    stat: [0, 0, 0, 0, 0, 0, 0],      // [0]=health mirror, [1..6] stats
    oldStat: [0, 0, 0, 0, 0, 0, 0],
    newStat: [0, 0, 0, 0, 0, 0, 0],
    health: 100,
    spirit: 50,
    injury: 0,
    injuryTime: 0,
    dead: 0,
    absent: 0,
    worked: 0,
    news: 0,
    worth: 0,
    contract: 0,        // weeks remaining
    salary: 0,
    clause: 0,          // contract clause id, -6..9 (HJMNFNHBABO LKJAHIGCCIF/FKKCKHCBABH)
    fed: 1,
    oldFed: 0,
    experience: new Array(NO_FEDS + 1).fill(0),
    relationship: new Array(7).fill(0),
    negotiated: 0,
    agreement: 0,
    moveFront: new Array(17).fill(0),
    moveBack: new Array(9).fill(0),
    moveGround: new Array(7).fill(0),
    moveAttack: new Array(9).fill(0),
    moveCrush: new Array(9).fill(0),
    taunt: new Array(4).fill(0),
    tauntWave: 178,
    tauntHandshake: 0,
    stance: 0,
    location: 0,
    x: 0, y: 0, z: 0,
    platform: 0,
    seat: 0,
    anim: 0,
    promo: 0,
    promoVariable: 0,
    home: 0,
    angle: 0,
    toilet: 0,
    grudge: 0,
    possessive: 0,
    cuffed: 0
  };
}

var API = {
  enabled: true, // KILL SWITCH — mutating ops return {ok:false, reason:'disabled'}
  version: '1.0.0-we-port',
  STAT_NAMES: STAT_NAMES,
  NO_CHARS: NO_CHARS, NO_COSTUMES: NO_COSTUMES, NO_FEDS: NO_FEDS,
  SCHOOL_FED: SCHOOL_FED, FED_LIMIT: FED_LIMIT,
  STAT_MIN: STAT_MIN, STAT_MAX: STAT_MAX,
  WE_LATEST_VERSION: WE_LATEST_VERSION,
  REL: REL,
  DEFAULT_MOVES: DEFAULT_MOVES,
  create: createCharacter,
  randInt: randInt, randRange: randRange, roundTo: roundTo,

  // ---- KKONGLJPBAG: age including elapsed career years (careerMode: 0=exhibition,
  // 1=career, 2=booker; years = Progress.years). In exhibition, age is raw.
  ageNow: function (c, careerMode, years, yearsEnabled) {
    if (!c) return 0;
    if (careerMode > 0 && yearsEnabled !== false) return c.age + (years || 0);
    return c.age;
  },

  // ---- BKDJPJKGHMD: under-18 scale factor. 1 at 18+, (1 + age/18)/2 below.
  ageScale: function (c, careerMode, years) {
    var age = API.ageNow(c, careerMode, years);
    if (age < 18) return (1 + age / 18) / 2;
    return 1;
  },

  // ---- PIMDNGJLDLM: head-size factor. 1 at 18+; bigger heads for kids:
  // ((2 - age/18) + 1) / 2 below 18.
  headSizeFactor: function (c, careerMode, years) {
    var age = API.ageNow(c, careerMode, years);
    if (age < 18) return ((2 - age / 18) + 1) / 2;
    return 1;
  },

  // ---- FOOLOEEKEAJ: overall rating. Mean of stat[1..5]; with a focus stat
  // (1..5) that stat counts 4x and the divisor is 8. NOTE: stat[6] Attitude
  // is NOT part of the overall.
  overall: function (c, focusStat) {
    if (!c) return 0;
    var sum = 0;
    for (var i = 1; i <= 5; i++) {
      sum += c.stat[i];
      if (focusStat === i) sum += c.stat[i] * 3;
    }
    return focusStat > 0 ? sum / 8 : sum / 5;
  },

  // ---- CLDFPOBFKKK: weight in lbs from build.
  // 200*height, bodyMass<0 adds mass/2, bodyMass>0 adds mass*2, muscle adds
  // *0.85, armMass/5, female *0.75, * ageScale^2, *0.96 per scar[3..15].
  weightLbs: function (c, careerMode, years) {
    if (!c) return 0;
    var w = 200 * c.height;
    if (c.bodyMass < 0) w += c.bodyMass / 2;
    if (c.bodyMass > 0) w += c.bodyMass * 2;
    if (c.muscleMass > 0) w += c.muscleMass * 0.85;
    w += c.armMass / 5;
    if (c.gender === 1) w *= 0.75;
    var s = API.ageScale(c, careerMode, years);
    w *= s * s;
    for (var i = 3; i <= 15; i++) if (c.scar[i] < 0) w *= 0.96;
    return w;
  },

  // ---- LFEPPKMEOEM: "NNNlbs".
  weightText: function (c, careerMode, years) {
    return Math.round(API.weightLbs(c, careerMode, years)) + 'lbs';
  },

  // ---- PMOHCLPCHDC: width factor 1 + (bodyMass + muscleMass)/400.
  widthFactor: function (c) {
    if (!c) return 1;
    return 1 + (c.bodyMass + c.muscleMass) / 400;
  },

  // ---- DBAHDHJBCLN (both overloads): height scale -> "6ft 2in".
  // 1.0 scale = 6ft 2in; the -26/+12 arithmetic is verbatim.
  heightText: function (heightScale, careerMode, years, c) {
    var h = heightScale;
    if (c) h = c.height * API.ageScale(c, careerMode, years);
    var total = Math.round(h * 100);
    var ft = Math.floor((total - 26) / 12);
    var inches = total - (ft * 12 + 26);
    var text = ft + 'ft';
    if (inches > 0) text += ' ' + inches + 'in';
    return text;
  },

  // ---- MAFAKOFAFCG: voice pitch from build. 1/(height*ageScale), minus
  // the larger of bodyMass/muscleMass /1000, *0.975/0.95 for skin tones
  // (costume[1] skin type 1/2 — needs the costume module; pass skinType),
  // female: floor 1.0 then *1.1. Clamped 0.7..1.3.
  voicePitch: function (c, careerMode, years, skinType) {
    if (!c) return 1;
    var v = 1 / (c.height * API.ageScale(c, careerMode, years));
    v -= (c.muscleMass > c.bodyMass ? c.muscleMass : c.bodyMass) / 1000;
    if (skinType === 1) v *= 0.975;
    if (skinType === 2) v *= 0.95;
    if (c.gender > 0) {
      if (v < 1) v = 1;
      v *= 1.1;
    }
    return clamp(v, 0.7, 1.3);
  },

  // ---- LLJKACBKKJM: clamp stats into range. Health 0..100; stats 50..99.
  // (The fraud-char exception — stat[1]=110 for Characters.fraud — is a
  // roster-data quirk; pass fraudId to reproduce it.)
  clampStats: function (c, fraudId) {
    if (!c) return { ok: false, reason: 'bad-args' };
    c.health = clamp(c.health, 0, HEALTH_MAX);
    c.oldStat[0] = clamp(c.oldStat[0], 0, HEALTH_MAX);
    c.newStat[0] = clamp(c.newStat[0], 0, HEALTH_MAX);
    for (var i = 1; i <= 6; i++) {
      c.stat[i] = clamp(c.stat[i], STAT_MIN, STAT_MAX);
      c.oldStat[i] = clamp(c.oldStat[i], STAT_MIN, STAT_MAX);
      c.newStat[i] = clamp(c.newStat[i], STAT_MIN, STAT_MAX);
    }
    if (fraudId && c.id === fraudId) {
      c.stat[1] = 110; c.oldStat[1] = 110; c.newStat[1] = 110;
    }
    return { ok: true };
  },

  // ---- IHKBFBKBGIB: snapshot current stats into oldStat (stat[0]=health).
  snapshotStats: function (c) {
    if (!c) return { ok: false, reason: 'bad-args' };
    c.stat[0] = c.health;
    c.oldStat[0] = c.stat[0];
    for (var i = 1; i <= 6; i++) c.oldStat[i] = c.stat[i];
    return { ok: true };
  },

  // ---- DHJJAFGEJML: snapshot current stats into newStat.
  snapshotNewStats: function (c) {
    if (!c) return { ok: false, reason: 'bad-args' };
    c.stat[0] = c.health;
    c.newStat[0] = c.stat[0];
    for (var i = 1; i <= 6; i++) c.newStat[i] = c.stat[i];
    return { ok: true };
  },

  // ---- IMMIIDECGCF: change one stat by delta (career modes only in C#;
  // the port applies it whenever enabled — the caller owns mode gating).
  // Stat 6 (Attitude) gains diminish: *(150-stat)/100 when delta>0.
  // Clamped 50..99. Returns {ok, before, after}.
  changeStat: function (c, statIndex, delta) {
    try {
      if (!API.enabled) return { ok: false, reason: 'disabled' };
      if (!c || statIndex < 1 || statIndex > 6 || !isFinite(delta)) return { ok: false, reason: 'bad-args' };
      var before = Math.round(c.stat[statIndex]);
      var d = delta;
      if (statIndex === 6 && d > 0) d *= (150 - c.stat[6]) / 100;
      c.stat[statIndex] = clamp(c.stat[statIndex] + d, STAT_MIN, STAT_MAX);
      return { ok: true, stat: statIndex, before: before, after: Math.round(c.stat[statIndex]) };
    } catch (e) { return { ok: false, reason: 'change-stat-failed', error: String(e && e.message || e) }; }
  },

  // ---- LMGDMDBABAJ: training effectiveness for a stat:
  // (110-stat)/2500, *38/age at age 40+.
  trainingEffectiveness: function (c, statIndex, careerMode, years) {
    if (!c || statIndex < 1 || statIndex > 6) return 0;
    var eff = (110 - c.stat[statIndex]) / 2500;
    var age = API.ageNow(c, careerMode, years);
    if (age >= 40) eff *= 38 / age;
    return eff;
  },

  // ---- CGCGAAFNCED: change body composition (fat delta, muscle delta).
  // Both deltas are *1.5 in C# (times the global timescale, 1 by default).
  // bodyMass -100..100, muscleMass 0..100, armMass moves by the mean delta.
  changeBody: function (c, fatDelta, muscleDelta, timeScale) {
    try {
      if (!API.enabled) return { ok: false, reason: 'disabled' };
      if (!c) return { ok: false, reason: 'bad-args' };
      var ts = (timeScale == null ? 1 : timeScale);
      var fat = fatDelta * ts * 1.5;
      var mus = muscleDelta * ts * 1.5;
      var beforeW = Math.round(API.weightLbs(c));
      c.bodyMass = clamp(c.bodyMass + fat, -100, 100);
      c.muscleMass = clamp(c.muscleMass + mus, 0, 100);
      c.armMass = clamp(c.armMass + (fat + mus) / 2, -100, 100);
      return { ok: true, beforeLbs: beforeW, afterLbs: Math.round(API.weightLbs(c)) };
    } catch (e) { return { ok: false, reason: 'change-body-failed', error: String(e && e.message || e) }; }
  },

  // ---- FEPCOMKLPLD: change spirit. |delta|>=50 is special: -50+ halves
  // spirit, +50+ lerps halfway to 100; smaller deltas add directly.
  // (Live-match spirit sync lines dropped — no match engine here.)
  changeSpirit: function (c, delta) {
    try {
      if (!API.enabled) return { ok: false, reason: 'disabled' };
      if (!c || !isFinite(delta)) return { ok: false, reason: 'bad-args' };
      if (delta <= -50) c.spirit /= 2;
      else if (delta >= 50) c.spirit = lerp(c.spirit, 100, 0.5);
      else c.spirit += delta;
      return { ok: true, spirit: c.spirit };
    } catch (e) { return { ok: false, reason: 'change-spirit-failed', error: String(e && e.message || e) }; }
  },

  // ---- PCDGNPANFBI (out-of-match half): train one stat (2..5) by an
  // intensity factor. Health -0.4*factor, spirit +0.04*factor; the trained
  // stat gains trainingEffectiveness*factor; stat 6 gains a share
  // ((110-stat6)/125); body changes per stat (2: bulk up, 3: reshape,
  // 4/5: slim down); other stats 2..5 decay by eff*(stat/800) each.
  // The live-match half (stamina drain, spirit UI) is NOT ported.
  train: function (c, statIndex, intensity, rng) {
    try {
      if (!API.enabled) return { ok: false, reason: 'disabled' };
      if (!c || statIndex < 2 || statIndex > 5) return { ok: false, reason: 'bad-args' };
      var f = (intensity == null ? 1 : intensity);
      var before = c.stat.slice();
      c.health -= 0.4 * f;
      c.spirit += 0.04 * f;
      var gain = API.trainingEffectiveness(c, statIndex) * f;
      c.stat[statIndex] += gain;
      c.stat[6] += gain * ((110 - c.stat[6]) / 125);
      if (statIndex === 2) API.changeBody(c, randRange(0, gain * 2, rng) / 1.5, (gain * 2) / 1.5);
      if (statIndex === 3) API.changeBody(c, randRange(-gain, gain, rng) / 1.5, randRange(-gain, gain, rng) / 1.5);
      if (statIndex === 4 || statIndex === 5) API.changeBody(c, -gain / 1.5, -randRange(0, gain, rng) / 1.5);
      for (var i = 2; i <= 5; i++) {
        if (i === statIndex) continue;
        c.stat[i] -= gain * (c.stat[i] / 800);
      }
      API.clampStats(c);
      return { ok: true, stat: statIndex, gain: gain, before: before, after: c.stat.slice() };
    } catch (e) { return { ok: false, reason: 'train-failed', error: String(e && e.message || e) }; }
  },

  // ---- JPLFPBALEKI: apply an injury. injuryTime 1..5 wks (x2 if severity
  // >1; 8..12 wks if severity>=10 — a career-threatening injury that also
  // bumps Popularity 1..5 and crushes stats 2..5 toward 50 by 75%).
  // Otherwise stats 2..5 lose 1..5 * severity each, with extra hits by
  // injury zone (legs: stat 2; upper body: stat 4). newStat[0] = 0.
  applyInjury: function (c, injuryId, severity, rng) {
    try {
      if (!API.enabled) return { ok: false, reason: 'disabled' };
      if (!c || !injuryId) return { ok: false, reason: 'bad-args' };
      var sev = (severity == null ? 1 : severity);
      c.injury = injuryId;
      c.injuryTime = randInt(1, 5, rng);
      if (sev > 1) c.injuryTime *= 2;
      c.newStat[6] -= randInt(0, 5, rng);
      if (sev > 1) c.newStat[6] -= randInt(0, 5, rng);
      if (sev >= 10) {
        c.injuryTime = randInt(8, 12, rng);
        c.newStat[1] += randInt(1, 5, rng);
        for (var i = 2; i <= 5; i++) c.newStat[i] = lerp(50, c.newStat[i], 0.25);
      } else {
        for (var j = 2; j <= 5; j++) c.newStat[j] -= randInt(1, 5, rng) * sev;
        if (injuryId === 2 || (injuryId >= 8 && injuryId <= 13) || (injuryId >= 24 && injuryId <= 28)) {
          c.newStat[2] -= randInt(1, 5, rng) * sev;
        }
        if (injuryId === 1 || (injuryId >= 4 && injuryId <= 7) || (injuryId >= 14 && injuryId <= 15)) {
          c.newStat[4] -= randInt(1, 5, rng) * sev;
        }
      }
      c.newStat[0] = 0;
      return { ok: true, injury: injuryId, injuryTime: c.injuryTime };
    } catch (e) { return { ok: false, reason: 'injury-failed', error: String(e && e.message || e) }; }
  },

  // ---- LHHLFJJGHBB: limb id -> "Right Thigh" / "Left Foot" / "Head".
  limbName: function (limbId, withSide) {
    var name = LIMB_NAMES[limbId] || ('Limb ' + limbId);
    if (withSide !== false) {
      if (RIGHT_LIMBS[limbId]) name = 'Right ' + name;
      if (LEFT_LIMBS[limbId]) name = 'Left ' + name;
    }
    return name;
  },

  // ---- MBAJGNCDJBA: injury id -> body-part name (1..16 limbs, 21..30 map, else Body).
  injuryName: function (injuryId, c) {
    var id = injuryId || (c ? c.injury : 0);
    if (id >= 1 && id <= 16) return API.limbName(id, false);
    return INJURY_NAMES[id] || 'Body';
  },

  // ---- HCCDIJGDKCJ: count of scars (scar[1..16] < 0).
  scarCount: function (c) {
    if (!c) return 0;
    var n = 0;
    for (var i = 1; i <= 16; i++) if (c.scar[i] < 0) n++;
    return n;
  },

  // ---- HLCNDKJOKPN: first name (which=0) or last name (which=1).
  namePart: function (c, which) {
    if (!c || !c.name) return '';
    var parts = c.name.split(' ');
    return which === 1 ? parts[parts.length - 1] : parts[0];
  },

  // ---- POOMHHMDABP: gendered word swap for female characters.
  pronoun: function (c, word) {
    if (!c || c.gender <= 0) return word;
    return PRONOUNS[word] || word;
  },

  // ---- BEMDBFHJFAB: display name for a (tag) team. partnerId 0 = solo name;
  // a named teamName on either side wins; long "A & B" names fall back to
  // first names, then last names if the first names collide. 30-char limit.
  teamDisplayName: function (c, partner, partnerId, shorten) {
    if (!c) return '';
    var text = c.name;
    if (partnerId && partnerId !== c.id) {
      text = c.name + "'s Team";
      if (partnerId > 0 && partner) {
        text = c.name + ' & ' + partner.name;
        if (text.length >= 30 && shorten !== false) {
          text = API.namePart(c, 0) + ' & ' + API.namePart(partner, 0);
          if (API.namePart(c, 0) === API.namePart(partner, 0)) {
            text = API.namePart(c, 1) + ' & ' + API.namePart(partner, 1);
          }
        }
      }
      var pid = Math.abs(partnerId);
      if (partner && partner.teamName) text = partner.teamName;
      if (c.teamName) text = c.teamName;
      void pid;
    }
    return text;
  },

  // ---- GOJPNIJDBJO: how this character addresses another: first name if
  // friends, last name if enemies, full name otherwise. Needs a roster
  // lookup for the relationship value — pass relValue directly (-1/0/1/69).
  addressName: function (c, otherId, relValue) {
    if (!c) return '';
    if (otherId > 0 && otherId !== c.id) {
      if (relValue > 0) return API.namePart(c, 0);
      if (relValue < 0) return API.namePart(c, 1);
    }
    return c.name;
  },

  // ---- HIJCAIAJJGJ: generate a random name. 50/50: remix first+last names
  // from existing roster members of the same gender, or pick from the
  // built-in pools. Rejects names already on the roster (100 tries).
  // roster: array of {name, gender} (1-based ids optional); rng injectable.
  generateName: function (gender, roster, rng) {
    var text = 'Character 0';
    var tries = 0, unique = 0;
    roster = roster || [];
    function nameTaken(n) {
      for (var i = 0; i < roster.length; i++) if (roster[i] && roster[i].name === n) return true;
      return false;
    }
    function randomSameGender() {
      var pool = roster.filter(function (r) { return r && r.gender === gender; });
      if (!pool.length) return null;
      return pool[randInt(0, pool.length - 1, rng)];
    }
    do {
      tries++;
      unique = 1;
      var first = '', last = '';
      if (randInt(0, 1, rng) === 0) {
        var a = randomSameGender(), b = randomSameGender();
        if (a && b) {
          first = a.name.split(' ')[0];
          var bp = b.name.split(' ');
          last = bp[bp.length - 1];
        }
      }
      if (!first || !last) {
        first = gender === 1
          ? FEMALE_FIRST[randInt(0, FEMALE_FIRST.length - 1, rng)]
          : MALE_FIRST[randInt(0, MALE_FIRST.length - 1, rng)];
        last = LAST_NAMES[randInt(0, LAST_NAMES.length - 1, rng)];
      }
      text = first + ' ' + last;
      if (nameTaken(text)) unique = 0;
    } while (tries < 100 && unique === 0);
    return text;
  },

  // ---- FCLMBNCBFLE: relationship value vs another char: 1 = friend,
  // -1 = enemy, 0 = neutral, 69 = romantic (both genders differ, both 16+
  // and <16 years apart, or both 10+ and the same age — only when the
  // romance flag is on). scope 1 = in-ring slots (1..4), 0 = out slots (5..6).
  // A grudge either way forces -1.
  relationshipValue: function (c, other, scope, romanceOn) {
    if (!c || !other) return 0;
    var val = 0;
    for (var i = 1; i <= 6; i++) {
      var check = 1;
      if (scope > 0) { if (i >= 5) check = 0; }
      else if (i <= 4) check = 0;
      if (!check) continue;
      if (i <= 3 || i === 5) {
        if (c.relationship[i] === other.id || other.relationship[i] === c.id) val = 1;
      } else {
        if (c.relationship[i] === other.id || other.relationship[i] === c.id) val = -1;
      }
    }
    if (romanceOn && val > 0 && c.gender !== other.gender &&
        ((c.age >= 16 && other.age >= 16 && Math.abs(c.age - other.age) < 16) ||
         (c.age >= 10 && other.age >= 10 && c.age === other.age))) {
      val = 69;
    }
    if (c.grudge === other.id || other.grudge === c.id) val = -1;
    return val;
  },

  // ---- NIJHIIEIBHI: count of friends (dir>0) or enemies (dir<0) on the roster.
  countRelationships: function (c, roster, dir, scope, romanceOn) {
    if (!c || !roster) return 0;
    var n = 0;
    for (var i = 0; i < roster.length; i++) {
      var o = roster[i];
      if (!o || o.id === c.id) continue;
      var v = API.relationshipValue(c, o, scope === undefined ? 1 : scope, romanceOn);
      if (dir > 0 && v > 0) n++;
      if (dir < 0 && v < 0) n++;
    }
    return n;
  },

  // ---- DADEOGCFAAN: set a relationship. sign: +1 friend, -1 enemy, 0 clear.
  // scope 1 = in-ring slots (3 friend / 4 enemy); scope 0 = out slots (5/6).
  // Mirrors onto the other character. Setting a friend clears the enemy
  // slot (and vice versa); setting an enemy clears slots 1..3 and any
  // shared teamName; clearing wipes all slots for that pair. A non-negative
  // sign also clears grudges both ways. (Career-mode promo side effects
  // live in the progress module, not here.)
  setRelationship: function (c, other, sign, scope) {
    try {
      if (!API.enabled) return { ok: false, reason: 'disabled' };
      if (!c || !other) return { ok: false, reason: 'bad-args' };
      var friendSlot = scope === 0 ? 5 : 3;
      var enemySlot = scope === 0 ? 6 : 4;
      if (sign > 0) {
        c.relationship[friendSlot] = other.id;
        other.relationship[friendSlot] = c.id;
        if (c.relationship[enemySlot] === other.id) c.relationship[enemySlot] = 0;
        if (other.relationship[enemySlot] === c.id) other.relationship[enemySlot] = 0;
      }
      if (sign < 0) {
        c.relationship[enemySlot] = other.id;
        other.relationship[enemySlot] = c.id;
        if (scope !== 0) {
          for (var i = 1; i <= 3; i++) {
            if (c.relationship[i] === other.id) c.relationship[i] = 0;
            if (other.relationship[i] === c.id) other.relationship[i] = 0;
          }
          if (c.teamName && c.teamName === other.teamName) {
            c.teamName = ''; other.teamName = '';
          }
        } else {
          if (c.relationship[5] === other.id) c.relationship[5] = 0;
          if (other.relationship[5] === c.id) other.relationship[5] = 0;
        }
      }
      if (sign === 0) {
        var lo = scope === 0 ? 5 : 1, hi = scope === 0 ? 6 : 4;
        for (var j = lo; j <= hi; j++) {
          if (c.relationship[j] === other.id) c.relationship[j] = 0;
          if (other.relationship[j] === c.id) other.relationship[j] = 0;
        }
      }
      if (sign >= 0 && scope !== 0) {
        if (c.grudge === other.id) c.grudge = 0;
        if (other.grudge === c.id) other.grudge = 0;
      }
      return { ok: true, sign: sign, scope: scope === 0 ? 0 : 1 };
    } catch (e) { return { ok: false, reason: 'relationship-failed', error: String(e && e.message || e) }; }
  },

  // ---- HFGNBFPAALM: reconcile relationship slots (fill gaps from each other).
  reconcileRelationships: function (c, rosterById) {
    if (!c) return { ok: false, reason: 'bad-args' };
    function get(id) { return rosterById ? rosterById[id] : null; }
    if (c.relationship[1] > 0 && c.relationship[3] === 0) c.relationship[3] = c.relationship[1];
    var p1 = get(c.relationship[1]);
    if (p1) {
      if (p1.relationship[3] === 0) p1.relationship[3] = c.id;
      if (p1.relationship[5] === 0) p1.relationship[5] = c.id;
    }
    if (c.relationship[2] > 0 && c.relationship[3] === 0) c.relationship[3] = c.relationship[2];
    if (c.relationship[5] > 0 && c.relationship[3] === 0) c.relationship[3] = c.relationship[5];
    if (c.relationship[3] > 0 && c.relationship[5] === 0) c.relationship[5] = c.relationship[3];
    if (c.relationship[6] > 0 && c.relationship[4] === 0) c.relationship[4] = c.relationship[6];
    if (c.relationship[4] > 0 && c.relationship[6] === 0) c.relationship[6] = c.relationship[4];
    return { ok: true };
  },

  // ---- OKLCBJCGAPJ: attitude score vs another char: 2 friend, -2 enemy,
  // else +1 if same alignment (both face/heel wrestlers), -1 if opposite, 0.
  attitudeTo: function (c, other, scope, romanceOn) {
    if (!c || !other) return 0;
    var v = API.relationshipValue(c, other, scope === undefined ? 1 : scope, romanceOn);
    if (v === 0 && c.role === 1 && other.role === 1) return c.heel === other.heel ? 1 : -1;
    if (v > 0) return 2;
    if (v < 0) return -2;
    return 0;
  },

  // ---- MIODHDMJILJ: form a partnership (relationship[1]) with another char:
  // befriend if no friend set, clear enemy slots, adopt their alignment.
  formPartnership: function (c, other) {
    try {
      if (!API.enabled) return { ok: false, reason: 'disabled' };
      if (!c || !other) return { ok: false, reason: 'bad-args' };
      if (c.relationship[3] === 0) API.setRelationship(c, other, 1, 1);
      if (c.relationship[4] === other.id) c.relationship[4] = 0;
      if (other.relationship[4] === c.id) other.relationship[4] = 0;
      c.heel = other.heel;
      c.relationship[1] = other.id;
      other.relationship[3] = c.id;
      return { ok: true, partner: other.id };
    } catch (e) { return { ok: false, reason: 'partnership-failed', error: String(e && e.message || e) }; }
  },

  // ---- EPBEIEDHBOG: form a tag team (relationship[2] both ways).
  formTagTeam: function (c, other) {
    try {
      if (!API.enabled) return { ok: false, reason: 'disabled' };
      if (!c || !other) return { ok: false, reason: 'bad-args' };
      if (c.relationship[3] === 0) API.setRelationship(c, other, 1, 1);
      if (c.relationship[4] === other.id) c.relationship[4] = 0;
      if (other.relationship[4] === c.id) other.relationship[4] = 0;
      c.heel = other.heel;
      c.relationship[2] = other.id;
      other.relationship[2] = c.id;
      return { ok: true, teammate: other.id };
    } catch (e) { return { ok: false, reason: 'tag-team-failed', error: String(e && e.message || e) }; }
  },

  // ---- EINPCPHAGNN / BMEDNFEKBDA: break a partnership / tag team.
  breakPartnership: function (c, rosterById) {
    try {
      if (!API.enabled) return { ok: false, reason: 'disabled' };
      if (!c) return { ok: false, reason: 'bad-args' };
      var p = rosterById ? rosterById[c.relationship[1]] : null;
      if (p && p.relationship[1] === c.id) p.relationship[1] = 0;
      c.relationship[1] = 0;
      return { ok: true };
    } catch (e) { return { ok: false, reason: 'break-partnership-failed', error: String(e && e.message || e) }; }
  },
  breakTagTeam: function (c, rosterById) {
    try {
      if (!API.enabled) return { ok: false, reason: 'disabled' };
      if (!c) return { ok: false, reason: 'bad-args' };
      var t = rosterById ? rosterById[c.relationship[2]] : null;
      if (t && t.relationship[2] === c.id) {
        t.relationship[2] = 0;
        t.teamName = '';
      }
      c.teamName = '';
      c.relationship[2] = 0;
      return { ok: true };
    } catch (e) { return { ok: false, reason: 'break-tag-failed', error: String(e && e.message || e) }; }
  },

  // ---- MFICBPFFDLC: risk a heel/face turn against another char (turnChance
  // 0 = always when allowed). Turns them into enemies; if alignments match,
  // a coin flip (or booker mode) flips them: other -> face, self -> heel.
  // Pass targetId<=0 to set alignment directly (|id|).
  riskTurn: function (c, other, turnChance, careerMode, rng) {
    try {
      if (!API.enabled) return { ok: false, reason: 'disabled' };
      if (!c) return { ok: false, reason: 'bad-args' };
      if (other) {
        if (randInt(0, turnChance || 0, rng) === 0 || careerMode === 2 ||
            c.relationship[4] + other.relationship[4] === 0) {
          API.setRelationship(c, other, -1, 1);
          if (other.heel === c.heel && (randInt(0, 1, rng) === 0 || careerMode === 2)) {
            other.heel = 0;
            c.heel = 1;
            return { ok: true, turned: true };
          }
          return { ok: true, turned: false, enemies: true };
        }
        return { ok: true, turned: false, enemies: false };
      }
      return { ok: false, reason: 'bad-args' };
    } catch (e) { return { ok: false, reason: 'turn-failed', error: String(e && e.message || e) }; }
  },
  setAlignment: function (c, heel) {
    if (!c) return { ok: false, reason: 'bad-args' };
    c.heel = heel ? 1 : 0;
    return { ok: true, heel: c.heel };
  },

  // ---- FBIIPBMKAGK: title held (0 = none, 1 = world, 2 = secondary,
  // 3 = cruiserweight/women's, 4 = tag). fedChamps: fedData[fed].champ[title][1].
  // With a title arg, only that title counts.
  titleHeld: function (c, fedChamps, title) {
    if (!c || c.id <= 0 || c.fed <= 0 || c.fed >= NO_FEDS || !fedChamps) return 0;
    var result = 0;
    var t = title || 0;
    if ((t >= 4 || t === 0) && (c.id === fedChamps[4] || c.id === fedChamps[5])) result = 4;
    if ((t === 3 || t === 0) && c.id === fedChamps[3]) result = 3;
    if ((t === 2 || t === 0) && c.id === fedChamps[2]) result = 2;
    if ((t === 1 || t === 0) && c.id === fedChamps[1]) result = 1;
    return result;
  },

  // ---- EFONNLJEMGB: title reign count for a fed+title (champ[title][2..10]
  // holds past holders; the count is the slot index). progressTitles is the
  // career-mode override for the player character.
  titleReigns: function (c, fed, title, champSlots, progressTitles) {
    var result = 0;
    if (champSlots) {
      for (var i = 2; i <= 10; i++) if (champSlots[i] === c.id) result = i;
    }
    if (progressTitles && progressTitles[fed] && progressTitles[fed][title] > 1) {
      result = progressTitles[fed][title];
    }
    return result;
  },

  // ---- BENEBMIOFBD: title eligibility. Title 1: women under 6'2" with no
  // mass can't hold it. Title 3: men can't hold it if the belt is a women's
  // belt (name starts Women/Diva or is "Female"), or if 6'2"+ / too heavy.
  titleEligible: function (c, title, beltName3) {
    if (!c) return false;
    if (title === 1 && c.gender > 0 && c.height < 1 && c.bodyMass <= 0) return false;
    if (title === 3 && c.gender === 0) {
      var name = beltName3 || '';
      if (name.length >= 5 && (name.substr(0, 5) === 'Women' || name.substr(0, 4) === 'Diva' || name === 'Female')) return false;
      if (c.height >= 1 || c.bodyMass + c.muscleMass > (1 - c.height) * 100) return false;
    }
    return true;
  },

  // ---- BKKEKEGBAGJ: market worth. Base = overall(focus Popularity) - 40,
  // floored at 15, then cubed-ish: v*v*(v/15). School halves it, fed 10
  // *1.5, injury *0.75, titles *1.5/1.25/1.1, fed booker (not the player
  // booker) *2. Floor 100, rounded to the nearest 100.
  worth: function (c, opts) {
    if (!c) return 100;
    opts = opts || {};
    var v = API.overall(c, 1) - 40;
    if (v < 15) v = 15;
    var w = v * v * (v / 15);
    if (c.fed === SCHOOL_FED) w /= 2;
    if (c.fed === 10) w *= 1.5;
    if (c.injury !== 0) w *= 0.75;
    var title = opts.titleHeld || 0;
    if (title === 1) w *= 1.5;
    else if (title === 2) w *= 1.25;
    else if (title >= 3) w *= 1.1;
    if (opts.isFedBooker && !opts.isPlayerBooker) w *= 2;
    if (w < 100) w = 100;
    return roundTo(Math.round(w), 100);
  },

  // ---- GPKKLIIIENE: generate a fresh contract. worth/salary each get an
  // independent +/-10% roll; contract 4..48 weeks (0 if unsigned/school/
  // free agent); clause random -6..9 (caller validates via clauseValid);
  // clauses 6..8 have a 50% chance of being dropped; salary rounded to 100.
  // School members (non-booker): salary 0, contract 0, clause 1.
  generateContract: function (c, opts, rng) {
    try {
      if (!API.enabled) return { ok: false, reason: 'disabled' };
      if (!c) return { ok: false, reason: 'bad-args' };
      opts = opts || {};
      c.worth = API.worth(c, opts);
      c.worth = Math.round(c.worth * randRange(0.9, 1.1, rng));
      c.salary = Math.round(c.worth * randRange(0.9, 1.1, rng));
      c.contract = randInt(4, 48, rng);
      if (opts.unsigned || c.fed === 0 ||
          (c.fed >= SCHOOL_FED && !opts.isFedBooker) || c.fed === NO_FEDS) {
        c.contract = 0;
      }
      c.clause = randInt(-6, 9, rng);
      if (c.clause > 0 && opts.clauseValid && !opts.clauseValid(c, c.fed, c.clause)) c.clause = 0;
      if (c.clause >= 6 && c.clause <= 8 && randInt(0, 1, rng) === 0) c.clause = 0;
      c.salary = roundTo(c.salary, 100);
      if (c.fed === SCHOOL_FED && !opts.isFedBooker) {
        c.salary = 0; c.contract = 0; c.clause = 1;
      }
      return { ok: true, worth: c.worth, salary: c.salary, contract: c.contract, clause: c.clause };
    } catch (e) { return { ok: false, reason: 'contract-failed', error: String(e && e.message || e) }; }
  },

  // ---- FHBNGJAFCAC: a fee/fine off the worth: worth * rand(0.75,1.25) *
  // factor, rounded to 10, min 100.
  feeFromWorth: function (c, factor, rng) {
    if (!c) return 100;
    var n = Math.round(c.worth * randRange(0.75, 1.25, rng));
    n = Math.round(n * (factor == null ? 0.5 : factor));
    n = roundTo(n, 10);
    return n < 100 ? 100 : n;
  },

  // ---- BCNLCNBOHAG: edit cost vs the template character (char 0): +5 per
  // changed texture/shape/flesh slot per costume (slot 3 hair = +245 extra;
  // face shapes 17/18 +5 extra; slots 28/31 +20 extra; shapes 10/13 exempt),
  // +1000 music, +100 light, +100 pyro, + prop price. template: the char-0
  // costumes to compare against; propPrice: price of the prop item.
  editCost: function (c, template, propPrice) {
    if (!c || !template) return 0;
    var cost = 0;
    for (var i = 1; i <= NO_COSTUMES; i++) {
      var a = c.costume[i], b = template.costume[i];
      if (!a || !b) continue;
      for (var j = 1; j <= 33; j++) {
        if (a.texture[j] !== b.texture[j]) {
          cost += 5;
          if (j === 3) cost += 245;
        }
        if (a.shape[j] !== 0 && a.shape[j] !== b.shape[j] && j !== 10 && j !== 13) {
          cost += 5;
          if (j === 3) cost += 245;
          if (j === 17 || j === 18) cost += 5;
          if (j === 28 || j === 31) cost += 20;
        }
        if (a.flesh[j] !== b.flesh[j]) cost += 5;
      }
    }
    if (c.music !== 0 && c.music !== template.music) cost += 1000;
    if (c.light !== 0 && c.light !== template.light) cost += 100;
    if (c.pyro !== 0 && c.pyro !== template.pyro) cost += 100;
    if (c.prop !== 0 && c.prop !== template.prop) cost += (propPrice || 0);
    return cost;
  },

  // ---- HLCNIAPDBLG: install the default moveset (fresh character).
  defaultMoves: function (c, rng) {
    if (!c) return { ok: false, reason: 'bad-args' };
    c.moveFront = DEFAULT_MOVES.front.slice();
    c.moveBack = DEFAULT_MOVES.back.slice();
    c.moveGround = DEFAULT_MOVES.ground.slice();
    c.moveAttack = DEFAULT_MOVES.attack.slice();
    var crush = randInt(1201, 1205, rng);
    c.moveCrush = [0, crush, crush, 1213, 1213, 1352, 1311, 1352, 1352];
    return { ok: true };
  },

  // ---- OPGJPHFIOEN / KCFGMALGOJI / DOIDHMGAHBL: copy move sets + taunts.
  copyMoves: function (c, src) {
    if (!c || !src) return { ok: false, reason: 'bad-args' };
    c.moveFront = src.moveFront.slice();
    c.moveBack = src.moveBack.slice();
    c.moveGround = src.moveGround.slice();
    return { ok: true };
  },
  copyAttacks: function (c, src) {
    if (!c || !src) return { ok: false, reason: 'bad-args' };
    c.moveAttack = src.moveAttack.slice();
    c.moveCrush = src.moveCrush.slice();
    return { ok: true };
  },
  copyTaunts: function (c, src) {
    if (!c || !src) return { ok: false, reason: 'bad-args' };
    c.taunt = src.taunt.slice();
    c.stance = src.stance;
    return { ok: true };
  },
  copyEntrance: function (c, src) { // DPGPCEHJJCC: music/lights/pyro
    if (!c || !src) return { ok: false, reason: 'bad-args' };
    c.music = src.music;
    c.musicSpeed = src.musicSpeed;
    c.light = src.light;
    c.pyro = src.pyro;
    return { ok: true };
  },

  // ---- GNKFAMLICHJ: copy a build (gender/age/height/masses + optionally
  // costumes + stats 2..5 in exhibition). headSize/voice are recomputed.
  copyBuild: function (c, src, copyCostumes, copyStats, costumeCopyFn) {
    if (!c || !src) return { ok: false, reason: 'bad-args' };
    if (copyCostumes && costumeCopyFn) {
      for (var i = 1; i <= NO_COSTUMES; i++) costumeCopyFn(c.costume[i], src.costume[i], -1);
    }
    c.gender = src.gender;
    c.age = src.age;
    c.height = src.height;
    c.headSize = API.headSizeFactor(c);
    c.bodyMass = src.bodyMass;
    c.muscleMass = src.muscleMass;
    c.armMass = src.armMass;
    c.legMass = src.legMass;
    c.voice = API.voicePitch(c);
    if (copyStats) {
      for (var j = 2; j <= 5; j++) c.stat[j] = src.stat[j];
    }
    return { ok: true };
  },

  // ---- ICBIMCKOOFL: total experience across all feds.
  totalExperience: function (c) {
    if (!c) return 0;
    var n = 0;
    for (var i = 1; i <= NO_FEDS; i++) n += c.experience[i] || 0;
    return n;
  },

  // ---- ICICHIAODHL: highest-paid other member of the fed (roster: fed members).
  highestPaidPeer: function (c, fedMembers) {
    if (!c || !fedMembers) return 0;
    var best = c.salary, result = 0;
    for (var i = 0; i < fedMembers.length; i++) {
      var m = fedMembers[i];
      if (m && m.salary > best && m.absent === 0 && m.fed === c.fed) {
        result = m.id;
        best = m.salary;
      }
    }
    return result;
  },

  // ---- EMADICAHCBN: pick a random char of the same gender (sameGender=1)
  // from another fed. roster: full roster array.
  randomPeer: function (c, roster, sameGender, rng) {
    if (!c || !roster || !roster.length) return 0;
    var num = 0, tries = 0, ok = 0;
    do {
      num = randInt(1, roster.length - 1, rng);
      ok = 1;
      tries++;
      var o = roster[num];
      if (!o) { ok = 0; continue; }
      if (sameGender && o.gender !== c.gender) ok = 0;
      if (num === c.id || o.fed === c.fed) ok = 0;
    } while (tries < 1000 && ok === 0);
    return num;
  },

  // ---- DJMELGAHFHF: pick a random sparring/interaction partner: a random
  // char, or (25% per slot 1..3) a relationship; never self, never the
  // player star, never unsigned/dead. roster: full roster; starId: player.
  randomInteractionPartner: function (c, roster, starId, rng) {
    if (!c || !roster) return 0;
    var num = 0, ok = 0;
    do {
      num = randInt(1, roster.length - 1, rng);
      var slot = randInt(0, 3, rng);
      if (slot > 0 && c.relationship[slot] > 0) num = c.relationship[slot];
      var o = roster[num];
      ok = 1;
      if (!o || num === c.id || num === starId) ok = 0;
      if (o && (o.fed === 0 || o.dead !== 0)) ok = 0;
    } while (ok === 0);
    return num;
  },

  // ---- BBCGJHJLNNL: pick a boast topic (1..10) where this char beats the
  // other: 1..6 = a stat, 7 = all stats, 8 = older, 9 = younger, 10 = taller.
  // 0 = nothing to boast about (after 10 failed tries it may return 0).
  boastTopic: function (c, other, rng) {
    if (!c || !other) return 0;
    var num = 0, ok = 0, tries = 0;
    do {
      num = randInt(1, 10, rng);
      if (tries > 10) num = randInt(0, 10, rng);
      tries++;
      ok = 1;
      if (num >= 1 && num <= 6 && c.stat[num] <= other.stat[num]) ok = 0;
      if (num === 7) {
        for (var i = 1; i <= 6; i++) if (c.stat[i] <= other.stat[i]) ok = 0;
      }
      if (num === 8 && c.age <= other.age) ok = 0;
      if (num === 9 && c.age >= other.age) ok = 0;
      if (num === 10 && c.height <= other.height) ok = 0;
    } while (num > 0 && ok === 0);
    return num;
  },

  // ---- JFNEBOIEIFE: sanitize a loaded character: spirit 0 -> 50, drop
  // out-of-range relationships, drop an invalid prop, teamName null -> '',
  // tauntWave 0 -> 178. propValid(id): the item-table check.
  sanitize: function (c, propValid) {
    if (!c) return { ok: false, reason: 'bad-args' };
    if (c.spirit === 0) c.spirit = 50;
    for (var i = 1; i <= 6; i++) {
      if (c.relationship[i] > NO_CHARS) c.relationship[i] = 0;
    }
    if (c.prop > 0 && propValid && !propValid(c.prop)) c.prop = 0;
    if (c.teamName == null) c.teamName = '';
    if (c.tauntWave === 0) c.tauntWave = 178;
    return { ok: true };
  },

  // ---- PNNCNPKGGGD (data half): generate a fresh character by remixing the
  // roster: build from a random char, age 18..40 (1 if it's a child of two
  // named parents), face from a same-gender char, hair/skin from matching
  // chars, costumes/moves/taunts/entrance from random chars, stats 60..80,
  // random heel/face, fresh contract. Costume steps need the costume module
  // (costumeHooks: {copyFace, copyHair, copyCostumes}); without it the
  // costume steps are skipped and reported.
  generate: function (id, roster, opts, rng, costumeHooks) {
    try {
      if (!API.enabled) return { ok: false, reason: 'disabled' };
      if (!id || !roster || !roster.length) return { ok: false, reason: 'bad-args' };
      opts = opts || {};
      var c = createCharacter(id);
      function randomChar(pred) {
        var n = 0, tries = 0;
        do {
          n = randInt(1, roster.length - 1, rng);
          tries++;
        } while (tries < 1000 && roster[n] && pred && !pred(roster[n]));
        return roster[n];
      }
      var donor = randomChar();
      if (donor) API.copyBuild(c, donor, false, false);
      c.age = randInt(18, 40, rng);
      if (opts.motherId > 0 || opts.fatherId > 0) c.age = 1;
      c.headSize = API.headSizeFactor(c);
      c.voice = API.voicePitch(c);
      var steps = { build: !!donor, face: false, hair: false, costumes: false,
                    moves: false, attacks: false, taunts: false, entrance: false };
      if (costumeHooks) {
        var faceDonor = randomChar(function (o) { return o.gender === c.gender; });
        if (opts.motherId > 0 && c.gender === 1) faceDonor = roster[opts.motherId] || faceDonor;
        if (opts.fatherId > 0 && c.gender === 0) faceDonor = roster[opts.fatherId] || faceDonor;
        if (faceDonor && costumeHooks.copyFace) {
          for (var j = 1; j <= NO_COSTUMES; j++) costumeHooks.copyFace(c.costume[j], faceDonor.costume[j]);
          steps.face = true;
        }
      }
      var d2 = randomChar();
      if (d2) { API.copyMoves(c, d2); steps.moves = true; }
      var d3 = randomChar();
      if (d3) { API.copyAttacks(c, d3); steps.attacks = true; }
      var d4 = randomChar();
      if (d4) { API.copyTaunts(c, d4); steps.taunts = true; }
      var d5 = randomChar();
      if (d5) { API.copyEntrance(c, d5); steps.entrance = true; }
      c.prop = 0;
      c.name = API.generateName(c.gender, roster, rng);
      if (opts.motherId > 0 && roster[opts.motherId]) {
        c.name = API.namePart(c, 0) + ' ' + API.namePart(roster[opts.motherId], 1);
      }
      if (opts.fatherId > 0 && roster[opts.fatherId]) {
        c.name = API.namePart(c, 0) + ' ' + API.namePart(roster[opts.fatherId], 1);
      }
      c.role = 1;
      c.heel = randInt(0, 1, rng);
      c.health = 100;
      c.injury = 0; c.injuryTime = 0; c.dead = 0;
      for (var k = 1; k <= 6; k++) c.stat[k] = randInt(60, 80, rng);
      c.experience = new Array(NO_FEDS + 1).fill(0);
      c.relationship = new Array(7).fill(0);
      c.negotiated = 0; c.agreement = 0; c.promo = 0;
      API.generateContract(c, opts, rng);
      return { ok: true, character: c, steps: steps };
    } catch (e) { return { ok: false, reason: 'generate-failed', error: String(e && e.message || e) }; }
  },

  // ---- AAEMIGJFEAI (selection half): pick a release destination fed for a
  // character leaving their fed. Default: the school, unless the char is
  // already there / too popular / the school is full — then a random fed
  // 1..school (0..school in exhibition). The top fed (no_feds) if very
  // popular; oldFed if it wants them back; school if clause == -2.
  // fedInfo: {size:[], limit, mode} — sizes per fed id.
  releaseDestination: function (c, fedInfo, rng) {
    if (!c || !fedInfo) return SCHOOL_FED;
    var sizes = fedInfo.sizes || [];
    var limit = fedInfo.limit || FED_LIMIT;
    var mode = fedInfo.mode || 0;
    function sizeOf(f) { return sizes[f] || 0; }
    var num = SCHOOL_FED;
    if (num === c.fed || randRange(50, c.stat[1], rng) > 60 ||
        randInt(20, sizeOf(num), rng) > 35 || sizeOf(num) >= limit) {
      do {
        num = randInt(1, SCHOOL_FED, rng);
        if (mode === 0) num = randInt(0, SCHOOL_FED, rng);
      } while (num === c.fed || randInt(20, sizeOf(num), rng) > 35 || sizeOf(num) >= limit);
    }
    if (sizeOf(NO_FEDS) < limit && c.fed !== NO_FEDS && randRange(30, c.stat[1], rng) > 80) num = NO_FEDS;
    if (c.oldFed > 0 && c.oldFed !== c.fed && c.oldFed !== SCHOOL_FED &&
        sizeOf(c.oldFed) < limit &&
        (randRange(50, c.stat[1], rng) > 65 || c.oldFed === NO_FEDS)) {
      num = c.oldFed;
    }
    if (c.clause === -2 && sizeOf(SCHOOL_FED) < limit) num = SCHOOL_FED;
    return num;
  },

  // ---- CAGBADHDFEF: pick a contract complaint topic (0..5) vs another char:
  // 1 = pay, 2 = longer contract, 3 = shorter contract, 4 = has a clause
  // the other lacks, 5 = no negative clause while the other has one.
  // 10 random draws; the last matching draw wins.
  contractComplaint: function (c, other, rng) {
    if (!c || !other) return 0;
    var result = 0, tries = 0;
    do {
      var roll = randInt(0, 5, rng);
      tries++;
      if (roll <= 1 && c.salary > other.salary) result = 1;
      if (roll === 2 && c.contract > 0 && c.contract > other.contract && randInt(0, 1, rng) === 0) result = 2;
      if (roll === 3 && c.contract > 0 && c.contract < other.contract && randInt(0, 1, rng) === 0) result = 3;
      if (roll === 4 && c.clause > 0 && other.clause <= 0) result = 4;
      if (roll === 5 && c.clause >= 0 && other.clause < 0) result = 5;
    } while (tries < 10);
    return result;
  },

  // ---- EMGGNLCKOHF (portable core): popularity adjusted for a match's
  // gimmick conditions. The full C# reads live match state (match type 18/19/
  // 20, gender/alignment stipulations, home territory); the port takes those
  // as opts: {gimmick, homeTerritory, matchTerritory}. A favourable
  // condition *1.1s popularity; an unfavourable one averages it with 50.
  // gimmick 18 = giants favoured, 19 = small/fast favoured, 20 = muscle
  // favoured, 7 = women favoured, 26 = faces favoured, 27 = heels favoured.
  matchPopularity: function (c, opts) {
    if (!c) return 0;
    opts = opts || {};
    var pop = c.stat[1];
    var g = opts.gimmick || 0;
    var favoured = opts.favoured; // 'self' | 'opponent' | null
    function boost() { pop *= 1.1; }
    function damp() { pop = (pop + 50) / 2; }
    if (g === 18 && (c.height + c.bodyMass / 1000 >= 1.05 || c.height >= 1.05)) {
      if (favoured === 'self') boost(); else if (favoured === 'opponent') damp();
    }
    if (g === 19) {
      if (c.height < 1) { if (favoured === 'self') boost(); else if (favoured === 'opponent') damp(); }
      if (favoured === 'self' && c.stat[4] > pop) pop = c.stat[4];
    }
    if (g === 20) {
      if (favoured === 'self') {
        if (c.muscleMass > pop) pop = c.muscleMass;
        if (c.stat[2] > pop) pop = c.stat[2];
      } else if (favoured === 'opponent') {
        if (c.stat[2] > 75) pop -= c.stat[2] - 75;
        if (c.muscleMass === 0) damp();
      }
    }
    if (g === 7 && c.gender === 1) { if (favoured === 'self') boost(); }
    if (g === 7 && c.gender === 0 && favoured === 'self') damp();
    if (g === 7 && c.gender === 1 && favoured === 'opponent') damp();
    if (g === 26 && c.heel === 0) { if (favoured === 'self') boost(); else if (favoured === 'opponent') damp(); }
    if (g === 27 && c.heel === 1) { if (favoured === 'self') boost(); else if (favoured === 'opponent') damp(); }
    if (c.home > 0 && (c.home < 7 || c.home > 10) && opts.matchTerritory === c.home) boost();
    return pop;
  },

  status: function () {
    return { ok: true, enabled: API.enabled, version: API.version,
             stats: STAT_NAMES.slice(1), noChars: NO_CHARS, noFeds: NO_FEDS };
  }
};

root.WE_CHARACTER = API;
if (typeof module !== 'undefined' && module.exports) module.exports = API;
})(typeof window !== 'undefined' ? window : (typeof globalThis !== 'undefined' ? globalThis : this));
