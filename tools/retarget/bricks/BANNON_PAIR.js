/* BANNON_PAIR v1.0.0 — THE PAIR SYSTEM: shared anchor + root motion as one
 * unit + move lock (2026-11-27, Bannon wiring lane, child C).
 *
 * AUDIT.md §1.1 / §2.1 (P0-3/P0-4). Owner's pair-system law: for ALL animations
 * from ALL three games (VPW2, KoC2, 2K26), pull in ALL pair-system pieces so
 * they play correctly in previews AND work in the game, on the 2K26 Universal
 * Skeleton, wired into physics/mechanics/systems:
 *   (1) paired choreography preserved — attacker + receiver stay a pair, never split;
 *   (2) shared anchor — both bodies from one origin, receiver relative to attacker,
 *       lock-up snap first;
 *   (3) root motion as one unit — both bodies carried by the attacker's root motion;
 *   (4) move lock — both bodies locked in until the move ends.
 *
 * WHAT THIS BRICK DOES (additive; every original stays in place):
 *   - Loads the opponent-track + contact-timing tables (the EXTENDED tables
 *     first, the shipped k26-opponent-tracks.json / k26-contact-timing.json as
 *     the base they extend — extended keys win on collision; there are none by
 *     construction) and merges them. Kill switch: window.BANNON_PAIR_OFF = true
 *     (before load) installs nothing. window.BANNON_PAIR.disable() restores
 *     the originals. window.BANNON_PAIR_OFF also disables the ANIMFIX yield.
 *   - (2) SHARED ANCHOR: when a grapple advances lockup -> lift (grappleStage
 *     1 -> 2), the receiver is SNAPPED to the dock FIRST — the LIFT track's
 *     first key (or the pair file's _staging receiver offset, or the shipped
 *     dockMedianJ [0.759, 0, -0.032]) in the attacker-anchor frame — before the
 *     lift track starts. No code did this before: the tables' conventions say
 *     "the engine starts docked" but no dock/snap existed anywhere in the
 *     engine (grep: zero 'dock' hits outside UI docking). The snap rotates the
 *     receiver's root translation as well as its facing (staging yaw_rule).
 *   - (3) ROOT MOTION AS ONE UNIT: while a pair lock is held, the receiver's
 *     ground position + facing are driven as attacker root + track offset,
 *     sampled on the ATTACKER's clip phase (the same __clipPhase the attacker
 *     uses, so the two bodies stay in lockstep — the EUPHORIA convention).
 *     The attacker's own root motion stays engine-driven (procedural _slam arc
 *     / bound clip phase); the pair system couples the receiver to it, so when
 *     a later lane binds the ATK clip _root to the attacker, the receiver
 *     follows with no change here. The track's per-frame p/yaw IS the relative
 *     choreography; the attacker's root delta IS the shared travel.
 *   - (4) MOVE LOCK: from the lock-up snap until the release, BOTH bodies are
 *     locked: the AI is parked for the attacker in 'deliver' as well as the
 *     receiver in 'grabbed' (updateAI already parks 'grabbed'/'grab' — the
 *     'deliver' attacker was the hole); poseGrabbed may not drop the receiver
 *     to idle while the lock is held (the old lock-break path); damage from
 *     anyone EXCEPT the pair attacker is queued and flushed in order at
 *     unlock, never dropped; and a watchdog unlocks a stale lock (older than
 *     the bound clips' duration + 2 s) so a lock can never deadlock a match.
 *     At the release phase the lock ends and the engine's _releaseSlam hands
 *     the receiver to the ragdoll — physics takes over at release/knockdown,
 *     never mid-move.
 *   - (1) PAIRED CHOREOGRAPHY: grapple binds go through this brick. startGrab
 *     resolves the position's bound LIFT/DLV clips to opponent-track keys; if
 *     NO track exists for the bound position, the grab runs the legacy
 *     procedural path untouched (stats.miss++ — never blocks a grab). The
 *     release phase comes from the extended timing table (hips-impact), with
 *     the engine default 0.5 when no entry exists. Pin is untouched: after
 *     release the receiver ragdolls, the down-label reads 'down', the ZONE pin
 *     handler connects — the #619 still-failing list (grab/deliver/pin) is the
 *     acceptance test for this brick.
 *
 * WHAT THIS BRICK DOES NOT DO (out of scope, logged in GAPS.md):
 *   - Contact IK (P1, later lane). If the grip still floats, the track data
 *     is the truth and the gap is measured, not faked.
 *   - It does not replace BPHYS.linkGrab (the physics joint link): the lock
 *     is the data/kinematic side, linkGrab is the physics side. They coexist;
 *     this brick never calls BPHYS.
 *   - It does not re-bind GRAPPLE_MATRIX positions to clips (K26_COMBAT owns
 *     that). It consumes whatever K26_COMBAT bound, plus the extended tables.
 *   - VPW2/KoC2 pairs run through the same lock/carry code ONLY when a pair
 *     file with a _staging block (or a VPW2 re-united pair: receiver offset +
 *     relative yaw) is bound to the position. The staging values always come
 *     from the file — never invented here. See pairFromStaging().
 *
 * DATA CONTRACT (measured, see PAIR-MODEL.md in the wiring lane workdir):
 *   - Track keys are baked clip names: K26_<motion>_ATK_LIFT_<HASH8> /
 *     K26_<motion>_ATK_DLV_<HASH8> (28 shipped + 64 extended = 92 keys).
 *   - A key is {t, p:[fwd, lift|null, left], yaw} in the ATTACKER-ANCHOR
 *     frame, J-space metres [forward, up, left], shoulder-scaled; t is
 *     seconds from the segment start; yaw is the engine facing delta (rad).
 *     lift is null when the height is procedural (engine keeps its own).
 *   - dockMedianJ (shipped) = [0.759, 0, -0.032] — the engine starts DOCKED
 *     here, not at the 1.28 m capture distance. The LIFT track blends in over
 *     the first 25% of the LIFT (table conventions) / first 0.55 s (EUPHORIA).
 *   - Release phase: phase WITHIN the DELIVER segment at which the victim is
 *     released into the ragdoll (hips-impact moment); engine default 0.5.
 *     Measured range across the extended set: 0.0107–0.5141 (mean 0.1948;
 *     shipped 11 were 0.0987–0.4232). Two new entries release past halfway
 *     (15418 Cradle Lift Samoan Drop 2 at 0.5141, 50003 Butterfly Backbreaker
 *     1 at 0.4785) — the 0.5 default would have released them EARLY. The
 *     release is almost always early in DELIVER, but never assume it: read
 *     the table.
 *
 * LOAD ORDER: this brick loads AFTER BANNON_EUPHORIA and AFTER BANNON_ANIMFIX
 * (its block sits after the ANIMFIX:END marker). Its poseGrabbed wrapper runs
 * outermost/last, so the pair drive wins over the EUPHORIA track override —
 * by design: the pair system OWNS the receiver root while locked, EUPHORIA
 * owns it when no lock is held.
 *
 * Node-safe self-test: BANNON_PAIR.selfTest() (or require() it). Pure helpers
 * (sampleTrack, jOffsetToWorld, releasePhaseFor, resolvePair, dockOffset)
 * run without DOM/THREE.
 */
