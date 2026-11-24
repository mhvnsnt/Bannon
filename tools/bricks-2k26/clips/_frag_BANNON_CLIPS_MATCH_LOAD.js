/* ============================================================================
   BANNON_CLIPS_MATCH_LOAD — real clips in the match (lane B, v1.0.0)
   The delta on top of the anim-live kit (Bucket C) + the FIXES bucket.
   Splice order: LAST — after splice_anim_live.py, splice_playability.py
   and splice_performance_fixes.py. Installs after BANNON_ANIM_LIVE,
   BANNON_ANIM_LIVE_STRIKE_CLIPS, BANNON_GRAPPLE_DELIVER and
   BANNON_LOCOMOTION (marker guard in the splice script enforces this).

   ---------------------------------------------------------------------------
   WHAT WAS ALREADY STAGED (reconciled first — not re-authored here)
   ---------------------------------------------------------------------------
   * registerAll() at match load: ALREADY staged. The FIXES strike-clips
     brick (ANIM_LIVE v1.1, _frag_BANNON_ANIM_LIVE_STRIKE_CLIPS.js)
     wraps window.startFight and calls live.registerAll() +
     registerStrikeClips() when a match starts. This brick does NOT
     re-author that hook — it adds an INDEPENDENT second hook (same
     wrap, idempotent, coexists) so the registration survives even if
     the strike-clips brick is absent or its install is retried, and it
     extends the match-load call to registerPlainStrikes() below.
     registerAll() itself is never called by the anim-live shim alone.
   * 8 stock strike clips (chop 4662 etc.): staged in the strike-clips
     brick, wired to corner/running/apron/grounded branches. Not
     re-authored here.
   * Locomotion skeleton: staged in _frag_BANNON_LOCOMOTION.js — root
     motion math proven on the real powerbomb clip, refuses gracefully
     with no loco clip resident. Not re-authored here; see §"still
     refused" below.

   ---------------------------------------------------------------------------
   2K26-CODE GROUNDING (owner standing order 2026-11-23: cite the actual
   2K26 file/evidence, or mark it NOT IN HAND).
   ---------------------------------------------------------------------------
   * SPINEBUSTER — CITED, ALREADY-DONE (Lane E selective decode,
     bannon-clips-all/priority-2k26.md §2 + §7.1; staged copies in
     bannon-playtest-fixes-staging/G-sourcing/staged/2k26-priority/,
     byte-identical to bannon-clips-all/decoded-select/landed/).
     Motion 50179 "Spinebuster 4", bank MotionArea_50000_50369.clips:
     attacker 5A7CD27FB559D1AE (313f @60, 73 tracks), receiver
     A552E676C224761D (313f @60, 73 tracks). Receiver FK-EVIDENCED by
     the same fk_paired.py method that reproduces the CDG2 receiver
     numbers exactly (CDG2 receiver hips<30 cm 88.8% measured vs 89%
     in the seam): spinebuster receiver starts standing (hips 1.02 m),
     ends flat (0.12 m), hips below 30 cm 58.8% of frames, spine
     horizontal 61.7%; slot solve apex f100 (1.62 m), impact f126
     (6.5 m/s down, hips 0.52 m), static slot (+0.184, +0.279) m.
     Weaker than CDG2's 89%/94% — expected: a spinebuster victim is
     held aloft through the lift phase before the slam.
   * SIX PLAIN STRIKES — CITED, ALREADY-DONE (same Lane E decode,
     priority-2k26 §7.3; same staged dir):
     Quick Jab 40034 78A4A478D2DD68C5 (63f, 1.05 s, 73tr);
     Right Cross 40046 4737C7AEEEB58580 (241f, 4.02 s, 73tr);
     Boxing Hook 1 40001 F8E5900799971CA1 (183f, 3.05 s, 73tr);
     European Uppercut 6 50038 CFBABD152FBEA651 (291f, 4.85 s, 73tr);
     Roundhouse Kick 12 40031 3C1904FF764EAE3A (211f, 3.52 s, 73tr);
     Repeating Low Kick 50449 9BAA413880789C42 (396f, 6.60 s, 26tr).
     All q-dev <= 3.3e-16, finite, lengths match (Lane E verification).
   * CONTACT WINDOWS — MEASURED in this lane from the staged clip
     JSONs (not guessed): only J_Root / J_Hips carry translations, so
     contact is read off ROTATIONS — the striking chain's summed
     angular speed (deg/frame) and the striking joint's max deviation
     from its frame-0 orientation. The contact frame is the
     angular-speed peak NEAREST the max-deviation frame (the two
     signals agree within ~10f); the deviation frame is what separates
     the strike peak from the wind-up peak (hook arm-raise f24,
     roundhouse chamber f29) and from later repeats (low kick kicks
     #2–4). The window is [contact-12f, contact+24f]
     (0.2 s wind-up + 0.4 s follow-through = 36f = 0.60 s @60).
       jab        contact f23 (angular peak 11.8 deg/f) — plays WHOLE
                  (63f, 1.05 s; the only short one, no slice).
       cross      contact f34 (angular peak 34.0 deg/f AND elbow max
                  deviation 99.1 deg at f34; root step peaks f25) —
                  window [22, 58].
       hook       contact f50 (angular peak 31.8 deg/f at f50, elbow
                  max deviation 49.0 deg at f51; root step peaks f44,
                  root travels 1.40 m) — window [38, 74].
       uppercut   contact f31 (angular peak 26.9 deg/f at f30, elbow
                  max deviation 82.6 deg at f32; root near-stationary,
                  0.04 m net) — window [19, 55].
       roundhouse contact f40 (knee max deviation 71.7 deg at f37,
                  angular peak 31.9 deg/f at f44; root peak 475 cm/s
                  at f31) — window [28, 64].
       low kick   contact f64 (FIRST kick: knee max deviation 68.3 deg
                  at f59, angular peak 31.0 deg/f at f69) — window
                  [52, 88]. The clip REPEATS (angular peaks f69, f124,
                  f197, f278 — four kicks); the window isolates kick #1.
                  Kicks 2–4 are not played.
     The hit itself still lands on the engine's own timing (the
     strike-window brick, 75/75 at sdt 0.090); the sliced clip is the
     visual layer on top. If the fist and the hit do not read together
     on the phone, the window's 12f pre-contact offset is the knob.
     The hook's 1.40 m root step does NOT travel the fighter: the
     anim-live path skips J_Root position ("root motion = group") and
     nothing consumes it — the engine's attack lunge covers the
     closing distance, as it does for every mod clip today.
   * 26-TRACK — MEASURED, question ANSWERED for the wiring (not left
     open): a 26-track clip is the FULL core skeleton minus fingers.
     Low Kick + Chokeslam 1 carry hips, spine1/2, chest, neck, head,
     clavicles, shoulders, elbows, wrists, legs, knees, feet, toes
     (+ vector / J_Root / J_anim_origin). Missing vs 73-track: the 44
     finger tracks + J_Dock / J_Opponent / J_FootIK / J_Cam helpers.
     buildThreeClip() iterates the bones present, so a 26-track clip
     builds and plays; fingers stay in guard/bind pose (invisible at
     match distance). Low Kick wires normally. Chokeslam 1's blocker
     is ONLY its receiver evidence (see below), not its track count.
     One bone hash per clip (9A7CE19BAA54C278 in 73-track clips,
     4914E7A0F409752C in 26-track) is unmapped in
     clip-joint-hashes.json and is skipped by buildThreeClip, as usual.
   * DOUBLE CHOKESLAM 2 + POWERBOMB 16 — CITED, ALREADY-DONE (Lane H,
     bannon-clips-all/already-done-sourcing.md §1; repo since PR #231,
     pulled from the live server, staged in
     bannon-clips-all/already-done/clips/). CORRECTION to the earlier
     record: the "banks not in hand" blocker was wrong — the banks
     (MotionArea_01000_01300.clips, MotionArea_11750_11800.clips) were
     decoded back in PR #231 from bakedfile01; the files were never in
     the sandbox, but they were in the repo. Attackers FK-verified:
     Double Chokeslam 2 A9338FF6FCF11BD4 (471f, 73tr, hips 1.06→0.99 m,
     stays up, root travel 2.515 m); Powerbomb 16 2EC4C90934E7E5D5
     (530f, 26tr, hips 1.03→0.99 m). Both land ATTACKER-ONLY. Their
     receivers are CORROBORATED ONLY, so NO FK_RECEIVERS entries:
     DC2 has TWO receiver candidates (B3EF541139EECE27 hips<30 cm
     12.7%, spine-horiz 18.9%; FEC5480846B93C36 16.6%, 20.8% — neither
     passes the strict CDG2 rule) and is 1 attacker + 2 victims, which
     the seam's one-receiver-per-move model cannot even express yet —
     a two-victim delivery design is owed on top of the eye-check.
     PB16's 530f receiver candidate CD7915118A083CA6 (hips 0.55→0.13 m,
     ends flat, apex f306 1.94 m, impact f325 7.9 m/s, hips<30 cm
     32.6%, spine-horiz 55.8%) does NOT start standing, so it fails
     the strict CDG2 rule's first leg; slot gap −0.43 m is the weakest
     in this lane. The 491f PB16 attacker 2EA6540934CE2177 is NOT
     wired: its 491f pair clip CD97AA118A223764 is UNCLASSIFIED (ends
     standing — not a receiver), eye-check owed.
   * 8 STOCK STRIKE CLIPS — CITED, ALREADY-DONE (Lane H, same source:
     repo PR #231, pulled from the live server). CORRECTION to the
     fixes record: they are wired-in-code only — registerStrikeClips()
     registers 0/8 in-sandbox only because the files were never in the
     sandbox. With the Lane H staged files in hand they register 8/8
     in-sandbox (proven by this lane's test). They count as WIRED only
     once the live fetch proves 8/8 registered on the live build.
   * CHOKESLAM 1/2/4 + POWERBOMB 3/9 — CITED, attacker-only
     (priority-2k26 §7.2): attacker hashes EFBEF3154604A164 (381f,
     26tr), 227EDA005FAB61C7 (369f, 73tr), 4535B29607195F35 (389f,
     73tr), 3F0EEAFDFD146E5E (411f, 73tr), 3EBCC199B04DB5C6 (465f,
     73tr). Their receivers are CORROBORATED ONLY (victim hips <30 cm
     37% / 35% / 11% / 24% / 37%) — they do NOT pass the strict CDG2
     receiver rule, so NO FK_RECEIVERS entry is added for any of
     them. They land as seam moves (attacker-only); fire() with
     needReceiver refuses, exactly like the scoop-slam today. A render
     eye-check is owed before any receiver entry. Powerbomb 9: only
     the 465f pair lands as the move; the 8 segment variants stay out
     of the seam (reference only).
   * STRIKE_MAP move names — CITED from the engine itself
     (combined-proof BANNON_v150.html, STRIKE_MAP): jab neutral
     'FIRE JAB', fwd 'PISTON JAB'; cross neutral 'LEO CROSS'; cross
     down 'BODY HOOK'; jab up 'LEAD UPPERCUT'; cross up 'RIGHT RIP';
     kick neutral 'BODY KICK', up 'HEAD KICK'; kick down 'LOW KICK'.
     The plain-clip wiring below uses EXACT names only — a clip never
     stands in for a different-shaped move ('SUPERMAN PUNCH',
     'SPINNING BACKFIST', 'PUSH KICK', 'SPIN HOOK KICK' and the other
     13 unwired STRIKE_MAP moves keep the procedural pose +
     strike-window brick). Never a chop for a jab.
   * IDLE — the baked clip in live assets/moves/clips/core.json
     (IDLE, dur 4 s, 24 keys, 19 pose joints, 52 Mixamo bone tracks —
     audit C1). It is driven here through the STUDIO path
     (studioApplyClipPose), which is the route the engine actually
     supports for every rig: the 19-joint pose layer reaches the body
     through the aim retarget on any skeleton, where the mixer path
     would need J_* tracks (2K GLBs only) or Mixamo tracks (Tripo
     only). The Brick-53 setState bridge (idle→IDLE, looped) is
     turned ON by default as well, so any ANIM_LIB IDLE entry a later
     clip provides also plays; this brick deliberately does NOT
     register a second IDLE entry into ANIM_LIB — one authority for
     idle, the studio drive, no double-drive.
   * CHOP — the combat map (assets/moves/combat_clip_map.json) maps
     KNIFE-EDGE CHOP to COMBO_PUNCH (score 7, weak match — audit D2).
     The real chop clip is 2K26 motion 4662 'Reach - Chop',
     hash 17926A6CD2694320, 138f @60 (clips-manifest.json; the ONLY
     2K26 clip proven live in a match, clipCatalog L88189). The
     strike-clips brick already plays it as STRIKE_CHOP through the
     mixer. This brick stops the STUDIO layer playing COMBO_PUNCH
     underneath it (see installChopOverride).
   * NOT IN HAND, stated plainly: 2K26's gameplay source (grapple
     state machine, hit detection, input buffering, locomotion state
     machine, camera/bloom) — no public decompiled 2K26 gameplay code
     exists anywhere (Lane G §4: 0 GitHub repos for "WWE 2K26
     decompile"; recomp projects exist only for 2K14 / SvR 2009 /
     WWE '12 / 2K15, other games entirely). The fixes ground
     themselves in the engine's own contracts, as before.
   ---------------------------------------------------------------------------
   WHAT THIS BRICK DOES
   ---------------------------------------------------------------------------
   1. Match load (independent guarantee): wraps window.startFight —
      after the original, sets useAnimBridge=true on both fighters,
      and calls live.registerAll() + registerStrikeClips() (if the
      strike-clips brick is present) + registerPlainStrikes().
      Fire-and-forget; failures are recorded, never fatal.
   2. Bridge default-on: Fighter.prototype.useAnimBridge = true, so
      every fighter spawned anywhere (match, menu practice) has the
      Brick-53 setState bridge on. Per-instance values still win, so
      the Brick-53 UI toggle keeps working.
   3. IDLE looped at idle (studio path): wraps
      Fighter.prototype.updateProcedural — after the original, while
      state is 'idle' and STUDIO.clips.IDLE is resident, drives
      studioApplyClipPose(this, IDLE, phase, 1) with phase looping at
      the clip's own rate. Weight 1 is explicit: the default
      clipFadeWeight would zero the pose at every loop seam (phase 0
      and 1). If IDLE is absent, one refusal is recorded and the
      procedural guard stands — never a fake idle.
   4. Spinebuster in the seam + grapple map: adds move 'spinebuster-4'
      (status decoded, primary 5A7CD27FB559D1AE) and
      FK_RECEIVERS['spinebuster-4'] (receiver A552E676C224761D, 313f,
      basis per §7.1), wraps seam.resolve for the eight new move ids
      only (the seam's VERIFIED set is closure-internal with no
      setter, so the wrapper is the mechanism — same pattern as the
      engine's own AKI_PIN / VARIANT_PIN wrappers on
      __resolveMoveClip), and sets
      BANNON_GRAPPLE_DELIVER.GRAPPLE_CLIP_MAP.SPINEBUSTER =
      'spinebuster-4' on the live object, so the grapple-deliver
      brick's mapFor('SPINEBUSTER') resolves it the first time a
      grapple position maps to a paired clip. Delivery itself is
      unchanged: ZONE → grappleDeliver, hold ends only on ZONE or a
      struggle-out — NO auto-delivery, ever.
      Also adds attacker-only seam moves chokeslam-1/2/4,
      powerbomb-3/9, double-chokeslam-2 and powerbomb-16 (no
      receivers, no grapple-map entries).
   5. Six plain strikes: registerPlainStrikes() builds each clip
      through the same buildThreeClip path as the mod moves, slices
      the five long ones to their contact windows (jab plays whole),
      registers them in ANIM_LIB under PLAIN_ keys, and wires
      startAttack (outermost wrapper — the strike brick's wrapper is
      inside it; the tables are disjoint by construction, asserted
      in the test) so the nine wired STRIKE_MAP moves play real
      2K26 clips.
   6. Chop: wraps window.__resolveMoveClip (outermost, chaining like
      AKI_PIN) — a KNIFE-EDGE CHOP* move returns null (no studio
      capture) while STRIKE_CHOP is registered in ANIM_LIB, so the
      studio layer plays no wrong capture under the real chop clip.
      The player's own equipped clip still wins (fall through to the
      original), and if STRIKE_CHOP failed to register the original
      COMBO_PUNCH mapping stands as the degraded fallback, recorded.
   Depends on: BANNON_ANIM_LIVE (buildThreeClip / playOn /
   registerAll), BANNON_MOVE_EXECUTION_SEAM, BANNON_CLIPS2K26
   (loadClipAnim), BANNON_GRAPPLE_DELIVER (grapple map),
   BANNON_ANIM_LIVE_STRIKE_CLIPS (registerStrikeClips, optional).
   If any is absent, install() records the blocker and the rest
   still installs; nothing is faked.
   ========================================================================== */
