#!/usr/bin/env node
/* exertion_truth.cjs — IN-GAME proof for BANNON_EXERT (Phases 0 + 1 + 4 of the LIFTPHYS-to-every-move plan).
 *
 *   node tools/harness/exertion_truth.cjs [--chrome /path/to/chrome] [--remote] [--out DIR] [--only a,b,...]
 *
 * --no-shots runs the gates without screenshots (series + JSON only): under heavy box load each
 * CDP capture costs ~25 s, which turns the 12-scenario run into hours; the gates need the series
 * data, not the PNGs. In no-shots mode the capture loop samples every 2 s so the rAF-starved game
 * still gets wall time to advance. Run the visual scenarios separately (with shots) for proof frames.
 * Boot notes (measured 2026-11-20 under load): the engine file takes ~6 min to parse far enough
 * for BANNON_EXERT (last brick) to exist — the harness waits up to 900 s for it before startFight.
 * The entrance walkout is skipped at boot and in every fixture (it drags the fighters to their
 * homeSpots on game time and breaks the fixture's positions). The game runs at ~0.5% real-time
 * speed in the sandbox, so captures run on WALL budgets (done() still cuts them short) and key
 * presses are long holds with retry-until-state.
 * Two parts. (1) NODE PREAMBLE (no browser): extracts EXERT_MODEL and LIFTPHYS_MODEL from the engine file,
 * asserts the two K tables and the shared functions (fatigueStep / hillRate / targetLoad / resistance /
 * botchRelease) agree exactly, asserts the .src.html EXERT block is byte-identical, and runs the generalized
 * effort sim through scripted scenarios (fresh/gassed delivery, fresh/gassed instant). A failure here fails
 * fast with a clear message — the shared math must never drift silently.
 * (2) BROWSER GATES (one live match, STICK_UP vs GOLEM, P2 human-controlled so no AI input interferes).
 * Same fixture pattern as lift_truth.cjs: body numbers set as a test fixture, lifts driven with REAL KEYS
 * (G lockup, W+J hoist), named moves launched through the engine's own window.execGrappleMove (the same
 * entry point the shot-caller and the finisher paths call). Gates:
 *   (a) fatigue carries across moves: two lifts in a row — the second is harder (higher maxL, longer reach)
 *   (b) instant moves cost exertion (measurable _exert change) and can botch when gassed
 *   (c) no regression: the lift scenarios still produce the lift_truth outcomes (clean/struggle/botch/crash)
 *   (d) reposition costs exertion and can be resisted (fresh victim + gassed attacker = struggle or hold lost)
 *   (+) delivery under the model: a gassed delivery is slower (longer drive) and weaker (lower forceF) than fresh
 * Lane B (Phases 2+3) adds:
 *   (e) strikes cost exertion; a gassed strike is slower + weaker (longer t, lower forceF, lower hpDelta)
 *   (e) a gassed big swing botches (stall/collapse/crash/dropped) and lands nothing
 *   (e) a gassed whiffed spinning kick stumbles/slips (maxTeeter > 0.35 or state 'stumble' or crash)
 *   (f) running drains the tank (MF rises over a 1.2 s game-time run) and gassed running is slower
 *       (run speed from _exertRunTot: gassed < 0.8x fresh — load-independent, game seconds + metres)
 *   (f) running moves feel their run-up (runT/runDist/mf0 on the effort) and a gassed running move
 *       is slower + weaker; the Gore (AKI_SPEAR_P1) under the model, fresh vs gassed
 * Phase 4 adds:
 *   (g) dives: the climb is slower + costs when gassed; the perch teeters under fatigue and can
 *       slip; a gassed dive is weaker (lower forceF) and short (lands far from the target); a
 *       gassed dive botches (crash / short / under-rotated); the springboard costs + is weaker
 *       when gassed
 * LANE E EXTENSION (Phase 7 + AI reads, 2026-11-20): the preamble also asserts the EXERT7 brick is
 * byte-identical in .src.html and checks the Phase 7 math (getup Hill rate, taunt rest). New browser
 * gates: (e1) taunt rests the muscle model (plan default, Q1 open); (e2) gassed getup slower than
 * fresh; (e3) getup collapses at deep fatigue; (e4) gassed rebound slower + costs; (e5) whip costs
 * the whipper; (e6) AI picks cheaper moves when gassed; (e7) AI paces when gassed / presses a
 * gassed opponent; (e8) AI rest-taunts when gassed with room; (e9) gassed AI botches more (same
 * instant move, AI attacker). The AI decision probes (e6-e8) call updateAI/aiEquippedOrPool
 * directly — no game time needed, so they run in seconds. --preamble-only runs the Node checks
 * and exits before the browser gates.
 * Strips: <out>/<scenario>_strip.png (+ the single frames). Numbers: <out>/exertion_truth.json.
 * --remote serves files absent from a sparse checkout via `gh api` at HEAD (same as lift_truth.cjs).
 */
const http = require('http');
const fs = require('fs');
const os = require('os');
const path = require('path');
const { execFileSync, execFile } = require('child_process');
// Playwright is only needed for the browser gates — the Node preamble must run without it
// (--preamble-only is the fast check). Resolve lazily: local install, PW_MODULE, or NODE_PATH.
let chromium = null;
try { ({ chromium } = require('playwright')); }
catch (e) { try { ({ chromium } = require(process.env.PW_MODULE || 'playwright')); } catch (e2) { chromium = null; } }

const ROOT = path.dirname(path.dirname(__dirname));
const arg = (n, d) => { const i = process.argv.indexOf('--' + n); return i > 0 && process.argv[i+1] ? process.argv[i+1] : d; };
const has = n => process.argv.indexOf('--' + n) > 0;
const sleep = ms => new Promise(r => setTimeout(r, ms));

// ============ PART 1: NODE PREAMBLE — the shared math must agree, and the model must behave ============
const B_L = '// == BANNON_LIFTPHYS_MODEL_BEGIN ==', E_L = '// == BANNON_LIFTPHYS_MODEL_END ==';
const B_E = '// == BANNON_EXERT_MODEL_BEGIN ==', E_E = '// == BANNON_EXERT_MODEL_END ==';
const B_7 = '// == BANNON_EXERT7_BEGIN ==', E_7 = '// == BANNON_EXERT7_END ==';
function block(file, b, e){ const s = fs.readFileSync(path.join(ROOT, file), 'utf8'); const i = s.indexOf(b), j = s.indexOf(e); if (i < 0 || j < 0) throw new Error('model markers missing in ' + file); return s.slice(i, j + e.length); }
const preamble = { ok:true, checks:[] };
function check(name, pass, detail){ preamble.checks.push({ name, pass:!!pass, detail:detail||null }); if (!pass) preamble.ok = false; console.log('[exertion_truth:node]', pass ? 'PASS' : 'FAIL', name, detail ? JSON.stringify(detail).slice(0, 220) : ''); }
const liveL = block('BANNON_v150.html', B_L, E_L), srcL = block('BANNON_v150.src.html', B_L, E_L);
const liveE = block('BANNON_v150.html', B_E, E_E), srcE = block('BANNON_v150.src.html', B_E, E_E);
const live7 = block('BANNON_v150.html', B_7, E_7), src7 = block('BANNON_v150.src.html', B_7, E_7);
check('src.html EXERT block byte-identical', liveE === srcE, { chars: liveE.length });
check('src.html LIFTPHYS block byte-identical', liveL === srcL, { chars: liveL.length });
check('src.html EXERT7 block byte-identical', live7 === src7, { chars: live7.length });
const LM = new Function(liveL + '\nreturn LIFTPHYS_MODEL;')();
const EM = new Function(liveE + '\nreturn EXERT_MODEL;')();
const kDiff = Object.keys(EM.K).filter(k => LM.K[k] !== EM.K[k]).concat(Object.keys(LM.K).filter(k => EM.K[k] === undefined));
check('K tables identical (EXERT vs LIFTPHYS)', kDiff.length === 0, { diff: kDiff });
function sweepEq(name, fn){
  let worst = 0, bad = null;
  for (let i = 0; i < 200; i++){
    const a = fn(LM, i), b = fn(EM, i);
    const d = (typeof a === 'number' && typeof b === 'number') ? Math.abs(a - b) : (JSON.stringify(a) === JSON.stringify(b) ? 0 : 1);
    if (d > worst){ worst = d; bad = { i, a, b }; }
  }
  check('shared fn identical: ' + name, worst === 0, bad ? { worst, bad } : { worst });
}
sweepEq('hillRate', (M, i) => M.hillRate(i / 100));
sweepEq('targetLoad', (M, i) => M.targetLoad(0.5 + (i % 20) / 10, (i % 10) / 10, ((i * 7) % 10) / 10));
sweepEq('resistance', (M, i) => M.resistance((i % 10) / 10, ((i * 3) % 10) / 10, i % 3 !== 0, ((i * 5) % 10) / 10));
sweepEq('fatigueStep', (M, i) => { const m = { MA:0.1, MR:0.8, MF:0.1 }; for (let k = 0; k < 50; k++) M.fatigueStep(m, 0.3 + (i % 7) / 10, 1/120); return [m.MA, m.MR, m.MF].map(x => +x.toFixed(6)); });
sweepEq('botchRelease', (M, i) => { const r = M.botchRelease(i % 3, i % 2 ? 1 : -1, 0.1, 0.8, 0.02, 0.1, 0.5 + (i % 5) / 10, 1.4); return [r.victimVel, r.lifterKnock, r.victimDmg, r.staminaCost]; });
// the generalized effort sim, scripted: a fresh delivery goes clean at authored speed; a gassed one
// grinds (struggle) or fails; a fresh instant is clean; a gassed instant struggles or botches.
// Lane B adds strikes + running: TL values below are the in-engine strikeTL/targetLoadFor outputs
// for the named fixture (str 0.5, equal masses) — the browser gates verify the full path; these sims
// pin the MODEL's behavior at those loads. opts: { massV, resist01, spin, stallT, rateFloor } — strikes carry
// no victim mass (massV 0, resist 0); the spin drive is passed exactly as the brick does (recovery
// only, progress > 0.60 — the model's own 0.55 gate is the second lock). Phase 4 dives pass
// resist01/rateFloor through the same opts (climb 0.55, perch 0.80 + rateFloor 0, flight 0 + rateFloor 0).
function runEffort(mf, stam, TL, dur, balance, secs, opts){
  opts = opts || {};
  const m = { MA:0, MR:1 - mf, MF:mf }, e = EM.effort();
  const n = Math.round(secs / EM.K.DT);
  for (let i = 0; i < n; i++){
    const spin = (e.progress > 0.60) ? (opts.spin || 0) : 0;
    if (!EM.effortStep(e, m, { TL, massA:100, massV:(opts.massV != null ? opts.massV : 100), resist01:(opts.resist01 != null ? opts.resist01 : 0.3),
      dur, balance, severity:1, rateFloor:(opts.rateFloor != null ? opts.rateFloor : 0.30), stallT:(opts.stallT != null ? opts.stallT : 1.0), spin }, EM.K.DT)) break;
    if (e.reached) break;
  }
  return { outcome: EM.NAMES[e.outcome], t:+e.t.toFixed(2), progress:+e.progress.toFixed(2), maxL:+e.maxL.toFixed(2), maxTeeter:+e.maxTeeter.toFixed(2), MF:+m.MF.toFixed(3) };
}
const simFreshDel = runEffort(0.00, 1.0, 0.55, 0.33, 0.80, 3);
const simGasDel = runEffort(0.25, 0.45, 0.65, 0.33, 0.80, 3);
const simGasDelFail = runEffort(0.35, 0.35, 0.75, 0.33, 0.80, 3);
const simFreshInst = runEffort(0.00, 1.0, 0.40, 0.33, 0.35, 3);
const simGasInst = runEffort(0.45, 0.30, 0.50, 0.33, 0.35, 3);
check('model: fresh delivery clean + fast', simFreshDel.outcome === 'clean' && simFreshDel.t < 0.6, simFreshDel);
check('model: gassed delivery struggles (slower)', simGasDel.outcome === 'struggle' && simGasDel.t > simFreshDel.t * 1.5, simGasDel);
check('model: gassed delivery fails when overloaded', ['stall','collapse','dropped','crash'].indexOf(simGasDelFail.outcome) >= 0, simGasDelFail);
check('model: fresh instant clean', simFreshInst.outcome === 'clean', simFreshInst);
check('model: gassed instant struggles or fails', ['struggle','stall','collapse','dropped','crash'].indexOf(simGasInst.outcome) >= 0, simGasInst);
// Lane B (Phases 2+3): strikes — a fresh jab is clean at authored speed; a gassed jab grinds; a
// gassed big swing (loaded finisher, TL 0.69 at MF 0.55) stalls in the windup. Running — a fresh
// spear drives clean; a gassed spear (MF 0.35) grinds at the rate floor; an overloaded one stalls.
// Whiffs — a fresh spinning kick holds its feet (teeter stays under the crash line); a gassed one
// loses them (the spin drive beats the shrunken control authority: crash, or a stumble-grade wobble).
const simFreshStrike = runEffort(0.00, 1.0, 0.34, 0.33, 0.20, 3, { massV:0, resist01:0, stallT:0.6 });
const simGasStrike = runEffort(0.50, 0.30, 0.42, 0.33, 0.20, 3, { massV:0, resist01:0, stallT:0.6 });
const simGasBigSwing = runEffort(0.55, 0.30, 0.69, 0.45, 0.45, 3, { massV:0, resist01:0, stallT:0.6 });
// TUNING (Lane B, 2026-11-20): the first gassed-whiff fixture (MF 0.50, TL 0.51) STALLED in the
// windup (L 1.05) — the swing never started, so no whiff could happen. A whiff test needs the swing
// to COMPLETE and the feet to go in recovery: MF 0.40 (L ~0.83, grinds at the rate floor, reaches
// recovery with shrunken control authority). The first gassed-spear fixture (MF 0.35) COLLAPSED at
// progress 0.96 — MF creeps up during the long grind until L crosses 1.0 and overT trips the
// collapse. That is the collapsed-spear behavior working as designed, so it stays as its own check
// (collapse late, progress > 0.8) and the grind case moves to MF 0.30.
// DUR CORRECTION (Lane B, 2026-11-20): the whiff sims first used dur 0.45 (the procedural strike
// dur), but the browser mirrors the CLIP dur (0.792 s) divided by the strike's spd factor —
// measured 0.969 fresh / 1.114 gassed in batch 2. The longer swing exposes the pendulum to the
// spin drive ~2.4x longer, so the 0.45 sims UNDER-predicted teeter (fresh 0.24 vs browser 0.467
// with the tail; the tail itself is now frozen at completion by the brick). Fixtures use the
// measured mirror values so the preamble predicts the browser.
const simFreshSpinWhiff = runEffort(0.00, 1.0, 0.41, 0.97, 0.60, 3, { massV:0, resist01:0, stallT:0.6, spin:3.0 });
// TL CORRECTION (same day): the gassed whiff first used TL 0.50, but the browser's strikeTL for
// this fixture is ~0.44 (browser maxL 0.744 at available ~0.58; the 0.50 sim peaked at L 0.97 and
// ground forever at progress 0.82 — the rate dies near L 1 without tripping any failure rung).
// TL 0.44 reproduces the browser's maxL and completes.
const simGasSpinWhiff = runEffort(0.40, 0.40, 0.44, 1.11, 0.60, 3, { massV:0, resist01:0, stallT:0.6, spin:3.0 });
const simFreshRun = runEffort(0.00, 1.0, 0.52, 0.38, 0.70, 3, { resist01:0.21, stallT:0.6 });
const simGasRun = runEffort(0.30, 0.55, 0.60, 0.38, 0.70, 3, { resist01:0.21, stallT:0.6 });
const simGasRunCollapse = runEffort(0.35, 0.50, 0.61, 0.38, 0.70, 3, { resist01:0.21, stallT:0.6 });
const simGasRunFail = runEffort(0.45, 0.40, 0.63, 0.38, 0.70, 3, { resist01:0.21, stallT:0.6 });
check('model: fresh strike clean + fast', simFreshStrike.outcome === 'clean' && simFreshStrike.t < 0.6, simFreshStrike);
check('model: gassed strike struggles (slower)', simGasStrike.outcome === 'struggle' && simGasStrike.t > simFreshStrike.t * 1.5, simGasStrike);
check('model: gassed big swing stalls', ['stall','collapse','dropped','crash'].indexOf(simGasBigSwing.outcome) >= 0, simGasBigSwing);
check('model: fresh spinning whiff holds its feet', simFreshSpinWhiff.maxTeeter < 0.35 && ['clean','struggle'].indexOf(simFreshSpinWhiff.outcome) >= 0, simFreshSpinWhiff);
check('model: gassed spinning whiff loses its feet', simGasSpinWhiff.maxTeeter > 0.35, simGasSpinWhiff);
check('model: fresh spear clean + fast', simFreshRun.outcome === 'clean' && simFreshRun.t < 0.6, simFreshRun);
check('model: gassed spear grinds (slower)', simGasRun.outcome === 'struggle' && simGasRun.t > simFreshRun.t * 1.5, simGasRun);
check('model: gassed spear collapses late (drive dies at the last inch)', simGasRunCollapse.outcome === 'collapse' && simGasRunCollapse.progress > 0.8, simGasRunCollapse);
check('model: gassed spear fails when overloaded', ['stall','collapse','dropped','crash'].indexOf(simGasRunFail.outcome) >= 0, simGasRunFail);
// Phase 4 — dives: the climb (a Hill effort on the ropes), the perch (a balance hold on a live
// rope), the flight (ballistic — the model steps fatigue + the small in-air pendulum; the sim
// measures the flight's LOAD, since the real flight's progress tracks airT, not the Hill rate).
// TLs from the model math (targetLoad(1.0, stam, 0) x profile load): climb load 0.90, perch 0.70,
// dive 0.75; fresh stam 1.0 -> TL factor 0.62, gassed stam 0.3 -> 0.771. The perch crash window
// is L0 ~0.75-0.80: too fresh and the wobble is contained, too gassed and the perch stalls before
// the teeter can grow (progress sinks -> legs -> 0 -> no drive). Fixtures sit in the window.
const simFreshClimb = runEffort(0.00, 1.0, 0.558, 0.59, 0.70, 3, { resist01:0.55 });
const simGasClimb = runEffort(0.15, 0.55, 0.638, 0.59, 0.70, 3, { resist01:0.55 });
const simFreshPerch = runEffort(0.00, 1.0, 0.434, 3.40, 1.00, 3.4, { resist01:0.80, rateFloor:0 });
const simGasPerch = runEffort(0.30, 0.40, 0.522, 3.40, 1.00, 3.4, { resist01:0.80, rateFloor:0 });
const simFreshDive = runEffort(0.00, 1.0, 0.465, 0.82, 1.00, 1, { resist01:0, rateFloor:0 });
const simGasDive = runEffort(0.40, 0.30, 0.578, 0.82, 1.00, 1, { resist01:0, rateFloor:0 });
check('model: fresh climb clean + fast', simFreshClimb.outcome === 'clean' && simFreshClimb.t < 0.9, simFreshClimb);
check('model: gassed climb struggles (slower)', (simGasClimb.outcome === 'struggle' || ['stall','collapse','dropped','crash'].indexOf(simGasClimb.outcome) >= 0) && simGasClimb.t > simFreshClimb.t * 1.3, simGasClimb);
check('model: fresh perch holds (no botch, low teeter)', ['stall','collapse','dropped','crash'].indexOf(simFreshPerch.outcome) < 0 && simFreshPerch.maxTeeter < 0.6, simFreshPerch);
check('model: gassed perch slips or teeters hard', simGasPerch.outcome === 'crash' || simGasPerch.maxTeeter > 0.8, simGasPerch);
check('model: fresh dive flight light load', simFreshDive.maxL < 0.65 && simFreshDive.outcome !== 'crash', simFreshDive);
check('model: gassed dive flight heavy load (struggle at landing)', simGasDive.maxL > 0.65, simGasDive);
// ---- Lane E (Phase 7) math: the getup rate + the taunt rest, from the shared model ----
// Getup TL 0.55 (E7.TUNE.GETUP_TL): fresh (avail 1.0) rises at full Hill rate; MF 0.35 (avail
// 0.65) grinds at ~0.30 (the brick's rate floor); MF 0.60 (avail 0.40) is past the collapse line
// (L 1.375 > 1.25) and the Hill rate goes negative — the brick floors the rate at 0.30 and
// collapses on sustained overload.
const getupFresh = EM.hillRate(0.55 / 1.00), getupGas = EM.hillRate(0.55 / 0.65), getupColl = EM.hillRate(0.55 / 0.40);
check('model: getup fresh full rate, gassed grinds, deep fatigue past collapse line',
  getupFresh === 1 && getupGas > 0.2 && getupGas < 0.6 && getupColl < 0 && (0.55 / 0.40) > 1.25,
  { fresh:+getupFresh.toFixed(3), gassed:+getupGas.toFixed(3), collapse:+getupColl.toFixed(3), L_collapse:+(0.55/0.40).toFixed(3) });
