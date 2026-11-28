/* Node harness for BANNON_AUDIO_2K26.js v7-v6base — runs the module in a vm sandbox
   with stubbed engine (registerHit/crowdReaction/declareWinner/Crowd/
   gameState/jukebox) + a stub Audio element, and asserts the wiring.
   v4 additions (v3 checks + 28 comm): commentary stingers + cooldown, ring bell, superstar VO on
   entrances, chant beds at high heat, huge pop tier, 20 themes.
   Math.random is stubbed deterministic (0.5) so the 30% chant-pop and 25%
   heavy-hit comm branches stay off unless a test wants them. */
'use strict';
const fs = require('fs');
const path = require('path');
const vm = require('vm');

const sleep = (ms) => new Promise((r) => setTimeout(r, ms));
let failures = 0;
function check(name, cond, extra) {
  console.log((cond ? 'PASS' : 'FAIL') + ' ' + name + (extra !== undefined ? ' — ' + extra : ''));
  if (!cond) failures++;
}

// ---- stub Audio ----
const playLog = [];
class StubAudio {
  constructor() {
    this._src = ''; this.volume = 0; this.loop = false; this.preload = '';
    this.playbackRate = 1; this.currentTime = 0; this.paused = true;
    this._listeners = {};
  }
  set src(v) { this._src = v; }
  get src() { return this._src; }
  play() { this.paused = false; playLog.push(this._src); return Promise.resolve(); }
  pause() { this.paused = true; }
  addEventListener(ev, fn) { (this._listeners[ev] = this._listeners[ev] || []).push(fn); }
}

// ---- sandbox ----
const listeners = {};
const detMath = Object.create(Math);
detMath.random = () => 0.5;
const sandbox = {
  console, Math: detMath, JSON, Date, setInterval, clearInterval, setTimeout, clearTimeout,
  Audio: StubAudio,
  localStorage: { _m: {}, getItem(k) { return this._m[k] ?? null; }, setItem(k, v) { this._m[k] = String(v); } },
  gameState: 'menu',
  __crowdHype: 0,
  Crowd: { momentum: 50 },
};
sandbox.window = sandbox;
sandbox.window.addEventListener = (ev, fn) => { (listeners[ev] = listeners[ev] || []).push(fn); };

// engine stubs (pre-module, as in the real engine)
let baseRHCalls = 0, baseCRCalls = 0, baseDWCalls = 0;
sandbox.registerHit = function (attacker, move) {
  baseRHCalls++;
  if (move && move.connects) attacker.hitConnected = true; // whiffs never set it
};
sandbox.crowdReaction = function (i) { baseCRCalls++; sandbox.__crowdHype = Math.max(sandbox.__crowdHype, i); };
sandbox.declareWinner = function (w) { baseDWCalls++; };

// fake jukebox (arrives AFTER the module, like the real one)
const jbTracks = [
  { id: 'bannon_theme', name: 'BANNON Theme', url: 'assets/audio/bannon_theme.m4a', cat: ['entrance', 'menu'], artist: 'M' },
  { id: 'sickness', name: 'Sickness', url: 'assets/audio/sickness.mp3', cat: ['entrance'], artist: 'M' },
];
const jbCfg = { entrance: { BANNON: 'bannon_theme' } };
sandbox.BANNON_JUKEBOX = {
  DEFAULT_TRACKS: jbTracks,
  cfg: () => jbCfg,
  pool: (cat) => jbTracks.filter((t) => t.cat.includes(cat)),
  trackById: (id) => jbTracks.find((t) => t.id === id) || null,
  entrance: function (k) { this._entranceCalls = (this._entranceCalls || 0) + 1; return Promise.resolve('bannon_theme'); },
  assignEntrance: (k, id) => { jbCfg.entrance[k] = id; },
};