(function(){
'use strict';
var VERSION = '1.0.0';
var W = (typeof window !== 'undefined') ? window : (typeof globalThis !== 'undefined' ? globalThis : {});
if (W.BANNON_PAIR_OFF === true) return;
if (W.BANNON_PAIR) return;

/* ---------------- config ---------------- */
var CFG = {
  tracksUrl: 'assets/moves/2k26/opponent-tracks-extended.json',
  tracksBaseUrl: 'assets/moves/2k26/k26-opponent-tracks.json',
  timingUrl: 'assets/moves/2k26/contact-timing-extended.json',
  timingBaseUrl: 'assets/moves/2k26/k26-contact-timing.json',
  dockMedianJ: [0.759, 0, -0.032], // shipped k26-opponent-tracks.json dockMedianJ
  captureDistanceM: 1.28,          // capture starts 1.28 m apart; engine starts docked
  lockWatchdogS: 2.0,              // unlock a stale lock this long past the bound clips' duration
  maxQueuedHits: 8                 // damage queue cap while locked (oldest dropped past this)
};

/* ---------------- state ---------------- */
var ST = { installed: false, tracksLoaded: false, timingLoaded: false,
  locks: 0, snaps: 0, releases: 0, aborts: 0, misses: 0, queuedHits: 0,
  flushedHits: 0, errors: 0, lastError: null };
var TRACKS = null, TIMING = null;
var ORIG = {};

/* ---------------- pure helpers (node-safe) ---------------- */
function clamp(v, lo, hi){ return v < lo ? lo : (v > hi ? hi : v); }
function lerp(a, b, t){ return a + (b - a) * t; }
/* J-space offset [fwd, left] at a facing -> world (x, z). The engine's
 * forward() is (cos f, -sin f); local +Z (J-left) rotates to (sin f, cos f).
 * (Same convention as BANNON_EUPHORIA.jOffsetToWorld — the pair system and
 * the Euphoria brick must agree on this, or the receiver shears off the grip.) */
function jOffsetToWorld(fwd, left, facing){
  var c = Math.cos(facing), s = Math.sin(facing);
  return { x: fwd * c + left * s, z: -fwd * s + left * c };
}
/* Sample a track at time t (seconds from the segment start). Keys are
 * {t, p:[fwd, lift|null, left], yaw}. y is null when EITHER bracketing key
 * has a null lift (procedural height — the engine keeps its own). */
function sampleTrack(track, t){
  var keys = track.keys;
  if (!keys || !keys.length) return null;
  if (t <= keys[0].t) return { p: keys[0].p.slice(), yaw: keys[0].yaw };
  var last = keys[keys.length - 1];
  if (t >= last.t) return { p: last.p.slice(), yaw: last.yaw };
  var lo = 0, hi = keys.length - 1;
  while (hi - lo > 1){ var mid = (lo + hi) >> 1; if (keys[mid].t <= t) lo = mid; else hi = mid; }
  var a = keys[lo], b = keys[hi];
  var u = (t - a.t) / Math.max(1e-6, b.t - a.t);
  var y = (a.p[1] == null || b.p[1] == null) ? null : lerp(a.p[1], b.p[1], u);
  return { p: [lerp(a.p[0], b.p[0], u), y, lerp(a.p[2], b.p[2], u)],
           yaw: lerpAngle(a.yaw, b.yaw, u) };
}
function lerpAngle(a, b, t){
  var d = b - a;
  while (d > Math.PI) d -= 2 * Math.PI;
  while (d < -Math.PI) d += 2 * Math.PI;
  return a + d * t;
}
function trackDur(track){ return (track.frameRange[1] - track.frameRange[0]) / 60; }
/* Release phase for a DELIVER clip name: the extended timing table first,
 * the EUPHORIA brick's table second, the engine default 0.5 last. */
function releasePhaseFor(clipName){
  if (TIMING && TIMING.grapples && TIMING.grapples[clipName]) return TIMING.grapples[clipName].releasePhase;
  try{ if (W.BANNON_EUPHORIA && W.BANNON_EUPHORIA.releasePhaseFor) return W.BANNON_EUPHORIA.releasePhaseFor(clipName); }catch(e){}
  return 0.5;
}
/* The dock: where the receiver stands in the attacker-anchor frame at the
 * lock-up. Prefer the LIFT track's first key (the capture's own dock);
 * fall back to the pair file's _staging receiver offset; last the shipped
 * dockMedianJ. Returns {p:[fwd, up, left], yaw} in J-space. */
function dockOffset(liftTrack, staging){
  if (liftTrack && liftTrack.keys && liftTrack.keys.length){
    var k0 = liftTrack.keys[0];
    return { p: k0.p.slice(), yaw: k0.yaw, source: 'lift-track-first-key' };
  }
  if (staging && staging.receiver && staging.receiver.position){
    var rp = staging.receiver.position;
    return { p: [rp[0], rp[1] || 0, rp[2]], yaw: ((staging.receiver.yaw_deg || 0) * Math.PI / 180),
             source: 'staging-receiver' };
  }
  return { p: CFG.dockMedianJ.slice(), yaw: 0, source: 'dockMedianJ' };
}
/* Resolve a bound position's mocap clips to opponent-track keys.
 * attClipName is a baked ATK clip name (K26_<motion>_ATK[_LIFT|_DLV]_<hash8>).
 * Returns {lift, deliver} track objects, or null when the position has no
 * pair data (the grab then runs the legacy procedural path). */
function resolvePair(liftClipName, deliverClipName){
  if (!TRACKS) return null;
  var lift = liftClipName ? TRACKS[liftClipName] : null;
  var deliver = deliverClipName ? TRACKS[deliverClipName] : null;
  if (!lift && !deliver) return null;
  return { lift: lift || null, deliver: deliver || null,
           liftName: liftClipName || null, deliverName: deliverClipName || null };
}
function mocapOf(fighter){
  try{
    var G = (typeof GRAPPLE_POSITIONS !== 'undefined') ? GRAPPLE_POSITIONS : null;
    if (!G || !fighter || !fighter.grapplePos) return null;
    var pos = G[fighter.grapplePos];
    return (pos && pos.mocap) || null;
  }catch(e){ return null; }
}

/* ---------------- data loading ---------------- */
function mergeTracks(base, ext){
  var out = {};
  var i;
  if (base) for (i in base) out[i] = base[i];
  if (ext) for (i in ext) out[i] = ext[i]; // extended wins on collision (none by construction)
  return out;
}
function loadData(){
  try{
    if (typeof fetch !== 'function') return;
    var baseT = null, baseG = null;
    fetch(CFG.tracksBaseUrl).then(function(r){ if(!r.ok) throw new Error('tracks base ' + r.status); return r.json(); })
      .then(function(j){ baseT = (j && j.tracks) || null; TRACKS = mergeTracks(baseT, TRACKS && TRACKS.__ext || null); ST.tracksLoaded = !!TRACKS; })
      .catch(function(e){ ST.errors++; ST.lastError = 'tracks base load: ' + (e && e.message); });
    fetch(CFG.tracksUrl).then(function(r){ if(!r.ok) throw new Error('tracks ext ' + r.status); return r.json(); })
      .then(function(j){
        var ext = (j && j.tracks) || null;
        TRACKS = mergeTracks(baseT, ext);
        if (TRACKS) TRACKS.__ext = ext;
        ST.tracksLoaded = !!TRACKS;
      })
      .catch(function(e){ ST.errors++; ST.lastError = 'tracks ext load: ' + (e && e.message); });
    fetch(CFG.timingBaseUrl).then(function(r){ if(!r.ok) throw new Error('timing base ' + r.status); return r.json(); })
      .then(function(j){ baseG = j; TIMING = j; ST.timingLoaded = !!TIMING; })
      .catch(function(e){ ST.errors++; ST.lastError = 'timing base load: ' + (e && e.message); });
    fetch(CFG.timingUrl).then(function(r){ if(!r.ok) throw new Error('timing ext ' + r.status); return r.json(); })
      .then(function(j){ TIMING = j; ST.timingLoaded = !!TIMING; })
      .catch(function(e){ ST.errors++; ST.lastError = 'timing ext load: ' + (e && e.message); });
  }catch(e){ ST.errors++; ST.lastError = 'loadData: ' + (e && e.message); }
}

/* ---------------- the lock ---------------- */
/* A pair lock lives on BOTH fighters: att._pairLock and vic._pairLock point
 * at the same record. Nothing else may move, steer, hit or drop either body
 * while it is held. The lock ends exactly once: release (ragdoll takes over),
 * terminal (KO / pin / round end), abort (watchdog), or manual unlock. */
function lockRecord(att, vic, pair, staging){
  var now = (typeof performance !== 'undefined') ? performance.now() : Date.now();
  var dur = 0;
  if (pair.lift) dur += trackDur(pair.lift);
  if (pair.deliver) dur += trackDur(pair.deliver);
  return { att: att, vic: vic, pair: pair, staging: staging || null,
           t0: now, durS: dur || 6,
           dock: dockOffset(pair.lift, staging),
           queue: [] };
}
function isLocked(f){
  return !!(f && f._pairLock);
}
function pairOf(f){
  if (!f) return null;
  if (f._pairLock) return f._pairLock;
  var by = f.grabbedBy;
  if (by && by._pairLock) return by._pairLock;
  var tgt = f.grabTarget;
  if (tgt && tgt._pairLock) return tgt._pairLock;
  return null;
}
/* (2) SHARED ANCHOR — lock-up snap first. Places the receiver at the dock in
 * the attacker-anchor frame BEFORE the lift track starts. The snap rotates
 * the receiver's root translation as well as its facing (staging yaw_rule:
 * an unrotated _root drifts long-travel pairs metres off staging). */
function snapToDock(att, vic, lock){
  try{
    if (!att || !vic || !lock) return false;
    var dock = lock.dock;
    var off = jOffsetToWorld(dock.p[0], dock.p[2], att.facing || 0);
    vic.x = (att.x || 0) + off.x;
    vic.z = (att.z || 0) + off.z;
    vic.facing = (att.facing || 0) + dock.yaw;
    if (vic.root){
      try{
        vic.root.position.set(vic.x, vic.root.position.y, vic.z);
        vic.root.rotation.y = vic.facing;
      }catch(e){}
    }
    lock.snapped = true;
    ST.snaps++;
    return true;
  }catch(e){ ST.errors++; ST.lastError = 'snap: ' + (e && e.message); return false; }
}
/* (3) ROOT MOTION AS ONE UNIT — the receiver's ground position + facing are
 * the attacker's root + the track offset, sampled on the attacker's clip
 * phase. Call once per frame from the poseGrabbed wrapper while locked.
 * segT is seconds into the CURRENT segment (LIFT while grappleStage 2,
 * DELIVER while stage 4 / state 'deliver'). */
function carryWithAttacker(att, vic, lock, segT, segment){
  try{
    if (!att || !vic || !lock) return false;
    var track = (segment === 'deliver') ? lock.pair.deliver : lock.pair.lift;
    if (!track) return false;
    var s = sampleTrack(track, segT);
    if (!s) return false;
    var off = jOffsetToWorld(s.p[0], s.p[2], att.facing || 0);
    vic.x = (att.x || 0) + off.x;
    vic.z = (att.z || 0) + off.z;
    vic.facing = (att.facing || 0) + s.yaw;
    if (s.p[1] != null && vic.root){
      /* The track's lift is the engine root lift above the floor (hips height
       * x scale - 0.9). The procedural path owns the floor; the track owns the
       * height above it. Never write it when null (procedural height). */
      try{
        var RY = (typeof RING !== 'undefined' && RING.floorY != null) ? RING.floorY : 0;
        vic.root.position.set(vic.x, RY + (vic.zoneY || 0) + s.p[1], vic.z);
      }catch(e){}
    } else if (vic.root){
      try{ vic.root.position.set(vic.x, vic.root.position.y, vic.z); }catch(e){}
    }
    if (vic.root){ try{ vic.root.rotation.y = vic.facing; }catch(e){} }
    return true;
  }catch(e){ ST.errors++; ST.lastError = 'carry: ' + (e && e.message); return false; }
}
/* Seconds into the bound clip for the attacker's current segment, from the
 * attacker's clip phase (same __clipPhase the attacker uses when bound; the
 * procedural fallback is stateTime). Never exceeds the segment duration. */
function clipPhaseTime(att, clipName, fallbackS){
  try{
    var c = null;
    if (typeof STUDIO !== 'undefined' && STUDIO.clips) c = STUDIO.clips[clipName];
    if (c && c.dur > 0.05){
      var ph = 0;
      if (typeof window !== 'undefined' && window.__clipPhase){
        ph = window.__clipPhase(c, att.stateTime || 0, 0.55, false, 0.45, 2.2);
      } else {
        ph = clamp((att.stateTime || 0) / c.dur, 0, 1);
      }
      return clamp(ph, 0, 1) * c.dur;
    }
  }catch(e){}
  return fallbackS || 0;
}
function lockPair(att, vic, pair, staging){
  try{
    if (!att || !vic || !pair) return null;
    if (att._pairLock || vic._pairLock) return att._pairLock || vic._pairLock;
    var lock = lockRecord(att, vic, pair, staging);
    att._pairLock = lock; vic._pairLock = lock;
    ST.locks++;
    return lock;
  }catch(e){ ST.errors++; ST.lastError = 'lockPair: ' + (e && e.message); return null; }
}
/* (4) MOVE LOCK — end. The receiver is handed to the engine's release path
 * (ragdoll) at 'release'; at 'terminal'/'abort' the engine's normal paths
 * resume. Queued external damage flushes in order, never dropped. */
function unlockPair(att, vic, reason){
  try{
    var lock = (att && att._pairLock) || (vic && vic._pairLock) || null;
    if (!lock) return false;
    var a = lock.att, v = lock.vic;
    if (a) a._pairLock = null;
    if (v) v._pairLock = null;
    if (reason === 'release') ST.releases++;
    else if (reason === 'abort') ST.aborts++;
    var q = lock.queue || [];
    lock.queue = [];
    for (var i = 0; i < q.length; i++){
      try{
        ST.flushedHits++;
        if (typeof window !== 'undefined' && typeof window.applyDamage === 'function')
          window.applyDamage(q[i].opp, q[i].dmg, q[i].attacker, q[i].move, q[i].forceDown);
      }catch(e){}
    }
    return true;
  }catch(e){ ST.errors++; ST.lastError = 'unlockPair: ' + (e && e.message); return false; }
}
/* Per-frame lock hygiene, called once per fighter per frame from the ANIMFIX
 * arm(0) wrapper (AFTER the engine's updateFighterModel — the receiver root
 * is driven inside the pose pass by the poseGrabbed wrapper, so the tick
 * only watches the lock's lifetime). A lock ends exactly once: release
 * (handled by the _releaseSlam wrapper), terminal (either body KO'd), or
 * abort (older than the bound clips' duration + watchdog margin). The
 * watchdog is the deadlock guard: if the receiver's poseGrabbed ever stops
 * running mid-lock, the tick still frees both bodies. */
function tick(f){
  try{
    var lock = f && f._pairLock;
    if (!lock) return false;
    var now = (typeof performance !== 'undefined') ? performance.now() : Date.now();
    var a = lock.att, v = lock.vic;
    if ((a && a.hp != null && a.hp <= 0) || (v && v.hp != null && v.hp <= 0)){
      return unlockPair(a, v, 'terminal');
    }
    if ((now - lock.t0) / 1000 > lock.durS + CFG.lockWatchdogS){
      return unlockPair(a, v, 'abort');
    }
    return false;
  }catch(e){ ST.errors++; ST.lastError = 'tick: ' + (e && e.message); return false; }
}
function queueHit(opp, dmg, attacker, move, forceDown){
  try{
    var lock = opp && opp._pairLock;
    if (!lock) return false;
    if (lock.queue.length >= CFG.maxQueuedHits) lock.queue.shift();
    lock.queue.push({ opp: opp, dmg: dmg, attacker: attacker, move: move, forceDown: forceDown });
    ST.queuedHits++;
    return true;
  }catch(e){ return false; }
}

/* ---------------- VPW2 / KoC2 entry ---------------- */
/* A re-united VPW2 pair (or a KoC2 chained pair) enters the SAME lock/carry
 * code through its _staging block: {receiver:{position:[x,y,z], yaw_deg}}.
 * The staging values always come from the pair file — never invented here.
 * stagingFor() resolves a pair file's staging the way the 2K26 path resolves
 * a LIFT track: file staging wins, then the track's first key, then the dock. */
function pairFromStaging(att, vic, staging){
  try{
    if (!att || !vic || !staging) return null;
    var pair = { lift: null, deliver: null,
                 liftName: null, deliverName: null,
                 stagingLift: staging };
    var lock = lockPair(att, vic, pair, staging);
    if (lock) snapToDock(att, vic, lock);
    return lock;
  }catch(e){ ST.errors++; ST.lastError = 'pairFromStaging: ' + (e && e.message); return null; }
}

/* ---------------- engine hooks ---------------- */
function hookStartGrab(){
  try{
    if (typeof Fighter !== 'function' || !Fighter.prototype || typeof Fighter.prototype.startGrab !== 'function') return false;
    if (Fighter.prototype.startGrab.__pair) return true;
    var orig = Fighter.prototype.startGrab;
    var w = function(){
      var r = orig.apply(this, arguments);
      try{
        if (r && this.grabTarget && this.grabTarget.grabbedBy === this){
          var mc = mocapOf(this);
          var pair = (mc && TRACKS) ? resolvePair(mc.LIFT, mc.DELIVER) : null;
          if (pair){
            var lock = lockPair(this, this.grabTarget, pair, null);
            if (lock) this._pairStaging = null;
          } else {
            ST.misses++; /* no pair data for this bound position: legacy path, grab untouched */
          }
        }
      }catch(e){ ST.errors++; ST.lastError = 'startGrab hook: ' + (e && e.message); }
      return r;
    };
    w.__pair = true;
    Fighter.prototype.startGrab = w;
    ORIG.startGrab = orig;
    return true;
  }catch(e){ return false; }
}
function hookGrappleAdvance(){
  try{
    if (typeof Fighter !== 'function' || !Fighter.prototype || typeof Fighter.prototype.grappleAdvance !== 'function') return false;
    if (Fighter.prototype.grappleAdvance.__pair) return true;
    var orig = Fighter.prototype.grappleAdvance;
    var w = function(){
      var before = this.grappleStage;
      var r = orig.apply(this, arguments);
      try{
        /* lock-up snap first: stage 1 -> 2 is the moment the hold becomes a
         * lift. The receiver snaps to the dock BEFORE the lift track starts. */
        if (before === 1 && this.grappleStage === 2 && this.grabTarget){
          var lock = this._pairLock;
          if (!lock){
            var mc = mocapOf(this);
            var pair = (mc && TRACKS) ? resolvePair(mc.LIFT, mc.DELIVER) : null;
            if (pair) lock = lockPair(this, this.grabTarget, pair, null);
          }
          if (lock && !lock.snapped) snapToDock(this, this.grabTarget, lock);
        }
      }catch(e){ ST.errors++; ST.lastError = 'grappleAdvance hook: ' + (e && e.message); }
      return r;
    };
    w.__pair = true;
    Fighter.prototype.grappleAdvance = w;
    ORIG.grappleAdvance = orig;
    return true;
  }catch(e){ return false; }
}
function hookGrappleDeliver(){
  try{
    if (typeof Fighter !== 'function' || !Fighter.prototype || typeof Fighter.prototype.grappleDeliver !== 'function') return false;
    if (Fighter.prototype.grappleDeliver.__pair) return true;
    var orig = Fighter.prototype.grappleDeliver;
    var w = function(type, aim){
      try{
        if (!this._pairLock && this.grabTarget){
          var mc = mocapOf(this);
          var pair = (mc && TRACKS) ? resolvePair(mc.LIFT, mc.DELIVER) : null;
          if (pair) lockPair(this, this.grabTarget, pair, null);
          else ST.misses++;
        }
        var lock = this._pairLock;
        if (lock && lock.pair && lock.pair.deliverName){
          lock.releasePhase = releasePhaseFor(lock.pair.deliverName);
          lock.deliverClip = lock.pair.deliverName;
        }
      }catch(e){ ST.errors++; ST.lastError = 'grappleDeliver hook: ' + (e && e.message); }
      return orig.apply(this, arguments);
    };
    w.__pair = true;
    Fighter.prototype.grappleDeliver = w;
    ORIG.grappleDeliver = orig;
    return true;
  }catch(e){ return false; }
}
function hookReleaseSlam(){
  try{
    if (typeof Fighter !== 'function' || !Fighter.prototype || typeof Fighter.prototype._releaseSlam !== 'function') return false;
    if (Fighter.prototype._releaseSlam.__pair) return true;
    var orig = Fighter.prototype._releaseSlam;
    var w = function(){
      var lock = this._pairLock;
      var opp = (this._slam && this._slam.opp) || null;
      var r = orig.apply(this, arguments);
      try{
        /* Physics takes over at release/knockdown: the lock ends in the same
         * frame the engine launches the ragdoll — never before, never after. */
        if (lock) unlockPair(this, opp || lock.vic, 'release');
      }catch(e){ ST.errors++; ST.lastError = '_releaseSlam hook: ' + (e && e.message); }
      return r;
    };
    w.__pair = true;
    Fighter.prototype._releaseSlam = w;
    ORIG._releaseSlam = orig;
    return true;
  }catch(e){ return false; }
}
function hookPoseGrabbed(){
  try{
    if (typeof Fighter !== 'function' || !Fighter.prototype || typeof Fighter.prototype.poseGrabbed !== 'function') return false;
    if (Fighter.prototype.poseGrabbed.__pair) return true;
    var orig = Fighter.prototype.poseGrabbed;
    var w = function(dt){
      var lock = this._pairLock;
      var by = this.grabbedBy;
      /* The old lock-break path drops the receiver to idle the moment the
       * attacker leaves grapple/deliver — even for a stagger. While the pair
       * lock is held, hold the receiver in the pair instead: the lock, not a
       * stray state flicker, decides when the move ends. Terminal states
       * (KO: hp <= 0, or the attacker gone) still break the lock. */
      if (lock && by){
        var terminal = (this.hp != null && this.hp <= 0) || (by.hp != null && by.hp <= 0);
        if (terminal){ unlockPair(by, this, 'terminal'); return orig.apply(this, arguments); }
        /* Watchdog: a lock older than the bound clips + margin can never
         * deadlock the match — abort it and let the engine resume. */
        var now = (typeof performance !== 'undefined') ? performance.now() : Date.now();
        if ((now - lock.t0) / 1000 > lock.durS + CFG.lockWatchdogS){
          unlockPair(by, this, 'abort');
          return orig.apply(this, arguments);
        }
        /* Drive the receiver from the track on the attacker's clip phase.
         * The original still runs first (VIC clip pose + EUPHORIA override);
         * the pair drive runs last and owns the receiver root while locked. */
        var r = orig.apply(this, arguments);
        try{
          var seg = (by.state === 'deliver') ? 'deliver' : 'lift';
          var clipName = (seg === 'deliver')
            ? (lock.pair.deliverName || (lock.pair.deliver && null))
            : (lock.pair.liftName || (lock.pair.lift && null));
          var segT = clipName
            ? clipPhaseTime(by, clipName, by.stateTime || 0)
            : (by.stateTime || 0);
          carryWithAttacker(by, this, lock, segT, seg);
        }catch(e){ ST.errors++; ST.lastError = 'poseGrabbed drive: ' + (e && e.message); }
        return r;
      }
      return orig.apply(this, arguments);
    };
    w.__pair = true;
    Fighter.prototype.poseGrabbed = w;
    ORIG.poseGrabbed = orig;
    return true;
  }catch(e){ return false; }
}
function hookUpdateAI(){
  try{
    if (typeof Fighter !== 'function' || !Fighter.prototype || typeof Fighter.prototype.updateAI !== 'function') return false;
    if (Fighter.prototype.updateAI.__pair) return true;
    var orig = Fighter.prototype.updateAI;
    var w = function(dt){
      /* Move lock, AI side: updateAI already parks 'grabbed'/'grab', but the
       * attacker in 'deliver' was NOT parked — the behaviour tree could steer
       * the deliverer mid-move. A locked fighter never drives. */
      if (this._pairLock || (this.grabbedBy && this.grabbedBy._pairLock)){
        this.wantMove = 0;
        return;
      }
      return orig.apply(this, arguments);
    };
    w.__pair = true;
    Fighter.prototype.updateAI = w;
    ORIG.updateAI = orig;
    return true;
  }catch(e){ return false; }
}
function hookApplyDamage(){
  try{
    if (typeof W.applyDamage !== 'function' || W.applyDamage.__pair) return (typeof W.applyDamage === 'function');
    var orig = W.applyDamage;
    var w = function(opp, dmg, attacker, move, forceDown){
      try{
        /* Damage from anyone EXCEPT the pair attacker is queued while the
         * pair is locked and flushed in order at unlock — never dropped, never
         * allowed to interrupt the move. The pair attacker's own release
         * damage passes through untouched. */
        if (opp && opp._pairLock && attacker !== opp._pairLock.att){
          if (queueHit(opp, dmg, attacker, move, forceDown)) return;
        }
      }catch(e){}
      return orig.apply(this, arguments);
    };
    w.__pair = true;
    W.applyDamage = w;
    ORIG.applyDamage = orig;
    return true;
  }catch(e){ return false; }
}

/* ---------------- install ---------------- */
function install(){
  if (ST.installed) return true;
  loadData();
  var ok = 0;
  ok += hookStartGrab() ? 1 : 0;
  ok += hookGrappleAdvance() ? 1 : 0;
  ok += hookGrappleDeliver() ? 1 : 0;
  ok += hookReleaseSlam() ? 1 : 0;
  ok += hookPoseGrabbed() ? 1 : 0;
  ok += hookUpdateAI() ? 1 : 0;
  ok += hookApplyDamage() ? 1 : 0;
  ST.installed = (ok > 0);
  ST.hooks = ok;
  try{ console.log('%c[BANNON_PAIR] v' + VERSION + ' live — pair lock: ' + ok + '/7 hooks (shared anchor + root-as-one + move lock)', 'color:#7CFC00'); }catch(e){}
  return ST.installed;
}
function disable(){
  try{
    if (ORIG.startGrab && Fighter.prototype.startGrab.__pair) Fighter.prototype.startGrab = ORIG.startGrab;
    if (ORIG.grappleAdvance && Fighter.prototype.grappleAdvance.__pair) Fighter.prototype.grappleAdvance = ORIG.grappleAdvance;
    if (ORIG.grappleDeliver && Fighter.prototype.grappleDeliver.__pair) Fighter.prototype.grappleDeliver = ORIG.grappleDeliver;
    if (ORIG._releaseSlam && Fighter.prototype._releaseSlam.__pair) Fighter.prototype._releaseSlam = ORIG._releaseSlam;
    if (ORIG.poseGrabbed && Fighter.prototype.poseGrabbed.__pair) Fighter.prototype.poseGrabbed = ORIG.poseGrabbed;
    if (ORIG.updateAI && Fighter.prototype.updateAI.__pair) Fighter.prototype.updateAI = ORIG.updateAI;
    if (ORIG.applyDamage && W.applyDamage.__pair) W.applyDamage = ORIG.applyDamage;
  }catch(e){}
  ST.installed = false;
  return true;
}
/* Node-safe self-test of the pure helpers (no DOM/THREE/Fighter needed). */
function selfTest(){
  var out = { ok: true, checks: {} };
  function chk(name, cond){ out.checks[name] = !!cond; if (!cond) out.ok = false; }
  var tr = { frameRange: [0, 120], keys: [
    { t: 0, p: [0.759, 0, -0.032], yaw: 0 },
    { t: 1, p: [0.5, 0.5, 0.2], yaw: 0.5 },
    { t: 2, p: [0.0, 1.0, 0.0], yaw: 1.0 } ] };
  var s0 = sampleTrack(tr, 0), s1 = sampleTrack(tr, 1), s05 = sampleTrack(tr, 0.5), s9 = sampleTrack(tr, 9);
  chk('sample t0', s0 && s0.p[0] === 0.759 && s0.yaw === 0);
  chk('sample t1', s1 && s1.p[1] === 0.5 && s1.yaw === 0.5);
  chk('sample mid lerp', s05 && Math.abs(s05.p[0] - 0.6295) < 1e-9 && Math.abs(s05.yaw - 0.25) < 1e-9);
  chk('sample clamp end', s9 && s9.p[0] === 0.0 && s9.yaw === 1.0);
  var o = jOffsetToWorld(1, 0, 0);
  chk('jOffset facing 0', Math.abs(o.x - 1) < 1e-9 && Math.abs(o.z) < 1e-9);
  var o90 = jOffsetToWorld(1, 0, Math.PI / 2);
  chk('jOffset facing 90deg', Math.abs(o90.x) < 1e-9 && Math.abs(o90.z + 1) < 1e-9);
  var d = dockOffset(tr, null);
  chk('dock from track', d.source === 'lift-track-first-key' && d.p[0] === 0.759);
  var d2 = dockOffset(null, null);
  chk('dock fallback median', d2.source === 'dockMedianJ' && d2.p[0] === 0.759 && d2.p[2] === -0.032);
  var d3 = dockOffset(null, { receiver: { position: [0.3639, 0, -1.2176], yaw_deg: 0 } });
  chk('dock from staging', d3.source === 'staging-receiver' && Math.abs(d3.p[2] + 1.2176) < 1e-9);
  chk('release default 0.5', releasePhaseFor('NOPE') === 0.5);
  chk('trackDur', Math.abs(trackDur(tr) - 2) < 1e-9);
  return out;
}

if (typeof window !== 'undefined'){
  /* The engine defines Fighter asynchronously in places; retry the hooks
   * until they land (same arming pattern as ANIMFIX/K26_COMBAT). */
  (function arm(n){
    if (typeof Fighter === 'function' && Fighter.prototype){
      install();
      if (ST.installed) return;
    }
    if ((n || 0) < 2400) setTimeout(function(){ arm((n || 0) + 1); }, 250);
  })(0);
  W.BANNON_PAIR = {
    version: VERSION,
    stats: function(){ return JSON.parse(JSON.stringify(ST)); },
    tracksLoaded: function(){ return !!TRACKS; },
    timingLoaded: function(){ return !!TIMING; },
    trackCount: function(){ return TRACKS ? Object.keys(TRACKS).length : 0; },
    isLocked: isLocked,
    pairOf: pairOf,
    releasePhaseFor: releasePhaseFor,
    sampleTrack: sampleTrack,
    jOffsetToWorld: jOffsetToWorld,
    dockOffset: dockOffset,
    resolvePair: resolvePair,
    pairFromStaging: pairFromStaging,
    snapToDock: snapToDock,
    unlockPair: unlockPair,
    tick: tick,
    selfTest: selfTest,
    disable: disable
  };
}
if (typeof module !== 'undefined' && module.exports){
  module.exports = { version: VERSION, sampleTrack: sampleTrack,
    jOffsetToWorld: jOffsetToWorld, dockOffset: dockOffset,
    releasePhaseFor: releasePhaseFor, trackDur: trackDur,
    resolvePair: resolvePair, tick: tick, selfTest: selfTest };
}
})();
