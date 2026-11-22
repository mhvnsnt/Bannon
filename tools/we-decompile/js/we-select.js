// BANNON · Wrestling Empire port — Select screens (roster editor + char select)
// Port of the portable rules in Scene_Roster_Editor.cs (303 lines) and
// Scene_Select_Char.cs (806 lines) (Wrestling Empire decompile, ilspycmd 8.2;
// source: mhvnsnt/game-reverse-engineering teardown/wrestling-empire/
// decompiled/Assembly-CSharp/, commit a27f6f1e30).
//
// Both scenes are Unity GUI (logo slides, prompt lists, profile renders);
// what ports is the state machine underneath: fed browsing (wraps 0..10),
// the roster editor's field ranges, the character select's pick outcomes
// per context, the clone keyboard shortcuts, and the fed-move number keys.
// Scene ids referenced here are the C# LIPNHOMGGHF scene numbers
// (1 title, 11 select, 14 match setup, 15 hall of fame, 20 career,
// 60 editor, 70 news).
//
// ODONMLDCHHF (the UI slider helper, in LIPNHOMGGHF.cs — NOT in this
// pull) is called as (value, step, holdRate, min, max, wrap); the step /
// min / max / wrap values below are read from the call sites, the
// parameter meanings are INFERRED from the call-site pattern and flagged
// as such in docs/port/WE-PORT.md.
//
// Brick pattern: append-only module, kill switch (WE_SELECT.enabled),
// never-throws {ok, reason} contract on mutating ops. Pure logic.
(function (root) {
'use strict';
if (root.WE_SELECT) return; // idempotent — never double-install

var NO_FEDS = 10;
var NO_TERRITORIES = 46;
var NO_CHARS = 350;

// Scene ids (LIPNHOMGGHF.PMIIOCMHEAE targets).
var SCENE = {
  TITLE: 1, SELECT: 11, MATCH_SETUP: 14, HALL_OF_FAME: 15,
  CAREER: 20, EDITOR: 60, NEWS: 70
};
// Back-context ids (LIPNHOMGGHF.BCKLOCJPIMD) for the select screen.
var CONTEXT = {
  EDIT: 1, MATCH_SLOT: 2, START_CAREER: 3, RELATIONSHIP: 4,
  MEET_STAR: 5, MEET_FED: 6, CLONE: 7, INTRUDER: 12
};
// Info-panel pages (LIPNHOMGGHF.IOMOGCLAPFD): 0 off, 1 name, 2 overall,
// 3-8 stat meters 1-6, 9 contract.
var INFO_PAGE = {
  OFF: 0, NAME: 1, OVERALL: 2, STAT1: 3, STAT2: 4, STAT3: 5,
  STAT4: 6, STAT5: 7, STAT6: 8, CONTRACT: 9
};

function ok(v) { return { ok: true, value: v }; }
function fail(reason) { return { ok: false, reason: reason }; }
function clamp(v, lo, hi) { return v < lo ? lo : (v > hi ? hi : v); }

// ---- Fed browsing (both scenes): left/right wraps 0..10.
function cycleFed(fed, dir) {
  var next = fed + dir;
  if (next < 0) next = NO_FEDS;
  if (next > NO_FEDS) next = 0;
  return next;
}

// ---- BrowseFeds: can the player switch feds on the select screen?
// No when starting a fresh career (context 3, not continuing), or in
// booker mode for match-slot / relationship / intruder contexts.
function canBrowseFeds(context, mode, continuing) {
  if (context === CONTEXT.START_CAREER && !continuing) return 0;
  if (mode === 2 && (context === CONTEXT.MATCH_SLOT ||
      context === CONTEXT.RELATIONSHIP || context === CONTEXT.INTRUDER)) return 0;
  return 1;
}

// ---- Roster editor field ranges (Scene_Roster_Editor Update):
// home 0..46 step 1 (wraps), rating 60..99 step 1, bank step 10,000 with
// the range expanded to include the current value (min 0, max 1,000,000).
// Belt names 1..4 are free text.
var ROSTER_EDITOR_FIELDS = {
  home: { min: 0, max: NO_TERRITORIES, step: 1, wrap: true },
  rating: { min: 60, max: 99, step: 1, wrap: false },
  bank: { min: 0, max: 1000000, step: 10000, wrap: false }
};
function rosterEditorRange(field, currentBank) {
  if (field === 'bank') {
    return {
      min: Math.min(0, currentBank || 0),
      max: Math.max(1000000, currentBank || 0),
      step: 10000, wrap: false
    };
  }
  return ROSTER_EDITOR_FIELDS[field] || null;
}
function stepRosterField(fed, field, dir) {
  if (!fed || !ROSTER_EDITOR_FIELDS[field]) return fail('bad-field');
  var range = rosterEditorRange(field, fed.bank);
  var next = fed[field] + dir * range.step;
  if (range.wrap) {
    if (next < range.min) next = range.max;
    if (next > range.max) next = range.min;
  } else {
    next = clamp(next, range.min, range.max);
  }
  fed[field] = Math.round(next);
  return ok(fed[field]);
}
function setBeltName(fed, title, name) {
  if (!fed || !fed.beltName || title < 1 || title > 4) return fail('bad-title');
  fed.beltName[title] = name;
  return ok(name);
}
// The colour chip shown in the editor: the focused belt's colour when a
// belt field (6-9) is focused, else the fed colour.
function editorColourChip(fed, focusedField) {
  if (!fed) return null;
  if (focusedField >= 6 && focusedField <= 9) {
    var t = focusedField - 5;
    return { r: fed.beltR[t], g: fed.beltG[t], b: fed.beltB[t] };
  }
  return { r: fed.colourR, g: fed.colourG, b: fed.colourB };
}
// Background tint: fed colour lerped 75% toward white.
function editorBackground(fed) {
  if (!fed) return null;
  function lerp(a, b, t) { return a + (b - a) * t; }
  return {
    r: lerp(fed.colourR, 1, 0.75),
    g: lerp(fed.colourG, 1, 0.75),
    b: lerp(fed.colourB, 1, 0.75)
  };
}

// ---- Info panel (Scene_Select_Char): cycles 0..9, wraps past 9 to 0;
// tapping the shown panel closes it.
function cycleInfoPage(page) {
  var next = page + 1;
  if (next > 9) next = 0;
  return next;
}
function toggleInfoPage(page, tapped) {
  return page === tapped ? 0 : tapped;
}

// ---- Fed-move number keys: Minus = free agent (fed 0), 1-9 = feds 1-9,
// 0 = Hollywood (fed 10). Returns the target fed, or -1 for other keys.
function fedMoveKey(key) {
  if (key === '-') return 0;
  if (key >= '1' && key <= '9') return parseInt(key, 10);
  if (key === '0') return 10;
  return -1;
}

// ---- Clone shortcuts (Shift+key, Scene_Select_Char Update):
// C set clone source, P copy all 3 costumes, B copy costumes 2-3,
// R copy costume 3, M copy moves, A copy attacks/taunts, G regenerate.
// copyCostume/copyMoves/copyAttacks/regenerate are caller-supplied ops
// (WE_COSTUME.copyCostume / WE_CHARACTER copy ops); this function only
// decides WHAT the key does and returns a descriptor.
var CLONE_KEYS = {
  C: 'set-source', P: 'costumes-all', B: 'costumes-2-3', R: 'costume-3',
  M: 'moves', A: 'attacks', G: 'regenerate'
};
function cloneKeyAction(key, hasSource) {
  var action = CLONE_KEYS[key];
  if (!action) return null;
  if (action === 'set-source' || action === 'regenerate') return { action: action };
  if (!hasSource) return null;
  return { action: action };
}
// ---- Clone agendas (context 7 pick): 1 full copy, 2/3/4 costume 1/2/3,
// 5 moves + attacks + entrance. In wrestler mode every agenda except 4
// also queues news -812 for the donor tomorrow (news id 812, delay 1).
function cloneAgendaAction(agenda) {
  var map = {
    1: 'full-copy', 2: 'costume-1', 3: 'costume-2', 4: 'costume-3',
    5: 'moves-attacks-entrance'
  };
  var action = map[agenda];
  if (!action) return null;
  return { action: action, queuesNews: agenda !== 4 };
}

// ---- Relationship pick (context 4, exhibition/booker): set slot
// `slot` (FFCEGMEAIBP.JAJNDBDHNGH) of `editChar` to `pickedId`, with the
// C# reconciliation. Returns { scene, cleared } or a cancel descriptor.
// Rules: picking yourself clears the slot (and the mirror); picking the
// current holder cancels (no change); slots 1-3 clear enemy slot 4 both
// ways; slot 4 clears slots 1-3 both ways; slot 2 mirrors immediately;
// slots 3-6 mirror if the other side is empty; slot 0 (JAJNDBDHNGH==0)
// sets the team instead.
function relationshipPick(editChar, otherChar, pickedId, slot) {
  if (!editChar || !otherChar) return fail('no-chars');
  if (slot === 0) {
    editChar.team = pickedId;
    return ok({ scene: SCENE.EDITOR, team: pickedId });
  }
  if (pickedId === editChar.id) {
    var old = editChar.relationship[slot];
    if (old > 0 && otherChar.id === old &&
        otherChar.relationship[slot] === editChar.id) {
      otherChar.relationship[slot] = 0;
    }
    editChar.relationship[slot] = 0;
    return ok({ scene: SCENE.EDITOR, cleared: true });
  }
  if (pickedId === editChar.relationship[slot]) {
    return ok({ scene: SCENE.EDITOR, cancelled: true });
  }
  editChar.relationship[slot] = pickedId;
  if (slot <= 3) {
    if (editChar.relationship[4] === pickedId) editChar.relationship[4] = 0;
    if (otherChar.relationship[4] === editChar.id) otherChar.relationship[4] = 0;
  }
  if (slot === 4) {
    for (var s = 1; s <= 3; s++) {
      if (editChar.relationship[s] === pickedId) editChar.relationship[s] = 0;
      if (otherChar.relationship[s] === editChar.id) otherChar.relationship[s] = 0;
    }
  }
  if (slot === 2) otherChar.relationship[2] = editChar.id;
  if (slot >= 3 && slot <= 6 && otherChar.relationship[slot] === 0) {
    otherChar.relationship[slot] = editChar.id;
  }
  return ok({ scene: SCENE.EDITOR, set: slot });
}
// Backing out of a relationship pick (context 4, PIEMLEPEDFN <= -5):
// clears the slot (and mirror) or the team, then goes to the editor.
function relationshipBackOut(editChar, otherChar, slot) {
  if (!editChar) return fail('no-chars');
  if (slot > 0) {
    var old = editChar.relationship[slot];
    if (old > 0 && otherChar && otherChar.id === old &&
        otherChar.relationship[slot] === editChar.id) {
      otherChar.relationship[slot] = 0;
    }
    editChar.relationship[slot] = 0;
  } else {
    editChar.team = 0;
  }
  return ok({ scene: SCENE.EDITOR });
}

// ---- Pick outcome (EGPFEGLDMJM): what happens when the focused char is
// confirmed, by context. Returns a descriptor; the caller performs the
// scene change / state writes. ctx: { mode, continuing, locked (row
// locked?), inMatch(charId), slotCharId (current occupant of the match
// slot), slot (relationship slot), editId, starId, fed, progressFed,
// cloneAgenda, hallOfFameRank, platformFlag }.
function pickOutcome(pickedId, context, ctx) {
  ctx = ctx || {};
  var mode = ctx.mode || 0;
  if (context <= 1) {
    if (ctx.locked) return { allowed: false, reason: 'locked' };
    return { allowed: true, scene: SCENE.EDITOR, edit: pickedId };
  }
  if (context === CONTEXT.MATCH_SLOT) {
    if (ctx.inMatch && ctx.inMatch(pickedId) > 0 && ctx.slotCharId !== pickedId) {
      return { allowed: false, reason: 'already-in-match' };
    }
    return { allowed: true, scene: SCENE.MATCH_SETUP, assignSlot: pickedId };
  }
  if (context === CONTEXT.START_CAREER) {
    if (ctx.locked) return { allowed: false, reason: 'locked' };
    var out = { allowed: true, startCareer: true, star: pickedId };
    if (mode === 1) out.wrestler = pickedId;
    if (mode === 2) out.booker = pickedId;
    if (ctx.platformFlag > 0) { out.scene = SCENE.EDITOR; out.edit = pickedId; }
    else if (mode === 2) { out.scene = SCENE.NEWS; out.news = 1401; out.newsOwner = true; }
    else out.scene = SCENE.CAREER;
    return out;
  }
  if (context === CONTEXT.RELATIONSHIP) {
    if (mode === 1) {
      if (ctx.locked) return { allowed: false, reason: 'locked' };
      return {
        allowed: true, scene: SCENE.NEWS,
        news: ctx.slot === 1 ? 1601 : 1611, newsTarget: pickedId
      };
    }
    return { allowed: true, scene: SCENE.EDITOR, relationshipPick: true, pickedId: pickedId };
  }
  if (context === CONTEXT.MEET_STAR) {
    if (pickedId === ctx.starId) {
      return { allowed: true, scene: SCENE.EDITOR, edit: pickedId, roamOff: true };
    }
    if (ctx.locked) return { allowed: false, reason: 'locked' };
    return { allowed: true, scene: SCENE.NEWS, news: 1660, newsTarget: pickedId };
  }
  if (context === CONTEXT.MEET_FED) {
    if (ctx.locked) return { allowed: false, reason: 'locked' };
    if (pickedId === ctx.starId || ctx.fed === ctx.progressFed) {
      return { allowed: true, scene: SCENE.EDITOR, edit: pickedId };
    }
    return { allowed: true, scene: SCENE.NEWS, news: 1520, newsTarget: pickedId };
  }
  if (context === CONTEXT.CLONE) {
    if (pickedId === ctx.editId) {
      return { allowed: true, scene: SCENE.EDITOR, cloneAgenda: 0, cancelled: true };
    }
    var agenda = cloneAgendaAction(ctx.cloneAgenda);
    return {
      allowed: true, scene: SCENE.EDITOR,
      clone: agenda ? agenda.action : null,
      queuesNews: agenda ? agenda.queuesNews : false,
      donor: pickedId, target: ctx.editId
    };
  }
  if (context === CONTEXT.INTRUDER) {
    return { allowed: true, toggleIntruder: pickedId };
  }
  return { allowed: false, reason: 'unknown-context' };
}

// ---- Back-out destination (PIEMLEPEDFN <= -5). Context 1 goes to the
// hall of fame when the career has any HOF rank, else the title screen.
function backOutScene(context, hallOfFameRank) {
  if (context === 1) {
    return (hallOfFameRank || 0) > 0 ? SCENE.HALL_OF_FAME : SCENE.TITLE;
  }
  if (context === 3) return SCENE.TITLE;
  if (context === 2) return SCENE.MATCH_SETUP;
  if (context === 4 || context === 7) return SCENE.EDITOR;
  if (context === 5 || context === 6) return SCENE.CAREER;
  if (context === 12) return SCENE.MATCH_SETUP;
  return SCENE.TITLE;
}

var api = {
  enabled: true,
  NO_FEDS: NO_FEDS, NO_TERRITORIES: NO_TERRITORIES, NO_CHARS: NO_CHARS,
  SCENE: SCENE, CONTEXT: CONTEXT, INFO_PAGE: INFO_PAGE,
  ROSTER_EDITOR_FIELDS: ROSTER_EDITOR_FIELDS, CLONE_KEYS: CLONE_KEYS,
  cycleFed: cycleFed, canBrowseFeds: canBrowseFeds,
  rosterEditorRange: rosterEditorRange, stepRosterField: stepRosterField,
  setBeltName: setBeltName, editorColourChip: editorColourChip,
  editorBackground: editorBackground,
  cycleInfoPage: cycleInfoPage, toggleInfoPage: toggleInfoPage,
  fedMoveKey: fedMoveKey, cloneKeyAction: cloneKeyAction,
  cloneAgendaAction: cloneAgendaAction,
  relationshipPick: relationshipPick, relationshipBackOut: relationshipBackOut,
  pickOutcome: pickOutcome, backOutScene: backOutScene
};
root.WE_SELECT = api;
if (typeof module !== 'undefined' && module.exports) module.exports = api;
})(typeof window !== 'undefined' ? window : (typeof global !== 'undefined' ? global : this));