(function(){
'use strict';

/* --- Tables: every hash, frame count and window measured, see header. --- */
var PLAIN_STRIKES = [
  { key:'PLAIN_JAB',        motion:40034, name:'Quick Jab',            hash:'78A4A478D2DD68C5', frames:63,  fps:60, tracks:73, window:null,                 moves:['FIRE JAB','PISTON JAB'] },
  { key:'PLAIN_CROSS',      motion:40046, name:'Right Cross',          hash:'4737C7AEEEB58580', frames:241, fps:60, tracks:73, window:{ startF:22, endF:58,  contactF:34 }, moves:['LEO CROSS'] },
  { key:'PLAIN_HOOK',       motion:40001, name:'Boxing Hook 1',        hash:'F8E5900799971CA1', frames:183, fps:60, tracks:73, window:{ startF:38, endF:74,  contactF:50 }, moves:['BODY HOOK'] },
  { key:'PLAIN_UPPERCUT',   motion:50038, name:'European Uppercut 6',  hash:'CFBABD152FBEA651', frames:291, fps:60, tracks:73, window:{ startF:19, endF:55,  contactF:31 }, moves:['LEAD UPPERCUT','RIGHT RIP'] },
  { key:'PLAIN_ROUNDHOUSE', motion:40031, name:'Roundhouse Kick 12',   hash:'3C1904FF764EAE3A', frames:211, fps:60, tracks:73, window:{ startF:28, endF:64,  contactF:40 }, moves:['BODY KICK','HEAD KICK'] },
  { key:'PLAIN_LOW_KICK',   motion:50449, name:'Repeating Low Kick',    hash:'9BAA413880789C42', frames:396, fps:60, tracks:26, window:{ startF:52, endF:88,  contactF:64 }, moves:['LOW KICK'] }
];
/* STRIKE_MAP moves with NO real clip — procedural pose + strike-window
   brick, deliberately. Never a chop for a jab, never a cross for a
   superman punch. 14 unique names: 25 STRIKE_MAP entries - 9 wired
   - 2 duplicate names (LEAD ELBOW, SPINNING ELBOW appear twice). */
var UNWIRED_STRIKE_MAP = ['LIVER SHOT','LEAD BACKFIST',
  'SUPERMAN PUNCH','SPINNING BACKFIST','PUSH KICK','SPIN HOOK KICK',
  'SAG KNEE','HEAD KNEE','BODY KNEE','FLYING KNEE','SPINNING ELBOW',
  'LEAD ELBOW','UP ELBOW','DESCENDING ELBOW'];
/* (BODY HOOK is wired to PLAIN_HOOK — it is not in the unwired list.) */

/* New seam moves (priority-2k26 §7.1/§7.2). receiverHash null means
   attacker-only: corroborated, NOT FK-evidenced — no receiver entry. */
var SEAM_MOVES = [
  { id:'spinebuster-4', move:'Spinebuster 4', motion:50179, clipHash:'5A7CD27FB559D1AE', receiverHash:'A552E676C224761D', frames:313,
    category:'signature', launchSpot:'standing', targetState:'grappled', route:'lane-e-selective-decode',
    basis:'FK profile: starts standing (hips 1.02 m), ends flat (0.12 m), hips below 30 cm 58.8% of frames, spine horizontal 61.7%; impact f126 by receiver-hips max downward velocity (6.5 m/s); slot (+0.184, +0.279) m' },
  { id:'chokeslam-1', move:'Chokeslam 1', motion:50199, clipHash:'EFBEF3154604A164', receiverHash:null, frames:381,
    category:'signature', launchSpot:'standing', targetState:'grappled', route:'lane-e-selective-decode',
    recvCite:'priority-2k26 §7.2', basis:null },
  { id:'chokeslam-2', move:'Chokeslam 2', motion:50378, clipHash:'227EDA005FAB61C7', receiverHash:null, frames:369,
    category:'signature', launchSpot:'standing', targetState:'grappled', route:'lane-e-selective-decode',
    recvCite:'priority-2k26 §7.2', basis:null },
  { id:'chokeslam-4', move:'Chokeslam 4', motion:50552, clipHash:'4535B29607195F35', receiverHash:null, frames:389,
    category:'signature', launchSpot:'standing', targetState:'grappled', route:'lane-e-selective-decode',
    recvCite:'priority-2k26 §7.2', basis:null },
  { id:'powerbomb-3', move:'Powerbomb 3', motion:50005, clipHash:'3F0EEAFDFD146E5E', receiverHash:null, frames:411,
    category:'finisher', launchSpot:'standing', targetState:'grappled', route:'lane-e-selective-decode',
    recvCite:'priority-2k26 §7.2', basis:null },
  { id:'powerbomb-9', move:'Powerbomb 9', motion:50079, clipHash:'3EBCC199B04DB5C6', receiverHash:null, frames:465,
    category:'finisher', launchSpot:'standing', targetState:'grappled', route:'lane-e-selective-decode',
    recvCite:'priority-2k26 §7.2', basis:null },
  { id:'double-chokeslam-2', move:'Double Chokeslam 2', motion:1294, clipHash:'A9338FF6FCF11BD4', receiverHash:null, frames:471,
    category:'signature', launchSpot:'standing', targetState:'grappled', route:'lane-h-already-done (repo PR #231)',
    recvCite:'already-done-sourcing.md §1 (two receiver candidates, neither passes the strict CDG2 rule; 1 attacker + 2 victims needs a two-victim delivery design)', basis:null },
  { id:'powerbomb-16', move:'Powerbomb 16', motion:11753, clipHash:'2EC4C90934E7E5D5', receiverHash:null, frames:530,
    category:'finisher', launchSpot:'standing', targetState:'grappled', route:'lane-h-already-done (repo PR #231)',
    recvCite:'already-done-sourcing.md §1 (530f receiver candidate does not start standing — fails the strict CDG2 rule first leg; slot gap -0.43 m)', basis:null }
];
var SEAM_MOVES_BY_ID = {};
SEAM_MOVES.forEach(function(m){ SEAM_MOVES_BY_ID[m.id] = m; });

var CHOP_HASH = '17926A6CD2694320'; /* motion 4662 'Reach - Chop' — stock strike brick's STRIKE_CHOP */

var installed = { bridgeDefault:false, matchLoad:false, idleDrive:false, seamMoves:false, grappleMap:false, startAttack:false, chopOverride:false };
var registered = {};   /* PLAIN_ key -> { clipHash, motion, frames, duration, sliced } */
var refusals = [];
var idleRefusalLogged = false;

function animLive(){
  try{ return (typeof window !== 'undefined') ? window.BANNON_ANIM_LIVE : null; }
  catch(e){ return null; }
}
function seam(){
  try{ return (typeof window !== 'undefined') ? window.BANNON_MOVE_EXECUTION_SEAM : null; }
  catch(e){ return null; }
}
function animLib(){
  if (typeof window === 'undefined') return null;
  window.ANIM_LIB = window.ANIM_LIB || [];
  return window.ANIM_LIB;
}
function strikeChopRegistered(){
  var lib = animLib();
  if (!lib) return false;
  for (var i = 0; i < lib.length; i++){
    if (lib[i] && lib[i].category === 'STRIKE_CHOP') return true;
  }
  return false;
}

/* --- Slice a built THREE clip to a contact window -------------------------
   Trims every track to [startF, endF] (frames @ fps), re-bases times so
   the slice starts at t=0, and keeps the edge keys just outside the
   window (pre-key at t=0, post-key at t=duration) so the pose does not
   snap from bind at either end. Tracks with fewer than 2 keys in the
   window are dropped and counted. Works on real THREE tracks and on
   the node-test stub tracks alike: new tracks are built with the
   track's own constructor. */
function sliceClip(built, win, THREE_){
  var fps = built.fps || 60;
  var t0 = win.startF / fps, t1 = win.endF / fps;
  var dur = t1 - t0;
  var tracks = [], dropped = 0;
  (built.clip.tracks || []).forEach(function(tr){
    var times = tr.times, values = tr.values;
    if (!times || !times.length || !values || !values.length){ dropped++; return; }
    var per = Math.round(values.length / times.length);
    if (per < 1){ dropped++; return; }
    var idx = [], pre = -1, post = -1;
    for (var i = 0; i < times.length; i++){
      if (times[i] < t0 - 1e-6) pre = i;
      else if (times[i] > t1 + 1e-6){ post = i; break; }
      else idx.push(i);
    }
    if (idx.length === 0 && pre < 0 && post < 0){ dropped++; return; }
    var nt = [], nv = [];
    function pushKey(srcI, t){
      nt.push(t);
      for (var k = 0; k < per; k++) nv.push(values[srcI * per + k]);
    }
    if (pre >= 0) pushKey(pre, 0);
    else if (idx.length) pushKey(idx[0], 0);
    idx.forEach(function(srcI){ pushKey(srcI, times[srcI] - t0); });
    if (post >= 0) pushKey(post, dur);
    else if (idx.length) pushKey(idx[idx.length - 1], dur);
    if (nt.length < 2){ dropped++; return; }
    var Ctor = tr.constructor;
    try{
      tracks.push(new Ctor(tr.name, nt, nv));
    }catch(e){
      dropped++;
    }
  });
  var name = (built.clip.name || 'PLAIN') + '_slice_f' + win.startF + '_' + win.endF;
  var clip = null;
  try{
    if (THREE_ && THREE_.AnimationClip) clip = new THREE_.AnimationClip(name, dur, tracks);
    else clip = { name:name, duration:dur, tracks:tracks };
  }catch(e){
    clip = { name:name, duration:dur, tracks:tracks };
  }
  return { clip:clip, name:name, frames:(win.endF - win.startF + 1), duration:dur, tracks:tracks.length, dropped:dropped };
}

/* --- Register the six plain strikes (PLAIN_ keys) ------------------------ */
function registerPlainStrikes(){
  var live = animLive();
  if (!live || !live.buildThreeClip){
    var r0 = { ok:false, reason:'anim-live shim missing — BANNON_ANIM_LIVE.buildThreeClip not found' };
    refusals.push({ move:'registerPlainStrikes', reason:r0.reason });
    return Promise.resolve(r0);
  }
  var THREE_ = null;
  try{ THREE_ = (typeof window !== 'undefined') ? window.THREE : (typeof THREE !== 'undefined' ? THREE : null); }catch(e){}
  var chain = Promise.resolve([]);
  var out = [];
  PLAIN_STRIKES.forEach(function(entry){
    chain = chain.then(function(){
      return live.buildThreeClip(entry.hash).then(function(bc){
        if (!bc || !bc.ok){
          refusals.push({ move:entry.key, reason:(bc && bc.reason) || 'clip build failed for ' + entry.hash });
          out.push({ ok:false, key:entry.key, motion:entry.motion, reason:(bc && bc.reason) || 'clip build failed' });
          return out;
        }
        var clipToRegister = bc.clip, sliced = null, duration = bc.duration;
        if (entry.window){
          sliced = sliceClip(bc, entry.window, THREE_);
          if (!sliced || !sliced.clip || !sliced.tracks){
            refusals.push({ move:entry.key, reason:'contact-window slice failed for ' + entry.hash });
            out.push({ ok:false, key:entry.key, motion:entry.motion, reason:'slice failed' });
            return out;
          }
          clipToRegister = sliced.clip;
          duration = sliced.duration;
        }
        var lib = animLib();
        if (lib && !lib.some(function(e){ return e.category === entry.key; })){
          lib.push({ category:entry.key, clip:clipToRegister, fighter:null, move:entry.key, clipHash:entry.hash, motion:entry.motion });
        }
        registered[entry.key] = { clipHash:entry.hash, motion:entry.motion, frames:entry.window ? (entry.window.endF - entry.window.startF + 1) : bc.frames, duration:duration, sliced:!!sliced, window:entry.window || null };
        out.push({ ok:true, key:entry.key, motion:entry.motion, clipHash:entry.hash, duration:duration, sliced:!!sliced });
        return out;
      });
    });
  });
  return chain.then(function(){
    return { ok:true, attempted:PLAIN_STRIKES.length,
             registered:Object.keys(registered).length,
             results:out, refused:refusals.slice() };
  });
}

/* Which plain clip, if any, belongs on this playerAttack move. Exact
   STRIKE_MAP names only — never a chop standing in for a jab. */
function plainClipForMove(mv){
  if (!mv) return null;
  if (mv.modMoveId || (mv.animKey && String(mv.animKey).indexOf('MOD_') === 0)) return null;
  /* Grounded strikes belong to the stock strike-clips brick, never to
     the plain table: a grounded BODY KICK must play STRIKE_GROUNDED_KICK,
     not the roundhouse. This also keeps the two startAttack wrappers
     disjoint for every grounded move, not just by name. */
  if (mv.height === 'GROUND') return null;
  var name = mv.name || '';
  for (var i = 0; i < PLAIN_STRIKES.length; i++){
    if (PLAIN_STRIKES[i].moves.indexOf(name) >= 0) return PLAIN_STRIKES[i];
  }
  return null;
}

/* --- Seam: add the eight moves + the spinebuster receiver ------------------ */
function installSeamMoves(){
  if (installed.seamMoves) return { ok:true, already:true };
  var s = seam();
  if (!s){
    refusals.push({ where:'seamMoves', reason:'seam brick missing — BANNON_MOVE_EXECUTION_SEAM not loaded' });
    return { ok:false, reason:'seam brick missing — call install() again after it loads' };
  }
  /* Push MOVES entries + the FK receiver onto the seam's LIVE objects,
     so listMoves() and the moveset creator see them. */
  try{
    var moves = s.MOVES || [];
    SEAM_MOVES.forEach(function(m){
      var exists = false;
      for (var i = 0; i < moves.length; i++) if (moves[i].id === m.id) exists = true;
      if (!exists){
        moves.push({ id:m.id, move_name:m.move, pack:'2k26-stock', category:m.category,
          launch_spot:m.launchSpot, target_state:m.targetState, status:'decoded',
          primary_clip:{ clip_hash:m.clipHash, frames:m.frames, basis:m.route },
          decoded_clip_hashes: m.receiverHash ? [m.clipHash, m.receiverHash] : [m.clipHash],
          decoded_clip_json:'decoded/' + m.clipHash + '.json', clip_ids:[String(m.motion)] });
      }
    });
    if (s.FK_RECEIVERS && !s.FK_RECEIVERS['spinebuster-4']){
      s.FK_RECEIVERS['spinebuster-4'] = { hash:'A552E676C224761D', bracket:null, frames:313,
        basis:SEAM_MOVES_BY_ID['spinebuster-4'].basis };
    }
  }catch(e){
    refusals.push({ where:'seamMoves', reason:'could not extend seam tables: ' + (e && e.message) });
    return { ok:false, reason:'could not extend seam tables' };
  }
  /* Wrap seam.resolve for the eight new ids only. The seam's VERIFIED set
     is closure-internal with no setter, so a wrapper is the mechanism
     (same pattern as the engine's AKI_PIN / VARIANT_PIN wrappers on
     __resolveMoveClip). Everything else falls through untouched; if a
     future seam regeneration already resolves one of these ids, the
     original answer wins. */
  try{
    if (typeof s.resolve !== 'function'){
      refusals.push({ where:'seamMoves', reason:'seam.resolve not found' });
      return { ok:false, reason:'seam.resolve not found' };
    }
    if (!s.resolve.__clipsMatchLoad){
      var _origResolve = s.resolve;
      s.resolve = function(moveId, opts){
        opts = opts || {};
        var m = SEAM_MOVES_BY_ID[moveId];
        if (!m) return _origResolve.call(s, moveId, opts);
        /* Baked-in first: a regenerated seam answers for itself. */
        var orig = null;
        try{ orig = _origResolve.call(s, moveId, opts); }catch(e){}
        if (orig && orig.ok) return orig;
        if (opts.needReceiver && !m.receiverHash){
          return { ok:false, live:false,
            reason:'no FK-evidenced receiver clip for ' + m.move + ' yet — receiver corroborated only, NOT FK-evidenced; render eye-check owed before a seam receiver entry (' + (m.recvCite || m.route) + ')' };
        }
        var out = { ok:true, live:false, moveId:m.id, move:m.move, clipHash:m.clipHash,
          jsonPath:'decoded/' + m.clipHash + '.json', category:m.category,
          launchSpot:m.launchSpot, targetState:m.targetState, archetype:null, primary:true };
        if (opts.needReceiver && m.receiverHash){
          out.receiver = { clipHash:m.receiverHash, bracket:null, frames:m.frames,
            jsonPath:'decoded/' + m.receiverHash + '.json', basis:m.basis };
        }
        return out;
      };
      s.resolve.__clipsMatchLoad = true;
    }
  }catch(e){
    refusals.push({ where:'seamMoves', reason:'could not wrap seam.resolve: ' + (e && e.message) });
    return { ok:false, reason:'could not wrap seam.resolve' };
  }
  installed.seamMoves = true;
  return { ok:true };
}

/* --- Grapple map: SPINEBUSTER -> spinebuster-4 on the live object ------- */
function installGrappleMap(){
  if (installed.grappleMap) return { ok:true, already:true };
  var gd = null;
  try{ gd = (typeof window !== 'undefined') ? window.BANNON_GRAPPLE_DELIVER : null; }catch(e){}
  if (!gd || !gd.GRAPPLE_CLIP_MAP){
    refusals.push({ where:'grappleMap', reason:'grapple-deliver brick missing — BANNON_GRAPPLE_DELIVER.GRAPPLE_CLIP_MAP not found' });
    return { ok:false, reason:'grapple-deliver brick missing — call install() again after it loads' };
  }
  try{
    gd.GRAPPLE_CLIP_MAP.SPINEBUSTER = 'spinebuster-4';
  }catch(e){
    refusals.push({ where:'grappleMap', reason:'could not set GRAPPLE_CLIP_MAP.SPINEBUSTER: ' + (e && e.message) });
    return { ok:false, reason:'could not set grapple map' };
  }
  installed.grappleMap = true;
  return { ok:true };
}

/* --- Bridge default-on ---------------------------------------------------- */
function installBridgeDefault(){
  if (installed.bridgeDefault) return { ok:true, already:true };
  if (typeof window === 'undefined' || !window.Fighter || !window.Fighter.prototype){
    refusals.push({ where:'bridgeDefault', reason:'Fighter not found yet' });
    return { ok:false, reason:'Fighter not found yet — call install() again after the engine loads' };
  }
  try{ window.Fighter.prototype.useAnimBridge = true; }catch(e){}
  installed.bridgeDefault = true;
  return { ok:true };
}

/* --- IDLE looped at idle, through the studio path ------------------------ */
function installIdleDrive(){
  if (installed.idleDrive) return { ok:true, already:true };
  if (typeof window === 'undefined' || !window.Fighter || !window.Fighter.prototype ||
      typeof window.Fighter.prototype.updateProcedural !== 'function'){
    refusals.push({ where:'idleDrive', reason:'Fighter.prototype.updateProcedural not found yet' });
    return { ok:false, reason:'Fighter.prototype.updateProcedural not found yet — call install() again after the engine loads' };
  }
  var _orig = window.Fighter.prototype.updateProcedural;
  window.Fighter.prototype.updateProcedural = function(dt){
    var r = _orig.apply(this, arguments);
    try{
      if (this.state !== 'idle') return r;
      var clip = null;
      try{ clip = (typeof STUDIO !== 'undefined' && STUDIO.clips) ? STUDIO.clips.IDLE : null; }catch(e){}
      if (!clip){
        if (!idleRefusalLogged){
          idleRefusalLogged = true;
          refusals.push({ move:'IDLE', reason:'no baked IDLE clip resident — STUDIO.clips.IDLE absent (core.json not loaded); procedural guard stands, never a fake idle' });
        }
        return r;
      }
      if (typeof window.studioApplyClipPose !== 'function'){
        if (!idleRefusalLogged){
          idleRefusalLogged = true;
          refusals.push({ move:'IDLE', reason:'studioApplyClipPose not found — cannot drive the baked IDLE clip' });
        }
        return r;
      }
      /* Loop at the clip's own rate; weight 1 explicit so the loop seam
         is not faded to zero by clipFadeWeight (phase 0 and 1). */
      var dur = clip.dur || 4;
      var ph = (this._bClipsIdlePhase || 0) + ((dt || 0) / dur);
      ph = ph % 1;
      this._bClipsIdlePhase = ph;
      window.studioApplyClipPose(this, clip, ph, 1);
    }catch(e){}
    return r;
  };
  window.Fighter.prototype.updateProcedural.__clipsMatchLoad = true;
  installed.idleDrive = true;
  return { ok:true };
}

/* --- Chop: stop the studio layer playing COMBO_PUNCH under the real chop - */
function installChopOverride(){
  if (installed.chopOverride) return { ok:true, already:true };
  var tries = 0;
  function attempt(){
    tries++;
    var cur = null;
    try{ cur = (typeof window !== 'undefined') ? window.__resolveMoveClip : null; }catch(e){}
    if (typeof cur !== 'function'){
      if (tries < 80) setTimeout(attempt, 250);
      else refusals.push({ where:'chopOverride', reason:'window.__resolveMoveClip never appeared — chop still maps to COMBO_PUNCH in the studio layer (the mixer chop still plays on top)' });
      return { ok:false, reason:'window.__resolveMoveClip not present yet' };
    }
    if (cur.__clipsMatchLoad){ installed.chopOverride = true; return { ok:true, already:true }; }
    var wrapped = function(f, m){
      try{
        var name = (m && m.name) || '';
        if (name.indexOf('KNIFE-EDGE CHOP') === 0){
          /* The player's own equipped clip still wins. */
          var equipped = null;
          try{
            if (window.equippedClipFor){
              var ck = (f && f.opts && f.opts.name) || (f && f.specName);
              var pos = (m && (m.pos || m.grapplePos)) || (window.resolveGrapPos ? window.resolveGrapPos(m) : null);
              equipped = pos ? window.equippedClipFor(ck, pos) : null;
            }
          }catch(e){}
          if (!equipped && strikeChopRegistered()){
            /* Real 2K26 chop clip resident (STRIKE_CHOP, motion 4662,
               hash 17926A6CD2694320) — the mixer plays it; the studio
               layer plays nothing wrong underneath. */
            return null;
          }
          /* STRIKE_CHOP absent: fall through to the original mapping
             (COMBO_PUNCH) as the degraded fallback, recorded. */
          if (!equipped && !strikeChopRegistered()){
            refusals.push({ move:'KNIFE-EDGE CHOP', reason:'STRIKE_CHOP not registered (chop clip fetch failed or not deployed) — studio layer falls back to COMBO_PUNCH (score 7, weak match)' });
          }
        }
      }catch(e){}
      return cur.apply(this, arguments);
    };
    wrapped.__clipsMatchLoad = true;
    try{ window.__resolveMoveClip = wrapped; }catch(e){}
    installed.chopOverride = true;
    return { ok:true };
  }
  return attempt();
}

/* --- startAttack: play the plain clip on top, after the original --------- */
function installStartAttackWrap(){
  if (installed.startAttack) return { ok:true, already:true };
  var live = animLive();
  if (!live || !live.playOn){
    refusals.push({ where:'startAttack', reason:'anim-live shim missing — BANNON_ANIM_LIVE.playOn not found' });
    return { ok:false, reason:'anim-live shim missing — call install() again after it loads' };
  }
  if (typeof window === 'undefined' || !window.Fighter || !window.Fighter.prototype ||
      typeof window.Fighter.prototype.startAttack !== 'function'){
    refusals.push({ where:'startAttack', reason:'Fighter.prototype.startAttack not found yet' });
    return { ok:false, reason:'Fighter.prototype.startAttack not found yet — call install() again after the engine loads' };
  }
  var _orig = window.Fighter.prototype.startAttack;
  window.Fighter.prototype.startAttack = function(mv){
    if (mv && ((mv.animKey && String(mv.animKey).indexOf('MOD_') === 0) || mv.modMoveId)){
      return _orig.call(this, mv);
    }
    var r = _orig.call(this, mv);
    try{
      var entry = plainClipForMove(mv);
      if (entry && registered[entry.key]){
        var played = live.playOn(this, entry.key, entry.hash);
        if (!played || !played.ok){
          refusals.push({ move:entry.key, reason:(played && played.reason) || 'playOn refused' });
        }
      }
      /* entry null -> a strike with no 2K26 clip: procedural pose +
         strike-window brick, deliberately. Nothing is faked. */
    }catch(e){}
    return r;
  };
  window.Fighter.prototype.startAttack.__clipsMatchLoad = true;
  installed.startAttack = true;
  return { ok:true };
}

/* --- Match load: bridge on + register everything -------------------------- */
function hookMatchLoad(){
  if (installed.matchLoad) return { ok:true, already:true };
  var tries = 0;
  function attempt(){
    tries++;
    var cur = null;
    try{ cur = (typeof window !== 'undefined') ? window.startFight : null; }catch(e){}
    if (typeof cur !== 'function'){
      if (tries < 80) setTimeout(attempt, 250);
      else refusals.push({ where:'matchLoad', reason:'window.startFight never appeared — call hookMatchLoad() again, or call registerAll() + registerPlainStrikes() from match setup' });
      return { ok:false, reason:'window.startFight not present yet' };
    }
    if (cur.__clipsMatchLoad){ installed.matchLoad = true; return { ok:true, already:true }; }
    var wrapped = function(){
      var r = cur.apply(this, arguments);
      try{
        /* Fighters are rebuilt by startFight — turn the bridge on for
           the two fresh fighters (the prototype default covers spawns
           anywhere else). */
        try{
          var fs = (typeof window !== 'undefined' && window.fighters) ? window.fighters : ((typeof fighters !== 'undefined') ? fighters : null);
          if (fs) for (var i = 0; i < fs.length; i++){ if (fs[i]) fs[i].useAnimBridge = true; }
        }catch(e){}
        /* Seam tables first (idempotent): registerAll() must see the
           eight new moves. */
        try{ installSeamMoves(); }catch(e){}
        try{ installGrappleMap(); }catch(e){}
        var live = animLive();
        if (live && live.registerAll){
          var p1 = live.registerAll();
          if (p1 && p1.catch) p1.catch(function(e){ refusals.push({ move:'registerAll@matchLoad', reason:String(e && e.message || e) }); });
        }
        var sc = null;
        try{ sc = (typeof window !== 'undefined') ? window.BANNON_ANIM_LIVE_STRIKE_CLIPS : null; }catch(e){}
        if (sc && sc.registerStrikeClips){
          var p2 = sc.registerStrikeClips();
          if (p2 && p2.catch) p2.catch(function(e){ refusals.push({ move:'registerStrikeClips@matchLoad', reason:String(e && e.message || e) }); });
        }
        var p3 = registerPlainStrikes();
        if (p3 && p3.catch) p3.catch(function(e){ refusals.push({ move:'registerPlainStrikes@matchLoad', reason:String(e && e.message || e) }); });
      }catch(e){
        refusals.push({ move:'matchLoad', reason:String(e && e.message || e) });
      }
      return r;
    };
    wrapped.__clipsMatchLoad = true;
    try{ window.startFight = wrapped; }catch(e){}
    installed.matchLoad = true;
    return { ok:true };
  }
  return attempt();
}

function install(){
  var a = installBridgeDefault();
  var b = installSeamMoves();
  var c = installGrappleMap();
  var d = installIdleDrive();
  var e = installStartAttackWrap();
  var f = installChopOverride();
  var g = hookMatchLoad();
  return { ok: !!(a.ok && b.ok && d.ok && e.ok), bridgeDefault:a, seamMoves:b, grappleMap:c,
           idleDrive:d, startAttack:e, chopOverride:f, matchLoad:g,
           blockers: (!a.ok || !b.ok || !d.ok || !e.ok) ? ['install incomplete — retry install() after the engine + anim-live shim + grapple-deliver brick load'] : [] };
}

function status(){
  return {
    live:false, /* set true only by the deploy step, never by this brick */
    version:'1.1.0',
    autoDelivery:'never — the hold ends only on a ZONE press or a struggle-out (grapple-deliver brick v1.1.0, unchanged by this brick)',
    installed: { bridgeDefault:installed.bridgeDefault, seamMoves:installed.seamMoves,
      grappleMap:installed.grappleMap, idleDrive:installed.idleDrive,
      startAttack:installed.startAttack, chopOverride:installed.chopOverride,
      matchLoad:installed.matchLoad },
    plainStrikes: PLAIN_STRIKES.map(function(e){ return { key:e.key, motion:e.motion, hash:e.hash, frames:e.frames, window:e.window, moves:e.moves }; }),
    seamMoves: SEAM_MOVES.map(function(m){ return { id:m.id, clipHash:m.clipHash, receiverHash:m.receiverHash, frames:m.frames }; }),
    registered: Object.keys(registered).slice(),
    unwiredStrikeMap: UNWIRED_STRIKE_MAP.slice(),
    refusals: refusals.slice(),
    blockers:[
      'Not deployed: workspace fragment only — live build still stale (5,614,597 B, 2026-11-22 16:49 GMT). Deploy = splice into the engine + redeploy + phone check.',
      'The 8 G-staged clip JSONs (spinebuster pair + 6 plain strikes) are NOT in the repo yet — they ride the deploy as new repo files under assets/moves/2k26/clips-animit/ (see DEPLOY_VERIFY_CLIPS.md). In-sandbox registration works because the staged copies are in hand; live fetch is the remaining proof. The 2 Lane-H attacker JSONs (double-chokeslam-2, powerbomb-16) ARE in the repo since PR #231 — the merge only needs to include them in the deploy tree.',
      'The 8 stock strike clip JSONs (chop 17926A6CD2694320 etc.) are staged already-done (Lane H, bannon-clips-all/already-done/clips/) — registerStrikeClips() registers 8/8 in-sandbox. They count as WIRED only once the live fetch proves 8/8 registered on the live build.',
      'Chokeslam 1/2/4 + Powerbomb 3/9 + Double Chokeslam 2 + Powerbomb 16 receivers are corroborated only, NOT FK-evidenced — no FK_RECEIVERS entries. Render eye-check owed before any receiver entry. Double Chokeslam 2 additionally needs a two-victim delivery design (1 attacker + 2 victims; the seam holds one receiver per move).',
      'The 491f Powerbomb 16 attacker (2EA6540934CE2177) is NOT wired: its 491f pair clip CD97AA118A223764 is UNCLASSIFIED (ends standing — not a receiver). Eye-check owed.',
      'No named 2K26 walk/run/idle clip exists in the 8,167-motion join. Cheapest unlocks in order: render + eye-check the 9 unnamed walk/run-shaped candidates already decoded in hand; resolve the join for the 26000/40900 banks; get the 60560 bank file (Cell Corner Looping Idle — corner idle, not neutral). VPW2 walk/idle/run/jump are retargeted + headless-proved (Lane D, 53/53) as the fallback, never the 2K26 base layer. The locomotion brick stays a refusing skeleton until a real 2K26 clip lands.',
      'The 9 plainest strikes (plain Jab, L/R Jab 1, L/R Hook 1, Uppercut 4, both Front Kicks, Low Kick 1) have no clip anywhere: their banks (40129, 40200, 41000, 34100) are in no hand anywhere — not workspace, mega batch, public repo, mod pack, or store. Unlock: get the bank file via CAK extraction (AuroraForge NT100 v2.2.25, free — needs owner approval in the Bannon side chat: execution-risk clearance + up to $2.38 compute + disk + source decision, cak-unlock.md §3/§6, NOT approved, NOT started) or a community pack, then one-motion selective decode.',
      'Scoop-slam receiver still not FK-evidenced (no clip decoded; banks MotionArea_04650_05000 / MotionArea_15340_15350 not in hand) — fire() plays attacker-only + records the refusal, as before.',
      '2K26 gameplay code is NOT IN HAND (no public decompiled 2K26 gameplay code exists — Lane G §4). This brick follows the engine\'s own contracts, as before.',
      'On Tripo/Mixamo fighters the J_* mixer tracks bind to nothing (bones are mixamorig*); the plain-strike clips show on 2K GLB fighters, and on Tripo fighters the hit still lands procedurally via the strike-window brick. The Mixamo↔J_ name map (audit F5) is a separate fix, not this brick.'
    ]
  };
}

var API = {
  PLAIN_STRIKES: PLAIN_STRIKES,
  SEAM_MOVES: SEAM_MOVES,
  UNWIRED_STRIKE_MAP: UNWIRED_STRIKE_MAP,
  sliceClip: sliceClip,
  registerPlainStrikes: registerPlainStrikes,
  plainClipForMove: plainClipForMove,
  installSeamMoves: installSeamMoves,
  installGrappleMap: installGrappleMap,
  installBridgeDefault: installBridgeDefault,
  installIdleDrive: installIdleDrive,
  installChopOverride: installChopOverride,
  installStartAttackWrap: installStartAttackWrap,
  hookMatchLoad: hookMatchLoad,
  install: install, status: status
};
if (typeof window !== 'undefined'){
  window.BANNON_CLIPS_MATCH_LOAD = API;
  try{ install(); }catch(e){}
}
if (typeof module !== 'undefined' && module.exports) module.exports = API;
})();
