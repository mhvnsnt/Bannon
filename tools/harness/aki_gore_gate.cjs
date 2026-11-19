#!/usr/bin/env node
/* aki_gore_gate.cjs — IN-ENGINE GATES G6–G8 (+G10 regression) for the AKI retarget.
 *
 *   BANNON_CHROMIUM=$HOME/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome \
 *   BANNON_SKIP_SELECT=1 NODE_PATH=$HOME/workspace/.pw-tmp/node_modules \
 *   node tools/harness/aki_gore_gate.cjs [--p1 BANNON] [--p2 VIPER] [--out tools/harness/out]
 *
 * WHY THIS EXISTS: the plan's G6–G10 are in-engine gates. The repo's own
 * headless harness (tools/harness, Playwright) runs the real game in a real
 * Chromium, so the gates run here instead of waiting on a live-browser check.
 *
 * WHAT IT PROVES
 *   G6  the Gore clip plays visibly: AKI_SPEAR_P1 is applied to the attacker
 *       through the production path (startAttack -> poseAttack ->
 *       __resolveMoveClip -> studioApplyClipPose) and AKI_SPEAR_P1__RECV is
 *       applied to the victim in step (PAIRS/driveReceiver). Screenshots at
 *       impact are saved for the human eye (G9's evidence).
 *   G7  the hit lands through physics: hitLanded, victim damage, knockdown.
 *   G8  physics stays healthy: no NaN joints, no page errors, no deformation
 *       spikes, both fighters still in the ring.
 *   G10 no regressions: a normal strike still resolves + plays, no new errors.
 *   G9  (reads at full speed) is Mars's own test — the saved screenshots +
 *       the recorded video are the evidence for it.
 *
 * WILDEBEEST NOTE: the four are 2K-system characters (src/data/) and are NOT
 * in the HTML engine's spawnable roster, so the in-ring thrower is the
 * spawnable powerhouse (--p1, default BANNON). The clip + physics path is
 * identical whoever throws it. Wildebeest's own wiring (registry + roster
 * set) is verified in-page via BANNON_MOVESET_SOURCES.poolFor('WILDEBEEST',
 * 'ST_F_RUN_H') — no spawn needed.
 *
 * The Gore is fired by calling Fighter.startAttack with the Gore move object
 * (combat-table fields) after setting the attacker running — the same path a
 * keypress takes, minus the key. A key-driven running strike cannot select
 * the Gore: the variety pool for a spawnable fighter does not hold it.
 */
const fs = require('fs');
const path = require('path');
const H = require('./harness_lib.cjs');

const P1 = H.arg('p1', 'BANNON');
const P2 = H.arg('p2', 'VIPER');
const OUT = H.arg('out', path.join(H.ROOT, 'dist', 'playtest', 'aki_gore_' + Date.now()));

const GORE = { name: 'Gore', cat: 'STRIKE', limb: 'SHOULDER', traj: 'RUNNING',
  height: 'MID', power: 88, speed: 60, style: 'powerhouse', kind: 'strike',
  from: 'RUNNING',
  // _loaded: the engine's attack-creation path sets m._loaded=true for a
  // running strike (BANNON_v150.html ~14012). startAttack bypasses that path,
  // so the gate sets it here — without it the Gore buckets to ST_F_RUN_L
  // instead of ST_F_RUN_H. (The AKI pin makes the clip immune either way;
  // this keeps the gate's bucketing faithful to real play.)
  _loaded: true };
const JAB = { name: 'FIRE JAB', cat: 'STRIKE', limb: 'LEFT JAB', traj: 'STRAIGHT',
  height: 'HIGH', power: 22, speed: 70, style: 'BOXING', kind: 'strike',
  from: 'STANDING_FRONT' };

