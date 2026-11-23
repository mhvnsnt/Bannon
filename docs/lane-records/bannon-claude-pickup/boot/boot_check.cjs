// boot_check.cjs — Phase 4 headless boot verification for muse/claude-pickup-integration.
// Minimal Playwright script modeled on the repo harness (tools/harness/play_and_record.cjs):
// same HTTP serve (file:// blocks clip fetches), same Chromium fallback (line 231),
// same button route (btnFight -> csStart -> gameState 'fight').
// Differences (per task spec): 600s menu wait (repo harness only waits 90s for the loader,
// too short for the 80,993-line engine), screenshots instead of video, full console capture.
// BANNON_CHROMIUM is deliberately NOT set — this run exercises the line-231 fallback.
const { chromium } = require('playwright');
const http = require('http');
const fs = require('fs');
const path = require('path');

const ROOT = '/home/hatch/workspace/bannon-claude-pickup/worktree';
const OUT = '/home/hatch/workspace/bannon-claude-pickup/boot';
const PORT = 8917;
const MIME = { '.html':'text/html','.js':'text/javascript','.mjs':'text/javascript','.json':'application/json',
  '.glb':'model/gltf-binary','.gltf':'model/gltf+json','.fbx':'application/octet-stream','.bin':'application/octet-stream',
  '.png':'image/png','.jpg':'image/jpeg','.jpeg':'image/jpeg','.webp':'image/webp','.ktx2':'image/ktx2',
  '.mp3':'audio/mpeg','.wav':'audio/wav','.ogg':'audio/ogg','.css':'text/css','.svg':'image/svg+xml','.txt':'text/plain' };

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

