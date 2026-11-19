#!/usr/bin/env node
// tools/harness/rope_fix_probe.cjs — isolate the two ropes defects (2026-11-19).
//
// DEFECT 1 (tangled ropes in-game): the frontend lane measured zigzag ropes
// after 5 simulated seconds (adjacent Y-steps up to 0.91 m) while the isolated
// truth harness passes 10/10. This probe steps the LIVE game's own world in a
// controlled way at menu (where the game loop never steps physics) and dumps
// per-node positions over simulated time, at four frame dts:
//   1/60  — the only dt the truth harness ever tests
//   0.03  — a real 60 fps frame x SIM_PACE 1.8 (the live game's nominal dt)
//   0.05  — applySprings' clamp; every frame in the ~1 fps sandbox
//   0.09  — a slow frame x SIM_PACE 1.8, unclamped (springs clamp to 0.05)
// If 1/60 settles and 0.05/0.09 explode, the root cause is the spring law
// being evaluated once per frame at the frame dt while the world integrates
// at fixed 1/120 substeps (explicit-Euler instability past dt ~= 0.033 for
// the chain's longitudinal mode, omega ~= 60.6 rad/s). A contact census
// (phase 1e) rules a spawn-overlap / collider cause in or out.
// POST-FIX (ropes-fix lane, 2026-11-19): the brick evaluates the springs
// once per 1/120 substep (wrapWorldStep), so all four dts must now settle
// — re-run this probe to prove it. Phase 1f is a BOUNDARY test, not a
// pass/fail gate: it drops the world + ropes by hand AFTER a successful
// build, and the boot retry is bounded by design (it stops once the ropes
// are built, per the task's "bounded retry, not an open-ended poll"), so
// no rebuild is expected at menu there — no engine path destroys the world
// post-boot. The ropes DO rebuild on the next fight (phase 2 starts with
// no world and no ropes after 1f and is straight within 5 s). What must
// hold post-fix is that the BOOT race is closed: P0 builds reliably.
// NOTE on sim time: Rapier's default world.timestep is 1/60 and the game
// never sets it, while BPHYS counts each w.step() as 1/120 — so the "sim s"
// figures below are BPHYS-counted; each substep is really 1/60 s of world
// time. The dt comparison is what isolates the defect, so the conclusion
// is unaffected; the labels are just 2x the BPHYS count. Pre-existing and
// engine-wide; see the wrapWorldStep comment in the brick.
// DEFECT 2 (flaky build at menu): the probe logs the build timeline
// (brick present / RAPIER_READY / world created / ropes built), proves
// BANNON_ROPES.update never runs at menu (it is _live-gated), and then
// deterministically reproduces the missed-trigger hole: drop the ropes +
// the world at menu and watch whether anything rebuilds them (base code:
// nothing does — the init tick is dead and no menu path retries).
//
// Env: BANNON_RAPIER_LOCAL=1 BANNON_NO_VIDEO=1 BANNON_SKIP_SELECT=1
//      NODE_PATH=$HOME/workspace/.pw-tmp/node_modules
// Usage: node tools/harness/rope_fix_probe.cjs [outDir]
const { bootGame, selectAndFight, sleep } = require('./harness_lib.cjs');
const fs = require('fs');
const path = require('path');

const OUT = process.argv[2] || '/tmp/rope_fix_probe/run1';
fs.mkdirSync(OUT, { recursive: true });
const results = {};
function say(m) { console.log(m); }
function record(k, v) { results[k] = v; }

// ---- in-page metric: worst rope by adjacent-Y step + displacement --------
const METRICS_FN = () => {
  const RP = window.BANNON_ROPES_RAPIER;
  if (!RP || !RP.built) return { built: false };
  let worst = null;
  const perRope = [];
  for (let i = 0; i < RP.ropes.length; i++) {
    const r = RP.ropes[i], ch = r.chain, nodes = ch.nodes;
    let maxAdjY = 0, maxAdjDev = 0, maxDisp = 0;
    const pos = [];
    for (let j = 0; j < nodes.length; j++) {
      const t = r.bodies[j].translation();
      pos.push([+t.x.toFixed(3), +t.y.toFixed(3), +t.z.toFixed(3)]);
      const rest = nodes[j];
      maxDisp = Math.max(maxDisp, Math.hypot(t.x - rest.bx, t.y - rest.by, t.z - rest.bz));
      if (j > 0) {
        const p = r.bodies[j - 1].translation();
        maxAdjY = Math.max(maxAdjY, Math.abs(t.y - p.y));
        const step3 = Math.hypot(t.x - p.x, t.y - p.y, t.z - p.z);
        maxAdjDev = Math.max(maxAdjDev, Math.abs(step3 - r.linkRest[j - 1]));
      }
    }
    const m = { rope: i, maxAdjY: +maxAdjY.toFixed(3), maxAdjDev: +maxAdjDev.toFixed(3), maxDisp: +maxDisp.toFixed(3), pos };
    perRope.push(m);
    if (!worst || m.maxAdjY > worst.maxAdjY) worst = m;
  }
  return { built: true, ropes: RP.ropes.length, worst, perRope };
};

