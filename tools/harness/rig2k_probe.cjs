#!/usr/bin/env node
/* rig2k_probe.cjs — WHAT DOES A 2K-RIGGED FIGHTER ACTUALLY DO IN A MATCH. Measured, not inferred.
 *
 *   node tools/harness/rig2k_probe.cjs [--p1 STING] [--p2 VIPER] [--seconds 5] [--out dir] [--shot]
 *
 * For each fighter: which GLB bound, the model container's world transform, the WORLD position of
 * the 2K joints (J_Root, J_Hips, J_Head, J_Foot_L/R) — or the Mixamo ones for a Mixamo rig — the
 * lowest and highest CPU-skinned vertex of the drawn body (SkinnedMesh.boneTransform, so it is the
 * surface the GPU draws, not a bone), and how many bones are actually being driven between two
 * samples. A rig that holds its bind pose shows 0 driven bones; a skeleton folded through the hips
 * shows a head joint below the hips joint. --shot writes a close frame of fighter 0.
 */
'use strict';
const fs = require('fs'), path = require('path'), http = require('http');
const { chromium } = require('playwright');
const ROOT = path.dirname(path.dirname(__dirname));
const argv = process.argv.slice(2);
const str = (f, d) => { const i = argv.indexOf('--' + f); return i >= 0 ? argv[i + 1] : d; };
const num = (f, d) => +str(f, d) || d;
const has = f => argv.includes('--' + f);
const OUT = path.resolve(str('out', path.join(ROOT, 'dist/playtest/rig2k')));
const MIME = { '.html':'text/html', '.js':'application/javascript', '.json':'application/json', '.glb':'model/gltf-binary',
  '.png':'image/png', '.jpg':'image/jpeg', '.webp':'image/webp', '.wasm':'application/wasm', '.css':'text/css', '.mp4':'video/mp4', '.webm':'video/webm' };
