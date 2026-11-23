#!/usr/bin/env node
/* ring_assembly_truth.cjs — truth harness for BANNON_RING_ASSEMBLY.
   The executable proof that the ring is assembled from real data:
   it re-measures every ring GLB from disk and checks the assembly
   table matches, cross-checks the table against the 2K brick's own
   constants, verifies the per-show branding is complete and carries
   no WWE show names, and checks the engine files carry both bricks
   byte-identical and in the right order.
   Run: node tools/harness/ring_assembly_truth.cjs [--root <dir>]
        [--arena-dir <dir>]
   Defaults: root = the repo root (two levels up from this file),
   arena dir = <root>/assets/reference/wwe2k26/glb/arena. */
'use strict';
const fs = require('fs');
const path = require('path');
const vm = require('vm');

let pass = 0, fail = 0, skipped = 0;
const fails = [];
function ok(cond, name, extra){
  if (cond){ pass++; }
  else { fail++; fails.push(name + (extra !== undefined ? ' — ' + extra : '')); console.log('FAIL ' + name + (extra !== undefined ? ' — ' + extra : '')); }
}
function skip(name){ skipped++; console.log('SKIP ' + name); }
function near(a, b, eps){ return Math.abs(a - b) <= (eps || 1e-6); }
function near3(a, b, eps){
  return a && b && a.length === 3 && b.length === 3 &&
    near(a[0], b[0], eps) && near(a[1], b[1], eps) && near(a[2], b[2], eps);
}

/* ── args ── */
const args = process.argv.slice(2);
function argVal(name, def){
  const i = args.indexOf(name);
  return (i >= 0 && args[i + 1]) ? args[i + 1] : def;
}
const ROOT = path.resolve(argVal('--root', path.join(__dirname, '..', '..')));
const ARENA_DIR = path.resolve(argVal('--arena-dir', path.join(ROOT, 'assets', 'reference', 'wwe2k26', 'glb', 'arena')));
const RING2K = path.join(ROOT, 'tools', 'ring', 'BANNON_RING_2K.html');
const ASSEMBLY = path.join(ROOT, 'tools', 'ring', 'BANNON_RING_ASSEMBLY.html');
const ENG_A = path.join(ROOT, 'BANNON_v150.html');
const ENG_B = path.join(ROOT, 'BANNON_v150.src.html');

/* ── load both bricks in one vm (2K first, assembly second — the
      same order as the engine files) ── */
function loadBricks(){
  const store = {};
  const sandbox = {
    window: {},
    console: console,
    setInterval: function(){ return 0; },   /* no timers in the harness */
    clearInterval: function(){},
    document: { createElement: function(){ throw new Error('no DOM in harness'); },
                getElementById: function(){ return null; } },
    localStorage: {
      getItem: function(k){ return (k in store) ? store[k] : null; },
      setItem: function(k, v){ store[k] = String(v); },
      removeItem: function(k){ delete store[k]; }
    }
  };
  sandbox.window.localStorage = sandbox.localStorage;
  sandbox.window.console = console;
  vm.createContext(sandbox);
  for (const f of [RING2K, ASSEMBLY]){
    const html = fs.readFileSync(f, 'utf8');
    const m = html.match(/<script>([\s\S]*)<\/script>/);
    if (!m) throw new Error('no <script> in ' + f);
    vm.runInContext(m[1], sandbox, { filename: f });
  }
  return sandbox;
}
let SB = null, ASM = null, R2 = null;
try {
  SB = loadBricks();
  ASM = SB.window.BANNON_RING_ASSEMBLY;
  R2 = SB.window.BANNON_RING_2K;
  ok(!!ASM, 'assembly brick loads and exposes BANNON_RING_ASSEMBLY');
  ok(!!R2, '2K brick loads and exposes BANNON_RING_2K');
} catch (e){
  ok(false, 'bricks load in the harness vm', String(e && e.stack || e));
  console.log('\nring_assembly_truth: ' + pass + ' passed, ' + fail + ' failed');
  process.exit(1);
}

/* ── GLB bounding-box measurement (whole file, node transforms
      applied — the same measurement the table was built from) ── */
