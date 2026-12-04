/* Headless chain test for the spliced anim-live engine.
   REPO VARIANT — runs from a repo checkout (the merge-424 job on the VM).
   Same checks as the workspace original
   (bannon-animations-live/test_anim_live_chain.cjs), adapted
   only in where its inputs come from:
   - ENGINE: <repo-root>/BANNON_v150.html (the rebuilt engine, in place)
   - manifest + clip JSONs: <repo-root>/assets/moves/2k26/clips-animit/
   - joint hashes: <repo-root>/assets/moves/2k26/clip-joint-hashes.json
     (the file the clips brick itself fetches — more faithful than the
     workspace test's skeleton-derived hashes)
   Loads the 8 spliced script bodies from the engine in a node vm with
   stubbed window / THREE / fetch (local clip JSONs), then:
   - registerAll() registers 27 decoded moves, refuses the 8 defs-only
   - fire('coup-de-grace-2', Finn, Cass) plays attacker + receiver
   - fire('middle-rope-bomaye') refuses (defs-only, never faked)
   - seam.resolve('coup-de-grace-2') is ok, clipHash 3F4D42E950B75DE4
   This proves the CHAIN headless. It is NOT a live match — live still needs
   the deploy step (see the record). */
'use strict';
const fs = require('fs');
const path = require('path');
const vm = require('vm');
const KIT = __dirname;
const ROOT = path.resolve(KIT, '..', '..', '..');
const ASSETS = path.join(ROOT, 'assets', 'moves', '2k26');
const ENGINE = fs.readFileSync(path.join(ROOT, 'BANNON_v150.html'), 'utf8');

