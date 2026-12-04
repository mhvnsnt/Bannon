// Bannon Hair + Beard Growth + Hair vs Hair — draft brick (owner order 2026-11-22).
// Workspace only. Not merged, not appended, not live. Namespace BANNON_HAIR_GROWTH.
//
// WHAT THIS IS
// 1. Hair/beard growth over in-game time (days/weeks -> growth stages).
// 2. Barber / haircut system: styles, facial hair, beard styles, shave, dye.
// 3. Attire slots: 2K26 attire-slot structure as base, extended to almost infinite.
// 4. Hair vs Hair match: loser gets hair cut, hair grows back at the growth rate.
// 5. Mode rules: Story / Career / Universe PERSIST; Exhibition does NOT stick.
//
// LABELLING CONTRACT (same as the other Bannon bricks)
// - Nothing here is a 2K26 fact unless a real source in hand says so. No 2K26
//   hair-growth rate, barber style, barber price, attire-slot count, or Hair vs
//   Hair rule value was found in the files in hand on 2026-11-22, and no hair
//   research-lane findings were visible in the workspace. Everything numeric
//   or list-shaped below is therefore labelled BANNON-DEFINED.
// - Growth curve: RDR2 DECELERATING curve (2026-11-22 wiring lane —
//   REPLACES the old linear 1.0 / 1.2 mm/day rate, which was wrong).
//   RDR2 days per stage 1->7: 2, 2, 4, 8, 12, 20, 20; growth applies at
//   screen fades only, one increment per fade; beard stalls at stage 6-7
//   and needs Hair Tonic (x2/x4/x8) beyond it. RDR2 numbers are
//   documented-only (no RDR2 files in hand); the mapping onto Bannon's
//   6-stage ladders is Bannon-defined. No GTA 6 growth table exists —
//   Rockstar confirmed growth was considered and cut — so none is copied.
//   Real-world hair grows ~0.35 mm/day; the game curve is a design choice,
//   not a measurement.
// - CORRECTION 2026-11-22 (owner: "there IS beard geometry on a lot of them"):
//   The first version of this brick said "no beard mesh/node exists in any
//   model" and treated beard as texture-only-unverified. That was WRONG in
//   substance. Verified from the actual files (see
//   ~/workspace/bannon-beard-geometry-verified.md):
//   * ALL FOUR fighters in hand have a full beard PAINTED into head_color.dds
//     on M_Head — Finn, Big Cass, Elias, Enzo, eye-checked on the textures.
//     2K26 scanned superstars carry their beard in the head texture.
//   * M_Combinations is a real front-face overlay mesh (chin-to-brow, Z proud
//     of M_Head) textured with hair-strand alpha cards on Enzo
//     (combinations_color.dds); Finn/Elias/Cass carry it flat
//     (jm_combinations_flat, no color DDS). It is the CAS facial-hair card
//     carrier. There is no separate mesh NAMED M_Beard — the beard lives in
//     head_color + M_Combinations, not in a M_Beard mesh.
//   * The 2K26 CAS facial-hair parts system EXISTS in the strings in hand
//     (ENG.strings.json): FACIAL HAIR (BEARD) / (FULL BEARD) / (GOATEE) /
//     (MOUSTACHE) / (SIDEBURNS), "Facial Hair Combo %03d", "Goatees %03d",
//     "Mustaches %03d", "Sideburns %03d", HAIR DYE, TWO TONE HAIR COLOR,
//     FACIAL HAIR COLOR, BODY HAIR categories. Style COUNTS are not in hand
//     (no parts table) — only the categories.
// - Attire base count: VERIFIED by the research lane — 200 CAS slots,
//   2,000 image slots, TWO attire slots per superstar (in-ring + entrance).
//   baseSlotCount2K26 is therefore 2 (the two per-superstar attire slots),
//   NOT null. The 200 CAS slots are a separate number (total created-
//   superstar slots), recorded alongside, not conflated.
// - REFUSE CONTRACT: anything unknown / impossible returns
//   {ok:false, status:'MISSING'|'BLOCKED'|'INVALID', reason:...} — values
//   are never invented.

'use strict';

function fail(reason, extra) {
  var r = { ok: false, status: 'INVALID', reason: reason };
  if (extra) { Object.keys(extra).forEach(function (k) { r[k] = extra[k]; }); }
  return r;
}
// NOTE (landing fix 2026-11-23, coordinator lane D): a dead helper
// function missing(reason, extra) used to sit here. It had ZERO call
// sites (all refusals go through fail()) and was shadowed by the
// missing() map API below (later declaration wins in JS), so calling
// missing('reason') would have returned the whole missing-map instead
// of a refusal. Removed, not renamed — no behaviour change. The
// missing() API below is untouched.
function clone(o) { return JSON.parse(JSON.stringify(o)); }
function isInt(n) { return typeof n === 'number' && isFinite(n) && Math.floor(n) === n; }

// ---------------------------------------------------------------------------
// 1. GROWTH — stages, rates, advance, regrowth estimates
// ---------------------------------------------------------------------------
// BANNON-DEFINED ladder (RDR2-style stages). minMm is the length at which
// the stage starts. Hair caps at 300 mm, beard at 150 mm.
var HAIR_STAGES = [
  { id: 'bald',       label: 'Bald / shaved', minMm: 0 },
  { id: 'buzz',       label: 'Buzz',          minMm: 3 },
  { id: 'short',      label: 'Short',         minMm: 15 },
  { id: 'medium',     label: 'Medium',        minMm: 60 },
  { id: 'long',       label: 'Long',          minMm: 150 },
  { id: 'very-long',  label: 'Very long',     minMm: 300 }
];
var BEARD_STAGES = [
  { id: 'clean-shaven', label: 'Clean-shaven', minMm: 0 },
  { id: 'stubble',      label: 'Stubble',      minMm: 1 },
  { id: 'short-beard',  label: 'Short beard',  minMm: 10 },
  { id: 'medium-beard', label: 'Medium beard', minMm: 30 },
  { id: 'long-beard',   label: 'Long beard',   minMm: 80 },
  { id: 'very-long-beard', label: 'Very long beard', minMm: 150 }
];
// ---------------------------------------------------------------------------
// RDR2 GROWTH CURVE — REPLACES THE OLD LINEAR 1.0 / 1.2 mm/day RATE
// (2026-11-22 wiring lane). The linear rate was WRONG: real RDR2 growth
// DECELERATES — stages take longer as hair lengthens. Documented-only
// source (no RDR2 files in hand; see bannon-hair-physics-sources.md §1):
// RDR2 in-game days per stage, stages 1->7: 2, 2, 4, 8, 12, 20, 20
// (cumulative 2, 4, 8, 16, 28, 48, 68 days to stage 7). Hair maxes at
// level 7; beard grows naturally only to level 6-7 and then STALLS —
// Hair Tonic is required beyond it (1 dose x2, 2 doses x4, 3 doses x8).
// Growth is applied at SCREEN FADES only, ONE increment per fade
// (sleep, fast travel, respawn, cutscene, chapter change) — never live
// mid-match. Bannon equivalent fades: sleep, match-end, show-end,
// fast-travel, cutscene, respawn, chapter-change.
// BANNON MAPPING (labelled — the stage counts differ, so this is a
// mapping, not a transcription): Bannon has 6 hair stages and 6 beard
// stages where RDR2 has 7 hair / 10 beard levels.
//  Hair: bald->buzz 2d, buzz->short 2d, short->medium 4d, medium->long 8d,
//        long->very-long 12d. Cumulative to very-long: 28 days. Hair
//        reaches its top stage naturally (RDR2 hair caps at 7, reachable
//        without tonic); no tonic needed for hair.
//  Beard: clean->stubble 2d, stubble->short 2d, short->medium 4d,
//        medium->long 8d (cumulative 16d), then long->very-long STALLS:
//        natural growth stops at long-beard (RDR2 stage 6-7 stall).
//        Tonic unlocks it: base 20 days (the RDR2 stage-7 interval)
//        divided by the tonic multiplier — x2: 10d, x4: 5d, x8: 3d (ceil).
//        Tonic doses are consumed when the next stage transition completes
//        (RDR2: the boost ends once the next length is reached).
//  State: time is BANKED by advanceDays (pendingHairDays /
//  pendingBeardDays) and SPENT one stage-step at a time by applyFade.
//  advanceDays alone NEVER changes a stage — that is the whole point of
//  the fade rule (no popping meshes mid-play).
// Pomade (RDR2, documented-only): barber-applied lasts 5 in-game days,
// self-applied lasts 2. A timed cosmetic buff, layered on the growth
// timer; applyPomade / pomadeDaysLeft. $1.00 in RDR2 — no Bannon price
// is set here (barber prices are still MISSING, see missing()).
var RDR2_DAYS_PER_STAGE = [2, 2, 4, 8, 12, 20, 20];
var HAIR_STAGE_DAYS = [2, 2, 4, 8, 12];
var BEARD_STAGE_DAYS = [2, 2, 4, 8];
var BEARD_STALL = { naturalCapStageId: 'long-beard', tonicBaseDays: 20,
  note: 'Beard stalls at long-beard (RDR2 stage 6-7 stall); tonic required for very-long-beard.' };
var TONIC_MULTIPLIERS = { 0: 1, 1: 2, 2: 4, 3: 8 };
var FADE_KINDS = ['sleep', 'match-end', 'show-end', 'fast-travel', 'cutscene', 'respawn', 'chapter-change'];
var GROWTH = {
  hairCapMm: 300,
  beardCapMm: 150,
  curve: 'RDR2 decelerating (days per stage 2,2,4,8,12,20,20; cumulative to stage 7: 68 days)',
  source: 'RDR2 days-per-stage (documented-only, cross-checked guides) mapped onto the Bannon 6-stage ladders — Bannon-defined mapping, NOT a 2K26 value, NOT a GTA 6 value (no GTA 6 growth table exists)'
};

function stageFor(mm, ladder) {
  var cur = ladder[0];
  ladder.forEach(function (s) { if (mm >= s.minMm) { cur = s; } });
  return cur;
}
function stageForHair(mm) { return stageFor(mm, HAIR_STAGES); }
function stageForBeard(mm) { return stageFor(mm, BEARD_STAGES); }
function findStage(ladder, id) {
  for (var i = 0; i < ladder.length; i++) { if (ladder[i].id === id) { return ladder[i]; } }
  return null;
}

function validateHairState(s) {
  if (!s || typeof s !== 'object') { return fail('hair state must be an object'); }
  if (typeof s.hairMm !== 'number' || s.hairMm < 0 || s.hairMm > GROWTH.hairCapMm) {
    return fail('hairMm must be 0-' + GROWTH.hairCapMm, { hairMm: s.hairMm });
  }
  if (typeof s.beardMm !== 'number' || s.beardMm < 0 || s.beardMm > GROWTH.beardCapMm) {
    return fail('beardMm must be 0-' + GROWTH.beardCapMm, { beardMm: s.beardMm });
  }
  return { ok: true };
}

function createCharacterHair(opts) {
  opts = opts || {};
  if (!opts.id && !opts.name) { return fail('createCharacterHair needs an id or a name'); }
  var id = opts.id || String(opts.name).toLowerCase().replace(/[^a-z0-9]+/g, '-').replace(/^-|-$/g, '');
  var natural = opts.naturalColor || 'brown';
  if (DYE_COLORS.indexOf(natural) === -1) { return fail('unknown naturalColor: ' + natural, { known: DYE_COLORS.slice() }); }
  var hairMm = opts.hairMm === undefined ? 15 : opts.hairMm;
  var beardMm = opts.beardMm === undefined ? 0 : opts.beardMm;
  var hairStyleId = opts.hairStyleId || 'short-crop';
  var beardStyleId = opts.beardStyleId || 'clean-shaven';
  if (!findHairStyle(hairStyleId)) { return fail('unknown hairStyleId: ' + hairStyleId); }
  if (!findBeardStyle(beardStyleId)) { return fail('unknown beardStyleId: ' + beardStyleId); }
  var state = {
    id: id, name: opts.name || id,
    hairMm: hairMm, beardMm: beardMm,
    hairStyleId: hairStyleId, beardStyleId: beardStyleId,
    hairColor: opts.hairColor || natural, beardColor: opts.beardColor || natural,
    naturalColor: natural, day: 0, history: [],
    // RDR2 growth state: time is banked here and spent one stage-step per
    // fade (applyFade). tonicDoses 0-3 (multiplier x1/x2/x4/x8).
    pendingHairDays: 0, pendingBeardDays: 0, tonicDoses: 0, fades: 0,
    pomadeDaysLeft: 0, pomadeSource: null,
    // Per-stage beard zones (RDR2: mustache / chin / sideburns trim
    // separately). Zones start at the overall beard length.
    beardZones: { mustacheMm: beardMm, chinMm: beardMm, sideburnsMm: beardMm },
    // Witcher freeze rule: picking a named style locks that track
    // (see freezeGrowth / letItGrow, §2c).
    growthFrozenHair: false, growthFrozenBeard: false,
    // Bald-start rule (§2d): filled in below from the audit / opts.
    baldStart: null
  };
  var v = validateHairState(state);
  if (!v.ok) { return v; }
  // Bald-start rule: audit default by name, explicit opts override.
  // classifyBaldStart is defined in §2d (runtime lookup — the whole file
  // is loaded before any character is created).
  var audit = classifyBaldStart(opts.name || id);
  var baldStart = {
    scalp: (opts.baldStart && opts.baldStart.scalp) || audit.scalp,
    beard: (opts.baldStart && opts.baldStart.beard) || audit.beard,
    source: (opts.baldStart && (opts.baldStart.scalp || opts.baldStart.beard))
      ? 'explicit opts.baldStart (owner/player override)'
      : audit.source
  };
  if (BALD_START_RULES.indexOf(baldStart.scalp) === -1) { return fail('unknown baldStart.scalp rule: ' + baldStart.scalp, { known: BALD_START_RULES.slice() }); }
  if (BALD_START_RULES.indexOf(baldStart.beard) === -1) { return fail('unknown baldStart.beard rule: ' + baldStart.beard, { known: BALD_START_RULES.slice() }); }
  if (baldStart.scalp === 'never-grows' && hairMm > 0) {
    return fail('baldStart.scalp is never-grows but starting hair is ' + hairMm + 'mm — a never-grows character starts bald (0mm)', { hairMm: hairMm });
  }
  if (baldStart.beard === 'never-grows' && beardMm > 0) {
    return fail('baldStart.beard is never-grows but starting beard is ' + beardMm + 'mm — a never-grows beard starts clean-shaven (0mm)', { beardMm: beardMm });
  }
  state.baldStart = baldStart;
  // Style must be reachable from the starting length: a 'long' style on
  // 15 mm of hair is a refusal, not a silent downgrade.
  var hs = findHairStyle(hairStyleId);
  if (hairMm < hs.minMm) {
    return fail('starting hair ' + hairMm + 'mm is too short for style ' + hairStyleId + ' (needs ' + hs.minMm + 'mm)', { hairMm: hairMm, needsMm: hs.minMm });
  }
  var bs = findBeardStyle(beardStyleId);
  if (beardMm < bs.minMm) {
    return fail('starting beard ' + beardMm + 'mm is too short for style ' + beardStyleId + ' (needs ' + bs.minMm + 'mm)', { beardMm: beardMm, needsMm: bs.minMm });
  }
  return { ok: true, character: state };
}

