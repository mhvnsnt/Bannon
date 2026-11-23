// poseshot.cjs — render Albert after exactly ONE shoulder pose (65°) and
// screenshot it. Decides whether the stretched arms in the proof were the
// double application of pose() (boot + runStage) or the skeleton itself.
const fs = require('fs');
const path = require('path');
const http = require('http');
const { chromium } = require('playwright-core');

const WORKDIR = path.resolve(__dirname, '..');
const MIME = { '.html': 'text/html', '.js': 'text/javascript', '.json': 'application/json',
  '.png': 'image/png', '.glb': 'model/gltf-binary' };

const PAGE = `<!DOCTYPE html><html><head><meta charset="utf-8"><base href="/">
<style>html,body{margin:0;background:#22222a}</style>
<script src="proof/vendor/three.min.js"></script>
<script src="proof/vendor/GLTFLoader.js"></script></head><body>
<script>
window.__ps = { done: false };
var renderer = new THREE.WebGLRenderer({ antialias: true, preserveDrawingBuffer: true });
renderer.setSize(900, 1200);
renderer.outputEncoding = THREE.sRGBEncoding;
document.body.appendChild(renderer.domElement);
var scene = new THREE.Scene();
scene.background = new THREE.Color(0x22222a);
var camera = new THREE.PerspectiveCamera(40, 900 / 1200, 0.05, 100);
scene.add(new THREE.HemisphereLight(0xffffff, 0x444455, 0.95));
var key = new THREE.DirectionalLight(0xffffff, 0.95);
key.position.set(2, 4, 4);
scene.add(key);
function boneByName(root, name) {
  var found = null;
  root.traverse(function (o) { if (!found && o.isBone && o.name === name) found = o; });
  return found;
}
function rotateBoneWorld(bone, axis, angle) {
  bone.updateWorldMatrix(true, false);
  // Rotate about the bone's own pivot, NOT the world origin: R x boneWorld
  // orbits the joint itself and stretches the blended shoulder verts.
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
new THREE.GLTFLoader().load('proof/assets/locomotive_albert_1999.glb', function (gltf) {
  scene.add(gltf.scene);
  var fwd = new THREE.Vector3(0, 0, 1);
  // EXACTLY ONE pose application.
  rotateBoneWorld(boneByName(gltf.scene, 'J_Shoulder_L'), fwd, -1.13);
  rotateBoneWorld(boneByName(gltf.scene, 'J_Shoulder_R'), fwd, 1.13);
  gltf.scene.updateMatrixWorld(true, true);
  var box = new THREE.Box3().setFromObject(gltf.scene);
  var c = box.getCenter(new THREE.Vector3());
  var size = box.getSize(new THREE.Vector3());
  camera.position.set(c.x, c.y + 0.05, c.z + Math.max(size.y * 1.75, 3.2));
  camera.lookAt(c);
  renderer.render(scene, camera);
  window.__ps = { done: true };
}, undefined, function (e) { window.__ps = { done: true, error: String(e) }; });
</script></body></html>`;

(async () => {
  const server = http.createServer((req, res) => {
    try {
      const urlPath = decodeURIComponent(new URL(req.url, 'http://x').pathname);
      if (urlPath === '/ps.html') { res.writeHead(200, { 'Content-Type': 'text/html' }); res.end(PAGE); return; }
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
  const page = await browser.newPage({ viewport: { width: 900, height: 1200 } });
  page.on('pageerror', (e) => console.log('[pageerror] ' + e.message));
  await page.goto('http://127.0.0.1:' + port + '/ps.html', { waitUntil: 'load', timeout: 60000 });
  await page.waitForFunction(() => window.__ps && window.__ps.done, null, { timeout: 120000 });
  await page.waitForTimeout(500);
  await page.screenshot({ path: path.join(WORKDIR, 'renders', 'posetest-one-pose.png'), timeout: 120000 });
  console.log('shot renders/posetest-one-pose.png');
  await browser.close();
  server.close();
})().catch((e) => { console.error('poseshot crashed:', e); process.exit(2); });
