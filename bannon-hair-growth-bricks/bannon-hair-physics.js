// Bannon Hair PHYSICS — strand motion + impact + wind + beard-card sway.
// Workspace only. Not merged, not appended, not live. Namespace BANNON_HAIR_PHYSICS.
//
// WHAT THIS IS
// The motion half of hair growth. The growth half (RDR2 decelerating curve,
// stage timings, tonic, barber, dye, Hair vs Hair) lives in
// bannon-hair-growth.js; this brick takes a character's CURRENT hairMm /
// beardMm and drives the joints that no clip drives. It does not set growth
// rates and it does not invent authored clip data.
//
// WHY PROCEDURAL (measured, not assumed)
// - ZERO hair joints are driven by any clip in hand: 0 hair tracks in all
//   135 decoded mod clips, and the 72 bone hashes in hand map to core-body
//   joints only. Elias's 132 hair-influenced verts and Enzo's 286 sit on
//   undriven joints, frozen in rest shape relative to J_Head.
// - The 2K26 engine itself drives secondary motion procedurally:
//   skeleton_ref_26.json carries jig_index / jig_params for 9 body jiggle
//   helpers (H_Gut_Jig_C/L/R 0-2, H_Lat_Jig_L/R 3-4, H_Pec_Jig_L/R 5-6,
//   H_Quad_Jig_L/R 7-8). Hair has NO jig entries there, so the parameters
//   below are BANNON-DEFINED, chosen here and labelled as such — they are
//   NOT 2K values, and no motion here is presented as authored data.
// - The lag-follow core (stiffness k = 18/s at the root, lag 0.6 per depth
//   step) is REUSED from bannon-models-perfected/hair-driver.mjs, which was
//   already headless-tested on a real Coup De Grace 2 clip head motion +
//   Elias/Enzo topology. This brick extends it with: length-scaled
//   stiffness/amplitude (long hair lags and swings more, buzz barely moves),
//   a wind tilt, and an impact impulse (a bump / landing kicks the tips and
//   the kick decays). Those three extensions are Bannon-defined.
// - GTA 6 is the rendering bar (strand hair, root-to-tip, wind, shoulder
//   collision) and NOT a growth source: Rockstar confirmed growth was
//   considered and cut, so there is no GTA 6 growth table anywhere here.
//
// RIGS IN HAND (measured 2026-11-22, see bannon-hair-physics-wiring.md)
// - Finn Balor 2019: 177 joints, 0 hair joints. M_Hair 9,001 verts, 100%
//   J_Head — rigid. No strand motion possible; growth shows only as a
//   mesh/texture swap.
// - Big Cass: 175 joints, 0 hair joints. M_Hair 9,277 verts, 100% J_Head.
// - Elias: 310 joints, 134 hair joints, 19 strands under J_Hair_b, longest
//   strand Hair_b14 = 9 nodes, max chain depth 10 edges from J_Hair.
// - Enzo Amore: 462 joints, 287 hair joints, 158 strands under J_Hair_b,
//   longest strand Hair_b157 = 5 nodes, 49 one-node tufts, 93 two-node
//   tufts. Max chain depth 6 edges from J_Hair.
// - Beard: NO beard joint exists in any model. M_Combinations is 100%
//   J_Head on all 4 fighters, so a beard cannot be joint-driven either —
//   beard motion here is a procedural CARD TILT (beardCardSway), not a
//   joint rotation. Beard length shows as a head_color.dds variant swap +
//   M_Combinations scale/opacity (see beardCardTransform in the growth
//   brick).
// - Phone tier: >150 simulated hair joints is refused on 'phone' (Enzo's
//   287) — cards only, per the bannon-cloth-hair.js phone rule. Elias's
//   134 passes.
//
// SKELETON_REF_26 + AnimIT BONE-HASH MAP
// - skeleton_ref_26.json has 166 joints and ZERO hair entries. The AnimIT
//   clip format addresses bones by FNV-1a 64 hash of the joint name (see
//   test-hair-driver.mjs: hashToName is built that way), so a hair joint
//   can only ever appear in a clip once its name is in skeleton_ref_26.
// - This brick does NOT edit the shared skeleton_ref_26.json (other lanes
//   FK-check against it). hairJointMapping() returns the EXACT additions
//   needed per rig — name, parent, depth, FNV-1a 64 hash, rest translation
//   + rest rotation quat from hair-chains.json — and the mapping JSON file
//   bannon-hair-physics-mapping.json carries the full table. The 6-float
//   `transform` field skeleton_ref_26 uses must be produced by the same
//   K26Decode tooling that wrote skeleton_ref_26.json from the rest pose
//   given here; it is NOT hand-converted in this brick.
// - hairJointMapping() also reports inSkeletonRef26: false for every hair
//   joint today (verified: J_Hair 38C5822D7B72024E, J_Hair_b
//   B17088A2E138C133, Hair_b14 F2CC99D8ADC14CE5 resolve to nothing).
//
// REFUSE CONTRACT: anything unknown / impossible returns
// {ok:false, status:'MISSING'|'BLOCKED'|'INVALID', reason:...} — values
// are never invented.