function describeHair(c) {
  if (!c) { return fail('describeHair needs a character hair state'); }
  return { ok: true, id: c.id, name: c.name, day: c.day,
    hairMm: c.hairMm, hairStage: stageForHair(c.hairMm).id, hairStageLabel: stageForHair(c.hairMm).label,
    hairStyleId: c.hairStyleId, hairColor: c.hairColor,
    beardMm: c.beardMm, beardStage: stageForBeard(c.beardMm).id, beardStageLabel: stageForBeard(c.beardMm).label,
    beardStyleId: c.beardStyleId, beardColor: c.beardColor, naturalColor: c.naturalColor,
    pendingHairDays: c.pendingHairDays || 0, pendingBeardDays: c.pendingBeardDays || 0,
    tonicDoses: c.tonicDoses || 0, tonicMultiplier: TONIC_MULTIPLIERS[c.tonicDoses || 0] || 1,
    fades: c.fades || 0, pomadeDaysLeft: c.pomadeDaysLeft || 0, pomadeSource: c.pomadeSource || null,
    beardZones: clone(c.beardZones || { mustacheMm: c.beardMm, chinMm: c.beardMm, sideburnsMm: c.beardMm }),
    growthFrozenHair: !!c.growthFrozenHair, growthFrozenBeard: !!c.growthFrozenBeard,
    baldStart: clone(c.baldStart || { scalp: 'unknown', beard: 'unknown', source: 'no audit entry — owner call' }),
    historyEvents: c.history.length };
}

// --- RDR2 helpers: stage index, days needed for the NEXT transition ---
function stageIndexFor(mm, ladder) {
  var idx = 0;
  ladder.forEach(function (s, i) { if (mm >= s.minMm) { idx = i; } });
  return idx;
}
// Days banked for the next stage-step, after the tonic multiplier.
// Returns {days, tonicRequired, multiplier, stall}. Beard's final step
// (long -> very-long) is stalled without tonic: days is the tonic-assisted
// figure, tonicRequired true.
function daysNeededForNext(kind, c) {
  var tonicDoses = c.tonicDoses || 0;
  var mult = TONIC_MULTIPLIERS[tonicDoses] || 1;
  // Witcher freeze + bald-start never-grows: the step is not available
  // at any day count until the freeze is lifted (letItGrow / clean shave)
  // — a never-grows track never has a next step at all.
  var frozen = kind === 'hair' ? !!c.growthFrozenHair : (kind === 'beard' ? !!c.growthFrozenBeard : false);
  var neverGrows = c.baldStart ? (kind === 'hair' ? c.baldStart.scalp === 'never-grows' : c.baldStart.beard === 'never-grows') : false;
  if (neverGrows) { return { ok: true, days: null, tonicRequired: false, multiplier: mult, stall: false, atCap: false, frozen: frozen, neverGrows: true, note: 'This track never grows (bald-start rule: never-grows) — there is no next stage.' }; }
  if (kind === 'hair') {
    var hi = stageIndexFor(c.hairMm, HAIR_STAGES);
    if (hi >= HAIR_STAGES.length - 1) { return { ok: true, days: 0, tonicRequired: false, multiplier: mult, stall: false, atCap: true, frozen: frozen, neverGrows: false }; }
    return { ok: true, days: Math.ceil(HAIR_STAGE_DAYS[hi] / mult), tonicRequired: false, multiplier: mult, stall: false, atCap: false, frozen: frozen, neverGrows: false };
  }
  if (kind === 'beard') {
    var bi = stageIndexFor(c.beardMm, BEARD_STAGES);
    if (bi >= BEARD_STAGES.length - 1) { return { ok: true, days: 0, tonicRequired: false, multiplier: mult, stall: false, atCap: true, frozen: frozen, neverGrows: false }; }
    if (bi < BEARD_STAGE_DAYS.length) {
      return { ok: true, days: Math.ceil(BEARD_STAGE_DAYS[bi] / mult), tonicRequired: false, multiplier: mult, stall: false, atCap: false, frozen: frozen, neverGrows: false };
    }
    // The stall: long-beard -> very-long-beard needs tonic.
    if (tonicDoses === 0) {
      return { ok: true, days: BEARD_STALL.tonicBaseDays, tonicRequired: true, multiplier: 1, stall: true, atCap: false, frozen: frozen, neverGrows: false };
    }
    return { ok: true, days: Math.ceil(BEARD_STALL.tonicBaseDays / mult), tonicRequired: true, multiplier: mult, stall: true, atCap: false, frozen: frozen, neverGrows: false };
  }
  return fail("kind must be 'hair' or 'beard'", { kind: kind });
}
// Cumulative banked days from the current stage to a target stage.
// Beard very-long-beard from below the stall reports tonicRequired with
// the per-multiplier day figures (tonic is the only way past the stall).
function daysToStage(c, kind, stageId) {
  if (!c) { return fail('daysToStage needs a character hair state'); }
  var ladder = kind === 'hair' ? HAIR_STAGES : (kind === 'beard' ? BEARD_STAGES : null);
  if (!ladder) { return fail("kind must be 'hair' or 'beard'", { kind: kind }); }
  var st = findStage(ladder, stageId);
  if (!st) { return fail('unknown ' + kind + ' stage: ' + stageId); }
  var curIdx = stageIndexFor(kind === 'hair' ? c.hairMm : c.beardMm, ladder);
  var targetIdx = ladder.indexOf(st);
  if (curIdx >= targetIdx) { return { ok: true, kind: kind, stage: stageId, days: 0, alreadyThere: true }; }
  var mult = TONIC_MULTIPLIERS[c.tonicDoses || 0] || 1;
  var days = 0, tonicRequired = false;
  for (var i = curIdx; i < targetIdx; i++) {
    if (kind === 'hair') { days += Math.ceil(HAIR_STAGE_DAYS[i] / mult); }
    else if (i < BEARD_STAGE_DAYS.length) { days += Math.ceil(BEARD_STAGE_DAYS[i] / mult); }
    else {
      tonicRequired = true;
      days += Math.ceil(BEARD_STALL.tonicBaseDays / mult);
    }
  }
  var r = { ok: true, kind: kind, stage: stageId, days: days, alreadyThere: false, tonicRequired: tonicRequired };
  if (tonicRequired) {
    r.tonicDays = { x2: Math.ceil(BEARD_STALL.tonicBaseDays / 2), x4: Math.ceil(BEARD_STALL.tonicBaseDays / 4), x8: Math.ceil(BEARD_STALL.tonicBaseDays / 8) };
    r.note = 'Beard stalls at long-beard — tonic required for very-long-beard (x2: 10d, x4: 5d, x8: 3d for the stalled step).';
  }
  return r;
}

// Time advance: BANKS days, changes NOTHING visible. This is the RDR2
// fade rule — growth is only ever applied by applyFade, one stage-step
// per fade, so hair never pops longer mid-match. Persistence (whether
// the bank sticks) is the mode session's job, not this fn's.
function advanceDays(c, days) {
  if (!c) { return fail('advanceDays needs a character hair state'); }
  if (!isInt(days) || days < 0) { return fail('days must be a non-negative integer', { days: days }); }
  if (days > 3650) { return fail('days capped at 3650 (10 in-game years) per call', { days: days }); }
  c.day += days;
  // A never-grows track banks NOTHING — banking days for hair that can
  // never grow would promise a stage that can never arrive.
  var bankSkipped = [];
  if (c.baldStart && c.baldStart.scalp === 'never-grows') { bankSkipped.push('hair'); }
  else { c.pendingHairDays = (c.pendingHairDays || 0) + days; }
  if (c.baldStart && c.baldStart.beard === 'never-grows') { bankSkipped.push('beard'); }
  else { c.pendingBeardDays = (c.pendingBeardDays || 0) + days; }
  if (c.pomadeDaysLeft) { c.pomadeDaysLeft = Math.max(0, c.pomadeDaysLeft - days); if (!c.pomadeDaysLeft) { c.pomadeSource = null; } }
  return { ok: true, character: c, days: days, day: c.day,
    hairMm: c.hairMm, hairStage: stageForHair(c.hairMm).id,
    beardMm: c.beardMm, beardStage: stageForBeard(c.beardMm).id,
    pendingHairDays: c.pendingHairDays, pendingBeardDays: c.pendingBeardDays,
    stagesChanged: [], bankSkipped: bankSkipped,
    note: bankSkipped.length
      ? 'Days banked only — no stage changed. ' + bankSkipped.join(' + ') + ' banked nothing (bald-start rule: never-grows). Call applyFade (one increment per fade) to grow.'
      : 'Days banked only — no stage changed. Call applyFade (one increment per fade) to grow.',
    rateSource: GROWTH.source };
}

// Apply ONE screen fade: at most one hair stage-step AND one beard
// stage-step, and only if enough days are banked for that step. This is
// the RDR2 rule verbatim in shape: growth applies at screen fades only,
// one increment per fade. fadeKind must be a real break point.
function applyFade(c, fadeKind) {
  if (!c) { return fail('applyFade needs a character hair state'); }
  if (FADE_KINDS.indexOf(fadeKind) === -1) {
    return fail('unknown fade kind: ' + fadeKind, { known: FADE_KINDS.slice() });
  }
  c.fades = (c.fades || 0) + 1;
  var steps = [];
  var frozenSkipped = [];
  var neverGrowsSkipped = [];
  var tonicUsed = false;
  [['hair', 'pendingHairDays', HAIR_STAGES, 'hairMm', 'hairStyleId'],
   ['beard', 'pendingBeardDays', BEARD_STAGES, 'beardMm', 'beardStyleId']].forEach(function (spec) {
    var kind = spec[0], bankKey = spec[1], ladder = spec[2], mmKey = spec[3];
    var need = daysNeededForNext(kind, c);
    if (need.neverGrows) { neverGrowsSkipped.push(kind); return; } // bald-start: never grows
    if (need.frozen) { frozenSkipped.push(kind); return; } // Witcher freeze: style locked
    if (need.atCap) { return; }
    if (need.tonicRequired && (c.tonicDoses || 0) === 0) { return; } // stalled: no tonic, no step
    if ((c[bankKey] || 0) >= need.days) {
      var fromIdx = stageIndexFor(c[mmKey], ladder);
      var fromMm = c[mmKey];
      var to = ladder[fromIdx + 1];
      c[mmKey] = to.minMm;
      c[bankKey] -= need.days;
      if (kind === 'beard') {
        // RDR2 zones: zones sitting at the old stage length grow with the
        // beard; a zone trimmed below the old length stays behind and
        // regrows on later fades until it catches up.
        var zones = c.beardZones || { mustacheMm: fromMm, chinMm: fromMm, sideburnsMm: fromMm };
        Object.keys(zones).forEach(function (z) { if (zones[z] >= fromMm) { zones[z] = to.minMm; } });
        c.beardZones = zones;
      }
      if (need.tonicRequired || (c.tonicDoses || 0) > 0) { tonicUsed = true; }
      steps.push(kind + ':' + ladder[fromIdx].id + '->' + to.id);
    }
  });
  // RDR2: the tonic boost ends once the next length is reached.
  if (tonicUsed) { c.tonicDoses = 0; }
  c.history.push({ type: 'fade', day: c.day, fadeKind: fadeKind, steps: steps, tonicUsed: tonicUsed,
    frozenSkipped: frozenSkipped, neverGrowsSkipped: neverGrowsSkipped });
  return { ok: true, character: c, fadeKind: fadeKind, fades: c.fades,
    hairMm: c.hairMm, hairStage: stageForHair(c.hairMm).id,
    beardMm: c.beardMm, beardStage: stageForBeard(c.beardMm).id,
    beardZones: clone(c.beardZones || { mustacheMm: c.beardMm, chinMm: c.beardMm, sideburnsMm: c.beardMm }),
    pendingHairDays: c.pendingHairDays, pendingBeardDays: c.pendingBeardDays,
    stepsTaken: steps, tonicUsed: tonicUsed,
    frozenSkipped: frozenSkipped, neverGrowsSkipped: neverGrowsSkipped,
    note: steps.length ? 'One increment per fade: ' + steps.join(', ') + '.'
      : (frozenSkipped.length ? 'No stage advanced — ' + frozenSkipped.join(' + ') + ' frozen by a picked style (Witcher rule: let it grow or clean-shave to restart).'
        : (neverGrowsSkipped.length ? 'No stage advanced — ' + neverGrowsSkipped.join(' + ') + ' never grows (bald-start rule).'
          : 'No stage advanced — not enough days banked for the next step (or the beard is stalled without tonic).')) };
}

// Hair Tonic (RDR2, documented-only): 1 dose doubles growth (x2),
// 2 doses x4, 3 doses x8. Doses stack to a max of 3; the boost is spent
// when the next stage transition completes (see applyFade).
function applyTonic(c, doses) {
  if (!c) { return fail('applyTonic needs a character hair state'); }
  if (!isInt(doses) || doses < 1 || doses > 3) { return fail('tonic doses must be 1-3', { doses: doses }); }
  var before = c.tonicDoses || 0;
  c.tonicDoses = Math.min(3, before + doses);
  c.history.push({ type: 'tonic', day: c.day, dosesAdded: doses, totalDoses: c.tonicDoses, multiplier: TONIC_MULTIPLIERS[c.tonicDoses] });
  return { ok: true, character: c, doses: c.tonicDoses, multiplier: TONIC_MULTIPLIERS[c.tonicDoses],
    note: 'Tonic x' + TONIC_MULTIPLIERS[c.tonicDoses] + ' growth until the next stage transition completes.' };
}

// Pomade (RDR2, documented-only): slicks hair back. Barber-applied lasts
// 5 in-game days, self-applied lasts 2. Timed cosmetic buff; advanceDays
// counts it down. No price is set here (barber prices still MISSING).
function applyPomade(c, source) {
  if (!c) { return fail('applyPomade needs a character hair state'); }
  if (source !== 'barber' && source !== 'self') { return fail("pomade source must be 'barber' (5 days) or 'self' (2 days)", { source: source }); }
  c.pomadeDaysLeft = source === 'barber' ? 5 : 2;
  c.pomadeSource = source;
  c.history.push({ type: 'pomade', day: c.day, source: source, daysLeft: c.pomadeDaysLeft });
  return { ok: true, character: c, pomadeDaysLeft: c.pomadeDaysLeft, pomadeSource: source };
}

