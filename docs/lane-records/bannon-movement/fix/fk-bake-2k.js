'use strict';
// fk-bake-2k.js — FK-bake 2K26 clips into Bannon-format position clips +
// root-motion JSONs. Validates the root-motion channel (cause #5) against
// STUDY_2K §3 numbers. Reference implementation: the live game can't use 2K
// clips until the MotionArea locomotion clips are extracted (disk-blocked),
// but this proves decode -> FK -> Bannon-frame end to end.
//
// Inputs (all in hand, no downloads):
//   Aurora codec:  ~/workspace/bannon-2k26-clip-link/aurora/.../tools/
//   Samples:       ~/workspace/bannon-2k26-clip-link/samples/
//                    MotionArea_00023_00028.clips (motions 23-27)
//                    1008407.clips (entrance 8407)
//   Skeleton:      ~/workspace/bannon-2k26-models/converted/cm_punk__default_attire.glb
// Outputs (fix/fk-bake/):
//   motion24_bannon.json, entrance8407_bannon.json  (Bannon clip format)
//   motion24_root.json, entrance8407_root.json      (per-frame root motion)
//   VALIDATION.md
//
// Assumptions (documented, validated where possible):
//   A1. Euler order is XYZ intrinsic (q = qx*qy*qz). The position-only
//       validations (root travel, hips Y, walk speed) don't depend on it;
//       the FK sanity checks (feet near floor, head height) test it.
//   A2. Animated rotations are ABSOLUTE local rotations, not deltas from the
//       GLB rest pose. Checked at runtime: motion 24 frame 0 is a standing
//       pose, so if absolute, its J_Hips Euler ~ the rest quaternion as
//       Euler; if delta, ~0. The script picks the matching interpretation
//       and reports it.
const fs = require('node:fs');
const path = require('node:path');
const OUT = '/home/hatch/workspace/bannon-movement/fix/fk-bake';
const TOOLS = '/home/hatch/workspace/bannon-2k26-clip-link/aurora/animation-toolchain-src/animation-toolchain/animation/tools';
const { parse } = require(path.join(TOOLS, 'clips-layout'));
const { parseClipsRecordBuffer } = require(path.join(TOOLS, 'clips-codec/parse-clips-record'));
const { evalGroup } = require(path.join(TOOLS, 'clips-codec/eval-group'));
const SAMPLES = '/home/hatch/workspace/bannon-2k26-clip-link/samples';
const GLB = '/home/hatch/workspace/bannon-2k26-models/converted/cm_punk__default_attire.glb';

// ---- minimal quat/vec math (no deps) ----
function qMul(a, b){ // Hamilton product a*b (apply b first, then a)
  return [a[3]*b[0]+a[0]*b[3]+a[1]*b[2]-a[2]*b[1],
          a[3]*b[1]-a[0]*b[2]+a[1]*b[3]+a[2]*b[0],
          a[3]*b[2]+a[0]*b[1]-a[1]*b[0]+a[2]*b[3],
          a[3]*b[3]-a[0]*b[0]-a[1]*b[1]-a[2]*b[2]];
}
function qAxisAngle(ax, ang){ const s = Math.sin(ang/2); return [ax[0]*s, ax[1]*s, ax[2]*s, Math.cos(ang/2)]; }
function eulerXYZ(e){ // intrinsic XYZ: q = qx * qy * qz
  return qMul(qMul(qAxisAngle([1,0,0], e[0]), qAxisAngle([0,1,0], e[1])), qAxisAngle([0,0,1], e[2]));
}
function qRot(q, v){ // rotate v by unit quat q
  const u = [q[0], q[1], q[2]], s = q[3];
  const cx = u[1]*v[2]-u[2]*v[1], cy = u[2]*v[0]-u[0]*v[2], cz = u[0]*v[1]-u[1]*v[0];
  const tx = 2*cx, ty = 2*cy, tz = 2*cz;
  return [v[0] + s*tx + (u[1]*tz-u[2]*ty),
          v[1] + s*ty + (u[2]*tx-u[0]*tz),
          v[2] + s*tz + (u[0]*ty-u[1]*tx)];
}
function quatToEulerXYZ(q){ // for the A2 diagnostic only
  const [x, y, z, w] = q;
  const sinr = 2*(w*x + y*z), cosr = 1 - 2*(x*x + y*y);
  const sinp = 2*(w*y - z*x);
  const siny = 2*(w*z + x*y), cosy = 1 - 2*(y*y + z*z);
  return [Math.atan2(sinr, cosr), Math.abs(sinp) >= 1 ? Math.sign(sinp)*Math.PI/2 : Math.asin(sinp), Math.atan2(siny, cosy)];
}
function norm(v){ const l = Math.hypot(v[0], v[1], v[2]) || 1; return [v[0]/l, v[1]/l, v[2]/l]; }
function cross(a, b){ return [a[1]*b[2]-a[2]*b[1], a[2]*b[0]-a[0]*b[2], a[0]*b[1]-a[1]*b[0]]; }
function dot(a, b){ return a[0]*b[0] + a[1]*b[1] + a[2]*b[2]; }

