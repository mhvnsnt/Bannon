#!/usr/bin/env node
/* zone_truth.cjs — TRIAGE for ZONE_HEIGHT_MISMATCH / TELEPORT / INTERPENETRATION (failure matrix).
 *
 *   node tools/harness/zone_truth.cjs [--chrome /path/to/chrome] [--remote] [--sec 20] [--shots]
 *
 * The failure matrix says: "capture zone, zoneY, _smoothZoneY and _zoneHold together across the
 * transition and determine whether the mismatch persists or is one frame of lag." This does exactly
 * that, and adds the one thing the 100 ms smoke detector cannot give: WHO WROTE IT. `zone` and
 * `zoneY` are turned into accessors on Fighter.prototype before the first fighter is constructed, so
 * every write — constructor included — records the source line that made it. A mismatch episode
 * then carries the line that set `zone` and the line that last set `zoneY`; no theory needed.
 *
 * Per sample (every rAF, after the engine's frame) it records, for every fighter:
 *   zone, zoneY, _smoothZoneY, _zoneHold, root.position.y, RING.floorY, x, z, state,
 *   _entering/_entryPhase, ragdoll, and the lowest skinned-foot bone in world Y.
 * TELEPORT and INTERPENETRATION use the smoke detector's exact thresholds (1.5 m per 100 ms,
 * 0.18 m apart with no grapple) and record the phase/state and the writer when they fire.
 *
 * --remote  serve files absent from a sparse checkout by asking GitHub (`gh api`, raw) for them
 *           at the checkout's HEAD; cached under the OS temp dir and removed on exit.
 * Nothing here changes game state except what a player does (keys) plus ONE scripted walk off the
 * apron to the floor and back, which is the transition the waist-deep complaint is about.
 */
const http = require('http');
const fs = require('fs');
const os = require('os');
const path = require('path');
const { execFileSync, execFile } = require('child_process');
let chromium; try { ({ chromium } = require('playwright')); } catch (e) { ({ chromium } = require(process.env.PW_MODULE || 'playwright')); }

const ROOT = path.dirname(path.dirname(__dirname));
const OUT = path.join(ROOT, 'dist', 'playtest');
const arg = (n, d) => { const i = process.argv.indexOf('--' + n); return i > 0 && process.argv[i+1] ? process.argv[i+1] : d; };
const has = n => process.argv.indexOf('--' + n) > 0;
const sleep = ms => new Promise(r => setTimeout(r, ms));
const MIME = { '.html':'text/html','.js':'text/javascript','.json':'application/json','.glb':'model/gltf-binary',
  '.fbx':'application/octet-stream','.bin':'application/octet-stream','.png':'image/png','.jpg':'image/jpeg',
  '.jpeg':'image/jpeg','.webp':'image/webp','.mp3':'audio/mpeg','.wav':'audio/wav','.ogg':'audio/ogg',
  '.css':'text/css','.svg':'image/svg+xml','.gltf':'model/gltf+json' };

