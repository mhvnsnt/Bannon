#!/usr/bin/env node
/* Headless harness for the Bannon PWM haul brick (coordinator lane B).
 *
 *   node test_pwm_haul.cjs
 *
 * What it does, in order:
 *   1. node --check the brick <script> block (extracted to .tmp/).
 *   2. vm-loads the brick with a stubbed globalThis and asserts:
 *        - counts: 2 arenas, 13 weapons, 470,729 -> 321,713 tris,
 *          37,217,968 shipped GLB bytes, 60 clip ranges, 0 decoded, 3 .caks, 0 extracted
 *        - rebrand: netfed FourSided 18ft Warehouse GONE VIRAL #2980f0;
 *          proving_ground FourSided 20ft Gym PROVE IT #7f8c8d; source names
 *          (JCW LUNACY, GM CONSTRUCT, CURRENT WWE LOGO) appear ONLY in source
 *          fields, never in displayName/brand/slogan
 *        - every shipped GLB on disk parses: glTF magic, declared length ==
 *          actual length, tris match the registry, images > 0, every
 *          non-default material has a baseColorTexture + normalTexture
 *        - clips: all 60 match MotionArea_<n>_<n>.clips, unique, GOO's 42
 *          are a subset of the Pimp 60 (checked against the registry flag)
 *        - refuse accessors return status MISSING: unknown arena/weapon/clip,
 *          all 3 .caks, Stardom profiles, lightsabers 0095/3010/4133,
 *          propmap-only 9501/9700/9701/9702/9703
 *   3. Fragment shape: no DOCTYPE/<html>/<body> outside comments.
 *   4. Append simulation on a fake engine: --check reports WOULD append,
 *      real run appends the brick exactly once (marker x1), second run
 *      appends nothing, --check then reports already-has.
 *
 * Exit 0 = all green. No network, no repo checkout, no browser needed.
 */
'use strict';
const fs = require('fs');
const path = require('path');
const vm = require('vm');
const { execFileSync } = require('child_process');

const HERE = __dirname;
const BRICK = path.join(HERE, 'BANNON_PWM_HAUL.html');
const REGISTRY = JSON.parse(fs.readFileSync(path.join(HERE, 'pwm_haul_registry.json'), 'utf8'));
const GLB_DIR = '/home/hatch/workspace/bannon-weapons-glb/glb';

let pass = 0;
function check(cond, label) {
  if (!cond) { console.error('FAIL: ' + label); process.exitCode = 1; }
  else { pass++; }
}
function eq(a, b, label) { check(a === b, label + ' (got ' + JSON.stringify(a) + ', want ' + JSON.stringify(b) + ')'); }

// 1. node --check the brick script
const html = fs.readFileSync(BRICK, 'utf8');
const js = html.split('<script>')[1].split('</script>')[0];
const tmpJs = path.join(HERE, '.tmp_brick.js');
fs.writeFileSync(tmpJs, js);
try {
  execFileSync('node', ['--check', tmpJs], { stdio: 'pipe' });
  check(true, 'node --check brick script clean');
} catch (e) { check(false, 'node --check brick script clean: ' + e.message); }

// 2. vm-load the brick
const sandbox = { console };
sandbox.window = sandbox;
sandbox.globalThis = sandbox;
vm.createContext(sandbox);
vm.runInContext(js, sandbox);
const H = sandbox.BANNON_PWM_HAUL;
check(!!H, 'BANNON_PWM_HAUL defined');

// counts
const c = H.counts();
eq(c.arenas, 2, 'arenas = 2');
eq(c.weapons, 13, 'weapons = 13');
eq(c.trisOriginal, 470729, 'tris original = 470,729');
eq(c.trisShipped, 321713, 'tris shipped = 321,713');
eq(c.shippedGlbBytes, 37217968, 'shipped GLB bytes = 37,217,968');
eq(c.clipRanges, 60, 'clip ranges = 60');
eq(c.clipRangesDecoded, 0, 'decoded clips = 0');
eq(c.caksInHand, 3, '.caks in hand = 3');
eq(c.caksExtractedOnLinux, 0, '.caks extracted on Linux = 0');

// rebrand
const netfed = H.getArena('netfed');
eq(netfed.ring, 'FourSided 18ft', 'netfed ring 18ft');
eq(netfed.venue, 'Warehouse', 'netfed venue Warehouse');
eq(netfed.slogan, 'GONE VIRAL', 'netfed slogan');
eq(netfed.colours[0], '#2980f0', 'netfed colour');
eq(netfed.brand, 'NETFED', 'netfed brand');
eq(netfed.sourceProfile.announcer, 'DISABLED', 'netfed announcer DISABLED');
const pg = H.getArena('proving_ground');
eq(pg.ring, 'FourSided 20ft', 'proving_ground ring 20ft');
eq(pg.venue, 'Gym', 'proving_ground venue Gym');
eq(pg.slogan, 'PROVE IT', 'proving_ground slogan');
eq(pg.colours[0], '#7f8c8d', 'proving_ground colour');
eq(pg.brand, 'PROVING GROUND', 'proving_ground brand');
eq(pg.sourceProfile.announcer, 'MIKE ROME', 'proving_ground announcer MIKE ROME');
for (const a of H.ARENAS) {
  for (const field of ['displayName', 'brand', 'slogan']) {
    check(!/JCW|GM CONSTRUCT|WWE/i.test(a[field]),
      'no source/WWE branding in ' + a.arenaId + '.' + field);
  }
  eq(a.bannonLogo, 'NONE', a.arenaId + ' bannonLogo NONE');
  check(a.sourceBrandingKept === false, a.arenaId + ' sourceBrandingKept false');
}

