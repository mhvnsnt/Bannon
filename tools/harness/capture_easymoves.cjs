// capture_easymoves.cjs — phase-posed capture of EVERY easy-move batch move on
// real rigged GLB bodies (BANNON vs VIPER) in the REAL Bannon engine.
// Generalizes the coordinator's capture_gore.cjs (same method: live capture
// cannot catch 0.15-0.95s moves at ~1fps SwiftShader, so this poses BOTH
// fighters directly from the real No Mercy clip data, one phase at a time,
// and screenshots each phase). The BODY POSE is real clip data at every
// frame; only the travel is staged (converter v1 dropped OM-x/z).
//
// Run AFTER any other capture (one Chromium at a time):
//   BANNON_CHROMIUM=$HOME/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome \
//   NODE_PATH=$HOME/workspace/.pw-tmp/node_modules BANNON_RAPIER_LOCAL=1 \
//   BANNON_NO_VIDEO=1 BANNON_SKIP_SELECT=1 BANNON_REPO=$HOME/workspace/bannon-upgrade-easymoves \
//   node capture_easymoves.cjs
// Output: ~/workspace/bannon-upgrade-easymoves-stage/frames/<slug>-fNN.png
//
// Staging honesty: moves whose game clip has NO receiver (running attacks,
// big boot, dives, elbow drop) use the generic Spear impact reaction
// (AKI_SPEAR_P1__RECV, labelled generic) or a downed pose (the last frame of
// AKI_FALLAWAY_SLAM_P1__RECV, pelvis 0.19m — flat on the mat). Single punches
// leave the receiver idle — a jab does not knock a wrestler down.
const path = require('path');
const fs = require('fs');
const ROOT = process.env.BANNON_REPO || '/home/hatch/workspace/bannon-upgrade-easymoves';
const { bootGame, selectAndFight, sleep, closeGame } = require(path.join(ROOT, 'tools/harness/harness_lib.cjs'));
const OUT = process.env.BANNON_OUT || '/home/hatch/workspace/bannon-upgrade-easymoves-stage/frames';
const PORT = 8927; // 8917 was taken by another lane's models_verify run (2026-11-19)
fs.mkdirSync(OUT, { recursive: true });

// slug, p1 clip, recv clip (null = receiver idle), type, contact phase.
// recvGeneric: the receiver clip is the generic Spear reaction, not a
// dedicated victim clip for this move. recvDowned: the receiver is posed
// flat on the mat (last frame of the Fallaway victim clip) throughout.
const MOVES = [
  { slug: 'clothesline', p1: 'AKI_CLOTHESLINE_P1', recv: 'AKI_CLOTHESLINE_P1__RECV', type: 'stand', contact: 0.5 },
  { slug: 'clothesline-from-hell', p1: 'AKI_CLOTHESLINE_FROM_HELL_P1', recv: 'AKI_SPEAR_P1__RECV', recvGeneric: true, type: 'run', contact: 0.5 },
  { slug: 'lariat', p1: 'AKI_LARIAT_P1', recv: 'AKI_LARIAT_P1__RECV', type: 'grapple', contact: 0.5 },
  { slug: 'flying-lariat', p1: 'AKI_FLYING_LARIAT_P1', recv: 'AKI_SPEAR_P1__RECV', recvGeneric: true, type: 'run', contact: 0.55 },
  { slug: 'big-boot', p1: 'AKI_BIG_BOOT', recv: 'AKI_SPEAR_P1__RECV', recvGeneric: true, type: 'stand', contact: 0.5 },
  { slug: 'fallaway-slam', p1: 'AKI_FALLAWAY_SLAM_P1', recv: 'AKI_FALLAWAY_SLAM_P1__RECV', type: 'fallaway', contact: 0.5 },
  { slug: 'running-knee', p1: 'AKI_RUNNING_KNEE_STRIKE_P1', recv: 'AKI_RUNNING_KNEE_STRIKE_P1__RECV', type: 'run', contact: 0.5 },
  { slug: 'diving-elbow', p1: 'AKI_DIVING_ELBOW_P1', recv: 'AKI_FALLAWAY_SLAM_P1__RECV', recvDowned: true, type: 'dive', contact: 0.7 },
  { slug: 'downward-elbow', p1: 'AKI_DOWNWARD_ELBOW', recv: null, type: 'stand', contact: 0.5 },
  { slug: 'elbow-drop', p1: 'AKI_ELBOW_DROP_P1', recv: 'AKI_FALLAWAY_SLAM_P1__RECV', recvDowned: true, type: 'ground', contact: 0.6 },
  { slug: 'jab', p1: 'AKI_JAB', recv: null, type: 'stand', contact: 0.5 },
  { slug: 'straight-punch', p1: 'AKI_STRAIGHT_PUNCH', recv: null, type: 'stand', contact: 0.5 },
  { slug: 'hook-punch', p1: 'AKI_HOOK_PUNCH', recv: null, type: 'stand', contact: 0.5 },
  { slug: 'uppercut', p1: 'AKI_UPPERCUT', recv: null, type: 'stand', contact: 0.5 },
  { slug: 'tie-up', p1: 'AKI_TIE_UP_P1', recv: 'AKI_TIE_UP_P1__RECV', type: 'grapple', contact: 0, phases: [0, 0.5, 1.0] },
  { slug: 'rebound-powerbomb', p1: 'PowerbombWhip', recv: null, type: 'stand', contact: 0.5 },
];
// BANNON_ONLY=slug,slug restricts the run to those moves (run 24: the three
// RECV down-proof moves). Unset = the full list.
const ONLY = (process.env.BANNON_ONLY || '').split(',').map((s) => s.trim()).filter(Boolean);
const MOVES_RUN = ONLY.length ? MOVES.filter((m) => ONLY.includes(m.slug)) : MOVES;
const DEFAULT_PHASES = [0, 0.2, 0.4, 0.6, 0.8, 1.0];
const lerp = (a, b, t) => a + (b - a) * t;

