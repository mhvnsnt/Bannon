// BANNON · Wrestling Empire port — Atlas (territory map)
// Port of the portable logic in Atlas.cs (1,418 lines) +
// MBLIOKEDHHB.APGCICKNCFO (the 143-entry move-id pool used by the
// like/dislike randomizer) (Wrestling Empire decompile, ilspycmd 8.2;
// source: mhvnsnt/game-reverse-engineering teardown/wrestling-empire/
// decompiled/Assembly-CSharp/, commit a27f6f1e30).
//
// Atlas is the world map: 46 territories with owners, fans, and a
// like/dislike topic each. The adjacency table (JNALJGECOMJ) is ported
// verbatim — 203 directed pairs, extracted mechanically from the C#.
// NOTE: the C# table is genuinely asymmetric in 5 pairs (e.g. 3->6 is 1
// "land" but 6->3 is 2 "sea"); the port keeps that quirk, it is not a
// transcription error. Adjacency values: 0 none, 1 adjacent, 2 sea route
// (the C# never names the distinction; "sea" is inferred from the pairs
// involved — e.g. island hops — and flagged as inferred).
//
// NOT PORTED: the map UI (scroll/zoom/glow/vehicle/travel animation),
// GNMALFKDLHN / IALIIHFMOAP (point-in-territory hit tests against Unity
// RectTransforms), BBICLKGGIGB / CIHJBPIMGFF / FBIKCFADNII (map render
// updates). Move names for topics > 200 live in MBLIOKEDHHB.DDIJBPJLEBF
// and are supplied by the caller as a lookup (default "Move #N").
//
// Brick pattern: append-only module, kill switch (WE_ATLAS.enabled),
// never-throws {ok, reason} contract on mutating ops. Pure logic.
(function (root) {
'use strict';
if (root.WE_ATLAS) return; // idempotent — never double-install

var NO_TERRITORIES = 46;
var NO_LIKES = 32;
var NO_CHARS = 350;
var SCHOOL_FED = 9;

// ---- OIAFOMBJKEO: territory names (0 = "Parts Unknown"; the 1.25
// migration also writes like/dislike presets — see we-savedata.js).
// "Scandanavia" is the C# spelling, kept verbatim.
var TERRITORY_NAMES = ['Parts Unknown',
  'Alaska', 'Canada', 'Nunavut', 'Greenland', 'Iceland', 'Quebec',
  'North East USA', 'South East USA', 'South West USA', 'North West USA',
  'Caribbean', 'Mexico', 'Colombia', 'Brazil', 'Argentina',
  'United Kingdom', 'West Europe', 'East Europe', 'Scandanavia', 'Svalbard',
  'West Russia', 'Russia', 'Siberia', 'Japan', 'Korea', 'China', 'Mongolia',
  'Kazakhstan', 'Afghanistan', 'Iran', 'Turkey', 'Arabia', 'Egypt',
  'Nigeria', 'Congo', 'Ethiopia', 'South Africa', 'Madagascar', 'India',
  'Thailand', 'Philippines', 'Indonesia', 'Papua New Guinea', 'Australia',
  'New Zealand', 'Antarctica'
];

// ---- MBLIOKEDHHB.APGCICKNCFO: move ids a territory can like/dislike.
var MOVE_ID_POOL = [
  208, 210, 211, 212, 213, 214, 215, 216, 217, 218,
  219, 220, 221, 222, 223, 224, 225, 226, 227, 228,
  229, 230, 231, 232, 233, 235, 236, 237, 238, 239,
  240, 241, 242, 243, 244, 245, 246, 247, 248, 249,
  250, 251, 252, 253, 254, 255, 256, 257, 259, 260,
  261, 262, 263, 264, 265, 267, 268, 269, 270, 271,
  272, 273, 274, 275, 276, 277, 278, 279, 280, 281,
  282, 283, 284, 285, 286, 287, 288, 289, 290, 291,
  292, 293, 294, 295, 296, 297, 298, 299, 361, 362,
  428, 429, 430, 466, 602, 603, 604, 605, 606, 607,
  608, 610, 611, 612, 613, 614, 615, 616, 617, 618,
  619, 620, 621, 622, 623, 624, 625, 626, 631, 632,
  633, 637, 639, 642, 643, 646, 647, 648, 649, 650,
  651, 652, 653, 654, 655, 669, 670, 671, 690, 691,
  692, 693, 695
];

// ---- JNALJGECOMJ: directed adjacency, 'from:to' -> 1 (adjacent) / 2 (sea).
// Extracted mechanically from Atlas.cs lines 240-604 (203 pairs).
var ADJACENCY = {
  '1:2': 1,
  '2:1': 1,
  '2:3': 1,
  '2:6': 1,
  '2:7': 1,
  '2:10': 1,
  '3:2': 1,
  '3:4': 2,
  '3:6': 1,
  '4:3': 2,
  '4:5': 2,
  '4:6': 2,
  '4:20': 2,
  '5:4': 2,
  '5:16': 2,
  '5:19': 2,
  '5:20': 2,
  '6:2': 1,
  '6:3': 2,
  '6:4': 2,
  '6:7': 1,
  '7:2': 1,
  '7:6': 1,
  '7:8': 1,
  '7:9': 1,
  '7:10': 1,
  '8:7': 1,
  '8:9': 1,
  '8:10': 1,
  '8:11': 2,
  '8:12': 1,
  '9:7': 1,
  '9:8': 1,
  '9:10': 1,
  '9:12': 1,
  '10:2': 1,
  '10:7': 1,
  '10:8': 1,
  '10:9': 1,
  '11:8': 2,
  '11:12': 2,
  '11:13': 2,
  '12:8': 1,
  '12:9': 1,
  '12:11': 2,
  '12:13': 1,
  '13:11': 2,
  '13:12': 1,
  '13:14': 1,
  '13:15': 1,
  '14:13': 1,
  '14:15': 1,
  '14:34': 2,
  '15:13': 1,
  '15:14': 1,
  '15:46': 2,
  '16:5': 2,
  '16:17': 2,
  '16:19': 2,
  '16:20': 2,
  '17:16': 2,
  '17:18': 1,
  '17:19': 2,
  '17:33': 2,
  '17:34': 2,
  '18:17': 2,
  '18:19': 2,
  '18:21': 1,
  '18:30': 2,
  '18:31': 2,
  '18:33': 2,
  '19:5': 2,
  '19:16': 2,
  '19:17': 2,
  '19:18': 2,
  '19:20': 2,
  '19:21': 1,
  '20:4': 2,
  '20:5': 2,
  '20:16': 2,
  '20:19': 2,
  '21:18': 1,
  '21:19': 1,
  '21:22': 1,
  '21:28': 1,
  '21:30': 1,
  '21:31': 2,
  '22:21': 1,
  '22:23': 1,
  '22:26': 1,
  '22:27': 1,
  '22:28': 1,
  '23:22': 1,
  '23:24': 2,
  '23:25': 1,
  '23:26': 1,
  '24:23': 2,
  '24:25': 2,
  '24:26': 2,
  '24:41': 2,
  '25:23': 1,
  '25:24': 2,
  '25:26': 1,
  '25:41': 2,
  '26:22': 1,
  '26:23': 1,
  '26:24': 2,
  '26:25': 1,
  '26:27': 1,
  '26:28': 1,
  '26:29': 1,
  '26:39': 1,
  '26:40': 1,
  '26:41': 2,
  '27:22': 1,
  '27:26': 1,
  '27:28': 1,
  '28:21': 1,
  '28:22': 1,
  '28:26': 1,
  '28:27': 1,
  '28:29': 1,
  '28:30': 2,
  '29:21': 2,
  '29:26': 1,
  '29:28': 1,
  '29:30': 1,
  '29:39': 1,
  '30:18': 2,
  '30:21': 1,
  '30:28': 2,
  '30:29': 1,
  '30:31': 1,
  '30:32': 2,
  '30:39': 1,
  '31:18': 2,
  '31:21': 2,
  '31:30': 1,
  '31:32': 1,
  '31:33': 1,
  '32:30': 2,
  '32:31': 1,
  '32:33': 1,
  '32:36': 2,
  '32:39': 2,
  '33:17': 2,
  '33:18': 2,
  '33:31': 1,
  '33:32': 1,
  '33:34': 1,
  '33:35': 1,
  '33:36': 1,
  '34:14': 2,
  '34:17': 2,
  '34:33': 1,
  '34:35': 1,
  '35:33': 1,
  '35:34': 1,
  '35:36': 1,
  '35:37': 1,
  '36:32': 2,
  '36:33': 1,
  '36:35': 1,
  '36:37': 1,
  '36:38': 2,
  '37:35': 1,
  '37:36': 1,
  '37:38': 2,
  '37:46': 2,
  '38:36': 2,
  '38:37': 2,
  '38:46': 2,
  '39:26': 1,
  '39:29': 1,
  '39:30': 1,
  '39:32': 2,
  '39:40': 1,
  '39:42': 2,
  '40:26': 1,
  '40:39': 1,
  '40:41': 2,
  '40:42': 2,
  '41:24': 2,
  '41:25': 2,
  '41:26': 2,
  '41:40': 2,
  '41:42': 2,
  '41:43': 2,
  '42:39': 2,
  '42:40': 2,
  '42:41': 2,
  '42:43': 2,
  '42:44': 2,
  '43:41': 2,
  '43:42': 2,
  '43:44': 2,
  '44:42': 2,
  '44:43': 2,
  '44:45': 2,
  '45:44': 2,
  '46:15': 2,
  '46:37': 2,
  '46:38': 2,
};

// ---- DBFEEPCMHEM: like/dislike topic names 1-32. Topics 6/19/31 flip on
// the direction flag (like vs dislike wording).
var TOPICS = {
  1: 'gore', 2: 'weapons', 3: 'furniture', 4: 'explosions', 5: 'fire',
  7: 'women', 8: 'promos', 9: 'near falls', 10: 'finishers',
  11: 'intruders', 12: 'barbed wire', 13: 'cages', 14: 'reversals',
  15: 'botches', 16: 'injuries', 17: 'time limits', 18: 'giants',
  20: 'body builders', 21: 'referees', 22: 'managers', 23: 'high spots',
  24: 'strikes', 25: 'holds', 26: 'Faces', 27: 'Heels', 28: 'feuds',
  29: 'count outs', 30: 'busy matches', 32: 'ticket prices'
};

function randInt(min, max, rng) {
  var r = rng || Math.random;
  return Math.floor(r() * (max - min + 1)) + min;
}
function ok(v) { return { ok: true, value: v }; }
function fail(reason) { return { ok: false, reason: reason }; }
function arr47(fill) {
  var a = new Array(47);
  for (var i = 0; i < 47; i++) a[i] = fill;
  return a;
}

function territoryName(id) {
  if (id === 0) return 'Parts Unknown';
  return TERRITORY_NAMES[id] || ('Territory ' + id);
}

// ---- JNALJGECOMJ: 0 not adjacent, 1 adjacent, 2 sea route.
function adjacency(a, b) {
  var v = ADJACENCY[a + ':' + b];
  return v === undefined ? 0 : v;
}

// ---- DBFEEPCMHEM: topic display name. Negative = a character id
// (charName lookup); >200 = a move id (moveName lookup, default
// "Move #N"); dir >= 0 is the "like" wording for topics 6/19/31.
function topicName(topic, dir, lookups) {
  lookups = lookups || {};
  if (topic < 0) {
    return lookups.charName ? lookups.charName(-topic) : 'Char' + (-topic);
  }
  if (topic > 200) {
    return lookups.moveName ? lookups.moveName(topic) : 'Move #' + topic;
  }
  if (topic === 6) return dir >= 0 ? 'hot tags' : 'tag teams';
  if (topic === 19) return dir >= 0 ? 'high flyers' : 'vanilla midgets';
  if (topic === 31) return dir >= 0 ? 'hot crowds' : 'noisy crowds';
  if (TOPICS[topic] !== undefined) return TOPICS[topic];
  return 'Topic ' + topic;
}

// ---- Atlas state: owner/oldOwner/fans/like/dislike per territory
// (1-indexed; index 0 unused), focus + launch focus.
function createAtlas(overrides) {
  var a = {
    foc: 16, oldFoc: 0, startFoc: 0, launchFoc: 0, moveFoc: 0,
    owner: arr47(0), oldOwner: arr47(0), fans: arr47(0),
    like: arr47(0), dislike: arr47(0)
  };
  if (overrides) for (var k in overrides) if (Object.prototype.hasOwnProperty.call(overrides, k)) a[k] = overrides[k];
  return a;
}

// ---- HPNJJOKEKNO: randomize one territory's like/dislike. Roll -1..33:
// <0 becomes a random character (-id), >32 becomes a random move id from
// the pool; if like == dislike, dislike is cleared.
function randomizeLikes(a, territory, rng) {
  if (!a || territory < 1 || territory > NO_TERRITORIES) return fail('bad-territory');
  function rollTopic() {
    var v = randInt(-1, NO_LIKES + 1, rng);
    if (v < 0) v = -randInt(1, NO_CHARS, rng);
    if (v > NO_LIKES) v = MOVE_ID_POOL[randInt(0, MOVE_ID_POOL.length - 1, rng)];
    return v;
  }
  a.like[territory] = rollTopic();
  a.dislike[territory] = rollTopic();
  if (a.like[territory] === a.dislike[territory]) a.dislike[territory] = 0;
  return ok(territory);
}

// ---- PIMGMPBCODM: reset the map. resetHomes==0 marks each fed's home
// territory as that fed's (feds 1..8); every other territory gets a
// random owner 1..8; fans = attendance(owner) then halved-to-full random.
// keepLikes==0 applies the fixed like/dislike presets below (overriding
// the random rolls for those territories). ctx: { fedHomes (fed->home),
// attendance(fed) — World.KJJJAHKNCOH, rng, pick2(a, b) — CFPJBJFFJFH,
// pick3(a, b, c) — AOCKLDOMEKJ }.
function resetMap(a, resetHomes, keepLikes, ctx) {
  if (!a) return fail('no-atlas');
  ctx = ctx || {};
  var rng = ctx.rng;
  var pick2 = ctx.pick2 || function (x, y) { return randInt(0, 1, rng) === 0 ? x : y; };
  var pick3 = ctx.pick3 || function (x, y, z) {
    var r = randInt(0, 2, rng); return r === 0 ? x : (r === 1 ? y : z);
  };
  if (resetHomes === 0 && ctx.fedHomes) {
    for (var f = 1; f < SCHOOL_FED; f++) {
      if (ctx.fedHomes[f]) a.owner[ctx.fedHomes[f]] = -f;
    }
  }
  for (var j = 1; j <= NO_TERRITORIES; j++) {
    if (a.owner[j] < 0) a.owner[j] = -a.owner[j];
    else a.owner[j] = randInt(1, 8, rng);
    a.oldOwner[j] = a.owner[j];
    randomizeLikes(a, j, rng);
    var fans = ctx.attendance ? ctx.attendance(a.owner[j]) : 0;
    a.fans[j] = randInt(Math.floor(fans / 2), fans, rng);
  }
  if (keepLikes === 0) {
    a.like[2] = 25; a.dislike[2] = 15;
    a.like[7] = pick2(18, 20); a.dislike[7] = 19;
    a.like[8] = 17; a.dislike[8] = 22;
    a.like[9] = 13; a.dislike[9] = 11;
    a.like[10] = pick2(2, 31); a.dislike[10] = 29;
    a.like[16] = pick2(14, 31); a.dislike[16] = 4;
    a.like[12] = 19; a.dislike[12] = 2;
    a.like[24] = pick2(9, 10); a.dislike[24] = pick3(8, 11, 31);
    a.like[25] = 26; a.dislike[25] = 1;
    a.like[26] = 5; a.dislike[26] = 8;
    a.like[29] = 1; a.dislike[29] = 7;
    a.like[30] = 4; a.dislike[30] = 7;
    a.like[32] = 32; a.dislike[32] = 7;
    a.like[39] = 18; a.dislike[39] = 32;
  }
  return ok(NO_TERRITORIES);
}

// ---- IEAIDIKOFGA: random territory owned by `fed` (0 = any owner),
// optionally adjacent to `near` (and never equal to it). Up to 100 tries;
// returns the last roll even if it failed the test (faithful to the C#).
function randomTerritory(a, fed, near, rng) {
  var num = randInt(1, NO_TERRITORIES, rng);
  var accepted = 0, tries = 0;
  do {
    num = randInt(1, NO_TERRITORIES, rng);
    accepted = 1;
    tries++;
    if (fed > 0 && a.owner[num] !== fed) accepted = 0;
    if (near > 0) {
      if (adjacency(num, near) === 0) accepted = 0;
      if (num === near) accepted = 0;
    }
  } while (tries < 100 && accepted === 0);
  return num;
}

// ---- BHBLNLBAHFM: territories owned by a fed (asPercent -> % of 46).
function territoryCount(a, fed, asPercent) {
  var num = 0;
  for (var i = 1; i <= NO_TERRITORIES; i++) {
    if (a.owner[i] === fed) num++;
  }
  if (asPercent > 0) num = Math.round(num / NO_TERRITORIES * 100);
  return num;
}

// ---- NMCMEPPCPBA: biggest fan base in a fed's territories (0 = all feds).
function bestFans(a, fed) {
  var num = 0;
  for (var i = 1; i <= NO_TERRITORIES; i++) {
    if ((a.owner[i] === fed || fed === 0) && a.fans[i] > num) num = a.fans[i];
  }
  return num;
}

var api = {
  enabled: true,
  NO_TERRITORIES: NO_TERRITORIES, NO_LIKES: NO_LIKES,
  TERRITORY_NAMES: TERRITORY_NAMES, MOVE_ID_POOL: MOVE_ID_POOL,
  ADJACENCY: ADJACENCY,
  territoryName: territoryName, adjacency: adjacency, topicName: topicName,
  createAtlas: createAtlas, randomizeLikes: randomizeLikes,
  resetMap: resetMap, randomTerritory: randomTerritory,
  territoryCount: territoryCount, bestFans: bestFans
};
root.WE_ATLAS = api;
if (typeof module !== 'undefined' && module.exports) module.exports = api;
})(typeof window !== 'undefined' ? window : (typeof global !== 'undefined' ? global : this));
