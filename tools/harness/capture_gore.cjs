// capture_gore.cjs — Gore on Wildebeest, phase-posed video (Gore-first, Mars 2026-11-19 ~19:05).
// Live capture cannot catch a 0.43s move at ~1fps SwiftShader (G9), so this poses BOTH
// fighters directly from the real No Mercy clip data in the REAL Bannon engine, one phase
// at a time, screenshots each phase, and the frames are stitched into video afterwards.
//   Attacker: WILDEBEEST, clip AKI_SPEAR_P1 (No Mercy 0x3BBA, 26 frames, 0.4333s)
//   Receiver: BANNON, clip AKI_SPEAR_P1__RECV (No Mercy 0x3BB9, 12 frames, 0.2s — the
//             generic impact reaction; No Mercy has NO dedicated P2 victim clip for Spear)
//   Contact at attacker phase ~0.42 (frames 10-13: pelvis 0.75->0.37m, lean +0.15->+0.42).
//   Root motion is engine-driven (converter v1 dropped OM-x/z), so the script moves the
//   attacker's root along the run line while the clip poses the body — the BODY POSE is
//   real clip data at every frame; only the travel is staged.
// FIX 2026-11-20 (first run shot all 15 phases DURING entrances — the entrance layer
// overrode the poses and the camera swept): the script now SKIPS the entrances
// (#bannonSeqSkipAll chip -> __SEQ_SKIP_ALL + BANNON_WALKOUT.skip, waits for the bell)
// and LOCKS the camera with the documented harness hook (window.FREECAM.on=true +
// window.freecamTarget=()=>null, fixed orbit on the run line) BEFORE posing. Each phase
// also logs both fighters' pelvis heights — the attacker's pelvis must DROP through the
// run (0.75m -> 0.37m at contact) or the clip pose isn't driving the model.
// Run AFTER the before/after capture (one Chromium at a time):
//   BANNON_CHROMIUM=$HOME/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome \
//   NODE_PATH=$HOME/workspace/.pw-tmp/node_modules BANNON_RAPIER_LOCAL=1 \
//   BANNON_NO_VIDEO=1 BANNON_SKIP_SELECT=1 node capture_gore.cjs
// Output: ~/workspace/bannon-upgrade-program/visuals/gore/gore-fNN.png (stitch later with ffmpeg).
const path = require('path');
const fs = require('fs');
const ROOT = process.env.BANNON_REPO || '/home/hatch/workspace/bannon-upgrade';
const { bootGame, selectAndFight, sleep, closeGame } = require(path.join(ROOT, 'tools/harness/harness_lib.cjs'));
const OUT = process.env.BANNON_OUT || '/home/hatch/workspace/bannon-upgrade-program/visuals/gore';
const PORT = 8916;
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
// 15 phases, contact (0.42) included — the loop below iterates this list.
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
  // 120ms/60ms of f._clipDriveAt, which studioApplyClipPose stamps).
  await page.evaluate(() => {
    window.__GORE = { pa: 0, pr: -1, ax: -2.2, rx: 2.2 };
    window.__GORE_CLIPS = {
      p1: window.__studioClip ? window.__studioClip('AKI_SPEAR_P1') : STUDIO.clips['AKI_SPEAR_P1'],
      recv: window.__studioClip ? window.__studioClip('AKI_SPEAR_P1__RECV') : STUDIO.clips['AKI_SPEAR_P1__RECV'],
    };
    window.__GORE_TICK = setInterval(() => {
      try {
        const F = (typeof fighters !== 'undefined') ? fighters : [];
        const G = window.__GORE, C = window.__GORE_CLIPS;
        if (!F[0] || !C.p1) return;
        window.studioApplyClipPose(F[0], C.p1, G.pa, 1);
        F[0].x = G.ax; F[0].z = 0; F[0].vx = 0; F[0].vz = 0;
        if (F[1]) {
          F[1].x = G.rx; F[1].z = 0; F[1].vx = 0; F[1].vz = 0;
          if (G.pr >= 0 && C.recv) window.studioApplyClipPose(F[1], C.recv, G.pr, 1);
        }
      } catch (e) {}
    }, 50);
  });
  console.log('pose driver installed');

  for (let i = 0; i < PHASES.length; i++) {
    const p = PHASES[i];
    const ax = p <= CONTACT ? lerp(-2.2, 1.7, p / CONTACT) : lerp(1.7, 2.05, (p - CONTACT) / (1 - CONTACT));
    const rx = p <= CONTACT ? 2.2 : lerp(2.2, 2.75, (p - CONTACT) / (1 - CONTACT));
    const pr = p < CONTACT ? -1 : (p - CONTACT) / (1 - CONTACT);
    await page.evaluate(({ p, ax, rx, pr }) => {
      window.__GORE.pa = p; window.__GORE.ax = ax; window.__GORE.rx = rx; window.__GORE.pr = pr;
    }, { p, ax, rx, pr });
    await sleep(900);
    // Pose verification: the attacker's pelvis must DROP through the run
    // (clip data: 0.75m -> 0.37m at contact). If it doesn't move, the clip
    // pose isn't driving the model and the frame is not proof of anything.
    const pelv = await page.evaluate(() => {
      try {
        const F = (typeof fighters !== 'undefined') ? fighters : [];
        const py = (f) => { try { if (f && f.worldJoint) { const j = f.worldJoint('pelvis'); if (j) return +j.y.toFixed(2); } } catch (e) {} return null; };
        return { p1: py(F[0]), p2: py(F[1]) };
      } catch (e) { return { p1: null, p2: null }; }
    });
    const name = 'gore-f' + String(i).padStart(2, '0') + '.png';
    const ok = await shot(name);
    if (ok) console.log('  phase=' + p + ' ax=' + ax.toFixed(2) + ' rx=' + rx.toFixed(2) + ' pr=' + (pr < 0 ? '-' : pr.toFixed(2)) + ' pelvisY p1=' + pelv.p1 + ' p2=' + pelv.p2);
  }

  await page.evaluate(() => { try { clearInterval(window.__GORE_TICK); } catch (e) {} });
  const shots = fs.readdirSync(OUT).filter(f => f.endsWith('.png'));
  await closeGame(g, OUT, 'gore', { shots, phases: PHASES, matchup });
  console.log('DONE shots=' + shots.length);
})().catch(e => { console.error('FATAL: ' + (e && e.stack || e)); process.exit(1); });
