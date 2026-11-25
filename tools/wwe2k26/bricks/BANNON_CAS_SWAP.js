// Bannon universal part swap — draft brick (owner order 2026-11-22, Lane 3).
// Workspace only. Not merged, not appended, not live. Namespace BANNON_CAS_SWAP.
//
// RECONCILED 2026-11-22 — ONE rule set, shared with src/cas-swap.js
// (the roster/layer engine). The two engines used to disagree; they no
// longer do:
//   (a) RIGGED HAIR REFUSES cross-model. Elias/Enzo M_Hair is driven by
//       134 / 287 strand joints; the "unrigged fallback" was the SAME
//       mesh, so there was no safe fallback — its weights still point
//       at strand joints the target lacks. Only Finn/Cass (J_Head-only)
//       hair transplants, own-model rigged hair fits, bald always works.
//   (b) CLOTHING IS SHARED-SLOT STRICT. A mesh applies only onto a
//       target that already has that exact mesh name in its GLB
//       (case-sensitive). The old transplant-ADD rule is RETIRED: the
//       meshes are baked per model with no refit step in hand, so an
//       ADD would clip/float and invent a fit. Refuse MISSING_MESH.
//   (c) BEARD GEOMETRY EXISTS on all 4 models: M_Combinations
//       (front-face chin-to-brow overlay) + painted beard in
//       head_color.dds. The old "no beard mesh" claim is RETIRED — it
//       searched names only. Still missing: per-stage head_color
//       variants + the region mapping inside M_Combinations.
//   (d) SWAP LOGIC USES THE GLB MATRIX (MODEL_MESHES below, re-measured
//       from the GLBs), never the parallel CAS-parts lane's MODEL_SLOTS
//       table, which is wrong in 4+ places (Finn has no M_Tops /
//       M_U_Acce / M_L_a_acce / M_R_wrist; Cass has no M_Tops /
//       M_U_Acce; Enzo has no M_Tops).
//
// VERDICTS (a swap returns one of these; nothing is faked):
//   'PROVEN'     mesh exists on donor (+ recipient slot or as an add) AND
//                every weight>0 driving joint exists in recipient skin.
//   'TEXTURE'    no geometry swap; a texture file exists for donor and
//                recipient — file-level swap only. UV layout NOT measured.
//   'DATA'       no geometry/texture in hand; data-layer assignment only
//                (Bannon-original style lists / catalog names / book names).
//   'UNVERIFIED' a file/mesh exists but what it MEANS is unproven
//                (combinations = beard? face paint? other overlay?).
//   'REFUSED'    ok:false — exact reason + supply, never a silent fallback.
//
// LABELLING CONTRACT (same as the hair-growth brick)
// - Hair/beard styles, dye colours, growth rates and the 10,000-slot attire
//   cap are BANNON-DEFINED (hair-growth brick), not 2K26 values. 2K26 has
//   no hair growth and no Hair vs Hair match type.
// - 2K26 suite structure (200 CAS slots, 2,000 image slots, 60+40 layers,
//   2 attire slots per superstar) is cited from the public-source lane,
//   not re-measured here.
// - REFUSE CONTRACT: anything unknown / impossible returns
//   {ok:false, status:'MISSING'|'BLOCKED'|'INVALID', reason, supply} —
//   values are never invented.

'use strict';

function fail(reason, extra) {
  var r = { ok: false, status: 'INVALID', reason: reason };
  if (extra) { Object.keys(extra).forEach(function (k) { r[k] = extra[k]; }); }
  return r;
}
function refuse(reason, extra) {
  var r = { ok: false, status: 'MISSING', reason: reason };
  if (extra) { Object.keys(extra).forEach(function (k) { r[k] = extra[k]; }); }
  return r;
}
function clone(o) { return JSON.parse(JSON.stringify(o)); }

// ---------------------------------------------------------------------------
// 1. Categories — the 16, in task order
// ---------------------------------------------------------------------------
var CATEGORIES = [
  'clothing', 'hairstyles', 'beard', 'skin', 'hair', 'tattoos',
  'eyes', 'eyebrows', 'eyelashes', 'eye color', 'teeth', 'face',
  'body', 'accessories', 'masks', 'face paint'
];

// ---------------------------------------------------------------------------
// 2. Measured geometry — mesh lists per model (re-measured 2026-11-23)
// ---------------------------------------------------------------------------
var MODEL_MESHES = {
  finn_balor_2019: ['M_EYE', 'M_Teeth', 'M_MouthBag', 'M_Tongue',
    'M_TransB_eyelash', 'M_Body', 'M_Head', 'M_R_Wrist', 'M_Shoes',
    'M_R_Elbowpad', 'M_Underwear', 'M_R_Kneepad', 'M_L_Kneepad',
    'M_Jacket', 'M_Combinations', 'M_Hair', 'M_L_Wrist'],
  big_cass: ['M_EYE', 'M_Teeth', 'M_Tongue', 'M_MouthBag',
    'M_TransB_eyelash', 'M_Head', 'M_Body', 'M_Bottoms', 'M_Combinations',
    'M_Hair', 'M_L_a_acce', 'M_R_wrist', 'M_Shoes', 'M_U_acce'],
  elias: ['M_EYE', 'M_Head_Caruncle', 'M_Body', 'M_Tongue', 'M_Teeth',
    'M_Head', 'M_MouthBag', 'M_transB_eyeshadow', 'M_transB_eyelash',
    'M_H_Other', 'M_U_Acce', 'M_U_Acce2', 'M_Tops', 'M_L_Wrist',
    'M_R_Wrist', 'M_Bottoms', 'M_Shoes', 'M_Combinations', 'M_Hair'],
  enzo_amore: ['M_Head', 'M_Body', 'M_EYE', 'M_Head_Caruncle',
    'M_transB_eyelash', 'M_Teeth', 'M_Tongue', 'M_MouthBag', 'M_Pierce',
    'M_Combinations', 'M_L_Wrist', 'M_R_Wrist', 'M_L_A_Acce',
    'M_R_A_Acce', 'M_Bottoms', 'M_Socks', 'M_Shoes', 'M_Hair',
    'M_Outfit', 'M_U_Acce']
};

