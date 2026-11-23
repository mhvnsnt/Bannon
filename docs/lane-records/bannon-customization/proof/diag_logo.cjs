// diag_logo.cjs — diagnose where addLogo actually lands on the donor
// outfit texture. Workdir-only diagnostic, NOT part of the PR.
//
// 1. Loads proof.html, runs stages 0-1 (Albert + Bret tights swap).
// 2. Samples uvAtPoint over a grid of front aim points, prints the UVs.
// 3. Dumps the pristine outfit texture to renders/diag-outfit-tex-before.png.
// 4. Places the lucha logo at the most central UV found, dumps the
//    composited texture to renders/diag-outfit-tex-after.png.
// 5. Screenshots front + back to renders/diag-logo-*.png.
//
// Run: node proof/diag_logo.cjs
const fs = require('fs');
const path = require('path');
const http = require('http');
const { chromium } = require('playwright-core');

const WORKDIR = path.resolve(__dirname, '..');
const RENDERS = path.join(WORKDIR, 'renders');

const MIME = {
  '.html': 'text/html', '.js': 'text/javascript', '.json': 'application/json',
  '.png': 'image/png', '.jpg': 'image/jpeg', '.glb': 'model/gltf-binary',
  '.css': 'text/css',
};

function findChromium() {
  const base = path.join(process.env.HOME, '.cache', 'ms-playwright');
  const cands = [];
  for (const d of fs.readdirSync(base).filter((x) => x.startsWith('chromium-') && !x.includes('headless')).sort().reverse()) {
    cands.push(path.join(base, d, 'chrome-linux64', 'chrome'));
    cands.push(path.join(base, d, 'chrome-linux', 'chrome'));
  }
  for (const c of cands) {
    if (fs.existsSync(c)) return c;
  }
  throw new Error('no chromium build found under ' + base);
}

// The brick is re-extracted from BANNON_CUSTOMIZE.html on every run, so
// the diag always tests the current brick. (A stale brick.js silently
// tested the pre-raycast uvAtPoint on the first diag run, 2026-11-22.)
function extractBrick() {
  const html = fs.readFileSync(path.join(WORKDIR, 'BANNON_CUSTOMIZE.html'), 'utf8');
  const m = html.match(/<script>([\s\S]*?)<\/script>/);
  if (!m) throw new Error('no <script> block in BANNON_CUSTOMIZE.html');
  fs.writeFileSync(path.join(WORKDIR, 'proof', 'brick.js'), m[1]);
  console.log('brick extracted: ' + m[1].length + ' bytes');
}

function serve() {
  return new Promise((resolve) => {
    const server = http.createServer((req, res) => {
      try {
        const urlPath = decodeURIComponent(new URL(req.url, 'http://x').pathname);
        const file = path.join(WORKDIR, urlPath);
        if (!file.startsWith(WORKDIR) || !fs.existsSync(file) || fs.statSync(file).isDirectory()) {
          res.writeHead(404); res.end('not found: ' + urlPath); return;
        }
        res.writeHead(200, { 'Content-Type': MIME[path.extname(file)] || 'application/octet-stream' });
        fs.createReadStream(file).pipe(res);
      } catch (e) {
        res.writeHead(500); res.end(String(e));
      }
    });
    server.listen(0, '127.0.0.1', () => resolve(server));
  });
}

function saveDataUrl(dataUrl, file) {
  if (!dataUrl) { console.log('  (no data for ' + file + ')'); return; }
  const b64 = dataUrl.split(',')[1];
  fs.writeFileSync(file, Buffer.from(b64, 'base64'));
  console.log('  wrote ' + file);
}