function matFromTRS(t, r, s){
  const x = r[0], y = r[1], z = r[2], w = r[3];
  const x2 = x + x, y2 = y + y, z2 = z + z;
  const xx = x * x2, xy = x * y2, xz = x * z2;
  const yy = y * y2, yz = y * z2, zz = z * z2;
  const wx = w * x2, wy = w * y2, wz = w * z2;
  const sx = s[0], sy = s[1], sz = s[2];
  return [
    (1 - (yy + zz)) * sx, (xy + wz) * sx, (xz - wy) * sx, 0,
    (xy - wz) * sy, (1 - (xx + zz)) * sy, (yz + wx) * sy, 0,
    (xz + wy) * sz, (yz - wx) * sz, (1 - (xx + yy)) * sz, 0,
    t[0], t[1], t[2], 1
  ];
}
function matMul(a, b){
  const out = new Array(16);
  for (let c = 0; c < 4; c++) for (let r = 0; r < 4; r++){
    let sum = 0;
    for (let k = 0; k < 4; k++) sum += a[k * 4 + r] * b[c * 4 + k];
    out[c * 4 + r] = sum;
  }
  return out;
}
function xformPoint(m, p){
  return [
    m[0] * p[0] + m[4] * p[1] + m[8] * p[2] + m[12],
    m[1] * p[0] + m[5] * p[1] + m[9] * p[2] + m[13],
    m[2] * p[0] + m[6] * p[1] + m[10] * p[2] + m[14]
  ];
}
function glbInfo(file){
  const buf = fs.readFileSync(file);
  const jsonLen = buf.readUInt32LE(12);
  const json = JSON.parse(buf.toString('utf8', 20, 20 + jsonLen));
  const nodes = json.nodes || [];
  const meshes = json.meshes || [];
  const accessors = json.accessors || [];
  const world = new Array(nodes.length);
  function nodeMatrix(n){
    if (n.matrix) return n.matrix.slice();
    return matFromTRS(n.translation || [0, 0, 0],
      n.rotation || [0, 0, 0, 1], n.scale || [1, 1, 1]);
  }
  function computeWorld(i, parentWorld){
    const w = parentWorld ? matMul(parentWorld, nodeMatrix(nodes[i])) : nodeMatrix(nodes[i]);
    world[i] = w;
    (nodes[i].children || []).forEach(c => computeWorld(c, w));
  }
  const scenes = json.scenes || [];
  const roots = ((scenes[json.scene || 0]) || {}).nodes || [];
  roots.forEach(r => computeWorld(r, null));
  let min = [Infinity, Infinity, Infinity], max = [-Infinity, -Infinity, -Infinity];
  let found = false;
  nodes.forEach((n, i) => {
    if (n.mesh === undefined || !world[i]) return;
    const mesh = meshes[n.mesh];
    (mesh.primitives || []).forEach(prim => {
      const posIdx = prim.attributes && prim.attributes.POSITION;
      if (posIdx === undefined) return;
      const acc = accessors[posIdx];
      if (!acc || !acc.min || !acc.max) return;
      for (let cx = 0; cx < 2; cx++) for (let cy = 0; cy < 2; cy++) for (let cz = 0; cz < 2; cz++){
        const p = xformPoint(world[i], [
          cx ? acc.max[0] : acc.min[0],
          cy ? acc.max[1] : acc.min[1],
          cz ? acc.max[2] : acc.min[2]
        ]);
        for (let k = 0; k < 3; k++){
          if (p[k] < min[k]) min[k] = p[k];
          if (p[k] > max[k]) max[k] = p[k];
        }
        found = true;
      }
    });
  });
  return { bbox: found ? { min, max,
      center: [(min[0] + max[0]) / 2, (min[1] + max[1]) / 2, (min[2] + max[2]) / 2],
      size: [max[0] - min[0], max[1] - min[1], max[2] - min[2]] } : null,
    images: (json.images || []).length,
    meshes: meshes.length };
}

/* read raw per-vertex accessor data (the bbox check above only needs
   accessor min/max, but the UV-band check in §12 needs real vertices) */
function glbAccessors(file){
  const buf = fs.readFileSync(file);
  const jsonLen = buf.readUInt32LE(12);
  const json = JSON.parse(buf.toString('utf8', 20, 20 + jsonLen));
  const binOff = 20 + jsonLen + 8;
  const COMP = { 5120: ['Int8', 1], 5121: ['UInt8', 1], 5122: ['Int16', 2],
    5123: ['UInt16', 2], 5125: ['UInt32', 4], 5126: ['Float', 4] };
  const N = { SCALAR: 1, VEC2: 2, VEC3: 3, VEC4: 4 };
  function read(i){
    const a = json.accessors[i];
    const bv = json.bufferViews[a.bufferView];
    const c = COMP[a.componentType];
    const n = N[a.type];
    const off = binOff + (bv.byteOffset || 0) + (a.byteOffset || 0);
    const stride = bv.byteStride || (n * c[1]);
    const out = [];
    for (let k = 0; k < a.count; k++){
      const row = [];
      for (let j = 0; j < n; j++)
        row.push(buf['read' + c[0] + 'LE'](off + k * stride + j * c[1]));
      out.push(row);
    }
    return out;
  }
  return { json, read };
}

/* ── 1. Table completeness ── */
const TABLE = ASM.RING_TABLE;
ok(TABLE && Array.isArray(TABLE.slots), 'RING_TABLE has a slots array');
ok(TABLE.slots.length === 14, '14 ring slots in the table', 'got ' + TABLE.slots.length);
const EXPECTED_INSTANCES = { RingMat: 1, Apron: 4, LED_Apron: 4, CornerPost: 4,
  LED_CornerPost: 1, Turnbuckle: 12, TurnbuckleCover: 12, Rope: 12,
  Barricade: 1, BarricadeScreen: 1, Stairs: 2, Floor: 1, FloorMattress: 1,
  Titantron: 1 };
