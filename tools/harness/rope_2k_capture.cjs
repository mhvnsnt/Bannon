// rope_2k_capture.cjs — before/after captures for the BANNON_ROPES_2K brick, IN BANNON ITSELF.
// Boots the game once (no reloads — page.goto on a loaded page hangs under CPU load),
// toggles 2K ropes live via BANNON_ROPES_2K.setEnabled, and shoots:
//   2k_before_rest.png    — 9-node segmented ropes at rest (2K off)
//   2k_before_bow.png     — 9-node segmented ropes BOWED (2K off — the kink giveaway)
//   2k_after_rest.png     — 17-node smooth ropes at rest (2K on)
//   2k_after_wave.png     — 2K on, ripple traveling down the front ropes after a ropeHit
//   2k_after_bow.png      — 2K on, smooth bowed rope under a sustained lean
//   2k_after_rebound.png  — 2K on, fighter rebounding off the ropes (best effort)
// Plus wave_trace_live.json — the live h-profile of rope 0 over time (wave-travel proof
// from the running game, not just the Node harness), and a rebound measurement.
// Captures wait for GLBs before shooting (Mars 2026-11-19: never screenshot procedural).
// Progress is logged synchronously to rope_2k_progress.log (stdout to a redirected file
// can be lost when the process dies — this file is the record of how far it got).
// Run: BANNON_CHROMIUM=$HOME/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome \
//      NODE_PATH=$HOME/workspace/.pw-tmp/node_modules BANNON_RAPIER_LOCAL=1 \
//      BANNON_NO_VIDEO=1 BANNON_SKIP_SELECT=1 node tools/harness/rope_2k_capture.cjs
// Env: BANNON_OUT (default ~/workspace/bannon-2k-ropes/evidence), BANNON_PORT (default 8917)
const path = require('path');
const fs = require('fs');
const ROOT = path.join(__dirname, '..', '..');
const { bootGame, selectAndFight, sleep, closeGame } = require(path.join(ROOT, 'tools/harness/harness_lib.cjs'));
const OUT = process.env.BANNON_OUT || '/home/hatch/workspace/bannon-2k-ropes/evidence';
const PORT = parseInt(process.env.BANNON_PORT || '8917', 10);
fs.mkdirSync(OUT, { recursive: true });
const PROG = path.join(OUT, 'rope_2k_progress.log');
const plog = (m) => {
  const line = new Date().toISOString() + ' ' + m;
  console.log(m);
  try { fs.appendFileSync(PROG, line + '\n'); } catch (e) {}
};

let CDP = null;
const shot = async (name) => {
  for (let a = 0; a < 3; a++) {
    try {
      const { data } = await Promise.race([
        CDP.send('Page.captureScreenshot', { format: 'png' }),
        new Promise((_, rej) => setTimeout(() => rej(new Error('cdp screenshot timeout 90s')), 90000)),
      ]);
      fs.writeFileSync(path.join(OUT, name), Buffer.from(data, 'base64'));
      plog('SHOT ' + name); return true;
    } catch (e) {
      plog('WARN shot attempt ' + (a + 1) + ' failed ' + name + ': ' + String(e.message).slice(0, 120));
      await sleep(3000);
    }
  }
  plog('WARN shot FAILED 3x ' + name); return false;
};

