/* ============================================================================
   BANNON_ANIM_LIVE — STRIKE CLIPS (v1.1 extension)
   Brick 4 of the playability kit. Extends the anim-live shim with
   registerStrikeClips(): the landed 2K26 STOCK strike motions, registered
   in ANIM_LIB under STRIKE_ keys through the SAME buildThreeClip path the
   27 mod moves use. Wires the existing playerAttack branches to carry the
   clip, and hooks registerAll() + registerStrikeClips() into match load.
   Splice order: TOUCH_DELIVER, GRAPPLE_DELIVER, STRIKE_WINDOW,
   STRIKE_CLIPS (ANIM_LIVE v1.1), LOCOMOTION.
   Load AFTER BANNON_ANIM_LIVE (it needs buildThreeClip / playOn).

   ---------------------------------------------------------------------------
   2K26-CODE GROUNDING (owner standing order 2026-11-23: cite the actual 2K26
   file/evidence, or mark it NOT IN HAND).
   ---------------------------------------------------------------------------
   * The clip identities below are CITED from a real 2K26 file we hold:
     bannon-modded-move-packs/landing/stage/assets/moves/2k26/clips-animit/
     clips-manifest.json (234 rows: motion_id -> move_name -> clip_hash ->
     frames/fps/source bank). Every hash, frame count and source bank in
     STRIKE_CLIPS below was read out of that manifest on 2026-11-23:
       chop 4662 'Reach - Chop' -> 17926A6CD2694320, 138f @60 = 2.3 s,
         MotionArea_04650_05000.clips, bakedfile03 (the ONLY 2K26 clip
         proven live in a match, clipCatalog L88189)
       clothesline 11704 'Sliding Clothesline 1' -> 650300B75FD7102D,
         189f = 3.15 s, 73 tracks (shortest full-skeleton variant)
       clothesline 18152 'Sliding Clothesline 2' -> DDA853BB4CF3A88D,
         302f = 5.03 s, 73 tracks (only full-skeleton variant)
       clothesline 11706 'Kneeling Clothesline' -> BD06C923BF4124D3,
         298f = 4.97 s, 73 tracks
       running forearm 54 'Running Forearm vs Apron' -> FB73B9FF458A72A1,
         138f = 2.3 s, 64 tracks
       corner elbow 132 'Corner Front Breaker - Right Elbow to Head'
         -> 3E067FB6643DD2C2, 228f = 3.8 s, 73 tracks
       corner elbow 133 'Rear Kneeling Breaker - Back Elbow to Gut'
         -> ADC23899BFF5A95B, 226f = 3.77 s, 64 tracks
       grounded kick 130 'Supine Upper Breaker - Kick to Head'
         -> 3AF6984C790147DF, 160f = 2.67 s, 64 tracks
     Pick rule, stated so it can be checked: shortest full-skeleton
     (64/73-track) variant per motion; 26-track reduced variants not used.
   * HONEST LIMIT, verified 2026-11-23: NONE of these 8 clip JSONs is
     present in this sandbox. The landing dir holds only the 136 mod-pack
     clips (motion ids 26357+ etc.); the sim repo assets hold 233 files
     but not these hashes. Lane 2 probed them 200 on the LIVE server
     (chop 17926A6CD2694320: 200, 479,180 B). So registerStrikeClips()
     fetches at RUNTIME through the clips brick's loadClipAnim (same as
     the mod clips) and REFUSES on fetch-failed — in this sandbox that
     means all 8 refuse, with zero fake entries. The headless test proves
     the table matches the manifest, proves the build path on a real
     in-hand 2K26 clip record through the identical buildThreeClip code,
     and proves the refusal behaviour. Live-server fetch is the remaining
     live proof. Never a chop standing in for a jab: the 25 plain button
     strikes have NO entry in the table and keep the procedural pose +
     the strike-window brick until their 2K26 clips are extracted
     (5,890 banks unextracted).
   * Attacker-only: these are solo strikes; no FK receiver is evidenced
     for any of them in the seam, and none is needed — a solo strike has
     no receiver. (Contrast the grapple wire, where paired play without
     an FK receiver is refused.)
   * Branch wiring is by the EXACT move names playerAttack builds
     (engine L15136-15256): 'KNIFE-EDGE CHOP · CORNER', the three
     *LARIAT names, 'OVER-THE-ROPE FOREARM', 'BACK ELBOW · CORNER',
     grounded kicks (height GROUND + KICK limb + HEAD zone). Where no
     playerAttack move matches a motion, the clip is registered but
     UNWIRED and that is recorded (132 has no front-elbow corner move
     to attach to; RUNNING SHOULDER TACKLE is a tackle, not a lariat).
     The wrapper calls the ORIGINAL startAttack FIRST (so state='attack'
     and poseAttack hit registration still run — this is different from
     the MOD_ path, which replaces the move) and plays the clip on top.
     On a procedural-only body with no bound model, playAnimClip is a
     silent no-op (lane 4 §1.4a: _b53_initMixer returns early without
     this.model) and the procedural pose + strike-window brick still
     land the hit — the clip is the base layer where a model is bound,
     never a blocker.
   ---------------------------------------------------------------------------
   Depends on: BANNON_ANIM_LIVE (buildThreeClip, playOn, registerAll) and
   BANNON_CLIPS2K26 (loadClipAnim). If absent, install() records the
   blocker and returns {ok:false}; nothing is faked.
   ========================================================================== */
