// v3_verify.cjs — verify the merged web-upgrade branch on the v3 deploy.
// Adapted from the proven showcase capture harness (showcase_capture.cjs).
// Phone conditions: 412x915, isMobile, touch, Slow 4G, CPU 2x, SwiftShader.
// Records video + screenshots + a JSON report. Flushes the report after every
// phase, so a crash still leaves evidence.
// Run ON the VM:
//   NODE_PATH=/home/ubuntu/bannon-scale-probe/node_modules \
//   BANNON_CHROMIUM=$HOME/.cache/ms-playwright/chromium-1200/chrome-linux64/chrome \
//   node v3_verify.cjs
//
// Differences from the showcase harness:
// - NO Locomotive runtime scaffold (#269 merged, #302 superseded it).
//   Preflight must pass WITHOUT injection.
// - Roster spot-checks: CODY_RHODES, RHEA_RIPLEY, IRON_TUSK, JOHN_FORD —
//   model rows resolve AND their GLB files fetch from the deploy tree.
// - Presence checks: BANNON_CUSTOMIZE, weapons globals, ring globals,
//   movement v1.0.9 + activeragdoll globals, freeze-fix marker in the
//   served file.
// - Freeze verdict: Fighter.update calls must keep rising after the bell;
//   window.__rapierStepErrs (caught Rapier step throws) is sampled.
// - Two-physics-futures watch: fighter positions sampled per probe for
//   jitter/teleport evidence; screenshots are the main evidence.
const fs = require('fs');
const path = require('path');

const URL = process.env.BANNON_URL || 'http://127.0.0.1/bannon-v3/BANNON_v150.html';
const OUT = path.join(__dirname, 'evidence');
fs.mkdirSync(OUT, { recursive: true });
const sleep = ms => new Promise(r => setTimeout(r, ms));

function INSTRUMENT(){
  window.__RP = { frames: 0, t0: 0, last: 0, dts: [], stalls: [], errors: [], warns: [],
                  throws: [], updateCalls: 0, ctxLost: [], ctxRestored: [], hb: 0 };
  const S = window.__RP;
  (function tick(){
    const now = performance.now();
    if (S.last){
      const dt = now - S.last;
      S.dts.push(dt);
      if (dt > 250) S.stalls.push({ atSec: +((now - S.t0)/1000).toFixed(2), ms: Math.round(dt) });
    } else S.t0 = now;
    S.last = now; S.frames++; S.hb++;
    requestAnimationFrame(tick);
  })();
  const oe = console.error, ow = console.warn;
  console.error = function(){ try{ S.errors.push(String([].slice.call(arguments).join(' ')).slice(0,200)); }catch(e){} return oe.apply(console, arguments); };
  console.warn  = function(){ try{ S.warns.push(String([].slice.call(arguments).join(' ')).slice(0,200)); }catch(e){} return ow.apply(console, arguments); };
  addEventListener('error', e => { try{ S.throws.push({ where:'window.onerror', msg: String((e && e.message) || e).slice(0,200) }); }catch(_){} });
  addEventListener('unhandledrejection', e => { try{ S.throws.push({ where:'unhandledrejection', msg: String((e && e.reason) || e).slice(0,200) }); }catch(_){} });
  const attachCtx = () => {
    try{
      const cv = document.getElementById('gameCanvas');
      if (cv && !cv.__rpCtx){
        cv.__rpCtx = 1;
        cv.addEventListener('webglcontextlost', e => { try{ S.ctxLost.push({ t: +((performance.now()-S.t0)/1000).toFixed(2) }); }catch(_){} });
        cv.addEventListener('webglcontextrestored', () => { try{ S.ctxRestored.push({ t: +((performance.now()-S.t0)/1000).toFixed(2) }); }catch(_){} });
      }
    }catch(e){}
  };
  const iv = setInterval(attachCtx, 500); setTimeout(()=>clearInterval(iv), 90000);
  const arm = () => {
    try{
      const F = new Function('return typeof Fighter!=="undefined"?Fighter:null')();
      if (F && F.prototype && typeof F.prototype.update === 'function' && !F.prototype.update.__rp){
        const o = F.prototype.update;
        const w = function(){ S.updateCalls++; try{ return o.apply(this, arguments); }
          catch(e){ S.throws.push({ where:'Fighter.update', msg: String((e && e.message) || e).slice(0,200) }); throw e; } };
        w.__rp = 1; for (const k in o){ try{ w[k] = o[k]; }catch(_){} }
        F.prototype.update = w;
      }
    }catch(e){}
  };
  arm(); const iv2 = setInterval(arm, 500); setTimeout(()=>clearInterval(iv2), 90000);
}

