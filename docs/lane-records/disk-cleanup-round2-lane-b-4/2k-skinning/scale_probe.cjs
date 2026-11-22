// scale_probe.cjs — verify PR #178's BANNON_SCALE_2K in the LIVE game.
// Runs LOCALLY (Playwright + sandbox proxy; the proxy is fast to the Oracle
// VM, ~770 KB/s). Rapier is fulfilled from local files (esm.sh is ~6 KB/s
// through the proxy); other CDN hosts are aborted (the engine tolerates
// them missing — PR #178's harness note).
// Flow: boot -> menu (scale status + ring/ref/crowd measurements) -> select
// -> fight (fighter measurements) -> JSON report + screenshots.
// Env: SCALE_URL, SCALE_OUT, SCALE_LABEL.
//   NODE_PATH=/home/hatch/workspace/.pw-tmp/node_modules node scale_probe.cjs
const http = require('http');
const fs = require('fs');
const path = require('path');

const URL = process.env.SCALE_URL || 'http://132.145.194.139/bannon-v2/BANNON_v150.html';
const OUT = process.env.SCALE_OUT || '/home/hatch/workspace/bannon-2k-skinning/scale/probe-v2';
const LABEL = process.env.SCALE_LABEL || 'v2';
const RAPIER_DIR = '/home/hatch/workspace/bannon-2k-skinning/scale/rapier';
fs.mkdirSync(OUT, { recursive: true });
const sleep = ms => new Promise(r => setTimeout(r, ms));

function MENU_READY(){
  try{
    const gs = new Function('return gameState')();
    const bs = document.getElementById('bootScreen');
    let bootGone = true;
    if (bs) {
      const cs = getComputedStyle(bs);
      bootGone = (cs.display === 'none' || cs.visibility === 'hidden' || parseFloat(cs.opacity) === 0);
    }
    const b = document.getElementById('btnFight');
    let btnOk = false;
    if (b) {
      const r = b.getBoundingClientRect();
      const cs = getComputedStyle(b);
      btnOk = r.width > 10 && r.height > 10 && cs.display !== 'none' && cs.visibility !== 'hidden';
    }
    return { gs, bootGone, btnOk, ready: gs === 'menu' && bootGone && btnOk };
  }catch(e){ return { ready: false, err: String(e.message).slice(0,80) }; }
}
function SELECT_VISIBLE(){
  try{
    const cs = document.getElementById('charSelect');
    if (!cs) return { open: false, why: 'no-el' };
    const st = getComputedStyle(cs);
    const r = cs.getBoundingClientRect();
    const open = cs.classList.contains('show') || (st.display !== 'none' && st.visibility !== 'hidden' && r.height > 100);
    return { open, h: Math.round(r.height) };
  }catch(e){ return { open: false, err: String(e.message).slice(0,80) }; }
}