(function(){
'use strict';

/* motion -> clip hash, cited from clips-manifest.json (see header). */
var STRIKE_CLIPS = [
  { key:'STRIKE_CHOP',            motion:4662,  name:'Reach - Chop',                          hash:'17926A6CD2694320', frames:138, fps:60 },
  { key:'STRIKE_CLOTHESLINE_1',   motion:11704, name:'Sliding Clothesline 1',                 hash:'650300B75FD7102D', frames:189, fps:60 },
  { key:'STRIKE_CLOTHESLINE_2',   motion:18152, name:'Sliding Clothesline 2',                 hash:'DDA853BB4CF3A88D', frames:302, fps:60 },
  { key:'STRIKE_CLOTHESLINE_KNEEL', motion:11706, name:'Kneeling Clothesline',                hash:'BD06C923BF4124D3', frames:298, fps:60 },
  { key:'STRIKE_RUNNING_FOREARM', motion:54,    name:'Running Forearm vs Apron',              hash:'FB73B9FF458A72A1', frames:138, fps:60 },
  { key:'STRIKE_CORNER_ELBOW_R',  motion:132,   name:'Corner Front Breaker - Right Elbow to Head', hash:'3E067FB6643DD2C2', frames:228, fps:60 },
  { key:'STRIKE_CORNER_ELBOW_REAR', motion:133, name:'Rear Kneeling Breaker - Back Elbow to Gut',  hash:'ADC23899BFF5A95B', frames:226, fps:60 },
  { key:'STRIKE_GROUNDED_KICK',   motion:130,   name:'Supine Upper Breaker - Kick to Head',   hash:'3AF6984C790147DF', frames:160, fps:60 }
];

var installed = { startAttack:false, matchLoad:false };
var registered = {};   /* STRIKE_ key -> { clipHash, motion, frames } */
var refusals = [];
var unwired = [
  { key:'STRIKE_CORNER_ELBOW_R', reason:'no front-elbow corner move exists in playerAttack to attach motion 132 to (CORNER_S jab is the chop; CORNER_B jab is the back elbow -> 133). Registered, unwired — never forced onto a forearm smash.' },
  { key:'STRIKE_CLOTHESLINE_1', note:'RUNNING SHOULDER TACKLE is a tackle, not a lariat — it is NOT wired to the clothesline clip.' }
];

function animLive(){
  try{ return (typeof window !== 'undefined') ? window.BANNON_ANIM_LIVE : null; }
  catch(e){ return null; }
}
function animLib(){
  if (typeof window === 'undefined') return null;
  window.ANIM_LIB = window.ANIM_LIB || [];
  return window.ANIM_LIB;
}

/* Register the stock strike motions in ANIM_LIB under STRIKE_ keys, via
   the same buildThreeClip path as the mod moves. Fetch/build failure ->
   refusal recorded, NO entry. Never a fake entry. */
function registerStrikeClips(){
  var live = animLive();
  if (!live || !live.buildThreeClip){
    var r = { ok:false, reason:'anim-live shim missing — BANNON_ANIM_LIVE.buildThreeClip not found' };
    refusals.push({ move:'registerStrikeClips', reason:r.reason });
    return Promise.resolve(r);
  }
  var chain = Promise.resolve([]);
  var out = [];
  STRIKE_CLIPS.forEach(function(entry){
    chain = chain.then(function(){
      return live.buildThreeClip(entry.hash).then(function(bc){
        if (!bc || !bc.ok){
          refusals.push({ move:entry.key, reason:(bc && bc.reason) || 'clip build failed for ' + entry.hash });
          out.push({ ok:false, key:entry.key, motion:entry.motion, reason:(bc && bc.reason) || 'clip build failed' });
          return out;
        }
        var lib = animLib();
        if (lib && !lib.some(function(e){ return e.category === entry.key; })){
          lib.push({ category:entry.key, clip:bc.clip, fighter:null, move:entry.key, clipHash:entry.hash, motion:entry.motion });
        }
        registered[entry.key] = { clipHash:entry.hash, motion:entry.motion, frames:bc.frames, duration:bc.duration };
        out.push({ ok:true, key:entry.key, motion:entry.motion, clipHash:entry.hash, frames:bc.frames });
        return out;
      });
    });
  });
  return chain.then(function(){
    return { ok:true, attempted:STRIKE_CLIPS.length,
             registered:Object.keys(registered).length,
             results:out, refused:refusals.slice() };
  });
}

/* Which stock clip, if any, belongs on this playerAttack move. Exact
   move names only — never a chop standing in for a jab. Returns the
   STRIKE_CLIPS entry or null. */
function strikeClipForMove(mv){
  if (!mv) return null;
  var name = mv.name || '';
  if (name.indexOf('KNIFE-EDGE CHOP') === 0) return STRIKE_CLIPS[0];                       /* chop 4662 */
  if (name === 'RUNNING LARIAT' || name === 'REBOUND LARIAT' || name === 'LEAPING LARIAT')
    return STRIKE_CLIPS[1];                                                                /* clothesline 11704 */
  if (name === 'OVER-THE-ROPE FOREARM') return STRIKE_CLIPS[4];                            /* running forearm 54 */
  if (name === 'BACK ELBOW · CORNER') return STRIKE_CLIPS[6];                              /* back elbow 133 */
  if (mv.height === 'GROUND' && mv.limb && String(mv.limb).indexOf('KICK') >= 0 &&
      mv._groundZone === 'HEAD') return STRIKE_CLIPS[7];                                   /* grounded kick 130 */
  return null;
}

/* Wire the branches: wrap startAttack, call the original FIRST (the move
   must still set state='attack' so poseAttack registers the hit), then
   play the registered strike clip on top via the shim's playOn. MOD_
   moves are left entirely to the shim's own patch. */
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
    /* MOD_ moves belong to the shim's patch — never touch them here. */
    if (mv && ((mv.animKey && String(mv.animKey).indexOf('MOD_') === 0) || mv.modMoveId)){
      return _orig.call(this, mv);
    }
    var r = _orig.call(this, mv);
    try{
      var entry = strikeClipForMove(mv);
      if (entry && registered[entry.key]){
        var played = live.playOn(this, entry.key, entry.hash);
        if (!played || !played.ok){
          refusals.push({ move:entry.key, reason:(played && played.reason) || 'playOn refused' });
        }
      }
      /* entry null -> a plain button strike with no 2K26 clip: procedural
         pose + strike-window brick, deliberately. Nothing is faked. */
    }catch(e){}
    return r;
  };
  window.Fighter.prototype.startAttack.__strikeClips = true;
  installed.startAttack = true;
  return { ok:true };
}