const REMOTE = has('remote');
const CACHE = path.join(os.tmpdir(), 'bannon_zone_truth_cache');
let HEAD = null, REPO = null;
if (REMOTE){
  HEAD = execFileSync('git', ['-C', ROOT, 'rev-parse', 'HEAD']).toString().trim();
  const url = execFileSync('git', ['-C', ROOT, 'remote', 'get-url', 'origin']).toString().trim();
  REPO = url.replace(/^.*github\.com[:/]/, '').replace(/\.git$/, '');
  fs.mkdirSync(CACHE, { recursive: true });
}
const remoteStats = { hits: 0, miss: 0 };
function fetchRemote(rel){
  return new Promise(res => {
    const dst = path.join(CACHE, rel.replace(/[\/]/g, '__'));
    if (fs.existsSync(dst)) return res(dst);
    execFile('gh', ['api', '-H', 'Accept: application/vnd.github.raw', `repos/${REPO}/contents/${encodeURI(rel)}?ref=${HEAD}`],
      { encoding: 'buffer', maxBuffer: 200 * 1024 * 1024 }, (err, stdout) => {
        if (err || !stdout || !stdout.length){ remoteStats.miss++; return res(null); }
        try{ fs.mkdirSync(CACHE, { recursive:true }); fs.writeFileSync(dst, stdout); }catch(e){ return res(null); } remoteStats.hits++; res(dst);
      });
  });
}
function serve(port){
  const srv = http.createServer(async (req, res) => {
    let p = decodeURIComponent(req.url.split('?')[0]); if (p === '/') p = '/BANNON_v150.html';
    let f = path.join(ROOT, p);
    if (!f.startsWith(ROOT)){ res.writeHead(404); return res.end('no'); }
    if ((!fs.existsSync(f) || fs.statSync(f).isDirectory()) && REMOTE) f = await fetchRemote(p.replace(/^\//, ''));
    if (!f || !fs.existsSync(f) || fs.statSync(f).isDirectory()){ res.writeHead(404); return res.end('no'); }
    res.writeHead(200, { 'Content-Type': MIME[path.extname(p).toLowerCase()] || 'application/octet-stream',
                         'Access-Control-Allow-Origin':'*', 'Cache-Control':'no-cache' });
    fs.createReadStream(f).pipe(res);
  });
  return new Promise(r => srv.listen(port, () => r(srv)));
}

function PROBE(){
  const Z = window.__ZT = { armed:false, writes:[], samples:0, episodes:[], teleports:[], interpen:[], series:[], t0:performance.now() };
  const site = () => {
    const st = String(new Error().stack || '').split('\n').slice(3, 7)
      .map(l => { const m = l.match(/BANNON_v150\.html:(\d+)/); const fn = (l.match(/at ([^ (]+)/)||[])[1]; return m ? (fn ? fn + '@' : '') + m[1] : null; })
      .filter(Boolean);
    return st.join(' < ');
  };
  const arm = () => {
    if (Z.armed) return;
    let Fi; try { Fi = new Function('return typeof Fighter!=="undefined"?Fighter:null')(); } catch(e){}
    if (!Fi || !Fi.prototype) return;
    ['zone', 'zoneY'].forEach(k => {
      const store = '__zt_' + k;
      Object.defineProperty(Fi.prototype, k, { configurable:true, enumerable:true,
        get(){ return this[store]; },
        set(v){
          if (this[store] !== v){
            const w = { t:+((performance.now()-Z.t0)/1000).toFixed(3), who:(this.opts&&this.opts.name)||'?', k, from:this[store], to:v, at:site() };
            this['__zt_w_' + k] = w;
            if (Z.writes.length < 4000) Z.writes.push(w);
          }
          Object.defineProperty(this, store, { value:v, writable:true, configurable:true, enumerable:false });
        } });
    });
    // --trace-z: who moves a walkout body while it is on the apron (climb phase), and who moves a fighter
    // that BANNON_ENTRANCE_SEQ.hold() parked behind the curtain (the TELEPORT / INTERPENETRATION triage)
    if (window.__ZT_TRACE_Z){
      Z.zWrites = {};
      Object.defineProperty(Fi.prototype, 'z', { configurable:true, enumerable:true,
        get(){ return this.__zt_z; },
        set(v){
          const _tag = this._entryPhase === 'APRON' ? 'apron-climb' : (this.__seqHold ? 'held-behind-curtain' : null);
          if (_tag && this.__zt_z !== undefined && Math.abs(v - this.__zt_z) > 1e-4){
            const key = _tag + ' | ' + site(); const e = Z.zWrites[key] || (Z.zWrites[key] = { n:0, sum:0 }); e.n++; e.sum += (v - this.__zt_z);
          }
          Object.defineProperty(this, '__zt_z', { value:v, writable:true, configurable:true, enumerable:false });
        } });
    }
    Z.armed = true;
  };
  arm(); const iv = setInterval(() => { arm(); if (Z.armed) clearInterval(iv); }, 5);

  const ZY = () => window.ZONE_Y || { RING:0, APRON:0, FLOOR:-0.85 };
  const prev = new WeakMap(); let lastT = 0;
  const footY = f => {
    try{
      if (!f.model) return null; let lo = Infinity;
      f.model.traverse(o => { if (o.isBone && /(Foot|ToeBase)$/i.test(o.name)){ const v = new o.position.constructor(); o.getWorldPosition(v); if (v.y < lo) lo = v.y; } });
      return isFinite(lo) ? +lo.toFixed(3) : null;
    }catch(e){ return null; }
  };
  (function tick(){
    requestAnimationFrame(tick);
    let F; try { F = new Function('return typeof fighters!=="undefined"?fighters:null')(); } catch(e){}
    let gs; try { gs = new Function('return gameState')(); } catch(e){}
    if (!F || F.length < 2 || gs !== 'fight') return;
    const now = performance.now(), t = +((now - Z.t0)/1000).toFixed(3);
    let R; try { R = new Function('return typeof RING!=="undefined"?RING:null')(); } catch(e){}
    const floorY = (R && R.floorY) || 0;
    Z.samples++;
    const rows = [];
    for (const f of F){
      if (!f) continue;
      const nm = (f.opts && f.opts.name) || '?';
      const exp = ZY()[f.zone];
      const row = { t, nm, zone:f.zone, zoneY:+(+f.zoneY||0).toFixed(3), smooth:f._smoothZoneY==null?null:+f._smoothZoneY.toFixed(3),
        hold:f._zoneHold, rootY:f.root?+f.root.position.y.toFixed(3):null, floorY, x:+(+f.x).toFixed(2), z:+(+f.z).toFixed(2),
        state:f.state, entering:!!f._entering, entryPhase:f._entryPhase||null, ragdoll:!!f.ragdoll, footY:footY(f) };
      rows.push(row);
      if (exp !== undefined && isFinite(f.zoneY) && Math.abs(f.zoneY - exp) > 0.35){
        let ep = Z.episodes.find(e => e.nm === nm && e.open);
        if (!ep){ ep = { nm, open:true, start:t, end:t, frames:0, first:row, zoneWrite:f.__zt_w_zone||null, zoneYWrite:f.__zt_w_zoneY||null }; Z.episodes.push(ep); }
        ep.end = t; ep.frames++; ep.last = row;
      } else {
        const ep = Z.episodes.find(e => e.nm === nm && e.open); if (ep){ ep.open = false; ep.closedBy = { zoneWrite:f.__zt_w_zone||null, zoneYWrite:f.__zt_w_zoneY||null, row }; }
      }
      // THE VISIBLE SYMPTOM: standing inside the ropes with the body root below the mat.
      { let AH=3.2, AZ=2.2; try{ AH=new Function('return ARENA_HALF')(); AZ=new Function('return ARENA_HALF_Z')(); }catch(e){}
        if (!window.__ZT_SCRIPTED && row.rootY != null && !f.ragdoll && !(f.airLift>0) && Math.abs(f.x) <= AH && Math.abs(f.z) <= AZ && row.rootY < floorY - 0.15){
          Z.belowMat = Z.belowMat || []; if (Z.belowMat.length < 400) Z.belowMat.push(row); } }
      // smoke's TELEPORT, same 100 ms window
      const pv = prev.get(f);
      if (!pv || now - pv.t >= 100){
        if (pv){ const d = Math.hypot(f.x-pv.x, f.z-pv.z);
          if (d > 1.5 && Z.teleports.length < 200) Z.teleports.push({ t, nm, d:+d.toFixed(2), from:[+pv.x.toFixed(2),+pv.z.toFixed(2)], to:[row.x,row.z], state:f.state, prevState:pv.state, held:!!f.__seqHold, prevHeld:!!pv.held, prevEntering:!!pv.entering, entering:row.entering, entryPhase:row.entryPhase, zone:f.zone }); }
        prev.set(f, { t:now, x:f.x, z:f.z, state:f.state, held:!!f.__seqHold, entering:!!f._entering });
      }
    }
    if (F[0] && F[1]){ const a=F[0], b=F[1]; const d = Math.hypot(a.x-b.x, a.z-b.z);
      if (isFinite(d) && d < 0.18 && !a.grappling && !b.grappling && Z.interpen.length < 200)
        Z.interpen.push({ t, d:+d.toFixed(3), a:[+a.x.toFixed(2),+a.z.toFixed(2),a.state,a.__seqHold?'held':'',a._entering?'entering':'',a.model?(a.model.visible?'vis':'hidden'):''], b:[+b.x.toFixed(2),+b.z.toFixed(2),b.state,b.__seqHold?'held':'',b._entering?'entering':'',b.model?(b.model.visible?'vis':'hidden'):''] }); }
    if (now - lastT > 50){ lastT = now; if (Z.series.length < 6000) Z.series.push(...rows); }
  })();
}

(async () => {
  const port = parseInt(arg('port', String(9500 + Math.floor(Math.random()*300))), 10);
  const SEC = parseFloat(arg('sec', '20'));
  fs.mkdirSync(OUT, { recursive: true });
  const srv = await serve(port);
  const browser = await chromium.launch({ executablePath: arg('chrome', process.env.BANNON_CHROMIUM || (require('fs').existsSync('/opt/pw-browsers/chromium-1194/chrome-linux/chrome') ? '/opt/pw-browsers/chromium-1194/chrome-linux/chrome' : undefined)),
    args:['--use-gl=angle','--use-angle=swiftshader','--enable-unsafe-swiftshader','--no-sandbox','--no-proxy-server','--proxy-bypass-list=<-loopback>'] });
  const page = await browser.newPage({ viewport:{ width:412, height:915 } });
  const errors = []; page.on('pageerror', e => errors.push(String(e.message).split('\n')[0].slice(0,160)));
  const gs = () => page.evaluate(() => { try{ return new Function('return gameState')(); }catch(e){ return null; } }).catch(() => null);
  const waitFor = async (pred, ms) => { const end = Date.now()+ms; while (Date.now() < end){ try{ if (await pred()) return true; }catch(e){} await sleep(300); } return false; };
  const shot = async n => { if (has('shots')) try{ await page.screenshot({ path: path.join(OUT, 'zone_truth_'+n+'.png') }); }catch(e){} };
  const report = { when:new Date().toISOString(), head: HEAD };
  let climbShot = null;
  try{
    if (has('trace-z')) await page.addInitScript(() => { window.__ZT_TRACE_Z = true; });
    await page.addInitScript(PROBE);
    await page.goto(`http://127.0.0.1:${port}/BANNON_v150.html`, { waitUntil:'domcontentloaded', timeout:120000 });
    report.menu = await waitFor(async () => (await gs()) === 'menu', 180000);
    await page.evaluate(() => { try{ if (window.BANNON_PERF && window.BANNON_PERF.setTier){ window.BANNON_PERF.setTier(4); window.BANNON_PERF_AUTO=false; } }catch(e){} });
    await page.evaluate(() => { const b = document.getElementById('btnFight'); if (b) b.click(); });
    await waitFor(() => page.evaluate(() => { const s = document.getElementById('csStart'); return !!(s && s.offsetParent !== null); }), 30000);
    await page.evaluate(() => { const s = document.getElementById('csStart'); if (s) s.click(); });
    report.fight = await waitFor(async () => (await gs()) === 'fight', 60000);
    report.armed = await page.evaluate(() => window.__ZT && window.__ZT.armed);
    // --climbshot: DEBUG VIEW of the walkout climb. 0.25 s after the walker reaches the APRON phase, pin a
    // side camera on the apron edge, hide his GLB and show the built-in procedural body (which is drawn at
    // the body root, i.e. where the engine believes he is), and take one frame. Debug view, labelled as such.
    if (has('climbshot')) climbShot = (async () => {
      const end = Date.now() + 90000; let seenAt = 0;
      while (Date.now() < end){
        const ph = await page.evaluate(() => { try{ const f = new Function('return fighters')()[0]; return f && f._entryPhase; }catch(e){ return null; } }).catch(() => null);
        if (ph === 'APRON' && !seenAt) seenAt = Date.now();
        if (seenAt && Date.now() - seenAt >= 250){
          const at = await page.evaluate(() => { try{
            const R = new Function('return renderer')(), cam = new Function('return camera')(), f = new Function('return fighters')()[0];
            const orig = R.render.bind(R); const save = { p: cam.position.clone(), q: cam.quaternion.clone(), fov: cam.fov };
            const segVis = {}; if (f.seg) for (const k in f.seg) if (f.seg[k]){ segVis[k] = f.seg[k].visible; f.seg[k].visible = true; }
            const mv = f.model ? f.model.visible : null; if (f.model) f.model.visible = false;
            window.__ZT_CLIMB_RESTORE = () => { R.render = orig; cam.position.copy(save.p); cam.quaternion.copy(save.q); cam.fov = save.fov; cam.updateProjectionMatrix();
              if (f.seg) for (const k in segVis) if (f.seg[k]) f.seg[k].visible = segVis[k]; if (f.model && mv != null) f.model.visible = mv; };
            R.render = function(sc, c){ if (c === cam){ cam.position.set(6.5, 0.7, f.z + 0.05); cam.fov = 40; cam.updateProjectionMatrix(); cam.lookAt(0, -0.2, f.z); cam.updateMatrixWorld();
              if (f.seg) for (const k in f.seg) if (f.seg[k]) f.seg[k].visible = true; if (f.model) f.model.visible = false; } return orig(sc, c); };
            return { z:+f.z.toFixed(2), rootY:f.root?+f.root.position.y.toFixed(3):null, zone:f.zone, phase:f._entryPhase };
          }catch(e){ return { err:String(e) }; } });
          await sleep(400);
          const at2 = await page.evaluate(() => { const f = new Function('return fighters')()[0]; return { z:+f.z.toFixed(2), rootY:f.root?+f.root.position.y.toFixed(3):null, zone:f.zone, phase:f._entryPhase }; }).catch(() => null);
          await shot('6_climb_debug');
          await page.evaluate(() => { try{ window.__ZT_CLIMB_RESTORE && window.__ZT_CLIMB_RESTORE(); }catch(e){} });
          return { atSet: at, atShot: at2 };
        }
        await sleep(60);
      }
      return { err:'walker never reached the APRON phase' };
    })();
    await sleep(SEC * 1000 * 0.5); await shot('1_settled');
    // ONE scripted ring exit: walk the player straight out past the apron to the floor and back in.
    // Keys only — the zone system has to do the rest the way it does for a human.
    report.walkout = await page.evaluate(async () => {
      const F = new Function('return fighters')(); const f = F[0]; const out = { before:{x:f.x,z:f.z,zone:f.zone} };
      return out; });
    const hold = async (k, ms) => { await page.evaluate(x => dispatchEvent(new KeyboardEvent('keydown',{key:x,bubbles:true})), k); await sleep(ms);
      await page.evaluate(x => dispatchEvent(new KeyboardEvent('keyup',{key:x,bubbles:true})), k); };
    await hold('d', SEC * 1000 * 0.25); await shot('2_walk_out');
    await hold('a', SEC * 1000 * 0.25); await shot('3_walk_back');
    // FLOOR STANDING: put P1 outside the ropes through the engine's OWN zone resolver
    // (_autoZoneFromPosition, the path the hysteresis patch owns), let him stand, and measure where
    // the body root, the physics feet and the drawn GLB feet are against the arena floor (ZONE_Y.FLOOR).
    const floorProbe = () => page.evaluate(() => {
      const f = new Function('return fighters')()[0]; const R = new Function('return RING')();
      let glbFoot = null; try{ if (f.model){ let lo=Infinity; f.model.updateMatrixWorld(true); f.model.traverse(o => { if (o.isBone && /(Foot|ToeBase)$/i.test(o.name)){ const v=new o.position.constructor(); o.getWorldPosition(v); if (v.y<lo) lo=v.y; } }); glbFoot = isFinite(lo)?+lo.toFixed(3):null; } }catch(e){}
      let physFoot = null; try{ physFoot = +Math.min(f.worldJoint('footL').y, f.worldJoint('footR').y).toFixed(3); }catch(e){}
      return { zone:f.zone, zoneY:f.zoneY, smooth:f._smoothZoneY, state:f.state, rootY:f.root?+f.root.position.y.toFixed(3):null,
               floorY:R.floorY, zoneFloor:(window.ZONE_Y||{}).FLOOR, physFoot, glbFoot, modelY:f.model?+f.model.position.y.toFixed(3):null, x:f.x, z:f.z };
    });
    // the scenario TELEPORTS him (x set directly), so the in-ring-below-mat symptom counter is paused for
    // it: an ease that follows a harness teleport is the harness's doing, not the game's.
    await page.evaluate(() => { window.__ZT_SCRIPTED = true; });
    await page.evaluate(() => { const F = new Function('return fighters')(); const f = F[0]; const AH = new Function('return ARENA_HALF')();
      f.x = AH + 1.6; f.z = 0; f.vx = 0; f.vz = 0; f.state = 'idle'; f.stateTime = 0; if (F[1]){ F[1].x = -2.4; F[1].z = 1.4; }
      // AH+1.6 is past updateZone's FLOOR 'near the apron' band (AH+0.45..AH+1.3), so a stray push cannot start
      // a climb back in mid-measurement; the opponent is parked across the ring so he cannot knock him over.
      f._autoZoneFromPosition(); });
    await sleep(3000); report.floorStand = await floorProbe(); await shot('4_floor_stand');
    // SIDE VIEW of the same moment: the game camera follows the action and is often occluded, so for the
    // evidence frame ONLY, pin a camera level with the arena floor beside him (wraps renderer.render; the
    // game's own camera is restored after). Ring apron edge and arena floor are both in frame.
    if (has('shots')){
      await page.evaluate(() => { try{
        const R = new Function('return renderer')(), cam = new Function('return camera')(), f = new Function('return fighters')()[0];
        if (!R || !cam || R.__ztWrapped) return; const orig = R.render.bind(R); R.__ztWrapped = true;
        const save = { p: cam.position.clone(), q: cam.quaternion.clone(), fov: cam.fov };
        window.__ZT_CAM_RESTORE = () => { R.render = orig; R.__ztWrapped = false; cam.position.copy(save.p); cam.quaternion.copy(save.q); cam.fov = save.fov; cam.updateProjectionMatrix(); };
        R.render = function(sc, c){ if (c === cam){ cam.position.set(f.x + 0.2, -0.35, f.z + 3.4); cam.fov = 50; cam.updateProjectionMatrix(); cam.lookAt(f.x - 0.5, -0.1, f.z); cam.updateMatrixWorld(); } return orig(sc, c); };
      }catch(e){} });
      await sleep(1200); await shot('4b_floor_stand_side');
      await page.evaluate(() => { try{ window.__ZT_CAM_RESTORE && window.__ZT_CAM_RESTORE(); }catch(e){} });
    }
    await page.evaluate(() => { const f = new Function('return fighters')()[0]; f.x = 1.0; f.z = 0; f.state='idle'; f._autoZoneFromPosition(); });
    await sleep(2500); report.ringStand = await floorProbe(); await shot('5_ring_stand');
    report.walkout.after = await page.evaluate(() => { const f = new Function('return fighters')()[0]; return { x:f.x, z:f.z, zone:f.zone }; });
  }catch(e){ report.harnessError = String(e && e.message).split('\n')[0]; }
  if (climbShot) try{ report.climbShot = await climbShot; }catch(e){ report.climbShot = { err:String(e) }; }
  const Z = await page.evaluate(() => window.__ZT).catch(() => null);
  try{ await browser.close(); }catch(e){} try{ srv.close(); }catch(e){}
  if (REMOTE) try{ fs.rmSync(CACHE, { recursive:true, force:true }); }catch(e){}
  process.on('exit', () => { if (REMOTE) try{ fs.rmSync(CACHE, { recursive:true, force:true }); }catch(e){} });
  Object.assign(report, { errors: errors.slice(0, 20), remote: REMOTE ? remoteStats : null });
  if (Z){
    report.samples = Z.samples; report.episodes = Z.episodes.map(e => ({ ...e, open:undefined }));
    report.teleports = Z.teleports; report.interpen = Z.interpen; report.belowMat = Z.belowMat || [];
    report.zoneWriters = {}; for (const w of Z.writes){ const key = w.k+' '+String(w.from)+'->'+String(w.to)+' @ '+w.at; report.zoneWriters[key] = (report.zoneWriters[key]||0)+1; }
    report.writes = Z.writes.slice(0, 400); report.zWrites = Z.zWrites || null; report.series = Z.series;
  }
  const tag = arg('tag', 'run');
  fs.writeFileSync(path.join(OUT, 'zone_truth_' + tag + '.json'), JSON.stringify(report, null, 1));
  console.log('===== ZONE TRUTH (' + tag + ') =====');
  console.log('menu', report.menu, 'fight', report.fight, 'armed', report.armed, 'samples', report.samples, 'errors', (report.errors||[]).length, report.harnessError||'');
  console.log('ZONE_HEIGHT_MISMATCH episodes:', (report.episodes||[]).length);
  for (const e of (report.episodes||[]).slice(0, 12)) console.log('  ' + e.nm + ' ' + e.start + '..' + e.end + 's frames=' + e.frames + ' zone=' + e.first.zone + ' zoneY=' + e.first.zoneY +
    ' entering=' + e.first.entering + '/' + e.first.entryPhase + '\n     zone set by: ' + JSON.stringify(e.zoneWrite) + '\n     zoneY last set by: ' + JSON.stringify(e.zoneYWrite));
  console.log('TELEPORT (>1.5m/100ms):', (report.teleports||[]).length); for (const t of (report.teleports||[]).slice(0, 12)) console.log('  ' + JSON.stringify(t));
  console.log('INTERPENETRATION (<0.18m, no grapple):', (report.interpen||[]).length); for (const t of (report.interpen||[]).slice(0, 6)) console.log('  ' + JSON.stringify(t));
  console.log('IN-RING BELOW MAT (inside ropes, not ragdoll/air, root < mat-0.15):', (report.belowMat||[]).length, 'samples; worst root', (report.belowMat||[]).reduce((m,r)=>Math.min(m,r.rootY), 0));
  for (const r of (report.belowMat||[]).slice(0, 8)) console.log('  ' + JSON.stringify(r));
  if (report.climbShot) console.log('CLIMB DEBUG SHOT:', JSON.stringify(report.climbShot));
  console.log('FLOOR STAND:', JSON.stringify(report.floorStand)); console.log('RING STAND :', JSON.stringify(report.ringStand));
  if (report.zWrites){ console.log('z writers on a walkout body (apron climb) or a fighter held behind the curtain (BANNON_ENTRANCE_SEQ hold):'); Object.entries(report.zWrites).sort((a,b)=>Math.abs(b[1].sum)-Math.abs(a[1].sum)).slice(0,12).forEach(([k,v]) => console.log('  n=' + v.n + ' dz=' + v.sum.toFixed(3) + '  ' + k)); }
  console.log('zone/zoneY writers:'); Object.entries(report.zoneWriters||{}).sort((a,b)=>b[1]-a[1]).slice(0, 30).forEach(([k,v]) => console.log('  ' + String(v).padStart(5) + '  ' + k));
  console.log('report -> ' + path.join(OUT, 'zone_truth_' + tag + '.json'));
})();