// Regrowth table from bald / clean-shaven — the Hair vs Hair loser path.
// RDR2 cumulative days: hair buzz 2, short 4, medium 8, long 16,
// very-long 28. Beard: stubble 2, short 4, medium 8, long 16,
// very-long STALLED — tonic only (x2: 10d, x4: 5d, x8: 3d for the step).
function regrowthTable(fromHairMm, fromBeardMm) {
  function table(kind, fromMm) {
    var ladder = kind === 'hair' ? HAIR_STAGES : BEARD_STAGES;
    var daysArr = kind === 'hair' ? HAIR_STAGE_DAYS : BEARD_STAGE_DAYS;
    var curIdx = stageIndexFor(fromMm || 0, ladder);
    var out = {}, cum = 0;
    ladder.forEach(function (s, i) {
      if (i <= curIdx) { out[s.id] = 0; return; }
      if (kind === 'beard' && i > BEARD_STAGE_DAYS.length) {
        out[s.id] = { days: null, tonicRequired: true, tonicDays: { x2: 10, x4: 5, x8: 3 } };
        return;
      }
      cum += daysArr[i - 1];
      out[s.id] = cum;
    });
    return out;
  }
  return { ok: true, hairDaysFromMm: table('hair', fromHairMm || 0), beardDaysFromMm: table('beard', fromBeardMm || 0),
    rateSource: GROWTH.source };
}

// ---------------------------------------------------------------------------
// 2b. BEARD INVENTORY — VERIFIED FROM THE ACTUAL FILES (2026-11-22).
// Source: ~/workspace/bannon-beard-geometry-verified.md. Measured, not copied.
// ---------------------------------------------------------------------------
// How a beard actually exists on a 2K26 model in hand:
//  (a) PAINTED into head_color.dds on M_Head — the scanned superstar's own
//      beard. Verified eye-checked on all four fighters' 2048x2048 head
//      textures: Finn (full beard + moustache), Big Cass (full beard +
//      moustache + soul patch), Elias (full dark beard), Enzo (full beard).
//      4 of 4 fighters have a beard in the head texture.
//  (b) M_Combinations — front-face overlay mesh, chin-to-brow, Z proud of
//      M_Head, 100% J_Head-driven. Enzo carries it TEXTURED with hair-strand
//      alpha cards (combinations_color.dds, material jm_combinations) — the
//      CAS facial-hair card carrier. Finn/Elias/Cass carry it FLAT
//      (jm_combinations_flat, only combinations_flow/rai DDS, no color DDS).
//      Chin-zone Z max vs M_Head Z max: Finn 0.156/0.153 (flush), Cass
//      0.163/0.150, Elias 0.190/0.144 (4.7 cm proud), Enzo 0.179/0.157.
//  (c) NO mesh/node/material in any of the 260 GLBs in the workspace is named
//      beard/mustache/goatee/facial-hair — the name search finds zero. The
//      beard is real; it is just not named M_Beard. Any lane that searched
//      names only and concluded "no beard" was looking in the wrong place.
//  (d) No beard JOINT exists in any model (no J_Beard / J_Mustache node in
//      any GLB or .mcd). Beard length therefore cannot be driven by a rig
//      joint today — it is a texture / card swap, not a skinned deformation.
//  (e) Per-STAGE beard variants do NOT exist in hand: each fighter has exactly
//      ONE head_color (their own default beard). Growing a beard from
//      clean-shaven to long needs new head_color variants authored per stage
//      (or a M_Combinations card set per stage). beardVisualFor() reports
//      exactly that: carrier + whether a variant exists.
var BEARD_INVENTORY = {
  source: 'Verified 2026-11-22 from the files (bannon-beard-geometry-verified.md)',
  scannedSuperstarBeard: {
    carrier: 'head_color.dds painted onto M_Head (2048x2048)',
    fightersWithPaintedBeard: ['finn_balor_2019', 'big_cass', 'elias', 'enzo_amore'],
    fightersChecked: 4, fightersWithBeard: 4,
    detail: {
      finn_balor_2019: 'full beard + moustache, painted',
      big_cass: 'full beard + moustache + soul patch, painted',
      elias: 'full dark beard, painted',
      enzo_amore: 'full beard + moustache, painted (1024x1024 head texture)'
    },
    note: 'Painted beard is per-character (each head_color is that wrestler\'s own face); it is not a swappable beard part.'
  },
  casFacialHairCards: {
    carrier: 'M_Combinations mesh (front-face overlay, chin-to-brow, 100% J_Head) + combinations_color.dds strand alpha cards',
    textured: ['enzo_amore'],
    flat: ['finn_balor_2019', 'big_cass', 'elias'],
    anchorNode: 'FA_Comb01 (Elias only, in BaseModel + Attire .mcd and GLB)'
  },
  beardJoints: { count: 0, note: 'No J_Beard / J_Mustache / facial-hair joint in any GLB or .mcd in hand — beard length is a texture/card swap, not a rig deformation.' },
  namedBeardMesh: { count: 0, note: 'Zero meshes/nodes/materials named beard/mustache/goatee/facial-hair in all 260 workspace GLBs (re-scanned 2026-11-22, bannon-hair-physics-scan.txt) — the beard is real but not named M_Beard.' },
  perStageVariants: { count: 0, note: 'Each fighter has exactly ONE head_color (their own default beard). No clean-shaven / stubble / short / long head_color variants in hand — they must be authored per stage.' }
};
// 2K26 CAS facial-hair categories — VERIFIED from ENG.strings.json in hand
// (112,310 strings, bannon-show-mode-play/ENG.strings.json). Categories only:
// the numbered style COUNTS live in a parts table that is NOT in hand.
var CAS_FACIAL_HAIR_2K26 = {
  source: 'ENG.strings.json in hand (112,310 strings) — categories verified, style counts NOT in hand (no CAS parts table)',
  categories: ['FACIAL HAIR (BEARD)', 'FACIAL HAIR (FULL BEARD)', 'FACIAL HAIR (GOATEE)', 'FACIAL HAIR (MOUSTACHE)', 'FACIAL HAIR (SIDEBURNS)'],
  numberedFormats: ['Facial Hair Combo %03d', 'Goatees %03d', 'Mustaches %03d', 'Sideburns %03d', 'Hair %03d'],
  bodyHairCategories: ['BODY HAIR (ARM)', 'BODY HAIR (BACK)', 'BODY HAIR (CHEST)', 'BODY HAIR (LEFT ARM)', 'BODY HAIR (LEFT LEG)', 'BODY HAIR (LEG)', 'BODY HAIR (RIGHT ARM)', 'BODY HAIR (RIGHT LEG)', 'BODY HAIR (STOMACH)'],
  color: ['FACIAL HAIR COLOR', 'HAIR COLOR', 'HAIR DYE', 'TWO TONE HAIR COLOR'],
  colorRule: 'Hair and Facial Hair can have up to two colors (SDB string, verbatim)',
  matchTypeString: 'Mask vs. Hair Match (SDB string present)'
};
function getBeardInventory() { return { ok: true, inventory: clone(BEARD_INVENTORY) }; }
function getCasFacialHairCategories() { return { ok: true, cas: clone(CAS_FACIAL_HAIR_2K26) }; }
// What the beard LOOKS like for a given beard stage + style, from the real
// carriers. This is honest about what exists: only the fighter's own default
// painted beard texture exists per model, so every stage except that default
// reports variantNeeded: true (a head_color variant must be authored).
function beardVisualFor(c, fighterId) {
  if (!c) { return fail('beardVisualFor needs a character hair state'); }
  var stage = stageForBeard(c.beardMm);
  var known = BEARD_INVENTORY.scannedSuperstarBeard.fightersWithPaintedBeard;
  var hasPaintedBeard = !fighterId || known.indexOf(fighterId) !== -1;
  var carrier = hasPaintedBeard
    ? 'head_color.dds painted beard on M_Head + M_Combinations strand cards where textured (Enzo only)'
    : 'M_Combinations strand cards only — no painted beard texture for this fighter in hand';
  var defaultBeard = fighterId ? (BEARD_INVENTORY.scannedSuperstarBeard.detail[fighterId] || null) : null;
  // variantNeeded is ALWAYS true: no per-stage head_color variants exist in
  // hand at all — not even clean-shaven, because every fighter in hand has a
  // painted beard by default. Every stage needs a variant authored.
  var variantNeeded = true;
  return { ok: true, fighterId: fighterId || null, beardMm: c.beardMm, beardStage: stage.id,
    beardStyleId: c.beardStyleId, beardColor: c.beardColor,
    carrier: carrier, defaultPaintedBeard: defaultBeard,
    variantNeeded: variantNeeded,
    note: variantNeeded
      ? 'No per-stage head_color variant in hand — ' + stage.id + ' needs a head_color variant authored (each fighter has only their own default beard texture).'
      : 'Clean-shaven needs a no-beard head_color variant authored (every fighter in hand has a painted beard by default).' };
}
// Beard GROWTH, rendered through the REAL geometry found in step 1.
// There is no beard joint and no M_Beard mesh, so beard length cannot be
// a rig deformation. It is delivered as TWO things that do exist:
//  (a) a head_color.dds variant swap per stage (the painted beard — the
//      fighter's own default texture is the only variant in hand, so every
//      other stage reports variantNeeded: true until authored), and
//  (b) a procedural M_Combinations card transform: the strand-card mesh
//      scales down/out of the chin as the beard shortens and fades out
//      entirely when clean-shaven. Scale/opacity below are BANNON-DEFINED
//      (no 2K card-scale values exist in hand); the carrier itself is real.
function beardCardTransform(c) {
  if (!c) { return fail('beardCardTransform needs a character hair state'); }
  var stage = stageForBeard(c.beardMm);
  var idx = BEARD_STAGES.indexOf(stage);
  var scaleY = +(0.35 + 0.65 * (c.beardMm / GROWTH.beardCapMm)).toFixed(2);
  var opacity = c.beardMm === 0 ? 0 : (stage.id === 'stubble' ? 0.35 : 1);
  var swayDeg = +(idx * 1.5).toFixed(1);
  return { ok: true, beardMm: c.beardMm, beardStage: stage.id,
    mesh: 'M_Combinations (100% J_Head — no beard joint; cards tilt, they do not articulate)',
    scaleY: scaleY, opacity: opacity, swayDeg: swayDeg, visible: c.beardMm > 0,
    note: 'Longer beard = longer cards + more sway (Witcher Beardmo lesson, Bannon-defined numbers). ' +
      'Clean-shaven hides the cards entirely (opacity 0).' };
}
// Full per-stage beard visual plan: painted-texture variant + card transform.
function beardGrowthVisual(c, fighterId) {
  if (!c) { return fail('beardGrowthVisual needs a character hair state'); }
  var base = beardVisualFor(c, fighterId);
  if (!base.ok) { return base; }
  var card = beardCardTransform(c);
  var stage = stageForBeard(c.beardMm);
  return { ok: true, fighterId: base.fighterId, beardMm: c.beardMm, beardStage: stage.id,
    beardStyleId: c.beardStyleId, beardColor: c.beardColor,
    carrier: base.carrier, defaultPaintedBeard: base.defaultPaintedBeard,
    // Bannon-defined variant naming (no per-stage variants exist in hand):
    // head_color_<stage>.dds, e.g. head_color_clean-shaven.dds.
    headColorVariant: 'head_color_' + stage.id + '.dds',
    variantNeeded: true,
    variantStatus: 'MISSING — only the fighter\'s own default head_color exists in hand; every stage variant must be authored',
    cardTransform: { scaleY: card.scaleY, opacity: card.opacity, swayDeg: card.swayDeg, visible: card.visible },
    note: 'Beard grows by swapping the painted head texture per stage and scaling/fading the M_Combinations strand cards. No new mesh is needed; per-stage textures are.' };
}
// ---------------------------------------------------------------------------
// 2c. PER-STAGE BEARD VARIANTS — HOW THE REAL GAMES DO IT, WIRED THAT WAY
// ---------------------------------------------------------------------------
// Sources (see bannon-hair-physics-sources.md §§1-3 — DOCUMENTED-ONLY, no
// RDR2 / Witcher 3 / GTA 6 files in hand; the numbers below are from public
// guides + CDPR / Rockstar statements, cross-checked, and labelled so):
//
// RDR2 — the growth model. One length PER ZONE (mustache / chin /
// sideburns), each zone carrying its own length; every named style exists
// at MULTIPLE lengths (length and style are independent axes). Growth is
// applied at screen fades, one increment per fade, on a decelerating
// curve (2,2,4,8,12,20,20 days/stage). Beard stalls naturally at stage
// 6-7; Hair Tonic x2/x4/x8 pushes past it. Barber styles are length-gated
// (greyed out until grown). Head hair can ONLY be cut at a barber; beard
// can ALSO be trimmed FREE at the camp shaving kit, zone by zone.
// Bannon takes from RDR2: the zone model (beardZones), the fade rule
// (already in applyFade), the stall + tonic (already wired), and the
// length-gated styles (already in cutHair/trimBeard).
//
// WITCHER 3 — the variant model. Beard only; head hair never grows.
// ONE discrete beard asset per stage (stages 0-4: shaved, stubble, short
// ~4 cm, short full ~5.5 cm, full ~7 cm), swapped in at load points —
// never morphed live. ~4 in-game days per stage (mod-doc "same as
// vanilla" claim — best-available, NOT CDPR-confirmed). THE FREEZE RULE:
// picking a specific beard STYLE stops growth — the style is frozen in
// place; only a clean shave (or an explicit let-it-grow) restarts it.
// The free "Beard and Hairstyle" DLC freezes the chosen look permanently.
// Bannon takes from Witcher: one variant asset per stage (the table
// below), the freeze rule (freezeGrowth / letItGrow), and the stage-
// distinctness lesson — the HairWorks bug showed stages 2 and 4 rendering
// identically, so every Bannon stage MUST differ from its neighbour in
// at least two visible fields (checked by beardVariantDistinctness()).
//
// GTA 6 — the CORRECTION. GTA 6 has strand hair PHYSICS (root-to-tip
// simulation, wind, shoulder collision) but NO hair/beard GROWTH at all.
// Rockstar (Rob Nelson, Aug 2026, to Davy Jones + TGG): growth was
// considered and CUT — realism vs customizability, and GTA 6 chose
// customizability. Post-launch guides confirm: hair never grows on its
// own; the safehouse mirror is REDUCTIVE-ONLY (cut shorter / shave off,
// never add length); salons give any style INSTANTLY. Pre-release wiki
// pages claiming GTA 6 growth were wrong (trailer shots of different
// looks in different scenes, not growth). There is NO GTA 6 growth table
// to copy — none exists. Bannon takes from GTA 6: the two-tier grooming
// split (free trim-down anywhere, full restyle only at the barber/salon)
// and the strand-physics rendering target (see bannon-hair-physics.js),
// NOT a growth curve.
//
// BANNON SYNTHESIS (labelled Bannon-original, never "from GTA 6"):
// per stage, ONE variant asset set — a head_color.dds variant (the
// painted beard, Witcher-style swap) + a M_Combinations strand-card set
// (RDR2-style zone cards) — swapped at fades, never morphed live.
// Card numbers below are Bannon-defined (no 2K card-scale values exist
// in hand); the CARRIERS are real (head_color.dds on M_Head + the
// M_Combinations mesh, verified on all 4 fighters).
var BEARD_ZONES = ['mustache', 'chin', 'sideburns'];
var BEARD_VARIANT_TABLE = [
  { stage: 'clean-shaven',    minMm: 0,   headColorVariant: 'head_color_clean-shaven.dds',    cardSetId: 'comb_none',      cardScaleY: 0.35, cardOpacity: 0,    swayDeg: 0.0,
    authoring: 'Paint a no-beard head_color (erase the painted beard from the fighter\'s default texture) + hide M_Combinations (opacity 0).' },
  { stage: 'stubble',         minMm: 1,   headColorVariant: 'head_color_stubble.dds',         cardSetId: 'comb_stubble',   cardScaleY: 0.35, cardOpacity: 0.35, swayDeg: 1.5,
    authoring: 'Paint stubble into head_color (short dark stipple on chin/jaw) + short M_Combinations cards, low opacity.' },
  { stage: 'short-beard',     minMm: 10,  headColorVariant: 'head_color_short-beard.dds',     cardSetId: 'comb_short',     cardScaleY: 0.39, cardOpacity: 1,    swayDeg: 3.0,
    authoring: 'Paint a short even beard into head_color + short M_Combinations cards at full opacity.' },
  { stage: 'medium-beard',    minMm: 30,  headColorVariant: 'head_color_medium-beard.dds',    cardSetId: 'comb_medium',    cardScaleY: 0.48, cardOpacity: 1,    swayDeg: 4.5,
    authoring: 'Paint a medium beard into head_color + medium M_Combinations cards (longer chin cards).' },
  { stage: 'long-beard',      minMm: 80,  headColorVariant: 'head_color_long-beard.dds',      cardSetId: 'comb_long',      cardScaleY: 0.70, cardOpacity: 1,    swayDeg: 6.0,
    authoring: 'Paint a long beard into head_color + long M_Combinations cards (chin cards hang past the jaw).' },
  { stage: 'very-long-beard', minMm: 150, headColorVariant: 'head_color_very-long-beard.dds', cardSetId: 'comb_very-long', cardScaleY: 1.00, cardOpacity: 1,    swayDeg: 6.0,
    authoring: 'Paint a very long beard into head_color + longest M_Combinations cards (chest-length, sway capped at 6 deg — Witcher Beardmo rule: long beards sway + rest on the chest, never clip through it).' }
];
// Every stage differs from the previous stage in at least two visible
// fields (Witcher HairWorks lesson: stages that render identically are
// a bug, not a feature). Returns the per-transition diff report.
function beardVariantDistinctness() {
  var fields = ['headColorVariant', 'cardSetId', 'cardScaleY', 'cardOpacity', 'swayDeg'];
  var transitions = [];
  var allDistinct = true;
  for (var i = 1; i < BEARD_VARIANT_TABLE.length; i++) {
    var prev = BEARD_VARIANT_TABLE[i - 1], cur = BEARD_VARIANT_TABLE[i];
    var diff = fields.filter(function (f) { return prev[f] !== cur[f]; });
    if (diff.length < 2) { allDistinct = false; }
    transitions.push({ from: prev.stage, to: cur.stage, differingFields: diff, distinct: diff.length >= 2 });
  }
  return { ok: true, allDistinct: allDistinct, transitions: transitions,
    note: allDistinct
      ? 'Every stage differs from its neighbour in 2+ visible fields — no two stages render identically.'
      : 'FAIL: a stage transition differs in fewer than 2 visible fields — fix the table before shipping.' };
}
function listBeardVariants(fighterId) {
  if (!fighterId) { return fail('listBeardVariants needs a fighterId (e.g. elias)'); }
  var known = BEARD_INVENTORY.scannedSuperstarBeard.fightersWithPaintedBeard;
  if (known.indexOf(fighterId) === -1) {
    return fail('unknown fighterId for beard variants: ' + fighterId, { known: known.slice(),
      note: 'Only the 4 fighters in hand have a verified painted beard + M_Combinations carrier. Other fighters need a beard scan first.' });
  }
  var variants = BEARD_VARIANT_TABLE.map(function (v) {
    return { fighterId: fighterId, stage: v.stage, minMm: v.minMm,
      headColorVariant: fighterId + '_' + v.headColorVariant,
      cardSetId: fighterId + '_' + v.cardSetId,
      cardScaleY: v.cardScaleY, cardOpacity: v.cardOpacity, swayDeg: v.swayDeg,
      status: 'to-author', authoring: v.authoring };
  });
  return { ok: true, fighterId: fighterId, count: variants.length, variants: variants,
    status: 'to-author',
    note: '0 of ' + variants.length + ' variants authored for ' + fighterId + ' — only the fighter\'s own default head_color exists in hand. Authoring manifest: see beardVariantAuthoringManifest().' };
}
// The variant for a character's CURRENT beard stage + style, from the
// real carriers. status is always 'to-author' today (0 variants in hand);
// the spec is exact enough to author from (file names + card numbers).
function beardVariantFor(c, fighterId) {
  if (!c) { return fail('beardVariantFor needs a character hair state'); }
  if (!fighterId) { return fail('beardVariantFor needs a fighterId'); }
  var list = listBeardVariants(fighterId);
  if (!list.ok) { return list; }
  var stage = stageForBeard(c.beardMm);
  var spec = null;
  list.variants.forEach(function (v) { if (v.stage === stage.id) { spec = v; } });
  var card = beardCardTransform(c);
  return { ok: true, fighterId: fighterId, beardMm: c.beardMm, beardStage: stage.id,
    beardStyleId: c.beardStyleId, beardColor: c.beardColor,
    beardZones: clone(c.beardZones || { mustacheMm: c.beardMm, chinMm: c.beardMm, sideburnsMm: c.beardMm }),
    variant: spec, status: 'to-author',
    liveCardTransform: { scaleY: card.scaleY, opacity: card.opacity, swayDeg: card.swayDeg, visible: card.visible },
    distinctness: beardVariantDistinctness(),
    note: 'Variant ' + spec.headColorVariant + ' + ' + spec.cardSetId + ' is the ' + stage.id + ' look for ' + fighterId + ' — TO AUTHOR (not in hand yet). The live card transform is what renders today from the default texture.' };
}
// Authoring manifest: every texture/card asset that must be made, per
// fighter, with the source file to start from and the method. Blender
// 5.0.1 (in hand in the workspace) is the authoring tool; the method is
// paint-per-stage, never a new mesh.
function beardVariantAuthoringManifest(fighterId) {
  var list = listBeardVariants(fighterId);
  if (!list.ok) { return list; }
  var defaultBeard = BEARD_INVENTORY.scannedSuperstarBeard.detail[fighterId];
  return { ok: true, fighterId: fighterId, defaultPaintedBeard: defaultBeard,
    sourceHeadColor: fighterId + '_head_color.dds (the fighter\'s own default beard texture — start here, erase/repaint per stage)',
    sourceCards: fighterId === 'enzo_amore'
      ? 'combinations_color.dds (textured strand cards — start here, lengthen/shorten per stage)'
      : 'M_Combinations is FLAT for this fighter (no color DDS) — author combinations_color.dds from the Enzo strand-card atlas as the template',
    tool: 'Blender 5.0.1 (in hand in the workspace) + the head_color DDS workflow; no new mesh, no new joint',
    assets: list.variants.map(function (v) {
      return { stage: v.stage, minMm: v.minMm, headColorVariant: v.headColorVariant, cardSetId: v.cardSetId,
        cardScaleY: v.cardScaleY, cardOpacity: v.cardOpacity, swayDeg: v.swayDeg, status: 'to-author', authoring: v.authoring };
    }),
    totalAssets: list.variants.length * 2,
    note: '6 head_color variants + 6 card sets per fighter = 12 assets per fighter, 48 across the 4 fighters in hand. Clean-shaven is the hardest: it must ERASE a painted beard that is baked into the default texture.' };
}
// RDR2 zone trim: trim ONE zone (mustache / chin / sideburns) down.
// Trim-down only — a zone can never be trimmed UP; it regrows on fades.
function trimBeardZone(c, zone, targetMm) {
  if (!c) { return fail('trimBeardZone needs a character hair state'); }
  if (BEARD_ZONES.indexOf(zone) === -1) { return fail('unknown beard zone: ' + zone, { known: BEARD_ZONES.slice() }); }
  if (typeof targetMm !== 'number' || targetMm < 0 || targetMm > GROWTH.beardCapMm) {
    return fail('targetMm must be 0-' + GROWTH.beardCapMm, { targetMm: targetMm });
  }
  var zones = c.beardZones || { mustacheMm: c.beardMm, chinMm: c.beardMm, sideburnsMm: c.beardMm };
  var key = zone + 'Mm';
  if (targetMm > zones[key]) {
    return fail('cannot trim ' + zone + ' UP to ' + targetMm + 'mm from ' + zones[key] + 'mm — grow first (bank days, then apply fades)',
      { zone: zone, zoneMm: zones[key], targetMm: targetMm });
  }
  var before = zones[key];
  zones[key] = targetMm;
  c.beardZones = zones;
  // Overall beard length is the longest zone (the stage is set by it).
  c.beardMm = Math.max(zones.mustacheMm, zones.chinMm, zones.sideburnsMm);
  c.history.push({ type: 'beard-zone-trim', day: c.day, zone: zone, fromMm: before, toMm: targetMm });
  return { ok: true, character: c, zone: zone, fromMm: before, toMm: targetMm,
    beardZones: clone(zones), beardMm: c.beardMm, beardStage: stageForBeard(c.beardMm).id };
}
// Witcher freeze rule: picking a NAMED style locks that track. Length
// cuts (buzz / crew / short / medium / long) do NOT freeze — only named
// looks do. A clean shave (or an explicit letItGrow) restarts growth.
var FREEZE_HAIR_STYLES = ['ponytail', 'mohawk', 'topknot'];
var FREEZE_BEARD_STYLES = ['soul-patch', 'moustache-only', 'goatee', 'mutton-chops', 'full-beard', 'long-beard', 'very-long-beard'];
function freezeGrowth(c, kind) {
  if (!c) { return fail('freezeGrowth needs a character hair state'); }
  if (kind !== 'hair' && kind !== 'beard') { return fail("freezeGrowth kind must be 'hair' or 'beard'", { kind: kind }); }
  if (kind === 'hair') { c.growthFrozenHair = true; } else { c.growthFrozenBeard = true; }
  c.history.push({ type: 'growth-frozen', day: c.day, kind: kind });
  return { ok: true, character: c, kind: kind, frozen: true,
    note: 'Growth frozen for ' + kind + ' (Witcher rule: a picked style locks the look). Clean-shave or letItGrow restarts it.' };
}
function letItGrow(c, kind) {
  if (!c) { return fail('letItGrow needs a character hair state'); }
  if (kind !== 'hair' && kind !== 'beard' && kind !== 'both') { return fail("letItGrow kind must be 'hair', 'beard' or 'both'", { kind: kind }); }
  if (kind === 'hair' || kind === 'both') { c.growthFrozenHair = false; }
  if (kind === 'beard' || kind === 'both') { c.growthFrozenBeard = false; }
  c.history.push({ type: 'let-it-grow', day: c.day, kind: kind });
  return { ok: true, character: c, kind: kind,
    growthFrozenHair: !!c.growthFrozenHair, growthFrozenBeard: !!c.growthFrozenBeard,
    note: 'Growth restarted for ' + kind + ' — banked days will spend on the next fades.' };
}

