// harness.cjs — headless verification for BANNON_ROAM_COMBAT (our own brick only).
// Runs the brick in a Node vm sandbox with stubs for the engine modules it layers on.
// Stubs mirror the REAL signatures read from BANNON_v150.src.html (BANNON_GODWITHIN /
// BANNON_GODWITHIN_OPEN_WORLD / BANNON_GODWITHIN_WE_DW v1.0.0 + v1.1.0 /
// BANNON_GODWITHIN_ISLAND / BANNON_LIFE / BANNON_UNIVERSE /
// BANNON_STORY / BANNON_RPG / BANNON_ITEMS / BANNON_RULES / Fighter / applyDamage).
// The brick's state machine is tick-driven (tick() = one 500ms poller step), so every
// scenario is deterministic — setInterval is stubbed to a no-op and tests drive tick().
// Usage: node harness.cjs — exits 0 only if every assertion passes.
const fs = require('fs');
const path = require('path');
const vm = require('vm');

const BRICK = fs.readFileSync(path.join(__dirname, 'BANNON_ROAM_COMBAT.js'), 'utf8');

let pass = 0, fail = 0;
const failures = [];
function ok(cond, label, extra) {
  if (cond) { pass++; console.log('  PASS ' + label); }
  else { fail++; failures.push(label); console.log('  FAIL ' + label + (extra !== undefined ? ' — ' + JSON.stringify(extra) : '')); }
}
function section(name) { console.log('\n' + name); }

