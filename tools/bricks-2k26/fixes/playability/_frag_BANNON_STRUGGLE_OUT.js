/* ============================================================================
   BANNON_STRUGGLE_OUT — the other half of the grapple hold
   Brick 6 of the playability kit. Install LAST (after BANNON_LOCOMOTION):
   its Fighter.update wrapper must sit OUTSIDE the touch brick's clamp,
   and its playerAttack wrapper must sit OUTSIDE the touch brick's, so
   the victim's struggle press is seen first. Splice order:
   TOUCH_DELIVER, GRAPPLE_DELIVER, STRIKE_WINDOW,
   STRIKE_CLIPS (ANIM_LIVE v1.1), LOCOMOTION, STRUGGLE_OUT.
   Additive wrappers only. No engine file is edited by this fragment.

   OWNER RULES (2026-11-23, governing):
   * NO automatic delivery, EVER. The hold lasts until the PLAYER
     delivers via ZONE or the opponent struggles out. This brick IS the
     struggle-out — it lands WITH the grapple-deliver brick, not after
     it. A hold with no struggle-out would stall the match.
   * It is the HELD fighter who hits and kicks while struggling — they
     hit and kick the CARRIER while trying to get out. NOT the carrier
     hitting the held opponent. Carrier strikes during a carry are NOT
     in scope (they would need extra inputs — pressing any face button
     delivers a move). Possible later addition only; do not build now,
     do not wire face buttons to strikes during a carry.
   * HANDS PRINCIPLE (owner's reasoning, governs all future "strikes
     during a move" work): a fighter can only strike with a hand that
     is FREE. During a two-handed carry/hold, the carrier's hands are
     occupied, so the carrier cannot strike — the held fighter's hands
     are free, so they hit/kick the carrier while struggling out. If a
     carry or move leaves one hand free, that free hand could strike —
     edge case / possible later addition, do not build now.
     Hands-occupied = no strike, free hand = can strike.

   ---------------------------------------------------------------------------
   2K26-CODE GROUNDING (owner standing order 2026-11-23: cite the actual 2K26
   file/evidence, or mark it NOT IN HAND).
   ---------------------------------------------------------------------------
   * 2K26's grapple/struggle code is NOT IN HAND. Everything below is
     grounded in the ENGINE's own verified code, or marked as a Bannon
     design decision. Nothing claims to quote 2K26 source.
   * What each repair below IS grounded in (closest VERIFIED code we hold):
     - Victim mash (player): the ENGINE's own playerAttack struggle
       branch (engine L15019-15045, "STRUGGLE / PANIC ESCAPE"). While
       held (state==='grabbed'), every strike input mashes elbows/knees:
       cooldown 110 ms (~9 mashes/sec), gate stamina > 2.6, victim
       stamina cost 2.6*0.5 = 1.3 per mash, strain bump
       0.85 + Math.random()*0.4 onto the carrier's _gripStrain (or the
       Rapier link attacker's, if a link is active), a small flinch on
       the holder (by.hitKick) + a spark. The mash feeds _gripStrain
       but deals NO HP damage to the carrier — that is the gap this
       brick closes: a struggle hit is a real hit, so it is routed
       through the engine's own hit registration (registerHit, engine
       L12297), which range-checks it and applies damage through
       applyDamage (L12428). In a grapple the victim-carrier distance
       is ~0 (dist <= 0.001 -> dot = 1) and elbow/knee reach is 1.2,
       so the hit lands. registerHit's own 0.12 s invuln (applyDamage
       sets opp.invuln = 0.12) paces the damage against the 110 ms
       mash cadence — roughly every other struggle hit's damage lands;
       the strain feed is the reliable escape, damage is paced by the
       engine's own invuln. The brick calls registerHit and records
       the call; it never hand-rolls HP damage. If registerHit is
       absent, the hit is REFUSED (recorded) — strain and break still
       work; nothing is faked.
     - Passive accrual (non-Rapier): stepGrapple's rate formula
       (engine L15895-15905), mirrored exactly. Strain accrues only
       during the HOLD (stage < 4, not 'deliver'): aStam/vStam are
       stamina normalised (stamina > 1.5 ? /100 : raw, clamped 0-1);
       fresher = max(0, vStam - aStam); rate =
       (0.6 + fresher*2.2) * (1.2 - aStam); _gripStrain += dt * rate;
       holder stamina -= dt * (GRIP_DRAIN || 8). Skipped when the
       carrier has a Rapier link (_grapLink) — stepGrapple owns the
       accrual then, and double-applying would break the hold twice
       as fast. The AI-victim mash and the break check below run
       whether or not a link exists (stepGrapple does neither).
     - AI-victim mash: BANNON DESIGN DECISION, no engine precedent —
       the engine's AI victim NEVER mashes (playerAttack is the
       player's funnel), so in a non-Rapier session an AI victim can
       never break out. This brick drives the AI victim's struggle
       attempts at the engine's own mash shape (same 2.6 stamina gate,
       same 1.3 cost, same 0.85 + rand*0.4 bump, same flinch + spark,
       same registerHit for the damage) but on a STRUGGLE cadence, not
       the player's 110 ms mash cap: base 400 ms between attempts,
       scaled by a drive factor from the victim's stamina and poise
       (drive = clamp(0.6*stam/100 + 0.4*poise/100, 0.2, 1.0); a fresh
       victim struggles every ~400 ms and breaks out in ~2.8 s, a
       gassed victim every ~2 s and barely escapes). The 400 ms base
       is a Bannon choice, not a 2K26 value: it gives the carrier the
       lift (0.85 s) plus a beat to deliver before a fresh AI victim
       gets out, and it keeps the forklift usable instead of letting
       the AI break free in under a second. The PLAYER victim mashes
       at the engine's 110 ms cap — their agency, their rate.
     - Break: the ENGINE's own universal break in poseGrabbed (engine
       L31979-31980, "UNIVERSAL BREAK-THE-HOLD"), mirrored field for
       field. Same threshold (GRIP_HOLD, default 7), same release:
       carrier _gripStrain = 0, state idle, stateTime 0, grappling
       false, grabTarget null, grappleStage 0, stamina -8; victim
       grabbedBy null, grappling false, grappleStage 0, state idle,
       stateTime 0, grabTimer 0, stamina -4 (+ _grabHang = 0, from
       _breakGrip L15879). No screen text on the break — the engine
       removed the popup per request ("no screen text on grapple
       break, just the physical release"); the release itself is the
       feedback. Idempotent: the brick only breaks when the hold is
       still live (grappling + grabTarget set); if poseGrabbed already
       released it (it runs first in the live engine, on the victim's
       pose), the brick's break is a no-op with identical values.
   * DELIBERATELY NOT CHANGED: the carrier's options while carrying
     stay move/maneuver + deliver via ZONE, nothing else. No face
     button is wired to a carrier strike during a carry. The AI
     carrier path (poseGrab auto-advance/auto-deliver) is NOT changed.
     The lift sim, the struggle-lift teeter, APEX STALL, and the
     v128 watchdog gap are untouched.
   ---------------------------------------------------------------------------
   Depends on: BANNON_TOUCH_DELIVER (install first) for _liftWallT0 /
   _deliverQueued; BANNON_GRAPPLE_DELIVER (install first) — the
   struggle-out is the hold's other half and lands WITH it. The
   engine's registerHit (for the struggle hit) and the engine's
   poseGrabbed universal break (the brick mirrors it; if poseGrabbed
   is absent the brick's break is the only release — same values).
   Refusal model: if Fighter.prototype.update or window.playerAttack
   is not found, install() records the blocker and returns {ok:false}
   — it never fakes an install. If registerHit is absent, struggle
   hits are refused (recorded); strain accrual, AI mash and break
   still work.
   ========================================================================== */