let failures = 0;
function check(name, cond, detail) {
  console.log((cond ? 'PASS' : 'FAIL') + ' ' + name + (detail != null ? ' — ' + detail : ''));
  if (!cond) failures++;
}
/* --- stubs --- */
const jointHashesFile = JSON.parse(fs.readFileSync(path.join(ASSETS, 'clip-joint-hashes.json'), 'utf8'));
const jointHashes = jointHashesFile.hash_to_joint || jointHashesFile;
const manifest = JSON.parse(fs.readFileSync(path.join(ASSETS, 'clips-animit', 'clips-manifest.json'), 'utf8'));
function fetchStub(url) {
  let data = null;
  if (String(url).includes('clips-manifest.json')) data = manifest;
  else if (String(url).includes('clip-joint-hashes.json')) data = { hash_to_joint: jointHashes };
  else if (String(url).includes('move-clip-linkage.json')) data = {};
  else if (String(url).includes('nonmove-motion-clips.json')) data = {};
  else if (String(url).includes('clips-animit/')) {
    const h = String(url).split('/').pop().replace('.json', '');
    const p = path.join(ASSETS, 'clips-animit', h + '.json');
    if (fs.existsSync(p)) data = JSON.parse(fs.readFileSync(p, 'utf8'));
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

const played = [];
function makeFighter(name) {
  return { name, id: name.toLowerCase().replace(/[^a-z]/g, '_'), finisherSlot: null,
    playAnimClip(animKey, opts) { played.push({ fighter: name, animKey }); return; } };
}
const windowObj = {
  ANIM_LIB: [],
  BANNON_CLIPS2K26_ENABLED: true,
  console, fetch: fetchStub,
  THREE: { Quaternion, Vector3, AnimationClip, QuaternionKeyframeTrack: Track, VectorKeyframeTrack: Track },
  Fighter: function Fighter() {},
};
const documentStub = { getElementById: () => null, createElement: () => ({ style: {}, appendChild: () => {}, querySelector: () => null }), addEventListener: () => {}, body: { appendChild: () => {} } };
windowObj.Fighter.prototype = { startAttack(mv) { played.push({ fighter: 'proto', mv }); } };
const sandbox = { window: windowObj, console, setTimeout, Promise, THREE: windowObj.THREE, document: documentStub, fetch: fetchStub };
sandbox.window.window = windowObj;
sandbox.window.document = documentStub;
vm.createContext(sandbox);

/* The clips brick (v1.1.0) lives in the base engine, before the spliced
   section — load it first, then the 8 spliced scripts in order. */
const CLIPS_MARKER = '<!-- BANNON · 2K26 CLIPS';
{
  const a = ENGINE.indexOf(CLIPS_MARKER);
  check('clips brick marker present', a >= 0);
  const s0 = ENGINE.indexOf('<script>', a);
  const s1 = ENGINE.indexOf('</script>', s0);
  try { vm.runInContext(ENGINE.slice(s0 + 8, s1), sandbox, { filename: 'BANNON_CLIPS2K26.js' }); console.log('PASS loaded BANNON_CLIPS2K26'); }
  catch (e) { console.log('FAIL loaded BANNON_CLIPS2K26 — ' + e.message); failures++; }
}

/* Extract the 8 spliced scripts, in order, from the engine. */
const MARKERS = ['BANNON_MATCH_ENGINES', 'BANNON_COMEBACKS_MULTIMAN', 'BANNON_DIVING_FINISHERS', 'BANNON_MOVESET_CREATOR', 'BANNON_TOBANNONCLIP_FIX', 'BANNON_PAIRED_PLAY_FIX', 'BANNON_MOVE_EXECUTION_SEAM', 'BANNON_ANIM_LIVE'];
for (const m of MARKERS) {
  const marker = '<!-- BANNON · ' + m + ' -->';
  const a = ENGINE.indexOf(marker);
  check('marker present in spliced engine: ' + m, a >= 0);
  if (a < 0) continue;
  const s0 = ENGINE.indexOf('<script>', a);
  const s1 = ENGINE.indexOf('</script>', s0);
  const body = ENGINE.slice(s0 + 8, s1);
  try { vm.runInContext(body, sandbox, { filename: m + '.js' }); console.log('PASS loaded ' + m + ' (' + body.length + ' B)'); }
  catch (e) { console.log('FAIL loaded ' + m + ' — ' + e.message); failures++; }
}
const W = sandbox.window;
check('seam loaded', !!W.BANNON_MOVE_EXECUTION_SEAM);
check('clips brick loaded', !!W.BANNON_CLIPS2K26);
check('anim-live loaded', !!W.BANNON_ANIM_LIVE);
check('moveset creator loaded', !!W.BANNON_MOVESET_CREATOR);
check('diving loaded', !!W.BANNON_DIVING_FINISHERS);
check('comebacks loaded', !!W.BANNON_COMEBACKS_MULTIMAN);
check('match engines loaded', !!W.BANNON_MATCH_ENGINES);
check('retarget fix loaded', !!W.BANNON_TOBANNONCLIP_FIX);
check('paired fix loaded', !!W.BANNON_PAIRED_PLAY_FIX);
if (failures) { console.log('ABORT — ' + failures + ' failures loading'); process.exit(1); }

(async () => {
  const res = W.BANNON_MOVE_EXECUTION_SEAM.resolve('coup-de-grace-2', { needReceiver:true });
  check('seam.resolve coup-de-grace-2 ok', res && res.ok === true, res && (res.reason || res.clipHash));
  check('CDG2 clipHash is 3F4D42E950B75DE4', res && res.clipHash === '3F4D42E950B75DE4', res && res.clipHash);
  check('CDG2 receiver is 44702D8ACFA6B6F9', res && res.receiver && res.receiver.clipHash === '44702D8ACFA6B6F9', res && res.receiver && res.receiver.clipHash);

  const reg = await W.BANNON_ANIM_LIVE.registerAll();
  console.log('registerAll detail:', JSON.stringify(reg, null, 1).slice(0, 1200));
  check('registerAll attempted 27 decoded moves', reg && reg.attempted === 27, reg && ('attempted=' + reg.attempted));
  check('registerAll registered 27', reg && reg.registered === 27, reg && ('registered=' + reg.registered));
  check('ANIM_LIB holds 27 MOD_ entries', W.ANIM_LIB.filter(e => String(e.category).indexOf('MOD_') === 0).length === 27,
    'MOD_ entries=' + W.ANIM_LIB.filter(e => String(e.category).indexOf('MOD_') === 0).length);

  const finn = makeFighter('Finn Balor'), cass = makeFighter('Big Cass');
  played.length = 0;
  const fired = await W.BANNON_ANIM_LIVE.fire('coup-de-grace-2', finn, cass, {});
  check('fire CDG2 ok', fired && fired.ok === true, fired && fired.reason);
  check('fire CDG2 receiver played', fired && fired.receiverPlayed === true);
  check('attacker playAnimClip called with MOD_coup-de-grace-2',
    played.some(p => p.fighter === 'Finn Balor' && p.animKey === 'MOD_coup-de-grace-2'), JSON.stringify(played));
  check('receiver playAnimClip called with MOD_coup-de-grace-2',
    played.some(p => p.fighter === 'Big Cass' && p.animKey === 'MOD_coup-de-grace-2'), JSON.stringify(played));

  const refused = await W.BANNON_ANIM_LIVE.fire('middle-rope-bomaye', finn, cass, {});
  check('defs-only Middle Rope Bomaye refused, never faked', refused && refused.ok === false, refused && refused.reason);

  const st = W.BANNON_ANIM_LIVE.status();
  check('status reports live:false (honest — not deployed yet)', st.live === false);
  check('status lists 8 defs-only moves', st.movesDefsOnly && st.movesDefsOnly.length === 8, (st.movesDefsOnly || []).join(','));
  check('startAttack patch attempted', W.BANNON_ANIM_LIVE.patchStartAttack().ok === true);

  console.log(failures === 0 ? 'ALL HEADLESS CHAIN CHECKS PASSED' : failures + ' FAILURES');
  process.exit(failures === 0 ? 0 : 1);
})().catch(e => { console.log('FAIL harness threw: ' + (e && e.stack || e)); process.exit(1); });
