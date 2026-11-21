#!/usr/bin/env node
/* loadorder_match_shot.cjs — lean match-only capture for the LOAD ORDER lane.
 * The full loadorder_verify run OOM-dies at the match screenshot on this box
 * (two runs in a row: the live match + CDP capture is the memory peak, and
 * the select phase's portrait pumping already ate the headroom). This harness
 * skips the select phase entirely: boot once, startFight() with the defaults
 * (BANNON vs VIPER), poll until both in-ring fighters bind real GLBs, take
 * ONE match frame, dump __MODEL_TIMING + gate stats + resource timing, exit.
 * The CDP screenshot has a hard 180s timeout (Promise.race) so a wedged
 * compositor fails fast instead of hanging the run for 20 minutes.
 * Usage: same env as loadorder_verify.cjs; node tools/harness/loadorder_match_shot.cjs [--port 8931]
 * Exit 0 iff both bound real models, no procedural body visible in any sample,
 * and the match frame was captured.
 */
const H = require('./harness_lib.cjs');
const { sleep, bootGame } = H;
const fs = require('fs');
const path = require('path');

function arg(n, d){ const i = process.argv.indexOf('--' + n); return i > 0 && process.argv[i+1] ? process.argv[i+1] : d; }
const OUT = path.join(H.ROOT, 'visuals');
fs.mkdirSync(OUT, { recursive: true });

// The sandbox filesystem hiccups under load (a 03:19 run died with errno -122
// on a report write with 48G free) — retry report writes instead of losing the run.
async function writeJSON(p, obj){
  let lastErr = null;
  for (let i = 0; i < 3; i++){
    try{ fs.writeFileSync(p, JSON.stringify(obj, null, 1)); return; }
    catch(e){ lastErr = e; console.error('writeJSON ' + p + ' attempt ' + i + ' failed: ' + e.message); await sleep(2000); }
  }
  throw lastErr;
}

const SNAPSHOT = () => {
  try{
    const gs = (function(){ try{ return new Function('return gameState')(); }catch(e){ return null; } })();
    const F = (typeof fighters !== 'undefined') ? fighters : [];
    const sides = ['p1', 'p2'].map((sd, i) => {
      const f = F[i]; if (!f) return { side: sd, noFighter: true };
      let segVis = 0, segTotal = 0;
      const walk = (x) => {
        if (Array.isArray(x)){ x.forEach(walk); return; }
        if (x && x.visible !== undefined){ segTotal++; if (x.visible) segVis++; }
      };
      if (f.seg) for (const k in f.seg){ if (k === 'aura') continue; walk(f.seg[k]); }
      const mapped = (f.model && f.model.userData && Array.isArray(f.model.userData.mapped))
        ? f.model.userData.mapped.length : 0;
      return { side: sd, name: (f.opts && f.opts.name) || '?',
        bound: !!f.model, url: f.modelUrl || null, mapped,
        failed: !!f._modelFailed, stalled: !!f._modelStalled,
        requested: !!f._charModelRequested, forceProc: !!f._forceProc,
        segVis, segTotal, bmesh: !!(f._bmesh && f._bmesh.visible),
        procVisible: (segVis > 0) || !!(f._bmesh && f._bmesh.visible) };
    });
    const plates = ['p1-name', 'p2-name'].map(id => { const el = document.getElementById(id);
      return el ? el.textContent : null; });
    return { t: performance.now(), gameState: gs, plates, sides };
  }catch(e){ return { err: String(e).slice(0, 160) }; }
};