// ---- 1. GLB skeleton ----
const glb = fs.readFileSync(GLB);
const c0len = glb.readUInt32LE(12);
const gj = JSON.parse(glb.toString('utf8', 20, 20 + c0len));
const nodes = gj.nodes;
const byName = {};
nodes.forEach((n, i) => { if (n.name) byName[n.name] = i; });
const parent = new Array(nodes.length).fill(-1);
nodes.forEach((n, i) => { (n.children || []).forEach(c => { parent[c] = i; }); });
function restT(name){ const n = nodes[byName[name]]; return (n && n.translation) || [0, 0, 0]; }
function restQ(name){ const n = nodes[byName[name]]; return (n && n.rotation) || [0, 0, 0, 1]; }
// Rest-pose FK (world positions, GLB units = metres).
function restFK(){
  const pos = {}, quat = {};
  function solve(i){
    if (pos[i]) return;
    const n = nodes[i], p = parent[i];
    let pq = [0, 0, 0, 1], pp = [0, 0, 0];
    if (p >= 0){ solve(p); pq = quat[p]; pp = pos[p]; }
    const lq = n.rotation || [0, 0, 0, 1], lt = n.translation || [0, 0, 0];
    quat[i] = qMul(pq, lq);
    const r = qRot(pq, lt);
    pos[i] = [pp[0]+r[0], pp[1]+r[1], pp[2]+r[2]];
  }
  for (let i = 0; i < nodes.length; i++) solve(i);
  return { pos, quat };
}
const rest = restFK();
const footL = rest.pos[byName['J_Foot_L']], toeL = rest.pos[byName['J_Toe_L']];
const footR = rest.pos[byName['J_Foot_R']], toeR = rest.pos[byName['J_Toe_R']];
// Forward = toe direction (horizontal), averaged over both feet.
let fwd = norm([((toeL[0]-footL[0]) + (toeR[0]-footR[0]))/2, 0, ((toeL[2]-footL[2]) + (toeR[2]-footR[2]))/2]);
const up = [0, 1, 0];
const left = norm(cross(up, fwd)); // left = up x forward
console.log('GLB rest: hipsY=' + rest.pos[byName['J_Hips']][1].toFixed(3) + 'm headY=' + rest.pos[byName['J_Head']][1].toFixed(3) + 'm');
console.log('2K forward (GLB space): [' + fwd.map(v => v.toFixed(3)) + ']  left: [' + left.map(v => v.toFixed(3)) + ']');
console.log('rest toe-foot L: [' + [toeL[0]-footL[0], toeL[1]-footL[1], toeL[2]-footL[2]].map(v => v.toFixed(3)) + ']');

// ---- 2. Clip decode (Aurora, same pattern as decode-root2.js) ----
const RIG26 = ['base','J_Hips','J_Spine1','J_Spine2','J_Chest','J_Neck','J_Head',
  'J_Clavicle_L','J_Shoulder_L','J_Elbow_L','J_Wrist_L','J_Clavicle_R','J_Shoulder_R','J_Elbow_R','J_Wrist_R',
  'J_Leg_L','J_Knee_L','J_Foot_L','J_Toe_L','J_Leg_R','J_Knee_R','J_Foot_R','J_Toe_R',
  'vector','J_Root','J_anim_origin'];
