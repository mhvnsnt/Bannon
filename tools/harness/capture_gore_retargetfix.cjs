// capture_gore_retargetfix.cjs — Gore re-capture for the RETARGET FIX lane
// (branch muse/web-upgrade-retargetfix). Same posed-capture design as the
// coordinator's capture_gore.cjs (WILDEBEEST vs BANNON, AKI_SPEAR_P1 +
// AKI_SPEAR_P1__RECV, 15 phases, contact 0.42, FREECAM locked) with three
// confound fixes the diagnosis proved necessary (probe 2026-11-20):
//   1. AI DISABLED during the posed capture: the gore2 run had P2 going
//      walk->attack at phase 0.28 and P1 idle->flinch->stumble from 0.49,
//      so the AI was fighting the posed clip. The pose-driver tick now
//      forces both fighters back to 'idle' every 50ms (same pattern as
//      tools/harness/aki_gore_gate.cjs line ~210) and clears ragdoll +
//      airLift before posing. v2 (2026-11-20): the first retargetfix run
//      still leaked states the allowlist missed (stagger/block/pinnedDown/
//      pinCover) and the pin system fired mid-capture, so the tick now
//      forces EVERY non-'idle' state to 'idle' — no allowlist to go stale.
//   2. SETTLE-WAIT per phase: the VM runs at ~0.9fps and the fixed 900ms
//      sleep was less than one engine frame, so the springs never
//      converged and the pelvis log read the PREVIOUS phase's pose. Each
//      phase now polls J.pelvis.pos vs J.pelvis.tgt until within 0.05m
//      (or a 15s timeout) before screenshotting, and logs tgt/pos/
//      worldJoint pelvis so the log shows what the clip asked for, what
//      the spring reached, and what the body actually shows.
//   3. RAGDOLL CLEAR before posing (P2 started the gore2 capture DOWN on
//      the mat, pelvis -0.06, because a ragdoll from the entrance skip
//      was still active).
//   4. RECEIVER KEPT VISIBLE (v2): the first retargetfix run pushed the
//      receiver's root to rx 2.75, into the corner, where the ring post
//      hid the sell from f10 on. The post-contact push now stops at 2.45.
//   5. PROCEDURAL-BODY PROBE (v2): the first run showed a tan/unattired
//      figure for one frame (f13, phase 0.91) — possibly the procedural
//      body peeking through during the fastest pose transition. Each phase
//      now logs whether any procedural segment is visible, so a recurrence
//      is identified, not guessed at.
// Run on the Oracle VM (capture stack already there). The script lives in
// /home/ubuntu/bannon-capture/ next to the coordinator's capture_gore.cjs;
// BANNON_REPO points at the VM repo copy (/home/ubuntu/bannon-capture/repo):
//   cd /home/ubuntu/bannon-capture && BANNON_REPO=/home/ubuntu/bannon-capture/repo \
//   BANNON_OUT=/home/ubuntu/bannon-capture/visuals/gore-retargetfix \
//   BANNON_CHROMIUM=$HOME/.cache/ms-playwright/chromium-1228/chrome-linux64/chrome \
//   NODE_PATH=/home/ubuntu/bannon-capture/node_modules BANNON_RAPIER_LOCAL=1 \
//   BANNON_NO_VIDEO=1 BANNON_SKIP_SELECT=1 /home/ubuntu/node20/bin/node capture_gore_retargetfix.cjs
// Output: $BANNON_OUT/gore-fNN.png (stitch later with ffmpeg).
const path = require('path');
const fs = require('fs');
const ROOT = process.env.BANNON_REPO || '/home/hatch/workspace/bannon-upgrade-retargetfix';
const { bootGame, selectAndFight, sleep, closeGame } = require(path.join(ROOT, 'tools/harness/harness_lib.cjs'));
const OUT = process.env.BANNON_OUT || '/home/hatch/workspace/bannon-upgrade-retargetfix/visuals/gore-retargetfix';
const PORT = 8917;
fs.mkdirSync(OUT, { recursive: true });

// CDP screenshot: page.screenshot() stalls on "waiting for fonts to load..." under CPU
// load (3x60s timeouts, 2026-11-19) — Page.captureScreenshot via CDP does not wait
// for fonts. Created after boot (needs the page); wrapped in a 90s race per attempt.
let CDP = null;
const shot = async (name) => {
  for (let a = 0; a < 3; a++) {
    try {
      const { data } = await Promise.race([
        CDP.send('Page.captureScreenshot', { format: 'png' }),
        new Promise((_, rej) => setTimeout(() => rej(new Error('cdp screenshot timeout 90s')), 90000)),
      ]);
      fs.writeFileSync(path.join(OUT, name), Buffer.from(data, 'base64'));
      console.log('SHOT ' + name); return true;
    }
    catch (e) { console.log('WARN shot attempt ' + (a + 1) + ' failed ' + name + ': ' + String(e.message).slice(0, 120)); await sleep(3000); }
  }
  console.log('WARN shot FAILED 3x ' + name); return false;
};
const CONTACT = 0.42;
// 15 phases, contact (0.42) included — same list as the coordinator's capture.
const PHASES = [0, 0.07, 0.14, 0.21, 0.28, 0.35, 0.42, 0.49, 0.56, 0.63, 0.70, 0.77, 0.84, 0.91, 1.0];
const lerp = (a, b, t) => a + (b - a) * t;

