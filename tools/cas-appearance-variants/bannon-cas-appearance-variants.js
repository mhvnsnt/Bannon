// Bannon CAS appearance variants — draft brick (owner order 2026-11-22).
// Workspace only. Not merged, not appended, not live.
// Namespace BANNON_CAS_APPEARANCE_VARIANTS.
//
// WHAT THIS IS
// Full variant coverage for Create-A-Superstar appearance, EXTENDING (not
// duplicating) the three existing bricks, which are imported here:
//   ../bannon-cas-parts/bannon-cas-parts.js        (CAS parts brick, 31 tests)
//   ../bannon-cas-swap/bannon-cas-swap.js          (swap brick)
//   ../bannon-hair-growth-bricks/bannon-hair-growth.js (hair growth, 21 tests)
// Every style list, growth curve, carrier and slot count below comes from
// one of those three bricks or from a VERIFIED string/table named in the
// header. Nothing here re-measures them.
//
// COVERAGE (18 variant categories):
//   hairstyle, hair-color, two-tone, beard, mustache, sideburns, goatee,
//   full-beard, face-paint, eyelashes, eyebrows, scars, tattoos, eyes,
//   eye-color, teeth, skin-tone, body-hair.
// Per-stage hair/beard variants use the hair brick's 6-stage ladders:
//   hair:  bald 0 / buzz 3 / short 15 / medium 60 / long 150 / very-long 300 mm
//   beard: clean-shaven 0 / stubble 1 / short-beard 10 / medium-beard 30 /
//          long-beard 80 / very-long-beard 150 mm
// (task shorthand "clean-shaven/stubble/short/medium/long/very-long" maps
// onto both ladders — see HAIR_STAGE_IDS / BEARD_STAGE_IDS.)
//
// VERIFIED CARRIERS (do not overwrite without a source in hand):
// - Beard lives in TWO places, never in a named beard mesh:
//   (a) head_color.dds painted beard on M_Head — 4/4 fighters in hand
//       (Finn full beard + moustache, Cass full beard + moustache + soul
//       patch, Elias full dark beard, Enzo full beard);
//   (b) M_Combinations strand-card mesh (4/4 fighters, 0 named beard
//       meshes, 0 beard joints, 100% rigid to J_Head). Textured with
//       combinations_color.dds on Enzo only; flat on Finn/Cass/Elias.
//   There are 0 meshes/nodes/materials named beard/mustache/goatee in any
//   workspace GLB. Per-stage head_color variants: 0 in hand — every stage
//   except a fighter's own default needs a variant authored.
// - Hair joints: 417 influencing, 0 driven by clips — no clip in hand
//   animates hair; hair moves only with J_Head / the strand rig, never by
//   a clip. (Strand counts per model: Elias 133 / Enzo 279 driving joints
//   in the swap brick's HAIR_TOTAL_JOINTS, hair-joints.json.)
// - 2K26 suite structure (parts brick, public-source lane): 200 CAS slots,
//   2,000 image slots, 60 attire + 40 head/body layers, 2 attire slots
//   per superstar. Bannon extension: 10,000 practical cap per character.
// - Hair colour: HAIR DYE / TWO TONE HAIR COLOR / FACIAL HAIR COLOR are
//   VERIFIED SDB strings (ENG.strings.json); "Hair and Facial Hair can
//   have up to two colors" is a VERIFIED SDB string. The 11 dye colours
//   are BANNON-DEFINED (hair brick).
// - Body hair: 9 VERIFIED SDB categories (BODY HAIR ARM/BACK/CHEST/
//   LEFT ARM/LEFT LEG/LEG/RIGHT ARM/RIGHT LEG/STOMACH) — categories only,
//   no geometry/texture in hand, no per-region values.
// - Face paint: NO face-paint mesh/texture exists as such; candidate
//   carrier is M_Combinations (meaning UNVERIFIED — beard vs paint vs
//   other overlay). combinations_color.dds exists ONLY for Enzo.
// - Eyebrows: NO brow mesh/node/texture — painted into head_color.dds,
//   move only bundled with a skin-texture swap, never alone.
// - Eyelashes: M_TransB_eyelash (Finn/Cass) vs M_transB_eyelash
//   (Elias/Enzo) — case differs, treated as DIFFERENT meshes by the
//   reconciled swap brick (shared-slot rule, no transplant-ADD, no refit
//   in hand). Same-case swap PROVEN; cross-case REFUSES with a refit
//   supply. Eyes: M_EYE PROVEN. Teeth: M_Teeth PROVEN.
//   Skin: head_color + body_color texture swap (UV NOT measured).
//   Face/body: whole-mesh swap only — 0 morph targets in any GLB.
// - Scars: NO scar mesh/texture in hand. Tattoos: NO tattoo mesh/texture/
//   image in hand; supply is a tattoo image via the 2,000 image slots.
//
// BALD-START RULE (per character, bio-based — DO NOT GUESS):
//   'can-grow'   — bald start, hair grows back on the RDR2 curve.
//   'never-grows'— bald start, scalp hair NEVER grows (fades bank days
//                  but no hair stage ever advances; non-bald styles refuse).
//   'unknown'    — DEFAULT where no bio says otherwise. The rule is
//                  RESOLVED from the hair brick's own bald-start audit
//                  (§2d, landed by the hair lane while this brick was
//                  being built — imported, not copied): 86 book-named
//                  characters, OTTR TXT grep 2026-11-22 — scalp can-grow
//                  16 / never-grows 0 / unknown 70; beard can-grow 6 /
//                  never-grows 0 / unknown 80. NO never-grows
//                  classification has book evidence anywhere — never-grows
//                  is an owner decision, never a book fact.
//                  The 4 fighters in hand are can-grow both tracks
//                  (M_Hair + painted beard in head_color.dds, eye-checked
//                  — parts brick BEARD_MESH; audit fightersInHand).
//                  Bald NOW but nature unknown: Locomotive, Gunner,
//                  Bill Dozer → UNKNOWN (bald now ≠ bald by nature).
//   Precedence: (1) this brick's registry — an owner override set via
//   setGrowthRule, which REQUIRES a bioSource citation and wins;
//   (2) the 4 fighters in hand (can-grow, file evidence);
//   (3) the hair brick's audit, probed through a bald probe state
//   (classifyBaldStart / BALD_START_AUDIT are NOT exported by the hair
//   brick, so the audit is read off the probe state's baldStart field);
//   (4) UNKNOWN. A non-unknown rule in the registry may ONLY be set
//   with a bioSource (a citation to the book/TXT/bio that says so).
//   setGrowthRule without one REFUSES.
//   The rule covers SCALP hair; beard growth is a separate field
//   (same three values, same bio-source requirement, same default).
//   An 'unknown' rule behaves as can-grow for mechanics (growth is
//   allowed) but is REPORTED as unknown — the brick never claims a bio
//   fact it does not have.
//
// LABELLING CONTRACT (same as the three bricks):
// - Lists marked BANNON-DEFINED are Bannon-original names/values, NOT 2K26
//   values. 2K26 per-category part totals remain UNVERIFIED everywhere.
// - REFUSE CONTRACT: anything unknown / impossible returns
//   {ok:false, status:'MISSING'|'BLOCKED'|'INVALID', reason, supply} —
//   values are never invented, and a variant is 'choosable' only when its
//   carrier exists in hand or it is a Bannon-original data entry.

'use strict';

var partsBrick = require('../bannon-cas-parts/bannon-cas-parts.js');
var swapBrick = require('../bannon-cas-swap/bannon-cas-swap.js');
var hairBrick = require('../bannon-hair-growth-bricks/bannon-hair-growth.js');

function fail(reason, extra) {
  var r = { ok: false, status: 'INVALID', reason: reason };
  if (extra) { Object.keys(extra).forEach(function (k) { r[k] = extra[k]; }); }
  return r;
}
function refuseMissing(reason, extra) {
  var r = { ok: false, status: 'MISSING', reason: reason };
  if (extra) { Object.keys(extra).forEach(function (k) { r[k] = extra[k]; }); }
  return r;
}
function clone(o) { return JSON.parse(JSON.stringify(o)); }

