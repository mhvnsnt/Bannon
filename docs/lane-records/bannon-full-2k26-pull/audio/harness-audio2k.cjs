/* Node harness for BANNON_AUDIO_2K26.js — runs the module in a vm sandbox
   with stubbed engine (registerHit/crowdReaction/declareWinner/Crowd/
   gameState/jukebox) + a stub Audio element, and asserts the wiring. */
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
const sandbox = {
  console, Math, JSON, Date, setInterval, clearInterval, setTimeout, clearTimeout,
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
  const code = fs.readFileSync(path.join(__dirname, 'repo-files/src/modules/BANNON_AUDIO_2K26.js'), 'utf8');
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
  check('big pop played on 0.9', playLog.some((u) => u.includes('pop_big')));
  check('played.pops == 1', NS.stats().played.pops === 1);
  sandbox.crowdReaction(0.2); // below threshold
  check('tiny reaction plays no pop', NS.stats().played.pops === 1);

  // --- winner ---
  sandbox.declareWinner({ name: 'Bannon' });
  check('base declareWinner still called (chain)', baseDWCalls === 1);
  check('winner pop played', NS.stats().played.pops === 2);
  await sleep(700); // heat smooths toward the target over ticks (150ms)
  check('heat pinned to 1 on win', NS.heat() >= 0.9, 'heat=' + NS.heat().toFixed(2));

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