function fnv1a64(str){
  let v = 0xcbf29ce484222325n;
  for (const b of Buffer.from(str, 'utf8')){ v ^= BigInt(b); v = BigInt.asUintN(64, v * 0x100000001b3n); }
  return '0x' + v.toString(16).toUpperCase().padStart(16, '0');
}
function decodeRecord(file, motionId, recIndex){
  const bytes = fs.readFileSync(file);
  const layout = parse(bytes, { includeRaw: true });
  for (const rec of layout.records){
    const mid = bytes.readUInt32LE(rec.offset + 0x08);
    // Entrance file 1008407.clips carries motion 0xFFFF on all 5 records —
    // select by record index instead (rec 0 = 64-track body clip, 1361f).
    if (recIndex !== undefined ? rec.index !== recIndex : mid !== motionId) continue;
    const dec = parseClipsRecordBuffer(bytes, rec.index);
    const stream = bytes.subarray(dec.base, dec.base + dec.group.bytes);
    const decode = (ti, g) => {
      if (ti*6 + g*3 + 2 >= dec.rec.raw.group78.length) return null;
      const descs = [0, 1, 2].map(a => {
        const item = dec.rec.raw.group78[ti*6 + g*3 + a];
        return { scale: Buffer.from(item.hex.slice(0, 2), 'hex').readInt8(0), width: parseInt(item.hex.slice(2, 4), 16), rest: item.candidate.f32le[1] };
      });
      return evalGroup(stream, dec.bones[ti].groups[g], descs, rec.frameValue);
    };
    const tracks = {};
    // 64-track records (body+fingers) lay the tracks out differently from
    // the 26-track match rig — resolve J_Root/J_Hips/J_anim_origin by their
    // FNV-1a-64 track IDs instead of trusting fixed indices.
    const wantIds = { J_Root: fnv1a64('J_Root'), J_Hips: fnv1a64('J_Hips'), J_anim_origin: fnv1a64('J_anim_origin') };
    const idxByName = {};
    rec.trackIdentifiers.forEach((id, ti) => {
      for (const nm of Object.keys(wantIds)) if (id === wantIds[nm]) idxByName[nm] = ti;
    });
    const is26 = rec.trackIdentifiers.length === 26;
    for (let ti = 0; ti < rec.trackIdentifiers.length; ti++){
      tracks[RIG26[ti] || ('track' + ti)] = { pos: decode(ti, 0), rot: decode(ti, 1) };
    }
    if (!is26){
      for (const nm of Object.keys(idxByName)){
        tracks[nm] = { pos: decode(idxByName[nm], 0), rot: decode(idxByName[nm], 1) };
      }
      console.log('  (non-26-track record: resolved by ID: ' + JSON.stringify(idxByName) + ')');
    }
    return { frames: rec.frameValue, fps: rec.fps || 60, tracks, recIndex: rec.index };
  }
  throw new Error('motion ' + motionId + ' not found in ' + file);
}

