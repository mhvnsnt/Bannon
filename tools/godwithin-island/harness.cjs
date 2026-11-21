// harness.cjs — headless verification for BANNON_GODWITHIN_ISLAND (our own brick only).
// Runs the brick in a Node vm sandbox with stubs for the engine modules it layers on.
// Stubs mirror the REAL signatures read from BANNON_v150.src.html (BANNON_LIFE /
// BANNON_UNIVERSE / BANNON_GODWITHIN / BANNON_GODWITHIN_OPEN_WORLD / BANNON_RPG /
// BANNON_GODWITHIN_WE_DW / Fighter) and the REAL base env ids + LIFE roleOf behaviour
// (BACKSTAGE/PARKING/CITY -> STREET; ARENA/LOC_ARENA/LOC_CINEMA -> ARENA;
// LOC_STORE_* + LOC_BARBER_SHOP -> SHOP; LOC_HOTEL -> HOME; the rest -> STREET).
// Usage: node tools/godwithin-island/harness.cjs — exits 0 only if every assertion passes.
const fs = require('fs');
const path = require('path');
const vm = require('vm');

const BRICK = fs.readFileSync(path.join(__dirname, 'BANNON_GODWITHIN_ISLAND.js'), 'utf8');

let pass = 0, fail = 0;
const failures = [];
function ok(cond, label, extra) {
  if (cond) { pass++; console.log('  PASS ' + label); }
  else { fail++; failures.push(label); console.log('  FAIL ' + label + (extra !== undefined ? ' — ' + JSON.stringify(extra) : '')); }
}

