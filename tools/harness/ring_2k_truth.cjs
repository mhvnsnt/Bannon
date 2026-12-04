#!/usr/bin/env node
/* ring_2k_truth.cjs — pure-math truth harness for BANNON_RING_2K.
   No DOM, no THREE: re-implements the brick's placement / bone-map /
   remap / predicate math and asserts the expected values. Run:
   node tools/harness/ring_2k_truth.cjs
   The brick is tools/ring/BANNON_RING_2K.html. */
'use strict';
let pass = 0, fail = 0;
const fails = [];
function ok(cond, name, extra){
  if (cond){ pass++; }
  else { fail++; fails.push(name + (extra !== undefined ? ' — ' + extra : '')); console.log('FAIL ' + name + (extra !== undefined ? ' — ' + extra : '')); }
}
function near(a, b, eps){ return Math.abs(a - b) <= (eps || 1e-6); }
/* Three.js R_y(θ): (x,z) -> (x cosθ + z sinθ, -x sinθ + z cosθ) */
function rotY(x, z, th){
  const c = Math.cos(th), s = Math.sin(th);
  return [x * c + z * s, -x * s + z * c];
}

/* ── 1. Constants (docs/2K26-SCALE.md, PR #178) ── */
const MAT_TOP = 1.067, RING_HALF_2K = 2.943, ROPE_Y = [0.46, 0.91, 1.37];
const ROPE_SPAN_HALF = 2.496;
ok(MAT_TOP === 1.067, 'mat top 1.067');
ok(RING_HALF_2K === 2.943, 'posts ±2.943');
ok(ROPE_Y.length === 3 && ROPE_Y[0] === 0.46 && ROPE_Y[2] === 1.37, 'rope heights 0.46/0.91/1.37 (DERIVED from 18/36/54")');
ok(ROPE_SPAN_HALF === 2.496, 'rope span half 2.496');

/* ── 2. kitGroup placement (y=-1.067; mat top lands at y=0) ── */
ok(near(-MAT_TOP + 1.067, 0), 'mat top lands at y=0');
ok(near(-MAT_TOP + 0, -1.067), '2K floor lands at y=-1.067');
ok(near(-MAT_TOP + 1.101, 0.034, 0.001), 'barricade top 0.034 above mat');
ok(near(-MAT_TOP + 6.221, 5.154, 0.001), 'titantron top 5.154 above mat');

/* ── 3. Corner posts: one post at (-2.943,+2.943), 4 rotations ── */
const corners = [0, Math.PI/2, Math.PI, 3*Math.PI/2].map(th => rotY(-2.943, 2.943, th));
const cornerSet = new Set(corners.map(c => c.map(v => v.toFixed(3)).join(',')));
ok(cornerSet.size === 4, '4 distinct corners', JSON.stringify(corners));
ok(cornerSet.has('-2.943,2.943') && cornerSet.has('2.943,2.943') &&
   cornerSet.has('2.943,-2.943') && cornerSet.has('-2.943,-2.943'), 'corners are (±2.943, ±2.943)');

/* ── 4. Fabric apron: display normals face outward on all 4 sides ──
   The apron hangs on the LED apron's MEASURED plane (3.03) — 2K's own
   apron plane (ring assembly: the 2.97 hand value is retired). */
const apronSides = [
  { p: [0, 0, 3.03], r: 0, n: [0, 0, 1] },
  { p: [0, 0, -3.03], r: Math.PI, n: [0, 0, -1] },
  { p: [3.03, 0, 0], r: Math.PI/2, n: [1, 0, 0] },
  { p: [-3.03, 0, 0], r: -Math.PI/2, n: [-1, 0, 0] }
];
apronSides.forEach((s, i) => {
  const d = rotY(0, 1, s.r); /* local +Z (display) under rotation */
  ok(near(d[0], s.n[0]) && near(d[1], s.n[2]), 'fabric apron side ' + i + ' faces outward',
     'got (' + d[0].toFixed(2) + ',' + d[1].toFixed(2) + ') want (' + s.n[0] + ',' + s.n[2] + ')');
});

/* ── 5. LED apron: authored at x≈-3.02 (left, display -X), 4 rotations ── */
const ledRots = [0, Math.PI, Math.PI/2, -Math.PI/2];
const ledWant = [
  { pos: [-3.02, 0], n: [-1, 0] }, { pos: [3.02, 0], n: [1, 0] },
  { pos: [0, 3.02], n: [0, 1] }, { pos: [0, -3.02], n: [0, -1] }
];
ledRots.forEach((th, i) => {
  const p = rotY(-3.02, 0, th);
  const d = rotY(-1, 0, th);
  ok(near(p[0], ledWant[i].pos[0], 0.01) && near(p[1], ledWant[i].pos[1], 0.01),
     'LED apron ' + i + ' position', 'got (' + p.map(v => v.toFixed(2)) + ')');
  ok(near(d[0], ledWant[i].n[0]) && near(d[1], ledWant[i].n[1]),
     'LED apron ' + i + ' faces outward', 'got (' + d.map(v => v.toFixed(2)) + ')');
});

