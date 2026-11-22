// probe2-knockdown.cjs — v1.0.9 diagnosis probe #2. Probe #1 found the
// smoking gun's SHAPE but not its location: at staging, the pelvis-to-
// support distance was ~3.7-3.9m for BOTH fighters (even the standing
// one), and the standing fighter's pelvis body was moving at 4.4 m/s —
// but it recorded only foot Y, not XZ, and its node-side samples (3-7s
// apart under load) missed the bell entirely. This probe records FULL
// positions (x,y,z) for _arV feet + _arV pelvis + Rapier pelvis +
// animJoint pelvis/feet + J pelvis, via a PAGE-SIDE 500ms recorder
// (window.__probeLog) that samples whenever the page gets CPU — no CDP
// round-trip per sample, so it catches the bell->knockdown window even
// under starvation. Run with REPRO_STAGE_ONLY=1; writes
// probe_report.json (verdict + samples) into REPRO_OUT.
// Boots the overlay game, starts a fight, stages the fighters, then samples
// every Rapier body's translation/linvel finiteness + BANNON_MOVEMENT stats
// (badVals/lastBad) for 90s of fight time. Screenshots the ring at the end.
// PASS: zero NaN bodies, badVals=0, fighters visible.
// FAIL: any NaN body, or badVals>0 (lastBad names the source).
const http = require('http');
const fs = require('fs');
const path = require('path');
const ROOT = process.env.REPRO_ROOT || '/home/hatch/workspace/bannon-movement/fix/test-root';
const OUT = process.env.REPRO_OUT || '/home/hatch/workspace/bannon-movement/fix/repro';
const PORT = parseInt(process.env.REPRO_PORT || '8936', 10);
// Bisection support (2026-11-20): REPRO_CFG='{"stiffness":false}' injects a
// BANNON_MOVEMENT_CFG override via addInitScript (runs before page scripts,
// so the brick's install-time CFG merge sees it). REPRO_STAGE_ONLY=1 exits
// right after staging + the standing wait, reporting the STAGE rag verdict
// (the boot-knockdown signal) without the 90s health sampler.
const REPRO_CFG = process.env.REPRO_CFG ? JSON.parse(process.env.REPRO_CFG) : null;
const STAGE_ONLY = process.env.REPRO_STAGE_ONLY === '1';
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
  const warnings = [];
  const browser = await chromium.launch({
    executablePath: process.env.BANNON_CHROMIUM,
    args: ['--use-gl=angle', '--use-angle=swiftshader', '--no-sandbox', '--no-proxy-server',
           '--proxy-bypass-list=<-loopback>', '--autoplay-policy=no-user-gesture-required',
           '--disable-dev-shm-usage', '--js-flags=--max-old-space-size=2048']
  });
  const ctx = await browser.newContext({ viewport: { width: 412, height: 915 }, isMobile: true, hasTouch: true, deviceScaleFactor: 1 });
  const page = await ctx.newPage();
  if (REPRO_CFG){
    console.log('[' + t() + 's] REPRO_CFG override: ' + JSON.stringify(REPRO_CFG));
    await page.addInitScript(cfg => { window.BANNON_MOVEMENT_CFG = cfg; }, REPRO_CFG);
  }
  page.on('console', m => { if (m.type() === 'warning' || m.type() === 'error') warnings.push(m.type() + ': ' + m.text().slice(0, 300)); });
  page.on('pageerror', e => warnings.push('PAGEERROR: ' + String(e.message).slice(0, 200)));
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
  console.log('[' + t() + 's] goto overlay');
  await page.goto(`http://127.0.0.1:${PORT}/BANNON_v150.html`, { waitUntil: 'commit', timeout: 120000 });

  // Boot to menu (true signal: bootScreen removed + brick installed).
  let menuAt = null;
  for (let i = 0; i < 60 && !menuAt; i++){
    await sleep(5000);
    const b = await ev(`(function(){ try{
      return { gs: (typeof gameState !== 'undefined') ? gameState : null,
               bootGone: document.getElementById('bootScreen') === null,
               mv: !!(window.BANNON_MOVEMENT && window.BANNON_MOVEMENT.__installed) };
    }catch(e){ return {}; } })()`);
    if (b && b.gs === 'menu' && b.bootGone && b.mv) menuAt = t();
  }
  console.log('[' + t() + 's] MENU at ' + menuAt + 's');
  if (!menuAt){ console.log('MENU NOT REACHED'); await browser.close(); srv.close(); process.exit(1); }
  // PERF potato (same as capture).
  for (let i = 0; i < 20; i++){
    const r = await ev(`(function(){ try{ if (window.BANNON_PERF && window.BANNON_PERF.setTier){ window.BANNON_PERF.setTier(4); return 'tier4'; } return 'no-perf'; }catch(e){ return 'err'; } })()`);
    if (r === 'tier4') break;
    await sleep(3000);
  }
  await page.evaluate(() => { const b = document.getElementById('btnFight'); if (b) b.click(); });
  let selectAt = null;
  for (let i = 0; i < 60 && !selectAt; i++){
    await sleep(2500);
    const s = await ev(`(function(){ try{ const cs = document.getElementById('charSelect'); return !!(cs && cs.classList.contains('show')); }catch(e){ return false; } })()`);
    if (s) selectAt = t();
  }
  console.log('[' + t() + 's] SELECT at ' + selectAt + 's');
  await sleep(8000);
  await page.evaluate(() => { const s = document.getElementById('csStart'); if (s) s.click(); });
  let fightAt = null;
  for (let i = 0; i < 120 && !fightAt; i++){
    await sleep(2500);
    const g = await ev(`(function(){ try{ return (typeof gameState !== 'undefined') ? gameState : null; }catch(e){ return null; } })()`);
    if (g === 'fight') fightAt = t();
  }
  console.log('[' + t() + 's] FIGHT at ' + fightAt + 's');
  // Freeze P2's AI as soon as the fight state is reached (v1.0.2 repro lesson:
  // the ~35s entrance/combat-live window left P2's AI live and it knocked P1
  // down before staging; staging can't clear a ragdoll).
  await ev(`(function(){ try{ if (fighters[1]) fighters[1].updateAI = function(){}; return 'p2-frozen'; }catch(e){ return 'freeze-err'; } })()`);
  // KNOCKDOWN PROBE #2 (v1.0.9 diagnosis): page-side recorder. Probe #1
  // showed supD ~3.7-3.9m at staging (both fighters) + a standing pelvis
  // body moving at 4.4 m/s, but recorded only foot Y and missed the bell
  // (node-side evals 3-7s apart under load). This recorder runs IN the
  // page every 500ms and logs FULL positions, so it catches the
  // bell->knockdown window whenever the page gets CPU. Node just reads
  // the array at the end (one eval).
  await ev(`(function(){ try{
    window.__probeLog = [];
    function v3(o){ try{ if(!o) return null; if(typeof o.x!=='number') return null;
      return [+o.x.toFixed(2), +o.y.toFixed(2), +o.z.toFixed(2)]; }catch(e){ return null; } }
    function snap(f){
      if (!f) return null;
      let animPel = null, animFtL = null, animFtR = null;
      try{ animPel = v3(f.animJoint('pelvis')); }catch(e){}
      try{ animFtL = v3(f.animJoint('ftL')); }catch(e){}
      try{ animFtR = v3(f.animJoint('ftR')); }catch(e){}
      let rapPel = null, rapPelV = null;
      try{ const pb = f._ar && f._ar.byName && f._ar.byName.pelvis;
        if (pb){ rapPel = v3(pb.translation()); rapPelV = v3(pb.linvel()); } }catch(e){}
      let arPel = null, arFtL = null, arFtR = null;
      try{ const V = f._arV;
        if (V){ if (V.pelvis) arPel = v3(V.pelvis.pos);
          if (V.ftL) arFtL = v3(V.ftL.pos); if (V.ftR) arFtR = v3(V.ftR.pos); } }catch(e){}
      let jPel = null;
      try{ jPel = (f.J && f.J.pelvis) ? v3(f.J.pelvis.pos) : null; }catch(e){}
      return { rag: !!f.ragdoll, state: f.state,
        x: +(f.x||0).toFixed(2), z: +(f.z||0).toFixed(2),
        rv: f._mvRootV ? [+f._mvRootV.x.toFixed(2), +f._mvRootV.z.toFixed(2)] : null,
        af: (typeof f._mvAF === 'number') ? +f._mvAF.toFixed(2) : null,
        arSeed: !!f._arSeed, animPel, animFtL, animFtR, rapPel, rapPelV, arPel, arFtL, arFtR, jPel };
    }
    window.__probeTimer = setInterval(function(){
      try{
        let mv = null;
        try{ const s = window.BANNON_MOVEMENT ? window.BANNON_MOVEMENT.stats() : null;
          if (s) mv = { gov: s.govClamps, tel: s.teleports, gr: s.gateResets, err: s.errs, bad: s.badVals }; }catch(e){}
        let ca = null;
        try{ ca = (window.BANNON_PHASE && window.BANNON_PHASE.combatActive) ? window.BANNON_PHASE.combatActive() : true; }catch(e){ ca = true; }
        window.__probeLog.push({ t: +(performance.now()/1000).toFixed(1),
          gs: (typeof gameState !== 'undefined') ? gameState : null,
          combatActive: ca, combatLive: window.__combatLive, mv,
          f0: snap(fighters[0]), f1: snap(fighters[1]) });
        if (window.__probeLog.length > 900) window.__probeLog.shift();
      }catch(e){}
    }, 500);
    return 'recorder-installed';
  }catch(e){ return 'recorder-err:' + String(e.message).slice(0,80); } })()`, 60000);
  console.log('[' + t() + 's] RECORDER installed, waiting for combat-live + 20s');
  // Wait until combat has been live ~20s (poll like the repro), then read
  // the log in one eval. Cap the wait so a never-live run still stages.
  let firstLiveAt = null;
  for (let i = 0; i < 40; i++){
    await sleep(3000);
    const c = await ev(`(function(){ try{ if (window.BANNON_PHASE && window.BANNON_PHASE.combatActive) return window.BANNON_PHASE.combatActive(); return true; }catch(e){ return true; } })()`);
    if (c && firstLiveAt === null) firstLiveAt = t();
    if (firstLiveAt !== null && t() - firstLiveAt >= 20) break;
  }
  console.log('[' + t() + 's] COMBAT LIVE at ' + firstLiveAt + 's (probe2)');
  let samples = null;
  for (let a = 0; a < 3 && samples == null; a++){
    samples = await ev(`(function(){ try{ return window.__probeLog || []; }catch(e){ return null; } })()`, 120000);
    if (samples == null) await sleep(10000);
  }
  console.log('[' + t() + 's] PROBE LOG read: ' + (samples ? samples.length : 'null') + ' records');
  // Retry the stage eval: under machine load the page's main thread can be
  // blocked for minutes at fight start (clip-load burst), and a single
  // 60s-timeout eval returns null — which is UNKNOWN, not a rag verdict.
  let staged = null;
  for (let attempt = 0; attempt < 3 && staged == null; attempt++){
    if (attempt > 0){ console.log('[' + t() + 's] STAGE retry #' + attempt); await sleep(10000); }
    staged = await ev(`(function(){ try{
    const f0 = fighters[0], f1 = fighters[1];
    f1.updateAI = function(){};
    f1.x = -2.6; f1.z = 0; if (!f1.ragdoll){ f1.state = 'idle'; f1.stateTime = 0; }
    f0.x = 0; f0.z = 0; if (!f0.ragdoll){ f0.state = 'idle'; f0.stateTime = 0; }
    f0.facing = Math.PI; f1.facing = 0;
    return 'staged rag=' + (!!f0.ragdoll) + '/' + (!!f1.ragdoll);
  }catch(e){ return 'stage-err:' + String(e.message).slice(0,80); } })()`, 120000);
  }
  console.log('[' + t() + 's] STAGE: ' + staged);
  // Wait for P1 to be standing (engine's own getup if he was knocked down),
  // then re-stage positions. STAGE_ONLY skips the wait: the verdict is the
  // STAGE rag string, and a ragged run would burn the full 150s for nothing.
  if (!STAGE_ONLY) { let standing = false;
    for (let i = 0; i < 30 && !standing; i++){
      await sleep(5000);
      standing = await ev(`(function(){ try{ const f0 = fighters[0];
        return !!(f0 && !f0.ragdoll && f0._ar && (f0.state === 'idle' || f0.state === 'walk'));
      }catch(e){ return false; } })()`);
    }
    console.log('[' + t() + 's] P1 standing after stage: ' + standing);
  }
  { await ev(`(function(){ try{ const f0 = fighters[0], f1 = fighters[1];
      if (f0 && !f0.ragdoll){ f0.x = 0; f0.z = 0; f0.state = 'idle'; f0.stateTime = 0; f0.facing = Math.PI; }
      if (f1 && !f1.ragdoll){ f1.x = -2.6; f1.z = 0; f1.state = 'idle'; f1.stateTime = 0; f1.facing = 0; }
      return 'restaged'; }catch(e){ return 'restage-err'; } })()`);
  }
  if (STAGE_ONLY){
    // Retry the verdict evals too (same freeze hazard as the stage eval).
    const evRetry = async (fn) => {
      for (let a = 0; a < 3; a++){
        const r = await ev(fn, 120000);
        if (r != null) return r;
        await sleep(10000);
      }
      return null;
    };
    const mvStats = await evRetry(`(function(){ try{ return window.BANNON_MOVEMENT ? window.BANNON_MOVEMENT.stats() : null; }catch(e){ return null; } })()`);
    const selfTest = await evRetry(`(function(){ try{ return window.BANNON_MOVEMENT ? window.BANNON_MOVEMENT.selfTest() : null; }catch(e){ return null; } })()`);
    const cfgEcho = await evRetry(`(function(){ try{ return window.BANNON_MOVEMENT ? window.BANNON_MOVEMENT.cfg : null; }catch(e){ return null; } })()`);
    const verdict = { menuAt, selectAt, fightAt, staged, cfg: REPRO_CFG, cfgEcho, selfTest, mvStats, samples,
      verdict: (typeof staged === 'string' && staged.indexOf('rag=false/false') >= 0) ? 'CLEAN' : ((typeof staged === 'string') ? 'RAGGED' : 'UNKNOWN') };
    console.log('STAGE-ONLY VERDICT: ' + JSON.stringify(verdict));
    fs.writeFileSync(path.join(OUT, 'probe_report.json'), JSON.stringify(verdict, null, 1));
    await ctx.close();
    await browser.close(); srv.close();
    console.log('REPRO DONE (stage-only) at ' + t() + 's');
    return;
  }

  // Body-health sampler: every 5s for 90s wall. Walk P1 a little so the
  // walk/run/gait code runs (hold 'd' in 10s bursts, alternating).
  const health = [];
  const checkBodies = ` (function(){ try{
    const out = { fighters: [], mv: null };
    for (let fi = 0; fi < Math.min(2, fighters.length); fi++){
      const f = fighters[fi];
      const fr = { i: fi, state: f.state, x: +(f.x||0).toFixed(2), z: +(f.z||0).toFixed(2),
                   bodies: 0, nanBodies: [], maxSpeed: 0, arVNull: 0,
                   rag: !!f.ragdoll, rk: !!(f._rk && f._rk.byName) };
      if (f._ar && f._ar.byName){
        for (const name in f._ar.byName){
          const b = f._ar.byName[name];
          fr.bodies++;
          try{
            const tp = b.translation(), v = b.linvel();
            const bad = !tp || !v || !isFinite(tp.x) || !isFinite(tp.y) || !isFinite(tp.z) ||
                        !isFinite(v.x) || !isFinite(v.y) || !isFinite(v.z);
            if (bad) fr.nanBodies.push(name);
            else fr.maxSpeed = Math.max(fr.maxSpeed, Math.hypot(v.x, v.y, v.z));
          }catch(e){ fr.nanBodies.push(name + ':err'); }
        }
      }
      if (f._arV){
        for (const j in f._arV){
          const p = f._arV[j] && f._arV[j].pos;
          if (p && (!isFinite(p.x) || !isFinite(p.y) || !isFinite(p.z))) fr.arVNull++;
        }
      }
      // spring pelvis height (the rebase proof)
      try{ fr.pelPosY = +(f.J.pelvis.pos.y).toFixed(3); fr.pelTgtY = +(f.J.pelvis.tgt.y).toFixed(3); }catch(e){}
      out.fighters.push(fr);
    }
    try{ out.mv = window.BANNON_MOVEMENT ? window.BANNON_MOVEMENT.stats() : null; }catch(e){}
    return out;
  }catch(e){ return { error: String(e.message).slice(0,120) }; } })() `;
  let keyDown = null;
  for (let i = 0; i < 18; i++){
    // alternate walk keys every 10s so the gait/foot-pin/root-FF code runs
    const want = (Math.floor(i / 2) % 2 === 0) ? 'd' : 'a';
    if (want !== keyDown){
      if (keyDown) { try{ await page.keyboard.up(keyDown); }catch(e){} }
      try{ await page.keyboard.down(want); }catch(e){}
      keyDown = want;
    }
    await sleep(5000);
    const h = await ev(checkBodies);
    if (h && !h.error){
      h.t = t();
      health.push(h);
      const f0 = h.fighters[0], f1 = h.fighters[1] || {};
      console.log('[' + t() + 's] P0 ' + (f0 ? (f0.state + ' (' + f0.x + ',' + f0.z + ') rag=' + f0.rag + ' rk=' + f0.rk + ' bodies=' + f0.bodies + ' nan=' + JSON.stringify(f0.nanBodies) + ' arVNull=' + f0.arVNull + ' pelY=' + f0.pelPosY + '/' + f0.pelTgtY + ' maxV=' + f0.maxSpeed.toFixed(2)) : '?') +
        ' | P1 nan=' + JSON.stringify(f1.nanBodies || '?') + ' rag=' + f1.rag +
        ' | mv: badVals=' + (h.mv ? h.mv.badVals : '?') + ' errs=' + (h.mv ? h.mv.errs : '?') + ' gov=' + (h.mv ? h.mv.govClamps : '?') + ' rebased=' + (h.mv ? h.mv.rebased : '?'));
    } else {
      console.log('[' + t() + 's] health check failed: ' + JSON.stringify(h));
    }
  }
  if (keyDown) { try{ await page.keyboard.up(keyDown); }catch(e){} }
  const CDP = await page.context().newCDPSession(page);
  try {
    const { data } = await CDP.send('Page.captureScreenshot', { format: 'png' });
    fs.writeFileSync(path.join(OUT, 'ring.png'), Buffer.from(data, 'base64'));
    console.log('SHOT ring.png');
  } catch (e) { console.log('SHOT FAILED ring.png'); }
  const mvStats = await ev(`(function(){ try{ return window.BANNON_MOVEMENT ? window.BANNON_MOVEMENT.stats() : null; }catch(e){ return null; } })()`);
  console.log('FINAL MV STATS:', JSON.stringify(mvStats, null, 1));
  console.log('WARNINGS (badVal logs live here):', JSON.stringify(warnings.filter(w => /MOVEMENT|PAGEERROR/i.test(w)), null, 1));
  fs.writeFileSync(path.join(OUT, 'repro_report.json'), JSON.stringify({ menuAt, selectAt, fightAt, health, mvStats, warnings }, null, 1));
  await ctx.close();
  await browser.close(); srv.close();
  console.log('REPRO DONE at ' + t() + 's');
})().catch(e => { console.error('FATAL: ' + (e && e.stack || e)); process.exit(1); });
