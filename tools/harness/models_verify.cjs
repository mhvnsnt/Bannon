#!/usr/bin/env node
/* models_verify.cjs — verify the imported-model wiring (web-upgrade models lane, 2026-11-19).
 * Boots BANNON_v150.html headless, runs one fight per sampled character, and checks:
 *   loads      — f.model binds, f.modelUrl is the expected GLB, no _modelFailed
 *   height     — bound-model bounding-box height within +/-12% of target_height_m
 *   rig        — bone count + skinned-mesh count match the expected rig status
 *   mapped     — the bind-time retarget mapping (f.model.userData.mapped):
 *                how many physics joints the model's bones resolved to. This is
 *                the deterministic articulation check: a mapped bone is driven
 *                by the physics skeleton every frame. Live-bout motion is NOT
 *                probed here — the VM is too slow for bouts (SwiftShader pegs
 *                a core; each bout cost ~10 min). Motion evidence lives in
 *                run #2's Pantera case (endpoint deviation 0.89 in a real bout)
 *                and in tools/model_diag/skinqa.cjs for the rigged Numbered.
 * Default cases are the 5-sample set: a meshopt Tripo GLB (Cain a1), an AshLane
 * 0.98 m GLB (Titan a1), the 22-joint WH rig (Pantera a2, via attire slot),
 * a rigged default (Theory a1, CPU rigid-part rig — theory lane 2026-11-19), and a rigged
 * Numbered (Perk Spangled). --all runs every character with a default_model
 * (reads src/data/model_sources.json; slower — one fight per character).
 * Usage: BANNON_CHROMIUM=/opt/meta-chromium/chrome NODE_PATH=<playwright dir> \
 *   node tools/harness/models_verify.cjs [--all] [--cases k1,k2] [--port 8917]
 * Exit 0 when every case passes, 1 otherwise. Report JSON lands in the out dir.
 */
const H = require('./harness_lib.cjs');
const { sleep, bootGame } = H;
const fs = require('fs');
const path = require('path');

const SAMPLES = [
  { key: 'CAIN_ELIAS', url: 'assets/characters/cain_elias/cain_elias_attire01.glb',
    target: 2.03, rigged: true, note: 'meshopt+quantized Tripo GLB' },
  { key: 'TITAN', url: 'assets/characters/titan/titan_attire01.glb',
    target: 2.00, rigged: true, note: 'AshLane 0.98 m GLB (2 skins x 52 joints)' },
  { key: 'PANTERA', url: 'assets/characters/pantera/pantera_attire02.glb',
    target: 1.93, rigged: true, alt: 'PANTERA_entrance1', note: '22-joint WH-Canonical-22 rig (Chest bone)' },
  { key: 'THEORY', url: 'assets/characters/theory/theory_attire01_rigged.glb',
    target: 1.70, rigged: true, note: 'CPU rigid-part rig (Blender, Tripo source)' },
  { key: 'PERK_SPANGLED', url: 'assets/models/PERK_SPANGLED_rigged.glb',
    target: 1.83, rigged: true, note: 'CPU rigid-part rig (Blender, No Mercy source)' },
];

function arg(n, d){ const i = process.argv.indexOf('--' + n); return i > 0 && process.argv[i+1] ? process.argv[i+1] : d; }
function has(n){ return process.argv.indexOf('--' + n) > 0; }

function cases(){
  if (has('all')){
    const j = JSON.parse(fs.readFileSync(path.join(H.ROOT, 'src/data/model_sources.json'), 'utf-8'));
    return j.characters.filter(c => c.default_model).map(c => ({
      key: c.key, url: c.default_model, target: c.target_height_m,
      rigged: (c.model_sources.find(m => m.glb === c.default_model) || {}).rigged !== false,
      note: 'default model',
    }));
  }
  const only = arg('cases', null);
  if (only){
    const want = only.split(',').map(s => s.trim().toUpperCase());
    const j = JSON.parse(fs.readFileSync(path.join(H.ROOT, 'src/data/model_sources.json'), 'utf-8'));
    return j.characters.filter(c => want.includes(c.key)).map(c => ({
      key: c.key, url: c.default_model, target: c.target_height_m,
      rigged: (c.model_sources.find(m => m.glb === c.default_model) || {}).rigged !== false,
      note: 'default model',
    }));
  }
  return SAMPLES;
}

