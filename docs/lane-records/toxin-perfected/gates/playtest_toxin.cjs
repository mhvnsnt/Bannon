// playtest_toxin.cjs — Toxin (Sting) match verification (INTERNAL PROOF ONLY).
// Adapts the Locomotive harness (playtest_loco.cjs), itself adapted from the
// v2 playtest harness (playtest_v2_run8.cjs): same boot/menu/select flow, same
// instrumentation, but selects TOXIN as P1 (BANNON as P2) and verifies he
// MOVES, GRAPPLES, STRIKES and FINISHES under Bannon physics on the 2K26 rig
// (7 attires re-rigged on the fixed 175-joint rig + vector-strip fix).
// No video is recorded (screenshots + JSON probes are the proof; the Toxin vs
// Locomotive showcase match is a separate lane's deliverable).
//
// Run on the Oracle VM: NODE_PATH=/dev/shm/bannon-pw/node_modules node playtest_toxin.cjs
// Env: BANNON_URL (default http://132.145.194.139/bannon-toxin-test/BANNON_v150.html),
//      BANNON_BARE (default http://132.145.194.139/bannon-toxin-test/),
//      BANNON_CHROMIUM, OUT_DIR.
//
// Pass criteria (all must hold):
//   ROSTER   TOXIN in ROSTER_ALL() on the select screen.
//   PREVIEW  select-screen preview loads sting_havoc89.glb (default attire):
//            skinned meshes > 0, mapped bones >= 19 (the 2K bone map rows),
//            procedural seg hidden.
//   MOVE     P1 x/z changes by > 0.3 under stick input.
//   GRAPPLE  grab button -> grappling state observed (or a grapple move fires).
//   STRIKE   light + heavy land: registerHit fires and P2 hp drops.
//   FINISHER momentum 100 + special button -> a _finisher move fires and P2
//            takes finisher damage (hp drop >= 15) / goes down.
//   NOFROZEN P1's model is not a statue: mapped >= 19 AND the fight screenshots
//            show the model articulated (look-checked by the lane afterwards).
// Known base limits (NOT this lane's failures): pinfalls don't end matches on
// web-upgrade (3-count sets hp=0, nothing calls declareWinner — the showcase
// brick owns that fix); move-clip .jgz 404s are pre-existing on the deployment.
//
// Deltas vs the Locomotive harness (from loco run1's FAIL, 2026-11-22 ~00:40):
//   - PREVIEW polls until the model loads (up to 90s) instead of a fixed 10s
//     sleep — loco's PREVIEW failed on timing alone (mapped 19 by fight-0s).
//   - waitStanding() before every combat phase: loco's P1 went down during
//     the grapple phase and NEVER got back up (dt clamp at ~1.8fps stretches
//     a ~12s get-up to minutes of wall time), so GRAPPLE/STRIKE/FINISHER all
//     ran against a downed P1 with empty startAttack logs. Recovery + retry
//     before failing.
//   - Strikes retry up to 3x (run8 precedent: the 11% reversal roll can eat
//     a landed-looking tap; 2 of 4 reversed in run8, which still verified).
//   - Finisher retries the tap once if nothing fired and P1 is standing.
// NOTE: this verification proves the RIG + PHYSICS in a real match. Toxin's
// real moveset (moveset/) has all-null clips; the engine's fight-time
// moveset is MOVESET_DB (the generator's STRIKER fill). Not a defect —
// stated honestly in the lane report.
//
// RUN 14 (2026-11-22 ~05:50-06:06, COMPLETED — the FINAL run, 970s):
// ROSTER ✓, PREVIEW ✓, MOVE ✓ (2.93). CLOSE 3/3: LIGHT PASS tap 2 (FIRE
// JAB, dist 1.18, dot 1.00, band 'stretch', dmg 87.9, hp drop 41.0);
// HEAVY PASS tap 1 (LEO CROSS, dist 0.90, band 'clean', dmg 330.8, hp drop
// 155.8); GRAPPLE PASS tap 1 (gap 0.85, [grab]). The lunge strikes /
// finisher / grapple under real rules all died with P1 pinned again
// (rollup during the approach). Harness verdict FAIL (STRIKE/FINISHER/
// GRAPPLE false under real rules) — the lane report records the honest
// verdict: Toxin's rig + physics VERIFIED at close range; the real-rules
// combat checks are BLOCKED by base-engine bugs, not Toxin defects.
// fps 2.02, p50 491ms, 1653 stalls, 0 page errors, 0 throws, 86 failed
// reqs (4 new cosmetic arena 404s vs runs 1-8: titantron.jpg, texmap.json,
// arstadium00029.glb, arfloor00062.glb — plausibly from the live-asset
// re-pointing). Evidence: gates/evidence/ (top level = run 14) + run1-14/.
// Full findings: gates/REPORT.md.
//
// RUN 13 (2026-11-22 ~05:27-05:45, KILLED after strike-light-1 pinned P1 —
// the close phase, the decisive test, COMPLETED): ROSTER ✓, PREVIEW ✓,
// MOVE ✓ (2.93). CLOSE LIGHT: PASS on tap 1 — FIRE JAB from gap 1.08,
// registerHit called (diag: dist 1.08, dot 1.00, reach 1.13, scale 0.78,
// band 'stretch', bandHit true, ap 0.49), applyDamage 125 to BANNON, P2 hp
// 10000->9941 (drop 59.0). THE STRIKE PIPELINE WORKS END TO END. CLOSE
// HEAVY: FAIL 0/3 taps — no registerHit call on any (hit-window skip, not
// range: gap 0.90 is well inside the 1.23 ceiling). CLOSE GRAPPLE: PASS
// tap 1 (P1 states [grab], grappling-seen=true, gap 0.93; P2 took ~21 dmg
// from the grapple). Pinfalls re-enabled cleanly (after:true, legalNow:
// true). Strike-light-1 then died: approachBand OVERSHOT to gap 1.14
// (below the 1.45-1.70 band), the rollup pinned P1, and JUDAS_MESSIAH RAN
// IN at the near-fall with an AXE KICK (startAttack logged, no registerHit
// — window skip; the engine's run-in system works). P1 stuck down; heavy /
// finisher / grapple never ran. RUN 14: close-heavy taps 3->6 (more
// lottery tickets for the hit window); the run is killed after CLOSE-DONE
// (the later real-rules phases add nothing new).
//
// RUN 12 (2026-11-22 ~05:17-05:23, ABORTED — real load-error screen, RETRY
// did not clear it): BANNON's model failed to load again. ROOT CAUSE (not
// transient): /var/www/bannon-loco-test/ was DELETED from the VM at ~04:49
// (some other lane's cleanup — the dir is gone from /var/www/), and all
// 3,931 symlinks in bannon-toxin-test/assets + src pointed into it. Every
// external asset dangled; Toxin still loaded (his 7 GLBs are REAL files),
// Bannon did not. FIX: re-pointed all 3,931 links to /var/www/bannon/
// (live); 465 still dangle (loco-test-only reference material — 2K19
// textures, KoC2 moves, arena refs, show profiles — not needed for this
// match). BANNON_rigged.glb + sting_havoc89.glb + HTML all serve 200.
// STAGING CHANGE for runs 13+: assets/src now resolve to LIVE's copies,
// the engine HTML is still the loco-test copy (unchanged since run 1).
// Runs 1-9 used loco-test's assets; the HTML (where every verified
// behaviour lives) is identical, so results stay comparable.
//
// RUN 11 (2026-11-22 ~05:09-05:15, ABORTED by the harness — no combat data):
// the run-10 load-error detector FALSE-POSITIVEd: /could not load/i matched
// hidden text on the NORMAL fight HUD, "RETRY" was clicked (harmless), the
// "error" never cleared, and the harness aborted at 337s. Detector fixed:
// now requires the exact heading "a wrestler could not load" AND visible
// RETRY + USE PLACEHOLDER BODY buttons. Run 12 is the re-run.
//
// RUN 10 (2026-11-22 ~04:57-05:06, KILLED — no combat data): BANNON's model
// failed to load ("a wrestler could not load — TOXIN READY, BANNON
// UNAVAILABLE", RETRY / USE PLACEHOLDER BODY / BACK). The game sat on the
// error screen; MOVE 0.00 (the stick does nothing behind the modal). A
// TRANSIENT opponent-load failure, not a Toxin defect (Toxin READY; Bannon
// loaded fine in runs 1-9). Run 11 adds load-error detection + RETRY +
// fail-fast abort. Note: this run's skip click missed (clicked=false) and
// the entrances played out fully — fighters took proper ring starts
// (P1 -1.5,0 / P2 +2.2,0) instead of P2 at center. Leg scale varied again
// (1.073 vs 0.952/0.958 — pose-dependent); arm scale rock-stable 0.78.
//
// RUN 9 (2026-11-22 ~04:47-04:55, CRASHED on a harness bug — no combat data):
// ROSTER ✓, PREVIEW ✓, MOVE ✓ (2.72). Pins-off VERIFIED (before:true,
// after:false, legalNow:false); close-light approached to gap 1.09 — then
// the harness threw `ReferenceError: Cannot access 'rapidSampleHit' before
// initialization`: the CLOSE block was inserted before the rapidSampleHit
// definition. Fixed by moving the definition above the CLOSE block; run 10
// is the re-run. Reach scales re-confirmed: arm 0.78/0.78, leg 0.958,
// grapple 0.80.
//
// RUN 8 (2026-11-22 ~04:20-04:42, KILLED after heavy-3 pinned P1 — finisher,
// grapple and the close phase never ran): ROSTER ✓, PREVIEW ✓, MOVE ✓ (2.62).
// Strikes 0/6 again. THE REACH VERDICT (instrument step):
//   Toxin's BANNON_REACH scales: armJab 0.78, armCross 0.78 (THE FLOOR),
//   legKick 0.952, grapple 0.80 (floor). Punch reach = 1.45 x 0.78 = 1.13,
//   ceiling ~1.23 — so EVERY strike from 1.31-1.70 was a guaranteed range
//   whiff before the button was even pressed.
//   ROOT CAUSE (code + GLB): BANNON_REACH.measure matches the shoulder bone
//   with /(^|[^a-z])(upperarm|shoulder|arm)(l|r|left|right)?$/i — the name
//   must END with shoulder/arm + an optional L/R with NO underscore. The
//   2K26 rig names it J_Shoulder_L/R (underscore before the side), so the
//   pattern matches NOTHING, the arm measures as FOREARM-ONLY
//   (elbow->wrist), and the scale clamps to the 0.78 floor. The leg patterns
//   are unanchored (/(leg|shin|calf|knee)/i) so the leg measures fine
//   (0.952). This hits EVERY character on the 2K26 rig, not just Toxin — a
//   base-engine regex bug, fixable by allowing _L/_R in the shoulder PAT.
//   Attack-phase evidence: across 6 strikes x ~71-83 rapid samples, P1 was
//   NEVER observed in 'attack' state and attackPhase was always 0 — the
//   whole attack is a 1-3 frame event at ~2fps, confirming the hit-window
//   skip (run 7 note a).
//   RUN 9: the CLOSE phase moves FIRST (right after MOVE) so it runs while
//   P1 is guaranteed standing; pinfalls are re-enabled after it; the band
//   strike attempt and the finisher band retry are dropped (both can only
//   whiff by range, and the whiff-lurch pins P1).
//
// RUN 7 (2026-11-22 ~03:48-04:16, KILLED after the finisher failed — P1 was
// pinned and never stands again): ROSTER ✓, PREVIEW ✓, MOVE ✓ (2.51).
// Strikes 0/6: lights 1.64/1.55/1.34 and heavies 1.62/1.38 never called
// registerHit (P1 stumbled after each — the WHIFF path, poseAttack p>0.55,
// which also LURCHES P1 forward ~0.2 and can enterStumble); heavy-1 from
// 1.54 DID call registerHit but dealt no damage (dmg=[], hp 10000->10000,
// P2 state 'walk' the whole time — NOT blocking, so the block path is out).
// The whiff-lurch closed the gap under 1.30 after heavy-3 and the rollup
// pinned P1; finisher + grapple died with him down.
//   MECHANISMS PROVEN IN CODE (BANNON_v150.html, loco-test build):
//   (a) HIT-WINDOW SKIP (environment): poseAttack advances attackPhase by
//       dt*spd*2.2 per frame and only calls registerHit at p in [0.42,0.58].
//       At ~2fps the phase jumps the 0.16-wide window in one frame, so most
//       attacks never call registerHit at all. On real hardware (30-60fps)
//       dt is small and the window is always hit. NOT a Toxin defect.
//   (b) WHIFF-LURCH: a whiffed power shot moves P1 forward ~0.2 (line 6549)
//       and may enterStumble — the lurch is what walks P1 into rollup
//       range after a band strike.
//   (c) The damage path needs the diagnostic: registerHit's early returns
//       are facing (dot<=0.35) or BANNON_REACH.band (range vs the model's
//       measured arm chain × scaleFor, clamped 0.78-1.30; clean 0.82×,
//       ceiling up to 1.14× reach). Run 8 logs dist/dot/scaleFor/band at
//       every registerHit call, plus attackPhase in the rapid samples.
//   (d) CLOSE-RANGE TEST (run 8): BANNON_PINS.rules() returns the shared
//       rules object, so setting .pinfall=false neuters the rollup/cover
//       (legal() false) WITHOUT touching strikes/grapples/physics. The
//       close phase runs under pins-off (explicitly reported as modified
//       rules) so P1 can stand at 0.9-1.1 and strike repeatedly until a
//       registerHit call lands — the decisive range test.
//
// RUN 6 (2026-11-22 ~03:20-03:42, KILLED after heavy attempt 2 — the lunge
// question was answered, and the run's remaining value was in run 7's fix):
//   - ROSTER PASS, PREVIEW PASS, MOVE PASS (2.14).
//   - THE LUNGE EXISTS (light): FIRE JAB from gap 1.52 — startAttack ok:true,
//     registerHit FIRED (TOXIN, FIRE JAB) — but dmg=[] and P2 hp 10000->10000.
//     The jab CONNECTED but dealt NO damage. Heavy (LEO CROSS) from 1.52/1.54
//     whiffed twice (startAttack ok:true, no registerHit, no damage) — the
//     cross has shorter reach / no lunge. P1 stumbled after both attacks.
//   - HYPOTHESIS for the missing damage: the full P2 freeze (update = no-op)
//     blocks the damage path — registerHit fires synchronously, but the
//     damage application evidently runs in the VICTIM's update (run8, with
//     P2's update running, saw damage 148.4/300 on the same wrapper).
//   - Run 7 freezes P2's POSITION only: wrap update to call the original
//     then restore x/z + zero velocity. P2's state machine, hit reactions
//     and damage processing run; his position can't drift into rollup range.
//     Lunge band widened to 1.45-1.70 (faster approach, still safely outside
//     1.30) with fewer iterations. STRIKE criterion tightened to the task's
//     wording: registerHit AND hp drop (run 6's light "PASS" was registerHit
//     alone — reported as PARTIAL in the lane report, not a pass).
//
// RUN 5 (2026-11-22 ~03:00-03:15, KILLED mid-run — outcome already decided):
//   - ROSTER PASS, PREVIEW PASS, MOVE PASS (2.71, no pin — the +x drop worked).
//   - The band approach FAILED on granularity: the 12px fine drags move P1
//     ~0.3-0.4 each, the 1.31-1.45 band is only 0.14 wide, so approachBand
//     stepped clean over it and returned gap 1.19 — inside rollup reach —
//     and the pin fired during the approach (P1 down, hp 9600->~1900, regen
//     to the 5500 cap). P2's frozen position also moved slightly (-0.27 ->
//     -0.358) — the pin system repositions the attacker into the cover even
//     when his update is frozen.
//   - legal() also checked: no match type in this build has pinfall:false
//     (only pinfall:true exists), so no no-pin match type can neuter the
//     rollup. The zoneOnly rule (falls don't count outside the ring) is the
//     only engine-native off-switch — not usable with P2 frozen at center.
//   - Run 6 tests the LUNGE: attack from 1.50-1.65 (safely outside the 1.30
//     rollup reach — 8px drags, overshoot floor ~1.45). If attacks step the
//     attacker in, strikes/finisher verify without ever entering rollup
//     range. Fallbacks: one band attempt (1.31-1.45, 8px drags), then close
//     for the grapple only. If the lunge doesn't exist, STRIKE/FINISHER/
//     GRAPPLE are BLOCKED (not failed by Toxin) — the report says so with
//     the 6-run evidence + code proof.
//
// RUN 4 (2026-11-22 ~02:47-02:57, KILLED mid-run — outcome already decided):
//   - ROSTER PASS, PREVIEW PASS, MOVE PASS (total path 4.37, best drag 1.44).
//     P2 freeze worked (p2Frozen=true, P2 held at (-0.21,0)).
//   - The +x MOVE drag STILL closed the gap under 1.30 (P1 -2.517 -> -1.315,
//     P2 frozen at -0.21, gap ~1.1) and the rollup fired mid-drag; the pin
//     completed a 3-count this time (P1 hp 0 — the known pinfall limit),
//     then hp regenned to the 5500 cap while P1 stayed stuck down.
//   - Run 5 drops the +x MOVE drag entirely. Everything else unchanged.
//
// RUN 3 (2026-11-22 ~02:20-02:35, KILLED mid-run — outcome already decided)
// findings baked into run 4:
//   - ROSTER PASS, PREVIEW PASS, MOVE PASS (per-drag 1.18 — the stick works).
//   - The pin fired DURING the MOVE phase: P2's fight position is ring
//     CENTER (0.095,-0.316 at skip-verify), not +2.2, so the initial gap is
//     only ~2.3; P1's +x drag (1.18) + P2's drift closed it under 1.30 and
//     the rollup fired mid-drag (P1 pinnedDown, then down/stuck as before).
//     P2 DRIFTS toward P1 even with updateAI disabled (seek/entrance-walk
//     lives outside updateAI), so the band alone can't hold.
//   - Run 4 FREEZES P2 (fighters[1].update = no-op, same test-instrumentation
//     spirit as the AI disable): P2 stands still as the target dummy, takes
//     hits (applyDamage/registerHit are called by the attacker's code, not
//     P2's update), and cannot drift into rollup range. P1 then fights from
//     the 1.31-1.45 band. Strike sampling exits early once a hit lands, so
//     P1 backs away instead of idling in range through the recovery.
//   - The close grapple attempt (0.8-1.0) still races the pin interval —
//     the interval calls rollup() directly and doesn't care that P2's update
//     is frozen. It stays last; if the band grab works, the close attempt
//     never runs.
//
// RUN 2 (2026-11-22 ~01:52-02:09, verdict FAIL) findings baked into run 3:
//   - ROSTER PASS, PREVIEW PASS (mapped 19, skinned 15, sting_havoc89.glb).
//     SKIP verification worked (fighters placed at ring starts).
//   - MOVE failed on a MEASUREMENT bug, not the stick: symmetric drags
//     cancel, so net start-to-end was 0.27. (Run 1's 7.28 was entrance
//     auto-walk, not stick response.) Run 3 measures PER-DRAG displacement.
//   - The pin fired again during strike closeRange (P1 down, hp 9600->450,
//     regen to 5500 while stuck down; downStage 0 / getupStage 0 frozen).
//     MECHANISM PROVEN IN CODE (BANNON_v150.html): VULNERABLE (line 53561)
//     still includes idle+walk (run8's fix #4 is NOT in this build); the
//     BANNON_PINS setInterval tick (33ms, independent of updateAI) lets the
//     CPU roll up any vulnerable opponent within ROLLUP_REACH 1.30; the
//     rollup sets victim state='down' WITHOUT ragdoll; updateRagdoll — the
//     ONLY down->getup path (stages + _groundT>2.6 wake-up) — runs only
//     `if (this.ragdoll)` (line 5113). Non-ragdoll 'down' has NO exit.
//   - Run 3 fights from the 1.31-1.45 band: strikes reach 1.45 (run8),
//     rollup reach is 1.30 — inside strike reach, outside rollup reach —
//     with fine approach drags, back-away after every attempt, and the
//     grapple tried from the band first, then close (last).
//
// RUN 1 (2026-11-22 ~01:10-01:27, verdict FAIL) findings baked into run 2:
//   - ROSTER PASS, MOVE PASS (dist 7.28). PREVIEW failed ONLY on the
//     procSegVisible===false clause — the probe showed name TOXIN,
//     sting_havoc89.glb, skinned 15, mapped 19, but procSegVisible null
//     (no seg object exists at all). The check now accepts null.
//   - The grab at gap 0.13 got P1 PINNED instantly (P1 pinnedDown, P2
//     pinCover, zero startAttack/registerHit/damage events); P1 kicked out
//     to idle, then went down at hp 5500 and NEVER got up through 490+s of
//     wall time — every later phase ran against a downed P1. Same failure
//     mode as loco run1 (different character, same build) => base-engine /
//     harness-order issue, not a Toxin defect.
//   - An "IN-RING PROMO" story modal opened mid-match and sat over the game
//     (grapple.png); it pauses the game loop, freezing get-up timers and
//     swallowing fight taps. Run 2 dismisses it (WALK AWAY) whenever seen.
//   - The single stick-tap entrance skip never took ("TAP TO SKIP" / "SKIP
//     ENTRANCES" still visible 70s later; camera stayed in entrance/crowd
//     mode all match). Run 2 uses run8's order (skip BEFORE disabling P2
//     AI) + an explicit SKIP ENTRANCES click + verification.
//   - Run 2 order: MOVE -> STRIKES -> FINISHER -> GRAPPLE (last), with a
//     run8-style ROLLUP-CHECK before the grab to test whether the pin fires
//     on proximity alone.
const fs = require('fs');
const path = require('path');

