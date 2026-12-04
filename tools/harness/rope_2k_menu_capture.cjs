// rope_2k_menu_capture.cjs — before/after captures for the BANNON_ROPES_2K brick on the
// SELECT screen (no fight — the live fight freezes on current muse/web-upgrade head,
// the playability crisis, a pre-existing bug unrelated to this brick; see HANDOFF.md).
// The select screen shows the 3D ring behind the UI, and the rope sim is driven manually
// (BANNON_ROPES.update is _live-gated in the game loop, but calling it directly from
// evaluate runs the exact same wrapped update: upgrade -> Rapier/Verlet -> wave -> draw).
// At menu the sim ONLY advances on manual steps, so the wave/bow hold still for the shot.
// Camera: FREECAM 3/4 angle (the rope bow/wave displace along Z, which is invisible from
// the head-on broadcast view) + the game's own window.__baseFov zoom.
// Shots (canvas readback — CDP Page.captureScreenshot times out under VM load, so the
// shot reads the WebGL canvas back via a DOUBLE requestAnimationFrame: the game's own
// render (registered earlier) runs first in the frame, then the second callback reads
// the buffer before it composites — this works with preserveDrawingBuffer:false. The
// DOM UI is not in the WebGL canvas, so shots are clean 3D. NOTE: window.renderer is
// UNDEFINED in the game (line 37431 is a probe that no-ops; line 57054 confirms) — the
// shot must NOT depend on it; the rAF route needs only the gameCanvas element.
//   menu_before_bow.png   — 9-node segmented ropes BOWED (2K off — the kink giveaway)
//   menu_after_wave.png   — 2K on, ripple mid-travel down the front ropes after a ropeHit
//   menu_after_bow.png    — 2K on, smooth bowed rope under a sustained lean
// Plus wave_trace_menu.json — the live h-profile of rope 0 over time (travel proof).
// Progress is logged synchronously to rope_2k_menu_progress.log.
// NOTE (2026-11-20): the 4.3 MB document streams slowly under load — bootGame's loader
// gate passes while the LATE scripts (RAPIER brick, 2K brick) are still downloading, so
// this script waits for document.readyState==='complete' AND both bricks present before
// starting (up to 600 s; v2 proved the bricks appear once the document finishes loading).
// Run: BANNON_CHROMIUM=$HOME/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome \
//      NODE_PATH=$HOME/workspace/.pw-tmp/node_modules BANNON_RAPIER_LOCAL=1 \
//      BANNON_NO_VIDEO=1 node tools/harness/rope_2k_menu_capture.cjs
// Env: BANNON_OUT (default ~/workspace/bannon-2k-ropes/evidence), BANNON_PORT (default 8917)
const path = require('path');
const fs = require('fs');
const ROOT = path.join(__dirname, '..', '..');
const { bootGame, sleep, closeGame } = require(path.join(ROOT, 'tools/harness/harness_lib.cjs'));
const OUT = process.env.BANNON_OUT || '/home/hatch/workspace/bannon-2k-ropes/evidence';
const PORT = parseInt(process.env.BANNON_PORT || '8917', 10);
fs.mkdirSync(OUT, { recursive: true });
const PROG = path.join(OUT, 'rope_2k_menu_progress.log');
const plog = (m) => {
  const line = new Date().toISOString() + ' ' + m;
  console.log(m);
  try { fs.appendFileSync(PROG, line + '\n'); } catch (e) {}
};

