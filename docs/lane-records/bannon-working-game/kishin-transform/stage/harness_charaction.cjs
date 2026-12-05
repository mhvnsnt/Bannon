// harness_charaction.cjs — node vm sandbox verification for BANNON_CHAR_ACTION.
// Stubs the engine surface the module touches (fighters, gameState, movesets,
// loadFighterModel, announce, flashScreen, THREE/scene, BANNON_MODEL_SOURCES,
// document, navigator, requestAnimationFrame) and checks the registry,
// dispatch gates, transform (incl. the graceful no-model path), strap,
// enter-as-forms, and mist with a stubbed THREE. No browser, no VM.
const fs = require('fs');
const vm = require('vm');
const path = require('path');

const MOD = fs.readFileSync(path.join(__dirname, 'BANNON_CHAR_ACTION.js'), 'utf8');

let passed = 0, failed = 0;
const results = [];
function chk(name, ok, detail){
  results.push({ name, ok: !!ok, detail: detail || null });
  if (ok) passed++; else failed++;
  console.log((ok ? 'PASS ' : 'FAIL ') + name + (detail ? ' — ' + detail : ''));
}

function makeSandbox(opts){
  opts = opts || {};
  const movesets = {
    'Cain Elias': [{ name: 'JAB', cat: 'STRIKE', limb: 'RIGHT CROSS', traj: 'STRAIGHT', height: 'MID', power: 40, speed: 70, style: 'MMA', follow: 'CHAIN NEXT' }],
    'Big E': [{ name: 'BIG JAB', cat: 'STRIKE', limb: 'RIGHT CROSS', traj: 'STRAIGHT', height: 'MID', power: 50, speed: 60, style: 'MMA', follow: 'CHAIN NEXT' }],
  };
  const loadCalls = [];
  const announceCalls = [];
  const sceneAdds = [];
  const fighters = [];
  const sandbox = {
    console,
    setTimeout: (fn, ms) => { (sandbox.__timers = sandbox.__timers || []).push({ fn, ms }); return 1; },
    clearTimeout: () => {},
    requestAnimationFrame: (fn) => { sandbox.__raf = fn; return 1; },
    Date, performance: { now: () => Date.now() },
    JSON, Math, Object, Array, String, Number, Boolean,
    window: null, document: null, navigator: { getGamepads: () => [] },
    THREE: undefined, scene: undefined,
  };
  sandbox.window = sandbox;
  sandbox.window.movesets = movesets;
  sandbox.window.getMoves = (n) => movesets[n] || null;
  sandbox.window.BANNON_MODEL_SOURCES = { characters: [
    { key: 'CAIN_ELIAS', name: 'Cain Elias', default_model: 'assets/characters/cain_elias/cain_elias_attire01.glb',
      attires: { ring1: { glb: 'assets/characters/cain_elias/cain_elias_attire01.glb', label: 'Attire 1' },
                 ring2: { glb: 'assets/characters/cain_elias/cain_elias_attire04.glb', label: 'Snakeskin' } } },
    { key: 'BIG_E', name: 'Big E', default_model: 'assets/models/2k26/big_e/big_e_nxt.glb',
      attires: { ring1: { glb: 'assets/models/2k26/big_e/big_e_nxt.glb', label: 'NXT' } } },
  ] };
  sandbox.window.loadFighterModel = (side, url, name) => { loadCalls.push({ side, url, name }); };
  sandbox.window.fighterFor = (side) => side === 'p1' ? fighters[0] : (side === 'p2' ? fighters[1] : null);
  sandbox.window.announce = (a, b) => { announceCalls.push([a, b]); };
  sandbox.window.flashScreen = () => {};
  sandbox.window.triggerHitStop = () => {};
  sandbox.window.performTaunt = (d) => { sandbox.__taunts = sandbox.__taunts || []; sandbox.__taunts.push(d); };
  sandbox.window.crowdReaction = () => {};
  sandbox.window.MATCH_SETUP = opts.setup || null;
  sandbox.window.MANIFESTO = { register: () => {} };
  sandbox.document = {
    querySelector: (sel) => sel === '[data-btn="charaction"]' ? {} : null,
    getElementById: (id) => { sandbox.__els = sandbox.__els || {}; return (sandbox.__els[id] = sandbox.__els[id] || { textContent: '' }); },
  };
  sandbox.fighters = fighters;
  sandbox.gameState = 'fight';
  sandbox.camShake = 0;
  if (opts.three) {
    sandbox.THREE = {
      BufferGeometry: function(){ this.setAttribute = () => {}; this.attributes = { position: { array: new Float32Array(400 * 3), needsUpdate: false } }; this.dispose = () => {}; },
      BufferAttribute: function(arr){ this.array = arr; },
      PointsMaterial: function(o){ this.opacity = o.opacity; this.size = o.size; this.dispose = () => {}; },
      Points: function(g, m){ this.geometry = g; this.material = m; this.frustumCulled = false; },
    };
    sandbox.scene = { add: (o) => sceneAdds.push(o), remove: () => {} };
  }
  vm.createContext(sandbox);
  vm.runInContext(MOD, sandbox);
  // Fire one rAF tick (the real browser does this within a frame of install).
  try{ if (typeof sandbox.__raf === 'function') sandbox.__raf(); }catch(_){}
  sandbox.__loadCalls = loadCalls;
  sandbox.__announceCalls = announceCalls;
  sandbox.__sceneAdds = sceneAdds;
  sandbox.__movesets = movesets;
  return sandbox;
}

