// Dynamic ballooning sampler: boots the local deploy, starts the showcase
// match via the retry-click flow (see probe.cjs notes), then samples PER-FRAME
// bone-quaternion jumps + mesh bounding-box oscillation + _cj ratios in-page.
// Produces the BEFORE baseline for the body-proportions fix (or the AFTER
// numbers when run against a fixed engine).
const { chromium } = require('playwright');
const fs = require('fs');
const OUT = __dirname + '/../dynamic.log';
// IN-PROCESS STATIC SERVER (replaces the separate python http.server, which kept
// dying in runtime restarts and killed two sampler attempts with ERR_CONNECTION_REFUSED):
// serves local-deploy/ on 127.0.0.1:8000, so the sampler has no cross-process
// dependency — if the sampler lives, the server lives with it.
const http = require('http'), path = require('path');
const ROOT = path.join(__dirname, '..', 'local-deploy');
const MIME = { '.html':'text/html', '.js':'text/javascript', '.json':'application/json',
  '.glb':'model/gltf-binary', '.gltf':'model/gltf+json', '.css':'text/css',
  '.png':'image/png', '.jpg':'image/jpeg', '.wasm':'application/wasm' };
const server = http.createServer((req, res) => {
  try{
    // NOTE: do NOT use `new URL(...)` here — sampler.cjs already defines
    // `const URL = 'http://127.0.0.1:8000/...'` (the page URL), which shadows the
    // global URL constructor ("URL is not a constructor" -> 500 on every request).
    const p = path.normalize(path.join(ROOT, decodeURIComponent(req.url.split('?')[0])));
    if(!p.startsWith(ROOT)){ console.log('SRV 403', req.url); res.writeHead(403); res.end(); return; }
    fs.stat(p, (e, st) => {
      if(e || !st.isFile()){ console.log('SRV 404', req.url, e && e.code); res.writeHead(404); res.end('not found'); return; }
      res.writeHead(200, { 'Content-Type': MIME[path.extname(p)] || 'application/octet-stream', 'Content-Length': st.size });
      fs.createReadStream(p).pipe(res);
    });
  }catch(e){ console.log('SRV 500', req.url, e.message); try{ res.writeHead(500); res.end(); }catch(e2){} }
});
server.listen(8000, '127.0.0.1', () => console.log('SRV LISTENING on 8000, ROOT=' + ROOT));
server.on('error', (e) => console.log('SRV LISTEN ERROR', e.code, e.message));
function log(s){ const line = '[' + ((Date.now()-T0)/1000).toFixed(1) + 's] ' + s; console.log(line); fs.appendFileSync(OUT, line + '\n'); }
const T0 = Date.now();
const sleep = ms => new Promise(r => setTimeout(r, ms));
const URL = 'http://127.0.0.1:8000/bannon-v3/BANNON_v150.html';
(async () => {
  const browser = await chromium.launch({ executablePath: process.env.BANNON_CHROMIUM,
    args: ['--use-gl=angle', '--use-angle=swiftshader', '--no-sandbox',
           '--autoplay-policy=no-user-gesture-required',
           '--disable-dev-shm-usage', '--js-flags=--max-old-space-size=2048'] });
  const page = await browser.newPage({ viewport: { width: 1280, height: 720 } });
  page.on('pageerror', e => log('PAGEERROR: ' + String(e.message).slice(0, 200)));
  await page.goto(URL, { waitUntil: 'commit', timeout: 120000 });
  log('page loaded, waiting for menu+showcase');
  let ready = false;
  for (let i = 0; i < 400; i++){
    const r = await page.evaluate(() => { try{
      const menu = document.getElementById('mainMenu');
      return { menuVis: !!(menu && !menu.classList.contains('hidden')),
        sc: typeof window.BANNON_SHOWCASE_MATCH !== 'undefined' };
    }catch(e){ return {}; } }).catch(() => ({}));
    if (r.menuVis && r.sc){ ready = true; log('MENU+SHOWCASE ready'); break; }
    await sleep(2000);
  }
  if (!ready){ log('BOOT TIMEOUT'); await browser.close(); return; }
  await sleep(2000);
  // clear the menu pair so the gate builds the showcase pair from MATCH_SETUP
  await page.evaluate(() => { try{ (new Function('fighters=[]; return true;'))(); }catch(e){} });
  const pr = await page.evaluate(() => { try{ return window.BANNON_SHOWCASE_MATCH.play({ demo: true }); }catch(e){ return { err: String(e.message) }; } });
  log('play#1: ok=' + pr.ok + ' reason=' + (pr.reason || 'none'));
  // wait for the preview pair's models to bind (gate times out at 120s and
  // parks on the failure UI; the loads continue in the background)
  let bound = false;
  for (let i = 0; i < 300; i++){
    const st = await page.evaluate(() => { try{
      const F = (new Function('try{ return typeof fighters!=="undefined"?fighters:[]; }catch(e){ return []; }'))();
      return { p1: !!(F[0] && F[0].model), p2: !!(F[1] && F[1].model),
        n1: (F[0] && F[0].opts && F[0].opts.name), n2: (F[1] && F[1].opts && F[1].opts.name) };
    }catch(e){ return {}; } }).catch(() => ({}));
    if (st.p1 && st.p2){ bound = true; log('PREVIEW MODELS BOUND: ' + st.n1 + ' vs ' + st.n2); break; }
    if (i % 15 === 0) log('bind poll ' + i + ': p1=' + st.p1 + ' p2=' + st.p2);
    await sleep(2000);
  }
  if (!bound){ log('MODELS NEVER BOUND — aborting'); await browser.close(); return; }
  // the gate parked on the failure UI at its 120s timeout; the models are bound
  // now, so RETRY re-polls, sees all-settled, and proceeds to the real fight
  const retry = await page.evaluate(() => { try{
    const b = document.getElementById('bannonLoadRetry');
    if (!b) return 'no-retry-button';
    const vis = b.offsetParent !== null;
    b.click();
    return 'clicked visible=' + vis;
  }catch(e){ return 'ERR:' + e.message; } }).catch(e => 'eval-err:' + e.message);
  log('retry click: ' + retry);
  // wait for the real match: gs=fight + new fighters' models bound
  let fight = false;
  for (let i = 0; i < 300; i++){
    const st = await page.evaluate(() => { try{
      const F = (new Function('try{ return typeof fighters!=="undefined"?fighters:[]; }catch(e){ return []; }'))();
      const gs = (new Function('try{ return typeof gameState!=="undefined"?gameState:null; }catch(e){ return "err"; }'))();
      return { gs, p1: !!(F[0] && F[0].model), p2: !!(F[1] && F[1].model),
        s1: F[0] && F[0].state, s2: F[1] && F[1].state };
    }catch(e){ return {}; } }).catch(() => ({}));
    if (st.gs === 'fight' && st.p1 && st.p2){ fight = true; log('FIGHT RUNNING, models bound: states ' + st.s1 + '/' + st.s2); break; }
    if (i % 15 === 0) log('fight poll ' + i + ': gs=' + st.gs + ' p1=' + st.p1 + ' p2=' + st.p2);
    await sleep(2000);
  }
  if (!fight){ log('FIGHT NEVER STARTED — aborting'); await browser.close(); return; }
  // install the in-page per-frame sampler
  await page.evaluate(() => {
    window.__DYN = { frames: 0, maxJump: 0, jumps10: 0, jumps30: 0, jumps60: 0,
      perBone: {}, bboxW: [1e9, -1e9], bboxH: [1e9, -1e9], bboxD: [1e9, -1e9],
      cjMin: {}, cjMax: {}, softMax: 0, samples: 0 };
    const prevQ = new Map();
    const _q = new THREE.Quaternion();
    function angDeg(a, b){
      let d = a.x*b.x + a.y*b.y + a.z*b.z + a.w*b.w;
      d = Math.min(1, Math.abs(d));
      return 2*Math.acos(d)*180/Math.PI;
    }
    window.__dynStop = false;
    function tick(){
      if (window.__dynStop) return;
      try{
        const F = (new Function('try{ return typeof fighters!=="undefined"?fighters:[]; }catch(e){ return []; }'))();
        const D = window.__DYN;
        D.frames++;
        for (let fi = 0; fi < 2; fi++){
          const f = F[fi]; if (!f || !f.model) continue;
          const mp = f.model.userData.mapped || [];
          for (const m of mp){
            if (!m.bone) continue;
            const key = (fi ? 'p2:' : 'p1:') + m.bone.name;
            const q = m.bone.quaternion;
            const pq = prevQ.get(key);
            if (pq){
              const j = angDeg(pq, q);
              if (j > D.maxJump) D.maxJump = j;
              if (j > 10) D.jumps10++;
              if (j > 30) D.jumps30++;
              if (j > 60) D.jumps60++;
              if (!D.perBone[key] || j > D.perBone[key]) D.perBone[key] = j;
            }
            if (!pq) prevQ.set(key, q.clone()); else pq.copy(q);
          }
          // soft-bone (pec/gut helper) rotation magnitude this frame
          const sb = f.model.userData.softBones || [];
          for (const s of sb){
            if (!s.b || !s.rq) continue;
            const j = angDeg(s.rq, s.b.quaternion);
            if (j > D.softMax) D.softMax = j;
          }
          // _cj segment ratios vs _modelSeg (the #333 correction under fire)
          if (f._cj && f._modelSeg){
            const C = f._cj, ms = f._modelSeg;
            const LK = [['chest','pelvis'],['head','chest'],['shL','chest'],['elL','shL'],['haL','elL'],
              ['shR','chest'],['elR','shR'],['haR','elR'],['hipL','pelvis'],['knL','hipL'],['ftL','knL'],
              ['hipR','pelvis'],['knR','hipR'],['ftR','knR']];
            for (const pr of LK){
              const a = C[pr[1]], b = C[pr[0]], L = ms[pr[0]];
              if (!a || !b || !(L > 0)) continue;
              const d = Math.hypot(b.x-a.x, b.y-a.y, b.z-a.z);
              const r = d / L;
              const k = (fi ? 'p2:' : 'p1:') + pr[0];
              if (D.cjMin[k] == null || r < D.cjMin[k]) D.cjMin[k] = r;
              if (D.cjMax[k] == null || r > D.cjMax[k]) D.cjMax[k] = r;
            }
          }
          // mesh bbox every 10th frame (Box3 is expensive)
          if (D.frames % 10 === 0){
            try{
              const box = new THREE.Box3().setFromObject(f.model);
              const sz = new THREE.Vector3(); box.getSize(sz);
              if (sz.x > 0.01){
                if (sz.x < D.bboxW[0]) D.bboxW[0] = sz.x;
                if (sz.x > D.bboxW[1]) D.bboxW[1] = sz.x;
                if (sz.y < D.bboxH[0]) D.bboxH[0] = sz.y;
                if (sz.y > D.bboxH[1]) D.bboxH[1] = sz.y;
                if (sz.z < D.bboxD[0]) D.bboxD[0] = sz.z;
                if (sz.z > D.bboxD[1]) D.bboxD[1] = sz.z;
                D.samples++;
              }
            }catch(e){}
          }
        }
      }catch(e){}
      requestAnimationFrame(tick);
    }
    requestAnimationFrame(tick);
  });
  log('sampler installed — sampling 90s of fight');
  // screenshot mid-sample for the visual record
  await sleep(30000);
  try{ await page.screenshot({ path: __dirname + '/../evidence-current/dyn_fight30.png', timeout: 120000 }); log('screenshot dyn_fight30.png'); }catch(e){ log('screenshot fail: ' + e.message.slice(0,100)); }
  await sleep(60000);
  const dyn = await page.evaluate(() => { try{ window.__dynStop = true; return window.__DYN; }catch(e){ return { err: String(e.message) }; } });
  log('DYNAMIC RESULT: ' + JSON.stringify(dyn, null, 1).slice(0, 4000));
  try{ await page.screenshot({ path: __dirname + '/../evidence-current/dyn_fight90.png', timeout: 120000 }); log('screenshot dyn_fight90.png'); }catch(e){ log('screenshot fail: ' + e.message.slice(0,100)); }
  await browser.close();
  log('sampler done');
})().catch(e => { log('FATAL: ' + e.message); process.exit(1); });
