// rigfix_repro.cjs — reproduce + MEASURE the twisted-limb bug in the Bannon web engine.
// READ-ONLY wrt the repo: no file in ~/workspace/bannon-upgrade is modified. All posing is
// runtime instrumentation through the page's own hooks (state, STUDIO.work, window flags).
//
// Method (phase-posed capture — SwiftShader runs ~1fps, live capture cannot work):
//   P1 = BANNON (BANNON_rigged.glb), P2 = VIPER (VIPER.glb), the GLB defaults.
//   P1 is the subject in every capture; P2 stands calm as the opponent reference.
//   Each situation is captured TWICE: retarget ON (normal) and retarget OFF (calm +
//   GLB_NATIVE_POSE, bones reset to restQuat).
//   (a) mid-getup: real state='getup', getupStage=2 (kneel->rising), stateTime pinned
//       mid-stage by a 50ms driver (game frames are ~1s apart, dt clamped 0.05, so the
//       pin holds the interpolation steady and poseGetup itself produces the pose).
//   (b) Gore contact: state='studio' + STUDIO.work = samplePose(AKI_SPEAR_P1, phase)
//       (the pose function itself produces the clip pose — no fight with idle posing),
//       wantMove=0.06 so _locomoting forces the retarget ON (state 'studio' alone is
//       calm, which would hold the bind pose and prove nothing). A window.updateFighterModel
//       wrapper adds the same model-Y rig-follow the engine gives getup/down states, so
//       the low Gore pelvis (0.37m) doesn't leave the model floating.
//   (c) guard/walk: state='idle' + wantMove=0.06 (real poseGuard + gait, retarget ON
//       via _locomoting).
//   window.STATE_CLIP=false for the whole run: the state-clip module would otherwise
//   apply BOX_IDLE / GEN_WALK_FWD (bone-track clips) over the idle/walk poses and the
//   clip block — not the retarget — would own the bones. Its pre-disable stats are
//   recorded so the report can say whether it was live. (Getup/studio never call
//   poseGuard, so STATE_CLIP cannot touch those captures either way.)
//
// Dump (per capture, P1 + P2): per mapped bone — name, fromJ/toJ, local quat, restQuat,
// localFwd, world pos, world quat, local X/Y/Z axes in world space; physics joint world
// positions (worldJoint); and an AIM REPLICATION: the harness recomputes _dl (physics
// segment dir in parent space) and calls the REAL window._aimLocal to predict the bone's
// quaternion, then measures actual-vs-predicted — proving the retarget authored the pose.
// Plus an _aimLocal unit test sweeping target directions across axis boundaries.
//
// Run:
//   BANNON_CHROMIUM=$HOME/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome \
//   NODE_PATH=$HOME/workspace/.pw-tmp/node_modules BANNON_RAPIER_LOCAL=1 \
//   BANNON_NO_VIDEO=1 BANNON_SKIP_SELECT=1 node rigfix_repro.cjs
const path = require('path');
const fs = require('fs');
const ROOT = process.env.BANNON_REPO || '/home/hatch/workspace/bannon-upgrade';
const { bootGame, selectAndFight, sleep } = require(path.join(ROOT, 'tools/harness/harness_lib.cjs'));
const OUT = process.env.BANNON_OUT || '/home/hatch/workspace/bannon-rigfix/repro';
const PORT = 8917;
fs.mkdirSync(OUT, { recursive: true });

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
    } catch (e) { console.log('WARN shot attempt ' + (a + 1) + ' failed ' + name + ': ' + String(e.message).slice(0, 120)); await sleep(3000); }
  }
  console.log('WARN shot FAILED 3x ' + name); return false;
};

