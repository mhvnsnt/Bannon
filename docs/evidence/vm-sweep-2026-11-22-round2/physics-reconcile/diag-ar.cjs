// diag-ar.cjs — focused AR diagnostic: why can't the motors stand the
// body up after the bell? Boots the game (same phone conditions as the
// verify harness), waits for the bell + 10 s, then samples AR internals
// every 2 s for 40 s: per fighter — state, body pelvis Y, ghost pelvis Y,
// ds.fallen, ds.strength (the DIAL), af, body knee bends + hip angles
// (computed from body orientations), knee motor targets (recomputed from
// the ghost via the exported kneeBendMotor + animJoint dirs), and the
// body torso lean. Then a probe: force the knee motors to target 0 at
// full stiffness and lift the pelvis, and report whether the body stands.
const http = require('http');
const fs = require('fs');
const path = require('path');
const ROOT = process.env.REPRO_ROOT || '/home/ubuntu/bannon-physics-reconcile/test-root';
const OUT = process.env.REPRO_OUT || '/home/ubuntu/bannon-physics-reconcile/repro/diag1';
const PORT = parseInt(process.env.REPRO_PORT || '8948', 10);
fs.mkdirSync(OUT, { recursive: true });
const MIME = { '.html':'text/html','.js':'text/javascript','.json':'application/json',
  '.glb':'model/gltf-binary','.png':'image/png','.jpg':'image/jpeg','.css':'text/css',
  '.wasm':'application/wasm','.bin':'application/octet-stream' };
