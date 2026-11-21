// harness.cjs — headless verification for BANNON_GODWITHIN_WE_DW v1.1.0 (our own brick only).
// Runs the brick in a Node vm sandbox with stubs for the engine modules it layers on.
// Stubs mirror the REAL signatures read from BANNON_v150.html (BANNON_LIFE / BANNON_UNIVERSE /
// BANNON_LEGACY / BANNON_GODWITHIN / BANNON_GODWITHIN_OPEN_WORLD / BANNON_RPG / Fighter).
// Usage: node tools/godwithin-we-dw/harness.cjs — exits 0 only if every assertion passes.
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
  ok(saved.gauge === 30 && saved.v === 2, 'saved state round-trips (gauge 30, v2)', saved.v);
  ok(store.has('bannon_godwithin_v1_bak'), 'save also writes the backup key bannon_godwithin_v1_bak');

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
  ok(player.powerMultiplier === 1.5 && W.daemonMult() === 1.5, 'D-14: transform sets player powerMultiplier to base x 1.5', { pm: player.powerMultiplier });
  ok(t1.pushed === 1 && mob.vx === 7, 'transform pushback shoves nearby mob (vx 7)', { pushed: t1.pushed, vx: mob.vx });
  const rv = W.revert();
  ok(rv.ok === true && W.form() === 'human' && ctx.BANNON_DAEMON_DMG_MULT === 1, 'revert restores human + multiplier 1');
  ok(player.powerMultiplier === 1 && W.daemonMult() === 1, 'D-14: revert restores the base powerMultiplier', { pm: player.powerMultiplier });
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
  ok(offer && offer.demand && offer.demand.salary === 1000 && offer.clauses.length === 15,
    'contractOffer returns universe demands + 15 WE clauses (v1 had 12, two wrong)', offer && { salary: offer.demand.salary, clauses: offer.clauses.length });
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
  ok(status.version === '1.1.0' && status.modules.life && status.modules.universe && status.modules.legacy,
    'status reports version + module presence', status.modules);
  ok(typeof status.spirit === 'number' && status.curtain === 'none' && status.difficulty === 'Moderate',
    'status v1.1.0 fields: spirit, curtain, difficulty', { spirit: status.spirit, curtain: status.curtain });

  // ── 14. world builder (W-1, W-2) ─────────────────────────────────────────────────────────
  console.log('14. world builder');
  ok(W.locations().length === 39, 'WE location map has all 39 locations', W.locations().length);
  ok(W.locationName(22) === 'Junction' && W.locationName(-2) === 'Epic Arena', 'locationName resolves Junction + Epic Arena');
  ok(W.blocksFor(24).blocks === 28 && W.blocksFor(2).blocks === 5, 'blocksFor: Suburbs 28, Backstage 5 (measured from the builder)');
  ok(W.v180Locations().length === 5, '5 v1.8.0-new locations (22/24/25/49/55)', W.v180Locations().map((l) => l.id));
  ok(W.roleForLocation(22) === 'JUNCTION' && W.roleForLocation(5) === 'GYM', 'roleForLocation maps WE ids to LIFE roles');
  ok(W.propsForLocation(2).includes('Lockers') && W.propsForLocation(50).includes('Shelf01'), 'propsForLocation per location');

  // ── 15. contracts v2 (W-3) ─────────────────────────────────────────────────────────────
  console.log('15. contracts v2');
  ok(W.clauseById(-6).key === 'immediateStart' && W.clauseById(9).key === 'partTime', 'clauseById: signed ids -6..9');
  ok(W.clauseByKey('incentive').desc.includes('Only paid for winning matches'), 'Incentive text corrected (v1 was wrong)');
  ok(W.clauseById(-1).key === 'noCreativeControl' && W.clauseById(3).key === 'winBonus', 'No Creative Control + Win Bonus present (v1 missed both)');
  const gen = W.contractGenerate();
  ok(gen && gen.length >= 4 && gen.length <= 48 && gen.pay % 100 === 0 && gen.signBonus % 1000 === 0,
    'contractGenerate: length 4-48, pay rounded to 100, bonus to 1000', gen && { length: gen.length, pay: gen.pay, signBonus: gen.signBonus });
  ok(gen.page && gen.page.rows.length === 5 && gen.page.signatureLine, 'contract page: 5 Title/Value rows + signature line');
  W.resetSave();
  const nc = W.signContract('Bannon Wrestling', { clauses: [{ id: -2 }] });
  ok(nc.ok === true, 'sign with a No Compete clause records it', nc);
  const rival = W.signContract('Rival Fed', {});
  ok(rival.ok === false && rival.reason.includes('No Compete'), 'No Compete blocks signing with a rival', rival);
  const term = W.canTerminate('BANNON');
  ok(term.ok === true, 'canTerminate ok without Iron Clad');
  W.resetSave();
  W.signContract('Bannon Wrestling', { clauses: [{ id: 2 }] });
  ok(W.canTerminate('BANNON').ok === false, 'Iron Clad blocks termination');
  const pay = W.payForWeek('BANNON', true, true);
  ok(pay && typeof pay.paid === 'number', 'payForWeek returns a pay result', pay);

  // ── 16. screen-flow / rankings / match types / options / card / guide ───────────────────
  console.log('16. screen-flow + database');
  ok(W.screens().length === 19, 'WE screen registry has 19 screens');
  ok(W.goScreen('News').ok === true && W.goScreen('Bogus').ok === false, 'goScreen routes known screens, rejects unknown');
  const rk = W.rankings();
  ok(rk['Strongest Wrestlers'] && rk['Most Successful Careers'], 'rankings returns the WE database lists', Object.keys(rk));
  ok(W.matchTypes().length === 21 && W.matchTypes().some((m) => m.id === 'mostFalls'), '21 WE match types incl. Most Falls Wins');
  ok(W.difficulty() === 'Moderate' && W.setDifficulty('Hard') === true && W.difficulty() === 'Hard', 'difficulty get/set');
  ok(W.setDifficulty('Bogus') === false, 'invalid difficulty rejected');
  const chal = W.challengeDifficulty();
  ok(chal.ok === true && chal.next === 'Very Hard', 'challengeDifficulty offers the next step up', chal);
  W.setDifficulty('Moderate');
  const card = W.bookCard([{ slot: 'Under Card' }, { slot: 'Main Event' }]);
  ok(card.ok === true, 'bookCard accepts a card with a Main Event');
  ok(W.bookCard([{ slot: 'Under Card' }]).ok === false, 'bookCard rejects a card with no Main Event');
  ok(W.guide(1).ok === true && W.guide(99).ok === false, 'guide pages 1-12');

  // ── 17. camera v2 (W-5) ──────────────────────────────────────────────────────────────────
  console.log('17. camera v2');
  ok(W.camModes().length === 6, '6 camera modes incl. corner + random + photo');
  ok(W.setCamType('corner') === true && W.camType() === 'corner', 'corner cam type accepted');
  ok(W.setCamType('random') === true && W.camType() === 'random', 'random cam type accepted');
  W.setCamType('mdickie');
  const focal = W.camFocal();
  ok(focal && focal.y === 0.95, 'camFocal is hips-anchored (y = +0.95)', focal);
  ok(W.followCamPushOut(100) === 125, 'follow-cam push-out: +25% distance');
  const corner = W.cornerCamPos(1);
  ok(corner && Math.abs(corner.x) === 58 && corner.y === 12.6, 'corner cam: arena +/-58, height 14 x 0.9', corner);
  const shot = W.photoMode('BANNON', 2, 1, 0.75);
  ok(shot.facing === 170 && shot.bg.z === 562.5 && shot.overlay.z === -375, 'photoMode: 170deg, BG z=750xscale, overlay z=-500xscale', shot);
  ok(W.photos().length === 1, 'photo saved to the save file');

  // ── 18. weapons / vehicles / furniture / inventory (W-6, W-7, W-12, W-13) ───────────────
  console.log('18. weapons + furniture');
  ok(W.weapons().length >= 90, 'WE weapon catalog ~90 entries', W.weapons().length);
  ok(W.weaponByName('Dynamite').explodes === true && W.weaponByName('Barbed Bat').bleed === true, 'weapon behaviours: dynamite explodes, barbed bat bleeds');
  ok(W.weaponStock(52).includes('Baseball Bat') && W.weaponStock(12).includes('Medical Kit'), 'weaponStock per location');
  const food = W.pickupWeapon('Pizza');
  ok(food.ok === true && food.used === true, 'food is used on the spot (heals)');
  const bat = W.pickupWeapon('Baseball Bat');
  ok(bat.ok === true && W.inventory().some((i) => i.name === 'Baseball Bat'), 'melee weapon goes into inventory');
  ok(W.pickupWeapon('Bogus Weapon').ok === false, 'unknown weapon rejected');
  ok(W.drive('motorcycle').ok === true && W.drive('rocket').ok === false, 'drive known vehicles only');
  ok(W.parkVehicle('car', 10).ok === true && W.parkedVehicles().car, 'parkVehicle records the spot');
  ok(W.payPhone(10).ok === true && W.payPhone(5).ok === false, 'pay phone only where one exists');
  ok(W.furniture().length === 16, '16 WE furniture pieces');
  ok(W.stackProp('Folding Chair', 'Table').ok === true, 'stackable furniture stacks');
  ok(W.stackProp('Bed', 'Table').ok === false, 'non-stackable furniture refuses');
  ok(W.breakProp('Table').ok === true && W.breakProp('Bed').ok === false, 'breakable furniture breaks, beds do not');
  ok(W.removeFromInventory('Baseball Bat').ok === true, 'removeFromInventory drops the item');

  // ── 19. dialogue / news / gestures (W-8, W-9, W-10, W-11) ────────────────────────────────
  console.log('19. dialogue + news + gestures');
  ok(W.dialogueCategories().length === 12, '12 Talking Points categories');
  ok(W.talkTo('RIVAL', 'praise').ok === true && W.talkTo('RIVAL', 'bogus').ok === false, 'talkTo routes categories');
  const news = W.newsGen('titles', { name: 'RIVAL', title: 'World' });
  ok(news.family === 'titles' && news.headline.includes('RIVAL'), 'newsGen fills the template vars', news);
  ok(W.weeklyNews().length === 5, 'weeklyNews generates 5 headlines');
  ok(W.postShow({ winner: 'BANNON', titleChange: true, title: 'World' }).length >= 2, 'postShow turns results into news');
  ok(W.gestures().length >= 150, 'gesture library 150+', W.gestures().length);
  ok(W.gesture('Curse').ok === true && W.gesture('Bogus Gesture').ok === false, 'gesture performs known, rejects unknown');
  ok(W.gesture('Point At Sky', 'RIVAL').talkingPoints === true, 'pointing at an NPC opens Talking Points');

  // ── 20. spirit / sleep / curtain / money / attitude / career (W-14..W-19) ───────────────
  console.log('20. spirit + roam rules');
  W.resetSave();
  ok(W.spirit() === 50, 'spirit starts at 50');
  W.spiritGain(30); ok(W.spirit() === 80, 'spiritGain(30) -> 80');
  ok(W.adrenalineRush().ok === true, 'adrenaline rush at spirit >= 75');
  W.spiritLoss(75); ok(W.spirit() === 5, 'spiritLoss clamps low');
  ok(W.curtainWindow().state === 'none', 'curtain starts with no show');
  W.setCurtain('green'); ok(W.curtainWindow().state === 'green', 'setCurtain(green)');
  const miss = W.missedCurtain();
  ok(miss.reputation === -5, 'missed curtain costs reputation', miss);
  W.setCurtain('amber');
  ok(W.interfere('match1').ok === true, 'AMBER allows interference');
  W.setCurtain('none');
  ok(W.doorCost('Hotel') === 50 && W.doorCost('Bus') === 10, 'door costs: Hotel 50, Bus 10');
  money = 500;
  ok(W.creditGate('Hotel').ok === true, 'credit gate passes with cash');
  money = 5;
  ok(W.creditGate('Hotel').ok === false, 'credit gate refuses without cash');
  money = 500;
  const door = W.payDoor('Hotel');
  ok(door.ok === true && money === 450, 'payDoor charges the door cost', { money });
  ok(W.attitude('RIVAL') === 50, 'attitude starts at 50');
  W.agree('RIVAL'); ok(W.attitude('RIVAL') === 55, 'agreeing raises attitude');
  W.bother('RIVAL'); ok(W.attitude('RIVAL') === 52, 'bothering lowers attitude');
  const wm = W.weeklyMatch('RIVAL');
  ok(wm.opponent === 'RIVAL', 'weeklyMatch assigns the opponent');
  const hof = W.hallOfFame();
  ok(typeof hof.score === 'number' && hof.verdict, 'hallOfFame scores the career', hof);

  // ── 21. federations / audio / fx / hazards / moves / slots / body / costume ──────────────
  console.log('21. federations + fx + moves');
  ok(W.federations().length === 15, '15 WE federations');
  ok(W.weightClasses().length === 5 && W.titleTypes().length === 7, '5 weight classes, 7 title types');
  ok(W.weightClassFor(70) === 'Featherweight' && W.weightClassFor(120) === 'Heavyweight', 'weightClassFor thresholds');
  ok(W.sfx('win').cue === 'Applause' && W.sfx('bogus').ok === false, 'sfx cue table');
  ok(W.fx('Explosion0').ok === true && W.fx('bogus').ok === false, 'fx particle catalog');
  ok(W.hazards().length === 6, '6 hazards');
  ok(W.hazardHit('thumbtacks').bleed === true, 'thumbtacks bleed');
  const trt = W.treat('BANNON', 'Medical Kit');
  ok(trt.ok === true && trt.healed === 25, 'Medical Kit treats +25', trt);
  ok(W.treat('BANNON', 'Pizza').ok === false, 'treat needs a medical item');
  ok(W.movesV180().length === 6, '6 v1.8.0 moves in the addendum');
  ok(W.movesV180().some((m) => m.id === 369 && m.name === 'Ripcord'), 'Ripcord (369) in the addendum');
  const reg = W.registerMoves();
  ok(reg.ok === false && reg.note.includes('we-v180-moves.json'), 'registerMoves reports no engine DB in harness', reg);
  const slots = W.actorSlots();
  ok(slots.max === 8 && slots.free >= 0, 'actorSlots reports the slot model', slots);
  ok(W.interference('RIVAL', 'match1', 'helpWeaker').ok === true, 'interference with an agenda');
  ok(W.bodyParts().faces && W.bodyParts().materials.length === 7, 'body part catalog');
  ok(W.costumeRules().bodyModCosts.flesh === 500, 'costume body-mod costs');
  ok(W.changeCostume('BANNON', 2, 'beforeEntrance').ok === true, 'costume change before entrance');

  // ── 22. DW moves / unlocks / symbols / objects / checkpoints / story / controls ──────────
  console.log('22. Devil Within systems');
  ok(W.dwMoves('jin').length === 19 && W.dwMoves('devil').length === 21, 'Jin 19 + Devil Jin 21 moves');
  ok(W.dwMove('Hellfire Blast', 'devil').dmg === 10, 'Hellfire Blast damage 10');
  ok(W.dwMove('Infernal Destruction', 'devil').dmg === '10-17', 'Infernal Destruction 10-17 by distance');
  ok(W.hellfireBlast().ok === false, 'Hellfire Blast needs Devil form');
  W.resetSave();
  const rewards = W.clearRewards('Medium');
  ok(rewards.includes('Stage Select unlocked') && rewards.some((r) => r.includes('Permanent Devil Jin')),
    'clearRewards: Stage Select + permanent Devil on Medium', rewards);
  ok(W.state().permanentDevil === true, 'permanentDevil flag set on Medium clear');
  const unlocks = W.stageUnlocks();
  ok(unlocks.permanentDevil === true, 'stageUnlocks reports permanent Devil');
  ok(W.symbolRewards().length === 40, '40 Evil Symbol rewards');
  ok(W.exchangeSymbol(0).ok === false, 'symbol exchange blocked on playthrough 1');
  const st2 = W.state(); st2.playthroughs = 1; W.save();
  W.collectSymbol('s1-1');
  const ex = W.exchangeSymbol(0);
  ok(ex.ok === true && ex.item === 'Wings' && ex.character === 'Jin', 'symbol exchange grants the item + gold', ex);
  ok(W.exchangeSymbol(0).ok === false, 'same symbol cannot be exchanged twice');
  ok(W.dwObjects().length === 12, '12 DW object types');
  ok(W.story('prologue').ok === true && W.story('bogus').ok === false, 'story beats');
  ok(W.dwControls().lockOn === 'R1' && W.dwControls().movementExtras.length === 7, 'DW controls table');
  ok(W.starblade().ok === false, 'StarBlade needs Stage 4-2 as Devil Jin');
  ok(W.checkpoint(1) === null, 'no checkpoint before a run');
  const th = W.rankThresholds(1, 'Medium');
  ok(th.timeS === 240 && th.forceS === 6000 && th.comboS === 30, 'rank thresholds: stage 1 Medium', th);

  // ── 23. gauntlet v1.1.0: two-phase stage 5 + Soul Sphere + checkpoints ───────────────────
  console.log('23. gauntlet v1.1.0');
  W.resetSave();
  ctx.BANNON_GODWITHIN.start();
  const st3 = W.state(); st3.gauntlet.unlocked = 5; W.save();
  const g5 = W.startGauntlet(5, 'Medium');
  ok(g5.ok === true && g5.stage === 5, 'stage 5 opens when unlocked', g5);
  // Fast-forward through the sub-areas: kill each wave, let the poller advance.
  for (let wave = 0; wave < 4; wave++) {
    const mobs = ctx.fighters.filter((f) => f._dwMob || f._dwBoss);
    if (mobs.length === 0) break;
    mobs.forEach((m) => { m.hp = 0; });
    await sleep(750);
  }
  await sleep(800);
  let gs5 = W.gauntletState();
  ok(gs5 && gs5.subArea === 5, 'stage 5 reaches the boss room', gs5);
  const cp = W.checkpoint(5);
  ok(cp && cp.subArea >= 2, 'checkpoints recorded on sub-area clear', cp);
  // Kill phase 1 (Ogre) — METAMO should spawn phase 2 (True Ogre), not clear the stage.
  // (Dead bosses stay in the harness fighters list — the engine removes them — so filter alive.)
  const phase1 = ctx.fighters.filter((f) => f._dwBoss && f.hp > 0);
  ok(phase1.length === 1 && phase1[0]._dwBoss.name === 'Ogre', 'phase 1 boss is Ogre', phase1.map((f) => f._dwBoss && f._dwBoss.name));
  phase1.forEach((m) => { m.hp = 0; });
  await sleep(900);
  const phase2 = ctx.fighters.filter((f) => f._dwBoss && f.hp > 0);
  ok(phase2.length === 1 && phase2[0]._dwBoss.name === 'True Ogre', 'METAMO: True Ogre rises after Ogre falls', phase2.map((f) => f._dwBoss && f._dwBoss.name));
  ok(W.gauntletState() !== null, 'stage does not clear after phase 1');
  phase2.forEach((m) => { m.hp = 0; });
  await sleep(900);
  ok(W.gauntletState() === null, 'stage 5 clears after True Ogre falls');
  const after5 = W.state();
  ok(after5.playthroughs === 1, 'playthroughs = 1 after the full clear', { playthroughs: after5.playthroughs });
  ok(after5.clearRewards.includes('Stage Select unlocked'), 'clear-game rewards recorded', after5.clearRewards);
  // Soul Sphere: stage 4 — crystals gate the core.
  const g4 = W.startGauntlet(4, 'Medium');
  ok(g4.ok === true, 'stage 4 opens');
  for (let wave = 0; wave < 4; wave++) {
    const mobs = ctx.fighters.filter((f) => f._dwMob || f._dwBoss);
    if (mobs.length === 0) break;
    mobs.forEach((m) => { m.hp = 0; });
    await sleep(750);
  }
  await sleep(800);
  const coreBlocked = W.soulSphereHit('core', 10);
  ok(coreBlocked.ok === false && coreBlocked.reason.includes('barrier'), 'core is protected while the barrier is up', coreBlocked);
  for (let i = 0; i < 4; i++) W.soulSphereHit('crystal' + i, 100);
  const coreOpen = W.soulSphereHit('core', 100);
  ok(coreOpen.ok === true && coreOpen.hp === 0, 'core falls once the crystals are gone', coreOpen);
  await sleep(900);
  ok(W.gauntletState() === null, 'stage 4 clears when the core is destroyed');
  ctx.BANNON_GODWITHIN.stop();

  // ── 24. save migration v1 -> v2 (fresh context, pre-seeded v1 save) ──────────────────────
  console.log('24. save migration');
  {
    const store2 = new Map();
    store2.set('bannon_godwithin_v1', JSON.stringify({ v: 1, gauge: 77, form: 'human', playthroughs: 2,
      questsDone: ['q1'], symbols: ['s1'], gauntlet: { unlocked: 3, best: {}, clears: 2 },
      houses: ['h1'], vehicle: 'car', contracts: [{ promo: 'P' }], daemonHeat: 5, camType: 'follow' }));
    const ctx2 = { console, setInterval, clearInterval, setTimeout, clearTimeout };
    ctx2.window = ctx2;
    ctx2.localStorage = {
      getItem: (k) => (store2.has(k) ? store2.get(k) : null),
      setItem: (k, v) => store2.set(k, String(v)),
      removeItem: (k) => store2.delete(k),
    };
    ctx2.addEvent = () => {};
    ctx2.document = { getElementById: () => null, createElement: () => ({ style: {}, addEventListener() {}, querySelectorAll: () => [] }), body: { appendChild() {} } };
    ctx2.requestAnimationFrame = () => 0;
    ctx2.cancelAnimationFrame = () => {};
    vm.createContext(ctx2);
    vm.runInContext(BRICK, ctx2);
    const W2 = ctx2.BANNON_GODWITHIN_WE_DW;
    const mig = W2.state();
    ok(mig.v === 2 && mig.gauge === 77 && mig.playthroughs === 2 && mig.vehicle === 'car',
      'v1 save migrates to v2 preserving gauge/playthroughs/vehicle', { v: mig.v, gauge: mig.gauge, playthroughs: mig.playthroughs });
    ok(mig.gauntlet.unlocked === 3 && mig.gauntlet.clears === 2 && mig.gauntlet.checkpoints,
      'gauntlet fields preserved + checkpoints added', mig.gauntlet);
    ok(mig.spirit === 50 && mig.permanentDevil === false && Array.isArray(mig.inventory),
      'v1.1.0 fields added at defaults', { spirit: mig.spirit, permanentDevil: mig.permanentDevil });
    ok(mig.contracts.length === 1 && mig.houses.length === 1, 'contracts + houses preserved');
  }

  console.log('\n' + pass + ' passed, ' + fail + ' failed.');
  if (fail > 0) { console.log('failures: ' + failures.join(', ')); process.exit(1); }
  process.exit(0);
}

main().catch((e) => { console.error('HARNESS ERROR', e); process.exit(2); });