(function(){
'use strict';

var GRIP_HOLD_DEFAULT = 7;    /* engine default, L15882 / L31979: (window.GRIP_HOLD!=null?window.GRIP_HOLD:7) */
var GRIP_DRAIN_DEFAULT = 8;   /* engine default, L15902: (window.GRIP_DRAIN!=null?window.GRIP_DRAIN:8) */
var MASH_CD_MS = 110;         /* engine victim-mash cooldown, L15028: ~9 mashes/sec cap */
var MASH_GATE = 2.6;          /* engine victim-mash stamina gate, L15030: stamina must exceed 2.6 */
var MASH_COST = 1.3;          /* engine victim-mash stamina cost, L15031: cost*0.5 where cost = 2.6 */
var AI_STRUGGLE_BASE_MS = 400; /* BANNON DECISION (see header): AI-victim struggle cadence base */

var installed = { update:false, playerAttack:false };
var refusals = [];
var _struggleAlt = 0;         /* alternates elbow / knee, like the engine's mash */

var STRUGGLE_MOVES = [
  { name:'STRUGGLE ELBOW', cat:'STRIKE', limb:'ELBOW', traj:'STRAIGHT', height:'MID', power:18 },
  { name:'STRUGGLE KNEE',  cat:'STRIKE', limb:'KNEE',  traj:'STRAIGHT', height:'MID', power:22 }
];

function nowMs(){
  if (typeof performance !== 'undefined' && performance && performance.now) return performance.now();
  return Date.now();
}
function gripHold(){
  try{ return (typeof window !== 'undefined' && window.GRIP_HOLD != null) ? window.GRIP_HOLD : GRIP_HOLD_DEFAULT; }
  catch(e){ return GRIP_HOLD_DEFAULT; }
}
function gripDrain(){
  try{ return (typeof window !== 'undefined' && window.GRIP_DRAIN != null) ? window.GRIP_DRAIN : GRIP_DRAIN_DEFAULT; }
  catch(e){ return GRIP_DRAIN_DEFAULT; }
}
function clamp01(v){ return Math.max(0, Math.min(1, v)); }

/* --- The struggle hit: the held fighter's elbow/knee on the carrier -------
   Routed through the engine's own hit registration (registerHit) — the
   same path every landed strike uses. Never a hand-rolled HP deduction.
   Alternates elbow / knee, like the engine's mash. If registerHit is
   absent, the hit is REFUSED (recorded); strain and break still work. */
function struggleHit(victim, carrier){
  var mv = STRUGGLE_MOVES[_struggleAlt % STRUGGLE_MOVES.length];
  _struggleAlt++;
  try{
    if (typeof registerHit === 'function'){
      registerHit(victim, mv);
      return { ok:true, move:mv.name };
    }
  }catch(e){
    refusals.push({ move:mv.name, reason:'registerHit threw: ' + (e && e.message) });
    return { ok:false, reason:'registerHit threw' };
  }
  refusals.push({ move:mv.name, reason:'registerHit not found — struggle hit refused, strain/break still work' });
  return { ok:false, reason:'registerHit missing' };
}

/* --- The break: mirror of the engine's poseGrabbed universal break --------
   Same threshold is checked by the caller; this only releases, with the
   engine's exact field set (L31979-31980 + _grabHang from _breakGrip).
   No screen text (engine removed the popup per request). Idempotent:
   returns false without touching anything if the hold is already gone. */
function releaseHold(carrier, victim){
  if (!carrier || !victim) return false;
  if (!carrier.grappling || !carrier.grabTarget || carrier.grabTarget !== victim) return false;
  if (!victim.grabbedBy || victim.grabbedBy !== carrier) return false;
  carrier._gripStrain = 0; carrier.state = 'idle'; carrier.stateTime = 0;
  carrier.grappling = false; carrier.grabTarget = null; carrier.grappleStage = 0;
  carrier.stamina = Math.max(0, (carrier.stamina || 0) - 8);
  victim.grabbedBy = null; victim.grappling = false; victim.grappleStage = 0;
  victim.state = 'idle'; victim.stateTime = 0; victim.grabTimer = 0; victim._grabHang = 0;
  victim.stamina = Math.max(0, (victim.stamina || 0) - 4);
  return true;
}

/* --- One AI-victim struggle attempt (engine mash shape, AI cadence) --------
   Same gate (stamina > 2.6), same cost (1.3), same bump
   (0.85 + rand*0.4), same flinch + spark, same registerHit for the hit.
   Returns true when the attempt fired (strain fed + hit applied). */
function aiStruggleAttempt(carrier, victim, link){
  if (!victim || victim.isPlayer) return false;
  if ((victim.stamina || 0) <= MASH_GATE) return false; /* too gassed to throw the elbow */
  victim.stamina = Math.max(0, (victim.stamina || 0) - MASH_COST);
  var bump = 0.85 + Math.random() * 0.4;
  var strainTarget = (link && link.a) ? link.a : carrier;
  strainTarget._gripStrain = (strainTarget._gripStrain || 0) + bump;
  try{ carrier.hitKick = { T:0.12, t:0.12, dx:(Math.random() < 0.5 ? -1 : 1) * 0.4, mag:0.05, reg:'b' }; }catch(e){}
  try{
    var sp = null;
    try{ sp = (typeof spawnSpark === 'function') ? spawnSpark : null; }catch(e){}
    if (sp) sp(victim.x || 0, 1.1, victim.z || 0, 0xffaa33, 3);
  }catch(e){}
  struggleHit(victim, carrier);
  return true;
}

/* --- Update wrapper: passive accrual + AI mash + break check --------------
   Wraps Fighter.prototype.update. Post-call, carrier-side only. Runs
   only during the HOLD (stage < 4, not 'deliver') — mirrors stepGrapple's
   gate. Passive accrual is skipped when a Rapier link is active
   (stepGrapple owns it then); the AI mash and the break check run either
   way (stepGrapple does neither). */
function installUpdateWrap(){
  if (installed.update) return { ok:true, already:true };
  if (typeof window === 'undefined' || !window.Fighter || !window.Fighter.prototype ||
      typeof window.Fighter.prototype.update !== 'function'){
    refusals.push({ where:'update', reason:'Fighter.prototype.update not found yet' });
    return { ok:false, reason:'Fighter.prototype.update not found yet — call install() again after the engine loads' };
  }
  var _up = window.Fighter.prototype.update;
  window.Fighter.prototype.update = function(dt){
    var r = _up.apply(this, arguments);
    try{
      if (!this.grappling || !this.grabTarget) return r;
      var victim = this.grabTarget;
      if (!victim || victim.grabbedBy !== this) return r;
      if (this.grappleStage >= 4 || this.state === 'deliver') return r; /* throw committed — hold is over */
      var link = this._grapLink || victim._grapLink || null;
      /* Passive accrual (non-Rapier only — mirrors stepGrapple L15895-15905). */
      if (!link){
        var aStam = (this.stamina != null) ? ((this.stamina > 1.5) ? this.stamina / 100 : this.stamina) : 1;
        var vStam = (victim.stamina != null) ? ((victim.stamina > 1.5) ? victim.stamina / 100 : victim.stamina) : 1;
        aStam = Math.max(0, Math.min(1, aStam));
        vStam = Math.max(0, Math.min(1, vStam));
        var fresher = Math.max(0, vStam - aStam);
        var rate = (0.6 + fresher * 2.2) * (1.2 - aStam);
        this._gripStrain = (this._gripStrain || 0) + (dt || 0) * rate;
        this.stamina = Math.max(0, (this.stamina || 0) - (dt || 0) * gripDrain());
      }
      /* AI-victim struggle: attempts on a stamina/poise-scaled cadence. */
      if (!victim.isPlayer){
        var drive = clamp01(0.6 * ((victim.stamina || 0) / 100) + 0.4 * ((victim.poise != null ? victim.poise : 100) / 100));
        drive = Math.max(0.2, drive);
        var interval = AI_STRUGGLE_BASE_MS / drive;
        var now = nowMs();
        if (now > (victim._struggleCD || 0)){
          victim._struggleCD = now + interval;
          aiStruggleAttempt(this, victim, link);
        }
      }
      /* Break check — same threshold as poseGrabbed; idempotent against it. */
      if ((this._gripStrain || 0) > gripHold()){
        releaseHold(this, victim);
      }
    }catch(e){}
    return r;
  };
  window.Fighter.prototype.update.__struggleOut = true;
  installed.update = true;
  return { ok:true };
}

/* --- playerAttack wrapper: the PLAYER victim's struggle hit ---------------
   Wraps window.playerAttack (already wrapped by the touch brick — this
   wrapper sits OUTSIDE it). Victim case only: fighters[0] is held
   (state==='grabbed'). The original runs first (the engine's own mash:
   cooldown, stamina gate, strain feed, flinch, spark). If the mash
   actually fed strain (carrier _gripStrain rose), the struggle hit
   lands through registerHit. Carrier presses pass through untouched —
   the carrier cannot strike during a carry (hands occupied); face
   buttons deliver, they never strike. */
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
    var p = null, by = null;
    try{ p = (typeof fighters !== 'undefined' && fighters) ? fighters[0] : null; }catch(e){}
    if (p && p.state === 'grabbed' && p.grabbedBy){
      by = p.grabbedBy;
      var link = null;
      try{ link = p._grapLink || by._grapLink || null; }catch(e){}
      var strainTarget = (link && link.a) ? link.a : by;
      var before = strainTarget._gripStrain || 0;
      var r = _orig.apply(this, arguments); /* engine mash runs here */
      var after = strainTarget._gripStrain || 0;
      if (after > before){
        /* The mash fed strain — the elbow/knee is a real hit on the carrier. */
        struggleHit(p, by);
      }
      return r;
    }
    return _orig.apply(this, arguments);
  };
  wrapped.__struggleOut = true;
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
    version:'1.0.0',
    gripHold: gripHold(),
    gripDrain: gripDrain(),
    aiStruggleBaseMs: AI_STRUGGLE_BASE_MS,
    installed: { update: installed.update, playerAttack: installed.playerAttack },
    refusals: refusals.slice(),
    blockers:[
      'Not deployed: workspace fragment only — live build still stale (5,614,597 B, 2026-11-22 16:49 GMT). Deploy = splice into the engine + redeploy + phone check.',
      'Lands WITH the grapple-deliver brick (v1.1.0): the hold ends only on a ZONE press or a struggle-out. Neither brick lands alone.',
      '2K26 grapple/struggle code NOT IN HAND (see header): the mash shape, strain rate and break values follow the ENGINE\'s own code; the AI-victim struggle cadence (400 ms base, stamina/poise-scaled) is a BANNON design decision, not a 2K26 value.',
      'Carrier strikes during a carry are NOT in scope (owner 2026-11-23): they would need extra inputs beyond the face buttons, which deliver. Hands-occupied = no strike. Possible later addition only.'
    ]
  };
}

var API = {
  GRIP_HOLD_DEFAULT: GRIP_HOLD_DEFAULT,
  GRIP_DRAIN_DEFAULT: GRIP_DRAIN_DEFAULT,
  MASH_CD_MS: MASH_CD_MS,
  MASH_GATE: MASH_GATE,
  MASH_COST: MASH_COST,
  AI_STRUGGLE_BASE_MS: AI_STRUGGLE_BASE_MS,
  install: install, installUpdateWrap: installUpdateWrap,
  installPlayerAttackWrap: installPlayerAttackWrap,
  releaseHold: releaseHold, struggleHit: struggleHit, status: status
};
if (typeof window !== 'undefined'){
  window.BANNON_STRUGGLE_OUT = API;
  try{ install(); }catch(e){}
}
if (typeof module !== 'undefined' && module.exports) module.exports = API;
})();