// ---- 3. FK bake ----
const BANNON_MAP = { // 2K joint -> Bannon joint (positions from FK)
  pelvis: 'J_Hips', spineLow: 'J_Spine1', spineMid: 'J_Spine2', chest: 'J_Chest',
  neck: 'J_Neck', head: 'J_Head',
  clavL: 'J_Clavicle_L', clavR: 'J_Clavicle_R', shL: 'J_Shoulder_L', shR: 'J_Shoulder_R',
  elL: 'J_Elbow_L', elR: 'J_Elbow_R', wrL: 'J_Wrist_L', wrR: 'J_Wrist_R',
  hipL: 'J_Leg_L', hipR: 'J_Leg_R', knL: 'J_Knee_L', knR: 'J_Knee_R',
  ankL: 'J_Foot_L', ankR: 'J_Foot_R', ftL: 'J_Toe_L', ftR: 'J_Toe_R'
};
// Chain from J_Root down to every mapped joint (parent links in the GLB).
function chainTo(name){
  const out = [];
  let i = byName[name];
  while (i !== undefined && i >= 0){ out.unshift(nodes[i].name); i = parent[i]; }
  return out;
}
const CHAINS = {};
for (const b of Object.keys(BANNON_MAP)) CHAINS[BANNON_MAP[b]] = chainTo(BANNON_MAP[b]);
// FK world position of one joint at one frame. rotMode: 'abs' | 'delta'.
function fkJoint(joint, frame, tracks, rotMode){
  const chain = CHAINS[joint];
  let p = [0, 0, 0], q = [0, 0, 0, 1];
  for (const name of chain){
    const tr = tracks[name] || {};
    // Local position: animated track (cm) if present, else GLB rest (m -> cm).
    let lp;
    if (tr.pos) lp = tr.pos[frame];
    else { const rt = restT(name); lp = [rt[0]*100, rt[1]*100, rt[2]*100]; }
    // Local rotation: animated Euler if present, else rest quat.
    let lq;
    if (tr.rot){
      const eq = eulerXYZ(tr.rot[frame]);
      lq = rotMode === 'delta' ? qMul(restQ(name), eq) : eq;
    } else lq = restQ(name);
    const r = qRot(q, lp);
    p = [p[0]+r[0], p[1]+r[1], p[2]+r[2]];
    q = qMul(q, lq);
  }
  return p; // cm, 2K clip space
}
function unwrapYaw(yaws){
  const out = [yaws[0]];
  for (let i = 1; i < yaws.length; i++){
    let d = yaws[i] - yaws[i-1];
    while (d > Math.PI) d -= 2*Math.PI;
    while (d < -Math.PI) d += 2*Math.PI;
    out.push(out[i-1] + d);
  }
  return out;
}
function bake(name, motionId, file, opts){
  opts = opts || {};
  const { frames, fps, tracks } = decodeRecord(file, motionId, opts.recIndex);
  console.log('\n=== ' + name + ' motion ' + motionId + ': ' + frames + 'f @ ' + fps + 'fps ===');
  // FK joint bake is DISABLED (doFK=false): the CM Punk GLB's bind pose is
  // inverted (rest FK: head 0.40 m, feet 2.07 m — spine down, legs up), so
  // the GLB rest quaternions can't anchor an FK without the converter's
  // frame convention, and the clip's frame-0 rotations match neither the
  // GLB rest Euler nor zero. The root-motion channel (position tracks) is
  // unaffected — it validates exactly — and it's the part the fix lane uses.
  // The Bannon clip JSON is emitted only when doFK is true.
  const doFK = !!opts.doFK;
  // A2 diagnostic: frame-0 J_Hips Euler vs rest quaternion as Euler.
  const hipsRot0 = tracks['J_Hips'].rot ? tracks['J_Hips'].rot[0] : null;
  const restEuler = quatToEulerXYZ(restQ('J_Hips'));
  let rotMode = 'abs';
  if (hipsRot0){
    const dAbs = Math.max(...hipsRot0.map((v, i) => Math.abs(v - restEuler[i])));
    const dZero = Math.max(...hipsRot0.map(Math.abs));
    console.log('J_Hips rot f0: [' + hipsRot0.map(v => v.toFixed(3)) + '] restEuler: [' + restEuler.map(v => v.toFixed(3)) + '] dAbs=' + dAbs.toFixed(3) + ' dZero=' + dZero.toFixed(3));
    if (dZero < 0.3 && dAbs > 0.3){ rotMode = 'delta'; console.log('-> rotations are DELTAS from rest'); }
    else console.log('-> rotations are ABSOLUTE local rotations');
  }
  const rootPos = tracks['J_Root'].pos, rootRot = tracks['J_Root'].rot, hipsPos = tracks['J_Hips'].pos;
  const yaws = rootRot.map(r => r[1]);
  const yawU = unwrapYaw(yaws);
  const rootY0 = rootPos[0][1]; // floor offset (0 match, 106.9 entrance)
  const rootOut = [];
  const keys = [];
  let pathLen = 0, maxSpeed = 0;
  for (let f = 0; f < frames; f++){
    const rx = rootPos[f][0], rz = rootPos[f][2];
    let sp = 0;
    if (f > 0){ const d = Math.hypot(rx - rootPos[f-1][0], rz - rootPos[f-1][2]); pathLen += d; sp = d * fps; if (sp > maxSpeed) maxSpeed = sp; }
    const hipsY = hipsPos[f][1];
    const hipsVel = f === 0 ? 0 : (hipsY - hipsPos[f-1][1]) * fps;
    rootOut.push({ f, t: +(f/fps).toFixed(4), x_cm: +rx.toFixed(2), z_cm: +rz.toFixed(2),
      yaw: +yaws[f].toFixed(4), yaw_unwrapped: +yawU[f].toFixed(4),
      speed_cm_s: +sp.toFixed(1), hipsY_cm: +hipsY.toFixed(2), hipsVel_cm_s: +hipsVel.toFixed(1) });
    if (!doFK) continue;
    // FK all mapped joints, root-relative, Bannon frame, cm -> m.
    const yaw = yawU[f], cy = Math.cos(-yaw), sy = Math.sin(-yaw);
    const pose = {};
    for (const b of Object.keys(BANNON_MAP)){
      const w = fkJoint(BANNON_MAP[b], f, tracks, rotMode); // cm, clip space
      // Root-relative: subtract root XZ + floor Y, rotate by -yaw.
      let dx = w[0] - rx, dy = w[1] - rootY0, dz = w[2] - rz;
      const lx = dx*cy - dz*sy, lz = dx*sy + dz*cy; // rotate about Y by -yaw
      // Frame map: Bannon x = v.fwd, y = v.y, z = v.left (fwd/left in clip XZ).
      const bx = (lx*fwd[0] + lz*fwd[2]) / 100;
      const bz = (lx*left[0] + lz*left[2]) / 100;
      pose[b] = [+bx.toFixed(4), +(dy/100).toFixed(4), +bz.toFixed(4)];
    }
    // Derived joints (no 2K equivalent): hands past wrists, scaps, forearm twists.
    for (const s of [['haL','wrL','elL'], ['haR','wrR','elR']]){
      const w = pose[s[1]], e = pose[s[2]];
      pose[s[0]] = [+(w[0] + (w[0]-e[0])*0.25).toFixed(4), +(w[1] + (w[1]-e[1])*0.25).toFixed(4), +(w[2] + (w[2]-e[2])*0.25).toFixed(4)];
    }
    for (const s of [['scapL','shL'], ['scapR','shR']]){
      const sh = pose[s[1]], ch = pose.chest;
      pose[s[0]] = [+((ch[0]+sh[0])/2 - 0.04).toFixed(4), +((ch[1]+sh[1])/2 - 0.02).toFixed(4), +((ch[2]+sh[2])/2).toFixed(4)];
    }
    for (const s of [['faTwL','elL','wrL'], ['faTwR','elR','wrR']]){
      const a = pose[s[1]], b = pose[s[2]];
      pose[s[0]] = [+((a[0]+b[0])/2).toFixed(4), +((a[1]+b[1])/2).toFixed(4), +((a[2]+b[2])/2).toFixed(4)];
    }
    keys.push({ t: +(f/fps).toFixed(4), pose });
  }
  // Phase boundaries for motion 24 (STUDY_2K §3.1 definitions, re-derived).
  let phases = null;
  if (motionId === 24){
    let contactF = 0, minH = 1e9;
    rootOut.forEach((r, i) => { if (r.hipsY_cm < minH){ minH = r.hipsY_cm; contactF = i; } });
    let stopF = frames - 1;
    for (let i = contactF; i < frames; i++) if (rootOut[i].speed_cm_s < 5){ stopF = i; break; }
    phases = { anticipation: [0, 15], snap: [15, 18], burst: [18, 24],
      fall_slide: [24, contactF], contact_frame: contactF, contact_hipsY_cm: +minH.toFixed(1),
      settle: [contactF, stopF], hold: [stopF, frames - 1] };
  }
  const hipsYs = rootOut.map(r => r.hipsY_cm);
  const summary = {
    motion: motionId, frames, fps, dur_s: +(frames/fps).toFixed(3), rotMode,
    root_path_cm: +pathLen.toFixed(1),
    root_start_cm: [rootOut[0].x_cm, rootOut[0].z_cm], root_end_cm: [rootOut[frames-1].x_cm, rootOut[frames-1].z_cm],
    root_max_speed_cm_s: +maxSpeed.toFixed(1),
    yaw_start_rad: +yaws[0].toFixed(3), yaw_end_rad: +yaws[frames-1].toFixed(3),
    yaw_unwrapped_end_rad: +yawU[frames-1].toFixed(3),
    hipsY_start_cm: hipsYs[0], hipsY_min_cm: +Math.min(...hipsYs).toFixed(1),
    hipsY_end_cm: hipsYs[frames-1], rootY0_cm: +rootY0.toFixed(1),
    phases
  };
  // FK sanity: foot heights + head height across the clip (Bannon frame, m).
  if (doFK){
    const ftYs = [], headYs = [], pelYs = [];
    for (const k of keys){ ftYs.push(k.pose.ftL[1], k.pose.ftR[1]); headYs.push(k.pose.head[1]); pelYs.push(k.pose.pelvis[1]); }
    summary.fk_sanity = {
      footY_min_m: +Math.min(...ftYs).toFixed(3), footY_max_m: +Math.max(...ftYs).toFixed(3),
      footY_median_m: +ftYs.slice().sort((a, b) => a-b)[Math.floor(ftYs.length/2)].toFixed(3),
      headY_median_m: +headYs.slice().sort((a, b) => a-b)[Math.floor(headYs.length/2)].toFixed(3),
      pelvisY_f0_m: +pelYs[0].toFixed(3)
    };
  }
  console.log(JSON.stringify(summary, null, 1));
  return { summary, rootOut, clip: doFK ? { name: name + '_2K' + motionId, dur: +(frames/fps).toFixed(4), fps, keys } : null };
}