// ── in-page dump: one fighter, everything needed to measure twist ─────────────────────────────
const DUMP_FN = (fi) => {
  try {
    const F = (typeof fighters !== 'undefined') ? fighters : [];
    const f = F[fi]; if (!f) return { error: 'no fighter ' + fi };
    const m = f.model; if (!m) return { error: 'fighter ' + fi + ' has no model' };
    const ud = m.userData || {};
    const V = (v) => v ? [+v.x.toFixed(4), +v.y.toFixed(4), +v.z.toFixed(4)] : null;
    const Q = (q) => q ? [+q.x.toFixed(4), +q.y.toFixed(4), +q.z.toFixed(4), +q.w.toFixed(4)] : null;
    const out = {
      name: (f.opts && f.opts.name) || f.name || '?',
      modelUrl: f.modelUrl || null,
      state: f.state, facing: +(f.facing || 0).toFixed(4),
      x: +f.x.toFixed(3), z: +(f.z || 0).toFixed(3),
      wantMove: f.wantMove || 0, vx: f.vx || 0, vz: f.vz || 0,
      walkPhase: f.walkPhase != null ? +f.walkPhase.toFixed(3) : null,
      getupStage: f.getupStage, stateTime: f.stateTime != null ? +f.stateTime.toFixed(3) : null,
      modelYaw: +m.rotation.y.toFixed(4), modelPos: V(m.position),
      modelScale: m.scale ? +m.scale.x.toFixed(4) : null,
      mapped: Array.isArray(ud.mapped) ? ud.mapped.length : 0,
      clipW: ud.clipW != null ? +ud.clipW.toFixed(3) : null,
      clipAbs: !!ud.clipAbs,
      clipBonesPresent: !!ud.clipBones,
      drivenCount: ud.__driven ? Object.keys(ud.__driven).length : 0,
      nativePoseFlag: window.GLB_NATIVE_POSE !== false,
      fps: (window.__T && window.__T.frames && window.__T.t0)
        ? +(window.__T.frames / Math.max(0.001, (performance.now() - window.__T.t0) / 1000)).toFixed(2) : null,
    };
    // facing forward: fighter-local +X rotated by facing about Y -> (cos f, 0, -sin f)
    out.forward = [+Math.cos(f.facing || 0).toFixed(4), 0, +(-Math.sin(f.facing || 0)).toFixed(4)];
    const opp = F[fi === 0 ? 1 : 0];
    if (opp) { const dx = opp.x - f.x, dz = (opp.z || 0) - (f.z || 0); const L = Math.hypot(dx, dz) || 1;
      out.oppDir = [+(dx / L).toFixed(4), 0, +(dz / L).toFixed(4)]; }
    // physics joints (world) + the raw J spring pos/tgt (fighter-local) for diagnosis
    const JL = ['pelvis','spineLow','spineMid','chest','neck','head','shL','shR','elL','elR','wrL','wrR','haL','haR','hipL','hipR','knL','knR','ankL','ankR','ftL','ftR'];
    out.joints = {}; out.jLocal = {};
    for (const j of JL) {
      try { const w = f.worldJoint(j); out.joints[j] = V(w); } catch (e) { out.joints[j] = null; }
      try { const J = f.J && f.J[j]; out.jLocal[j] = J ? { pos: V(J.pos), tgt: V(J.tgt) } : null; } catch (e) { out.jLocal[j] = null; }
    }
    // bones
    out.bones = [];
    m.updateMatrixWorld(true);
    const _e = new THREE.Euler(); const _q = new THREE.Quaternion(); const _v = new THREE.Vector3();
    const _m = new THREE.Matrix4();
    for (const mp of (ud.mapped || [])) {
      const b = mp.bone; if (!b) continue;
      b.getWorldQuaternion(_q);
      _m.makeRotationFromQuaternion(_q);
      const axX = new THREE.Vector3().setFromMatrixColumn(_m, 0);
      const axY = new THREE.Vector3().setFromMatrixColumn(_m, 1);
      const axZ = new THREE.Vector3().setFromMatrixColumn(_m, 2);
      const rec = {
        name: b.name, fromJ: mp.fromJ, toJ: mp.toJ, isLimb: !!mp.isLimb,
        localQ: Q(b.quaternion),
        restQ: b.userData.restQuat ? Q(b.userData.restQuat) : null,
        localFwd: mp.localFwd ? V(mp.localFwd) : null,
        worldPos: V(b.getWorldPosition(new THREE.Vector3())),
        worldQ: Q(_q),
        axisX: V(axX), axisY: V(axY), axisZ: V(axZ),
      };
      // angle of the CURRENT local quat away from rest (0 = untouched by retarget)
      if (b.userData.restQuat) {
        const d = Math.abs(b.quaternion.dot(b.userData.restQuat));
        rec.degFromRest = +(2 * Math.acos(Math.min(1, d)) * 180 / Math.PI).toFixed(1);
      }
      // ── AIM REPLICATION: recompute what the retarget should have produced ──
      try {
        if (mp.localFwd && typeof window._aimLocal === 'function' && b.userData.restQuat) {
          const a = f.worldJoint(mp.fromJ), bb = f.worldJoint(mp.toJ);
          const dir = new THREE.Vector3(bb.x - a.x, bb.y - a.y, bb.z - a.z);
          if (dir.lengthSq() > 1e-9) {
            dir.normalize();
            const par = b.parent;
            const dl = new THREE.Vector3();
            if (par) { par.getWorldQuaternion(_q); dl.copy(dir).applyQuaternion(_q.clone().invert()); }
            else dl.copy(dir);
            const rfl = mp.localFwd.clone().applyQuaternion(b.userData.restQuat);
            const aimQ = new THREE.Quaternion();
            window._aimLocal(rfl, dl, aimQ);
            const pred = aimQ.clone().multiply(b.userData.restQuat);
            // clamp check (LIM_LIMB 170deg / LIM_SPINE 88deg) — report the pre-clamp angle
            const dc = Math.abs(pred.dot(b.userData.restQuat));
            const preClampDeg = 2 * Math.acos(Math.min(1, dc)) * 180 / Math.PI;
            // arm leash: non-attack arms slerp 25% back toward rest
            const isArm = (mp.toJ === 'elL' || mp.toJ === 'haL' || mp.toJ === 'elR' || mp.toJ === 'haR');
            const attacking = (f.state === 'attack' || f.state === 'grab' || f.state === 'grabbed' || f.state === 'deliver');
            if (isArm && !attacking && window.GLB_ARM_HOLD !== false) pred.slerp(b.userData.restQuat, 0.25);
            const dp = Math.abs(b.quaternion.dot(pred));
            rec.aim = {
              dl: V(dl),
              upChoice: (() => { const ax = Math.abs(dl.x), ay = Math.abs(dl.y), az = Math.abs(dl.z);
                if (ay <= ax && ay <= az) return 'Y'; if (az <= ax && az <= ay) return 'Z'; return 'X'; })(),
              upMargin: (() => { const s = [Math.abs(dl.x), Math.abs(dl.y), Math.abs(dl.z)].sort((a, b) => a - b);
                return +(s[1] - s[0]).toFixed(3); })(),
              preClampDeg: +preClampDeg.toFixed(1),
              predictedQ: Q(pred),
              actualVsPredictedDeg: +(2 * Math.acos(Math.min(1, dp)) * 180 / Math.PI).toFixed(1),
            };
          }
        }
      } catch (e) { rec.aimErr = String(e.message).slice(0, 100); }
      out.bones.push(rec);
    }
    try { out.gripik = window.BANNON_GRIPIK && window.BANNON_GRIPIK.stats ? window.BANNON_GRIPIK.stats() : null; } catch (e) {}
    try { out.stateclip = window.BANNON_STATECLIP && window.BANNON_STATECLIP.stats ? window.BANNON_STATECLIP.stats() : null; } catch (e) {}
    return out;
  } catch (e) { return { error: String(e && e.stack || e).slice(0, 400) }; }
};

