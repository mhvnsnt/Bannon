// crowd_2k_capture.cjs — IN-BANNON verification for BANNON_CROWD_2K v1.1.0.
// COORDINATOR-ONLY (runs after the brick is applied + pushed): boots the game
// in headless Chromium via the repo harness and captures before/after in BANNON
// itself. Follows capture_before_after.cjs: ONE boot, live API switches, CDP
// screenshots, GLB wait before shooting.
//
//   BEFORE: BANNON_CROWD_2K.setCrowdMode('kaykit') -> old box crowd + KayKit
//           front row (the opt-in; was the default before v1.1.0).
//   AFTER:  setCrowdMode('2k') -> the 2K crowd (the default, everywhere).
//           No FORCE flag needed — the default is on in every arena.
//   Shots: wide (bowl full) + close + ringside cheer + wave + ENTRANCE
//          (from the stage, down the ramp) + RAMP (from the ring, up the
//          ramp) — the entrance views are the layout proof: the ramp must
//          read clear, no crowd in the entrance way.
//   Ramp check: counts 2K fans + old-crowd instances + KayKit slots standing
//   in the -Z entrance corridor — all three must be 0.
//
// Run: BANNON_CHROMIUM=$HOME/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome \
//      NODE_PATH=$HOME/workspace/.pw-tmp/node_modules BANNON_RAPIER_LOCAL=1 \
//      BANNON_NO_VIDEO=1 BANNON_SKIP_SELECT=1 node tools/harness/crowd_2k_capture.cjs
// Output: ~/workspace/bannon-2k-crowd/evidence/in-bannon/
const path = require('path');
const fs = require('fs');
const ROOT = process.env.BANNON_REPO || '/home/hatch/workspace/bannon-2k-crowd/repo';
const { bootGame, selectAndFight, sleep, closeGame } = require(path.join(ROOT, 'tools/harness/harness_lib.cjs'));
const OUT = process.env.BANNON_OUT || '/home/hatch/workspace/bannon-2k-crowd/evidence/in-bannon';
const PORT = 8921;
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
const setCam = async (page, x, y, z, lx, ly, lz) => {
  await page.evaluate(([x, y, z, lx, ly, lz]) => {
    try{
      camera.position.set(x, y, z); camera.lookAt(lx, ly, lz); camera.updateMatrixWorld(true);
      if (typeof window !== 'undefined') window.__crowd2kCamHold = true;
    }catch(e){}
  }, [x, y, z, lx, ly, lz]);
  await sleep(1500);
};
// Counts anything standing in the -Z entrance corridor (the ramp): 2K fans,
// old-crowd instances, and KayKit slots. All must be 0.
const rampCheck = async (page) => page.evaluate(() => {
  try{
    var out = { fans2k: 0, fans2kOnRamp: 0, fans2kOnRampTrueZ: 0, fans2kOnRampHigh: 0, oldOnRamp: 0, kaykitSlots: 0, kaykitOnRamp: 0 };
    var C = window.BANNON_CROWD_2K;
    if (C && C._debug){
      var dir = C._debug.getStageDir();
      var fans = C._debug.getFans();
      out.fans2k = fans.length;
      fans.forEach(function(f){
        var along = f.seat.x*dir.x + f.seat.z*dir.z;
        var cross = -f.seat.x*dir.z + f.seat.z*dir.x;
        // HEIGHT GATE (y < 3 m): the ramp is at ground level. The WM bowl's
        // upper deck wraps all the way around, so upper-deck fans sit above
        // the stage side at 7-14 m — they do not block the entrance.
        if (along > 3.0 && Math.abs(cross) < 2.2){
          if (f.seat.y < 3.0) out.fans2kOnRamp++; else out.fans2kOnRampHigh++;
        }
        if (f.seat.z < -3.0 && Math.abs(f.seat.x) < 2.2 && f.seat.y < 3.0) out.fans2kOnRampTrueZ++;
      });
      out.stageDir = dir; out.mode = C.crowdMode(); out.active2K = C.status().active2K;
    }
    (window.__crowdIMs || []).forEach(function(im){
      var arr = im.instanceMatrix.array;
      for (var i = 0; i < im.count; i++){
        if (arr[i*16+14] < -3.0 && Math.abs(arr[i*16+12]) < 2.2) out.oldOnRamp++;
      }
    });
    // Bodies only (the meaningful count): each member's FIRST part is the
    // body (add('body', 0, ...) — local offset 0, so the body sits at the
    // member's (px, pz)). Arms/phones/signs are parts of a fan standing
    // outside the corridor (an arm reaches at most 0.25 m in — 0.65 m clear
    // of the ramp edge at |x|=1.3). __crowdMembers is the engine's list.
    out.oldBodies = 0; out.oldBodiesOnRamp = 0;
    (window.__crowdMembers || []).forEach(function(m){
      if (!m.parts || !m.parts.length) return;
      var p0 = m.parts[0];
      var arr = p0.im.instanceMatrix.array, i = p0.i;
      out.oldBodies++;
      if (arr[i*16+14] < -3.0 && Math.abs(arr[i*16+12]) < 2.2) out.oldBodiesOnRamp++;
    });
    var K = window.BANNON_KAYKIT;
    if (K && K.slots){
      out.kaykitSlots = K.slots.length;
      K.slots.forEach(function(s){ if (s.z < -3.0 && Math.abs(s.x) < 2.2) out.kaykitOnRamp++; });
      out.kaykitPatched = !!K.slots.__crowd2kPatched;
    }
    return out;
  }catch(e){ return { error: String(e.message).slice(0, 120) }; }
});

