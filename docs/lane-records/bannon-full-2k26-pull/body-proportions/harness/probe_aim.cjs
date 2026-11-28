// In-page aim probe (fallback/complement to the full sampler): boots the local
// deploy, then drives the REAL engine _aimLocal / _aimLocalPT functions with the
// same sweeps as harness/aimlocal_pt_sim.cjs, in-page. No GLB bind, no fight —
// boot only (~10 min), so it survives restart windows the 22-min sampler cannot.
// BEFORE engine (no _aimLocalPT): reports _aimLocal jumps only.
// AFTER engine: reports both, proving the shipped PT code is continuous.
const { chromium } = require('playwright');
const fs = require('fs');
const OUT = __dirname + '/../aim_probe.log';
function log(s){ const line = '[' + ((Date.now()-T0)/1000).toFixed(1) + 's] ' + s; console.log(line); fs.appendFileSync(OUT, line + '\n'); }
const T0 = Date.now();
const sleep = ms => new Promise(r => setTimeout(r, ms));
// in-process static server (same as sampler.cjs)
const http = require('http'), path = require('path');
const ROOT = path.join(__dirname, '..', 'local-deploy');
const MIME = { '.html':'text/html', '.js':'text/javascript', '.json':'application/json',
  '.glb':'model/gltf-binary', '.css':'text/css', '.png':'image/png' };
const server = http.createServer((req, res) => {
  try{
    const p = path.normalize(path.join(ROOT, decodeURIComponent(req.url.split('?')[0])));
    if(!p.startsWith(ROOT)){ res.writeHead(403); res.end(); return; }
    fs.stat(p, (e, st) => {
      if(e || !st.isFile()){ res.writeHead(404); res.end('not found'); return; }
      res.writeHead(200, { 'Content-Type': MIME[path.extname(p)] || 'application/octet-stream', 'Content-Length': st.size });
      fs.createReadStream(p).pipe(res);
    });
  }catch(e){ try{ res.writeHead(500); res.end(); }catch(e2){} }
});
server.listen(8000, '127.0.0.1');
const URL = 'http://127.0.0.1:8000/bannon-v3/BANNON_v150.html';
(async () => {
  const browser = await chromium.launch({ executablePath: process.env.BANNON_CHROMIUM,
    args: ['--use-gl=angle', '--use-angle=swiftshader', '--no-sandbox',
           '--autoplay-policy=no-user-gesture-required',
           '--disable-dev-shm-usage', '--js-flags=--max-old-space-size=2048'] });
  const page = await browser.newPage({ viewport: { width: 1280, height: 720 } });
  await page.goto(URL, { waitUntil: 'commit', timeout: 120000 });
  log('page loaded, waiting for engine functions');
  let ready = false;
  for (let i = 0; i < 400; i++){
    const r = await page.evaluate(() => { try{
      return { aim: typeof _aimLocal !== 'undefined', pt: typeof _aimLocalPT !== 'undefined',
        three: typeof THREE !== 'undefined' };
    }catch(e){ return {}; } }).catch(() => ({}));
    if (r.aim && r.three){ ready = true; log('ENGINE READY (aimLocal present, aimLocalPT present=' + r.pt + ')'); break; }
    await sleep(2000);
  }
  if (!ready){ log('ENGINE NEVER READY — aborting'); await browser.close(); return; }
  const res = await page.evaluate(() => {
    function angDeg(a, b){
      let d = a.x*b.x + a.y*b.y + a.z*b.z + a.w*b.w;
      d = Math.min(1, Math.abs(d));
      return 2*Math.acos(d)*180/Math.PI;
    }
    const out = {};
    // Cone sweep: target dir cones around the rest fwd at 0.5 deg/step, full revolution.
    // (Same sweep shape as aimlocal_pt_sim.cjs; rest fwd +Y like the spine.)
    function sweep(fnName, restFwd){
      const fwd = new THREE.Vector3(...restFwd);
      const outQ = new THREE.Quaternion();
      const st = { up: new THREE.Vector3(), init: false };
      let maxJump = 0, jumps5 = 0, prev = null;
      const fn = fnName === 'pt' ? _aimLocalPT : _aimLocal;
      for (let s = 0; s <= 720; s++){
        const th = s * 0.5 * Math.PI / 180; // 0.5 deg/step, full 360 deg
        // cone: target = fwd tilted 30 deg, rotating around fwd
        const tilt = 30 * Math.PI / 180;
        const t = new THREE.Vector3(
          Math.sin(tilt) * Math.cos(th),
          Math.cos(tilt),
          Math.sin(tilt) * Math.sin(th));
        // rotate cone so its axis is fwd (fwd=+Y here, so already aligned)
        if (fnName === 'pt') fn(fwd, t, st, outQ); else fn(fwd, t, outQ);
        if (prev){ const j = angDeg(prev, outQ); if (j > maxJump) maxJump = j; if (j > 5) jumps5++; }
        prev = outQ.clone();
      }
      return { maxJump: +maxJump.toFixed(3), jumpsOver5deg: jumps5 };
    }
    out.aimLocal_cone_Y = sweep('old', [0, 1, 0]);
    if (typeof _aimLocalPT !== 'undefined') out.aimLocalPT_cone_Y = sweep('pt', [0, 1, 0]);
    // Straight 0-90 deg arm raise (rest fwd +X, target sweeps +X -> +Y)
    function raise(fnName){
      const fwd = new THREE.Vector3(1, 0, 0);
      const outQ = new THREE.Quaternion();
      const st = { up: new THREE.Vector3(), init: false };
      let maxJump = 0;
      const fn = fnName === 'pt' ? _aimLocalPT : _aimLocal;
      let prev = null;
      for (let s = 0; s <= 180; s++){
        const a = s * 0.5 * Math.PI / 180;
        const t = new THREE.Vector3(Math.cos(a), Math.sin(a), 0);
        if (fnName === 'pt') fn(fwd, t, st, outQ); else fn(fwd, t, outQ);
        if (prev){ const j = angDeg(prev, outQ); if (j > maxJump) maxJump = j; }
        prev = outQ.clone();
      }
      return { maxJump: +maxJump.toFixed(3) };
    }
    out.aimLocal_raise = raise('old');
    if (typeof _aimLocalPT !== 'undefined') out.aimLocalPT_raise = raise('pt');
    return out;
  });
  log('IN-PAGE AIM RESULT: ' + JSON.stringify(res, null, 1));
  await browser.close();
  log('aim probe done');
})().catch(e => { log('FATAL: ' + e.message); process.exit(1); });
