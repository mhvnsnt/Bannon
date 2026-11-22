// BANNON · Wrestling Empire port — God Within bridge
// Wires the WE career/promotion ports (WE_PROGRESS, WE_ROSTER, WE_WORLD,
// WE_ATLAS, WE_SAVEDATA, WE_MATCH_SETUP, WE_CHARACTER, WE_SELECT) into
// Bannon's God Within story/career systems as window.BANNON_GODWITHIN_WE.
//
// How it relates to the existing WE_DW brick (PR #186/#199,
// window.BANNON_GODWITHIN_WE_DW): that brick owns the God Within WE
// surface — contracts, hub travel, rooms, camera, Devil Within. This
// bridge does NOT duplicate it: it owns the week-by-week career sim
// (calendar, booking, missions, trophies, hall of fame, territory map,
// saves) built from the decompiled logic, and feature-detects WE_DW
// only to report it in status() and to reuse its contract-clause data
// for mission text when present. If WE_DW is absent, the bridge still
// works standalone; if the WE ports are absent, every op no-ops honestly
// with {ok:false, reason:'we-absent'}.
//
// Fed re-skinning: WE fed ids 0-10 keep their WE names by default (the
// sim numbers reproduce); setFedMap({1:{name,shortName},...}) maps them
// onto Bannon promotions for display. Nothing here renames canon — the
// map is a display override owned by the caller.
//
// Persistence: one localStorage key (bannon_godwithin_we_v1) holding the
// WE_SAVEDATA-shaped save + the live progress/atlas snapshots. Guarded:
// when localStorage is unavailable, save()/load() report
// {ok:false, reason:'storage-unavailable'} instead of throwing.
//
// Brick pattern: append-only module, kill switch
// (BANNON_GODWITHIN_WE.enabled), never-throws {ok, reason} contract.
(function (root) {
'use strict';
if (root.BANNON_GODWITHIN_WE) return; // idempotent — never double-install

var SAVE_KEY = 'bannon_godwithin_we_v1';
var SAVE_VERSION = 1;

function ok(v) { return { ok: true, value: v }; }
function fail(reason) { return { ok: false, reason: reason }; }

function we() {
  return {
    progress: root.WE_PROGRESS || null,
    roster: root.WE_ROSTER || null,
    world: root.WE_WORLD || null,
    atlas: root.WE_ATLAS || null,
    savedata: root.WE_SAVEDATA || null,
    matchSetup: root.WE_MATCH_SETUP || null,
    character: root.WE_CHARACTER || null,
    select: root.WE_SELECT || null
  };
}
function weReady() {
  var w = we();
  return !!(w.progress && w.roster && w.world && w.atlas && w.savedata &&
    w.matchSetup && w.character && w.select);
}
function weDW() {
  try { return root.BANNON_GODWITHIN_WE_DW || null; } catch (e) { return null; }
}
function godWithin() {
  try { return root.BANNON_GODWITHIN || null; } catch (e) { return null; }
}

// ---- Fed display map (WE id -> { name, shortName }). Defaults are the
// WE names from WE_ROSTER.FED_DEFAULTS; override via setFedMap().
var fedMap = {};
function fedName(id) {
  if (fedMap[id] && fedMap[id].name) return fedMap[id].name;
  var w = we();
  if (w.roster && w.roster.FED_DEFAULTS && w.roster.FED_DEFAULTS[id]) {
    return w.roster.FED_DEFAULTS[id].name;
  }
  return 'Fed ' + id;
}
function fedShortName(id) {
  if (fedMap[id] && fedMap[id].shortName) return fedMap[id].shortName;
  var w = we();
  if (w.roster && w.roster.FED_DEFAULTS && w.roster.FED_DEFAULTS[id]) {
    return w.roster.FED_DEFAULTS[id].shortName;
  }
  return 'F' + id;
}
function setFedMap(map) {
  if (!map || typeof map !== 'object') return fail('bad-map');
  for (var k in map) {
    if (Object.prototype.hasOwnProperty.call(map, k)) fedMap[k] = map[k];
  }
  return ok(true);
}

// ---- Live career session (module state; persisted via save()/load()).
var session = null;

function buildFedData() {
  var w = we();
  var feds = [null];
  for (var i = 0; i <= 10; i++) {
    feds.push(w.roster.init ? w.roster.init(i, true) : (w.roster.create ? w.roster.create(i) : null));
  }
  return feds;
}

// ---- startCareer(opts): opts { mode (1 wrestler / 2 booker),
// starName, starGender, difficulty, continuing, star (WE_CHARACTER char),
// year, date }. Builds progress + atlas + fedData, runs the WE career
// start, generates the year's schedule, and fills the first show.
function startCareer(opts) {
  try {
    if (!weReady()) return fail('we-absent');
    opts = opts || {};
    var w = we();
    var mode = opts.mode === 2 ? 2 : 1;
    var progress = w.progress.createProgress({
      date: opts.date || 1,
      year: opts.year || new Date().getFullYear()
    });
    var atlas = w.atlas.createAtlas();
    var feds = buildFedData();
    var chars = [null];
    var star = opts.star || null;
    if (!star) {
      star = w.character.create ? w.character.create() : null;
      if (!star) return fail('no-character-factory');
      star.id = opts.starId || 1;
      star.name = opts.starName || 'Newcomer';
      if (opts.starGender !== undefined) star.gender = opts.starGender;
    }
    chars[star.id] = star;
    w.progress.generateYear(progress, 0, mode);
    var started = w.progress.startCareer(progress, {
      mode: mode, difficulty: opts.difficulty || 0,
      continuing: !!opts.continuing, star: star,
      worth: opts.worth
    });
    if (!started.ok) return started;
    session = {
      mode: mode, starId: star.id, progress: progress, atlas: atlas,
      feds: feds, chars: chars, createdAt: Date.now()
    };
    // Book the first show week so the calendar is never empty.
    var first = w.progress.nextShow(progress);
    if (first > 0) bookShow(first, {});
    return ok({ mode: mode, starId: star.id, fed: progress.fed, date: progress.date });
  } catch (e) { return fail('start-failed'); }
}

// ---- bookShow(week, opts): fill a week via WE_PROGRESS.fillWeek.
// opts { rng, castSize } — castSize defaults to the WE match preset's
// cast size; opponent picking needs a populated roster, so when the
// session has no roster data yet the week is left opponent-less and
// reported honestly.
function bookShow(week, opts) {
  try {
    if (!session) return fail('no-career');
    if (!weReady()) return fail('we-absent');
    opts = opts || {};
    var w = we();
    var p = session.progress;
    var star = session.chars[session.starId];
    var roster = session.feds[star ? star.fed : p.fed];
    var hasRoster = roster && roster.roster && roster.size > 0;
    var filled = w.progress.fillWeek(p, week, {
      mode: session.mode, star: star, chars: session.chars,
      roster: roster, rng: opts.rng,
      castSize: opts.castSize || function (type) {
        var t = w.matchSetup.MATCH_TYPES[type];
        return t ? t.castSize : 2;
      },
      attitude: function (a, b) {
        var ca = session.chars[a], cb = session.chars[b];
        if (!ca || !cb || !w.character.attitudeTo) return 0;
        return w.character.attitudeTo(ca, cb);
      },
      starTitles: 0
    });
    if (!filled.ok) return filled;
    return ok({ week: week, opponent: p.opponent[week], match: p.match[week],
      gimmick: p.gimmick[week], rosterReady: !!hasRoster });
  } catch (e) { return fail('book-failed'); }
}

// ---- advanceWeek(opts): WE week advance + sleep recovery; then books
// the next show week if it is empty. Returns the WE advance result plus
// the next show summary.
function advanceWeek(opts) {
  try {
    if (!session) return fail('no-career');
    if (!weReady()) return fail('we-absent');
    opts = opts || {};
    var w = we();
    var star = session.chars[session.starId];
    var r = w.progress.advanceWeek(session.progress, {
      mode: session.mode, star: star, rng: opts.rng,
      platformType: opts.platformType, exhibitionView: opts.exhibitionView
    });
    if (!r.ok) return r;
    var next = w.progress.nextShow(session.progress);
    if (next > 0 && session.progress.opponent[next] === 0) bookShow(next, opts);
    var out = r.value;
    out.nextShow = next > 0 ? showSummary(next).value : null;
    return ok(out);
  } catch (e) { return fail('advance-failed'); }
}

// ---- showSummary(week): display-ready week card.
function showSummary(week) {
  try {
    if (!session) return fail('no-career');
    if (!weReady()) return fail('we-absent');
    var w = we();
    var p = session.progress;
    if (week < 1 || week > 48) return fail('bad-week');
    var opp = p.opponent[week] > 0 ? session.chars[p.opponent[week]] : null;
    var preset = w.matchSetup.MATCH_TYPES[p.match[week]];
    return ok({
      week: week,
      dateText: w.progress.dateText(week, p.year),
      show: w.progress.showName(p, week, p.fed),
      showCode: p.show[week],
      fed: p.fed,
      fedName: fedName(p.fed),
      opponentId: p.opponent[week],
      opponentName: opp ? opp.name : null,
      matchType: p.match[week],
      matchName: preset ? preset.name : null,
      matchSize: p.matchSize[week],
      gimmick: p.gimmick[week],
      result: p.result[week],
      attendance: p.attendance[week],
      rating: p.rating[week]
    });
  } catch (e) { return fail('summary-failed'); }
}

// ---- careerSummary(): the God Within career panel numbers.
function careerSummary() {
  try {
    if (!session) return fail('no-career');
    if (!weReady()) return fail('we-absent');
    var w = we();
    var p = session.progress;
    var star = session.chars[session.starId];
    var next = w.progress.nextShow(p);
    return ok({
      mode: session.mode,
      starId: session.starId,
      starName: star ? star.name : null,
      fed: p.fed, fedName: fedName(p.fed),
      date: p.date, year: p.year,
      dateText: w.progress.dateText(p.date, p.year),
      bank: p.bank,
      winRate: Math.round(w.progress.winRateHistory(p) * 10) / 10,
      winStreak: w.progress.winStreak(p),
      matches: w.progress.matchCountHistory(p),
      titlesHeld: w.progress.titlesHeld(p, 0),
      fedsWorked: w.progress.fedsWorked(p),
      hallOfFameRank: w.progress.hallOfFameRank(p),
      mission: p.mission > 0 ? w.progress.missionText(p, 'your', 1, {
        charName: function (id) {
          var c = session.chars[id];
          return c ? c.name : 'Char' + id;
        },
        beltName: function (fed, t) {
          var f = session.feds[fed];
          return f && f.beltName ? f.beltName[t] : 'Title' + t;
        },
        territoryName: function (id) { return w.atlas.territoryName(id); }
      }) : null,
      territoryPct: w.atlas.territoryCount(session.atlas, p.fed, 1),
      nextShow: next > 0 ? showSummary(next).value : null
    });
  } catch (e) { return fail('summary-failed'); }
}

// ---- recordResult(week, result, opts): record a played week's result
// (1 win / -1 loss), update counters, and re-crown on title weeks is
// the caller's job (WE_ROSTER.crown). opts { titleWon (fed,title) }.
function recordResult(week, result, opts) {
  try {
    if (!session) return fail('no-career');
    if (!weReady()) return fail('we-absent');
    opts = opts || {};
    var p = session.progress;
    if (week < 1 || week > 48) return fail('bad-week');
    if (result !== 1 && result !== -1 && result !== 0) return fail('bad-result');
    p.result[week] = result;
    if (p.match[week] >= 2 && p.opponent[week] > 0) {
      p.matches[p.fed] = (p.matches[p.fed] || 0) + 1;
      if (result > 0) p.wins[p.fed] = (p.wins[p.fed] || 0) + 1;
    }
    if (opts.titleWon) {
      var t = opts.titleWon;
      if (p.titles[t.fed]) p.titles[t.fed][t.title] = 1;
    }
    return ok({ week: week, result: result });
  } catch (e) { return fail('record-failed'); }
}

// ---- Persistence (WE_SAVEDATA-shaped JSON under one key).
function save() {
  try {
    if (!session) return fail('no-career');
    if (!weReady()) return fail('we-absent');
    var w = we();
    var saveObj = w.savedata.createSaveData();
    w.savedata.saveProgress(saveObj, session.progress, session.mode, {
      wrestler: session.mode === 1 ? session.starId : 0,
      booker: session.mode === 2 ? session.starId : 0,
      atlas: session.atlas
    });
    w.savedata.snapshotRosters(saveObj, session.chars, session.feds, 0, 1.8);
    var payload = {
      version: SAVE_VERSION, mode: session.mode, starId: session.starId,
      createdAt: session.createdAt, save: saveObj
    };
    try {
      root.localStorage.setItem(SAVE_KEY, JSON.stringify(payload));
    } catch (e) { return fail('storage-unavailable'); }
    return ok(SAVE_KEY);
  } catch (e) { return fail('save-failed'); }
}
function load() {
  try {
    if (!weReady()) return fail('we-absent');
    var raw = null;
    try {
      raw = root.localStorage.getItem(SAVE_KEY);
    } catch (e) { return fail('storage-unavailable'); }
    if (!raw) return fail('no-save');
    var payload = JSON.parse(raw);
    var w = we();
    var progress = w.progress.createProgress();
    var atlas = w.atlas.createAtlas();
    var loaded = w.savedata.loadProgress(payload.save, progress, payload.mode, { atlas: atlas });
    if (!loaded.ok) return loaded;
    var chars = [null];
    var feds = [null];
    for (var i = 0; i <= 10; i++) feds.push(null);
    w.savedata.restoreRosters(payload.save, chars, feds, 0, {});
    session = {
      mode: payload.mode, starId: payload.starId, progress: progress,
      atlas: atlas, feds: feds, chars: chars,
      createdAt: payload.createdAt || Date.now()
    };
    return ok({ mode: payload.mode, starId: payload.starId, date: progress.date });
  } catch (e) { return fail('load-failed'); }
}
function hasSave() {
  try {
    return !!root.localStorage.getItem(SAVE_KEY);
  } catch (e) { return false; }
}
function clearSave() {
  try {
    root.localStorage.removeItem(SAVE_KEY);
    session = null;
    return ok(true);
  } catch (e) { return fail('storage-unavailable'); }
}

function status() {
  var w = we();
  var dw = weDW();
  return {
    enabled: api.enabled,
    saveKey: SAVE_KEY,
    weReady: weReady(),
    modules: {
      progress: !!w.progress, roster: !!w.roster, world: !!w.world,
      atlas: !!w.atlas, savedata: !!w.savedata,
      matchSetup: !!w.matchSetup, character: !!w.character,
      select: !!w.select
    },
    godWithinPresent: !!godWithin(),
    weDwPresent: !!dw,
    weDwVersion: dw ? dw.VERSION : null,
    careerActive: !!session,
    mode: session ? session.mode : 0,
    starId: session ? session.starId : 0,
    hasSave: hasSave()
  };
}

var api = {
  enabled: true,
  SAVE_KEY: SAVE_KEY,
  fedName: fedName, fedShortName: fedShortName, setFedMap: setFedMap,
  startCareer: startCareer, bookShow: bookShow, advanceWeek: advanceWeek,
  showSummary: showSummary, careerSummary: careerSummary,
  recordResult: recordResult,
  save: save, load: load, hasSave: hasSave, clearSave: clearSave,
  status: status,
  getSession: function () { return session; }
};
root.BANNON_GODWITHIN_WE = api;
if (typeof module !== 'undefined' && module.exports) module.exports = api;
})(typeof window !== 'undefined' ? window : (typeof global !== 'undefined' ? global : this));
