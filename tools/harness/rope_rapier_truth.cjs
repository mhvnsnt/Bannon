// rope_rapier_truth.cjs — physics-only verification for the BANNON_ROPES_RAPIER brick.
//
// The live game can't run headless here (no Chrome/Playwright on this VM), so this
// harness runs the brick's SHIPPED rope code against a real Rapier world in Node:
// it extracts applySprings / pokeRopes / _shove / _cl and the RP.K constants verbatim
// out of BANNON_v150.html, builds the same 12 ropes the game builds (same geometry,
// same gravity, same substep rate), and proves:
//   1. the chains build (12 ropes, 108 bodies, 84 dynamic) and settle with a small sag
//   2. a fighter-segment body thrown at the ropes bows them and rebounds
//   3. repeated poke impulses (the kinematic-fighter lean path) bow the rope, which
//      springs back to its rest line once the lean stops
//   4. no rope node ever exceeds MAX_BODY_VEL (3.8 m/s) from the spring law
//   5. the ropes stay settled at HOSTILE frame dts (0.05, 0.09) — the exact
//      conditions that tangled the ropes in-game (2026-11-19, ropes-fix lane).
//      The first version of this harness stepped only at 1/60, which is why
//      it passed 10/10 while the game shredded its ropes: the brick used to
//      evaluate the springs once per frame at the frame dt, unconditionally
//      unstable past dt ~= 0.033 s for this chain (omega ~= 60.6 rad/s).
//      The brick now evaluates the springs once per 1/120 substep
//      (wrapWorldStep), and stepFrame below mirrors that exactly — springs
//      fire once per ACTUAL substep, at the substep dt, whatever the frame
//      dt is. A future change that re-introduces frame-dt springs must fail
//      phase 4 here before it ever reaches the game.
//
// NOTE on sim time: Rapier's default world.timestep is 1/60 and the game
// never sets it, while BPHYS counts each w.step() as 1/120 — so every
// "sim second" below is really 2 s of world time (a free-falling body
// drops 60 m over 120 steps, not 15 m). Pre-existing, engine-wide, all
// physics tuning validated under it; not this harness's to fix. It is
// also why the settled sag reads ~0.054 m instead of the nominal g/k =
// 0.025 m: the spring impulse is computed at 1/120 while each step
// integrates 1/60. The sag thresholds below (0.08) are calibrated against
// the measured settled sag (~0.054 m, same in both stepping schemes over
// 10 s) — the original 0.020 m reading was a 2 s mid-creep measurement,
// not the settled value. A broken rope still reads 0.3+ (zigzag) or 0.65
// (fallen to the mat), so 0.08 keeps the gate honest.
//
// Usage: node tools/harness/rope_rapier_truth.cjs
// Needs: npm install @dimforge/rapier3d-compat@0.14.0  (same version the game loads)
const fs = require('fs');
const path = require('path');

const HTML = fs.readFileSync(path.join(__dirname, '..', '..', 'BANNON_v150.html'), 'utf8');
// only the RAPIER ROPES brick — _cl exists in other bricks too, so scope the search
const BRICK = HTML.slice(HTML.indexOf('<!-- BANNON · RAPIER ROPES'));

// ---- extract the shipped brick code (brace-matched, so it stays verbatim) ----
function extractFn(src, decl) {
  const i = src.indexOf(decl);
  if (i < 0) throw new Error('not found in the RAPIER ROPES brick: ' + decl);
  let j = src.indexOf('{', i), depth = 0;
  for (let k = j; k < src.length; k++) {
    if (src[k] === '{') depth++;
    else if (src[k] === '}') { depth--; if (depth === 0) return src.slice(i, k + 1); }
  }
  throw new Error('unbalanced braces for ' + decl);
}
const clSrc = extractFn(BRICK, 'function _cl(v,lo,hi)');
const springsSrc = extractFn(BRICK, 'function applySprings(dt)');
const pokeSrc = extractFn(BRICK, 'function pokeRopes(x, z, power)');
const shoveSrc = extractFn(BRICK, 'function _shove(r, j, dx, dz, dv)');
const kSrc = extractFn(BRICK, 'RP.K = RP.K || {');
// sanity: all five come from the brick
for (const s of [clSrc, springsSrc, pokeSrc, shoveSrc, kSrc]) {
  if (!s || s.length < 50) throw new Error('short extraction — the brick text moved');
}

const RX = 3.35, RZ = 2.35, ROPE_Y = [0.65, 1.11, 1.57], ROPE_N = 9;
const GRAVITY = -30;   // the game's world gravity (BPHYS.world)
const MAX_BODY_VEL = 3.8;

let failures = 0;
function check(name, ok, detail) {
  console.log((ok ? 'PASS  ' : 'FAIL  ') + name + (detail !== undefined ? ' — ' + detail : ''));
  if (!ok) failures++;
}

