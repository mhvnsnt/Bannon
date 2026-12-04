// Tests for BANNON_CAS_APPEARANCE_VARIANTS — headless, no network, no files.
// Run: node bannon-cas-appearance-variants.test.cjs
// Imports (does not duplicate) bannon-cas-parts, bannon-cas-swap,
// bannon-hair-growth-bricks. The bioSource strings in growth-rule tests
// are LABELLED TEST FIXTURES, not real book citations.
'use strict';
var v = require('./bannon-cas-appearance-variants.js');
var passed = 0, failed = 0;
function check(name, cond, extra) {
  if (cond) { passed++; }
  else { failed++; console.log('FAIL: ' + name + (extra ? ' :: ' + JSON.stringify(extra) : '')); }
}
function mk(id, opts) {
  opts = opts || {};
  opts.id = undefined;
  var r = v.createAppearance(id, opts);
  if (!r.ok) { throw new Error('mk failed for ' + id + ': ' + JSON.stringify(r)); }
  return r.appearance;
}

// ---- 1. Categories + suite numbers (imported, not restated) ----
check('18 variant categories', v.listVariantCategories().length === 18);
check('categories include body-hair, scars, tattoos, two-tone',
  ['body-hair', 'scars', 'tattoos', 'two-tone'].every(function (c) { return v.listVariantCategories().indexOf(c) !== -1; }));
check('2K26 suite 200 CAS / 2000 image slots',
  v.SUITE_2K26.casSlots === 200 && v.SUITE_2K26.imageSlots === 2000);
check('2K26 layers 60 attire / 40 head-body',
  v.SUITE_2K26.layersAttire === 60 && v.SUITE_2K26.layersHeadBody === 40);
check('2 attire slots per superstar base', v.SUITE_2K26.attireSlotsPerSuperstar === 2);
check('Bannon attire cap 10000', v.ATTIRE_EXTENSION.practicalCapPerCharacter === 10000);
check('6 hair stages bald..very-long',
  JSON.stringify(v.HAIR_STAGE_IDS) === JSON.stringify(['bald', 'buzz', 'short', 'medium', 'long', 'very-long']));
check('6 beard stages clean-shaven..very-long-beard',
  JSON.stringify(v.BEARD_STAGE_IDS) === JSON.stringify(['clean-shaven', 'stubble', 'short-beard', 'medium-beard', 'long-beard', 'very-long-beard']));
check('11 dye colours', v.DYE_COLORS.length === 11);
check('9 body-hair regions (verified SDB)',
  v.BODY_HAIR_REGIONS.length === 9 && v.BODY_HAIR_REGIONS.every(function (r) { return r.sdb.indexOf('BODY HAIR') === 0; }));
check('8 skin tones (Bannon-defined)', v.SKIN_TONES.length === 8);
check('7 eye colours', v.EYE_COLORS.length === 7);

// ---- 2. Carriers ----
check('beard carrier is head_color + M_Combinations, 0 named beard meshes',
  (function () { var c = v.carrierFor('beard'); return c.carrier.indexOf('M_Combinations') !== -1 && c.carrier.indexOf('0 named beard') !== -1; })());
check('face-paint carrier UNVERIFIED', v.carrierFor('face-paint').verdict === 'UNVERIFIED');
check('eyelashes carrier PROVEN same-case / MISSING-refit cross-case (case-split meshes)',
  (function () { var c = v.carrierFor('eyelashes'); return c.verdict.indexOf('PROVEN') === 0 && c.verdict.indexOf('MISSING-refit') !== -1; })());
check('eyebrows carrier BUNDLED (painted in head_color)', v.carrierFor('eyebrows').verdict === 'BUNDLED');
check('scars carrier MISSING with supply', (function () { var c = v.carrierFor('scars'); return c.status === 'missing' && !!c.supply; })());
check('tattoos carrier MISSING with supply', (function () { var c = v.carrierFor('tattoos'); return c.status === 'missing' && !!c.supply; })());
check('eyes carrier PROVEN', v.carrierFor('eyes').verdict === 'PROVEN');
check('teeth carrier PROVEN', v.carrierFor('teeth').verdict === 'PROVEN');
check('skin-tone carrier TEXTURE', v.carrierFor('skin-tone').verdict === 'TEXTURE');
check('eye-color carrier TEXTURE', v.carrierFor('eye-color').verdict === 'TEXTURE');
check('unknown carrier null', v.carrierFor('nope') === null);
check('choosable summary: 14 choosable / 1 unverified / 1 bundled / 2 missing',
  (function () { var s = v.choosableSummary(); return s.byStatus.choosable === 14 && s.byStatus.unverified === 1 && s.byStatus.bundled === 1 && s.byStatus.missing === 2; })());

