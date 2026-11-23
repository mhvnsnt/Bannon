// Tests for BANNON_CAS_PARTS — headless, no network, no files.
'use strict';
var cas = require('./bannon-cas-parts.js');
var passed = 0, failed = 0;
function check(name, cond, extra) {
  if (cond) { passed++; }
  else { failed++; console.log('FAIL: ' + name + (extra ? ' :: ' + JSON.stringify(extra) : '')); }
}
check('16 categories', cas.listCategories().length === 16);
check('2K26 suite 200 CAS slots', cas.SUITE_2K26.casSlots === 200);
check('2K26 suite 2000 image slots', cas.SUITE_2K26.imageSlots === 2000);
check('2K26 layers 60 attire / 40 head-body',
  cas.SUITE_2K26.layersAttire === 60 && cas.SUITE_2K26.layersHeadBody === 40);
check('attire extension cap 10000', cas.ATTIRE_EXTENSION.practicalCapPerCharacter === 10000);
check('SF parts present (14 named rows)',
  cas.searchParts('', 'top').some(function (p) { return p.id === 'sf-ryu-top'; }));
check('Vega Mask is a mask', cas.getPart('sf-vega-mask').category === 'mask');
check('Chun-Li Hair Buns is a hairstyle', cas.getPart('sf-chunli-hairbuns').category === 'hairstyle');
check('OrionRewards CAS count 113', cas.VERIFIED_COUNTS_NOT_NAMED.orionRewardsCasParts.count === 113);
check('search mask finds Vega', cas.searchParts('vega').length === 1);
check('search by category shoes finds 2 SF boots',
  cas.searchParts('', 'shoes').length === 2);
check('pick Bannon beard ok', cas.pickPart('bannon-beard-goatee', 'finn_balor_2019').ok === true);
check('all 10 Bannon hair styles choosable',
  ['bald','buzz','crew','short-crop','medium','long','very-long','ponytail','mohawk','topknot'].every(function (h) { return cas.pickPart('bannon-hair-' + h).ok; }));
check('all 10 Bannon beard styles choosable',
  ['clean-shaven','stubble','soul-patch','moustache-only','goatee','short-beard','mutton-chops','full-beard','long-beard','very-long-beard'].every(function (b) { return cas.pickPart('bannon-beard-' + b).ok; }));
check('aggregate CAS counts 1617/1096/122/2',
  (function () { var a = cas.VERIFIED_COUNTS_NOT_NAMED.casPartsAggregate; return a.available === 1617 && a.purchasable === 1096 && a.rewards === 122 && a.dlc === 2; })());
check('pick SF Ryu Top refuses MISSING with supply',
  (function () { var r = cas.pickPart('sf-ryu-top'); return !r.ok && r.status === 'MISSING' && !!r.supply; })());
check('pick unknown part fails', cas.pickPart('no-such-part').ok === false);
check('equip Bannon hair ok', cas.equipPart('elias', 'M_Hair', 'bannon-hair-mohawk').ok === true);
check('equip missing part refuses', cas.equipPart('elias', 'M_Tops', 'sf-ryu-top').ok === false);
check('slots for Elias include M_H_Other',
  cas.slotsForModel('elias').slots.indexOf('M_H_Other') !== -1);
check('slots for Finn include M_Combinations',
  cas.slotsForModel('finn_balor_2019').slots.indexOf('M_Combinations') !== -1);
check('slots for unknown model MISSING',
  cas.slotsForModel('john_cena').status === 'MISSING');
check('summary counts add up',
  (function () { var s = cas.summary(); return s.namedParts === cas.PARTS.length && s.choosableNow <= s.namedParts; })());
check('no invented per-category 2K26 totals in summary note',
  cas.summary().note.indexOf('UNVERIFIED') !== -1);
check('beard mesh is M_Combinations on all 4 fighters',
  cas.BEARD_MESH.mesh === 'M_Combinations' && Object.keys(cas.BEARD_MESH.models).length === 4);
check('beard mesh verts Finn 5932', cas.BEARD_MESH.models.finn_balor_2019.verts === 5932);
check('beard mesh rigid to J_Head, no beard joint',
  cas.BEARD_MESH.skinning.indexOf('no beard joint') !== -1);
check('11 ENG facial-hair labels catalogued',
  cas.searchParts('', 'beard').filter(function (p) { return p.id.indexOf('eng-') === 0; }).length === 11);
