// BANNON · Wrestling Empire port — Match Setup
// Port of Scene_Match_Setup.cs (option ranges + labels) + FFCEGMEAIBP.JELMGJMKKEK
// (the 26 match-type presets) + FFCEGMEAIBP.PINELIAMNBN (the summary text)
// (Wrestling Empire decompile, ilspycmd 8.2; source:
// mhvnsnt/game-reverse-engineering teardown/wrestling-empire/decompiled/
// Assembly-CSharp/, commit a27f6f1e30).
//
// FFCEGMEAIBP.cs was fetched for this lane (it was not in the original 34-file
// pull) because the match-type names + presets live there, not in the scene file.
// The live-match state (cast slots, entrances, referee logic) is NOT ported —
// that is the match engine's half and stays a follow-up with DFOGOCNBECG.cs.
//
// Field-name map (obfuscated C# -> readable JS):
//   CBIPLGLDCAG = matchType (0..25)     LCCCCENGFOK = castSize
//   JPBHIEOKODO = hasReferee (0/1)      BPJFLJPKKJK = falls
//   CADLONHABMC = rules                  OLJFOJOLLOM = format
//   LGHMLHICAFL = winBy                  DOLNEDHNKMM = special
//   GDKCEGBINCM = elimination            NBAFIEALMHN = timeLimitMin
//   JMBGHDFADHN = stakes                 PDNEOPFBGJF = fightStyle
//   OHHMCBFAEMC = strap                  FFABCMJINFF = matchSize (cast count)
//
// Brick pattern: append-only module, kill switch (WE_MATCH_SETUP.enabled),
// never-throws {ok, reason} contract on mutating ops. Pure logic.
(function (root) {
'use strict';
if (root.WE_MATCH_SETUP) return; // idempotent — never double-install

var MAX_MATCH_TYPE = 25;
var MAX_CAST = 20; // NAEEIFNFBBO.ILLMCDIFFON

var FIGHT_STYLE = { 0: 'Mixed', 1: 'Striking', 2: 'Grappling' };
var STRAP = { 0: 'None', 1: 'Bull Rope', 2: 'Dog Collar' };
var FORMAT = { '-2': 'Surprise Intervals', '-1': 'Planned Intervals', 0: 'Individuals',
  1: 'Teams', 2: 'Tag Teams' };
var FALLS = { 0: 'Aimless', 1: 'First Fall Wins', 2: 'Best Of Three',
  3: 'Most Falls Wins', 4: 'Last Fall Wins', 5: 'Elimination' };
var RULES = { 0: 'Hardcore', 1: 'Lenient', 2: 'Strict' };
var WIN_BY = { 0: 'None', 1: 'Pins', 2: 'Pins & Submissions', 3: 'Submissions' };
var SPECIAL = { '-1': 'Smashes', 0: 'None', 1: 'No Health', 2: '10 Count', 3: 'Blood' };
var ELIMINATION = { 0: 'None', 1: 'Fast Count', 2: 'Slow Count', 3: 'Elimination', 4: 'Victory' };
var LAYOUT = { '-1': 'Outside Ring', 0: 'Random', 1: 'Inside Ring' };

// Match-type presets (JELMGJMKKEK). Fields: name, castSize, referee,
// falls, rules, format, winBy, special, elimination, timeLimitMin.
// stakes defaults: career modes -> 0 (Defend Titles), exhibition -> -1
// (Non Title); types 0/1 force -1. timeLimitMin is the BASE value — the
// length bonus (below) applies at preset time.
var MATCH_TYPES = {
  0:  { name: 'Training', castSize: 2, referee: 0, falls: 0, rules: 1, format: 0, winBy: 2, special: 0, elimination: 0, timeLimit: 0, stakes: -1 },
  1:  { name: 'Confrontation', castSize: 2, referee: 0, falls: 5, rules: 0, format: 0, winBy: 3, special: 1, elimination: 0, timeLimit: '2x', stakes: -1 },
  2:  { name: 'Singles', castSize: 2, referee: 1, falls: 1, rules: 2, format: 0, winBy: 2, special: 0, elimination: 2, timeLimit: 10 },
  3:  { name: 'Best Of Three', castSize: 2, referee: 1, falls: 2, rules: 2, format: 0, winBy: 2, special: 0, elimination: 2, timeLimit: 0 },
  4:  { name: 'Ironman', castSize: 2, referee: 1, falls: 3, rules: 2, format: 0, winBy: 2, special: 0, elimination: 2, timeLimit: 10 },
  5:  { name: 'Last Laugh', castSize: 2, referee: 1, falls: 4, rules: 2, format: 0, winBy: 2, special: 0, elimination: 2, timeLimit: 10 },
  6:  { name: 'Submission', castSize: 2, referee: 1, falls: 1, rules: 2, format: 0, winBy: 3, special: 0, elimination: 1, timeLimit: 10 },
  7:  { name: 'Last Man Standing', castSize: 2, referee: 1, falls: 5, rules: 0, format: 0, winBy: 0, special: 2, elimination: 0, timeLimit: 0 },
  8:  { name: 'Street Fight', castSize: 2, referee: 1, falls: 5, rules: 0, format: 0, winBy: 0, special: 1, elimination: 0, timeLimit: 0 },
  9:  { name: 'First Blood', castSize: 2, referee: 1, falls: 5, rules: 0, format: 0, winBy: 0, special: 3, elimination: 0, timeLimit: 0 },
  10: { name: 'Sumo Contest', castSize: 2, referee: 1, falls: 5, rules: 2, format: 0, winBy: 3, special: 1, elimination: 3, timeLimit: 5 },
  11: { name: 'Shoot Fight', castSize: 2, referee: 1, falls: 5, rules: 2, format: 0, winBy: 3, special: 1, elimination: 1, timeLimit: 10 },
  12: { name: 'Triple Threat', castSize: 3, referee: 1, falls: 1, rules: 2, format: 0, winBy: 2, special: 0, elimination: 2, timeLimit: 10 },
  13: { name: 'Handicap', castSize: 3, referee: 1, falls: 1, rules: 2, format: 1, winBy: 2, special: 0, elimination: 2, timeLimit: 10 },
  14: { name: 'Tag Team', castSize: 4, referee: 1, falls: 1, rules: 2, format: 2, winBy: 2, special: 0, elimination: 2, timeLimit: 10 },
  15: { name: 'Tag Elimination', castSize: 4, referee: 1, falls: 5, rules: 2, format: 2, winBy: 2, special: 0, elimination: 2, timeLimit: 0 },
  16: { name: 'Team', castSize: 4, referee: 1, falls: 1, rules: 2, format: 1, winBy: 2, special: 0, elimination: 2, timeLimit: 10 },
  17: { name: 'War', castSize: 4, referee: 1, falls: 5, rules: 0, format: 1, winBy: 2, special: 0, elimination: 0, timeLimit: 0 },
  18: { name: 'Elimination', castSize: 4, referee: 1, falls: 5, rules: 2, format: 0, winBy: 2, special: 0, elimination: 2, timeLimit: 0 },
  19: { name: 'Battle Royal', castSize: 10, referee: 0, falls: 5, rules: 0, format: 0, winBy: 0, special: 0, elimination: 3, timeLimit: 0 },
  20: { name: 'Countdown Battle Royal', castSize: 10, referee: 0, falls: 5, rules: 0, format: -2, winBy: 0, special: 0, elimination: 3, timeLimit: 1 },
  21: { name: 'Countdown Elimination', castSize: 6, referee: 0, falls: 5, rules: 2, format: -1, winBy: 2, special: 0, elimination: 2, timeLimit: 2 },
  22: { name: 'Gauntlet', castSize: 4, referee: 1, falls: 5, rules: 2, format: -1, winBy: 2, special: 0, elimination: 2, timeLimit: 0 },
  23: { name: 'Escape To Victory', castSize: 2, referee: 0, falls: 5, rules: 0, format: 0, winBy: 0, special: 0, elimination: 4, timeLimit: 0 },
  24: { name: 'Furniture Smash', castSize: 4, referee: 0, falls: 5, rules: 0, format: 0, winBy: 0, special: -1, elimination: 0, timeLimit: 0 },
  25: { name: 'Hardcore', castSize: 2, referee: 1, falls: 1, rules: 0, format: 0, winBy: 2, special: 0, elimination: 0, timeLimit: 0 }
};

// Stakes labels (Scene_Match_Setup:976-999). 1..4 crown a new belt holder;
// the belt name comes from the fed.
var STAKES = { '-1': 'Non Title', 0: 'Defend Titles', 5: 'Hair Vs Hair',
  6: 'Loser Leaves', 7: 'Mask Vs Mask' };

function clamp(v, lo, hi) { return v < lo ? lo : (v > hi ? hi : v); }

// Default setup (FFCEGMEAIBP field initialisers): Singles-adjacent defaults.
function createSetup() {
  return {
    matchType: 2,
    matchName: 'Singles',
    castSize: 2,
    referee: 1,
    falls: 5,
    rules: 2,
    format: 0,
    winBy: 2,
    special: 0,
    elimination: 2,
    timeLimitMin: 15,
    stakes: 0,
    fightStyle: 0,
    strap: 0,
    arena: 0,
    arenaVariant: 0,
    layout: 0
  };
}

var API = {
  enabled: true, // KILL SWITCH
  version: '1.0.0-we-port',
  MAX_MATCH_TYPE: MAX_MATCH_TYPE,
  MAX_CAST: MAX_CAST,
  MATCH_TYPES: MATCH_TYPES,
  FIGHT_STYLE: FIGHT_STYLE, STRAP: STRAP, FORMAT: FORMAT, FALLS: FALLS,
  RULES: RULES, WIN_BY: WIN_BY, SPECIAL: SPECIAL, ELIMINATION: ELIMINATION,
  LAYOUT: LAYOUT, STAKES: STAKES,
  create: createSetup,

  // ---- JELMGJMKKEK: apply a match-type preset. opts: {careerMode,
  // matchLength (NAEEIFNFBBO.LPNCPCPAIAF, default 2), refereesOn
  // (BNCCMMLOIML, default 1)}.
  // Time-limit bonuses (verbatim): tag format + length 2 + limit>=10 -> +5;
  // length>=3 -> +5. Cast capped at 20; referee off when referees are
  // disabled or the cast is full. Confrontation's limit is 2*matchLength.
  applyPreset: function (setup, matchType, opts) {
    try {
      if (!API.enabled) return { ok: false, reason: 'disabled' };
      if (!setup) return { ok: false, reason: 'bad-args' };
      opts = opts || {};
      var type = clamp(Math.round(matchType), 0, MAX_MATCH_TYPE);
      var p = MATCH_TYPES[type];
      var length = opts.matchLength == null ? 2 : opts.matchLength;
      setup.matchType = type;
      setup.matchName = p.name;
      setup.castSize = p.castSize;
      setup.referee = p.referee;
      setup.falls = p.falls;
      setup.rules = p.rules;
      setup.format = p.format;
      setup.winBy = p.winBy;
      setup.special = p.special;
      setup.elimination = p.elimination;
      setup.timeLimitMin = p.timeLimit === '2x' ? 2 * length : p.timeLimit;
      setup.stakes = p.stakes != null ? p.stakes : ((opts.careerMode || 0) > 0 ? 0 : -1);
      if (setup.timeLimitMin > 0 && setup.format >= 0) {
        if (setup.format === 2 && length === 2 && setup.timeLimitMin >= 10) setup.timeLimitMin += 5;
        if (length >= 3) setup.timeLimitMin += 5;
      }
      if (setup.castSize > MAX_CAST) setup.castSize = MAX_CAST;
      if (opts.refereesOn === 0 || setup.castSize >= MAX_CAST) setup.referee = 0;
      return { ok: true, matchType: type, name: p.name };
    } catch (e) { return { ok: false, reason: 'preset-failed', error: String(e && e.message || e) }; }
  },

  // ---- Option setters with the scene's ranges (ODONMLDCHHF min/max args).
  setFightStyle: function (s, v) { if (!s) return { ok: false, reason: 'bad-args' }; s.fightStyle = clamp(Math.round(v), 0, 2); return { ok: true, fightStyle: s.fightStyle }; },
  setStrap: function (s, v) { if (!s) return { ok: false, reason: 'bad-args' }; s.strap = clamp(Math.round(v), 0, 2); return { ok: true, strap: s.strap }; },
  setFormat: function (s, v) { if (!s) return { ok: false, reason: 'bad-args' }; s.format = clamp(Math.round(v), -2, 2); return { ok: true, format: s.format }; },
  setFalls: function (s, v) { if (!s) return { ok: false, reason: 'bad-args' }; s.falls = clamp(Math.round(v), 0, 5); return { ok: true, falls: s.falls }; },
  setTimeLimit: function (s, v) { if (!s) return { ok: false, reason: 'bad-args' }; s.timeLimitMin = clamp(Math.round(v), 0, 30); return { ok: true, timeLimitMin: s.timeLimitMin }; },
  setStakes: function (s, v) { if (!s) return { ok: false, reason: 'bad-args' }; s.stakes = clamp(Math.round(v), -1, 7); return { ok: true, stakes: s.stakes }; },
  setRules: function (s, v) { if (!s) return { ok: false, reason: 'bad-args' }; s.rules = clamp(Math.round(v), 0, 2); return { ok: true, rules: s.rules }; },
  setWinBy: function (s, v) { if (!s) return { ok: false, reason: 'bad-args' }; s.winBy = clamp(Math.round(v), 0, 3); return { ok: true, winBy: s.winBy }; },
  setSpecial: function (s, v) { if (!s) return { ok: false, reason: 'bad-args' }; s.special = clamp(Math.round(v), -1, 3); return { ok: true, special: s.special }; },
  setElimination: function (s, v) { if (!s) return { ok: false, reason: 'bad-args' }; s.elimination = clamp(Math.round(v), 0, 4); return { ok: true, elimination: s.elimination }; },
  setLayout: function (s, v) { if (!s) return { ok: false, reason: 'bad-args' }; s.layout = clamp(Math.round(v), -1, 1); return { ok: true, layout: s.layout }; },
  setArena: function (s, v, maxArena) { if (!s) return { ok: false, reason: 'bad-args' }; s.arena = clamp(Math.round(v), 0, maxArena == null ? 100 : maxArena); return { ok: true, arena: s.arena }; },

  // ---- Stakes label (belt name needed for 1..4).
  stakesLabel: function (setup, beltName) {
    if (!setup) return '';
    if (setup.stakes >= 1 && setup.stakes <= 4) return 'Crown New ' + (beltName || ('Title ' + setup.stakes));
    return STAKES[setup.stakes] || ('Stakes ' + setup.stakes);
  },

  // ---- Time-limit label: "N minutes", "None", or "Gauntlet" (intervals
  // format with no limit). The field label itself is "Intervals" for
  // interval formats, "Time Limit" otherwise.
  timeLimitLabel: function (setup) {
    if (!setup) return '';
    if (setup.timeLimitMin === 0) {
      if (setup.format < 0) return 'Gauntlet';
      return 'None';
    }
    return setup.timeLimitMin + ' minutes';
  },
  timeLimitFieldLabel: function (setup) {
    return setup && setup.format < 0 ? 'Intervals' : 'Time Limit';
  },

  // ---- PINELIAMNBN(1): the "how to win" summary sentence. Verbatim strings
  // + the exact override order (later rules overwrite earlier ones).
  winSummary: function (setup) {
    if (!setup) return '';
    var who = setup.format > 0 ? 'team' : 'wrestler';
    var text = '';
    if (setup.falls === 0) {
      text = 'This match has no aim and will continue until you choose to leave.';
    }
    if (setup.falls === 1 || setup.falls === 4) {
      text = setup.falls === 1 ? 'The first ' + who + ' to ' : 'The LAST ' + who + ' to ';
      if (setup.winBy === 0) text += 'score a fall will win.';
      if (setup.winBy === 1) text += 'pin their opponent will win.';
      if (setup.winBy === 2) text += 'score a pin or submission will win.';
      if (setup.winBy === 3) text += 'score a submission will win.';
    }
    if (setup.falls === 2) text = 'The first ' + who + ' to score 2 falls will win.';
    if (setup.falls === 3) text = 'The ' + who + ' that scores the most falls in ' + setup.timeLimitMin + ' minutes will win.';
    if (setup.falls === 5) {
      if (setup.winBy === 1) text = 'Opponents can only be eliminated by being pinned.';
      if (setup.winBy === 2) text = 'Opponents can be eliminated by pin or submission.';
      if (setup.winBy === 3) text = 'Opponents can only be eliminated by submission.';
    }
    if (setup.special === 1) text = 'Wrestlers found to have no health will be eliminated.';
    if (setup.special === 2) text = 'Wrestlers who stay down for a count of 10 will be eliminated.';
    if (setup.special >= 3) text = 'Wrestlers found to be bleeding excessively will be eliminated.';
    if (setup.winBy === 3 && setup.special > 0) text = 'Opponents can be defeated by submission or stoppage.';
    if (setup.special < 0) {
      text = 'Falls are scored by smashing opponents through furniture.';
      if (setup.falls === 5) text = 'Wrestlers that are smashed through furniture will be eliminated.';
    }
    if (setup.falls > 0 && setup.winBy === 0 && setup.special === 0 && setup.elimination === 0) {
      text = 'There is no way of winning this match.';
      if (setup.rules === 2) text = 'Opponents can only be eliminated by disqualification.';
    }
    if (setup.winBy === 0 && setup.special === 0 && setup.elimination >= 1 && setup.elimination <= 2) {
      text = 'Opponents can only be eliminated by count out.';
    }
    if (setup.elimination === 3) text = 'Wrestlers thrown out of the ring will be eliminated.';
    if (setup.elimination === 4) text = 'The first wrestler to escape to the outside will win.';
    return text;
  },

  // ---- PINELIAMNBN(2): the "rules" summary sentence. NOTE the verbatim
  // quirk: for Surprise Intervals (format -2) the interval sentence is
  // computed and then OVERWRITTEN by the "doubled by surprise entrants"
  // line — the port reproduces that overwrite.
  rulesSummary: function (setup) {
    if (!setup) return '';
    var text = '';
    if (setup.rules === 0) text = 'Falls count anywhere and there are no disqualifications.';
    if (setup.rules === 1) text = 'There are no disqualifications, but falls only count inside the ring.';
    if (setup.rules === 2) text = 'The contest must stay inside the ring, where weapons are illegal.';
    if (setup.fightStyle === 1) text = 'Grappling is forbidden, as only strikes may be used.';
    if (setup.fightStyle === 2) text = 'Strikes are forbidden, as only grapples may be used.';
    if (setup.format === -1) {
      if (setup.timeLimitMin === 0) text = 'Defeated opponents will be replaced by a new one.';
      if (setup.timeLimitMin === 1) text = 'A new opponent will enter the match every minute.';
      if (setup.timeLimitMin > 1) text = 'A new opponent will enter the match every ' + setup.timeLimitMin + ' minutes.';
    }
    if (setup.format === -2) {
      if (setup.timeLimitMin === 0) text = 'Defeated opponents will be replaced by a surprise replacement.';
      if (setup.timeLimitMin === 1) text = 'A mystery opponent will enter the match every minute.';
      if (setup.timeLimitMin > 1) text = 'A mystery opponent will enter the match every ' + setup.timeLimitMin + ' minutes.';
      text = 'The advertised participants will be doubled by surprise entrants.';
    }
    return text;
  },

  // ---- CADGOLBBAEC: is a char already in the cast? Returns the cast slot
  // (1-based) or 0. cast: array of char ids (1-based, cast[0] unused).
  castSlotOf: function (cast, charId) {
    if (!cast) return 0;
    for (var i = 1; i < cast.length; i++) if (cast[i] === charId) return i;
    return 0;
  },

  // ---- Team split for team formats (JHADAFNNIPC): first half team 1,
  // second half team 2. Individuals: everyone is their own team (0).
  teamOf: function (setup, slotIndex) {
    if (!setup || setup.format <= 0) return 0;
    return slotIndex <= Math.floor(setup.castSize / 2) ? 1 : 2;
  },

  status: function () {
    return { ok: true, enabled: API.enabled, version: API.version,
             matchTypes: MAX_MATCH_TYPE + 1, maxCast: MAX_CAST };
  }
};

root.WE_MATCH_SETUP = API;
if (typeof module !== 'undefined' && module.exports) module.exports = API;
})(typeof window !== 'undefined' ? window : (typeof globalThis !== 'undefined' ? globalThis : this));
