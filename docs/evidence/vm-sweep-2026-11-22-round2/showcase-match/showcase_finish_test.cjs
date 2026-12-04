// showcase_finish_test.cjs — FOCUSED finish-path test on the v3 deploy.
// Run 2 proved the pin DECLARE works via _fall but the live simulation is
// frozen (Rapier defect, owned by #273/movement lane), so the full pin flow
// (startPin -> 3-count) and the live submission tick can't run. This run
// verifies the two things run 2 could not:
//   (1) the TAPOUT declare path: _v77StartSubmission + an hp drop >= 50
//       with the meter closed -> the brick's poll must declare SUBMISSION.
//       The meter close is simulated (the live tick is dead), so this
//       verifies the brick's poll logic, not the live submission.
//   (2) the WINNER SCREEN appears after a declare (run 2 closed ~1s after
//       the declare, before the beat elapsed).
// It also re-tests a second play() after a match ends (pin _fall path).
// Phone conditions, video recorded. Expected runtime ~5-6 min.
// Run ON the VM:
//   NODE_PATH=/home/ubuntu/bannon-scale-probe/node_modules \
//   BANNON_CHROMIUM=$HOME/.cache/ms-playwright/chromium-1200/chrome-linux64/chrome \
//   node showcase_finish_test.cjs
const fs = require('fs');
const path = require('path');

const URL = process.env.BANNON_URL || 'http://127.0.0.1/bannon-v3/BANNON_v150.html';
const OUT = path.join(__dirname, 'evidence_finish');
fs.mkdirSync(OUT, { recursive: true });
const sleep = ms => new Promise(r => setTimeout(r, ms));