TABLE.slots.forEach(s => {
  ok(!!s.slot && !!s.part && !!s.glb && !!s.placement && !!s.measured && !!s.provenance,
    'slot ' + s.slot + ' is complete (slot/part/glb/placement/measured/provenance)');
  ok(s.instances === EXPECTED_INSTANCES[s.slot],
    'slot ' + s.slot + ' has ' + EXPECTED_INSTANCES[s.slot] + ' instances', 'got ' + s.instances);
  ok(s.measured.size.every(v => v > 0), 'slot ' + s.slot + ' measured size is positive');
  ok(s.measured.min.every((v, i) => v < s.measured.max[i]), 'slot ' + s.slot + ' measured min < max');
  ok(near3(s.measured.center, [
    (s.measured.min[0] + s.measured.max[0]) / 2,
    (s.measured.min[1] + s.measured.max[1]) / 2,
    (s.measured.min[2] + s.measured.max[2]) / 2], 0.01),
    'slot ' + s.slot + ' centre is the midpoint of min/max');
  const f = path.join(ARENA_DIR, s.glb);
  ok(fs.existsSync(f), 'slot ' + s.slot + ' GLB exists in the arena dir', s.glb);
  if (s.variantGlb){
    ok(fs.existsSync(path.join(ARENA_DIR, s.variantGlb)),
      'slot ' + s.slot + ' variant GLB exists', s.variantGlb);
  }
});
ok(Array.isArray(TABLE.notPlaced) && TABLE.notPlaced.length === 3,
  '3 measured-but-not-placed parts are listed with reasons', 'got ' + (TABLE.notPlaced || []).length);
(TABLE.notPlaced || []).forEach(s => {
  ok(!!s.slot && !!s.why, 'not-placed ' + s.slot + ' has a reason');
});

/* ── 2. Re-measured GLBs match the table (the core proof) ── */
TABLE.slots.forEach(s => {
  const f = path.join(ARENA_DIR, s.glb);
  if (!fs.existsSync(f)) return;   /* already failed in §1 */
  let info = null;
  try { info = glbInfo(f); } catch (e){ ok(false, 'slot ' + s.slot + ' GLB parses', String(e)); return; }
  ok(!!info.bbox, 'slot ' + s.slot + ' GLB has measurable geometry');
  if (!info.bbox) return;
  ok(near3(info.bbox.min, s.measured.min, 0.01),
    'slot ' + s.slot + ' re-measured min matches the table',
    'disk [' + info.bbox.min.map(v => v.toFixed(3)) + '] table [' + s.measured.min + ']');
  ok(near3(info.bbox.max, s.measured.max, 0.01),
    'slot ' + s.slot + ' re-measured max matches the table',
    'disk [' + info.bbox.max.map(v => v.toFixed(3)) + '] table [' + s.measured.max + ']');
  ok(near3(info.bbox.center, s.measured.center, 0.01),
    'slot ' + s.slot + ' re-measured centre matches the table');
  ok(near3(info.bbox.size, s.measured.size, 0.01),
    'slot ' + s.slot + ' re-measured size matches the table');
});
/* the Full_A/B strips share one geometry (they differ by texture only) */
(function(){
  const a = path.join(ARENA_DIR, 'barricade_full_a.glb');
  const b = path.join(ARENA_DIR, 'barricade_full_b.glb');
  if (fs.existsSync(a) && fs.existsSync(b)){
    const ia = glbInfo(a), ib = glbInfo(b);
    ok(near3(ia.bbox.min, ib.bbox.min, 0.001) && near3(ia.bbox.max, ib.bbox.max, 0.001),
      'Full_A and Full_B share the same strip geometry');
  }
})();

/* ── 3. Table constants match the 2K brick's own constants ── */
const C = TABLE.constants;
ok(C.MAT_TOP === R2.MAT_TOP, 'MAT_TOP matches the 2K brick');
ok(C.RING_HALF_2K === R2.RING_HALF_2K, 'RING_HALF_2K matches the 2K brick');
ok(JSON.stringify(C.ROPE_Y) === JSON.stringify(R2.ROPE_Y), 'ROPE_Y matches the 2K brick');
ok(C.ROPE_SPAN_HALF === R2.ROPE_SPAN_HALF, 'ROPE_SPAN_HALF matches the 2K brick');
ok(C.BAR_X_2K === R2.BAR_X_2K, 'BAR_X_2K matches the 2K brick (measured 6.219)');
ok(C.BAR_Z_FRONT_2K === R2.BAR_Z_FRONT_2K, 'BAR_Z_FRONT_2K matches the 2K brick (measured 8.802)');
ok(C.BAR_Z_BACK_2K === R2.BAR_Z_BACK_2K, 'BAR_Z_BACK_2K matches the 2K brick (measured -8.559)');
ok(C.APRON_PLANE === R2.APRON_PLANE, 'APRON_PLANE matches the 2K brick (measured 3.03)');
ok(Array.isArray(C.STAIRS) && Array.isArray(R2.STAIRS) &&
   JSON.stringify(C.STAIRS) === JSON.stringify(R2.STAIRS), 'STAIRS table matches the 2K brick');
