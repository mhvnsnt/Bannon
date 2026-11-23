#!/usr/bin/env node
/* creator_truth.cjs — truth harness for the BANNON_CREATOR brick.
   Runs the brick in a vm sandbox with stubbed engine deps and checks:
     (1) brick loads, API surface complete
     (2) validate() accepts the sample def + blankDef, rejects bad defs
     (3) applyDef() on the sample def drives the right engine calls
     (4) catalogs match the real repo files (2K26 ring-kit GLBs, 2K19 sets)
     (5) sample def validates against the JSON schema (enum cross-check)
     (6) no WWE show-name branding strings anywhere in the brick/sample
     (7) brick present exactly once + byte-identical in both engine files
   Usage: node creator_truth.cjs [repo-root]   (default: cwd)
   Exit 0 = all checks pass. */
const fs = require('fs');
const path = require('path');
const vm = require('vm');

const ROOT = process.argv[2] || process.cwd();
const BRICK = path.join(ROOT, 'tools', 'creator', 'BANNON_CREATOR.html');
const DIST = path.join(ROOT, 'BANNON_v150.html');
const SRC = path.join(ROOT, 'BANNON_v150.src.html');
const SCHEMA = path.join(ROOT, 'data', 'show-arena', 'bannon_show_arena_schema.json');
const SAMPLE = path.join(ROOT, 'data', 'show-arena', 'bannon_creator_sample.showarena.json');

let pass = 0, fail = 0; const fails = [];
function check(name, ok, extra) {
  if (ok) { pass++; console.log('  PASS  ' + name); }
  else { fail++; fails.push(name); console.log('  FAIL  ' + name + (extra ? ' — ' + extra : '')); }
}

/* ---------- read files ---------- */
const brickHtml = fs.readFileSync(BRICK, 'utf8');
const script = brickHtml.replace(/^[\s\S]*?<script>/, '').replace(/<\/script>[\s\S]*$/, '');
const schema = JSON.parse(fs.readFileSync(SCHEMA, 'utf8'));
const sample = JSON.parse(fs.readFileSync(SAMPLE, 'utf8'));

