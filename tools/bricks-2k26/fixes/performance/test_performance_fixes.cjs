#!/usr/bin/env node
/* Bannon performance fixes — headless tests.
 * Loads each fragment's pure decision logic (module.exports) with stubs for
 * window/document, and asserts the fix behavior. No engine, no browser, no
 * phone needed. Run: node test_performance_fixes.cjs
 * What this PROVES: the decision logic in the patches (dedupe, preload gate,
 * Lambert swap, tier start, crowd projection, caster rules, warm scope,
 * PWA files, camera rules). What it does NOT prove (stated per fix in
 * PERFORMANCE_NOTES.md): live FPS, first-bind time, census totals — those
 * need the fresh phone_play census + the owner's phone (?boottime/?perf).
 */
'use strict';
const fs = require('fs');
const path = require('path');
const assert = require('assert');

const DIR = __dirname;
/* REPO VARIANT: sw.js + bannon.webmanifest live at the REPO ROOT, not in
   this folder. ROOT = walk up from this file until BANNON_v150.html
   exists. Fragments + splice script live in this same directory.
   Derived by exact-string replacement (make_repo_variants.py) —
   logic unchanged, same 45 checks. */
function findRepoRoot(start){
  let d = path.resolve(start);
  for (let i = 0; i < 12; i++){
    if (fs.existsSync(path.join(d, 'BANNON_v150.html'))) return d;
    const up = path.dirname(d);
    if (up === d) break;
    d = up;
  }
  throw new Error('repo root not found: no BANNON_v150.html above ' + start);
}
const ROOT = findRepoRoot(DIR);
let pass = 0, fail = 0;
function check(name, fn){
  try { fn(); pass++; console.log('PASS ' + name); }
  catch (e){ fail++; console.log('FAIL ' + name + ' — ' + e.message); }
}
function load(name){
  return require(path.join(DIR, name));
}

/* --- P0-1: dedupe --- */
const p01 = load('_frag_P0-1_DEDUPE_GLB.js');
check('P01: same side+url twice inside window -> dedupe', () => {
  p01.record('p1', 'a.glb', 1000);
  assert.strictEqual(p01.shouldDedupe('p1', 'a.glb', 2000), true);
});
check('P01: different side, same url -> allowed', () => {
  assert.strictEqual(p01.shouldDedupe('p2', 'a.glb', 2000), false);
});
check('P01: same side, different url -> allowed (replaces)', () => {
  p01.record('p1', 'b.glb', 3000);
  assert.strictEqual(p01.shouldDedupe('p1', 'a.glb', 4000), false);
  assert.strictEqual(p01.shouldDedupe('p1', 'b.glb', 4000), true);
});
check('P01: in-flight older than 45 s -> allowed again', () => {
  assert.strictEqual(p01.shouldDedupe('p1', 'b.glb', 3000 + 45001), false);
});
check('P01: stale guard allows finished parse for SAME url', () => {
  assert.strictEqual(p01.staleGuardAllows(2, 3, true, true), true);
});
check('P01: stale guard discards finished parse for DIFFERENT url', () => {
  assert.strictEqual(p01.staleGuardAllows(2, 3, false, true), false);
});
check('P01: current reqId always allowed', () => {
  assert.strictEqual(p01.staleGuardAllows(3, 3, false, true), true);
});

/* --- P0-2: streaming preload gate --- */
const p02 = load('_frag_P0-2_STREAMING_PRELOAD.js');
const ROSTER105 = Array.from({ length: 105 }, (_, i) => 'char' + i + '.glb');
check('P02: queue with no match set is the menu pair only (2)', () => {
  const q = p02.queueFor(p02.MENU_PAIR, []);
  assert.deepStrictEqual(q, p02.MENU_PAIR);
  assert.ok(q.length <= p02.MAX_PRELOAD);
});
check('P02: queue with a match set is menu pair + match pair (4 max)', () => {
  const q = p02.queueFor(p02.MENU_PAIR, ['m1.glb', 'm2.glb']);
  assert.strictEqual(q.length, 4);
  assert.ok(q.includes('assets/models/BANNON_rigged.glb'));
});
check('P02: 105 roster urls never enter the queue', () => {
  const q = p02.queueFor(p02.MENU_PAIR, ['m1.glb', 'm2.glb']);
  assert.strictEqual(q.filter((u) => ROSTER105.includes(u)).length, 0);
  assert.strictEqual(p02.isAllowed('char42.glb', q), false);
});
check('P02: 0 roster GLBs queued before a pick', () => {
  assert.strictEqual(p02.rosterQueuedBeforePick(p02.queueFor(p02.MENU_PAIR, [])), 0);
});

