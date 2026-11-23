// --- 2K-REAL: real 2K26 Audience bodies ------------------------------------
// Decoded from Audience/AudienceDefs/Crowd00.jsfb (see docs/crowd/CROWD_2K_REAL.md):
// 14 base bodies, spawn weights men 7.0 / women 9.0 / children 3.3
// (~52/38/10%), heights uniform in [min,max] cm, .mcd bodies stored ~2.016 m
// tall and scaled down in-game, LOD thresholds (52,40,28,16,4) m.
// The registry is the plug-in point: when a body lands, flip its status to
// 'present', point `glb` at the converted file, and it joins the mix — no
// other code changes. MISSING bodies are never substituted: the weighted pick
// runs over PRESENT bodies only, and the picker/status report the mix honestly
// (today: 1 of 14, C_00 only). CAK source for every body (bakedfile01.cak —
// the missing ones sit in sparse-CAK holes): Audience/Man_0X/M_0X.mcd,
// Audience/Female_0X/F_0X.mcd, Audience/Child_0X/C_0X.mcd (+ .mtls each).
var FILE_HEIGHT_M = 2.016;
var LOD_THRESHOLDS = [52, 40, 28, 16, 4]; // metres; LOD0 <4m ... LOD5 >52m
var REAL_GLB_DIR = 'assets/reference/wwe2k26/glb/audience/';
var BODY_REGISTRY = {
  M_00: { cls: 'man',   weight: 7.0, hMin: 165, hMax: 185, status: 'missing', glb: null },
  M_01: { cls: 'man',   weight: 7.0, hMin: 165, hMax: 185, status: 'missing', glb: null },
  M_02: { cls: 'man',   weight: 7.0, hMin: 165, hMax: 185, status: 'missing', glb: null },
  M_03: { cls: 'man',   weight: 7.0, hMin: 165, hMax: 185, status: 'missing', glb: null },
  M_04: { cls: 'man',   weight: 7.0, hMin: 165, hMax: 185, status: 'missing', glb: null },
  M_05: { cls: 'man',   weight: 7.0, hMin: 165, hMax: 185, status: 'missing', glb: null },
  M_06: { cls: 'man',   weight: 7.0, hMin: 165, hMax: 185, status: 'missing', glb: null },
  F_00: { cls: 'woman', weight: 9.0, hMin: 155, hMax: 180, status: 'missing', glb: null },
  F_01: { cls: 'woman', weight: 9.0, hMin: 155, hMax: 180, status: 'missing', glb: null },
  F_02: { cls: 'woman', weight: 9.0, hMin: 155, hMax: 180, status: 'missing', glb: null },
  F_03: { cls: 'woman', weight: 9.0, hMin: 155, hMax: 180, status: 'missing', glb: null },
  C_00: { cls: 'child', weight: 3.3, hMin: 110, hMax: 130, status: 'present', glb: 'C_00_textured.glb',
          notes: 'textured body (RAW shirt), flat head — no h0 texture exists; no normals' },
  C_01: { cls: 'child', weight: 3.3, hMin: 110, hMax: 130, status: 'missing', glb: null },
  C_02: { cls: 'child', weight: 3.3, hMin: 110, hMax: 130, status: 'missing', glb: null }
};
function presentBodies(){
  var out = [];
  for (var id in BODY_REGISTRY){ if (BODY_REGISTRY[id].status === 'present') out.push(id); }
  return out;
}
// Weighted pick over PRESENT bodies only (decoded Crowd00 weights). Missing
// bodies get weight 0 — they are never replaced by a procedural stand-in.
function assignBody(R){
  var ids = presentBodies();
  var total = 0;
  ids.forEach(function(id){ total += BODY_REGISTRY[id].weight; });
  if (!ids.length || total <= 0) return null;
  var roll = R() * total;
  for (var i=0;i<ids.length;i++){
    roll -= BODY_REGISTRY[ids[i]].weight;
    if (roll <= 0) return ids[i];
  }
  return ids[ids.length-1];
}
function lodForDistance(d){
  // Thresholds (52,40,28,16,4): LOD0 <4m, LOD1 4-16, LOD2 16-28, LOD3 28-40,
  // LOD4 40-52, LOD5 >52. Only LOD0 assets exist today — the selector is
  // implemented per the defs so lower LODs plug in when the converter exports
  // them; callers clamp to the highest LOD actually baked.
  if (d < 4) return 0;
  if (d < 16) return 1;
  if (d < 28) return 2;
  if (d < 40) return 3;
  if (d < 52) return 4;
  return 5;
}
// Seating pose v1: WORLD-space rotations (glTF axes) applied as local deltas
// — the bind pose is a standing T-pose; the game seats fans via crowd clips
// (not in hand), so v1 poses them via rig transforms. A POSE on the real
// model, not a procedural model. Numbers verified in Blender (docs/crowd/
// evidence/C_00_seated_front.png + _side.png): thighs forward, knees bent,
// feet flat, arms hang, slight forward lean. v2 wires the real crowd.clips.
var SEAT_POSE = [
  ['J_Leg_L', 1, 0, 0, -85], ['J_Leg_R', 1, 0, 0, -85],
  ['J_Knee_L', 1, 0, 0, 80], ['J_Knee_R', 1, 0, 0, 80],
  ['J_Foot_L', 1, 0, 0, 5],  ['J_Foot_R', 1, 0, 0, 5],
  ['J_Shoulder_L', 0, 0, 1, -80], ['J_Shoulder_R', 0, 0, 1, 80],
  ['J_Elbow_L', 1, 0, 0, -15], ['J_Elbow_R', 1, 0, 0, -15],
  ['J_Spine1', 1, 0, 0, 4], ['J_Spine2', 1, 0, 0, 4],
  ['J_Chest', 1, 0, 0, 2], ['J_Head', 1, 0, 0, 5]
];
// Hip joint sits this far above the seat surface in the seated pose, in
// MODEL units (multiplied by the per-fan scale at placement). Measured on
// the fixed C_00 GLB: hip joint y=1.087, lowest J_Hips-dominant (pelvis)
// vertex y=0.9426, so hip-to-buttocks = 0.1445 m (work/measure_hip.py).
// The seating pose does not move the pelvis, so the bind-pose distance is
// the seated distance.
var HIP_ABOVE_SEAT_M = 0.145;
// Real-mode fan caps: only LOD0 exists (~2,100 tris/body), so the real mode
// runs fewer fans than the procedural mode until lower LODs land.
var REAL_QUALITY = { low: { cap: 800 }, medium: { cap: 1500 }, high: { cap: 3000 } };

