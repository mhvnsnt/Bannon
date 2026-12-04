// skintest.cjs — pin down the arm stretch: for every bone in the left arm
// chain, check the posed jointMatrix (boneWorld x IBM) for orthogonality;
// CPU-skin sample arm verts with the FULL shader formula (bindMatrix
// sandwich) and with jointMatrix alone, and compare against the skeleton's
// own boneMatrices (what the renderer actually uses).
const fs = require('fs');
const path = require('path');
const http = require('http');
const { chromium } = require('playwright-core');

const WORKDIR = path.resolve(__dirname, '..');
const MIME = { '.html': 'text/html', '.js': 'text/javascript', '.json': 'application/json',
  '.png': 'image/png', '.glb': 'model/gltf-binary' };

const PAGE = `<!DOCTYPE html><html><head><meta charset="utf-8"><base href="/">
<script src="proof/vendor/three.min.js"></script>
<script src="proof/vendor/GLTFLoader.js"></script></head><body>
<script>
window.__st = { done: false };
function boneByName(root, name) {
  var found = null;
  root.traverse(function (o) { if (!found && o.isBone && o.name === name) found = o; });
  return found;
}
function rotateBoneWorld(bone, axis, angle) {
  bone.updateWorldMatrix(true, false);
  var pivot = new THREE.Vector3().setFromMatrixPosition(bone.matrixWorld);
  var parentInv = new THREE.Matrix4().copy(bone.parent.matrixWorld).invert();
  var r = new THREE.Matrix4().makeRotationAxis(axis, angle);
  var t1 = new THREE.Matrix4().makeTranslation(pivot.x, pivot.y, pivot.z);
  var t2 = new THREE.Matrix4().makeTranslation(-pivot.x, -pivot.y, -pivot.z);
  var newWorld = t1.multiply(r).multiply(t2).multiply(bone.matrixWorld);
  var newLocal = parentInv.multiply(newWorld);
  var pos = new THREE.Vector3(), quat = new THREE.Quaternion(), scl = new THREE.Vector3();
  newLocal.decompose(pos, quat, scl);
  bone.quaternion.copy(quat);
  bone.updateMatrixWorld(true, true);
}
function orthoErr(m) {
  // max |R^T R - I| over the 3x3 block + determinant
  var e = m.elements, maxErr = 0, det = m.determinant();
  for (var i = 0; i < 3; i++) for (var j = 0; j < 3; j++) {
    var s = 0;
    for (var k = 0; k < 3; k++) s += e[k * 4 + i] * e[k * 4 + j];
    var want = (i === j) ? 1 : 0;
    maxErr = Math.max(maxErr, Math.abs(s - want));
  }
  return { orthoErr: maxErr, det: det };
}
new THREE.GLTFLoader().load('proof/assets/locomotive_albert_1999.glb', function (gltf) {
  var out = {};
  var scene = gltf.scene;
  scene.updateMatrixWorld(true, true);
  var body = null;
  scene.traverse(function (o) { if (!body && o.isSkinnedMesh && o.name === 'M_Body') body = o; });
  if (!body) { window.__st = { done: true, error: 'no M_Body' }; return; }
  var skel = body.skeleton;
  // SWEEP EVERY bone in the skeleton; report only offenders (orthoErr > 1e-5
  // or |det-1| > 1e-4). The H_* helper bones were missed by the first chain
  // regex and are prime suspects (elbow verts are dominated by H_Delt/H_Ebw).
  var chain = skel.bones.map(function (b) { return b.name; });
  function jointMatrix(bone) {
    var idx = skel.bones.indexOf(bone);
    return new THREE.Matrix4().multiplyMatrices(bone.matrixWorld, skel.boneInverses[idx]);
  }
  function sweep() {
    var bad = {}, n = 0, worst = 0, worstName = null;
    chain.forEach(function (nm) {
      var b = boneByName(scene, nm);
      if (!b) return;
      n++;
      var o = orthoErr(jointMatrix(b));
      if (o.orthoErr > worst) { worst = o.orthoErr; worstName = nm; }
      if (o.orthoErr > 1e-5 || Math.abs(o.det - 1) > 1e-4) bad[nm] = o;
    });
    return { tested: n, offenders: bad, offenderCount: Object.keys(bad).length,
             worst: worst, worstName: worstName };
  }
  out.bindChain = sweep();
  // bindMatrix of the mesh: is it identity?
  out.bindMatrix = body.bindMatrix.elements.map(function (v) { return +v.toFixed(4); });
  out.bindMatrixIsIdentity = body.bindMatrix.elements.every(function (v, i) {
    return Math.abs(v - (i % 5 === 0 ? 1 : 0)) < 1e-6;
  });
  // sample arm verts: pick verts from M_Body geometry by bind position
  var pos = body.geometry.attributes.position;
  var joint = body.geometry.attributes.skinIndex;
  var weight = body.geometry.attributes.skinWeight;
  function pick(pred) {
    for (var i = 0; i < pos.count; i++) {
      var x = pos.getX(i), y = pos.getY(i), z = pos.getZ(i);
      if (pred(x, y, z)) return i;
    }
    return -1;
  }
  var samples = {
    shoulderCap: pick(function (x, y) { return x > 0.25 && x < 0.35 && y > 0.55 && y < 0.75; }),
    upperArm: pick(function (x, y) { return x > 0.35 && x < 0.45 && y > 0.55 && y < 0.78; }),
    elbow: pick(function (x, y) { return x > 0.44 && x < 0.52 && y > 0.55 && y < 0.78; }),
    forearm: pick(function (x, y) { return x > 0.55 && x < 0.65 && y > 0.58 && y < 0.80; }),
    wrist: pick(function (x, y) { return x > 0.66 && x < 0.74 && y > 0.60 && y < 0.82; }),
    fingertip: pick(function (x) { return x > 0.85; })
  };
  function vertInfo(i) {
    if (i < 0) return null;
    var bones = [], wsum = 0;
    for (var k = 0; k < 4; k++) {
      var w = weight.array[i * 4 + k];
      var j = joint.array[i * 4 + k];
      wsum += w;
      if (w > 0.001) bones.push({ bone: skel.bones[j] ? skel.bones[j].name : ('?' + j), w: +w.toFixed(3) });
    }
    return { bind: [+pos.getX(i).toFixed(3), +pos.getY(i).toFixed(3), +pos.getZ(i).toFixed(3)],
             bones: bones, weightSum: +wsum.toFixed(4) };
  }
  out.samples = {};
  Object.keys(samples).forEach(function (k) { out.samples[k] = vertInfo(samples[k]); });
  // ---- pose: shoulders only, exactly like poseshot ----
  var fwd = new THREE.Vector3(0, 0, 1);
  rotateBoneWorld(boneByName(scene, 'J_Shoulder_L'), fwd, -1.13);
  rotateBoneWorld(boneByName(scene, 'J_Shoulder_R'), fwd, 1.13);
  scene.updateMatrixWorld(true, true);
  skel.update();
  out.posedChain = sweep();
  // Per-bone attribution for the fingertip: apply EACH influencing bone's
  // jointMatrix alone to the bind vert, to see which bone's transform
  // produces the stretch.
  (function () {
    var i = samples.fingertip;
    if (i < 0) return;
    var v = new THREE.Vector3(pos.getX(i), pos.getY(i), pos.getZ(i));
    out.fingertipPerBone = [];
    for (var k = 0; k < 4; k++) {
      var w = weight.array[i * 4 + k];
      if (w < 0.001) continue;
      var j = joint.array[i * 4 + k];
      var bone = skel.bones[j];
      var t = v.clone().applyMatrix4(jointMatrix(bone));
      out.fingertipPerBone.push({
        bone: bone ? bone.name : ('?' + j), w: +w.toFixed(3),
        alone: [+t.x.toFixed(3), +t.y.toFixed(3), +t.z.toFixed(3)],
        jmOrtho: +orthoErr(jointMatrix(bone)).orthoErr.toExponential(2)
      });
    }
  })();
  // CPU skin the samples two ways: full shader formula (bindMatrix sandwich)
  // and jointMatrix alone. Also compare skeleton.boneMatrices vs computed.
  var bindInv = new THREE.Matrix4().copy(body.bindMatrix).invert();
  function skin(i, useBind) {
    if (i < 0) return null;
    var v = new THREE.Vector3(pos.getX(i), pos.getY(i), pos.getZ(i));
    var acc = new THREE.Vector3(0, 0, 0);
    var vin = v.clone();
    if (useBind) vin.applyMatrix4(body.bindMatrix);
    for (var k = 0; k < 4; k++) {
      var w = weight.array[i * 4 + k];
      if (w < 0.001) continue;
      var j = joint.array[i * 4 + k];
      var jm = jointMatrix(skel.bones[j]);
      var t = vin.clone().applyMatrix4(jm).multiplyScalar(w);
      acc.add(t);
    }
    if (useBind) acc.applyMatrix4(bindInv);
    // mesh world transform (identity here, but apply for completeness)
    acc.applyMatrix4(body.matrixWorld);
    return [+acc.x.toFixed(3), +acc.y.toFixed(3), +acc.z.toFixed(3)];
  }
  out.skinned = {};
  Object.keys(samples).forEach(function (k) {
    out.skinned[k] = { full: skin(samples[k], true), noBind: skin(samples[k], false) };
  });
  // skeleton boneMatrices vs computed jointMatrix for the shoulder
  var shIdx = skel.bones.indexOf(boneByName(scene, 'J_Shoulder_L'));
  var bm = Array.prototype.slice.call(skel.boneMatrices, shIdx * 16, shIdx * 16 + 16);
  var jm = jointMatrix(boneByName(scene, 'J_Shoulder_L')).elements;
  var maxDiff = 0;
  for (var d = 0; d < 16; d++) maxDiff = Math.max(maxDiff, Math.abs(bm[d] - jm[d]));
  out.shoulderBoneMatrixVsComputed = +maxDiff.toExponential(2);
  window.__st = { done: true, out: out };
}, undefined, function (e) { window.__st = { done: true, error: String(e) }; });
</script></body></html>`;

