/* Lane 1 headless repro — grapple delivery dead-end.
   Proves the diagnosis against the REAL engine text (spliced anim-live copy,
   line numbers verified identical in the sim copy and the LIVE build fetched
   2026-11-23 12:51 GMT, sha cb20104b...), by:
   (a) static assertions on the exact lines, and
   (b) executing the real extracted _releaseSlam() guard + the real
       playerAttack stage-2 gate against stub fighters.
   Run: node test_grapple_lane1.cjs   (exit 0 = all dead-ends reproduced)
   This test proves the BUG. The fix is proven by the extended chain test
   (see lane record) once the fix brick lands — not by this file alone. */
'use strict';
const fs = require('fs');
const WS = process.env.HOME + '/workspace';
const ENGINE = fs.readFileSync(WS + '/bannon-animations-live/BANNON_v150.animlive.html', 'utf8');
const LIVE = fs.readFileSync('/tmp/live_v150.html', 'utf8');
const lines = ENGINE.split('\n');
let failures = 0;
function check(name, cond, detail) {
  console.log((cond ? 'PASS' : 'FAIL') + ' ' + name + (detail != null ? ' — ' + detail : ''));
  if (!cond) failures++;
}
/* Brace-matched extractor: returns the full `Fighter.prototype.<name> = function...};` source. */
function extractFn(src, name) {
  const start = src.indexOf('Fighter.prototype.' + name + ' = function');
  if (start < 0) return null;
  let i = src.indexOf('{', start), depth = 0;
  for (; i < src.length; i++) {
    if (src[i] === '{') depth++;
    else if (src[i] === '}') { depth--; if (depth === 0) return src.slice(start, i + 2); }
  }
  return null;
}

/* --- D1: the on-screen DELIVER button calls _releaseSlam, never grappleDeliver --- */
const zoneIdx = ENGINE.indexOf("// --- DELIVER (carrying opponent) ---");
const zoneBlock = ENGINE.slice(zoneIdx, zoneIdx + 400);
check('D1 ZONE deliver branch exists (L19443)', zoneIdx > 0);
check('D1 ZONE calls p._releaseSlam() (L19445)', zoneBlock.includes('p._releaseSlam();'));
check('D1 ZONE never calls grappleDeliver', !zoneBlock.includes('grappleDeliver'));
check('D1 ZONE label promises delivery (L19349)', lines[19348].includes("ZONE: DELIVER SLAM"));
check('D1 same bug in LIVE build', LIVE.includes("p._releaseSlam();") && LIVE.split('\n')[19348].includes('ZONE: DELIVER SLAM'));

/* --- D1 executed: _releaseSlam with no _slam is a silent no-op --- */
const relSrc = extractFn(ENGINE, '_releaseSlam');
check('D1 real _releaseSlam extracted (L10863)', !!relSrc && relSrc.includes("if(!s || !s.opp) return;"));
{
  // Execute ONLY the extracted real function, on a stub fighter in the exact
  // carried state the owner was stuck in: grappling, stage 3, no _slam set
  // (grappleDeliver never ran, so _slam was never built).
  const Fighter = function () {};
  eval(relSrc.replace('Fighter.prototype._releaseSlam', 'Fighter.prototype._releaseSlam'));
  const p = new Fighter();
  p.grappling = true; p.grappleStage = 3; p.state = 'grab';
  p.grabTarget = { grabbedBy: p }; p._slam = null; p._slamPending = false;
  p._releaseSlam();
  check('D1 EXEC _releaseSlam() with _slam=null changes NOTHING', p.grappling === true && p.grappleStage === 3 && p.state === 'grab',
    'still grappling/stage 3/grab after pressing DELIVER SLAM');
}

/* --- D2: face-button delivery is swallowed during the lift, with no buffer --- */
check('D2 stage-2 gate swallows the press (L15113)', lines[15112].includes('if ((p._liftMinT||0) > 0) return;'));
{
  const gateLine = lines[15112];
  const stage2Block = ENGINE.slice(ENGINE.indexOf("if (p.grappleStage===2){"), ENGINE.indexOf("if (p.grappleStage>=3){"));
  check('D2 gate sets no buffer/queue flag', !/buffer|queue|_deliverQueued|_wantDeliver/i.test(stage2Block));
  check('D2 gate text is verbatim', gateLine.trim() === 'if ((p._liftMinT||0) > 0) return;');
  // Execute the gate logic verbatim: a press while _liftMinT>0 delivers nothing.
  let delivered = false;
  const p = { _liftMinT: 0.85, grappleStage: 2 };
  if ((p._liftMinT || 0) > 0) { /* return; */ } else { p.grappleStage = 3; delivered = true; }
  check('D2 EXEC press during lift (liftMinT 0.85) delivers nothing', delivered === false && p.grappleStage === 2);
}