// Taunt rest (plan default): rest steps at TL 0 reduce MF. A 1.5 s taunt at 3x bonus rest + the
// passive 1x = 6 s of rest-time; at MF 0.30 that must move MF down measurably (> 0.005).
const restM = { MA:0, MR:0.70, MF:0.30 };
for (let i = 0; i < Math.round(6 / EM.K.DT); i++) EM.fatigueStep(restM, 0, EM.K.DT);
check('model: taunt rest reduces MF (6 s rest-time at MF 0.30)', (0.30 - restM.MF) > 0.005, { mf0:0.30, mf1:+restM.MF.toFixed(4), dMF:+((0.30 - restM.MF)).toFixed(4) });
// Rebound TL 0.50: fresh full rate, MF 0.35 grinds (~0.55) — the rebound slowdown is real math.
const rebFresh = EM.hillRate(0.50 / 1.00), rebGas = EM.hillRate(0.50 / 0.65);
check('model: rebound fresh full rate, gassed slower', rebFresh === 1 && rebGas > 0.4 && rebGas < 0.75,
  { fresh:+rebFresh.toFixed(3), gassed:+rebGas.toFixed(3) });
if (has('preamble-only')){ console.log('[exertion_truth:node] PREAMBLE-ONLY — ' + (preamble.ok ? 'all pass' : 'FAILED')); process.exit(preamble.ok ? 0 : 1); }
if (!preamble.ok){ console.log('[exertion_truth:node] PREAMBLE FAILED — not running the browser gates'); process.exit(1); }
if (has('preamble-only')){ console.log('[exertion_truth:node] PREAMBLE OK (' + preamble.checks.length + ' checks) — --preamble-only, skipping browser gates'); process.exit(0); }

// ============ PART 2: BROWSER GATES ============
const MIME = { '.html':'text/html','.js':'text/javascript','.json':'application/json','.glb':'model/gltf-binary',
  '.fbx':'application/octet-stream','.bin':'application/octet-stream','.png':'image/png','.jpg':'image/jpeg',
  '.jpeg':'image/jpeg','.webp':'image/webp','.mp3':'audio/mpeg','.wav':'audio/wav','.ogg':'audio/ogg',
  '.css':'text/css','.svg':'image/svg+xml','.gltf':'model/gltf+json' };
