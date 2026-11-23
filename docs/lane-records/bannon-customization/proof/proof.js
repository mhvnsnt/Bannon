// proof.js — drives the BANNON_CUSTOMIZE proof in the browser.
//
// Character: Locomotive Albert 1999 (clean head, full named meshes,
// textured). Donor: Bret Hart '97 (pink/black outfit).
// Eight changes, one per operation the engine offers:
//   1. PART SWAP  — Bret's M_Outfit (pink/black tights) onto Albert
//   2. COLOR      — wrist tape recolored bright red
//   3. LOGO       — the Lucha Fiesta tee graphic onto Albert's chest
//   4. FACE PAINT — VPW2 paint 02 (green U-design) onto Albert's face
//   5. NAME       — renamed 'Locomotive Prime' (state + HUD, not visible
//                   on the model — the name proof is the state)
//   6. HEIGHT     — grown to 2.30 m (same camera framing, so the size
//                   change is visible against the stage-0 shot)
//   7. WEIGHT     — widened to 180 kg (chest/hips bone scale, 1.34x)
//   8. SCULPT     — face + body sculpt keys: recorded, honestly reported
//                   as not-applied (Albert carries no morph targets)
// Plus: the wear-off hook (paint faded to 50%) and reset() (exact restore).
//
// BIND POSE, deliberately: these GLBs' skeletons are Y-MIRRORED relative
// to their meshes (head bone at y=0.398 while the head mesh is at y~1.75;
// knee bone at y=1.592 while the knee mesh is at y~0.55). At bind the
// jointMatrices are identity so the model looks right, but ANY bone
// rotation swings the verts around a mirrored pivot and stretches the
// limbs (proven numerically: a fingertip at bind (0.851, 1.377) lands at
// (1.144, 0.354) after a 65-degree shoulder rotation — exactly the
// mirrored-pivot rotation; see proof/skintest.cjs + renders/skintest.json).
// That is a CONVERTER defect (shared skeleton template — Bret '97 shows
// identical bone positions), not a pose-code bug: the jointMatrices are
// pure rotations (orthogonality error ~1e-8 across all 203 bones). So the
// proof renders in bind pose and the finding goes to the converter lane.
// The customization ops are all clearly visible in bind pose.
//
// The shooter (shoot.cjs) drives this page stage by stage:
//   window.__proof.ready  — true once Albert + the brick's data are loaded
//   window.runStage(i)    — performs stage i, re-renders, returns the ops
//   window.setCamera(name) — 'full' | 'head' | 'chest' | 'wrist'
//   window.__proof.results — every stage's op results (asserted by shoot)
(function () {
  'use strict';
  var W = 900, H = 1200;
  var ALBERT = 'proof/assets/locomotive_albert_1999.glb';
  // Bret '97 (NOT '96): the '96 GLB is a static export with skin refs but
  // no JOINTS_0/WEIGHTS_0 — three r128's GLTFLoader crashes on it. The '97
  // file is properly skinned. Same pink/black Hart look.
  var BRET = 'proof/assets/bret_hart_1997.glb';
  var LOGO = 'proof/assets/shirt_lucha.png';

  window.__proof = { ready: false, error: null, results: {}, log: [] };
  function log(msg) {
    window.__proof.log.push(msg);
    try { console.log('[proof] ' + msg); } catch (e) {}
    var hud = document.getElementById('hud');
    if (hud) hud.textContent = 'BANNON_CUSTOMIZE proof — ' + msg;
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
  // Model-facing direction, confirmed from the stage-0 render (2K26 GLBs
  // face +Z after the converter). Cameras sit on this side.
  var FACING = new THREE.Vector3(0, 0, 1);

  function meshByName(name) {
    // Skip hidden meshes: after a part swap the fighter's own mesh
    // (hidden) and the donor mesh (visible) share a name — the live
    // one is the visible one.
    var found = null;
    fighter.model.traverse(function (o) {
      if (!found && o.isMesh && o.name === name && o.visible !== false) found = o;
    });
    return found;
  }
  function boneByName(name) {
    var found = null;
    fighter.model.traverse(function (o) { if (!found && o.isBone && o.name === name) found = o; });
    return found;
  }
  function meshCenter(name) {
    var m = meshByName(name);
    if (!m) return null;
    return new THREE.Box3().setFromObject(m).getCenter(new THREE.Vector3());
  }

  function render() {
    renderer.render(scene, camera);
  }

  function setCamera(name) {
    if (!modelBox) return;
    var c = modelBox.getCenter(new THREE.Vector3());
    var size = modelBox.getSize(new THREE.Vector3());
    var target = c.clone(), pos = c.clone();
    if (name === 'full') {
      target.set(c.x, c.y, c.z);
      pos.set(c.x, c.y + 0.05, c.z + Math.max(size.y * 1.75, 3.2));
    } else if (name === 'wide') {
      // Same framing as 'full', pulled back 1.45x: the height/weight
      // stages grow the model, and the wider shot keeps it in frame.
      target.set(c.x, c.y, c.z);
      pos.set(c.x, c.y + 0.05, c.z + Math.max(size.y * 1.75, 3.2) * 1.45);
    } else if (name === 'head') {
      var hc = meshCenter('M_Head') || new THREE.Vector3(c.x, c.y + size.y * 0.42, c.z);
      target.copy(hc);
      pos.copy(hc).addScaledVector(FACING, 1.0).add(new THREE.Vector3(0, 0.05, 0));
    } else if (name === 'outfit') {
      var oc = meshCenter('M_Outfit') || c;
      target.copy(oc);
      pos.copy(oc).addScaledVector(FACING, 1.6);
    } else if (name === 'wrist') {
      var wc = meshCenter('M_R_Wrist') || meshCenter('M_L_Wrist') || c;
      target.copy(wc);
      pos.copy(wc).addScaledVector(FACING, 0.9).add(new THREE.Vector3(0.1, 0.05, 0));
    }
    camera.position.copy(pos);
    camera.lookAt(target);
    render();
  }
  window.setCamera = setCamera;

  // Diagnostic hook (workdir only — the proof page is not shipped):
  // lets a diagnostic script sample uvAtPoint and dump textures.
  window.__diag = {
    fighter: function () { return fighter; },
    meshByName: meshByName,
    render: render,
    camera: function () { return camera; },
    // Data URL of a mesh's current map image (the composited canvas after
    // a logo/paint op, the pristine image before). Lets the diagnostic
    // SEE where a logo landed on the texture.
    mapDataUrl: function (meshName) {
      var m = meshByName(meshName);
      if (!m || !m.material || !m.material.map || !m.material.map.image) return null;
      var img = m.material.map.image;
      try {
        if (img.toDataURL) return img.toDataURL('image/png');
        var c = document.createElement('canvas');
        c.width = img.width; c.height = img.height;
        c.getContext('2d').drawImage(img, 0, 0);
        return c.toDataURL('image/png');
      } catch (e) { return null; }
    }
  };

  // ---- stages ----
  // Each stage returns its op results; the shooter asserts ok === true.
  var stages = [
    { name: 'before', run: function () { return Promise.resolve({ ok: true }); } },
    { name: 'outfit', run: function () {
      return BANNON_CUSTOMIZE.setPart(fighter, 'OUTFITS', BRET).then(function (r) {
        log('outfit swap: ' + JSON.stringify(r));
        return r;
      });
    } },
    { name: 'color', run: function () {
      var r = BANNON_CUSTOMIZE.setColor(fighter, 'WRIST', 0xff0000);
      log('wrist color: ' + JSON.stringify(r));
      return Promise.resolve(r);
    } },
    { name: 'logo', run: function () {
      // The logo goes on the OUTFIT (Bret's tights after the swap) — the
      // first proof run put it on M_Body, where the singlet covers it.
      // Placement uses the engine's uvAtPoint with an explicit ray: aim
      // at the front of the tights' waistband (y ~1.08 m on Albert)
      // and cast straight back, so the ray's first hit is the waistband
      // front. (Two earlier approaches failed: the region centre maps
      // to an arbitrary texel because the tights' front region spans
      // the WHOLE texture, and nearest-vertex aiming resolved to an
      // inner-thigh vertex, then a chest-strap vertex — see
      // docs/2K26-CUSTOMIZE.md. The raycast is the correct primitive:
      // it returns the UV of the surface the aim actually faces.)
      var mesh = meshByName('M_Outfit');
      var place = { u: 0.5, v: 0.5, w: 0.25, h: 0.25 };
      if (mesh) {
        var box = new THREE.Box3().setFromObject(mesh);
        var aim = new THREE.Vector3(
          (box.min.x + box.max.x) / 2, 1.08, box.max.z + 0.5);
        var at = BANNON_CUSTOMIZE.uvAtPoint(fighter, 'M_Outfit', aim,
          { x: 0, y: 0, z: -1 });
        log('logo aim: ' + JSON.stringify({ x: +aim.x.toFixed(2), y: +aim.y.toFixed(2),
          z: +aim.z.toFixed(2) }) + ' uv: ' + JSON.stringify(at));
        if (at) place = { u: at.u, v: at.v, w: 0.25, h: 0.25 };
      }
      return BANNON_CUSTOMIZE.addLogo(fighter, 'M_Outfit', LOGO, place).then(function (r) {
        log('outfit logo: ' + JSON.stringify(r));
        return r;
      });
    } },
    { name: 'paint', run: function () {
      return BANNON_CUSTOMIZE.setFacePaint(fighter, 'vpw2_02').then(function (r) {
        log('face paint: ' + JSON.stringify(r));
        return r;
      });
    } },
    { name: 'faded', run: function () {
      var r = BANNON_CUSTOMIZE.setPaintOpacity(fighter, 0.5);
      log('paint faded to 50%: ' + JSON.stringify(r));
      return Promise.resolve(r);
    } },
    { name: 'name', run: function () {
      var r = BANNON_CUSTOMIZE.setName(fighter, 'Locomotive Prime');
      log('renamed: ' + JSON.stringify(r) + ' (getName: ' + BANNON_CUSTOMIZE.getName(fighter) + ')');
      return Promise.resolve(r);
    } },
    { name: 'height', run: function () {
      // Albert measures ~1.96 m in GLB units; 2.30 m is a clearly
      // visible ~18% growth in the same camera framing.
      var r = BANNON_CUSTOMIZE.setHeight(fighter, 2.30);
      log('height: ' + JSON.stringify(r));
      return Promise.resolve(r);
    } },
    { name: 'weight', run: function () {
      // 180 kg from a 100 kg base: sqrt(1.8) = 1.34x chest/hips width.
      var r = BANNON_CUSTOMIZE.setWeight(fighter, 180, 100);
      log('weight: ' + JSON.stringify(r));
      return Promise.resolve(r);
    } },
    { name: 'sculpt', run: function () {
      // Albert carries no morph targets (verified: 0 on the GLB), so the
      // honest result is ok:true + applied:false + 'no-morph-targets' —
      // the state is recorded and would land on a morph-capable model.
      var face = BANNON_CUSTOMIZE.setFaceSculpt(fighter, 'faceJawW', 1.5);
      var body = BANNON_CUSTOMIZE.setBodySculpt(fighter, 'chest', 1.5);
      log('sculpt face: ' + JSON.stringify(face));
      log('sculpt body: ' + JSON.stringify(body));
      return Promise.resolve({ ok: face.ok && body.ok, face: face, body: body });
    } },
    { name: 'reset', run: function () {
      var r = BANNON_CUSTOMIZE.reset(fighter);
      log('reset: ' + JSON.stringify(r) +
        ' (name now: ' + BANNON_CUSTOMIZE.getName(fighter) +
        ', height: ' + JSON.stringify(BANNON_CUSTOMIZE.getHeight(fighter)) +
        ', weight: ' + JSON.stringify(BANNON_CUSTOMIZE.getWeight(fighter)) + ')');
      return Promise.resolve(r);
    } },
  ];

  var currentStage = -1;
  window.runStage = function (i) {
    if (i < 0 || i >= stages.length) return Promise.resolve({ ok: false, reason: 'no-such-stage' });
    if (i <= currentStage) return Promise.resolve({ ok: true, skipped: true });
    // Run every stage up to i in order (stages build on each other).
    var chain = Promise.resolve(null);
    for (var s = currentStage + 1; s <= i; s++) {
      (function (n) {
        chain = chain.then(function () {
          log('stage ' + n + ': ' + stages[n].name);
          return stages[n].run().then(function (r) {
            window.__proof.results[stages[n].name] = r;
            return r;
          });
        });
      })(s);
    }
    return chain.then(function () {
      currentStage = i;
      fighter.model.updateMatrixWorld(true, true);
      render();
      return window.__proof.results[stages[i].name];
    });
  };

  // ---- boot ----
  function boot() {
    log('loading Albert…');
    new THREE.GLTFLoader().load(ALBERT, function (gltf) {
      try {
        fighter = { model: gltf.scene, modelUrl: ALBERT, name: 'Locomotive' };
        scene.add(gltf.scene);
        // Bind pose (see the header note on the Y-mirrored skeleton).
        modelBox = new THREE.Box3().setFromObject(gltf.scene);
        setCamera('full');
        log('Albert loaded (' + BANNON_CUSTOMIZE.meshesOn(fighter).length + ' meshes)');
        BANNON_CUSTOMIZE.loadData().then(function (status) {
          log('data loaded: ' + JSON.stringify(status));
          window.__proof.status = status;
          window.__proof.ready = true;
        }).catch(function (e) {
          window.__proof.error = 'loadData failed: ' + e;
          log(window.__proof.error);
        });
      } catch (e) {
        window.__proof.error = 'boot failed: ' + (e && e.message || e);
        log(window.__proof.error);
      }
    }, undefined, function (e) {
      window.__proof.error = 'GLB load failed: ' + (e && e.message || e);
      log(window.__proof.error);
    });
  }
  boot();
})();