'use strict';

function fail(reason, extra) {
  var r = { ok: false, status: 'INVALID', reason: reason };
  if (extra) { Object.keys(extra).forEach(function (k) { r[k] = extra[k]; }); }
  return r;
}
function clone(o) { return JSON.parse(JSON.stringify(o)); }
function clamp(x, lo, hi) { return x < lo ? lo : (x > hi ? hi : x); }

// ---------------------------------------------------------------------------
// 0. QUATERNIONS ([x,y,z,w]) + FNV-1a 64 — same maths as hair-driver.mjs
// ---------------------------------------------------------------------------
function quatMul(a, b) {
  var ax = a[0], ay = a[1], az = a[2], aw = a[3];
  var bx = b[0], by = b[1], bz = b[2], bw = b[3];
  return [
    aw * bx + ax * bw + ay * bz - az * by,
    aw * by - ax * bz + ay * bw + az * bx,
    aw * bz + ax * by - ay * bx + az * bw,
    aw * bw - ax * bx - ay * by - az * bz
  ];
}
function quatInv(q) { return [-q[0], -q[1], -q[2], q[3]]; }
function quatNorm(q) {
  var l = Math.hypot(q[0], q[1], q[2], q[3]) || 1;
  return [q[0] / l, q[1] / l, q[2] / l, q[3] / l];
}
function quatAngleDeg(q) {
  return (2 * Math.acos(Math.min(1, Math.abs(q[3]))) * 180) / Math.PI;
}
function quatSlerp(a, b, t) {
  var dot = a[0] * b[0] + a[1] * b[1] + a[2] * b[2] + a[3] * b[3];
  var bx = b[0], by = b[1], bz = b[2], bw = b[3];
  if (dot < 0) { dot = -dot; bx = -bx; by = -by; bz = -bz; bw = -bw; }
  if (dot > 0.9995) {
    return quatNorm([a[0] + t * (bx - a[0]), a[1] + t * (by - a[1]),
      a[2] + t * (bz - a[2]), a[3] + t * (bw - a[3])]);
  }
  var th = Math.acos(Math.min(1, dot));
  var s = Math.sin(th);
  var w0 = Math.sin((1 - t) * th) / s, w1 = Math.sin(t * th) / s;
  return [a[0] * w0 + bx * w1, a[1] * w0 + by * w1,
    a[2] * w0 + bz * w1, a[3] * w0 + bw * w1];
}
// Axis-angle -> quat. axis need not be unit length (normalised here).
function quatAxisAngle(axis, angleDeg) {
  var l = Math.hypot(axis[0], axis[1], axis[2]) || 1;
  var half = (angleDeg * Math.PI / 180) / 2;
  var s = Math.sin(half);
  return [axis[0] / l * s, axis[1] / l * s, axis[2] / l * s, Math.cos(half)];
}
// FNV-1a 64, the AnimIT bone-hash function (same as test-hair-driver.mjs).
function fnv1a64(str) {
  var h = 0xcbf29ce484222325n;
  var bytes = Buffer.from(str, 'utf8');
  for (var i = 0; i < bytes.length; i++) {
    h ^= BigInt(bytes[i]);
    h = (h * 0x100000001b3n) & 0xffffffffffffffffn;
  }
  return h.toString(16).toUpperCase().padStart(16, '0');
}