const sleep = ms => new Promise(r => setTimeout(r, ms));
function serve(port){
  const srv = http.createServer((req, res) => {
    let p = decodeURIComponent(req.url.split('?')[0]); if (p === '/') p = '/BANNON_v150.html';
    const f = path.join(ROOT, p);
    if (!f.startsWith(ROOT) || !fs.existsSync(f) || fs.statSync(f).isDirectory()){ res.writeHead(404); return res.end('no'); }
    res.writeHead(200, { 'Content-Type': MIME[path.extname(f).toLowerCase()] || 'application/octet-stream', 'Cache-Control': 'no-cache' });
    fs.createReadStream(f).pipe(res);
  });
  return new Promise(r => srv.listen(0, () => r(srv)));
}
function probe(){
  const F = new Function('return typeof fighters!=="undefined"?fighters:[]')();
  const V = () => new THREE.Vector3();
  const KEYS2K = ['J_Root','J_Hips','J_Head','J_Foot_L','J_Foot_R','J_Knee_L','J_Wrist_L'];
  const KEYSMX = ['Hips','Head','LeftFoot','RightFoot','LeftLeg','LeftHand'];
  return F.slice(0, 2).map((f, idx) => {
    if (!f || !f.model) return { idx, name: f && f.name, err: 'no model bound' };
    const m = f.model; m.updateMatrixWorld(true);
    const bones = {}; const skins = [];
    m.traverse(o => { if (o.isBone) bones[o.name] = o; if (o.isSkinnedMesh) skins.push(o); });
    const is2K = !!bones.J_Hips;
    const want = is2K ? KEYS2K : KEYSMX;
    const find = n => bones[n] || Object.values(bones).find(b => b.name.replace(/^mixamorig:?/, '') === n);
    const jw = {}; want.forEach(n => { const b = find(n); if (b){ const v = V().setFromMatrixPosition(b.matrixWorld); jw[n] = [+v.x.toFixed(3), +v.y.toFixed(3), +v.z.toFixed(3)]; } });
    // drawn surface: CPU-skin a sample of the biggest skinned mesh
    let body = skins[0]; skins.forEach(s => { if (s.geometry.attributes.position.count > body.geometry.attributes.position.count) body = s; });
    let lo = Infinity, hi = -Infinity, n = 0;
    if (body){ const pos = body.geometry.attributes.position, step = Math.max(1, Math.floor(pos.count / 1500)), v = V();
      for (let i = 0; i < pos.count; i += step){ v.fromBufferAttribute(pos, i); body.boneTransform(i, v); v.applyMatrix4(body.matrixWorld); lo = Math.min(lo, v.y); hi = Math.max(hi, v.y); n++; } }
    const ws = V(), wq = new THREE.Quaternion(), wsc = V(); m.matrixWorld.decompose(ws, wq, wsc);
    const snap = {}; Object.values(bones).forEach(b => snap[b.uuid] = b.quaternion.toArray());
    return { idx, name: f.name, url: f._modelUrl || f.modelUrl || (m.userData && m.userData.url) || null, is2K, nBones: Object.keys(bones).length,
      nSkins: skins.length, bodyMesh: body && body.name, container: { pos: ws.toArray().map(x => +x.toFixed(3)), scale: +wsc.y.toFixed(4), quat: wq.toArray().map(x => +x.toFixed(3)) },
      joints: jw, drawn: { lowY: +lo.toFixed(3), highY: +hi.toFixed(3), height: +(hi - lo).toFixed(3), sampled: n },
      fighter: { x: +f.x.toFixed(2), y: +(f.y || 0).toFixed(2), z: +f.z.toFixed(2), state: f.state,
        attackFields: Object.keys(f).filter(k => /attack|stateTime|phase|move|cool|recover/i.test(k)).slice(0, 30).reduce((o, k) => { const v = f[k];
          o[k] = (v === null || typeof v !== 'object') ? (typeof v === 'number' ? +v.toFixed(3) : v) : (v.name || v.id || ('{' + Object.keys(v).slice(0, 8).join(',') + '}')); return o; }, {}) }, _snap: snap };
  });
}
(async () => {
  const srv = await serve(0); const port = srv.address().port;
  const exe = process.env.BANNON_CHROMIUM || (fs.existsSync('/opt/pw-browsers/chromium-1194/chrome-linux/chrome') ? '/opt/pw-browsers/chromium-1194/chrome-linux/chrome' : undefined);
  const browser = await chromium.launch({ executablePath: exe, args: ['--use-gl=swiftshader', '--enable-webgl', '--ignore-gpu-blocklist'] });
  const page = await browser.newPage({ viewport: { width: 900, height: 600 } });
  const errs = [], firstLog = [], t0 = Date.now();
  const seenMsg = new Set();
  page.on('pageerror', e => { errs.push(String(e.message).slice(0, 200)); const k = 'P' + String(e.message).slice(0, 80); if (!seenMsg.has(k) && firstLog.length < 60){ seenMsg.add(k); firstLog.push({ t: (Date.now() - t0) / 1000, kind: 'pageerror', msg: String(e.message).slice(0, 300), stack: String(e.stack || '').split('\n').slice(0, 6).join(' | ').slice(0, 1200) }); } });
  page.on('console', m => { const ty = m.type(); const k = 'C' + m.text().slice(0, 80); if ((ty === 'error' || ty === 'warning') && !seenMsg.has(k) && firstLog.length < 60){ seenMsg.add(k); firstLog.push({ t: (Date.now() - t0) / 1000, kind: ty, msg: m.text().slice(0, 400), url: (m.location() || {}).url }); } });
  // RAPIER TRAP RECORDER: a Rust panic inside a try{}catch(e){} leaves the world borrowed forever and the
  // only visible symptom is the NEXT call's "recursive use of an object". Record the FIRST throw from any
  // World / RigidBody / Collider method (swallowed or not), with its stack, then rethrow unchanged.
  await page.addInitScript(() => {
    window.__rapierFirst = null; window.__rapierThrows = 0;
    let _R;
    Object.defineProperty(window, 'RAPIER', { configurable: true, get(){ return _R; }, set(v){ _R = v;
      try { ['World', 'RigidBody', 'Collider', 'ImpulseJoint'].forEach(cn => { const C = v && v[cn]; if (!C || !C.prototype) return;
        Object.getOwnPropertyNames(C.prototype).forEach(k => { const d = Object.getOwnPropertyDescriptor(C.prototype, k);
          if (!d || typeof d.value !== 'function' || k === 'constructor') return; const fn = d.value;
          C.prototype[k] = function(){ try { return fn.apply(this, arguments); } catch (e) { window.__rapierThrows++;
            if (!window.__rapierFirst) window.__rapierFirst = { at: performance.now() / 1000, method: cn + '.' + k, msg: String(e && e.message || e).slice(0, 200),
              stack: String(e && e.stack || '').split('\n').slice(0, 10).join(' | ').slice(0, 1500), gameState: (function(){ try { return new Function('return gameState')(); } catch (_) { return null; } })() };
            throw e; } }; }); }); } catch (e) {} } });
  });
  await page.goto(`http://127.0.0.1:${port}/BANNON_v150.html`, { waitUntil: 'domcontentloaded', timeout: 60000 });
  const gs = () => page.evaluate(() => { try { return new Function('return gameState')(); } catch (e) { return null; } }).catch(() => null);
  for (let i = 0; i < 300 && (await gs()) !== 'menu'; i++) await sleep(400);
  await page.evaluate(a => { window.__SEQ_SKIP_ALL = true; window.MATCH_SETUP = { p1Name: a[0], p2Name: a[1], p1Control: a[2] ? 'CPU' : 'YOU', p2Control: 'CPU' }; startFight(); }, [str('p1', 'STING'), str('p2', 'VIPER'), has('cpu')]);
  for (let i = 0; i < 90 && (await gs()) !== 'fight'; i++) await sleep(400);
  await page.evaluate(() => { try { if (window.BANNON_WALKOUT && window.BANNON_WALKOUT.skip) window.BANNON_WALKOUT.skip(); } catch (e) {} });
  for (let i = 0; i < 80; i++){ const ok = await page.evaluate(() => { const F = new Function('return typeof fighters!=="undefined"?fighters:[]')(); return F.length >= 2 && F[0].model && F[1].model; }); if (ok) break; await sleep(500); }
  await sleep(num('seconds', 5) * 1000);
  // --poison: make the live Rapier world behave exactly like a panicked one (every step() throws the
  // wasm-bindgen aliasing error, for ever). PROVES the recovery path: the match must keep running.
  let poison = null;
  if (has('poison')){
    poison = await page.evaluate(() => { const w = window.__bpw; if (!w) return { armed: false, why: 'no Rapier world (Rapier off?)' };
      w.step = function(){ throw new Error('recursive use of an object detected which would lead to unsafe aliasing in rust'); };
      window.__poisonedWorld = w; return { armed: true }; });
    await sleep(2500);
    Object.assign(poison, await page.evaluate(() => ({ dead: window.__bpwDead || 0, rebuilt: !!(window.__bpw && window.__bpw !== window.__poisonedWorld) })));
  }
  const a = await page.evaluate(probe);
  await sleep(700);
  const b = await page.evaluate(probe);
  const rows = a.map((r, i) => { if (r.err) return r; const s2 = b[i] && b[i]._snap || {}; let driven = 0;
    for (const k in r._snap){ const q1 = r._snap[k], q2 = s2[k]; if (q2 && Math.abs(q1[0]*q2[0]+q1[1]*q2[1]+q1[2]*q2[2]+q1[3]*q2[3]) < 0.99995) driven++; }
    delete r._snap; r.bonesDrivenBetweenSamples = driven; return r; });
  fs.mkdirSync(OUT, { recursive: true });
  if (has('shot')){
    await page.evaluate(() => { const F = new Function('return fighters')(); const f = F[0]; window.__camShot = { px: f.x + 2.2, py: 1.35, pz: f.z + 2.4, lx: f.x, ly: 0.95, lz: f.z, speed: 30, w: 1 }; });
    await sleep(1500); await page.screenshot({ path: path.join(OUT, 'fighter0.png') });
  }
  // --frames N: N broadcast-camera frames of the live fight, one every --every seconds (default 2.5).
  const NF = num('frames', 0), EV = num('every', 2.5), fight = [];
  if (NF){ await page.evaluate(() => { window.__camShot = null; });
    for (let k = 0; k < NF; k++){ await sleep(EV * 1000);
      const file = path.join(OUT, 'fight_' + String(k).padStart(2, '0') + '.png'); await page.screenshot({ path: file });
      fight.push(Object.assign({ file }, await page.evaluate(() => { const F = new Function('return fighters')();
        return { states: F.slice(0, 2).map(f => f.state), hp: F.slice(0, 2).map(f => Math.round(f.hp)), dist: +Math.hypot(F[0].x - F[1].x, F[0].z - F[1].z).toFixed(2) }; }))); } }
  const rep = { poison, fight, p1: str('p1', 'STING'), p2: str('p2', 'VIPER'), rows, pageErrors: errs.slice(0, 10), nPageErrors: errs.length, firstLog, rapierFirst: await page.evaluate(() => window.__rapierFirst), rapierThrows: await page.evaluate(() => window.__rapierThrows) };
  fs.writeFileSync(path.join(OUT, 'rig2k_probe.json'), JSON.stringify(rep, null, 1));
  console.log(JSON.stringify(rep, null, 1));
  await browser.close(); srv.close();
})().catch(e => { console.error(e); process.exit(1); });
