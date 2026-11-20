#!/usr/bin/env node
/* probe_nofreeze_delivery.cjs — does a mocap grapple delivery complete when
 * the gate NEVER freezes game-time and NEVER screenshots?
 *
 * Every gate drive (runs 5-6) ends at ph ~0.48 with the attacker idle,
 * deliverType still 'slam', no grabber, no error — deterministically,
 * including retries. The one variable every interrupted drive shares is
 * the _1/_2 screenshot FREEZE (TUNE.timeScale=0): the interruption always
 * lands 2-3s after the _2 unfreeze. This probe removes the freeze (and
 * the screenshots) entirely: drive the base once, poll the clip log +
 * the attacker's state for up to 240s, and report the max phase reached
 * and HOW the delivery ended (normal: idle + deliverType null after
 * t>=dur; interrupted: idle + deliverType 'slam' at ph < 1).
 *
 *   BANNON_CHROMIUM=$HOME/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome \
 *   BANNON_SKIP_SELECT=1 BANNON_NO_VIDEO=1 BANNON_RAPIER_LOCAL=1 \
 *   NODE_PATH=$HOME/workspace/.pw-tmp/node_modules \
 *   node tools/harness/probe_nofreeze_delivery.cjs [--out <dir>]
 */
const fs = require('fs');
const path = require('path');
const H = require('./harness_lib.cjs');

const OUT = H.arg('out', '/home/hatch/workspace/bannon-variants-frames/probe-nofreeze');
fs.mkdirSync(OUT, { recursive: true });

