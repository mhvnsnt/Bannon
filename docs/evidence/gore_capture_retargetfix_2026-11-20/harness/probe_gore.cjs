// probe_gore.cjs — INSTRUMENTED Gore probe (retargetfix lane).
// Same setup as capture_gore.cjs (skip entrances, lock camera, phase-pose
// both fighters from the real AKI spear clips), but instead of only logging
// pelvis heights it dumps the FULL pose chain per phase so the retarget
// diagnosis is data, not guesswork:
//   clip target (node-side, from the JSON) | J.pelvis tgt/pos | _cj pelvis |
//   animJoint | worldJoint | physics body translation | mesh hips-bone world Y |
//   model.position.y | state/wantMove/vx/vz | _nativePose gate inputs |
//   BPHYS.ready / RK_BODY / _ar presence | rAF fps.
// Run on the Oracle VM (capture stack already there):
//   BANNON_REPO=/home/ubuntu/bannon-capture/repo BANNON_OUT=<outdir> \
//   NODE_PATH=/home/ubuntu/bannon-capture/node_modules \
//   BANNON_CHROMIUM=<chromium> BANNON_NO_VIDEO=1 BANNON_SKIP_SELECT=1 \
//   /home/ubuntu/node20/bin/node probe_gore.cjs
const path = require('path');
const fs = require('fs');
const ROOT = process.env.BANNON_REPO || '/home/hatch/workspace/bannon-upgrade';
const { bootGame, selectAndFight, sleep, closeGame } = require(path.join(ROOT, 'tools/harness/harness_lib.cjs'));
const OUT = process.env.BANNON_OUT || '/home/ubuntu/bannon-capture/visuals/probe-gore';
const PORT = 8917;
fs.mkdirSync(OUT, { recursive: true });

// Clip pelvis targets, node-side (same samplePose math as the engine).
const clipP1 = JSON.parse(fs.readFileSync(path.join(ROOT, 'assets/moves/clips/AKI_SPEAR_P1.json'), 'utf8'));
const clipRecv = JSON.parse(fs.readFileSync(path.join(ROOT, 'assets/moves/clips/AKI_SPEAR_P1__RECV.json'), 'utf8'));
function samplePose(clip, t) {
  const ks = clip.keys;
  if (ks.length === 1 || t <= ks[0].t) return ks[0].pose;
  const last = ks[ks.length - 1];
  if (t >= last.t) return last.pose;
  let i = 0; while (i < ks.length - 1 && ks[i + 1].t < t) i++;
  const a = ks[i], b = ks[i + 1]; const span = (b.t - a.t) || 1e-6;
  let f = (t - a.t) / span; f = f * f * (3 - 2 * f);
  const out = {};
  for (const j in a.pose) { const pa = a.pose[j], pb = b.pose[j] || pa;
    out[j] = [pa[0] + (pb[0] - pa[0]) * f, pa[1] + (pb[1] - pa[1]) * f, pa[2] + (pb[2] - pa[2]) * f]; }
  return out;
}

let CDP = null;
const shot = async (name) => {
  try {
    const { data } = await Promise.race([
      CDP.send('Page.captureScreenshot', { format: 'png' }),
      new Promise((_, rej) => setTimeout(() => rej(new Error('cdp timeout')), 90000)),
    ]);
    fs.writeFileSync(path.join(OUT, name), Buffer.from(data, 'base64'));
    console.log('SHOT ' + name); return true;
  } catch (e) { console.log('WARN shot failed ' + name + ': ' + String(e.message).slice(0, 100)); return false; }
};
const CONTACT = 0.42;
const PHASES = [0, 0.07, 0.14, 0.21, 0.28, 0.35, 0.42, 0.49, 0.56, 0.63, 0.70, 0.77, 0.84, 0.91, 1.0];
const lerp = (a, b, t) => a + (b - a) * t;
const r2 = (v) => (v == null || !isFinite(v)) ? null : +v.toFixed(2);
const r3 = (v) => (v == null || !isFinite(v)) ? null : +v.toFixed(3);