// --- 2K-REAL: asset load, pose, bake ---------------------------------------
// One GLB load per present body, posed once, baked to STATIC geometry (CPU
// skinning bake — the seated deformation is computed once per body, then the
// static geometry is instanced like #177's parts). Skinned meshes cannot be
// InstancedMeshes; baking keeps the draw calls at 2 per body (body + head)
// instead of 1 skinned draw per fan.
var realAssets = { state: 'idle', error: null, bodies: {} }; // bodies[id] = { body: {geo, mat}, head: {geo, mat} }
var realLoadCbs = [];
function ensureRealAssets(cb){
  if (realAssets.state === 'ready'){ if (cb) cb(true); return; }
  if (cb) realLoadCbs.push(cb);
  if (realAssets.state === 'loading') return;
  realAssets.state = 'loading';
  var ids = presentBodies();
  if (!ids.length){ realAssets.state = 'error'; realAssets.error = 'no bodies present in the registry'; drainRealCbs(false); return; }
  if (typeof THREE === 'undefined' || !THREE.GLTFLoader){ realAssets.state = 'error'; realAssets.error = 'no GLTFLoader'; drainRealCbs(false); return; }
  var loader = new THREE.GLTFLoader();
  var pending = ids.length, failed = null;
  ids.forEach(function(id){
    var url = REAL_GLB_DIR + BODY_REGISTRY[id].glb;
    loader.load(url, function(gltf){
      try{
        realAssets.bodies[id] = bakeRealBody(gltf);
        log('real body ' + id + ' loaded + seated (' + url + ')');
      }catch(e){ failed = failed || (id + ': ' + (e && e.message)); }
      if (--pending === 0) finishRealLoad(failed);
    }, undefined, function(){
      failed = failed || (id + ': load failed (' + url + ')');
      if (--pending === 0) finishRealLoad(failed);
    });
  });
}
function drainRealCbs(ok){ var cbs = realLoadCbs; realLoadCbs = []; cbs.forEach(function(cb){ try{ cb(ok); }catch(e){} }); }
function finishRealLoad(failed){
  if (failed){ realAssets.state = 'error'; realAssets.error = failed; log('real crowd assets FAILED: ' + failed); drainRealCbs(false); return; }
  realAssets.state = 'ready';
  drainRealCbs(true);
}
// Apply SEAT_POSE to a loaded GLTF scene: each entry is a WORLD-space
// rotation; the local delta is parentWorld^-1 * world * parentWorld,
// computed from the bones' CURRENT orientations (parents first — SEAT_POSE
// is listed top-down). The 2K rig's rest frames are heavily twisted, so
// local Euler angles would be meaningless; world-space spec is the only
// sane way to write the pose. Assumes the GLTF root has identity rotation
// (true for the converted Audience GLBs).
function poseRealSkeleton(root){
  var bones = {};
  root.traverse(function(o){ if (o.isBone) bones[o.name] = o; });
  var AXIS = new THREE.Vector3(), DQ = new THREE.Quaternion(),
      PW = new THREE.Quaternion(), DL = new THREE.Quaternion();
  SEAT_POSE.forEach(function(entry){
    var bone = bones[entry[0]];
    if (!bone){ log('seat pose: bone ' + entry[0] + ' not found — skipping'); return; }
    AXIS.set(entry[1], entry[2], entry[3]).normalize();
    DQ.setFromAxisAngle(AXIS, entry[4] * Math.PI / 180);
    PW.identity();
    var chain = [];
    var o = bone.parent;
    while (o && o !== root){ chain.unshift(o); o = o.parent; }
    chain.forEach(function(n){ if (n.quaternion) PW.multiply(n.quaternion); });
    DL.copy(PW).invert().multiply(DQ).multiply(PW);
    bone.quaternion.premultiply(DL);
  });
  root.updateMatrixWorld(true);
}
// CPU skinning bake: evaluate the posed skeleton and write static positions
// + normals. Standard linear-blend skinning, per vertex:
//   p' = sum_i w_i * (boneMatrixWorld_i * boneInverse_i) * p
// computed in MESH-LOCAL space (mesh.matrixWorld^-1 * bone.matrixWorld).
function bakeSkinnedMesh(mesh){
  var geo = mesh.geometry;
  var skel = mesh.skeleton;
  mesh.updateMatrixWorld(true);
  var meshInv = mesh.matrixWorld.clone().invert();
  var mats = [];
  for (var i=0;i<skel.bones.length;i++){
    var m = new THREE.Matrix4().multiplyMatrices(meshInv, skel.bones[i].matrixWorld).multiply(skel.boneInverses[i]);
    mats.push(m);
  }
  var pos = geo.attributes.position;
  var nor = geo.attributes.normal;
  var joints = geo.attributes.skinIndex;
  var weights = geo.attributes.skinWeight;
  var uv = geo.attributes.uv;
  var n = pos.count;
  var pArr = new Float32Array(n*3), nArr = new Float32Array(n*3);
  var v = new THREE.Vector3(), nv = new THREE.Vector3(), tv = new THREE.Vector3(), tn = new THREE.Vector3();
  var nm = new THREE.Matrix3();
  function comp4(attr, vi, k){ return k === 0 ? attr.getX(vi) : (k === 1 ? attr.getY(vi) : (k === 2 ? attr.getZ(vi) : attr.getW(vi))); }
  for (var vi=0; vi<n; vi++){
    v.set(0,0,0); nv.set(0,0,0);
    for (var k=0;k<4;k++){
      var w = comp4(weights, vi, k);
      if (!w) continue;
      var ji = comp4(joints, vi, k);
      tv.fromBufferAttribute(pos, vi).applyMatrix4(mats[ji]);
      v.addScaledVector(tv, w);
      nm.getNormalMatrix(mats[ji]);
      tn.fromBufferAttribute(nor, vi).applyMatrix3(nm);
      nv.addScaledVector(tn, w);
    }
    pArr[vi*3]=v.x; pArr[vi*3+1]=v.y; pArr[vi*3+2]=v.z;
    nv.normalize();
    nArr[vi*3]=nv.x; nArr[vi*3+1]=nv.y; nArr[vi*3+2]=nv.z;
  }
  var out = new THREE.BufferGeometry();
  out.setAttribute('position', new THREE.BufferAttribute(pArr, 3));
  out.setAttribute('normal', new THREE.BufferAttribute(nArr, 3));
  if (uv) out.setAttribute('uv', uv.clone());
  if (geo.index) out.setIndex(geo.index.clone());
  return out;
}
function bakeRealBody(gltf){
  var root = gltf.scene;
  poseRealSkeleton(root);
  var meshes = [];
  var bones = {};
  root.traverse(function(o){ if (o.isSkinnedMesh) meshes.push(o); if (o.isBone) bones[o.name] = o; });
  if (!meshes.length) throw new Error('no skinned meshes in GLB');
  // hip centre (mesh-local): average of the two leg joints' posed positions
  var hipLocal = null;
  if (bones.J_Leg_L && bones.J_Leg_R){
    var mInv = meshes[0].matrixWorld.clone().invert();
    var l = bones.J_Leg_L.getWorldPosition(new THREE.Vector3()).applyMatrix4(mInv);
    var r = bones.J_Leg_R.getWorldPosition(new THREE.Vector3()).applyMatrix4(mInv);
    hipLocal = l.add(r).multiplyScalar(0.5);
  }
  var body = null, head = null;
  meshes.forEach(function(m){
    var g = bakeSkinnedMesh(m);
    // re-centre on the hip joint so the instance origin IS the hip
    if (hipLocal) g.translate(-hipLocal.x, -hipLocal.y, -hipLocal.z);
    g.computeBoundingSphere();
    if (m.material) m.material.userData.sharedReal = true; // never disposed by disposeCrowd
    var rec = { geo: g, mat: m.material };
    if (m.name && m.name.indexOf('_h0') !== -1) head = rec;
    else body = rec; // _b0 (body) — default if the name is unexpected
  });
  if (!body) throw new Error('no body mesh (_b0) in GLB');
  if (!head) throw new Error('no head mesh (_h0) in GLB');
  return { body: body, head: head };
}