// ---------------------------------------------------------------------------
// 1. Variant categories + stage ladders (imported, not redefined)
// ---------------------------------------------------------------------------
var VARIANT_CATEGORIES = [
  'hairstyle', 'hair-color', 'two-tone', 'beard', 'mustache',
  'sideburns', 'goatee', 'full-beard', 'face-paint', 'eyelashes',
  'eyebrows', 'scars', 'tattoos', 'eyes', 'eye-color', 'teeth',
  'skin-tone', 'body-hair'
];

// Task shorthand "clean-shaven/stubble/short/medium/long/very-long":
// hair ladder (bald at 0) and beard ladder (clean-shaven at 0).
var HAIR_STAGE_IDS = hairBrick.HAIR_STAGES.map(function (s) { return s.id; });
var BEARD_STAGE_IDS = hairBrick.BEARD_STAGES.map(function (s) { return s.id; });
var VARIANT_STAGE_LABELS = ['clean-shaven', 'stubble', 'short', 'medium', 'long', 'very-long'];

// 2K26 suite structure + Bannon extension — re-exported from the parts /
// hair bricks, never restated from memory.
var SUITE_2K26 = partsBrick.SUITE_2K26;
var ATTIRE_EXTENSION = partsBrick.ATTIRE_EXTENSION;
var DYE_COLORS = hairBrick.DYE_COLORS.slice();
var HAIR_STYLES = hairBrick.HAIR_STYLES;
var BEARD_STYLES = hairBrick.BEARD_STYLES;

// ---------------------------------------------------------------------------
// 2. BANNON-DEFINED variant lists (labels, not 2K26 values)
// ---------------------------------------------------------------------------
var SKIN_TONES = [
  { id: 'porcelain', label: 'Porcelain' },
  { id: 'fair', label: 'Fair' },
  { id: 'light', label: 'Light' },
  { id: 'medium', label: 'Medium' },
  { id: 'tan', label: 'Tan' },
  { id: 'brown', label: 'Brown' },
  { id: 'deep', label: 'Deep' },
  { id: 'ebony', label: 'Ebony' }
];
var SKIN_TONE_SOURCE = 'BANNON-DEFINED tone labels — shade values not measured; a tone is a data label until head_color/body_color variants are authored per tone. No 2K26 skin-tone count in hand.';

var EYE_COLORS = ['brown', 'black', 'blue', 'green', 'hazel', 'grey', 'amber'];
var EYE_COLOR_SOURCE = 'BANNON-DEFINED eye-colour list — eye_color.dds exists for all 4 models (swap brick, TEXTURE verdict); no 2K26 eye-colour count in hand.';

var EYELASH_STYLES = [
  { id: 'natural', label: 'Natural' },
  { id: 'long', label: 'Long' },
  { id: 'thick', label: 'Thick' },
  { id: 'curled', label: 'Curled' },
  { id: 'none', label: 'None (hide lashes)' }
];
var EYELASH_SOURCE = 'BANNON-DEFINED lash styles — carrier M_TransB_eyelash is PROVEN on all 4 models (swap brick); no per-style lash mesh in hand.';

var EYEBROW_STYLES = [
  { id: 'natural', label: 'Natural' },
  { id: 'thick', label: 'Thick' },
  { id: 'thin', label: 'Thin' },
  { id: 'arched', label: 'Arched' },
  { id: 'straight', label: 'Straight' },
  { id: 'shaved', label: 'Shaved off' }
];
var EYEBROW_SOURCE = 'BANNON-DEFINED brow styles — NO independent brow part exists; brows are painted into head_color.dds and move ONLY bundled with a skin-texture swap (swap brick). Styles here are data labels for the bundled swap.';

var FACE_PAINT_DESIGNS = [
  { id: 'none', label: 'None' },
  { id: 'warpaint', label: 'Warpaint' },
  { id: 'tribal', label: 'Tribal' },
  { id: 'skull', label: 'Skull' },
  { id: 'star', label: 'Star' },
  { id: 'lightning', label: 'Lightning' }
];
var FACE_PAINT_SOURCE = 'BANNON-DEFINED paint designs — NO face-paint mesh/texture exists as such; candidate carrier M_Combinations is UNVERIFIED (swap brick). Designs are data labels until combinations_color.dds is checked and designs are authored.';

var SCAR_LOCATIONS = ['brow', 'cheek', 'lip', 'chin', 'chest', 'back', 'arm', 'leg'];
var SCAR_STYLES = ['thin', 'wide', 'keloid', 'burn'];
var SCAR_SOURCE = 'BANNON-DEFINED scar locations/styles — NO scar mesh/texture in hand; visual needs an authored head_color/body_color variant or an image-slot decal.';

// Body hair regions: the 9 VERIFIED SDB categories (hair brick
// CAS_FACIAL_HAIR_2K26.bodyHairCategories), mapped to ids. Levels are
// BANNON-DEFINED; no per-region values exist in hand.
var BODY_HAIR_REGIONS = [
  { id: 'arm', label: 'Arm', sdb: 'BODY HAIR (ARM)' },
  { id: 'back', label: 'Back', sdb: 'BODY HAIR (BACK)' },
  { id: 'chest', label: 'Chest', sdb: 'BODY HAIR (CHEST)' },
  { id: 'left-arm', label: 'Left arm', sdb: 'BODY HAIR (LEFT ARM)' },
  { id: 'left-leg', label: 'Left leg', sdb: 'BODY HAIR (LEFT LEG)' },
  { id: 'leg', label: 'Leg', sdb: 'BODY HAIR (LEG)' },
  { id: 'right-arm', label: 'Right arm', sdb: 'BODY HAIR (RIGHT ARM)' },
  { id: 'right-leg', label: 'Right leg', sdb: 'BODY HAIR (RIGHT LEG)' },
  { id: 'stomach', label: 'Stomach', sdb: 'BODY HAIR (STOMACH)' }
];
var BODY_HAIR_LEVELS = ['none', 'light', 'medium', 'heavy'];
var BODY_HAIR_SOURCE = 'Regions VERIFIED from ENG.strings.json SDB categories (hair brick); levels BANNON-DEFINED; no body-hair geometry/texture in hand — assignment is data-only, visual is MISSING.';

// Facial-hair components. The beard style id is COMPOSED from components
// (see composeFacialHair); components with no Bannon style refuse.
var FACIAL_HAIR_COMPONENTS = ['mustache', 'beard', 'sideburns', 'goatee', 'soul-patch'];
var BEARD_LENGTHS = ['none', 'stubble', 'short', 'full', 'long', 'very-long'];