function buildContext(weDwMode) {
  // weDwMode: 'none' (no WE_DW brick), 'v100' (PR #186: flag only), 'v110' (PR #199:
  // transform() sets powerMultiplier = base x 1.5, flag kept for display).
  const store = new Map();
  const events = [];
  const announces = [];
  const crowdPops = [];
  const xpGrants = [];
  const gaugeGains = [];
  const ctx = { console };
  ctx.window = ctx;
  ctx.setInterval = () => 999;          // no-op: tests drive tick() directly
  ctx.clearInterval = () => {};
  ctx.setTimeout = (fn) => { try { fn(); } catch (e) {} return 0; };
  ctx.clearTimeout = () => {};
  ctx.localStorage = {
    getItem: (k) => (store.has(k) ? store.get(k) : null),
    setItem: (k, v) => store.set(k, String(v)),
    removeItem: (k) => store.delete(k),
  };
  ctx.addEvent = (msg, type) => events.push({ msg, type });
  ctx.announce = (text, sub) => announces.push({ text, sub });
  ctx.crowdReaction = (i) => crowdPops.push(i);
  ctx.CAREER_ME = 'BANNON';
  ctx.CURRENT_ENV = 'STREET';
  ctx.__godWithinRoam = false;
  ctx.matchActive = false;
  ctx.BANNON_DAEMON_DMG_MULT = 1;

  // ── fake DOM (just enough for the FIGHT button + panel + banner button) ──
  function fakeEl(id) {
    return { id: id || '', style: { display: 'none' }, children: [], innerHTML: '',
      textContent: '', title: '', listeners: {},
      appendChild(c) { this.children.push(c); return c; },
      addEventListener(ev, fn) { this.listeners[ev] = fn; },
      querySelector() { return null; },
      querySelectorAll() { return []; } };
  }
  const gwInteract = fakeEl('gwInteract');
  const gwBanner = fakeEl('gwBanner');
  const domById = { gwInteract, gwBanner };
  ctx.document = {
    getElementById: (id) => domById[id] || null,
    createElement: (tag) => { const el = fakeEl(''); el.tag = tag; return el; },
    body: fakeEl('body'),
  };

  // ── Fighter (real shape: hp/maxHp, x/z, state, opts, opponent() = fighters[0]/[1]) ──
  class Fighter {
    constructor(isPlayer, opts) {
      opts = opts || {};
      this.isPlayer = !!isPlayer; this.opts = opts; this.name = opts.name || 'Fighter';
      this.x = 0; this.z = 0; this.vx = 0; this.vz = 0;
      this.hp = 100; this.maxHp = 100; this.state = 'idle';
      this._lifeNpc = !!opts.lifeNpc;
    }
    opponent() { return (this === ctx.fighters[0]) ? ctx.fighters[1] : ctx.fighters[0]; }
    isDown() { return this.hp <= 0 || this.state === 'down'; }
  }
  ctx.Fighter = Fighter;
  const player = new Fighter(true, { name: 'BANNON' });
  player.x = 0; player.z = 0;
  ctx.fighters = [player];

  // ── applyDamage stub (real signature; the brick wraps window.applyDamage).
  // Mirrors the real engine (BANNON_v150.src.html ~11229): the hit path multiplies by
  // the attacker's powerMultiplier — this is what WE_DW v1.1.0's daemon patch rides on.
  ctx.applyDamage = function (opp, dmg, attacker, move, forceDown) {
    if (!opp) return;
    if (attacker && attacker.powerMultiplier) dmg *= attacker.powerMultiplier;
    opp.hp = Math.max(0, Math.min(opp.maxHp, opp.hp - dmg));
    if (opp.hp <= 0) opp.state = 'down';
  };

  // ── GODWITHIN spine stub (real API: start/stop/talk/challenge/nearestNPC/isActive) ──
  ctx.BANNON_GODWITHIN = {
    _active: false,
    start() { ctx.__godWithinRoam = true; this._active = true; return true; },
    stop() { ctx.__godWithinRoam = false; this._active = false; },
    talk() {},
    challenge() {},
    nearestNPC() {
      const me = ctx.fighters.find((f) => f.isPlayer) || ctx.fighters[0];
      let best = null, bd = 2.4;
      for (const f of ctx.fighters) {
        if (f === me || !f || f.hp <= 0) continue;
        const d = Math.hypot(f.x - me.x, f.z - me.z);
        if (d < bd) { bd = d; best = f; }
      }
      return best;
    },
    isActive() { return this._active; },
  };

  // ── OPEN_WORLD stub (real initiateBrawl: matchActive + hostile + idle) ──
  ctx.BANNON_GODWITHIN_OPEN_WORLD = {
    initiateBrawl(targetFighter) {
      if (!targetFighter) return;
      ctx.addEvent('A brawl breaks out in the ' + (ctx.CURRENT_ENV || 'area') + '!', 'godwithin');
      ctx.matchActive = true;
      if (targetFighter.opts) targetFighter.opts.hostile = true;
      targetFighter.state = 'idle';
    },
    startQuestTalk() {},
  };

  // ── WE_DW stub (optional module — the brick must work with and without it).
  // v100 (PR #186): flag only — transform sets BANNON_DAEMON_DMG_MULT, nothing applies it.
  // v110 (PR #199): transform() sets the player's powerMultiplier = base x 1.5 (the engine
  // hit path applies it), exposes applyDaemonMult/restoreDaemonMult/daemonMult.
  if (weDwMode === 'v100' || weDwMode === 'v110') {
    const wedwStub = {
      _gauge: 0,
      _form: 'human',
      gauge() { return this._gauge; },
      form() { return this._form; },
      gain(n, reason) { this._gauge = Math.min(100, this._gauge + n); gaugeGains.push({ n, reason }); return this._gauge; },
      startBrawl(target) {
        if (!target) return false;
        ctx.BANNON_GODWITHIN_OPEN_WORLD.initiateBrawl(target);
        const p = ctx.fighters.find((f) => f.isPlayer);
        if (p) p._dwTeam = 0;
        target._dwTeam = 1;
        return true;
      },
      canHit(a, b) {
        if (!a || !b) return false;
        const ta = (a._dwTeam != null) ? a._dwTeam : 0;
        const tb = (b._dwTeam != null) ? b._dwTeam : 0;
        return ta !== tb;
      },
    };
    if (weDwMode === 'v100') {
      wedwStub.transform = function () {
        if (this._form === 'daemon') return { ok: false, reason: 'already transformed' };
        this._form = 'daemon'; ctx.BANNON_DAEMON_DMG_MULT = 1.5; return { ok: true };
      };
      wedwStub.revert = function () {
        this._form = 'human'; ctx.BANNON_DAEMON_DMG_MULT = 1; return { ok: true };
      };
    } else {
      wedwStub.daemonMult = function () { return this._form === 'daemon' ? 1.5 : 1; };
      wedwStub.applyDaemonMult = function () {
        const p = ctx.fighters.find((f) => f.isPlayer); if (!p) return false;
        if (p._wedwBasePowerMult == null) p._wedwBasePowerMult = (typeof p.powerMultiplier === 'number') ? p.powerMultiplier : 1;
        p.powerMultiplier = p._wedwBasePowerMult * 1.5; return true;
      };
      wedwStub.restoreDaemonMult = function () {
        const p = ctx.fighters.find((f) => f.isPlayer); if (!p) return false;
        if (p._wedwBasePowerMult != null) { p.powerMultiplier = p._wedwBasePowerMult; p._wedwBasePowerMult = null; }
        return true;
      };
      wedwStub.transform = function () {
        if (this._form === 'daemon') return { ok: false, reason: 'already transformed' };
        this._form = 'daemon'; ctx.BANNON_DAEMON_DMG_MULT = 1.5; this.applyDaemonMult(); return { ok: true };
      };
      wedwStub.revert = function () {
        this._form = 'human'; ctx.BANNON_DAEMON_DMG_MULT = 1; this.restoreDaemonMult(); return { ok: true };
      };
    }
    ctx.BANNON_GODWITHIN_WE_DW = wedwStub;
  }

  // ── ISLAND stub (optional module — held props as weapons, PR #196) ──
  const ISLAND_PROPS = {
    fire_extinguisher: { name: 'Fire Extinguisher', kind: 'weapon', dmg: 18 },
    push_broom: { name: 'Push Broom', kind: 'weapon', dmg: 12 },
    table: { name: 'Table', kind: 'weapon', dmg: 25 },
    chair_stool: { name: 'Chair Stool', kind: 'weapon', dmg: 14 },
    spray_can: { name: 'Spray Can', kind: 'weapon', dmg: 8 },
    apple: { name: 'Apple', kind: 'food' },
    phone: { name: 'Phone', kind: 'interact' },
  };
  let islandHeldProp = null;
  ctx.BANNON_GODWITHIN_ISLAND = {
    heldProp: () => islandHeldProp,
    propDamage: (id) => { const p = ISLAND_PROPS[id]; return p && p.kind === 'weapon' ? p.dmg : null; },
    props: () => Object.keys(ISLAND_PROPS).map((id) => ({ id, name: ISLAND_PROPS[id].name, kind: ISLAND_PROPS[id].kind, dmg: ISLAND_PROPS[id].dmg || null })),
    pickupProp: (id) => { const p = ISLAND_PROPS[id]; if (!p || p.kind !== 'weapon') return { ok: false, reason: 'not a held prop' }; const prev = islandHeldProp; islandHeldProp = id; return { ok: true, held: id, dropped: prev }; },
    dropProp: () => { const prev = islandHeldProp; if (!prev) return { ok: false, reason: 'holding nothing' }; islandHeldProp = null; return { ok: true, dropped: prev }; },
    _setHeld: (id) => { islandHeldProp = id; },
  };

  // ── LIFE stub ──
  let herePlace = { id: 'STREET1', role: 'STREET', name: 'Street' };
  const lifePlaces = [
    { id: 'ARENA1', role: 'ARENA', name: 'Arena' },
    { id: 'GYM1', role: 'GYM', name: 'Gym' },
    { id: 'BACK1', role: 'BACKSTAGE', name: 'Locker Room' },
    { id: 'STREET1', role: 'STREET', name: 'Street' },
  ];
  const lifeCalls = { goTo: [] };
  ctx.BANNON_LIFE = {
    get: () => ({ me: 'BANNON', place: herePlace.id }),
    places: () => lifePlaces.slice(),
    place: (id) => lifePlaces.find((p) => p.id === id) || null,
    here: () => herePlace,
    goTo: (id) => { const p = lifePlaces.find((x) => x.id === id); if (!p) return false;
      herePlace = p; lifeCalls.goTo.push(id); return true; },
    money: () => 500,
    spend: () => true,
    earn: () => 500,
    train: () => true,
    stock: () => [],
    _setHere: (p) => { herePlace = p; },
  };

  // ── UNIVERSE stub ──
  const uniState = {
    fighters: {
      BANNON: { name: 'BANNON', promo: 'BUC', allegiance: 'face', style: 'brawler', momentum: 50, physical: 100, rating: 70 },
      VIPER: { name: 'VIPER', promo: 'AWE', allegiance: 'heel', style: 'brawler', momentum: 60, physical: 100, rating: 75 },
      VIPER_ALLY: { name: 'VIPER_ALLY', promo: 'AWE', allegiance: 'heel', style: 'brawler', momentum: 40, physical: 100, rating: 50 },
      FRIEND: { name: 'FRIEND', promo: 'BUC', allegiance: 'face', style: 'technician', momentum: 50, physical: 100, rating: 70 },
      COWARD: { name: 'COWARD', promo: 'NETFED', allegiance: 'face', style: 'technician', momentum: 20, physical: 100, rating: 30 },
      STAFF: { name: 'STAFF', promo: 'NETFED', allegiance: 'face', style: 'security', role: 'security', momentum: 50, physical: 100, rating: 60 },
      ALLY2: { name: 'ALLY2', promo: 'AWE', allegiance: 'heel', style: 'brawler', momentum: 50, physical: 100, rating: 65 },
      NEUTRAL: { name: 'NEUTRAL', promo: 'NETFED', allegiance: 'face', style: 'technician', momentum: 50, physical: 100, rating: 70 },
      BYSTANDER: { name: 'BYSTANDER', promo: 'NETFED', allegiance: 'heel', style: 'technician', momentum: 50, physical: 100, rating: 70 },
    },
    rivalries: { 'BANNON::VIPER': 12 },
    news: [],
  };
  ctx.BANNON_UNIVERSE = {
    get: () => uniState,
    save: (u) => u || uniState,
    rating: (f) => (f && f.rating != null ? f.rating : 70),
    rivalry: (u, a, b) => { const s = u || uniState; return (s.rivalries || {})[[a, b].sort().join('::')] || 0; },
    topFeuds: (u, n) => [{ pair: ['BANNON', 'VIPER'], heat: 12 }],
  };

  // ── STORY stub (rel map) ──
  const relMap = { 'BANNON::FRIEND': 40, 'BANNON::VIPER': -30, 'BANNON::VIPER_ALLY': -20, 'BANNON::ALLY2': -25, 'VIPER::VIPER_ALLY': 30, 'VIPER::ALLY2': 25 };
  const relKey = (a, b) => [a, b].sort().join('::');
  ctx.BANNON_STORY = {
    rel: (a, b) => relMap[relKey(a, b)] || 0,
    changeRel: (a, b, d) => { relMap[relKey(a, b)] = (relMap[relKey(a, b)] || 0) + d; },
  };

  ctx.BANNON_RPG = { grantXP: (name, n) => xpGrants.push({ name, n }) };

  // ── ITEMS stub (real BANNON_ITEMS catalog + API) ──
  const WEAPONS = [
    { type: 'chair', damage: 15, mass: 10, reach: 1.5, durability: 3 },
    { type: 'table', damage: 25, mass: 20, reach: 2.0, durability: 1 },
    { type: 'bat', damage: 12, mass: 5, reach: 1.2, durability: 5 },
    { type: 'ladder', damage: 20, mass: 25, reach: 2.5, durability: 4 },
    { type: 'monitor', damage: 18, mass: 15, reach: 1.0, durability: 1 },
  ];
  ctx.BANNON_ITEMS = {
    WEAPONS,
    spawnWeapon(type, x, z) {
      const t = WEAPONS.find((w) => w.type === type);
      if (!t) return null;
      return { ...t, x, z, y: 0, id: Math.random(), state: 'idle' };
    },
    pickupWeapon(fighter, weapon) {
      if (!fighter || !weapon || weapon.state !== 'idle') return false;
      const d = Math.hypot(fighter.x - weapon.x, fighter.z - weapon.z);
      if (d < 50) { weapon.state = 'held'; fighter.heldWeapon = weapon; return true; }
      return false;
    },
    swingWeapon() { return false; },
    dropWeapon(fighter) {
      if (!fighter.heldWeapon) return;
      const w = fighter.heldWeapon;
      w.state = 'idle'; w.x = fighter.x; w.z = fighter.z;
      fighter.heldWeapon = null;
    },
  };

  // ── RULES stub ──
  ctx.BANNON_RULES = {
    MATCH_TYPES: { standard: { dq: true, countout: true }, hardcore: { dq: false, countout: false, fallsCountAnywhere: true } },
    triggerRunIn: (name, isAlly) => 'ALLY2',
    checkRopeBreak: () => false,
  };

  // ── startFight stub (for the escalate test): rebuilds fighters from MATCH_SETUP ──
  const startFightCalls = [];
  ctx.startFight = () => {
    const ms = ctx.MATCH_SETUP || {};
    const p1 = new Fighter(true, { name: ms.p1Name || 'BANNON' });
    const p2 = new Fighter(false, { name: ms.p2Name || 'VIPER' });
    ctx.fighters = [p1, p2];
    startFightCalls.push(ms);
  };

  vm.createContext(ctx);
  vm.runInContext(BRICK, ctx);
  const RC = ctx.BANNON_ROAM_COMBAT;

  // physics step: integrate velocities so steering actually moves bodies
  function physStep() {
    for (const f of ctx.fighters) {
      f.x += (f.vx || 0) * 0.5; f.z += (f.vz || 0) * 0.5;
      f.vx = (f.vx || 0) * 0.9; f.vz = (f.vz || 0) * 0.9;
    }
  }
  function tickN(n) { for (let i = 0; i < n; i++) { RC.tick(); physStep(); } }
  function addNpc(name, x, z, opts) {
    const f = new Fighter(false, Object.assign({ name, lifeNpc: true }, opts || {}));
    f.x = x; f.z = z;
    ctx.fighters.push(f);
    return f;
  }
  function resetWorld() {
    // Sections are independent: a brawl left live by the previous section (e.g. one
    // started by a thrown weapon landing) ends as a DRAW before the world resets.
    if (RC.brawl()) RC.finishBrawl('DRAW', null);
    ctx.fighters = [player];
    player.hp = 100; player.maxHp = 100; player.state = 'idle';
    player.x = 0; player.z = 0; player.vx = 0; player.vz = 0;
    player._dwTeam = null; player._challenged = false; player.heldWeapon = null; player._rcWeapon = null;
    player.powerMultiplier = undefined; player._wedwBasePowerMult = null;
    ctx.BANNON_DAEMON_DMG_MULT = 1;
    ctx.CURRENT_ENV = 'STREET';
    ctx.BANNON_LIFE._setHere({ id: 'STREET1', role: 'STREET', name: 'Street' });
    if (ctx.BANNON_GODWITHIN_ISLAND) ctx.BANNON_GODWITHIN_ISLAND._setHeld(null);
  }
  return { ctx, RC, player, events, announces, crowdPops, xpGrants, gaugeGains,
    uniState, lifeCalls, startFightCalls, gwInteract, gwBanner, domById,
    physStep, tickN, addNpc, resetWorld, Fighter };
}