/* --- P0-3: Lambert swap --- */
const p03 = load('_frag_P0-3_LAMBERT_SWAP.js');
const std = (extra) => Object.assign({ type: 'MeshStandardMaterial', map: { id: 1 } }, extra);
check('P03: map-carrying non-fighter Standard swaps to Lambert', () => {
  assert.strictEqual(p03.shouldSwapToLambert(std({ normalMap: {}, roughnessMap: {} }), false), true);
});
check('P03: map-carrying non-fighter swaps and DROPS pbr maps, KEEPS map', () => {
  const m = std({ normalMap: {}, metalnessMap: {}, aoMap: {}, envMap: {} });
  assert.deepStrictEqual(p03.droppedMaps(m).sort(), ['aoMap', 'envMap', 'metalnessMap', 'normalMap']);
  assert.deepStrictEqual(p03.keptMaps(m), ['map']);
});
check('P03: fighter (skinned / __isFighter) stays PBR', () => {
  assert.strictEqual(p03.shouldSwapToLambert(std({}), true), false);
});
check('P03: Basic material never swaps (already unlit)', () => {
  assert.strictEqual(p03.shouldSwapToLambert({ type: 'MeshBasicMaterial' }, false), false);
});
check('P03: multi-material mesh never swaps', () => {
  assert.strictEqual(p03.shouldSwapToLambert(std({ isMultiMaterial: true }), false), false);
});

/* --- P0-4: tier start --- */
const p04 = load('_frag_P0-4_TIER_START.js');
check('P04: (pointer: coarse) device opens at POTATO (4)', () => {
  assert.strictEqual(p04.guessTierFor({ coarsePointer: true }), 4);
});
check('P04: touch mobile UA opens at POTATO (4)', () => {
  assert.strictEqual(p04.guessTierFor({ mobileUA: true, touchPoints: 5 }), 4);
});
check('P04: desktop 8 cores opens at FULL (0)', () => {
  assert.strictEqual(p04.guessTierFor({ cores: 8 }), 0);
});
check('P04: climb needs >48 FPS for 6 windows, never dropped', () => {
  assert.strictEqual(p04.climbAllowed(49, 6, false, 4, false), true);
  assert.strictEqual(p04.climbAllowed(48, 6, false, 4, false), false);
  assert.strictEqual(p04.climbAllowed(60, 5, false, 4, false), false);
  assert.strictEqual(p04.climbAllowed(60, 6, true, 4, false), false);
});
check('P04: phone climb stops at LOW (tier 3) — 4->3 ok, 3->2 blocked', () => {
  assert.strictEqual(p04.climbAllowed(60, 6, false, 4, true), true);
  assert.strictEqual(p04.climbAllowed(60, 6, false, 3, true), false);
});
check('P04: composer settled check flags a drift', () => {
  assert.strictEqual(p04.composerSettled(2.5, 1.0).settled, false);
  assert.strictEqual(p04.composerSettled(1.0, 1.0).settled, true);
});