async function main() {
  const code = fs.readFileSync(path.join(__dirname, 'repo-files-v7-v6base/src/modules/BANNON_AUDIO_2K26.js'), 'utf8');
  vm.createContext(sandbox);
  vm.runInContext(code, sandbox);
  const NS = sandbox.BANNON_AUDIO_2K26;
  check('module loads and exposes NS', !!NS && typeof NS.stats === 'function');
  check('registerHit wrapped (chain flag)', sandbox.registerHit.__audio2k === 1);
  check('crowdReaction wrapped (chain flag)', sandbox.crowdReaction.__audio2k === 1);
  check('declareWinner wrapped (chain flag)', sandbox.declareWinner.__audio2k === 1);

  // unlock via the captured gesture listener
  check('gesture listeners registered', (listeners.pointerdown || []).length >= 1);
  listeners.pointerdown.forEach((fn) => fn());
  check('unlocked after gesture', NS.stats().unlocked === true);

  // --- hits ---
  const att = { hitConnected: false };
  sandbox.registerHit(att, { power: 85, cat: 'STRIKE', connects: true });
  check('base registerHit still called (chain)', baseRHCalls === 1);
  check('heavy hit played', playLog.some((u) => u.includes('hit_heavy')), playLog.join(','));
  check('played.hits == 1', NS.stats().played.hits === 1);
  const att2 = { hitConnected: false };
  sandbox.registerHit(att2, { power: 85, cat: 'STRIKE', connects: false }); // whiff
  check('whiff plays no hit', NS.stats().played.hits === 1);
  const att3 = { hitConnected: false };
  sandbox.registerHit(att3, { power: 20, cat: 'STRIKE', connects: true });
  check('light hit played', playLog.some((u) => u.includes('hit_light')));

  // --- pops ---
  sandbox.crowdReaction(0.9);
  check('base crowdReaction still called (chain)', baseCRCalls === 1);
  const hasHuge = !!NS._clips.pop_huge;
  check(hasHuge ? 'huge pop played on 0.9 (v2 tier)' : 'big pop played on 0.9',
    playLog.some((u) => u.includes('pop_4') || u.includes('pop_5') || (!hasHuge && u.includes('pop_big'))));
  check('played.pops == 1', NS.stats().played.pops === 1);
  sandbox.crowdReaction(0.2); // below threshold
  check('tiny reaction plays no pop', NS.stats().played.pops === 1);

  // --- v2: commentary on finisher + cooldown ---
  const nComm = NS._clips.comm.length;
  if (nComm > 0) {
    const attF = { hitConnected: false };
    sandbox.registerHit(attF, { power: 95, cat: 'FINISHER', connects: true });
    check('finisher connect plays a commentary line',
      playLog.some((u) => u.includes('comm_')), 'comm=' + nComm);
    check('played.comm == 1', NS.stats().played.comm === 1);
    const attF2 = { hitConnected: false };
    sandbox.registerHit(attF2, { power: 95, cat: 'FINISHER', connects: true });
    check('commentary cooldown blocks immediate repeat', NS.stats().played.comm === 1);
  } else {
    check('commentary table empty (no lines picked)', true, 'comm=0 — skipped');
  }

  // --- winner (v2: bell + comm + pop) ---
  sandbox.declareWinner({ name: 'Bannon' });
  check('base declareWinner still called (chain)', baseDWCalls === 1);
  check('winner pop played', NS.stats().played.pops === 2);
  if (NS._clips.bell) {
    check('winner bell played', playLog.some((u) => u.includes('bell_')));
    check('played.bell == 1', NS.stats().played.bell === 1);
  } else {
    check('no bell in this pull (clip absent, degrades to silence)', NS.stats().played.bell === 0);
  }
  // v4: poll for convergence instead of a fixed 700ms sleep — under heavy
  // sandbox load the 150ms tick interval stretches, so a fixed sleep is
  // timing-fragile (0.87 after 700ms twice). The behavior under test is
  // "heat pins to 1 after a win", which a 3s poll proves robustly.
  let heat1 = NS.heat();
  for (let i = 0; i < 15 && heat1 < 0.9; i++) { await sleep(200); heat1 = NS.heat(); }
  check('heat pinned to 1 on win', heat1 >= 0.9, 'heat=' + heat1.toFixed(2));

  // --- beds: fight state, heat 0 -> quiet bed audible ---
  sandbox.gameState = 'fight';
  sandbox.__crowdHype = 0; sandbox.Crowd.momentum = 50;
  await sleep(1200);
  const bedPlays = playLog.filter((u) => u.includes('bed_'));
  check('beds start in fight state', bedPlays.length > 0, bedPlays.join(','));
  check('no clip errors recorded', NS.stats().failed.length === 0);

  // --- heat: hype 0.9 -> loud bed takes over ---
  sandbox.__crowdHype = 0.95;
  await sleep(1200);
  check('heat rises with hype', NS.heat() > 0.5, 'heat=' + NS.heat().toFixed(2));
  check('loud bed playing at high heat', playLog.some((u) => u.includes('bed_loud')));
  // v2: chant beds layer in at high heat
  if (NS._clips.chant_bed.length > 0) {
    check('chant bed playing at high heat', playLog.some((u) => u.includes('chant_bed')),
      NS._clips.chant_bed.join(','));
    check('played.chants >= 1', NS.stats().played.chants >= 1);
  } else {
    check('chant bed table empty (no chants picked)', true, 'chant_bed=0 — skipped');
  }

  // --- jukebox attach (500ms poll) ---
  await sleep(800);
  const jb = sandbox.BANNON_JUKEBOX;
  check('jukebox hook installed', NS.stats().hooks.jukebox === true);
  const nThemes = NS._themes.length;
  check('themes registered == THEMES table', NS.stats().themesRegistered === nThemes,
    nThemes + ' themes');
  check('jukebox DEFAULT_TRACKS grew by theme count',
    jb.DEFAULT_TRACKS.length === 2 + nThemes);
  if (nThemes > 0) {
    check('theme in entrance pool', jb.pool('entrance').some((t) => t.id === NS._themes[0].id));
    check('theme in victory pool', jb.pool('victory').some((t) => t.id === NS._themes[0].id));
  }
  check('playEntrance added to jukebox', typeof jb.playEntrance === 'function');
  check('entranceFor added to jukebox', typeof jb.entranceFor === 'function');
  check('entranceFor returns assigned track', jb.entranceFor('BANNON') === 'bannon_theme');
  check('entranceFor falls back to pool', jb.entranceFor('UNKNOWN_CHAR') === 'bannon_theme');
  await jb.playEntrance('BANNON');
  check('playEntrance routes to entrance()', jb._entranceCalls >= 1);
  // v2: VO line plays on entrance
  if (NS._clips.vo.length > 0) {
    check('VO line played on entrance', playLog.some((u) => u.includes('/vo_')));
    check('played.vo == 1', NS.stats().played.vo === 1);
  } else {
    check('VO table empty (no VO picked)', true, 'vo=0 — skipped');
  }
  // v2: theme table grew (v1 10 + v2 5 + v3 5)
  check('theme table holds 40 themes', NS._themes.length === 40, NS._themes.length + ' themes');

  // --- volume / enable ---
  NS.setVolume(0.5);
  check('setVolume persists', NS.stats().volume === 0.5);
  NS.setEnabled(false);
  check('setEnabled(false)', NS.stats().enabled === false);
  NS.setEnabled(true);

  console.log(failures === 0 ? '\nALL HARNESS CHECKS PASSED' : `\n${failures} CHECK(S) FAILED`);
  process.exit(failures === 0 ? 0 : 1);
}
main().catch((e) => { console.error('HARNESS ERROR', e); process.exit(2); });
