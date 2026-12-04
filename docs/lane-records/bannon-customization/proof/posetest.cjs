// posetest.cjs — measure what the proof pose does to Albert's arms:
// bone hierarchy, wrist world positions, arm mesh bounds, before/after
// one pose and after a second pose (the shooter calls pose() twice).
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
window.__pt = { done: false };
function boneByName(root, name) {
  var found = null;
  root.traverse(function (o) { if (!found && o.isBone && o.name === name) found = o; });
  return found;
}
function rotateBoneWorld(bone, axis, angle) {
  bone.updateWorldMatrix(true, false);
  var parentInv = new THREE.Matrix4().copy(bone.parent.matrixWorld).invert();
  var r = new THREE.Matrix4().makeRotationAxis(axis, angle);
  var newWorld = r.multiply(bone.matrixWorld);
  var newLocal = parentInv.multiply(newWorld);
  var pos = new THREE.Vector3(), quat = new THREE.Quaternion(), scl = new THREE.Vector3();
  newLocal.decompose(pos, quat, scl);
  bone.quaternion.copy(quat);
  bone.updateMatrixWorld(true, true);
}
function measure(root, label) {
  var out = { label: label };
  ['J_Shoulder_L', 'J_Shoulder_R', 'J_Elbow_L', 'J_Elbow_R', 'J_Wrist_L', 'J_Wrist_R',
   'J_Hand_L', 'J_Hand_R'].forEach(function (n) {
    var b = boneByName(root, n);
    if (!b) { out[n] = 'MISSING'; return; }
    var p = new THREE.Vector3();
    b.getWorldPosition(p);
    out[n] = { parent: b.parent ? b.parent.name : null,
      pos: [p.x.toFixed(3), p.y.toFixed(3), p.z.toFixed(3)] };
  });
  var body = null;
  root.traverse(function (o) { if (!body && o.isMesh && o.name === 'M_Body') body = o; });
  if (body) {
    var box = new THREE.Box3().setFromObject(body);
    out.bodyBox = { min: box.min.toArray().map(function (v) { return v.toFixed(3); }),
      max: box.max.toArray().map(function (v) { return v.toFixed(3); }) };
  }
  return out;
}
new THREE.GLTFLoader().load('proof/assets/locomotive_albert_1999.glb', function (gltf) {
  var root = gltf.scene;
  var fwd = new THREE.Vector3(0, 0, 1);
  var results = [];
  results.push(measure(root, 'bind'));
  var sl = boneByName(root, 'J_Shoulder_L'), sr = boneByName(root, 'J_Shoulder_R');
  rotateBoneWorld(sl, fwd, -1.13);
  rotateBoneWorld(sr, fwd, 1.13);
  root.updateMatrixWorld(true, true);
  results.push(measure(root, 'after 1 pose'));
  rotateBoneWorld(sl, fwd, -1.13);
  rotateBoneWorld(sr, fwd, 1.13);
  root.updateMatrixWorld(true, true);
  results.push(measure(root, 'after 2 poses'));
  // hierarchy of the left arm chain
  var chain = [];
  var b = boneByName(root, 'J_Shoulder_L');
  while (b) { chain.push(b.name); b = b.parent && b.parent.isBone ? b.parent : null; }
  window.__pt = { done: true, results: results, shoulderLChain: chain };
}, undefined, function (e) { window.__pt = { done: true, error: String(e) }; });
</script></body></html>`;

(async () => {
  const server = http.createServer((req, res) => {
    try {
      const urlPath = decodeURIComponent(new URL(req.url, 'http://x').pathname);
      if (urlPath === '/pt.html') { res.writeHead(200, { 'Content-Type': 'text/html' }); res.end(PAGE); return; }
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
  await page.goto('http://127.0.0.1:' + port + '/pt.html', { waitUntil: 'load', timeout: 60000 });
  await page.waitForFunction(() => window.__pt && window.__pt.done, null, { timeout: 120000 });
  console.log(JSON.stringify(await page.evaluate(() => window.__pt), null, 1));
  await browser.close();
  server.close();
})().catch((e) => { console.error('posetest crashed:', e); process.exit(2); });