ok(C.BAR_X_2K === 6.219 && C.BAR_Z_FRONT_2K === 8.802 && C.BAR_Z_BACK_2K === -8.559,
  'barricade line is the MEASURED line, not the old 6.2/8.6/-8.5 hand values');
ok(C.APRON_PLANE === 3.03, 'apron plane is the MEASURED LED plane, not the old 2.97 hand value');

/* ── 4. Derived values are documented, not silent ── */
['ROPE_Y', 'APRON_PLANE'].forEach(k => {
  ok(typeof TABLE.derived[k] === 'string' && TABLE.derived[k].length > 20,
    'derived value ' + k + ' has a documented reason');
});
ok(!('MAT_TOP' in TABLE.derived) && !('BAR_X_2K' in TABLE.derived),
  'measured values are NOT listed as derived');
ok(!('STAIRS_X' in TABLE.derived) && !('STAIRS_Z' in TABLE.derived) &&
   !('STAIRS' in TABLE.derived),
  'stairs placement is NOT listed as derived (it is PropsSet source data now — §13)');

/* ── 5. Branding completeness: every show has everything ── */
const SHOWS = ASM.SHOWS;
ok(Array.isArray(SHOWS) && SHOWS.length === 7, '7 weekly shows in the table', 'got ' + SHOWS.length);
const HEX = /^#[0-9a-f]{6}$/i;
const arenaKeys = new Set();
SHOWS.forEach(s => {
  ok(!!s.id && !!s.name && !!s.brand && !!s.day && !!s.arenaKey && !!s.slogan,
    'show ' + s.id + ' has id/name/brand/day/arenaKey/slogan');
  ok(HEX.test(s.color1) && HEX.test(s.color2), 'show ' + s.id + ' has two valid hex colours');
  ok(!arenaKeys.has(s.arenaKey), 'show ' + s.id + ' arenaKey is unique', s.arenaKey);
  arenaKeys.add(s.arenaKey);
  ok(s.name.indexOf(s.day) === 0, 'show ' + s.id + ' name starts with its day', s.name);
});
/* every show's arenaKey resolves to a promotion (live presets or the
   fallback) so the LED glow always has a colour */
SHOWS.forEach(s => {
  SB.window.ARENA_PRESET = s.arenaKey;
  const ctx = ASM.resolveContext();
  ok(ctx.kind === 'show' && ctx.showId === s.id,
    'arena ' + s.arenaKey + ' resolves to show ' + s.id, 'got ' + ctx.kind + '/' + ctx.showId);
  ok(typeof ctx.tron === 'number', 'show ' + s.id + ' resolves a tron (LED glow) colour');
});
SB.window.ARENA_PRESET = undefined;

/* ── 6. No WWE show names in Bannon branding ── */
const DENY = ['205 Live', '205 LIVE', 'SmackDown', 'SMACKDOWN', 'WrestleMania',
  'WRESTLEMANIA', 'Monday Night Raw', 'MONDAY NIGHT RAW', 'NXT'];
let brandingText = '';
SHOWS.forEach(s => { brandingText += '\n' + s.name + '\n' + s.slogan + '\n' + s.brand; });
DENY.forEach(d => {
  ok(brandingText.indexOf(d) === -1, 'no WWE show name in show branding: ' + d);
});
/* the assembly brick's own source must not draw WWE show branding
   (the 2K brick's header may NAME the real 2K parts — that is
   provenance, not branding — so this check covers the assembly
   brick only) */
const asmSrc = fs.readFileSync(ASSEMBLY, 'utf8');
DENY.forEach(d => {
  ok(asmSrc.indexOf(d) === -1, 'no WWE show name in the assembly brick source: ' + d);
});

/* ── 7. Full_A/B are screen overlays, not standalone barricades ── */
const ring2kSrc = fs.readFileSync(RING2K, 'utf8');
(function(){
  const m = ring2kSrc.match(/function buildBarricade\(\)\{[\s\S]*?\n\}/);
  ok(!!m, 'buildBarricade exists in the 2K brick');
  if (!m) return;
  const body = m[0];
  ok(body.indexOf("barricadeGroup.add(cache['barricade_modern_led'])") !== -1,
    'buildBarricade ALWAYS adds the Modern_LED structure');
  ok(body.indexOf('screenStem') !== -1 && body.indexOf('cache[screenStem]') !== -1,
    'buildBarricade adds Full_A/B as a conditional screen strip');
  ok(body.indexOf("var stem = (barricadeVariant === 'full_a')") === -1,
    'the old whole-barricade variant switch is gone');
})();
/* the fabric apron uses the measured plane constant, not a literal */
ok(/APRON_PLANE/.test(ring2kSrc), 'the 2K brick uses the APRON_PLANE constant');
ok(ring2kSrc.indexOf('2.97') === -1, 'the old 2.97 hand value is gone from the 2K brick');
/* stairs is in the kit, and non-essential (the ring works without it) */
ok(/stairs:\s*'stairs\.glb'/.test(ring2kSrc), 'stairs is in the 2K brick GLBS map');
ok(/function buildStairs\(\)/.test(ring2kSrc), 'buildStairs exists in the 2K brick');
(function(){
  const m = ring2kSrc.match(/function buildStairs\(\)\{[\s\S]*?\n\}/);
  ok(!!m, 'buildStairs body found');
  if (!m) return;
  const body = m[0];
  ok(body.indexOf('STAIRS.length') !== -1, 'buildStairs places one instance per STAIRS entry');
  ok(/rotation\.y\s*=/.test(body), 'buildStairs yaws each step (rotation.y)');
  ok(body.indexOf('cloneSkinned') !== -1, 'buildStairs clones the skinned GLB for the second step');
  ok(body.indexOf('STAIRS_X') === -1 && body.indexOf('STAIRS_Z') === -1,
    'the old STAIRS_X/Z constants are gone from buildStairs');
})();
(function(){
  const m = ring2kSrc.match(/var ESSENTIAL = \[[^\]]*\]/);
  ok(!!m, 'ESSENTIAL list found');
  if (m) ok(m[0].indexOf('stairs') === -1, 'stairs is NOT essential (non-essential by design)');
})();

