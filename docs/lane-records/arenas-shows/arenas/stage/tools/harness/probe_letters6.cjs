#!/usr/bin/env node
// probe_letters6.cjs — is there a SECOND scene, or are the letters on another LAYER?
// The raycast finds no visible mesh at the letters' pixels, yet they render. Checks:
// (1) how many distinct Scene objects the renderer draws per second (wrap R.render
// and log each call's scene identity + child count), (2) camera.layers.mask and any
// arenaGroup mesh with a non-default layers.mask, (3) renderer.info counts.
//   node tools/harness/probe_letters6.cjs <outDir>
const path = require('path'); const fs = require('fs');
const H = require('./harness_lib.cjs');
const { sleep, serve } = H;
const { chromium } = require(process.env.PW || 'playwright');
const outDir = process.argv[2] || 'probe_letters6';
fs.mkdirSync(outDir, { recursive: true });
const G = (page, e, timeoutMs) => { const t = timeoutMs || 60000; return Promise.race([
  page.evaluate(x => { try { return new Function('return (' + x + ')')(); } catch (er) { return { __err: String(er) }; } }, e).catch(e => ({ __err: String(e) })),
  sleep(t).then(() => ({ __err: 'evaluate timeout ' + (t / 1000) + 's' }))
]); };
(async () => {
  const port = +(process.env.PORT || 8950);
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
    window.__renderLog = [];
    R.render = function(s, c){ const v = window.__CAM; if (v && c && c.isPerspectiveCamera){ c.position.set(v[0], v[1], v[2]); c.lookAt(v[3], v[4], v[5]); c.updateMatrixWorld(true); }
      try { window.__renderLog.push({ sceneKids: s.children.length, sceneId: s.id, cam: (c && c.type) || '?' }); if (window.__renderLog.length > 200) window.__renderLog.splice(0, 100); } catch(e){}
      return o(s, c); };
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
  await sleep(3000);
  const info = await G(page, `(function(){
    var R = new Function('return renderer')();
    var camera = new Function('return camera')();
    var ag = new Function('return arenaGroup')();
    var scene = new Function('return scene')();
    var log = window.__renderLog || [];
    var sceneIds = {};
    log.forEach(function(e){ sceneIds[e.sceneId + ':' + e.sceneKids] = (sceneIds[e.sceneId + ':' + e.sceneKids] || 0) + 1; });
    var oddLayers = [];
    var totalMeshes = 0, visibleMeshes = 0;
    ag.traverse(function(o){
      if (!o.isMesh && !o.isSkinnedMesh) return;
      totalMeshes++;
      if (o.visible) visibleMeshes++;
      if (o.layers && o.layers.mask !== 1) oddLayers.push({ name: o.name, mask: o.layers.mask, visible: o.visible });
    });
    var sceneOdd = [];
    scene.traverse(function(o){
      if ((o.isMesh || o.isSkinnedMesh) && o.layers && o.layers.mask !== 1) sceneOdd.push({ name: o.name, mask: o.layers.mask, visible: o.visible });
    });
    return { renderCalls: log.length, sceneIds: sceneIds,
      cameraLayers: camera.layers.mask, cameraPos: camera.position.toArray().map(function(x){ return +x.toFixed(2); }),
      rendererInfo: { calls: R.info.render.calls, triangles: R.info.render.triangles },
      totalMeshes: totalMeshes, visibleMeshes: visibleMeshes,
      oddLayersArena: oddLayers.slice(0, 20), oddLayersScene: sceneOdd.slice(0, 20) };
  })()`, 120000);
  console.log('[info]', JSON.stringify(info, null, 1));
  fs.writeFileSync(path.join(outDir, 'info.json'), JSON.stringify(info, null, 1));
  try{ await ctx.close(); await browser.close(); }catch(e){}
  srv.close();
  console.log('probe6 done'); process.exit(0);
})().catch(e => { console.error('FATAL', e); process.exit(1); });