/* Match-load hook: registerAll() + registerStrikeClips() when a match
   starts. Today NOTHING calls registerAll() — without this hook the
   registration never happens and the wire is dead on arrival. Wraps
   window.startFight (retries until it exists, same pattern as the
   lift-physics arm). Fire-and-forget; failures are recorded, never fatal. */
function hookMatchLoad(){
  if (installed.matchLoad) return { ok:true, already:true };
  var tries = 0;
  function attempt(){
    tries++;
    var cur = null;
    try{ cur = (typeof window !== 'undefined') ? window.startFight : null; }catch(e){}
    if (typeof cur !== 'function'){
      if (tries < 80) setTimeout(attempt, 250);
      else refusals.push({ where:'matchLoad', reason:'window.startFight never appeared — call hookMatchLoad() again, or call registerAll() + registerStrikeClips() from match setup' });
      return { ok:false, reason:'window.startFight not present yet' };
    }
    if (cur.__strikeClips){ installed.matchLoad = true; return { ok:true, already:true }; }
    var wrapped = function(){
      var r = cur.apply(this, arguments);
      try{
        var live = animLive();
        if (live && live.registerAll){
          var p1 = live.registerAll();
          if (p1 && p1.catch) p1.catch(function(e){ refusals.push({ move:'registerAll@matchLoad', reason:String(e && e.message || e) }); });
        }
        var p2 = registerStrikeClips();
        if (p2 && p2.catch) p2.catch(function(e){ refusals.push({ move:'registerStrikeClips@matchLoad', reason:String(e && e.message || e) }); });
      }catch(e){
        refusals.push({ move:'matchLoad', reason:String(e && e.message || e) });
      }
      return r;
    };
    wrapped.__strikeClips = true;
    try{ window.startFight = wrapped; }catch(e){}
    installed.matchLoad = true;
    return { ok:true };
  }
  return attempt();
}

