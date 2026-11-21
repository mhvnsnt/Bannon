// probe_killswitch.cjs — verifies the BANNON_ARENA_2K kill switch + the
// bowl-transform contract, with NO screenshots (lightweight).
//   PW=/home/hatch/workspace/.pw-tmp/node_modules/playwright node tools/harness/probe_killswitch.cjs
// Checks: (1) brick loads; (2) RAW_2K attaches; (3) bowlObject +
// getBowlTransform() exist and agree with the attached group; (4) kill
// switch: setEnabled(false) + setArenaPreset('RAW_2K') falls back to BUC;
// (5) re-enable restores the 2K preset.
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
  const G = (e) => page.evaluate(x => { try { return new Function('return (' + x + ')')(); } catch (er) { return { __err: String(er) }; } }, e).catch(e => ({ __err: String(e) }));
  await page.goto(`http://127.0.0.1:${port}/BANNON_v150.html`, { waitUntil: 'commit', timeout: 120000 });
  const end = Date.now() + 240000;
  while (Date.now() < end){ if ((await G('typeof gameState!=="undefined"?gameState:null')) === 'menu') break; await sleep(1000); }
  console.log('[ks] gameState:', await G('typeof gameState!=="undefined"?gameState:null'));
  const bend = Date.now() + 1200000;
  let brick = 'undefined';
  while (Date.now() < bend){ brick = await G('typeof window.BANNON_ARENA_2K'); if (brick !== 'undefined') break; await sleep(5000); }
  console.log('[ks] brick:', brick);
  if (brick === 'undefined'){ console.log('[ks] FAIL-FAST brick never loaded'); await ctx.close(); await browser.close(); srv.close(); process.exit(2); }
  await page.evaluate(() => { window.MATCH_SETUP = { p1Name:'STICK_UP', p2Name:'GOLEM', p1Control:'YOU', p2Control:'YOU' }; new Function('return startFight')()(); });
  for (let i = 0; i < 40; i++){ const b = await G('(function(){ var P = window.BANNON_PHASE; if (!P) return true; if (!P.officialMatch()) P.ringBell(); return P.officialMatch(); })()'); if (b === true) break; await sleep(500); }
  await sleep(2000);
  await page.evaluate(() => { window.CURRENT_ENV = 'ARENA'; new Function('arenaIdx=0')(); window.setArenaPreset('RAW_2K'); });
  let st = null;
  for (let i = 0; i < 60; i++){ st = await G('window.BANNON_ARENA_2K?window.BANNON_ARENA_2K.status():null'); if (st && st.ready) break; await sleep(5000); }
  console.log('[ks] RAW_2K status:', JSON.stringify(st));
  console.log('[ks] bowlObject:', await G('(function(){ var A = window.BANNON_ARENA_2K; if (!A) return "no-brick"; var o = A.bowlObject; if (!o) return null; return { name: o.name, pos: [o.position.x, o.position.y, o.position.z], rotY: o.rotation.y }; })()'));
  console.log('[ks] getBowlTransform:', await G('(function(){ var A = window.BANNON_ARENA_2K; if (!A || typeof A.getBowlTransform !== "function") return "missing"; var m = A.getBowlTransform(); return m ? m.elements.slice(0, 16) : null; })()'));
  await page.evaluate(() => { window.BANNON_ARENA_2K.setEnabled(false); window.setArenaPreset('RAW_2K'); });
  await sleep(2000);
  console.log('[ks] kill-switch fallback:', await G('({preset:window.ARENA_PRESET, enabled:window.BANNON_ARENA_2K.isEnabled()})'));
  await page.evaluate(() => { window.BANNON_ARENA_2K.setEnabled(true); });
  await sleep(1000);
  console.log('[ks] re-enabled:', await G('({preset:window.ARENA_PRESET, enabled:window.BANNON_ARENA_2K.isEnabled()})'));
  console.log('[ks] errors:', JSON.stringify(errs.slice(0, 10)));
  await ctx.close(); await browser.close(); srv.close();
  console.log('[ks] done'); process.exit(0);
})().catch(e => { console.error('FATAL', e); process.exit(1); });
