// Tests for BANNON_CAS_SWAP — headless, no network, no GLB reads.
// Ground truth is the measured tables encoded in the brick (see
// ../bannon-cas-swappable-inventory.md for the measurement method).
// Run: node bannon-cas-swap.test.cjs
'use strict';
var S = require('./bannon-cas-swap.js');
var H = require('../bannon-hair-growth-bricks/bannon-hair-growth.js');
var passed = 0, failed = 0;
function check(name, cond, extra) {
  if (cond) { passed++; }
  else { failed++; console.log('FAIL: ' + name + (extra ? ' :: ' + JSON.stringify(extra) : '')); }
}
function isRefusal(r, needle) {
  return !r.ok && r.reason && (!needle || r.reason.indexOf(needle) !== -1);
}

// --- 0. Shape -------------------------------------------------------------
check('16 categories', S.listCategories().length === 16);
check('categories include every task category',
  ['clothing', 'hairstyles', 'beard', 'skin', 'hair', 'tattoos', 'eyes',
   'eyebrows', 'eyelashes', 'eye color', 'teeth', 'face', 'body',
   'accessories', 'masks', 'face paint'].every(function (c) { return S.listCategories().indexOf(c) !== -1; }));
check('8 characters (4 model + 1 custom + 3 book)', S.listCharacters().length === 8);
check('unknown character fails', S.swapPart({ characterId: 'john_cena', category: 'face' }).ok === false);
check('unknown category fails', S.swapPart({ characterId: 'elias', category: 'wings' }).ok === false);

// --- 1. Same-character: every geometry category has a part on at least one model
// (Finn has NO accessory mesh — his wrist/kneepad/elbowpad meshes count
// under clothing — so his own-accessories call refuses; the other 3 pass.)
var geoCats = ['clothing', 'hairstyles', 'eyes', 'eyelashes', 'teeth', 'face', 'body', 'accessories'];
['finn_balor_2019', 'big_cass', 'elias', 'enzo_amore'].forEach(function (id) {
  geoCats.forEach(function (cat) {
    if (id === 'finn_balor_2019' && cat === 'accessories') { return; }
    var r = S.swapPart({ characterId: id, donorId: id, category: cat });
    check('own ' + cat + ' on ' + id + ' PROVEN', r.ok && r.verdict === 'PROVEN', r);
  });
});
check('own accessories on Finn REFUSED (Finn has no accessory mesh)',
  isRefusal(S.swapPart({ characterId: 'finn_balor_2019', donorId: 'finn_balor_2019', category: 'accessories' }), 'has no mesh for accessories'));

// --- 2. Cross-character PROVEN (shared-slot only, reconciled) ---
// Every pair below is a mesh the RECIPIENT already has in its GLB.
// Transplant-ADD pairs that used to be listed here now refuse — see §2b.
var provenPairs = [
  // hairstyles: rig-less hair transplants anywhere
  ['hairstyles', 'finn_balor_2019', 'elias', 'M_Hair'],
  ['hairstyles', 'finn_balor_2019', 'enzo_amore', 'M_Hair'],
  ['hairstyles', 'big_cass', 'finn_balor_2019', 'M_Hair'],
  ['hairstyles', 'big_cass', 'enzo_amore', 'M_Hair'],
  // clothing: shared meshes only
  ['clothing', 'enzo_amore', 'finn_balor_2019', 'M_Shoes'],
  // face / body / eyes / teeth (all four share these meshes)
  ['face', 'finn_balor_2019', 'enzo_amore', 'M_Head'],
  ['body', 'big_cass', 'finn_balor_2019', 'M_Body'],
  ['eyes', 'elias', 'big_cass', 'M_EYE'],
  ['eyes', 'enzo_amore', 'finn_balor_2019', 'M_EYE'],
  ['teeth', 'elias', 'big_cass', 'M_Teeth'],
  ['teeth', 'finn_balor_2019', 'enzo_amore', 'M_Teeth'],
  // accessories: shared wrist meshes only
  ['accessories', 'elias', 'finn_balor_2019', 'M_L_Wrist'],
  ['accessories', 'enzo_amore', 'elias', 'M_R_Wrist']
];
provenPairs.forEach(function (p) {
  var r = S.swapPart({ characterId: p[2], donorId: p[1], category: p[0], partId: p[3] });
  check('PROVEN ' + p[0] + ': ' + p[1] + ' -> ' + p[2] + ' (' + p[3] + ')',
    r.ok && r.verdict === 'PROVEN', r);
});