// Which mesh(es) carry each geometry category. 'mesh' is the donor mesh.
// RECONCILED 2026-11-22 — SHARED-SLOT STRICT: a mesh applies only onto
// a recipient that already has that exact mesh name in its GLB. A
// recipient without the mesh REFUSES (MISSING_MESH) — no transplant-ADD.
// (The old ADD rule is retired: baked per-model meshes with no refit
// step in hand would clip/float, and an ADD invents a fit.)
var CATEGORY_MESHES = {
  clothing: ['M_Tops', 'M_Bottoms', 'M_Shoes', 'M_Jacket', 'M_Underwear',
    'M_Socks', 'M_Outfit', 'M_L_Wrist', 'M_R_Wrist', 'M_R_wrist',
    'M_L_Kneepad', 'M_R_Kneepad', 'M_R_Elbowpad'],
  hairstyles: ['M_Hair', 'M_H_Other'],
  eyes: ['M_EYE'],
  eyelashes: ['M_TransB_eyelash', 'M_transB_eyelash'],
  teeth: ['M_Teeth'],
  face: ['M_Head'],
  body: ['M_Body'],
  accessories: ['M_U_Acce', 'M_U_Acce2', 'M_U_acce', 'M_L_a_acce',
    'M_L_A_Acce', 'M_R_A_Acce', 'M_Pierce', 'M_Head_Caruncle'],
  beard: ['M_Combinations'], // RECONCILED: beard carrier IS M_Combinations (all 4 models) + painted head_color.dds. No mesh NAMED M_Beard — the geometry is real anyway. Beard-zone verts Finn 460 / Cass 334 / Elias 1360 / Enzo 1145; rigid to J_Head; no beard joint.
  tattoos: [], // no tattoo mesh
  masks: [], // no mask mesh
  eyebrows: [], // no brow mesh/node
  skin: [], // skin is texture + vertex colour, not a mesh
  hair: [], // hair colour/length is texture + data, not a mesh swap
  'eye color': [], // texture only
  'face paint': [] // no paint mesh; candidate carrier M_Combinations, unverified
};

// M_Hair cross-character joint compat, MEASURED from JOINTS_0 + WEIGHTS_0
// (weight>0, excluding the static 'vector' root). Value = driving joints
// the recipient skin does NOT have. Every other mesh in the 4x4 matrix has
// zero missing joints on every recipient — only M_Hair fails.
var HAIR_MISSING_JOINTS = {
  finn_balor_2019: { finn_balor_2019: 0, big_cass: 0, elias: 0, enzo_amore: 0 },
  big_cass:        { finn_balor_2019: 0, big_cass: 0, elias: 0, enzo_amore: 0 },
  elias:           { finn_balor_2019: 132, big_cass: 132, elias: 0, enzo_amore: 108 },
  enzo_amore:      { finn_balor_2019: 277, big_cass: 277, elias: 258, enzo_amore: 0 }
};
var HAIR_TOTAL_JOINTS = {
  finn_balor_2019: 2, big_cass: 1, elias: 133, enzo_amore: 279
};

// ---------------------------------------------------------------------------
// 3. Measured textures — color maps only (presence per character)
// ---------------------------------------------------------------------------
var COLOR_TEXTURES = {
  finn_balor_2019: ['head_color', 'body_color', 'eye_color',
    'eyelash_color', 'jacket_color', 'shoes_color', 'underwear_color',
    'l_wrist_color', 'r_wrist_color', 'l_kneepad_color',
    'r_kneepad_color', 'r_elbowpad_color'],
  big_cass: ['head_color', 'body_color', 'eye_color', 'eyelash_color',
    'bottoms_color', 'shoes_color', 'u_acce_color', 'l_a_Acce_color',
    'r_wrist_color'],
  elias: ['head_color', 'body_color', 'eye_color', 'eyelash_color',
    'tops_color', 'bottoms_color', 'shoes_color', 'u_acce_color',
    'u_acce2_color', 'l_wrist_color', 'r_wrist_color', 'h_other_color'],
  enzo_amore: ['head_color', 'body_color', 'eye_color', 'eye_l_color',
    'eye_r_color', 'eyelash_color', 'hair_color', 'hair_ALPHA_color',
    'combinations_color', 'combinations_ALPHA_color', 'bottoms_color',
    'shoes_color', 'socks_color', 'outfit_color', 'pierce_color',
    'u_acce_color', 'u_acce1_color', 'l_a_acce_color', 'r_a_acce_color',
    'l_wrist_color', 'r_wrist_color']
};
// Texture that colours each texture-only category.
var CATEGORY_TEXTURES = {
  skin: ['head_color', 'body_color'],
  hair: ['hair_color'], // hair COLOUR. Length/style live in the hair brick.
  'eye color': ['eye_color'],
  'face paint': ['combinations_color'] // carrier UNVERIFIED (see §5)
};