// The scale measurement itself — runs inside the page.
function SCALE_PROBE(){
  const out = {};
  try{ out.gameState = new Function('return gameState')(); }catch(e){ out.gameState = null; }
  // 1. The brick's own status.
  try{
    out.brickPresent = (typeof window.BANNON_SCALE_2K !== 'undefined');
    out.brickStatus = out.brickPresent ? window.BANNON_SCALE_2K.status() : null;
  }catch(e){ out.brickPresent = 'err'; out.brickError = String(e.message).slice(0,120); }
  // 2. Ring bounds + ropes (data, not visuals).
  try{
    out.ringData = {
      arenaHalf: new Function('return (typeof ARENA_HALF!=="undefined"?ARENA_HALF:null)')(),
      arenaHalfZ: new Function('return (typeof ARENA_HALF_Z!=="undefined"?ARENA_HALF_Z:null)')(),
      ringRX: window.__ringRX, ringRZ: window.__ringRZ,
      ropes: (window.__ringRopes || []).map(r => ({ run: r.run, ext: +r.ext.toFixed(3), ry: +r.ry.toFixed(3), fixedV: +r.fixedV.toFixed(3) })),
      ropeIM: !!window.__ropeIM
    };
  }catch(e){ out.ringData = { err: String(e.message).slice(0,120) }; }
  // 3. Ring visuals — traverse the arena group and classify the pieces by
  // bounding-box signature (same signatures the brick itself uses).
  try{
    let scene = null;
    try{ scene = new Function('return (typeof arenaGroup!=="undefined"&&arenaGroup)?arenaGroup:((typeof scene!=="undefined")?scene:null)')(); }catch(e){}
    const pieces = [];
    if (scene && typeof THREE !== 'undefined'){
      const B = new THREE.Box3();
      scene.traverse(o => {
        try{
          if (!o.isMesh && !o.isInstancedMesh && !o.isLineSegments) return;
          B.setFromObject(o);
          if (B.isEmpty()) return;
          const sx = +(B.max.x-B.min.x).toFixed(3), sy = +(B.max.y-B.min.y).toFixed(3), sz = +(B.max.z-B.min.z).toFixed(3);
          const cx = +((B.max.x+B.min.x)/2).toFixed(3), cy = +((B.max.y+B.min.y)/2).toFixed(3), cz = +((B.max.z+B.min.z)/2).toFixed(3);
          const geo = (o.geometry && o.geometry.type) || '';
          // Only record ring-scale pieces (deck/mat/posts/skirt/outline), not the whole arena.
          const isDeck = (Math.abs(sx-7.0)<0.6 || Math.abs(sx-5.959)<0.1) && (Math.abs(sy-0.24)<0.05 || Math.abs(sy-0.73)<0.05);
          const isMat = geo === 'PlaneGeometry' && Math.abs(sx-5.4)<0.6 && Math.abs(cy-0.01)<0.1;
          const isPost = geo === 'CylinderGeometry' && Math.abs(sy-2.20)<0.1 && Math.abs(Math.abs(cx)-3.35)<0.5;
          const isPost2k = geo === 'CylinderGeometry' && Math.abs(sy-1.398)<0.1 && Math.abs(Math.abs(cx)-2.943)<0.1;
          const isSkirt = Math.abs(sx-7.1)<0.15 && Math.abs(sy-0.5)<0.05;
          const isCap = geo === 'SphereGeometry' && Math.abs(sy-0.2)<0.05 && Math.abs(cy-2.21)<0.1;
          const isOutline = o.isLineSegments && Math.abs(sx-6.7)<0.6;
          if (isDeck || isMat || isPost || isPost2k || isSkirt || isCap || isOutline){
            pieces.push({ kind: isDeck?'deck/apron':isMat?'mat':isPost?'post-OLD':isPost2k?'post-2K':isSkirt?'skirt':isCap?'cap-ball':isOutline?'outline':'?',
              geo, size:[sx,sy,sz], center:[cx,cy,cz],
              scale:[+o.scale.x.toFixed(3),+o.scale.y.toFixed(3),+o.scale.z.toFixed(3)],
              pos:[+o.position.x.toFixed(3),+o.position.y.toFixed(3),+o.position.z.toFixed(3)] });
          }
        }catch(e){}
      });
    }
    out.ringVisuals = pieces;
    out.ringVisualsScene = scene ? (scene.name || scene.type || 'found') : 'NO-SCENE';
  }catch(e){ out.ringVisuals = { err: String(e.message).slice(0,120) }; }
  // 4. Referee.
  try{
    const R = window.BANNON_REF && window.BANNON_REF.state;
    if (R && R.g){
      let h = null;
      try{
        const B = new THREE.Box3().setFromObject(R.g);
        h = isFinite(B.max.y-B.min.y) ? +(B.max.y-B.min.y).toFixed(3) : null;
      }catch(e){}
      out.ref = { scale: +R.g.scale.x.toFixed(4), height: h, scale2k: !!(R.g.userData && R.g.userData._scale2kRef) };
    } else out.ref = null;
  }catch(e){ out.ref = { err: String(e.message).slice(0,120) }; }
  // 5. Crowd.
  try{
    const C = window.BANNON_CROWD_2K;
    if (C && C._debug){
      const fans = C._debug.getFans ? C._debug.getFans() : null;
      const group = C._debug.getGroup ? C._debug.getGroup() : null;
      out.crowd = { fans: fans ? fans.length : null,
        crowdFlag: !!(group && group.userData && group.userData._scale2kCrowd),
        sample: fans && fans.length ? fans.slice(0,3).map(f => ({ scale: +f.scale.toFixed(3), seatY: f.seat ? +f.seat.y.toFixed(2) : null })) : null };
    } else out.crowd = C ? 'no-_debug' : null;
  }catch(e){ out.crowd = { err: String(e.message).slice(0,120) }; }
  // 6. Fighters (only meaningful in fight state).
  try{
    const F = (typeof fighters !== 'undefined') ? fighters : [];
    out.fighters = F.slice(0, 2).map(f => {
      try{
        const ud = (f.model && f.model.userData) || {};
        let visH = null;
        try{
          if (window.BANNON_SCALE_2K && f.model) visH = +window.BANNON_SCALE_2K.measureVisibleHeight(f.model).toFixed(3);
        }catch(e){}
        let key = null;
        try{ if (typeof charModelKey === 'function') key = charModelKey(f); }catch(e){}
        return { name: (f.opts && f.opts.name) || '?', key: key || f.charKey || f.key || null,
          hasModel: !!f.model, mapped: Array.isArray(ud.mapped) ? ud.mapped.length : 0,
          fitScale: ud.fitScale ? +ud.fitScale.toFixed(4) : null,
          visibleHeight: visH, scale2k: ud._scale2k || null,
          url: (f.modelUrl || '').split('/').pop() || null,
          procVisible: (f.seg && f.seg.visible !== undefined) ? !!f.seg.visible : null };
      }catch(e){ return { name: '?', err: 1 }; }
    });
  }catch(e){ out.fighters = []; }
  return out;
}

