/* ============================================================================
   BANNON_GRAPPLE_DELIVER — the delivery half of the grapple fix
   Brick 1 of the playability kit. Install AFTER BANNON_TOUCH_DELIVER: the
   touch brick stamps _liftWallT0 and maintains _deliverQueued, which the
   ZONE wrap below reads. Splice order: TOUCH_DELIVER, GRAPPLE_DELIVER,
   STRIKE_WINDOW, STRIKE_CLIPS (ANIM_LIVE v1.1), LOCOMOTION, STRUGGLE_OUT.
   Additive wrappers only. No engine file is edited by this fragment; the
   canonical source edits are quoted in the comments for the merge job.

   OWNER RULE (2026-11-23, governing — recorded 08:28 EST): NO automatic
   delivery, EVER. The forklift hold is the point — carry the opponent
   around, maneuver them, they fight/struggle out of it. The hold lasts
   until the PLAYER delivers via ZONE or the opponent struggles out.
   This brick used to auto-advance the player like the AI and auto-deliver
   after 3 s with no input (v1.0.0). That is STRIPPED in v1.1.0: there is
   no update wrapper, no auto-advance, no no-input clock, no auto-deliver.
   The 2.5 s wall-clock ceiling (touch brick) only opens the BUTTON so it
   can be pressed — it never delivers anything by itself. The struggle-out
   brick (BANNON_STRUGGLE_OUT) lands WITH this brick, not after it: the
   hold's other half is the held fighter fighting out, not a timer.
   Do not add parts the owner didn't ask for.

   ---------------------------------------------------------------------------
   2K26-CODE GROUNDING (owner standing order 2026-11-23: cite the actual 2K26
   file/evidence, or mark it NOT IN HAND).
   ---------------------------------------------------------------------------
   * 2K26's grapple state machine code is NOT IN HAND. We hold 2K26 clips,
     motion tables and Sdb strings — not the executable gameplay source or
     a decompilation of how 2K26 sequences lockup -> lift -> carry ->
     deliver. Nothing below claims to quote 2K26 code.
   * What each repair below IS grounded in (closest VERIFIED code we hold):
     - ZONE calls grappleDeliver, not _releaseSlam: the ENGINE's own
       contract. grappleDeliver (engine L10794) is the ONLY place _slam
       is built (L10837: `this._slam = { opp, type, behind, ... }`);
       _releaseSlam (L10863) is the CONSUMER — its first lines are
       `const s=this._slam; ... if(!s || !s.opp) return;`. Calling the
       consumer before the producer has run is a no-op by the engine's
       own guard; the fix calls the producer. The ZONE fire handler
       (L19443-19448) is closure-internal and not patchable from a brick,
       so this brick wraps the seam ZONE actually reaches —
       Fighter.prototype._releaseSlam — and routes a deliver-intent call
       to grappleDeliver when no _slam exists. Canonical source edit
       (same effect, for the merge job): in fire(), replace
       `p._releaseSlam();` with `p.grappleDeliver('signature', 0);`.
       Label gate: getZoneContext (L19348) is also closure-internal; the
       brick wraps the frame updater window._v77_zoneUpdate (a window
       property) and corrects the visible label afterwards:
       stage >= 3 keeps 'ZONE: DELIVER SLAM', stage 2 shows
       'ZONE: LIFTING…'. Canonical source edit: gate the L19349 return
       on `p.grappleStage >= 3` and return 'ZONE: LIFTING…' at stage 2.
     - Player auto-advance + no-input auto-deliver: REMOVED in v1.1.0 by
       the owner's 2026-11-23 correction (NO automatic delivery, EVER).
       The engine's AI path (poseGrab L11098-11142) auto-advances and
       auto-delivers — that is the AI, and it is NOT changed. The player
       mirror of it is gone: no update wrapper, no stage 2 -> 3 advance
       on updates, no 3 s no-input auto-deliver, no wall-clock
       force-open. The hold ends ONLY two ways: the PLAYER presses ZONE
       (this brick's _releaseSlam wrap, which routes a fresh press to
       grappleDeliver), or the opponent struggles out
       (BANNON_STRUGGLE_OUT, which lands WITH this brick). The v128
       stuck-state watchdog (readPlayerInput L14809) still cannot see
       state === 'grab' — that is a known gap, not a reason to re-add
       auto-delivery; the struggle-out brick is the escape, and the
       player always has ZONE.
     - Clip wire: the PROVEN anim-live chain — seam resolve ->
       buildThreeClip -> ANIM_LIB 'MOD_<move-id>' -> playAnimClip
       (headless-proven 27/27 in test_anim_live_chain.cjs). The wrap
       calls the original grappleDeliver FIRST (so _slam, damage and
       _releaseSlam timing are unchanged), then fires the clip
       fire-and-forget. ONLY moves that are decoded AND have an
       FK-evidenced receiver may map (seam FK_RECEIVERS, verified:
       exactly 2 entries — coup-de-grace-2 and rope-walking-coup-de-
       grace, both hash 44702D8ACFA6B6F9). A mapped move with no FK
       receiver is REFUSED, never played attacker-solo as a paired
       move (lane-1 rule §5.1). Duration handoff: _deliverWin from the
       fired clip's duration, same 0.45–2.2 s clamp poseDeliver uses
       (L10967-10972).
     - SPINEBUSTER: NO 2K26 spinebuster move id exists in the seam
       (35 moves, 0 containing 'spine'). The spinebuster decode is a
       gating prerequisite (separate decode task, 29 of 78 banks not
       yet wired). Until it lands, spinebuster delivery runs through
       the procedural/AKI fallback and this brick records that refusal
       honestly. The wire itself is proven on coup-de-grace-2 (the only
       FK-paired move) and on decoded grappled-target moves in
       attacker-only refusal mode.
   * FORKLIFT CARRY — preserved, delivery fires FROM the carried state:
     readPlayerInput grapple block (L14770-14820, craneLift/craneTwist +
     carry-walk via move2D), poseGrab + _gripOpp hold posing, and
     grappleVariant(posName, craneLift) / _releaseSlam pitch/twist
     steering are all untouched. This brick never writes craneLift,
     craneTwist, grappleVariant or _releaseSlam's steering.
   ---------------------------------------------------------------------------
   Depends on: BANNON_TOUCH_DELIVER (install first) for _deliverQueued
   and _liftWallT0; BANNON_ANIM_LIVE + BANNON_MOVE_EXECUTION_SEAM for
   the clip wire (if absent, the delivery fixes still install and the
   clip wire records a refusal — delivery never blocks on clip
   availability). BANNON_STRUGGLE_OUT lands WITH this brick (the hold's
   other half) — this brick never delivers on its own, so a hold with
   no struggle-out would stall the match.
   ========================================================================== */
