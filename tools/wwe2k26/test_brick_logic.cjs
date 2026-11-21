// Static logic test for the brick's pure functions (no engine): stubs THREE/window/document,
// loads the brick, exercises hex math + .arenaprofile round-trip + preset derivation.
const fs = require('fs');
const vm = require('vm');
const path = require('path');

function extractJS(file) {
  const t = fs.readFileSync(file, 'utf8');
  const m = t.match(/<script>([\s\S]*)<\/script>/);
  if (!m) throw new Error('no <script> in ' + file);
  return m[1];
}
// repo layout: bricks/BANNON_CREATE_ARENA_2K26.html beside this test;
// workdir layout: ../../brick/BANNON_CREATE_ARENA_2K26.html (arena-show lane).
const CANDS = [path.join(__dirname, 'bricks', 'BANNON_CREATE_ARENA_2K26.html'),
               path.join(__dirname, '..', '..', 'brick', 'BANNON_CREATE_ARENA_2K26.html')];
const brickFile = CANDS.find(c => fs.existsSync(c));
if (!brickFile) throw new Error('arena brick not found (tried ' + CANDS.join(', ') + ')');
const brickJs = extractJS(brickFile);

// --- minimal stubs ---
const store = {};
function mkEl(tag){
  const el = { tagName: tag, style: {}, children: [], innerHTML: '', textContent: '',
    appendChild(c){ this.children.push(c); return c; },
    setAttribute(){}, querySelector(){ return null; }, remove(){}, click(){} };
  return el;
}
const documentStub = {
  createElement: mkEl,
  body: mkEl('body'),
};
function mkVec3(x=0,y=0,z=0){ return { x, y, z, set(a,b,c){ this.x=a; this.y=b; this.z=c; return this; },
  normalize(){ const l = Math.hypot(this.x,this.y,this.z)||1; this.x/=l; this.y/=l; this.z/=l; return this; },
  clone(){ return mkVec3(this.x,this.y,this.z); }, length(){ return Math.hypot(this.x,this.y,this.z); } }; }
const THREEStub = {
  Vector3: function(x,y,z){ return mkVec3(x,y,z); },
  Group: function(){ return { children: [], add(c){ this.children.push(c); }, name: '' }; },
  Mesh: function(){ return { position: mkVec3(), rotation: { x:0,y:0,z:0 }, quaternion: { setFromUnitVectors(){} }, castShadow:false, receiveShadow:false }; },
  MeshStandardMaterial: function(){ return {}; },
  MeshBasicMaterial: function(){ return {}; },
  LineBasicMaterial: function(){ return {}; },
  Line: function(){ return {}; },
  CanvasTexture: function(){ return { anisotropy: 0 }; },
  CylinderGeometry: function(){ return {}; },
  BoxGeometry: function(){ return {}; },
  TorusGeometry: function(){ return {}; },
  SphereGeometry: function(){ return {}; },
  Shape: function(){ this.moveTo = ()=>{}; this.lineTo = ()=>{}; this.closePath = ()=>{}; },
  ShapeGeometry: function(){ return { attributes: { position: { count:0, getX(){}, getY(){} }, uv: { setXY(){} } } }; },
  BufferGeometry: function(){ return { setFromPoints(){ return this; } }; },
  InstancedMesh: function(){ return { castShadow:false, frustumCulled:false, setMatrixAt(){}, instanceMatrix:{ needsUpdate:false } }; },
  Matrix4: function(){ return { compose(){} }; },
  Quaternion: function(){ return { setFromEuler(){} }; },
  Euler: function(){ return { set(){} }; },
};
const sandbox = {
  console, THREE: THREEStub, document: documentStub,
  window: { localStorage: { getItem: k => (k in store ? store[k] : null), setItem: (k,v) => { store[k]=String(v); } } },
  localStorage: { getItem: k => (k in store ? store[k] : null), setItem: (k,v) => { store[k]=String(v); } },
  Blob: function(){}, URL: { createObjectURL(){ return ''; }, revokeObjectURL(){} },
  FileReader: function(){},
};
sandbox.window.window = sandbox.window;
vm.createContext(sandbox);
vm.runInContext(brickJs, sandbox);
const API = sandbox.window.BANNON_CREATE_ARENA_2K26;
if (!API) { console.error('FAIL: API not exposed'); process.exit(1); }
console.log('API exposed. profiles:', API.PROFILES.length);

