// input_diag.cjs — isolate why the probe's G press never locks up (probe 9, 2026-11-20).
// Tests, in order: (a) is the playerAttack wrapper installed? (b) does the synthetic keydown
// reach the handler? (c) does real CDP keyboard input work? (d) does a DIRECT playerAttack('grab')
// call lock up (bypassing the key path entirely)?
const { chromium } = require('playwright');
const http = require('http'), fs = require('fs'), path = require('path');
const ROOT = '/home/hatch/workspace/bannon-upgrade-exertion-a';
const FALLBACK_ROOT = process.env.BANNON_ASSET_ROOT || '/home/hatch/workspace/bannon-upgrade';
const sleep = ms => new Promise(r => setTimeout(r, ms));
const log = (...a) => console.log('[diag]', ...a);
(async () => {
  const srv = http.createServer((req, res) => {
    let p = decodeURIComponent(req.url.split('?')[0]);
    if (p === '/') p = '/BANNON_v150.html';
    let fp = path.join(ROOT, p);
    if ((!fs.existsSync(fp) || fs.statSync(fp).isDirectory()) && fs.existsSync(FALLBACK_ROOT)){
      const fb = path.join(FALLBACK_ROOT, p);
      if (fb.startsWith(FALLBACK_ROOT) && fs.existsSync(fb) && !fs.statSync(fb).isDirectory()) fp = fb;
    }
    fs.readFile(fp, (e, d) => { if (e){ res.writeHead(404); res.end(); } else { res.writeHead(200, {'Content-Type': p.endsWith('.html') ? 'text/html' : 'application/octet-stream'}); res.end(d); } });
  });
  const port = 8809 + Math.floor(Math.random()*20);
  await new Promise(r => srv.listen(port, () => r()));
  const browser = await chromium.launch({ executablePath: process.env.BANNON_CHROMIUM, args: ['--no-sandbox', '--disable-gpu', '--mute-audio'] });
  const page = await browser.newPage({ viewport: { width: 480, height: 270 } });
  page.setDefaultTimeout(120000);
  const Gx = (expr) => page.evaluate(e => { try{ return new Function('return (' + e + ')')(); }catch(err){ return { __err:String(err).slice(0,160) }; } }, expr).catch(e => ({ __err:String(e).slice(0,160) }));
  const waitFor = async (pred, ms) => { const end = Date.now() + ms; while (Date.now() < end){ try{ if (await pred()) return true; }catch(e){} await sleep(500); } return false; };
  await page.goto(`http://127.0.0.1:${port}/BANNON_v150.html`, { waitUntil:'commit', timeout:120000 });
  const menu = await waitFor(async () => (await Gx('typeof gameState!=="undefined"?gameState:null')) === 'menu', 300000);
  const ready = menu && await waitFor(async () => (await Gx('!!(window.BANNON_LIFTPHYS&&window.BANNON_EXERT)')) === true, 300000);
  log('menu=', menu, 'ready=', ready);
  if (!ready){ await browser.close(); srv.close(); process.exit(2); }
  const r = await page.evaluate(() => { window.MATCH_SETUP = { p1Name:'STICK_UP', p2Name:'GOLEM', p1Control:'YOU', p2Control:'YOU' }; try{ new Function('return startFight')()(); return 'ok'; }catch(e){ return String(e).slice(0,160); } });
  log('startFight:', r);
  await waitFor(async () => (await Gx('typeof gameState!=="undefined"?gameState:null')) === 'fight', 300000);
  await Gx('(function(){ try{ window.__SEQ_SKIP_ALL = true; }catch(e){} try{ if (window.BANNON_WALKOUT && window.BANNON_WALKOUT.skip) window.BANNON_WALKOUT.skip(); }catch(e){} return true; })()');
  await waitFor(async () => (await Gx('!(window.BANNON_WALKOUT && window.BANNON_WALKOUT.active && window.BANNON_WALKOUT.active()) && !fighters[0]._entering && !fighters[1]._entering')) === true, 60000);
  await sleep(4000);
  let bell = false;
  for (let i = 0; i < 40 && bell !== true; i++){
    bell = await Gx('(function(){ var P = window.BANNON_PHASE; if (!P) return "no BANNON_PHASE"; if (!P.officialMatch()) P.ringBell(); return P.officialMatch(); })()');
    if (bell !== true) await sleep(500);
  }
  log('bell=', bell);
  // Instrument: count playerAttack calls + keydown handler fires.
  await page.evaluate(() => {
    window.__diag = { paCalls: [], keydowns: [] };
    window.addEventListener('keydown', e => { try{ window.__diag.keydowns.push({ key:e.key, code:e.code, gs: (typeof gameState!=='undefined'?gameState:null) }); }catch(_){} }, true);
    const _pa = window.playerAttack;
    window.__diag.paIsFn = typeof _pa;
    window.playerAttack = function(kind){ window.__diag.paCalls.push(kind); return _pa.apply(this, arguments); };
  });
  log('instrumented, paIsFn=', await Gx('window.__diag.paIsFn'));
  const fx = await Gx(`(function(){ var a=fighters[0], v=fighters[1];
    try{ window.__SEQ_SKIP_ALL=true; if (window.BANNON_WALKOUT && window.BANNON_WALKOUT.skip) window.BANNON_WALKOUT.skip(); }catch(e){}
    a.resetForRound && a.resetForRound(-0.42); v.resetForRound && v.resetForRound(0.42);
    a.x=-0.42; v.x=0.42; a.z=0; v.z=0;
    a.grappling = v.grappling = false; a.grappleStage = v.grappleStage = 0;
    a.grabTarget = v.grabTarget = null; a.grabbedBy = v.grabbedBy = null; a._liftSim = v._liftSim = null;
    return { ax:a.x, vx:v.x, astate:a.state, vstate:v.state };
  })()`);
  log('fixture:', JSON.stringify(fx));
  await sleep(1500);
  // (b) synthetic keydown, exactly like the harness/probe
  await page.evaluate(() => window.dispatchEvent(new KeyboardEvent('keydown', { key:'g', bubbles:true })));
  await sleep(2000);
  await page.evaluate(() => window.dispatchEvent(new KeyboardEvent('keyup', { key:'g', bubbles:true })));
  log('after synthetic G: diag=', JSON.stringify(await Gx('window.__diag')), ' state=', JSON.stringify(await Gx('({g:!!fighters[0].grappling, gs:fighters[0].grappleStage, state:fighters[0].state})')));
  // (c) real CDP keyboard input
  await page.keyboard.press('KeyG');
  await sleep(2000);
  log('after CDP KeyG: diag=', JSON.stringify(await Gx('window.__diag')), ' state=', JSON.stringify(await Gx('({g:!!fighters[0].grappling, gs:fighters[0].grappleStage, state:fighters[0].state})')));
  // (d) direct call
  const direct = await Gx('(function(){ try{ window.playerAttack("grab"); return "called"; }catch(e){ return "ERR:"+String(e).slice(0,160); } })()');
  await sleep(2000);
  log('direct playerAttack:', direct, ' diag=', JSON.stringify(await Gx('window.__diag')), ' state=', JSON.stringify(await Gx('({g:!!fighters[0].grappling, gs:fighters[0].grappleStage, state:fighters[0].state, dist:+Math.hypot(fighters[0].x-fighters[1].x, fighters[0].z-fighters[1].z).toFixed(2)})')));
  await browser.close(); srv.close(); process.exit(0);
})().catch(e => { console.error('FATAL', e); process.exit(1); });
