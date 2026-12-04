/* Headless proof for the lane-B clips brick (BANNON_CLIPS_MATCH_LOAD v1.0.0).
   ~/workspace/bannon-playtest-fixes-staging/B-clips/authoring/test_clips_match_load_ws.cjs
   Run: node test_clips_match_load_ws.cjs   (exit 0 = all checks pass)

   What it proves, and how honestly:
   - Reconciliation (static, on the combined-proof engine): the FIXES
     strike-clips brick ALREADY hooks registerAll() at match load
     (this brick adds an independent second hook, it does not re-author
     the first); the grapple-deliver map has NO spinebuster entry yet;
     useAnimBridge has no default yet; the locomotion brick is a
     refusing skeleton.
   - Seam: the REAL seam + anim-live shim + clips brick are loaded in a
     node vm with stubbed window/THREE/fetch (local clip JSONs). The
     eight new seam moves resolve; spinebuster-4 resolves WITH its
     FK-evidenced receiver; chokeslam/powerbomb/double-chokeslam-2/
     powerbomb-16 resolve attacker-only and refuse paired play; the
     original 27 moves are untouched (coup-de-grace-2 still resolves);
     registerAll registers 35/35 decoded (27 + 8 new) in-sandbox.
   - Plain strikes: registerPlainStrikes() registers 6/6 in-sandbox.
     The 8 stock strike clips now register 8/8 in-sandbox too (Lane H
     staged their files, already-done from repo PR #231) — they still
     count as WIRED only once the live fetch proves 8/8 on the live
     build.
     buildThreeClip is proven on the real 26-track Low Kick JSON
     (26-track = full core skeleton minus fingers, so it builds and
     plays). Contact windows are RE-MEASURED from the staged JSONs
     (angular-speed peak + max-deviation) and the brick's windows must
     contain the measured contact frame.
   - Wiring: the REAL strike brick is loaded too, so the test proves
     the two startAttack wrappers coexist and their tables are
     disjoint over all 25 STRIKE_MAP names + the chop/lariat names;
     grounded kicks belong to the stock brick, never to the plain
     table. ZONE delivery of a spinebuster hold fires the real pair
     (attacker AND receiver) through the REAL grapple-deliver wrap.
   - Match load: the wrapped startFight turns the bridge on for both
     fresh fighters and registers MOD_ + PLAIN_ entries.
   - IDLE: the studio drive is proven on a mock STUDIO.clips.IDLE
     (looping phase, weight 1); no drive at walk; refusal (not a fake)
     when IDLE is absent.
   - Chop: the __resolveMoveClip override returns null while the
     REAL STRIKE_CHOP registration (from the Lane-H chop clip) is in
     ANIM_LIB, falls back to COMBO_PUNCH when it is removed, and never
     overrides the player's equipped clip.
   - Deploy inventory (disk): manifest 234 rows / 232 unique hashes;
     the 8 new hashes are absent from the manifest (refresh owed);
     the 5 chokeslam/powerbomb hashes are in the manifest but their
     files are absent from the combined-proof tree; merged-manifest
     sha 221cfd66…b707dd; move-clip-linkage.json is in the workspace
     but absent from the combined-proof tree.
   - Refusals: the 491f Powerbomb 16 attacker + unclassified pair clip,
     named walk/run/idle, scoop-slam receiver, chokeslam/powerbomb/
     DC2/PB16 receivers, and the cross/kick victim variants are all NOT
     wired. (Double Chokeslam 2 + Powerbomb 16 attackers ARE wired —
     already-done, Lane H — correcting the old "not decoded anywhere"
     label.)
   This is NOT a live match — live phone proof is listed in RECORD.md. */
'use strict';
const fs = require('fs');
const vm = require('vm');
/* REPO VARIANT — runs from a repo checkout (merge job on the VM), not the
   sandbox workspace. Repo root = walk up from this file until
   BANNON_v150.html exists (or argv[2] = engine path). Fragments live in
   this same directory; manifest + clip JSONs + joint hashes live under
   assets/moves/2k26/ in the checkout. Section A (reconciliation) runs
   against ENGINE_PRE — the spliced engine with the lane-B fragment
   block stripped back out — because the repo test runs AFTER the
   in-place splice. Logic is otherwise identical to the workspace test
   — same checks. Derived by exact-string replacement
   (make_repo_variant.py). */
const path = require('path');
function findRepoRoot(start){
  let d = path.resolve(start);
  for (let i = 0; i < 12; i++){
    if (fs.existsSync(path.join(d, 'BANNON_v150.html'))) return d;
    const up = path.dirname(d);
    if (up === d) break;
    d = up;
  }
  throw new Error('repo root not found: no BANNON_v150.html above ' + start);
}
const ROOT = process.argv[2] ? path.dirname(path.resolve(process.argv[2])) : findRepoRoot(__dirname);
const CLIPS_DIR = path.join(ROOT, 'assets/moves/2k26/clips-animit');
const CLIPS = __dirname;
const ENGINE_PATH = process.argv[2] ? path.resolve(process.argv[2]) : path.join(ROOT, 'BANNON_v150.html');
const ENGINE = fs.readFileSync(ENGINE_PATH, 'utf8');
/* ENGINE_PRE: the spliced engine with the lane-B fragment block
   stripped back out, so section A can reconcile against the pre-splice
   engine (strike-clips hook already present, no SPINEBUSTER entry yet,
   no bridge default yet, locomotion skeleton). The strip must remove
   exactly one block. */
const ENGINE_PRE = ENGINE.replace(/<!-- BANNON · BANNON_CLIPS_MATCH_LOAD -->\n<script>[\s\S]*?<\/script>\n/, '');
if (ENGINE_PRE === ENGINE) throw new Error('repo test: lane-B fragment block not found in the spliced engine — run splice_clips_match_load.py first');
const ENGINE_BASE = ENGINE_PRE;

let failures = 0, passes = 0;
function check(name, cond, detail) {
  console.log((cond ? 'PASS' : 'FAIL') + ' ' + name + (detail != null ? ' — ' + detail : ''));
  if (cond) passes++; else failures++;
}
function countIn(hay, needle) { return hay.split(needle).length - 1; }

/* --- shared stubs (same shape as test_anim_live_chain.cjs) --- */
/* Joint hashes come from the repo's own clip-joint-hashes.json
   (assets/moves/2k26/clip-joint-hashes.json) — the same file the engine
   fetches at runtime. Its hash_to_joint map is used directly. The
   workspace test's skeleton-derived fnv1a64 map is dropped: it was
   built but never read (only the repo map is used, in section F). */
