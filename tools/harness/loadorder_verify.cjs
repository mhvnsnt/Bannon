#!/usr/bin/env node
/* loadorder_verify.cjs — verify the LOAD ORDER + LOADING SPEED + PROCEDURAL OPT-IN
 * lane (web-upgrade, 2026-11-19). Boots BANNON_v150.html headless ONCE, then:
 *   Phase A (SELECT): opens the character select screen (BANNON vs VIPER
 *     defaults), polls until both preview fighters have real GLBs bound
 *     (mapped >= 10), and samples procedural-body visibility the whole time.
 *   Phase B (MATCH): presses FIGHT, polls until both in-ring fighters have
 *     real GLBs bound, plays a few seconds, and screenshots the match.
 * Screenshots go through CDP Page.captureScreenshot (page.screenshot stalls on
 * fonts in this sandbox). Frames land in <repo>/visuals/ (durable, NOT /tmp).
 * Verdict: PASS iff both fighters bind real models in BOTH phases AND no
 * procedural body (segmented segs OR the smooth _bmesh skin) is visible in any
 * sample — unless that side deliberately chose the Procedural (legacy) attire
 * (_forceProc), which this scenario never does.
 * Usage: BANNON_CHROMIUM=$HOME/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome \
 *   NODE_PATH=$HOME/workspace/.pw-tmp/node_modules BANNON_RAPIER_LOCAL=1 BANNON_NO_VIDEO=1 \
 *   node tools/harness/loadorder_verify.cjs [--tag before|after] [--port 8929]
 * Exit 0 on PASS, 1 on FAIL, 2 on harness error. Report JSON lands in visuals/.
 */
const H = require('./harness_lib.cjs');
const { sleep, bootGame, press, hold } = H;
const fs = require('fs');
const path = require('path');

function arg(n, d){ const i = process.argv.indexOf('--' + n); return i > 0 && process.argv[i+1] ? process.argv[i+1] : d; }

const TAG = arg('tag', 'after');
const OUT = path.join(H.ROOT, 'visuals');
fs.mkdirSync(OUT, { recursive: true });

// One evaluate per sample: per-side model state + procedural visibility.
// procVisible counts VISIBLE segmented meshes (recursing finger arrays) and
// the smooth continuous skin (_bmesh) — setProcVisible only hides segs, so
// _bmesh is the leak it never covered.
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
    const selOpen = (() => { const s = document.getElementById('csStart'); return !!(s && s.offsetParent !== null); })();
    const loadChip = (() => { const el = document.getElementById('csModelStatus');
      return el ? { text: el.textContent, visible: el.style.display !== 'none' } : null; })();
    return { t: performance.now(), gameState: gs, selOpen, loadChip, sides };
  }catch(e){ return { err: String(e).slice(0, 160) }; }
};

async function pollUntil(page, label, pred, timeoutMs, intervalMs, samples){
  const end = Date.now() + timeoutMs;
  let last = null;
  while (Date.now() < end){
    last = await page.evaluate(SNAPSHOT);
    if (!last.err) samples.push({ phase: label, ...last });
    if (pred(last)) return last;
    await sleep(intervalMs);
  }
  return last;
}