// ---------------------------------------------------------------------------
// 2d. BALD-START RULES — who never grows, who can grow, who is UNKNOWN
// ---------------------------------------------------------------------------
// Owner order 2026-11-22: some characters start bald and NEVER grow hair;
// some are bald by choice / shaved and WOULD regrow; same split for
// facial hair. The call must come from the character's bio, not a guess.
// Method: grep of all 17 OTTR book TXTs (41,404 lines) for bald / shaved /
// beard / mustache / mohawk / dreads / hair descriptions, plus the Book 3
// cast file, plus the 4 fighter models in hand. Every classification
// below carries its book citation or is marked UNKNOWN.
//
// HEADLINE RESULT — no book-named person is ever called bald-by-nature:
//   * NEVER-GROWS (book evidence): 0 of 86, scalp AND beard.
//   * CAN-GROW scalp (hair described in the books): 16 of 86.
//   * CAN-GROW beard / facial hair (beard or mustache described): 6 of 86.
//   * UNKNOWN (books say nothing about that track): scalp 70 of 86,
//     beard 80 of 86. These are OWNER CALLS — the table lists them, the
//     brick refuses to guess.
//   * Bald NOW but NOT in the 86 (book archetypes, no bio on nature):
//     Locomotive, Gunner, Bill Dozer — bald in the text, nature UNKNOWN.
//   * The 4 fighter models in hand: CAN-GROW both tracks (painted beard
//     + M_Hair in hand; nothing says bald-by-nature).
//   * Custom characters: default CAN-GROW both tracks; the player picks
//     never-grows at creation if the character is bald-by-nature.
var BALD_START_RULES = ['never-grows', 'can-grow', 'unknown'];
var BALD_START_AUDIT = {
  source: 'OTTR book TXT grep 2026-11-22 (17 TXTs, 41,404 lines) + Book 3 cast file + 4 fighter models in hand. Citations are file:line.',
  canGrowScalp: [
    { name: 'Atlas Vance', evidence: 'runs a hand through his hair', cite: 'Bk3:1583' },
    { name: 'Finn Mac', evidence: 'Stick-Up grabs Mac by the hair', cite: 'Bk4-pt2:1975' },
    { name: 'Stick-Up (Jackboy/Andre)', evidence: 'Iida grabs Stick-Up by the hair', cite: 'Bk4:3721' },
    { name: 'Triple X', evidence: 'long wet hair + handlebar mustache; water dripping from his hair', cite: 'Bk5(1):8122; Bk5-pt2:386' },
    { name: 'Gorgon', evidence: 'platinum blonde hair', cite: 'Bk5-pt2:2705' },
    { name: 'Jager', evidence: 'blonde curly mohawk; mohawk dyed platinum; mohawk LONGER later (visible growth)', cite: 'Bk4(1):1531,1686,1720,3047; Bk5(1):7037' },
    { name: 'Shinobi (Jaleel)', evidence: 'long blonde dreads, tied back; dreads hanging over his face', cite: 'Bk4(1):1538,1687,1721,1908' },
    { name: 'Jean (The Velveteen Nightmare)', evidence: 'wild dreadlocks standing straight up; colorful dreads', cite: 'Bk4(1):2221; Bk4-pt2:680,706' },
    { name: 'The Starry Knight', evidence: 'red hair (Vincent / Van Gogh)', cite: 'Bk4(1):2242' },
    { name: 'Big Cash', evidence: 'long hair and a goatee', cite: 'Bk5-pt2:2553' },
    { name: 'Razor', evidence: 'long blonde hair', cite: 'Bk5-pt2:27' },
    { name: 'The Guardian / Solari', evidence: 'afro (spirit construct of The Giant)', cite: 'Bk6-pt2:668' },
    { name: 'The Saint', evidence: 'slicked-back hair', cite: 'Bk5-pt2:5247' },
    { name: 'Edwin J. Kennedy', evidence: 'grey hair dyed jet black with a white streak; slicked back', cite: 'Bk5(1):7817,7916' },
    { name: 'Maime', evidence: 'blood poured from his hairline (a hairline exists)', cite: 'Bk5:952' },
    { name: 'General Vance', evidence: 'Hall Nighter hates the General\'s haircut (he has a haircut)', cite: 'Bk5-pt2:658' }
  ],
  canGrowBeard: [
    { name: 'Cain Elias', evidence: 'heavy beard (jaw muscles tensing beneath it)', cite: 'Bk3:14' },
    { name: 'Cody Callahan', evidence: 'full beard', cite: 'Bk6-pt2:2861' },
    { name: 'The Surrealist', evidence: 'thin mustache waxed to points; twirls his mustache', cite: 'Bk4(1):2264; Bk4-pt2:953,1592' },
    { name: 'Big Cash', evidence: 'goatee (with long hair)', cite: 'Bk5-pt2:2553' },
    { name: 'Triple X', evidence: 'handlebar mustache (with long wet hair)', cite: 'Bk5(1):8122' },
    { name: 'Edwin J. Kennedy', evidence: 'pencil-thin mustache (with dyed black hair)', cite: 'Bk5(1):7817' }
  ],
  neverGrowsScalp: [],
  neverGrowsBeard: [],
  baldNowNotIn86: [
    { name: 'Locomotive', evidence: 'a massive, bald man with a hairy chest', cite: 'Bk5-pt2:5247', rule: 'unknown — bald NOW, nature (by-nature vs shaved) not stated' },
    { name: 'Gunner', evidence: 'Bald, intense, holding a machine gun', cite: 'Bk5-pt2:5251', rule: 'unknown — bald NOW, nature not stated' },
    { name: 'Bill Dozer', evidence: '"that bald-headed, no-talent piece of trash"', cite: 'Bk6-pt2:1450', rule: 'unknown — bald NOW, nature not stated' }
  ],
  fightersInHand: [
    { name: 'finn_balor_2019', scalp: 'can-grow', beard: 'can-grow', evidence: 'M_Hair (short hair) + painted full beard + mustache in head_color.dds, eye-checked' },
    { name: 'big_cass', scalp: 'can-grow', beard: 'can-grow', evidence: 'M_Hair (short hair) + painted full beard + mustache + soul patch in head_color.dds, eye-checked' },
    { name: 'elias', scalp: 'can-grow', beard: 'can-grow', evidence: 'M_Hair (long hair, 134 hair joints) + painted full dark beard in head_color.dds, eye-checked' },
    { name: 'enzo_amore', scalp: 'can-grow', beard: 'can-grow', evidence: 'M_Hair (short hair, 287 hair joints) + painted full beard + mustache in head_color.dds, eye-checked' }
  ],
  maskedUnknownNote: 'Masked characters (Rey Fuego, El Toro de Oro, Sombra Negra — masks named in the Book 3 cast file; Bannon — steel mask, Bk4(1):38) have NO hair/beard description in the books: UNKNOWN both tracks. A mask hides the answer; do not guess from the mask.',
  ownerCalls: '70 scalp + 80 beard UNKNOWNs across the 86, plus Locomotive / Gunner / Bill Dozer (bald now, nature unknown). No NEVER-GROWS classification has book evidence — if the owner wants a character bald-by-nature, that is an owner decision, recorded via setBaldStartRule, not a book fact.'
};
function slugName(s) { return String(s || '').toLowerCase().replace(/[^a-z0-9]+/g, ' ').trim(); }
// Word-based name match: the query and the audit name match only when one
// is the other, or one appears as a whole-word phrase inside the other.
// (A bare substring match was wrong: the single letter 'z' matched
// 'Razor' because 'razor' contains the letter z.)
function nameMatches(querySlug, auditSlug) {
  if (querySlug === auditSlug) { return true; }
  var q = querySlug.split(' '), a = auditSlug.split(' ');
  function containsPhrase(longer, shorter) {
    if (shorter.length > longer.length) { return false; }
    for (var i = 0; i <= longer.length - shorter.length; i++) {
      var hit = true;
      for (var j = 0; j < shorter.length; j++) { if (longer[i + j] !== shorter[j]) { hit = false; break; } }
      if (hit) { return true; }
    }
    return false;
  }
  return containsPhrase(q, a) || containsPhrase(a, q);
}
function classifyBaldStart(personName) {
  var key = slugName(personName);
  if (!key) { return fail('classifyBaldStart needs a person name'); }
  var scalp = 'unknown', beard = 'unknown', scalpEv = null, beardEv = null;
  // The 4 fighter models in hand are can-grow on both tracks (verified
  // from their files, not from a book bio) — match them by fighter id.
  // Fighter evidence wins over a same-first-name book hit (e.g. the
  // wrestler Elias is not Cain Elias).
  var fighterMatched = false;
  BALD_START_AUDIT.fightersInHand.forEach(function (e) {
    if (slugName(e.name) === key) {
      fighterMatched = true;
      scalp = 'can-grow'; beard = 'can-grow';
      scalpEv = { name: e.name, evidence: e.evidence, cite: 'fighter model in hand' };
      beardEv = scalpEv;
    }
  });
  BALD_START_AUDIT.canGrowScalp.forEach(function (e) { if (!fighterMatched && nameMatches(key, slugName(e.name))) { scalp = 'can-grow'; scalpEv = e; } });
  BALD_START_AUDIT.canGrowBeard.forEach(function (e) { if (!fighterMatched && nameMatches(key, slugName(e.name))) { beard = 'can-grow'; beardEv = e; } });
  BALD_START_AUDIT.neverGrowsScalp.forEach(function (e) { if (slugName(e.name) === key) { scalp = 'never-grows'; scalpEv = e; } });
  BALD_START_AUDIT.neverGrowsBeard.forEach(function (e) { if (slugName(e.name) === key) { beard = 'never-grows'; beardEv = e; } });
  return { ok: true, person: personName, scalp: scalp, beard: beard,
    scalpEvidence: scalpEv, beardEvidence: beardEv,
    source: (scalpEv || beardEv)
      ? (fighterMatched ? 'Fighter model in hand — verified from files (see evidence citations)'
        : 'OTTR books — see evidence citations')
      : 'No hair/beard description in the books — UNKNOWN, owner call (see BALD_START_AUDIT.ownerCalls)' };
}
function baldStartCounts() {
  return { ok: true, totalBookNamed: 86,
    scalp: { canGrow: BALD_START_AUDIT.canGrowScalp.length, neverGrows: BALD_START_AUDIT.neverGrowsScalp.length,
      unknown: 86 - BALD_START_AUDIT.canGrowScalp.length - BALD_START_AUDIT.neverGrowsScalp.length },
    beard: { canGrow: BALD_START_AUDIT.canGrowBeard.length, neverGrows: BALD_START_AUDIT.neverGrowsBeard.length,
      unknown: 86 - BALD_START_AUDIT.canGrowBeard.length - BALD_START_AUDIT.neverGrowsBeard.length },
    fightersInHand: { total: 4, canGrowBoth: 4, neverGrows: 0, unknown: 0 },
    baldNowNotIn86: BALD_START_AUDIT.baldNowNotIn86.map(function (e) { return { name: e.name, rule: e.rule, cite: e.cite }; }),
    customDefault: 'can-grow both tracks; player picks never-grows at creation if the character is bald-by-nature',
    note: 'No NEVER-GROWS classification has book evidence. 70 scalp + 80 beard UNKNOWNs are owner calls, not guesses.' };
}
// Owner / player override: record a bald-start rule on a character.
// never-grows + existing hair is a refusal — shave first, then set it.
function setBaldStartRule(c, kind, rule, reason) {
  if (!c) { return fail('setBaldStartRule needs a character hair state'); }
  if (kind !== 'scalp' && kind !== 'beard' && kind !== 'both') { return fail("setBaldStartRule kind must be 'scalp', 'beard' or 'both'", { kind: kind }); }
  if (BALD_START_RULES.indexOf(rule) === -1) { return fail('unknown bald-start rule: ' + rule, { known: BALD_START_RULES.slice() }); }
  if (rule === 'never-grows') {
    if ((kind === 'scalp' || kind === 'both') && c.hairMm > 0) {
      return fail('cannot set scalp never-grows while hair is ' + c.hairMm + 'mm — shave the head first, then set the rule', { hairMm: c.hairMm });
    }
    if ((kind === 'beard' || kind === 'both') && c.beardMm > 0) {
      return fail('cannot set beard never-grows while beard is ' + c.beardMm + 'mm — shave the beard first, then set the rule', { beardMm: c.beardMm });
    }
  }
  if (!c.baldStart) { c.baldStart = { scalp: 'unknown', beard: 'unknown', source: 'no audit entry — owner call' }; }
  if (kind === 'scalp' || kind === 'both') { c.baldStart.scalp = rule; }
  if (kind === 'beard' || kind === 'both') { c.baldStart.beard = rule; }
  c.baldStart.source = 'owner/player override' + (reason ? ' — ' + reason : '');
  c.history.push({ type: 'bald-start-rule', day: c.day, kind: kind, rule: rule, reason: reason || null });
  return { ok: true, character: c, baldStart: clone(c.baldStart) };
}

