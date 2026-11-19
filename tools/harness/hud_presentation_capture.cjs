#!/usr/bin/env node
// HUD capture — same boot/fixture pattern as tools/harness/lift_truth.cjs (STICK_UP vs GOLEM, P2 human with
// no input so no AI interferes, bell rung via BANNON_PHASE.ringBell()), but every move is driven with REAL
// keyboard input (Playwright page.keyboard -> trusted CDP key events into the game's own key handler).
// Each shot logs every visible text element >=22px or in the central 60% of the screen.
const path = require('path'); const fs = require('fs');
const H = require(process.env.REPO ? path.join(process.env.REPO, 'tools/harness/harness_lib.cjs') : './harness_lib.cjs');
const { sleep, serve, INSTRUMENT } = H;
const { chromium } = require('playwright');
const outDir = process.argv[2]; const tag = process.argv[3] || 'run';
fs.mkdirSync(path.join(outDir, 'shots'), { recursive: true });
const log = [];
const G = (page, e) => page.evaluate(x => { try { return new Function('return (' + x + ')')(); } catch (er) { return { __err: String(er) }; } }, e).catch(e => ({ __err: String(e) }));
async function scan(page){
  return page.evaluate(() => {
    const out = []; const W = innerWidth, Hh = innerHeight;
    for (const el of document.querySelectorAll('body *')){
      let own = ''; for (const n of el.childNodes) if (n.nodeType === 3) own += n.textContent;
      own = own.trim(); if (!own) continue;
      const cs = getComputedStyle(el); if (cs.visibility === 'hidden' || cs.display === 'none') continue;
      let op = 1, p = el; while (p && p !== document.documentElement){ const c = getComputedStyle(p); op *= parseFloat(c.opacity); if (c.display === 'none') { op = 0; break; } p = p.parentElement; }
      if (op < 0.15) continue;
      const r = el.getBoundingClientRect(); if (r.width < 2 || r.height < 2 || r.bottom < 0 || r.top > Hh) continue;
      const fs = parseFloat(cs.fontSize), cx = (r.left + r.right) / 2 / W, cy = (r.top + r.bottom) / 2 / Hh;
      const central = cx > 0.2 && cx < 0.8 && cy > 0.2 && cy < 0.8;
      if (fs >= 22 || central) out.push({ text: own.slice(0, 60), fs: Math.round(fs), x: +cx.toFixed(2), y: +cy.toFixed(2), w: Math.round(r.width), h: Math.round(r.height), id: el.id || String(el.className||'') || el.tagName, op: +op.toFixed(2), central });
    }
    return out;
  });
}
let T0 = Date.now();
async function shot(page, name){
  await page.screenshot({ path: path.join(outDir, 'shots', name + '.png'), timeout: 15000 }).catch(()=>{});
  const big = await scan(page);
  const ann = await G(page, '(window.__announceLog||[]).slice(-3)');
  const lt = await G(page, '(function(){var e=document.getElementById("bannonLowerThird");return e?{on:e.classList.contains("blt-on"),text:e.innerText}:null})()');
  log.push({ shot: name, t: +((Date.now()-T0)/1000).toFixed(1), bigOrCentralText: big, lowerThird: lt, recentAnnounce: ann });
  console.log('[shot]', name, JSON.stringify(big.filter(b => !/^p[12]-name$/.test(b.id))).slice(0, 300));
}
const K = async (page, k, ms = 70) => { await page.keyboard.down(k); await sleep(ms); await page.keyboard.up(k); };
async function fixture(page, S){
  return page.evaluate(S => {
    const F = new Function('return fighters')(); const a = F[0], v = F[1];
    try{ a.resetForRound(-0.42); v.resetForRound(0.42); a.grappling = v.grappling = false; a.grappleStage = v.grappleStage = 0;
      a.grabTarget = v.grabTarget = null; a.grabbedBy = v.grabbedBy = null; a._liftSim = v._liftSim = null; }catch(e){}
    if (S.mA){ a.strikeMass = function(){ return S.mA/88; }; v.strikeMass = function(){ return S.mV/88; }; }
    const LP = window.BANNON_LIFTPHYS;
    if (S.stam != null) a.stamina = S.stam * (a.maxStamina||440);
    if (S.mf != null && LP){ const m = LP.body.exertOf(a); m.MF = S.mf; m.MA = 0; m.MR = 1 - S.mf; }
    window.__LT_PIN = (S.vPoise != null) ? { v, poise:S.vPoise, stam:(S.vStam||1) * (v.maxStamina||440) } : null;
    if (!window.__LT_PINLOOP){ window.__LT_PINLOOP = true; (function pin(){ requestAnimationFrame(pin); const P = window.__LT_PIN; if (!P) return; P.v.poise = P.poise; P.v.stamina = P.stam; })(); }
    if (S.mom != null) a.momentum = S.mom;
    return { stam: Math.round(a.stamina), n0: LP ? LP.log.length : 0 };
  }, S);
}
async function lockup(page){
  for (let tries = 0; tries < 3; tries++){
    await K(page, 'g', 60);
    const end = Date.now() + 6000;
    while (Date.now() < end){ const l = await G(page, '({gs:fighters[0].grappleStage, g:!!fighters[0].grappling, t:fighters[0].stateTime})'); if (l && l.g && l.gs === 1 && l.t > 0.25) return true; await sleep(200); }
  }
  return false;
}
(async () => {
  const port = +(process.env.PORT || 8931);
  const srv = await serve(port);
  const browser = await chromium.launch({ executablePath: '/usr/bin/google-chrome', headless: true,
    args: ['--use-angle=swiftshader', '--enable-unsafe-swiftshader', '--ignore-gpu-blocklist', '--no-sandbox', '--autoplay-policy=no-user-gesture-required', '--disable-dev-shm-usage'] });
  const ctx = await browser.newContext({ viewport: { width: 960, height: 540 }, recordVideo: { dir: outDir, size: { width: 960, height: 540 } } });
  const page = await ctx.newPage();
  const errs = []; page.on('pageerror', e => errs.push(String(e.message).split('\n')[0].slice(0, 160)));
  await page.addInitScript(INSTRUMENT);
  await page.goto(`http://127.0.0.1:${port}/BANNON_v150.html`, { waitUntil: 'commit', timeout: 120000 });
  const end = Date.now() + 240000; while (Date.now() < end){ if ((await G(page, 'typeof gameState!=="undefined"?gameState:null')) === 'menu') break; await sleep(500); }
  await sleep(3000);
  T0 = Date.now();
  await page.evaluate(() => { window.MATCH_SETUP = { p1Name:'STICK_UP', p2Name:'GOLEM', p1Control:'YOU', p2Control:'YOU' }; new Function('return startFight')()(); });
  // entrance window — announcements must not appear over the walk-out
  for (let i = 0; i < 4; i++){ await sleep(2200); await shot(page, `e0${i}_entrance`); }
  for (let i = 0; i < 40; i++){ const b = await G(page, '(function(){ var P = window.BANNON_PHASE; if (!P) return true; if (!P.officialMatch()) P.ringBell(); return P.officialMatch(); })()'); if (b === true) break; await sleep(500); }
  await sleep(400); await shot(page, 'f00_bell'); await sleep(1800); await shot(page, 'f01_bell_late');
  // STRIKES (real keys J / K / L)
  await fixture(page, { stam: 1 }); await sleep(1500);
  await K(page, 'j'); await sleep(300); await shot(page, 's01_jab');
  await K(page, 'k'); await sleep(300); await shot(page, 's02_cross');
  await K(page, 'l'); await sleep(350); await shot(page, 's03_kick');
  await sleep(1500);
  // CLEAN LIFT: G (lockup) then W+J (Fallaway Slam position) — same fixture as lift_truth 'clean'
  await fixture(page, { mA:110, mV:80, stam:1.0, mf:0, vPoise:30, vStam:1.0 }); await sleep(1500);
  const l1 = await lockup(page); await shot(page, 'g01_lockup');
  await page.keyboard.down('w'); await K(page, 'j'); await page.keyboard.up('w');
  await sleep(600); await shot(page, 'g02_lift'); await sleep(900); await shot(page, 'g03_lift_up');
  await K(page, 'j'); await sleep(700); await shot(page, 'g04_deliver'); await sleep(300);
  // SIGNATURE: MOD (Shift) + J at 55 momentum; FINISHER: MOD + SPACE at 100
  await fixture(page, { stam:1, mom:55 }); await sleep(1500);
  await page.keyboard.down('Shift'); await K(page, 'j'); await page.keyboard.up('Shift');
  await sleep(500); await shot(page, 'x01_signature'); await sleep(1200); await shot(page, 'x02_signature_late');
  await sleep(3500);
  await fixture(page, { stam:1, mom:100 }); await sleep(1500);
  await page.keyboard.down('Shift'); await K(page, ' '); await page.keyboard.up('Shift');
  await sleep(500); await shot(page, 'x03_finisher'); await sleep(1200); await shot(page, 'x04_finisher_late');
  await sleep(2500); await shot(page, 'x05_after');
  await sleep(1500);
  // BOTCH: gassed lifter (lift_truth 'botch' fixture), W held through the hoist
  await fixture(page, { mA:100, mV:100, stam:0.4, mf:0.2, vPoise:0, vStam:0.5 }); await sleep(1500);
  const l2 = await lockup(page);
  await page.keyboard.down('w'); await K(page, 'j'); await page.keyboard.up('w');
  const n0 = await G(page, '(window.BANNON_LIFTPHYS&&window.BANNON_LIFTPHYS.log.length)||0');
  let after = 99;
  for (let i = 0; i < 26 && after > 0; i++){ await sleep(800);
    const st = await G(page, '(function(){var a=fighters[0],s=a._liftSim;return {n:(window.BANNON_LIFTPHYS.log.length), sim:s?{h:+(s.h||0).toFixed(2),L:+(s.L||0).toFixed(2)}:null, gs:a.grappleStage, st:a.state}})()');
    console.log('[botch]', i, JSON.stringify(st));
    const ended = st && st.n > n0; if (ended && after === 99) after = 4;
    if (i % 2 === 0 || ended) await shot(page, `b${String(i).padStart(2,'0')}_botch`);
    if (after !== 99) after--; }
  const lp = await G(page, '(window.BANNON_LIFTPHYS&&window.BANNON_LIFTPHYS.log||[]).slice(-3).map(function(x){return x.outcome||x.result||JSON.stringify(x).slice(0,80)})');
  await sleep(2500);
  await sleep(1500); await shot(page, 'z00_end');
  const annAll = await G(page, 'window.__announceLog||null');
  fs.writeFileSync(path.join(outDir, 'hud_scan.json'), JSON.stringify({ tag, lockups: [l1, l2], liftLog: lp, shots: log, announceLog: annAll, pageErrors: errs.slice(0, 30) }, null, 1));
  const vid = page.video(); await ctx.close(); await browser.close(); srv.close();
  const vp = await vid.path(); const nice = path.join(outDir, 'hud_' + tag + '.webm'); fs.renameSync(vp, nice);
  console.log('video', nice, 'lockups', l1, l2, 'lift', JSON.stringify(lp));
  process.exit(0);
})().catch(e => { console.error('FATAL', e); process.exit(1); });
