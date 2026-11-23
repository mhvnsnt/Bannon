// capture-ar.cjs — PHYSICS REPLACEMENT after-capture (physics lane, 2026-11-21).
// Same harness/phases/moves as the movement-fix capture; overlay carries
// BANNON_MOVEMENT v1.0.9 + BANNON_ACTIVERAGDOLL v1.0.0. Port 8937.
// Same harness/phases/moves as the diagnosis capture, with fixes:
// (1) MV.gt double-count fixed (gt advances only in the outermost wrapper),
//     so MV.gt is now REAL game time — phase durations and tick intervals are
//     scaled by 1/6 to cover the same REAL game-seconds as the diagnosis run;
// (2) __PL_AIM bone regex is a substring match (handles the mixamorig: prefix);
// (3) a GORE phase (AKI_SPEAR_P1, fired twice) after the grapple phase;
// (4) menu detection requires the FIGHT button to be visible (the old
//     gameState+bootScreen check false-positived while clips still loaded).
// Serves the test overlay (playability-phone tree + BANNON_MOVEMENT brick).
// Adapted from the playability lane's verify_fixed.cjs (proven phone-viewport harness).
// Serves ~/workspace/bannon-upgrade READ-ONLY (muse/playability-phone branch — the current
// engine; stepAR is byte-identical to the muse/web-upgrade-physics-study branch).
// Phone viewport 412x915. NO network/CPU throttling (throughput; all measurements are in
// GAME time, accumulated from the sdt each Fighter.update receives, so wall-clock fps does
// not distort the lag numbers — the fps itself is recorded as a caveat).
// Crowd + arena-prop GLBs are route-aborted (fail-fast, KayKit has no retry loop) so their
// parses don't steal the thread from the fight. Ring + fighter GLBs load normally.
// P2's AI is frozen after the bell (instance override, harness-only) so P1's movement is
// measured under controlled conditions; P2 stays a live physics body and reacts to hits.
// Output: ~/workspace/bannon-movement/diagnosis/evidence/
const http = require('http');
const fs = require('fs');
const path = require('path');

const ROOT = '/home/hatch/workspace/bannon-weapons-physics/physics/test-root';
const OUT = '/home/hatch/workspace/bannon-weapons-physics/physics/evidence/after';
const PORT = 8937;
fs.mkdirSync(OUT, { recursive: true });
const TEL = path.join(OUT, 'telemetry.jsonl');
const AIM = path.join(OUT, 'aim.jsonl');
try { fs.unlinkSync(TEL); } catch (e) {}
try { fs.unlinkSync(AIM); } catch (e) {}

const MIME = { '.html':'text/html','.js':'text/javascript','.mjs':'text/javascript','.json':'application/json',
  '.glb':'model/gltf-binary','.gltf':'model/gltf+json','.fbx':'application/octet-stream','.bin':'application/octet-stream',
  '.png':'image/png','.jpg':'image/jpeg','.jpeg':'image/jpeg','.webp':'image/webp','.ktx2':'image/ktx2',
  '.mp3':'audio/mpeg','.wav':'audio/wav','.ogg':'audio/ogg','.css':'text/css','.svg':'image/svg+xml','.txt':'text/plain',
  '.jgz':'application/octet-stream','.wasm':'application/wasm' };
function serve(port){
  const srv = http.createServer((req, res) => {
    let p = decodeURIComponent(req.url.split('?')[0]);
    if (p === '/') p = '/BANNON_v150.html';
    const f = path.join(ROOT, p);
    if (!f.startsWith(ROOT) || !fs.existsSync(f) || fs.statSync(f).isDirectory()){ res.writeHead(404); return res.end('not found'); }
    res.writeHead(200, { 'Content-Type': MIME[path.extname(f).toLowerCase()] || 'application/octet-stream',
                         'Access-Control-Allow-Origin': '*', 'Cache-Control': 'no-cache' });
    fs.createReadStream(f).pipe(res);
  });
  return new Promise(r => srv.listen(port, () => r(srv)));
}
const sleep = ms => new Promise(r => setTimeout(r, ms));