(async () => {
  const server = http.createServer((req, res) => {
    try {
      const urlPath = decodeURIComponent(new URL(req.url, 'http://x').pathname);
      if (urlPath === '/st.html') { res.writeHead(200, { 'Content-Type': 'text/html' }); res.end(PAGE); return; }
      const file = path.join(WORKDIR, urlPath);
      if (!file.startsWith(WORKDIR) || !fs.existsSync(file)) { res.writeHead(404); res.end('nf'); return; }
      res.writeHead(200, { 'Content-Type': MIME[path.extname(file)] || 'application/octet-stream' });
      fs.createReadStream(file).pipe(res);
    } catch (e) { res.writeHead(500); res.end(String(e)); }
  });
  await new Promise((r) => server.listen(0, '127.0.0.1', r));
  const port = server.address().port;
  const exe = path.join(process.env.HOME, '.cache', 'ms-playwright', 'chromium-1255', 'chrome-linux64', 'chrome');
  const browser = await chromium.launch({ executablePath: exe, args: ['--no-sandbox', '--disable-gpu', '--use-gl=swiftshader'] });
  const page = await browser.newPage({ viewport: { width: 800, height: 600 } });
  page.on('pageerror', (e) => console.log('[pageerror] ' + e.message));
  await page.goto('http://127.0.0.1:' + port + '/st.html', { waitUntil: 'load', timeout: 60000 });
  await page.waitForFunction(() => window.__st && window.__st.done, null, { timeout: 120000 });
  const st = await page.evaluate(() => window.__st);
  console.log(JSON.stringify(st, null, 1));
  await browser.close();
  server.close();
})().catch((e) => { console.error('skintest crashed:', e); process.exit(2); });