/* --- P1-6: crowd impostors --- */
const p16 = load('_frag_P1-6_CROWD_IMPOSTORS.js');
check('P16: far fan 122 tris -> 2-tri billboard', () => {
  assert.strictEqual(p16.fanTris('farFan'), 122);
  assert.strictEqual(p16.fanTris('billboard'), 2);
});
check('P16: low crowd 203,355 -> ~58k with impostors (295 near, 1,205 far, ~120 phones)', () => {
  const r = p16.projectedCrowd(295, 1205, 120);
  assert.ok(Math.abs(r.before - 203355) < 100, 'before=' + r.before);
  assert.ok(r.after < 60000, 'after=' + r.after);
  assert.ok(r.after > 55000, 'after=' + r.after);
});
check('P16: near fans unchanged by the impostor (186 each)', () => {
  const r = p16.projectedCrowd(295, 1205, 0);
  assert.strictEqual(r.after - 1205 * 2, 295 * 186);
});
check('P16: bob writes at 30 Hz (even frames only)', () => {
  assert.strictEqual(p16.shouldWriteBob(0), true);
  assert.strictEqual(p16.shouldWriteBob(1), false);
  assert.strictEqual(p16.shouldWriteBob(2), true);
});
check('P16: the splice carries the bob-wrap edit (writes gated, not just the flag)', () => {
  const splice = fs.readFileSync(path.join(DIR, 'splice_performance_fixes.py'), 'utf8');
  assert.ok(splice.includes("'P16-bob-wrap'"), 'P16-bob-wrap edit present');
  assert.ok(splice.includes('if (armsThisFrame){'), 'bob loop wrapped on armsThisFrame');
  assert.ok(splice.includes('rec.im.instanceMatrix.array[rec.i*16+13] = rec.baseY + dy;'), 'bob write inside the wrap');
});
check('P16: far/near split at r > 16 m', () => {
  assert.strictEqual(p16.isFarFan(16.1), true);
  assert.strictEqual(p16.isFarFan(16), false);
});

/* --- P1-10: shadow / caster rules --- */
const p110 = load('_frag_P1-10_SHADOW_CASTERS.js');
check('P110: fighter casts shadow', () => {
  assert.strictEqual(p110.casterRule({ isFighter: true }).castShadow, true);
});
check('P110: ring casts shadow', () => {
  assert.strictEqual(p110.casterRule({ isRing: true }).castShadow, true);
});
check('P110: arena / prop mesh never casts', () => {
  assert.strictEqual(p110.casterRule({}).castShadow, false);
});
check('P110: skinned mesh keeps frustumCulled=false (bind-pose bounds)', () => {
  assert.strictEqual(p110.casterRule({ isSkinned: true }).frustumCulled, false);
});
check('P110: non-skinned mesh is cullable again', () => {
  assert.strictEqual(p110.casterRule({}).frustumCulled, true);
});
check('P110: phone shadow config is 1024 PCF, OFF', () => {
  assert.deepStrictEqual(p110.shadowConfig(true), { size: 1024, type: 'PCF', enabled: false });
  assert.deepStrictEqual(p110.shadowConfig(false), { size: 1024, type: 'PCF', enabled: true });
});
check('P110: fragment carries 8 text edits for the splice', () => {
  assert.strictEqual(p110.TEXT_EDITS.length, 8);
});

/* --- P1-11: warm off the bell --- */
const p111 = load('_frag_P1-11_WARM_OFF_BELL.js');
check('P111: warm set is roster + match pools only; global combat clips excluded', () => {
  const r = p111.warmScope(['clipA'], ['zone1'], ['walk1'], ['taunt1'], ['clipA', 'globalX', 'globalY']);
  assert.ok(r.warm.includes('clipA') && r.warm.includes('zone1'));
  assert.deepStrictEqual(r.excludedGlobal, ['globalX', 'globalY']);
});
check('P111: fetch budget is <40 in first 30 s (240 fails, 39 passes)', () => {
  assert.strictEqual(p111.fetchBudgetOk(240), false);
  assert.strictEqual(p111.fetchBudgetOk(39), true);
});
check('P111: roster_movesets + mdickie/move tables defer to first editor open', () => {
  assert.strictEqual(p111.shouldDeferTable('assets/moves/roster_movesets.json'), true);
  assert.strictEqual(p111.shouldDeferTable('assets/moves/mdickie_moves.json'), true);
  assert.strictEqual(p111.shouldDeferTable('assets/moves/move_variants.json'), true);
  assert.strictEqual(p111.shouldDeferTable('assets/moves/moveset_schema.json'), false);
});