const norm = s => String(s || '').toUpperCase().replace(/[^A-Z0-9]/g, '');

async function runCase(page, g, c){
  const r = { key: c.key, url: c.url, target_m: c.target, rigged_expected: c.rigged,
              note: c.note, loads: false, height_m: null, height_ratio: null,
              bones: null, skinned: null, meshes: null, mapped: null,
              mappedJoints: null, autoRig: null, pass: false, detail: '' };
  await page.evaluate(([key, alt, url, assign]) => {
    window.BANNON_ENTRANCE = false;
    // Slow-VM tuning (theory lane 2026-11-19): the engine's proc watchdog
    // fires _modelFailed after 9s with no bytes, but GLTFLoader parsing
    // reports no progress events — under SwiftShader contention a parse takes
    // far longer than 9s and the watchdog misfires on a healthy load (the
    // engine's own comment documents a 12.6s parse tripping it; the theory
    // lane's before-capture failed exactly that way at load average ~20).
    // Raise the stall/ceiling so the gate measures real failures, not slow
    // frames. Real devices parse in <1s.
    window.PROC_STALL_MS = 60000;
    window.PROC_CEILING_MS = 180000;
    window.MATCH_SETUP = { p1Name: key, p2Name: 'BANNON', p1Alt: alt || null,
                           p2Alt: null, p1Control: 'YOU', p2Control: 'CPU' };
    if (assign && window.assignCharModel) window.assignCharModel(key, url, key);
  }, [c.key, c.alt || null, c.url, !!c.assign]);
  try{ await page.evaluate(() => { new Function('return startFight')()(); }); }
  catch(e){ r.detail = 'startFight threw: ' + String(e).slice(0, 120); return r; }
  const state = () => page.evaluate(() => { try{ return new Function('return gameState')(); }catch(e){ return null; } });
  let ok = false;
  for (let i = 0; i < 30; i++){ if ((await state()) === 'fight'){ ok = true; break; } await sleep(1000); }
  if (!ok){ r.detail = 'never reached fight state (state=' + (await state()) + ')'; return r; }
  await sleep(2000);
  const spawned = await page.evaluate(() => {
    try{ const F = (typeof fighters !== 'undefined') ? fighters : [];
      return F.slice(0, 2).map(f => (f.opts && f.opts.name) || f.name || '?'); }catch(e){ return []; }
  });
  if (norm(spawned[0]) !== norm(c.key)){
    r.detail = 'spawned P1 is "' + spawned[0] + '", expected "' + c.key + '"'; return r;
  }
  // poll for the bound model — CHEAP check only (bound? failed? url?). The
  // bounding-box + bone census runs ONCE after binding: computing a Box3 over
  // a 27 MB mesh on every poll iteration made each case take ~10 min.
  let s = null;
  for (let i = 0; i < 30; i++){
    s = await page.evaluate(() => {
      try{
        const F = (typeof fighters !== 'undefined') ? fighters : [];
        const f = F[0]; if (!f) return { noFighter: true };
        if (!f.model) return { waiting: true, failed: !!f._modelFailed };
        return { url: f.modelUrl || null, failed: !!f._modelFailed };
      }catch(e){ return { err: String(e).slice(0, 120) }; }
    });
    if (s && s.url) break;
    // Do NOT break on failed alone (theory lane 2026-11-19): the engine's
    // watchdog can misfire on a slow parse, and a model that arrives late
    // still binds — the watchdog itself clears _modelFailed once f.model
    // exists. Only the loop expiring with no URL is a real failure.
    await sleep(3000);
  }
  if (!s || !s.url){ r.detail = 'model never bound: ' + JSON.stringify(s); return r; }
  // A bound URL IS the load succeeding — a stale _modelFailed flag (watchdog
  // fired during a slow parse, model arrived anyway) is not a load failure.
  if (s.url !== c.url){ r.detail = 'bound URL is ' + s.url + ', expected ' + c.url; return r; }
  r.loads = true;
  // one measurement pass now that the model is bound (bones + height + retarget map)
  // HEIGHT is scanned from the position attributes with MANUAL denormalization,
  // NOT from Box3.setFromObject: three r128 computeBoundingBox()/Box3 reads RAW
  // int16 values for normalized interleaved attributes (meshopt-quantized GLBs
  // like Cain a1 — getX/getY don't denormalize interleaved attributes in r128),
  // and BANNON_SCULPT recomputes the box at bind, poisoning the cache to
  // +/-32767 (Cain measured 69,772 m via Box3). The loader's own box is right
  // (accessor min/max x 1/32767) and the GPU renders correctly (WebGL
  // normalizes) — only the CPU-side box is wrong. So: scan verts, divide by
  // the type max when normalized, transform the 8 local-box corners by
  // matrixWorld (handles rotated nodes, e.g. the No Mercy dropins' 90-degree
  // X rotation), and take the world-Y span.
  const m = await page.evaluate(() => {
    try{
      const f = fighters[0];
      let bones = 0, skinned = 0, meshes = 0;
      const divFor = (pos) => {
        if (!pos.normalized) return 1;
        const A = pos.array;
        if (A instanceof Int16Array) return 32767;
        if (A instanceof Uint16Array) return 65535;
        if (A instanceof Int8Array) return 127;
        if (A instanceof Uint8Array) return 255;
        return 1;
      };
      let wMinY = Infinity, wMaxY = -Infinity;
      const c = new THREE.Vector3();
      f.model.traverse(o => {
        if (o.isBone) bones++;
        if (!o.isMesh || !o.geometry || !o.geometry.attributes.position) return;
        meshes++; if (o.isSkinnedMesh) skinned++;
        const pos = o.geometry.attributes.position;
        const div = divFor(pos);
        let mnx = Infinity, mny = Infinity, mnz = Infinity;
        let mxx = -Infinity, mxy = -Infinity, mxz = -Infinity;
        for (let i = 0; i < pos.count; i++){
          const x = pos.getX(i) / div, y = pos.getY(i) / div, z = pos.getZ(i) / div;
          if (x < mnx) mnx = x; if (x > mxx) mxx = x;
          if (y < mny) mny = y; if (y > mxy) mxy = y;
          if (z < mnz) mnz = z; if (z > mxz) mxz = z;
        }
        o.updateWorldMatrix(true, false);
        for (const [x, y, z] of [[mnx, mny, mnz], [mnx, mny, mxz], [mnx, mxy, mnz], [mnx, mxy, mxz],
                                 [mxx, mny, mnz], [mxx, mny, mxz], [mxx, mxy, mnz], [mxx, mxy, mxz]]){
          c.set(x, y, z).applyMatrix4(o.matrixWorld);
          if (c.y < wMinY) wMinY = c.y;
          if (c.y > wMaxY) wMaxY = c.y;
        }
      });
      const ud = f.model.userData || {};
      const mapped = Array.isArray(ud.mapped) ? ud.mapped : [];
      return { bones, skinned, meshes,
               height: (isFinite(wMinY) && isFinite(wMaxY)) ? +(wMaxY - wMinY).toFixed(3) : null,
               mapped: mapped.length,
               mappedJoints: mapped.map(x => x && (x.toJ || x.fromJ)).filter(Boolean),
               autoRig: !!ud.autoRig };
    }catch(e){ return { err: String(e).slice(0, 120) }; }
  });
  if (m.err){ r.detail = 'measurement failed: ' + m.err; return r; }
  s = Object.assign(s, m);
  r.bones = s.bones; r.skinned = s.skinned; r.meshes = s.meshes;
  r.mapped = s.mapped; r.mappedJoints = s.mappedJoints; r.autoRig = s.autoRig;
  r.height_m = s.height;
  r.height_ratio = s.height != null ? +(s.height / c.target).toFixed(3) : null;
  const heightOk = r.height_ratio != null && r.height_ratio >= 0.88 && r.height_ratio <= 1.12;
  const rigOk = c.rigged ? (s.bones > 0 && s.skinned > 0) : (s.bones === 0 && s.skinned === 0);
  // a rigged model must resolve most physics joints (14 in the skeleton); a
  // static resolves none (no bones to map). 10 is the bar for "driven".
  const mapOk = c.rigged ? (s.mapped >= 10) : (s.mapped === 0);
  r.pass = r.loads && heightOk && rigOk && mapOk;
  r.detail = r.pass ? 'OK' : ('heightOk=' + heightOk + ' rigOk=' + rigOk + ' mapOk=' + mapOk +
    ' mapped=' + s.mapped);
  return r;
}