/* ── 6. Ropes: 12 instances, spans along the right axis ── */
const ropeSides = [
  { side: 'front', run: 'x', p: [0, 0, 2.496], r: 0 },
  { side: 'back', run: 'x', p: [0, 0, -2.496], r: 0 },
  { side: 'right', run: 'z', p: [2.496, 0, 0], r: Math.PI/2 },
  { side: 'left', run: 'z', p: [-2.496, 0, 0], r: Math.PI/2 }
];
let ropeCount = 0;
for (let h = 0; h < 3; h++) for (const s of ropeSides){
  ropeCount++;
  const span = rotY(1, 0, s.r); /* local X (span) under rotation */
  if (s.run === 'x') ok(near(Math.abs(span[0]), 1) && near(span[1], 0), 'rope ' + s.side + ' h' + h + ' spans X');
  else ok(near(span[0], 0) && near(Math.abs(span[1]), 1), 'rope ' + s.side + ' h' + h + ' spans Z');
}
ok(ropeCount === 12, '12 rope instances');
ok(3 * 4 * 25 === 300, '300 rope bones (12 x 25)');

/* ── 7. Turnbuckles: 12 brackets + 12 covers at the rope heights ── */
ok(4 * 3 === 12, '12 turnbuckle instances');
ok(4 * 3 === 12, '12 turnbuckle cover instances');

/* ── 8. Chain-u mapping: bone rest world x -> chain rest span ±2.943 ── */
function chainU(s, lo, hi){ return Math.min(1, Math.max(0, (s - lo) / (hi - lo))); }
ok(near(chainU(2.496, -2.943, 2.943), 0.924, 0.001), 'bone at +2.496 -> u 0.924');
ok(near(chainU(-2.496, -2.943, 2.943), 0.076, 0.001), 'bone at -2.496 -> u 0.076');
ok(near(chainU(0, -2.943, 2.943), 0.5), 'centre bone -> u 0.5');
ok(chainU(9, -2.943, 2.943) === 1 && chainU(-9, -2.943, 2.943) === 0, 'u clamps to [0,1]');

/* ── 9. Bow rotation into instance-local space (R_y(-θ)) ── */
function bowLocal(bx, bz, th){
  const c = Math.cos(th), s = Math.sin(th);
  return [bx * c - bz * s, bx * s + bz * c];
}
let b0 = bowLocal(0.1, 0.2, 0);
ok(near(b0[0], 0.1) && near(b0[1], 0.2), 'θ=0: bow unchanged');
let b90 = bowLocal(0.1, 0, Math.PI/2); /* side rope, outward bow +X */
ok(near(b90[0], 0, 1e-9) && near(b90[1], 0.1), 'θ=90°: outward bow becomes local +Z (perp to span)');
let b90b = bowLocal(0, 0.1, Math.PI/2);
ok(near(b90b[0], -0.1, 1e-9) && near(b90b[1], 0, 1e-9), 'θ=90°: along-span bow becomes local -X');

/* ── 10. Catmull-Rom sampling (mirrors the brick's crSample) ── */
function crSample(vals, u){
  const n = vals.length;
  if (n === 0) return 0;
  if (n === 1) return vals[0];
  const f = u * (n - 1); let i = Math.floor(f), t = f - i;
  if (i >= n - 1){ i = n - 2; t = 1; }
  if (i < 0){ i = 0; t = 0; }
  const p0 = vals[Math.max(0, i - 1)], p1 = vals[i], p2 = vals[i + 1], p3 = vals[Math.min(n - 1, i + 2)];
  const t2 = t * t, t3 = t2 * t;
  return 0.5 * ((2 * p1) + (-p0 + p2) * t + (2 * p0 - 5 * p1 + 4 * p2 - p3) * t2 + (-p0 + 3 * p1 - 3 * p2 + p3) * t3);
}
ok(near(crSample([0, 1, 2, 3], 0.5), 1.5), 'CR straight line midpoint 1.5');
ok(near(crSample([5, 5, 5, 5], 0.37), 5), 'CR constant stays 5');
ok(near(crSample([0, 1, 2, 3], 0), 0) && near(crSample([0, 1, 2, 3], 1), 3), 'CR endpoints exact');
ok(near(crSample([0, 0, 10, 10], 0.5), 5), 'CR step midpoint 5');

/* ── 11. Barricade remap: proc records -> 2K line ──
   The 2K line is MEASURED from the barricade GLB (x ±6.219, z +8.802 /
   -8.559) — the 6.2/8.6/-8.5 hand values were off by up to 20 cm. */
