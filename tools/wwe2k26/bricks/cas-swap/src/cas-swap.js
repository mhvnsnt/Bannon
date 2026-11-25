'use strict';
/**
 * BANNON CAS part-swap engine — universal part swap, draft brick.
 *
 * Owner order 2026-11-22: ANY part from ANY character/model can be
 * applied to ANY character, in Create-A-Wrestler AND Edit Character.
 *
 * Rules enforced here (never silently overwrite, never invent):
 *  1. A part applies only where its geometry exists. Mesh parts need
 *     the same mesh name on the target model; rigged parts need the
 *     named joints too. Otherwise refuse with the exact missing
 *     mesh / joint named.
 *     RECONCILED 2026-11-22 (single rule — the transplant-ADD engine
 *     and the unrigged-fallback reading are retired):
 *     (a) RIGGED HAIR REFUSES cross-model. Elias/Enzo M_Hair is driven
 *         by 134 / 287 strand joints (measured JOINTS_0/WEIGHTS_0);
 *         the "unrigged" elias-hair/enzo-hair ids were the SAME mesh,
 *         so there was no safe fallback — its weights still point at
 *         strand joints the target does not have. Only Finn/Cass hair
 *         (J_Head-only) transplants, own-model rigged hair fits, and
 *         bald/hide always works.
 *     (b) CLOTHING IS SHARED-SLOT STRICT. A mesh transplants only onto
 *         a target that already has that exact mesh name in its GLB
 *         (case-sensitive). No ADD of a mesh the target lacks — the
 *         meshes are baked per model with no refit step in hand, so an
 *         ADD would clip/float and invent a fit. Refuse MISSING_MESH
 *         naming the exact mesh.
 *     (c) BEARD GEOMETRY EXISTS: M_Combinations (front-face overlay)
 *         + painted beard in head_color.dds, on all 4 models. Beard
 *         parts are registered on M_Combinations (see inventory).
 *  1b. One mesh, one application: the same mesh cannot be applied
 *     twice under two different parts/categories (e.g. M_Combinations
 *     as both clothing 'full' and beard). Second application refuses
 *     CONFLICT naming the part already holding the mesh; remove that
 *     part first.
 *  2. One part per layer slot. A second part on an occupied slot
 *     refuses (LAYER_OCCUPIED / CONFLICT) unless the caller passes
 *     replace:true, in which case the replaced part is named in the
 *     result — an explicit, recorded replacement, never silent.
 *  3. Exclusive groups (mask vs face paint, beard vs clean-shaven,
 *     hairstyle vs bald) refuse on conflict unless replace:true.
 *  4. Unknown part ids, unknown characters, book-named people with no
 *     model, and custom characters with no source mesh all refuse
 *     with an exact reason. No geometry is ever invented.
 *
 * 2K26 layer model (from Bannon creator research, 2026-11-22):
 *   60 attire layers + 40 head/body layers per attire.
 *   200 CAS slots base (2K26). Bannon extension: practical cap 10,000
 *   (labelled Bannon extension, NOT a 2K26 number).
 *   Two attire slots per superstar: "in-ring" and "entrance". A part
 *   applied to one attire never leaks to the other.
 */

const { MODELS, PARTS, EMPTY_CATEGORIES, BEARD_CARRIER } = require('./inventory');

const CATEGORIES = [
  'clothing', 'hairstyles', 'beard/facial hair', 'skin', 'hair', 'tattoos',
  'eyes', 'eyebrows', 'eyelashes', 'eye color', 'teeth', 'face', 'body',
  'accessories', 'masks', 'face paint',
];

// Layer pools per attire slot (2K26 numbers).
const LAYER_POOLS = { attire: 60, headBody: 40 };
const CATEGORY_POOL = {
  clothing: 'attire',
  accessories: 'attire',
  masks: 'attire',
  hairstyles: 'headBody',
  'beard/facial hair': 'headBody',
  skin: 'headBody',
  hair: 'headBody',
  tattoos: 'headBody',
  eyes: 'headBody',
  eyebrows: 'headBody',
  eyelashes: 'headBody',
  'eye color': 'headBody',
  teeth: 'headBody',
  face: 'headBody',
  body: 'headBody',
  'face paint': 'headBody',
};

// Exclusive groups: at most one occupant per group per attire slot.
// States (bald / clean-shaven) are character flags, not parts.
const EXCLUSIVE_GROUPS = {
  faceOverlay: ['masks', 'face paint'], // mask vs face paint
  facialHair: ['beard/facial hair'], // + cleanShaven flag
  scalp: ['hairstyles'], // + bald flag
};

const ATTIRE_SLOTS = ['in-ring', 'entrance'];
const CAS_SLOTS_BASE = 200; // 2K26
const CAS_SLOTS_BANNON_CAP = 10000; // Bannon extension, practical cap