(async () => {
  const { chromium } = require('playwright');
  const T0 = Date.now();
  const t = () => +((Date.now()-T0)/1000).toFixed(1);
  const say = m => console.log('[' + t() + 's] ' + m);
  const report = { label: LABEL, url: URL, log: [], probes: {}, pageErrors: [], failedReqs: [] };
  const flush = () => fs.writeFileSync(path.join(OUT, 'scale_report.json'), JSON.stringify(report, null, 1));

  const browser = await chromium.launch({
    executablePath: '/home/hatch/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome',
    proxy: { server: 'http://198.19.0.1:3128' },
    args: ['--use-gl=angle', '--use-angle=swiftshader', '--no-sandbox',
           '--autoplay-policy=no-user-gesture-required', '--disable-dev-shm-usage',
           '--js-flags=--max-old-space-size=2048']
  });
  const ctx = await browser.newContext({ viewport: { width: 412, height: 915 }, isMobile: true, hasTouch: true, deviceScaleFactor: 1 });
  const page = await ctx.newPage();
  const CDP = await page.context().newCDPSession(page);

  // Rapier: fulfill locally (esm.sh is ~6 KB/s through the proxy).
  const esm = fs.readFileSync(path.join(RAPIER_DIR, 'rapier3d-compat.mjs'));
  const wasm = fs.readFileSync(path.join(RAPIER_DIR, 'rapier_wasm3d_bg.wasm'));
  await page.route('https://esm.sh/@dimforge/rapier3d-compat@0.14.0', r => r.fulfill({ contentType: 'text/javascript', body: esm }));
  await page.route('**/rapier_wasm3d_bg.wasm', r => r.fulfill({ contentType: 'application/wasm', body: wasm }));
  // Other CDN hosts: abort (engine tolerates them missing). Separate
  // glob routes per host — a function matcher tripped ERR_BLOCKED_BY_CLIENT
  // on the navigation itself in this Playwright build.
  for (const host of ['cdn.jsdelivr.net', 'unpkg.com', 'cdnjs.cloudflare.com',
                      'raw.githubusercontent.com', 'fonts.googleapis.com',
                      'fonts.gstatic.com', 'www.gstatic.com', 'ajax.googleapis.com']) {
    await page.route(`**/${host}/**`, r => r.abort());
  }

  page.on('pageerror', e => report.pageErrors.push({ t: t(), msg: String(e.message).split('\n')[0].slice(0, 200) }));
  page.on('requestfailed', r => report.failedReqs.push({ t: t(), url: r.url().slice(-90), err: (r.failure()||{}).errorText || '' }));
  page.on('response', r => { if (r.status() >= 400) report.failedReqs.push({ t: t(), url: r.url().slice(-90), err: 'HTTP ' + r.status() }); });

  const shot = async (name) => {
    try {
      const { data } = await Promise.race([
        CDP.send('Page.captureScreenshot', { format: 'png' }),
        new Promise((_, rej) => setTimeout(() => rej(new Error('cdp timeout 30s')), 30000)),
      ]);
      fs.writeFileSync(path.join(OUT, name), Buffer.from(data, 'base64'));
      return true;
    } catch (e) { say('SHOT FAILED ' + name); return false; }
  };
  const scaleProbe = async (label) => {
    try {
      const p = await Promise.race([
        page.evaluate(SCALE_PROBE),
        new Promise((_, rej) => setTimeout(() => rej(new Error('PROBE_TIMEOUT_30s')), 30000)),
      ]);
      report.probes[label] = p;
      say('probe ' + label + ': brick=' + p.brickPresent + ' ringScaled=' + (p.brickStatus && p.brickStatus.ringScaled) + ' gs=' + p.gameState);
      flush();
      return p;
    } catch (e) { say('PROBE FAILED ' + label); report.probes[label] = { probeTimeout: true }; flush(); return null; }
  };

  say('SCALE PROBE ' + LABEL + ' ' + URL);
  await page.goto(URL, { waitUntil: 'commit', timeout: 120000 });
  // Wait for the brick (the parse-complete canary) — up to 300s.
  let brickAt = null;
  for (let i = 0; i < 60; i++) {
    await sleep(5000);
    const found = await page.evaluate(() => (typeof window.BANNON_SCALE_2K !== 'undefined')).catch(() => false);
    if (found) { brickAt = t(); say('BRICK PRESENT at ' + brickAt + 's'); break; }
  }
  report.brickAt = brickAt;
  if (!brickAt) say('BRICK NEVER APPEARED in 300s');
  // Menu.
  let menuAt = null;
  for (let i = 0; i < 24; i++) {
    await sleep(5000);
    const mr = await page.evaluate(MENU_READY).catch(() => ({ ready: false }));
    if (mr.ready) { menuAt = t(); say('MENU at ' + menuAt + 's'); break; }
  }
  report.menuAt = menuAt;
  await shot('menu.png');
  await scaleProbe('menu');
  await sleep(3000);
  await scaleProbe('menu+3s');  // the 500ms sweep may still be applying the ring rescale

  // Select.
  try { await page.evaluate(() => { const b = document.getElementById('btnFight'); if (b) b.click(); }); } catch (e) {}
  let selectAt = null;
  for (let i = 0; i < 12; i++) {
    await sleep(2500);
    const sv = await page.evaluate(SELECT_VISIBLE).catch(() => ({ open: false }));
    if (sv.open) { selectAt = t(); say('SELECT open at ' + selectAt + 's'); break; }
  }
  if (!selectAt) {
    try { await page.evaluate(() => { if (typeof openSelect === 'function') openSelect(); }); } catch (e) {}
    for (let i = 0; i < 8; i++) {
      await sleep(2500);
      const sv = await page.evaluate(SELECT_VISIBLE).catch(() => ({ open: false }));
      if (sv.open) { selectAt = t(); say('SELECT open (fn) at ' + selectAt + 's'); break; }
    }
  }
  report.selectAt = selectAt;
  await shot('select.png');
  await sleep(5000);
  // Fight.
  try { await page.evaluate(() => { const s = document.getElementById('csStart'); if (s) s.click(); }); } catch (e) {}
  let fightAt = null;
  for (let i = 0; i < 48; i++) {
    await sleep(2500);
    const gs = await page.evaluate(() => { try { return new Function('return gameState')(); } catch (e) { return null; } }).catch(() => null);
    if (gs === 'fight') { fightAt = t(); say('FIGHT at ' + fightAt + 's'); break; }
  }
  report.fightAt = fightAt;
  await shot('fight-00.png');
  if (fightAt) {
    await sleep(15000); // let models bind
    await shot('fight-15s.png');
    await scaleProbe('fight+15s');
    await sleep(15000);
    await shot('fight-30s.png');
    await scaleProbe('fight+30s');
  }
  flush();
  await ctx.close();
  await browser.close();
  say('DONE ' + LABEL + ' brickAt=' + brickAt + ' menuAt=' + menuAt + ' selectAt=' + selectAt + ' fightAt=' + fightAt +
      ' pageErrors=' + report.pageErrors.length + ' failedReqs=' + report.failedReqs.length);
})().catch(e => { console.error('FATAL: ' + (e && e.stack || e)); process.exit(1); });
