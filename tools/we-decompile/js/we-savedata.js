// BANNON · Wrestling Empire port — SaveData (save schema / options / migrations)
// Port of SaveData.cs (1,287 lines) (Wrestling Empire decompile, ilspycmd 8.2;
// source: mhvnsnt/game-reverse-engineering teardown/wrestling-empire/
// decompiled/Assembly-CSharp/, commit a27f6f1e30).
//
// SaveData is the whole save file: roster snapshots (saved + backup),
// wrestler/booker progress (two parallel tracks — the "booking" arrays
// hold the booker career), the 48-week schedule, arena config, options,
// camera, hall of fame, atlas, stock, and controller calibration.
//
// The options use READABLE setting keys in this port (difficulty,
// matchLength, roam, ...); OPTIONS_MAP records the exact C# field each
// key round-trips through. QUIRK (faithful): optLight/optSigns/
// optExpressions are SAVED but never restored by PEDMCEBEOCE — the load
// path drops them. saveOptions/loadOptions reproduce that.
//
// Version migrations (FCMMKIBFKHK, 1.02 -> 1.76) are ported as data +
// applyMigrations() over plain save/char/atlas/progress objects. Steps
// that need live Unity state are reported as skipped, never faked.
//
// Card segments (save.card) are opaque here — the load path only reads
// segment.time/segment.rating to update best/worst ratings; pass them
// through as plain objects.
//
// Brick pattern: append-only module, kill switch (WE_SAVEDATA.enabled),
// never-throws {ok, reason} contract on mutating ops. Pure logic.
(function (root) {
'use strict';
if (root.WE_SAVEDATA) return; // idempotent — never double-install

var NO_CHARS = 350;
var NO_FEDS = 10;
var WEEKS = 48;
var NO_TERRITORIES = 46;
var FED_LIMIT = 48;

function arr(n, fill) {
  var a = new Array(n);
  for (var i = 0; i < n; i++) a[i] = fill;
  return a;
}
function arr2(rows, cols, fill) {
  var a = [];
  for (var i = 0; i < rows; i++) a.push(arr(cols, fill));
  return a;
}
function clone(v) {
  return v === undefined ? undefined : JSON.parse(JSON.stringify(v));
}
function randInt(min, max, rng) {
  var r = rng || Math.random;
  return Math.floor(r() * (max - min + 1)) + min;
}
function ok(v) { return { ok: true, value: v }; }
function fail(reason) { return { ok: false, reason: reason }; }

// ---- Save schema with C# field defaults. Arrays are 1-indexed where the
// C# is (weeks 1..48, chars 1..350, feds 0..10, territories 1..46).
function createSaveData(overrides) {
  var s = {
    savedChars: null, savedFeds: null, backupChars: null, backupFeds: null,
    wrestler: 0, booker: 0,
    progress: 0, minutes: 0, hours: 0, callTime: 0,
    date: 0, year: 0, years: 0, resetRequest: 0,
    mission: 0, missionClient: 0, missionTarget: 0, missionDeadline: 0,
    bookingMission: 0, bookingMissionClient: 0, bookingMissionTarget: 0,
    bookingMissionDeadline: 0,
    bestAttendance: 0, worstAttendance: 0, bestEverAttendance: 0,
    bestRating: 3000, worstRating: 3000,
    bank: 0, bankMilestone: 0, fedBankMilestone: 0,
    matches: arr(11, 0), wins: arr(11, 0),
    titles: arr2(11, 5, 0), trophies: arr2(11, 6, 0),
    charUnlock: arr(NO_CHARS + 1, 0), fedUnlock: arr(11, 0),
    show: arr(49, 0), opponent: arr(49, 0), match: arr(49, 0),
    matchSize: arr(49, 0), gimmick: arr(49, 0), promo: arr(49, 0),
    promoVariable: arr(49, 0), result: arr(49, 0), territory: arr(49, 0),
    attendance: arr(49, 0), rating: arr(49, 0),
    arenaVenue: 0, arenaFog: 0, arenaBarriers: 0, arenaCage: 0,
    ringSize: 0, ringShape: 0, ringRopes: 0, ringCanvas: 0, ringApron: 0,
    ringPosts: 0, ringPads: 0, ringMat: 0,
    ringColourR: arr(6, 0), ringColourG: arr(6, 0), ringColourB: arr(6, 0),
    // options
    optMaiDan: 0, optVersion: 0, optLevel: 0, optLength: 0, optRoam: 0,
    optTagControl: 0, optSizeDifference: 0, optEntrances: 0, optExit: 0,
    optMap: 0, optPopulation: 0, optReferees: 0, optManagers: 0,
    optAnnouncers: 0, optIntruders: 0, optInherit: 0, optMeters: 0,
    optRatings: 0, optFX: 0, optGore: 0, optPhotos: 0, optPrompts: 0,
    buttonScale: 0, buttonAlpha: 0, musicVol: 0, soundVol: 0,
    camType: 0, camScope: 0, camDistracted: 1, camRoamType: 0,
    camRoamScope: 0, camZoom: 0, camHeight: 0, optFrameRate: 0,
    camSaturation: 0, optOutline: 1, optResolution: 0, optLight: 0,
    optShadows: 0, optSigns: 0, optExpressions: 0,
    charsVersion: 0, incident: 0,
    bookingShow: arr(49, 0), bookingOpponent: arr(49, 0),
    bookingResult: arr(49, 0), bookingPromo: arr(49, 0),
    bookingPromoVariable: arr(49, 0), profit: arr(49, 0),
    card: arr(49, null),
    optLabels: 0, optAging: 0,
    atlasOwner: arr(47, 0), atlasOldOwner: arr(47, 0), atlasFans: arr(47, 0),
    atlasLike: arr(47, 0), atlasDislike: arr(47, 0), atlasLaunch: 0,
    hiChar: arr(11, 0), hiName: arr(11, ''), hiFed: arr(11, 0),
    hiWeeks: arr(11, 0), hiWins: arr(11, 0), hiTitles: arr(11, 0),
    hiWealth: arr(11, 0), hiFriends: arr(11, 0), hiStats: arr(11, 0),
    stockVersion: 0, stockFurniture: null, stockWeapons: null,
    weather: 0, floodLevel: 0, floodTarget: 0,
    padType: arr(5, 0), padName: arr(5, ''),
    backButton: 3, optDPad: 0, calibrated: '',
    calibInputType: arr(21, 0), calibInputID: arr(21, 0),
    controllersDisconnected: 0
  };
  if (overrides) for (var k in overrides) if (Object.prototype.hasOwnProperty.call(overrides, k)) s[k] = overrides[k];
  return s;
}

// ---- Options map: readable setting key -> save field. The "restored"
// column is false for the three fields the load path drops (see header).
var OPTIONS_MAP = [
  { key: 'difficulty', field: 'optLevel', restored: true },
  { key: 'matchLength', field: 'optLength', restored: true },
  { key: 'roam', field: 'optRoam', restored: true },
  { key: 'tagControl', field: 'optTagControl', restored: true },
  { key: 'sizeDifference', field: 'optSizeDifference', restored: true },
  { key: 'entrances', field: 'optEntrances', restored: true },
  { key: 'exit', field: 'optExit', restored: true },
  { key: 'map', field: 'optMap', restored: true },
  { key: 'maxCast', field: 'optPopulation', restored: true },
  { key: 'referees', field: 'optReferees', restored: true },
  { key: 'managers', field: 'optManagers', restored: true },
  { key: 'announcers', field: 'optAnnouncers', restored: true },
  { key: 'intruders', field: 'optIntruders', restored: true },
  { key: 'inherit', field: 'optInherit', restored: true },
  { key: 'meters', field: 'optMeters', restored: true },
  { key: 'ratings', field: 'optRatings', restored: true },
  { key: 'fx', field: 'optFX', restored: true },
  { key: 'violence', field: 'optGore', restored: true },
  { key: 'photos', field: 'optPhotos', restored: true },
  { key: 'prompts', field: 'optPrompts', restored: true },
  { key: 'weapons', field: 'optLight', restored: false },
  { key: 'shadows', field: 'optShadows', restored: true },
  { key: 'signs', field: 'optSigns', restored: false },
  { key: 'expressions', field: 'optExpressions', restored: false },
  { key: 'labels', field: 'optLabels', restored: true },
  { key: 'aging', field: 'optAging', restored: true },
  { key: 'outline', field: 'optOutline', restored: true },
  { key: 'frameRate', field: 'optFrameRate', restored: true },
  { key: 'resolution', field: 'optResolution', restored: true },
  { key: 'dpad', field: 'optDPad', restored: true }
];
// ---- PLCEMOKLLCP (options half) / PEDMCEBEOCE (options half).
function saveOptions(save, settings) {
  if (!save || !settings) return fail('no-save-or-settings');
  for (var i = 0; i < OPTIONS_MAP.length; i++) {
    var m = OPTIONS_MAP[i];
    if (settings[m.key] !== undefined) save[m.field] = settings[m.key];
  }
  if (settings.version !== undefined) save.optVersion = settings.version;
  if (settings.buttonScale !== undefined) save.buttonScale = settings.buttonScale;
  if (settings.buttonAlpha !== undefined) save.buttonAlpha = settings.buttonAlpha;
  if (settings.musicVol !== undefined) save.musicVol = settings.musicVol;
  if (settings.soundVol !== undefined) save.soundVol = settings.soundVol;
  if (settings.camType !== undefined) save.camType = settings.camType;
  if (settings.camScope !== undefined) save.camScope = settings.camScope;
  if (settings.camRoamType !== undefined) save.camRoamType = settings.camRoamType;
  if (settings.camRoamScope !== undefined) save.camRoamScope = settings.camRoamScope;
  if (settings.camDistracted !== undefined) save.camDistracted = settings.camDistracted;
  if (settings.camZoom !== undefined) save.camZoom = settings.camZoom;
  if (settings.camHeight !== undefined) save.camHeight = settings.camHeight;
  if (settings.camSaturation !== undefined) save.camSaturation = settings.camSaturation;
  return ok(true);
}
function loadOptions(save) {
  if (!save) return fail('no-save');
  var settings = {};
  for (var i = 0; i < OPTIONS_MAP.length; i++) {
    var m = OPTIONS_MAP[i];
    if (m.restored) settings[m.key] = save[m.field];
  }
  settings.version = save.optVersion;
  settings.buttonScale = save.buttonScale;
  settings.buttonAlpha = save.buttonAlpha;
  settings.musicVol = save.musicVol;
  settings.soundVol = save.soundVol;
  settings.camType = save.camType;
  settings.camScope = save.camScope;
  settings.camRoamType = save.camRoamType;
  settings.camRoamScope = save.camRoamScope;
  settings.camDistracted = save.camDistracted;
  settings.camZoom = save.camZoom;
  settings.camHeight = save.camHeight;
  settings.camSaturation = save.camSaturation;
  return ok(settings);
}

// ---- PLCEMOKLLCP: save progress into a save object. mode 1 = wrestler
// track, 2 = booker track. progress is WE_PROGRESS-shaped; atlas is
// WE_ATLAS-shaped (booker only); world is { weather, floodLevel,
// floodTarget }; arena is the booker arena config (booker only).
function saveProgress(save, progress, mode, extras) {
  if (!save || !progress) return fail('no-save-or-progress');
  extras = extras || {};
  if (extras.wrestler !== undefined) save.wrestler = extras.wrestler;
  if (extras.booker !== undefined) save.booker = extras.booker;
  save.progress = progress.progress;
  save.callTime = progress.callTime;
  save.minutes = progress.minutes;
  save.hours = progress.hours;
  save.date = progress.date;
  save.year = progress.year;
  save.years = progress.years;
  save.resetRequest = progress.resetRequest;
  if (mode === 2) save.fedBankMilestone = progress.bankMilestone;
  else { save.bank = progress.bank; save.bankMilestone = progress.bankMilestone; }
  if (mode === 2) {
    save.bookingMission = progress.mission;
    save.bookingMissionClient = progress.missionClient;
    save.bookingMissionTarget = progress.missionTarget;
    save.bookingMissionDeadline = progress.missionDeadline;
  } else {
    save.mission = progress.mission;
    save.missionClient = progress.missionClient;
    save.missionTarget = progress.missionTarget;
    save.missionDeadline = progress.missionDeadline;
  }
  for (var i = 0; i <= NO_FEDS; i++) {
    save.matches[i] = progress.matches[i];
    save.wins[i] = progress.wins[i];
    for (var j = 1; j <= 4; j++) save.titles[i][j] = progress.titles[i][j];
    for (var k = 0; k <= 5; k++) save.trophies[i][k] = progress.trophies[i][k];
  }
  if (progress.charUnlock) {
    for (var l = 1; l <= NO_CHARS; l++) save.charUnlock[l] = progress.charUnlock[l];
  }
  if (mode === 2) {
    save.bestRating = progress.bestRating;
    save.worstRating = progress.worstRating;
  }
  for (var m = 1; m <= WEEKS; m++) {
    if (mode === 1) {
      save.show[m] = progress.show[m];
      save.opponent[m] = progress.opponent[m];
      save.match[m] = progress.match[m];
      save.matchSize[m] = progress.matchSize[m];
      save.gimmick[m] = progress.gimmick[m];
      save.promo[m] = progress.promo[m];
      save.promoVariable[m] = progress.promoVariable[m];
      save.result[m] = progress.result[m];
    }
    if (mode === 2) {
      save.bookingShow[m] = progress.show[m];
      save.territory[m] = progress.territory[m];
      save.attendance[m] = progress.attendance[m];
      save.rating[m] = progress.rating[m];
      save.profit[m] = progress.profit[m];
      save.bookingOpponent[m] = progress.opponent[m];
      save.bookingPromo[m] = progress.promo[m];
      save.bookingPromoVariable[m] = progress.promoVariable[m];
      save.bookingResult[m] = progress.result[m];
      if (extras.cards) save.card[m] = extras.cards[m] || null;
    }
  }
  if (mode === 2 && extras.atlas) {
    var a = extras.atlas;
    for (var n = 1; n <= NO_TERRITORIES; n++) {
      save.atlasOwner[n] = a.owner[n];
      save.atlasOldOwner[n] = a.oldOwner[n];
      save.atlasFans[n] = a.fans[n];
      save.atlasLike[n] = a.like[n];
      save.atlasDislike[n] = a.dislike[n];
    }
    save.atlasLaunch = a.launchFoc;
    save.bestAttendance = progress.bestAttendance;
    save.worstAttendance = progress.worstAttendance;
    save.bestEverAttendance = progress.bestEverAttendance || 0;
  }
  if (mode === 2 && extras.arena) {
    var ar = extras.arena;
    save.arenaVenue = ar.venue || 0;
    save.arenaBarriers = ar.barriers || 0;
    save.arenaCage = ar.cage || 0;
    save.ringSize = ar.ringSize || 0;
    save.ringShape = ar.ringShape || 0;
    save.ringRopes = ar.ringRopes || 0;
    save.ringCanvas = ar.ringCanvas || 0;
    save.ringApron = ar.ringApron || 0;
    save.ringPosts = ar.ringPosts || 0;
    save.ringPads = ar.ringPads || 0;
    save.ringMat = ar.ringMat || 0;
    save.ringColourR = clone(ar.ringColourR) || arr(6, 0);
    save.ringColourG = clone(ar.ringColourG) || arr(6, 0);
    save.ringColourB = clone(ar.ringColourB) || arr(6, 0);
    save.incident = progress.incident;
    save.arenaFog = ar.fog || 0;
  }
  for (var h = 1; h <= 10; h++) {
    save.hiChar[h] = progress.hiChar[h];
    save.hiName[h] = progress.hiName[h];
    save.hiFed[h] = progress.hiFed[h];
    save.hiWeeks[h] = progress.hiWeeks[h];
    save.hiWins[h] = progress.hiWins[h];
    save.hiTitles[h] = progress.hiTitles[h];
    save.hiWealth[h] = progress.hiWealth[h];
    save.hiStats[h] = progress.hiStats[h];
    save.hiFriends[h] = progress.hiFriends[h];
  }
  if (extras.world) {
    save.weather = extras.world.weather || 0;
    save.floodLevel = extras.world.floodLevel || 0;
    save.floodTarget = extras.world.floodTarget || 0;
  }
  if (mode === 1 && extras.stock) {
    save.stockFurniture = extras.stock.furniture || null;
    save.stockWeapons = extras.stock.weapons || null;
    save.stockVersion = extras.stock.version || 0;
  }
  return ok(mode);
}

// ---- PEDMCEBEOCE: restore progress from a save object into a
// WE_PROGRESS-shaped state. mode 1 = wrestler, 2 = booker (auto-switches
// to 2 when there is a booker but no wrestler). ctx: { rng, cards
// (week -> { size, segments: [{time, rating}] }), atlas (WE_ATLAS state
// to fill, booker only), arena (object to fill, booker only), world
// (object to fill: weather/floodLevel/floodTarget/fog) }.
// Returns { mode, wrestler, booker, yearOverride, resetRequest,
// unlocksRepaired } — yearOverride is the saved year when non-zero
// (the C# writes it into the global "current year" setting).
function loadProgress(save, progress, mode, ctx) {
  if (!save || !progress) return fail('no-save-or-progress');
  ctx = ctx || {};
  var rng = ctx.rng;
  var wrestler = save.wrestler, booker = save.booker;
  if (mode === 1 && booker > 0 && wrestler === 0) mode = 2;
  progress.progress = save.progress;
  progress.callTime = save.callTime;
  progress.minutes = save.minutes;
  progress.hours = save.hours;
  if (progress.callTime === 0) {
    progress.callTime = randInt(18, 22, rng);
    progress.hours = progress.callTime - 4;
    progress.minutes = 0;
  }
  progress.date = save.date;
  progress.year = save.year;
  var yearOverride = save.year !== 0 ? save.year : 0;
  progress.years = save.years;
  progress.resetRequest = save.resetRequest;
  if (mode === 2) progress.bankMilestone = save.fedBankMilestone;
  else {
    progress.bank = save.bank;
    progress.showBank = save.bank;
    progress.bankMilestone = save.bankMilestone;
  }
  if (mode === 2) {
    progress.mission = save.bookingMission;
    progress.missionClient = save.bookingMissionClient;
    progress.missionTarget = save.bookingMissionTarget;
    progress.missionDeadline = save.bookingMissionDeadline;
  } else {
    progress.mission = save.mission;
    progress.missionClient = save.missionClient;
    progress.missionTarget = save.missionTarget;
    progress.missionDeadline = save.missionDeadline;
  }
  for (var i = 0; i <= NO_FEDS; i++) {
    progress.matches[i] = save.matches[i];
    progress.wins[i] = save.wins[i];
    for (var j = 1; j <= 4; j++) progress.titles[i][j] = save.titles[i][j];
    if (save.trophies) {
      for (var k = 0; k <= 5; k++) progress.trophies[i][k] = save.trophies[i][k];
    }
  }
  if (!save.trophies) save.trophies = arr2(11, 6, 0);
  if (!progress.charUnlock) progress.charUnlock = arr(NO_CHARS + 1, 0);
  var locked = 0;
  for (var l = 1; l <= NO_CHARS; l++) {
    progress.charUnlock[l] = save.charUnlock[l];
    if (progress.charUnlock[l] === 0) locked++;
  }
  var unlocksRepaired = 0;
  if (locked > NO_CHARS / 4) {
    for (var m = 1; m <= NO_CHARS; m++) {
      if (progress.charUnlock[m] === 0 && randInt(0, 1, rng) === 0) {
        progress.charUnlock[m] = 1;
        unlocksRepaired++;
      }
    }
  }
  if (mode === 2) {
    progress.bestRating = save.bestRating;
    progress.worstRating = save.worstRating;
    if (progress.bestRating + progress.worstRating === 0) {
      progress.bestRating = 3000;
      progress.worstRating = 3000;
    }
  }
  for (var w = 1; w <= WEEKS; w++) {
    if (mode === 1) {
      progress.show[w] = save.show[w];
      progress.opponent[w] = save.opponent[w];
      progress.match[w] = save.match[w];
      progress.matchSize[w] = save.matchSize[w];
      progress.gimmick[w] = save.gimmick[w];
      progress.promo[w] = save.promo[w];
      progress.promoVariable[w] = save.promoVariable[w];
      progress.result[w] = save.result[w];
      if (w > progress.date && progress.result[w] !== 0) progress.resetRequest = mode;
    }
    if (mode === 2) {
      progress.show[w] = save.bookingShow[w];
      progress.territory[w] = save.territory[w];
      progress.attendance[w] = save.attendance[w];
      progress.rating[w] = save.rating[w];
      progress.profit[w] = save.profit[w];
      progress.opponent[w] = save.bookingOpponent[w];
      progress.promo[w] = save.bookingPromo[w];
      progress.promoVariable[w] = save.bookingPromoVariable[w];
      progress.result[w] = save.bookingResult[w];
      if (w > progress.date && progress.rating[w] > 0) progress.resetRequest = mode;
      var card = ctx.cards ? ctx.cards[w] : save.card[w];
      if (card && card.segments) {
        for (var s = 0; s < card.segments.length; s++) {
          var seg = card.segments[s];
          if (seg && seg.time !== 0) {
            if (seg.rating > progress.bestRating) progress.bestRating = seg.rating;
            if (seg.rating < progress.worstRating) progress.worstRating = seg.rating;
          }
        }
      }
    }
  }
  if (mode === 2 && ctx.atlas) {
    var a = ctx.atlas;
    for (var t = 1; t <= NO_TERRITORIES; t++) {
      if (save.atlasOwner[t] > 0) {
        a.owner[t] = save.atlasOwner[t];
        a.oldOwner[t] = save.atlasOldOwner[t];
        a.fans[t] = save.atlasFans[t];
        a.like[t] = save.atlasLike[t];
        a.dislike[t] = save.atlasDislike[t];
      }
    }
    a.launchFoc = save.atlasLaunch;
    progress.bestAttendance = save.bestAttendance;
    progress.worstAttendance = save.worstAttendance;
    progress.bestEverAttendance = save.bestEverAttendance;
  }
  if (mode === 2 && ctx.arena) {
    var ar = ctx.arena;
    ar.venue = save.arenaVenue; ar.barriers = save.arenaBarriers;
    ar.cage = save.arenaCage; ar.ringSize = save.ringSize;
    ar.ringShape = save.ringShape; ar.ringRopes = save.ringRopes;
    ar.ringCanvas = save.ringCanvas; ar.ringApron = save.ringApron;
    ar.ringPosts = save.ringPosts; ar.ringPads = save.ringPads;
    ar.ringMat = save.ringMat;
    ar.ringColourR = clone(save.ringColourR);
    ar.ringColourG = clone(save.ringColourG);
    ar.ringColourB = clone(save.ringColourB);
    progress.incident = save.incident;
    ar.fog = save.arenaFog;
    if (ctx.world) ctx.world.fog = save.arenaFog;
  }
  for (var h = 1; h <= 10; h++) {
    progress.hiChar[h] = save.hiChar[h];
    progress.hiName[h] = save.hiName[h];
    progress.hiFed[h] = save.hiFed[h];
    progress.hiWeeks[h] = save.hiWeeks[h];
    progress.hiWins[h] = save.hiWins[h];
    progress.hiTitles[h] = save.hiTitles[h];
    progress.hiWealth[h] = save.hiWealth[h];
    progress.hiStats[h] = save.hiStats[h];
    progress.hiFriends[h] = save.hiFriends[h];
  }
  if (ctx.world) {
    ctx.world.weather = save.weather;
    ctx.world.floodLevel = save.floodLevel;
    ctx.world.floodTarget = 0;
  }
  return ok({
    mode: mode, wrestler: wrestler, booker: booker,
    yearOverride: yearOverride, resetRequest: progress.resetRequest,
    unlocksRepaired: unlocksRepaired
  });
}

// ---- AAEHGICDEAE / CDLIDDFKFEL: roster snapshots. chars/feds are
// 1-indexed arrays (chars[1..350], feds[0..10]) of plain objects.
// snapshotRosters(save, chars, feds, backup, charsVersion) deep-copies
// into saved* (backup=0) or backup* (backup=1).
// restoreRosters(save, chars, feds, backup, opts) deep-copies back and
// runs the C# validation pass: roster members whose .fed doesn't match
// the fed they're listed under are removed (opts.removeFromRoster(fed,
// charId)); ids > 350 are removed and de-crowned first
// (opts.decrown(fed, title) for each title they hold). Returns
// { restored, removed, decrowned }.
function snapshotRosters(save, chars, feds, backup, charsVersion) {
  if (!save) return fail('no-save');
  if (backup > 0) {
    save.backupChars = clone(chars);
    save.backupFeds = clone(feds);
  } else {
    save.savedChars = clone(chars);
    save.savedFeds = clone(feds);
  }
  if (charsVersion !== undefined) save.charsVersion = charsVersion;
  return ok(backup > 0 ? 'backup' : 'saved');
}
function restoreRosters(save, chars, feds, backup, opts) {
  if (!save) return fail('no-save');
  opts = opts || {};
  var srcChars = backup > 0 ? save.backupChars : save.savedChars;
  var srcFeds = backup > 0 ? save.backupFeds : save.savedFeds;
  if (!srcChars && backup > 0) return fail('no-backup-data');
  var restored = 0, removed = 0, decrowned = 0;
  if (srcChars) {
    for (var i = 1; i <= NO_CHARS; i++) {
      if (i < srcChars.length && srcChars[i] != null) {
        chars[i] = clone(srcChars[i]);
        restored++;
      }
    }
  }
  if (srcFeds) {
    for (var j = 0; j <= NO_FEDS; j++) {
      if (j < srcFeds.length && srcFeds[j] != null) feds[j] = clone(srcFeds[j]);
    }
  }
  if (opts.onCharsVersion !== undefined && save.charsVersion !== undefined) {
    opts.onCharsVersion(save.charsVersion);
  }
  for (var n = 0; n <= NO_FEDS; n++) {
    var fed = feds[n];
    if (!fed || !fed.roster) continue;
    var rosterCopy = fed.roster.slice();
    for (var r = 1; r < rosterCopy.length; r++) {
      var id = rosterCopy[r];
      if (id <= NO_CHARS) {
        var c = chars[id];
        if (c && c.fed !== n) {
          if (opts.removeFromRoster) opts.removeFromRoster(fed, id);
          removed++;
        }
      } else {
        if (fed.champ) {
          for (var t = 0; t <= 5; t++) {
            if (fed.champ[t] && fed.champ[t][1] === id) {
              if (opts.decrown) opts.decrown(fed, t);
              decrowned++;
            }
          }
        }
        if (opts.removeFromRoster) opts.removeFromRoster(fed, id);
        removed++;
      }
    }
  }
  return ok({ restored: restored, removed: removed, decrowned: decrowned });
}

// ---- CGPDKPBPKMP: the platform toggle (optMaiDan) — on platforms 2-3,
// the flag flips off if set, else takes the saved value.
function applyMaiDanToggle(platform, flag, optMaiDan) {
  if (platform >= 2 && platform <= 3) {
    return flag > 0 ? 0 : optMaiDan;
  }
  return flag;
}

// ---- FCMMKIBFKHK: version migration chain. Each entry: { version,
// when: 'lt' (applies when from < version <= to) or 'exact',
// effect, apply } — apply(save, env) mutates plain data; env:
// { chars (1-indexed), feds, atlas, progress, settings, wrestlerId }.
// Steps that need data this port doesn't hold return { skipped: reason }.
function torsoExposed(costume) {
  // Costume.JOBBMFONMFA(2): flesh[2] in 1-6 or 19-21 -> exposed (2).
  if (!costume || !costume.flesh) return 0;
  var f = costume.flesh[2];
  if ((f >= 1 && f <= 6) || (f >= 19 && f <= 21)) return 2;
  if (f !== 0) return 1;
  return 0;
}
var MIGRATIONS = [
  { version: 1.02, when: 'exact', effect: 'restore moveFront[16] from saved chars',
    apply: function (save, env) {
      if (!save.savedChars) return { skipped: 'no-saved-chars' };
      for (var i = 1; i <= NO_CHARS; i++) {
        if (env.chars[i] && save.savedChars[i] && save.savedChars[i].moveFront) {
          env.chars[i].moveFront[16] = save.savedChars[i].moveFront[16];
        }
      }
      return { applied: true };
    } },
  { version: 1.04, when: 'lt', effect: 'weapons=2, shadows=1, signs=2, expressions=3',
    apply: function (save, env) {
      env.settings.weapons = 2; env.settings.shadows = 1;
      env.settings.signs = 2; env.settings.expressions = 3;
      return { applied: true };
    } },
  { version: 1.07, when: 'lt', effect: 'inherit trophies from the wrestler (Progress.LIBJPJALKCB)',
    apply: function (save, env) {
      return { skipped: 'needs-heritage-pass', hint: 'call WE_PROGRESS.inheritTrophies(progress, wrestlerChar, save.fedUnlock)' };
    } },
  { version: 1.09, when: 'lt', effect: "this week's promo 1115 -> 1015",
    apply: function (save, env) {
      if (env.progress && env.progress.promo[env.progress.date] === 1115) {
        env.progress.promo[env.progress.date] = 1015;
      }
      return { applied: true };
    } },
  { version: 1.12, when: 'lt', effect: 'char 5 height raised to 1.0 if shorter',
    apply: function (save, env) {
      if (env.chars[5] && env.chars[5].height < 1) env.chars[5].height = 1;
      return { applied: true };
    } },
  { version: 1.13, when: 'lt', effect: 'restore pyro from saved chars',
    apply: function (save, env) {
      if (!save.savedChars) return { skipped: 'no-saved-chars' };
      for (var i = 1; i <= NO_CHARS; i++) {
        if (env.chars[i] && save.savedChars[i]) env.chars[i].pyro = save.savedChars[i].pyro;
      }
      return { applied: true };
    } },
  { version: 1.25, when: 'lt', effect: 'atlas like/dislike presets (10/16/24/32/39)',
    apply: function (save, env) {
      if (!env.atlas) return { skipped: 'no-atlas' };
      env.atlas.like[10] = 31; env.atlas.like[16] = 31;
      env.atlas.dislike[24] = 31; env.atlas.like[32] = 32;
      env.atlas.dislike[32] = 7; env.atlas.dislike[39] = 32;
      return { applied: true };
    } },
  { version: 1.26, when: 'lt', effect: 'labels=1; restore home from saved chars',
    apply: function (save, env) {
      env.settings.labels = 1;
      if (!save.savedChars) return { applied: true, partial: 'home-restore-skipped-no-saved-chars' };
      for (var i = 1; i <= NO_CHARS; i++) {
        if (env.chars[i] && save.savedChars[i]) env.chars[i].home = save.savedChars[i].home;
      }
      return { applied: true };
    } },
  { version: 1.30, when: 'lt', effect: 'aging=1',
    apply: function (save, env) { env.settings.aging = 1; return { applied: true }; } },
  { version: 1.32, when: 'lt', effect: 'char 339 restored + signed to Hollywood if free, locked, and room',
    apply: function (save, env) {
      if (!save.savedChars || !save.savedChars[339]) return { skipped: 'no-saved-char-339' };
      var c339 = env.chars[339];
      var hollywood = env.feds ? env.feds[10] : null;
      if (c339 && c339.fed === 0 && hollywood && hollywood.size < FED_LIMIT &&
          env.progress && env.progress.charUnlock && env.progress.charUnlock[339] === 0) {
        env.chars[339] = clone(save.savedChars[339]);
        env.chars[339].fed = 10;
        return { applied: true, note: 'roster insert still owed by the caller' };
      }
      return { applied: true, note: 'conditions not met' };
    } },
  { version: 1.38, when: 'lt', effect: 'all spirits reset to 50',
    apply: function (save, env) {
      for (var i = 1; i <= NO_CHARS; i++) if (env.chars[i]) env.chars[i].spirit = 50;
      return { applied: true };
    } },
  { version: 1.41, when: 'lt', effect: 'all promos cleared; weapons=3',
    apply: function (save, env) {
      for (var i = 1; i <= NO_CHARS; i++) if (env.chars[i]) env.chars[i].promo = 0;
      env.settings.weapons = 3;
      return { applied: true };
    } },
  { version: 1.42, when: 'lt', effect: "char 58 promo=1745, variable=wrestler's moveFront[0] (wrestler mode)",
    apply: function (save, env) {
      if (!env.wrestlerId) return { applied: true, note: 'no wrestler' };
      var w = env.chars[env.wrestlerId];
      if (env.chars[58] && w && w.moveFront) {
        env.chars[58].promo = 1745;
        env.chars[58].promoVariable = w.moveFront[0];
      }
      return { applied: true };
    } },
  { version: 1.61, when: 'lt', effect: 'clear texture[23] on exposed-torso costumes (saved + backup)',
    apply: function (save, env) {
      function clearSet(set) {
        if (!set) return;
        for (var n = 1; n <= NO_CHARS; n++) {
          var c = set[n];
          if (!c || !c.costume) continue;
          for (var k = 1; k <= 3; k++) {
            var co = c.costume[k];
            if (co && torsoExposed(co) >= 2 && co.texture && co.texture[23] > 0) co.texture[23] = 0;
          }
        }
      }
      clearSet(env.chars);
      clearSet(save.backupChars);
      return { applied: true };
    } },
  { version: 1.65, when: 'lt', effect: 'char 11 boots tint (0.85,0.1,0.1); wrestler mode: this week gimmick=75 match=8',
    apply: function (save, env) {
      var c11 = env.chars[11];
      if (c11 && c11.costume) {
        for (var k = 1; k <= 3; k++) {
          var co = c11.costume[k];
          if (co && co.shape && co.shape[31] === 8) {
            co.r[31] = 0.85; co.g[31] = 0.1; co.b[31] = 0.1;
          }
        }
      }
      if (env.wrestlerId && env.progress) {
        env.progress.gimmick[env.progress.date] = 75;
        env.progress.match[env.progress.date] = 8;
      }
      return { applied: true };
    } },
  { version: 1.67, when: 'lt', effect: 'violence 4 -> 5 when the platform flag is set',
    apply: function (save, env) {
      if (env.platformFlag > 0 && env.settings.violence === 4) env.settings.violence = 5;
      return { applied: true };
    } },
  { version: 1.70, when: 'lt', effect: 'normalize all costumes (Costume.FDNLLCIIDME); flag LFIGGMFBHFB=1',
    apply: function (save, env) {
      return { skipped: 'needs-costume-normalize', hint: 'call WE_COSTUME.normalize on every costume, then set settings.costumesNormalized=1' };
    } },
  { version: 1.71, when: 'lt', effect: 'restore tauntHandshake from saved chars',
    apply: function (save, env) {
      if (!save.savedChars) return { skipped: 'no-saved-chars' };
      for (var i = 1; i <= NO_CHARS; i++) {
        if (env.chars[i] && save.savedChars[i]) env.chars[i].tauntHandshake = save.savedChars[i].tauntHandshake;
      }
      return { applied: true };
    } },
  { version: 1.73, when: 'lt', effect: 'restore costumeChange from saved chars',
    apply: function (save, env) {
      if (!save.savedChars) return { skipped: 'no-saved-chars' };
      for (var i = 1; i <= NO_CHARS; i++) {
        if (env.chars[i] && save.savedChars[i]) env.chars[i].costumeChange = save.savedChars[i].costumeChange;
      }
      return { applied: true };
    } },
  { version: 1.75, when: 'lt', effect: 'outline=1 (also at 1.76 on platforms >= 3)',
    apply: function (save, env) { env.settings.outline = 1; return { applied: true }; } },
  { version: 1.76, when: 'lt', effect: 'map=1',
    apply: function (save, env) { env.settings.map = 1; return { applied: true }; } }
];
function migrationsToApply(fromVersion, toVersion) {
  var list = [];
  if (!(fromVersion >= 1 && fromVersion < toVersion)) return list;
  for (var i = 0; i < MIGRATIONS.length; i++) {
    var m = MIGRATIONS[i];
    if (m.when === 'exact') {
      if (toVersion === m.version) list.push(m);
    } else if (fromVersion < m.version && toVersion >= m.version) {
      list.push(m);
    }
  }
  return list;
}
// ---- FCMMKIBFKHK: run the migration chain. Sets save.optVersion to
// toVersion at the end (the C# does this unconditionally). Returns
// { applied: [...versions], skipped: [{version, reason}], news: [1798,
// 1799] when a wrestler career is being upgraded }.
function applyMigrations(save, env, toVersion) {
  if (!save || !env) return fail('no-save-or-env');
  env.settings = env.settings || {};
  var from = save.optVersion || 0;
  var list = migrationsToApply(from, toVersion);
  var applied = [], skipped = [];
  var news = [];
  if (from >= 1 && from < toVersion && env.wrestlerId > 0) news = [1798, 1799];
  for (var i = 0; i < list.length; i++) {
    var r = list[i].apply(save, env);
    if (r && r.applied) applied.push(list[i].version);
    else skipped.push({ version: list[i].version, reason: (r && r.skipped) || 'unknown' });
  }
  save.optVersion = toVersion;
  return ok({ applied: applied, skipped: skipped, news: news });
}

var api = {
  enabled: true,
  NO_CHARS: NO_CHARS, NO_FEDS: NO_FEDS, WEEKS: WEEKS,
  NO_TERRITORIES: NO_TERRITORIES, FED_LIMIT: FED_LIMIT,
  OPTIONS_MAP: OPTIONS_MAP, MIGRATIONS: MIGRATIONS,
  createSaveData: createSaveData,
  saveOptions: saveOptions, loadOptions: loadOptions,
  saveProgress: saveProgress, loadProgress: loadProgress,
  snapshotRosters: snapshotRosters, restoreRosters: restoreRosters,
  applyMaiDanToggle: applyMaiDanToggle,
  torsoExposed: torsoExposed,
  migrationsToApply: migrationsToApply, applyMigrations: applyMigrations
};
root.WE_SAVEDATA = api;
if (typeof module !== 'undefined' && module.exports) module.exports = api;
})(typeof window !== 'undefined' ? window : (typeof global !== 'undefined' ? global : this));