(async () => {
  const g = await bootGame({ port: PORT, outDir: OUT, vw: 1280, vh: 720 });
  const { page, log } = g;
  CDP = await page.context().newCDPSession(page);
  const metrics = {};

  // Start a match so the arena + crowd are live (GLB fighters load in background).
  try { await selectAndFight(g, 'PANTERA', 'BANNON'); } catch (e) { console.log('WARN selectAndFight: ' + String(e.message).slice(0, 150)); }
  await sleep(8000);

  // ---- BEFORE: KayKit mode (the opt-in; the old default) ----
  const before = await page.evaluate(() => {
    try{
      if (window.BANNON_CROWD_2K) window.BANNON_CROWD_2K.setCrowdMode('kaykit');
      return { crowd2k: !!(window.BANNON_CROWD_2K), mode: (window.BANNON_CROWD_2K && window.BANNON_CROWD_2K.crowdMode()), oldIMs: (window.__crowdIMs || []).length, kaykit: !!(window.BANNON_KAYKIT && window.BANNON_KAYKIT.members && window.BANNON_KAYKIT.members.length) };
    }catch(e){ return { error: String(e.message).slice(0, 120) }; }
  });
  console.log('before state: ' + JSON.stringify(before));
  metrics.beforeRamp = await rampCheck(page);
  console.log('before ramp: ' + JSON.stringify(metrics.beforeRamp));
  await setCam(page, 0, 14, -40, 0, 2.5, 0);
  await shot('inbannon-before-wide.png');
  await setCam(page, 0, 2.6, -14.5, 0, 1.0, 0);
  await shot('inbannon-before-entrance.png');
  metrics.before = await page.evaluate(() => { try{ return { calls: renderer.info.render.calls, tris: renderer.info.render.triangles }; }catch(e){ return null; } });

  // ---- AFTER: 2K crowd (the default), high quality ----
  const after = await page.evaluate(async () => {
    const out = {};
    try{
      const C2 = window.BANNON_CROWD_2K;
      if (!C2) return { error: 'no BANNON_CROWD_2K' };
      C2.setQuality('high');
      C2.setCrowdMode('2k');
      // If the ARENA lane has not landed a bowl yet, load the Raw bowl GLB here
      // (PR #141 path) with the brick's default transform so seats sit on it.
      if (!window.BANNON_ARENA_2K || !window.BANNON_ARENA_2K.bowlObject){
        try{
          const gltf = await new Promise((res, rej) => {
            new THREE.GLTFLoader().load('assets/reference/wwe2k19/glb/arenas/arstadium00029.glb', res, undefined, rej);
          });
          const bowl = gltf.scene;
          bowl.scale.set(0.65, 0.65, 0.65);
          bowl.rotation.y = -Math.PI/2;   // v1.1.0: stage gap faces -Z (Bannon's ramp)
          (window.arenaGroup || scene).add(bowl);
          out.bowl = 'loaded-local-raw';
        }catch(e){ out.bowl = 'FAILED ' + String(e.message).slice(0, 100); }
      } else out.bowl = 'arena-lane';
      out.status = C2.status();
    }catch(e){ out.error = String(e.message).slice(0, 200); }
    return out;
  });
  console.log('after state: ' + JSON.stringify(after));
  await sleep(3000);
  metrics.afterRamp = await rampCheck(page);
  console.log('after ramp: ' + JSON.stringify(metrics.afterRamp));
  await setCam(page, 0, 14, -40, 0, 2.5, 0);
  await shot('inbannon-after-wide.png');
  await setCam(page, 0, 8, 26, 0, 1.5, 0);
  await shot('inbannon-after-broadcast.png');
  await setCam(page, 0, 2.1, 10.6, 0, 1.6, -8);
  await shot('inbannon-after-close.png');
  await setCam(page, 0, 2.6, -14.5, 0, 1.0, 0);
  await shot('inbannon-after-entrance.png');
  await setCam(page, 0, 1.8, 2.0, 0, 1.2, -12);
  await shot('inbannon-after-ramp.png');
  await setCam(page, 7.5, 1.7, 7.5, -2, 1.3, -3);
  await page.evaluate(() => { try{ window.BANNON_CROWD_2K.cheer(1); }catch(e){} });
  await sleep(2500);
  await shot('inbannon-after-ringside-cheer.png');
  await page.evaluate(() => { try{ window.BANNON_CROWD_2K.startWave(); }catch(e){} });
  await sleep(2500);
  await setCam(page, 0, 14, -40, 0, 2.5, 0);
  await shot('inbannon-after-wave.png');
  metrics.after = await page.evaluate(() => {
    try{ return { calls: renderer.info.render.calls, tris: renderer.info.render.triangles, crowd: window.BANNON_CROWD_2K.status() }; }catch(e){ return null; }
  });
  metrics.beforeState = before; metrics.afterState = after;
  fs.writeFileSync(path.join(OUT, 'metrics.json'), JSON.stringify(metrics, null, 2));
  const shots = fs.readdirSync(OUT).filter(f => f.endsWith('.png'));
  await closeGame(g, OUT, 'crowd-2k', { shots });
  console.log('DONE shots=' + shots.join(','));
})().catch(e => { console.error('FATAL: ' + (e && e.stack || e)); process.exit(1); });