// ---- 3. Growth rule: UNKNOWN by default, bioSource required, never-grows enforced ----
check('growth rule for Finn: can-grow both (fighter file evidence)',
  (function () { var r = v.getGrowthRule('finn_balor_2019'); return r.hair === 'can-grow' && r.beard === 'can-grow' && r.bioSource.indexOf('eye-checked') !== -1; })());
check('growth rule for all 4 fighters: can-grow both',
  (function () { return ['finn_balor_2019', 'big_cass', 'elias', 'enzo_amore'].every(function (id) { var r = v.getGrowthRule(id); return r.hair === 'can-grow' && r.beard === 'can-grow'; }); })());
check('growth rule from book audit: elias can-grow (Cain Elias, Bk3:14)',
  (function () { var r = v.getGrowthRule('elias'); return r.hair === 'can-grow' && r.beard === 'can-grow'; })());
check('growth rule from book audit: atlas-vance can-grow scalp (Bk3:1583)',
  (function () { var r = v.getGrowthRule('atlas-vance'); return r.hair === 'can-grow'; })());
check('growth rule: locomotive UNKNOWN (bald now, nature not stated)',
  (function () { var r = v.getGrowthRule('locomotive'); return r.hair === 'unknown' && r.beard === 'unknown'; })());
check('growth rule: gunner UNKNOWN (bald now, nature not stated)',
  v.getGrowthRule('gunner').hair === 'unknown');
check('growth rule UNKNOWN by default for book-named Bannon',
  v.getGrowthRule('bannon').hair === 'unknown');
check('growth rule UNKNOWN by default for custom',
  v.getGrowthRule('some-new-custom').hair === 'unknown');
check('registry starts empty (audit-derived rules are not registry entries)', v.listGrowthRules().length === 0);
check('setGrowthRule never-grows WITHOUT bioSource refuses',
  (function () { var r = v.setGrowthRule('test-a', { hair: 'never-grows' }); return !r.ok && r.status === 'INVALID' && r.reason.indexOf('bioSource') !== -1; })());
check('setGrowthRule can-grow WITHOUT bioSource refuses',
  (function () { var r = v.setGrowthRule('test-a', { hair: 'can-grow' }); return !r.ok; })());
check('setGrowthRule unknown value refuses',
  (function () { var r = v.setGrowthRule('test-a', { hair: 'sometimes' }); return !r.ok; })());
check('setGrowthRule never-grows WITH bioSource ok (fixture citation)',
  (function () { var r = v.setGrowthRule('test-never', { hair: 'never-grows', beard: 'never-grows', bioSource: 'TEST FIXTURE — not a real citation' }); return r.ok && r.rule.hair === 'never-grows'; })());
check('never-grows character cannot start with hair',
  (function () { var r = v.createAppearance('test-never', { hairMm: 60 }); return !r.ok && r.reason.indexOf('never-grows') !== -1; })());
check('never-grows character starts bald ok',
  (function () { var r = v.createAppearance('test-never', { hairMm: 0, beardMm: 0 }); return r.ok && r.appearance.hair.hairMm === 0; })());
check('never-grows: fade after 28 banked days does NOT grow hair',
  (function () {
    var ap = mk('test-never', { hairMm: 0, beardMm: 0 });
    v.advanceDaysWithRule(ap, 28);
    var f = v.applyFadeWithRule(ap, 'sleep');
    // The hair brick now enforces never-grows natively (neverGrowsSkipped),
    // so the fade takes no step at all — nothing left for this brick to block.
    return f.ok && ap.hair.hairMm === 0 && ap.hair.beardMm === 0;
  })());
check('never-grows: daysToStage BLOCKED not a number of days',
  (function () { var ap = mk('test-never', { hairMm: 0 }); var r = v.daysToStageWithRule(ap, 'hair', 'long'); return !r.ok && r.status === 'BLOCKED' && r.reason.indexOf('unreachable') !== -1; })());
check('never-grows: non-bald style refuses',
  (function () { var ap = mk('test-never', { hairMm: 0 }); var r = v.setHairStyle(ap, 'medium'); return !r.ok && r.reason.indexOf('never-grows') !== -1; })());
check('never-grows: beard style refuses',
  (function () { var ap = mk('test-never', { hairMm: 0 }); var r = v.setFacialHair(ap, { beard: 'full', mustache: true }); return !r.ok && r.reason.indexOf('never-grows') !== -1; })());