const REMOTE = has('remote');
// Local asset fallback: this harness runs from a SPARSE checkout (engine + tools + docs + src +
// assets/moves). The game boots only with its vendor scripts (assets/vendor/three.min.js first,
// CDN fallbacks are unreachable from the sandbox browser), its models, and the Rapier npm package.
// Files missing locally are served from a FULL checkout on disk (default: the coordinator's
// integration checkout at the same head, ~/workspace/bannon-upgrade). The ENGINE FILE always comes
// from this clone (it exists locally, so the fallback never shadows it). No network, no gh api.
const FALLBACK_ROOT = process.env.BANNON_ASSET_ROOT || '/home/hatch/workspace/bannon-upgrade';
const CACHE = path.join(os.tmpdir(), 'bannon_exertion_truth_cache');
let HEAD = null, REPO = null;
if (REMOTE){
  HEAD = execFileSync('git', ['-C', ROOT, 'rev-parse', 'HEAD']).toString().trim();
  const url = execFileSync('git', ['-C', ROOT, 'remote', 'get-url', 'origin']).toString().trim();
  REPO = url.replace(/^.*github\.com[:/]/, '').replace(/\.git$/, '');
  fs.mkdirSync(CACHE, { recursive: true });
}
const remoteStats = { hits: 0, miss: 0 };
function fetchRemote(rel){
  return new Promise(res => {
    const dst = path.join(CACHE, rel.replace(/[\/]/g, '__'));
    if (fs.existsSync(dst)) return res(dst);
    execFile('gh', ['api', '-H', 'Accept: application/vnd.github.raw', `repos/${REPO}/contents/${encodeURI(rel)}?ref=${HEAD}`],
      { encoding: 'buffer', maxBuffer: 200 * 1024 * 1024 }, (err, stdout) => {
        if (err || !stdout || !stdout.length){ remoteStats.miss++; return res(null); }
        try{ fs.mkdirSync(CACHE, { recursive:true }); fs.writeFileSync(dst, stdout); }catch(e){ return res(null); } remoteStats.hits++; res(dst);
      });
  });
}
function serve(port){
  const srv = http.createServer(async (req, res) => {
    let p = decodeURIComponent(req.url.split('?')[0]); if (p === '/') p = '/BANNON_v150.html';
    let f = path.join(ROOT, p);
    if (!f.startsWith(ROOT)){ res.writeHead(404); return res.end('no'); }
    if ((!fs.existsSync(f) || fs.statSync(f).isDirectory()) && fs.existsSync(FALLBACK_ROOT)){
      const fb = path.join(FALLBACK_ROOT, p);
      if (fb.startsWith(FALLBACK_ROOT) && fs.existsSync(fb) && !fs.statSync(fb).isDirectory()) f = fb;
    }
    if ((!fs.existsSync(f) || fs.statSync(f).isDirectory()) && REMOTE) f = await fetchRemote(p.replace(/^\//, ''));
    if (!f || !fs.existsSync(f) || fs.statSync(f).isDirectory()){ res.writeHead(404); return res.end('no'); }
    res.writeHead(200, { 'Content-Type': MIME[path.extname(p).toLowerCase()] || 'application/octet-stream',
                         'Access-Control-Allow-Origin':'*', 'Cache-Control':'no-cache' });
    fs.createReadStream(f).pipe(res);
  });
  return new Promise(r => srv.listen(port, () => r(srv)));
}

const OUTD = path.resolve(arg('out', path.join(ROOT, 'dist', 'playtest', 'exertion_truth')));
const EVERY = parseInt(arg('every', '60'), 10);
// mA/mV kg, stam = lifter stamina 0..1, mf = carried fatigue, vPoise/vStam = held man's poise/stamina
// drive: lift (G, W+J, then J to deliver) | instant (G, then execGrappleMove Stunner) | reposition (lift to carry, then execGrappleMove to a different carry)
const STUNNER = { name:'Core Stunner', pos:'STUNNER', mode:'front', from:'STANDING_FRONT', style:['striker'], deliver:'drop', power:86 };
const POWERBOMB_FIN = { name:"Executioner's Drop", pos:'CROSS_POWERBOMB', mode:'front', from:'STANDING_FRONT', style:['powerhouse'], deliver:'slam', power:92 };
// Lane B (Phases 2+3): strike/running moves. BIG_SWING is the gassed-botch fixture (loaded overhand,
// TL 0.69 at MF 0.55 -> L 1.53 -> stall in the windup, per the preamble sim). SPIN_KICK is the whiff
// fixture (spinning heel kick, spin 3.0, balance 0.60 — the gassed whiff wobbles to maxTeeter ~0.45
// and stumbles; the fresh one holds at ~0.24). GORE is the coordinator's verified-move test case:
// the AKI Spear/Gore clip (AKI_SPEAR_P1, kind 'strike'), thrown via startAttack while running.
const BIG_SWING = { name:'Overhand Bomb', cat:'STRIKE', limb:'RIGHT CROSS', traj:'OVERHAND', height:'HIGH', power:92, speed:70, _loaded:true };
const SPIN_KICK = { name:'Spinning Heel Kick', cat:'STRIKE', limb:'RIGHT KICK', traj:'SPINNING', height:'HIGH', power:85, speed:75 };
const GORE_MOVE = { name:'GORE', cat:'STRIKE', limb:'BODY', traj:'drive', height:'low', power:80, speed:80, from:'RUNNING' };
const SCEN = {
  lift_clean:    { mA:110, mV: 80, stam:1.0, mf:0.00, vPoise:30, vStam:1.0, drive:'lift', expectLift:'clean' },
  lift_struggle: { mA:100, mV:115, stam:1.0, mf:0.00, vPoise:30, vStam:1.0, drive:'lift', expectLift:'struggle' },
  // FIXTURE TUNING (Lane A, 2026-11-20): the original botch/crash fixtures did NOT fail at the
  // current model tuning — measured in batch 1, both resolved as 'struggle' (botch: maxL 0.92,
  // reached at 3.26 s; crash: maxL 0.774, maxTeeter 0.201). The model is fine; the fixtures were
  // not extreme enough to reach the failure thresholds. New numbers from the model math (see
  // lift_truth.cjs for the full note): botch L ~1.05 -> stall/collapse; crash L ~0.9 + max
  // resistance -> teeter grows past 1.0. Kept in sync with lift_truth.cjs.
  lift_botch:    { mA:100, mV:115, stam:0.4, mf:0.25, vPoise: 0, vStam:0.5, drive:'lift', expectLift:'botched', hold:true },
  lift_crash:    { mA:120, mV:118, stam:0.65, mf:0.12, vPoise:100, vStam:1.0, drive:'lift', expectLift:'crash', hold:true },
  carry1:        { mA:105, mV:112, stam:1.0, mf:0.00, vPoise:30, vStam:1.0, drive:'lift' },
  carry2:        { mA:105, mV:112, stam:null, mf:null, vPoise:30, vStam:1.0, drive:'lift', keepTank:true },
  instant_fresh: { mA:100, mV:100, stam:1.0, mf:0.00, vPoise:30, vStam:1.0, drive:'instant', move:STUNNER, every:40 },
  instant_gassed:{ mA:100, mV:100, stam:0.30, mf:0.45, vPoise:30, vStam:1.0, drive:'instant', move:STUNNER, every:40 },
  deliver_fresh: { mA:100, mV:100, stam:1.0, mf:0.00, vPoise:30, vStam:1.0, drive:'lift', every:40, deliverOnly:true },
  // deliver_gassed was stam 0.45 / mf 0.25 — the lift STALLED (maxL 1.079, batch 2), so no delivery
  // ever happened and the scenario tested nothing. The point is a gassed DELIVERY: the lifter must
  // be gassed enough to struggle the throw but fresh enough to complete the hoist (L ~0.87).
  deliver_gassed:{ mA:100, mV:100, stam:0.55, mf:0.15, vPoise:30, vStam:1.0, drive:'lift', every:40, deliverOnly:true },
  reposition:    { mA:105, mV:100, stam:1.0, mf:0.00, vPoise:30, vStam:1.0, drive:'reposition', move:POWERBOMB_FIN },
  // reposition_resisted was stam 0.45 / mf 0.25 — the LIFT stalled (maxL 1.242, batch 3), so no
  // carry existed and the reposition never happened (no rep at all). Re-tuned like deliver_gassed
  // (stam 0.55/mf 0.15) — but the lift STILL stalled in batch 4 (maxL 1.08) and batch 5 (maxL
  // 1.082, after mV 110 -> 100). Raised to stam 0.65/mf 0.10 (batch 6) — the lift got to L 0.999
  // but CRASHED (maxTeeter 1.011): the deciding factor is the victim's poise — a MAX-FIGHTING
  // victim (vPoise 100) resists so hard the lift either stalls (low stam) or loses balance
  // (higher stam). The lift is the bottleneck, not the reposition. vPoise drops to 60: the
  // victim still resists (a live, fighting opponent, not a limp one) but the lift can complete,
  // and the reposition is then contested. Expected: lift struggle (L ~0.9, teeter ~0.5), degraded
  // carry, reposition struggles or fails.
  reposition_resisted: { mA:100, mV:100, stam:0.65, mf:0.10, vPoise:60, vStam:1.0, drive:'reposition', move:POWERBOMB_FIN },
  // Lane B (Phases 2+3). strike = real key (K cross) at lockup range; strike_direct = startAttack
  // with a constructed move (the AI's entry point, same precedent as execGrappleMove for grapples);
  // run = hold D toward the victim for runSecs of GAME time (runT from _exertRunTot); runmove =
  // hold D until running + runCharge > 0.55, then real-key J (v93 intercept -> Running Clothesline);
  // gore = run-up, then direct startAttack(GORE) while running (Brick 54 clears the intercept for
  // direct calls, so the Gore plays as authored; the running profile still engages — see isRunningMove).
  // Fixture notes: strike_gassed at MF 0.50 (L ~0.92 on the cross -> grind at the rate floor);
  // strike_botch at MF 0.55 (L 1.53 -> stall); strike_whiff at MF 0.40 (L ~0.83 -> completes the
  // swing, wobbles in recovery); runmove/gore gassed at MF 0.30 (L ~0.86 -> grind, not stall —
  // MF 0.35 collapses the drive at progress 0.96, per the preamble sim).
  strike_fresh:  { mA:100, mV:100, stam:1.0, mf:0.00, vPoise:30, vStam:1.0, drive:'strike', key:'k', every:40 },
  strike_gassed: { mA:100, mV:100, stam:0.30, mf:0.50, vPoise:30, vStam:1.0, drive:'strike', key:'k', every:40 },
  strike_botch:  { mA:100, mV:100, stam:0.30, mf:0.55, vPoise:30, vStam:1.0, drive:'strike_direct', move:BIG_SWING, every:40 },
  strike_whiff_fresh: { mA:100, mV:100, stam:1.0, mf:0.00, vPoise:30, vStam:1.0, drive:'strike_direct', move:SPIN_KICK, vx:2.5, every:40 },
  strike_whiff:  { mA:100, mV:100, stam:0.40, mf:0.40, vPoise:30, vStam:1.0, drive:'strike_direct', move:SPIN_KICK, vx:2.5, every:40 },
  run_drain:     { mA:100, mV:100, stam:1.0, mf:0.00, vPoise:30, vStam:1.0, drive:'run', runSecs:1.2, ax:-2.2, vx:2.2, every:40 },
  run_gassed:    { mA:100, mV:100, stam:0.50, mf:0.50, vPoise:30, vStam:1.0, drive:'run', runSecs:1.0, ax:-2.2, vx:2.2, every:40 },
  runmove_fresh: { mA:100, mV:100, stam:1.0, mf:0.00, vPoise:30, vStam:1.0, drive:'runmove', ax:-2.2, every:40 },
  runmove_gassed:{ mA:100, mV:100, stam:0.55, mf:0.30, vPoise:30, vStam:1.0, drive:'runmove', ax:-2.2, every:40 },
  gore_fresh:    { mA:100, mV:100, stam:1.0, mf:0.00, vPoise:30, vStam:1.0, drive:'gore', ax:-2.2, every:40 },
  gore_gassed:   { mA:100, mV:100, stam:0.55, mf:0.30, vPoise:30, vStam:1.0, drive:'gore', ax:-2.2, every:40 },
  // Phase 4 — dives. The fixture climbs RING_CORNERS[0] and dives at an opponent placed far away
  // ((-2.5, -1.5), ~7 m) so a short dive clearly misses. The climb is the bottleneck for a flight
  // crash: a fighter gassed enough to botch the dive (MF ~0.45 at launch) cannot complete the
  // climb (stalls at 1.01 s in the model sim) — so dive_crash gases AFTER the climb (gasAtPerch)
  // and springboard_crash bypasses the climb entirely. The perch crash is the same shape, for a
  // second reason: a gassed fixture never lands at its stated stamina — the engine's stamina
  // rate gate (Brick 128) softens any downward assignment by 0.55x, so the 0.45 fixture landed
  // at 352 (stam 0.70), not 227 (batch 2: maxL 0.676, no crash). The idle regen (111/s — the
  // regen line is duplicated in the engine + a 1.85x accessor mult) erodes it further during
  // the perch, but the setter is the big softener. So perch_gassed also climbs FRESH and gases
  // AT the perch (mf 0.32/stam 0.38, written via _staminaRaw so it lands exactly —
  // sim crashes at 2.99 s, maxT 1.01, and still crashes at the regen-eroded stam 0.44). The
  // dive/springboard gates need no such fix: launchF/reachF/forceF come from MODEL.available(m)
  // (~1-MF), and MF is sticky — batch-1 mf0 matches the fixture exactly, so the regen cannot
  // soften a dive. Only the perch crash is TL-driven (stamina-dependent).
  dive_fresh:    { mA:100, mV:100, stam:1.0, mf:0.00, vPoise:30, vStam:1.0, drive:'dive', diveType:'MOONSAULT', every:40 },
  dive_gassed:   { mA:100, mV:100, stam:0.55, mf:0.15, vPoise:30, vStam:1.0, drive:'dive', diveType:'MOONSAULT', every:40 },
  dive_crash:    { mA:100, mV:100, stam:1.0, mf:0.00, vPoise:30, vStam:1.0, drive:'dive', diveType:'MOONSAULT', every:40, gasAtPerch:{ stam:0.30, mf:0.45 } },
  perch_fresh:   { mA:100, mV:100, stam:1.0, mf:0.00, vPoise:30, vStam:1.0, drive:'dive', holdPerch:true, every:40 },
  perch_gassed:  { mA:100, mV:100, stam:1.0, mf:0.00, vPoise:30, vStam:1.0, drive:'dive', holdPerch:true, every:40, gasAtPerch:{ stam:0.38, mf:0.32 } },
  springboard_fresh:  { mA:100, mV:100, stam:1.0, mf:0.00, vPoise:30, vStam:1.0, drive:'springboard', diveType:'CROSSBODY', every:40 },
  springboard_gassed: { mA:100, mV:100, stam:0.55, mf:0.15, vPoise:30, vStam:1.0, drive:'springboard', diveType:'CROSSBODY', every:40 },
  springboard_crash:  { mA:100, mV:100, stam:0.30, mf:0.45, vPoise:30, vStam:1.0, drive:'springboard', diveType:'MOONSAULT', every:40 },
  // ---- Lane E (Phase 7 + AI reads) ----
  // taunt_rest: MF 0.30, then a pure taunt — the plan default says the taunt RESTS the muscle
  // model (Q1 open). Expect the E7 taunt record with outcome 'rest' and dMF < -0.003.
  taunt_rest:    { mA:100, mV:100, stam:1.0, mf:0.30, vPoise:30, vStam:1.0, drive:'taunt', every:40 },
  // getup_fresh/gassed: same stamina (the v75 rest-need keys on stamina, so the difference is
  // the RISE rate, not the lie-down time). Fresh rises at Hill rate 1.0; MF 0.35 grinds at the
  // 0.30 floor — expect gassed getup t > fresh t x 1.3.
  getup_fresh:   { mA:100, mV:100, stam:1.0, mf:0.00, vPoise:30, vStam:1.0, drive:'getup', every:40 },
  getup_gassed:  { mA:100, mV:100, stam:1.0, mf:0.35, vPoise:30, vStam:1.0, drive:'getup', every:40 },
  // getup_collapse: MF 0.60 -> avail 0.40 -> getup L 1.375, past the 1.25 collapse line. Expect
  // a getup/collapse record (legs give past the knees) and a re-ragdoll after getup starts.
  getup_collapse:{ mA:100, mV:100, stam:0.30, mf:0.60, vPoise:30, vStam:1.0, drive:'getup', every:40 },
  // rebound_fresh/gassed: whipped into the ropes from x=-4 (room to run without touching the far
  // ropes). Expect gassed covers less ground (Hill-rate retraction) and the rebound costs (dMF>0).
  rebound_fresh: { mA:100, mV:100, stam:1.0, mf:0.00, vPoise:30, vStam:1.0, drive:'rebound', every:40 },
  rebound_gassed:{ mA:100, mV:100, stam:1.0, mf:0.35, vPoise:30, vStam:1.0, drive:'rebound', every:40 },
  // whip_cost: lockup, then the real ZONE button (mousedown — the same event the Tab key fires).
  // Expect an E7 whip record on the whipper with dMF > 0 and the victim rebounding.
  whip_cost:     { mA:100, mV:100, stam:1.0, mf:0.00, vPoise:30, vStam:1.0, drive:'whip', every:40 },
  // ai_probe: direct decision probes (no game time) — move-choice weighting, pacing/pressing via
  // aiTimer decay, rest-taunt. Runs in one evaluate; see the drive branch for the sub-probes.
  ai_probe:      { mA:100, mV:100, stam:1.0, mf:0.00, vPoise:30, vStam:1.0, drive:'ai_probe' },
  // ai_instant_fresh/gassed: the AI fighter (fighters[1], subject:1) fires the same Stunner fresh
  // vs gassed — the gassed AI must botch more via the existing ladder (same shape as b, AI attacker).
  ai_instant_fresh: { mA:100, mV:100, stam:1.0, mf:0.00, vPoise:30, vStam:1.0, drive:'ai_instant', move:STUNNER, every:40, subject:1 },
  ai_instant_gassed:{ mA:100, mV:100, stam:0.30, mf:0.45, vPoise:30, vStam:1.0, drive:'ai_instant', move:STUNNER, every:40, subject:1 },
  // ai_rest_taunt: the LIVE rest-taunt (e8's visual twin) — a gassed AI (fighters[1], stood in
  // as the AI for the capture, restored after) at distance from the player, aiTimer 0: the
  // updateAI wrapper fires a real rest-taunt on live frames. Frames + strip prove the AI visibly
  // catches its breath; the taunt record (outcome 'rest', MF falling) is the gate. Run with
  // --full: at 8 apart the midpoint clip would crop the taunting AI out of frame.
  ai_rest_taunt: { mA:100, mV:100, stam:1.0, mf:0.60, vPoise:30, vStam:1.0, drive:'ai_rest', every:40, subject:1 },
};
const ONLY = (arg('only', Object.keys(SCEN).join(','))).split(',');
const Gx = (page, expr) => page.evaluate(e => { try{ return new Function('return (' + e + ')')(); }catch(err){ return { __err:String(err).slice(0,160) }; } }, expr).catch(e => ({ __err:String(e).slice(0,160) }));
const key = (page, k, down) => page.evaluate(([k, d]) => window.dispatchEvent(new KeyboardEvent(d ? 'keydown' : 'keyup', { key:k, bubbles:true })), [k, down]);
const tap = async (page, k, ms) => { await key(page, k, true); await sleep(ms || 60); await key(page, k, false); };

(async () => {
  fs.mkdirSync(OUTD, { recursive:true });
  if (!chromium){ console.log('[exertion_truth] FATAL: playwright not found — set NODE_PATH to a node_modules with playwright (e.g. ~/workspace/.pw-tmp/node_modules) or PW_MODULE'); process.exit(2); }
  const port = 9300 + Math.floor(Math.random() * 400);
  const srv = await serve(port);
  const chromeDefault = '/home/hatch/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome';
  const chromePath = arg('chrome', fs.existsSync(chromeDefault) ? chromeDefault : '/opt/pw-browsers/chromium-1194/chrome-linux/chrome');
  const browser = await chromium.launch({ executablePath: chromePath,
    args:['--use-gl=angle','--use-angle=swiftshader','--enable-unsafe-swiftshader','--no-sandbox','--no-proxy-server','--proxy-bypass-list=<-loopback>'] });
  // Gate runs don't need pixels: a 480x270 viewport quarters SwiftShader's raster cost and the
  // game runs measurably faster (frames are the bottleneck at ~0.1 fps under load). Visual runs
  // keep the full 960x540.
  const VW = has('no-shots') ? 480 : 960, VH = has('no-shots') ? 270 : 540;
  const page = await browser.newPage({ viewport:{ width:VW, height:VH } });
  // 120 s default timeout (was 30): under post-restart contention the renderer gets ~3-7% CPU, so
  // a single script block can hold the main thread for >30 s of wall time and a default-timeout
  // evaluate NEVER lands — the boot gates cannot observe 'menu' even after it is set (probe 3,
  // 2026-11-20: 39 s of renderer CPU, menu gate unobserved for 18 min). NOTE: page.evaluate in
  // this Playwright version takes (fn, arg) ONLY — a 3rd {timeout} arg throws "Too many arguments"
  // (probe 5, 2026-11-20); setDefaultTimeout is the only knob. Do not re-add a 3rd arg.
  page.setDefaultTimeout(120000);
  const errors = []; page.on('pageerror', e => errors.push(String(e.message).split('\n')[0].slice(0,160)));
  // Rapier from the local npm package (same as harness_lib.cjs BANNON_RAPIER_LOCAL=1): the sandboxed
  // browser has no internet, so the engine's esm.sh import can never resolve. The local package is
  // the same version the game loads (0.14.0). Served from this clone's node_modules if present, else
  // the fallback root's.
  const rapierDir = fs.existsSync(path.join(ROOT, 'node_modules/@dimforge/rapier3d-compat/rapier.es.js'))
    ? path.join(ROOT, 'node_modules/@dimforge/rapier3d-compat') : path.join(FALLBACK_ROOT, 'node_modules/@dimforge/rapier3d-compat');
  const rapierEs = path.join(rapierDir, 'rapier.es.js'), rapierWasm = path.join(rapierDir, 'rapier_wasm3d_bg.wasm');
  if (fs.existsSync(rapierEs) && fs.existsSync(rapierWasm)){
    await page.route('https://esm.sh/@dimforge/rapier3d-compat@0.14.0', async (route) => {
      await route.fulfill({ contentType: 'text/javascript', body: fs.readFileSync(rapierEs) });
    });
    await page.route('**/rapier_wasm3d_bg.wasm', async (route) => {
      await route.fulfill({ contentType: 'application/wasm', body: fs.readFileSync(rapierWasm) });
    });
  }
  // THE GAME FETCHES ITS OWN ASSETS FROM GITHUB: models, move clips and the move library are loaded
  // from https://raw.githubusercontent.com/mhvnsnt/Bannon/main/ (MODEL_CDN_BASE default, 38 refs in the
  // engine). The sandbox browser has no internet, so those fetches HANG (TCP timeout, minutes each)
  // and the loader never finishes. Intercept them and serve the same files from disk (this clone,
  // else the fallback root). Also fail-fast-abort the AI/backend CDNs so nothing else can hang.
  const GH_PREFIX = 'https://raw.githubusercontent.com/mhvnsnt/Bannon/main/';
  const reqLog = process.env.EXERT_LOG_REQUESTS ? fs.createWriteStream(process.env.EXERT_LOG_REQUESTS, { flags:'a' }) : null;
  const resolveLocal = (rel) => {
    const a = path.join(ROOT, rel);
    if (a.startsWith(ROOT) && fs.existsSync(a) && !fs.statSync(a).isDirectory()) return a;
    const b = path.join(FALLBACK_ROOT, rel);
    if (b.startsWith(FALLBACK_ROOT) && fs.existsSync(b) && !fs.statSync(b).isDirectory()) return b;
    return null;
  };
  await page.route('https://raw.githubusercontent.com/mhvnsnt/Bannon/main/**', async (route) => {
    const rel = decodeURIComponent(route.request().url().slice(GH_PREFIX.length)).split('?')[0];
    const f = resolveLocal(rel);
    if (reqLog) reqLog.write((f ? 'HIT ' : 'MISS ') + rel + '\n');
    if (!f){ await route.abort('failed'); return; }
    await route.fulfill({ contentType: MIME[path.extname(rel).toLowerCase()] || 'application/octet-stream',
                          body: fs.readFileSync(f) });
  });
  for (const pat of ['https://cdn.jsdelivr.net/**', 'https://unpkg.com/**', 'https://cdnjs.cloudflare.com/**',
                     'https://generativelanguage.googleapis.com/**', 'https://api.anthropic.com/**',
                     'https://openrouter.ai/**', 'https://*.supabase.co/**', 'https://*.railway.app/**',
                     'https://storage.googleapis.com/**', 'https://models.readyplayer.me/**']){
    await page.route(pat, async (route) => { await route.abort('failed'); });
  }
  // Screenshots go through CDP: page.screenshot stalls on "waiting for fonts to load..." under CPU
  // load (coordinator note 2026-11-19). Falls back to page.screenshot if CDP fails.
  let CDP = null;
  try{ CDP = await page.context().newCDPSession(page); }catch(e){}
  const shot = async (fp, clip) => {
    if (CDP){
      try{
        const { data } = await Promise.race([
          CDP.send('Page.captureScreenshot', { format:'png', ...(clip ? { clip:{ x:clip.x, y:clip.y, width:clip.width, height:clip.height, scale:1 } } : {}) }),
          new Promise((_, rej) => setTimeout(() => rej(new Error('cdp timeout')), 30000)),
        ]);
        fs.writeFileSync(fp, Buffer.from(data, 'base64')); return true;
      }catch(e){}
    }
    try{ await page.screenshot({ path:fp, timeout:8000, ...(clip ? { clip } : {}) }); return true; }catch(e){ return false; }
  };
  const consoleExert = []; page.on('console', m => { const t = m.text(); if (/EXERT|LIFTPHYS|BOTCH|exert/i.test(t)) consoleExert.push(t.slice(0,200)); });
  const report = { when:new Date().toISOString(), head:HEAD, preamble, scenarios:{}, gates:{}, errors };
  const waitFor = async (pred, ms) => { const end = Date.now() + ms; while (Date.now() < end){ try{ if (await pred()) return true; }catch(e){} await sleep(250); } return false; };
  const readState = () => Gx(page, '(function(){var a=fighters[0],v=fighters[1],L=window.BANNON_LIFTPHYS,E=window.BANNON_EXERT,E7=window.BANNON_EXERT7,s=a._liftSim,e=a._exertEffort,st=E?E.state(a):null;return {gs:a.grappleStage,g:!!a.grappling,state:a.state,rag:!!a.ragdoll,vrag:!!v.ragdoll,stam:Math.round(a.stamina),hp:Math.round(a.hp||0),vhp:Math.round(v.hp||0),mf:st?st.MF:0,running:!!a.running,runCharge:+(a.runCharge||0).toFixed(2),climbT:+(a.climbT||a.ropeClimbT||0).toFixed(3),airLift:+(a.airLift||0).toFixed(3),airT:+(a.airT||0).toFixed(3),spin:+(a.spin||0).toFixed(3),diveType:a.diveType||null,x:+a.x.toFixed(2),z:+a.z.toFixed(2),vx:+v.x.toFixed(2),vz:+v.z.toFixed(2),clip:a.attackData?(a.attackData.clip||null):null,runT:st&&st.run?st.run.t:null,runDist:st&&st.run?st.run.dist:null,runSpd:st&&st.run?st.run.speed:null,sim:s?{h:+s.h.toFixed(3),L:+s.L.toFixed(3),teeter:+s.teeter.toFixed(3),reached:!!s.reached}:null,eff:e?{kind:e.kind,progress:+e.progress.toFixed(3),L:+e.L.toFixed(3),teeter:+e.teeter.toFixed(3),outcome:E.model.NAMES[e.outcome],reachF:e.reachF||null,rotF:e.rotF||null,landing:e.landing||null}:null,nlog:L.log.length,nelog:E?E.log.length:0,nrep:E?E.reps.length:0,e7n:E7?E7.log.length:0,e7:E7?{getup:!!a._e7getup,taunt:!!a._tauntPlay,rebound:!!a._e7rebound,gs2:a.getupStage,rebT:+(a.reboundT||0).toFixed(2)}:null,taunt1:!!v._tauntPlay}})()');
  // Robust key drive under load: the game's frames can be seconds apart (starved rAF), so a 60 ms
  // tap can fall entirely between frames and never be seen. Hold the key for ~1.5 s and retry until
  // the expected state appears. (Observed 2026-11-20: a 60 ms W+J hoist was missed outright —
  // lift_clean logged an empty lift log with only the tie-up effort.)
  const holdTap = async (k, ms) => { await key(page, k, true); await sleep(ms || 1500); await key(page, k, false); };
  const hoist = async () => {
    await key(page, 'w', true);
    try{
      // One J press advances stage 1 -> 2 and the sim engages on the next update. A second J at
      // stage 2 with _liftMinT expired would DELIVER early — so never re-press blind: re-press
      // only when a fresh read proves the fighter is still in the lockup (stage 1), i.e. the
      // first J genuinely missed (or has not been processed yet — the _liftMinT gate blocks a
      // double-press at stage 2 while the hoist is fresh). Otherwise keep waiting for the sim
      // to be observed (each Gx can take 30 s under load).
      let lastPress = 0;
      const end = Date.now() + 240000;
      while (Date.now() < end){
        const s = await readState();
        if (s && !s.__err){
          if (s.sim) return true;
          if (s.gs === 1 && Date.now() - lastPress > 10000){ await holdTap('j', 1500); lastPress = Date.now(); continue; }
        }
        await sleep(2000);
      }
      return false;
    } finally { await key(page, 'w', false); }
  };
  const deliverTap = async (nePre) => {
    // NEVER re-press blind: a second J after the first one delivered fires a JAB (grappling is
    // false by then), which yanks the fighter out of 'deliver' mid-throw — the effort ends
    // 'interrupted', _releaseSlam never fires, hpDelta 0. Observed 2026-11-20 (batch 1):
    // lift_crash + carry2 both 'interrupted' (t 0.042 / 0.567) with zero damage, because the
    // 60 s poll budget covered only 2-3 Gx samples under load and the retry fired into the
    // unknown. So: one press, a long observe window, and a retry ONLY when a fresh read PROVES
    // the fighter is still holding (grappling, stage 2/3) — i.e. the J genuinely did not land.
    for (let tries = 0; tries < 3; tries++){
      await holdTap('j', 1200);
      if (await waitFor(async () => { const s = await readState(); return !!(s && !s.__err && (s.state === 'deliver' || s.nelog > nePre || !s.g)); }, 180000)) return true;
      const s = await readState();
      if (!(s && !s.__err && s.g && (s.gs === 2 || s.gs === 3))) return false;
    }
    return false;
  };
  try{
    await page.goto(`http://127.0.0.1:${port}/BANNON_v150.html`, { waitUntil:'commit', timeout:120000 });
    // Boot gates with progress logging: under heavy CPU load the parse+load can take minutes, and a
    // wedged renderer makes each Gx cost its full 30s default timeout — so log each gate as it
    // resolves and FAIL FAST past a gate that never resolves instead of grinding through the rest.
    // 1200 s: post-restart contention (2026-11-20, 30+ Chromiums on the box) starved the parse
    // so badly the menu gate failed twice at 600 s. The parse completes eventually — give it time.
    report.menu = await waitFor(async () => (await Gx(page, 'typeof gameState!=="undefined"?gameState:null')) === 'menu', 1200000);
    console.log('[exertion_truth] boot menu=' + report.menu);
    // READINESS: the menu flag can read true while the last script blocks are still parsing
    // (gameState is 'menu' from an early script), and startFight then throws on uninitialized
    // state (observed 2026-11-20: "Cannot read properties of undefined (reading 'add')").
    // BANNON_EXERT is assigned by the LAST brick in the file, so its presence means every
    // inline script has executed. Never startFight before it. Measured 2026-11-20 under load:
    // LIFTPHYS live ~153 s after goto, EXERT live ~343 s — the wait must clear that + poll
    // latency (each Gx can queue ~30-50 s behind the busy main thread), hence 900 s.
    // 1500 s (was 900): same contention as the menu gate — the last brick (EXERT) is at the end
    // of a 65k-line file and the parse crawls when the box is saturated.
    // Lane E: BANNON_EXERT7 is the LAST brick now, so its armed flag means every inline script
    // has executed AND the exertion stack (LIFTPHYS + EXERT + EXERT7) is hooked up.
    report.ready = await waitFor(async () => (await Gx(page, '!!(window.BANNON_LIFTPHYS&&window.BANNON_EXERT&&window.BANNON_EXERT7&&window.BANNON_EXERT7.armed)')) === true, 1500000);
    console.log('[exertion_truth] boot ready=' + report.ready);
    report.liftphys = await Gx(page, '!!(window.BANNON_LIFTPHYS&&window.BANNON_LIFTPHYS.enabled)');
    report.exert = await Gx(page, '!!(window.BANNON_EXERT&&window.BANNON_EXERT.enabled)');
    report.exert7 = await Gx(page, '!!(window.BANNON_EXERT7&&window.BANNON_EXERT7.armed)');
    console.log('[exertion_truth] boot liftphys=' + report.liftphys + ' exert=' + report.exert + ' exert7=' + report.exert7);
    if (report.menu){
      await sleep(2000);
      report.start = 'not attempted';
      for (let attempt = 0; attempt < 3 && report.start !== 'ok'; attempt++){
        if (attempt > 0) await sleep(5000);
        report.start = await page.evaluate(() => { window.MATCH_SETUP = { p1Name:'STICK_UP', p2Name:'GOLEM', p1Control:'YOU', p2Control:'YOU' }; try{ new Function('return startFight')()(); return 'ok'; }catch(e){ return String(e).slice(0,160); } });
      }
    } else report.start = 'skipped (no menu)';
    console.log('[exertion_truth] boot start=' + report.start);
    report.fight = report.menu ? await waitFor(async () => (await Gx(page, 'typeof gameState!=="undefined"?gameState:null')) === 'fight', 300000) : false;
    console.log('[exertion_truth] boot fight=' + report.fight);
    if (report.fight){
      // SKIP THE WALKOUT (Lane A, 2026-11-20): the entrance walkout (BANNON_WALKOUT, driven by
      // BANNON_ENTRANCE_SEQ) walks both fighters to their homeSpots (+/-1.5) on GAME time — at the
      // sandbox's ~0.5% game speed that takes tens of minutes of wall time, and every frame it
      // drags the fighters away from the fixture's resetForRound(+/-0.42), so the grab (range 1.6)
      // can never connect and a connected tie-up breaks ~2 frames later (measured: lift_clean
      // logged an empty lift log + a 0.044 s tie-up, twice, and the probe watched the fighters sit
      // at +/-1.5 with the grab missing). Skip it the way the phase module's breakout() does:
      // WALKOUT.skip() releases both men to their homeSpots and __SEQ_SKIP_ALL breaks the
      // director's loop. Afterwards nothing moves the 'YOU' fighters and the fixture sticks.
      await Gx(page, '(function(){ try{ window.__SEQ_SKIP_ALL = true; }catch(e){} try{ if (window.BANNON_WALKOUT && window.BANNON_WALKOUT.skip) window.BANNON_WALKOUT.skip(); }catch(e){} return true; })()');
      report.walkout = await waitFor(async () => (await Gx(page, '!(window.BANNON_WALKOUT && window.BANNON_WALKOUT.active && window.BANNON_WALKOUT.active()) && !fighters[0]._entering && !fighters[1]._entering')) === true, 60000);
      console.log('[exertion_truth] boot walkout skipped=' + report.walkout);
      await sleep(4000);
      report.bell = false;
      for (let i = 0; i < 40 && report.bell !== true; i++){
        report.bell = await Gx(page, '(function(){ var P = window.BANNON_PHASE; if (!P) return "no BANNON_PHASE"; if (!P.officialMatch()) P.ringBell(); return P.officialMatch(); })()');
        if (report.bell !== true) await sleep(500);
      }
    } else report.bell = 'skipped (no fight)';
    console.log('[exertion_truth] boot bell=' + report.bell);
    // DELIVERY-PROBE instrumentation (2026-11-20): batch 2 saw 3 deliveries end 'interrupted'
    // (state 'deliver' -> 'idle' after ~2 frames, hpDelta 0) and the cause was unknown — the
    // standalone probe (~/workspace/deliver_probe.cjs) could not reproduce it (4/4 clean
    // deliveries, grappleDeliver called exactly once each). The same instrument block is wired
    // in here so a rerun interruption carries its own call trace: every grappleDeliver /
    // playerAttack / _releaseSlam call with the attacker's state before and after. Read per
    // scenario as probeLog (sliced by npl0, like n0/ne0). The wraps are pure logging — they
    // call through to the originals and never change behaviour.
    await page.evaluate(() => {
      window.__probeLog = [];
      const stamp = () => Math.round(performance.now());
      const snap = (f) => { try{ return { state:f.state, gs:f.grappleStage, g:!!f.grappling, st:+(f.stateTime||0).toFixed(3), sp:!!f._slamPending, slam:!!f._slam, gt:!!f.grabTarget, gb: f.grabTarget ? (f.grabTarget.grabbedBy===f) : null, eff: f._exertEffort ? f._exertEffort.kind + ':t' + f._exertEffort.t.toFixed(3) + ':p' + f._exertEffort.progress.toFixed(2) : null, stuck:+(f._stuckT||0).toFixed(3), ct:+(f.climbT||f.ropeClimbT||0).toFixed(2), al:+(f.airLift||0).toFixed(2), at:+(f.airT||0).toFixed(2), dt:f.diveType||null }; }catch(e){ return {err:String(e)}; } };
      const _gd = Fighter.prototype.grappleDeliver;
      Fighter.prototype.grappleDeliver = function(type, aim){ window.__probeLog.push({ at:stamp(), call:'grappleDeliver', type, before:snap(this) }); const r = _gd.apply(this, arguments); window.__probeLog.push({ at:stamp(), call:'grappleDeliver:ret', type, after:snap(this) }); return r; };
      const _pa = window.playerAttack;
      window.playerAttack = function(kind){ const f = (typeof fighters!=='undefined' && fighters[0]) || null; window.__probeLog.push({ at:stamp(), call:'playerAttack', kind, before: f ? snap(f) : null }); const r = _pa.apply(this, arguments); window.__probeLog.push({ at:stamp(), call:'playerAttack:ret', kind, after: f ? snap(f) : null }); return r; };
      const _rs = Fighter.prototype._releaseSlam;
      Fighter.prototype._releaseSlam = function(){ window.__probeLog.push({ at:stamp(), call:'_releaseSlam', before:snap(this) }); const r = _rs.apply(this, arguments); window.__probeLog.push({ at:stamp(), call:'_releaseSlam:ret', after:snap(this) }); return r; };
      const _scl = Fighter.prototype.startClimb;
      Fighter.prototype.startClimb = function(corner, target){ window.__probeLog.push({ at:stamp(), call:'startClimb', target, before:snap(this) }); const r = _scl.apply(this, arguments); window.__probeLog.push({ at:stamp(), call:'startClimb:ret', target, after:snap(this), r }); return r; };
      const _sdv = Fighter.prototype.startDive;
      Fighter.prototype.startDive = function(type, sb){ window.__probeLog.push({ at:stamp(), call:'startDive', type, sb, before:snap(this) }); const r = _sdv.apply(this, arguments); window.__probeLog.push({ at:stamp(), call:'startDive:ret', type, sb, after:snap(this) }); return r; };
      const _di2 = Fighter.prototype.diveImpact;
      Fighter.prototype.diveImpact = function(opp){ window.__probeLog.push({ at:stamp(), call:'diveImpact', before:snap(this) }); const r = _di2.apply(this, arguments); window.__probeLog.push({ at:stamp(), call:'diveImpact:ret', after:snap(this) }); return r; };
      const _dc2 = Fighter.prototype.diveCrash;
      Fighter.prototype.diveCrash = function(){ window.__probeLog.push({ at:stamp(), call:'diveCrash', before:snap(this) }); const r = _dc2.apply(this, arguments); window.__probeLog.push({ at:stamp(), call:'diveCrash:ret', after:snap(this) }); return r; };
      const _le = window.__logErr;
      window.__logErr = function(tag, e){ try{ window.__probeLog.push({ at:stamp(), call:'__logErr', tag, msg:String(e && e.message || e).slice(0,200) }); }catch(_){} if (_le) return _le.apply(this, arguments); };
    });
    report.who = await Gx(page, 'fighters.map(f=>({name:f.specName||(f.opts&&f.opts.name), str:window.BANNON_LIFTPHYS.body.strengthOf(f), massNative:Math.round(window.BANNON_LIFTPHYS.body.massOf(f)), maxStamina:f.maxStamina}))');
    for (const id of ONLY){
      const S = SCEN[id]; if (!S) continue;
      const every = S.every || EVERY;
      const fx = await page.evaluate(([S]) => {
        const F = new Function('return fighters')(); const a = F[0], v = F[1];
        // Lane E: subject/victim by index — ai_instant drives fighters[1] as the attacker
        // (subject:1), so the stamina/MF fixture and the poise pin follow the SUBJECT, not F[0].
        const subj = F[S.subject||0], vic = F[1-(S.subject||0)];
        // belt and braces: no walkout may be dragging the fighters while this scenario runs
        // (see the boot skip above — the walkout is what broke the first gate runs).
        try{ window.__SEQ_SKIP_ALL = true; if (window.BANNON_WALKOUT && window.BANNON_WALKOUT.skip) window.BANNON_WALKOUT.skip(); }catch(e){}
        try{
          const tank = subj.stamina; a.resetForRound(-0.42); v.resetForRound(0.42); if (S.keepTank) subj.stamina = tank; a.grappling = v.grappling = false; a.grappleStage = v.grappleStage = 0;
          a.grabTarget = v.grabTarget = null; a.grabbedBy = v.grabbedBy = null; a._liftSim = v._liftSim = null;
          a._exertEffort = v._exertEffort = null; a._exertReposition = v._exertReposition = null; a._exertMove = v._exertMove = null;
          a._carryQuality = v._carryQuality = null; a._lastLiftOutcome = v._lastLiftOutcome = null;
          // Lane B: position overrides (run scenarios need open ring; whiff scenarios need the
          // victim out of reach) + run-totals reset (the run-up is per-scenario, not per-match).
          if (S.ax != null){ a.x = S.ax; a.z = 0; }
          if (S.vx != null){ v.x = S.vx; v.z = 0; }
          a._exertRunTot = v._exertRunTot = null; a._exertRunPX = v._exertRunPX = null; a._exertRunPZ = v._exertRunPZ = null;
          a._exertRunStumbleAt = v._exertRunStumbleAt = null;
          a._diveReachF = v._diveReachF = null; a._diveRotF = v._diveRotF = null;
          a._exertPerchEnd = v._exertPerchEnd = null; a._exertDiveEnd = v._exertDiveEnd = null;
          // Lane E: clear the Phase 7 trackers — a stale _e7collapsedDown from an earlier
          // scenario would suppress the collapse in getup_collapse, and a stale _tauntPlay
          // would rest a fighter who never taunted.
          for (const f of [a, v]){ f._e7getup = null; f._e7taunt = null; f._e7rebound = null; f._e7collapsedDown = false;
            f._e7wasGrappling = false; f._e7wasGrabTarget = null; f._tauntPlay = null; f._tauntT = 0; f._e7tauntCD = 0; f.reboundT = 0; }
        }catch(e){}
        // dive fixtures: the opponent stands far away ((-2.5, -1.5), ~7 m from the launch corner)
        // so a short dive clearly misses; the climb lerps the attacker to the corner, so the
        // attacker's start spot does not matter.
        if (S.drive === 'dive' || S.drive === 'springboard'){ v.x = -2.5; v.z = -1.5; }
        a.strikeMass = function(){ return S.mA/88; }; v.strikeMass = function(){ return S.mV/88; };
        const LP = window.BANNON_LIFTPHYS, EX = window.BANNON_EXERT, E7 = window.BANNON_EXERT7;
        if (S.stam != null) subj.stamina = S.stam * (subj.maxStamina||440);
        if (S.mf != null){ const m = LP.body.exertOf(subj); m.MF = S.mf; m.MA = 0; m.MR = 1 - S.mf; }
        window.__LT_PIN = { v:vic, poise:S.vPoise, stam:S.vStam * (vic.maxStamina||440) };
        if (!window.__LT_PINLOOP){ window.__LT_PINLOOP = true; (function pin(){ requestAnimationFrame(pin); const P = window.__LT_PIN; if (!P) return;
          P.v.poise = P.poise; P.v.stamina = P.stam; })(); }
        return { lifter:subj.specName, held:vic.specName, str:LP.body.strengthOf(subj), mA:LP.body.massOf(a), mV:LP.body.massOf(v),
          stam:Math.round(subj.stamina), MF:LP.body.exertOf(subj).MF, vhp:Math.round(vic.hp||0), ahp:Math.round(subj.hp||0), n0:LP.log.length, ne0:EX?EX.log.length:0, nr0:EX?EX.reps.length:0, npl0:window.__probeLog?window.__probeLog.length:0,
          e70:E7?E7.log.length:0, nap0:E7?E7.aiPicks.length:0, nrt0:E7?E7.restTaunts.length:0 };
      }, [S]);
      await sleep(1500);
      // lockup with a real key — only the drives that start from a hold need it (lift/instant/
      // reposition/whip). Strike/run drives start from open space; dive drives climb, they never
      // lock up; the Phase 7 drives (taunt/getup/rebound/ai_probe) start from idle and a G here
      // would only interfere.
      let lock = null;
      if (['lift','instant','reposition','whip'].indexOf(S.drive) >= 0){
        for (let tries = 0; tries < 3 && !(lock && lock.g && lock.gs === 1); tries++){
          await holdTap('g', 500);
          const end = Date.now() + 6000;
          while (Date.now() < end){ lock = await Gx(page, '({gs:fighters[0].grappleStage, g:!!fighters[0].grappling, st:fighters[0].state, t:+fighters[0].stateTime.toFixed(2)})'); if (lock && lock.g && lock.gs === 1 && lock.t > 0.25) break; await sleep(200); }
        }
      }
      // hpDelta measures the VICTIM (the non-subject) — for ai_instant the victim is fighters[0].
      const vicIdx = 1 - (S.subject||0);
      const hpBefore = await Gx(page, `Math.round(fighters[${vicIdx}].hp||0)`);
      const ahpBefore = await Gx(page, `Math.round(fighters[${S.subject||0}].hp||0)`);
      const frames = [], series = [];
      const NO_SHOTS = has('no-shots');
      // Wall-budget capture (Lane A, 2026-11-20): the game runs at ~0.5% real-time speed in the
      // sandbox under load (measured: 0.22 s of game time per 40 s wall), so a 1 s lift needs
      // ~3 min of wall time. A fixed frame count with 2 s sleeps (~60-180 s) does not cover a
      // lift — the capture must run until the state-based done() fires or a WALL budget expires.
      // Budgets below are per phase; done() still cuts each phase short as soon as the game
      // gets there, so a fast box finishes fast.
      const capture = async (maxFrames, done, budgetMs) => {
        let k = 0;
        const end = Date.now() + (budgetMs || 300000);
        while (k < maxFrames && Date.now() < end){
          const st = await readState();
          series.push(Object.assign({ ms:k * (NO_SHOTS ? 2000 : every) }, st));
          if (!NO_SHOTS){
            const fp = path.join(OUTD, `${id}_f${String(k).padStart(2,'0')}.png`);
            const clip = await page.evaluate(([W, H, drive, onP2]) => { try{
              const F = new Function('return fighters')(), cam = new Function('return camera')();
              // dive/springboard visuals frame the DIVER, not the midpoint: the fighters are metres
              // apart (perch corner vs far opponent), so a midpoint clip shows empty ring-centre
              // and the perched wrestler is out of frame entirely (visual_perch run, 2026-11-20).
              // ai_rest_taunt: the showboating AI is fighters[1] — frame HIM, not the midpoint
              // (at 8 apart the midpoint clip crops him out and a full frame leaves him a dot).
              const isDive = (drive === 'dive' || drive === 'springboard');
              const cxF = onP2 ? F[1] : (isDive ? F[0] : null);
              const mx = cxF ? cxF.x : (F[0].x + F[1].x)/2, mz = cxF ? cxF.z : (F[0].z + F[1].z)/2;
              const p0 = new THREE.Vector3(mx, 1.0, mz).project(cam), p1 = new THREE.Vector3(mx, 2.3, mz).project(cam);
              const cx = (p0.x + 1)/2*W, cy = (1 - p0.y)/2*H, half = Math.max(90, Math.abs(p1.y - p0.y)/2*H*1.0);
              let w = Math.round(half*2*1.35), h = Math.round(half*2);
              let x = Math.round(cx - w/2), y = Math.round(cy - h/2);
              x = Math.max(0, Math.min(W - w, x)); y = Math.max(0, Math.min(H - h, y));
              return (w > 40 && h > 40) ? { x, y, width:Math.min(w, W), height:Math.min(h, H) } : null; }catch(e){ return null; } }, [VW, VH, S.drive, id === 'ai_rest_taunt' ? 1 : 0]);
            try{ if (await shot(fp, (!has('full') && clip) ? clip : null)) frames.push(fp); }catch(e){}
          }
          k++;
          if (done && done(st, k)) break;
          await sleep(NO_SHOTS ? 2000 : every);
        }
      };
      // Lane B drives. The tail pattern (3 samples past the effort's end) is the lift capture's:
      // a whiff-stumble fires in the same update frame as the effort's end, and the capture must
      // still be sampling to see state 'stumble'. Budgets are 600 s — a gassed strike grinds for
      // ~1.1 s of game time and the game can run as slow as ~0.2% under load (same as instant_gassed).
      const tailDone = (st, k) => {
        if (st.nelog > fx.ne0 && !st.eff){
          if (series.__tail == null) series.__tail = k + 3;
          return k >= series.__tail;
        }
        return false;
      };
      if (S.drive === 'strike'){
        await holdTap(S.key || 'k', 1200);
        await capture(200, tailDone, 600000);
        await sleep(800);
      } else if (S.drive === 'strike_direct'){
        const fired = await page.evaluate((mv) => { try{ const f = new Function('return fighters')()[0]; return f.startAttack(mv); }catch(e){ return String(e).slice(0,160); } }, S.move);
        report.scenarios[id] = Object.assign(report.scenarios[id] || {}, { fired });
        await capture(200, tailDone, 600000);
        await sleep(800);
      } else if (S.drive === 'run'){
        // hold D toward the victim; the capture ends when runT (GAME seconds of running, from
        // _exertRunTot) reaches the target — wall time is load-dependent, game time is not.
        await key(page, 'd', true);
        try{ await capture(400, (st) => st.runT != null && st.runT >= (S.runSecs || 1.2), 600000); }
        finally { await key(page, 'd', false); }
        await sleep(800);
      } else if (S.drive === 'runmove'){
        // hold D until a genuine sprint (running + runCharge > 0.55 — the Brick 54 intent gate)
        // AND in range (|x - vx| < 1.1), then real-key J: the v93 intercept swaps in the running
        // move. Keep D held through the tap — playerAttack reads the run state at press time.
        // The range condition is what makes the run-up REAL: at the default ±0.42 fixture the
        // attacker was already in range after 0.13 s (runT 0.13, mf0 0.002 — batch 5). The ax -2.2
        // fixture does NOT stick — the homeSpot drag pulls the attacker back to ~-1.54 before the
        // run starts (batch 5b series: first attack sample x -1.05 after runDist 0.49) — so the
        // range is what sets the run-up length: < 1.1 from -1.54 is ~0.86 m / ~0.32 s (mf0 ~0.005),
        // and from -2.2 (if the drag ever doesn't fire) it is longer, never shorter.
        await key(page, 'd', true);
        try{
          const okRun = await waitFor(async () => { const s = await readState(); return !!(s && !s.__err && s.running && (s.runCharge||0) > 0.55 && Math.abs(s.x - s.vx) < 1.1); }, 300000);
          report.scenarios[id] = Object.assign(report.scenarios[id] || {}, { runReady: okRun });
          await holdTap('j', 1200);
        } finally { await key(page, 'd', false); }
        await capture(200, tailDone, 600000);
        await sleep(800);
      } else if (S.drive === 'gore'){
        // run-up, then direct startAttack(GORE) while running. Brick 54 clears the v93 intercept
        // for direct calls (no _runAttackIntent), so the Gore plays as authored with its AKI clip;
        // isRunningMove still sees f.running at engage and takes the running profile. The wait is
        // for a REAL run-up (runT >= 0.3 s of game time, in range) — the first version waited only
        // for `running`, which is true on the first running frame, so _exertRunTot was null at
        // engage and the Gore carried no run-up at all (batch 5: runT/runDist null, mf0 0).
        // Range is < 1.1, not 1.5: the gassed Gore fired at dist 1.37 in batch 5b and WHIFFED
        // (hpDelta 0 — the lunge doesn't cover it), while the fresh one fired at 1.02 and hit.
        await key(page, 'd', true);
        try{
          const okRun = await waitFor(async () => { const s = await readState(); return !!(s && !s.__err && s.running && (s.runT||0) >= 0.3 && Math.abs(s.x - s.vx) < 1.1); }, 300000);
          report.scenarios[id] = Object.assign(report.scenarios[id] || {}, { runReady: okRun });
          const fired = await page.evaluate((mv) => { try{ const f = new Function('return fighters')()[0]; return f.startAttack(mv); }catch(e){ return String(e).slice(0,160); } }, GORE_MOVE);
          report.scenarios[id] = Object.assign(report.scenarios[id] || {}, { fired });
        } finally { await key(page, 'd', false); }
        await capture(200, tailDone, 600000);
        await sleep(800);
      } else if (S.drive === 'taunt'){
        // Play a PURE taunt (non-impact slot) through BANNON_TAUNTS — the same entry the AI's
        // rest-taunt uses. The clip must be resident or begin() refuses (played:false in the report).
        const t0 = await Gx(page, '(function(){ var f=fighters[0], TT=window.BANNON_TAUNTS, E7=window.BANNON_EXERT7; if(!TT) return {err:"no BANNON_TAUNTS"}; var kit=TT.kitOf(f), slot=null; for (var s of ["up","left","right","down"]){ var e=kit[s]; if(e&&!e.impact){ slot=s; break; } } if(!slot) return {err:"no pure slot"}; var ok=TT.play(f, slot); return {slot:slot, label:kit[slot].label, clip:kit[slot].clip, played:!!ok, dur:f._tauntPlay?f._tauntPlay.dur:null, mf0:E7?E7.state(f).MF:null}; })()');
        report.scenarios[id] = Object.assign(report.scenarios[id] || {}, { tauntStart:t0 });
        await capture(200, (st) => st.e7n > fx.e70, 600000);
        await sleep(800);
      } else if (S.drive === 'getup'){
        await page.evaluate(() => { try{ new Function('return fighters')()[0].seedRagdoll(); return 'ok'; }catch(e){ return String(e).slice(0,160); } });
        // Done when the E7 getup record lands. For getup_collapse the collapse record IS the
        // gate — no need to wait for the retry rise (the rate floor guarantees it eventually).
        const collapseOnly = (id === 'getup_collapse');
        await capture(300, (st) => st.e7n > fx.e70 && (collapseOnly || (st.state === 'idle' && !(st.e7 && st.e7.getup))), 2400000);
        await sleep(800);
      } else if (S.drive === 'rebound'){
        // The whip's own launch, set directly: from x=-4 there is room to run without touching
        // the far ropes (travel ~3.8 incl. the launch velocity, ends near x=-0.2).
        await page.evaluate(() => { const F = new Function('return fighters')(), f = F[0];
          f.x = -4.0; f.z = 0; f.state = 'walk'; f.stateTime = 0; f.running = true; f.runCharge = 1;
          f.vx = 6.5; f.vz = 0; f.reboundT = 0.55; f.reboundDir = { x:1, z:0 }; return true; });
        await capture(200, (st) => st.e7n > fx.e70, 600000);
        await sleep(800);
      } else if (S.drive === 'whip'){
        // The real ZONE button (mousedown — the same event the Tab key fires). The lockup above
        // put the fighter in stage 1, so the button's whip branch runs (pin/sub/deliver branches
        // all need a downed or carried opponent).
        await page.evaluate(() => { const b = document.getElementById('btnZone'); if (!b) return 'no btnZone'; b.dispatchEvent(new MouseEvent('mousedown', { bubbles:true })); return 'fired'; });
        await capture(200, (st) => st.e7n > fx.e70, 300000);
        await sleep(800);
      } else if (S.drive === 'ai_probe'){
        // Direct decision probes — no game time advances, so this runs in seconds. Three
        // sub-probes in one evaluate: (a) move-choice weighting, (b) pacing/pressing via
        // aiTimer decay, (c) rest-taunt. The fighters are parked far apart (dist 8) so no BT
        // attack node can fire and confound the aiTimer readings (only footwork runs, and it
        // never touches aiTimer).
        const probe = await page.evaluate(() => {
          const out = {};
          // The harness runs BOTH fighters as 'YOU' (p2Control:'YOU'), so fighters[1].isPlayer
          // is true and the AI paths (updateAI's own binding rule + the E7 wrappers) correctly
          // refuse to drive him. For this decision probe ONLY, stand him in as the AI: flip
          // isPlayer off, run the sub-probes, restore it — all inside one synchronous evaluate,
          // so the game loop can never interleave and drive him while the flag is down.
          const F0 = new Function('return fighters')();
          const wasPlayer = F0[1].isPlayer;
          out.isPlayerBefore = !!wasPlayer;
          F0[1].isPlayer = false;
          try{
            const F = new Function('return fighters')(), f = F[1], opp = F[0];
            const LP = window.BANNON_LIFTPHYS, E7 = window.BANNON_EXERT7;
            const setMF = (who, mf) => { const m = LP.body.exertOf(who); m.MF = mf; m.MA = 0; m.MR = 1 - mf; };
            const park = () => { f.x = 4; f.z = 0; opp.x = -4; opp.z = 0; f.state = 'idle'; f.stateTime = 0; f.ragdoll = false; opp.state = 'idle'; opp.ragdoll = false; f.grappling = false; f.grabTarget = null; };
            // (a) move-choice weighting: the BT close-range pool filter, verbatim.
            const myMoves = new Function('return getMoves')()(f.opts.name);
            let pool = myMoves.filter(m => { if (m.cat === 'THROW' || m.cat === 'GRAPPLE' || m.cat === 'GROUND') return false; return true; });
            pool = pool.filter(m => !(m.limb && m.limb.includes && m.limb.includes('KICK') && m.height === 'HIGH'));
            const costs = pool.map(m => ({ name:m.name, cost:+E7.costOf(m, 'strike').toFixed(3) }));
            const n0 = E7.aiPicks.length;
            setMF(f, 0); setMF(opp, 0);
            for (let i = 0; i < 30; i++) window.aiEquippedOrPool(f, pool, opp);
            const freshPicks = E7.aiPicks.slice(n0);
            const n1 = E7.aiPicks.length;
            setMF(f, 0.45);
            for (let i = 0; i < 30; i++) window.aiEquippedOrPool(f, pool, opp);
            const gassedPicks = E7.aiPicks.slice(n1);
            const mean = (ps) => ps.length ? ps.reduce((s, p) => s + p.cost, 0) / ps.length : null;
            const mF = mean(freshPicks), mG = mean(gassedPicks);
            out.picks = { poolSize:pool.length, poolCosts:costs,
              fresh:{ n:freshPicks.length, meanCost:mF != null ? +mF.toFixed(3) : null, swaps:freshPicks.filter(p => p.swapped).length },
              gassed:{ n:gassedPicks.length, meanCost:mG != null ? +mG.toFixed(3) : null, swaps:gassedPicks.filter(p => p.swapped).length } };
            // (b) pacing / pressing: aiTimer decay over one 0.5 s updateAI step.
            const decay = (mfSelf, mfOpp) => { park(); setMF(f, mfSelf); setMF(opp, mfOpp); f.aiTimer = 2.0; f._e7tauntCD = 0; f._tauntPlay = null; f.updateAI(0.5); return +(2.0 - f.aiTimer).toFixed(3); };
            out.pacing = { fresh:decay(0, 0), gassedSelf:decay(0.70, 0), pressed:decay(0, 0.60) };
            // (c) rest-taunt: gassed AI with room taunts; fresh AI does not.
            const restTry = (mf) => { park(); setMF(f, mf); setMF(opp, 0); f.aiTimer = 0; f._e7tauntCD = 0; f._tauntPlay = null; const r0 = E7.restTaunts.length; f.updateAI(0.016); return { taunting:!!f._tauntPlay, restTaunts:E7.restTaunts.length - r0, aiTimer:+f.aiTimer.toFixed(3) }; };
            out.rest = { gassed:restTry(0.55), fresh:restTry(0) };
          }catch(e){ out.err = String(e && e.message || e).slice(0, 300); }
          finally { try{ F0[1].isPlayer = wasPlayer; }catch(e){} }
          return out;
        });
        report.scenarios[id] = Object.assign(report.scenarios[id] || {}, { aiProbe:probe });
        await sleep(800);
      } else if (S.drive === 'ai_rest'){
        // LIVE rest-taunt: stand fighters[1] in as the AI (isPlayer off — restored after the
        // capture so later scenarios are unaffected), gassed (MF 0.60 from the fixture),
        // parked 8 apart so no BT attack node can fire, aiTimer 0. The updateAI wrapper fires
        // a real rest-taunt on the first live frames; the capture runs until the E7 taunt record
        // lands (when the taunt ends), so the frames cover the whole showboat.
        await page.evaluate(() => { const F = new Function('return fighters')(), f = F[1], o = F[0];
          f.isPlayer = false; f.x = 4; f.z = 0; o.x = -4; o.z = 0;
          f.state = 'idle'; f.stateTime = 0; f.aiTimer = 0; f._e7tauntCD = 0; f._tauntPlay = null;
          o.state = 'idle'; o.stateTime = 0; return true; });
        await capture(200, (st) => st.e7n > fx.e70, 600000);
        await page.evaluate(() => { try{ new Function('return fighters')()[1].isPlayer = true; }catch(e){} return true; });
        await sleep(800);
      } else if (S.drive === 'ai_instant'){
        // The AI fighter (fighters[1]) is the attacker: set the hold up directly (the BT's grab
        // is a key-driven path for fighters[0] only), then fire the named move through the real
        // execGrappleMove — the same entry the shot-caller uses.
        await page.evaluate((mv) => { const F = new Function('return fighters')(), a = F[1], v = F[0];
          a.grappling = true; a.grabTarget = v; v.grabbedBy = a; a.grappleStage = 1; a.state = 'grab'; a.stateTime = 0;
          v.state = 'grabbed'; v.grappleStage = 0;
          try{ return window.execGrappleMove(a, mv, 'spike'); }catch(e){ return String(e).slice(0,160); } }, S.move);
        // done when the effort's record lands (released or botched); readState watches fighters[0]
        // so st.eff is vacuous here — the log growth is the signal.
        await capture(200, (st) => st.nelog > fx.ne0, 600000);
        await sleep(800);
      } else if (S.drive === 'instant'){
        await page.evaluate((mv) => { try{ return window.execGrappleMove(new Function('return fighters')()[0], mv, 'spike'); }catch(e){ return String(e).slice(0,160); } }, S.move);
        // 600 s: a gassed instant grinds (rate floor 0.30 -> ~1.1 s of game time to resolve, or a
        // 1.0 s overT stall) and the game can run as slow as ~0.2% under load — batch 2's
        // instant_gassed never resolved inside 300 s (effort live at L 1.036, game barely advancing).
        await capture(200, (st) => st.nelog > fx.ne0 && !st.eff, 600000);
        await sleep(800);
      } else if (S.drive === 'reposition'){
        await hoist();
        const up = await waitFor(async () => { const s = await readState(); return !!(s.sim && s.sim.reached); }, 300000);
        await sleep(300);
        await page.evaluate((mv) => { try{ return window.execGrappleMove(new Function('return fighters')()[0], mv, mv.deliver||'slam'); }catch(e){ return String(e).slice(0,160); } }, S.move);
        await capture(200, (st) => st.nrep > fx.nr0, 300000);
        await sleep(800);
        // deliver the re-set hold so the next scenario starts clean — but ONLY if the fighter is
        // still holding (grappling, stage 2/3). execGrappleMove's own timer may already have
        // delivered; a blind J then fires a jab mid-throw and interrupts the delivery (the
        // deliverTap hazard, 2026-11-20). Same safe pattern: read first, press only on proof.
        { const cs = await readState();
          if (cs && !cs.__err && cs.g && (cs.gs === 2 || cs.gs === 3)){ await holdTap('j', 1000); await sleep(2500); } }
        report.scenarios[id] = Object.assign(report.scenarios[id] || {}, { hoisted: up });
      } else if (S.drive === 'dive'){
        // climb the near corner (RING_CORNERS[0]), perch, then dive at the far opponent.
        // The climb lerps the fighter to the corner, so the fixture position does not matter.
        const climbed = await page.evaluate(() => { try{ var a = fighters[0]; var c = RING_CORNERS[0]; return a.startClimb(c, 'top'); }catch(e){ return String(e).slice(0,160); } });
        const perched = await waitFor(async () => { const s = await readState(); return !!(s && !s.__err && s.state === 'perch'); }, 300000);
        report.scenarios[id] = Object.assign(report.scenarios[id] || {}, { climbed, perched });
        // done when the dive chain resolves: an effort recorded, none live, fighter back on the mat.
        // (After the climb resolves the fighter is perching — not grounded — so this cannot fire
        // early; after the perch resolves the fighter is diving — same. A climb botch lands the
        // fighter on the mat, which fires it correctly.)
        const diveDone = (st) => st.nelog > fx.ne0 && !st.eff && (st.state === 'idle' || st.state === 'down' || st.rag);
        if (perched){
          // wait for the perch effort to engage (the wrapper engages it on the frame after the
          // climb resolves — a blind sleep is racy: batch 1b lost the perch record in two of
          // three scenarios when the game ran slower). The perch is fresh here, so the wait
          // costs nothing; the gas (if any) lands after the effort is live.
          const perchEff = await waitFor(async () => { const s = await readState(); return !!(s && !s.__err && s.eff && s.eff.kind === 'perch'); }, 60000);
          report.scenarios[id] = Object.assign(report.scenarios[id] || {}, { perchEff });
          if (S.gasAtPerch){
            // gas the diver AT the perch: the climb stays fresh (a fighter gassed enough to
            // botch the dive/perch cannot complete the climb) and the gas lands after the perch
            // effort is live, so the test starts at exactly the intended muscle state — the
            // idle-regen window before the climb cannot soften it. Hold: gas only, then stay
            // on the perch until it resolves. Dive: gas and dive at once (no gassed perch
            // steps in between — the gassed perch would stall/crash before the dive).
            if (S.holdPerch){
              // NOTE: stamina goes through the backing field, NOT the setter — the engine's
              // stamina rate gate (Brick 128) softens any downward assignment by 0.55x, so
              // `a.stamina = 192` from 504 lands at 332 (batch 2b). _staminaRaw places it exactly.
              const gasRes = await page.evaluate((gp) => { try{ var a = fighters[0], LP = window.BANNON_LIFTPHYS, m = LP.body.exertOf(a); a._staminaRaw = gp.stam * (a.maxStamina||440); m.MF = gp.mf; m.MA = 0; m.MR = 1 - gp.mf; return { stam:Math.round(a.stamina), mf:m.MF }; }catch(e){ return String(e).slice(0,160); } }, S.gasAtPerch);
              report.scenarios[id] = Object.assign(report.scenarios[id] || {}, { gas: gasRes });
            } else {
              await page.evaluate(([gp, type]) => { try{ var a = fighters[0], LP = window.BANNON_LIFTPHYS, m = LP.body.exertOf(a); a._staminaRaw = gp.stam * (a.maxStamina||440); m.MF = gp.mf; m.MA = 0; m.MR = 1 - gp.mf; return fighters[0].startDive(type, false); }catch(e){ return String(e).slice(0,160); } }, [S.gasAtPerch, S.diveType || 'MOONSAULT']);
            }
          } else if (!S.holdPerch){
            await sleep(1500);   // a breath on the perch before the dive
            await page.evaluate((type) => { try{ return fighters[0].startDive(type, false); }catch(e){ return String(e).slice(0,160); } }, S.diveType || 'MOONSAULT');
          }
          // holdPerch: 1200 s — the perch window is 3.4 s of game time and the game runs at
          // ~0.5% under load. Dive: 600 s covers the flight + landing.
          await capture(200, diveDone, S.holdPerch ? 1200000 : 600000);
        } else {
          // the climb failed (botch) or never perched — capture what happened instead of hanging
          await capture(200, (st) => st.nelog > fx.ne0 && !st.eff, 300000);
        }
        await sleep(800);
      } else if (S.drive === 'springboard'){
        // springboard from the ropes: the vault plant + the flight, one effort. The vault plays
        // wherever the fighter stands (the rope proximity is cosmetic for the fixture).
        await page.evaluate((type) => { try{ return fighters[0].startDive(type, true); }catch(e){ return String(e).slice(0,160); } }, S.diveType || 'CROSSBODY');
        await capture(200, (st) => st.nelog > fx.ne0 && !st.eff && (st.state === 'idle' || st.state === 'down' || st.rag), 600000);
        await sleep(800);
      } else {
        await hoist();
        await capture(200, (st, k) => {
          if (st.nlog > fx.n0 && !st.sim && !st.eff){
            if (series.__tail == null) series.__tail = k + 3;
            return k >= series.__tail;
          }
          // the lift completed and the man is up in the carry: a few more samples, then deliver.
          // Without this the capture burns the whole budget — the sim stays live through the carry
          // and the log only grows when the lift ENDS (at the delivery). HOLD scenarios are the
          // exception: the whole point is to watch the hold FAIL (fatigue pushes L over 1.0 after
          // the reach, or the teeter grows into a crash), so a reached-break there would deliver
          // the man down as a 'struggle' before the botch can happen (observed 2026-11-20:
          // lift_botch logged 'struggle' with the break on). Hold scenarios run the full budget.
          if (!S.hold && st.sim && st.sim.reached){
            if (series.__r == null) series.__r = k + 3;
            return k >= series.__r;
          }
          return false;
        }, S.hold ? 600000 : 300000);
        // a clean/struggle lift still in the hold: deliver it (J) so the next scenario starts clean
        const stNow = await readState();
        if (stNow && stNow.g && (stNow.gs === 3 || stNow.gs === 2)){
          const hpPre = await Gx(page, 'Math.round(fighters[1].hp||0)');
          const nePre = await Gx(page, 'window.BANNON_EXERT?window.BANNON_EXERT.log.length:0');
          await deliverTap(nePre);
          await capture(200, (st) => st.nelog > nePre && !st.eff, 240000);
          await sleep(1200);
          const hpPost = await Gx(page, 'Math.round(fighters[1].hp||0)');
          report.scenarios[id] = Object.assign(report.scenarios[id] || {}, { deliverHpBefore: hpPre, deliverHpAfter: hpPost });
        } else await sleep(1500);
      }
      const log = await Gx(page, `window.BANNON_LIFTPHYS.log.slice(${fx.n0})`);
      const elog = await Gx(page, `window.BANNON_EXERT?window.BANNON_EXERT.log.slice(${fx.ne0}):[]`);
      const reps = await Gx(page, `window.BANNON_EXERT?window.BANNON_EXERT.reps.slice(${fx.nr0}):[]`);
      const probeLog = await Gx(page, `window.__probeLog?window.__probeLog.slice(${fx.npl0||0}):[]`);
      const e7log = await Gx(page, `window.BANNON_EXERT7?window.BANNON_EXERT7.log.slice(${fx.e70}):[]`);
      const aiPicks = await Gx(page, `window.BANNON_EXERT7?window.BANNON_EXERT7.aiPicks.slice(${fx.nap0||0}):[]`);
      const restTaunts = await Gx(page, `window.BANNON_EXERT7?window.BANNON_EXERT7.restTaunts.slice(${fx.nrt0||0}):[]`);
      const hpAfter = await Gx(page, `Math.round(fighters[${vicIdx}].hp||0)`);
      const ahpAfter = await Gx(page, `Math.round(fighters[${S.subject||0}].hp||0)`);
      const land = await Gx(page, '({ax:+fighters[0].x.toFixed(2), az:+fighters[0].z.toFixed(2), vx:+fighters[1].x.toFixed(2), vz:+fighters[1].z.toFixed(2), state:fighters[0].state})');
      const landDist = (land && !land.__err) ? +Math.hypot(land.vx - land.ax, land.vz - land.az).toFixed(2) : null;
      const ser = series.filter(x => x && x.ms != null);
      report.scenarios[id] = Object.assign(report.scenarios[id] || {}, { fixture:S, read:fx, lockup:lock, log, elog, reps, probeLog, e7log, aiPicks, restTaunts,
        hpBefore, hpAfter, hpDelta:(typeof hpBefore === 'number' && typeof hpAfter === 'number') ? hpBefore - hpAfter : null,
        ahpBefore, ahpAfter, selfHpDelta:(typeof ahpBefore === 'number' && typeof ahpAfter === 'number') ? ahpBefore - ahpAfter : null,
        land, landDist,
        series:ser, frames });
      const labels = ser.map(x => x.eff ? (x.eff.kind + ' p ' + x.eff.progress.toFixed(2) + '  L ' + x.eff.L.toFixed(2) + '  teeter ' + x.eff.teeter.toFixed(2) + (x.eff.reachF!=null ? '  reach ' + x.eff.reachF.toFixed(2) : '') + (x.eff.landing ? '  ' + x.eff.landing : ''))
        : x.sim ? ('lift h ' + x.sim.h.toFixed(2) + '  L ' + x.sim.L.toFixed(2) + '  teeter ' + x.sim.teeter.toFixed(2))
        : (x.taunt1) ? 'AI rest-taunt'
        : (x.e7 && x.e7.taunt) ? 'taunt (rest)  MF ' + x.mf.toFixed(3)
        : (x.e7 && x.e7.getup) ? ('getup stage ' + x.e7.gs2 + '  MF ' + x.mf.toFixed(3))
        : (x.e7 && x.e7.rebound) ? ('rebound T ' + x.e7.rebT.toFixed(2) + '  MF ' + x.mf.toFixed(3))
        : (x.vrag ? 'released / ragdoll' : (x.g ? 'stage ' + x.gs : (x.state==='dive' ? 'dive airT ' + x.airT.toFixed(2) + ' spin ' + x.spin.toFixed(2) : (x.state==='perch'||x.state==='midrope'||x.state==='ropeperch' ? x.state + ' airLift ' + x.airLift.toFixed(2) : x.state)))));
      if (frames.length) { try{ execFileSync('python3', [path.join(__dirname, 'lift_strip.py'), path.join(OUTD, id + '_strip.png'), id, JSON.stringify(labels), ...frames]); }catch(e){ console.log('[exertion_truth] strip failed', String(e).slice(0,160)); } }
      console.log('[exertion_truth]', id, 'lift', JSON.stringify(log).slice(0, 300), 'exert', JSON.stringify(elog).slice(0, 400), 'reps', JSON.stringify(reps).slice(0, 200), 'e7', JSON.stringify(e7log).slice(0, 400));
    }
    report.lastLog = await Gx(page, 'window.BANNON_LIFTPHYS.log');
    report.lastELog = await Gx(page, 'window.BANNON_EXERT?window.BANNON_EXERT.log:[]');
    report.stats = await Gx(page, 'window.BANNON_LIFTPHYS.stats');
    report.exertStats = await Gx(page, 'window.BANNON_EXERT?window.BANNON_EXERT.stats:null');
    report.exertReport = await Gx(page, 'window.BANNON_EXERT?window.BANNON_EXERT.report():null');
    report.exert7Report = await Gx(page, 'window.BANNON_EXERT7?window.BANNON_EXERT7.report():null');
    // ---- gates ----
    const sc = report.scenarios;
    const liftOutcome = (id) => { const l = sc[id] && sc[id].log; return l && l.length ? l[l.length-1].outcome : null; };
    const effortOf = (id, kind) => { const l = sc[id] && sc[id].elog; return l ? l.filter(e => e.kind === kind) : []; };
    const g = report.gates;
    const botched = ['dropped','collapse','crash','stall'];
    g.c_lift_clean = { pass: liftOutcome('lift_clean') === 'clean', got: liftOutcome('lift_clean') };
    g.c_lift_struggle = { pass: liftOutcome('lift_struggle') === 'struggle', got: liftOutcome('lift_struggle') };
    g.c_lift_botch = { pass: botched.indexOf(liftOutcome('lift_botch')) >= 0, got: liftOutcome('lift_botch') };
    g.c_lift_crash = { pass: liftOutcome('lift_crash') === 'crash', got: liftOutcome('lift_crash') };
    const c1 = sc.carry1 && sc.carry1.log && sc.carry1.log[sc.carry1.log.length-1];
    const c2 = sc.carry2 && sc.carry2.log && sc.carry2.log[sc.carry2.log.length-1];
    g.a_carry_harder = { pass: !!(c1 && c2 && c2.maxL > c1.maxL && c2.mf0 > c1.mf0),
      detail: c1 && c2 ? { lift1:{ maxL:c1.maxL, mf0:c1.mf0, tReach:c1.tReach }, lift2:{ maxL:c2.maxL, mf0:c2.mf0, tReach:c2.tReach } } : null };
    const iF = effortOf('instant_fresh', 'instant')[0], iG = effortOf('instant_gassed', 'instant')[0];
    g.b_instant_costs = { pass: !!(iF && (iF.mf1 - iF.mf0) > 0.005), detail: iF ? { mf0:iF.mf0, mf1:iF.mf1, dMF:+(iF.mf1-iF.mf0).toFixed(4) } : null };
    g.b_instant_gassed_worse = { pass: !!(iG && (botched.indexOf(iG.outcome) >= 0 || iG.outcome === 'struggle' ||
      (sc.instant_gassed && sc.instant_fresh && sc.instant_gassed.hpDelta != null && sc.instant_fresh.hpDelta != null && sc.instant_gassed.hpDelta < 0.8 * sc.instant_fresh.hpDelta))),
      detail: { fresh: iF ? { outcome:iF.outcome, forceF:iF.forceF, hpDelta:sc.instant_fresh.hpDelta } : null,
                gassed: iG ? { outcome:iG.outcome, forceF:iG.forceF, hpDelta:sc.instant_gassed.hpDelta } : null } };
    const dF = effortOf('deliver_fresh', 'delivery')[0], dG = effortOf('deliver_gassed', 'delivery')[0];
    g.plus_delivery_slower_weaker = { pass: !!(dF && dG && dG.t > dF.t * 1.15 && dG.forceF < dF.forceF),
      detail: { fresh: dF ? { t:dF.t, forceF:dF.forceF, outcome:dF.outcome } : null, gassed: dG ? { t:dG.t, forceF:dG.forceF, outcome:dG.outcome } : null } };
    const r1 = sc.reposition && sc.reposition.reps && sc.reposition.reps[0];
    const r2 = sc.reposition_resisted && sc.reposition_resisted.reps && sc.reposition_resisted.reps[0];
    g.d_reposition_costs = { pass: !!(r1 && (r1.mf1 - r1.mf0) > 0.003), detail: r1 ? { mf0:r1.mf0, mf1:r1.mf1, dMF:+(r1.mf1-r1.mf0).toFixed(4), outcome:r1.outcome } : null };
    g.d_reposition_resisted = { pass: !!(r2 && (r2.outcome === 'struggle' || botched.indexOf(r2.outcome) >= 0 || r2.outcome === 'lost')),
      detail: r2 ? { outcome:r2.outcome, maxL:r2.maxL, maxTeeter:r2.maxTeeter, carryQ:r2.carryQ } : null };
    // ---- Lane B (Phases 2+3) ----
    const sF = effortOf('strike_fresh', 'strike')[0], sG = effortOf('strike_gassed', 'strike')[0];
    g.e_strike_costs = { pass: !!(sF && (sF.mf1 - sF.mf0) > 0.003), detail: sF ? { mf0:sF.mf0, mf1:sF.mf1, dMF:+(sF.mf1-sF.mf0).toFixed(4), move:sF.move } : null };
    g.e_strike_gassed_slower_weaker = { pass: !!(sF && sG && sG.t > sF.t * 1.15 && sG.forceF < sF.forceF &&
        sc.strike_gassed.hpDelta != null && sc.strike_fresh.hpDelta != null && sc.strike_gassed.hpDelta < sc.strike_fresh.hpDelta),
      detail: { fresh: sF ? { t:sF.t, forceF:sF.forceF, outcome:sF.outcome, hpDelta:sc.strike_fresh.hpDelta } : null,
                gassed: sG ? { t:sG.t, forceF:sG.forceF, outcome:sG.outcome, hpDelta:sc.strike_gassed.hpDelta } : null } };
    const sB = effortOf('strike_botch', 'strike')[0];
    g.e_strike_botch = { pass: !!(sB && botched.indexOf(sB.outcome) >= 0 && (sc.strike_botch.hpDelta == null || sc.strike_botch.hpDelta < 10)),
      detail: sB ? { outcome:sB.outcome, maxL:sB.maxL, t:sB.t, progress:sB.progress, hpDelta:sc.strike_botch.hpDelta } : null };
    const wF = effortOf('strike_whiff_fresh', 'strike')[0], wG = effortOf('strike_whiff', 'strike')[0];
    const wGStumble = !!(sc.strike_whiff && sc.strike_whiff.series && sc.strike_whiff.series.some(x => x.state === 'stumble'));
    const wFStumble = !!(sc.strike_whiff_fresh && sc.strike_whiff_fresh.series && sc.strike_whiff_fresh.series.some(x => x.state === 'stumble'));
    g.e_whiff_stumble = { pass: !!(wG && (wG.outcome === 'crash' || wG.maxTeeter > 0.35 || wGStumble)),
      detail: { fresh: wF ? { outcome:wF.outcome, maxTeeter:wF.maxTeeter, stumble:wFStumble } : null,
                gassed: wG ? { outcome:wG.outcome, maxTeeter:wG.maxTeeter, stumble:wGStumble } : null } };
    const rdSer = (sc.run_drain && sc.run_drain.series ? sc.run_drain.series.filter(x => x.mf != null) : []);
    const rdMF0 = rdSer.length ? rdSer[0].mf : null, rdMF1 = rdSer.length ? rdSer[rdSer.length-1].mf : null;
    const rdSpd = rdSer.length ? rdSer[rdSer.length-1].runSpd : null;
    const rgSer = (sc.run_gassed && sc.run_gassed.series ? sc.run_gassed.series.filter(x => x.runSpd != null) : []);
    const rgSpd = rgSer.length ? rgSer[rgSer.length-1].runSpd : null;
    g.f_run_drains = { pass: !!(rdMF0 != null && rdMF1 != null && (rdMF1 - rdMF0) > 0.01),
      detail: { mf0:rdMF0, mf1:rdMF1, dMF:(rdMF0 != null && rdMF1 != null) ? +(rdMF1-rdMF0).toFixed(4) : null,
                runT:rdSer.length ? rdSer[rdSer.length-1].runT : null, runDist:rdSer.length ? rdSer[rdSer.length-1].runDist : null } };
    g.f_run_slows = { pass: !!(rdSpd && rgSpd && rgSpd < rdSpd * 0.8),
      detail: { freshSpd:rdSpd, gassedSpd:rgSpd, ratio:(rdSpd && rgSpd) ? +(rgSpd/rdSpd).toFixed(3) : null } };
    const rmF = effortOf('runmove_fresh', 'running')[0], rmG = effortOf('runmove_gassed', 'running')[0];
    g.f_runup_costs = { pass: !!(rmF && rmF.runT != null && rmF.runT > 0.1 && rmF.runDist > 0.1 && rmF.mf0 > 0.003),
      detail: rmF ? { move:rmF.move, runT:rmF.runT, runDist:rmF.runDist, mf0:rmF.mf0 } : null };
    g.f_runmove_gassed = { pass: !!(rmF && rmG && rmG.t > rmF.t * 1.15 && rmG.forceF < rmF.forceF),
      detail: { fresh: rmF ? { move:rmF.move, t:rmF.t, forceF:rmF.forceF, outcome:rmF.outcome, hpDelta:sc.runmove_fresh.hpDelta } : null,
                gassed: rmG ? { move:rmG.move, t:rmG.t, forceF:rmG.forceF, outcome:rmG.outcome, hpDelta:sc.runmove_gassed.hpDelta } : null } };
    const goF = effortOf('gore_fresh', 'running')[0], goG = effortOf('gore_gassed', 'running')[0];
    const goClip = sc.gore_fresh && sc.gore_fresh.series ? sc.gore_fresh.series.map(x => x.clip).filter(Boolean)[0] : null;
    g.f_gore = { pass: !!(goF && goG && goF.move === 'GORE' && goF.runT != null && goF.runT > 0.1 && goG.t > goF.t * 1.15 && goG.forceF < goF.forceF),
      detail: { clip:goClip || null,
                fresh: goF ? { t:goF.t, forceF:goF.forceF, outcome:goF.outcome, hpDelta:sc.gore_fresh.hpDelta, runT:goF.runT } : null,
                gassed: goG ? { t:goG.t, forceF:goG.forceF, outcome:goG.outcome, hpDelta:sc.gore_gassed.hpDelta, runT:goG.runT } : null } };
    // ---- Phase 4 — dives ----
    const climbF = effortOf('dive_fresh', 'climb')[0], climbG = effortOf('dive_gassed', 'climb')[0];
    // the engine flips the climb at progress 0.91, cutting the model sim's slow tail (the sim
    // measures to progress 1.0), so the real in-game ratio is 1.23x, not the sim's 2.1x —
    // threshold 1.15x, plus the gassed climb must come out struggle-or-botched (batch 1: struggle)
    g.e_climb_slower_costs = { pass: !!(climbF && climbG && climbG.t > climbF.t * 1.15 && (climbG.mf1 - climbG.mf0) > 0.003 && (climbG.outcome === 'struggle' || botched.indexOf(climbG.outcome) >= 0)),
      detail: { fresh: climbF ? { t:climbF.t, mf0:climbF.mf0, mf1:climbF.mf1, outcome:climbF.outcome } : null,
                gassed: climbG ? { t:climbG.t, mf0:climbG.mf0, mf1:climbG.mf1, outcome:climbG.outcome } : null } };
    const perchF = effortOf('perch_fresh', 'perch')[0], perchG = effortOf('perch_gassed', 'perch')[0];
    g.e_perch_teeter = { pass: !!(perchF && perchG && perchG.maxTeeter > perchF.maxTeeter * 1.5 && perchG.maxTeeter > 0.5),
      detail: { fresh: perchF ? { maxTeeter:perchF.maxTeeter, outcome:perchF.outcome } : null,
                gassed: perchG ? { maxTeeter:perchG.maxTeeter, outcome:perchG.outcome } : null } };
    g.e_perch_gassed_slips = { pass: !!(perchG && (botched.indexOf(perchG.outcome) >= 0 || perchG.maxTeeter > 0.9)),
      detail: perchG ? { outcome:perchG.outcome, maxTeeter:perchG.maxTeeter, t:perchG.t } : null };
    const dvF = effortOf('dive_fresh', 'dive')[0], dvG = effortOf('dive_gassed', 'dive')[0];
    const forceWeaker = (dvF && dvF.forceF != null && dvG && dvG.forceF != null) ? dvG.forceF < dvF.forceF : null;
    g.e_dive_weaker = { pass: !!(dvF && dvG && sc.dive_gassed.hpDelta != null && sc.dive_fresh.hpDelta != null && sc.dive_gassed.hpDelta < sc.dive_fresh.hpDelta && forceWeaker !== false),
      detail: { fresh: dvF ? { forceF:dvF.forceF, outcome:dvF.outcome, hpDelta:sc.dive_fresh.hpDelta, landDist:sc.dive_fresh.landDist } : null,
                gassed: dvG ? { forceF:dvG.forceF, outcome:dvG.outcome, hpDelta:sc.dive_gassed.hpDelta, landDist:sc.dive_gassed.landDist } : null } };
    // a hitting dive's LANDING spot cannot show sub-radius shortfall: the impact fires at the
    // radius boundary (0.95 m) for any dive that connects, and the post-impact landDist is
    // dominated by the opponent's knockback slide (batch 1: fresh slid 0.88 m, gassed 0.09 m —
    // the fresh dive landed FARTHER by that measure). The real shortness is in the FLIGHT: the
    // gassed dive's aim is short (reachF), so it travels toward the target slower and reaches
    // the impact radius later in its flight — engine math t_impact = (1 - radius/D)/reachF,
    // batch 1: fresh impact airT 0.91, gassed 0.97. The short LANDING is proven by the crash
    // case (e_dive_crash: landDist 2.72, landing 'short').
    const impactAirT = (id) => { const s2 = sc[id]; if (!s2 || !s2.probeLog) return null;
      const p = s2.probeLog.find(x => x.call === 'diveImpact' && x.before && x.before.at != null);
      return p ? p.before.at : null; };
    const impF = impactAirT('dive_fresh'), impG = impactAirT('dive_gassed');
    g.e_dive_short = { pass: !!(dvG && dvF && dvG.reachF != null && dvF.reachF != null && dvG.reachF < dvF.reachF - 0.05 && impF != null && impG != null && impG > impF + 0.02),
      detail: { fresh: dvF ? { reachF:dvF.reachF, impactAirT:impF, landDist:sc.dive_fresh.landDist } : null,
                gassed: dvG ? { reachF:dvG.reachF, impactAirT:impG, landDist:sc.dive_gassed.landDist, landing:dvG.landing, shortfall:dvG.shortfall } : null } };
    const dvC = sc.dive_crash && sc.dive_crash.elog ? sc.dive_crash.elog.filter(e => e.family === 'dive') : [];
    g.e_dive_crash = { pass: !!(dvC.length && (dvC.some(e => botched.indexOf(e.outcome) >= 0) || dvC.some(e => e.landing === 'short' || e.landing === 'under-rotated'))),
      detail: dvC.map(e => ({ kind:e.kind, outcome:e.outcome, landing:e.landing, maxL:e.maxL, maxTeeter:e.maxTeeter, selfHpDelta:sc.dive_crash.selfHpDelta })) };
    const sbF = effortOf('springboard_fresh', 'dive')[0], sbG = effortOf('springboard_gassed', 'dive')[0];
    g.e_springboard_costs_weaker = { pass: !!(sbF && sbG && (sbF.mf1 - sbF.mf0) > 0.003 && sbG.forceF != null && sbF.forceF != null && sbG.forceF < sbF.forceF),
      detail: { fresh: sbF ? { mf0:sbF.mf0, mf1:sbF.mf1, forceF:sbF.forceF, outcome:sbF.outcome } : null,
                gassed: sbG ? { mf0:sbG.mf0, mf1:sbG.mf1, forceF:sbG.forceF, outcome:sbG.outcome } : null } };
    const sbC = effortOf('springboard_crash', 'dive')[0];
    g.e_springboard_crash = { pass: !!(sbC && (botched.indexOf(sbC.outcome) >= 0 || sbC.landing === 'short' || sbC.landing === 'under-rotated')),
      detail: sbC ? { outcome:sbC.outcome, landing:sbC.landing, reachF:sbC.reachF, rotF:sbC.rotF, selfHpDelta:sc.springboard_crash.selfHpDelta } : null };
    // ---- Lane E gates ----
    const e7of = (id, kind) => { const l = sc[id] && sc[id].e7log; return l ? l.filter(e => e.kind === kind) : []; };
    const tR = e7of('taunt_rest', 'taunt')[0];
    g.e1_taunt_rests = { pass: !!(tR && tR.outcome === 'rest' && (tR.mf1 - tR.mf0) < -0.003),
      detail: tR ? { outcome:tR.outcome, mf0:tR.mf0, mf1:tR.mf1, dMF:+(tR.mf1 - tR.mf0).toFixed(4), dur:tR.dur } : { tauntStart: sc.taunt_rest ? sc.taunt_rest.tauntStart : null } };
    const guF = e7of('getup_fresh', 'getup')[0], guG = e7of('getup_gassed', 'getup')[0];
    g.e2_getup_slower_gassed = { pass: !!(guF && guG && guG.t > guF.t * 1.3 && guG.rateAvg < guF.rateAvg),
      detail: { fresh: guF ? { t:guF.t, rateAvg:guF.rateAvg, outcome:guF.outcome } : null,
                gassed: guG ? { t:guG.t, rateAvg:guG.rateAvg, outcome:guG.outcome } : null } };
    const guC = e7of('getup_collapse', 'getup').filter(e => e.outcome === 'collapse')[0];
    const guCSeries = sc.getup_collapse && sc.getup_collapse.series ? sc.getup_collapse.series : [];
    const sawGetupThenDown = guCSeries.some(x => x.e7 && x.e7.getup) && guCSeries.some((x, i, a) => i > 0 && x.rag && a.slice(0, i).some(y => y.e7 && y.e7.getup));
    g.e3_getup_collapses = { pass: !!(guC && sawGetupThenDown),
      detail: guC ? { outcome:guC.outcome, maxL:guC.maxL, progress:guC.progress, sawGetupThenDown } : { sawGetupThenDown, e7log: sc.getup_collapse ? sc.getup_collapse.e7log : null } };
    const rbF = e7of('rebound_fresh', 'rebound')[0], rbG = e7of('rebound_gassed', 'rebound')[0];
    g.e4_rebound_slower_costs = { pass: !!(rbF && rbG && rbG.dist < rbF.dist * 0.85 && (rbF.mf1 - rbF.mf0) > 0.002),
      detail: { fresh: rbF ? { dist:rbF.dist, dMF:+(rbF.mf1 - rbF.mf0).toFixed(4) } : null,
                gassed: rbG ? { dist:rbG.dist, dMF:+(rbG.mf1 - rbG.mf0).toFixed(4) } : null } };
    const wh = e7of('whip_cost', 'whip')[0];
    g.e5_whip_costs = { pass: !!(wh && (wh.mf1 - wh.mf0) > 0.002),
      detail: wh ? { mf0:wh.mf0, mf1:wh.mf1, dMF:+(wh.mf1 - wh.mf0).toFixed(4), resist:wh.resist } : { e7log: sc.whip_cost ? sc.whip_cost.e7log : null } };
    const ap = sc.ai_probe && sc.ai_probe.aiProbe;
    const poolCosts = ap && ap.picks ? ap.picks.poolCosts.map(c => c.cost) : [];
    const poolSpread = poolCosts.length ? (Math.max(...poolCosts) - Math.min(...poolCosts)) : 0;
    g.e6_ai_cheaper_gassed = { pass: !!(ap && ap.picks && ap.picks.fresh && ap.picks.gassed &&
        ap.picks.fresh.meanCost != null && ap.picks.gassed.meanCost != null &&
        ap.picks.gassed.meanCost < ap.picks.fresh.meanCost * 0.92 && ap.picks.gassed.swaps > 0 && ap.picks.fresh.swaps === 0),
      detail: ap && ap.picks ? { poolSize:ap.picks.poolSize, poolSpread:+poolSpread.toFixed(3),
        fresh:ap.picks.fresh, gassed:ap.picks.gassed } : { err: ap ? ap.err : 'no ai_probe scenario' } };
    g.e7_ai_paces_presses = { pass: !!(ap && ap.pacing && ap.pacing.gassedSelf < ap.pacing.fresh * 0.8 && ap.pacing.pressed > ap.pacing.fresh * 1.3),
      detail: ap ? ap.pacing : null };
    g.e8_ai_rest_taunt = { pass: !!(ap && ap.rest && ap.rest.gassed.taunting && ap.rest.gassed.restTaunts > 0 && !ap.rest.fresh.taunting),
      detail: ap ? ap.rest : null };
    // e8b: the LIVE rest-taunt — the gassed AI visibly showboats on live frames (not just in the
    // synchronous probe) and the taunt record shows his MF falling. Frames > 0 proves the strip exists.
    const rt = e7of('ai_rest_taunt', 'taunt')[0];
    const rtFrames = sc.ai_rest_taunt && sc.ai_rest_taunt.frames ? sc.ai_rest_taunt.frames.length : 0;
    g.e8b_ai_rest_taunt_live = { pass: !!(rt && rt.outcome === 'rest' && rt.who === 'GOLEM' && (rt.mf1 - rt.mf0) < -0.003 && rtFrames > 0),
      detail: rt ? { who:rt.who, outcome:rt.outcome, mf0:rt.mf0, mf1:rt.mf1, dMF:+(rt.mf1 - rt.mf0).toFixed(4), frames:rtFrames }
                 : { restTaunts: sc.ai_rest_taunt ? sc.ai_rest_taunt.restTaunts : null, frames:rtFrames } };
    const aiF = effortOf('ai_instant_fresh', 'instant')[0], aiG = effortOf('ai_instant_gassed', 'instant')[0];
    g.e9_ai_botches_more = { pass: !!(aiG && (botched.indexOf(aiG.outcome) >= 0 || aiG.outcome === 'struggle' ||
      (sc.ai_instant_gassed && sc.ai_instant_fresh && sc.ai_instant_gassed.hpDelta != null && sc.ai_instant_fresh.hpDelta != null && sc.ai_instant_gassed.hpDelta < 0.8 * sc.ai_instant_fresh.hpDelta))),
      detail: { fresh: aiF ? { outcome:aiF.outcome, forceF:aiF.forceF, hpDelta:sc.ai_instant_fresh.hpDelta } : null,
                gassed: aiG ? { outcome:aiG.outcome, forceF:aiG.forceF, hpDelta:sc.ai_instant_gassed.hpDelta } : null } };
    report.gatesPass = Object.keys(g).every(k => g[k].pass);
    for (const k of Object.keys(g)) console.log('[exertion_truth:gate]', g[k].pass ? 'PASS' : 'FAIL', k, JSON.stringify(g[k].detail || g[k].got || '').slice(0, 300));
  }catch(e){ report.fatal = String(e && e.message || e); }
  report.console = consoleExert.slice(0, 40);
  fs.writeFileSync(path.join(OUTD, 'exertion_truth.json'), JSON.stringify(report, null, 1));
  console.log('[exertion_truth] wrote', path.join(OUTD, 'exertion_truth.json'), 'errors', errors.length, 'remote', JSON.stringify(remoteStats), 'gatesPass', report.gatesPass);
  await browser.close(); srv.close();
  if (REMOTE && !has('keep-cache')) try{ fs.rmSync(CACHE, { recursive:true, force:true }); }catch(e){}
  process.exit(report.fatal || !report.gatesPass ? 1 : 0);
})();
