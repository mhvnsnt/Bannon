// BANNON CAS swap — RECONCILIATION cross-check (2026-11-23, coordinator lane D).
//
// Proves the two swap engines implement the SAME one rule set
// (reconciled 2026-11-22, recorded in both engines' headers):
//   (a) RIGGED HAIR REFUSES cross-model. Elias/Enzo M_Hair carries
//       strand weights (134 / 287 joints); the "unrigged fallback" was
//       the SAME mesh, so no safe fallback exists. Only Finn/Cass
//       (J_Head-only) hair transplants; own-model rigged hair fits;
//       bald/hide always works.
//   (b) CLOTHING IS SHARED-SLOT STRICT. No transplant-ADD: a mesh
//       applies only where the target GLB already has that exact mesh
//       name (case-sensitive). Otherwise refuse MISSING_MESH.
//   (c) BEARD GEOMETRY EXISTS on all 4 models: M_Combinations
//       (front-face overlay) + beard painted into head_color.dds.
//       No mesh NAMED M_Beard. Per-stage variants still missing.
//
// Engine A = verdict-matrix engine (bannon-cas-swap.js): swapPart().
// Engine B = roster/layer engine (src/cas-swap.js): applyPart().
// The two engines answer in different shapes (verdict strings vs
// ok/code objects) and different scopes (A: 12-pair matrices, texture
// verdicts, book-named citations; B: layers/conflicts, persistence,
// 10,000-slot roster). This check asserts they AGREE on every
// disputed case — same allow/refuse, same reason family.
//
// Counting-convention note: A counts weight>0 strand joints
// (Elias 132, Enzo 277); B counts all hair joints incl. 2 zero-
// influence grouping nodes (Elias 134, Enzo 287). Same geometry,
// same refusals, different totals — both numbers are asserted here.
//
// Run: node reconcile-check.cjs  (exit 0 = all agree; no deps, no network)
// Repo layout: this file lives at tools/wwe2k26/bricks/
//   BANNON_CAS_SWAP_RECONCILE_CHECK.cjs next to BANNON_CAS_SWAP.js
//   and cas-swap/src/cas-swap.js; requires are relative to this file.
'use strict';

const A = require('./BANNON_CAS_SWAP.js');
const B = require('./cas-swap/src/cas-swap.js');

let passed = 0, failed = 0;
function check(name, cond, extra) {
  if (cond) { passed++; console.log('  ok  ' + name); }
  else { failed++; console.log('FAIL  ' + name + (extra ? ' — ' + extra : '')); }
}

// --- Engine B helper: fresh roster with one model character. ---
function bChar(sourceModel, name) {
  const roster = B.createRoster();
  const r = B.createCharacter(roster, { name: name || sourceModel, kind: 'model', sourceModel });
  if (!r.ok) throw new Error('setup failed: ' + r.reason);
  return { roster, id: r.character.id };
}

// 1. Rigged hair refuses cross-model in BOTH engines.
const a1 = A.swapPart({ characterId: 'finn_balor_2019', donorId: 'elias', category: 'hairstyles' });
check('A: Elias hair -> Finn REFUSES', a1.ok === false && a1.missingJoints === 132,
  JSON.stringify(a1).slice(0, 200));
const b1 = B.applyPart(...(() => { const c = bChar('finn_balor_2019', 'Finn'); return [c.roster, c.id, 'elias-hair']; })());
check('B: Elias hair -> Finn REFUSES MISSING_JOINTS', b1.ok === false && b1.code === 'MISSING_JOINTS',
  JSON.stringify(b1).slice(0, 200));
check('B: Elias hair -> Finn missing count is 134 (incl. grouping nodes)',
  Array.isArray(b1.missingJoints) && b1.missingJoints.length === 134,
  'got ' + (b1.missingJoints && b1.missingJoints.length));

const a2 = A.swapPart({ characterId: 'elias', donorId: 'enzo_amore', category: 'hairstyles' });
check('A: Enzo hair -> Elias REFUSES (258 missing)', a2.ok === false && a2.missingJoints === 258,
  JSON.stringify(a2).slice(0, 200));
const b2 = B.applyPart(...(() => { const c = bChar('elias', 'Elias'); return [c.roster, c.id, 'enzo-hair']; })());
check('B: Enzo hair -> Elias REFUSES MISSING_JOINTS', b2.ok === false && b2.code === 'MISSING_JOINTS',
  JSON.stringify(b2).slice(0, 200));

// 2. No unrigged fallback exists in EITHER engine: the rigged ids ARE
// the only Elias/Enzo hair parts, and both refuse cross-model.
check('B: elias-hair IS rigged (no unrigged twin)',
  (B.partById('elias-hair') || {}).kind === 'rigged-mesh' &&
  (B.partById('elias-hair') || {}).requiresHairRigOf === 'elias',
  JSON.stringify(B.partById('elias-hair')));
check('B: enzo-hair IS rigged (no unrigged twin)',
  (B.partById('enzo-hair') || {}).kind === 'rigged-mesh' &&
  (B.partById('enzo-hair') || {}).requiresHairRigOf === 'enzo_amore',
  JSON.stringify(B.partById('enzo-hair')));