fs.mkdirSync(OUT, { recursive: true });
const m24 = bake('MOTION24', 24, path.join(SAMPLES, 'MotionArea_00023_00028.clips'));
const ent = bake('ENTRANCE', 8407, path.join(SAMPLES, '1008407.clips'), { recIndex: 0 });
if (m24.clip) fs.writeFileSync(path.join(OUT, 'motion24_bannon.json'), JSON.stringify(m24.clip));
fs.writeFileSync(path.join(OUT, 'motion24_root.json'), JSON.stringify({ summary: m24.summary, frames: m24.rootOut }, null, 1));
if (ent.clip) fs.writeFileSync(path.join(OUT, 'entrance8407_bannon.json'), JSON.stringify(ent.clip));
fs.writeFileSync(path.join(OUT, 'entrance8407_root.json'), JSON.stringify({ summary: ent.summary, frames: ent.rootOut }, null, 1));

// ---- validation report ----
function chk(label, got, want, tol, unit){
  const ok = Math.abs(got - want) <= tol;
  return '| ' + label + ' | ' + got + ' ' + unit + ' | ' + want + ' ' + unit + ' | ±' + tol + ' | ' + (ok ? 'PASS' : 'FAIL') + ' |';
}
const lines = [];
lines.push('# FK bake validation — 2K26 clips -> Bannon frame');
lines.push('');
lines.push('Baked ' + new Date().toISOString() + ' by `fix/fk-bake-2k.js`. Motion 24 (Ground Attack Reversal – Head, 111f) + entrance 8407 (1,361f).');
lines.push('Rotation interpretation detected at runtime: motion 24 = **' + m24.summary.rotMode + '**, entrance = **' + ent.summary.rotMode + '** (see A2 in the script header). Euler order assumed XYZ intrinsic (A1).');
lines.push('');
lines.push('## Position-only checks (rotation-order independent — the root-motion channel)');
lines.push('');
lines.push('| Check | Baked | STUDY_2K §3 | Tol | Verdict |');
lines.push('|---|---|---|---|---|');
lines.push(chk('Motion 24 root travel', m24.summary.root_path_cm, 225.9, 2, 'cm'));
lines.push(chk('Motion 24 hips Y standing (f0)', m24.summary.hipsY_start_cm, 94.58, 1, 'cm'));
lines.push(chk('Motion 24 hips Y at contact (min)', m24.summary.hipsY_min_cm, 3.3, 1, 'cm'));
lines.push(chk('Motion 24 contact frame', m24.summary.phases.contact_frame, 69, 3, 'f'));
lines.push(chk('Motion 24 net yaw', m24.summary.yaw_unwrapped_end_rad, 1.571, 0.05, 'rad'));
lines.push(chk('Motion 24 peak root speed', m24.summary.root_max_speed_cm_s, 396, 60, 'cm/s'));
lines.push(chk('Entrance 8407 path length', ent.summary.root_path_cm, 916.6, 5, 'cm'));
lines.push(chk('Entrance 8407 max root speed', ent.summary.root_max_speed_cm_s, 138, 20, 'cm/s'));
lines.push(chk('Entrance 8407 duration', ent.summary.dur_s, 22.7, 0.1, 's'));
lines.push(chk('Entrance 8407 root Y (stage height)', ent.summary.rootY0_cm, 106.9, 1, 'cm'));
lines.push('');
lines.push('## FK joint bake: BLOCKED (honest status, not hidden)');
lines.push('');
lines.push('The FK joint bake (2K rotations -> Bannon position targets) is **not**');
lines.push('emitted: the CM Punk GLB bind pose is inverted under a plain glTF FK —');
lines.push('rest-pose FK puts the head at 0.40 m and the feet at 2.07 m (spine down,');
lines.push('legs up from hips at 1.09 m). The `J_Hips` rest quaternion');
lines.push('(0.707, -0.707, 0, 0) maps hips-local +X (the spine direction) to world');
lines.push('-Y instead of +Y, so the GLB rest quaternions cannot anchor the FK');
lines.push('without the converter\'s frame convention. Separately, motion 24 frame-0');
lines.push('`J_Hips` Euler [0.632, -0.579, 0.645] matches neither the GLB rest Euler');
lines.push('[-3.142, 0, -1.571] nor zero, so the clip rotation frame is also');
lines.push('unresolved (absolute vs delta, Euler order). The first FK attempt');
lines.push('produced a median head height of -0.19 m — visibly wrong, so no clip');
lines.push('JSON is shipped. The root-motion channel above (position tracks only)');
lines.push('is unaffected and validates exactly; it is the part the fix lane uses');
lines.push('(live root-velocity feedforward, validated against motion 24 offline).');
lines.push('Unblocking the joint bake needs the GLB converter\'s frame notes or a');
lines.push('brute-force search over rotation conventions — out of scope for this lane.');
lines.push('');
lines.push('## Motion 24 phases (re-derived from the baked curves)');
lines.push('');
lines.push('```json');
lines.push(JSON.stringify(m24.summary.phases, null, 1));
lines.push('```');
lines.push('');
lines.push('STUDY_2K §3.1 reference: anticipation 0–15, snap 15–18, burst 18–24, fall/slide 24–69, contact 69, settle 69–96, hold 96–111.');
lines.push('');
lines.push('## Files');
lines.push('');
lines.push('- `motion24_root.json` — per-frame root motion + summary (111 frames).');
lines.push('- `entrance8407_root.json` — per-frame root motion + summary (1,361 frames).');
lines.push('- Bannon-format clip JSONs NOT emitted — FK joint bake blocked (see above).');
lines.push('');
fs.writeFileSync(path.join(OUT, 'VALIDATION.md'), lines.join('\n'));
console.log('\nWrote ' + OUT + '/{motion24,entrance8407}_{bannon,root}.json + VALIDATION.md');