function install(){
  var a = installStartAttackWrap();
  var b = hookMatchLoad();
  return { ok: !!(a.ok), startAttack: a, matchLoad: b,
           blockers: (!a.ok) ? ['install incomplete — retry install() after the engine + anim-live shim load'] : [] };
}

function status(){
  return {
    live:false, /* set true only by the deploy step, never by this brick */
    version:'1.1.0',
    clips: STRIKE_CLIPS.map(function(e){ return { key:e.key, motion:e.motion, hash:e.hash, frames:e.frames }; }),
    installed: { startAttack: installed.startAttack, matchLoad: installed.matchLoad },
    registered: Object.keys(registered).slice(),
    unwired: unwired.slice(),
    refusals: refusals.slice(),
    blockers:[
      'Not deployed: workspace fragment only — live build still stale (5,614,597 B, 2026-11-22 16:49 GMT). Deploy = splice into the engine + redeploy + phone check.',
      'Stock strike clip JSONs are NOT in this sandbox (see header): in-sandbox registration refuses on fetch-failed. They are 200 on the live server; live fetch is the remaining proof. The 137 mod clip JSONs are ALSO 404 on live today and must ride the same deploy.',
      'The 25 plain button strikes have no 2K26 clip in the landed set — procedural pose + strike-window brick until the plain jab/cross/kick extraction batch lands (5,890 banks unextracted). Never a chop standing in for a jab.',
      'playAnimClip needs a bound model (this.model); on a procedural-only body it is a silent no-op and the hit still lands procedurally.'
    ]
  };
}

var API = {
  STRIKE_CLIPS: STRIKE_CLIPS,
  registerStrikeClips: registerStrikeClips,
  strikeClipForMove: strikeClipForMove,
  installStartAttackWrap: installStartAttackWrap,
  hookMatchLoad: hookMatchLoad,
  install: install, status: status
};
if (typeof window !== 'undefined'){
  window.BANNON_ANIM_LIVE_STRIKE_CLIPS = API;
  /* Attach to the shim as v1.1 so match code can call it one way. */
  try{ if (window.BANNON_ANIM_LIVE) window.BANNON_ANIM_LIVE.registerStrikeClips = registerStrikeClips; }catch(e){}
  try{ install(); }catch(e){}
}
if (typeof module !== 'undefined' && module.exports) module.exports = API;
})();
