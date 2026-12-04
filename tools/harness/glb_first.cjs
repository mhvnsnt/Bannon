#!/usr/bin/env node
/* glb_first.cjs — OWNER RULE: a real GLB shows first for EVERY character; the procedural Three.js
 * body is legacy fallback only. This harness proves it with real input in headless Chrome.
 *
 *   node tools/harness/glb_first.cjs                       # every roster character
 *   node tools/harness/glb_first.cjs --only BANNON,VIPER   # a subset
 *   node tools/harness/glb_first.cjs --from 0 --to 40      # a shard (run shards in parallel)
 *   node tools/harness/glb_first.cjs --out dir --fight     # also start a match and check in-ring
 *
 * For each character it CLICKS the roster card (real mouse input), waits for the body, and:
 *   - samples EVERY main-scene render from page start: any frame where a fighter's procedural body is
 *     visible without a recorded genuine-failure fallback (BANNON_GLB_FIRST.fallbacks) or an explicit
 *     built-in-body choice (_forceProc) is a VIOLATION — this catches flashes, not just end states;
 *   - asserts the character ended on a bound GLB (or a recorded fallback, reported with its reason);
 *   - records the legacy portrait busts drawn (BANNON_GLB_FIRST.busts);
 *   - writes a frame per character (select screen, and a clean frame with the UI hidden).
 *   --video records the session to a .webm in --out.
 *   --legacy sets window.GLB_FIRST=false (the pre-fix behaviour) to prove the harness catches it.
 * Exit 1 on any violation, any character without a model, or any bust.
 * Chrome: $BANNON_CHROME or /usr/bin/google-chrome. Needs playwright (NODE_PATH ok).
 */
const { chromium } = require('playwright');
const http = require('http'), fs = require('fs'), path = require('path');
const ROOT = path.dirname(path.dirname(__dirname));
const arg = (n, d) => { const i = process.argv.indexOf('--' + n); return i > 0 && process.argv[i+1] ? process.argv[i+1] : d; };
const has = n => process.argv.indexOf('--' + n) > 0;
const sleep = ms => new Promise(r => setTimeout(r, ms));
const OUT = path.resolve(arg('out', path.join(ROOT, 'dist', 'glb_first')));
fs.mkdirSync(OUT, { recursive: true });
const MIME = { '.html':'text/html', '.js':'text/javascript', '.json':'application/json', '.glb':'model/gltf-binary',
  '.png':'image/png', '.jpg':'image/jpeg', '.wasm':'application/wasm', '.css':'text/css' };

function serve(port){
  const srv = http.createServer((req, res) => {
    let p = decodeURIComponent(req.url.split('?')[0]); if (p === '/') p = '/BANNON_v150.html';
    const f = path.join(ROOT, p);
    if (!f.startsWith(ROOT) || !fs.existsSync(f) || fs.statSync(f).isDirectory()){ res.writeHead(404); return res.end('no'); }
    // no Content-Length on purpose: file:// and many CDNs give none, and that is the case that used to
    // trip the stall watchdog into flashing the procedural body.
    res.writeHead(200, { 'Content-Type': MIME[path.extname(f).toLowerCase()] || 'application/octet-stream', 'Cache-Control':'no-cache' });
    fs.createReadStream(f).pipe(res);
  });
  return new Promise(r => srv.listen(port, () => r(srv)));
}