(async () => {
  const { chromium } = require('playwright-core');
  const T0 = Date.now();
  const t = () => +((Date.now() - T0)/1000).toFixed(1);
  const log = [];
  const say = (m) => { log.push({ t: t(), what: m }); console.log('[' + t() + 's] ' + m); };
  const pageErrors = [];
  const results = { menuAt: null, bell1At: null, subTest: {}, winner1: {}, bell2At: null, pinTest: {}, winner2: {} };
  const flush = (phase) => {
    try{
      fs.writeFileSync(path.join(OUT, 'finish_report.json'),
        JSON.stringify({ phase, results, log, pageErrorCount: pageErrors.length,
          shots: fs.readdirSync(OUT).filter(f => f.endsWith('.png')) }, null, 1));
      say('report flushed (' + phase + ')');
    }catch(e){ say('FLUSH FAILED: ' + String(e.message).slice(0, 100)); }
  };

  const browser = await chromium.launch({
    executablePath: process.env.BANNON_CHROMIUM,
    args: ['--use-gl=angle', '--use-angle=swiftshader', '--no-sandbox',
           '--autoplay-policy=no-user-gesture-required',
           '--disable-dev-shm-usage', '--js-flags=--max-old-space-size=2048']
  });
  const ctx = await browser.newContext({
    viewport: { width: 412, height: 915 },
    isMobile: true, hasTouch: true, deviceScaleFactor: 1,
    recordVideo: { dir: OUT, size: { width: 412, height: 915 } }
  });
  const page = await ctx.newPage();
  const CDP = await page.context().newCDPSession(page);
  await CDP.send('Network.enable');
  await CDP.send('Network.emulateNetworkConditions', { offline: false, latency: 100,
    downloadThroughput: 375000, uploadThroughput: 125000 });
  await CDP.send('Emulation.setCPUThrottlingRate', { rate: 2 });
  page.on('pageerror', e => { pageErrors.push(String(e.message || e).slice(0, 120)); });

  const showcaseStatus = () => page.evaluate(() => {
    try{ const M = window.BANNON_SHOWCASE_MATCH.status();
      return { finished: M.finished, finish: M.finish, gs: M.gameState, active: M.active }; }
    catch(e){ return { finished: false, gs: 'err' }; }
  }).catch(() => ({ finished: false, gs: 'eval-err' }));

  const waitBell = async (maxS, label) => {
    for (let i = 0; i < maxS / 2; i++){
      const st = await page.evaluate(() => {
        try{ const M = window.BANNON_SHOWCASE_MATCH.status(); return { bellAt: M.bellAt, gs: M.gameState }; }
        catch(e){ return { bellAt: null, gs: 'err' }; }
      }).catch(() => ({ bellAt: null, gs: 'eval-err' }));
      if (st.bellAt){ say(label + ' BELL at ' + t() + 's'); return t(); }
      await sleep(2000);
    }
    say(label + ' NO BELL in ' + maxS + 's');
    return null;
  };

  const waitDeclare = async (maxS, label) => {
    for (let i = 0; i < maxS / 2; i++){
      const st = await showcaseStatus();
      if (st.finished){ say(label + ' DECLARED at ' + t() + 's: ' + JSON.stringify(st.finish) + ' gs=' + st.gs); return st; }
      await sleep(2000);
    }
    const st = await showcaseStatus();
    say(label + ' NO DECLARE in ' + maxS + 's (gs=' + st.gs + ')');
    return null;
  };

  say('goto ' + URL);
  await page.goto(URL, { waitUntil: 'commit', timeout: 120000 });

  // ---- BOOT (same fixed wait as run 2) ---------------------------------
  let seenBoot = false;
  for (let i = 0; i < 60; i++){
    const exists = await page.evaluate(() => !!document.getElementById('bootScreen')).catch(() => false);
    if (exists){ seenBoot = true; break; }
    await sleep(2000);
  }
  say('boot screen seen: ' + seenBoot);
  let menuAt = null;
  for (let i = 0; i < 210; i++){
    const gone = await page.evaluate(() => !document.getElementById('bootScreen')).catch(() => false);
    if (gone){ menuAt = t(); break; }
    await sleep(2000);
  }
  results.menuAt = menuAt;
  if (menuAt == null){ say('BOOT TIMEOUT — aborting'); flush('boot-timeout'); await browser.close(); process.exit(2); }
  say('MENU at ' + menuAt + 's');
  let engineReady = false;
  for (let i = 0; i < 60; i++){
    engineReady = await page.evaluate(() => {
      try{ return typeof window.startFight === 'function' &&
        typeof window.BANNON_SHOWCASE_MATCH !== 'undefined'; }catch(e){ return false; }
    }).catch(() => false);
    if (engineReady) break;
    await sleep(2000);
  }
  if (!engineReady){ say('ENGINE NEVER READY — aborting'); flush('engine-not-ready'); await browser.close(); process.exit(2); }
  say('engine ready at ' + t() + 's');

  // ---- SCAFFOLD + PLAY (match 1) ---------------------------------------
  const inject = await page.evaluate(() => {
    try{
      new Function("CHAR_MODEL_DEFAULTS.LOCOMOTIVE = { url: 'assets/models/2k26/locomotive/locomotive_albert_1999.glb', name: 'LOCOMOTIVE · Albert 1999 (test scaffold — #269 branch)' };")();
      return window.BANNON_SHOWCASE_MATCH.preflight();
    }catch(e){ return { ok: false, err: String(e.message).slice(0, 120) }; }
  }).catch(e => ({ ok: false, err: String(e.message).slice(0, 120) }));
  say('preflight after scaffold: ' + JSON.stringify(inject).slice(0, 300));
  if (!inject || !inject.ok){ say('PREFLIGHT FAIL — aborting'); flush('preflight-fail'); await browser.close(); process.exit(2); }
  const play1 = await page.evaluate(() => {
    try{ return window.BANNON_SHOWCASE_MATCH.play({ demo: true }); }
    catch(e){ return { ok: false, reason: 'eval-error', detail: String(e.message).slice(0, 120) }; }
  }).catch(e => ({ ok: false, reason: 'harness-error' }));
  say('play1: ' + JSON.stringify(play1).slice(0, 400));
  if (!play1 || !play1.ok){ say('PLAY1 FAIL — aborting'); flush('play-fail'); await browser.close(); process.exit(2); }
  results.bell1At = await waitBell(180, 'match1');
  if (!results.bell1At){ flush('no-bell-1'); await browser.close(); process.exit(2); }
  await sleep(5000);

  // ---- SUB TEST --------------------------------------------------------
  // Step 1: start the hold + drop hp 60 in the same tick. If the meter
  // never went live (dead tick), the poll declares on its next 100ms tick.
  const sub1 = await page.evaluate(() => {
    try{
      const F = new Function('return fighters')();
      if (!F[0] || !F[1]) return { called: false, err: 'fighters missing' };
      const hp0 = F[1].hp;
      window._v77StartSubmission(F[0], F[1], 'SUBMISSION');
      F[1].hp = hp0 - 60;
      const m = document.getElementById('subMeter');
      return { called: true, hp0, hpAfter: F[1].hp,
               meterExists: !!m, meterActive: !!(m && m._subActive) };
    }catch(e){ return { called: false, err: String(e.message).slice(0, 200) }; }
  }).catch(e => ({ called: false, err: String(e.message).slice(0, 120) }));
  results.subTest.step1 = sub1;
  say('sub step1: ' + JSON.stringify(sub1));
  let subDeclared = await waitDeclare(10, 'sub-step1');
  // Step 2 (only if step 1 did not declare): the meter went live but the
  // tick never resolves it — simulate the meter closing after a tapout.
  if (!subDeclared && sub1.called){
    const sub2 = await page.evaluate(() => {
      try{
        const m = document.getElementById('subMeter');
        if (m) m._subActive = false;
        const F = new Function('return fighters')();
        return { meterClosed: true, hpNow: F[1] ? F[1].hp : null };
      }catch(e){ return { meterClosed: false, err: String(e.message).slice(0, 120) }; }
    }).catch(e => ({ meterClosed: false, err: String(e.message).slice(0, 120) }));
    results.subTest.step2 = sub2;
    say('sub step2 (meter close simulated): ' + JSON.stringify(sub2));
    subDeclared = await waitDeclare(10, 'sub-step2');
  }
  results.subTest.declared = subDeclared;
  results.subTest.path = subDeclared ? (results.subTest.step2 ? 'meter-close-simulated' : 'meter-never-live') : 'no-declare';
  flush('sub');

  // ---- WINNER SCREEN (match 1) ------------------------------------------
  if (subDeclared){
    await sleep(15000); // beat (PIN/SUB_BEAT_MS) + 'X TAKES IT' -> 'X WINS'
    const w1 = await showcaseStatus();
    const w1dom = await page.evaluate(() => {
      try{
        const gs = new Function('return gameState')();
        const texts = [];
        document.querySelectorAll('[id*="inner" i], [id*="esult" i], [class*="inner" i]').forEach(el => {
          const txt = String(el.textContent || '').trim();
          if (txt) texts.push({ id: el.id, cls: String(el.className).slice(0, 40), text: txt.slice(0, 80) });
        });
        return { gs, texts: texts.slice(0, 10) };
      }catch(e){ return { gs: 'err', texts: [] }; }
    }).catch(() => ({ gs: 'eval-err', texts: [] }));
    results.winner1 = { status: w1, dom: w1dom };
    say('winner1: ' + JSON.stringify(results.winner1).slice(0, 600));
    await page.screenshot({ path: path.join(OUT, 'f1_winner_sub.png') });
  } else {
    await page.screenshot({ path: path.join(OUT, 'f1_no_declare.png') });
  }
  flush('winner1');

  // ---- PIN TEST (match 2 — second play() after a finish) ----------------
  const gsNow = await page.evaluate(() => { try{ return new Function('return gameState')(); }catch(e){ return 'err'; } }).catch(() => 'eval-err');
  say('gs before match 2: ' + gsNow + ' (elapsed ' + t() + 's)');
  if (gsNow === 'winner' || gsNow === 'roundend' || gsNow === 'menu' || gsNow === 'select'){
    const play2 = await page.evaluate(() => {
      try{ return window.BANNON_SHOWCASE_MATCH.play({ demo: true }); }
      catch(e){ return { ok: false, reason: 'eval-error', detail: String(e.message).slice(0, 120) }; }
    }).catch(e => ({ ok: false, reason: 'harness-error' }));
    results.pinTest.play2 = play2;
    say('play2: ' + JSON.stringify(play2).slice(0, 400));
    if (play2 && play2.ok){
      results.bell2At = await waitBell(180, 'match2');
      if (results.bell2At){
        await sleep(5000);
        const pinCall = await page.evaluate(() => {
          try{
            const F = new Function('return fighters')();
            if (!F[0] || !F[1]) return { called: false, err: 'fighters missing' };
            F[1].hp = 5;
            window.BANNON_PINS._fall(F[0], F[1]);
            return { called: true };
          }catch(e){ return { called: false, err: String(e.message).slice(0, 200) }; }
        }).catch(e => ({ called: false, err: String(e.message).slice(0, 120) }));
        results.pinTest.fallCall = pinCall;
        say('pin _fall: ' + JSON.stringify(pinCall));
        const pinDeclared = await waitDeclare(10, 'pin-_fall');
        results.pinTest.declared = pinDeclared;
        if (pinDeclared){
          await sleep(15000);
          const w2 = await showcaseStatus();
          const w2dom = await page.evaluate(() => {
            try{
              const gs = new Function('return gameState')();
              const texts = [];
              document.querySelectorAll('[id*="inner" i], [id*="esult" i], [class*="inner" i]').forEach(el => {
                const txt = String(el.textContent || '').trim();
                if (txt) texts.push({ id: el.id, cls: String(el.className).slice(0, 40), text: txt.slice(0, 80) });
              });
              return { gs, texts: texts.slice(0, 10) };
            }catch(e){ return { gs: 'err', texts: [] }; }
          }).catch(() => ({ gs: 'eval-err', texts: [] }));
          results.winner2 = { status: w2, dom: w2dom };
          say('winner2: ' + JSON.stringify(results.winner2).slice(0, 600));
          await page.screenshot({ path: path.join(OUT, 'f2_winner_pin.png') });
        } else {
          await page.screenshot({ path: path.join(OUT, 'f2_no_declare.png') });
        }
      }
    }
  } else {
    results.pinTest.note = 'skipped: gs=' + gsNow;
    say('match 2 skipped (gs=' + gsNow + ')');
  }
  flush('done');

  await ctx.close();
  await browser.close();
  try{
    const vids = fs.readdirSync(OUT).filter(f => f.endsWith('.webm'));
    for (const v of vids){
      const dst = path.join(OUT, 'showcase_finishes.webm');
      if (v !== 'showcase_finishes.webm') fs.renameSync(path.join(OUT, v), dst);
      say('video: ' + dst + ' (' + fs.statSync(dst).size + ' B)');
    }
  }catch(e){ say('video rename failed: ' + String(e.message).slice(0, 120)); }
  flush('closed');
  say('FINISH TEST COMPLETE in ' + t() + 's (pageErrors: ' + pageErrors.length + ')');
  process.exit(0);
})().catch(e => {
  console.error('HARNESS FATAL: ' + (e && e.stack || e));
  try{
    fs.writeFileSync(path.join(OUT, 'harness_fatal.json'), JSON.stringify({ t: Date.now(), error: String(e && e.stack || e) }, null, 1));
  }catch(_){}
  process.exit(3);
});