let CDP = null;
let pageRef = null;
// Canvas readback shot: double-rAF — the game's render (registered earlier) runs first
// in the next frame, then the second callback reads the fresh buffer before compositing.
// Falls back to CDP if the canvas route fails.
const shot = async (name) => {
  try {
    const dataUrl = await pageRef.evaluate(() => new Promise((resolve) => {
      const cv = document.getElementById('gameCanvas');
      if (!cv) return resolve({ error: 'no gameCanvas' });
      const to = setTimeout(() => resolve({ error: 'no rAF frame in 60s' }), 60000);
      requestAnimationFrame(() => {
        requestAnimationFrame(() => {
          clearTimeout(to);
          try { resolve({ data: cv.toDataURL('image/png') }); }
          catch (e) { resolve({ error: String(e.message).slice(0, 200) }); }
        });
      });
    }));
    if (dataUrl && dataUrl.data && dataUrl.data.startsWith('data:image/png;base64,')) {
      fs.writeFileSync(path.join(OUT, name), Buffer.from(dataUrl.data.slice(22), 'base64'));
      plog('SHOT ' + name + ' (canvas)'); return true;
    }
    plog('WARN canvas shot failed ' + name + ': ' + JSON.stringify(dataUrl).slice(0, 160));
  } catch (e) {
    plog('WARN canvas shot threw ' + name + ': ' + String(e.message).slice(0, 160));
  }
  // CDP fallback (works when the VM is quiet; times out under load)
  for (let a = 0; a < 2; a++) {
    try {
      const { data } = await Promise.race([
        CDP.send('Page.captureScreenshot', { format: 'png' }),
        new Promise((_, rej) => setTimeout(() => rej(new Error('cdp screenshot timeout 120s')), 120000)),
      ]);
      fs.writeFileSync(path.join(OUT, name), Buffer.from(data, 'base64'));
      plog('SHOT ' + name + ' (cdp)'); return true;
    } catch (e) {
      plog('WARN cdp shot attempt ' + (a + 1) + ' failed ' + name + ': ' + String(e.message).slice(0, 120));
      await sleep(3000);
    }
  }
  plog('WARN shot FAILED ' + name); return false;
};