// ---------------------------------------------------------------------------
// 4. Characters — 4 model-backed + 1 custom + 3 book-named (data-only)
// ---------------------------------------------------------------------------
var CHARACTERS = {
  finn_balor_2019: { id: 'finn_balor_2019', name: 'Finn Bálor 2019',
    kind: 'model', glb: 'bannon-list3-work/glb/finn_balor_2019.glb',
    glbBytes: 3551084, skinJoints: 177, nodes: 195, meshes: 17, tris: 71927 },
  big_cass: { id: 'big_cass', name: 'Big Cass', kind: 'model',
    glb: 'bannon-list3-work/glb/big_cass.glb', glbBytes: 4040840,
    skinJoints: 175, nodes: 190, meshes: 14, tris: 90344 },
  elias: { id: 'elias', name: 'Elias', kind: 'model',
    glb: 'bannon-list3-work/glb/elias.glb', glbBytes: 3706116,
    skinJoints: 310, nodes: 330, meshes: 19, tris: 72333,
    note: '132-joint hair rig' },
  enzo_amore: { id: 'enzo_amore', name: 'Enzo Amore', kind: 'model',
    glb: 'bannon-list3-work/glb/enzo_amore.glb', glbBytes: 3580532,
    skinJoints: 462, nodes: 483, meshes: 20, tris: 72224,
    note: '285-joint hair rig (mostly 1-2-node tufts); nose piercing' },
  custom: { id: 'custom', name: 'Custom character', kind: 'data-only',
    note: 'No model in hand — part assignment works at the data layer only; every mesh/texture swap refuses.' },
  bannon: { id: 'bannon', name: 'Bannon / Marquis Deshaun Whitacre',
    kind: 'data-only', book: true,
    note: 'Book-named. "Bannon" is Marquis Deshaun Whitacre\'s persona / defense mechanism, not a separate body (Book 1 notes; cast file: Marquis Whitacre, The Free Agent, Protagonist/Redeemed Anti-Hero). No model in hand.' },
  finxsse: { id: 'finxsse', name: 'Finxsse', kind: 'data-only', book: true,
    note: 'Book-named. Cast file: AWE Asset, "The Street Avenger (Independent brawler)", Independent Variable; Book 5 Level 99 Team Resistance with Maime. No model in hand.' },
  maime: { id: 'maime', name: 'Maime', kind: 'data-only', book: true,
    note: 'Book-named. Book 5 Level 99: "Maime turned around, the wire mask glinting in the drone light"; Team Resistance; runs SUNDAY NIGHT CORE UNLOCKED pirate feed; also the inner antagonist voice born in the jail cell — a part of Marquis, not a separate body. Wire mask is a book fact with NO mesh in hand. No model in hand.' }
};

// Hair/beard style lists live in the hair-growth brick (Bannon-original).
// The swap brick references them by id; length gates are enforced by that
// brick when it is injected via setHairGrowth(). Without it, style swaps
// are DATA verdicts and length is explicitly not checked.
var HAIR_STYLE_IDS = ['bald', 'buzz', 'crew', 'short-crop', 'medium',
  'long', 'very-long', 'ponytail', 'mohawk', 'topknot'];
var BEARD_STYLE_IDS = ['clean-shaven', 'stubble', 'soul-patch',
  'moustache-only', 'goatee', 'short-beard', 'mutton-chops', 'full-beard',
  'long-beard', 'very-long-beard'];
var DYE_COLORS = ['natural', 'black', 'brown', 'blonde', 'red', 'grey',
  'white', 'blue', 'purple', 'green', 'pink'];

var hairGrowth = null; // injected BANNON_HAIR_GROWTH api (optional)
function setHairGrowth(api) { hairGrowth = api || null; return { ok: true, injected: !!hairGrowth }; }

// ---------------------------------------------------------------------------
// 5. Swap engine
// ---------------------------------------------------------------------------
function listCategories() { return CATEGORIES.slice(); }
function getCharacter(id) {
  var c = CHARACTERS[id];
  if (!c) { return null; }
  return clone(c);
}
function listCharacters() {
  return Object.keys(CHARACTERS).map(function (id) { return clone(CHARACTERS[id]); });
}

