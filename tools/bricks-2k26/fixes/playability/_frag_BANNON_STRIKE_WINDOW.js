/* ============================================================================
   BANNON_STRIKE_WINDOW — hit-window crossing detection for poseAttack
   Brick 3 of the playability kit. A wrapper on Fighter.prototype.poseAttack
   (the outermost wrapper wins, so it reads the phase BEFORE the whole
   wrapper chain runs and AFTER it returns — no source patching, no eval,
   and it works regardless of how many other poseAttack wrappers the
   engine already carries).
   Splice order: TOUCH_DELIVER, GRAPPLE_DELIVER, STRIKE_WINDOW,
   STRIKE_CLIPS (ANIM_LIVE v1.1), LOCOMOTION.

   ---------------------------------------------------------------------------
   2K26-CODE GROUNDING (owner standing order 2026-11-23: cite the actual 2K26
   file/evidence, or mark it NOT IN HAND).
   ---------------------------------------------------------------------------
   * 2K26's hit-detection code is NOT IN HAND. We hold 2K26 clips, motion
     tables and Sdb strings — not the executable gameplay source or a
     decompilation of how 2K26 tests a strike contact. Nothing below
     claims that 2K26 detects hits by interval crossing, or any other
     specific mechanism. The brief's suggestion ("hit detection as a
     swept/interval crossing") is a DESIGN SHAPE, not a cited 2K26
     behaviour, and this header says so plainly.
   * What the repair IS grounded in (closest VERIFIED code we hold):
     - The ENGINE's own phase math, measured, not guessed (lane 2):
       poseAttack (engine L6212) advances attackPhase by
       phaseStep = dt * spd * 2.2 (L6255-6270, CLIP_RATE branch aside)
       and registers the single hit only inside the containment window
       `p >= 0.42 && p <= 0.58 && !this.hitLanded` (L6315-6325), and
       multi-hit contacts inside `p >= _h.t && p <= _h.t + 0.10`
       (L6305-6314). At the owner's frame rate the loop substeps at
       sdt = 0.090, so phaseStep ~= 0.198 * spd against a 0.16-wide
       window: driven over all 25 STRIKE_MAP moves, the containment
       test lands 35/72 (~49%). The failure is IN the engine's own
       formula — a step that lands past both edges of a window the
       test never samples. Crossing detection (fire when the phase
       CROSSES the contact point between two sampled frames) is the
       minimal repair of that exact formula: it changes WHEN a contact
       is observed, not what a contact is.
     - Tekken, the closest verified fighting-game code we hold with
       real per-move hit data: the .tkmvst extractions (King, 2,787
       moves, 15.7 MB, TKM21.0) decode real movesets from real game
       files, and Tekken moves carry hit frames as POINTS in the move
       timeline, not as sampled windows — a contact is a frame the
       timeline passes through, which is what crossing detects. That is
       a structural parallel from a real game file we hold, not a
       claim about 2K26's code.
     - The engine's own CLIP_RATE branch (L6245-6270) already treats
       the clip's duration as the authority for phase rate — the same
       "the timeline, not the sample" principle.
   * ONE FIRE PER CONTACT, exactly as today at 60 FPS: a crossing of
     0.42 happens exactly once per swing, and the wrapper checks the
     same flags the original sets (this.hitLanded, this._hitFlags), so
     a contact the original already fired is never fired twice.
     Range/facing gates inside registerHit (L12297) are untouched —
     this brick never calls registerHit except through the same call
     the original would have made, with the same move object.
   ---------------------------------------------------------------------------
   Depends on: nothing (loads standalone). Works with or without a clip
   attached to the move; with a real 2K26 clip the CLIP_RATE branch
   shrinks the steps, and the crossing fix still applies.
   Refusal model: if Fighter.prototype.poseAttack is not found,
   install() records the blocker and returns {ok:false}.
   ========================================================================== */