// ---------------------------------------------------------------------------
// 3. Carriers — one row per variant category, grounded in the swap brick
// ---------------------------------------------------------------------------
function carrierFor(category) {
  switch (category) {
    case 'hairstyle':
      return { category: category, carrier: 'M_Hair mesh (+ M_H_Other on Elias); length gate in hair brick',
        verdict: 'PROVEN/DATA', status: 'choosable',
        note: 'Finn/Cass hair (J_Head-only) transplants anywhere; Elias/Enzo rigged hair refuses onto models lacking strand joints (swap brick). Style LENGTH is data (hair brick RDR2 curve).' };
    case 'hair-color':
      return { category: category, carrier: 'hair_color.dds (Enzo only) / COLOR_0 vertex colours (others) / dye data',
        verdict: 'TEXTURE/DATA', status: 'choosable',
        note: '11 Bannon-defined dye colours (hair brick). HAIR DYE is a verified SDB string.' };
    case 'two-tone':
      return { category: category, carrier: 'hair_color.dds two-colour data (primary + secondary)',
        verdict: 'DATA', status: 'choosable',
        note: 'TWO TONE HAIR COLOR + "Hair and Facial Hair can have up to two colors" are verified SDB strings (hair brick). Colours are the 11 Bannon-defined dyes.' };
    case 'beard': case 'mustache': case 'sideburns': case 'goatee': case 'full-beard':
      return { category: category, carrier: 'head_color.dds painted beard on M_Head + M_Combinations strand-card mesh (4/4 fighters, 0 named beard meshes, 0 beard joints)',
        verdict: 'DATA', status: 'choosable',
        note: 'Style is data (10 Bannon-original beard styles, hair brick). Visual per stage needs a head_color variant authored — 0 in hand. Sideburns-only has NO Bannon style (see composeFacialHair).' };
    case 'face-paint':
      return { category: category, carrier: 'M_Combinations overlay texture (combinations_color.dds, Enzo only)',
        verdict: 'UNVERIFIED', status: 'unverified',
        note: 'No face-paint mesh/texture exists as such; M_Combinations meaning is unproven (beard vs paint vs other overlay). Designs are data labels until the texture check is done.' };
    case 'eyelashes':
      return { category: category, carrier: 'M_TransB_eyelash mesh (Finn/Cass) vs M_transB_eyelash (Elias/Enzo) — case differs, treated as DIFFERENT meshes by the reconciled swap brick',
        verdict: 'PROVEN (same-case) / MISSING-refit (cross-case)', status: 'choosable',
        note: 'Mesh swap PROVEN where donor and recipient share the exact mesh name (swap brick, shared-slot rule reconciled 2026-11-22 — no transplant-ADD, no refit in hand). Cross-case (Elias/Enzo lashes onto Finn/Cass or vice versa) REFUSES with a refit-step supply. Per-style lash meshes are NOT in hand — styles are Bannon-defined labels on the proven mesh.' };
    case 'eyebrows':
      return { category: category, carrier: 'head_color.dds (painted — no independent brow part)',
        verdict: 'BUNDLED', status: 'bundled',
        note: 'No brow mesh/node/texture exists. Brows move ONLY bundled with a skin-texture swap, never alone (swap brick).' };
    case 'scars':
      return { category: category, carrier: 'none in hand',
        verdict: 'MISSING', status: 'missing',
        note: 'No scar mesh/texture in hand.',
        supply: 'an authored head_color/body_color variant with the scar painted in, or a scar decal image via the 2,000 Create-An-Image slots' };
    case 'tattoos':
      return { category: category, carrier: 'none in hand',
        verdict: 'MISSING', status: 'missing',
        note: 'No tattoo mesh/texture/image in hand (swap brick).',
        supply: 'a tattoo image file via the 2,000 Create-An-Image slots — none in hand' };
    case 'eyes':
      return { category: category, carrier: 'M_EYE mesh (J_Eye_L/R shared by all 4)',
        verdict: 'PROVEN', status: 'choosable',
        note: 'Mesh swap PROVEN (swap brick). Vert counts differ (Enzo 578 vs 626 others).' };
    case 'eye-color':
      return { category: category, carrier: 'eye_color.dds (all 4; Enzo also eye_l/eye_r_color.dds)',
        verdict: 'TEXTURE', status: 'choosable',
        note: 'File-level texture swap only — UV layout NOT measured (swap brick).' };
    case 'teeth':
      return { category: category, carrier: 'M_Teeth mesh (J_lowerTeeth/J_upperTeeth shared by all 4)',
        verdict: 'PROVEN', status: 'choosable',
        note: 'Mesh swap PROVEN (swap brick). Vert counts: Finn/Cass/Enzo 4,700, Elias 4,960.' };
    case 'skin-tone':
      return { category: category, carrier: 'head_color.dds + body_color.dds (all 4 models)',
        verdict: 'TEXTURE', status: 'choosable',
        note: 'File-level texture swap only — UV NOT measured; vertex-colour tint (COLOR_0) does not move with the texture (swap brick). Tone labels are Bannon-defined.' };
    case 'body-hair':
      return { category: category, carrier: 'none in hand (9 SDB categories verified, no geometry/texture)',
        verdict: 'DATA', status: 'choosable',
        note: 'Regions are verified SDB categories; levels are Bannon-defined. Assignment is data-only — no body-hair visual exists in hand.',
        supply: 'a body-hair texture/overlay per region to render it' };
    default:
      return null;
  }
}

function listVariantCategories() { return VARIANT_CATEGORIES.slice(); }

function variantCatalog() {
  return VARIANT_CATEGORIES.map(function (c) { return carrierFor(c); });
}

// ---------------------------------------------------------------------------
// 4. Bald-start growth rule — per character, bio-based, UNKNOWN by default
// ---------------------------------------------------------------------------
var GROWTH_RULE_VALUES = ['unknown', 'can-grow', 'never-grows'];
var GROWTH_RULES = {}; // characterId -> {hair, beard, bioSource, setBy} (owner overrides only)

// The 4 model-backed fighters: can-grow both tracks. Grounded in the
// parts brick (M_Hair on all 4 + painted beard in head_color.dds,
// eye-checked — BEARD_MESH) and in the hair brick's audit fightersInHand.
// classifyBaldStart does NOT consult fightersInHand, so this step exists.
var FIGHTERS_CAN_GROW = ['finn_balor_2019', 'big_cass', 'elias', 'enzo_amore'];

// Probe the hair brick's bald-start audit for one character. The audit
// functions are NOT exported, so the audit is read off a bald probe
// state's baldStart field (hairMm/beardMm 0 + bald/clean-shaven styles
// pass every rule, including never-grows). Returns null when the audit
// says unknown on both tracks.
function probeAuditRule(characterId) {
  var probe = hairBrick.createCharacterHair({ id: characterId, hairMm: 0, beardMm: 0,
    hairStyleId: 'bald', beardStyleId: 'clean-shaven' });
  if (!probe.ok || !probe.character || !probe.character.baldStart) { return null; }
  var bs = probe.character.baldStart;
  if (bs.scalp === 'unknown' && bs.beard === 'unknown') { return null; }
  return { characterId: characterId, hair: bs.scalp, beard: bs.beard,
    bioSource: bs.source || 'hair-brick bald-start audit (§2d, OTTR books)',
    setBy: 'hair-brick-audit' };
}

function getGrowthRule(characterId) {
  // (1) Owner override in this brick's registry wins.
  var r = GROWTH_RULES[characterId];
  if (r) { return clone(r); }
  // (2) The 4 fighters in hand: can-grow both tracks (file evidence).
  if (FIGHTERS_CAN_GROW.indexOf(characterId) !== -1) {
    return { characterId: characterId, hair: 'can-grow', beard: 'can-grow',
      bioSource: 'M_Hair + painted beard in head_color.dds, eye-checked (parts brick BEARD_MESH; hair-brick audit fightersInHand)',
      setBy: 'file-evidence' };
  }
  // (3) The hair brick's book audit.
  var audit = probeAuditRule(characterId);
  if (audit) { return audit; }
  // (4) UNKNOWN — no bio in hand says otherwise. Do NOT guess.
  return { characterId: characterId, hair: 'unknown', beard: 'unknown',
    bioSource: null,
    note: 'UNKNOWN — no bio in hand says whether this character grows hair back from bald. Do NOT guess; mechanics treat unknown as can-grow, reporting stays unknown.' };
}

// Set a growth rule. A non-unknown value REQUIRES a bioSource citation
// (book/TXT/bio file + quote or section). Without it the call refuses —
// the brick will not record a bio fact it cannot cite.
function setGrowthRule(characterId, opts) {
  if (!characterId || typeof characterId !== 'string') {
    return fail('setGrowthRule needs a characterId');
  }
  opts = opts || {};
  var hair = opts.hair || 'unknown';
  var beard = opts.beard === undefined ? hair : opts.beard;
  if (GROWTH_RULE_VALUES.indexOf(hair) === -1) {
    return fail('unknown hair growth rule: ' + hair, { known: GROWTH_RULE_VALUES.slice() });
  }
  if (GROWTH_RULE_VALUES.indexOf(beard) === -1) {
    return fail('unknown beard growth rule: ' + beard, { known: GROWTH_RULE_VALUES.slice() });
  }
  if ((hair !== 'unknown' || beard !== 'unknown') && !opts.bioSource) {
    return fail('a can-grow / never-grows rule needs a bioSource citation — no bio in hand, so the rule stays UNKNOWN rather than guessed',
      { characterId: characterId, hair: hair, beard: beard,
        supply: 'a citation to the book/TXT/bio that states this character is bald by nature or regrows hair (file + section/quote)' });
  }
  GROWTH_RULES[characterId] = { characterId: characterId, hair: hair, beard: beard,
    bioSource: opts.bioSource || null, setBy: opts.setBy || null };
  return { ok: true, rule: clone(GROWTH_RULES[characterId]) };
}

function clearGrowthRule(characterId) {
  delete GROWTH_RULES[characterId];
  return { ok: true, characterId: characterId, rule: getGrowthRule(characterId) };
}

