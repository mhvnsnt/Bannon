// twist-driver.mjs — Bannon twist-helper driver (2K26 rigs).
//
// PROBLEM
// -------
// Decoded 2K26 clips carry NO H_* tracks at all (verified on clip
// 3F4D42E950B75DE4, Coup De Grace 2: 73 tracks, 0 H_* tracks, 0 Hair_*
// tracks). The twist helpers H_Elbow_*_tw01/tw02 and H_Neck_tw therefore
// sit at rest (identity) while the full forearm/neck twist is applied at
// the single J_Wrist / J_Head joint. The forearm skin is weighted across
// J_Elbow + tw01 + tw02 + J_Wrist (Finn L: tw01 267.9 total weight over
// 1105 verts, tw02 536.7 over 1294 verts), so with the helpers frozen the
// twist collapses into one step at the wrist — the candy-wrapper effect.
//
// FRACTIONS — MEASURED, NOT CANON
// --------------------------------
// Each helper sits exactly on its bone axis in the GLB rest pose
// (perpendicular distance 0.0000 m, verified on Finn + Elias; all four
// rigs share the template rest pose). Its fraction is its rest position
// projected onto the parent->child bone segment:
//
//   H_Elbow_L_tw01: 0.3463 along J_Elbow_L -> J_Wrist_L (0.0973 m of 0.2810 m)
//   H_Elbow_L_tw02: 0.6822 along J_Elbow_L -> J_Wrist_L (0.1917 m of 0.2810 m)
//   H_Elbow_R_tw01: 0.3463, H_Elbow_R_tw02: 0.6822 (identical, mirrored)
//   H_Neck_tw:      0.4953 along J_Neck -> J_Head (0.0670 m of 0.1354 m)
//
// The driver gives each helper that fraction of the joint's DYNAMIC twist
// (twist change from rest, see below). The wrist/head keep their full clip
// rotation, so total twist at the end of the bone is unchanged; the twist
// is only spread along the bone: elbow 0% -> tw01 34.63% -> tw02 68.22% ->
// wrist 100%. Largest single twist step drops from 100% of the dynamic
// twist to 34.63% of it.
//
// DYNAMIC TWIST (rest-relative)
// -----------------------------
// The clip quaternions are ABSOLUTE local quaternions, and the rest pose
// itself carries twist: the wrist rest orientation is twisted exactly
// 90.00 deg about the forearm axis (both sides, measured from the GLB
// rest pose). Driving helpers with the absolute twist would rotate them
// 54-103 deg even in bind pose. The driver therefore uses
// deltaTwist = twist(clipQ) - twist(restQ), signed, wrapped to (-180, 180].
// Head rest twist is 0.01 deg (effectively zero), but the same subtraction
// is applied for correctness.
//
// COORDINATES
// -----------
// Everything here is in engine (three.js) space: Y-up, metres, models face
// +Z. Clip quaternions [w,x,y,z] are converted with D = diag(1,-1,-1)
// (180 deg about X): three_q = QD * q_clip * QD^-1, QD = (x=1,y=0,z=0,w=0).
// The twist axis is the bone axis in the parent joint's local space, i.e.
// the normalised rest local translation of the child joint.
//
// USAGE (per frame, after the clip pose is applied to the J_ joints):
//   import { createTwistDriver } from './twist-driver.mjs';
//   const driver = createTwistDriver(rest); // rest: {joint: {translation:[x,y,z], rotation:[x,y,z,w]}}
//   const helpers = driver.solveFrame({ J_Wrist_L: qClipWXYZ, J_Wrist_R: ..., J_Head: ... });
//   // helpers: { H_Elbow_L_tw01: [x,y,z,w], ... } — three.js local quats,
//   // assign directly to the helper bones (their rest rotation is identity).
//
// The J_Wrist / J_Head quaternions are NOT modified: they keep the clip
// rotation. Only the helpers are written.
//
// HEADLESS TEST: node test-twist-driver.mjs
// (loads the real decoded clip 3F4D42E950B75DE4 + rest_fixture_finn.json)

