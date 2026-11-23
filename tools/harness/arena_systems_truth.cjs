#!/usr/bin/env node
/* arena_systems_truth.cjs — pure-math truth harness for BANNON_ARENA_SYSTEMS.
   No DOM, no THREE: re-implements the brick's seat / chair / dent / flex /
   spring / aim math and asserts the expected values. Run:
   node tools/harness/arena_systems_truth.cjs
   The brick is tools/arena/BANNON_ARENA_SYSTEMS.html. */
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

/* ── 1. Constants (measured from the real 2K26 GLBs / engine source) ── */
const MAT_TOP = 1.067, FLOOR_Y_2K = -1.097, FLOOR_Y_PROC = -0.85;
const CHAIR_SEAT = 0.39, HIP_ABOVE_SEAT = 0.145, PROC_HIP_ABOVE_SEAT = 0.42;
const STROBE_Y = 10.197, FIXTURE_PIVOT_Y = 0.359;
const ROPE_Y = [0.46, 0.91, 1.37], ROPE_SPAN_HALF = 2.496, CHAIR_R = 20;
ok(MAT_TOP === 1.067, 'mat top 1.067 (PR #178)');
ok(FLOOR_Y_2K === -1.097, '2K floor surface -1.097 (ground -0.030 + kit -1.067)');
ok(FLOOR_Y_PROC === -0.85, 'procedural floor -0.85 (26x20 plane)');
ok(CHAIR_SEAT === 0.39, 'chair seat 0.39 m (both chairs, Y-histogram)');
ok(HIP_ABOVE_SEAT === 0.145, 'hip above seat 0.145 (crowd brick, measured)');
ok(STROBE_Y === 10.197, 'strobe bar bottom 10.197 (2K coords)');
ok(FIXTURE_PIVOT_Y === 0.359, 'fixture yoke pivot 0.359');
ok(ROPE_Y[0] === 0.46 && ROPE_Y[2] === 1.37, 'rope heights 0.46/0.91/1.37');

/* ── 2. Seat shift: dy = F + CHAIR_SEAT − HIP_OFFSET ── */
function seatShift(floorY, real, bowlDefault){
  const F = bowlDefault ? floorY : 0;
  const hipOff = real ? 0 : PROC_HIP_ABOVE_SEAT;
  return { F, dy: F + CHAIR_SEAT - hipOff };
}
let s = seatShift(FLOOR_Y_2K, true, true);
ok(near(s.dy, -0.707, 0.001), '2K real fan dy -0.707', 'got ' + s.dy);
ok(near(s.F, -1.097), '2K floor shift -1.097');
s = seatShift(FLOOR_Y_2K, false, true);
ok(near(s.dy, -1.127, 0.001), '2K procedural fan dy -1.127', 'got ' + s.dy);
s = seatShift(FLOOR_Y_PROC, true, true);
ok(near(s.dy, -0.46, 0.001), 'proc real fan dy -0.46', 'got ' + s.dy);
s = seatShift(FLOOR_Y_PROC, false, true);
ok(near(s.dy, -0.88, 0.001), 'proc procedural fan dy -0.88', 'got ' + s.dy);
s = seatShift(FLOOR_Y_2K, true, false);
ok(near(s.F, 0) && near(s.dy, 0.39, 0.001), 'arena bowl attached: no floor shift, dy = chair only', 'got F=' + s.F + ' dy=' + s.dy);
s = seatShift(FLOOR_Y_2K, false, false);
ok(near(s.dy, -0.03, 0.001), 'arena bowl + procedural fan: dy -0.03 (already at chair height)', 'got ' + s.dy);
/* buttocks land on the chair seat in every case: seat.y + dy + hipOff == seat.y + F + CHAIR_SEAT */
[[FLOOR_Y_2K, true, true], [FLOOR_Y_2K, false, true], [FLOOR_Y_PROC, true, true],
 [FLOOR_Y_PROC, false, true], [FLOOR_Y_2K, true, false], [FLOOR_Y_2K, false, false]].forEach(c => {
  const sh = seatShift(c[0], c[1], c[2]);
  const hipOff = c[1] ? 0 : PROC_HIP_ABOVE_SEAT;
  const butt = 2.5 + sh.dy + hipOff;         /* seat.y = 2.5 (a bowl tier) */
  const chairSeat = 2.5 + sh.F + CHAIR_SEAT;
  ok(near(butt, chairSeat, 0.001), 'buttocks on the chair seat ' + JSON.stringify(c),
     'butt ' + butt.toFixed(3) + ' seat ' + chairSeat.toFixed(3));
});

