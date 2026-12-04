#!/usr/bin/env node
/* lift_truth.cjs — IN-GAME proof for STRUGGLE LIFTS and BOTCHED LIFTS (BANNON_LIFTPHYS).
 *
 *   node tools/harness/lift_truth.cjs [--chrome /path/to/chrome] [--remote] [--out DIR] [--only clean,struggle,...]
 *
 * One live match (STICK_UP vs GOLEM, P2 human-controlled so no AI input interferes). For each scenario it
 * resets both men to idle, face to face, then sets the BODY NUMBERS the model reads, as a TEST FIXTURE:
 *   - mass:     an instance override of strikeMass() (massOf = 88*strikeMass, the BANNON_REACH scale)
 *   - lifter:   stamina (of MAX 440) and the persistent fatigue state f._exert.MF
 *   - held man: poise and stamina pinned every frame (his resistance input)
 * and drives the lift with REAL KEYS through the real handler: G (lockup) then W+J (hoist). Nothing touches
 * the lift itself. It then reads window.BANNON_LIFTPHYS.log (outcome, load, teeter, time to the hold, stamina
 * and fatigue before/after) and takes a frame strip of the hoist (one frame every --every ms).
 * Strips: <out>/<scenario>_strip.png (+ the single frames). Numbers: <out>/lift_truth.json.
 * --remote serves files absent from a sparse checkout via `gh api` at HEAD (same as zone_truth.cjs).
 * --no-shots runs the gates without screenshots (series + JSON only); see exertion_truth.cjs.
 * Boot notes (Lane A, 2026-11-20): the harness waits up to 600 s for BANNON_LIFTPHYS before
 * startFight (the menu flag reads true while later bricks are still parsing), skips the entrance
 * walkout at boot and in every fixture (it drags the fighters to their homeSpots on game time
 * and breaks the fixture's positions), and captures on WALL budgets — the game runs at ~0.5%
 * real-time speed in the sandbox under load, so a 1 s lift needs ~3 min of wall time.
 */
const http = require('http');
const fs = require('fs');
const os = require('os');
const path = require('path');
const { execFileSync, execFile } = require('child_process');
let chromium; try { ({ chromium } = require('playwright')); } catch (e) { ({ chromium } = require(process.env.PW_MODULE || 'playwright')); }

const ROOT = path.dirname(path.dirname(__dirname));
const OUT = path.join(ROOT, 'dist', 'playtest');
const arg = (n, d) => { const i = process.argv.indexOf('--' + n); return i > 0 && process.argv[i+1] ? process.argv[i+1] : d; };
const has = n => process.argv.indexOf('--' + n) > 0;
const sleep = ms => new Promise(r => setTimeout(r, ms));
const MIME = { '.html':'text/html','.js':'text/javascript','.json':'application/json','.glb':'model/gltf-binary',
  '.fbx':'application/octet-stream','.bin':'application/octet-stream','.png':'image/png','.jpg':'image/jpeg',
  '.jpeg':'image/jpeg','.webp':'image/webp','.mp3':'audio/mpeg','.wav':'audio/wav','.ogg':'audio/ogg',
  '.css':'text/css','.svg':'image/svg+xml','.gltf':'model/gltf+json' };

