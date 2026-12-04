#!/usr/bin/env node
// probe_letters8.cjs — DECISIVE letters probe (one boot, AWE_2K, no fight).
// STATIC BREAKTHROUGH (vert_plot.cjs, 2026-11-21 ~09:05 EST): 0322_sub01_yModelMovie's
// geometry IS the WRESTLEMANIA letterforms (+ octagon sunburst + strut) — the second
// letter-geometry mesh after sub00. letters_vol.cjs: only 8 meshes have ANY triangles
// in the letters volume, and only sub00 + 0322_sub01 have letterforms. Yet probe 3
// showed BRIGHT WHITE letters when 0322_sub01 was hidden (both letter meshes hidden).
// This probe: live audit (true bboxes + emissiveMap + shadow flags), wide region hide,
// 0322_sub01 hide+verify, shadowMap off test, screens control, render-target log.
//   node tools/harness/probe_letters8.cjs <outDir>
const path = require('path'); const fs = require('fs');
const H = require('./harness_lib.cjs');
const { sleep, serve } = H;
const { chromium } = require(process.env.PW || 'playwright');
const outDir = process.argv[2] || 'probe_letters8';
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
const AUDIT_SRC = `(function(){
  var THREE = new Function('return THREE')();
  var ag = new Function('return arenaGroup')();
  ag.updateMatrixWorld(true);
  var box = new THREE.Box3();
  var out = { regionMeshes: [], nonDefaultRaycast: [], sprites: 0, points: 0, lines: 0, totalMeshes: 0, totalSkinned: 0 };
  ag.traverse(function(o){
    if (o.isSprite) out.sprites++;
    if (o.isPoints) out.points++;
    if (o.isLine) out.lines++;
    if (!o.isMesh && !o.isSkinnedMesh) return;
    out.totalMeshes++;
    if (o.isSkinnedMesh) out.totalSkinned++;
    var rayDefault = (o.isSkinnedMesh ? o.raycast === THREE.SkinnedMesh.prototype.raycast : o.raycast === THREE.Mesh.prototype.raycast);
    if (!rayDefault) out.nonDefaultRaycast.push({ name: o.name, visible: o.visible });
    var m = o.material; var mm = Array.isArray(m) ? m[0] : m;
    try { box.setFromObject(o); } catch(e) { box.makeEmpty(); }
    if (box.isEmpty()) return;
    var mn = box.min, mx = box.max;
    var inRegion = !(mx.x < -26 || mn.x > 26 || mx.y < 6 || mn.y > 15 || mx.z < -52 || mn.z > -30);
    if (!inRegion) return;
    var map = null, emi = null;
    try { map = (mm.map && mm.map.image && mm.map.image.src) ? mm.map.image.src.split('/').pop().split('?')[0] : (mm.map ? '[canvas]' : null); } catch(e){ map = '?'; }
    try { emi = (mm.emissiveMap && mm.emissiveMap.image && mm.emissiveMap.image.src) ? mm.emissiveMap.image.src.split('/').pop().split('?')[0] : (mm.emissiveMap ? '[canvas]' : null); } catch(e){ emi = '?'; }
    out.regionMeshes.push({ name: o.name, type: o.isSkinnedMesh ? 'skinned' : 'mesh',
      visible: o.visible, rayDefault: rayDefault,
      side: mm ? mm.side : null, transparent: mm ? !!mm.transparent : null, map: map, emiMap: emi,
      emiInt: mm ? mm.emissiveIntensity : null,
      emiHex: (mm && mm.emissive) ? mm.emissive.getHexString() : null,
      colorHex: (mm && mm.color) ? mm.color.getHexString() : null,
      castShadow: !!o.castShadow, receiveShadow: !!o.receiveShadow,
      tag: (o.userData && o.userData._bannonReskin) || null,
      bbox: [[+mn.x.toFixed(1), +mn.y.toFixed(1), +mn.z.toFixed(1)], [+mx.x.toFixed(1), +mx.y.toFixed(1), +mx.z.toFixed(1)]] });
  });
  return out;
})()`;
function hideSrc(boneAware) {
  return `(function(){
    var THREE = new Function('return THREE')();
    var ag = new Function('return arenaGroup')();
    ag.updateMatrixWorld(true);
    var box = new THREE.Box3();
    var hidden = [];
    var objs = [];
    ag.traverse(function(o){
      if ((!o.isMesh && !o.isSkinnedMesh) || !o.visible) return;
      try {
        if (${boneAware ? 'true' : 'false'} && o.isSkinnedMesh && o.computeBoundingBox) {
          o.computeBoundingBox();
          if (o.boundingBox) { box.copy(o.boundingBox).applyMatrix4(o.matrixWorld); }
          else box.setFromObject(o);
        } else box.setFromObject(o);
      } catch(e) { return; }
      if (box.isEmpty()) return;
      var mn = box.min, mx = box.max;
      var inRegion = !(mx.x < -26 || mn.x > 26 || mx.y < 6 || mn.y > 15 || mx.z < -52 || mn.z > -30);
      if (inRegion) { o.visible = false; hidden.push(o.name); objs.push(o); }
    });
    window.__hiddenObjs = objs;
    return hidden;
  })()`;
}
const RESTORE_SRC = `(function(){
  var objs = window.__hiddenObjs || [];
  objs.forEach(function(o){ o.visible = true; });
  window.__hiddenObjs = [];
  return objs.length;
})()`;
const SCREENS_HIDE_SRC = `(function(){
  var ag = new Function('return arenaGroup')();
  var n = 0;
  ag.traverse(function(o){
    if ((o.isMesh || o.isSkinnedMesh) && o.userData && o.userData._bannonReskin === 'screen' && o.visible) { o.visible = false; n++; }
  });
  return n;
})()`;
(async () => {
  const port = +(process.env.PORT || 8952);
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
      try { const rt = R.getRenderTarget();
        window.__renderLog.push({ sceneId: s.id, kids: s.children.length, cam: (c && c.type) || '?',
          target: rt ? ('RT:' + (rt.width || '?') + 'x' + (rt.height || '?')) : 'canvas', autoClear: R.autoClear });
        if (window.__renderLog.length > 500) window.__renderLog.splice(0, 250);
      } catch(e){}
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
  // audit first (before any mutation)
  const audit = await G(page, AUDIT_SRC, 120000);
  console.log('[audit] meshes=' + (audit && audit.totalMeshes) + ' skinned=' + (audit && audit.totalSkinned) +
    ' sprites=' + (audit && audit.sprites) + ' points=' + (audit && audit.points) + ' lines=' + (audit && audit.lines) +
    ' nonDefaultRaycast=' + (audit && audit.nonDefaultRaycast && audit.nonDefaultRaycast.length) +
    ' regionMeshes=' + (audit && audit.regionMeshes && audit.regionMeshes.length));
  if (audit && audit.nonDefaultRaycast) audit.nonDefaultRaycast.slice(0, 20).forEach(function(x){ console.log('  [raycast!] ' + x.name + ' visible=' + x.visible); });
  if (audit && audit.regionMeshes) audit.regionMeshes.forEach(function(x){ console.log('  [region] ' + x.name + ' ' + x.type + ' vis=' + x.visible + ' rayDef=' + x.rayDefault + ' map=' + x.map + ' emi=' + x.emiMap + ' emiInt=' + x.emiInt + ' emiHex=' + x.emiHex + ' color=' + x.colorHex + ' cast=' + x.castShadow + ' recv=' + x.receiveShadow + ' tag=' + x.tag + ' bbox=' + JSON.stringify(x.bbox)); });
  fs.writeFileSync(path.join(outDir, 'audit.json'), JSON.stringify(audit, null, 1));
  const shadowState = await G(page, `(function(){ var R = new Function('return renderer')(); return { enabled: R.shadowMap.enabled, autoUpdate: R.shadowMap.autoUpdate, type: R.shadowMap.type }; })()`, 30000);
  console.log('[shadowmap]', JSON.stringify(shadowState));
  await snap('p8_a_baseline');
  // A: force re-hide + material.visible=false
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
  console.log('[rehide] sub00:', JSON.stringify(await G(page, SUB00_SRC, 30000)));
  await snap('p8_b_rehidden');
  // A2: REMOVE sub00 from its parent entirely
  const removed = await page.evaluate(() => {
    var ag = new Function('return arenaGroup')();
    var n = 0; var targets = [];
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
  await snap('p8_c_removed');
  // B: region hide (bind bboxes)
  const hidB = await G(page, hideSrc(false), 120000);
  console.log('[region-hide] hid ' + (hidB && hidB.length) + ':', JSON.stringify(hidB));
  await snap('p8_d_regionhidden');
  const restB = await G(page, RESTORE_SRC, 60000);
  console.log('[region-restore] restored:', restB);
  await snap('p8_d2_restored');
  // B2: region hide (bone-aware bboxes)
  const hidB2 = await G(page, hideSrc(true), 120000);
  console.log('[skin-hide] hid ' + (hidB2 && hidB2.length) + ':', JSON.stringify(hidB2));
  await snap('p8_e_skinhidden');
  const restB2 = await G(page, RESTORE_SRC, 60000);
  console.log('[skin-restore] restored:', restB2);
  await snap('p8_e2_restored');
  // B3: hide 0322_sub01 ALONE + verify flag + material state, shoot, restore.
  // (Probe 3 showed BRIGHT WHITE letters here — verify the hide really took and
  // capture the mesh's live material state at that moment.)
  const hidB3 = await G(page, `(function(){
    var ag = new Function('return arenaGroup')(); var n = 0; var st = null;
    ag.traverse(function(o){
      if ((o.isMesh || o.isSkinnedMesh) && o.name === '0322_sub01_yModelMovie'){
        o.visible = false; n++;
        var m = o.material; var mm = Array.isArray(m) ? m[0] : m;
        st = { visible: o.visible, matVisible: mm.visible,
          map: mm.map ? (mm.map.image && mm.map.image.src ? mm.map.image.src.split('/').pop() : '[canvas]') : null,
          emiMap: mm.emissiveMap ? 'yes' : null, emiInt: mm.emissiveIntensity,
          emiHex: mm.emissive ? mm.emissive.getHexString() : null,
          colorHex: mm.color ? mm.color.getHexString() : null, transparent: !!mm.transparent, opacity: mm.opacity, side: mm.side };
      }
    });
    return { n: n, st: st };
  })()`, 60000);
  console.log('[hide-0322sub01]', JSON.stringify(hidB3));
  await sleep(1000);
  const verifyB3 = await G(page, `(function(){
    var ag = new Function('return arenaGroup')(); var out = [];
    ag.traverse(function(o){ if ((o.isMesh || o.isSkinnedMesh) && o.name === '0322_sub01_yModelMovie') out.push({ visible: o.visible }); });
    return out;
  })()`, 30000);
  console.log('[verify-0322sub01] still hidden 1s later:', JSON.stringify(verifyB3));
  await snap('p8_g_no0322sub01');
  // raycast at the white letters while 0322_sub01 is hidden — what renders them now?
  const rayB3 = await G(page, `(function(){
    var THREE = new Function('return THREE')();
    var R = new Function('return renderer')();
    var cam = new Function('return camera')();
    var ag = new Function('return arenaGroup')();
    var rc = new THREE.Raycaster();
    var out = [];
    [[-0.45, 0.55], [0, 0.55], [0.45, 0.55]].forEach(function(ndc){
      rc.setFromCamera({ x: ndc[0], y: ndc[1] }, cam);
      var hits = rc.intersectObjects(ag.children, true).slice(0, 4).map(function(h){
        return { name: h.object.name, dist: +h.distance.toFixed(1), vis: h.object.visible };
      });
      out.push({ ndc: ndc, hits: hits });
    });
    return out;
  })()`, 60000);
  console.log('[raycast-no0322sub01]', JSON.stringify(rayB3));
  const restB3 = await G(page, `(function(){
    var ag = new Function('return arenaGroup')(); var n = 0;
    ag.traverse(function(o){ if ((o.isMesh || o.isSkinnedMesh) && o.name === '0322_sub01_yModelMovie'){ o.visible = true; n++; } });
    return n;
  })()`, 30000);
  console.log('[restore-0322sub01] restored:', restB3);
  await snap('p8_g2_restored');
  // D: shadowMap OFF — if the letters are a baked/static shadow, they vanish.
  const shadowOff = await G(page, `(function(){ var R = new Function('return renderer')(); var prev = R.shadowMap.enabled; R.shadowMap.enabled = false; return { prev: prev }; })()`, 30000);
  console.log('[shadow-off]', JSON.stringify(shadowOff));
  await snap('p8_h_noshadow');
  await G(page, `(function(){ var R = new Function('return renderer')(); R.shadowMap.enabled = true; R.shadowMap.needsUpdate = true; return true; })()`, 30000);
  await snap('p8_h2_shadowback');
  // C: hide all screens (control)
  const hidC = await G(page, SCREENS_HIDE_SRC, 60000);
  console.log('[screens-hide] hid:', hidC);
  await snap('p8_f_noscreens');
  // render log summary
  const rlog = await G(page, `(function(){
    var log = window.__renderLog || [];
    var agg = {};
    log.forEach(function(e){ var k = e.sceneId + ':' + e.kids + ':' + e.target + ':' + e.cam; agg[k] = (agg[k] || 0) + 1; });
    return { calls: log.length, agg: agg };
  })()`, 60000);
  console.log('[renderlog]', JSON.stringify(rlog, null, 1));
  fs.writeFileSync(path.join(outDir, 'renderlog.json'), JSON.stringify(rlog, null, 1));
  try{ await ctx.close(); await browser.close(); }catch(e){}
  srv.close();
  console.log('probe8 done'); process.exit(0);
})().catch(e => { console.error('FATAL', e); process.exit(1); });