const URL = process.env.BANNON_URL || 'http://132.145.194.139/bannon-toxin-test/BANNON_v150.html';
const BARE = process.env.BANNON_BARE || 'http://132.145.194.139/bannon-toxin-test/';
// P1's fighter name as the engine reports it (opts.name). Roster key is
// STING, canon name Toxin; accept either so a naming variant can't fake-fail.
const P1_NAMES = ['TOXIN', 'STING'];
const isP1 = (n) => P1_NAMES.includes(String(n || '').toUpperCase());
const OUT = process.env.OUT_DIR || path.join(__dirname, 'evidence');
fs.mkdirSync(OUT, { recursive: true });
const sleep = ms => new Promise(r => setTimeout(r, ms));

function INSTRUMENT(){
  window.__RP = { frames: 0, t0: 0, last: 0, dts: [], stalls: [], errors: [], warns: [],
                  throws: [], updateCalls: 0, ctxLost: [], ctxRestored: [], hb: 0 };
  const S = window.__RP;
  (function tick(){
    const now = performance.now();
    if (S.last){
      const dt = now - S.last;
      S.dts.push(dt);
      if (dt > 250) S.stalls.push({ atSec: +((now - S.t0)/1000).toFixed(2), ms: Math.round(dt) });
    } else S.t0 = now;
    S.last = now; S.frames++; S.hb++;
    requestAnimationFrame(tick);
  })();
  const oe = console.error, ow = console.warn;
  console.error = function(){ try{ S.errors.push(String([].slice.call(arguments).join(' ')).slice(0,200)); }catch(e){} return oe.apply(console, arguments); };
  console.warn  = function(){ try{ S.warns.push(String([].slice.call(arguments).join(' ')).slice(0,200)); }catch(e){} return ow.apply(console, arguments); };
  addEventListener('error', e => { try{ S.throws.push({ where:'window.onerror', msg: String((e && e.message) || e).slice(0,200) }); }catch(_){} });
  addEventListener('unhandledrejection', e => { try{ S.throws.push({ where:'unhandledrejection', msg: String((e && e.reason) || e).slice(0,200) }); }catch(_){} });
}