(async () => {
  const list = cases();
  const outDir = '/tmp/models_verify';
  fs.mkdirSync(outDir, { recursive: true });
  // The Hatch CVM Chromium (/opt/meta-chromium/chrome) refuses to start without
  // a WebGL domain policy (file + SHA-256 switches). Write the all-origins
  // policy (validated via --hatch-validate-webgl-allowed-domains) and pass it
  // through BANNON_CHROMIUM_ARGS, which bootGame appends to the launch flags.
  // A caller-set BANNON_CHROMIUM_ARGS wins (e.g. a stricter policy).
  if (!process.env.BANNON_CHROMIUM_ARGS){
    const crypto = require('crypto');
    const policyPath = path.join(outDir, 'webgl-policy.txt');
    const policy = 'hatch-webgl-all-origins-v1\n';
    fs.writeFileSync(policyPath, policy);
    const sha = crypto.createHash('sha256').update(policy).digest('hex');
    process.env.BANNON_CHROMIUM_ARGS =
      '--hatch-webgl-allowed-domains-file=' + policyPath +
      ' --hatch-webgl-allowed-domains-sha256=' + sha;
  }
  // Small viewport (426x240): verification reads JS state, never pixels, and
  // SwiftShader software rendering at 854x480 pegs a whole core (the GPU
  // process hit 102% CPU), starving the renderer so badly each case took
  // ~10 min. Quartering the pixels gives the renderer its CPU back.
  const g = await bootGame({ port: parseInt(arg('port', '8917'), 10), outDir, vw: 426, vh: 240 });
  const { page } = g;
  const results = [];
  // Wait for FULL parse before anything else: bootGame returns when the boot
  // screen hides, but the 4 MB file's later scripts (CHAR_MODEL_DEFAULTS mid
  // file, the BANNON_MODEL_SOURCES brick at the very end) may not have run
  // yet on a slow VM. Without this wait the brick check reads false and the
  // first cases bind wrong or fail.
  for (let i = 0; i < 90; i++){
    const ready = await page.evaluate(() => document.readyState === 'complete' &&
      !!window.BANNON_MODEL_SOURCES);
    if (ready) break;
    await sleep(2000);
  }
  console.error('PARSE WAIT done at ' + ((Date.now() - g.T0) / 1000).toFixed(0) + 's');
  // sanity: the brick landed
  const brick = await page.evaluate(() => ({
    sources: !!(window.BANNON_MODEL_SOURCES && window.BANNON_MODEL_SOURCES.characters),
    n: window.BANNON_MODEL_SOURCES ? window.BANNON_MODEL_SOURCES.characters.length : 0,
    targetFn: typeof window.__targetHeightFor,
    parts: !!(window.BANNON_PARTS && window.BANNON_PARTS.slots),
    rosterHasPantera: !!(typeof MOVESET_DB !== 'undefined' && MOVESET_DB.PANTERA),
    rosterHasPerk: !!(typeof MOVESET_DB !== 'undefined' && MOVESET_DB.PERK_SPANGLED),
    rosterHasTheory: !!(typeof MOVESET_DB !== 'undefined' && MOVESET_DB.THEORY),
  }));
  console.error('BRICK: ' + JSON.stringify(brick));
  for (const c of list){
    console.error('CASE ' + c.key + ' (' + c.note + ') ...');
    const r = await runCase(page, g, c);
    results.push(r);
    console.error('  -> ' + (r.pass ? 'PASS' : 'FAIL') + ' ' + JSON.stringify(r));
    // Incremental report: a crash/restart mid-run must not lose completed cases.
    fs.writeFileSync(path.join(outDir, 'models_verify_report.json'), JSON.stringify(
      { brick, pageErrors: g.pageErrors.slice(0, 12), pageErrorCount: g.pageErrors.length,
        results, passed: results.filter(x => x.pass).length, total: list.length,
        partial: results.length < list.length }, null, 1));
  }
  const report = { brick, pageErrors: g.pageErrors.slice(0, 12),
                   pageErrorCount: g.pageErrors.length, results,
                   passed: results.filter(r => r.pass).length, total: results.length };
  fs.writeFileSync(path.join(outDir, 'models_verify_report.json'), JSON.stringify(report, null, 1));
  console.error('RESULT: ' + report.passed + '/' + report.total + ' passed');
  await g.browser.close(); g.srv.close();
  process.exit(report.passed === report.total ? 0 : 1);
})().catch(e => { console.error('HARNESS ERROR: ' + (e && e.stack || e)); process.exit(2); });
