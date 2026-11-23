// Bannon CAS picker wiring — draft brick (owner order 2026-11-22).
// Workspace only. Not merged, not appended, not live.
// Namespace BANNON_CAS_PICKER_WIRING.
//
// WHAT THIS IS
// The wiring that registers the CAS picker + hair/beard growth +
// infinite attire slots into the choosable system, for the four
// creation screens: Create-A-Superstar, Create-A-Wrestler, barber,
// attire slots. It wires bricks together; it invents no parts, no
// meshes, no styles. A part is choosable only when the brick that
// owns it says it is in hand; anything else refuses with the exact
// supply (DLC pack, model GLB, authored variant) — see the refuse
// contract in each brick.
//
// DEPENDENCIES (injected — this file requires nothing itself, so it
// lands anywhere; the caller passes the bricks in):
//   casSwap          bannon-cas-swap/src/cas-swap.js (roster engine)
//   casSwapInventory bannon-cas-swap/src/inventory.js (GLB matrix)
//   casParts         bannon-cas-parts/bannon-cas-parts.js (catalog)
//   hairGrowth       bannon-hair-growth-bricks/bannon-hair-growth.js
//   cawInfinite      bannon-caw-infinite/bannon-caw-infinite.js
//
// SCREENS
//   create-a-superstar / create-a-wrestler — CAS picker: mesh parts
//     from the GLB matrix (shared-slot strict, reconciled 2026-11-22)
//     + catalog parts that are in-hand or Bannon-original.
//   barber — hair/beard styles + dye from the hair-growth brick
//     (10 hair styles, 10 beard styles, 11 dye colours, all
//     Bannon-original; length gates enforced by barberVisit).
//   attire — attire slots: 2K26 base 2 per superstar (in-ring +
//     entrance), Bannon extension to a 10,000 practical cap, via the
//     hair-growth wardrobe + the infinite-slots vault.
//
// REFUSE CONTRACT: any screen whose bricks are not supplied registers
// as MISSING (never as live-but-empty). Any part not in hand refuses
// with {ok:false, status:'MISSING', reason, supply}. Nothing is
// invented, and no screen silently drops a category it cannot serve.

'use strict';

function fail(reason, extra) {
  var r = { ok: false, status: 'INVALID', reason: reason };
  if (extra) { Object.keys(extra).forEach(function (k) { r[k] = extra[k]; }); }
  return r;
}
function missing(reason, extra) {
  var r = { ok: false, status: 'MISSING', reason: reason };
  if (extra) { Object.keys(extra).forEach(function (k) { r[k] = extra[k]; }); }
  return r;
}
function clone(o) { return JSON.parse(JSON.stringify(o)); }

var SCREENS = ['create-a-superstar', 'create-a-wrestler', 'barber', 'attire'];

// Which injected functions each screen needs. A brick counts as present
// only when every function its screens need is a function — a half
// loaded brick is a missing brick, not a live screen.
var SCREEN_NEEDS = {
  'create-a-superstar': [
    ['casSwap', 'createRoster'], ['casSwap', 'createCharacter'],
    ['casSwap', 'applyPart'],
    ['casParts', 'pickPart'], ['casParts', 'slotsForModel']
  ],
  'create-a-wrestler': [
    ['casSwap', 'createRoster'], ['casSwap', 'createCharacter'],
    ['casSwap', 'applyPart'],
    ['casParts', 'pickPart'], ['casParts', 'slotsForModel']
  ],
  'barber': [
    ['hairGrowth', 'createCharacterHair'], ['hairGrowth', 'barberVisit'],
    ['hairGrowth', 'listHairStyles'], ['hairGrowth', 'listBeardStyles'],
    ['hairGrowth', 'listDyeColors']
  ],
  'attire': [
    ['hairGrowth', 'createAttireWardrobe'], ['hairGrowth', 'addAttireSlot'],
    ['hairGrowth', 'getAttireBase'],
    ['cawInfinite', 'createVault'], ['cawInfinite', 'createCharacter'],
    ['cawInfinite', 'createAttire']
  ]
};

var BRICK_SUPPLY = {
  casSwap: 'bannon-cas-swap/src/cas-swap.js (roster swap engine)',
  casSwapInventory: 'bannon-cas-swap/src/inventory.js (GLB mesh matrix)',
  casParts: 'bannon-cas-parts/bannon-cas-parts.js (CAS parts catalog)',
  hairGrowth: 'bannon-hair-growth-bricks/bannon-hair-growth.js (hair/beard growth + barber + attire wardrobe)',
  cawInfinite: 'bannon-caw-infinite/bannon-caw-infinite.js (infinite CAS slots vault)'
};

