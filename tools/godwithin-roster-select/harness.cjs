// harness.cjs — headless verification for BANNON_GODWITHIN_ROSTER_SELECT (our own brick only).
// Runs the brick in a Node vm sandbox with stubs for the engine modules it layers on.
// Stubs mirror the REAL signatures read from BANNON_v150.src.html (BANNON_GODWITHIN spine
// start — hard-coded 'BANNON' p1Name, BANNON_UNIVERSE.rivalsOf, startFight's MATCH_SETUP
// read + MOVESET_DB fallback, the CAW editor's bannon_caw_list / bannon_caw_<name> storage
// and shape+applyFighterSpec load pattern, BANNON_PORTRAITS.get/prioritise).
// Usage: node harness.cjs — exits 0 only if every assertion passes.
const fs = require('fs');
const path = require('path');
const vm = require('vm');

const BRICK = fs.readFileSync(path.join(__dirname, 'BANNON_GODWITHIN_ROSTER_SELECT.js'), 'utf8');

let pass = 0, fail = 0;
const failures = [];
function ok(cond, label, extra) {
  if (cond) { pass++; console.log('  PASS ' + label); }
  else { fail++; failures.push(label); console.log('  FAIL ' + label + (extra !== undefined ? ' — ' + JSON.stringify(extra) : '')); }
}

