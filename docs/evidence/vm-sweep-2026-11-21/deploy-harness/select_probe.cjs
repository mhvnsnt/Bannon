// select_probe.cjs — focused re-run of the menu -> select -> fight flow for deploy v2.
// The full harness tapped FIGHT at 7s while BOOT was still at 15% (its menu check
// used offsetParent, which is null for the position:fixed boot screen, so it read
// "menu ready" the moment gameState flipped). This probe waits for the REAL signal:
// #bootScreen removed from the DOM (BOOT.hide ran), then taps.
// Same phone conditions: 412x915, Slow 4G, CPU 2x. Serves /var/www/bannon-v2 on :8936.
const http = require('http');
const fs = require('fs');
const path = require('path');

const ROOT = '/var/www/bannon-v2';
const OUT = '/home/ubuntu/bannon-deploy-v2-harness/evidence-select';
const PORT = 8936;
fs.mkdirSync(OUT, { recursive: true });

const MIME = { '.html':'text/html','.js':'text/javascript','.mjs':'text/javascript','.json':'application/json',
  '.glb':'model/gltf-binary','.gltf':'model/gltf+json','.bin':'application/octet-stream',
  '.png':'image/png','.jpg':'image/jpeg','.jpeg':'image/jpeg','.webp':'image/webp','.ktx2':'image/ktx2',
  '.mp3':'audio/mpeg','.wav':'audio/wav','.ogg':'audio/ogg','.css':'text/css','.svg':'image/svg+xml','.txt':'text/plain' };
function serve(port){
  const srv = http.createServer((req, res) => {
    let p = decodeURIComponent(req.url.split('?')[0]);
    if (p === '/') p = '/BANNON_v150.html';
    let f = path.join(ROOT, p);
    if (!f.startsWith(ROOT) || !fs.existsSync(f) || fs.statSync(f).isDirectory()) { res.writeHead(404); return res.end('not found'); }
    res.writeHead(200, { 'Content-Type': MIME[path.extname(f).toLowerCase()] || 'application/octet-stream',
                         'Access-Control-Allow-Origin': '*', 'Cache-Control': 'no-cache' });
    fs.createReadStream(f).pipe(res);
  });
  return new Promise(r => srv.listen(port, () => r(srv)));
}
const sleep = ms => new Promise(r => setTimeout(r, ms));

function PROBE(){
  try{
    const out = {};
    try{ out.gs = new Function('return gameState')(); }catch(e){ out.gs = null; }
    try{ out.bootGone = !document.getElementById('bootScreen'); }catch(e){ out.bootGone = null; }
    try{ out.bootDone = !!(window.BOOT && window.BOOT.done); }catch(e){ out.bootDone = null; }
    try{ out.bootPct = (window.BOOT && window.BOOT.pct != null) ? Math.round(window.BOOT.pct) : null; }catch(e){}
    try{ out.bootPhase = (window.BOOT && window.BOOT.phase) || null; }catch(e){}
    try{
      const b = document.getElementById('btnFight');
      out.btnFight = b ? { exists: true, visible: !!(b.offsetParent !== null || getComputedStyle(b).position === 'fixed'), display: getComputedStyle(b).display } : null;
    }catch(e){ out.btnFight = 'err'; }
    try{
      const cs = document.getElementById('charSelect');
      out.selectOpen = !!(cs && cs.classList.contains('show'));
      out.charSelectExists = !!cs;
    }catch(e){}
    try{
      const F = (typeof fighters !== 'undefined') ? fighters : [];
      out.fighters = F.slice(0, 2).map(f => {
        try{
          const ud = (f.model && f.model.userData) || {};
          let skinned = 0, visibleMeshes = 0;
          try{ if (f.model && f.model.traverse) f.model.traverse(x => { if (x.isSkinnedMesh) skinned++; if (x.isMesh && x.visible) visibleMeshes++; }); }catch(e){}
          return { name: (f.opts && f.opts.name) || '?', state: f.state, mapped: Array.isArray(ud.mapped) ? ud.mapped.length : 0,
                   skinned, visibleMeshes, url: (f.modelUrl || '').split('/').pop() || null };
        }catch(e){ return { name: '?', err: 1 }; }
      });
    }catch(e){ out.fighters = []; }
    try{ out.crowdMembers = (window.__crowdMembers || []).length; }catch(e){ out.crowdMembers = null; }
    return out;
  }catch(e){ return { probeError: String(e && e.message || e).slice(0,120) }; }
}