/* ---------- stub engine ---------- */
const calls = [];
function rec(name) { return function () { calls.push([name, Array.prototype.slice.call(arguments)]); }; }
const lsStore = {};
const localStorage = {
  getItem: (k) => (k in lsStore ? lsStore[k] : null),
  setItem: (k, v) => { lsStore[k] = String(v); },
  removeItem: (k) => { delete lsStore[k]; },
};
function ctxStub() {
  return {
    fillStyle: '', strokeStyle: '', font: '', textAlign: '', textBaseline: '',
    shadowColor: '', shadowBlur: 0, globalAlpha: 1, lineWidth: 1,
    fillRect: () => {}, strokeRect: () => {}, clearRect: () => {}, fillText: () => {},
    strokeText: () => {}, beginPath: () => {}, moveTo: () => {}, lineTo: () => {},
    closePath: () => {}, fill: () => {}, stroke: () => {}, save: () => {}, restore: () => {},
    translate: () => {}, rotate: () => {}, scale: () => {}, clip: () => {},
    arc: () => {}, ellipse: () => {}, roundRect: () => {}, drawImage: () => {},
    setLineDash: () => {}, createLinearGradient: () => ({ addColorStop: () => {} }),
    createRadialGradient: () => ({ addColorStop: () => {} }),
    measureText: () => ({ width: 100 }),
  };
}
function elStub(tag) {
  const el = {
    tagName: (tag || 'div').toUpperCase(), style: {}, className: '', id: '',
    textContent: '', innerHTML: '', value: '', checked: false, type: '',
    children: [], parentNode: null, dataset: {},
    appendChild(c) { c.parentNode = el; el.children.push(c); return c; },
    removeChild(c) { const i = el.children.indexOf(c); if (i >= 0) el.children.splice(i, 1); return c; },
    remove() { if (el.parentNode) el.parentNode.removeChild(el); },
    addEventListener: () => {}, removeEventListener: () => {},
    setAttribute: () => {}, getAttribute: () => null, click: () => {},
    querySelector: () => null, querySelectorAll: () => [],
    getBoundingClientRect: () => ({ width: 100, height: 100, top: 0, left: 0 }),
  };
  if (tag === 'canvas') { el.width = 512; el.height = 512; el.getContext = () => ctxStub(); }
  if (tag === 'input') { el.files = []; }
  return el;
}
const bodyStub = elStub('body');
const documentStub = {
  createElement: elStub,
  getElementById: () => null,
  querySelector: () => null, querySelectorAll: () => [],
  body: bodyStub,
  head: elStub('head'),
  addEventListener: () => {},
};
function groupStub(name) {
  return {
    name: name || '', visible: true, children: [], position: { x: 0, y: 0, z: 0, set() {} },
    rotation: { x: 0, y: 0, z: 0 }, scale: { x: 1, y: 1, z: 1, set() {} },
    add(c) { this.children.push(c); return this; }, remove(c) { const i = this.children.indexOf(c); if (i >= 0) this.children.splice(i, 1); return this; },
    traverse(fn) { fn(this); this.children.forEach((c) => c.traverse ? c.traverse(fn) : fn(c)); },
    clone() { return groupStub(name); },
  };
}
const THREE = {
  Group: function () { return groupStub('group'); },
  Mesh: function (g, m) { const o = groupStub('mesh'); o.geometry = g; o.material = m; o.isMesh = true; return o; },
  BoxGeometry: function () { return { type: 'BoxGeometry' }; },
  PlaneGeometry: function () { return { type: 'PlaneGeometry' }; },
  MeshStandardMaterial: function (o) { return Object.assign({ isMeshStandardMaterial: true, emissive: { set() {} }, color: { set() {} } }, o || {}); },
  CanvasTexture: function (c) { return { canvas: c, isCanvasTexture: true }; },
  Color: function (v) { return { value: v, set() {} }; },
  DoubleSide: 2, FrontSide: 0, BackSide: 1,
  RepeatWrapping: 1000, ClampToEdgeWrapping: 1001,
};
const canvasStub = elStub('canvas');
const ringAssembly = {
  setShow: rec('assembly.setShow'),
  setPromotion: rec('assembly.setPromotion'),
  applyBranding: rec('assembly.applyBranding'),
  applyColors: rec('assembly.applyColors'),
  apply: rec('assembly.apply'),
  resolveContext: () => ({ show: { id: 'creator_sample', name: 'SATURDAY NIGHT SHOWCASE', color1: '#ff7a1a', color2: '#111111' }, colors: { primary: '#ff7a1a', secondary: '#111111' } }),
  status: () => ({ show: 'creator_sample' }),
  RING_TABLE: {}, SHOWS: {},
  generators: {
    drawShowApron: () => canvasStub, drawShowScreen: () => canvasStub,
    drawRopeBraid: () => canvasStub, drawCoverArt: () => canvasStub,
    drawBarricadeStrip: () => canvasStub, drawShowCover: () => canvasStub,
    splitShowName: (n) => [n], fitFont: () => 48,
    shade: (c) => c, mix: (a) => a,
  },
};
const sandbox = {
  console, setTimeout: () => 0, clearTimeout: () => {}, setInterval: () => 0, clearInterval: () => {},
  requestAnimationFrame: () => 0,
  localStorage, document: documentStub, THREE,
  URL: { createObjectURL: () => 'blob:x', revokeObjectURL: () => {} },
  Blob: function () {}, FileReader: function () {},
  alert: () => {}, confirm: () => true, prompt: () => null,
  fetch: () => Promise.reject(new Error('no fetch in harness')),
  matchMedia: () => ({ matches: false, addEventListener: () => {} }),
  addEventListener: () => {}, removeEventListener: () => {},
  navigator: { userAgent: 'harness' },
  location: { href: 'http://localhost/', pathname: '/' },
  BANNON_MANAGERS: { register: rec('MANAGERS.register') },
  MANIFESTO: { register: rec('MANIFESTO.register') },
  BANNON_RING_2K: {
    setMode: rec('ring.setMode'), setApron: rec('ring.setApron'),
    setBarricade: rec('ring.setBarricade'), setPosts: rec('ring.setPosts'),
    status: () => ({ mode: '2k', apron: 'fabric', posts: 'classic', barricade: 'full_a' }),
    getParts: () => ({
      kitGroup: groupStub('kit'), ropeGroup: groupStub('ropes'),
      apronGroup: groupStub('apron'), postsGroup: groupStub('posts'),
      barricadeGroup: groupStub('barricade'), mat: groupStub('mat'),
      tron: groupStub('tron'), stairs: groupStub('stairs'),
      ropeInstances: [], screenMat: { map: null, emissiveMap: null, needsUpdate: false },
    }),
  },
  BANNON_RING_ASSEMBLY: ringAssembly,
  BANNON_CROWD_2K: {
    setDef: rec('crowd.setDef'), setCrowdMode: rec('crowd.setCrowdMode'),
    setQuality: rec('crowd.setQuality'), setHeat: rec('crowd.setHeat'),
    setBowlTransform: rec('crowd.setBowlTransform'), rebuild: rec('crowd.rebuild'),
    onArenaBuilt: rec('crowd.onArenaBuilt'),
    _debug: { defs: {}, profiles: {}, quality: 'medium' },
  },
  BANNON_ARENA_SYSTEMS: {
    setEnabled: rec('systems.setEnabled'), setLighting: rec('systems.setLighting'),
    setSeating: rec('systems.setSeating'), setPhysics: rec('systems.setPhysics'),
    status: () => ({ enabled: true, lighting: true }),
    _debug: { FLOOR_Y_2K: -1.097, FLOOR_Y_PROC: -0.85, CHAIR_SEAT: 0.39 },
  },
  BANNON_CREATE_SHOW_2K26: {
    blankShow: () => ({ id: '', name: '', brand: 'BUC', day: 'MONDAY', arenaKey: '', color1: '#ffffff', color2: '#000000' }),
    loadShows: () => [],
    saveShow: rec('show.saveShow'), deleteShow: rec('show.deleteShow'),
    runMatch: rec('show.runMatch'), applyShow: rec('show.applyShow'),
    rosterNames: () => ['BANNON', 'VIPER', 'STICK_UP', 'GOLEM', 'MAIME', 'FINXSSE'],
    titleList: () => ['BANNON Underground Championship'],
    trackList: () => ['bannon_theme'],
    arenaOptions: () => [{ key: 'BANNON_2K', name: 'BANNON UNDERGROUND' }],
  },
  BANNON_SHOWS: { SHOWS: [
    { id: 'bannon_nwc', name: 'MONDAY NIGHT NWC', brand: 'NWC', day: 'MONDAY', arenaKey: 'NWC_2K', color1: '#7a3ad0', color2: '#22ff88' },
  ] },
  BANNON_ARENA_2K: {
    PRESETS: {
      BUC: { name: 'BUC UNDERGROUND', accent: '#ff3b30', tron: '#ff3b30', barricade: '#111111', ramp: '#1a1a1a', screen: 'TRON', label: 'BUC', barricadeStyle: 'broadcast', venue: 'underground', logo: null, apron: null, titantron: null, floor: null, wall: null, ringSides: 4 },
      BANNON_2K: { name: 'BANNON UNDERGROUND', accent: '#ff7a1a', tron: '#ff7a1a', barricade: '#1a1a22', ramp: '#14100c', screen: 'TRON', label: 'BANNON', barricadeStyle: 'broadcast', venue: 'arena', logo: null, apron: null, titantron: null, floor: null, wall: null, ringSides: 4 },
    },
    ARENA_PRESETS: {},
    setArenaPreset: rec('arena.setArenaPreset'),
    applyArenaPreset: rec('arena.applyArenaPreset'),
  },
  BANNON_FX: { ceremony: rec('fx.ceremony'), stagePyro: rec('fx.stagePyro'), pyroBurst: rec('fx.pyroBurst'), smokePuff: rec('fx.smokePuff') },
  BANNON_IMAGES: { list: () => [], get: () => null, status: () => ({ count: 0 }) },
  BANNON_IMAGE_MANAGER: { open: rec('images.open') },
  BANNON_2K26_CREATION_EXT: {},
  BANNON_CREATE_ARENA_2K26: { PROFILES: [], status: () => ({}) },
  ARENA_PRESETS: {},
  buildArena: rec('buildArena'),
  startFight: rec('startFight'),
  /* mirrors the engine: setArenaPreset sets ARENA_PRESET and rebuilds */
  setArenaPreset: function (k) { calls.push(['setArenaPreset', [k]]); sandbox.ARENA_PRESET = k; sandbox.buildArena(); },
  ARENA_PRESET: 'BUC',
  MATCH_SETUP: { fighter1: 'BANNON', fighter2: 'VIPER' },
  BANNON_ACTIVE_SHOW: null,
  gameState: 'menu',
};
sandbox.window = sandbox;
sandbox.globalThis = sandbox;
vm.createContext(sandbox);