/* ── 8. Stairs: real model, textured, gated ── */
(function(){
  const f = path.join(ARENA_DIR, 'stairs.glb');
  ok(fs.existsSync(f), 'stairs.glb is in the arena dir');
  if (!fs.existsSync(f)) return;
  const info = glbInfo(f);
  ok(info.images >= 1, 'stairs.glb is textured (has an embedded image)', 'images: ' + info.images);
  ok(info.meshes === 1, 'stairs.glb is one mesh', 'meshes: ' + info.meshes);
  const gateF = path.join(ARENA_DIR, 'stairs.glb.gate.json');
  ok(fs.existsSync(gateF), 'stairs.glb.gate.json is in the arena dir');
  if (fs.existsSync(gateF)){
    try {
      const gate = JSON.parse(fs.readFileSync(gateF, 'utf8'));
      ok(gate.gate_pass === true, 'stairs gate passed');
      ok(gate.mcd === '0032_silver_stair_low.mcd', 'stairs gate names the 2K26 source .mcd');
    } catch (e){ ok(false, 'stairs gate.json parses', String(e)); }
  }
})();

/* ── 9. Engine files: both bricks, byte-identical, right order ── */
(function(){
  if (!fs.existsSync(ENG_A) || !fs.existsSync(ENG_B)){
    skip('engine files not present at this root — brick-region checks skipped');
    return;
  }
  const a = fs.readFileSync(ENG_A, 'utf8');
  const b = fs.readFileSync(ENG_B, 'utf8');
  function region(text, marker){
    const mi = text.indexOf(marker);
    if (mi === -1) return null;
    /* the region starts at the brick's own <!-- header, just before
       the title line the marker matched */
    const i = text.lastIndexOf('<!--', mi);
    if (i === -1) return null;
    const j = text.indexOf('</script>', mi);
    if (j === -1) return null;
    return text.slice(i, j + '</script>'.length);
  }
  const m2k = 'BANNON_RING_2K — the REAL WWE 2K26 ring kit';
  const mAsm = 'BANNON_RING_ASSEMBLY — the ring, assembled the way WWE 2K26';
  const r2a = region(a, m2k), r2b = region(b, m2k);
  const raa = region(a, mAsm), rab = region(b, mAsm);
  ok(!!r2a && !!r2b, '2K brick region present in both engine files');
  ok(!!raa && !!rab, 'assembly brick region present in both engine files');
  if (r2a && r2b) ok(r2a === r2b, '2K brick region is byte-identical between the engine files');
  if (raa && rab) ok(raa === rab, 'assembly brick region is byte-identical between the engine files');
  if (r2a && raa) ok(a.indexOf(m2k) < a.indexOf(mAsm), 'assembly brick loads AFTER the 2K brick (BANNON_v150.html)');
  if (r2b && rab) ok(b.indexOf(m2k) < b.indexOf(mAsm), 'assembly brick loads AFTER the 2K brick (BANNON_v150.src.html)');
  /* the regions match the brick files on disk */
  const f2k = fs.readFileSync(RING2K, 'utf8');
  const fAsm = fs.readFileSync(ASSEMBLY, 'utf8');
  if (r2a) ok(r2a === f2k.slice(f2k.indexOf('<!--'), f2k.indexOf('</script>') + '</script>'.length),
    'engine 2K region matches tools/ring/BANNON_RING_2K.html');
  if (raa) ok(raa === fAsm.slice(fAsm.indexOf('<!--'), fAsm.indexOf('</script>') + '</script>'.length),
    'engine assembly region matches tools/ring/BANNON_RING_ASSEMBLY.html');
})();