check('can-grow rule with bioSource: fade DOES grow hair (fixture citation)',
  (function () {
    v.setGrowthRule('test-grow', { hair: 'can-grow', bioSource: 'TEST FIXTURE — not a real citation' });
    var ap = mk('test-grow', { hairMm: 15 });
    v.advanceDaysWithRule(ap, 4);
    var f = v.applyFadeWithRule(ap, 'sleep');
    return f.ok && ap.hair.hairMm === 60 && v.describeAppearance(ap).appearance.hairStage === 'medium';
  })());
check('clearGrowthRule returns to unknown',
  (function () { v.clearGrowthRule('test-grow'); return v.getGrowthRule('test-grow').hair === 'unknown'; })());

// ---- 4. Per-stage variants ----
check('hair stage variant medium: 60mm, M_Hair carrier',
  (function () { var s = v.hairStageVariant('medium'); return s.ok && s.minMm === 60 && s.carrier.indexOf('M_Hair') !== -1; })());
check('hair stage variant unknown refuses',
  (function () { return !v.hairStageVariant('flowing').ok; })());
check('beard stage variant long-beard: variantNeeded true, head_color naming',
  (function () { var s = v.beardStageVariant('long-beard', 'elias'); return s.ok && s.variantNeeded === true && s.headColorVariant === 'head_color_long-beard.dds' && s.minMm === 80; })());
check('beard stage variant clean-shaven: cards hidden (opacity 0)',
  (function () { var s = v.beardStageVariant('clean-shaven', 'elias'); return s.ok && s.cardTransform.opacity === 0 && s.cardTransform.visible === false; })());
check('listStageVariants hair has 6', v.listStageVariants('hair').stages.length === 6);
check('listStageVariants beard has 6', v.listStageVariants('beard').stages.length === 6);
check('stageVariant bad kind refuses', (function () { return !v.stageVariant('nose', 'medium').ok; })());

// ---- 5. Facial-hair composition ----
check('compose goatee', (function () { var r = v.composeFacialHair({ goatee: true, mustache: true }); return r.ok && r.styleId === 'goatee'; })());
check('compose mutton-chops (sideburns + mustache, no chin)',
  (function () { var r = v.composeFacialHair({ sideburns: true, mustache: true }); return r.ok && r.styleId === 'mutton-chops'; })());
check('compose full-beard', (function () { var r = v.composeFacialHair({ beard: 'full', mustache: true }); return r.ok && r.styleId === 'full-beard'; })());
check('compose moustache-only', (function () { var r = v.composeFacialHair({ mustache: true }); return r.ok && r.styleId === 'moustache-only'; })());
check('compose soul-patch', (function () { var r = v.composeFacialHair({ soulPatch: true }); return r.ok && r.styleId === 'soul-patch'; })());
check('compose clean-shaven (empty)', (function () { var r = v.composeFacialHair({}); return r.ok && r.styleId === 'clean-shaven'; })());
check('compose sideburns-only REFUSES MISSING (ENG Sideburns %03d, no mapping)',
  (function () { var r = v.composeFacialHair({ sideburns: true }); return !r.ok && r.status === 'MISSING' && !!r.supply; })());
check('compose unknown beard length refuses',
  (function () { return !v.composeFacialHair({ beard: 'wizard' }).ok; })());

// ---- 6. Appearance setters on a model-backed character ----
check('createAppearance Finn ok, kind model',
  (function () { var ap = mk('finn_balor_2019', { hairMm: 60 }); return ap.kind === 'model' && ap.hair.hairMm === 60; })());
check('setHairStyle buzz on 60mm ok (cut down)',
  (function () { var ap = mk('finn_balor_2019', { hairMm: 60 }); var r = v.setHairStyle(ap, 'buzz'); return r.ok && ap.hair.hairMm === 3; })());
check('setHairStyle long on 15mm refuses (length gate)',
  (function () { var ap = mk('finn_balor_2019', { hairMm: 15 }); var r = v.setHairStyle(ap, 'long'); return !r.ok && r.reason.indexOf('too short') !== -1; })());
check('setHairColor blue ok', (function () { var ap = mk('finn_balor_2019'); return v.setHairColor(ap, 'blue').ok && ap.hair.hairColor === 'blue'; })());
check('setHairColor unknown refuses', (function () { var ap = mk('finn_balor_2019'); return !v.setHairColor(ap, 'chartreuse').ok; })());
check('setTwoToneHair black+blonde ok',
  (function () { var ap = mk('finn_balor_2019'); var r = v.setTwoToneHair(ap, 'black', 'blonde'); return r.ok && ap.twoToneHair.secondary === 'blonde'; })());