function listGrowthRules() {
  return Object.keys(GROWTH_RULES).map(function (id) { return clone(GROWTH_RULES[id]); });
}

// ---------------------------------------------------------------------------
// 5. Per-stage variants
// ---------------------------------------------------------------------------
// Hair stage variant: what the stage LOOKS like and what is missing.
function hairStageVariant(stageId) {
  var st = null;
  hairBrick.HAIR_STAGES.forEach(function (s) { if (s.id === stageId) { st = s; } });
  if (!st) { return fail('unknown hair stage: ' + stageId, { known: HAIR_STAGE_IDS.slice() }); }
  return { ok: true, kind: 'hair', stage: st.id, label: st.label, minMm: st.minMm,
    carrier: 'M_Hair mesh swap (style) + hair_color.dds / COLOR_0 (colour)',
    status: 'choosable',
    verdict: 'DATA',
    note: 'Style assignment is data (hair brick, length-gated). No per-stage M_Hair mesh is authored in hand — the mesh shown is the donor M_Hair whose length matches, or the character\'s own M_Hair scaled by the growth state.' };
}

// Beard stage variant: honest about the missing per-stage textures.
function beardStageVariant(stageId, fighterId) {
  var st = null;
  hairBrick.BEARD_STAGES.forEach(function (s) { if (s.id === stageId) { st = s; } });
  if (!st) { return fail('unknown beard stage: ' + stageId, { known: BEARD_STAGE_IDS.slice() }); }
  // Probe the hair brick's own visual planner for the carrier + variant name.
  var probe = hairBrick.createCharacterHair({ id: 'probe', hairMm: 15, beardMm: st.minMm,
    beardStyleId: st.id === 'clean-shaven' ? 'clean-shaven' : (st.id === 'stubble' ? 'stubble' : 'short-beard') });
  var visual = probe.ok ? hairBrick.beardGrowthVisual(probe.character, fighterId || null) : null;
  return { ok: true, kind: 'beard', stage: st.id, label: st.label, minMm: st.minMm,
    carrier: 'head_color.dds painted beard on M_Head + M_Combinations strand cards',
    headColorVariant: 'head_color_' + st.id + '.dds',
    variantNeeded: true,
    variantStatus: 'MISSING — only the fighter\'s own default head_color exists in hand; every stage variant must be authored',
    cardTransform: visual ? visual.cardTransform : null,
    status: 'missing-visual',
    verdict: 'DATA',
    note: 'Beard stage is choosable in DATA (style + length), but its VISUAL is missing until the per-stage head_color variant is authored (hair brick beardGrowthVisual).' };
}

// Unified per-stage variant for the task shorthand
// (clean-shaven/stubble/short/medium/long/very-long): both ladders.
function stageVariant(kind, stageId, fighterId) {
  if (kind === 'hair') { return hairStageVariant(stageId); }
  if (kind === 'beard') { return beardStageVariant(stageId, fighterId); }
  return fail("stageVariant kind must be 'hair' or 'beard'", { kind: kind });
}

function listStageVariants(kind, fighterId) {
  var ladder = kind === 'hair' ? hairBrick.HAIR_STAGES : hairBrick.BEARD_STAGES;
  if (!ladder) { return fail("listStageVariants kind must be 'hair' or 'beard'", { kind: kind }); }
  return { ok: true, kind: kind,
    stages: ladder.map(function (s) { return stageVariant(kind, s.id, fighterId); }) };
}

// ---------------------------------------------------------------------------
// 6. Facial-hair components -> beard style id
// ---------------------------------------------------------------------------
// components: {beard:'none'|'stubble'|'short'|'full'|'long'|'very-long',
//   mustache:bool, sideburns:bool, goatee:bool, soulPatch:bool}
// Precedence: beard length wins when present; else mutton-chops
// (sideburns + mustache, no chin beard); else goatee; else moustache-only;
// else soul-patch; else stubble; else clean-shaven.
// Sideburns ALONE has no Bannon style — the ENG table catalogues
// "Sideburns %03d" but no region mapping links it to M_Combinations,
// so it refuses MISSING with that supply instead of inventing a style.
function composeFacialHair(components) {
  components = components || {};
  var beard = components.beard || 'none';
  var mustache = !!components.mustache;
  var sideburns = !!components.sideburns;
  var goatee = !!components.goatee;
  var soulPatch = !!components.soulPatch;
  if (BEARD_LENGTHS.indexOf(beard) === -1) {
    return fail('unknown beard length: ' + beard, { known: BEARD_LENGTHS.slice() });
  }
  if (beard === 'stubble' && !mustache && !sideburns && !goatee && !soulPatch) {
    return { ok: true, styleId: 'stubble', components: clone(components) };
  }
  if (beard !== 'none') {
    var map = { stubble: 'stubble', short: 'short-beard', full: 'full-beard',
      long: 'long-beard', 'very-long': 'very-long-beard' };
    return { ok: true, styleId: map[beard],
      components: clone(components),
      note: (mustache || sideburns || goatee || soulPatch)
        ? 'Sideburns/mustache/goatee/soul-patch are included in the ' + map[beard] + ' style — a full beard has no separate sideburn/mustache part in hand.'
        : null };
  }
  if (sideburns && mustache && !goatee && !soulPatch) {
    return { ok: true, styleId: 'mutton-chops', components: clone(components) };
  }
  if (sideburns && !mustache && !goatee && !soulPatch) {
    return refuseMissing('sideburns-only has no Bannon beard style and no mesh region mapping — "Sideburns %03d" is catalogued in ENG.strings.json but no file links it to M_Combinations',
      { components: clone(components),
        supply: 'the CAS parts-table mapping from "Sideburns %03d" (ENG.strings.json id 1101853469) to a region of M_Combinations, or an authored sideburns card set' });
  }
  if (goatee) {
    return { ok: true, styleId: 'goatee', components: clone(components),
      note: sideburns ? 'Sideburns noted with the goatee — no separate sideburn card exists in hand.' : null };
  }
  if (mustache) {
    return { ok: true, styleId: 'moustache-only', components: clone(components) };
  }
  if (soulPatch) {
    return { ok: true, styleId: 'soul-patch', components: clone(components) };
  }
  return { ok: true, styleId: 'clean-shaven', components: clone(components) };
}

// ---------------------------------------------------------------------------
// 7. Appearance state — one record per character, built on the hair brick
// ---------------------------------------------------------------------------
function knownCharacterKind(characterId) {
  var c = swapBrick.CHARACTERS[characterId];
  if (c) { return c.kind; }
  return 'custom-unknown';
}

function createAppearance(characterId, opts) {
  opts = opts || {};
  if (!characterId || typeof characterId !== 'string') {
    return fail('createAppearance needs a characterId');
  }
  var rule = getGrowthRule(characterId);
  var hairMm = opts.hairMm === undefined ? 15 : opts.hairMm;
  var beardMm = opts.beardMm === undefined ? 0 : opts.beardMm;
  if (rule.hair === 'never-grows' && hairMm !== 0) {
    return fail('bald-start never-grows: ' + characterId + ' starts at 0 mm scalp hair by bio (' + (rule.bioSource || 'no source') + ') — cannot start with ' + hairMm + 'mm',
      { characterId: characterId, rule: 'never-grows', bioSource: rule.bioSource });
  }
  if (rule.beard === 'never-grows' && beardMm !== 0) {
    return fail('beard never-grows: ' + characterId + ' starts at 0 mm beard by bio — cannot start with ' + beardMm + 'mm',
      { characterId: characterId, rule: 'never-grows', bioSource: rule.bioSource });
  }
  // Pass a registry (owner-override) rule through as the hair brick's own
  // baldStart, so the hair brick enforces it natively as well. Audit-
  // derived rules are NOT passed — the audit already produces them.
  var hairOpts = {
    id: characterId, name: opts.name || characterId,
    hairMm: hairMm, beardMm: beardMm,
    hairStyleId: opts.hairStyleId || (hairMm === 0 ? 'bald' : 'short-crop'),
    beardStyleId: opts.beardStyleId || 'clean-shaven',
    naturalColor: opts.naturalColor || 'brown',
    hairColor: opts.hairColor, beardColor: opts.beardColor
  };
  if (GROWTH_RULES[characterId]) {
    hairOpts.baldStart = { scalp: rule.hair, beard: rule.beard };
  }
  var hairState = hairBrick.createCharacterHair(hairOpts);
  if (!hairState.ok) { return hairState; }
  var ap = {
    characterId: characterId,
    name: opts.name || characterId,
    kind: knownCharacterKind(characterId),
    growthRule: rule,
    hair: hairState.character,
    // Variant selections (null = not chosen / default):
    twoToneHair: null, // {primary, secondary} or null
    twoToneBeard: null,
    facialHair: { beard: 'none', mustache: false, sideburns: false, goatee: false, soulPatch: false },
    facePaint: { design: 'none', colors: [] },
    eyelashes: { style: 'natural', donorId: null },
    eyebrows: { style: 'natural' },
    scars: [], // {location, style}
    tattoosPlanned: [], // planned only — no visual in hand (see planTattoo)
    eyes: { donorId: null },
    eyeColor: null,
    teeth: { donorId: null },
    skinTone: null,
    bodyHair: {} // region id -> level ('none' default, stored only when set)
  };
  return { ok: true, appearance: ap };
}

