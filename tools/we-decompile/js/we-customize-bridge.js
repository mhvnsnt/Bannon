// BANNON · Wrestling Empire port — Customize bridge
// Wires the WE creation/editing ports (WE_COSTUME, WE_CHARACTER,
// WE_EDITOR) into window.BANNON_CUSTOMIZE (v1.1.0 brick) as providers,
// per the provider contract in BANNON_CUSTOMIZE.html:
//   registerProvider(kind, provider), kind 'face'|'body'|'parts'|'hair'
//   provider: { name, list?(f)=>[{id,label,...}],
//               apply?(f,id,value)=>{ok,...} }
// The engine consults providers when its built-in path yields nothing;
// first ok:true wins.
//
// What the providers do: they read/write a WE costume + WE character
// attached to the fighter (f._weCostumes[1..3], f._weChar) through the
// ported WE rules (slot maxima, mirrors, shared slots, editor ranges).
// They do NOT move mesh vertices: Bannon's fighters are GLBs, WE's are
// procedural part stacks, so there is no 1:1 visual mapping yet. apply()
// returns ok:true with visual:false (data recorded, mesh unchanged) and
// the bridge exposes registerMeshAdapter(fn) for the future mesh lane;
// applyVisual(f) reports {ok:false, reason:'no-mesh-adapter'} until one
// is registered. Nothing here silently claims a visual change.
//
// If BANNON_CUSTOMIZE isn't landed yet, install() no-ops honestly with
// {ok:false, reason:'engine-absent'} and can be retried later; if the WE
// ports aren't loaded, {ok:false, reason:'we-absent'}.
//
// Brick pattern: append-only module, kill switch
// (WE_CUSTOMIZE_BRIDGE.enabled), never-throws {ok, reason} contract.
(function (root) {
'use strict';
if (root.WE_CUSTOMIZE_BRIDGE) return; // idempotent — never double-install

function ok(v) { return { ok: true, value: v }; }
function fail(reason) { return { ok: false, reason: reason }; }

var installed = false;
var meshAdapter = null;

function we() {
  return {
    costume: root.WE_COSTUME || null,
    character: root.WE_CHARACTER || null,
    editor: root.WE_EDITOR || null
  };
}
function engine() { return root.BANNON_CUSTOMIZE || null; }

// ---- Fighter-attached WE state. Costumes 1..3 (WE no_costumes = 3);
// the active index lives on the fighter so the engine can switch attire.
function weCostumes(f) {
  if (!f._weCostumes) {
    var C = we().costume;
    f._weCostumes = [null,
      C ? C.create(f._weCharId || 0, 1) : null,
      C ? C.create(f._weCharId || 0, 2) : null,
      C ? C.create(f._weCharId || 0, 3) : null];
    f._weCostumeIndex = 1;
  }
  return f._weCostumes;
}
function weCostume(f) {
  var all = weCostumes(f);
  return all[f._weCostumeIndex || 1];
}
function weChar(f) {
  if (!f._weChar) {
    var CH = we().character;
    if (!CH) return null;
    var c = CH.create ? CH.create() : null;
    if (!c) return null;
    c.name = f.name || c.name;
    f._weChar = c;
  }
  return f._weChar;
}
function setCostumeIndex(f, n) {
  if (!f || n < 1 || n > 3) return fail('bad-costume-index');
  weCostumes(f);
  f._weCostumeIndex = n;
  return ok(n);
}

// ---- Provider list builders. Items carry {id, label, slot, channel,
// min, max, value} so a UI can render them as sliders/pickers.
function variantItems(prefix, label, slot, channel, max, current) {
  var items = [];
  for (var v = 0; v <= max; v++) {
    items.push({
      id: prefix + '-' + v, label: label + ' ' + v,
      slot: slot, channel: channel, value: v,
      current: v === current
    });
  }
  return items;
}
function rangeItem(id, label, min, max, step, value) {
  return { id: id, label: label, min: min, max: max, step: step, value: value };
}

function faceProvider() {
  var C = we().costume;
  return {
    name: 'we-face',
    list: function (f) {
      try {
        if (!C || !f) return [];
        var co = weCostume(f);
        var out = [];
        out = out.concat(variantItems('we-face-tex', 'Face', 17, 'texture',
          C.SLOT_MAX[17].texture, co.texture[17]));
        out = out.concat(variantItems('we-face-shape', 'Face shape', 17, 'shape',
          C.SLOT_MAX[17].shape, co.shape[17]));
        out.push(rangeItem('we-face-flesh', 'Face flesh', 0,
          C.SLOT_MAX[17].flesh, 1, co.flesh[17]));
        return out;
      } catch (e) { return []; }
    },
    apply: function (f, id, value) {
      return applyCostumeChange(f, id, value, 17);
    }
  };
}
function hairProvider() {
  var C = we().costume;
  return {
    name: 'we-hair',
    list: function (f) {
      try {
        if (!C || !f) return [];
        var co = weCostume(f);
        var out = [];
        out = out.concat(variantItems('we-hair-shape', 'Hair', 18, 'shape',
          C.SLOT_MAX[18].shape, co.shape[18]));
        out = out.concat(variantItems('we-hair-tex', 'Hair tint', 18, 'texture',
          C.SLOT_MAX[18].texture, co.texture[18]));
        return out;
      } catch (e) { return []; }
    },
    apply: function (f, id, value) {
      return applyCostumeChange(f, id, value, 18);
    }
  };
}
function partsProvider() {
  var C = we().costume;
  return {
    name: 'we-parts',
    list: function (f) {
      try {
        if (!C || !f) return [];
        var co = weCostume(f);
        var out = [];
        for (var slot = 1; slot <= 33; slot++) {
          if (slot === 17 || slot === 18) continue; // face/hair providers own these
          var max = C.SLOT_MAX[slot];
          var name = (C.SLOT_NAMES && C.SLOT_NAMES[slot]) || ('Slot ' + slot);
          if (max.texture > 0) {
            out.push(rangeItem('we-part-' + slot + '-tex', name + ' texture',
              0, max.texture, 1, co.texture[slot]));
          }
          if (max.shape > 0) {
            out.push(rangeItem('we-part-' + slot + '-shape', name + ' shape',
              0, max.shape, 1, co.shape[slot]));
          }
          if (max.flesh > 0) {
            out.push(rangeItem('we-part-' + slot + '-flesh', name + ' flesh',
              0, max.flesh, 1, co.flesh[slot]));
          }
        }
        return out;
      } catch (e) { return []; }
    },
    apply: function (f, id, value) {
      return applyCostumeChange(f, id, value, 0);
    }
  };
}
function bodyProvider() {
  var E = we().editor;
  return {
    name: 'we-body',
    list: function (f) {
      try {
        if (!E || !f) return [];
        var c = weChar(f);
        if (!c) return [];
        var F = E.FIELDS;
        return [
          rangeItem('we-body-height', 'Height', F.height.min, F.height.max,
            F.height.step, c.height),
          rangeItem('we-body-bodymass', 'Body mass', F.bodyMass.min, F.bodyMass.max,
            F.bodyMass.step, c.bodyMass),
          rangeItem('we-body-muscle', 'Muscle mass', F.muscleMass.min, F.muscleMass.max,
            F.muscleMass.step, c.muscleMass),
          rangeItem('we-body-armmass', 'Arm mass', F.armMass.min, F.armMass.max,
            F.armMass.step, c.armMass)
        ];
      } catch (e) { return []; }
    },
    apply: function (f, id, value) {
      try {
        var E2 = we().editor;
        if (!E2 || !f) return { ok: false };
        var c = weChar(f);
        if (!c) return { ok: false };
        var r = null;
        if (id === 'we-body-height') r = E2.setHeight(c, value);
        else if (id === 'we-body-bodymass') r = E2.setBodyMass(c, value);
        else if (id === 'we-body-muscle') r = E2.setMuscleMass(c, value);
        else if (id === 'we-body-armmass') r = E2.setArmMass(c, value);
        else return { ok: false };
        if (!r || !r.ok) return { ok: false, reason: r ? r.reason : 'body-failed' };
        afterChange(f, { kind: 'body', id: id, value: value });
        return { ok: true, id: id, value: value, visual: !!meshAdapter };
      } catch (e) { return { ok: false, reason: 'body-failed' }; }
    }
  };
}

// ---- Shared costume apply. Id forms:
//   we-face-tex-N / we-face-shape-N / we-face-flesh (value)
//   we-hair-shape-N / we-hair-tex-N
//   we-part-<slot>-tex|shape|flesh (value)
// A trailing -N in the id is the variant; otherwise `value` is used.
function applyCostumeChange(f, id, value, fixedSlot) {
  try {
    var C = we().costume;
    if (!C || !f || typeof id !== 'string') return { ok: false };
    var m = id.match(/^we-(face|hair|part)-(\d+)?-?(tex|shape|flesh)?-?(\d+)?$/);
    var m2 = id.match(/^we-part-(\d+)-(tex|shape|flesh)$/);
    var slot = fixedSlot, channel = null, variant = value;
    if (m2) {
      slot = parseInt(m2[1], 10);
      channel = m2[2];
    } else if (m) {
      channel = m[3] || null;
      if (m[4] !== undefined && m[4] !== '') variant = parseInt(m[4], 10);
      if (m[1] === 'face') slot = 17;
      if (m[1] === 'hair') slot = 18;
    } else {
      return { ok: false };
    }
    if (!slot || !channel || variant === undefined || variant === null) {
      return { ok: false };
    }
    variant = Math.round(Number(variant));
    if (!isFinite(variant)) return { ok: false, reason: 'bad-value' };
    var co = weCostume(f);
    var r = null;
    if (channel === 'tex' || channel === 'texture') r = C.setTexture(co, slot, variant);
    else if (channel === 'shape') r = C.setShape(co, slot, variant);
    else if (channel === 'flesh') r = C.setFlesh(co, slot, variant);
    if (!r || !r.ok) return { ok: false, reason: r ? r.reason : 'costume-failed' };
    // setTexture/setShape/setFlesh clamp to the slot max — report the
    // stored value, not the requested one.
    var stored = variant;
    if (channel === 'tex' || channel === 'texture') stored = co.texture[slot];
    else if (channel === 'shape') stored = co.shape[slot];
    else if (channel === 'flesh') stored = co.flesh[slot];
    afterChange(f, { kind: 'costume', slot: slot, channel: channel, value: stored });
    return { ok: true, id: id, slot: slot, channel: channel, value: stored,
      requested: variant, clamped: stored !== variant, visual: !!meshAdapter };
  } catch (e) { return { ok: false, reason: 'costume-failed' }; }
}

function afterChange(f, change) {
  if (meshAdapter) {
    try { meshAdapter(f, weCostume(f), change); } catch (e) {}
  }
}

// ---- Mesh adapter (future mesh lane). fn(f, costume, change).
function registerMeshAdapter(fn) {
  if (typeof fn !== 'function') return fail('bad-adapter');
  meshAdapter = fn;
  return ok(true);
}
function applyVisual(f) {
  if (!f) return fail('no-fighter');
  if (!meshAdapter) return fail('no-mesh-adapter');
  try {
    meshAdapter(f, weCostume(f), { kind: 'full' });
    return ok(true);
  } catch (e) { return fail('mesh-adapter-failed'); }
}

// ---- install(): register the four providers. Safe to retry; returns
// {ok:false, reason:'engine-absent'|'we-absent'} instead of throwing.
function install() {
  try {
    var B = engine();
    if (!B || typeof B.registerProvider !== 'function') {
      return fail('engine-absent');
    }
    var w = we();
    if (!w.costume || !w.character || !w.editor) return fail('we-absent');
    if (installed) return ok('already-installed');
    B.registerProvider('face', faceProvider());
    B.registerProvider('hair', hairProvider());
    B.registerProvider('body', bodyProvider());
    B.registerProvider('parts', partsProvider());
    installed = true;
    return ok('installed');
  } catch (e) { return fail('install-failed'); }
}

function status() {
  var B = engine();
  var w = we();
  return {
    enabled: api.enabled,
    installed: installed,
    enginePresent: !!B,
    engineEnabled: B ? !!B.enabled : null,
    weCostume: !!w.costume, weCharacter: !!w.character, weEditor: !!w.editor,
    meshAdapter: !!meshAdapter
  };
}

var api = {
  enabled: true,
  install: install, status: status,
  registerMeshAdapter: registerMeshAdapter, applyVisual: applyVisual,
  getWeCostume: weCostume, getWeCostumes: weCostumes, getWeChar: weChar,
  setCostumeIndex: setCostumeIndex
};
root.WE_CUSTOMIZE_BRIDGE = api;
if (typeof module !== 'undefined' && module.exports) module.exports = api;
})(typeof window !== 'undefined' ? window : (typeof global !== 'undefined' ? global : this));