(async () => {
  const g = await bootGame({ port: PORT, outDir: OUT, vw: 1024, vh: 640 });
  const { page, log, waitFor } = g;
  CDP = await page.context().newCDPSession(page);
  // GLB wait (Mars 2026-11-19 ~20:04): never pose/screenshot before the real
  // models are loaded — a rigged GLB has f.model.userData.mapped.length >= 10
  // (models_verify.cjs); a procedural body has no mapped array.
  const waitForGLBs = async (label, timeoutMs = 120000) => {
    const t0 = Date.now();
    while (Date.now() - t0 < timeoutMs) {
      const st = await page.evaluate(() => {
        try {
          const F = (typeof fighters !== 'undefined') ? fighters : (window.FIGHTERS || []);
          return F.slice(0, 2).map(f => {
            try {
              const ud = (f.model && f.model.userData) || {};
              return { name: (f.opts && f.opts.name) || f.name || '?', mapped: Array.isArray(ud.mapped) ? ud.mapped.length : 0, hasModel: !!f.model };
            } catch (e) { return { name: '?', mapped: -1, hasModel: false }; }
          });
        } catch (e) { return []; }
      });
      if (st.length >= 2 && st.every(s => s.mapped >= 10)) {
        console.log('GLBs ready (' + label + '): ' + JSON.stringify(st) + ' in ' + ((Date.now() - t0) / 1000).toFixed(1) + 's');
        return true;
      }
      await sleep(3000);
    }
    console.log('WARN GLBs NOT ready after ' + (timeoutMs / 1000) + 's (' + label + ') — posing anyway, models may be procedural');
    return false;
  };

  const matchup = await selectAndFight(g, 'WILDEBEEST', 'BANNON');
  console.log('match: ' + matchup);
  const spawned = await page.evaluate(() => {
    try { return (typeof fighters !== 'undefined' ? fighters : []).slice(0, 2).map(f => { try { return (f.opts && f.opts.name) || f.name || f.specName || '?'; } catch (e) { return '?'; } }); }
    catch (e) { return []; }
  });
  console.log('spawned: ' + JSON.stringify(spawned));
  if (!spawned[0] || !/WILDEBEEST/i.test(String(spawned[0]))) {
    console.log('WARN P1 is not Wildebeest — posing anyway, model will be wrong; see report');
  }
  await sleep(3000);
  await waitForGLBs('gore-spawn');

  // Skip entrances FIRST (first run shot all 15 phases during entrances: the
  // entrance layer overrode the poses and the camera swept). The chip sets
  // __SEQ_SKIP_ALL + BANNON_WALKOUT.skip(); the sequence ends with the bell.
  const skipped = await page.evaluate(() => {
    try {
      const chip = document.getElementById('bannonSeqSkipAll');
      if (chip) { chip.click(); return 'clicked chip'; }
      window.__SEQ_SKIP_ALL = true;
      try { if (window.BANNON_WALKOUT && window.BANNON_WALKOUT.skip) window.BANNON_WALKOUT.skip(); } catch (e) {}
      return 'no chip, set flag directly';
    } catch (e) { return 'ERR ' + String(e.message).slice(0, 80); }
  });
  console.log('skip entrances: ' + skipped);
  const bellOk = await waitFor(async () => page.evaluate(() => !document.getElementById('bannonSeqSkipAll')), 60000, 'entrances skipped');
  console.log('entrances skipped (chip gone): ' + bellOk);
  await sleep(3000);
  // Lock the camera (documented harness hook, BANNON_v150.html ~line 13235):
  // FREECAM on + null target so the orbit stays FIXED on the run line instead
  // of tracking a fighter. Do NOT call freecamEnter() — it hides the ring +
  // the other fighter. Set the fields directly.
  await page.evaluate(() => {
    try {
      window.FREECAM.on = true;
      window.FREECAM.tx = 0.3; window.FREECAM.ty = 1.0; window.FREECAM.tz = 0;
      window.FREECAM.yaw = 0.6; window.FREECAM.pitch = 0.15; window.FREECAM.dist = 7;
      window.freecamTarget = () => null;
    } catch (e) {}
  });
  console.log('camera locked (FREECAM on, fixed orbit)');

  // Resolve the clips in-page (studio registry, lazy loader, or direct fetch).
  const clipsOk = await page.evaluate(async () => {
    async function resolve(name) {
      try { if (window.__studioClip) { const c = window.__studioClip(name); if (c && c.keys) return true; } } catch (e) {}
      try { if (window.loadClipFor) { window.loadClipFor(name); } } catch (e) {}
      await new Promise(r => setTimeout(r, 1500));
      try { if (window.__studioClip) { const c = window.__studioClip(name); if (c && c.keys) return true; } } catch (e) {}
      try {
        const r = await fetch('/assets/moves/clips/' + name + '.json');
        const j = await r.json();
        if (typeof STUDIO !== 'undefined') { STUDIO.clips = STUDIO.clips || {}; STUDIO.clips[name] = j; return !!(j && j.keys); }
      } catch (e) {}
      return false;
    }
    const a = await resolve('AKI_SPEAR_P1');
    const b = await resolve('AKI_SPEAR_P1__RECV');
    return { p1: a, recv: b };
  });
  console.log('clips: ' + JSON.stringify(clipsOk));
  if (!clipsOk.p1 || !clipsOk.recv) { console.log('FATAL clips did not resolve'); process.exitCode = 1; }

  // Pose driver: re-applies the current phase every 50ms so idle/AI posing can't
  // fight the clip pose (the engine's own pose layers also stand down within
  // 120ms/60ms of f._clipDriveAt, which studioApplyClipPose stamps). RETARGET
  // FIX: the tick ALSO forces both fighters back to 'idle' (AI off) and clears
  // ragdoll/airLift, so nothing but the clip drives the pose.
  await page.evaluate(() => {
    window.__GORE = { pa: 0, pr: -1, ax: -2.2, rx: 2.2 };
    window.__GORE_CLIPS = {
      p1: window.__studioClip ? window.__studioClip('AKI_SPEAR_P1') : STUDIO.clips['AKI_SPEAR_P1'],
      recv: window.__studioClip ? window.__studioClip('AKI_SPEAR_P1__RECV') : STUDIO.clips['AKI_SPEAR_P1__RECV'],
    };
    // v2: no state allowlist — the tick forces EVERY non-'idle' state back
    // (the first run leaked stagger/block/pinnedDown/pinCover through the list).
    window.__GORE_TICK = setInterval(() => {
      try {
        const F = (typeof fighters !== 'undefined') ? fighters : [];
        const G = window.__GORE, C = window.__GORE_CLIPS;
        if (!F[0] || !C.p1) return;
        for (const f of F.slice(0, 2)) {
          if (!f) continue;
          if (f.ragdoll) f.ragdoll = false;
          if (f.airLift) f.airLift = 0;
          if (f.state !== 'idle') f.state = 'idle';
        }
        window.studioApplyClipPose(F[0], C.p1, G.pa, 1);
        F[0].x = G.ax; F[0].z = 0; F[0].vx = 0; F[0].vz = 0;
        if (F[1]) {
          F[1].x = G.rx; F[1].z = 0; F[1].vx = 0; F[1].vz = 0;
          if (G.pr >= 0 && C.recv) window.studioApplyClipPose(F[1], C.recv, G.pr, 1);
        }
      } catch (e) {}
    }, 50);
  });
  console.log('pose driver installed (AI off, ragdoll cleared)');

  // Settle probe: pelvis spring target vs position vs world joint, for both
  // fighters, plus the clip's own pelvis height at the current phase (from
  // the clip keys, lerped) so the log shows clip vs spring vs body. Also
  // reports whether any PROCEDURAL body segment is visible (v2: a tan
  // unattired figure flashed for one frame in the first run — this names it).
  const probePelvis = async () => page.evaluate(() => {
    try {
      const F = (typeof fighters !== 'undefined') ? fighters : [];
      const G = window.__GORE, C = window.__GORE_CLIPS;
      const procVisible = (f) => {
        try {
          if (!f) return null;
          if (f._bmesh && f._bmesh.visible) return 'bmesh';
          if (f.seg) {
            for (const k in f.seg) {
              if (k === 'aura') continue;
              const m = f.seg[k];
              if (!m) continue;
              if (Array.isArray(m)) { for (const x of m) { if (x && x.visible) return 'seg:' + k; } }
              else if (m.visible) return 'seg:' + k;
            }
          }
          return 'none';
        } catch (e) { return 'err'; }
      };
      const clipPelvis = (clip, ph) => {
        try {
          if (!clip || !clip.keys || ph < 0) return null;
          const t = ph * clip.dur;
          const ks = clip.keys;
          if (t <= ks[0].t) return +ks[0].pose.pelvis[1].toFixed(3);
          if (t >= ks[ks.length - 1].t) return +ks[ks.length - 1].pose.pelvis[1].toFixed(3);
          for (let i = 0; i < ks.length - 1; i++) {
            if (t >= ks[i].t && t <= ks[i + 1].t) {
              const u = (t - ks[i].t) / (ks[i + 1].t - ks[i].t || 1);
              return +((ks[i].pose.pelvis[1] * (1 - u) + ks[i + 1].pose.pelvis[1] * u).toFixed(3));
            }
          }
          return null;
        } catch (e) { return null; }
      };
      const one = (f, clip, ph) => {
        if (!f) return null;
        let tgt = null, pos = null, wj = null;
        try { if (f.J && f.J.pelvis) { tgt = +f.J.pelvis.tgt.y.toFixed(3); pos = +f.J.pelvis.pos.y.toFixed(3); } } catch (e) {}
        try { if (f.worldJoint) { const j = f.worldJoint('pelvis'); if (j) wj = +j.y.toFixed(3); } } catch (e) {}
        return { state: f.state, ragdoll: !!f.ragdoll, clip: clipPelvis(clip, ph), tgt, pos, wj, proc: procVisible(f) };
      };
      return { p1: one(F[0], C.p1, G.pa), p2: one(F[1], C.recv, G.pr) };
    } catch (e) { return { p1: null, p2: null }; }
  });
  // Settle-wait: poll until both pelvis springs are within 0.05m of their
  // targets (or 15s timeout). At ~0.9fps the old fixed 900ms sleep was less
  // than one engine frame, so the gore2 pelvis log read the previous phase.
  const settle = async (timeoutMs = 15000) => {
    const t0 = Date.now();
    let last = null;
    while (Date.now() - t0 < timeoutMs) {
      last = await probePelvis();
      const ok1 = last.p1 && last.p1.tgt != null && last.p1.pos != null && Math.abs(last.p1.pos - last.p1.tgt) < 0.05;
      const ok2 = !last.p2 || last.p2.tgt == null || last.p2.pos == null || Math.abs(last.p2.pos - last.p2.tgt) < 0.05;
      if (ok1 && ok2) return { settled: true, ms: Date.now() - t0, probe: last };
      await sleep(1000);
    }
    return { settled: false, ms: Date.now() - t0, probe: last };
  };

  for (let i = 0; i < PHASES.length; i++) {
    const p = PHASES[i];
    const ax = p <= CONTACT ? lerp(-2.2, 1.7, p / CONTACT) : lerp(1.7, 2.05, (p - CONTACT) / (1 - CONTACT));
    const rx = p <= CONTACT ? 2.2 : lerp(2.2, 2.45, (p - CONTACT) / (1 - CONTACT));
    const pr = p < CONTACT ? -1 : (p - CONTACT) / (1 - CONTACT);
    await page.evaluate(({ p, ax, rx, pr }) => {
      window.__GORE.pa = p; window.__GORE.ax = ax; window.__GORE.rx = rx; window.__GORE.pr = pr;
    }, { p, ax, rx, pr });
    const st = await settle();
    // Clean the screenshot moment: force idle + re-stamp the clip poses once
    // more so a state the AI set between ticks can't leak into the frame.
    await page.evaluate(() => {
      try {
        const F = (typeof fighters !== 'undefined') ? fighters : [];
        const G = window.__GORE, C = window.__GORE_CLIPS;
        for (const f of F.slice(0, 2)) { if (f && f.state !== 'idle') f.state = 'idle'; }
        if (F[0] && C.p1) window.studioApplyClipPose(F[0], C.p1, G.pa, 1);
        if (F[1] && G.pr >= 0 && C.recv) window.studioApplyClipPose(F[1], C.recv, G.pr, 1);
      } catch (e) {}
    });
    await sleep(200);
    const name = 'gore-f' + String(i).padStart(2, '0') + '.png';
    const ok = await shot(name);
    if (ok) {
      const q = st.probe;
      const fmt = (x) => x ? ('clip=' + x.clip + ' tgt=' + x.tgt + ' pos=' + x.pos + ' wj=' + x.wj + ' [' + x.state + '] proc=' + x.proc) : 'n/a';
      console.log('  phase=' + p + ' ax=' + ax.toFixed(2) + ' rx=' + rx.toFixed(2) + ' pr=' + (pr < 0 ? '-' : pr.toFixed(2)) +
        ' settled=' + st.settled + ' in ' + (st.ms / 1000).toFixed(1) + 's | P1 ' + fmt(q.p1) + ' | P2 ' + fmt(q.p2));
    }
  }

  await page.evaluate(() => { try { clearInterval(window.__GORE_TICK); } catch (e) {} });
  const shots = fs.readdirSync(OUT).filter(f => f.endsWith('.png'));
  await closeGame(g, OUT, 'gore-retargetfix', { shots, phases: PHASES, matchup });
  console.log('DONE shots=' + shots.length);
})().catch(e => { console.error('FATAL: ' + (e && e.stack || e)); process.exit(1); });