// ---------------------------------------------------------------------------
// 1. PARAMETERS — Bannon-defined (see header). Not 2K values.
// ---------------------------------------------------------------------------
var HAIR_PHYSICS_PARAMS = {
  stiffnessRoot: 18,          // 1/s at the chain root (reused from hair-driver.mjs)
  lagPerDepth: 0.6,           // alpha shrinks with chain depth (reused)
  lengthStiffnessScale: 0.6,  // longer hair = slower: k_eff = k / (0.7 + 0.6 * lengthScale)
  lengthScaleRefMm: 150,      // lengthScale = clamp(hairMm / 150, 0.05, 2)
  windDegPerMs: 1.0,          // wind tilt, degrees per m/s at the deepest tip
  impactDecayPerSec: 3.0,     // impact kick decays exp(-3t)
  impactDepthGain: 0.25,      // impact angle grows with depth: x (0.5 + depth * 0.25), capped at 2x
  impactGainCap: 2.0,         // tips whip, but never more than twice the root kick
  phoneJointBudget: 150,      // >150 simulated hair joints refused on 'phone' (cards only)
  source: 'Bannon-defined procedural parameters (lag core reused from hair-driver.mjs, which is itself Bannon-defined, not 2K)'
};
function lengthScaleFor(hairMm) {
  return clamp((hairMm || 0) / HAIR_PHYSICS_PARAMS.lengthScaleRefMm, 0.05, 2);
}

// ---------------------------------------------------------------------------
// 2. TOPOLOGY — build driver chains from hair-chains.json (FK over rest pose)
// ---------------------------------------------------------------------------
// topology: the parsed hair-chains.json object; rigKey 'elias' | 'enzo_amore'.
// Returns parent-first chains [{name, parent, depth, restLocal, restWorld}]
// plus headRestWorld. Rest rotations in hair-chains.json are [x,y,z,w].
var HEAD_CHAIN = ['J_Root', 'J_Hips', 'J_Spine1', 'J_Spine2', 'J_Chest', 'J_Neck', 'J_Head'];
function buildChainsFromTopology(topology, rigKey) {
  if (!topology || !topology[rigKey]) {
    return fail('buildChainsFromTopology needs hair-chains.json topology and a known rigKey', { rigKey: rigKey, known: topology ? Object.keys(topology) : [] });
  }
  var t = topology[rigKey];
  var restLocal = {}, parentOf = {};
  HEAD_CHAIN.forEach(function (n) {
    if (t.head_chain_rest[n]) { restLocal[n] = t.head_chain_rest[n].rotation; }
  });
  Object.keys(t.hair).forEach(function (n) {
    restLocal[n] = t.hair[n].rotation;
    parentOf[n] = t.hair[n].parent;
  });
  HEAD_CHAIN.forEach(function (n, i) { if (i > 0) { parentOf[n] = HEAD_CHAIN[i - 1]; } });
  var restWorld = {};
  function world(n) {
    if (restWorld[n]) { return restWorld[n]; }
    var p = parentOf[n];
    var local = quatNorm(restLocal[n]);
    restWorld[n] = (p && restLocal[p]) ? quatMul(world(p), local) : local;
    return restWorld[n];
  }
  Object.keys(restLocal).forEach(function (n) { world(n); });
  var order = [], seen = {};
  function emit(n, depth) {
    if (seen[n] || !restLocal[n]) { return; }
    seen[n] = true;
    order.push({ name: n, parent: parentOf[n], depth: depth, restLocal: restLocal[n], restWorld: restWorld[n] });
    Object.keys(t.hair).forEach(function (m) { if (t.hair[m].parent === n) { emit(m, depth + 1); } });
  }
  emit('J_Hair', 1);
  emit('J_Hair_b', 2);
  Object.keys(t.hair).forEach(function (m) { if (!seen[m]) { emit(m, 3); } });
  return { ok: true, rig: rigKey, chains: order, headRestWorld: restWorld.J_Head, jointCount: order.length };
}

