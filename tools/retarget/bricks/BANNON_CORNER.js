/* BANNON_CORNER v1.0.0 — corner lean / corner slump / apron climb + knocked-down chain + watchdog
   (Bannon wiring lane B, AUDIT.md §6 P0-2, 2026-11-27)
   Canonical brick: tools/retarget/bricks/BANNON_CORNER.js. Load BEFORE BANNON_ANIMFIX.js
   (same marker mechanism as BANNON_ROLEMAP — see tools/retarget/inject_animfix.py, order
   ROLEMAP, CORNER, ANIMFIX). Every call ANIMFIX makes into this brick is guarded
   (window.BANNON_CORNER && ...), so a missing brick degrades to v1.4 behaviour, never a crash.

   WHAT IT DOES
   1. KNOCKED-DOWN CHAIN — down → knocked_down → lying_idle → getup → idle. The knocked_down
      role (21 clips, face-matched by clipFace/chest-normal at runtime exactly like lying_idle)
      plays the fall to the mat once; when it ends the phase flips to lying_idle (loop) until
      exitRagdollToGetup hands the body to 'getup'. The phase flip itself lives in the ANIMFIX
      patch (reactWant / mixRole); this brick owns the role lists + the watchdog below.
   2. CORNER LEAN / CORNER SLUMP — two NEW engine states. The engine has NO corner-lean/slump
      states and NO corner-lean/slump clips (move-map 'Corner Lean In/Out' + 'Instant Recovery
      – Corner Lean' are motion 65535, unlinked, no clip — all 10 corner-lean rows, verified
      2026-11-27). The states are wired anyway on the nearest available clips, both verified
      present in the retargeted bank on lane2/convert-role-map-451 (bind_verify_451.json):
        cornerLean  -> role rope_lean   (18 clips; a lean against the ROPES, not the pad —
                                         the difference is stated, not hidden)
        cornerSlump -> role groggy_idle (22 clips; a hunched stun idle, not a corner slump)
      Entry is detected here (cornerStep, called from ANIMFIX step() before drive/apply):
      the fighter is trapped in a corner by the engine's own CORNER_PHYS block
      (f._inCorner set, f._cornerPose 'standing') and calm (idle/walk, trapped > 0.4 s) for
      a lean, or stunned in the corner (state 'stun') for a slump. Combat states, the
      treeOfWoe / ropeDrape poses, ragdoll and grappling all take precedence — the lean
      releases the moment the engine takes the body back.
   3. POSITIONAL CONSTRAINT (the turnbuckle lean is a constraint, not just a clip) — while
      a lean/slump state holds, the body's root is PINNED to the corner pad: f.x / f.z are
      set every frame to the pad point (nearest RING_CORNERS entry, moved 0.28 m toward the
      ring centre so the back sits against the pad instead of the root sitting on the post),
      f.vx / f.vz are zeroed, and f.facing turns toward the opponent (ring centre if none).
      The clip plays LOCKED to the corner, never floating near it. The pin uses the engine's
      OWN live geometry, read fresh every frame (the ring is live-tunable):
        ARENA_HALF (default 3.2), ARENA_HALF_Z (default 2.2) — `let` globals in
          BANNON_v150.html, live-tunable via localStorage 'bannonRing' (halfX/halfZ)
        RING_CORNERS = [{x: ±(ARENA_HALF-0.15), z: ±(ARENA_HALF_Z-0.15)}] — (±3.05, ±2.05)
          at defaults; Fighter.prototype.nearestCorner() returns the entry within 1.25 m
        RING.floorY — mat height (default 0); the model rides at floorY + zoneY through
          ANIMFIX apply(), unchanged — the lean is in the RING zone (zoneY 0), so no
          height work is needed here
        CORNER_PHYS trap itself pins treeOfWoe/ropeDrape victims at (HX-0.03, HZ-0.03);
          the lean pad (0.28 m inset) is the standing-lean equivalent of that pin
      No 2K26 ring-zone/positioning data file exists in the extracted set (AUDIT §1.4) —
      the constraint is built from the engine's geometry above, not pulled from 2K26.
   4. APRON CLIMB — states 'apron', 'ringOut', 'ringIn' (the engine's real zone-transition
      states) plus the new state 'apronClimb' all bind role turnbuckle_climb (the only climb
      clips in the role map: 05F322BC0C44AB8F 1.23 s, 05F328BC0C44B5C1 1.63 s; 3rd clip
      A55F84B6E80E4E41 excluded — ends on the mat, a fall off the buckle). Root motion is
      STRIPPED (STRIP_ROLES, same as turnbuckle climb today): the engine owns the path —
      the live poseApronTransition smoothstep-interpolates f.x/f.z/zoneY from _transData
      (ox/oz/oy → nx/nz/ny) over _transDur (RING→APRON 1.0 s, APRON→RING 0.90 s,
      APRON→FLOOR 0.65 s, FLOOR→APRON 1.15 s), with the FLOOR→APRON leg posed as
      "Climb up: struggle pull, one knee up". The clip owns the pose, the engine owns the
      root — the same split as the turnbuckle climb. NO extra pin is applied here.
      The new 'apronClimb' state is NEVER assigned mid-transition by this brick: the
      transition only advances while state is exactly 'apron'
      (if (this.state==='apron'){ this.poseApronTransition(dt); ... }) and _zoneClamp's
      loose clamp covers only 'apron'/'ringIn'/'ringOut' — renaming mid-climb would freeze
      the transition and snap the climber against the walls. 'apronClimb' is registered
      in REACT_STATES for any caller that sets it (future engine/AI work); the live
      FLOOR→APRON climb plays through 'apron', and this brick records
      f._corner.apronClimb = true while one runs (visible in status()).
      Motion 54 (Spear / Running Forearm / Basement Dropkick vs Apron) is NOT a climb:
      3 move-map rows, 5 shared clip hashes, all ATTACKS against an apron victim — and
      none of the 5 hashes has a decoded file in clips-animit/ (they exist only as baked
      K26_54_ATK_* .jgz clips). See GAPS.md. No true apron-climb clip exists anywhere
      in the decoded bank (0 move-map rows match apron + climb/enter/slide/roll-in).
   5. WATCHDOG FALLBACK — any state with no clip bound falls back to lying_idle (loop,
      face-matched), never bind pose, never T-pose. Fires only when nothing else owns the
      body: not ragdoll, no combat/studio clip driving it (clipDriven 150 ms window), and
      the state is not one the engine owns procedurally (PROTECTED below). It does NOT
      fire for states ANIMFIX already binds (the reaction branch runs first) or for OWN
      states (idle/walk/getup/...). Every firing is counted in status() for the proof lane.

   ROLE NAMES come from role-map.json ONLY (via window.BANNON_ROLEMAP when present, else
   the baked lists below — copied verbatim from role-map.json on main, format
   bannon-role-map/1, generated 2026-11-27, blob bc691cd2). No clip/motion id is invented.
   Get-up pick is UNCHANGED: CFG.getup 4-clip face-match first (ANIMFIX pickGetup), with
   lane A's second pass over the full 38-clip getup role only when no CFG clip
   face-matches. The 38 getup clips carry NO position labels (supine/prone/kneeling) in
   any file — the face-match pick is the only split that exists; see GAPS.md. */
