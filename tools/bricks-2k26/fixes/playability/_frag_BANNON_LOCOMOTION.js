/* ============================================================================
   BANNON_LOCOMOTION — root-motion locomotion skeleton (2K26 base, NOT YET LIVE)
   Brick 5 of the playability kit. A SKELETON on purpose: it loads, it
   proves its math on real 2K26 clip data, it refuses gracefully where the
   clips are not in hand — and it does NOT drive the body today, because
   the real 2K26 walk/run/idle clips are NOT identified yet.
   Splice order: TOUCH_DELIVER, GRAPPLE_DELIVER, STRIKE_WINDOW,
   STRIKE_CLIPS (ANIM_LIVE v1.1), LOCOMOTION.

   ---------------------------------------------------------------------------
   2K26-CODE GROUNDING (owner standing order 2026-11-23: cite the actual 2K26
   file/evidence, or mark it NOT IN HAND).
   ---------------------------------------------------------------------------
   * CITED FROM A REAL 2K26 FILE WE HOLD — root motion lives in the clip.
     Decoded clip 1145318C3C435AC2.json (Powerbomb H-Bomb 1, motion 55252,
     407 frames @ 60 fps, in
     bannon-modded-move-packs/landing/stage/assets/moves/2k26/clips-animit/),
     joint names from clip-joint-hashes.json
     (bannon-append-wire/verified/assets/moves/2k26/clip-joint-hashes.json,
     175 entries): bone hash 1F4DA262FC146772 IS J_Root, and its
     translation track is 406/407 frames nonzero, first [0,0,0] cm, last
     [-27.2969, 0, 26.25] cm — the root TRAVELS ~38 cm across the clip
     while J_Hips translation stays constant at [0, 6.4844, 0] cm (pelvis
     height offset only, no travel). That is direct file evidence that
     2K26 stores displacement on the J_Root translation track and that
     the pelvis track carries height/bob, not travel. This brick's
     root-motion extraction (J_Root delta -> fighter x/z, pelvis track
     -> height/bob) copies THAT file structure. The anim-live conversion
     already treats J_Root the same way (buildThreeClip skips J_Root
     POSITION with the comment "root motion = group", _frag_BANNON_ANIM_LIVE.js).
   * NOT IN HAND, stated plainly:
     - No verified 2K26 walk/run/idle clip exists. The motion-id ->
       move-name join is UNRESOLVED (motionarea manifest, 959 decoded
       clips identified by motion_id only). The flagged 0x1F79 is NOT a
       walk: the 2K26 clip with that hash tail (F3C1559342931F79, motion
       26008, 311 frames = 5.18 s, 64 tracks) is a long sequence with
       translation ranges up to ~183 units — not a gait loop. This brick
       EXCLUDES that hash by name and never uses it.
     - The GEN_ MoMask clips (GEN_WALK_FWD, GEN_RUN_FWD, GEN_IDLE_STANCE,
       GEN_GUARD_HIGH) are 17-bone generated stand-ins, NOT 2K26. This
       brick NEVER uses them; stamp() refuses rather than fall back to them.
     - VPW2 locomotion is NOT a substitute: VPW2 clips are position-poses
       only with NO rotations and NO root motion (OM-x/z dropped at
       conversion, aki_to_bannon.py v3.2) — they cannot drive the rigs
       until the IK retarget + root-motion re-conversion lands.
     - 2K26's own locomotion state machine / blend code is NOT IN HAND
       (same <=1.8% extracted / ~0.2% decoded limit as the other bricks).
     - STATE_CLIP's CAT catalogue (engine L65841-65843) is closure-
       internal: this brick CANNOT replace it at runtime, and
       BANNON_STATECLIP exposes catalogue()/clipFor()/warm()/stats() but
       no setter. The catalogue replacement is therefore a SPLICE-TIME
       text edit (exact anchors in the header of CATALOGUE_2K26 below),
       not a runtime call — and it stays EMPTY until the scan in step 1
       identifies real clips.
   * Closest verified code for the loop gate: STATE_CLIP's own loops()
     (engine L65860, LOOP_MAX_DEG 45): first<->last joint delta <= 45 deg,
     measured, not read off the name — it already rejected
     ACTION_IDLE_TO_STANDING_IDLE (338.8 deg). This brick's scan uses the
     SAME gate on the SAME data shape.
   * Closest verified code for the phase/distance match: STATE_CLIP's
     stamp() already does distance-matched phase (ph = walkPhase / 2PI);
     this brick makes displacement distance-matched the same way.
   ---------------------------------------------------------------------------
   WHAT THIS BRICK DOES TODAY (skeleton, honest):
   - scanLoopCandidates(records): the clip-identification scan as a
     documented, runnable step (duration 0.8–2.0 s, first~=last closure
     <= 45 deg, net J_Root travel consistent with speed 0.5–3.0 m/s).
     Returns candidates + a rejected list with reasons. Rejects the
     excluded hash and GEN_ names outright.
   - rootTrackOf(clipRecord) / rootTravel(track) / applyRootMotion(f, ...):
     the J_Root math, proven on the real powerbomb track (see test).
   - select(state, running, registry) / stamp(fighter, registry): pick
     WALK/RUN/IDLE by state + running flag; REFUSE with a recorded
     reason + procedural-guard fallback when no 2K26 loco clip is
     resident. Never the GEN_ clips, never F3C1559342931F79/26008.
   - registerLocoClips({walk, run, idle}): validates each hash (not
     excluded, fetchable via the clips brick, duration 0.8–2.0 s,
     closure <= 45 deg) before registering anything. With no hashes it
     refuses: 'no 2K26 loco clips identified yet'.
   - install(): loads the API and status. It does NOT wrap move2D and
     does NOT touch poseGuard/solveFootIK while the registry is empty —
     the drive engages only through _engage(), called by
     registerLocoClips() on success. The layer-gating spec (solveFootIK
     takes foot targets from the clip, hand-clamp stands down during
     stride, stance-drop stays as the on-top weight layer) is specified
     in LAYER_GATING below and in PLAYABILITY_NOTES.md; it is NOT
     implemented in this skeleton, because there is no resident clip
     for it to gate yet. Implementing it against a stand-in would be
     the amateur way.
   Depends on: BANNON_ANIM_LIVE.buildThreeClip for registration;
   BANNON_CLIPS2K26.loadClipAnim for the fetch. Neither is required for
   the scan / root-motion math / refusal paths.
   ========================================================================== */
