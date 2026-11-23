#!/usr/bin/env node
// probe_letters.cjs — diagnose why the WRESTLEMANIA header letters still render on
// WM-set Bannon presets even though the reskin reports lettersHidden:1.
// Boots the stage, attaches AWE_2K, waits for reskin done, then inventories the live
// scene graph: every mesh in the header region (world y 8-13, z -40..-30) + every mesh
// named 0000_*, with visible flag, reskin tag, material map filename and parent group.
// Then re-shoots the wide cam with (a) nothing changed, (b) all 0000_sub00 meshes
// forced visible=false, (c) every header-region mesh except the 0022 panel hidden —
// the three shots identify the rendering mesh by elimination.
//   node tools/harness/probe_letters.cjs <outDir>
const path = require('path'); const fs = require('fs');
const H = require('./harness_lib.cjs');
const { sleep, serve } = H;
const { chromium } = require(process.env.PW || 'playwright');
const outDir = process.argv[2] || 'probe_letters';
fs.mkdirSync(outDir, { recursive: true });
const G = (page, e, timeoutMs) => { const t = timeoutMs || 60000; return Promise.race([
  page.evaluate(x => { try { return new Function('return (' + x + ')')(); } catch (er) { return { __err: String(er) }; } }, e).catch(e => ({ __err: String(e) })),
  sleep(t).then(() => ({ __err: 'evaluate timeout ' + (t / 1000) + 's' }))
]); };
(async () => {
  const port = +(process.env.PORT || 8945);
  const srv = await serve(port);
  const browser = await chromium.launch({ headless: true,
    executablePath: process.env.CHROME_PATH || '/home/hatch/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome',
    args: ['--single-process', '--use-angle=swiftshader', '--enable-unsafe-swiftshader', '--ignore-gpu-blocklist', '--no-sandbox', '--autoplay-policy=no-user-gesture-required', '--disable-dev-shm-usage'] });
  const ctx = await browser.newContext({ viewport: { width: 1280, height: 720 } });
  const page = await ctx.newPage();
  page.on('pageerror', e => console.log('[pageerror]', String(e.message).split('\n')[0].slice(0, 160)));
  page.on('crash', () => console.log('[FATAL] page crashed'));
  page.on('close', () => console.log('[page] closed'));
  await page.goto(`http://127.0.0.1:${port}/BANNON_v150.html`, { waitUntil: 'commit', timeout: 120000 });
  const end = Date.now() + 240000; while (Date.now() < end){ if ((await G(page, 'typeof gameState!=="undefined"?gameState:null')) === 'menu') break; await sleep(500); }
  const BRICK_WAIT_S = +(process.env.BRICK_WAIT_S || 2400);
  console.log('[boot] gameState menu; waiting for bricks (' + BRICK_WAIT_S + ' s max)');
  const bend = Date.now() + BRICK_WAIT_S * 1000; const bstart = Date.now(); let bb = null; let lastLog = 0;
  while (Date.now() < bend){
    bb = await G(page, '({a26:typeof window.BANNON_ARENAS_2K26, a2k:typeof window.BANNON_ARENA_2K})');
    if (bb && bb.a26 === 'object') { console.log('[boot] bricks present:', JSON.stringify(bb)); break; }
    const el = Math.round((Date.now() - bstart) / 1000);
    if (el - lastLog >= 60){ console.log('[boot] waiting ' + el + 's'); lastLog = el; }
    await sleep(5000);
  }
  if (!bb || bb.a26 !== 'object'){ console.log('[boot] FATAL: brick never loaded'); await browser.close(); srv.close(); process.exit(1); }
  await page.evaluate(() => { window.MATCH_SETUP = { p1Name:'STICK_UP', p2Name:'GOLEM', p1Control:'YOU', p2Control:'YOU' }; new Function('return startFight')()(); });
  for (let i = 0; i < 40; i++){ const b = await G(page, '(function(){ var P = window.BANNON_PHASE; if (!P) return true; if (!P.officialMatch()) P.ringBell(); return P.officialMatch(); })()'); if (b === true) break; await sleep(500); }
  await sleep(2000);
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
    await page.evaluate(c => { window.__CAM = c; }, [0, 5.2, 9.5, 0, 2.2, -8]);
    await sleep(1800);
    let ok = await readback(path.join(outDir, name + '.jpg'));
    if (!ok){ await sleep(2000); ok = await readback(path.join(outDir, name + '.jpg')); }
    console.log('[shot]', name, 'ok=' + ok);
  }
  // attach AWE_2K (WM set) and wait for the reskin to report done
  await page.evaluate(() => { window.CURRENT_ENV = 'ARENA'; new Function('arenaIdx=0')(); window.setArenaPreset('AWE_2K'); });
  let st = null;
  for (let i = 0; i < 24; i++){
    st = await G(page, 'window.BANNON_ARENAS_2K26?window.BANNON_ARENAS_2K26.status():null', 120000);
    console.log('[wait] reskin:', st && st.reskinState, JSON.stringify(st && st.reskinCount), 'base ready:', st && st.base2k && st.base2k.ready);
    if (st && st.reskinState === 'done') break;
    await sleep(5000);
  }
  await sleep(2500);
  // ---- inventory: header-region meshes + all 0000_* meshes + BANNON_2K groups ----
  const inv = await G(page, ` (function(){
    var out = { groups:[], header:[], m0000:[], sub00count:0 };
    var ag = null; try { ag = new Function('return arenaGroup')(); } catch(e){}
    if (!ag) return { __err:'no arenaGroup' };
    ag.children.forEach(function(c){ out.groups.push({ name:c.name, children:c.children.length, visible:c.visible }); });
    var Box3 = new Function('return THREE')().Box3;
    ag.traverse(function(o){
      if (!o.isMesh && !o.isSkinnedMesh) return;
      var inHeader = false;
      try {
        var b = new Box3().setFromObject(o);
        if (!b.isEmpty()) inHeader = b.min.y < 13 && b.max.y > 8 && b.min.z < -30 && b.max.z > -40;
      } catch(e){}
      var is0000 = (o.name || '').indexOf('0000') === 0;
      if (!inHeader && !is0000) return;
      var mats = Array.isArray(o.material) ? o.material : [o.material];
      var maps = mats.map(function(m){
        try { return (m.map && m.map.image && m.map.image.src) ? m.map.image.src.split('/').pop().split('?')[0] : null; } catch(e){ return null; }
      });
      var chain = []; var p = o.parent; while (p && p !== ag){ chain.unshift(p.name || '?'); p = p.parent; }
      var rec = { name:o.name, visible:o.visible, tag:(o.userData && o.userData._bannonReskin) || null,
        hiddenTag:!!(o.userData && o.userData._bannonHidden), maps:maps, parentChain:chain.slice(-3) };
      if (is0000) out.m0000.push(rec);
      if (inHeader) out.header.push(rec);
      if (o.name === '0000_sub00_yPBR') out.sub00count++;
    });
    return out;
  })()`, 120000);
  console.log('[inventory]', JSON.stringify(inv, null, 1));
  fs.writeFileSync(path.join(outDir, 'inventory.json'), JSON.stringify(inv, null, 1));
  await snap('probe_a_baseline');
  // (b) force-hide every 0000_sub00 mesh, re-shoot
  await page.evaluate(() => {
    var ag = new Function('return arenaGroup')();
    var n = 0;
    ag.traverse(function(o){ if ((o.isMesh || o.isSkinnedMesh) && o.name === '0000_sub00_yPBR'){ o.visible = false; n++; } });
    window.__probeHiddenSub00 = n;
  });
  console.log('[probe] forced-hide 0000_sub00 count:', await G(page, 'window.__probeHiddenSub00'));
  await sleep(1500);
  await snap('probe_b_sub00_hidden');
  // (c) hide every header-region mesh except the 0022 panel, re-shoot
  await page.evaluate(() => {
    var ag = new Function('return arenaGroup')();
    var Box3 = new Function('return THREE')().Box3;
    var n = 0;
    ag.traverse(function(o){
      if (!o.isMesh && !o.isSkinnedMesh) return;
      if ((o.name || '').indexOf('0022_sub00') === 0) return;
      try {
        var b = new Box3().setFromObject(o);
        if (!b.isEmpty() && b.min.y < 13 && b.max.y > 8 && b.min.z < -30 && b.max.z > -40){ o.visible = false; n++; }
      } catch(e){}
    });
    window.__probeHiddenHeader = n;
  });
  console.log('[probe] hidden header meshes (excl panel):', await G(page, 'window.__probeHiddenHeader'));
  await sleep(1500);
  await snap('probe_c_header_hidden');
  // (d) hide every mesh whose material map is ent_letters.png (any name/position).
  // Hides are cumulative: if (c) kept the letters but (d) removes them, the culprit
  // is an ent_letters mesh OUTSIDE the header region; if they survive (d) too, the
  // culprit uses no ent texture and sits outside the header region.
  await page.evaluate(() => {
    var ag = new Function('return arenaGroup')();
    var n = 0;
    ag.traverse(function(o){
      if (!o.isMesh && !o.isSkinnedMesh) return;
      var mats = Array.isArray(o.material) ? o.material : [o.material];
      for (var i = 0; i < mats.length; i++){
        var m = mats[i];
        var src = (m.map && m.map.image && m.map.image.src) || (m.emissiveMap && m.emissiveMap.image && m.emissiveMap.image.src) || '';
        if (src.indexOf('ent_letters.png') >= 0){ o.visible = false; n++; break; }
      }
    });
    window.__probeHiddenEnt = n;
  });
  console.log('[probe] hidden ent_letters.png meshes:', await G(page, 'window.__probeHiddenEnt'));
  await sleep(1500);
  await snap('probe_d_ent_hidden');
  await ctx.close(); await browser.close(); srv.close();
  console.log('probe done'); process.exit(0);
})().catch(e => { console.error('FATAL', e); process.exit(1); });