function strandStats(topology, rigKey) {
  if (!topology || !topology[rigKey]) {
    return fail('strandStats needs hair-chains.json topology and a known rigKey', { rigKey: rigKey });
  }
  var h = topology[rigKey].hair;
  var names = Object.keys(h);
  var kids = {};
  names.forEach(function (n) {
    var p = h[n].parent;
    if (!kids[p]) { kids[p] = []; }
    kids[p].push(n);
  });
  function longest(n) {
    var ch = kids[n] || [];
    if (!ch.length) { return [n]; }
    var best = ch.map(longest).sort(function (a, b) { return b.length - a.length; })[0];
    return [n].concat(best);
  }
  var longestChain = longest('J_Hair');
  var strands = names.filter(function (n) { return h[n].parent === 'J_Hair_b'; });
  var strandLens = strands.map(function (s) { return longest(s).length; });
  return { ok: true, rig: rigKey, jointCount: names.length,
    strandCount: strands.length,
    longestStrand: { root: longestChain[2] || null, nodesInStrand: longestChain.length - 2,
      chainFromJHair: longestChain },
    maxDepthEdgesFromJHair: longestChain.length - 1,
    oneNodeStrands: strandLens.filter(function (l) { return l === 1; }).length,
    twoNodeStrands: strandLens.filter(function (l) { return l === 2; }).length,
    minStrandNodes: Math.min.apply(null, strandLens),
    maxStrandNodes: Math.max.apply(null, strandLens) };
}

// ---------------------------------------------------------------------------
// 3. STRAND DRIVER — lag-follow + wind + impact, length-scaled
// ---------------------------------------------------------------------------
function phoneTierCheck(jointCount, tier) {
  if (tier !== 'phone') { return { ok: true, tier: tier || 'desktop', jointCount: jointCount, simulated: true }; }
  if (jointCount > HAIR_PHYSICS_PARAMS.phoneJointBudget) {
    return fail('phone tier refuses ' + jointCount + ' simulated hair joints (budget ' +
      HAIR_PHYSICS_PARAMS.phoneJointBudget + ') — use hair CARDS on phone, per the bannon-cloth-hair.js phone rule',
      { status: 'BLOCKED', jointCount: jointCount, budget: HAIR_PHYSICS_PARAMS.phoneJointBudget, tier: 'phone' });
  }
  return { ok: true, tier: 'phone', jointCount: jointCount, simulated: true };
}

