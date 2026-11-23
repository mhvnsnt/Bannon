// loadtest.cjs — load ONE GLB standalone in the browser and print the
// full GLTFLoader result/error. Usage: node proof/loadtest.cjs <glb-path>
// (path relative to the workdir root, e.g. proof/assets/bret_....glb)
const fs = require('fs');
const path = require('path');
const http = require('http');
const { chromium } = require('playwright-core');

const WORKDIR = path.resolve(__dirname, '..');
const GLB = process.argv[2];
if (!GLB) { console.error('usage: node proof/loadtest.cjs <glb-path>'); process.exit(2); }

const MIME = { '.html': 'text/html', '.js': 'text/javascript', '.json': 'application/json',
  '.png': 'image/png', '.glb': 'model/gltf-binary' };

const PAGE = `<!DOCTYPE html><html><head><meta charset="utf-8"><base href="/">
<script src="proof/vendor/three.min.js"></script>
<script src="proof/vendor/GLTFLoader.js"></script></head><body>
<script>
window.__lt = { done: false };
new THREE.GLTFLoader().load(${JSON.stringify(GLB)}, function (gltf) {
  var meshes = [];
  gltf.scene.traverse(function (o) { if (o.isMesh) meshes.push(o.name); });
  window.__lt = { done: true, ok: true, meshes: meshes,
    nodes: gltf.scene.children.length };
}, undefined, function (err) {
  window.__lt = { done: true, ok: false,
    error: String((err && (err.message || err.type)) || err || 'unknown'),
    target: err && err.target ? String(err.target) : null,
    stack: err && err.stack ? String(err.stack).slice(0, 2000) : null };
});
</script></body></html>`;

(async () => {
  const server = http.createServer((req, res) => {
    try {
      const urlPath = decodeURIComponent(new URL(req.url, 'http://x').pathname);
      if (urlPath === '/lt.html') { res.writeHead(200, { 'Content-Type': 'text/html' }); res.end(PAGE); return; }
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
  page.on('console', (m) => { if (m.type() === 'error') console.log('[console:error] ' + m.text()); });
  await page.goto('http://127.0.0.1:' + port + '/lt.html', { waitUntil: 'load', timeout: 60000 });
  await page.waitForFunction(() => window.__lt && window.__lt.done, null, { timeout: 120000 });
  const lt = await page.evaluate(() => window.__lt);
  console.log(JSON.stringify(lt, null, 1));
  await browser.close();
  server.close();
})().catch((e) => { console.error('loadtest crashed:', e); process.exit(2); });