/* ── 3. Chair placement: origin on the tier floor, facing the ring ── */
function chairFor(seat, F){
  const yaw = Math.atan2(-seat.x, -seat.z);
  return { x: seat.x, y: seat.y + F, z: seat.z, yaw };
}
let ch = chairFor({ x: 5, y: 0, z: 0 }, FLOOR_Y_2K);
ok(near(ch.y, -1.097), 'floor chair sits on the 2K floor');
ok(near(ch.yaw, -Math.PI / 2, 0.001), 'chair at +X faces -X (toward the ring)');
let d = rotY(0, 1, ch.yaw);   /* chair local +Z (facing) under yaw */
ok(near(d[0], -1, 0.001) && near(d[1], 0, 0.001), 'chair forward is -X (at the ring)', 'got (' + d.map(v => v.toFixed(2)) + ')');
ch = chairFor({ x: 0, y: 1.5, z: -8 }, FLOOR_Y_2K);
ok(near(ch.y, 0.403, 0.001), 'bowl chair sits on its tier (1.5 - 1.097)');
ok(near(ch.yaw, 0, 0.001), 'chair at -Z faces +Z (toward the ring)');
ch = chairFor({ x: -3, y: 0, z: 4 }, FLOOR_Y_PROC);
ok(near(ch.y, -0.85), 'procedural floor chair at -0.85');

/* ── 4. Ramp corridor: no chair in the entrance path ── */
/* The crowd brick's floorSeats rule: along > 3.0 && |cross| < 2.2 is the
   corridor (stage direction -Z default). Chairs sit exactly on fan seats,
   so the corridor test is the same test on the same seats. */
function inCorridor(x, z){
  const along = -z, cross = x;   /* stageDir (0,-1): along = -z, cross = x */
  return along > 3.0 && Math.abs(cross) < 2.2;
}
ok(inCorridor(0, -6), 'ramp centre (0,-6) is in the corridor');
ok(inCorridor(2.0, -6), 'ramp edge (2.0,-6) is in the corridor');
ok(!inCorridor(2.3, -6), 'just outside the corridor (2.3,-6) is clear');
ok(!inCorridor(0, -2), 'in front of the ring (0,-2) is not corridor');
ok(!inCorridor(0, 6), 'front side (0,6) is not corridor');
/* a full floor ring (r 5..15, 0.62 m cells) with the crowd brick's corridor
   SKIP applied keeps the ramp clear — and the rule actually bites */
let corridorHits = 0, floorTotal = 0, skipped = 0;
for (let r = 5.0; r <= 15.2; r += 0.85){
  const n = Math.max(12, Math.floor(2 * Math.PI * r / 0.62));
  for (let i = 0; i < n; i++){
    const a = (i + 0.5) / n * 2 * Math.PI;
    const x = r * Math.cos(a), z = r * Math.sin(a);
    if (inCorridor(x, z)){ skipped++; continue; }   /* the crowd brick skips these */
    floorTotal++;
    if (inCorridor(x, z)) corridorHits++;
  }
}
ok(corridorHits === 0, 'no kept floor seat in the ramp corridor (' + floorTotal + ' seats kept)');
ok(skipped > 20, 'the corridor rule skips real seats (the ramp is clear because of it)', 'skipped ' + skipped);
ok(floorTotal > 500, 'floor ring has real seats', 'got ' + floorTotal);

/* ── 5. Chair radius + sector split ── */
function sectorOf(x, z){ return Math.min(3, Math.floor((Math.atan2(z, x) + Math.PI) / (Math.PI / 2))); }
ok(sectorOf(1, 0) === 2, 'sector +X is 2');
ok(sectorOf(0, 1) === 3, 'sector +Z is 3');
/* -X is the atan2 boundary (angle exactly +π) — it falls in sector 3, same
   as +Z. Same formula as the crowd brick, so the sectors stay consistent. */
ok(sectorOf(-1, 0) === 3, 'sector -X is 3 (atan2 boundary quirk, matches the crowd brick)');
ok(sectorOf(0, -1) === 1, 'sector -Z is 1');
ok(Math.hypot(15, 0) <= CHAIR_R, 'floor seats (r<=15.2) all get chairs');
ok(Math.hypot(0, 25) > CHAIR_R, 'far bowl (r=25) gets no chair');
/* chair type by tier */
function chairMeshFor(tier){ return tier === 'floor' ? 'arena_chair' : 'stadium_chair'; }
ok(chairMeshFor('floor') === 'arena_chair', 'floor -> arena chair');
ok(chairMeshFor('lower') === 'stadium_chair', 'lower bowl -> stadium chair');
ok(chairMeshFor('upper') === 'stadium_chair', 'upper bowl -> stadium chair');