function fighter(name, extra){
  return Object.assign({ state: 'idle', x: 0, z: 0, opts: { name }, momentum: 50,
    opponent: () => ({ x: 1, z: 0 }) }, extra || {});
}

// ---------- 1. Registry + self-test ----------
{
  const sb = makeSandbox();
  const CA = sb.window.BANNON_CHAR_ACTION;
  chk('module-installs', !!CA && CA.version === '1.0.0');
  chk('registry-liger-transform', CA.REGISTRY.JUSHIN_THUNDER_LIGER && CA.REGISTRY.JUSHIN_THUNDER_LIGER.kind === 'transform');
  chk('registry-4-straps', ['BIG_E','BRON_BREAKKER','SCOTT_STEINER','DAMIAN_PRIEST'].every(k => CA.REGISTRY[k] && CA.REGISTRY[k].kind === 'strap'));
  chk('kishin-moveset-12', CA.MOVESETS.KISHIN_LIGER.length === 12, CA.MOVESETS.KISHIN_LIGER.map(m => m.name).join(',').slice(0, 80));
  chk('kishin-spike-96', (CA.MOVESETS.KISHIN_LIGER.find(m => m.name === 'SPIKE SHOT') || {}).power === 96);
  chk('kishin-model-not-ready', CA.REGISTRY.JUSHIN_THUNDER_LIGER.transformed.modelReady === false);
  chk('kishin-4-variants', Object.keys(CA.REGISTRY.JUSHIN_THUNDER_LIGER.transformed.variants).join(',') === '1996,2006,2012,2019');
  chk('charKeyOf-liger', CA.charKeyOf({ opts: { name: 'Jushin Thunder Liger' } }) === 'JUSHIN_THUNDER_LIGER');
  chk('charKeyOf-cain-via-sources', CA.charKeyOf({ opts: { name: 'Cain Elias' } }) === 'CAIN_ELIAS');
  const st = CA.selfTest();
  chk('selfTest-ok', st.ok === true, JSON.stringify(st.checks.filter(c => !c.ok)));
}

// ---------- 2. Gates ----------
{
  const sb = makeSandbox();
  const CA = sb.window.BANNON_CHAR_ACTION;
  chk('gate-no-fighter', CA.trigger(null).reason === 'no-fighter');
  chk('gate-down', CA.trigger(fighter('Cain Elias', { state: 'down' })).reason === 'not-standing');
  chk('gate-grabbed', CA.trigger(fighter('Cain Elias', { state: 'grabbed' })).reason === 'not-standing');
  chk('gate-ragdoll', CA.trigger(fighter('Cain Elias', { ragdoll: true })).reason === 'not-standing');
  chk('gate-no-action', CA.trigger(fighter('Nobody At All')).reason === 'no-action');
  sb.gameState = 'menu';
  chk('gate-not-in-fight', CA.trigger(fighter('Big E')).reason === 'not-in-fight');
}