function describeAppearance(ap) {
  if (!ap || !ap.hair) { return fail('describeAppearance needs an appearance from createAppearance'); }
  var d = hairBrick.describeHair(ap.hair);
  if (!d.ok) { return d; }
  d.characterId = ap.characterId;
  d.kind = ap.kind;
  d.growthRule = clone(ap.growthRule);
  d.twoToneHair = clone(ap.twoToneHair);
  d.twoToneBeard = clone(ap.twoToneBeard);
  d.facialHair = clone(ap.facialHair);
  d.facePaint = clone(ap.facePaint);
  d.eyelashes = clone(ap.eyelashes);
  d.eyebrows = clone(ap.eyebrows);
  d.scars = clone(ap.scars);
  d.tattoosPlanned = clone(ap.tattoosPlanned);
  d.eyes = clone(ap.eyes);
  d.eyeColor = ap.eyeColor;
  d.teeth = clone(ap.teeth);
  d.skinTone = ap.skinTone;
  d.bodyHair = clone(ap.bodyHair);
  return { ok: true, appearance: d };
}

// ---------------------------------------------------------------------------
// 8. Variant setters — each enforces its carrier + the growth rule
// ---------------------------------------------------------------------------
function setHairStyle(ap, styleId) {
  if (!ap || !ap.hair) { return fail('setHairStyle needs an appearance from createAppearance'); }
  var hairNever = ap.growthRule.hair === 'never-grows' ||
    (ap.hair.baldStart && ap.hair.baldStart.scalp === 'never-grows');
  if (hairNever && styleId !== 'bald') {
    return fail('bald-start never-grows: ' + ap.characterId + ' cannot take style ' + styleId + ' — scalp hair never grows by bio (' + (ap.growthRule.bioSource || 'no source') + ')',
      { characterId: ap.characterId, styleId: styleId, rule: 'never-grows', bioSource: ap.growthRule.bioSource });
  }
  var probe = clone(ap.hair);
  var r = hairBrick.cutHair(probe, styleId);
  if (!r.ok) { return r; }
  ap.hair = probe;
  return { ok: true, appearance: ap, styleId: styleId, hairMm: ap.hair.hairMm,
    carrier: 'M_Hair (style data, length-gated by hair brick)' };
}

function setHairColor(ap, color) {
  if (!ap || !ap.hair) { return fail('setHairColor needs an appearance from createAppearance'); }
  if (DYE_COLORS.indexOf(color) === -1) {
    return fail('unknown hair colour: ' + color, { known: DYE_COLORS.slice() });
  }
  var before = ap.hair.hairColor;
  ap.hair.hairColor = color;
  ap.hair.history.push({ type: 'dye-hair', day: ap.hair.day, from: before, to: color });
  if (color === ap.hair.naturalColor) { ap.twoToneHair = null; }
  return { ok: true, appearance: ap, from: before, to: color,
    carrier: 'hair_color.dds (Enzo only) / COLOR_0 vertex colours (others) / dye data' };
}

function setTwoToneHair(ap, primary, secondary) {
  if (!ap || !ap.hair) { return fail('setTwoToneHair needs an appearance from createAppearance'); }
  if (DYE_COLORS.indexOf(primary) === -1 || DYE_COLORS.indexOf(secondary) === -1) {
    return fail('two-tone colours must both be dye colours', { known: DYE_COLORS.slice(), primary: primary, secondary: secondary });
  }
  if (primary === secondary) {
    return fail('two-tone needs two DIFFERENT colours — ' + primary + ' + ' + secondary + ' is a single colour (use setHairColor)',
      { primary: primary, secondary: secondary });
  }
  ap.twoToneHair = { primary: primary, secondary: secondary };
  ap.hair.hairColor = primary;
  ap.hair.history.push({ type: 'two-tone-hair', day: ap.hair.day, primary: primary, secondary: secondary });
  return { ok: true, appearance: ap, twoTone: clone(ap.twoToneHair),
    source: 'TWO TONE HAIR COLOR (verified SDB string); "Hair and Facial Hair can have up to two colors" (verified SDB string)' };
}

function setFacialHairColor(ap, color, twoToneSecondary) {
  if (!ap || !ap.hair) { return fail('setFacialHairColor needs an appearance from createAppearance'); }
  if (DYE_COLORS.indexOf(color) === -1) {
    return fail('unknown facial-hair colour: ' + color, { known: DYE_COLORS.slice() });
  }
  if (twoToneSecondary !== undefined && twoToneSecondary !== null) {
    if (DYE_COLORS.indexOf(twoToneSecondary) === -1) {
      return fail('unknown two-tone secondary colour: ' + twoToneSecondary, { known: DYE_COLORS.slice() });
    }
    if (twoToneSecondary === color) {
      return fail('two-tone needs two DIFFERENT colours', { primary: color, secondary: twoToneSecondary });
    }
    ap.twoToneBeard = { primary: color, secondary: twoToneSecondary };
  } else {
    ap.twoToneBeard = null;
  }
  var before = ap.hair.beardColor;
  ap.hair.beardColor = color;
  ap.hair.history.push({ type: 'dye-beard', day: ap.hair.day, from: before, to: color,
    twoTone: ap.twoToneBeard });
  return { ok: true, appearance: ap, from: before, to: color, twoTone: clone(ap.twoToneBeard),
    source: 'FACIAL HAIR COLOR (verified SDB string); two-colour rule (verified SDB string)' };
}

// Set facial-hair components (mustache / sideburns / goatee / full beard /
// beard length). Resolves to a beard style id and trims via the hair brick
// (length-gated: a long beard on 0 mm refuses with days-to-grow).
function setFacialHair(ap, components) {
  if (!ap || !ap.hair) { return fail('setFacialHair needs an appearance from createAppearance'); }
  var composed = composeFacialHair(components);
  if (!composed.ok) { return composed; }
  var beardNever = ap.growthRule.beard === 'never-grows' ||
    (ap.hair.baldStart && ap.hair.baldStart.beard === 'never-grows');
  if (beardNever && composed.styleId !== 'clean-shaven') {
    return fail('beard never-grows: ' + ap.characterId + ' cannot take beard style ' + composed.styleId + ' — beard never grows by bio (' + (ap.growthRule.bioSource || 'no source') + ')',
      { characterId: ap.characterId, styleId: composed.styleId, rule: 'never-grows', bioSource: ap.growthRule.bioSource });
  }
  var probe = clone(ap.hair);
  var r = hairBrick.trimBeard(probe, composed.styleId);
  if (!r.ok) { return r; }
  ap.hair = probe;
  ap.facialHair = { beard: (components && components.beard) || 'none',
    mustache: !!(components && components.mustache),
    sideburns: !!(components && components.sideburns),
    goatee: !!(components && components.goatee),
    soulPatch: !!(components && components.soulPatch) };
  return { ok: true, appearance: ap, styleId: composed.styleId,
    components: clone(ap.facialHair),
    carrier: 'head_color.dds painted beard + M_Combinations strand cards',
    note: composed.note || null };
}

