// rope_2k_truth.cjs — physics-only verification for the BANNON_ROPES_2K brick.
//
// Runs the brick's SHIPPED code against a real Rapier world in Node (same pattern as
// rope_rapier_truth.cjs: the wave functions, the Catmull-Rom sampler, the chain
// upgrade/restore and the K constants are extracted verbatim out of BANNON_v150.html
// with brace matching, so the harness tests what ships, not a copy). Proves:
//   1. WAVE TRAVEL: a packet injected at node 4 arrives at the far half of the rope
//      LATER than at the near half (it travels, it doesn't teleport), reaches the far
//      end, reflects off the turnbuckle and comes back — with a vertical dip.
//   2. 17-NODE RAPIER STABILITY: the 12 ropes x 17 bodies settle, bow + rebound a
//      thrown body, spring back after a lean, and stay settled at hostile frame dts
//      (0.05, 0.09) — the exact conditions that tangled the ropes in-game. The springs
//      still evaluate once per 1/120 s substep; a future change that re-introduces
//      frame-dt springs must fail here first.
//   3. 60 s SIMULATED MATCH: pokes + thrown bodies + mixed hostile dts for 60 sim
//      seconds — no tangle (maxAdjY stays small, no node escapes 2 m from rest).
//   4. SMOOTHNESS: the Catmull-Rom render of a bowed 17-node rope has sub-2-degree
//      kinks between sub-segments, vs 5+ degrees for the old 9-node straight chords.
//   5. KILL-SWITCH ROUND TRIP: upgrade 9->17->9 restores segBase/segCount/segRest
//      and the rest positions exactly.
//   6. REBOUND ARITHMETIC: 0.78 base x 1.25 hammer = 0.975 — never returns more than
//      the incoming speed; a fully-bowed rope still returns a real rebound.
//
// Usage: node tools/harness/rope_2k_truth.cjs
// Needs: npm install @dimforge/rapier3d-compat@0.14.0 (same version the game loads)
const fs = require('fs');
const path = require('path');

const HTML = fs.readFileSync(path.join(__dirname, '..', '..', 'BANNON_v150.html'), 'utf8');
const BRICK2K = HTML.slice(HTML.indexOf('<!-- BANNON · 2K ROPES'));
if (!BRICK2K.startsWith('<!-- BANNON')) throw new Error('2K ROPES brick not found in BANNON_v150.html');
const BRICK_RAPIER = HTML.slice(HTML.indexOf('<!-- BANNON · RAPIER ROPES'));

function extractFn(src, decl) {
  const i = src.indexOf(decl);
  if (i < 0) throw new Error('not found: ' + decl);
  let j = src.indexOf('{', i), depth = 0;
  for (let k = j; k < src.length; k++) {
    if (src[k] === '{') depth++;
    else if (src[k] === '}') { depth--; if (depth === 0) return src.slice(i, k + 1); }
  }
  throw new Error('unbalanced braces for ' + decl);
}

// ---- extract the shipped 2K code ----
const stepWaveSrc = extractFn(BRICK2K, 'function stepWaveState(S, dt, K)');
const injectWaveSrc = extractFn(BRICK2K, 'function injectWaveState(S, j0, ampH, ampV)');
const crSrc = extractFn(BRICK2K, 'function catmullRomPoint(P, u, out)');
const k2Src = extractFn(BRICK2K, 'K2.K = K2.K || {');
const ropesSrc = extractFn(BRICK2K, 'function _ropes()');
const mkNodesSrc = extractFn(BRICK2K, 'function _mkNodes(ch, n)');
const rebuildRapierSrc = extractFn(BRICK2K, 'function _rebuildRapier()');
const upgradeSrc = extractFn(BRICK2K, 'function upgradeChains()');
const restoreSrc = extractFn(BRICK2K, 'function restoreChains()');
// ---- extract the shipped RAPIER spring code (same as rope_rapier_truth.cjs) ----
const clSrc = extractFn(BRICK_RAPIER, 'function _cl(v,lo,hi)');
const springsSrc = extractFn(BRICK_RAPIER, 'function applySprings(dt)');
const pokeSrc = extractFn(BRICK_RAPIER, 'function pokeRopes(x, z, power)');
const shoveSrc = extractFn(BRICK_RAPIER, 'function _shove(r, j, dx, dz, dv)');
const kSrc = extractFn(BRICK_RAPIER, 'RP.K = RP.K || {');
for (const s of [stepWaveSrc, injectWaveSrc, crSrc, k2Src, ropesSrc, mkNodesSrc, upgradeSrc, restoreSrc,
                 clSrc, springsSrc, pokeSrc, shoveSrc, kSrc]) {
  if (!s || s.length < 50) throw new Error('short extraction — the brick text moved');
}

