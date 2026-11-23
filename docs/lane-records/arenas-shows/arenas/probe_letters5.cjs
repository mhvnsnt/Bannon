#!/usr/bin/env node
// probe_letters5.cjs — are the letters INSIDE arenaGroup at all? The probe-4 raycast
// found NO visible arenaGroup mesh at the letters' pixels (only hidden sub00) — so
// the letters must come from outside arenaGroup (scene-level mesh / background).
// This probe: (1) reports scene.background + top-level scene children, (2) raycasts
// the WHOLE scene at the letters pixels, (3) hides arenaGroup entirely and screenshots
// (if the letters persist, they are definitely outside it).
//   node tools/harness/probe_letters5.cjs <outDir>
const path = require('path'); const fs = require('fs');
const H = require('./harness_lib.cjs');
const { sleep, serve } = H;
const { chromium } = require(process.env.PW || 'playwright');
const outDir = process.argv[2] || 'probe_letters5';
fs.mkdirSync(outDir, { recursive: true });
const G = (page, e, timeoutMs) => { const t = timeoutMs || 60000; return Promise.race([
  page.evaluate(x => { try { return new Function('return (' + x + ')')(); } catch (er) { return { __err: String(er) }; } }, e).catch(e => ({ __err: String(e) })),
  sleep(t).then(() => ({ __err: 'evaluate timeout ' + (t / 1000) + 's' }))
]); };
(async () => {
  const port = +(process.env.PORT || 8949);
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
  // (1) scene background + top-level children
  const sceneInfo = await G(page, `(function(){
    var scene = new Function('return scene')();
    var bg = scene.background;
    var bgInfo = null;
    if (bg){
      bgInfo = { type: bg.isColor ? 'Color' : (bg.isTexture ? 'Texture' : (bg.isCubeTexture ? 'CubeTexture' : String(bg.type || typeof bg))) };
      if (bg.isColor) bgInfo.hex = '#' + bg.getHexString();
      if (bg.isTexture && bg.image) bgInfo.image = (bg.image.src ? bg.image.src.split('/').pop() : ('canvas ' + bg.image.width + 'x' + bg.image.height));
      if (bg.isCubeTexture) bgInfo.images = (bg.image || []).length;
    }
    return { background: bgInfo, fog: scene.fog ? { type: scene.fog.isFogExp2 ? 'FogExp2' : 'Fog', color: '#' + scene.fog.color.getHexString(), density: scene.fog.density } : null,
      children: scene.children.map(function(c){ return { name: c.name || '', type: c.type, visible: c.visible, kids: c.children.length }; }) };
  })()`, 120000);
  console.log('[scene]', JSON.stringify(sceneInfo, null, 1));
  fs.writeFileSync(path.join(outDir, 'scene.json'), JSON.stringify(sceneInfo, null, 1));
  // (2) full-scene raycast at the letters pixels
  const rays = await G(page, `(function(){
    var THREE = new Function('return THREE')();
    var camera = new Function('return camera')();
    var scene = new Function('return scene')();
    var rc = new THREE.Raycaster();
    var out = {};
    var pts = { L1:[300,135], C1:[640,135], R1:[980,135] };
    for (var k in pts){
      var px = pts[k][0], py = pts[k][1];
      var ndc = new THREE.Vector2((px / 1280) * 2 - 1, -(py / 720) * 2 + 1);
      rc.setFromCamera(ndc, camera);
      out[k] = rc.intersectObjects(scene.children, true).slice(0, 8).map(function(h){
        var m = h.object.material;
        var map = null;
        try { var mm = Array.isArray(m) ? m[0] : m; map = (mm.map && mm.map.image && mm.map.image.src) ? mm.map.image.src.split('/').pop().split('?')[0] : (mm.map ? '[canvas]' : null); } catch(e){}
        var top = h.object; while (top.parent && top.parent !== scene) top = top.parent;
        return { name: h.object.name, dist: +h.distance.toFixed(1), visible: h.object.visible, map: map, topParent: top.name || top.type };
      });
    }
    return out;
  })()`, 120000);
  console.log('[rays scene]', JSON.stringify(rays, null, 1));
  fs.writeFileSync(path.join(outDir, 'rays_scene.json'), JSON.stringify(rays, null, 1));
  await snap('p5_a_baseline');
  // (3) hide arenaGroup entirely and shoot — do the letters persist?
  await page.evaluate(() => { var ag = new Function('return arenaGroup')(); ag.visible = false; });
  await sleep(1500);
  await snap('p5_b_noarenagroup');
  try{ await ctx.close(); await browser.close(); }catch(e){}
  srv.close();
  console.log('probe5 done'); process.exit(0);
})().catch(e => { console.error('FATAL', e); process.exit(1); });
