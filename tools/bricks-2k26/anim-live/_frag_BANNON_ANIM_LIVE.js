
(function(){
'use strict';
var PREFIX = 'MOD_';
var built = {};        /* clip_hash -> { clip, frames, fps, tracks, duration } */
var registered = {};   /* moveId -> { animKey, clipHash, receiverHash } */
var refusals = [];     /* { move, reason } — recorded, never silent */
var pendingFires = []; /* fire() calls still building */
var startAttackPatched = false;
var hookInstance = null;

function normHash(h){ return String(h || '').toUpperCase().replace(/^0X/, ''); }
function seam(){ return (typeof window !== 'undefined') ? window.BANNON_MOVE_EXECUTION_SEAM : null; }
function clipsBrick(){ return (typeof window !== 'undefined') ? window.BANNON_CLIPS2K26 : null; }
function animLib(){ if (typeof window === 'undefined') return null; window.ANIM_LIB = window.ANIM_LIB || []; return window.ANIM_LIB; }
function THREE_(){ return (typeof window !== 'undefined') ? window.THREE : (typeof THREE !== 'undefined' ? THREE : null); }

/* Demo's own conversion (bannon-models-fighting/demo.html). QD = 180 deg about X. */
function convertQ(q){ /* clip [w,x,y,z] -> three [x,y,z,w], D-conjugated */
  var THREE = THREE_();
  if (THREE && THREE.Quaternion){
    var qd = new THREE.Quaternion(1, 0, 0, 0);
    var qq = new THREE.Quaternion(q[1], q[2], q[3], q[0]);
    return qd.clone().multiply(qq).multiply(qd.clone().invert());
  }
  /* No THREE (node test): return the converted components as an array [x,y,z,w]. */
  var x = q[1], y = q[2], z = q[3], w = q[0];
  return [x, -y, -z, -w];
}
function convertT(t){ return [t[0] * 0.01, -t[1] * 0.01, -t[2] * 0.01]; } /* cm -> m, (x,-y,-z) */
function trackNameOf(hash){
  var b = clipsBrick();
  if (b && b.trackName) { var n = b.trackName(hash); if (n) return n; }
  return null;
}

/* Build a THREE.AnimationClip from a decoded clip record (raw named tracks).
   Skips, by the measured fixes: 'vector' entirely (tear), J_Root position
   (root motion = group), J_Opponent / J_Cam1 / J_Dock (helpers, no mesh). */
function buildThreeClip(hash){
  var h = normHash(hash);
  if (built[h]) return Promise.resolve(built[h]);
  var b = clipsBrick();
  if (!b || !b.loadClipAnim) return Promise.resolve({ ok:false, reason:'clips brick missing — BANNON_CLIPS2K26.loadClipAnim not found' });
  return b.loadClipAnim(h).then(function(rec){
    if (!rec || !rec.ok || !rec.clip) return { ok:false, reason:(rec && rec.reason) || 'clip fetch failed', clip_hash:h };
    var clip = rec.clip, fps = clip.fps || 60, frames = clip.frames || 0;
    var THREE = THREE_();
    var tracks = [], used = 0, skipped = 0;
    (clip.bones || []).forEach(function(bone){
      var name = trackNameOf(bone.hash);
      if (!name){ skipped++; return; }
      if (name === 'vector' || name === 'J_Opponent' || name === 'J_Cam1' || name === 'J_Dock'){ skipped++; return; }
      var q = bone.q, t = bone.t;
      if (q && q.length){
        var times = [], vals = [];
        for (var f = 0; f < q.length; f++){
          if (q[f] == null) continue;
          times.push(f / fps);
          var cq = convertQ(q[f]);
          if (Array.isArray(cq)) vals.push(cq[0], cq[1], cq[2], cq[3]);
          else vals.push(cq.x, cq.y, cq.z, cq.w);
        }
        if (times.length){
          tracks.push(THREE ? new THREE.QuaternionKeyframeTrack(name + '.quaternion', times, vals)
                            : { name:name + '.quaternion', times:times, values:vals, type:'quaternion' });
          used++;
        }
      }
      if (t && t.length && name !== 'J_Root'){
        var tt = [], tv = [];
        for (var g = 0; g < t.length; g++){
          if (t[g] == null) continue;
          tt.push(g / fps);
          var ct = convertT(t[g]);
          tv.push(ct[0], ct[1], ct[2]);
        }
        if (tt.length){
          tracks.push(THREE ? new THREE.VectorKeyframeTrack(name + '.position', tt, tv)
                            : { name:name + '.position', times:tt, values:tv, type:'vector' });
          used++;
        }
      }
    });
    if (!tracks.length) return { ok:false, reason:'no playable tracks for ' + h, clip_hash:h };
    var dur = frames / fps;
    var threeClip = THREE ? new THREE.AnimationClip(PREFIX + h, dur, tracks)
                          : { name:PREFIX + h, duration:dur, tracks:tracks };
    var out = { ok:true, clip_hash:h, clip:threeClip, frames:frames, fps:fps, duration:dur, tracks:tracks.length, joints:used, skipped:skipped };
    built[h] = out;
    return out;
  });
}

/* Register one decoded move in ANIM_LIB under 'MOD_<move-id>'. */
function registerMove(moveId){
  var s = seam();
  if (!s) return Promise.resolve({ ok:false, reason:'seam brick missing — BANNON_MOVE_EXECUTION_SEAM not loaded' });
  var res = s.resolve(moveId, { needReceiver:true });
  if (!res || !res.ok){
    /* Paired moves need an FK receiver; solo moves do not. Retry solo and
       record that paired play is not FK-evidenced for this move. */
    if (res && res.reason && res.reason.indexOf('no FK-evidenced receiver') >= 0){
      res = s.resolve(moveId, {});
    }
    if (!res || !res.ok){
      refusals.push({ move:moveId, reason:(res && res.reason) || 'seam resolve failed' });
      return Promise.resolve({ ok:false, move:moveId, reason:(res && res.reason) || 'seam resolve failed' });
    }
    if (!res.receiver) refusals.push({ move:moveId, reason:'paired receiver not FK-evidenced — attacker-only registration' });
  }
  var animKey = PREFIX + moveId;
  var hash = res.clipHash;
  return buildThreeClip(hash).then(function(bc){
    if (!bc.ok){ refusals.push({ move:moveId, reason:bc.reason }); return { ok:false, move:moveId, reason:bc.reason }; }
    var lib = animLib();
    if (lib && !lib.some(function(e){ return e.category === animKey; })){
      lib.push({ category:animKey, clip:bc.clip, fighter:null, move:moveId, clipHash:hash });
    }
    var recvHash = (res.receiver && res.receiver.clipHash) || null;
    registered[moveId] = { animKey:animKey, clipHash:hash, receiverHash:recvHash };
    return { ok:true, move:moveId, animKey:animKey, clipHash:hash, receiverHash:recvHash, tracks:bc.tracks, frames:bc.frames };
  });
}

/* Register every decoded move. Call at match load so startAttack is instant. */
function registerAll(){
  var s = seam();
  if (!s) return Promise.resolve({ ok:false, reason:'seam brick missing' });
  var moves = s.listMoves ? s.listMoves() : [];
  var decoded = moves.filter(function(m){ return m.status === 'decoded'; });
  var chain = Promise.resolve([]), out = [];
  decoded.forEach(function(m){
    chain = chain.then(function(){ return registerMove(m.id); }).then(function(r){ out.push(r); return out; });
  });
  return chain.then(function(){ return { ok:true, attempted:decoded.length, registered:Object.keys(registered).length, refused:refusals.slice() }; });
}

/* Play a pre-built clip on a fighter through the engine's own player. */
function playOn(fighter, animKey, clipHash){
  if (!fighter) return { ok:false, reason:'no fighter' };
  if (typeof fighter.playAnimClip === 'function'){
    try { fighter.playAnimClip(animKey, { loop:false, fadeIn:0.06, weight:1.0 }); return { ok:true, via:'playAnimClip', animKey:animKey }; }
    catch (e){ return { ok:false, reason:'playAnimClip threw: ' + (e && e.message) }; }
  }
  return { ok:false, reason:'fighter has no playAnimClip — engine player missing' };
}

/* Fire one move in a live match: seam resolve -> paired receiver -> play both.
   Async: builds clips first (registerAll at match load makes this instant). */
function fire(moveId, attacker, target, opts){
  opts = opts || {};
  var s = seam();
  if (!s) return Promise.resolve({ ok:false, reason:'seam brick missing' });
  var res = s.resolve(moveId, { needReceiver:true });
  if (!res || !res.ok){
    if (res && res.reason && res.reason.indexOf('no FK-evidenced receiver') >= 0){
      res = s.resolve(moveId, {});
    }
    if (!res || !res.ok) return Promise.resolve({ ok:false, move:moveId, reason:(res && res.reason) || 'seam resolve failed' });
  }
  var animKey = PREFIX + moveId;
  var hash = res.clipHash;
  var recvHash = (res.receiver && res.receiver.clipHash) || null;
  var p = Promise.resolve();
  if (!built[normHash(hash)]) p = p.then(function(){ return buildThreeClip(hash); });
  if (recvHash && !built[normHash(recvHash)]) p = p.then(function(){ return buildThreeClip(recvHash); });
  return p.then(function(){
    if (!built[normHash(hash)]) return { ok:false, move:moveId, reason:'clip build failed for ' + hash + ' — refusing, not playing' };
    if (recvHash && !built[normHash(recvHash)]) return { ok:false, move:moveId, reason:'receiver clip build failed for ' + recvHash + ' — refusing paired play' };
    if (!registered[moveId]){ var lib = animLib(); if (lib) lib.push({ category:animKey, clip:built[normHash(hash)].clip, fighter:null, move:moveId, clipHash:hash }); registered[moveId] = { animKey:animKey, clipHash:hash, receiverHash:recvHash }; }
    var att = playOn(attacker, animKey, hash);
    if (!att.ok) return { ok:false, move:moveId, reason:att.reason };
    var recv = { ok:true, played:false };
    if (target && recvHash){
      var lib2 = animLib();
      if (lib2 && !lib2.some(function(e){ return e.category === animKey && e.fighter === (target.name || null); })){
        lib2.push({ category:animKey, clip:built[normHash(recvHash)].clip, fighter:(target.name || null), move:moveId, clipHash:recvHash });
      }
      recv = playOn(target, animKey, recvHash); recv.played = !!recv.ok;
      if (!recv.ok) return { ok:false, move:moveId, reason:'receiver would not play: ' + recv.reason };
    } else if (target && !recvHash){
      refusals.push({ move:moveId, reason:'paired receiver missing — attacker-only play (same-slot receiver not in hand)' });
    }
    return { ok:true, live:false, move:moveId, clipHash:hash, receiverHash:recvHash, receiverPlayed:!!recv.played, attacker:att };
  });
}

/* Sync playClip for the seam's tick hook: plays PRE-BUILT clips only, refuses otherwise. */
function syncPlayClip(fighter, clip, target, opts){
  if (!clip || !clip.clipHash) return { ok:false, reason:'no clip hash' };
  var reg = registered[clip.move];
  var b = built[normHash(clip.clipHash)];
  if (!reg || !b) return { ok:false, reason:'clip not pre-built — call registerAll() at match load, then fire' };
  var att = playOn(fighter, reg.animKey, clip.clipHash);
  if (!att.ok) return att;
  if (target && clip.receiver && clip.receiver.clipHash){
    var rb = built[normHash(clip.receiver.clipHash)];
    if (!rb) return { ok:false, reason:'receiver clip not pre-built' };
    var r = playOn(target, reg.animKey, clip.receiver.clipHash);
    if (!r.ok) return r;
  }
  return { ok:true };
}

function getHook(){
  if (hookInstance) return hookInstance;
  var s = seam();
  if (!s || !s.createPlayMatchHook) return null;
  var diving = (typeof window !== 'undefined') ? window.BANNON_DIVING_FINISHERS : null;
  var comebacks = (typeof window !== 'undefined') ? window.BANNON_COMEBACKS_MULTIMAN : null;
  hookInstance = s.createPlayMatchHook({ diving:diving, comebacks:comebacks, playClip:syncPlayClip });
  return hookInstance;
}

/* Patch the engine's own attack entry point. A mod move (source 'FBX' with a
   MOD_ animKey, or carrying modMoveId) goes through the seam; everything else
   falls through to the engine's original startAttack untouched. */
function patchStartAttack(){
  if (startAttackPatched) return { ok:true, already:true };
  if (typeof window === 'undefined' || !window.Fighter || !window.Fighter.prototype || typeof window.Fighter.prototype.startAttack !== 'function'){
    return { ok:false, reason:'Fighter.prototype.startAttack not found yet — call patchStartAttack() again after the engine loads' };
  }
  var orig = window.Fighter.prototype.startAttack;
  window.Fighter.prototype.startAttack = function(mv){
    if (mv && ((mv.animKey && String(mv.animKey).indexOf(PREFIX) === 0) || mv.modMoveId)){
      var moveId = mv.modMoveId || String(mv.animKey).slice(PREFIX.length);
      var self = this, tgt = mv.target || null;
      var p = fire(moveId, self, tgt, {});
      pendingFires.push(p);
      p.then(function(r){ if (!r.ok) refusals.push({ move:moveId, reason:r.reason }); });
      return;
    }
    return orig.call(this, mv);
  };
  startAttackPatched = true;
  return { ok:true };
}

/* Patch the clips brick's stub toBannonClip with the proven FK retarget,
   when the fix + skeleton are both present. Playback does NOT depend on
   this — it builds THREE clips from raw named tracks (the demo's path). */
function patchToBannonClip(){
  var b = clipsBrick();
  var fix = (typeof window !== 'undefined') ? window.BANNON_TOBANNONCLIP_FIX : null;
  if (!b || !fix || !fix.toBannonClipFixed) return { ok:false, reason:'retarget fix or clips brick missing' };
  b.toBannonClip = function(clip, jointHashes, skel){
    if (!jointHashes || !skel) return { ok:false, reason:'skeleton_ref_26 not deployed — playback uses raw named tracks, not this path' };
    return fix.toBannonClipFixed(clip, jointHashes, skel);
  };
  return { ok:true };
}

function status(){
  var s = seam();
  var moves = s && s.listMoves ? s.listMoves() : [];
  return {
    live:false, /* set true only by the deploy step, never by this brick */
    version:'1.0.0',
    movesTotal:moves.length, movesDecoded:moves.filter(function(m){ return m.status === 'decoded'; }).length,
    movesDefsOnly:moves.filter(function(m){ return m.status === 'defs-only'; }).map(function(m){ return m.id; }),
    movesRegistered:Object.keys(registered).length,
    clipsBuilt:Object.keys(built).length,
    startAttackPatched:startAttackPatched,
    vectorMode:'root',
    refusals:refusals.slice(),
    blockers:[
      'Not deployed: this brick is spliced into a workspace engine copy only — live build still stale (5,614,597 B, 2026-11-22 16:49 GMT). Deploy = git-authenticated push of the spliced engine + redeploy to 132.145.194.139, then a phone check.',
      'Only the 27 decoded moves can play. The 8 defs-only moves have no clip anywhere and are refused, never faked.',
      'Paired play is FK-evidenced for Coup De Grace 2 (+ Rope Walk, same receiver) only. Other paired moves play attacker-only until their receivers are FK-evidenced.',
      'VECTOR_MODE conflict open: this brick uses root (fix-failed lane); the cutscene lane measured hips better for a lying receiver. Not settled.',
      'VPW2 clips (6,291 converted) and the remaining 2K26 banks (29 of 78) are not in this wire yet — same pattern, next batch.'
    ]
  };
}

var API = {
  PREFIX:PREFIX, registerMove:registerMove, registerAll:registerAll, fire:fire,
  buildThreeClip:buildThreeClip, playOn:playOn, getHook:getHook,
  patchStartAttack:patchStartAttack, patchToBannonClip:patchToBannonClip, status:status
};
if (typeof window !== 'undefined'){
  window.BANNON_ANIM_LIVE = API;
  try { patchToBannonClip(); } catch (e){}
  try { patchStartAttack(); } catch (e){}
}
if (typeof module !== 'undefined' && module.exports) module.exports = API;
})();