/* ── 10. Context resolution ── */
(function(){
  SB.window.ARENA_PRESET = undefined;
  ASM.setShow('auto'); ASM.setPromotion(null);
  let ctx = ASM.resolveContext();
  ok(ctx.kind === 'default' && ctx.name === 'BANNON', 'no show, no arena -> BANNON default');
  SB.window.ARENA_PRESET = 'NWC_2K';
  ctx = ASM.resolveContext();
  ok(ctx.kind === 'show' && ctx.showId === 'bannon_nwc', 'NWC_2K arena -> MONDAY NIGHT NWC show');
  ok(ctx.color1 === '#7a3ad0' && ctx.color2 === '#22ff88', 'NWC show colours resolve');
  ok(ctx.tron === 0x22ff88, 'NWC LED glow is the preset tron green');
  ASM.setShow('bannon_jpcw');
  ctx = ASM.resolveContext();
  ok(ctx.kind === 'show' && ctx.showId === 'bannon_jpcw', 'explicit show beats the arena preset');
  ASM.setShow('auto');
  ASM.setPromotion('AWE_2K');
  ctx = ASM.resolveContext();
  ok(ctx.kind === 'promotion' && ctx.promoKey === 'AWE_2K', 'explicit promotion resolves (AWE)');
  ok(ctx.color1 === '#ffcc33', 'AWE promotion colour is gold');
  ASM.setPromotion(null);
  ASM.setShow('none');
  ctx = ASM.resolveContext();
  ok(ctx.kind === 'none', 'setShow(none) -> no-branding context (real 2K textures)');
  ASM.setShow('auto');
  ok(ASM.setShow('no_such_show') === false, 'setShow rejects an unknown show id');
  ok(ASM.setPromotion('NOPE_2K') === false, 'setPromotion rejects an unknown arena key');
  SB.window.ARENA_PRESET = undefined;
  /* pure helpers */
  const G = ASM.generators;
  ok(JSON.stringify(G.splitShowName('MONDAY NIGHT NWC')) === JSON.stringify(['MONDAY NIGHT', 'NWC']),
    'splitShowName: MONDAY NIGHT NWC');
  ok(JSON.stringify(G.splitShowName('SATURDAY NIGHT LEVEL 99')) === JSON.stringify(['SATURDAY NIGHT', 'LEVEL 99']),
    'splitShowName: SATURDAY NIGHT LEVEL 99');
  ok(G.mix('#ffffff', '#000000', 0.5) === 'rgb(128,128,128)', 'mix blends colours');
  ok(G.shade('#808080', 0) === 'rgb(128,128,128)', 'shade(0) is the identity');
})();

/* ── 11. The shows copy matches the shows brick (when present) ── */
(function(){
  if (!fs.existsSync(ENG_A)){ skip('no engine file — shows-copy check skipped'); return; }
  const eng = fs.readFileSync(ENG_A, 'utf8');
  const head = eng.indexOf("BANNON_SHOWS — Bannon's OWN weekly shows");
  if (head === -1){ skip('shows brick not in the engine file — shows-copy check skipped'); return; }
  const region = eng.slice(head, eng.indexOf('window.BANNON_SHOWS = {', head));
  /* slogans with an apostrophe are double-quoted in the shows brick
     ("We don't...") — the slogan group accepts either quote style */
  const re = /\{\s*id:'([^']+)',\s*name:'([^']+)',\s*brand:'([^']+)',\s*day:'([^']+)',\s*arenaKey:'([^']+)',[\s\S]*?slogan:(?:"((?:\\"|[^"])*)"|'((?:\\'|[^'])*)'),[\s\S]*?color1:'([^']+)',\s*color2:'([^']+)'/g;
  const live = {};
  let m, n = 0;
  while ((m = re.exec(region)) !== null){
    n++;
    const slogan = (m[6] !== undefined ? m[6] : m[7]).replace(/\\'/g, "'").replace(/\\"/g, '"');
    live[m[1]] = { name: m[2], brand: m[3], day: m[4], arenaKey: m[5],
      slogan: slogan, color1: m[8], color2: m[9] };
  }
  ok(n === 7, 'shows brick in the engine file has 7 shows', 'found ' + n);
  SHOWS.forEach(s => {
    const l = live[s.id];
    ok(!!l, 'show ' + s.id + ' exists in the shows brick');
    if (!l) return;
    ok(l.name === s.name && l.brand === s.brand && l.day === s.day &&
       l.arenaKey === s.arenaKey && l.slogan === s.slogan &&
       l.color1 === s.color1 && l.color2 === s.color2,
      'show ' + s.id + ' matches the shows brick (name/brand/day/arenaKey/slogan/colours)');
  });
})();

/* ── 12. Fabric-apron UV band (the banded canvas matches the source) ──
   The fabric mesh's outward face only samples UV V 0.043..0.726, so
   the brick draws the fabric art into the matching canvas band
   (rows 105..368 via flipY) while the LED screens keep the full
   canvas. This section checks the constant, its use, AND re-measures
   the band from the source GLB. */
