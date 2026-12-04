// gen-data.cjs — generate the v1.1.0 data JSON extensions from the brick's own tables.
// Loads the brick in a vm sandbox (minimal stubs), reads W.data + accessors, and merges
// the v1.1.0 tables into data/we-v180.json + data/devilwithin.json, and writes
// data/we-v180-moves.json. Run from ~/workspace/bannon-godwithin-expand/we-dw/.
// Usage: node gen-data.cjs
const fs = require('fs');
const path = require('path');
const vm = require('vm');

const DIR = __dirname;
const BRICK = fs.readFileSync(path.join(DIR, 'brick', 'BANNON_GODWITHIN_WE_DW.js'), 'utf8');

const store = new Map();
const ctx = { console, setInterval, clearInterval, setTimeout, clearTimeout };
ctx.window = ctx;
ctx.localStorage = {
  getItem: (k) => (store.has(k) ? store.get(k) : null),
  setItem: (k, v) => store.set(k, String(v)),
  removeItem: (k) => store.delete(k),
};
ctx.addEvent = () => {};
ctx.document = { getElementById: () => null, createElement: () => ({ style: {}, addEventListener() {}, querySelectorAll: () => [] }), body: { appendChild() {} } };
ctx.requestAnimationFrame = () => 0;
ctx.cancelAnimationFrame = () => {};
ctx.CAM_CFG = { mode: 'roam' };
ctx.CAREER_ME = 'BANNON';
ctx.fighters = [];
vm.createContext(ctx);
vm.runInContext(BRICK, ctx);
const W = ctx.BANNON_GODWITHIN_WE_DW;
console.log('brick v' + W.VERSION);

// ── we-v180.json ────────────────────────────────────────────────────────────────────────────
const wePath = path.join(DIR, 'data', 'we-v180.json');
const we = JSON.parse(fs.readFileSync(wePath, 'utf8'));
we.brick_version = '1.1.0';
we.locations = W.locations();
we.locations_note = '39 locations by ID from World.cs CIHOMEHEECL (lines 250-420). blocks/objects measured from the GIMNNPMAKNJ.cs builder cases; arenas are built by the ring builder (blocks: "ring"); Bus/Arcade are built outside the block function (blocks: null). lifeRole = nearest BANNON_LIFE place role; v1.8.0 roles (JUNCTION/SUBURBS/TRAILER_PARK) resolve when the world builder has them.';
we.block_model = W.data.blockModel;
we.contract_clauses = W.data.clauses;
we.contract_clauses_note = 'CORRECTED v1.1.0: 15 clauses, signed int ids, verbatim WE text (HJMNFNHBABO.cs KDDDGLMLBOJ lines 289-375). v1 had Incentive wrong, invented winLossOnlyPay, renamed Title Push, and missed No Creative Control (-1) + Win Bonus (3). Generation: length 4-48 weeks, pay rounded to 100, sign bonus rounded to 1,000.';
we.weapons = W.weapons();
we.weapons_note = 'From GDFKEAMIOAG.cs. Categories: melee/edged/explosive/food/ball/misc/medical/throwable. Food + medical restore health (medical restores health/spirit faster). BANNON_WEAPONS.db covers the 10 ring weapons; this is the world catalog.';
we.furniture = W.furniture();
we.gestures = W.gestures();
we.gestures_note = '150+ gestures from BAMPCDDGJDM.cs, grouped: taunt/point/pose/respect/insult/prop/costume/emotion/conversation. "Curse" is the v1.8.0-new pointing gesture. Animation playback is the engine\'s animation system.';
we.headline_families = W.headlineFamilies();
we.headlines = W.data.headlines;
we.dialogue_categories = W.dialogueCategories();
we.screens = W.screens();
we.match_types = W.matchTypes();
we.options = W.options();
we.card_structure = W.cardStructure();
we.guide = W.data.guide;
we.camera = { modes: W.camModes(), focal: 'hips-anchored (BLNKDHIGFAN.cs line 1276)', pushOut: '+25% distance as it gets closer (line 810)', cornerCam: 'mode 7 — nearest of 4 ceiling-corner positions, ceiling x0.9; arena +/-58 h14, Junction +/-50 h50', photoMode: 'PGJOAKANLCN(charId, costume=2, side=1, scale=0.75) — Photo BG + Photo Overlay, 170/190 deg facing, BG z=750xscale, overlay z=-500xscale', randomAngle: 'added Nov 2025' };
we.federations = W.federations();
we.weight_classes = W.weightClasses();
we.title_types = W.titleTypes();
we.audio_cues = W.data.sfx;
we.audio_note = 'Cue table from CHLPMKEGJBJ.cs. The engine has no general SFX API — sfx() routes to BANNON_FX where a matching effect exists (pyro/smoke) and logs otherwise. Full audio playback is engine-side.';
we.particles = W.data.particles;
we.hazards = W.hazards();
we.moves_v180 = W.movesV180();
we.moves_v180_note = 'The 6 v1.8.0 moves PR #140\'s moves.json is missing. Full addendum: assets/data/godwithin/we-v180-moves.json. Changelog rule: "To end with a specific move, set it as your front special with a special ripcord from the rear."';
we.body_parts = W.bodyParts();
we.costume_rules = W.costumeRules();
we.door_costs = W.data.doorCosts;
we.roam_rules_v110 = {
  curtain: 'AMBER clock = show in progress, not your match — may interfere, face consequences. GREEN clock = expected through the curtain. Missing the window damages reputation/relationships/earnings unless on guaranteed money.',
  sleep: 'Wake 8am; sleep by midnight or lose restore hours; max restore proportional to stamina; sleep anywhere but rough << bed; time passes quicker asleep; hard to sleep full of energy; 5am forced sleep.',
  spirit: 'Yellow SPIRIT meter carried into matches; good spirits -> adrenaline rush (powers enhanced); low spirit -> nervous breakdown (irrationally violent).',
  money: 'Auto-charge consumption/store takes; door costs for hotels/trains; gyms/bars may refuse without good credit; cash on the floor. Weekly expenses scale with bank balance/worth.',
  meetings: 'Agreeing improves Attitude + relationships; bothering lowers Attitude.',
  career: 'Weekly assigned match to win. Hall of Fame judges longevity, wealth, win rates, physical prowess.',
  source: 'Manual.txt lines 222-400'
};
we.actor_slots = { max: 8, note: 'Bannon default — the engine fighter cap governs in practice. "Found inactive slot at P" / "No room to add new player!" (NJBJIIIACEP.cs). Interference agendas: interest in the match / no agenda / help the weaker opponent.' };
fs.writeFileSync(wePath, JSON.stringify(we, null, 2) + '\n');
console.log('we-v180.json written:', Object.keys(we).length, 'top-level keys');