(async () => {
  extractBrick();
  const server = await serve();
  const port = server.address().port;
  const url = 'http://127.0.0.1:' + port + '/proof/proof.html';
  const browser = await chromium.launch({
    executablePath: findChromium(),
    args: ['--no-sandbox', '--disable-gpu', '--use-gl=swiftshader'],
  });
  const page = await browser.newPage({ viewport: { width: 900, height: 1200 } });
  page.on('pageerror', (e) => console.log('[pageerror] ' + e.message));
  try {
    await page.goto(url, { waitUntil: 'load', timeout: 60000 });
    await page.waitForFunction(() => window.__proof && (window.__proof.ready || window.__proof.error),
      null, { timeout: 180000 });
    const boot = await page.evaluate(() => ({ ready: window.__proof.ready, error: window.__proof.error }));
    if (!boot.ready) { console.error('BOOT FAILED: ' + boot.error); process.exitCode = 2; return; }

    await page.evaluate(() => window.runStage(0));
    const swap = await page.evaluate(() => window.runStage(1));
    console.log('swap: ' + JSON.stringify(swap));

    // Outfit bbox + UV grid sample.
    const grid = await page.evaluate(() => {
      const B = window.BANNON_CUSTOMIZE;
      const f = window.__diag.fighter();
      const mesh = window.__diag.meshByName('M_Outfit');
      const box = new THREE.Box3().setFromObject(mesh);
      const out = { box: { min: box.min, max: box.max }, samples: [] };
      const zs = box.max.z + 0.5;
      for (let y = 0.9; y <= 1.31; y += 0.1) {
        for (const x of [-0.12, 0, 0.12]) {
          const at = B.uvAtPoint(f, 'M_Outfit', { x, y, z: zs });
          out.samples.push({ aim: { x, y: +y.toFixed(2), z: +zs.toFixed(2) },
            uv: at ? { u: +at.u.toFixed(3), v: +at.v.toFixed(3) } : null });
        }
      }
      // Also: the mesh's UV bounds (what the front island spans).
      const uv = mesh.geometry.attributes.uv;
      let u0 = 9, u1 = -9, v0 = 9, v1 = -9;
      for (let i = 0; i < uv.count; i++) {
        const u = uv.getX(i), v = uv.getY(i);
        if (u < u0) u0 = u; if (u > u1) u1 = u;
        if (v < v0) v0 = v; if (v > v1) v1 = v;
      }
      out.uvBounds = { u0: +u0.toFixed(3), u1: +u1.toFixed(3), v0: +v0.toFixed(3), v1: +v1.toFixed(3) };
      const mat = mesh.material;
      out.map = mat && mat.map ? { flipY: mat.map.flipY, w: mat.map.image && mat.map.image.width,
        h: mat.map.image && mat.map.image.height } : null;
      return out;
    });
    console.log('outfit bbox: ' + JSON.stringify(grid.box));
    console.log('uv bounds: ' + JSON.stringify(grid.uvBounds));
    console.log('map: ' + JSON.stringify(grid.map));
    grid.samples.forEach((s) => console.log('  aim ' + JSON.stringify(s.aim) + ' -> ' + JSON.stringify(s.uv)));

    // Pristine texture dump.
    const before = await page.evaluate(() => window.__diag.mapDataUrl('M_Outfit'));
    saveDataUrl(before, path.join(RENDERS, 'diag-outfit-tex-before.png'));

    // Raycast placement, exactly as the proof does it: aim at the
    // waistband front, cast straight back.
    const ray = await page.evaluate(() => {
      const B = window.BANNON_CUSTOMIZE;
      const f = window.__diag.fighter();
      const mesh = window.__diag.meshByName('M_Outfit');
      const box = new THREE.Box3().setFromObject(mesh);
      const aim = { x: (box.min.x + box.max.x) / 2, y: 1.08, z: box.max.z + 0.5 };
      const at = B.uvAtPoint(f, 'M_Outfit', aim, { x: 0, y: 0, z: -1 });
      return { aim, at };
    });
    console.log('raycast placement: ' + JSON.stringify(ray));
    // Probe: the UVs of the vertices nearest the waistband front in 3D,
    // and what the raycast actually hit (point + face + face UVs).
    const probe = await page.evaluate(() => {
      const f = window.__diag.fighter();
      const mesh = window.__diag.meshByName('M_Outfit');
      const pos = mesh.geometry.attributes.position;
      const uv = mesh.geometry.attributes.uv;
      const index = mesh.geometry.index;
      const out = { verts: [], rayHit: null };
      mesh.updateWorldMatrix(true, false);
      const target = new THREE.Vector3(0, 1.08, 0.18);
      const v = new THREE.Vector3();
      const scored = [];
      for (let i = 0; i < pos.count; i++) {
        v.fromBufferAttribute(pos, i).applyMatrix4(mesh.matrixWorld);
        scored.push({ i, d: v.distanceToSquared(target), u: uv.getX(i), v: uv.getY(i),
          p: { x: +v.x.toFixed(3), y: +v.y.toFixed(3), z: +v.z.toFixed(3) } });
      }
      scored.sort((a, b) => a.d - b.d);
      out.verts = scored.slice(0, 5).map((s) => ({ i: s.i, u: +s.u.toFixed(3), v: +s.v.toFixed(3), p: s.p }));
      const ray = new THREE.Raycaster(new THREE.Vector3(0, 1.08, 0.68),
        new THREE.Vector3(0, 0, -1));
      ray.far = 10;
      const hits = ray.intersectObject(mesh, false);
      if (hits.length) {
        const h = hits[0];
        out.rayHit = { point: { x: +h.point.x.toFixed(3), y: +h.point.y.toFixed(3), z: +h.point.z.toFixed(3) },
          uv: { u: +h.uv.x.toFixed(4), v: +h.uv.y.toFixed(4) },
          faceIndex: h.faceIndex,
          face: h.face ? { a: h.face.a, b: h.face.b, c: h.face.c } : null };
        if (h.face) {
          const fuv = [];
          [h.face.a, h.face.b, h.face.c].forEach((vi) => {
            fuv.push({ vi, u: +uv.getX(vi).toFixed(4), v: +uv.getY(vi).toFixed(4) });
          });
          out.rayHit.faceUvs = fuv;
        }
      }
      out.indexed = !!index;
      out.vertCount = pos.count;
      return out;
    });
    console.log('waistband-front nearest verts: ' + JSON.stringify(probe.verts));
    console.log('ray hit: ' + JSON.stringify(probe.rayHit));
    console.log('indexed: ' + probe.indexed + ' verts: ' + probe.vertCount);
    if (ray.at) {
      const r = await page.evaluate((uv) => {
        const B = window.BANNON_CUSTOMIZE;
        const f = window.__diag.fighter();
        return B.addLogo(f, 'M_Outfit', 'proof/assets/shirt_lucha.png',
          { u: uv.u, v: uv.v, w: 0.25, h: 0.25 });
      }, ray.at);
      console.log('addLogo: ' + JSON.stringify(r));
      // Control: place a second, smaller mask on the HEARTS' texel
      // (u 0.85, v 0.60 — known to render on the outer thigh). If the
      // control appears and the raycast one does not, the raycast UV
      // is wrong; if neither appears, the composite/render path for
      // M_Outfit is broken.
      const r2 = await page.evaluate(() => {
        const B = window.BANNON_CUSTOMIZE;
        const f = window.__diag.fighter();
        return B.addLogo(f, 'M_Outfit', 'proof/assets/shirt_lucha.png',
          { u: 0.85, v: 0.60, w: 0.12, h: 0.12 });
      });
      console.log('control addLogo (hearts texel): ' + JSON.stringify(r2));
      const after = await page.evaluate(() => window.__diag.mapDataUrl('M_Outfit'));
      saveDataUrl(after, path.join(RENDERS, 'diag-outfit-tex-after.png'));

      await page.evaluate(() => window.setCamera('full'));
      await page.waitForTimeout(300);
      await page.screenshot({ path: path.join(RENDERS, 'diag-logo-front.png'), timeout: 180000 });
      console.log('  shot diag-logo-front.png');
      await page.evaluate(() => window.setCamera('outfit'));
      await page.waitForTimeout(300);
      await page.screenshot({ path: path.join(RENDERS, 'diag-logo-outfit.png'), timeout: 180000 });
      console.log('  shot diag-logo-outfit.png');
      // Back view: rotate the model 180 degrees.
      await page.evaluate(() => {
        const f = window.__diag.fighter();
        f.model.rotation.y = Math.PI;
        window.__diag.render();
      });
      await page.evaluate(() => window.setCamera('full'));
      await page.waitForTimeout(300);
      await page.screenshot({ path: path.join(RENDERS, 'diag-logo-back.png'), timeout: 180000 });
      console.log('  shot diag-logo-back.png');
    }
  } finally {
    await browser.close();
    server.close();
  }
  console.log('DIAG DONE');
})().catch((e) => { console.error('diag crashed:', e); process.exit(2); });