(function(){
  'use strict';
  if (window.BANNON_CORNER) return;
  var VERSION = '1.0.0';

  // ── baked role lists (fallback only — BANNON_ROLEMAP wins when present) ─────────────
  // Copied verbatim from assets/moves/2k26/role-map.json (roles.<role>, list order = priority).
  var BAKED = {
    knocked_down: ["96ACFA759C1D5ABE", "C7B67386E67483DD", "647756B4882BC119", "F3A9FCDC4AC3CE1F", "9DCFC4A9605B0E6A", "D4481B64750C4213", "9DCFC2A9605B0B04", "D4481A64750C4060", "9C3C503F76619900", "758F6D1793276FAC", "D4481D64750C4579", "9C3C533F76619E19", "F3A9FBDC4AC3CC6C", "A55F83B6E80E4C8E", "D4482064750C4A92", "B947945C368EBBE9", "A55F82B6E80E4ADB", "A22C069C7614E996", "A22C059C7614E7E3", "9DCFC3A9605B0CB7", "B947935C368EBA36"],
    lying_idle: ["4807A1A0BE608F22", "5BD4C6B48349BD6D", "8026904645E7FB61", "5BD4C5B48349BBBA", "5BD4C3B48349B854", "80268E4645E7F7FB", "12A3BD88AE6B781F", "5BD4C4B48349BA07", "8026914645E7FD14", "8026944645E8022D", "80230A4645E4E1D8", "8026934645E8007A", "4811B3A0BE69023D", "4811B2A0BE69008A"],
    rope_lean: ["996E43A29AB6DC76", "7CB9F1CFFCBB05E2", "D9FEA7C27D67085F", "9C43633F7667D7F7", "D4339B6474FABF89", "9DE74AA9606ED0FD", "6970AEC1C6BAF51D", "647753B4882BBC00", "D441336475064C2D", "1EB3554CAC67A463", "8EE21B06CC2C1623", "8EE5A106CC2F2FAC", "FBD50E371FCFBEAD", "9DE748A9606ECD97", "8EDE9906CC290366", "1EB6DB4CAC6ABDEC", "E670EF647F91C08C", "E670F0647F91C23F"],
    groggy_idle: ["44ACB19926373BDA", "30CBA64CB6DF8410", "30CBA74CB6DF85C3", "1EB6DC4CAC6ABF9F", "79DFF2C1CFC97EB8", "79DFF3C1CFC9806B", "AFAE09A96AA1616C", "AFAE0AA96AA1631F", "74B0C54F046C8628", "74B0CC4F046C920D", "74B0C84F046C8B41", "647AD8B4882ED3D6", "0F0853337DE51CA8", "647758B4882BC47F", "64775AB4882BC7E5", "647ADCB4882EDAA2", "6481E5B48835089B", "199E59BD7B5F0DE8", "D50518C171DB75CC", "647ADDB4882EDC55", "6481E7B488350C01", "199E5BBD7B5F114E"],
    // turnbuckle_climb: the 2 BOUND clips only. 3rd role-map clip A55F84B6E80E4E41 is EXCLUDED
    // (ends on the mat — a fall off the buckle, hips 1.227 -> 0.166, dur 3.3 s), same as ANIMFIX v1.3.
    turnbuckle_climb: ["05F322BC0C44AB8F", "05F328BC0C44B5C1"]
  };
  var EXCLUDED_CLIMB = 'A55F84B6E80E4E41';

  // State -> role table for the states this lane adds (ANIMFIX REACT_STATES mirrors it).
  var CORNER_STATES = {
    cornerLean:  { role: 'rope_lean',        loop: true,  strip: false },
    cornerSlump: { role: 'groggy_idle',      loop: true,  strip: false },
    apron:       { role: 'turnbuckle_climb', loop: false, strip: true  },
    ringOut:     { role: 'turnbuckle_climb', loop: false, strip: true  },
    ringIn:      { role: 'turnbuckle_climb', loop: false, strip: true  },
    apronClimb:  { role: 'turnbuckle_climb', loop: false, strip: true  }
  };
  // Engine states the watchdog NEVER overrides: the engine owns their pose procedurally
  // (aerial / carry / hold). Every other unbound state falls back to lying_idle.
  var PROTECTED = { attack: 1, deliver: 1, dive: 1, vault: 1, perch: 1, ropeperch: 1, submitted: 1, carry: 1 };
  // Engine states that end a lean/slump on sight (the engine took the body back).
  var RELEASE_STATES = { attack: 1, hurt: 1, flinch: 1, stumble: 1, stagger: 1, grab: 1, grabbed: 1, down: 1, falling: 1, getup: 1, climb: 1, turnbuckleClimb: 1, ropeclimb: 1, vault: 1, dive: 1, perch: 1, ropeperch: 1, pinCover: 1, pinnedDown: 1, submitted: 1, knockout: 1, carry: 1, ropegrab: 1, ropelean: 1 };
  var HOLD_STATES = { cornerLean: 1, cornerSlump: 1, idle: 1, walk: 1, stun: 1 };

  // Tunables (seconds / metres). SLUMP_MAX matches the engine's own treeOfWoe gravity rule
  // (3.5 s, then the victim slumps out through the real down state).
  var LEAN_ENTER_T = 0.4, LEAN_MAX = 6.0, SLUMP_MAX = 3.5, SLUMP_COOLDOWN = 3.0;
  var FAR_DIST = 2.5, FAR_RELEASE = 1.0, PAD_INSET = 0.28;

  var ST = { enters: { cornerLean: 0, cornerSlump: 0 }, releases: 0, lastRelease: null,
             slumpToDown: 0, watchdog: 0, watchdogStates: {}, apronClimbs: 0, apronClimbFrames: 0 };

  function on(){ return window.BANNON_CORNER !== false; }
  function num(v, d){ return (typeof v === 'number' && isFinite(v)) ? v : d; }
  function nowMs(){ try { return performance.now(); } catch (e) { return 0; } }

  // ── role lists: BANNON_ROLEMAP (lane A) wins, baked lists are the fallback ───────────
  function list(role){
    try {
      var R = (typeof window !== 'undefined' && window.BANNON_ROLEMAP) || null;
      if (R && R.list) { var L = R.list(role) || []; if (L.length) return L.slice(); }
      if (R && R.roles && R.roles[role]) return R.roles[role].slice();
    } catch (e) {}
    return (BAKED[role] || []).slice();
  }
  function roleOf(state){ var c = CORNER_STATES[state]; return c ? c.role : null; }

  // ── ring geometry: the engine's own live values, read fresh every call ──────────────
  // ARENA_HALF / ARENA_HALF_Z are `let` globals in BANNON_v150.html (defaults 3.2 / 2.2,
  // live-tunable via localStorage 'bannonRing'). RING.floorY is the mat height (default 0).
  // Corners use the engine's RING_CORNERS formula (post centres inset 0.15 m), computed from
  // the LIVE half-values so a retuned ring moves the pad with it.
  function geom(){
    var AH = num(window.ARENA_HALF, 3.2), AHZ = num(window.ARENA_HALF_Z, 2.2), fy = 0;
    try { if (window.RING && window.RING.floorY != null) fy = +window.RING.floorY || 0; } catch (e) {}
    var ix = AH - 0.15, iz = AHZ - 0.15;
    return { halfX: AH, halfZ: AHZ, floorY: fy,
             corners: [{ x: ix, z: iz }, { x: -ix, z: iz }, { x: ix, z: -iz }, { x: -ix, z: -iz }] };
  }
  function nearestCorner(f, g){
    var best = null, bd = 1e9;
    for (var i = 0; i < g.corners.length; i++){
      var c = g.corners[i], d = Math.hypot(c.x - (f.x || 0), c.z - (f.z || 0));
      if (d < bd){ bd = d; best = c; }
    }
    return { corner: best, dist: bd };
  }
  // Pad point: the corner post moved PAD_INSET toward the ring centre, so the fighter's
  // BACK sits against the pad while the root stays inside the ring (at defaults the
  // nearest post is (±3.05, ±2.05) and the pad is ≈ (±2.82, ±1.89)).
  function padPoint(c){
    var dx = -c.x, dz = -c.z, L = Math.hypot(dx, dz) || 1;
    return { x: c.x + dx / L * PAD_INSET, z: c.z + dz / L * PAD_INSET };
  }
  function opponent(f){
    try { var o = f.opponent && f.opponent(); return o || null; } catch (e) { return null; }
  }
  function clipDrivenRecent(f){
    // Same 150 ms window as ANIMFIX clipDriven(): a combat/studio clip owns the body.
    try { return !!(f._clipDriveAt && (nowMs() - f._clipDriveAt) < 150); } catch (e) { return false; }
  }

  // ── corner lean / slump state machine (called from ANIMFIX step(), before drive/apply) ──
  function cornerState(f){ return (f._corner && f._corner.state) || null; }
  function enter(f, S, which){
    S.state = which; S.t = 0; S.farT = 0;
    f.state = which; f.stateTime = 0;
    ST.enters[which] = (ST.enters[which] || 0) + 1;
  }
  function release(f, S, why){
    S.state = null; S.t = 0; S.farT = 0;
    // Re-entry cooldown: without it a released lean re-enters on the very next frame
    // (idle + _corneredT still > 0.4 s) and the clip restarts every second. The cooldown
    // gives the fighter a real idle window to walk out of the corner.
    S.leanCoolUntil = nowMs() + 1500;
    if (f.state === 'cornerLean' || f.state === 'cornerSlump'){ f.state = 'idle'; f.stateTime = 0; }
    ST.releases++; ST.lastRelease = why;
  }
  function slumpToDown(f, S){
    // A slumped fighter slides down the pad into the real down state — the same rule the
    // engine uses for treeOfWoe (3.5 s, then state 'down'). The knocked_down chain owns
    // the body from here (down → knocked_down → lying_idle → getup → idle).
    S.state = null; S.t = 0; S.farT = 0;
    S.slumpCoolUntil = nowMs() + SLUMP_COOLDOWN * 1000;
    f.state = 'down'; f.stateTime = 0;
    try { f.downTimer = Math.max(f.downTimer || 0, 1.0); } catch (e) {}
    ST.slumpToDown++;
  }
  function pin(f, S){
    var g = geom(), nc = nearestCorner(f, g), pad = padPoint(nc.corner);
    f.x = pad.x; f.z = pad.z;
    try { f.vx = 0; f.vz = 0; } catch (e) {}
    var o = opponent(f);
    if (o) f.facing = Math.atan2((o.x || 0) - f.x, (o.z || 0) - f.z);
    else f.facing = Math.atan2(-f.x, -f.z);
    S.pad = pad; S.corner = nc.corner;
  }
  function cornerStep(f, dt){
    if (!on() || !f) return;
    var S = f._corner || (f._corner = { state: null, t: 0, farT: 0, slumpCoolUntil: 0, apronClimb: false, pad: null, corner: null });
    var st = f.state;
    // Mark a live FLOOR→APRON climb (the true apron climb). The state is NOT renamed:
    // poseApronTransition only advances while state is exactly 'apron', and _zoneClamp's
    // loose clamp covers only 'apron'/'ringIn'/'ringOut' — renaming would freeze the climb.
    if (st === 'apron' && f._transData && f._transData.from === 'FLOOR' && f._transData.to === 'APRON'){
      if (!S.apronClimb){ S.apronClimb = true; ST.apronClimbs++; }
      ST.apronClimbFrames++;
    } else if (st !== 'apron'){ S.apronClimb = false; }
    // Holding a lean/slump: release the moment the engine takes the body back.
    if (S.state){
      var rel = null;
      if (f.ragdoll || f.grappling) rel = 'engine-took-over';
      else if (!f._inCorner) rel = 'left-corner';
      else if (f._cornerPose && f._cornerPose !== 'standing') rel = 'pose:' + f._cornerPose;
      else if (RELEASE_STATES[st]) rel = 'state:' + st;
      else if (!HOLD_STATES[st]) rel = 'state:' + st;
      else if (S.state === 'cornerSlump' && S.t > SLUMP_MAX){ slumpToDown(f, S); return; }
      else if (S.state === 'cornerLean' && S.t > LEAN_MAX) rel = 'max-lean';
      else if (S.state === 'cornerLean'){
        // The opponent walked away: give the lean up — but only for a lean, never for
        // a slump (a slumped fighter slides down on the timer, whatever the opponent does).
        var o = opponent(f);
        if (o && Math.hypot((o.x || 0) - (f.x || 0), (o.z || 0) - (f.z || 0)) > FAR_DIST){
          S.farT += (dt || 0.016); if (S.farT > FAR_RELEASE) rel = 'opponent-left';
        } else S.farT = 0;
      }
      if (rel){ release(f, S, rel); return; }
      S.t += (dt || 0.016);
      pin(f, S);
      return;
    }
    // Not leaning: entry checks. The engine's CORNER_PHYS trap owns the corner
    // (_inCorner set, _cornerPose 'standing'); this brick only adds the clip + the pin.
    if (f.ragdoll || f.grappling || !f._inCorner) return;
    if (f._cornerPose && f._cornerPose !== 'standing') return;
    if (clipDrivenRecent(f)) return;
    if (st === 'stun'){
      if (nowMs() < (S.slumpCoolUntil || 0)) return;
      enter(f, S, 'cornerSlump');
      pin(f, S);
      return;
    }
    if ((st === 'idle' || st === 'walk') && ((f._corneredT || 0) > LEAN_ENTER_T)){
      if (nowMs() < (S.leanCoolUntil || 0)) return;
      enter(f, S, 'cornerLean');
      pin(f, S);
      return;
    }
  }

  // ── watchdog fallback: any unbound state -> lying_idle (never bind pose, never T-pose) ─
  // ctx is supplied by ANIMFIX (it owns the closure): { roleList, clipFace, lyingFaceUp,
  // cache, load, firstLoaded, clipDriven }. Called from want() only after the reaction
  // branch (bound states) and the OWN branch (idle/walk/getup/...) have both passed.
  function watchdogWant(f, st, ctx){
    if (!f || !ctx) return null;
    if (f.ragdoll) return null;
    if (PROTECTED[st]) return null;
    try { if (ctx.clipDriven && ctx.clipDriven(f)) return null; } catch (e) {}
    var list = [];
    try { list = (ctx.roleList ? ctx.roleList('lying_idle') : []) || []; } catch (e) { list = []; }
    if (!list.length) list = BAKED.lying_idle.slice();
    var up = null;
    try { up = ctx.lyingFaceUp ? ctx.lyingFaceUp(f) : null; } catch (e) { up = null; }
    var h = null;
    if (up != null){
      for (var i = 0; i < list.length; i++){
        if (ctx.cache[list[i]]){
          var fc = null;
          try { fc = ctx.clipFace ? ctx.clipFace(f, list[i]) : null; } catch (e) { fc = null; }
          if (fc === up){ h = list[i]; break; }
        }
      }
    }
    if (!h) h = ctx.firstLoaded ? ctx.firstLoaded(list) : (list[0] || null);
    if (!h || !ctx.cache[h]){ if (h && ctx.load) ctx.load(h).catch(function(){}); return null; }
    ST.watchdog++;
    ST.watchdogStates[st] = (ST.watchdogStates[st] || 0) + 1;
    return { hash: h, kind: 'react:lying_idle', loop: true, rate: 1, fade: 0.12 };
  }

  window.BANNON_CORNER = {
    version: VERSION,
    lists: BAKED,
    list: list,
    roleOf: roleOf,
    states: CORNER_STATES,
    protectedStates: PROTECTED,
    excludedClimb: EXCLUDED_CLIMB,
    cornerStep: cornerStep,
    cornerState: cornerState,
    watchdogWant: watchdogWant,
    geometry: geom,
    padPoint: padPoint,
    status: function(){
      var o = JSON.parse(JSON.stringify(ST));
      o.version = VERSION; o.geometry = geom();
      o.knocked_down = list('knocked_down').length;
      o.lying_idle = list('lying_idle').length;
      return o;
    }
  };
  try { console.log('%c[BANNON_CORNER] v' + VERSION + ' live — corner lean/slump + apron climb + knocked-down chain + lying_idle watchdog', 'color:#7CFC00'); } catch (e) {}
})();