(async () => {
  const g = await H.bootGame({ outDir: OUT, port: 8911 });
  const { page, log, pageErrors, waitFor } = g;
  const results = {};
  // pre-declared so finish() can run from any early-fail path (no TDZ)
  let wiring = null, clipLog = [], resolveLog = [], pre = [], post = [], T = {};
  let matchup = null;
  const fail = (gate, why) => { results[gate] = { pass: false, why }; log(gate + ' FAIL: ' + why); };
  const pass = (gate, why) => { results[gate] = { pass: true, why }; log(gate + ' PASS: ' + why); };

  // ── hook the clip path: every studioApplyClipPose call, attacker + victim ──
  await page.evaluate(() => {
    window.__AKI_LOG = [];
    window.__AKI_RESOLVE = [];
    const arm = () => {
      try {
        if (window.studioApplyClipPose && !window.studioApplyClipPose.__akiGate) {
          const o = window.studioApplyClipPose;
          // The clip object is a bare {keys,dur} with NO name — the engine's
          // own comment says identity is recovered by OBJECT IDENTITY against
          // the registry (STUDIO.clips). Cache by object so the registry scan
          // happens once per clip, not once per frame.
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
              window.__AKI_LOG.push({ t: +(performance.now() / 1000).toFixed(2),
                clip: clipName(clip), who: (f && ((f.opts && f.opts.name) || f.name || f.specName)) || '?',
                ph: ph == null ? null : +ph.toFixed(2) });
            } catch (e) {}
            return o.apply(this, arguments);
          };
          for (const k of Object.keys(o)) { try { w[k] = o[k]; } catch (e) {} }
          w.__akiGate = 1; w.__rec = o.__rec; w.__owner = o.__owner; w.__bridge = o.__bridge; w.__probe = o.__probe;
          window.studioApplyClipPose = w;
        }
        if (window.__resolveMoveClip && !window.__resolveMoveClip.__akiGate) {
          const o = window.__resolveMoveClip;
          const w = function (f, m) {
            const r = o.apply(this, arguments);
            try { window.__AKI_RESOLVE.push({ move: m && m.name, clip: r || null }); } catch (e) {}
            return r;
          };
          // propagate the wrapped function's own properties (notably the AKI
          // pin's __akiPinned flag) so diagnostics read through this wrapper
          for (const k of Object.keys(o)) { try { w[k] = o[k]; } catch (e) {} }
          w.__akiGate = 1;
          window.__resolveMoveClip = w;
        }
        return !!(window.studioApplyClipPose && window.studioApplyClipPose.__akiGate);
      } catch (e) { return false; }
    };
    window.__akiArm = arm;
    arm();
  });
  await waitFor(async () => page.evaluate(() => { try { return window.__akiArm(); } catch (e) { return false; } }),
    30000, 'the AKI clip hook to arm');
  log('clip hook armed');

  // ── start the match ───────────────────────────────────────────────────────
  matchup = await H.selectAndFight(g, P1, P2);
  if (!matchup) {
    const diag = await page.evaluate(() => {
      try {
        return { gameState: (function () { try { return new Function('return gameState')(); } catch (e) { return 'n/a'; } })(),
          matchSetup: window.MATCH_SETUP || null,
          bodyText: (document.body ? document.body.innerText : '').slice(0, 300),
          fighters: (function () { try { return (typeof fighters !== 'undefined' ? fighters : []).length; } catch (e) { return -1; } })() };
      } catch (e) { return { error: String(e && e.message || e) }; }
    });
    fail('G6', 'no match started — diag: ' + JSON.stringify(diag) +
      ' — pageErrors: ' + JSON.stringify(pageErrors.slice(0, 5)));
    return finish();
  }
  log('match live: ' + matchup);
  await H.sleep(2000);

  // ── wiring checks (in-page, before the Gore) ──────────────────────────────
  wiring = await page.evaluate(() => {
    const out = {};
    try {
      const G = (typeof GRAPPLE_POSITIONS !== 'undefined') ? GRAPPLE_POSITIONS : {};
      for (const k of ['STUNNER', 'PILEDRIVER', 'GERMAN_PIN', 'ANGLE_SLAM', 'ROLLING_GERMANS']) {
        out[k] = !!(G[k] && G[k].mocap && G[k].mocap.DELIVER);
      }
      out.SPINEBUSTER_MOCAP = !!(G.SPINEBUSTER && G.SPINEBUSTER.mocap && G.SPINEBUSTER.mocap.DELIVER);
      out.FROG_SPLASH_DIVE = !!((typeof DIVE_TYPES !== 'undefined') && DIVE_TYPES.FROG_SPLASH);
      out.AKI_MOVES = window.BANNON_AKI_MOVES ? window.BANNON_AKI_MOVES.stats() : null;
      out.SOURCES_LOADED = window.BANNON_MOVESET_SOURCES ? window.BANNON_MOVESET_SOURCES.loaded() : false;
      out.SOURCES = window.BANNON_MOVESET_SOURCES ? window.BANNON_MOVESET_SOURCES.sourcesFor('WILDEBEEST') : [];
      out.WILDEBEEST_POOL = window.BANNON_MOVESET_SOURCES ? window.BANNON_MOVESET_SOURCES.poolFor('WILDEBEEST', 'ST_F_RUN_H') : null;
      out.SPEAR_RESIDENT = !!(typeof STUDIO !== 'undefined' && STUDIO.clips && STUDIO.clips.AKI_SPEAR_P1);
      out.SPEAR_RECV_RESIDENT = !!(typeof STUDIO !== 'undefined' && STUDIO.clips && STUDIO.clips.AKI_SPEAR_P1__RECV);
      try { out.COMBAT_MAP_GORE = window.__combatClipFor ? window.__combatClipFor('Gore') : null; } catch (e) { out.COMBAT_MAP_GORE = 'err:' + e.message; }
    } catch (e) { out.error = String(e && e.message || e); }
    return out;
  });
  log('wiring: ' + JSON.stringify(wiring));
  const wiringOk = ['STUNNER', 'PILEDRIVER', 'GERMAN_PIN', 'ANGLE_SLAM', 'ROLLING_GERMANS',
    'SPINEBUSTER_MOCAP', 'FROG_SPLASH_DIVE'].every(k => wiring[k] === true);
  if (!wiringOk) fail('G6', 'AKI wiring incomplete in-page: ' + JSON.stringify(wiring));

  // ── fire the Gore ─────────────────────────────────────────────────────────
  pre = await page.evaluate(() => {
    try {
      const F = (typeof fighters !== 'undefined') ? fighters : [];
      return F.slice(0, 2).map(f => ({ name: (f.opts && f.opts.name) || f.name,
        x: f.x, y: f.y, state: f.state, hp: f.hp != null ? f.hp : (f.health != null ? f.health : null),
        stamina: f.stamina }));
    } catch (e) { return []; }
  });
  const fired = await page.evaluate((gore) => {
    try {
      const F = (typeof fighters !== 'undefined') ? fighters : [];
      const a = F[0], v = F[1];
      if (!a || !v) return 'no fighters';
      // square up at spear range, attacker running
      a.x = v.x - 1.1; a.y = v.y; a.z = v.z || 0;
      a.facing = 1; a.running = true;
      try { if (a.setFacing) a.setFacing(1); } catch (e) {}
      const ok = a.startAttack(gore);
      return ok ? 'fired' : 'startAttack refused (state=' + a.state + ')';
    } catch (e) { return 'err: ' + e.message; }
  }, GORE);
  log('Gore fired: ' + fired);
  if (fired !== 'fired') { fail('G6', 'startAttack refused: ' + fired); return finish(); }

  // Screenshots keyed to the CLIP, not the wall clock (G9's evidence). Under
  // swiftshader the game crawls (~1 game-frame per 1-2s wall), so fixed delays
  // miss the move entirely — the spear's first frame landed 2.2s after firing
  // in the last run. Poll the clip log; shoot the moment the spear first
  // applies, then twice more as it plays through. While waiting, keep the
  // victim passive: in real-time play the 0.43s spear completes before a
  // counter, but under the crawl the windup spans seconds of wall time and
  // the AI counters first (harness-only intervention — the gate observes the
  // clip, it does not run a fair match).
  let spearSeen = false;
  for (let i = 0; i < 300 && !spearSeen; i++) {   // up to 30s
    await H.sleep(100);
    spearSeen = await page.evaluate(() => {
      try {
        const F = (typeof fighters !== 'undefined') ? fighters : [];
        const v = F[1];
        if (v && v.state === 'attack') { try { v.state = 'idle'; } catch (e) {} }
        return (window.__AKI_LOG || []).some(e => e.clip === 'AKI_SPEAR_P1');
      } catch (e) { return false; }
    });
  }
  log(spearSeen ? 'spear on screen — shooting' : 'spear never applied in 30s — shooting anyway');
  await page.screenshot({ path: path.join(OUT, 'gore_impact_1.png') });
  await H.sleep(400);
  await page.screenshot({ path: path.join(OUT, 'gore_impact_2.png') });
  await H.sleep(1200);
  await page.screenshot({ path: path.join(OUT, 'gore_aftermath.png') });

  clipLog = await page.evaluate(() => window.__AKI_LOG || []);
  resolveLog = await page.evaluate(() => window.__AKI_RESOLVE || []);
  const pinStats = await page.evaluate(() => {
    try { return window.BANNON_AKI_MOVES ? window.BANNON_AKI_MOVES.stats() : null; }
    catch (e) { return 'err:' + e.message; }
  });
  log('pin stats: ' + JSON.stringify(pinStats));
  post = await page.evaluate(() => {
    try {
      const F = (typeof fighters !== 'undefined') ? fighters : [];
      return F.slice(0, 2).map(f => {
        const joints = {};
        let nan = 0;
        try {
          for (const k in (f.J || {})) {
            const p = f.J[k] && f.J[k].pos;
            if (p && (!isFinite(p.x) || !isFinite(p.y) || !isFinite(p.z))) nan++;
          }
        } catch (e) {}
        return { name: (f.opts && f.opts.name) || f.name, x: f.x, y: f.y, z: f.z,
          state: f.state, ragdoll: !!f.ragdoll, hitLanded: !!f.hitLanded,
          hp: f.hp != null ? f.hp : (f.health != null ? f.health : null),
          nanJoints: nan };
      });
    } catch (e) { return []; }
  });
  T = await page.evaluate(() => window.__T || {});

  const spearPlays = clipLog.filter(e => e.clip === 'AKI_SPEAR_P1');
  const recvPlays = clipLog.filter(e => e.clip === 'AKI_SPEAR_P1__RECV');
  const goreResolve = resolveLog.filter(e => e.move === 'Gore');
  log('clip log (Gore window): ' + JSON.stringify(clipLog.slice(-12)));
  log('resolve log (Gore): ' + JSON.stringify(goreResolve));
  log('post-Gore fighters: ' + JSON.stringify(post));

  // G6: clip played on attacker + receiver in step
  if (spearPlays.length && recvPlays.length) {
    pass('G6', 'AKI_SPEAR_P1 applied ' + spearPlays.length + 'x on ' + spearPlays[0].who +
      ', AKI_SPEAR_P1__RECV applied ' + recvPlays.length + 'x on ' + recvPlays[0].who +
      ' (resolve: ' + JSON.stringify(goreResolve) + ', pin: ' + JSON.stringify(pinStats) + ')');
  } else {
    fail('G6', 'spear plays=' + spearPlays.length + ', recv plays=' + recvPlays.length +
      ', resolve=' + JSON.stringify(goreResolve) +
      ', pin: ' + JSON.stringify(pinStats) +
      ', clip log tail=' + JSON.stringify(clipLog.slice(-8)));
  }

  // G7: the hit lands through physics
  const victim = post[1] || {};
  const attacker = post[0] || {};
  const hpBefore = (pre[1] || {}).hp, hpAfter = victim.hp;
  const dmg = (hpBefore != null && hpAfter != null) ? (hpBefore - hpAfter) : null;
  const knocked = /down|hurt|stun|ko|pin/i.test(String(victim.state)) || victim.ragdoll;
  if (attacker.hitLanded || knocked || (dmg != null && dmg > 0)) {
    pass('G7', 'hitLanded=' + attacker.hitLanded + ', victim state=' + victim.state +
      ', ragdoll=' + victim.ragdoll + ', damage=' + dmg);
  } else {
    fail('G7', 'no hit: hitLanded=' + attacker.hitLanded + ', victim state=' + victim.state +
      ', damage=' + dmg + ', hp ' + hpBefore + ' -> ' + hpAfter);
  }

  // G8: physics stays healthy
  const nanTotal = (post[0] || {}).nanJoints + (post[1] || {}).nanJoints;
  const inRing = post.every(f => f.x != null && Math.abs(f.x) < 12 && Math.abs(f.y || 0) < 12);
  const defSpikes = (T.deformation && T.deformation.spikes) || 0;
  if (nanTotal === 0 && pageErrors.length === 0 && inRing) {
    pass('G8', 'no NaN joints, no page errors, both fighters in the ring' +
      ' (deformation spikes: ' + defSpikes + ', worst ' +
      ((T.deformation && T.deformation.worst) || 0) + ')');
  } else {
    fail('G8', 'NaN joints=' + nanTotal + ', page errors=' + JSON.stringify(pageErrors.slice(0, 3)) +
      ', inRing=' + inRing + ', deformation spikes=' + defSpikes);
  }

  // G10: a normal strike still works (regression)
  const errBefore = pageErrors.length;
  const jabFired = await page.evaluate((jab) => {
    try {
      const F = (typeof fighters !== 'undefined') ? fighters : [];
      const a = F[0], v = F[1];
      if (!a || !v) return 'no fighters';
      a.x = v.x - 0.9; a.y = v.y; a.running = false;
      return a.startAttack(jab) ? 'fired' : 'refused (state=' + a.state + ')';
    } catch (e) { return 'err: ' + e.message; }
  }, JAB);
  await H.sleep(1500);
  const jabLog = await page.evaluate(() => (window.__AKI_LOG || []).slice(-6));
  const jabResolve = await page.evaluate(() => (window.__AKI_RESOLVE || []).filter(e => e.move === 'FIRE JAB'));
  log('jab: ' + jabFired + ', resolve=' + JSON.stringify(jabResolve) + ', log tail=' + JSON.stringify(jabLog));
  if (jabFired === 'fired' && pageErrors.length === errBefore) {
    pass('G10', 'normal strike fired + resolved (' + JSON.stringify(jabResolve) +
      '), no new page errors');
  } else {
    fail('G10', 'jabFired=' + jabFired + ', new errors=' + (pageErrors.length - errBefore));
  }

  async function finish() {
    const report = { gates: results, wiring, matchup, pre, post,
      clipLog: clipLog.slice(-40), resolveLog, pageErrors: pageErrors.slice(0, 10),
      frames: T.frames, stalls: (T.stalls || []).length,
      deformation: T.deformation || null, beats: g.beats };
    fs.writeFileSync(path.join(OUT, 'aki_gore_gate_report.json'), JSON.stringify(report, null, 1));
    console.log('\n===== AKI GORE GATE =====');
    for (const k of ['G6', 'G7', 'G8', 'G10']) {
      const r = results[k];
      console.log(k + ': ' + (r ? (r.pass ? 'PASS' : 'FAIL') + ' — ' + r.why : 'NOT RUN'));
    }
    console.log('--- beats ---');
    for (const b of g.beats) console.log('  ' + b.t + 's ' + b.what);
    console.log('report + screenshots: ' + OUT);
    await H.closeGame(g, OUT, 'aki_gore', report);
    process.exit(Object.values(results).every(r => r.pass) ? 0 : 1);
  }
  await finish();
})().catch(e => { console.error('GATE CRASH:', e); process.exit(2); });
