// jointmat.cjs — decisive test for the pose stretch: after rotating the
// shoulder bone, is the shoulder's jointMatrix (boneWorld * IBM) still a
// pure rotation (orthogonal, det +1)? If not, the IBMs are inconsistent
// with the bone matrices and every pose shears — a converter defect.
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
window.__jm = { done: false };
function boneByName(root, name) {
  var found = null;
  root.traverse(function (o) { if (!found && o.isBone && o.name === name) found = o; });
  return found;
}
function analyze(J) {
  var e = J.elements;
  // rotation part orthogonality: R * R^T should be I
  var r = [[e[0], e[4], e[8]], [e[1], e[5], e[9]], [e[2], e[6], e[10]]];
  var maxErr = 0;
  for (var i = 0; i < 3; i++) for (var j = 0; j < 3; j++) {
    var dot = r[i][0] * r[j][0] + r[i][1] * r[j][1] + r[i][2] * r[j][2];
    var want = i === j ? 1 : 0;
    maxErr = Math.max(maxErr, Math.abs(dot - want));
  }
  var det = J.determinant();
  return { orthoErr: maxErr, det: det,
    trans: [e[12].toFixed(3), e[13].toFixed(3), e[14].toFixed(3)] };
}
new THREE.GLTFLoader().load('proof/assets/locomotive_albert_1999.glb', function (gltf) {
  var skinned = null;
  gltf.scene.traverse(function (o) { if (!skinned && o.isSkinnedMesh) skinned = o; });
  var skel = skinned.skeleton;
  var idx = skel.bones.findIndex(function (b) { return b.name === 'J_Shoulder_L'; });
  var bone = skel.bones[idx];
  var ibm = skel.boneInverses[idx];
  var out = {};
  gltf.scene.updateMatrixWorld(true, true);
  var Jbind = new THREE.Matrix4().multiplyMatrices(bone.matrixWorld, ibm);
  out.bind = analyze(Jbind);
  out.bindIsIdentity = Jbind.elements.every(function (v, i) {
    return Math.abs(v - (i % 5 === 0 ? 1 : 0)) < 1e-4; });
  // rotate the shoulder 65 deg about world Z (same as the proof pose)
  bone.updateWorldMatrix(true, false);
  var parentInv = new THREE.Matrix4().copy(bone.parent.matrixWorld).invert();
  var r = new THREE.Matrix4().makeRotationAxis(new THREE.Vector3(0, 0, 1), -1.13);
  var newWorld = r.multiply(bone.matrixWorld);
  var newLocal = parentInv.multiply(newWorld);
  var pos = new THREE.Vector3(), quat = new THREE.Quaternion(), scl = new THREE.Vector3();
  newLocal.decompose(pos, quat, scl);
  bone.quaternion.copy(quat);
  gltf.scene.updateMatrixWorld(true, true);
  var Jpose = new THREE.Matrix4().multiplyMatrices(bone.matrixWorld, ibm);
  out.posed = analyze(Jpose);
  // also: where does the jointMatrix send a wrist-area vertex?
  var wristV = new THREE.Vector3(0.85, 1.45, 0.05);
  out.wristVertAfterPose = wristV.clone().applyMatrix4(Jpose).toArray().map(function (v) { return v.toFixed(3); });
  // and the elbow bone's jointMatrix
  var eIdx = skel.bones.findIndex(function (b) { return b.name === 'J_Elbow_L'; });
  var eBone = skel.bones[eIdx];
  var eJ = new THREE.Matrix4().multiplyMatrices(eBone.matrixWorld, skel.boneInverses[eIdx]);
  out.elbowPosed = analyze(eJ);
  window.__jm = { done: true, out: out };
}, undefined, function (e) { window.__jm = { done: true, error: String(e) }; });
</script></body></html>`;

(async () => {
  const server = http.createServer((req, res) => {
    try {
      const urlPath = decodeURIComponent(new URL(req.url, 'http://x').pathname);
      if (urlPath === '/jm.html') { res.writeHead(200, { 'Content-Type': 'text/html' }); res.end(PAGE); return; }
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
  const page = await browser.newPage();
  page.on('pageerror', (e) => console.log('[pageerror] ' + e.message));
  await page.goto('http://127.0.0.1:' + port + '/jm.html', { waitUntil: 'load', timeout: 60000 });
  await page.waitForFunction(() => window.__jm && window.__jm.done, null, { timeout: 120000 });
  console.log(JSON.stringify(await page.evaluate(() => window.__jm), null, 1));
  await browser.close();
  server.close();
})().catch((e) => { console.error('jointmat crashed:', e); process.exit(2); });