// Lucha de apuestas booking rule (Bannon-defined threshold, labelled): a
// Hair vs Hair match should only be BOOKED when both men have hair worth
// losing. Threshold 3 mm (buzz) — below that there is nothing to cut.
// This is a booking check, NOT part of resolve: an already-bald loser still
// resolves as a ceremonial cut once the match is booked.
function checkHairVsHairBooking(a, b) {
  if (!a || !b) { return fail('checkHairVsHairBooking needs both wrestlers hair states'); }
  var MIN_WORTH_LOSING_MM = 3;
  if (a.hairMm < MIN_WORTH_LOSING_MM) {
    return fail('cannot book Hair vs Hair: ' + a.id + ' has only ' + a.hairMm + 'mm of hair — nothing worth losing (needs ' + MIN_WORTH_LOSING_MM + 'mm)', { wrestler: a.id, hairMm: a.hairMm, needsMm: MIN_WORTH_LOSING_MM, source: 'Bannon-defined lucha booking rule (threshold 3mm)' });
  }
  if (b.hairMm < MIN_WORTH_LOSING_MM) {
    return fail('cannot book Hair vs Hair: ' + b.id + ' has only ' + b.hairMm + 'mm of hair — nothing worth losing (needs ' + MIN_WORTH_LOSING_MM + 'mm)', { wrestler: b.id, hairMm: b.hairMm, needsMm: MIN_WORTH_LOSING_MM, source: 'Bannon-defined lucha booking rule (threshold 3mm)' });
  }
  return { ok: true, booked: true, participantA: a.id, participantB: b.id,
    note: 'Both wrestlers have hair worth losing (each >= 3mm). In-ring shaving ceremony after the match is still owed as a build step.' };
}
var HAIR_STYLES = [
  { id: 'bald',       name: 'Bald / shaved',  minMm: 0,   setMm: 0 },
  { id: 'buzz',       name: 'Buzz cut',       minMm: 3,   setMm: 3 },
  { id: 'crew',       name: 'Crew cut',       minMm: 10,  setMm: 10 },
  { id: 'short-crop', name: 'Short crop',     minMm: 15,  setMm: 15 },
  { id: 'medium',     name: 'Medium',         minMm: 60,  setMm: 60 },
  { id: 'long',       name: 'Long',           minMm: 150, setMm: 150 },
  { id: 'very-long',  name: 'Very long',      minMm: 300, setMm: 300 },
  { id: 'ponytail',   name: 'Ponytail',       minMm: 150, setMm: 150 },
  { id: 'mohawk',     name: 'Mohawk',         minMm: 60,  setMm: 60 },
  { id: 'topknot',    name: 'Topknot',        minMm: 150, setMm: 150 }
];
var BEARD_STYLES = [
  { id: 'clean-shaven', name: 'Clean-shaven', minMm: 0,  setMm: 0 },
  { id: 'stubble',      name: 'Stubble',      minMm: 1,  setMm: 1 },
  { id: 'soul-patch',   name: 'Soul patch',   minMm: 3,  setMm: 3 },
  { id: 'moustache-only', name: 'Moustache only', minMm: 5, setMm: 5 },
  { id: 'goatee',       name: 'Goatee',       minMm: 10, setMm: 10 },
  { id: 'short-beard',  name: 'Short beard',  minMm: 10, setMm: 10 },
  { id: 'mutton-chops', name: 'Mutton chops', minMm: 20, setMm: 20 },
  { id: 'full-beard',   name: 'Full beard',   minMm: 30, setMm: 30 },
  { id: 'long-beard',   name: 'Long beard',   minMm: 80, setMm: 80 },
  { id: 'very-long-beard', name: 'Very long beard', minMm: 150, setMm: 150 }
];
var DYE_COLORS = ['natural', 'black', 'brown', 'blonde', 'red', 'grey', 'white', 'blue', 'purple', 'green', 'pink'];
var BARBER_SOURCE = 'Bannon-original style/dye lists — no real source in hand supports them as 2K26 values; no barber prices in hand';

function findHairStyle(id) { for (var i = 0; i < HAIR_STYLES.length; i++) { if (HAIR_STYLES[i].id === id) { return HAIR_STYLES[i]; } } return null; }
function findBeardStyle(id) { for (var i = 0; i < BEARD_STYLES.length; i++) { if (BEARD_STYLES[i].id === id) { return BEARD_STYLES[i]; } } return null; }
function listHairStyles() { return { ok: true, count: HAIR_STYLES.length, styles: clone(HAIR_STYLES), source: BARBER_SOURCE }; }
function listBeardStyles() { return { ok: true, count: BEARD_STYLES.length, styles: clone(BEARD_STYLES), source: BARBER_SOURCE }; }
function listDyeColors() { return { ok: true, count: DYE_COLORS.length, colors: DYE_COLORS.slice(), source: BARBER_SOURCE }; }