function fail(code, reason, extra) {
  return Object.assign({ ok: false, code, reason }, extra || {});
}

function partById(partId, extraParts) {
  const found = PARTS.find((p) => p.id === partId);
  if (found) return found;
  if (extraParts) return extraParts.find((p) => p.id === partId) || null;
  return null;
}

function newAttire() {
  return { layers: {} }; // key: "<pool>:<category>:<subSlot>" -> { partId, value }
}

function createRoster() {
  // size is a stored counter (not Object.keys each call) so creating
  // up to the 10,000 cap stays linear, not quadratic.
  return { characters: {}, nextSlot: 1, size: 0 };
}

function rosterSize(roster) {
  return typeof roster.size === 'number' ? roster.size : Object.keys(roster.characters).length;
}

/**
 * kind: 'model' (one of the 4 verified GLBs), 'custom' (CAS-authored,
 *   no source mesh in hand), 'book-named' (name only, no model).
 * Book-named count per the owner brief is 86 people, names only;
 * this engine does not enumerate them — a name is supplied at creation
 * and the character is created with model: null.
 */
function createCharacter(roster, opts) {
  const o = opts || {};
  if (!o.name || typeof o.name !== 'string') {
    return fail('INVALID_CHARACTER', 'Character name is required.');
  }
  if (rosterSize(roster) >= CAS_SLOTS_BANNON_CAP) {
    return fail('SLOT_CAP',
      `CAS slot cap reached: ${CAS_SLOTS_BANNON_CAP} characters (200 base 2K26 slots + Bannon extension to 10,000). No further character can be created.`);
  }
  const kind = o.kind || 'model';
  if (kind === 'model' && !MODELS[o.sourceModel]) {
    return fail('UNKNOWN_MODEL',
      `Unknown source model "${o.sourceModel}". Models in hand: ${Object.keys(MODELS).join(', ')}.`);
  }
  if (kind === 'book-named' && o.sourceModel) {
    return fail('INVALID_CHARACTER',
      'A book-named person has no model; pass no sourceModel.');
  }
  const slot = roster.nextSlot++;
  const tier = slot <= CAS_SLOTS_BASE ? '2K26 base (1-200)' : 'Bannon extension (201-10000)';
  const character = {
    id: `cas-${slot}`,
    slot,
    slotTier: tier,
    name: o.name,
    kind,
    sourceModel: kind === 'model' ? o.sourceModel : null,
    flags: { bald: false, cleanShaven: false },
    attire: { 'in-ring': newAttire(), entrance: newAttire() },
  };
  roster.characters[character.id] = character;
  roster.size = rosterSize(roster) + 1;
  return { ok: true, character };
}

function setFlag(roster, characterId, flag, value) {
  const c = roster.characters[characterId];
  if (!c) return fail('UNKNOWN_CHARACTER', `No character with id "${characterId}".`);
  if (flag !== 'bald' && flag !== 'cleanShaven') {
    return fail('INVALID_FLAG', `Unknown flag "${flag}". Flags: bald, cleanShaven.`);
  }
  c.flags[flag] = Boolean(value);
  return { ok: true, character: c };
}

function layerKey(part) {
  return `${CATEGORY_POOL[part.category]}:${part.category}:${part.subSlot}`;
}

function layersUsed(attire, pool) {
  return Object.keys(attire.layers).filter((k) => k.startsWith(pool + ':')).length;
}

function exclusiveGroupFor(category) {
  for (const [group, cats] of Object.entries(EXCLUSIVE_GROUPS)) {
    if (cats.includes(category)) return group;
  }
  return null;
}

/**
 * Apply a part to a character's attire slot.
 * opts: { attireSlot ('in-ring'|'entrance'), replace (bool), value
 *   (for material parts: e.g. { primary, secondary } or { tone }) }
 * extraParts: test-only registry for labelled fixture parts (see tests);
 *   fixture parts are never part of the shipped inventory.
 */