(async () => {
  const g = await bootGame({ port: PORT, outDir: OUT, vw: 1024, vh: 640 });
  const { page, waitFor } = g;
  pageRef = page;
  page.on('crash', () => plog('BROWSER PAGE CRASHED'));
  g.browser.on('disconnected', () => plog('BROWSER DISCONNECTED'));
  CDP = await page.context().newCDPSession(page);
  const ev = (fn, ...args) => page.evaluate(fn, ...args);
  const status2k = () => ev(() => {
    try { return window.BANNON_ROPES_2K ? window.BANNON_ROPES_2K.status() : { error: 'NO_2K_BRICK' }; }
    catch (e) { return { error: String(e.message).slice(0, 120) }; }
  });
  const rapierStatus = () => ev(() => {
    try {
      return { RAPIER_READY: window.RAPIER_READY, REAL_PHYS: window.REAL_PHYS,
               hasWorld: !!window.__bpw, RP: window.BANNON_ROPES_RAPIER ? window.BANNON_ROPES_RAPIER.status() : 'NO_RP_BRICK' };
    } catch (e) { return { error: String(e.message).slice(0, 120) }; }
  });
  // drive the rope sim manually: n frames of the exact wrapped update the game loop runs
  const step = async (n) => ev((k) => {
    try {
      for (let i = 0; i < k; i++) window.BANNON_ROPES.update(0.016);
      return { ok: true, status: window.BANNON_ROPES_2K ? window.BANNON_ROPES_2K.status() : null };
    } catch (e) { return { ok: false, error: String(e.message).slice(0, 200) }; }
  }, n);
  // step the Rapier world manually: at menu the game loop may not step physics, so a
  // poke's impulse would never integrate. world.step is wrapped by the RAPIER brick
  // (springs fire once per substep), so this is the real physics, manually clocked.
  const physStep = async (n) => ev((k) => {
    try {
      if (!window.__bpw) return { ok: false, error: 'no world' };
      for (let i = 0; i < k; i++) window.__bpw.step();
      return { ok: true };
    } catch (e) { return { ok: false, error: String(e.message).slice(0, 200) }; }
  }, n);
  // sustained lean: repeated pokes with physics steps between, like the harness lean
  // phase (v2: 20 pokes -> 0.316 m bow). Runs as ONE evaluate — under VM load each
  // round trip costs ~1 min, so 15 iterations x 3 round trips took 28 min in v2;
  // the in-page loop is seconds. Returns the measured max bow.
  const lean = async (x, z, pokes) => ev(([px, pz, k]) => {
    try {
      for (let i = 0; i < k; i++) {
        window.BANNON_ROPES_RAPIER.poke(px, pz, 2.4);
        for (let j = 0; j < 2; j++) window.__bpw.step();
        window.BANNON_ROPES.update(0.016);
      }
      return window.BANNON_ROPES_2K.maxBow();
    } catch (e) { return -1; }
  }, [x, z, pokes]);

  // ---- wait for the FULL document (late bricks stream in slowly under load) ----
  const bricksOk = await waitFor(async () => ev(() => {
    try {
      return document.readyState === 'complete' &&
        !!window.BANNON_ROPES_RAPIER && !!window.BANNON_ROPES_2K &&
        !!(window.__ringRopes && window.__ringRopes.length === 12);
    } catch (e) { return false; }
  }), 600000, 'document complete + both rope bricks present');
  plog('bricks ready: ' + bricksOk);
  plog('rapier: ' + JSON.stringify(await rapierStatus()));
  plog('2K status at menu: ' + JSON.stringify(await status2k()));

  // ---- open the select screen (shows the 3D ring behind the UI) ----
  await ev(() => { const b = document.getElementById('btnFight'); if (b) b.click(); });
  const selectOpen = await waitFor(async () => ev(() => {
    const s = document.getElementById('csStart'); return !!(s && s.offsetParent !== null);
  }), 120000, 'select screen');
  plog('select open: ' + selectOpen);
  await sleep(3000);
  // camera: FREECAM 3/4 angle (set .on directly — freecamEnter would hide the ring)
  // + mild zoom via the game's own __baseFov. A page interval re-asserts the target:
  // applyFreeCam lerps tx/tz toward the P1 preview fighter's chest every frame.
  await ev(() => {
    try {
      window.__baseFov = 32;
      window.FREECAM.on = true;
      window.FREECAM.yaw = 0.6; window.FREECAM.pitch = 0.12; window.FREECAM.dist = 5.5;
      window.FREECAM.tx = 0; window.FREECAM.ty = 1.1; window.FREECAM.tz = 1.0;
      if (window.__camHold) clearInterval(window.__camHold);
      window.__camHold = setInterval(() => {
        try {
          window.FREECAM.tx = 0; window.FREECAM.ty = 1.1; window.FREECAM.tz = 1.0;
          window.FREECAM.yaw = 0.6; window.FREECAM.pitch = 0.12; window.FREECAM.dist = 5.5;
          window.__baseFov = 32;
        } catch (e) {}
      }, 500);
      return 'cam set';
    } catch (e) { return 'ERR ' + String(e.message).slice(0, 120); }
  }).then(r => plog('camera: ' + r));
  await sleep(15000);  // settle: let GLB loads finish so the lean isn't starved

  const set2k = async (on) => {
    await ev((v) => { if (window.BANNON_ROPES_2K) window.BANNON_ROPES_2K.setEnabled(v); }, on);
    const r = await step(5);
    const st = r.status || {};
    plog('2K setEnabled(' + on + '): step ok=' + r.ok + ' nodes=' + st.nodes + ' ropes=' + st.ropes +
      ' rapierBodies=' + st.rapierBodies + ' oldImVisible=' + st.oldImVisible + ' imVisible=' + st.imVisible +
      (r.error ? ' ERR ' + r.error : ''));
    await sleep(1500);
    return st;
  };

  // ---- BEFORE: 2K off — segmented ropes, sustained lean ----
  try {
    await set2k(false);
    const bow0 = await lean(0, 2.35, 15);
    plog('before bow: maxBow=' + bow0.toFixed(3) + ' m');
    await shot('menu_before_bow.png');
  } catch (e) { plog('WARN before-phase failed: ' + String(e.message).slice(0, 200)); }

  // ---- AFTER: 2K on — smooth ropes ----
  try {
    await set2k(true);
    await physStep(120);   // let the lean bow relax back to the rest line (world time)
    await step(3);
  } catch (e) { plog('WARN after-relax phase failed: ' + String(e.message).slice(0, 200)); }

  // ---- WAVE: hit the front ropes off-center, track the ripple, shoot mid-travel ----
  let peak = 0;
  try {
    await ev(() => { try { window.ropeHit(-2.0, 2.35, 2.4); } catch (e) {} });
    const trace = [];
    let bestBatch = -1, bestScore = -1;
    for (let b = 0; b < 10; b++) {
      await step(3);
      const prof = await ev(() => {
        try { return window.BANNON_ROPES_2K.waveProfile(0); } catch (e) { return null; }
      });
      if (prof) {
        const mx = Math.max(...prof.map(Math.abs));
        const argmax = prof.reduce((bi, v, i) => (Math.abs(v) > Math.abs(prof[bi]) ? i : bi), 0);
        trace.push({ batch: b, gameT: +((b + 1) * 3 * 0.016).toFixed(2), max: +mx.toFixed(3), argmax, prof: prof.map(v => +v.toFixed(3)) });
        if (mx > peak) peak = mx;
        plog('wave batch ' + b + ': gameT ' + ((b + 1) * 3 * 0.016).toFixed(2) + 's max ' + mx.toFixed(3) + ' m argmax ' + argmax);
        // best shot: the ripple mid-travel (argmax 8-12) with real amplitude
        const score = (argmax >= 8 && argmax <= 12 && mx > 0.04) ? mx : -1;
        if (score > bestScore) { bestScore = score; bestBatch = b; }
      }
      await sleep(500);
    }
    fs.writeFileSync(path.join(OUT, 'wave_trace_menu.json'), JSON.stringify({ peak, trace }, null, 2));
    plog('menu wave trace: ' + trace.length + ' samples, peak ' + peak.toFixed(3) + ' m; argmax path: ' + trace.map(s => s.argmax).join('>'));
    // rewind to the best batch for the shot: disable+enable with steps between, so the
    // restore/upgrade transitions run and clear the wave state, then re-inject and step
    // exactly that far (at menu the sim only advances on manual steps, so it holds still)
    await ev(() => { try { window.BANNON_ROPES_2K.setEnabled(false); } catch (e) {} });
    await step(1);
    await ev(() => { try { window.BANNON_ROPES_2K.setEnabled(true); } catch (e) {} });
    await step(1);
    await ev(() => { try { window.ropeHit(-2.0, 2.35, 2.4); } catch (e) {} });
    const target = bestBatch >= 0 ? bestBatch : 5;
    await step((target + 1) * 3);
    plog('wave shot at batch ' + target + ' (gameT ' + ((target + 1) * 3 * 0.016).toFixed(2) + 's)');
    await shot('menu_after_wave.png');
  } catch (e) { plog('WARN wave phase failed: ' + String(e.message).slice(0, 200)); }

  // ---- BOW: sustained lean on the front ropes, 2K on ----
  try {
    const bow = await lean(0, 2.35, 15);
    plog('after bow: maxBow=' + bow.toFixed(3) + ' m');
    await shot('menu_after_bow.png');
  } catch (e) { plog('WARN bow phase failed: ' + String(e.message).slice(0, 200)); }

  // ---- KILL-SWITCH verify ----
  try {
    const off = await set2k(false);
    const on = await set2k(true);
    plog('kill-switch: off nodes=' + off.nodes + ' oldIm=' + off.oldImVisible +
      ' | on nodes=' + on.nodes + ' oldIm=' + on.oldImVisible + ' reb=' + on.reb);
  } catch (e) { plog('WARN kill-switch phase failed: ' + String(e.message).slice(0, 200)); }

  const shots = fs.readdirSync(OUT).filter(f => f.endsWith('.png'));
  try {
    await closeGame(g, OUT, 'rope-2k-menu', { shots, wavePeak: peak });
  } catch (e) { plog('WARN closeGame failed: ' + String(e.message).slice(0, 120)); }
  plog('DONE shots=' + shots.join(','));
})().catch(e => { console.error('FATAL: ' + (e && e.stack || e)); try { fs.appendFileSync(PROG, new Date().toISOString() + ' FATAL: ' + (e && e.stack || e) + '\n'); } catch (_) {} process.exit(1); });
