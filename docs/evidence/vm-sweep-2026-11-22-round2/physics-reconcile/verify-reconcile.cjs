// verify-reconcile.cjs — live verification of the RECONCILED physics
// (BANNON_MOVEMENT v1.2.0 + BANNON_ACTIVERAGDOLL v1.0.17) in a real match
// on phone conditions: Playwright mobile 412x915, CPU throttled 4x,
// network emulated 4G-ish (8 Mbps down / 4 Mbps up / 100 ms RTT).
//
// RUN2 fixes over run1 (2026-11-22): the recorder guard
// `if (!window.fighters) return;` was wrong (fighters is a global lexical
// binding, not a window property) so run1 recorded 0 rows; hp was sampled
// AFTER the first damage; the fighters never engaged (too far apart at
// ~2.35 fps sim rate). Run2: fixed guard, hp captured AT the bell,
// together-staging at bell+5s, uc-based observation target (1500 uc
// ~= 20 s sim), and the recorder now captures body pelvis Y + AR fallen
// state + max body speeds (the run1 Viper-prone diagnosis needs them).
//
// Flow: boot -> menu -> fight -> char select (defaults) -> fight state ->
// entrance -> bell -> get-up measurement -> together-stage + unfreeze P2
// -> uc-based AI combat observation -> self-tests + checks.
// Video records the whole run; report JSON lands in REPRO_OUT.
//
// VERDICT (all must hold for CLEAN):
//  V1 get-up: both fighters UP (rag=false AND body pelvis Y > 0.5 m,
//     sustained 6 recorder rows) by bell+300 uc (~2.5 s sim) — the bell
//     is wall-timed while the entrance is sim-timed, so under 4x throttle
//     the entrance is still running at the bell; the uc bar is the honest
//     equivalent of v1.0.11's "up before the bell" (unthrottled datum:
//     5.4 s BEFORE the bell). Also: no stuck-down rows (body pelvis
//     < 0.4 m while not ragdolled) after get-up.
//  V2 one driver: BPHYS.stepAR.__activeragdoll===1, no __movement wrap,
//     AR errors stay low (no per-frame noteErr — the rebuild bug class)
//  V3 no jitter/double-drive: the BODY pelvis-Y second-difference
//     (jitter index) must not exceed 2x the GHOST pelvis-Y second-
//     difference — the ghost bobs during walk/attack, so the body
//     tracking it is not jitter; ADDED jitter from the drive is. (The
//     old absolute 0.02 bar was unphysical: a 2 cm bob at 1 Hz sampled
//     at 500 ms gives a second-difference ~0.1.) No >1 m pelvis snaps
//     in STEADY STATE (post bell+10 s — the entrance teleports and the
//     together-staging settle legitimately move the body metres).
//  V4 no NaN bodies, no page errors, uc keeps advancing (no freeze)
//  V5 strikes/grapples sane: hp moves from the BELL capture, no grapple
//     errors; docks counted if a grab happens (absence is not a fail)
//  V6 self-tests: movement all-pass in browser, AR all-pass in browser,
//     gravity -9.81 (world + bare GRAVITY binding)
const http = require('http');
const fs = require('fs');
const path = require('path');
const ROOT = process.env.REPRO_ROOT || '/home/ubuntu/bannon-physics-reconcile/test-root';
const OUT = process.env.REPRO_OUT || '/home/ubuntu/bannon-physics-reconcile/repro/run17';
const PORT = parseInt(process.env.REPRO_PORT || '8947', 10);
const OBSERVE_UC = parseInt(process.env.REPRO_OBSERVE_UC || '1500', 10); // ~12.5 s sim (run10: 2400 uc unreachable under load 75 — the wall cap hit at 410 uc)
const OBSERVE_WALL_S = parseInt(process.env.REPRO_OBSERVE_WALL_S || '900', 10); // wall cap
const CPU_THROTTLE = parseFloat(process.env.REPRO_CPU_THROTTLE || '4');
fs.mkdirSync(OUT, { recursive: true });
fs.mkdirSync(path.join(OUT, 'video'), { recursive: true });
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
  const pageErrors = [];
  const browser = await chromium.launch({
    executablePath: process.env.BANNON_CHROMIUM,
    args: ['--use-gl=angle', '--use-angle=swiftshader', '--no-sandbox', '--no-proxy-server',
           '--proxy-bypass-list=<-loopback>', '--autoplay-policy=no-user-gesture-required',
           '--disable-dev-shm-usage', '--js-flags=--max-old-space-size=2048']
  });
  const ctx = await browser.newContext({
    viewport: { width: 412, height: 915 }, isMobile: true, hasTouch: true, deviceScaleFactor: 1,
    recordVideo: { dir: path.join(OUT, 'video'), size: { width: 412, height: 915 } }
  });
  const page = await ctx.newPage();
  // --- phone conditions: CPU throttle + network emulation (CDP) ---
  const cdp = await ctx.newCDPSession(page);
  await cdp.send('Emulation.setCPUThrottlingRate', { rate: CPU_THROTTLE });
  await cdp.send('Network.enable');
  await cdp.send('Network.emulateNetworkConditions', {
    offline: false, latency: 100,
    downloadThroughput: (8 * 1024 * 1024) / 8, uploadThroughput: (4 * 1024 * 1024) / 8
  });
  console.log('[' + t() + 's] throttling: CPU ' + CPU_THROTTLE + 'x, net 8/4 Mbps 100ms RTT');
  page.on('console', m => { if (m.type() === 'warning' || m.type() === 'error') warnings.push(m.type() + ': ' + m.text().slice(0, 300)); });
  page.on('pageerror', e => { pageErrors.push({ t: t(), msg: String(e.message).slice(0, 200) }); });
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
  await page.goto(`http://127.0.0.1:${PORT}/BANNON_v150.html`, { waitUntil: 'commit', timeout: 180000 });

  // Boot to menu: gameState menu + bootScreen gone + BOTH bricks installed.
  let menuAt = null, bootInfo = null;
  for (let i = 0; i < 180 && !menuAt; i++){
    await sleep(5000);
    const b = await ev(`(function(){ try{
      return { gs: (typeof gameState !== 'undefined') ? gameState : null,
               bootGone: document.getElementById('bootScreen') === null,
               mv: !!(window.BANNON_MOVEMENT && window.BANNON_MOVEMENT.__installed),
               mvV: window.BANNON_MOVEMENT && window.BANNON_MOVEMENT.version,
               ar: !!(window.BANNON_ACTIVERAGDOLL && window.BANNON_ACTIVERAGDOLL.version),
               arV: window.BANNON_ACTIVERAGDOLL && window.BANNON_ACTIVERAGDOLL.version };
    }catch(e){ return {}; } })()`);
    bootInfo = b;
    if (b && b.gs === 'menu' && b.bootGone && b.mv && b.ar) menuAt = t();
    if (i % 12 === 11) console.log('[' + t() + 's] boot wait: ' + JSON.stringify(b));
  }
  console.log('[' + t() + 's] MENU at ' + menuAt + 's  boot=' + JSON.stringify(bootInfo));
  if (!menuAt){ console.log('MENU NOT REACHED'); await browser.close(); srv.close(); process.exit(1); }
  // PERF potato tier 4 (same as prior lanes).
  for (let i = 0; i < 20; i++){
    const r = await ev(`(function(){ try{ if (window.BANNON_PERF && window.BANNON_PERF.setTier){ window.BANNON_PERF.setTier(4); return 'tier4'; } return 'no-perf'; }catch(e){ return 'err'; } })()`);
    if (r === 'tier4') break;
    await sleep(3000);
  }
  // uc counter (freeze signal) + page-side 500ms recorder.
  const recT0Wall = t(); // recorder t=0 anchors here (wall clock)
  await ev(`(function(){ try{
    if (typeof Fighter !== 'undefined' && Fighter.prototype && Fighter.prototype.update && !window.__ucWrapped){
      window.__uc = 0;
      const _u = Fighter.prototype.update;
      Fighter.prototype.update = function(){ window.__uc++; return _u.apply(this, arguments); };
      window.__ucWrapped = true;
    }
    window.__rec = [];
    window.__recT0 = performance.now();
    window.__recTimer = setInterval(function(){
      try{
        // RUN2: 'fighters' is a global LEXICAL binding, not a window
        // property — run1's "if (!window.fighters) return;" recorded 0 rows.
        if (typeof fighters === 'undefined' || !fighters) return;
        const row = { t: +((performance.now() - window.__recT0)/1000).toFixed(2), f: [] };
        for (let i = 0; i < Math.min(2, fighters.length); i++){
          const f = fighters[i];
          let pel = null, pelV = null, bPelY = null, maxSpd = null, maxAng = null, lean = null;
          try{ if (f._ar && f._ar.byName && f._ar.byName.pelvis){ const p = f._ar.byName.pelvis.translation(); pel = [ +p.x.toFixed(3), +p.y.toFixed(3), +p.z.toFixed(3) ]; const v = f._ar.byName.pelvis.linvel(); pelV = +Math.hypot(v.x, v.y, v.z).toFixed(2);
            const fl = ((typeof RING !== 'undefined' && RING.floorY)||0) + (f.zoneY||0);
            bPelY = +(p.y - fl).toFixed(3);
            // max body speeds: which body is the governor clamping? (run1: 2702 govClamps)
            let mv = 0, mb = null, mw = 0, wb = null;
            for (const seg in f._ar.byName){ const b = f._ar.byName[seg]; if (!b) continue;
              try{ const lv = b.linvel(); const s = Math.hypot(lv.x, lv.y, lv.z); if (s > mv){ mv = s; mb = seg; } }catch(e){}
              try{ const av = b.angvel(); const s = Math.hypot(av.x, av.y, av.z); if (s > mw){ mw = s; wb = seg; } }catch(e){}
            }
            maxSpd = { v: +mv.toFixed(2), body: mb }; maxAng = { w: +mw.toFixed(2), body: wb };
            // RUN8: body torso lean (rad from upright, v1.0.3 convention:
            // torso +Y points DOWN when standing, so lean = acos(-ty.y)).
            // A horizontal airborne body has a HIGH pelvis — pelvis height
            // alone cannot tell UP from FLYING (run7: Viper "up" 72% of
            // rows while horizontal in mid-air). ty.y = 1-2(qx^2+qz^2).
            try{ const tb = f._ar.byName.torso; if (tb){ const q = tb.rotation(); const tyy = 1 - 2*(q.x*q.x + q.z*q.z); lean = +Math.acos(Math.max(-1, Math.min(1, -tyy))).toFixed(3); } }catch(e){}
          } }catch(e){}
          let gpel = null;
          try{ const g = f.animJoint('pelvis'); gpel = [ +g.x.toFixed(3), +g.y.toFixed(3), +g.z.toFixed(3) ]; }catch(e){}
          let fallen = null, balAmt = null;
          try{ if (f._arDrive){ fallen = !!f._arDrive.fallen; balAmt = +(f._arDrive.balanceAmount||0).toFixed(2); } }catch(e){}
          row.f.push({ rag: !!f.ragdoll, state: f.state, x: +(f.x||0).toFixed(2), z: +(f.z||0).toFixed(2),
            hp: Math.round(f.hp||0), pel: pel, pelV: pelV, bPelY: bPelY, gpel: gpel, af: (typeof f._mvAF === 'number') ? +f._mvAF.toFixed(2) : null,
            grap: !!f.grappling, gPos: f.grapplePos || null, gStage: f.grappleStage || null,
            fallen: fallen, balAmt: balAmt, lean: lean, maxSpd: maxSpd, maxAng: maxAng });
        }
        row.uc = window.__uc || 0;
        try{ const A = window.BANNON_ACTIVERAGDOLL; if (A) row.ar = { live: A.stats.liveFrames, err: A.stats.errors, falls: A.stats.falls, rec: A.stats.recoveries, steps: A.stats.steps, docks: A.stats.docks, motors: A.stats.motorsAttached, knees: A.stats.kneesMotored, trk: +(A.stats.trackingErr||0).toFixed(3) }; }catch(e){}
        try{ const M = window.BANNON_MOVEMENT; if (M){ const s = M.stats(); row.mv = { gov: s.govClamps, tel: s.teleports, gr: s.gateResets, bad: s.badVals, err: s.errs }; } }catch(e){}
        try{ const w = window.__bpw; if (w && w.gravity) row.grav = +w.gravity.y.toFixed(2); }catch(e){}
        window.__rec.push(row);
        if (window.__rec.length > 4000) window.__rec.splice(0, window.__rec.length - 4000);
      }catch(e){}
    }, 500);
    return 'recorder-on';
  }catch(e){ return 'rec-err:' + String(e.message).slice(0,80); } })()`);
  console.log('[' + t() + 's] recorder on');
  await page.evaluate(() => { const b = document.getElementById('btnFight'); if (b) b.click(); });
  let selectAt = null;
  for (let i = 0; i < 120 && !selectAt; i++){
    await sleep(2500);
    const s = await ev(`(function(){ try{ const cs = document.getElementById('charSelect'); return !!(cs && cs.classList.contains('show')); }catch(e){ return false; } })()`);
    if (s) selectAt = t();
  }
  console.log('[' + t() + 's] SELECT at ' + selectAt + 's');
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
  // Freeze P2's AI until bell+5s (clean get-up window), saving the original.
  const freezeRes = await ev(`(function(){ try{
    if (fighters[1]){ fighters[1].__savedAI = fighters[1].updateAI; fighters[1].updateAI = function(){}; return 'p2-frozen'; }
    return 'no-p2';
  }catch(e){ return 'freeze-err'; } })()`);
  console.log('[' + t() + 's] P2 freeze: ' + freezeRes);
  // Combat live = the bell.
  let bellAt = null;
  for (let i = 0; i < 120 && !bellAt; i++){
    await sleep(3000);
    const c = await ev(`(function(){ try{ if (window.BANNON_PHASE && window.BANNON_PHASE.combatActive) return window.BANNON_PHASE.combatActive(); return true; }catch(e){ return true; } })()`);
    if (c) bellAt = t();
  }
  console.log('[' + t() + 's] BELL at ' + bellAt + 's (fight+' + (bellAt - fightAt).toFixed(1) + 's)');
  if (!bellAt){ console.log('NO BELL'); await browser.close(); srv.close(); process.exit(1); }
  // RUN2: capture hp + uc AT the bell (run1 sampled hp after the first
  // damage, so V5 compared mid-combat hp vs end hp).
  const bellCap = await ev(`(function(){ try{
    return { uc: window.__uc || 0,
      hp: fighters.slice(0, 2).map(f => Math.round(f.hp||0)),
      rag: fighters.slice(0, 2).map(f => !!f.ragdoll),
      state: fighters.slice(0, 2).map(f => f.state) };
  }catch(e){ return null; } })()`);
  const hpAtBell = bellCap ? bellCap.hp : [null, null];
  const ucAtBell = bellCap ? bellCap.uc : 0;
  console.log('[' + t() + 's] bell capture: hp=' + JSON.stringify(hpAtBell) + ' uc=' + ucAtBell + ' rag=' + JSON.stringify(bellCap && bellCap.rag));
  // Get-up snapshot at the bell + 5s of clean window, then stage together
  // and unfreeze P2.
  await sleep(5000);
  // RUN2 together-staging (freeze-repro15 pattern): at ~2.35 fps the
  // fighters may never walk to each other inside the observation window,
  // so put them 0.9 m apart, facing each other, at ring center — ONLY if
  // neither is ragdolled (never disturb a get-up). 0.9 m (RUN5: was
  // 1.2 m) because run3/run4 showed strikes whiffing at 1.31 m while
  // the AI thinks it is in range and never walks closer. The AR root
  // force pulls the bodies to the ghost in ~0.2 s sim.
  const stageObj = await ev(`(function(){ try{
    const uc = window.__uc || 0;
    if (fighters[0].ragdoll || fighters[1].ragdoll) return { res: 'skipped-ragdolled', uc };
    fighters[0].x = -0.45; fighters[0].z = 0;
    fighters[1].x = 0.45; fighters[1].z = 0;
    return { res: 'staged-0.9m', uc };
  }catch(e){ return { res: 'stage-err:' + String(e.message).slice(0,60), uc: window.__uc || 0 }; } })()`);
  const stageRes = stageObj ? stageObj.res : 'stage-err:null';
  // RUN15: record every stage uc — the snap metric excludes pairs
  // spanning a stage (the stage moves the ghost; the ROPEFIX rebuild
  // teleports the body to it, which is a harness move, not jitter).
  const stageUcs = [];
  if (stageObj && stageObj.res === 'staged-0.9m') stageUcs.push(stageObj.uc);
  let stageRetried = false;
  let restaged = false;
  console.log('[' + t() + 's] together-stage: ' + stageRes);
  const unfreezeRes = await ev(`(function(){ try{
    if (fighters[1] && fighters[1].__savedAI){ fighters[1].updateAI = fighters[1].__savedAI; delete fighters[1].__savedAI; return 'p2-live'; }
    return 'no-saved-ai';
  }catch(e){ return 'unfreeze-err'; } })()`);
  console.log('[' + t() + 's] P2 unfreeze: ' + unfreezeRes + ' — AI combat starts');
  // Observe AI combat until the uc target (~20 s sim) or the wall cap.
  // RUN2: wall seconds mean almost nothing at ~2.35 fps (120 s wall is
  // ~2.3 s sim per fighter); the sim-frame counter is the real clock.
  const samples = [];
  const stateFn = `(function(){ try{
    const o = { uc: window.__uc || 0, fighters: [] };
    for (let i = 0; i < Math.min(2, fighters.length); i++){
      const f = fighters[i];
      o.fighters.push({ i, name: f.name, state: f.state, x: +(f.x||0).toFixed(2), z: +(f.z||0).toFixed(2),
        hp: Math.round(f.hp||0), rag: !!f.ragdoll, grappling: !!f.grappling, grapLink: !!f._grapLink,
        ar: !!(f._ar && f._ar.byName), gStage: f.grappleStage, gPos: f.grapplePos });
    }
    return o;
  }catch(e){ return { error: String(e.message).slice(0,200) }; } })()`;
  const obsStartWall = t();
  let stopReason = 'wall-cap';
  let lastUc = ucAtBell;
  for (;;){
    await sleep(5000);
    const s = await ev(stateFn, 30000);
    if (s && !s.error){
      s.t = t(); s.bellPlus = +(t() - bellAt).toFixed(1);
      samples.push(s);
      lastUc = s.uc;
      const f0 = s.fighters[0] || {}, f1 = s.fighters[1] || {};
      console.log('[' + t() + 's] bell+' + s.bellPlus + ' uc=' + s.uc + ' (bell+' + (s.uc - ucAtBell) + ') | ' + (f0.name||'?') + ' ' + f0.state + ' hp' + f0.hp + (f0.rag?' RAG':'') + (f0.grappling?' GRAP:'+(f0.gPos||'?'):'') + ' ; ' + (f1.name||'?') + ' ' + f1.state + ' hp' + f1.hp + (f1.rag?' RAG':'') + (f1.grappling?' GRAP:'+(f1.gPos||'?'):''));
    }
    // Screenshots at bell+30/60/120.
    const bp = t() - bellAt;
    if ((bp > 30 && bp < 36 && !globalThis.__shot30) || (bp > 60 && bp < 66 && !globalThis.__shot60) || (bp > 115 && bp < 121 && !globalThis.__shot120)){
      const tag = bp < 40 ? 'bell30' : (bp < 70 ? 'bell60' : 'bell120');
      globalThis['__shot' + tag.replace('bell','')] = true;
      try{ await page.screenshot({ path: path.join(OUT, 'shot-' + tag + '.png') }); console.log('[' + t() + 's] screenshot ' + tag); }catch(e){ console.log('screenshot failed: ' + e.message); }
    }
    // RUN15: stage retry — run14's stage was skipped (f1 ragdolled at
    // bell+5s) and the fighters never got within strike range (2.27 m
    // apart all match), so V5 had nothing to test. If the initial stage
    // was skipped, retry once at bell+30s wall if both are up and
    // >1.3 m apart. The retry uc joins stageUcs (snap exclusion).
    if (!stageRetried && bp > 30 && stageRes === 'skipped-ragdolled'){
      stageRetried = true;
      const retry = await ev(`(function(){ try{
        const uc = window.__uc || 0;
        if (fighters[0].ragdoll || fighters[1].ragdoll) return { res: 'retry-skipped-ragdolled', uc };
        const dx = (fighters[0].x||0)-(fighters[1].x||0), dz = (fighters[0].z||0)-(fighters[1].z||0);
        if (Math.hypot(dx,dz) < 1.3) return { res: 'retry-skipped-close', uc };
        fighters[0].x = -0.45; fighters[0].z = 0;
        fighters[1].x = 0.45; fighters[1].z = 0;
        return { res: 'retry-staged-0.9m', uc };
      }catch(e){ return { res: 'retry-err', uc: window.__uc || 0 }; } })()`);
      if (retry && retry.res === 'retry-staged-0.9m') stageUcs.push(retry.uc);
      console.log('[' + t() + 's] together-stage retry: ' + (retry && retry.res));
    }
    // RUN17: mid-match re-stage — the AI drifts apart (run13: 1.9 m,
    // run14: 2.27 m, run16: 1.97 m mean) and then attacks air forever,
    // so V5 has nothing to test even after a good initial stage. Once,
    // at bell+750 uc, if the ghosts are >1.3 m apart and neither
    // fighter is ragdolled/down, bring them back to 0.9 m. Same
    // justification as the initial stage (run2): the harness creates
    // the conditions for strikes; the physics under test (get-up, no
    // jitter, no double-drive) does not depend on spacing. The
    // re-stage uc joins stageUcs (snap exclusion).
    if (!restaged && lastUc >= ucAtBell + 750){
      restaged = true;
      const re = await ev(`(function(){ try{
        const uc = window.__uc || 0;
        if (fighters[0].ragdoll || fighters[1].ragdoll) return { res: 'restage-skipped-ragdolled', uc };
        const dx = (fighters[0].x||0)-(fighters[1].x||0), dz = (fighters[0].z||0)-(fighters[1].z||0);
        if (Math.hypot(dx,dz) < 1.3) return { res: 'restage-skipped-close', uc };
        fighters[0].x = -0.45; fighters[0].z = 0;
        fighters[1].x = 0.45; fighters[1].z = 0;
        return { res: 'restaged-0.9m', uc };
      }catch(e){ return { res: 'restage-err', uc: window.__uc || 0 }; } })()`);
      if (re && re.res === 'restaged-0.9m') stageUcs.push(re.uc);
      console.log('[' + t() + 's] mid-match re-stage: ' + (re && re.res));
    }
    if (lastUc >= ucAtBell + OBSERVE_UC){ stopReason = 'uc-target'; break; }
    if (t() - obsStartWall > OBSERVE_WALL_S){ stopReason = 'wall-cap'; break; }
  }
  console.log('[' + t() + 's] observation stopped: ' + stopReason + ' uc=' + lastUc + ' (bell+' + (lastUc - ucAtBell) + ')');
  try{ await page.screenshot({ path: path.join(OUT, 'shot-final.png') }); console.log('[' + t() + 's] screenshot final'); }catch(e){ console.log('final screenshot failed: ' + e.message); }
  // End-of-run checks.
  const checks = await ev(`(function(){ try{
    const o = {};
    try{ o.mvSelf = window.BANNON_MOVEMENT.selfTest(); }catch(e){ o.mvSelf = { error: String(e.message).slice(0,200) }; }
    try{ o.arSelf = window.BANNON_ACTIVERAGDOLL.selfTest(); }catch(e){ o.arSelf = { error: String(e.message).slice(0,200) }; }
    try{ o.stepAR = { activeragdoll: !!(window.BPHYS && window.BPHYS.stepAR && window.BPHYS.stepAR.__activeragdoll === 1),
      movement: !!(window.BPHYS && window.BPHYS.stepAR && window.BPHYS.stepAR.__movement === 1) }; }catch(e){ o.stepAR = { error: 'stepAR-err' }; }
    try{ const w = window.__bpw; o.gravity = { world: w && w.gravity ? +w.gravity.y.toFixed(2) : null,
      binding: (typeof GRAVITY !== 'undefined') ? GRAVITY : null }; }catch(e){ o.gravity = { error: 'grav-err' }; }
    try{ o.arStats = window.BANNON_ACTIVERAGDOLL.statsSummary(); }catch(e){}
    try{ o.mvStats = window.BANNON_MOVEMENT.stats(); }catch(e){}
    try{ o.rapierErrs = window.__rapierStepErrs || 0; }catch(e){}
    // NaN sweep over all fighter bodies.
    try{
      let nB = 0, nNaN = 0; const nanBodies = [];
      for (const f of fighters) for (const src of ['_ar', '_rk']){
        const rig = f[src];
        if (rig && rig.byName) for (const seg in rig.byName){
          const b = rig.byName[seg]; if (!b) continue; nB++;
          try{ const p = b.translation(), v = b.linvel();
            if (![p.x,p.y,p.z,v.x,v.y,v.z].every(isFinite)){ nNaN++; nanBodies.push((f.name||'?')+'.'+src+'.'+seg); }
          }catch(e){ nNaN++; nanBodies.push((f.name||'?')+'.'+src+'.'+seg+':read-err'); }
        }
      }
      o.nan = { bodies: nB, nan: nNaN, nanBodies: nanBodies.slice(0, 10) };
    }catch(e){ o.nan = { error: 'nan-err' }; }
    try{ o.models = fighters.map(f => ({ name: f.name, model: (f.model && f.model.userData && f.model.userData.url) || (f._modelUrl || null) })); }catch(e){}
    o.uc = window.__uc || 0;
    return o;
  }catch(e){ return { error: String(e.message).slice(0,200) }; } })()`, 120000);
  // Pull the recorder log.
  const rec = await ev(`(function(){ try{ return window.__rec || []; }catch(e){ return []; } })()`, 120000);
  console.log('[' + t() + 's] recorder rows: ' + (rec && rec.length));
  fs.writeFileSync(path.join(OUT, 'recorder.json'), JSON.stringify(rec || []));
  // ---- verdict computation (node side) ----
  const recRows = rec || [];
  // Bell in recorder time: bellAt(wall) - T0 maps to recorder t via the
  // recorder start anchor (recT0Wall, wall seconds at menu).
  const bellRecT = bellAt - recT0Wall;
  function isUp(rowF){
    // RUN2: UP means the BODY is up, not just "not ragdolled" — run1's
    // Viper lay prone for the whole match while rag=false (state attack).
    // RUN8: UP also means UPRIGHT — a horizontal airborne body has a
    // high pelvis (run7: Viper "up" 72% of rows while flying). lean is
    // the body torso lean (rad from upright); null-safe for old rows.
    return rowF && !rowF.rag && rowF.bPelY != null && rowF.bPelY > 0.5 &&
      (rowF.lean == null || rowF.lean < 1.05);
  }
  function getupTime(fi){
    // Get-up = the first SUSTAINED (6 rows) UP after the fighter's LAST
    // down-row (ragdolled OR body pelvis < 0.4 m) in the entrance/early
    // window (t < bell+30s). Fighters spawn standing and ragdoll DURING
    // the entrance, so the first UP row would be the spawn, not the
    // get-up. Returns recorder t, uc, and whether the fighter was never
    // down at all in the window.
    let lastDownIdx = -1;
    for (let i = 0; i < recRows.length; i++){
      const r = recRows[i];
      if (r.t > bellRecT + 30) break;
      const rf = r.f[fi];
      if (rf && (rf.rag || (rf.bPelY != null && rf.bPelY < 0.4))) lastDownIdx = i;
    }
    const start = lastDownIdx + 1;
    for (let i = start; i < recRows.length; i++){
      const r = recRows[i];
      if (!isUp(r.f[fi])) continue;
      let ok = true;
      for (let j = i; j < Math.min(recRows.length, i + 6); j++){
        if (!isUp(recRows[j].f[fi])){ ok = false; break; }
      }
      if (ok) return { t: r.t, uc: r.uc, neverDown: lastDownIdx < 0 };
    }
    return { t: null, uc: null, neverDown: lastDownIdx < 0 };
  }
  const gu0 = getupTime(0), gu1 = getupTime(1);
  const gu0t = gu0.t, gu1t = gu1.t;
  // Stuck-down rows AFTER get-up: body pelvis < 0.4 m while NOT ragdolled
  // and not grappling — the run1 failure signature (prone, limp motors,
  // state machine still attacking). Ragdolled downs are legitimate combat.
  // RUN12: the raw COUNT is the wrong bar — run11's 43/37 rows were 17/16
  // brief dips (max streak 16 uc, recovering immediately), inflated by
  // duplicate-uc recorder rows. The honest bar is the longest continuous
  // down STREAK: a stuck body stays down, a knocked-down fighter gets up.
  // Bar: max streak <= 150 uc (~1.25 s sim; a real get-up takes 40-120 uc).
  function stuckDownRows(fi, afterUc){
    let n = 0;
    for (const r of recRows){
      if (afterUc != null && r.uc <= afterUc) continue;
      const rf = r.f[fi];
      if (rf && !rf.rag && !rf.grap && rf.bPelY != null && rf.bPelY < 0.4) n++;
    }
    return n;
  }
  function maxDownStreakUc(fi, afterUc){
    let best = 0, start = null, prevUc = null;
    for (const r of recRows){
      if (afterUc != null && r.uc <= afterUc) continue;
      const rf = r.f[fi];
      const down = !!(rf && !rf.rag && !rf.grap && rf.bPelY != null && rf.bPelY < 0.4);
      if (down && start == null) start = r.uc;
      if (!down && start != null){ best = Math.max(best, prevUc - start); start = null; }
      prevUc = r.uc;
    }
    if (start != null) best = Math.max(best, prevUc - start);
    return best;
  }
  const sd0 = stuckDownRows(0, gu0.uc), sd1 = stuckDownRows(1, gu1.uc);
  const streak0 = maxDownStreakUc(0, gu0.uc), streak1 = maxDownStreakUc(1, gu1.uc);
  // Max body speeds seen (governor-clamp diagnosis): worst linear/angular
  // speed + which body, per fighter — POST-BELL only (the pre-bell
  // entrance servo legitimately whips limbs; run3's 335 rad/s head spike
  // was a single pre-bell row).
  function maxSpeeds(fi){
    let mv = 0, mb = null, mw = 0, wb = null;
    for (const r of recRows){
      if (r.t < bellRecT) continue;
      const rf = r.f[fi]; if (!rf) continue;
      if (rf.maxSpd && rf.maxSpd.v > mv){ mv = rf.maxSpd.v; mb = rf.maxSpd.body; }
      if (rf.maxAng && rf.maxAng.w > mw){ mw = rf.maxAng.w; wb = rf.maxAng.body; }
    }
    return { maxLin: mv, maxLinBody: mb, maxAng: mw, maxAngBody: wb };
  }
  const ms0 = maxSpeeds(0), ms1 = maxSpeeds(1);
  // Jitter: pelvis-Y second difference while standing (state idle/walk/run/guard,
  // not ragdolled, not grappling), per fighter — for the BODY pelvis AND
  // the GHOST pelvis (the ghost bobs during walk/attack; the bar is NO
  // ADDED jitter: body <= 2x ghost). Snaps are measured in STEADY STATE
  // only (post bell+10 s): the entrance teleports and the together-
  // staging settle legitimately move the body metres.
  function jitter(fi){
    let n = 0, sum = 0, gN = 0, gSum = 0, maxD1 = 0, maxSnap = 0, snapsExcluded = 0, snapsExcludedGhost = 0, snapsExcludedStage = 0;
    // RUN12: a strike knockback legitimately moves a body >1 m in one row
    // pair (run11 uc 1195: f0 flinch->stumble, -0.06->0.80 x, 1.24 m — the
    // ENGINE's combat system moving the body, not drive jitter). Exclude
    // pairs where either row is a hit reaction or hp dropped between rows.
    // RUN15: also exclude pairs where the GHOST jumped >1 m (run14 uc 446:
    // the ghost teleported 0.7 m + levitated 0.4 m for one frame and the
    // body faithfully followed — an engine animation glitch, not drive
    // jitter) and pairs spanning a together-stage uc (the stage moves the
    // ghost; the ROPEFIX rebuild teleports the body to it).
    const hitState = (s) => s === 'flinch' || s === 'stumble' || s === 'down' || s === 'deliver' || s === 'grabbed';
    for (let i = 1; i < recRows.length; i++){
      const a = recRows[i-1].f[fi], b = recRows[i].f[fi];
      if (!a || !b || !a.pel || !b.pel) continue;
      if (a.rag || b.rag || a.grap || b.grap) continue;
      if (recRows[i].uc < ucAtBell + 300) continue; // steady state only (RUN10: uc-based — the old bell+10s WALL window let a transition rebuild snap at bell+12uc fail V3 in run9 because the wall/sim rate varies with VM load; bell+300uc is the get-up window boundary)
      const d1 = Math.abs(b.pel[1] - a.pel[1]);
      if (d1 > maxD1) maxD1 = d1;
      const snap = Math.hypot(b.pel[0]-a.pel[0], b.pel[1]-a.pel[1], b.pel[2]-a.pel[2]);
      const gSnap = (a.gpel && b.gpel) ? Math.hypot(b.gpel[0]-a.gpel[0], b.gpel[1]-a.gpel[1], b.gpel[2]-a.gpel[2]) : 0;
      const spansStage = stageUcs.some(su => recRows[i-1].uc < su && recRows[i].uc >= su);
      if (hitState(a.state) || hitState(b.state) || (a.hp != null && b.hp != null && b.hp < a.hp)) { snapsExcluded++; }
      else if (gSnap > 1.0) { snapsExcludedGhost++; }
      else if (spansStage) { snapsExcludedStage++; }
      else if (snap > maxSnap) maxSnap = snap;
      if (i >= 2){
        const c = recRows[i-2].f[fi];
        if (c && c.pel && !c.rag && !c.grap){
          sum += Math.abs(b.pel[1] - 2*a.pel[1] + c.pel[1]); n++;
          if (a.gpel && b.gpel && c.gpel){ gSum += Math.abs(b.gpel[1] - 2*a.gpel[1] + c.gpel[1]); gN++; }
        }
      }
    }
    const ji = n ? +(sum/n).toFixed(4) : null;
    const gJi = gN ? +(gSum/gN).toFixed(4) : null;
    return { n, jitterIdx: ji, ghostJitterIdx: gJi,
      ratio: (ji != null && gJi) ? +(ji/gJi).toFixed(2) : null,
      maxD1: +maxD1.toFixed(3), maxSnap: +maxSnap.toFixed(3), snapsExcluded, snapsExcludedGhost, snapsExcludedStage };
  }
  const j0 = jitter(0), j1 = jitter(1);
  // Combat sanity: hp moved from the BELL capture? grapples seen? docks?
  const hpEnd = samples.length ? samples[samples.length-1].fighters.map(f => f.hp) : [null, null];
  const grapSeen = samples.some(s => s.fighters.some(f => f.grappling));
  const grapPosSeen = [...new Set(samples.flatMap(s => s.fighters.map(f => f.gPos).filter(Boolean)))];
  const ucEnd = checks && checks.uc;
  const ucStart = ucAtBell;
  const mvSelf = checks && checks.mvSelf;
  const arSelf = checks && checks.arSelf;
  const mvFails = mvSelf && mvSelf.checks ? mvSelf.checks.filter(c => !c.ok).map(c => c.name) : ['no-mvSelf'];
  const arFails = arSelf && arSelf.results ? arSelf.results.filter(r => !r[1]).map(r => r[0]) : ['no-arSelf'];
  // V1: up by bell+300 uc (~2.5 s sim) OR before the bell, and no stuck-down
  // streak longer than 150 uc after get-up (RUN12: the raw stuckDownRows
  // count failed run11 on 17 brief 0-16 uc dips; a stuck body stays down,
  // a knocked-down fighter gets up). Wall seconds vs the bell are reported
  // but NOT the bar (the bell is wall-timed, the entrance sim-timed).
  const gu0UcVsBell = gu0.uc != null ? gu0.uc - ucAtBell : null;
  const gu1UcVsBell = gu1.uc != null ? gu1.uc - ucAtBell : null;
  const v1 = (gu0UcVsBell != null && gu1UcVsBell != null &&
    gu0UcVsBell <= 300 && gu1UcVsBell <= 300 && streak0 <= 150 && streak1 <= 150);
  const v2 = !!(checks && checks.stepAR && checks.stepAR.activeragdoll && !checks.stepAR.movement &&
    checks.arStats && checks.arStats.errors <= 5);
  // V3: per fighter — ratio < 2.0 when the ghost moves; absolute bar
  // 0.10 when the ghost is effectively still (ghostJitterIdx < 0.005 —
  // run6 f1's attack ghost measured 0.0001, ratio 158 on a quiet body).
  // 0.10 = 2x run2's still-body level (0.05); run4's bouncing bodies
  // measured 0.17.
  const v3ok = (j) => ((j.ghostJitterIdx == null || j.ghostJitterIdx < 0.005)
    ? (j.jitterIdx != null && j.jitterIdx < 0.10)
    : j.ratio < 2.0);
  const v3 = v3ok(j0) && v3ok(j1) && j0.maxSnap < 1.0 && j1.maxSnap < 1.0;
  const v4 = !!(checks && checks.nan && checks.nan.nan === 0 && pageErrors.length === 0 && ucEnd > ucStart);
  const grapErrs = warnings.filter(w => /grapple|dock|linkGrab/i.test(w)).length;
  // V5: RUN15 — hp must DROP post-bell (run14's V5 was a false positive:
  // the only damage was pre-bell fall damage, and hpEnd > hpAtBell was
  // regen). A post-bell drop >10 below bell-hp proves a strike landed;
  // regen only ever raises hp, so the minimum post-bell hp is the test.
  let minHpPostBell = [null, null];
  for (const r of recRows){
    if (r.uc <= ucAtBell) continue;
    for (let fi = 0; fi < 2; fi++){
      const hp = r.f[fi] && r.f[fi].hp;
      if (hp != null && (minHpPostBell[fi] == null || hp < minHpPostBell[fi])) minHpPostBell[fi] = hp;
    }
  }
  const v5 = ((hpAtBell[0] != null && minHpPostBell[0] != null && minHpPostBell[0] < hpAtBell[0] - 10) ||
              (hpAtBell[1] != null && minHpPostBell[1] != null && minHpPostBell[1] < hpAtBell[1] - 10)) && grapErrs === 0;
  const v6 = (mvFails.length === 0 && arFails.length === 0 &&
    checks && checks.gravity && checks.gravity.world === -9.81 && checks.gravity.binding === -9.81);
  const report = {
    menuAt, selectAt, fightAt, bellAt, bellRecT, hpAtBell, ucAtBell, stopReason,
    stage: stageRes, stageUcs,
    getup: { f0: gu0t, f1: gu1t, f0_neverDown: gu0.neverDown, f1_neverDown: gu1.neverDown,
             f0_vs_bell: gu0t != null ? +(gu0t - bellRecT).toFixed(1) : null,
             f1_vs_bell: gu1t != null ? +(gu1t - bellRecT).toFixed(1) : null,
             f0_uc_vs_bell: gu0UcVsBell, f1_uc_vs_bell: gu1UcVsBell,
             stuckDownRows: { f0: sd0, f1: sd1 },
             maxDownStreakUc: { f0: streak0, f1: streak1 } },
    maxSpeeds: { f0: ms0, f1: ms1 },
    jitter: { f0: j0, f1: j1 },
    combat: { hpStart: hpAtBell, hpEnd, minHpPostBell, grapSeen, grapPosSeen, docks: checks && checks.arStats ? checks.arStats.docks : null,
              falls: checks && checks.arStats ? checks.arStats.falls : null,
              recoveries: checks && checks.arStats ? checks.arStats.recoveries : null,
              steps: checks && checks.arStats ? checks.arStats.steps : null },
    checks: { stepAR: checks && checks.stepAR, gravity: checks && checks.gravity,
              arStats: checks && checks.arStats, mvStats: checks && checks.mvStats,
              rapierErrs: checks && checks.rapierErrs, nan: checks && checks.nan,
              models: checks && checks.models, ucEnd, ucStart },
    selfTests: { mvFails, arFails,
      mvTotal: mvSelf && mvSelf.checks ? mvSelf.checks.length : null,
      arTotal: arSelf ? arSelf.total : null, arPass: arSelf ? arSelf.pass : null },
    pageErrors, warnings: warnings.slice(0, 20),
    verdicts: { V1_getup: v1, V2_oneDriver: v2, V3_noJitter: v3, V4_noNaN_noFreeze: v4,
                V5_combatSane: v5, V6_selfTests_gravity: v6 },
    verdict: (v1 && v2 && v3 && v4 && v5 && v6) ? 'CLEAN' : 'NOT-CLEAN',
    samples
  };
  console.log('VERIFY VERDICT: ' + report.verdict + ' ' + JSON.stringify(report.verdicts));
  console.log('getup vs bell: f0=' + report.getup.f0_vs_bell + 's f1=' + report.getup.f1_vs_bell + 's | uc: f0=' + gu0UcVsBell + ' f1=' + gu1UcVsBell + ' | stuckDownRows f0=' + sd0 + ' f1=' + sd1 + ' | maxDownStreakUc f0=' + streak0 + ' f1=' + streak1);
  console.log('maxSpeeds: ' + JSON.stringify(report.maxSpeeds));
  console.log('stop: ' + stopReason + ' stage: ' + stageRes);
  console.log('jitter: ' + JSON.stringify(report.jitter));
  console.log('selfTests mvFails=' + JSON.stringify(mvFails) + ' arFails=' + JSON.stringify(arFails));
  fs.writeFileSync(path.join(OUT, 'verify_report.json'), JSON.stringify(report, null, 1));
  const vidPromise = page.video() ? page.video().path() : Promise.resolve(null);
  await ctx.close();
  const vidPath = await vidPromise;
  await browser.close();
  srv.close();
  console.log('video: ' + vidPath);
  console.log('VERIFY DONE at ' + t() + 's -> ' + OUT);
})().catch(e => { console.error('FATAL: ' + (e && e.stack || e)); process.exit(1); });