async function main() {
  // ── stubs ────────────────────────────────────────────────────────────────────────────────
  const store = new Map();
  const events = [];
  const ctx = { console, setInterval, clearInterval, setTimeout, clearTimeout };
  ctx.window = ctx;
  ctx.localStorage = {
    getItem: (k) => (store.has(k) ? store.get(k) : null),
    setItem: (k, v) => store.set(k, String(v)),
    removeItem: (k) => store.delete(k),
  };
  ctx.addEvent = (msg, type) => events.push({ msg, type });
  ctx.document = {
    getElementById: () => null,
    createElement: () => ({ style: {}, addEventListener() {}, querySelectorAll: () => [] }),
    body: { appendChild() {} },
  };
  ctx.requestAnimationFrame = () => 0;
  ctx.cancelAnimationFrame = () => {};
  ctx.CAREER_ME = 'BANNON';

  class Fighter {
    constructor(isPlayer, opts) {
      opts = opts || {};
      this.isPlayer = !!isPlayer; this.opts = opts; this.name = opts.name || 'Fighter';
      this.x = 0; this.z = 0; this.vx = 0; this.vz = 0;
      this.hp = 100; this.maxHp = 100; this.state = 'idle';
    }
    _autoZoneFromPosition() {}
  }
  ctx.Fighter = Fighter;
  ctx.dressFighter = () => {};
  ctx.applyCharModels = () => {};
  ctx.fighterOptsFor = () => ({});
  const player = new Fighter(true, { name: 'BANNON' });
  ctx.fighters = [player];

  // LIFE stub — real base envs + the MDickie LOC_* venues, with the REAL roleOf mapping.
  // Exits: a chain (every place links to its neighbours) + the ARENA as a hub, so the
  // graph is connected the way the real exit graph is (hubs + neighbours).
  let lifePlaces = [
    { id: 'ARENA', role: 'ARENA', name: 'Main Arena' },
    { id: 'BACKSTAGE', role: 'STREET', name: 'Backstage Hallways' },
    { id: 'PARKING', role: 'STREET', name: 'Parking Lot' },
    { id: 'CITY', role: 'STREET', name: 'City Streets' },
    { id: 'JAIL', role: 'JAIL', name: 'The Yard (Jail)' },
    { id: 'GYM', role: 'GYM', name: 'Training Gym' },
    { id: 'LOC_SQUARE', role: 'STREET', name: 'Square' },
    { id: 'LOC_BLOCK_SOUTH', role: 'STREET', name: 'Block_South' },
    { id: 'LOC_BLOCK_NORTH', role: 'STREET', name: 'Block_North' },
    { id: 'LOC_BLOCK_EAST', role: 'STREET', name: 'Block_East' },
    { id: 'LOC_BLOCK_WEST', role: 'STREET', name: 'Block_West' },
    { id: 'LOC_RING_SQUARE', role: 'STREET', name: 'Ring_Square' },
    { id: 'LOC_ARENA', role: 'ARENA', name: 'Arena' },
    { id: 'LOC_CINEMA', role: 'ARENA', name: 'Cinema' },
    { id: 'LOC_BARBER_SHOP', role: 'SHOP', name: 'Barber Shop' },
    { id: 'LOC_STORE_CLOTHES', role: 'SHOP', name: 'Store_Clothes' },
    { id: 'LOC_STORE_SPORTS', role: 'SHOP', name: 'Store_Sports' },
    { id: 'LOC_STORE_TECH', role: 'SHOP', name: 'Store_Tech' },
    { id: 'LOC_STUDIO', role: 'STREET', name: 'Studio' },
    { id: 'LOC_HOTEL', role: 'HOME', name: 'Hotel' },
    { id: 'LOC_ARCADE', role: 'STREET', name: 'Arcade' },
  ];
  let money = 500;
  let herePlace = lifePlaces[1]; // BACKSTAGE
  const lifeState = { me: 'BANNON', place: 'BACKSTAGE', day: 1, min: 480, diary: [] };
  const needsState = { energy: 80, hunger: 70, mood: 60 };
  const lifeCalls = { goTo: [], buy: [] };
  function exitsOf(id) {
    const idx = lifePlaces.findIndex((p) => p.id === id);
    if (idx < 0) return [];
    const out = [];
    if (idx > 0) out.push(lifePlaces[idx - 1].id);
    if (idx < lifePlaces.length - 1) out.push(lifePlaces[idx + 1].id);
    if (id !== 'ARENA') out.push('ARENA');
    return out;
  }
  ctx.BANNON_LIFE = {
    get: () => lifeState,
    places: () => lifePlaces.slice(),
    place: (id) => lifePlaces.find((p) => p.id === id) || null,
    here: () => herePlace,
    byRole: (role) => lifePlaces.filter((p) => p.role === role),
    exits: exitsOf,
    goTo: (id, opts) => { const p = lifePlaces.find((x) => x.id === id); if (!p) return false;
      herePlace = p; lifeState.place = id; lifeCalls.goTo.push({ id, mins: opts && opts.mins }); return true; },
    money: () => money,
    spend: (n) => { if (money < n) return false; money -= n; return true; },
    earn: (n) => { money += n; return money; },
    buy: (item) => { lifeCalls.buy.push(item); return true; },
    stock: () => [{ name: 'Test Item', price: 10 }],
    needs: () => needsState,
    clock: () => ({ day: 1, min: 480 }),
    whoIsHere: () => [],
    hud: () => {},
  };

  const uniState = {
    week: 1,
    fighters: {
      BANNON: { name: 'BANNON', promo: 'Bannon Wrestling' },
      RIVAL: { name: 'RIVAL', promo: 'Bannon Wrestling' },
      VIPER: { name: 'VIPER', promo: 'Bannon Wrestling' },
    },
    news: [], rivalries: {},
  };
  ctx.BANNON_UNIVERSE = { get: () => uniState, save: (u) => u || uniState };
  const rpgCalls = [];
  ctx.BANNON_RPG = { grantXP: (name, n) => { rpgCalls.push({ name, n }); } };

  const gwCalls = [];
  ctx.BANNON_GODWITHIN = {
    start: () => { ctx.__godWithinRoam = true; gwCalls.push('start'); return true; },
    stop: () => { ctx.__godWithinRoam = false; gwCalls.push('stop'); return true; },
    talk: () => {}, challenge: () => {}, isActive: () => !!ctx.__godWithinRoam,
  };
  const owCalls = [];
  ctx.BANNON_GODWITHIN_OPEN_WORLD = {
    initiateBrawl: (t) => { owCalls.push('brawl'); if (t) { t.state = 'idle'; if (t.opts) t.opts.hostile = true; } },
    startQuestTalk: (t) => { owCalls.push('talk'); },
  };
  // WE_DW stub — added/removed at runtime (the brick looks it up dynamically).
  const wedwStub = {
    hub: () => ({ path: [
      { step: 'locker room', place: { id: 'BACKSTAGE', name: 'Backstage Hallways' } },
      { step: 'arena', place: { id: 'ARENA', name: 'Main Arena' } },
      { step: 'parking lot', place: { id: 'PARKING', name: 'Parking Lot' } },
      { step: 'street', place: { id: 'CITY', name: 'City Streets' } },
      { step: 'junction', place: { id: 'LOC_SQUARE', name: 'Square' } },
      { step: 'suburbs', place: null },
      { step: 'trailer park', place: null },
    ] }),
    goHub: (id, opts) => ctx.BANNON_LIFE.goTo(id, opts),
  };

  vm.createContext(ctx);
  vm.runInContext(BRICK, ctx);
  const W = ctx.BANNON_GODWITHIN_ISLAND;
  console.log('brick loaded: v' + W.VERSION);
  ok(!!W, 'brick exports window.BANNON_GODWITHIN_ISLAND');
  ok(W.VERSION === '1.0.0', 'version 1.0.0');
  ctx.__godWithinRoam = true;

  // ── 1. persistence + shared-key mirror ───────────────────────────────────────────────────
  console.log('1. persistence');
  W.resetSave();
  ok(W.faction() === null && W.status().tarot === 0, 'fresh state: no faction, no tarot');
  ok(store.has('bannon_godwithin_island_v1'), 'save wrote localStorage key bannon_godwithin_island_v1');
  ok(!store.has('bannon_godwithin_v1'), 'save does NOT create the shared WE_DW key');
  const saved = JSON.parse(store.get('bannon_godwithin_island_v1'));
  ok(saved.v === 1 && saved.xp.anarchy === 0, 'saved state round-trips (v1, xp 0)');
  // Mirror: when the shared key already exists, a summary lands in .island.
  store.set('bannon_godwithin_v1', JSON.stringify({ v: 1, gauge: 50, form: 'human' }));
  W.chooseFaction('anarchy');
  const shared = JSON.parse(store.get('bannon_godwithin_v1'));
  ok(shared.island && shared.island.faction === 'anarchy', 'mirror writes .island into the existing shared key');
  ok(shared.gauge === 50, 'mirror preserves the shared key\'s other fields');
  store.delete('bannon_godwithin_v1');

  // ── 2. zone resolution — by env id, not by LIFE role ────────────────────────────────────
  console.log('2. zone resolution');
  W.resetSave();
  const zones = W.zones();
  ok(zones.length === 30, '30 zones registered', zones.length);
  const z = (id) => zones.find((x) => x.id === id);
  ok(z('locker').place === 'BACKSTAGE' && z('locker').how === 'exact', 'locker room resolves to BACKSTAGE by env id (role is STREET)', z('locker'));
  ok(z('arena').place === 'ARENA' && z('arena').how === 'exact', 'arena resolves to ARENA');
  ok(z('parking').place === 'PARKING' && z('parking').how === 'exact', 'parking lot resolves to PARKING by env id', z('parking'));
  ok(z('street').place === 'CITY' && z('street').how === 'exact', 'street resolves to CITY');
  ok(z('main_hub').place === 'LOC_SQUARE', 'Main Hub resolves to LOC_SQUARE', z('main_hub'));
  ok(z('district_anarchy').place === 'LOC_BLOCK_SOUTH', 'Anarchy district resolves to LOC_BLOCK_SOUTH');
  ok(z('district_malice').place === 'LOC_BLOCK_NORTH', 'Malice district resolves to LOC_BLOCK_NORTH');
  ok(z('district_shadows').place === 'LOC_BLOCK_EAST', 'Shadows district resolves to LOC_BLOCK_EAST');
  ok(z('district_tradition').place === 'LOC_BLOCK_WEST', 'Tradition district resolves to LOC_BLOCK_WEST');
  ok(z('ring_anarchy').place === 'LOC_RING_SQUARE', 'Ring of Anarchy resolves to LOC_RING_SQUARE');
  ok(z('ring_malice').place === 'LOC_ARENA', 'Ring of Malice resolves to LOC_ARENA');
  ok(z('ring_shadows').place === 'LOC_CINEMA', 'Ring of Shadows resolves to LOC_CINEMA');
  ok(z('ring_tradition').place === 'ARENA', 'Ring of Tradition resolves to ARENA');
  ok(z('shop_barber').place === 'LOC_BARBER_SHOP', 'Barber resolves to LOC_BARBER_SHOP');
  ok(z('shop_driporium').place === 'LOC_STORE_CLOTHES', 'Driporium resolves to LOC_STORE_CLOTHES');
  ok(z('shop_ink').place === 'LOC_STUDIO', 'Ink resolves to LOC_STUDIO');
  ok(z('booth_mybooth').place === 'LOC_HOTEL', 'MyBooth resolves to LOC_HOTEL');
  ok(z('arcade').place === 'LOC_ARCADE', 'Arcade resolves to LOC_ARCADE');
  ok(zones.every((x) => x.place !== null), 'every zone resolves to a real place');
  // Fallback: remove the Block venues (the BANNON_WORLD fetch race) — districts fall to CITY.
  const savedPlaces = lifePlaces;
  lifePlaces = savedPlaces.filter((p) => p.id.indexOf('LOC_BLOCK_') !== 0 && p.id !== 'LOC_SQUARE');
  const fb = W.zones();
  const fbd = fb.find((x) => x.id === 'district_anarchy');
  ok(fbd.place === 'CITY' && fbd.how.indexOf('fallback') === 0, 'missing Block venue falls back to the street (CITY)', fbd);
  ok(fb.find((x) => x.id === 'main_hub').place === 'CITY', 'missing Square falls back to the street');
  ok(fb.every((x) => x.place !== null), 'every zone still resolves with venues missing');
  lifePlaces = savedPlaces;

  // ── 3. path + walkable ───────────────────────────────────────────────────────────────────
  console.log('3. path + walkable');
  const p = W.path();
  ok(p.length === 30, 'path has 30 steps', p.length);
  ok(p[0].zone === 'locker' && p[1].zone === 'arena' && p[2].zone === 'parking' && p[3].zone === 'street' && p[4].zone === 'main_hub',
    'path starts locker room -> arena -> parking lot -> street -> Main Hub');
  const wk = W.walkable();
  ok(wk.ok === true, 'the whole path is walkable (BFS over LIFE exits)', wk);
  ok(wk.distinct > 10, 'path spans many distinct places', wk.distinct);
  // WE_DW absent: fullPath is the Island path alone. Present: WE_DW steps prepend.
  ok(W.fullPath().length === 30, 'fullPath without WE_DW is the 30-step Island path', W.fullPath().length);
  ctx.BANNON_GODWITHIN_WE_DW = wedwStub;
  const fp = W.fullPath();
  ok(fp.length === 7 + 26, 'fullPath with WE_DW prepends its 7 hub steps (33 total)', fp.length);
  ok(fp[0].step === 'locker room' && fp[7].zone === 'main_hub', 'merged path: WE_DW spine then the Island from Main Hub');
  delete ctx.BANNON_GODWITHIN_WE_DW;

  // ── 4. walkTo ────────────────────────────────────────────────────────────────────────────
  console.log('4. walkTo');
  herePlace = lifePlaces[1];
  const w1 = W.walkTo('district_shadows');
  ok(w1.ok === true && w1.place === 'LOC_BLOCK_EAST' && herePlace.id === 'LOC_BLOCK_EAST', 'walkTo travels via LIFE.goTo', w1);
  ok(W.hereZone() === 'district_shadows', 'hereZone tracks the move');
  ok(W.status().visited >= 1, 'visit recorded');
  const wBad = W.walkTo('no_such_zone');
  ok(wBad.ok === false, 'walkTo rejects an unknown zone');
  // Via WE_DW when present.
  ctx.BANNON_GODWITHIN_WE_DW = wedwStub;
  const w2 = W.walkTo('ring_tradition');
  ok(w2.ok === true && w2.via === 'wedw', 'walkTo delegates to WE_DW.goHub when present', w2);
  delete ctx.BANNON_GODWITHIN_WE_DW;

  // ── 5. factions + XP + ranks ─────────────────────────────────────────────────────────────
  console.log('5. factions + XP + ranks');
  W.resetSave();
  ok(W.chooseFaction('scrapyard').ok === false, 'Scrapyard (XP-only) cannot be chosen as a faction');
  ok(W.chooseFaction('shadows').ok === true && W.faction() === 'shadows', 'chooseFaction works');
  ok(W.rankOf('shadows') === 1, 'fresh faction is rank 1');
  W.addXp('shadows', 100);
  ok(W.rankOf('shadows') === 2, '100 XP (own faction +25% = 125) reaches rank 2', W.status().xp.shadows);
  W.addXp('anarchy', 100);
  ok(W.status().xp.anarchy === 100, 'other factions earn base XP (no +25%)');
  ok(rpgCalls.length > 0, 'faction XP mirrors a slice to BANNON_RPG.grantXP');
  const b1 = W.applyBoost('xp_rush', 60);
  ok(b1.ok === true && W.xpMult() === 1.25, 'XP Rush boost applies +25% XP');
  ok(W.boosts().find((b) => b.id === 'xp_rush').active === true, 'boost shows active');
  W.addXp('tradition', 6000);
  ok(W.rankOf('tradition') === 10 && W.prestigeOf('tradition') === 0, '6000 XP reaches rank 10, prestige 0');
  W.addXp('tradition', 5000);
  ok(W.prestigeOf('tradition') === 1, '11000 XP reaches prestige 1');
  ok(W.factions().length === 5, '5 faction tracks (4 + Scrapyard XP-only)');

  // ── 6. quests ────────────────────────────────────────────────────────────────────────────
  console.log('6. quests');
  W.resetSave();
  ok(W.quests().length === 16, '16 story quests registered');
  ok(W.questStatus('5A') === 'open', '5A (intro) is open at start');
  ok(W.questStatus('101A') === 'locked', '101A is locked until 5A clears');
  ok(W.startQuest('101A').ok === false, 'locked quest cannot start');
  ok(W.startQuest('5A').ok === true, '5A starts');
  // Talk step: TALK in the Main Hub (5A has no faction -> main_hub).
  herePlace = lifePlaces.find((x) => x.id === 'LOC_SQUARE');
  ctx.BANNON_GODWITHIN_OPEN_WORLD.startQuestTalk({ name: 'R-Truth' });
  let q5 = W.quests().find((x) => x.id === '5A');
  ok(q5.steps.talk === true, 'TALK in the Main Hub marks the talk step (OPEN_WORLD wrap)', q5.steps);
  // Match step: a win in any ring counts for 5A.
  W.noteMatchWon('ring_anarchy');
  q5 = W.quests().find((x) => x.id === '5A');
  ok(q5.steps.match === true, 'a ring win marks the match step for the intro quest');
  // Shop step: buying in the Main Hub (5A shop = main_hub) via the LIFE.buy wrap.
  ctx.BANNON_LIFE.buy('Test Item');
  q5 = W.quests().find((x) => x.id === '5A');
  ok(q5.status === 'done', 'all three steps complete the quest', q5);
  ok(W.questStatus('101A') === 'open', 'clearing 5A opens the four series openers');
  ok(W.questStatus('110A') === 'open' && W.questStatus('120A') === 'open' && W.questStatus('130A') === 'open', 'all four openers open');
  ok(W.questStatus('102A') === 'locked', '102A stays locked until 101A clears');
  ok(W.questStatus('400B') === 'locked', '400B stays locked until all 12 faction quests clear');
  const moneyAfterQuest = money;
  ok(moneyAfterQuest > 500, 'quest completion paid money', moneyAfterQuest);
  ok(W.status().badges >= 1, 'First Steps badge awarded on first quest clear');
  // Faction quest steps are district-specific.
  W.startQuest('101A');
  W.noteTalk('district_malice');
  let q101 = W.quests().find((x) => x.id === '101A');
  ok(q101.steps.talk === false, 'TALK in the wrong district does not count');
  W.noteTalk('district_anarchy');
  q101 = W.quests().find((x) => x.id === '101A');
  ok(q101.steps.talk === true, 'TALK in the Anarchy district counts for 101A');
  W.noteMatchWon('ring_malice');
  q101 = W.quests().find((x) => x.id === '101A');
  ok(q101.steps.match === false, 'a win in the wrong ring does not count');
  W.noteMatchWon('ring_anarchy');
  q101 = W.quests().find((x) => x.id === '101A');
  ok(q101.steps.match === true, 'a win in the Anarchy ring counts for 101A');

  // ── 7. towers ────────────────────────────────────────────────────────────────────────────
  console.log('7. towers');
  W.resetSave();
  ok(W.towers().length === 4, '4 towers (one per faction ring)');
  const t0 = W.startTower('tower_shadows');
  ok(t0.ok === true && W.towerState().node === 1, 'tower starts in its ring', t0);
  ok(herePlace.id === 'LOC_CINEMA', 'tower start travels to the faction ring');
  const foe1 = ctx.fighters.find((f) => f._islandFoe === 'tower');
  ok(!!foe1, 'tower spawns a foe body');
  ok(W.startTower('tower_anarchy').ok === false, 'a second tower cannot start mid-run');
  // KO the foe -> node 2.
  foe1.hp = 0;
  W.tick();
  ok(W.towerState().node === 2, 'KO advances the tower to node 2', W.towerState());
  const foe2 = ctx.fighters.find((f) => f._islandFoe === 'tower' && f !== foe1);
  ok(!!foe2 && foe2.maxHp > foe1.maxHp, 'node 2 foe is tougher than node 1', { n1: foe1.maxHp, n2: foe2 && foe2.maxHp });
  // Node option: gamble.
  ok(W.chooseNodeOption('gamble').ok === true, 'gamble option applies');
  // Clear the remaining nodes.
  for (let n = 2; n <= 5; n++) {
    const foe = ctx.fighters.find((f) => f._islandFoe === 'tower' && f.hp > 0);
    if (!foe) break;
    foe.hp = 0;
    W.tick();
  }
  ok(W.towerState() === null, 'tower ends after node 5');
  const tw = W.towers().find((x) => x.id === 'tower_shadows');
  ok(tw.clears === 1 && tw.best === 5, 'tower clear recorded (clears 1, best 5)', tw);
  ok(W.hall().some((h) => h.kind === 'tower' && h.id === 'tower_shadows'), 'tower clear recorded in the hall');
  // Abandon path.
  W.startTower('tower_anarchy');
  ok(W.endTower(false) === true && W.towerState() === null, 'tower abandons cleanly');
  ok(!ctx.fighters.some((f) => f._islandFoe === 'tower'), 'abandoned tower despawns its foe');

  // ── 8. island matches ────────────────────────────────────────────────────────────────────
  console.log('8. island matches');
  W.resetSave();
  const mm = W.startIslandMatch('ring_malice', 'RIVAL');
  ok(mm.ok === true && W.matchState().foe === 'RIVAL', 'island match starts vs the named foe', mm);
  ok(herePlace.id === 'LOC_ARENA', 'match travels to the ring');
  const mfoe = ctx.fighters.find((f) => f._islandFoe === 'match');
  ok(!!mfoe, 'match spawns a foe body');
  mfoe.hp = 0;
  const moneyBefore = money;
  W.tick();
  ok(W.matchState() === null, 'KO ends the match');
  ok(money > moneyBefore, 'match win pays money');
  ok(W.startIslandMatch('main_hub', 'RIVAL').ok === false, 'a match needs a ring, not the hub');

  // ── 9. shops ─────────────────────────────────────────────────────────────────────────────
  console.log('9. shops');
  ok(W.shops().length === 14, '14 shops registered');
  const st = W.shopStock('shop_mask');
  ok(st.ok === true && st.casParts.indexOf('orion_mask') >= 0, 'mask shop stocks the Orion Mask', st);
  ok(W.shopStock('main_hub').ok === false, 'shopStock rejects a non-shop zone');
  const buyMask = W.buyFromShop('shop_mask', 'orion_mask');
  ok(buyMask.ok === true && W.state().casUnlocks.indexOf('orion_mask') >= 0, 'Orion Mask buys + unlocks', buyMask);
  ok(W.buyFromShop('shop_mask', 'orion_mask').ok === false, 'mask cannot be bought twice');
  ok(W.buyFromShop('shop_driporium', 'Test Item').ok === true, 'generic shop buy routes through LIFE.buy');

  // ── 10. props + tarot ────────────────────────────────────────────────────────────────────
  console.log('10. props + tarot');
  W.resetSave();
  ok(W.props().length === 11, '11 props registered (5 weapons + 5 interactables + mask)', W.props().length);
  ok(W.propDamage('table') === 25 && W.propDamage('apple') === null, 'propDamage returns Bannon values for weapons only');
  herePlace = lifePlaces.find((x) => x.id === 'LOC_BLOCK_SOUTH'); // Anarchy district: fire extinguisher
  ok(W.propsHere().some((p) => p.id === 'fire_extinguisher'), 'fire extinguisher is here in the Anarchy district');
  ok(W.pickupProp('fire_extinguisher').ok === true && W.heldProp() === 'fire_extinguisher', 'pickup works in the right zone');
  ok(W.pickupProp('table').ok === false, 'pickup fails for a prop in another zone');
  ok(W.dropProp().ok === true && W.heldProp() === null, 'drop works');
  // Apple: eat restores hunger.
  herePlace = lifePlaces.find((x) => x.id === 'CITY');
  needsState.hunger = 50;
  ok(W.useProp('apple').ok === true && needsState.hunger === 75, 'apple restores +25 hunger');
  // Tarot: walk near the Justice card in the Main Hub.
  herePlace = lifePlaces.find((x) => x.id === 'LOC_SQUARE');
  player.x = 0; player.z = 10;
  W.tick();
  ok(W.tarot().found === 1 && W.state().tarot.indexOf('tarot_justice') >= 0, 'walking near the Justice card collects it');
  // The deck waits for the other seven.
  ok(W.collectTarot('tarot_deck').ok === false, 'the deck refuses until the other seven are found');
  ['tarot_empress', 'tarot_hanged_man', 'tarot_hierophant', 'tarot_moon', 'tarot_temperance', 'tarot_tower'].forEach((id) => W.collectTarot(id));
  ok(W.collectTarot('tarot_deck').ok === true && W.tarot().found === 8, 'the deck collects once the seven are found');
  ok(W.state().badges.indexOf('tarot_reader') >= 0, 'Tarot Reader badge awarded at 8/8');

  // ── 11. events ───────────────────────────────────────────────────────────────────────────
  console.log('11. events');
  W.resetSave();
  ok(W.events().length === 0, 'zero events ship (EventTable.jsfb unextracted)');
  ok(W.registerEvent({ id: 'test_event', name: 'Test Event', zone: 'main_hub', dayFrom: 1, dayTo: 5 }).ok === true, 'event registers');
  herePlace = lifePlaces.find((x) => x.id === 'LOC_SQUARE');
  const fired = W.checkEvents();
  ok(fired.indexOf('test_event') >= 0, 'event fires in its zone on an in-range day', fired);
  ok(W.checkEvents().length === 0, 'event fires only once');

  // ── 12. NPCs, championships, hall, banner ────────────────────────────────────────────────
  console.log('12. NPCs, championships, hall, banner');
  ok(W.islandNpcs().length === 5, '5 Island NPC entries (3 named + MyCAS + BotCAS)');
  ok(W.islandNpcs().some((n) => n.name === 'R-Truth'), 'R-Truth is in the Island registry');
  const npc = new Fighter(false, { name: 'R-Truth' });
  npc.x = 1; npc.z = 0; ctx.fighters.push(npc);
  player.x = 0; player.z = 0;
  ok(W.talkTo('R-Truth').ok === true, 'talkTo reaches a nearby Island NPC');
  ok(W.talkTo('Becky Lynch').ok === false, 'talkTo fails for an NPC who is not near');
  ok(W.championships().length === 4, '4 faction championships');
  ok(W.setBanner('ISLAND KING') === 'ISLAND KING' && W.banner() === 'ISLAND KING', 'banner sets + reads');

  // ── 13. kill switch + panel + wraps ──────────────────────────────────────────────────────
  console.log('13. kill switch + panel + wraps');
  ctx.BANNON_GODWITHIN_ISLAND_ENABLED = false;
  ok(W.walkTo('street').ok === false && W.startQuest('5A').ok === false, 'kill switch disables actions');
  ok(W.status().enabled === false, 'status reports disabled');
  ctx.BANNON_GODWITHIN_ISLAND_ENABLED = true;
  ok(W.status().enabled === true, 'kill switch re-enables');
  W.renderPanel();
  ok(true, 'renderPanel does not throw headless');
  ok(W.togglePanel() === false, 'togglePanel closes an open panel');
  ok(W.togglePanel() === true, 'togglePanel opens a closed panel');
  // GODWITHIN start/stop wraps: poller lives and dies with the roam.
  ctx.BANNON_GODWITHIN.start();
  ok(gwCalls.indexOf('start') >= 0, 'GODWITHIN.start still runs through the wrap');
  ctx.BANNON_GODWITHIN.stop();
  ok(gwCalls.indexOf('stop') >= 0, 'GODWITHIN.stop still runs through the wrap');
  // status shape.
  const stt = W.status();
  ok(stt.version === '1.0.0' && stt.zones === 30 && stt.modules.life === true, 'status reports version, zones, modules', stt);

  console.log('\n' + pass + ' passed, ' + fail + ' failed.');
  if (fail) { console.log('failures: ' + failures.join(', ')); process.exit(1); }
  process.exit(0);
}

main().catch((e) => { console.error('HARNESS CRASH', e); process.exit(1); });