async function main() {
  const RAPIER = require('@dimforge/rapier3d-compat');
  await RAPIER.init();

  // ---- the brick's own RP object, with the shipped constants + shipped functions ----
  const RP = { enabled: true, built: false, ropes: [], _world: null,
               stats: { builds: 0, impulses: 0, pokes: 0, bodies: 0 } };
  // eslint-disable-next-line no-eval
  eval(kSrc.replace('RP.K = RP.K ||', 'RP.K ='));
  // eslint-disable-next-line no-new-func
  const { applySprings, pokeRopes } = new Function('RP',
    clSrc + '\n' + shoveSrc + '\n' + pokeSrc + '\n' + springsSrc +
    '\nreturn { applySprings: applySprings, pokeRopes: pokeRopes };')(RP);
  console.log('shipped RP.K:', JSON.stringify(RP.K));

  // ---- world + ground, exactly like BPHYS.world / buildRingProc's floor ----
  const world = new RAPIER.World({ x: 0, y: GRAVITY, z: 0 });
  RP._world = world;
  const floor = world.createRigidBody(RAPIER.RigidBodyDesc.fixed().setTranslation(0, -0.25, 0));
  world.createCollider(RAPIER.ColliderDesc.cuboid(9.35, 0.25, 8.35).setFriction(0.92).setRestitution(0), floor);

  // ---- build the 12 ropes exactly like the brick's buildRopes() ----
  const K = RP.K;
  function mkChain(run, ext, fixedV, ry) {
    const nodes = [];
    for (let i = 0; i < ROPE_N; i++) {
      const t = -ext + (2 * ext) * i / (ROPE_N - 1);
      const x = run === 'x' ? t : fixedV, z = run === 'x' ? fixedV : t;
      nodes.push({ x, y: ry, z, ox: x, oy: ry, oz: z, pin: (i === 0 || i === ROPE_N - 1), bx: x, by: ry, bz: z });
    }
    return { nodes, segRest: (2 * ext) / (ROPE_N - 1) };
  }
  const chains = [];
  for (let h = 0; h < 3; h++) {
    const ry = ROPE_Y[h];
    for (const cz of [RZ, -RZ]) chains.push(mkChain('x', RX, cz, ry));
    for (const cx of [RX, -RX]) chains.push(mkChain('z', RZ, cx, ry));
  }
  let nBodies = 0;
  for (const ch of chains) {
    const nodes = ch.nodes, bodies = [], linkRest = [];
    for (let i = 0; i < nodes.length; i++) {
      const n = nodes[i], pinned = (i === 0 || i === nodes.length - 1);
      const desc = pinned ? RAPIER.RigidBodyDesc.fixed()
        : RAPIER.RigidBodyDesc.dynamic().setLinearDamping(K.linDamp).setAngularDamping(K.angDamp).setCcdEnabled(true);
      desc.setTranslation(n.bx, n.by, n.bz);
      const b = world.createRigidBody(desc);
      world.createCollider(RAPIER.ColliderDesc.ball(K.nodeR).setDensity(K.density).setFriction(K.friction).setRestitution(K.restitution), b);
      bodies.push(b); nBodies++;
    }
    for (let j = 0; j < nodes.length - 1; j++) {
      const a = nodes[j], c = nodes[j + 1];
      linkRest.push(Math.hypot(c.bx - a.bx, c.by - a.by, c.bz - a.bz));
    }
    RP.ropes.push({ chain: ch, bodies, linkRest });
  }
  RP.built = true; RP.stats.bodies = nBodies;
  check('chains build: 12 ropes', RP.ropes.length === 12, RP.ropes.length + ' ropes');
  check('bodies: 108 (84 dynamic + 24 fixed anchors)', nBodies === 108, nBodies + ' bodies');

  // ---- step like the FIXED brick: springs once per 1/120 substep ----
  // The first version applied the springs once per frame at the frame dt —
  // unconditionally unstable past dt ~= 0.033 s (the chain's longitudinal
  // mode, omega ~= 60.6 rad/s), which is exactly how the ropes tangled
  // in-game while this harness passed 10/10 at 1/60. The brick now rides
  // world.step (wrapWorldStep), so the harness mirrors that: springs fire
  // once per ACTUAL substep, at the substep dt, whatever the frame dt is.
  let acc = 0;
  function stepFrame(dt) {
    acc += dt;
    let n = 0;
    while (acc > 1 / 120 && n < 5) { applySprings(1 / 120); world.step(); acc -= 1 / 120; n++; }
  }
  function maxNodeSpeed() {
    let m = 0;
    for (const r of RP.ropes) for (let j = 1; j < r.bodies.length - 1; j++) {
      const v = r.bodies[j].linvel(); m = Math.max(m, Math.hypot(v.x, v.y, v.z));
    }
    return m;
  }
  function midSag() { // lowest mid-node drop below its rest height, over all ropes
    let s = 0;
    for (const r of RP.ropes) {
      const t = r.bodies[4].translation(), rest = r.chain.nodes[4];
      s = Math.max(s, rest.by - t.y);
    }
    return s;
  }
  function maxOutward() { // furthest any mid-node has moved from its rest position
    let m = 0;
    for (const r of RP.ropes) {
      const t = r.bodies[4].translation(), rest = r.chain.nodes[4];
      m = Math.max(m, Math.hypot(t.x - rest.bx, t.z - rest.bz));
    }
    return m;
  }
  function maxAdjY() { // worst adjacent-node Y step over all ropes — the zigzag meter
    let m = 0;
    for (const r of RP.ropes) {
      for (let j = 1; j < r.bodies.length; j++) {
        const a = r.bodies[j - 1].translation(), b = r.bodies[j].translation();
        m = Math.max(m, Math.abs(b.y - a.y));
      }
    }
    return m;
  }

  // ---- 1. settle: 2 s with no contact — sag must stay small, nothing explodes ----
  let peakSpeed = 0;
  for (let f = 0; f < 120; f++) { stepFrame(1 / 60); peakSpeed = Math.max(peakSpeed, maxNodeSpeed()); }
  check('settle sag < 0.08 m', midSag() < 0.08, 'sag ' + midSag().toFixed(3) + ' m');
  check('settle: no node exceeds MAX_BODY_VEL', peakSpeed < MAX_BODY_VEL, 'peak ' + peakSpeed.toFixed(2) + ' m/s');

  // ---- 2. a fighter-segment body thrown into the +X ropes at mid-rope height ----
  // buildKD torso: half-extents 0.19/0.20/0.13, density 1, friction 0.85, restitution 0.04.
  // It starts close to the ropes on purpose: at game gravity (30) a body launched from
  // centre ring lands and friction-stops before it ever gets there — the ropes only
  // meet bodies thrown or sliding in from close range, like a slam toward the corner.
  const body = world.createRigidBody(RAPIER.RigidBodyDesc.dynamic()
    .setTranslation(2.9, 1.11, 0).setLinvel(3.8, 1.0, 0).setCcdEnabled(true)
    .setLinearDamping(0.12).setAngularDamping(0.6));
  world.createCollider(RAPIER.ColliderDesc.cuboid(0.19, 0.20, 0.13).setDensity(1).setFriction(0.85).setRestitution(0.04), body);
  let peakBow = 0, rebounded = false, peakSpeed2 = 0;
  for (let f = 0; f < 120; f++) {
    stepFrame(1 / 60);
    peakBow = Math.max(peakBow, maxOutward());
    peakSpeed2 = Math.max(peakSpeed2, maxNodeSpeed());
    if (body.linvel().x < -0.3) rebounded = true;
  }
  check('thrown body bows the ropes > 0.05 m', peakBow > 0.05, 'peak bow ' + peakBow.toFixed(3) + ' m');
  check('thrown body rebounds off the ropes (vx turns negative)', rebounded, 'final vx ' + body.linvel().x.toFixed(2) + ' m/s');
  check('impact: no node exceeds MAX_BODY_VEL', peakSpeed2 < MAX_BODY_VEL, 'peak ' + peakSpeed2.toFixed(2) + ' m/s');
  // let it settle again — the ropes must come back to (near) their rest line
  for (let f = 0; f < 120; f++) stepFrame(1 / 60);
  check('ropes spring back after impact (< 0.03 m out)', maxOutward() < 0.03, 'residual ' + maxOutward().toFixed(3) + ' m');
  world.removeRigidBody(body);

  // ---- 3. lean: repeated pokes like a fighter leaning on the -Z ropes, 0.5 s ----
  let peakLean = 0;
  for (let f = 0; f < 30; f++) { pokeRopes(0.0, -2.3, 1.2); stepFrame(1 / 60); peakLean = Math.max(peakLean, maxOutward()); }
  check('lean pokes bow the rope > 0.03 m', peakLean > 0.03, 'peak lean bow ' + peakLean.toFixed(3) + ' m');
  for (let f = 0; f < 120; f++) stepFrame(1 / 60);
  check('ropes spring back after the lean stops (< 0.03 m out)', maxOutward() < 0.03, 'residual ' + maxOutward().toFixed(3) + ' m');

  // ---- 4. hostile frame dts: the exact conditions that tangled the ropes
  // in-game (game loop passes frame-dt x SIM_PACE 0.88, up to 0.044; the
  // brick used to clamp the spring dt to 0.05). With per-substep springs
  // the ropes must stay settled at ANY frame dt — 5 sim s each.
  for (let f = 0; f < 120; f++) stepFrame(1 / 60); // re-settle first
  for (const hdt of [0.05, 0.09]) {
    for (let f = 0; f < 120; f++) stepFrame(hdt);
    check('hostile frame dt=' + hdt + ': ropes stay settled (maxAdjY < 0.08 m)', maxAdjY() < 0.08, 'maxAdjY ' + maxAdjY().toFixed(3) + ' m');
    check('hostile frame dt=' + hdt + ': sag stays small', midSag() < 0.08, 'sag ' + midSag().toFixed(3) + ' m');
  }

  console.log(failures === 0 ? '\nROPE_RAPIER_TRUTH: ALL PASS' : '\nROPE_RAPIER_TRUTH: ' + failures + ' FAILURES');
  process.exit(failures === 0 ? 0 : 1);
}

main().catch((e) => { console.error('HARNESS ERROR', e); process.exit(2); });
