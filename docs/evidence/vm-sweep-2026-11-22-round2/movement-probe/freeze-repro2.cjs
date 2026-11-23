// freeze-repro.cjs — reproduce the showcase physics freeze with STACK TRACES.
// The showcase lane's runs (v3 deploy, Toxin vs Locomotive) froze ~11.5s after
// the bell on fighter contact: Rapier "recursive use of an object..." (16,536x)
// then "memory access out of bounds" (701x), Fighter.update frozen at 5,312
// calls. Their harness recorded only t+msg — no stacks. This repro captures
// the FIRST error's full stack (which call throws) + the freeze signature
// (updateCalls freezing, fighter states, grapple links) on the v3 deploy.
// Runs ON THE VM against the live v3 URL (no local server; the VM serves it).
// Default fight (Bannon vs Viper), AI LIVE both sides, fighters teleported
// together post-bell (0.5m apart, grapple range) to force contact fast.
const fs = require('fs');
const path = require('path');
const URL = process.env.REPRO_URL || 'http://127.0.0.1/bannon-v3/BANNON_v150.html';
const OUT = process.env.REPRO_OUT || '/home/ubuntu/bannon-movement-probe/repro/freeze-2';
const OBSERVE_S = parseInt(process.env.FREEZE_OBSERVE_S || '180', 10);
fs.mkdirSync(OUT, { recursive: true });
const sleep = ms => new Promise(r => setTimeout(r, ms));
(async () => {
  const { chromium } = require('playwright');
  const T0 = Date.now();
  const t = () => +((Date.now() - T0)/1000).toFixed(1);
  const pageErrors = [];   // {t, msg, stack}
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
  for (let i = 0; i < 60 && !menuAt; i++){
    await sleep(5000);
    const b = await ev(`(function(){ try{
      return { gs: (typeof gameState !== 'undefined') ? gameState : null,
               bootGone: document.getElementById('bootScreen') === null };
    }catch(e){ return {}; } })()`);
    if (b && b.gs === 'menu' && b.bootGone) menuAt = t();
  }
  console.log('[' + t() + 's] MENU at ' + menuAt + 's');
  if (!menuAt){ console.log('MENU NOT REACHED'); await browser.close(); process.exit(1); }
  for (let i = 0; i < 20; i++){
    const r = await ev(`(function(){ try{ if (window.BANNON_PERF && window.BANNON_PERF.setTier){ window.BANNON_PERF.setTier(4); return 'tier4'; } return 'no-perf'; }catch(e){ return 'err'; } })()`);
    if (r === 'tier4') break;
    await sleep(3000);
  }
  // Install the Fighter.update call counter (the freeze signature: it stops).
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
  await page.evaluate(() => { const b = document.getElementById('btnFight'); if (b) b.click(); });
  let selectAt = null;
  for (let i = 0; i < 60 && !selectAt; i++){
    await sleep(2500);
    const s = await ev(`(function(){ try{ const cs = document.getElementById('charSelect'); return !!(cs && cs.classList.contains('show')); }catch(e){ return false; } })()`);
    if (s) selectAt = t();
  }
  console.log('[' + t() + 's] SELECT at ' + selectAt + 's');
  await sleep(8000);
  await page.evaluate(() => { const s = document.getElementById('csStart'); if (s) s.click(); });
  let fightAt = null;
  for (let i = 0; i < 120 && !fightAt; i++){
    await sleep(2500);
    const g = await ev(`(function(){ try{ return (typeof gameState !== 'undefined') ? gameState : null; }catch(e){ return null; } })()`);
    if (g === 'fight') fightAt = t();
  }
  console.log('[' + t() + 's] FIGHT at ' + fightAt + 's');
  // Combat live (AI stays LIVE on both sides — the fighters must meet).
  let bellAt = null;
  for (let i = 0; i < 40; i++){
    await sleep(3000);
    const c = await ev(`(function(){ try{ if (window.BANNON_PHASE && window.BANNON_PHASE.combatActive) return window.BANNON_PHASE.combatActive(); return true; }catch(e){ return true; } })()`);
    if (c){ bellAt = t(); break; }
  }
  console.log('[' + t() + 's] COMBAT LIVE at ' + bellAt + 's');
  // Force sustained contact: teleport together (0.3m, grapple range) + call
  // linkGrab DIRECTLY (bypasses the AI engagement question). Re-teleport every
  // sample so the tie-up cannot drift apart (repro #1 drifted to 1.94m).
  const togetherFn = `(function(){ try{
    const f0 = fighters[0], f1 = fighters[1];
    if (!f0.ragdoll){ f0.x = 0; f0.z = 0; f0.facing = Math.PI; }
    if (!f1.ragdoll){ f1.x = -0.3; f1.z = 0; f1.facing = 0; }
    return 'together';
  }catch(e){ return 'stage-err:' + String(e.message).slice(0,80); } })()`;
  const staged = await ev(togetherFn, 120000);
  console.log('[' + t() + 's] STAGE: ' + staged);
  const linkRes = await ev(`(function(){ try{
    if (!window.BPHYS || !window.BPHYS.linkGrab) return 'no-linkGrab';
    const ok = window.BPHYS.linkGrab(fighters[0], fighters[1]);
    return 'linkGrab->' + ok + ' links: f0=' + !!fighters[0]._grapLink + ' f1=' + !!fighters[1]._grapLink;
  }catch(e){ return 'linkGrab-threw:' + String(e.message).slice(0,120); } })()`, 120000);
  console.log('[' + t() + 's] LINKGRAB: ' + linkRes);
  // Observe: every 5s, sample updateCalls + fighter state + error counts.
  const samples = [];
  const sampleFn = `(function(){ try{
    const o = { uc: window.__uc || 0, ucT: window.__ucT || 0, fighters: [], errN: 0 };
    for (let i = 0; i < Math.min(2, fighters.length); i++){
      const f = fighters[i];
      o.fighters.push({ i, state: f.state, x: +(f.x||0).toFixed(2), z: +(f.z||0).toFixed(2),
        hp: Math.round(f.hp||0), rag: !!f.ragdoll, grappling: !!f.grappling,
        grapLink: !!f._grapLink, grapplePos: f.grapplePos || null,
        ar: !!(f._ar && f._ar.byName), rk: !!(f._rk && f._rk.byName) });
    }
    if (o.fighters.length === 2){
      const a = o.fighters[0], b = o.fighters[1];
      o.dist = +Math.hypot(a.x-b.x, a.z-b.z).toFixed(2);
    }
    return o;
  }catch(e){ return { error: String(e.message).slice(0,120) }; } })()`;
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
  // Freeze verdict: updateCalls frozen (no increase over the last 30s) + errors.
  const lastUc = samples.length ? samples[samples.length-1].uc : 0;
  const uc30sAgo = samples.length >= 7 ? samples[samples.length-7].uc : 0;
  const frozen = samples.length >= 7 && (lastUc - uc30sAgo) === 0;
  const totalErrs = Object.values(errCounts).reduce((a,b)=>a+b,0);
  const firstErr = pageErrors.length ? pageErrors[0] : null;
  const verdict = {
    menuAt, selectAt, fightAt, bellAt, staged, wrapRes, linkRes,
    frozen, lastUc, uc30sAgo, totalErrs, errCounts,
    firstError: firstErr,
    firstErrors: pageErrors,
    samples,
    verdict: (frozen && totalErrs > 0) ? 'FROZEN-REPRODUCED' : (totalErrs > 0 ? 'ERRORS-NO-FREEZE' : (frozen ? 'FROZEN-NO-ERRORS' : 'NO-REPRO'))
  };
  console.log('FREEZE VERDICT: ' + JSON.stringify({ verdict: verdict.verdict, frozen, totalErrs, errCounts, firstErrorT: firstErr && firstErr.t, firstErrorMsg: firstErr && firstErr.msg }));
  if (firstErr) console.log('FIRST ERROR STACK:\n' + firstErr.stack);
  fs.writeFileSync(path.join(OUT, 'freeze_report.json'), JSON.stringify(verdict, null, 1));
  await ctx.close();
  await browser.close();
  console.log('FREEZE REPRO DONE at ' + t() + 's');
})().catch(e => { console.error('FATAL: ' + (e && e.stack || e)); process.exit(1); });