(async () => {
  const g = await bootGame({ port: PORT, outDir: OUT, vw: 1024, vh: 640 });
  const { page, log, waitFor } = g;
  page.on('crash', () => plog('BROWSER PAGE CRASHED'));
  g.browser.on('disconnected', () => plog('BROWSER DISCONNECTED'));
  CDP = await page.context().newCDPSession(page);
  const ev = (fn, ...args) => page.evaluate(fn, ...args);
  const status2k = () => ev(() => {
    try { return window.BANNON_ROPES_2K ? window.BANNON_ROPES_2K.status() : { error: 'NO_2K_BRICK' }; }
    catch (e) { return { error: String(e.message).slice(0, 120) }; }
  });
  const waitForGLBs = async (label, timeoutMs = 120000) => {
    const t0 = Date.now();
    while (Date.now() - t0 < timeoutMs) {
      const st = await ev(() => {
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
        plog('GLBs ready (' + label + '): ' + JSON.stringify(st) + ' in ' + ((Date.now() - t0) / 1000).toFixed(1) + 's');
        return true;
      }
      await sleep(3000);
    }
    plog('WARN GLBs NOT ready after ' + (timeoutMs / 1000) + 's (' + label + ') — shooting anyway');
    return false;
  };

  // ---- boot to a live fight ----
  const m = await selectAndFight(g, 'PANTERA', 'BANNON');
  plog('match: ' + m);
  await sleep(10000);
  await waitForGLBs('fight PANTERA vs BANNON');
  plog('2K status at fight start: ' + JSON.stringify(await status2k()));

  const set2k = async (on) => {
    await ev((v) => { if (window.BANNON_ROPES_2K) window.BANNON_ROPES_2K.setEnabled(v); }, on);
    await sleep(4000);   // let the next live frames run the upgrade/restore
    const st = await status2k();
    plog('2K setEnabled(' + on + '): nodes=' + st.nodes + ' ropes=' + st.ropes +
      ' rapierBodies=' + st.rapierBodies + ' oldImVisible=' + st.oldImVisible + ' imVisible=' + st.imVisible);
    return st;
  };

  // ---- BEFORE: 2K off — segmented ropes ----
  try {
    await set2k(false);
    await shot('2k_before_rest.png');
    await ev(() => { for (let i = 0; i < 6; i++) { try { window.BANNON_ROPES_RAPIER.poke(0, 2.35, 2.4); } catch (e) {} } });
    await sleep(3000);
    plog('before bow: maxBow=' + (await ev(() => window.BANNON_ROPES_2K.maxBow())).toFixed(3) + ' m');
    await shot('2k_before_bow.png');
  } catch (e) { plog('WARN before-phase failed: ' + String(e.message).slice(0, 200)); }

  // ---- AFTER: 2K on — smooth ropes ----
  try {
    await set2k(true);
    await shot('2k_after_rest.png');
  } catch (e) { plog('WARN after-rest phase failed: ' + String(e.message).slice(0, 200)); }

  // ---- WAVE: hit the front ropes, shoot at peak ripple ----
  let peak = 0;
  try {
    await ev(() => { try { window.ropeHit(0, 2.35, 2.4); } catch (e) {} });
    let peakT = 0;
    const tWave0 = Date.now();
    const trace = [];
    while (Date.now() - tWave0 < 45000) {
      const prof = await ev(() => {
        try { return window.BANNON_ROPES_2K.waveProfile(0); } catch (e) { return null; }
      });
      if (prof) {
        const mx = Math.max(...prof.map(Math.abs));
        const argmax = prof.reduce((bi, v, i) => (Math.abs(v) > Math.abs(prof[bi]) ? i : bi), 0);
        trace.push({ t: +((Date.now() - tWave0) / 1000).toFixed(1), max: +mx.toFixed(3), argmax, prof: prof.map(v => +v.toFixed(3)) });
        if (mx > peak) { peak = mx; peakT = (Date.now() - tWave0) / 1000; }
        if (mx > 0.04 && !trace.shot) { trace.shot = true; await shot('2k_after_wave.png'); plog('wave shot at peak ' + mx.toFixed(3) + ' m, argmax node ' + argmax); }
      }
      await sleep(500);
    }
    if (!trace.shot) { plog('WARN wave never exceeded 0.04 m (peak ' + peak.toFixed(3) + ' m) — shooting anyway'); await shot('2k_after_wave.png'); }
    fs.writeFileSync(path.join(OUT, 'wave_trace_live.json'), JSON.stringify({ peak, peakT, trace }, null, 2));
    plog('live wave trace: ' + trace.length + ' samples, peak ' + peak.toFixed(3) + ' m at ' + peakT.toFixed(1) + 's; argmax path: ' +
      trace.filter((_, i) => i % 6 === 0).map(s => s.argmax).join('>'));
  } catch (e) { plog('WARN wave phase failed: ' + String(e.message).slice(0, 200)); }

  // ---- BOW: sustained lean on the +X ropes, 2K on ----
  try {
    for (let i = 0; i < 4; i++) {
      await ev(() => { try { window.BANNON_ROPES_RAPIER.poke(3.3, 0, 2.4); } catch (e) {} });
      await sleep(1500);
    }
    const bow = await ev(() => window.BANNON_ROPES_2K.maxBow());
    plog('after bow: maxBow=' + bow.toFixed(3) + ' m');
    await shot('2k_after_bow.png');
  } catch (e) { plog('WARN bow phase failed: ' + String(e.message).slice(0, 200)); }

  // ---- REBOUND: drive P1 at the +X ropes and measure vx before/after ----
  let postVx = null, preVx = 3.0;
  try {
    const reb = await ev(() => {
      try {
        const f = fighters[0];
        if (!f) return { error: 'no fighter 0' };
        f.x = 3.0; f.z = 0; f.vx = 3.0; f.vz = 0; f.runCharge = 0; f._hammerWhip = 0;
        return { set: true, x: f.x, vx: f.vx, rebBase: window.BANNON_ROPES_2K._rebBase, rebNow: window.ROPE_REB };
      } catch (e) { return { error: String(e.message).slice(0, 120) }; }
    });
    plog('rebound drive: ' + JSON.stringify(reb));
    let flippedAt = null;
    const tReb0 = Date.now();
    while (Date.now() - tReb0 < 15000 && postVx === null) {
      const s = await ev(() => {
        try { const f = fighters[0]; return { vx: f.vx, x: f.x, reboundT: f.reboundT || 0 }; }
        catch (e) { return null; }
      });
      if (s) {
        if (s.vx > 0) preVx = s.vx;
        if (s.vx < -0.3 && s.reboundT > 0) { postVx = s.vx; flippedAt = (Date.now() - tReb0) / 1000; }
      }
      await sleep(200);
    }
    if (postVx !== null) {
      plog('REBOUND measured: pre vx ' + preVx.toFixed(2) + ' -> post vx ' + postVx.toFixed(2) +
        ' (ratio ' + (Math.abs(postVx) / preVx).toFixed(3) + ', expected ~0.78) at +' + flippedAt.toFixed(1) + 's');
      await shot('2k_after_rebound.png');
    } else {
      plog('WARN rebound flip not observed in 15 s (locomotion may have overwritten the driven velocity)');
    }
  } catch (e) { plog('WARN rebound phase failed: ' + String(e.message).slice(0, 200)); }

  // ---- KILL-SWITCH verify ----
  try {
    const off = await set2k(false);
    const on = await set2k(true);
    plog('kill-switch: off nodes=' + off.nodes + ' oldIm=' + off.oldImVisible +
      ' | on nodes=' + on.nodes + ' oldIm=' + on.oldImVisible + ' reb=' + on.reb);
  } catch (e) { plog('WARN kill-switch phase failed: ' + String(e.message).slice(0, 200)); }

  const shots = fs.readdirSync(OUT).filter(f => f.endsWith('.png'));
  try {
    await closeGame(g, OUT, 'rope-2k', { shots, rebound: postVx !== null ? { preVx, postVx, ratio: Math.abs(postVx) / preVx } : null, wavePeak: peak });
  } catch (e) { plog('WARN closeGame failed: ' + String(e.message).slice(0, 120)); }
  plog('DONE shots=' + shots.join(','));
})().catch(e => { console.error('FATAL: ' + (e && e.stack || e)); try { fs.appendFileSync(PROG, new Date().toISOString() + ' FATAL: ' + (e && e.stack || e) + '\n'); } catch (_) {} process.exit(1); });
