// freeze-repro7.cjs — MOVE CYCLING: the freeze did NOT reproduce in 7
// attempts (repros #1-#5 + exact-showcase Runs A/B, throttled + forced
// contact). This run cycles SPECIFIC moves via direct calls after the bell
// to find the trigger: all 9 grappleDeliver types x 3 grip positions,
// strikes, ring-out (ringToss path — the one _releaseSlam branch that never
// calls unlink), rope bounce, and forced AR-rebuild stress (incl. a rebuild
// mid-grapple). After EVERY move it enumerates the world's joints and flags
// self-joints (body1.handle === body2.handle) — the corrupt-joint signature.
const fs = require('fs');
const path = require('path');
const URL = process.env.REPRO_URL || 'http://127.0.0.1/bannon-v3/BANNON_v150.html';
const OUT = process.env.REPRO_OUT || '/home/ubuntu/bannon-movement-probe/repro/freeze-7';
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
      let nJ = 0, nB = 0, selfJ = [], deadJ = 0;
      try { w.forEachRigidBody(() => { nB++; }); } catch(e) { nB = -1; }
      try {
        w.forEachImpulseJoint((j) => {
          nJ++;
          try {
            const b1 = j.body1(), b2 = j.body2();
            const h1 = b1 && b1.handle, h2 = b2 && b2.handle;
            if (h1 != null && h1 === h2) selfJ.push({ handle: j.handle, body: h1 });
            if (h1 == null || h2 == null) deadJ++;
          } catch(e) { deadJ++; }
        });
      } catch(e) { nJ = -1; }
      o.world = { bodies: nB, joints: nJ, selfJoints: selfJ, deadJoints: deadJ };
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
      for (const f of [f0, f1]) { f.hp = f.maxHp || 12000; f.stamina = f.maxStamina || 100; f.poise = 1; }
      return 'reset';
    }catch(e){ return 'reset-err'; } })()`);
    await ev(togetherFn, 30000);
    await sleep(1000);
    const grab = await ev(`(function(){ try{
      const f0 = fighters[0], f1 = fighters[1];
      f0.grapplePos = '${step.pos}';
      const ok = f0.startGrab();
      return { ok, f0state: f0.state, f1state: f1.state, link: !!f0._grapLink };
    }catch(e){ return { ok: false, err: String(e.message).slice(0,120) }; } })()`, 30000);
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
    const grab = await ev(`(function(){ try{
      const f0 = fighters[0];
      f0.grapplePos = 'STANDARD';
      const ok = f0.startGrab();
      if (ok) { f0.grappleDeliver('thrust', 0); if (f0._slam) f0._slam.ringToss = true; }
      return { ok, ringToss: !!(f0._slam && f0._slam.ringToss), state: f0.state };
    }catch(e){ return { ok: false, err: String(e.message).slice(0,120) }; } })()`, 30000);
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
    await waitFor(idleFn, 20, 'rebuild-grapple idle-wait');
    await ev(togetherFn, 30000);
    const grab = await ev(`(function(){ try{
      const f0 = fighters[0];
      f0.grapplePos = 'STANDARD';
      const ok = f0.startGrab();
      return { ok, link: !!f0._grapLink };
    }catch(e){ return { ok: false, err: String(e.message).slice(0,120) }; } })()`, 30000);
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
  const verdict = {
    menuAt, engineReady, wrapRes, bellAt, frozenMove,
    totalRapierErrs: totalErrs, errCounts, firstErrors: pageErrors,
    moveLog, finalUc, endUc: endState && endState.uc,
    verdict: frozen ? 'FROZEN-REPRODUCED' : (totalErrs > 0 ? 'ERRORS-NO-FREEZE' : (frozenMove ? 'TRIGGER-FOUND: ' + frozenMove : 'NO-REPRO'))
  };
  console.log('FREEZE VERDICT: ' + JSON.stringify({ verdict: verdict.verdict, frozenMove, totalRapierErrs: totalErrs, errCounts }));
  if (pageErrors.length) console.log('FIRST ERROR STACK:\n' + pageErrors[0].stack);
  fs.writeFileSync(path.join(OUT, 'freeze_report.json'), JSON.stringify(verdict, null, 1));
  await ctx.close();
  await browser.close();
  console.log('FREEZE REPRO 7 DONE at ' + t() + 's');
})().catch(e => { console.error('FATAL: ' + (e && e.stack || e)); process.exit(1); });