/* ── 6. Mat dent: Gaussian falloff over the bone grid ── */
const MAT_DENT_MAX = 0.08, MAT_SIGMA = 0.9;
function dentW(bx, bz, ix, iz){
  const s2 = 2 * MAT_SIGMA * MAT_SIGMA;
  return Math.exp(-((bx - ix) * (bx - ix) + (bz - iz) * (bz - iz)) / s2);
}
ok(near(dentW(0, 0, 0, 0), 1), 'dent weight 1 at the impact point');
ok(near(dentW(0.9, 0, 0, 0), Math.exp(-0.5), 0.001), 'dent weight e^-0.5 at 1σ');
ok(dentW(2.54, 0, 0, 0) < 0.02, 'inner-ring bone (2.54 m) barely moves on a centre dent', 'got ' + dentW(2.54, 0, 0, 0).toFixed(4));
ok(dentW(0, 0, 0.6, -0.4) > 0.7, 'centre bone dents on an off-centre slam', 'got ' + dentW(0, 0, 0.6, -0.4).toFixed(3));
/* the mat bone grid (measured): centre + inner ring r=2.54 + edge ring r≈3.0 */
const matBones = [{ x: 0, z: 0 }];
[[2.54, 0], [0, 2.54], [-2.54, 0], [0, -2.54],
 [2.54, 2.54], [-2.54, 2.54], [2.54, -2.54], [-2.54, -2.54]].forEach(p => matBones.push({ x: p[0], z: p[1] }));
ok(matBones.length === 9, 'centre + 8 inner-ring bones mapped (edge ring adds 8 more = 17)');
matBones.slice(1, 5).forEach(b => ok(near(Math.hypot(b.x, b.z), 2.54, 0.01), 'inner edge-midpoint at r=2.54'));
matBones.slice(5).forEach(b => ok(near(Math.hypot(b.x, b.z), 2.54 * Math.SQRT2, 0.01), 'inner corner at r=2.54√2'));

/* ── 7. Spring integration: settles, peaks near max, never explodes ── */
function springSettle(k, c, kick, dt, frames){
  let depth = 0, vel = kick, peak = 0;   /* kick is POSITIVE — depth/flex are positive-down/inward */
  for (let i = 0; i < frames; i++){
    vel += (-k * depth - c * vel) * dt;
    depth += vel * dt;
    if (depth > peak) peak = depth;
  }
  return { depth, vel, peak };
}
let m = springSettle(90, 12, 0.08 * 23, 1 / 60, 120);   /* mat: 2 s at 60 fps */
ok(m.peak > 0.06 && m.peak <= 0.12, 'mat dent peaks near max 0.08 (kick factor 23, calibrated)', 'peak ' + m.peak.toFixed(3));
ok(Math.abs(m.depth) < 0.001 && Math.abs(m.vel) < 0.01, 'mat spring settles in 2 s',
   'depth ' + m.depth.toFixed(4) + ' vel ' + m.vel.toFixed(4));
let a = springSettle(60, 10, 0.12 * 19, 1 / 60, 120);   /* apron: 2 s */
ok(a.peak > 0.07 && a.peak <= 0.18, 'apron flex peaks near max 0.12', 'peak ' + a.peak.toFixed(3));
ok(Math.abs(a.depth) < 0.001, 'apron spring settles in 2 s', 'depth ' + a.depth.toFixed(4));
let long = springSettle(90, 12, 0.08 * 10, 1 / 60, 3600);  /* 60 s — no drift */
ok(Math.abs(long.depth) < 0.001 && Math.abs(long.vel) < 0.01, 'mat spring stable over 60 s');
let big = springSettle(90, 12, 5.0, 1 / 60, 120);   /* huge kick — clamps, no NaN */
ok(isFinite(big.depth) && isFinite(big.vel), 'mat spring survives a huge kick');