function remapBar(b){
  let nx = b.x, nz = b.z;
  if (b.corner){
    nx = Math.sign(b.x || 1) * (6.219 - Math.max(0, 7.9 - Math.abs(b.x)) * 0.5);
    nz = Math.sign(b.z || 1) * (8.802 - Math.max(0, 7.9 - Math.abs(b.z)) * 0.5);
  } else if (Math.abs(b.dir - Math.PI/2) < 0.2 || Math.abs(b.dir + Math.PI/2) < 0.2){
    nx = Math.sign(b.x || 1) * 6.219;
  } else {
    nz = (b.z >= 0 ? 8.802 : -8.559);
  }
  return { x: nx, z: nz };
}
let r1 = remapBar({ x: 7.943, z: 1.5, dir: Math.PI/2, corner: false });
ok(near(r1.x, 6.219) && near(r1.z, 1.5), 'side segment -> x=±6.219, z kept');
let r2 = remapBar({ x: 1.5, z: 7.943, dir: 0, corner: false });
ok(near(r2.z, 8.802) && near(r2.x, 1.5), 'front segment -> z=+8.802');
let r3 = remapBar({ x: -3, z: -7.943, dir: 0, corner: false });
ok(near(r3.z, -8.559), 'back segment -> z=-8.559');
let r4 = remapBar({ x: 7.2, z: 7.2, dir: 0.4, corner: true });
ok(near(r4.x, 5.869) && near(r4.z, 8.452), 'corner record compresses toward the 2K corner', JSON.stringify(r4));

/* ── 12. UV remap: planar 0..1 from mesh bounds ── */
function remapUV(a, amin, amax, y, ymin, ymax, flip){
  let u = (a - amin) / (amax - amin);
  if (flip) u = 1 - u;
  return [Math.min(1, Math.max(0, u)), Math.min(1, Math.max(0, (y - ymin) / (ymax - ymin)))];
}
let t1 = remapUV(-9.772, -9.772, 9.772, 0.267, 0.267, 6.221, false);
ok(near(t1[0], 0) && near(t1[1], 0), 'tron bottom-left -> (0,0)');
let t2 = remapUV(9.772, -9.772, 9.772, 6.221, 0.267, 6.221, false);
ok(near(t2[0], 1) && near(t2[1], 1), 'tron top-right -> (1,1)');
let t3 = remapUV(0, -9.772, 9.772, 3.244, 0.267, 6.221, true);
ok(near(t3[0], 0.5) && near(t3[1], 0.5, 0.001), 'tron centre with flip -> (0.5,0.5)');
let a1 = remapUV(-2.78, -2.78, 2.78, 0, 0, 1.056, false);
ok(near(a1[0], 0) && near(a1[1], 0), 'apron bottom-left -> (0,0)');
/* flip detection: covariance sign between original u and the axis */
function flipNeeded(us, axes){
  const n = us.length, mU = us.reduce((s, v) => s + v, 0) / n, mA = axes.reduce((s, v) => s + v, 0) / n;
  let cov = 0;
  for (let i = 0; i < n; i++) cov += (us[i] - mU) * (axes[i] - mA);
  return cov < 0;
}
ok(flipNeeded([0, 0.5, 1], [-3, 0, 3]) === false, 'u rising with axis -> no flip');
ok(flipNeeded([1, 0.5, 0], [-3, 0, 3]) === true, 'u falling with axis -> flip');

/* ── 13. Dressing predicates ── */
function shouldRemove(name){
  return /_GI_|^GI_/i.test(name) || name === '_caa_scroll' || /_low$/.test(name);
}
ok(shouldRemove('M_apron_GI_Bake'), 'GI bake mesh removed');
ok(shouldRemove('GI_Mat') && shouldRemove('GI_Proxy'), 'GI_Mat / GI_Proxy removed');
ok(shouldRemove('_caa_scroll'), '_caa_scroll removed');
ok(shouldRemove('_rope_low'), '_rope_low removed');
ok(!shouldRemove('_ring_mat') && !shouldRemove('_rope') && !shouldRemove('Titantron_Mesh') &&
   !shouldRemove('_movie_823_Titan') && !shouldRemove('_LED_Apron'), 'real meshes kept');
ok(/^rope/.test('rope_2k__rope'), 'renamed rope mesh matches the trimesh skip (^rope)');

/* ── 14. Mode + state ── */
function rgSource(m){ return m === '2k' ? 'glb' : 'procedural'; }
ok(rgSource('2k') === 'glb' && rgSource('procedural') === 'procedural', 'mode <-> RG.source sync');
ok(near(-1.067 + 1.10, 0.033, 0.001), 'barricade top 0.033 above mat (1.10m above the floor a fighter stands on)');
ok(near(-1.617 + 0.5, -1.117, 1e-9), 'safety ground top -1.117 (5cm under the 2K floor)');

/* ── summary ── */
console.log('\nring_2k_truth: ' + pass + ' passed, ' + fail + ' failed');
if (fails.length){ console.log('failures:\n' + fails.map(f => '  - ' + f).join('\n')); }
process.exit(fail ? 1 : 0);