(async () => {
  const { chromium } = require('playwright');
  const srv = await serve(PORT);
  const T0 = Date.now();
  const t = () => +((Date.now() - T0)/1000).toFixed(1);
  const log = [];
  const say = (m) => { log.push({ t: t(), what: m }); console.log('[' + t() + 's] ' + m); };
  const probes = [];
  const pageErrors = [];
  let menuReadyAt = null, selectAt = null, fightAt = null;

  const browser = await chromium.launch({
    executablePath: process.env.BANNON_CHROMIUM,
    args: ['--use-gl=angle', '--use-angle=swiftshader', '--no-sandbox', '--no-proxy-server',
           '--proxy-bypass-list=<-loopback>', '--autoplay-policy=no-user-gesture-required',
           '--disable-dev-shm-usage', '--js-flags=--max-old-space-size=2048']
  });
  const ctx = await browser.newContext({ viewport: { width: 412, height: 915 }, isMobile: true, hasTouch: true, deviceScaleFactor: 1 });
  const page = await ctx.newPage();
  const CDP = await page.context().newCDPSession(page);
  await CDP.send('Network.enable');
  await CDP.send('Network.emulateNetworkConditions', { offline: false, latency: 100,
    downloadThroughput: 375000, uploadThroughput: 125000 });
  await CDP.send('Emulation.setCPUThrottlingRate', { rate: 2 });
  page.on('pageerror', e => pageErrors.push({ t: t(), msg: String(e.message).split('\n')[0].slice(0, 200) }));

  const rapierDir = '/home/ubuntu/bannon-easymoves/node_modules/@dimforge/rapier3d-compat';
  const esFile = path.join(rapierDir, 'rapier.es.js');
  const wasmFile = path.join(rapierDir, 'rapier_wasm3d_bg.wasm');
  if (fs.existsSync(esFile) && fs.existsSync(wasmFile)) {
    await page.route('https://esm.sh/@dimforge/rapier3d-compat@0.14.0', async (route) => {
      await route.fulfill({ contentType: 'text/javascript', body: fs.readFileSync(esFile) });
    });
    await page.route('**/rapier_wasm3d_bg.wasm', async (route) => {
      await route.fulfill({ contentType: 'application/wasm', body: fs.readFileSync(wasmFile) });
    });
  }

  const shot = async (name) => {
    try {
      const { data } = await Promise.race([
        CDP.send('Page.captureScreenshot', { format: 'png' }),
        new Promise((_, rej) => setTimeout(() => rej(new Error('cdp timeout 30s')), 30000)),
      ]);
      fs.writeFileSync(path.join(OUT, name), Buffer.from(data, 'base64'));
      return true;
    } catch (e) { say('SHOT FAILED ' + name); return false; }
  };
  const probe = async () => {
    try {
      return await Promise.race([
        page.evaluate(PROBE),
        new Promise((_, rej) => setTimeout(() => rej(new Error('PROBE_TIMEOUT_30s')), 30000)),
      ]);
    } catch (e) { return { t: t(), probeTimeout: true }; }
  };
  const sample = async (label) => { const p = await probe(); p.label = label; probes.push(p); return p; };

  say('goto v2 (select probe, corrected menu wait: #bootScreen removed from DOM)');
  await page.goto(`http://127.0.0.1:${PORT}/BANNON_v150.html`, { waitUntil: 'commit', timeout: 120000 });

  // PHASE 1: wait for the REAL menu — boot screen removed from DOM (up to 180s)
  for (let i = 0; i < 36; i++) {
    await sleep(5000);
    const p = await sample('boot');
    if (p.bootGone && p.gs === 'menu') { menuReadyAt = t(); say('MENU READY at ' + menuReadyAt + 's (boot screen gone, gs=menu, btnFight=' + JSON.stringify(p.btnFight) + ')'); break; }
    if (i % 6 === 5) say('still booting at ' + t() + 's: pct=' + p.bootPct + ' phase=' + p.bootPhase + ' gs=' + p.gs);
  }
  if (!menuReadyAt) say('MENU NEVER READY in 180s');
  await shot('menu-real.png');
  await sample('menu-ready');

  // PHASE 2: tap FIGHT, wait for select (up to 60s)
  say('tapping btnFight (real menu up)');
  try { await page.evaluate(() => { const b = document.getElementById('btnFight'); if (b) b.click(); }); }
  catch (e) { say('BTNFIGHT TAP FAILED: ' + String(e.message).slice(0, 120)); }
  for (let i = 0; i < 24; i++) {
    await sleep(2500);
    const p = await sample('select-wait');
    if (p.selectOpen) { selectAt = t(); say('SELECT open at ' + selectAt + 's'); break; }
  }
  if (!selectAt) say('SELECT DID NOT OPEN in 60s (charSelect exists: ' + (probes[probes.length-1] || {}).charSelectExists + ')');
  await shot('select-real.png');
  await sample('select-0s');
  await sleep(5000);
  await shot('select-real-5s.png');
  await sample('select+5s');

  // PHASE 3: tap FIGHT on the select screen, wait for fight (up to 120s)
  say('pressing FIGHT (csStart tap)');
  try { await page.evaluate(() => { const s = document.getElementById('csStart'); if (s) s.click(); }); }
  catch (e) { say('CSSTART TAP FAILED: ' + String(e.message).slice(0, 120)); }
  for (let i = 0; i < 48; i++) {
    await sleep(2500);
    const p = await sample('fight-wait');
    if (p.gs === 'fight') { fightAt = t(); say('FIGHT state at ' + fightAt + 's'); break; }
  }
  if (!fightAt) say('FIGHT STATE NEVER REACHED in 120s');
  await shot('fight-real-00.png');
  await sample('fight-0s');
  await sleep(10000);
  await shot('fight-real-10s.png');
  await sample('fight+10s');

  const report = { menuReadyAt, selectAt, fightAt, log, probes, pageErrors,
    shots: fs.readdirSync(OUT).filter(f => f.endsWith('.png')) };
  fs.writeFileSync(path.join(OUT, 'select_report.json'), JSON.stringify(report, null, 1));
  await ctx.close();
  await browser.close(); srv.close();
  say('DONE. menuReadyAt=' + menuReadyAt + ' selectAt=' + selectAt + ' fightAt=' + fightAt + ' pageErrors=' + pageErrors.length);
})().catch(e => { console.error('FATAL: ' + (e && e.stack || e)); process.exit(1); });