(function(){
'use strict';

var SINGLE_HIT_PHASE = 0.42;  /* engine L6315: the single-hit contact point */
var MULTI_HIT_WINDOW = 0.10;  /* engine L6305: multi-hit window width (kept only as a comment — the crossing test does not need it) */

var installed = false;
var refusals = [];
var recovered = 0;            /* contacts this wrapper fired that the original stepped over */

function install(){
  if (installed) return { ok:true, already:true };
  if (typeof window === 'undefined' || !window.Fighter || !window.Fighter.prototype ||
      typeof window.Fighter.prototype.poseAttack !== 'function'){
    refusals.push({ where:'poseAttack', reason:'Fighter.prototype.poseAttack not found yet' });
    return { ok:false, reason:'Fighter.prototype.poseAttack not found yet — call install() again after the engine loads' };
  }
  var _orig = window.Fighter.prototype.poseAttack;
  window.Fighter.prototype.poseAttack = function(dt){
    /* Record prevPhase BEFORE the phase advances — the whole point. */
    var prevPhase = this.attackPhase;
    var r = _orig.apply(this, arguments);
    try{
      var m = this.attackData;
      if (!m) return r;
      /* NOTE: no state === 'attack' gate here on purpose — the original
         may have called endAttack() on this same call (p >= 1) after
         stepping over the contact; the hit still happened during the
         swing and must still register. The flags below are the guard. */
      var p = this.attackPhase;
      if (!(p > prevPhase)) return r;   /* phase did not advance — nothing could have been crossed */
      var hits = (m && m.hits && m.hits.length) ? m.hits
        : (m && m.name && typeof window !== 'undefined' && window.__authoredHits && window.__authoredHits[m.name]) || null;
      var registerHitFn = (typeof registerHit === 'function') ? registerHit : null;
      if (!registerHitFn) return r;
      if (hits && hits.length){
        /* Multi-hit: one fire per contact whose point was crossed. */
        if (!this._hitFlags || this._hitFlags.__move !== m) this._hitFlags = { __move: m };
        for (var hi = 0; hi < hits.length; hi++){
          var h = hits[hi];
          if (!this._hitFlags[hi] && prevPhase < h.t && p >= h.t){
            this._hitFlags[hi] = true;
            this.hitLanded = true;
            var sub = Object.assign({}, m, { limb: h.limb || m.limb, power: h.power || m.power, _hitIndex: hi });
            try{ if (window.PHYS_STRIKE && window.RK_BODY && window.BPHYS && window.BPHYS.physStrike) window.BPHYS.physStrike(this, sub); }catch(e){}
            registerHitFn(this, sub);
            recovered++;
            if (h.type === 'grapple' && m.endsIn === 'CLINCH'){
              try{ this._pendingClinch = true; }catch(e){}
            }
          }
        }
      } else {
        /* Single hit: fire when the contact point was crossed this frame. */
        if (!this.hitLanded && prevPhase < SINGLE_HIT_PHASE && p >= SINGLE_HIT_PHASE){
          this.hitLanded = true;
          try{ if (window.PHYS_STRIKE && window.RK_BODY && window.BPHYS && window.BPHYS.physStrike) window.BPHYS.physStrike(this, m); }catch(e){}
          registerHitFn(this, m);
          recovered++;
        }
      }
    }catch(e){}
    return r;
  };
  window.Fighter.prototype.poseAttack.__strikeWindow = true;
  installed = true;
  return { ok:true };
}

function status(){
  return {
    live:false, /* set true only by the deploy step, never by this brick */
    version:'1.0.0',
    singleHitPhase: SINGLE_HIT_PHASE,
    installed: installed,
    contactsRecovered: recovered,
    refusals: refusals.slice(),
    blockers:[
      'Not deployed: workspace fragment only — live build still stale (5,614,597 B, 2026-11-22 16:49 GMT). Deploy = splice into the engine + redeploy + phone check.',
      '2K26 hit-detection code NOT IN HAND (see header): crossing detection repairs the engine\'s own containment test, grounded in the engine\'s measured phase math and in Tekken .tkmvst hit-frame structure — it is not a quote of 2K26 code.',
      'This brick makes strikes LAND. It does not change what plays — the 25 plain button strikes still need their 2K26 clips extracted (5,890 banks unextracted).'
    ]
  };
}

var API = {
  SINGLE_HIT_PHASE: SINGLE_HIT_PHASE,
  install: install, status: status,
  contactsRecovered: function(){ return recovered; }
};
if (typeof window !== 'undefined'){
  window.BANNON_STRIKE_WINDOW = API;
  try{ install(); }catch(e){}
}
if (typeof module !== 'undefined' && module.exports) module.exports = API;
})();
