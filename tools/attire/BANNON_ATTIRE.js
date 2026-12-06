/* ============================================================================
 * BANNON_ATTIRE v1.0.1 — removable attire + spring-bone + twist-helper driver
 * Lane (j4c), 2026-11-22. Base: muse/web-upgrade @ 3e65f2ab.
 *
 * THREE systems in one brick (one splice, appended as the final <script> of
 * BANNON_v150.html and BANNON_v150.src.html; canonical source is this file):
 *
 *  (1) REMOVABLE ATTIRE — any garment flagged removable comes OFF mid-match
 *      (Toxin's jacket is the test case: Sting's M_Jacket + M_U_Acce +
 *      M_R_A_Acce). The under-attire is the real 3D mesh already underneath
 *      (M_Body + M_Tights) — never a flat image. The removed piece is tossed
 *      ringside as a real 3D prop (same geometry + materials, bind pose).
 *      General: registry + mesh-name auto-detect, not a jacket one-off.
 *  (2) SPRING-BONE — secondary motion for Hair_b* / Ct_sim_* chains (when a
 *      model carries them) and H_*_Jig_* helpers (every 175-rig model).
 *      Verlet chains + damped jiggle oscillators, post-pose, every frame.
 *  (3) TWIST-HELPER DRIVER — H_*_tw* joints driven by their parent
 *      segment's twist (swing-twist decomposition), so forearms/necks twist
 *      without candy-wrapper collapse. Pattern-general: any /_tw\d*$/ bone.
 *
 * MEASURED FACTS this brick is built on (see docs/BANNON-ATTIRE.md):
 *  - TOXIN is the canon key aliased to the STING model; default
 *    assets/models/2k26/sting/sting_havoc89.glb; all 7 Sting attires carry
 *    M_Jacket + M_U_Acce + M_R_A_Acce over M_Body + M_Tights.
 *  - Core-175 twist joints: H_Elbow_L/R_tw01/02 (children of J_Elbow_L/R),
 *    H_Neck_tw (child of J_Neck). Their rest quats are IDENTITY, so a
 *    parent-space twist quaternion applies directly as local rotation.
 *  - No Hair_b* / Ct_sim_* chains exist on the 175 rig (superset extras,
 *    dropped by the retarget); Sting's fringe is mesh-only. The spring
 *    system drives chains when present and jiggle helpers always.
 *  - The retarget never writes H_* helpers or Hair_b* / Ct_sim_* bones, so
 *    brick writes to those bones persist across frames.
 *
 * HOOKS (all runtime wraps — no engine function bodies are edited):
 *  - Fighter.prototype.update  -> post-pose spring + twist, per fighter.
 *  - _bindFighterGltf          -> bind-time scan (parts / chains / tw).
 *  - _loopStep                 -> prop physics + GEAR button visibility
 *    + post-pose WATCHDOG: re-runs postPose for any fighter the update
 *    wrapper missed this frame (a runtime hook may replace update after
 *    this brick runs; the frame stamp prevents double-application).
 *  - HUD "GEAR" pill button + key G + BANNON_ATTIRE.tryCharacterAction(f)
 *    (the general character-action seam the combat lane / Kishin call).
 * ========================================================================== */