function setFacePaint(ap, design, colors) {
  if (!ap || !ap.hair) { return fail('setFacePaint needs an appearance from createAppearance'); }
  var known = FACE_PAINT_DESIGNS.map(function (d) { return d.id; });
  if (known.indexOf(design) === -1) {
    return fail('unknown face-paint design: ' + design, { known: known });
  }
  if (colors !== undefined && colors !== null) {
    var bad = colors.filter(function (c) { return DYE_COLORS.indexOf(c) === -1; });
    if (bad.length) { return fail('face-paint colours must be dye colours', { bad: bad, known: DYE_COLORS.slice() }); }
  }
  ap.facePaint = { design: design, colors: colors ? colors.slice() : [] };
  return { ok: true, verdict: 'UNVERIFIED', appearance: ap, design: design,
    carrier: 'M_Combinations overlay texture (combinations_color.dds, Enzo only)',
    caveat: 'UNVERIFIED: M_Combinations meaning is unproven (beard vs paint vs other overlay). Design is stored as data; the visual is not proven until combinations_color.dds is checked.' };
}

function setEyelashes(ap, style, donorId) {
  if (!ap || !ap.hair) { return fail('setEyelashes needs an appearance from createAppearance'); }
  var known = EYELASH_STYLES.map(function (s) { return s.id; });
  if (known.indexOf(style) === -1) {
    return fail('unknown eyelash style: ' + style, { known: known });
  }
  if (style === 'none') {
    ap.eyelashes = { style: 'none', donorId: null };
    return { ok: true, verdict: 'PROVEN', appearance: ap, style: style,
      mechanism: 'hide M_TransB_eyelash (removing a mesh needs no joints)' };
  }
  if (donorId) {
    var r = swapBrick.swapPart({ characterId: ap.characterId, donorId: donorId, category: 'eyelashes' });
    if (!r.ok) { return r; }
    ap.eyelashes = { style: style, donorId: donorId };
    return { ok: true, verdict: 'PROVEN', appearance: ap, style: style, donorId: donorId,
      swap: r, note: 'Mesh swap is PROVEN where donor and recipient share the exact mesh name (M_TransB vs M_transB case differs — cross-case refuses with a refit-step supply, swap brick shared-slot rule). The STYLE label is Bannon-defined (no per-style lash mesh in hand).' };
  }
  ap.eyelashes = { style: style, donorId: null };
  return { ok: true, verdict: 'DATA', appearance: ap, style: style,
    note: 'Style stored as data — no donor mesh named, so no geometry moved. Name a donor to swap the M_TransB_eyelash mesh (PROVEN).' };
}

function setEyebrows(ap, style) {
  if (!ap || !ap.hair) { return fail('setEyebrows needs an appearance from createAppearance'); }
  var known = EYEBROW_STYLES.map(function (s) { return s.id; });
  if (known.indexOf(style) === -1) {
    return fail('unknown eyebrow style: ' + style, { known: known });
  }
  ap.eyebrows = { style: style };
  return { ok: true, verdict: 'DATA', appearance: ap, style: style,
    carrier: 'head_color.dds (painted — no independent brow part)',
    note: 'Brows are stored as data and move ONLY bundled with a skin-texture swap (head_color.dds). There is no independent eyebrow part to swap — see swap brick (eyebrows refuse as a lone swap).' };
}

function addScar(ap, location, style) {
  if (!ap || !ap.hair) { return fail('addScar needs an appearance from createAppearance'); }
  if (SCAR_LOCATIONS.indexOf(location) === -1) {
    return fail('unknown scar location: ' + location, { known: SCAR_LOCATIONS.slice() });
  }
  if (SCAR_STYLES.indexOf(style) === -1) {
    return fail('unknown scar style: ' + style, { known: SCAR_STYLES.slice() });
  }
  var exists = ap.scars.some(function (s) { return s.location === location && s.style === style; });
  if (exists) { return fail('scar already recorded: ' + style + ' at ' + location, { location: location, style: style }); }
  ap.scars.push({ location: location, style: style });
  return { ok: true, verdict: 'DATA', appearance: ap, scar: { location: location, style: style },
    visual: 'MISSING — no scar texture in hand',
    supply: 'an authored head_color/body_color variant with the scar painted in, or a scar decal image via the 2,000 Create-An-Image slots',
    note: 'Scar is recorded in data (choosable as a record); its VISUAL is missing until the texture/decal exists.' };
}

function removeScar(ap, location, style) {
  if (!ap || !ap.hair) { return fail('removeScar needs an appearance from createAppearance'); }
  var idx = -1;
  ap.scars.forEach(function (s, i) { if (s.location === location && s.style === style) { idx = i; } });
  if (idx === -1) { return fail('no such scar recorded: ' + style + ' at ' + location, { location: location, style: style }); }
  var removed = ap.scars.splice(idx, 1)[0];
  return { ok: true, appearance: ap, removed: removed };
}

// Tattoos: no visual exists, so this PLANS the tattoo (data intent) and
// says so. It never claims the tattoo is choosable/renderable.
function planTattoo(ap, design, location, imageSlot) {
  if (!ap || !ap.hair) { return fail('planTattoo needs an appearance from createAppearance'); }
  if (!design || typeof design !== 'string') { return fail('planTattoo needs a design name'); }
  if (!location || typeof location !== 'string') { return fail('planTattoo needs a location'); }
  if (imageSlot !== undefined && imageSlot !== null &&
      (typeof imageSlot !== 'number' || imageSlot < 1 || imageSlot > SUITE_2K26.imageSlots)) {
    return fail('imageSlot must be 1-' + SUITE_2K26.imageSlots + ' (2K26 image slots)', { imageSlot: imageSlot });
  }
  var t = { design: design, location: location, imageSlot: imageSlot || null, status: 'planned-not-choosable' };
  ap.tattoosPlanned.push(t);
  return { ok: true, verdict: 'DATA', appearance: ap, tattoo: clone(t),
    visual: 'MISSING — no tattoo image file in hand',
    supply: 'a tattoo image file via the 2,000 Create-An-Image slots — none in hand',
    note: 'Planned in data only. The tattoo is NOT choosable/renderable until its image file exists.' };
}

function setEyes(ap, donorId) {
  if (!ap || !ap.hair) { return fail('setEyes needs an appearance from createAppearance'); }
  var r = swapBrick.swapPart({ characterId: ap.characterId, donorId: donorId || ap.characterId, category: 'eyes' });
  if (!r.ok) { return r; }
  ap.eyes = { donorId: donorId || ap.characterId };
  return { ok: true, verdict: 'PROVEN', appearance: ap, donorId: ap.eyes.donorId, swap: r };
}

function setEyeColor(ap, color) {
  if (!ap || !ap.hair) { return fail('setEyeColor needs an appearance from createAppearance'); }
  if (EYE_COLORS.indexOf(color) === -1) {
    return fail('unknown eye colour: ' + color, { known: EYE_COLORS.slice() });
  }
  if (ap.kind === 'model') {
    var r = swapBrick.swapPart({ characterId: ap.characterId, donorId: ap.characterId, category: 'eye color' });
    if (!r.ok) { return r; }
    ap.eyeColor = color;
    return { ok: true, verdict: 'TEXTURE', appearance: ap, color: color, swap: r,
      caveat: 'File-level texture swap only — UV layout NOT measured.' };
  }
  ap.eyeColor = color;
  return { ok: true, verdict: 'DATA', appearance: ap, color: color,
    note: 'Data-only character — colour stored in data; no eye_color.dds exists for this character.' };
}

function setTeeth(ap, donorId) {
  if (!ap || !ap.hair) { return fail('setTeeth needs an appearance from createAppearance'); }
  var r = swapBrick.swapPart({ characterId: ap.characterId, donorId: donorId || ap.characterId, category: 'teeth' });
  if (!r.ok) { return r; }
  ap.teeth = { donorId: donorId || ap.characterId };
  return { ok: true, verdict: 'PROVEN', appearance: ap, donorId: ap.teeth.donorId, swap: r };
}

