#!/usr/bin/env node
// probe_letters7.cjs — is sub00 UN-HIDDEN after the reskin, or rendering despite
// visible=false? (1) polls the entrance 0000_sub00 visible flag every 500ms for 15s
// after reskin done; (2) force re-hides it + sets material.visible=false and shoots;
// (3) REMOVES it from its parent entirely and shoots — if the letters vanish only
// at step 3, sub00 was rendering despite visible=false; if they persist, they are
// definitively not sub00.
//   node tools/harness/probe_letters7.cjs <outDir>
const path = require('path'); const fs = require('fs');
const H = require('./harness_lib.cjs');
const { sleep, serve } = H;
const { chromium } = require(process.env.PW || 'playwright');
const outDir = process.argv[2] || 'probe_letters7';
fs.mkdirSync(outDir, { recursive: true });
const G = (page, e, timeoutMs) => { const t = timeoutMs || 60000; return Promise.race([
  page.evaluate(x => { try { return new Function('return (' + x + ')')(); } catch (er) { return { __err: String(er) }; } }, e).catch(e => ({ __err: String(e) })),
  sleep(t).then(() => ({ __err: 'evaluate timeout ' + (t / 1000) + 's' }))
]); };
const SUB00_SRC = `(function(){
  var ag = new Function('return arenaGroup')();
  var found = [];
  ag.traverse(function(o){
    if ((o.isMesh || o.isSkinnedMesh) && o.name === '0000_sub00_yPBR'){
      var m = o.material; var mm = Array.isArray(m) ? m[0] : m;
      var src = '';
      try { src = (mm.map && mm.map.image && mm.map.image.src) || ''; } catch(e){}
      if (src.indexOf('ent_letters.png') >= 0) found.push({ visible: o.visible, matVisible: mm.visible, parent: o.parent ? o.parent.name : null });
    }
  });
  return found;
})()`;
(async () => {
  const port = +(process.env.PORT || 8951);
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
    window.__CAM = [0, 5.2, 9.5, 0, 2.2, -8];
  });
  await page.evaluate(() => { window.CURRENT_ENV = 'ARENA'; new Function('arenaIdx=0')(); window.setArenaPreset('AWE_2K'); });
  let st = null;
  for (let i = 0; i < 24 && !dead; i++){
    st = await G(page, 'window.BANNON_ARENAS_2K26?window.BANNON_ARENAS_2K26.status():null', 120000);
    console.log('[wait] reskin:', st && st.reskinState, JSON.stringify(st && st.reskinCount));
    if (st && st.reskinState === 'done') break;
    await sleep(5000);
  }
  await sleep(2000);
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
  // (1) poll sub00.visible for 15s
  console.log('[poll] sub00 visible over 15s:');
  for (let i = 0; i < 30 && !dead; i++){
    const v = await G(page, SUB00_SRC, 30000);
    console.log('  t+' + (i * 0.5).toFixed(1) + 's:', JSON.stringify(v));
    await sleep(500);
  }
  await snap('p7_a_baseline');
  // (2) force re-hide + material.visible=false
  await page.evaluate(() => {
    var ag = new Function('return arenaGroup')();
    ag.traverse(function(o){
      if ((o.isMesh || o.isSkinnedMesh) && o.name === '0000_sub00_yPBR'){
        var m = o.material; var mm = Array.isArray(m) ? m[0] : m;
        var src = '';
        try { src = (mm.map && mm.map.image && mm.map.image.src) || ''; } catch(e){}
        if (src.indexOf('ent_letters.png') >= 0){ o.visible = false; mm.visible = false; }
      }
    });
  });
  console.log('[rehide] sub00 visible+material forced false:', JSON.stringify(await G(page, SUB00_SRC, 30000)));
  await snap('p7_b_rehidden');
  // (3) REMOVE sub00 from its parent entirely
  const removed = await page.evaluate(() => {
    var ag = new Function('return arenaGroup')();
    var n = 0;
    var targets = [];
    ag.traverse(function(o){
      if ((o.isMesh || o.isSkinnedMesh) && o.name === '0000_sub00_yPBR'){
        var m = o.material; var mm = Array.isArray(m) ? m[0] : m;
        var src = '';
        try { src = (mm.map && mm.map.image && mm.map.image.src) || ''; } catch(e){}
        if (src.indexOf('ent_letters.png') >= 0) targets.push(o);
      }
    });
    targets.forEach(function(o){ if (o.parent) { o.parent.remove(o); n++; } });
    window.__removedSub00 = targets;
    return n;
  });
  console.log('[remove] sub00 removed from parent:', removed);
  await snap('p7_c_removed');
  try{ await ctx.close(); await browser.close(); }catch(e){}
  srv.close();
  console.log('probe7 done'); process.exit(0);
})().catch(e => { console.error('FATAL', e); process.exit(1); });
