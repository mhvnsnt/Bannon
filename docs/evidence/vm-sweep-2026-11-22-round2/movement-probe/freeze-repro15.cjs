// freeze-repro15.cjs — DELIBERATE-THROW test: verifies the freeze
// MECHANISM and the DEFENSIVE FIX. Run 14 proved a self-joint does NOT
// freeze the world (the standing theory is dead). The remaining theory
// is that ANY throw inside world.step() kills Fighter.update for that
// frame (the game loop has no try/catch around BPHYS.step), and if the
// throw recurs every frame (a persistent corrupt state), the game
// freezes permanently. This run injects a deliberate throw into
// world.step() every 10th call and observes:
//   MODE=control (no try/catch): does the game freeze? (proves mechanism)
//   MODE=fix (try/catch wrapper around BPHYS.step): does the game survive?
//     (proves the defensive fix)
// If control freezes and fix survives, the fix is verified.
const fs = require('fs');
const path = require('path');
const URL = process.env.REPRO_URL || 'http://127.0.0.1/bannon-v3/BANNON_v150.html';
const OUT = process.env.REPRO_OUT || '/home/ubuntu/bannon-movement-probe/repro/freeze-15';
const MODE = process.env.FREEZE_MODE || 'control';
const OBSERVE_S = parseInt(process.env.FREEZE_OBSERVE_S || '60', 10);
fs.mkdirSync(OUT, { recursive: true });
const sleep = ms => new Promise(r => setTimeout(r, ms));
(async () => {
  const { chromium } = require('playwright');
  const T0 = Date.now();
  const t = () => +((Date.now() - T0)/1000).toFixed(1);
  const pageErrors = [];
  const errCounts = {};
  const rapierErr = m => /recursive use|memory access out of bounds|Rapier|wasm/i.test(m);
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
  const rapierErrTotal = () => Object.entries(errCounts).filter(([m]) => rapierErr(m)).reduce((a, [, c]) => a + c, 0);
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
  const wrapJoint = await ev(`(function(){ try{
    const w = window.__bpw;
    if (!w) return 'no-world-yet';
    if (w.__jointWrapped) return 'already';
    window.__jointLog = [];
    window.__selfJointCreated = null;
    const push = (e) => { window.__jointLog.push(e); if (window.__jointLog.length > 800) window.__jointLog.splice(0, window.__jointLog.length - 800); };
    const caller = () => { try { return new Error().stack.split('\\n').slice(3, 6).join(' | ').slice(0, 300); } catch(e) { return '?'; } };
    const _origCreate = w.createImpulseJoint.bind(w);
    w.createImpulseJoint = function(params, b1, b2, wakeUp){
      const h1 = (b1 && b1.handle != null) ? b1.handle : null;
      const h2 = (b2 && b2.handle != null) ? b2.handle : null;
      const isSelf = (b1 && b1 === b2) || (h1 != null && h1 === h2);
      const e = { t: +(performance.now()/1000).toFixed(2), op: 'create', b1: h1, b2: h2, self: isSelf, sameObj: !!(b1 && b1 === b2), caller: caller() };
      push(e);
      if (isSelf) { window.__selfJointCreated = e; }
      return _origCreate(params, b1, b2, wakeUp);
    };
    const _origRemoveJ = w.removeImpulseJoint.bind(w);
    w.removeImpulseJoint = function(joint, wakeUp){
      push({ t: +(performance.now()/1000).toFixed(2), op: 'removeJoint', handle: (joint && joint.handle != null) ? joint.handle : null });
      return _origRemoveJ(joint, wakeUp);
    };
    const _origRemoveB = w.removeRigidBody.bind(w);
    w.removeRigidBody = function(body, wakeUp){
      push({ t: +(performance.now()/1000).toFixed(2), op: 'removeBody', handle: (body && body.handle != null) ? body.handle : null });
      return _origRemoveB(body, wakeUp);
    };
    w.__jointWrapped = true;
    return 'joint-wrapped';
  }catch(e){ return 'joint-wrap-err:' + String(e.message).slice(0,120); } })()`);
  console.log('[' + t() + 's] joint instrumentation: ' + wrapJoint);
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

  // BOTH fighters stay AI (no isPlayer) — the Run 7 setup.
  const togetherFn = `(function(){ try{
    const f0 = fighters[0], f1 = fighters[1];
    if (!f0.ragdoll){ f0.x = 0; f0.z = 0; f0.facing = Math.PI; }
    if (!f1.ragdoll){ f1.x = -0.3; f1.z = 0; f1.facing = 0; }
    return 'together';
  }catch(e){ return 'stage-err:' + String(e.message).slice(0,80); } })()`;
  const stateFn = `(function(){ try{
    const o = { uc: window.__uc || 0, fighters: [], world: null };
    for (let i = 0; i < Math.min(2, fighters.length); i++){
      const f = fighters[i];
      o.fighters.push({ i, name: f.name, state: f.state, zone: f.zone, x: +(f.x||0).toFixed(2), z: +(f.z||0).toFixed(2),
        hp: Math.round(f.hp||0), rag: !!f.ragdoll, grappling: !!f.grappling, grapLink: !!f._grapLink,
        ar: !!(f._ar && f._ar.byName), rk: !!(f._rk && f._rk.byName),
        gStage: f.grappleStage, gPos: f.grapplePos, slamPending: !!f._slamPending });
    }
    const w = window.__bpw;
    if (w) {
      let nJ = 0, nB = 0, selfJ = [], deadJ = 0, enumErr = null;
      try { w.forEachRigidBody(() => { nB++; }); } catch(e) { nB = -1; }
      const bodyOwners = new Map();
      try {
        for (const f of fighters) for (const src of ['_ar', '_rk']) {
          const rig = f[src];
          if (rig && rig.byName) for (const seg in rig.byName) {
            const b = rig.byName[seg];
            if (b) bodyOwners.set(b, (f.name || '?') + '.' + src + '.' + seg);
          }
        }
      } catch(e) {}
      try {
        const ijs = w.impulseJoints;
        if (!ijs || typeof ijs.forEach !== 'function') { enumErr = 'no-impulseJoints.forEach'; }
        else ijs.forEach((j) => {
          nJ++;
          try {
            const b1 = j.body1(), b2 = j.body2();
            if (b1 && b1 === b2) selfJ.push({ joint: j.handle, owner: bodyOwners.get(b1) || 'unknown-body' });
            if (b1 == null || b2 == null) deadJ++;
          } catch(e) { deadJ++; }
        });
      } catch(e) { enumErr = String(e.message).slice(0, 120); nJ = -1; }
      o.world = { bodies: nB, joints: nJ, selfJoints: selfJ, deadJoints: deadJ, enumErr,
        jointLogLen: (window.__jointLog || []).length,
        selfJointCreated: window.__selfJointCreated || null };
    }
    return o;
  }catch(e){ return { error: String(e.message).slice(0,200) }; } })()`;

  await ev(togetherFn, 120000);
  console.log('[' + t() + 's] STAGE: together — deliberate-throw test starts (MODE=' + MODE + ')');
  const samples = [];
  let frozenAt = null, frozenSample = null;
  // ---- 1. Install the throw injector (+ the fix wrapper if MODE=fix) ----
  const installRes = await ev(`(function(){ try{
    const w = window.__bpw;
    if (!w) return 'no-world';
    const mode = '${MODE}';
    // The fix: wrap BPHYS.step in try/catch (mimics the proposed engine
    // patch). BPHYS.step is the game's per-frame physics entry point.
    if (mode === 'fix' && window.BPHYS && !window.BPHYS.__fixWrapped) {
      const origStep = window.BPHYS.step;
      window.BPHYS.step = function(dt) {
        try { return origStep.call(window.BPHYS, dt); }
        catch (e) {
          window.__fixCaught = (window.__fixCaught || 0) + 1;
          return false;
        }
      };
      window.BPHYS.__fixWrapped = true;
    }
    // The injector: after 20 warmup steps, make world.step() throw on
    // EVERY call — this simulates the real freeze, where Rapier throws
    // every frame because the corrupt state persists (16,536x in ~11s).
    // Note the ropes brick already wrapped w.step once — we wrap the
    // CURRENT w.step (the ropes wrapper).
    if (!w.__throwInjected) {
      const origWStep = w.step;
      let n = 0;
      w.step = function() {
        n++;
        window.__stepCalls = n;
        if (n > 20) {
          window.__throwsInjected = (window.__throwsInjected || 0) + 1;
          throw new Error('INJECTED-RAPIER-THROW (simulated recursive use)');
        }
        return origWStep.apply(w, arguments);
      };
      w.__throwInjected = true;
    }
    return { mode, fixWrapped: !!window.BPHYS.__fixWrapped, injected: !!w.__throwInjected };
  }catch(e){ return { error: String(e.message).slice(0,200) }; } })()`, 30000);
  console.log('[' + t() + 's] INSTALL: ' + JSON.stringify(installRes));
  // ---- 2. Observe 60s: does uc keep advancing? ----
  const nSamples = Math.floor(OBSERVE_S / 5);
  for (let i = 0; i < nSamples; i++){
    await sleep(5000);
    const s = await ev(stateFn, 30000);
    const rErr = rapierErrTotal();
    const throwStats = await ev(`(function(){ try{
      return { stepCalls: window.__stepCalls || 0, throws: window.__throwsInjected || 0, caught: window.__fixCaught || 0 };
    }catch(e){ return { error: 'stats-err' }; } })()`, 30000);
    if (s && !s.error){
      s.t = t(); s.bellPlus = +(t() - bellAt).toFixed(1); s.rapierErrs = rErr; s.throwStats = throwStats;
      samples.push(s);
      const f0 = s.fighters[0] || {}, f1 = s.fighters[1] || {};
      console.log('[' + t() + 's] bell+' + s.bellPlus + ' uc=' + s.uc + ' throws=' + (throwStats && throwStats.throws) + ' caught=' + (throwStats && throwStats.caught) + ' rapierErrs=' + rErr + ' | ' + f0.state + '/' + (f0.zone || '?') + ' hp' + f0.hp + ' ; ' + f1.state + '/' + (f1.zone || '?') + ' hp' + f1.hp);
      // Freeze = uc stops advancing while throws are being injected.
      if (samples.length >= 3) {
        const last3 = samples.slice(-3);
        const ucFrozen = last3[0].uc === last3[2].uc;
        const throwsHappening = throwStats && throwStats.throws > 0;
        if (ucFrozen && throwsHappening && !frozenAt) {
          frozenAt = t(); frozenSample = s;
          console.log('[' + t() + 's] *** UC FROZEN while throws injected — game frozen ***');
          break;
        }
      }
    } else {
      console.log('[' + t() + 's] sample failed: ' + JSON.stringify(s) + ' | rapierErrs=' + rErr);
    }
  }
  // If a freeze was caught, observe 30s more to confirm uc stays frozen.
  let endUc = null;
  if (frozenAt) {
    const fUc = frozenSample && frozenSample.uc;
    await sleep(30000);
    const endState = await ev(stateFn, 30000);
    endUc = endState && endState.uc;
    console.log('[' + t() + 's] freeze-confirm: uc at freeze=' + fUc + ', uc 30s later=' + endUc);
  }
  const jointDiag = await ev(`(function(){ try{
    const log = window.__jointLog || [];
    const selfs = log.filter(e => e.self);
    let finalEnum = null;
    try {
      const w = window.__bpw, ijs = w && w.impulseJoints;
      if (ijs && typeof ijs.forEach === 'function') {
        const bodyOwners = new Map();
        for (const f of fighters) for (const src of ['_ar', '_rk']) {
          const rig = f[src];
          if (rig && rig.byName) for (const seg in rig.byName) { if (rig.byName[seg]) bodyOwners.set(rig.byName[seg], (f.name || '?') + '.' + src + '.' + seg); }
        }
        const joints = [];
        ijs.forEach((j) => {
          try {
            const b1 = j.body1(), b2 = j.body2();
            joints.push({ joint: j.handle, b1owner: bodyOwners.get(b1) || 'unknown', b2owner: bodyOwners.get(b2) || 'unknown', self: !!(b1 && b1 === b2) });
          } catch(e) { joints.push({ joint: j.handle, err: 'read-failed' }); }
        });
        finalEnum = { count: joints.length, joints, selfCount: joints.filter(x => x.self).length };
      } else finalEnum = { error: 'no-impulseJoints.forEach' };
    } catch(e) { finalEnum = { error: String(e.message).slice(0,120) }; }
    return { logLen: log.length, selfCreations: selfs,
      lastCreates: log.filter(e => e.op === 'create').slice(-30),
      lastOps: log.slice(-40), finalEnum };
  }catch(e){ return { error: String(e.message).slice(0,120) }; } })()`, 60000);
  console.log('[' + t() + 's] joint diag: logLen=' + (jointDiag && jointDiag.logLen) + ' selfCreations=' + (jointDiag && jointDiag.selfCreations && jointDiag.selfCreations.length) + ' finalJoints=' + (jointDiag && jointDiag.finalEnum && jointDiag.finalEnum.count) + ' finalSelf=' + (jointDiag && jointDiag.finalEnum && jointDiag.finalEnum.selfCount));
  if (jointDiag && jointDiag.selfCreations && jointDiag.selfCreations.length) {
    console.log('SELF-JOINT CREATIONS:\n' + JSON.stringify(jointDiag.selfCreations, null, 1));
  }
  const totalErrs = rapierErrTotal();
  const lastUc = samples.length ? samples[samples.length-1].uc : 0;
  const frozen = frozenAt != null && endUc != null && frozenSample && endUc === frozenSample.uc && totalErrs > 0;
  const lastThrowStats = samples.length ? samples[samples.length - 1].throwStats : null;
  const verdict = {
    menuAt, engineReady, wrapRes, wrapJoint, bellAt, frozenAt,
    frozenSample, totalRapierErrs: totalErrs, errCounts, firstErrors: pageErrors,
    samples, lastUc, endUc, jointDiag, mode: MODE, installRes, lastThrowStats,
    verdict: (MODE === 'control' && frozenAt) ? 'CONTROL-FROZEN (mechanism proven)'
      : (MODE === 'control' && !frozenAt) ? 'CONTROL-SURVIVED (throw does not freeze — mechanism wrong)'
      : (MODE === 'fix' && !frozenAt) ? 'FIX-SURVIVES (defensive fix verified)'
      : (MODE === 'fix' && frozenAt) ? 'FIX-FAILED (try/catch did not save it)'
      : 'UNKNOWN'
  };
  console.log('FREEZE VERDICT: ' + JSON.stringify({ verdict: verdict.verdict, mode: MODE, frozenAt, lastThrowStats, totalRapierErrs: totalErrs }));
  if (pageErrors.length) console.log('FIRST ERROR STACK:\n' + pageErrors[0].stack);
  fs.writeFileSync(path.join(OUT, 'freeze_report.json'), JSON.stringify(verdict, null, 1));
  await ctx.close();
  await browser.close();
  console.log('FREEZE REPRO 15 (' + MODE + ') DONE at ' + t() + 's');
})().catch(e => { console.error('FATAL: ' + (e && e.stack || e)); process.exit(1); });