// The per-category mechanism, as measured. Used by swapPart and by the
// proof matrix so the rule is in one place.
function describeCategory(category) {
  switch (category) {
    case 'clothing':
      return { category: category, mechanism: 'mesh swap, shared-slot strict',
        meshes: clone(CATEGORY_MESHES.clothing),
        note: 'RECONCILED 2026-11-22: a clothing mesh applies ONLY onto a recipient that already has that exact mesh name in its GLB (case-sensitive). No transplant-ADD — baked per-model meshes with no refit step would clip/float. Donor mesh transplants onto the shared 100-J core skeleton only where the slot exists.' };
    case 'hairstyles':
      return { category: category, mechanism: 'M_Hair mesh swap (+ M_H_Other on Elias)',
        meshes: ['M_Hair', 'M_H_Other'],
        note: 'Finn/Cass hair (J_Head-only) transplants anywhere. Elias/Enzo rigged hair REFUSES onto models lacking its strand joints (measured missing counts in HAIR_MISSING_JOINTS). Hide-hair (bald) always works — removing a mesh needs no joints. Style LENGTH gates live in the hair-growth brick.' };
    case 'beard':
      return { category: category, mechanism: 'M_Combinations overlay mesh + head_color.dds paint',
        meshes: ['M_Combinations'],
        note: 'RECONCILED 2026-11-22: beard geometry EXISTS on all 4 models — M_Combinations (front-face chin-to-brow overlay, beard-zone verts Finn 460 / Cass 334 / Elias 1,360 / Enzo 1,145; 100% rigid to J_Head, no beard joint) + beard painted into head_color.dds. There is no mesh NAMED M_Beard; the old "no beard mesh" claim searched names only and was wrong. Beard STYLE is data via the hair-growth brick (10 Bannon-original styles); per-stage head_color variants and the region mapping inside M_Combinations are still missing.' };
    case 'skin':
      return { category: category, mechanism: 'texture swap (head_color + body_color)',
        textures: ['head_color', 'body_color'],
        note: 'Skin is not a mesh. head_color/body_color exist for all 4. UV layout NOT measured; file-level swap only. Vertex-colour tint (COLOR_0) does not move with a texture swap.' };
    case 'hair':
      return { category: category, mechanism: 'hair colour (texture) + length/style (hair-growth brick data)',
        textures: ['hair_color'],
        note: 'hair_color.dds exists ONLY for Enzo; Finn/Cass/Elias hair colour lives in COLOR_0 vertex colours + flow/rai maps. Length/growth is Bannon-defined data (1.0 mm/day scalp) in the hair-growth brick — no geometry grows.' };
    case 'tattoos':
      return { category: category, mechanism: 'NONE in hand', meshes: [],
        note: 'No tattoo mesh or texture file exists. Supply: a tattoo image file via the 2,000 Create-An-Image slots — none in hand.' };
    case 'eyes':
      return { category: category, mechanism: 'M_EYE mesh swap',
        meshes: ['M_EYE'],
        note: 'J_Eye_L/R + vector shared by all 4 — PROVEN. Vert counts differ (Enzo 578 vs 626 others); eye meshes are not identical topology.' };
    case 'eyebrows':
      return { category: category, mechanism: 'NONE as an independent part', meshes: [],
        note: 'No brow mesh/node/texture exists. Eyebrows are painted into head_color.dds, so they move only bundled with a skin-texture swap, never alone.' };
    case 'eyelashes':
      return { category: category, mechanism: 'M_TransB_eyelash / M_transB_eyelash mesh swap (exact name)',
        meshes: ['M_TransB_eyelash'],
        note: 'RECONCILED: the two lash names differ by case (Finn/Cass M_TransB_eyelash, Elias/Enzo M_transB_eyelash) and are treated as DIFFERENT meshes under the exact-name shared-slot rule — no silent case-insensitive match. Same-case swaps are PROVEN (J_Head-driven). Merging the two names needs a vert/topology check, not yet done.' };
    case 'eye color':
      return { category: category, mechanism: 'texture swap (eye_color.dds)',
        textures: ['eye_color'],
        note: 'eye_color.dds exists for all 4 (Enzo also has per-eye eye_l/eye_r_color.dds). UV layout NOT measured; file-level swap only.' };
    case 'teeth':
      return { category: category, mechanism: 'M_Teeth mesh swap',
        meshes: ['M_Teeth'],
        note: 'J_lowerTeeth/J_upperTeeth shared by all 4 — PROVEN. Vert counts: Finn/Cass/Enzo 4,700, Elias 4,960.' };
    case 'face':
      return { category: category, mechanism: 'M_Head mesh swap',
        meshes: ['M_Head'],
        note: 'Shared joints — PROVEN. Head bboxes near-identical (X +/-0.14, Y 1.57-1.97). No morph targets exist: face MORPH (sliders) is refused; face change = whole-mesh swap only.' };
    case 'body':
      return { category: category, mechanism: 'M_Body mesh swap',
        meshes: ['M_Body'],
        note: 'Shared joints (108/109) — PROVEN. Finn/Cass M_Body are identical (12,699 verts). No morph targets exist in any GLB: body MORPH (sliders) is refused; body change = whole-mesh swap only.' };
    case 'accessories':
      return { category: category, mechanism: 'mesh swap, shared-slot strict (U_Acce / A_Acce / Pierce / Caruncle)',
        meshes: clone(CATEGORY_MESHES.accessories),
        note: 'RECONCILED 2026-11-22: an accessory mesh applies ONLY onto a recipient that already has that exact mesh name (case-sensitive — Cass M_U_acce vs Elias/Enzo M_U_Acce are different meshes). No transplant-ADD. Shared meshes (M_L_Wrist / M_R_Wrist Finn/Elias/Enzo) swap freely.' };
    case 'masks':
      return { category: category, mechanism: 'NONE in hand', meshes: [],
        note: 'No mask mesh/texture exists. Vega Mask is DLC (Street Fighter Elite Pack, catalogued not in hand). Maime\'s wire mask is book-only, no mesh.' };
    case 'face paint':
      return { category: category, mechanism: 'M_Combinations overlay texture (combinations_color.dds)',
        textures: ['combinations_color'],
        note: 'No face-paint mesh/texture file exists as such. Candidate carrier is M_Combinations — meaning UNVERIFIED (beard vs paint vs other overlay). combinations_color.dds exists ONLY for Enzo. Elias/Enzo M_Combinations is weighted only to the static vector root, so the overlay does not follow the head on those two.' };
    default:
      return null;
  }
}

function noModelRefusal(characterId, category) {
  return refuse('no model in hand for ' + characterId + ' — ' + category +
    ' swap needs geometry/texture that does not exist for this character',
    { character: characterId, category: category,
      supply: 'a model GLB for ' + characterId + ' in bannon-list3-work/glb/ (or repo 936-charId audit)' });
}

