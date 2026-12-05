// ps2-proof.js — drives the PS-2 slot proof in the browser.
//
// Targets (canonical 175-joint skeletons, verified upright — J_Head y=1.776):
//   Albert 1999 (rigged Locomotive) — male slots (23)
//   Astrid (tilt-fix) — BRASSIERE (female target)
//   Kelly Kelly (509 joints) — the Uint16 case (bind only; mirrored skeleton)
// Donors: one verified+skinned donor GLB per slot (donor_plan.json).
//
// Per slot: reset -> setPart(slot, donor) -> render bind -> pose -> render
// posed -> unpose. The pose proves the swapped part follows the target
// skeleton (no detachment, no explosion). Posed renders work here because
// the TARGETS are canonical-skeleton GLBs — the PR #306 proof rendered
// bind-only because its target was a Y-mirrored converted GLB.
//
// The shooter (shoot-ps2.cjs) drives this page:
//   window.__ps2.ready / .error / .log / .results
//   window.ps2LoadTarget(url)       — load a target GLB as the fighter
//   window.ps2RunSlot(slot, donor)  — reset + setPart, returns op + skin report
//   window.ps2RunSwapHair(donor)    — BANNON_BODY_MORPHS.swapHair + skin report
//   window.ps2Pose(on)              — apply / restore the proof pose
//   window.ps2Camera(name)          — 'full' | 'head' | 'part:<meshName>'
//   window.ps2SkinReport()          — skinIndex type/max/count>=256 per donor mesh
(function () {
  'use strict';
  var W = 640, H = 800;

  window.__ps2 = { ready: false, error: null, results: {}, log: [] };
  function log(msg) {
    window.__ps2.log.push(msg);
    try { console.log('[ps2] ' + msg); } catch (e) {}
    var hud = document.getElementById('hud');
    if (hud) hud.textContent = 'PS-2 proof — ' + msg;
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
  window.ps2Camera = setCamera;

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
  window.ps2Pose = function (on) {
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
  window.ps2SkinReport = function () {
    return lastAttached.map(skinReportFor);
  };

  // ---- PS-2 diagnostic: bind vs skinned bounds of the attached donor
  // meshes. bind = the POSITION attribute after _fitTo/_pushOutOfBody
  // (what the fit produced); skinned = the same verts run through the
  // target skeleton's bind-pose bone matrices (what the renderer
  // actually draws). If bind is right and skinned is wrong, the defect
  // is the skeleton/IBM mismatch, not the fit.
  window.ps2MeshBounds = function () {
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

  // ---- PS-2 diagnostic 2: what Box3 does _fitTo see? Loads a donor
  // GLB, finds its M_Head/M_Body, and reports the Box3 bounds (the
  // _fitTo inputs) alongside the raw geometry bounds and matrixWorld.
  window.ps2HeadBoxes = function (donorUrl) {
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

  // ---- PS-2 re-proof helper: hide one of the fighter's own meshes
  // (e.g. the singlet, so a swapped top/jacket/underwear shows fully
  // instead of being buried under it; the creator lets the user remove
  // garments, so this is a legitimate proof setup, not a cheat).
  window.ps2HideMesh = function (name) {
    var found = false;
    fighter.model.traverse(function (o) {
      if (o.isMesh && o.name === name) { o.visible = false; found = true; }
    });
    return { ok: found, mesh: name };
  };

  // ---- target loading ----
  window.ps2LoadTarget = function (url) {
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
  window.ps2RunSlot = function (slot, donorUrl) {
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
      var skin = window.ps2SkinReport();
      fighter.model.updateMatrixWorld(true, true);
      render();
      var out = { ok: !!(r && r.ok), result: r, skin: skin };
      window.__ps2.results[slot] = out;
      log(slot + ': ' + JSON.stringify(r) + ' skin=' + JSON.stringify(skin));
      return out;
    });
  };

  // ---- swapHair run (BANNON_BODY_MORPHS) ----
  window.ps2RunSwapHair = function (donorUrl) {
    lastAttached = [];
    return BANNON_BODY_MORPHS.swapHair(fighter, donorUrl).then(function (mesh) {
      if (mesh) lastAttached = [mesh];
      var skin = window.ps2SkinReport();
      fighter.model.updateMatrixWorld(true, true);
      render();
      var out = { ok: !!mesh, mesh: mesh ? mesh.name : null, skin: skin };
      log('swapHair: ' + JSON.stringify(out));
      return out;
    });
  };

  // ---- boot ----
  function boot() {
    log('loading data…');
    BANNON_CUSTOMIZE.loadData().then(function (status) {
      log('data loaded: ' + JSON.stringify(status));
      window.__ps2.status = status;
      window.__ps2.ready = true;
    }).catch(function (e) {
      window.__ps2.error = 'loadData failed: ' + e;
      log(window.__ps2.error);
    });
  }
  boot();
})();
