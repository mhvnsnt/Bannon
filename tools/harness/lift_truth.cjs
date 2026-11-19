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
  botch:    { mA:100, mV:100, stam:0.4, mf:0.20, vPoise: 0, vStam:0.5, hold:true },   // a limp man (poise 0): no resistance, the lifter is simply gassed
  // a fully fresh man fighting the hold (poise 100, full tank -> resistance 0.6), held up without delivering
  crash:    { mA:120, mV:118, stam:1.0, mf:0.00, vPoise:100, vStam:1.0, hold:true },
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
  const browser = await chromium.launch({ executablePath: arg('chrome', '/opt/pw-browsers/chromium-1194/chrome-linux/chrome'),
    args:['--use-gl=angle','--use-angle=swiftshader','--enable-unsafe-swiftshader','--no-sandbox','--no-proxy-server','--proxy-bypass-list=<-loopback>'] });
  const page = await browser.newPage({ viewport:{ width:960, height:540 } });
  const errors = []; page.on('pageerror', e => errors.push(String(e.message).split('\n')[0].slice(0,160)));
  const consoleLift = []; page.on('console', m => { const t = m.text(); if (/LIFTPHYS|BOTCH|liftphys/i.test(t)) consoleLift.push(t.slice(0,200)); });
  const report = { when:new Date().toISOString(), head:HEAD, scenarios:{}, errors };
  const waitFor = async (pred, ms) => { const end = Date.now() + ms; while (Date.now() < end){ try{ if (await pred()) return true; }catch(e){} await sleep(250); } return false; };
  try{
    await page.goto(`http://127.0.0.1:${port}/BANNON_v150.html`, { waitUntil:'commit', timeout:120000 });
    report.menu = await waitFor(async () => (await Gx(page, 'typeof gameState!=="undefined"?gameState:null')) === 'menu', 240000);
    report.liftphys = await Gx(page, '!!(window.BANNON_LIFTPHYS&&window.BANNON_LIFTPHYS.enabled)');
    report.start = await page.evaluate(() => { window.MATCH_SETUP = { p1Name:'STICK_UP', p2Name:'GOLEM', p1Control:'YOU', p2Control:'YOU' }; try{ new Function('return startFight')()(); return 'ok'; }catch(e){ return String(e).slice(0,160); } });
    report.fight = await waitFor(async () => (await Gx(page, 'typeof gameState!=="undefined"?gameState:null')) === 'fight', 120000);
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
        await tap(page, 'g', 60);
        const end = Date.now() + 6000;
        while (Date.now() < end){ lock = await Gx(page, '({gs:fighters[0].grappleStage, g:!!fighters[0].grappling, st:fighters[0].state, t:+fighters[0].stateTime.toFixed(2)})'); if (lock && lock.g && lock.gs === 1 && lock.t > 0.25) break; await sleep(200); }
      }
      await key(page, 'w', true); await tap(page, 'j', 60); await key(page, 'w', false);
      // frame strip while the hoist is live
      const frames = [], series = [];
      // slow the game clock for the capture (the engine's own TUNE.timeScale) so a software-rendered screenshot
      // every frame step still samples the hoist finely; numbers come from the model log, not from the clock
      await page.evaluate(ts => { try{ new Function('return TUNE')().timeScale = ts; }catch(e){} }, TS);
      let k = 0;
      while (k < (S.hold ? 90 : 40)){
        const st = await Gx(page, '(function(){var a=fighters[0],L=window.BANNON_LIFTPHYS,s=a._liftSim;return {gs:a.grappleStage,g:!!a.grappling,state:a.state,rag:!!a.ragdoll,vrag:!!fighters[1].ragdoll,stam:Math.round(a.stamina),sim:s?{h:+s.h.toFixed(3),L:+s.L.toFixed(3),teeter:+s.teeter.toFixed(3),thN:+(s.thN||0).toFixed(2),phN:+(s.phN||0).toFixed(2),reached:!!s.reached}:null,nlog:L.log.length}})()');
        series.push(Object.assign({ ms:k * EVERY }, st));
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
          return (w > 40 && h > 40) ? { x, y, width:Math.min(w, W), height:Math.min(h, H) } : null; }catch(e){ return null; } }, [960, 540]);
        try{ await page.screenshot({ path:fp, timeout:8000, ...(clip && !has('full') ? { clip } : {}) }); frames.push(fp); }catch(e){}
        k++;
        if (st && st.nlog > fx.n0 && !st.sim){ // the lift ended (botch, or delivered) — 3 more frames of the aftermath
          if (!series.__tail) series.__tail = k + 3; if (k >= series.__tail) break; }
        if (!S.hold && st && st.sim && st.sim.reached && !series.__del){ series.__del = true; series.__tail = k + 4; }
        if (series.__tail && k >= series.__tail) break;
        await sleep(EVERY);
      }
      await page.evaluate(() => { try{ new Function('return TUNE')().timeScale = 1; }catch(e){} });
      const log = await Gx(page, `window.BANNON_LIFTPHYS.log.slice(${fx.n0})`);
      const ser = series.filter(x => x && x.ms != null);
      report.scenarios[id] = { fixture:S, read:fx, lockup:lock, log, series:ser, frames };
      try{ execFileSync('python3', [path.join(__dirname, 'lift_strip.py'), path.join(OUTD, id + '_strip.png'), id, JSON.stringify(ser.map(x => x.sim ? ('h ' + x.sim.h.toFixed(2) + '  L ' + x.sim.L.toFixed(2) + '  teeter ' + x.sim.teeter.toFixed(2)) : (x.vrag ? 'released / ragdoll' : (x.g ? 'stage ' + x.gs : x.state)))), ...frames]); }catch(e){ console.log('[lift_truth] strip failed', String(e).slice(0,160)); }
      console.log('[lift_truth]', id, JSON.stringify(log).slice(0, 400));
      // a struggled/clean lift still in the hold: deliver it (J) so the next scenario starts clean
      await tap(page, 'j', 60); await sleep(2500);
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