(async () => {
  const g = await H.bootGame({ outDir: OUT, port: 8913 });
  const { page, log, waitFor } = g;
  const say = (m) => { log(m); try { console.log('[probe] ' + m); } catch (e) {} };

  await page.evaluate(() => {
    window.__VAR_LOG = [];
    const arm = () => {
      try {
        if (window.studioApplyClipPose && !window.studioApplyClipPose.__varGate) {
          const o = window.studioApplyClipPose;
          const nameCache = new Map();
          const clipName = (clip) => {
            if (nameCache.has(clip)) return nameCache.get(clip);
            let name = null;
            try {
              const C = (typeof STUDIO !== 'undefined' && STUDIO.clips) ? STUDIO.clips : null;
              if (C) for (const k in C) { if (C[k] === clip) { name = k; break; } }
            } catch (e) {}
            nameCache.set(clip, name);
            return name;
          };
          const w = function (f, clip, ph, wt) {
            try {
              window.__VAR_LOG.push({ t: +(performance.now() / 1000).toFixed(2),
                clip: clipName(clip),
                who: (f && ((f.opts && f.opts.name) || f.name || f.specName)) || '?',
                ph: ph == null ? null : +ph.toFixed(2) });
            } catch (e) {}
            return o.apply(this, arguments);
          };
          for (const k of Object.keys(o)) { try { w[k] = o[k]; } catch (e) {} }
          w.__varGate = 1;
          window.studioApplyClipPose = w;
        }
        return !!(window.studioApplyClipPose && window.studioApplyClipPose.__varGate);
      } catch (e) { return false; }
    };
    window.__varArm = arm;
    arm();
  });
  await waitFor(async () => page.evaluate(() => { try { return window.__varArm(); } catch (e) { return false; } }),
    30000, 'the clip hook to arm');
  say('clip hook armed');
  await waitFor(async () => page.evaluate(() => {
    try {
      return !!(window.BANNON_VARIANT_MOVES && window.BANNON_AKI_MOVES &&
        window.BANNON_MOVESET_SOURCES && window.BANNON_MOVE_LIBRARY);
    } catch (e) { return false; }
  }), 60000, 'the late bricks to load');
  say('late bricks present');

  const matchup = await H.selectAndFight(g, 'WILDEBEEST', 'VIPER');
  say('match live: ' + matchup);
  const glbBound = await waitFor(async () => page.evaluate(() => {
    try {
      const F = (typeof fighters !== 'undefined') ? fighters : [];
      return F.length >= 2 && !!(F[0] && F[0].model) && !!(F[1] && F[1].model);
    } catch (e) { return false; }
  }), 600000, "both fighters' GLB models to bind");
  say('GLB bound: ' + glbBound);
  if (!glbBound) { console.log('PROBE ABORT: no GLB bind'); process.exit(2); }

  // ── fire the base drive (same as the gate, minus screenshots/freeze) ──
  const logLen0 = await page.evaluate(() => (window.__VAR_LOG || []).length);
  const fired = await page.evaluate(() => {
    try {
      const F = (typeof fighters !== 'undefined') ? fighters : [];
      const a = F[0], v = F[1];
      if (!a || !v) return 'no fighters';
      for (const f of [a, v]) {
        f.state = 'idle'; f.stateTime = 0; f.ragdoll = false; f.invuln = 0;
        f.stamina = 100; f.grappling = false; f.grappleStage = 0;
        f.grabTarget = null; f.grabbedBy = null; f.hitLanded = false;
        f.grapplePos = null;
      }
      a.x = v.x - 0.8; a.y = v.y; a.z = v.z || 0;
      a.facing = 1; a.running = false;
      try { if (a.setFacing) a.setFacing(1); } catch (e) {}
      const L = window.BANNON_MOVE_LIBRARY;
      const mv = L ? L.all().find(x => x && x.name === 'Chokeslam') : null;
      if (!mv) return 'no library move Chokeslam';
      if (!a.startGrab()) return 'startGrab refused (a.state=' + a.state + ', v.state=' + v.state + ')';
      a.grapplePos = mv.pos;
      a.grappleStage = 2;
      a._explicitMove = true;
      const ok = window.execGrappleMove(a, mv);
      return ok ? 'fired' : 'execGrappleMove refused';
    } catch (e) { return 'err: ' + e.message; }
  });
  say('base fired: ' + fired);
  if (fired !== 'fired') { console.log('PROBE ABORT: ' + fired); process.exit(2); }

  // ── poll for 240s: max phase + state transitions, NO freeze, NO shots ──
  const trace = [];
  let lastState = null, maxPh = 0, lastPhAt = null;
  const t0 = Date.now();
  for (let i = 0; i < 2400; i++) {
    await H.sleep(100);
    const s = await page.evaluate((from) => {
      try {
        const F = (typeof fighters !== 'undefined') ? fighters : [];
        const a = F[0], v = F[1];
        const win = (window.__VAR_LOG || []).slice(from).filter(e => e.clip === 'WRESTLING_CHOKESLAM');
        let mx = 0;
        for (const e of win) if (e.ph != null && e.ph > mx) mx = e.ph;
        const nm = (f) => (f && ((f.opts && f.opts.name) || f.name || f.specName)) || null;
        return { maxPh: mx, n: win.length,
          aState: a ? a.state : '?', aST: a ? +(a.stateTime || 0).toFixed(2) : null,
          aDeliverType: a ? (a.deliverType || null) : null,
          aGrabbedBy: a && a.grabbedBy ? nm(a.grabbedBy) : null,
          aStage: a ? a.grappleStage : null,
          vState: v ? v.state : '?', vHp: v ? v.hp : null,
          errLog: (window.__ERRLOG || []).slice(-3) };
      } catch (e) { return { error: String(e && e.message || e) }; }
    }, logLen0);
    if (s.maxPh != null && s.maxPh > maxPh) { maxPh = s.maxPh; lastPhAt = +((Date.now() - t0) / 1000).toFixed(1); }
    if (s.aState && s.aState !== lastState) {
      trace.push({ at: +((Date.now() - t0) / 1000).toFixed(1), ...s });
      lastState = s.aState;
    }
    // stop early once the delivery has ended AND 10s have passed since the
    // last clip application (the outcome is decided by then)
    if (i > 100 && s.aState !== 'deliver' && s.aState !== 'grab' &&
        lastPhAt != null && (Date.now() - t0) / 1000 - lastPhAt > 10) break;
  }
  const end = await page.evaluate(() => {
    try {
      const F = (typeof fighters !== 'undefined') ? fighters : [];
      const a = F[0], v = F[1];
      return { attacker: a ? { state: a.state, deliverType: a.deliverType || null, grappleStage: a.grappleStage } : null,
        victim: v ? { state: v.state, hp: v.hp } : null,
        errLog: (window.__ERRLOG || []).slice(-5) };
    } catch (e) { return { error: String(e && e.message || e) }; }
  });
  const winLog = await page.evaluate((from) => (window.__VAR_LOG || []).slice(from), logLen0);
  const fam = {};
  for (const e of winLog) if (e.clip && e.clip.indexOf('CHOKESLAM') !== -1) fam[e.clip] = (fam[e.clip] || 0) + 1;
  const report = { fired, maxPh, lastPhAt, trace, end, family: fam,
    windowEntries: winLog.length, elapsedSec: +((Date.now() - t0) / 1000).toFixed(1) };
  fs.writeFileSync(path.join(OUT, 'probe_nofreeze_report.json'), JSON.stringify(report, null, 1));
  say('maxPh=' + maxPh + ' (last at ' + lastPhAt + 's) family=' + JSON.stringify(fam));
  say('end: ' + JSON.stringify(end));
  say('trace: ' + JSON.stringify(trace));
  const completed = maxPh >= 0.99 || (end.attacker && end.attacker.deliverType === null && maxPh > 0.75);
  console.log('\n===== NO-FREEZE PROBE =====');
  console.log('max phase reached: ' + maxPh);
  console.log('delivery: ' + (completed ? 'COMPLETED (reached the late phase / ended normally)' : 'INTERRUPTED (stopped below ph 0.75 with deliverType still set)') + ' — end state: ' + JSON.stringify(end.attacker));
  console.log('report: ' + path.join(OUT, 'probe_nofreeze_report.json'));
  await H.closeGame(g, OUT, 'probe_nofreeze', report);
  process.exit(0);
})().catch(e => { console.error('PROBE CRASH:', e); process.exit(2); });