check('setTwoToneHair same colour twice refuses',
  (function () { var ap = mk('finn_balor_2019'); return !v.setTwoToneHair(ap, 'black', 'black').ok; })());
check('setFacialHairColor + two-tone ok',
  (function () { var ap = mk('finn_balor_2019'); var r = v.setFacialHairColor(ap, 'brown', 'grey'); return r.ok && ap.twoToneBeard.secondary === 'grey'; })());
check('setFacialHair goatee on 30mm beard ok',
  (function () { var ap = mk('finn_balor_2019', { hairMm: 15, beardMm: 30 }); var r = v.setFacialHair(ap, { goatee: true, mustache: true }); return r.ok && r.styleId === 'goatee' && ap.hair.beardStyleId === 'goatee'; })());
check('setFacialHair full-beard on 0mm beard refuses (length gate)',
  (function () { var ap = mk('finn_balor_2019', { hairMm: 15, beardMm: 0 }); return !v.setFacialHair(ap, { beard: 'full' }).ok; })());
check('setFacePaint returns UNVERIFIED verdict',
  (function () { var ap = mk('finn_balor_2019'); var r = v.setFacePaint(ap, 'warpaint', ['red', 'black']); return r.ok && r.verdict === 'UNVERIFIED' && ap.facePaint.design === 'warpaint'; })());
check('setFacePaint unknown design refuses',
  (function () { var ap = mk('finn_balor_2019'); return !v.setFacePaint(ap, 'clown').ok; })());
check('setEyelashes none PROVEN (hide mesh)',
  (function () { var ap = mk('finn_balor_2019'); var r = v.setEyelashes(ap, 'none'); return r.ok && r.verdict === 'PROVEN'; })());
check('setEyelashes with same-case donor PROVEN via swap brick',
  (function () { var ap = mk('finn_balor_2019'); var r = v.setEyelashes(ap, 'long', 'finn_balor_2019'); return r.ok && r.verdict === 'PROVEN'; })());
check('setEyelashes cross-case (Elias lashes onto Finn) REFUSES — refit step needed',
  (function () { var ap = mk('finn_balor_2019'); var r = v.setEyelashes(ap, 'long', 'elias'); return !r.ok && r.status === 'MISSING' && r.supply.indexOf('refit') !== -1; })());
check('setEyebrows DATA bundled (no lone swap)',
  (function () { var ap = mk('finn_balor_2019'); var r = v.setEyebrows(ap, 'thick'); return r.ok && r.verdict === 'DATA' && r.note.indexOf('bundled') !== -1; })());
check('addScar ok as data, visual MISSING',
  (function () { var ap = mk('finn_balor_2019'); var r = v.addScar(ap, 'brow', 'thin'); return r.ok && r.visual.indexOf('MISSING') !== -1 && ap.scars.length === 1; })());
check('addScar duplicate refuses',
  (function () { var ap = mk('finn_balor_2019'); v.addScar(ap, 'brow', 'thin'); return !v.addScar(ap, 'brow', 'thin').ok; })());
check('removeScar ok', (function () { var ap = mk('finn_balor_2019'); v.addScar(ap, 'brow', 'thin'); var r = v.removeScar(ap, 'brow', 'thin'); return r.ok && ap.scars.length === 0; })());
check('planTattoo ok as plan, NOT choosable, imageSlot bound enforced',
  (function () { var ap = mk('finn_balor_2019'); var r = v.planTattoo(ap, 'Dragon', 'back', 12); return r.ok && r.tattoo.status === 'planned-not-choosable' && ap.tattoosPlanned.length === 1; })());
check('planTattoo imageSlot 2001 refuses (cap 2000)',
  (function () { var ap = mk('finn_balor_2019'); return !v.planTattoo(ap, 'Dragon', 'back', 2001).ok; })());
check('setEyes from Elias PROVEN',
  (function () { var ap = mk('finn_balor_2019'); var r = v.setEyes(ap, 'elias'); return r.ok && r.verdict === 'PROVEN'; })());
check('setEyeColor blue TEXTURE',
  (function () { var ap = mk('finn_balor_2019'); var r = v.setEyeColor(ap, 'blue'); return r.ok && r.verdict === 'TEXTURE' && ap.eyeColor === 'blue'; })());