// ---- in-page telemetry recorder (injected before page scripts) ----
function INSTRUMENT(){
  window.__MV = { recs: [], aim: [], frames: 0, gt: 0, t0: performance.now(),
                  phase: 'boot', updates: 0, rAF: 0, errors: [], throws: [] };
  const MV = window.__MV;
  (function tick(){ MV.rAF++; requestAnimationFrame(tick); })();
  addEventListener('error', e => { try{ MV.throws.push(String((e && e.message) || e).slice(0, 160)); }catch(_){} });
  addEventListener('unhandledrejection', e => { try{ MV.throws.push(String((e && e.reason) || e).slice(0, 160)); }catch(_){} });

  // Bone-aim lag hook: __PL_AIM fires inside updateFighterModel BEFORE the bone slerp,
  // so bone.quaternion is last frame's rendered value and _qw is this frame's aim target.
  // The angle between them IS the bone-stage lag error. Sampled for 8 limb bones/fighter.
  const AIM_BONES = /LeftArm|RightArm|LeftForeArm|RightForeArm|LeftUpLeg|RightUpLeg|LeftLeg|RightLeg/; // substring: bone names carry a mixamorig: prefix
  window.__PL_AIM = function(bone, qw, isLimb, f){
    try{
      if (!bone || !bone.name || !AIM_BONES.test(bone.name)) return;
      const q = bone.quaternion;
      const dot = Math.abs(q.x*qw.x + q.y*qw.y + q.z*qw.z + q.w*qw.w);
      const deg = 2 * Math.acos(Math.min(1, dot)) * 180 / Math.PI;
      const fi = (typeof fighters !== 'undefined' && fighters) ? fighters.indexOf(f) : -1;
      MV.aim.push([+MV.gt.toFixed(3), fi, bone.name, +deg.toFixed(2)]);
      if (MV.aim.length > 60000) MV.aim.splice(0, 20000);
    }catch(e){}
  };

  const JOINTS = ['pelvis','chest','head','haL','haR','ftL','ftR','knL','knR','elL','elR'];
  const r3 = v => (v == null || !isFinite(v)) ? null : +v.toFixed(3);
  const v3 = p => p ? [r3(p.x), r3(p.y), r3(p.z)] : null;

  function snapFighter(f, idx){
    const o = { i: idx, gt: +MV.gt.toFixed(3), ph: MV.phase,
      st: f.state, stT: r3(f.stateTime), x: r3(f.x), z: r3(f.z), fac: r3(f.facing),
      run: !!f.running, stam: r3(f.stamina), pb: r3(f._physBlend),
      ap: r3(f.attackPhase), am: (f.attackData && f.attackData.name) || null,
      clipAge: (f._clipDriveAt != null) ? Math.round(performance.now() - f._clipDriveAt) : null,
      stag: r3(f._staggerT), gh: r3(f._grabHang), rag: !!f.ragdoll, gu: f.getupStage,
      wp: r3(f.walkPhase), wm: r3(f.wantMove), wmag: r3(f.walkMag) };
    try{
      o.root = v3(f.root && f.root.position);
      // animated targets (world): what the servo chases
      o.aj = {};
      for (const j of ['pelvis','haL','haR','ftL','ftR','chest','head']){
        try{ o.aj[j] = v3(f.animJoint(j)); }catch(e){ o.aj[j] = null; }
      }
      // rendered container position (45ms-filtered Rapier pelvis)
      try{ o.wjPel = v3(f.worldJoint('pelvis')); }catch(e){ o.wjPel = null; }
      // Rapier pelvis body: translation + linear velocity
      try{
        const b = f._ar && f._ar.byName && f._ar.byName.pelvis;
        if (b){ o.rpT = v3(b.translation()); o.rpV = v3(b.linvel()); }
      }catch(e){}
      try{
        const b = f._ar && f._ar.byName && f._ar.byName.lArmR;
        if (b){ o.raV = v3(b.angvel()); o.raT = v3(b.translation()); }
      }catch(e){}
      o.J = {};
      for (const j of JOINTS){
        const s = f.J && f.J[j];
        const av = f._arV && f._arV[j];
        o.J[j] = { t: s ? v3(s.tgt) : null, p: s ? v3(s.pos) : null,
                   a: av ? v3(av.pos) : null };
      }
    }catch(e){ o.err = String(e.message || e).slice(0, 80); }
    return o;
  }

  // Wrap Fighter.prototype.update OUTERMOST (re-arm until all bricks installed).
  // The outermost wrapper records post-update state; inner re-wraps dedupe via __mvIn.
  function arm(){
    try{
      const F = new Function('return typeof Fighter!=="undefined"?Fighter:null')();
      if (!F || !F.prototype || typeof F.prototype.update !== 'function') return;
      if (F.prototype.update.__mv) return;
      const orig = F.prototype.update;
      const w = function(dt){
        // GT FIX (fix lane): advance the recorder clock ONLY in the outermost
        // wrapper — nested re-wraps used to advance it once per layer (~6x).
        if (window.__mvIn){ return orig.apply(this, arguments); }
        MV.gt += (typeof dt === 'number' && isFinite(dt)) ? dt : 0;
        MV.updates++;
        window.__mvIn = true;
        let r;
        try{ r = orig.apply(this, arguments); }catch(e){ window.__mvIn = false; throw e; }
        try{
          if (typeof fighters !== 'undefined' && fighters && fighters.length){
            for (let i = 0; i < Math.min(2, fighters.length); i++){
              try{ MV.recs.push(snapFighter(fighters[i], i)); }catch(e){}
            }
            if (MV.recs.length > 40000) MV.recs.splice(0, 15000);
          }
        }catch(e){}
        window.__mvIn = false;
        return r;
      };
      w.__mv = 1;
      F.prototype.update = w;
    }catch(e){}
  }
  arm();
  const iv = setInterval(arm, 1500);
  window.__MV.stopArm = function(){ clearInterval(iv); };
}

