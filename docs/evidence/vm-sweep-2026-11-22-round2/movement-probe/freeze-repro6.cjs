// freeze-repro6.cjs — EXACT showcase-harness rerun to reproduce the Rapier
// freeze (run 2 of the showcase: Rapier "recursive use" 16,536x from
// bell+11.5s, Fighter.update frozen at 5,312 calls). Phases 0-5 are the
// showcase capture verbatim (Slow 4G + CPU 2x, video, INSTRUMENT, boot
// sequence, brick check, Locomotive scaffold, play({demo:true}), bell wait,
// 15s fight probes). Differences from the original (all harness-side, the
// page sees the same conditions): pageerror STACKS captured; freeze
// detection after every fight probe (Rapier error + updateCalls frozen);
// freeze-state dump + Rapier joint introspection on detection; paint/pin/
// sub phases SKIPPED (not needed for a repro verdict).
//   FORCE_CONTACT=1 — ALSO re-teleport the fighters to 0.3 m every 5 s
//   during the fight phase (the throttled+contact combination NO repro has
//   tested: #4 was throttled but no contact, #5 was contact but unthrottled
//   with real GLBs loaded; the showcase froze with procedural fighters).
// Run ON the VM:
//   NODE_PATH=/home/ubuntu/bannon-scale-probe/node_modules \
//   BANNON_CHROMIUM=$HOME/.cache/ms-playwright/chromium-1200/chrome-linux64/chrome \
//   REPRO_OUT=/home/ubuntu/bannon-movement-probe/repro/freeze-6a \
//   node freeze-repro6.cjs
const fs = require('fs');
const path = require('path');

const URL = process.env.BANNON_URL || 'http://127.0.0.1/bannon-v3/BANNON_v150.html';
const OUT = process.env.REPRO_OUT || '/home/ubuntu/bannon-movement-probe/repro/freeze-6';
const FORCE_CONTACT = process.env.FORCE_CONTACT === '1';
const OBSERVE_PROBES = parseInt(process.env.FREEZE_PROBES || '12', 10); // 12 x 15s = 180s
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
    return out;
  }catch(e){ return { probeError: String(e && e.message || e).slice(0,120) }; }
}

// Freeze-state dump: introspect the Rapier world AFTER a freeze is detected.
// Looks for the corrupt joint (self-joint: body1 === body2, or a joint whose
// body handle no longer resolves). All defensive — the world may be corrupt.
function FREEZE_DUMP(){
  const out = {};
  try{
    let w = null, wFrom = null;
    try{ w = new Function('return (typeof __bpw !== "undefined") ? __bpw : null')(); if (w) wFrom = '__bpw'; }catch(e){}
    if (!w){ try{ const B = window.BPHYS; w = (B && (B.world || B.w || B._world)) || null; if (w) wFrom = 'BPHYS'; }catch(e){} }
    out.worldFrom = wFrom;
    if (w){
      out.worldOk = true;
      try{ out.numBodies = (typeof w.numRigidBodies === 'function') ? w.numRigidBodies() : (w.bodies ? w.bodies.len() : null); }catch(e){ out.numBodies = 'err:' + String(e.message).slice(0,80); }
      try{ out.numJoints = (typeof w.numImpulseJoints === 'function') ? w.numImpulseJoints() : (w.impulseJoints ? w.impulseJoints.len() : null); }catch(e){ out.numJoints = 'err:' + String(e.message).slice(0,80); }
      const joints = [];
      try{
        if (typeof w.forEachImpulseJoint === 'function'){
          w.forEachImpulseJoint(j => {
            try{
              const b1 = j.body1(), b2 = j.body2();
              joints.push({ handle: j.handle,
                b1: b1 ? b1.handle : null, b2: b2 ? b2.handle : null,
                self: !!(b1 && b2 && b1.handle === b2.handle) });
            }catch(e){ joints.push({ handle: (j && j.handle), err: String(e.message).slice(0,80) }); }
          });
        } else { out.jointEnum = 'no forEachImpulseJoint'; }
      }catch(e){ out.jointEnumErr = String(e.message).slice(0,200); }
      out.joints = joints;
      out.selfJoints = joints.filter(j => j.self);
      const stale = [];
      for (const j of joints){
        if (j.err) continue;
        for (const h of [j.b1, j.b2]){
          if (h == null) continue;
          try{
            const b = (typeof w.getRigidBody === 'function') ? w.getRigidBody(h) : null;
            if (!b) stale.push({ joint: j.handle, handle: h });
          }catch(e){ stale.push({ joint: j.handle, handle: h, err: String(e.message).slice(0,60) }); }
        }
      }
      out.staleBodyHandles = stale;
    } else { out.worldOk = false; }
  }catch(e){ out.err = String(e.message).slice(0,200); }
  try{
    const B = window.BPHYS;
    if (B){
      out.bphysKeys = Object.keys(B).slice(0, 40);
      try{ out.links = B._links ? Object.keys(B._links).map(k => { const L = B._links[k]; return { k, joints: (L && L.joints) ? L.joints.length : null, hasJ: !!(L && L.j) }; }) : null; }catch(e){ out.links = 'err'; }
    }
  }catch(e){}
  try{
    const F = (typeof fighters !== 'undefined') ? fighters : [];
    out.fighters = F.slice(0,2).map(f => {
      try{
        return { name: (f.opts && f.opts.name) || '?', state: f.state,
          ragdoll: !!f.ragdoll, grappling: !!f.grappling, grapLink: !!f._grapLink,
          ar: !!(f._ar && f._ar.byName), kd: !!f._kd,
          arBodies: (f._ar && f._ar.byName) ? Object.keys(f._ar.byName).length : null,
          x: +(f.x||0).toFixed(3), z: +(f.z||0).toFixed(3), hp: f.hp };
      }catch(e){ return { err: 1 }; }
    });
  }catch(e){ out.fighters = 'err'; }
  try{ out.rapierVersion = (window.RAPIER && window.RAPIER.version) ? window.RAPIER.version() : null; }catch(e){}
  return out;
}

