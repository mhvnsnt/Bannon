// BANNON · Wrestling Empire port — Costume
// Port of Costume.cs + the per-slot maxima from PFKAPGFJKHH.PNKNBNBFCFC
// (Wrestling Empire decompile, ilspycmd 8.2; source: mhvnsnt/game-reverse-engineering
// teardown/wrestling-empire/decompiled/Assembly-CSharp/, commit a27f6f1e30).
//
// A WE costume is 33 slots (1-based). Slots 1..16 are body limbs (same ids as the
// Character limb names); 17..33 are extras (face, hair, accessories, footwear).
// Each slot carries: texture (pattern id), shape (model id), flesh (skin/clothing
// id) and an r/g/b tint. Negative texture ids are special variants (e.g. skin
// tones on slot 3). Unity-only behaviour (mesh rebuild flags, live-fighter
// transform placement in NKDINPJOFEI/MBHKBEMIIFL) is NOT ported — the placement
// constants are preserved in docs/WE-PORT.md for a future mesh lane.
//
// Brick pattern: append-only module, kill switch (WE_COSTUME.enabled),
// never-throws {ok, reason} contract on mutating ops. Pure logic, no DOM/THREE.
(function (root) {
'use strict';
if (root.WE_COSTUME) return; // idempotent — never double-install

var NO_SLOTS = 33;

// Slot names. Slots 1..16 follow the Character limb map (LHHLFJJGHBB).
// Slots 17..33 are named from how the code uses them:
//   17 face (shape = beard/mask style; FOEINCEMPDF/FIPINFFHDDO resolve it),
//   18 hair (shape 0..8; PNOMFBOCAFF strips beards for women/kids),
//   19/20 face extras (stripped for women/kids),
//   21/22 headgear (DLFJNFBPBOM classifies; 42/43 = helmet in BMJJHEFILEF),
//   23/24 torso extras (chest armour in BMJJHEFILEF),
//   25/26 leg extras, 27 hip extra,
//   28/31 footwear (shape 0..54; FIPINFFHDDO/FOEINCEMPDF read them),
//   29/30 right-arm extras, 32/33 left-arm extras (mirrored pairs).
var SLOT_NAMES = { 1: 'Hip', 2: 'Rib', 3: 'Head', 4: 'Right Thigh', 5: 'Right Shin',
  6: 'Left Thigh', 7: 'Left Shin', 8: 'Right Shoulder', 9: 'Right Forearm',
  10: 'Right Hand', 11: 'Left Shoulder', 12: 'Left Forearm', 13: 'Left Hand',
  14: 'Right Foot', 15: 'Left Foot', 16: 'Neck', 17: 'Face', 18: 'Hair',
  19: 'Face Extra 1', 20: 'Face Extra 2', 21: 'Headgear 1', 22: 'Headgear 2',
  23: 'Torso Extra 1', 24: 'Torso Extra 2', 25: 'Leg Extra 1', 26: 'Leg Extra 2',
  27: 'Hip Extra', 28: 'Right Footwear', 29: 'Right Arm Extra 1',
  30: 'Right Arm Extra 2', 31: 'Left Footwear', 32: 'Left Arm Extra 1',
  33: 'Left Arm Extra 2' };

// Per-slot maxima (PFKAPGFJKHH.PNKNBNBFCFC):
//   texture max = BFEEOEOEFPG, flesh max = HJHFIPCDPBD, shape max = ONGGFJMFJDP.
// A max of 0 means the channel is unused for that slot (flesh/shape).
var SLOT_MAX = {
  1:  { texture: 46, flesh: 17, shape: 4 },
  2:  { texture: 60, flesh: 25, shape: 1 },
  3:  { texture: 81, flesh: 0,  shape: 14 },
  4:  { texture: 46, flesh: 17, shape: 0 },
  5:  { texture: 46, flesh: 17, shape: 0 },
  6:  { texture: 46, flesh: 17, shape: 0 },
  7:  { texture: 46, flesh: 17, shape: 0 },
  8:  { texture: 24, flesh: 12, shape: 1 },
  9:  { texture: 24, flesh: 12, shape: 1 },
  10: { texture: 14, flesh: 1,  shape: 0 },
  11: { texture: 24, flesh: 12, shape: 1 },
  12: { texture: 24, flesh: 12, shape: 1 },
  13: { texture: 14, flesh: 1,  shape: 0 },
  14: { texture: 29, flesh: 0,  shape: 0 },
  15: { texture: 29, flesh: 0,  shape: 0 },
  16: { texture: 9,  flesh: 1,  shape: 0 },
  17: { texture: 12, flesh: 100, shape: 20 },
  18: { texture: 2,  flesh: 0,  shape: 8 },
  19: { texture: 18, flesh: 0,  shape: 0 },
  20: { texture: 21, flesh: 0,  shape: 0 },
  21: { texture: 43, flesh: 0,  shape: 0 },
  22: { texture: 43, flesh: 0,  shape: 0 },
  23: { texture: 116, flesh: 0, shape: 0 },
  24: { texture: 116, flesh: 0, shape: 0 },
  25: { texture: 57, flesh: 0,  shape: 0 },
  26: { texture: 57, flesh: 0,  shape: 0 },
  27: { texture: 17, flesh: 0,  shape: 0 },
  28: { texture: 0,  flesh: 0,  shape: 54 },
  29: { texture: 30, flesh: 0,  shape: 0 },
  30: { texture: 22, flesh: 0,  shape: 0 },
  31: { texture: 0,  flesh: 0,  shape: 54 },
  32: { texture: 30, flesh: 0,  shape: 0 },
  33: { texture: 22, flesh: 0,  shape: 0 }
};

// Mirrored slot pairs (OMKMGGNDLNO + the FPLMFAFCKBL/BBHNMPNMEPJ mirrors).
var MIRROR = { 8: 11, 11: 8, 10: 13, 13: 10, 29: 32, 32: 29, 30: 33, 33: 30 };
// Slots whose data is shared across ALL costumes of a character
// (IEKNFILBIOD: head 3 + face 17..20 — editing one costume edits them all).
function isSharedSlot(slot) {
  return slot === 3 || (slot >= 17 && slot <= 20);
}

function randInt(min, max, rng) {
  var r = rng || Math.random;
  return Math.floor(r() * (max - min + 1)) + min;
}

// Costume.cs:7-23 — schema. Arrays are 1-based (index 0 unused).
function createCostume(charId, costumeId) {
  return {
    id: costumeId || 0,
    charID: charId || 0,
    limb: 0,
    texture: new Array(34).fill(0),
    r: new Array(34).fill(1),
    g: new Array(34).fill(1),
    b: new Array(34).fill(1),
    flesh: new Array(34).fill(0),
    shape: new Array(34).fill(0)
  };
}

var API = {
  enabled: true, // KILL SWITCH
  version: '1.0.0-we-port',
  NO_SLOTS: NO_SLOTS,
  SLOT_NAMES: SLOT_NAMES,
  SLOT_MAX: SLOT_MAX,
  create: createCostume,
  isSharedSlot: isSharedSlot,

  // ---- PNNCNPKGGGD: fresh default costume. texture=1 on limbs 1..12
  // (except 10) + 17; flesh=1 on 10/13/16; shape[4]=100; head texture
  // random 1..3. Colours all white.
  reset: function (co, charId, costumeId, rng) {
    try {
      if (!API.enabled) return { ok: false, reason: 'disabled' };
      if (!co) return { ok: false, reason: 'bad-args' };
      co.id = costumeId || 0;
      co.charID = charId || 0;
      for (var limb = 1; limb <= NO_SLOTS; limb++) {
        co.texture[limb] = 0;
        co.shape[limb] = 0;
        co.flesh[limb] = 0;
        if ((limb <= 12 && limb !== 10) || limb === 17) co.texture[limb] = 1;
        co.r[limb] = 1; co.g[limb] = 1; co.b[limb] = 1;
      }
      co.flesh[10] = 1; co.flesh[13] = 1; co.flesh[16] = 1;
      co.shape[4] = 100;
      co.texture[3] = randInt(1, 3, rng);
      return { ok: true };
    } catch (e) { return { ok: false, reason: 'reset-failed', error: String(e && e.message || e) }; }
  },

  // ---- JIIFJIOKOON: copy one slot (shape+texture+flesh+colour) from a
  // source costume's slot to this costume's slot. Works within a costume
  // too (pass the same costume twice) — that is how mirroring works.
  copySlot: function (co, src, fromSlot, toSlot) {
    try {
      if (!API.enabled) return { ok: false, reason: 'disabled' };
      if (!co || !src || fromSlot < 1 || fromSlot > NO_SLOTS ||
          toSlot < 1 || toSlot > NO_SLOTS) return { ok: false, reason: 'bad-args' };
      co.shape[toSlot] = src.shape[fromSlot];
      co.texture[toSlot] = src.texture[fromSlot];
      co.flesh[toSlot] = src.flesh[fromSlot];
      co.r[toSlot] = src.r[fromSlot];
      co.g[toSlot] = src.g[fromSlot];
      co.b[toSlot] = src.b[fromSlot];
      return { ok: true };
    } catch (e) { return { ok: false, reason: 'copy-slot-failed', error: String(e && e.message || e) }; }
  },

  // ---- IKJJFBMJAFA: copy only the colour of a slot.
  copyColor: function (co, src, fromSlot, toSlot) {
    if (!co || !src) return { ok: false, reason: 'bad-args' };
    co.r[toSlot] = src.r[fromSlot];
    co.g[toSlot] = src.g[fromSlot];
    co.b[toSlot] = src.b[fromSlot];
    return { ok: true };
  },

  // ---- GOJJIPDDJPI: copy a whole costume. mode 0 = copy everything except
  // shared slots (head/face stay personal); mode != 0 = copy ONLY the
  // shared slots. (In the editor scene the normalise step is skipped;
  // the port always normalises when char info is supplied.)
  copyCostume: function (co, src, mode, charInfo) {
    try {
      if (!API.enabled) return { ok: false, reason: 'disabled' };
      if (!co || !src) return { ok: false, reason: 'bad-args' };
      for (var limb = 1; limb <= NO_SLOTS; limb++) {
        var shared = isSharedSlot(limb);
        var copyIt = false;
        if (shared) { if (mode !== 0) copyIt = true; }
        else if (mode >= 0) copyIt = true;
        if (copyIt) API.copySlot(co, src, limb, limb);
      }
      if (charInfo) API.normalize(co, charInfo);
      return { ok: true };
    } catch (e) { return { ok: false, reason: 'copy-costume-failed', error: String(e && e.message || e) }; }
  },

  // ---- OMKMGGNDLNO: mirror right-side slots onto the left (8->11, 29->32, 30->33).
  mirrorSides: function (co) {
    if (!co) return { ok: false, reason: 'bad-args' };
    API.copySlot(co, co, 8, 11);
    API.copySlot(co, co, 29, 32);
    API.copySlot(co, co, 30, 33);
    return { ok: true };
  },

  // ---- IFBDDHNFDMO: are the two sides symmetric? (slot 8/11 or 10/13 —
  // flesh, texture and colour must match on both sides + arm extras.)
  sidesMatch: function (co, slot) {
    if (!co) return false;
    if (slot === 8 || slot === 11) {
      if (co.flesh[8] !== co.flesh[11]) return false;
      if (co.texture[8] !== co.texture[11]) return false;
      if (co.r[8] !== co.r[11] || co.g[8] !== co.g[11] || co.b[8] !== co.b[11]) return false;
      if (co.texture[29] !== co.texture[32]) return false;
      if (co.r[29] !== co.r[32] || co.g[29] !== co.g[32] || co.b[29] !== co.b[32]) return false;
      if (co.texture[30] !== co.texture[33]) return false;
      if (co.r[30] !== co.r[33] || co.g[30] !== co.g[33] || co.b[30] !== co.b[33]) return false;
    }
    if (slot === 10 || slot === 13) {
      if (co.flesh[10] !== co.flesh[13]) return false;
      if (co.texture[10] !== co.texture[13]) return false;
      if (co.r[10] !== co.r[13] || co.g[10] !== co.g[13] || co.b[10] !== co.b[13]) return false;
    }
    return true;
  },

  // ---- DOMMLLHKCFO: skin tone from the head texture: 0 light, 1 medium,
  // 2 dark. (Ranges are verbatim.)
  skinTone: function (co) {
    if (!co) return 0;
    var t = co.texture[3];
    if ((t >= -21 && t <= -15) || (t >= 51 && t <= 60) || (t >= 76 && t <= 78) || t === 82) return 1;
    if (t === -31 || (t >= -25 && t <= -22) || (t >= 61 && t <= 71)) return 2;
    return 0;
  },

  // ---- EJKFJMMEFIK / BMHCNCCGGPP: skin colour = head tint * tone multiplier
  // (medium 0.75 grey, dark 0.5/0.45/0.3); head textures -10 / 71..75 darken
  // a further 0.25x (masks/paint).
  skinColor: function (co, masked) {
    var tone = API.skinTone(co);
    var mult = [1, 1, 1];
    if (tone === 1) mult = [0.75, 0.75, 0.75];
    if (tone === 2) mult = [0.5, 0.45, 0.3];
    var out = [co.r[3] * mult[0], co.g[3] * mult[1], co.b[3] * mult[2]];
    if (masked || co.texture[3] === -10 || (co.texture[3] >= 71 && co.texture[3] <= 75)) {
      out = [out[0] * 0.25, out[1] * 0.25, out[2] * 0.25];
    }
    return out;
  },

  // ---- PECBLILPPAJ: skin brightness factor by tone: 0.5 / 0.4 / 0.3.
  skinBrightness: function (co) {
    var tone = API.skinTone(co);
    return tone === 1 ? 0.4 : (tone === 2 ? 0.3 : 0.5);
  },

  // ---- IDBKANAFCCH: per-slot coverage 0 / 0.5 / 0.6 — how much of the limb
  // the outfit covers (used for skin-exposure / rating checks). Verbatim
  // texture-id tables per slot.
  coverage: function (co, slot) {
    if (!co || slot < 1 || slot > NO_SLOTS) return 0;
    var t = co.texture[slot];
    if (slot === 1) {
      if (t === 2 || t === 5 || t === 11 || t === 30 || t === 31 || t === 32) return 0.5;
      if (t === 40) return 0.6;
    }
    if (slot === 2) {
      if (t === 2 || t === 5 || t === 8 || t === 31) return 0.5;
      if (t === 52 || t === 53) return 0.6;
    }
    if (slot === 8 || slot === 11) {
      if (t === 2 || t === 9 || t === 13 || t === 20 || t === 21) return 0.5;
      if (t === 22) return 0.6;
    }
    if (slot === 10 || slot === 13) {
      if (t === 2 || t === 4) return 0.5;
      if (t === 12) return 0.6;
    }
    if (slot === 14 || slot === 15) {
      if (t > 0) return 0.5;
      if (t === 28) return 0.6;
    }
    if (slot === 16 && t === 7) return 0.6;
    if (slot === 21 || slot === 22) {
      if (t === 42 || t === 43) return 0.6;
      return 0.5;
    }
    if (slot === 23 || slot === 24) {
      if (t === 7 || t === 8 || t === 24 || (t >= 26 && t <= 29) || t === 39 || t === 40 ||
          t === 70 || (t >= 72 && t <= 74) || t === 78 || t === 79) return 0.5;
      if (t === 75 || t === 76 || t === 77) return 0.6;
    }
    if (slot === 25 || slot === 26) {
      if (t === 17 || t === 18 || t === 31) return 0.5;
      if (t === 48) return 0.6;
      if (t >= -8 && t <= -1) return 0.5;
    }
    if (slot === 29 || slot === 32) {
      if ((t >= 1 && t <= 4) || t === 12) return 0.5;
      if (t === 22 || t === 23) return 0.6;
    }
    if (slot === 30 || slot === 33) {
      if ((t >= 1 && t <= 2) || (t >= 9 && t <= 12) || t === 15) return 0.5;
      if (t === 18) return 0.6;
    }
    return 0;
  },

  // ---- BMJJHEFILEF: per-limb protection ("shield") 0..1 from armour items.
  // Verbatim texture/shape tables.
  protection: function (co, limb) {
    if (!co) return 0;
    var p = 0;
    var t = co.texture, s = co.shape;
    if (limb === 1 || (limb >= 4 && limb <= 7) || limb === 14 || limb === 15) {
      if (t[1] === 40) p = 1;
      if (t[25] === 48 || t[26] === 48) p = 1;
    }
    if ((limb === 5 || limb === 7 || limb === 14 || limb === 15) && (t[25] === 49 || t[29] === 48)) p = 1;
    if ((limb === 14 || limb === 15) && t[limb] === 28) p = 1;
    if (limb === 2) {
      for (var i = 23; i <= 24; i++) {
        if (t[i] === 76) p = 0.5;
        if (t[i] === 8 || t[i] === 72 || t[i] === 73 || t[i] === 79) p = 0.8;
        if (t[i] === 75) p = 1;
      }
      if (t[2] === 52 || t[2] === 53) p = 1;
    }
    if (limb === 3) {
      for (var j = 21; j <= 22; j++) {
        if (t[j] === 42 || t[j] === 43) p = 1;
      }
      for (var k = 28; k <= 31; k += 3) {
        if ((s[k] === 22 || s[k] === 25 || s[k] === 28 || s[k] === 36) && p < 0.8) p = 0.8;
        if ((s[k] === 18 || s[k] === 19 || s[k] === 24 || s[k] === 39) && p < 0.9) p = 0.9;
        if ((s[k] === 14 || s[k] === 31) && p < 0.95) p = 0.95;
        if (s[k] === 40 || s[k] === 41) p = 1;
      }
      if (p > 0 && (t[2] === 52 || t[23] === 75 || t[24] === 75)) p = 1;
    }
    if (((limb >= 8 && limb <= 9) || (limb >= 11 && limb <= 12)) && t[limb] === 22) p = 1;
    if ((limb === 8 || limb === 11) && (t[limb + 21] === 22 || t[limb + 21] === 23)) p = 0.5;
    if (limb === 9 || limb === 12) {
      if (t[limb + 21] === 18) p = 0.5;
      if (t[limb + 21] === 19) p = 1;
    }
    if (limb === 10 || limb === 13) {
      if (t[limb] === 12) p = 1;
      if (t[limb - 2] === 22) p = 1;
    }
    return p;
  },

  // ---- EMDGBOJGEJI: similarity % between two costumes (100 = identical).
  // Compares flesh on 1/2/8/11 (slot 2 only if both chars share a gender),
  // texture on all slots except 3,4,5,6,7,9,11,17,18,19,20,28,31, and shape
  // on 1/2/9/12/28/31. Needs the two chars' genders for the slot-2 rule.
  similarity: function (a, b, genderA, genderB) {
    if (!a || !b) return 0;
    var diff = 0, total = 0;
    var skipTexture = { 3: 1, 4: 1, 5: 1, 6: 1, 7: 1, 9: 1, 11: 1, 17: 1, 18: 1, 19: 1, 20: 1, 28: 1, 31: 1 };
    var shapeSlots = { 1: 1, 2: 1, 9: 1, 12: 1, 28: 1, 31: 1 };
    for (var limb = 1; limb <= NO_SLOTS; limb++) {
      if ((limb === 2 && genderA === genderB) || limb === 1 || limb === 8 || limb === 11) {
        total += 1;
        if (a.flesh[limb] !== b.flesh[limb]) diff += 1;
      }
      if (!skipTexture[limb]) {
        total += 1;
        if (a.texture[limb] !== b.texture[limb]) diff += 1;
      }
      if (shapeSlots[limb]) {
        total += 1;
        if (a.shape[limb] !== b.shape[limb]) diff += 1;
      }
    }
    return total ? 100 - (diff / total) * 100 : 100;
  },

  // ---- CBCDGCGFGJC: count of differing lower-body textures (1, 25, 26, 14).
  lowerBodyDiff: function (a, b) {
    if (!a || !b) return 0;
    var n = 0;
    if (a.texture[1] !== b.texture[1]) n++;
    if (a.texture[25] !== b.texture[25]) n++;
    if (a.texture[26] !== b.texture[26]) n++;
    if (a.texture[14] !== b.texture[14]) n++;
    return n;
  },

  // ---- BDEFODLPNMB: count of "revealing" flesh flags (used by the editor's
  // ApplyChanges to fire news items when a character gets more revealing).
  revealingCount: function (co) {
    if (!co) return 0;
    var n = 0;
    if (co.flesh[8] === 3 || co.flesh[11] === 3) n++;
    if (co.flesh[8] === 4 || co.flesh[11] === 4) n++;
    if (co.flesh[8] === 11 || co.flesh[11] === 11) n++;
    if (co.flesh[8] === 12 || co.flesh[11] === 12) n++;
    if (co.flesh[2] === 6 || co.flesh[2] === 9 || co.flesh[2] === 12 ||
        (co.flesh[2] >= 19 && co.flesh[2] <= 21)) n++;
    if (co.flesh[1] === 16 || co.flesh[1] === 17) n++;
    return n;
  },

  // ---- JOBBMFONMFA: flesh "level" for a slot: 0 none, 1 some, 2 full.
  fleshLevel: function (co, slot) {
    if (!co) return 0;
    var result = 0;
    if (co.flesh[slot] !== 0) result = 1;
    if (slot === 2 && ((co.flesh[slot] >= 1 && co.flesh[slot] <= 6) ||
        (co.flesh[slot] >= 19 && co.flesh[slot] <= 21))) result = 2;
    if (slot === 8 || slot === 11) {
      if (co.flesh[slot] >= 1 && co.flesh[slot] <= 4) result = 2;
      if (co.flesh[slot] === 11 || co.flesh[slot] === 12) result = 2;
    }
    if (slot === 10 || slot === 13) {
      if (co.texture[slot] >= 4 && co.texture[slot] !== 7) result = 1;
      if (co.texture[slot] === 0) result = 2;
    }
    if (slot === 16) {
      result = 0;
      if (co.texture[slot] >= 3) result = 1;
      if (co.texture[slot] === 0) result = 2;
    }
    return result;
  },

  // ---- KNDHFANGOKA: texture "material" flag: 100 for glossy textures
  // (4,5,9,10,13,14), -1 for negative (special) textures, else 0.
  textureFlag: function (co, slot) {
    if (!co) return 0;
    var t = co.texture[slot];
    if (t === 4 || t === 5 || t === 9 || t === 10 || t === 13 || t === 14) return 100;
    if (t < 0) return -1;
    return 0;
  },

  // ---- FIPINFFHDDO: effective hair style (shape[18]) after footwear rules:
  // certain footwear shapes (11/12) or hair shapes >= 5 with incompatible
  // footwear zero it out.
  effectiveHair: function (co) {
    if (!co) return 0;
    var hair = co.shape[18];
    for (var i = 1; i <= 2; i++) {
      var shoe = i === 2 ? co.shape[31] : co.shape[28];
      if (shoe === 11 || shoe === 12) hair = 0;
      var compatible = (shoe >= 3 && shoe <= 6) || (shoe >= 11 && shoe <= 28 && shoe !== 15) ||
        shoe === 31 || (shoe >= 36 && shoe <= 44);
      if (compatible && hair >= 5) hair = 0;
    }
    return hair;
  },

  // ---- FOEINCEMPDF: effective face style (shape[17]) after footwear rules.
  // Long hair + certain footwear forces short styles; some footwear zeroes it.
  effectiveFace: function (co) {
    if (!co) return 0;
    var face = co.shape[17];
    for (var i = 1; i <= 2; i++) {
      var shoe = i === 2 ? co.shape[31] : co.shape[28];
      if ((shoe >= 3 && shoe <= 5) || (shoe >= 13 && shoe <= 23) || shoe === 27 ||
          (shoe >= 36 && shoe <= 39) || (shoe >= 41 && shoe <= 44) ||
          (shoe >= 57 && shoe <= 63) || shoe === 66) {
        if ((face >= 3 && face <= 12) || face === -4 || (face >= 17 && face <= 19)) face = 1;
        if (face === 9) face = 2;
        if (((shoe >= 3 && shoe <= 5) || shoe === 14 || shoe === 26 || shoe === 27 ||
            shoe === 40 || shoe === 41 || shoe === 62) && face >= -3 && face <= -1) face = 2;
        if (shoe === 5 && (face === 2 || co.shape[17] === 16)) face = 1;
        if (face === -3) face = -2;
        if (co.shape[17] === 13 || co.shape[17] === 14) face = 0;
      }
      if (shoe === 6 || shoe === 11 || shoe === 12 || shoe === 24 || shoe === 28 ||
          shoe === 31 || shoe === 40 || shoe === 46 || shoe === 60 || shoe === 61 ||
          shoe === 62 || shoe === 64 || shoe === 67) {
        face = 0;
      }
    }
    return face;
  },

  // ---- DLFJNFBPBOM: headgear class from slots 21/22: 0 none, 1 light,
  // 2 heavy, 3 full-face (later slot wins).
  headgearClass: function (co) {
    if (!co) return 0;
    var result = 0;
    for (var i = 21; i <= 22; i++) {
      var t = co.texture[i];
      if ((t >= 3 && t <= 13) || t === 32) result = 1;
      if (t === 1 || t === 2 || t === 19 || t === 21 || t === 34) result = 2;
      if ((t >= 3 && t <= 6) || t === 13 || t === 32) result = 3;
    }
    return result;
  },

  // ---- CEOMGCPKGHD: does the face texture show the face? 0 when texture[17]
  // is 0, 6..10, -2, -4 or -5 (mask/paint hides it).
  faceVisible: function (co) {
    if (!co) return false;
    var t = co.texture[17];
    if ((t >= 6 && t <= 10) || t === 0) return false;
    if (t === -2 || t === -4 || t === -5) return false;
    return true;
  },

  // ---- BCAOLLOJHPB: are the feet covered? (negative foot texture, or a
  // lower-body flesh that covers feet — unless leg extras -7..-5 uncover).
  feetCovered: function (co) {
    if (!co) return false;
    if (co.texture[14] < 0) return true;
    if (co.texture[14] === 0) {
      if ((co.flesh[1] >= 1 && co.flesh[1] <= 9) || co.flesh[1] >= 14) {
        if (co.texture[26] >= -7 && co.texture[26] <= -5) return false;
        return true;
      }
    }
    return false;
  },

  // ---- MOMHMPBNLPL: skirt check — hip shape 1/2 with a foot texture that
  // isn't bare (-1/0) or 5..9.
  hasSkirt: function (co) {
    if (!co) return false;
    if ((co.shape[1] === 1 || co.shape[1] === 2) &&
        co.texture[14] !== -1 && co.texture[14] !== 0) {
      if (co.texture[14] >= 5 && co.texture[14] <= 9) return false;
      return true;
    }
    return false;
  },

  // ---- COMEDPJDBKM: validity check. Positive slot: always valid (texture
  // read is a no-op in the decompile). Negative slot: the shape is invalid
  // only for footwear shape 41.
  slotValid: function (co, slot) {
    if (!co) return false;
    if (slot > 0) return true;
    var s = Math.abs(slot);
    if ((s === 28 || s === 31) && co.shape[s] === 41) return false;
    return true;
  },

  // ---- FDNLLCIIDME: migrate legacy texture ids (2: 20->55; 23/24: 63->71,
  // 70->74, 66..69 +1).
  migrateTextures: function (co) {
    if (!co) return { ok: false, reason: 'bad-args' };
    if (co.texture[2] === 20) co.texture[2] = 55;
    for (var i = 23; i <= 24; i++) {
      if (co.texture[i] === 63) co.texture[i] = 71;
      if (co.texture[i] === 70) co.texture[i] = 74;
      if (co.texture[i] >= 66 && co.texture[i] <= 69) co.texture[i]++;
    }
    return { ok: true };
  },

  // ---- IEOJNHBBICI: reset tints to white on empty slots (21..33; footwear
  // 28/31 keyed on shape instead of texture).
  resetEmptyTints: function (co) {
    if (!co) return { ok: false, reason: 'bad-args' };
    for (var i = 21; i <= NO_SLOTS; i++) {
      if (i === 28 || i === 31) {
        if (co.shape[i] === 0) { co.r[i] = 1; co.g[i] = 1; co.b[i] = 1; }
      } else if (co.texture[i] === 0) {
        co.r[i] = 1; co.g[i] = 1; co.b[i] = 1;
      }
    }
    return { ok: true };
  },

  // ---- PNOMFBOCAFF: normalise a costume to its wearer. charInfo: {age, gender}.
  // Under-16s and women lose beards (shape[17] 1/2) and face extras
  // (texture[19] 1/2/8/17, texture[20] always 0). Women get female torso
  // flesh/texture remaps; men get the male remaps (incl. hip shape 3->4).
  normalize: function (co, charInfo) {
    try {
      if (!API.enabled) return { ok: false, reason: 'disabled' };
      if (!co || !charInfo) return { ok: false, reason: 'bad-args' };
      var age = charInfo.age || 18;
      var female = (charInfo.gender || 0) > 0;
      if (age < 16 || female) {
        if (co.shape[17] === 1 || co.shape[17] === 2) co.shape[17] = 0;
        if (co.texture[19] === 1 || co.texture[19] === 2 || co.texture[19] === 8 || co.texture[19] === 17) co.texture[19] = 0;
        co.texture[20] = 0;
      }
      if (co.shape[3] === 14 && (co.texture[20] < 1 || co.texture[20] > 3)) co.shape[3] = 4;
      if (female) {
        if (API.fleshLevel(co, 2) >= 2) co.flesh[2] = -1;
        if ((co.flesh[2] >= 7 && co.flesh[2] <= 14) || co.flesh[2] === 16) co.flesh[2] = -5;
        if (co.flesh[2] === 17) co.flesh[2] = -12;
        if (co.flesh[2] === 18) co.flesh[2] = -13;
        if (co.texture[2] >= 1 && co.texture[2] <= 3) co.texture[2] += 6;
        if (co.texture[2] >= 4 && co.texture[2] <= 6) co.texture[2] += 3;
      } else {
        if (co.flesh[2] === -8 || co.flesh[2] === -9) co.flesh[2] = 15;
        if (co.flesh[2] === -12) co.flesh[2] = 17;
        if (co.flesh[2] === -13) co.flesh[2] = 18;
        if (co.flesh[2] < 0 && co.flesh[2] !== -7) co.flesh[2] = 7;
        if (co.texture[2] >= 7 && co.texture[2] <= 9) co.texture[2] -= 3;
        if (co.shape[1] === 3) co.shape[1] = 4;
      }
      return { ok: true };
    } catch (e) { return { ok: false, reason: 'normalize-failed', error: String(e && e.message || e) }; }
  },

  // ---- EOEMJCJAJNP: strip a costume region back to basics. region 0 = all;
  // 3 = headgear+footwear+neck, 2 = torso, 8/11 = arms, 10/13 = hands,
  // 1 = hips/legs/feet. Gender-aware flesh defaults (women 1/-1, men 2).
  stripRegion: function (co, region, charInfo) {
    try {
      if (!API.enabled) return { ok: false, reason: 'disabled' };
      if (!co) return { ok: false, reason: 'bad-args' };
      var female = charInfo && (charInfo.gender || 0) > 0;
      var r = region || 0;
      if (r === 3 || r === 0) {
        co.texture[21] = 0; co.texture[22] = 0;
        co.shape[28] = 0; co.shape[31] = 0;
        co.texture[16] = 0;
      }
      if (r === 2 || r === 0) {
        co.shape[2] = 0;
        var old = co.flesh[2];
        if ((co.flesh[2] >= 7 && co.flesh[2] <= 18) || co.flesh[2] <= 0) {
          if (female) co.flesh[2] = -1;
          else {
            co.flesh[2] = 2;
            if (old === 9 || old === 12) co.flesh[2] = 6;
            if (old === 8 || old === 11 || old === 13) co.flesh[2] = 5;
            if (old === 10 || old === 17 || old === 18) co.flesh[2] = 3;
            if (old === 16) co.flesh[2] = 4;
          }
        }
        co.texture[23] = 0; co.texture[24] = 0;
      }
      if (r === 8 || r === 0) {
        if (co.flesh[8] === 0 || (co.flesh[8] >= 5 && co.flesh[8] <= 10)) co.flesh[8] = female ? 1 : 2;
        co.shape[9] = 0;
        co.texture[29] = 0; co.texture[30] = 0;
      }
      if (r === 11 || r === 0) {
        if (co.flesh[11] === 0 || (co.flesh[11] >= 5 && co.flesh[11] <= 10)) co.flesh[11] = female ? 1 : 2;
        co.shape[12] = 0;
        co.texture[32] = 0; co.texture[33] = 0;
      }
      if (r === 10 || r === 0) { co.texture[10] = 0; co.shape[10] = 0; }
      if (r === 13 || r === 0) { co.texture[13] = 0; co.shape[13] = 0; }
      if (r === 1 || r === 0) {
        co.shape[1] = 0;
        if (co.flesh[1] !== 16 && co.flesh[1] !== 17) co.flesh[1] = 5;
        co.texture[14] = 0; co.shape[14] = 1;
        co.texture[15] = 0; co.shape[15] = 1;
        co.texture[25] = 0; co.texture[26] = 0; co.texture[27] = 0;
      }
      return { ok: true };
    } catch (e) { return { ok: false, reason: 'strip-failed', error: String(e && e.message || e) }; }
  },

  // ---- setTexture / setShape / setFlesh / setColor: bounded edits with the
  // editor's own side effects (mirrors + the hand/glove shape rules from
  // FPLMFAFCKBL/BBHNMPNMEPJ). Values clamp to the slot maxima; negative
  // texture ids are allowed (special variants) down to -31.
  setTexture: function (co, slot, value) {
    try {
      if (!API.enabled) return { ok: false, reason: 'disabled' };
      if (!co || slot < 1 || slot > NO_SLOTS || !isFinite(value)) return { ok: false, reason: 'bad-args' };
      var max = SLOT_MAX[slot].texture;
      var v = Math.round(value);
      if (v > max) v = max;
      if (v < -31) v = -31;
      co.texture[slot] = v;
      if (slot === 8 || slot === 29 || slot === 30) API.mirrorSides(co);
      if (slot === 10 || slot === 13) {
        if (co.texture[slot] < 0 && co.shape[slot] >= 0) co.shape[slot] = -1;
        if (co.texture[slot] >= 0 && co.shape[slot] < 0) co.shape[slot] = 0;
        if (slot === 10) API.copySlot(co, co, 10, 13);
      }
      return { ok: true, slot: slot, texture: v };
    } catch (e) { return { ok: false, reason: 'set-texture-failed', error: String(e && e.message || e) }; }
  },
  setShape: function (co, slot, value) {
    try {
      if (!API.enabled) return { ok: false, reason: 'disabled' };
      if (!co || slot < 1 || slot > NO_SLOTS || !isFinite(value)) return { ok: false, reason: 'bad-args' };
      var max = SLOT_MAX[slot].shape;
      var v = Math.round(value);
      if (v > max) v = max;
      if (v < -4) v = -4; // face shapes go to -4 (FOEINCEMPDF)
      co.shape[slot] = v;
      if (slot === 9) co.shape[12] = v;
      return { ok: true, slot: slot, shape: v };
    } catch (e) { return { ok: false, reason: 'set-shape-failed', error: String(e && e.message || e) }; }
  },
  setFlesh: function (co, slot, value) {
    try {
      if (!API.enabled) return { ok: false, reason: 'disabled' };
      if (!co || slot < 1 || slot > NO_SLOTS || !isFinite(value)) return { ok: false, reason: 'bad-args' };
      var max = SLOT_MAX[slot].flesh;
      var v = Math.round(value);
      if (v > max) v = max;
      if (v < -13) v = -13; // female torso flesh goes to -13 (PNOMFBOCAFF)
      co.flesh[slot] = v;
      if (slot === 1) {
        co.flesh[4] = v; co.flesh[5] = v; co.flesh[6] = v; co.flesh[7] = v;
        co.flesh[14] = v; co.flesh[15] = v;
      }
      if (slot === 8) API.mirrorSides(co);
      if (slot === 10) API.copySlot(co, co, 10, 13);
      if (slot === 11) co.flesh[12] = v;
      return { ok: true, slot: slot, flesh: v };
    } catch (e) { return { ok: false, reason: 'set-flesh-failed', error: String(e && e.message || e) }; }
  },
  setColor: function (co, slot, r, g, b) {
    try {
      if (!API.enabled) return { ok: false, reason: 'disabled' };
      if (!co || slot < 1 || slot > NO_SLOTS) return { ok: false, reason: 'bad-args' };
      co.r[slot] = Math.max(0, Math.min(1, +r));
      co.g[slot] = Math.max(0, Math.min(1, +g));
      co.b[slot] = Math.max(0, Math.min(1, +b));
      if (slot === 8 || slot === 29 || slot === 30) API.mirrorSides(co);
      if (slot === 10) API.copySlot(co, co, 10, 13);
      return { ok: true, slot: slot, color: [co.r[slot], co.g[slot], co.b[slot]] };
    } catch (e) { return { ok: false, reason: 'set-color-failed', error: String(e && e.message || e) }; }
  },

  // Serialize / restore (SaveData writes these arrays flat).
  toJSON: function (co) {
    if (!co) return null;
    return { id: co.id, charID: co.charID, texture: co.texture.slice(1),
      shape: co.shape.slice(1), flesh: co.flesh.slice(1),
      r: co.r.slice(1), g: co.g.slice(1), b: co.b.slice(1) };
  },
  fromJSON: function (data) {
    if (!data) return null;
    var co = createCostume(data.charID, data.id);
    function put(key, arr) {
      if (!arr) return;
      for (var i = 0; i < arr.length && i + 1 <= NO_SLOTS; i++) co[key][i + 1] = arr[i];
    }
    put('texture', data.texture); put('shape', data.shape); put('flesh', data.flesh);
    put('r', data.r); put('g', data.g); put('b', data.b);
    return co;
  },

  status: function () {
    return { ok: true, enabled: API.enabled, version: API.version, slots: NO_SLOTS };
  }
};

root.WE_COSTUME = API;
if (typeof module !== 'undefined' && module.exports) module.exports = API;
})(typeof window !== 'undefined' ? window : (typeof globalThis !== 'undefined' ? globalThis : this));