// Banked days (RDR2 curve) needed to reach a length that is not itself a
// stage boundary: days to the first stage whose minMm covers the target.
function rdr2DaysToMm(kind, c, targetMm) {
  var ladder = kind === 'hair' ? HAIR_STAGES : BEARD_STAGES;
  var mm = kind === 'hair' ? c.hairMm : c.beardMm;
  if (mm >= targetMm) { return { days: 0, alreadyThere: true }; }
  var stage = null;
  ladder.forEach(function (s) { if (!stage && s.minMm >= targetMm) { stage = s; } });
  if (!stage) { stage = ladder[ladder.length - 1]; }
  var r = daysToStage(c, kind, stage.id);
  return { days: r.days, alreadyThere: false, stage: stage.id, tonicRequired: !!r.tonicRequired };
}

function cutHair(c, styleId) {
  if (!c) { return fail('cutHair needs a character hair state'); }
  var st = findHairStyle(styleId);
  if (!st) { return fail('unknown hair style: ' + styleId, { known: HAIR_STYLES.map(function (s) { return s.id; }) }); }
  if (c.hairMm < st.minMm) {
    var wait = rdr2DaysToMm('hair', c, st.minMm);
    return fail('too short for ' + styleId + ': has ' + c.hairMm + 'mm, needs ' + st.minMm + 'mm — bank ' +
      wait.days + ' more days, then apply fades (RDR2 curve; ' + wait.stage + ' stage)',
      { hairMm: c.hairMm, needsMm: st.minMm, daysToGrow: wait.days });
  }
  if (st.setMm > c.hairMm) { return fail('cannot cut UP to ' + styleId + ' (' + st.setMm + 'mm) from ' + c.hairMm + 'mm — grow first', { hairMm: c.hairMm, setMm: st.setMm }); }
  var before = c.hairMm;
  c.hairMm = st.setMm; c.hairStyleId = styleId;
  // Witcher freeze rule (§2c): picking a NAMED look locks that track.
  // Length cuts (buzz / crew / short / medium / long) do not freeze.
  // This is the single freeze event — cutHair below must NOT push a second.
  if (FREEZE_HAIR_STYLES.indexOf(styleId) !== -1) { freezeGrowth(c, 'hair'); }
  // A cut restarts the clock for that track: days banked at the old length
  // do not carry over to regrowth from the cut length.
  c.pendingHairDays = 0;
  // (freezeGrowth above, from the concurrent lane, already set the flag
  // and pushed the single 'growth-frozen' event — do not push a second.)
  c.history.push({ type: 'haircut', day: c.day, style: styleId, fromMm: before, toMm: st.setMm,
    growthFrozen: !!c.growthFrozenHair });
  return { ok: true, character: c, style: styleId, fromMm: before, toMm: st.setMm, hairStage: stageForHair(c.hairMm).id,
    growthFrozenHair: !!c.growthFrozenHair,
    note: FREEZE_HAIR_STYLES.indexOf(styleId) !== -1
      ? 'Named look picked — hair growth is FROZEN (Witcher rule). Clean-shave or letItGrow restarts it.'
      : 'Length cut — growth continues from ' + st.setMm + 'mm.' };
}

function trimBeard(c, styleId) {
  if (!c) { return fail('trimBeard needs a character hair state'); }
  var st = findBeardStyle(styleId);
  if (!st) { return fail('unknown beard style: ' + styleId, { known: BEARD_STYLES.map(function (s) { return s.id; }) }); }
  if (c.beardMm < st.minMm) {
    var waitB = rdr2DaysToMm('beard', c, st.minMm);
    return fail('too short for ' + styleId + ': has ' + c.beardMm + 'mm, needs ' + st.minMm + 'mm — bank ' +
      waitB.days + ' more days, then apply fades (RDR2 curve; ' + waitB.stage + ' stage)',
      { beardMm: c.beardMm, needsMm: st.minMm, daysToGrow: waitB.days });
  }
  if (st.setMm > c.beardMm) { return fail('cannot trim UP to ' + styleId + ' (' + st.setMm + 'mm) from ' + c.beardMm + 'mm — grow first', { beardMm: c.beardMm, setMm: st.setMm }); }
  var before = c.beardMm;
  c.beardMm = st.setMm; c.beardStyleId = styleId;
  // Witcher freeze rule (§2c): picking a NAMED beard look locks the beard.
  // This is the single freeze event — trimBeard below must NOT push a second.
  if (FREEZE_BEARD_STYLES.indexOf(styleId) !== -1) { freezeGrowth(c, 'beard'); }
  c.pendingBeardDays = 0;
  // Whole-beard trim syncs all three RDR2 zones to the new length.
  c.beardZones = { mustacheMm: st.setMm, chinMm: st.setMm, sideburnsMm: st.setMm };
  // Witcher freeze rule (§2c): a clean shave RESTARTS growth (unfreezes).
  // (freezeGrowth above, from the concurrent lane, already set the flag
  // and pushed the single 'growth-frozen' event for named styles — do not
  // push a second.)
  if (styleId === 'clean-shaven') { c.growthFrozenBeard = false; }
  c.history.push({ type: 'beard-trim', day: c.day, style: styleId, fromMm: before, toMm: st.setMm,
    growthFrozen: !!c.growthFrozenBeard });
  return { ok: true, character: c, style: styleId, fromMm: before, toMm: st.setMm, beardStage: stageForBeard(c.beardMm).id,
    beardZones: clone(c.beardZones), growthFrozenBeard: !!c.growthFrozenBeard,
    note: styleId === 'clean-shaven'
      ? 'Clean shave — beard growth RESTARTED (Witcher rule).'
      : (FREEZE_BEARD_STYLES.indexOf(styleId) !== -1
        ? 'Named look picked — beard growth is FROZEN (Witcher rule). Clean-shave or letItGrow restarts it.'
        : 'Length trim — growth continues from ' + st.setMm + 'mm.') };
}

function shaveBeard(c) {
  if (!c) { return fail('shaveBeard needs a character hair state'); }
  var before = c.beardMm;
  c.beardMm = 0; c.beardStyleId = 'clean-shaven';
  c.pendingBeardDays = 0;
  // A clean shave restarts growth (Witcher rule §2c): the freeze lifts.
  c.growthFrozenBeard = false;
  c.beardZones = { mustacheMm: 0, chinMm: 0, sideburnsMm: 0 };
  c.growthFrozenBeard = false; // clean shave restarts growth (Witcher rule)
  c.history.push({ type: 'shave-beard', day: c.day, fromMm: before, toMm: 0 });
  return { ok: true, character: c, fromMm: before, toMm: 0, beardStage: 'clean-shaven',
    beardZones: clone(c.beardZones), growthFrozenBeard: false };
}
function shaveHead(c) {
  if (!c) { return fail('shaveHead needs a character hair state'); }
  var before = c.hairMm;
  c.hairMm = 0; c.hairStyleId = 'bald';
  c.pendingHairDays = 0;
  // A clean shave restarts growth (Witcher rule §2c): the freeze lifts.
  c.growthFrozenHair = false;
  c.growthFrozenHair = false; // clean shave restarts growth (Witcher rule)
  c.history.push({ type: 'shave-head', day: c.day, fromMm: before, toMm: 0 });
  return { ok: true, character: c, fromMm: before, toMm: 0, hairStage: 'bald', growthFrozenHair: false };
}
function dyeHair(c, color) {
  if (!c) { return fail('dyeHair needs a character hair state'); }
  if (DYE_COLORS.indexOf(color) === -1 || color === 'natural') {
    return fail("dyeHair needs a dye color (not 'natural' — use removeDye to go back to natural)", { color: color, known: DYE_COLORS.slice() });
  }
  var before = c.hairColor;
  c.hairColor = color;
  c.history.push({ type: 'dye-hair', day: c.day, from: before, to: color });
  return { ok: true, character: c, from: before, to: color, source: BARBER_SOURCE };
}
function dyeBeard(c, color) {
  if (!c) { return fail('dyeBeard needs a character hair state'); }
  if (DYE_COLORS.indexOf(color) === -1 || color === 'natural') {
    return fail("dyeBeard needs a dye color (not 'natural' — use removeDye to go back to natural)", { color: color, known: DYE_COLORS.slice() });
  }
  var before = c.beardColor;
  c.beardColor = color;
  c.history.push({ type: 'dye-beard', day: c.day, from: before, to: color });
  return { ok: true, character: c, from: before, to: color, source: BARBER_SOURCE };
}
function removeDye(c) {
  if (!c) { return fail('removeDye needs a character hair state'); }
  var beforeHair = c.hairColor, beforeBeard = c.beardColor;
  c.hairColor = c.naturalColor; c.beardColor = c.naturalColor;
  c.history.push({ type: 'remove-dye', day: c.day, hairFrom: beforeHair, beardFrom: beforeBeard, to: c.naturalColor });
  return { ok: true, character: c, hairFrom: beforeHair, beardFrom: beforeBeard, to: c.naturalColor };
}

// One barber visit, validate-first: if any requested op is impossible
// (e.g. hair too short for the style), NOTHING is applied.
function barberVisit(c, ops) {
  if (!c) { return fail('barberVisit needs a character hair state'); }
  ops = ops || {};
  var probe = clone(c);
  var applied = [];
  var steps = [];
  if (ops.hairStyleId) { steps.push(['hair', ops.hairStyleId]); }
  if (ops.beardStyleId) { steps.push(['beard', ops.beardStyleId]); }
  if (ops.dyeHair) { steps.push(['dyeHair', ops.dyeHair]); }
  if (ops.dyeBeard) { steps.push(['dyeBeard', ops.dyeBeard]); }
  if (ops.shaveBeard) { steps.push(['shaveBeard', true]); }
  if (ops.shaveHead) { steps.push(['shaveHead', true]); }
  if (ops.removeDye) { steps.push(['removeDye', true]); }
  if (steps.length === 0) { return fail('barberVisit needs at least one operation', { ops: ops }); }
  for (var i = 0; i < steps.length; i++) {
    var kind = steps[i][0], arg = steps[i][1], r;
    if (kind === 'hair') { r = cutHair(probe, arg); }
    else if (kind === 'beard') { r = trimBeard(probe, arg); }
    else if (kind === 'dyeHair') { r = dyeHair(probe, arg); }
    else if (kind === 'dyeBeard') { r = dyeBeard(probe, arg); }
    else if (kind === 'shaveBeard') { r = shaveBeard(probe); }
    else if (kind === 'shaveHead') { r = shaveHead(probe); }
    else { r = removeDye(probe); }
    if (!r.ok) { return fail('barberVisit refused at step ' + (i + 1) + ' (' + kind + '): ' + r.reason + ' — nothing applied', { step: kind, reason: r.reason }); }
    applied.push(kind + (arg === true ? '' : ':' + arg));
  }
  // All steps validated on the probe: replay onto the real state.
  var real = clone(probe);
  Object.keys(real).forEach(function (k) { c[k] = real[k]; });
  return { ok: true, character: c, applied: applied, hairMm: c.hairMm, beardMm: c.beardMm,
    hairStyleId: c.hairStyleId, beardStyleId: c.beardStyleId, hairColor: c.hairColor };
}