/* ---------- load the brick ---------- */
console.log('== 1. load + API ==');
let loadErr = null;
try { vm.runInContext(script, sandbox, { filename: 'BANNON_CREATOR.html' }); }
catch (e) { loadErr = e; }
check('brick loads without throwing', !loadErr, loadErr && loadErr.message);
const C = sandbox.BANNON_CREATOR;
check('window.BANNON_CREATOR exists', !!C);
if (!C) { console.log('\nFATAL: no API — aborting'); process.exit(1); }
check('version 1.0.0', C.version === '1.0.0', C.version);
const API = ['validate','blankDef','newCustomKey','registerShow','registerPreset','applyDef','applyDraft','play','firePyro','testPyro','open','close','exportJSON','importJSON','exportShowProfile','exportArenaProfile','saveDef','loadDef','deleteDef','listDefs','savedShows','bookShowById','applyRig','clearOverrides','status','setEnabled','PART_CATALOG','SETS_2K19','MOODS','BRANDS','GRAPHICS','VENUES','TEMPLATES','VENUE_SIZES','RING_SHAPES','BOOK_SHOWS','K2'];
API.forEach((f) => check('API.' + f, C[f] !== undefined));
check('MANIFESTO registered', calls.some((c) => c[0] === 'MANIFESTO.register'));

