#!/usr/bin/env node
// probe_rope_stress.cjs — ropefix lane diagnostic (VM-local scratch).
// Deterministic rope trigger: steers BOTH fighters to run into the ropes
// repeatedly (cycling target points at the 4 rope midpoints) and samples the
// playtest rope metric every 2 s, plus the mechanism numbers: max fighter
// body speed (Rapier linvel), max spring velocity (J.*.vel), STATE_CLIP
// stats, and engine tick rate. A clean old-engine run vs a tangling
// new-engine run under IDENTICAL steering isolates the engine change;
// the body/spring speeds say whether E2's stiffer springs are the driver.
// Env: BANNON_DEPLOY_URL, BANNON_STRESS_OUT, BANNON_STRESS_SECS (def 120),
// BANNON_STRESS_INIT (JS evaluated in-page after boot, e.g. toggles).
const fs = require("fs");
const path = require("path");
const { selectAndFight, sleep } = require("./harness_lib.cjs");
const DEPLOY_URL = process.env.BANNON_DEPLOY_URL || "http://132.145.194.139/bannon/BANNON_v150.html";
const OUT = process.env.BANNON_STRESS_OUT || "/home/ubuntu/bannon-playtest/probe-rope-stress.json";
const SECS = +(process.env.BANNON_STRESS_SECS || 120);
const INIT_JS = process.env.BANNON_STRESS_INIT || "";
const T0 = Date.now();
const t = () => +((Date.now() - T0) / 1000).toFixed(1);
const ROPE_METRICS_FN = () => {
  const RP = window.BANNON_ROPES_RAPIER;
  if (!RP || !RP.built) return { built: false };
  let worst = null, worstNode = null, worstNodeDisp = 0;
  for (let i = 0; i < RP.ropes.length; i++) {
    const r = RP.ropes[i];
    let maxAdjY = 0, maxDisp = 0;
    for (let j = 0; j < r.chain.nodes.length; j++) {
      const tb = r.bodies[j].translation();
      const rest = r.chain.nodes[j];
      const d = Math.hypot(tb.x - rest.bx, tb.y - rest.by, tb.z - rest.bz);
      if (d > worstNodeDisp) { worstNodeDisp = d; worstNode = { rope: i, node: j,
        pos: [+tb.x.toFixed(2), +tb.y.toFixed(2), +tb.z.toFixed(2)],
        rest: [+rest.bx.toFixed(2), +rest.by.toFixed(2), +rest.bz.toFixed(2)],
        vel: (() => { try { const v = r.bodies[j].linvel(); return +Math.hypot(v.x, v.y, v.z).toFixed(2); } catch (e) { return -1; } })() }; }
      maxDisp = Math.max(maxDisp, d);
      if (j > 0) { const p = r.bodies[j - 1].translation(); maxAdjY = Math.max(maxAdjY, Math.abs(tb.y - p.y)); }
    }
    if (!worst || maxAdjY > worst.maxAdjY) worst = { rope: i, maxAdjY: +maxAdjY.toFixed(3), maxDisp: +maxDisp.toFixed(3) };
  }
  return { built: true, worst, worstNode };
};
const MECH_FN = () => {
  try {
    const F = new Function("return (typeof fighters!==\"undefined\")?fighters:[]")();
    const out = { fps: 0, fighters: [], stateclip: null };
    if (window.__fps) { const n = window.__fps.n, now = performance.now();
      out.fps = window.__fps.last ? +((n - window.__fps.last.n) / ((now - window.__fps.last.t) / 1000)).toFixed(1) : 0;
      window.__fps.last = { n, t: now }; }
    for (const f of (F || []).slice(0, 2)) {
      if (!f) { out.fighters.push(null); continue; }
      let maxBodyV = 0, maxSpringV = 0, pelvisBody = null;
      try { if (f._ar && f._ar.byName) for (const k in f._ar.byName) {
        const v = f._ar.byName[k].linvel(); maxBodyV = Math.max(maxBodyV, Math.hypot(v.x, v.y, v.z)); } } catch (e) {}
      try { if (f._ar && f._ar.byName && f._ar.byName.pelvis) {
        const p = f._ar.byName.pelvis.translation();
        pelvisBody = [+p.x.toFixed(2), +p.y.toFixed(2), +p.z.toFixed(2)]; } } catch (e) { pelvisBody = 'ERR'; }
      try { if (f.J) for (const k in f.J) { const J = f.J[k]; if (J && J.vel) maxSpringV = Math.max(maxSpringV, Math.hypot(J.vel.x, J.vel.y, J.vel.z)); } } catch (e) {}
      out.fighters.push({ state: f.state, x: +(f.x || 0).toFixed(2), z: +(f.z || 0).toFixed(2),
        pelvisBody, hasAr: !!(f._ar && f._ar.byName),
        running: !!f.running, clipAgeMs: f._clipDriveAt ? Math.round(performance.now() - f._clipDriveAt) : -1,
        maxBodyV: +maxBodyV.toFixed(2), maxSpringV: +maxSpringV.toFixed(2) });
    }
    try { const L = window.__AKI_LOG || []; out.clips = L.slice(-3); } catch (e) {}
    try { if (window.BANNON_STATECLIP) { const s = window.BANNON_STATECLIP.stats();
      out.stateclip = { applied: s.applied, byClip: s.byClip, appliedBy: s.appliedBy, gate: s.gate }; } } catch (e) {}
    return out;
  } catch (e) { return { err: String(e.message).slice(0, 120) }; }
};
// Steer both fighters toward the current target point (a rope midpoint).
const STEER_FN = (arg) => { const tx = arg.tx, tz = arg.tz;
  try {
    const F = new Function("return (typeof fighters!==\"undefined\")?fighters:[]")();
    let n = 0;
    for (const f of (F || []).slice(0, 2)) {
      if (!f || f.ragdoll) continue;
      if (['down','getup','grabbed','grab','deliver','dive'].includes(f.state)) continue;
      const dx = tx - (f.x || 0), dz = tz - (f.z || 0), d = Math.hypot(dx, dz) || 1;
      f.state = 'walk'; f.wantMove = 1; f.walkMag = 1; f.runCharge = 1; f.running = true;
      if (typeof f.move2D === 'function') f.move2D(dx / d, dz / d, 0.3);
      n++;
    }
    return n;
  } catch (e) { return -1; }
};
(async () => {
  const { chromium } = require("playwright");
  const chromiumPath = process.env.BANNON_CHROMIUM ||
    path.join(process.env.HOME, ".cache/ms-playwright/chromium-1255/chrome-linux64/chrome");
  const browser = await chromium.launch({ executablePath: fs.existsSync(chromiumPath) ? chromiumPath : undefined,
    args: ["--use-gl=angle", "--use-angle=swiftshader", "--no-sandbox",
      "--autoplay-policy=no-user-gesture-required", "--disable-dev-shm-usage",
      "--js-flags=--max-old-space-size=2048",
      "--disable-features=HttpsFirstMode,HttpsFirstBalancedMode,HttpsUpgrades",
      "--ignore-certificate-errors"] });
  const ctx = await browser.newContext({ viewport: { width: 390, height: 844 }, deviceScaleFactor: 1, hasTouch: true, isMobile: true });
  const page = await ctx.newPage();
  await page.addInitScript(() => { window.PROC_CEILING_MS = 300000; window.PROC_STALL_MS = 30000;
    window.__fps = { n: 0, last: null };
    const bump = () => { window.__fps.n++; requestAnimationFrame(bump); };
    requestAnimationFrame(bump); });
  let pwErrors = 0;
  page.on("pageerror", () => { pwErrors++; });
  const safeEval = async (fn, fallback, ...args) => {
    try { return await Promise.race([page.evaluate(fn, ...args), new Promise((_, rej) => setTimeout(() => rej(new Error("eval timeout")), 20000))]); }
    catch (e) { return fallback; } };
  console.log("booting " + DEPLOY_URL + (INIT_JS ? " | init: " + INIT_JS : ""));
  await page.goto(DEPLOY_URL, { waitUntil: "commit", timeout: 90000 });
  await sleep(5000);
  const end = Date.now() + 300000;
  while (Date.now() < end) {
    const done = await safeEval(() => {
      const el = document.getElementById("bootScreen") || document.getElementById("loadScreen") ||
        document.querySelector(".boot, #boot, #splash");
      const vis = el && el.offsetParent !== null;
      const txt = document.body ? document.body.innerText : "";
      return !vis && !/loading move clips|loading\s+\d+%/i.test(txt);
    }, false);
    if (done) break;
    await sleep(1000);
  }
  if (INIT_JS) { await safeEval(new Function(INIT_JS), null); console.log("init applied"); }
  // Clip-trace hook (same pattern as hosting_playtest.cjs G9): log every
  // studioApplyClipPose call with its registry name so the tangle moment can
  // be correlated with the clip that was driving.
  await safeEval(() => {
    window.__AKI_LOG = [];
    const arm = () => {
      try {
        if (window.studioApplyClipPose && !window.studioApplyClipPose.__hostGate) {
          const o = window.studioApplyClipPose;
          const cache = new Map();
          const clipName = (clip) => {
            if (cache.has(clip)) return cache.get(clip);
            let nm = null;
            try { const C = (typeof STUDIO !== 'undefined' && STUDIO.clips) ? STUDIO.clips : null;
              if (C) for (const k in C) { if (C[k] === clip) { nm = k; break; } } } catch (e) {}
            cache.set(clip, nm); return nm;
          };
          const w = function (f, clip, ph, wt) {
            try { window.__AKI_LOG.push({ t: +(performance.now() / 1000).toFixed(2), clip: clipName(clip),
              who: (f && ((f.opts && f.opts.name) || f.name)) || '?', ph: ph == null ? null : +ph.toFixed(2) }); } catch (e) {}
            return o.apply(this, arguments);
          };
          for (const k of Object.keys(o)) { try { w[k] = o[k]; } catch (e) {} }
          w.__hostGate = 1; window.studioApplyClipPose = w;
        }
        return !!(window.studioApplyClipPose && window.studioApplyClipPose.__hostGate);
      } catch (e) { return false; }
    };
    window.__hostArm = arm; arm();
  }, null);
  console.log("clip hook armed: " + await safeEval(() => { try { return window.__hostArm(); } catch (e) { return false; } }, false));
  const g = { page, log: (m) => console.log("  [" + t() + "s] " + m), waitFor: async (pred, ms) => {
    const e = Date.now() + ms; while (Date.now() < e) { if (await pred()) return true; await sleep(500); } return false; } };
  console.log(`[${t()}s] starting fight PANTERA vs BANNON`);
  try { await Promise.race([selectAndFight(g, "PANTERA", "BANNON"), sleep(180000).then(() => null)]); }
  catch (e) { console.log("selectAndFight threw: " + String(e.message).slice(0, 200)); }
  // Targets cycle through the 4 rope midpoints every 8 s.
  const TARGETS = [[3.4, 0], [-3.4, 0], [0, 3.4], [0, -3.4]];
  const samples = [];
  let firstTangle = null, worstAdjY = 0, worstDisp = 0, maxBodyV = 0, maxSpringV = 0;
  const fightStart = Date.now();
  let steerCount = 0;
  while (Date.now() - fightStart < SECS * 1000) {
    const ti = Math.floor((Date.now() - fightStart) / 8000) % 4;
    const [tx, tz] = TARGETS[ti];
    const n = await safeEval(STEER_FN, -1, { tx, tz });
    if (n > 0) steerCount++;
    const m = await safeEval(ROPE_METRICS_FN, { built: false });
    const mech = await safeEval(MECH_FN, null);
    const w = m.worst || {};
    if (w.maxAdjY > worstAdjY) worstAdjY = w.maxAdjY;
    if (w.maxDisp > worstDisp) worstDisp = w.maxDisp;
    if (mech && mech.fighters) for (const f of mech.fighters) {
      if (!f) continue;
      if (f.maxBodyV > maxBodyV) maxBodyV = f.maxBodyV;
      if (f.maxSpringV > maxSpringV) maxSpringV = f.maxSpringV;
    }
    if (firstTangle === null && w.maxAdjY > 0.3) firstTangle = t();
    samples.push({ t: t(), rope: m, mech, pageErrors: pwErrors });
    console.log(`[${t()}s] tgt=${tx},${tz} rope=${JSON.stringify(w)} node=${JSON.stringify(m.worstNode || null)} mech=${JSON.stringify(mech && mech.fighters)} fps=${mech && mech.fps} sc=${mech && mech.stateclip ? mech.stateclip.applied : '?'} clips=${JSON.stringify(mech && mech.clips)} pageErrors=${pwErrors}`);
    await sleep(2000);
  }
  const summary = { url: DEPLOY_URL, init: INIT_JS, secs: SECS, steerCount,
    firstTangleS: firstTangle, worstAdjY, worstDisp, maxBodyV, maxSpringV, pageErrors: pwErrors };
  const fullClipLog = await safeEval(() => window.__AKI_LOG || [], []);
  const clipHist = {};
  for (const c of fullClipLog) clipHist[c.clip || 'null'] = (clipHist[c.clip || 'null'] || 0) + 1;
  summary.clipHist = clipHist; summary.clipLogLen = fullClipLog.length;
  fs.writeFileSync(OUT, JSON.stringify({ summary, samples, clipLog: fullClipLog }, null, 1));
  console.log("SUMMARY " + JSON.stringify(summary));
  console.log("report: " + OUT);
  await browser.close();
})().catch(e => { console.error("FATAL " + (e && e.stack || e)); process.exit(1); });
