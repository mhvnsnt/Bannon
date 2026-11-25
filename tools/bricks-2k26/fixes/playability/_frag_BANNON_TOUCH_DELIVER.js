/* ============================================================================
   BANNON_TOUCH_DELIVER — the input / lift-lock half of the grapple-deliver fix
   Brick 2 of the playability kit. Install FIRST (before BANNON_GRAPPLE_DELIVER):
   it stamps _liftWallT0 and maintains _deliverQueued, which the grapple
   brick's ZONE wrap reads. (v1.1.0: the grapple brick no longer wraps
   update — the auto-advance / auto-deliver update wrapper was stripped
   by the owner's 2026-11-23 correction — so there is no longer an
   inside/outside update-wrapper ordering between the two bricks.)
   Splice order: TOUCH_DELIVER, GRAPPLE_DELIVER, STRIKE_WINDOW,
   STRIKE_CLIPS (ANIM_LIVE v1.1), LOCOMOTION, STRUGGLE_OUT.

   OWNER RULE (2026-11-23): the 2.5 s ceiling opens the BUTTON so it can
   be pressed — it does not deliver anything by itself. Gate-open is
   input responsiveness, never delivery. A lift-time press is stored and
   acknowledged (never silently swallowed — that was the original bug),
   and it is NEVER auto-fired: only a FRESH press after the gate opens
   delivers, via ZONE or the face buttons.
   Anchor-based, additive wrappers only. No engine file is edited by this
   fragment; the canonical one-line engine edits are quoted in the comments
   so the merge job can apply them as source edits instead if it prefers.

   ---------------------------------------------------------------------------
   2K26-CODE GROUNDING (owner standing order 2026-11-23: cite the actual 2K26
   file/evidence, or mark it NOT IN HAND — never an amateur guess dressed up
   as the 2K way).
   ---------------------------------------------------------------------------
   * 2K26's grapple state machine / input-buffering / hit-timeout code is
     NOT IN HAND. What we hold of 2K26: 52,119 files mapped, <=1.8% extracted,
     ~0.2% decoded (teardown status 2026-11-23). We hold decoded animation
     clips (quaternion + translation tracks), the motion-id -> move-name
     tables (clips-manifest.json, 234 rows), Sdb strings, and move
     definitions — NOT 2K26's executable gameplay source or a decompilation
     of its grapple/input code. Nothing below claims to quote 2K26 code.
   * What each repair below IS grounded in (closest VERIFIED code we hold):
     - Fix 1 (monotonic _liftMinT): the ENGINE's own two lines — the
       decrement in Fighter.prototype.update (engine L5055:
       `if (this._liftMinT > 0) this._liftMinT = Math.max(0, this._liftMinT
       - dt * speedF)`) and the rewrite in stepLift (engine L49816:
       `a._liftMinT = Math.max(1e-4, (1 - s.h) * s.liftDur)`). The repair
       is the one line the lane-3 record specifies, applied as a wrapper:
       after the wrapped update runs, clamp to
       Math.min(decrementedValue, currentValue), where decrementedValue is
       recomputed with the update's own speedF (0.35 + 0.65 * stamina/100
       in grab stage 2, engine L5046-5050). That is EXACTLY the one-line
       fix's semantics — the decrement can no longer be erased by the
       rewrite — expressed as a wrapper because stepLift lives inside the
       LIFTPHYS closure and is not a patchable prototype method.
       Canonical source edit (for the merge job, same effect):
       `a._liftMinT = Math.min(a._liftMinT, Math.max(1e-4,
       (1 - s.h) * s.liftDur));` at engine L49816.
     - Fix 2 (2.5 s wall-clock ceiling): the ENGINE's own precedent, not
       2K26's. execGrappleMove's LP.whenHoisted (engine L49828) already
       polls on WALL CLOCK (Date.now() + setTimeout 50 ms) with the
       comment "safety ceiling: never wedge a grapple" and a 12,000 ms cap
       — the player's own button path is the only grapple path WITHOUT
       such a ceiling. This brick gives the player path the same kind of
       ceiling (2,500 ms, the lane-3 value), because at the owner's <1 FPS
       sim time runs at <=0.10x real time (LOOP_FRAME_MAX 0.10, L16282),
       so any sim-time gate can eat inputs for tens of real seconds.
       2K26's own timeout value for this is NOT IN HAND; 2.5 s is the
       lane-3 value, chosen so a press never waits longer than a
       human-noticeable beat, and is marked as such.
     - Fix 3 (buffer + never a silent tap): the ENGINE's own precedent —
       the punch input buffer (engine L39678-39712): startAttack stores a
       press in `this._punchBuffer` when the window is closed, and the
       update wrapper auto-fires it when the window opens
       (attackPhase >= 0.50). This brick borrows the BUFFER half of that
       shape only — a stage-2 press is stored in `p._deliverQueued` and
       acknowledged immediately — but NOT the auto-fire half: the owner
       rule (2026-11-23, no automatic delivery ever) forbids firing a
       stored press without a fresh input. A buffered press firing later
       with no new press would look exactly like auto-delivery. So the
       buffer is remembered + acknowledged, never auto-fired; delivery
       needs a fresh press after the gate opens. The buffer is cleared
       when a delivery fires (grapple brick) or when the grapple leaves
       stage 2 (this brick's update wrapper). Closest verified game
       code for input buffering in hand: that engine punch buffer, plus
       Tekken's decoded movesets (which carry per-move input windows in
       the move data — see PLAYABILITY_NOTES.md) — NOT a 2K26 buffer,
       and this header says so.
   * DELIBERATELY NOT CHANGED: the lift sim itself (LIFTPHYS_MODEL,
     stepLift physics), STALL -> stage-1 behaviour, the .touch display
     gate, any button binding, the forklift / crane stick. The crane
     stick, the carry-walk, grappleVariant pitch/twist steering and
     _releaseSlam are untouched by this brick.
   ---------------------------------------------------------------------------
   Depends on: nothing (loads standalone). The grapple brick
   (BANNON_GRAPPLE_DELIVER) reads the fields this brick maintains
   (_deliverQueued, _liftWallT0) and clears a stale buffer when a
   delivery fires; this brick clears the buffer when the grapple leaves
   stage 2. Install this brick first so _liftWallT0 is stamped before
   the grapple brick's ZONE wrap reads it.
   Refusal model: if Fighter.prototype.update or window.playerAttack is
   not found, install() records the blocker and returns {ok:false} —
   it never fakes an install.
   ========================================================================== */
