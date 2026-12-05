// patch-capture.cjs — builds fix/harness/capture.cjs from the diagnosis harness.
// (Kept as a file because the edits contain backticks/template literals that
// break inside a shell-quoted node -e.)
const fs = require('fs');
const { execSync } = require('child_process');
const SRC = '/home/hatch/workspace/bannon-movement/diagnosis/harness/capture.cjs';
const DST = '/home/hatch/workspace/bannon-movement/fix/harness/capture.cjs';
let s = fs.readFileSync(SRC, 'utf8');
function must(rep, label){
  const before = s;
  s = s.replace(rep[0], rep[1]);
  if (s === before) throw new Error('PATCH MISSED: ' + label);
}

must([`// capture.cjs — MOVEMENT DIAGNOSIS capture for Bannon (diagnosis lane, 2026-11-20).`,
`// capture.cjs — MOVEMENT FIX after-capture (fix lane, 2026-11-20).
// Same harness/phases/moves as the diagnosis capture, with fixes:
// (1) MV.gt double-count fixed (gt advances only in the outermost wrapper),
//     so MV.gt is now REAL game time — phase durations and tick intervals are
//     scaled by 1/6 to cover the same REAL game-seconds as the diagnosis run;
// (2) __PL_AIM bone regex is a substring match (handles the mixamorig: prefix);
// (3) a GORE phase (AKI_SPEAR_P1, fired twice) after the grapple phase;
// (4) menu detection requires the FIGHT button to be visible (the old
//     gameState+bootScreen check false-positived while clips still loaded).
// Serves the test overlay (playability-phone tree + BANNON_MOVEMENT brick).`], 'header');
must([`const ROOT = '/home/hatch/workspace/bannon-upgrade';`,
      `const ROOT = '/home/hatch/workspace/bannon-movement/fix/test-root';`], 'ROOT');
must([`const OUT = '/home/hatch/workspace/bannon-movement/diagnosis/evidence';`,
      `const OUT = '/home/hatch/workspace/bannon-movement/evidence/after';`], 'OUT');
must([`const PORT = 8935;`, `const PORT = 8936;`], 'PORT');

// GT fix: gt + updates advance only in the outermost wrapper.
must([`      const w = function(dt){
        MV.gt += (typeof dt === 'number' && isFinite(dt)) ? dt : 0;
        MV.updates++;
        if (window.__mvIn){ return orig.apply(this, arguments); }`,
`      const w = function(dt){
        // GT FIX (fix lane): advance the recorder clock ONLY in the outermost
        // wrapper — nested re-wraps used to advance it once per layer (~6x).
        if (window.__mvIn){ return orig.apply(this, arguments); }
        MV.gt += (typeof dt === 'number' && isFinite(dt)) ? dt : 0;
        MV.updates++;`], 'GT fix');

// Aim regex: substring match for the mixamorig: prefix.
must([`  const AIM_BONES = /^(Left|Right)(Arm|ForeArm|UpLeg|Leg)$/;`,
      `  const AIM_BONES = /LeftArm|RightArm|LeftForeArm|RightForeArm|LeftUpLeg|RightUpLeg|LeftLeg|RightLeg/; // substring: bone names carry a mixamorig: prefix`], 'aim regex');

// PROBE: add BANNON_MOVEMENT stats.
must([`        clips: (typeof STUDIO !== 'undefined' && STUDIO.clips) ? Object.keys(STUDIO.clips).length : null
      };`,
`        clips: (typeof STUDIO !== 'undefined' && STUDIO.clips) ? Object.keys(STUDIO.clips).length : null,
        movement: (window.BANNON_MOVEMENT && window.BANNON_MOVEMENT.stats) ? window.BANNON_MOVEMENT.stats() : null
      };`], 'probe movement');

// Menu detection: require the FIGHT button to be visible (robust against the
// false positive where gameState is already 'menu' while clips still load).
must([`      if (p.gs === 'menu' && !p.bootVisible) { menuAt = t(); say('MENU reached at ' + menuAt + 's'); break; }`,
`      const btnOk = await ev('(function(){ try{ const b = document.getElementById("btnFight"); return !!(b && b.offsetParent !== null); }catch(e){ return false; } })()');
      if (p.gs === 'menu' && !p.bootVisible && btnOk) { menuAt = t(); say('MENU reached at ' + menuAt + 's'); break; }`], 'menu check');

// Phase durations scaled 1/6 (real game-s = diagnosis real game-s).
must([`  await waitGame(3, null, 'idle');`, `  await waitGame(0.5, null, 'idle'); // 3 clock-s on the old 6x clock = 0.5 real game-s`], 'idle dur');
must([`    await waitGame(8, tick, 'walk');`, `    await waitGame(1.33, tick, 'walk'); // 8 clock-s = 1.33 real`], 'walk dur');
must([`    await waitGame(6, tick, 'run');`, `    await waitGame(1.0, tick, 'run'); // 6 clock-s = 1.0 real`], 'run dur');
must([`    await waitGame(8, tick, 'strike');`, `    await waitGame(1.33, tick, 'strike'); // 8 clock-s = 1.33 real`], 'strike dur');
must([`    await waitGame(12, tick, 'grapple');`, `    await waitGame(2.0, tick, 'grapple'); // 12 clock-s = 2.0 real`], 'grapple dur');
must([`    await waitGame(12, tick, 'getup');`, `    await waitGame(2.0, tick, 'getup'); // 12 clock-s = 2.0 real`], 'getup dur');