check('B: no unrigged hair part id exists',
  B.partById('elias-hair-unrigged') === null && B.partById('enzo-hair-unrigged') === null);

// 3. Finn/Cass (J_Head-only) hair transplants in BOTH engines.
const a3 = A.swapPart({ characterId: 'elias', donorId: 'finn_balor_2019', category: 'hairstyles' });
check('A: Finn hair -> Elias PROVEN', a3.ok === true && a3.verdict === 'PROVEN',
  JSON.stringify(a3).slice(0, 200));
const b3 = B.applyPart(...(() => { const c = bChar('elias', 'Elias'); return [c.roster, c.id, 'finn-hair']; })());
check('B: Finn hair -> Elias applies', b3.ok === true, JSON.stringify(b3).slice(0, 200));

// 4. Own-model rigged hair fits in BOTH engines.
const a4 = A.swapPart({ characterId: 'elias', donorId: 'elias', category: 'hairstyles' });
check('A: Elias hair -> Elias PROVEN', a4.ok === true && a4.verdict === 'PROVEN',
  JSON.stringify(a4).slice(0, 200));
const b4 = B.applyPart(...(() => { const c = bChar('elias', 'Elias'); return [c.roster, c.id, 'elias-hair']; })());
check('B: Elias hair -> Elias applies', b4.ok === true, JSON.stringify(b4).slice(0, 200));

// 5. Bald / hide always works (A); bald flag blocks hair in B (same rule, other side).
const a5 = A.swapPart({ characterId: 'finn_balor_2019', donorId: 'elias', category: 'hairstyles', partId: 'bald' });
check('A: bald/hide PROVEN on any model', a5.ok === true && a5.verdict === 'PROVEN',
  JSON.stringify(a5).slice(0, 200));
const bc = bChar('finn_balor_2019', 'Finn');
B.setFlag(bc.roster, bc.id, 'bald', true);
const b5 = B.applyPart(bc.roster, bc.id, 'cass-hair');
check('B: hairstyle on bald-flagged character CONFLICTS', b5.ok === false && b5.code === 'CONFLICT',
  JSON.stringify(b5).slice(0, 200));

// 6. Clothing is shared-slot strict in BOTH engines (no transplant-ADD).
const a6 = A.swapPart({ characterId: 'finn_balor_2019', donorId: 'elias', category: 'clothing', partId: 'M_Tops' });
check('A: Elias tops -> Finn REFUSES (Finn has no M_Tops)', a6.ok === false,
  JSON.stringify(a6).slice(0, 200));
const b6 = B.applyPart(...(() => { const c = bChar('finn_balor_2019', 'Finn'); return [c.roster, c.id, 'elias-tops']; })());
check('B: elias-tops -> Finn REFUSES MISSING_MESH', b6.ok === false && b6.code === 'MISSING_MESH',
  JSON.stringify(b6).slice(0, 200));

const a7 = A.swapPart({ characterId: 'elias', donorId: 'finn_balor_2019', category: 'clothing', partId: 'M_Jacket' });
check('A: Finn jacket -> Elias REFUSES (Elias has no M_Jacket)', a7.ok === false,
  JSON.stringify(a7).slice(0, 200));
const b7 = B.applyPart(...(() => { const c = bChar('elias', 'Elias'); return [c.roster, c.id, 'finn-jacket']; })());
check('B: finn-jacket -> Elias REFUSES MISSING_MESH', b7.ok === false && b7.code === 'MISSING_MESH',
  JSON.stringify(b7).slice(0, 200));

const a8 = A.swapPart({ characterId: 'finn_balor_2019', donorId: 'enzo_amore', category: 'accessories', partId: 'M_Pierce' });
check('A: Enzo pierce -> Finn REFUSES (Finn has no M_Pierce)', a8.ok === false,
  JSON.stringify(a8).slice(0, 200));
const b8 = B.applyPart(...(() => { const c = bChar('finn_balor_2019', 'Finn'); return [c.roster, c.id, 'enzo-pierce']; })());
check('B: enzo-pierce -> Finn REFUSES MISSING_MESH', b8.ok === false && b8.code === 'MISSING_MESH',
  JSON.stringify(b8).slice(0, 200));

const a9 = A.swapPart({ characterId: 'finn_balor_2019', donorId: 'big_cass', category: 'clothing', partId: 'M_Bottoms' });
check('A: Cass bottoms -> Finn REFUSES (Finn has no M_Bottoms)', a9.ok === false,
  JSON.stringify(a9).slice(0, 200));
const b9 = B.applyPart(...(() => { const c = bChar('finn_balor_2019', 'Finn'); return [c.roster, c.id, 'cass-bottoms']; })());
check('B: cass-bottoms -> Finn REFUSES MISSING_MESH', b9.ok === false && b9.code === 'MISSING_MESH',
  JSON.stringify(b9).slice(0, 200));

// 7. Shared-slot clothing APPLIES in both engines.
const a10 = A.swapPart({ characterId: 'big_cass', donorId: 'elias', category: 'clothing', partId: 'M_Bottoms' });
check('A: Elias bottoms -> Cass PROVEN (M_Bottoms shared)', a10.ok === true && a10.verdict === 'PROVEN',
  JSON.stringify(a10).slice(0, 200));