function createStrandDriver(chains, headRestWorld, opts) {
  opts = opts || {};
  if (!chains || !chains.length) { return fail('createStrandDriver needs chains from buildChainsFromTopology'); }
  var hairMm = opts.hairMm === undefined ? 150 : opts.hairMm;
  if (typeof hairMm !== 'number' || hairMm < 0 || hairMm > 300) {
    return fail('hairMm must be 0-300', { hairMm: hairMm });
  }
  var tierCheck = phoneTierCheck(chains.length, opts.tier || 'desktop');
  if (!tierCheck.ok) { return tierCheck; }
  var ls = lengthScaleFor(hairMm);
  var kEff = HAIR_PHYSICS_PARAMS.stiffnessRoot / (0.7 + HAIR_PHYSICS_PARAMS.lengthStiffnessScale * ls);
  var headRestInv = quatInv(quatNorm(headRestWorld));
  var maxDepth = Math.max.apply(null, chains.map(function (c) { return c.depth; }));
  var joints = chains.map(function (c) {
    return {
      name: c.name, parent: c.parent, depth: c.depth,
      restWorld: quatNorm(c.restWorld),
      offsetFromHead: quatMul(headRestInv, quatNorm(c.restWorld)),
      current: quatNorm(c.restWorld),
      // Impact kick: a rotation-vector (axis * angleDeg) applied to the
      // target, decaying exp(-3t). Tips get a bigger kick than roots.
      kick: [0, 0, 0]
    };
  });
  var byName = {};
  joints.forEach(function (j) { byName[j.name] = j; });
  return { ok: true, jointCount: joints.length, hairMm: hairMm, lengthScale: +ls.toFixed(3),
    stiffnessEffective: +kEff.toFixed(2), tier: opts.tier || 'desktop',
    maxDepth: maxDepth,
    driver: {
      joints: joints.map(function (j) { return { name: j.name, parent: j.parent, depth: j.depth }; }),
      // headWorld: [x,y,z,w] group-space world quat of J_Head this frame.
      // dt: seconds since last frame. env: { wind:[x,y,z] m/s, impact }.
      // impact: { axis:[x,y,z], angleDeg } — one kick, e.g. a bump/landing.
      // Returns { locals, maxLagDeg, tipLagDeg }.
      solveFrame: function (headWorld, dt, env) {
        dt = dt || 1 / 60;
        env = env || {};
        var hw = quatNorm(headWorld);
        var wind = env.wind || [0, 0, 0];
        var windSpeed = Math.hypot(wind[0], wind[1], wind[2]);
        var out = {};
        var maxLag = 0, tipLag = 0;
        joints.forEach(function (j) {
          if (env.impact) {
            var gain = Math.min(HAIR_PHYSICS_PARAMS.impactGainCap,
              0.5 + j.depth * HAIR_PHYSICS_PARAMS.impactDepthGain);
            j.kick = [
              j.kick[0] + env.impact.axis[0] * env.impact.angleDeg * gain * ls,
              j.kick[1] + env.impact.axis[1] * env.impact.angleDeg * gain * ls,
              j.kick[2] + env.impact.axis[2] * env.impact.angleDeg * gain * ls
            ];
          }
          var decay = Math.exp(-HAIR_PHYSICS_PARAMS.impactDecayPerSec * dt);
          j.kick = [j.kick[0] * decay, j.kick[1] * decay, j.kick[2] * decay];
          var kickAngle = Math.hypot(j.kick[0], j.kick[1], j.kick[2]);
          var target = quatMul(hw, j.offsetFromHead);
          if (kickAngle > 0.0001) {
            target = quatMul(target, quatAxisAngle(j.kick, kickAngle));
          }
          // Wind tilt: deeper joints tilt further, scaled by length.
          if (windSpeed > 0.01) {
            var tilt = HAIR_PHYSICS_PARAMS.windDegPerMs * windSpeed * (j.depth / maxDepth) * ls;
            target = quatMul(target, quatAxisAngle([wind[2] || 0, 0, -(wind[0] || 0)], tilt));
          }
          var alpha = 1 - Math.exp(-dt * kEff / (1 + j.depth * HAIR_PHYSICS_PARAMS.lagPerDepth));
          j.current = quatSlerp(j.current, target, alpha);
          var parentWorld = (j.parent && byName[j.parent]) ? byName[j.parent].current : hw;
          out[j.name] = quatMul(quatInv(parentWorld), j.current);
          var lag = quatAngleDeg(quatMul(quatInv(target), j.current));
          if (lag > maxLag) { maxLag = lag; }
          if (j.depth === maxDepth && lag > tipLag) { tipLag = lag; }
        });
        return { locals: out, maxLagDeg: +maxLag.toFixed(3), tipLagDeg: +tipLag.toFixed(3) };
      },
      // Diagnostic: largest current deviation from the rigid-follow target.
      maxLagDeg: function (headWorld) {
        var hw = quatNorm(headWorld);
        var m = 0;
        joints.forEach(function (j) {
          var target = quatMul(hw, j.offsetFromHead);
          var dev = quatAngleDeg(quatMul(quatInv(target), j.current));
          if (dev > m) { m = dev; }
        });
        return +m.toFixed(3);
      }
    } };
}

// ---------------------------------------------------------------------------
// 4. BEARD-CARD SWAY — no beard joint exists, so this is a tilt, not a rig
// ---------------------------------------------------------------------------
// M_Combinations is 100% J_Head on all 4 fighters: the beard cards hang off
// the head rigidly. The only honest motion is a small procedural tilt of
// the card group, scaled by beard length (stubble does not sway; a
// very-long beard does, a little). Bannon-defined; not a 2K value.
function beardCardSway(beardMm, headAngularSpeedDegPerSec) {
  if (typeof beardMm !== 'number' || beardMm < 0 || beardMm > 150) {
    return fail('beardMm must be 0-150', { beardMm: beardMm });
  }
  if (typeof headAngularSpeedDegPerSec !== 'number' || headAngularSpeedDegPerSec < 0) {
    return fail('headAngularSpeedDegPerSec must be a non-negative number', { headAngularSpeedDegPerSec: headAngularSpeedDegPerSec });
  }
  var tiltDeg = Math.min(6, headAngularSpeedDegPerSec * 0.02 * (beardMm / 150));
  return { ok: true, beardMm: beardMm, tiltDeg: +tiltDeg.toFixed(2),
    visible: beardMm >= 1,
    note: beardMm < 1 ? 'Clean-shaven: no beard cards to sway.'
      : 'Procedural M_Combinations card tilt (no beard joint exists). Longer beard = more tilt, capped at 6 degrees.' };
}