async function main() {
  // ── stubs ────────────────────────────────────────────────────────────────────────────────
  const store = new Map();
  // Two saved CAWs in the real storage shape.
  store.set('bannon_caw_list', JSON.stringify(['MY GUY', 'SECOND CAW']));
  store.set('bannon_caw_MY GUY', JSON.stringify({ spec: { col: 0x112233, tattooStyle: 'DRAGON' }, shape: { height: 1.1 } }));
  store.set('bannon_caw_SECOND CAW', JSON.stringify({ spec: {}, shape: {} }));
  const events = [];
  const ctx = { console, setInterval, clearInterval, setTimeout, clearTimeout };
  ctx.window = ctx;
  ctx.localStorage = {
    getItem: (k) => (store.has(k) ? store.get(k) : null),
    setItem: (k, v) => store.set(k, String(v)),
    removeItem: (k) => store.delete(k),
  };
  ctx.addEvent = (msg, type) => events.push({ msg, type });
  ctx.toast = () => {};
  // Minimal DOM stub: the picker builds real innerHTML strings on it; the harness
  // asserts on brick state, not DOM structure (the Playwright capture covers real DOM).
  function mkEl(tag) {
    const el = { tagName: (tag || 'div').toUpperCase(), style: {}, dataset: {}, children: [],
      _listeners: {}, innerHTML: '', textContent: '', value: '',
      classList: { _s: new Set(), add(c) { this._s.add(c); }, remove(c) { this._s.delete(c); }, contains(c) { return this._s.has(c); }, toggle(c) { this._s.has(c) ? this._s.delete(c) : this._s.add(c); } },
      appendChild(c) { this.children.push(c); return c; },
      addEventListener(t, fn) { (this._listeners[t] = this._listeners[t] || []).push(fn); },
      querySelectorAll() { return []; },
      querySelector() { return null; },
      setAttribute(k, v) { this[k] = v; },
      getAttribute(k) { return this[k] || null; },
      closest() { return null; },
      remove() {}, focus() {}, click() {},
    };
    return el;
  }
  const bannerEl = mkEl('div'); bannerEl.id = 'gwBanner';
  const elementsById = { gwBanner: bannerEl };
  ctx.document = {
    createElement: (tag) => mkEl(tag),
    getElementById: (id) => {
      if (elementsById[id]) return elementsById[id];
      // The picker looks up its own ids after innerHTML build; return a fresh stub
      // and remember it so repeated lookups see the same element.
      if (id && id.indexOf('gwRp') === 0) { const el = mkEl('div'); el.id = id; elementsById[id] = el; return el; }
      return null;
    },
    head: { appendChild() {} },
    body: { appendChild(el) { if (el && el.id) elementsById[el.id] = el; } },
    addEventListener() {},
  };
  ctx.CustomEvent = function (type, opts) { this.type = type; this.detail = (opts && opts.detail) || null; };
  ctx.dispatchEvent = (ev) => { events.push({ type: ev.type, detail: ev.detail }); return true; };
  ctx.addEventListener = () => {};
  ctx.requestAnimationFrame = () => 0;
  ctx.cancelAnimationFrame = () => {};
  ctx.CAREER_ME = 'BANNON';
  ctx.show = () => {};

  // MOVESET_DB + ROSTER_ALL (real shape: entries carry name/label/col/accent/skin/
  // faction/canon/bio/archetype/forged/style/stats/moves).
  ctx.MOVESET_DB = {
    BANNON: { maxHp: 120, stamina: 200, chin: 110, speedMultiplier: 1.0, powerMultiplier: 1.1, moves: ['Spear'] },
    VIPER: { maxHp: 100, stamina: 180, chin: 90, speedMultiplier: 1.2, powerMultiplier: 1.0, moves: ['DDT'] },
    RONIN: { maxHp: 110, stamina: 190, chin: 100, speedMultiplier: 1.1, powerMultiplier: 1.0, moves: ['Slash'] },
  };
  const ROSTER = [
    { name: 'BANNON', label: 'The God Within', col: 0x111111, accent: 0xffd24a, skin: 0xc8987a, faction: 'BUC', canon: true, bio: 'The one the books are about.', archetype: 'brawler', forged: false, style: 'ORTHODOX', stats: { hp: 120, stamina: 200, chin: 110, speed: 100, power: 110 }, moves: ['Spear'] },
    { name: 'VIPER', label: 'The Snake', col: 0x228833, accent: 0xccff00, skin: 0xd9a066, faction: 'AWE', canon: false, bio: 'Strikes once.', archetype: 'technician', forged: false, style: 'ORTHODOX', stats: { hp: 100, stamina: 180, chin: 90, speed: 120, power: 100 }, moves: ['DDT'] },
    { name: 'RONIN', label: 'The Wanderer', col: 0x333388, accent: 0xffffff, skin: 0xc8987a, faction: 'RSC', canon: false, bio: 'No master.', archetype: 'striker', forged: false, style: 'ORTHODOX', stats: { hp: 110, stamina: 190, chin: 100, speed: 110, power: 100 }, moves: ['Slash'] },
    { name: 'FORGED_ONE', label: 'Forged One', col: 0x882288, accent: 0x00ddff, skin: 0xc8987a, faction: 'Forged', canon: false, bio: 'A forged competitor from the creative suite.', archetype: 'freeAgent', forged: true, style: 'ORTHODOX', stats: { hp: 110, stamina: 200, chin: 100, speed: 100, power: 105 }, moves: [] },
  ];
  ctx.ROSTER_ALL = () => ROSTER.slice();

  // Fighter + startFight stub — mirrors the real build path: MATCH_SETUP.p1Name,
  // MOVESET_DB profile with BANNON fallback, fighterOptsFor look.
  class Fighter {
    constructor(isPlayer, opts) {
      opts = opts || {};
      this.isPlayer = !!isPlayer; this.opts = opts;
      const key = (opts.name || 'BANNON').toUpperCase();
      const profile = ctx.MOVESET_DB[key] || ctx.MOVESET_DB.BANNON;
      this.maxHp = profile.maxHp * 100; this.hp = this.maxHp;
      this.stamina = profile.stamina * 2; this.chin = profile.chin;
      this.speedMultiplier = profile.speedMultiplier; this.powerMultiplier = profile.powerMultiplier;
      this.customMoves = profile.moves;
      this.x = 0; this.z = 0; this.state = 'idle'; this.shape = {}; this.spec = {};
    }
  }
  ctx.Fighter = Fighter;
  ctx.fighterOptsFor = (name) => {
    const e = ROSTER.find((r) => r.name === String(name || '').toUpperCase());
    return e ? { name: e.name, col: e.col, accent: e.accent, skin: e.skin, style: e.style }
             : { name: String(name || 'BANNON').toUpperCase(), col: 0xcc3311, accent: 0xffaa00, skin: 0xd9a066, style: 'ORTHODOX' };
  };
  const specCalls = [];
  ctx.applyFighterSpec = (f, spec) => { specCalls.push({ fighter: (f.opts && f.opts.name) || '?', spec }); Object.assign(f.spec, spec || {}); };
  ctx.dressFighter = () => {};
  ctx.applyCharModels = () => {};
  ctx.fighters = [];
  ctx.MATCH_SETUP = null;
  ctx.startFight = function () {
    const setup = ctx.MATCH_SETUP;
    const p1Name = (setup && setup.p1Name) ? setup.p1Name : 'BANNON';
    const p2Name = (setup && setup.p2Name) ? setup.p2Name : 'VIPER';
    const o1 = ctx.fighterOptsFor(p1Name), o2 = ctx.fighterOptsFor(p2Name);
    ctx.fighters = [new Fighter(true, { col: o1.col, accent: o1.accent, skin: o1.skin, name: p1Name, style: o1.style }),
                    new Fighter(false, { col: o2.col, accent: o2.accent, skin: o2.skin, name: p2Name, style: o2.style })];
    return true;
  };

  // UNIVERSE stub — rivalsOf(u, name) is the real signature the spine uses.
  ctx.BANNON_UNIVERSE = {
    get: () => ({ fighters: { BANNON: {}, VIPER: {}, RONIN: {} } }),
    rivalsOf: (u, name) => ({ VIPER: ['BANNON'], RONIN: ['VIPER'], BANNON: ['VIPER'] }[name] || []),
  };
  ctx.BANNON_PORTRAITS = { get: () => null, prioritise: () => {} };

  // GODWITHIN spine stub — mirrors the REAL spine: start() hard-codes me='BANNON',
  // sets MATCH_SETUP p1Name 'BANNON', sets __godWithinRoam, calls startFight.
  const gwCalls = [];
  let gwActive = false;
  ctx.BANNON_GODWITHIN = {
    start: () => {
      const me = 'BANNON'; let foe = 'VIPER';
      try { const rv = ctx.BANNON_UNIVERSE.rivalsOf(ctx.BANNON_UNIVERSE.get(), me) || []; if (rv[0]) foe = rv[0]; } catch (e) {}
      ctx.MATCH_SETUP = { p1Name: me, p2Name: foe, p1Control: 'YOU', p2Control: 'AI', type: 'ONEVONE' };
      ctx.__godWithinRoam = true;
      if (typeof ctx.startFight === 'function') ctx.startFight();
      gwActive = true; gwCalls.push('start'); return true;
    },
    stop: () => { gwActive = false; ctx.__godWithinRoam = false; gwCalls.push('stop'); return true; },
    talk: () => {}, challenge: () => {}, isActive: () => gwActive,
  };

  vm.createContext(ctx);
  vm.runInContext(BRICK, ctx);
  const W = ctx.BANNON_GODWITHIN_ROSTER_SELECT;
  console.log('brick loaded: v' + W.VERSION);
  ok(!!W, 'brick exports window.BANNON_GODWITHIN_ROSTER_SELECT');
  ok(W.VERSION === '1.0.0', 'version 1.0.0');
  ok(W.MAX_CAW_SLOTS === 200, 'MAX_CAW_SLOTS is 200 (2K26 official limit)');
  ok(W.enabled() === true, 'enabled by default');

  // ── 1. roster + CAW slots ────────────────────────────────────────────────────────────────
  console.log('1. roster + CAW slots');
  ok(W.roster().length === 4, 'roster() returns all 4 ROSTER_ALL entries', W.roster().map((r) => r.name));
  ok(W.caws().length === 2 && W.caws()[0].name === 'MY GUY', 'caws() reads bannon_caw_list (2 saved)', W.caws().map((c) => c.name));
  const sl = W.slots();
  ok(sl.total === 200 && sl.used === 2 && sl.free === 198, 'slots(): 200 total, 2 used, 198 free', sl);
  const ent = W.entries();
  ok(ent.roster.length === 4 && ent.caws.length === 2 && ent.emptyCount === 198 && ent.total === 204,
    'entries(): 4 roster + 2 CAWs + 198 empty slots = 204 pickable', { r: ent.roster.length, c: ent.caws.length, e: ent.emptyCount, t: ent.total });

  // ── 2. persona resolution ────────────────────────────────────────────────────────────────
  console.log('2. persona resolution');
  const vp = W.personaFor('VIPER');
  ok(vp && vp.kind === 'roster' && vp.stats && vp.stats.speed === 120, 'personaFor(VIPER): roster kind, real stats', vp && vp.stats);
  const vpLow = W.personaFor('viper');
  ok(vpLow && vpLow.key === 'VIPER', 'personaFor is case-insensitive on roster keys');
  const fp = W.personaFor('FORGED_ONE');
  ok(fp && fp.kind === 'forged', 'personaFor(FORGED_ONE): forged kind');
  const cp = W.personaFor('MY GUY');
  ok(cp && cp.kind === 'caw' && cp.entry.spec.tattooStyle === 'DRAGON', 'personaFor(MY GUY): caw kind, stored spec attached', cp && cp.entry.spec);
  ok(W.personaFor('NOBODY HERE') === null, 'personaFor(unknown) is null');
  const hook = W.storylineHook(vp);
  ok(hook && hook.hookId === 'roster:VIPER' && hook.faction === 'AWE' && hook.rival === 'BANNON',
    'storylineHook(VIPER): hookId + faction + universe rival', hook);
  const chook = W.storylineHook(cp);
  ok(chook && chook.hookId === 'caw:MY GUY' && chook.faction === 'Created', 'storylineHook(CAW): caw hookId, Created faction', chook);

  // ── 3. start is intercepted: picker opens, spine does NOT start ─────────────────────────
  console.log('3. start intercept');
  W.resetSave();
  gwCalls.length = 0;
  const r0 = ctx.BANNON_GODWITHIN.start();
  ok(r0 === false && W.isOpen() === true, 'GODWITHIN.start() with no persona opens the picker and returns false', { r0, open: W.isOpen() });
  ok(!gwCalls.includes('start') && ctx.__godWithinRoam !== true, 'spine start NOT called while the picker is up');

  // ── 4. beginAs a roster member: full handoff ─────────────────────────────────────────────
  console.log('4. beginAs roster member');
  events.length = 0;
  const b1 = W.beginAs('VIPER');
  ok(b1.ok === true && b1.persona.key === 'VIPER', 'beginAs(VIPER) ok', b1);
  ok(ctx.CAREER_ME === 'VIPER', 'CAREER_ME set to VIPER (LIFE/story/universe read this)', ctx.CAREER_ME);
  ok(gwCalls.includes('start') && ctx.__godWithinRoam === true, 'spine start called after the pick');
  ok(ctx.MATCH_SETUP.p1Name === 'VIPER', 'startFight intercept rewrote p1Name BANNON->VIPER', ctx.MATCH_SETUP);
  ok(ctx.MATCH_SETUP.p2Name === 'BANNON', 'p2Name rewritten to VIPER\'s universe rival (BANNON)', ctx.MATCH_SETUP);
  const p1 = ctx.fighters[0];
  ok(p1 && p1.opts.name === 'VIPER' && p1.maxHp === 100 * 100 && p1.speedMultiplier === 1.2,
    'player fighter built AS VIPER: name + VIPER profile (hp 10000, speed 1.2)', p1 && { name: p1.opts.name, maxHp: p1.maxHp, spd: p1.speedMultiplier });
  ok(ctx.__godWithinPersona === null || ctx.__godWithinPersona === undefined, 'pending persona consumed by the intercept');
  ok(W.isOpen() === false, 'picker closed after the pick');
  const ev = events.find((e) => e.type === 'bannon:godwithin:persona');
  ok(!!ev && ev.detail.key === 'VIPER' && ev.detail.hook && ev.detail.hook.hookId === 'roster:VIPER',
    'bannon:godwithin:persona event fired with the persona + hook', ev && ev.detail);
  const saved = JSON.parse(store.get('bannon_godwithin_roster_v1'));
  ok(saved.lastPersona && saved.lastPersona.key === 'VIPER' && saved.recent.length === 1,
    'lastPersona + recent persisted to bannon_godwithin_roster_v1', saved.lastPersona);
  const switchBtn = bannerEl.children.find((c) => c.id === 'gwRosterSwitchBtn');
  ok(!!switchBtn, 'banner got the WHO AM I switch button after start');
  ok(W.current() && W.current().key === 'VIPER', 'current() reports the active persona (VIPER)');

  // ── 5. start passes through while active (no picker mid-roam) ────────────────────────────
  console.log('5. active pass-through');
  gwCalls.length = 0;
  const rActive = ctx.BANNON_GODWITHIN.start();
  ok(rActive === true && gwCalls.includes('start') && W.isOpen() === false,
    'start() while active passes straight through (no picker)', { rActive, open: W.isOpen() });

  // ── 6. switch: beginAs while active stops, then restarts as the new person ───────────────
  console.log('6. switch mid-roam');
  gwCalls.length = 0;
  const b2 = W.beginAs('RONIN');
  ok(b2.ok === true && gwCalls[0] === 'stop' && gwCalls[1] === 'start',
    'switch stops the old roam then starts the new one', gwCalls);
  ok(ctx.CAREER_ME === 'RONIN' && ctx.MATCH_SETUP.p1Name === 'RONIN' && ctx.MATCH_SETUP.p2Name === 'VIPER',
    'switched to RONIN vs his rival VIPER', ctx.MATCH_SETUP);
  ok(ctx.fighters[0].opts.name === 'RONIN' && ctx.fighters[0].maxHp === 110 * 100,
    'player fighter rebuilt as RONIN (hp 11000)', { name: ctx.fighters[0].opts.name, maxHp: ctx.fighters[0].maxHp });
  const saved2 = JSON.parse(store.get('bannon_godwithin_roster_v1'));
  ok(saved2.lastPersona.key === 'RONIN' && saved2.recent.length === 2 && saved2.recent[0].key === 'RONIN',
    'recent picks: RONIN on top, VIPER kept', saved2.recent.map((r) => r.key));

  // ── 7. beginAs a CAW: BANNON-profile fallback + spec/shape applied ───────────────────────
  console.log('7. beginAs CAW');
  specCalls.length = 0;
  ctx.BANNON_GODWITHIN.stop();
  const b3 = W.beginAs('MY GUY');
  ok(b3.ok === true && b3.persona.kind === 'caw', 'beginAs(MY GUY) ok, kind caw', b3.persona);
  ok(ctx.CAREER_ME === 'MY GUY' && ctx.MATCH_SETUP.p1Name === 'MY GUY', 'CAW name carried into CAREER_ME + p1Name');
  const cf = ctx.fighters[0];
  ok(cf.opts.name === 'MY GUY' && cf.maxHp === 120 * 100,
    'CAW fighter built on the BANNON fallback profile (hp 12000, like the real Fighter ctor)', { name: cf.opts.name, maxHp: cf.maxHp });
  ok(specCalls.length === 1 && specCalls[0].spec.tattooStyle === 'DRAGON',
    'applyFighterSpec called with the stored CAW spec', specCalls[0]);
  ok(cf.shape && cf.shape.height === 1.1, 'stored CAW shape applied to the fighter', cf.shape);

  // ── 8. startFight intercept guards: normal matches + previews untouched ──────────────────
  console.log('8. intercept guards');
  ctx.BANNON_GODWITHIN.stop();
  ctx.__godWithinRoam = false; ctx.__PREVIEW_BUILD = false;
  ctx.__godWithinPersona = { key: 'VIPER', kind: 'roster' };
  ctx.MATCH_SETUP = { p1Name: 'BANNON', p2Name: 'RONIN' };
  ctx.startFight();
  ok(ctx.MATCH_SETUP.p1Name === 'BANNON' && ctx.fighters[0].opts.name === 'BANNON',
    'normal match (roam false): pending persona does NOT rewrite p1Name', ctx.MATCH_SETUP);
  ctx.__godWithinRoam = true; ctx.__PREVIEW_BUILD = true;
  ctx.__godWithinPersona = { key: 'VIPER', kind: 'roster' };
  ctx.MATCH_SETUP = { p1Name: 'BANNON', p2Name: 'RONIN' };
  ctx.startFight();
  ok(ctx.MATCH_SETUP.p1Name === 'BANNON',
    'preview build (__PREVIEW_BUILD): persona does NOT rewrite p1Name', ctx.MATCH_SETUP);
  ctx.__PREVIEW_BUILD = false; ctx.__godWithinRoam = false; ctx.__godWithinPersona = null;

  // ── 9. kill switch: everything passes through untouched ──────────────────────────────────
  console.log('9. kill switch');
  W.setEnabled(false);
  gwCalls.length = 0;
  const rOff = ctx.BANNON_GODWITHIN.start();
  ok(rOff === true && gwCalls.includes('start') && W.isOpen() === false,
    'disabled: start() goes straight to the spine, no picker', { rOff, open: W.isOpen() });
  ok(ctx.MATCH_SETUP.p1Name === 'BANNON', 'disabled: fighter stays BANNON (spine default)', ctx.MATCH_SETUP);
  W.setEnabled(true);
  ctx.BANNON_GODWITHIN.stop();

  // ── 10. cancel returns to the menu; select() drives the detail ───────────────────────────
  console.log('10. cancel + select');
  let menuShown = false; ctx.show = (s) => { if (s === 'mainMenu') menuShown = true; };
  ctx.BANNON_GODWITHIN.start();
  ok(W.isOpen() === true, 'picker open for cancel test');
  const sel = W.select('RONIN');
  ok(sel && sel.key === 'RONIN', 'select(RONIN) resolves the persona');
  W.close(true);
  ok(W.isOpen() === false && menuShown === true, 'cancel close re-shows the main menu');

  // ── 11. persistence round-trip + reset ───────────────────────────────────────────────────
  console.log('11. persistence');
  const st = W.state();
  ok(st.v === 1 && st.lastPersona && st.lastPersona.key === 'MY GUY', 'state() round-trips lastPersona (MY GUY)', st.lastPersona);
  W.resetSave();
  ok(W.state().lastPersona === null && W.state().recent.length === 0, 'resetSave clears last + recent');

  // ── 12. status ───────────────────────────────────────────────────────────────────────────
  console.log('12. status');
  const status = W.status();
  ok(status.version === '1.0.0' && status.enabled === true && status.roster === 4 && status.caws === 2 &&
     status.cawSlots === 200 && status.cawFree === 198 && status.modules.godwithin && status.modules.universe &&
     status.modules.portraits && status.modules.startFightWrapped && status.modules.godWithinWrapped,
    'status reports version + counts + wrap state', status);

  console.log('\n' + pass + ' passed, ' + fail + ' failed.');
  if (fail > 0) { console.log('failures: ' + failures.join(', ')); process.exit(1); }
  process.exit(0);
}

main().catch((e) => { console.error('HARNESS ERROR', e); process.exit(2); });