// Quaternion helpers. Quats are [x, y, z, w] everywhere in this module,
// except clip input which is [w, x, y, z] (decoder order).
export function quatMul(a, b) {
  const [ax, ay, az, aw] = a, [bx, by, bz, bw] = b;
  return [
    aw * bx + ax * bw + ay * bz - az * by,
    aw * by - ax * bz + ay * bw + az * bx,
    aw * bz + ax * by - ay * bx + az * bw,
    aw * bw - ax * bx - ay * by - az * bz,
  ];
}
const QD = [1, 0, 0, 0]; // 180 deg about X, [x,y,z,w]; QD^-1 == QD
export function clipToThreeQ(qwxyz) {
  // q_clip [w,x,y,z] -> three [x,y,z,w]
  const q = [qwxyz[1], qwxyz[2], qwxyz[3], qwxyz[0]];
  return quatMul(quatMul(QD, q), QD);
}
export function axisAngle(axis, angleRad) {
  const s = Math.sin(angleRad / 2);
  return [axis[0] * s, axis[1] * s, axis[2] * s, Math.cos(angleRad / 2)];
}
function norm3(v) {
  const l = Math.hypot(v[0], v[1], v[2]);
  return [v[0] / l, v[1] / l, v[2] / l];
}
// Signed twist angle (rad) of quaternion q about unit axis a:
// q = [x,y,z,w]; twist = 2*atan2(v . a, w).
export function twistAngle(q, axis) {
  return 2 * Math.atan2(q[0] * axis[0] + q[1] * axis[1] + q[2] * axis[2], q[3]);
}
function wrapPi(a) {
  while (a > Math.PI) a -= 2 * Math.PI;
  while (a <= -Math.PI) a += 2 * Math.PI;
  return a;
}

// Measured helper fractions (rest-geometry projection, see header).
export const TWIST_FRACTIONS = {
  H_Elbow_L_tw01: 0.3463, H_Elbow_L_tw02: 0.6822,
  H_Elbow_R_tw01: 0.3463, H_Elbow_R_tw02: 0.6822,
  H_Neck_tw: 0.4953,
};
// Which clip joint's twist drives each helper, and the bone axis endpoints.
const CHAINS = [
  { helpers: ['H_Elbow_L_tw01', 'H_Elbow_L_tw02'], source: 'J_Wrist_L', parent: 'J_Elbow_L', child: 'J_Wrist_L' },
  { helpers: ['H_Elbow_R_tw01', 'H_Elbow_R_tw02'], source: 'J_Wrist_R', parent: 'J_Elbow_R', child: 'J_Wrist_R' },
  { helpers: ['H_Neck_tw'], source: 'J_Head', parent: 'J_Neck', child: 'J_Head' },
];

// rest: { jointName: { translation: [x,y,z] (three, m), rotation: [x,y,z,w] (three) } }
export function createTwistDriver(rest) {
  const chains = CHAINS.map((c) => {
    const axis = norm3(rest[c.child].translation); // child local t == parent->child in parent space
    const restTwist = twistAngle(rest[c.child].rotation, axis);
    return { ...c, axis, restTwist };
  });
  return {
    fractions: { ...TWIST_FRACTIONS },
    // clipQuats: { J_Wrist_L: [w,x,y,z], J_Wrist_R: [w,x,y,z], J_Head: [w,x,y,z] }
    // returns: { helperName: [x,y,z,w] } (three.js local quats)
    solveFrame(clipQuats) {
      const out = {};
      for (const ch of chains) {
        const qThree = clipToThreeQ(clipQuats[ch.source]);
        const delta = wrapPi(twistAngle(qThree, ch.axis) - ch.restTwist);
        for (const h of ch.helpers) {
          out[h] = axisAngle(ch.axis, TWIST_FRACTIONS[h] * delta);
        }
      }
      return out;
    },
    // Diagnostic: dynamic twist (deg) per source joint for one frame.
    twistDeltaDeg(clipQuats) {
      const out = {};
      for (const ch of chains) {
        const qThree = clipToThreeQ(clipQuats[ch.source]);
        out[ch.source] = (wrapPi(twistAngle(qThree, ch.axis) - ch.restTwist) * 180) / Math.PI;
      }
      return out;
    },
  };
}
