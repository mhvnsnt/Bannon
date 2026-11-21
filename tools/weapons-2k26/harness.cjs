#!/usr/bin/env node
/* BANNON_WEAPONS_2K harness — loads ONLY payload/src/modules/BANNON_WEAPONS_2K.js
   in a node vm sandbox with stubbed THREE / scene / fighters / BANNON_WEAPONS /
   BANNON_PROPS. Asserts: loads with 0 errors, registers 59 weapons, spawns,
   break-state transitions fire at thresholds, ladder registers climbable,
   thumbtack zone damages falling fighters, table/ladder force breaks work.
   NOT an in-game playthrough — the parent runs final assembled verification.
   Usage: node tools/weapons-2k26/harness.cjs   (from the repo root, or pass
   the brick path as argv[2]) */
'use strict';
const fs = require('fs');
const path = require('path');
const vm = require('vm');

const BRICK = process.argv[2] ||
  path.join(__dirname, '..', '..', 'src', 'modules', 'BANNON_WEAPONS_2K.js');
const src = fs.readFileSync(BRICK, 'utf8');

let pass = 0, fail = 0;
const failures = [];
function ok(cond, name, extra) {
  if (cond) { pass++; console.log('  PASS  ' + name); }
  else { fail++; failures.push(name); console.log('  FAIL  ' + name + (extra ? ' — ' + extra : '')); }
}
function eq(a, b, name) { ok(a === b, name, 'expected ' + JSON.stringify(b) + ', got ' + JSON.stringify(a)); }

// ---- stubs ----
const announceLog = [], bloodLog = [], dustLog = [], dmgLog = [], propRegs = [];
const loadedUrls = []; // every URL the fake GLTFLoader was asked for
let failUrls = []; // URLs the fake loader should 404 (interim-fallback test)
function fakeVec() { return { x: 0, y: 0, z: 0, set(x, y, z) { this.x = x; this.y = y; this.z = z; return this; } }; }
function fakeObj() {
  return {
    traverse(fn) { fn({ isMesh: true }); },
    scale: { setScalar() {} },
    position: { set() {} },
    rotation: { z: 0 },
    visible: true,
    add() {}
  };
}
class FakeBox3 {
  setFromObject() { this.min = { x: -0.5, y: 0, z: -0.5 }; this.max = { x: 0.5, y: 1, z: 0.5 }; return this; }
  getSize(v) { v.x = 1; v.y = 1; v.z = 1; return v; }
  getCenter(v) { v.x = 0; v.y = 0.5; v.z = 0; return v; }
}
class FakeLoader {
  load(url, onLoad, onProgress, onError) { // synchronous fake load — the harness is not testing GLTFLoader
    loadedUrls.push(url);
    if (failUrls.some((f) => url.indexOf(f) !== -1)) {
      if (onError) onError(new Error('404 ' + url));
      return;
    }
    onLoad({ scene: fakeObj() });
  }
}
const sandbox = {
  console, setInterval, clearInterval, performance,
  window: null, // self-reference set below
  document: { addEventListener() {} },
  THREE: { Vector3: fakeVec, Box3: FakeBox3, Group: fakeObj, GLTFLoader: FakeLoader },
  scene: { add() {} },
  fighters: [],
  announce(msg, sub) { announceLog.push([msg, sub]); },
  applyDamage(t, amt, atk, mv, crit) { dmgLog.push({ t, amt, mv }); if (t) t.hp = Math.max(0, (t.hp == null ? 100 : t.hp) - amt); },
  spawnMatDust(x, z, n) { dustLog.push([x, z, n]); },
  spawnSpark(x, y, z) { dustLog.push(['spark', x, y, z]); },
  BANNON_WEAPONS: { db: {}, items: [] },
  BANNON_PROPS: {
    register(type, x, z, opts) { const p = { type, x, z, opts, state: opts && opts.state }; propRegs.push(p); return p; },
    setState(p, s) { if (p) p.state = s; },
    setObjective() {}
  },
  __spawnBlood(x, y, z, n, f) { bloodLog.push([x, y, z, n, f]); }
};
sandbox.window = sandbox;
sandbox.window.BANNON_WEAPONS = sandbox.BANNON_WEAPONS;
sandbox.window.BANNON_PROPS = sandbox.BANNON_PROPS;
sandbox.window.__spawnBlood = sandbox.__spawnBlood;
sandbox.window.MODEL_CDN_BASE = '';
vm.createContext(sandbox);

