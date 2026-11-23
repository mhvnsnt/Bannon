// axistest.cjs — what do the spine-chain bones' local axes map to in world
// space? (The weight scales had zero effect on band widths, which means
// local x/z are NOT world x/z.) Also re-measures band widths in x/y/z
// under a hips-only scale, with torso-only bands (arms excluded).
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
window.__ax = { done: false };
function boneByName(root, name) {
  var found = null;
  root.traverse(function (o) { if (!found && o.isBone && o.name === name) found = o; });
  return found;
}
new THREE.GLTFLoader().load('proof/assets/locomotive_albert_1999.glb', function (gltf) {
  var out = { axes: {} };
  var scene = gltf.scene;
  scene.updateMatrixWorld(true, true);
  ['J_Hips', 'J_Spine1', 'J_Spine2', 'J_Chest', 'J_Neck', 'J_Head',
   'J_Shoulder_L', 'J_Elbow_L'].forEach(function (nm) {
    var b = boneByName(scene, nm);
    if (!b) { out.axes[nm] = 'missing'; return; }
    var e = b.matrixWorld.elements;
    // columns of the rotation part = local X/Y/Z in world space
    function col(i) {
      var v = new THREE.Vector3(e[i], e[i + 4], e[i + 8]).normalize();
      return [+v.x.toFixed(2), +v.y.toFixed(2), +v.z.toFixed(2)];
    }
    out.axes[nm] = { localXworld: col(0), localYworld: col(1), localZworld: col(2) };
  });
  // Band widths in x/y/z, torso-only (|x| < 0.4 for torso bands).
  var body = null;
  scene.traverse(function (o) { if (!body && o.isSkinnedMesh && o.name === 'M_Body') body = o; });
  var skel = body.skeleton;
  var pos = body.geometry.attributes.position;
  var joint = body.geometry.attributes.skinIndex;
  var weight = body.geometry.attributes.skinWeight;
  var n = pos.count;
  var BANDS = { chest: [1.30, 1.55, 0.4], belly: [1.00, 1.30, 0.4], hips: [0.80, 1.00, 0.4],
                head: [1.60, 1.95, 0.2], thigh: [0.55, 0.80, 0.4] };
  var bandIdx = {};
  Object.keys(BANDS).forEach(function (b) { bandIdx[b] = []; });
  for (var j = 0; j < n; j++) {
    var yy = pos.getY(j), xx = pos.getX(j);
    for (var b in BANDS) {
      if (yy >= BANDS[b][0] && yy < BANDS[b][1] && Math.abs(xx) < BANDS[b][2]) {
        bandIdx[b].push(j); break;
      }
    }
  }
  function jointMatrices() {
    return skel.bones.map(function (bone, idx) {
      return new THREE.Matrix4().multiplyMatrices(bone.matrixWorld, skel.boneInverses[idx]);
    });
  }
  function measure(jms) {
    var res = {};
    for (var b in BANDS) {
      var mn = [Infinity, Infinity, Infinity], mx = [-Infinity, -Infinity, -Infinity];
      var idxs = bandIdx[b];
      for (var ii = 0; ii < idxs.length; ii++) {
        var vi = idxs[ii];
        var v = [pos.getX(vi), pos.getY(vi), pos.getZ(vi)];
        var s = [0, 0, 0];
        for (var k = 0; k < 4; k++) {
          var w = weight.array[vi * 4 + k];
          if (w < 0.001) continue;
          var e = jms[joint.array[vi * 4 + k]].elements;
          for (var r = 0; r < 3; r++) {
            s[r] += w * (e[r] * v[0] + e[r + 4] * v[1] + e[r + 8] * v[2] + e[r + 12]);
          }
        }
        for (var a = 0; a < 3; a++) {
          if (s[a] < mn[a]) mn[a] = s[a];
          if (s[a] > mx[a]) mx[a] = s[a];
        }
      }
      res[b] = { x: +(mx[0] - mn[0]).toFixed(3), y: +(mx[1] - mn[1]).toFixed(3),
                 z: +(mx[2] - mn[2]).toFixed(3), n: idxs.length };
    }
    return res;
  }
  out.baseline = measure(jointMatrices());
  var F = 1.3416407864998738;
  var hips = boneByName(scene, 'J_Hips');
  hips.scale.set(F, 1, F); // current implementation: local x/z
  scene.updateMatrixWorld(true, true);
  out.hips_localXZ = measure(jointMatrices());
  hips.scale.set(1, 1, 1);
  // Try: scale the axes that map to world X/Z per the measured mapping.
  // (Filled in after reading the axes output — this run just reports.)
  window.__ax = { done: true, out: out };
}, undefined, function (e) { window.__ax = { done: true, error: String(e) }; });
</script></body></html>`;

(async () => {
  const server = http.createServer((req, res) => {
    try {
      const urlPath = decodeURIComponent(new URL(req.url, 'http://x').pathname);
      if (urlPath === '/ax.html') { res.writeHead(200, { 'Content-Type': 'text/html' }); res.end(PAGE); return; }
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
  await page.goto('http://127.0.0.1:' + port + '/ax.html', { waitUntil: 'load', timeout: 60000 });
  await page.waitForFunction(() => window.__ax && window.__ax.done, null, { timeout: 120000 });
  const st = await page.evaluate(() => window.__ax);
  console.log(JSON.stringify(st, null, 1));
  await browser.close();
  server.close();
})().catch((e) => { console.error('axistest crashed:', e); process.exit(2); });