// ── _aimLocal unit test: sweep target dirs across axis boundaries, look for roll jumps ────────
const AIM_UNIT_FN = () => {
  try {
    if (typeof window._aimLocal !== 'function') return { error: '_aimLocal not on window' };
    const res = {};
    // twist of q about axis t (swing-twist decomposition): angle = 2*atan2(q.xyz . t, q.w)
    const twistDeg = (q, t) => {
      const d = q.x * t.x + q.y * t.y + q.z * t.z;
      return 2 * Math.atan2(d, q.w) * 180 / Math.PI;
    };
    const sweep = (label, fwd, gen) => {
      const rows = [];
      let prev = null, maxJump = 0, maxJumpAt = null;
      for (let i = 0; i <= 360; i += 2) {
        const t = gen(i * Math.PI / 180);
        const q = new THREE.Quaternion();
        window._aimLocal(fwd, t, q);
        let roll = twistDeg(q, t);
        // unwrap relative to prev so a +/-180 branch cut doesn't read as a jump
        if (prev !== null) {
          while (roll - prev > 180) roll -= 360;
          while (roll - prev < -180) roll += 360;
          const j = Math.abs(roll - prev);
          if (j > maxJump) { maxJump = j; maxJumpAt = i; }
        }
        rows.push({ deg: i, roll: +roll.toFixed(1) });
        prev = roll;
      }
      res[label] = { maxJumpDeg: +maxJump.toFixed(1), maxJumpAtDeg: maxJumpAt, rows };
    };
    const V3 = (x, y, z) => new THREE.Vector3(x, y, z);
    const down = V3(0, -1, 0);   // thigh/shin-like rest forward (child hangs below parent)
    // target circles through the planes where the least-parallel axis flips
    sweep('downFwd_targetXY', down, (a) => V3(Math.cos(a), Math.sin(a), 0).normalize());
    sweep('downFwd_targetYZ', down, (a) => V3(0, Math.sin(a), Math.cos(a)).normalize());
    sweep('downFwd_targetXZ', down, (a) => V3(Math.cos(a), -0.15, Math.sin(a)).normalize());
    // arm-like rest forward: child out to the side-down (Mixamo A-pose upper arm, parent space)
    const armFwd = V3(0.3, -0.9, 0.32).normalize();
    sweep('armFwd_targetYZ', armFwd, (a) => V3(0, Math.sin(a), Math.cos(a)).normalize());
    sweep('armFwd_targetXY', armFwd, (a) => V3(Math.cos(a), Math.sin(a), 0).normalize());
    // the REAL rest forwards from the live BANNON bind, swept in the YZ plane (sagittal swing)
    try {
      const f = fighters[0]; const ud = f.model.userData;
      for (const mp of (ud.mapped || [])) {
        if (!mp.localFwd || !mp.bone.userData.restQuat) continue;
        const nm = mp.bone.name;
        if (!/arm|fore|upleg|leg/i.test(nm)) continue;
        const rfl = mp.localFwd.clone().applyQuaternion(mp.bone.userData.restQuat);
        sweep('live_' + nm, rfl, (a) => V3(0, Math.sin(a), Math.cos(a)).normalize());
      }
    } catch (e) { res.liveErr = String(e.message).slice(0, 120); }
    return res;
  } catch (e) { return { error: String(e && e.stack || e).slice(0, 400) }; }
};