function WATCH(){
  // Sampled AT RENDER TIME: right after every main-scene render, read what was actually drawn. A
  // procedural mesh that is visible during a render — even for one frame — is a violation unless the
  // fighter is a genuine-failure fallback (_glbFallback / _modelFailed) or a chosen built-in body.
  window.__GF = { frames:0, renders:0, violations:[], byName:{}, procFramesAllowed:{} };
  (function tick(){ window.__GF.frames++; requestAnimationFrame(tick); })();
  function check(){
    var G = window.__GF; G.renders++;
    var F = null; try{ F = new Function('return typeof fighters!=="undefined"?fighters:null')(); }catch(e){}
    (F||[]).forEach(function(f){
      if (!f || !f.seg) return;
      var vk = null;
      if (f._bmesh && f._bmesh.visible) vk = '_bmesh';
      var walk = function(k, x){ if (vk || !x) return; if (Array.isArray(x)) { x.forEach(function(y){ walk(k, y); }); return; } if (x.visible) vk = k; };
      for (var k in f.seg){ if (k !== 'aura') walk(k, f.seg[k]); }
      if (!vk) return;
      var n = (f.opts && f.opts.name) || '?';
      if (f._forceProc || f._glbFallback || f._modelFailed){ G.procFramesAllowed[n] = (G.procFramesAllowed[n]||0) + 1; return; }
      G.byName[n] = (G.byName[n]||0) + 1;
      if (G.violations.length < 400) G.violations.push({ name:n, seg:vk, render:G.renders, t:Math.round(performance.now()), hasModel:!!f.model,
        requested:!!f._charModelRequested, state:(function(){ try{ return new Function('return gameState')(); }catch(e){ return null; } })() });
    });
  }
  var armed = false;
  setInterval(function(){
    try{
      // hook the main scene's onBeforeRender (runs inside render, before the draw list is built);
      // previous handlers (the game's GLB-first guard) run FIRST, then we read what will be drawn.
      var main = null; try{ main = new Function('return typeof scene!=="undefined"?scene:null')(); }catch(e){}
      if (main && !(main.onBeforeRender && main.onBeforeRender.__gfCheck)){
        var prev = main.onBeforeRender;
        var w = function(){ var r; if (typeof prev === 'function') r = prev.apply(this, arguments); try{ check(); }catch(e){} return r; };
        w.__gfCheck = 1; w.__glbFirst = prev && prev.__glbFirst; main.onBeforeRender = w; armed = true;
      }
      if (window.BANNON_PERF && window.BANNON_PERF.setTier && !window.__gfTier){ window.BANNON_PERF.setTier(4); window.BANNON_PERF_AUTO=false; window.__gfTier=1; }
    }catch(e){}
  }, 50);
}

