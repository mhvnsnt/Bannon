// weighttest.cjs — which bones actually widen the torso?
//
// The proof's setWeight (J_Chest + J_Hips at 1.34x) looked too subtle.
// This script loads Albert, measures which bones carry the torso verts'
// weight, then CPU-skins M_Body under candidate bone-scale sets and
// reports the resulting band widths (chest / belly / hips / head / thigh).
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
window.__wt = { done: false };
function boneByName(root, name) {
  var found = null;
  root.traverse(function (o) { if (!found && o.isBone && o.name === name) found = o; });
  return found;
}
new THREE.GLTFLoader().load('proof/assets/locomotive_albert_1999.glb', function (gltf) {
  var out = {};
  var scene = gltf.scene;
  scene.updateMatrixWorld(true, true);
  var body = null;
  scene.traverse(function (o) { if (!body && o.isSkinnedMesh && o.name === 'M_Body') body = o; });
  if (!body) { window.__wt = { done: true, error: 'no M_Body' }; return; }
  var skel = body.skeleton;
  var pos = body.geometry.attributes.position;
  var joint = body.geometry.attributes.skinIndex;
  var weight = body.geometry.attributes.skinWeight;
  var n = pos.count;

  // --- which bones carry the torso? (verts with bind y in 0.8..1.55) ---
  var boneW = {};
  for (var i = 0; i < n; i++) {
    var y = pos.getY(i);
    if (y < 0.8 || y > 1.55) continue;
    for (var k = 0; k < 4; k++) {
      var w = weight.array[i * 4 + k];
      if (w < 0.001) continue;
      var nm = skel.bones[joint.array[i * 4 + k]].name;
      boneW[nm] = (boneW[nm] || 0) + w;
    }
  }
  var top = Object.keys(boneW).map(function (nm) { return { bone: nm, w: +boneW[nm].toFixed(1) }; })
    .sort(function (a, b) { return b.w - a.w; }).slice(0, 12);
  out.torsoBoneWeights = top;

  // --- band width measurement (bind y bands, x extent after skinning) ---
  // Torso bands clip |x| < 0.4 (arms excluded); the head band starts at
  // y 1.68 (above the trapezius) with no clip.
  var BANDS = { chest: [1.30, 1.55, 0.4], belly: [1.00, 1.30, 0.4], hips: [0.80, 1.00, 0.4],
                head: [1.68, 1.95, 99], thigh: [0.55, 0.80, 0.4] };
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
      var minX = Infinity, maxX = -Infinity;
      var idxs = bandIdx[b];
      for (var ii = 0; ii < idxs.length; ii++) {
        var vi = idxs[ii];
        var vx = pos.getX(vi), vy = pos.getY(vi), vz = pos.getZ(vi);
        var sx = 0;
        for (var k = 0; k < 4; k++) {
          var w = weight.array[vi * 4 + k];
          if (w < 0.001) continue;
          var e = jms[joint.array[vi * 4 + k]].elements;
          // x row of (JM * v)
          sx += w * (e[0] * vx + e[4] * vy + e[8] * vz + e[12]);
        }
        if (sx < minX) minX = sx;
        if (sx > maxX) maxX = sx;
      }
      res[b] = +(maxX - minX).toFixed(3);
    }
    return res;
  }
  out.baseline = measure(jointMatrices());
  var F = 1.3416407864998738; // sqrt(180/100)
  function setScale(name, sx, sy, sz) {
    var b = boneByName(scene, name);
    if (!b) return false;
    if (!b.userData._rest) b.userData._rest = b.scale.clone();
    var r = b.userData._rest;
    b.scale.set(r.x * sx, r.y * sy, r.z * sz);
    return true;
  }
  function resetScales() {
    skel.bones.forEach(function (b) {
      if (b.userData._rest) b.scale.copy(b.userData._rest);
    });
    scene.updateMatrixWorld(true, true);
  }
  function trial(label, sets) {
    resetScales();
    sets.forEach(function (s) { setScale(s[0], s[1], s[2], s[3]); });
    scene.updateMatrixWorld(true, true);
    out[label] = measure(jointMatrices());
  }
  // CORRECTED AXES (axistest.cjs): the spine bones' local X points DOWN
  // (world -Y), local Y maps to world width, local Z to world depth — so
  // widening is (1, F, F), NOT (F, 1, F). The old (F, 1, F) stretched the
  // torso taller + deeper and 1.0x wider.
  // (a) chest + hips, corrected axes (compounding check: chest inherits hips')
  trial('chest_hips', [['J_Chest', 1, F, F], ['J_Hips', 1, F, F]]);
  // (b) hips only (scale flows down the spine chain)
  trial('hips_only', [['J_Hips', 1, F, F]]);
  // (c) hips + neck counter-scale (keep the head shipped width)
  trial('hips_neckcancel', [['J_Hips', 1, F, F], ['J_Neck', 1, 1 / F, 1 / F]]);
  // (d) everything (compounding check)
  trial('all_spine', [['J_Hips', 1, F, F], ['J_Spine1', 1, F, F],
                      ['J_Spine2', 1, F, F], ['J_Chest', 1, F, F]]);
  // (e) spine1 only
  trial('spine1_only', [['J_Spine1', 1, F, F]]);
  window.__wt = { done: true, out: out };
}, undefined, function (e) { window.__wt = { done: true, error: String(e) }; });
</script></body></html>`;

(async () => {
  const server = http.createServer((req, res) => {
    try {
      const urlPath = decodeURIComponent(new URL(req.url, 'http://x').pathname);
      if (urlPath === '/wt.html') { res.writeHead(200, { 'Content-Type': 'text/html' }); res.end(PAGE); return; }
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
  await page.goto('http://127.0.0.1:' + port + '/wt.html', { waitUntil: 'load', timeout: 60000 });
  await page.waitForFunction(() => window.__wt && window.__wt.done, null, { timeout: 120000 });
  const st = await page.evaluate(() => window.__wt);
  console.log(JSON.stringify(st, null, 1));
  await browser.close();
  server.close();
})().catch((e) => { console.error('weighttest crashed:', e); process.exit(2); });