// ---------------------------------------------------------------------------
// 3. ATTIRE SLOTS — 2K26 structure as base, extended to almost infinite.
// ---------------------------------------------------------------------------
// 2K26 base count: VERIFIED by the research lane (bannon-hair-growth-
// research.md §3) — 200 CAS slots, 2,000 image slots, TWO attire slots per
// superstar (in-ring + entrance look). The per-superstar base is therefore
// 2, not null. The 200 CAS slots are a separate number (total created-
// superstar slots), recorded alongside and never conflated with the 2.
var ATTIRE = {
  baseSlotCount2K26: 2,
  baseStatus: 'VERIFIED (research lane): two attire slots per superstar — in-ring + entrance look',
  casSlotsTotal2K26: 200,
  casSlotsStatus: 'VERIFIED (research lane): 200 CAS slots total (doubled from 100 in 2K25)',
  imageSlots2K26: 2000,
  layers2K26: { attireLayers: 60, headBodyLayers: 40 },
  layersNote: 'Hair is a head/body-layer part, NOT an attire-layer part — changing attire never changes hair (research lane).',
  extensionCap: 10000,
  extensionCapSource: 'Bannon-defined practical cap (memory bound, not a game limit)',
  kinds: ['ring', 'entrance', 'street', 'casual', 'championship', 'special']
};
function getAttireBase() {
  return { ok: true, baseSlotCount2K26: ATTIRE.baseSlotCount2K26, baseStatus: ATTIRE.baseStatus,
    casSlotsTotal2K26: ATTIRE.casSlotsTotal2K26, casSlotsStatus: ATTIRE.casSlotsStatus,
    imageSlots2K26: ATTIRE.imageSlots2K26, layers2K26: clone(ATTIRE.layers2K26), layersNote: ATTIRE.layersNote,
    extensionCap: ATTIRE.extensionCap, extensionCapSource: ATTIRE.extensionCapSource, kinds: ATTIRE.kinds.slice() };
}
function createAttireWardrobe(characterId) {
  if (!characterId) { return fail('createAttireWardrobe needs a characterId'); }
  return { ok: true, wardrobe: { characterId: characterId, slots: [], activeSlotId: null,
    baseSlotCount2K26: ATTIRE.baseSlotCount2K26, nextSlot: 1 } };
}
function addAttireSlot(w, opts) {
  if (!w || !w.slots) { return fail('addAttireSlot needs a wardrobe from createAttireWardrobe'); }
  opts = opts || {};
  if (w.slots.length >= ATTIRE.extensionCap) {
    return fail('attire slot cap reached (' + ATTIRE.extensionCap + ' per character, Bannon-defined practical cap)', { count: w.slots.length });
  }
  var kind = opts.kind || 'ring';
  if (ATTIRE.kinds.indexOf(kind) === -1) { return fail('unknown attire kind: ' + kind, { known: ATTIRE.kinds.slice() }); }
  // A slot may pin a hair/beard style + dye (the LOOK for that attire).
  // Length is NOT stored per slot: length is the character's live growth
  // state, so a pinned style is locked until the hair has regrown to it
  // (see resolveAttireLook). Null = "whatever the character looks like now".
  if (opts.hairStyleId && !findHairStyle(opts.hairStyleId)) { return fail('unknown hairStyleId: ' + opts.hairStyleId); }
  if (opts.beardStyleId && !findBeardStyle(opts.beardStyleId)) { return fail('unknown beardStyleId: ' + opts.beardStyleId); }
  if (opts.hairColor && DYE_COLORS.indexOf(opts.hairColor) === -1) { return fail('unknown hairColor: ' + opts.hairColor); }
  var slot = { id: 'attire-' + w.nextSlot, index: w.slots.length,
    origin: 'bannon-extension', name: opts.name || ('Attire ' + w.nextSlot), kind: kind,
    hairStyleId: opts.hairStyleId || null, beardStyleId: opts.beardStyleId || null,
    hairColor: opts.hairColor || null, notes: opts.notes || null };
  w.nextSlot += 1;
  w.slots.push(slot);
  if (!w.activeSlotId) { w.activeSlotId = slot.id; }
  return { ok: true, wardrobe: w, slot: clone(slot), count: w.slots.length };
}
function findSlot(w, slotId) {
  for (var i = 0; i < w.slots.length; i++) { if (w.slots[i].id === slotId) { return w.slots[i]; } }
  return null;
}
function renameAttireSlot(w, slotId, name) {
  if (!w || !w.slots) { return fail('renameAttireSlot needs a wardrobe'); }
  var s = findSlot(w, slotId);
  if (!s) { return fail('unknown attire slot: ' + slotId); }
  if (!name || typeof name !== 'string') { return fail('renameAttireSlot needs a non-empty name'); }
  s.name = name;
  return { ok: true, wardrobe: w, slot: clone(s) };
}
function duplicateAttireSlot(w, slotId) {
  if (!w || !w.slots) { return fail('duplicateAttireSlot needs a wardrobe'); }
  var s = findSlot(w, slotId);
  if (!s) { return fail('unknown attire slot: ' + slotId); }
  return addAttireSlot(w, { name: s.name + ' (copy)', kind: s.kind, hairStyleId: s.hairStyleId,
    beardStyleId: s.beardStyleId, hairColor: s.hairColor, notes: s.notes });
}
function deleteAttireSlot(w, slotId) {
  if (!w || !w.slots) { return fail('deleteAttireSlot needs a wardrobe'); }
  var idx = -1;
  w.slots.forEach(function (s, i) { if (s.id === slotId) { idx = i; } });
  if (idx === -1) { return fail('unknown attire slot: ' + slotId); }
  var removed = w.slots.splice(idx, 1)[0];
  w.slots.forEach(function (s, i) { s.index = i; });
  if (w.activeSlotId === slotId) { w.activeSlotId = w.slots.length ? w.slots[0].id : null; }
  return { ok: true, wardrobe: w, removed: clone(removed), count: w.slots.length, activeSlotId: w.activeSlotId };
}
function setActiveAttireSlot(w, slotId) {
  if (!w || !w.slots) { return fail('setActiveAttireSlot needs a wardrobe'); }
  if (!findSlot(w, slotId)) { return fail('unknown attire slot: ' + slotId); }
  w.activeSlotId = slotId;
  return { ok: true, wardrobe: w, activeSlotId: slotId };
}
function getActiveAttireSlot(w) {
  if (!w || !w.slots) { return fail('getActiveAttireSlot needs a wardrobe'); }
  if (!w.activeSlotId) { return { ok: true, wardrobe: w, slot: null, count: w.slots.length }; }
  return { ok: true, wardrobe: w, slot: clone(findSlot(w, w.activeSlotId)), count: w.slots.length };
}
function listAttireSlots(w) {
  if (!w || !w.slots) { return fail('listAttireSlots needs a wardrobe'); }
  return { ok: true, characterId: w.characterId, count: w.slots.length, activeSlotId: w.activeSlotId,
    baseSlotCount2K26: w.baseSlotCount2K26, slots: clone(w.slots) };
}
// Call once the real 2K26 attire-slot count is verified from the files:
// the first n slots become the 2K26 base, everything after stays extension.
function setBaseSlotCount(w, n) {
  if (!w || !w.slots) { return fail('setBaseSlotCount needs a wardrobe'); }
  if (!isInt(n) || n < 0 || n > ATTIRE.extensionCap) {
    return fail('base slot count must be an integer 0-' + ATTIRE.extensionCap, { n: n });
  }
  if (n > w.slots.length) {
    return fail('cannot label ' + n + ' base slots: wardrobe only has ' + w.slots.length + ' slots — add slots first, then re-label', { n: n, count: w.slots.length });
  }
  w.baseSlotCount2K26 = n;
  var relabelled = 0;
  w.slots.forEach(function (s, i) {
    if (i < n && s.origin !== '2k26-base') { s.origin = '2k26-base'; relabelled += 1; }
    if (i >= n && s.origin === '2k26-base') { s.origin = 'bannon-extension'; }
  });
  return { ok: true, wardrobe: w, baseSlotCount2K26: n, relabelled: relabelled,
    baseSlots: n, extensionSlots: w.slots.length - n };
}
// Resolve what a character actually looks like in a slot, given live growth.
// A pinned style the hair has not regrown to yet is LOCKED, not faked.
function resolveAttireLook(w, c, slotId) {
  if (!w || !w.slots) { return fail('resolveAttireLook needs a wardrobe'); }
  if (!c) { return fail('resolveAttireLook needs a character hair state'); }
  var s = findSlot(w, slotId || w.activeSlotId);
  if (!s) { return fail('unknown attire slot: ' + (slotId || w.activeSlotId)); }
  var hairLocked = null, beardLocked = null;
  if (s.hairStyleId) {
    var hs = findHairStyle(s.hairStyleId);
    if (c.hairMm < hs.minMm) {
      hairLocked = { style: s.hairStyleId, needsMm: hs.minMm, hasMm: c.hairMm,
        daysToGrow: rdr2DaysToMm('hair', c, hs.minMm).days };
    }
  }
  if (s.beardStyleId) {
    var bs = findBeardStyle(s.beardStyleId);
    if (c.beardMm < bs.minMm) {
      beardLocked = { style: s.beardStyleId, needsMm: bs.minMm, hasMm: c.beardMm,
        daysToGrow: rdr2DaysToMm('beard', c, bs.minMm).days };
    }
  }
  return { ok: true, slot: clone(s),
    hairStyleId: hairLocked ? c.hairStyleId : (s.hairStyleId || c.hairStyleId),
    beardStyleId: beardLocked ? c.beardStyleId : (s.beardStyleId || c.beardStyleId),
    hairColor: s.hairColor || c.hairColor,
    hairLocked: hairLocked, beardLocked: beardLocked,
    available: !hairLocked && !beardLocked,
    fallbackNote: (hairLocked || beardLocked) ? 'Pinned style locked until regrowth — showing current live hair, not the pinned style' : null };
}

// ---------------------------------------------------------------------------
// 4. HAIR VS HAIR MATCH
// ---------------------------------------------------------------------------
// BANNON-DEFINED default rules — no 2K26 Hair vs Hair rule values are in
// hand. Stipulation: loser is shaved BALD (scalp only, 0 mm). The beard is
// untouched — a Hair vs Hair cut is a scalp cut, and cutting the beard too
// would be a different stipulation.
var HAIR_VS_HAIR_RULES = {
  winBy: ['pinfall', 'submission'],
  countOut: true, disqualification: true,
  stipulation: 'Loser shaved bald (scalp to 0 mm, style bald). Beard untouched.',
  source: 'Bannon-defined default rules — no 2K26 Hair vs Hair rule values in hand'
};
function listHairVsHairRules() { return { ok: true, rules: clone(HAIR_VS_HAIR_RULES) }; }

function createHairVsHairMatch(opts) {
  opts = opts || {};
  if (!opts.participantA || !opts.participantB) {
    return fail('createHairVsHairMatch needs participantA and participantB (character ids)');
  }
  if (opts.participantA === opts.participantB) {
    return fail('Hair vs Hair needs two different participants', { participantA: opts.participantA });
  }
  var m = { id: opts.id || ('hvh-' + Date.now()),
    participantA: opts.participantA, participantB: opts.participantB,
    event: opts.event || null, show: opts.show || null, mode: opts.mode || null,
    status: 'scheduled', rules: clone(HAIR_VS_HAIR_RULES), result: null, day: opts.day === undefined ? null : opts.day };
  return { ok: true, match: m };
}

// charactersById: {id: characterHairState}. Mutates the loser's state
// (cut) and both histories. Persistence is the caller's / session's job:
// call resolveHairVsHairInMode to have the mode decide whether it sticks.
function resolveHairVsHair(match, winnerId, loserId, charactersById) {
  if (!match) { return fail('resolveHairVsHair needs a match'); }
  if (match.status !== 'scheduled') {
    return fail('match already ' + match.status + ' — a Hair vs Hair match resolves once', { status: match.status });
  }
  var parts = [match.participantA, match.participantB];
  if (parts.indexOf(winnerId) === -1) { return fail('winner is not a participant in this match', { winnerId: winnerId, participants: parts }); }
  if (parts.indexOf(loserId) === -1) { return fail('loser is not a participant in this match', { loserId: loserId, participants: parts }); }
  if (winnerId === loserId) { return fail('winner and loser must be different wrestlers'); }
  if (!charactersById || !charactersById[loserId] || !charactersById[winnerId]) {
    return fail('resolveHairVsHair needs both wrestlers hair states in charactersById', { winnerId: winnerId, loserId: loserId });
  }
  var loser = charactersById[loserId], winner = charactersById[winnerId];
  var beforeHairMm = loser.hairMm, beforeStyle = loser.hairStyleId, beforeBeardMm = loser.beardMm;
  var alreadyBald = loser.hairMm === 0;
  loser.hairMm = 0; loser.hairStyleId = 'bald';
  loser.pendingHairDays = 0;
  // The head is shaved to the skin, so a Witcher freeze on the old style lifts.
  loser.growthFrozenHair = false;
  loser.history.push({ type: 'hair-vs-hair-loss', day: loser.day, matchId: match.id,
    winner: winnerId, fromMm: beforeHairMm, toMm: 0, alreadyBald: alreadyBald });
  winner.history.push({ type: 'hair-vs-hair-win', day: winner.day, matchId: match.id, loser: loserId });
  match.status = 'resolved';
  match.result = { winnerId: winnerId, loserId: loserId, cut: 'scalp to 0 mm (bald)',
    cutApplied: !alreadyBald, alreadyBald: alreadyBald,
    beardUntouched: true, loserBeardMmAfter: loser.beardMm };
  var regrow = regrowthTable(0, 0);
  return { ok: true, match: match,
    loser: { id: loserId, beforeHairMm: beforeHairMm, beforeStyle: beforeStyle, afterHairMm: 0,
      afterStyle: 'bald', beardMmUnchanged: beforeBeardMm, cutApplied: !alreadyBald,
      alreadyBaldNote: alreadyBald ? 'Loser was already bald — ceremonial cut, no length lost' : null },
    winner: { id: winnerId, hairMmUnchanged: winner.hairMm },
    regrowthDaysFromBald: regrow.hairDaysFromMm,
    regrowthNote: 'Loser regrows on the RDR2 curve: buzz in 2 days, short in 4, medium in 8, long in 16, very-long in 28 (one stage-step per fade).' };
}
function listHairVsHairHistory(c) {
  if (!c) { return fail('listHairVsHairHistory needs a character hair state'); }
  var evs = c.history.filter(function (h) { return h.type === 'hair-vs-hair-loss' || h.type === 'hair-vs-hair-win'; });
  return { ok: true, id: c.id, count: evs.length, events: clone(evs) };
}

// In-ring shaving ceremony — the lucha de apuestas payoff after the match.
// Runs AFTER resolveHairVsHair (match must be 'resolved' and the loser
// already bald). Steps are BANNON-DEFINED (no 2K26 ceremony script is in
// hand); the shape is the lucha tradition: stool centre-ring, winner
// cuts the first lock, barber finishes, loser shows the bald head.
// A ceremony does not change any length (the cut already happened) — it
// is the presentation, and it records the event in both histories.
var SHAVING_CEREMONY_STEPS = [
  'winner enters the ring with the clippers, loser seated on a stool centre-ring',
  'winner cuts the first lock (crowd pop)',
  'barber finishes the shave to the skin',
  'loser stands and shows the bald head to the crowd and hard camera',
  'regrowth clock starts — loser regrows on the RDR2 curve (buzz 2d, short 4d, medium 8d, long 16d, very-long 28d)'
];
function shavingCeremony(match, winnerId, loserId, charactersById) {
  if (!match) { return fail('shavingCeremony needs a match'); }
  if (match.status !== 'resolved') {
    return fail('shaving ceremony needs a resolved Hair vs Hair match (status is ' + match.status + ') — resolve the match first', { status: match.status });
  }
  if (match.ceremonyDone) {
    return fail('shaving ceremony already performed for match ' + match.id + ' — a ceremony happens once', { matchId: match.id });
  }
  if (!charactersById || !charactersById[loserId] || !charactersById[winnerId]) {
    return fail('shavingCeremony needs both wrestlers hair states in charactersById', { winnerId: winnerId, loserId: loserId });
  }
  var loser = charactersById[loserId], winner = charactersById[winnerId];
  if (loser.hairMm !== 0) {
    return fail('shaving ceremony needs a bald loser — ' + loserId + ' still has ' + loser.hairMm + 'mm of hair (resolveHairVsHair must run first)', { loserId: loserId, hairMm: loser.hairMm });
  }
  loser.history.push({ type: 'hair-vs-hair-ceremony', day: loser.day, matchId: match.id, winner: winnerId, steps: SHAVING_CEREMONY_STEPS.slice() });
  winner.history.push({ type: 'hair-vs-hair-ceremony-win', day: winner.day, matchId: match.id, loser: loserId });
  match.ceremonyDone = true;
  return { ok: true, matchId: match.id, winnerId: winnerId, loserId: loserId,
    steps: SHAVING_CEREMONY_STEPS.slice(), durationMin: 3, durationSource: 'Bannon-defined (lucha ceremony pacing)',
    loserHairMm: 0, note: 'Ceremony complete — loser is bald on camera, regrowth clock already running from 0mm.' };
}