/* ---------- 2. validate() ---------- */
console.log('== 2. validate() ==');
const deep = (o) => JSON.parse(JSON.stringify(o));
const vSample = C.validate(sample);
check('sample def validates', vSample.ok, vSample.errors.join('; '));
const vBlank = C.validate(C.blankDef());
check('blankDef validates', vBlank.ok, vBlank.errors.join('; '));
check('blankDef id is the creator_new sentinel', C.blankDef().id === 'creator_new');
check('blankDef arena key is CRT_MY_ARENA', C.blankDef().arena.key === 'CRT_MY_ARENA');
check('blankDef arenaKey matches arena key', C.blankDef().show.arenaKey === C.blankDef().arena.key);
function expectReject(name, mutate) {
  const d = deep(sample); mutate(d);
  const v = C.validate(d);
  check('rejects ' + name, !v.ok, v.ok ? 'accepted!' : v.errors.slice(0, 2).join('; '));
}
expectReject('wrong format', (d) => { d.format = 'other.v9'; });
expectReject('id != show.id', (d) => { d.id = 'nope'; });
expectReject('arenaKey != arena.key', (d) => { d.show.arenaKey = 'OTHER'; });
expectReject('bad apron enum', (d) => { d.arena.parts.apron = 'velvet'; });
expectReject('bad posts enum', (d) => { d.arena.parts.posts = 'gold'; });
expectReject('bad barricade enum', (d) => { d.arena.parts.barricade = 'wood'; });
expectReject('bad titantron enum', (d) => { d.arena.parts.titantron = '3d'; });
expectReject('bad rig enum', (d) => { d.arena.lighting.rig = 'laser'; });
expectReject('bad crowd mode (kaykit)', (d) => { d.arena.crowd.mode = 'kaykit'; });
expectReject('bad crowd def', (d) => { d.arena.crowd.def = 'NXT'; });
expectReject('bad quality', (d) => { d.arena.crowd.quality = 'ultra'; });
expectReject('bad tables', (d) => { d.arena.announce.tables = 'triple'; });
expectReject('bad pyro', (d) => { d.arena.stage.pyro = 'NUCLEAR'; });
expectReject('bad set', (d) => { d.arena.stage.set = 'ECW'; });
expectReject('bad tronArt', (d) => { d.arena.stage.tronArt = 'video'; });
expectReject('bad ringShape', (d) => { d.arena.ringShape = 'octagon'; });
expectReject('bad template', (d) => { d.arena.template = 'HUGE'; });
expectReject('bad venue', (d) => { d.arena.venue = 'moon'; });
expectReject('bad venueSize', (d) => { d.arena.venueSize = 'TINY'; });
expectReject('bad mood', (d) => { d.arena.lighting.mood = 'disco'; });
expectReject('bad brand', (d) => { d.show.brand = 'WWE'; });
expectReject('bad graphics', (d) => { d.show.graphics = 'AEW'; });
expectReject('bad day', (d) => { d.show.day = 'FUNDAY'; });
expectReject('bad hex color', (d) => { d.arena.colors.accent = 'orange'; });
expectReject('bad hex _CM override', (d) => { d.arena.colors.rope = 'red'; });
expectReject('heat > 1', (d) => { d.arena.crowd.heat = 1.5; });
expectReject('heat < 0', (d) => { d.arena.crowd.heat = -0.1; });
expectReject('bowlScale 0', (d) => { d.arena.crowd.bowlScale = 0; });
expectReject('lightshow 10000', (d) => { d.arena.stage.lightshow = 10000; });
expectReject('lightshow -1', (d) => { d.arena.stage.lightshow = -1; });
expectReject('lightshow float', (d) => { d.arena.stage.lightshow = 1.5; });
expectReject('matchCount 9', (d) => { d.show.matchCount = 9; });
expectReject('empty show name', (d) => { d.show.name = ''; });
expectReject('empty arena key', (d) => { d.arena.key = ''; });
const vChaseMax = C.validate(Object.assign(deep(sample), { arena: Object.assign(deep(sample.arena), { stage: Object.assign(deep(sample.arena.stage), { lightshow: 9999 }) }) }));
check('lightshow 9999 accepted', vChaseMax.ok);
const vChaseNull = C.validate(Object.assign(deep(sample), { arena: Object.assign(deep(sample.arena), { stage: Object.assign(deep(sample.arena.stage), { lightshow: null }) }) }));
check('lightshow null accepted', vChaseNull.ok);
check('saveDef(sample) ok', C.saveDef(deep(sample)).ok === true);
check('listDefs contains creator_sample', C.listDefs().indexOf('creator_sample') >= 0);
check('loadDef round-trips', C.loadDef('creator_sample') && C.loadDef('creator_sample').arena.key === 'CRT_SHOWCASE');
C.deleteDef('creator_sample');
check('deleteDef removes it', C.listDefs().indexOf('creator_sample') < 0);
check('saveDef rejects invalid def', C.saveDef({ format: 'nope' }).ok === false);
check('newCustomKey slugifies', C.newCustomKey('My Cool Show!') === 'CRT_MY_COOL_SHOW', C.newCustomKey('My Cool Show!'));