(async () => {
  const outDir = '/tmp/loadorder_match_shot';
  fs.mkdirSync(outDir, { recursive: true });
  const report = { tag: 'match', samples: [], verdict: 'FAIL', detail: '' };
  const g = await bootGame({ port: parseInt(arg('port', '8931'), 10), outDir, vw: 854, vh: 480 });
  const { page } = g;
  const cdp = await page.context().newCDPSession(page);
  const shot = async (name) => {
    for (let attempt = 0; attempt < 2; attempt++){
      try{
        const { data } = await Promise.race([
          cdp.send('Page.captureScreenshot', { format: 'png' }),
          new Promise((_, rej) => setTimeout(() => rej(new Error('shot timeout 180s')), 180000)),
        ]);
        const p = path.join(OUT, name);
        fs.writeFileSync(p, Buffer.from(data, 'base64'));
        return p;
      }catch(e){
        console.error('SHOT ' + name + ' attempt ' + attempt + ' failed: ' + String(e.message).slice(0, 120));
        await sleep(5000);
      }
    }
    return null;
  };
  try{
    for (let i = 0; i < 90; i++){
      const ready = await page.evaluate(() => document.readyState === 'complete' &&
        !!window.BANNON_MODEL_SOURCES);
      if (ready) break;
      await sleep(2000);
    }
    console.error('PARSE WAIT done at ' + ((Date.now() - g.T0) / 1000).toFixed(0) + 's');
    const menuState = await page.evaluate(() => {
      try{
        const F = (typeof fighters !== 'undefined') ? fighters : [];
        return { menuFighters: F.slice(0, 2).map(f => ({
            name: (f.opts && f.opts.name) || '?', bound: !!f.model,
            url: f.modelUrl || null,
            mapped: (f.model && f.model.userData && Array.isArray(f.model.userData.mapped))
              ? f.model.userData.mapped.length : 0 })),
          gateStats: window.BANNON_LOAD_GATE ? window.BANNON_LOAD_GATE.stats() : null };
      }catch(e){ return { err: String(e).slice(0, 120) }; }
    });
    console.error('MENU: ' + JSON.stringify(menuState));
    report.menuState = menuState;

    await page.evaluate(() => { window.BANNON_ENTRANCE = false; });
    const tFight0 = Date.now();
    await page.evaluate(() => { try{ new Function('return startFight')()(); }catch(e){} });
    let live = false;
    for (let i = 0; i < 30; i++){
      const s = await page.evaluate(SNAPSHOT);
      if (s.gameState === 'fight'){ live = true; break; }
      await sleep(2000);
    }
    if (!live){ report.detail = 'match never reached fight state'; throw new Error(report.detail); }
    const tBell = Date.now();
    console.error('BELL at +' + ((tBell - tFight0) / 1000).toFixed(1) + 's after startFight()');
    const boundPred = (s) => s && !s.err && s.sides.length === 2 &&
      s.sides.every(x => x.bound && x.mapped >= 10);
    let last = null;
    const end = Date.now() + 120000;
    while (Date.now() < end){
      last = await page.evaluate(SNAPSHOT);
      if (!last.err) report.samples.push({ phase: 'match', ...last });
      if (boundPred(last)) break;
      await sleep(2000);
    }
    const matchBound = boundPred(last);
    const matchMs = Date.now() - tBell;
    console.error('MATCH bound=' + matchBound + ' after ' + (matchMs / 1000).toFixed(1) + 's: ' +
      JSON.stringify(last && last.sides));
    report.match = { live: true, bound: matchBound, msToBound: matchMs,
      sides: last && last.sides, matchShot: null };
    await writeJSON(path.join(OUT, 'loadorder_report_match.json'),
      { ...report, partial: true });
    await sleep(4000);   // a few seconds of live play so the frame shows wrestlers wrestling
    const matchShot = await shot('loadorder_after_match.png');
    report.match.matchShot = matchShot;
    const timing = await page.evaluate(() => {
      const res = performance.getEntriesByType('resource')
        .filter(r => /\.glb(\?|$)/i.test(r.name))
        .map(r => ({ url: r.name.split('/').slice(-1)[0],
          fetchMs: Math.round(r.responseEnd - r.startTime),
          transferKB: Math.round((r.transferSize || 0) / 1024) }));
      return { glbFetches: res, modelTiming: window.__MODEL_TIMING || null,
        loadGateStats: window.BANNON_LOAD_GATE ? window.BANNON_LOAD_GATE.stats() : null,
        loadGateStatus: window.BANNON_LOAD_GATE ? window.BANNON_LOAD_GATE.status() : null };
    });
    report.timing = timing;
    console.error('TIMING: ' + JSON.stringify(timing, null, 1).slice(0, 4000));
    const procHits = report.samples.filter(s => s.sides && s.sides.some(x =>
      x.procVisible && !x.forceProc));
    report.procSamples = procHits.length;
    const pass = matchBound && procHits.length === 0 && !!matchShot;
    report.verdict = pass ? 'PASS' : 'FAIL';
    report.detail = pass ? 'match bound real models; procedural never visible; frame captured' :
      ('matchBound=' + matchBound + ' procVisibleSamples=' + procHits.length +
       ' shot=' + (matchShot ? 'ok' : 'MISSING'));
    console.error('RESULT: ' + report.verdict + ' — ' + report.detail);
  }catch(e){
    report.detail = 'HARNESS ERROR: ' + (e && e.message || e);
    console.error(report.detail);
    report.verdict = 'ERROR';
  }
  report.pageErrors = g.pageErrors.slice(0, 12);
  report.pageErrorCount = g.pageErrors.length;
  await writeJSON(path.join(OUT, 'loadorder_report_match.json'), report);
  try{ await g.browser.close(); g.srv.close(); }catch(e){}
  process.exit(report.verdict === 'PASS' ? 0 : 1);
})().catch(e => { console.error('HARNESS ERROR: ' + (e && e.stack || e)); process.exit(2); });