// --- 2b. RECONCILED refusals: transplant-ADD is retired ---
// These pairs were PROVEN under the old transplant-ADD rule. Under the
// shared-slot-strict rule they refuse: the recipient GLB lacks the mesh
// (or the exact name, case-sensitive) and there is no refit step in hand.
var refusedPairs = [
  // clothing: mesh exists only on the donor's model
  ['clothing', 'elias', 'finn_balor_2019', 'M_Tops'],
  ['clothing', 'finn_balor_2019', 'elias', 'M_Jacket'],
  ['clothing', 'big_cass', 'finn_balor_2019', 'M_Bottoms'],
  ['clothing', 'enzo_amore', 'big_cass', 'M_Outfit'],
  ['clothing', 'enzo_amore', 'finn_balor_2019', 'M_Socks'],
  // M_H_Other exists only on Elias
  ['hairstyles', 'elias', 'finn_balor_2019', 'M_H_Other'],
  // eyelashes: case differs (M_TransB vs M_transB) — different meshes
  ['eyelashes', 'big_cass', 'elias', 'M_TransB_eyelash'],
  ['eyelashes', 'finn_balor_2019', 'enzo_amore', 'M_TransB_eyelash'],
  // accessories: mesh exists only on the donor's model (incl. case trap)
  ['accessories', 'enzo_amore', 'finn_balor_2019', 'M_Pierce'],
  ['accessories', 'elias', 'finn_balor_2019', 'M_U_Acce'],
  ['accessories', 'big_cass', 'elias', 'M_U_acce']
];
refusedPairs.forEach(function (p) {
  var r = S.swapPart({ characterId: p[2], donorId: p[1], category: p[0], partId: p[3] });
  check('REFUSED (shared-slot) ' + p[0] + ': ' + p[1] + ' -> ' + p[2] + ' (' + p[3] + ')',
    isRefusal(r, 'does not exist on'), r);
});

// --- 3. Cross-character REFUSED: rigged hair (exact missing counts) ---
var hairRefusals = [
  ['elias', 'finn_balor_2019', 132], ['elias', 'big_cass', 132],
  ['elias', 'enzo_amore', 108],
  ['enzo_amore', 'finn_balor_2019', 277], ['enzo_amore', 'big_cass', 277],
  ['enzo_amore', 'elias', 258]
];
hairRefusals.forEach(function (p) {
  var r = S.swapPart({ characterId: p[1], donorId: p[0], category: 'hairstyles' });
  check('REFUSED hair: ' + p[0] + ' -> ' + p[1] + ' missing ' + p[2],
    isRefusal(r) && r.missingJoints === p[2], r);
});
check('Elias hair on Finn names the reason (0 hair joints)',
  isRefusal(S.swapPart({ characterId: 'finn_balor_2019', donorId: 'elias', category: 'hairstyles' }), '132'));

// Bald (hide hair) works everywhere, including rigged models.
['finn_balor_2019', 'big_cass', 'elias', 'enzo_amore'].forEach(function (id) {
  var r = S.swapPart({ characterId: id, category: 'hairstyles', partId: 'bald' });
  check('bald/hide hair PROVEN on ' + id, r.ok && r.verdict === 'PROVEN', r);
});

// --- 4. Beard: geometry EXISTS (M_Combinations + painted head_color) ---
// RECONCILED 2026-11-22: a bare beard call refuses only because no STYLE
// was named — the reason must name the carrier, never "no beard mesh".
['finn_balor_2019', 'big_cass', 'elias', 'enzo_amore'].forEach(function (id) {
  var r = S.swapPart({ characterId: id, donorId: 'big_cass', category: 'beard' });
  check('REFUSED beard with no style named on ' + id, isRefusal(r, 'M_Combinations'), r);
});
check('REQUIRED case: Big Cass beard on Enzo names the M_Combinations carrier',
  isRefusal(S.swapPart({ characterId: 'enzo_amore', donorId: 'big_cass', category: 'beard' }), 'M_Combinations'));
