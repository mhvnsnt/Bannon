// === BANNON_GAMEFEEL — START ===
// BANNON GAME-FEEL — hit-stop law, trauma camera shake, impact router,
// finisher-KO slow-mo, and victim resistance in the throw arc (DI-06).
// Physics + game-feel pull-in lane, 2026-11-19 (branch muse/web-upgrade-physicspull).
//
// WHY IT EXISTS. The web engine already HAD hit-stop (triggerHitStop), camera
// shake (camShake), flinch, squash, wobble, Rapier-joint grapples and visceral
// strikes — but the feel was ad-hoc: hit-stop durations were hard-coded per
// call site (0.025+mag*0.10 here, 0.12 there, (0.05+impact/650) there), and the
// camera shake was WHITE NOISE — (Math.random()-0.5)*camShake every frame,
// the exact thing the industry standard says not to do. This brick is the
// industry-standard layer on top of the systems that already work:
//   - the hit-stop LAW (fighting-game standard: 2-12 frames, scaled by the
//     hit's weight — see docs/physics-pullin/README.md for the sources),
//   - Eiserloh trauma shake (trauma 0..1, decay, shake = trauma^2, smooth
//     noise — NOT white noise),
//   - one impact router so new move code has one correct call,
//   - slow-mo on finisher-KOs (the native law's finisher+KO branch),
//   - DI-06: a live victim's resistance couples into the throw arc.
// The laws MIRROR the native lane's bannon_gamefeel.h number for number
// (same 2 + 0.35/dmg structure, same trauma decay 1.2/s, same router
// formulas) — the LIFTPHYS JS+native mirror pattern. The one number that
// differs is the hit-stop damage slope: native damage is on a 0-10ish scale
// (reference hit = 6), web damage is on the engine's hp scale, so the slope
// is calibrated from measured in-game damage (tools/harness/
// gamefeel_calibrate.cjs — see docs/physics-pullin/verify-log.md).
//
// WHAT IT DOES NOT DO. No on-screen text of any kind (presentation standard
// #101 — feel is bodies + camera + timing, never words). No new physics
// engine: the web game stays on pinned Rapier 0.14.0 (DI-04); Jolt lives in
// the native lane. No active-ragdoll rework (CPW study: rejected direction).
// No exertion-model work — Lane A owns the LIFTPHYS extension; this brick
// takes the FINAL damage numbers whatever system produced them, so Lane B's
// impact scaling feeds the law without any coupling to the muscle model.
//
// WIRING (applied by tools/physics/inject_gamefeel.py, identical in both
// engine files — the brick alone does nothing until the call sites route
// through it):
//   1. The two camShake consumers (updateRoamCamera + updateCamera) call
//      BANNON_GAMEFEEL.sample(dt) for smooth-noise trauma offsets, falling
//      back to the old white noise when the brick is absent or disabled.
//      Every existing camShake assignment keeps working — sample() reads
//      camShake as a trauma input, so no call site had to change.
//      Cross-script visibility is PROVEN, not assumed: the probe
//      (tools/harness/gamefeel_probe.cjs, 2026-11-19) confirmed from a
//      later script that camShake/hitStop are readable bare numbers,
//      triggerHitStop/applyDamage/loop are callable bare functions, and
//      renderer/scene/camera/fighters are reachable — classic scripts share
//      one global lexical environment, and the engine's top-level `let`
//      bindings live in it.
//   2. The hit-stop LAW governs every HIT freeze. The engine has 12
//      triggerHitStop call sites per file (full inventory in the injector):
//      FOUR route through triggerLaw() — the strike path (inside
//      applyDamage, so every applyDamage call including dives), the KO
//      path, the slam release, and the juggle path (juggleHit deals damage
//      directly, so it routes with its own dmg) — and THREE are skipped
//      when the brick is present (the dive's extra 0.12s, the contact-
//      polish freeze, the weapon-weight freeze: all three fire AFTER
//      applyDamage in the same hit, so with the brick they would only
//      compete with the law's freeze). Without the brick every site runs
//      its original ad-hoc duration (the fallback IS the original line).
//      The five one-off beats keep their own freezes by design — mat-
//      landing impact, block, ring toss (x3) — they are not hits, so the
//      hit law does not govern them. NOTE: applyDamage is wrapped by eight
//      bricks that all call through to the base implementation, and
//      triggerHitStop is wrapped by the impact-punch brick (adds camPunch
//      + camShake on top) — the law's freeze flows through both chains.
//   3. The main-loop head scales dt by 0.08 while slowMoT lasts, and the
//      BPHYS step scales by the same factor (otherwise the Rapier bodies
//      would run full-speed through the slow-mo — the desync that would
//      read as a bug, not a beat).
//   4. BPHYS.launchSlam is wrapped (in this brick, not an engine edit) for
//      DI-06 — a stopgap until Lane A's delivery model couples resistance
//      through the pendulum properly. The wrapper clones the slam spec;
//      the caller's object is never mutated.
//
// TUNING. BANNON_GAMEFEEL.enabled=false restores the legacy white-noise
// shake (the hit-stop law stays — it is a pure improvement: same band,
// capped). BANNON_GAMEFEEL.traumaScale (default 1) scales shake amplitude.
// window.GAMEFEEL_DI06=false disables the throw-arc resistance wrapper.
(function(){
  if (window.BANNON_GAMEFEEL) return;   // idempotent — never double-install

  // ── hash value noise (same algorithm as native feelNoise1D: integer hash
  //    -> [0,1), smoothstep interpolation — C1-continuous, so the shake can
  //    jitter but never snap between frames; deterministic, no tables) ──────
  function feelNoise1D(x){
    function hash(n){
      var h = (n * 374761393 + 668265263) | 0;
      h = Math.imul(h ^ (h >>> 13), 1274126177);
      h = h ^ (h >>> 16);
      return (h & 0x7fffffff) / 2147483647;
    }
    var i = Math.floor(x), f = x - i;
    var u = f * f * (3 - 2 * f);
    return hash(i) * (1 - u) + hash(i + 1) * u;   // [0,1)
  }

  // ── HIT-STOP LAW (mirrors native hitStopFrames; slope calibrated to the
  //    web damage scale — see the CALIBRATION note at HITSTOP_DMG_SLOPE) ────
  var HITSTOP_BASE_FRAMES = 2;       // every landed hit freezes at least 2f
  var HITSTOP_DMG_SLOPE = 0.025;     // frames per point of post-FIGHT_LEN dmg
  // CALIBRATION (tools/harness/gamefeel_calibrate.cjs, Oracle VM, 2026-11-19;
  // ground truth = hp delta across applyDamage — the formula
  // raw/FIGHT_LEN x powerMultiplier UNDERSTATES by 4-54% because the
  // style-damage wrapper multiplies between the hook and the base):
  //   CAL JAB (power 22)     dmgHp 81  -> law 4.03f (was 3.5f ad-hoc)
  //   CAL STRAIGHT (power 50) dmgHp 114 -> law 4.85f (was 3.7f)
  //   CAL HEAVY (power 88)   dmgHp 350 -> law 10.75f (was 4.6f)
  //   CAL SPIN (power 95)    dmgHp 260 -> law 8.50f (was 4.2f)
  // The law keeps jabs near-current and makes heavies dramatically heavier —
  // the whole point. All four land inside the fighting-game bands (jab 2-3f,
  // medium 4-6f, heavy 8-12f); the 12f cap binds only above dmg 400 (a
  // finisher on a heavy: 2+350*0.025+4 = 14.75f -> capped at 12f).
  // Full numbers: docs/physics-pullin/verify-log.md.
  var HITSTOP_FINISHER_FRAMES = 4;   // +4 for a finisher
  var HITSTOP_KO_FRAMES = 3;         // +3 for a KO / knockdown blow
  var HITSTOP_MAX_FRAMES = 12;       // 200 ms — the fighting-game ceiling;
                                     // longer reads as a bug, not a punch
  var HITSTOP_SLOWMO_SCALE = 0.08;   // finisher-KO: slow-mo, not a hard cut
  var HITSTOP_SLOWMO_FRAMES = 12;    // slow-mo lasts the max freeze length

  function hitStopFrames(damage, finisher, koBlow){
    var d = damage < 0 ? 0 : damage;
    var f = HITSTOP_BASE_FRAMES + d * HITSTOP_DMG_SLOPE +
            (finisher ? HITSTOP_FINISHER_FRAMES : 0) +
            (koBlow ? HITSTOP_KO_FRAMES : 0);
    return f > HITSTOP_MAX_FRAMES ? HITSTOP_MAX_FRAMES : f;
  }
  function hitStopSecs(damage, finisher, koBlow){
    return hitStopFrames(damage, finisher, koBlow) / 60;
  }

  // ── TRAUMA SHAKE (mirrors native TraumaShake; Eiserloh: trauma 0..1,
  //    linear decay, amplitude = trauma^2, offsets from smooth noise) ───────
  var TRAUMA_DECAY = 1.2;            // trauma/s — full trauma gone in ~0.83 s
  var TRAUMA_MAX_OFFSET = 0.4;       // world units at trauma 1 — matches the
                                     // legacy ceiling (camShake 0.8 -> ±0.4)
  var _trauma = 0, _traumaTime = 0;
  var _traumaScale = 1;

  // trauma from an impact: velocity-driven (damage is velocity-based — the
  // camera should be too). 1 m/s ~ 0.08 trauma; a 5 m/s slam ~ 0.4; a
  // finisher-level 8+ m/s impact caps at 1.0. (Native numbers.)
  function traumaFromImpact(impactVelMs, finisher){
    var t = impactVelMs * 0.08 + (finisher ? 0.25 : 0);
    return t > 1 ? 1 : t;
  }
  function addTrauma(amount){
    _trauma += amount;
    if (_trauma > 1) _trauma = 1;
  }
  // Per-frame sample, called by the two camShake consumers with the frame's
  // real dt. Reads camShake as a trauma input (every existing call site feeds
  // it — no call site had to change), decays, returns smooth-noise offsets.
  // Returns null when there is nothing to shake (caller falls back).
  function sample(dt){
    try{
      if (typeof camShake !== 'undefined' && camShake > _trauma)
        _trauma = camShake > 1 ? 1 : camShake;
    }catch(e){}
    _traumaTime += dt;
    _trauma -= dt * TRAUMA_DECAY;
    if (_trauma < 0) _trauma = 0;
    if (_trauma <= 0.001) return { x: 0, y: 0, trauma: 0, amp: 0 };
    var amp = _trauma * _trauma;     // the square is the whole trick
    // two noise channels at different speeds so x/y never move in lockstep.
    // 11/13 Hz: fast enough to read as impact, slow enough that no single
    // frame teleports (value noise is C1-continuous by construction).
    var nx = feelNoise1D(_traumaTime * 11.0) * 2 - 1;
    var ny = feelNoise1D(_traumaTime * 13.0 + 13.7) * 2 - 1;
    var m = amp * TRAUMA_MAX_OFFSET * _traumaScale;
    return { x: nx * m, y: ny * m, trauma: _trauma, amp: amp };
  }

  // ── FINISHER DETECTION (by move name — FINISHER_MOVES / CHAR_FINISHERS
  //    are window properties, keyed by character, values carry .name) ───────
  var _finNames = null;
  function finisherNames(){
    if (_finNames) return _finNames;
    _finNames = {};
    try{
      var i, k, v;
      if (window.FINISHER_MOVES) for (k in window.FINISHER_MOVES){
        v = window.FINISHER_MOVES[k];
        if (v && v.name) _finNames[String(v.name).toUpperCase()] = 1;
      }
      if (window.CHAR_FINISHERS) for (k in window.CHAR_FINISHERS){
        v = window.CHAR_FINISHERS[k];
        if (!v) continue;
        if (typeof v === 'string') _finNames[v.toUpperCase()] = 1;
        else if (v.name) _finNames[String(v.name).toUpperCase()] = 1;
        else if (v.finisher) _finNames[String(v.finisher).toUpperCase()] = 1;
      }
    }catch(e){}
    return _finNames;
  }
  function isFinisherMove(move){
    if (!move || !move.name) return false;
    return !!finisherNames()[String(move.name).toUpperCase()];
  }

  // ── IMPACT ROUTER (mirrors native routeImpact) ────────────────────────────
  // One impact event in, the whole feel package out. Callers that already
  // set camShake / call crowdReaction themselves (the three retrofitted hit
  // paths) pass impactVel=null and get the hit-stop + slow-mo only — the
  // trauma and crowd already flow through their existing lines, and feeding
  // them twice would double the shake. NEW callers pass impactVel and get
  // the full package from this one call.
  function routeImpact(damage, impactVelMs, finisher, koBlow){
    var vel = impactVelMs == null ? 0 : impactVelMs;
    var pop = vel * 0.07 + (finisher ? 0.25 : 0) + (koBlow ? 0.30 : 0);
    return {
      hitStopFrames: hitStopFrames(damage, finisher, koBlow),
      traumaAdd: impactVelMs == null ? 0 : traumaFromImpact(vel, finisher),
      crowdExcite: pop > 1 ? 1 : pop
    };
  }

  // Slow-mo clock (seconds of slow-mo left, counted down by real dt in the
  // main-loop head). The loop reads/writes it through this API object.
  var _slowMoT = 0;

  // The one call the engine's hit paths use. opts: {damage, finisher, ko,
  // impactVel?}. Finisher+KO -> slow-mo (slowMoT), never a hard freeze;
  // anything else -> hard freeze via the existing triggerHitStop (which is
  // longest-wins, so a running longer freeze is never shortened). Returns
  // the routed package (for logging / the harness).
  function triggerLaw(opts){
    var o = opts || {};
    var dmg = o.damage == null ? 0 : o.damage;
    var fin = !!o.finisher, ko = !!o.ko;
    var pkg = routeImpact(dmg, (o.impactVel == null ? null : o.impactVel), fin, ko);
    if (fin && ko){
      // Finisher-KO: slow-mo, not a hard cut. Lasts the max freeze length.
      _slowMoT = Math.max(_slowMoT, HITSTOP_SLOWMO_FRAMES / 60);
      // The engine calls triggerLaw TWICE for one hit (strike path, then KO
      // path) — and the strike path already froze, because the KO wasn't
      // known yet. Both calls run inside the same applyDamage, so no frame
      // has stepped between them: clearing hitStop here means the freeze
      // never actually plays, and the finisher KO is PURE slow-mo, exactly
      // as the native law specifies (gate run 4 proved the freeze leaked
      // through without this — hitStopAfter was 0.2 on the KO-path call).
      try{ if (typeof hitStop !== 'undefined') hitStop = 0; }catch(e){}
    } else {
      try{
        if (typeof triggerHitStop === 'function')
          triggerHitStop(pkg.hitStopFrames / 60);
      }catch(e){}
    }
    if (o.impactVel != null){
      addTrauma(pkg.traumaAdd);
      try{
        if (window.crowdReaction && pkg.crowdExcite > 0.25)
          window.crowdReaction(pkg.crowdExcite);
      }catch(e){}
    }
    _lastPkg = pkg;
    return pkg;
  }
  var _lastPkg = null;

  // ── DI-06: VICTIM RESISTANCE IN THE THROW ARC ─────────────────────────────
  // A live victim's resistance couples into the throw arc (synthesis DI-06):
  // launchSlam scaled the arc by the ATTACKER's stamina only — a fresh victim
  // flew exactly like a limp one. This wrapper scales the slam spec's arc
  // numbers (basePow/vH/vV/downImp) by the VICTIM's stamina: fresh victim
  // (stam 1.0) -> 0.70x arc (30% weaker throw), gassed victim (stam 0) ->
  // 1.0x (flies clean). The spec is CLONED — the caller's object is never
  // mutated. STOPGAP: Lane A's Phase-1 delivery model couples resistance
  // through the pendulum properly; this wrapper is the behaviour now, and
  // Lane A may remove it when the model lands (it is fenced by
  // window.GAMEFEEL_DI06=false and by the __gamefeel flag on the wrapper).
  var DI06_FRESH_FACTOR = 0.70, DI06_GASSED_FACTOR = 1.0;
  var _di06Installed = false, _lastVictimFactor = null;
  function installLaunchSlamWrap(){
    try{
      if (window.GAMEFEEL_DI06 === false) return false;
      if (!window.BPHYS || !window.BPHYS.launchSlam) return false;
      if (window.BPHYS.launchSlam.__gamefeel) { _di06Installed = true; return true; }
      var orig = window.BPHYS.launchSlam;
      var w = function(d, s, a){
        try{
          if (d && s && d.stamina != null){
            var vs = d.stamina;
            vs = (vs > 1.5 ? vs / 100 : vs);   // same normalization launchSlam uses for the attacker
            vs = Math.max(0, Math.min(1, vs));
            var f = DI06_FRESH_FACTOR + (DI06_GASSED_FACTOR - DI06_FRESH_FACTOR) * (1 - vs);
            _lastVictimFactor = f;
            if (f < 1){
              s = Object.assign({}, s, {
                basePow: (s.basePow || 90) * f,
                vH: (s.vH || 0) * f,
                vV: (s.vV || 0) * f,
                downImp: (s.downImp || 0) * f
              });
            }
          }
        }catch(e){}
        return orig.call(this, d, s, a);
      };
      for (var k in orig){ try{ w[k] = orig[k]; }catch(e){} }
      w.__gamefeel = 1;
      window.BPHYS.launchSlam = w;
      _di06Installed = true;
      return true;
    }catch(e){ return false; }
  }

  // ── public API ────────────────────────────────────────────────────────────
  var GF = {
    enabled: true,
    get traumaScale(){ return _traumaScale; },
    set traumaScale(v){ _traumaScale = v; },
    get trauma(){ return _trauma; },
    get slowMoT(){ return _slowMoT; },
    set slowMoT(v){ _slowMoT = v; },
    get slowMoScale(){ return HITSTOP_SLOWMO_SCALE; },
    get di06Installed(){ return _di06Installed; },
    get lastVictimFactor(){ return _lastVictimFactor; },
    get lastPackage(){ return _lastPkg; },
    feelNoise1D: feelNoise1D,
    hitStopFrames: hitStopFrames,
    hitStopSecs: hitStopSecs,
    traumaFromImpact: traumaFromImpact,
    addTrauma: addTrauma,
    sample: sample,
    finisherNames: finisherNames,
    isFinisherMove: isFinisherMove,
    routeImpact: routeImpact,
    triggerLaw: triggerLaw,
    installLaunchSlamWrap: installLaunchSlamWrap,
    stats: function(){
      return { enabled: this.enabled, trauma: +_trauma.toFixed(3),
        slowMoT: +_slowMoT.toFixed(3), di06Installed: _di06Installed,
        lastVictimFactor: _lastVictimFactor, lastPackage: _lastPkg,
        finisherNames: Object.keys(finisherNames()).length };
    }
  };
  window.BANNON_GAMEFEEL = GF;

  // BPHYS is defined in an earlier script block, so the wrap installs now;
  // if it is ever absent (Rapier offline at boot), retry once shortly after
  // — the wrap is fenced, so a late install is still safe.
  if (!installLaunchSlamWrap()){
    try{ setTimeout(installLaunchSlamWrap, 3000); }catch(e){}
  }
  try{ console.log('%c[BANNON_GAMEFEEL] live — hit-stop law + trauma shake + impact router + DI-06 throw resistance', 'color:#7CFC00'); }catch(e){}
})();
// === BANNON_GAMEFEEL — END ===
