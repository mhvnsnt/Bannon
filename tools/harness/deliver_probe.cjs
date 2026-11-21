// Probe: WHAT interrupts a delivery? Instruments grappleDeliver + playerAttack + _releaseSlam
// + __logErr, polls attacker state at high frequency through a deliver_fresh fixture.
// Answers: does a second grappleDeliver fire? does playerAttack fire mid-delivery? does _up throw?
// Usage: same env as the harness. Writes ~/workspace/deliver_probe.log + ~/workspace/deliver_probe.json
// (durable paths — /tmp is wiped by VM restarts; probe 11 died that way 2026-11-20).
const fs = require('fs');
const path = require('path');
const http = require('http');
const { chromium } = require('playwright');
const sleep = ms => new Promise(r => setTimeout(r, ms));
const ROOT = '/home/hatch/workspace/bannon-upgrade-exertion-a';
const LOG = '/home/hatch/workspace/deliver_probe.log';
function log(...a){ const s = '[' + new Date().toISOString().slice(11,19) + '] ' + a.join(' '); fs.appendFileSync(LOG, s + '\n'); console.log(s); }
(async () => {
  fs.writeFileSync(LOG, '');
const MIME = { '.html':'text/html','.js':'text/javascript','.json':'application/json','.glb':'model/gltf-binary',
  '.fbx':'application/octet-stream','.bin':'application/octet-stream','.png':'image/png','.jpg':'image/jpeg',
  '.jpeg':'image/jpeg','.webp':'image/webp','.mp3':'audio/mpeg','.wav':'audio/wav','.ogg':'audio/ogg',
  '.css':'text/css','.svg':'image/svg+xml','.gltf':'model/gltf+json' };
const FALLBACK_ROOT = process.env.BANNON_ASSET_ROOT || '/home/hatch/workspace/bannon-upgrade';
  const srv = http.createServer((req, res) => {
    let p = decodeURIComponent(req.url.split('?')[0]);
    if (p === '/') p = '/BANNON_v150.html';
    let fp = path.join(ROOT, p);
    // FALLBACK_ROOT (same as the harness): this workdir is a sparse checkout — the vendor assets
    // (three.min.js, GLTFLoader, ...) are not checked out here. Without the fallback the page 404s
    // them, THREE stays undefined, and the CDN document.write fallbacks stall the parser on network
    // requests that hang in the sandbox (probes 1-4, 2026-11-20: menu gate never resolved).
    if ((!fs.existsSync(fp) || fs.statSync(fp).isDirectory()) && fs.existsSync(FALLBACK_ROOT)){
      const fb = path.join(FALLBACK_ROOT, p);
      if (fb.startsWith(FALLBACK_ROOT) && fs.existsSync(fb) && !fs.statSync(fb).isDirectory()) fp = fb;
    }
    // MIME (same as the harness): .js MUST be text/javascript. The probe's server served it as
    // application/octet-stream, so the browser refused to execute three.min.js (strict MIME
    // checking), THREE stayed undefined, buildScene() threw, init() aborted before setupInput(),
    // and the keydown handler never existed — no key press (synthetic or real) could ever reach
    // playerAttack (probes 6-9 + input_diag, 2026-11-20: lockup always false, plog always 0, while
    // a DIRECT playerAttack('grab') call locked up fine).
    fs.readFile(fp, (e, d) => { if (e){ res.writeHead(404); res.end(); } else { res.writeHead(200, {'Content-Type': MIME[path.extname(p).toLowerCase()] || 'application/octet-stream'}); res.end(d); } });
  });
  await new Promise(r => srv.listen(0, '127.0.0.1', r));
  const port = srv.address().port;
  // Launch args identical to the harness: --disable-gpu kills WebGL in headless Chromium, so
  // buildScene() throws, init() aborts before setupInput(), and the keydown handler never exists
  // (probes 6-10, 2026-11-20: no key press ever reached playerAttack). The harness's ANGLE +
  // SwiftShader args give the page a working WebGL context. --no-proxy-server keeps the local
  // http server off the sandbox egress proxy.
  const browser = await chromium.launch({ executablePath: process.env.BANNON_CHROMIUM, args: ['--use-gl=angle','--use-angle=swiftshader','--enable-unsafe-swiftshader','--no-sandbox','--no-proxy-server','--proxy-bypass-list=<-loopback>'] });
  const page = await browser.newPage({ viewport: { width: 480, height: 270 } });
  // 120 s default timeout (was 30): under contention a script block can hold the main thread for
  // >30 s wall and a default-timeout evaluate NEVER lands (probe 3). NOTE: page.evaluate here
  // takes (fn, arg) ONLY — a 3rd {timeout} arg throws "Too many arguments" (probe 5);
  // setDefaultTimeout is the only knob. Do not re-add a 3rd arg.
  page.setDefaultTimeout(120000);
  const pageErrs = []; page.on('pageerror', e => pageErrs.push(String(e.message).split('\n')[0].slice(0,200)));
  const Gx = (expr) => page.evaluate(e => { try{ return new Function('return (' + e + ')')(); }catch(err){ return { __err:String(err).slice(0,160) }; } }, expr).catch(e => ({ __err:String(e).slice(0,160) }));
  const waitFor = async (pred, ms) => { const end = Date.now() + ms; while (Date.now() < end){ try{ if (await pred()) return true; }catch(e){} await sleep(500); } return false; };
  await page.goto(`http://127.0.0.1:${port}/BANNON_v150.html`, { waitUntil:'commit', timeout:120000 });
  log('goto done, waiting for menu');
  const menu = await waitFor(async () => (await Gx('typeof gameState!=="undefined"?gameState:null')) === 'menu', 1800000);
  if (!menu){ log('MENU GATE FAILED — page never loaded (load spike?). Exiting.'); await browser.close(); srv.close(); process.exit(2); }
  log('menu, waiting for EXERT');
  const ready = await waitFor(async () => (await Gx('!!(window.BANNON_LIFTPHYS&&window.BANNON_EXERT)')) === true, 1800000);
  if (!ready){ log('READY GATE FAILED — EXERT never live. Exiting.'); await browser.close(); srv.close(); process.exit(2); }
  log('ready, starting fight');
  let startOk = false;
  for (let a = 0; a < 3 && !startOk; a++){
    const r = await page.evaluate(() => { window.MATCH_SETUP = { p1Name:'STICK_UP', p2Name:'GOLEM', p1Control:'YOU', p2Control:'YOU' }; try{ new Function('return startFight')()(); return 'ok'; }catch(e){ return String(e).slice(0,160); } });
    log('startFight:', r); if (r === 'ok') startOk = true; else await sleep(5000);
  }
  if (!startOk){ log('START FAILED. Exiting.'); await browser.close(); srv.close(); process.exit(2); }
  await waitFor(async () => (await Gx('typeof gameState!=="undefined"?gameState:null')) === 'fight', 300000);
  await Gx('(function(){ try{ window.__SEQ_SKIP_ALL = true; }catch(e){} try{ if (window.BANNON_WALKOUT && window.BANNON_WALKOUT.skip) window.BANNON_WALKOUT.skip(); }catch(e){} return true; })()');
  await waitFor(async () => (await Gx('!(window.BANNON_WALKOUT && window.BANNON_WALKOUT.active && window.BANNON_WALKOUT.active()) && !fighters[0]._entering && !fighters[1]._entering')) === true, 60000);
  await sleep(4000);
  log('fight live, walkout skipped');
  // RING THE BELL (harness parity): playerAttack refuses while the phase model is not
  // combat-active — breakout('player grab') fails during the entrance, so the grab is silently
  // refused and the lockup never happens (probe 6, 2026-11-20: 3 lockup tries, all false).
  let bell = false;
  for (let i = 0; i < 40 && bell !== true; i++){
    bell = await Gx('(function(){ var P = window.BANNON_PHASE; if (!P) return "no BANNON_PHASE"; if (!P.officialMatch()) P.ringBell(); return P.officialMatch(); })()');
    if (bell !== true) await sleep(500);
  }
  log('bell=', bell);
  await page.evaluate(() => {
    window.__probeLog = [];
    const stamp = () => Math.round(performance.now());
    const snap = (f) => { try{ return { state:f.state, gs:f.grappleStage, g:!!f.grappling, st:+(f.stateTime||0).toFixed(3), sp:!!f._slamPending, slam:!!f._slam, gt:!!f.grabTarget, gb: f.grabTarget ? (f.grabTarget.grabbedBy===f) : null, eff: f._exertEffort ? f._exertEffort.kind + ':t' + f._exertEffort.t.toFixed(3) + ':p' + f._exertEffort.progress.toFixed(2) : null, stuck:+(f._stuckT||0).toFixed(3) }; }catch(e){ return {err:String(e)}; } };
    const _gd = Fighter.prototype.grappleDeliver;
    Fighter.prototype.grappleDeliver = function(type, aim){ window.__probeLog.push({ at:stamp(), call:'grappleDeliver', type, before:snap(this) }); const r = _gd.apply(this, arguments); window.__probeLog.push({ at:stamp(), call:'grappleDeliver:ret', type, after:snap(this) }); return r; };
    const _pa = window.playerAttack;
    window.playerAttack = function(kind){ const f = (typeof fighters!=='undefined' && fighters[0]) || null; window.__probeLog.push({ at:stamp(), call:'playerAttack', kind, before: f ? snap(f) : null }); const r = _pa.apply(this, arguments); window.__probeLog.push({ at:stamp(), call:'playerAttack:ret', kind, after: f ? snap(f) : null }); return r; };
    const _rs = Fighter.prototype._releaseSlam;
    Fighter.prototype._releaseSlam = function(){ window.__probeLog.push({ at:stamp(), call:'_releaseSlam', before:snap(this) }); const r = _rs.apply(this, arguments); window.__probeLog.push({ at:stamp(), call:'_releaseSlam:ret', after:snap(this) }); return r; };
    const _le = window.__logErr;
    window.__logErr = function(tag, e){ try{ window.__probeLog.push({ at:stamp(), call:'__logErr', tag, msg:String(e && e.message || e).slice(0,200) }); }catch(_){} if (_le) return _le.apply(this, arguments); };
    window.__probeSnap = snap;
  });
  log('instrumented');
  const fx = await Gx(`(function(){ var a=fighters[0], v=fighters[1];
    // ORDER MATTERS (probe 8, 2026-11-20): WALKOUT.skip() TELEPORTS both men to their homeSpots
    // (+/-1.5) — it must run BEFORE resetForRound, not after. The probe's fixture had it after,
    // so fighter 0 ended at -1.5 (dist 1.92, past the 1.6 grab range) and the grab never connected.
    // The harness has skip-first; this fixture now matches it.
    try{ window.__SEQ_SKIP_ALL=true; if (window.BANNON_WALKOUT && window.BANNON_WALKOUT.skip) window.BANNON_WALKOUT.skip(); }catch(e){}
    a.resetForRound && a.resetForRound(-0.42, 1); v.resetForRound && v.resetForRound(0.42, -1);
    a.x=-0.42; v.x=0.42; a.z=0; v.z=0;
    a.grappling = v.grappling = false; a.grappleStage = v.grappleStage = 0;
    a.grabTarget = v.grabTarget = null; a.grabbedBy = v.grabbedBy = null; a._liftSim = v._liftSim = null;
    a._exertEffort = v._exertEffort = null;
    try{ a._exert && (a._exert.MF=0, a._exert.MA=0, a._exert.MR=1); }catch(e){}
    a.stamina=440; v.stamina=440; a.hp=a.maxHp; v.hp=v.maxHp; a.poise=30; v.poise=30;
    // deliver_fresh masses (harness parity): without the strikeMass overrides STICK_UP (111)
    // lifts GOLEM (158) at L 1.118 and the lift STALLS — no delivery ever happens (probe 12,
    // 2026-11-20: llog stall/botch, the deliver J landed as a jab on an idle fighter). 100/100
    // is the harness's clean-lift fixture.
    a.strikeMass = function(){ return 100/88; }; v.strikeMass = function(){ return 100/88; };
    window.__LT_PIN = { v, poise:30, stam:440 };
    if (!window.__LT_PINLOOP){ window.__LT_PINLOOP = true; (function pin(){ requestAnimationFrame(pin); const P = window.__LT_PIN; if (!P) return; P.v.poise = P.poise; P.v.stamina = P.stam; })(); }
    return { n0: window.BANNON_LIFTPHYS.log.length, ne0: window.BANNON_EXERT.log.length };
  })()`);
  log('fixture:', JSON.stringify(fx));
  const key = (k, down) => page.evaluate(([k, d]) => window.dispatchEvent(new KeyboardEvent(d ? 'keydown' : 'keyup', { key:k, bubbles:true })), [k, down]);
  const holdTap = async (k, ms) => { await key(k, true); await sleep(ms || 1500); await key(k, false); };
  const readState = () => Gx('(function(){var a=fighters[0],v=fighters[1],L=window.BANNON_LIFTPHYS,E=window.BANNON_EXERT,s=a._liftSim,e=a._exertEffort;return {gs:a.grappleStage,g:!!a.grappling,state:a.state,stuck:+(a._stuckT||0).toFixed(3),st:+a.stateTime.toFixed(3),sp:!!a._slamPending,slam:!!a._slam,sim:s?{h:+s.h.toFixed(3),reached:!!s.reached}:null,eff:e?{kind:e.kind,t:+e.t.toFixed(3),progress:+e.progress.toFixed(3)}:null,nlog:L.log.length,nelog:E?E.log.length:0}})()');
  await sleep(1500);
  let locked = false;
  for (let t = 0; t < 3 && !locked; t++){
    await holdTap('g', 500);
    locked = await waitFor(async () => { const s = await readState(); return !!(s && s.g && s.gs === 1); }, 30000);
    const diag = await Gx('(function(){var a=fighters[0],v=fighters[1];return {state:a.state,gs:a.grappleStage,g:!!a.grappling,st:+a.stateTime.toFixed(3),ax:+a.x.toFixed(2),vx:+v.x.toFixed(2),dist:+Math.hypot(a.x-v.x,a.z-v.z).toFixed(2),facing:+a.facing.toFixed(2),dir:a.dir,combat:!!(window.BANNON_PHASE&&window.BANNON_PHASE.combatActive&&window.BANNON_PHASE.combatActive()),gstate:typeof gameState!=="undefined"?gameState:null,plog:(window.__probeLog||[]).length}})()');
    log('lockup try', t, 'locked=', locked, 'diag=', JSON.stringify(diag));
    const pl = await Gx('window.__probeLog.slice(-6)');
    log('probeLog tail:', JSON.stringify(pl));
  }
  await key('w', true);
  let simLive = false;
  for (let t = 0; t < 3 && !simLive; t++){
    await holdTap('j', 1500);
    simLive = await waitFor(async () => { const s = await readState(); return !!(s && s.sim); }, 60000);
    log('hoist try', t, 'sim=', simLive);
  }
  await key('w', false);
  const reached = await waitFor(async () => { const s = await readState(); return !!(s && s.sim && s.sim.reached); }, 300000);
  log('reached=', reached);
  await sleep(2000);
  log('>>> DELIVER: single J press');
  await holdTap('j', 1200);
  const samples = [];
  const pollEnd = Date.now() + 240000;
  const pollStart = Date.now();
  let lastState = null;
  while (Date.now() < pollEnd){
    const s = await readState();
    if (s && !s.__err){
      const key2 = s.state + '|' + s.gs + '|' + !!s.eff + '|' + s.nelog;
      if (key2 !== lastState){ samples.push({ wall: Math.round((Date.now() - pollStart)/1000), ...s }); lastState = key2; log('SAMPLE', JSON.stringify(s)); }
      if (s.nelog > fx.ne0 && !s.eff) { log('effort resolved, stopping poll'); break; }
    }
    await sleep(1000);
  }
  const probeLog = await Gx('window.__probeLog');
  const elog = await Gx(`window.BANNON_EXERT.log.slice(${fx.ne0})`);
  const llog = await Gx(`window.BANNON_LIFTPHYS.log.slice(${fx.n0})`);
  fs.writeFileSync('/home/hatch/workspace/deliver_probe.json', JSON.stringify({ samples, probeLog, elog, llog, pageErrs }, null, 1));
  log('PROBE DONE. elog:', JSON.stringify(elog), 'llog:', JSON.stringify(llog));
  log('probeLog entries:', Array.isArray(probeLog) ? probeLog.length : probeLog, 'pageErrs:', JSON.stringify(pageErrs));
  await browser.close(); srv.close();
  process.exit(0);
})().catch(e => { console.error('PROBE FATAL', e); process.exit(1); });