/* ---------- 3. applyDef() drives the engine ---------- */
console.log('== 3. applyDef(sample) ==');
calls.length = 0;
let applyErr = null;
try { C.applyDef(sample); } catch (e) { applyErr = e; }
check('applyDef runs without throwing', !applyErr, applyErr && (applyErr.stack || applyErr.message));
function saw(name, val) {
  return calls.some((c) => c[0] === name && (val === undefined || JSON.stringify(c[1]).indexOf(JSON.stringify(val)) >= 0));
}
check('registers show (saveShow)', saw('show.saveShow'));
const preset = sandbox.ARENA_PRESETS.CRT_SHOWCASE;
check('registers preset CRT_SHOWCASE', !!preset);
check('preset name = SHOWCASE ARENA (Creator)', preset && preset.name === 'SHOWCASE ARENA (Creator)', preset && preset.name);
check('preset accent = 0xff7a1a', preset && preset.accent === 0xff7a1a, preset && preset.accent);
check('preset carries _creator metadata', preset && preset._creator && preset._creator.format === 'bannon.show-arena.v1');
check('preset venue = arena', preset && preset.venue === 'arena');
const map2k19 = sandbox.BANNON_ARENA_2K.PRESETS.CRT_SHOWCASE;
check('2K19 mapping registered', !!map2k19);
check('2K19 mapping has WM glbs', map2k19 && map2k19.glbs && ['arstadium00011', 'arentrance00105', 'arceilinglight00007'].every((g) => map2k19.glbs.indexOf(g) >= 0), map2k19 && JSON.stringify(map2k19.glbs));
check('2K19 mapping fog = 0.006', map2k19 && map2k19.fog === 0.006);
check('2K19 mapping flagged _creatorMapped', map2k19 && map2k19._creatorMapped === true);
check('vibe registered for CRT_SHOWCASE', sandbox.PROMO_VIBES && sandbox.PROMO_VIBES.CRT_SHOWCASE && sandbox.PROMO_VIBES.CRT_SHOWCASE.mood === 'arena');
check('setArenaPreset(CRT_SHOWCASE)', saw('setArenaPreset', 'CRT_SHOWCASE'));
check('ring.setApron(fabric)', saw('ring.setApron', 'fabric'));
check('ring.setPosts(classic)', saw('ring.setPosts', 'classic'));
check('ring.setBarricade(full_a)', saw('ring.setBarricade', 'full_a'));
check('assembly.setShow(creator_sample)', saw('assembly.setShow', 'creator_sample'));
check('crowd.setDef(WRESTLEMANIA)', saw('crowd.setDef', 'WRESTLEMANIA'));
check('crowd.setCrowdMode(2k)', saw('crowd.setCrowdMode', '2k'));
check('crowd.setQuality(medium)', saw('crowd.setQuality', 'medium'));
check('crowd.setHeat(0.85)', saw('crowd.setHeat', 0.85));
check('crowd.setBowlTransform(0.5)', saw('crowd.setBowlTransform', 0.5));
check('systems.setLighting(true) for 2k26 rig', saw('systems.setLighting', true));
check('buildArena called (via setArenaPreset)', saw('buildArena'));
check('ARENA_PRESET switched to CRT_SHOWCASE', sandbox.ARENA_PRESET === 'CRT_SHOWCASE');
check('active def id persisted', lsStore.bannon_creator_active === 'creator_sample');
check('show registered in BANNON_SHOWS.SHOWS', sandbox.BANNON_SHOWS.SHOWS.some((s) => s.id === 'creator_sample'));
check('BANNON_ACTIVE_SHOW set', sandbox.BANNON_ACTIVE_SHOW && sandbox.BANNON_ACTIVE_SHOW.id === 'creator_sample');
check('status().enabled', C.status().enabled === true);
check('status().activeArena = CRT_SHOWCASE', C.status().activeArena === 'CRT_SHOWCASE');
check('status().preset = CRT_SHOWCASE', C.status().preset === 'CRT_SHOWCASE');
check('status().rig = 2k26', C.status().rig === '2k26');