check('ENG FULL BEARD label present',
  cas.getPart('eng-1765401971').label === 'FACIAL HAIR (FULL BEARD)');
check('ENG beard parts refuse MISSING with supply',
  (function () { var r = cas.pickPart('eng-1765401971'); return !r.ok && r.status === 'MISSING' && !!r.supply; })());
check('beard named count is now 21 (10 Bannon + 11 ENG)',
  cas.countByCategory().beard.named === 21);
// --- MODEL_SLOTS correction (RECONCILED 2026-11-22): exact GLB matrix ---
// The old table wrongly listed meshes the models do not have. Every
// assertion below is one wrong entry, now corrected.
check('MODEL_SLOTS Finn has NO M_Tops',
  cas.MODEL_SLOTS.finn_balor_2019.indexOf('M_Tops') === -1);
check('MODEL_SLOTS Finn has NO M_Bottoms / M_U_Acce / M_L_a_acce / M_R_wrist',
  ['M_Bottoms', 'M_U_Acce', 'M_L_a_acce', 'M_R_wrist'].every(function (m) { return cas.MODEL_SLOTS.finn_balor_2019.indexOf(m) === -1; }));
check('MODEL_SLOTS Finn HAS M_Jacket / M_R_Wrist / M_L_Wrist (case-exact)',
  ['M_Jacket', 'M_R_Wrist', 'M_L_Wrist'].every(function (m) { return cas.MODEL_SLOTS.finn_balor_2019.indexOf(m) !== -1; }));
check('MODEL_SLOTS Cass has NO M_Tops / M_U_Acce, HAS M_U_acce / M_R_wrist',
  cas.MODEL_SLOTS.big_cass.indexOf('M_Tops') === -1 &&
  cas.MODEL_SLOTS.big_cass.indexOf('M_U_Acce') === -1 &&
  cas.MODEL_SLOTS.big_cass.indexOf('M_U_acce') !== -1 &&
  cas.MODEL_SLOTS.big_cass.indexOf('M_R_wrist') !== -1);
check('MODEL_SLOTS Enzo has NO M_Tops, HAS M_Outfit / M_Socks / M_U_Acce',
  cas.MODEL_SLOTS.enzo_amore.indexOf('M_Tops') === -1 &&
  ['M_Outfit', 'M_Socks', 'M_U_Acce'].every(function (m) { return cas.MODEL_SLOTS.enzo_amore.indexOf(m) !== -1; }));
check('MODEL_SLOTS counts match the GLBs: Finn 17 / Cass 14 / Elias 19 / Enzo 20',
  cas.MODEL_SLOTS.finn_balor_2019.length === 17 && cas.MODEL_SLOTS.big_cass.length === 14 &&
  cas.MODEL_SLOTS.elias.length === 19 && cas.MODEL_SLOTS.enzo_amore.length === 20);
// --- Per-stage beard variants (§2c): picker DELEGATES to the hair-growth brick ---
check('picker delegates beard variant: Elias 30mm is medium-beard / full-beard',
  (function () { var r = cas.getBeardVariant('elias', 30); return r.ok && r.beardStage === 'medium-beard' && r.beardStyleId === 'full-beard' && r.variant.headColorVariant === 'elias_head_color_medium-beard.dds'; })());
check('picker beard variant: all 6 stages resolve with the right head_color names',
  [0, 1, 10, 30, 80, 150].every(function (mm, i) {
    var r = cas.getBeardVariant('finn_balor_2019', mm);
    var want = ['clean-shaven', 'stubble', 'short-beard', 'medium-beard', 'long-beard', 'very-long-beard'][i];
    return r.ok && r.beardStage === want && r.variant.headColorVariant === 'finn_balor_2019_head_color_' + want + '.dds';
  }));
check('picker beard variant status is to-author (0 of 24 authored)',
  cas.getBeardVariant('enzo_amore', 80).status === 'to-author');
check('picker beard variant refuses unknown fighter',
  cas.getBeardVariant('john_cena', 30).ok === false);
check('picker beard variant refuses bad mm',
  cas.getBeardVariant('elias', 200).ok === false);
check('picker beard variant refuses too-short explicit style (goatee needs 10mm)',
  cas.getBeardVariant('elias', 5, 'goatee').ok === false);
check('picker lists 6 beard variants per fighter',
  cas.listBeardVariants('enzo_amore').count === 6);
console.log('CAS parts tests: ' + passed + ' passed, ' + failed + ' failed');
process.exit(failed ? 1 : 0);
