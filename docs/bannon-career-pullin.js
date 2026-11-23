// Bannon — Career Mode RPG pull-in brick (Lane 3, DRAFT, workspace only).
// Not merged, not appended, not live. No PR, no deploy.
// Date: 2026-11-22 (owner order).
// Sources (workspace records only — nothing invented):
//   bannon-career-gm-universe-100.md §§1.3, 1.4.2, 1.4.3, 1.7, 2, 3
//     (2K26 MyRISE 2,451 files, PC 13 drills, promos 11, CutsceneAssembly
//      12,728 files, GhostWriter 22 files score 0, MyStats 139 KB score 0,
//      BANNON_CAREER_MODE brick: pick-any-character, attrs 1-99,
//      Bannon-defined XP ladder, face/heel, pivotal choices caller-supplied)
//   bannon-other-wrestling-games-survey.md §§1-9
//     (AKI/VPW2 Spirit meter + branching stories; Def Jam 5 styles,
//      money upgrades attributes, two-layer health; HCTP body-part damage
//      + weight detection + Season Mode + ShopZone SD$; Fire Pro CPU Logic
//      + Fighting Road + Fire Promoter; SvR 2006 GM + 2008 8 Fighting
//      Styles; 2K14 Rivalry Manager + 8 PPV themes; 2K16 personality
//      sliders + injuries as storyline driver; 2K19 Payback + Towers +
//      5-star scoring + MyCAREER Buzz; KoC2 Match Maker dual goals +
//      Audience ranking rubric + Dojo; MDickie/WE resolver 10,000 HP,
//      pain 0-10, Spirit meter, 5-star formula factors, career/booker/
//      roaming, finances/health/sleep/diet/politics/retirement)
//   bannon-gap-other-games.md §§1-3, 7-9, 11
//     (2K19 973 clips in Bannon format, PR #148/#147 open; VPW2 6,291
//      clips, 98 wrestlers, 14,118 moves, PR #128 open unmerged;
//      Tekken 383 clips PARTIAL, no receiver; WE decompiled C#
//      DFOGOCNBECG 92,013 lines / 379 methods, PR #140 open stacked
//      on #120; Fire Pro specs only, no clip count; KoC2 0 decoded,
//      MVS bitstream uncracked, WH PR #1814 raw files)
//   bannon-all-animations-clips-sources.md §3
//     (2K26 AnimIT bank 932 moves / 4,829 clips, 169 decoded, 97 landed,
//      only chop 4662 live; VPW2 dive clips verified vs dr_jr.json)
//   bannon-all-games-tekken-vpw2-koc2-brick.js
//     (15 VPW2 clip JSONs in workspace, 523 frames; Frog Splash 2FED
//      damage 25 confirmed, Superplex 2C25 damage 22 confirmed — the
//      ONLY two VPW2 damage numbers verified against a moveset)
// Refuse contract: anything not in hand returns {ok:false,
// status:'MISSING'|'BLOCKED', reason:...} — values are never invented.
// "Cracked" = already decoded/extracted only. Nothing bought, no paywall
// bypass, no leaked SDKs.
// Scoring rule (same as the Career/GM/Universe record): 2 = values decoded
// + wired + playability proof. 1 = structure inventoried + registry and/or
// brick exists. 0 = no structure in Bannon and/or no source in hand.
// Decoding alone never scores 2.
'use strict';

var CAREER = null;
try {
  if (typeof require === 'function') { CAREER = require('./bannon-career-mode.js'); }
} catch (e) { CAREER = null; }
if (!CAREER && typeof globalThis !== 'undefined' && globalThis.BANNON_CAREER_MODE) {
  CAREER = globalThis.BANNON_CAREER_MODE;
}

function fail(reason, extra) {
  var r = { ok: false, reason: reason };
  if (extra) { for (var k in extra) { r[k] = extra[k]; } }
  return r;
}
function missing(reason, extra) {
  var r = fail(reason, extra); r.status = 'MISSING'; return r;
}
function blocked(reason, extra) {
  var r = fail(reason, extra); r.status = 'BLOCKED'; return r;
}
function needCareer(career) {
  if (!career || typeof career !== 'object' || !career.id) {
    return fail('needs a career object from BANNON_CAREER_MODE.createCareer');
  }
  return null;
}
function ensurePullin(career) {
  if (!career.pullin) {
    career.pullin = {
      health: null, spirit: 0, rage: false,
      styles: [], bodyParts: null, injuries: [],
      rivalries: [], personality: [], cpuLogic: null,
      matchMaker: null, audienceRubric: null, towers: [],
      unlocks: [], trainingPullin: []
    };
  }
  return career.pullin;
}

// ---- Verified registries (lists only — no numeric values invented) ----
var PC_DRILLS = ['OUNCE_SJC_Tutorial', 'PC_BigSlams', 'PC_Final', 'PC_FreePlay',
  'PC_Grabs', 'PC_HighFlying', 'PC_IQuit', 'PC_Running', 'PC_SpecialTechs',
  'PC_Strikes', 'PC_TechWrestling', 'PC_ThirdPerson', 'PC_Weapons'];