const b10 = B.applyPart(...(() => { const c = bChar('big_cass', 'Cass'); return [c.roster, c.id, 'elias-bottoms']; })());
check('B: elias-bottoms -> Cass applies', b10.ok === true, JSON.stringify(b10).slice(0, 200));

const a11 = A.swapPart({ characterId: 'elias', donorId: 'finn_balor_2019', category: 'clothing', partId: 'M_Shoes' });
check('A: Finn shoes -> Elias PROVEN (M_Shoes shared)', a11.ok === true && a11.verdict === 'PROVEN',
  JSON.stringify(a11).slice(0, 200));
const b11 = B.applyPart(...(() => { const c = bChar('elias', 'Elias'); return [c.roster, c.id, 'finn-shoes']; })());
check('B: finn-shoes -> Elias applies', b11.ok === true, JSON.stringify(b11).slice(0, 200));

// 8. Beard geometry EXISTS in both engines (M_Combinations carrier).
check('A: beard carrier is M_Combinations on all 4',
  A.CATEGORY_MESHES.beard.length === 1 && A.CATEGORY_MESHES.beard[0] === 'M_Combinations');
check('B: BEARD_CARRIER mesh is M_Combinations, painted head_color on all 4',
  B.BEARD_CARRIER.mesh === 'M_Combinations' &&
  /all 4 fighters/.test(B.BEARD_CARRIER.painted));
const b12 = B.applyPart(...(() => { const c = bChar('elias', 'Elias'); return [c.roster, c.id, 'finn-beard']; })());
check('B: finn-beard -> Elias applies (M_Combinations shared)', b12.ok === true,
  JSON.stringify(b12).slice(0, 200));
const a12 = A.swapPart({ characterId: 'elias', donorId: 'finn_balor_2019', category: 'beard', partId: 'full-beard' });
check('A: beard style full-beard on Elias is DATA (style, via hair brick)',
  a12.ok === true && a12.verdict === 'DATA', JSON.stringify(a12).slice(0, 200));
check('A: missing() says beard PRESENT, per-stage variants MISSING',
  /PRESENT/.test(A.missing().beardGeometry) && /per-stage/.test(A.missing().beardGeometry));

// 9. Empty categories refuse in BOTH engines.
const a13 = A.swapPart({ characterId: 'elias', donorId: 'finn_balor_2019', category: 'tattoos' });
check('A: tattoos REFUSE (no geometry)', a13.ok === false, JSON.stringify(a13).slice(0, 150));
const b13 = B.applyPart(...(() => { const c = bChar('elias', 'Elias'); return [c.roster, c.id, 'tattoo-dragon']; })());
check('B: unknown tattoo part REFUSES', b13.ok === false, JSON.stringify(b13).slice(0, 150));

// 10. Book-named people have no model in BOTH engines.
const a14 = A.swapPart({ characterId: 'bannon', donorId: 'finn_balor_2019', category: 'face', partId: 'M_Head' });
check('A: Bannon/Marquis mesh swap REFUSES (no model)', a14.ok === false,
  JSON.stringify(a14).slice(0, 150));
const rb = B.createRoster();
const cb = B.createCharacter(rb, { name: 'Bannon', kind: 'book-named' });
const b14 = B.applyPart(rb, cb.character.id, 'finn-head');
check('B: book-named mesh swap REFUSES NO_MODEL',
  b14.ok === false && b14.code === 'NO_MODEL', JSON.stringify(b14).slice(0, 150));

// 11. Both engines use the corrected MODEL mesh tables (not the wrong
// CAS-parts MODEL_SLOTS): Finn has no M_Tops, Cass has no M_Tops,
// Enzo has no M_Tops; Elias has M_transB_eyeshadow + M_Head_Caruncle.
check('A: Finn/Cass/Enzo have no M_Tops; Elias has eyeshadow+caruncle',
  !A.MODEL_MESHES.finn_balor_2019.includes('M_Tops') &&
  !A.MODEL_MESHES.big_cass.includes('M_Tops') &&
  !A.MODEL_MESHES.enzo_amore.includes('M_Tops') &&
  A.MODEL_MESHES.elias.includes('M_transB_eyeshadow') &&
  A.MODEL_MESHES.elias.includes('M_Head_Caruncle'));
const Binv = require('./cas-swap/src/inventory.js');
check('B inventory: Finn/Cass/Enzo have no M_Tops; Elias has eyeshadow+caruncle',
  !Binv.MODELS.finn_balor_2019.meshes.includes('M_Tops') &&
  !Binv.MODELS.big_cass.meshes.includes('M_Tops') &&
  !Binv.MODELS.enzo_amore.meshes.includes('M_Tops') &&
  Binv.MODELS.elias.meshes.includes('M_transB_eyeshadow') &&
  Binv.MODELS.elias.meshes.includes('M_Head_Caruncle'));

console.log(`\n${passed} passed, ${failed} failed`);
process.exit(failed ? 1 : 0);
