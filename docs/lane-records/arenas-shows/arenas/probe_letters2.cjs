#!/usr/bin/env node
// probe_letters2.cjs — elimination round: which mesh renders the dark WRESTLEMANIA
// letters on WM presets when 0000_sub00 is hidden? Boots (NO fight start — saves the
// wrestler loads + memory), attaches AWE_2K, waits for reskin done, then takes a
// baseline shot and 5 cumulative hide-step shots. The step where the letters vanish
// names the mesh group. try/catch around every snap so one dead page doesn't lose
// the earlier shots.
//   node tools/harness/probe_letters2.cjs <outDir>
const path = require('path'); const fs = require('fs');
const H = require('./harness_lib.cjs');
const { sleep, serve } = H;
const { chromium } = require(process.env.PW || 'playwright');
const outDir = process.argv[2] || 'probe_letters2';
fs.mkdirSync(outDir, { recursive: true });
const G = (page, e, timeoutMs) => { const t = timeoutMs || 60000; return Promise.race([
  page.evaluate(x => { try { return new Function('return (' + x + ')')(); } catch (er) { return { __err: String(er) }; } }, e).catch(e => ({ __err: String(e) })),
  sleep(t).then(() => ({ __err: 'evaluate timeout ' + (t / 1000) + 's' }))
]); };
(async () => {
  const port = +(process.env.PORT || 8946);
  const srv = await serve(port);
  const browser = await chromium.launch({ headless: true,
    executablePath: process.env.CHROME_PATH || '/home/hatch/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome',
    args: ['--single-process', '--use-angle=swiftshader', '--enable-unsafe-swiftshader', '--ignore-gpu-blocklist', '--no-sandbox', '--autoplay-policy=no-user-gesture-required', '--disable-dev-shm-usage'] });
  const ctx = await browser.newContext({ viewport: { width: 1280, height: 720 } });
  const page = await ctx.newPage();
  let dead = false;
  page.on('crash', () => { console.log('[FATAL] page crashed'); dead = true; });
  page.on('close', () => { console.log('[page] closed'); dead = true; });
  await page.goto(`http://127.0.0.1:${port}/BANNON_v150.html`, { waitUntil: 'commit', timeout: 120000 });
  const end = Date.now() + 240000; while (Date.now() < end){ if ((await G(page, 'typeof gameState!=="undefined"?gameState:null')) === 'menu') break; await sleep(500); }
  const BRICK_WAIT_S = +(process.env.BRICK_WAIT_S || 2400);
  console.log('[boot] gameState menu; waiting for bricks (' + BRICK_WAIT_S + ' s max)');
  const bend = Date.now() + BRICK_WAIT_S * 1000; const bstart = Date.now(); let bb = null; let lastLog = 0;
  while (Date.now() < bend){
    if (dead) break;
    bb = await G(page, '({a26:typeof window.BANNON_ARENAS_2K26, a2k:typeof window.BANNON_ARENA_2K})');
    if (bb && bb.a26 === 'object') { console.log('[boot] bricks present:', JSON.stringify(bb)); break; }
    const el = Math.round((Date.now() - bstart) / 1000);
    if (el - lastLog >= 60){ console.log('[boot] waiting ' + el + 's'); lastLog = el; }
    await sleep(5000);
  }
  if (dead || !bb || bb.a26 !== 'object'){ console.log('[boot] FATAL: brick never loaded / page dead'); try{ await browser.close(); }catch(e){} srv.close(); process.exit(1); }
  await page.evaluate(() => {
    const st = document.createElement('style'); st.id = '__arenacap';
    st.textContent = 'body > *:not(#gameCanvas):not(canvas){visibility:hidden !important}';
    document.head.appendChild(st);
    const R = new Function('return renderer')();
    const o = R.render.bind(R);
    R.render = function(s, c){ const v = window.__CAM; if (v && c && c.isPerspectiveCamera){ c.position.set(v[0], v[1], v[2]); c.lookAt(v[3], v[4], v[5]); c.updateMatrixWorld(true); } return o(s, c); };
  });
  async function readback(file){
    const dataUrl = await page.evaluate(() => new Promise(res => {
      requestAnimationFrame(() => requestAnimationFrame(() => {
        try { const c = document.querySelector('canvas'); res(c ? c.toDataURL('image/jpeg', 0.85) : null); }
        catch (e) { res(null); }
      }));
    }));
    if (!dataUrl) return false;
    fs.writeFileSync(file, Buffer.from(dataUrl.split(',')[1], 'base64'));
    return fs.statSync(file).size > 10000;
  }
  async function snap(name){
    if (dead){ console.log('[shot]', name, 'SKIPPED (page dead)'); return false; }
    try {
      await page.evaluate(c => { window.__CAM = c; }, [0, 5.2, 9.5, 0, 2.2, -8]);
      await sleep(1500);
      const ok = await readback(path.join(outDir, name + '.jpg'));
      console.log('[shot]', name, 'ok=' + ok);
      return ok;
    } catch (e) { console.log('[shot]', name, 'FAILED', String(e.message || e).slice(0, 120)); return false; }
  }
  async function hideStep(label, fnSrc){
    if (dead){ console.log('[hide]', label, 'SKIPPED (page dead)'); return; }
    try {
      const n = await page.evaluate(new Function('return (' + fnSrc + ')()'));
      console.log('[hide]', label, 'hidden:', JSON.stringify(n));
    } catch (e) { console.log('[hide]', label, 'FAILED', String(e.message || e).slice(0, 120)); }
  }
  const HIDE = (names) => `(function(){ var ag = new Function('return arenaGroup')(); var n = 0; ag.traverse(function(o){ if ((o.isMesh || o.isSkinnedMesh) && ${JSON.stringify(names)}.indexOf(o.name) >= 0){ o.visible = false; n++; } }); return n; })`;
  const HIDE_SUBSTR = (sub) => `(function(){ var ag = new Function('return arenaGroup')(); var n = 0; ag.traverse(function(o){ if ((o.isMesh || o.isSkinnedMesh) && (o.name || '').indexOf(${JSON.stringify(sub)}) >= 0){ o.visible = false; n++; } }); return n; })`;
  await page.evaluate(() => { window.CURRENT_ENV = 'ARENA'; new Function('arenaIdx=0')(); window.setArenaPreset('AWE_2K'); });
  let st = null;
  for (let i = 0; i < 24 && !dead; i++){
    st = await G(page, 'window.BANNON_ARENAS_2K26?window.BANNON_ARENAS_2K26.status():null', 120000);
    console.log('[wait] reskin:', st && st.reskinState, JSON.stringify(st && st.reskinCount));
    if (st && st.reskinState === 'done') break;
    await sleep(5000);
  }
  await sleep(2000);
  await snap('p2_a_baseline');
  // 1. the 0006 frame below the panel
  await hideStep('0006 frame', HIDE(['0006_sub00_yPBR', '0006_sub01_yPBR']));
  await snap('p2_b_no0006');
  // 2. the 0022 panel lattice
  await hideStep('0022 panel', HIDE(['0022_sub00_yIllumination']));
  await snap('p2_c_nopanel');
  // 3. all yModelMovie screens
  await hideStep('all screens', HIDE_SUBSTR('yModelMovie'));
  await snap('p2_d_noscreens');
  // 4. the lettersDark pair (0000_sub01/02)
  await hideStep('lettersDark pair', HIDE(['0000_sub01_yPBR', '0000_sub02_yPBR']));
  await snap('p2_e_nolettersdark');
  // 5. stadium walls at the header
  await hideStep('stadium walls', HIDE(['0015_sub00_yPBR','0015_sub01_yPBR','0015_sub02_yPBR','0016_sub00_yPBR','0016_sub01_yPBR','0016_sub02_yPBR']));
  await snap('p2_f_nowalls');
  try{ await ctx.close(); await browser.close(); }catch(e){}
  srv.close();
  console.log('probe2 done'); process.exit(0);
})().catch(e => { console.error('FATAL', e); process.exit(1); });