var DEFJAM_STYLES = ['Kickboxing', 'Streetfighting', 'Martial Arts', 'Wrestling', 'Submissions'];
var BODY_PARTS = ['head', 'body', 'arms', 'leg'];
var PPV_THEMES_2K14 = ['King of the Ring', 'No Man\'s Land', 'Breaking Point',
  'Outnumbered', 'Endurance', 'TLC', 'HIAC', 'Inferno', 'Survivor Series'];
var KOC2_AUDIENCE = ['time', 'finishers/signatures', 'appeals/taunts', 'criticals',
  'seconds-kill', 'bleeding', 'breathing', 'interference', 'home-promotion win/loss'];
var VPW2_DIVE_CLIPS = [
  { id: 'VPW2_2FED', name: 'Frog Splash', damage: 25, damageConfirmed: true,
    damageSource: 'Bannon assets/moves/vpw2/dr_jr.json move 262' },
  { id: 'VPW2_2FE3', name: 'Shooting Star Press', damage: null, damageConfirmed: false },
  { id: 'VPW2_2FDE', name: 'Moonsault Press', damage: null, damageConfirmed: false },
  { id: 'VPW2_2C25', name: 'Superplex', damage: 22, damageConfirmed: true,
    damageSource: 'Bannon assets/moves/vpw2/dr_jr.json move 118', receiver: 'VPW2_2C26_RECV' },
  { id: 'VPW2_2C26_RECV', name: 'Superplex receiver', damage: null, damageConfirmed: false }
];

var SCORES = {
  // RPG system -> {score, decoded, wired, note}
  attributes: { score: 1, decoded: 'structure only (attrs 1-99 in BANNON_CAREER_MODE)',
    wired: 'setAttributes wired + tested; no 2K26 attribute values decoded (CharProfileTable outputs VM-only)',
    note: 'Def Jam money-upgrade rule known, amounts MISSING; Fire Pro edit parts structure only' },
  progressionXP: { score: 1, decoded: 'Bannon-defined XP ladder only (100 XP to level 2)',
    wired: 'earnXP + tickWeek wired + tested (116 tests in test-wiring-bricks.cjs)',
    note: '2K26 XP values MISSING; Island *XPDataTable.jsfb NO SOURCE; KoC2 Dojo structure only' },
  faceHeelPivotal: { score: 1, decoded: 'structure only (2 division storylines, CareerPivotalChoiceOverride M/F)',
    wired: 'chooseDivision + makePivotalChoice (caller-supplied) wired + tested',
    note: '2K26 pivotal-choice contents MISSING (unextracted .jsfb); P1-P6 book forks are plan-only' },
  relationships: { score: 1, decoded: '2K14 Rivalry Manager rules + 8 PPV themes; Universe 5 named UNI_Actions',
    wired: 'rivalry2k14 + Universe rivalries wired (this brick + BANNON_UNIVERSE_SIM)',
    note: 'Fire Pro CPU Logic tables MISSING; 2K16 personality/alliance values MISSING; 162 UNI_Actions unnamed' },
  training: { score: 1, decoded: 'list only: 13 PC drills + KoC2 Dojo + BANNON_WARM 4 minigames (NOT the 13 drills)',
    wired: 'performanceCenter drill logging wired (this brick); drill steps NOT wired',
    note: 'All 13 drill contents MISSING; KoC2 Dojo values MISSING (0 decoded)' },
  money: { score: 0, decoded: 'no money/currency values in any source in hand',
    wired: 'nothing — GM budget refuses, Def Jam upgrade amounts refuse, ShopZone SD$ refuses',
    note: 'MyGM budget MISSING; Def Jam money->attributes rule known, amounts MISSING; SvR 2006 budgets not in hand; HCTP ShopZone SD$ values not in hand' },
  injuriesHealth: { score: 1, decoded: 'WE resolver numbers in hand (10,000 HP, pain 0-10); HCTP body-part states; Def Jam two-layer rule; 2K16 injury-as-storyline rule',
    wired: 'mdickieHealth + bodyPartDamage + defJamHealth wired (this brick)',
    note: 'No 2K26 injury values decoded; WE clip bank none; WE game copy not in hand ($19.99 Steam, owner decision open)' },
  unlockables: { score: 1, decoded: 'framework structure only; Island OrionRewards 861 rows decoded (registries 12/12)',
    wired: 'unlock categories listed; reward rows NOT wired into Career',
    note: 'MyRISE unlock values MISSING; OrionRewards charIds 1465-1469 names MISSING; type 10 5/6 joined' },
  storyCutscenes: { score: 1, decoded: 'structure + GhostWriter table structure documented; Sdb strings wired (714,104)',
    wired: 'caller-supplied cutscenes play (BANNON_CAREER_MODE.playCutscene)',
    note: 'MyRISE chapter contents MISSING; Subtitle_Career 19 KB MISSING; CutsceneAssembly contents MISSING (12,728 files); GhostWriter 22 files score 0' },
  matchRating: { score: 1, decoded: 'KoC2 rubric categories (9) + Match Maker dual goals (structure); MDickie 5-star factors (named, no weights); 2K19 5-star scoring exists, conditions not decoded',
    wired: 'rubric + Match Maker goal tracker wired (this brick); star rating NOT wired',
    note: 'KoC2 weights MISSING (0 decoded); 2K19 5-star conditions MISSING; WE 5-star weights MISSING' },
  managementCrossover: { score: 1, decoded: 'MyGM 30 tables structure; 479 stars + 63 phrases decoded; SvR 2006 GM rules (draft 20, contracts, budgets, rivalries)',
    wired: 'BANNON_GM_SEASON workspace draft (50-week season, budget refuses); no live season-sim',
    note: 'MyGM Dramas 358,372 B + PowerCards 70 KB + 28 tables values MISSING; SvR game itself not in hand' }
};