function brickPresent(deps, brick, fnName) {
  return !!(deps && deps[brick] && typeof deps[brick][fnName] === 'function');
}

function screenStatus(deps, screen) {
  var needs = SCREEN_NEEDS[screen];
  var missingBricks = [];
  needs.forEach(function (need) {
    var brick = need[0], fnName = need[1];
    if (!brickPresent(deps, brick, fnName) && missingBricks.indexOf(brick) === -1) {
      missingBricks.push(brick);
    }
  });
  if (missingBricks.length === 0) {
    return { screen: screen, status: 'live' };
  }
  return { screen: screen, status: 'MISSING',
    reason: screen + ' cannot run — missing brick(s): ' + missingBricks.join(', '),
    supply: missingBricks.map(function (b) { return BRICK_SUPPLY[b]; }).join('; ') };
}

// Register the picker. At least one brick must be supplied; every
// screen reports live or MISSING independently, so a partial install
// still shows exactly what works and what does not.
function registerPicker(deps) {
  deps = deps || {};
  var supplied = Object.keys(BRICK_SUPPLY).filter(function (b) { return !!deps[b]; });
  if (supplied.length === 0) {
    return missing('no CAS bricks supplied — nothing to register',
      { supply: 'at least one of: ' + Object.keys(BRICK_SUPPLY).map(function (b) { return BRICK_SUPPLY[b]; }).join('; ') });
  }
  var screens = {};
  SCREENS.forEach(function (s) { screens[s] = screenStatus(deps, s); });
  var live = SCREENS.filter(function (s) { return screens[s].status === 'live'; });
  var missingScreens = SCREENS.filter(function (s) { return screens[s].status !== 'live'; });
  return { ok: true, suppliedBricks: supplied, screens: screens,
    liveScreens: live, missingScreens: missingScreens,
    note: live.length === SCREENS.length
      ? 'All 4 creation screens live.'
      : 'Partial registration: ' + live.length + '/4 screens live; the rest refuse MISSING with their supply named.' };
}

function listScreens() { return SCREENS.slice(); }

// What can be chosen on a screen, for one model (GLB matrix) where the
// screen is model-backed. Choosable = in hand (mesh on the model, or
// catalog status in-hand / bannon). Everything else is listed under
// refused with its supply — never silently dropped.
function listChoosable(deps, screen, modelId) {
  if (SCREENS.indexOf(screen) === -1) {
    return fail('unknown screen: ' + screen, { known: SCREENS.slice() });
  }
  var st = screenStatus(deps || {}, screen);
  if (st.status !== 'live') { return missing(st.reason, { screen: screen, supply: st.supply }); }

  if (screen === 'create-a-superstar' || screen === 'create-a-wrestler') {
    if (!modelId) { return fail('listChoosable needs a modelId for ' + screen); }
    var slots = deps.casParts.slotsForModel(modelId);
    if (!slots.ok) { return slots; }
    var choosable = [], refused = [];
    // Catalog parts: in-hand / Bannon-original are choosable; the rest
    // refuse with their supply (e.g. SF DLC not in hand).
    deps.casParts.PARTS.forEach(function (p) {
      if (p.status === 'in-hand' || p.status === 'bannon') {
        choosable.push({ id: p.id, category: p.category, label: p.label, status: p.status, via: 'catalog' });
      } else {
        refused.push({ id: p.id, category: p.category, label: p.label, reason: 'part not in hand (' + p.status + ')', supply: p.supply });
      }
    });
    // Mesh parts from the GLB matrix (when the inventory brick was
    // injected): only parts whose mesh is on THIS model are choosable
    // here — shared-slot strict, reconciled 2026-11-22.
    if (deps.casSwapInventory && deps.casSwapInventory.PARTS) {
      deps.casSwapInventory.PARTS.forEach(function (p) {
        if (p.kind === 'material') {
          choosable.push({ id: p.id, category: p.category, status: 'material-param', via: 'swap-engine', note: 'CAS parameter, no geometry' });
          return;
        }
        if (slots.slots.indexOf(p.mesh) !== -1) {
          choosable.push({ id: p.id, category: p.category, mesh: p.mesh, status: 'in-hand', via: 'swap-engine' });
        } else {
          refused.push({ id: p.id, category: p.category, mesh: p.mesh,
            reason: 'mesh ' + p.mesh + ' does not exist on ' + modelId + ' (shared-slot rule)',
            supply: 'a refit step adapting ' + p.mesh + ' to ' + modelId });
        }
      });
    }
    return { ok: true, screen: screen, model: modelId, slots: slots.slots,
      choosable: choosable, refused: refused,
      note: 'Choosable = mesh on this model, or catalog in-hand / Bannon-original. ' +
        (deps.casSwapInventory ? 'GLB matrix inventory injected.' : 'GLB matrix inventory NOT injected — mesh parts not listed; supply ' + BRICK_SUPPLY.casSwapInventory) };
  }

  if (screen === 'barber') {
    var hair = deps.hairGrowth.listHairStyles();
    var beard = deps.hairGrowth.listBeardStyles();
    var dye = deps.hairGrowth.listDyeColors();
    return { ok: true, screen: screen,
      choosable: hair.styles.map(function (s) { return { id: s.id, category: 'hairstyles', label: s.name, status: 'bannon', via: 'hair-growth' }; })
        .concat(beard.styles.map(function (s) { return { id: s.id, category: 'beard', label: s.name, status: 'bannon', via: 'hair-growth' }; }))
        .concat(dye.colors.map(function (c) { return { id: c, category: 'hair-dye', label: c, status: 'bannon', via: 'hair-growth' }; })),
      refused: [],
      note: 'All Bannon-original styles/dyes are choosable as names; length gates are enforced at barberVisit time (a style the hair has not grown to refuses, it is never faked).' };
  }

  // attire
  var base = deps.hairGrowth.getAttireBase();
  return { ok: true, screen: screen,
    choosable: [{ id: 'attire-slot', category: 'attire', status: 'live',
      via: 'hair-growth wardrobe + infinite-slots vault',
      baseSlots2K26: base.baseSlotCount2K26, casSlotsTotal2K26: base.casSlotsTotal2K26,
      extensionCap: base.extensionCap, kinds: base.kinds }],
    refused: [],
    note: '2K26 base is 2 attire slots per superstar (in-ring + entrance); Bannon extension to a 10,000 practical cap. Hair/beard looks pinned per slot resolve against live growth (locked until regrown, never faked).' };
}