// ---- in-page controlled stepping: n BPHYS.step(dt) calls, sampled --------
const STEPLOOP_FN = (arg) => {
  const n = arg.n, dt = arg.dt, sampleEvery = arg.every;
  const out = { samples: [], substeps: 0, calls: n, dt };
  const w = window.__bpw;
  const _s = w.step;
  w.step = function () { out.substeps++; return _s.apply(w, arguments); };
  try {
    const M = (window.__ropeProbeMetrics);
    out.samples.push({ call: 0, m: M() });
    for (let i = 1; i <= n; i++) {
      window.BPHYS.step(dt);
      if (i % sampleEvery === 0 || i === n) out.samples.push({ call: i, m: M() });
    }
  } finally { w.step = _s; }
  return out;
};

(async () => {
  const g = await bootGame({ port: 8913, outDir: OUT, vw: 1280, vh: 800 });
  const { page, log, waitFor } = g;
  const safeEval = async (fn, ...args) => {
    try { return await page.evaluate(fn, ...args); } catch (e) { return { error: String(e.message).slice(0, 200) }; }
  };
  // expose the metrics fn in-page so STEPLOOP can call it synchronously
  await page.evaluate((src) => { window.__ropeProbeMetrics = new Function('return (' + src + ')')(); }, METRICS_FN.toString());
  const T0 = Date.now();
  const now = () => +((Date.now() - T0) / 1000).toFixed(1);
  try {
    // ── P0: build timeline ──────────────────────────────────────────────
    // Fine-grained poll from boot: WHEN does the world appear, is
    // __ringRopes populated then, does stats.builds ever increment? That
    // discriminates "tick expired before Rapier" from "world created via
    // the internal path (buildAR/buildKD bypass the BPHYS.world wrapper,
    // so ensureRopes never runs) and the tick stopped on seeing __bpw"
    // from "ensureRopes ran and buildRopes failed/threw".
    const timeline = { bootDone: now() };
    const buildWatch = [];
    const pollFor = async (fn, pred, ms, what) => {
      const end = Date.now() + ms; let last = null;
      while (Date.now() < end) { last = await safeEval(fn); if (last != null && !last.error && pred(last)) return last; await sleep(1000); }
      log('TIMEOUT polling for ' + what + ' (last: ' + JSON.stringify(last).slice(0, 200) + ')'); return last;
    };
    await pollFor(() => !!window.BANNON_ROPES_RAPIER, (v) => v, 120000, 'ropes brick');
    timeline.brickPresent = now();
    const watchEnd = Date.now() + 90000;
    let st0 = null;
    while (Date.now() < watchEnd) {
      const s = await safeEval(() => {
        try {
          const RP = window.BANNON_ROPES_RAPIER;
          const st = RP ? RP.status() : null;
          return {
            rapierReady: window.RAPIER_READY === true, hasWorld: !!window.__bpw,
            ringRopesLen: (window.__ringRopes || []).length,
            built: st ? st.built : false, builds: st ? st.stats.builds : -1,
            ropes: st ? st.ropes : 0, bodies: st ? st.bodies : 0,
            currentEnv: (typeof CURRENT_ENV !== 'undefined' ? CURRENT_ENV : null),
            ropePhys: window.ROPE_PHYS, enabled: RP ? RP.enabled : null,
            ringStatus: (window.BANNON_RING_GLB ? window.BANNON_RING_GLB.status : null),
          };
        } catch (e) { return { error: String(e.message).slice(0, 120) }; }
      });
      buildWatch.push({ t: now(), ...s });
      if (s.rapierReady && timeline.rapierReady == null) timeline.rapierReady = now();
      if (s.hasWorld && timeline.worldCreated == null) timeline.worldCreated = now();
      if (s.built) { timeline.ropesBuilt = now(); st0 = s; break; }
      st0 = s;
      await sleep(1000);
    }
    timeline.ropesBuilt = timeline.ropesBuilt || null;
    record('timeline_s', timeline);
    record('buildWatch', buildWatch);
    record('menuStatus', st0);
    say('P0 timeline (s since probe start): ' + JSON.stringify(timeline));
    // print only the transitions (when each signal flips) to keep it readable
    let prev = null;
    for (const w of buildWatch) {
      const sig = [w.rapierReady, w.hasWorld, w.ringRopesLen, w.built, w.builds, w.currentEnv, w.ringStatus].join('|');
      if (sig !== prev) { say('P0 t=' + w.t + 's: ' + JSON.stringify(w)); prev = sig; }
    }
    const arState = await safeEval(() => {
      try {
        const F = (typeof fighters !== 'undefined') ? fighters : [];
        return { nFighters: F.length, withAR: F.filter((f) => f && f._ar).length, rkBody: !!window.RK_BODY, activeRag: (typeof ACTIVE_RAG !== 'undefined' ? ACTIVE_RAG : null) };
      } catch (e) { return { error: String(e.message).slice(0, 120) }; }
    });
    record('menuARState', arState);
    say('P0 menu active-ragdoll state: ' + JSON.stringify(arState));

    // menu update spy: does BANNON_ROPES.update run at menu at all?
    const spy = await safeEval(() => {
      window.__ropeUpdateCalls = 0;
      const u = window.BANNON_ROPES.update;
      window.BANNON_ROPES.update = function () { window.__ropeUpdateCalls++; return u.apply(this, arguments); };
      return { gameState: (function () { try { return new Function('return gameState')(); } catch (e) { return null; } })() };
    });
    await sleep(10000);
    const spyCount = await safeEval(() => window.__ropeUpdateCalls);
    record('menuUpdateCallsIn10s', spyCount);
    record('menuGameState', spy.gameState);
    say('P0 menu BANNON_ROPES.update calls in 10 s: ' + spyCount + ' (gameState=' + spy.gameState + ')');

    if (!st0 || !st0.built) {
      say('P0: ropes did NOT build at menu — DEFECT 2 reproduced on the plain boot path. Forcing a build for the stepping phases.');
      await safeEval(() => { try { window.BPHYS.world(); window.BANNON_ROPES_RAPIER.rebuild(); } catch (e) {} });
      await sleep(2000);
      record('forcedBuildStatus', await safeEval(() => window.BANNON_ROPES_RAPIER.status()));
    }

    // ── P1: controlled stepping at menu ─────────────────────────────────
    const pace = await safeEval(() => ({ simPace: window.SIM_PACE != null ? window.SIM_PACE : 1.8, timeScale: (typeof TUNE !== 'undefined' && TUNE.timeScale) || null }));
    record('pacing', pace);
    say('P1 pacing: ' + JSON.stringify(pace));
    const phases = [
      { name: 'dt=1/60 (truth-harness dt)', dt: 1 / 60, n: 300, every: 60 },
      { name: 'dt=0.03 (real 60fps x pace 1.8)', dt: 0.03, n: 170, every: 34 },
      { name: 'dt=0.05 (springs clamp; every sandbox frame)', dt: 0.05, n: 120, every: 24 },
      { name: 'dt=0.09 (slow frame x pace 1.8)', dt: 0.09, n: 120, every: 24 },
    ];
    for (const ph of phases) {
      await safeEval(() => { try { window.BANNON_ROPES_RAPIER.rebuild(); } catch (e) {} });
      await sleep(500);
      const r = await page.evaluate(STEPLOOP_FN, { n: ph.n, dt: ph.dt, every: ph.every }).catch((e) => ({ error: String(e.message).slice(0, 200) }));
      record('step_' + ph.dt, r);
      if (r.error) { say('P1 ' + ph.name + ': ERROR ' + r.error); continue; }
      const line = r.samples.map((s) => 'call' + s.call + ': adjY=' + s.m.worst.maxAdjY + ' adjDev=' + s.m.worst.maxAdjDev + ' disp=' + s.m.worst.maxDisp).join(' | ');
      say('P1 ' + ph.name + ' — substeps=' + r.substeps + ' (' + (r.substeps / 120).toFixed(2) + ' sim s)\n    ' + line);
      const last = r.samples[r.samples.length - 1].m.worst;
      say('    worst rope ' + last.rope + ' final nodes (x,y,z): ' + JSON.stringify(last.pos));
    }

    // ── P1e: contact census at spawn (is anything touching the nodes?) ──
    const census = await safeEval(() => {
      try {
        const RP = window.BANNON_ROPES_RAPIER;
        RP.rebuild();
        const w = window.__bpw;
        const nodeHandles = new Set();
        for (const r of RP.ropes) for (const b of r.bodies) { try { nodeHandles.add(b.collider(0).handle); } catch (e) {} }
        w.step(); // one raw substep: no springs, just narrow-phase contact generation
        const hits = [];
        const seen = new Set();
        for (const r of RP.ropes) for (let j = 1; j < r.bodies.length - 1; j++) {
          const col = r.bodies[j].collider(0);
          w.contactPairsWith(col, (other) => {
            if (nodeHandles.has(other.handle)) return;
            const key = other.handle;
            if (seen.has(key)) return; seen.add(key);
            let parent = null;
            try { const pb = other.parent(); const t = pb ? pb.translation() : null; parent = t ? [+(t.x).toFixed(2), +(t.y).toFixed(2), +(t.z).toFixed(2)] : null; } catch (e) {}
            hits.push({ nodeRope: RP.ropes.indexOf(r), node: j, otherHandle: other.handle, parentBodyAt: parent, shape: (other.shapeType ? String(other.shapeType) : '?') });
          });
        }
        // also count colliders + bodies in the world for scale
        let nCol = 0, nBod = 0;
        w.forEachCollider(() => nCol++);
        w.forEachRigidBody(() => nBod++);
        return { nodeColliders: nodeHandles.size, contactsWithNonRope: hits.length, hits: hits.slice(0, 12), worldColliders: nCol, worldBodies: nBod };
      } catch (e) { return { error: String(e.message).slice(0, 300) }; }
    });
    record('contactCensus', census);
    say('P1e contact census: ' + JSON.stringify(census));

    // ── P1f: Defect 2 boundary test — drop world+ropes at menu ─────────
    // BOUNDARY, not a gate: no engine path destroys the world post-boot,
    // and the boot retry is bounded by design (stops once built), so no
    // menu rebuild is expected here. The ropes rebuild on the next fight
    // (phase 2 proves it). Pre-fix this also served as the deterministic
    // repro of "no menu retry exists at all".
    await safeEval(() => { try { window.BANNON_ROPES_RAPIER.drop(); window.__bpw = null; } catch (e) {} });
    say('P1f dropped ropes + world at menu (boundary test); polling 30 s...');
    const rebuildWatch = [];
    for (let i = 0; i < 6; i++) {
      await sleep(5000);
      const s = await safeEval(() => {
        try { const st = window.BANNON_ROPES_RAPIER.status(); return { built: st.built, ropes: st.ropes, rapierLive: st.rapierLive, hasWorld: !!window.__bpw }; }
        catch (e) { return { error: String(e.message).slice(0, 120) }; }
      });
      rebuildWatch.push({ atS: (i + 1) * 5, ...s });
      say('P1f +' + ((i + 1) * 5) + 's: ' + JSON.stringify(s));
      if (s.built) break;
    }
    record('dropWorldRebuildWatch', rebuildWatch);

    // ── P2: live fight — the real game loop stepping ─────────────────────
    const matchup = await selectAndFight(g, 'THEORY', 'BANNON');
    record('matchup', matchup);
    say('P2 matchup: ' + matchup);
    // spy on the dt the game loop actually passes to BPHYS.step
    await safeEval(() => {
      window.__stepDts = [];
      const s = window.BPHYS.step;
      window.BPHYS.step = function (dt) { if (window.__stepDts.length < 500) window.__stepDts.push(dt); return s.call(window.BPHYS, dt); };
    });
    const fightSamples = [];
    for (let i = 0; i < 4; i++) {
      await sleep(5000);
      const m = await safeEval(METRICS_FN);
      fightSamples.push({ atS: (i + 1) * 5, worst: m.worst });
      say('P2 fight +' + ((i + 1) * 5) + 's: worst rope ' + (m.worst && m.worst.rope) + ' adjY=' + (m.worst && m.worst.maxAdjY) + ' adjDev=' + (m.worst && m.worst.maxAdjDev) + ' disp=' + (m.worst && m.worst.maxDisp));
      try { await page.screenshot({ path: path.join(OUT, 'fight-' + (i + 1) * 5 + 's.png'), timeout: 60000 }); } catch (e) { log('WARN fight screenshot failed: ' + String(e.message).slice(0, 120)); }
    }
    const dts = await safeEval(() => {
      const d = window.__stepDts || [];
      if (!d.length) return { n: 0 };
      const s = d.slice().sort((a, b) => a - b);
      return { n: d.length, min: +s[0].toFixed(4), p50: +s[Math.floor(s.length / 2)].toFixed(4), max: +s[s.length - 1].toFixed(4), mean: +(d.reduce((a, b) => a + b, 0) / d.length).toFixed(4) };
    });
    record('fightStepDts', dts);
    record('fightSamples', fightSamples);
    say('P2 game-loop BPHYS.step dt: ' + JSON.stringify(dts));
    const lastFight = fightSamples[fightSamples.length - 1];
    if (lastFight && lastFight.worst) say('P2 worst rope final nodes: ' + JSON.stringify(lastFight.worst.pos));
  } finally {
    try { await g.browser.close(); } catch (_) {}
    try { g.srv.close(); } catch (_) {}
  }
  fs.writeFileSync(path.join(OUT, 'rope_fix_probe.json'), JSON.stringify(results, null, 2));
  say('\nprobe results in ' + path.join(OUT, 'rope_fix_probe.json'));
  process.exit(0);
})().catch((e) => { console.error('PROBE CRASH: ' + (e && e.stack || e)); process.exit(2); });
