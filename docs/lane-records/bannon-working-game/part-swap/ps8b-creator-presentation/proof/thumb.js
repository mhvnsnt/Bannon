// thumb.js — the PS-8b hair-thumbnail shooter page (adapted from PS-3's
// ps3-proof.js: same renderer/lights/head-camera/load-target/reset+setHair
// pattern, cut down to the one job — render each donor hair on the neutral
// Albert head and hold it still for the screenshot).
//
// The shooter (shoot-thumbs.cjs) drives this page:
//   window.__thumb.ready / .error / .log
//   window.thumbLoadTarget(url)  — load a target GLB as the fighter
//   window.thumbHair(donorUrl)   — reset + setHair, returns the brick op
//   window.thumbCamera('head')   — frame the head (with room for long hair)
(function () {
  'use strict';
  var W = 256, H = 256;

  window.__thumb = { ready: false, error: null, log: [] };
  function log(msg) {
    window.__thumb.log.push(msg);
    try { console.log('[thumb] ' + msg); } catch (e) {}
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
  var FACING = new THREE.Vector3(0, 0, 1);

  function meshCenter(name) {
    var found = null;
    if (!fighter) return null;
    fighter.model.traverse(function (o) {
      if (!found && o.isMesh && o.name === name) found = o;
    });
    if (!found) return null;
    return new THREE.Box3().setFromObject(found).getCenter(new THREE.Vector3());
  }
  function render() { renderer.render(scene, camera); }

  // Head camera: close enough that the hair fills the tile (0.9m), aimed
  // just below the head centre so longer hair stays in frame. Models
  // without an M_Head mesh (e.g. the Tripo Bannon model) fall back to the
  // top of the body box.
  function setCamera(name) {
    if (!fighter || name !== 'head') return;
    var hc = meshCenter('M_Head');
    if (!hc) {
      var box = new THREE.Box3().setFromObject(fighter.model);
      var c = box.getCenter(new THREE.Vector3());
      var s = box.getSize(new THREE.Vector3());
      hc = new THREE.Vector3(c.x, box.max.y - s.y * 0.12, c.z);
    }
    var target = hc.clone().add(new THREE.Vector3(0, -0.02, 0));
    var pos = target.clone().addScaledVector(FACING, 0.9).add(new THREE.Vector3(0, 0.02, 0));
    camera.position.copy(pos);
    camera.lookAt(target);
    render();
  }
  window.thumbCamera = setCamera;

  window.thumbLoadTarget = function (url) {
    return new Promise(function (resolve) {
      log('loading target ' + url);
      if (fighter && fighter.model) {
        scene.remove(fighter.model);
        fighter = null;
      }
      var loader = new THREE.GLTFLoader();
      // Mars's Bannon model is meshopt-compressed; the decoder is on the page.
      if (window.MeshoptDecoder && loader.setMeshoptDecoder) loader.setMeshoptDecoder(window.MeshoptDecoder);
      loader.load(url, function (gltf) {
        try {
          fighter = { model: gltf.scene, modelUrl: url, name: 'ThumbTarget' };
          // 3/4 turn (like 2K26's hair picker): the front still reads, and
          // back/side hair — Bianca's braid, long manes — shows over the
          // shoulder instead of hiding behind the head.
          fighter.model.rotation.y = 0.6;
          scene.add(gltf.scene);
          setCamera('head');
          resolve({ ok: true });
        } catch (e) {
          resolve({ ok: false, reason: 'target-boot-failed', error: String(e && e.message || e) });
        }
      }, undefined, function (e) {
        resolve({ ok: false, reason: 'target-load-failed', error: String(e && e.message || e) });
      });
    });
  };

  window.thumbHair = function (donorUrl) {
    if (!fighter) return Promise.resolve({ ok: false, reason: 'no-fighter' });
    try { BANNON_CUSTOMIZE.reset(fighter); } catch (e) {}
    fighter.model.updateMatrixWorld(true, true);
    return BANNON_CUSTOMIZE.setHair(fighter, donorUrl).then(function (r) {
      fighter.model.updateMatrixWorld(true, true);
      setCamera('head');
      var out = { ok: !!(r && r.ok), result: r };
      log('hair ' + donorUrl + ': ' + JSON.stringify(r));
      return out;
    });
  };

  // Hair-mesh state: name, visibility, material color, has map.
  window.thumbHairState = function () {
    if (!fighter) return { ok: false, reason: 'no-fighter' };
    var out = [];
    fighter.model.traverse(function (o) {
      if (!o.isMesh) return;
      if (o.name === 'M_Hair' || o.name === 'M_Hair2') {
        out.push({
          name: o.name,
          visible: o.visible !== false,
          color: o.material && o.material.color ? '#' + o.material.color.getHexString() : null,
          hasMap: !!(o.material && o.material.map),
          verts: o.geometry && o.geometry.attributes.position ? o.geometry.attributes.position.count : -1,
        });
      }
    });
    return { ok: true, hair: out };
  };

  // Tint a slot (exposes the brick's setColor + the resulting material
  // state for diagnosis).
  window.thumbColor = function (slot, hex) {
    if (!fighter) return { ok: false, reason: 'no-fighter' };
    var r = BANNON_CUSTOMIZE.setColor(fighter, slot, hex);
    var mats = [];
    fighter.model.traverse(function (o) {
      if (!o.isMesh) return;
      if (o.name === 'M_Hair' || o.name === 'M_Hair2') {
        mats.push({
          mesh: o.name,
          color: o.material && o.material.color ? '#' + o.material.color.getHexString() : null,
          hasMap: !!(o.material && o.material.map),
        });
      }
    });
    render();
    return { result: r, hairMaterials: mats };
  };

  // Inspect the fighter's meshes: name, visibility, vertex count, bounds.
  // (Answers "did setHair actually put hair on the model?" with data.)
  window.thumbInspect = function () {
    if (!fighter) return { ok: false, reason: 'no-fighter' };
    fighter.model.updateMatrixWorld(true, true);
    var out = [];
    fighter.model.traverse(function (o) {
      if (!o.isMesh) return;
      var box = new THREE.Box3().setFromObject(o);
      var size = box.getSize(new THREE.Vector3());
      out.push({
        name: o.name,
        visible: o.visible,
        verts: o.geometry && o.geometry.attributes && o.geometry.attributes.position
          ? o.geometry.attributes.position.count : -1,
        boxMin: box.min.toArray().map(function (v) { return +v.toFixed(3); }),
        boxMax: box.max.toArray().map(function (v) { return +v.toFixed(3); }),
        boxSize: size.toArray().map(function (v) { return +v.toFixed(3); }),
      });
    });
    return { ok: true, meshes: out };
  };

  function boot() {
    log('loading data…');
    BANNON_CUSTOMIZE.loadData().then(function (status) {
      log('data loaded: ' + JSON.stringify(status));
      window.__thumb.status = status;
      window.__thumb.ready = true;
    }).catch(function (e) {
      window.__thumb.error = 'loadData failed: ' + e;
      log(window.__thumb.error);
    });
  }
  boot();
})();