function PROBE(){
  try{
    const out = { t: 0 };
    try{ out.t = +((performance.now() - window.__MV.t0)/1000).toFixed(1); }catch(e){}
    try{ out.gt = +window.__MV.gt.toFixed(2); }catch(e){ out.gt = null; }
    try{ out.updates = window.__MV.updates; out.rAF = window.__MV.rAF; }catch(e){}
    try{ out.gs = new Function('return gameState')(); }catch(e){ out.gs = null; }
    try{
      const F = (typeof fighters !== 'undefined') ? fighters : [];
      out.fighters = F.slice(0, 2).map(f => {
        try{
          const ud = (f.model && f.model.userData) || {};
          return { name: (f.opts && f.opts.name) || '?', state: f.state, stT: +(f.stateTime||0).toFixed(2),
                   x: +(f.x||0).toFixed(2), z: +(f.z||0).toFixed(2),
                   hasModel: !!f.model, mapped: Array.isArray(ud.mapped) ? ud.mapped.length : 0,
                   requested: !!f._charModelRequested, failed: !!f._modelFailed,
                   url: (f.modelUrl || '').split('/').pop() || null,
                   ar: !!f._ar, arV: !!f._arV, rag: !!f.ragdoll, gu: f.getupStage,
                   stam: Math.round(f.stamina||0) };
        }catch(e){ return { name: '?', err: 1 }; }
      });
    }catch(e){ out.fighters = []; }
    try{
      const bs = document.getElementById('bootScreen');
      out.bootVisible = !!bs; // element is REMOVED by BOOT.hide(); offsetParent is always null (position:fixed)
    }catch(e){}
    try{
      const cs = document.getElementById('charSelect');
      out.selectOpen = !!(cs && cs.classList.contains('show'));
    }catch(e){}
    try{
      const ls = document.getElementById('bannonLoadScreen');
      out.loadScreen = ls ? ls.style.display !== 'none' : null;
    }catch(e){}
    try{
      out.consts = {
        RK_BODY: window.RK_BODY, RK_STAND: window.RK_STAND, RK_AROT: window.RK_AROT,
        SIM_PACE: window.SIM_PACE, GRAVITY: (typeof GRAVITY !== 'undefined') ? GRAVITY : null,
        RK_BLEND: window.RK_BLEND, RK_BLEND_DECAY: window.RK_BLEND_DECAY,
        GLB_ARM_LEASH: window.GLB_ARM_LEASH, CLIP_HL_MUL: window.CLIP_HL_MUL,
        RK_LIN_DZ: window.RK_LIN_DZ, RK_AROT_DZ: window.RK_AROT_DZ, RK_GCOMP: window.RK_GCOMP,
        RK_ADAMP: window.RK_ADAMP, GRAB_HANG: window.GRAB_HANG,
        LOCO: window.LOCO ? JSON.parse(JSON.stringify(window.LOCO.footPlant || {})) : null,
        stepOsc: window.LOCO ? JSON.parse(JSON.stringify(window.LOCO.stepOsc || {})) : null,
        perfTier: (window.BANNON_PERF && window.BANNON_PERF.tier) ? window.BANNON_PERF.tier() : null,
        perfFps: (window.BANNON_PERF && window.BANNON_PERF.fps) ? +window.BANNON_PERF.fps().toFixed(2) : null,
        clips: (typeof STUDIO !== 'undefined' && STUDIO.clips) ? Object.keys(STUDIO.clips).length : null,
        movement: (window.BANNON_MOVEMENT && window.BANNON_MOVEMENT.stats) ? window.BANNON_MOVEMENT.stats() : null
      };
    }catch(e){ out.consts = { err: String(e.message || e).slice(0, 80) }; }
    try{ out.throws = (window.__MV.throws || []).slice(-5); }catch(e){}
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
  const pageErrors = [], failedReqs = [];
  let menuAt = null, selectAt = null, fightAt = null, combatAt = null;
  let teleChunks = 0, aimChunks = 0;

  const flush = (phase) => {
    try{
      const report = { phase, menuAt, selectAt, fightAt, combatAt, log, probes, pageErrors,
        failedReqs: failedReqs.slice(0, 60), teleChunks, aimChunks,
        shots: fs.readdirSync(OUT).filter(f => f.endsWith('.png')) };
      fs.writeFileSync(path.join(OUT, 'capture_report.json'), JSON.stringify(report, null, 1));
    }catch(e){ say('FLUSH FAILED: ' + String(e.message).slice(0, 100)); }
  };

  const browser = await chromium.launch({
    executablePath: process.env.BANNON_CHROMIUM,
    args: ['--use-gl=angle', '--use-angle=swiftshader', '--no-sandbox', '--no-proxy-server',
           '--proxy-bypass-list=<-loopback>', '--autoplay-policy=no-user-gesture-required',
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

  page.on('pageerror', e => pageErrors.push({ t: t(), msg: String(e.message).split('\n')[0].slice(0, 200) }));
  page.on('requestfailed', r => failedReqs.push({ t: t(), url: r.url().slice(-90), err: (r.failure()||{}).errorText || '' }));
  page.on('response', r => { if (r.status() >= 400) failedReqs.push({ t: t(), url: r.url().slice(-90), err: 'HTTP ' + r.status() }); });

  const rapierDir = path.join(ROOT, 'node_modules/@dimforge/rapier3d-compat');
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
  // Crowd + arena props: fail fast (KayKit has no retry loop) so their GLB parses
  // don't steal the main thread from the fight. Ring + fighter GLBs load normally.
  await page.route('**/assets/models/crowd/*', route => route.abort('failed'));
  await page.route('**/assets/models/arena_props/*', route => route.abort('failed'));
  await page.route('**/health', route => route.abort('failed'));
  await page.route('**/api/forge*', route => route.abort('failed'));

  await page.addInitScript(INSTRUMENT);

  const shot = async (name) => {
    try {
      const { data } = await Promise.race([
        CDP.send('Page.captureScreenshot', { format: 'png' }),
        new Promise((_, rej) => setTimeout(() => rej(new Error('cdp timeout 30s')), 30000)),
      ]);
      fs.writeFileSync(path.join(OUT, name), Buffer.from(data, 'base64'));
      say('SHOT ' + name);
      return true;
    } catch (e) { say('SHOT FAILED ' + name); return false; }
  };
  const probe = async () => {
    try {
      return await Promise.race([
        page.evaluate(PROBE),
        new Promise((_, rej) => setTimeout(() => rej(new Error('PROBE_TIMEOUT_60s')), 60000)),
      ]);
    } catch (e) { return { t: t(), probeTimeout: true }; }
  };
  const sample = async (label) => { const p = await probe(); p.label = label; probes.push(p); return p; };
  const ev = async (fn, timeoutMs) => {
    try {
      return await Promise.race([
        page.evaluate(fn),
        new Promise((_, rej) => setTimeout(() => rej(new Error('EV_TIMEOUT')), timeoutMs || 60000)),
      ]);
    } catch (e) { say('EV FAILED: ' + String(e.message).slice(0, 100)); return null; }
  };
  // evRetry: the page's main thread can be blocked for minutes at fight start
  // (clip-load burst under machine load); a single 60s eval returns null and
  // a missed STAGE eval ruins every phase. Retry 3x at 120s for staging evals.
  const evRetry = async (fn) => {
    for (let a = 0; a < 3; a++){
      const r = await ev(fn, 120000);
      if (r != null) return r;
      say('evRetry attempt ' + (a + 1) + ' failed, retrying');
      await sleep(10000);
    }
    return null;
  };
  // Pull telemetry chunks off the page (keeps page memory bounded).
  const drain = async () => {
    try{
      const chunk = await Promise.race([
        page.evaluate(() => {
          const r = window.__MV.recs.splice(0, window.__MV.recs.length);
          const a = window.__MV.aim.splice(0, window.__MV.aim.length);
          return { r, a, gt: window.__MV.gt, updates: window.__MV.updates, rAF: window.__MV.rAF };
        }),
        new Promise((_, rej) => setTimeout(() => rej(new Error('DRAIN_TIMEOUT')), 60000)),
      ]);
      if (chunk.r.length){
        fs.appendFileSync(TEL, chunk.r.map(x => JSON.stringify(x)).join('\n') + '\n');
        teleChunks += chunk.r.length;
      }
      if (chunk.a.length){
        fs.appendFileSync(AIM, chunk.a.map(x => JSON.stringify(x)).join('\n') + '\n');
        aimChunks += chunk.a.length;
      }
      return chunk;
    }catch(e){ say('DRAIN FAILED: ' + String(e.message).slice(0, 80)); return null; }
  };
  const setPhase = async (ph) => {
    await ev('window.__MV.phase = ' + JSON.stringify(ph));
    say('PHASE ' + ph);
  };
  const gameTime = async () => {
    const g = await ev('window.__MV.gt');
    return (typeof g === 'number') ? g : null;
  };
  // Wait until game time advances by `dur` seconds (polls the recorder's clock),
  // running `tick` (async fn) every poll so keys can be held/switched mid-phase.
  const waitGame = async (dur, tick, label) => {
    const g0 = await gameTime();
    if (g0 == null){ say('waitGame ' + label + ': no game clock, wall fallback ' + (dur * 10) + 's'); await sleep(dur * 10000); return; }
    // Wall backstop scaled to REAL game-s: the game runs ~47x slower than real
    // time at ~1fps, so 2 real game-s needs ~95s wall (the diagnosis run took
    // ~400s wall for 8.5 real game-s). The old dur*60s formula assumed the 6x
    // clock; with the fixed clock it would cut the long phases short.
    const deadline = Date.now() + Math.max(300000, dur * 360000);
    let lastDrain = Date.now();
    for (;;){
      await sleep(3000);
      if (tick) { try{ await tick(); }catch(e){} }
      if (Date.now() - lastDrain > 20000){ await drain(); lastDrain = Date.now(); }
      const g = await gameTime();
      // DEADLINE CHECK FIRST: if the page is frozen, gameTime() returns null
      // forever — the deadline must still fire (run-1 bug: checked after null-continue).
      if (Date.now() > deadline){ say(label + ' WALL TIMEOUT at ' + ((g == null ? g0 : g) - g0).toFixed(2) + ' game-s'); return; }
      if (g == null) continue;
      if (g - g0 >= dur){ say(label + ' done: ' + (g - g0).toFixed(2) + ' game-s'); return; }
    }
  };

  say('goto build (phone 412x915, no throttle, crowd blocked)');
  await page.goto(`http://127.0.0.1:${PORT}/BANNON_v150.html`, { waitUntil: 'commit', timeout: 120000 });
  await shot('boot-00.png');
  await sample('boot-0s');

  // PHASE 0: boot to menu (up to ~300s wall)
  { const dl = Date.now() + 300000;
    for (let i = 0; i < 60 && Date.now() < dl; i++) {
      await sleep(5000);
      const p = await sample('boot');
      // TRUE boot signal: BOOT.hide() REMOVES bootScreen from the DOM (after the
      // readyState phase = after ALL scripts parsed, incl. the movement brick).
      // offsetParent is useless (bootScreen is position:fixed) and btnFight is
      // visible in the static HTML before boot completes.
      const bootGone = await ev('document.getElementById("bootScreen") === null');
      if (p.gs === 'menu' && bootGone) { menuAt = t(); say('MENU reached at ' + menuAt + 's'); break; }
    } }
  if (!menuAt) say('MENU NOT REACHED in 300s');
  await shot('menu.png');
  flush('menu');

  // Force POTATO tier as soon as PERF exists (max render throughput; movement unchanged).
  for (let i = 0; i < 20; i++) {
    const r = await ev(`(function(){ try{
      if (window.BANNON_PERF && window.BANNON_PERF.setTier){ window.BANNON_PERF.setTier(4); return 'tier4'; }
      return 'no-perf'; }catch(e){ return 'err:' + String(e.message).slice(0,60); } })()`);
    if (r === 'tier4'){ say('PERF forced to POTATO tier'); break; }
    await sleep(3000);
  }
  // Drop the render backing store to half resolution (0.5 pixel ratio) so
  // SwiftShader rasterization stops starving the main thread under machine
  // load (run 1: every evaluate timed out once the fight started — the GPU
  // process was eating the whole CPU budget). Layout viewport stays 412x915;
  // movement physics is untouched; the video is just blurrier.
  {
    const pr = await ev(`(function(){ try{
      const before = (window.renderer && window.renderer.getPixelRatio) ? window.renderer.getPixelRatio() : 'n/a';
      if (window.renderer && window.renderer.setPixelRatio) window.renderer.setPixelRatio(0.5);
      if (window.__composer && window.__composer.setPixelRatio) window.__composer.setPixelRatio(0.5);
      const after = (window.renderer && window.renderer.getPixelRatio) ? window.renderer.getPixelRatio() : 'n/a';
      return 'pr ' + before + ' -> ' + after; }catch(e){ return 'pr-err:' + String(e.message).slice(0,60); } })()`);
    say('PIXEL RATIO: ' + pr);
  }

  // PHASE: select screen
  say('opening select screen (btnFight tap)');
  await page.evaluate(() => { const b = document.getElementById('btnFight'); if (b) b.click(); });
  { const dl = Date.now() + 240000;
    for (let i = 0; i < 60 && Date.now() < dl; i++) {
      await sleep(2500);
      const p = await sample('select-wait');
      if (p.selectOpen) { selectAt = t(); say('SELECT open at ' + selectAt + 's'); break; }
    } }
  if (!selectAt) say('SELECT DID NOT OPEN in 240s wall');
  await shot('select-00.png');
  await sleep(8000);
  await sample('select+8s');
  flush('select');

  // PHASE: start the match (gate may show the loading screen; wait for fight state)
  say('pressing FIGHT (csStart tap)');
  await page.evaluate(() => { const s = document.getElementById('csStart'); if (s) s.click(); });
  { const dl = Date.now() + 360000;
    for (let i = 0; i < 120 && Date.now() < dl; i++) {
      await sleep(2500);
      const p = await sample('fight-wait');
      if (i % 8 === 0) flush('fight-wait-' + i);
      if (p.gs === 'fight') { fightAt = t(); say('FIGHT state at ' + fightAt + 's'); break; }
    } }
  if (!fightAt) say('FIGHT STATE NEVER REACHED in 360s wall');
  // Freeze P2's AI as soon as the fight state is reached (v1.0.2 repro lesson:
  // the ~35s entrance/combat-live window left P2's AI live and it knocked P1
  // down before staging; staging can't clear a ragdoll, so P1 spent the run
  // down outside the ring). P2's entrance still runs (match state machine,
  // not AI); staging teleports her anyway.
  await ev(`(function(){ try{ if (fighters[1]) fighters[1].updateAI = function(){}; return 'p2-frozen'; }catch(e){ return 'freeze-err'; } })()`);
  await shot('fight-00.png');
  await sample('fight-0s');
  flush('fight');

  // Wait for combat live (bell / entrances), then stage the controlled setup.
  { const dl = Date.now() + 300000;
    for (let i = 0; i < 40 && Date.now() < dl; i++) {
      await sleep(3000);
      const c = await ev(`(function(){ try{
        if (window.BANNON_PHASE && window.BANNON_PHASE.combatActive) return window.BANNON_PHASE.combatActive();
        return true; }catch(e){ return true; } })()`);
      if (c){ combatAt = t(); say('COMBAT LIVE at ' + combatAt + 's'); break; }
    } }
  await drain();
  const staged = await evRetry(`(function(){ try{
    const f0 = fighters[0], f1 = fighters[1];
    if (!f0 || !f1) return 'no-fighters';
    // Freeze P2's AI (instance override, harness-only): P1 moves under controlled
    // conditions; P2 stays a live physics body and still reacts to hits.
    f1.updateAI = function(){};
    f1.x = -2.6; f1.z = 0; if (!f1.ragdoll){ f1.state = 'idle'; f1.stateTime = 0; }
    f0.x = 0; f0.z = 0; if (!f0.ragdoll){ f0.state = 'idle'; f0.stateTime = 0; }
    f0.facing = Math.PI; f1.facing = 0;
    return 'staged p1=(' + f0.x + ',' + f0.z + ') p2=(' + f1.x + ',' + f1.z + ') rag=' + (!!f0.ragdoll) + '/' + (!!f1.ragdoll);
  }catch(e){ return 'stage-err:' + String(e.message).slice(0,80); } })()`);
  say('STAGE: ' + staged);
  // If P1 was knocked down before staging (AI variance), the stage can't clear
  // the ragdoll — wait for the engine's own getup, then re-stage positions.
  { const dl = Date.now() + 150000;
    let standing = false;
    for (let i = 0; i < 30 && Date.now() < dl && !standing; i++) {
      await sleep(5000);
      standing = await ev(`(function(){ try{ const f0 = fighters[0];
        return !!(f0 && !f0.ragdoll && f0._ar && (f0.state === 'idle' || f0.state === 'walk'));
      }catch(e){ return false; } })()`);
    }
    say('P1 standing after stage: ' + standing);
    if (!standing) say('WARNING: P1 did not stand in 150s — phases will run anyway');
    await ev(`(function(){ try{ const f0 = fighters[0], f1 = fighters[1];
      if (f0 && !f0.ragdoll){ f0.x = 0; f0.z = 0; f0.state = 'idle'; f0.stateTime = 0; f0.facing = Math.PI; }
      if (f1 && !f1.ragdoll){ f1.x = -2.6; f1.z = 0; f1.state = 'idle'; f1.stateTime = 0; f1.facing = 0; }
      return 'restaged'; }catch(e){ return 'restage-err'; } })()`);
  }
  await sample('staged');
  flush('staged');

  // ---- MOVEMENT PHASES (game-time driven) ----
  // 1. IDLE — 3 game-s, no input (baseline: does the body hold still or sag/sway?)
  await setPhase('idle');
  await waitGame(0.5, null, 'idle'); // 3 clock-s on the old 6x clock = 0.5 real game-s
  await shot('idle.png');
  await sample('idle-end');
  await drain();

  // 2. WALK — 8 game-s, alternating keys so the fighter paces instead of hitting the ropes.
  await setPhase('walk');
  {
    let leg = 0;
    const keys = ['d', 'a'];
    let cur = null;
    const tick = async () => {
      const g = await gameTime();
      if (g == null) return;
      const want = keys[Math.floor((g - (globalThis.__walkG0 ?? g)) / 0.33) % 2];
      if (globalThis.__walkG0 == null) globalThis.__walkG0 = g;
      if (want !== cur){
        if (cur) { try{ await page.keyboard.up(cur); }catch(e){} }
        try{ await page.keyboard.down(want); }catch(e){}
        cur = want; leg++;
      }
    };
    globalThis.__walkG0 = null;
    await waitGame(1.33, tick, 'walk'); // 8 clock-s = 1.33 real
    if (cur) { try{ await page.keyboard.up(cur); }catch(e){} }
  }
  await shot('walk.png');
  await sample('walk-end');
  await drain();

  // 3. RUN — 6 game-s, 'r' held + alternating movement keys (runCharge also builds on its own).
  await setPhase('run');
  {
    let cur = null;
    const keys = ['d', 'a'];
    try{ await page.keyboard.down('r'); }catch(e){}
    const tick = async () => {
      const g = await gameTime();
      if (g == null) return;
      if (globalThis.__runG0 == null) globalThis.__runG0 = g;
      const want = keys[Math.floor((g - globalThis.__runG0) / 0.33) % 2];
      if (want !== cur){
        if (cur) { try{ await page.keyboard.up(cur); }catch(e){} }
        try{ await page.keyboard.down(want); }catch(e){}
        cur = want;
      }
    };
    globalThis.__runG0 = null;
    await waitGame(1.0, tick, 'run'); // 6 clock-s = 1.0 real
    if (cur) { try{ await page.keyboard.up(cur); }catch(e){} }
    try{ await page.keyboard.up('r'); }catch(e){}
  }
  await shot('run.png');
  await sample('run-end');
  await drain();

  // 4. STRIKE — 8 game-s. P2 parked 1m in front of P1; jab/cross/uppercut rotation.
  await setPhase('strike');
  await evRetry(`(function(){ try{
    const f0 = fighters[0], f1 = fighters[1];
    f1.x = 1.0; f1.z = 0; f1.state='idle'; f1.stateTime=0;
    f0.x = 0; f0.z = 0; f0.state='idle'; f0.stateTime=0;
    f0.facing = 0; f1.facing = Math.PI;
    return 'strike-staged';
  }catch(e){ return 'err:' + String(e.message).slice(0,80); } })()`);
  {
    const strikes = ['j', 'k', 'u', 'j', 'k', 'u'];
    let si = 0, lastStrikeG = null, midShot = false;
    const tick = async () => {
      const g = await gameTime();
      if (g == null) return;
      if (lastStrikeG == null) lastStrikeG = g;
      if (g - lastStrikeG >= 0.2 && si < strikes.length){
        try{ await page.keyboard.press(strikes[si]); }catch(e){}
        say('STRIKE ' + strikes[si] + ' #' + (si + 1));
        si++; lastStrikeG = g;
      }
      // mid-strike screenshot: P1 attacking around phase 0.4
      if (!midShot){
        const ap = await ev(`(function(){ try{ const f=fighters[0]; return (f.state==='attack') ? f.attackPhase : null; }catch(e){ return null; } })()`);
        if (typeof ap === 'number' && ap > 0.35 && ap < 0.6){ midShot = true; await shot('strike-mid.png'); }
      }
    };
    await waitGame(1.33, tick, 'strike'); // 8 clock-s = 1.33 real
  }
  await shot('strike-end.png');
  await sample('strike-end');
  await drain();

  // 5. GRAPPLE — 12 game-s. P1 adjacent to P2, grab key; retry; fallback: unfreeze P2 AI
  // (a P2-initiated grapple measures the same systems — both fighters are recorded).
  await setPhase('grapple');
  await evRetry(`(function(){ try{
    const f0 = fighters[0], f1 = fighters[1];
    f1.x = 0.75; f1.z = 0; f1.state='idle'; f1.stateTime=0;
    f0.x = 0; f0.z = 0; f0.state='idle'; f0.stateTime=0;
    f0.facing = 0; f1.facing = Math.PI;
    return 'grapple-staged';
  }catch(e){ return 'err:' + String(e.message).slice(0,80); } })()`);
  {
    let lastGrabG = null, grabs = 0, unfrozen = false, midShot = false;
    const tick = async () => {
      const g = await gameTime();
      if (g == null) return;
      if (lastGrabG == null) lastGrabG = g;
      const st = await ev(`(function(){ try{ return { p0: fighters[0].state, p1: fighters[1].state,
        g0: !!fighters[0].grappling, g1: !!fighters[1].grappling }; }catch(e){ return null; } })()`);
      const inGrapple = st && (st.p0 === 'grab' || st.p0 === 'deliver' || st.p1 === 'grabbed' ||
                               st.p1 === 'grab' || st.p1 === 'deliver' || st.p0 === 'grabbed' ||
                               st.g0 || st.g1);
      if (inGrapple && !midShot){ midShot = true; await shot('grapple-mid.png'); }
      if (!inGrapple && g - lastGrabG >= 0.42 && grabs < 3){
        try{ await page.keyboard.press('g'); }catch(e){}
        say('GRAB press #' + (grabs + 1));
        grabs++; lastGrabG = g;
      }
      if (!inGrapple && !unfrozen && grabs >= 3){
        unfrozen = true;
        await ev(`(function(){ try{ delete fighters[1].updateAI; return 'p2-ai-unfrozen'; }catch(e){ return 'err'; } })()`);
        say('GRAPPLE fallback: P2 AI unfrozen (P2 may initiate the grapple)');
      }
    };
    await waitGame(2.0, tick, 'grapple'); // 12 clock-s = 2.0 real
  }
  await shot('grapple-end.png');
  await sample('grapple-end');
  await drain();


  // 5b. GORE — 2.0 game-s (fix lane addition). P2 parked 1.2m ahead; P1 fires
  // the Gore (AKI_SPEAR_P1, FLYING) twice via startAttack. Measures the
  // root-motion drive + the launch guard under a flying finisher.
  await setPhase('gore');
  await evRetry(`(function(){ try{
    const f0 = fighters[0], f1 = fighters[1];
    f1.x = 1.2; f1.z = 0; f1.state='idle'; f1.stateTime=0;
    f0.x = 0; f0.z = 0; f0.state='idle'; f0.stateTime=0;
    f0.facing = 0; f1.facing = Math.PI;
    if (window.loadClipFor) window.loadClipFor('AKI_SPEAR_P1');
    return 'gore-staged';
  }catch(e){ return 'err:' + String(e.message).slice(0,80); } })()`);
  {
    let lastGoreG = null, gores = 0, midShot = false;
    const fireGore = async () => {
      const r = await ev(`(function(){ try{
        const f0 = fighters[0];
        f0.state = 'idle'; f0.stateTime = 0;
        f0.startAttack({name:'GORE', cat:'STRIKE', limb:'RIGHT CROSS', traj:'FLYING', height:'MID', power:90, speed:80});
        return 'gore-fired state=' + f0.state;
      }catch(e){ return 'gore-err:' + String(e.message).slice(0,80); } })()`);
      say('GORE fire #' + (gores + 1) + ': ' + r);
      gores++;
    };
    const tick = async () => {
      const g = await gameTime();
      if (g == null) return;
      if (lastGoreG == null) lastGoreG = g;
      if (gores < 2 && g - lastGoreG >= 0.8){ await fireGore(); lastGoreG = g; }
      if (!midShot){
        const ap = await ev(`(function(){ try{ const f=fighters[0]; return (f.state==='attack' && f.attackData && f.attackData.name==='GORE') ? f.attackPhase : null; }catch(e){ return null; } })()`);
        if (typeof ap === 'number' && ap > 0.35 && ap < 0.6){ midShot = true; await shot('gore-mid.png'); }
      }
    };
    await waitGame(2.0, tick, 'gore');
  }
  await shot('gore-end.png');
  await sample('gore-end');
  await drain();

  // 6. GETUP — 2.0 game-s (12 clock-s). Engine's own knockdown entry, then the real fall + getup.
  await setPhase('getup');
  const kd = await evRetry(`(function(){ try{
    const f0 = fighters[0];
    f0.triggerKnockdown(1, 2.0);
    return 'knockdown-called state=' + f0.state + ' rag=' + f0.ragdoll;
  }catch(e){ return 'kd-err:' + String(e.message).slice(0,80); } })()`);
  say('KNOCKDOWN: ' + kd);
  {
    let midShot = false;
    const tick = async () => {
      if (midShot) return;
      const gu = await ev(`(function(){ try{ const f=fighters[0]; return (f.state==='getup') ? f.getupStage : null; }catch(e){ return null; } })()`);
      if (gu === 2){ midShot = true; await shot('getup-mid.png'); }
    };
    await waitGame(2.0, tick, 'getup'); // 12 clock-s = 2.0 real
  }
  await shot('getup-end.png');
  await sample('getup-end');
  // Final drain with retries — the telemetry is the deliverable; don't lose it
  // to one timed-out evaluate.
  for (let i = 0; i < 3; i++){
    const c = await drain();
    if (c) { say('final drain ok: +' + c.r.length + ' recs, +' + c.a.length + ' aim'); break; }
    say('final drain attempt ' + (i + 1) + ' failed, retrying');
    await sleep(5000);
  }
  await setPhase('done');

  // wrap up
  await ev('window.__MV.stopArm && window.__MV.stopArm()');
  const fin = await ev(`(function(){ try{
    const MV = window.__MV;
    const wall = (performance.now() - MV.t0) / 1000;
    return { wallSec: +wall.toFixed(1), gameSec: +MV.gt.toFixed(2), updates: MV.updates,
             rAF: MV.rAF, fpsWall: +(MV.rAF / Math.max(1, wall)).toFixed(2),
             gamePerWall: +(MV.gt / Math.max(1, wall)).toFixed(3),
             movement: (window.BANNON_MOVEMENT && window.BANNON_MOVEMENT.stats) ? window.BANNON_MOVEMENT.stats() : null,
             movementSelfTest: (window.BANNON_MOVEMENT && window.BANNON_MOVEMENT.selfTest) ? window.BANNON_MOVEMENT.selfTest().ok : null,
             throws: MV.throws.slice(0, 10) };
  }catch(e){ return { finError: String(e.message).slice(0,120) }; } })()`);
  say('FIN: ' + JSON.stringify(fin));
  flush('done');

  const vid = await page.video();
  await ctx.close();
  await browser.close(); srv.close();
  try {
    const vpath = await vid.path();
    const nice = path.join(OUT, 'capture.webm');
    fs.renameSync(vpath, nice);
    say('video -> ' + nice);
  } catch (e) { say('video save failed: ' + String(e.message).slice(0, 100)); }
  say('DONE. menuAt=' + menuAt + ' selectAt=' + selectAt + ' fightAt=' + fightAt +
      ' combatAt=' + combatAt + ' teleRecs=' + teleChunks + ' aimRecs=' + aimChunks +
      ' pageErrors=' + pageErrors.length + ' failedReqs=' + failedReqs.length);
})().catch(e => { console.error('FATAL: ' + (e && e.stack || e)); process.exit(1); });