// Probe: game state, fighters (GLB vs procedural visibility), renderer, showcase, paint.
function PROBE(){
  try{
    const out = { t: 0 };
    try{ out.t = +((performance.now() - window.__RP.t0)/1000).toFixed(1); }catch(e){}
    try{ out.gs = new Function('return gameState')(); }catch(e){ out.gs = null; }
    try{ out.bootGone = !document.getElementById('bootScreen'); }catch(e){ out.bootGone = null; }
    try{ out.bootPct = (window.BOOT && window.BOOT.pct != null) ? Math.round(window.BOOT.pct) : null; }catch(e){}
    try{
      const F = (typeof fighters !== 'undefined') ? fighters : [];
      out.fighters = F.slice(0, 2).map(f => {
        try{
          const ud = (f.model && f.model.userData) || {};
          let skinned = 0, visibleMeshes = 0, totalMeshes = 0;
          try{ if (f.model && f.model.traverse) f.model.traverse(x => { if (x.isSkinnedMesh) skinned++; if (x.isMesh){ totalMeshes++; if (x.visible) visibleMeshes++; } }); }catch(e){}
          let segMeshes = 0, segVisible = 0;
          try{ if (f.seg && f.seg.traverse) f.seg.traverse(x => { if (x.isMesh){ segMeshes++; if (x.visible) segVisible++; } }); }catch(e){}
          return { name: (f.opts && f.opts.name) || '?', state: f.state,
                   x: +(f.x||0).toFixed(3), z: +(f.z||0).toFixed(3),
                   hp: (f.hp != null) ? +f.hp.toFixed(1) : null,
                   hasModel: !!f.model, mapped: Array.isArray(ud.mapped) ? ud.mapped.length : 0,
                   skinned, visibleMeshes, totalMeshes,
                   modelVisible: f.model ? !!f.model.visible : null,
                   url: (f.modelUrl || '').split('/').pop() || null,
                   forceProc: !!f._forceProc, requested: !!f._charModelRequested,
                   failed: !!f._modelFailed, stalled: !!f._modelStalled,
                   procSegVisible: (f.seg && f.seg.visible !== undefined) ? !!f.seg.visible : null,
                   procSegMeshes: segMeshes, procSegVisibleMeshes: segVisible,
                   clip: (f._clip && (f._clip.name || f._clip.id)) || (f.clip && (f.clip.name || f.clip.id)) || null,
                   moving: (f._moving != null) ? !!f._moving : null,
                   vx: (f.vx != null) ? +f.vx.toFixed(3) : null, vz: (f.vz != null) ? +f.vz.toFixed(3) : null };
        }catch(e){ return { name: '?', err: 1 }; }
      });
    }catch(e){ out.fighters = []; }
    try{
      const R = new Function('return (typeof renderer!=="undefined") ? renderer : null')();
      if (R){
        out.renderer = { calls: R.info.render.calls, tris: R.info.render.triangles,
                         geos: R.info.memory.geometries, texs: R.info.memory.textures };
      } else out.renderer = null;
    }catch(e){ out.renderer = 'err'; }
    try{
      const M = window.BANNON_SHOWCASE_MATCH;
      out.showcase = M ? { active: M.status().active, finished: M.status().finished,
        finish: M.status().finish, gameState: M.status().gameState,
        bellAt: M.status().bellAt, hooksInstalled: M.status().hooksInstalled } : null;
    }catch(e){ out.showcase = 'err'; }
    try{
      const F = (typeof fighters !== 'undefined') ? fighters : [];
      const FP = window.BANNON_FACEPAINT;
      out.paint = FP ? F.slice(0,2).map(f => { try{ return +FP.wearOf(f).toFixed(3); }catch(e){ return null; } }) : null;
    }catch(e){ out.paint = 'err'; }
    try{ out.hb = window.__RP.hb; out.frames = window.__RP.frames; out.updateCalls = window.__RP.updateCalls; }catch(e){}
    try{ out.rapierStepErrs = (typeof window.__rapierStepErrs !== 'undefined') ? window.__rapierStepErrs : null; }catch(e){ out.rapierStepErrs = null; }
    try{ out.recursiveErrs = window.__RP.errors.filter(m => /recursive use of an object/.test(m)).length; }catch(e){}
    return out;
  }catch(e){ return { probeError: String(e && e.message || e).slice(0,120) }; }
}