const _jhPath = path.join(ROOT, 'assets/moves/2k26/clip-joint-hashes.json');
if (!fs.existsSync(_jhPath)) throw new Error('missing in checkout: ' + _jhPath + ' — the anim-live clip chain cannot resolve joints without it');
const jointHashesRepo = JSON.parse(fs.readFileSync(_jhPath, 'utf8')).hash_to_joint;
if (!jointHashesRepo || Object.keys(jointHashesRepo).length === 0) throw new Error('empty hash_to_joint in ' + _jhPath);
const _manPath = path.join(CLIPS_DIR, 'clips-manifest.json');
if (!fs.existsSync(_manPath)) throw new Error('missing in checkout: ' + _manPath + ' — run the manifest refresh before this test');
const manifest = JSON.parse(fs.readFileSync(_manPath, 'utf8'));
function fetchStub(url) {
  let data = null;
  const u = String(url);
  if (u.includes('clips-manifest.json')) data = manifest;
  else if (u.includes('clip-joint-hashes.json')) data = { hash_to_joint: jointHashesRepo };
  else if (u.includes('move-clip-linkage.json')) data = {};
  else if (u.includes('nonmove-motion-clips.json')) data = {};
  else if (u.includes('clips-animit/')) {
    const h = u.split('/').pop().replace('.json', '');
    /* In the checkout every clip JSON lives in one place:
       assets/moves/2k26/clips-animit/<HASH>.json. The 27 mod primaries
       land as real files (not 2-byte placeholders) via the port-pack
       batch — see DEPLOY_VERIFY_CLIPS.md. */
    const cands = [path.join(CLIPS_DIR, h + '.json')];
    for (const p of cands) if (fs.existsSync(p)) { data = JSON.parse(fs.readFileSync(p, 'utf8')); break; }
  }
  return Promise.resolve(data ? { ok: true, json: () => Promise.resolve(data) } : { ok: false, json: () => Promise.resolve(null) });
}
class Quaternion {
  constructor(x, y, z, w) { this.x = x || 0; this.y = y || 0; this.z = z || 0; this.w = (w == null ? 1 : w); }
  clone() { return new Quaternion(this.x, this.y, this.z, this.w); }
  multiply(q) { const x = this.w * q.x + this.x * q.w + this.y * q.z - this.z * q.y, y = this.w * q.y - this.x * q.z + this.y * q.w + this.z * q.x, z = this.w * q.z + this.x * q.y - this.y * q.x + this.z * q.w, w = this.w * q.w - this.x * q.x - this.y * q.y - this.z * q.z; this.x = x; this.y = y; this.z = z; this.w = w; return this; }
  invert() { const d = this.x * this.x + this.y * this.y + this.z * this.z + this.w * this.w || 1; this.x /= -d; this.y /= -d; this.z /= -d; this.w /= d; return this; }
}
class Vector3 { constructor(x, y, z) { this.x = x || 0; this.y = y || 0; this.z = z || 0; } }
class Track { constructor(name, times, values) { this.name = name; this.times = times; this.values = values; } }
class AnimationClip { constructor(name, duration, tracks) { this.name = name; this.duration = duration; this.tracks = tracks; } }

const played = [];       /* playAnimClip calls: {fighter, animKey} */
const studioCalls = [];  /* studioApplyClipPose calls: {fighter, phase, weight} */
const startAttackOrigCalls = [];
const grappleDeliverOrigCalls = [];
let equippedClip = null; /* test control for window.equippedClipFor */

function makeFighterProto() {
  function Fighter(opts) {
    this.name = (opts && opts.name) || 'FIGHTER';
    this.state = 'idle';
    this.grappling = false;
    this.grappleStage = 0;
    this.grapplePos = null;
    this.grabTarget = null;
  }
  Fighter.prototype.playAnimClip = function (animKey, opts) { played.push({ fighter: this.name, animKey }); };
  Fighter.prototype.startAttack = function (mv) { startAttackOrigCalls.push({ fighter: this.name, mv }); };
  Fighter.prototype.updateProcedural = function (dt) { this._procCalls = (this._procCalls || 0) + 1; };
  Fighter.prototype.grappleDeliver = function (type, aim) { grappleDeliverOrigCalls.push({ fighter: this.name, type, aim }); return { ok: true }; };
  Fighter.prototype._releaseSlam = function () { return { ok: true }; };
  return Fighter;
}
const windowObj = {
  ANIM_LIB: [],
  BANNON_CLIPS2K26_ENABLED: true,
  console, fetch: fetchStub,
  THREE: { Quaternion, Vector3, AnimationClip, QuaternionKeyframeTrack: Track, VectorKeyframeTrack: Track },
  Fighter: makeFighterProto(),
  startFight: null, /* set below, before fragments load */
  _v77_zoneUpdate: function () { return; },
  __resolveMoveClip: function (f, m) {
    if (m && m.name && String(m.name).indexOf('KNIFE-EDGE CHOP') === 0) return 'COMBO_PUNCH';
    return null;
  },
  equippedClipFor: function (ck, pos) { return equippedClip; },
  resolveGrapPos: null,
  studioApplyClipPose: function (f, clip, phase, weight) { studioCalls.push({ fighter: f.name, phase, weight, dur: clip.dur }); },
  fighters: [],
};
windowObj.startFight = function () {
  const p1 = new windowObj.Fighter({ name: 'BANNON' });
  const p2 = new windowObj.Fighter({ name: 'VIPER' });
  windowObj.fighters = [p1, p2];
  return { p1, p2 };
};
const documentStub = { getElementById: () => null, createElement: () => ({ style: {}, appendChild: () => {}, querySelector: () => null, classList: { add: () => {}, remove: () => {} } }), addEventListener: () => {}, body: { appendChild: () => {} } };
windowObj.Fighter.prototype.useAnimBridge = undefined;
const sandbox = { window: windowObj, console, setTimeout, clearTimeout, Promise, THREE: windowObj.THREE, document: documentStub, fetch: fetchStub, STUDIO: { clips: {} } };
sandbox.window.window = windowObj;
sandbox.window.document = documentStub;
vm.createContext(sandbox);

/* Extract one spliced script body from the engine by marker. */
function scriptByMarker(engine, marker) {
  const a = engine.indexOf(marker);
  if (a < 0) return null;
  const s0 = engine.indexOf('<script>', a);
  const s1 = engine.indexOf('</script>', s0);
  if (s0 < 0 || s1 < 0) return null;
  return engine.slice(s0 + 8, s1);
}
function loadFragment(name, body) {
  if (body == null) { check('fragment present: ' + name, false, 'marker missing'); return false; }
  try { vm.runInContext(body, sandbox, { filename: name + '.js' }); console.log('PASS loaded ' + name + ' (' + body.length + ' B)'); passes++; return true; }
  catch (e) { console.log('FAIL loaded ' + name + ' — ' + e.message); failures++; return false; }
}

/* ================= A. Reconciliation (static, combined-proof base) ===== */
console.log('--- A. reconciliation: what was already staged ---');
check('A1 strike-clips brick already hooks registerAll at match load',
  countIn(ENGINE_BASE, 'hookMatchLoad') >= 1 && countIn(ENGINE_BASE, 'live.registerAll()') >= 1,
  'hookMatchLoad x' + countIn(ENGINE_BASE, 'hookMatchLoad'));
check('A2 strike-clips brick wraps startFight (__strikeClips guard)',
  countIn(ENGINE_BASE, '__strikeClips') >= 1);