console.log('== BANNON_WEAPONS_2K harness ==');
console.log('brick: ' + BRICK + ' (' + src.length + ' bytes)');

// ---- 1. load, 0 errors ----
let loadErr = null;
try { vm.runInContext(src, sandbox, { filename: 'BANNON_WEAPONS_2K.js' }); }
catch (e) { loadErr = e; }
ok(!loadErr, 'brick loads with 0 errors', loadErr && loadErr.stack);
const W2K = sandbox.window.BANNON_WEAPONS_2K;
ok(!!W2K, 'window.BANNON_WEAPONS_2K exists');
if (!W2K) { console.log('ABORT: brick did not load'); process.exit(1); }

// ---- 2. data table ----
const keys = Object.keys(W2K.WEAPONS);
eq(keys.length, 59, 'WEAPONS table has 59 entries');
let tableOk = true;
for (const k of keys) {
  const w = W2K.WEAPONS[k];
  if (!w.glb || !w.label || !w.cls || w.mass == null || w.reach == null || !w.states || !w.states.length) { tableOk = false; console.log('    bad entry: ' + k); }
}
ok(tableOk, 'every WEAPONS entry has glb/label/cls/mass/reach/states');
eq(W2K.WEAPONS.K2K_STEEL_CHAIR.states.length, 4, 'chair has 4 break states (intact/dented/broken/shattered)');
eq(W2K.WEAPONS.K2K_KENDO_STICK.states.length, 3, 'kendo has 3 break states (intact/damaged/broken)');
eq(W2K.WEAPONS.K2K_TABLE.states[1][2], 'N', 'table break is force-based (N)');
eq(W2K.WEAPONS.K2K_TABLE.states[1][1], 350, 'table break threshold 350N');

// ---- 3. resolveKey ----
eq(W2K.resolveKey('STEEL CHAIR'), 'K2K_STEEL_CHAIR', "resolveKey('STEEL CHAIR')");
eq(W2K.resolveKey(4), 'K2K_STEEL_CHAIR', 'resolveKey(4) prop id');
eq(W2K.resolveKey('K2K_BAT'), 'K2K_BAT', "resolveKey('K2K_BAT')");
eq(W2K.resolveKey('nope-not-a-weapon'), null, 'resolveKey unknown -> null');

// ---- 4. registerAll ----
const nReg = W2K.registerAll();
eq(nReg, 59, 'registerAll registers 59 weapons into BANNON_WEAPONS.db');
const db = sandbox.BANNON_WEAPONS.db;
ok(db.K2K_STEEL_CHAIR && db.K2K_STEEL_CHAIR._2k === true, 'db entry carries _2k:true');
ok(db.K2K_STEEL_CHAIR && db.K2K_STEEL_CHAIR._cls === 'furniture', 'db entry carries _cls');
eq(db.K2K_TABLE && db.K2K_TABLE.prop, 'table', '2K26 table registers with prop:table');
eq(db.K2K_LADDER && db.K2K_LADDER.prop, 'ladder', '2K26 ladder registers with prop:ladder');
eq(W2K.registerAll(), 0, 'registerAll is idempotent (2nd call registers 0)');