(function(){
'use strict';

var WALL_CEILING_MS = 2500;     /* same value as the touch brick — must match */
var DELIVER_WIN_MIN = 0.45, DELIVER_WIN_MAX = 2.2; /* poseDeliver's own clamp, L10967-10972 */

var installed = { grappleDeliver:false, releaseSlam:false, zoneLabel:false };
var refusals = [];
var mapped = {};                /* grapplePos -> { moveId, clipHash, receiverHash } once resolved */

/* Candidate grapple-position -> seam move map. EVERY entry is gated at
   runtime on seam.resolve(moveId, {needReceiver:true}).ok — decoded AND
   FK-evidenced receiver, or it does not map. Today that gate passes for
   NO grapple position (only coup-de-grace-2 / rope-walking-coup-de-grace
   have FK receivers, and neither is a grapple position), so the map
   yields refusals until receivers are FK-evidenced. That is the honest
   state, not a bug in the map. */
var GRAPPLE_CLIP_MAP = {
  POWERBOMB: 'powerbomb-h-bomb-1',
  CROSS_POWERBOMB: 'powerbomb-h-bomb-2',
  BACKBREAKER: 'chaos-theory-backbreaker',
  NORTHERN_LIGHTS_SUPLEX: 'snap-snatch-northern-lights-bomb'
  /* SPINEBUSTER: deliberately ABSENT — no 2K26 spinebuster move id exists
     in the seam. Adding a guess here would fake a clip. Decode gated. */
};

function nowMs(){
  if (typeof performance !== 'undefined' && performance && performance.now) return performance.now();
  return Date.now();
}
function say(text){
  try{
    var g = (typeof window !== 'undefined') ? window : (typeof globalThis !== 'undefined' ? globalThis : null);
    if (g && typeof g.announce === 'function') g.announce(text, 'BANNON');
  }catch(e){}
}
function seam(){
  try{ return (typeof window !== 'undefined') ? window.BANNON_MOVE_EXECUTION_SEAM : null; }
  catch(e){ return null; }
}
function animLive(){
  try{ return (typeof window !== 'undefined') ? window.BANNON_ANIM_LIVE : null; }
  catch(e){ return null; }
}
function flashZoneArmed(){
  try{
    if (typeof document === 'undefined' || !document.getElementById) return;
    var btn = document.getElementById('btnZone');
    if (!btn || !btn.classList) return;
    btn.classList.add('armed');
    setTimeout(function(){ try{ btn.classList.remove('armed'); }catch(e){} }, 300);
  }catch(e){}
}

/* Resolve a grapple position to a playable paired clip, or refuse.
   Returns null + a recorded refusal unless the seam resolves the move
   WITH an FK-evidenced receiver. */
function mapFor(grapplePos){
  if (!grapplePos) return null;
  if (mapped[grapplePos]) return mapped[grapplePos];
  var moveId = GRAPPLE_CLIP_MAP[grapplePos];
  if (!moveId){
    if (grapplePos === 'SPINEBUSTER'){
      refusals.push({ move:'<2K26 spinebuster>', reason:'no 2K26 spinebuster move id in the seam — decode gated (29 of 78 banks not yet wired)' });
    }
    return null;
  }
  var s = seam();
  if (!s || !s.resolve){
    refusals.push({ move:moveId, reason:'seam brick missing — BANNON_MOVE_EXECUTION_SEAM not loaded' });
    return null;
  }
  var res = s.resolve(moveId, { needReceiver:true });
  if (!res || !res.ok || !res.receiver){
    refusals.push({ move:moveId, reason:(res && res.reason) || 'no FK-evidenced receiver — paired play refused, procedural delivery stands' });
    return null;
  }
  var entry = { moveId:moveId, clipHash:res.clipHash, receiverHash:res.receiver.clipHash };
  mapped[grapplePos] = entry;
  return entry;
}

/* --- Clip wire: wrap grappleDeliver ----------------------------------------
   Original runs FIRST and synchronously (so _slam, state='deliver',
   damage and _releaseSlam timing are unchanged); then, if the position
   maps to an FK-paired decoded move, fire the clip fire-and-forget.
   Never blocks delivery on clip availability. */
function installGrappleDeliverWrap(){
  if (installed.grappleDeliver) return { ok:true, already:true };
  if (typeof window === 'undefined' || !window.Fighter || !window.Fighter.prototype ||
      typeof window.Fighter.prototype.grappleDeliver !== 'function'){
    refusals.push({ where:'grappleDeliver', reason:'Fighter.prototype.grappleDeliver not found yet' });
    return { ok:false, reason:'Fighter.prototype.grappleDeliver not found yet — call install() again after the engine loads' };
  }
  var _orig = window.Fighter.prototype.grappleDeliver;
  window.Fighter.prototype.grappleDeliver = function(type, aim){
    var entry = null;
    try{ entry = mapFor(this.grapplePos); }catch(e){}
    var r = _orig.apply(this, arguments);
    /* A delivery fires: clear any buffered lift-time press so a stale
       buffer can never linger into a later grapple and look like a
       delivery the player never asked for. */
    try{ this._deliverQueued = null; }catch(e){}
    if (entry){
      var live = animLive();
      if (live && live.fire){
        var self = this, tgt = this.grabTarget;
        try{
          var p = live.fire(entry.moveId, self, tgt, {});
          if (p && p.then) p.then(function(fr){
            if (!fr || !fr.ok){
              refusals.push({ move:entry.moveId, reason:(fr && fr.reason) || 'fire() refused — procedural delivery stands' });
              return;
            }
            /* Duration handoff: the fired clip's own duration drives the
               delivery window, same 0.45–2.2 s clamp poseDeliver uses. */
            try{
              var lib = (typeof window !== 'undefined') ? window.ANIM_LIB : null;
              var dur = null;
              if (lib){
                for (var i = 0; i < lib.length; i++){
                  if (lib[i] && lib[i].category === 'MOD_' + entry.moveId && lib[i].clip){
                    dur = lib[i].clip.duration; break;
                  }
                }
              }
              if (dur != null && isFinite(dur) && dur > 0){
                self._deliverWin = Math.max(DELIVER_WIN_MIN, Math.min(DELIVER_WIN_MAX, dur));
              }
            }catch(e){}
          });
        }catch(e){
          refusals.push({ move:entry.moveId, reason:'fire() threw: ' + (e && e.message) });
        }
      } else {
        refusals.push({ move:entry.moveId, reason:'anim-live shim missing — BANNON_ANIM_LIVE not loaded; procedural delivery stands' });
      }
    }
    return r;
  };
  window.Fighter.prototype.grappleDeliver.__grappleDeliver = true;
  installed.grappleDeliver = true;
  return { ok:true };
}

/* --- ZONE seam: wrap _releaseSlam ------------------------------------------
   This is the function ZONE's fire() actually calls (L19444). Route by state:
   - _slam exists -> the original mid-swing release, untouched.
   - grappling, stage >= 3, no _slam -> DELIVER: grappleDeliver('signature', 0).
   - grappling, stage 2, no _slam -> deliver only if the lift reached or
     the wall-clock ceiling passed; otherwise NEVER a silent tap: announce
     the real state (ZONE: STILL LIFTING) + armed flash, change nothing.
   - anything else -> the original (whose guard no-ops safely). */
function installReleaseSlamWrap(){
  if (installed.releaseSlam) return { ok:true, already:true };
  if (typeof window === 'undefined' || !window.Fighter || !window.Fighter.prototype ||
      typeof window.Fighter.prototype._releaseSlam !== 'function'){
    refusals.push({ where:'_releaseSlam', reason:'Fighter.prototype._releaseSlam not found yet' });
    return { ok:false, reason:'Fighter.prototype._releaseSlam not found yet — call install() again after the engine loads' };
  }
  var _orig = window.Fighter.prototype._releaseSlam;
  window.Fighter.prototype._releaseSlam = function(){
    if (this._slam) return _orig.apply(this, arguments);
    if (this.grappling && this.grappleStage >= 3){
      return this.grappleDeliver('signature', 0);
    }
    if (this.grappling && this.grappleStage === 2){
      var reached = !!(this._liftSim && this._liftSim.reached);
      var t0 = (this._liftWallT0 != null) ? this._liftWallT0 : nowMs();
      var ceilingPassed = (nowMs() - t0) >= WALL_CEILING_MS;
      if (reached || ceilingPassed){
        this.grappleStage = 3;
        this.stateTime = 0;
        return this.grappleDeliver('signature', 0);
      }
      /* Never a silent tap: say the real state, flash the button, change nothing. */
      try{ say('ZONE: STILL LIFTING'); }catch(e){}
      flashZoneArmed();
      return;
    }
    return _orig.apply(this, arguments);
  };
  window.Fighter.prototype._releaseSlam.__grappleDeliver = true;
  installed.releaseSlam = true;
  return { ok:true };
}

/* --- Label gate: wrap window._v77_zoneUpdate --------------------------------
   getZoneContext itself is closure-internal; the frame updater that writes
   its result into #zoneLabel is a window property, so wrap it and correct
   the visible label afterwards: DELIVER SLAM only at stage >= 3,
   LIFTING… at stage 2. Retries until the updater exists (setupInput runs
   at init, after the bricks parse). */
function installZoneLabelWrap(){
  if (installed.zoneLabel) return { ok:true, already:true };
  var tries = 0;
  function attempt(){
    tries++;
    var cur = null;
    try{ cur = (typeof window !== 'undefined') ? window._v77_zoneUpdate : null; }catch(e){}
    if (typeof cur !== 'function'){
      if (tries < 80) setTimeout(attempt, 250);
      else refusals.push({ where:'zoneLabel', reason:'window._v77_zoneUpdate never appeared — label gate not installed (deliver still works; only the label is uncorrected)' });
      return { ok:false, reason:'window._v77_zoneUpdate not present yet' };
    }
    if (cur.__grappleDeliver){ installed.zoneLabel = true; return { ok:true, already:true }; }
    window._v77_zoneUpdate = function(){
      var r = cur.apply(this, arguments);
      try{
        var p = (typeof fighters !== 'undefined' && fighters) ? fighters[0] : null;
        if (p && p.state === 'grab' && p.grappling && p.grappleStage === 2 &&
            typeof document !== 'undefined' && document.getElementById){
          var lbl = document.getElementById('zoneLabel');
          if (lbl) lbl.textContent = 'ZONE: LIFTING…';
        }
      }catch(e){}
      return r;
    };
    window._v77_zoneUpdate.__grappleDeliver = true;
    installed.zoneLabel = true;
    return { ok:true };
  }
  return attempt();
}

function install(){
  var a = installGrappleDeliverWrap();
  var b = installReleaseSlamWrap();
  var d = installZoneLabelWrap();
  return { ok: !!(a.ok && b.ok), grappleDeliver: a, releaseSlam: b, zoneLabel: d,
           blockers: (!a.ok || !b.ok) ? ['install incomplete — retry install() after the engine loads'] : [] };
}

function status(){
  return {
    live:false, /* set true only by the deploy step, never by this brick */
    version:'1.1.0', /* v1.1.0: owner correction 2026-11-23 — no auto-delivery ever */
    autoDelivery:'never — the hold ends only on a ZONE press or a struggle-out (BANNON_STRUGGLE_OUT)',
    wallCeilingMs: WALL_CEILING_MS,
    installed: { grappleDeliver: installed.grappleDeliver, releaseSlam: installed.releaseSlam,
                 zoneLabel: installed.zoneLabel },
    mapped: Object.keys(mapped).slice(),
    refusals: refusals.slice(),
    blockers:[
      'Not deployed: workspace fragment only — live build still stale (5,614,597 B, 2026-11-22 16:49 GMT). Deploy = splice into the engine + redeploy + phone check.',
      'No 2K26 spinebuster clip exists yet: the seam has no spinebuster move id (decode gated, 29 of 78 banks not yet wired). Spinebuster delivery runs procedural/AKI until the decode lands.',
      'Only coup-de-grace-2 / rope-walking-coup-de-grace have FK-evidenced receivers in the seam (both hash 44702D8ACFA6B6F9). No grapple position maps to a paired clip today — every grapple delivery records that refusal and runs procedural.',
      '2K26 grapple state-machine code NOT IN HAND (see header): the delivery routing follows the engine\'s own grappleDeliver/_releaseSlam contract, not 2K26 source.',
      'NO auto-delivery, ever (owner 2026-11-23): this brick delivers ONLY on a fresh ZONE press. The hold\'s other half is BANNON_STRUGGLE_OUT — the grapple brick lands WITH it, not before it. The AI path still auto-delivers (engine poseGrab); the player path never does.'
    ]
  };
}

var API = {
  GRAPPLE_CLIP_MAP: GRAPPLE_CLIP_MAP,
  WALL_CEILING_MS: WALL_CEILING_MS,
  install: install, installGrappleDeliverWrap: installGrappleDeliverWrap,
  installReleaseSlamWrap: installReleaseSlamWrap,
  installZoneLabelWrap: installZoneLabelWrap,
  mapFor: mapFor, status: status
};
if (typeof window !== 'undefined'){
  window.BANNON_GRAPPLE_DELIVER = API;
  try{ install(); }catch(e){}
}
if (typeof module !== 'undefined' && module.exports) module.exports = API;
})();