// ── devilwithin.json ────────────────────────────────────────────────────────────────────────
const dwPath = path.join(DIR, 'data', 'devilwithin.json');
const dw = JSON.parse(fs.readFileSync(dwPath, 'utf8'));
dw.brick_version = '1.1.0';
dw.boss_profiles = W.data.bosses;
dw.variants = W.data.variants;
dw.difficulty_scaling = W.data.difficulty;
dw.difficulty_note = 'Bannon defaults (the FAQ does not publish per-difficulty HP/damage numbers): Easy 0.75x, Medium 1x, Hard 1.25x, Very Hard 1.5x HP + damage.';
dw.model_seam = W.data.modelSeam;
dw.model_seam_note = 'The clean swap seam for the real Tekken 5 models (D-10): every mob + boss mapped to its internal name, char-profile index and texture offset. setModelOverride(id, modelRef) swaps a stand-in for a real model without touching the gauntlet. Real models still need Mars\'s Tekken 5 USA (SLUS-21059) ISO.';
dw.rank_thresholds = { note: 'Bannon defaults from FAQ guidance (the FAQ does not publish per-stage S standards): S time + 100% KO is possible; Hellfire Blast spam builds cheap combos on stage 1/2/3/5 bosses; kill in Devil form for 2x Force; S needs a deathless clear. See rankThresholds(stage, difficulty).', stage1_medium: W.rankThresholds(1, 'Medium') };
dw.soul_sphere = { components: 'core (100 HP) + 4 crystals (100 HP each) + 2 satellites (100 HP each) + barrier', rule: 'Destroy the 4 crystals to drop the barrier, then the core is hittable. The stage clears when the core is destroyed.', note: 'Stage 4 — Devil Within has no boss4; the arena itself is the boss.' };
dw.stage5_two_phase = { phase1: 'Ogre (boss3)', phase2: 'True Ogre (boss5)', transition: 'METAMO — when Ogre falls, True Ogre rises with a fresh HP bar + transform pushback.', note: 'The stage does not clear after phase 1.' };
dw.clear_rewards = { rewards: ['Stage Select unlocked', '1,000,000 gold', 'Devil Jin playable in roam', 'Cathedral arena', 'Final Stage arena', 'Final Stage 2 arena'], permanent_devil: 'Beat on Medium, then hold L2+Select+R3 on New Game / Stage Select: Devil Jin with NO health or gauge drain, 1.5x damage, NO 2x Force, cannot revert.' };
dw.checkpoints = { rule: 'A checkpoint is recorded on each sub-area clear; retry resumes there instead of restarting the stage. Each retry drops one overall rank.', save_rooms: 'Save rooms (walk to the circle device) — disabled in Stage Select mode.' };
dw.symbol_exchange = { rule: 'Each Evil Symbol exchanges for one expensive Tekken 5 customization item (the character/item/costume in evil_symbols) + 5,000 gold in Bannon.', count: 40 };
fs.writeFileSync(dwPath, JSON.stringify(dw, null, 2) + '\n');
console.log('devilwithin.json written:', Object.keys(dw).length, 'top-level keys');

// ── we-v180-moves.json (new) ────────────────────────────────────────────────────────────────
const moves = {
  source: 'Wrestling Empire v1.8.0 (MDickie) — MBLIOKEDHHB.cs. Study/teardown only: this JSON records FACTS (move IDs, names, positions) for Bannon\'s original move system.',
  version: '1.8.0',
  brick_version: '1.1.0',
  note: 'The 6 v1.8.0 moves PR #140\'s assets/data/we/moves.json is missing (checked 2026-11-20: it HAS the Nov 2024 additions — Alabama Drop/Slam, Block Buster, Wheelbarrows, Dead Head, Head Snap — but NOT these six).',
  ripcord_rule: 'Changelog: "To end with a specific move, set it as your front special with a special ripcord from the rear."',
  moves: W.movesV180()
};
fs.writeFileSync(path.join(DIR, 'data', 'we-v180-moves.json'), JSON.stringify(moves, null, 2) + '\n');
console.log('we-v180-moves.json written: 6 moves');
console.log('DONE');
process.exit(0);