check('beard carrier is M_Combinations on all 4 (describeCategory)',
  S.describeCategory('beard').meshes.indexOf('M_Combinations') !== -1 &&
  S.describeCategory('beard').note.indexOf('beard geometry EXISTS') !== -1);
check('beard STYLE assigns as DATA (hair-growth brick lists)',
  (function () { var r = S.swapPart({ characterId: 'enzo_amore', category: 'beard', partId: 'full-beard' }); return r.ok && r.verdict === 'DATA'; })());
check('unknown beard style fails',
  S.swapPart({ characterId: 'elias', category: 'beard', partId: 'wizard-beard' }).ok === false);

// --- 5. Texture categories ---
check('eye color Finn->Cass TEXTURE',
  (function () { var r = S.swapPart({ characterId: 'big_cass', donorId: 'finn_balor_2019', category: 'eye color' }); return r.ok && r.verdict === 'TEXTURE'; })());
check('skin Finn->Elias TEXTURE',
  (function () { var r = S.swapPart({ characterId: 'elias', donorId: 'finn_balor_2019', category: 'skin' }); return r.ok && r.verdict === 'TEXTURE'; })());
check('hair color Enzo->Finn TEXTURE (only Enzo has hair_color.dds)',
  (function () { var r = S.swapPart({ characterId: 'finn_balor_2019', donorId: 'enzo_amore', category: 'hair' }); return r.ok && r.verdict === 'TEXTURE'; })());
check('REFUSED hair color Finn->Enzo (Finn has no hair_color.dds)',
  isRefusal(S.swapPart({ characterId: 'enzo_amore', donorId: 'finn_balor_2019', category: 'hair' }), 'no hair_color.dds'));
check('face paint Enzo->Finn UNVERIFIED (carrier meaning unproven)',
  (function () { var r = S.swapPart({ characterId: 'finn_balor_2019', donorId: 'enzo_amore', category: 'face paint' }); return r.ok && r.verdict === 'UNVERIFIED'; })());
check('REFUSED face paint Finn->Enzo (no combinations_color.dds)',
  isRefusal(S.swapPart({ characterId: 'enzo_amore', donorId: 'finn_balor_2019', category: 'face paint' }), 'no combinations_color.dds'));
check('face paint onto Elias carries the static-overlay warning',
  (function () { var r = S.swapPart({ characterId: 'elias', donorId: 'enzo_amore', category: 'face paint' }); return r.ok && r.caveat.indexOf('static vector root') !== -1; })());

// --- 6. No-geometry categories refuse everywhere ---
['tattoos', 'eyebrows', 'masks'].forEach(function (cat) {
  ['finn_balor_2019', 'big_cass', 'elias', 'enzo_amore'].forEach(function (id) {
    var r = S.swapPart({ characterId: id, category: cat });
    check('REFUSED ' + cat + ' on ' + id, isRefusal(r), r);
  });
});
check('eyebrow refusal names the bundled alternative',
  isRefusal(S.swapPart({ characterId: 'elias', category: 'eyebrows' }), 'bundled with a skin-texture swap'));
check('tattoo refusal names the supply (image slots)',
  (function () { var r = S.swapPart({ characterId: 'elias', category: 'tattoos' }); return !r.ok && r.supply && r.supply.indexOf('Create-An-Image') !== -1; })());
check('mask refusal names Vega Mask supply',
  (function () { var r = S.swapPart({ characterId: 'elias', category: 'masks' }); return !r.ok && r.supply && r.supply.indexOf('Vega Mask') !== -1; })());

// --- 7. Body/face morph refused (0 morph targets); whole-mesh swap proven ---
check('body mesh swap PROVEN (whole M_Body)',
  (function () { var r = S.swapPart({ characterId: 'elias', donorId: 'big_cass', category: 'body' }); return r.ok && r.verdict === 'PROVEN'; })());
check('face morph has no mechanism (describeCategory says so)',
  S.describeCategory('face').note.indexOf('No morph targets exist') !== -1);
check('body morph has no mechanism (describeCategory says so)',
  S.describeCategory('body').note.indexOf('No morph targets exist') !== -1);