(async () => {
  const g = await bootGame({ port: PORT, outDir: OUT, vw: 1024, vh: 640 });
  const { page, log, waitFor } = g;
  CDP = await page.context().newCDPSession(page);
  // rAF frame counter for a real fps read (springs integrate per engine frame).
  await page.evaluate(() => {
    window.__frames = 0; window.__framesT0 = performance.now();
    const tick = () => { window.__frames++; requestAnimationFrame(tick); };
    requestAnimationFrame(tick);
  });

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
    console.log('WARN GLBs NOT ready after ' + (timeoutMs / 1000) + 's (' + label + ')');
    return false;
  };

  const matchup = await selectAndFight(g, 'WILDEBEEST', 'BANNON');
  console.log('match: ' + matchup);
  await sleep(3000);
  await waitForGLBs('probe-spawn');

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
  await page.evaluate(() => {
    try {
      window.FREECAM.on = true;
      window.FREECAM.tx = 0.3; window.FREECAM.ty = 1.0; window.FREECAM.tz = 0;
      window.FREECAM.yaw = 0.6; window.FREECAM.pitch = 0.15; window.FREECAM.dist = 7;
      window.freecamTarget = () => null;
    } catch (e) {}
  });
  console.log('camera locked');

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

  const diag = async () => page.evaluate(() => {
    const out = { frames: window.__frames || 0, framesAgeS: +((performance.now() - (window.__framesT0 || performance.now())) / 1000).toFixed(1) };
    try { out.gameState = (typeof gameState !== 'undefined') ? gameState : null; } catch (e) { out.gameState = null; }
    try { out.skipChip = !!document.getElementById('bannonSeqSkipAll'); } catch (e) {}
    try { out.RK_BODY = window.RK_BODY; out.ACTIVE_RAG = (typeof ACTIVE_RAG !== 'undefined') ? ACTIVE_RAG : null; } catch (e) {}
    try { out.BPHYS_ready = (window.BPHYS && window.BPHYS.ready) ? window.BPHYS.ready() : null; } catch (e) { out.BPHYS_ready = 'ERR'; }
    try { out.floorY = (typeof RING !== 'undefined') ? RING.floorY : null; } catch (e) {}
    try { out.GLB_NATIVE_POSE = window.GLB_NATIVE_POSE; out.GLB_LOCOMOTION = window.GLB_LOCOMOTION; } catch (e) {}
    out.fighters = [];
    try {
      const F = (typeof fighters !== 'undefined') ? fighters : [];
      for (let i = 0; i < 2; i++) {
        const f = F[i]; if (!f) { out.fighters.push(null); continue; }
        const d = { name: (f.opts && f.opts.name) || f.name || '?' };
        try { d.state = f.state; d.x = +f.x.toFixed(2); d.z = +f.z.toFixed(2); d.vx = +(f.vx || 0).toFixed(2); d.vz = +(f.vz || 0).toFixed(2); } catch (e) {}
        try { d.wantMove = f.wantMove; d.running = !!f.running; d.stamina = f.stamina; } catch (e) {}
        try { d.rootY = f.root ? +f.root.position.y.toFixed(2) : null; d.rootX = f.root ? +f.root.position.x.toFixed(2) : null; } catch (e) {}
        try { d.clipDriveAgeMs = f._clipDriveAt ? Math.round(performance.now() - f._clipDriveAt) : null; } catch (e) {}
        try { d.physBlend = (f._physBlend == null) ? null : +f._physBlend.toFixed(3); } catch (e) {}
        const jy = (jn) => {
          try { const J = f.J && f.J[jn]; if (!J) return null;
            return { pos: [+J.pos.x.toFixed(2), +J.pos.y.toFixed(2), +J.pos.z.toFixed(2)], tgt: [+J.tgt.x.toFixed(2), +J.tgt.y.toFixed(2), +J.tgt.z.toFixed(2)] }; } catch (e) { return 'ERR'; }
        };
        d.J = { pelvis: jy('pelvis'), hipL: jy('hipL'), chest: jy('chest'), ftL: jy('ftL'), ftR: jy('ftR') };
        try { const cj = f._cj && f._cj.pelvis; d.cjPelvis = cj ? [+cj.x.toFixed(2), +cj.y.toFixed(2), +cj.z.toFixed(2)] : null; } catch (e) {}
        try { const a = f.animJoint && f.animJoint('pelvis'); d.animPelvis = a ? [+a.x.toFixed(2), +a.y.toFixed(2), +a.z.toFixed(2)] : null; } catch (e) {}
        try { const w = f.worldJoint && f.worldJoint('pelvis'); d.worldPelvis = w ? [+w.x.toFixed(2), +w.y.toFixed(2), +w.z.toFixed(2)] : null; } catch (e) {}
        try {
          const b = f._ar && f._ar.byName && f._ar.byName.pelvis;
          if (b) { const t = b.translation(); d.physPelvis = [+t.x.toFixed(2), +t.y.toFixed(2), +t.z.toFixed(2)]; const v = b.linvel(); d.physPelvisVel = [+v.x.toFixed(2), +v.y.toFixed(2), +v.z.toFixed(2)]; }
          else d.physPelvis = null;
          d.hasAR = !!f._ar;
        } catch (e) { d.physPelvis = 'ERR'; }
        try { const v = f._arV && f._arV.pelvis; d.arvPelvis = v ? [+v.pos.x.toFixed(2), +v.pos.y.toFixed(2), +v.pos.z.toFixed(2)] : null; } catch (e) {}
        try {
          const m = f.model;
          if (m) {
            const ud = m.userData || {};
            d.model = { mapped: Array.isArray(ud.mapped) ? ud.mapped.length : 0, autoRig: !!ud.autoRig, posY: +m.position.y.toFixed(2), posX: +m.position.x.toFixed(2), yBase: ud.yBase, fitScale: ud.fitScale, clipW: ud.clipW, hasClipBones: !!ud.clipBones, url: f.modelUrl || null };
            // Mesh hips-bone world Y: where the VISIBLE pelvis actually is.
            try {
              const BN = ud.boneByName || {};
              let hb = null;
              for (const k in BN) { if (/hip|pelvis/i.test(k)) { hb = BN[k]; break; } }
              if (!hb && ud.mapped) { const mp = ud.mapped.find(x => x && x.bone && /hip|pelvis/i.test(x.bone.name || '')); if (mp) hb = mp.bone; }
              if (hb) { const v = new THREE.Vector3(); hb.getWorldPosition(v); d.meshHipsY = +v.y.toFixed(2); d.meshHipsBone = hb.name; }
              else d.meshHipsY = null;
            } catch (e) { d.meshHipsY = 'ERR'; }
          } else d.model = null;
        } catch (e) { d.model = 'ERR'; }
        out.fighters.push(d);
      }
    } catch (e) { out.fightersErr = String(e.message).slice(0, 120); }
    return out;
  });

  const rows = [];
  for (let i = 0; i < PHASES.length; i++) {
    const p = PHASES[i];
    const ax = p <= CONTACT ? lerp(-2.2, 1.7, p / CONTACT) : lerp(1.7, 2.05, (p - CONTACT) / (1 - CONTACT));
    const rx = p <= CONTACT ? 2.2 : lerp(2.2, 2.75, (p - CONTACT) / (1 - CONTACT));
    const pr = p < CONTACT ? -1 : (p - CONTACT) / (1 - CONTACT);
    await page.evaluate(({ p, ax, rx, pr }) => {
      window.__GORE.pa = p; window.__GORE.ax = ax; window.__GORE.rx = rx; window.__GORE.pr = pr;
    }, { p, ax, rx, pr });
    await sleep(900);
    const d = await diag();
    const clipP = samplePose(clipP1, p * clipP1.dur);
    const clipR = pr >= 0 ? samplePose(clipRecv, pr * clipRecv.dur) : null;
    const row = { phase: p, ax: +ax.toFixed(2), rx: +rx.toFixed(2), pr: pr < 0 ? -1 : +pr.toFixed(2),
      clipP1PelvisY: r3(clipP.pelvis[1]), clipP1HipLY: r3(clipP.hipL[1]),
      clipRecvPelvisY: clipR ? r3(clipR.pelvis[1]) : null, diag: d };
    rows.push(row);
    const f0 = d.fighters[0] || {}, f1 = d.fighters[1] || {};
    const jpy = (f) => (f.J && f.J.pelvis) ? f.J.pelvis.pos[1] + '/' + f.J.pelvis.tgt[1] : '?';
    const wpy = (f) => (f.worldPelvis) ? f.worldPelvis[1] : '?';
    const ppy = (f) => (f.physPelvis) ? f.physPelvis[1] : (f.hasAR ? 'noBody' : 'noAR');
    const mhy = (f) => (f.meshHipsY != null) ? f.meshHipsY : '?';
    const mpy = (f) => (f.model && f.model.posY != null) ? f.model.posY : '?';
    console.log(`phase=${p} fps~${(d.frames / Math.max(1, d.framesAgeS)).toFixed(1)} ` +
      `P1[${f0.state} J=${jpy(f0)} cj=${f0.cjPelvis ? f0.cjPelvis[1] : '?'} wJ=${wpy(f0)} phys=${ppy(f0)} meshHips=${mhy(f0)} modelY=${mpy(f0)} mapped=${f0.model ? f0.model.mapped : '?'}] ` +
      `P2[${f1.state} J=${jpy(f1)} wJ=${wpy(f1)} phys=${ppy(f1)} meshHips=${mhy(f1)} modelY=${mpy(f1)}] ` +
      `BPHYS=${d.BPHYS_ready} RK_BODY=${d.RK_BODY} gs=${d.gameState}`);
    if (i === 3 || i === 6 || i === 10 || i === 14) await shot('probe-f' + String(i).padStart(2, '0') + '.png');
  }
  fs.writeFileSync(path.join(OUT, 'probe.json'), JSON.stringify(rows, null, 1));
  console.log('wrote probe.json rows=' + rows.length);

  await page.evaluate(() => { try { clearInterval(window.__GORE_TICK); } catch (e) {} });
  await closeGame(g, OUT, 'probe-gore', { shots: fs.readdirSync(OUT).filter(f => f.endsWith('.png')), phases: PHASES, matchup });
  console.log('DONE');
})().catch(e => { console.error('FATAL: ' + (e && e.stack || e)); process.exit(1); });