(async () => {
  const port = parseInt(arg('port', String(9400 + Math.floor(Math.random()*400))), 10);
  const srv = await serve(port);
  const exe = process.env.BANNON_CHROME || '/usr/bin/google-chrome';
  const browser = await chromium.launch({ executablePath: exe,
    args:['--use-angle=swiftshader','--enable-unsafe-swiftshader','--ignore-gpu-blocklist','--no-sandbox','--disable-dev-shm-usage','--autoplay-policy=no-user-gesture-required'] });
  const ctx = await browser.newContext(has('video') ? { viewport:{ width:412, height:915 }, recordVideo:{ dir:OUT, size:{ width:412, height:915 } } }
                                                  : { viewport:{ width:412, height:915 } });   // --video records the whole session (webm)
  const page = await ctx.newPage();
  const errors = [], warns = [];
  page.on('pageerror', e => { const m = String(e.message).split('\n')[0].slice(0,160); if (!/unsafe aliasing/.test(m)) errors.push(m); });
  page.on('console', m => { const t = m.text(); if (/GLB-FIRST|STALLED/.test(t)) warns.push(t.slice(0,240)); });
  const report = { when:new Date().toISOString(), chrome:exe, characters:[], fails:[] };
  const fail = (what, ev) => report.fails.push({ what, ev });
  const gs = () => page.evaluate(() => { try{ return new Function('return gameState')(); }catch(e){ return null; } }).catch(() => null);
  try{
    await page.addInitScript(WATCH);
    if (has('legacy')) await page.addInitScript(() => { window.GLB_FIRST = false; });   // self-test: the old behaviour MUST fail this harness
    await page.goto(`http://127.0.0.1:${port}/BANNON_v150.html`, { waitUntil:'domcontentloaded', timeout:90000 });
    for (let i = 0; i < 400 && (await gs()) !== 'menu'; i++) await sleep(400);
    await sleep(1500);
    await page.click('#btnFight');                                   // REAL input: QUICK FIGHT
    await page.waitForSelector('#csRoster .csCard', { timeout:30000 });
    await sleep(1500);
    report.table = await page.evaluate(() => window.BANNON_GLB_FIRST ? window.BANNON_GLB_FIRST.table() : null);
    let names = await page.$$eval('#csRoster .csCard', els => els.map(e => e.dataset.porname));
    const only = arg('only', ''); if (only) names = names.filter(n => only.split(',').includes(n));
    const from = parseInt(arg('from', '0'), 10), to = parseInt(arg('to', String(names.length)), 10);
    names = names.slice(from, to);
    for (const name of names){
      const rec = { name };
      try{
        await page.click('#csPlateP1');                              // set the P1 slot
        const card = await page.$(`#csRoster .csCard[data-porname="${name}"]`);
        await card.scrollIntoViewIfNeeded();
        await card.click();                                          // REAL input: pick the character
        const t0 = Date.now(); let st = null;
        while (Date.now() - t0 < 150000){
          st = await page.evaluate(() => window.BANNON_GLB_FIRST.status()[0]).catch(() => null);
          if (st && st.name === name && (st.hasModel || st.fallback || st.failed)) break;
          await sleep(500);
        }
        await sleep(1200);
        st = await page.evaluate(() => window.BANNON_GLB_FIRST.status()[0]).catch(() => null);
        rec.status = st; rec.loadMs = Date.now() - t0;
        const safe = name.replace(/[^A-Z0-9_]/gi, '_');
        await page.screenshot({ path: path.join(OUT, 'select_' + safe + '.png'), timeout:120000 });
        // clean frame: hide the select UI for one shot so the body itself is visible in the contact sheet
        await page.evaluate(() => { const r = document.getElementById('charSelect'); if (r) r.style.visibility = 'hidden'; });
        await sleep(250);
        await page.screenshot({ path: path.join(OUT, 'clean_' + safe + '.png'), timeout:120000 });
        await page.evaluate(() => { const r = document.getElementById('charSelect'); if (r) r.style.visibility = ''; });
        // EVIDENCE CAMERA: the select camera sits behind the crowd, so for the contact sheet render the SAME
        // live scene once from a camera framed on P1's body (restored right after), and read it back.
        const ev = await page.evaluate(() => {
          try{
            const L = n => new Function('return typeof '+n+'!=="undefined"?'+n+':null')();
            const F = L('fighters'), cam = L('camera'), sc = L('scene'), R = L('renderer') || window.renderer;
            const f = F && F[0]; if (!f || !cam || !sc || !R) return null;
            const tgt = f.model || null; const p = new THREE.Vector3();
            if (tgt) tgt.getWorldPosition(p); else { const j = f.worldJoint('pelvis'); p.set(j.x, j.y - 0.9, j.z); }
            let h = null, cy = p.y + 0.95; if (tgt){ const b = new THREE.Box3(); const w = new THREE.Vector3();
              tgt.traverse(o => { if (o.isBone){ o.getWorldPosition(w); b.expandByPoint(w); } });
              if (isFinite(b.max.y)){ h = +(((b.max.y - b.min.y) * 1.18)).toFixed(2); cy = (b.min.y + b.max.y) / 2; p.x = (b.min.x + b.max.x) / 2; p.z = (b.min.z + b.max.z) / 2; } }
            const sp = cam.position.clone(), sq = cam.quaternion.clone(), fov = cam.fov, asp = cam.aspect;
            // stand the camera INSIDE the ring, between him and ring centre, looking back at him (outside
            // the ropes the camera lands in the crowd)
            let dx = -p.x, dz = -p.z; const dl = Math.hypot(dx, dz); if (dl < 0.5){ dx = 0; dz = 1; } else { dx /= dl; dz /= dl; }
            const d = 3.0; cam.fov = 50; cam.updateProjectionMatrix();
            cam.position.set(p.x + dx * d, cy + 0.2, p.z + dz * d);
            cam.lookAt(p.x, cy, p.z);
            const C = window.BANNON_GLB_FIRST; if (C && C.enforce) C.enforce();
            R.render(sc, cam);
            const uri = R.domElement.toDataURL('image/jpeg', 0.85);
            cam.position.copy(sp); cam.quaternion.copy(sq); cam.fov = fov; cam.aspect = asp; cam.updateProjectionMatrix();
            return { uri, boneHeight:h };
          }catch(e){ return { err:String(e.message) }; }
        }).catch(e => ({ err:String(e.message) }));
        if (ev && ev.uri){ fs.writeFileSync(path.join(OUT, 'body_' + safe + '.jpg'), Buffer.from(ev.uri.split(',')[1], 'base64')); rec.boneHeightM = ev.boneHeight; }
        else rec.evidenceErr = ev && ev.err;
        if (!st || st.name !== name) fail('SELECT', name + ': P1 never became this character');
        else if (!st.hasModel && !st.fallback) fail('NO MODEL', name + ' has no GLB after ' + rec.loadMs + 'ms (url ' + st.url + ')');
        else if (st.fallback) fail('FALLBACK', name + ' fell back to the legacy body: ' + st.fallback.why);
        if (st && st.procVisible && !st.fallback && !st.forceProc) fail('PROCEDURAL', name + ' procedural body visible at capture');
      }catch(e){ fail('HARNESS', name + ': ' + String(e.message).split('\n')[0].slice(0,140)); }
      report.characters.push(rec);
      process.stdout.write('.');
    }
    if (has('fight')){
      await page.click('#csStart');                                  // REAL input: FIGHT
      for (let i = 0; i < 100 && (await gs()) !== 'fight'; i++) await sleep(300);
      await sleep(12000);
      await page.screenshot({ path: path.join(OUT, 'fight.png') });
      report.fight = await page.evaluate(() => window.BANNON_GLB_FIRST.status());
      for (const s of report.fight || []) if (!s.hasModel && !s.fallback) fail('NO MODEL (match)', s.name);
    }
    const W = await page.evaluate(() => window.__GF);
    const L = await page.evaluate(() => ({ fallbacks: window.BANNON_GLB_FIRST.fallbacks, busts: window.BANNON_GLB_FIRST.busts, enforced: window.BANNON_GLB_FIRST.enforced, refit: window.BANNON_GLB_FIRST.refit }));
    report.procFrames = { frames: W.frames, renders: W.renders, violationsByName: W.byName, firstViolations: W.violations.slice(0, 20), allowedFallbackFrames: W.procFramesAllowed };
    report.fallbacks = L.fallbacks; report.busts = L.busts; report.renderGuardHides = L.enforced; report.heightRefits = L.refit;
    if (Object.keys(W.byName).length) fail('PROCEDURAL FRAMES', JSON.stringify(W.byName));
    if (L.busts.length) fail('LEGACY BUST', L.busts.map(b => b.key + ':' + b.why).join(', '));
  }catch(e){ fail('HARNESS', String(e.message).split('\n')[0].slice(0,180)); }
  report.pageErrors = errors.slice(0, 30); report.warnings = warns.slice(0, 60);
  try{ await ctx.close(); }catch(e){} try{ await browser.close(); }catch(e){} try{ srv.close(); }catch(e){}
  fs.writeFileSync(path.join(OUT, 'glb_first.json'), JSON.stringify(report, null, 1));
  console.log('\n===== GLB FIRST =====');
  for (const c of report.characters){ const s = c.status || {};
    console.log('  ' + String(c.name).padEnd(20) + (s.hasModel ? 'GLB ' : (s.fallback ? 'FALLBACK ' : 'NONE ')) + String(s.url || '').padEnd(58) + ' ' + (c.loadMs/1000).toFixed(1) + 's'); }
  console.log('  procedural frames: ' + JSON.stringify(report.procFrames && report.procFrames.violationsByName) + '   busts: ' + (report.busts||[]).length);
  if (!report.fails.length) console.log('  PASS — every character showed a real GLB; no procedural body or bust was drawn.');
  else { console.log('  ' + report.fails.length + ' FAILURE(S):'); report.fails.forEach(f => console.log('   ✗ [' + f.what + '] ' + f.ev)); }
  console.log('  report -> ' + path.join(OUT, 'glb_first.json'));
  process.exit(report.fails.length ? 1 : 0);
})();