// Core swap: characterId is the RECIPIENT; donorId is the character the
// part comes from (same id = restyle / own-part change). partId is the
// named part for data-layer categories (hair/beard style ids, dye colour,
// catalog part id); for mesh categories it is the mesh name (or null =
// the donor's own mesh for that category).
function swapPart(opts) {
  opts = opts || {};
  var characterId = opts.characterId, category = opts.category;
  var donorId = opts.donorId || characterId;
  var partId = opts.partId || null;
  if (!characterId || !CHARACTERS[characterId]) {
    return fail('unknown character: ' + characterId,
      { known: Object.keys(CHARACTERS) });
  }
  if (!category || CATEGORIES.indexOf(category) === -1) {
    return fail('unknown category: ' + category, { known: CATEGORIES.slice() });
  }
  if (!CHARACTERS[donorId]) {
    return fail('unknown donor: ' + donorId, { known: Object.keys(CHARACTERS) });
  }
  var recip = CHARACTERS[characterId], donor = CHARACTERS[donorId];
  var desc = describeCategory(category);

  // Data-only characters: data assignment only, never geometry/texture.
  // An explicit MESH partId is a geometry request — refuse it outright.
  if (recip.kind === 'data-only') {
    if (partId && partId.indexOf('M_') === 0) {
      return noModelRefusal(characterId, category);
    }
    return assignDataPart(characterId, category, donorId, partId);
  }
  // A data-only donor has no mesh/texture to take (except named data parts).
  if (donor.kind === 'data-only' &&
      ['clothing', 'hairstyles', 'eyes', 'eyelashes', 'teeth', 'face',
       'body', 'accessories'].indexOf(category) !== -1) {
    return refuse('donor ' + donorId + ' has no model — there is no ' +
      category + ' mesh to take from a book-named / custom character',
      { character: characterId, donor: donorId, category: category,
        supply: 'a model GLB for ' + donorId });
  }

  switch (category) {
    case 'clothing': case 'eyes': case 'eyelashes': case 'teeth':
    case 'face': case 'body': case 'accessories': {
      // Mesh transplant. Pick the mesh: explicit partId, else the donor's
      // own mesh for the category (first one the donor has).
      var meshes = CATEGORY_MESHES[category];
      var mesh = partId;
      if (!mesh) {
        for (var i = 0; i < meshes.length; i++) {
          if (MODEL_MESHES[donorId].indexOf(meshes[i]) !== -1) { mesh = meshes[i]; break; }
        }
      }
      if (!mesh) {
        return refuse('donor ' + donorId + ' has no mesh for ' + category,
          { donor: donorId, category: category, supply: 'a ' + category + ' mesh on ' + donorId });
      }
      if (MODEL_MESHES[donorId].indexOf(mesh) === -1) {
        return fail('donor ' + donorId + ' does not have mesh ' + mesh,
          { donor: donorId, mesh: mesh, donorMeshes: MODEL_MESHES[donorId] });
      }
      // RECONCILED 2026-11-22 — SHARED-SLOT STRICT: the recipient must
      // already have this exact mesh name in its GLB. No transplant-ADD:
      // the meshes are baked per model with no refit step in hand, so
      // grafting a mesh onto a body that lacks the slot invents a fit.
      if (MODEL_MESHES[characterId].indexOf(mesh) === -1) {
        return refuse('mesh ' + mesh + ' does not exist on ' + characterId +
          ' — ' + category + ' applies only where the target GLB already has that exact mesh (shared-slot rule, reconciled 2026-11-22; no transplant-ADD, no refit in hand)',
          { character: characterId, donor: donorId, category: category, mesh: mesh,
            supply: 'a refit step adapting ' + mesh + ' to ' + characterId + ', or the real 2K26 CAS part assets for this slot' });
      }
      // Joint compat: every mesh except M_Hair passes on every recipient
      // (measured). M_Hair is handled under 'hairstyles', never here.
      var fit = fitNote(mesh, characterId, donorId);
      return { ok: true, verdict: 'PROVEN', character: characterId,
        donor: donorId, category: category, mesh: mesh,
        mechanism: 'mesh swap (shared slot — recipient has its own ' + mesh + ')',
        joints: 'all weight>0 driving joints exist in recipient skin (measured)',
        fit: fit };
    }
    case 'hairstyles': {
      if (partId === 'bald' || partId === 'hide') {
        return { ok: true, verdict: 'PROVEN', character: characterId,
          donor: donorId, category: category, mesh: null,
          mechanism: 'hide M_Hair (bald)',
          note: 'Removing a mesh needs no joints — works on all 4 models.' };
      }
      // A named STYLE id (not a mesh name) is a data assignment — the
      // length gate lives in the hair-growth brick, not in the mesh swap.
      if (partId && HAIR_STYLE_IDS.indexOf(partId) !== -1) {
        return assignDataPart(characterId, category, donorId, partId);
      }
      if (partId && DYE_COLORS.indexOf(partId) !== -1) {
        return assignDataPart(characterId, 'hair', donorId, partId);
      }
      var hairMesh = partId && partId !== 'M_Hair' ? partId : 'M_Hair';
      if (hairMesh === 'M_H_Other') {
        if (MODEL_MESHES[donorId].indexOf('M_H_Other') === -1) {
          return refuse('donor ' + donorId + ' has no M_H_Other',
            { donor: donorId, supply: 'M_H_Other exists only on Elias' });
        }
        // RECONCILED — shared-slot strict: M_H_Other exists only on
        // Elias, so it applies only on Elias. No transplant-ADD.
        if (MODEL_MESHES[characterId].indexOf('M_H_Other') === -1) {
          return refuse('mesh M_H_Other does not exist on ' + characterId +
            ' — shared-slot rule, reconciled 2026-11-22; no transplant-ADD',
            { character: characterId, donor: donorId, category: category, mesh: 'M_H_Other',
              supply: 'a refit step adapting M_H_Other to ' + characterId });
        }
        return { ok: true, verdict: 'PROVEN', character: characterId,
          donor: donorId, category: category, mesh: 'M_H_Other',
          mechanism: 'mesh swap (shared slot)',
          joints: 'drivers J_Head/H_Neck_tw/J_Neck/J_Chest — all shared' };
      }
      if (MODEL_MESHES[donorId].indexOf('M_Hair') === -1) {
        return refuse('donor ' + donorId + ' has no M_Hair', { donor: donorId });
      }
      var missingJoints = HAIR_MISSING_JOINTS[donorId][characterId];
      if (missingJoints > 0) {
        var total = HAIR_TOTAL_JOINTS[donorId];
        return refuse(donor + ' hair cannot go on ' + recip.name + ': ' +
          missingJoints + ' of ' + (total - 1) + ' strand joints are missing ' +
          'from the recipient skin (' + recip.name + ' has ' +
          (donorId === 'elias' ? '0' : 'no matching') + ' hair joints)',
          { character: characterId, donor: donorId, category: category,
            mesh: 'M_Hair', missingJoints: missingJoints,
            totalDrivingJoints: total,
            supply: 'a hair rig on ' + characterId + ' with joints ' +
              'matching the donor strands, or a re-rigged M_Hair' });
      }
      return { ok: true, verdict: 'PROVEN', character: characterId,
        donor: donorId, category: category, mesh: 'M_Hair',
        mechanism: 'mesh swap (shared slot)',
        joints: 'drivers J_Head (+H_Neck_tw) — all shared',
        fit: fitNote('M_Hair', characterId, donorId) };
    }
    case 'beard': {
      // Geometry EXISTS: M_Combinations overlay mesh (all 4 models) +
      // beard painted into head_color.dds. A named beard STYLE is a data
      // assignment (hair-growth brick); a bare beard call with no style
      // names the carrier instead of claiming no geometry exists.
      if (partId && BEARD_STYLE_IDS.indexOf(partId) !== -1) {
        return assignDataPart(characterId, category, donorId, partId);
      }
      return refuse('beard geometry exists on all 4 models as M_Combinations ' +
        '(front-face chin-to-brow overlay, rigid to J_Head) + beard painted into ' +
        'head_color.dds — but no beard STYLE was named, so there is nothing to apply. ' +
        'Name a beard style (hair-growth brick, 10 Bannon-original styles) or swap the ' +
        'M_Combinations mesh itself (shared-slot rule: it exists on all 4).',
        { character: characterId, donor: donorId, category: category,
          mesh: 'M_Combinations',
          supply: 'a beard style id (' + BEARD_STYLE_IDS.join(', ') + '), or the region mapping from 2K26 CAS facial-hair labels to zones inside M_Combinations',
          dataAlternative: 'assign a beard STYLE instead (hair-growth brick, 10 Bannon-original styles) — data-only, visual via the M_Combinations overlay / head texture' });
    }
    case 'skin': case 'eye color': {
      var texs = CATEGORY_TEXTURES[category];
      var donorTex = texs.filter(function (t) { return COLOR_TEXTURES[donorId].indexOf(t) !== -1; });
      var recipTex = texs.filter(function (t) { return COLOR_TEXTURES[characterId].indexOf(t) !== -1; });
      if (donorTex.length === 0) {
        return refuse('donor ' + donorId + ' has no ' + category + ' texture file (' + texs.join('/') + '.dds)',
          { donor: donorId, category: category, supply: texs.join('.dds / ') + '.dds for ' + donorId });
      }
      if (recipTex.length === 0) {
        return refuse('recipient ' + characterId + ' has no ' + category + ' texture slot (' + texs.join('/') + '.dds)',
          { character: characterId, category: category, supply: texs.join('.dds / ') + '.dds for ' + characterId });
      }
      return { ok: true, verdict: 'TEXTURE', character: characterId,
        donor: donorId, category: category, textures: donorTex,
        mechanism: 'texture file swap (' + donorTex.join(', ') + '.dds)',
        caveat: 'File-level swap only — UV layout NOT measured; vertex-colour tint (COLOR_0) does not move with the texture.' };
    }
    case 'hair': {
      // Hair colour via texture where it exists; length/style via the
      // hair-growth brick (data). partId = dye colour or style id.
      if (partId && DYE_COLORS.indexOf(partId) !== -1 && partId !== 'natural') {
        return assignDataPart(characterId, category, donorId, partId);
      }
      if (partId && HAIR_STYLE_IDS.indexOf(partId) !== -1) {
        return assignDataPart(characterId, category, donorId, partId);
      }
      if (COLOR_TEXTURES[donorId].indexOf('hair_color') !== -1) {
        return { ok: true, verdict: 'TEXTURE', character: characterId,
          donor: donorId, category: category, textures: ['hair_color'],
          mechanism: 'texture file swap (hair_color.dds)',
          caveat: 'hair_color.dds exists ONLY for Enzo; other models colour hair via COLOR_0 vertex colours.' };
      }
      return refuse('donor ' + donorId + ' has no hair_color.dds — hair ' +
        'colour there lives in COLOR_0 vertex colours, not a swappable file',
        { donor: donorId, category: category,
          supply: 'hair_color.dds for ' + donorId + ' (only Enzo has one)',
          dataAlternative: 'dye via the hair-growth brick (11 Bannon-original colours) — data-only' });
    }
    case 'tattoos':
      return refuse('no tattoo mesh or texture file exists for any character',
        { character: characterId, donor: donorId, category: category,
          supply: 'a tattoo image file via the 2,000 Create-An-Image slots — none in hand' });
    case 'eyebrows':
      return refuse('eyebrows have no independent mesh, node or texture — ' +
        'they are painted into head_color.dds and move only bundled with a skin-texture swap, never alone',
        { character: characterId, donor: donorId, category: category,
          supply: 'a brow mesh or a separable brow texture / CAS brow part table',
          bundledAlternative: 'swap skin (head_color.dds) — eyebrows come with it' });
    case 'masks':
      return refuse('no mask mesh or texture exists for any character',
        { character: characterId, donor: donorId, category: category,
          supply: 'Vega Mask (Street Fighter Elite Pack DLC, catalogued not in hand) or an authored mask mesh; Maime\'s wire mask is book-only, no mesh' });
    case 'face paint': {
      if (COLOR_TEXTURES[donorId].indexOf('combinations_color') !== -1) {
        var overlayNote = (characterId === 'elias' || characterId === 'enzo_amore')
          ? ' WARNING: recipient M_Combinations is weighted only to the static vector root — the overlay does not follow the head on this model.'
          : '';
        return { ok: true, verdict: 'UNVERIFIED', character: characterId,
          donor: donorId, category: category, textures: ['combinations_color'],
          mechanism: 'M_Combinations overlay texture swap (combinations_color.dds)',
          caveat: 'UNVERIFIED: geometry cannot tell beard from face paint from another overlay on M_Combinations. Texture/visual check of combinations_color.dds NOT done.' + overlayNote };
      }
      return refuse('donor ' + donorId + ' has no combinations_color.dds — ' +
        'only Enzo has one; Finn/Cass/Elias have only combinations_flow/rai (no colour map)',
        { donor: donorId, category: category,
          supply: 'combinations_color.dds for ' + donorId + ' + the texture/visual check proving what M_Combinations carries' });
    }
    default:
      return fail('no swap rule for category: ' + category);
  }
}