// ---------------------------------------------------------------------------
// 5. SKELETON_REF_26 + AnimIT MAPPING — the exact additions needed
// ---------------------------------------------------------------------------
function hairJointMapping(topology, rigKey, skeletonRefNames) {
  if (!topology || !topology[rigKey]) {
    return fail('hairJointMapping needs hair-chains.json topology and a known rigKey', { rigKey: rigKey });
  }
  var known = {};
  (skeletonRefNames || []).forEach(function (n) { known[n] = true; });
  var h = topology[rigKey].hair;
  var kids = {};
  Object.keys(h).forEach(function (n) {
    var p = h[n].parent;
    if (!kids[p]) { kids[p] = []; }
    kids[p].push(n);
  });
  var depthOf = {};
  function depth(n) {
    if (depthOf[n] !== undefined) { return depthOf[n]; }
    var p = h[n] ? h[n].parent : null;
    depthOf[n] = (!p || !h[p]) ? (n === 'J_Hair' ? 1 : 0) : depth(p) + 1;
    return depthOf[n];
  }
  var entries = Object.keys(h).map(function (n) {
    return {
      name: n,
      parent: h[n].parent,
      depth: depth(n),
      fnv1a64: fnv1a64(n),
      inSkeletonRef26: !!known[n],
      // Exact skeleton_ref_26.json addition for this joint. jig_index -1:
      // hair is NOT a 2K jiggle helper (the 9 jig entries 0-8 are body
      // only), so it must not claim a jig slot. The 6-float `transform`
      // field must be produced by the K26Decode tooling from the rest
      // translation + rest rotation given here — not hand-converted.
      skeletonRefAddition: {
        parent: h[n].parent,
        restTranslation: h[n].translation,
        restRotationQuatXYZW: h[n].rotation,
        jig_index: -1,
        jig_params: null
      }
    };
  });
  return { ok: true, rig: rigKey, jointCount: entries.length,
    inSkeletonRef26Count: entries.filter(function (e) { return e.inSkeletonRef26; }).length,
    note: 'Every hair joint is missing from skeleton_ref_26.json today (0 in ref). ' +
      'Add the skeletonRefAddition entries to skeleton_ref_26.json and the ' +
      'FNV-1a 64 hashes become resolvable AnimIT bone hashes, so a future ' +
      'clip CAN carry a Hair_* track. Until then, clips cannot drive hair ' +
      'and this procedural driver is the only motion.',
    entries: entries };
}

var API = {
  HAIR_PHYSICS_PARAMS: HAIR_PHYSICS_PARAMS,
  HEAD_CHAIN: HEAD_CHAIN,
  quatMul: quatMul, quatInv: quatInv, quatNorm: quatNorm,
  quatAngleDeg: quatAngleDeg, quatSlerp: quatSlerp, quatAxisAngle: quatAxisAngle,
  fnv1a64: fnv1a64,
  lengthScaleFor: lengthScaleFor,
  buildChainsFromTopology: buildChainsFromTopology,
  strandStats: strandStats,
  phoneTierCheck: phoneTierCheck,
  createStrandDriver: createStrandDriver,
  beardCardSway: beardCardSway,
  hairJointMapping: hairJointMapping
};

(function (root, api) {
  if (typeof module !== 'undefined' && module.exports) { module.exports = api; }
  if (root) { root.BANNON_HAIR_PHYSICS = api; }
})(typeof window !== 'undefined' ? window : globalThis, API);
