// diag_select.cjs — diagnose the select-screen tab crash (runs 2/3/4 all died
// right after the btnFight tap). Captures Chromium's OWN stderr (OOM? native
// crash?) + samples the renderer RSS + page state every 5s through menu->select.
// Serves the same two-root stage as deploy_verify.cjs on port 8935.
// Run: NODE_PATH=... BANNON_CHROMIUM=... node diag_select.cjs
const http = require('http');
const fs = require('fs');
const path = require('path');
const { execSync } = require('child_process');

const ROOT = '/home/hatch/workspace/bannon-deploy/stage';
const FALLBACK = '/home/hatch/workspace/bannon-upgrade';
const OUT = '/home/hatch/workspace/bannon-deploy/evidence/diag-select';
const PORT = 8935;
fs.mkdirSync(OUT, { recursive: true });
const MIME = { '.html':'text/html','.js':'text/javascript','.mjs':'text/javascript','.json':'application/json',
  '.glb':'model/gltf-binary','.gltf':'model/gltf+json','.fbx':'application/octet-stream','.bin':'application/octet-stream',
  '.png':'image/png','.jpg':'image/jpeg','.jpeg':'image/jpeg','.webp':'image/webp','.ktx2':'image/ktx2',
  '.mp3':'audio/mpeg','.wav':'audio/wav','.ogg':'audio/ogg','.css':'text/css','.svg':'image/svg+xml','.txt':'text/plain' };
function serve(port){
  const srv = http.createServer((req, res) => {
    let p = decodeURIComponent(req.url.split('?')[0]);
    if (p === '/') p = '/BANNON_v150.html';
    let f = path.join(ROOT, p);
    if (!f.startsWith(ROOT) || !fs.existsSync(f) || fs.statSync(f).isDirectory()) {
      f = path.join(FALLBACK, p);
      if (!f.startsWith(FALLBACK) || !fs.existsSync(f) || fs.statSync(f).isDirectory()){ res.writeHead(404); return res.end('not found'); }
    }
    res.writeHead(200, { 'Content-Type': MIME[path.extname(f).toLowerCase()] || 'application/octet-stream',
                         'Access-Control-Allow-Origin': '*', 'Cache-Control': 'no-cache' });
    fs.createReadStream(f).pipe(res);
  });
  return new Promise(r => srv.listen(port, () => r(srv)));
}
const sleep = ms => new Promise(r => setTimeout(r, ms));
const log = [];
const T0 = Date.now();
const t = () => +((Date.now() - T0)/1000).toFixed(1);
const say = (m) => { log.push({ t: t(), what: m }); console.log('[' + t() + 's] ' + m);
  fs.writeFileSync(path.join(OUT, 'diag.log.json'), JSON.stringify(log, null, 1)); };

function rendererRSS() {
  try {
    const out = execSync("ps -eo pid,rss,comm,args | grep '[c]hrome.*--type=renderer' | awk '{s+=$2} END {print s+0}'", { timeout: 5000 }).toString().trim();
    return +out; // KB, all renderer processes (includes other lanes' — an upper bound)
  } catch (e) { return -1; }
}
function freeMem() {
  try {
    const m = fs.readFileSync('/proc/meminfo', 'utf8');
    const f = /MemAvailable:\s+(\d+) kB/.exec(m);
    return f ? +f[1] : -1;
  } catch (e) { return -1; }
}

(async () => {
  const { chromium } = require('playwright');
  const srv = await serve(PORT);
  const stderrLog = fs.createWriteStream(path.join(OUT, 'chrome-stderr.log'));
  const server = await chromium.launchServer({
    executablePath: process.env.BANNON_CHROMIUM,
    args: ['--use-gl=angle', '--use-angle=swiftshader', '--no-sandbox', '--no-proxy-server',
           '--proxy-bypass-list=<-loopback>', '--autoplay-policy=no-user-gesture-required',
           '--disable-dev-shm-usage', '--js-flags=--max-old-space-size=2048',
           '--enable-logging=stderr', '--v=0'],
  });
  const proc = server.process();
  if (proc && proc.stderr) proc.stderr.on('data', d => stderrLog.write(d));
  if (proc && proc.stdout) proc.stdout.on('data', d => stderrLog.write('[stdout] ' + d));
  say('browser launched, pid=' + (proc ? proc.pid : '?'));
  const browser = await chromium.connect(server.wsEndpoint());
  const ctx = await browser.newContext({ viewport: { width: 412, height: 915 }, isMobile: true, hasTouch: true, deviceScaleFactor: 1 });
  const page = await ctx.newPage();
  page.on('pageerror', e => say('PAGEERROR: ' + String(e.message).split('\n')[0].slice(0, 200)));
  page.on('crash', () => say('PAGE CRASH EVENT'));
  browser.on('disconnected', () => say('BROWSER DISCONNECTED'));
  say('goto (freeMem=' + freeMem() + 'KB renderersRSS=' + rendererRSS() + 'KB)');
  await page.goto(`http://127.0.0.1:${PORT}/BANNON_v150.html`, { waitUntil: 'commit', timeout: 120000 });
  // wait for menu up to 10 min, sampling every 10s
  let menuAt = null;
  for (let i = 0; i < 60; i++) {
    await sleep(10000);
    let gs = '?';
    try { gs = await Promise.race([page.evaluate(() => { try { return gameState; } catch (e) { return 'undef'; } }),
      new Promise((_, rej) => setTimeout(() => rej(new Error('t/o')), 8000))]); } catch (e) { gs = 'TIMEOUT'; }
    say(`sample gs=${gs} freeMem=${freeMem()}KB renderersRSS=${rendererRSS()}KB`);
    if (gs === 'menu') { menuAt = t(); say('MENU at ' + menuAt + 's'); break; }
  }
  if (!menuAt) { say('MENU NOT REACHED in 10 min — stopping'); await browser.close(); await server.close(); srv.close(); return; }
  say('tapping btnFight');
  try { await page.evaluate(() => { const b = document.getElementById('btnFight'); if (b) b.click(); }); say('tap ok'); }
  catch (e) { say('TAP FAILED: ' + String(e.message).slice(0, 150)); }
  // sample through select for up to 5 min
  for (let i = 0; i < 30; i++) {
    await sleep(10000);
    let st = '?';
    try { st = await Promise.race([page.evaluate(() => {
      try {
        const cs = document.getElementById('charSelect');
        return 'gs=' + (typeof gameState !== 'undefined' ? gameState : '?') +
          ' selectOpen=' + !!(cs && cs.classList.contains('show'));
      } catch (e) { return 'eval-err'; }
    }), new Promise((_, rej) => setTimeout(() => rej(new Error('t/o')), 8000))]); } catch (e) { st = 'TIMEOUT/CRASH: ' + String(e.message).slice(0, 120); }
    say(`select-sample ${st} freeMem=${freeMem()}KB renderersRSS=${rendererRSS()}KB`);
    if (/CRASH|closed|crashed/i.test(st)) { say('SELECT PHASE DIED — see chrome-stderr.log'); break; }
  }
  say('diag done');
  try { await browser.close(); } catch (e) {}
  try { await server.close(); } catch (e) {}
  srv.close();
})().catch(e => { console.error('DIAG FATAL: ' + (e && e.stack || e)); process.exit(1); });