function setSkinTone(ap, tone) {
  if (!ap || !ap.hair) { return fail('setSkinTone needs an appearance from createAppearance'); }
  var known = SKIN_TONES.map(function (t) { return t.id; });
  if (known.indexOf(tone) === -1) {
    return fail('unknown skin tone: ' + tone, { known: known, source: SKIN_TONE_SOURCE });
  }
  if (ap.kind === 'model') {
    var r = swapBrick.swapPart({ characterId: ap.characterId, donorId: ap.characterId, category: 'skin' });
    if (!r.ok) { return r; }
    ap.skinTone = tone;
    return { ok: true, verdict: 'TEXTURE', appearance: ap, tone: tone, swap: r,
      caveat: 'File-level texture swap only — UV NOT measured; the tone label is Bannon-defined until per-tone head_color/body_color variants are authored.' };
  }
  ap.skinTone = tone;
  return { ok: true, verdict: 'DATA', appearance: ap, tone: tone,
    note: 'Data-only character — tone stored in data; no head_color/body_color exists for this character.' };
}

function setBodyHair(ap, region, level) {
  if (!ap || !ap.hair) { return fail('setBodyHair needs an appearance from createAppearance'); }
  var known = BODY_HAIR_REGIONS.map(function (r) { return r.id; });
  if (known.indexOf(region) === -1) {
    return fail('unknown body-hair region: ' + region, { known: known });
  }
  if (BODY_HAIR_LEVELS.indexOf(level) === -1) {
    return fail('unknown body-hair level: ' + level, { known: BODY_HAIR_LEVELS.slice() });
  }
  ap.bodyHair[region] = level;
  return { ok: true, verdict: 'DATA', appearance: ap, region: region, level: level,
    source: 'Region verified from ENG.strings.json SDB categories; level Bannon-defined.',
    visual: 'MISSING — no body-hair texture/overlay in hand',
    supply: 'a body-hair texture/overlay per region to render it' };
}

// One dispatcher for the 18 categories. value shapes per category:
//   hairstyle: style id | hair-color: dye colour | two-tone: {primary,secondary}
//   beard/mustache/sideburns/goatee/full-beard: components object
//   face-paint: {design, colors} | eyelashes: {style, donorId?} | eyebrows: style id
//   scars: {location, style} | tattoos: {design, location, imageSlot?}
//   eyes: donorId | eye-color: colour | teeth: donorId | skin-tone: tone id
//   body-hair: {region, level}
function setVariant(ap, category, value) {
  if (!ap || !ap.hair) { return fail('setVariant needs an appearance from createAppearance'); }
  if (VARIANT_CATEGORIES.indexOf(category) === -1) {
    return fail('unknown variant category: ' + category, { known: VARIANT_CATEGORIES.slice() });
  }
  switch (category) {
    case 'hairstyle': return setHairStyle(ap, value);
    case 'hair-color': return setHairColor(ap, value);
    case 'two-tone':
      if (!value || typeof value !== 'object') { return fail('two-tone needs {primary, secondary}'); }
      return setTwoToneHair(ap, value.primary, value.secondary);
    case 'beard': case 'mustache': case 'sideburns': case 'goatee': case 'full-beard':
      return setFacialHair(ap, value || {});
    case 'face-paint':
      if (!value || typeof value !== 'object') { return fail('face-paint needs {design, colors}'); }
      return setFacePaint(ap, value.design, value.colors);
    case 'eyelashes':
      if (!value || typeof value !== 'object') { return fail('eyelashes needs {style, donorId}'); }
      return setEyelashes(ap, value.style, value.donorId);
    case 'eyebrows': return setEyebrows(ap, value);
    case 'scars':
      if (!value || typeof value !== 'object') { return fail('scars needs {location, style}'); }
      return addScar(ap, value.location, value.style);
    case 'tattoos':
      if (!value || typeof value !== 'object') { return fail('tattoos needs {design, location, imageSlot}'); }
      return planTattoo(ap, value.design, value.location, value.imageSlot);
    case 'eyes': return setEyes(ap, value);
    case 'eye-color': return setEyeColor(ap, value);
    case 'teeth': return setTeeth(ap, value);
    case 'skin-tone': return setSkinTone(ap, value);
    case 'body-hair':
      if (!value || typeof value !== 'object') { return fail('body-hair needs {region, level}'); }
      return setBodyHair(ap, value.region, value.level);
    default: return fail('no setter for category: ' + category);
  }
}

// ---------------------------------------------------------------------------
// 9. Growth through the rule — fades/days honour never-grows
// ---------------------------------------------------------------------------
// advanceDays banks days (banking is harmless for never-grows: the bank
// just never spends on hair). applyFadeWithRule spends one stage-step per
// fade, except a never-grows track never advances.
function advanceDaysWithRule(ap, days) {
  if (!ap || !ap.hair) { return fail('advanceDaysWithRule needs an appearance from createAppearance'); }
  var r = hairBrick.advanceDays(ap.hair, days);
  if (!r.ok) { return r; }
  return { ok: true, appearance: ap, day: ap.hair.day,
    pendingHairDays: ap.hair.pendingHairDays, pendingBeardDays: ap.hair.pendingBeardDays,
    note: 'Days banked only — no stage changed. A never-grows track banks days it will never spend.' };
}

function applyFadeWithRule(ap, fadeKind) {
  if (!ap || !ap.hair) { return fail('applyFadeWithRule needs an appearance from createAppearance'); }
  var beforeHairMm = ap.hair.hairMm, beforeBeardMm = ap.hair.beardMm;
  var beforeHairStyle = ap.hair.hairStyleId, beforeBeardStyle = ap.hair.beardStyleId;
  var r = hairBrick.applyFade(ap.hair, fadeKind);
  if (!r.ok) { return r; }
  var blocked = [];
  // Effective rule: this brick's registry OR the hair brick's own
  // baldStart on the state (the hair brick already skips never-grows
  // tracks itself; this revert is the backstop for registry-only rules).
  var hairNever = ap.growthRule.hair === 'never-grows' ||
    (ap.hair.baldStart && ap.hair.baldStart.scalp === 'never-grows');
  var beardNever = ap.growthRule.beard === 'never-grows' ||
    (ap.hair.baldStart && ap.hair.baldStart.beard === 'never-grows');
  if (hairNever && ap.hair.hairMm !== beforeHairMm) {
    ap.hair.hairMm = beforeHairMm;
    ap.hair.hairStyleId = beforeHairStyle;
    blocked.push('hair (never-grows by bio)');
  }
  if (beardNever && ap.hair.beardMm !== beforeBeardMm) {
    ap.hair.beardMm = beforeBeardMm;
    ap.hair.beardStyleId = beforeBeardStyle;
    blocked.push('beard (never-grows by bio)');
  }
  return { ok: true, appearance: ap, fadeKind: fadeKind,
    hairMm: ap.hair.hairMm, beardMm: ap.hair.beardMm,
    stepsTaken: r.stepsTaken, blockedByRule: blocked,
    note: blocked.length ? 'Fade applied, but ' + blocked.join(' and ') + ' did not advance — never-grows by bio.' : r.note };
}

function daysToStageWithRule(ap, kind, stageId) {
  if (!ap || !ap.hair) { return fail('daysToStageWithRule needs an appearance from createAppearance'); }
  var rule = kind === 'hair' ? ap.growthRule.hair : ap.growthRule.beard;
  if (rule === 'never-grows') {
    var cur = kind === 'hair' ? ap.hair.hairMm : ap.hair.beardMm;
    var target = kind === 'hair' ? hairBrick.HAIR_STAGES : hairBrick.BEARD_STAGES;
    var st = null;
    target.forEach(function (s) { if (s.id === stageId) { st = s; } });
    if (!st) { return fail('unknown ' + kind + ' stage: ' + stageId); }
    if (cur >= st.minMm) { return { ok: true, kind: kind, stage: stageId, days: 0, alreadyThere: true }; }
    return { ok: false, status: 'BLOCKED',
      reason: kind + ' never grows for ' + ap.characterId + ' by bio (' + (ap.growthRule.bioSource || 'no source') + ') — stage ' + stageId + ' is unreachable, not a matter of days',
      characterId: ap.characterId, kind: kind, stage: stageId, rule: 'never-grows' };
  }
  return hairBrick.daysToStage(ap.hair, kind, stageId);
}

