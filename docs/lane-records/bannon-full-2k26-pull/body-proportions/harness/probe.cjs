// Probe: boot local deploy -> play() -> watch gameState/fighters every 2s.
// Diagnoses why the match never leaves menu on the minimal local deploy.
const { chromium } = require('playwright');
const fs = require('fs');
const OUT = __dirname + '/../probe.log';
function log(s){ const line = '[' + ((Date.now()-T0)/1000).toFixed(1) + 's] ' + s; console.log(line); fs.appendFileSync(OUT, line + '\n'); }
const T0 = Date.now();
const sleep = ms => new Promise(r => setTimeout(r, ms));
(async () => {
  const browser = await chromium.launch({ executablePath: process.env.BANNON_CHROMIUM,
    args: ['--use-gl=angle', '--use-angle=swiftshader', '--no-sandbox',
           '--autoplay-policy=no-user-gesture-required',
           '--disable-dev-shm-usage', '--js-flags=--max-old-space-size=2048'] });
  const page = await browser.newPage({ viewport: { width: 1280, height: 720 } });
  page.on('console', m => { const t = m.text().slice(0, 300); if (/error|Error|FAIL|fail|gate|GATE|menu|Menu|fight|FIGHT|model|Model|entrance|Entrance/i.test(t)) log('CONSOLE[' + m.type() + ']: ' + t); });
  page.on('pageerror', e => log('PAGEERROR: ' + String(e.message).slice(0, 300)));
  page.on('requestfailed', r => log('REQFAIL: ' + r.url().slice(0, 140) + ' :: ' + (r.failure()||{}).errorText));
  await page.goto('http://127.0.0.1:8000/bannon-v3/BANNON_v150.html', { waitUntil: 'commit', timeout: 120000 });
  log('page loaded');
  // wait for menu + engine ready
  let ready = false;
  for (let i = 0; i < 150; i++){
    const r = await page.evaluate(() => { try{
      const menu = document.getElementById('mainMenu');
      const menuVis = menu && !menu.classList.contains('hidden');
      const sc = typeof window.BANNON_SHOWCASE_MATCH !== 'undefined';
      const fg = (new Function('try{ return typeof fighters!=="undefined" && fighters.length; }catch(e){ return -1; }'))();
      return { menuVis, sc, fg };
    }catch(e){ return { err: String(e.message) }; } }).catch(() => ({}));
    if (r.menuVis && r.sc){ ready = true; log('MENU+SHOWCASE ready fg=' + r.fg); break; }
    if (i % 10 === 0) log('boot poll ' + i + ': ' + JSON.stringify(r));
    await sleep(2000);
  }
  if (!ready){ log('BOOT TIMEOUT'); await browser.close(); return; }
  await sleep(3000);
  const pf = await page.evaluate(() => { try{ return window.BANNON_SHOWCASE_MATCH.preflight(); }catch(e){ return { err: String(e.message) }; } });
  log('preflight: ' + JSON.stringify(pf).slice(0, 600));
  // HARNESS FIX (gate root cause): the match-start gate waits on the CURRENT
  // fighters (the menu preview pair BANNON/VIPER), whose GLBs come from
  // raw.githubusercontent.com and can never load in this sandbox — so the gate
  // parks on the load-failure UI awaiting a human click and the match never
  // starts. Clearing fighters first takes the gate's real no-fighters path:
  // it builds the pair in preview mode WITH MATCH_SETUP set (TOXIN/LOCOMOTIVE,
  // local GLBs) and proceeds.
  const cleared = await page.evaluate(() => { try{ (new Function('fighters=[]; return true;'))(); return 'cleared'; }catch(e){ return 'ERR:' + e.message; } });
  log('fighters cleared: ' + cleared);
  const pr = await page.evaluate(() => { try{ return window.BANNON_SHOWCASE_MATCH.play({ demo: true }); }catch(e){ return { err: String(e.message) }; } });
  log('play: ' + JSON.stringify(pr).slice(0, 800));
  // watch for 150s
  for (let i = 0; i < 75; i++){
    const st = await page.evaluate(() => { try{
      const F = (new Function('try{ return typeof fighters!=="undefined"?fighters:[]; }catch(e){ return []; }'))();
      const gs = (new Function('try{ return typeof gameState!=="undefined"?gameState:null; }catch(e){ return "err"; }'))();
      const M = window.BANNON_SHOWCASE_MATCH.status();
      const f0 = F[0] || {}, f1 = F[1] || {};
      return { gs, active: M.active, n: F.length,
        p1: { model: !!f0.model, fail: !!f0._modelFailed, req: !!f0._charModelRequested, name: (f0.opts||{}).name, state: f0.state },
        p2: { model: !!f1.model, fail: !!f1._modelFailed, req: !!f1._charModelRequested, name: (f1.opts||{}).name, state: f1.state },
        log: (M.log || []).slice(-3) };
    }catch(e){ return { err: String(e.message).slice(0,120) }; } }).catch(() => ({ err: 'eval-fail' }));
    log('watch ' + i + ': ' + JSON.stringify(st));
    await sleep(2000);
  }
  await browser.close();
  log('probe done');
})().catch(e => { log('FATAL: ' + e.message); process.exit(1); });