// ---------------------------------------------------------------------------
// 5. MODE RULES — persistence.
// Story / Career / Universe: growth and cuts PERSIST. A cut changes the
// character going forward (the save is written immediately).
// Exhibition: same fun, but it does NOT stick. Changes live only in a
// session overlay and are discarded by endSession; the durable save is
// never touched. A Hair vs Hair cut in Exhibition is forgotten when the
// session ends — the loser walks out with their hair back.
// ---------------------------------------------------------------------------
var MODES = {
  persistent: ['story', 'career', 'universe'],
  sessionOnly: ['exhibition']
};
function isPersistentMode(mode) { return MODES.persistent.indexOf(mode) !== -1; }
function isSessionOnlyMode(mode) { return MODES.sessionOnly.indexOf(mode) !== -1; }
function listModes() {
  return { ok: true,
    persistent: MODES.persistent.slice(), persistentRule: 'Growth and cuts PERSIST — written to the durable save immediately; a cut changes the character going forward.',
    sessionOnly: MODES.sessionOnly.slice(), sessionOnlyRule: 'Growth and cuts do NOT stick — session overlay only, discarded by endSession; the durable save is never touched.',
    source: 'Owner order 2026-11-22 (mode persistence distinction)' };
}
function createModeSession(mode, opts) {
  opts = opts || {};
  if (!mode || (MODES.persistent.indexOf(mode) === -1 && MODES.sessionOnly.indexOf(mode) === -1)) {
    return fail('unknown mode: ' + mode, { knownPersistent: MODES.persistent.slice(), knownSessionOnly: MODES.sessionOnly.slice() });
  }
  var s = { mode: mode, persistent: isPersistentMode(mode),
    committed: {}, overlay: {}, log: [], label: opts.label || null };
  return { ok: true, session: s };
}
function registerCharacter(session, character) {
  if (!session || !session.committed) { return fail('registerCharacter needs a mode session'); }
  if (!character || !character.id) { return fail('registerCharacter needs a character hair state with an id'); }
  var v = validateHairState(character);
  if (!v.ok) { return v; }
  session.committed[character.id] = clone(character);
  return { ok: true, session: session, id: character.id, persistent: session.persistent };
}
// Current view: overlay wins over committed (exhibition changes shadow the save).
function getHair(session, characterId) {
  if (!session || !session.committed) { return fail('getHair needs a mode session'); }
  var c = session.overlay[characterId] || session.committed[characterId];
  if (!c) { return fail('character not registered in this session: ' + characterId, { characterId: characterId }); }
  return { ok: true, character: clone(c), fromOverlay: !!session.overlay[characterId], persistent: session.persistent };
}
// Apply a hair change through the mode gate. changeFn receives a clone of
// the current view and must return {ok:true, character: mutatedClone} (the
// brick functions above already return that shape — pass them directly, e.g.
// (c) => R.cutHair(c, 'buzz')). Persistent modes write to committed;
// exhibition writes to overlay only.
function applyHairChange(session, characterId, changeFn, label) {
  if (!session || !session.committed) { return fail('applyHairChange needs a mode session'); }
  if (typeof changeFn !== 'function') { return fail('applyHairChange needs a change function'); }
  var cur = getHair(session, characterId);
  if (!cur.ok) { return cur; }
  var r;
  try { r = changeFn(clone(cur.character)); } catch (e) { return fail('change function threw: ' + e.message); }
  if (!r || !r.ok || !r.character) { return r && !r.ok ? r : fail('change function must return {ok:true, character}'); }
  var v = validateHairState(r.character);
  if (!v.ok) { return v; }
  if (session.persistent) { session.committed[characterId] = clone(r.character); }
  else { session.overlay[characterId] = clone(r.character); }
  session.log.push({ mode: session.mode, persistent: session.persistent, characterId: characterId,
    action: label || 'hair change', day: r.character.day });
  return { ok: true, session: session, character: clone(r.character),
    persisted: session.persistent, storedIn: session.persistent ? 'committed (durable save)' : 'overlay (session only — discarded by endSession)' };
}
function advanceTime(session, characterId, days) {
  return applyHairChange(session, characterId, function (c) { return advanceDays(c, days); }, 'advance ' + days + ' days');
}
// Apply one screen fade through the mode gate: banks nothing, spends one
// stage-step if enough days are banked. Persistent modes commit the step;
// exhibition keeps it in the overlay (reverted by endSession).
function applyFadeInMode(session, characterId, fadeKind) {
  return applyHairChange(session, characterId, function (c) { return applyFade(c, fadeKind); }, 'fade: ' + fadeKind);
}
// Shaving ceremony through the mode gate (same persistence as the cut).
function shavingCeremonyInMode(session, match, winnerId, loserId) {
  if (!session || !session.committed) { return fail('shavingCeremonyInMode needs a mode session'); }
  var loserView = getHair(session, loserId);
  if (!loserView.ok) { return loserView; }
  var winnerView = getHair(session, winnerId);
  if (!winnerView.ok) { return winnerView; }
  var chars = {};
  chars[loserId] = clone(loserView.character);
  chars[winnerId] = clone(winnerView.character);
  var r = shavingCeremony(match, winnerId, loserId, chars);
  if (!r.ok) { return r; }
  if (session.persistent) {
    session.committed[loserId] = clone(chars[loserId]);
    session.committed[winnerId] = clone(chars[winnerId]);
  } else {
    session.overlay[loserId] = clone(chars[loserId]);
    session.overlay[winnerId] = clone(chars[winnerId]);
  }
  session.log.push({ mode: session.mode, persistent: session.persistent, characterId: loserId,
    action: 'hair-vs-hair ceremony (match ' + match.id + ')', day: chars[loserId].day });
  return { ok: true, session: session, matchId: r.matchId, winnerId: r.winnerId, loserId: r.loserId,
    steps: r.steps, durationMin: r.durationMin,
    persisted: session.persistent, storedIn: session.persistent ? 'committed (durable save)' : 'overlay (session only — discarded by endSession)' };
}
function resolveHairVsHairInMode(session, match, winnerId, loserId) {
  if (!session || !session.committed) { return fail('resolveHairVsHairInMode needs a mode session'); }
  var loserView = getHair(session, loserId);
  if (!loserView.ok) { return loserView; }
  var winnerView = getHair(session, winnerId);
  if (!winnerView.ok) { return winnerView; }
  var chars = {};
  chars[loserId] = clone(loserView.character);
  chars[winnerId] = clone(winnerView.character);
  var r = resolveHairVsHair(match, winnerId, loserId, chars);
  if (!r.ok) { return r; }
  if (session.persistent) {
    session.committed[loserId] = clone(chars[loserId]);
    session.committed[winnerId] = clone(chars[winnerId]);
  } else {
    session.overlay[loserId] = clone(chars[loserId]);
    session.overlay[winnerId] = clone(chars[winnerId]);
  }
  session.log.push({ mode: session.mode, persistent: session.persistent, characterId: loserId,
    action: 'hair-vs-hair loss vs ' + winnerId + ' (match ' + match.id + ')', day: chars[loserId].day });
  return { ok: true, session: session, match: r.match, loser: r.loser, winner: r.winner,
    regrowthDaysFromBald: r.regrowthDaysFromBald, regrowthNote: r.regrowthNote,
    persisted: session.persistent, storedIn: session.persistent ? 'committed (durable save) — the cut changes the character going forward' : 'overlay (session only — forgotten when the session ends)' };
}
function endSession(session) {
  if (!session || !session.committed) { return fail('endSession needs a mode session'); }
  if (session.persistent) {
    return { ok: true, session: session, mode: session.mode, persistent: true, discarded: [],
      note: 'Persistent mode — nothing discarded; every change was already committed to the durable save.' };
  }
  var discarded = Object.keys(session.overlay);
  session.overlay = {};
  return { ok: true, session: session, mode: session.mode, persistent: false, discarded: discarded,
    committedUnchanged: true,
    note: 'Exhibition session ended — ' + discarded.length + ' character(s) reverted to their durable-save hair. Nothing from this session stuck.' };
}
function sessionSummary(session) {
  if (!session || !session.committed) { return fail('sessionSummary needs a mode session'); }
  return { ok: true, mode: session.mode, persistent: session.persistent,
    committedCharacters: Object.keys(session.committed).length,
    overlayCharacters: Object.keys(session.overlay).length,
    logEvents: session.log.length };
}

// ---------------------------------------------------------------------------
// What is NOT in hand (refusals, not inventions)
// ---------------------------------------------------------------------------
function missing() {
  return {
    researchLane: 'Growth ladder is the Bannon-defined Witcher/RDR2-style ladder, labelled as such. 2K26 CAS facial-hair categories ARE verified from ENG.strings.json (see getCasFacialHairCategories) — only the per-style COUNTS are missing (no CAS parts table in hand).',
    growthRate2K26: 'MISSING — no 2K26 hair/beard growth rate in hand; game rate is the RDR2 decelerating curve (days per stage 2,2,4,8,12,20,20; beard stalls at long-beard, tonic x2/x4/x8 past it; one increment per screen fade), Bannon-defined mapping of documented-only RDR2 numbers',
    barberStyles2K26: 'PARTIAL — 2K26 CAS facial-hair categories verified from SDB strings (BEARD / FULL BEARD / GOATEE / MOUSTACHE / SIDEBURNS + numbered Combo/Goatee/Mustache/Sideburn formats); the 10-style barber lists here are Bannon-original, and style COUNTS are not in hand (no parts table)',
    barberPrices: 'MISSING — no barber/currency values in hand; barber functions carry no price',
    dye2K26: 'VERIFIED AS A FEATURE — HAIR DYE, TWO TONE HAIR COLOR, FACIAL HAIR COLOR and the two-colour rule are SDB strings in hand; dye colour VALUES here are Bannon-original',
    attireSlotCount2K26: 'VERIFIED — 2 attire slots per superstar (in-ring + entrance), 200 CAS slots total, 2,000 image slots (research lane). baseSlotCount2K26 is 2.',
    hairVsHairRules2K26: 'PARTIAL — no 2K26 Hair vs Hair rule values in hand (rules here are Bannon-defined defaults + lucha booking check); but "Mask vs. Hair Match" IS an SDB string in hand, and Hair vs Hair last appeared as a real match type in the SmackDown vs Raw era',
    hairMeshes: 'CORRECTED 2026-11-22 — beard EXISTS on the models: painted into head_color.dds on M_Head for all 4 fighters (eye-checked), plus M_Combinations strand-card mesh (textured on Enzo, flat on Finn/Cass/Elias). No separate M_Beard mesh, no beard JOINT, and no per-stage beard variants in hand — variants must be authored (see beardVisualFor / getBeardInventory)',
    perStageBeardVariants: 'SPECCED, NOT AUTHORED — per-stage variant table wired (§2c): 6 stages (clean-shaven / stubble / short / medium / long / very-long), each with a head_color_<stage>.dds variant + a M_Combinations card set (comb_none / stubble / short / medium / long / very-long), card scaleY 0.35-1.00, opacity, sway 0-6 deg; every stage differs from its neighbour in 2+ visible fields (beardVariantDistinctness). 0 of 24 variants authored (4 fighters x 6 stages) — see beardVariantAuthoringManifest for the per-fighter asset list (Blender 5.0.1 authoring). RDR2 zones (mustache / chin / sideburns, trim separately, regrow on fades) wired via trimBeardZone. Witcher freeze rule wired: a named style locks its track, clean shave / letItGrow restarts it.',
    baldStart: 'AUDITED 2026-11-22 — 86 book-named people: scalp can-grow 16 / never-grows 0 / unknown 70; beard can-grow 6 / never-grows 0 / unknown 80. No NEVER-GROWS classification has book evidence — the books never call anyone bald-by-nature. Bald NOW but not in the 86: Locomotive, Gunner, Bill Dozer (nature unknown, owner calls). 4 fighters in hand: can-grow both tracks. Custom characters default can-grow both; never-grows is set by owner/player override (setBaldStartRule — refuses while hair exists, shave first). See BALD_START_AUDIT for citations.'
  };
}

var API = {
  GROWTH: GROWTH, HAIR_STAGES: HAIR_STAGES, BEARD_STAGES: BEARD_STAGES,
  RDR2_DAYS_PER_STAGE: RDR2_DAYS_PER_STAGE, HAIR_STAGE_DAYS: HAIR_STAGE_DAYS,
  BEARD_STAGE_DAYS: BEARD_STAGE_DAYS, BEARD_STALL: BEARD_STALL,
  TONIC_MULTIPLIERS: TONIC_MULTIPLIERS, FADE_KINDS: FADE_KINDS,
  SHAVING_CEREMONY_STEPS: SHAVING_CEREMONY_STEPS,
  HAIR_STYLES: HAIR_STYLES, BEARD_STYLES: BEARD_STYLES, DYE_COLORS: DYE_COLORS,
  BEARD_INVENTORY: BEARD_INVENTORY, CAS_FACIAL_HAIR_2K26: CAS_FACIAL_HAIR_2K26,
  ATTIRE: ATTIRE, HAIR_VS_HAIR_RULES: HAIR_VS_HAIR_RULES, MODES: MODES,
  createCharacterHair: createCharacterHair, describeHair: describeHair,
  stageForHair: stageForHair, stageForBeard: stageForBeard,
  advanceDays: advanceDays, applyFade: applyFade, applyTonic: applyTonic, applyPomade: applyPomade,
  daysNeededForNext: daysNeededForNext, daysToStage: daysToStage, regrowthTable: regrowthTable,
  rdr2DaysToMm: rdr2DaysToMm,
  listHairStyles: listHairStyles, listBeardStyles: listBeardStyles, listDyeColors: listDyeColors,
  cutHair: cutHair, trimBeard: trimBeard, shaveBeard: shaveBeard, shaveHead: shaveHead,
  dyeHair: dyeHair, dyeBeard: dyeBeard, removeDye: removeDye, barberVisit: barberVisit,
  getAttireBase: getAttireBase, createAttireWardrobe: createAttireWardrobe,
  addAttireSlot: addAttireSlot, renameAttireSlot: renameAttireSlot,
  duplicateAttireSlot: duplicateAttireSlot, deleteAttireSlot: deleteAttireSlot,
  setActiveAttireSlot: setActiveAttireSlot, getActiveAttireSlot: getActiveAttireSlot,
  listAttireSlots: listAttireSlots, setBaseSlotCount: setBaseSlotCount,
  resolveAttireLook: resolveAttireLook,
  listHairVsHairRules: listHairVsHairRules, createHairVsHairMatch: createHairVsHairMatch,
  checkHairVsHairBooking: checkHairVsHairBooking, getBeardInventory: getBeardInventory,
  getCasFacialHairCategories: getCasFacialHairCategories, beardVisualFor: beardVisualFor,
  beardCardTransform: beardCardTransform, beardGrowthVisual: beardGrowthVisual,
  BEARD_VARIANT_TABLE: BEARD_VARIANT_TABLE, beardVariantDistinctness: beardVariantDistinctness,
  listBeardVariants: listBeardVariants, beardVariantFor: beardVariantFor,
  beardVariantAuthoringManifest: beardVariantAuthoringManifest,
  BEARD_ZONES: BEARD_ZONES, FREEZE_HAIR_STYLES: FREEZE_HAIR_STYLES, FREEZE_BEARD_STYLES: FREEZE_BEARD_STYLES,
  trimBeardZone: trimBeardZone, freezeGrowth: freezeGrowth, letItGrow: letItGrow,
  BALD_START_RULES: BALD_START_RULES, BALD_START_AUDIT: BALD_START_AUDIT,
  classifyBaldStart: classifyBaldStart, baldStartCounts: baldStartCounts, setBaldStartRule: setBaldStartRule,
  resolveHairVsHair: resolveHairVsHair, listHairVsHairHistory: listHairVsHairHistory,
  shavingCeremony: shavingCeremony, shavingCeremonyInMode: shavingCeremonyInMode,
  isPersistentMode: isPersistentMode, isSessionOnlyMode: isSessionOnlyMode, listModes: listModes,
  createModeSession: createModeSession, registerCharacter: registerCharacter, getHair: getHair,
  applyHairChange: applyHairChange, advanceTime: advanceTime, applyFadeInMode: applyFadeInMode,
  resolveHairVsHairInMode: resolveHairVsHairInMode, endSession: endSession,
  sessionSummary: sessionSummary, missing: missing
};

(function (root, api) {
  if (typeof module !== 'undefined' && module.exports) { module.exports = api; }
  if (root) { root.BANNON_HAIR_GROWTH = api; }
})(typeof window !== 'undefined' ? window : globalThis, API);