(async () => {
  const T0 = Date.now();
  const sec = () => +((Date.now() - T0)/1000).toFixed(1);
  const events = [];
  const log = m => { events.push({ t: sec(), what: m }); console.log(`[${sec()}s] ${m}`); };

  const consoleErrors = [], pageErrors = [], failedReqs = [], arenaLogs = [];
  const srv = await serve(PORT);

  // Chromium resolution — EXACTLY the line-231 fallback from play_and_record.cjs, env var unset.
  const envVar = process.env.BANNON_CHROMIUM;
  const fallbackPath = '/home/hatch/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome';
  const chromiumPath = envVar || (fs.existsSync(fallbackPath) ? fallbackPath : undefined);
  log(`BANNON_CHROMIUM=${envVar === undefined ? '(unset)' : envVar}`);
  log(`fallback file exists: ${fs.existsSync(fallbackPath)}`);
  log(`resolved chromiumPath: ${chromiumPath || '(playwright default)'}`);

  const browser = await chromium.launch({
    ...(chromiumPath ? { executablePath: chromiumPath } : {}),
    args: ['--use-gl=swiftshader', '--no-sandbox', '--no-proxy-server', '--proxy-bypass-list=<-loopback>',
           '--autoplay-policy=no-user-gesture-required']
  });
  log('browser launched, version: ' + browser.version());
  const ctx = await browser.newContext({ viewport: { width: 412, height: 915 }, deviceScaleFactor: 2, hasTouch: true });
  const page = await ctx.newPage();

  // Run 3b lesson: page.screenshot hung (30s default) on the saturated renderer and the
  // harness died before writing boot_raw.json. Screenshots must never be fatal, and the
  // JSON must be written incrementally. Local harness only — not repo code.
  const safeShot = async (name) => {
    try { await page.screenshot({ path: path.join(OUT, name), timeout: 180000, animations: 'disabled' }); log(name + ' screenshot saved'); return true; }
    catch (e) { log('SCREENSHOT FAILED (' + name + '): ' + String(e.message).split('\n')[0]); return false; }
  };

  page.on('console', m => {
    const txt = m.text().slice(0, 300);
    if (m.type() === 'error') consoleErrors.push({ t: sec(), msg: txt });
    if (/ARENA_2K/i.test(txt)) arenaLogs.push({ t: sec(), msg: txt });
  });
  page.on('pageerror', e => pageErrors.push({ t: sec(), msg: String(e.message).split('\n')[0].slice(0, 300), stack: String(e.stack || '').split('\n').slice(0,3).join(' | ').slice(0, 400) }));
  page.on('requestfailed', r => { if (failedReqs.length < 200) failedReqs.push({ t: sec(), url: r.url().slice(0, 200), err: (r.failure()||{}).errorText || '' }); });
  page.on('response', r => { if (r.status() >= 400 && failedReqs.length < 200) failedReqs.push({ t: sec(), url: r.url().slice(0, 200), err: 'HTTP ' + r.status() }); });

  // Run 3 note: goto timeout raised 180s -> 600s. With vendor scripts present the engine
  // actually runs its full init during parse; 180s was only enough when the engine died
  // early at the THREE guard (runs 1-2). This is the LOCAL harness, not repo code.
  await page.goto(`http://127.0.0.1:${PORT}/BANNON_v150.html`, { waitUntil: 'domcontentloaded', timeout: 600000 });
  log('domcontentloaded');

  // (b) loader gate — patient wait, up to 600s per task spec.
  const waitFor = async (pred, ms, what) => {
    const end = Date.now() + ms;
    while (Date.now() < end){ try { if (await pred()) return true; } catch(e){} await sleep(1000); }
    log('TIMEOUT waiting for ' + what); return false;
  };
  const loaderDone = await waitFor(async () => page.evaluate(() => {
    const el = document.getElementById('bootScreen') || document.getElementById('loadScreen') ||
               document.querySelector('.boot, #boot, #splash');
    const vis = el && el.offsetParent !== null;
    const txt = document.body ? document.body.innerText : '';
    return !vis && !/loading move clips|loading\s+\d+%/i.test(txt);
  }), 600000, 'the loader to finish');
  const menuTime = sec();
  log(loaderDone ? `LOADER GATE PASSED at ${menuTime}s` : `LOADER GATE FAILED (600s) at ${menuTime}s`);

  // (c) menu reachable? screenshot it.
  const menuState = await page.evaluate(() => {
    const btnFight = document.getElementById('btnFight');
    return {
      gameState: (() => { try { return new Function('return gameState')(); } catch(e) { return null; } })(),
      btnFightVisible: !!(btnFight && btnFight.offsetParent !== null),
      bodyTextHead: (document.body ? document.body.innerText : '').slice(0, 300),
      hasArena2K: typeof window.BANNON_ARENA_2K !== 'undefined',
      arena2KType: typeof window.BANNON_ARENA_2K,
      hasEntrance: typeof window.BANNON_2K26_ENTRANCE !== 'undefined',
      entranceKeys: (typeof window.BANNON_2K26_ENTRANCE === 'object' && window.BANNON_2K26_ENTRANCE)
        ? Object.keys(window.BANNON_2K26_ENTRANCE).slice(0, 12) : null,
    };
  }).catch(e => ({ evalError: String(e.message) }));
  log('menu state: ' + JSON.stringify(menuState));
  await safeShot('menu.png');

  // (d) fight route — only if the menu is actually up.
  let fightReached = false, fightersBound = null, arenaCount = null;

  // Interim JSON write — menu evidence must survive even if the fight route dies.
  const buildResult = () => ({
    head: '8d5526c8c11aaad12697c2e0884fd6351f0067ce',
    chromiumFallback: { envVarSet: envVar !== undefined, fallbackExists: fs.existsSync(fallbackPath), resolved: chromiumPath || null, browserVersion: browser.version() },
    loaderGatePassed: loaderDone,
    timeToMenuSec: loaderDone ? menuTime : null,
    menuState, fightReached, fightersBound, arenaCount,
    arenaBootLogs: arenaLogs,
    events,
    consoleErrors, consoleErrorCount: consoleErrors.length,
    pageErrors, pageErrorCount: pageErrors.length,
    failedRequests: failedReqs, failedRequestCount: failedReqs.length,
    totalSec: sec()
  });
  fs.writeFileSync(path.join(OUT, 'boot_raw.json'), JSON.stringify(buildResult(), null, 1));
  log('interim boot_raw.json written');
  if (menuState.btnFightVisible) {
    await page.evaluate(([a,b]) => { window.MATCH_SETUP = { p1Name:a, p2Name:b, p1Control:'YOU', p2Control:'CPU' }; }, ['BANNON','VIPER']);
    await page.evaluate(() => { const b = document.getElementById('btnFight'); if (b) b.click(); });
    log('clicked btnFight');
    const csOk = await waitFor(async () => page.evaluate(() => {
      const s = document.getElementById('csStart'); return !!(s && s.offsetParent !== null);
    }), 60000, 'the character select screen');
    log(csOk ? 'character select visible' : 'character select NOT reached');
    if (csOk) {
      await safeShot('charselect.png');
      await page.evaluate(() => { const s = document.getElementById('csStart'); if (s) s.click(); });
      log('clicked csStart');
      const gameState = () => page.evaluate(() => { try { return new Function('return gameState')(); } catch(e){ return null; } });
      fightReached = await waitFor(async () => (await gameState()) === 'fight', 60000, 'gameState fight (button route)');
      if (!fightReached) {
        log('button route did not start it — falling back to startFight()');
        await page.evaluate(() => { try { new Function('return startFight')()(); } catch(e){} });
        fightReached = await waitFor(async () => (await gameState()) === 'fight', 60000, 'startFight() to take');
      }
      log(fightReached ? 'FIGHT STATE REACHED' : 'NO MATCH STARTED');
      if (fightReached) {
        await sleep(3000);
        fightersBound = await page.evaluate(() => {
          try {
            const F = new Function('return typeof fighters!=="undefined"?fighters:null')();
            if (!F) return { fighters: null };
            return F.filter(Boolean).map(f => ({ name: f.name || f.id || '?', state: f.state,
              hasModel: !!f.model, modelUrl: f.modelUrl || (f.model && f.model.userData && f.model.userData.url) || null }));
          } catch(e) { return { evalError: String(e.message) }; }
        });
        log('fighters: ' + JSON.stringify(fightersBound));
        await safeShot('fight-0s.png');
      }
    }
  } else {
    log('btnFight not visible — NOT attempting the fight route');
  }

  // Final counts + duplicate-brick evidence.
  arenaCount = await page.evaluate(() => {
    try { return { arenaDefined: typeof window.BANNON_ARENA_2K !== 'undefined' }; } catch(e) { return { evalError: String(e.message) }; }
  });
  const result = buildResult();
  fs.writeFileSync(path.join(OUT, 'boot_raw.json'), JSON.stringify(result, null, 1));
  console.log('\n===== BOOT SUMMARY =====');
  console.log('loader gate : ' + (loaderDone ? 'PASSED' : 'FAILED') + ' at ' + menuTime + 's');
  console.log('menu btnFight visible : ' + menuState.btnFightVisible);
  console.log('fight reached : ' + fightReached);
  console.log('page errors : ' + pageErrors.length + '   console errors : ' + consoleErrors.length + '   failed requests : ' + failedReqs.length);
  console.log('ARENA_2K boot logs seen : ' + arenaLogs.length);
  await browser.close(); srv.close();
  process.exit(0);
})().catch(e => { console.error('HARNESS FATAL: ' + (e && e.stack || e)); process.exit(2); });