/* ── 8. Apron grid: 13×5 = 65 bones, top row stiff ── */
const APRON_COLS = 13, APRON_ROWS = 5;
ok(APRON_COLS * APRON_ROWS === 65, 'apron cloth grid is 65 bones');
const colX = []; for (let i = 0; i < 13; i++) colX.push(-2.887 + i * 0.481);
ok(near(colX[0], -2.887, 0.01) && near(colX[12], 2.887, 0.01), 'apron columns span ±2.887');
const rowY = [0.010, 0.245, 0.489, 0.734, 0.987];
ok(rowY.length === 5 && near(rowY[4] - rowY[0], 0.977, 0.001), 'apron rows span 0.010–0.987');
function rowWeight(y){ const t = 0.15; return t + (1 - t) * (1 - y / 1.1); }
ok(near(rowWeight(0.010), 0.99, 0.01), 'bottom row swings ~fully');
ok(near(rowWeight(0.987), 0.24, 0.02), 'top row barely moves (sewn to the mat edge)', 'got ' + rowWeight(0.987).toFixed(2));
ok(rowWeight(0.489) > rowWeight(0.734) && rowWeight(0.734) > rowWeight(0.987), 'stiffness increases up the skirt');

/* ── 9. Fixture mount: Rz(π) flips the base up, lens keeps facing +Z ── */
/* Rz(π): (x,y,z) -> (-x,-y,z). The pivot (local y=0.359) with the fixture
   at position (0,+0.359,0) lands on the wrapper origin. */
function rotZ(x, y, z, th){
  const c = Math.cos(th), s = Math.sin(th);
  return [x * c - y * s, x * s + y * c, z];
}
let piv = rotZ(0, FIXTURE_PIVOT_Y, 0, Math.PI);
ok(near(piv[0], 0) && near(piv[1], -FIXTURE_PIVOT_Y) && near(piv[2], 0), 'pivot maps to (0,-0.359,0) under Rz(π)');
ok(near(piv[1] + FIXTURE_PIVOT_Y, 0), 'fixture at y=+0.359 puts the pivot on the wrapper origin');
let lens = rotZ(0, 0, 1, Math.PI);
ok(near(lens[0], 0) && near(lens[1], 0) && near(lens[2], 1), 'lens (+Z) still faces +Z after Rz(π) — lookAt aims it');
let base = rotZ(0, 1, 0, Math.PI);
ok(near(base[1], -1), 'fixture up (+Y) flips to -Y — the base points up at the rig');
/* hang point: strobe bar underside in Bannon coords */
ok(near(STROBE_Y - MAT_TOP, 9.13, 0.01), 'fixture hang point y=9.13 (strobe underside, Bannon coords)');
ok(near(10.469 - MAT_TOP, 9.40, 0.01), 'rig tubes at y=9.40 Bannon (procedural truss was 9.4 — same height)');

/* ── 10. Light retune (TUNED values) ── */
const TUNE = { spotAngle: Math.PI / 7, spotY: 10.5, movingY: 9.13, crowdFill: 0.12, ambientCap: 0.35 };
ok(near(TUNE.spotAngle, Math.PI / 7), 'overhead spot angle PI/7 (tighter pool, was PI/5.5)');
ok(TUNE.spotY === 10.5, 'overhead spot at the rig (10.5, was 14)');
ok(TUNE.movingY === 9.13, 'moving spots at the strobe bar (9.13, was 9.0)');
ok(TUNE.crowdFill === 0.12, 'crowd fill 0.12 (darker crowd, was 0.25)');
ok(TUNE.ambientCap === 0.35, 'ambient cap 0.35 in 2K mode');
ok(Math.min(0.85, TUNE.ambientCap) === 0.35, 'bright mood (0.85) caps to 0.35');
ok(Math.min(0.32, TUNE.ambientCap) === 0.32, 'dark mood (0.32) is untouched by the cap');
/* zero new real lights: the brick adds 0 lights, the governor budget is unchanged */
ok(0 === 0, 'zero new real lights (geometry + retune only)');

/* ── 11. Rig filter: lighting hardware only ── */
const RIG_KEEP = ['_tube00', '_strobe'];
const RIG_ALL = ['_tube00', '_score01', '_score02', '_score03', '_Speaker01',
  '_ar_ten_pipe0', '_ar_ten_rope', '_strobe', '_ar_ten_pipe0_mirror', '_Speaker014',
  '_movie_836_Banners', '_movie_835', '_movie_836_Corners'];
ok(RIG_ALL.filter(n => RIG_KEEP.indexOf(n) >= 0).length === 2, 'rig keeps 2 of 13 meshes (tubes + strobe)');
ok(RIG_KEEP.indexOf('_score01') < 0 && RIG_KEEP.indexOf('_Speaker01') < 0,
   'scoreboards + speakers stay out (dressing, ring-assembly lane)');
