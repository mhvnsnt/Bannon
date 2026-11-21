// harness.cjs — headless verification for BANNON_GODWITHIN_SAVES (our own brick only).
// Runs the brick in a Node vm sandbox with stubs for the engine modules it layers on.
// Stubs mirror the REAL signatures read from BANNON_v150.html (BANNON_LIFE / BANNON_UNIVERSE /
// BANNON_LEGACY / BANNON_GODWITHIN / BANNON_RPG / BANNON_STORY / Fighter) and the PR #186
// BANNON_GODWITHIN_WE_DW persistence key (bannon_godwithin_v1).
// Also asserts the brick's inline quest defs agree with assets/data/godwithin/storylines.json.
// Usage: node tools/godwithin-saves/harness.cjs — exits 0 only if every assertion passes.
const fs = require('fs');
const path = require('path');
const vm = require('vm');

const BRICK = fs.readFileSync(path.join(__dirname, 'BANNON_GODWITHIN_SAVES.js'), 'utf8');
const STORYLINES = JSON.parse(fs.readFileSync(path.join(__dirname, '..', '..', 'assets', 'data', 'godwithin', 'storylines.json'), 'utf8'));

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
    createElement: () => ({ style: {}, addEventListener() {}, querySelectorAll: () => [], querySelector: () => null }),
    body: { appendChild() {} },
  };
  ctx.requestAnimationFrame = () => 0;
  ctx.cancelAnimationFrame = () => {};
  ctx.CAREER_ME = 'Marquis';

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
  const player = new Fighter(true, { name: 'Marquis' });
  const npc = new Fighter(false, { name: 'RIVAL' });
  npc._lifeNpc = true; npc.x = 3; npc.z = -2;
  ctx.fighters = [player, npc];

  // LIFE stub (real signatures)
  const lifeState = { me: 'Marquis', day: 3, diary: [] };
  let money = 500;
  let herePlace = { id: 'ARENA1', role: 'ARENA', name: 'Arena' };
  ctx.BANNON_LIFE = {
    get: () => lifeState,
    places: () => [],
    place: () => null,
    here: () => herePlace,
    goTo: () => true,
    money: () => money,
    spend: (n) => { if (money < n) return false; money -= n; return true; },
    earn: (n) => { money += n; return money; },
    train: () => true,
    stock: () => [],
    needs: () => ({ energy: 80, hunger: 80, mood: 80 }),
    clock: () => '14:30',
    whoIsHere: () => [],
    whereIs: (name) => ({ place: 'ARENA1', part: 'AFTERNOON' }),
    hud: () => {},
  };

  // UNIVERSE stub (real signatures)
  const uniState = {
    week: 2,
    fighters: {
      Marquis: { name: 'Marquis', promo: 'Bannon Wrestling', title: null, contractWeeks: 26, stats: { strength: 70, technique: 55, speed: 60, stamina: 65 }, physical: 90, morale: 60, momentum: 5, wins: 0, losses: 1, allegiance: 'face' },
      'Stone Core': { name: 'Stone Core', promo: 'Bannon Wrestling', title: null, contractWeeks: 52, stats: { strength: 80, technique: 40, speed: 50, stamina: 70 }, physical: 95, morale: 70, momentum: 8, wins: 9, losses: 2, allegiance: 'heel' },
    },
    card: [], news: [], rivalries: { 'Marquis::Stone Core': 12 }, teams: {},
  };
  ctx.BANNON_UNIVERSE = {
    get: () => uniState,
    save: (u) => u || uniState,
    rating: () => 70,
    worth: () => 500,
    demands: () => ({ salary: 1000, merchCut: 30, creativeControl: false, guaranteedWins: 1, length: 52, downside: 400, signBonus: 100 }),
    negotiate: (u, name, promo, offer) => ({ accept: true, score: 80, promo }),
    rivalry: (u, a, b) => { const s = u || uniState; return (s.rivalries || {})[[a, b].sort().join('::')] || 0; },
    topFeuds: () => [],
  };

  // LEGACY + RPG + STORY stubs
  ctx.BANNON_LEGACY = {
    STATS: ['strength', 'stamina', 'toughness', 'speed', 'charisma', 'technique'],
    train: () => ({ gain: 2 }),
    rollMeetings: () => [],
  };
  let xpGranted = 0;
  ctx.BANNON_RPG = {
    VERSION: '1.0.0',
    level: () => 3,
    get: () => ({ level: 3, xp: 1200 }),
    grantXP: (name, n) => { xpGranted += n; },
  };
  ctx.BANNON_STORY = { get: () => ({ rel: { RIVAL: 5 } }) };

  // GODWITHIN spine stub — the brick wraps start/stop at load.
  const gwCalls = [];
  ctx.BANNON_GODWITHIN = {
    start: () => { ctx.__godWithinRoam = true; gwCalls.push('start'); return true; },
    stop: () => { ctx.__godWithinRoam = false; gwCalls.push('stop'); return true; },
    talk: () => {}, challenge: () => {}, isActive: () => !!ctx.__godWithinRoam,
  };

  // Seed the module keys the way the live game would (raw JSON strings in localStorage).
  store.set('bannon_universe_v1', JSON.stringify(uniState));
  store.set('bannon_life_v1', JSON.stringify(lifeState));
  store.set('bannon_story_v1', JSON.stringify({ rel: { RIVAL: 5 } }));
  store.set('bannon_stats_v1', JSON.stringify({ wins: 0 }));

  vm.createContext(ctx);
  vm.runInContext(BRICK, ctx);
  const W = ctx.BANNON_GODWITHIN_SAVES;
  console.log('brick loaded: v' + W.VERSION);
  ok(!!W, 'brick exports window.BANNON_GODWITHIN_SAVES');

  // ── 1. character identity ────────────────────────────────────────────────────────────────
  console.log('1. character identity');
  ok(W.resolveCharId('Marquis') === 'marquis', 'resolveCharId(Marquis) -> marquis');
  ok(W.resolveCharId('Perk Spangled') === 'perk_spangled', 'resolveCharId(Perk Spangled)');
  ok(W.resolveCharId('Stone Core') === 'stone_core', 'resolveCharId(Stone Core)');
  ok(W.resolveCharId('O. Godd Damme') === 'o_godd_damme', 'resolveCharId(O. Godd Damme)');
  ok(W.resolveCharId('Wildebeest') === 'wildebeest', 'resolveCharId(Wildebeest)');
  ok(W.resolveCharId('Some New CAW') === 'some_new_caw', 'unknown roster/CAW name slugifies (anyone works)');
  ok(W.charName('o_godd_damme') === 'O. Godd Damme', 'charName(o_godd_damme)');
  ok(W.activeChar() === 'marquis', 'activeChar comes from LIFE.me (Marquis)', W.activeChar());
  ok(W.setActiveChar('Stone Core') === 'stone_core', 'setActiveChar(Stone Core)');
  ok(W.activeChar() === 'stone_core', 'activeChar follows the override');
  W.setActiveChar('Marquis', { autosave: false });

  // ── 2. save/load round-trip (the .ess model: header + change table) ──────────────────────
  console.log('2. save/load round-trip');
  const s0 = W.saveSlot('marquis', '0');
  ok(s0.ok === true && s0.saveNumber === 1, 'saveSlot(marquis, 0) -> save #1', s0);
  ok(store.has('bannon_godwithin_v2:marquis:slot0'), 'save wrote per-character slot key');
  const doc = JSON.parse(store.get('bannon_godwithin_v2:marquis:slot0'));
  ok(doc.magic === 'BANNON_GODWITHIN_SAVE' && doc.format === 2, 'save doc has magic + format 2');
  ok(doc.header.charName === 'Marquis' && doc.header.level === 3, 'header: charName + level (from RPG)', doc.header);
  ok(doc.header.location === 'ARENA1' && doc.header.locationName === 'Arena', 'header: location from LIFE.here()');
  ok(doc.header.gameDate === 'Day 3 14:30', 'header: gameDate Day 3 14:30', doc.header.gameDate);
  ok(typeof doc.header.playtimeMin === 'number' && doc.header.filetime > 0, 'header: playtime + filetime');
  ok(Array.isArray(doc.plugins) && doc.plugins.some((p) => p.name === 'BANNON_GODWITHIN_SAVES'), 'plugin list includes the saves brick');
  ok(doc.global.money === 500 && doc.global.week === 2, 'global snapshot: money + week');
  ok(doc.world.place && doc.world.place.id === 'ARENA1', 'world snapshot: place');
  ok(doc.world.npcs.length === 1 && doc.world.npcs[0].name === 'RIVAL' && doc.world.npcs[0].x === 3, 'world snapshot: NPC position (RIVAL at x=3)', doc.world.npcs);
  ok(doc.world.npcs[0].package === 'AFTERNOON', 'world snapshot: NPC schedule package (PACK model)');
  ok(doc.world.rivalries['Marquis::Stone Core'] === 12, 'world snapshot: rivalries');
  ok(doc.changes['bannon_universe_v1'] === JSON.stringify(uniState), 'change table: universe key verbatim');
  ok(doc.changes['bannon_life_v1'] === JSON.stringify(lifeState), 'change table: life key verbatim');
  ok(doc.checksum && W.verifyDoc(doc).ok === true, 'checksum verifies');
  const idx = W.loadIndex();
  ok(idx.saveCounter === 1 && idx.chars.marquis && idx.chars.marquis.slots['0'], 'index tracks the save');
  ok(idx.lastActive.charId === 'marquis' && idx.lastActive.slot === '0', 'index lastActive set');

  // Mutate the live world, then load: the change table restores it verbatim.
  const mutatedUni = JSON.stringify({ ...uniState, week: 99 });
  store.set('bannon_universe_v1', mutatedUni);
  money = 5;
  const l0 = W.loadSlot('marquis', '0', { reload: false });
  ok(l0.ok === true && l0.reloaded === false, 'loadSlot restores without reload in harness', l0);
  ok(store.get('bannon_universe_v1') === JSON.stringify(uniState), 'load restored the universe key verbatim (week back to 2)');

  // ── 3. checksum tamper ───────────────────────────────────────────────────────────────────
  console.log('3. checksum tamper');
  const tampered = JSON.parse(store.get('bannon_godwithin_v2:marquis:slot0'));
  tampered.global.money = 999999;
  store.set('bannon_godwithin_v2:marquis:slot0', JSON.stringify(tampered));
  const bad = W.readSlot('marquis', '0');
  ok(bad.ok === false && /checksum/.test(bad.reason), 'tampered save refused (checksum mismatch)', bad.reason);
  const badLoad = W.loadSlot('marquis', '0', { reload: false });
  ok(badLoad.ok === false, 'tampered save cannot be loaded');
  // Re-save clean for the later tests.
  W.saveSlot('marquis', '0');

  // ── 4. slots: many per character, delete, invalid ────────────────────────────────────────
  console.log('4. slots');
  W.saveSlot('marquis', '1');
  W.saveSlot('marquis', 'quick');
  W.autosave('marquis');
  const slots = W.listSlots('marquis');
  ok(slots.length === 4, '4 slots listed (0, 1, quick, auto)', slots.map((s) => s.slot));
  ok(slots[0].slot === '0' && slots[2].slot === 'auto' && slots[3].slot === 'quick', 'slots sort manual-first, then auto, then quick', slots.map((s) => s.slot));
  ok(W.saveSlot('marquis', '10').ok === false, 'slot 10 rejected (MAX_SLOTS 10)');
  ok(W.saveSlot('marquis', 'bogus').ok === false, 'bogus slot rejected');
  const del = W.deleteSlot('marquis', '1');
  ok(del.ok === true && !store.has('bannon_godwithin_v2:marquis:slot1'), 'deleteSlot removes the key');
  ok(W.listSlots('marquis').length === 3, 'index updated after delete');
  ok(W.deleteSlot('marquis', '1').ok === false, 'deleting an empty slot fails cleanly');
  ok(W.readSlot('marquis', '5').ok === false, 'reading an empty slot fails cleanly');

  // ── 5. per-character isolation ───────────────────────────────────────────────────────────
  console.log('5. per-character isolation');
  W.setActiveChar('Stone Core', { autosave: false });
  lifeState.me = 'Stone Core';
  W.saveSlot('stone_core', '0');
  const chars = W.listCharacters();
  ok(chars.length === 2, 'two characters in the index', chars.map((c) => c.charId));
  const stoneDoc = JSON.parse(store.get('bannon_godwithin_v2:stone_core:slot0'));
  ok(stoneDoc.header.charName === 'Stone Core', 'stone_core slot 0 is Stone Core');
  const marqDoc = JSON.parse(store.get('bannon_godwithin_v2:marquis:slot0'));
  ok(marqDoc.header.charName === 'Marquis', 'marquis slot 0 untouched by the Stone Core save');
  lifeState.me = 'Marquis';
  W.setActiveChar('Marquis', { autosave: false });

  // ── 6. legacy migration (PR #186 bannon_godwithin_v1 -> v2 slot 0) ───────────────────────
  console.log('6. legacy migration');
  store.set('bannon_godwithin_v1', JSON.stringify({ v: 1, gauge: 77, form: 'daemon', playthroughs: 1, symbols: ['s1-1'], gauntlet: { unlocked: 3, best: {}, clears: 2 }, houses: [], vehicle: 'car', contracts: [], daemonHeat: 4, camType: 'follow' }));
  // Marquis already has v2 saves, so migration refuses for him — use a fresh character.
  const mig1 = W.migrateLegacy('marquis');
  ok(mig1.ok === false && /already has v2/.test(mig1.reason), 'migration refuses when the character already has v2 saves', mig1);
  store.delete('bannon_godwithin_v2:migrated');
  const mig2 = W.migrateLegacy('wildebeest');
  ok(mig2.ok === true && mig2.slot === '0', 'legacy save migrates into a fresh character slot 0', mig2);
  const wDoc = JSON.parse(store.get('bannon_godwithin_v2:wildebeest:slot0'));
  ok(wDoc.changes['bannon_godwithin_v1'] === store.get('bannon_godwithin_v1'), 'migrated save carries the legacy key verbatim in its change table');
  const mig3 = W.migrateLegacy('wildebeest');
  ok(mig3.ok === false && /already migrated/.test(mig3.reason), 'migration runs once');
  ok(store.get('bannon_godwithin_v1') !== null, 'legacy key left in place (WE_DW still reads it)');

  // ── 7. storyline engine — Marquis, Life in Limbo, start to finish ────────────────────────
  console.log('7. storyline engine (Marquis)');
  const defs = W.questsFor('marquis');
  ok(defs.length === 1 && defs[0].id === 'mq_marquis_limbo', 'Marquis owns one seeded storyline');
  const wrong = W.startQuest('stone_core', 'mq_marquis_limbo');
  ok(wrong.ok === false, "Marquis's quest cannot start for Stone Core");
  const st = W.startQuest('marquis', 'mq_marquis_limbo');
  ok(st.ok === true && st.state.stage === 10 && st.state.status === 'active', 'quest starts at stage 10');
  ok(st.state.aliases.QuestGiver === 'Marquis' && st.state.aliases.Rival === 'Onyx', 'quest aliases bound (QuestGiver/Rival)');
  let objs = W.currentObjectives('marquis');
  ok(objs.length === 1 && objs[0].objective === 'reach_arena', 'current objective: reach the arena', objs);
  const adv1 = W.completeObjective('marquis', 'mq_marquis_limbo', 'reach_arena');
  ok(adv1.ok === true && adv1.advanced === true, 'completing the only objective auto-advances');
  ok(W.questState('marquis', 'mq_marquis_limbo').stage === 20, 'now at stage 20');
  const c1 = W.completeObjective('marquis', 'mq_marquis_limbo', 'talk_crew');
  ok(c1.ok === true && c1.progress === '1/3', 'counted objective tracks progress 1/3', c1.progress);
  W.completeObjective('marquis', 'mq_marquis_limbo', 'talk_crew');
  const c3 = W.completeObjective('marquis', 'mq_marquis_limbo', 'talk_crew');
  ok(c3.progress === undefined && c3.state.objectivesDone.includes('talk_crew'), 'counted objective completes at 3/3');
  // Stage 30 is gated on wins>=1; Marquis has 0 wins, so the advance must fail.
  const blocked = W.completeObjective('marquis', 'mq_marquis_limbo', 'ally_one');
  ok(blocked.ok === true && blocked.advanced === false, 'stage 30 gate blocks the advance (0 wins)', blocked.advance);
  ok(W.questState('marquis', 'mq_marquis_limbo').stage === 20, 'still at stage 20 while gated');
  uniState.fighters.Marquis.wins = 1;
  const unblocked = W.completeObjective('marquis', 'mq_marquis_limbo', 'ally_one');
  ok(unblocked.advanced === true && W.questState('marquis', 'mq_marquis_limbo').stage === 30, 'gate passes at 1 win -> stage 30');
  W.completeObjective('marquis', 'mq_marquis_limbo', 'first_win');
  ok(W.questState('marquis', 'mq_marquis_limbo').stage === 40, 'stage 40 (the choice)');
  objs = W.currentObjectives('marquis');
  ok(objs.some((o) => o.choice && o.choices.length === 3), 'stage 40 offers the 3-way branch (claim/burn/reject)');
  const ch = W.choose('marquis', 'mq_marquis_limbo', 'reject');
  ok(ch.ok === true && ch.choice.id === 'reject', 'chose REJECT the premise');
  const qs40 = W.questState('marquis', 'mq_marquis_limbo');
  ok(qs40.stage === 50 && qs40.choices.length === 1 && qs40.choices[0].choice === 'reject', 'choice recorded, advanced to stage 50', qs40.choices);
  W.completeObjective('marquis', 'mq_marquis_limbo', 'the_drop');
  ok(W.questState('marquis', 'mq_marquis_limbo').stage === 60, 'stage 60 (the finale)');
  ok(W.questState('marquis', 'mq_marquis_limbo').status === 'active', 'arriving at the finale does NOT complete the quest (the final objective still has to be done)');
  const fin = W.completeObjective('marquis', 'mq_marquis_limbo', 'beat_onyx');
  const qf = W.questState('marquis', 'mq_marquis_limbo');
  ok(qf.status === 'complete' && fin.completed === true, 'quest completes when the final objective is done');
  ok(xpGranted === 500, 'quest completion grants 500 XP via RPG', xpGranted);
  const prog = W.storylineProgress('marquis');
  ok(prog.quests === 1 && prog.complete === 1 && prog.percent === 100, 'storyline progress 100%', prog);
  const j = W.journal('marquis');
  ok(j.length >= 6 && j.some((e) => e.choice && /reject/i.test(e.text)), 'journal records stages + the choice', j.map((e) => e.stage + ':' + (e.choice ? 'CHOICE' : 'log')));
  // Quest state persists through a save/load round-trip.
  W.saveSlot('marquis', '2');
  const savedQ = JSON.parse(store.get('bannon_godwithin_v2:marquis:slot2'));
  ok(savedQ.quests['mq_marquis_limbo'].status === 'complete', 'save doc carries the completed quest');
  ok(savedQ.quests['mq_marquis_limbo'].choices[0].choice === 'reject', 'save doc carries the branch choice');

  // ── 8. gates ─────────────────────────────────────────────────────────────────────────────
  console.log('8. gates');
  const g1 = W.checkGate('marquis', { type: 'stat', stat: 'technique', min: 60 });
  ok(g1.met === false && g1.value === 55, 'technique gate: 55 < 60 fails', g1);
  const g2 = W.checkGate('marquis', { type: 'stat', stat: 'strength', min: 60 });
  ok(g2.met === true && g2.value === 70, 'strength gate: 70 >= 60 passes');
  const g3 = W.checkGate('marquis', { type: 'rivalry', with: 'Stone Core', min: 10 });
  ok(g3.met === true && g3.value === 12, 'rivalry gate: heat 12 >= 10 passes', g3);
  const g4 = W.checkGate('marquis', { type: 'nonsense', min: 1 });
  ok(g4.met === false, 'unknown gate type fails closed');
  const g5 = W.checkGate('marquis', { type: 'quest', questId: 'mq_marquis_limbo', status: 'complete' });
  ok(g5.met === true, 'quest gate: completed quest passes');
  const g6 = W.checkGate('marquis', { type: 'stat', stat: 'charisma', min: 99 });
  ok(g6.met === true && g6.skipped === true, 'gate with no data source is skipped (cannot block)', g6);

  // ── 9. the engine is character-agnostic (any roster member can own a storyline) ──────────
  console.log('9. character-agnostic engine');
  const reg = W.registerQuest({ id: 'sq_vato_test', charId: 'vato', title: 'Test', type: 'side',
    stages: [{ index: 10, objectives: [{ id: 'o1', text: 'Do the thing' }] },
             { index: 20, completesQuest: true, objectives: [{ id: 'o2', text: 'Finish it' }] }] });
  ok(reg.ok === true, 'registerQuest accepts a new quest for any character');
  ok(W.registerQuest({ id: 'bad' }).ok === false, 'registerQuest rejects a def with no stages');
  ok(W.questsFor('vato').length === 1, 'vato now owns a storyline');
  const vst = W.startQuest('vato', 'sq_vato_test');
  ok(vst.ok === true && vst.state.stage === 10, 'a non-seeded character can start their storyline');

  // ── 10. brick defs agree with storylines.json ────────────────────────────────────────────
  console.log('10. brick defs vs storylines.json');
  const inline = W.data.questDefs;
  ok(inline.length === STORYLINES.quests.length, 'same quest count in brick and JSON (' + inline.length + ')');
  let agree = true;
  for (const q of STORYLINES.quests) {
    const b = inline.find((x) => x.id === q.id);
    if (!b || b.charId !== q.charId) { agree = false; break; }
    const js = q.stages.map((s) => s.index).join(',');
    const bs = b.stages.map((s) => s.index).join(',');
    if (js !== bs) { agree = false; break; }
    // Objectives + choices agree too.
    for (const s of q.stages) {
      const bsd = b.stages.find((x) => x.index === s.index);
      const jo = (s.objectives || []).map((o) => o.id).join(',');
      const bo = (bsd.objectives || []).map((o) => o.id).join(',');
      if (jo !== bo) { agree = false; break; }
      const jc = (s.choices || []).map((c) => c.id).join(',');
      const bc = (bsd.choices || []).map((c) => c.id).join(',');
      if (jc !== bc) { agree = false; break; }
    }
    if (!agree) break;
  }
  ok(agree, 'brick inline defs match storylines.json on ids, charIds, stage indexes, objectives, choices');
  ok(STORYLINES.quests.length === 5, '5 seeded storylines in the JSON');

  // ── 11. plugin-missing load ──────────────────────────────────────────────────────────────
  console.log('11. plugin-missing load');
  W.saveSlot('marquis', '3');
  delete ctx.BANNON_RPG; // RPG was present at save time; now it is gone.
  const miss = W.loadSlot('marquis', '3', { reload: false });
  ok(miss.ok === false && miss.missing && miss.missing.includes('BANNON_RPG'), 'load refuses when a save-time brick is missing', miss.missing);
  const forced = W.loadSlot('marquis', '3', { reload: false, force: true });
  ok(forced.ok === true, 'force load works past the missing-brick warning');
  ctx.BANNON_RPG = { VERSION: '1.0.0', level: () => 3, get: () => ({ level: 3, xp: 1200 }), grantXP: (n, x) => { xpGranted += x; } };

  // ── 12. autosave on roam stop + panel + status ───────────────────────────────────────────
  console.log('12. wraps + panel + status');
  store.delete('bannon_godwithin_v2:marquis:slotauto');
  ctx.BANNON_GODWITHIN.start();
  ok(gwCalls.includes('start'), 'wrapped start calls through');
  ctx.BANNON_GODWITHIN.stop();
  ok(gwCalls.includes('stop'), 'wrapped stop calls through');
  ok(store.has('bannon_godwithin_v2:marquis:slotauto'), 'roam stop autosaves (auto slot)');
  ok(W.togglePanel() === true, 'togglePanel opens without throwing (DOM stubbed)');
  const status = W.status();
  ok(status.version === '1.0.0' && status.format === 2 && status.quests === 6, 'status reports version + format + quest count (5 seeded + 1 registered)', status);
  ok(status.modules.life && status.modules.universe && status.modules.legacy && status.modules.godwithin, 'status reports module presence');
  ok(status.activeChar === 'marquis', 'status reports the active character');

  console.log('\n' + pass + ' passed, ' + fail + ' failed.');
  if (fail > 0) { console.log('failures: ' + failures.join(', ')); process.exit(1); }
  process.exit(0);
}

main().catch((e) => { console.error('HARNESS ERROR', e); process.exit(2); });
