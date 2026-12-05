// probe_desk2.cjs — lane i4i run 2 of the commentary-desk live probe (merged head 957c28e9).
// Changes vs probe_desk.cjs (run 1 failed ENGINE NEVER READY after 13 min — evaluates
// timed out while the page made progress in 5-6 min compute blocks under load avg 23-32):
//  - NO video recording (saves CPU + removes screencast overhead on a saturated VM).
//  - ev() cap 45s (was 15s): the main thread runs multi-minute tasks; a 15s cap can never land.
//  - Boot-phase sampling: logs bootPhase/bootPct text during waits, so a stall shows WHERE.
//  - Navigation tracking: run 1 fetched the HTML twice (~76s apart) — count 'load' events.
//  - Console capture: ALL console lines (capped) to desk_console2.log, not just BANNON_DESK.
//  - Same gates/screenshots as run 1 (desk visible in match + suit switch).
const fs = require('fs');
const path = require('path');
const URL = process.env.BANNON_URL || 'http://127.0.0.1:8126/desk/BANNON_v150.html';
const OUT = process.env.BANNON_OUT || path.join(__dirname, 'evidence-i4i2');
fs.mkdirSync(OUT, { recursive: true });
const sleep = ms => new Promise(r => setTimeout(r, ms));

(async () => {
  const { chromium } = require('playwright-core');
  const T0 = Date.now();
  const t = () => +((Date.now() - T0)/1000).toFixed(1);
  const say = (m) => console.log('[' + t() + 's] ' + m);
  const consoleLines = [];
  const pageErrors = [];
  let loadCount = 0;
  const browser = await chromium.launch({
    executablePath: process.env.BANNON_CHROMIUM,
    args: ['--use-gl=angle', '--use-angle=swiftshader', '--no-sandbox',
           '--autoplay-policy=no-user-gesture-required',
           '--disable-dev-shm-usage', '--js-flags=--max-old-space-size=2048']
  });
  const ctx = await browser.newContext({
    viewport: { width: 412, height: 915 }, isMobile: true, hasTouch: true, deviceScaleFactor: 1
  });
  const page = await ctx.newPage();
  const ev = (fn, ms) => Promise.race([
    page.evaluate(fn).then(v => ({ ok: true, v })).catch(e => ({ ok: false, err: String(e && e.message || e) })),
    sleep(ms || 45000).then(() => ({ ok: false, timeout: true }))
  ]);
  page.on('console', m => { const s = '[' + m.type() + '] ' + m.text(); if (consoleLines.length < 2000) consoleLines.push(s); });
  page.on('pageerror', e => pageErrors.push(String(e && e.message || e)));
  page.on('crash', () => { say('PAGE CRASHED (renderer gone)'); pageErrors.push('PAGE CRASH'); });
  page.on('load', () => { loadCount++; say('LOAD event #' + loadCount); });
  const bootPhase = async () => {
    const r = await ev(() => {
      const p = document.getElementById('bootPhase');
      const c = document.getElementById('bootPct');
      const bs = document.getElementById('bootScreen');
      return { hasBoot: !!bs, phase: p ? p.textContent : null, pct: c ? c.textContent : null,
               ready: document.readyState,
               startFight: typeof window.startFight === 'function',
               showcase: typeof window.BANNON_SHOWCASE_MATCH !== 'undefined',
               desk: typeof window.BANNON_DESK !== 'undefined' };
    }, 45000);
    return r;
  };
  say('goto ' + URL);
  await page.goto(URL, { waitUntil: 'commit', timeout: 120000 });
  let menuAt = null;
  for (let i = 0; i < 60; i++){
    const r = await bootPhase();
    if (r.ok && r.v && !r.v.hasBoot){ menuAt = t(); say('MENU at ' + menuAt + 's (loads=' + loadCount + ')'); break; }
    if (i % 2 === 0) say('waiting menu i=' + i + ' ' + JSON.stringify(r.ok ? r.v : r) + ' loads=' + loadCount);
    await sleep(5000);
  }
  if (menuAt === null){ say('MENU NEVER ARRIVED'); await browser.close(); process.exit(2); }
  let engineReady = false;
  for (let i = 0; i < 30; i++){
    const r = await bootPhase();
    if (r.ok && r.v && r.v.startFight && r.v.showcase){ engineReady = true; say('ENGINE READY at ' + t() + 's'); break; }
    say('waiting engine i=' + i + ' ' + JSON.stringify(r.ok ? r.v : r) + ' loads=' + loadCount);
    await sleep(5000);
  }
  if (!engineReady){ say('ENGINE NEVER READY'); await browser.close(); process.exit(2); }
  await sleep(2000);
  const playResult = await ev(() => {
    try{ return window.BANNON_SHOWCASE_MATCH.play({ demo: true }); }
    catch(e){ return { ok: false }; }
  });
  if (!playResult.ok || !playResult.v || !playResult.v.ok){ say('PLAY FAILED ' + JSON.stringify(playResult)); await browser.close(); process.exit(2); }
  say('PLAY OK');
  let bellAt = null;
  for (let i = 0; i < 60; i++){
    const r = await ev(() => { try{ return window.BANNON_SHOWCASE_MATCH.status(); }catch(e){ return {}; } }, 15000);
    if (r.ok && r.v && r.v.bellAt){ bellAt = t(); say('BELL at ' + bellAt + 's'); break; }
    if (i % 15 === 0) say('waiting bell i=' + i + ' ' + JSON.stringify(r.ok ? r.v : r));
    await sleep(2000);
  }
  if (bellAt === null){ say('BELL NEVER RANG'); await browser.close(); process.exit(2); }
  await sleep(20000); // desk GLBs + ref GLB load
  const status1r = await ev(() => {
    try{ return window.BANNON_DESK ? window.BANNON_DESK.status() : 'NO_BANNON_DESK'; }catch(e){ return 'ERR:' + e.message; }
  });
  const status1 = status1r.ok ? status1r.v : ('ERR:' + JSON.stringify(status1r));
  say('DESK STATUS 1: ' + JSON.stringify(status1));
  const sceneR = await ev(() => {
    try{
      const sc = new Function('return scene')();
      const out = [];
      sc.traverse(o => {
        if (o.userData && o.userData.deskSeat){
          let meshes = 0, skinned = 0;
          o.traverse(c => { if (c.isMesh){ meshes++; if (c.isSkinnedMesh) skinned++; } });
          out.push({ seat: o.userData.deskSeat, key: o.userData.deskKey,
                     pos: [+o.position.x.toFixed(2), +o.position.y.toFixed(2), +o.position.z.toFixed(2)],
                     yaw: +o.rotation.y.toFixed(2), visible: o.visible, meshes, skinned,
                     suit: o.userData.deskSuit || null });
        }
      });
      return out;
    }catch(e){ return 'ERR:' + e.message; }
  });
  const sceneInfo = sceneR.ok ? sceneR.v : ('ERR:' + JSON.stringify(sceneR));
  say('DESK SCENE: ' + JSON.stringify(sceneInfo));
  await page.screenshot({ path: path.join(OUT, 'desk_broadcast.png') });
  say('shot desk_broadcast.png');
  await ev(() => {
    try{
      window.FREECAM.on = true;
      window.freecamTarget = () => null;
      window.FREECAM.tx = 0; window.FREECAM.ty = 1.0; window.FREECAM.tz = -6.0;
      window.FREECAM.yaw = 0; window.FREECAM.dist = 4.7; window.FREECAM.pitch = 0.32;
    }catch(e){}
  });
  await sleep(3000);
  const suit1 = (status1 && status1.suit) || 'unknown';
  await page.screenshot({ path: path.join(OUT, 'desk_close_' + suit1 + '.png') });
  say('shot desk_close_' + suit1 + '.png');
  const suit2r = await ev(() => {
    try{ return window.BANNON_DESK.switchSuit(); }catch(e){ return 'ERR:' + e.message; }
  });
  const suit2 = suit2r.ok ? suit2r.v : ('ERR:' + JSON.stringify(suit2r));
  say('switchSuit() -> ' + suit2);
  await sleep(3000);
  await page.screenshot({ path: path.join(OUT, 'desk_close_' + suit2 + '.png') });
  say('shot desk_close_' + suit2 + '.png');
  const status2r = await ev(() => {
    try{ return window.BANNON_DESK ? window.BANNON_DESK.status() : 'NO_BANNON_DESK'; }catch(e){ return 'ERR:' + e.message; }
  });
  const status2 = status2r.ok ? status2r.v : ('ERR:' + JSON.stringify(status2r));
  say('DESK STATUS 2: ' + JSON.stringify(status2));
  await ev(() => { try{ window.FREECAM.on = false; }catch(e){} });
  await sleep(3000);
  await page.screenshot({ path: path.join(OUT, 'desk_broadcast_after.png') });
  say('shot desk_broadcast_after.png');
  const report = { url: URL, status1, sceneInfo, suit1, suit2, status2,
                   consoleLines, pageErrors, loadCount, elapsed_s: t() };
  fs.writeFileSync(path.join(OUT, 'desk_probe_report.json'), JSON.stringify(report, null, 2));
  fs.writeFileSync(path.join(OUT, 'desk_console2.log'), consoleLines.join('\n'));
  let ok = true; const problems = [];
  if (!status1 || status1.built !== true){ ok = false; problems.push('desk not built'); }
  if (status1 && status1.visible !== true){ ok = false; problems.push('desk not visible during fight'); }
  if (status1 && (!status1.seats || status1.seats.length !== 3)){ ok = false; problems.push('seat count != 3'); }
  (status1.seats || []).forEach(s => {
    if (!s.usingGLB){ ok = false; problems.push('seat ' + s.seat + ' (' + s.key + ') not on real GLB'); }
  });
  if (suit1 === suit2){ ok = false; problems.push('suit did not switch (' + suit1 + ' -> ' + suit2 + ')'); }
  if (pageErrors.length){ ok = false; problems.push(pageErrors.length + ' page errors: ' + pageErrors.join(' | ').slice(0, 300)); }
  say(ok ? 'VERDICT: PASS' : 'VERDICT: FAIL — ' + problems.join('; '));
  await ctx.close();
  await browser.close();
  process.exit(ok ? 0 : 3);
})();