/* book-show keys are overlaid, never clobbered: pre-seed the NWC preset
   the way ARENAS_2K26 leaves it, then apply an NWC def and check the
   book-show metadata survives while the def's colours win. */
const nwc = C.bookShowById('bannon_nwc');
check('bookShowById(bannon_nwc)', !!nwc && nwc.name === 'MONDAY NIGHT NWC');
sandbox.ARENA_PRESETS.NWC_2K = { name: 'NWC', accent: 0x000000, _bannon: true, _bannonShow: 'bannon_nwc', _k26: { key: 'NWC_2K' } };
calls.length = 0;
const nwcDef = C.blankDef();
nwcDef.id = 'bannon_nwc'; nwcDef.show = Object.assign({}, nwcDef.show, nwc);
nwcDef.arena.key = 'NWC_2K'; nwcDef.arena.name = 'NWC ARENA'; nwcDef.show.arenaKey = 'NWC_2K';
/* the UI syncs the arena colours to the picked show — mirror that here */
nwcDef.arena.colors.accent = '#7a3ad0'; nwcDef.arena.colors.tron = '#7a3ad0';
check('NWC def validates', C.validate(nwcDef).ok, C.validate(nwcDef).errors.join('; '));
C.applyDef(nwcDef);
const nwcPreset = sandbox.ARENA_PRESETS.NWC_2K;
check('NWC preset keeps _bannon flag (overlay, not clobber)', nwcPreset && nwcPreset._bannon === true);
check('NWC preset keeps _k26 profile', nwcPreset && nwcPreset._k26 && nwcPreset._k26.key === 'NWC_2K');
check('NWC preset accent updated to show colour', nwcPreset && nwcPreset.accent === 0x7a3ad0, nwcPreset && nwcPreset.accent);
check('NWC preset gains _creator metadata', nwcPreset && nwcPreset._creator && nwcPreset._creator.defId === 'bannon_nwc');

/* JPCW venue ruling (2026-11-22): venueSize 'LARGE VENUE' overwrites
   venue -> 'stadium', on BOTH the overlay and new-preset paths. The
   JPCW preset says venue 'arena' but its k26 profile (SMACKDOWN 2026
   MSG, slot 189) says LARGE VENUE; the merged bannon_jpcw def carries
   both. The k26 size classification wins. */
const jpcwDef = C.blankDef();
jpcwDef.id = 'bannon_jpcw'; jpcwDef.show.id = 'bannon_jpcw';
jpcwDef.show.brand = 'JPCW'; jpcwDef.show.name = 'FRIDAY NIGHT JPCW';
jpcwDef.arena.key = 'JPCW_2K'; jpcwDef.show.arenaKey = 'JPCW_2K';
jpcwDef.arena.venue = 'arena'; jpcwDef.arena.venueSize = 'LARGE VENUE';
sandbox.ARENA_PRESETS.JPCW_2K = { name: 'JPCW', accent: 0x33ccff, venue: 'arena', _k26: { key: 'K26_SMACKDOWN_2026_MSG', venue: 'LARGE VENUE' } };
check('JPCW def validates', C.validate(jpcwDef).ok, C.validate(jpcwDef).errors.join('; '));
C.applyDef(jpcwDef);
check("JPCW overlay: venueSize LARGE VENUE overwrites venue to 'stadium'", sandbox.ARENA_PRESETS.JPCW_2K.venue === 'stadium', sandbox.ARENA_PRESETS.JPCW_2K.venue);
check('JPCW preset keeps _k26 profile', sandbox.ARENA_PRESETS.JPCW_2K._k26 && sandbox.ARENA_PRESETS.JPCW_2K._k26.key === 'K26_SMACKDOWN_2026_MSG');
const lvDef = C.blankDef();
lvDef.arena.venue = 'arena'; lvDef.arena.venueSize = 'LARGE VENUE';
C.applyDef(lvDef);
check("new preset: venueSize LARGE VENUE overwrites venue to 'stadium'", sandbox.ARENA_PRESETS[lvDef.arena.key] && sandbox.ARENA_PRESETS[lvDef.arena.key].venue === 'stadium', sandbox.ARENA_PRESETS[lvDef.arena.key] && sandbox.ARENA_PRESETS[lvDef.arena.key].venue);