// Tick intervals scaled 1/6.
must([`      const want = keys[Math.floor((g - (globalThis.__walkG0 ?? g)) / 2) % 2];`,
      `      const want = keys[Math.floor((g - (globalThis.__walkG0 ?? g)) / 0.33) % 2];`], 'walk tick');
must([`      const want = keys[Math.floor((g - globalThis.__runG0) / 2) % 2];`,
      `      const want = keys[Math.floor((g - globalThis.__runG0) / 0.33) % 2];`], 'run tick');
must([`      if (g - lastStrikeG >= 1.2 && si < strikes.length){`,
      `      if (g - lastStrikeG >= 0.2 && si < strikes.length){`], 'strike tick');
must([`      if (!inGrapple && g - lastGrabG >= 2.5 && grabs < 3){`,
      `      if (!inGrapple && g - lastGrabG >= 0.42 && grabs < 3){`], 'grab tick');

// GORE phase: insert before the GETUP phase.
const gorePhase = `
  // 5b. GORE — 2.0 game-s (fix lane addition). P2 parked 1.2m ahead; P1 fires
  // the Gore (AKI_SPEAR_P1, FLYING) twice via startAttack. Measures the
  // root-motion drive + the launch guard under a flying finisher.
  await setPhase('gore');
  await ev(\`(function(){ try{
    const f0 = fighters[0], f1 = fighters[1];
    f1.x = 1.2; f1.z = 0; f1.state='idle'; f1.stateTime=0;
    f0.x = 0; f0.z = 0; f0.state='idle'; f0.stateTime=0;
    f0.facing = 0; f1.facing = Math.PI;
    if (window.loadClipFor) window.loadClipFor('AKI_SPEAR_P1');
    return 'gore-staged';
  }catch(e){ return 'err:' + String(e.message).slice(0,80); } })()\`);
  {
    let lastGoreG = null, gores = 0, midShot = false;
    const fireGore = async () => {
      const r = await ev(\`(function(){ try{
        const f0 = fighters[0];
        f0.state = 'idle'; f0.stateTime = 0;
        f0.startAttack({name:'GORE', cat:'STRIKE', limb:'RIGHT CROSS', traj:'FLYING', height:'MID', power:90, speed:80});
        return 'gore-fired state=' + f0.state;
      }catch(e){ return 'gore-err:' + String(e.message).slice(0,80); } })()\`);
      say('GORE fire #' + (gores + 1) + ': ' + r);
      gores++;
    };
    const tick = async () => {
      const g = await gameTime();
      if (g == null) return;
      if (lastGoreG == null) lastGoreG = g;
      if (gores < 2 && g - lastGoreG >= 0.8){ await fireGore(); lastGoreG = g; }
      if (!midShot){
        const ap = await ev(\`(function(){ try{ const f=fighters[0]; return (f.state==='attack' && f.attackData && f.attackData.name==='GORE') ? f.attackPhase : null; }catch(e){ return null; } })()\`);
        if (typeof ap === 'number' && ap > 0.35 && ap < 0.6){ midShot = true; await shot('gore-mid.png'); }
      }
    };
    await waitGame(2.0, tick, 'gore');
  }
  await shot('gore-end.png');
  await sample('gore-end');
  await drain();
`;
const getupMarker = `  // 6. GETUP — 12 game-s. Engine's own knockdown entry, then the real fall + getup.`;
if (!s.includes(getupMarker)) throw new Error('PATCH MISSED: getup marker');
s = s.replace(getupMarker, gorePhase + '\n' + getupMarker.replace('12 game-s', '2.0 game-s (12 clock-s)'));

// Final eval: add movement stats + self-test result.
must([`    return { wallSec: +wall.toFixed(1), gameSec: +MV.gt.toFixed(2), updates: MV.updates,
             rAF: MV.rAF, fpsWall: +(MV.rAF / Math.max(1, wall)).toFixed(2),
             gamePerWall: +(MV.gt / Math.max(1, wall)).toFixed(3),
             throws: MV.throws.slice(0, 10) };`,
`    return { wallSec: +wall.toFixed(1), gameSec: +MV.gt.toFixed(2), updates: MV.updates,
             rAF: MV.rAF, fpsWall: +(MV.rAF / Math.max(1, wall)).toFixed(2),
             gamePerWall: +(MV.gt / Math.max(1, wall)).toFixed(3),
             movement: (window.BANNON_MOVEMENT && window.BANNON_MOVEMENT.stats) ? window.BANNON_MOVEMENT.stats() : null,
             movementSelfTest: (window.BANNON_MOVEMENT && window.BANNON_MOVEMENT.selfTest) ? window.BANNON_MOVEMENT.selfTest().ok : null,
             throws: MV.throws.slice(0, 10) };`], 'final eval');

fs.mkdirSync('/home/hatch/workspace/bannon-movement/fix/harness', { recursive: true });
fs.writeFileSync(DST, s);
execSync('node --check ' + DST, { stdio: 'inherit' });
console.log('wrote', DST, s.length, 'bytes, syntax OK');