// ---------- 3. Transform, full path (test entry, model resolves via model_sources) ----------
{
  const sb = makeSandbox({ three: true });
  const CA = sb.window.BANNON_CHAR_ACTION;
  const f = fighter('Cain Elias');
  sb.fighters.push(f, fighter('Bannon'));
  const ok = CA.register('CAIN_ELIAS', {
    kind: 'transform', label: 'TEST TRANSFORM',
    transformed: { charKey: 'CAIN_ELIAS_TEST', name: 'CAIN ELIAS TESTFORM', moveset: 'KISHIN_LIGER',
      modelReady: true, defaultVariant: 'test',
      variants: { test: { attireSlot: 'ring2', glb: 'assets/characters/cain_elias/cain_elias_attire04.glb', mist: 0x39ff6a, mistName: 'green', present: 'tear-off' } },
      matchAlts: [], effects: { mistCount: 90, flash: 0.5, shake: 0.5, hitstop: 0.12 }, transformClip: null }
  });
  chk('register-test-transform', ok === true);
  const res = CA.resolveModelUrl(CA.REGISTRY.CAIN_ELIAS, 'test', 'CAIN_ELIAS');
  chk('resolve-via-model-sources', res && res.url === 'assets/characters/cain_elias/cain_elias_attire04.glb' && /^model_sources:/.test(res.source), res && res.source);
  const r = CA.trigger(f);
  chk('transform-ok', r.ok === true && r.kind === 'transform', JSON.stringify(r).slice(0, 200));
  chk('transform-renames', f.opts.name === 'CAIN ELIAS TESTFORM');
  chk('transform-moveset-shift', sb.__movesets['CAIN ELIAS TESTFORM'] && sb.__movesets['CAIN ELIAS TESTFORM'].length === 12 &&
    sb.__movesets['CAIN ELIAS TESTFORM'][0].name === 'DEMON ELBOW');
  chk('transform-saves-original', f._charActionPrev && f._charActionPrev.name === 'Cain Elias' && f._charActionPrev.moves.length === 1);
  chk('transform-mist-fired', r.mist === true && sb.__sceneAdds.length === 2, 'scene adds: ' + sb.__sceneAdds.length);
  chk('transform-marks-used', f._charActionUsed === true && f._charActionForm === 'transformed');
  chk('transform-announces', sb.__announceCalls.length === 1 && /TESTFORM/.test(sb.__announceCalls[0][0]));
  chk('transform-nameplate', sb.__els['p1-name'] && sb.__els['p1-name'].textContent === 'CAIN ELIAS TESTFORM');
  chk('transform-swap-scheduled', r.swap.attempted === true && r.swap.url === 'assets/characters/cain_elias/cain_elias_attire04.glb');
  // Fire the delayed swap timer.
  (sb.__timers || []).forEach(t2 => t2.fn());
  chk('transform-load-called', sb.__loadCalls.length === 1 && sb.__loadCalls[0].side === 'p1' &&
    sb.__loadCalls[0].url === 'assets/characters/cain_elias/cain_elias_attire04.glb');
  const r2 = CA.trigger(f);
  chk('transform-oneway', r2.ok === false && r2.reason === 'already-used');
  const rv = CA.revert(f);
  chk('revert-restores', rv.ok === true && f.opts.name === 'Cain Elias' && f._charActionUsed === false);
}

// ---------- 4. Liger graceful path (no model) ----------
{
  const sb = makeSandbox({ three: true });
  const CA = sb.window.BANNON_CHAR_ACTION;
  const res = CA.resolveModelUrl(CA.REGISTRY.JUSHIN_THUNDER_LIGER, '1996');
  chk('liger-resolve-null', res === null, 'model not landed -> no URL attempted');
  const f = fighter('Jushin Thunder Liger');
  sb.fighters.push(f, fighter('Bannon'));
  const r = CA.trigger(f);
  chk('liger-trigger-ok', r.ok === true, JSON.stringify(r).slice(0, 200));
  chk('liger-swap-skipped', r.swap.attempted === false && r.swap.reason === 'model-not-landed');
  chk('liger-no-load-call', sb.__loadCalls.length === 0, 'no load attempted — current model kept');
  chk('liger-mist-still-fires', r.mist === true);
  chk('liger-moveset-still-shifts', sb.__movesets['KISHIN LIGER'] && sb.__movesets['KISHIN LIGER'].length === 12);
  chk('liger-renames', f.opts.name === 'KISHIN LIGER');
  chk('liger-variant-default-1996', CA.activeVariant('JUSHIN_THUNDER_LIGER') === '1996');
  chk('liger-variant-set-2019', CA.setTransformVariant('JUSHIN_THUNDER_LIGER', '2019') === true &&
    CA.activeVariant('JUSHIN_THUNDER_LIGER') === '2019');
  chk('liger-variant-bad-rejected', CA.setTransformVariant('JUSHIN_THUNDER_LIGER', '1901') === false);
}