async function main() {
  section('— brick loads (WITH WE_DW v1.0.0 + ISLAND) —');
  const t = buildContext('v100');
  const { RC, ctx } = t;
  ok(RC && RC.VERSION === '1.0.0', 'brick loads, VERSION 1.0.0');
  const st = RC.status();
  ok(st.modules.life && st.modules.universe && st.modules.weDw && st.modules.island && st.modules.items && st.modules.rules,
    'status sees all modules', st.modules);
  ok(st.modules.applyDamageWrapped === true && st.modules.opponentWrapped === true, 'hit-path wraps installed');
  ok(ctx.BANNON_GODWITHIN_OPEN_WORLD.initiateBrawl._rc === true, 'initiateBrawl wrapped (chain-safe flag)');

  section('— kill switch + validation —');
  RC.setEnabled(false);
  ok(RC.startFight(null).ok === false, 'startFight refused while disabled');
  RC.setEnabled(true);
  ok(RC.startFight(null).reason === 'no target', 'startFight needs a target');
  const viper0 = t.addNpc('VIPER', 1.5, 0);
  ok(RC.startFight(viper0).reason === 'not roaming', 'startFight refused outside roam');
  ctx.BANNON_GODWITHIN.start();
  ok(ctx.__godWithinRoam === true, 'GODWITHIN.start enters roam (wrapped start still works)');
  ok(t.gwInteract.children.some((c) => c.id === 'gwFightBtn'), 'FIGHT button appended to the interact box');
  ok(t.gwBanner.children.some((c) => c.id === 'gwRoamCombatBtn'), 'banner button added');
  viper0.hp = 0; viper0.state = 'down';
  ok(RC.startFight(viper0).reason === 'target already down', 'startFight refuses a downed target');
  viper0.hp = 100; viper0.state = 'idle';

  section('— startFight: teams, wake-up, allies —');
  const ally = t.addNpc('VIPER_ALLY', 2.0, 1.0);
  const friend = t.addNpc('FRIEND', 15.0, 0); // 14.25m from the brawl centre — outside the 12m reaction radius
  const r = RC.startFight(viper0, { via: 'fight-button' });
  ok(r.ok === true, 'startFight succeeds in roam', r);
  ok(ctx.matchActive === true, 'matchActive unlocked (OPEN_WORLD original still runs)');
  ok(t.player._dwTeam === 0 && viper0._dwTeam === 1, 'teams set: player 0, target 1');
  ok(viper0._challenged === true && viper0.opts.hostile === true, 'target woken via _challenged + hostile');
  ok(ally._dwTeam === 1 && ally._challenged === true, 'target ally (same promo+allegiance, nearby) joins side B');
  ok(friend._dwTeam == null, 'player ally 14m away does NOT auto-join (outside the 12m reaction radius)');
  const sm = RC.summary();
  ok(sm.sideA.length === 1 && sm.sideB.length === 2, 'sides: 1v2', sm);
  ok(sm.zone === 'STREET', 'brawl zone recorded');
  ok(t.announces.some((a) => /BRAWL BREAKS OUT/.test(a.text)), 'brawl start announced (lower-third path)');
  ok(RC.startFight(viper0).reason === 'already fighting them', 'no double brawl on the same target');

  section('— opponent() override (multi-attacker targeting) —');
  ok(t.player.opponent() === viper0, 'player opponent is the nearest enemy (not fighters[1])');
  ok(ally.opponent() === t.player, 'ally NPC opponent is the player (nearest enemy team)');
  ok(RC.brawl().status === 'active', 'brawl live');

  section('— team guard + daemon multiplier + weapon bonus (applyDamage wrap) —');
  const hpBefore = t.player.hp;
  ctx.applyDamage(t.player, 20, ally, { power: 50 }, false);
  ok(t.player.hp === hpBefore - 20, 'enemy-team hit lands on the player');
  const allyHp = ally.hp;
  ctx.applyDamage(ally, 20, viper0, { power: 50 }, false);
  ok(ally.hp === allyHp, 'same-team hit BLOCKED by the team guard');
  ctx.BANNON_DAEMON_DMG_MULT = 1.5;
  const vHp = viper0.hp;
  ctx.applyDamage(viper0, 10, t.player, { power: 50 }, false);
  ok(viper0.hp === vHp - 15, 'daemon multiplier (v1.0.0 fallback): player strike x1.5 via the flag', { before: vHp, after: viper0.hp });
  const pHp2 = t.player.hp;
  ctx.applyDamage(t.player, 10, viper0, { power: 50 }, false);
  ok(t.player.hp === pHp2 - 10, 'daemon multiplier does NOT apply to NPC attackers');
  ctx.BANNON_DAEMON_DMG_MULT = 1;
  t.player.heldWeapon = { label: 'Chair', type: 'chair', damage: 15, durability: 2 };
  t.player._rcWeapon = t.player.heldWeapon;
  const vHp2 = viper0.hp;
  ctx.applyDamage(viper0, 10, t.player, { power: 50 }, false);
  ok(viper0.hp === vHp2 - 25, 'weapon bonus: strike + chair damage', { before: vHp2, after: viper0.hp });
  ok(t.player.heldWeapon.durability === 1, 'weapon durability ticks down');
  ctx.applyDamage(viper0, 10, t.player, { power: 50 }, false);
  ok(!t.player.heldWeapon && !t.player._rcWeapon, 'weapon breaks at durability 0');
  ok(t.events.some((e) => /shattered/.test(e.msg)), 'break is fed');

  section('— 10-count KO finish + aftermath —');
  viper0.hp = 0; viper0.state = 'down';
  ally.hp = 0; ally.state = 'down';
  t.tickN(19);
  ok(RC.brawl() && RC.brawl().status === 'active', 'still counting at tick 19');
  t.tickN(1);
  ok(RC.brawl() === null, 'brawl finished at the 10-count');
  ok(RC.load().wins === 1, 'win recorded in the save');
  ok(t.uniState.rivalries['BANNON::VIPER'] === 22, 'rivalry heat +10 (12 -> 22)');
  ok(t.uniState.news.some((n) => /fight erupted backstage between BANNON and VIPER/.test(n)), 'gossip line written to universe news');
  ok(t.uniState.fighters.VIPER.momentum === 52, 'loser momentum -8 (60 -> 52)');
  ok(t.uniState.fighters.BANNON.momentum === 58, 'winner momentum +8 (50 -> 58)');
  ok(t.xpGrants.some((g) => g.name === 'BANNON' && g.n === 50), 'winner XP +50');
  ok(viper0._challenged === false && viper0._dwTeam == null, 'fighters back to passive roam after the finish');
  ok(t.player.opponent() === ctx.fighters[1], 'opponent() restored to the original after the brawl');
  ok(t.crowdPops.length > 0, 'crowd popped during the brawl');

  section('— beat the count —');
  t.resetWorld();
  const v2 = t.addNpc('VIPER', 1.5, 0);
  RC.startFight(v2, { via: 'test' });
  v2.hp = 0; v2.state = 'down';
  t.tickN(10);
  ok(RC.brawl().down.VIPER === 10, 'count at 5 after 10 ticks (1 count/sec)');
  v2.hp = 50; v2.state = 'idle';
  t.tickN(1);
  ok(!RC.brawl().down.VIPER, 'count resets when the fighter gets up');
  ok(t.events.some((e) => /beats the count/.test(e.msg)), 'beat-the-count fed');
  v2.hp = 0; v2.state = 'down';
  t.tickN(20);
  ok(RC.brawl() === null && RC.load().wins === 2, 'counted out on the second knockdown');

  section('— flee finish (the roam count-out) —');
  t.resetWorld();
  const v3 = t.addNpc('VIPER', 1.5, 0);
  RC.startFight(v3, { via: 'test' });
  v3.x = 30; v3.z = 0; // past the STREET flee radius (18)
  t.tickN(1);
  ok(RC.brawl() === null, 'brawl ends when the target flees past the zone radius');
  const last = RC.load().brawls[RC.load().brawls.length - 1];
  ok(last.finish === 'FLEE' && last.result === 'WIN', 'finish recorded as FLEE / WIN', last);

  section('— surrender (beaten + broken-hearted) —');
  t.resetWorld();
  const v4 = t.addNpc('VIPER', 1.5, 0);
  const ally2 = t.addNpc('VIPER_ALLY', 2.0, 1.0); // confidence 1 (rating 50), aggression 2
  RC.startFight(v4, { via: 'test' });
  ok(RC.summary().sideB.length === 2, 'ally joined again');
  v4.hp = 0; v4.state = 'down';                    // target down but not counted out yet
  ally2.hp = 20;                                   // 20% hp + confidence 1 -> gives up
  t.tickN(1);
  ok(RC.summary().surrendered.indexOf('VIPER_ALLY') >= 0, 'beaten + broken-hearted ally gives up');
  ok(RC.brawl() !== null, 'brawl continues while the downed target can still beat the count');
  t.tickN(19); // the target is counted out at tick 20
  ok(RC.brawl() === null, 'brawl ends when the last fighter is counted out');
  const last2 = RC.load().brawls[RC.load().brawls.length - 1];
  ok(last2.finish === 'SURRENDER', 'finish recorded as SURRENDER', last2);

  section('— reactions: decideReaction (pure) —');
  const RC2 = RC;
  ok(RC2.decideReaction({ aggression: 0, confidence: 0, morality: 'low', isStaff: false }, { dist: 5 }).action === 'flee', 'coward flees');
  ok(RC2.decideReaction({ aggression: 1, confidence: 1, morality: 'low', isStaff: false }, { dist: 8 }).action === 'watch', 'cautious watches from a distance');
  ok(RC2.decideReaction({ aggression: 1, confidence: 1, morality: 'low', isStaff: false }, { dist: 3 }).action === 'flee', 'cautious flees when the fight comes close');
  ok(RC2.decideReaction({ aggression: 2, confidence: 2, morality: 'low', isStaff: false }, { dist: 5, allyOfB: true }).action === 'join', 'aggressive ally joins');
  ok(RC2.decideReaction({ aggression: 2, confidence: 2, morality: 'low', isStaff: false }, { dist: 5, rivalOfA: true }).action === 'join', 'aggressive rival joins the opposite side');
  const rj = RC2.decideReaction({ aggression: 2, confidence: 2, morality: 'low', isStaff: false }, { dist: 5, rivalOfA: true });
  ok(rj.side === 1, 'rival of side A joins side B');
  ok(RC2.decideReaction({ aggression: 1, confidence: 2, morality: 'high', isStaff: false }, { dist: 5 }).action === 'call', 'high-morality neutral calls for help');
  ok(RC2.decideReaction({ aggression: 0, confidence: 3, morality: 'high', isStaff: true }, { dist: 5 }).action === 'call', 'staff calls (break-up path)');
  ok(RC2.decideReaction({ aggression: 3, confidence: 4, morality: 'low', isStaff: false }, { dist: 5, relToPlayer: 0 }).action === 'join', 'frenzied joins');
  ok(RC2.decideReaction({ aggression: 1, confidence: 2, morality: 'low', isStaff: false }, { dist: 5 }).action === 'watch', 'average neutral watches');
  ok(RC2.decideReaction({ aggression: 2, confidence: 2, morality: 'low', isStaff: false }, { dist: 20 }).action === 'ignore', 'out of range: no reaction');

  section('— deriveAI —');
  const ai1 = RC.deriveAI('VIPER_ALLY', null);
  ok(ai1.aggression === 2, 'brawler style derives aggression 2', ai1);
  const ai1b = RC.deriveAI('VIPER', null);
  ok(ai1b.aggression === 3, 'brawler + rivalry heat 12 derives aggression 3 (heat bump)', ai1b);
  const ai2 = RC.deriveAI('COWARD', null);
  ok(ai2.confidence === 0, 'rating 30 derives confidence 0 (cowardly)', ai2);
  const ai3 = RC.deriveAI('STAFF', null);
  ok(ai3.isStaff === true && ai3.morality === 'high', 'security role derives staff + high morality', ai3);
  t.uniState.fighters.CUSTOM = { name: 'CUSTOM', aggression: 3, confidence: 4, morality: 'low' };
  const ai4 = RC.deriveAI('CUSTOM', null);
  ok(ai4.aggression === 3 && ai4.confidence === 4, 'explicit record fields override derivation', ai4);

  section('— watchers gather + coward flees (live reactions) —');
  t.resetWorld();
  const bystander = t.addNpc('BYSTANDER', 8.0, 0); // heel, no stake: watches (a face would call for help)
  const coward = t.addNpc('COWARD', 5.0, 5.0);
  const v5 = t.addNpc('VIPER', 1.5, 0);
  RC.startFight(v5, { via: 'test' });
  ok(RC.summary().watchers.indexOf('BYSTANDER') >= 0, 'neutral NPC watches the fight');
  ok(coward._rcReaction === 'flee', 'coward flees at the first punch');
  const d0 = Math.hypot(bystander.x - 0.75, bystander.z - 0);
  t.tickN(6);
  const d1 = Math.hypot(bystander.x - 0.75, bystander.z - 0);
  ok(d1 < d0, 'watcher drifts toward ringside', { before: Math.round(d0 * 10) / 10, after: Math.round(d1 * 10) / 10 });
  const c0 = Math.hypot(coward.x - 0.75, coward.z - 0);
  ok(c0 > Math.hypot(5 - 0.75, 5), 'fleeing NPC runs away from the brawl centre');
  v5.hp = 0; v5.state = 'down';
  t.tickN(20);

  section('— call for help: staff breaks it up —');
  t.resetWorld();
  const staff = t.addNpc('STAFF', 6.0, 0);
  const v6 = t.addNpc('VIPER', 1.5, 0);
  RC.startFight(v6, { via: 'test' });
  ok(RC.summary().callers.indexOf('STAFF') >= 0, 'staff NPC calls for help');
  t.tickN(15);
  ok(RC.brawl() && RC.brawl().status === 'active', 'still fighting at tick 15');
  t.tickN(1);
  ok(RC.brawl() === null, 'security breaks up the brawl at tick 16');
  const last3 = RC.load().brawls[RC.load().brawls.length - 1];
  ok(last3.finish === 'BROKEN_UP' && last3.result === 'DRAW', 'finish recorded as BROKEN_UP / DRAW', last3);
  ok(staff._rcReaction === 'call', 'staff reaction recorded');

  section('— call for help: good samaritan fetches a run-in —');
  t.resetWorld();
  const face = t.addNpc('NEUTRAL', 6.0, 0); // face, aggression 1 (technician), no ally stake
  const runner = t.addNpc('ALLY2', 15.0, 0); // in the world but OUTSIDE the 12m reaction radius
  const v7 = t.addNpc('VIPER', 1.5, 0);
  RC.startFight(v7, { via: 'test' });
  ok(RC.summary().callers.indexOf('NEUTRAL') >= 0, 'face with no stake calls for help');
  ok(RC.summary().sideB.indexOf('ALLY2') < 0, 'run-in target out of range at brawl start (no auto-join)');
  t.tickN(16);
  ok(RC.brawl() && RC.summary().sideB.indexOf('ALLY2') >= 0, 'run-in joins side B after 8s', RC.summary() && RC.summary().sideB);
  v7.hp = 0; v7.state = 'down';
  runner.hp = 0; runner.state = 'down';
  t.tickN(20);

  section('— weapons: spawn, pickup, drop, throw —');
  t.resetWorld();
  const ws = RC.weaponsHere();
  ok(ws.length === 3, 'STREET spawns 3 world weapons', ws.map((w) => w.label));
  ok(ws.some((w) => w.label === 'Brick') && ws.some((w) => w.label === 'Beer Bottle'), 'WE v1.8.0 names kept as labels');
  const brick = ws.find((w) => w.label === 'Brick');
  ok(brick.type === 'monitor' && brick.durability === 1, 'Brick maps to monitor physics, one-shot durability');
  const near = RC.weaponsNear(t.player, 6);
  ok(near.length >= 1, 'weaponsNear finds weapons in range');
  const far = RC.pickupWeapon(t.player, ws.find((w) => w.label === 'Hockey Stick'));
  ok(far.ok === false && far.reason === 'too far', 'pickup refused when too far', far);
  t.player.x = 3.0; t.player.z = 3.0; // stand on the Brick
  const pk = RC.pickupWeapon(t.player, brick);
  ok(pk.ok === true && t.player.heldWeapon === brick, 'pickup works in range', pk);
  ok(RC.weaponsHere().indexOf(brick) < 0, 'picked-up weapon leaves the world list');
  const pk2 = RC.pickupWeapon(t.player, ws[0]);
  ok(pk2.ok === false && pk2.reason === 'already holding one', 'cannot hold two weapons');
  ok(RC.dropWeapon(t.player) === true && !t.player.heldWeapon, 'drop returns the weapon to the world');
  RC.pickupWeapon(t.player, brick);
  const v8 = t.addNpc('VIPER', 5.0, 3.0);
  const th = RC.throwWeapon(t.player, v8);
  ok(th.ok === true && !t.player.heldWeapon, 'throw launches the weapon');
  const v8hp = v8.hp;
  RC.tick(); // the flight resolves on the next tick
  ok(v8.hp < v8hp, 'thrown weapon damages the target on arrival', { before: v8hp, after: v8.hp });
  ok(RC.weaponsHere().some((w) => w.label === 'Brick'), 'thrown weapon lands back in the world');

  section('— Island held props feed the strike path (PR #196) —');
  t.resetWorld();
  const isl = ctx.BANNON_GODWITHIN_ISLAND;
  isl._setHeld('fire_extinguisher');
  const held = RC.islandHeld();
  ok(held && held.id === 'fire_extinguisher' && held.name === 'Fire Extinguisher' && held.damage === 18,
    'islandHeld() reads the Island brick (Fire Extinguisher, 18 dmg)', held);
  const vi = t.addNpc('VIPER', 1.5, 0);
  const viHp = vi.hp;
  ctx.applyDamage(vi, 10, t.player, { power: 50 }, false);
  ok(vi.hp === viHp - 28, 'Island held prop adds its damage to a strike (10 + 18)', { before: viHp, after: vi.hp });
  RC.togglePanel();
  const panelEl = ctx.document.body.children.find((c) => c.id === 'gwRoamCombatPanel');
  ok(panelEl && panelEl.innerHTML.indexOf('Fire Extinguisher (Island)') >= 0, 'panel shows the held Island prop');
  RC.togglePanel();
  isl._setHeld('apple');
  ok(RC.islandHeld() === null, 'non-weapon Island prop (Apple) is not a weapon');
  const viHp2 = vi.hp;
  ctx.applyDamage(vi, 10, t.player, { power: 50 }, false);
  ok(vi.hp === viHp2 - 10, 'non-weapon prop adds no damage');
  t.player.heldWeapon = { label: 'Chair', type: 'chair', damage: 15, durability: 2 };
  t.player._rcWeapon = t.player.heldWeapon;
  isl._setHeld('fire_extinguisher');
  const viHp3 = vi.hp;
  ctx.applyDamage(vi, 10, t.player, { power: 50 }, false);
  ok(vi.hp === viHp3 - 25, 'a held Bannon weapon wins over the Island prop (10 + 15, not + 18)', { before: viHp3, after: vi.hp });
  t.player.heldWeapon = null; t.player._rcWeapon = null;
  const pHpIsl = t.player.hp;
  ctx.applyDamage(t.player, 10, vi, { power: 50 }, false);
  ok(t.player.hp === pHpIsl - 10, 'Island prop is player-only: NPC attackers get no bonus');
  isl._setHeld(null);
  // The island brawl stays live here on purpose: the next section's resetWorld ends
  // it as a DRAW, so the win count below is unaffected.

  section('— first hit starts the fight (MDickie) —');
  t.resetWorld();
  const v9 = t.addNpc('VIPER', 1.5, 0);
  ok(RC.brawl() === null, 'no brawl before the punch');
  ctx.applyDamage(v9, 10, t.player, { power: 50 }, false);
  ok(RC.brawl() !== null && RC.brawl().via === 'punch', 'the punch itself starts the brawl');
  ok(v9.hp === 90, 'the punch damage still landed');
  v9.hp = 0; v9.state = 'down';
  t.tickN(20);

  section('— escalate to a match —');
  t.resetWorld();
  const v10 = t.addNpc('VIPER', 1.5, 0);
  RC.startFight(v10, { via: 'test' });
  t.player.hp = 60; v10.hp = 40;
  const esc = RC.escalateToMatch();
  ok(esc.ok === true, 'escalation succeeds', esc);
  ok(ctx.MATCH_SETUP.type === 'HARDCORE', 'match is HARDCORE (falls count anywhere)');
  ok(ctx.MATCH_SETUP.p1Name === 'BANNON' && ctx.MATCH_SETUP.p2Name === 'VIPER', 'match card is the brawl pair');
  ok(t.lifeCalls.goTo.indexOf('ARENA1') >= 0, 'travelled to the arena');
  ok(t.startFightCalls.length === 1, 'startFight called for the showdown');
  ok(ctx.fighters[0].hp === 60 && ctx.fighters[1].hp === 40, 'damage carries over into the match');
  ok(RC.brawl() === null, 'brawl cleared by escalation');
  ok(RC.load().escalated === 1, 'escalation recorded');
  // restore the roam world for the remaining tests
  t.resetWorld();
  ctx.fighters = [t.player];

  section('— player flee + surrender —');
  const v11 = t.addNpc('VIPER', 1.5, 0);
  const friend2 = t.addNpc('FRIEND', 2.0, 1.0); // same promo+allegiance as the player
  RC.startFight(v11, { via: 'test' });
  ok(RC.summary().sideA.indexOf('FRIEND') >= 0, 'player ally joins side A');
  const fl = RC.flee();
  ok(fl.ok === true && fl.left === true, 'player flees while allies remain');
  ok(RC.brawl() !== null, 'brawl continues with the allies');
  ok(RC.summary().fled.indexOf('BANNON') >= 0, 'player recorded as fled');
  v11.hp = 0; v11.state = 'down';
  t.tickN(20);
  ok(RC.load().wins === 8, 'allies winning counts as a win for the player side');
  t.resetWorld();
  const v12 = t.addNpc('VIPER', 1.5, 0);
  RC.startFight(v12, { via: 'test' });
  RC.flee();
  ok(RC.brawl() === null, 'fleeing alone ends the brawl');
  ok(RC.load().losses === 1, 'fleeing alone is a loss');
  t.resetWorld();
  const v13 = t.addNpc('VIPER', 1.5, 0);
  RC.startFight(v13, { via: 'test' });
  RC.surrender();
  ok(RC.brawl() === null && RC.load().losses === 2, 'surrender is a loss');

  section('— being challenged —');
  t.resetWorld();
  const rival = t.addNpc('VIPER', 2.0, 0); // heat 12, aggression 2
  RC.maybeChallenge();
  ok(RC.challenger() === rival, 'a heated rival challenges the player at close range');
  rival.x = 10;
  RC.maybeChallenge();
  ok(RC.challenger() === null, 'walking away clears the challenge');

  section('— crowd scaling —');
  t.crowdPops.length = 0;
  ctx.BANNON_LIFE._setHere({ id: 'ARENA1', role: 'ARENA', name: 'Arena' });
  RC.crowdReact(1.0, 'test');
  ok(t.crowdPops[0] === 1.0, 'arena crowd at full volume', t.crowdPops);
  t.crowdPops.length = 0;
  ctx.BANNON_LIFE._setHere({ id: 'HOME', role: 'HOUSE', name: 'Home' });
  RC.crowdReact(1.0, 'test');
  ok(t.crowdPops[0] === 0.1, 'nobody watches at home (0.1x)', t.crowdPops);
  ctx.BANNON_LIFE._setHere({ id: 'STREET1', role: 'STREET', name: 'Street' });

  section('— brawl clock (5-minute draw) —');
  t.resetWorld();
  const v14 = t.addNpc('VIPER', 1.5, 0);
  RC.startFight(v14, { via: 'test' });
  t.tickN(599);
  ok(RC.brawl() && RC.brawl().status === 'active', 'still fighting at tick 599');
  t.tickN(1);
  ok(RC.brawl() === null, 'draw at the 5-minute clock');
  const last4 = RC.load().brawls[RC.load().brawls.length - 1];
  ok(last4.finish === 'DRAW', 'finish recorded as DRAW', last4);

  section('— save / load / reset —');
  const saved = JSON.parse(ctx.localStorage.getItem('bannon_roamcombat_v1'));
  ok(saved.v === 1 && saved.wins >= 4, 'save persists (versioned key)', { wins: saved.wins, losses: saved.losses });
  RC.resetSave();
  ok(RC.load().wins === 0 && RC.load().brawls.length === 0, 'reset clears the record');

  section('— panel —');
  ok(RC.togglePanel() === true, 'panel opens');
  ok(RC.togglePanel() === false, 'panel closes');

  section('— daemon multiplier, WE_DW v1.1.0 (PR #199): exactly once, never 2.25x —');
  const t3 = buildContext('v110');
  const RC3 = t3.RC;
  const W3 = t3.ctx.BANNON_GODWITHIN_WE_DW;
  ok(typeof W3.applyDaemonMult === 'function', 'v1.1.0 stub exposes applyDaemonMult (the guard signal)');
  const v110 = t3.addNpc('VIPER', 1.5, 0);
  const h0 = v110.hp;
  t3.ctx.applyDamage(v110, 10, t3.player, { power: 50 }, false);
  ok(v110.hp === h0 - 10, 'human form: no multiplier', { before: h0, after: v110.hp });
  W3.transform();
  ok(t3.ctx.BANNON_DAEMON_DMG_MULT === 1.5, 'transform sets the flag to 1.5');
  ok(t3.player.powerMultiplier === 1.5, 'transform sets powerMultiplier to base x 1.5');
  const h1 = v110.hp;
  t3.ctx.applyDamage(v110, 10, t3.player, { power: 50 }, false);
  ok(v110.hp === h1 - 15, 'transformed strike deals EXACTLY 1.5x (flag NOT double-applied)', { before: h1, after: v110.hp });
  t3.player.heldWeapon = { label: 'Chair', type: 'chair', damage: 15, durability: 5 };
  t3.player._rcWeapon = t3.player.heldWeapon;
  const h2 = v110.hp;
  t3.ctx.applyDamage(v110, 10, t3.player, { power: 50 }, false);
  ok(v110.hp === h2 - 37.5, 'transformed + weapon: (10 + 15) x 1.5 via the engine path', { before: h2, after: v110.hp });
  t3.player.heldWeapon = null; t3.player._rcWeapon = null;
  W3.revert();
  ok(t3.ctx.BANNON_DAEMON_DMG_MULT === 1, 'revert restores the flag to 1');
  ok(t3.player.powerMultiplier === 1, 'revert restores the base powerMultiplier');
  const h3 = v110.hp;
  t3.ctx.applyDamage(v110, 10, t3.player, { power: 50 }, false);
  ok(v110.hp === h3 - 10, 'reverted: back to flat damage');

  section('— graceful degradation (NO WE_DW, NO ITEMS, NO RULES, NO ISLAND) —');
  const t2 = buildContext('none');
  const RCb = t2.RC;
  delete t2.ctx.BANNON_ITEMS;
  delete t2.ctx.BANNON_RULES;
  delete t2.ctx.BANNON_GODWITHIN_ISLAND;
  t2.ctx.BANNON_GODWITHIN.start();
  const vb = t2.addNpc('VIPER', 1.5, 0);
  const rb = RCb.startFight(vb, { via: 'test' });
  ok(rb.ok === true, 'brawl starts with WE_DW + ITEMS + RULES + ISLAND all absent', rb);
  ok(RCb.status().modules.weDw === false, 'status reports WE_DW absent');
  ok(RCb.status().modules.island === false, 'status reports ISLAND absent');
  ok(RCb.islandHeld() === null, 'islandHeld() is null without the Island brick (no crash)');
  vb.hp = 0; vb.state = 'down';
  t2.tickN(20);
  ok(RCb.brawl() === null && RCb.load().wins === 1, 'brawl finishes cleanly without the optional modules');
  ok(RCb.weaponsHere().length === 0, 'no weapons spawn without BANNON_ITEMS (no crash)');

  section('— stop the roam —');
  ctx.BANNON_GODWITHIN.stop();
  ok(ctx.__godWithinRoam === false, 'GODWITHIN.stop leaves roam (wrapped stop still works)');

  console.log('\n' + pass + ' passed, ' + fail + ' failed.');
  if (failures.length) console.log('Failures: ' + failures.join(' | '));
  process.exit(fail ? 1 : 0);
}

main();
