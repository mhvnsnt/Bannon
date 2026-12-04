// BANNON · Wrestling Empire port — Editor
// Port of Scene_Editor.cs (the character editor) + the editor-facing rules it
// enforces (Wrestling Empire decompile, ilspycmd 8.2; source:
// mhvnsnt/game-reverse-engineering teardown/wrestling-empire/decompiled/
// Assembly-CSharp/, commit a27f6f1e30).
//
// Scene_Editor is mostly Unity immediate-mode GUI + drag handling; what ports
// is the RULES layer: field ranges, the stat-sum cap, the cost model, the
// apply-changes side effects, and the partner picker. The GUI itself is not
// portable and is not attempted.
//
// Brick pattern: append-only module, kill switch (WE_EDITOR.enabled),
// never-throws {ok, reason} contract on mutating ops. Pure logic.
(function (root) {
'use strict';
if (root.WE_EDITOR) return; // idempotent — never double-install

// Roles. Scene_Editor's string set is Wrestler / Manager / Referee / Booker /
// Civilian; the code uses role 1 (wrestler — the only match-eligible role),
// 2 and 3 (non-wrestlers; role 3 is barred from matches outright). Booker is
// a fed position (Roster.booker), not a role value. Mapping 1/2/3 is the
// natural reading of the string set + the role checks; flagged as inferred.
var ROLES = { 1: 'Wrestler', 2: 'Manager', 3: 'Referee' };

// Editor field definitions (Scene_Editor Update):
//   stats: 50..99, step 1; in career mode stats are TRAINED (not edited) and
//          stat 1 (Popularity) + stat 6 (Attitude) are locked.
//   height: 0.8..1.2, step 0.01
//   bodyMass: -100..100, step 5; muscleMass: 0..100, step 5;
//   armMass: -100..100, step 5 — and armMass AUTO-TRACKS bodyMass+muscleMass
//          whenever either of those changes (lines 722/730).
//   stat-sum cap: in create mode (BCKLOCJPIMD == 3), stats 2+3+4+5 may not
//          exceed 280 — a raise that would breach it is trimmed back.
var FIELDS = {
  stat: { min: 50, max: 99, step: 1, lockedInCareer: [1, 6] },
  height: { min: 0.8, max: 1.2, step: 0.01 },
  bodyMass: { min: -100, max: 100, step: 5 },
  muscleMass: { min: 0, max: 100, step: 5 },
  armMass: { min: -100, max: 100, step: 5 },
  statSumCap: 280,
  statSumStats: [2, 3, 4, 5]
};

// Head render scale (Scene_Editor:706/1344): 0.935*headSize on X/Y, headSize on Z.
var HEAD_SCALE_XY = 0.935;

// Cost model (Scene_Editor:1603-1606): cost = cloneCost + editCost, charged
// only in career modes (CBMHGKFFHJE > 0) and only outside create mode
// (BCKLOCJPIMD != 3). Paid from the fed bank in booker mode, else Progress.bank.

function clamp(v, lo, hi) { return v < lo ? lo : (v > hi ? hi : v); }

var API = {
  enabled: true, // KILL SWITCH
  version: '1.0.0-we-port',
  ROLES: ROLES,
  FIELDS: FIELDS,
  HEAD_SCALE_XY: HEAD_SCALE_XY,

  // ---- stat range + the create-mode sum cap.
  statSum: function (c) {
    if (!c) return 0;
    return c.stat[2] + c.stat[3] + c.stat[4] + c.stat[5];
  },

  // Set a stat with the editor rules. opts: {createMode, careerMode}.
  // In career mode the edit is refused (stats train instead — see
  // WE_CHARACTER.train) except that the port reports the lock honestly.
  // In create mode the 280 sum cap trims the raise. Returns the applied value.
  setStat: function (c, statIndex, value, opts) {
    try {
      if (!API.enabled) return { ok: false, reason: 'disabled' };
      if (!c || statIndex < 1 || statIndex > 6 || !isFinite(value)) return { ok: false, reason: 'bad-args' };
      opts = opts || {};
      if (opts.careerMode) {
        return { ok: false, reason: 'locked-in-career',
                 detail: 'stats train in career mode; use WE_CHARACTER.train' };
      }
      var old = c.stat[statIndex];
      var v = clamp(Math.round(value), FIELDS.stat.min, FIELDS.stat.max);
      c.stat[statIndex] = v;
      var trimmed = 0;
      if (opts.createMode) {
        while (c.stat[statIndex] > old && c.stat[statIndex] > c.oldStat[statIndex] &&
               API.statSum(c) > FIELDS.statSumCap) {
          c.stat[statIndex] -= 1;
          trimmed++;
        }
      }
      return { ok: true, stat: statIndex, before: old, after: c.stat[statIndex], trimmed: trimmed };
    } catch (e) { return { ok: false, reason: 'set-stat-failed', error: String(e && e.message || e) }; }
  },

  // ---- height / body edits with the editor ranges. Body edits auto-track
  // armMass = bodyMass + muscleMass (clamped to its own range).
  setHeight: function (c, value) {
    try {
      if (!API.enabled) return { ok: false, reason: 'disabled' };
      if (!c || !isFinite(value)) return { ok: false, reason: 'bad-args' };
      var old = c.height;
      c.height = clamp(+value, FIELDS.height.min, FIELDS.height.max);
      return { ok: true, before: old, after: c.height };
    } catch (e) { return { ok: false, reason: 'set-height-failed', error: String(e && e.message || e) }; }
  },
  setBodyMass: function (c, value) {
    try {
      if (!API.enabled) return { ok: false, reason: 'disabled' };
      if (!c || !isFinite(value)) return { ok: false, reason: 'bad-args' };
      var old = c.bodyMass;
      c.bodyMass = clamp(Math.round(value / 5) * 5, FIELDS.bodyMass.min, FIELDS.bodyMass.max);
      c.armMass = clamp(c.bodyMass + c.muscleMass, FIELDS.armMass.min, FIELDS.armMass.max);
      return { ok: true, before: old, after: c.bodyMass, armMass: c.armMass };
    } catch (e) { return { ok: false, reason: 'set-bodymass-failed', error: String(e && e.message || e) }; }
  },
  setMuscleMass: function (c, value) {
    try {
      if (!API.enabled) return { ok: false, reason: 'disabled' };
      if (!c || !isFinite(value)) return { ok: false, reason: 'bad-args' };
      var old = c.muscleMass;
      c.muscleMass = clamp(Math.round(value / 5) * 5, FIELDS.muscleMass.min, FIELDS.muscleMass.max);
      c.armMass = clamp(c.bodyMass + c.muscleMass, FIELDS.armMass.min, FIELDS.armMass.max);
      return { ok: true, before: old, after: c.muscleMass, armMass: c.armMass };
    } catch (e) { return { ok: false, reason: 'set-musclemass-failed', error: String(e && e.message || e) }; }
  },
  setArmMass: function (c, value) {
    try {
      if (!API.enabled) return { ok: false, reason: 'disabled' };
      if (!c || !isFinite(value)) return { ok: false, reason: 'bad-args' };
      var old = c.armMass;
      c.armMass = clamp(Math.round(value / 5) * 5, FIELDS.armMass.min, FIELDS.armMass.max);
      return { ok: true, before: old, after: c.armMass };
    } catch (e) { return { ok: false, reason: 'set-armmass-failed', error: String(e && e.message || e) }; }
  },

  // ---- head render scale for a headSize factor.
  headScale: function (headSize) {
    return { x: HEAD_SCALE_XY * headSize, y: HEAD_SCALE_XY * headSize, z: headSize };
  },

  // ---- cost: cloneCost + editCost (WE_CHARACTER.editCost). Chargeable only
  // in career modes and outside create mode.
  editCostTotal: function (c, template, cloneCost, propPrice, opts) {
    opts = opts || {};
    var WE_CHAR = root.WE_CHARACTER;
    var edit = WE_CHAR ? WE_CHAR.editCost(c, template, propPrice) : 0;
    var total = (cloneCost || 0) + edit;
    var chargeable = opts.careerMode > 0 && !opts.createMode;
    return { ok: true, cloneCost: cloneCost || 0, editCost: edit,
             total: total, chargeable: chargeable, charged: chargeable ? total : 0 };
  },

  // ---- ApplyChanges (data half): apply a pending edit session.
  // session: {newFed, role, cost, paidFrom: 'fed'|'bank'}.
  //   * newFed>0 while unsigned revives the char (scars cleared, dead=0);
  //     any fed change trades them (caller performs the trade via
  //     WE_ROSTER.trade — the port reports the move, it does not own rosters).
  //   * role -1 -> fed booker + role 2; role -2..-4 -> title |role|-1 holder
  //     + role 1; role -5 -> tag champs (with relationship[2]) + role 1.
  //   * cost>0 is charged (reported; the caller owns the bank).
  // Returns the list of effects for the caller to apply to rosters/banks.
  applyChanges: function (c, session) {
    try {
      if (!API.enabled) return { ok: false, reason: 'disabled' };
      if (!c || !session) return { ok: false, reason: 'bad-args' };
      var effects = [];
      if (session.newFed > 0 && c.fed === 0) {
        c.scar = new Array(17).fill(0);
        c.dead = 0;
        effects.push({ type: 'revive' });
      }
      if (session.newFed && session.newFed !== c.fed) {
        effects.push({ type: 'trade', from: c.fed, to: session.newFed });
        c.dead = 0;
      }
      if (c.role === -1) {
        effects.push({ type: 'crown', title: 0, holder: c.id });
        c.role = 2;
      }
      if (c.role >= -4 && c.role <= -2) {
        effects.push({ type: 'crown', title: Math.abs(c.role) - 1, holder: c.id });
        c.role = 1;
      }
      if (c.role === -5) {
        effects.push({ type: 'crown', title: 4, holder: c.id, partner: c.relationship[2] });
        c.role = 1;
      }
      if (session.cost > 0) {
        effects.push({ type: 'charge', amount: session.cost,
                       from: session.paidFrom === 'fed' ? 'fed-bank' : 'player-bank' });
      }
      return { ok: true, effects: effects };
    } catch (e) { return { ok: false, reason: 'apply-failed', error: String(e && e.message || e) }; }
  },

  // ---- ApplyChanges (player-char news half): the news items + health hit
  // fired when the PLAYER's own character is edited. template = char 0.
  // Returns news events: {news, a, b, c} mirroring NEGAFEHECNL.PCMJIACMFFN
  // (news id, var, fed, value) + any health/scar effect. The caller owns
  // the news feed; this only computes what fires.
  playerEditNews: function (c, template, opts) {
    if (!c || !template) return { ok: false, reason: 'bad-args' };
    opts = opts || {};
    var news = [];
    var effects = [];
    var WE_COST = root.WE_COSTUME;
    for (var i = 1; i < 3; i++) { // costumes 1..2 (C# loops i < no_costumes)
      var a = c.costume[i], b = template.costume[i];
      if (!a || !b) continue;
      for (var j = 1; j <= 33; j++) {
        if (a.texture[j] !== b.texture[j] || a.shape[j] !== b.shape[j] || a.flesh[j] !== b.flesh[j]) {
          var weight = (j >= 17 && j <= 20) ? 5 : 20;
          news.push({ news: 200, slot: j, fed: opts.fed || 0, value: weight });
          if (opts.careerMode > 0 && j === 3 && i === 1) {
            c.health *= 0.75;
            c.scar[3] = 3;
            effects.push({ type: 'head-change', health: c.health, scarSlot: 3 });
          }
        }
      }
    }
    if (WE_COST) {
      var active = opts.activeCostume || 1;
      var cur = c.costume[active], tpl = template.costume[active];
      if (cur && tpl && WE_COST.revealingCount(cur) > 0 && WE_COST.revealingCount(tpl) === 0) {
        news.push({ news: 155, slot: 0, fed: 0, value: 1 });
        news.push({ news: 156, slot: 0, fed: 0, value: 1 });
        if (opts.ageNow != null && opts.ageNow < 18) news.push({ news: 156, slot: 0, fed: 10, value: 1 });
      }
    }
    if (c.music !== template.music) news.push({ news: 200, slot: 100, fed: 0, value: 1 });
    if (c.moveFront[0] !== template.moveFront[0]) news.push({ news: 200, slot: 101, fed: 0, value: 2 });
    return { ok: true, news: news, effects: effects };
  },

  // ---- GetPartnerData: who stands next to the edited char in the editor.
  // Default: the char themself (costume 2 shown); teammate (relationship[2])
  // wins over partner (relationship[1]); partner shows costume 2, teammate
  // costume 1. An enemy partner is rejected. Returns {partnerId, costume}.
  editorPartner: function (c, partnerId, isEnemy) {
    if (!c) return { partnerId: 0, costume: 2, show: 0 };
    var partner = partnerId || 0;
    var coz = 2;
    if (partner === 0 || isEnemy) {
      partner = c.id;
      coz = 2;
      if (c.relationship[2] > 0) { partner = c.relationship[2]; coz = 1; }
      if (c.relationship[1] > 0) { partner = c.relationship[1]; coz = 2; }
    }
    return { partnerId: partner, costume: coz, show: partner !== c.id ? 1 : 0 };
  },

  status: function () {
    return { ok: true, enabled: API.enabled, version: API.version,
             roles: ROLES, fields: Object.keys(FIELDS) };
  }
};

root.WE_EDITOR = API;
if (typeof module !== 'undefined' && module.exports) module.exports = API;
})(typeof window !== 'undefined' ? window : (typeof globalThis !== 'undefined' ? globalThis : this));
