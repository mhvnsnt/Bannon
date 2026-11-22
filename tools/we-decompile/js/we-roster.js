// BANNON · Wrestling Empire port — Roster (promotions)
// Port of Roster.cs (Wrestling Empire decompile, ilspycmd 8.2; source:
// mhvnsnt/game-reverse-engineering teardown/wrestling-empire/decompiled/
// Assembly-CSharp/, commit a27f6f1e30).
//
// A Roster is one promotion ("fed"): its roster list, champions + 10-deep
// title histories, belt names/colours, booker/owner, territory, rating
// (60..99), rank and bank. Fed defaults (PIMGMPBCODM) are verbatim —
// including the WE promotion names, which Bannon re-skins via FED_DEFAULTS
// overrides (the God Within bridge maps WE fed ids onto Bannon promotions;
// see we-godwithin-bridge.js). The port keeps WE's data intact so the sim
// numbers reproduce; presentation mapping lives in the bridge.
//
// Brick pattern: append-only module, kill switch (WE_ROSTER.enabled),
// never-throws {ok, reason} contract on mutating ops. Pure logic.
(function (root) {
'use strict';
if (root.WE_ROSTER) return; // idempotent — never double-install

var NO_FEDS = 10;
var SCHOOL_FED = 9;
var FED_LIMIT = 48;
var RATING_MIN = 60, RATING_MAX = 99;

// Fed defaults (PIMGMPBCODM). Belt names default to
// Heavyweight/Middleweight/Lightweight/Tag Team; overrides per fed below.
// champ slots: champ[title][1] = holder, [2..10] = past holders (newest first).
// champ[5] is the tag partner slot (title 4's second holder).
var FED_DEFAULTS = {
  0:  { name: 'Legends', shortName: 'LEG', rating: 95, home: 0, colour: [0.5, 0.5, 0.5] },
  1:  { name: 'Wrestling Revolution', shortName: 'WR', rating: 70, home: 16,
        colour: [1, 0.8, 0.1],
        belts: { 1: { name: 'World', colour: [1, 0.25, 0.25] },
                 2: { name: 'Inter', colour: [0.6, 0.8, 1] },
                 3: { name: 'Lightweight', colour: [1, 0.5, 0.5] },
                 4: { name: 'Tag Team', colour: [1, 0.7, 0.4] } } },
  2:  { name: 'All American Wrestling', shortName: 'AAW', rating: 90, home: 7,
        colour: [0.1, 0.1, 0.9],
        belts: { 1: { name: 'World' }, 2: { name: 'United States' }, 3: { name: "Women's" } } },
  3:  { name: 'Strong Style Wrestling', shortName: 'SSW', rating: 75, home: 10,
        colour: [0.75, 0.5, 1],
        belts: { 1: { name: 'World' }, 2: { name: 'Television' } } },
  4:  { name: 'Rising Sun Puroresu', shortName: 'RSP', rating: 85, home: 24,
        colour: [1, 0.5, 0.1],
        belts: { 1: { name: 'International' }, 2: { name: 'Super Junior' }, 3: { name: 'Joshi' } } },
  5:  { name: 'Maple Leaf Grappling', shortName: 'MLG', rating: 80, home: 2,
        colour: [0.9, 0.9, 0.9],
        belts: { 1: { name: 'World' }, 2: { name: 'Television' }, 3: { name: "Women's" } } },
  6:  { name: 'Super Lucha Libre', shortName: 'SLL', rating: 80, home: 12,
        colour: [0.1, 0.9, 0.1],
        belts: { 1: { name: 'Heavyweight' }, 2: { name: 'Cruiserweight' }, 3: { name: 'Featherweight' } } },
  7:  { name: 'Federation Online', shortName: 'FedOn', rating: 90, home: 8,
        colour: [0.9, 0.1, 0.1],
        belts: { 1: { name: 'Universal' }, 2: { name: 'Intercontinental' }, 3: { name: "Women's" } } },
  8:  { name: 'Weekend Warriors', shortName: 'MMA', rating: 90, home: 9,
        colour: [0.5, 0.5, 0.5] },
  9:  { name: 'Wrestling School', shortName: 'School', rating: 65, home: 0,
        colour: [0.6, 0.4, 0.2],
        belts: { 1: { name: 'Post Graduate', colour: [1, 0.8, 0.1] },
                 2: { name: 'Under Graduate', colour: [0.6, 0.4, 0.2] },
                 3: { name: 'Co Ed', colour: [1, 1, 1] },
                 4: { name: 'Group Project', colour: [0, 0, 0] } } },
  10: { name: 'Hollywood', shortName: 'Hollywood', rating: 95, home: 9,
        colour: [0.5, 0.5, 0.5] }
};
var DEFAULT_BELTS = { 1: 'Heavyweight', 2: 'Middleweight', 3: 'Lightweight', 4: 'Tag Team' };

function randInt(min, max, rng) {
  var r = rng || Math.random;
  return Math.floor(r() * (max - min + 1)) + min;
}
function randRange(min, max, rng) {
  var r = rng || Math.random;
  return min + r() * (max - min);
}
function roundTo(v, step) {
  if (!step || step <= 0) return Math.round(v);
  return Math.round(v / step) * step;
}
function clamp(v, lo, hi) { return v < lo ? lo : (v > hi ? hi : v); }
function lerp(a, b, t) { return a + (b - a) * t; }

// Roster.cs:7-51 — schema. champ[title][slot], title 0..5, slot 1..10
// (title 0 unused for belts; title 5 = tag partner). champDate mirrors it.
function createRoster(id) {
  var champ = [], champDate = [];
  for (var t = 0; t <= 5; t++) {
    champ[t] = new Array(11).fill(0);
    champDate[t] = new Array(11).fill('');
  }
  return {
    id: id || 0,
    name: '', shortName: '',
    size: 0,
    roster: new Array(FED_LIMIT + 1).fill(0), // 1-based
    champ: champ,
    champDate: champDate,
    beltName: ['', '', '', '', ''],
    beltR: [0, 0, 0, 0, 0], beltG: [0, 0, 0, 0, 0], beltB: [0, 0, 0, 0, 0],
    booker: 0, owner: 0,
    territory: 0,
    colourR: 0.5, colourG: 0.5, colourB: 0.5,
    rating: 70, oldRating: 70,
    rank: 0, oldRank: 0,
    bank: 0,
    home: 0
  };
}

var API = {
  enabled: true, // KILL SWITCH
  version: '1.0.0-we-port',
  NO_FEDS: NO_FEDS, SCHOOL_FED: SCHOOL_FED, FED_LIMIT: FED_LIMIT,
  FED_DEFAULTS: FED_DEFAULTS,
  create: createRoster,

  // ---- PIMGMPBCODM: initialise a fed from its defaults. bank starts at
  // the fed-value formula (PAPKCMOKNIM). emptyRoster: start with size 0.
  init: function (fedId, emptyRoster) {
    var fed = createRoster(fedId);
    var d = FED_DEFAULTS[fedId] || {};
    fed.beltName = ['', DEFAULT_BELTS[1], DEFAULT_BELTS[2], DEFAULT_BELTS[3], DEFAULT_BELTS[4]];
    fed.name = d.name || ('Fed ' + fedId);
    fed.shortName = d.shortName || fed.name;
    fed.rating = d.rating || 70;
    fed.home = d.home || 0;
    if (d.colour) { fed.colourR = d.colour[0]; fed.colourG = d.colour[1]; fed.colourB = d.colour[2]; }
    if (d.belts) {
      for (var t in d.belts) {
        fed.beltName[t] = d.belts[t].name;
        if (d.belts[t].colour) {
          fed.beltR[t] = d.belts[t].colour[0];
          fed.beltG[t] = d.belts[t].colour[1];
          fed.beltB[t] = d.belts[t].colour[2];
        }
      }
    }
    fed.oldRating = fed.rating;
    fed.rank = fedId;
    fed.oldRank = fed.rank;
    fed.bank = API.fedValue(fedId, fed.rating);
    if (emptyRoster) { fed.size = 0; fed.roster = new Array(FED_LIMIT + 1).fill(0); }
    return fed;
  },

  // ---- PAPKCMOKNIM: fed value from rating: (r-40)^3 * (r-40)*0.05,
  // fed 10 doubles it, fed 0 is 0. Rounded to the nearest 100.
  fedValue: function (fedId, rating) {
    var r = rating - 40;
    var v = r * r * r * r * 0.05;
    if (fedId === 10) v *= 2;
    if (fedId === 0) v = 0;
    return roundTo(Math.round(v), 100);
  },

  // ---- LNODBEMGJCD: random roster member (0 if empty).
  randomMember: function (fed, rng) {
    if (!fed || fed.size <= 0) return 0;
    return fed.roster[randInt(1, fed.size, rng)];
  },

  // ---- DGFCCGOPALO: roster slot of a char (0 if not on the roster).
  slotOf: function (fed, charId) {
    if (!fed) return 0;
    for (var i = 1; i <= fed.size; i++) if (fed.roster[i] === charId) return i;
    return 0;
  },

  // ---- BIDMDHABIGJ: remove a char (shift down, size--).
  remove: function (fed, charId) {
    try {
      if (!API.enabled) return { ok: false, reason: 'disabled' };
      if (!fed) return { ok: false, reason: 'bad-args' };
      var slot = API.slotOf(fed, charId);
      if (slot > 0) {
        for (var i = slot; i < fed.size; i++) fed.roster[i] = fed.roster[i + 1];
        fed.roster[fed.size] = 0;
        fed.size--;
      }
      return { ok: true, removed: slot > 0, size: fed.size };
    } catch (e) { return { ok: false, reason: 'remove-failed', error: String(e && e.message || e) }; }
  },

  // ---- add (HOIEFGAPONH's fed side): append at size+1. Refuses when full.
  add: function (fed, charId) {
    try {
      if (!API.enabled) return { ok: false, reason: 'disabled' };
      if (!fed || !charId) return { ok: false, reason: 'bad-args' };
      if (fed.size >= FED_LIMIT) return { ok: false, reason: 'fed-full', size: fed.size };
      fed.size++;
      fed.roster[fed.size] = charId;
      return { ok: true, slot: fed.size };
    } catch (e) { return { ok: false, reason: 'add-failed', error: String(e && e.message || e) }; }
  },

  // ---- ENILFPLDMFM: count of women on the roster (or % when asPercent).
  countWomen: function (fed, rosterById, asPercent) {
    if (!fed || !rosterById) return 0;
    var n = 0;
    for (var i = 1; i <= fed.size; i++) {
      var c = rosterById[fed.roster[i]];
      if (c && c.gender > 0) n++;
    }
    if (asPercent) return fed.size ? Math.round((n / fed.size) * 100) : 0;
    return n;
  },

  // ---- CEHILACADNN: count of faces (heel==0) on the roster (or %).
  countFaces: function (fed, rosterById, asPercent) {
    if (!fed || !rosterById) return 0;
    var n = 0;
    for (var i = 1; i <= fed.size; i++) {
      var c = rosterById[fed.roster[i]];
      if (c && c.heel === 0) n++;
    }
    if (asPercent) return fed.size ? Math.round((n / fed.size) * 100) : 0;
    return n;
  },

  // ---- GOJBCMJNOLL: payroll. Plain: sum of salaries. workedOnly: only
  // counts members who worked / have clause 4 / are injured with clause 5
  // (and are not absent): worked==0 -> salary, worked>0 -> salary*worked,
  // worked<0 -> salary/2.
  payroll: function (fed, rosterById, workedOnly) {
    if (!fed || !rosterById) return 0;
    var total = 0;
    for (var i = 1; i <= fed.size; i++) {
      var c = rosterById[fed.roster[i]];
      if (!c) continue;
      if (workedOnly) {
        if ((c.worked !== 0 || c.clause === 4 || (c.injury !== 0 && c.clause === 5)) && c.absent >= 0) {
          if (c.worked === 0) total += c.salary;
          if (c.worked > 0) total += c.salary * c.worked;
          if (c.worked < 0) total += Math.floor(c.salary / 2);
        }
      } else {
        total += c.salary;
      }
    }
    return total;
  },

  // ---- MIDHGBFOMOH: roster average: 0 health, 1..6 stat, 7 overall, 8 age.
  average: function (fed, rosterById, what, weChar) {
    if (!fed || !rosterById) return 0;
    var sum = 0, n = 0;
    for (var i = 1; i <= fed.size; i++) {
      var c = rosterById[fed.roster[i]];
      if (!c) continue;
      if (what === 0) sum += c.health;
      else if (what >= 1 && what <= 6) sum += c.stat[what];
      else if (what === 7 && weChar) sum += weChar.overall(c);
      else if (what === 8 && weChar) sum += weChar.ageNow(c, 1, 0);
      else if (what === 8) sum += c.age;
      n++;
    }
    return n ? sum / n : 0;
  },

  // ---- FPLEDLCKLCA: move the fed rating toward a target. Lerp 10% (20% if
  // strength>=2); show types 5/6 add +1; the move is at least 1 point in
  // the target's direction; rating stays 60..99.
  moveRating: function (fed, target, strength) {
    try {
      if (!API.enabled) return { ok: false, reason: 'disabled' };
      if (!fed || !isFinite(target)) return { ok: false, reason: 'bad-args' };
      var t = clamp(target, RATING_MIN, RATING_MAX);
      var f = strength >= 2 ? 0.2 : 0.1;
      var next = lerp(fed.rating, t, f);
      if ((strength === 5 || strength === 6) && next < RATING_MAX) next += 1;
      if (t > fed.rating && next < fed.rating + 1 && fed.rating < RATING_MAX) next = fed.rating + 1;
      if (t < fed.rating && next > fed.rating - 1 && fed.rating > RATING_MIN) next = fed.rating - 1;
      var before = fed.rating;
      fed.rating = next;
      return { ok: true, before: before, after: fed.rating };
    } catch (e) { return { ok: false, reason: 'rating-failed', error: String(e && e.message || e) }; }
  },

  // ---- EGIGCIPNDCJ: crown a champion. Shifts the title history down
  // (slots 2..10), sets champ[title][1]; title 0 also sets fed booker;
  // title 4 also sets champ[5][1] (tag partner). Refuses if the holder
  // already holds it (titles 1..3) or already holds a tag title when the
  // new title is the tag title. dateStr: the reign-start date label.
  crown: function (fed, title, charId, partnerId, dateStr, rosterById, weChar) {
    try {
      if (!API.enabled) return { ok: false, reason: 'disabled' };
      if (!fed || !charId || title < 0 || title > 4) return { ok: false, reason: 'bad-args' };
      var c = rosterById ? rosterById[charId] : null;
      if (c && weChar) {
        var alreadyTag = weChar.titleHeld(c, {
          1: fed.champ[1][1], 2: fed.champ[2][1], 3: fed.champ[3][1],
          4: fed.champ[4][1], 5: fed.champ[5][1]
        }, 4) !== 0;
        if ((title > 3 || fed.champ[title][1] === charId) &&
            (title < 4 || alreadyTag) &&
            (title < 4 || !partnerId || (rosterById[partnerId] &&
              weChar.titleHeld(rosterById[partnerId], {
                1: fed.champ[1][1], 2: fed.champ[2][1], 3: fed.champ[3][1],
                4: fed.champ[4][1], 5: fed.champ[5][1]
              }, 4) !== 0))) {
          return { ok: false, reason: 'already-champion' };
        }
      }
      for (var s = 10; s >= 2; s--) {
        fed.champ[title][s] = fed.champ[title][s - 1];
        if (title === 4) fed.champ[5][s] = fed.champ[5][s - 1];
        fed.champDate[title][s] = fed.champDate[title][s - 1];
      }
      fed.champ[title][1] = charId;
      if (title === 0) fed.booker = charId;
      if (title === 4) fed.champ[5][1] = partnerId || 0;
      fed.champDate[title][1] = dateStr || '';
      return { ok: true, title: title, holder: charId, partner: partnerId || 0 };
    } catch (e) { return { ok: false, reason: 'crown-failed', error: String(e && e.message || e) }; }
  },

  // ---- NCNHMBFKKPK: pick a champion candidate for a title. Title 0 picks
  // a booker (older non-wrestlers preferred, never the current booker);
  // title 1 wants high popularity, title 2 wants skill+agility, title 3
  // wants women, title 4+ wants someone with a team. Rejects ineligible
  // chars (BENEBMIOFBD), existing champions, non-wrestlers (titles>0),
  // and the player/booker chars. 100 tries, threshold relaxes as it goes.
  pickChampion: function (fed, title, rosterById, opts, rng, weChar) {
    if (!fed || !rosterById) return 0;
    opts = opts || {};
    var num = 0, tries = 0, ok = 0;
    var threshold = 90;
    do {
      num = API.randomMember(fed, rng);
      var c = rosterById[num];
      ok = 1;
      tries++;
      if (!c) { ok = 0; continue; }
      if (title === 0) {
        if (threshold > 60) threshold = 60;
        if (randInt(0, weChar ? weChar.ageNow(c, 1, 0) : c.age, rng) < threshold) { ok = 0; threshold -= 1; }
        if (num === fed.booker) ok = 0;
        if (c.role === 1 && randInt(0, 4, rng) > 0) ok = 0;
      }
      if (title === 1 && weChar && randRange(50, threshold, rng) > weChar.overall(c, 1)) { ok = 0; threshold -= 1; }
      if (title === 2 && randRange(50, threshold, rng) > (c.stat[3] + c.stat[4]) / 2) { ok = 0; threshold -= 1; }
      if (title === 3 && c.gender === 0 && randInt(0, 10, rng) > 0) ok = 0;
      if (title >= 4) {
        if (c.relationship[2] === 0 && randInt(0, 3, rng) > 0) ok = 0;
        if (c.relationship[2] + c.relationship[3] === 0 && randInt(0, 1, rng) > 0) ok = 0;
        if (c.relationship[1] + c.relationship[2] + c.relationship[3] === 0 && randInt(0, 1, rng) > 0) ok = 0;
      }
      if (weChar && !weChar.titleEligible(c, title, fed.beltName[3])) ok = 0;
      if (weChar && weChar.titleHeld(c, {
        1: fed.champ[1][1], 2: fed.champ[2][1], 3: fed.champ[3][1],
        4: fed.champ[4][1], 5: fed.champ[5][1]
      }) > 0) ok = 0;
      if (title > 0 && c.role !== 1) ok = 0;
      if (num === opts.playerId || num === opts.bookerId) ok = 0;
    } while (tries < 100 && ok === 0);
    return num;
  },

  // ---- GJOGCKNBPIM: pick a healthy available wrestler for a match slot:
  // not absent/injured, role 1; prefers not-worked and health>=50 (first 50 tries).
  pickAvailable: function (fed, rosterById, rng) {
    if (!fed || !rosterById) return 0;
    var num = 0, tries = 0, ok = 0;
    do {
      num = API.randomMember(fed, rng);
      var c = rosterById[num];
      tries++;
      ok = 1;
      if (!c || c.absent !== 0 || c.injury !== 0 || c.role !== 1) ok = 0;
      if (tries < 50 && c && (c.worked > 0 || c.health < 50)) ok = 0;
    } while (tries < 100 && ok === 0);
    return num;
  },

  // ---- GEEEKGNBGKD: pick a random member with a given role. Role 3
  // (referee) accepts any non-wrestler 1/3 of the time, and the booker at
  // the school / in booker mode; in career mode it rejects anyone with a
  // relationship to the player star. Returns 0 when nothing fits.
  pickByRole: function (fed, role, rosterById, opts, rng, weChar) {
    if (!fed || !rosterById) return 0;
    opts = opts || {};
    var num = 0, tries = 0, ok = 0;
    do {
      num = API.randomMember(fed, rng);
      var c = rosterById[num];
      tries++;
      ok = 1;
      if (!c || c.role !== role) ok = 0;
      if (role === 3 && c) {
        if (c.role !== 1 && randInt(0, 2, rng) === 0) ok = 1;
        if (num === fed.booker && (fed.id === SCHOOL_FED || (opts.careerMode === 2 && fed.id === opts.playerFed))) ok = 1;
        if (opts.careerMode === 1 && opts.starId && weChar &&
            weChar.relationshipValue(c, rosterById[opts.starId], 1, false) !== 0) ok = 0;
      }
    } while (tries < fed.size * 2 && num > 0 && ok === 0);
    return ok ? num : 0;
  },

  // ---- DCBBAJADDFH: fill vacant titles/booker. Keeps current holders who
  // are still on the fed; otherwise picks candidates (title 4's partner
  // comes from the new holder's tag partner picker). Fed 8 has no tag
  // titles; feds 0/10 only fill the booker slot (title 0, fed 0 only).
  // partnerPicker(holderId): returns a tag partner id (WE_CHARACTER partner
  // logic lives in the caller).
  fillVacancies: function (fed, rosterById, opts, rng, weChar, partnerPicker, dateStr) {
    try {
      if (!API.enabled) return { ok: false, reason: 'disabled' };
      if (!fed || !rosterById) return { ok: false, reason: 'bad-args' };
      opts = opts || {};
      var kept = [fed.booker];
      for (var i = 1; i <= 5; i++) kept[i] = fed.champ[i][1];
      var filled = [];
      for (var t = 0; t <= 4; t++) {
        if ((fed.id <= 0 || fed.id >= NO_FEDS) && (t !== 0 || fed.id <= 0)) continue;
        var holder = kept[t];
        if (!holder || !rosterById[holder] || rosterById[holder].fed !== fed.id) {
          holder = API.pickChampion(fed, t, rosterById, opts, rng, weChar);
        }
        if (fed.id === 8 && t >= 4) holder = 0;
        if (holder <= 0) continue;
        var partner = 0;
        if (t === 4) {
          partner = kept[5];
          if (holder !== kept[t] && partnerPicker) partner = partnerPicker(holder) || 0;
        }
        var r = API.crown(fed, t, holder, partner, dateStr, rosterById, weChar);
        if (r.ok) filled.push({ title: t, holder: holder, partner: partner });
      }
      return { ok: true, filled: filled };
    } catch (e) { return { ok: false, reason: 'fill-failed', error: String(e && e.message || e) }; }
  },

  status: function () {
    return { ok: true, enabled: API.enabled, version: API.version,
             feds: NO_FEDS, fedLimit: FED_LIMIT };
  }
};

root.WE_ROSTER = API;
if (typeof module !== 'undefined' && module.exports) module.exports = API;
})(typeof window !== 'undefined' ? window : (typeof globalThis !== 'undefined' ? globalThis : this));