function fitNote(mesh, characterId, donorId) {
  var notes = [];
  if (mesh === 'M_EYE' && characterId === 'enzo_amore' && donorId !== 'enzo_amore') {
    notes.push('recipient M_EYE has 578 verts vs donor 626 — meshes are not identical topology');
  }
  if (mesh === 'M_EYE' && donorId === 'enzo_amore' && characterId !== 'enzo_amore') {
    notes.push('donor M_EYE has 578 verts vs recipient 626 — meshes are not identical topology');
  }
  if (mesh === 'M_Teeth' && donorId === 'elias' && characterId !== 'elias') {
    notes.push('donor M_Teeth has 4,960 verts vs recipient 4,700');
  }
  if (mesh === 'M_Teeth' && characterId === 'elias' && donorId !== 'elias') {
    notes.push('recipient M_Teeth has 4,960 verts vs donor 4,700');
  }
  if (mesh === 'M_Body') {
    notes.push('body bboxes near-identical (X +/-0.86, Y 0.00-1.69); Finn/Cass M_Body identical at 12,699 verts');
  }
  if (mesh === 'M_Head') {
    notes.push('head bboxes near-identical (X +/-0.14, Y 1.57-1.97)');
  }
  if (mesh === 'M_Hair' && donorId === 'elias') {
    notes.push('donor hair is LONG (bbox Y down to 1.448, ~12 cm below chin)');
  }
  if (mesh === 'M_Bottoms' && characterId === 'enzo_amore') {
    notes.push('recipient bottoms start higher (bbox Y 0.346 vs donor ~0.10-0.21) — different cut, fit by eye still owed');
  }
  return notes.join(' ') || null;
}