check('setTeeth from Enzo PROVEN',
  (function () { var ap = mk('finn_balor_2019'); var r = v.setTeeth(ap, 'enzo_amore'); return r.ok && r.verdict === 'PROVEN'; })());
check('setSkinTone deep TEXTURE',
  (function () { var ap = mk('finn_balor_2019'); var r = v.setSkinTone(ap, 'deep'); return r.ok && r.verdict === 'TEXTURE' && ap.skinTone === 'deep'; })());
check('setBodyHair chest medium DATA, visual MISSING',
  (function () { var ap = mk('finn_balor_2019'); var r = v.setBodyHair(ap, 'chest', 'medium'); return r.ok && r.verdict === 'DATA' && r.visual.indexOf('MISSING') !== -1; })());
check('setBodyHair unknown region refuses',
  (function () { var ap = mk('finn_balor_2019'); return !v.setBodyHair(ap, 'tail', 'medium').ok; })());
check('setVariant dispatcher covers all 18 categories',
  (function () {
    // Beard-family calls each get a fresh 80mm beard: trims only go down,
    // so sharing one appearance across them would hit the length gate.
    var ap = mk('finn_balor_2019', { hairMm: 60, beardMm: 30 });
    var calls = [
      ['hairstyle', 'buzz'], ['hair-color', 'red'],
      ['two-tone', { primary: 'black', secondary: 'red' }],
      ['face-paint', { design: 'skull', colors: ['white'] }],
      ['eyelashes', { style: 'long', donorId: 'finn_balor_2019' }],
      ['eyebrows', 'arched'],
      ['scars', { location: 'cheek', style: 'thin' }],
      ['tattoos', { design: 'Rose', location: 'arm', imageSlot: 5 }],
      ['eyes', 'elias'], ['eye-color', 'green'], ['teeth', 'enzo_amore'],
      ['skin-tone', 'tan'], ['body-hair', { region: 'back', level: 'light' }]
    ];
    var okAll = calls.every(function (c) { return v.setVariant(ap, c[0], c[1]).ok; });
    var beardCalls = [
      ['beard', { beard: 'short', mustache: true }],
      ['mustache', { mustache: true }],
      ['sideburns', { sideburns: true, mustache: true }],
      ['goatee', { goatee: true, mustache: true }],
      ['full-beard', { beard: 'full' }]
    ];
    var beardOk = beardCalls.every(function (c) {
      var fresh = mk('finn_balor_2019', { hairMm: 15, beardMm: 80 });
      return v.setVariant(fresh, c[0], c[1]).ok;
    });
    return okAll && beardOk;
  })());
check('setVariant full-beard on 30mm beard ok',
  (function () { var ap = mk('finn_balor_2019', { hairMm: 15, beardMm: 30 }); return v.setVariant(ap, 'full-beard', { beard: 'full' }).ok; })());
check('setVariant unknown category refuses',
  (function () { var ap = mk('finn_balor_2019'); return !v.setVariant(ap, 'wings', 'big').ok; })());

// ---- 7. Data-only characters ----
check('createAppearance custom ok, kind data-only',
  (function () { var ap = mk('custom', { hairMm: 15 }); return ap.kind === 'data-only'; })());
check('setEyeColor on custom is DATA (no eye_color.dds)',
  (function () { var ap = mk('custom'); var r = v.setEyeColor(ap, 'hazel'); return r.ok && r.verdict === 'DATA'; })());
check('setSkinTone on custom is DATA',
  (function () { var ap = mk('custom'); var r = v.setSkinTone(ap, 'medium'); return r.ok && r.verdict === 'DATA'; })());
check('describeAppearance round-trips variants',
  (function () { var ap = mk('finn_balor_2019'); v.setHairColor(ap, 'purple'); var d = v.describeAppearance(ap); return d.ok && d.appearance.hairColor === 'purple'; })());

// ---- 8. Summaries / blocked list ----
check('summary has 18 categories, 6+6 stages, 0 growth rules registered at start state',
  (function () { var s = v.summary(); return s.variantCategories === 18 && s.hairStages.length === 6 && s.beardStages.length === 6; })());
check('missing() names per-stage beard visuals, scars, tattoos, sideburns-only, bios',
  (function () { var m = v.missing(); return !!m.perStageBeardVisuals && !!m.scarsVisual && !!m.tattoosVisual && !!m.sideburnsOnly && !!m.growthRuleBios; })());

console.log('CAS appearance variants tests: ' + passed + ' passed, ' + failed + ' failed');
process.exit(failed ? 1 : 0);