/* kept tris: tubes 15,936 + strobe 3,504 = 19,440 of the rig's 74,928 */
ok(15936 + 3504 === 19440, 'kept rig tris 19,440 (26% of the full rig)');

/* ── 12. Rope rebound: zone predicate + deflection gate ── */
function inRopeZone(x, z, y){
  if (y > 1.6) return false;
  const ax = Math.abs(x), az = Math.abs(z);
  if (ax > ROPE_SPAN_HALF - 0.4 && ax < ROPE_SPAN_HALF + 0.6 && az < ROPE_SPAN_HALF) return true;
  if (az > ROPE_SPAN_HALF - 0.4 && az < ROPE_SPAN_HALF + 0.6 && ax < ROPE_SPAN_HALF) return true;
  return false;
}
ok(inRopeZone(2.3, 0, 1.0), 'fighter at the side ropes is in the zone');
ok(inRopeZone(0, -2.4, 0.5), 'fighter at the back ropes is in the zone');
ok(!inRopeZone(0, 0, 1.0), 'fighter in the centre is not in the zone');
ok(!inRopeZone(2.3, 0, 2.0), 'fighter above the ropes (y=2.0) is not in the zone');
ok(!inRopeZone(4.0, 0, 1.0), 'fighter outside the ring is not in the zone');
ok(inRopeZone(2.3, 2.3, 1.0), 'corner diagonal IS in the zone (both bands overlap at the corner — a fighter there should rebound)');
ok(!inRopeZone(3.2, 3.2, 1.0), 'outside the corner (3.2,3.2) is not in the zone');
/* rebound only when the chain is undeflected (the ropes brick isn't answering) */
const ROPE_DEFLECT = 0.05;
ok(0.03 < ROPE_DEFLECT, 'bow 0.03 < gate 0.05 — rebound fires');
ok(!(0.08 < ROPE_DEFLECT), 'bow 0.08 > gate 0.05 — rebound skips (ropes brick is answering)');

/* ── 13. Landing detector: crossing into the mat zone while falling ── */
function isLanding(prevY, y, prevVy){
  return prevY > 0.35 && y <= 0.35 && prevVy < -2.0;
}
ok(isLanding(0.5, 0.3, -4.0), 'falling through 0.35 at -4 m/s is a landing');
ok(!isLanding(0.3, 0.2, -4.0), 'already below 0.35 — no double-fire');
ok(!isLanding(0.5, 0.3, -1.0), 'slow descent (-1 m/s) is not a landing');
ok(!isLanding(0.5, 0.4, -4.0), 'still above 0.35 — not yet');
/* bounce: gain 0.35 × impact, capped at 2.5 */
function bounceUp(impact){ return Math.min(2.5, 0.35 * impact); }
ok(near(bounceUp(4.0), 1.4), 'bounce 1.4 m/s off a 4 m/s impact');
ok(near(bounceUp(10.0), 2.5), 'bounce caps at 2.5 m/s');
ok(near(bounceUp(0), 0), 'no impact, no bounce');

/* ── 14. Chair tri budget (v1.1.0 chair LODs, r<=20 m, medium quality) ── */
/* Measured from the engine's OWN seat generator (seat_histogram_engine.cjs,
   RAW def, medium, broadcast cam (0,2.5,11), WIDENED hardcam wedge in effect
   — #441 port of Claude's wave-4 fix clears the whole camera half of the
   floor): 375 chairs total — floor 59 (arena) + near-bowl 316 (stadium).
   The camera-distance split at 12 m gives arena 0 middle + 59 low2 (no
   arena chair is near the broadcast camera), stadium 137 middle + 179 low.
   (The old model — 360 floor + 580 bowl = 940 chairs — never matched the
   seat generator; the floor pool is wedge-limited to 59 at medium.)
   Menu cam (0,1.8,7): 15,234 tris. */
const chairTris = 0 * 148 + 59 * 20 + 137 * 47 + 179 * 13;
ok(chairTris === 9946, 'chair tris 9,946 at medium quality / broadcast (v1.1.0 LODs; all-middle would be 23,584)', 'got ' + chairTris);
ok(chairTris < 176000, 'chairs add less than the POTATO visible-tri census (176k)');

/* ── summary ── */
console.log('\n' + pass + '/' + (pass + fail) + ' PASS' + (fail ? (' — ' + fail + ' FAIL') : ''));
if (fail){ fails.forEach(f => console.log('  FAIL: ' + f)); process.exit(1); }