// weapons: registry totals + on-disk GLB verification
let trisOrig = 0, trisShip = 0;
for (const w of H.WEAPONS) {
  trisOrig += w.trisOriginal; trisShip += w.trisShipped;
  const p = path.join(GLB_DIR, w.shippedGlb.file);
  check(fs.existsSync(p), 'shipped GLB exists: ' + w.shippedGlb.file);
  const d = fs.readFileSync(p);
  eq(d.slice(0, 4).toString(), 'glTF', w.shippedGlb.file + ' glTF magic');
  eq(d.readUInt32LE(8), d.length, w.shippedGlb.file + ' declared length == actual');
  const jsonLen = d.readUInt32LE(12);
  const gj = JSON.parse(d.slice(20, 20 + jsonLen).toString());
  const tris = gj.meshes.reduce((t, m) => t + m.primitives.reduce((tt, pr) =>
    tt + gj.accessors[pr.indices].count / 3, 0), 0);
  eq(tris, w.trisShipped, w.shippedGlb.file + ' tris match registry');
  eq(gj.images.length, w.shippedGlb.images, w.shippedGlb.file + ' image count');
  check(gj.images.length > 0, w.shippedGlb.file + ' has embedded images');
  for (const m of gj.materials.slice(1)) {
    check(!!(m.pbrMetallicRoughness && m.pbrMetallicRoughness.baseColorTexture),
      w.shippedGlb.file + ' material ' + m.name + ' has baseColorTexture');
    check(!!m.normalTexture, w.shippedGlb.file + ' material ' + m.name + ' has normalTexture');
  }
  check(w.webpFiles > 0, w.propId + ' has WebP files');
}
eq(trisOrig, 470729, 'weapon tris original sum');
eq(trisShip, 321713, 'weapon tris shipped sum');
const cone = H.getWeapon('0046');
eq(cone.trisOriginal, 142433, 'cone original tris');
eq(cone.trisShipped, 109739, 'cone shipped tris (topology floor)');
eq(cone.shippedGlb.file, '0046_safety_cone_dec_tex.glb', 'cone ships dec_tex');
const door = H.getWeapon('4412');
eq(door.trisOriginal, 146073, 'door original tris');
eq(door.trisShipped, 29751, 'door shipped tris');
eq(door.shippedGlb.file, '4412_large_door_dec_tex.glb', 'door ships dec_tex');

// clips
eq(H.CLIP_RANGES.length, 60, '60 clip ranges');
eq(new Set(H.CLIP_RANGES).size, 60, 'clip ranges unique');
for (const r of H.CLIP_RANGES) {
  check(/^MotionArea_\d+_\d+\.clips$/.test(r), 'clip range shape: ' + r);
}
eq(H.getClipRange('MotionArea_10330_10900.clips').status, 'REGISTERED_UNDECODED', 'known clip range registered');
eq(H.getClipRange('MotionArea_1_2.clips').status, 'MISSING', 'unknown clip range refuses');
check(REGISTRY.clips.gooSubsetOfPimp === true, 'GOO 42 subset of Pimp 60');
eq(REGISTRY.clips.pimpOnlyRanges, 18, 'Pimp-only ranges = 18');
eq(REGISTRY.clips.decoded, 0, 'no decoded moves claimed');

// refuse accessors
for (const bad of ['nope', 'jcw_lunacy', 'gm_construct']) {
  eq(H.getArena(bad).status, 'MISSING', 'unknown arena refuses: ' + bad);
}
for (const bad of ['0095', '3010', '4133', '9501', '9700', '9701', '9702', '9703', '9999']) {
  eq(H.getWeapon(bad).status, 'MISSING', 'unconverted/propmap-only weapon refuses: ' + bad);
}
for (const cak of ['T-MAX_ARENAS_JCW_and_KAOS.cak', 'gm_construct.cak', 'CleanSuds.cak', 'nope.cak']) {
  eq(H.getCakGeometry(cak).status, 'MISSING', '.cak geometry refuses: ' + cak);
}
eq(H.getStardomProfile('STARDOM DREAM QUEENDOM 2025_344').status, 'MISSING', 'Stardom profile refuses');
eq(H.getStardomProfile('anything').status, 'MISSING', 'any Stardom profile refuses');

// 3. fragment shape
check(!/<!DOCTYPE|<html|<body/i.test(html), 'brick is a fragment (no DOCTYPE/html/body)');
check(html.includes('<!-- BANNON · PWM HAUL —'), 'brick carries its marker header');

// 4. append simulation
const APPEND = path.join(HERE, 'append_pwm_haul.py');
const fakeEngine = path.join(HERE, '.tmp_fake_engine.html');
fs.writeFileSync(fakeEngine, '<!-- BANNON · ENGINE -->\n');
function appendRun(args) {
  return execFileSync('python3', [APPEND, '--engine', fakeEngine].concat(args), { encoding: 'utf8' });
}
let out = appendRun(['--check']);
check(out.includes('WOULD append'), '--check reports WOULD append on fresh engine');
appendRun(['--run']);
let engine = fs.readFileSync(fakeEngine, 'utf8');
eq((engine.match(/<!-- BANNON · PWM HAUL —/g) || []).length, 1, 'marker exactly x1 after run');
check(engine.includes('BANNON_PWM_HAUL'), 'brick content appended');
out = appendRun(['--check']);
check(out.includes('already-has'), '--check reports already-has after run');
appendRun(['--run']);
engine = fs.readFileSync(fakeEngine, 'utf8');
eq((engine.match(/<!-- BANNON · PWM HAUL —/g) || []).length, 1, 'second run appends nothing');
fs.unlinkSync(fakeEngine);
fs.unlinkSync(tmpJs);

console.log(pass + ' checks passed.');
if (process.exitCode) console.error('HARNESS FAILED'); else console.log('PWM HAUL HARNESS GREEN');