function applyPart(roster, characterId, partId, opts, extraParts) {
  const o = opts || {};
  const attireSlot = o.attireSlot || 'in-ring';
  const replace = Boolean(o.replace);
  const c = roster.characters[characterId];
  if (!c) return fail('UNKNOWN_CHARACTER', `No character with id "${characterId}".`);
  if (!ATTIRE_SLOTS.includes(attireSlot)) {
    return fail('INVALID_ATTIRE_SLOT',
      `Unknown attire slot "${attireSlot}". Attire slots: ${ATTIRE_SLOTS.join(', ')}.`);
  }
  const part = partById(partId, extraParts);
  if (!part) {
    if (EMPTY_CATEGORIES[partId]) {
      return fail('MISSING_MESH',
        `Refused: ${EMPTY_CATEGORIES[partId]} No "${partId}" part exists in inventory.`);
    }
    return fail('UNKNOWN_PART',
      `Refused: no part with id "${partId}" exists in inventory. No geometry was invented.`);
  }
  if (!CATEGORIES.includes(part.category)) {
    return fail('INVALID_CATEGORY', `Part "${partId}" has unknown category "${part.category}".`);
  }

  // --- Existence checks: never invent geometry. ---
  if (c.kind === 'book-named') {
    return fail('NO_MODEL',
      `Refused: "${c.name}" is book-named only (names only, no model in hand). ` +
      `There is no mesh to apply part "${partId}" (${part.category}) to.`);
  }
  if (c.kind === 'custom' && part.kind !== 'material') {
    return fail('MISSING_MESH',
      `Refused: custom character "${c.name}" has no source mesh in hand; ` +
      `part "${partId}" needs mesh "${part.mesh}" and no such mesh exists for this character. ` +
      `Author the geometry in Create-A-Wrestler first.`);
  }
  const model = c.kind === 'model' ? MODELS[c.sourceModel] : null;
  if (model && part.kind !== 'material') {
    if (!model.meshes.includes(part.mesh)) {
      return fail('MISSING_MESH',
        `Refused: part "${partId}" (${part.category}, source ${part.sourceModel}) needs mesh ` +
        `"${part.mesh}", which does not exist on target model "${c.sourceModel}" ` +
        `(${model.displayName}). No geometry was invented.`);
    }
    // Rigged-hair joint check. Fires for kind 'rigged-mesh' AND for any
    // M_Hair part whose source model has a hair rig (Elias 134 joints,
    // Enzo 287) — the rule lives in the engine, not only in the part's
    // kind label, so a mislabelled plain 'mesh' hair part cannot slip
    // a strand-weighted mesh onto a target that lacks the joints.
    // Finn/Cass hair has 0 hair joints (J_Head-only) and is unaffected.
    const hairRigOf = part.requiresHairRigOf ||
      (part.mesh === 'M_Hair' && part.sourceModel && MODELS[part.sourceModel] &&
        MODELS[part.sourceModel].hairJoints > 0 ? part.sourceModel : null);
    if (hairRigOf) {
      // Rigged hair needs the source model's FULL hair-joint set on the
      // target — exact name match, not a prefix guess. Elias needs
      // Hair_b00–b18 with sub-joints; Enzo needs Hair_b00–b157. Neither
      // set is a subset of the other, so rigged hair only fits its own
      // source model (verified against the GLB joint lists).
      const needed = MODELS[hairRigOf].hairJointNames;
      const have = new Set(model.hairJointNames);
      const missing = needed.filter((j) => !have.has(j));
      if (missing.length > 0) {
        return fail('MISSING_JOINTS',
          `Refused: rigged part "${partId}" (${part.category}, source ${part.sourceModel}) needs ` +
          `${needed.length} hair-rig joints (${hairRigOf} rig), but target "${c.sourceModel}" ` +
          `is missing ${missing.length} of them, including ${missing.slice(0, 5).join(', ')}` +
          `${missing.length > 5 ? ', …' : ''} (target has ${model.hairJoints} hair joints). ` +
          `There is no unrigged version of this mesh — the same M_Hair carries the strand weights, so no fallback applies. ` +
          `Finn/Cass hair (J_Head-only) still transplants, or hide the hair (bald). No joints were invented.`,
          { missingJoints: missing });
      }
    }
  }
  if (model && part.kind === 'material') {
    const missing = (part.targetMeshes || []).filter((m) => !model.meshes.includes(m));
    if (missing.length > 0) {
      return fail('MISSING_MESH',
        `Refused: material part "${partId}" (${part.category}) needs target mesh(es) ` +
        `${missing.join(', ')}, which do not exist on "${c.sourceModel}".`);
    }
  }
  if (c.kind === 'custom' && part.kind === 'material') {
    // Custom characters have no mesh in hand, but a material value is a
    // CAS parameter, not geometry — it is recorded, not rendered from a mesh.
    // (No mesh is claimed to exist.)
  }

  const attire = c.attire[attireSlot];
  const pool = CATEGORY_POOL[part.category];
  const key = layerKey(part);

  // --- One mesh, one application: the same mesh cannot be held by two
  // different parts at once (e.g. M_Combinations as both clothing
  // 'full' and beard). Refuse CONFLICT naming the holder; remove that
  // part first. Same-layer re-application is occupancy, handled below.
  if (part.mesh) {
    for (const [k, entry] of Object.entries(attire.layers)) {
      if (k === key) continue;
      const other = partById(entry.partId, extraParts);
      if (other && other.mesh === part.mesh) {
        return fail('CONFLICT',
          `Refused: mesh "${part.mesh}" is already applied as part "${entry.partId}" ` +
          `(${other.category}) on attire "${attireSlot}". One mesh cannot be applied twice ` +
          `under two parts — remove "${entry.partId}" first, then apply "${partId}". ` +
          `Existing part was left untouched.`,
          { conflictWith: entry.partId, mesh: part.mesh });
      }
    }
  }

  // --- Exclusive-group conflicts: resolve only by explicit replace. ---
  const group = exclusiveGroupFor(part.category);
  if (group === 'scalp' && c.flags.bald && !replace) {
    return fail('CONFLICT',
      `Refused: character "${c.name}" is flagged bald, which conflicts with hairstyle part "${partId}". ` +
      `Clear the bald flag or re-apply with replace:true to record the replacement. Existing state was left untouched.`,
      { conflictWith: 'bald flag' });
  }
  if (group === 'facialHair' && c.flags.cleanShaven && !replace) {
    return fail('CONFLICT',
      `Refused: character "${c.name}" is flagged clean-shaven, which conflicts with beard/facial-hair part "${partId}". ` +
      `Clear the clean-shaven flag or re-apply with replace:true. Existing state was left untouched.`,
      { conflictWith: 'cleanShaven flag' });
  }
  if (group) {
    for (const [k, entry] of Object.entries(attire.layers)) {
      const other = partById(entry.partId, extraParts);
      if (!other || k === key) continue;
      if (exclusiveGroupFor(other.category) === group) {
        if (!replace) {
          return fail('CONFLICT',
            `Refused: part "${partId}" (${part.category}) conflicts with already-applied part ` +
            `"${entry.partId}" (${other.category}) — both claim the exclusive group "${group}" ` +
            `on attire "${attireSlot}". Re-apply with replace:true to record the replacement. ` +
            `Existing part was left untouched; nothing was silently overwritten.`,
            { conflictWith: entry.partId });
        }
        // replace:true — remove the conflicting occupant, record it.
        delete attire.layers[k];
        attire.layers[key] = { partId, value: o.value || null, replaced: entry.partId };
        return { ok: true, character: c, applied: partId, attireSlot, replaced: entry.partId, layer: key };
      }
    }
  }

  // --- Same-layer occupancy. ---
  const existing = attire.layers[key];
  if (existing && !replace) {
    return fail('LAYER_OCCUPIED',
      `Refused: layer "${key}" on attire "${attireSlot}" is already occupied by part "${existing.partId}". ` +
      `Re-apply with replace:true to record the replacement. Existing part was left untouched.`,
      { conflictWith: existing.partId });
  }

  // --- Layer-pool capacity (60 attire / 40 head-body per attire slot). ---
  if (!existing && layersUsed(attire, pool) >= LAYER_POOLS[pool]) {
    return fail('LAYER_FULL',
      `Refused: ${pool} layer pool is full (${LAYER_POOLS[pool]}/${LAYER_POOLS[pool]} layers used) ` +
      `on attire "${attireSlot}". Remove a part first.`);
  }

  const replaced = existing ? existing.partId : null;
  attire.layers[key] = { partId, value: o.value || null, replaced };
  return { ok: true, character: c, applied: partId, attireSlot, replaced, layer: key };
}