const RX = 3.35, RZ = 2.35, ROPE_Y = [0.65, 1.11, 1.57], ROPE_N = 17;
const GRAVITY = -30;
const MAX_BODY_VEL = 3.8;

let failures = 0;
function check(name, ok, detail) {
  console.log((ok ? 'PASS  ' : 'FAIL  ') + name + (detail !== undefined ? ' — ' + detail : ''));
  if (!ok) failures++;
}

async function main() {
  // ================= 2K pure functions (no Rapier needed) =================
  const K2 = { N: 17, SUB: 32, stats: { upgrades: 0, restores: 0, injects: 0, spikes: 0, frames: 0 }, _wave: null };
  eval(k2Src.replace('K2.K = K2.K ||', 'K2.K ='));   // eslint-disable-line no-eval
  console.log('shipped K2.K:', JSON.stringify(K2.K));
  const waveFns = new Function('K2', 'window',   // eslint-disable-line no-new-func
    ropesSrc + '\n' + stepWaveSrc + '\n' + injectWaveSrc + '\n' + crSrc + '\n' + mkNodesSrc + '\n' +
    rebuildRapierSrc + '\n' + upgradeSrc + '\n' + restoreSrc +
    '\nreturn { stepWaveState, injectWaveState, catmullRomPoint, upgradeChains, restoreChains };'
  )(K2, { __ringRopes: null, BANNON_ROPES_RAPIER: { built: false } });
  const { stepWaveState, injectWaveState, catmullRomPoint, upgradeChains, restoreChains } = waveFns;

  // ---- 1. WAVE TRAVEL: packet at node 4 on an X rope (dx = 6.7/16) ----
  {
    const dx = (2 * RX) / 16;
    const S = { h: new Float64Array(17), hv: new Float64Array(17),
                v: new Float64Array(17), vv: new Float64Array(17), dx };
    injectWaveState(S, 4, 2.4 * K2.K.waveGain, -2.4 * K2.K.dipGain);
    const maxIn = (a, b, t) => { let m = 0; for (let i = a; i <= b; i++) m = Math.max(m, Math.abs(S.h[i])); return m; };
    // total wave energy (kinetic + potential): displacement RMS alone is not
    // monotonic — energy sloshes between KE and PE as packets reflect — but the
    // energy must decay under the velocity damping.
    const energy = () => {
      let e = 0;
      const c2 = (K2.K.waveC * K2.K.waveC) / (dx * dx);
      for (let i = 1; i < 16; i++) e += S.hv[i] * S.hv[i] + S.vv[i] * S.vv[i];
      for (let i = 0; i < 16; i++) { const dh = S.h[i + 1] - S.h[i], dv = S.v[i + 1] - S.v[i]; e += c2 * (dh * dh + dv * dv); }
      return e;
    };
    let peakAmp = 0, farAt01 = 0, farAt03 = 0, nearAt12 = 0, minV = 0, eAt05 = 0, eAt20 = 0, peakT = 0;
    for (let f = 0; f < 180; f++) {   // 3 s at 1/60
      stepWaveState(S, 1 / 60, K2.K);
      const t = (f + 1) / 60;
      const amp = maxIn(1, 15);
      if (amp > peakAmp) { peakAmp = amp; peakT = t; }
      if (Math.abs(t - 0.1) < 1 / 120) farAt01 = maxIn(10, 15);
      if (Math.abs(t - 0.3) < 1 / 120) farAt03 = maxIn(10, 15);
      if (Math.abs(t - 0.5) < 1 / 120) eAt05 = energy();
      if (Math.abs(t - 1.2) < 1 / 120) nearAt12 = maxIn(1, 6);
      if (Math.abs(t - 2.0) < 1 / 120) eAt20 = energy();
      for (let i = 1; i < 16; i++) if (S.v[i] < minV) minV = S.v[i];
      if (!isFinite(amp)) break;
    }
    console.log('wave: peakAmp ' + peakAmp.toFixed(3) + ' m at t=' + peakT.toFixed(2) + 's; far-half @0.1s ' +
      farAt01.toFixed(4) + ', @0.3s ' + farAt03.toFixed(3) + '; near-half @1.2s ' + nearAt12.toFixed(3) +
      '; energy @0.5s ' + eAt05.toFixed(2) + ', @2.0s ' + eAt20.toFixed(2) + ' (ratio ' + (eAt20 / eAt05).toFixed(2) +
      '); min vertical dip ' + minV.toFixed(3) + ' m');
    check('wave: packet has real amplitude (0.03–0.22 m)', peakAmp > 0.03 && peakAmp <= 0.22, 'peak ' + peakAmp.toFixed(3) + ' m');
    check('wave: far half still quiet at 0.1 s (it travels, not teleports)', farAt01 < 0.005, 'far-half max ' + farAt01.toFixed(4) + ' m');
    check('wave: far half reached by 0.3 s', farAt03 > 0.02, 'far-half max ' + farAt03.toFixed(3) + ' m');
    check('wave: reflected wave returns to the near half by 1.2 s', nearAt12 > 0.01, 'near-half max ' + nearAt12.toFixed(3) + ' m');
    check('wave: energy decays over time (< 0.7x in 1.5 s)', eAt20 < 0.7 * eAt05, 'ratio ' + (eAt20 / eAt05).toFixed(2));
    check('wave: vertical dip goes DOWN on impact', minV < -0.01, 'min dip ' + minV.toFixed(3) + ' m');
  }

  // ---- 4. SMOOTHNESS: CR curve vs straight chords, on two profiles ----
  // The gentle bow is the common case; the sharp packet (a ripple at peak) is
  // where the segmented look shows worst — the 9-node chain samples it with
  // ~2 nodes, so the chords draw a triangle. Both are measured honestly.
  {
    const bow17 = new Float64Array(17 * 3), bow9 = new Float64Array(9 * 3);
    for (let i = 0; i < 17; i++) {
      const t = -RX + (2 * RX) * i / 16;
      const bow = 0.3 * (1 - (t / RX) * (t / RX));
      bow17[i * 3] = t; bow17[i * 3 + 1] = 1.11; bow17[i * 3 + 2] = RZ + bow;
    }
    for (let i = 0; i < 9; i++) {
      const t = -RX + (2 * RX) * i / 8;
      const bow = 0.3 * (1 - (t / RX) * (t / RX));
      bow9[i * 3] = t; bow9[i * 3 + 1] = 1.11; bow9[i * 3 + 2] = RZ + bow;
    }
    const pkt17 = new Float64Array(17 * 3), pkt9 = new Float64Array(9 * 3);
    for (let i = 0; i < 17; i++) {
      const t = -RX + (2 * RX) * i / 16;
      const g = 0.13 * Math.exp(-((i - 8) * (i - 8)) / (2 * 1.5 * 1.5));
      pkt17[i * 3] = t; pkt17[i * 3 + 1] = 1.11; pkt17[i * 3 + 2] = RZ + g;
    }
    for (let i = 0; i < 9; i++) {
      const t = -RX + (2 * RX) * i / 8;
      const x = (t + RX) / (2 * RX) * 16;
      const g = 0.13 * Math.exp(-((x - 8) * (x - 8)) / (2 * 1.5 * 1.5));
      pkt9[i * 3] = t; pkt9[i * 3 + 1] = 1.11; pkt9[i * 3 + 2] = RZ + g;
    }
    const kink = (pts, nSub) => {   // max angle between adjacent rendered segments, degrees
      const a = [0, 0, 0], b = [0, 0, 0];
      let maxK = 0;
      const N = pts.length / 3;
      const at = (u, out) => {
        if (nSub) { catmullRomPoint(pts, u, out); return; }
        const i = Math.min(N - 2, Math.floor(u)), f = u - i;
        for (let k = 0; k < 3; k++) out[k] = pts[i * 3 + k] * (1 - f) + pts[(i + 1) * 3 + k] * f;
      };
      const segs = nSub || (N - 1);
      let px = 0, py = 0, pz = 0;
      for (let s = 0; s < segs; s++) {
        at((s / segs) * (N - 1), a); at(((s + 1) / segs) * (N - 1), b);
        const dx = b[0] - a[0], dy = b[1] - a[1], dz = b[2] - a[2];
        const len = Math.hypot(dx, dy, dz) || 1e-9;
        if (s > 0) {
          const dot = Math.max(-1, Math.min(1, (dx * px + dy * py + dz * pz) / len));
          maxK = Math.max(maxK, Math.acos(dot) * 180 / Math.PI);
        }
        px = dx / len; py = dy / len; pz = dz / len;
      }
      return maxK;
    };
    const crBow = kink(bow17, 32), chordBow = kink(bow9, 0);
    const crPkt = kink(pkt17, 32), chordPkt = kink(pkt9, 0);
    // CR must pass through the nodes
    const o = [0, 0, 0];
    let nodeErr = 0;
    for (let i = 0; i < 17; i++) {
      catmullRomPoint(bow17, i, o);
      nodeErr = Math.max(nodeErr, Math.abs(o[0] - bow17[i * 3]) + Math.abs(o[1] - bow17[i * 3 + 1]) + Math.abs(o[2] - bow17[i * 3 + 2]));
    }
    console.log('smoothness: gentle bow — CR ' + crBow.toFixed(2) + ' deg vs chords ' + chordBow.toFixed(2) +
      ' deg; sharp packet — CR ' + crPkt.toFixed(2) + ' deg vs chords ' + chordPkt.toFixed(2) +
      ' deg; node error ' + nodeErr.toExponential(1));
    check('smoothness: CR max kink < 2 deg on a normal bow', crBow < 2, crBow.toFixed(2) + ' deg');
    check('smoothness: CR is 2x+ smoother than chords on a bow', crBow * 2 < chordBow, crBow.toFixed(2) + ' vs ' + chordBow.toFixed(2));
    check('smoothness: CR is 2x+ smoother than chords on a sharp packet', crPkt * 2 < chordPkt, crPkt.toFixed(2) + ' vs ' + chordPkt.toFixed(2));
    check('smoothness: CR curve passes through the nodes', nodeErr < 1e-9, 'err ' + nodeErr.toExponential(1));
  }

  // ---- 5. KILL-SWITCH ROUND TRIP on mock chains ----
  {
    const mkChain = (run, ext, fixedV, ry) => {
      const nodes = [];
      for (let i = 0; i < 9; i++) {
        const t = -ext + (2 * ext) * i / 8;
        nodes.push({ x: run === 'x' ? t : fixedV, y: ry, z: run === 'x' ? fixedV : t,
                     ox: 0, oy: ry, oz: 0, pin: (i === 0 || i === 8),
                     bx: run === 'x' ? t : fixedV, by: ry, bz: run === 'x' ? fixedV : t });
      }
      return { nodes, segBase: 0, segCount: 8, segRest: (2 * ext) / 8, run, ext, ry, fixedV };
    };
    const RR = [];
    for (let h = 0; h < 3; h++) {
      for (const cz of [RZ, -RZ]) RR.push({ chain: mkChain('x', RX, cz, ROPE_Y[h]) });
      for (const cx of [RX, -RX]) RR.push({ chain: mkChain('z', RZ, cx, ROPE_Y[h]) });
    }
    RR.forEach((r, i) => { r.chain.segBase = i * 8; });
    const restBefore = JSON.stringify(RR.map(r => r.chain.nodes.map(n => [n.bx, n.by, n.bz])));
    // rebind window for the extracted upgrade/restore (they read window.__ringRopes)
    const win = { __ringRopes: RR, BANNON_ROPES_RAPIER: { built: false } };
    const fns2 = new Function('K2', 'window',   // eslint-disable-line no-new-func
      ropesSrc + '\n' + mkNodesSrc + '\n' + rebuildRapierSrc + '\n' + upgradeSrc + '\n' + restoreSrc +
      '\nreturn { upgradeChains, restoreChains };')(K2, win);
    fns2.upgradeChains();
    const upOk = RR.every((r, i) => r.chain.nodes.length === 17 && r.chain.segCount === 16 &&
      r.chain.segBase === i * 16 && Math.abs(r.chain.segRest - (2 * r.chain.ext) / 16) < 1e-12);
    const midOk = RR.every(r => {
      const n = r.chain.nodes[8];
      return Math.abs(n.bx - (r.chain.run === 'x' ? 0 : r.chain.fixedV)) < 1e-12 && Math.abs(n.by - r.chain.ry) < 1e-12;
    });
    fns2.restoreChains();
    const downOk = RR.every((r, i) => r.chain.nodes.length === 9 && r.chain.segCount === 8 &&
      r.chain.segBase === i * 8 && Math.abs(r.chain.segRest - (2 * r.chain.ext) / 8) < 1e-12);
    const restAfter = JSON.stringify(RR.map(r => r.chain.nodes.map(n => [n.bx, n.by, n.bz])));
    check('kill-switch: upgrade 9->17 nodes, segBase/segCount/segRest right', upOk && midOk);
    check('kill-switch: restore 17->9 returns the exact original layout', downOk && restBefore === restAfter);
  }

  // ---- 6. REBOUND ARITHMETIC ----
  {
    const maxReturn = K2.K.rebBase * K2.K.hammerMult;
    const bowedReturn = K2.K.rebBase * (1 - K2.K.bowRebLoss);
    console.log('rebound: base ' + K2.K.rebBase + ', hammer x' + K2.K.hammerMult + ' -> max return ' +
      maxReturn.toFixed(3) + '; fully-bowed return ' + bowedReturn.toFixed(3));
    check('rebound: max return (base x hammer) <= 1.0', maxReturn <= 1.0, maxReturn.toFixed(3));
    check('rebound: base keeps most of the incoming speed (> 0.7)', K2.K.rebBase > 0.7, String(K2.K.rebBase));
    check('rebound: fully-bowed rope still returns a real rebound (> 0.5)', bowedReturn > 0.5, bowedReturn.toFixed(3));
  }

  // ================= Rapier phases (17-node chains, shipped springs) =================
  const RAPIER = require('@dimforge/rapier3d-compat');
  await RAPIER.init();
  const RP = { enabled: true, built: false, ropes: [], _world: null,
               stats: { builds: 0, impulses: 0, pokes: 0, bodies: 0 } };
  eval(kSrc.replace('RP.K = RP.K ||', 'RP.K ='));   // eslint-disable-line no-eval
  const { applySprings, pokeRopes } = new Function('RP',   // eslint-disable-line no-new-func
    clSrc + '\n' + shoveSrc + '\n' + pokeSrc + '\n' + springsSrc +
    '\nreturn { applySprings, pokeRopes };')(RP);
  console.log('shipped RP.K:', JSON.stringify(RP.K));

  const world = new RAPIER.World({ x: 0, y: GRAVITY, z: 0 });
  RP._world = world;
  const floor = world.createRigidBody(RAPIER.RigidBodyDesc.fixed().setTranslation(0, -0.25, 0));
  world.createCollider(RAPIER.ColliderDesc.cuboid(9.35, 0.25, 8.35).setFriction(0.92).setRestitution(0), floor);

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
  check('chains build: 12 ropes x 17 nodes', RP.ropes.length === 12, RP.ropes.length + ' ropes');
  check('bodies: 204 (180 dynamic + 24 fixed anchors)', nBodies === 204, nBodies + ' bodies');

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
  function midSag() {
    let s = 0;
    for (const r of RP.ropes) {
      const t = r.bodies[8].translation(), rest = r.chain.nodes[8];
      s = Math.max(s, rest.by - t.y);
    }
    return s;
  }
  function maxOutward() {
    let m = 0;
    for (const r of RP.ropes) {
      const t = r.bodies[8].translation(), rest = r.chain.nodes[8];
      m = Math.max(m, Math.hypot(t.x - rest.bx, t.z - rest.bz));
    }
    return m;
  }
  function maxAdjY() {
    let m = 0;
    for (const r of RP.ropes) {
      for (let j = 1; j < r.bodies.length; j++) {
        const a = r.bodies[j - 1].translation(), b = r.bodies[j].translation();
        m = Math.max(m, Math.abs(b.y - a.y));
      }
    }
    return m;
  }
  function maxEscape() {   // furthest any node has moved from its rest position (the #159 2 m line)
    let m = 0;
    for (const r of RP.ropes) {
      for (let j = 1; j < r.bodies.length - 1; j++) {
        const t = r.bodies[j].translation(), rest = r.chain.nodes[j];
        m = Math.max(m, Math.hypot(t.x - rest.bx, t.y - rest.by, t.z - rest.bz));
      }
    }
    return m;
  }

  // ---- 2a. settle ----
  let peakSpeed = 0;
  for (let f = 0; f < 120; f++) { stepFrame(1 / 60); peakSpeed = Math.max(peakSpeed, maxNodeSpeed()); }
  check('17-node settle sag < 0.08 m', midSag() < 0.08, 'sag ' + midSag().toFixed(3) + ' m');
  check('17-node settle: no node exceeds MAX_BODY_VEL', peakSpeed < MAX_BODY_VEL, 'peak ' + peakSpeed.toFixed(2) + ' m/s');

  // ---- 2b. thrown body ----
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
  check('17-node: thrown body bows the ropes > 0.05 m', peakBow > 0.05, 'peak bow ' + peakBow.toFixed(3) + ' m');
  check('17-node: thrown body rebounds off the ropes (vx turns negative)', rebounded, 'final vx ' + body.linvel().x.toFixed(2) + ' m/s');
  check('17-node impact: no node exceeds MAX_BODY_VEL', peakSpeed2 < MAX_BODY_VEL, 'peak ' + peakSpeed2.toFixed(2) + ' m/s');
  for (let f = 0; f < 120; f++) stepFrame(1 / 60);
  check('17-node: ropes spring back after impact (< 0.03 m out)', maxOutward() < 0.03, 'residual ' + maxOutward().toFixed(3) + ' m');
  world.removeRigidBody(body);

  // ---- 2c. lean ----
  let peakLean = 0;
  for (let f = 0; f < 30; f++) { pokeRopes(0.0, -2.3, 1.2); stepFrame(1 / 60); peakLean = Math.max(peakLean, maxOutward()); }
  check('17-node: lean pokes bow the rope > 0.03 m', peakLean > 0.03, 'peak lean bow ' + peakLean.toFixed(3) + ' m');
  for (let f = 0; f < 120; f++) stepFrame(1 / 60);
  check('17-node: ropes spring back after the lean stops (< 0.03 m out)', maxOutward() < 0.03, 'residual ' + maxOutward().toFixed(3) + ' m');

  // ---- 2d. hostile frame dts ----
  for (const hdt of [0.05, 0.09]) {
    for (let f = 0; f < 120; f++) stepFrame(hdt);
    check('17-node hostile frame dt=' + hdt + ': ropes stay settled (maxAdjY < 0.08 m)', maxAdjY() < 0.08, 'maxAdjY ' + maxAdjY().toFixed(3) + ' m');
    check('17-node hostile frame dt=' + hdt + ': sag stays small', midSag() < 0.08, 'sag ' + midSag().toFixed(3) + ' m');
  }

  // ---- 3. 60 s SIMULATED MATCH: pokes + thrown bodies + mixed hostile dts ----
  // The old dt-instability failure mode must NOT return: maxAdjY is the tangle
  // meter (a tangled rope reads 0.3+), and no node may escape 2 m from rest
  // (the #159 snap-back line) on the physics alone.
  const matchBodies = [];
  const throwBody = (x, z, vx, vz) => {
    const b = world.createRigidBody(RAPIER.RigidBodyDesc.dynamic()
      .setTranslation(x, 1.11, z).setLinvel(vx, 0.5, vz).setCcdEnabled(true)
      .setLinearDamping(0.12).setAngularDamping(0.6));
    world.createCollider(RAPIER.ColliderDesc.cuboid(0.19, 0.20, 0.13).setDensity(1).setFriction(0.85).setRestitution(0.04), b);
    matchBodies.push(b);
    return b;
  };
  let worstAdjY = 0, worstEscape = 0, worstSpeed = 0;
  const dts = [1 / 60, 1 / 60, 0.05, 1 / 60, 0.09];   // mixed frame dts incl. hostile ones
  for (let f = 0; f < 3600; f++) {   // 60 sim s
    const dt = dts[f % dts.length];
    if (f % 30 === 0) {   // a lean/whip poke every ~0.5 s, alternating sides
      const side = (Math.floor(f / 30) % 4);
      if (side === 0) pokeRopes(0.0, 2.3, 1.6);
      else if (side === 1) pokeRopes(0.0, -2.3, 1.6);
      else if (side === 2) pokeRopes(3.3, 0.0, 1.6);
      else pokeRopes(-3.3, 0.0, 1.6);
    }
    if (f % 600 === 0) {   // a thrown body every 10 s, launched AT the near ropes
      const dir = (Math.floor(f / 600) % 2 === 0) ? 1 : -1;
      throwBody(2.9 * dir, 0, 3.8 * dir, 0);
      if (matchBodies.length > 2) { try { world.removeRigidBody(matchBodies.shift()); } catch (e) {} }
    }
    stepFrame(dt);
    if (f % 6 === 0) {
      worstAdjY = Math.max(worstAdjY, maxAdjY());
      worstEscape = Math.max(worstEscape, maxEscape());
      worstSpeed = Math.max(worstSpeed, maxNodeSpeed());
    }
  }
  for (let f = 0; f < 120; f++) stepFrame(1 / 60);   // settle after the match
  console.log('60 s match: worst maxAdjY ' + worstAdjY.toFixed(3) + ' m; worst escape ' +
    worstEscape.toFixed(3) + ' m; worst node speed ' + worstSpeed.toFixed(2) + ' m/s; end sag ' +
    midSag().toFixed(3) + ' m; end residual bow ' + maxOutward().toFixed(3) + ' m');
  check('60 s match: no tangle (worst maxAdjY < 0.08 m)', worstAdjY < 0.08, 'worst ' + worstAdjY.toFixed(3) + ' m');
  check('60 s match: no node escapes 2 m from rest', worstEscape < 2.0, 'worst ' + worstEscape.toFixed(3) + ' m');
  check('60 s match: no node exceeds 8 m/s (the #159 net line)', worstSpeed < 8, 'worst ' + worstSpeed.toFixed(2) + ' m/s');
  check('60 s match: ropes settle after the match (sag < 0.08 m)', midSag() < 0.08, 'sag ' + midSag().toFixed(3) + ' m');

  console.log(failures === 0 ? '\nROPE_2K_TRUTH: ALL PASS' : '\nROPE_2K_TRUTH: ' + failures + ' FAILURES');
  process.exit(failures === 0 ? 0 : 1);
}

main().catch((e) => { console.error('HARNESS ERROR', e); process.exit(2); });
