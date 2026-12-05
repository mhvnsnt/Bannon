// ps6-proof.js — drives the PS-6 hair-chain proof in the browser.
//
// Fork of ps3-proof.js (same renderer, boot, pose, skin-report and
// mesh-bounds machinery — the ps3* functions are intact, so the PS-2/PS-3
// hair regression still runs through this page) plus the PS-6 additions:
//   window.ps6ChainReport()         — skeleton + chain state after a swap
//   window.ps6BendChain(b,a,r)      — rotate a chain bone, re-render
//   window.ps6Unbend()              — restore bent chain bones
//   window.ps6HairBend(b,a,r)       — numeric bend proof (skinned-vert
//                                     displacement before/after the bend)
//   window.ps6ProbeBend(bones,a,r)  — rank candidate bones by displacement
//   window.ps6SwapHairChain(donor)  — BODY_MORPHS swapHair + _psChain info
//   window.ps6HairMeshes()          — M_Hair mesh census (re-swap check)
// Cameras 'hair-side' / 'hair-back' frame the head from the side/back,
// where long hair hangs.
//
// Cases: (A) Melissa M_Hair (Chyna-class chain, ~190 bones) -> Albert
// (chain-less 175-joint target): chain copied, hair bends. (B) Melissa
// -> Astrid (same-named chain): no copy. (C) Pablo v2 bob (100% J_Head)
// -> Albert: J_Head fallback, no copy. (D) Melissa then Bret onto
// Albert: first chain removed, no stacking, one M_Hair.
(function () {
  'use strict';
  var W = 640, H = 800;

  window.__ps3 = { ready: false, error: null, results: {}, log: [] };
  function log(msg) {
    window.__ps3.log.push(msg);
    try { console.log('[ps3] ' + msg); } catch (e) {}
    var hud = document.getElementById('hud');
    if (hud) hud.textContent = 'PS-3 proof — ' + msg;
  }

  var renderer = new THREE.WebGLRenderer({ antialias: true, preserveDrawingBuffer: true });
  renderer.setSize(W, H);
  renderer.setPixelRatio(1);
  renderer.outputEncoding = THREE.sRGBEncoding;
  document.getElementById('app').appendChild(renderer.domElement);

  var scene = new THREE.Scene();
  scene.background = new THREE.Color(0x22222a);
  var camera = new THREE.PerspectiveCamera(40, W / H, 0.05, 100);

  scene.add(new THREE.HemisphereLight(0xffffff, 0x444455, 0.95));
  var key = new THREE.DirectionalLight(0xffffff, 0.95);
  key.position.set(2, 4, 4);
  scene.add(key);
  var fill = new THREE.DirectionalLight(0x99aaff, 0.35);
  fill.position.set(-3, 2, -2);
  scene.add(fill);

  var fighter = null;
  var modelBox = null;
  var FACING = new THREE.Vector3(0, 0, 1);
  var lastAttached = []; // donor mesh objects from the last swap

  function meshByName(name, includeHidden) {
    var found = null;
    if (!fighter) return null;
    fighter.model.traverse(function (o) {
      if (!found && o.isMesh && o.name === name && (includeHidden || o.visible !== false)) found = o;
    });
    return found;
  }
  function boneByName(name) {
    var found = null;
    if (!fighter) return null;
    fighter.model.traverse(function (o) { if (!found && o.isBone && o.name === name) found = o; });
    return found;
  }
  function meshCenter(name) {
    var m = meshByName(name);
    if (!m) return null;
    return new THREE.Box3().setFromObject(m).getCenter(new THREE.Vector3());
  }
  function render() { renderer.render(scene, camera); }

  function setCamera(name) {
    if (!modelBox) return;
    var c = modelBox.getCenter(new THREE.Vector3());
    var size = modelBox.getSize(new THREE.Vector3());
    var target = c.clone(), pos = c.clone();
    if (name === 'full') {
      target.set(c.x, c.y, c.z);
      pos.set(c.x, c.y + 0.05, c.z + Math.max(size.y * 1.75, 3.2));
    } else if (name === 'head') {
      var hc = meshCenter('M_Head') || new THREE.Vector3(c.x, c.y + size.y * 0.42, c.z);
      target.copy(hc);
      pos.copy(hc).addScaledVector(FACING, 1.0).add(new THREE.Vector3(0, 0.05, 0));
    } else if (name === 'hair-side' || name === 'hair-back') {
      // PS-6: frame the head from the side / back, where long hair
      // hangs — the front 'head' camera hides the bend behind the skull.
      var hc2 = meshCenter('M_Head') || new THREE.Vector3(c.x, c.y + size.y * 0.42, c.z);
      target.copy(hc2).add(new THREE.Vector3(0, -0.10, 0));
      var dir = name === 'hair-side' ? new THREE.Vector3(1, 0, 0.35) : new THREE.Vector3(0.25, 0, -1);
      pos.copy(target).addScaledVector(dir.normalize(), 1.15).add(new THREE.Vector3(0, 0.02, 0));
    } else if (name && name.indexOf('part:') === 0) {
      var mn = name.slice(5);
      var m = meshByName(mn);
      if (!m) { setCamera('full'); return; }
      var box = new THREE.Box3().setFromObject(m);
      var cc = box.getCenter(new THREE.Vector3());
      var sz = box.getSize(new THREE.Vector3());
      var dist = Math.max(sz.x, sz.y, sz.z) * 2.4 + 0.35;
      target.copy(cc);
      pos.copy(cc).addScaledVector(FACING, dist).add(new THREE.Vector3(0, 0.03, 0));
    } else {
      setCamera('full'); return;
    }
    camera.position.copy(pos);
    camera.lookAt(target);
    render();
  }
  window.ps3Camera = setCamera;

  // ---- pose ----
  // Modest proof pose on the canonical skeleton: head turn, arms raised,
  // elbows bent, one knee bent, slight spine lean. Every swapped part
  // region moves (head / arms / legs / torso). Original rotations are
  // saved and restored, so bind shots stay bind.
  var POSE = [
    ['J_Neck', 'y', 0.30],
    ['J_Shoulder_L', 'z', 0.45],
    ['J_Shoulder_R', 'z', -0.45],
    ['J_Elbow_L', 'x', 0.55],
    ['J_Elbow_R', 'x', 0.55],
    ['J_Knee_L', 'x', 0.60],
    ['J_Knee_R', 'x', 0.15],
    ['J_Spine1', 'x', 0.08],
  ];
  var savedRot = null;
  window.ps3Pose = function (on) {
    if (!fighter) return { ok: false, reason: 'no-fighter' };
    if (on) {
      savedRot = {};
      POSE.forEach(function (p) {
        var b = boneByName(p[0]);
        if (!b) return;
        savedRot[p[0]] = { x: b.rotation.x, y: b.rotation.y, z: b.rotation.z };
        b.rotation[p[1]] = b.rotation[p[1]] + p[2];
      });
    } else if (savedRot) {
      Object.keys(savedRot).forEach(function (n) {
        var b = boneByName(n);
        if (!b) return;
        b.rotation.x = savedRot[n].x;
        b.rotation.y = savedRot[n].y;
        b.rotation.z = savedRot[n].z;
      });
      savedRot = null;
    }
    fighter.model.updateMatrixWorld(true, true);
    render();
    return { ok: true, posed: !!on };
  };

  // ---- skin report ----
  // For each currently-attached donor mesh: the JOINTS_0 array type, the
  // max joint index, and how many entries sit at >= 256 (the Uint16 case).
  function skinReportFor(mesh) {
    var si = mesh.geometry && mesh.geometry.attributes && mesh.geometry.attributes.skinIndex;
    if (!si) return { name: mesh.name, skinIndex: null };
    var arr = si.array, max = 0, ge256 = 0;
    for (var i = 0; i < arr.length; i++) {
      if (arr[i] > max) max = arr[i];
      if (arr[i] >= 256) ge256++;
    }
    return { name: mesh.name,
      arrayType: arr.constructor.name, maxIndex: max, countGe256: ge256,
      entries: arr.length };
  }
  window.ps3SkinReport = function () {
    return lastAttached.map(skinReportFor);
  };

  // ---- PS-3 diagnostic: bind vs skinned bounds of the attached donor
  // meshes. bind = the POSITION attribute after _fitTo/_pushOutOfBody
  // (what the fit produced); skinned = the same verts run through the
  // target skeleton's bind-pose bone matrices (what the renderer
  // actually draws). If bind is right and skinned is wrong, the defect
  // is the skeleton/IBM mismatch, not the fit.
  window.ps3MeshBounds = function () {
    return lastAttached.map(function (mesh) {
      var pos = mesh.geometry.attributes.position;
      var ji = mesh.geometry.attributes.skinIndex;
      var w = mesh.geometry.attributes.skinWeight;
      var bind = { min: [1e9, 1e9, 1e9], max: [-1e9, -1e9, -1e9] };
      var sk = { min: [1e9, 1e9, 1e9], max: [-1e9, -1e9, -1e9] };
      var v = new THREE.Vector3();
      var sv = new THREE.Vector3();
      var tmp = new THREE.Vector3();
      var bones = mesh.skeleton ? mesh.skeleton.bones : [];
      var inv = mesh.skeleton ? mesh.skeleton.boneInverses : [];
      var m = new THREE.Matrix4();
      mesh.updateWorldMatrix(true, false);
      var pa = pos.array, ja = ji ? ji.array : null, wa = w ? w.array : null;
      for (var i = 0; i < pos.count; i++) {
        // Direct array access: BufferAttribute.getComponent does not
        // exist in three r128.
        v.set(pa[i * 3], pa[i * 3 + 1], pa[i * 3 + 2]);
        for (var a = 0; a < 3; a++) {
          if (v.getComponent(a) < bind.min[a]) bind.min[a] = v.getComponent(a);
          if (v.getComponent(a) > bind.max[a]) bind.max[a] = v.getComponent(a);
        }
        sv.set(0, 0, 0);
        if (ja && wa && bones.length) {
          for (var k = 0; k < 4; k++) {
            var wk = wa[i * 4 + k];
            if (!wk) continue;
            var bi = ja[i * 4 + k];
            var bone = bones[bi];
            if (!bone || !inv[bi]) continue;
            m.multiplyMatrices(bone.matrixWorld, inv[bi]);
            tmp.copy(v).applyMatrix4(m);
            sv.addScaledVector(tmp, wk);
          }
          // Mesh world transform (the model root is at the origin, but
          // apply it for correctness).
          sv.applyMatrix4(mesh.matrixWorld);
        } else {
          sv.copy(v).applyMatrix4(mesh.matrixWorld);
        }
        for (var b = 0; b < 3; b++) {
          if (sv.getComponent(b) < sk.min[b]) sk.min[b] = sv.getComponent(b);
          if (sv.getComponent(b) > sk.max[b]) sk.max[b] = sv.getComponent(b);
        }
      }
      function r3(o) { return o.map(function (x) { return Math.round(x * 1000) / 1000; }); }
      return { name: mesh.name, verts: pos.count,
        bindMin: r3(bind.min), bindMax: r3(bind.max),
        skinnedMin: r3(sk.min), skinnedMax: r3(sk.max) };
    });
  };

  // ---- PS-3 diagnostic 2: what Box3 does _fitTo see? Loads a donor
  // GLB, finds its M_Head/M_Body, and reports the Box3 bounds (the
  // _fitTo inputs) alongside the raw geometry bounds and matrixWorld.
  window.ps3HeadBoxes = function (donorUrl) {
    return new Promise(function (resolve) {
      new THREE.GLTFLoader().load(donorUrl, function (gltf) {
        try {
          var out = {};
          var dh = null, db = null, th = null, tb = null;
          gltf.scene.traverse(function (o) {
            if (!o.isMesh) return;
            if (o.name === 'M_Head' && !dh) dh = o;
            if (o.name === 'M_Body' && !db) db = o;
          });
          fighter.model.traverse(function (o) {
            if (!o.isMesh) return;
            if (o.name === 'M_Head' && !th) th = o;
            if (o.name === 'M_Body' && !tb) tb = o;
          });
          function rep(name, mesh) {
            if (!mesh) return null;
            var b = new THREE.Box3().setFromObject(mesh);
            var g = mesh.geometry.boundingBox;
            var mw = mesh.matrixWorld.elements;
            return { name: name,
              box3min: [b.min.x, b.min.y, b.min.z].map(function (x) { return Math.round(x * 1000) / 1000; }),
              box3max: [b.max.x, b.max.y, b.max.z].map(function (x) { return Math.round(x * 1000) / 1000; }),
              geoMin: g ? [g.min.x, g.min.y, g.min.z].map(function (x) { return Math.round(x * 1000) / 1000; }) : null,
              geoMax: g ? [g.max.x, g.max.y, g.max.z].map(function (x) { return Math.round(x * 1000) / 1000; }) : null,
              mwScale: [mw[0], mw[5], mw[10]].map(function (x) { return Math.round(x * 1000) / 1000; }),
              mwPos: [mw[12], mw[13], mw[14]].map(function (x) { return Math.round(x * 1000) / 1000; }) };
          }
          out.donorHead = rep('donorHead', dh);
          out.donorBody = rep('donorBody', db);
          out.targetHead = rep('targetHead', th);
          out.targetBody = rep('targetBody', tb);
          resolve(out);
        } catch (e) {
          resolve({ error: String(e && e.message || e) });
        }
      }, undefined, function (e) { resolve({ error: 'load-failed ' + String(e && e.message || e) }); });
    });
  };

  // ---- PS-3 re-proof helper: hide one of the fighter's own meshes
  // (e.g. the singlet, so a swapped top/jacket/underwear shows fully
  // instead of being buried under it; the creator lets the user remove
  // garments, so this is a legitimate proof setup, not a cheat).
  window.ps3HideMesh = function (name) {
    var found = false;
    fighter.model.traverse(function (o) {
      if (o.isMesh && o.name === name) { o.visible = false; found = true; }
    });
    return { ok: found, mesh: name };
  };

  // ---- PS-3 morph helpers ----
  // List every mesh carrying morph targets, with its dictionary.
  window.ps3MorphTargets = function () {
    var out = [];
    if (!fighter) return out;
    fighter.model.traverse(function (o) {
      if (o.isMesh && o.morphTargetDictionary) {
        out.push({ mesh: o.name, targets: Object.keys(o.morphTargetDictionary),
          influences: (o.morphTargetInfluences || []).slice() });
      }
    });
    return out;
  };
  // Set one morph target's influence on EVERY mesh carrying it (the
  // Tensai blend lives on 6 meshes; the body is the fit reference but
  // the render must morph coherently).
  window.ps3SetMorphAll = function (targetName, weight) {
    var set = [];
    if (!fighter) return { ok: false, reason: 'no-fighter' };
    fighter.model.traverse(function (o) {
      if (!o.isMesh || !o.morphTargetDictionary) return;
      var idx = o.morphTargetDictionary[targetName];
      if (idx === undefined) return;
      o.morphTargetInfluences[idx] = weight;
      set.push(o.name);
    });
    fighter.model.updateMatrixWorld(true, true);
    render();
    return { ok: set.length > 0, target: targetName, weight: weight, meshes: set };
  };
  // Set one morph target on one mesh.
  window.ps3SetMorph = function (meshName, targetName, weight) {
    var m = meshByName(meshName, true);
    if (!m || !m.morphTargetDictionary) return { ok: false, reason: 'no-such-morph' };
    var idx = m.morphTargetDictionary[targetName];
    if (idx === undefined) return { ok: false, reason: 'no-such-target' };
    m.morphTargetInfluences[idx] = weight;
    render();
    return { ok: true, mesh: meshName, target: targetName, weight: weight };
  };
  // M_Body TRUE base bounds (manual min/max over the positions
  // attribute — Box3.setFromObject unions the morph extremes at FULL
  // weight regardless of the live influence, so it is reported
  // separately as box3Min/box3Max to document the quirk) vs the
  // CPU-evaluated morphed bounds (the _fitTo input, via the brick's
  // own _morphedPositions) + live influences.
  window.ps3BodyBounds = function () {
    var m = meshByName('M_Body', true);
    if (!m) return { ok: false, reason: 'no-body' };
    var b = new THREE.Box3().setFromObject(m);
    function r3(v) { return [v.x, v.y, v.z].map(function (x) { return Math.round(x * 1000) / 1000; }); }
    var pos = m.geometry.attributes.position;
    var bmn = [1e9, 1e9, 1e9], bmx = [-1e9, -1e9, -1e9];
    for (var bi = 0; bi < pos.count; bi++) {
      var bx = pos.getX(bi), by = pos.getY(bi), bz = pos.getZ(bi);
      if (bx < bmn[0]) bmn[0] = bx; if (bx > bmx[0]) bmx[0] = bx;
      if (by < bmn[1]) bmn[1] = by; if (by > bmx[1]) bmx[1] = by;
      if (bz < bmn[2]) bmn[2] = bz; if (bz > bmx[2]) bmx[2] = bz;
    }
    var rnd = function (v) { return Math.round(v * 1000) / 1000; };
    var out = { ok: true,
      baseMin: bmn.map(rnd), baseMax: bmx.map(rnd),
      box3Min: r3(b.min), box3Max: r3(b.max),
      influences: (m.morphTargetInfluences || []).slice(),
      dict: m.morphTargetDictionary ? Object.keys(m.morphTargetDictionary) : [] };
    var mp = null;
    try { mp = BANNON_CUSTOMIZE._morphedPositions(m); } catch (e) {}
    if (mp) {
      var mn = [1e9, 1e9, 1e9], mx = [-1e9, -1e9, -1e9];
      for (var i = 0; i < mp.count; i++) {
        var x = mp.getX(i), y = mp.getY(i), z = mp.getZ(i);
        if (x < mn[0]) mn[0] = x; if (x > mx[0]) mx[0] = x;
        if (y < mn[1]) mn[1] = y; if (y > mx[1]) mx[1] = y;
        if (z < mn[2]) mn[2] = z; if (z > mx[2]) mx[2] = z;
      }
      out.morphedMin = mn.map(function (v) { return Math.round(v * 1000) / 1000; });
      out.morphedMax = mx.map(function (v) { return Math.round(v * 1000) / 1000; });
    } else {
      out.morphedMin = null; out.morphedMax = null;
    }
    return out;
  };
  // ---- PS-3 diagnostic: fitted limb pad vs morphed leg, station by
  // station. Replicates the brick's _pushOutOfLimb station logic
  // (axis=y, 12 stations, 0.15m cutoff, same-side filter) on the
  // POST-push pad and reports, per station, the leg ellipse the brick
  // computed, the leg's front surface, the pad's front surface, and
  // how many pad verts are still inside the leg ellipse (buried) and
  // by how much. Diagnoses a buried pad: capped pushes show as buried
  // verts needing >5cm total; a wrong profile shows as an ellipse
  // smaller than the leg's measured cross-section.
  window.ps3KneeDiag = function (padName) {
    var B = window.BANNON_CUSTOMIZE;
    var body = meshByName('M_Body', true);
    var pad = meshByName(padName || 'M_R_Kneepad', true);
    if (!body || !pad) return { ok: false, reason: 'no-mesh', body: !!body, pad: !!pad };
    var mp = null;
    try { mp = B._morphedPositions(body); } catch (e) {}
    var tpos = mp || body.geometry.attributes.position;
    var dpos = pad.geometry.attributes.position;
    // Anchor joint bind position (same resolution as _anchorLimb would
    // pick: J_Knee_R by name).
    var skel = body.skeleton, jp = null;
    if (skel && skel.bones) {
      for (var bi = 0; bi < skel.bones.length; bi++) {
        if (skel.bones[bi] && skel.bones[bi].name === 'J_Knee_R') {
          jp = B._jointBindPos(skel, bi); break;
        }
      }
    }
    var mn = [1e9, 1e9, 1e9], mx = [-1e9, -1e9, -1e9];
    for (var i = 0; i < dpos.count; i++) {
      var x = dpos.getX(i), y = dpos.getY(i), z = dpos.getZ(i);
      if (x < mn[0]) mn[0] = x; if (x > mx[0]) mx[0] = x;
      if (y < mn[1]) mn[1] = y; if (y > mx[1]) mx[1] = y;
      if (z < mn[2]) mn[2] = z; if (z > mx[2]) mx[2] = z;
    }
    var a0 = mn[1], a1 = mx[1], NS = 12;
    function stationOf(av) {
      return Math.min(NS - 1, Math.max(0, Math.floor((av - a0) / (a1 - a0) * NS)));
    }
    var stations = [];
    for (var s = 0; s < NS; s++) stations.push({ n: 0, sx: 0, sz: 0, minX: 1e9, maxX: -1e9, minZ: 1e9, maxZ: -1e9 });
    for (var t = 0; t < tpos.count; t++) {
      var ty = tpos.getY(t);
      if (ty < a0 || ty > a1) continue;
      var tx = tpos.getX(t), tz = tpos.getZ(t);
      if (jp) {
        var dx = tx - jp[0], dz = tz - jp[2];
        if (dx * dx + dz * dz > 0.15 * 0.15) continue;
        if ((tx < 0) !== (jp[0] < 0)) continue;
      }
      var st = stations[stationOf(ty)];
      st.n++; st.sx += tx; st.sz += tz;
      if (tx < st.minX) st.minX = tx; if (tx > st.maxX) st.maxX = tx;
      if (tz < st.minZ) st.minZ = tz; if (tz > st.maxZ) st.maxZ = tz;
    }
    var rnd = function (v) { return Math.round(v * 1000) / 1000; };
    var rows = [];
    // Pre-push capture (diag-knee.cjs monkey-patches _pushOutOfLimb
    // to stash the pad positions at entry): the total push a vert
    // needs is measured from its PRE-push radius, and the 5cm cap
    // applies to that total — so a vert that reaches the body surface
    // (maxNeed ~0 post-push) may still be capped short of the
    // GARMENT surface. Pre-push radii decide whether the cap binds.
    var pre = window.__prePush && window.__prePush[padName];
    for (var s2 = 0; s2 < NS; s2++) {
      var st2 = stations[s2];
      if (!st2.n) { rows.push({ s: s2, legN: 0 }); continue; }
      var cX = st2.sx / st2.n, cZ = st2.sz / st2.n;
      var rX = Math.max(st2.maxX - cX, cX - st2.minX);
      var rZ = Math.max(st2.maxZ - cZ, cZ - st2.minZ);
      // Garment expansion at this station: the furthest the target's
      // own M_Tights surface sits outside the body ellipse (radially).
      // Measured from the morphed tights with the same filters as the
      // brick's profile (axial range, 0.15m cutoff, same side).
      var tights = meshByName('M_Tights', true);
      var expansion = 0;
      if (tights) {
        var tp = null;
        try { tp = B._morphedPositions(tights); } catch (e) {}
        if (!tp) tp = tights.geometry.attributes.position;
        for (var tv = 0; tv < tp.count; tv++) {
          var tyy = tp.getY(tv);
          if (tyy < a0 || tyy > a1 || stationOf(tyy) !== s2) continue;
          var txx = tp.getX(tv), tzz = tp.getZ(tv);
          if (jp) {
            var tdx = txx - jp[0], tdz = tzz - jp[2];
            if (tdx * tdx + tdz * tdz > 0.15 * 0.15) continue;
            if ((txx < 0) !== (jp[0] < 0)) continue;
          }
          var tax = txx - cX, tbz = tzz - cZ;
          var tr = Math.sqrt(tax * tax + tbz * tbz);
          if (tr < 1e-9) continue;
          var tna = tax / tr, tnb = tbz / tr;
          var ter = 1 / Math.sqrt((tna * tna) / (rX * rX) + (tnb * tnb) / (rZ * rZ));
          if (tr - ter > expansion) expansion = tr - ter;
        }
      }
      // Pad verts in this station: front surface + buried count.
      var pn = 0, pzMax = -1e9, pzMin = 1e9, buried = 0, maxNeed = 0;
      var preR = { min: 1e9, need: 0, needG: 0, needGFront: 0 };
      for (var v = 0; v < dpos.count; v++) {
        var py = dpos.getY(v);
        if (stationOf(py) !== s2) continue;
        pn++;
        var px = dpos.getX(v), pz = dpos.getZ(v);
        if (pz > pzMax) pzMax = pz; if (pz < pzMin) pzMin = pz;
        var dax = px - cX, dbz = pz - cZ;
        var r = Math.sqrt(dax * dax + dbz * dbz);
        var na = r > 1e-9 ? dax / r : 0, nb = r > 1e-9 ? dbz / r : 1;
        var er = 1 / Math.sqrt((na * na) / (rX * rX) + (nb * nb) / (rZ * rZ));
        var target = er * 1.03 + 0.005;
        if (r < target) { buried++; if (target - r > maxNeed) maxNeed = target - r; }
        if (pre) {
          var qx = pre[v * 3] - cX, qz = pre[v * 3 + 2] - cZ;
          var qr = Math.sqrt(qx * qx + qz * qz);
          if (qr < preR.min) preR.min = qr;
          // Total push this vert needed, from its PRE-push radius, to
          // the body target and to the garment target (body + the
          // station's measured tights expansion, same 3%/5mm).
          var qna = qr > 1e-9 ? qx / qr : 0, qnb = qr > 1e-9 ? qz / qr : 1;
          var qer = 1 / Math.sqrt((qna * qna) / (rX * rX) + (qnb * qnb) / (rZ * rZ));
          var need = qer * 1.03 + 0.005 - qr;
          var needG = (qer + expansion) * 1.03 + 0.005 - qr;
          if (need > preR.need) preR.need = need;
          if (needG > preR.needG) preR.needG = needG;
          // Front-face verts only (pre-push direction within 60° of
          // +z, toward the camera): the visible face is what the cap
          // must clear; rim verts on the sides/back are hidden when
          // capped (Albert proves it).
          if (qr > 1e-9 && qz / qr > 0.5 && needG > preR.needGFront) preR.needGFront = needG;
        }
      }
      rows.push({ s: s2, y0: rnd(a0 + (a1 - a0) * s2 / NS), legN: st2.n,
        cX: rnd(cX), cZ: rnd(cZ), rX: rnd(rX), rZ: rnd(rZ),
        legZMax: rnd(st2.maxZ), legXMin: rnd(st2.minX), legXMax: rnd(st2.maxX),
        padN: pn, padZMax: pn ? rnd(pzMax) : null, padZMin: pn ? rnd(pzMin) : null,
        buried: buried, maxNeed: rnd(maxNeed),
        tightsExpansion: rnd(expansion),
        preMinR: preR.min === 1e9 ? null : rnd(preR.min),
        preMaxPush: rnd(Math.max(0, preR.need)),
        preMaxPushGarment: rnd(Math.max(0, preR.needG)),
        preMaxPushGarmentFront: rnd(Math.max(0, preR.needGFront)) });
    }
    return { ok: true, morphed: !!mp, jointPos: jp ? jp.map(rnd) : null,
      padMin: mn.map(rnd), padMax: mx.map(rnd), stations: rows };
  };
  // Re-run the stored customization (the _reapply path, invoked
  // directly: the proof page has no engine applyShapeMorphs wrap, so
  // the wrap itself can't fire here — but this is the exact code the
  // wrap calls, and it re-swaps every stored part against the CURRENT
  // target bounds). Re-collects lastAttached (the re-swap attaches
  // fresh donor meshes).
  window.ps3Reapply = function () {
    var st = BANNON_CUSTOMIZE.getCustomization(fighter);
    return BANNON_CUSTOMIZE.applyCustomization(fighter, st).then(function (r) {
      lastAttached = [];
      var parts = (st && st.parts) || {};
      Object.keys(parts).forEach(function (cat) {
        (parts[cat].meshes || []).forEach(function (n) {
          var m = meshByName(n);
          if (m) lastAttached.push(m);
        });
      });
      fighter.model.updateMatrixWorld(true, true);
      render();
      return { ok: !!(r && r.ok), result: r, attached: lastAttached.map(function (m) { return m.name; }) };
    });
  };
  // Swap onto a MORPHED target: reset (which never touches directly
  // set influences — reset only clears CUSTOMIZE-state blends), set
  // the morph, then setPart. The fit must read the morphed bounds.
  window.ps3RunSlotMorph = function (slot, donorUrl, targetName, weight) {
    lastAttached = [];
    try { BANNON_CUSTOMIZE.reset(fighter); } catch (e) {}
    fighter.model.updateMatrixWorld(true, true);
    var ms = window.ps3SetMorphAll(targetName, weight);
    return BANNON_CUSTOMIZE.setPart(fighter, slot, donorUrl).then(function (r) {
      if (r && r.ok && r.meshes) {
        r.meshes.forEach(function (n) {
          var m = meshByName(n);
          if (m) lastAttached.push(m);
        });
      }
      var skin = window.ps3SkinReport();
      fighter.model.updateMatrixWorld(true, true);
      render();
      var out = { ok: !!(r && r.ok), result: r, skin: skin, morph: ms };
      window.__ps3.results[slot] = out;
      log(slot + ' (morph ' + targetName + '@' + weight + '): ' + JSON.stringify(r));
      return out;
    });
  };
  // ---- PS-3 sculpt helper: apply a SCULPT preset with the REAL
  // BANNON_SCULPT module (extracted verbatim from the engine). shape
  // keys are the CONTROLS table (1.0-neutral multipliers: shoulders,
  // chest, arms...) plus BUILD 0..1 sliders (muscularity, bodyFat,
  // fem). Returns the sculpt stats + the new M_Body bounds.
  window.ps3Sculpt = function (shape) {
    if (!fighter) return { ok: false, reason: 'no-fighter' };
    if (!window.BANNON_SCULPT) return { ok: false, reason: 'no-sculpt-module' };
    fighter.shape = shape || {};
    var applied = window.BANNON_SCULPT.apply(fighter);
    fighter.model.updateMatrixWorld(true, true);
    render();
    var bb = window.ps3BodyBounds();
    return { ok: !!applied, stats: window.BANNON_SCULPT.stats(),
      bodyMin: bb.baseMin, bodyMax: bb.baseMax };
  };

  // ---- target loading ----
  window.ps3LoadTarget = function (url) {
    return new Promise(function (resolve) {
      log('loading target ' + url);
      if (fighter && fighter.model) {
        scene.remove(fighter.model);
        fighter = null; lastAttached = [];
      }
      new THREE.GLTFLoader().load(url, function (gltf) {
        try {
          fighter = { model: gltf.scene, modelUrl: url, name: 'PS2Target' };
          scene.add(gltf.scene);
          modelBox = new THREE.Box3().setFromObject(gltf.scene);
          setCamera('full');
          var meshes = BANNON_CUSTOMIZE.meshesOn(fighter);
          var joints = 0;
          fighter.model.traverse(function (o) {
            if (o.isSkinnedMesh && o.skeleton) joints = Math.max(joints, o.skeleton.bones.length);
          });
          log('target loaded (' + meshes.length + ' meshes, ' + joints + ' joints)');
          resolve({ ok: true, meshes: meshes.length, joints: joints });
        } catch (e) {
          resolve({ ok: false, reason: 'target-boot-failed', error: String(e && e.message || e) });
        }
      }, undefined, function (e) {
        resolve({ ok: false, reason: 'target-load-failed', error: String(e && e.message || e) });
      });
    });
  };

  // ---- slot run ----
  window.ps3RunSlot = function (slot, donorUrl) {
    lastAttached = [];
    try { BANNON_CUSTOMIZE.reset(fighter); } catch (e) {}
    fighter.model.updateMatrixWorld(true, true);
    return BANNON_CUSTOMIZE.setPart(fighter, slot, donorUrl).then(function (r) {
      // Collect the attached donor mesh objects (visible, named in r.meshes).
      if (r && r.ok && r.meshes) {
        r.meshes.forEach(function (n) {
          var m = meshByName(n);
          if (m) lastAttached.push(m);
        });
      }
      var skin = window.ps3SkinReport();
      fighter.model.updateMatrixWorld(true, true);
      render();
      var out = { ok: !!(r && r.ok), result: r, skin: skin };
      window.__ps3.results[slot] = out;
      log(slot + ': ' + JSON.stringify(r) + ' skin=' + JSON.stringify(skin));
      return out;
    });
  };

  // ---- swapHair run (BANNON_BODY_MORPHS) ----
  window.ps3RunSwapHair = function (donorUrl) {
    lastAttached = [];
    return BANNON_BODY_MORPHS.swapHair(fighter, donorUrl).then(function (mesh) {
      if (mesh) lastAttached = [mesh];
      var skin = window.ps3SkinReport();
      fighter.model.updateMatrixWorld(true, true);
      render();
      var out = { ok: !!mesh, mesh: mesh ? mesh.name : null, skin: skin };
      log('swapHair: ' + JSON.stringify(out));
      return out;
    });
  };

  // ---- PS-6: hair-chain report / bend proof ----
  function targetSkeleton() {
    var sk = null;
    if (!fighter) return null;
    fighter.model.traverse(function (o) {
      if (!sk && o.isSkinnedMesh && o.skeleton) sk = o.skeleton;
    });
    return sk;
  }
  // Skeleton + chain state for the current fighter: bone count, the
  // copied-chain record, Hair_b* bones present, duplicate names, and
  // (for the attached M_Hair) how many weighted skinIndex entries
  // point at copied-chain indices (>= the chain's baseCount).
  window.ps6ChainReport = function () {
    var skel = targetSkeleton();
    if (!skel) return { ok: false, reason: 'no-skeleton' };
    var names = skel.bones.map(function (b) { return b.name; });
    var dups = names.filter(function (n, i) { return names.indexOf(n) !== i; });
    var hairBones = names.filter(function (n) { return /hair/i.test(n); });
    var rec = fighter.model.userData._psHairChain || null;
    var out = { ok: true, bones: skel.bones.length,
      boneInverses: skel.boneInverses ? skel.boneInverses.length : null,
      hairBones: hairBones.length, hairBoneNames: hairBones.slice(0, 8),
      dupNames: dups,
      chain: rec ? { meshName: rec.meshName, baseCount: rec.baseCount,
        copied: rec.bones.length,
        copiedNames: rec.bones.map(function (b) { return b.name; }).slice(0, 8) } : null };
    var hair = meshByName('M_Hair');
    if (hair) {
      var si = hair.geometry.attributes.skinIndex;
      var sw = hair.geometry.attributes.skinWeight;
      var max = 0, geBase = 0, weighted = 0;
      var base = rec ? rec.baseCount : skel.bones.length;
      for (var i = 0; i < si.array.length; i++) {
        if (si.array[i] > max) max = si.array[i];
        if (sw && sw.array[i] > 0) {
          weighted++;
          if (si.array[i] >= base) geBase++;
        }
      }
      out.hair = { name: hair.name, verts: hair.geometry.attributes.position.count,
        arrayType: si.array.constructor.name, maxIndex: max,
        weightedEntries: weighted, weightedOnCopied: geBase };
    }
    return out;
  };

  var savedChainRot = null;
  window.ps6BendChain = function (boneName, axis, angle) {
    var b = boneByName(boneName);
    if (!b) return { ok: false, reason: 'no-such-bone', bone: boneName };
    if (!savedChainRot) savedChainRot = {};
    if (!savedChainRot[boneName]) {
      savedChainRot[boneName] = { x: b.rotation.x, y: b.rotation.y, z: b.rotation.z };
    }
    b.rotation[axis] = b.rotation[axis] + angle;
    fighter.model.updateMatrixWorld(true, true);
    render();
    return { ok: true, bone: boneName, axis: axis, angle: angle };
  };
  window.ps6Unbend = function () {
    if (!savedChainRot) return { ok: true, restored: 0 };
    var n = 0;
    Object.keys(savedChainRot).forEach(function (name) {
      var b = boneByName(name);
      if (!b) return;
      b.rotation.x = savedChainRot[name].x;
      b.rotation.y = savedChainRot[name].y;
      b.rotation.z = savedChainRot[name].z;
      n++;
    });
    savedChainRot = null;
    fighter.model.updateMatrixWorld(true, true);
    render();
    return { ok: true, restored: n };
  };

  // Skinned positions of a vertex sample of the attached M_Hair (the
  // same manual skinning math as ps3MeshBounds: bone.matrixWorld x
  // inverse bind, weighted — identical to what the renderer draws).
  function hairSkinnedSample(step) {
    var hair = meshByName('M_Hair');
    if (!hair || !hair.skeleton) return null;
    var pos = hair.geometry.attributes.position;
    var ji = hair.geometry.attributes.skinIndex;
    var w = hair.geometry.attributes.skinWeight;
    var bones = hair.skeleton.bones;
    var inv = hair.skeleton.boneInverses;
    var m = new THREE.Matrix4();
    var v = new THREE.Vector3(), sv = new THREE.Vector3(), tmp = new THREE.Vector3();
    var out = [];
    var pa = pos.array, ja = ji.array, wa = w.array;
    for (var i = 0; i < pos.count; i += step) {
      v.set(pa[i * 3], pa[i * 3 + 1], pa[i * 3 + 2]);
      sv.set(0, 0, 0);
      for (var k = 0; k < 4; k++) {
        var wk = wa[i * 4 + k];
        if (!wk) continue;
        var bi = ja[i * 4 + k];
        var bone = bones[bi];
        if (!bone || !inv[bi]) continue;
        m.multiplyMatrices(bone.matrixWorld, inv[bi]);
        tmp.copy(v).applyMatrix4(m);
        sv.addScaledVector(tmp, wk);
      }
      sv.applyMatrix4(hair.matrixWorld);
      out.push([sv.x, sv.y, sv.z]);
    }
    return out;
  }
  // Bend one chain bone and measure how far the hair moves: the count
  // of sampled verts moving > 1mm / > 5mm and the max/mean
  // displacement. The bone is left bent (for the render); call
  // ps6Unbend() to restore. A J_Head-fallback hair cannot move here —
  // there are no chain bones to bend.
  window.ps6HairBend = function (boneName, axis, angle) {
    var before = hairSkinnedSample(25);
    if (!before) return { ok: false, reason: 'no-hair' };
    var bent = window.ps6BendChain(boneName, axis, angle);
    if (!bent.ok) return bent;
    var after = hairSkinnedSample(25);
    var n = before.length, m1 = 0, m5 = 0, max = 0, sum = 0;
    for (var i = 0; i < n; i++) {
      var dx = after[i][0] - before[i][0];
      var dy = after[i][1] - before[i][1];
      var dz = after[i][2] - before[i][2];
      var d = Math.sqrt(dx * dx + dy * dy + dz * dz);
      if (d > 0.001) m1++;
      if (d > 0.005) m5++;
      if (d > max) max = d;
      sum += d;
    }
    return { ok: true, bone: boneName, axis: axis, angle: angle, sampled: n,
      moved1mm: m1, moved5mm: m5,
      maxMoveM: Math.round(max * 1000) / 1000,
      meanMoveM: Math.round(sum / n * 1000) / 1000 };
  };
  // Bend every copied chain ROOT (Hair_b00..Hair_b24 — the locks'
  // roots, whose parent is J_Hair_b) by the same angle: the whole mane
  // swings coherently, which is the visible non-rigid proof (a single
  // lock's bend is real but small on camera). Restored by ps6Unbend().
  window.ps6BendRoots = function (axis, angle) {
    var rec = fighter && fighter.model.userData._psHairChain;
    if (!rec) return { ok: false, reason: 'no-chain' };
    var bent = [];
    rec.bones.forEach(function (b) {
      if (!/^Hair_b\d+$/.test(b.name)) return;
      if (!savedChainRot) savedChainRot = {};
      if (!savedChainRot[b.name]) {
        savedChainRot[b.name] = { x: b.rotation.x, y: b.rotation.y, z: b.rotation.z };
      }
      b.rotation[axis] = b.rotation[axis] + angle;
      bent.push(b.name);
    });
    fighter.model.updateMatrixWorld(true, true);
    render();
    return { ok: true, bent: bent.length, bones: bent };
  };
  // Numeric roots-bend proof: same displacement measurement as
  // ps6HairBend, for the whole-mane swing. Leaves the roots bent.
  window.ps6HairBendRoots = function (axis, angle) {
    var before = hairSkinnedSample(25);
    if (!before) return { ok: false, reason: 'no-hair' };
    var bent = window.ps6BendRoots(axis, angle);
    if (!bent.ok) return bent;
    var after = hairSkinnedSample(25);
    var n = before.length, m1 = 0, m5 = 0, max = 0, sum = 0;
    for (var i = 0; i < n; i++) {
      var dx = after[i][0] - before[i][0];
      var dy = after[i][1] - before[i][1];
      var dz = after[i][2] - before[i][2];
      var d = Math.sqrt(dx * dx + dy * dy + dz * dz);
      if (d > 0.001) m1++;
      if (d > 0.005) m5++;
      if (d > max) max = d;
      sum += d;
    }
    return { ok: true, roots: bent.bent, axis: axis, angle: angle, sampled: n,
      moved1mm: m1, moved5mm: m5,
      maxMoveM: Math.round(max * 1000) / 1000,
      meanMoveM: Math.round(sum / n * 1000) / 1000 };
  };
  // Probe several chain bones (bend -> measure -> restore) and rank
  // them by max hair displacement, so the shooter bends the most
  // visible lock for the render.
  window.ps6ProbeBend = function (boneNames, axis, angle) {
    var out = [];
    for (var i = 0; i < boneNames.length; i++) {
      var r = window.ps6HairBend(boneNames[i], axis, angle);
      window.ps6Unbend();
      out.push(r.ok ? { bone: boneNames[i], maxMoveM: r.maxMoveM,
        moved5mm: r.moved5mm, sampled: r.sampled }
        : { bone: boneNames[i], error: r.reason || 'bend-failed' });
    }
    out.sort(function (a, b) { return (b.maxMoveM || 0) - (a.maxMoveM || 0); });
    return out;
  };
  // swapHair (BODY_MORPHS) + the PS-6 chain info from userData._psChain.
  window.ps6SwapHairChain = function (donorUrl) {
    lastAttached = [];
    return BANNON_BODY_MORPHS.swapHair(fighter, donorUrl).then(function (mesh) {
      if (mesh) lastAttached = [mesh];
      var skin = window.ps3SkinReport();
      fighter.model.updateMatrixWorld(true, true);
      render();
      var out = { ok: !!mesh, mesh: mesh ? mesh.name : null,
        psChain: mesh && mesh.userData._psChain ? mesh.userData._psChain : null,
        skin: skin, chain: window.ps6ChainReport() };
      log('swapHairChain: ' + JSON.stringify(out.psChain));
      return out;
    });
  };
  // setPart WITHOUT the reset ps3RunSlot does first — the re-swap
  // batch needs it, so the second swap exercises setPart's internal
  // idempotency path (removePart inside setPart) rather than reset.
  window.ps6SetPartDirect = function (slot, donorUrl) {
    lastAttached = [];
    return BANNON_CUSTOMIZE.setPart(fighter, slot, donorUrl).then(function (r) {
      if (r && r.ok && r.meshes) {
        r.meshes.forEach(function (n) {
          var m = meshByName(n);
          if (m) lastAttached.push(m);
        });
      }
      var skin = window.ps3SkinReport();
      fighter.model.updateMatrixWorld(true, true);
      render();
      return { ok: !!(r && r.ok), result: r, skin: skin };
    });
  };
  // M_Hair mesh census (visible + total) for the re-swap check.
  window.ps6HairMeshes = function () {
    var total = 0, visible = 0;
    if (!fighter) return { total: 0, visible: 0 };
    fighter.model.traverse(function (o) {
      if (o.isMesh && o.name === 'M_Hair') {
        total++;
        if (o.visible !== false) visible++;
      }
    });
    return { total: total, visible: visible };
  };

  // ---- boot ----
  function boot() {
    log('loading data…');
    BANNON_CUSTOMIZE.loadData().then(function (status) {
      log('data loaded: ' + JSON.stringify(status));
      window.__ps3.status = status;
      window.__ps3.ready = true;
    }).catch(function (e) {
      window.__ps3.error = 'loadData failed: ' + e;
      log(window.__ps3.error);
    });
  }
  boot();
})();
