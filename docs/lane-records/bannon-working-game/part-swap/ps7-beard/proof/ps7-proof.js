// ps7-proof.js — drives the PS-7 beard proof in the browser.
//
// Targets: Kevin Nash (Big Cash himself — the acceptance case) and
// Albert (a different head shape / skin tone, proving the shared UV
// template transfers). The beard is a TEXTURE layer on M_Head
// (BANNON_CUSTOMIZE.addBeard), cut from CM Punk's real 2K26 face
// texture and tinted at runtime — the 2K26 mechanism, since 2K26 has
// no beard mesh.
//
// The shooter (shoot-ps7.cjs) drives this page:
//   window.__ps7.ready / .error / .log / .status
//   window.ps7LoadTarget(url)            — load a target GLB as the fighter
//   window.ps7Camera(name)               — 'front' | '34' | 'full'
//   window.ps7Pose(on)                   — head-turn proof pose (on/off)
//   window.ps7Beard(style, color)        — reset + addBeard, returns op +
//                                          texture-sample deltas
//   window.ps7RemoveBeard()              — removeBeard + render
//   window.ps7HeadLandmarks()            — chin-tip / nose-tip UVs (the
//                                          shared-template check)
//   window.ps7TextureSample()            — chin/cheek/lip/forehead RGB
//                                          off the live M_Head texture
//   window.ps7Layering()                 — beard + face paint coexist
//   window.ps7RoundTrip()                — save state, reset, re-apply,
//                                          beard comes back
(function () {
  'use strict';
  var W = 640, H = 800;

  window.__ps7 = { ready: false, error: null, log: [] };
  function log(msg) {
    window.__ps7.log.push(msg);
    try { console.log('[ps7] ' + msg); } catch (e) {}
    var hud = document.getElementById('hud');
    if (hud) hud.textContent = 'PS-7 beard proof — ' + msg;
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
    } else if (name === 'front' || name === '34') {
      var hc = meshCenter('M_Head') || new THREE.Vector3(c.x, c.y + size.y * 0.42, c.z);
      target.copy(hc);
      if (name === 'front') {
        pos.copy(hc).addScaledVector(FACING, 1.0).add(new THREE.Vector3(0, 0.05, 0));
      } else {
        // 3/4 view: 45 degrees around the head, slightly above.
        var dir = new THREE.Vector3(Math.sin(Math.PI / 4), 0, Math.cos(Math.PI / 4));
        pos.copy(hc).addScaledVector(dir, 1.05).add(new THREE.Vector3(0, 0.08, 0));
      }
    } else {
      setCamera('full'); return;
    }
    camera.position.copy(pos);
    camera.lookAt(target);
    render();
  }
  window.ps7Camera = setCamera;

  // ---- proof pose: head turn + slight lean (the beard is a texture so
  // it trivially follows the head — the pose is the deliverable standard:
  // bind pose alone doesn't prove a model).
  var POSE = [['J_Neck', 'y', 0.30], ['J_Spine1', 'x', 0.08]];
  var savedRot = null;
  window.ps7Pose = function (on) {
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

  // ---- head landmarks: the shared-UV-template check. Chin tip = the
  // lowest front-centre head vert; nose tip = the furthest-forward
  // centre vert. On every 2K26 head checked so far these sit at
  // (0.5, 0.997) and (0.5, 0.456) — the same (u,v) is the same
  // anatomy, which is why one fixed beard rect works on every head.
  window.ps7HeadLandmarks = function () {
    var m = meshByName('M_Head', true);
    if (!m) return { ok: false, reason: 'no-head' };
    var pos = m.geometry.attributes.position;
    var uv = m.geometry.attributes.uv;
    if (!pos || !uv) return { ok: false, reason: 'no-uv' };
    var chin = null, nose = null;
    var yMin = 1e9, yMax = -1e9, zMax = -1e9;
    for (var i = 0; i < pos.count; i++) {
      var x = pos.getX(i), y = pos.getY(i), z = pos.getZ(i);
      if (y < yMin) yMin = y;
      if (y > yMax) yMax = y;
      if (Math.abs(x) < 0.01 && z > 0.05 && y < (chin ? chin.y : 1e9)) {
        chin = { y: y, u: uv.getX(i), v: uv.getY(i) };
      }
      if (Math.abs(x) < 0.01 && z > zMax) {
        zMax = z;
        nose = { z: z, u: uv.getX(i), v: uv.getY(i) };
      }
    }
    function r2(v) { return Math.round(v * 1000) / 1000; }
    return { ok: true, verts: pos.count,
      yMin: r2(yMin), yMax: r2(yMax),
      chin: chin ? { u: r2(chin.u), v: r2(chin.v), y: r2(chin.y) } : null,
      nose: nose ? { u: r2(nose.u), v: r2(nose.v), z: r2(nose.z) } : null };
  };

  // ---- texture sampling: read RGB at UV points off the LIVE M_Head
  // texture (the original image before compositing, the composite
  // canvas after). Canvas mapping mirrors _composite exactly:
  // x = u*W, y = flipY ? (1-v)*H : v*H.
  var SAMPLE_POINTS = {
    chin: [0.5, 0.70],      // beard core (dense, alpha ~1)
    cheek: [0.30, 0.60],    // beard cheek stubble
    lip: [0.5, 0.58],       // lip exclusion (must NOT change)
    forehead: [0.5, 0.20],  // outside the beard (control, must NOT change)
  };
  function sampleTexture() {
    var m = meshByName('M_Head', true);
    if (!m || !m.material || !m.material.map) return null;
    var tex = m.material.map;
    var img = tex.image;
    if (!img || !img.width || !img.height) return null;
    var c, g;
    if (img.tagName === 'CANVAS') {
      c = img;
    } else {
      c = document.createElement('canvas');
      c.width = img.width; c.height = img.height;
      g = c.getContext('2d');
      g.drawImage(img, 0, 0);
    }
    g = c.getContext('2d');
    var flipY = !!tex.flipY;
    var out = {};
    Object.keys(SAMPLE_POINTS).forEach(function (k) {
      var p = SAMPLE_POINTS[k];
      var x = Math.floor(p[0] * c.width);
      var y = Math.floor((flipY ? (1 - p[1]) : p[1]) * c.height);
      var d = g.getImageData(x, y, 1, 1).data;
      out[k] = [d[0], d[1], d[2]];
    });
    return out;
  }
  window.ps7TextureSample = function () {
    return { ok: true, sample: sampleTexture() };
  };

  function rgbDist(a, b) {
    if (!a || !b) return null;
    var dr = (a[0] - b[0]) / 255, dg = (a[1] - b[1]) / 255, db = (a[2] - b[2]) / 255;
    return Math.round(Math.sqrt(dr * dr + dg * dg + db * db) * 1000) / 1000;
  }

  // ---- beard run: reset (clear any prior beard), sample before,
  // addBeard, sample after, render. Returns the op + per-point deltas.
  window.ps7Beard = function (style, color) {
    if (!fighter) return Promise.resolve({ ok: false, reason: 'no-fighter' });
    try { BANNON_CUSTOMIZE.reset(fighter); } catch (e) {}
    var before = sampleTexture();
    return BANNON_CUSTOMIZE.addBeard(fighter, style, { color: color }).then(function (r) {
      fighter.model.updateMatrixWorld(true, true);
      render();
      var after = sampleTexture();
      var deltas = {};
      Object.keys(SAMPLE_POINTS).forEach(function (k) {
        deltas[k] = rgbDist(before && before[k], after && after[k]);
      });
      var out = { ok: !!(r && r.ok), result: r,
        before: before, after: after, deltas: deltas,
        beard: BANNON_CUSTOMIZE.getBeard(fighter),
        comboVisible: window.ps7CombinationsVisible() };
      log('beard ' + style + ' ' + color + ': ' + JSON.stringify(r) +
        ' deltas=' + JSON.stringify(deltas));
      return out;
    });
  };

  window.ps7RemoveBeard = function () {
    if (!fighter) return { ok: false, reason: 'no-fighter' };
    var r = BANNON_CUSTOMIZE.removeBeard(fighter);
    fighter.model.updateMatrixWorld(true, true);
    render();
    return { ok: !!(r && r.ok), result: r, beard: BANNON_CUSTOMIZE.getBeard(fighter),
      comboVisible: window.ps7CombinationsVisible() };
  };

  // M_Combinations visibility (null when the target has no card).
  window.ps7CombinationsVisible = function () {
    var m = meshByName('M_Combinations', true);
    if (!m) return null;
    return m.visible !== false;
  };

  // Hide one of the fighter's own meshes (the card-hidden control shot:
  // Nash as-shipped carries the white M_Combinations card over the
  // chin, so the pure-texture before/after needs the card hidden).
  window.ps7HideMesh = function (name) {
    var found = false;
    fighter.model.traverse(function (o) {
      if (o.isMesh && o.name === name) { o.visible = false; found = true; }
    });
    render();
    return { ok: found, mesh: name };
  };

  // ---- layering: beard + face paint coexist (beard under paint).
  // Uses a solid red test square as the paint: the render shows the
  // red strip over the beard (paint wins overlaps) with the beard at
  // full strength outside it.
  window.ps7Layering = function () {
    if (!fighter) return Promise.resolve({ ok: false, reason: 'no-fighter' });
    var red = 'proof-assets/paint-red.png';
    return BANNON_CUSTOMIZE.setFacePaint(fighter, red, { opacity: 0.5 }).then(function (pr) {
      fighter.model.updateMatrixWorld(true, true);
      render();
      var layers = BANNON_CUSTOMIZE._layersForMesh(fighter, 'M_Head');
      return { ok: !!(pr && pr.ok), paint: pr,
        beard: BANNON_CUSTOMIZE.getBeard(fighter),
        paintState: BANNON_CUSTOMIZE.getFacePaint(fighter),
        layerCount: layers.length };
    });
  };

  // ---- persistence round-trip: save the state, reset (beard gone),
  // re-apply (beard back).
  window.ps7RoundTrip = function () {
    if (!fighter) return Promise.resolve({ ok: false, reason: 'no-fighter' });
    var st = BANNON_CUSTOMIZE.getCustomization(fighter);
    var had = st && st.beard ? st.beard.style : null;
    BANNON_CUSTOMIZE.reset(fighter);
    var gone = BANNON_CUSTOMIZE.getBeard(fighter) === null;
    return BANNON_CUSTOMIZE.applyCustomization(fighter, st).then(function (r) {
      fighter.model.updateMatrixWorld(true, true);
      render();
      var back = BANNON_CUSTOMIZE.getBeard(fighter);
      return { ok: !!(r && r.ok), had: had, goneAfterReset: gone,
        back: back ? back.style : null, backColor: back ? back.color : null,
        comboVisible: window.ps7CombinationsVisible() };
    });
  };

  // ---- target loading ----
  window.ps7LoadTarget = function (url) {
    return new Promise(function (resolve) {
      log('loading target ' + url);
      if (fighter && fighter.model) {
        scene.remove(fighter.model);
        fighter = null;
      }
      new THREE.GLTFLoader().load(url, function (gltf) {
        try {
          fighter = { model: gltf.scene, modelUrl: url, name: 'PS7Target' };
          scene.add(gltf.scene);
          modelBox = new THREE.Box3().setFromObject(gltf.scene);
          setCamera('front');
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

  // ---- boot ----
  function boot() {
    log('loading data…');
    BANNON_CUSTOMIZE.loadData().then(function (status) {
      log('data loaded: ' + JSON.stringify(status));
      window.__ps7.status = status;
      window.__ps7.ready = true;
    }).catch(function (e) {
      window.__ps7.error = 'loadData failed: ' + e;
      log(window.__ps7.error);
    });
  }
  boot();
})();