const srv = http.createServer((req, res) => {
  let p = decodeURIComponent(req.url.split('?')[0]);
  if (p === '/') p = '/BANNON_v150.html';
  const f = path.join(ROOT, p);
  if (!f.startsWith(ROOT) || !fs.existsSync(f) || fs.statSync(f).isDirectory()){ res.writeHead(404); return res.end('not found'); }
  res.writeHead(200, { 'Content-Type': MIME[path.extname(f).toLowerCase()] || 'application/octet-stream', 'Cache-Control': 'no-cache' });
  fs.createReadStream(f).pipe(res);
});
const sleep = ms => new Promise(r => setTimeout(r, ms));
(async () => {
  const { chromium } = require('playwright');
  await new Promise(r => srv.listen(PORT, r));
  const T0 = Date.now();
  const t = () => +((Date.now() - T0)/1000).toFixed(1);
  const browser = await chromium.launch({
    executablePath: process.env.BANNON_CHROMIUM,
    args: ['--use-gl=angle', '--use-angle=swiftshader', '--no-sandbox', '--no-proxy-server',
           '--proxy-bypass-list=<-loopback>', '--autoplay-policy=no-user-gesture-required',
           '--disable-dev-shm-usage', '--js-flags=--max-old-space-size=2048']
  });
  const ctx = await browser.newContext({ viewport: { width: 412, height: 915 }, isMobile: true, hasTouch: true, deviceScaleFactor: 1 });
  const page = await ctx.newPage();
  const cdp = await ctx.newCDPSession(page);
  await cdp.send('Emulation.setCPUThrottlingRate', { rate: 4 });
  await cdp.send('Network.enable');
  await cdp.send('Network.emulateNetworkConditions', { offline: false, latency: 100,
    downloadThroughput: (8 * 1024 * 1024) / 8, uploadThroughput: (4 * 1024 * 1024) / 8 });
  const rapierDir = path.join(ROOT, 'node_modules/@dimforge/rapier3d-compat');
  const esFile = path.join(rapierDir, 'rapier.es.js');
  const wasmFile = path.join(rapierDir, 'rapier_wasm3d_bg.wasm');
  if (fs.existsSync(esFile) && fs.existsSync(wasmFile)) {
    await page.route('https://esm.sh/@dimforge/rapier3d-compat@0.14.0', r => r.fulfill({ contentType: 'text/javascript', body: fs.readFileSync(esFile) }));
    await page.route('**/rapier_wasm3d_bg.wasm', r => r.fulfill({ contentType: 'application/wasm', body: fs.readFileSync(wasmFile) }));
  }
  await page.route('**/assets/models/crowd/*', r => r.abort('failed'));
  await page.route('**/assets/models/arena_props/*', r => r.abort('failed'));
  await page.route('**/health', r => r.abort('failed'));
  await page.route('**/api/forge*', r => r.abort('failed'));
  const ev = async (fn, timeoutMs) => {
    try { return await Promise.race([ page.evaluate(fn), new Promise((_, rej) => setTimeout(() => rej(new Error('EV_TIMEOUT')), timeoutMs || 60000)) ]); }
    catch (e) { console.log('[' + t() + 's] EV FAILED: ' + String(e.message).slice(0, 80)); return null; }
  };
  await page.goto(`http://127.0.0.1:${PORT}/BANNON_v150.html`, { waitUntil: 'commit', timeout: 180000 });
  let menuAt = null;
  for (let i = 0; i < 180 && !menuAt; i++){
    await sleep(5000);
    const b = await ev(`(function(){ try{ return { gs: (typeof gameState !== 'undefined') ? gameState : null, bootGone: document.getElementById('bootScreen') === null, mv: !!(window.BANNON_MOVEMENT && window.BANNON_MOVEMENT.__installed), ar: !!(window.BANNON_ACTIVERAGDOLL && window.BANNON_ACTIVERAGDOLL.version) }; }catch(e){ return {}; } })()`);
    if (b && b.gs === 'menu' && b.bootGone && b.mv && b.ar) menuAt = t();
  }
  console.log('[' + t() + 's] MENU at ' + menuAt + 's');
  if (!menuAt){ console.log('MENU NOT REACHED'); await browser.close(); srv.close(); process.exit(1); }
  for (let i = 0; i < 20; i++){
    const r = await ev(`(function(){ try{ if (window.BANNON_PERF && window.BANNON_PERF.setTier){ window.BANNON_PERF.setTier(4); return 'tier4'; } return 'no-perf'; }catch(e){ return 'err'; } })()`);
    if (r === 'tier4') break;
    await sleep(3000);
  }
  await page.evaluate(() => { const b = document.getElementById('btnFight'); if (b) b.click(); });
  let selectAt = null;
  for (let i = 0; i < 120 && !selectAt; i++){
    await sleep(2500);
    const s = await ev(`(function(){ try{ const cs = document.getElementById('charSelect'); return !!(cs && cs.classList.contains('show')); }catch(e){ return false; } })()`);
    if (s) selectAt = t();
  }
  await sleep(8000);
  await page.evaluate(() => { const s = document.getElementById('csStart'); if (s) s.click(); });
  let fightAt = null;
  for (let i = 0; i < 240 && !fightAt; i++){
    await sleep(2500);
    const g = await ev(`(function(){ try{ return (typeof gameState !== 'undefined') ? gameState : null; }catch(e){ return null; } })()`);
    if (g === 'fight') fightAt = t();
  }
  console.log('[' + t() + 's] FIGHT at ' + fightAt + 's');
  if (!fightAt){ console.log('FIGHT NEVER REACHED'); await browser.close(); srv.close(); process.exit(1); }
  // Freeze P2 AI for a clean window (P1 AI stays live so there is motion).
  await ev(`(function(){ try{ if (fighters[1]){ fighters[1].__savedAI = fighters[1].updateAI; fighters[1].updateAI = function(){}; return 'p2-frozen'; } return 'no-p2'; }catch(e){ return 'freeze-err'; } })()`);
  let bellAt = null;
  for (let i = 0; i < 120 && !bellAt; i++){
    await sleep(3000);
    const c = await ev(`(function(){ try{ if (window.BANNON_PHASE && window.BANNON_PHASE.combatActive) return window.BANNON_PHASE.combatActive(); return true; }catch(e){ return true; } })()`);
    if (c) bellAt = t();
  }
  console.log('[' + t() + 's] BELL at ' + bellAt + 's');
  if (!bellAt){ console.log('NO BELL'); await browser.close(); srv.close(); process.exit(1); }
  await sleep(10000); // let the post-bell state settle
  // ---- sample fn: AR internals per fighter ----
  const sampleFn = `(function(){ try{
    const AR = window.BANNON_ACTIVERAGDOLL;
    function yWorld(b){ const q = b.rotation(); // q * (0,1,0)
      const x=q.x, y=q.y, z=q.z, w=q.w;
      return { x: 2*(x*y + z*w), y: 1 - 2*(x*x + z*z), z: 2*(y*z - x*w) }; }
    function ang(a, b){ const d = Math.max(-1, Math.min(1, a.x*b.x + a.y*b.y + a.z*b.z)); return Math.acos(d); }
    const out = { t: performance.now(), fighters: [] };
    for (let i = 0; i < Math.min(2, fighters.length); i++){
      const f = fighters[i];
      const by = f._ar && f._ar.byName;
      const ds = f._arDrive || {};
      const fl = ((typeof RING !== 'undefined' && RING.floorY)||0) + (f.zoneY||0);
      const r = { state: f.state, rag: !!f.ragdoll, hp: Math.round(f.hp||0),
        bPelY: by && by.pelvis ? +(by.pelvis.translation().y - fl).toFixed(3) : null,
        fallen: !!ds.fallen, strength: ds.strength != null ? +ds.strength.toFixed(3) : null,
        af: typeof f._mvAF === 'number' ? +f._mvAF.toFixed(2) : null,
        exert: typeof f._exert === 'number' ? +f._exert.toFixed(2) : (f._exert ? 'obj' : null),
        stamina: typeof f.stamina === 'number' ? +f.stamina.toFixed(2) : null };
      try{ const g = f.animJoint('pelvis'); r.gPelY = +g.y.toFixed(3); }catch(e){}
      if (by){
        // body knee bend: angle between thigh -Y and shin +Y... use the
        // thigh/shin Y axes: straight leg => thigh Y and shin Y parallel
        // (both point down the leg); folded => large angle between them.
        // (Sign/magnitude only — compares body vs ghost below.)
        try{
          const tL = yWorld(by.uLegL), sL = yWorld(by.lLegL);
          const tR = yWorld(by.uLegR), sR = yWorld(by.lLegR);
          r.kneeL = +ang(tL, sL).toFixed(3); r.kneeR = +ang(tR, sR).toFixed(3);
        }catch(e){}
        try{
          const pY = yWorld(by.pelvis), tY = yWorld(by.torso);
          r.torsoLean = +ang(tY, {x:0,y:1,z:0}).toFixed(3);
          r.hipL = by.uLegL ? +ang(pY, yWorld(by.uLegL)).toFixed(3) : null;
          r.hipR = by.uLegR ? +ang(pY, yWorld(by.uLegR)).toFixed(3) : null;
        }catch(e){}
        // knee motor targets: recompute ghost bend via exported kneeBendMotor
        try{
          const gL = f.animJoint('thighL') || f.animJoint('uLegL');
          const gS = f.animJoint('shinL') || f.animJoint('lLegL');
          r.ghostJoints = { thighL: !!gL, shinL: !!gS };
        }catch(e){}
        try{ r.kneesMotored = Object.keys(ds.knees||{}); r.buildBend = ds.buildBend || null; }catch(e){}
      }
      out.fighters.push(r);
    }
    out.ar = AR ? AR.statsSummary() : null;
    return out;
  }catch(e){ return { error: String(e.message).slice(0,200) }; } })()`;
  const samples = [];
  for (let i = 0; i < 20; i++){
    await sleep(2000);
    const s = await ev(sampleFn, 30000);
    if (s && !s.error){
      s.wall = t(); s.bellPlus = +(t() - bellAt).toFixed(1);
      samples.push(s);
      for (const f of s.fighters){
        console.log('[' + t() + 's] ' + f.state + ' bPelY=' + f.bPelY + ' gPelY=' + f.gPelY +
          ' fallen=' + f.fallen + ' str=' + f.strength + ' af=' + f.af + ' exert=' + f.exert + ' stam=' + f.stamina +
          ' kneeL=' + f.kneeL + ' kneeR=' + f.kneeR + ' hipL=' + f.hipL + ' hipR=' + f.hipR + ' lean=' + f.torsoLean);
      }
    }
  }
  // ---- probe: force knee motors to 0 at full stiffness + lift pelvis ----
  console.log('[' + t() + 's] PROBE: forcing knee motors to 0 @1200 + pelvis lift');
  const probe = await ev(`(function(){ try{
    const out = [];
    for (let i = 0; i < Math.min(2, fighters.length); i++){
      const f = fighters[i];
      const ds = f._arDrive || {};
      for (const key in (ds.knees||{})){
        try{ ds.knees[key].configureMotorPosition(0, 1200, 120); out.push('knee ' + key + ' forced'); }
        catch(e){ out.push('knee ' + key + ' ERR ' + String(e.message).slice(0,60)); }
      }
      try{ const p = f._ar.byName.pelvis; const v = p.linvel(); p.setLinvel({x: v.x, y: 3, z: v.z}, true); out.push('pelvis lifted'); }
      catch(e){ out.push('pelvis lift ERR'); }
    }
    return out;
  }catch(e){ return ['probe-err ' + String(e.message).slice(0,80)]; } })()`);
  console.log('probe: ' + JSON.stringify(probe));
  await sleep(6000);
  const after = await ev(sampleFn, 30000);
  console.log('AFTER PROBE: ' + JSON.stringify(after && after.fighters));
  fs.writeFileSync(path.join(OUT, 'diag_samples.json'), JSON.stringify({ samples, probe, after }, null, 1));
  await browser.close();
  srv.close();
  console.log('DIAG DONE at ' + t() + 's -> ' + OUT);
})().catch(e => { console.error('FATAL: ' + (e && e.stack || e)); process.exit(1); });