(function(){
'use strict';
if (window.BANNON_ATTIRE && window.BANNON_ATTIRE.version === '1.0.1') return;
var VERSION = '1.0.1';

/* ------------------------------------------------------------------ utils */
function _log(){ try{ console.log.apply(console, arguments); }catch(e){} }
function _warn(){ try{ console.warn.apply(console, arguments); }catch(e){} }
function _fighters(){
  try{ if (typeof fighters !== 'undefined' && fighters) return fighters; }catch(e){}
  try{ if (window.fighters) return window.fighters; }catch(e){}
  return [];
}
function _player(){ var fs = _fighters(); for (var i=0;i<fs.length;i++) if (fs[i] && fs[i].isPlayer) return fs[i]; return fs[0] || null; }
function _inFight(){
  try{ if (typeof gameState !== 'undefined') return gameState === 'fight'; }catch(e){}
  return true; /* unknown: allow — the button visibility is advisory only */
}
function _charKey(f){
  if (!f) return '';
  try{ if (f.opts && f.opts.name) return String(f.opts.name).toUpperCase(); }catch(e){}
  try{ if (f.name) return String(f.name).toUpperCase(); }catch(e){}
  try{ if (f.charKey) return String(f.charKey).toUpperCase(); }catch(e){}
  return '';
}
function _modelUrl(f){
  try{ if (f.model && f.model.userData) return String(f.model.userData.url || f.model.userData.modelUrl || ''); }catch(e){}
  return '';
}
function _boneMap(f){
  var m = f && f.model; if (!m) return null;
  try{
    if (m.userData && m.userData.boneByName && Object.keys(m.userData.boneByName).length) return m.userData.boneByName;
  }catch(e){}
  var map = {};
  try{ m.traverse(function(o){ if (o && o.isBone && o.name) map[o.name] = o; }); }catch(e){}
  /* traverse misses bones when isBone is unset on old three paths — fall back to name scan */
  if (!Object.keys(map).length){
    try{ m.traverse(function(o){ if (o && o.name && (o.type === 'Bone' || /^(J_|H_|Hair_b|Ct_sim_)/.test(o.name))) map[o.name] = o; }); }catch(e){}
  }
  return map;
}
function _meshes(f){
  var m = f && f.model; if (!m) return [];
  var out = [];
  try{ m.traverse(function(o){ if (o && o.isMesh && o.name) out.push(o); }); }catch(e){}
  return out;
}
function _floorY(){
  try{ if (typeof RING !== 'undefined' && RING && RING.floorY != null) return RING.floorY; }catch(e){}
  return 0;
}
function _clamp(v, a, b){ return v < a ? a : (v > b ? b : v); }

/* ================================================== (1) REMOVABLE ATTIRE */
var NEVER_REMOVABLE = /^(M_Body|M_Head|M_Hair|M_Tights|M_Shoes|M_EYE|M_Teeth|M_Tongue|M_MouthBag|M_Head_Caruncle|M_transB_|M_Eye)/;
var REMOVABLE_PATTERNS = [/jacket/i, /robe/i, /vest/i, /cape/i, /coat/i,
  /_U_Acce$/, /_R_A_Acce$/, /_L_A_Acce$/, /entrance[_ ]?gear/i, /_Acce$/];
/* Registry: canonical editable copy in src/data/removable_attire.json.
 * Embedded here so the feature works with zero runtime fetches. */
var REGISTRY = {
  STING: { jacket: { label: 'Fringe jacket', meshes: ['M_Jacket', 'M_U_Acce', 'M_R_A_Acce'] } },
  TOXIN: '@STING'
};
function _registryFor(f){
  var key = _charKey(f);
  var entry = REGISTRY[key];
  if (typeof entry === 'string' && entry.charAt(0) === '@') entry = REGISTRY[entry.slice(1)];
  if (entry) return entry;
  /* Model-URL fallback: a Sting GLB on any charKey still gets its jacket. */
  var url = _modelUrl(f).toLowerCase();
  if (url.indexOf('sting') >= 0) return REGISTRY.STING;
  return null;
}
function _autoDetectParts(meshList){
  var hits = [];
  for (var i=0;i<meshList.length;i++){
    var nm = meshList[i].name;
    if (NEVER_REMOVABLE.test(nm)) continue;
    for (var p=0;p<REMOVABLE_PATTERNS.length;p++){
      if (REMOVABLE_PATTERNS[p].test(nm)){ hits.push(nm); break; }
    }
  }
  if (!hits.length) return null;
  return { outerwear: { label: 'Outerwear', meshes: hits } };
}
function scanAttire(f){
  if (!f || !f.model) return null;
  var meshList = _meshes(f);
  var byName = {}; meshList.forEach(function(m){ byName[m.name] = m; });
  var spec = _registryFor(f) || _autoDetectParts(meshList) || {};
  var parts = {};
  Object.keys(spec).forEach(function(pid){
    var def = spec[pid] || {};
    var meshes = [];
    (def.meshes || []).forEach(function(nm){ if (byName[nm]) meshes.push(byName[nm]); });
    if (!meshes.length) return;
    parts[pid] = { id: pid, label: def.label || pid, meshes: meshes, removed: false, prop: null };
  });
  f._attire = { parts: parts, scannedAt: Date.now() };
  return f._attire;
}
function listParts(f){
  if (!f) return [];
  if (!f._attire) scanAttire(f);
  if (!f._attire) return [];
  return Object.keys(f._attire.parts).map(function(pid){
    var p = f._attire.parts[pid];
    return { id: pid, label: p.label, removed: p.removed,
             meshes: p.meshes.map(function(m){ return m.name; }) };
  });
}
var _props = []; /* {group, vel, angVel, rest, fighter} */
function _getScene(){
  try{ if (typeof scene !== 'undefined' && scene) return scene; }catch(e){}
  try{ if (window.scene) return window.scene; }catch(e){}
  return null;
}
function _spawnProp(f, part){
  if (typeof THREE === 'undefined') return null;
  var scene = _getScene();
  if (!scene || !f.model) return null;
  var group = new THREE.Group();
  part.meshes.forEach(function(m){
    try{
      var sm = new THREE.Mesh(m.geometry, m.material);
      sm.castShadow = !!m.castShadow;
      group.add(sm);
    }catch(e){}
  });
  if (!group.children.length) return null;
  /* Bind-pose placement: the garment geometry is in model space, so the
   * prop group takes the model's world transform at the moment of removal. */
  try{
    f.model.updateMatrixWorld(true);
    var pos = new THREE.Vector3(), quat = new THREE.Quaternion(), scl = new THREE.Vector3();
    f.model.matrixWorld.decompose(pos, quat, scl);
    group.position.copy(pos); group.position.y += 1.15; /* chest height */
    group.quaternion.copy(quat); group.scale.copy(scl);
  }catch(e){
    group.position.set(f.x || 0, 1.2, f.z || 0);
  }
  /* Toss toward the nearest outside-the-ropes floor spot. */
  var dx = (f.x || 0), dz = (f.z || 0);
  var len = Math.hypot(dx, dz) || 1;
  var dirx = dx / len, dirz = dz / len;
  if (len < 0.5){ dirx = 1; dirz = 0; }
  var prop = { group: group, vel: new THREE.Vector3(dirx * 2.4, 2.6, dirz * 2.4),
               angVel: new THREE.Vector3((Math.random()-0.5)*3, (Math.random()-0.5)*3, (Math.random()-0.5)*3),
               rest: false, fighter: f, partId: part.id };
  try{ scene.add(group); }catch(e){ return null; }
  _props.push(prop);
  return prop;
}
function _updateProps(dt){
  if (!_props.length) return;
  var floorY = _floorY() + 0.03;
  var half = 5.2;
  try{ if (typeof ARENA_HALF !== 'undefined') half = ARENA_HALF + 2.2; }catch(e){}
  for (var i=0;i<_props.length;i++){
    var pr = _props[i];
    if (pr.rest) continue;
    var g = pr.group;
    pr.vel.y -= 9.8 * dt;
    g.position.x += pr.vel.x * dt;
    g.position.y += pr.vel.y * dt;
    g.position.z += pr.vel.z * dt;
    g.rotation.x += pr.angVel.x * dt;
    g.rotation.y += pr.angVel.y * dt;
    g.rotation.z += pr.angVel.z * dt;
    if (g.position.y <= floorY){
      g.position.y = floorY;
      g.rotation.x = 0; g.rotation.z = 0; /* lie flat */
      pr.rest = true;
    }
    g.position.x = _clamp(g.position.x, -half, half);
    g.position.z = _clamp(g.position.z, -half, half);
  }
}
function _dropProp(f, part){
  if (!part.prop) return;
  var idx = _props.indexOf(part.prop);
  if (idx >= 0) _props.splice(idx, 1);
  try{
    var scene = _getScene();
    if (scene) scene.remove(part.prop.group);
  }catch(e){}
  part.prop = null;
}
function removeAttire(f, partId){
  if (!f || !f.model) return { ok: false, reason: 'no-model' };
  if (!f._attire) scanAttire(f);
  if (!f._attire) return { ok: false, reason: 'no-attire' };
  var part = partId ? f._attire.parts[partId] : null;
  if (!part){
    var ids = Object.keys(f._attire.parts);
    if (!ids.length) return { ok: false, reason: 'no-removable' };
    part = f._attire.parts[ids[0]];
  }
  if (part.removed) return { ok: false, reason: 'already-removed', part: part.id };
  part.meshes.forEach(function(m){ try{ m.visible = false; }catch(e){} });
  part.removed = true;
  part.prop = _spawnProp(f, part);
  try{
    if (window.BANNON_PRESENT && window.BANNON_PRESENT.announce)
      window.BANNON_PRESENT.announce(_charKey(f) + ' removes the ' + part.label.toLowerCase() + '!');
  }catch(e){}
  _refreshGearButton();
  return { ok: true, part: part.id, label: part.label, prop: !!part.prop,
           meshes: part.meshes.map(function(m){ return m.name; }) };
}
function restoreAttire(f, partId){
  if (!f || !f._attire) return { ok: false, reason: 'no-attire' };
  var ids = partId ? [partId] : Object.keys(f._attire.parts);
  var done = [];
  ids.forEach(function(pid){
    var part = f._attire.parts[pid];
    if (!part || !part.removed) return;
    _dropProp(f, part);
    part.meshes.forEach(function(m){ try{ m.visible = true; }catch(e){} });
    part.removed = false;
    done.push(pid);
  });
  _refreshGearButton();
  return { ok: done.length > 0, restored: done };
}
/* The general character-action seam: the combat state machine and the
 * Kishin transform call this. Today it removes the fighter's first
 * available removable part; later actions register via
 * BANNON_ATTIRE.registerAction(charKey, fn). */
var _customActions = {};
function tryCharacterAction(f){
  f = f || _player();
  if (!f) return { ok: false, reason: 'no-fighter' };
  var key = _charKey(f);
  if (_customActions[key]){
    try{ return _customActions[key](f) || { ok: true, action: 'custom' }; }catch(e){ return { ok: false, reason: 'action-threw' }; }
  }
  return removeAttire(f);
}

/* GEAR button (touch + mouse). Created lazily; visibility refreshed on
 * scan/remove/restore and once per frame while a match runs. */
var _gearBtn = null, _gearBtnTried = false;
function _ensureGearButton(){
  if (_gearBtn || _gearBtnTried) return _gearBtn;
  _gearBtnTried = true;
  try{
    var hud = document.getElementById('hud');
    if (!hud) { _gearBtnTried = false; return null; }
    var b = document.createElement('button');
    b.id = 'btnGear'; b.className = 'pill-btn pill-gear'; b.textContent = 'GEAR';
    b.title = 'Remove entrance gear';
    b.style.cssText = 'display:none;margin-left:6px;';
    var fire = function(e){
      try{ if (e && e.preventDefault) e.preventDefault(); }catch(_){}
      var p = _player();
      var r = tryCharacterAction(p);
      _log('[BANNON_ATTIRE] GEAR ->', r && r.ok ? ('removed ' + (r.part || '')) : (r && r.reason));
    };
    b.addEventListener('touchstart', fire, { passive: false });
    b.addEventListener('mousedown', fire);
    hud.appendChild(b);
    _gearBtn = b;
  }catch(e){ _gearBtn = null; }
  return _gearBtn;
}
function _refreshGearButton(){
  var b = _ensureGearButton();
  if (!b) return;
  var show = false;
  try{
    if (_inFight()){
      var p = _player();
      if (p && p.model){
        var parts = listParts(p);
        show = parts.some(function(x){ return !x.removed; });
      }
    }
  }catch(e){ show = false; }
  b.style.display = show ? '' : 'none';
}

/* ==================================================== (2) SPRING-BONE */
var SPRING = { enabled: true, gravity: 4.0, damping: 0.88, jiggleMax: 0.12, jiggleDrive: 0.9 };
var _tmpV1, _tmpV2, _tmpV3, _tmpQ1, _tmpQ2, _tmpQ3;
function _tmps(){
  if (!_tmpV1 && typeof THREE !== 'undefined'){
    _tmpV1 = new THREE.Vector3(); _tmpV2 = new THREE.Vector3(); _tmpV3 = new THREE.Vector3();
    _tmpQ1 = new THREE.Quaternion(); _tmpQ2 = new THREE.Quaternion(); _tmpQ3 = new THREE.Quaternion();
  }
  return !!_tmpV1;
}
function scanSpring(f){
  if (!f || !f.model || typeof THREE === 'undefined') return null;
  var bones = _boneMap(f);
  var names = Object.keys(bones);
  var isChainBone = function(nm){ return /^Hair_b/.test(nm) || /^Ct_sim_/.test(nm); };
  var chains = [];
  /* Chain roots: chain bones whose parent is not a chain bone. */
  names.forEach(function(nm){
    if (!isChainBone(nm)) return;
    var b = bones[nm];
    var par = b.parent;
    if (par && par.name && isChainBone(par.name)) return;
    var chain = [b];
    var cur = b;
    var guard = 0;
    while (guard++ < 24){
      var next = null;
      if (cur.children) for (var i=0;i<cur.children.length;i++){
        var ch = cur.children[i];
        if (ch && ch.name && isChainBone(ch.name)){ next = ch; break; }
      }
      if (!next) break;
      chain.push(next); cur = next;
    }
    if (chain.length >= 2) chains.push(chain);
  });
  var sims = chains.map(function(chain){
    var joints = chain.map(function(bone, idx){
      var parent = idx === 0 ? bone.parent : chain[idx-1];
      var restLen = 0.05;
      try{
        if (idx === 0 && parent){ restLen = bone.position.length() || 0.05; }
        else if (idx > 0){ restLen = bone.position.length() || 0.05; }
      }catch(e){}
      var wp = new THREE.Vector3();
      try{ bone.getWorldPosition(wp); }catch(e){}
      return { bone: bone, parent: parent, restLen: restLen,
               pos: wp.clone(), prev: wp.clone() };
    });
    return { joints: joints };
  });
  /* Jiggle helpers: single-joint damped oscillators. */
  var jiggles = [];
  names.forEach(function(nm){
    if (!/^H_.*_Jig_/.test(nm)) return;
    var b = bones[nm];
    var rest = null;
    try{ rest = (b.userData && b.userData.restQuat) ? b.userData.restQuat.clone() : b.quaternion.clone(); }catch(e){}
    var pq = new THREE.Quaternion();
    try{ if (b.parent) b.parent.getWorldQuaternion(pq); }catch(e){}
    jiggles.push({ bone: b, rest: rest, off: new THREE.Vector3(), vel: new THREE.Vector3(),
                   prevParentQ: pq });
  });
  f._spring = { chains: sims, jiggles: jiggles, scannedAt: Date.now() };
  return f._spring;
}
function _aimBoneAt(bone, parentObj, targetWorld){
  /* Rotate `bone` (in its parent's space) so the bone->child direction
   * points at targetWorld. Uses the live child position as the current
   * direction; the tip joint (no child) is left to its parent. */
  if (!bone || !bone.children) return;
  var child = null;
  for (var i=0;i<bone.children.length;i++){
    var ch = bone.children[i];
    if (ch && (ch.isBone || ch.type === 'Bone')){ child = ch; break; }
  }
  if (!child) return;
  var bp = _tmpV1, cp = _tmpV2, tp = _tmpV3;
  try{
    bone.getWorldPosition(bp);
    child.getWorldPosition(cp);
    tp.copy(targetWorld);
  }catch(e){ return; }
  var cur = cp.sub(bp);
  var tgt = tp.sub(bp);
  if (cur.lengthSq() < 1e-12 || tgt.lengthSq() < 1e-12) return;
  cur.normalize(); tgt.normalize();
  if (cur.dot(tgt) > 0.9999) return;
  var dq = _tmpQ1.setFromUnitVectors(cur, tgt);
  var pq = _tmpQ2;
  try{
    if (parentObj) parentObj.getWorldQuaternion(pq); else pq.identity();
  }catch(e){ pq.identity(); }
  /* delta in parent space: q = P^-1 * dq * P */
  _tmpQ3.copy(pq).invert().multiply(dq).multiply(pq);
  bone.quaternion.premultiply(_tmpQ3);
  try{ bone.updateWorldMatrix(true, false); }catch(e){}
}
function updateSpring(f, dt){
  if (!SPRING.enabled || !f || !f.model || typeof THREE === 'undefined') return;
  if (!f._spring) scanSpring(f);
  var S = f._spring;
  if (!S || (!S.chains.length && !S.jiggles.length)) return;
  if (!_tmps()) return;
  dt = _clamp(dt, 0.001, 0.05);
  var g = SPRING.gravity, damp = SPRING.damping;
  /* --- chains (Verlet + aim) --- */
  for (var ci=0; ci<S.chains.length; ci++){
    var joints = S.chains[ci].joints;
    /* Root joint follows its parent bone exactly (pinned). */
    for (var ji=0; ji<joints.length; ji++){
      var J = joints[ji];
      if (ji === 0){
        try{ J.bone.getWorldPosition(J.pos); J.prev.copy(J.pos); }catch(e){}
        continue;
      }
      /* Anchor to the parent joint's SIMULATED position (not its bone
       * position): the bone only converges to the sim via the aim step
       * below, so anchoring to the bone would stretch the chain. */
      var pv = joints[ji-1].pos;
      var vx = (J.pos.x - J.prev.x) * damp;
      var vy = (J.pos.y - J.prev.y) * damp;
      var vz = (J.pos.z - J.prev.z) * damp;
      J.prev.copy(J.pos);
      J.pos.x += vx; J.pos.y += vy - g * dt * dt; J.pos.z += vz;
      var dx = J.pos.x - pv.x, dy = J.pos.y - pv.y, dz = J.pos.z - pv.z;
      var d = Math.sqrt(dx*dx + dy*dy + dz*dz) || 1e-6;
      var s = J.restLen / d;
      J.pos.set(pv.x + dx*s, pv.y + dy*s, pv.z + dz*s);
    }
    /* Aim each bone (except the tip) at its simulated child position. */
    for (var aj=0; aj<joints.length-1; aj++){
      _aimBoneAt(joints[aj].bone, joints[aj].parent, joints[aj+1].pos);
    }
  }
  /* --- jiggle helpers (damped oscillator on rotation) --- */
  for (var gi=0; gi<S.jiggles.length; gi++){
    var G = S.jiggles[gi];
    if (!G.bone || !G.rest) continue;
    var parent = G.bone.parent;
    if (!parent) continue;
    var pq = _tmpQ1;
    try{ parent.getWorldQuaternion(pq); }catch(e){ continue; }
    /* Parent angular velocity from this frame's quat delta. */
    var dq = _tmpQ2.copy(G.prevParentQ).invert().multiply(pq);
    G.prevParentQ.copy(pq);
    var ang = 2 * Math.acos(_clamp(Math.abs(dq.w), -1, 1));
    var axis = _tmpV1.set(dq.x, dq.y, dq.z);
    if (axis.lengthSq() < 1e-12 || ang < 1e-6){
      /* No drive: spring relaxes to rest. */
      G.vel.addScaledVector(G.off, -90 * dt);
      G.vel.multiplyScalar(Math.max(0, 1 - 8 * dt));
      G.off.addScaledVector(G.vel, dt);
    } else {
      axis.normalize();
      if (dq.w < 0) axis.negate();
      var w = ang / Math.max(dt, 1e-3); /* rad/s */
      /* Drive the oscillator with the parent's angular velocity. */
      var drive = SPRING.jiggleDrive * 0.02;
      G.vel.x += axis.x * w * drive; G.vel.y += axis.y * w * drive; G.vel.z += axis.z * w * drive;
      G.vel.addScaledVector(G.off, -90 * dt);
      G.vel.multiplyScalar(Math.max(0, 1 - 8 * dt));
      G.off.addScaledVector(G.vel, dt);
    }
    if (G.off.length() > SPRING.jiggleMax) G.off.setLength(SPRING.jiggleMax);
    var m = G.off.length();
    if (m < 1e-6){ try{ G.bone.quaternion.copy(G.rest); }catch(e){} continue; }
    var rq = _tmpQ3.setFromAxisAngle(_tmpV2.copy(G.off).normalize(), m);
    try{ G.bone.quaternion.copy(G.rest).multiply(rq); }catch(e){}
  }
}

/* ================================================= (3) TWIST-HELPER DRIVER */
var TWIST = { enabled: true };
function scanTwist(f){
  if (!f || !f.model || typeof THREE === 'undefined') return null;
  var bones = _boneMap(f);
  var targets = [];
  Object.keys(bones).forEach(function(nm){
    if (!/_tw\d*$/.test(nm)) return;
    var bone = bones[nm];
    var parent = bone.parent;
    if (!parent || !parent.name) return;
    /* Limb child: the first J_* child of the parent that continues the limb. */
    var child = null;
    if (parent.children) for (var i=0;i<parent.children.length;i++){
      var ch = parent.children[i];
      if (ch && ch.name && /^J_/.test(ch.name) && !/^J_(Cam|Dock|Opponent|FootIK|anim_origin)/.test(ch.name)){ child = ch; break; }
    }
    if (!child) return;
    var frac = 0.5;
    var mm = nm.match(/_tw(\d+)$/);
    if (mm){ var n = parseInt(mm[1], 10); frac = (n === 1) ? 1/3 : (n === 2) ? 2/3 : 0.5; }
    var rest = null;
    try{ rest = (bone.userData && bone.userData.restQuat) ? bone.userData.restQuat.clone() : bone.quaternion.clone(); }catch(e){}
    /* BIND-RELATIVE TWIST (2026-12-06, Claude engine lane). On the 2K26 template the wrist's BIND rotation
     * already carries a 90 deg roll about the forearm axis (J_Wrist_L rotation [-0.707,0,0,0.707]), so
     * reading the child's raw rotation took that built-in roll for a real twist and wrung
     * H_Elbow_*_tw01 / tw02 by 30 / 60 deg with the arm at rest, every frame, on every 2K body.
     * MEASURED off the GLB node TRS: rest twist -90 (left) / +90 (right) on all four forearm helpers of
     * Locomotive, Cody Rhodes and CM Punk; H_Neck_tw 0. Only the twist the child has gained SINCE BIND
     * drives the helper now. window.TWIST_REST_RELATIVE = false restores the old reading. */
    var bindRelInv = _twBindRelInv(f.model, parent, child);
    targets.push({ bone: bone, parent: parent, child: child, frac: frac, rest: rest, name: nm, bindRelInv: bindRelInv });
  });
  f._twist = { targets: targets, scannedAt: Date.now() };
  return f._twist;
}
/* child-relative-to-parent rotation at BIND, inverted, read from the skeleton's inverse bind matrices
 * (exact whatever pose the body is in when it is first scanned); the engine's stored rest is the fallback */
function _twBindWorld(model, bone){
  var M = null;
  try{ model.traverse(function(o){ if (M || !o.isSkinnedMesh || !o.skeleton) return;
    var i = o.skeleton.bones.indexOf(bone); if (i >= 0 && o.skeleton.boneInverses[i]) M = o.skeleton.boneInverses[i].clone().invert(); }); }catch(e){}
  return M;
}
function _twBindRelInv(model, parent, child){
  try{
    var Mp = _twBindWorld(model, parent), Mc = _twBindWorld(model, child);
    if (Mp && Mc){ var q = new THREE.Quaternion(); Mp.invert().multiply(Mc).decompose(new THREE.Vector3(), q, new THREE.Vector3()); return q.invert(); }
    var r = child.userData && child.userData.restQuat;
    return r ? r.clone().invert() : null;
  }catch(e){ return null; }
}
function updateTwist(f){
  if (!TWIST.enabled || !f || !f.model || typeof THREE === 'undefined') return;
  if (!f._twist) scanTwist(f);
  var T = f._twist;
  if (!T || !T.targets.length) return;
  if (!_tmps()) return;
  for (var i=0;i<T.targets.length;i++){
    var t = T.targets[i];
    var qP = _tmpQ1, qC = _tmpQ2;
    try{
      t.parent.getWorldQuaternion(qP);
      t.child.getWorldQuaternion(qC);
    }catch(e){ continue; }
    /* Relative rotation of child wrt parent (parent space). */
    var qRel = _tmpQ3.copy(qP).invert().multiply(qC);
    var relBind = !!(t.bindRelInv && window.TWIST_REST_RELATIVE !== false);
    if (relBind) qRel.multiply(t.bindRelInv);   /* only the rotation gained since bind, still in parent space */
    /* Segment axis in parent space: parent -> child direction. */
    var axis = _tmpV1;
    try{
      t.child.getWorldPosition(_tmpV2);
      t.parent.worldToLocal(_tmpV2);
      axis.copy(_tmpV2);
    }catch(e){ continue; }
    if (axis.lengthSq() < 1e-12) continue;
    axis.normalize();
    /* Swing-twist decomposition: twist = projection of qRel onto the axis. */
    var dot = axis.x * qRel.x + axis.y * qRel.y + axis.z * qRel.z;
    var tx = axis.x * dot, ty = axis.y * dot, tz = axis.z * dot, tw = qRel.w;
    var n = Math.sqrt(tx*tx + ty*ty + tz*tz + tw*tw);
    if (n < 1e-6) continue;
    tw /= n;
    var angle = 2 * Math.acos(_clamp(Math.abs(tw), -1, 1));
    if (dot < 0) angle = -angle;
    if (Math.abs(angle) < 1e-4){ /* no twist: hold rest */
      try{ if (t.rest) t.bone.quaternion.copy(t.rest); }catch(e){}
      continue;
    }
    var applied = angle * t.frac;
    /* the axis is in PARENT space; the helper turns in its own rest frame, so express it there */
    var ax = axis; if (relBind && t.rest) ax = _tmpV2.copy(axis).applyQuaternion(_tmpQ1.copy(t.rest).invert()).normalize();
    var rq = new THREE.Quaternion().setFromAxisAngle(ax, applied);
    try{
      if (t.rest) t.bone.quaternion.copy(t.rest).multiply(rq);
      else t.bone.quaternion.copy(rq);
    }catch(e){}
  }
}

/* ============================================================== per-frame */
function postPose(f, dt){
  if (!f || !f.model) return;
  try{ updateSpring(f, dt); }catch(e){}
  try{ updateTwist(f); }catch(e){}
}

/* Frame stamp + watchdog: the engine has retry-loop hooks (LIFTPHYS, EXERT
 * Phase 7) that wrap Fighter.prototype.update at RUNTIME, after this brick
 * runs — the outermost function then lacks __attireWrapped (a false
 * negative; our wrapper is still in the chain below them). Worse, a future
 * hook could replace update WITHOUT chaining, dropping postPose entirely.
 * The _loopStep wrapper (and the rAF fallback) run every frame after
 * f.update, so they re-run postPose for any fighter the update wrapper
 * missed this frame. The stamp makes the fallback run at most once per
 * fighter per frame, so spring/twist are never double-applied. */
var _frameId = 0;
function _watchdogPostPose(dt){
  var fs = _fighters();
  for (var i=0;i<fs.length;i++){
    var f = fs[i];
    if (!f || !f.model) continue;
    if (f._attirePostPoseFrame === _frameId) continue;
    try{ if (!f._attire) scanFighter(f); }catch(e){}
    try{ postPose(f, dt); }catch(e){}
    try{ f._attirePostPoseFrame = _frameId; }catch(e){}
  }
}
function scanFighter(f){
  if (!f || !f.model) return null;
  try{ scanAttire(f); }catch(e){}
  try{ scanSpring(f); }catch(e){}
  try{ scanTwist(f); }catch(e){}
  _refreshGearButton();
  return f._attire || null;
}

/* ================================================================== hooks */
function installHooks(){
  /* (a) Post-pose pass: wrap Fighter.prototype.update. The retarget writes
   * bones inside update; this runs after it, before the frame renders. */
  try{
    if (typeof Fighter !== 'undefined' && Fighter && Fighter.prototype &&
        Fighter.prototype.update && !Fighter.prototype.update.__attireWrapped){
      var _origUpdate = Fighter.prototype.update;
      var wrapped = function(dt){
        var r = _origUpdate.call(this, dt);
        try{ postPose(this, dt); }catch(e){}
        try{ this._attirePostPoseFrame = _frameId; }catch(e){}
        return r;
      };
      wrapped.__attireWrapped = true;
      Fighter.prototype.update = wrapped;
    }
  }catch(e){ _warn('[BANNON_ATTIRE] Fighter.update wrap failed', e); }
  /* (b) Bind-time scan: wrap _bindFighterGltf. */
  try{
    if (typeof _bindFighterGltf !== 'undefined' && _bindFighterGltf && !_bindFighterGltf.__attireWrapped){
      var _origBind = _bindFighterGltf;
      var wrappedBind = function(side, url, name, gltf, reqFighter, reqId){
        var r = _origBind.apply(this, arguments);
        try{
          var fs = _fighters();
          for (var i=0;i<fs.length;i++){
            var f = fs[i];
            if (f && f.model && !f._attire) scanFighter(f);
          }
        }catch(e){}
        return r;
      };
      wrappedBind.__attireWrapped = true;
      _bindFighterGltf = wrappedBind;
    }
  }catch(e){ _warn('[BANNON_ATTIRE] _bindFighterGltf wrap failed', e); }
  /* (c) Prop physics + GEAR visibility: wrap _loopStep. */
  try{
    if (typeof _loopStep !== 'undefined' && _loopStep && !_loopStep.__attireWrapped){
      var _origLoop = _loopStep;
      var wrappedLoop = function(now, dt, _render){
        _frameId++;
        var r = _origLoop.apply(this, arguments);
        try{ _updateProps(typeof dt === 'number' ? dt : 0.016); }catch(e){}
        try{ _refreshGearButton(); }catch(e){}
        try{ _watchdogPostPose(typeof dt === 'number' ? dt : 0.016); }catch(e){}
        return r;
      };
      wrappedLoop.__attireWrapped = true;
      _loopStep = wrappedLoop;
    } else if (typeof requestAnimationFrame !== 'undefined' && !window.__attireRaf){
      /* Fallback if _loopStep is not wrappable in this build. */
      window.__attireRaf = true;
      var last = performance.now();
      (function rafLoop(){
        requestAnimationFrame(rafLoop);
        var now = performance.now();
        var d = (now - last) / 1000; last = now;
        _frameId++;
        try{ _updateProps(d); }catch(e){}
        try{ _watchdogPostPose(d); }catch(e){}
      })();
    }
  }catch(e){ _warn('[BANNON_ATTIRE] _loopStep wrap failed', e); }
  /* (d) Key G removes the player's gear. */
  try{
    if (!window.__attireKey){
      window.__attireKey = true;
      window.addEventListener('keydown', function(e){
        try{
          if (!e || (e.key !== 'g' && e.key !== 'G')) return;
          if (/input|textarea/i.test((e.target && e.target.tagName) || '')) return;
          if (!_inFight()) return;
          var r = tryCharacterAction(_player());
          _log('[BANNON_ATTIRE] key G ->', r && r.ok ? ('removed ' + (r.part || '')) : (r && r.reason));
        }catch(_){}
      });
    }
  }catch(e){}
  /* (e) Scan any fighters already bound (brick loaded late). */
  try{
    var fs = _fighters();
    for (var i=0;i<fs.length;i++) if (fs[i] && fs[i].model && !fs[i]._attire) scanFighter(fs[i]);
  }catch(e){}
  try{ _refreshGearButton(); }catch(e){}
}

/* =================================================================== API */
window.BANNON_ATTIRE = {
  version: VERSION,
  scan: scanFighter, scanFighter: scanFighter,
  listParts: listParts,
  remove: removeAttire, removeAttire: removeAttire,
  restore: restoreAttire, restoreAttire: restoreAttire,
  tryCharacterAction: tryCharacterAction,
  onCharacterAction: tryCharacterAction,
  registerAction: function(charKey, fn){ _customActions[String(charKey).toUpperCase()] = fn; },
  registry: REGISTRY,
  props: function(){ return _props.map(function(p){ return { part: p.partId, rest: p.rest,
    x: +p.group.position.x.toFixed(2), y: +p.group.position.y.toFixed(2), z: +p.group.position.z.toFixed(2) }; }); },
  status: function(){
    var fs = _fighters().map(function(f){
      var st = { key: _charKey(f), model: !!f.model };
      if (f._attire) st.parts = listParts(f);
      if (f._spring) st.spring = { chains: f._spring.chains.length, jiggles: f._spring.jiggles.length };
      if (f._twist) st.twist = f._twist.targets.map(function(t){ return t.name; });
      return st;
    });
    return { version: VERSION, fighters: fs,
             springEnabled: SPRING.enabled, twistEnabled: TWIST.enabled,
             props: _props.length };
  }
};
window.BANNON_SPRING = { version: VERSION, enabled: true,
  scan: scanSpring, update: updateSpring,
  setEnabled: function(v){ SPRING.enabled = !!v; window.BANNON_SPRING.enabled = !!v; },
  config: SPRING };
window.BANNON_TWIST = { version: VERSION, enabled: true,
  scan: scanTwist, update: updateTwist,
  setEnabled: function(v){ TWIST.enabled = !!v; window.BANNON_TWIST.enabled = !!v; } };

try{ installHooks(); }catch(e){ _warn('[BANNON_ATTIRE] install failed', e); }
try{
  if (document.readyState === 'loading')
    document.addEventListener('DOMContentLoaded', function(){ try{ installHooks(); }catch(e){} });
  else setTimeout(function(){ try{ installHooks(); }catch(e){} }, 500);
}catch(e){}
try{ _log('%c[BANNON_ATTIRE] live v' + VERSION + ' — removable attire + spring-bone + twist driver (BANNON_ATTIRE.status())', 'color:#ff7a1a'); }catch(e){}
})();