// ---- 5. spawn + break-state machine (chair, 4 states) ----
const breaks = [];
W2K.onBreak((ev) => breaks.push(ev.from + '->' + ev.to));
const chair = W2K.spawnWeapon('K2K_STEEL_CHAIR', 1, 1);
ok(!!chair, 'spawnWeapon(chair) returns an item');
ok(chair.loaded === true, 'chair loads via fake GLTFLoader');
ok(sandbox.BANNON_WEAPONS.items.includes(chair), 'chair is in BANNON_WEAPONS.items');
eq(chair.integrity, 30, 'chair integrity 30 (placeholder)');
eq(chair.breakState, 'intact', 'chair starts intact');
chair.integrity = 20; W2K._tick(0.05); // 20/30 = 0.667 -> still intact (dented at <=0.66)
eq(chair.breakState, 'intact', 'chair intact at 0.667 fraction');
chair.integrity = 19; W2K._tick(0.05); // 0.633 -> dented
eq(chair.breakState, 'dented', 'chair dents at 0.633 fraction');
ok(chair.broken === false, 'dented chair is NOT broken (intermediate state)');
chair.integrity = 9; W2K._tick(0.05); // 9/30 = 0.30 <= 0.33 -> broken (intermediate)
eq(chair.breakState, 'broken', 'chair breaks at 0.30 fraction');
ok(chair.broken === false, 'intermediate broken chair still usable (not terminal)');
chair.integrity = 0; W2K._tick(0.05); // 0 -> shattered (final)
eq(chair.breakState, 'shattered', 'chair shatters at 0');
ok(chair.broken === true, 'shattered chair is terminal (broken=true)');
eq(breaks.join(','), 'intact->dented,dented->broken,broken->shattered', 'onBreak fired the full 4-state sequence');

// ---- 6. kendo (3 states, damaged intermediate) ----
const kendo = W2K.spawnWeapon('K2K_KENDO_STICK', 2, 2);
kendo.integrity = 1; W2K._tick(0.05); // 1/2 = 0.5 -> damaged
eq(kendo.breakState, 'damaged', 'kendo damaged at 0.5 fraction');
kendo.integrity = 0; W2K._tick(0.05);
eq(kendo.breakState, 'broken', 'kendo breaks at 0 (final)');
ok(kendo.broken === true, 'broken kendo is terminal');

// ---- 7. breakWeapon (forced) ----
const bat = W2K.spawnWeapon('K2K_BASEBALL_BAT', 3, 3);
ok(W2K.breakWeapon(bat.id) === true, 'breakWeapon forces a break');
eq(bat.breakState, 'broken', 'forced break reaches the final state');
ok(bat.broken === true, 'forced break sets broken=true');
ok(W2K.breakWeapon(bat.id) === false, 'breakWeapon on an already-broken weapon is a no-op');
ok(W2K.breakWeapon(999999) === false, 'breakWeapon on an unknown id is a no-op');

// ---- 8. table force break ----
const table = W2K.spawnWeapon('K2K_TABLE', 0, 4.6);
ok(!!table, 'spawnWeapon(table) returns an item');
ok(W2K.applyForce(table, 200) === false, '200N does not break the table');
ok(table.broken === false, 'table intact after 200N');
ok(W2K.applyForce(table, 400) === true, '400N breaks the table (>350N)');
ok(table.broken === true && table.breakState === 'broken', 'table broken after 400N');
ok(propRegs.some((p) => p.type === 'table'), 'table registered in BANNON_PROPS');

// ---- 9. ladder: climbable registration + force break ----
const ladder = W2K.spawnWeapon('K2K_LADDER', -6, 0.5);
ok(!!ladder, 'spawnWeapon(ladder) returns an item');
ok(propRegs.some((p) => p.type === 'ladder' && p.state === 'upright'), 'ladder registered in BANNON_PROPS as upright (climbable)');
ok(W2K.applyForce(ladder, 400) === false, '400N does not break the ladder (<500N)');
ok(W2K.applyForce(ladder, 600) === true, '600N breaks the ladder (>500N)');

