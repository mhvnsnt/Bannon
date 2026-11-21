#!/usr/bin/env node
/* capture_spawn.cjs — spawn one character in-ring and screenshot them (theory lane, 2026-11-19).
 * Same boot machinery as models_verify.cjs (harness_lib.bootGame), but the point is
 * PIXELS, not state: it boots BANNON_v150.html, starts a fight with the requested
 * P1 (vs BANNON), waits for P1's model to bind, then screenshots the ring from the
 * default fight camera. Used for before/after visual proof (Theory as the shared
 * male brawler body vs Theory in her own rigged model, same scene).
 * The script also prints the bound-model facts (url, bones, skinned, mapped,
 * measured height) so a screenshot is never the only evidence.
 * Usage: BANNON_CHROMIUM=<stock playwright chromium> BANNON_NO_VIDEO=1 \
 *   NODE_PATH=<playwright dir> node tools/harness/capture_spawn.cjs \
 *   --key THEORY --out <dir> --tag before [--port 8921] [--vw 1280] [--vh 720] [--wait 8]
 * Exit 0 when the screenshot was taken and P1 spawned as requested; 1 otherwise.
 * Screenshots land in <out>/<tag>_<key>.png; a JSON sidecar carries the bound facts.
 */
const H = require('./harness_lib.cjs');
const { sleep, bootGame } = H;
const fs = require('fs');
const path = require('path');

function arg(n, d){ const i = process.argv.indexOf('--' + n); return i > 0 && process.argv[i+1] ? process.argv[i+1] : d; }

const KEY = (arg('key', 'THEORY') || 'THEORY').toUpperCase();
const OUT = arg('out', '/tmp/capture_spawn');
const TAG = arg('tag', 'shot');
const WAIT_S = parseInt(arg('wait', '8'), 10);
const norm = s => String(s || '').toUpperCase().replace(/[^A-Z0-9]/g, '');

(async () => {
  fs.mkdirSync(OUT, { recursive: true });
  const g = await bootGame({ port: parseInt(arg('port', '8921'), 10), outDir: OUT,
                             vw: parseInt(arg('vw', '1280'), 10), vh: parseInt(arg('vh', '720'), 10) });
  const { page } = g;
  // wait for full parse (same gate as models_verify.cjs — the brick is at the end)
  for (let i = 0; i < 90; i++){
    const ready = await page.evaluate(() => document.readyState === 'complete' &&
      !!window.BANNON_MODEL_SOURCES);
    if (ready) break;
    await sleep(2000);
  }
  await page.evaluate(([key]) => {
    window.BANNON_ENTRANCE = false;
    // Slow-VM tuning (theory lane): the engine's proc watchdog fires
    // _modelFailed after 9s with no bytes, but GLTFLoader parsing reports no
    // progress events — under SwiftShader contention a parse takes far longer
    // than 9s and the watchdog misfires on a healthy load (the engine's own
    // comment documents a 12.6s parse tripping it; this lane's before-run 2
    // failed exactly that way at load average ~20). Raise the stall/ceiling
    // so the gate measures real failures, not slow frames. Real devices parse
    // in <1s. The knobs are read when the watchdog arms at fight start.
    window.PROC_STALL_MS = 60000;
    window.PROC_CEILING_MS = 180000;
    window.MATCH_SETUP = { p1Name: key, p2Name: 'BANNON', p1Alt: null,
                           p2Alt: null, p1Control: 'YOU', p2Control: 'CPU' };
  }, [KEY]);
  try{ await page.evaluate(() => { new Function('return startFight')()(); }); }
  catch(e){ console.error('startFight threw: ' + e); process.exit(1); }
  const state = () => page.evaluate(() => { try{ return new Function('return gameState')(); }catch(e){ return null; } });
  let ok = false;
  for (let i = 0; i < 30; i++){ if ((await state()) === 'fight'){ ok = true; break; } await sleep(1000); }
  if (!ok){ console.error('never reached fight state (state=' + (await state()) + ')'); process.exit(1); }
  const spawned = await page.evaluate(() => {
    try{ const F = (typeof fighters !== 'undefined') ? fighters : [];
      return F.slice(0, 2).map(f => (f.opts && f.opts.name) || f.name || '?'); }catch(e){ return []; }
  });
  console.error('spawned: ' + JSON.stringify(spawned));
  if (norm(spawned[0]) !== norm(KEY)){
    console.error('spawned P1 is "' + spawned[0] + '", expected "' + KEY + '"');
    process.exit(1);
  }
  // poll for the bound model (cheap check only, like models_verify.cjs)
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
    // A failed flag alone is NOT terminal: the engine's watchdog can misfire
    // on a slow parse, and a model that arrives late still binds (the engine
    // says so in its own comment). Only the loop expiring with no URL is a
    // real failure — keep polling.
    await sleep(3000);
  }
  console.error('bound: ' + JSON.stringify(s));
  if (!s || !s.url){ console.error('model never bound'); process.exit(1); }
  // let the fight settle a few seconds so both fighters are in their idle stance
  await sleep(WAIT_S * 1000);
  const facts = await page.evaluate(() => {
    try{
      const f = fighters[0];
      let bones = 0, skinned = 0, meshes = 0;
      f.model.traverse(o => { if (o.isBone) bones++; if (o.isMesh){ meshes++; if (o.isSkinnedMesh) skinned++; } });
      const ud = f.model.userData || {};
      const mapped = Array.isArray(ud.mapped) ? ud.mapped : [];
      return { url: f.modelUrl || null, bones, skinned, meshes,
               mapped: mapped.length, autoRig: !!ud.autoRig };
    }catch(e){ return { err: String(e).slice(0, 120) }; }
  });
  console.error('facts: ' + JSON.stringify(facts));
  const shot = path.join(OUT, TAG + '_' + KEY + '.png');
  // Write the sidecar FIRST: the screenshot below can time out under
  // SwiftShader load, and the bound facts must survive that.
  fs.writeFileSync(path.join(OUT, TAG + '_' + KEY + '.json'),
    JSON.stringify({ key: KEY, tag: TAG, spawned, bound: s, facts,
                     pageErrors: g.pageErrors.slice(0, 12) }, null, 1));
  // SwiftShader compositing a 1280x720 WebGL frame under CPU contention takes
  // far longer than Playwright's 30 s default (the before run timed out at
  // 30 s after a 7-minute boot). Give it 3 minutes.
  await page.screenshot({ path: shot, timeout: 180000 });
  console.error('SHOT: ' + shot);
  await g.browser.close(); g.srv.close();
  process.exit(0);
})().catch(e => { console.error('CAPTURE ERROR: ' + (e && e.stack || e)); process.exit(2); });