// Root staging per move type. Returns { ax, rx, pr } for phase p.
// pr: receiver phase (-1 = leave the receiver unposed / idle).
function stage(mv, p) {
  const c = mv.contact;
  const recvAfter = mv.recv && !mv.recvDowned && c > 0
    ? (p < c ? -1 : (p - c) / (1 - c)) : (mv.recvDowned ? 1.0 : -1);
  const recvTogether = mv.recv && !mv.recvDowned && c === 0 ? p : null;
  switch (mv.type) {
    case 'stand':
      return { ax: -0.55, rx: 0.55, pr: mv.recv ? recvAfter : -1 };
    case 'run': {
      const ax = p <= c ? lerp(-2.2, 0.4, p / c) : lerp(0.4, 0.7, (p - c) / (1 - c));
      const rx = p <= c ? 0.9 : lerp(0.9, 1.7, (p - c) / (1 - c));
      return { ax, rx, pr: mv.recv ? recvAfter : -1 };
    }
    case 'grapple': {
      // The pair moves together from phase 0 (a grapple, not a strike).
      const rx = p <= c ? 0.35 : lerp(0.35, 1.1, (p - c) / (1 - c));
      return { ax: -0.35, rx, pr: recvTogether !== null ? recvTogether : (mv.recv ? p : -1) };
    }
    case 'fallaway': {
      // The victim is thrown overhead and lands BEHIND the attacker.
      const rx = p <= 0.5 ? 0.35 : lerp(0.35, -1.4, (p - 0.5) / 0.5);
      return { ax: -0.35, rx, pr: p };
    }
    case 'dive': {
      const ax = p <= c ? lerp(-1.4, 0.3, p / c) : 0.3;
      return { ax, rx: 0.5, pr: 1.0 }; // receiver downed throughout
    }
    case 'ground':
      return { ax: 0.2, rx: 0.5, pr: 1.0 }; // receiver downed throughout
    default:
      return { ax: -0.55, rx: 0.55, pr: -1 };
  }
}

let CDP = null;
// page.evaluate with a hard timeout: under heavy contention (several
// SwiftShader sessions on 1.5 shared CPUs) an evaluate can hang for many
// minutes without Playwright's default timeout firing, wedging the run
// (run 6: 9.5 min with no output, node idle). A timed-out evaluate rejects
// so the caller can retry or move on instead of hanging forever.
const evalT = (page, fn, arg, ms = 30000) => Promise.race([
  arg === undefined ? page.evaluate(fn) : page.evaluate(fn, arg),
  new Promise((_, rej) => setTimeout(() => rej(new Error('evaluate timeout ' + ms + 'ms')), ms)),
]);
const shot = async (name) => {
  for (let a = 0; a < 3; a++) {
    try {
      const { data } = await Promise.race([
        CDP.send('Page.captureScreenshot', { format: 'png' }),
        new Promise((_, rej) => setTimeout(() => rej(new Error('cdp screenshot timeout 90s')), 90000)),
      ]);
      fs.writeFileSync(path.join(OUT, name), Buffer.from(data, 'base64'));
      return true;
    } catch (e) {
      console.log('WARN shot attempt ' + (a + 1) + ' failed ' + name + ': ' + String(e.message).slice(0, 120));
      await sleep(3000);
    }
  }
  console.log('WARN shot FAILED 3x ' + name);
  return false;
};