// ---- 10. thumbtacks zone ----
const zone = W2K.pourThumbtacks(0, 0);
ok(!!zone && zone._tackZone === true, 'pourThumbtacks creates a zone');
const faller = {
  hp: 100, poise: 100, isPlayer: true, opts: { name: 'TESTER' },
  _y: 2.0,
  worldJoint() { return { x: 0, y: this._y, z: 0 }; }
};
sandbox.fighters.push(faller);
W2K._tick(0.05); // first tick seeds the prev-position (y=2.0)
faller._y = 1.0; W2K._tick(0.05); // fall: vy = (1.0-2.0)/0.05 = -20
const hpAfter = faller.hp;
ok(hpAfter < 100, 'falling fighter in the tack zone takes damage', 'hp=' + hpAfter);
ok(dmgLog.some((d) => d.mv && d.mv.name === 'THUMBTACKS'), 'applyDamage called with THUMBTACKS move');
ok(bloodLog.length >= 1, 'blood spawns on a tack landing');

// ---- 11. no-GL degrade ----
const savedTHREE = sandbox.THREE;
delete sandbox.THREE;
const nogl = W2K.spawnWeapon('K2K_SLEDGEHAMMER', 0, 0);
ok(!!nogl && nogl._nogl === true, 'spawnWeapon without THREE returns a data-only item');
sandbox.THREE = savedTHREE;

// ---- 12. stackTables ----
const t1 = W2K.spawnWeapon('K2K_TABLE', 5, 5);
const t2 = W2K.spawnWeapon('K2K_STACKABLE_TABLE', 6, 6);
ok(W2K.stackTables(t2.id, t1.id) === true, 'stackTables stacks one table on another');
ok(W2K.stackTables(t2.id, t1.id) === true, 'stackTables is repeatable (idempotent-ish)');

// ---- 13. spawnAll (runs on the first _tick; the brick's own interval
// never fires mid-run because the harness is synchronous) ----
const spawned = W2K.listWeapons();
let spawnSpotsOk = true;
for (const s of W2K.SPAWNS) {
  const hit = spawned.some((it) => it._2kKey === s[0] && it.home[0] === s[1] && it.home[1] === s[2]);
  if (!hit) { spawnSpotsOk = false; console.log('    missing default spawn: ' + s[0] + ' @ ' + s[1] + ',' + s[2]); }
}
ok(spawnSpotsOk, 'spawnAll spawned all 12 default ringside weapons at their spots');
const nBefore = W2K.listWeapons().length;
W2K._tick(0.05);
eq(W2K.listWeapons().length, nBefore, 'spawnAll runs once (no duplicate spawns on later ticks)');

// ---- 14. getWeapon / listWeapons ----
ok(W2K.getWeapon(chair.id) === chair, 'getWeapon returns the item by id');
ok(W2K.getWeapon(424242) === null, 'getWeapon unknown id -> null');
ok(Array.isArray(W2K.listWeapons()) && W2K.listWeapons().length >= 12, 'listWeapons returns the item list');

// ---- 15. interim fallback: real chair GLB 404s -> interim loads ----
failUrls = ['0004-dent-able-chair-black'];
const nUrlsBefore = loadedUrls.length;
const chair2 = W2K.spawnWeapon('K2K_STEEL_CHAIR', 7, 7);
ok(!!chair2 && chair2.loaded === true, 'chair still loads when the real GLB 404s (interim fallback)');
const newUrls = loadedUrls.slice(nUrlsBefore);
ok(newUrls.some((u) => u.indexOf('arena-chair-interim.glb') !== -1), 'interim chair GLB was requested after the real 404', 'urls=' + newUrls.join(','));
failUrls = [];

W2K._stop();
console.log('\n== RESULT: ' + pass + ' passed, ' + fail + ' failed ==');
if (fail) { console.log('failures: ' + failures.join('; ')); process.exit(1); }
process.exit(0);