(async () => {
  const g = await bootGame({ port: PORT, outDir: OUT, vw: 1024, vh: 640 });
  const { page, log, waitFor } = g;
  CDP = await page.context().newCDPSession(page);

  const waitForGLBs = async (label, timeoutMs = 300000) => {
    const t0 = Date.now();
    while (Date.now() - t0 < timeoutMs) {
      const st = await page.evaluate(() => {
        try {
          const F = (typeof fighters !== 'undefined') ? fighters : (window.FIGHTERS || []);
          return F.slice(0, 2).map(f => {
            try {
              const ud = (f.model && f.model.userData) || {};
              return { name: (f.opts && f.opts.name) || f.name || '?', url: f.modelUrl || null,
                       mapped: Array.isArray(ud.mapped) ? ud.mapped.length : 0, hasModel: !!f.model };
            } catch (e) { return { name: '?', mapped: -1, hasModel: false }; }
          });
        } catch (e) { return []; }
      });
      if (st.length >= 2 && st.every(s => s.mapped >= 10)) {
        console.log('GLBs ready (' + label + '): ' + JSON.stringify(st) + ' in ' + ((Date.now() - t0) / 1000).toFixed(1) + 's');
        return st;
      }
      await sleep(3000);
    }
    console.log('WARN GLBs NOT ready after ' + (timeoutMs / 1000) + 's (' + label + ')');
    return null;
  };

  let matchup = await selectAndFight(g, 'BANNON', 'VIPER');
  console.log('match: ' + matchup);
  // RESILIENCE (loaded machine: the harness's own 30s fight-wait can expire while the
  // starved page is still parsing): if no match started, retry startFight a few times.
  for (let attempt = 1; !matchup && attempt <= 3; attempt++) {
    console.log('match start retry ' + attempt + '/3 — waiting for page to settle');
    await sleep(20000);
    const st = await page.evaluate(() => {
      try {
        const gs = (typeof gameState !== 'undefined') ? gameState : null;
        const nf = (typeof fighters !== 'undefined' && fighters) ? fighters.filter(Boolean).length : 0;
        return { gameState: gs, fighters: nf, hasStartFight: (typeof startFight === 'function') };
      } catch (e) { return { err: String(e.message).slice(0, 80) }; }
    });
    console.log('  page state: ' + JSON.stringify(st));
    if (st && st.hasStartFight) {
      await page.evaluate(() => {
        window.MATCH_SETUP = { p1Name: 'BANNON', p2Name: 'VIPER', p1Alt: null, p2Alt: null, p1Control: 'YOU', p2Control: 'CPU' };
        try { startFight(); } catch (e) {}
      });
      const live = await waitFor(async () => page.evaluate(() => { try { return gameState; } catch (e) { return null; } }) === 'fight', 60000, 'retry startFight()');
      if (live) { matchup = 'BANNON vs VIPER (retry ' + attempt + ')'; console.log('match: ' + matchup); }
    }
  }
  if (!matchup) {
    console.log('FATAL: no match started after retries — aborting, nothing to capture');
    try { await g.ctx.close(); await g.browser.close(); g.srv.close(); } catch (e) {}
    process.exit(2);
  }
  await sleep(3000);
  const glbs = await waitForGLBs('spawn');
  fs.writeFileSync(path.join(OUT, 'glb_status.json'), JSON.stringify(glbs, null, 1));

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
  await waitFor(async () => page.evaluate(() => !document.getElementById('bannonSeqSkipAll')), 60000, 'entrances skipped');
  await sleep(3000);
  await waitForGLBs('post-entrance');

  // camera lock (documented harness hook): FREECAM on + null target = fixed orbit.
  const setCamera = async (tx, ty, tz, dist) => {
    await page.evaluate(({ tx, ty, tz, dist }) => {
      try {
        window.FREECAM.on = true;
        window.FREECAM.tx = tx; window.FREECAM.ty = ty; window.FREECAM.tz = tz;
        window.FREECAM.yaw = 0.6; window.FREECAM.pitch = 0.15; window.FREECAM.dist = dist;
        window.freecamTarget = () => null;
      } catch (e) {}
    }, { tx, ty, tz, dist });
  };
  await setCamera(0, 1.0, 0, 7.5);
  console.log('camera locked (FREECAM, yaw 0.6 pitch 0.15 dist 7.5)');

  // STATE_CLIP: record its stats, then disable it so the retarget is the only bone writer.
  const scBefore = await page.evaluate(() => {
    try { return window.BANNON_STATECLIP ? window.BANNON_STATECLIP.stats() : { present: false }; }
    catch (e) { return { err: String(e.message).slice(0, 100) }; }
  });
  console.log('STATE_CLIP before disable: ' + JSON.stringify(scBefore));
  fs.writeFileSync(path.join(OUT, 'stateclip_before.json'), JSON.stringify(scBefore, null, 1));
  await page.evaluate(() => { window.STATE_CLIP = false; });

  // resolve the Gore clips
  const clipsOk = await page.evaluate(async () => {
    async function resolve(name) {
      try { if (window.__studioClip) { const c = window.__studioClip(name); if (c && c.keys) return true; } } catch (e) {}
      try { if (window.loadClipFor) { window.loadClipFor(name); } } catch (e) {}
      await new Promise(r => setTimeout(r, 2000));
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

  // updateFighterModel wrapper: Gore-model Y-follow (same rig-follow the engine gives
  // getup/down states) so the low Gore pelvis doesn't leave the model floating. Only
  // active while window.__RIG.mode === 'gore'. Chains onto the harness wrapper.
  await page.evaluate(() => {
    try {
      if (typeof window.updateFighterModel === 'function' && !window.updateFighterModel.__rigfix) {
        const o = window.updateFighterModel;
        const w = function (f) {
          const r = o.apply(this, arguments);
          try {
            if (window.__RIG && window.__RIG.mode === 'gore' && f && f.model && !f.ragdoll) {
              const root = f.worldJoint('pelvis');
              const floorY = (typeof RING !== 'undefined' && RING.floorY != null) ? RING.floorY : 0;
              f.model.position.y += (root.y - (floorY + 0.9));
            }
          } catch (e) {}
          return r;
        };
        w.__rigfix = 1; w.__rec = o.__rec; window.updateFighterModel = w;
      }
      window.__RIG_YWRAP = !!(window.updateFighterModel && window.updateFighterModel.__rigfix);
    } catch (e) { window.__RIG_YWRAP = false; }
  });
  console.log('Y-follow wrapper: ' + await page.evaluate(() => window.__RIG_YWRAP));

  // ── the driver: pins states/positions every 50ms; the game loop (~1fps) can never win ──────
  await page.evaluate(() => {
    window.__RIG = { mode: 'off', p1: { x: -1.5, z: 0 }, p2: { x: 1.5, z: 0 }, getupStage: 2, getupT: 0.425, gorePhase: 0.45 };
    const resetBones = (f) => {
      try {
        const m = f && f.model; if (!m || !m.userData.mapped) return;
        for (const mp of m.userData.mapped) {
          if (mp.bone && mp.bone.userData.restQuat) mp.bone.quaternion.copy(mp.bone.userData.restQuat);
        }
      } catch (e) {}
    };
    window.__RIG_TICK = setInterval(() => {
      try {
        const F = (typeof fighters !== 'undefined') ? fighters : [];
        if (!F[0] || !F[1]) return;
        const R = window.__RIG, f1 = F[0], f2 = F[1];
        // P2: always calm, standing, facing P1
        f2.state = 'idle'; f2.wantMove = 0; f2.vx = 0; f2.vz = 0; f2.running = false;
        f2.x = R.p2.x; f2.z = R.p2.z; f2.facing = Math.PI;
        // P1: pinned position + facing in every mode
        f1.x = R.p1.x; f1.z = R.p1.z; f1.vx = 0; f1.vz = 0; f1.running = false; f1.facing = 0;
        if (R.mode === 'off') {
          f1.state = 'idle'; f1.wantMove = 0;
          resetBones(f1); resetBones(f2);
        } else if (R.mode === 'getup') {
          f1.state = 'getup'; f1.getupStage = R.getupStage; f1.stateTime = R.getupT; f1.wantMove = 0;
          resetBones(f2);
        } else if (R.mode === 'gore') {
          f1.state = 'studio'; f1.wantMove = 0.06;
          try { if (typeof STUDIO !== 'undefined') STUDIO.playing = false; } catch (e) {}
          resetBones(f2);
        } else if (R.mode === 'guard') {
          f1.state = 'idle'; f1.wantMove = 0.06;
          resetBones(f2);
        }
      } catch (e) {}
    }, 50);
  });
  console.log('driver installed');

  const setMode = async (mode, extra) => {
    await page.evaluate(({ mode, extra }) => {
      const R = window.__RIG; R.mode = mode;
      if (extra) for (const k in extra) R[k] = extra[k];
      if (mode === 'gore') {
        // STUDIO.work = the Gore clip pose at the requested phase (pose function produces it)
        try {
          const clip = (window.__studioClip && window.__studioClip('AKI_SPEAR_P1')) ||
                       (typeof STUDIO !== 'undefined' && STUDIO.clips && STUDIO.clips['AKI_SPEAR_P1']);
          const ph = R.gorePhase;
          const pose = window.samplePose(clip, ph * (clip.dur || 1));
          if (typeof STUDIO !== 'undefined') { STUDIO.work = pose; STUDIO.playing = false; }
          R.goreApplied = !!pose;
        } catch (e) { R.goreApplied = false; R.goreErr = String(e.message).slice(0, 100); }
      }
    }, { mode, extra: extra || null });
  };
  const setPositions = async (p1x, p2x) => {
    await page.evaluate(({ p1x, p2x }) => {
      window.__RIG.p1.x = p1x; window.__RIG.p2.x = p2x;
    }, { p1x, p2x });
  };
  const dump = async (label) => {
    const d1 = await page.evaluate(DUMP_FN, 0);
    const d2 = await page.evaluate(DUMP_FN, 1);
    const rec = { label, at: new Date().toISOString(), p1: d1, p2: d2 };
    fs.writeFileSync(path.join(OUT, 'dump_' + label + '.json'), JSON.stringify(rec, null, 1));
    console.log('DUMP ' + label + ': p1 state=' + (d1 && d1.state) + ' bones=' + (d1 && d1.bones && d1.bones.length) +
      ' pelvisY=' + (d1 && d1.joints && d1.joints.pelvis && d1.joints.pelvis[1]));
    return rec;
  };
  const settle = async (label, ms) => { console.log('settle ' + label + ' ' + (ms / 1000) + 's'); await sleep(ms); };

  // ── _aimLocal unit test (direct, no game state involved) ───────────────────────────────────
  const aimUnit = await page.evaluate(AIM_UNIT_FN);
  fs.writeFileSync(path.join(OUT, 'aim_unit_test.json'), JSON.stringify(aimUnit, null, 1));
  console.log('AIM UNIT: ' + Object.keys(aimUnit).map(k => k + ' maxJump=' + (aimUnit[k] && aimUnit[k].maxJumpDeg)).join(' | '));

  // ── OFF reference (clean bind pose, both calm) ─────────────────────────────────────────────
  await setMode('off'); await setPositions(-1.5, 1.5); await setCamera(0, 1.0, 0, 7.5);
  await settle('off-ref', 12000);
  const dOff = await dump('off_ref');
  await shot('off-ref.png');

  // ── (a) GETUP, retarget ON ─────────────────────────────────────────────────────────────────
  await setMode('getup', { getupStage: 2, getupT: 0.425 }); await setPositions(-1.5, 1.5); await setCamera(0, 0.9, 0, 7.5);
  await settle('getup-on', 16000);
  const dGetupOn = await dump('getup_on');
  await shot('getup-on.png');
  // ── (a) GETUP, retarget OFF (same spot, calm, bind pose) ───────────────────────────────────
  await setMode('off'); await setPositions(-1.5, 1.5);
  await settle('getup-off', 10000);
  const dGetupOff = await dump('getup_off');
  await shot('getup-off.png');

  // ── (b) GORE contact, retarget ON ──────────────────────────────────────────────────────────
  if (!clipsOk.p1) console.log('WARN Gore clip did not resolve — gore capture will pose from nothing; see report');
  await setMode('gore', { gorePhase: 0.45 }); await setPositions(1.55, 2.2); await setCamera(1.87, 0.9, 0, 7.5);
  await settle('gore-on', 16000);
  const dGoreOn = await dump('gore_on');
  await shot('gore-on.png');
  // phase sweep (dumps only): hunt for roll discontinuities across adjacent phases
  for (const ph of [0.35, 0.40, 0.50, 0.55]) {
    await setMode('gore', { gorePhase: ph });
    await settle('gore-ph' + ph, 9000);
    await dump('gore_ph' + String(ph).replace('.', ''));
  }
  // ── (b) GORE, retarget OFF ─────────────────────────────────────────────────────────────────
  await setMode('off'); await setPositions(1.55, 2.2);
  await settle('gore-off', 10000);
  const dGoreOff = await dump('gore_off');
  await shot('gore-off.png');

  // ── (c) GUARD/WALK, retarget ON ────────────────────────────────────────────────────────────
  await setMode('guard'); await setPositions(-1.5, 1.5); await setCamera(0, 1.0, 0, 7.5);
  await settle('guard-on', 16000);
  const dGuardOn = await dump('guard_on');
  await shot('guard-on.png');
  // ── (c) GUARD, retarget OFF ────────────────────────────────────────────────────────────────
  await setMode('off'); await setPositions(-1.5, 1.5);
  await settle('guard-off', 10000);
  const dGuardOff = await dump('guard_off');
  await shot('guard-off.png');

  await page.evaluate(() => { try { clearInterval(window.__RIG_TICK); } catch (e) {} });
  const shots = fs.readdirSync(OUT).filter(f => f.endsWith('.png'));
  console.log('DONE shots=' + shots.length + ' dumps=' + fs.readdirSync(OUT).filter(f => f.startsWith('dump_')).length);
  await g.ctx.close();
  await g.browser.close(); g.srv.close();
})().catch(e => { console.error('FATAL: ' + (e && e.stack || e)); process.exit(1); });