// ---------------------------------------------------------------------------
// 10. Summaries + what is still blocked
// ---------------------------------------------------------------------------
function choosableSummary() {
  var catalog = variantCatalog();
  var counts = { choosable: 0, unverified: 0, bundled: 0, missing: 0 };
  catalog.forEach(function (c) { counts[c.status] = (counts[c.status] || 0) + 1; });
  return {
    variantCategories: VARIANT_CATEGORIES.length,
    byStatus: counts,
    choosableNow: catalog.filter(function (c) { return c.status === 'choosable'; }).map(function (c) { return c.category; }),
    unverified: catalog.filter(function (c) { return c.status === 'unverified'; }).map(function (c) { return c.category; }),
    bundledOnly: catalog.filter(function (c) { return c.status === 'bundled'; }).map(function (c) { return c.category; }),
    missingVisual: catalog.filter(function (c) { return c.status === 'missing'; }).map(function (c) { return c.category; }),
    suite2K26: clone(SUITE_2K26),
    attireExtensionCap: ATTIRE_EXTENSION.practicalCapPerCharacter,
    note: 'Choosable = carrier in hand or Bannon-original data entry. Face-paint visual is UNVERIFIED (M_Combinations meaning unproven). Eyebrows move only bundled with a skin swap. Scars/tattoos have no visual in hand (data record / plan only). Beard stage VISUALS are missing per stage (head_color variants must be authored) even though beard styles are choosable in data.'
  };
}

function missing() {
  return {
    perStageBeardVisuals: 'MISSING — 0 per-stage head_color variants in hand (clean-shaven/stubble/short/medium/long/very-long all need authored head_color_<stage>.dds); only each fighter\'s own default painted beard exists',
    perStageHairMeshes: 'MISSING as authored meshes — no per-stage M_Hair mesh in hand; hair stages are data + the 4 donor M_Hair meshes only',
    facePaintProof: 'UNVERIFIED — texture/visual check of combinations_color.dds (Enzo only) not done; cannot tell beard from face paint on M_Combinations',
    eyelashCrossCase: 'MISSING-refit — M_TransB_eyelash (Finn/Cass) vs M_transB_eyelash (Elias/Enzo) are different meshes under the reconciled swap-brick shared-slot rule; cross-case lash swap needs a refit step adapting the mesh (or the real 2K26 CAS part assets)',
    eyebrowsIndependent: 'MISSING as an independent part — no brow mesh/node/texture; brows are painted into head_color.dds (bundled with skin swap only)',
    scarsVisual: 'MISSING — no scar mesh/texture in hand; supply is an authored head_color/body_color variant or an image-slot decal',
    tattoosVisual: 'MISSING — no tattoo image file in hand; supply is a tattoo image via the 2,000 Create-An-Image slots',
    bodyHairVisual: 'MISSING — 9 SDB body-hair categories verified but no body-hair geometry/texture in hand; supply is a body-hair texture/overlay per region',
    sideburnsOnly: 'MISSING — "Sideburns %03d" catalogued in ENG.strings.json (id 1101853469) but no parts-table mapping links it to M_Combinations; sideburns-only refuses until that mapping or an authored card set exists',
    hairJointsDrivenByClips: 'MISSING — 0 hair joints driven by clips; 417 influencing hair joints exist but no clip in hand animates them',
    growthRuleBios: 'Audit (hair brick §2d, OTTR TXT grep 2026-11-22, 86 book-named): scalp can-grow 16 / never-grows 0 / unknown 70; beard can-grow 6 / never-grows 0 / unknown 80. 4 fighters can-grow both. Bald NOW but nature unknown (Locomotive, Gunner, Bill Dozer) stay UNKNOWN. No NEVER-GROWS classification has book evidence — never-grows is an owner decision via setGrowthRule (bioSource citation required), not a book fact.',
    morphTargets: 'MISSING — 0 morph targets in any GLB; face/body change is whole-mesh swap only (swap brick)',
    renderProof: 'MISSING — headless proof only; no Blender/phone render of any variant exists yet'
  };
}

function summary() {
  return {
    variantCategories: VARIANT_CATEGORIES.length,
    hairStages: HAIR_STAGE_IDS.slice(),
    beardStages: BEARD_STAGE_IDS.slice(),
    dyeColors: DYE_COLORS.slice(),
    skinTones: SKIN_TONES.map(function (t) { return t.id; }),
    eyeColors: EYE_COLORS.slice(),
    eyelashStyles: EYELASH_STYLES.map(function (s) { return s.id; }),
    eyebrowStyles: EYEBROW_STYLES.map(function (s) { return s.id; }),
    facePaintDesigns: FACE_PAINT_DESIGNS.map(function (d) { return d.id; }),
    scarLocations: SCAR_LOCATIONS.slice(),
    bodyHairRegions: BODY_HAIR_REGIONS.map(function (r) { return r.id; }),
    bodyHairLevels: BODY_HAIR_LEVELS.slice(),
    suite2K26: clone(SUITE_2K26),
    attireExtensionCap: ATTIRE_EXTENSION.practicalCapPerCharacter,
    growthRulesRegistered: listGrowthRules().length,
    choosable: choosableSummary(),
    note: 'Extends (imports, does not duplicate) bannon-cas-parts, bannon-cas-swap and bannon-hair-growth-bricks. Per-category 2K26 part totals remain UNVERIFIED; Bannon-defined lists are labelled as such.'
  };
}

var API = {
  VARIANT_CATEGORIES: VARIANT_CATEGORIES,
  HAIR_STAGE_IDS: HAIR_STAGE_IDS, BEARD_STAGE_IDS: BEARD_STAGE_IDS,
  VARIANT_STAGE_LABELS: VARIANT_STAGE_LABELS,
  SUITE_2K26: SUITE_2K26, ATTIRE_EXTENSION: ATTIRE_EXTENSION,
  DYE_COLORS: DYE_COLORS, HAIR_STYLES: HAIR_STYLES, BEARD_STYLES: BEARD_STYLES,
  SKIN_TONES: SKIN_TONES, EYE_COLORS: EYE_COLORS,
  EYELASH_STYLES: EYELASH_STYLES, EYEBROW_STYLES: EYEBROW_STYLES,
  FACE_PAINT_DESIGNS: FACE_PAINT_DESIGNS,
  SCAR_LOCATIONS: SCAR_LOCATIONS, SCAR_STYLES: SCAR_STYLES,
  BODY_HAIR_REGIONS: BODY_HAIR_REGIONS, BODY_HAIR_LEVELS: BODY_HAIR_LEVELS,
  FACIAL_HAIR_COMPONENTS: FACIAL_HAIR_COMPONENTS, BEARD_LENGTHS: BEARD_LENGTHS,
  GROWTH_RULE_VALUES: GROWTH_RULE_VALUES,
  listVariantCategories: listVariantCategories,
  variantCatalog: variantCatalog, carrierFor: carrierFor,
  getGrowthRule: getGrowthRule, setGrowthRule: setGrowthRule,
  clearGrowthRule: clearGrowthRule, listGrowthRules: listGrowthRules,
  hairStageVariant: hairStageVariant, beardStageVariant: beardStageVariant,
  stageVariant: stageVariant, listStageVariants: listStageVariants,
  composeFacialHair: composeFacialHair,
  createAppearance: createAppearance, describeAppearance: describeAppearance,
  setHairStyle: setHairStyle, setHairColor: setHairColor,
  setTwoToneHair: setTwoToneHair, setFacialHairColor: setFacialHairColor,
  setFacialHair: setFacialHair, setFacePaint: setFacePaint,
  setEyelashes: setEyelashes, setEyebrows: setEyebrows,
  addScar: addScar, removeScar: removeScar, planTattoo: planTattoo,
  setEyes: setEyes, setEyeColor: setEyeColor, setTeeth: setTeeth,
  setSkinTone: setSkinTone, setBodyHair: setBodyHair,
  setVariant: setVariant,
  advanceDaysWithRule: advanceDaysWithRule, applyFadeWithRule: applyFadeWithRule,
  daysToStageWithRule: daysToStageWithRule,
  choosableSummary: choosableSummary, missing: missing, summary: summary
};

(function (root, api) {
  if (typeof module !== 'undefined' && module.exports) { module.exports = api; }
  if (root) { root.BANNON_CAS_APPEARANCE_VARIANTS = api; }
})(typeof window !== 'undefined' ? window : globalThis, API);