function PROBE(){
  try{
    const out = { t: 0 };
    try{ out.t = +((performance.now() - window.__RP.t0)/1000).toFixed(1); }catch(e){}
    try{ out.gs = new Function('return gameState')(); }catch(e){ out.gs = null; }
    try{ out.bootGone = !document.getElementById('bootScreen'); }catch(e){ out.bootGone = null; }
    try{ out.bootPct = (window.BOOT && window.BOOT.pct != null) ? Math.round(window.BOOT.pct) : null; }catch(e){}
    try{ out.bootPhase = (window.BOOT && window.BOOT.phase) || null; }catch(e){}
    try{
      const cs = document.getElementById('charSelect');
      out.selectOpen = !!(cs && cs.classList.contains('show'));
    }catch(e){}
    try{ out.roster = (window.ROSTER_ALL ? window.ROSTER_ALL() : []).map(c => c.name); }catch(e){ out.roster = null; }
    try{
      const F = (typeof fighters !== 'undefined') ? fighters : [];
      out.fighters = F.slice(0, 2).map(f => {
        try{
          const ud = (f.model && f.model.userData) || {};
          let skinned = 0, visibleMeshes = 0, totalMeshes = 0;
          try{ if (f.model && f.model.traverse) f.model.traverse(x => { if (x.isSkinnedMesh) skinned++; if (x.isMesh){ totalMeshes++; if (x.visible) visibleMeshes++; } }); }catch(e){}
          let segMeshes = 0, segVisible = 0;
          try{ if (f.seg && f.seg.traverse) f.seg.traverse(x => { if (x.isMesh){ segMeshes++; if (x.visible) segVisible++; } }); }catch(e){}
          return { name: (f.opts && f.opts.name) || '?', state: f.state,
                   x: +(f.x||0).toFixed(3), z: +(f.z||0).toFixed(3),
                   hp: (f.hp != null) ? +f.hp.toFixed(1) : null,
                   hasModel: !!f.model, mapped: Array.isArray(ud.mapped) ? ud.mapped.length : 0,
                   skinned, visibleMeshes, totalMeshes,
                   modelVisible: f.model ? !!f.model.visible : null,
                   url: (f.modelUrl || '').split('/').pop() || null,
                   forceProc: !!f._forceProc, requested: !!f._charModelRequested,
                   failed: !!f._modelFailed, stalled: !!f._modelStalled,
                   procSegVisible: (f.seg && f.seg.visible !== undefined) ? !!f.seg.visible : null,
                   procSegVisibleMeshes: segVisible,
                   clip: (f._clip && (f._clip.name || f._clip.id)) || (f.clip && (f.clip.name || f.clip.id)) || null,
                   moving: (f._moving != null) ? !!f._moving : null,
                   vx: (f.vx != null) ? +f.vx.toFixed(3) : null, vz: (f.vz != null) ? +f.vz.toFixed(3) : null,
                   grappling: !!f.grappling, grappleStage: (f.grappleStage != null) ? f.grappleStage : null,
                   entering: !!f._entering,
                   momentum: (f.momentum != null) ? +f.momentum.toFixed(1) : null,
                   finBank: (f._finBank != null) ? f._finBank : null,
                   stamina: (f.stamina != null) ? +f.stamina.toFixed(1) : null,
                   ragdoll: !!f.ragdoll, maxHp: f.maxHp,
                   downStage: f.downStage, getupStage: f.getupStage,
                   attackPhase: (f.attackPhase != null) ? +f.attackPhase.toFixed(2) : null,
                   downT: (f._downT != null) ? +f._downT.toFixed(1) : null };
        }catch(e){ return { name: '?', err: 1 }; }
      });
    }catch(e){ out.fighters = []; }
    try{
      const fr = document.getElementById('finisherReady');
      out.finisherReadyShown = !!(fr && fr.classList.contains('show'));
    }catch(e){}
    try{ out.hb = window.__RP.hb; out.frames = window.__RP.frames; }catch(e){}
    return out;
  }catch(e){ return { probeError: String(e && e.message || e).slice(0,120) }; }
}

function TOUCH_UI(){
  try{
    const out = [];
    const seen = new Set();
    document.querySelectorAll('*').forEach(el => {
      const id = (el.id || '').toLowerCase(), cls = String(el.className || '').toLowerCase();
      const txt = String(el.textContent || '').trim().slice(0, 24);
      if (/stick|joy|dodge|light|heavy|finisher|strike|grab|btn|button|pad|ctl|control|run\b|mod\b|special/.test(id + ' ' + cls + ' ' + txt.toLowerCase())){
        const r = el.getBoundingClientRect();
        if (r.width < 8 || r.height < 8) return;
        const key = (el.id || '') + '|' + cls.slice(0,40) + '|' + Math.round(r.x) + ',' + Math.round(r.y);
        if (seen.has(key)) return; seen.add(key);
        const cs = getComputedStyle(el);
        out.push({ tag: el.tagName, id: el.id, cls: String(el.className).slice(0,50), txt,
                   x: Math.round(r.x), y: Math.round(r.y), w: Math.round(r.width), h: Math.round(r.height),
                   visible: cs.display !== 'none' && cs.visibility !== 'hidden' });
      }
    });
    return out.slice(0, 60);
  }catch(e){ return { err: String(e.message).slice(0,120) }; }
}