// ---------- 5. Strap ----------
{
  const sb = makeSandbox();
  const CA = sb.window.BANNON_CHAR_ACTION;
  const f = fighter('Big E');
  sb.fighters.push(f, fighter('Bannon'));
  const r = CA.trigger(f);
  chk('strap-ok', r.ok === true && r.kind === 'strap');
  chk('strap-down-taunt', (sb.__taunts || [])[0] === 'down');
  chk('strap-marks', f._strapDown === true && f._charActionUsed === true && f._charActionForm === 'straps-down');
  chk('strap-momentum', f.momentum === 58);
  const r2 = CA.trigger(f);
  chk('strap-oneway', r2.ok === false && r2.reason === 'already-used');
}

// ---------- 6. Enter-as-Kishin ----------
{
  const sb = makeSandbox({ setup: { p1Name: 'Jushin Thunder Liger', p1Alt: 'KISHIN_2019', p2Name: 'Bannon' } });
  const CA = sb.window.BANNON_CHAR_ACTION;
  const f = fighter('Jushin Thunder Liger');
  f._lookKey = 'JUSHIN THUNDER LIGER';
  sb.fighters.push(f, fighter('Bannon'));
  const applied = CA.applyStartForms();
  chk('enter-as-applies', applied.length === 1 && applied[0].form === 'KISHIN LIGER' && applied[0].variant === '2019', JSON.stringify(applied));
  chk('enter-as-moveset', sb.__movesets['KISHIN LIGER'] && sb.__movesets['KISHIN LIGER'].length === 12);
  chk('enter-as-renames', f.opts.name === 'KISHIN LIGER');
  chk('enter-as-no-load', sb.__loadCalls.length === 0, 'model already loaded by alt path — no reload');
  chk('enter-as-flag', f._charActionEnterAs === true && f._charActionUsed === true);
  const again = CA.applyStartForms();
  chk('enter-as-idempotent', again.length === 0);
}

// ---------- 7. Mist without THREE degrades ----------
{
  const sb = makeSandbox(); // no THREE
  const CA = sb.window.BANNON_CHAR_ACTION;
  const f = fighter('Cain Elias');
  sb.fighters.push(f, fighter('Bannon'));
  CA.register('CAIN_ELIAS', { kind: 'transform', label: 'T',
    transformed: { charKey: 'X', name: 'CAIN ELIAS TESTFORM', moveset: 'KISHIN_LIGER', modelReady: true,
      defaultVariant: 'test', variants: { test: { attireSlot: 'ring2', glb: 'x.glb', mist: 0x39ff6a } },
      matchAlts: [], effects: {}, transformClip: null } });
  const r = CA.trigger(f);
  chk('no-three-mist-false-but-ok', r.ok === true && r.mist === false);
}

// ---------- 8. register validation ----------
{
  const sb = makeSandbox();
  const CA = sb.window.BANNON_CHAR_ACTION;
  chk('register-bad-kind', CA.register('X', { kind: 'explode' }) === false);
  chk('register-no-kind', CA.register('X', {}) === false);
  chk('unregister', CA.register('TMP_X', { kind: 'strap' }) === true && CA.unregister('TMP_X') === true && !CA.getAction('TMP_X'));
}

console.log('\n' + passed + '/' + (passed + failed) + ' checks passed');
if (failed > 0) { console.log('FAILURES:'); results.filter(r => !r.ok).forEach(r => console.log(' - ' + r.name, r.detail || '')); process.exit(1); }