var SOURCES = {
  'WWE 2K26': { inHand: 'MyRISE structure (2,451 CurrentYear files, CareerChapters, CareerPivotalChoiceOverride M/F, Prototype 26, PreviousYear 24, CareerHUB/InGame); PC 13 drills listed; promos 11 files listed; CutsceneAssembly refs (12,728 files); Sdb 714,104 strings decoded + wired + live (score 2); MyGM stars 479 + 63 phrases decoded; Island OrionRewards 861 rows decoded; BANNON_CAREER_MODE brick wired + tested',
    missing: 'MyRISE chapter contents (unextracted .jsfb, disk-gated VM); Subtitle_Career.jsfb 19 KB (bf01); Subtitle_Promo.jsfb 329 KB (bf01); CutsceneAssembly contents; GhostWriter 22 files (~500 KB, bf01); MyStats_Database.db 139 KB (bf01); Performance Center drill contents (13); Island Story_*.jsfb (16), QuestStoryLines, Ranks, Prestige, *XPDataTable, TowerMode, Events, Badges, Boosts, ModsAndStips, Subtitle_Orion (NO SOURCE in any extracted subset)',
    blocker: 'VM / CAK extraction, disk-gated (VM was at 100% disk 2026-11-20; 7 unknown CAKs 95.94 GB uncatalogued); Tier 0 brick not appended to live build (workspace fix in bannon-show-mode-wiring/ needs a git-authed lane)' },
  'Wrestling Empire / MDickie': { inHand: 'Decompiled C# in Bannon repo (DFOGOCNBECG 92,013 lines / 379 methods, NEGAFEHECNL 35,595 lines promo/dialogue, FFCEGMEAIBP match rules, MBLIOKEDHHB move DB 2,240 lines); resolver numbers: damage 10,000 HP, pain 0-10, adrenaline (full = 10% stronger + finisher, cannot be countered), DQ-witness rule, referee bias, pin/count-out ticks; career/booker/roaming system design (school, contracts, Creative Control, popularity, finances, health/sleep/diet, politics, retirement; roster up to 35; Spirit mental-health meter; 5-star match formula factors); WECCL/Workshop rules list (free loader, 1,952 entries)',
    missing: 'No WE game copy in hand; no WE clip bank (Unity Animator -> Bannon clip pipeline not built); finances/health/sleep/diet numeric values not decoded from the decomp in any workspace record',
    blocker: 'PR #140 open, stacked on #120, Mars reviews first (rules lane); $19.99 Steam purchase is an open owner decision — do not buy unasked; Animator-clip pipeline is a new build, VM-only' },
  'VPW2 / AKI': { inHand: 'Repo data, PR #128 open unmerged: 98 wrestlers, 14,118 moves, 10,765 linked to a clip, 3,353 unlinked, 5,291 with verified receiver clip; 6,291 clips total (4,813 move + 1,478 system), 1,101 used by the 98 movesets; names + IDs (editmoveid.s); 15 converted VPW2 clip JSONs in workspace bannon-all-clips-100/vpw2-clips (523 frames); Spirit Meter rule (full = finisher/special); branching Championship stories (No Mercy, 7 belts, win/loss branches); Royal Road Succession / League / Tournament / Rally / Ranking; No Mercy + VPW2 recomps v0.3.2 GPL-3.0 in bannon-sdks/aki/ (not built)',
    missing: 'NPY -> Bannon clip conversion for the 1,101 used clips (then 5,190 unused); retarget VPW2 skeleton -> Bannon rig; VPW2 damage numbers except 2FED (25) and 2C25 (22)',
    blocker: 'PR #128 merge needs Mars review first; conversion + retarget is VM-only work' },
  'Tekken': { inHand: '383 clips in Bannon format, PARTIAL for all 383 (230 T3 + 96 T7 + 54 DW + 3 MADE, assets/moves/ik/tekken/); King .tkmvst 15.7 MB, 2,787 moves, TKM21.0, CRC32 ok — GitHub Actions artifact only (run 44858568891, expires ~2027-02-19); Rage rule (low health = increased damage); frame-advantage / throw-escape / juggle grammar as design; Tekken3Recompiled v0.1.4 PolyForm-NC, tkdr-recomp MIT in bannon-sdks/tekken/ (not built)',
    missing: 'Receiver + reaction for every one of the 383 clips (single-fighter only); root x/z travel (converter v1 drops it; lives in western-heart source pack); no clip mapped to a named Bannon library move; Rage damage bonus % not in hand',
    blocker: 'King .tkmvst lives ONLY as an expiring artifact, not in the repo — durable home undecided; pairing clips needs AKI P1/P2 pairs, WMXIX clips, or authored reactions; recomp builds are VM / build-machine only' },
  'WWE 2K19': { inHand: '973 clips banked in Bannon format (assets/moves/clips/*.json, pose-key format), sampled by the engine; 279 YANM clips (hinge tracks on ycg rig); move study 175 moves: FULL 3 / PARTIAL 138 / GAP 34; Towers Gauntlet/Steps names; Payback multi-tier concept; 5-star match scoring concept; MyCAREER Buzz concept',
    missing: 'Root motion for 138 PARTIAL (PR #148 open: J_Hips 8-byte big-endian records, validated on 279 clips); PAC unpacker (tools/wwe/pac_unpack.py missing from every repo) for 285 MB / 34 motion PACs + 445 entrance PACs; Payback tier values; Towers step values; 5-star conditions; Buzz values',
    blocker: 'PR #148 + #147 need Mars review first; PAC unpacker re-port is a tooling lane (VM-only); 285 MB packs secured on mhvnsnt/wrestling-game release, not staged' },
  'WWE 2K14': { inHand: 'wwe2k14-recomp v1.0.1 BSD-3-Clause in bannon-sdks/wwe2k/ (ReXGlue fork 987593c0); Rivalry Manager rules (rivalry length in weeks, 8 PPV themes listed in this brick); 30 Years of WrestleMania structure (45 matches, 5 eras); Defeat/Defend The Streak concept',
    missing: 'No 2K14 game files / decoded values in hand; no 2K14 clip bank; rivalry duration values are caller-supplied, not decoded',
    blocker: 'Recomp not built (needs owner\'s own game + Title Update 1.0.3, build machine); 2K14 values need the recomp running or a teardown — neither exists yet' },
  'Def Jam': { inHand: 'Vendetta recomp v0.7.3 GPL-3.0 (49 MB zip, 459 files, SHA-256 7bbf8ad2…) in bannon-mods/ + bannon-sdks/defjam-hctp/; FFNY HCTP recomp v0.3.7 GPL-3.0 in bannon-sdks/defjam-hctp/; 5 fighting styles (pick 1-3, each with its own KO-in-danger finisher); money-upgrades-attributes rule; two-layer health rule (consciousness recovers capped by wellness, wellness does not recover); Momentum/Charisma/Blazin\' rule (Charisma via clothes/tattoos/jewellery changes fill rate); environment + crowd-as-weapon systems (design)',
    missing: 'No retail game copy/ISO in hand; money amounts + upgrade rates not in hand; style finisher names not decoded; Charisma fill-rate numbers not in hand',
    blocker: 'Recomps not built (needs owner\'s own SLUS-20639 disc + build machine); GPL-3.0: study mechanics, do not vendor GPL code into a closed build without a licence decision' },
  'King of Colosseum II': { inHand: 'Raw files in Western Heart PR #1814 (open, 81,672 files; 4 ISOs in 47x99 MB pieces; file 02010/02008/01999 translations 4,018 + 3,019 + 1,733 fields; format docs FILE-02010-FORMAT.md, MOVESET-FORMAT.md, MVS-FORMAT.md); Match Maker design (booker, 1 of 5 promotions, 2 goals per show: attendance + average match rating; A-rating a show gives bonus wrestler + bonus show); Audience ranking rubric categories (9, listed in this brick); Dojo training concept; Survival Road unlock concept; Clutch/Powerball/Fatigue combat grammar (design)',
    missing: '0 decoded — MVS bitstream uncracked; file 01999 interior (2,285-byte wrestler records) unmapped; slots -> MVS -> move names unmapped; rubric weights, Match Maker attendance/rating numbers, Dojo values all missing',
    blocker: 'Longest pole: crack the MVS bitstream first (ELF MotionBase loader xref 0x1189B8, or known-plaintext — no candidate plaintext identified), then file 01999; VM-only; do not schedule KoC2 clips before the MVS decode lands' },
  'Fire Pro Wrestling': { inHand: 'Specs + CPU logic only (docs/MDICKIE_QUEUE.md, docs/MDICKIE_BASES.md, tools/bbparse/gen_mdickie_moves.cjs; PRs #103/#106/#107 logic/specs); CPU Logic concept (per-wrestler behavioural percentages by situation); Fighting Road concept (story, rating determines development); Fire Promoter management-sim concept; move-tier psychology (basic -> middle -> high, early finisher weak); Exchange Blows, Okite Yaburi, Ukemi concepts',
    missing: 'No Fire Pro game/SDK/teardown in workspace or Bannon repo; no Fire Pro decomp found; no decoded clip count anywhere; no CPU Logic tables in hand',
    blocker: 'Inventory first (count moves with actual animation data vs logic-only), then pick a decode path; PWGR repo URL/licence unverified (lead only); Parts Craft DLC $29.99 not bought — do not buy unasked' }
};