// --- 8. Full matrix counts per category ---
var expected = {
  clothing: { proven: 7, refused: 5 }, hairstyles: { proven: 6, refused: 6 },
  eyes: { proven: 12, refused: 0 }, eyelashes: { proven: 4, refused: 8 },
  teeth: { proven: 12, refused: 0 }, face: { proven: 12, refused: 0 },
  body: { proven: 12, refused: 0 }, accessories: { proven: 2, refused: 10 },
  beard: { proven: 0, refused: 12 }, tattoos: { proven: 0, refused: 12 },
  masks: { proven: 0, refused: 12 }, eyebrows: { proven: 0, refused: 12 },
  skin: { proven: 0, refused: 0 }, 'eye color': { proven: 0, refused: 0 },
  hair: { proven: 0, refused: 0 }, 'face paint': { proven: 0, refused: 0 }
};
// NOTE on the non-12 counts (RECONCILED 2026-11-22, shared-slot strict):
// hairstyles is 6/6 because only the two rig-less hairs (Finn, Cass)
// transplant — the two rigged hairs refuse on all 3 foreign recipients.
// Clothing is 7/5: only recipients that already have the donor's first
// clothing mesh pass (M_Shoes everywhere; M_Bottoms Cass/Elias/Enzo;
// M_Tops Elias-only). Accessories is 2/10: Finn as DONOR has no
// accessory mesh at all, Cass's M_U_acce matches nobody exactly, and
// only Elias/Enzo M_U_Acce swaps land (on each other). Eyelashes is
// 4/8: the case split (M_TransB vs M_transB) means same-case pairs only.
// Beard is 0/12 in the matrix because a bare beard call names no style;
// beard STYLE assigns DATA (see §4) and the M_Combinations beard mesh
// swaps shared-slot (see the src engine's beard tests).
Object.keys(expected).forEach(function (cat) {
  var m = S.swapMatrix(cat);
  var e = expected[cat];
  if (cat === 'skin' || cat === 'eye color') {
    check('matrix ' + cat + ': 12/12 TEXTURE', m.texture === 12 && m.pairs === 12, m);
  } else if (cat === 'hair') {
    check('matrix hair: 3 TEXTURE (Enzo donor) + 9 REFUSED', m.texture === 3 && m.refused === 9, m);
  } else if (cat === 'face paint') {
    check('matrix face paint: 3 UNVERIFIED (Enzo donor) + 9 REFUSED', m.unverified === 3 && m.refused === 9, m);
  } else {
    check('matrix ' + cat + ': proven ' + e.proven + ' refused ' + e.refused,
      m.proven === e.proven && m.refused === e.refused, m);
  }
});

// --- 9. Custom character: data only ---
var cc = S.createCustomCharacter('Test Custom');
check('createCustomCharacter ok, data-only', cc.ok && cc.character.kind === 'data-only', cc);
check('custom hairstyle assigns DATA',
  (function () { var r = S.swapPart({ characterId: 'custom', category: 'hairstyles', partId: 'mohawk' }); return r.ok && r.verdict === 'DATA'; })());
check('custom beard assigns DATA',
  (function () { var r = S.swapPart({ characterId: 'custom', category: 'beard', partId: 'goatee' }); return r.ok && r.verdict === 'DATA'; })());
check('custom clothing assigns DATA',
  (function () { var r = S.swapPart({ characterId: 'custom', category: 'clothing', partId: 'sf-ryu-top' }); return r.ok && r.verdict === 'DATA'; })());
check('custom face mesh swap REFUSED (no model) — explicit M_Head requested',
  isRefusal(S.swapPart({ characterId: 'custom', category: 'face', partId: 'M_Head' }), 'no model'));
check('custom face bare call is a DATA record (no geometry requested)',
  (function () { var r = S.swapPart({ characterId: 'custom', category: 'face' }); return r.ok && r.verdict === 'DATA'; })());
check('custom eye color assigns DATA (a colour value, no texture file needed)',
  (function () { var r = S.swapPart({ characterId: 'custom', category: 'eye color', partId: 'brown' }); return r.ok && r.verdict === 'DATA'; })());
check('custom tattoo REFUSED even in data (no design to assign)',
  isRefusal(S.swapPart({ characterId: 'custom', category: 'tattoos' }), 'nothing to assign'));
check('custom eyebrows REFUSED even in data (no brow part to assign)',
  isRefusal(S.swapPart({ characterId: 'custom', category: 'eyebrows' }), 'nothing to assign'));

