// rapier-api-probe.cjs — minimal probe: boot the v3 page to the menu and
// inspect the Rapier 0.14.0 World API surface so the joint enumeration can
// be fixed. Answers: does world.impulseJoints exist? What field holds the
// raw set (rawSet? raw?)? Does forEachJointHandle work? How many joints
// exist at the menu, and what are their body handles?
const fs = require('fs');
const path = require('path');
const URL = process.env.REPRO_URL || 'http://127.0.0.1/bannon-v3/BANNON_v150.html';
const OUT = process.env.REPRO_OUT || '/home/ubuntu/bannon-movement-probe/repro/rapier-api';
fs.mkdirSync(OUT, { recursive: true });
const sleep = ms => new Promise(r => setTimeout(r, ms));
(async () => {
  const { chromium } = require('playwright');
  const T0 = Date.now();
  const t = () => +((Date.now() - T0)/1000).toFixed(1);
  const browser = await chromium.launch({
    executablePath: process.env.BANNON_CHROMIUM,
    args: ['--use-gl=angle', '--use-angle=swiftshader', '--no-sandbox', '--no-proxy-server',
           '--proxy-bypass-list=<-loopback>', '--autoplay-policy=no-user-gesture-required',
           '--disable-dev-shm-usage', '--js-flags=--max-old-space-size=2048']
  });
  const ctx = await browser.newContext({ viewport: { width: 412, height: 915 }, isMobile: true, hasTouch: true, deviceScaleFactor: 1 });
  const page = await ctx.newPage();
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
  // Wait for the world to exist (menu preview fighters build AR).
  let worldOk = false;
  for (let i = 0; i < 30; i++){
    worldOk = await ev(`(function(){ try{ return !!window.__bpw; }catch(e){ return false; } })()`);
    if (worldOk) break;
    await sleep(2000);
  }
  console.log('[' + t() + 's] world exists: ' + worldOk);
  const probe = await ev(`(function(){ try{
    const w = window.__bpw;
    if (!w) return { error: 'no-world' };
    const out = {};
    out.worldKeys = Object.keys(w).slice(0, 30);
    out.hasImpulseJoints = !!w.impulseJoints;
    out.hasForEachImpulseJoint = typeof w.forEachImpulseJoint;
    out.hasForEachRigidBody = typeof w.forEachRigidBody;
    out.hasCreateImpulseJoint = typeof w.createImpulseJoint;
    out.hasGetImpulseJoint = typeof w.getImpulseJoint;
    if (w.impulseJoints) {
      const ij = w.impulseJoints;
      out.ijKeys = Object.keys(ij).slice(0, 30);
      out.ijProto = Object.getOwnPropertyNames(Object.getPrototypeOf(ij));
      out.ijHasRawSet = !!ij.rawSet;
      out.ijHasRaw = !!ij.raw;
      out.ijRawSetType = ij.rawSet ? typeof ij.rawSet : 'n/a';
      out.ijRawType = ij.raw ? typeof ij.raw : 'n/a';
      if (ij.rawSet) out.rawSetMethods = Object.getOwnPropertyNames(Object.getPrototypeOf(ij.rawSet)).filter(m => /oint|andle/i.test(m));
      if (ij.raw) out.rawMethods = Object.getOwnPropertyNames(Object.getPrototypeOf(ij.raw)).filter(m => /oint|andle/i.test(m));
    }
    // Count bodies + try every joint-enumeration route.
    let nB = 0;
    try { w.forEachRigidBody(() => { nB++; }); } catch(e) { nB = -1; }
    out.bodies = nB;
    // Route A: rawSet.forEachJointHandle
    out.routeA = null;
    try {
      const raw = w.impulseJoints && w.impulseJoints.rawSet;
      if (raw && typeof raw.forEachJointHandle === 'function') {
        let n = 0; const sample = [];
        raw.forEachJointHandle((h) => { n++; if (sample.length < 3) { try { sample.push({ j: h, b1: raw.jointBodyHandle1(h), b2: raw.jointBodyHandle2(h) }); } catch(e) { sample.push({ j: h, err: 'read' }); } } });
        out.routeA = { count: n, sample };
      } else out.routeA = { error: 'no-rawSet-forEachJointHandle' };
    } catch(e) { out.routeA = { error: String(e.message).slice(0, 120) }; }
    // Route B: raw.forEachJointHandle (if the field is .raw)
    out.routeB = null;
    try {
      const raw = w.impulseJoints && w.impulseJoints.raw;
      if (raw && typeof raw.forEachJointHandle === 'function') {
        let n = 0; const sample = [];
        raw.forEachJointHandle((h) => { n++; if (sample.length < 3) { try { sample.push({ j: h, b1: raw.jointBodyHandle1(h), b2: raw.jointBodyHandle2(h) }); } catch(e) { sample.push({ j: h, err: 'read' }); } } });
        out.routeB = { count: n, sample };
      } else out.routeB = { error: 'no-raw-forEachJointHandle' };
    } catch(e) { out.routeB = { error: String(e.message).slice(0, 120) }; }
    // Route C: impulseJoints.forEach (if the set itself has forEach)
    out.routeC = null;
    try {
      if (w.impulseJoints && typeof w.impulseJoints.forEach === 'function') {
        let n = 0; const sample = [];
        w.impulseJoints.forEach((j) => { n++; if (sample.length < 3) { try { sample.push({ j: j.handle, b1: j.body1() && j.body1().handle, b2: j.body2() && j.body2().handle }); } catch(e) { sample.push({ j: j.handle, err: 'read' }); } } });
        out.routeC = { count: n, sample };
      } else out.routeC = { error: 'no-impulseJoints.forEach' };
    } catch(e) { out.routeC = { error: String(e.message).slice(0, 120) }; }
    // Route D: count via getImpulseJoint over handle range 0..500
    out.routeD = null;
    try {
      let n = 0; const sample = [];
      for (let h = 0; h < 500; h++) {
        let j = null;
        try { j = w.getImpulseJoint(h); } catch(e) {}
        if (j) { n++; if (sample.length < 3) { try { sample.push({ j: h, b1: j.body1() && j.body1().handle, b2: j.body2() && j.body2().handle }); } catch(e) { sample.push({ j: h, err: 'read' }); } } }
      }
      out.routeD = { count: n, sample };
    } catch(e) { out.routeD = { error: String(e.message).slice(0, 120) }; }
    return out;
  }catch(e){ return { error: String(e.message).slice(0,200), stack: String(e.stack||'').slice(0,500) }; } })()`, 60000);
  console.log('PROBE RESULT:\n' + JSON.stringify(probe, null, 1));
  fs.writeFileSync(path.join(OUT, 'api_probe.json'), JSON.stringify(probe, null, 1));
  await ctx.close();
  await browser.close();
  console.log('API PROBE DONE at ' + t() + 's');
})().catch(e => { console.error('FATAL: ' + (e && e.stack || e)); process.exit(1); });