function removePart(roster, characterId, partId, attireSlot) {
  const c = roster.characters[characterId];
  if (!c) return fail('UNKNOWN_CHARACTER', `No character with id "${characterId}".`);
  const slot = attireSlot || 'in-ring';
  const attire = c.attire[slot];
  for (const [k, entry] of Object.entries(attire.layers)) {
    if (entry.partId === partId) {
      delete attire.layers[k];
      return { ok: true, removed: partId, attireSlot: slot };
    }
  }
  return fail('PART_NOT_APPLIED', `Part "${partId}" is not applied on attire "${slot}" of "${c.name}".`);
}

function getCharacter(roster, characterId) {
  return roster.characters[characterId] || null;
}

function listApplied(roster, characterId, attireSlot) {
  const c = roster.characters[characterId];
  if (!c) return null;
  return Object.entries(c.attire[attireSlot || 'in-ring'].layers)
    .map(([layer, entry]) => ({ layer, partId: entry.partId, value: entry.value }));
}

module.exports = {
  CATEGORIES,
  LAYER_POOLS,
  CATEGORY_POOL,
  ATTIRE_SLOTS,
  CAS_SLOTS_BASE,
  CAS_SLOTS_BANNON_CAP,
  BEARD_CARRIER,
  createRoster,
  createCharacter,
  setFlag,
  applyPart,
  removePart,
  getCharacter,
  listApplied,
  partById,
};