/* pyro — testPyro fires the DRAFT's pyro level, so draft the sample first */
calls.length = 0;
C.setDraft(deep(sample));
C.testPyro();
check('testPyro fires ceremony(6)', saw('fx.ceremony', 6));
check('testPyro fires stagePyro', saw('fx.stagePyro'));

/* ---------- 4. catalogs match real repo files ---------- */
console.log('== 4. catalogs vs repo files ==');
const kitDir = path.join(ROOT, 'assets', 'reference', 'wwe2k26', 'glb', 'arena');
const kitGlbs = ['ring_mat.glb','rope.glb','turnbuckle.glb','turnbuckle_cover.glb','apron01.glb','apron01_sd2024.glb','led_apron.glb','corner_post.glb','led_corner_post.glb','barricade_modern_led.glb','barricade_full_a.glb','barricade_full_b.glb','stairs.glb','floor.glb','floor_mattress.glb','titantron.glb','modern_ceiling_lighting.glb','light_00.glb'];
let kitOk = true;
kitGlbs.forEach((g) => {
  const ok = fs.existsSync(path.join(kitDir, g));
  if (!ok) kitOk = false;
  check('2K26 kit GLB in repo: ' + g, ok);
});
check('no announce-table GLB exists (procedural claim is honest)', !fs.existsSync(path.join(kitDir, 'announce_table.glb')) && !fs.existsSync(path.join(kitDir, 'announce.glb')));
const k19Dir = path.join(ROOT, 'assets', 'reference', 'wwe2k19', 'glb', 'arenas');
const k19Glbs = ['arceilinglight00007.glb','arentrance00018.glb','arentrance00105.glb','arfloor00062.glb','arstadium00011.glb','arstadium00022.glb','arstadium00029.glb'];
k19Glbs.forEach((g) => check('2K19 set GLB in repo: ' + g, fs.existsSync(path.join(k19Dir, g))));
check('PART_CATALOG groups: 3 aprons / 2 posts / 3 barricades / 6 fixed',
  C.PART_CATALOG.apron.length === 3 && C.PART_CATALOG.posts.length === 2 &&
  C.PART_CATALOG.barricade.length === 3 && C.PART_CATALOG.fixed.length === 6,
  'apron=' + C.PART_CATALOG.apron.length + ' posts=' + C.PART_CATALOG.posts.length +
  ' barricade=' + C.PART_CATALOG.barricade.length + ' fixed=' + C.PART_CATALOG.fixed.length);
C.PART_CATALOG.fixed.forEach((f) => {
  check('catalog fixed part in repo: ' + f.part, fs.existsSync(path.join(kitDir, f.part)));
});
['apron', 'posts', 'barricade'].forEach((grp) => {
  C.PART_CATALOG[grp].forEach((o) => {
    const m = o.src.match(/([a-z0-9_]+\.glb)/);
    check('catalog ' + grp + '/' + o.v + ' GLB in repo: ' + (m ? m[1] : '?'),
      !!m && fs.existsSync(path.join(kitDir, m[1])));
  });
});
check('SETS_2K19 has RAW/SD/WM/NXT', ['RAW','SD','WM','NXT'].every((k) => C.SETS_2K19[k]));

/* lightshow chase numbers are real */
const chaseFile = path.join(ROOT, 'assets', 'creation', 'wwe2k26-lightshow-chases.json');
if (fs.existsSync(chaseFile)) {
  const chaseData = JSON.parse(fs.readFileSync(chaseFile, 'utf8'));
  const nums = chaseData.chases || [];
  check('sample lightshow chase 42 is a real 2K26 chase', nums.indexOf(42) >= 0, nums.length + ' chases in file');
  check('1,179 real chases in the data file', nums.length === 1179 && chaseData.count === 1179, nums.length + ' found');
} else {
  check('lightshow chases file present', false, 'missing ' + chaseFile);
}

