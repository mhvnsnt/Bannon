// probe_raw.cjs — minimal probe: load Bannon, switch to RAW_2K, report state.
// No screenshots (lightweight). Run from the stage dir:
//   PW=/home/hatch/workspace/.pw-tmp/node_modules/playwright node tools/harness/probe_raw.cjs
const path = require('path');
const H = require('./harness_lib.cjs');
const { sleep, serve } = H;
const { chromium } = require(process.env.PW || 'playwright');
(async () => {
  const port = +(process.env.PORT || 8943);
  const srv = await serve(port);
  const browser = await chromium.launch({ headless: true,
    executablePath: process.env.CHROME_PATH || '/home/hatch/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome',
    args: ['--use-angle=swiftshader', '--enable-unsafe-swiftshader', '--ignore-gpu-blocklist', '--no-sandbox', '--autoplay-policy=no-user-gesture-required', '--disable-dev-shm-usage'] });
  const ctx = await browser.newContext({ viewport: { width: 1280, height: 720 } });
  const page = await ctx.newPage();
  const errs = [];
  page.on('pageerror', e => errs.push('pageerror: ' + String(e.message).split('\n')[0].slice(0, 200)));
  page.on('console', m => { const t = m.text(); if (/ARENA_2K|ERROR|Failed|failed/i.test(t)) errs.push('console.' + m.type() + ': ' + t.slice(0, 200)); });
  const G = (e) => page.evaluate(x => { try { return new Function('return (' + x + ')')(); } catch (er) { return { __err: String(er) }; } }, e).catch(e => ({ __err: String(e) }));
  await page.goto(`http://127.0.0.1:${port}/BANNON_v150.html`, { waitUntil: 'commit', timeout: 120000 });
  const end = Date.now() + 240000;
  while (Date.now() < end){ if ((await G('typeof gameState!=="undefined"?gameState:null')) === 'menu') break; await sleep(1000); }
  console.log('[probe] gameState:', await G('typeof gameState!=="undefined"?gameState:null'));
  // WAIT FOR THE BRICK (see capture_2k_arenas.cjs): gameState hits 'menu' before
  // the appended brick script executes. Poll up to 600 s.
  const bend = Date.now() + 600000;
  let brick = 'undefined';
  while (Date.now() < bend){ brick = await G('typeof window.BANNON_ARENA_2K'); if (brick !== 'undefined') break; await sleep(5000); }
  console.log('[probe] brick:', brick, 'after', Math.round((600000 - (bend - Date.now())) / 1000) + 's');
  console.log('[probe] presets:', await G('window.BANNON_ARENA_2K?Object.keys(window.BANNON_ARENA_2K.PRESETS):null'));
  await page.evaluate(() => { window.MATCH_SETUP = { p1Name:'STICK_UP', p2Name:'GOLEM', p1Control:'YOU', p2Control:'YOU' }; new Function('return startFight')()(); });
  for (let i = 0; i < 40; i++){ const b = await G('(function(){ var P = window.BANNON_PHASE; if (!P) return true; if (!P.officialMatch()) P.ringBell(); return P.officialMatch(); })()'); if (b === true) break; await sleep(500); }
  await sleep(2000);
  console.log('[probe] before switch ARENA_PRESET:', await G('window.ARENA_PRESET'));
  await page.evaluate(() => { window.CURRENT_ENV = 'ARENA'; new Function('arenaIdx=0')(); window.setArenaPreset('RAW_2K'); });
  for (let i = 0; i < 24; i++){
    const s = await G('window.BANNON_ARENA_2K?window.BANNON_ARENA_2K.status():null');
    console.log('[probe] t+' + (i*5) + 's ARENA_PRESET=' + (await G('window.ARENA_PRESET')) + ' status=' + JSON.stringify(s));
    if (s && s.ready) break;
    await sleep(5000);
  }
  console.log('[probe] errors:', JSON.stringify(errs.slice(0, 20), null, 1));
  await ctx.close(); await browser.close(); srv.close();
  console.log('[probe] done'); process.exit(0);
})().catch(e => { console.error('FATAL', e); process.exit(1); });