// Forced contact (FORCE_CONTACT=1): re-teleport to 0.3 m, AI stays live.
const TOGETHER_FN = `(function(){ try{
  const f0 = fighters[0], f1 = fighters[1];
  if (!f0.ragdoll){ f0.x = 0; f0.z = 0; f0.facing = Math.PI; }
  if (!f1.ragdoll){ f1.x = -0.3; f1.z = 0; f1.facing = 0; }
  return 'together';
}catch(e){ return 'stage-err:' + String(e.message).slice(0,80); } })()`;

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
      fs.writeFileSync(path.join(OUT, 'showcase_report.json'), JSON.stringify(report, null, 1));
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

  const rapierErrs = []; // {t, msg, stack} — first 8 Rapier errors WITH STACK
  page.on('pageerror', e => {
    const msg = String(e.message || e).slice(0, 300);
    pageErrors.push({ t: t(), msg });
    if (/recursive use|memory access out of bounds/i.test(msg) && rapierErrs.length < 8){
      rapierErrs.push({ t: t(), msg, stack: String(e.stack || '(no stack)').slice(0, 3000) });
      say('RAPIER PAGEERROR t=' + t() + 's: ' + msg.slice(0, 120));
    } else {
      say('PAGEERROR: ' + msg.slice(0, 200));
    }
  });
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

  // ---- 2. LOCOMOTIVE TEST SCAFFOLD ------------------------------------
  const inject = await page.evaluate(() => {
    try{
      const set = new Function(
        "CHAR_MODEL_DEFAULTS.LOCOMOTIVE = { url: 'assets/models/2k26/locomotive/locomotive_albert_1999.glb', name: 'LOCOMOTIVE · Albert 1999 (test scaffold — #269 branch)' }; return true;");
      const ok = set();
      let row = null;
      try{ row = window.charModelFor('LOCOMOTIVE'); }catch(e){}
      let pf = null;
      try{ pf = window.BANNON_SHOWCASE_MATCH.preflight(); }catch(e){}
      return { injected: ok, row: row ? { url: row.url, name: row.name } : null, preflight: pf };
    }catch(e){ return { injected: false, err: String(e.message).slice(0, 200) }; }
  }).catch(e => ({ injected: false, err: String(e.message).slice(0, 200) }));
  results.preflightAfter = inject && inject.preflight;
  say('locomotive scaffold: ' + JSON.stringify(inject).slice(0, 600));
  if (!inject || !inject.preflight || !inject.preflight.ok){
    say('PREFLIGHT STILL FAILING AFTER INJECTION — aborting');
    await page.screenshot({ path: path.join(OUT, '02_preflight_fail.png') });
    flush('preflight-fail'); await browser.close(); process.exit(2);
  }
  flush('scaffold-ok');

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

  // ---- 5. FIGHT SAMPLING (12 x 15 s = 180 s) + FREEZE DETECTION ----------
  // Baseline probe at the bell (uc baseline for freeze detection).
  const baseline = await page.evaluate(PROBE).catch(() => ({ probeError: 'eval-fail' }));
  baseline.phase = 'bell+0';
  probes.push(baseline);
  say('bell+0 probe: uc=' + baseline.updateCalls + ' frames=' + baseline.frames +
      ' f=' + JSON.stringify((baseline.fighters || []).map(f => f.state + '@' + f.x + ',' + f.z + ' hp' + f.hp + ' model=' + f.hasModel)));
  let prevFrames = baseline.frames, prevT = Date.now() / 1000, prevUc = baseline.updateCalls;
  let frozenAt = null, freezeDump = null;
  for (let i = 0; i < OBSERVE_PROBES; i++){
    if (FORCE_CONTACT){
      for (let k = 0; k < 3; k++){ await sleep(5000); await page.evaluate(TOGETHER_FN).catch(() => null); }
    } else {
      await sleep(15000);
    }
    const p = await page.evaluate(PROBE).catch(() => ({ probeError: 'eval-fail' }));
    p.phase = 'fight-' + i;
    p.rapierErrs = rapierErrs.length;
    probes.push(p);
    if (p.frames != null){
      const now = Date.now() / 1000;
      if (prevFrames != null && prevT != null){
        const fps = (p.frames - prevFrames) / (now - prevT);
        fpsSamples.push({ at: t(), fps: +fps.toFixed(2), frames: p.frames, updateCalls: p.updateCalls });
        say('fight probe ' + i + ': fps=' + fps.toFixed(2) + ' gs=' + p.gs + ' uc=' + p.updateCalls +
            ' hp=[' + (p.fighters || []).map(f => f.hp).join(',') + ']' +
            ' st=[' + (p.fighters || []).map(f => f.state).join(',') + ']' +
            ' clips=[' + (p.fighters || []).map(f => f.clip).join(',') + ']' +
            ' rapierErrs=' + rapierErrs.length);
      }
      prevFrames = p.frames; prevT = now;
    } else {
      say('fight probe ' + i + ': no frames (probe=' + JSON.stringify(p).slice(0, 200) + ')');
    }
    if (i === 0) await page.screenshot({ path: path.join(OUT, '08_fight_early.png') }).catch(() => {});
    if (i === 5) await page.screenshot({ path: path.join(OUT, '09_fight_mid.png') }).catch(() => {});
    if (i === OBSERVE_PROBES - 1) await page.screenshot({ path: path.join(OUT, '10_fight_late.png') }).catch(() => {});
    // FREEZE DETECTION: Rapier errors seen AND updateCalls frozen since last probe.
    if (rapierErrs.length > 0 && p.updateCalls != null && prevUc != null && p.updateCalls === prevUc){
      frozenAt = t();
      say('*** FREEZE DETECTED at ' + frozenAt + 's (bell+' + (frozenAt - fightAt).toFixed(1) + 's): ' +
          rapierErrs.length + ' Rapier errors, uc frozen at ' + p.updateCalls);
      await page.screenshot({ path: path.join(OUT, '11_frozen.png') }).catch(() => {});
      freezeDump = await page.evaluate(FREEZE_DUMP).catch(e => ({ dumpErr: String(e.message).slice(0, 200) }));
      say('freeze dump: ' + JSON.stringify(freezeDump).slice(0, 2000));
      flush('frozen');
      break;
    }
    if (p.updateCalls != null) prevUc = p.updateCalls;
    flush('fight-' + i);
  }

  // ---- 6. VERDICT (paint/pin/sub phases skipped — not needed for a repro)
  const totalRapierErrs = pageErrors.filter(e => /recursive use|memory access out of bounds/i.test(e.msg)).length;
  const lastUc = probes.length ? probes[probes.length - 1].updateCalls : null;
  const verdict = {
    forceContact: FORCE_CONTACT,
    frozen: frozenAt != null,
    frozenAt, bellPlus: frozenAt != null && fightAt != null ? +(frozenAt - fightAt).toFixed(1) : null,
    totalRapierErrs, rapierErrs,
    firstRapierErrT: rapierErrs.length ? rapierErrs[0].t : null,
    freezeDump,
    lastUc,
    verdict: frozenAt != null ? 'FROZEN-REPRODUCED' : (totalRapierErrs > 0 ? 'ERRORS-NO-FREEZE' : 'NO-REPRO')
  };
  results.verdict = verdict;
  say('FREEZE VERDICT: ' + JSON.stringify({ verdict: verdict.verdict, frozenAt, bellPlus: verdict.bellPlus, totalRapierErrs, firstRapierErrT: verdict.firstRapierErrT }));
  if (rapierErrs.length) say('FIRST RAPIER ERROR STACK:\n' + (rapierErrs[0].stack || '(no stack)'));
  flush('verdict');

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
  flush('done');
  await ctx.close();
  await browser.close();
  // Rename the recorded video to a stable name.
  try{
    const vids = fs.readdirSync(OUT).filter(f => f.endsWith('.webm'));
    for (const v of vids){
      const dst = path.join(OUT, 'showcase_toxin_locomotive.webm');
      if (v !== 'showcase_toxin_locomotive.webm') fs.renameSync(path.join(OUT, v), dst);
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