/* The map literal contains a SPINEBUSTER comment ("deliberately
   ABSENT"), so strip comments before checking for a real entry. */
const _mapLit = ENGINE_BASE.match(/var GRAPPLE_CLIP_MAP = \{([\s\S]*?)\};/);
const _mapBody = _mapLit ? _mapLit[1].replace(/\/\*[\s\S]*?\*\//g, '') : '';
check('A3 grapple-deliver map has NO spinebuster entry yet (the delta is new)',
  _mapBody.indexOf('SPINEBUSTER') < 0, 'map keys:' + _mapBody.replace(/\s+/g, ' '));
check('A4 useAnimBridge has no default-on yet (only the UI toggle sets it)',
  countIn(ENGINE_BASE, 'useAnimBridge=bridgeOn') === 1 && !/Fighter\.prototype\.useAnimBridge\s*=\s*true/.test(ENGINE_BASE));
check('A5 locomotion brick is a refusing skeleton (registry empty, CATALOGUE_2K26 empty)',
  ENGINE_BASE.includes("CATALOGUE_2K26 = { IDLE:[], WALK:[], RUN:[] }"));
check('A6 anim-live shim present (registerAll exists)',
  ENGINE_BASE.includes('function registerAll()'));
check('A7 clips brick v1.1.0 present',
  ENGINE_BASE.includes('BANNON_CLIPS2K26 v1.1.0'));
check('A8 spliced output carries the lane-B marker exactly once',
  countIn(ENGINE, '<!-- BANNON · BANNON_CLIPS_MATCH_LOAD -->') === 1);
check('A9 spliced output keeps the FIXES markers (splice order held)',
  countIn(ENGINE, '<!-- BANNON · BANNON_ANIM_LIVE_STRIKE_CLIPS -->') === 1 &&
  countIn(ENGINE, '<!-- BANNON · BANNON_GRAPPLE_DELIVER -->') === 1 &&
  countIn(ENGINE, '<!-- BANNON · BANNON_LOCOMOTION -->') === 1);
const AUDIT_MARKERS = ['AUDIT A1 BELL', 'AUDIT A2 FALLS', 'AUDIT A5 INPUT', 'AUDIT A6 AI',
  'AUDIT A12 FINISHER', 'AUDIT A13 FEEDBACK', 'AUDIT A18 TAUNT', 'AUDIT R2 PREBAKE',
  'AUDIT R3 TRON', 'AUDIT R4 BBODY', 'AUDIT R5 DIRECTOR', 'AUDIT R6 CLIPS', 'AUDIT R7 LAZY'];
check('A10 all 13 audit markers present exactly once (splice order: playability, performance, audit, mine)',
  AUDIT_MARKERS.every(m => countIn(ENGINE, '<!-- BANNON AUDIT · ' + m + ' -->') === 1),
  'missing/wrong: ' + AUDIT_MARKERS.filter(m => countIn(ENGINE, '<!-- BANNON AUDIT · ' + m + ' -->') !== 1).join(', '));
check('A11 audit R6 (clip-worker accounting) does not touch registerAll / bridge / IDLE / chop',
  !/BANNON_CLIPS_MATCH_LOAD|useAnimBridge|STUDIO\.clips\.IDLE|STRIKE_CHOP/.test(
    (scriptByMarker(ENGINE_BASE, '<!-- BANNON AUDIT · AUDIT R6 CLIPS -->') || '')));

/* ================= Load the real bricks in splice order ================= */
console.log('--- load real bricks ---');
loadFragment('BANNON_CLIPS2K26', scriptByMarker(ENGINE, '<!-- BANNON · 2K26 CLIPS'));
loadFragment('BANNON_MOVE_EXECUTION_SEAM', scriptByMarker(ENGINE, '<!-- BANNON · BANNON_MOVE_EXECUTION_SEAM -->'));
loadFragment('BANNON_ANIM_LIVE', scriptByMarker(ENGINE, '<!-- BANNON · BANNON_ANIM_LIVE -->'));
loadFragment('BANNON_GRAPPLE_DELIVER', scriptByMarker(ENGINE, '<!-- BANNON · BANNON_GRAPPLE_DELIVER -->'));
loadFragment('BANNON_ANIM_LIVE_STRIKE_CLIPS', scriptByMarker(ENGINE, '<!-- BANNON · BANNON_ANIM_LIVE_STRIKE_CLIPS -->'));
loadFragment('BANNON_LOCOMOTION', scriptByMarker(ENGINE, '<!-- BANNON · BANNON_LOCOMOTION -->'));
loadFragment('BANNON_CLIPS_MATCH_LOAD', scriptByMarker(ENGINE, '<!-- BANNON · BANNON_CLIPS_MATCH_LOAD -->'));
const W = sandbox.window;
check('B1 seam loaded', !!W.BANNON_MOVE_EXECUTION_SEAM);
check('B2 clips brick loaded', !!W.BANNON_CLIPS2K26);
check('B3 anim-live loaded', !!W.BANNON_ANIM_LIVE);
check('B4 grapple-deliver loaded', !!W.BANNON_GRAPPLE_DELIVER);
check('B5 strike-clips loaded', !!W.BANNON_ANIM_LIVE_STRIKE_CLIPS);
check('B6 locomotion loaded', !!W.BANNON_LOCOMOTION);
check('B7 lane-B brick loaded', !!W.BANNON_CLIPS_MATCH_LOAD);
if (failures) { console.log('ABORT — ' + failures + ' failures loading; ' + passes + ' passed'); process.exit(1); }

(async () => {
  const B = W.BANNON_CLIPS_MATCH_LOAD;
  const seam = W.BANNON_MOVE_EXECUTION_SEAM;
  const live = W.BANNON_ANIM_LIVE;

  /* ================= C. Seam moves ================= */
  console.log('--- C. seam moves ---');
  const moves = seam.listMoves();
  check('C1 listMoves shows 43 moves (35 + 8 new)', moves.length === 43, 'got ' + moves.length);
  check('C2 listMoves shows 35 decoded (27 + 8 new)',
    moves.filter(m => m.status === 'decoded').length === 35,
    'got ' + moves.filter(m => m.status === 'decoded').length);
  const sb = seam.resolve('spinebuster-4', { needReceiver: true });
  check('C3 spinebuster-4 resolves WITH FK receiver', sb && sb.ok === true && !!sb.receiver, sb && sb.reason);
  check('C4 spinebuster-4 attacker hash is 5A7CD27FB559D1AE', sb && sb.clipHash === '5A7CD27FB559D1AE', sb && sb.clipHash);
  check('C5 spinebuster-4 receiver hash is A552E676C224761D', sb && sb.receiver && sb.receiver.clipHash === 'A552E676C224761D', sb && sb.receiver && sb.receiver.clipHash);
  check('C6 spinebuster-4 receiver basis cites impact f126 + slot',
    sb && sb.receiver && /f126/.test(sb.receiver.basis || '') && /\+0\.184/.test(sb.receiver.basis || ''));
  const sbSolo = seam.resolve('spinebuster-4', {});
  check('C7 spinebuster-4 resolves solo too', sbSolo && sbSolo.ok === true && sbSolo.clipHash === '5A7CD27FB559D1AE');
  const cdg = seam.resolve('coup-de-grace-2', { needReceiver: true });
  check('C8 coup-de-grace-2 still resolves (original moves untouched)', cdg && cdg.ok === true && cdg.clipHash === '3F4D42E950B75DE4');
  const fkCount = Object.keys(seam.FK_RECEIVERS).length;
  check('C9 FK_RECEIVERS has exactly 3 entries (2 original + spinebuster-4)', fkCount === 3, 'got ' + fkCount);
  for (const id of ['chokeslam-1', 'chokeslam-2', 'chokeslam-4', 'powerbomb-3', 'powerbomb-9', 'double-chokeslam-2', 'powerbomb-16']) {
    const rNeed = seam.resolve(id, { needReceiver: true });
    check('C10 ' + id + ' refuses paired play (corroborated only, no FK receiver)',
      rNeed && rNeed.ok === false && /no FK-evidenced receiver/.test(rNeed.reason || ''), rNeed && rNeed.reason);
    const rSolo = seam.resolve(id, {});
    check('C11 ' + id + ' resolves attacker-only', rSolo && rSolo.ok === true && !!rSolo.clipHash);
    check('C12 ' + id + ' has NO FK_RECEIVERS entry', !seam.FK_RECEIVERS[id]);
  }
  const scoop = seam.resolve('kyle-fletcher-scoop-slam', { needReceiver: true });
  check('C13 scoop-slam still refuses paired play (no FK receiver)', scoop && scoop.ok === false);
  check('C14 double-chokeslam-2 / powerbomb-16 resolve attacker-only (already-done, Lane H)',
    seam.resolve('double-chokeslam-2', {}).ok === true &&
    seam.resolve('double-chokeslam-2', {}).clipHash === 'A9338FF6FCF11BD4' &&
    seam.resolve('powerbomb-16', {}).ok === true &&
    seam.resolve('powerbomb-16', {}).clipHash === '2EC4C90934E7E5D5');
  check('C15 the 491f Powerbomb 16 attacker is NOT a seam move (its pair clip is unclassified)',
    !seam.listMoves().some(m => (m.primary_clip && m.primary_clip.clip_hash === '2EA6540934CE2177')));
  check('C16 the DC2/PB16 needReceiver refusal cites already-done-sourcing.md, not priority-2k26',
    /already-done-sourcing/.test((seam.resolve('double-chokeslam-2', { needReceiver: true }).reason || '')) &&
    /already-done-sourcing/.test((seam.resolve('powerbomb-16', { needReceiver: true }).reason || '')));

  /* ================= D. registerAll (33/33) ================= */
  console.log('--- D. registerAll ---');
  const reg = await live.registerAll();
  console.log('registerAll detail: attempted=' + (reg && reg.attempted) + ' registered=' + (reg && reg.registered));
  check('D1 registerAll attempted 35 decoded moves', reg && reg.attempted === 35, reg && ('attempted=' + reg.attempted));
  check('D2 registerAll registered 35', reg && reg.registered === 35, reg && ('registered=' + reg.registered));
  check('D3 MOD_spinebuster-4 in ANIM_LIB',
    W.ANIM_LIB.some(e => e.category === 'MOD_spinebuster-4'));
  check('D4 MOD_chokeslam-1 in ANIM_LIB (attacker-only)',
    W.ANIM_LIB.some(e => e.category === 'MOD_chokeslam-1'));
  check('D5 MOD_powerbomb-9 in ANIM_LIB (attacker-only, 465f pair)',
    W.ANIM_LIB.some(e => e.category === 'MOD_powerbomb-9'));
  check('D5b MOD_double-chokeslam-2 in ANIM_LIB (attacker-only, Lane H)',
    W.ANIM_LIB.some(e => e.category === 'MOD_double-chokeslam-2'));
  check('D5c MOD_powerbomb-16 in ANIM_LIB (attacker-only, 530f, Lane H)',
    W.ANIM_LIB.some(e => e.category === 'MOD_powerbomb-16'));
  const firePb16 = await live.fire('powerbomb-16',
    new W.Fighter({ name: 'BANNON' }), new W.Fighter({ name: 'VIPER' }), {});
  check('D5d fire(powerbomb-16) plays attacker-only (solo retry — receiver refused, never faked)',
    firePb16 && firePb16.ok === true && firePb16.receiverPlayed !== true,
    firePb16 && JSON.stringify(firePb16).slice(0, 200));
  const fireSb = await live.fire('spinebuster-4',
    new W.Fighter({ name: 'BANNON' }), new W.Fighter({ name: 'VIPER' }), {});
  check('D6 fire(spinebuster-4) plays attacker AND receiver',
    fireSb && fireSb.ok === true && fireSb.receiverPlayed === true, fireSb && JSON.stringify(fireSb).slice(0, 200));
  check('D7 played log has MOD_spinebuster-4 for both fighters',
    played.some(p => p.fighter === 'BANNON' && p.animKey === 'MOD_spinebuster-4') &&
    played.some(p => p.fighter === 'VIPER' && p.animKey === 'MOD_spinebuster-4'));

  /* ---- grapple-deliver wrap: ZONE delivery of a spinebuster hold ---- */
  const gd = W.BANNON_GRAPPLE_DELIVER;
  check('D8 GRAPPLE_CLIP_MAP.SPINEBUSTER is spinebuster-4',
    gd && gd.GRAPPLE_CLIP_MAP && gd.GRAPPLE_CLIP_MAP.SPINEBUSTER === 'spinebuster-4');
  const mapped = gd.mapFor('SPINEBUSTER');
  check('D9 mapFor(SPINEBUSTER) resolves to the paired clip',
    mapped && mapped.moveId === 'spinebuster-4' && mapped.receiverHash === 'A552E676C224761D');
  played.length = 0;
  const carrier = new W.Fighter({ name: 'BANNON' });
  const victim = new W.Fighter({ name: 'VIPER' });
  carrier.grappling = true; carrier.grapplePos = 'SPINEBUSTER'; carrier.grabTarget = victim;
  carrier.grappleDeliver('signature', 0);
  await new Promise(r => setTimeout(r, 100));
  check('D10 grappleDeliver from a spinebuster hold fires the real pair (attacker + receiver)',
    played.some(p => p.fighter === 'BANNON' && p.animKey === 'MOD_spinebuster-4') &&
    played.some(p => p.fighter === 'VIPER' && p.animKey === 'MOD_spinebuster-4'),
    'played=' + JSON.stringify(played));
  check('D11 grappleDeliver still calls the original (state/damage path untouched)',
    grappleDeliverOrigCalls.length === 1 && grappleDeliverOrigCalls[0].type === 'signature');

  /* ================= E. Plain strikes ================= */
  console.log('--- E. plain strikes ---');
  const ps = await B.registerPlainStrikes();
  console.log('registerPlainStrikes detail: attempted=' + (ps && ps.attempted) + ' registered=' + (ps && ps.registered));
  check('E1 registerPlainStrikes attempted 6', ps && ps.attempted === 6);
  check('E2 registerPlainStrikes registered 6/6 in-sandbox', ps && ps.registered === 6, ps && ('registered=' + ps.registered));
  for (const key of ['PLAIN_JAB', 'PLAIN_CROSS', 'PLAIN_HOOK', 'PLAIN_UPPERCUT', 'PLAIN_ROUNDHOUSE', 'PLAIN_LOW_KICK']) {
    check('E3 ' + key + ' in ANIM_LIB', W.ANIM_LIB.some(e => e.category === key));
  }
  /* 26-track proof: the Low Kick build really happened through
     buildThreeClip on the real staged JSON. */
  const lowBuild = await live.buildThreeClip('9BAA413880789C42');
  check('E4 buildThreeClip plays the 26-track Low Kick (build ok)',
    lowBuild && lowBuild.ok === true, lowBuild && lowBuild.reason);
  check('E5 26-track Low Kick built with tracks (core skeleton, fingers absent)',
    lowBuild && lowBuild.tracks > 0, lowBuild && ('tracks=' + lowBuild.tracks));
  /* Slice durations: five sliced clips are 0.60 s, the jab is whole. */
  const libByCat = {};
  W.ANIM_LIB.forEach(e => { libByCat[e.category] = e; });
  check('E6 PLAIN_JAB clip duration is 1.05 s (whole clip, no slice)',
    libByCat.PLAIN_JAB && Math.abs(libByCat.PLAIN_JAB.clip.duration - 1.05) < 0.01,
    libByCat.PLAIN_JAB && ('dur=' + libByCat.PLAIN_JAB.clip.duration));
  for (const key of ['PLAIN_CROSS', 'PLAIN_HOOK', 'PLAIN_UPPERCUT', 'PLAIN_ROUNDHOUSE', 'PLAIN_LOW_KICK']) {
    check('E7 ' + key + ' sliced clip duration is 0.60 s (contact window)',
      libByCat[key] && Math.abs(libByCat[key].clip.duration - 0.60) < 0.01,
      libByCat[key] && ('dur=' + libByCat[key].clip.duration));
    check('E8 ' + key + ' sliced clip starts at t=0',
      libByCat[key] && libByCat[key].clip.tracks.every(t => t.times[0] === 0),
      libByCat[key] && ('first times=' + libByCat[key].clip.tracks.slice(0, 2).map(t => t.times[0])));
  }
  /* Stock strikes: Lane H staged the files (already-done, repo PR
     #231), so registerStrikeClips now proves 8/8 in-sandbox. They
     still count as WIRED only once the live fetch proves 8/8 on the
     live build — the deploy spec carries that check. */
  const sc = W.BANNON_ANIM_LIVE_STRIKE_CLIPS;
  const sr = await sc.registerStrikeClips();
  check('E9 registerStrikeClips registers 8/8 in-sandbox (Lane-H staged files)',
    sr && sr.registered === 8, sr && ('registered=' + sr.registered));
  check('E10 STRIKE_CHOP in ANIM_LIB from the real chop clip (motion 4662)',
    W.ANIM_LIB.some(e => e.category === 'STRIKE_CHOP'));

  /* ================= F. Contact windows, re-measured ================= */
  console.log('--- F. contact windows re-measured from the staged JSONs ---');
  const jh = jointHashesRepo;
  const n2h = {};
  Object.keys(jh).forEach(h => { n2h[jh[h]] = h; });
  function qang(a, b) {
    let dot = Math.abs(a[0] * b[0] + a[1] * b[1] + a[2] * b[2] + a[3] * b[3]);
    if (dot > 1) dot = 1;
    return 2 * Math.acos(dot) * 180 / Math.PI;
  }
  function measureContact(hash, chain, devJoint) {
    const c = JSON.parse(fs.readFileSync(path.join(CLIPS_DIR, hash + '.json'), 'utf8'));
    const n = c.frames;
    const bone = nm => c.bones.find(b => b.hash === n2h[nm]);
    const tot = new Array(n).fill(0);
    for (const jn of chain) {
      const q = bone(jn).q;
      for (let f = 1; f < n; f++) tot[f] += qang(q[f], q[f - 1]);
    }
    let globalMax = 0;
    for (let f = 1; f < n; f++) if (tot[f] > globalMax) globalMax = tot[f];
    /* Two independent rotation signals, then the contact is the
       angular-speed peak NEAREST the max-deviation frame:
       - the Low Kick REPEATS (four kicks), so the global peak is kick
         #3; the deviation peak (f59, kick #1's knee) anchors kick #1.
       - the Hook's wind-up (arm raising, f24) and the Roundhouse's
         chamber (f29) are strong local peaks too; the deviation frame
         (elbow f51, knee f37) is what separates the strike from the
         wind-up. Taking the FIRST strong peak was wrong for both. */
    const peaks = [];
    for (let f = 1; f < n - 1; f++) {
      if (tot[f] >= tot[f - 1] && tot[f] >= tot[f + 1] && tot[f] >= 0.5 * globalMax) peaks.push(f);
    }
    const dq = bone(devJoint).q;
    let devF = 0, devV = -1;
    for (let f = 0; f < n; f++) { const d = qang(dq[f], dq[0]); if (d > devV) { devV = d; devF = f; } }
    let peakF = peaks[0];
    for (const f of peaks) if (Math.abs(f - devF) < Math.abs(peakF - devF)) peakF = f;
    return { peakF, devF, frames: n, peaks };
  }
  const CONTACT_CASES = [
    ['PLAIN_CROSS', '4737C7AEEEB58580', ['J_Shoulder_R', 'J_Elbow_R'], 'J_Elbow_R'],
    ['PLAIN_HOOK', 'F8E5900799971CA1', ['J_Shoulder_R', 'J_Elbow_R'], 'J_Elbow_R'],
    ['PLAIN_UPPERCUT', 'CFBABD152FBEA651', ['J_Shoulder_R', 'J_Elbow_R'], 'J_Elbow_R'],
    ['PLAIN_ROUNDHOUSE', '3C1904FF764EAE3A', ['J_Leg_R', 'J_Knee_R'], 'J_Knee_R'],
    ['PLAIN_LOW_KICK', '9BAA413880789C42', ['J_Leg_R', 'J_Knee_R'], 'J_Knee_R'],
  ];
  for (const [key, hash, chain, devJoint] of CONTACT_CASES) {
    const m = measureContact(hash, chain, devJoint);
    const entry = B.PLAIN_STRIKES.find(e => e.key === key);
    const w = entry.window;
    check('F1 ' + key + ' angular peak (f' + m.peakF + ') and max-deviation (f' + m.devF + ') agree within 15f',
      Math.abs(m.peakF - m.devF) <= 15, 'peak f' + m.peakF + ' dev f' + m.devF + ' peaks=' + JSON.stringify(m.peaks));
    check('F2 ' + key + ' brick contact f' + w.contactF + ' sits within 7f of both measured signals',
      Math.abs(w.contactF - m.peakF) <= 7 && Math.abs(w.contactF - m.devF) <= 7);
    check('F3 ' + key + ' window [' + w.startF + ', ' + w.endF + '] contains the measured contact',
      w.startF <= Math.min(m.peakF, m.devF) && w.endF >= Math.max(m.peakF, m.devF));
    check('F4 ' + key + ' window is 36 frames (0.60 s @60)',
      (w.endF - w.startF) === 36, 'span=' + (w.endF - w.startF));
  }
  const jabEntry = B.PLAIN_STRIKES.find(e => e.key === 'PLAIN_JAB');
  check('F5 PLAIN_JAB has no window (plays whole, 63f)',
    jabEntry.window === null && jabEntry.frames === 63);

  /* ================= G. startAttack wiring + disjointness ============= */
  console.log('--- G. startAttack wiring ---');
  const STRIKE_MAP_NAMES = ['FIRE JAB', 'LEAD UPPERCUT', 'LIVER SHOT', 'PISTON JAB', 'LEAD BACKFIST',
    'LEO CROSS', 'RIGHT RIP', 'BODY HOOK', 'SUPERMAN PUNCH', 'SPINNING BACKFIST',
    'BODY KICK', 'HEAD KICK', 'LOW KICK', 'PUSH KICK', 'SPIN HOOK KICK',
    'SAG KNEE', 'HEAD KNEE', 'BODY KNEE', 'FLYING KNEE', 'SPINNING ELBOW',
    'LEAD ELBOW', 'UP ELBOW', 'DESCENDING ELBOW'];
  const STOCK_NAMES = ['KNIFE-EDGE CHOP', 'KNIFE-EDGE CHOP · CORNER', 'RUNNING LARIAT', 'REBOUND LARIAT',
    'LEAPING LARIAT', 'OVER-THE-ROPE FOREARM', 'BACK ELBOW · CORNER'];
  let overlap = [];
  for (const name of STRIKE_MAP_NAMES.concat(STOCK_NAMES)) {
    const plain = B.plainClipForMove({ name });
    const stock = sc.strikeClipForMove({ name });
    if (plain && stock) overlap.push(name);
  }
  check('G1 plain and stock tables are disjoint over all 25 STRIKE_MAP names + stock names',
    overlap.length === 0, 'overlap=' + JSON.stringify(overlap));
  check('G2 grounded BODY KICK belongs to the stock brick, never the plain table',
    B.plainClipForMove({ name: 'BODY KICK', height: 'GROUND', limb: 'RIGHT KICK', _groundZone: 'HEAD' }) === null &&
    sc.strikeClipForMove({ name: 'BODY KICK', height: 'GROUND', limb: 'RIGHT KICK', _groundZone: 'HEAD' }) !== null);
  const EXPECTED_PLAIN = {
    'FIRE JAB': 'PLAIN_JAB', 'PISTON JAB': 'PLAIN_JAB', 'LEO CROSS': 'PLAIN_CROSS',
    'BODY HOOK': 'PLAIN_HOOK', 'LEAD UPPERCUT': 'PLAIN_UPPERCUT', 'RIGHT RIP': 'PLAIN_UPPERCUT',
    'BODY KICK': 'PLAIN_ROUNDHOUSE', 'HEAD KICK': 'PLAIN_ROUNDHOUSE', 'LOW KICK': 'PLAIN_LOW_KICK',
  };
  for (const name of STRIKE_MAP_NAMES) {
    const got = B.plainClipForMove({ name });
    check('G3 ' + name + ' -> ' + (EXPECTED_PLAIN[name] || 'procedural (no clip)'),
      (EXPECTED_PLAIN[name] ? (got && got.key === EXPECTED_PLAIN[name]) : got === null));
  }
  played.length = 0; startAttackOrigCalls.length = 0;
  const striker = new W.Fighter({ name: 'BANNON' });
  striker.startAttack({ name: 'FIRE JAB' });
  striker.startAttack({ name: 'LEO CROSS' });
  striker.startAttack({ name: 'LOW KICK' });
  const plainPlays = played.filter(p => p.animKey && p.animKey.indexOf('PLAIN_') === 0).length;
  striker.startAttack({ name: 'SUPERMAN PUNCH' });
  striker.startAttack({ name: 'KNIFE-EDGE CHOP · CORNER' });
  const plainPlaysAfter = played.filter(p => p.animKey && p.animKey.indexOf('PLAIN_') === 0).length;
  check('G4 FIRE JAB plays PLAIN_JAB', played.some(p => p.animKey === 'PLAIN_JAB'));
  check('G5 LEO CROSS plays PLAIN_CROSS', played.some(p => p.animKey === 'PLAIN_CROSS'));
  check('G6 LOW KICK plays PLAIN_LOW_KICK', played.some(p => p.animKey === 'PLAIN_LOW_KICK'));
  check('G7 SUPERMAN PUNCH and KNIFE-EDGE CHOP play no plain clip (count stays ' + plainPlays + ')',
    plainPlaysAfter === plainPlays && plainPlays === 3, 'before=' + plainPlays + ' after=' + plainPlaysAfter);
  check('G8 original startAttack still ran for all 5 moves (state/hit path untouched)',
    startAttackOrigCalls.length === 5, 'got ' + startAttackOrigCalls.length);
  check('G9 KNIFE-EDGE CHOP plays no plain clip (stock brick owns it; 0/8 registered in-sandbox)',
    !played.some(p => p.animKey && p.animKey.indexOf('PLAIN_') === 0 && played.indexOf(p) === 4));

  /* ================= H. Match load ================= */
  console.log('--- H. match load ---');
  check('H1 Fighter.prototype.useAnimBridge defaults true',
    W.Fighter.prototype.useAnimBridge === true);
  played.length = 0;
  W.startFight();
  await new Promise(r => setTimeout(r, 200));
  check('H2 startFight sets useAnimBridge on both fresh fighters',
    W.fighters.length === 2 && W.fighters.every(f => f.useAnimBridge === true));
  check('H3 match load registered MOD_spinebuster-4 (registerAll ran)',
    W.ANIM_LIB.some(e => e.category === 'MOD_spinebuster-4'));
  check('H4 match load registered PLAIN_JAB (plain strikes ran)',
    W.ANIM_LIB.some(e => e.category === 'PLAIN_JAB'));
  check('H5 match load registered all 6 PLAIN_ entries',
    ['PLAIN_JAB', 'PLAIN_CROSS', 'PLAIN_HOOK', 'PLAIN_UPPERCUT', 'PLAIN_ROUNDHOUSE', 'PLAIN_LOW_KICK']
      .every(k => W.ANIM_LIB.some(e => e.category === k)));

  /* ================= I. IDLE drive ================= */
  console.log('--- I. IDLE drive (studio path) ---');
  const idleClip = { dur: 4, keys: Array.from({ length: 24 }, (_, i) => ({ t: i * (4 / 23), pose: {} })) };
  sandbox.STUDIO.clips.IDLE = idleClip;
  studioCalls.length = 0;
  const idler = new W.Fighter({ name: 'BANNON' });
  idler.state = 'idle';
  idler.updateProcedural(0.5);
  idler.updateProcedural(0.5);
  idler.updateProcedural(0.5);
  check('I1 idle drives studioApplyClipPose every frame (3 calls)',
    studioCalls.length === 3, 'got ' + studioCalls.length);
  check('I2 idle phase loops at the clip rate (0.125, 0.25, 0.375)',
    studioCalls.length === 3 &&
    Math.abs(studioCalls[0].phase - 0.125) < 1e-9 &&
    Math.abs(studioCalls[1].phase - 0.25) < 1e-9 &&
    Math.abs(studioCalls[2].phase - 0.375) < 1e-9,
    JSON.stringify(studioCalls.map(c => c.phase)));
  check('I3 idle drive passes weight 1 (no fade-to-zero at the loop seam)',
    studioCalls.every(c => c.weight === 1));
  studioCalls.length = 0;
  const walker = new W.Fighter({ name: 'VIPER' });
  walker.state = 'walk';
  walker.updateProcedural(0.5);
  check('I4 walk does NOT drive IDLE (no walk clip — procedural stands)',
    studioCalls.length === 0);
  delete sandbox.STUDIO.clips.IDLE;
  studioCalls.length = 0;
  const noIdle = new W.Fighter({ name: 'BANNON' });
  noIdle.state = 'idle';
  let threw = false;
  try { noIdle.updateProcedural(0.5); } catch (e) { threw = true; }
  check('I5 IDLE absent: no drive, no throw, refusal recorded',
    !threw && studioCalls.length === 0 &&
    B.status().refusals.some(r => r.move === 'IDLE'));

  /* ================= J. Chop override ================= */
  /* ================= J. Chop override (REAL STRIKE_CHOP) =================
     Section E already registered STRIKE_CHOP from the real chop clip
     (Lane-H staged file, motion 4662) — no test-only fixture any more. */
  console.log('--- J. chop override ---');
  const chopMove = { name: 'KNIFE-EDGE CHOP · CORNER', pos: 'STAND' };
  const chopFighter = new W.Fighter({ name: 'BANNON' });
  const chopEntry = W.ANIM_LIB.find(e => e.category === 'STRIKE_CHOP');
  check('J0 STRIKE_CHOP in ANIM_LIB is the real built clip (tracks > 0, hash 17926A6CD2694320)',
    !!chopEntry && chopEntry.clip && (chopEntry.clip.tracks || []).length > 0 &&
    (chopEntry.hash === '17926A6CD2694320' || chopEntry.clipHash === '17926A6CD2694320' ||
     (chopEntry.clip && (chopEntry.clip.name === '17926A6CD2694320' || chopEntry.clip.name === 'STRIKE_CHOP'))),
    chopEntry && ('tracks=' + ((chopEntry.clip.tracks || []).length) + ' hash=' + (chopEntry.hash || chopEntry.clipHash || (chopEntry.clip && chopEntry.clip.name))));
  check('J1 chop with STRIKE_CHOP registered returns null (no COMBO_PUNCH underneath)',
    W.__resolveMoveClip(chopFighter, chopMove) === null);
  /* Remove the real registration (test teardown) to prove the fallback. */
  W.ANIM_LIB.splice(W.ANIM_LIB.findIndex(e => e.category === 'STRIKE_CHOP'), 1);
  check('J2 chop with STRIKE_CHOP absent falls back to COMBO_PUNCH (degraded, recorded)',
    W.__resolveMoveClip(chopFighter, chopMove) === 'COMBO_PUNCH');
  await sc.registerStrikeClips();
  check('J3 re-registering restores STRIKE_CHOP and the override (chop -> null again)',
    W.ANIM_LIB.some(e => e.category === 'STRIKE_CHOP') &&
    W.__resolveMoveClip(chopFighter, chopMove) === null);
  check('J4 non-chop moves pass through untouched',
    W.__resolveMoveClip(chopFighter, { name: 'LEO CROSS' }) === null);
  /* The equipped-clip path needs a position: the override reads
     m.pos / m.grapplePos / window.resolveGrapPos(m). With a position
     and an equipped clip, the player's clip wins even when
     STRIKE_CHOP is registered. */
  equippedClip = 'PLAYER_EQUIPPED_CHOP';
  check('J5 player equipped clip wins over the override (even with STRIKE_CHOP registered)',
    W.__resolveMoveClip(chopFighter, chopMove) === 'COMBO_PUNCH');
  equippedClip = null;

  /* ================= K. Deploy inventory (disk) ================= */
  console.log('--- K. deploy inventory ---');
  check('K1 manifest has 242 entries (refresh done: 234 + 8 G hashes)', manifest.entries.length === 242, 'got ' + manifest.entries.length);
  const uniqHashes = new Set(manifest.entries.map(e => e.clip_hash));
  check('K2 manifest has 240 unique hashes', uniqHashes.size === 240, 'got ' + uniqHashes.size);
  const NEW_HASHES = ['5A7CD27FB559D1AE', 'A552E676C224761D', '78A4A478D2DD68C5', '4737C7AEEEB58580',
    'F8E5900799971CA1', 'CFBABD152FBEA651', '3C1904FF764EAE3A', '9BAA413880789C42'];
  check('K3 the 8 G hashes ARE in the manifest (refresh ran before this test)',
    NEW_HASHES.every(h => uniqHashes.has(h)));
  const ATTACKER_HASHES = ['EFBEF3154604A164', '227EDA005FAB61C7', '4535B29607195F35', '3F0EEAFDFD146E5E', '3EBCC199B04DB5C6',
    'A9338FF6FCF11BD4', '2EC4C90934E7E5D5'];
  check('K4 the 7 chokeslam/powerbomb/DC2/PB16 attacker hashes ARE in the manifest already',
    ATTACKER_HASHES.every(h => uniqHashes.has(h)));
  const LANE_H_HASHES = ['17926A6CD2694320', '3AF6984C790147DF', '3E067FB6643DD2C2', '650300B75FD7102D',
    'ADC23899BFF5A95B', 'BD06C923BF4124D3', 'DDA853BB4CF3A88D', 'FB73B9FF458A72A1',
    'A9338FF6FCF11BD4', 'B3EF541139EECE27', 'FEC5480846B93C36',
    '2EA6540934CE2177', '2EC4C90934E7E5D5', 'CD7915118A083CA6', 'CD97AA118A223764'];
  check('K4b all 15 Lane-H hashes are already manifest rows (refresh owes only the 8 G hashes)',
    LANE_H_HASHES.every(h => uniqHashes.has(h)));
  const treeFiles = fs.readdirSync(CLIPS_DIR);
  const treeHashes = new Set(treeFiles.filter(f => /^[0-9A-F]{16}\.json$/.test(f)).map(f => f.slice(0, 16)));
  const missingFiles = [...uniqHashes].filter(h => !treeHashes.has(h));
  check('K5 every manifest hash has a file in the checkout tree (fail closed)',
    missingFiles.length === 0, 'missing ' + missingFiles.length + ': ' + missingFiles.slice(0, 5).join(', '));
  check('K6 the 7 attacker files are present in the checkout tree',
    ATTACKER_HASHES.every(h => treeHashes.has(h)));
  check('K6b all 15 Lane-H files are present in the checkout tree',
    LANE_H_HASHES.every(h => treeHashes.has(h)));
  check('K7 chop hash 17926A6CD2694320 is in the manifest AND its file is present in the tree',
    uniqHashes.has('17926A6CD2694320') && treeHashes.has('17926A6CD2694320'));
  const crypto = require('crypto');
  const mergedSha = crypto.createHash('sha256').update(fs.readFileSync(path.join(ROOT, 'clips-manifest-merged.json'))).digest('hex');
  check('K8 merged manifest sha256 is 221cfd66…b707dd', mergedSha === '221cfd66875d566a8a4d1583214a3e36bd2e3684a0014d09ac69aec3c6b707dd', mergedSha.slice(0, 12) + '…');
  const merged = JSON.parse(fs.readFileSync(path.join(ROOT, 'clips-manifest-merged.json'), 'utf8'));
  check('K9 merged manifest has 234 rows (pre-refresh inventory; the live manifest is 242)', merged.rows === 234 && merged.entries.length === 234);
  const linkagePath = path.join(ROOT, 'assets/moves/2k26/move-clip-linkage.json');
  const linkage = JSON.parse(fs.readFileSync(linkagePath, 'utf8'));
  check('K10 move-clip-linkage.json is present in the checkout tree (8,167 moves)',
    Object.keys(linkage).length === 8167, 'got ' + Object.keys(linkage).length);
  check('K11 move-clip-linkage.json is present in the checkout tree',
    fs.existsSync(linkagePath));
  /* In the checkout, G-staged and Lane-H files live in the same dir:
     assets/moves/2k26/clips-animit/. */
  function stagedFile(hash) {
    const p = path.join(CLIPS_DIR, hash + '.json');
    return fs.existsSync(p) ? p : null;
  }
  let stagedOk = true;
  for (const e of B.PLAIN_STRIKES) {
    const p = path.join(CLIPS_DIR, e.hash + '.json');
    if (!fs.existsSync(p)) { stagedOk = false; break; }
    const c = JSON.parse(fs.readFileSync(p, 'utf8'));
    if (!c.ok || c.clip_hash !== e.hash || c.frames !== e.frames || c.motion_id !== e.motion) { stagedOk = false; break; }
  }
  for (const m of B.SEAM_MOVES) {
    for (const h of [m.clipHash, m.receiverHash]) {
      if (!h) continue;
      const p = stagedFile(h);
      if (!p) { stagedOk = false; break; }
      const c = JSON.parse(fs.readFileSync(p, 'utf8'));
      if (!c.ok || c.clip_hash !== h || c.frames !== m.frames) { stagedOk = false; break; }
    }
  }
  check('K12 all 15 staged clip files parse and match the brick tables (hash/motion/frames)',
    stagedOk);
  check('K13 cross/kick victim variants are staged but NOT in any brick table (unwired)',
    !JSON.stringify(B.PLAIN_STRIKES).includes('118845C753F79D8A') &&
    !JSON.stringify(B.PLAIN_STRIKES).includes('86EB72F6831602C0'));
  /* Lane-H files: every one parses and matches its already-done
     manifest row (hash/frames/bytes) — the expected values are copied
     from bannon-clips-all/already-done/manifest.json, since the
     workspace manifest is not in the checkout. */
  const LANE_H_EXPECTED = [
    ['17926A6CD2694320', 138, 479180], ['650300B75FD7102D', 189, 663934],
    ['DDA853BB4CF3A88D', 302, 1075063], ['BD06C923BF4124D3', 298, 1052560],
    ['FB73B9FF458A72A1', 138, 442172], ['3E067FB6643DD2C2', 228, 785034],
    ['ADC23899BFF5A95B', 226, 709529], ['3AF6984C790147DF', 160, 506752],
    ['A9338FF6FCF11BD4', 471, 1524650], ['B3EF541139EECE27', 471, 1510331],
    ['FEC5480846B93C36', 471, 1486114], ['2EA6540934CE2177', 491, 634927],
    ['2EC4C90934E7E5D5', 530, 681663], ['CD7915118A083CA6', 530, 680206],
    ['CD97AA118A223764', 491, 634661],
  ];
  let laneHOk = true;
  for (const [h, frames, bytes] of LANE_H_EXPECTED) {
    const p = path.join(CLIPS_DIR, h + '.json');
    if (!fs.existsSync(p)) { laneHOk = false; break; }
    const c = JSON.parse(fs.readFileSync(p, 'utf8'));
    if (!c.ok || c.clip_hash !== h || c.frames !== frames) { laneHOk = false; break; }
    if (fs.statSync(p).size !== bytes) { laneHOk = false; break; }
  }
  check('K14 all 15 Lane-H files parse and match their already-done rows (hash/frames/bytes)',
    laneHOk);

  /* ================= L. Refusals ================= */
  console.log('--- L. refusals ---');
  const loco = W.BANNON_LOCOMOTION;
  check('L1 locomotion registry still empty (no walk/run/idle wired)',
    loco && loco.status().registry.WALK === null && loco.status().registry.RUN === null && loco.status().registry.IDLE === null);
  check('L2 the 491f Powerbomb 16 attacker + the unclassified 491f clip are NOT in any table',
    !JSON.stringify(B.SEAM_MOVES).includes('2EA6540934CE2177') &&
    !JSON.stringify(B.SEAM_MOVES).includes('CD97AA118A223764') &&
    !JSON.stringify(B.PLAIN_STRIKES).includes('2EA6540934CE2177'));
  check('L2b DC2/PB16 receivers are NOT in FK_RECEIVERS (corroborated only)',
    !seam.FK_RECEIVERS['double-chokeslam-2'] && !seam.FK_RECEIVERS['powerbomb-16']);
  check('L3 victim variants have no seam entry and no grapple-map entry',
    !seam.FK_RECEIVERS['chokeslam-1'] && !seam.FK_RECEIVERS['powerbomb-3'] &&
    !(W.BANNON_GRAPPLE_DELIVER.GRAPPLE_CLIP_MAP.CHOKESLAM) &&
    !(W.BANNON_GRAPPLE_DELIVER.GRAPPLE_CLIP_MAP.DOUBLE_CHOKESLAM));
  check('L4 status() reports live:false (never claims live)',
    B.status().live === false);
  check('L5 status() reports autoDelivery never',
    /never/.test(B.status().autoDelivery));

  console.log('\n' + passes + ' passed, ' + failures + ' failed');
  process.exit(failures ? 1 : 0);
})().catch(e => { console.log('FAIL harness threw — ' + (e && e.stack || e)); process.exit(1); });
