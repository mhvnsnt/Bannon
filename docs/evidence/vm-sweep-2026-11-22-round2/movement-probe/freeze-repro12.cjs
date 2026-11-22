// freeze-repro9.cjs — Run 8 fixes: (1) joint enumeration uses
// impulseJoints.forEach (the set's field is .raw, NOT .rawSet — Run 8's
// joints=0 was the wrong field name); (2) self-joint detection uses OBJECT
// IDENTITY (b1 === b2 on RigidBody objects), not handles — the 0.14.0
// compat build returns handles as denormal-f64 bit patterns of u64s, so
// handle comparison is unreliable; (3) the reset step FORCE-GETUPs both
// fighters (state='idle', ragdoll=false) — Run 8's f0 got stuck in the
// non-ragdoll 'down' state (a known base defect: no getup path) and every
// later grab failed; (4) the createImpulseJoint wrapper also checks
// b1 === b2 (object identity) for self-joints at creation.
const fs = require('fs');
const path = require('path');
const URL = process.env.REPRO_URL || 'http://127.0.0.1/bannon-v3/BANNON_v150.html';
const OUT = process.env.REPRO_OUT || '/home/ubuntu/bannon-movement-probe/repro/freeze-9';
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
  // Joint instrumentation: wrap the world's joint/body methods to log the
  // full joint lifecycle. Installed as soon as __bpw exists (menu preview
  // fighters already created it). The wrapper logs every joint creation
  // with both body handles + the calling site, and flags a self-joint
  // (b1 === b2) the moment one is created.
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
      // Object identity is the reliable self-joint test (handles come back
      // as denormal-f64 bit patterns in this build); handle equality is a
      // secondary signal.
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

  // ---------- move-cycling driver ----------
  const togetherFn = `(function(){ try{
    const f0 = fighters[0], f1 = fighters[1];
    if (!f0.ragdoll){ f0.x = 0; f0.z = 0; f0.facing = Math.PI; }
    if (!f1.ragdoll){ f1.x = -0.3; f1.z = 0; f1.facing = 0; }
    return 'together';
  }catch(e){ return 'stage-err:' + String(e.message).slice(0,80); } })()`;
  // Full world + fighter snapshot, incl. joint enumeration with self-joint check.
  const stateFn = `(function(){ try{
    const o = { uc: window.__uc || 0, fighters: [], world: null };
    for (let i = 0; i < Math.min(2, fighters.length); i++){
      const f = fighters[i];
      o.fighters.push({ i, name: f.name, state: f.state, x: +(f.x||0).toFixed(2), z: +(f.z||0).toFixed(2),
        hp: Math.round(f.hp||0), rag: !!f.ragdoll, grappling: !!f.grappling, grapLink: !!f._grapLink,
        ar: !!(f._ar && f._ar.byName), rk: !!(f._rk && f._rk.byName),
        gStage: f.grappleStage, gPos: f.grapplePos, slamPending: !!f._slamPending,
        grabbedBy: !!(f.grabbedBy) });
    }
    const w = window.__bpw;
    if (w) {
      let nJ = 0, nB = 0, selfJ = [], deadJ = 0, enumErr = null;
      try { w.forEachRigidBody(() => { nB++; }); } catch(e) { nB = -1; }
      // Enumerate via impulseJoints.forEach (the set's field is .raw, not
      // .rawSet). Self-joint test is OBJECT IDENTITY on the two RigidBody
      // objects — handles are denormal-f64 bit patterns in this build.
      // Owner map is also by object identity (Map from body object).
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
  const moveLog = [];
  let frozenMove = null;
  const checkAfter = async (label) => {
    const s = await ev(stateFn, 30000);
    const rErr = rapierErrTotal();
    const entry = { t: t(), label, rapierErrs: rErr,
      uc: s && s.uc, world: s && s.world,
      fighters: s && s.fighters && s.fighters.map(f => f.state + '/hp' + f.hp + (f.rag ? '/rag' : '') + (f.grapLink ? '/link' : '') + (f.slamPending ? '/slamPend' : '')) };
    moveLog.push(entry);
    const selfN = s && s.world && s.world.selfJoints ? s.world.selfJoints.length : 0;
    console.log('[' + t() + 's] AFTER ' + label + ': uc=' + (s && s.uc) + ' bodies=' + (s && s.world && s.world.bodies) + ' joints=' + (s && s.world && s.world.joints) + ' selfJ=' + selfN + ' deadJ=' + (s && s.world && s.world.deadJoints) + ' rapierErrs=' + rErr + ' | ' + (entry.fighters || []).join(' ; '));
    if (rErr > 0 && !frozenMove) { frozenMove = label; console.log('[' + t() + 's] *** RAPIER ERRORS AFTER ' + label + ' ***'); }
    if (selfN > 0 && !frozenMove) { frozenMove = label + ' (SELF-JOINT)'; console.log('[' + t() + 's] *** SELF-JOINT DETECTED AFTER ' + label + ': ' + JSON.stringify(s.world.selfJoints) + ' ***'); }
    const selfCreated = s && s.world && s.world.selfJointCreated;
    if (selfCreated && !frozenMove) { frozenMove = label + ' (SELF-JOINT-CREATED)'; console.log('[' + t() + 's] *** SELF-JOINT CREATED (wrapper) after ' + label + ': ' + JSON.stringify(selfCreated) + ' ***'); }
    return s;
  };
  // Wait until a page predicate is true (or timeout). Predicate is a JS
  // expression string evaluated in page context, must return boolean.
  const waitFor = async (predFn, timeoutS, label) => {
    const deadline = Date.now() + timeoutS * 1000;
    while (Date.now() < deadline) {
      const r = await ev(predFn, 30000);
      if (r === true) return true;
      if (rapierErrTotal() > 0) return 'rapier-error';
      await sleep(2000);
    }
    console.log('[' + t() + 's] wait TIMEOUT (' + timeoutS + 's): ' + label);
    return false;
  };
  const idleFn = `(function(){ try{
    const f0 = fighters[0], f1 = fighters[1];
    const ok = (f) => !f.ragdoll && f.state !== 'down' && f.state !== 'getup' && f.state !== 'deliver' && !f._slamPending && !f.grappling && !f.grabbedBy;
    return ok(f0) && ok(f1);
  }catch(e){ return false; } })()`;

  // f0 becomes the "player" so updateAI skips him (game loop line 16328:
  // AI runs only for !isPlayer) — the AI kept f0 in 'attack' in Run 7 and
  // every scripted grab failed. f1 stays AI (natural behavior + coverage).
  const mkPlayer = await ev(`(function(){ try{
    fighters[0].isPlayer = true;
    return { f0player: fighters[0].isPlayer, f1player: fighters[1].isPlayer };
  }catch(e){ return { err: String(e.message).slice(0,80) }; } })()`, 30000);
  console.log('[' + t() + 's] f0 as player: ' + JSON.stringify(mkPlayer));
  await ev(togetherFn, 120000);
  console.log('[' + t() + 's] STAGE: together — move cycling starts');
  await checkAfter('baseline');

  // ---- 1. GRAPPLE DELIVER TYPES x GRIP POSITIONS ----
  const DELIVER_TYPES = ['slam', 'spike', 'drop', 'toss', 'thrust', 'choke', 'choke2', 'german', 'vsuplex'];
  const POSITIONS = ['STANDARD', 'CHOKESLAM', 'GORILLA_PRESS'];
  // Full matrix for STANDARD; the high-velocity + head-first types for the
  // alternate grip plans (different joint anchors in gripPlan).
  const PLAN = [];
  for (const ty of DELIVER_TYPES) PLAN.push({ pos: 'STANDARD', type: ty });
  for (const ty of ['toss', 'german', 'spike', 'choke']) PLAN.push({ pos: 'CHOKESLAM', type: ty });
  for (const ty of ['toss', 'german']) PLAN.push({ pos: 'GORILLA_PRESS', type: ty });

  for (const step of PLAN) {
    if (frozenMove) break;
    const label = 'grapple ' + step.pos + '/' + step.type;
    // Reset: wait for both idle, teleport together, restore hp/stamina so a
    // KO doesn't end the cycle early.
    await waitFor(idleFn, 25, label + ' idle-wait');
    await ev(`(function(){ try{
      const f0 = fighters[0], f1 = fighters[1];
      for (const f of [f0, f1]) {
        f.hp = f.maxHp || 12000; f.stamina = f.maxStamina || 100; f.poise = 1;
        // FORCE-GETUP: the non-ragdoll 'down' state has no getup path (base
        // defect) — Run 8's f0 got stuck down and every later grab failed.
        // Clear down/ragdoll/getup + any stale grapple/slam state.
        f.ragdoll = false; f.downStage = 0; f._kdWat = null;
        if (f.state === 'down' || f.state === 'getup' || f.state === 'falling' || f.state === 'deliver') { f.state = 'idle'; f.stateTime = 0; }
        f.grappling = false; f.grabTarget = null; f.grabbedBy = null; f.grappleStage = 0;
        f._slamPending = false; f._slam = null; f._grapLink = null; f._grabHang = 0;
        try { if (window.BPHYS) window.BPHYS.dropKD(f); } catch(e) {}
      }
      try { if (window.BPHYS) { window.BPHYS.unlink(f0, false); window.BPHYS.unlink(f1, false); } } catch(e) {}
      return 'reset';
    }catch(e){ return 'reset-err'; } })()`);
    await ev(togetherFn, 30000);
    await sleep(1000);
    let grab = null;
    for (let attempt = 0; attempt < 5; attempt++) {
      grab = await ev(`(function(){ try{
        const f0 = fighters[0], f1 = fighters[1];
        f0.grapplePos = '${step.pos}';
        const ok = f0.startGrab();
        return { ok, f0state: f0.state, f1state: f1.state, link: !!f0._grapLink };
      }catch(e){ return { ok: false, err: String(e.message).slice(0,120) }; } })()`, 30000);
      if (grab && grab.ok) break;
      await ev(togetherFn, 30000);
      await sleep(2000);
    }
    console.log('[' + t() + 's] ' + label + ' grab: ' + JSON.stringify(grab));
    if (!grab || !grab.ok) { await checkAfter(label + ' (GRAB-FAILED)'); continue; }
    await sleep(1500);
    const del = await ev(`(function(){ try{
      const f0 = fighters[0];
      f0.grappleDeliver('${step.type}', 0);
      return { state: f0.state, slamPending: !!f0._slamPending };
    }catch(e){ return { err: String(e.message).slice(0,120) }; } })()`, 30000);
    console.log('[' + t() + 's] ' + label + ' deliver: ' + JSON.stringify(del));
    // Wait for the slam to release (slamPending clears) then for both idle.
    await waitFor(`(function(){ try{ return !fighters[0]._slamPending; }catch(e){ return false; } })()`, 20, label + ' release');
    await waitFor(idleFn, 25, label + ' recover');
    await checkAfter(label);
  }

  // ---- 2. STRIKES (real moves from the moveset, else hand-built) ----
  if (!frozenMove) {
    const moves = await ev(`(function(){ try{
      const f = fighters[0];
      const out = [];
      const push = (m) => { if (m && m.limb && out.length < 6) out.push({ limb: m.limb, speed: m.speed||50, power: m.power||70, staminaCost: m.staminaCost||10, name: m.name||m.id||'?' }); };
      if (Array.isArray(f.moves)) f.moves.forEach(push);
      if (typeof MOVESET_DB !== 'undefined') { const db = MOVESET_DB[f.key] || MOVESET_DB[f.name] || {}; if (Array.isArray(db.moves)) db.moves.forEach(push); }
      if (!out.length) { push({limb:'RIGHT',speed:50,power:70,staminaCost:10,name:'HAND-JAB'}); push({limb:'RIGHT KICK',speed:45,power:80,staminaCost:12,name:'HAND-KICK'}); push({limb:'LEFT',speed:55,power:65,staminaCost:10,name:'HAND-HOOK'}); }
      return out;
    }catch(e){ return [{limb:'RIGHT',speed:50,power:70,staminaCost:10,name:'FALLBACK'}]; } })()`, 30000);
    console.log('[' + t() + 's] strike moves: ' + JSON.stringify(moves));
    for (const m of (moves || [])) {
      if (frozenMove) break;
      await waitFor(idleFn, 20, 'strike idle-wait');
      await ev(togetherFn, 30000);
      const atk = await ev(`(function(){ try{
        const f0 = fighters[0];
        const mv = ${JSON.stringify(m)};
        const ok = f0.startAttack(mv);
        return { ok, state: f0.state };
      }catch(e){ return { ok: false, err: String(e.message).slice(0,120) }; } })()`, 30000);
      console.log('[' + t() + 's] strike ' + m.name + ': ' + JSON.stringify(atk));
      await waitFor(idleFn, 15, 'strike ' + m.name + ' recover');
      await checkAfter('strike ' + m.name);
    }
  }

  // ---- 3. RING-OUT (ringToss path: _releaseSlam returns early, never unlinks) ----
  if (!frozenMove) {
    await waitFor(idleFn, 25, 'ringout idle-wait');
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
    console.log('[' + t() + 's] ring-out setup: ' + JSON.stringify(grab));
    await waitFor(`(function(){ try{ return !fighters[0]._slamPending; }catch(e){ return false; } })()`, 20, 'ringout release');
    await sleep(3000);
    await checkAfter('ring-out (ringToss)');
    // Victim is on the floor — bring them back in for the remaining tests.
    await ev(`(function(){ try{
      const f1 = fighters[1];
      f1.zone = 'RING'; f1.zoneY = 0; f1.x = -0.3; f1.z = 0; f1.hp = f1.maxHp || 12000;
      return 'back-in';
    }catch(e){ return 'backin-err'; } })()`, 30000);
    await waitFor(idleFn, 25, 'ringout recover');
  }

  // ---- 4. ROPE BOUNCE (shove the live AR body into the ropes) ----
  if (!frozenMove) {
    await waitFor(idleFn, 20, 'rope idle-wait');
    const rope = await ev(`(function(){ try{
      const f1 = fighters[1];
      if (!f1._ar || !f1._ar.byName || !f1._ar.byName.pelvis) return 'no-ar';
      f1.x = 2.2; f1.z = 0; f1.facing = 0;
      const b = f1._ar.byName.pelvis;
      b.setLinvel({ x: 6, y: 0, z: 0 }, true);
      return 'shoved-to-ropes';
    }catch(e){ return 'rope-err:' + String(e.message).slice(0,120); } })()`, 30000);
    console.log('[' + t() + 's] rope bounce: ' + JSON.stringify(rope));
    await sleep(8000);
    await checkAfter('rope bounce');
    await ev(togetherFn, 30000);
    await waitFor(idleFn, 20, 'rope recover');
  }

  // ---- 5. REBUILD STRESS (force the 1.4m AR rebuild, incl. mid-grapple) ----
  if (!frozenMove) {
    // 5a: 5 rapid rebuilds via anim-root teleport (no grapple).
    for (let i = 0; i < 5; i++) {
      if (frozenMove) break;
      await ev(`(function(){ try{
        const f1 = fighters[1];
        f1.x = 4; f1.z = 3;   // anim root jumps far from the physics body -> >1.4m -> buildAR
        return 'teleported-far';
      }catch(e){ return 'err'; } })()`, 30000);
      await sleep(3000);
      await ev(togetherFn, 30000);
      await sleep(2000);
      await checkAfter('rebuild-stress ' + (i + 1) + '/5');
    }
  }
  if (!frozenMove) {
    // 5b: rebuild DURING a grapple — grab, then drag the victim's anim root
    // away so the 1.4m check fires while the grip joint is live.
    // Force-getup FIRST (Runs 8-9: the 5b grab failed because f0 was
    // down/ragdoll from the rebuild stress).
    await ev(`(function(){ try{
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
      return 'reset-5b';
    }catch(e){ return 'reset-err'; } })()`);
    await waitFor(idleFn, 20, 'rebuild-grapple idle-wait');
    await ev(togetherFn, 30000);
    let grab = null;
    for (let attempt = 0; attempt < 5; attempt++) {
      grab = await ev(`(function(){ try{
        const f0 = fighters[0];
        f0.grapplePos = 'STANDARD';
        const ok = f0.startGrab();
        return { ok, link: !!f0._grapLink, f0state: f0.state, f1state: fighters[1].state };
      }catch(e){ return { ok: false, err: String(e.message).slice(0,120) }; } })()`, 30000);
      if (grab && grab.ok) break;
      await ev(togetherFn, 30000);
      await sleep(2000);
    }
    console.log('[' + t() + 's] rebuild-mid-grapple grab: ' + JSON.stringify(grab));
    if (grab && grab.ok) {
      await sleep(1500);
      await ev(`(function(){ try{
        const f1 = fighters[1];
        f1.x = 4; f1.z = 3;   // drag the grabbed victim's anim root away
        return 'victim-dragged';
      }catch(e){ return 'err'; } })()`, 30000);
      await sleep(5000);
      await checkAfter('rebuild MID-GRAPPLE');
      await ev(`(function(){ try{ const f0 = fighters[0]; if (f0.grappling) f0.grappleDeliver('slam', 0); return 'delivered'; }catch(e){ return 'err'; } })()`, 30000);
      await waitFor(idleFn, 25, 'rebuild-grapple recover');
      await checkAfter('rebuild-mid-grapple + deliver');
    }
  }

  // ---- final observation: 30s of AI combat to see if anything is now broken ----
  const finalUc = (await ev(stateFn, 30000) || {}).uc;
  await sleep(30000);
  const endState = await ev(stateFn, 30000);
  const totalErrs = rapierErrTotal();
  const frozen = endState && finalUc != null && endState.uc === finalUc && totalErrs > 0;
  // Pull the joint lifecycle log (the corrupting call, if one fired) and
  // the final joint enumeration before closing.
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
  const verdict = {
    menuAt, engineReady, wrapRes, wrapJoint, bellAt, frozenMove,
    totalRapierErrs: totalErrs, errCounts, firstErrors: pageErrors,
    moveLog, finalUc, endUc: endState && endState.uc, jointDiag,
    verdict: frozen ? 'FROZEN-REPRODUCED' : (totalErrs > 0 ? 'ERRORS-NO-FREEZE' : (frozenMove ? 'TRIGGER-FOUND: ' + frozenMove : 'NO-REPRO'))
  };
  console.log('FREEZE VERDICT: ' + JSON.stringify({ verdict: verdict.verdict, frozenMove, totalRapierErrs: totalErrs, errCounts }));
  if (pageErrors.length) console.log('FIRST ERROR STACK:\n' + pageErrors[0].stack);
  fs.writeFileSync(path.join(OUT, 'freeze_report.json'), JSON.stringify(verdict, null, 1));
  await ctx.close();
  await browser.close();
  console.log('FREEZE REPRO 7 DONE at ' + t() + 's');
})().catch(e => { console.error('FATAL: ' + (e && e.stack || e)); process.exit(1); });