// Data-layer assignment: works for every character including custom and
// book-named (no model needed). partId is a style/colour/catalog id.
// When the hair-growth brick is injected, hair/beard style changes go
// through its length gates (a 'long' style on 15 mm hair refuses).
function assignDataPart(characterId, category, donorId, partId) {
  if (!CHARACTERS[characterId]) { return fail('unknown character: ' + characterId); }
  if (CATEGORIES.indexOf(category) === -1) { return fail('unknown category: ' + category); }
  var donorNote = donorId && donorId !== characterId ? ' (style as worn by ' + donorId + ')' : '';
  switch (category) {
    case 'hairstyles': case 'hair': {
      if (!partId) {
        return { ok: true, verdict: 'DATA', character: characterId, category: category,
          note: 'No style named — data record exists; name a hair style id (' + HAIR_STYLE_IDS.join(', ') + ') or dye colour to assign.' };
      }
      if (HAIR_STYLE_IDS.indexOf(partId) !== -1) {
        if (hairGrowth) {
          // Length gate via the real brick on a probe state.
          var probe = hairGrowth.createCharacterHair({ id: characterId, hairMm: 15 });
          if (probe.ok) {
            var cut = hairGrowth.cutHair(clone(probe.character), partId);
            if (!cut.ok) {
              return { ok: false, status: 'INVALID', reason: 'length gate (hair-growth brick): ' + cut.reason,
                character: characterId, category: category, partId: partId };
            }
          }
        }
        return { ok: true, verdict: 'DATA', character: characterId, category: category,
          partId: partId, mechanism: 'data-layer style assignment' + donorNote,
          note: hairGrowth ? 'Length gate checked against a 15 mm probe via the hair-growth brick.' : 'Length NOT checked — hair-growth brick not injected; length gates live there, not here.' };
      }
      if (DYE_COLORS.indexOf(partId) !== -1) {
        return { ok: true, verdict: 'DATA', character: characterId, category: category,
          partId: partId, mechanism: 'data-layer dye assignment (hair-growth brick, 11 Bannon-original colours)' + donorNote };
      }
      return fail('unknown hair style/colour: ' + partId,
        { knownStyles: HAIR_STYLE_IDS.slice(), knownColours: DYE_COLORS.slice() });
    }
    case 'beard': {
      if (!partId) {
        return { ok: true, verdict: 'DATA', character: characterId, category: category,
          note: 'No style named — data record exists; name a beard style id (' + BEARD_STYLE_IDS.join(', ') + ') to assign. Visual is texture/overlay only, unverified.' };
      }
      if (BEARD_STYLE_IDS.indexOf(partId) !== -1) {
        return { ok: true, verdict: 'DATA', character: characterId, category: category,
          partId: partId, mechanism: 'data-layer style assignment (hair-growth brick, 10 Bannon-original styles)' + donorNote,
          note: 'Beard geometry exists (M_Combinations overlay + painted head_color.dds) — this assigns the style in data; the visual is texture/overlay only and per-stage variants are still missing.' };
      }
      return fail('unknown beard style: ' + partId, { known: BEARD_STYLE_IDS.slice() });
    }
    case 'masks': {
      if (characterId === 'maime' && (!partId || partId === 'wire-mask')) {
        return { ok: true, verdict: 'DATA', character: characterId, category: category,
          partId: 'wire-mask', mechanism: 'book-named part assignment',
          note: 'Maime\'s wire mask is a book fact (Book 5 Level 99: "the wire mask glinting in the drone light"). NO mesh in hand — data only.' };
      }
      if (partId === 'sf-vega-mask') {
        return { ok: false, status: 'MISSING',
          reason: 'Vega Mask is catalogued (Street Fighter Elite Pack DLC) but the DLC is not in hand',
          character: characterId, category: category, supply: 'WWE 2K26 Street Fighter Elite Pack DLC' };
      }
      return refuse('no mask part named for ' + characterId,
        { character: characterId, category: category,
          supply: 'a named mask part (DLC or authored mesh)' });
    }
    case 'tattoos':
      return refuse('no tattoo mesh, texture or named design exists for any character — nothing to assign, even in data',
        { character: characterId, category: category,
          supply: 'a tattoo image file via the 2,000 Create-An-Image slots — none in hand' });
    case 'eyebrows':
      return refuse('eyebrows have no independent mesh, node, texture or named part — nothing to assign, even in data; they are painted into head_color.dds',
        { character: characterId, category: category,
          supply: 'a brow mesh or a separable brow texture / CAS brow part table',
          bundledAlternative: 'swap skin (head_color.dds) — eyebrows come with it' });
    case 'clothing': case 'skin': case 'eyes':
    case 'eyelashes': case 'eye color': case 'teeth':
    case 'face': case 'body': case 'accessories': case 'face paint': {
      if (CHARACTERS[characterId].kind === 'data-only') {
        if (!partId) {
          return { ok: true, verdict: 'DATA', character: characterId, category: category,
            note: 'Data record exists for ' + CHARACTERS[characterId].name + '; name a catalog part id to assign it. No model — no geometry to show.' };
        }
        return { ok: true, verdict: 'DATA', character: characterId, category: category,
          partId: partId, mechanism: 'data-layer part assignment' + donorNote,
          note: 'Assigned in data only — ' + CHARACTERS[characterId].name + ' has no model, so nothing renders until one exists.' };
      }
      return fail('assignDataPart is for data-only characters; ' + characterId +
        ' has a model — use swapPart for geometry/texture swaps',
        { character: characterId, category: category });
    }
    default:
      return fail('no data rule for category: ' + category);
  }
}