/* ---------- 5. sample vs schema enums ---------- */
console.log('== 5. sample vs JSON schema ==');
function enumAt(obj, keys) {
  let cur = obj;
  for (const k of keys) { cur = cur && cur.properties ? cur.properties[k] : (cur && cur[k]); }
  return cur;
}
const enumChecks = [
  [['arena','properties','parts','properties','apron'], sample.arena.parts.apron, 'apron'],
  [['arena','properties','parts','properties','posts'], sample.arena.parts.posts, 'posts'],
  [['arena','properties','parts','properties','barricade'], sample.arena.parts.barricade, 'barricade'],
  [['arena','properties','parts','properties','titantron'], sample.arena.parts.titantron, 'titantron'],
  [['arena','properties','lighting','properties','rig'], sample.arena.lighting.rig, 'rig'],
  [['arena','properties','lighting','properties','mood'], sample.arena.lighting.mood, 'mood'],
  [['arena','properties','crowd','properties','def'], sample.arena.crowd.def, 'crowd def'],
  [['arena','properties','crowd','properties','mode'], sample.arena.crowd.mode, 'crowd mode'],
  [['arena','properties','crowd','properties','quality'], sample.arena.crowd.quality, 'crowd quality'],
  [['arena','properties','announce','properties','tables'], sample.arena.announce.tables, 'tables'],
  [['arena','properties','stage','properties','set'], sample.arena.stage.set, 'stage set'],
  [['arena','properties','stage','properties','pyro'], sample.arena.stage.pyro, 'pyro'],
  [['arena','properties','stage','properties','tronArt'], sample.arena.stage.tronArt, 'tronArt'],
  [['arena','properties','ringShape'], sample.arena.ringShape, 'ringShape'],
  [['arena','properties','template'], sample.arena.template, 'template'],
  [['arena','properties','venue'], sample.arena.venue, 'venue'],
  [['arena','properties','venueSize'], sample.arena.venueSize, 'venueSize'],
  [['show','properties','brand'], sample.show.brand, 'brand'],
  [['show','properties','graphics'], sample.show.graphics, 'graphics'],
  [['show','properties','day'], sample.show.day, 'day'],
];
enumChecks.forEach(([keys, val, label]) => {
  let node = schema.properties;
  keys.forEach((k) => { node = node && node[k]; });
  check('schema enum allows sample ' + label + ' = ' + val, node && node.enum && node.enum.indexOf(val) >= 0);
});
check('schema format const matches', schema.properties.format.const === 'bannon.show-arena.v1');
check('sample format matches schema', sample.format === 'bannon.show-arena.v1');

/* ---------- 6. no WWE show-name branding ---------- */
console.log('== 6. branding guard ==');
const FORBIDDEN = ['MONDAY NIGHT RAW', 'FRIDAY NIGHT SMACKDOWN', 'WRESTLEMANIA 42', 'RAW IS WAR', 'SMACKDOWN LIVE', 'NXT 2.0', 'MONDAY NIGHT RAW®', 'WWE UNIVERSE', 'WWE NETWORK'];
FORBIDDEN.forEach((s) => {
  check('brick has no "' + s + '"', brickHtml.indexOf(s) < 0);
  check('sample has no "' + s + '"', JSON.stringify(sample).indexOf(s) < 0);
});
check('sample show name is a Bannon show', sample.show.name.indexOf('SHOWCASE') >= 0 && sample.show.name.indexOf('WWE') < 0);

/* ---------- 7. brick in both engine files ---------- */
console.log('== 7. brick in engine files ==');
const MARKER = '<!-- BANNON \u00b7 CREATOR \u2014 Create-A-Show + Create-An-Arena';
const dist = fs.readFileSync(DIST, 'utf8');
const src = fs.readFileSync(SRC, 'utf8');
check('dist contains brick marker 1x', dist.split(MARKER).length - 1 === 1, (dist.split(MARKER).length - 1) + 'x');
check('src contains brick marker 1x', src.split(MARKER).length - 1 === 1, (src.split(MARKER).length - 1) + 'x');
function region(s) {
  const i = s.indexOf(MARKER);
  const j = s.indexOf('</script>', i) + '</script>'.length;
  return s.slice(i, j);
}
check('brick regions byte-identical in dist + src', region(dist) === region(src));
check('inserted region matches BANNON_CREATOR.html', region(dist) === brickHtml.trim());
check('dist ends with the creator brick (loads last)', dist.trimEnd().endsWith('</script>') && dist.lastIndexOf(MARKER) > dist.lastIndexOf('</html>'));
check('src ends with the creator brick (loads last)', src.trimEnd().endsWith('</script>') && src.lastIndexOf(MARKER) > src.lastIndexOf('</html>'));

/* ---------- summary ---------- */
console.log('\n== RESULT ==');
console.log(pass + ' passed, ' + fail + ' failed');
if (fail) { console.log('Failures:'); fails.forEach((f) => console.log('  - ' + f)); process.exit(1); }
console.log('ALL CHECKS PASS');
