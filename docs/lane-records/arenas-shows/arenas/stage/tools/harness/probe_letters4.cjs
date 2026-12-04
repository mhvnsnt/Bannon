#!/usr/bin/env node
// probe_letters4.cjs — RAYCAST diagnosis: which mesh is actually at the letters'
// pixels? Boots (no fight), attaches AWE_2K, waits for reskin done, then casts rays
// from the camera through points across the header letters band and logs every hit
// (mesh name, distance, visible, map filename), nearest first. Repeats with
// 0322_sub01 hidden (the white-letters state). This names the rendering mesh
// directly instead of by elimination.
//   node tools/harness/probe_letters4.cjs <outDir>
const path = require('path'); const fs = require('fs');
const H = require('./harness_lib.cjs');
const { sleep, serve } = H;
const { chromium } = require(process.env.PW || 'playwright');
const outDir = process.argv[2] || 'probe_letters4';
fs.mkdirSync(outDir, { recursive: true });
const G = (page, e, timeoutMs) => { const t = timeoutMs || 60000; return Promise.race([
  page.evaluate(x => { try { return new Function('return (' + x + ')')(); } catch (er) { return { __err: String(er) }; } }, e).catch(e => ({ __err: String(e) })),
  sleep(t).then(() => ({ __err: 'evaluate timeout ' + (t / 1000) + 's' }))
]); };
(async () => {
  const port = +(process.env.PORT || 8948);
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
  await sleep(2500);
  // raycast through the letters band (frame y ~135) and a panel-only point (y ~110)
  const RAYCAST_SRC = `(function(){
    var THREE = new Function('return THREE')();
    var camera = new Function('return camera')();
    var ag = new Function('return arenaGroup')();
    var rc = new THREE.Raycaster();
    var out = {};
    var pts = { L1:[300,135], C1:[640,135], R1:[980,135], L2:[450,150], R2:[830,150], PANEL:[640,105], SUN:[640,230] };
    for (var k in pts){
      var px = pts[k][0], py = pts[k][1];
      var ndc = new THREE.Vector2((px / 1280) * 2 - 1, -(py / 720) * 2 + 1);
      rc.setFromCamera(ndc, camera);
      var hits = rc.intersectObjects(ag.children, true).slice(0, 6).map(function(h){
        var m = h.object.material;
        var map = null;
        try { var mm = Array.isArray(m) ? m[0] : m; map = (mm.map && mm.map.image && mm.map.image.src) ? mm.map.image.src.split('/').pop().split('?')[0] : (mm.map ? '[canvas]' : null); } catch(e){}
        return { name: h.object.name, dist: +h.distance.toFixed(1), visible: h.object.visible, map: map,
          tag: (h.object.userData && h.object.userData._bannonReskin) || null };
      });
      out[k] = hits;
    }
    return out;
  })()`;
  const rays1 = await G(page, RAYCAST_SRC, 120000);
  console.log('[rays baseline]', JSON.stringify(rays1, null, 1));
  fs.writeFileSync(path.join(outDir, 'rays_baseline.json'), JSON.stringify(rays1, null, 1));
  // hide 0322_sub01 (white-letters state) and raycast again
  await page.evaluate(() => {
    var ag = new Function('return arenaGroup')();
    ag.traverse(function(o){ if ((o.isMesh || o.isSkinnedMesh) && o.name === '0322_sub01_yModelMovie') o.visible = false; });
  });
  await sleep(1500);
  const rays2 = await G(page, RAYCAST_SRC, 120000);
  console.log('[rays no-0322_sub01]', JSON.stringify(rays2, null, 1));
  fs.writeFileSync(path.join(outDir, 'rays_no0322sub01.json'), JSON.stringify(rays2, null, 1));
  try{ await ctx.close(); await browser.close(); }catch(e){}
  srv.close();
  console.log('probe4 done'); process.exit(0);
})().catch(e => { console.error('FATAL', e); process.exit(1); });
