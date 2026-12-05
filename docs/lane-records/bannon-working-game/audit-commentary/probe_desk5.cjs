// probe_desk5.cjs — lane i4i run 7 (NO BELL WAIT — desk polls straight after PLAY OK) of the commentary-desk live probe (merged head 957c28e9).
// Changes vs probe_desk2.cjs (run 3 reached ENGINE READY at 393s, then PLAY FAILED on a
// 45s evaluate timeout):
//  - play({demo:true, allowProcedural:true}): play() FAILS CLOSED on preflight — TOXIN has
//    NO model row in the head HTML, so play({demo:true}) can never return ok. Procedural
//    TOXIN is fine for a desk probe.
//  - A play timeout is NOT fatal: poll status().active for up to ~5 min (the match may have
//    started in-page while the renderer was unresponsive), retry play() once mid-way.
//  - Bell loop already capped (60 iters / 15s ev) in probe_desk2.cjs.
const fs = require('fs');
const path = require('path');
const URL = process.env.BANNON_URL || 'http://127.0.0.1:8126/desk/BANNON_v150.html';
const OUT = process.env.BANNON_OUT || path.join(__dirname, 'evidence-i4i3');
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
           '--disable-dev-shm-usage', '--js-flags=--max-old-space-size=4096']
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
// play() FAILS CLOSED without a real model for both men (preflight) — TOXIN has NO
// model row anywhere in the head HTML (no CHAR_MODEL, no default, no library), so
// play({demo:true}) can NEVER succeed here. allowProcedural:true is REQUIRED for the
// showcase to start at all (TOXIN fights procedural — fine for a desk probe).
// The play evaluate itself can also time out while the renderer is unresponsive, even
// when the match DID start in-page — so a timeout is NOT fatal: poll status().active.
async function tryPlay(){
  return await ev(() => {
    try{ return window.BANNON_SHOWCASE_MATCH.play({ demo: true, allowProcedural: true }); }
    catch(e){ return { ok: false, reason: 'threw:' + e.message }; }
  }, 45000);
}
async function matchActive(){
  const r = await ev(() => { try{ const s = window.BANNON_SHOWCASE_MATCH.status(); return { active: !!s.active, bellAt: s.bellAt || null, gs: s.gameState }; }catch(e){ return {}; } }, 20000);
  return r;
}
const playResult = await tryPlay();
say('PLAY attempt 1: ' + JSON.stringify(playResult.ok ? playResult.v : playResult));
let started = !!(playResult.ok && playResult.v && playResult.v.ok);
if (!started){
  // Grace period: the match may have started in-page despite the timeout/return.
  for (let i = 0; i < 30 && !started; i++){
    const a = await matchActive();
    say('play-confirm i=' + i + ' ' + JSON.stringify(a.ok ? a.v : a));
    if (a.ok && a.v && a.v.active){ started = true; break; }
    if (i === 14){
      const r2 = await tryPlay();
      say('PLAY attempt 2: ' + JSON.stringify(r2.ok ? r2.v : r2));
      if (r2.ok && r2.v && r2.v.ok){ started = true; break; }
    }
    await sleep(10000);
  }
}
if (!started){ say('PLAY FAILED — no match started'); await browser.close(); process.exit(2); }
say('PLAY OK');
  // RUN 7 CHANGE: no bell wait. The desk builds as soon as gameState='fight'
  // (update() ticks every 33ms) — runs 4+6 showed the desk GLBs fetched within
  // ~1 min of PLAY OK, and the renderer crashed 5+ min later during the bell
  // wait. Poll BANNON_DESK.status() directly and shoot the moment all seats
  // are on real GLBs.
  let deskReady = false, earlyShot = false;
  for (let i = 0; i < 30 && !deskReady; i++){
    const r = await ev(() => {
      try{ return window.BANNON_DESK ? window.BANNON_DESK.status() : 'NO_BANNON_DESK'; }catch(e){ return 'ERR:' + e.message; }
    }, 15000);
    const s = r.ok ? r.v : null;
    say('desk-poll i=' + i + ' ' + JSON.stringify(r.ok ? r.v : r));
    if (s && typeof s === 'object' && s.built && s.visible){
      if (!earlyShot){
        earlyShot = true;
        try{ await page.screenshot({ path: path.join(OUT, 'desk_broadcast_early.png') }); say('shot desk_broadcast_early.png (built, GLBs may still load)'); }
        catch(e){ say('early shot failed: ' + e.message); }
      }
      const seats = s.seats || [];
      const allGLB = seats.length === 3 && seats.every(x => x.usingGLB);
      const cody = seats.find(x => x.key === 'CODY_CALLAHAN');
      const suits = cody && cody.suitsLoaded && cody.suitsLoaded.sober && cody.suitsLoaded.stressed;
      if (allGLB && suits){ deskReady = true; say('DESK READY at ' + t() + 's (all seats on GLB, both suits loaded)'); break; }
    }
    await sleep(3000);
  }
  if (!deskReady) say('DESK POLL EXHAUSTED — proceeding with whatever state the page is in');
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
  async function shot(name){ try{ await page.screenshot({ path: path.join(OUT, name) }); say('shot ' + name); return true; }catch(e){ say('shot ' + name + ' FAILED: ' + e.message); return false; } }
  await shot('desk_broadcast.png');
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
  await shot('desk_close_' + suit1 + '.png');
  const suit2r = await ev(() => {
    try{ return window.BANNON_DESK.switchSuit(); }catch(e){ return 'ERR:' + e.message; }
  });
  const suit2 = suit2r.ok ? suit2r.v : ('ERR:' + JSON.stringify(suit2r));
  say('switchSuit() -> ' + suit2);
  await sleep(3000);
  await shot('desk_close_' + suit2 + '.png');
  const status2r = await ev(() => {
    try{ return window.BANNON_DESK ? window.BANNON_DESK.status() : 'NO_BANNON_DESK'; }catch(e){ return 'ERR:' + e.message; }
  });
  const status2 = status2r.ok ? status2r.v : ('ERR:' + JSON.stringify(status2r));
  say('DESK STATUS 2: ' + JSON.stringify(status2));
  await ev(() => { try{ window.FREECAM.on = false; }catch(e){} });
  await sleep(3000);
  await shot('desk_broadcast_after.png');
  const report = { url: URL, status1, sceneInfo, suit1, suit2, status2,
                   consoleLines, pageErrors, loadCount, elapsed_s: t() };
  fs.writeFileSync(path.join(OUT, 'desk_probe_report.json'), JSON.stringify(report, null, 2));
  fs.writeFileSync(path.join(OUT, 'desk_console5.log'), consoleLines.join('\n'));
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
