// ~/workspace/iframe_timing.cjs — SCRATCH diagnostic (not committed to any repo).
// Measures the frontend_verify Phase B race directly: does the iframe match
// go live before the first HUD heartbeat, and does having the ropes built
// change the timing? Run: node ~/workspace/iframe_timing.cjs <iterations>
//
// For each iteration (fresh page): load tools/harness/frontend_iframe.html,
// poll every 100 ms, record:
//   t_firstHud  — first BANNON_HUD message arrives at the parent
//   t_fight     — iframe gameState becomes 'fight'
//   t_firstLive — first LIVE hud sample arrives
//   t_ropes     — ropes built in the iframe (or null)
//   verdict     — the harness check, simulated: is there a live sample at
//                 t_firstHud + 250 ms (the average waitFor poll delay)?
const fs = require('fs');
const http = require('http');
const path = require('path');
const { chromium } = require('playwright');

const ROOT = '/home/hatch/workspace/bannon-upgrade-ropes-fix';
const PORT = 8915;
const ITER = parseInt(process.argv[2] || '4', 10);
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));

const MIME = { '.html': 'text/html', '.js': 'text/javascript', '.json': 'application/json', '.css': 'text/css', '.wasm': 'application/wasm', '.glb': 'model/gltf-binary', '.png': 'image/png', '.jpg': 'image/jpeg' };
function serve() {
  return http.createServer((req, res) => {
    try {
      const p = decodeURIComponent(req.url.split('?')[0]);
      const f = path.join(ROOT, p === '/' ? 'BANNON_v150.html' : p);
      if (!f.startsWith(ROOT) || !fs.existsSync(f) || fs.statSync(f).isDirectory()) { res.writeHead(404); return res.end('nf'); }
      res.writeHead(200, { 'Content-Type': MIME[path.extname(f)] || 'application/octet-stream' });
      fs.createReadStream(f).pipe(res);
    } catch (e) { res.writeHead(500); res.end(String(e)); }
  }).listen(PORT);
}

(async () => {
  const srv = serve();
  const browser = await chromium.launch({
    executablePath: process.env.BANNON_CHROMIUM,
    args: ['--use-angle=swiftshader', '--use-gl=angle', '--no-sandbox', '--disable-dev-shm-usage'],
  });
  for (let it = 1; it <= ITER; it++) {
    const ctx = await browser.newContext({ viewport: { width: 1280, height: 800 } });
    const page = await ctx.newPage();
    const t0 = Date.now();
    await page.goto(`http://127.0.0.1:${PORT}/tools/harness/frontend_iframe.html`, { waitUntil: 'commit', timeout: 60000 });
    let firstHud = null, fight = null, firstLive = null, ropes = null, verdict = null;
    for (let i = 0; i < 900; i++) { // up to 90 s
      await sleep(100);
      const s = await page.evaluate(() => {
        const t = window.__FRONTEND_TEST || { hud: [] };
        const f = document.getElementById('g');
        let gs = null, rp = null;
        try {
          const W = f.contentWindow;
          gs = new W.Function('return (typeof gameState !== "undefined") ? gameState : null')();
          rp = W.BANNON_ROPES_RAPIER ? W.BANNON_ROPES_RAPIER.status() : null;
        } catch (e) {}
        return { hudN: (t.hud || []).length, liveN: (t.hud || []).filter((x) => x && x.live).length, gs, ropesBuilt: rp ? rp.built : null };
      }).catch(() => null);
      if (!s) continue;
      const now = (Date.now() - t0) / 1000;
      if (firstHud === null && s.hudN > 0) firstHud = now;
      if (fight === null && s.gs === 'fight') fight = now;
      if (firstLive === null && s.liveN > 0) firstLive = now;
      if (ropes === null && s.ropesBuilt === true) ropes = now;
      // simulate the harness verdict once, 250 ms after the first hud message
      if (firstHud !== null && verdict === null && now >= firstHud + 0.25) verdict = (firstLive !== null && firstLive <= now);
      if (firstLive !== null && fight !== null && (Date.now() - t0) > 15000) break;
      if (now > 60 && firstHud !== null && fight !== null) break;
    }
    console.log(`iter ${it}: firstHud=${firstHud === null ? 'null' : firstHud.toFixed(2)}s fight=${fight === null ? 'null' : fight.toFixed(2)}s firstLive=${firstLive === null ? 'null' : firstLive.toFixed(2)}s ropesBuilt=${ropes === null ? 'null' : ropes.toFixed(2)}s harnessVerdict=${verdict === null ? 'n/a' : (verdict ? 'PASS' : 'FAIL')}`);
    await ctx.close();
  }
  await browser.close();
  srv.close();
})().catch((e) => { console.error('FATAL', e); process.exit(1); });
