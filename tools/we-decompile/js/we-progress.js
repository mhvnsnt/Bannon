// BANNON · Wrestling Empire port — Progress (career / calendar / booking)
// Port of Progress.cs (3,129 lines) + Character.KJMGEOPAOKK (opponent
// picker) + NAEEIFNFBBO.OHLEIAPHGOH / DMAPPBHPHKD (money + ordinal text)
// (Wrestling Empire decompile, ilspycmd 8.2; source:
// mhvnsnt/game-reverse-engineering teardown/wrestling-empire/decompiled/
// Assembly-CSharp/, commit a27f6f1e30).
//
// Progress is the career state: a 48-week year (4 weeks per month, 12
// months), per-week show/opponent/match/gimmick/promo/result/attendance/
// rating/profit arrays, bank, missions, trophies and the hall of fame.
// Modes (NAEEIFNFBBO.CBMHGKFFHJE): 0 = exhibition, 1 = wrestler career,
// 2 = booker career.
//
// NOT PORTED (see docs/port/WE-PORT.md): EEANPLJLLMA's full promo table
// (lines ~560-1125 of Progress.cs — 114 promo-id assignments whose text
// lives in NEGAFEHECNL.cs, 1.17 MB, not in this pull); HIKKPDLNGNA's
// real-time clock tick (Unity Input/seconds); the Card/segment booking
// calls (PDBLBLFNDHE/JCIMNMHADEE depend on Card.cs segment objects);
// MGPKKCMAAGE's live-match hand-off (FFCEGMEAIBP/World arena state).
// assignPromo() ports the opening branches read in this lane and is
// marked PARTIAL. Gimmick ids are opaque numbers (0-103) — their
// meanings live in Card.cs/NEGAFEHECNL.cs and are NOT invented here.
//
// Brick pattern: append-only module, kill switch (WE_PROGRESS.enabled),
// never-throws {ok, reason} contract on mutating ops. Pure logic —
// randomness goes through an injectable rng (default Math.random).
(function (root) {
'use strict';
if (root.WE_PROGRESS) return; // idempotent — never double-install

var WEEKS_PER_YEAR = 48;
var WEEKS_PER_MONTH = 4;
var NO_FEDS = 10;
var SCHOOL_FED = 9;
var NO_CHARS = 350;
var MAX_MATCH_TYPE = 25;

// Show codes (NDJENMEHCOE). Negative = no wrestling that week.
var SHOW = { COURT: -2, INJURED: -1, NONE: 0, TV: 1, PPV: 2,
  TOURNAMENT: 3, INTERPROMO: 4, CHARITY: 5, MEMORIAL: 6 };
var MODE = { EXHIBITION: 0, WRESTLER: 1, BOOKER: 2 };

var MONTH_NAMES = ['', 'January', 'February', 'March', 'April', 'May',
  'June', 'July', 'August', 'September', 'October', 'November', 'December'];

function randInt(min, max, rng) {
  var r = rng || Math.random;
  return Math.floor(r() * (max - min + 1)) + min;
}
function randRange(min, max, rng) {
  var r = rng || Math.random;
  return min + r() * (max - min);
}
function clamp(v, lo, hi) { return v < lo ? lo : (v > hi ? hi : v); }
function arr49(fill) {
  var a = new Array(49);
  for (var i = 0; i < 49; i++) a[i] = fill;
  return a;
}
function arr11(fill) {
  var a = new Array(11);
  for (var i = 0; i < 11; i++) a[i] = fill;
  return a;
}
function ok(v) { return { ok: true, value: v }; }
function fail(reason) { return { ok: false, reason: reason }; }

// ---- DMAPPBHPHKD: ordinal suffix ("1st", "2nd", "3rd", "4th"; 11/12/13
// are the exception, checked against the last digit of the string).
function ordinal(n) {
  var s = String(n);
  var last = s.charAt(s.length - 1);
  var r = n + 'th';
  if (last === '1' && n !== 11) r = n + 'st';
  if (last === '2' && n !== 12) r = n + 'nd';
  if (last === '3' && n !== 13) r = n + 'rd';
  return r;
}

// ---- OHLEIAPHGOH: money string with thousands separators. FAITHFUL
// QUIRK: the C# rounds to the nearest million/billion (Mathf.RoundToInt
// on the divisions), so e.g. $1,500,000 formats as "$2,000,000".
function money(symbol, value) {
  var neg = 0;
  if (value < 0) { neg = 1; value = -value; }
  var billions = Math.round(value / 1000000000); if (billions < 0) billions = 0;
  var millions = Math.round(value / 1000000);    if (millions < 0) millions = 0;
  var thousands = Math.round((value - millions * 1000000) / 1000);
  if (thousands < 0) thousands = 0;
  var units = Math.round(value - (millions * 1000000 + thousands * 1000));
  if (units < 0) units = 0;
  function pad3(n) { return ('00' + n).slice(-3); }
  var t = String(units);
  var t2 = thousands > 0 ? String(thousands) : '';
  var t3 = millions > 0 ? String(millions) : '';
  var t4 = billions > 0 ? String(billions) : '';
  if (thousands > 0 || millions > 0 || billions > 0) t = ',' + pad3(units);
  if (millions > 0 || billions > 0) t2 = ',' + pad3(thousands);
  if (billions > 0) t3 = ',' + pad3(millions);
  var out = symbol + t4 + t3 + t2 + t;
  return neg ? '-' + out : out;
}

// ---- PAFPKEILCDE: month (1-12) of week-of-year (1-48).
function monthOfWeek(week) {
  var m = 1, w = week;
  while (w > 0) { w -= 4; if (w > 0) m++; }
  return m;
}
// ---- CLNPDMEMOCP: week-in-month (1-4) of week-of-year.
function weekInMonth(week) { return week - 4 * (monthOfWeek(week) - 1); }
// ---- ICNGJHENMEN: week-of-year from month + week-in-month.
function weekOfYear(month, weekOfMonth) { return (month - 1) * 4 + weekOfMonth; }
// ---- LAKCOMFCBKL: month name.
function monthName(m) { return MONTH_NAMES[m] || ''; }

// ---- CNAMECMHPLK(date, year, showWeek=1): "1st week of January 2026".
// showWeek 0 suppresses the "Nth week of " prefix; a year of 0 omits it.
function dateText(week, year, showWeek) {
  if (showWeek === undefined) showWeek = 1;
  var text = '';
  var wim = weekInMonth(week);
  if (wim > 0 && showWeek !== 0) {
    text = ordinal(wim) + ' ';
    if (showWeek > 0) text += 'week of ';
  }
  var m = monthOfWeek(week);
  if (m > 0) text += monthName(m);
  if (year > 0) text = text + ' ' + year;
  return text;
}

// ---- EIPNEGNCGLN: duration text for a week count ("1 year and 3 weeks").
function durationText(weeks) {
  var text = '';
  var years = 0;
  while (weeks >= 48) { weeks -= 48; years++; }
  if (years === 1) text = '1 year';
  if (years > 1) text = years + ' years';
  if (years > 0) {
    if (weeks === 1) text += ' and 1 week';
    if (weeks > 1) text = text + ' and ' + weeks + ' weeks';
  } else {
    if (weeks === 1) text = '1 week';
    if (weeks > 1) text = weeks + ' weeks';
  }
  return text;
}

// ---- HEPPCLJCKHM: career start date from a real calendar date.
// Week-in-month from day-of-month (1-7 -> 1, 8-14 -> 2, 15-21 -> 3, 22+ -> 4).
function careerDateFromRealDate(d) {
  var day = d.getDate();
  var wim = 1;
  if (day > 7) wim = 2;
  if (day > 14) wim = 3;
  if (day > 21) wim = 4;
  return { date: weekOfYear(d.getMonth() + 1, wim), year: d.getFullYear(), years: 0 };
}

// ---- Progress state. Arrays are 1-indexed (index 0 unused), mirroring
// the C# int[49]. attendance defaults to -1 ("no crowd recorded").
function createProgress(overrides) {
  var p = {
    date: 1, year: 2026, years: 0,
    hours: 12, minutes: 0, seconds: 0, callTime: 19, progress: 0,
    fed: 0, bank: 0, showBank: 0, bankMilestone: 0,
    mission: 0, missionTarget: 0, missionClient: 0, missionDeadline: 0,
    incident: 0, resetRequest: 0, rivalFed: 0,
    sleepHours: 0, sleepQuality: 0,
    bestAttendance: 0, worstAttendance: 0, bestRating: 3000, worstRating: 3000,
    hiEntry: 0,
    show: arr49(0), opponent: arr49(0), match: arr49(0), matchSize: arr49(0),
    gimmick: arr49(0), promo: arr49(0), promoVariable: arr49(0),
    result: arr49(0), territory: arr49(0), attendance: arr49(-1),
    rating: arr49(0), profit: arr49(0),
    matches: arr11(0), wins: arr11(0),
    titles: [], trophies: [],
    charUnlock: null, // int[351] when a save is loaded; null = all unlocked
    hiChar: arr11(0), hiName: arr11(''), hiFed: arr11(0), hiWeeks: arr11(0),
    hiWins: arr11(0), hiTitles: arr11(0), hiWealth: arr11(0),
    hiStats: arr11(0), hiFriends: arr11(0)
  };
  for (var f = 0; f < 11; f++) { p.titles.push([0, 0, 0, 0, 0]); p.trophies.push([0, 0, 0, 0, 0, 0]); }
  if (overrides) for (var k in overrides) if (Object.prototype.hasOwnProperty.call(overrides, k)) p[k] = overrides[k];
  return p;
}

// ---- EFEKPILIHHJ: clear one week to its blank state.
function clearWeek(p, week) {
  if (!p || week < 0 || week > 48) return fail('bad-week');
  p.show[week] = 0; p.result[week] = 0; p.opponent[week] = 0;
  p.matchSize[week] = 0; p.match[week] = 0; p.gimmick[week] = 0;
  p.promo[week] = 0; p.promoVariable[week] = 0; p.territory[week] = 0;
  p.attendance[week] = -1; p.profit[week] = 0; p.rating[week] = 0;
  return ok(week);
}

// ---- NNNGBPGMGFI: generate a year's schedule from week `from` (default 0).
// Every week is a TV show (1); the 4th week of each month is a PPV (2);
// each week has a 1-in-9 chance of being blank. Booker mode also resets
// the best/worst rating trackers to 3000.
function generateYear(p, from, mode, rng) {
  if (!p) return fail('no-progress');
  var start = from || 0;
  for (var i = start; i <= 48; i++) {
    clearWeek(p, i);
    p.show[i] = weekInMonth(i) === 4 ? 2 : 1;
    if (randInt(0, 8, rng) === 0) p.show[i] = 0;
  }
  if (mode === MODE.BOOKER) { p.bestRating = 3000; p.worstRating = 3000; }
  return ok(48 - start + 1);
}

// ---- NDJENMEHCOE: display name of a show week. `fed` re-labels TV/PPV
// for the school (9) and Hollywood (10); a Memorial names the deceased
// (looked up via opts.deceasedName when the week is current/future).
function showName(p, week, fed, opts) {
  var s = p.show[week];
  var text = 'No Show';
  if (s === -2) text = 'Court Case';
  if (s === -1) text = 'Injured';
  if (s === 1) {
    text = 'TV Taping';
    if (fed === SCHOOL_FED) text = 'Training Session';
    if (fed === NO_FEDS) text = 'TV Spot';
  }
  if (s === 2) {
    text = 'Pay-Per-View';
    if (fed === SCHOOL_FED) text = 'Public Show';
    if (fed === NO_FEDS) text = 'Movie Shoot';
  }
  if (s === 3) text = 'Tournament';
  if (s === 4) text = 'Inter-Promotional Contest';
  if (s === 5) text = 'Charity Event';
  if (s === 6) {
    text = 'Memorial';
    if (week >= p.date && opts && opts.deceasedName) text = opts.deceasedName + ' Memorial';
  }
  return text;
}

// ---- EECNBHBIHGG: next show date (today counts if the show hasn't started).
function nextShow(p) {
  var num = 0;
  for (var i = p.date; i <= 48; i++) {
    if ((i > p.date || (i === p.date && p.progress <= 10)) && p.show[i] > 0) { num = i; break; }
  }
  return num;
}
// ---- FLBCEJPKPFL: next show date strictly after today.
function nextShowAfter(p) {
  var num = 0;
  for (var i = p.date; i <= 48; i++) {
    if (i > p.date && p.show[i] > 0) { num = i; break; }
  }
  return num;
}
// ---- CGIPGFFPONG: next booked opponent (showType 0 = any show).
function nextOpponent(p, showType) {
  var num = 0;
  for (var i = p.date + 1; i <= 48; i++) {
    if (((showType === 0 && p.show[i] > 0) || (showType > 0 && p.show[i] === showType)) &&
        p.opponent[i] > 0 && num === 0) { num = p.opponent[i]; break; }
  }
  return num;
}
// ---- BGCPGLHJMPJ: next free date (showType 0 = TV or PPV with no opponent).
function nextFreeDate(p, showType) {
  var num = 0;
  for (var i = p.date + 1; i <= 48; i++) {
    if ((p.show[i] === showType || (showType === 0 && p.show[i] >= 1 && p.show[i] <= 2)) &&
        p.opponent[i] === 0 && num === 0) { num = i; break; }
  }
  return num;
}
// ---- CMEIIIINMGJ: preferred booking date — the given date if it's a free
// show, else the next free PPV, else the next free date (unless >4 weeks
// out), else today.
function preferredBookingDate(p, week) {
  var num = 0;
  if (week >= p.date && p.show[week] > 0 && p.opponent[week] === 0) num = week;
  if (num === 0) num = nextFreeDate(p, 2);
  if (num === 0 || num > p.date + 4) num = nextFreeDate(p, 0);
  if (num === 0) num = p.date;
  return num;
}
// ---- CMCNBOCGINF: date of a match vs charId. dir 0 = any (last one wins),
// dir <0 = past only, dir >0 = future only (first one wins).
function dateVsOpponent(p, charId, dir) {
  var num = 0;
  for (var i = 1; i <= 48; i++) {
    if ((dir === 0 || (dir < 0 && i < p.date) || (dir > 0 && i > p.date && num === 0)) &&
        p.show[i] > 0 && p.opponent[i] === charId) num = i;
  }
  return num;
}
// ---- CLLCHJGBOFO: is this week blocked (court/injury)? Wrestler mode only.
function isWeekBlocked(p, week, mode, injuryTime) {
  if (mode !== MODE.WRESTLER || week > 48) return 0;
  if (p.show[week] === -1) return 1;
  if (injuryTime > 0 && week > p.date && week < p.date + injuryTime) return 1;
  return 0;
}
// ---- IKEBBMJNFCD: collapse runs of empty consecutive shows between two
// weeks (clears the later week when both are booked but opponent-less).
function collapseEmptyWeeks(p, from, to) {
  if (!p) return fail('no-progress');
  if (to > 47) to = 47;
  var cleared = 0;
  for (var i = from; i < to; i++) {
    if (p.show[i] > 0 && p.opponent[i] === 0 && p.show[i + 1] > 0 && p.opponent[i + 1] === 0) {
      clearWeek(p, i + 1); cleared++;
    }
  }
  return ok(cleared);
}
// ---- MIMPJNCDLOG: most recent opponent before today.
function lastOpponent(p) {
  var num = 0;
  for (var i = 1; i < p.date; i++) {
    if (p.show[i] > 0 && p.opponent[i] > 0) num = p.opponent[i];
  }
  return num;
}
// ---- NNDBKGPNCGE: last result (1 win / -1 loss / 0 none), optionally vs
// one opponent. Matches of type 1 (promo-only) don't count.
function lastResult(p, charId) {
  var num = 0;
  for (var i = 1; i < p.date; i++) {
    if (((charId > 0 && p.opponent[i] === charId) || (charId === 0 && p.opponent[i] !== 0)) &&
        p.show[i] > 0 && p.match[i] !== 1 && p.result[i] !== 0) num = p.result[i];
  }
  return num;
}
// ---- MEMJPLGOMAF: current win streak (consecutive wins scanning back
// from today; stops at the first loss).
function winStreak(p) {
  var num = 0;
  for (var i = p.date; i >= 1; i--) {
    if (p.show[i] > 0 && p.match[i] > 1 && p.opponent[i] > 0 && i < p.date) {
      if (p.result[i] < 0) break;
      num++;
    }
  }
  return num;
}
// ---- JHILPMMACMK: win rate % computed from the weekly history.
function winRateHistory(p) {
  var played = 0, won = 0;
  for (var i = 1; i <= 48; i++) {
    if (p.show[i] > 0 && p.match[i] >= 2 && p.opponent[i] > 0 &&
        (i < p.date || (i === p.date && p.progress > 10))) {
      played++;
      if (p.result[i] > 0) won++;
    }
  }
  return played > 0 ? won / played * 100 : 0;
}
// ---- IDLACFHPHBF: match count from the weekly history.
function matchCountHistory(p) {
  var num = 0;
  for (var i = 1; i <= 48; i++) {
    if (p.show[i] > 0 && p.match[i] >= 2 && p.opponent[i] > 0 &&
        (i < p.date || (i === p.date && p.progress > 10))) num++;
  }
  return num;
}
// ---- OGIFKLFHIAA: win rate % from the matches/wins counters (fed 0 = all).
function winRate(p, fed) {
  var played = 0, won = 0;
  if (fed >= 1 && fed <= NO_FEDS) { played = p.matches[fed]; won = p.wins[fed]; }
  else for (var i = 1; i <= NO_FEDS; i++) { played += p.matches[i]; won += p.wins[i]; }
  return played > 0 ? won / played * 100 : 0;
}
// ---- CNIKHBAGKFC: match count from the counters (fed 0 = all).
function matchCount(p, fed) {
  var num = 0;
  if (fed >= 1 && fed <= NO_FEDS) num = p.matches[fed];
  else for (var i = 1; i <= NO_FEDS; i++) num += p.matches[i];
  return num;
}
// ---- FAIIMBCHEAG: is the show about to start? 0 no, 1 TV, 2 PPV+.
// (hours == callTime-1, progress 10, a real match booked, small cast.)
function showReadyState(p) {
  var num = 0;
  if (p.hours === p.callTime - 1 && p.progress === 10 && p.match[p.date] >= 2 && p.matchSize[p.date] <= 2) {
    if (p.show[p.date] > 0 && p.fed !== SCHOOL_FED) num = 1;
    if (p.show[p.date] > 1) num = 2;
  }
  return num;
}

// ---- GCEAIKDCDMO: pick a match type for a booked week. ctx:
// { mode, fed, star, opp, rng } where star/opp are WE_CHARACTER-shaped
// objects (gender, heel, relationship[2], clause, fed, stat[1], titlesHeld
// via we-character helpers) and `attitude(starId, oppId)` returns the
// relationship attitude (-1 enemy / 0 neutral / 1 friend) when available.
// Default is 2 (singles); PPVs and rivalries widen the random range.
function pickMatchType(p, week, ctx) {
  ctx = ctx || {};
  var star = ctx.star || {}, opp = ctx.opp || {};
  var rng = ctx.rng;
  var mode = ctx.mode || 0;
  var attitude = ctx.attitude ? ctx.attitude(star.id, opp.id) : 0;
  var starTitles = ctx.starTitles || 0; // FBIIPBMKAGK() count
  var oppTitles = ctx.oppTitles || 0;
  var num = 2;
  if (randInt(0, 6, rng) === 0) num = 14;
  var range = 16;
  if (week > 0 && (p.show[week] === 2 || (mode === MODE.WRESTLER && attitude < 0))) range /= 2;
  var roll = randInt(0, range, rng);
  if (roll <= 2) num = randInt(1, MAX_MATCH_TYPE, rng);
  if (week > 0 && p.show[week] === 4) {
    if (roll === 3 && starTitles === 0) num = randInt(14, 17, rng);
    if (roll === 4) num = randInt(3, 5, rng);
  }
  if (p.fed === 8 || (mode === MODE.WRESTLER && opp.fed === 8)) {
    if (roll === 5) num = randInt(6, 10, rng);
    if (randInt(0, 1, rng) === 0) num = 11;
  }
  if (p.fed === 10 && p.show[week] <= 2 && randInt(0, 1, rng) === 0) {
    num = randInt(1, 8, rng);
  }
  if (mode === MODE.WRESTLER && p.show[week] === 2) {
    if ((p.fed === 2 || p.fed === 7 || randInt(0, 1, rng) === 0) && monthOfWeek(week) === 1) num = 20;
    if ((p.fed === 2 || p.fed === 7 || randInt(0, 1, rng) === 0) && monthOfWeek(week) === 11) num = 15;
  }
  if (num === 9 && (ctx.violence || 0) < 3) num = 8;
  if (num === 23 && p.fed === SCHOOL_FED) num = 19;
  if (mode === MODE.WRESTLER && (starTitles > 0 || oppTitles > 0) && num >= 19 && num <= 22) num = 2;
  if (p.show[week] === 2 && num < 2 && p.fed !== NO_FEDS) num = 2;
  if (week > 0 && mode === MODE.WRESTLER && star.relationship && star.relationship[2] > 0 &&
      p.opponent[week] !== star.relationship[2] && star.fed !== 8 &&
      (randInt(0, 1, rng) === 0 || (ctx.starRole === 4 && randInt(0, 2, rng) > 0))) {
    var tagRange = 2;
    if (starTitles > 0 && !(ctx.starTagTitles > 0)) tagRange *= 4;
    if ((num === 2 && randInt(2, tagRange, rng) === 2) || randInt(0, tagRange, rng) === 0) num = 14;
    if (num === 18 || randInt(0, tagRange * 2, rng) === 0) num = randInt(15, 17, rng);
  }
  return num;
}

// ---- COPKFPMCGII: pick a gimmick id for a booked week. FAITHFUL PORT of
// the whole decision tree; gimmick ids are opaque (their meanings live in
// Card.cs / NEGAFEHECNL.cs). ctx: { mode, star, opp, rng, violence
// (AMAMBNMABPE, default 0), weapons (JMIEFJJPFPE, default 0), platform
// (GAABAPFHBPM, default 0), ringShape (World.ringShape, default 0),
// attitude(starId, oppId), inMatch(charId) (FFCEGMEAIBP.CADGOLBBAEC),
// starRole (FBIIPBMKAGK), starTagRole (FBIIPBMKAGK(4)) }.
// Star/opp carry .costume[1].shape/.texture for the mask/gear checks and
// .relationship[2] for the tag-partner check.
function pickGimmick(p, week, ctx) {
  ctx = ctx || {};
  var rng = ctx.rng;
  var mode = ctx.mode || 0;
  var star = ctx.star || {}, opp = ctx.opp || {};
  var num = 0;
  var partner = star.relationship ? star.relationship[2] : 0;
  var range = 100;
  var rivalry = 0;
  if (week > 0) {
    if (p.show[week] >= 2) range /= 2;
    if (mode === MODE.WRESTLER && p.opponent[week] > 0 &&
        ctx.attitude && ctx.attitude(star.id, p.opponent[week]) < 0) {
      range /= 2; rivalry = 1;
    }
  }
  if (range < 25) range = 25;
  var roll = randInt(-1, range, rng);
  if (roll <= 4) num = randInt(1, 40, rng);
  if (roll === 5) num = 1;
  if (roll === 7) num = randInt(101, 103, rng);
  if (roll === 8) num = randInt(16, 17, rng);
  if (week > 0 && p.show[week] === 4 && (ctx.starRole || 0) === 0 && roll >= 8 && roll <= 10) {
    num = randInt(16, 17, rng);
  }
  if (roll === 11) num = randInt(24, 25, rng);
  if (rivalry > 0) {
    if (roll === 6) num = 3;
    if (roll === 12) num = randInt(81, 82, rng);
    if (roll === 13 && randInt(0, 2, rng) === 0) num = 7;
    if (roll === 14 && randInt(0, 2, rng) === 0) num = 13;
    if (roll === 15 && randInt(0, 6, rng) === 0) num = 6;
    if (roll === 17) num = randInt(27, 29, rng);
    if (roll === 19) num = 100;
  }
  if (roll === 16 && (randInt(0, 1, rng) === 0 || p.match[week] === 19 || p.match[week] === 20)) num = 40;
  if (roll === 18 && randInt(0, 1, rng) === 0) num = 75;
  if ((p.fed === 4 || p.fed === 8 || p.fed === SCHOOL_FED || randInt(0, 1, rng) === 0) && roll === 19) {
    num = randInt(51, 52, rng);
  }
  if (p.match[week] >= 15 && p.match[week] <= 22) {
    if (num === 0) {
      roll = randInt(0, range, rng);
      if (roll === 0) num = randInt(1, 4, rng);
      if (roll === 1) num = randInt(18, 22, rng);
    }
  } else if (num >= 18 && num <= 22) num = 0;
  if (week > 0 && mode === MODE.WRESTLER && partner > 0 && p.opponent[week] !== partner &&
      ((p.match[week] >= 2 && p.match[week] <= 11) || p.match[week] === 18 || p.match[week] >= 23)) {
    var tagRange = (ctx.starRole || 0) <= 0 ? 1 : 3;
    if ((randInt(0, tagRange, rng) === 0 ||
         (ctx.starRole === 4 && randInt(0, 2, rng) > 0)) && num === 0) {
      num = randInt(16, 17, rng);
    }
  }
  if (week > 0 && mode === MODE.WRESTLER && p.fed === 10 && p.show[week] <= 2 &&
      (p.match[week] === 1 || (p.match[week] >= 7 && p.match[week] <= 9) || p.match[week] === 25)) {
    num = 34;
  }
  if (week === 48) num = 35;
  if (num === 35 && week < 45) num = 0;
  if (num === 5) num = 22;
  if (p.match[week] === 10 || p.match[week] === 19 || p.match[week] === 20) {
    switch (num) {
      case 3: case 5: case 14: case 22: case 26:
      case 61: case 62: case 63: case 64: case 65: case 66: case 67: case 68:
      case 69: case 70: case 71: case 72: case 73: case 74: num = 0; break;
    }
  }
  if (num === 21 && (ctx.violence || 0) < 3) num = 0;
  if (num === 25 && (partner > 0 || (ctx.starTagRole || 0) > 0)) num = 0;
  if (num >= 30 && num <= 32 && (ctx.weapons || 0) === 0) num = 0;
  if (num >= 36 && num <= 37 && (ctx.ringShape || 0) <= 0) num = 0;
  if ((ctx.platform || 0) === 2 && num === 75) num = 0;
  if (mode === MODE.WRESTLER && p.opponent[week] > 0) {
    if (num === 6 || num === 7 || num === 13) {
      if (ctx.attitude && ctx.attitude(star.id, p.opponent[week]) >= 0) num = 0;
      if (p.matchSize[week] > 2) num = 0;
    }
    if (num === 7) {
      var sShape = star.costume && star.costume[1] ? star.costume[1].shape : null;
      var oShape = opp.costume && opp.costume[1] ? opp.costume[1].shape : null;
      if (!sShape || !oShape || sShape[17] === 0 || oShape[17] === 0) num = 0;
    }
    if (num === 13) {
      var sC = star.costume && star.costume[1] ? star.costume[1] : null;
      var oC = opp.costume && opp.costume[1] ? opp.costume[1] : null;
      function hasGear(c) {
        return c && (c.texture[21] !== 0 || c.texture[22] !== 0 ||
                     c.shape[28] !== 0 || c.shape[31] !== 0);
      }
      if (!hasGear(sC) || !hasGear(oC)) num = 0;
    }
  }
  if (p.fed === SCHOOL_FED) {
    if (num === 3 || num === 5 || num === 22 || num === 26) num = 0;
    if (num >= 41 && num <= 74) num = 0;
  }
  if ((p.match[week] === 0 || p.match[week] === 2 ||
       (p.match[week] >= 13 && p.match[week] <= 18) ||
       (p.match[week] >= 20 && p.match[week] <= 22)) && num >= 16 && num <= 17) num = 0;
  if (p.match[week] === 10 && randInt(0, 1, rng) === 0) num = 52;
  if (p.match[week] === 11 && randInt(0, 1, rng) === 0) num = 26;
  if (p.match[week] === 23) num = 3;
  if (p.match[week] === 24) num = 2;
  if (num === 23) num = 0;
  if (mode === MODE.WRESTLER && p.show[week] === 1 && p.opponent[week] > 0 && num === 0 &&
      ((ctx.starRole || 0) > 0 || (ctx.oppRole || 0) > 0) && randInt(0, 2, rng) === 0) num = 23;
  if (star.name === 'Test Water') num = 40;
  return num;
}

// ---- KJMGEOPAOKK (Character.cs): pick an opponent for a week. ctx:
// { mode, star, chars (id -> char), roster (WE_ROSTER fed object for the
// star's fed), rivalRoster (fed object for inter-promo shows), rng,
// attitude(a, b), inMatch(charId), matchInProgress (0/1), matchFormat,
// lastResultVs (fn), futureDateVs(charId), starIsPlayer (bool),
// unlocked(charId) (exhibition only), fedData (id -> roster, for the
// inter-promo branch) }.
// `forCard` = 1 when picking for a card slot rather than the star's match.
// Rejection-samples up to 100 times; returns 0 when nothing fits.
function pickOpponent(p, week, ctx, forCard) {
  ctx = ctx || {};
  var rng = ctx.rng;
  var mode = ctx.mode || 0;
  var star = ctx.star || {};
  var chars = ctx.chars || {};
  var roster = ctx.roster || null;
  if (!roster || !roster.roster) return 0;
  var attitude = ctx.attitude || function () { return 0; };
  var starTitles = ctx.starTitles || 0;
  var starTitle = ctx.starTitle || function () { return 0; };
  var charTitles = ctx.charTitles || function () { return 0; };
  var num = 0, accepted = 1, tries = 0;
  var women = rosterWomen(roster, chars);
  do {
    num = randomRosterMember(roster, rng);
    if (p.gimmick[week] !== 24) {
      var slot = randInt(1, roster.size, rng);
      var slotChar = chars[roster.roster[slot]];
      if (star.id > 0 && slotChar && slotChar.relationship && slotChar.relationship[4] === star.id) {
        num = roster.roster[slot];
      }
      if (randInt(0, 3, rng) === 0 && star.relationship && star.relationship[4] > 0 &&
          chars[star.relationship[4]] && chars[star.relationship[4]].fed === star.fed) {
        num = star.relationship[4];
      }
      if (!forCard && star.clause === 8 && star.fed <= SCHOOL_FED && starTitles === 0 &&
          randInt(0, 1, rng) === 0) {
        var belt = randInt(1, 2, rng);
        if (star.gender > 0) belt = 3;
        if (star.relationship && star.relationship[2] > 0 && star.fed !== 8) belt = 4;
        num = roster.champ[belt] ? roster.champ[belt][1] : 0;
      }
    }
    if (tries >= 99 || (mode === 0 && (ctx.fed || 0) === 0) || roster.size <= 1) {
      num = randInt(1, NO_CHARS, rng);
    }
    if (mode === MODE.WRESTLER && !forCard && p.gimmick[week] === 24 && randInt(0, 1, rng) === 0) {
      num = randInt(1, NO_CHARS, rng);
    }
    if (mode === MODE.WRESTLER && p.show[week] >= 5 && p.show[week] <= 6) {
      num = randInt(1, NO_CHARS, rng);
    }
    if (mode > 0 && p.show[week] === 4 &&
        (!forCard || (forCard === 1 && (ctx.matchInProgress || 0) > 0) ||
         (forCard === 1 && (ctx.matchInProgress || 0) <= 0 && randInt(0, 1, rng) === 0))) {
      var rivalFed = Math.abs(p.opponent[week]);
      if (p.opponent[week] > 0 && chars[p.opponent[week]]) rivalFed = chars[p.opponent[week]].fed;
      var rival = ctx.fedData ? ctx.fedData[rivalFed] : ctx.rivalRoster;
      if (rival) {
        num = randomRosterMember(rival, rng);
        if (tries === 1) {
          for (var b = 4; b >= 1; b--) {
            if (starTitle(b) > 0 && rival.champ[b] && rival.champ[b][1] > 0) num = rival.champ[b][1];
          }
        }
      }
    }
    accepted = 1;
    tries++;
    var cand = chars[num];
    if (!cand) { accepted = 0; continue; }
    if (!forCard && ((ctx.matchFormat || 0) === 2 || (ctx.matchInProgress || 0) > 0) &&
        randInt(0, 3, rng) > 0 && cand.heel === star.heel && attitude(star.id, num) >= 0 &&
        charTitles(num) === 0) accepted = 0;
    var crossGenderOk = 0;
    if (star.gender > 0) {
      if (starTitle(1) > 0 || starTitle(2) > 0 || starTitle(4) > 0) crossGenderOk = 1;
    } else if (starTitle(3) > 0) crossGenderOk = 1;
    if (crossGenderOk === 0 && women > 2 && cand.gender !== star.gender && attitude(star.id, num) >= 0) {
      if (randInt(0, 5, rng) > 0) accepted = 0;
      if (cand.gender === 1 && star.gender === 0 && (star.height >= 1 || star.bodyMass > 0) &&
          randInt(0, 5, rng) > 0) accepted = 0;
      if (star.gender === 1 && cand.gender === 0 && cand.height >= 1 && randInt(0, 5, rng) > 0) accepted = 0;
      if (star.gender === 1 && cand.gender === 0 && cand.bodyMass >= 0 && randInt(0, 5, rng) > 0) accepted = 0;
    }
    if (((cand.role !== 1 && randInt(0, 4, rng) > 0) || cand.role === 3) && charTitles(num) === 0) accepted = 0;
    if (mode > 0 && (randRange(0, 100, rng) > (cand.health || 0) || cand.injury !== 0 ||
        cand.absent !== 0 || cand.dead > 0)) accepted = 0;
    if (mode === MODE.BOOKER && cand.fed === p.fed && cand.worked > 0 && tries < 50) accepted = 0;
    if (mode > 0 && charTitles(num) > 0 && star.fed === cand.fed) {
      if (forCard === 1) accepted = 0;
      if (attitude(star.id, num) >= 0 && attitude(star.id, roster.booker) <= 0 &&
          star.clause !== 8 && p.mission !== 8) {
        if (star.stat[1] < roster.rating && star.stat[1] < cand.stat[1] &&
            randRange(50, star.stat[1], rng) < randRange(50, cand.stat[1], rng)) accepted = 0;
        if (mode === MODE.WRESTLER && ctx.starIsPlayer && lastResult(p, 0) < 1 &&
            randRange(50, star.stat[1], rng) < randRange(50, cand.stat[1], rng)) accepted = 0;
      }
      if (mode === MODE.WRESTLER && ctx.starIsPlayer && starTitles > 0 && randInt(0, 1, rng) > 0) accepted = 0;
    }
    if (mode === MODE.WRESTLER) {
      if (star.relationship && star.relationship[1] > 0 && num === star.relationship[1]) accepted = 0;
      if (star.relationship && star.relationship[2] > 0 && num === star.relationship[2]) accepted = 0;
      if (roster.champ[4] && star.id === roster.champ[4][1] && roster.champ[5] && num === roster.champ[5][1]) accepted = 0;
      if (roster.champ[5] && star.id === roster.champ[5][1] && roster.champ[4] && num === roster.champ[4][1]) accepted = 0;
    }
    if (mode > 0 && cand.fed === 0) accepted = 0;
    if (mode === 0 && ctx.unlocked && !ctx.unlocked(num)) accepted = 0;
    if (star.id === num || (mode === MODE.WRESTLER && ctx.starIsPlayer && num === star.id)) accepted = 0;
    if (mode === MODE.WRESTLER && accepted > 0 && ctx.futureDateVs &&
        ctx.futureDateVs(num) > 0 && randInt(0, 1, rng) > 0) accepted = 0;
    if (forCard === 1 && accepted > 0 && ctx.inMatch && ctx.inMatch(num) > 0) accepted = 0;
  } while (accepted === 0 && tries < 100);
  return accepted ? num : 0;
}
function rosterWomen(roster, chars) {
  var n = 0;
  for (var i = 1; i <= roster.size; i++) {
    var c = chars[roster.roster[i]];
    if (c && c.gender === 1) n++;
  }
  return n;
}
function randomRosterMember(roster, rng) {
  if (!roster.size) return 0;
  return roster.roster[randInt(1, roster.size, rng)] || 0;
}

// ---- FFFPENHBIOD: fill in a booked week — opponent (if none), match type
// + size + gimmick (if no match yet), and the "future opponent" conversion:
// if the same opponent is booked later for the same match+gimmick, this
// week becomes a confrontation (match 14, 1-in-4) or a promo (match 1).
// ctx: { mode, star, opp, chars, roster, rng, castSize(matchType) —
// FFCEGMEAIBP.MHEABFJACNJ, maxCast (ILLMCDIFFON, default 20) }.
function fillWeek(p, week, ctx) {
  if (!p || week < 1 || week > 48) return fail('bad-week');
  if (p.show[week] <= 0) return fail('no-show');
  ctx = ctx || {};
  var rng = ctx.rng;
  if (p.opponent[week] <= 0) {
    p.opponent[week] = pickOpponent(p, week, ctx, 0);
  }
  if (p.match[week] === 0) {
    var opp = ctx.chars ? ctx.chars[p.opponent[week]] : null;
    p.match[week] = pickMatchType(p, week, Object.assign({}, ctx, { opp: opp }));
    p.matchSize[week] = ctx.castSize ? ctx.castSize(p.match[week]) : 2;
    if (p.matchSize[week] > 2 && p.match[week] === 2 && randInt(0, 1, rng) === 0) {
      p.match[week] = 18;
    }
    if (monthOfWeek(week) === 11 && p.show[week] === 2 && p.match[week] === 15 &&
        (ctx.maxCast || 20) >= 8) p.matchSize[week] = 8;
    p.gimmick[week] = pickGimmick(p, week, Object.assign({}, ctx, { opp: opp }));
    if (p.gimmick[week] === 75) p.match[week] = randInt(1, 8, rng);
  }
  if (p.gimmick[week] === 24) {
    p.opponent[week] = pickOpponent(p, week, ctx, 0);
  }
  var future = dateVsOpponent(p, p.opponent[week], 1);
  if (future <= week || p.show[week] !== 1 || p.match[week] !== p.match[future] ||
      p.gimmick[week] !== p.gimmick[future]) return ok(week);
  if (randInt(0, 3, rng) === 0 && p.match[future] !== 14 && p.gimmick[future] !== 16) {
    p.match[week] = 14;
    return ok(week);
  }
  p.match[week] = 1;
  p.matchSize[week] = 0;
  p.gimmick[week] = 0;
  if (p.promo[week] === 0) p.promo[week] = 1101;
  return ok(week);
}

// ---- BECJNLLGJMH: risk booking a match between two characters on a date
// (date <0 = next free date; the star's current show date if it's open).
// 1-in-(1+odds) chance to land; cross-fed matches double the odds against.
// Returns the booked date, or 0. Only the star's side is written.
function riskMatch(p, aId, bId, week, odds, ctx) {
  ctx = ctx || {};
  var rng = ctx.rng;
  var mode = ctx.mode || 0;
  var num = 0;
  if (mode === MODE.WRESTLER && week < 0) {
    week = nextFreeDate(p, 0);
    if (p.show[p.date] > 0 && p.opponent[p.date] === 0) week = p.date;
  }
  if (mode === MODE.WRESTLER && week > 0) {
    var chars = ctx.chars || {};
    if (chars[aId] && chars[bId] && chars[aId].fed !== chars[bId].fed) odds *= 2;
    if (aId > 0 && bId > 0 && randInt(0, odds, rng) === 0) {
      if (aId === ctx.starId) { p.opponent[week] = bId; num = week; }
      if (bId === ctx.starId) { p.opponent[week] = aId; num = week; }
      if (num > 0 && chars[p.opponent[num]] && (ctx.charRole ? ctx.charRole(p.opponent[num]) : 0) === 4) {
        p.match[num] = 14;
      }
    }
  }
  return num;
}

// ---- LPJBLHJDMFA: mission description text (verbatim). `possessive` is
// "your" for the player or a name to run through the possessive helper;
// `withDeadline` appends " by the <date>". lookups: { charName(id),
// beltName(fed, title), territoryName(id) }.
function missionText(p, possessive, withDeadline, lookups) {
  lookups = lookups || {};
  var charName = lookups.charName || function (id) { return 'Char' + id; };
  var beltName = lookups.beltName || function (fed, t) { return 'Title' + t; };
  var terrName = lookups.territoryName || function (id) { return 'Territory' + id; };
  var who = possessive;
  if (possessive !== 'your' && lookups.possessive) who = lookups.possessive(possessive);
  var m = p.mission, t = p.missionTarget;
  var text = 'accomplish mission ' + m + ' at target ' + t +
    ' for ' + charName(p.missionClient);
  if (m === 1) text = 'increase ' + who + ' Popularity to ' + t + '%';
  if (m === 2) text = 'increase ' + who + ' Strength to ' + t + '%';
  if (m === 3) text = 'increase ' + who + ' Skill to ' + t + '%';
  if (m === 4) text = 'increase ' + who + ' Agility to ' + t + '%';
  if (m === 5) text = 'increase ' + who + ' Stamina to ' + t + '%';
  if (m === 6) text = 'increase ' + who + ' Attitude to ' + t + '%';
  if (m === 7) text = 'increase ' + who + ' win rate to ' + t + '%';
  if (m === 8) text = 'win a championship';
  if (m === 9 && t === 0) text = 'get out of debt';
  if (m === 9 && t > 0) text = 'amass a bank balance of ' + money('$', t);
  if (m === 10) text = 'sign with a major promotion';
  if (m === 11) text = 'buy a Pro License';
  if (m === 12) text = 'put someone over';
  if (m === 13) text = 'increase ' + who + ' weight to ' + Math.round(t) + 'lbs';
  if (m === 14) text = 'reduce ' + who + ' weight to ' + Math.round(t) + 'lbs';
  if (m === 20) text = 'increase their ratings to ' + t + '%';
  if (m === 21) text = 'increase their average Popularity to ' + t + '%';
  if (m === 22) text = 'increase their average Strength to ' + t + '%';
  if (m === 23) text = 'increase their average Skill to ' + t + '%';
  if (m === 24) text = 'increase their average Agility to ' + t + '%';
  if (m === 25) text = 'increase their average Stamina to ' + t + '%';
  if (m === 26) text = 'increase their average Attitude to ' + t + '%';
  if (m === 27) text = 'increase their overall talent to ' + t + '%';
  if (m === 28) text = 'increase their average age to ' + t;
  if (m === 29) text = 'decrease their average age to ' + t;
  if (m === 30 && t === 0) text = 'get out of debt';
  if (m === 30 && t > 0) text = 'amass a bank balance of ' + money('$', t);
  if (m === 31) text = 'expand the roster to ' + t + ' employees';
  if (m === 32) text = 'reduce the roster to ' + t + ' employees';
  if (m === 33) text = 'sign ' + charName(t);
  if (m === 34) text = 'release ' + charName(t);
  if (m === 35) text = 'increase the ratio of Faces v Heels to 50%';
  if (m === 36) text = 'reduce the ratio of Faces v Heels to 50%';
  if (m === 37) text = 'employ ' + t + ' women';
  if (m === 38) text = 'seize ' + terrName(t);
  if (m === 39) text = 'expand their territory beyond ' + t + '%';
  if (m >= 41 && m <= 43) {
    text = 'crown ' + charName(t) + ' as the ' + beltName(p.fed, m - 40) + ' Champion';
  }
  if (m === 44) text = 'crown ' + charName(t) + ' as a ' + beltName(p.fed, 4) + ' Champion';
  if (withDeadline > 0) text = text + ' by the ' + dateText(p.missionDeadline, 0);
  return text;
}

// ---- GOKKDENEBDD: titles held in a fed (fed 0 = all feds, school excluded
// from the all-feds total — the C# loops j=1..school, i.e. feds 1..9).
function titlesHeld(p, fed) {
  var num = 0;
  if (fed >= 1 && fed <= NO_FEDS) {
    for (var i = 1; i <= 4; i++) num += p.titles[fed][i];
  } else {
    for (var j = 1; j <= SCHOOL_FED; j++) {
      for (var k = 1; k <= 4; k++) num += p.titles[j][k];
    }
  }
  return num;
}
// ---- ENPCEJAFNPD: feds worked (trophy column 0).
function fedsWorked(p) {
  var num = 0;
  for (var i = 1; i <= NO_FEDS; i++) num += p.trophies[i][0];
  return num;
}
// ---- MLKIHFDCAEE: total title trophies (feds 1..9, titles 1..4).
function titleTrophies(p) {
  var num = 0;
  for (var i = 1; i <= SCHOOL_FED; i++) {
    for (var j = 1; j <= 4; j++) if (p.trophies[i][j] > 0) num++;
  }
  return num;
}
// ---- BNMKOFKMJBI: feds whose trophy column 5 is at least `level`.
function fedsAtTrophyLevel(p, level) {
  var num = 0;
  for (var i = 1; i < SCHOOL_FED; i++) {
    if (p.trophies[i][5] >= (level || 1)) num++;
  }
  return num;
}
// ---- FEEFCAJHAII: hall-of-fame rank 0-3. +1 for titles in 9+ feds or
// 35+ title trophies; +2 for 8+ feds at trophy level 2.
function hallOfFameRank(p) {
  var num = 0, fedsWithTitles = 0;
  for (var i = 1; i <= SCHOOL_FED; i++) {
    if (p.trophies[i][1] > 0 || p.trophies[i][2] > 0 || p.trophies[i][3] > 0 || p.trophies[i][4] > 0) {
      fedsWithTitles++;
    }
  }
  if (fedsWithTitles >= 9 || titleTrophies(p) >= 35) num++;
  if (fedsAtTrophyLevel(p, 2) >= 8) num += 2;
  return num;
}
// ---- ONJFIGLNJJF: locked characters who are on a roster (charUnlock
// entries still 0). Returns 0 when no unlock table is loaded.
function lockedRosterCount(p, chars) {
  if (!p.charUnlock || !chars) return 0;
  var num = 0;
  for (var i = 1; i <= NO_CHARS; i++) {
    if (p.charUnlock[i] === 0 && chars[i] && chars[i].fed > 0) num++;
  }
  return num;
}
// ---- LIBJPJALKCB: inherit trophies from a character (their experience
// and title history) and from save unlocks (fedUnlock[i]: 1 = worked,
// 2 = + a random title; fed 8 draws from titles 1-3 only).
function inheritTrophies(p, char, fedUnlock, rng) {
  if (!p) return fail('no-progress');
  for (var i = 1; i <= NO_FEDS; i++) {
    if (char && char.id > 0) {
      if (char.experience && char.experience[i] > 0 && p.trophies[i][0] < 1) p.trophies[i][0] = 1;
      for (var j = 1; j <= 4; j++) {
        if (char.titleHistory && char.titleHistory(i, j) > 0 && p.trophies[i][j] < 1) {
          p.trophies[i][j] = 1;
        }
      }
    }
    if (fedUnlock) {
      if (fedUnlock[i] > 0 && p.trophies[i][0] < 1) p.trophies[i][0] = 1;
      if (fedUnlock[i] === 2 &&
          p.trophies[i][1] + p.trophies[i][2] + p.trophies[i][3] + p.trophies[i][4] < 1) {
        p.trophies[i][i === 8 ? randInt(1, 3, rng) : randInt(1, 4, rng)] = 1;
      }
    }
  }
  return ok(true);
}
// ---- IPLJNLCLDAB: decode a negative gimmick id as a past title defence:
// -(fed*10 + title) -> "<Belt> Championship". beltName(fed, title) lookup.
function decodePastGimmick(p, week, beltName) {
  var fed = 0, title = 0;
  if (p.gimmick[week] < 0) {
    title = -p.gimmick[week];
    var bands = [[10, 20, 1], [20, 30, 2], [30, 40, 3], [40, 50, 4], [50, 60, 5],
                 [60, 70, 6], [70, 80, 7], [80, 90, 8], [90, 100, 9]];
    for (var i = 0; i < bands.length; i++) {
      if (title > bands[i][0] && title < bands[i][1]) { fed = bands[i][2]; title -= bands[i][0]; }
    }
  }
  var name = beltName ? beltName(fed, title) : 'Title' + title;
  return name + ' Championship';
}
// ---- GKBNACPMFDB: record a character in the hall of fame. Score =
// weeks + wins + titles + stats + wealth/100; replaces the lowest entry,
// or the character's own slot if already listed. Returns the slot (0 = none).
// char: { id, name, fed, oldFed, weeks (ICBIMCKOOFL), stats (FOOLOEEKEAJ),
// friends (NIJHIIEIBHI) }.
function recordHallOfFame(p, char) {
  if (!p || !char) return fail('no-char');
  p.hiChar[0] = char.id;
  p.hiName[0] = char.name;
  p.hiFed[0] = char.fed;
  if (p.hiFed[0] === 0 && char.oldFed > 0) p.hiFed[0] = char.oldFed;
  p.hiWeeks[0] = char.weeks || 0;
  p.hiWins[0] = winRate(p, 0);
  p.hiTitles[0] = titlesHeld(p, 0);
  p.hiWealth[0] = p.bank < 0 ? 0 : p.bank;
  p.hiStats[0] = char.stats || 0;
  p.hiFriends[0] = char.friends || 0;
  var lowest = 9999999, slot = 0;
  for (var i = 1; i <= 10; i++) {
    var score = p.hiWeeks[i] + Math.floor(p.hiWins[i]) + p.hiTitles[i] +
      Math.floor(p.hiStats[i]) + Math.floor(p.hiWealth[i] / 100);
    if (score < lowest) { slot = i; lowest = score; }
  }
  for (var j = 1; j <= 10; j++) {
    if (p.hiChar[j] === char.id) slot = j;
  }
  p.hiEntry = slot;
  if (slot > 0) {
    p.hiChar[slot] = p.hiChar[0]; p.hiName[slot] = p.hiName[0]; p.hiFed[slot] = p.hiFed[0];
    p.hiWeeks[slot] = p.hiWeeks[0]; p.hiWins[slot] = p.hiWins[0];
    p.hiTitles[slot] = p.hiTitles[0]; p.hiWealth[slot] = p.hiWealth[0];
    p.hiStats[slot] = p.hiStats[0]; p.hiFriends[slot] = p.hiFriends[0];
  }
  return ok(slot);
}
// ---- LHKMDFAOBFF: seed placeholder hall-of-fame entries (slot i gets
// weeks=i, wins=i*5, titles=i, wealth=i*1000, stats=i*5, friends=i).
function seedHallOfFame(p, chars, rng) {
  if (!p) return fail('no-progress');
  for (var i = 1; i <= 10; i++) {
    p.hiChar[i] = randInt(1, NO_CHARS, rng);
    p.hiName[i] = chars && chars[p.hiChar[i]] ? chars[p.hiChar[i]].name : '';
    p.hiFed[i] = chars && chars[p.hiChar[i]] ? chars[p.hiChar[i]].fed : 0;
    p.hiWeeks[i] = i; p.hiWins[i] = i * 5; p.hiTitles[i] = i;
    p.hiWealth[i] = i * 1000; p.hiStats[i] = i * 5; p.hiFriends[i] = i;
  }
  return ok(10);
}
// ---- AJBPLJAELHK: rank the hall of fame by category (1 weeks, 2 wins,
// 3 titles, 4 wealth, 5 stats, 6 friends). Returns { order, rank }:
// order[place] = slot, rank[slot] = place.
function rankHallOfFame(p, category) {
  var order = arr11(0), rank = arr11(0);
  for (var i = 1; i <= 10; i++) {
    var best = 0, bestVal = -1;
    for (var j = 1; j <= 10; j++) {
      if (rank[j] !== 0) continue;
      var v = -1;
      if (category === 1) v = p.hiWeeks[j];
      if (category === 2) v = p.hiWins[j];
      if (category === 3) v = p.hiTitles[j];
      if (category === 4) v = p.hiWealth[j];
      if (category === 5) v = p.hiStats[j];
      if (category === 6) v = p.hiFriends[j];
      if (v > bestVal) { best = j; bestVal = v; }
    }
    if (best > 0) { order[i] = best; rank[best] = i; }
  }
  return { order: order, rank: rank };
}

// ---- IPOKBJBFJAG (portable core): start a career. Mutates the star
// character + progress: fresh wrestler starts at the school with
// Popularity 55 / Attitude 75, age re-rolled 30-38 if 40+, health 100,
// spirit 50, bank by difficulty (5000 / 4000 / 3000 / 2000 at
// difficulty 0-2 / 3 / 4 / 5+), floored by salary * (6 - difficulty)
// when signed. Booker mode: salary = worth, contract 0. First show is
// booked (match 2, size 2; Hollywood: match 1, gimmick 34, contract
// 4-12). opts: { mode, difficulty (EALPMJIAPLA), continuing
// (GGKDOJFJLDA>0), star, rng }. World/Unity setup is NOT ported.
function startCareer(p, opts) {
  if (!p || !opts || !opts.star) return fail('no-star');
  var star = opts.star;
  var mode = opts.mode || 0;
  var difficulty = opts.difficulty || 0;
  var continuing = !!opts.continuing;
  var rng = opts.rng;
  if (mode === MODE.WRESTLER) {
    if (!continuing) star.fed = SCHOOL_FED;
    else if (star.fed === 0) star.fed = SCHOOL_FED;
    p.matches = arr11(0); p.wins = arr11(0);
    p.titles = [];
    for (var f = 0; f < 11; f++) p.titles.push([0, 0, 0, 0, 0]);
    if (continuing && star.title) {
      for (var t = 1; t <= 4; t++) {
        if (star.title(t) > 0 && p.titles[star.fed][t] < 1) p.titles[star.fed][t] = 1;
      }
    }
  }
  if (mode === MODE.BOOKER) {
    if (star.fed === 0 || star.fed > SCHOOL_FED) star.fed = 1;
    star.salary = opts.worth !== undefined ? opts.worth : star.salary;
    star.contract = 0;
    star.clause = 0;
  }
  p.fed = star.fed;
  star.role = mode;
  star.absent = 0;
  if (!continuing) star.relationship = [0, 0, 0, 0, 0, 0, 0];
  if (mode === MODE.WRESTLER && !continuing) {
    star.stat[1] = 55; star.stat[6] = 75;
    if (star.age >= 40) star.age = randInt(30, 38, rng);
  }
  star.health = 100; star.injury = 0; star.injuryTime = 0; star.spirit = 50;
  if (star.scar) for (var s = 1; s <= 16; s++) star.scar[s] = 0;
  if (mode === MODE.WRESTLER) {
    p.bank = 5000;
    if (difficulty >= 3) p.bank = 4000;
    if (difficulty >= 4) p.bank = 3000;
    if (difficulty >= 5) p.bank = 2000;
    if (star.fed < SCHOOL_FED && star.salary > 0 &&
        p.bank < star.salary * (6 - difficulty)) {
      p.bank = star.salary * (6 - difficulty);
    }
    p.showBank = p.bank;
    p.bankMilestone = p.bank;
  } else {
    p.bankMilestone = 0;
  }
  if (mode === MODE.WRESTLER) {
    var h = new Date().getHours();
    p.hours = clamp(h, 12, 19);
    p.minutes = new Date().getMinutes();
    p.seconds = 0;
    p.callTime = p.hours + 3;
  }
  for (var w = 1; w < p.date; w++) p.show[w] = 0;
  if (mode > 0) {
    if (p.show[p.date] < 1) p.show[p.date] = 1;
    if (mode === MODE.WRESTLER) {
      p.match[p.date] = 2; p.gimmick[p.date] = 0; p.matchSize[p.date] = 2;
      if (star.fed === NO_FEDS) {
        p.match[p.date] = 1; p.gimmick[p.date] = 34;
        star.contract = randInt(4, 12, rng);
      }
    }
  }
  p.progress = mode === MODE.WRESTLER ? 9 : 10;
  p.mission = 0; p.incident = 0;
  return ok(p.fed);
}

// ---- IEBJOHGILNF: advance one week. Date wraps at 48 (year++, mission
// cleared, resetRequest flips to the other mode). Sleep recovery (wrestler
// mode): up to 10 hours, health += Stamina/10 * quality per hour, spirit
// lerps 10% toward 15 + Attitude/2 per hour; quality 0.6 base (0.7 on a
// platform, 0.9 on a bed-type platform, 0.8 in exhibition). callTime
// re-rolls 18-22; clock resets to 12:00. Returns { slept, events } where
// events are promo ids 56/57 (bad sleep) for the news system.
function advanceWeek(p, opts) {
  if (!p) return fail('no-progress');
  opts = opts || {};
  var mode = opts.mode || 0;
  var rng = opts.rng;
  p.date++;
  var events = [];
  if (p.date > 48) {
    p.date = 1; p.year++; p.years++;
    generateYear(p, 0, mode, rng);
    if (mode === MODE.WRESTLER) p.resetRequest = 2;
    if (mode === MODE.BOOKER) p.resetRequest = 1;
    if (p.mission > 0) p.mission = 0;
  }
  var slept = 0;
  if (mode === MODE.WRESTLER && opts.star) {
    var star = opts.star;
    var quality = 0.6;
    if (star.platform !== 0) quality = 0.7;
    if (star.platform > 0 && (opts.platformType === 12 || opts.platformType === 33)) quality = 0.9;
    if (opts.exhibitionView) quality = 0.8;
    p.sleepHours = 1; p.sleepQuality = quality;
    if (p.hours < 6 || p.hours > p.callTime + 1) {
      while ((p.hours < 8 || p.hours > p.callTime + 1) && p.sleepHours < 10) {
        p.hours++;
        p.sleepHours++;
        if (p.hours >= 24) p.hours = 0;
        star.health += star.stat[5] / 10 * quality;
        star.spirit += (15 + star.stat[6] / 2 - star.spirit) * 0.1;
      }
      slept = p.sleepHours;
      if (randRange(0.5, 0.8, rng) > quality) events.push(56);
      if (p.sleepHours < 6 && randInt(-6, p.sleepHours, rng) < 0) events.push(57);
    }
  }
  p.callTime = randInt(18, 22, rng);
  p.hours = 12; p.minutes = 0; p.seconds = 0;
  p.progress = 0; p.incident = 0;
  return ok({ date: p.date, year: p.year, slept: slept, events: events });
}

// ---- FMEOAKCEOBG: the booker is fired — the fed owner becomes booker
// (owner 0 falls back to Hollywood's booker); the fired booker goes to
// Hollywood if it has <35 members, else becomes a free agent. Pure data
// op over a fedData map (id -> WE_ROSTER fed object) + chars map.
function fireBooker(fedData, chars, fedId, newBookerId) {
  if (!fedData || !fedData[fedId]) return fail('no-fed');
  var fed = fedData[fedId];
  var owner = newBookerId || fed.owner;
  if (!owner) owner = fedData[NO_FEDS] ? fedData[NO_FEDS].booker : 0;
  if (chars[owner]) chars[owner].fed = fedId;
  fed.booker = owner;
  var firedId = chars && chars._bookerId;
  if (firedId && chars[firedId]) {
    var hollywood = fedData[NO_FEDS];
    chars[firedId].fed = hollywood && hollywood.size < 35 ? NO_FEDS : 0;
  }
  return ok(owner);
}

// ---- MBGDIFJMIHA: set up an inter-promotional show on a week — the rival
// fed's roster (except its booker) heals halfway to 100. The Card build
// itself is NOT ported (Card.cs segment objects).
function interpromoShow(p, rivalFedChars, rivalBookerId) {
  if (!p) return fail('no-progress');
  p.show[p.date] = 4;
  if (rivalFedChars) {
    for (var i = 0; i < rivalFedChars.length; i++) {
      var c = rivalFedChars[i];
      if (c && c.id !== rivalBookerId) c.health = (c.health + 100) / 2;
    }
  }
  return ok(4);
}

// ---- EEANPLJLLMA (PARTIAL): assign this week's promo. Ports the opening
// branches read in this lane: rivalry level (1 neutral / 2 enemy /
// 3 friend), the win-streak promo (-1125), gender/salary promos
// (1057-1059, 1118), title-challenge promos (1080-1084), health (1105)
// and spirit (1119) promos, and the new-signing promos (1012/1013).
// The remaining table (Progress.cs lines ~560-1125, promo ids 1004-1124,
// 114 assignments) is NOT ported — its text lives in NEGAFEHECNL.cs.
// Returns the promo id (negative = the opponent's promo) or 0.
// ctx: { mode, star, opp, rng, attitude(a,b), starRole, oppRole,
// starTitles, oppTitles, champ (fed champ lookup), inMatch(charId),
// matchInProgress, matchFormat, winStreak (precomputed), promoSeen(id),
// crowdSize (World.crowdSize), difficulty (EALPMJIAPLA) }.
function assignPromo(p, ctx) {
  ctx = ctx || {};
  var rng = ctx.rng;
  var star = ctx.star || {}, opp = ctx.opp || {};
  var attitude = ctx.attitude || function () { return 0; };
  var promo = 0, promoVariable = 0;
  var rivalry = 1;
  if (attitude(star.id, opp.id) === 0) rivalry = 2;
  if (attitude(star.id, opp.id) > 0) rivalry = 3;
  if (p.promo[p.date] !== 0) return { promo: p.promo[p.date], variable: p.promoVariable[p.date], rivalry: rivalry };
  var streak = ctx.winStreak !== undefined ? ctx.winStreak : winStreak(p);
  var diff = ctx.difficulty || 0;
  if (randInt(-((diff + 2) * (diff + 2) * (diff + 2)), streak, rng) > 4 && diff < 4 &&
      (!ctx.promoSeen || (ctx.promoSeen(1125) === 0 && ctx.promoSeen(1262) === 0))) {
    promo = -1125; promoVariable = streak;
  }
  var roll;
  if (star.gender === 1) {
    roll = randInt(0, 28 * rivalry, rng);
    if (roll === 0 && opp.gender === 0) promo = -1057;
    if (roll === 1 && opp.gender === 0) promo = 1058;
    if (roll === 2 && opp.gender === 1) promo = 1059 * (randInt(0, 1, rng) === 0 ? -1 : 1);
    if (roll === 3 && opp.gender === 0 && star.salary > 0 && star.salary < opp.salary) promo = 1118;
  }
  if (opp.gender === 1 && star.gender === 0) {
    roll = randInt(0, 9 * rivalry, rng);
    if (roll === 0) promo = 1057;
    if (roll === 1) promo = -1058;
    if (roll === 2 && star.salary > 0 && star.salary < opp.salary) promo = -1118;
  }
  if (attitude(star.id, opp.id) >= 0) {
    roll = randInt(0, 28, rng);
    if (star.fed !== 10 && opp.fed !== 10) {
      if ((ctx.starRole || 0) === 0 && star.clause === 8) roll = randInt(0, 6, rng);
      if ((ctx.starRole || 0) === 0 && roll >= 1 && roll <= 3 &&
          (ctx.matchInProgress || 0) <= 0 && star.fed !== 10 &&
          ctx.champ && ctx.champ(star.fed, roll) > 0 &&
          ctx.starTitle && ctx.starTitle(roll) > 0 &&
          (!ctx.inMatch || ctx.inMatch(ctx.champ(star.fed, roll)) === 0)) {
        promo = 1080 + roll;
        promoVariable = ctx.champ(star.fed, roll);
        if ((ctx.oppRole || 0) === 0 && randInt(0, 2, rng) === 0) promo = -promo;
      }
      if (roll >= 4 && roll <= 7 && (ctx.matchInProgress || 0) > 0 &&
          (ctx.matchFormat || 0) === 4 && star.fed !== 8 && star.fed !== 10 &&
          ctx.champ && ctx.champ(star.fed, 4) > 0 &&
          (!ctx.inMatch || (ctx.inMatch(ctx.champ(star.fed, 4)) === 0 &&
                            ctx.inMatch(ctx.champ(star.fed, 5)) === 0))) {
        if ((ctx.starRole || 0) === 0 && star.relationship && star.relationship[2] > 0) {
          promo = 1084; promoVariable = ctx.champ(star.fed, 4);
        }
        if ((ctx.oppRole || 0) === 0 && opp.relationship && opp.relationship[2] > 0) {
          promo = -1084; promoVariable = ctx.champ(star.fed, 4);
        }
      }
    }
    if (star.relationship && star.relationship[4] > 0 && roll === 8 &&
        (!ctx.inMatch || ctx.inMatch(star.relationship[4]) === 0)) {
      promo = 1080; promoVariable = star.relationship[4];
    }
    if (opp.relationship && opp.relationship[4] > 0 && roll === 9 &&
        (!ctx.inMatch || ctx.inMatch(opp.relationship[4]) === 0)) {
      promo = -1080; promoVariable = opp.relationship[4];
    }
  }
  if (star.health < 50 && opp.health > star.health + 50 &&
      randRange(0, 50 + star.health, rng) <= 5 * (3 - rivalry)) promo = -1105;
  if (opp.health < 50 && star.health > opp.health + 50 &&
      randRange(0, 50 + opp.health, rng) <= 5 * (3 - rivalry)) promo = 1105;
  if (star.spirit > 50 && randRange(-100, star.spirit, rng) > opp.spirit) promo = -1119;
  if (opp.spirit > 50 && randRange(-100, opp.spirit, rng) > star.spirit) promo = 1119;
  if (star.contract === 1 && randRange(0, star.stat ? star.stat[1] : 0, rng) > 50) {
    promo = star.heel > 0 ? 1013 : 1012;
  }
  if (opp.contract === 1 && randRange(0, opp.stat ? opp.stat[1] : 0, rng) > 25) {
    promo = opp.heel > 0 ? -1013 : -1012;
  }
  roll = randInt(0, 30 * rivalry, rng);
  if (roll === 0) promo = 1027 * (randInt(0, 1, rng) === 0 ? -1 : 1);
  if (roll === 1 && (ctx.crowdSize || 0) > 0) {
    promo = star.heel > 0 ? 1047 : -1047;
  }
  return { promo: promo, variable: promoVariable, rivalry: rivalry, partial: true };
}

var api = {
  enabled: true,
  WEEKS_PER_YEAR: WEEKS_PER_YEAR, WEEKS_PER_MONTH: WEEKS_PER_MONTH,
  NO_FEDS: NO_FEDS, SCHOOL_FED: SCHOOL_FED, NO_CHARS: NO_CHARS,
  MAX_MATCH_TYPE: MAX_MATCH_TYPE, SHOW: SHOW, MODE: MODE,
  ordinal: ordinal, money: money,
  monthOfWeek: monthOfWeek, weekInMonth: weekInMonth, weekOfYear: weekOfYear,
  monthName: monthName, dateText: dateText, durationText: durationText,
  careerDateFromRealDate: careerDateFromRealDate,
  createProgress: createProgress, clearWeek: clearWeek, generateYear: generateYear,
  showName: showName, nextShow: nextShow, nextShowAfter: nextShowAfter,
  nextOpponent: nextOpponent, nextFreeDate: nextFreeDate,
  preferredBookingDate: preferredBookingDate, dateVsOpponent: dateVsOpponent,
  isWeekBlocked: isWeekBlocked, collapseEmptyWeeks: collapseEmptyWeeks,
  lastOpponent: lastOpponent, lastResult: lastResult, winStreak: winStreak,
  winRateHistory: winRateHistory, matchCountHistory: matchCountHistory,
  winRate: winRate, matchCount: matchCount, showReadyState: showReadyState,
  pickMatchType: pickMatchType, pickGimmick: pickGimmick,
  pickOpponent: pickOpponent, fillWeek: fillWeek, riskMatch: riskMatch,
  missionText: missionText, titlesHeld: titlesHeld, fedsWorked: fedsWorked,
  titleTrophies: titleTrophies, fedsAtTrophyLevel: fedsAtTrophyLevel,
  hallOfFameRank: hallOfFameRank, lockedRosterCount: lockedRosterCount,
  inheritTrophies: inheritTrophies, decodePastGimmick: decodePastGimmick,
  recordHallOfFame: recordHallOfFame, seedHallOfFame: seedHallOfFame,
  rankHallOfFame: rankHallOfFame,
  startCareer: startCareer, advanceWeek: advanceWeek,
  fireBooker: fireBooker, interpromoShow: interpromoShow,
  assignPromo: assignPromo
};
root.WE_PROGRESS = api;
if (typeof module !== 'undefined' && module.exports) module.exports = api;
})(typeof window !== 'undefined' ? window : (typeof global !== 'undefined' ? global : this));