(function(){
  const src = fs.readFileSync(ASSEMBLY, 'utf8');
  ok(/APRON_FABRIC_BAND\s*=\s*\[\s*105\s*,\s*368\s*\]/.test(src),
    'APRON_FABRIC_BAND is [105, 368] in the assembly brick');
  ok(/drawShowApron\([^,]+,\s*ctx,\s*APRON_FABRIC_BAND\)/.test(src),
    'the fabric apron canvas is drawn with the band');
  ok(/m\.map\s*=\s*apronFabricTex/.test(src),
    'the fabric apron map uses the banded texture');
  ok(/drawShowApron\(apronC,\s*ctx\)/.test(src),
    'the LED screens keep the full canvas');
  ok(Array.isArray(ASM.APRON_FABRIC_BAND) && ASM.APRON_FABRIC_BAND[0] === 105 &&
     ASM.APRON_FABRIC_BAND[1] === 368,
    'APRON_FABRIC_BAND is exposed on the API');
  const f = path.join(ARENA_DIR, 'apron01.glb');
  if (!fs.existsSync(f)){ skip('apron01.glb missing — UV-band measurement skipped'); return; }
  const acc = glbAccessors(f);
  const mesh = (acc.json.meshes || []).find(m => m.name === 'M_apron_01');
  ok(!!mesh, 'apron01.glb has the M_apron_01 mesh');
  if (!mesh) return;
  const prim = mesh.primitives[0];
  const pos = acc.read(prim.attributes.POSITION);
  const uv = acc.read(prim.attributes.TEXCOORD_0);
  const zmax = Math.max.apply(null, pos.map(p => p[2]));
  const face = [];
  pos.forEach((p, i) => { if (p[2] > zmax - 0.01) face.push([p, uv[i]]); });
  ok(face.length > 100, 'the outward face has enough verts to measure', 'got ' + face.length);
  const vs = face.map(([, u]) => u[1]);
  const vmin = Math.min.apply(null, vs), vmax = Math.max.apply(null, vs);
  /* canvas rows via flipY: row = (1 - V) * 384; V max -> top row */
  const rowTop = Math.round((1 - vmax) * 384), rowBot = Math.round((1 - vmin) * 384);
  ok(Math.abs(rowTop - 105) <= 2 && Math.abs(rowBot - 368) <= 2,
    'APRON_FABRIC_BAND matches the measured UV band',
    'V ' + vmin.toFixed(3) + '..' + vmax.toFixed(3) + ' -> rows ' + rowTop + '..' + rowBot);
  const xs = face.map(([p]) => p[0]), us = face.map(([, u]) => u[0]);
  const mx = xs.reduce((a, b) => a + b, 0) / xs.length;
  const mu = us.reduce((a, b) => a + b, 0) / us.length;
  let cov = 0;
  xs.forEach((x, i) => { cov += (x - mx) * (us[i] - mu); });
  ok(cov > 0, 'fabric apron U increases with X (text reads correctly from outside)');
})();

/* ── 13. Stairs: the placement is PropsSet source data ────────────
   The old placement (-1.5, 0, 3.46, one set, front-centre) was a hand
   guess that passed the old harness because §3 only checked the two
   bricks against EACH OTHER. This section checks the brick against the
   GAME: it re-derives the standard stairs pair from the decoded
   PropsSet files (assets/reference/wwe2k26/arenas/
   wwe2k26-arena-propsets.json), applies the documented frame map, and
   asserts the brick's STAIRS table equals the mapped source data —
   positions AND yaws — and that each step's tall end (re-measured
   from the GLB vertices) points at the ring centre. */