(function(){
'use strict';

var WALL_CEILING_MS = 2500;   /* lane-3 value; see grounding above — NOT a 2K26 value */
var ARM_MS = 300;             /* 'armed' flash length, matches the engine's own 300 ms ZONE flash */

var installed = { update:false, playerAttack:false };
var refusals = [];

function nowMs(){
  if (typeof performance !== 'undefined' && performance && performance.now) return performance.now();
  return Date.now();
}
function say(text){
  /* The engine's `announce` is a top-level (window) function. Call it
     through the global object — never through a same-named local. */
  try{
    var g = (typeof window !== 'undefined') ? window : (typeof globalThis !== 'undefined' ? globalThis : null);
    if (g && typeof g.announce === 'function') g.announce(text, 'BANNON');
  }catch(e){}
}
function flashArmed(el){
  try{
    if (!el || !el.classList) return;
    el.classList.add('armed');
    setTimeout(function(){ try{ el.classList.remove('armed'); }catch(e){} }, ARM_MS);
  }catch(e){}
}
function flashButtonFor(kind){
  try{
    if (typeof document === 'undefined' || !document.querySelector) return;
    var el = document.querySelector('.act-btn[data-btn="' + kind + '"]');
    flashArmed(el);
  }catch(e){}
}
function clamp01(v){ return Math.max(0, Math.min(1, v)); }

/* --- Fix 1: monotonic _liftMinT + stage-2 wall-clock stamp ------------------
   Wraps Fighter.prototype.update. Runs AFTER the lift-physics wrapper
   (which runs stepLift inside _up), so by the time this post-call code
   runs, _liftMinT holds the REWRITTEN value. Clamp it against the value
   the base update's own decrement would have produced:
     decremented = max(0, pre - dt * speedF)   (engine L5055, L5046-5050)
     _liftMinT   = min(decremented, current)   (== the L49816 one-line fix)
   Also stamps _liftWallT0 on stage-2 entry and clears it on exit, so the
   wall-clock ceiling in the playerAttack wrapper has a start time. */
function installUpdateWrap(){
  if (installed.update) return { ok:true, already:true };
  if (typeof window === 'undefined' || !window.Fighter || !window.Fighter.prototype ||
      typeof window.Fighter.prototype.update !== 'function'){
    refusals.push({ where:'update', reason:'Fighter.prototype.update not found yet' });
    return { ok:false, reason:'Fighter.prototype.update not found yet — call install() again after the engine loads' };
  }
  var _up = window.Fighter.prototype.update;
  window.Fighter.prototype.update = function(dt){
    var preLift = this._liftMinT;
    var stam0 = this.stamina;
    var wasStage2 = !!(this.grappling && this.grappleStage === 2);
    var r = _up.apply(this, arguments);
    try{
      if (this.grappling && this.grappleStage === 2){
        /* Stamp the wall-clock start the first frame we are in stage 2. */
        if (this._liftWallT0 == null) this._liftWallT0 = nowMs();
        /* Fix 1 — monotonic: the L5055 decrement, recomputed exactly.
           The rewrite may only LOWER the timer — INCLUDING once it has
           reached 0. The old L49816 line re-pins _liftMinT to 0.68 every
           frame while the lift is stuck, so a clamp that only runs when
           preLift > 0 lets the gate sawtooth 0 -> 0.68 -> 0 and never
           stay open (found by the flipped A5 test once the grapple
           brick's auto-advance stopped masking it). Clamp on every
           stage-2 frame, against the recomputed decrement (0 when the
           timer already hit 0), so the timer stays at 0. */
        var speedF = 1.0;
        if (this.state === 'grab' && this.grappleStage === 2){
          speedF = 0.35 + 0.65 * clamp01((stam0 || 0) / 100);
        } else if (this.state === 'deliver'){
          speedF = 0.50 + 0.50 * clamp01((stam0 || 0) / 100);
        }
        var decremented = Math.max(0, (preLift || 0) - (dt || 0) * speedF);
        /* One-line-fix semantics: the rewrite may only LOWER the timer. */
        if (this._liftMinT != null && this._liftMinT > decremented) this._liftMinT = decremented;
      } else if (this._liftWallT0 != null){
        /* Left stage 2 (delivered, stalled back to 1, botched, released,
           broke free). Clear the wall-clock stamp AND any buffered
           lift-time press, so a stale buffer can never linger into a
           later grapple and look like a delivery the player never asked
           for (owner rule: no auto-delivery ever). */
        this._liftWallT0 = null;
        this._deliverQueued = null;
      }
    }catch(e){}
    return r;
  };
  window.Fighter.prototype.update.__touchDeliver = true;
  installed.update = true;
  return { ok:true };
}

/* --- Fix 2 + Fix 3: stage-2 press handling in playerAttack -----------------
   Wraps window.playerAttack (the single funnel for keyboard, mouse AND
   touch — the engine's own press handler calls playerAttack(kind)).
   - Still hoisting AND inside the wall-clock ceiling: BUFFER the press
     (p._deliverQueued = {kind}), give immediate feedback (announce
     LIFTING... + armed flash), and return WITHOUT calling the original —
     the press is remembered, not eaten. It is NEVER auto-fired: only a
     fresh press after the gate opens delivers (owner rule 2026-11-23).
   - Still hoisting BUT the ceiling has passed: force _liftMinT = 0 and
     fall through to the original, whose own stage-2 branch then advances
     to stage 3 and delivers on THIS SAME press.
   - Otherwise: delegate untouched. */
function installPlayerAttackWrap(){
  if (installed.playerAttack) return { ok:true, already:true };
  var pa = null;
  try{ pa = (typeof window !== 'undefined') ? window.playerAttack : null; }catch(e){}
  if (typeof pa !== 'function'){
    try{ pa = (typeof playerAttack === 'function') ? playerAttack : null; }catch(e){}
  }
  if (typeof pa !== 'function'){
    refusals.push({ where:'playerAttack', reason:'window.playerAttack not found yet' });
    return { ok:false, reason:'playerAttack not found yet — call install() again after the engine loads' };
  }
  var _orig = pa;
  var wrapped = function(kind){
    var p = null;
    try{ p = (typeof fighters !== 'undefined' && fighters) ? fighters[0] : null; }catch(e){}
    if (p && p.grappling && p.grappleStage === 2){
      if (p._liftWallT0 == null) p._liftWallT0 = nowMs();
      var liftLeft = (p._liftMinT || 0);
      if (liftLeft > 0 && (nowMs() - p._liftWallT0) < WALL_CEILING_MS){
        /* Fix 3 — buffer, do not swallow: the press is stored, feedback fires now. */
        p._deliverQueued = { kind: kind };
        try{ say('LIFTING…'); }catch(e){}
        flashButtonFor(kind);
        return;
      }
      if (liftLeft > 0){
        /* Fix 2 — wall-clock ceiling passed: force the gate open on this press. */
        p._liftMinT = 0;
        p._liftWallT0 = null;
      }
      /* _liftMinT is 0 (or was just forced): fall through to the original,
         whose stage-2 branch advances to stage 3 and delivers on this press. */
    }
    return _orig.apply(this, arguments);
  };
  wrapped.__touchDeliver = true;
  try{ window.playerAttack = wrapped; }catch(e){}
  try{ playerAttack = wrapped; }catch(e){}
  installed.playerAttack = true;
  return { ok:true };
}

function install(){
  var a = installUpdateWrap();
  var b = installPlayerAttackWrap();
  return { ok: !!(a.ok && b.ok), update: a, playerAttack: b,
           blockers: (!a.ok || !b.ok) ? ['install incomplete — retry install() after the engine loads'] : [] };
}

function status(){
  return {
    live:false, /* set true only by the deploy step, never by this brick */
    version:'1.1.1', /* v1.1.1: sawtooth fix — the clamp now holds _liftMinT at 0 once it hits 0 (the old rewrite re-pinned it to 0.68 every frame); v1.1.0: owner correction 2026-11-23 — buffer is never auto-fired; gate-open is input responsiveness, never delivery */
    wallCeilingMs: WALL_CEILING_MS,
    installed: { update: installed.update, playerAttack: installed.playerAttack },
    refusals: refusals.slice(),
    blockers:[
      'Not deployed: workspace fragment only — live build still stale (5,614,597 B, 2026-11-22 16:49 GMT). Deploy = splice into the engine + redeploy + phone check.',
      '2K26 grapple/input code NOT IN HAND (see header): the ceiling value (2.5 s) and the buffer shape come from the engine\'s own precedents (LP.whenHoisted 12,000 ms ceiling; _punchBuffer), not from 2K26 files.',
      'Lift sim, STALL -> stage-1, button bindings, crane stick deliberately unchanged.'
    ]
  };
}

var API = {
  WALL_CEILING_MS: WALL_CEILING_MS,
  install: install, installUpdateWrap: installUpdateWrap,
  installPlayerAttackWrap: installPlayerAttackWrap,
  status: status
};
if (typeof window !== 'undefined'){
  window.BANNON_TOUCH_DELIVER = API;
  try{ install(); }catch(e){}
}
if (typeof module !== 'undefined' && module.exports) module.exports = API;
})();