const REMOTE = has('remote');
// Local asset fallback (Lane A, 2026-11-19): this harness runs from a SPARSE checkout, but the game
// boots only with its vendor scripts (assets/vendor/three.min.js first; CDN fallbacks are unreachable
// from the sandbox browser) and its models. Files missing locally are served from a FULL checkout on
// disk (default: the coordinator's integration checkout at the same head). The ENGINE FILE always
// comes from this clone (it exists locally, so the fallback never shadows it). No network, no gh api.
const FALLBACK_ROOT = process.env.BANNON_ASSET_ROOT || '/home/hatch/workspace/bannon-upgrade';
const CACHE = path.join(os.tmpdir(), 'bannon_lift_truth_cache');
let HEAD = null, REPO = null;
if (REMOTE){
  HEAD = execFileSync('git', ['-C', ROOT, 'rev-parse', 'HEAD']).toString().trim();
  const url = execFileSync('git', ['-C', ROOT, 'remote', 'get-url', 'origin']).toString().trim();
  REPO = url.replace(/^.*github\.com[:/]/, '').replace(/\.git$/, '');
  fs.mkdirSync(CACHE, { recursive: true });
}
const remoteStats = { hits: 0, miss: 0 };
function fetchRemote(rel){
  return new Promise(res => {
    const dst = path.join(CACHE, rel.replace(/[\/]/g, '__'));
    if (fs.existsSync(dst)) return res(dst);
    execFile('gh', ['api', '-H', 'Accept: application/vnd.github.raw', `repos/${REPO}/contents/${encodeURI(rel)}?ref=${HEAD}`],
      { encoding: 'buffer', maxBuffer: 200 * 1024 * 1024 }, (err, stdout) => {
        if (err || !stdout || !stdout.length){ remoteStats.miss++; return res(null); }
        try{ fs.mkdirSync(CACHE, { recursive:true }); fs.writeFileSync(dst, stdout); }catch(e){ return res(null); } remoteStats.hits++; res(dst);
      });
  });
}
function serve(port){
  const srv = http.createServer(async (req, res) => {
    let p = decodeURIComponent(req.url.split('?')[0]); if (p === '/') p = '/BANNON_v150.html';
    let f = path.join(ROOT, p);
    if (!f.startsWith(ROOT)){ res.writeHead(404); return res.end('no'); }
    if ((!fs.existsSync(f) || fs.statSync(f).isDirectory()) && fs.existsSync(FALLBACK_ROOT)){
      const fb = path.join(FALLBACK_ROOT, p);
      if (fb.startsWith(FALLBACK_ROOT) && fs.existsSync(fb) && !fs.statSync(fb).isDirectory()) f = fb;
    }
    if ((!fs.existsSync(f) || fs.statSync(f).isDirectory()) && REMOTE) f = await fetchRemote(p.replace(/^\//, ''));
    if (!f || !fs.existsSync(f) || fs.statSync(f).isDirectory()){ res.writeHead(404); return res.end('no'); }
    res.writeHead(200, { 'Content-Type': MIME[path.extname(p).toLowerCase()] || 'application/octet-stream',
                         'Access-Control-Allow-Origin':'*', 'Cache-Control':'no-cache' });
    fs.createReadStream(f).pipe(res);
  });
  return new Promise(r => srv.listen(port, () => r(srv)));
}

const OUTD = path.resolve(arg('out', path.join(ROOT, 'dist', 'playtest', 'lift_truth')));
const EVERY = parseInt(arg('every', '60'), 10);
const TS = parseFloat(arg('timescale', '1'));
// mA/mV kg, str is whatever the lifter's profile says (reported), stam = lifter stamina 0..1, mf = carried fatigue,
// vPoise/vStam = held man's poise (0..100) and stamina 0..1 (resistance), second = immediately lift again (carry-over)
const SCEN = {
  clean:    { mA:110, mV: 80, stam:1.0, mf:0.00, vPoise:30, vStam:1.0 },
  struggle: { mA:100, mV:115, stam:1.0, mf:0.00, vPoise:30, vStam:1.0 },
  // FIXTURE TUNING (Lane A, 2026-11-20): the original botch/crash fixtures did NOT fail at the
  // current model tuning — measured in exertion batch 1, both resolved as 'struggle' (botch:
  // maxL 0.92, reached at 3.26 s — a gassed man CAN still lift a limp equal-weight man, slowly;
  // crash: maxL 0.774, maxTeeter 0.201 — a fresh strong man holds a fighting man). The model
  // is fine; the fixtures were not extreme enough to reach the failure thresholds. New numbers
  // from the model math: botch needs L >= 1 sustained (TL 0.786 / avail 0.75 -> L 1.05 ->
  // stall/collapse); crash needs L ~0.9 (spare at its 0.35 floor) + max resistance so the
  // pendulum forcing (0.61*ths) exceeds the controller's authority and the teeter grows past
  // 1.0 through the hoist + hold, without L crossing 1.0 first (which would collapse instead).
  // Kept in sync with exertion_truth.cjs — the two harnesses share these fixtures by design.
  botch:    { mA:100, mV:115, stam:0.4, mf:0.25, vPoise: 0, vStam:0.5, hold:true },   // a limp man (poise 0): no resistance, the lifter is simply gassed — and now overloaded
  // a gassed man fighting the hold (poise 100, full tank -> resistance 0.6), held up without delivering
  crash:    { mA:120, mV:118, stam:0.65, mf:0.12, vPoise:100, vStam:1.0, hold:true },
  carry1:   { mA:105, mV:112, stam:1.0, mf:0.00, vPoise:30, vStam:1.0 },
  carry2:   { mA:105, mV:112, stam:null, mf:null, vPoise:30, vStam:1.0, keepTank:true },   // same lift again: stamina and fatigue carried over
};
const ONLY = (arg('only', 'clean,struggle,botch,crash,carry1,carry2')).split(',');
const Gx = (page, expr) => page.evaluate(e => { try{ return new Function('return (' + e + ')')(); }catch(err){ return { __err:String(err).slice(0,160) }; } }, expr).catch(e => ({ __err:String(e).slice(0,160) }));
const key = (page, k, down) => page.evaluate(([k, d]) => window.dispatchEvent(new KeyboardEvent(d ? 'keydown' : 'keyup', { key:k, bubbles:true })), [k, down]);
const tap = async (page, k, ms) => { await key(page, k, true); await sleep(ms || 60); await key(page, k, false); };

(async () => {
  fs.mkdirSync(OUTD, { recursive:true });
  const port = 9300 + Math.floor(Math.random() * 400);
  const srv = await serve(port);
  const browser = await chromium.launch({ executablePath: arg('chrome', process.env.BANNON_CHROMIUM || (require('fs').existsSync('/opt/pw-browsers/chromium-1194/chrome-linux/chrome') ? '/opt/pw-browsers/chromium-1194/chrome-linux/chrome' : undefined)),
    args:['--use-gl=angle','--use-angle=swiftshader','--enable-unsafe-swiftshader','--no-sandbox','--no-proxy-server','--proxy-bypass-list=<-loopback>'] });
  // Gate runs don't need pixels: a 480x270 viewport quarters SwiftShader's raster cost and the
  // game runs measurably faster (frames are the bottleneck at ~0.1 fps under load). Visual runs
  // keep the full 960x540.
  const VW = has('no-shots') ? 480 : 960, VH = has('no-shots') ? 270 : 540;
  const page = await browser.newPage({ viewport:{ width:VW, height:VH } });
  // 120 s default timeout (was 30): under post-restart contention the renderer gets ~3-7% CPU, so
  // a single script block can hold the main thread for >30 s of wall time and a default-timeout
  // evaluate NEVER lands — the boot gates cannot observe 'menu' even after it is set (probe 3,
  // 2026-11-20: 39 s of renderer CPU, menu gate unobserved for 18 min). NOTE: page.evaluate in
  // this Playwright version takes (fn, arg) ONLY — a 3rd {timeout} arg throws "Too many arguments"
  // (probe 5, 2026-11-20); setDefaultTimeout is the only knob. Do not re-add a 3rd arg.
  page.setDefaultTimeout(120000);
  const errors = []; page.on('pageerror', e => errors.push(String(e.message).split('\n')[0].slice(0,160)));
  const consoleLift = []; page.on('console', m => { const t = m.text(); if (/LIFTPHYS|BOTCH|liftphys/i.test(t)) consoleLift.push(t.slice(0,200)); });
  const report = { when:new Date().toISOString(), head:HEAD, scenarios:{}, errors };
  const waitFor = async (pred, ms) => { const end = Date.now() + ms; while (Date.now() < end){ try{ if (await pred()) return true; }catch(e){} await sleep(250); } return false; };
  // Robust key drive under load (Lane A, 2026-11-20): the game's frames can be seconds apart
  // (starved rAF), so a 60 ms tap can fall entirely between frames and never be seen — the
  // exertion harness lost its first lift_clean hoist exactly this way. Hold ~1.5 s, retry
  // until the lift sim is live.
  const holdTap = async (k, ms) => { await key(page, k, true); await sleep(ms || 1500); await key(page, k, false); };
  const hoist = async () => {
    await key(page, 'w', true);
    try{
      // One J press advances stage 1 -> 2 and the sim engages on the next update. A second J at
      // stage 2 with _liftMinT expired would DELIVER early — so never re-press blind: re-press
      // only when a fresh read proves the fighter is still in the lockup (stage 1), i.e. the
      // first J genuinely missed. Otherwise keep waiting for the sim to be observed (each Gx
      // can take 30 s under load). Same hazard as deliverTap (exertion batch 1, 2026-11-20).
      let lastPress = 0;
      const end = Date.now() + 240000;
      while (Date.now() < end){
        const s = await Gx(page, '(function(){var a=fighters[0];return {gs:a.grappleStage,sim:!!a._liftSim}})()');
        if (s && !s.__err){
          if (s.sim) return true;
          if (s.gs === 1 && Date.now() - lastPress > 10000){ await holdTap('j', 1500); lastPress = Date.now(); continue; }
        }
        await sleep(2000);
      }
      return false;
    } finally { await key(page, 'w', false); }
  };
  try{
    await page.goto(`http://127.0.0.1:${port}/BANNON_v150.html`, { waitUntil:'commit', timeout:120000 });
    // 1200 s / 1200 s (were 240/600): post-restart contention starves the parse — see the
    // exertion harness's note. The parse completes eventually; give it time.
    report.menu = await waitFor(async () => (await Gx(page, 'typeof gameState!=="undefined"?gameState:null')) === 'menu', 1200000);
    // READINESS (Lane A, 2026-11-20): the menu flag can read true while later script blocks are
    // still parsing — measured under load, BANNON_LIFTPHYS goes live ~153 s after goto. Never
    // startFight before it (an early startFight throws on uninitialized state).
    report.ready = await waitFor(async () => (await Gx(page, '!!(window.BANNON_LIFTPHYS&&window.BANNON_LIFTPHYS.enabled)')) === true, 1200000);
    console.log('[lift_truth] boot menu=' + report.menu + ' ready=' + report.ready);
    report.liftphys = await Gx(page, '!!(window.BANNON_LIFTPHYS&&window.BANNON_LIFTPHYS.enabled)');
    report.start = 'not attempted';
    for (let attempt = 0; attempt < 3 && report.start !== 'ok'; attempt++){
      if (attempt > 0) await sleep(5000);
      report.start = await page.evaluate(() => { window.MATCH_SETUP = { p1Name:'STICK_UP', p2Name:'GOLEM', p1Control:'YOU', p2Control:'YOU' }; try{ new Function('return startFight')()(); return 'ok'; }catch(e){ return String(e).slice(0,160); } });
    }
    console.log('[lift_truth] boot start=' + report.start);
    report.fight = await waitFor(async () => (await Gx(page, 'typeof gameState!=="undefined"?gameState:null')) === 'fight', 120000);
    // SKIP THE WALKOUT (Lane A, 2026-11-20): the entrance walkout drags both fighters to their
    // homeSpots (+/-1.5) on GAME time — at the sandbox's ~0.5% game speed that takes tens of
    // minutes of wall time, and every frame it undoes the fixture's resetForRound(+/-0.42), so
    // the grab (range 1.6) can never connect. Skip it the way the phase module's breakout() does.
    await Gx(page, '(function(){ try{ window.__SEQ_SKIP_ALL = true; }catch(e){} try{ if (window.BANNON_WALKOUT && window.BANNON_WALKOUT.skip) window.BANNON_WALKOUT.skip(); }catch(e){} return true; })()');
    report.walkout = await waitFor(async () => (await Gx(page, '!(window.BANNON_WALKOUT && window.BANNON_WALKOUT.active && window.BANNON_WALKOUT.active()) && !fighters[0]._entering && !fighters[1]._entering')) === true, 60000);
    console.log('[lift_truth] boot walkout skipped=' + report.walkout);
    await sleep(4000);
    // skip the walk-out: ring the bell (the phase system's own manual bell) so combat is OFFICIAL
    report.bell = false;
    for (let i = 0; i < 40 && report.bell !== true; i++){
      report.bell = await Gx(page, '(function(){ var P = window.BANNON_PHASE; if (!P) return "no BANNON_PHASE"; if (!P.officialMatch()) P.ringBell(); return P.officialMatch(); })()');
      if (report.bell !== true) await sleep(500);
    }
    console.log('[lift_truth] bell', JSON.stringify(report.bell));
    report.who = await Gx(page, 'fighters.map(f=>({name:f.specName||(f.opts&&f.opts.name), str:window.BANNON_LIFTPHYS.body.strengthOf(f), massNative:Math.round(window.BANNON_LIFTPHYS.body.massOf(f)), maxStamina:f.maxStamina}))');
    console.log('[lift_truth] live', JSON.stringify(report.who));
    for (const id of ONLY){
      const S = SCEN[id]; if (!S) continue;
      // reset + fixture
      const fx = await page.evaluate(([S, reset]) => {
        const F = new Function('return fighters')(); const a = F[0], v = F[1];
        // belt and braces: no walkout may be dragging the fighters while this scenario runs
        try{ window.__SEQ_SKIP_ALL = true; if (window.BANNON_WALKOUT && window.BANNON_WALKOUT.skip) window.BANNON_WALKOUT.skip(); }catch(e){}
        try{ if (reset){
          // the engine's own between-rounds reset (keeps the body's memory, not f._exert — fatigue is ours to set below)
          const tank = a.stamina; a.resetForRound(-0.42); v.resetForRound(0.42); if (S.keepTank) a.stamina = tank; a.grappling = v.grappling = false; a.grappleStage = v.grappleStage = 0;
          a.grabTarget = v.grabTarget = null; a.grabbedBy = v.grabbedBy = null; a._liftSim = v._liftSim = null;
        } }catch(e){}
        a.strikeMass = function(){ return S.mA/88; }; v.strikeMass = function(){ return S.mV/88; };
        const LP = window.BANNON_LIFTPHYS;
        if (S.stam != null) a.stamina = S.stam * (a.maxStamina||440);
        if (S.mf != null){ const m = LP.body.exertOf(a); m.MF = S.mf; m.MA = 0; m.MR = 1 - S.mf; }
        window.__LT_PIN = { v, poise:S.vPoise, stam:S.vStam * (v.maxStamina||440), mash:!!S.mash };
        if (!window.__LT_PINLOOP){ window.__LT_PINLOOP = true; (function pin(){ requestAnimationFrame(pin); const P = window.__LT_PIN; if (!P) return;
          P.v.poise = P.poise; P.v.stamina = P.stam; const a = P.v.grabbedBy || new Function('return fighters')()[0];
          if (P.mash && a && a.grappling) a._gripStrain = (a._gripStrain||0) + 0.15; })(); }   // mash = a held man fighting the grip (same channel the engine's escape uses)
        return { lifter:a.specName, held:v.specName, str:LP.body.strengthOf(a), mA:LP.body.massOf(a), mV:LP.body.massOf(v), stam:Math.round(a.stamina), MF:LP.body.exertOf(a).MF, n0:LP.log.length };
      }, [S, !S.noReset]);
      await sleep(S.noReset ? 300 : 1500);
      // lockup, then hoist with real keys
      let lock = null;
      for (let tries = 0; tries < 3 && !(lock && lock.g && lock.gs === 1); tries++){
        await holdTap('g', 500);
        const end = Date.now() + 6000;
        while (Date.now() < end){ lock = await Gx(page, '({gs:fighters[0].grappleStage, g:!!fighters[0].grappling, st:fighters[0].state, t:+fighters[0].stateTime.toFixed(2)})'); if (lock && lock.g && lock.gs === 1 && lock.t > 0.25) break; await sleep(200); }
      }
      await hoist();
      // frame strip while the hoist is live (--no-shots: gates only, no screenshots; the
      // capture loop samples every 2 s so the rAF-starved game still gets wall time to advance)
      const frames = [], series = [];
      const NO_SHOTS = has('no-shots');
      // slow the game clock for the capture (the engine's own TUNE.timeScale) so a software-rendered screenshot
      // every frame step still samples the hoist finely; numbers come from the model log, not from the clock
      await page.evaluate(ts => { try{ new Function('return TUNE')().timeScale = ts; }catch(e){} }, TS);
      let k = 0;
      // Wall-budget capture (Lane A, 2026-11-20): the game runs at ~0.5% real-time speed in the
      // sandbox under load (measured: 0.22 s of game time per 40 s wall), so a 1 s lift needs
      // ~3 min of wall time. The capture runs until the state-based breaks fire or the budget
      // expires — a fixed frame count does not cover a lift. Hold scenarios get 600 s: a gassed
      // hoist alone takes 3.26 s of game time (measured), and the hold-phase collapse needs
      // ~1.5 s more after the reach.
      const capEnd = Date.now() + (S.hold ? 600000 : 300000);
      while (k < 200 && Date.now() < capEnd){
        const st = await Gx(page, '(function(){var a=fighters[0],L=window.BANNON_LIFTPHYS,s=a._liftSim;return {gs:a.grappleStage,g:!!a.grappling,state:a.state,rag:!!a.ragdoll,vrag:!!fighters[1].ragdoll,stam:Math.round(a.stamina),sim:s?{h:+s.h.toFixed(3),L:+s.L.toFixed(3),teeter:+s.teeter.toFixed(3),thN:+(s.thN||0).toFixed(2),phN:+(s.phN||0).toFixed(2),reached:!!s.reached}:null,nlog:L.log.length}})()');
        series.push(Object.assign({ ms:k * (NO_SHOTS ? 2000 : EVERY) }, st));
        if (!NO_SHOTS){
          const fp = path.join(OUTD, `${id}_f${String(k).padStart(2,'0')}.png`);
          // crop to the two bodies: project their midpoint (1 m up) through the game camera; a 2.6 m tall box around it
          const clip = await page.evaluate(([W, H]) => { try{
            const F = new Function('return fighters')(), cam = new Function('return camera')();
            const mx = (F[0].x + F[1].x)/2, mz = (F[0].z + F[1].z)/2;
            const p0 = new THREE.Vector3(mx, 1.0, mz).project(cam), p1 = new THREE.Vector3(mx, 2.3, mz).project(cam);
            const cx = (p0.x + 1)/2*W, cy = (1 - p0.y)/2*H, half = Math.max(90, Math.abs(p1.y - p0.y)/2*H*1.0);
            let w = Math.round(half*2*1.35), h = Math.round(half*2);
            let x = Math.round(cx - w/2), y = Math.round(cy - h/2);
            x = Math.max(0, Math.min(W - w, x)); y = Math.max(0, Math.min(H - h, y));
            return (w > 40 && h > 40) ? { x, y, width:Math.min(w, W), height:Math.min(h, H) } : null; }catch(e){ return null; } }, [VW, VH]);
          try{ await page.screenshot({ path:fp, timeout:8000, ...(clip && !has('full') ? { clip } : {}) }); frames.push(fp); }catch(e){}
        }
        k++;
        if (st && st.nlog > fx.n0 && !st.sim){ // the lift ended (botch, or delivered) — 3 more frames of the aftermath
          if (!series.__tail) series.__tail = k + 3; if (k >= series.__tail) break; }
        if (!S.hold && st && st.sim && st.sim.reached && !series.__del){ series.__del = true; series.__tail = k + 4; }
        if (series.__tail && k >= series.__tail) break;
        await sleep(NO_SHOTS ? 2000 : EVERY);
      }
      await page.evaluate(() => { try{ new Function('return TUNE')().timeScale = 1; }catch(e){} });
      const log = await Gx(page, `window.BANNON_LIFTPHYS.log.slice(${fx.n0})`);
      const ser = series.filter(x => x && x.ms != null);
      report.scenarios[id] = { fixture:S, read:fx, lockup:lock, log, series:ser, frames };
      if (frames.length) { try{ execFileSync('python3', [path.join(__dirname, 'lift_strip.py'), path.join(OUTD, id + '_strip.png'), id, JSON.stringify(ser.map(x => x.sim ? ('h ' + x.sim.h.toFixed(2) + '  L ' + x.sim.L.toFixed(2) + '  teeter ' + x.sim.teeter.toFixed(2)) : (x.vrag ? 'released / ragdoll' : (x.g ? 'stage ' + x.gs : x.state)))), ...frames]); }catch(e){ console.log('[lift_truth] strip failed', String(e).slice(0,160)); } }
      console.log('[lift_truth]', id, JSON.stringify(log).slice(0, 400));
      // a struggled/clean lift still in the hold: deliver it (J) so the next scenario starts clean.
      // The delivery takes ~0.3-1 s of GAME time (~1-3 min wall at sandbox speed), so poll for
      // the log to grow instead of a fixed sleep — a 2.5 s sleep reads the log before the throw.
      // NEVER re-press blind: a second J after the first one delivered fires a JAB (grappling is
      // false by then), which yanks the fighter out of 'deliver' mid-throw — the exertion effort
      // ends 'interrupted' and the throw never lands (observed 2026-11-20 in exertion batch 1:
      // lift_crash + carry2, hpDelta 0). Retry ONLY when a fresh read PROVES the fighter is still
      // holding (grappling, stage 2/3) — i.e. the J was ignored (_liftMinT still counting) or missed.
      for (let dt2 = 0; dt2 < 3; dt2++){
        await holdTap('j', 1000);
        if (await waitFor(async () => { const n = await Gx(page, 'window.BANNON_LIFTPHYS.log.length'); return (typeof n === 'number' && n > fx.n0); }, 180000)) break;
        const st2 = await Gx(page, '(function(){var a=fighters[0];return {gs:a.grappleStage,g:!!a.grappling,state:a.state}})()');
        if (!(st2 && !st2.__err && st2.g && (st2.gs === 2 || st2.gs === 3))) break;
      }
      // a lift still in the hold is only logged when it ends (here: the delivery) — pick that entry up too
      if (!report.scenarios[id].log || !report.scenarios[id].log.length){
        report.scenarios[id].log = await Gx(page, `window.BANNON_LIFTPHYS.log.slice(${fx.n0})`);
        console.log('[lift_truth]', id, '(after delivery)', JSON.stringify(report.scenarios[id].log).slice(0, 400));
      }
    }
    report.lastLog = await Gx(page, 'window.BANNON_LIFTPHYS.log'); report.stats = await Gx(page, 'window.BANNON_LIFTPHYS.stats'); report.gates = await Gx(page, 'window.BANNON_LIFTPHYS.gates');
  }catch(e){ report.fatal = String(e && e.message || e); }
  report.console = consoleLift.slice(0, 40);
  fs.writeFileSync(path.join(OUTD, 'lift_truth.json'), JSON.stringify(report, null, 1));
  console.log('[lift_truth] wrote', path.join(OUTD, 'lift_truth.json'), 'errors', errors.length, 'remote', JSON.stringify(remoteStats));
  await browser.close(); srv.close();
  if (REMOTE && !has('keep-cache')) try{ fs.rmSync(CACHE, { recursive:true, force:true }); }catch(e){}
  process.exit(report.fatal ? 1 : 0);
})();
