// probe_reanchor.cjs — does stepAR's >1.4m re-anchor ever fire after spawn?
// Logs root position, animJoint pelvis, body pelvis, _ar identity, RK_BODY/ready.
// Uses the harness_lib boot + selectAndFight flow (same as probe_rope_stress.cjs).
const { chromium } = require('playwright');
const fs = require('fs');
const { selectAndFight, sleep } = require('./tools/harness/harness_lib.cjs');
const URL = process.env.BANNON_DEPLOY_URL || 'http://127.0.0.1:8934/BANNON_v150.html';
const OUT = process.env.BANNON_REANCHOR_OUT || '/home/ubuntu/bannon-playtest/probe-reanchor.json';
const SECS = parseInt(process.env.BANNON_REANCHOR_SECS || '90', 10);
(async () => {
  const browser = await chromium.launch({ args: ['--no-sandbox'] });
  const page = await browser.newPage({ viewport: { width: 390, height: 844 } });
  const safeEval = async (fn, fallback, ...args) => {
    try { return await Promise.race([page.evaluate(fn, ...args), new Promise((_, rej) => setTimeout(() => rej(new Error('eval timeout')), 20000))]); }
    catch (e) { return fallback; } };
  console.log('booting ' + URL);
  await page.goto(URL, { waitUntil: 'commit', timeout: 90000 });
  await sleep(5000);
  const end = Date.now() + 300000;
  while (Date.now() < end) {
    const done = await safeEval(() => {
      const el = document.getElementById('bootScreen') || document.getElementById('loadScreen') ||
        document.querySelector('.boot, #boot, #splash');
      const vis = el && el.offsetParent !== null;
      const txt = document.body ? document.body.innerText : '';
      return !vis && !/loading move clips|loading\s+\d+%/i.test(txt);
    }, false);
    if (done) break;
    await sleep(1000);
  }
  await safeEval(() => { window.__reanchor = { firstAr: null, rebuilds: 0, lastAr: null }; }, null);
  const g = { page, log: (m) => console.log('  ' + m), waitFor: async (pred, ms) => {
    const e = Date.now() + ms; while (Date.now() < e) { if (await pred()) return true; await sleep(500); } return false; } };
  console.log('starting fight PANTERA vs BANNON');
  try { await Promise.race([selectAndFight(g, 'PANTERA', 'BANNON'), sleep(180000).then(() => null)]); }
  catch (e) { console.log('selectAndFight threw: ' + String(e.message).slice(0, 200)); }
  const samples = [];
  const t0 = Date.now();
  while (Date.now() - t0 < SECS * 1000) {
    await sleep(1000);
    const t = +((Date.now() - t0) / 1000).toFixed(1);
    const s = await safeEval(() => {
      try {
        const F = new Function('return (typeof fighters!=="undefined")?fighters:[]')();
        const f = F && F[0];
        if (!f) return { err: 'no fighters' };
        const ra = window.__reanchor || (window.__reanchor = { firstAr: null, rebuilds: 0, lastAr: null });
        if (f._ar) { if (!ra.firstAr) { ra.firstAr = f._ar; ra.lastAr = f._ar; } else if (f._ar !== ra.lastAr) { ra.rebuilds++; ra.lastAr = f._ar; } }
        let anim = null; try { const a = f.animJoint('pelvis'); anim = [a.x, a.y, a.z].map(v => +v.toFixed(2)); } catch (e) {}
        let body = null; try { const b = f._ar.byName.pelvis.translation(); body = [b.x, b.y, b.z].map(v => +v.toFixed(2)); } catch (e) {}
        return {
          state: f.state, x: +f.x.toFixed(2), z: +f.z.toFixed(2),
          root: f.root ? [f.root.position.x, f.root.position.y, f.root.position.z].map(v => +v.toFixed(2)) : null,
          animPelvis: anim, bodyPelvis: body, hasAr: !!f._ar, rebuilds: ra.rebuilds,
          rkBody: !!window.RK_BODY, ready: !!(window.BPHYS && window.BPHYS.ready && window.BPHYS.ready()),
          ragdoll: !!f.ragdoll,
        };
      } catch (e) { return { err: String(e) }; }
    }, { err: 'eval failed' });
    const row = { t, ...s };
    samples.push(row);
    console.log(JSON.stringify(row));
  }
  fs.writeFileSync(OUT, JSON.stringify({ url: URL, samples }, null, 1));
  console.log('wrote', OUT);
  await browser.close();
})().catch(e => { console.error('FATAL', e); process.exit(1); });