// Pick / apply one thing on a screen. Routes to the brick that owns it
// and returns that brick's result unchanged — including its refusals.
function pickForScreen(deps, screen, opts) {
  opts = opts || {};
  if (SCREENS.indexOf(screen) === -1) {
    return fail('unknown screen: ' + screen, { known: SCREENS.slice() });
  }
  var st = screenStatus(deps || {}, screen);
  if (st.status !== 'live') { return missing(st.reason, { screen: screen, supply: st.supply }); }

  if (screen === 'create-a-superstar' || screen === 'create-a-wrestler') {
    if (!opts.roster || !opts.characterId || !opts.partId) {
      return fail('pickForScreen on ' + screen + ' needs {roster, characterId, partId}');
    }
    // Catalog-owned part ids go through the catalog (DLC refuses MISSING).
    if (deps.casParts.getPart(opts.partId)) {
      var picked = deps.casParts.pickPart(opts.partId, opts.characterId);
      if (!picked.ok) { return picked; }
      return { ok: true, screen: screen, character: opts.characterId, part: picked.part,
        note: 'Catalog part picked (Bannon-original / in-hand). Mesh application is the swap engine\'s job — see applyPart.' };
    }
    // Otherwise a swap-engine part id on the roster character.
    return deps.casSwap.applyPart(opts.roster, opts.characterId, opts.partId,
      { attireSlot: opts.attireSlot || 'in-ring', replace: !!opts.replace, value: opts.value || null });
  }

  if (screen === 'barber') {
    if (!opts.hairState || !opts.ops) {
      return fail('pickForScreen on barber needs {hairState, ops} (see hair-growth barberVisit)');
    }
    return deps.hairGrowth.barberVisit(opts.hairState, opts.ops);
  }

  // attire
  if (!opts.wardrobe) {
    return fail('pickForScreen on attire needs {wardrobe} from createAttireWardrobe');
  }
  return deps.hairGrowth.addAttireSlot(opts.wardrobe, opts.slot || {});
}

function summary(deps) {
  var reg = registerPicker(deps || {});
  if (!reg.ok) { return reg; }
  return { ok: true, screens: SCREENS.length, liveScreens: reg.liveScreens,
    missingScreens: reg.missingScreens,
    note: 'CAS picker wiring: Create-A-Superstar, Create-A-Wrestler, barber, attire. ' +
      'One reconciled swap rule (shared-slot strict, rigged hair refuses), ' +
      'hair/beard growth via the RDR2-curve brick, infinite slots via the vault. ' +
      'Refusals name their supply; nothing is invented.' };
}

module.exports = {
  SCREENS: SCREENS, SCREEN_NEEDS: SCREEN_NEEDS, BRICK_SUPPLY: BRICK_SUPPLY,
  registerPicker: registerPicker, listScreens: listScreens,
  listChoosable: listChoosable, pickForScreen: pickForScreen,
  summary: summary
};