// Full cross-character matrix for one category: every ordered donor->
// recipient pair among the 4 model-backed characters (12 pairs), plus
// same-character (donor == recipient) where meaningful.
function swapMatrix(category) {
  if (CATEGORIES.indexOf(category) === -1) { return fail('unknown category: ' + category); }
  var models = ['finn_balor_2019', 'big_cass', 'elias', 'enzo_amore'];
  var rows = [];
  models.forEach(function (donor) {
    models.forEach(function (recip) {
      if (donor === recip) { return; }
      var r = swapPart({ characterId: recip, donorId: donor, category: category });
      rows.push({ donor: donor, recipient: recip, ok: r.ok,
        verdict: r.ok ? r.verdict : 'REFUSED',
        reason: r.ok ? (r.mechanism || null) : r.reason,
        mesh: r.mesh || null });
    });
  });
  var proven = rows.filter(function (r) { return r.ok && r.verdict === 'PROVEN'; }).length;
  var texture = rows.filter(function (r) { return r.ok && r.verdict === 'TEXTURE'; }).length;
  var unverified = rows.filter(function (r) { return r.ok && r.verdict === 'UNVERIFIED'; }).length;
  var refused = rows.filter(function (r) { return !r.ok; }).length;
  return { ok: true, category: category, pairs: rows.length,
    proven: proven, texture: texture, unverified: unverified, refused: refused,
    rows: rows };
}

function createCustomCharacter(name) {
  if (!name || typeof name !== 'string') { return fail('createCustomCharacter needs a name'); }
  var id = 'custom-' + name.toLowerCase().replace(/[^a-z0-9]+/g, '-').replace(/^-|-$/g, '');
  return { ok: true, character: { id: id, name: name, kind: 'data-only',
    base: 'custom', note: 'Custom character — data layer only, no model in hand. Swaps work as data assignments; geometry/texture swaps refuse until a model GLB exists.' } };
}

function missing() {
  return {
    beardGeometry: 'PRESENT as M_Combinations (front-face overlay, all 4 models) + beard painted into head_color.dds — MISSING: per-stage head_color variants and the region mapping from 2K26 CAS facial-hair labels to zones inside M_Combinations (no mesh NAMED M_Beard; the old "no beard geometry" claim was wrong)',
    beardTextureCheck: 'OPEN — the region mapping from 2K26 CAS facial-hair labels to zones inside M_Combinations is not done (beard-zone verts + renders prove the mesh carries the beard; which zone is goatee vs moustache vs sideburns is unmapped). Face-paint carrier meaning on M_Combinations is still UNVERIFIED (beard vs paint vs other overlay) — combinations_color.dds exists only for Enzo.',
    tattoos: 'MISSING — no tattoo mesh/texture/image in hand; supply is a tattoo image file via the 2,000 Create-An-Image slots',
    masks: 'MISSING — no mask mesh/texture in hand; Vega Mask is DLC catalogued-not-in-hand; Maime wire mask is book-only',
    eyebrows: 'MISSING as an independent part — no brow mesh/node/texture; brows are painted into head_color.dds',
    facePaint: 'UNVERIFIED — no face-paint part table; M_Combinations is the candidate carrier, meaning unproven',
    morphTargets: 'MISSING — 0 morph targets in any GLB; body/face morph (sliders) has no mechanism; whole-mesh swap only',
    riggedHairTransplant: 'BLOCKED — Elias hair needs 132 strand joints, Enzo hair 277; Finn/Cass have 0 hair joints and the rigs share only 20-24 strand names. Needs a re-rig or a transplant rig, not a file copy.',
    uvLayout: 'UNMEASURED — texture swaps are file-level only; UV compatibility between characters was not measured',
    casPartsTable: 'MISSING — no CAS parts table in hand; 82/83 CAS screens unparsed; full per-category 2K26 totals unknown (OrionRewards 113-part join is the largest verified count)',
    bookModels: 'MISSING — no model GLB for Bannon/Marquis, Finxsse, Maime or any custom character; data layer only',
    renderProof: 'MISSING — headless proof only; no Blender/phone render of any swapped character exists yet'
  };
}

function summary() {
  var perCategory = {};
  CATEGORIES.forEach(function (c) {
    var m = swapMatrix(c);
    perCategory[c] = { pairs: m.pairs, proven: m.proven, texture: m.texture,
      unverified: m.unverified, refused: m.refused };
  });
  return { ok: true, categories: CATEGORIES.length,
    characters: Object.keys(CHARACTERS).length,
    modelBacked: 4, dataOnly: 4,
    perCategory: perCategory,
    note: 'Pairs are the 12 ordered cross-character pairs among the 4 model-backed characters. DATA verdicts (custom/book-named) are not in this matrix — see assignDataPart. No morph targets exist. Beard geometry EXISTS (M_Combinations + painted head_color.dds); no tattoo/mask/eyebrow geometry exists.' };
}

var API = {
  CATEGORIES: CATEGORIES, MODEL_MESHES: MODEL_MESHES,
  CATEGORY_MESHES: CATEGORY_MESHES,
  HAIR_MISSING_JOINTS: HAIR_MISSING_JOINTS,
  HAIR_TOTAL_JOINTS: HAIR_TOTAL_JOINTS,
  COLOR_TEXTURES: COLOR_TEXTURES, CATEGORY_TEXTURES: CATEGORY_TEXTURES,
  CHARACTERS: CHARACTERS,
  HAIR_STYLE_IDS: HAIR_STYLE_IDS, BEARD_STYLE_IDS: BEARD_STYLE_IDS,
  DYE_COLORS: DYE_COLORS,
  setHairGrowth: setHairGrowth,
  listCategories: listCategories, describeCategory: describeCategory,
  getCharacter: getCharacter, listCharacters: listCharacters,
  swapPart: swapPart, assignDataPart: assignDataPart,
  swapMatrix: swapMatrix, createCustomCharacter: createCustomCharacter,
  missing: missing, summary: summary
};

(function (root, api) {
  if (typeof module !== 'undefined' && module.exports) { module.exports = api; }
  if (root) { root.BANNON_CAS_SWAP = api; }
})(typeof window !== 'undefined' ? window : globalThis, API);
