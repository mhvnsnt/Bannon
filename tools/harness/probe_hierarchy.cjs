// probe_hierarchy.cjs — replicate the playtest's PROCEDURAL hierarchy check:
// spawn PANTERA with p1Alt='PROCEDURAL' and read f._forceProc.
// Run against pristine #152 and the fixed engine to see if the fix changed it.
const { chromium } = require('playwright');
const { selectAndFight, sleep } = require('./tools/harness/harness_lib.cjs');
const URL = process.env.BANNON_DEPLOY_URL;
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
  const g = { page, log: (m) => console.log('  ' + m), waitFor: async (pred, ms) => {
    const e = Date.now() + ms; while (Date.now() < e) { if (await pred()) return true; await sleep(500); } return false; } };
  console.log('spawning PANTERA/BANNON p1Alt=PROCEDURAL');
  try { await Promise.race([selectAndFight(g, 'PANTERA', 'BANNON', 'PROCEDURAL', null), sleep(180000).then(() => null)]); }
  catch (e) { console.log('selectAndFight threw: ' + String(e.message).slice(0, 200)); }
  await sleep(5000);
  const r = await safeEval(() => {
    try {
      const F = new Function('return (typeof fighters !== "undefined") ? fighters : []')();
      const f = F && F[0];
      if (!f) return { error: 'no fighters' };
      return { name: (f.opts && f.opts.name) || f.name, hasModel: !!f.model,
               forceProc: !!f._forceProc, modelFailed: !!f._modelFailed,
               matchSetup: (typeof MATCH_SETUP !== 'undefined') ? MATCH_SETUP : (window.MATCH_SETUP || null) };
    } catch (e) { return { error: String(e) }; }
  }, { error: 'eval failed' });
  console.log('RESULT ' + JSON.stringify(r));
  await browser.close();
})().catch(e => { console.error('FATAL', e); process.exit(1); });