(async () => {
  const outDir = '/tmp/loadorder_verify_' + TAG;
  fs.mkdirSync(outDir, { recursive: true });
  const report = { tag: TAG, phases: {}, samples: [], verdict: 'FAIL', detail: '' };
  const samples = report.samples;
  const g = await bootGame({ port: parseInt(arg('port', '8929'), 10), outDir, vw: 854, vh: 480 });
  const { page } = g;
  const cdp = await page.context().newCDPSession(page);
  const shot = async (name) => {
    // CDP capture can fail if the box OOM-kills the renderer mid-run — retry
    // once, then record the miss and keep going (a lost frame must not lose
    // the whole run's numbers).
    for (let attempt = 0; attempt < 2; attempt++){
      try{
        const { data } = await cdp.send('Page.captureScreenshot', { format: 'png' });
        const p = path.join(OUT, name);
        fs.writeFileSync(p, Buffer.from(data, 'base64'));
        return p;
      }catch(e){
        console.error('SHOT ' + name + ' attempt ' + attempt + ' failed: ' + String(e.message).slice(0, 120));
        await sleep(3000);
      }
    }
    return null;
  };
  try{
    // Wait for FULL parse (same gate as models_verify): the later bricks must
    // have run before anything reads CHAR_MODEL_DEFAULTS / BANNON_LOAD_GATE.
    for (let i = 0; i < 90; i++){
      const ready = await page.evaluate(() => document.readyState === 'complete' &&
        !!window.BANNON_MODEL_SOURCES);
      if (ready) break;
      await sleep(2000);
    }
    console.error('PARSE WAIT done at ' + ((Date.now() - g.T0) / 1000).toFixed(0) + 's');
    const bootState = await page.evaluate(() => ({
      loadGate: !!window.BANNON_LOAD_GATE,
      loadOrder: !!window.BANNON_LOADORDER,
      skeletonUtils: !!(typeof THREE !== 'undefined' && THREE.SkeletonUtils),
      timing: window.__MODEL_TIMING ? Object.keys(window.__MODEL_TIMING).length : 0,
    }));
    console.error('BOOT: ' + JSON.stringify(bootState));
    report.bootState = bootState;
    // Menu-pair state right after parse: did init()'s applyCharModels bind the
    // boot preload (BANNON + VIPER), and is the parse cache warm? The select
    // phase's cache-hit depends on it.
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

    // ── Phase A: SELECT ──────────────────────────────────────────────────────
    const tSelect0 = Date.now();
    await page.evaluate(() => { const b = document.getElementById('btnFight'); if (b) b.click(); });
    let selOpen = false;
    for (let i = 0; i < 30; i++){
      const s = await page.evaluate(SNAPSHOT);
      if (s.selOpen){ selOpen = true; break; }
      await sleep(2000);
    }
    if (!selOpen){ report.detail = 'select screen never opened'; throw new Error(report.detail); }
    const tSelOpen = Date.now();
    console.error('SELECT open at +' + ((tSelOpen - tSelect0) / 1000).toFixed(1) + 's');
    await sleep(2000);
    const earlySnap = await page.evaluate(SNAPSHOT);
    samples.push({ phase: 'select-early', ...earlySnap });
    const earlyShot = await shot('loadorder_' + TAG + '_select_early.png');
    console.error('EARLY select sample: ' + JSON.stringify(earlySnap.sides));
    const boundPred = (s) => s && !s.err && s.sides.length === 2 &&
      s.sides.every(x => x.bound && x.mapped >= 10);
    const selEnd = await pollUntil(page, 'select', boundPred, 150000, 2000, samples);
    const selBound = boundPred(selEnd);
    const selMs = Date.now() - tSelOpen;
    console.error('SELECT bound=' + selBound + ' after ' + (selMs / 1000).toFixed(1) + 's: ' +
      JSON.stringify(selEnd && selEnd.sides));
    await sleep(1500);
    const selectShot = await shot('loadorder_' + TAG + '_select.png');
    report.phases.select = { opened: true, bound: selBound, msToBound: selMs,
      sides: selEnd && selEnd.sides, earlyShot, selectShot };
    // incremental report: a crash/restart/kill mid-run must not lose Phase A
    fs.writeFileSync(path.join(OUT, 'loadorder_report_' + TAG + '.json'),
      JSON.stringify({ ...report, partial: true }, null, 1));

    // ── Phase B: MATCH ───────────────────────────────────────────────────────
    await page.evaluate(() => { window.BANNON_ENTRANCE = false; });
    const tFight0 = Date.now();
    await page.evaluate(() => { const s = document.getElementById('csStart'); if (s) s.click(); });
    let live = false;
    for (let i = 0; i < 20; i++){
      const s = await page.evaluate(SNAPSHOT);
      if (s.gameState === 'fight'){ live = true; break; }
      await sleep(2000);
    }
    if (!live){
      // Button route didn't take (slow box / handler race) — start directly, the way
      // harness_lib.selectAndFight falls back, and hide the select screen without
      // touching MATCH_SETUP (its close button would set gameState='menu').
      console.error('csStart did not start the fight — falling back to startFight()');
      await page.evaluate(() => { try{ new Function('return startFight')()(); }catch(e){} });
      for (let i = 0; i < 15; i++){
        const s = await page.evaluate(SNAPSHOT);
        if (s.gameState === 'fight'){ live = true; break; }
        await sleep(2000);
      }
      await page.evaluate(() => { try{ const root = document.getElementById('charSelect'); if (root) root.classList.remove('show'); }catch(e){} });
    }
    if (!live){ report.detail = 'match never reached fight state'; throw new Error(report.detail); }
    const tBell = Date.now();
    console.error('BELL at +' + ((tBell - tFight0) / 1000).toFixed(1) + 's after FIGHT');
    const matchEnd = await pollUntil(page, 'match', boundPred, 150000, 2000, samples);
    const matchBound = boundPred(matchEnd);
    const matchMs = Date.now() - tBell;
    console.error('MATCH bound=' + matchBound + ' after ' + (matchMs / 1000).toFixed(1) + 's: ' +
      JSON.stringify(matchEnd && matchEnd.sides));
    report.phases.match = { live: true, bound: matchBound, msToBound: matchMs,
      sides: matchEnd && matchEnd.sides, matchShot: null };
    fs.writeFileSync(path.join(OUT, 'loadorder_report_' + TAG + '.json'),
      JSON.stringify({ ...report, partial: true }, null, 1));
    // a few seconds of live play so the match frame shows wrestlers wrestling
    try{ await hold(page, 'd', 900); await press(page, 'j', 40); await sleep(800);
         await press(page, 'k', 40); await sleep(1500); }catch(e){}
    const matchShot = await shot('loadorder_' + TAG + '_match.png');
    const finalSnap = await page.evaluate(SNAPSHOT);
    samples.push({ phase: 'match-final', ...finalSnap });
    report.phases.match.matchShot = matchShot;

    // ── Timing: fetch vs parse split from Resource Timing + the brick log ───
    const timing = await page.evaluate(() => {
      const res = performance.getEntriesByType('resource')
        .filter(r => /\.glb(\?|$)/i.test(r.name))
        .map(r => ({ url: r.name.split('/').slice(-1)[0],
          fetchMs: Math.round(r.responseEnd - r.startTime),
          transferKB: Math.round((r.transferSize || 0) / 1024) }));
      return { glbFetches: res, modelTiming: window.__MODEL_TIMING || null,
        loadGateStats: window.BANNON_LOAD_GATE ? window.BANNON_LOAD_GATE.stats() : null,
        loadGateStatus: window.BANNON_LOAD_GATE ? window.BANNON_LOAD_GATE.status() : null,
        portraits: window.BANNON_PORTRAITS ? {
          glbRendered: Object.keys(window.BANNON_PORTRAITS.glbCache || {}).filter(k => window.BANNON_PORTRAITS.glbCache[k]),
          bustRendered: Object.keys(window.BANNON_PORTRAITS.cache || {}).filter(k => window.BANNON_PORTRAITS.cache[k]),
          queued: window.BANNON_PORTRAITS.queued() } : null };
    });
    report.timing = timing;
    console.error('TIMING: ' + JSON.stringify(timing, null, 1).slice(0, 3000));

    // ── Verdict ──────────────────────────────────────────────────────────────
    const procHits = samples.filter(s => s.sides && s.sides.some(x =>
      x.procVisible && !x.forceProc));
    report.procSamples = procHits.length;
    report.procFirstHit = procHits.length ? { phase: procHits[0].phase,
      sides: procHits[0].sides } : null;
    const pass = selBound && matchBound && procHits.length === 0;
    report.verdict = pass ? 'PASS' : 'FAIL';
    report.detail = pass ? 'both phases bound real models; procedural never visible' :
      ('selectBound=' + selBound + ' matchBound=' + matchBound +
       ' procVisibleSamples=' + procHits.length);
    console.error('RESULT: ' + report.verdict + ' — ' + report.detail);
  }catch(e){
    report.detail = 'HARNESS ERROR: ' + (e && e.message || e);
    console.error(report.detail);
    report.verdict = 'ERROR';
  }
  report.pageErrors = g.pageErrors.slice(0, 12);
  report.pageErrorCount = g.pageErrors.length;
  fs.writeFileSync(path.join(OUT, 'loadorder_report_' + TAG + '.json'),
    JSON.stringify(report, null, 1));
  try{ await g.browser.close(); g.srv.close(); }catch(e){}
  process.exit(report.verdict === 'PASS' ? 0 : 1);
})().catch(e => { console.error('HARNESS ERROR: ' + (e && e.stack || e)); process.exit(2); });