// --- 2K-REAL: the real-model fan factory ------------------------------------
// Same seats, same bowl, same ramp-clear corridor as #177 — only the fans
// change: real 2K26 Audience bodies (posed + baked once, then instanced)
// instead of procedural humanoids. Per-fan: weighted body pick (decoded
// Crowd00 weights over present bodies), height uniform in the body's
// [min,max] cm, scale = height / 2.016. No procedural props in this mode:
// signs/phones/foam hands need the 8 prop models (all missing) — a
// procedural sign on a real fan would pass procedural off as 2K.
function buildReal(){
  if (typeof THREE === 'undefined') return false;
  var key = currentKey();
  if (group && key === builtKey) return true;
  if (realAssets.state !== 'ready'){
    ensureRealAssets(function(ok){ if (ok){ try{ onArenaBuilt(); }catch(e){} } });
    return false; // GLB still loading; the callback re-runs onArenaBuilt
  }
  disposeCrowd();
  var seats = generateSeats();
  var R = mulberry32(777001);
  var M = new THREE.Matrix4(), Q = new THREE.Quaternion(), E = new THREE.Euler(),
      P = new THREE.Vector3(), S = new THREE.Vector3();
  var lists = {}; // body id -> [{fan, hip, qYaw, s, sec}]
  seats.forEach(function(seat){
    var id = assignBody(R);
    if (!id) return;
    var def = BODY_REGISTRY[id];
    var baked = realAssets.bodies[id];
    if (!baked) return;
    var hCm = def.hMin + R() * (def.hMax - def.hMin);
    var s = (hCm / 100) / FILE_HEIGHT_M;
    var yaw = Math.atan2(-seat.x, -seat.z);
    var qYaw = new THREE.Quaternion().setFromEuler(new THREE.Euler(0, yaw, 0));
    var hip = new THREE.Vector3(seat.x, seat.y + HIP_ABOVE_SEAT_M * s, seat.z);
    var fan = { seat: seat, scale: s, yaw: yaw, qYaw: qYaw, hip: hip,
                near: seat.rWorld <= NEAR_R, ph: R()*Math.PI*2, sp: 0.8 + R()*2.0,
                cheerAt: 0.25 + R()*0.6, angle: seat.angle, parts: {}, armL: null, armR: null,
                body: id, heightCm: hCm };
    (lists[id] = lists[id] || []).push({ fan: fan, hip: hip, qYaw: qYaw, s: s, sec: sectorOf(seat.x, seat.z) });
    fans.push(fan);
  });
  group = new THREE.Group();
  group.name = 'BANNON_CROWD_2K_REAL';
  // body + head share instance matrices (same fan, two parts — like #177)
  ['body', 'head'].forEach(function(part){
    for (var id in lists){
      var baked = realAssets.bodies[id];
      var bySec = {};
      lists[id].forEach(function(it){ (bySec[it.sec] = bySec[it.sec] || []).push(it); });
      for (var sec in bySec){
        var list = bySec[sec];
        var geo = baked[part].geo.clone(); // per-sector clone for the culling sphere (#177 pattern)
        var im = new THREE.InstancedMesh(geo, baked[part].mat, list.length);
        var cx=0, cy=0, cz=0;
        list.forEach(function(it, i){
          M.compose(it.hip, it.qYaw, S.set(it.s, it.s, it.s));
          im.setMatrixAt(i, M);
          var rec = { im: im, i: i, baseY: it.hip.y };
          if (!it.fan.parts[part]) it.fan.parts[part] = [];
          it.fan.parts[part].push(rec);
          cx += it.hip.x; cy += it.hip.y; cz += it.hip.z;
        });
        cx /= list.length; cy /= list.length; cz /= list.length;
        var r2 = 0;
        list.forEach(function(it){ var d2 = (it.hip.x-cx)*(it.hip.x-cx) + (it.hip.y-cy)*(it.hip.y-cy) + (it.hip.z-cz)*(it.hip.z-cz); if (d2 > r2) r2 = d2; });
        var rad = Math.sqrt(r2) + (baked[part].geo.boundingSphere ? baked[part].geo.boundingSphere.radius : 1) + 0.5;
        geo.boundingSphere = new THREE.Sphere(new THREE.Vector3(cx, cy, cz), rad);
        im.instanceMatrix.needsUpdate = true;
        im.frustumCulled = true;
        group.add(im);
        ims.push(im);
      }
    }
  });
  var parent = null;
  try{ parent = (typeof arenaGroup !== 'undefined' && arenaGroup) ? arenaGroup : ((typeof scene !== 'undefined' && scene) ? scene : null); }catch(e){ parent = null; }
  if (!parent && typeof window !== 'undefined' && window.arenaGroup) parent = window.arenaGroup;
  if (!parent) { disposeCrowd(); return false; }
  parent.add(group);
  builtKey = key;
  var mix = {};
  fans.forEach(function(f){ mix[f.body] = (mix[f.body] || 0) + 1; });
  log('baked ' + fans.length + ' REAL fans (' + JSON.stringify(mix) + ') in ' + ims.length + ' instanced meshes — def ' + defId + ' / ' + quality + ' / bowl ' + (CROWD_DEFS[defId]||{}).bowl + ' @' + matrixScale(bowlMatrix).toFixed(2) + ' (' + bowlSource + ') — PREVIEW: ' + presentBodies().length + ' of 14 bodies in hand');
  return true;
}