var API = {
  version: '0.1.0-draft',
  source: 'Lane 3 pull-in inventory 2026-11-22. Reuses BANNON_CAREER_MODE where possible; refuses rather than invents.',
  attach: function (careerApi) { CAREER = careerApi || null; return { ok: true, attached: !!CAREER }; },
  hasCareer: function () { return !!CAREER; },

  inventory: function () { return { ok: true, sources: SOURCES, scores: SCORES }; },
  scores: function () { return { ok: true, scores: SCORES }; },
  score: function (system) {
    if (!system || !SCORES[system]) { return fail('unknown RPG system: ' + system, { systems: Object.keys(SCORES) }); }
    return { ok: true, system: system, score: SCORES[system].score,
      decoded: SCORES[system].decoded, wired: SCORES[system].wired, note: SCORES[system].note };
  },
  pullinStatus: function (source) {
    if (!source || !SOURCES[source]) { return fail('unknown source: ' + source, { sources: Object.keys(SOURCES) }); }
    return { ok: true, source: source, inHand: SOURCES[source].inHand,
      missing: SOURCES[source].missing, blocker: SOURCES[source].blocker };
  },

  // ---- Wireable now: MDickie / Wrestling Empire health (numbers in hand) ----
  mdickieHealth: function (career) {
    var e = needCareer(career); if (e) { return e; }
    var p = ensurePullin(career);
    // WE resolver, survey §7: damage 10,000 HP, pain 0-10.
    p.health = { hp: 10000, hpMax: 10000, pain: 0,
      source: 'Wrestling Empire resolver (decompiled C#, PR #140) — 10,000 HP, pain 0-10' };
    return { ok: true, health: p.health };
  },
  applyDamage: function (career, amount) {
    var e = needCareer(career); if (e) { return e; }
    var p = ensurePullin(career);
    if (!p.health) { return fail('mdickieHealth not initialised — call mdickieHealth first'); }
    if (typeof amount !== 'number' || amount < 0) { return fail('damage amount must be a number >= 0 (caller-supplied — no per-move WE damage table decoded)'); }
    p.health.hp = Math.max(0, p.health.hp - amount);
    return { ok: true, hp: p.health.hp, hpMax: p.health.hpMax };
  },
  setPain: function (career, pain) {
    var e = needCareer(career); if (e) { return e; }
    var p = ensurePullin(career);
    if (!p.health) { return fail('mdickieHealth not initialised — call mdickieHealth first'); }
    if (typeof pain !== 'number' || pain < 0 || pain > 10) { return fail('pain must be 0-10 (Wrestling Empire resolver scale)'); }
    p.health.pain = pain;
    return { ok: true, pain: p.health.pain };
  },
  // AKI Spirit Meter + WE adrenaline share one slot: full meter = finisher.
  // Spirit is 0-100 (full = 100 is definitional, not a decoded rate).
  setSpirit: function (career, amount) {
    var e = needCareer(career); if (e) { return e; }
    var p = ensurePullin(career);
    if (typeof amount !== 'number' || amount < 0 || amount > 100) { return fail('spirit must be 0-100'); }
    p.spirit = amount;
    return { ok: true, spirit: p.spirit, finisherAvailable: p.spirit >= 100,
      source: 'AKI Spirit Meter (full = finisher/special); WE adrenaline full = 10% stronger + finisher, cannot be countered' };
  },

  // ---- Wireable now: Def Jam styles + two-layer health (rules in hand) ----
  defJamStyles: function (career, styles) {
    var e = needCareer(career); if (e) { return e; }
    var p = ensurePullin(career);
    if (!Array.isArray(styles) || styles.length < 1 || styles.length > 3) {
      return fail('Def Jam: pick 1-3 fighting styles', { styles: DEFJAM_STYLES });
    }
    for (var i = 0; i < styles.length; i++) {
      if (DEFJAM_STYLES.indexOf(styles[i]) === -1) {
        return fail('unknown Def Jam style: ' + styles[i], { styles: DEFJAM_STYLES });
      }
    }
    p.styles = styles.slice();
    return { ok: true, styles: p.styles,
      note: 'Each style has its own KO-in-danger finisher in FFNY — finisher names NOT decoded, slot left empty (MISSING)' };
  },
  defJamHealth: function (career) {
    var e = needCareer(career); if (e) { return e; }
    var p = ensurePullin(career);
    // Two-layer rule from survey §2; 100 caps are Bannon-defined, labelled.
    p.defJamHealth = { consciousness: 100, wellness: 100,
      rule: 'Def Jam FFNY: consciousness recovers (capped by wellness), wellness does not recover. Caps 100 are Bannon-defined, NOT Def Jam values.' };
    return { ok: true, health: p.defJamHealth };
  },
  defJamMoneyUpgrade: function (career, req) {
    return missing('Def Jam money-upgrades-attributes: rule known, money amounts + upgrade rates NOT in hand (no retail copy/ISO, recomp unbuilt)',
      { request: req || null });
  },

  // ---- Wireable now: HCTP body-part damage (states in hand, no numbers) ----
  bodyPartDamage: function (career) {
    var e = needCareer(career); if (e) { return e; }
    var p = ensurePullin(career);
    // HCTP survey §3: head/body/arms/leg blue->red, head red = bleed.
    p.bodyParts = { head: 'fresh', body: 'fresh', arms: 'fresh', leg: 'fresh', bleed: false,
      source: 'HCTP body-part damage (blue->red states; head red = bleed)' };
    return { ok: true, bodyParts: p.bodyParts };
  },
  damagePart: function (career, part) {
    var e = needCareer(career); if (e) { return e; }
    var p = ensurePullin(career);
    if (!p.bodyParts) { return fail('bodyPartDamage not initialised — call bodyPartDamage first'); }
    if (BODY_PARTS.indexOf(part) === -1) { return fail('unknown body part: ' + part, { parts: BODY_PARTS }); }
    var cur = p.bodyParts[part];
    var next = cur === 'fresh' ? 'blue' : 'red';
    p.bodyParts[part] = next;
    if (part === 'head' && next === 'red') { p.bodyParts.bleed = true; }
    return { ok: true, part: part, state: next, bleed: p.bodyParts.bleed,
      note: 'Submissions easier on a damaged part (HCTP rule) — no numeric bonus decoded' };
  },
  weightCheck: function (lifter, lifted) {
    return missing('HCTP weight detection: small cannot Powerbomb much heavier — no weight values in hand for Bannon people, so no lift check can run',
      { lifter: lifter || null, lifted: lifted || null });
  },

  // ---- Wireable now: Fire Pro CPU Logic slot (tables MISSING, shape wired) ----
  fireProLogic: function (career, table) {
    var e = needCareer(career); if (e) { return e; }
    var p = ensurePullin(career);
    if (!table || typeof table !== 'object' || Array.isArray(table)) {
      return fail('fireProLogic needs a caller-supplied table {situation: percentage 0-100} — no Fire Pro CPU Logic tables are in hand');
    }
    var keys = Object.keys(table);
    if (keys.length === 0) { return fail('fireProLogic table is empty'); }
    for (var i = 0; i < keys.length; i++) {
      var v = table[keys[i]];
      if (typeof v !== 'number' || v < 0 || v > 100) {
        return fail('CPU Logic percentage for "' + keys[i] + '" must be 0-100', { value: v });
      }
    }
    p.cpuLogic = { table: table, source: 'caller-supplied percentages — Fire Pro CPU Logic TABLES are MISSING; only the per-wrestler-percentage-by-situation shape is in hand' };
    return { ok: true, situations: keys.length };
  },

  // ---- Wireable now: 2K14 Rivalry Manager (rules + themes in hand) ----
  rivalry2k14: function (career, rival) {
    var e = needCareer(career); if (e) { return e; }
    var p = ensurePullin(career);
    if (!rival || typeof rival.name !== 'string' || !rival.name) { return fail('rivalry needs {name, weeks, theme?}'); }
    if (typeof rival.weeks !== 'number' || rival.weeks < 1) {
      return fail('rivalry length in weeks is caller-supplied (2K14 Rivalry Manager rule) — needs weeks >= 1');
    }
    if (rival.theme !== undefined && PPV_THEMES_2K14.indexOf(rival.theme) === -1) {
      return fail('unknown 2K14 PPV theme: ' + rival.theme, { themes: PPV_THEMES_2K14 });
    }
    var r = { rival: rival.name, weeks: rival.weeks, theme: rival.theme || null,
      source: '2K14 Rivalry Manager (length in weeks + PPV theme); duration is caller-supplied, not decoded' };
    p.rivalries.push(r);
    return { ok: true, rivalry: r };
  },

  // ---- Wireable now: 2K16 personality sliders + injury-as-storyline ----
  setPersonality: function (career, entries) {
    var e = needCareer(career); if (e) { return e; }
    var p = ensurePullin(career);
    if (!Array.isArray(entries) || entries.length === 0) {
      return fail('setPersonality needs caller-supplied [{slider, value 0-100}] — 2K16 slider names/values are NOT in hand');
    }
    for (var i = 0; i < entries.length; i++) {
      var en = entries[i];
      if (!en || typeof en.slider !== 'string' || !en.slider) { return fail('personality entry ' + i + ' needs a slider name'); }
      if (typeof en.value !== 'number' || en.value < 0 || en.value > 100) {
        return fail('personality slider "' + en.slider + '" must be 0-100', { value: en.value });
      }
    }
    p.personality = entries.slice();
    return { ok: true, sliders: p.personality.length,
      note: 'Slider names are caller-supplied — 2K16 personality slider names/values NOT decoded' };
  },
  recordInjury: function (career, injury) {
    var e = needCareer(career); if (e) { return e; }
    var p = ensurePullin(career);
    if (!injury || typeof injury.part !== 'string' || !injury.part) { return fail('injury needs {part, weeks}'); }
    if (typeof injury.weeks !== 'number' || injury.weeks < 1) { return fail('injury weeks must be >= 1 (caller-supplied)'); }
    var rec = { part: injury.part, weeks: injury.weeks, storylineDriver: true,
      source: '2K16: injuries as storyline driver — the injury IS the storyline beat' };
    p.injuries.push(rec);
    return { ok: true, injury: rec };
  },

  // ---- Wireable now: Performance Center drills (list in hand, contents MISSING) ----
  performanceCenter: function (career, drill) {
    var e = needCareer(career); if (e) { return e; }
    var p = ensurePullin(career);
    if (PC_DRILLS.indexOf(drill) === -1) {
      return fail('unknown Performance Center drill: ' + drill, { drills: PC_DRILLS });
    }
    p.trainingPullin.push({ drill: drill, week: career.week + 1,
      source: '2K26 Performance Center drill list only — drill CONTENTS missing' });
    if (career.trainingLog) { career.trainingLog.push({ week: career.week + 1, focus: drill, source: 'Performance Center (list only)' }); }
    // +10 XP matches the Bannon-defined training rate in BANNON_CAREER_MODE.tickWeek.
    if (CAREER && CAREER.earnXP) {
      var r = CAREER.earnXP(career, 10, 'Performance Center drill ' + drill + ' (Bannon-defined rate; 2K26 drill XP values MISSING)');
      r.drill = drill; return r;
    }
    return { ok: true, drill: drill, note: 'BANNON_CAREER_MODE not attached — XP not applied' };
  },
  dojoTraining: function (career, drill) {
    var e = needCareer(career); if (e) { return e; }
    var p = ensurePullin(career);
    if (typeof drill !== 'string' || !drill) { return fail('KoC2 Dojo training needs a drill name (caller-supplied — KoC2 Dojo values 0 decoded)'); }
    p.trainingPullin.push({ drill: drill, week: career.week + 1, source: 'KoC2 Dojo (structure only, 0 decoded)' });
    return { ok: true, drill: drill, source: 'KoC2 Dojo' };
  },

  // ---- Wireable now: KoC2 Match Maker goals + Audience rubric (structure only) ----
  koc2MatchMaker: function (career, goals) {
    var e = needCareer(career); if (e) { return e; }
    var p = ensurePullin(career);
    if (!goals || typeof goals.attendance !== 'number' || typeof goals.avgRating !== 'number') {
      return fail('KoC2 Match Maker needs caller-supplied {attendance, avgRating} goals — the dual-goal RULE is in hand, the numbers are not decoded');
    }
    p.matchMaker = { attendanceGoal: goals.attendance, ratingGoal: goals.avgRating,
      source: 'KoC2 Match Maker: each show has 2 goals (attendance + average match rating); A-rating a show gives bonus wrestler + bonus show' };
    return { ok: true, matchMaker: p.matchMaker };
  },
  koc2AudienceRubric: function () {
    return { ok: true, categories: KOC2_AUDIENCE.slice(),
      note: 'Rubric CATEGORIES are in hand (survey §9); weights are NOT decoded — no star rating can be computed' };
  },
  scoreAudience: function (scores) {
    return missing('KoC2 Audience ranking: weights NOT decoded (0 decoded) — categories are known, the scoring formula is not',
      { categories: KOC2_AUDIENCE, supplied: scores || null });
  },

  // ---- Wireable now (reference only): VPW2 dive clips with verified damage ----
  vpw2DiveClips: function () {
    return { ok: true, clips: VPW2_DIVE_CLIPS,
      note: 'Only 2FED (25) and 2C25 (22) damage numbers are verified vs a moveset. All other VPW2 damage is MISSING. Clips are NOT playable in a match — PR #128 unmerged, NPY conversion + retarget missing.' };
  },
  vpw2Clip: function (id) {
    for (var i = 0; i < VPW2_DIVE_CLIPS.length; i++) {
      if (VPW2_DIVE_CLIPS[i].id === id) {
        return blocked('VPW2 clip ' + id + ' is not playable in a match — PR #128 open/unmerged, NPY -> Bannon clip conversion + retarget missing (VM-only)',
          { clip: VPW2_DIVE_CLIPS[i] });
      }
    }
    return fail('unknown VPW2 dive clip: ' + id, { known: VPW2_DIVE_CLIPS.map(function (c) { return c.id; }) });
  },

  // ---- Tekken Rage: flag only — bonus % NOT in hand ----
  setRage: function (career, active) {
    var e = needCareer(career); if (e) { return e; }
    var p = ensurePullin(career);
    if (typeof active !== 'boolean') { return fail('setRage needs a boolean'); }
    p.rage = active;
    return { ok: true, rage: p.rage,
      note: 'Tekken Rage: low health = increased damage (rule in hand). Damage bonus % NOT in hand — use rageBonus() to confirm it refuses.' };
  },
  rageBonus: function () {
    return missing('Tekken Rage damage bonus % NOT in hand (King .tkmvst is artifact-only; 383 Bannon clips are PARTIAL with no receiver)');
  },
  tekkenClip: function (id) {
    return blocked('Tekken clips are PARTIAL for all 383 (single-fighter, no receiver, root x/z dropped) — no Tekken clip is playable as a Career move yet',
      { clipId: id || null });
  },

  // ---- 2K19 Towers / Payback / 5-star / Buzz: names in hand, values MISSING ----
  tower2k19: function (career, tower) {
    var e = needCareer(career); if (e) { return e; }
    var p = ensurePullin(career);
    if (tower !== 'Gauntlet' && tower !== 'Steps') { return fail('2K19 Towers are Gauntlet or Steps (names only)', { tower: tower }); }
    var t = { tower: tower, steps: [], source: '2K19 Towers (Gauntlet/Steps) — step values MISSING' };
    p.towers.push(t);
    return { ok: true, tower: t };
  },
  payback2k19: function () {
    return missing('2K19 Payback tiers: concept in hand, tier values NOT decoded (no 2K19 recomp in hand)');
  },
  matchRating2k19: function () {
    return missing('2K19 5-star match scoring: concept in hand (dozens of conditions + results breakdown), conditions NOT decoded');
  },
  buzz2k19: function () {
    return missing('2K19 MyCAREER Buzz: concept only in workspace records — no Buzz values in hand');
  },

  // ---- Money / stats / unlocks / chapters: refuse with exact blocker ----
  money: function () {
    return missing('No money/currency values in any source in hand — MyGM budget MISSING, Def Jam amounts MISSING, HCTP ShopZone SD$ values not in hand, SvR 2006 budgets not in hand');
  },
  myStats: function () {
    return missing('MyStats_Database.db 139 KB missing, not extracted (bf01, VM/disk-gated) — Career stats/records schema not in hand');
  },
  unlockables: function () {
    return { ok: true, categories: ['arenas', 'attires', 'wrestlers', 'book chapters'],
      status: 'MISSING',
      reason: 'MyRISE unlock/achievement VALUES missing (chapter contents unextracted); framework structure only. Island OrionRewards 861 rows decoded separately but NOT wired into Career (charIds 1465-1469 names MISSING).' };
  },
  myriseChapter: function (chapterId) {
    if (CAREER && CAREER.getMyRiseChapter) { return CAREER.getMyRiseChapter(chapterId); }
    return missing('MyRISE chapter contents in unextracted .jsfb — 2,451 files inventoried, chapter values not decoded', { chapterId: chapterId });
  },
  subtitleCareer: function (key) {
    if (CAREER && CAREER.getSubtitle) { return CAREER.getSubtitle(key); }
    return missing('Subtitle_Career.jsfb 19 KB missing — no 2K26 career subtitle strings in hand', { key: key });
  },
  playRTR2K26: function (career, slotId) {
    if (CAREER && CAREER.playRTR2K26) { return CAREER.playRTR2K26(career, slotId); }
    return missing('2K26 RTR playback unavailable — CutsceneAssembly contents missing (12,728 files, refs only); GhostWriter 22 files missing', { slotId: slotId });
  },

  pullinSummary: function (career) {
    var e = needCareer(career); if (e) { return e; }
    var p = ensurePullin(career);
    return { ok: true, character: career.character, level: career.level, xp: career.xp,
      week: career.week, record: career.record,
      health: p.health, spirit: p.spirit, rage: p.rage, styles: p.styles,
      bodyParts: p.bodyParts, injuries: p.injuries.length, rivalries: p.rivalries.length,
      personalitySliders: p.personality.length, towers: p.towers.length,
      trainingPullin: p.trainingPullin.length };
  },

  missing: function () {
    return {
      '2K26': 'MyRISE chapter contents; Subtitle_Career 19 KB; Subtitle_Promo 329 KB; CutsceneAssembly contents (12,728); GhostWriter 22 files; MyStats_Database.db 139 KB; PC drill contents (13); Island Story_*/QuestStoryLines/Ranks/Prestige/XP/TowerMode/Events/Badges/Subtitle_Orion (NO SOURCE)',
      'Wrestling Empire': 'Game copy ($19.99 Steam, owner decision open); WE clip bank + Animator pipeline; finances/health/sleep/diet numeric values',
      'VPW2': 'PR #128 merge (Mars review); NPY->Bannon conversion (1,101 used clips); retarget; damage except 2FED/2C25',
      'Tekken': 'Receivers for all 383 clips; root x/z; Rage bonus %; King .tkmvst durable home (artifact expires ~2027-02-19)',
      '2K19': 'PR #148 root motion (138 PARTIAL); PR #147 viewer; PAC unpacker (missing from every repo); Payback/Towers/5-star/Buzz values',
      '2K14': 'Game files + decoded values; recomp unbuilt (needs owner game + TU 1.0.3 + build machine)',
      'Def Jam': 'Retail copy/ISO; money amounts + upgrade rates; style finisher names; Charisma fill rates; recomps unbuilt (needs SLUS-20639 disc)',
      'KoC2': 'EVERYTHING decoded (0 decoded) — MVS bitstream crack first, then file 01999',
      'Fire Pro': 'Game/SDK/teardown; decomp; CPU Logic tables; any decoded clip count'
    };
  }
};

(function (root, api) {
  if (typeof module !== 'undefined' && module.exports) { module.exports = api; }
  if (root) { root.BANNON_CAREER_PULLIN = api; }
})(typeof window !== 'undefined' ? window : globalThis, API);
