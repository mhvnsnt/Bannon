// probe-ar-error.cjs — short probe for the run8 AR error (2280 errors,
// f._ar body data lost after the bell+5s stage). Boots the v1.0.9 build
// (which exports ST.lastError), runs to the bell, stages at 0.9 m,
// then samples AR stats + f._ar presence every 5 s for 90 s post-bell.
// Prints WHEN the errors start and WHAT the message is.
//
// Usage on the VM (from /home/ubuntu/bannon-physics-reconcile):
//   NODE_PATH=/home/ubuntu/bannon-scale-probe/node_modules \
//   BANNON_CHROMIUM=/home/ubuntu/.cache/ms-playwright/chromium-1200/chrome-linux64/chrome \
//   node probe-ar-error.cjs
const { chromium } = require('playwright');
const http = require('http');
const fs = require('fs');
const path = require('path');
const ROOT = '/home/ubuntu/bannon-physics-reconcile/test-root';
const PORT = 8932;
const T0 = Date.now();
const t = () => +((Date.now() - T0)/1000).toFixed(1);
const sleep = (ms) => new Promise(r => setTimeout(r, ms));

const MIME = { '.html': 'text/html', '.js': 'text/javascript', '.json': 'application/json', '.glb': 'model/gltf-binary', '.wasm': 'application/wasm', '.png': 'image/png', '.jpg': 'image/jpeg', '.css': 'text/css' };
const srv = http.createServer((req, res) => {
  try {
    const p = path.join(ROOT, decodeURIComponent(req.url.split('?')[0]));
    if (!p.startsWith(ROOT)) { res.writeHead(403); res.end(); return; }
    const data = fs.readFileSync(p);
    res.writeHead(200, { 'Content-Type': MIME[path.extname(p)] || 'application/octet-stream', 'Cross-Origin-Opener-Policy': 'same-origin', 'Cross-Origin-Embedder-Policy': 'require-corp' });
    res.end(data);
  } catch (e) { res.writeHead(404); res.end(); }
});

(async () => {
  await new Promise(r => srv.listen(PORT, '127.0.0.1', r));
  const browser = await chromium.launch({ executablePath: process.env.BANNON_CHROMIUM, args: ['--no-sandbox', '--disable-dev-shm-usage'] });
  const ctx = await browser.newContext({ viewport: { width: 412, height: 915 }, isMobile: true, hasTouch: true, deviceScaleFactor: 2 });
  const page = await ctx.newPage();
  const cdp = await ctx.newCDPSession(page);
  await cdp.send('Emulation.setCPUThrottlingRate', { rate: 4 });
  const ev = async (expr, timeout = 60000) => {
    try { return await page.evaluate(expr, { timeout }); } catch (e) { return 'EV_TIMEOUT:' + String(e.message).slice(0, 40); }
  };
  console.log('[' + t() + 's] goto');
  await page.goto(`http://127.0.0.1:${PORT}/BANNON_v150.html`, { waitUntil: 'commit', timeout: 180000 });
  let menuAt = null;
  for (let i = 0; i < 180 && !menuAt; i++) {
    await sleep(5000);
    const b = await ev(`(function(){ try{ return { gs: (typeof gameState !== 'undefined') ? gameState : null, bootGone: document.getElementById('bootScreen') === null, arV: window.BANNON_ACTIVERAGDOLL && window.BANNON_ACTIVERAGDOLL.version }; }catch(e){ return {}; } })()`);
    if (b && b.gs === 'menu' && b.bootGone && b.arV) menuAt = t();
  }
  console.log('[' + t() + 's] MENU arV=' + (menuAt ? 'ok' : 'FAIL'));
  if (!menuAt) { await browser.close(); srv.close(); process.exit(1); }
  await ev(`(function(){ try{ if (window.BANNON_PERF && window.BANNON_PERF.setTier){ window.BANNON_PERF.setTier(4); return 'tier4'; } return 'no-perf'; }catch(e){ return 'err'; } })()`);
  await ev(`(function(){ try{ if (typeof Fighter !== 'undefined' && Fighter.prototype && Fighter.prototype.update && !window.__ucWrapped){ window.__uc = 0; const _u = Fighter.prototype.update; Fighter.prototype.update = function(){ window.__uc++; return _u.apply(this, arguments); }; window.__ucWrapped = true; } return 'uc-ok'; }catch(e){ return 'uc-err'; } })()`);
  await page.evaluate(() => { const b = document.getElementById('btnFight'); if (b) b.click(); });
  await sleep(3000);
  console.log('[' + t() + 's] SELECT');
  await page.evaluate(() => { const s = document.getElementById('csStart'); if (s) s.click(); });
  console.log('[' + t() + 's] FIGHT clicked');
  // wait for bell (combatActive) — capped; probe1 never saw it flip
  // (slow evaluates under load) but the fight runs anyway, so proceed
  // regardless after the cap.
  let bellAt = null;
  for (let i = 0; i < 40 && !bellAt; i++) {
    await sleep(3000);
    const b = await ev(`(function(){ try{ return (typeof combatActive !== 'undefined') ? !!combatActive : null; }catch(e){ return null; } })()`);
    if (b === true) bellAt = t();
  }
  console.log('[' + t() + 's] BELL at ' + bellAt + 's (null = proceed anyway)');
  // sample stats BEFORE staging
  const sample = async (label) => {
    const s = await ev(`(function(){ try{
      const A = window.BANNON_ACTIVERAGDOLL;
      const st = A ? A.statsSummary() : null;
      const f0ar = (typeof fighters !== 'undefined' && fighters[0]) ? !!fighters[0]._ar : null;
      const f1ar = (typeof fighters !== 'undefined' && fighters[1]) ? !!fighters[1]._ar : null;
      const f0pel = (typeof fighters !== 'undefined' && fighters[0] && fighters[0]._ar && fighters[0]._ar.byName && fighters[0]._ar.byName.pelvis) ? true : false;
      return { uc: window.__uc || 0, errors: st ? st.errors : null, lastError: st ? st.lastError : null,
        lastErrorStack: st && st.lastErrorStack ? String(st.lastErrorStack).slice(0, 600) : null,
        live: st ? st.liveFrames : null, falls: st ? st.falls : null, f0ar: f0ar, f1ar: f1ar, f0pel: f0pel };
    }catch(e){ return { err: String(e.message).slice(0,80) }; } })()`);
    console.log('[' + t() + 's] ' + label + ' ' + JSON.stringify(s));
  };
  await sample('pre-stage');
  // together-stage (same as harness)
  await ev(`(function(){ try{
    if (fighters[0].ragdoll || fighters[1].ragdoll) return 'skipped-ragdolled';
    fighters[0].x = -0.45; fighters[0].z = 0; fighters[1].x = 0.45; fighters[1].z = 0;
    return 'staged-0.9m'; }catch(e){ return 'stage-err:' + String(e.message).slice(0,60); } })()`);
  console.log('[' + t() + 's] staged');
  await sample('post-stage');
  for (let i = 0; i < 6; i++) { await sleep(5000); await sample('sample' + (i + 1)); }
  await browser.close(); srv.close();
  console.log('PROBE DONE at ' + t() + 's');
  process.exit(0);
})().catch(e => { console.error('PROBE FATAL', e); process.exit(1); });
