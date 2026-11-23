// BANNON LANE A (match actually starts) — (a) BELL SETTLE.
// When the bell rings, both fighters must be standing ON the mat, facing each
// other, in guard/idle — not floating in frozen mid-air poses, not still behind
// the curtain, not wherever the entrance left them.
//
// GROUNDING (Bannon engine code in hand — this is NOT 2K26 behaviour):
// - The settle copies Fighter.prototype.resetForRound's POSITIONING lines only
//   (combined engine L10450): x/z/facing/dir, root at y=0, every joint snapped
//   to POSE.stance (pelvis 0.90, shoulders 1.34, feet 0.05), ftTgtL/R. It does
//   NOT copy the hp/stamina/damage resets — the bell must not heal anyone.
// - Home spots are the walkout's own: ±1.5, z=0 (BANNON_WALKOUT homeSpot,
//   L60581) — the same spots release() already puts a finished walker on.
// - The trigger is the engine's own 'bannon:bell' CustomEvent, dispatched by
//   BANNON_PHASE.ring() (L66129) exactly once per match (guarded by
//   S.combat === 'OFFICIAL'). A1's bell gate owns WHEN the bell rings; this
//   fragment owns WHERE the bodies are when it does. No bell/phase code is
//   touched here.
// - The force-release reuses the engine's own BANNON_WALKOUT.skip() ->
//   finish('skip') -> release(f) chain (L60836, L60700). A man held behind
//   the curtain by the sequence (SEQ hold, not in the active walk) is settled
//   directly, because skip() cannot reach him.
// - No clip is played in the settle. Idle/walk clip wiring is owned by the
//   anim-live / clips lanes; the pose here is the engine's own procedural
//   guard stance (POSE.stance), already in hand. The idle clip itself exists
//   in core.json (audit C1); the VPW2 walk/idle/run retargets are already
//   done and headless-proved 53/53 (bannon-clips-all.md §2 Lane D) —
//   neither is re-authored here.
// - What is NOT in hand: 2K26's own match-start / state-machine code. No
//   public ready-made decrypted 2K26 dump exists anywhere (decrypt lane:
//   bannon-decrypt-all/community.md — free surface covered; the only route
//   is AuroraForge CAK Foundry extraction from the game CAKs on the
//   Windows/VM side, CAK lane's job). So this settle is labelled Bannon
//   engine code, not 2K26 behaviour. Exact blocker for a 2K26-grounded
//   version: 2K26 match-start code, inside the 15 game CAKs (113.9 GiB,
//   SteamDB depot 3717071); unlock = run AuroraForge CAK Foundry v1.7.5a
//   against the owner's 2K26 install and extract the match-flow code.
// - The model-height foot-snap was checked, not changed: boneByName is
//   keyed lowercased (engine L17903 comment), so the native-pose foot-snap
//   already matches Mixamo names ('mixamorigleftfoot' contains 'leftfoot').
//   Feet 0.10–0.30 m up at idle is the native-pose hold + sole offset, a
//   look owned by anim-live/retarget — not a logic defect for this lane.
//
// BEHAVIOUR:
// - On 'bannon:bell': settle every non-interferer, non-ragdoll fighter to
//   his home spot (index 0 -> -1.5, index 1 -> +1.5, z=0), zone RING,
//   zoneY 0, root y=0, state idle, facing his opponent. Idempotent — a
//   man the walkout already released lands on the same spot and stance.
// - 2.5 s after the bell, any fighter still _entering gets force-released
//   (walk skip if a walk is active, then settle directly) and it is
//   announced once. A ragdolled body is never settled — physics owns it.
(function(){
  'use strict';

  var HOME_X = 1.5;          // walkout homeSpot: ±1.5, z=0
  var GRACE_MS = 2500;       // still entering this long after the bell: force-release
  var STANCE = null;         // resolved lazily from POSE.stance

  function mix(a, b, t){ return a + (b - a) * t; }

  // settleFighter(f, x) — resetForRound's positioning, WITHOUT the
  // hp/stamina/damage resets. Pure except for the fighter object itself.
  // Returns true when the fighter was settled, false when skipped.
  function settleFighter(f, x){
    if (!f || f._interferer) return false;
    if (f.ragdoll) return false;                       // physics owns a ragdolled body
    var stance = STANCE;
    try{ if (!stance && typeof POSE !== 'undefined' && POSE.stance) stance = STANCE = POSE.stance; }catch(e){}
    if (!stance) return false;
    var facing = (x < 0) ? 0 : Math.PI;               // resetForRound L10450
    try{
      f.state = 'idle'; f.stateTime = 0;
      f.downStage = 0; f.getupStage = 0; f.downRest = 0;
      f.vx = 0; f.vz = 0; f.airLift = 0;
      f.x = x; f.z = 0; f.facing = facing; f.dir = (x < 0) ? 1 : -1;
      if (f.root && f.root.position) f.root.position.set(x, 0, 0);
      if (f.root && f.root.rotation) f.root.rotation.set(0, facing, 0);
      if (f.root && f.root.scale) f.root.scale.set(1, 1, 1);
      var joints = null;
      try{ joints = (typeof JOINTS !== 'undefined') ? JOINTS : Object.keys(f.J || {}); }catch(e){ joints = Object.keys(f.J || {}); }
      if (f.J) for (var i = 0; i < joints.length; i++){
        var j = joints[i], v = stance[j];
        if (!v && j === 'neck' && stance.chest && stance.head)   // resetForRound neck derivation (t=0.52)
          v = [ mix(stance.chest[0], stance.head[0], 0.52), mix(stance.chest[1], stance.head[1], 0.52), mix(stance.chest[2], stance.head[2], 0.52) ];
        if (v && f.J[j] && typeof f.J[j].snap === 'function') f.J[j].snap(v[0], v[1], v[2]);
      }
      if (f.ftTgtL && stance.ftL && typeof f.ftTgtL.set === 'function') f.ftTgtL.set(stance.ftL[0], stance.ftL[1], stance.ftL[2]);
      if (f.ftTgtR && stance.ftR && typeof f.ftTgtR.set === 'function') f.ftTgtR.set(stance.ftR[0], stance.ftR[1], stance.ftR[2]);
      var zy = 0;
      try{ zy = (typeof window !== 'undefined' && window.ZONE_Y && window.ZONE_Y.RING != null) ? window.ZONE_Y.RING : 0; }catch(e){}
      f.zone = 'RING'; f.zoneY = zy; f.y = zy;
      f._entering = false; f._entryPhase = null;
    }catch(e){ return false; }
    return true;
  }

  // settleAll(fighters) — index 0 to -1.5, index 1 to +1.5, further men by
  // parity (same side rule as homeSpot). Returns the settled names.
  function settleAll(list){
    var done = [];
    if (!list || !list.length) return done;
    var men = [];
    for (var i = 0; i < list.length; i++) if (list[i] && !list[i]._interferer) men.push(list[i]);
    for (var k = 0; k < men.length; k++){
      var side = (k === 1) ? 1 : (k === 0 ? -1 : (k % 2 ? 1 : -1));
      if (settleFighter(men[k], side * HOME_X)) {
        try{ done.push((men[k].opts && men[k].opts.name) || ('fighter' + k)); }catch(e){ done.push('fighter' + k); }
      }
    }
    return done;
  }

  function fightersNow(){
    try{ return (typeof fighters !== 'undefined') ? fighters : []; }catch(e){ return []; }
  }

  var api = {
    settleFighter: settleFighter,
    settleAll: settleAll,
    HOME_X: HOME_X,
    GRACE_MS: GRACE_MS
  };

  // --- runtime install --------------------------------------------------------
  if (typeof window !== 'undefined'){
    window.__laneA = window.__laneA || {};
    window.__laneA.settleFighter = settleFighter;
    window.__laneA.settleAll = settleAll;
    window.__laneA.settledAt = window.__laneA.settledAt || 0;
    window.__laneA.settled = window.__laneA.settled || [];
    window.__laneA.forced = window.__laneA.forced || 0;

    window.addEventListener('bannon:bell', function(){
      var done = settleAll(fightersNow());
      window.__laneA.settledAt = Date.now();
      window.__laneA.settled = done;
      // Grace period: a man still _entering after the bell is stuck behind
      // the curtain or mid-walk. Force-release through the engine's own
      // walk skip, then settle directly (covers the SEQ-held man, whom
      // skip() cannot reach because he is not in the active walk).
      setTimeout(function(){
        try{
          var list = fightersNow(), stuck = [];
          for (var i = 0; i < list.length; i++)
            if (list[i] && list[i]._entering && !list[i]._interferer) stuck.push(list[i]);
          if (!stuck.length) return;
          try{ if (window.BANNON_WALKOUT && window.BANNON_WALKOUT.active && window.BANNON_WALKOUT.active()) window.BANNON_WALKOUT.skip(); }catch(e){}
          var redone = settleAll(list);
          window.__laneA.forced += stuck.length;
          window.__laneA.settled = redone;
          try{ if (typeof announce === 'function') announce('BOTH MEN IN THE RING', 'the entrance is cleared'); }catch(e){}
        }catch(e){}
      }, GRACE_MS);
    });
  }

  if (typeof module !== 'undefined' && module.exports) module.exports = api;
})();