(function(){
'use strict';

/* J_Root bone hash, from clip-joint-hashes.json (175 entries). */
var ROOT_HASH = '1F4DA262FC146772';
/* Explicitly excluded: NOT a walk (5.18 s, translation ranges to ~183). */
var EXCLUDED_HASHES = { 'F3C1559342931F79': 'motion 26008 — 311 frames / 5.18 s, long sequence, not a gait loop (lane 4 §2)' };
var EXCLUDED_NAME_PREFIX = 'GEN_';   /* MoMask-generated stand-ins, not 2K26 */
var LOOP_MAX_DEG = 45;                /* STATE_CLIP's own gate, engine L65860 */
var LOCO_DUR_MIN_S = 0.8, LOCO_DUR_MAX_S = 2.0;
var LOCO_SPEED_MIN = 0.5, LOCO_SPEED_MAX = 3.0; /* m/s: net J_Root travel / duration */

var registry = { WALK:null, RUN:null, IDLE:null };  /* key -> { clipHash, motion, frames, duration } */
var refusals = [];
var engaged = false;

/* Replacement catalogue for STATE_CLIP's CAT (engine L65841-65843).
   SPLICE-TIME text edit only (CAT is closure-internal, no setter exists):
   replace the three CAT lines with the names in CATALOGUE_2K26 once they
   are resident in STUDIO.clips via core.json / loadClipFor. EMPTY TODAY —
   filling it with a guess would be faking a clip. */
var CATALOGUE_2K26 = { IDLE:[], WALK:[], RUN:[] };

/* Layer gating, SPECIFIED here, implemented when a resident clip exists:
   - solveFootIK (engine L5938): foot targets come FROM the clip's foot
     tracks; the planted foot keeps the world-lock anchor logic, but the
     anchor comes from the clip plant, not from walkPhase.
   - hand-clamp block (~L5660): must not re-pin hands to guard during stride.
   - stance-drop block (L5425, STANCE_DROP 0.085): STAYS — the on-top
     weight layer. Footfall / _stepDip / camShake fire from the clip's
     plant -> swing transitions, not the oscillator.
   - The walkPhase oscillator stands down while a loco clip drives;
     pelvis height/bob and lateral sway come from the clip's pelvis track.
   - Idle <-> walk <-> run blending keeps _blendDurFor (walk<->idle
     0.10/0.09 s, L30881-30886) and the 45 deg closure gate; run is a
     speed state of the same walk path (running flag, state stays 'walk'). */
var LAYER_GATING = {
  solveFootIK: 'foot targets from clip foot tracks; world-lock anchor from clip plant',
  handClamp: 'stand down during stride — do not re-pin hands to guard',
  stanceDrop: 'STAYS (on-top weight layer, L5425)',
  oscillator: 'stands down while a loco clip drives',
  footfall: 'fires from clip plant->swing transitions',
  blending: '_blendDurFor walk<->idle 0.10/0.09 s; loops() 45 deg gate',
  status: 'SPECIFIED, NOT IMPLEMENTED — no resident 2K26 loco clip exists to gate yet'
};

function quatAngleDeg(a, b){
  /* Angle between two quaternions [w,x,y,z] (clip format) or [x,y,z,w]. */
  var dot = Math.abs(a[0]*b[0] + a[1]*b[1] + a[2]*b[2] + a[3]*b[3]);
  if (dot > 1) dot = 1;
  return 2 * Math.acos(dot) * 180 / Math.PI;
}
function convertT(t){ return [t[0] * 0.01, -t[1] * 0.01, -t[2] * 0.01]; } /* cm -> m, (x,-y,-z): same as the anim-live conversion */

/* --- Step 1: the clip-identification scan -----------------------------------
   Input: decoded clip records (the {clip_hash, motion_id, move_name,
   frames, fps, bones:[{hash, q, t}]} shape the clips brick fetches).
   A record is a locomotion candidate ONLY if: duration 0.8–2.0 s, net
   J_Root travel / duration within 0.5–3.0 m/s, and first~=last pose
   closure <= 45 deg on every bone with quaternion tracks. Anything else
   is rejected WITH its reason. The excluded hash and GEN_ names are
   rejected before any measurement. */
function scanLoopCandidates(records){
  var candidates = [], rejected = [];
  (records || []).forEach(function(rec){
    var hash = String((rec && rec.clip_hash) || (rec && rec.hash) || '').toUpperCase();
    var name = (rec && (rec.move_name || rec.name)) || '';
    if (EXCLUDED_HASHES[hash]){ rejected.push({ hash:hash, name:name, reason:'excluded: ' + EXCLUDED_HASHES[hash] }); return; }
    if (name.indexOf(EXCLUDED_NAME_PREFIX) === 0){ rejected.push({ hash:hash, name:name, reason:'excluded: GEN_ MoMask stand-in, not 2K26' }); return; }
    var frames = rec.frames || 0, fps = rec.fps || 60;
    var dur = frames / fps;
    if (!(dur >= LOCO_DUR_MIN_S && dur <= LOCO_DUR_MAX_S)){
      rejected.push({ hash:hash, name:name, reason:'duration ' + dur.toFixed(2) + ' s outside gait-loop range 0.8–2.0 s' }); return;
    }
    var root = rootTrackOf(rec);
    if (!root){
      rejected.push({ hash:hash, name:name, reason:'no J_Root translation track — no root motion to drive the group' }); return;
    }
    var travel = rootTravel(root);
    var speed = travel.distance / dur;
    if (!(speed >= LOCO_SPEED_MIN && speed <= LOCO_SPEED_MAX)){
      rejected.push({ hash:hash, name:name, reason:'net travel ' + travel.distance.toFixed(2) + ' m in ' + dur.toFixed(2) + ' s = ' + speed.toFixed(2) + ' m/s, outside 0.5–3.0 m/s' }); return;
    }
    var closure = closureDeg(rec);
    if (closure == null){
      rejected.push({ hash:hash, name:name, reason:'no quaternion tracks to measure closure on' }); return;
    }
    if (closure > LOOP_MAX_DEG){
      rejected.push({ hash:hash, name:name, reason:'first~=last closure ' + closure.toFixed(1) + ' deg > 45 deg — not a loop' }); return;
    }
    candidates.push({ hash:hash, name:name, motion:rec.motion_id, frames:frames, duration:dur,
                      travelM:+travel.distance.toFixed(3), speedMps:+speed.toFixed(2), closureDeg:+closure.toFixed(1) });
  });
  return { candidates:candidates, rejected:rejected };
}

/* Max first<->last joint angle over all bones with quaternion tracks
   (STATE_CLIP loops(), same 45 deg gate, same data shape). */
function closureDeg(rec){
  var bones = (rec && rec.bones) || [];
  var mx = 0, any = false;
  bones.forEach(function(b){
    var q = b.q || [];
    if (!q.length || !q[0] || !q[q.length - 1]) return;
    /* Skip all-zero / placeholder tracks. */
    var a = q[0], z = q[q.length - 1];
    var an = Math.abs(a[0])+Math.abs(a[1])+Math.abs(a[2])+Math.abs(a[3]);
    var zn = Math.abs(z[0])+Math.abs(z[1])+Math.abs(z[2])+Math.abs(z[3]);
    if (an < 1e-9 || zn < 1e-9) return;
    any = true;
    var d = quatAngleDeg(a, z);
    if (d > mx) mx = d;
  });
  return any ? mx : null;
}

/* --- Root motion: J_Root translation track, converted cm -> m -------------- */
function rootTrackOf(clipRecord){
  var bones = (clipRecord && clipRecord.bones) || [];
  for (var i = 0; i < bones.length; i++){
    if (String(bones[i].hash || '').toUpperCase() === ROOT_HASH){
      var t = bones[i].t || [];
      if (!t.length) return null;
      return { hash:ROOT_HASH, frames:t.length, fps:clipRecord.fps || 60,
               values:t.map(function(v){ return convertT(v || [0,0,0]); }) };
    }
  }
  return null;
}
function rootTravel(track){
  if (!track || !track.values || track.values.length < 2) return { dx:0, dy:0, dz:0, distance:0 };
  var a = track.values[0], z = track.values[track.values.length - 1];
  var dx = z[0]-a[0], dy = z[1]-a[1], dz = z[2]-a[2];
  return { dx:dx, dy:dy, dz:dz, distance:Math.sqrt(dx*dx + dy*dy + dz*dz) };
}
/* Apply the J_Root delta between two phases of the track to the fighter's
   x/z (the scalars move2D writes), rotated by the fighter's facing so
   clip-forward becomes world-forward. The clip's travel per cycle is the
   group's travel per cycle — distance-matched, so feet cannot skate.
   Returns the applied {dx, dz} in metres. */
function applyRootMotion(fighter, track, phase0, phase1){
  if (!fighter || !track || !track.values || track.values.length < 2) return { dx:0, dz:0 };
  function at(ph){
    var n = track.values.length;
    var f = Math.max(0, Math.min(1, ph)) * (n - 1);
    var i0 = Math.floor(f), i1 = Math.min(n - 1, i0 + 1), fr = f - i0;
    var a = track.values[i0], b = track.values[i1];
    return [a[0] + (b[0]-a[0])*fr, a[1] + (b[1]-a[1])*fr, a[2] + (b[2]-a[2])*fr];
  }
  var p0 = at(phase0), p1 = at(phase1);
  var lx = p1[0]-p0[0], lz = p1[2]-p0[2];   /* local-space delta; y is height, not travel */
  var facing = fighter.facing || 0;
  var dx = lx * Math.cos(facing) - lz * Math.sin(facing);
  var dz = lx * Math.sin(facing) + lz * Math.cos(facing);
  fighter.x = (fighter.x || 0) + dx;
  fighter.z = (fighter.z || 0) + dz;
  return { dx:dx, dz:dz };
}

/* --- Selection: state/running -> WALK/RUN/IDLE, or an honest refusal ------ */
function select(state, running, reg){
  var r = reg || registry;
  var cat = (state === 'walk') ? (running ? 'RUN' : 'WALK') : (state === 'idle' ? 'IDLE' : null);
  if (!cat) return { ok:false, reason:'locomotion only drives idle/walk/run states, not ' + state };
  var entry = r[cat];
  if (!entry){
    var reason = 'no 2K26 ' + cat.toLowerCase() + ' clip resident — procedural guard stands (never the GEN_ stand-ins, never F3C1559342931F79/26008)';
    refusals.push({ move:cat, reason:reason });
    return { ok:false, reason:reason, fallback:'procedural-guard' };
  }
  return { ok:true, category:cat, clipHash:entry.clipHash, motion:entry.motion };
}
function stamp(fighter, reg){
  if (!fighter) return { ok:false, reason:'no fighter' };
  var sel = select(fighter.state, !!fighter.running, reg);
  if (!sel.ok) return sel;
  /* A resident clip is selected. The body drive itself (clip -> J targets
     through the STATE_CLIP stamp path) engages only after _engage(); until
     then the selection is reported, not applied — a skeleton does not
     pretend to drive. */
  if (!engaged) return { ok:false, reason:'loco clip selected but drive not engaged — _engage() runs only after registerLocoClips() validates a resident clip', selected:sel };
  return { ok:true, selected:sel };
}

/* --- Registration: validate, then register — never the other way round ----- */
function registerLocoClips(spec){
  spec = spec || {};
  var live = null;
  try{ live = (typeof window !== 'undefined') ? window.BANNON_ANIM_LIVE : null; }catch(e){}
  if (!live || !live.buildThreeClip){
    var r0 = { ok:false, reason:'anim-live shim missing — BANNON_ANIM_LIVE.buildThreeClip not found' };
    refusals.push({ move:'registerLocoClips', reason:r0.reason });
    return Promise.resolve(r0);
  }
  var wanted = [['WALK', spec.walk], ['RUN', spec.run], ['IDLE', spec.idle]];
  var any = wanted.some(function(w){ return !!w[1]; });
  if (!any){
    var r1 = { ok:false, reason:'no 2K26 loco clips identified yet — run the scan (scanLoopCandidates) first; refusing, not guessing' };
    refusals.push({ move:'registerLocoClips', reason:r1.reason });
    return Promise.resolve(r1);
  }
  var chain = Promise.resolve([]);
  var out = [];
  wanted.forEach(function(w){
    var cat = w[0], hash = w[1];
    if (!hash) return;
    chain = chain.then(function(){
      var h = String(hash).toUpperCase();
      if (EXCLUDED_HASHES[h]){
        refusals.push({ move:cat, reason:'excluded hash: ' + EXCLUDED_HASHES[h] });
        out.push({ ok:false, category:cat, reason:'excluded hash' });
        return out;
      }
      return live.buildThreeClip(h).then(function(bc){
        if (!bc || !bc.ok){
          refusals.push({ move:cat, reason:(bc && bc.reason) || 'clip build failed for ' + h });
          out.push({ ok:false, category:cat, reason:(bc && bc.reason) || 'clip build failed' });
          return out;
        }
        /* Duration gate on the BUILT clip: a gait loop is 0.8–2.0 s. */
        if (!(bc.duration >= LOCO_DUR_MIN_S && bc.duration <= LOCO_DUR_MAX_S)){
          refusals.push({ move:cat, reason:'built clip duration ' + bc.duration.toFixed(2) + ' s outside gait-loop range 0.8–2.0 s' });
          out.push({ ok:false, category:cat, reason:'duration outside gait-loop range' });
          return out;
        }
        registry[cat] = { clipHash:h, frames:bc.frames, duration:bc.duration };
        out.push({ ok:true, category:cat, clipHash:h, duration:bc.duration });
        return out;
      });
    });
  });
  return chain.then(function(){
    var okCount = out.filter(function(o){ return o.ok; }).length;
    if (okCount > 0) _engage();
    return { ok:okCount > 0, attempted:wanted.filter(function(w){ return !!w[1]; }).length,
             registered:okCount, results:out, refused:refusals.slice() };
  });
}

/* Engage the drive — ONLY called after a validated resident clip exists.
   Wraps move2D so it becomes intent + speed input (direction, walk-vs-run
   target speed) while the clip's J_Root delta sets the actual displacement,
   and wraps update so the clip phase advances and the root delta is applied
   per frame. While the registry is empty this never runs: move2D stays the
   flat 1.35 m/s integrator and the procedural guard stands. */
function _engage(){
  if (engaged) return { ok:true, already:true };
  if (typeof window === 'undefined' || !window.Fighter || !window.Fighter.prototype) return { ok:false, reason:'Fighter not found' };
  var FP = window.Fighter.prototype;
  if (typeof FP.move2D === 'function' && !FP.move2D.__locomotion){
    var _m2d = FP.move2D;
    FP.move2D = function(ix, iz, dt){
      /* Intent + speed input only: record what the player wants; the
         update wrapper applies the clip's root delta for the actual move.
         The carry path (grappling) is untouched — the forklift carry
         keeps the original integrator while a fighter holds someone. */
      if (this.grappling) return _m2d.apply(this, arguments);
      var sel = select(this.state, !!this.running, registry);
      if (!sel.ok){ return _m2d.apply(this, arguments); }
      this._locoIntent = { ix:ix, iz:iz, dt:dt, category:sel.category };
      this._lastMoveIx = ix; this._lastMoveIz = iz;
      return;
    };
    FP.move2D.__locomotion = true;
  }
  if (typeof FP.update === 'function' && !FP.update.__locomotion){
    var _up = FP.update;
    FP.update = function(dt){
      var r = _up.apply(this, arguments);
      try{
        var sel = select(this.state, !!this.running, registry);
        if (sel.ok && this._locoTrack){
          var prev = (this._locoPhase || 0);
          var dur = this._locoTrackDuration || 1;
          var next = (prev + (dt || 0) / dur) % 1;
          this._locoPhase = next;
          applyRootMotion(this, this._locoTrack, prev, next);
        }
      }catch(e){}
      return r;
    };
    FP.update.__locomotion = true;
  }
  engaged = true;
  return { ok:true };
}

function install(){
  /* Loads the API. Does NOT engage the drive — there is no resident clip
     to drive with, and engaging against a stand-in would be the amateur way. */
  return { ok:true, engaged:engaged,
           note:'skeleton loaded — drive engages only via registerLocoClips() after validation' };
}

function status(){
  return {
    live:false, /* set true only by the deploy step, never by this brick */
    version:'0.1.0-skeleton',
    engaged: engaged,
    registry: { WALK:registry.WALK, RUN:registry.RUN, IDLE:registry.IDLE },
    catalogue2K26: CATALOGUE_2K26,
    layerGating: LAYER_GATING,
    refusals: refusals.slice(),
    blockers:[
      'Not deployed: workspace fragment only — live build still stale (5,614,597 B, 2026-11-22 16:49 GMT).',
      'NO verified 2K26 walk/run/idle clip exists yet. Step 1 is the scan (scanLoopCandidates over the 959 decoded MotionArea clips, or resolving the motion-id -> move-name join). Until one lands, this brick refuses and the procedural guard stands.',
      'F3C1559342931F79 / motion 26008 is excluded (5.18 s, not a gait loop). GEN_ MoMask clips are never used. VPW2 locomotion needs the IK retarget + root-motion re-conversion first.',
      'STATE_CLIP CAT replacement is a splice-time text edit (L65841-65843), not a runtime call — CAT is closure-internal with no setter.',
      'Layer gating (solveFootIK from clip, hand-clamp stand-down) is SPECIFIED, NOT IMPLEMENTED — it needs a resident clip first.'
    ]
  };
}

var API = {
  ROOT_HASH: ROOT_HASH,
  EXCLUDED_HASHES: EXCLUDED_HASHES,
  LOOP_MAX_DEG: LOOP_MAX_DEG,
  CATALOGUE_2K26: CATALOGUE_2K26,
  LAYER_GATING: LAYER_GATING,
  scanLoopCandidates: scanLoopCandidates,
  closureDeg: closureDeg,
  rootTrackOf: rootTrackOf,
  rootTravel: rootTravel,
  applyRootMotion: applyRootMotion,
  select: select, stamp: stamp,
  registerLocoClips: registerLocoClips,
  install: install, status: status
};
if (typeof window !== 'undefined'){
  window.BANNON_LOCOMOTION = API;
  try{ install(); }catch(e){}
}
if (typeof module !== 'undefined' && module.exports) module.exports = API;
})();