(async () => {
  const { chromium } = require('playwright');
  const T0 = Date.now();
  const t = () => +((Date.now() - T0)/1000).toFixed(1);
  const log = [];
  const say = (m) => { log.push({ t: t(), what: m }); console.log('[' + t() + 's] ' + m); };
  const probes = [];
  const pageErrors = [], failedReqs = [];
  const checks = {};
  let menuAt = null, selectAt = null, fightAt = null;
  const flush = (phase) => {
    try{
      const report = { phase, menuAt, selectAt, fightAt, checks, log, probes, pageErrors, failedReqs,
        shots: fs.readdirSync(OUT).filter(f => f.endsWith('.png')) };
      fs.writeFileSync(path.join(OUT, 'toxin_report.json'), JSON.stringify(report, null, 1));
      say('report flushed (' + phase + ', ' + probes.length + ' probes)');
    }catch(e){ say('FLUSH FAILED: ' + String(e.message).slice(0, 100)); }
  };

  const browser = await chromium.launch({
    executablePath: process.env.BANNON_CHROMIUM,
    args: ['--use-gl=angle', '--use-angle=swiftshader', '--no-sandbox',
           '--autoplay-policy=no-user-gesture-required',
           '--disable-dev-shm-usage', '--js-flags=--max-old-space-size=2048']
  });
  const ctx = await browser.newContext({
    viewport: { width: 412, height: 915 },
    isMobile: true, hasTouch: true, deviceScaleFactor: 1
  });
  const page = await ctx.newPage();
  const CDP = await page.context().newCDPSession(page);
  await CDP.send('Network.enable');
  await CDP.send('Network.emulateNetworkConditions', { offline: false, latency: 100,
    downloadThroughput: 375000, uploadThroughput: 125000 });
  await CDP.send('Emulation.setCPUThrottlingRate', { rate: 2 });
  page.on('pageerror', e => pageErrors.push({ t: t(), msg: String(e.message).split('\n')[0].slice(0, 200) }));
  page.on('crash', () => { say('PAGE CRASH EVENT at ' + t() + 's'); pageErrors.push({ t: t(), msg: 'PAGE CRASH EVENT' }); });
  page.on('requestfailed', r => failedReqs.push({ t: t(), url: r.url().slice(-90), err: (r.failure()||{}).errorText || '' }));
  page.on('response', r => { if (r.status() >= 400) failedReqs.push({ t: t(), url: r.url().slice(-90), err: 'HTTP ' + r.status() }); });
  await page.addInitScript(INSTRUMENT);

  const shot = async (name) => {
    try {
      const { data } = await Promise.race([
        CDP.send('Page.captureScreenshot', { format: 'png' }),
        new Promise((_, rej) => setTimeout(() => rej(new Error('cdp timeout 30s')), 30000)),
      ]);
      fs.writeFileSync(path.join(OUT, name), Buffer.from(data, 'base64'));
      return true;
    } catch (e) { say('SHOT FAILED ' + name); return false; }
  };
  const probe = async () => {
    try {
      return await Promise.race([
        page.evaluate(PROBE),
        new Promise((_, rej) => setTimeout(() => rej(new Error('PROBE_TIMEOUT_30s')), 30000)),
      ]);
    } catch (e) { return { t: t(), probeTimeout: true }; }
  };
  const sample = async (label) => { const p = await probe(); p.label = label; probes.push(p); return p; };
  const touchDrag = async (x0, y0, dx, dy, holdMs) => {
    const steps = 8;
    await CDP.send('Input.dispatchTouchEvent', { type: 'touchStart', touchPoints: [{ x: x0, y: y0, id: 1 }] });
    for (let i = 1; i <= steps; i++){
      const x = Math.round(x0 + dx * i / steps), y = Math.round(y0 + dy * i / steps);
      await CDP.send('Input.dispatchTouchEvent', { type: 'touchMove', touchPoints: [{ x, y, id: 1 }] });
      await sleep(60);
    }
    await sleep(holdMs);
    await CDP.send('Input.dispatchTouchEvent', { type: 'touchEnd', touchPoints: [] });
  };
  const touchTap = async (x, y) => {
    await CDP.send('Input.dispatchTouchEvent', { type: 'touchStart', touchPoints: [{ x, y, id: 1 }] });
    await sleep(90);
    await CDP.send('Input.dispatchTouchEvent', { type: 'touchEnd', touchPoints: [] });
  };
  // RUN1 FINDING: an "IN-RING PROMO" story modal (backstage-meeting dialogue
  // with Show respect / Run them down / ... / WALK AWAY) opened mid-match
  // around the grapple phase and sat over the game — it pauses the game loop,
  // which freezes get-up timers and swallows taps meant for the fight
  // controls. Dismiss it neutrally (WALK AWAY = no story choice) whenever it
  // appears; log every sighting.
  const dismissModals = async (where) => {
    try {
      const res = await page.evaluate(() => {
        const out = { promoSeen: false, dismissed: false, btns: [] };
        try {
          const all = [...document.querySelectorAll('button, [role="button"], div, span')];
          const vis = all.filter(el => {
            const r = el.getBoundingClientRect();
            if (r.width < 10 || r.height < 10) return false;
            const cs = getComputedStyle(el);
            return cs.display !== 'none' && cs.visibility !== 'hidden';
          });
          out.promoSeen = vis.some(el => /IN-RING PROMO/i.test(el.textContent || ''));
          const walk = vis.find(el => (el.textContent || '').trim() === 'WALK AWAY');
          if (walk) { walk.click(); out.dismissed = true; }
          out.btns = vis.filter(el => el.tagName === 'BUTTON').map(el => (el.textContent || '').trim().slice(0, 30)).slice(0, 12);
        } catch (e) { out.err = String(e.message).slice(0, 100); }
        return out;
      });
      if (res.promoSeen || res.dismissed) say('MODAL at ' + where + ': promoSeen=' + res.promoSeen + ' dismissed=' + res.dismissed);
      return res;
    } catch (e) { return { err: String(e.message).slice(0, 100) }; }
  };
  // RUN1 FINDING: the single stick-tap skip never took — "TAP TO SKIP" /
  // "SKIP ENTRANCES" were still on screen 70s later and the camera stayed in
  // entrance (crowd) mode all match. Run8's order (skip BEFORE disabling P2
  // AI) + an explicit SKIP ENTRANCES click + verification that both fighters
  // left the entering state.
  const skipEntrances = async () => {
    try {
      const clicked = await page.evaluate(() => {
        const els = [...document.querySelectorAll('button, div, span')];
        const b = els.find(el => /SKIP ENTRANCES/i.test(el.textContent || '') && el.getBoundingClientRect().width > 20 && el.getBoundingClientRect().height > 10);
        if (b) { b.click(); return true; }
        return false;
      }).catch(() => false);
      say('SKIP: SKIP ENTRANCES button clicked=' + clicked);
    } catch (e) { say('SKIP button click failed: ' + String(e.message).slice(0, 100)); }
    await touchTap(206, 400); // canvas-centre tap (pointerdown skip)
    await sleep(3000);
    if (stick) { await touchTap(stick.x + stick.w / 2, stick.y + stick.h / 2); await sleep(2000); }
    for (let i = 0; i < 12; i++) {
      const p = await probe();
      const f0 = (p.fighters || [])[0] || {}, f1 = (p.fighters || [])[1] || {};
      if (!f0.entering && !f1.entering) { say('SKIP verified: both fighters out of entering (P1 ' + f0.state + ' @' + f0.x + ',' + f0.z + ' P2 ' + f1.state + ' @' + f1.x + ',' + f1.z + ')'); return true; }
      await dismissModals('skip-wait');
      await sleep(5000);
    }
    say('SKIP NOT VERIFIED in 60s (entering flags still set) — proceeding anyway');
    return false;
  };

  // PHASE 0: bare URL (redirect) then boot to menu.
  say('phase0: bare URL ' + BARE);
  try { await page.goto(BARE, { waitUntil: 'commit', timeout: 120000 }); }
  catch (e) {
    say('bare goto failed — going direct to v150');
    await page.goto(URL, { waitUntil: 'commit', timeout: 120000 });
  }
  await sleep(8000);
  await shot('boot-00.png');
  for (let i = 0; i < 48; i++) {
    await sleep(5000);
    const p = await sample('boot');
    if (p.bootGone && p.gs === 'menu') { menuAt = t(); say('MENU READY at ' + menuAt + 's'); break; }
    if (i % 6 === 5) say('still booting at ' + t() + 's: pct=' + p.bootPct + ' phase=' + p.bootPhase + ' gs=' + p.gs);
  }
  if (!menuAt) say('MENU NEVER READY in 240s');
  await shot('menu.png');
  flush('menu');

  // PHASE 1: select screen — pick TOXIN (P1) + BANNON (P2).
  say('tapping btnFight');
  try { await page.evaluate(() => { const b = document.getElementById('btnFight'); if (b) b.click(); }); }
  catch (e) { say('BTNFIGHT TAP FAILED: ' + String(e.message).slice(0, 120)); }
  for (let i = 0; i < 24; i++) {
    await sleep(2500);
    const p = await sample('select-wait');
    if (p.selectOpen) { selectAt = t(); say('SELECT open at ' + selectAt + 's'); break; }
  }
  if (!selectAt) say('SELECT DID NOT OPEN in 60s');
  await shot('select-00.png');
  const rosterP = await sample('select-roster');
  const hasToxin = Array.isArray(rosterP.roster) && rosterP.roster.includes('TOXIN');
  const hasSting = Array.isArray(rosterP.roster) && rosterP.roster.includes('STING');
  checks.ROSTER = hasToxin;
  say('ROSTER check: TOXIN in ROSTER_ALL = ' + hasToxin + ' (STING=' + hasSting + ', roster n=' + (rosterP.roster ? rosterP.roster.length : 'n/a') + ')');
  if (!hasToxin) say('ROSTER LIST: ' + JSON.stringify((rosterP.roster || []).slice(0, 60)));
  // pick P1 = TOXIN, P2 = BANNON (DOM clicks — the grid scrolls, coordinates won't do).
  const pick = await page.evaluate(() => {
    const out = {};
    try {
      const card = (name) => [...document.querySelectorAll('#csRoster .csCard')]
        .find(el => { const nm = el.querySelector('.nm'); return nm && nm.textContent.trim() === name; });
      const p1plate = document.getElementById('csPlateP1');
      if (p1plate) p1plate.click();
      const tox = card('TOXIN') || card('STING');
      out.toxinCard = !!tox;
      out.toxinCardName = tox ? (tox.querySelector('.nm') || {}).textContent : null;
      if (tox) tox.click();
      const p2plate = document.getElementById('csPlateP2');
      if (p2plate) p2plate.click();
      const ban = card('BANNON');
      out.bannonCard = !!ban;
      if (ban) ban.click();
      out.plates = {
        p1: (document.getElementById('csPlateP1') || {}).textContent || '',
        p2: (document.getElementById('csPlateP2') || {}).textContent || ''
      };
    } catch (e) { out.err = String(e.message).slice(0, 120); }
    return out;
  }).catch(e => ({ err: String(e.message).slice(0, 100) }));
  say('PICK: ' + JSON.stringify(pick).slice(0, 400));
  // PREVIEW POLL: the preview build loads the GLBs over the throttled network;
  // loco run1's fixed 10s sleep sampled before the model arrived (hasModel
  // false at 12s, mapped 19 by fight-0s). Poll until loaded, up to 90s.
  let prevP = null;
  for (let i = 0; i < 18; i++) {
    await sleep(5000);
    prevP = await sample('select-preview-poll');
    const q0 = (prevP.fighters || [])[0] || {};
    if (q0.hasModel) { say('PREVIEW model loaded after ' + ((i + 1) * 5) + 's'); break; }
    if (i % 3 === 2) say('preview still loading at +' + ((i + 1) * 5) + 's: requested=' + q0.requested + ' failed=' + q0.failed + ' stalled=' + q0.stalled);
  }
  await shot('select-toxin.png');
  prevP = await sample('select-preview');
  const pf0 = (prevP.fighters || [])[0] || {}, pf1 = (prevP.fighters || [])[1] || {};
  say('PREVIEW P1: ' + JSON.stringify(pf0).slice(0, 300));
  say('PREVIEW P2: ' + JSON.stringify(pf1).slice(0, 300));
  // procSegVisible is null when the fighter has NO procedural seg object at
  // all (never built — better than hidden). Run1 failed PREVIEW on this
  // technicality alone (mapped 19, skinned 15, url correct, 0 proc meshes).
  const procOk = (pf0.procSegVisible === false || pf0.procSegVisible === null)
    && (pf0.procSegVisibleMeshes || 0) === 0;
  checks.PREVIEW = isP1(pf0.name) && pf0.url === 'sting_havoc89.glb'
    && (pf0.skinned || 0) > 0 && (pf0.mapped || 0) >= 19 && procOk;
  say('PREVIEW check: ' + (checks.PREVIEW ? 'PASS' : 'FAIL') +
      ' (name=' + pf0.name + ' url=' + pf0.url + ' skinned=' + pf0.skinned +
      ' mapped=' + pf0.mapped + ' procVisible=' + pf0.procSegVisible +
      ' procMeshes=' + pf0.procSegVisibleMeshes + ')');
  flush('select');

  // PHASE 2: start the match.
  say('pressing FIGHT (csStart tap)');
  try { await page.evaluate(() => { const s = document.getElementById('csStart'); if (s) s.click(); }); }
  catch (e) { say('CSSTART TAP FAILED: ' + String(e.message).slice(0, 120)); }
  for (let i = 0; i < 48; i++) {
    await sleep(2500);
    const p = await sample('fight-wait');
    if (p.gs === 'fight') { fightAt = t(); say('FIGHT state at ' + fightAt + 's'); break; }
    if (i % 8 === 7) say('fight wait ' + t() + 's gs=' + p.gs);
  }
  if (!fightAt) say('FIGHT STATE NEVER REACHED in 120s');
  await shot('fight-00.png');
  const p0 = await sample('fight-0s');
  say('fight-0s P1: ' + JSON.stringify((p0.fighters || [])[0] || {}).slice(0, 300));
  flush('fight-start');

  // PHASE 3: touch UI + entrance skip (run8 order: skip FIRST, then instrument)
  // + instrumentation (disable P2 AI like run 8; wrap combat fns).
  const ui = await page.evaluate(TOUCH_UI).catch(e => ({ err: String(e.message).slice(0,120) }));
  fs.writeFileSync(path.join(OUT, 'touch_ui.json'), JSON.stringify(ui, null, 1));
  const findCtl = (re) => {
    if (!Array.isArray(ui)) return null;
    const m = c => re.test((c.id + ' ' + c.cls + ' ' + c.txt).toLowerCase());
    return ui.find(c => c.tag === 'BUTTON' && m(c)) || ui.find(m);
  };
  const stick = findCtl(/stick|joy/) || (Array.isArray(ui) ? ui.find(c => c.txt === '' && c.w > 90 && c.h > 90 && c.y > 500 && c.x < 150) : null);
  const btnLight = findCtl(/light/);
  const btnHeavy = findCtl(/heavy/);
  const btnGrab = findCtl(/grab/);
  const btnFin = findCtl(/finisher|special/);
  say('controls: stick=' + JSON.stringify(stick) + ' light=' + JSON.stringify(btnLight) +
      ' heavy=' + JSON.stringify(btnHeavy) + ' grab=' + JSON.stringify(btnGrab) + ' fin=' + JSON.stringify(btnFin));
  // Skip the entrances FIRST (run8 order), verify it took, then instrument.
  await skipEntrances();
  await shot('after-skip.png');
  await dismissModals('after-skip');
  // RUN10: BANNON's model failed to load that run ("a wrestler could not
  // load — TOXIN READY, BANNON UNAVAILABLE") and the game sat on the error
  // screen while the harness ran 30 min of dead phases (MOVE 0.00). Detect
  // it here: click RETRY (the game's own recovery), wait for the screen to
  // clear, and abort fast with a clear verdict if it doesn't.
  // RUN11 FALSE POSITIVE: /could not load/i matched hidden page text on the
  // NORMAL fight HUD and aborted a healthy run. The real error screen (run
  // 10) has the exact heading "a wrestler could not load" AND visible RETRY
  // + USE PLACEHOLDER BODY buttons. Require all three.
  const loadErr = async () => page.evaluate(() => {
    const t = (document.body && document.body.innerText) || '';
    if (!/a wrestler could not load/i.test(t)) return null;
    const vis = b => { const r = b.getBoundingClientRect(); const cs = getComputedStyle(b); return r.width > 8 && r.height > 8 && cs.display !== 'none' && cs.visibility !== 'hidden'; };
    const btns = [...document.querySelectorAll('button')].filter(vis);
    const retry = btns.find(b => (b.textContent || '').trim() === 'RETRY');
    const ph = btns.find(b => /USE PLACEHOLDER BODY/i.test(b.textContent || ''));
    if (!retry || !ph) return null;
    const r = retry.getBoundingClientRect();
    return { text: 'a wrestler could not load', retry: { x: r.x + r.width / 2, y: r.y + r.height / 2 } };
  }).catch(() => null);
  let errScr = await loadErr();
  if (errScr) {
    say('LOAD-ERROR screen present: ' + JSON.stringify(errScr.text));
    if (errScr.retry) { await touchTap(errScr.retry.x, errScr.retry.y); say('LOAD-ERROR: RETRY clicked, waiting up to 90s for the screen to clear'); }
    for (let i = 0; i < 18; i++) { await sleep(5000); errScr = await loadErr(); if (!errScr) break; }
    if (errScr) { say('FATAL: wrestler load error did not clear after RETRY — aborting (transient opponent-load failure, not a Toxin defect)'); await shot('load-error.png'); await browser.close(); process.exit(3); }
    say('LOAD-ERROR: cleared after RETRY');
    await skipEntrances();
  }
  const atk = await page.evaluate(() => {
    window.__ATK = { sa: [], rh: [], dmg: [] };
    const A = window.__ATK;
    const nm = f => (f && f.opts && f.opts.name) || (f && f.name) || '?';
    let saW = false, rhW = false, dmgW = false;
    try {
      const F = (typeof Fighter !== 'undefined') ? Fighter : null;
      if (F && F.prototype.startAttack && !F.prototype.startAttack.__atkW) {
        const o = F.prototype.startAttack;
        const w = function (mv) { const r = o.call(this, mv); A.sa.push({ t: +((performance.now()) / 1000).toFixed(1), who: nm(this), move: mv && mv.name, fin: !!(mv && mv._finisher), st: this.state, ok: !!r }); return r; };
        w.__atkW = 1; F.prototype.startAttack = w; saW = true;
      }
    } catch (e) {}
    try {
      if (typeof window.registerHit === 'function' && !window.registerHit.__atkW) {
        const o = window.registerHit;
        const w = function (attacker, move) {
          // RUN8 DIAGNOSTIC: the wrapper logs the CALL, but the original
          // may return early (facing / BANNON_REACH band / block) without
          // dealing damage. Recompute the original's own gates here so a
          // call-without-damage is explained, not just observed.
          let diag = null;
          try {
            const opp = attacker.opponent ? attacker.opponent() : null;
            if (opp && attacker.forward) {
              const dx = opp.x - attacker.x, dz = opp.z - attacker.z;
              const dist = Math.hypot(dx, dz);
              const f = attacker.forward();
              const dot = dist > 0.001 ? (dx / dist) * f.x + (dz / dist) * f.z : 1;
              let reach = 1.45;
              const limb = String((move && move.limb) || '');
              const traj = String((move && move.traj) || '');
              if (limb.includes('KICK')) reach = 1.85;
              else if (limb === 'KNEE' || limb === 'ELBOW') reach = 1.2;
              else if (limb === 'HEADBUTT') reach = 1.1;
              if (traj === 'SPINNING' || traj === 'JUMPING' || traj === 'FLYING') reach += 0.4;
              if (!limb.includes('KICK') && limb !== 'KNEE' && limb !== 'ELBOW' && limb !== 'HEADBUTT') {
                if (traj === 'HOOK') reach = 1.12; else if (traj === 'UPPERCUT') reach = 1.02; else if (traj === 'OVERHAND') reach = 1.32;
              }
              let scale = 1, band = null;
              if (window.BANNON_REACH) {
                try { scale = BANNON_REACH.scaleFor(attacker, move); } catch (e) {}
                reach *= scale;
                try { band = BANNON_REACH.band(attacker, opp, reach, dist, move); } catch (e) {}
              }
              diag = { dist: +dist.toFixed(2), dot: +dot.toFixed(2), reach: +reach.toFixed(2), scale: +scale.toFixed(3),
                       band: band ? band.band : null, bandHit: band ? !!band.hit : null, bandDmg: band ? band.dmg : null,
                       oppState: opp.state, oppDown: !!opp.isDown && opp.isDown(), ap: attacker.attackPhase != null ? +attacker.attackPhase.toFixed(2) : null };
            }
          } catch (e) { diag = { err: String(e.message).slice(0, 60) }; }
          A.rh.push({ t: +((performance.now()) / 1000).toFixed(1), who: nm(attacker), move: move && move.name, fin: !!(move && move._finisher), diag });
          return o.call(this, attacker, move);
        };
        w.__atkW = 1; window.registerHit = w; rhW = true;
      }
    } catch (e) {}
    try {
      if (typeof window.applyDamage === 'function' && !window.applyDamage.__atkW) {
        const o = window.applyDamage;
        const w = function (target, amount, attacker, move, direct) { A.dmg.push({ t: +((performance.now()) / 1000).toFixed(1), target: nm(target), amt: Math.round(amount * 10) / 10, from: nm(attacker), move: move && move.name, fin: !!(move && move._finisher) }); return o.call(this, target, amount, attacker, move, direct); };
        w.__atkW = 1; window.applyDamage = w; dmgW = true;
      }
    } catch (e) {}
    let aiOff = false, p2Frozen = false, p2Pos = null;
    try {
      const fs = (typeof fighters !== 'undefined') ? fighters : null;
      if (fs && fs[1]) {
        fs[1].updateAI = function () {}; aiOff = true;
        // RUN7: freeze P2's POSITION only (not his whole update). Run 6's
        // full freeze blocked the damage path (jab connected, registerHit
        // fired, hp never dropped — damage evidently applies in the
        // victim's update). The wrapper runs P2's real update, then pins
        // x/z back and zeroes velocity, so P2's state machine, hit
        // reactions and damage processing all run but he cannot drift /
        // seek into rollup range. The pin interval reads x/z, which stay
        // frozen outside the update call.
        try {
          const _origUpdate = fs[1].update.bind(fs[1]);
          const _fx = fs[1].x, _fz = fs[1].z;
          fs[1].update = function (dt) { _origUpdate(dt); this.x = _fx; this.z = _fz; this.vx = 0; this.vz = 0; };
          p2Frozen = true;
        } catch (e) { p2Frozen = false; }
        p2Pos = { x: +(fs[1].x || 0).toFixed(2), z: +(fs[1].z || 0).toFixed(2), state: fs[1].state };
      }
    } catch (e) {}
    // RUN8: Toxin's reach scale on the re-rigged model (BANNON_REACH measures
    // the bound GLB's arm/leg chains). If scaleFor is at the 0.78 floor, the
    // strike ceiling is ~1.23 and even the 1.31-1.45 band whiffs by range.
    let reach = null;
    try {
      const fs = (typeof fighters !== 'undefined') ? fighters : null;
      if (fs && fs[0] && window.BANNON_REACH) {
        reach = { hasReach: true,
                  armJab: +BANNON_REACH.scaleFor(fs[0], { limb: 'JAB' }).toFixed(3),
                  armCross: +BANNON_REACH.scaleFor(fs[0], { limb: 'CROSS' }).toFixed(3),
                  legKick: +BANNON_REACH.scaleFor(fs[0], { limb: 'KICK' }).toFixed(3),
                  grapple: +BANNON_REACH.scaleFor(fs[0], { cat: 'GRAPPLE' }).toFixed(3) };
      } else reach = { hasReach: !!window.BANNON_REACH };
    } catch (e) { reach = { err: String(e.message).slice(0, 60) }; }
    return { wrapped: { startAttack: saW, registerHit: rhW, applyDamage: dmgW }, aiOff, p2Frozen, p2Pos, reach };
  }).catch(e => ({ err: String(e.message).slice(0, 100) }));
  say('INSTRUMENT: ' + JSON.stringify(atk));
  flush('instrument');

  // PHASE 4: MOVEMENT — stick drags in 4 directions, measured PER DRAG.
  // (Run 2: symmetric drags cancel, so net start-to-end was 0.27 even though
  // the stick works; run 1's 7.28 was entrance auto-walk. Per-drag distance
  // is the honest measure. Longer holds: at ~2fps the dt clamp makes a
  // 400ms drag worth ~0.1s of game time.)
  let moved = false;
  if (stick) {
    const cx = stick.x + stick.w / 2, cy = stick.y + stick.h / 2;
    let totalPath = 0, bestDrag = 0;
    // RUN5: NO +x drag (toward P2). Run 4's +x drag closed the gap under 1.30
    // and the rollup fired mid-drag (P1 pinnedDown, then hp 0). The 3 drags
    // below prove the stick on both axes; +x is proven by the approachBand
    // drags in the strike phases.
    for (const [dx, dy] of [[-40, 0], [0, 40], [0, -40]]) {
      const b = await sample('move-drag-before');
      const b0 = (b.fighters || [])[0] || {};
      await touchDrag(cx, cy, dx, dy, 1200);
      await sleep(800);
      const a = await sample('move-drag-after');
      const a0 = (a.fighters || [])[0] || {};
      const d = Math.hypot((a0.x || 0) - (b0.x || 0), (a0.z || 0) - (b0.z || 0));
      totalPath += d; bestDrag = Math.max(bestDrag, d);
      say('MOVE drag (' + dx + ',' + dy + '): P1 (' + b0.x + ',' + b0.z + ',' + b0.state + ') -> (' + a0.x + ',' + a0.z + ',' + a0.state + ') dist=' + d.toFixed(2));
    }
    moved = totalPath > 0.3 && bestDrag > 0.1;
    say('MOVE: total path=' + totalPath.toFixed(2) + ' best drag=' + bestDrag.toFixed(2) + ' -> ' + (moved ? 'PASS' : 'FAIL'));
  } else say('MOVE: no stick — cannot drive movement');
  checks.MOVE = moved;
  await shot('move.png');
  flush('move');

  // Range helper: walk P1 toward P2 until the gap is under 1.2.
  const distOf = async () => {
    const q = await page.evaluate(() => {
      const fs = (typeof fighters !== 'undefined') ? fighters : [];
      const f0 = fs[0] || {}, f1 = fs[1] || {};
      return { f0: { x: f0.x, z: f0.z, state: f0.state, hp: f0.hp }, f1: { x: f1.x, z: f1.z, state: f1.state, hp: f1.hp } };
    }).catch(() => ({ f0: {}, f1: {} }));
    const { f0, f1 } = q;
    return { d: Math.hypot((f0.x || 0) - (f1.x || 0), (f0.z || 0) - (f1.z || 0)), f0, f1 };
  };
  const closeRange = async (step) => {
    if (!stick) return null;
    const stepPx = step || 30;
    const cx = stick.x + stick.w / 2, cy = stick.y + stick.h / 2;
    for (let i = 0; i < 16; i++) {
      const { d, f0, f1 } = await distOf();
      if (d < 1.2) return d;
      if (f0.state === 'down') return d;
      const dx = (f1.x - f0.x), dz = (f1.z - f0.z);
      const mag = Math.hypot(dx, dz) || 1;
      await touchDrag(cx, cy, Math.round(stepPx * dx / mag), Math.round(stepPx * dz / mag), 300);
      await sleep(300);
    }
    const { d } = await distOf();
    return d;
  };
  // RUN3: fight from the 1.31-1.45 band — strikes reach 1.45 (run8), the CPU
  // rollup reaches 1.30 (BANNON_PINS ROLLUP_REACH) and the rollup leaves the
  // victim in a non-ragdoll 'down' with no exit. Fine steps + overshoot
  // recovery (too close = step back out, never sit inside 1.30).
  const approachBand = async (lo, hi, stepPx, maxIter) => {
    if (!stick) return null;
    const step = stepPx || 12;
    const cx = stick.x + stick.w / 2, cy = stick.y + stick.h / 2;
    for (let i = 0; i < (maxIter || 24); i++) {
      const { d, f0, f1 } = await distOf();
      if (f0.state === 'down' || f0.state === 'pinnedDown') return d;
      if (d >= lo && d <= hi) return d;
      const dx = (f1.x - f0.x), dz = (f1.z - f0.z);
      const mag = Math.hypot(dx, dz) || 1;
      const dir = d > hi ? 1 : -1; // too far: step in; too close: step out
      await touchDrag(cx, cy, Math.round(dir * step * dx / mag), Math.round(dir * step * dz / mag), 250);
      await sleep(400);
    }
    const { d } = await distOf();
    return d;
  };
  const backAway = async (target) => {
    if (!stick) return null;
    const cx = stick.x + stick.w / 2, cy = stick.y + stick.h / 2;
    for (let i = 0; i < 8; i++) {
      const { d, f0, f1 } = await distOf();
      if (d >= (target || 2.0)) return d;
      if (f0.state === 'down' || f0.state === 'pinnedDown') return d;
      const dx = (f0.x - f1.x), dz = (f0.z - f1.z);
      const mag = Math.hypot(dx, dz) || 1;
      await touchDrag(cx, cy, Math.round(25 * dx / mag), Math.round(25 * dz / mag), 300);
      await sleep(400);
    }
    const { d } = await distOf();
    return d;
  };
  const rapidSample = async (label, ms) => {
    const samples = [];
    const end = Date.now() + ms;
    while (Date.now() < end) {
      const p = await probe();
      const f0 = (p.fighters || [])[0] || {}, f1 = (p.fighters || [])[1] || {};
      samples.push({ t: p.t, p1: f0.state, clip: f0.clip || '-', p1hp: f0.hp, p1grap: f0.grappling, p2: f1.state, p2hp: f1.hp, p2grap: f1.grappling });
      await sleep(150);
    }
    probes.push({ label, rapid: samples });
    return samples;
  };

  // waitStanding: loco run1's P1 went down during the grapple phase and never
  // got up — at ~1.8fps the dt clamp stretches a ~12s get-up to minutes of
  // wall time, so every later phase ran against a downed P1. Wait (up to
  // maxMs) until P1 is standing again before each combat phase.
  const waitStanding = async (label, maxMs) => {
    const end = Date.now() + (maxMs || 120000);
    let lastState = '?', lastHp = null, polls = 0;
    while (Date.now() < end) {
      const p = await probe();
      const f0 = (p.fighters || [])[0] || {}, f1 = (p.fighters || [])[1] || {};
      lastState = f0.state || '?'; lastHp = f0.hp;
      if (lastHp != null && lastHp <= 0) {
        say('WAITSTANDING ' + label + ': P1 hp=0 (pinned/KOed out) — match effectively over');
        return { standing: false, state: lastState, hp: lastHp, pinnedOut: true };
      }
      if (lastState === 'idle' || lastState === 'walk') return { standing: true, state: lastState, hp: lastHp };
      polls++;
      if (polls % 5 === 0) {
        say('WAITSTANDING ' + label + ': P1 ' + lastState + ' hp=' + lastHp + ' downStage=' + f0.downStage + ' getup=' + f0.getupStage + ' | P2 ' + f1.state + ' hp=' + f1.hp);
        await dismissModals('wait-' + label); // a promo modal pauses the game loop
      }
      await sleep(3000);
    }
    say('WAITSTANDING ' + label + ': P1 still ' + lastState + ' hp=' + lastHp + ' after ' + Math.round((maxMs || 120000) / 1000) + 's');
    return { standing: false, state: lastState, hp: lastHp };
  };

  const rapidSampleHit = async (label, ms, atkBase) => {
    const samples = [];
    const end = Date.now() + ms;
    let hitSeen = false, n = 0;
    while (Date.now() < end) {
      const p = await probe();
      const f0 = (p.fighters || [])[0] || {}, f1 = (p.fighters || [])[1] || {};
      samples.push({ t: p.t, p1: f0.state, clip: f0.clip || '-', p1hp: f0.hp, p1grap: f0.grappling, p2: f1.state, p2hp: f1.hp, p2grap: f1.grappling,
                     p1ap: f0.attackPhase, p1x: f0.x, p1z: f0.z, p2x: f1.x, p2z: f1.z });
      n++;
      if (atkBase && n % 6 === 0) {
        const cur = await page.evaluate(() => window.__ATK ? { rh: window.__ATK.rh.length, dmg: window.__ATK.dmg.length } : null).catch(() => null);
        if (cur && (cur.rh > atkBase.rh || cur.dmg > atkBase.dmg)) { hitSeen = true; break; }
      }
      await sleep(150);
    }
    probes.push({ label, rapid: samples, hitSeen });
    return { samples, hitSeen };
  };
  // PHASE 5 (RUN9): CLOSE-RANGE — FIRST, before the lunge strikes.
  // (Run 8: the band strike pinned P1 and the close phase never ran. The close
  //  phase is the decisive test, so it runs while P1 is guaranteed standing.
  //  Pinfalls are re-enabled right after it, before the real-rules phases.) — diagnostic phase under MODIFIED RULES.
  // Pinfall disabled by mutating the shared rules object
  // (BANNON_PINS.rules().pinfall = false; legal() then returns false, so
  // the rollup tick and covers cannot fire). Verified by reading the rules
  // back + calling legal(). Strikes, grapples and physics are untouched.
  // The rollup would otherwise pin P1 within ~2s of entering 1.30, and the
  // pin's non-ragdoll 'down' has no exit — close-range combat is simply
  // untestable under real rules in this build. Reported as modified rules.
  // Up to 3 taps per strike: the 2fps hit-window skip means a tap may never
  // call registerHit — repeat until a call happens, then judge by damage +
  // the registerHit diagnostic. A call without damage ends the attempts
  // (the diagnostic explains it; more taps at the same range won't change
  // the range/facing verdict).
  let closeLight = false, closeHeavy = false, closeGrapple = false;
  const pinsOff = await page.evaluate(() => {
    try {
      if (!window.BANNON_PINS || typeof BANNON_PINS.rules !== 'function') return { err: 'no BANNON_PINS.rules' };
      const R = BANNON_PINS.rules();
      const before = R ? R.pinfall : null;
      if (R) R.pinfall = false;
      const after = BANNON_PINS.rules() ? BANNON_PINS.rules().pinfall : null;
      let legalNow = null;
      try { const fs = (typeof fighters !== 'undefined') ? fighters : []; legalNow = BANNON_PINS.legal(fs[0], fs[1]); } catch (e) {}
      return { before, after, legalNow };
    } catch (e) { return { err: String(e.message).slice(0, 100) }; }
  }).catch(e => ({ err: String(e.message).slice(0, 100) }));
  say('CLOSE: pinsOff=' + JSON.stringify(pinsOff));
  if (pinsOff && pinsOff.after === false && pinsOff.legalNow === false) {
    const closeStrike = async (name, btn) => {
      if (!btn) { say('CLOSE ' + name + ': button not found'); return false; }
      const ws = await waitStanding('close-' + name, 120000);
      if (!ws.standing) { say('CLOSE ' + name + ': P1 never stood up (' + ws.state + ')'); return false; }
      const gap = await approachBand(0.9, 1.1, 8);
      say('CLOSE ' + name + ': in range, gap=' + (gap != null ? gap.toFixed(2) : 'n/a') + ' (pins off)');
      const maxTaps = (name === 'heavy') ? 6 : 3; // RUN14: the heavy missed
      // the hit window 3/3 in run 13 (frame luck) — 6 tickets for the re-run.
      for (let tap = 1; tap <= maxTaps; tap++) {
        const before = await sample('close-' + name + '-before-' + tap);
        const b1 = (before.fighters || [])[1] || {};
        const atkBase = await page.evaluate(() => window.__ATK ? { sa: window.__ATK.sa.length, rh: window.__ATK.rh.length, dmg: window.__ATK.dmg.length } : null).catch(() => null);
        await touchTap(btn.x + btn.w / 2, btn.y + btn.h / 2);
        await shot('close-' + name + '-mid-' + tap + '.png');
        const { samples, hitSeen } = await rapidSampleHit('close-' + name + '-rapid-' + tap, 15000, atkBase);
        const atkNew = atkBase ? await page.evaluate((b) => ({ sa: window.__ATK.sa.slice(b.sa), rh: window.__ATK.rh.slice(b.rh), dmg: window.__ATK.dmg.slice(b.dmg) }), atkBase).catch(() => null) : null;
        const after = await sample('close-' + name + '-after-' + tap);
        const a1 = (after.fighters || [])[1] || {};
        const hpDrop = (b1.hp != null && a1.hp != null) ? (b1.hp - a1.hp) : null;
        const called = !!(atkNew && atkNew.rh.some(r => isP1(r.who)));
        const landed = !!(called && hpDrop != null && hpDrop > 0);
        const states = [...new Set(samples.map(s => s.p1))].join(',');
        const aps = samples.map(s => s.p1ap).filter(v => v != null);
        say('CLOSE ' + name + ' tap ' + tap + ': called=' + called + ' hitSeen=' + hitSeen + ' P1 states [' + states + '] P2 hp ' + b1.hp + '->' + a1.hp +
            ' (drop ' + (hpDrop != null ? hpDrop.toFixed(1) : 'n/a') + ') attackPhase seen [' + [...new Set(aps)].join(',') + ']' +
            ' startAttack=' + JSON.stringify(atkNew && atkNew.sa) + ' registerHit=' + JSON.stringify(atkNew && atkNew.rh) +
            ' dmg=' + JSON.stringify(atkNew && atkNew.dmg) + ' -> ' + (landed ? 'PASS' : 'FAIL'));
        probes.push({ label: 'close-' + name + '-instrument-' + tap, ...(atkNew || {}) });
        await shot('close-' + name + '-' + tap + '.png');
        if (landed) return true;
        if (called) { say('CLOSE ' + name + ': registerHit called but no damage — diagnostic above is the verdict, stopping taps'); return false; }
        const st = await probe();
        const f0 = (st.fighters || [])[0] || {};
        if (f0.state !== 'idle' && f0.state !== 'walk') { const w2 = await waitStanding('close-' + name + '-tap' + tap, 60000); if (!w2.standing) { say('CLOSE ' + name + ': P1 ' + w2.state + ' after tap ' + tap + ', stopping'); return false; } }
      }
      return false;
    };
    closeLight = await closeStrike('light', btnLight);
    closeHeavy = await closeStrike('heavy', btnHeavy);
    // Close grapple (pins off): approach 0.8-1.0, tap grab up to 2x.
    if (btnGrab) {
      const ws = await waitStanding('close-grapple', 120000);
      if (!ws.standing) say('CLOSE grapple: P1 never stood up (' + ws.state + ')');
      else {
        const gap = await approachBand(0.8, 1.0, 8);
        say('CLOSE grapple: in range, gap=' + (gap != null ? gap.toFixed(2) : 'n/a') + ' (pins off)');
        for (let tap = 1; tap <= 2 && !closeGrapple; tap++) {
          const atkBase = await page.evaluate(() => window.__ATK ? { sa: window.__ATK.sa.length, rh: window.__ATK.rh.length, dmg: window.__ATK.dmg.length } : null).catch(() => null);
          await touchTap(btnGrab.x + btnGrab.w / 2, btnGrab.y + btnGrab.h / 2);
          const samples = await rapidSample('close-grapple-rapid-' + tap, 15000);
          const atkNew = atkBase ? await page.evaluate((b) => ({ sa: window.__ATK.sa.slice(b.sa), rh: window.__ATK.rh.slice(b.rh), dmg: window.__ATK.dmg.slice(b.dmg) }), atkBase).catch(() => null) : null;
          const states = [...new Set(samples.map(s => s.p1))].join(',');
          const sawGrapple = samples.some(s => s.p1grap || s.p2grap || (s.p1 && /grapple/i.test(s.p1)));
          const sawMove = atkNew && atkNew.sa.some(s => isP1(s.who));
          closeGrapple = sawGrapple || !!sawMove;
          say('CLOSE grapple tap ' + tap + ': P1 states [' + states + '] grappling-seen=' + sawGrapple + ' startAttack=' + JSON.stringify(atkNew && atkNew.sa) + ' -> ' + (closeGrapple ? 'PASS' : 'FAIL'));
          probes.push({ label: 'close-grapple-instrument-' + tap, ...(atkNew || {}) });
        }
      }
    } else say('CLOSE grapple: grab button not found');
  } else say('CLOSE: pins could not be disabled — close phase skipped (pinsOff=' + JSON.stringify(pinsOff) + ')');
  checks.CLOSE_LIGHT = closeLight; checks.CLOSE_HEAVY = closeHeavy; checks.CLOSE_GRAPPLE = closeGrapple;
  await shot('close-after.png');
  flush('close');
  // RUN9: re-enable pinfalls after the close phase so the strikes/finisher/
  // grapple run under REAL rules. The rules object is shared, so setting
  // .pinfall back to true restores it; verified via legal().
  const pinsOn = await page.evaluate(() => {
    try {
      if (!window.BANNON_PINS || typeof BANNON_PINS.rules !== 'function') return { err: 'no BANNON_PINS.rules' };
      const R = BANNON_PINS.rules();
      if (R) R.pinfall = true;
      const after = BANNON_PINS.rules() ? BANNON_PINS.rules().pinfall : null;
      let legalNow = null;
      try { const fs = (typeof fighters !== 'undefined') ? fighters : []; legalNow = BANNON_PINS.legal(fs[0], fs[1]); } catch (e) {}
      return { after, legalNow };
    } catch (e) { return { err: String(e.message).slice(0, 100) }; }
  }).catch(e => ({ err: String(e.message).slice(0, 100) }));
  say('CLOSE-DONE: pinfalls re-enabled=' + JSON.stringify(pinsOn));
  await backAway(2.0); // leave close range before the real-rules strikes

  // PHASE 6: STRIKES — light + heavy, both must land (registerHit + hp drop).
  // RUN9: 2 lunge attempts only. The band attempt 3 is DROPPED: the band
  // (1.31-1.45) sits outside Toxin's 1.23 strike ceiling (arm scale 0.78),
  // so it can only whiff — and the whiff-lurch then pins P1 (run 8) and
  // kills every later phase. The lunge attempts confirm the range story.
  // Rapid sample that exits early once a hit lands (registerHit or damage
  // recorded) so P1 can back away instead of idling in range through the
  // recovery — every idle second in range is rollup risk.
  const strikeTest = async (name, btn) => {
    if (!btn) { say('STRIKE ' + name + ': button not found'); return false; }
    for (let attempt = 1; attempt <= 2; attempt++) {
      const ws = await waitStanding('strike-' + name + '-' + attempt, 120000);
      if (!ws.standing) { say('STRIKE ' + name + ' attempt ' + attempt + ': P1 never stood up (' + ws.state + ')'); return false; }
      // RUN9: lunge only (1.45-1.70), safely outside the 1.30 rollup reach.
      const gap = await approachBand(1.45, 1.70, 8, 14);
      const before = await sample('strike-' + name + '-before-' + attempt);
      const b1 = (before.fighters || [])[1] || {};
      const atkBase = await page.evaluate(() => window.__ATK ? { sa: window.__ATK.sa.length, rh: window.__ATK.rh.length, dmg: window.__ATK.dmg.length } : null).catch(() => null);
      await touchTap(btn.x + btn.w / 2, btn.y + btn.h / 2);
      await shot('strike-' + name + '-mid' + (attempt > 1 ? '-retry' + attempt : '') + '.png');
      const { samples, hitSeen } = await rapidSampleHit('strike-' + name + '-rapid-' + attempt, 15000, atkBase);
      const atkNew = atkBase ? await page.evaluate((b) => ({ sa: window.__ATK.sa.slice(b.sa), rh: window.__ATK.rh.slice(b.rh), dmg: window.__ATK.dmg.slice(b.dmg) }), atkBase).catch(() => null) : null;
      const after = await sample('strike-' + name + '-after-' + attempt);
      const a1 = (after.fighters || [])[1] || {};
      const hpDrop = (b1.hp != null && a1.hp != null) ? (b1.hp - a1.hp) : null;
      // Task wording: a strike lands when registerHit fires AND P2 hp drops.
      const landed = !!(atkNew && atkNew.rh.some(r => isP1(r.who)) && hpDrop != null && hpDrop > 0);
      const states = [...new Set(samples.map(s => s.p1))].join(',');
      say('STRIKE ' + name + ' attempt ' + attempt + ': gap=' + (gap != null ? gap.toFixed(2) : 'n/a') + ' hitSeen=' + hitSeen + ' P1 states [' + states + '] P2 hp ' + b1.hp + '->' + a1.hp +
          ' (drop ' + (hpDrop != null ? hpDrop.toFixed(1) : 'n/a') + ') startAttack=' + JSON.stringify(atkNew && atkNew.sa) +
          ' registerHit=' + JSON.stringify(atkNew && atkNew.rh) +
          ' dmg=' + JSON.stringify(atkNew && atkNew.dmg) + ' -> ' + (landed ? 'PASS' : 'FAIL'));
      probes.push({ label: 'strike-' + name + '-instrument-' + attempt, ...(atkNew || {}) });
      await shot('strike-' + name + (attempt > 1 ? '-retry' + attempt : '') + '.png');
      if (landed) { await backAway(2.0); return true; }
      await backAway(2.0); // never idle in range between attempts
    }
    return false;
  };
  const lightOk = await strikeTest('light', btnLight);
  const heavyOk = await strikeTest('heavy', btnHeavy);
  checks.STRIKE = !!(lightOk && heavyOk);
  flush('strikes');

  // PHASE 7: FINISHER — set momentum 100 (test instrumentation, like run 8's
  // AI disable), tap the special/finisher button, verify a _finisher move
  // fires and P2 takes finisher damage / goes down.
  let finOk = false;
  if (btnFin) {
    const ws = await waitStanding('finisher', 120000);
    let gap = ws.standing ? await approachBand(1.45, 1.70, 8, 14) : null; // RUN7: lunge test first
    const setMom = await page.evaluate(() => {
      try {
        const fs = (typeof fighters !== 'undefined') ? fighters : [];
        if (fs[0]) { fs[0].momentum = 100; return { momentum: fs[0].momentum }; }
        return { err: 'no fighters[0]' };
      } catch (e) { return { err: String(e.message).slice(0, 100) }; }
    }).catch(e => ({ err: String(e.message).slice(0, 100) }));
    say('FINISHER: P1 standing=' + ws.standing + ' (' + ws.state + ') momentum set -> ' + JSON.stringify(setMom) + ' gap=' + (gap != null ? gap.toFixed(2) : 'n/a'));
    await sleep(1500);
    const readyP = await sample('finisher-ready');
    say('FINISHER: #finisherReady shown=' + readyP.finisherReadyShown + ' P1 momentum=' + ((readyP.fighters || [])[0] || {}).momentum);
    const before = await sample('finisher-before');
    const b1 = (before.fighters || [])[1] || {};
    const atkBase = await page.evaluate(() => window.__ATK ? { sa: window.__ATK.sa.length, rh: window.__ATK.rh.length, dmg: window.__ATK.dmg.length } : null).catch(() => null);
    let samples = [], atkNew = null;
    if (!ws.standing) say('FINISHER: P1 down — skipping taps (he never stands again from a non-ragdoll pin)');
    // RUN9: attempt 1 only — attempt 2's band re-approach (1.31-1.45) is
    // outside Toxin's 1.23 ceiling and risks the whiff-lurch pin (run 8).
    for (let attempt = 1; attempt <= 1 && ws.standing; attempt++) {
      if (attempt === 2) { gap = await approachBand(1.31, 1.45, 8); say('FINISHER attempt 2: re-approached to band, gap=' + (gap != null ? gap.toFixed(2) : 'n/a')); }
      await touchTap(btnFin.x + btnFin.w / 2, btnFin.y + btnFin.h / 2);
      await shot('finisher-mid' + (attempt > 1 ? '-retry' : '') + '.png');
      samples = await rapidSample('finisher-rapid-' + attempt, 20000);
      atkNew = atkBase ? await page.evaluate((b) => ({ sa: window.__ATK.sa.slice(b.sa), rh: window.__ATK.rh.slice(b.rh), dmg: window.__ATK.dmg.slice(b.dmg) }), atkBase).catch(() => null) : null;
      const firedYet = atkNew && (atkNew.sa.some(s => s.fin) || atkNew.dmg.some(d => d.fin));
      say('FINISHER attempt ' + attempt + ': fired=' + !!firedYet + ' sa=' + JSON.stringify(atkNew && atkNew.sa));
      if (firedYet) break;
      const st = await probe();
      const f0 = (st.fighters || [])[0] || {};
      if (attempt === 1 && f0.state !== 'idle' && f0.state !== 'walk') {
        say('FINISHER: P1 ' + f0.state + ' after attempt 1 — waiting to stand before retry');
        await waitStanding('finisher-retry', 120000);
      }
    }
    const after = await sample('finisher-after');
    const a1 = (after.fighters || [])[1] || {};
    const hpDrop = (b1.hp != null && a1.hp != null) ? (b1.hp - a1.hp) : null;
    const finFired = atkNew && (atkNew.sa.some(s => s.fin) || atkNew.dmg.some(d => d.fin));
    const states = [...new Set(samples.map(s => s.p1))].join(',');
    const clips = [...new Set(samples.map(s => s.clip))].join(',');
    finOk = !!(finFired && hpDrop != null && hpDrop >= 15);
    say('FINISHER: fired=' + !!finFired + ' P2 hp ' + b1.hp + '->' + a1.hp + ' (drop ' + (hpDrop != null ? hpDrop.toFixed(1) : 'n/a') +
        ') P2 state ' + a1.state + ' P1 states [' + states + '] clips [' + clips + '] sa=' + JSON.stringify(atkNew && atkNew.sa) +
        ' dmg=' + JSON.stringify(atkNew && atkNew.dmg) + ' -> ' + (finOk ? 'PASS' : 'FAIL'));
    probes.push({ label: 'finisher-instrument', ...(atkNew || {}) });
  } else say('FINISHER: finisher/special button not found');
  checks.FINISHER = finOk;
  await shot('finisher-after.png');
  flush('finisher');

  // PHASE 8: GRAPPLE under REAL RULES — lunge range only (1.45-1.70).
  // The close grapple runs in PHASE 5 (pins off): going to 0.8-1.0 under
  // real rules is a race with the rollup, and losing it would pin P1.
  // (Run 2's ROLLUP-CHECK dropped: the pin-on-
  // proximity mechanism is proven in code + runs 1-2.)
  let grappled = false;
  if (btnGrab) {
    for (let attempt = 1; attempt <= 1 && !grappled; attempt++) {
      const ws = await waitStanding('grapple-' + attempt, 120000);
      if (!ws.standing) { say('GRAPPLE attempt ' + attempt + ': P1 never stood up (' + ws.state + ')'); break; }
      const gap = await approachBand(1.45, 1.70, 8, 14);
      say('GRAPPLE attempt ' + attempt + ': gap before tap = ' + (gap != null ? gap.toFixed(2) : 'n/a'));
      const atkBase = await page.evaluate(() => window.__ATK ? { sa: window.__ATK.sa.length, rh: window.__ATK.rh.length, dmg: window.__ATK.dmg.length } : null).catch(() => null);
      await touchTap(btnGrab.x + btnGrab.w / 2, btnGrab.y + btnGrab.h / 2);
      const samples = await rapidSample('grapple-rapid-' + attempt, 15000);
      const atkNew = atkBase ? await page.evaluate((b) => ({ sa: window.__ATK.sa.slice(b.sa), rh: window.__ATK.rh.slice(b.rh), dmg: window.__ATK.dmg.slice(b.dmg) }), atkBase).catch(() => null) : null;
      const states = [...new Set(samples.map(s => s.p1))].join(',');
      const sawGrapple = samples.some(s => s.p1grap || s.p2grap || (s.p1 && /grapple/i.test(s.p1)));
      const sawMove = atkNew && atkNew.sa.some(s => isP1(s.who));
      grappled = sawGrapple || !!sawMove;
      say('GRAPPLE attempt ' + attempt + ': P1 states [' + states + '] grappling-seen=' + sawGrapple + ' startAttack=' + JSON.stringify(atkNew && atkNew.sa) + ' -> ' + (grappled ? 'PASS' : 'FAIL'));
      probes.push({ label: 'grapple-instrument-' + attempt, ...(atkNew || {}) });
      if (!grappled && attempt === 1) await shot('grapple-retry.png');
    }
  } else say('GRAPPLE: grab button not found');
  checks.GRAPPLE = grappled;
  await shot('grapple.png');
  flush('grapple');



  // wrap up
  const fin = await page.evaluate(() => {
    try{
      const S = window.__RP, d = S.dts.slice().sort((a, b) => a - b);
      const pct = q => d.length ? +d[Math.min(d.length - 1, Math.floor(d.length * q))].toFixed(1) : 0;
      return { frames: S.frames, seconds: +((performance.now() - S.t0) / 1000).toFixed(1),
        fps: +(S.frames / Math.max(0.001, (performance.now() - S.t0) / 1000)).toFixed(2),
        frameMs: { p50: pct(0.5), p90: pct(0.9), p99: pct(0.99) },
        stalls: S.stalls.length, errors: S.errors.slice(0, 20), errorCount: S.errors.length,
        throws: S.throws.slice(0, 20), throwCount: S.throws.length,
        updateCalls: S.updateCalls, ctxLost: S.ctxLost.length };
    }catch(e){ return { finError: String(e.message).slice(0, 120) }; }
  }).catch(e => ({ finError: 'evaluate failed: ' + String(e.message).slice(0, 120) }));

  const allPass = ['ROSTER', 'PREVIEW', 'MOVE', 'GRAPPLE', 'STRIKE', 'FINISHER'].every(k => checks[k] === true);
  const report = { phase: 'done', verdict: allPass ? 'PASS' : 'FAIL', menuAt, selectAt, fightAt,
    checks, log, probes, fin, pageErrors, failedReqs,
    shots: fs.readdirSync(OUT).filter(f => f.endsWith('.png')) };
  fs.writeFileSync(path.join(OUT, 'toxin_report.json'), JSON.stringify(report, null, 1));
  await ctx.close();
  await browser.close();
  say('DONE. verdict=' + (allPass ? 'PASS' : 'FAIL') + ' checks=' + JSON.stringify(checks) +
      ' fps=' + (fin.fps || '?') + ' pageErrors=' + pageErrors.length +
      ' failedReqs=' + failedReqs.length + ' throws=' + (fin.throwCount || 0));
  process.exit(allPass ? 0 : 1);
})().catch(e => { console.error('FATAL: ' + (e && e.stack || e)); process.exit(1); });
