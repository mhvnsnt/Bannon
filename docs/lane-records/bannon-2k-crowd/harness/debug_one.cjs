// debug_one.cjs — load ONE harness shot with full console output.
const fs = require('fs');
const path = require('path');
const http = require('http');
const DIR = __dirname;
const qs = process.argv[2] || 'mode=before&cam=wide';
const MIME = { '.html': 'text/html', '.js': 'text/javascript', '.glb': 'model/gltf-binary' };
const server = http.createServer((req, res) => {
  try {
    const urlPath = decodeURIComponent(req.url.split('?')[0]);
    const file = path.join(DIR, urlPath === '/' ? 'standalone.html' : urlPath);
    const data = fs.readFileSync(file);
    res.writeHead(200, { 'Content-Type': MIME[path.extname(file)] || 'application/octet-stream' });
    res.end(data);
  } catch (e) { res.writeHead(404); res.end('not found'); }
});
(async () => {
  await new Promise(r => server.listen(0, '127.0.0.1', r));
  const port = server.address().port;
  const { chromium } = require('/home/hatch/workspace/.pw-tmp/node_modules/playwright-core');
  const browser = await chromium.launch({ executablePath: '/home/hatch/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome', timeout: 300000,
    args: ['--use-gl=angle', '--use-angle=swiftshader', '--no-sandbox', '--no-proxy-server', '--proxy-bypass-list=<-loopback>', '--disable-dev-shm-usage', '--js-flags=--max-old-space-size=2048'] });
  const page = await browser.newPage({ viewport: { width: 1280, height: 720 } });
  page.on('pageerror', e => console.log('PAGEERROR: ' + String(e.message || e).slice(0, 500)));
  page.on('console', m => console.log('CONSOLE[' + m.type() + ']: ' + m.text().slice(0, 300)));
  page.on('crash', () => console.log('PAGE CRASHED'));
  await page.goto('http://127.0.0.1:' + port + '/standalone.html?' + qs, { waitUntil: 'load', timeout: 120000 });
  console.log('loaded, waiting 60s for ready...');
  for (let i = 0; i < 12; i++) {
    await new Promise(r => setTimeout(r, 5000));
    try {
      const st = await page.evaluate(() => ({ ready: window.__harnessReady, bowl: window.__bowlReady, crowd: (window.__crowdStatus ? window.__crowdStatus() : null), hasTHREE: typeof THREE !== 'undefined', hasBrick: typeof window.BANNON_CROWD_2K !== 'undefined' }));
      console.log('t+' + ((i+1)*5) + 's: ' + JSON.stringify(st));
      if (st.ready) break;
    } catch (e) { console.log('eval failed: ' + String(e.message).slice(0, 200)); break; }
  }
  await browser.close();
  server.close();
})().catch(e => { console.error('FATAL: ' + (e && e.stack || e)); server.close(); process.exit(1); });
