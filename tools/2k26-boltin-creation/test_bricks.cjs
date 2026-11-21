// Node test for the 2K26 creation brick (BANNON_2K26_CREATION).
// Runs the brick's <script> in a vm sandbox with stubbed engine surfaces
// (GNM/DNA/CAW_FRONT/bindEditTarget/applyHair/restyleFighter/ROSTER_ALL,
// BANNON_MODEL_SOURCES) + a minimal document/localStorage stub.
// Usage: node tools/2k26-boltin-creation/test_bricks.cjs
'use strict';
const fs = require('fs');
const path = require('path');
const vm = require('vm');

const ROOT = path.resolve(__dirname, '..', '..');
let pass = 0, fail = 0;
function check(name, cond, extra){
  if(cond){ pass++; console.log('  PASS ' + name); }
  else { fail++; console.log('  FAIL ' + name + (extra ? ' — ' + extra : '')); }
}

/* ---- minimal DOM stub ---- */
function makeEl(tag){
  const el = {
    tagName: (tag||'div').toUpperCase(), children: [], style: {}, dataset: {},
    id: '', innerHTML: '', textContent: '', value: '',
    classList: { add(){}, remove(){}, contains(){ return false; } },
    addEventListener(){}, removeEventListener(){},
    appendChild(c){ this.children.push(c); return c; },
    insertBefore(c){ this.children.push(c); return c; },
    querySelector(){ return null; },
    querySelectorAll(){ return []; },
    click(){},
    setAttribute(){}, getAttribute(){ return null; }
  };
  return el;
}
const elements = {};
const documentStub = {
  body: makeEl('body'),
  createElement: function(tag){ return makeEl(tag); },
  getElementById: function(id){ return elements[id] || null; },
  querySelector: function(){ return null; },
  querySelectorAll: function(){ return []; }
};
const store = {};
const localStorageStub = {
  getItem: function(k){ return (k in store) ? store[k] : null; },
  setItem: function(k,v){ store[k] = String(v); },
  removeItem: function(k){ delete store[k]; }
};

/* ---- stubbed engine surfaces ---- */
let boundName = null;
const fighter = { specName: 'TITAN', shape: { chest: 1 }, spec: { hair: 0, hairStyle: 'SHORT' } };
const sandbox = {
  console, setInterval, clearInterval, setTimeout, clearTimeout,
  document: documentStub,
  localStorage: localStorageStub,
  window: null,
  // engine surfaces the brick routes to
  ROSTER_ALL: function(){ return [{name:'TITAN'},{name:'QUEEN_TYNESHIA'},{name:'RED_CLOUD'}]; },
  bindEditTarget: function(name){ boundName = name; return fighter; },
  openGnmFace: function(){},
  openCawFront: function(){},
  openMovesetLib: function(){},
  openCreationSuite: function(){},
  openModelLab: function(){},
  applyHair: function(f, style){ f.spec.hairStyle = style; },
  restyleFighter: function(){},
  fighterFor: function(){ return fighter; },
  HAIR_LIST: ['BALD','BUZZ','FADE','CREW','SHORT'],
  BANNON_DNA: { save: function(){ return true; } },
  BANNON_MODEL_SOURCES: { characters: [
    { key:'TITAN', name:'TITAN', attires: { ring1:{label:'Ring 1', glb:'titan_ring1.glb'}, ring2:{label:'Ring 2', glb:'titan_ring2.glb'} },
      model_sources: [{game:'WWE 2K26', attire:'ring1', status:'ready'},{game:'No Mercy', attire:'no-mercy', status:'legacy'}] }
  ]},
  BANNON_2K26_CREATION_EXT: { systems: function(){ return new Array(17); }, editors: function(){ return new Array(6); } },
  MATCH_SETUP: { p1Name: 'TITAN' }
};
sandbox.window = sandbox; // window === globalThis in the sandbox
vm.createContext(sandbox);

const brickPath = path.join(ROOT, 'tools', 'bricks-2k26', 'BANNON_2K26_CREATION.html');
const brick = fs.readFileSync(brickPath, 'utf8');
const m = brick.match(/<script>([\s\S]*?)<\/script>/);
check('brick has a <script> block', !!m);
if(!m){ console.log('ABORT'); process.exit(1); }
try { vm.runInContext(m[1], sandbox); check('brick script runs without throwing', true); }
catch(e){ check('brick script runs without throwing', false, String(e && e.stack || e)); process.exit(1); }

const C = sandbox.BANNON_2K26_CREATION;
check('BANNON_2K26_CREATION exposed', !!C);
check('54 categories', C && C.categories().length === 54, C ? String(C.categories().length) : 'no API');
check('24 attire categories', C.categoriesFor('attire').length === 24);
check('12 body categories', C.categoriesFor('body').length === 12);
check('18 face categories', C.categoriesFor('face').length === 18);
check('12 morph regions', C.morphRegions().length === 12);
check('6 new sliders', C.newSliders().length === 6 && C.newSliders().includes('back') && C.newSliders().includes('buttocks'));
check('24 CAS screens', C.casScreens().length === 24);
check('5 hair styles from stub HAIR_LIST', C.hairStyles().length === 5);
check('6 unlocks', C.unlocks().length === 6);
check('modelSources finds TITAN', !!C.modelSources('TITAN') && C.modelSources('TITAN').key === 'TITAN');
check('modelSources returns null for unknown', C.modelSources('NOBODY') === null);