(async () => {
  const { chromium } = require('playwright-core');
  const T0 = Date.now();
  const t = () => +((Date.now() - T0)/1000).toFixed(1);
  const log = [];
  const say = (m) => { log.push({ t: t(), what: m }); console.log('[' + t() + 's] ' + m); };
  const probes = [], fpsSamples = [];
  const pageErrors = [], failedReqs = [];
  const results = { menuAt: null, fightAt: null, bellAt: null, brickCheck: null,
    preflightBefore: null, preflightAfter: null, playResult: null,
    paint: null, pinTest: null, subTest: null, run2: null };
  const flush = (phase) => {
    try{
      const report = { phase, results, log, probes, fpsSamples, pageErrors, failedReqs,
        shots: fs.readdirSync(OUT).filter(f => f.endsWith('.png')),
        videos: fs.readdirSync(OUT).filter(f => f.endsWith('.webm')) };
      fs.writeFileSync(path.join(OUT, 'v3_verify_report.json'), JSON.stringify(report, null, 1));
      say('report flushed (' + phase + ', ' + probes.length + ' probes)');
    }catch(e){ say('FLUSH FAILED: ' + String(e.message).slice(0, 100)); }
  };

  const browser = await chromium.launch({
    executablePath: process.env.BANNON_CHROMIUM,
    args: ['--use-gl=angle', '--use-angle=swiftshader', '--no-sandbox',
           '--autoplay-policy=no-user-gesture-required',
           '--disable-dev-shm-usage', '--js-flags=--max-old-space-size=2048']
  });
  const ctx = await browser.newContext({
    viewport: { width: 412, height: 915 },
    isMobile: true, hasTouch: true, deviceScaleFactor: 1,
    recordVideo: { dir: OUT, size: { width: 412, height: 915 } }
  });
  const page = await ctx.newPage();
  const CDP = await page.context().newCDPSession(page);
  await CDP.send('Network.enable');
  await CDP.send('Network.emulateNetworkConditions', { offline: false, latency: 100,
    downloadThroughput: 375000, uploadThroughput: 125000 });
  await CDP.send('Emulation.setCPUThrottlingRate', { rate: 2 });

  page.on('pageerror', e => { pageErrors.push({ t: t(), msg: String(e.message || e).slice(0, 300) }); say('PAGEERROR: ' + String(e.message || e).slice(0, 200)); });
  page.on('requestfailed', r => { failedReqs.push({ t: t(), url: r.url().slice(-160), err: (r.failure() && r.failure().errorText) || '?' }); });
  page.on('response', r => { if (r.status() >= 400) failedReqs.push({ t: t(), url: r.url().slice(-160), status: r.status() }); });

  await page.addInitScript(INSTRUMENT);
  say('goto ' + URL);
  await page.goto(URL, { waitUntil: 'commit', timeout: 120000 });

  // ---- 0. BOOT ---------------------------------------------------------
  // The page streams in under slow 4G: #bootScreen does not exist until
  // the parser reaches it (~line 2379, after the blocking vendor scripts).
  // Checking only "gone" false-passes on a half-parsed page (run 1 died
  // exactly this way — MENU at 0.6s, bricks not yet parsed). So: wait for
  // the boot div to ENTER the DOM first, then for it to LEAVE it, then
  // require the engine + showcase brick to be defined before proceeding.
  let seenBoot = false;
  for (let i = 0; i < 60; i++){ // up to 120 s for the boot div to parse
    const exists = await page.evaluate(() => !!document.getElementById('bootScreen')).catch(() => false);
    if (exists){ seenBoot = true; say('boot screen in DOM at ' + t() + 's'); break; }
    await sleep(2000);
  }
  if (!seenBoot) say('WARNING: boot screen never seen in DOM (120s) — continuing anyway');
  let menuAt = null;
  for (let i = 0; i < 210; i++){ // up to 420 s
    const gone = await page.evaluate(() => !document.getElementById('bootScreen')).catch(() => false);
    if (gone){ menuAt = t(); break; }
    if (i % 15 === 0){
      const pct = await page.evaluate(() => { try{ return (window.BOOT && window.BOOT.pct != null) ? Math.round(window.BOOT.pct) : null; }catch(e){ return null; } }).catch(() => null);
      say('boot still loading at ' + t() + 's (pct=' + pct + ')');
    }
    await sleep(2000);
  }
  results.menuAt = menuAt;
  if (menuAt == null){ say('BOOT TIMEOUT (420s) — aborting'); flush('boot-timeout'); await browser.close(); process.exit(2); }
  say('MENU at ' + menuAt + 's');
  // Engine-ready gate: the boot screen leaving does not by itself prove
  // the (mid-file) modules executed. Require startFight + the brick.
  let engineReady = false;
  for (let i = 0; i < 60; i++){ // up to 120 s
    engineReady = await page.evaluate(() => {
      try{ return typeof window.startFight === 'function' &&
        typeof window.BANNON_SHOWCASE_MATCH !== 'undefined'; }catch(e){ return false; }
    }).catch(() => false);
    if (engineReady){ say('engine ready at ' + t() + 's'); break; }
    await sleep(2000);
  }
  if (!engineReady){ say('ENGINE NEVER READY (120s after menu) — aborting'); flush('engine-not-ready'); await browser.close(); process.exit(2); }
  await sleep(3000); // menu button retry (3s) + settle
  await page.screenshot({ path: path.join(OUT, '01_menu.png') });
  const menuBtn = await page.evaluate(() => {
    const b = document.getElementById('showcaseMatchBtn');
    if (!b) return null;
    const r = b.getBoundingClientRect();
    return { text: b.textContent, x: Math.round(r.x), y: Math.round(r.y), w: Math.round(r.width), h: Math.round(r.height) };
  }).catch(() => null);
  say('menu button: ' + JSON.stringify(menuBtn));

  // ---- 1. BRICK CHECK --------------------------------------------------
  const brickCheck = await page.evaluate(() => {
    const out = {};
    const dump = (name) => {
      try{
        const o = window[name];
        if (!o) return null;
        const keys = Object.keys(o).slice(0, 20);
        return { present: true, version: o.version || o.VERSION || null, keys };
      }catch(e){ return { present: 'err', msg: String(e.message).slice(0, 80) }; }
    };
    out.PERF_BOOT = dump('BANNON_PERF_BOOT');
    out.PERF_MATCH = dump('BANNON_PERF_MATCH');
    out.PERF_FRAME = dump('BANNON_PERF_FRAME');
    out.MATCH_TIER = dump('BANNON_MATCH_TIER');
    out.FACEPAINT = dump('BANNON_FACEPAINT');
    out.SHOWCASE = dump('BANNON_SHOWCASE_MATCH');
    try{ out.showcaseStatus = window.BANNON_SHOWCASE_MATCH.status(); }catch(e){ out.showcaseStatus = 'err: ' + String(e.message).slice(0, 80); }
    try{ out.preflight = window.BANNON_SHOWCASE_MATCH.preflight(); }catch(e){ out.preflight = 'err'; }
    try{ out.toxinRow = window.charModelFor('TOXIN'); }catch(e){ out.toxinRow = 'err'; }
    try{ out.locoRow = window.charModelFor('LOCOMOTIVE'); }catch(e){ out.locoRow = 'err'; }
    try{
      const R = new Function('return (typeof ROSTER_ALL!=="undefined") ? ROSTER_ALL : null')();
      if (R){
        out.rosterAll = { type: Array.isArray(R) ? 'array' : typeof R,
          len: Array.isArray(R) ? R.length : Object.keys(R).length,
          hasToxin: Array.isArray(R) ? R.some(x => (x && (x.key === 'TOXIN' || x.name === 'TOXIN'))) : !!R.TOXIN,
          hasLoco: Array.isArray(R) ? R.some(x => (x && (x.key === 'LOCOMOTIVE' || x.name === 'LOCOMOTIVE'))) : !!R.LOCOMOTIVE };
      } else out.rosterAll = null;
    }catch(e){ out.rosterAll = 'err'; }
    return out;
  }).catch(e => ({ evalErr: String(e.message).slice(0, 200) }));
  results.brickCheck = brickCheck;
  results.preflightBefore = brickCheck && brickCheck.preflight;
  say('brick check: ' + JSON.stringify(brickCheck).slice(0, 1200));
  flush('brick-check');

  // ---- 2. PREFLIGHT (no injection — #269 merged, #302 superseded) -----
  // ---- + ROSTER SPOT-CHECKS + PRESENCE CHECKS ------------------------
  const preflight = await page.evaluate(() => {
    try{ return window.BANNON_SHOWCASE_MATCH.preflight(); }
    catch(e){ return { ok: false, err: String(e.message).slice(0, 200) }; }
  }).catch(e => ({ ok: false, err: String(e.message).slice(0, 200) }));
  results.preflightAfter = preflight;
  say('preflight (no injection): ' + JSON.stringify(preflight).slice(0, 600));
  if (!preflight || !preflight.ok){
    say('PREFLIGHT FAILING WITHOUT INJECTION — aborting');
    await page.screenshot({ path: path.join(OUT, '02_preflight_fail.png') });
    flush('preflight-fail'); await browser.close(); process.exit(2);
  }

  // Roster spot-checks: the model row must resolve AND the GLB must fetch
  // from the deploy tree (proves the file is actually deployed, not just
  // a row pointing at a 404).
  const rosterCheck = await page.evaluate(async () => {
    const keys = ['CODY_RHODES', 'RHEA_RIPLEY', 'IRON_TUSK', 'JOHN_FORD', 'TOXIN', 'LOCOMOTIVE'];
    const out = {};
    for (const k of keys){
      try{
        const row = window.charModelFor(k);
        if (!row || !row.url){ out[k] = { row: false }; continue; }
        let fetchOk = null, fetchStatus = null, fetchBytes = null;
        try{
          const r = await fetch(row.url, { method: 'GET', headers: { Range: 'bytes=0-1023' } });
          fetchStatus = r.status;
          const buf = await r.arrayBuffer();
          fetchBytes = buf.byteLength;
          fetchOk = r.ok && fetchBytes > 0;
        }catch(e){ fetchOk = false; fetchStatus = 'fetch-err: ' + String(e.message).slice(0, 60); }
        out[k] = { row: true, url: String(row.url).slice(-90), name: row.name || null,
                   fetchOk, fetchStatus, fetchBytes };
      }catch(e){ out[k] = { row: 'err', err: String(e.message).slice(0, 120) }; }
    }
    return out;
  }).catch(e => ({ evalErr: String(e.message).slice(0, 200) }));
  results.rosterCheck = rosterCheck;
  say('roster spot-checks: ' + JSON.stringify(rosterCheck).slice(0, 1500));
  const rosterFails = Object.entries(rosterCheck).filter(([k, v]) => !v || v.row !== true || v.fetchOk !== true).map(([k]) => k);
  if (rosterFails.length) say('ROSTER CHECK FAILURES: ' + rosterFails.join(', '));
  else say('roster spot-checks: ALL 6 PASS');

  // Presence checks: CUSTOMIZE engine, weapons, ring, movement/AR, freeze fix.
  const presence = await page.evaluate(async () => {
    const out = {};
    const dump = (name) => {
      try{
        const o = window[name];
        if (!o) return null;
        return { present: true, version: o.version || o.VERSION || null,
                 keys: Object.keys(o).slice(0, 12) };
      }catch(e){ return { present: 'err', msg: String(e.message).slice(0, 80) }; }
    };
    out.CUSTOMIZE = dump('BANNON_CUSTOMIZE');
    out.MOVEMENT = dump('BANNON_MOVEMENT');
    out.ACTIVERAGDOLL = dump('BANNON_ACTIVERAGDOLL');
    out.ARENA_SYSTEMS = dump('BANNON_ARENA_SYSTEMS');
    out.RING2K = dump('BANNON_RING_2K');
    out.RING_ASSEMBLY = dump('BANNON_RING_ASSEMBLY');
    out.RING = dump('BANNON_RING');
    out.WEAPONS = dump('BANNON_WEAPONS');
    // Freeze-fix marker in the served file itself (the try/catch counts
    // throws in window.__rapierStepErrs).
    try{
      const html = await (await fetch('BANNON_v150.html')).text();
      out.freezeFixMarker = html.indexOf('__rapierStepErrs') !== -1;
      out.servedBytes = html.length;
    }catch(e){ out.freezeFixMarker = 'fetch-err'; }
    // Weapons file check: the #273 manifest lists weapon GLBs — check the
    // propconfig + a couple of known weapon asset paths exist in the tree.
    try{
      const tries = ['assets/weapons/', 'assets/models/weapons/'];
      out.weaponDirs = {};
      for (const d of tries){
        try{ const r = await fetch(d); out.weaponDirs[d] = r.status; }catch(e){ out.weaponDirs[d] = 'err'; }
      }
    }catch(e){ out.weaponDirs = 'err'; }
    return out;
  }).catch(e => ({ evalErr: String(e.message).slice(0, 200) }));
  results.presence = presence;
  say('presence: ' + JSON.stringify(presence).slice(0, 1500));
  flush('preflight-roster-presence');

  // ---- 3. PLAY (AI vs AI) ----------------------------------------------
  const playResult = await page.evaluate(() => {
    try{ return window.BANNON_SHOWCASE_MATCH.play({ demo: true }); }
    catch(e){ return { ok: false, reason: 'eval-error', detail: String(e.message).slice(0, 200) }; }
  }).catch(e => ({ ok: false, reason: 'harness-error', detail: String(e.message).slice(0, 200) }));
  results.playResult = playResult;
  say('play(): ' + JSON.stringify(playResult).slice(0, 1000));
  if (!playResult || !playResult.ok){
    say('PLAY FAILED — aborting');
    await page.screenshot({ path: path.join(OUT, '03_play_fail.png') });
    flush('play-fail'); await browser.close(); process.exit(2);
  }
  flush('play-ok');

  // ---- 4. ENTRANCES -> BELL --------------------------------------------
  const playT = t();
  let bellAt = null, fightAt = null;
  for (let i = 0; i < 300; i++){ // up to 600 s
    const st = await page.evaluate(() => {
      try{
        const gs = new Function('return gameState')();
        const M = window.BANNON_SHOWCASE_MATCH.status();
        return { gs, bellAt: M.bellAt, active: M.active };
      }catch(e){ return { gs: 'err' }; }
    }).catch(() => ({ gs: 'eval-err' }));
    if (st.bellAt && fightAt == null){ fightAt = t(); bellAt = st.bellAt; say('BELL at ' + fightAt + 's (gs=' + st.gs + ')'); break; }
    if (i === 5) await page.screenshot({ path: path.join(OUT, '04_entrance_10s.png') }).catch(() => {});
    if (i === 15) await page.screenshot({ path: path.join(OUT, '05_entrance_30s.png') }).catch(() => {});
    if (i === 30) await page.screenshot({ path: path.join(OUT, '06_entrance_60s.png') }).catch(() => {});
    if (i % 30 === 0) say('waiting for bell at ' + t() + 's (gs=' + st.gs + ', play+' + (t() - playT).toFixed(0) + 's)');
    await sleep(2000);
  }
  results.fightAt = fightAt;
  results.bellAt = bellAt;
  if (fightAt == null){
    say('NO BELL within 600s — capturing state and continuing to probe anyway');
    await page.screenshot({ path: path.join(OUT, '07_no_bell.png') });
    probes.push(await page.evaluate(PROBE).catch(() => ({ err: 1 })));
    flush('no-bell');
  } else {
    await page.screenshot({ path: path.join(OUT, '07_bell.png') });
    flush('bell');
  }

  // ---- 5. FIGHT SAMPLING (10 x 15 s) ------------------------------------
  // FREEZE VERDICT: Fighter.update calls must keep RISING after the bell.
  // A flat updateCalls across consecutive probes = the freeze (Fighter.update
  // stopped because an uncaught Rapier throw killed the game loop). The
  // freeze fix (try/catch around BPHYS.step) should keep it rising even if
  // Rapier throws — window.__rapierStepErrs counts the caught throws.
  let prevFrames = null, prevT = null, prevUC = null, prevPos = null;
  const ucDeltas = [], posJumps = [];
  for (let i = 0; i < 10; i++){
    await sleep(15000);
    const p = await page.evaluate(PROBE).catch(() => ({ probeError: 'eval-fail' }));
    p.phase = 'fight-' + i;
    probes.push(p);
    if (p.updateCalls != null && prevUC != null){
      const d = p.updateCalls - prevUC;
      ucDeltas.push(d);
      if (d === 0) say('FREEZE SIGNAL: updateCalls FLAT at probe ' + i + ' (uc=' + p.updateCalls + ')');
    }
    if (p.updateCalls != null) prevUC = p.updateCalls;
    // Two-physics-futures watch: flag fighter position teleports (>3 m in
    // 15 s is not normal ring movement) and NaN positions.
    try{
      const pos = (p.fighters || []).map(f => ({ x: f.x, z: f.z }));
      if (prevPos){
        pos.forEach((q, j) => {
          const o = prevPos[j];
          if (!o) return;
          if (q.x == null || q.z == null || isNaN(q.x) || isNaN(q.z)){ posJumps.push({ probe: i, fighter: j, nan: true }); say('PHYSICS WATCH: fighter ' + j + ' position NaN at probe ' + i); return; }
          const dist = Math.hypot(q.x - o.x, q.z - o.z);
          if (dist > 3) { posJumps.push({ probe: i, fighter: j, dist: +dist.toFixed(2) }); say('PHYSICS WATCH: fighter ' + j + ' jumped ' + dist.toFixed(2) + ' m between probes ' + (i - 1) + '-' + i); }
        });
      }
      prevPos = pos;
    }catch(e){}
    if (p.frames != null){
      const now = Date.now() / 1000;
      if (prevFrames != null && prevT != null){
        const fps = (p.frames - prevFrames) / (now - prevT);
        fpsSamples.push({ at: t(), fps: +fps.toFixed(2), frames: p.frames, updateCalls: p.updateCalls,
                          rapierStepErrs: p.rapierStepErrs, recursiveErrs: p.recursiveErrs });
        say('fight probe ' + i + ': fps=' + fps.toFixed(2) + ' gs=' + p.gs +
            ' uc=' + p.updateCalls + ' ucDelta=' + (ucDeltas.length ? ucDeltas[ucDeltas.length - 1] : '?') +
            ' rapierErrs=' + p.rapierStepErrs + ' recursiveErrs=' + p.recursiveErrs +
            ' hp=[' + (p.fighters || []).map(f => f.hp).join(',') + ']' +
            ' pos=[' + (p.fighters || []).map(f => f.x + ',' + f.z).join(' | ') + ']' +
            ' clips=[' + (p.fighters || []).map(f => f.clip).join(',') + ']' +
            ' paint=[' + (p.paint || []).join(',') + ']');
      }
      prevFrames = p.frames; prevT = now;
    } else {
      say('fight probe ' + i + ': no frames (probe=' + JSON.stringify(p).slice(0, 200) + ')');
    }
    if (i === 0) await page.screenshot({ path: path.join(OUT, '08_fight_early.png') }).catch(() => {});
    if (i === 5) await page.screenshot({ path: path.join(OUT, '09_fight_mid.png') }).catch(() => {});
    if (i === 9) await page.screenshot({ path: path.join(OUT, '10_fight_late.png') }).catch(() => {});
    flush('fight-' + i);
  }

  // ---- 6. PAINT TEST (contact-driven wear) ------------------------------
  const paint = await page.evaluate(() => {
    try{
      const F = new Function('return (typeof fighters!=="undefined") ? fighters : []')();
      const FP = window.BANNON_FACEPAINT;
      if (!F[0] || !FP) return { err: 'no fighter 0 or no FP' };
      const w0 = FP.wearOf(F[0]);
      const r = [];
      for (let i = 0; i < 10; i++) r.push(FP.simulateHit(F[0], 180, { power: 55, height: 'HIGH' }));
      const w10 = FP.wearOf(F[0]);
      return { fighter: (F[0].opts && F[0].opts.name) || '?', wearBefore: w0, wearAfter10: w10,
               lastHit: r[r.length - 1] };
    }catch(e){ return { err: String(e.message).slice(0, 200) }; }
  }).catch(e => ({ err: String(e.message).slice(0, 200) }));
  results.paint = paint;
  say('paint: ' + JSON.stringify(paint));
  await sleep(3000); // let the canvas composite update
  await page.screenshot({ path: path.join(OUT, '11_paint_contact10.png') });
  // Posed full-wear shot, then release the hold.
  const paintPosed = await page.evaluate(() => {
    try{
      const F = new Function('return (typeof fighters!=="undefined") ? fighters : []')();
      const FP = window.BANNON_FACEPAINT;
      if (!F[0] || !FP) return { err: 'no f0/FP' };
      FP.setWear(F[0], 1);
      const w = FP.wearOf(F[0]);
      return { wearHeld: w };
    }catch(e){ return { err: String(e.message).slice(0, 200) }; }
  }).catch(e => ({ err: String(e.message).slice(0, 200) }));
  say('paint posed: ' + JSON.stringify(paintPosed));
  await sleep(3000);
  await page.screenshot({ path: path.join(OUT, '12_paint_full.png') });
  await page.evaluate(() => {
    try{
      const F = new Function('return (typeof fighters!=="undefined") ? fighters : []')();
      const FP = window.BANNON_FACEPAINT;
      if (F[0] && FP) FP.setWear(F[0], null);
      return FP ? FP.wearOf(F[0]) : null;
    }catch(e){ return null; }
  }).catch(() => null);
  flush('paint');

  // ---- 7. PIN TEST (the pinfall-bug fix) --------------------------------
  const pinTest = { path: null, finished: false, method: null, winner: null };
  const pinSetup = await page.evaluate(() => {
    try{
      const F = new Function('return (typeof fighters!=="undefined") ? fighters : []')();
      if (!F[0] || !F[1]) return { err: 'fighters missing' };
      F[1].hp = 5;
      return { p1: (F[0].opts && F[0].opts.name) || '?', p2: (F[1].opts && F[1].opts.name) || '?',
               p2hp: F[1].hp, startPin: typeof startPin, pinsFall: !!(window.BANNON_PINS && window.BANNON_PINS._fall) };
    }catch(e){ return { err: String(e.message).slice(0, 200) }; }
  }).catch(e => ({ err: String(e.message).slice(0, 200) }));
  say('pin setup: ' + JSON.stringify(pinSetup));
  if (!pinSetup.err){
    const pinCall = await page.evaluate(() => {
      try{
        const F = new Function('return fighters')();
        startPin(F[0], F[1]);
        return { called: true };
      }catch(e){ return { called: false, err: String(e.message).slice(0, 200) }; }
    }).catch(e => ({ called: false, err: String(e.message).slice(0, 200) }));
    say('startPin: ' + JSON.stringify(pinCall));
    pinTest.path = 'startPin';
    for (let i = 0; i < 90; i++){ // up to 180 s for the count + declare
      const st = await page.evaluate(() => {
        try{ const M = window.BANNON_SHOWCASE_MATCH.status(); return { finished: M.finished, finish: M.finish, gs: M.gameState }; }
        catch(e){ return { finished: false, gs: 'err' }; }
      }).catch(() => ({ finished: false, gs: 'eval-err' }));
      if (st.finished || st.gs === 'winner' || st.gs === 'roundend'){
        pinTest.finished = true; pinTest.method = st.finish && st.finish.method;
        pinTest.winner = st.finish && st.finish.winner; pinTest.gs = st.gs;
        say('PIN DECLARED at ' + t() + 's: ' + JSON.stringify(st.finish) + ' gs=' + st.gs);
        break;
      }
      if (i % 15 === 0) say('pin wait ' + t() + 's (gs=' + st.gs + ')');
      await sleep(2000);
    }
    if (!pinTest.finished){
      say('startPin did NOT declare in 180s — falling back to direct _fall');
      const fallCall = await page.evaluate(() => {
        try{
          const F = new Function('return fighters')();
          window.BANNON_PINS._fall(F[0], F[1]);
          return { called: true };
        }catch(e){ return { called: false, err: String(e.message).slice(0, 200) }; }
      }).catch(e => ({ called: false, err: String(e.message).slice(0, 200) }));
      say('_fall direct: ' + JSON.stringify(fallCall));
      pinTest.path = 'startPin-timeout+_fall-direct';
      for (let i = 0; i < 30; i++){
        const st = await page.evaluate(() => {
          try{ const M = window.BANNON_SHOWCASE_MATCH.status(); return { finished: M.finished, finish: M.finish, gs: M.gameState }; }
          catch(e){ return { finished: false, gs: 'err' }; }
        }).catch(() => ({ finished: false, gs: 'eval-err' }));
        if (st.finished || st.gs === 'winner' || st.gs === 'roundend'){
          pinTest.finished = true; pinTest.method = st.finish && st.finish.method;
          pinTest.winner = st.finish && st.finish.winner; pinTest.gs = st.gs;
          say('PIN DECLARED via _fall at ' + t() + 's: ' + JSON.stringify(st.finish));
          break;
        }
        await sleep(2000);
      }
    }
  } else {
    pinTest.path = 'setup-failed';
    pinTest.setupErr = pinSetup.err;
  }
  results.pinTest = pinTest;
  await page.screenshot({ path: path.join(OUT, '13_pin_result.png') });
  probes.push(await page.evaluate(PROBE).catch(() => ({ err: 1 })));
  flush('pin');

  // ---- 8. SUB TEST (second match, also tests the P2 entrance) -----------
  // Only if the first match ended (brick tore down) and we're under ~25 min.
  const subTest = { attempted: false };
  const gsNow = await page.evaluate(() => {
    try{ return new Function('return gameState')(); }catch(e){ return 'err'; }
  }).catch(() => 'eval-err');
  say('gs after pin test: ' + gsNow + ' (elapsed ' + t() + 's)');
  if ((gsNow === 'winner' || gsNow === 'roundend' || gsNow === 'menu' || gsNow === 'select') && t() < 1500){
    subTest.attempted = true;
    const play2 = await page.evaluate(() => {
      try{ return window.BANNON_SHOWCASE_MATCH.play({ demo: true, playP2Entrance: true }); }
      catch(e){ return { ok: false, reason: 'eval-error', detail: String(e.message).slice(0, 200) }; }
    }).catch(e => ({ ok: false, reason: 'harness-error', detail: String(e.message).slice(0, 200) }));
    subTest.play2 = play2;
    say('play2 (P2 entrance): ' + JSON.stringify(play2).slice(0, 600));
    if (play2 && play2.ok){
      let bell2 = null;
      for (let i = 0; i < 150; i++){ // up to 300 s
        const st = await page.evaluate(() => {
          try{ const M = window.BANNON_SHOWCASE_MATCH.status(); return { gs: M.gameState, bellAt: M.bellAt }; }
          catch(e){ return { gs: 'err' }; }
        }).catch(() => ({ gs: 'eval-err' }));
        if (st.bellAt){ bell2 = t(); say('BELL 2 at ' + bell2 + 's'); break; }
        if (i === 10) await page.screenshot({ path: path.join(OUT, '14_run2_entrance.png') }).catch(() => {});
        await sleep(2000);
      }
      subTest.bell2At = bell2;
      if (bell2){
        await sleep(10000);
        const subCall = await page.evaluate(() => {
          try{
            const F = new Function('return fighters')();
            if (!F[0] || !F[1]) return { called: false, err: 'fighters missing' };
            F[1].hp = 80;
            window._v77StartSubmission(F[0], F[1], 'SUBMISSION');
            return { called: true, hp0: 80 };
          }catch(e){ return { called: false, err: String(e.message).slice(0, 200) }; }
        }).catch(e => ({ called: false, err: String(e.message).slice(0, 200) }));
        subTest.subCall = subCall;
        say('submission: ' + JSON.stringify(subCall));
        for (let i = 0; i < 120; i++){ // up to 240 s
          const st = await page.evaluate(() => {
            try{ const M = window.BANNON_SHOWCASE_MATCH.status(); return { finished: M.finished, finish: M.finish, gs: M.gameState }; }
            catch(e){ return { finished: false, gs: 'err' }; }
          }).catch(() => ({ finished: false, gs: 'eval-err' }));
          if (st.finished || st.gs === 'winner' || st.gs === 'roundend'){
            subTest.finished = true; subTest.method = st.finish && st.finish.method;
            subTest.winner = st.finish && st.finish.winner; subTest.gs = st.gs;
            say('SUB DECLARED at ' + t() + 's: ' + JSON.stringify(st.finish));
            break;
          }
          if (i % 30 === 0) say('sub wait ' + t() + 's (gs=' + st.gs + ')');
          await sleep(2000);
        }
        if (!subTest.finished) say('SUBMISSION did NOT declare in 240s (meter may still be live at rig fps)');
      } else {
        subTest.note = 'no bell 2 within 300s';
      }
    }
  } else {
    subTest.note = 'skipped: gs=' + gsNow + ' elapsed=' + t() + 's';
  }
  results.subTest = subTest;
  await page.screenshot({ path: path.join(OUT, '15_final.png') });
  probes.push(await page.evaluate(PROBE).catch(() => ({ err: 1 })));
  flush('done');

  // ---- TEARDOWN --------------------------------------------------------
  const rp = await page.evaluate(() => {
    try{
      const S = window.__RP;
      const dts = S.dts.slice();
      dts.sort((a, b) => a - b);
      return { frames: S.frames, updateCalls: S.updateCalls,
        errors: S.errors.slice(0, 20), warns: S.warns.slice(0, 10),
        throws: S.throws.slice(0, 20), stalls: S.stalls.slice(0, 20),
        ctxLost: S.ctxLost, ctxRestored: S.ctxRestored,
        dtMedian: dts.length ? +dts[Math.floor(dts.length / 2)].toFixed(1) : null,
        dtP95: dts.length ? +dts[Math.floor(dts.length * 0.95)].toFixed(1) : null };
    }catch(e){ return { err: String(e.message).slice(0, 120) }; }
  }).catch(() => ({ err: 'eval-fail' }));
  results.rpSummary = rp;
  say('RP summary: frames=' + rp.frames + ' updateCalls=' + rp.updateCalls +
      ' errors=' + (rp.errors || []).length + ' throws=' + (rp.throws || []).length +
      ' stalls=' + (rp.stalls || []).length + ' dtMedian=' + rp.dtMedian + 'ms dtP95=' + rp.dtP95 + 'ms');
  // FREEZE VERDICT: every sampled interval must show updateCalls rising.
  const flatIntervals = ucDeltas.filter(d => d === 0).length;
  const finalErrs = probes.length ? probes[probes.length - 1].rapierStepErrs : null;
  results.freezeVerdict = {
    intervals: ucDeltas.length, flatIntervals, ucDeltas,
    frozen: flatIntervals > 0,
    verdict: flatIntervals > 0
      ? 'FROZEN — Fighter.update stopped during the fight (' + flatIntervals + '/' + ucDeltas.length + ' flat intervals)'
      : 'NO FREEZE — Fighter.update kept rising through all ' + ucDeltas.length + ' sampled intervals',
    rapierStepErrsAtEnd: finalErrs,
    posJumps
  };
  say('FREEZE VERDICT: ' + results.freezeVerdict.verdict + ' (rapierStepErrs at end: ' + finalErrs + ', posJumps: ' + posJumps.length + ')');
  flush('done');
  await ctx.close();
  await browser.close();
  // Rename the recorded video to a stable name.
  try{
    const vids = fs.readdirSync(OUT).filter(f => f.endsWith('.webm'));
    for (const v of vids){
      const dst = path.join(OUT, 'v3_verify.webm');
      if (v !== 'v3_verify.webm') fs.renameSync(path.join(OUT, v), dst);
      say('video: ' + dst + ' (' + fs.statSync(dst).size + ' B)');
    }
  }catch(e){ say('video rename failed: ' + String(e.message).slice(0, 120)); }
  flush('closed');
  say('CAPTURE COMPLETE in ' + t() + 's');
  process.exit(0);
})().catch(e => {
  console.error('HARNESS FATAL: ' + (e && e.stack || e));
  try{
    fs.writeFileSync(path.join(OUT, 'harness_fatal.json'), JSON.stringify({ t: Date.now(), error: String(e && e.stack || e) }, null, 1));
  }catch(_){}
  process.exit(3);
});