(function(){
  const PROPSETS = path.join(ROOT, 'assets', 'reference', 'wwe2k26', 'arenas',
    'wwe2k26-arena-propsets.json');
  ok(fs.existsSync(PROPSETS), 'the decoded PropsSet data is in the repo', PROPSETS);
  if (!fs.existsSync(PROPSETS)) return;
  let data = null;
  try { data = JSON.parse(fs.readFileSync(PROPSETS, 'utf8')); }
  catch (e){ ok(false, 'the PropsSet data parses', String(e)); return; }
  const sets = data.sets || [];
  ok(sets.length === 88, '88 PropsSets decoded', 'got ' + sets.length);
  /* prop 32 is the stairs (0032_silver_stair_low.mcd) */
  const layouts = {};
  let setsWithStairs = 0;
  sets.forEach(s => {
    const stairs = (s.props || []).filter(p => p.prop === 32);
    if (!stairs.length) return;
    setsWithStairs++;
    const key = JSON.stringify(stairs.map(p => [p.pos_cm, p.rot_deg])
      .sort((a, b) => (a[0][0] - b[0][0]) || (a[0][2] - b[0][2])));
    if (!layouts[key]) layouts[key] = { count: 0, stairs: stairs };
    layouts[key].count++;
  });
  ok(setsWithStairs === 61, '61 PropsSets place stairs', 'got ' + setsWithStairs);
  /* the standard layout = the most common TWO-stairs layout */
  let best = null;
  Object.keys(layouts).forEach(k => {
    const l = layouts[k];
    if (l.stairs.length === 2 && (!best || l.count > best.count)) best = l;
  });
  ok(!!best, 'a two-stairs standard layout exists in the PropsSets');
  if (!best) return;
  ok(best.count === 28, 'the standard pair is used by 28 sets', 'got ' + best.count);
  /* the standard pair, in propset coords (cm + yaw deg), sorted */
  const ps = best.stairs.map(p => ({ pos: p.pos_cm, yaw: p.rot_deg[1] }))
    .sort((a, b) => (a.pos[0] - b.pos[0]) || (a.pos[2] - b.pos[2]));
  ok(near(ps[0].pos[0], 304.4, 0.01) && near(ps[0].pos[2], -304.4, 0.01) &&
     near(ps[0].yaw, -45, 0.01) &&
     near(ps[1].pos[0], 304.4, 0.01) && near(ps[1].pos[2], 304.4, 0.01) &&
     near(ps[1].yaw, 225, 0.01),
    'the standard pair is (+304.4, 0, -304.4) @ -45 and (+304.4, 0, +304.4) @ 225',
    JSON.stringify(ps));
  /* frame map (mcd2glb: pos_gltf = (x, -y, -z) * 0.01 — 180 deg about
     X): pos_ring = (x, -y, -z)/100, yaw_ring = -yaw_propset */
  function normYaw(y){ return ((y % 360) + 360) % 360; }
  const mapped = ps.map(p => ({ x: p.pos[0] / 100, z: -p.pos[2] / 100,
    yaw: normYaw(-p.yaw) }))
    .sort((a, b) => (a.x - b.x) || (a.z - b.z));
  function sameTable(a, b){
    if (!Array.isArray(a) || !Array.isArray(b) || a.length !== b.length) return false;
    const sa = a.slice().sort((p, q) => (p.x - q.x) || (p.z - q.z));
    const sb = b.slice().sort((p, q) => (p.x - q.x) || (p.z - q.z));
    return sa.every((p, i) => near(p.x, sb[i].x, 0.001) && near(p.z, sb[i].z, 0.001) &&
      near(normYaw(p.yaw), normYaw(sb[i].yaw), 0.01));
  }
  ok(sameTable(R2.STAIRS, mapped),
    'the 2K brick STAIRS table equals the frame-mapped PropsSet standard pair',
    'brick ' + JSON.stringify(R2.STAIRS) + ' source ' + JSON.stringify(mapped));
  ok(sameTable(C.STAIRS, mapped),
    'the assembly table STAIRS equals the frame-mapped PropsSet standard pair',
    'table ' + JSON.stringify(C.STAIRS) + ' source ' + JSON.stringify(mapped));
  ok(Array.isArray(R2.STAIRS) && R2.STAIRS.length === 2,
    'TWO steps are placed (not the old single set)', 'got ' + (R2.STAIRS || []).length);
  ok(!Array.isArray(R2.STAIRS) || !R2.STAIRS.some(s => near(s.x, -1.5, 0.01) && near(s.z, 3.46, 0.01)),
    'the retired hand guess (-1.5, 0, 3.46) is gone from the STAIRS table');
  /* tall end: re-measured from the stairs GLB vertices (the top
     platform y > 0.8 must sit toward local -Z, the bottom step
     0 < y < 0.25 toward local +Z) — this grounds the direction check
     in the file instead of assuming it */
  const f = path.join(ARENA_DIR, 'stairs.glb');
  if (!fs.existsSync(f)){ ok(false, 'stairs.glb present for the tall-end measurement'); return; }
  const acc = glbAccessors(f);
  const mesh = (acc.json.meshes || [])[0];
  const prim = mesh && mesh.primitives[0];
  const pos = acc.read(prim.attributes.POSITION);
  const hi = pos.filter(p => p[1] > 0.8), lo = pos.filter(p => p[1] > 0 && p[1] < 0.25);
  const meanZ = a => a.reduce((s, p) => s + p[2], 0) / a.length;
  const tallZ = meanZ(hi), lowZ = meanZ(lo);
  ok(hi.length > 100 && lo.length > 100, 'enough verts to measure the tall/low ends',
    'hi ' + hi.length + ' lo ' + lo.length);
  ok(tallZ < 0.1 && lowZ > 0.5 && (lowZ - tallZ) > 0.8,
    'the stairs GLB tall end is at local -Z (top z ' + tallZ.toFixed(3) +
    ', bottom z ' + lowZ.toFixed(3) + ')');
  /* each placed step's tall end (local -Z rotated by its yaw) must
     point AT the ring centre — a naive unmapped copy of the propset
     numbers fails this (tall end out toward the barricade) */
  (R2.STAIRS || []).forEach((s, i) => {
    const r = s.yaw * Math.PI / 180;
    /* R_y(yaw) applied to local -Z is (-sin yaw, -cos yaw) */
    const tx = -Math.sin(r), tz = -Math.cos(r);
    const dx = -s.x, dz = -s.z;
    const dl = Math.hypot(dx, dz) || 1;
    const dot = (tx * dx + tz * dz) / dl;
    ok(dot > 0.99, 'step ' + i + ' tall end points at the ring centre',
      'dot ' + dot.toFixed(3) + ' at (' + s.x + ', ' + s.z + ') yaw ' + s.yaw);
  });
})();

/* ── summary ── */
console.log('\nring_assembly_truth: ' + pass + ' passed, ' + fail + ' failed' +
  (skipped ? ', ' + skipped + ' skipped' : ''));
if (fails.length){ console.log('failures:\n' + fails.map(f => '  - ' + f).join('\n')); }
process.exit(fail ? 1 : 0);