// --- 10. Book-named people: data only, names only, no models ---
['bannon', 'finxsse', 'maime'].forEach(function (id) {
  check(id + ' is data-only, book-named',
    S.getCharacter(id).kind === 'data-only' && S.getCharacter(id).book === true);
  check(id + ' hairstyle DATA',
    (function () { var r = S.swapPart({ characterId: id, category: 'hairstyles', partId: 'short-crop' }); return r.ok && r.verdict === 'DATA'; })());
  check(id + ' beard DATA',
    (function () { var r = S.swapPart({ characterId: id, category: 'beard', partId: 'short-beard' }); return r.ok && r.verdict === 'DATA'; })());
  check(id + ' face mesh REFUSED (no model) — explicit M_Head requested',
    isRefusal(S.swapPart({ characterId: id, category: 'face', partId: 'M_Head' }), 'no model'));
  check(id + ' face bare call is a DATA record',
    (function () { var r = S.swapPart({ characterId: id, category: 'face' }); return r.ok && r.verdict === 'DATA'; })());
  check(id + ' tattoo REFUSED (no file in hand, nothing to assign)',
    isRefusal(S.swapPart({ characterId: id, category: 'tattoos' }), 'nothing to assign'));
});
check('Bannon note records persona-not-separate-body',
  S.getCharacter('bannon').note.indexOf('not a separate body') !== -1);
check('Maime wire mask assigns DATA (book fact, no mesh)',
  (function () { var r = S.swapPart({ characterId: 'maime', category: 'masks', partId: 'wire-mask' }); return r.ok && r.verdict === 'DATA' && r.note.indexOf('NO mesh') !== -1; })());
check('Vega Mask refuses MISSING (DLC not in hand)',
  (function () { var r = S.swapPart({ characterId: 'maime', category: 'masks', partId: 'sf-vega-mask' }); return !r.ok && r.status === 'MISSING'; })());
check('data-only donor cannot supply a mesh (Finxsse hair -> Finn)',
  isRefusal(S.swapPart({ characterId: 'finn_balor_2019', donorId: 'finxsse', category: 'hairstyles' }), 'has no model'));

// --- 11. Hair-growth brick integration (length gates, dye) ---
S.setHairGrowth(H);
check('hair-growth injected',
  (function () { var r = S.setHairGrowth(H); return r.ok && r.injected; })());
check('long style on 15mm probe REFUSES via hair-growth length gate',
  (function () { var r = S.swapPart({ characterId: 'finn_balor_2019', category: 'hairstyles', partId: 'long' }); return !r.ok && r.reason.indexOf('length gate') !== -1; })());
check('buzz style on 15mm probe assigns DATA',
  (function () { var r = S.swapPart({ characterId: 'elias', category: 'hairstyles', partId: 'buzz' }); return r.ok && r.verdict === 'DATA'; })());
check('dye assigns DATA (11 Bannon-original colours)',
  (function () { var r = S.swapPart({ characterId: 'elias', category: 'hair', partId: 'blue' }); return r.ok && r.verdict === 'DATA'; })());
check('hair-growth brick itself passes its own numbers (RDR2 curve, no linear rate)',
  H.GROWTH.curve.indexOf('RDR2 decelerating') !== -1 &&
  H.GROWTH.scalpMmPerDay === undefined && H.GROWTH.beardMmPerDay === undefined &&
  H.RDR2_DAYS_PER_STAGE.join(',') === '2,2,4,8,12,20,20');
S.setHairGrowth(null);

// --- 12. Missing list + summary ---
var miss = S.missing();
check('missing() names the beard carrier (geometry PRESENT) + what is still missing',
  miss.beardGeometry.indexOf('M_Combinations') !== -1 &&
  miss.beardGeometry.indexOf('per-stage head_color variants') !== -1);
check('missing() names morph targets', miss.morphTargets.indexOf('MISSING') === 0);
check('missing() names render proof gap', miss.renderProof.indexOf('MISSING') === 0);
check('summary: 16 categories, 8 characters, 4+4',
  (function () { var s = S.summary(); return s.categories === 16 && s.characters === 8 && s.modelBacked === 4 && s.dataOnly === 4; })());

console.log('CAS swap tests: ' + passed + ' passed, ' + failed + ' failed');
process.exit(failed ? 1 : 0);
