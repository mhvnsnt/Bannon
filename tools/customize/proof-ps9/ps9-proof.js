// ps9-proof.js — drives the PS-9 swap-gate proof in the browser.
//
// Fork of ps6-proof.js (same renderer, boot, pose, skin-report,
// mesh-bounds and hair-bend machinery — the ps3* and ps6* functions
// are intact) plus the PS-9 additions:
//   window.ps9PartBox()           — screen bbox (pixels) of the
//     attached part meshes, CPU-skinned (posed), for the S4a
//     dark-pixel check
//   window.ps9Raycast()           — S4c: the diag_skin_exposed_ray
//     test in the browser, on the real setPart fit (M_Body skin vs
//     the attached part, front-surface verts, 50 mm ray, 8 mm
//     STANDOFF/CHORD split)
//   camera 'tq'                   — three-quarter view (45 deg)
// The shooter (shoot-ps9.cjs) drives this page and writes
// shoot-ps9-results.json, which verify_swap_gate.py ingests as
// Stage C (S3/S4a/S4c).
//
(function () {
  'use strict';
  var W = 640, H = 800;

  window.__ps3 = { ready: false, error: null, results: {}, log: [] };
  function log(msg) {
    window.__ps3.log.push(msg);
    try { console.log('[ps3] ' + msg); } catch (e) {}
    var hud = document.getElementById('hud');
    if (hud) hud.textContent = 'PS-9 swap-gate proof — ' + msg;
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
    } else if (name === 'tq') {
      target.set(c.x, c.y, c.z);
      var dist = Math.max(size.y * 1.75, 3.2);
      pos.set(c.x + dist * 0.7071, c.y + 0.05 + dist * 0.12, c.z + dist * 0.7071);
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
  // Diagnostic: eye-bone local rotations (PS-9 eye-check follow-up:
  // the head closeups show blank/rolled eyes on some slots -- this
  // tells whether the brick's head-fit path rotates J_Eye_*).
  window.ps3EyeJoints = function () {
    var out = [];
    if (!fighter || !fighter.model) return out;
    var r3 = function (v) { return Math.round(v * 1000) / 1000; };
    fighter.model.traverse(function (o) {
      if (o.isBone && /eye/i.test(o.name)) {
        var q = o.quaternion;
        out.push({ name: o.name, q: [r3(q.x), r3(q.y), r3(q.z), r3(q.w)] });
      }
    });
    return out;
  };

  // Diagnostic: morph influences (nonzero) + eye-area material flags
  // (PS-9 eye-check follow-up: MAKE_UP deterministically "fixes"
  // the blank eyes -- morph state or transparent render order?).
  window.ps3MorphState = function () {
    var out = { morphs: [], eyeMats: [] };
    if (!fighter || !fighter.model) return out;
    var r3 = function (v) { return Math.round(v * 1000) / 1000; };
    fighter.model.traverse(function (o) {
      if (!o.isMesh && !o.isSkinnedMesh) return;
      if (o.morphTargetInfluences && o.morphTargetInfluences.length) {
        var nz = [];
        for (var i = 0; i < o.morphTargetInfluences.length; i++) {
          if (o.morphTargetInfluences[i] !== 0) {
            nz.push({ i: i, v: r3(o.morphTargetInfluences[i]),
              name: (o.morphTargetDictionary &&
                Object.keys(o.morphTargetDictionary).find(function (k) {
                  return o.morphTargetDictionary[k] === i;
                })) || null });
          }
        }
        if (nz.length) out.morphs.push({ mesh: o.name, nz: nz });
      }
      if (/eye|lash|shadow/i.test(o.name) && o.material) {
        var m = o.material;
        out.eyeMats.push({ mesh: o.name, visible: o.visible,
          transparent: !!m.transparent, opacity: m.opacity,
          depthWrite: m.depthWrite, renderOrder: o.renderOrder,
          side: m.side });
      }
    });
    return out;
  };

  // Diagnostic: M_EYE posed-vertex sample + material state (PS-9
  // eye-check follow-up: is the MAKE_UP iris difference geometry
  // or material/texture?).
  window.ps3EyeMeshSample = function () {
    var m = meshByName('M_EYE', true);
    if (!m) return { ok: false, reason: 'no-M_EYE' };
    var sk = skinMeshPositions(m);
    var samp = [];
    if (sk) {
      var idxs = [0, Math.floor(sk.count / 4), Math.floor(sk.count / 2),
        Math.floor(3 * sk.count / 4), sk.count - 1];
      idxs.forEach(function (i) {
        samp.push([Math.round(sk.positions[i * 3] * 1000) / 1000,
          Math.round(sk.positions[i * 3 + 1] * 1000) / 1000,
          Math.round(sk.positions[i * 3 + 2] * 1000) / 1000]);
      });
    }
    var mat = m.material || {};
    var map = mat.map || null;
    var texSample = null;
    if (map && map.image && map.image.width) {
      try {
        var cv = document.createElement('canvas');
        cv.width = map.image.width; cv.height = map.image.height;
        var cx = cv.getContext('2d');
        cx.drawImage(map.image, 0, 0);
        var d = cx.getImageData(0, 0, cv.width, cv.height).data;
        // Mean colour + centre pixel (the iris sits near the centre
        // of a 2K26 eye texture) + fraction of dark pixels.
        var r = 0, g = 0, b = 0, dark = 0, n = cv.width * cv.height;
        for (var p = 0; p < n; p++) {
          r += d[p * 4]; g += d[p * 4 + 1]; b += d[p * 4 + 2];
          if (d[p * 4] < 60 && d[p * 4 + 1] < 60 && d[p * 4 + 2] < 60) dark++;
        }
        var ci = ((cv.height / 2 | 0) * cv.width + (cv.width / 2 | 0)) * 4;
        texSample = { mean: [Math.round(r / n), Math.round(g / n), Math.round(b / n)],
          centre: [d[ci], d[ci + 1], d[ci + 2]], darkFrac: Math.round(dark / n * 1000) / 1000 };
      } catch (e) { texSample = { error: String(e) }; }
    }
    return { ok: true, visible: m.visible, count: sk ? sk.count : 0,
      sample: samp,
      map: map ? { uuid: map.uuid, loaded: !!(map.image && map.image.width),
        w: map.image ? map.image.width : 0, h: map.image ? map.image.height : 0 } : null,
      texSample: texSample,
      color: mat.color ? mat.color.getHexString() : null };
  };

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

  // ---- PS-9: CPU skinning + part bbox + browser raycast ----
  // skinMeshPositions(mesh): the mesh's verts skinned on the CPU with
  // the CURRENT bone matrices (bone.matrixWorld x inverse bind,
  // weighted — the same math as ps3MeshBounds and identical to what
  // the renderer draws). Returns { positions: Float32Array (world),
  // index: Array (triangle indices, or null), count } or null.
  // Unskinned meshes return bind positions transformed by matrixWorld.
  function skinMeshPositions(mesh) {
    var pos = mesh.geometry.attributes.position;
    if (!pos) return null;
    var ji = mesh.geometry.attributes.skinIndex;
    var w = mesh.geometry.attributes.skinWeight;
    mesh.updateWorldMatrix(true, false);
    var pa = pos.array;
    var out = new Float32Array(pa.length);
    if (ji && w && mesh.skeleton) {
      var bones = mesh.skeleton.bones;
      var inv = mesh.skeleton.boneInverses;
      var m = new THREE.Matrix4();
      var v = new THREE.Vector3(), sv = new THREE.Vector3(), tmp = new THREE.Vector3();
      var ja = ji.array, wa = w.array;
      for (var i = 0; i < pos.count; i++) {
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
        sv.applyMatrix4(mesh.matrixWorld);
        out[i * 3] = sv.x; out[i * 3 + 1] = sv.y; out[i * 3 + 2] = sv.z;
      }
    } else {
      var vv = new THREE.Vector3();
      for (var j = 0; j < pos.count; j++) {
        vv.set(pa[j * 3], pa[j * 3 + 1], pa[j * 3 + 2]).applyMatrix4(mesh.matrixWorld);
        out[j * 3] = vv.x; out[j * 3 + 1] = vv.y; out[j * 3 + 2] = vv.z;
      }
    }
    var idx = mesh.geometry.index ? Array.from(mesh.geometry.index.array) : null;
    return { positions: out, index: idx, count: pos.count };
  }
  // Area-weighted per-vert normals from posed triangles (the diag's
  // posed_normals, in JS — geometric, so they match the reference
  // implementation exactly; do NOT re-orient them).
  function geometricNormals(positions, index, count) {
    var nrm = new Float32Array(count * 3);
    function acc(i, fx, fy, fz) {
      nrm[i * 3] += fx; nrm[i * 3 + 1] += fy; nrm[i * 3 + 2] += fz;
    }
    for (var t = 0; t < index.length; t += 3) {
      var a = index[t] * 3, b = index[t + 1] * 3, c = index[t + 2] * 3;
      var abx = positions[b] - positions[a], aby = positions[b + 1] - positions[a + 1], abz = positions[b + 2] - positions[a + 2];
      var acx = positions[c] - positions[a], acy = positions[c + 1] - positions[a + 1], acz = positions[c + 2] - positions[a + 2];
      var fx = aby * acz - abz * acy, fy = abz * acx - abx * acz, fz = abx * acy - aby * acx;
      acc(index[t], fx, fy, fz); acc(index[t + 1], fx, fy, fz); acc(index[t + 2], fx, fy, fz);
    }
    for (var i = 0; i < count; i++) {
      var l = Math.sqrt(nrm[i * 3] * nrm[i * 3] + nrm[i * 3 + 1] * nrm[i * 3 + 1] + nrm[i * 3 + 2] * nrm[i * 3 + 2]);
      if (l > 0) { nrm[i * 3] /= l; nrm[i * 3 + 1] /= l; nrm[i * 3 + 2] /= l; }
    }
    return nrm;
  }
  // Screen bbox (pixels, [x0,y0,x1,y1]) of the attached part meshes,
  // CPU-skinned in the CURRENT pose and projected with the CURRENT
  // camera. The shooter calls this with the posed front camera up,
  // right before the posed-full screenshot, so the box matches the
  // S4a measurement image. Returns null if nothing is attached.
  window.ps9PartBox = function () {
    if (!lastAttached.length) return null;
    var mn = [1e9, 1e9, 1e9], mx = [-1e9, -1e9, -1e9];
    var any = false;
    lastAttached.forEach(function (mesh) {
      var sk = skinMeshPositions(mesh);
      if (!sk) return;
      any = true;
      for (var i = 0; i < sk.count; i++) {
        var x = sk.positions[i * 3], y = sk.positions[i * 3 + 1], z = sk.positions[i * 3 + 2];
        if (x < mn[0]) mn[0] = x; if (x > mx[0]) mx[0] = x;
        if (y < mn[1]) mn[1] = y; if (y > mx[1]) mx[1] = y;
        if (z < mn[2]) mn[2] = z; if (z > mx[2]) mx[2] = z;
      }
    });
    if (!any) return null;
    var v = new THREE.Vector3();
    var x0 = 1e9, y0 = 1e9, x1 = -1e9, y1 = -1e9;
    for (var cx = 0; cx < 2; cx++) for (var cy = 0; cy < 2; cy++) for (var cz = 0; cz < 2; cz++) {
      v.set(cx ? mx[0] : mn[0], cy ? mx[1] : mn[1], cz ? mx[2] : mn[2]).project(camera);
      var px = (v.x * 0.5 + 0.5) * W, py = (-v.y * 0.5 + 0.5) * H;
      if (px < x0) x0 = px; if (px > x1) x1 = px;
      if (py < y0) y0 = py; if (py > y1) y1 = py;
    }
    var pad = 2;
    return [Math.max(0, Math.round(x0) - pad), Math.max(0, Math.round(y0) - pad),
      Math.min(W, Math.round(x1) + pad), Math.min(H, Math.round(y1) + pad)];
  };
  // S4c: the diag_skin_exposed_ray test in the browser, on the real
  // setPart fit. Skin = the fighter's M_Body (CPU-skinned, current
  // pose); garment = the attached part meshes (CPU-skinned). Same
  // method as the Python diag: front-surface skin verts only (posed
  // z > 0.05), skip the centreline (|x| <= 0.03), Moller-Trumbore
  // rays along the skin normal (double-sided, 1 mm epsilon, 50 mm
  // ray), near-guard (only skin verts within 80 mm of a garment vert
  // are genuine poke-through candidates). A vert counts as EXPOSED
  // (poke-through) only if ALL THREE hold: (1) its forward ray
  // misses, (2) its REVERSE ray hits within 50 mm (the garment is
  // just behind the skin), and (3) at least 70% of its neighbouring
  // selected skin verts within 30 mm are forward-covered -- a local
  // breach in covered territory. The neighbour test is what
  // separates a poke from a buried garment: a buried garment is
  // behind the skin too (reverse hit), but the whole region is bare,
  // so the neighbours are exposed as well. Forward miss + reverse
  // miss means the garment is beside the vert (leg hole, waistband
  // edge, inner thigh facing the crotch gap) -- bare by design, not
  // a poke; those verts are counted separately as bareSkipped, never
  // flagged.
  // Diagnosis: mean nearest garment distance at the exposed verts
  // > 8 mm = STANDOFF (tighten), else CHORD (inflate, never
  // tighten).
  //
  // TWO guards the Python diag does not need (its band is chosen by
  // hand for a garment known to cover it):
  //  (1) COVERAGE BINS: the test only runs in Y bins (2 cm) where
  //      the garment actually wraps the body -- within the torso
  //      column (|x| < 0.30, the C1 constant), the garment's mean
  //      radius about the body's half-centre must reach the body's
  //      mean radius (3 mm epsilon, calibrated) and span the
  //      body's X extent.
  //      Without this, a buried garment section false-flags: Cody's
  //      full-length tights sit INSIDE Albert's fatter legs below
  //      mid-thigh (the visible attire is trunks), so the bare-leg
  //      skin verts -- near the buried tights, but never covered by
  //      them -- reported 624/960 "exposed". They are not
  //      poke-through; the garment simply does not cover that Y.
  //  (2) TORSO COLUMN: tested skin verts are restricted to
  //      |x| < 0.30 (both legs, hips, chest). The arms are the
  //      false-positive source for every torso band (they hang
  //      alongside the garment but are not covered by it); sleeve
  //      coverage is eye-checked, not ray-tested.
  // The ray-triangle loop uses a 50 mm spatial grid over garment
  // triangles (a brute-force scan over the whole garment per ray is
  // 10M+ tests per slot in JS).
  window.ps9Raycast = function () {
    var skin = meshByName('M_Body', true);
    if (!skin) return { ok: false, reason: 'no-body' };
    if (!lastAttached.length) return { ok: false, reason: 'no-part' };
    var sk = skinMeshPositions(skin);
    if (!sk || !sk.index) return { ok: false, reason: 'no-body-index' };
    var gpos = [], gidx = [], off = 0, gcount = 0;
    lastAttached.forEach(function (mesh) {
      var g = skinMeshPositions(mesh);
      if (!g || !g.index) return;
      gpos.push(g.positions);
      for (var i = 0; i < g.index.length; i++) gidx.push(g.index[i] + off);
      off += g.count; gcount += g.count;
    });
    if (!gcount) return { ok: false, reason: 'no-garment-index' };
    var gp = new Float32Array(gcount * 3);
    var wp = 0;
    gpos.forEach(function (a) { gp.set(a, wp); wp += a.length; });
    var ylo = 1e9, yhi = -1e9;
    for (var gi = 0; gi < gcount; gi++) {
      var gy = gp[gi * 3 + 1];
      if (gy < ylo) ylo = gy; if (gy > yhi) yhi = gy;
    }
    // Coverage bins (2 cm): a bin is covered if the garment wraps
    // the body in the torso column (|x| < 0.30). Burial is RADIAL
    // (the garment sits inside the body all round), so the test is
    // radial, per left/right half (the legs are two columns): the
    // garment's mean radius about the body's half-centre must reach
    // the body's mean radius (3 mm epsilon, calibrated: a covering
    // garment sits 5-12 mm OUTSIDE the body, a buried one ~17 mm
    // INSIDE). A front-Z max was too lenient (one forward-bulging
    // crotch vert marked buried thigh bins covered) and a front-Z
    // median too weak (side verts dominate it and barely move in Z
    // when the garment sinks radially). The garment must also span
    // the body's X extent (a narrow front strip does not cover the
    // bin). A bin where the garment is uniformly buried is a FIT
    // question (the attire reads as bare skin there), not
    // poke-through -- it is not ray-tested. A local poke inside a
    // covered bin IS still caught: the mean radii are unaffected
    // (the poke is a few verts), so the bin is tested and the
    // poking verts flag.
    var BIN = 0.02, COL = 0.30, REPS = 0.003, XEPS = 0.01;
    function binOf(y) { return Math.floor(y / BIN); }
    var bodyBins = {}, garBins = {};
    function binAcc(bins, b, x, z) {
      var h = x < 0 ? 'L' : 'R';
      var e = bins[b] || (bins[b] = { n: 0, x0: 1e9, x1: -1e9,
        L: { n: 0, sx: 0, sz: 0 }, R: { n: 0, sx: 0, sz: 0 } });
      e.n++;
      if (x < e.x0) e.x0 = x; if (x > e.x1) e.x1 = x;
      e[h].n++; e[h].sx += x; e[h].sz += z;
    }
    for (var bi = 0; bi < sk.count; bi++) {
      var bx = sk.positions[bi * 3], bz = sk.positions[bi * 3 + 2];
      if (Math.abs(bx) >= COL) continue;
      binAcc(bodyBins, binOf(sk.positions[bi * 3 + 1]), bx, bz);
    }
    for (var gj = 0; gj < gcount; gj++) {
      var gx = gp[gj * 3], gz = gp[gj * 3 + 2];
      if (Math.abs(gx) >= COL) continue;
      binAcc(garBins, binOf(gp[gj * 3 + 1]), gx, gz);
    }
    // Second pass: mean radii about the BODY's half-centres.
    function radii(bins, body, pos, count) {
      Object.keys(bins).forEach(function (b) {
        var e = bins[b], sb = body[b];
        if (!sb) return;
        ['L', 'R'].forEach(function (h) {
          if (!sb[h].n) return;
          var cx = sb[h].sx / sb[h].n, cz = sb[h].sz / sb[h].n;
          e[h].cx = cx; e[h].cz = cz; e[h].r = 0; e[h].rn = 0;
        });
      });
      for (var i = 0; i < count; i++) {
        var x = pos[i * 3], z = pos[i * 3 + 2];
        if (Math.abs(x) >= COL) continue;
        var b2 = binOf(pos[i * 3 + 1]);
        var e2 = bins[b2];
        if (!e2) continue;
        var h2 = x < 0 ? 'L' : 'R';
        if (e2[h2].cx === undefined) continue;
        var dx = x - e2[h2].cx, dz = z - e2[h2].cz;
        e2[h2].r += Math.sqrt(dx * dx + dz * dz); e2[h2].rn++;
      }
      Object.keys(bins).forEach(function (b) {
        var e = bins[b];
        ['L', 'R'].forEach(function (h) {
          if (e[h].rn) e[h].r /= e[h].rn;
        });
      });
    }
    radii(bodyBins, bodyBins, sk.positions, sk.count);
    radii(garBins, bodyBins, gp, gcount);
    var covered = {};
    var nCovered = 0;
    var binRows = [];
    Object.keys(garBins).forEach(function (b) {
      var g = garBins[b], s = bodyBins[b];
      var row = { y: Math.round(b * BIN * 1000) / 1000, gn: g.n, sn: s ? s.n : 0 };
      if (!s || g.n < 10 || s.n < 10) { row.cov = false; row.why = 'few-verts'; binRows.push(row); return; }
      row.xSpan = (g.x0 <= s.x0 + XEPS && g.x1 >= s.x1 - XEPS);
      row.gx = [Math.round(g.x0 * 1000) / 1000, Math.round(g.x1 * 1000) / 1000];
      row.sx = [Math.round(s.x0 * 1000) / 1000, Math.round(s.x1 * 1000) / 1000];
      var ok = row.xSpan, anyHalf = false;
      ['L', 'R'].forEach(function (h) {
        if (!s[h].n || s[h].n < 10) return;
        row['s' + h] = Math.round(s[h].r * 1000) / 1000;
        row['g' + h] = (g[h].rn && g[h].rn >= 10) ? Math.round(g[h].r * 1000) / 1000 : null;
        if (!g[h].rn || g[h].rn < 10) { ok = false; return; }
        anyHalf = true;
        if (g[h].r < s[h].r - REPS) ok = false;
      });
      row.cov = !!(ok && anyHalf);
      if (row.cov) { covered[b] = true; nCovered++; }
      binRows.push(row);
    });
    binRows.sort(function (a, b2) { return a.y - b2.y; });
    if (!nCovered) {
      return { ok: true, tested: 0, exposed: 0, cluster: null,
        mean_d_mm: null, diagnosis: null,
        band: [Math.round(ylo * 1000) / 1000, Math.round(yhi * 1000) / 1000],
        note: 'garment covers no Y bin (buried or absent in the torso column)' };
    }
    // Near-guard grid over garment verts (80 mm cells).
    var CELL = 0.08;
    function cellKey(x, y, z) {
      return Math.floor(x / CELL) + ',' + Math.floor(y / CELL) + ',' + Math.floor(z / CELL);
    }
    var grid = {};
    for (var v = 0; v < gcount; v++) {
      var k = cellKey(gp[v * 3], gp[v * 3 + 1], gp[v * 3 + 2]);
      (grid[k] || (grid[k] = [])).push(v);
    }
    function nearGarment(x, y, z) {
      var cx = Math.floor(x / CELL), cy = Math.floor(y / CELL), cz = Math.floor(z / CELL);
      var best = 1e9;
      for (var ix = cx - 1; ix <= cx + 1; ix++) for (var iy = cy - 1; iy <= cy + 1; iy++) for (var iz = cz - 1; iz <= cz + 1; iz++) {
        var cell = grid[ix + ',' + iy + ',' + iz];
        if (!cell) continue;
        for (var i = 0; i < cell.length; i++) {
          var g = cell[i];
          var dx = gp[g * 3] - x, dy = gp[g * 3 + 1] - y, dz = gp[g * 3 + 2] - z;
          var d = dx * dx + dy * dy + dz * dz;
          if (d < best) best = d;
        }
      }
      return Math.sqrt(best);
    }
    var nrm = geometricNormals(sk.positions, sk.index, sk.count);
    var sel = [];
    for (var s = 0; s < sk.count; s++) {
      var sx = sk.positions[s * 3], sy = sk.positions[s * 3 + 1], sz = sk.positions[s * 3 + 2];
      if (!(sy > ylo && sy < yhi && sz > 0.05 && Math.abs(sx) > 0.03)) continue;
      if (Math.abs(sx) >= COL) continue;
      if (!covered[binOf(sy)]) continue;
      if (nearGarment(sx, sy, sz) >= 0.08) continue;
      sel.push(s);
    }
    if (!sel.length) {
      return { ok: true, tested: 0, exposed: 0, cluster: null,
        mean_d_mm: null, diagnosis: null, band: [Math.round(ylo * 1000) / 1000, Math.round(yhi * 1000) / 1000],
        coveredBins: nCovered };
    }
    // Triangle grid (50 mm cells, keyed by centroid) for the ray loop.
    var TCELL = 0.05;
    var tgrid = {};
    var ntris = gidx.length / 3;
    for (var t = 0; t < ntris; t++) {
      var a = gidx[t * 3] * 3, b = gidx[t * 3 + 1] * 3, c = gidx[t * 3 + 2] * 3;
      var ccx = (gp[a] + gp[b] + gp[c]) / 3, ccy = (gp[a + 1] + gp[b + 1] + gp[c + 1]) / 3, ccz = (gp[a + 2] + gp[b + 2] + gp[c + 2]) / 3;
      var tk = Math.floor(ccx / TCELL) + ',' + Math.floor(ccy / TCELL) + ',' + Math.floor(ccz / TCELL);
      (tgrid[tk] || (tgrid[tk] = [])).push(t);
    }
    var EPS = 1e-9, MAXD = 0.05;
    var BRUTE = !!window.ps9RaycastBrute;
    function triHit(t, ox, oy, oz, dx, dy, dz) {
      var a = gidx[t * 3] * 3, b = gidx[t * 3 + 1] * 3, c = gidx[t * 3 + 2] * 3;
      var e1x = gp[b] - gp[a], e1y = gp[b + 1] - gp[a + 1], e1z = gp[b + 2] - gp[a + 2];
      var e2x = gp[c] - gp[a], e2y = gp[c + 1] - gp[a + 1], e2z = gp[c + 2] - gp[a + 2];
      var pvx = dy * e2z - dz * e2y, pvy = dz * e2x - dx * e2z, pvz = dx * e2y - dy * e2x;
      var det = e1x * pvx + e1y * pvy + e1z * pvz;
      if (Math.abs(det) < EPS) return false;
      var inv = 1 / det;
      var tvx = ox - gp[a], tvy = oy - gp[a + 1], tvz = oz - gp[a + 2];
      var u = (tvx * pvx + tvy * pvy + tvz * pvz) * inv;
      if (u < 0 || u > 1) return false;
      var qvx = tvy * e1z - tvz * e1y, qvy = tvz * e1x - tvx * e1z, qvz = tvx * e1y - tvy * e1x;
      var vv = (dx * qvx + dy * qvy + dz * qvz) * inv;
      if (vv < 0 || u + vv > 1) return false;
      var tt = (e2x * qvx + e2y * qvy + e2z * qvz) * inv;
      return tt > 0 && tt <= MAXD;
    }
    function rayHits(ox, oy, oz, dx, dy, dz) {
      if (BRUTE) {
        for (var t = 0; t < ntris; t++) {
          if (triHit(t, ox, oy, oz, dx, dy, dz)) return true;
        }
        return false;
      }
      // Candidate tris: cells overlapped by the 50 mm segment bbox.
      var ex = ox + dx * MAXD, ey = oy + dy * MAXD, ez = oz + dz * MAXD;
      var x0 = Math.floor(Math.min(ox, ex) / TCELL) - 1, x1 = Math.floor(Math.max(ox, ex) / TCELL) + 1;
      var y0 = Math.floor(Math.min(oy, ey) / TCELL) - 1, y1 = Math.floor(Math.max(oy, ey) / TCELL) + 1;
      var z0 = Math.floor(Math.min(oz, ez) / TCELL) - 1, z1 = Math.floor(Math.max(oz, ez) / TCELL) + 1;
      var seen = {};
      for (var ix = x0; ix <= x1; ix++) for (var iy = y0; iy <= y1; iy++) for (var iz = z0; iz <= z1; iz++) {
        var cell = tgrid[ix + ',' + iy + ',' + iz];
        if (!cell) continue;
        for (var ci = 0; ci < cell.length; ci++) {
          var t = cell[ci];
          if (seen[t]) continue;
          seen[t] = 1;
          if (triHit(t, ox, oy, oz, dx, dy, dz)) return true;
        }
      }
      return false;
    }
    // Forward pass for every selected vert (hit = covered).
    var fwdHit = new Array(sel.length);
    for (var si = 0; si < sel.length; si++) {
      var s2 = sel[si];
      var nx = nrm[s2 * 3], ny = nrm[s2 * 3 + 1], nz = nrm[s2 * 3 + 2];
      var ox = sk.positions[s2 * 3] + nx * 0.001;
      var oy = sk.positions[s2 * 3 + 1] + ny * 0.001;
      var oz = sk.positions[s2 * 3 + 2] + nz * 0.001;
      fwdHit[si] = rayHits(ox, oy, oz, nx, ny, nz);
    }
    // Neighbour-consistency: a poke is a local breach in covered
    // territory; a bare/buried region's neighbours are exposed too.
    // Brute-force neighbour lookup over the selected verts (n is
    // a few hundred; O(n^2) is trivial).
    var NB_R = 0.030, NB_MIN = 3, NB_FRAC = 0.70;
    var exposed = [], bareSkipped = 0, farSkipped = 0;
    for (var ei = 0; ei < sel.length; ei++) {
      if (fwdHit[ei]) continue;
      var s3 = sel[ei];
      var nx2 = nrm[s3 * 3], ny2 = nrm[s3 * 3 + 1], nz2 = nrm[s3 * 3 + 2];
      // Reverse ray: the garment must be just behind the skin.
      var rox = sk.positions[s3 * 3] - nx2 * 0.001;
      var roy = sk.positions[s3 * 3 + 1] - ny2 * 0.001;
      var roz = sk.positions[s3 * 3 + 2] - nz2 * 0.001;
      if (!rayHits(rox, roy, roz, -nx2, -ny2, -nz2)) { bareSkipped++; continue; }
      // Neighbour test: >=70% of neighbours within 30 mm covered.
      var px = sk.positions[s3 * 3], py = sk.positions[s3 * 3 + 1], pz = sk.positions[s3 * 3 + 2];
      var nnb = 0, nCov = 0;
      for (var ni = 0; ni < sel.length; ni++) {
        if (ni === ei) continue;
        var s4 = sel[ni];
        var dx = sk.positions[s4 * 3] - px, dy = sk.positions[s4 * 3 + 1] - py, dz = sk.positions[s4 * 3 + 2] - pz;
        if (dx * dx + dy * dy + dz * dz > NB_R * NB_R) continue;
        nnb++;
        if (fwdHit[ni]) nCov++;
      }
      if (nnb >= NB_MIN && nCov / nnb >= NB_FRAC) {
        // Opening exclusion (PS-9-fix calibration): a breach is
        // LOCAL — the fabric at the breach is adjacent to the skin
        // vert (the real PS-9 flags measured d 5–20 mm, the positive
        // control 20 mm). A vert with no garment vertex within 25 mm
        // cannot be a breach: it sits in a garment opening (a leg
        // hole, neckline, armhole), where the forward ray exits
        // through the opening and the reverse ray hits fabric far
        // behind it. The OUTFITS leg-hole flag (d 44 mm, clean
        // render) is that case. Without this, any skin vert at a
        // legitimate opening fails the gate.
        if (nearGarment(px, py, pz) > 0.025) { farSkipped++; continue; }
        exposed.push(s3);
      } else {
        bareSkipped++;
      }
    }
    var out = { ok: true, tested: sel.length, exposed: exposed.length,
      bareSkipped: bareSkipped, farSkipped: farSkipped,
      cluster: null, mean_d_mm: null, diagnosis: null,
      band: [Math.round(ylo * 1000) / 1000, Math.round(yhi * 1000) / 1000],
      coveredBins: nCovered };
    if (exposed.length) {
      var mn = [1e9, 1e9, 1e9], mx = [-1e9, -1e9, -1e9], dsum = 0;
      var samples = [];
      exposed.forEach(function (s3) {
        var x = sk.positions[s3 * 3], y = sk.positions[s3 * 3 + 1], z = sk.positions[s3 * 3 + 2];
        if (x < mn[0]) mn[0] = x; if (x > mx[0]) mx[0] = x;
        if (y < mn[1]) mn[1] = y; if (y > mx[1]) mx[1] = y;
        if (z < mn[2]) mn[2] = z; if (z > mx[2]) mx[2] = z;
        dsum += nearGarment(x, y, z);
        if (samples.length < 25) {
          samples.push({ p: [Math.round(x * 1000) / 1000, Math.round(y * 1000) / 1000, Math.round(z * 1000) / 1000],
            n: [Math.round(nrm[s3 * 3] * 100) / 100, Math.round(nrm[s3 * 3 + 1] * 100) / 100, Math.round(nrm[s3 * 3 + 2] * 100) / 100],
            d: Math.round(nearGarment(x, y, z) * 1000) });
        }
      });
      out.samples = samples;
      out.bins = binRows;
      var meanD = dsum / exposed.length;
      var r3 = function (v) { return v.map(function (q) { return Math.round(q * 1000) / 1000; }); };
      out.cluster = { x: [r3(mn)[0], r3(mx)[0]], y: [r3(mn)[1], r3(mx)[1]], z: [r3(mn)[2], r3(mx)[2]] };
      out.mean_d_mm = Math.round(meanD * 1000 * 10) / 10;
      out.diagnosis = meanD > 0.008 ? 'STANDOFF' : 'CHORD';
    }
    return out;
  };

  // Positive control for ps9Raycast (S4c): sink a local patch of
  // the currently attached part's BIND positions (a sphere of radius
  // r about (cx, cy, cz), x/z scaled toward the body axis by
  // factor). The CPU skinning in ps9Raycast reads the same bind
  // positions, so a sunk patch reads as skin poking through the
  // garment there. Used by diag-raycast-poke.cjs only -- the gate
  // never calls it.
  window.ps9SinkPatch = function (cx, cy, cz, r, factor) {
    var sunk = 0, meshes = 0;
    lastAttached.forEach(function (mesh) {
      if (!mesh.geometry || !mesh.geometry.attributes.position) return;
      meshes++;
      var pos = mesh.geometry.attributes.position;
      for (var i = 0; i < pos.count; i++) {
        var x = pos.getX(i), y = pos.getY(i), z = pos.getZ(i);
        var dx = x - cx, dy = y - cy, dz = z - cz;
        if (dx * dx + dy * dy + dz * dz <= r * r) {
          pos.setX(i, x * factor);
          pos.setZ(i, z * factor);
          sunk++;
        }
      }
      pos.needsUpdate = true;
    });
    return { sunk: sunk, meshes: meshes };
  };

  // ---- PS-9-fix diagnostic: where does the fitted garment sit vs the
  // target body's band profile — mirroring the v1.6.0 _pushOutOfBody
  // view (standard bands below the 70% cutoff line, torso-cluster
  // bands above it, per-leg profiles in two-column bands, the 85%
  // shoulder guard and the 92% neck cap)? Rebuilds the profile from
  // M_Body's bind positions with the same rules and classifies every
  // attached garment vert: inside the body ellipse in a PUSHED band
  // (push-out failed / capped), inside in a CLUSTER band, inside its
  // own LEG's ellipse, or outside (clear). Skipped verts (above the
  // neck cap, inboard of the shoulder joints above 85%, axial leg
  // verts) are counted separately — they are legitimately unpushed.
  // Also a per-leg profile for low bands, and, when coverMeshName is
  // given, a per-height-bin front/back clearance of the attached
  // garment vs that mesh's surface (e.g. jacket vs Albert's singlet:
  // positive = the garment clears the cover layer).
  window.ps9FitDiag = function (coverMeshName, slotKey) {
    var body = meshByName('M_Body');
    if (!body || !lastAttached.length) return { ok: false, reason: 'no-body-or-part' };
    // Shoulder-guard mode (same rule as the brick's _fitTo): strap
    // slots keep the 30mm small-push cap above 85%; broad panels
    // push freely. Unresolvable slot keys default to guarded.
    var guardSmall = true;
    try {
      var ck = window.BANNON_CUSTOMIZE._slotKeyFor(slotKey);
      if (ck && window.BANNON_CUSTOMIZE._STRAP_SLOTS && !window.BANNON_CUSTOMIZE._STRAP_SLOTS[ck]) guardSmall = false;
    } catch (e) {}
    function bandProfile(tpos) {
      var minY = Infinity, maxY = -Infinity, i, y;
      for (i = 0; i < tpos.count; i++) { y = tpos.getY(i); if (y < minY) minY = y; if (y > maxY) maxY = y; }
      var NB = 48, bands = [];
      for (i = 0; i < NB; i++) bands.push({ n: 0, sx: 0, sz: 0, minX: Infinity, maxX: -Infinity, minZ: Infinity, maxZ: -Infinity, nearAxis: false });
      function bandOf(yy) { return Math.min(NB - 1, Math.max(0, Math.floor((yy - minY) / (maxY - minY) * NB))); }
      for (i = 0; i < tpos.count; i++) {
        y = tpos.getY(i); var bd = bands[bandOf(y)];
        var x = tpos.getX(i), z = tpos.getZ(i);
        bd.n++; bd.sx += x; bd.sz += z;
        if (x < bd.minX) bd.minX = x; if (x > bd.maxX) bd.maxX = x;
        if (z < bd.minZ) bd.minZ = z; if (z > bd.maxZ) bd.maxZ = z;
      }
      for (i = 0; i < NB; i++) {
        if (!bands[i].n) continue;
        bands[i].cx = bands[i].sx / bands[i].n; bands[i].cz = bands[i].sz / bands[i].n;
        bands[i].rzF = bands[i].maxZ - bands[i].cz; bands[i].rzB = bands[i].cz - bands[i].minZ;
        bands[i].rx = Math.max(bands[i].maxX - bands[i].cx, bands[i].cx - bands[i].minX);
      }
      var axAbs = []; for (i = 0; i < NB; i++) axAbs.push([]);
      for (i = 0; i < tpos.count; i++) { var bb = bandOf(tpos.getY(i)); if (bands[bb].n) axAbs[bb].push(Math.abs(tpos.getX(i) - bands[bb].cx)); }
      for (i = 0; i < NB; i++) {
        var arr = axAbs[i]; if (arr.length < 8) continue;
        arr.sort(function (a, b) { return a - b; });
        for (var j = 0; j < arr.length - 1; j++) {
          var gap = arr[j + 1] - arr[j], aboveFrac = (arr.length - 1 - j) / arr.length;
          if (gap > 0.03 && aboveFrac < 0.25) { bands[i].rx = arr[j]; break; }
        }
      }
      for (i = 0; i < tpos.count; i++) {
        var b2 = bands[bandOf(tpos.getY(i))];
        if (b2.n && Math.abs(tpos.getX(i) - b2.cx) < 0.02) b2.nearAxis = true;
      }
      // Torso-cluster profile for bands at/above the 70% cutoff line
      // (same rule as the v1.6.0 brick).
      var cutBand = bandOf(minY + 0.70 * (maxY - minY));
      var refRxs = [];
      for (var ri = cutBand - 3; ri < cutBand; ri++) {
        if (ri >= 0 && bands[ri].n && bands[ri].rx > 0) refRxs.push(bands[ri].rx);
      }
      refRxs.sort(function (a, b) { return a - b; });
      var rxRef = refRxs.length ? refRxs[Math.floor(refRxs.length / 2)] : 0;
      if (rxRef > 0) {
        var capX = 1.3 * rxRef;
        // Same adaptive cap as the brick: extend per band to the
        // torso's own edge when the dense |x| run continues past
        // the base cap (barrel-chested morphs).
        var capBand = [];
        for (var cb = cutBand; cb < NB; cb++) {
          var cap = capX;
          var a = axAbs[cb];
          if (a && a.length >= 8) {
            var k = 0;
            while (k < a.length && a[k] <= capX) k++;
            if (k > 0 && k < a.length && a[k] - a[k - 1] <= 0.03) {
              for (var j = k; j < a.length - 1; j++) {
                if (a[j + 1] - a[j] > 0.03) { cap = a[j]; break; }
              }
            }
          }
          capBand[cb] = cap;
        }
        var clu = [];
        for (var cb0 = 0; cb0 < NB; cb0++) clu.push(null);
        for (var cb1 = cutBand; cb1 < NB; cb1++) {
          if (bands[cb1].n) clu[cb1] = { n: 0, sx: 0, sz: 0, minX: Infinity, maxX: -Infinity, minZ: Infinity, maxZ: -Infinity, verts: [] };
        }
        for (var ci = 0; ci < tpos.count; ci++) {
          var cbb = bandOf(tpos.getY(ci));
          if (cbb < cutBand || !clu[cbb]) continue;
          var cxx = tpos.getX(ci);
          if (Math.abs(cxx - bands[cbb].cx) > capBand[cbb]) continue;
          var czz = tpos.getZ(ci), cc = clu[cbb];
          cc.n++; cc.sx += cxx; cc.sz += czz;
          cc.verts.push(cxx, czz);
          if (cxx < cc.minX) cc.minX = cxx; if (cxx > cc.maxX) cc.maxX = cxx;
          if (czz < cc.minZ) cc.minZ = czz; if (czz > cc.maxZ) cc.maxZ = czz;
        }
        for (var cb2 = cutBand; cb2 < NB; cb2++) {
          var cc2 = clu[cb2], b3 = bands[cb2];
          if (!cc2 || cc2.n < 8) { if (cc2 || b3.n) { b3.n = 0; b3.rx = 0; b3.rzF = 0; b3.rzB = 0; } continue; }
          var ccx2 = cc2.sx / cc2.n, ccz2 = cc2.sz / cc2.n;
          b3.cx = ccx2; b3.cz = ccz2;
          b3.rx = Math.max(cc2.maxX - ccx2, ccx2 - cc2.minX);
          b3.rzF = cc2.maxZ - ccz2; b3.rzB = ccz2 - cc2.minZ;
          b3.cluster = true; b3.nearAxis = true;
          // Radial profile (same as the brick): 16 angular bins of
          // max cluster-vert radius; empty bins interpolate.
          var NRAD = 16;
          b3.radial = new Array(NRAD).fill(0);
          for (var vi = 0; vi < cc2.verts.length; vi += 2) {
            var vx = cc2.verts[vi] - ccx2, vz = cc2.verts[vi + 1] - ccz2;
            var vr = Math.sqrt(vx * vx + vz * vz);
            var va = Math.atan2(vz, vx);
            var vbin = Math.floor((va + Math.PI) / (2 * Math.PI) * NRAD) % NRAD;
            if (vr > b3.radial[vbin]) b3.radial[vbin] = vr;
          }
          for (var fb = 0; fb < NRAD; fb++) {
            if (b3.radial[fb] > 0) continue;
            var lo = -1, hi = -1;
            for (var s = 1; s < NRAD; s++) {
              if (lo < 0 && b3.radial[(fb - s + NRAD) % NRAD] > 0) lo = (fb - s + NRAD) % NRAD;
              if (hi < 0 && b3.radial[(fb + s) % NRAD] > 0) hi = (fb + s) % NRAD;
              if (lo >= 0 && hi >= 0) break;
            }
            if (lo >= 0 && hi >= 0) {
              var dLo = (fb - lo + NRAD) % NRAD, dHi = (hi - fb + NRAD) % NRAD;
              b3.radial[fb] = (b3.radial[lo] * dHi + b3.radial[hi] * dLo) / (dLo + dHi);
            } else if (lo >= 0) b3.radial[fb] = b3.radial[lo];
            else if (hi >= 0) b3.radial[fb] = b3.radial[hi];
          }
          b3.radialB = b3.radial.slice();
        }
      }
      var last = null;
      for (i = 0; i < NB; i++) { if (bands[i].n) last = bands[i]; else if (last) bands[i] = last; }
      last = null;
      for (i = NB - 1; i >= 0; i--) { if (bands[i].n) last = bands[i]; else if (last) bands[i] = last; }
      // Per-leg profiles for two-column bands.
      for (var lb = 0; lb < cutBand; lb++) {
        var lband = bands[lb];
        if (!lband.n || lband.nearAxis) continue;
        lband.legs = { L: { n: 0, sx: 0, sz: 0, minX: Infinity, maxX: -Infinity, minZ: Infinity, maxZ: -Infinity },
                       R: { n: 0, sx: 0, sz: 0, minX: Infinity, maxX: -Infinity, minZ: Infinity, maxZ: -Infinity } };
      }
      for (var li = 0; li < tpos.count; li++) {
        var lbb = bandOf(tpos.getY(li));
        if (lbb >= cutBand) continue;
        var lprof = bands[lbb];
        if (!lprof.legs) continue;
        var lx = tpos.getX(li), lz = tpos.getZ(li);
        var lside = lx < lprof.cx ? lprof.legs.L : lprof.legs.R;
        lside.n++; lside.sx += lx; lside.sz += lz;
        if (lx < lside.minX) lside.minX = lx; if (lx > lside.maxX) lside.maxX = lx;
        if (lz < lside.minZ) lside.minZ = lz; if (lz > lside.maxZ) lside.maxZ = lz;
      }
      for (var lb2 = 0; lb2 < cutBand; lb2++) {
        var lprof2 = bands[lb2];
        if (!lprof2.legs) continue;
        ['L', 'R'].forEach(function (s) {
          var sd = lprof2.legs[s];
          if (!sd.n) return;
          sd.cx = sd.sx / sd.n; sd.cz = sd.sz / sd.n;
          sd.rx = Math.max(sd.maxX - sd.cx, sd.cx - sd.minX);
          sd.rzF = sd.maxZ - sd.cz; sd.rzB = sd.cz - sd.minZ;
        });
      }
      return { bands: bands, bandOf: bandOf, minY: minY, maxY: maxY, cutBand: cutBand, rxRef: rxRef };
    }
    function ellipseR(prof, dx, dz) {
      var r = Math.sqrt(dx * dx + dz * dz);
      if (prof.cluster && prof.radial) {
        // Radial surface (same as the brick's push target).
        var ang = Math.atan2(dz, dx);
        var f = (ang + Math.PI) / (2 * Math.PI) * 16;
        var b0 = Math.floor(f) % 16, b1 = (b0 + 1) % 16, fr = f - Math.floor(f);
        return { r: r, er: prof.radial[b0] * (1 - fr) + prof.radial[b1] * fr };
      }
      if (r < 1e-9) return { r: r, er: Math.min(prof.rx, dz >= 0 ? prof.rzF : prof.rzB) };
      var rz = dz >= 0 ? prof.rzF : prof.rzB;
      var nx = dx / r, nz = dz / r;
      var er = 1 / Math.sqrt((nx * nx) / (prof.rx * prof.rx) + (nz * nz) / (rz * rz));
      return { r: r, er: er };
    }
    var B = window.BANNON_CUSTOMIZE;
    // The profile must be built from the MORPHED body positions (what
    // the brick's _fitTo fits against), not the raw attribute — on a
    // morphed target the raw profile is the unmorphed body and the
    // diag is blind to the morph (it read Tensai's waist as 0.179
    // unmorphed vs 0.207 morphed, and called the jacket clean while
    // the render showed the chest bursting through).
    var tpos = body.geometry.attributes.position;
    try { var mp = B._morphedPositions(body); if (mp) tpos = mp; } catch (e) {}
    var prof = bandProfile(tpos);
    // Shoulder-joint x (same lookup as the brick: bind positions from
    // the target skeleton).
    var shX = null;
    try {
      var skel = body.skeleton;
      if (skel && skel.bones) {
        var norm = function (n) { return String(n || '').replace(/[^A-Za-z0-9]/g, '').toLowerCase(); };
        var byNorm = {};
        for (var bi = 0; bi < skel.bones.length; bi++) {
          var nn = norm(skel.bones[bi] && skel.bones[bi].name);
          if (nn && !(nn in byNorm)) byNorm[nn] = bi;
        }
        var jp = function (key) {
          if (byNorm[key] === undefined) return null;
          var inv = skel.boneInverses && skel.boneInverses[byNorm[key]];
          if (!inv) return null;
          var m = new THREE.Matrix4().copy(inv);
          if (typeof m.invert === 'function') m.invert(); else m.getInverse(inv);
          return [m.elements[12], m.elements[13], m.elements[14]];
        };
        var lpp = jp('jshoulderl'), rpp = jp('jshoulderr');
        if (lpp || rpp) shX = { L: Math.abs((lpp || rpp)[0]), R: Math.abs((rpp || lpp)[0]) };
      }
    } catch (e) { shX = null; }
    var out = { ok: true, bodyY: [Math.round(prof.minY * 1000) / 1000, Math.round(prof.maxY * 1000) / 1000],
      cutoffY: Math.round((prof.minY + 0.70 * (prof.maxY - prof.minY)) * 1000) / 1000,
      rxRef: Math.round(prof.rxRef * 1000) / 1000, shX: shX, meshes: {} };
    lastAttached.forEach(function (mesh) {
      var dpos = mesh.geometry.attributes.position;
      var cls = { total: dpos.count, insidePushed: 0, insideCluster: 0, insideLeg: 0,
        insideClearance: 0, outside: 0, skippedNeck: 0, skippedShoulderInboard: 0,
        skippedAxial: 0, skippedAboveBody: 0, maxDepthMm: 0, deepest: [],
        guardPushHist: [0, 0, 0, 0, 0, 0, 0], guardPushMaxMm: 0 };
      function noteInside(x, y, z, b, yFrac, depthMm, kind) {
        if (depthMm > cls.maxDepthMm) cls.maxDepthMm = depthMm;
        cls.deepest.push({ p: [Math.round(x * 1000) / 1000, Math.round(y * 1000) / 1000, Math.round(z * 1000) / 1000],
          band: b, yFrac: Math.round(yFrac * 100) / 100, depthMm: depthMm, cls: kind });
      }
      for (var i = 0; i < dpos.count; i++) {
        var x = dpos.getX(i), y = dpos.getY(i), z = dpos.getZ(i);
        if (y > prof.maxY + 0.005) { cls.skippedAboveBody++; continue; }
        var yFrac = (y - prof.minY) / (prof.maxY - prof.minY);
        if (yFrac > 0.92) { cls.skippedNeck++; continue; }
        var b = prof.bandOf(y), p = prof.bands[b];
        if (!p || !p.n || !(p.rx > 0) || !(p.rzF > 0) || !(p.rzB > 0)) { cls.outside++; continue; }
        if (p.legs) {
          var side = x < p.cx ? p.legs.L : p.legs.R;
          if (!side || !side.n || !(side.rx > 0) || !(side.rzF > 0) || !(side.rzB > 0)) { cls.outside++; continue; }
          var eL = ellipseR(side, x - side.cx, z - side.cz);
          if (eL.r < 0.015) { cls.skippedAxial++; continue; }
          var depL = eL.er - eL.r;
          if (depL > 0) { cls.insideLeg++; noteInside(x, y, z, b, yFrac, Math.round(depL * 1000), 'leg'); }
          else if (eL.r < eL.er * 1.03 + 0.012) cls.insideClearance++;
          else cls.outside++;
          continue;
        }
        if (!p.nearAxis) { cls.outside++; continue; }
        var e = ellipseR(p, x - p.cx, z - p.cz);
        var clear = p.cluster ? 0.012 : 0.005;
        var target = e.er * 1.03 + clear;
        // Shoulder zone (same rule as the brick): inboard verts are
        // skipped only when the push they need exceeds 30mm (a
        // relocation); small clearance pushes are allowed, so those
        // verts classify normally below.
        if (yFrac > 0.85) {
          if (!shX) { cls.skippedShoulderInboard++; continue; }
          var jx = x < p.cx ? shX.L : shX.R;
          if (Math.abs(x - p.cx) < jx - 0.01) {
            // Guard-zone push histogram (10mm bins, last is 60mm+):
            // sizes the small-push allowance — straps need a
            // relocation (~60mm), jacket panels a clearance fix.
            var needMm = Math.max(0, Math.round((target - e.r) * 1000));
            if (needMm > cls.guardPushMaxMm) cls.guardPushMaxMm = needMm;
            var hb = Math.min(6, Math.floor(needMm / 10));
            cls.guardPushHist[hb]++;
            if (guardSmall && target - e.r > 0.03) { cls.skippedShoulderInboard++; continue; }
          }
        }
        var depth = e.er - e.r;
        if (depth > 0) {
          if (p.cluster) cls.insideCluster++; else cls.insidePushed++;
          noteInside(x, y, z, b, yFrac, Math.round(depth * 1000), p.cluster ? 'cluster' : 'pushed-band');
        } else {
          if (e.r < target) cls.insideClearance++;
          else cls.outside++;
        }
      }
      cls.deepest.sort(function (a, b2) { return b2.depthMm - a.depthMm; });
      cls.deepest = cls.deepest.slice(0, 12);
      out.meshes[mesh.name] = cls;
    });
    // Cover-layer clearance (JACKETS vs the target's own singlet):
    // per 5cm height bin, the attached garment's front extent minus
    // the cover mesh's front extent (positive = garment outside the
    // cover), and the same at the back. No ellipse — direct extents.
    if (coverMeshName) {
      var cover = meshByName(coverMeshName);
      if (cover && cover.visible !== false) {
        var cpos = cover.geometry.attributes.position;
        var bins = {};
        function binOf(yy) { return Math.round(yy * 20) / 20; }
        for (var ci2 = 0; ci2 < cpos.count; ci2++) {
          var bn = binOf(cpos.getY(ci2));
          var ent = bins[bn] || (bins[bn] = { cMaxZ: -Infinity, cMinZ: Infinity, gMaxZ: -Infinity, gMinZ: Infinity, gMaxX: 0 });
          if (cpos.getZ(ci2) > ent.cMaxZ) ent.cMaxZ = cpos.getZ(ci2);
          if (cpos.getZ(ci2) < ent.cMinZ) ent.cMinZ = cpos.getZ(ci2);
        }
        lastAttached.forEach(function (mesh) {
          var dpos = mesh.geometry.attributes.position;
          for (var gi = 0; gi < dpos.count; gi++) {
            var bn2 = binOf(dpos.getY(gi));
            var ent2 = bins[bn2];
            if (!ent2) continue; // NOTE: was `return` (PS-9-fix, 2026-11-24)
            // — it aborted the whole mesh scan at the first vert outside
            // the cover mesh's Y range, so gMaxZ/gMinZ came from a
            // prefix of the verts (the TOPS/Astrid -303 mm was this bug;
            // the true worst bin is -45 mm).
            if (dpos.getZ(gi) > ent2.gMaxZ) ent2.gMaxZ = dpos.getZ(gi);
            if (dpos.getZ(gi) < ent2.gMinZ) ent2.gMinZ = dpos.getZ(gi);
            var ax = Math.abs(dpos.getX(gi));
            if (ax > ent2.gMaxX) ent2.gMaxX = ax;
          }
        });
        var rows = [], minFront = Infinity, minBack = Infinity;
        Object.keys(bins).sort().forEach(function (k) {
          var e2 = bins[k];
          if (e2.gMaxZ === -Infinity) return;
          var front = Math.round((e2.gMaxZ - e2.cMaxZ) * 1000);
          var back = Math.round((e2.cMinZ - e2.gMinZ) * 1000);
          if (front < minFront) minFront = front;
          if (back < minBack) minBack = back;
          rows.push({ y: +k, frontMm: front, backMm: back });
        });
        out.cover = { mesh: coverMeshName, minFrontMm: minFront === Infinity ? null : minFront,
          minBackMm: minBack === Infinity ? null : minBack, rows: rows };
      } else {
        out.cover = { mesh: coverMeshName, error: 'not-found-or-hidden' };
      }
    }
    return out;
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
