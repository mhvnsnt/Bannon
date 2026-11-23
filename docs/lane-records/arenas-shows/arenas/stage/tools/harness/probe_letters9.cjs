#!/usr/bin/env node
// probe_letters9.cjs — BISECT the letters renderer (one boot, AWE_2K, no fight).
// Probe 8 proved: sub00 is NOT the renderer (removed, letters persist); hiding the
// 9 region meshes removes the letters (restored -> back); no second scene renders
// to the canvas (only the main scene + one empty ortho scene); 22 unnamed meshes
// have non-default raycast (NOT from the GLBs — no EXT_mesh_gpu_instancing in any
// GLB — so they are engine objects, probably InstancedMeshes whose setFromObject
// bboxes are WRONG, which is a hole in probe 8's region-hide).
// Phases:
//  1: audit the 22 (isInstancedMesh, instanceCount, geometry, material, parent
//     chain, TRUE world bbox via computeBoundingBox+matrixWorld).
//  2: WHITE-PANEL test — all 18 screens' map+emissiveMap -> solid white texture.
//     Crisp BLACK letters = dark silhouette mesh in front of the panel; letters
//     GONE = texture content on the screens. (Current screen textures saved first.)
//  3: white panel + hide the NON-screen region meshes (stadium 0015s by map
//     met_st_wall2, 001E by met_sky_i, 0022 by movie_mask01). Letters vanish ->
//     the letters mesh is among walls/sky/panel; letters stay -> elsewhere.
//  4: restore screens + walls; shoot (control — letters must be back).
//  5: hide all 22 non-default-raycast meshes; shoot. Letters vanish -> one of the 22.
//  6: bisect the 22 (first half / second half by traversal order); shoot each.
//  7: TRUE-region hide (instanced/skin-aware bboxes) — the corrected region-hide.
//   node tools/harness/probe_letters9.cjs <outDir>
const path = require('path'); const fs = require('fs');
const H = require('./harness_lib.cjs');
const { sleep, serve } = H;
const { chromium } = require(process.env.PW || 'playwright');
const outDir = process.argv[2] || 'probe_letters9';
fs.mkdirSync(outDir, { recursive: true });
const G = (page, e, timeoutMs) => { const t = timeoutMs || 60000; return Promise.race([
  page.evaluate(x => { try { return new Function('return (' + x + ')')(); } catch (er) { return { __err: String(er) }; } }, e).catch(e => ({ __err: String(e) })),
  sleep(t).then(() => ({ __err: 'evaluate timeout ' + (t / 1000) + 's' }))
]); };
const AUDIT22_SRC = `(function(){
  var THREE = new Function('return THREE')();
  var ag = new Function('return arenaGroup')();
  ag.updateMatrixWorld(true);
  var box = new THREE.Box3();
  var out = [];
  var objs = [];
  ag.traverse(function(o){
    if (!o.isMesh && !o.isSkinnedMesh) return;
    var rayDefault = (o.isSkinnedMesh ? o.raycast === THREE.SkinnedMesh.prototype.raycast : o.raycast === THREE.Mesh.prototype.raycast);
    if (rayDefault) return;
    objs.push(o);
    var m = o.material; var mm = Array.isArray(m) ? m[0] : m;
    var map = null;
    try { map = (mm.map && mm.map.image && mm.map.image.src) ? mm.map.image.src.split('/').pop().split('?')[0] : (mm.map ? '[canvas]' : null); } catch(e){ map = '?'; }
    var chain = [];
    var p = o.parent;
    while (p && chain.length < 4){ chain.push(p.name || p.type); p = p.parent; }
    var bbox = null;
    try {
      if (o.isInstancedMesh && o.computeBoundingBox) { o.computeBoundingBox(); if (o.boundingBox) box.copy(o.boundingBox).applyMatrix4(o.matrixWorld); else box.setFromObject(o); }
      else if (o.isSkinnedMesh && o.computeBoundingBox) { o.computeBoundingBox(); if (o.boundingBox) box.copy(o.boundingBox).applyMatrix4(o.matrixWorld); else box.setFromObject(o); }
      else box.setFromObject(o);
      if (!box.isEmpty()) bbox = [[+box.min.x.toFixed(1), +box.min.y.toFixed(1), +box.min.z.toFixed(1)], [+box.max.x.toFixed(1), +box.max.y.toFixed(1), +box.max.z.toFixed(1)]];
    } catch(e){}
    out.push({ idx: objs.length - 1, name: o.name, type: o.isInstancedMesh ? 'instanced' : (o.isSkinnedMesh ? 'skinned' : 'mesh'),
      visible: o.visible, count: o.isInstancedMesh ? o.count : null,
      geo: o.geometry ? o.geometry.type : null, map: map,
      color: (mm && mm.color) ? ('#' + mm.color.getHexString()) : null,
      emissive: (mm && mm.emissive) ? ('#' + mm.emissive.getHexString()) : null,
      transparent: mm ? !!mm.transparent : null, side: mm ? mm.side : null,
      parentChain: chain, bbox: bbox });
  });
  window.__nonDefault = objs;
  return out;
})()`;
const WHITE_SRC = `(function(){
  var ag = new Function('return arenaGroup')();
  var THREE = new Function('return THREE')();
  var c = document.createElement('canvas'); c.width = 64; c.height = 64;
  var g = c.getContext('2d'); g.fillStyle = '#ffffff'; g.fillRect(0, 0, 64, 64);
  var wt = new THREE.CanvasTexture(c);
  if (THREE.sRGBEncoding !== undefined) wt.encoding = THREE.sRGBEncoding;
  window.__whiteTex = wt;
  var saved = [];
  var n = 0;
  ag.traverse(function(o){
    if ((o.isMesh || o.isSkinnedMesh) && o.userData && o.userData._bannonReskin === 'screen'){
      var m = o.material; var mm = Array.isArray(m) ? m[0] : m;
      saved.push({ o: o, map: mm.map, emissiveMap: mm.emissiveMap });
      mm.map = wt; mm.emissiveMap = wt; mm.needsUpdate = true; n++;
    }
  });
  window.__savedScreenTex = saved;
  return n;
})()`;
const RESTORE_TEX_SRC = `(function(){
  var saved = window.__savedScreenTex || [];
  saved.forEach(function(s){
    var m = s.o.material; var mm = Array.isArray(m) ? m[0] : m;
    mm.map = s.map; mm.emissiveMap = s.emissiveMap; mm.needsUpdate = true;
  });
  window.__savedScreenTex = [];
  return saved.length;
})()`;
const WALLS_HIDE_SRC = `(function(){
  var ag = new Function('return arenaGroup')();
  var hidden = [];
  ag.traverse(function(o){
    if ((!o.isMesh && !o.isSkinnedMesh) || !o.visible) return;
    var m = o.material; var mm = Array.isArray(m) ? m[0] : m;
    var map = null;
    try { map = (mm.map && mm.map.image && mm.map.image.src) ? mm.map.image.src.split('/').pop().split('?')[0] : null; } catch(e){}
    var wall = ((o.name === '0015_sub00_yPBR' || o.name === '0015_sub01_yPBR' || o.name === '0015_sub02_yPBR') && map === 'met_st_wall2.png')
      || (o.name === '001E_sub00_yIllumination' && map === 'met_sky_i.png')
      || (o.name === '0022_sub00_yIllumination' && map === 'movie_mask01.png');
    if (wall) { o.visible = false; hidden.push(o.name + ':' + map); }
  });
  window.__wallsHidden = hidden;
  return hidden;
})()`;
const WALLS_RESTORE_SRC = `(function(){
  var ag = new Function('return arenaGroup')();
  var n = 0;
  ag.traverse(function(o){
    if ((!o.isMesh && !o.isSkinnedMesh) || o.visible) return;
    var m = o.material; var mm = Array.isArray(m) ? m[0] : m;
    var map = null;
    try { map = (mm.map && mm.map.image && mm.map.image.src) ? mm.map.image.src.split('/').pop().split('?')[0] : null; } catch(e){}
    var wall = ((o.name === '0015_sub00_yPBR' || o.name === '0015_sub01_yPBR' || o.name === '0015_sub02_yPBR') && map === 'met_st_wall2.png')
      || (o.name === '001E_sub00_yIllumination' && map === 'met_sky_i.png')
      || (o.name === '0022_sub00_yIllumination' && map === 'movie_mask01.png');
    if (wall) { o.visible = true; n++; }
  });
  return n;
})()`;
function hide22Src(mode) {
  // mode: 'all' | 'first' | 'second' | 'restore'
  return `(function(){
    var objs = window.__nonDefault || [];
    var mode = '${mode}';
    var n = 0;
    if (mode === 'restore') { objs.forEach(function(o){ o.visible = true; }); return objs.length; }
    var half = Math.ceil(objs.length / 2);
    objs.forEach(function(o, i){
      var hide = (mode === 'all') || (mode === 'first' && i < half) || (mode === 'second' && i >= half);
      if (hide && o.visible) { o.visible = false; n++; }
    });
    return n;
  })()`;
}
const TRUE_REGION_HIDE_SRC = `(function(){
  var THREE = new Function('return THREE')();
  var ag = new Function('return arenaGroup')();
  ag.updateMatrixWorld(true);
  var box = new THREE.Box3();
  var hidden = [];
  var objs = [];
  ag.traverse(function(o){
    if ((!o.isMesh && !o.isSkinnedMesh) || !o.visible) return;
    try {
      if ((o.isInstancedMesh || o.isSkinnedMesh) && o.computeBoundingBox) {
        o.computeBoundingBox();
        if (o.boundingBox) box.copy(o.boundingBox).applyMatrix4(o.matrixWorld);
        else box.setFromObject(o);
      } else box.setFromObject(o);
    } catch(e) { return; }
    if (box.isEmpty()) return;
    var mn = box.min, mx = box.max;
    var inRegion = !(mx.x < -26 || mn.x > 26 || mx.y < 8.5 || mn.y > 12 || mx.z < -39 || mn.z > -33);
    if (inRegion) { o.visible = false; hidden.push((o.name || '?') + ':' + (o.isInstancedMesh ? 'inst' : (o.isSkinnedMesh ? 'skin' : 'mesh'))); objs.push(o); }
  });
  window.__trueHidden = objs;
  return hidden;
})()`;
const TRUE_REGION_RESTORE_SRC = `(function(){
  var objs = window.__trueHidden || [];
  objs.forEach(function(o){ o.visible = true; });
  window.__trueHidden = [];
  return objs.length;
})()`;
(async () => {
  const port = +(process.env.PORT || 8953);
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
  // 1: audit the 22
  const a22 = await G(page, AUDIT22_SRC, 120000);
  console.log('[audit22] count=' + (a22 && a22.length));
  if (a22) a22.forEach(function(x){ console.log('  [' + x.idx + '] ' + x.type + ' name=' + (x.name || '(none)') + ' vis=' + x.visible + ' count=' + x.count + ' geo=' + x.geo + ' map=' + x.map + ' color=' + x.color + ' emi=' + x.emissive + ' parent=' + x.parentChain.join('/') + ' bbox=' + JSON.stringify(x.bbox)); });
  fs.writeFileSync(path.join(outDir, 'audit22.json'), JSON.stringify(a22, null, 1));
  await snap('p9_a_baseline');
  // 2: white-panel test
  const nWhite = await G(page, WHITE_SRC, 60000);
  console.log('[white] screens whitened:', nWhite);
  await snap('p9_b_white');
  // 3: white + hide non-screen region meshes
  const hidW = await G(page, WALLS_HIDE_SRC, 60000);
  console.log('[walls-hide] hid:', JSON.stringify(hidW));
  await snap('p9_c_white_nowalls');
  const restW = await G(page, WALLS_RESTORE_SRC, 60000);
  console.log('[walls-restore] restored:', restW);
  const restT = await G(page, RESTORE_TEX_SRC, 60000);
  console.log('[tex-restore] screens restored:', restT);
  await snap('p9_d_restored');
  // 5: hide all 22
  const hid22 = await G(page, hide22Src('all'), 60000);
  console.log('[hide22] hid:', hid22);
  await snap('p9_e_no22');
  const rst22 = await G(page, hide22Src('restore'), 60000);
  console.log('[hide22] restored:', rst22);
  // 6: bisect the 22
  const h1 = await G(page, hide22Src('first'), 60000);
  console.log('[hide22-first] hid:', h1);
  await snap('p9_f_no22_first');
  await G(page, hide22Src('restore'), 60000);
  const h2 = await G(page, hide22Src('second'), 60000);
  console.log('[hide22-second] hid:', h2);
  await snap('p9_g_no22_second');
  await G(page, hide22Src('restore'), 60000);
  // 7: true-region hide (instanced/skin-aware)
  const hidT = await G(page, TRUE_REGION_HIDE_SRC, 120000);
  console.log('[true-region-hide] hid ' + (hidT && hidT.length) + ':', JSON.stringify(hidT));
  await snap('p9_h_trueregion');
  const rstT = await G(page, TRUE_REGION_RESTORE_SRC, 60000);
  console.log('[true-region-restore] restored:', rstT);
  await snap('p9_i_final_restored');
  try{ await ctx.close(); await browser.close(); }catch(e){}
  srv.close();
  console.log('probe9 done'); process.exit(0);
})().catch(e => { console.error('FATAL', e); process.exit(1); });
