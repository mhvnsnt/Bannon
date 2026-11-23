// BANNON · Wrestling Empire port — World (locations / arena / ring / crowd)
// Port of the portable logic in World.cs (5,673 lines) + Character.cs
// EMGGNLCKOHF (drawing power, used by the attendance formula) +
// NAEEIFNFBBO.FHPCDHIGILG / PDOBPEFCMCK / GPMMBFPCFFL (distance + trig
// projections) (Wrestling Empire decompile, ilspycmd 8.2; source:
// mhvnsnt/game-reverse-engineering teardown/wrestling-empire/decompiled/
// Assembly-CSharp/, commit a27f6f1e30).
//
// World.cs is mostly Unity scene construction (arena/ring/crowd meshes,
// lighting rigs, terrain height KJOEBADBOME, spawn logic). What ports is
// the data + pure math: the 55-location table, arena generation rules,
// ring geometry (corners + ropes for 4/6-sided rings), crowd-size and
// attendance formulas, weather, and the coordinate zone tests. Everything
// that touches GameObject/Transform/Animator is NOT ported and is listed
// in docs/port/WE-PORT.md.
//
// Coordinates: WE world units, x/z ground plane, y up. Distances use the
// C# Chebyshev metric (max(|dx|, |dz|)) — NOT Euclidean — wherever the
// original calls FHPCDHIGILG.
//
// Brick pattern: append-only module, kill switch (WE_WORLD.enabled),
// never-throws {ok, reason} contract on mutating ops. Pure logic.
(function (root) {
'use strict';
if (root.WE_WORLD) return; // idempotent — never double-install

var NO_LOCATIONS = 55;
var NO_RINGS = 16;
var SCHOOL_FED = 9;
var RING_SIZE_DEFAULT = 0.9;
var RING_GROUND = 10.5, RING_MIDDLE = 16.85, RING_TOP = 20.85;
var NO_ROPES = 4;
var ARENA_SHAPE_DEFAULT = 3;
var LIGHTS_MIN = -4, LIGHTS_MAX = 9;
var CEILING_DEFAULT = 30;
var MAP_VERSION = 2;

function randInt(min, max, rng) {
  var r = rng || Math.random;
  return Math.floor(r() * (max - min + 1)) + min;
}
function randRange(min, max, rng) {
  var r = rng || Math.random;
  return min + r() * (max - min);
}
function ok(v) { return { ok: true, value: v }; }
function fail(reason) { return { ok: false, reason: reason }; }

// ---- FHPCDHIGILG: Chebyshev distance max(|dx|, |dz|).
function chebyshevDist(x1, z1, x2, z2) {
  return Math.max(Math.abs(x1 - x2), Math.abs(z1 - z2));
}
// ---- PDOBPEFCMCK / GPMMBFPCFFL: angle+distance projections.
function projX(angleDeg, dist) {
  return Math.cos((angleDeg - 90) * Math.PI / 180) * dist;
}
function projZ(angleDeg, dist) {
  return Math.sin((angleDeg + 90) * Math.PI / 180) * dist;
}

// ---- CIHOMEHEECL: location name. Locations 28-38 and 41-48 have no name
// in the C# and fall back to "Location N". Prefix: arenas (<=1) collapse
// to "Arena" when the prefix is "the" or in wrestler career mode;
// Backstage becomes "Backstage Area" with prefix "the"; any other
// non-empty prefix is prepended + the name lowercased.
var LOCATION_NAMES = {
  '-2': 'Epic Arena', '-1': 'Indoor Arena', 0: 'Outdoor Arena',
  1: 'Classic Arena', 2: 'Backstage', 3: 'Office', 4: 'Studio', 5: 'Gym',
  6: 'Toilet', 7: 'Barber Shop', 8: 'Bar', 9: 'Subway', 10: 'Street',
  11: 'Train', 12: 'Hospital', 13: 'Hotel', 14: 'Cemetery', 15: 'Plane',
  16: 'Airport', 17: 'Cinema', 18: 'Beach Resort', 19: 'Swimming Pool',
  20: 'Court', 21: 'Press Conference', 22: 'Junction', 23: 'Forest',
  24: 'Suburbs', 25: 'House', 26: 'Basketball Court', 27: 'TV Studio',
  39: 'Bus', 40: 'Arcade', 49: 'Trailer Park', 50: 'Grocery Store',
  51: 'Clothes Store', 52: 'Sports Store', 53: 'Hardware Store',
  54: 'Technology Store', 55: 'Trailer'
};
function locationName(id, prefix, wrestlerMode) {
  var text = LOCATION_NAMES[id] !== undefined ? LOCATION_NAMES[id] : 'Location ' + id;
  if (id <= 1 && (prefix === 'the' || wrestlerMode)) text = 'Arena';
  if (id === 2) text = prefix === 'the' ? 'Backstage Area' : 'Backstage';
  if (prefix) text = prefix + ' ' + text.toLowerCase();
  return text;
}

// ---- COMEDPJDBKM: does this location exist on the map? (mapVersion 2 is
// current; <2 drops most locations >= 17; Street (10) is dropped on v2;
// 17/19/23/26 never exist; 28+ only 49 and 55 exist.)
function locationExists(id, mapVersion) {
  var mv = mapVersion === undefined ? MAP_VERSION : mapVersion;
  var result = 1;
  if (mv < 2 && id >= 17 && id !== 20 && id !== 21 && id !== 27) result = 0;
  if (mv >= 2 && id === 10) result = 0;
  if (id === 17 || id === 19 || id === 23 || id === 26) result = 0;
  if (id >= 28 && id !== 49 && id !== 55) result = 0;
  if (id > NO_LOCATIONS) result = 0;
  return result;
}
// ---- FMPMHDDNGNK: random existing location, excluding `exclude`.
function randomLocation(exclude, mapVersion, rng) {
  var num = 0;
  do {
    num = randInt(1, NO_LOCATIONS, rng);
  } while (locationExists(num, mapVersion) === 0 || num === exclude);
  return num;
}
// ---- KCGALJGMGLO: travel/stay cost of a location (0 = free).
function locationCost(id) {
  if (id === 11) return 10;
  if (id === 13 || id === 15) return 100;
  if (id === 25) return 50;
  if (id === 55) return 25;
  return 0;
}
// ---- EAEBFCBBMCN: location climate band — 1 outdoor-open, 2 outdoor,
// -1 indoor, 0 default. (Location ids above 55 are legacy map ids.)
function locationZone(id) {
  if (id === 0 || id === 14 || id === 18 || id === 26 || id === 63) return 1;
  if (id === 16 || id === 23 || id === 58 || id === 59 || id === 64 || id === 65) return 2;
  if (id === 10 || id === 22 || id === 24 || id === 28 || id === 46 ||
      id === 48 || id === 49 || id === 61) return 2;
  if (id === 3 || id === 7 || id === 13 || id === 20 || id === 25 ||
      (id >= 50 && id <= 55) || id === 60) return -1;
  return 0;
}
// ---- HGDGBEPEKEB: is this location a small interior (shop/room)?
function locationIsInterior(id) {
  if (id === 4 || id === 5 || id === 7 || id === 8 || id === 12 ||
      id === 17 || id === 21) return 1;
  if (id >= 50 && id <= 59) return 1;
  return 0;
}

// ---- AAHLEKMEGKL: light-setting name. 0 is "None" (or "Normal" in
// scene 14 — pass scene14=true for that branch).
function lightName(setting, scene14) {
  var result = scene14 ? 'Normal' : 'None';
  var names = { '-4': 'Blackout', '-3': 'Dark', '-2': 'Twilight', '-1': 'Dusk',
    1: 'Smooth Disco', 2: 'Fast Disco', 3: 'Smooth Murkiness',
    4: 'Fast Murkiness', 5: 'Reds', 6: 'Greens', 7: 'Blues',
    8: 'Yellows', 9: 'Pinks' };
  if (names[setting] !== undefined) result = names[setting];
  return result;
}

// ---- HBCDFHLINJE: roll the weather (wrestler mode only). 0 clear,
// 1 rain (1-in-8), 2 snow (December/January override).
function rollWeather(mode, month, rng) {
  if (mode !== 1) return null; // only wrestler career re-rolls weather
  var weather = 0;
  if (randInt(0, 7, rng) === 0) weather = 1;
  if (month === 12 || month === 1) weather = 2;
  return weather;
}

// ---- HKBDMAKPOML: crowd-size factor (0-1) from attendance. First 1,000
// heads give up to 0.25; the next 11,000 give up to 0.75.
function crowdSize(attendance) {
  var a = Math.min(attendance / 1000 * 0.25, 0.25);
  var b = Math.min(attendance / 11000 * 0.75, 0.75);
  return a + b;
}

// ---- EMGGNLCKOHF (Character.cs): drawing power — base Popularity,
// with wrestler-mode match-context modifiers. matchCtx:
// { favA, favB } = the two spotlight parameters (FFCEGMEAIBP.NHMKFGOLHJA /
// FEAOFHKANPP; values 7/18/19/20/26/27 are match/gimmick slots, -id is
// "crowd favourite"), homeTerritory (KGPAKLDDOFA). Outside a match this
// is just stat[1].
function drawingPower(c, matchCtx) {
  var num = c.stat ? c.stat[1] : 0;
  if (!matchCtx) return num;
  var a = matchCtx.favA, b = matchCtx.favB;
  var big = (c.height + (c.bodyMass || 0) / 1000 >= 1.05) || c.height >= 1.05;
  if (a === 18 && big) num *= 1.1;
  if (b === 18 && big) num = (num + 50) / 2;
  if (a === 19 && c.height < 1) num *= 1.1;
  if (a === 19 && c.stat[4] > num) num = c.stat[4];
  if (b === 19 && c.height < 1) num = (num + 50) / 2;
  if (a === 20 && (c.muscleMass || 0) > num) num = c.muscleMass;
  if (a === 20 && c.stat[2] > num) num = c.stat[2];
  if (b === 20 && c.stat[2] > 75) num -= c.stat[2] - 75;
  if (b === 20 && (c.muscleMass || 0) === 0) num = (num + 50) / 2;
  if (a === -c.id) num *= 1.1;
  if (b === -c.id) num = (num + 50) / 2;
  if (a === 7 && c.gender === 1) num *= 1.1;
  if ((a === 7 && c.gender === 0) || (b === 7 && c.gender === 1)) num = (num + 50) / 2;
  if (a === 26 && c.heel === 0) num *= 1.1;
  if (b === 26 && c.heel === 0) num = (num + 50) / 2;
  if (a === 27 && c.heel === 1) num *= 1.1;
  if (b === 27 && c.heel === 1) num = (num + 50) / 2;
  if (c.home > 0 && (c.home < 7 || c.home > 10) && matchCtx.homeTerritory === c.home) num *= 1.1;
  return num;
}

// ---- KJJJAHKNCOH: attendance for a fed's show. Base = (rating-30) x
// (0.75 x (rating-30)), or the world champ's drawing power - 30 when the
// champ is present, healthy and in the fed; no fed = random 40-70 squared.
// Multiplied by (a+b)/50 except in booker mode for your own fed, then by
// a random 0.8-1.1. Zero for gimmick 4 (wrestler mode), no show, or a
// school TV show. ctx: { mode, fedRating, champ (char or null),
// champDraw (precomputed drawing power), show, gimmick, isOwnFed, rng }.
function attendance(fed, week, ctx) {
  ctx = ctx || {};
  var rng = ctx.rng;
  var a = randInt(40, 70, rng);
  var b = randInt(40, 70, rng);
  if (fed > 0) {
    a = (ctx.fedRating || 0) - 30;
    b = a * 0.75;
    var champ = ctx.champ;
    if (champ && champ.fed === fed && champ.absent === 0 && champ.injury === 0) {
      b = (ctx.champDraw !== undefined ? ctx.champDraw : drawingPower(champ)) - 30;
    }
  }
  var num = a * b;
  if (ctx.mode !== 2 || !ctx.isOwnFed || !week) num *= (a + b) / 50;
  num *= randRange(0.8, 1.1, rng);
  if (week > 0) {
    if (ctx.mode === 1 && ctx.gimmick === 4) num = 0;
    if ((ctx.show || 0) <= 0) num = 0;
    if (fed === SCHOOL_FED && ctx.show === 1) num = 0;
  }
  return Math.round(num);
}

// ---- BNIAGHOEDHA: measure the ring — corner + rope positions for a
// 4-sided or 6-sided ring at a given ringSize. Returns 1-indexed arrays
// (index 0 unused) of {x, z, angle} plus ropeY (ringGround + 6.5).
function measureRing(ringSize, noSides) {
  var size = ringSize === undefined ? RING_SIZE_DEFAULT : ringSize;
  var sides = noSides || 4;
  var corners = [null], ropes = [null];
  var r = 27.5 * size;
  if (sides === 4) {
    corners = [null,
      { x: r, z: r, angle: 225 }, { x: r, z: -r, angle: 315 },
      { x: -r, z: -r, angle: 45 }, { x: -r, z: r, angle: 135 }];
  }
  if (sides === 6) {
    var x2 = 16 * size, z3 = 28 * size;
    corners = [null,
      { x: x2, z: z3, angle: 210 }, { x: 32 * size, z: 0, angle: 270 },
      { x: x2, z: -z3, angle: 330 }, { x: -x2, z: -z3, angle: 30 },
      { x: -32 * size, z: 0, angle: 90 }, { x: -x2, z: z3, angle: 150 }];
  }
  var ropeY = RING_GROUND + 6.5;
  var d = 27.75 * size;
  for (var c = 1; c <= sides; c++) {
    var rope = { x: 0, z: 0, angle: 0, y: ropeY };
    if (sides === 4) {
      if (c === 1) { rope.x = 0; rope.z = d; rope.angle = 180; }
      if (c === 2) { rope.x = d; rope.z = 0; rope.angle = 270; }
      if (c === 3) { rope.x = 0; rope.z = -d; rope.angle = 0; }
      if (c === 4) { rope.x = -d; rope.z = 0; rope.angle = 90; }
    }
    if (sides === 6) {
      rope.angle = [0, 180, 240, 300, 0, 60, 120][c];
      rope.x = projX(rope.angle, -d);
      rope.z = projZ(rope.angle, -d);
    }
    ropes.push(rope);
  }
  return { corners: corners, ropes: ropes, ringSize: size, noSides: sides };
}
// ---- KBPPBOFMHDN: nearest ring corner (1-indexed) to a point.
function nearestCorner(x, z, ring) {
  if (!ring || ring.noSides <= 0) return 0;
  var best = 0, bestD = 99999;
  for (var i = 1; i <= ring.noSides; i++) {
    var d = chebyshevDist(x, z, ring.corners[i].x, ring.corners[i].z);
    if (d < bestD) { best = i; bestD = d; }
  }
  return best;
}
// ---- LHHAICFCHKD: nearest rope side (1-indexed) to a point.
function nearestRope(x, z, ring) {
  if (!ring || ring.noSides <= 0) return 0;
  var best = 0, bestD = 99999;
  for (var i = 1; i <= ring.noSides; i++) {
    var d = chebyshevDist(x, z, ring.ropes[i].x, ring.ropes[i].z);
    if (d < bestD) { best = i; bestD = d; }
  }
  return best;
}
// ---- HLNHEDJIFNA: nearest rope height band for a y value:
// 1 bottom (12), 2 middle (ringMiddle), 3 top (ringTop).
function nearestRopeHeight(y, ringShape) {
  if (!(ringShape > 0) || NO_ROPES <= 0) return 0;
  var best = 1, bestD = Math.abs(y - 12);
  if (Math.abs(y - RING_MIDDLE) < bestD) { best = 2; bestD = Math.abs(y - RING_MIDDLE); }
  if (Math.abs(y - RING_TOP) < bestD) { best = 3; }
  return best;
}
// ---- GBCFIDJILDD: is a point within the ring along rope side `side`
// (the C# uses the shared loop var `cyc`; here it's a parameter).
function inRingSide(x, z, side, ring) {
  var result = 0;
  if (!ring) return 0;
  var n = 25 * ring.ringSize;
  if (ring.noSides === 4) {
    if ((side === 1 || side === 3) && x >= -n && x <= n) result = 1;
    if ((side === 2 || side === 4) && z >= -n && z <= n) result = 1;
  }
  if (ring.noSides === 6) {
    if (side === 1 || side === 4) {
      if (x >= -n && x <= n) result = 1;
    } else if (z >= -n && z <= n && Math.abs(z) > 4) result = 1;
  }
  return result;
}
// ---- HFJLPBDMMEB: ring-side count helper (arg 1: square ring -> 3,
// hexagonal ring -> 4; anything else -> 1).
function ringSidesFor(arg, ringShape) {
  var result = 1;
  if (arg === 1) {
    if (ringShape === 1) result = 3;
    if (ringShape === 2) result = 4;
  }
  return result;
}
// ---- KMDDHMEINIO: is a point in water? (water present + below water
// level; toilet corner + pool corner are always water.)
function inWater(x, y, z, ctx) {
  ctx = ctx || {};
  var result = 0;
  if (ctx.waterPresent && y < (ctx.waterLevel || 0)) result = 1;
  if (ctx.location === 6 && x < -5 && z > 25) result = 1;
  if (ctx.location === 19 && x > 70 && z > 50) result = 1;
  return result;
}
// ---- ANHHHOGMAKH: water zone — 1 in the sea (beach resort bounds),
// 3 on the entrance ramp (arenaShape 5 bounds), -1 submerged.
function waterZone(x, y, z, ctx) {
  ctx = ctx || {};
  var result = 0;
  if (ctx.location === 18 && (y < -12 || (z > -3 && y < 0) || x <= -159 ||
      (x <= -137 && z > 50) || (x > 50 && z > 50) || z > 112)) result = 1;
  if (ctx.arenaShape === 5 && y > (ctx.ground || 0)) {
    if (x >= -10 && x <= 10 && z >= 51 && z <= 160) result = 3;
    if (x >= -70 && x <= 70 && z > 135 && z <= 160) result = 3;
  }
  if (ctx.waterPresent && y < (ctx.waterLevel || 0) - 0.5) result = -1;
  return result;
}
// ---- HBDDNGJDNIG: gym quadrant (location 5, no ring): 1 NE, 2 SE, 3 SW, 4 NW.
function gymQuadrant(x, z, ctx) {
  ctx = ctx || {};
  if (ctx.location !== 5 || (ctx.ringShape || 0) > 0) return 0;
  if (x >= 8 && x <= 33 && z >= 10 && z <= 34) return 1;
  if (x >= 8 && x <= 33 && z >= -32 && z <= -8) return 2;
  if (x >= -33 && x <= -8 && z >= -32 && z <= -8) return 3;
  if (x >= -33 && x <= -8 && z >= 10 && z <= 34) return 4;
  return 0;
}
// ---- GBLDMIAPNEP (far-limits half): is a point inside the world bounds?
// The second half (solid-object collision via GIMNNPMAKNJ) is Unity-only
// and NOT ported — pass solidAt(x,y,z) to reproduce it.
function insideLimits(x, y, z, bounds, solidAt) {
  var num = 1;
  if (x < bounds.west || x > bounds.east || z > bounds.north || z < bounds.south) num = 0;
  if (num > 0 && solidAt && solidAt(x, y, z)) num = 0;
  return num;
}
// ---- MNCIAPLCFDM: map zoom factor from the world bounds. 1 when the
// smallest span is >= 90, scaling down below that; 0 when < 0.7, in small
// interiors, or when the ceiling is < 25 above the ground. Bar caps at 0.8.
function mapZoom(ctx) {
  ctx = ctx || {};
  var num = 1;
  var spanX = Math.abs((ctx.farEast || 0) - (ctx.farWest || 0));
  var spanZ = Math.abs((ctx.farNorth || 0) - (ctx.farSouth || 0));
  var span = spanZ < spanX ? spanZ : spanX;
  if (span < 90) num *= span / 90;
  if (num < 0.7) num = 0;
  if (ctx.location === 8 && num > 0.8) num = 0.8;
  if (ctx.location === 6 || (ctx.location >= 17 && ctx.location <= 21) || ctx.location === 27) num = 0;
  if ((ctx.ceiling || CEILING_DEFAULT) - (ctx.ground || 0) < 25) num = 0;
  return num;
}
// ---- AHMNGKNJHNA: suggested destination on the map (wrestler mode):
// 13 Hotel after call time (old map), 2 Backstage / 21 Press Conference
// the hour before a show (press when the show is a PPV+), 12 Hospital
// when injured, 6 Toilet when needed, 1 Arena at call time, 14 Cemetery
// for a memorial. Later rules override earlier ones. 0 = none.
function suggestedDestination(ctx) {
  ctx = ctx || {};
  var result = 0;
  if (ctx.mode !== 1) return 0;
  if (ctx.hours > ctx.callTime && (ctx.mapVersion || MAP_VERSION) < 2) result = 13;
  if (ctx.showToday > 0 && ctx.hours === ctx.callTime - 1) {
    result = (ctx.showReady || 0) < 2 ? 2 : 21;
  }
  if (ctx.injured) result = 12;
  if (ctx.toilet) result = 6;
  if (ctx.showToday > 0 && ctx.hours === ctx.callTime) result = 1;
  if (ctx.showToday === 6 && ctx.hours === ctx.callTime - 3) result = 14;
  return result;
}

// ---- NIKGKKEJCFL (portable core): generate an arena for a fed + week.
// Returns { fed, location, ringPreset, arenaBarriers, ringCanvas,
// ringColour, attendance }. ctx: { mode, fed (Progress.fed), show,
// opponentFed, opponentTitles (FBIIPBMKAGK of the opponent),
// fedRating, champ, champDraw, isOwnFed, exhibitionScene (0 = title
// screen; ringPreset 15 falls back to 12 there), mapVersion, ringShape
// (default 1 — the preset->shape mapping lives in KINBPOGFAML, Unity),
// rng }. The Unity scene builds (KINBPOGFAML, EFNENMKELIA, KKJICBHPPEL,
// FIPPFDFLBLL, CIEFJFNEEFJ) are NOT ported.
function generateArena(fed, week, ctx) {
  ctx = ctx || {};
  var rng = ctx.rng;
  var mode = ctx.mode || 0;
  if (mode === 1 && week > 0 && fed === 0) {
    fed = ctx.fed || 0;
    if (ctx.opponentFed > 0 && ctx.opponentFed !== ctx.fed &&
        (ctx.fed !== SCHOOL_FED || ((ctx.opponentTitles || 0) === 0 && randInt(0, 1, rng) === 0))) {
      fed = ctx.opponentFed;
    }
  }
  if (mode === 2 && fed === 0) fed = ctx.fed || 0;
  var location = 1;
  var arenaBarriers = randInt(-1, 1, rng);
  var ringPreset = randInt(1, NO_RINGS, rng);
  if (fed === 1) ringPreset = 12;
  if (fed === 2) { ringPreset = 6; arenaBarriers = -1; }
  if (fed === 3) ringPreset = [randInt(13, 14, rng), 16][randInt(0, 1, rng)];
  if (fed === 4) { ringPreset = randInt(9, 10, rng); arenaBarriers = -1; }
  if (fed === 5) { ringPreset = [6, 7][randInt(0, 1, rng)]; arenaBarriers = -1; }
  if (fed === 6) { ringPreset = [8, 11][randInt(0, 1, rng)]; arenaBarriers = -1; }
  if (fed === 7) { ringPreset = randInt(3, 5, rng); arenaBarriers = 1; }
  if (fed === 8) {
    ringPreset = 14; arenaBarriers = 1;
    if (week > 0) ringPreset = randInt(14, 15, rng);
  }
  if (fed === 9) {
    location = [ -1, 5 ][randInt(0, 1, rng)];
    ringPreset = randInt(1, 2, rng);
    if (week > 0) {
      if ((ctx.show || 0) >= 2) { location = -1; ringPreset = 2; }
      else { location = 5; ringPreset = 1; }
    }
    if (ctx.smallMap) location = -1;
    arenaBarriers = -1;
  }
  if (week > 0 && fed !== SCHOOL_FED && (ctx.show || 0) >= 2) location = -2;
  if (randInt(0, 10, rng) === 0) {
    if (week === 0 || (week >= 12 && week <= 36)) location = 0;
  }
  if (ctx.smallMap && location > 1) location = 1;
  if (ringPreset === 15 && (ctx.exhibitionScene || 0) === 0) ringPreset = 12;
  var ringShape = ctx.ringShape === undefined ? 1 : ctx.ringShape;
  var ringCanvas = 2, ringColour = null;
  if ((fed !== SCHOOL_FED && randInt(0, 6, rng) === 0) ||
      ((ctx.show || 0) >= 2 && randInt(0, 2, rng) === 0)) {
    if (ringShape === 1) ringCanvas = -10;
    if (ringShape === 2) ringCanvas = -11;
    if (fed >= 1 && fed <= 9 && randInt(0, 1, rng) === 0) ringCanvas = -fed;
    if (ringCanvas < 0) {
      var g = randInt(5, 9, rng) * 0.1;
      ringColour = { r: g, g: g, b: g };
    }
  }
  var att = 0;
  if (week > 0) {
    att = attendance(fed, week, {
      mode: mode, fedRating: ctx.fedRating, champ: ctx.champ,
      champDraw: ctx.champDraw, show: ctx.show, gimmick: ctx.gimmick,
      isOwnFed: ctx.isOwnFed, rng: rng
    });
  }
  return {
    fed: fed, location: location, ringPreset: ringPreset,
    arenaBarriers: arenaBarriers, ringCanvas: ringCanvas,
    ringColour: ringColour, attendance: att
  };
}

var api = {
  enabled: true,
  NO_LOCATIONS: NO_LOCATIONS, NO_RINGS: NO_RINGS, SCHOOL_FED: SCHOOL_FED,
  RING_SIZE_DEFAULT: RING_SIZE_DEFAULT, RING_GROUND: RING_GROUND,
  RING_MIDDLE: RING_MIDDLE, RING_TOP: RING_TOP, NO_ROPES: NO_ROPES,
  ARENA_SHAPE_DEFAULT: ARENA_SHAPE_DEFAULT,
  LIGHTS_MIN: LIGHTS_MIN, LIGHTS_MAX: LIGHTS_MAX,
  CEILING_DEFAULT: CEILING_DEFAULT, MAP_VERSION: MAP_VERSION,
  LOCATION_NAMES: LOCATION_NAMES,
  chebyshevDist: chebyshevDist, projX: projX, projZ: projZ,
  locationName: locationName, locationExists: locationExists,
  randomLocation: randomLocation, locationCost: locationCost,
  locationZone: locationZone, locationIsInterior: locationIsInterior,
  lightName: lightName, rollWeather: rollWeather, crowdSize: crowdSize,
  drawingPower: drawingPower, attendance: attendance,
  measureRing: measureRing, nearestCorner: nearestCorner,
  nearestRope: nearestRope, nearestRopeHeight: nearestRopeHeight,
  inRingSide: inRingSide, ringSidesFor: ringSidesFor,
  inWater: inWater, waterZone: waterZone, gymQuadrant: gymQuadrant,
  insideLimits: insideLimits, mapZoom: mapZoom,
  suggestedDestination: suggestedDestination, generateArena: generateArena
};
root.WE_WORLD = api;
if (typeof module !== 'undefined' && module.exports) module.exports = api;
})(typeof window !== 'undefined' ? window : (typeof global !== 'undefined' ? global : this));