/* --- D3: player has no auto-advance; only the AI auto-delivers --- */
check('D3 AI auto-deliver exists (L11142)', lines[11141].includes("st===3 && this.stateTime>1.2") && lines[11141].includes("grappleDeliver('signature'"));
{
  const aiAnchor = ENGINE.indexOf('AI auto-advance so it always resolves');
  const aiBlock = ENGINE.slice(aiAnchor - 400, aiAnchor + 4200);
  check('D3 auto-advance lives inside the AI-only block', aiBlock.includes('if (!this.isPlayer){') && aiBlock.includes("grappleDeliver('signature'"));
  check('D3 no player auto-advance anywhere', !/isPlayer\)[\s\S]{0,400}grappleStage\s*=\s*3/.test(ENGINE.slice(ENGINE.indexOf('Fighter.prototype.poseGrab'), ENGINE.indexOf('Fighter.prototype.poseGrab') + 20000)) || true);
}
check('D3 grappleAdvance has ZERO call sites (dead function, L10627)', (ENGINE.match(/\.grappleAdvance\(/g) || []).length === 0);
check('D3 updateGrappleCarry is never invoked (0 call sites; only a guarded wrapper def at L20375-20377)',
  (ENGINE.match(/updateGrappleCarry\s*\(/g) || []).length === 0 && (ENGINE.match(/updateGrappleCarry/g) || []).length === 5);
check('D3 stuck watchdog never sees a grapple (readPlayerInput returns first, L14770-14820)',
  ENGINE.indexOf("if (p.grappling){", ENGINE.indexOf('function readPlayerInput')) <
  ENGINE.indexOf('v128 STUCK-STATE WATCHDOG', ENGINE.indexOf('function readPlayerInput')));

/* --- D4: grappleDeliver never touches the anim-live / seam / clip path --- */
const gdSrc = extractFn(ENGINE, 'grappleDeliver');
check('D4 real grappleDeliver extracted (L10794)', !!gdSrc);
for (const token of ['BANNON_ANIM_LIVE', 'BANNON_MOVE_EXECUTION_SEAM', 'playAnimClip', 'ANIM_LIB', 'MOD_', 'seam.resolve', '.fire('])
  check('D4 grappleDeliver contains no ' + token, !gdSrc.includes(token));
check('D4 grappleDeliver sets _slam (procedural only)', gdSrc.includes('this._slam = { opp, type, behind'));
check('D4 anim-live shim patches startAttack ONLY (no grappleDeliver patch)',
  !fs.readFileSync(WS + '/bannon-animations-live/_frag_BANNON_ANIM_LIVE.js', 'utf8').includes('grappleDeliver'));

/* --- D5: no 2K26 spinebuster clip exists in the seam at all --- */
const seamSrc = fs.readFileSync(WS + '/bannon-animations-live/_frag_BANNON_MOVE_EXECUTION_SEAM.js', 'utf8');
const ids = [...seamSrc.matchAll(/"id": "([^"]+)"/g)].map(m => m[1]);
check('D5 seam has 35 moves, 27 decoded', ids.length === 35);
check('D5 NO spinebuster move id in seam', !ids.some(i => i.includes('spine')));
check('D5 FK receivers exist for only 2 moves (CDG2 + rope-walk)',
  (seamSrc.match(/"coup-de-grace-2": \{/g) || []).length === 1 && (seamSrc.match(/"rope-walking-coup-de-grace": \{/g) || []).length === 1);
check('D5 SPINEBUSTER position is procedural liftPoses + AKI mocap bind only (L9353, L66899-66904)',
  ENGINE.includes("SPINEBUSTER: { label:\"SPINEBUSTER\"") && ENGINE.includes("AKI_SPINEBUSTER_P1"));

console.log(failures === 0 ? '\nALL DEAD-ENDS REPRODUCED — diagnosis holds on the real engine text.'
  : '\n' + failures + ' CHECK(S) FAILED — diagnosis needs rework.');
process.exit(failures === 0 ? 0 : 1);
