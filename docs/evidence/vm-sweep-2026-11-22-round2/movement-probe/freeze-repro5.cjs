// freeze-repro5.cjs — showcase repro #3 PLUS forced sustained contact.
// Repros #3 (faithful) and #4 (faithful + throttled) did NOT reproduce the
// freeze — in BOTH, the AI never closed to grapple range (dist stayed
// 1.9-3.5m), so the contact trigger never fired. This run keeps the faithful
// showcase setup (Toxin vs Locomotive, BUC, 2k/led-apron) AND re-teleports
// the fighters to 0.3m every 5s (like #2) so contact is GUARANTEED. If #5
// reproduces, the first error's stack names the throwing call.
const fs = require('fs');
const path = require('path');
const URL = process.env.REPRO_URL || 'http://127.0.0.1/bannon-v3/BANNON_v150.html';
const OUT = process.env.REPRO_OUT || '/home/ubuntu/bannon-movement-probe/repro/freeze-5';
const OBSERVE_S = parseInt(process.env.FREEZE_OBSERVE_S || '180', 10);
fs.mkdirSync(OUT, { recursive: true });
const sleep = ms => new Promise(r => setTimeout(r, ms));
(async () => {
  const { chromium } = require('playwright');
  const T0 = Date.now();
  const t = () => +((Date.now() - T0)/1000).toFixed(1);
  const pageErrors = [];
  const errCounts = {};
  const browser = await chromium.launch({
    executablePath: process.env.BANNON_CHROMIUM,
    args: ['--use-gl=angle', '--use-angle=swiftshader', '--no-sandbox', '--no-proxy-server',
           '--proxy-bypass-list=<-loopback>', '--autoplay-policy=no-user-gesture-required',
           '--disable-dev-shm-usage', '--js-flags=--max-old-space-size=2048']
  });
  const ctx = await browser.newContext({ viewport: { width: 412, height: 915 }, isMobile: true, hasTouch: true, deviceScaleFactor: 1 });
  const page = await ctx.newPage();
  page.on('pageerror', e => {
    const msg = String(e.message || e).slice(0, 200);
    errCounts[msg] = (errCounts[msg] || 0) + 1;
    if (pageErrors.length < 8) pageErrors.push({ t: t(), msg, stack: String(e.stack || '(no stack)').slice(0, 2000) });
  });
  const ev = async (fn, timeoutMs) => {
    try { return await Promise.race([ page.evaluate(fn), new Promise((_, rej) => setTimeout(() => rej(new Error('EV_TIMEOUT')), timeoutMs || 60000)) ]); }
    catch (e) { console.log('[' + t() + 's] EV FAILED: ' + String(e.message).slice(0, 80)); return null; }
  };
  console.log('[' + t() + 's] goto ' + URL);
  await page.goto(URL, { waitUntil: 'commit', timeout: 120000 });
  let menuAt = null;
  for (let i = 0; i < 84 && !menuAt; i++){
    await sleep(5000);
    const b = await ev(`(function(){ try{
      return { gs: (typeof gameState !== 'undefined') ? gameState : null,
               bootGone: document.getElementById('bootScreen') === null };
    }catch(e){ return {}; } })()`);
    if (b && b.gs === 'menu' && b.bootGone) menuAt = t();
  }
  console.log('[' + t() + 's] MENU at ' + menuAt + 's');
  if (!menuAt){ console.log('MENU NOT REACHED'); await browser.close(); process.exit(1); }
  let engineReady = false;
  for (let i = 0; i < 60; i++){
    engineReady = await ev(`(function(){ try{ return typeof window.startFight === 'function' && typeof window.BANNON_SHOWCASE_MATCH !== 'undefined'; }catch(e){ return false; } })()`);
    if (engineReady) break;
    await sleep(2000);
  }
  console.log('[' + t() + 's] engine ready: ' + engineReady);
  if (!engineReady){ console.log('ENGINE NEVER READY'); await browser.close(); process.exit(1); }
  const wrapRes = await ev(`(function(){ try{
    if (typeof Fighter === 'undefined' || !Fighter.prototype || !Fighter.prototype.update) return 'no-fighter';
    if (window.__ucWrapped) return 'already';
    window.__uc = 0; window.__ucT = 0;
    const _u = Fighter.prototype.update;
    Fighter.prototype.update = function(){ window.__uc++; window.__ucT = performance.now(); return _u.apply(this, arguments); };
    window.__ucWrapped = true;
    return 'wrapped';
  }catch(e){ return 'wrap-err:' + String(e.message).slice(0,80); } })()`);
  console.log('[' + t() + 's] update-counter: ' + wrapRes);
  // Locomotive scaffold (test-only, same as the showcase lane).
  const inject = await ev(`(function(){ try{
    const set = new Function("CHAR_MODEL_DEFAULTS.LOCOMOTIVE = { url: 'assets/models/2k26/locomotive/locomotive_albert_1999.glb', name: 'LOCOMOTIVE test scaffold' }; return true;");
    const ok = set();
    let pf = null;
    try{ pf = window.BANNON_SHOWCASE_MATCH.preflight(); }catch(e){}
    return { injected: ok, preflight: pf };
  }catch(e){ return { injected: false, err: String(e.message).slice(0,200) }; } })()`);
  console.log('[' + t() + 's] scaffold: ' + JSON.stringify(inject).slice(0, 400));
  if (!inject || !inject.preflight || !inject.preflight.ok){ console.log('PREFLIGHT FAILING — aborting'); await browser.close(); process.exit(2); }
  const playResult = await ev(`(function(){ try{ return window.BANNON_SHOWCASE_MATCH.play({ demo: true }); }catch(e){ return { ok: false, reason: String(e.message).slice(0,200) }; } })()`);
  console.log('[' + t() + 's] play(): ' + JSON.stringify(playResult).slice(0, 500));
  if (!playResult || !playResult.ok){ console.log('PLAY FAILED — aborting'); await browser.close(); process.exit(2); }
  const playT = t();
  let bellAt = null;
  for (let i = 0; i < 300; i++){
    const st = await ev(`(function(){ try{
      const gs = (typeof gameState !== 'undefined') ? gameState : null;
      const M = window.BANNON_SHOWCASE_MATCH.status();
      return { gs, bellAt: M.bellAt, active: M.active };
    }catch(e){ return { gs: 'err' }; } })()`);
    if (st && st.bellAt){ bellAt = t(); console.log('[' + t() + 's] BELL (gs=' + st.gs + ', play+' + (t()-playT).toFixed(0) + 's)'); break; }
    if (i % 30 === 0) console.log('[' + t() + 's] waiting for bell (gs=' + (st && st.gs) + ', play+' + (t()-playT).toFixed(0) + 's)');
    await sleep(2000);
  }
  if (!bellAt){ console.log('NO BELL — aborting'); await browser.close(); process.exit(2); }
  // Force sustained contact (the #3/#4 runs never closed distance on their
  // own). Re-teleport to 0.3m every sample; AI stays LIVE so strikes/grapples
  // fire from point-blank.
  const togetherFn = `(function(){ try{
    const f0 = fighters[0], f1 = fighters[1];
    if (!f0.ragdoll){ f0.x = 0; f0.z = 0; f0.facing = Math.PI; }
    if (!f1.ragdoll){ f1.x = -0.3; f1.z = 0; f1.facing = 0; }
    return 'together';
  }catch(e){ return 'stage-err:' + String(e.message).slice(0,80); } })()`;
  await ev(togetherFn, 120000);
  console.log('[' + t() + 's] STAGE: together (forced contact)');
  const sampleFn = `(function(){ try{
    const o = { uc: window.__uc || 0, fighters: [] };
    for (let i = 0; i < Math.min(2, fighters.length); i++){
      const f = fighters[i];
      o.fighters.push({ i, name: f.name, state: f.state, x: +(f.x||0).toFixed(2), z: +(f.z||0).toFixed(2),
        hp: Math.round(f.hp||0), rag: !!f.ragdoll, grappling: !!f.grappling,
        grapLink: !!f._grapLink, ar: !!(f._ar && f._ar.byName) });
    }
    if (o.fighters.length === 2){
      const a = o.fighters[0], b = o.fighters[1];
      o.dist = +Math.hypot(a.x-b.x, a.z-b.z).toFixed(2);
    }
    return o;
  }catch(e){ return { error: String(e.message).slice(0,120) }; } })()`;
  const samples = [];
  const nSamples = Math.floor(OBSERVE_S / 5);
  for (let i = 0; i < nSamples; i++){
    await sleep(5000);
    await ev(togetherFn, 30000);
    const s = await ev(sampleFn);
    const totalErrs = Object.values(errCounts).reduce((a,b)=>a+b,0);
    if (s && !s.error){
      s.t = t(); s.errTotal = totalErrs; s.errCounts = { ...errCounts };
      samples.push(s);
      const f0 = s.fighters[0] || {}, f1 = s.fighters[1] || {};
      console.log('[' + t() + 's] uc=' + s.uc + ' dist=' + s.dist + ' f0:' + f0.state + ' hp' + f0.hp + ' rag' + f0.rag + ' link' + f0.grapLink + ' | f1:' + f1.state + ' hp' + f1.hp + ' rag' + f1.rag + ' link' + f1.grapLink + ' | errs=' + totalErrs);
    } else {
      console.log('[' + t() + 's] sample failed: ' + JSON.stringify(s) + ' | errs=' + totalErrs);
    }
  }
  const lastUc = samples.length ? samples[samples.length-1].uc : 0;
  const uc30sAgo = samples.length >= 7 ? samples[samples.length-7].uc : 0;
  const frozen = samples.length >= 7 && (lastUc - uc30sAgo) === 0;
  const totalErrs = Object.values(errCounts).reduce((a,b)=>a+b,0);
  const firstErr = pageErrors.length ? pageErrors[0] : null;
  const verdict = {
    menuAt, engineReady, wrapRes, inject, playResult, bellAt,
    frozen, lastUc, uc30sAgo, totalErrs, errCounts,
    firstError: firstErr, firstErrors: pageErrors, samples,
    verdict: (frozen && totalErrs > 0) ? 'FROZEN-REPRODUCED' : (totalErrs > 0 ? 'ERRORS-NO-FREEZE' : (frozen ? 'FROZEN-NO-ERRORS' : 'NO-REPRO'))
  };
  console.log('FREEZE VERDICT: ' + JSON.stringify({ verdict: verdict.verdict, frozen, totalErrs, errCounts, firstErrorT: firstErr && firstErr.t, firstErrorMsg: firstErr && firstErr.msg }));
  if (firstErr) console.log('FIRST ERROR STACK:\n' + firstErr.stack);
  fs.writeFileSync(path.join(OUT, 'freeze_report.json'), JSON.stringify(verdict, null, 1));
  await ctx.close();
  await browser.close();
  console.log('FREEZE REPRO 5 DONE at ' + t() + 's');
})().catch(e => { console.error('FATAL: ' + (e && e.stack || e)); process.exit(1); });
