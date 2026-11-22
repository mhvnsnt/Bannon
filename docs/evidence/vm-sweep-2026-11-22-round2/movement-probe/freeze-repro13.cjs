// freeze-repro13.cjs — FOCUSED REBUILD-MID-GRAPPLE: the ONE suspect path
// never empirically tested (Runs 8-9's 5b grab failed — f0 was down).
// The investigation's prime suspect is a rebuild (dropAR+buildAR) firing
// while a grip joint is live, leaving stale _links joint wrappers. This
// run executes it 6x (3x victim-rebuild, 3x attacker-rebuild) + 2x
// ring-out (also untested — Run 9's ring-out grab failed). Also fixes the
// instrumentation install: it now POLLS for __bpw (Run 11a's install
// failed with 'no-world-yet' under parallel load and never retried).
const fs = require('fs');
const path = require('path');
const URL = process.env.REPRO_URL || 'http://127.0.0.1/bannon-v3/BANNON_v150.html';
const OUT = process.env.REPRO_OUT || '/home/ubuntu/bannon-movement-probe/repro/freeze-13';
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
  // Poll for the world (up to 60s) — Run 11a's single-attempt install
  // failed with 'no-world-yet' under parallel load and never retried.
  let wrapJoint = 'not-installed';
  for (let wi = 0; wi < 30 && wrapJoint !== 'joint-wrapped' && wrapJoint !== 'already'; wi++) {
    wrapJoint = await ev(`(function(){ try{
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
    if (wrapJoint !== 'joint-wrapped' && wrapJoint !== 'already') await sleep(2000);
  }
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

  // f0 as player so the AI doesn't interfere with the scripted grabs.
  const mkPlayer = await ev(`(function(){ try{
    fighters[0].isPlayer = true;
    return { f0player: fighters[0].isPlayer, f1player: fighters[1].isPlayer };
  }catch(e){ return { err: String(e.message).slice(0,80) }; } })()`, 30000);
  console.log('[' + t() + 's] f0 as player: ' + JSON.stringify(mkPlayer));
  const samples = [];
  let frozenAt = null, frozenSample = null, frozenMove = null;
  const resetFn = `(function(){ try{
    const f0 = fighters[0], f1 = fighters[1];
    for (const f of [f0, f1]) {
      f.hp = f.maxHp || 12000; f.stamina = f.maxStamina || 100; f.poise = 1;
      f.ragdoll = false; f.downStage = 0; f._kdWat = null;
      if (f.state === 'down' || f.state === 'getup' || f.state === 'falling' || f.state === 'deliver') { f.state = 'idle'; f.stateTime = 0; }
      f.grappling = false; f.grabTarget = null; f.grabbedBy = null; f.grappleStage = 0;
      f._slamPending = false; f._slam = null; f._grapLink = null; f._grabHang = 0;
      try { if (window.BPHYS) window.BPHYS.dropKD(f); } catch(e) {}
    }
    try { if (window.BPHYS) { window.BPHYS.unlink(f0, false); window.BPHYS.unlink(f1, false); } } catch(e) {}
    return 'reset';
  }catch(e){ return 'reset-err'; } })()`;
  const checkAfter = async (label) => {
    const s = await ev(stateFn, 30000);
    const rErr = rapierErrTotal();
    if (s && !s.error) {
      s.t = t(); s.label = label; s.rapierErrs = rErr;
      samples.push(s);
      const selfN = s.world && s.world.selfJoints ? s.world.selfJoints.length : 0;
      const f0 = s.fighters[0] || {}, f1 = s.fighters[1] || {};
      console.log('[' + t() + 's] AFTER ' + label + ': uc=' + s.uc + ' bodies=' + (s.world && s.world.bodies) + ' joints=' + (s.world && s.world.joints) + ' selfJ=' + selfN + ' rapierErrs=' + rErr + ' | ' + f0.state + (f0.grapLink ? '/link' : '') + ' ; ' + f1.state + (f1.grapLink ? '/link' : ''));
      if (rErr > 0 && !frozenAt) { frozenAt = t(); frozenSample = s; frozenMove = label; console.log('[' + t() + 's] *** RAPIER ERRORS AFTER ' + label + ' ***'); }
      if (selfN > 0 && !frozenAt) { frozenAt = t(); frozenSample = s; frozenMove = label + ' (SELF-JOINT)'; console.log('[' + t() + 's] *** SELF-JOINT AFTER ' + label + ': ' + JSON.stringify(s.world.selfJoints) + ' ***'); }
      if (s.world && s.world.selfJointCreated && !frozenAt) { frozenAt = t(); frozenSample = s; frozenMove = label + ' (SELF-JOINT-CREATED)'; console.log('[' + t() + 's] *** SELF-JOINT CREATED AFTER ' + label + ': ' + JSON.stringify(s.world.selfJointCreated) + ' ***'); }
    } else {
      console.log('[' + t() + 's] checkAfter failed (' + label + '): ' + JSON.stringify(s));
    }
    return s;
  };
  const waitFor = async (predFn, timeoutS, label) => {
    const deadline = Date.now() + timeoutS * 1000;
    while (Date.now() < deadline) {
      const r = await ev(predFn, 30000);
      if (r === true) return true;
      if (rapierErrTotal() > 0) return 'rapier-error';
      await sleep(2000);
    }
    return false;
  };
  const idleFn = `(function(){ try{
    const f0 = fighters[0], f1 = fighters[1];
    const ok = (f) => !f.ragdoll && f.state !== 'down' && f.state !== 'getup' && f.state !== 'deliver' && !f._slamPending && !f.grappling && !f.grabbedBy;
    return ok(f0) && ok(f1);
  }catch(e){ return false; } })()`;
  const grabFn = async (pos) => {
    let grab = null;
    for (let attempt = 0; attempt < 5; attempt++) {
      grab = await ev(`(function(){ try{
        const f0 = fighters[0];
        f0.grapplePos = '${pos}';
        const ok = f0.startGrab();
        return { ok, link: !!f0._grapLink, f0state: f0.state, f1state: fighters[1].state };
      }catch(e){ return { ok: false, err: String(e.message).slice(0,120) }; } })()`, 30000);
      if (grab && grab.ok) break;
      await ev(togetherFn, 30000);
      await sleep(2000);
    }
    return grab;
  };

  await ev(togetherFn, 120000);
  await checkAfter('baseline');
  // 6x rebuild-mid-grapple: 3x drag the VICTIM's anim root (f1), 3x drag
  // the ATTACKER's anim root (f0) while the grip joint is live.
  const VARIANTS = [
    { target: 1, label: 'victim-rebuild' }, { target: 0, label: 'attacker-rebuild' },
    { target: 1, label: 'victim-rebuild' }, { target: 0, label: 'attacker-rebuild' },
    { target: 1, label: 'victim-rebuild' }, { target: 0, label: 'attacker-rebuild' },
  ];
  for (let vi = 0; vi < VARIANTS.length && !frozenAt; vi++) {
    const v = VARIANTS[vi];
    const label = 'rebuild-mid-grapple ' + v.label + ' #' + (vi + 1);
    await ev(resetFn, 30000);
    await waitFor(idleFn, 15, label + ' idle');
    await ev(togetherFn, 30000);
    await sleep(1000);
    const grab = await grabFn('STANDARD');
    console.log('[' + t() + 's] ' + label + ' grab: ' + JSON.stringify(grab));
    if (!grab || !grab.ok) { await checkAfter(label + ' (GRAB-FAILED)'); continue; }
    await sleep(1500);
    // Drag the target's ANIM root far from their physics body -> the 1.4m
    // stepAR check fires buildAR (dropAR + rebuild) WHILE linked.
    const drag = await ev(`(function(){ try{
      const f = fighters[${v.target}];
      f.x = 4; f.z = 3;
      return 'dragged-' + ${v.target};
    }catch(e){ return 'drag-err'; } })()`, 30000);
    console.log('[' + t() + 's] ' + label + ' drag: ' + JSON.stringify(drag));
    await sleep(5000);
    await checkAfter(label + ' (rebuild fired)');
    // Deliver the throw (exercises _dropLink on the possibly-stale link).
    await ev(`(function(){ try{
      const f0 = fighters[0];
      if (f0.grappling) f0.grappleDeliver('slam', 0);
      return 'delivered';
    }catch(e){ return 'deliver-err'; } })()`, 30000);
    await waitFor(`(function(){ try{ return !fighters[0]._slamPending; }catch(e){ return false; } })()`, 20, label + ' release');
    await waitFor(idleFn, 20, label + ' recover');
    await checkAfter(label + ' + deliver');
  }
  // 2x ring-out (ringToss path never unlinks) with grab retries.
  for (let ri = 0; ri < 2 && !frozenAt; ri++) {
    const label = 'ring-out #' + (ri + 1);
    await ev(resetFn, 30000);
    await waitFor(idleFn, 15, label + ' idle');
    await ev(togetherFn, 30000);
    let grab = null;
    for (let attempt = 0; attempt < 5; attempt++) {
      grab = await ev(`(function(){ try{
        const f0 = fighters[0];
        f0.grapplePos = 'STANDARD';
        const ok = f0.startGrab();
        if (ok) { f0.grappleDeliver('thrust', 0); if (f0._slam) f0._slam.ringToss = true; }
        return { ok, ringToss: !!(f0._slam && f0._slam.ringToss), state: f0.state };
      }catch(e){ return { ok: false, err: String(e.message).slice(0,120) }; } })()`, 30000);
      if (grab && grab.ok) break;
      await ev(togetherFn, 30000);
      await sleep(2000);
    }
    console.log('[' + t() + 's] ' + label + ' setup: ' + JSON.stringify(grab));
    if (grab && grab.ok) {
      await waitFor(`(function(){ try{ return !fighters[0]._slamPending; }catch(e){ return false; } })()`, 20, label + ' release');
      await sleep(3000);
      await checkAfter(label);
      await ev(`(function(){ try{
        const f1 = fighters[1];
        f1.zone = 'RING'; f1.zoneY = 0; f1.x = -0.3; f1.z = 0; f1.hp = f1.maxHp || 12000;
        return 'back-in';
      }catch(e){ return 'backin-err'; } })()`, 30000);
      await waitFor(idleFn, 20, label + ' recover');
    } else {
      await checkAfter(label + ' (GRAB-FAILED)');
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
  const verdict = {
    menuAt, engineReady, wrapRes, wrapJoint, bellAt, frozenAt, frozenMove,
    frozenSample, totalRapierErrs: totalErrs, errCounts, firstErrors: pageErrors,
    samples, lastUc, endUc, jointDiag,
    verdict: frozen ? 'FROZEN-REPRODUCED' : (totalErrs > 0 ? 'ERRORS-NO-FREEZE' : (frozenAt ? 'TRIGGER-FOUND: ' + frozenMove : 'NO-REPRO'))
  };
  console.log('FREEZE VERDICT: ' + JSON.stringify({ verdict: verdict.verdict, frozenAt, frozenMove, totalRapierErrs: totalErrs, errCounts }));
  if (pageErrors.length) console.log('FIRST ERROR STACK:\n' + pageErrors[0].stack);
  fs.writeFileSync(path.join(OUT, 'freeze_report.json'), JSON.stringify(verdict, null, 1));
  await ctx.close();
  await browser.close();
  console.log('FREEZE REPRO 13 DONE at ' + t() + 's');
})().catch(e => { console.error('FATAL: ' + (e && e.stack || e)); process.exit(1); });