// --- 1. hex geometry: DJV ---
const djv = API.hexGeometry(API.RING_SPECS.djv);
console.log('DJV apothem', djv.apothem.toFixed(3), 'cornerR', djv.toCorner.toFixed(3), 'deckR', djv.deckR.toFixed(3));
console.log('DJV corners:', djv.corners.map(c => `(${c.x.toFixed(2)},${c.z.toFixed(2)})`).join(' '));
// rect corner (3.35,2.35) must be INSIDE the hexagon (nearest dist < 0)
const rc = API.hexNearest(djv, 3.35, 2.35);
console.log('rect corner (3.35,2.35) hex dist:', rc.dist.toFixed(3), rc.dist < 0 ? 'INSIDE ok' : 'OUTSIDE FAIL');
// ropeHit: ray from center toward +X should hit at apothem/cos... along +X the corner is at toCorner
console.log('ropeHit +X from center:', API.hexRopeHit(djv, 0, 0, 1, 0).toFixed(3), '(expect ~4.850 = cornerR)');
console.log('ropeHit +Z from center:', API.hexRopeHit(djv, 0, 0, 0, 1).toFixed(3), '(expect ~4.200 = apothem)');
console.log('sideOf (4,0):', API.hexSideOf(djv, 4, 0), '(expect 0: the +X corner side pair)');
// TNA
const tna = API.hexGeometry(API.RING_SPECS.tna);
console.log('TNA apothem', tna.apothem.toFixed(3), 'cornerR', tna.toCorner.toFixed(3));
console.log('TNA rect corner dist:', API.hexNearest(tna, 3.35, 2.35).dist.toFixed(3));

// --- 2. .arenaprofile round-trip on a real profile ---
// raw profiles: repo layout assets/reference/wwe2k26/arenas/... (beside tools/),
// or the arenas-workdir layout profiles/raw/... (cwd-relative).
function profileFile(rel){
  const cands = [path.join(__dirname, '..', '..', 'assets', 'reference', 'wwe2k26', 'arenas', rel),
                 path.join('profiles', 'raw', rel)];
  for (const c of cands) if (fs.existsSync(c)) return fs.readFileSync(c, 'utf8');
  throw new Error('profile not found: ' + rel);
}
const real = profileFile('2K26 FREE PACK byRev/Drop in Arenas Profiles/RAW 2026 MADISON SQUARE GARDEN byRev.arenaprofile');
const parsed = API.parseArenaProfile(real);
console.log('parsed:', parsed.name, '| slot', parsed.slot, '| show', parsed.show, '| venue', parsed.venueSize, '| announcer', parsed.announcer, '| variantOf', parsed.variantOf);
const rewritten = API.writeArenaProfile({ name: parsed.name, slot: parsed.slot, template: parsed.template,
  menuImage: parsed.menuImage, announcer: parsed.announcer, logo: parsed.logo, show: parsed.show,
  venueSize: parsed.venueSize, era: parsed.era, logoPosition: parsed.logoPosition, variantOf: parsed.variantOf,
  flagsA: parsed.flagsA, flagB: parsed.flagB, flagsC: parsed.flagsC, flagE: parsed.flagE, flagsF: parsed.flagsF,
  field56: parsed.field56, flagFinal: parsed.flagFinal });
const origFields = real.trim().replace(/;$/,'').split(',');
const newFields = rewritten.replace(/;$/,'').split(',');
let mism = [];
[0,1,2,3,26,27,28,29,30,31,32,33,34,35,36,37,38,39,40,41,42,44,45,47,49,50,51,52,53,54,55,56,57].forEach(i => {
  if (origFields[i] !== newFields[i]) mism.push('[' + i + '] ' + JSON.stringify(origFields[i]) + ' -> ' + JSON.stringify(newFields[i]));
});
console.log('round-trip named-field mismatches:', mism.length ? mism.join('; ') : 'NONE (hash fields intentionally empty on export)');
// 56-field WM42 variant parses too
const wm42 = profileFile('WRESTLEMANIA_42_MF/Arena Profiles/MF_WRESTLEMANIA_42_SATURDAY_NIGHT.arenaprofile');
const p42 = API.parseArenaProfile(wm42);
console.log('WM42 night parsed: slot', p42.slot, 'variantOf', p42.variantOf, '(expect 991 -> 990)', 'field56', p42.field56, '(expect null = 56-field variant)');

// --- 3. presets registered? ---
console.log('ARENA_PRESETS keys added:', Object.keys(sandbox.window.ARENA_PRESETS).length);
console.log('FACE_CLUB_6:', JSON.stringify(sandbox.window.ARENA_PRESETS.FACE_CLUB_6).slice(0,160));
console.log('status():', JSON.stringify(API.status()));
console.log('ALL LOGIC TESTS DONE');