// the unlock: openEditor binds ANY name
const r1 = C.openEditor('QUEEN_TYNESHIA');
check('openEditor binds a stock name', r1.ok === true && boundName === 'QUEEN_TYNESHIA');
check('openEditor reports bound', r1.bound === true);
check('openEditor no-name fails honestly', C.openEditor('').ok === false);

// morphs write DNA shape keys
const r2 = C.setMorph('back', 1.5);
check('setMorph(back) writes the key', r2.ok === true && fighter.shape.back === 1.5);
check('setMorph(back) is flagged new', r2.isNew === true);
const r3 = C.setMorph('chest', 0.8);
check('setMorph(chest) writes the key', r3.ok === true && fighter.shape.chest === 0.8 && r3.isNew === false);
check('getMorph reads back', C.getMorph('back') === 1.5);
check('setMorph clamps to 0..2', C.setMorph('waist', 5).value === 2);

// hair
const r4 = C.setHair('MOHAWK');
check('setHair applies + records the style', r4.ok === true && fighter.spec.hairStyle === 'MOHAWK');

// DNA save
check('saveDNA calls BANNON_DNA.save', C.saveDNA('TITAN') === true);

// kill switch
check('enabled by default', C.isEnabled() === true);
C.setEnabled(false);
check('setEnabled(false) disables + persists', C.isEnabled() === false && store['bannon_2k26_creation'] === '0');
check('openHub returns null when disabled', C.openHub() === null);
C.setEnabled(true);
check('setEnabled(true) re-enables', C.isEnabled() === true && store['bannon_2k26_creation'] === '1');

// status
const st = C.status();
check('status version 1.0.0', st.version === '1.0.0');
check('status counts', st.categories === 54 && st.morphRegions === 12 && st.newSliders === 6 && st.casScreens === 24 && st.unlocks === 6);
check('status hooks: bindEditTarget', st.hooks.bindEditTarget === true);
check('status hooks: openGnmFace', st.hooks.openGnmFace === true);
check('status hooks: dna', st.hooks.dna === true);
check('status hooks: modelSources', st.hooks.modelSources === true);
check('status hooks: creationExt', st.hooks.creationExt === true);

// openScreen router resolves every screen id without throwing (DOM stub
// returns null elements; panels still build via createElement)
const screens = ['hub','unlock','cas','body','face','hair','attire','images','info','othergames','creators'];
let routerOk = true, routerErr = '';
try{
  for(const s of screens){ C.openScreen(s); }
  C.openScreen('not-a-screen'); // falls back to hub
}catch(e){ routerOk = false; routerErr = String(e && e.stack || e); }
check('openScreen resolves all 11 screens + unknown fallback', routerOk, routerErr);

// registries are valid JSON with the expected shape
const unlockJson = JSON.parse(fs.readFileSync(path.join(ROOT, 'assets', 'creation', 'wwe2k26-creation-unlock.json'), 'utf8'));
check('unlock registry has 6 unlocks', unlockJson.unlocks.length === 6);
check('unlock registry mirrors the brick', unlockJson.unlocks[0].what === C.unlocks()[0].what);
const otherJson = JSON.parse(fs.readFileSync(path.join(ROOT, 'assets', 'creation', 'bannon-creation-parts-other-games.json'), 'utf8'));
check('other-games registry has 5 entries', otherJson.otherGames.length === 5);
const catalog = JSON.parse(fs.readFileSync(path.join(ROOT, 'assets', 'creation', 'wwe2k26-caw-catalog.json'), 'utf8'));
check('CAW catalog loads (54 jtables)', catalog.jtables && catalog.jtables.length === 54);
const brickCats = C.categories().map(function(c){ return c.c; }).sort();
const catalogCats = catalog.jtables.map(function(j){ return j.category; }).sort();
check('brick categories match the catalog exactly', JSON.stringify(brickCats) === JSON.stringify(catalogCats),
  JSON.stringify(brickCats.filter(function(c){ return catalogCats.indexOf(c) === -1; })) + ' / ' + JSON.stringify(catalogCats.filter(function(c){ return brickCats.indexOf(c) === -1; })));
const catalogRegions = catalog.body_morph_regions.map(function(r){ return r.region; }).sort();
const brickRegions = C.morphRegions().map(function(r){ return r.region; }).sort();
check('brick morph regions match the catalog', JSON.stringify(brickRegions) === JSON.stringify(catalogRegions));

// append script compiles + markers match
const appendPy = fs.readFileSync(path.join(ROOT, 'tools', 'bricks-2k26', 'append_bricks_creation.py'), 'utf8');
check('append script uses the real brick marker', appendPy.includes('<!-- BANNON · 2K26 CREATION') && brick.includes('<!-- BANNON · 2K26 CREATION'));

console.log('\n' + pass + ' passed, ' + fail + ' failed');
process.exit(fail ? 1 : 0);