(async () => {
  const g = await bootGame({ port: PORT, outDir: OUT, vw: 1024, vh: 640 });
  const { page } = g;
  CDP = await page.context().newCDPSession(page);

  const waitForGLBs = async (label, timeoutMs = 120000) => {
    const t0 = Date.now();
    while (Date.now() - t0 < timeoutMs) {
      let st = [];
      try {
        st = await evalT(page, () => {
          try {
            const F = (typeof fighters !== 'undefined') ? fighters : (window.FIGHTERS || []);
            return F.slice(0, 2).map(f => {
              try {
                const ud = (f.model && f.model.userData) || {};
                return { name: (f.opts && f.opts.name) || f.name || '?', mapped: Array.isArray(ud.mapped) ? ud.mapped.length : 0, hasModel: !!f.model };
              } catch (e) { return { name: '?', mapped: -1, hasModel: false }; }
            });
          } catch (e) { return []; }
        }, undefined, 25000);
      } catch (e) { st = []; }
      if (st.length >= 2 && st.every(s => s.mapped >= 10)) {
        console.log('GLBs ready (' + label + '): ' + JSON.stringify(st) + ' in ' + ((Date.now() - t0) / 1000).toFixed(1) + 's');
        return true;
      }
      await sleep(3000);
    }
    console.log('WARN GLBs NOT ready after ' + (timeoutMs / 1000) + 's (' + label + ') — posing anyway, models may be procedural');
    return false;
  };

  const matchup = await selectAndFight(g, 'BANNON', 'VIPER');
  console.log('match: ' + matchup);
  const spawned = await evalT(page, () => {
    try { return (typeof fighters !== 'undefined' ? fighters : []).slice(0, 2).map(f => { try { return (f.opts && f.opts.name) || f.name || f.specName || '?'; } catch (e) { return '?'; } }); }
    catch (e) { return []; }
  }, undefined, 30000).catch(() => []);
  console.log('spawned: ' + JSON.stringify(spawned));

  // KILL THE SELECT SCREEN'S DELAYED OPEN. btnFight's openSelectWhenReady
  // retry chain (60 x 100ms timers, massively delayed under SwiftShader
  // load) can fire openSelect() MINUTES after selectAndFight hid the
  // screen — and openSelect() -> spawnPreview() REBUILDS the fighters and
  // sets gameState='menu_select', destroying the live match (runs 3-4
  // filmed the VS screen / a menu_select game). Neutralize both entry
  // points, then re-start the match if it was already knocked back.
  await evalT(page, () => {
    window.openCharacterSelect = function () {};
    window.openSelectWhenReady = function () {};
    try { const cs = document.getElementById('charSelect'); if (cs) cs.classList.remove('show'); } catch (e) {}
  }, undefined, 30000).catch((e) => console.log('WARN kill-switch evaluate failed: ' + e.message));
  // A timed-out check is UNKNOWN, not "not fight" — never re-start the match
  // on a timeout (run 11: the pre-capture check timed out under contention
  // and the fail-fast killed a live match). Restart only on a DEFINITIVE
  // non-'fight' reading, and only once.
  let restarted = false;
  for (let i = 0; i < 20; i++) {
    let gs = 'TIMEOUT';
    try { gs = await evalT(page, () => { try { return new Function('return gameState')(); } catch (e) { return null; } }, undefined, 25000); }
    catch (e) { gs = 'TIMEOUT'; }
    if (gs === 'fight') { console.log('gameState: fight (match live)'); break; }
    if (gs !== 'TIMEOUT' && gs !== null && !restarted) {
      console.log('gameState is ' + gs + ' — re-starting the match');
      restarted = true;
      try { await evalT(page, () => { try { new Function('return startFight')()(); } catch (e) {} }, undefined, 25000); } catch (e) {}
    }
    if (i === 19) console.log('WARN gameState never reached fight (last: ' + gs + ') — shooting anyway');
    await sleep(3000);
  }
  // STOP THE ROUND TIMER. The match ends by time-up when roundTimer hits 0
  // (default 99 ticks; under SwiftShader load each tick takes many real
  // seconds, so the match died ~10 min in — run 8 filmed a VIPER WINS
  // screen from f03 on). The engine already supports Infinity ('∞' on the
  // clock, no countdown interval). Kill the interval + pin Infinity now,
  // and re-assert it in the driver tick so nothing can restart it.
  await evalT(page, () => {
    try {
      if (typeof roundTimerInterval !== 'undefined' && roundTimerInterval) { clearInterval(roundTimerInterval); roundTimerInterval = null; }
      if (typeof roundTimer !== 'undefined') roundTimer = Infinity;
      var tEl = document.getElementById('timer'); if (tEl) tEl.textContent = '∞';
    } catch (e) {}
  }, undefined, 30000).catch((e) => console.log('WARN timer-stop failed: ' + e.message));
  console.log('round timer stopped (Infinity)');
  await sleep(3000);
  await waitForGLBs('easymoves-spawn');

  // Final verification before the long shot loop: the match MUST be live.
  // If it is not, fail here — shooting 93 frames of a menu is worse than
  // no frames at all. Retry timeouts (unknown state) 3 times first — a
  // single timed-out check must not kill a live match (run 11).
  let gs = 'TIMEOUT';
  for (let a = 0; a < 3 && gs === 'TIMEOUT'; a++) {
    gs = await evalT(page, () => {
      try { const cs = document.getElementById('charSelect'); if (cs) cs.classList.remove('show'); } catch (e) {}
      try { return new Function('return gameState')(); } catch (e) { return null; }
    }, undefined, 30000).catch(() => 'TIMEOUT');
  }
  console.log('gameState before capture: ' + gs);
  if (gs !== 'fight') { console.log('FATAL match is not live (gameState=' + gs + ') — refusing to film a menu'); process.exit(1); }

  // Resolve ALL clips up front (studio registry, lazy loader, or direct fetch;
  // the fetch fallback tries the verbatim name then the uppercased name, since
  // FBX-derived files like POWERBOMBWHIP.json are all-caps on disk).
  // 10-minute race: the resolution legitimately takes minutes (22 clips with
  // 1.2s waits), but a hung page must not wedge the run like run 6.
  // AKI_STANCE is resolved too: the receiver holds it whenever no victim
  // clip is playing, so the CPU AI can't fight on its own mid-capture.
  const allClips = [...new Set([...MOVES_RUN.flatMap(mv => [mv.p1, mv.recv].filter(Boolean)), 'AKI_STANCE'])];
  let clipsOk = null;
  try {
    clipsOk = await evalT(page, async (names) => {
    async function resolve(name) {
      try { if (window.__studioClip) { const c = window.__studioClip(name); if (c && c.keys) return true; } } catch (e) {}
      try { if (window.loadClipFor) { window.loadClipFor(name); } } catch (e) {}
      await new Promise(r => setTimeout(r, 1200));
      try { if (window.__studioClip) { const c = window.__studioClip(name); if (c && c.keys) return true; } } catch (e) {}
      for (const cand of [name, name.toUpperCase()]) {
        try {
          const r = await fetch('/assets/moves/clips/' + cand + '.json');
          if (!r.ok) continue;
          const j = await r.json();
          if (typeof STUDIO !== 'undefined') { STUDIO.clips = STUDIO.clips || {}; STUDIO.clips[name] = j; return !!(j && j.keys); }
        } catch (e) {}
      }
      return false;
    }
    const out = {};
    for (const n of names) out[n] = await resolve(n);
    return out;
  }, allClips, 600000);
  } catch (e) {
    console.log('FATAL clip resolution hung (' + e.message + ') — refusing to shoot without clips');
    process.exit(1);
  }
  console.log('clips: ' + JSON.stringify(clipsOk));
  const missing = Object.entries(clipsOk).filter(([, ok]) => !ok).map(([n]) => n);
  if (missing.length) { console.log('FATAL clips did not resolve: ' + missing.join(', ')); process.exitCode = 1; }

  // Free camera (the engine's own harness hook — see the FREECAM comment in
  // BANNON_v150.html: set window.FREECAM.on=true to drive the camera without
  // the model-viewer hiding the ring/other fighters). The broadcast camera
  // frames the whole ring and the fighters come out tiny; the freecam close
  // fills the frame with the two bodies. Target + distance are re-snapped
  // every phase (the freecam lerps toward P1's chest each frame, which lags
  // at ~1fps SwiftShader, so the phase snap does the framing).
  // FRAMING (tuned over runs 2-5): yaw 0.15 (near-frontal — yaw 0.6 put the
  // camera on VIPER's side and pushed him out of frame), pitch 0.28 (high
  // enough to see OVER the far apron — pitch 0.10 hid the fighters' torsos
  // behind it), dist 4.5 (both fighters + margin at 50° FOV).
  await evalT(page, () => {
    try {
      window.FREECAM.on = true;
      window.FREECAM.yaw = 0.15;
      window.FREECAM.pitch = 0.28;
      window.FREECAM.ty = 1.1;
      window.FREECAM.dist = 5.5;
    } catch (e) {}
  }, undefined, 30000).catch((e) => console.log('WARN freecam setup failed: ' + e.message));
  console.log('freecam on (dist 5.5, yaw 0.15, pitch 0.28)');

  // NEUTER applyShape (set _cj=null). worldJoint reads the `_cj`
  // corrected skeleton when it exists — and _cj goes STALE for the
  // receiver (run 21/22 DIAG: VIPER's spring pelvis 0.19 = flat, his
  // worldJoint pelvis 1.00 = the spawn stance + LEG raise — applyShape
  // evidently doesn't rebuild it for him every frame, likely his update
  // throwing before applyShape runs). With _cj null, worldJoint reads
  // J.pos (the snapped springs) directly, so the retarget poses the
  // models from the clip joints. Page-only, like the poseGuard neuter.
  // (The proportion corrections are lost for the capture — the models
  // use the clips' own proportions, which is more faithful anyway.)
  await evalT(page, () => {
    try {
      if (typeof Fighter !== 'undefined' && Fighter.prototype && Fighter.prototype.applyShape && !Fighter.prototype.applyShape.__capNoop) {
        Fighter.prototype.applyShape = function () { this._cj = null; };
        Fighter.prototype.applyShape.__capNoop = true;
      }
    } catch (e) {}
  }, undefined, 30000).catch((e) => console.log('WARN applyShape neuter failed: ' + e.message));
  console.log('applyShape neutered (page-only, _cj=null so worldJoint reads the springs)');
  // joint targets every frame — it does NOT honor the _clipDriveAt
  // stand-down (only the spring half-life does) — so the springs chase the
  // guard and the models show stances even though the driver snaps the
  // joints (run 18: joints exactly at the clip poses, models in neutral
  // stances). Replacing it with a no-op leaves the joints exactly where
  // the driver snaps them. Page-only: the repo files are untouched, and
  // the change dies with the harness page. Also zero the DIRECTOR idle
  // bounce/guard/sway, which adds small offsets to the targets.
  await evalT(page, () => {
    try {
      if (typeof Fighter !== 'undefined' && Fighter.prototype && Fighter.prototype.poseGuard && !Fighter.prototype.poseGuard.__capNoop) {
        Fighter.prototype.poseGuard = function () {};
        Fighter.prototype.poseGuard.__capNoop = true;
      }
    } catch (e) {}
    try { if (typeof DIRECTOR !== 'undefined' && DIRECTOR.combat) { DIRECTOR.combat.bounce = 0; DIRECTOR.combat.guard = 0; DIRECTOR.combat.sway = 0; } } catch (e) {}
  }, undefined, 30000).catch((e) => console.log('WARN poseGuard neuter failed: ' + e.message));
  console.log('poseGuard neutered (page-only), DIRECTOR idle bounce zeroed');
  // defenseless BANNON and wins by KO/pin ~10 min in (run 14: gameState
  // 'winner' at clothesline-f02, even with the timer stopped). isPlayer is
  // the AI's single source of truth (the AI update runs only for
  // !f.isPlayer fighters) — setting it true on both fighters disables the
  // AI entirely. HP pinned to max as belt-and-braces (no KO from any path).
  // Re-asserted in the driver tick.
  await evalT(page, () => {
    try {
      const F = (typeof fighters !== 'undefined') ? fighters : [];
      F.forEach((f) => { f.isPlayer = true; if (f.maxHp) f.hp = f.maxHp; });
    } catch (e) {}
  }, undefined, 30000).catch((e) => console.log('WARN AI-off failed: ' + e.message));
  console.log('AI off (both fighters isPlayer=true), HP pinned to max');
  // BYPASS THE RAPIER RIGS. worldJoint (what the retarget reads) returns
  // the Rapier articulated-body (_ar) translations when they exist — and
  // the _ar bodies do NOT track the snapped springs (run 19 DIAG: VIPER's
  // spring pelvis 0.19 = flat, his _ar pelvis 0.99 = standing). Setting
  // window.RK_BODY=false makes worldJoint read the springs (via the _cj
  // corrected skeleton, which derives from them every frame) instead.
  // Page-only, re-asserted in the tick. Nothing in a posed capture needs
  // the physics bodies (AI off, no combat).
  await evalT(page, () => { try { window.RK_BODY = false; } catch (e) {} }, undefined, 30000)
    .catch((e) => console.log('WARN RK_BODY off failed: ' + e.message));
  console.log('RK_BODY=false (worldJoint reads the snapped springs)');
  // FORCE THE RETARGET ON. The GLB model holds its own BIND POSE whenever
  // the fighter is "calm" (idle, not attacking/hurt/down — window.GLB_NATIVE_POSE,
  // default on): the joint->bone retarget is skipped entirely, so the model
  // ignores the clip poses and stands in its bind pose. That is why run 9's
  // clothesline f05 showed VIPER standing when the __RECV clip ends flat on
  // the mat (pelvis 0.19m) — his state was idle at render time, while f03/f04
  // caught non-calm moments and showed the clip. Setting the flag false
  // forces the retarget every frame, so the model follows the clip joints.
  // Purely a rendering flag — no state-machine side effects. Re-asserted
  // in the driver tick.
  await evalT(page, () => { try { window.GLB_NATIVE_POSE = false; } catch (e) {} }, undefined, 30000)
    .catch((e) => console.log('WARN native-pose disable failed: ' + e.message));
  console.log('GLB_NATIVE_POSE=false (retarget forced on)');
  // The fighters stand at z=-0.8 (toward the far side) so the near ring
  // posts can't occlude them — at z=0 with the freecam close, the near-left
  // post stood right in front of BANNON (run 7). The receiver holds the
  // AKI_STANCE clip whenever no victim clip is playing (pr<0) — without
  // it the CPU AI fights on its own and the frames show a different move
  // than the one being captured (run 7: VIPER threw his arms up at
  // phase 0.4 of a clothesline he wasn't receiving yet).
  await evalT(page, () => {
    window.__CAP = { p1: null, recv: null, stance: null, pa: 0, pr: -1, ax: -0.55, rx: 0.55 };
    try {
      window.__CAP.stance = window.__studioClip ? window.__studioClip('AKI_STANCE') : STUDIO.clips['AKI_STANCE'];
    } catch (e) {}
    // SNAP, don't just set: studioApplyClipPose only sets joint TARGETS
    // (J.set) and the springs chase them — but the engine's guard/stance
    // pose layers overwrite the targets between driver ticks (they don't
    // all honor the _clipDriveAt stand-down), so the springs chase the
    // guard instead and the models show stances (run 15/17 DIAG: BANNON's
    // hand target 0.96 from the clip, spring sitting at 1.42 = the guard;
    // VIPER's pelvis spring collapsed to 0.24). J.snap sets pos AND tgt
    // instantly; re-snapping every tick (~35ms) holds the joints at the
    // clip pose through the render. studioApplyClipPose still runs first
    // for its _clipDriveAt stamp + clipW bookkeeping.
    // STATE FROM PELVIS HEIGHT: the model's root height (_modelY) only
    // follows the pelvis joint in down-like states (ragdoll/grabbed/down/
    // getup/falling) — otherwise it stays at standing height, so a victim
    // whose joints are flat on the mat renders standing (run 19). Drop the
    // state when the clip puts the pelvis near the mat, else idle. The
    // match can't end from this (AI off, HP pinned, timer dead, no one
    // attempts a pin), and 'down' routes to the neutered poseGuard.
    window.__CAP_APPLY = function (f, clip, phase) {
      try {
        window.studioApplyClipPose(f, clip, phase, 1);
        const pose = window.samplePose ? window.samplePose(clip, phase * (clip.dur || 1)) : null;
        if (pose) {
          for (const j in pose) { const J = f.J[j]; if (J && J.snap) J.snap(pose[j][0], pose[j][1], pose[j][2]); }
          const py = pose.pelvis ? pose.pelvis[1] : 1;
          if (py < 0.45) { if (f.state !== 'down') { f.state = 'down'; } f.stateTime = 0; }
          else if (f.state === 'down') { f.state = 'idle'; f.stateTime = 0; }
        }
      } catch (e) {}
    };
    // RUN 24 — DOWN-RENDER FIX (Mechanism B): the engine's state machine
    // advances down→getup→idle WITHIN one engine frame at SwiftShader dt
    // (~1s), and poseGetup's targets pull the springs ~82% toward a
    // standing rise before the render — so a victim whose clip pelvis is
    // flat (0.19m) renders standing (run 23: every down frame). Wrap
    // updateProcedural: after the original runs (state machine + spring
    // step), re-apply __CAP_APPLY for this fighter — re-snap joints to
    // the clip + re-set state/stateTime — BEFORE applyMesh renders, so
    // the render sees the clip pose with state='down' and _modelY follows
    // the pelvis to the mat. Page-only; dies with the harness page.
    try {
      if (typeof Fighter !== 'undefined' && Fighter.prototype && Fighter.prototype.updateProcedural && !Fighter.prototype.updateProcedural.__capWrapped) {
        const _origUP = Fighter.prototype.updateProcedural;
        const _wrapped = function () {
          _origUP.apply(this, arguments);
          try {
            const C = window.__CAP;
            const F = (typeof fighters !== 'undefined') ? fighters : [];
            if (C && C.p1) {
              const idx = F.indexOf(this);
              if (idx === 0) window.__CAP_APPLY(this, C.p1, C.pa);
              else if (idx === 1) {
                if (C.pr >= 0 && C.recv) window.__CAP_APPLY(this, C.recv, C.pr);
                else if (C.stance) window.__CAP_APPLY(this, C.stance, 0);
              }
            }
          } catch (e) {}
        };
        _wrapped.__capWrapped = true;
        Fighter.prototype.updateProcedural = _wrapped;
      }
    } catch (e) {}
    window.__CAP_TICK = setInterval(() => {
      try {
        // Heartbeat + early-return diagnostics (run 13: the driver silently
        // did nothing — poses never applied — with no error anywhere).
        window.__CAP_TICKS = (window.__CAP_TICKS || 0) + 1;
        const F = (typeof fighters !== 'undefined') ? fighters : [];
        const C = window.__CAP;
        if (window.FREECAM && !window.FREECAM.on) window.FREECAM.on = true;
        if (window.GLB_NATIVE_POSE !== false) { try { window.GLB_NATIVE_POSE = false; } catch (e) {} }
        if (window.RK_BODY !== false) { try { window.RK_BODY = false; } catch (e) {} }
        // CLIP AUTHORITY OFF: the retarget SKIPS any bone stamped in
        // m.userData.__driven (set by the clip block when a bone-carrying
        // clip plays) — and the clip block only clears __driven when it
        // runs, which needs boneOverrides/clipBones set. A stale stamp
        // from an entrance/idle clip blocks the retarget on those bones
        // FOREVER (run 21: VIPER's model never leaves the stance while
        // his joints go flat). window.CLIP_AUTHORITY=false disables the
        // skip (the engine's own documented escape hatch).
        if (window.CLIP_AUTHORITY !== false) { try { window.CLIP_AUTHORITY = false; } catch (e) {} }
        // Keep the AI off + HP pinned (see the neutralize note above).
        try { F.forEach((f) => { if (!f.isPlayer) f.isPlayer = true; if (f.maxHp && f.hp < f.maxHp) f.hp = f.maxHp; }); } catch (e) {}
        // Keep the select screen down (see the race note above).
        var cs = document.getElementById('charSelect');
        if (cs) cs.classList.remove('show');
        // Keep the round timer dead (see the timer note above).
        try {
          if (typeof roundTimer !== 'undefined' && roundTimer !== Infinity) {
            if (typeof roundTimerInterval !== 'undefined' && roundTimerInterval) { clearInterval(roundTimerInterval); roundTimerInterval = null; }
            roundTimer = Infinity;
          }
        } catch (e) {}
        if (!F[0]) { window.__CAP_NOF0 = (window.__CAP_NOF0 || 0) + 1; return; }
        if (!C.p1) { window.__CAP_NOP1 = (window.__CAP_NOP1 || 0) + 1; return; }
        window.__CAP_APPLY(F[0], C.p1, C.pa);
        F[0].x = C.ax; F[0].z = -0.8; F[0].vx = 0; F[0].vz = 0;
        if (F[1]) {
          F[1].x = C.rx; F[1].z = -0.8; F[1].vx = 0; F[1].vz = 0;
          if (C.pr >= 0 && C.recv) window.__CAP_APPLY(F[1], C.recv, C.pr);
          else if (C.stance) window.__CAP_APPLY(F[1], C.stance, 0);
        }
      } catch (e) {}
    }, 50);
  }, undefined, 30000).catch((e) => console.log('WARN driver install failed: ' + e.message));
  console.log('pose driver installed');

  let total = 0, failed = 0;
  for (const mv of MOVES_RUN) {
    if (clipsOk[mv.p1] === false || (mv.recv && clipsOk[mv.recv] === false)) {
      console.log('SKIP ' + mv.slug + ' (clip missing)');
      failed++;
      continue;
    }
    // Set the driver's clips for this move (retry once on a hung evaluate).
    let setOk = false;
    for (let a = 0; a < 2 && !setOk; a++) {
      try {
        await evalT(page, ({ p1, recv }) => {
          const get = (n) => {
            try { if (window.__studioClip) { const c = window.__studioClip(n); if (c && c.keys) return c; } } catch (e) {}
            try { return (typeof STUDIO !== 'undefined' && STUDIO.clips) ? STUDIO.clips[n] : null; } catch (e) { return null; }
          };
          window.__CAP.p1 = get(p1);
          window.__CAP.recv = recv ? get(recv) : null;
        }, { p1: mv.p1, recv: mv.recv }, 45000);
        setOk = true;
      } catch (e) { console.log('WARN clip-set evaluate failed for ' + mv.slug + ' (attempt ' + (a + 1) + ')'); }
    }
    if (!setOk) { console.log('SKIP ' + mv.slug + ' (could not set driver clips)'); failed++; continue; }
    const phases = mv.phases || DEFAULT_PHASES;
    for (let i = 0; i < phases.length; i++) {
      const p = phases[i];
      const { ax, rx, pr } = stage(mv, p);
      // Frame the midpoint of the two bodies; running moves get a wider
      // shot (the attacker starts 3m from the receiver). tz=-0.8 matches
      // the fighters' ring position (see the driver note).
      const dist = mv.type === 'run' ? 7.5 : 5.5;
      let phaseOk = false;
      for (let a = 0; a < 2 && !phaseOk; a++) {
        try {
          await evalT(page, ({ p, ax, rx, pr, dist }) => {
            window.__CAP.pa = p; window.__CAP.ax = ax; window.__CAP.rx = rx; window.__CAP.pr = pr;
            try {
              window.FREECAM.tx = (ax + rx) / 2; window.FREECAM.tz = -0.8; window.FREECAM.ty = 1.1;
              window.FREECAM.dist = dist;
            } catch (e) {}
          }, { p, ax, rx, pr, dist }, 45000);
          phaseOk = true;
        } catch (e) { console.log('WARN phase evaluate failed for ' + mv.slug + ' p=' + p + ' (attempt ' + (a + 1) + ')'); }
      }
      if (!phaseOk) { console.log('SKIP ' + mv.slug + '-f' + String(i).padStart(2, '0') + ' (phase never set)'); failed++; total++; continue; }
      await sleep(900);
      // Read-back diagnostics: prove the driver is alive, the clips are
      // set, the pins hold, and the freecam is on — before the shot.
      // Written with fs.appendFileSync (unbuffered): console.log through
      // the tee pipe can lag the run by many minutes under load (run 16:
      // the log showed nothing for 16 min while frames were landing).
      const diag = await evalT(page, () => {
        try {
          const C = window.__CAP || {};
          const F = (typeof fighters !== 'undefined') ? fighters : [];
          const j0 = (F[0] && F[0].J && F[0].J.pelvis) || {};
          const j0h = (F[0] && F[0].J && F[0].J.haL) || {};
          const j1 = (F[1] && F[1].J && F[1].J.pelvis) || {};
          // Render-chain read-back (run 15: joints track the clip but the
          // MODELS show stances — find which link breaks). NOTE: no
          // getWorldPosition bone reads here — they traverse the bone
          // hierarchy and hung the DIAG evaluate on run 16. Bone
          // quaternions (local, no matrix update) + model root height
          // instead. Fighter names + model URLs rule out a fighter/model
          // swap (run 20: the MODELS show each other's poses).
          let wj0 = null, wj1 = null;
          try { const w = F[0].worldJoint('pelvis'); wj0 = w ? +w.y.toFixed(2) : null; } catch (e) {}
          try { const w = F[1].worldJoint('pelvis'); wj1 = w ? +w.y.toFixed(2) : null; } catch (e) {}
          const boneQ = (f) => {
            try {
              const m = f && f.model;
              if (!m || !m.userData || !m.userData.boneByName) return null;
              const BN = m.userData.boneByName;
              const pb = BN.pelvis || BN.hips || BN.spine;
              if (!pb || !pb.quaternion) return null;
              const q = pb.quaternion;
              return [+q.x.toFixed(2), +q.y.toFixed(2), +q.z.toFixed(2), +q.w.toFixed(2)];
            } catch (e) { return null; }
          };
          return {
            ticks: window.__CAP_TICKS || 0, noF0: window.__CAP_NOF0 || 0, noP1: window.__CAP_NOP1 || 0,
            p1set: !!C.p1, recvSet: !!C.recv, stanceSet: !!C.stance,
            pa: C.pa, pr: C.pr, ax: C.ax, rx: C.rx,
            f0x: F[0] ? +F[0].x.toFixed(2) : null, f1x: F[1] ? +F[1].x.toFixed(2) : null,
            f0pelvisTgt: j0.tgt ? +j0.tgt.y.toFixed(2) : null,
            f0pelvisPos: j0.pos ? +j0.pos.y.toFixed(2) : null,
            f0handTgt: j0h.tgt ? +j0h.tgt.y.toFixed(2) : null,
            f0handPos: j0h.pos ? +j0h.pos.y.toFixed(2) : null,
            f1pelvisTgt: j1.tgt ? +j1.tgt.y.toFixed(2) : null,
            f1pelvisPos: j1.pos ? +j1.pos.y.toFixed(2) : null,
            f0worldPelvisY: wj0, f1worldPelvisY: wj1,
            f0name: F[0] ? ((F[0].opts && F[0].opts.name) || F[0].name || null) : null,
            f1name: F[1] ? ((F[1].opts && F[1].opts.name) || F[1].name || null) : null,
            f0modelUrl: F[0] ? (F[0].modelUrl || (F[0].model && F[0].model.userData && F[0].model.userData.url) || null) : null,
            f1modelUrl: F[1] ? (F[1].modelUrl || (F[1].model && F[1].model.userData && F[1].model.userData.url) || null) : null,
            f0rootY: (F[0] && F[0].model) ? +F[0].model.position.y.toFixed(2) : null,
            f1rootY: (F[1] && F[1].model) ? +F[1].model.position.y.toFixed(2) : null,
            f0pelvisBoneQ: boneQ(F[0]), f1pelvisBoneQ: boneQ(F[1]),
            f0driven: (() => { try { const d = F[0] && F[0].model && F[0].model.userData && F[0].model.userData.__driven; if (!d) return 0; const v = Object.values(d); return v.length + '/' + Math.max(0, ...v).toFixed(2); } catch (e) { return null; } })(),
            f1driven: (() => { try { const d = F[1] && F[1].model && F[1].model.userData && F[1].model.userData.__driven; if (!d) return 0; const v = Object.values(d); return v.length + '/' + Math.max(0, ...v).toFixed(2); } catch (e) { return null; } })(),
            f0state: F[0] ? F[0].state : null, f1state: F[1] ? F[1].state : null,
            f0ar: !!(F[0] && F[0]._ar), f1ar: !!(F[1] && F[1]._ar),
            nativePoseFlag: window.GLB_NATIVE_POSE,
            f1ai: F[1] ? !!F[1].isPlayer : null, f0hp: F[0] ? F[0].hp : null, f1hp: F[1] ? F[1].hp : null,
            freecamOn: !!(window.FREECAM && window.FREECAM.on),
            freecamDist: window.FREECAM ? window.FREECAM.dist : null,
            gs: (() => { try { return new Function('return gameState')(); } catch (e) { return null; } })(),
          };
        } catch (e) { return { err: String(e && e.message || e).slice(0, 100) }; }
      }, undefined, 30000).catch(() => ({ err: 'diag-timeout' }));
      try { fs.appendFileSync(path.join(OUT, '..', 'capture_diag.log'), 'DIAG ' + mv.slug + '-f' + String(i).padStart(2, '0') + ' ' + JSON.stringify(diag) + '\n'); } catch (e) {}
      console.log('DIAG ' + mv.slug + '-f' + String(i).padStart(2, '0') + ' ' + JSON.stringify(diag));
      const name = mv.slug + '-f' + String(i).padStart(2, '0') + '.png';
      const ok = await shot(name);
      total++;
      if (!ok) failed++;
      else console.log('SHOT ' + name + ' phase=' + p + ' ax=' + ax.toFixed(2) + ' rx=' + rx.toFixed(2) + ' pr=' + (pr < 0 ? '-' : pr.toFixed(2)));
    }
  }

  await evalT(page, () => { try { clearInterval(window.__CAP_TICK); } catch (e) {} }, undefined, 15000).catch(() => {});
  const shots = fs.readdirSync(OUT).filter(f => f.endsWith('.png'));
  await closeGame(g, OUT, 'easymoves', { shots, moves: MOVES_RUN.map(m => m.slug), matchup });
  console.log('DONE shots=' + shots.length + ' failed=' + failed);
  if (failed) process.exitCode = 1;
})().catch(e => { console.error('FATAL: ' + (e && e.stack || e)); process.exit(1); });
