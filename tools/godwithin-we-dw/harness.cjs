// harness.cjs — headless verification for BANNON_GODWITHIN_WE_DW (our own brick only).
// Runs the brick in a Node vm sandbox with stubs for the engine modules it layers on.
// Stubs mirror the REAL signatures read from BANNON_v150.html (BANNON_LIFE / BANNON_UNIVERSE /
// BANNON_LEGACY / BANNON_GODWITHIN / BANNON_GODWITHIN_OPEN_WORLD / BANNON_RPG / Fighter).
// Usage: node verify/harness.cjs — exits 0 only if every assertion passes.
const fs = require('fs');
const path = require('path');
const vm = require('vm');

const BRICK = fs.readFileSync(path.join(__dirname, 'BANNON_GODWITHIN_WE_DW.js'), 'utf8');

let pass = 0, fail = 0;
const failures = [];
function ok(cond, label, extra) {
  if (cond) { pass++; console.log('  PASS ' + label); }
  else { fail++; failures.push(label); console.log('  FAIL ' + label + (extra !== undefined ? ' — ' + JSON.stringify(extra) : '')); }
}
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));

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
  ctx.CAM_CFG = { mode: 'roam', height: 0 };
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
  player.x = 0; player.z = 0;
  ctx.fighters = [player];

  // LIFE stub (real signatures)
  const lifeState = { me: 'BANNON', place: 'HOME', day: 1, min: 480, diary: [] };
  let money = 500;
  let herePlace = { id: 'HOME', role: 'HOUSE', name: 'Home' };
  const lifePlaces = [
    { id: 'ARENA1', role: 'ARENA', name: 'Arena' },
    { id: 'GYM1', role: 'GYM', name: 'Gym' },
    { id: 'BACK1', role: 'BACKSTAGE', name: 'Locker Room' },
    { id: 'OFF1', role: 'OFFICE', name: 'Office' },
    { id: 'STREET1', role: 'STREET', name: 'Street' },
    { id: 'AIR1', role: 'TRANSIT', name: 'Airport' },
  ];
  const lifeCalls = { goTo: [], train: [] };
  ctx.BANNON_LIFE = {
    get: () => lifeState,
    places: () => lifePlaces.slice(),
    place: (id) => lifePlaces.find((p) => p.id === id) || null,
    here: () => herePlace,
    goTo: (id, opts) => { const p = lifePlaces.find((x) => x.id === id); if (!p) return false;
      herePlace = p; lifeCalls.goTo.push({ id, mins: opts && opts.mins }); return true; },
    money: () => money,
    spend: (n) => { if (money < n) return false; money -= n; return true; },
    earn: (n) => { money += n; return money; },
    train: (hours) => { lifeCalls.train.push(hours); return true; },
    stock: () => [],
    needs: () => ({ energy: 80, hunger: 80, mood: 80 }),
    clock: () => '08:00',
    whoIsHere: () => [],
    hud: () => {},
  };

  // UNIVERSE stub (real signatures: demands(u,name), negotiate(u,name,promo,offer),
  // rivalry(u,a,b), topFeuds(u,n), rating(f), worth(f))
  const uniState = {
    week: 1,
    fighters: {
      BANNON: { name: 'BANNON', promo: 'Bannon Wrestling', title: null, contractWeeks: 26, stats: { strength: 50, technique: 50, speed: 50, stamina: 50 }, physical: 90, morale: 60, momentum: 5, wins: 3, losses: 1, allegiance: 'face' },
      RIVAL: { name: 'RIVAL', promo: 'Bannon Wrestling', title: 'World', contractWeeks: 52, stats: { strength: 60 }, physical: 95, morale: 70, momentum: 8, wins: 9, losses: 2, allegiance: 'heel' },
    },
    card: [], news: ['W1: RIVAL retained the World title vs BANNON.'], rivalries: { 'BANNON::RIVAL': 12 }, teams: {},
  };
  ctx.BANNON_UNIVERSE = {
    get: () => uniState,
    save: (u) => u || uniState,
    rating: () => 70,
    worth: () => 500,
    demands: (u, name) => { const f = (u || uniState).fighters[name]; if (!f) return null;
      return { salary: 1000, merchCut: 30, creativeControl: false, guaranteedWins: 1, length: 52, downside: 400, signBonus: 100 }; },
    negotiate: (u, name, promo, offer) => ({ accept: true, score: 80, promo }),
    rivalry: (u, a, b) => { const s = u || uniState; return (s.rivalries || {})[[a, b].sort().join('::')] || 0; },
    topFeuds: (u, n) => [{ pair: ['BANNON', 'RIVAL'], heat: 12 }],
  };

  // LEGACY stub (real signatures: train(name, stat), rollMeetings())
  const legacyCalls = [];
  ctx.BANNON_LEGACY = {
    STATS: ['strength', 'stamina', 'toughness', 'speed', 'charisma', 'technique'],
    train: (name, stat) => { legacyCalls.push({ name, stat }); return { name, stat, gain: 2, now: 52, hurt: false, msg: name + ' trained ' + stat + ' +2' }; },
    rollMeetings: () => [],
  };
  ctx.BANNON_RPG = { grantXP: () => {} };

  // GODWITHIN spine stub — the brick wraps start/stop at load.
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

  vm.createContext(ctx);
  vm.runInContext(BRICK, ctx);
  const W = ctx.BANNON_GODWITHIN_WE_DW;
  console.log('brick loaded: v' + W.VERSION);
  ok(!!W, 'brick exports window.BANNON_GODWITHIN_WE_DW');

  // ── 1. persistence ───────────────────────────────────────────────────────────────────────
  console.log('1. persistence');
  W.resetSave();
  ok(W.gauge() === 0 && W.form() === 'human', 'fresh state: gauge 0, human');
  W.gain(30); ok(W.gauge() === 30, 'gain(30) -> 30');
  ok(store.has('bannon_godwithin_v1'), 'save wrote localStorage key bannon_godwithin_v1');
  const saved = JSON.parse(store.get('bannon_godwithin_v1'));
  ok(saved.gauge === 30 && saved.v === 1, 'saved state round-trips (gauge 30, v1)');

  // ── 2. daemon core ───────────────────────────────────────────────────────────────────────
  console.log('2. daemon core');
  W.resetSave();
  let t0 = W.transform();
  ok(t0.ok === false && t0.reason === 'gauge not full', 'transform blocked when gauge not full', t0);
  W.gain(150); ok(W.gauge() === 100, 'gauge clamps at 100');
  const mob = new Fighter(false, { name: 'JACK Lv1' });
  mob.x = 1; mob.z = 0; ctx.fighters.push(mob);
  const t1 = W.transform();
  ok(t1.ok === true && W.form() === 'daemon', 'transform works at full gauge');
  ok(ctx.BANNON_DAEMON_DMG_MULT === 1.5, 'daemon damage multiplier flag set to 1.5');
  ok(t1.pushed === 1 && mob.vx === 7, 'transform pushback shoves nearby mob (vx 7)', { pushed: t1.pushed, vx: mob.vx });
  const rv = W.revert();
  ok(rv.ok === true && W.form() === 'human' && ctx.BANNON_DAEMON_DMG_MULT === 1, 'revert restores human + multiplier 1');
  W.gain(40); W.resetRun(); ok(W.gauge() === 0, 'resetRun empties the gauge (per-run reset)');
  ctx.fighters.splice(ctx.fighters.indexOf(mob), 1);

  // ── 3. rank + gold (Devil Within §6 — real formula + real multiplier table) ──────────────
  console.log('3. rank + gold');
  ok(W.goldFor(10000, 'S', 'Medium') === 51000, 'goldFor: (10000+5000)x3.4 = 51000');
  ok(W.goldFor(0, 'D', 'Easy') === 5000, 'goldFor: (0+5000)x1.0 = 5000');
  ok(W.comboBonus(0) === 0 && W.comboBonus(4) === 0 && W.comboBonus(5) === 10, 'combo bonus: 0/4->0, 5->10');
  ok(W.comboBonus(9) === 50 && W.comboBonus(25) === 150 && W.comboBonus(100) === 1800 && W.comboBonus(150) === 1800,
    'combo bonus thresholds 9/25/100/150');
  const perfect = W.rankRun({ stage: 1, difficulty: 'Medium', clearTimeSec: 200, force: 9000, comboMax: 35, koRate: 100, damageTaken: 0, bossTimeSec: 50, retries: 0 });
  ok(perfect.overall === 'S' && perfect.gold === 47600, 'perfect run -> S, gold (9000+5000)x3.4=47600', perfect);
  const retry = W.rankRun({ stage: 1, difficulty: 'Medium', clearTimeSec: 200, force: 9000, comboMax: 35, koRate: 100, damageTaken: 0, bossTimeSec: 50, retries: 1 });
  ok(retry.overall === 'A' && retry.gold === 36400, 'one retry drops S->A, gold (9000+5000)x2.6=36400', retry);
  const bad = W.rankRun({ stage: 1, difficulty: 'Easy', clearTimeSec: 9999, force: 100, comboMax: 0, koRate: 10, damageTaken: 90, bossTimeSec: 999, retries: 3 });
  ok(bad.overall === 'D' && bad.gold === 5100, 'bad run -> D, gold (100+5000)x1.0=5100', bad);

  // ── 4. teams ─────────────────────────────────────────────────────────────────────────────
  console.log('4. teams');
  const a = { _dwTeam: 0 }, b = { _dwTeam: 1 }, c = { _dwTeam: 0 };
  ok(W.canHit(a, b) === true && W.canHit(a, c) === false, 'canHit: different teams hit, same team cannot');
  ok(W.canHit({}, {}) === false, 'canHit: default team 0 vs 0 cannot hit');

  // ── 5. template dialogue + gossip ────────────────────────────────────────────────────────
  console.log('5. dialogue + gossip');
  const line = W.templateLine('RIVAL');
  ok(typeof line === 'string' && line.length > 0 && line.includes('RIVAL'), 'templateLine fills live data (name present)', line);
  const gos = W.gossip(2);
  ok(Array.isArray(gos) && gos.length >= 1 && gos[0].includes('W1:'), 'gossip returns live universe news', gos);

  // ── 6. hub / vehicles / rent / plane ─────────────────────────────────────────────────────
  console.log('6. hub');
  const h = W.hub();
  ok(h.path.length === 7 && h.v180.length === 3, 'hub path has 7 steps, 3 v1.8.0 zones');
  ok(W.vehicle() === 'bicycle', 'default vehicle is bicycle');
  W.setVehicle('car'); ok(W.vehicle() === 'car', 'setVehicle(car)');
  lifeCalls.goTo.length = 0;
  W.goHub('ARENA1');
  ok(lifeCalls.goTo.length === 1 && lifeCalls.goTo[0].mins === Math.round(25 * 0.6), 'goHub applies car time multiplier (25x0.6=15)', lifeCalls.goTo[0]);
  money = 500;
  const plane = W.goHub('AIR1', { plane: true });
  ok(plane === true && money === 400, 'plane access costs $100 (500->400)', { plane, money });
  money = 50;
  const planePoor = W.goHub('AIR1', { plane: true });
  ok(planePoor === false && money === 50, 'plane blocked without $100');
  money = 500;
  const r1 = W.rent('house_trailer');
  ok(r1.ok === true && money === 465, 'rent trailer $35/week (500->465)', r1);
  const r2 = W.rent('house_trailer');
  ok(r2.ok === false, 'cannot rent the same house twice');

  // ── 7. contracts ─────────────────────────────────────────────────────────────────────────
  console.log('7. contracts');
  const offer = W.contractOffer();
  ok(offer && offer.demand && offer.demand.salary === 1000 && offer.clauses.length === 12,
    'contractOffer returns universe demands + 12 WE clauses', offer && { salary: offer.demand.salary, clauses: offer.clauses.length });
  const sign = W.signContract('Bannon Wrestling', offer.offer);
  ok(sign.ok === true && W.state().contracts.length === 1, 'signContract accepts + records in save');

  // ── 8. backstage rooms / gym stations ────────────────────────────────────────────────────
  console.log('8. rooms');
  herePlace = lifePlaces.find((p) => p.id === 'GYM1');
  const rm = W.rooms();
  ok(rm.props.length === 4 && rm.props.some((p) => p.id === 'weights'), 'gym room lists 4 WE stations', rm.props.map((p) => p.id));
  legacyCalls.length = 0; lifeCalls.train.length = 0;
  const tr = W.interact('gym', 'weights');
  ok(tr.ok === true && tr.stat === 'strength', 'weights station trains strength');
  ok(legacyCalls.length === 1 && legacyCalls[0].stat === 'strength', 'LEGACY.train called with strength');
  ok(lifeCalls.train.length === 1 && lifeCalls.train[0] === 2, 'LIFE.train called with 2h base');
  const bag = W.interact('gym', 'punchbag');
  ok(bag.ok === true && bag.stat === 'technique', 'punchbag maps WE skill -> technique');
  const wall = W.interact('gym', 'wall');
  ok(wall.ok === true && wall.stat === 'speed', 'wall maps WE agility -> speed');
  herePlace = lifePlaces.find((p) => p.id === 'OFF1');
  const desk = W.interact('office', 'desk');
  ok(desk.ok === true && desk.contract && desk.contract.offer, 'office desk runs meeting + contract offer');

  // ── 9. start/stop wrap + brawl teams ─────────────────────────────────────────────────────
  console.log('9. wraps');
  ctx.BANNON_GODWITHIN.start();
  ok(gwCalls.includes('start') && ctx.__godWithinRoam === true, 'wrapped start calls through + sets roam flag');
  const tgt = new Fighter(false, { name: 'RIVAL' });
  ctx.fighters.push(tgt);
  const br = W.startBrawl(tgt);
  ok(br === true && tgt._dwTeam === 1 && player._dwTeam === 0, 'startBrawl sets teams (player 0, target 1)');
  ok(owCalls.includes('brawl'), 'startBrawl calls through to OPEN_WORLD.initiateBrawl');
  ok(W.gauge() === 5, 'brawl start gains 5 gauge (once, not double)', { gauge: W.gauge() });
  ctx.BANNON_GODWITHIN.stop();
  ok(gwCalls.includes('stop') && ctx.__godWithinRoam === false, 'wrapped stop calls through + clears roam flag');
  ctx.fighters.splice(ctx.fighters.indexOf(tgt), 1);

  // ── 10. evil symbols ─────────────────────────────────────────────────────────────────────
  console.log('10. evil symbols');
  W.resetSave();
  const s0 = W.collectSymbol('s1-1');
  ok(s0.ok === false, 'symbols blocked on playthrough 1 (per Devil Within)', s0);
  const st = W.state(); st.playthroughs = 1; W.save();
  const s1 = W.collectSymbol('s1-1');
  ok(s1.ok === true && s1.count === 1, 'symbols collectable on playthrough 2+');
  const s2 = W.collectSymbol('s1-1');
  ok(s2.ok === false, 'same symbol cannot be collected twice');

  // ── 11. camera ───────────────────────────────────────────────────────────────────────────
  console.log('11. camera');
  ok(W.camType() === 'mdickie', 'default camType is mdickie');
  W.setCamType('hardcam');
  ok(W.camType() === 'hardcam' && ctx.CAM_CFG.mode === 'broadcast', 'hardcam sets CAM_CFG.mode=broadcast');
  W.setCamType('mdickie');
  ok(ctx.CAM_CFG.mode === 'roam', 'mdickie restores the saved camera mode');
  ok(W.setCamType('bogus') === false, 'invalid camType rejected');

  // ── 12. gauntlet end-to-end ──────────────────────────────────────────────────────────────
  console.log('12. gauntlet end-to-end');
  W.resetSave();
  ctx.BANNON_GODWITHIN.start();
  const gs = W.startGauntlet(1, 'Medium');
  ok(gs.ok === true && gs.stage === 1, 'startGauntlet(1) opens stage 1', gs);
  let gstate = W.gauntletState();
  ok(gstate && gstate.subArea === 1 && gstate.spawned === 4, 'sub-area 1 spawns 3+stage = 4 mobs', gstate);
  // Kill every wave in turn: 4 sub-areas + boss. The 500ms poller sweeps the dead.
  for (let wave = 0; wave < 5; wave++) {
    const mobs = ctx.fighters.filter((f) => f._dwMob || f._dwBoss);
    if (mobs.length === 0) break;
    mobs.forEach((m) => { m.hp = 0; });
    await sleep(750);
  }
  await sleep(800);
  ok(W.gauntletState() === null, 'gauntlet ends after the boss falls (clearStage ran)');
  const after = W.state();
  ok(after.gauntlet.clears === 1, 'gauntlet clears = 1', after.gauntlet);
  ok(after.gauntlet.unlocked === 2, 'stage 2 unlocked', after.gauntlet);
  const best = after.gauntlet.best['1'];
  ok(!!best && ['S', 'A', 'B'].includes(best.overall), 'stage 1 best rank recorded (S/A/B)', best);
  ok(best && best.multiplier === W.data.rankMult[best.overall]['Medium'] && best.gold > 5000,
    'best rank multiplier matches the DW table; gold > 5000 base', best && { overall: best.overall, mult: best.multiplier, gold: best.gold });
  ok(after.gauge === 100, 'KOs filled the gauge to 100 during the run', { gauge: after.gauge });
  const locked = W.startGauntlet(3, 'Medium');
  ok(locked.ok === false && locked.reason === 'stage locked', 'stage 3 still locked after clearing 1');
  const g2 = W.startGauntlet(2, 'Medium');
  ok(g2.ok === true, 'stage 2 opens after clearing 1');
  W.endGauntlet(false);
  ok(W.gauntletState() === null, 'endGauntlet clears the run');
  ok(ctx.fighters.filter((f) => f._dwMob || f._dwBoss).length === 0, 'endGauntlet despawns gauntlet mobs');
  ctx.BANNON_GODWITHIN.stop();

  // ── 13. status ───────────────────────────────────────────────────────────────────────────
  console.log('13. status');
  const status = W.status();
  ok(status.version === '1.0.0' && status.modules.life && status.modules.universe && status.modules.legacy,
    'status reports version + module presence', status.modules);

  console.log('\n' + pass + ' passed, ' + fail + ' failed.');
  if (fail > 0) { console.log('failures: ' + failures.join(', ')); process.exit(1); }
  process.exit(0);
}

main().catch((e) => { console.error('HARNESS ERROR', e); process.exit(2); });