/* --- P2-12: PWA files --- */
check('P212: sw.js exists, versioned, precaches shell + vendor only (no fighters)', () => {
  const sw = fs.readFileSync(path.join(ROOT, 'sw.js'), 'utf8');
  assert.ok(sw.includes('bannon-v150-1'), 'versioned cache name');
  assert.ok(sw.includes('BANNON_v150.html'), 'engine shell precached');
  assert.ok(sw.includes('assets/vendor/three.min.js'), 'vendor precached');
  assert.ok(!/char\d+\.glb/.test(sw), 'no roster GLB precached');
  /* Fighters are NOT precached (streaming §3f: precache = shell + vendor +
     manifest + icons). The boot pair is PINNED in the runtime cache instead. */
  const precache = sw.slice(sw.indexOf('var PRECACHE'), sw.indexOf('];', sw.indexOf('var PRECACHE')));
  assert.ok(!precache.includes('.glb'), 'no fighter GLB in PRECACHE');
});
check('P212: resident set is pinned, never evicted (boot pair + default arena)', () => {
  const sw = fs.readFileSync(path.join(ROOT, 'sw.js'), 'utf8');
  assert.ok(sw.includes('RESIDENT_PINS'), 'pin list present');
  assert.ok(sw.includes('assets/models/BANNON_rigged.glb'), 'boot pair pinned (BANNON)');
  assert.ok(sw.includes('assets/models/VIPER.glb'), 'boot pair pinned (VIPER)');
  assert.ok(sw.includes('assets/reference/wwe2k19/glb/arenas/arstadium00029.glb'), 'default arena shell pinned');
  assert.ok(sw.includes('assets/reference/wwe2k19/glb/arenas/arfloor00062.glb'), 'default arena floor pinned');
  assert.ok(sw.includes('function isResident'), 'isResident suffix match present');
  assert.ok(sw.includes("d.type === 'bannon-pin-resident'"), 'runtime pin update via postMessage');
  assert.ok(sw.includes('evictable'), 'trimCache evicts non-resident only');
});
check('P212: manifest is a real Web App Manifest (not the deploy inventory)', () => {
  const m = JSON.parse(fs.readFileSync(path.join(ROOT, 'bannon.webmanifest'), 'utf8'));
  assert.strictEqual(m.name, 'BANNON');
  assert.strictEqual(m.short_name, 'BANNON');
  assert.strictEqual(m.start_url, './BANNON_v150.html');
  assert.ok(['fullscreen', 'standalone'].includes(m.display), 'display=' + m.display);
  assert.ok(Array.isArray(m.icons) && m.icons.length >= 2, 'icons present');
  assert.ok(m.icons.some((i) => i.sizes === '512x512'), '512 icon present');
  assert.ok(!('engine_sha256' in m) && !('files' in m), 'no deploy-inventory keys');
});
check('P212: register fragment node --check clean', () => {
  const { execSync } = require('child_process');
  execSync('node --check ' + path.join(DIR, '_frag_P2-12_PWA_REGISTER.js'), { stdio: 'pipe' });
});

/* --- P2-15: camera on phones --- */
const p215 = load('_frag_P2-15_CAMERA_PHONE.js');
check('P215: phone camera is pr 1.0, shadows off, bloom off, far 40, grade kept', () => {
  assert.deepStrictEqual(p215.phoneCameraSettings(),
    { pr: 1.0, maxPr: 1.25, shadows: false, bloom: false, far: 40, keepGrade: true });
});
check('P215: phone climb to 1.25 max only after >48 FPS for 6 windows', () => {
  assert.strictEqual(p215.climbAllowedPhone(49, 6, false, 4), true);
  assert.strictEqual(p215.climbAllowedPhone(40, 6, false, 4), false);
  assert.strictEqual(p215.climbAllowedPhone(60, 6, false, 3), false);
});

/* --- all fragments node --check clean --- */
check('ALL: every fragment passes node --check', () => {
  const { execSync } = require('child_process');
  fs.readdirSync(DIR).filter((f) => f.startsWith('_frag_') && f.endsWith('.js')).forEach((f) => {
    execSync('node --check ' + path.join(DIR, f), { stdio: 'pipe' });
  });
});

console.log(`\n${pass} passed, ${fail} failed`);
process.exit(fail ? 1 : 0);
