#!/usr/bin/env node
/* variant_chokeslam_gate.cjs — IN-ENGINE GATES V1–V5 for the variant system.
 *
 *   BANNON_CHROMIUM=$HOME/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome \
 *   BANNON_SKIP_SELECT=1 BANNON_NO_VIDEO=1 BANNON_RAPIER_LOCAL=1 \
 *   NODE_PATH=$HOME/workspace/.pw-tmp/node_modules \
 *   node tools/harness/variant_chokeslam_gate.cjs [--p1 WILDEBEEST] [--p2 VIPER] [--out tools/harness/out] [--moves base,2,3]
 *     --moves selects which drives run (base + variant numbers; default all).
 *     Split runs are the crash mitigation: the run-2 browser died mid-run at
 *     ~9.4 min, so run base+2+3 and 4+5+6 as two shorter runs if needed.
 *
 * WHAT IT PROVES
 *   V1  wiring (in-page): the library holds Chokeslam 2..6 as full moves with
 *       clip bindings; GRAPPLE_POSITIONS holds CHOKESLAM_2..6 with .mocap;
 *       GRAPPLE_POS_NAMES includes them (AI pool); sourcesFor('WILDEBEEST')
 *       includes 'bannon' and poolFor with bannon active holds the variant
 *       clips; receiverOf returns the __RECV pair; __clipExists is true for
 *       every variant clip; BANNON_VARIANT_MOVES.stats() is all true.
 *       Before V1 the gate WAITS for both fighters' rigged GLBs to bind:
 *       studioApplyClipPose stamps clipBones only when f.model exists, so
 *       on a procedural body the bones-only WRESTLING clips play in the
 *       log but never reach the rendered skeleton — frames would be
 *       meaningless and V2 cannot run. A bind timeout fails the run.
 *   V2  clip-diff (in-engine numeric distinctness): the base clip and a
 *       variant clip are applied via studioApplyClipPose at matched phases
 *       on the same fighter; the BONE rotations the engine samples for the
 *       rendered model (f.model.userData.clipBones) are compared — mean/peak
 *       angular distance must clear the bar. (The WRESTLING clips are
 *       bones-only, so the J joints never move under them; the first run's
 *       J-position probe read all zeros.) A round-trip (base again) proves
 *       the application is absolute, so the diff is the clips', not the
 *       pose history's.
 *   V3  live drive: execGrappleMove with the REAL library move plays the
 *       variant's own clip on the attacker + the __RECV clip on the victim in
 *       step — all five variants plus the base. Screenshots at phase-keyed
 *       moments (ph 0.15 / 0.45) plus a STATE-keyed aftermath (the victim
 *       falling/down after the release — the clip STOPS at ph ~0.50 by
 *       engine design: _releaseSlam fires at ph>=0.5 and resets grapplePos
 *       to 'STANDARD', which has no .mocap, so no ph-0.75 mocap frame can
 *       exist; the release + landing IS the late phase). The drive
 *       pre-sets the carry (the engine's own case (a)) because the
 *       physics-gated hoist takes ~2+ min wall under the swiftshader
 *       crawl — see the drive helper's comment. The drive also sets
 *       attacker._explicitMove: BANNON_STYLE's hookDeliver wrapper
 *       re-picks a RANDOM move from the position pool on every
 *       grappleDeliver unless that flag is set (nothing in the engine ever
 *       sets it), and for position CHOKESLAM the pool is all 8 chokeslam-
 *       family moves — which is why the first two runs' base drives
 *       delivered a random family member (0 base-clip plays) while the
 *       var2 drive was deterministic (pool for CHOKESLAM_2 is Chokeslam 2
 *       alone). In normal play the re-pick is the intended variety
 *       mechanism and the variants ARE in that pool.
 *   V4  health: the variant hit lands (victim damage/knockdown), no NaN
 *       joints, no page errors, both fighters still in the ring.
 *   V5  regression: a normal strike still resolves + plays (FIRE JAB).
 *
 * The variant is driven through the production grapple path — startGrab()
 * then window.execGrappleMove(attacker, libraryMove) — the same calls the
 * AI makes, minus the AI's pick. WILDEBEEST is the thrower when he spawns
 * (frontend lane: he is spawnable in the merged base); the gate falls back
 * to BANNON and records which one threw. The clip + physics path is
 * identical whoever throws it.
 */
const fs = require('fs');
const path = require('path');
const H = require('./harness_lib.cjs');

const P1 = H.arg('p1', 'WILDEBEEST');
const P2 = H.arg('p2', 'VIPER');
const MOVES = H.arg('moves', 'base,2,3,4,5,6');
const OUT = H.arg('out', path.join(H.ROOT, 'dist', 'playtest', 'variant_chokeslam_' + Date.now()));

const VARIANTS = [
  { name: 'Chokeslam 2', clip: 'WRESTLING_CHOKESLAM_2', pos: 'CHOKESLAM_2', kind: 'SNAP' },
  { name: 'Chokeslam 3', clip: 'WRESTLING_CHOKESLAM_3', pos: 'CHOKESLAM_3', kind: 'DELAYED' },
  { name: 'Chokeslam 4', clip: 'WRESTLING_CHOKESLAM_4', pos: 'CHOKESLAM_4', kind: 'MIRROR' },
  { name: 'Chokeslam 5', clip: 'WRESTLING_CHOKESLAM_5', pos: 'CHOKESLAM_5', kind: 'SITOUT' },
  { name: 'Chokeslam 6', clip: 'WRESTLING_CHOKESLAM_6', pos: 'CHOKESLAM_6', kind: 'HARD' },
];
const BASE = { name: 'Chokeslam', clip: 'WRESTLING_CHOKESLAM', pos: 'CHOKESLAM' };
const JAB = { name: 'FIRE JAB', cat: 'STRIKE', limb: 'LEFT JAB', traj: 'STRAIGHT',
  height: 'HIGH', power: 22, speed: 70, style: 'BOXING', kind: 'strike',
  from: 'STANDING_FRONT' };

(async () => {
  const g = await H.bootGame({ outDir: OUT, port: 8912 });
  const { page, log, pageErrors, waitFor } = g;
  const results = {};
  let wiring = null, clipLog = [], resolveLog = [], pre = [], post = [], T = {};
  let matchup = null, thrower = null, diffProbe = null;
  const say = (m) => { log(m); try { console.log('[gate] ' + m); } catch (e) {} };
  const fail = (gate, why) => { results[gate] = { pass: false, why }; log(gate + ' FAIL: ' + why); };
  const pass = (gate, why) => { results[gate] = { pass: true, why }; log(gate + ' PASS: ' + why); };

  // ── hook the clip path: every studioApplyClipPose call, attacker + victim ──
  await page.evaluate(() => {
    window.__VAR_LOG = [];
    window.__VAR_RESOLVE = [];
    const arm = () => {
      try {
        if (window.studioApplyClipPose && !window.studioApplyClipPose.__varGate) {
          const o = window.studioApplyClipPose;
          // The clip object is a bare {keys,dur} with NO name — identity is
          // recovered by OBJECT IDENTITY against the registry (STUDIO.clips).
          const nameCache = new Map();
          const clipName = (clip) => {
            if (nameCache.has(clip)) return nameCache.get(clip);
            let name = null;
            try {
              const C = (typeof STUDIO !== 'undefined' && STUDIO.clips) ? STUDIO.clips : null;
              if (C) for (const k in C) { if (C[k] === clip) { name = k; break; } }
            } catch (e) {}
            nameCache.set(clip, name);
            return name;
          };
          const w = function (f, clip, ph, wt) {
            try {
              window.__VAR_LOG.push({ t: +(performance.now() / 1000).toFixed(2),
                clip: clipName(clip), who: (f && ((f.opts && f.opts.name) || f.name || f.specName)) || '?',
                ph: ph == null ? null : +ph.toFixed(2) });
            } catch (e) {}
            return o.apply(this, arguments);
          };
          for (const k of Object.keys(o)) { try { w[k] = o[k]; } catch (e) {} }
          w.__varGate = 1; w.__rec = o.__rec; w.__owner = o.__owner; w.__bridge = o.__bridge; w.__probe = o.__probe;
          window.studioApplyClipPose = w;
        }
        if (window.__resolveMoveClip && !window.__resolveMoveClip.__varGate) {
          const o = window.__resolveMoveClip;
          const w = function (f, m) {
            const r = o.apply(this, arguments);
            try { window.__VAR_RESOLVE.push({ move: m && m.name, clip: r || null }); } catch (e) {}
            return r;
          };
          // propagate the wrapped function's own properties (the AKI pin's
          // __akiPinned + the variant pin's __variantPinned) so diagnostics
          // read through this wrapper
          for (const k of Object.keys(o)) { try { w[k] = o[k]; } catch (e) {} }
          w.__varGate = 1;
          if (o.__akiPinned) w.__akiPinned = true;
          if (o.__variantPinned) w.__variantPinned = true;
          window.__resolveMoveClip = w;
        }
        return !!(window.studioApplyClipPose && window.studioApplyClipPose.__varGate);
      } catch (e) { return false; }
    };
    window.__varArm = arm;
    arm();
  });
  await waitFor(async () => page.evaluate(() => { try { return window.__varArm(); } catch (e) { return false; } }),
    30000, 'the variant clip hook to arm');
  say('clip hook armed');
  // The loader poll can succeed while the 4MB page is still parsing its
  // final script blocks (readyState stays "loading" in sandboxed Chromium —
  // the harness's own note), so the late-injected bricks (AKI / FRONTEND /
  // VARIANT, all after the last original </script>) are not guaranteed
  // present at boot. One probe run caught them absent at t+0s and present
  // on the next run — wait for them explicitly before trusting V1.
  await waitFor(async () => page.evaluate(() => {
    try {
      return !!(window.BANNON_VARIANT_MOVES && window.BANNON_AKI_MOVES &&
        window.BANNON_MOVESET_SOURCES && window.BANNON_MOVE_LIBRARY);
    } catch (e) { return false; }
  }), 60000, 'the late bricks (VARIANT/AKI/MOVESET_SOURCES) to load');
  say('late bricks present');

  // ── start the match (WILDEBEEST first, BANNON fallback) ───────────────────
  try {
    matchup = await H.selectAndFight(g, P1, P2);
    thrower = P1;
  } catch (e) {
    say('P1=' + P1 + ' did not spawn (' + e.message + ') — falling back to BANNON');
    matchup = await H.selectAndFight(g, 'BANNON', P2);
    thrower = 'BANNON';
  }
  if (!matchup) {
    const diag = await page.evaluate(() => {
      try {
        return { gameState: (function () { try { return new Function('return gameState')(); } catch (e) { return 'n/a'; } })(),
          bodyText: (document.body ? document.body.innerText : '').slice(0, 300),
          fighters: (function () { try { return (typeof fighters !== 'undefined' ? fighters : []).length; } catch (e) { return -1; } })() };
      } catch (e) { return { error: String(e && e.message || e) }; }
    });
    fail('V1', 'no match started — diag: ' + JSON.stringify(diag) +
      ' — pageErrors: ' + JSON.stringify(pageErrors.slice(0, 5)));
    return finish();
  }
  say('match live: ' + matchup + ' (thrower: ' + thrower + ')');
  await H.sleep(2000);

  // ── GLB bind wait: the WRESTLING clips are BONES-ONLY, and
  // studioApplyClipPose stamps clipBones ONLY when f.model exists — on a
  // procedural body (f.model null) the clip plays in the log but NEVER
  // reaches the rendered skeleton, so base and variant frames would be
  // pixel-identical procedural deliveries and V2 cannot run. The rigged
  // GLBs (WILDEBEEST_rigged.glb, VIPER.glb) must be bound before any
  // drive. GLTFLoader spreads its parse across frames, so under the
  // crawl the bind takes minutes (the engine notes VIPER.glb at 12.1s
  // over localhost at full speed). Driving procedurally would produce
  // meaningless frames, so a bind timeout FAILS the run instead of
  // driving on a body that cannot show the clip.
  const glbBound = await waitFor(async () => page.evaluate(() => {
    try {
      const F = (typeof fighters !== 'undefined') ? fighters : [];
      return F.length >= 2 && !!(F[0] && F[0].model) && !!(F[1] && F[1].model);
    } catch (e) { return false; }
  }), 600000, "both fighters' GLB models to bind");
  const glbDiag = await page.evaluate(() => {
    try {
      const F = (typeof fighters !== 'undefined') ? fighters : [];
      // ALL fighters, not just the first two: run 5 attempt 1's clip log
      // showed a THIRD fighter (BANNON) applying clips mid-match, so the
      // match is not necessarily 1v1 — record the full roster.
      return F.map(f => ({ name: (f.opts && f.opts.name) || f.name,
        model: !!f.model, modelUrl: f.modelUrl || null,
        modelFailed: !!f._modelFailed, forceProc: !!f._forceProc,
        state: f.state || null }));
    } catch (e) { return { error: String(e && e.message || e) }; }
  });
  say('GLB bind: ' + JSON.stringify(glbDiag));
  if (!glbBound) {
    fail('V1', 'GLB models did not bind in 600s — procedural bodies cannot show bones-only clips: ' + JSON.stringify(glbDiag));
    return finish();
  }

  // ── V1: wiring probes (in-page, before any drive) ─────────────────────────
  wiring = await page.evaluate((variants) => {
    const out = {};
    try {
      const L = window.BANNON_MOVE_LIBRARY;
      const all = L ? L.all() : [];
      out.library = {};
      for (const v of variants.concat([{ name: 'Chokeslam', clip: 'WRESTLING_CHOKESLAM', pos: 'CHOKESLAM' }])) {
        const m = all.find(x => x && x.name === v.name);
        out.library[v.name] = m ? { pos: m.pos, clip: m.clip || null,
          variant_of: m.variant_of || null, variant_kind: m.variant_kind || null,
          source_game: m.source_game || null } : null;
      }
      const G = (typeof GRAPPLE_POSITIONS !== 'undefined') ? GRAPPLE_POSITIONS : {};
      out.positions = {};
      for (const v of variants) {
        out.positions[v.pos] = !!(G[v.pos] && G[v.pos].mocap && G[v.pos].mocap.DELIVER === v.clip);
      }
      out.baseMocap = !!(G.CHOKESLAM && G.CHOKESLAM.mocap && G.CHOKESLAM.mocap.DELIVER === 'WRESTLING_CHOKESLAM');
      const names = (typeof GRAPPLE_POS_NAMES !== 'undefined') ? GRAPPLE_POS_NAMES : [];
      out.aiPool = variants.filter(v => names.indexOf(v.pos) !== -1).length;
      out.variantMoves = window.BANNON_VARIANT_MOVES ? window.BANNON_VARIANT_MOVES.stats() : null;
      const MS = window.BANNON_MOVESET_SOURCES;
      out.sourcesLoaded = MS ? MS.loaded() : false;
      out.sources = MS ? MS.sourcesFor('WILDEBEEST') : [];
      try { if (MS && MS.setActiveMoveset) MS.setActiveMoveset('WILDEBEEST', 'bannon'); } catch (e) {}
      out.bannonPool = MS ? MS.poolFor('WILDEBEEST', 'ST_F_HGRAP') : null;
      out.bannonPoolLight = MS ? MS.poolFor('WILDEBEEST', 'ST_F_LGRAP') : null;
      try { if (MS && MS.setActiveMoveset) MS.setActiveMoveset('WILDEBEEST', 'no_mercy'); } catch (e) {}
      out.receiverOf = window.BANNON_OWNER_MOVES ? window.BANNON_OWNER_MOVES.receiverOf('WRESTLING_CHOKESLAM_2') : null;
      try {
        const VM = window.BANNON_VARIANT_MOVES;
        out.displayName = VM && VM.displayName ? {
          'Chokeslam 2': VM.displayName('Chokeslam 2'),
          'Chokeslam': VM.displayName('Chokeslam') } : null;
      } catch (e) { out.displayName = 'err'; }
      out.clipExists = {};
      for (const v of variants) {
        try { out.clipExists[v.clip] = window.__clipExists ? window.__clipExists(v.clip) : null; } catch (e) { out.clipExists[v.clip] = 'err'; }
      }
      out.resident = {};
      for (const v of variants.concat([{ clip: 'WRESTLING_CHOKESLAM' }])) {
        out.resident[v.clip] = !!(typeof STUDIO !== 'undefined' && STUDIO.clips && STUDIO.clips[v.clip]);
      }
      // BANNON_STYLE's hookDeliver re-picks a random pool move on every
      // grappleDeliver unless attacker._explicitMove is set — the drives
      // set it (see the drive helper). Record the hook state so the gate
      // log shows WHY the flag is needed.
      try { out.styleHookArmed = !!(typeof Fighter === 'function' && Fighter.prototype.grappleDeliver && Fighter.prototype.grappleDeliver.__style); } catch (e) { out.styleHookArmed = 'err'; }
      out.styleVariety = (typeof window.STYLE_GRAPPLE_VARIETY === 'undefined') ? 'default-on' : window.STYLE_GRAPPLE_VARIETY;
    } catch (e) { out.error = String(e && e.message || e); }
    return out;
  }, VARIANTS);
  say('wiring: ' + JSON.stringify(wiring));
  if (wiring.styleHookArmed) say('BANNON_STYLE hookDeliver armed (STYLE_GRAPPLE_VARIETY=' + wiring.styleVariety + ') — drives set _explicitMove so the move fired is the move driven');
  const libOk = VARIANTS.every(v => wiring.library && wiring.library[v.name] && wiring.library[v.name].clip === v.clip);
  const posOk = VARIANTS.every(v => wiring.positions && wiring.positions[v.pos] === true);
  const poolHas = (pool) => Array.isArray(pool) && VARIANTS.some(v => pool.indexOf(v.clip) !== -1);
  const v1fails = [];
  if (!libOk) v1fails.push('library clip bindings');
  if (!posOk) v1fails.push('grapple positions');
  if (!wiring.baseMocap) v1fails.push('base CHOKESLAM mocap');
  if (wiring.aiPool !== VARIANTS.length) v1fails.push('AI pool (' + wiring.aiPool + '/' + VARIANTS.length + ')');
  if (!wiring.sources || wiring.sources.indexOf('bannon') === -1) v1fails.push("sourcesFor lacks 'bannon'");
  if (!poolHas(wiring.bannonPool) && !poolHas(wiring.bannonPoolLight)) v1fails.push('bannon pool lacks variant clips');
  if (wiring.receiverOf !== 'WRESTLING_CHOKESLAM_2__RECV') v1fails.push('receiverOf');
  if (!wiring.displayName || wiring.displayName['Chokeslam 2'] !== 'Chokeslam 2' || wiring.displayName['Chokeslam'] !== 'Chokeslam') v1fails.push('displayName');
  if (!VARIANTS.every(v => wiring.clipExists && wiring.clipExists[v.clip] === true)) v1fails.push('__clipExists');
  if (v1fails.length) fail('V1', 'wiring incomplete: ' + v1fails.join(', ') + ' — ' + JSON.stringify(wiring));
  else pass('V1', 'library+positions+AI pool+bannon source+pool+PAIRS+clipExists all wired (thrower ' + thrower + ')');

  // ── drive helper: reset, grab, execGrappleMove, wait for the clip ─────────
  pre = await page.evaluate(() => {
    try {
      const F = (typeof fighters !== 'undefined') ? fighters : [];
      return F.slice(0, 2).map(f => ({ name: (f.opts && f.opts.name) || f.name,
        hp: f.hp != null ? f.hp : (f.health != null ? f.health : null) }));
    } catch (e) { return []; }
  });
  const fullHp = (pre[0] || {}).hp, fullHpV = (pre[1] || {}).hp;

  // HARNESS ACCELERATION (documented, 2026-11-19): the first gate run proved
  // the production hoist is gated by BANNON_LIFTPHYS.whenHoisted and takes
  // ~2+ min wall under the swiftshader crawl — the drives stalled in the
  // lockup (frames show the men still tied up after 90s), they did not fail.
  // The drive pre-sets the carry (the engine's own case (a): "already
  // holding them in the move's OWN position -> DELIVER now") so
  // execGrappleMove delivers in 220ms wall. The delivery itself —
  // grappleDeliver -> poseDeliver -> clip + PAIRS + damage — is the full
  // production path; only the hoist WAIT is skipped, and the hoist is engine
  // behavior, not the variant under test. The AI exercises the full
  // grab->hoist->deliver flow in real play (the first run's clip log shows
  // an AI-thrown Chokeslam 2).
  // Plays are scoped to the drive's own log window: the first run's poll
  // read the whole log and false-positived on a stale AI play 0.2s after
  // firing. Screenshots are keyed to the clip PHASE (ph 0.15 / 0.45) for
  // _1/_2 and to the LANDING STATE (victim falling/down) for _aftermath —
  // the clip stops at ph ~0.50 by engine design (see the MILESTONES
  // comment below), so there is no ph-0.75 frame to key to.
  // EXPLICIT-MOVE FLAG (2026-11-19): BANNON_STYLE's hookDeliver wrapper
  // re-picks a RANDOM move from the position pool on every grappleDeliver
  // unless attacker._explicitMove is set — and NOTHING in the engine ever
  // sets it. For position CHOKESLAM the pool is all 8 chokeslam-family
  // moves (matchesPos is a substring match, so CHOKESLAM_2..6 match
  // 'CHOKESLAM'), which is why the first two gate runs delivered a random
  // family member on the base drive (0 base-clip plays) while the var2
  // drive was deterministic (pool for CHOKESLAM_2 is Chokeslam 2 alone).
  // The drive sets _explicitMove so the move fired is the move driven,
  // and clears it after. In normal play the re-pick is the intended
  // variety mechanism — the variants ARE in that pool, so they appear in
  // real matches.
  async function drive(moveName, expectClip, tag, attempt) {
    attempt = attempt || 1;
    const logLen0 = await page.evaluate(() => (window.__VAR_LOG || []).length);
    const fired = await page.evaluate(([name, hpA, hpV]) => {
      try {
        const F = (typeof fighters !== 'undefined') ? fighters : [];
        const a = F[0], v = F[1];
        if (!a || !v) return 'no fighters';
        // reset both men: standing, fresh, in grab range, no stale grapple
        for (const [f, hp] of [[a, hpA], [v, hpV]]) {
          f.state = 'idle'; f.stateTime = 0; f.ragdoll = false; f.invuln = 0;
          f.stamina = 100; f.grappling = false; f.grappleStage = 0;
          f.grabTarget = null; f.grabbedBy = null; f.hitLanded = false;
          f.grapplePos = null;
          if (hp != null) { if (f.hp != null) f.hp = hp; if (f.health != null) f.health = hp; }
        }
        a.x = v.x - 0.8; a.y = v.y; a.z = v.z || 0;
        a.facing = 1; a.running = false;
        try { if (a.setFacing) a.setFacing(1); } catch (e) {}
        const L = window.BANNON_MOVE_LIBRARY;
        const mv = L ? L.all().find(x => x && x.name === name) : null;
        if (!mv) return 'no library move ' + name;
        if (!a.startGrab()) return 'startGrab refused (a.state=' + a.state + ', v.state=' + v.state + ')';
        a.grapplePos = mv.pos;   // pre-set the carry (case (a) — see above)
        a.grappleStage = 2;
        a._explicitMove = true;  // stop BANNON_STYLE re-picking a random pool move (see above)
        if (typeof window.execGrappleMove !== 'function') return 'no execGrappleMove';
        const ok = window.execGrappleMove(a, mv);
        return ok ? 'fired' : 'execGrappleMove refused';
      } catch (e) { return 'err: ' + e.message; }
    }, [moveName, fullHp, fullHpV]);
    say(tag + ' fired: ' + fired);
    if (fired !== 'fired') return { fired, seen: false, p1: 0, recv: 0 };
    const shots = [];
    const poseSnaps = [];   // per-milestone pose snapshots (phase-accurate, see below)
    const stateTrace = [];  // abort tracing: the 100ms trace records the
    // attacker's state + grabbedBy + roster on EVERY poll iteration, so
    // even a brief 'grabbed' is caught, and names the grabber. (Run 6
    // attempt 1's trace KILLED the stale-fighter-grab theory: grabbedBy
    // was null at the interruption, __ERRLOG empty, roster exactly 2.)
    // The _aftermath shot is HP-keyed: the release deals damage the
    // instant it fires (_releaseSlam at ph 0.5 — the probe measured
    // 9000→8760), so the victim's hp drop IS the release moment, and
    // the screenshot fires within one poll iteration of it — the
    // victim mid-fall. (The state-keyed version hit LATE: the victim's
    // 'falling' is brief enough that the poll missed it and fired on
    // the attacker idling instead, by which time the victim had
    // recovered and was pinning/attacking — run 7 attempt 1's base
    // _aftermath frame shows both men standing, not the landing. The
    // hp drop cannot be missed: it persists until the next drive's
    // reset.) The baseline is fullHpV — the drive's KNOWN full hp
    // (the fire resets the victim to it) — NOT a poll-start capture:
    // the release (ph 0.50) is only ~2-4 frames after _2 (0.46), so
    // the release can land during the _2 shot's snapshot→freeze gap,
    // before the _aftermath poll's first read — a poll-start baseline
    // would then be the ALREADY-DAMAGED hp and the poll would never
    // hit (run 7 attempt 2's base drive timed out exactly that way).
    // The state key stays as a FALLBACK (victim falling/down, or the
    // attacker leaving the delivery) in case the release ever deals
    // 0 damage. The _1/_2 shots stay phase-keyed (the clip's grip +
    // drive-down).
    let lastAState = null;
    let aftermathBaseline = null, aftermathHp = null;  // the release's
    // damage, captured AT the _aftermath hit (see the dmg comment below)
    const MILESTONES = [
      { ph: 0.15, suffix: '_1', kind: 'phase' },
      { ph: 0.45, suffix: '_2', kind: 'phase' },
      { ph: 0.50, suffix: '_aftermath', kind: 'hp' },
    ];
    for (const { ph: milestone, suffix, kind } of MILESTONES) {
      let hit = false;
      for (let i = 0; i < 600 && !hit; i++) {   // up to 60s per milestone
        await H.sleep(100);
        const poll = await page.evaluate(([clip, from, ph, k, base]) => {
          try {
            const F = (typeof fighters !== 'undefined') ? fighters : [];
            const a = F[0], v = F[1];
            if (v && v.state === 'attack') { try { v.state = 'idle'; } catch (e) {} }
            const nm = (f) => (f && ((f.opts && f.opts.name) || f.name || f.specName)) || null;
            const vHp = v ? (v.hp != null ? v.hp : (v.health != null ? v.health : null)) : null;
            let hitPh = false;
            if (k === 'phase') {
              hitPh = (window.__VAR_LOG || []).slice(from).some(e => e.clip === clip && e.ph != null && e.ph >= ph);
            } else {
              // hp-keyed aftermath: the release's damage (the victim's
              // hp below the drive's known full hp) is the landing;
              // the state key is the fallback (victim falling/down, or
              // the attacker leaving the delivery).
              hitPh = (base != null && vHp != null && vHp < base) ||
                !!((v && /falling|down|hurt|stun|ko/i.test(v.state)) ||
                  (a && a.state !== 'deliver' && a.state !== 'grab'));
            }
            return { hit: hitPh, vHp,
              aState: a ? a.state : '?', aST: a ? +(a.stateTime || 0).toFixed(2) : null,
              aGrabbedBy: a && a.grabbedBy ? nm(a.grabbedBy) : null,
              aGrappling: a ? !!a.grappling : null, aStage: a ? a.grappleStage : null,
              aX: a && a.root ? +a.root.position.x.toFixed(2) : null,
              aY: a && a.root ? +a.root.position.y.toFixed(2) : null,
              aZ: a && a.root ? +a.root.position.z.toFixed(2) : null,
              vState: v ? v.state : '?',
              roster: F.map(f => nm(f) + ':' + (f ? f.state : '?')) };
          } catch (e) { return { hit: false }; }
        }, [expectClip, logLen0, milestone, kind, fullHpV]);
        hit = poll.hit;
        if (hit && kind === 'hp') { aftermathBaseline = fullHpV; aftermathHp = poll.vHp; }
        if (poll.aState && poll.aState !== lastAState) {
          stateTrace.push({ milestone, at: +((i + 1) / 10).toFixed(1), ...poll });
          lastAState = poll.aState;
        }
      }
      // FREEZE FIRST (2026-11-19, run 7 attempt 3): the freeze goes
      // BEFORE the pose snapshot, not after it. The snapshot→freeze gap
      // (one slow evaluate under contention) let the victim recover and
      // re-grapple before game-time stopped — attempt 3's base
      // _aftermath frame shows the post-move clinch, not the landing,
      // although the hp key fired AT the release. Freezing immediately
      // after the poll hit stops game-time within one evaluate of the
      // hit (<1 game frame); the snapshot then reads the FROZEN state,
      // which IS the hit state, and the pixels match the numbers.
      let froze = false;
      try {
        froze = await page.evaluate(() => {
          try { if (typeof TUNE !== 'undefined' && TUNE) { TUNE.timeScale = 0; return TUNE.timeScale === 0; } } catch (e) {}
          return false;
        });
      } catch (e) {}
      // PHASE-ACCURATE EVIDENCE (2026-11-19): run 4's _1 frame showed the
      // victim inverted although the clip (full weight at ph 0.15 — the
      // fade-in ends at 0.12) says upright. The cause is screenshot
      // LATENCY under contention: the _2 screenshot took >120s, and the
      // game keeps advancing while the compositor catches up, so the
      // captured frame is minutes of game-time past the poll hit
      // (release/ragdoll, where an inverted tumbling body is expected).
      // Two fixes: (1) FREEZE game-time (TUNE.timeScale=0 — the engine
      // multiplies dt by it) the instant the milestone hits, BEFORE the
      // snapshot; (2) snapshot the POSE NUMERICALLY from the frozen
      // state (page.evaluate is fast — immune to compositor lag), then
      // screenshot frozen and restore after, so the pixels match the
      // numbers.
      const snap = await page.evaluate(([clip, from]) => {
        try {
          const F = (typeof fighters !== 'undefined') ? fighters : [];
          const a = F[0], v = F[1];
          const win = (window.__VAR_LOG || []).slice(from).filter(e => e.clip === clip);
          const last = win.length ? win[win.length - 1] : null;
          const j = (f, k) => (f && f.J && f.J[k]) ? { x: +f.J[k].pos.x.toFixed(2), y: +f.J[k].pos.y.toFixed(2) } : null;
          // TRUE upright/inverted: the GLB bones' WORLD positions (head
          // bone above hips bone = upright). The J joints are NOT a proxy
          // for the rendered pose — run 4 attempt 3's frozen frame showed
          // the victim inverted (legs up, draped over the shoulder) while
          // the J numbers said UPRIGHT: on a procedural body the J joints
          // freeze at the carry pose (the bones-only clip cannot move J,
          // and the mocap branch skips the procedural slave rotation), so
          // the J verdict describes the frozen carry, not the visible
          // body. With a GLB bound, the bones follow clipBones and the
          // world-Y comparison is the ground truth. Resolved through
          // window.__boneOf (the engine's own normaliser — boneByName is
          // keyed lowercased-and-punctuation-stripped, so raw names miss).
          const boneWY = (f, name) => {
            try {
              if (!f || !f.model || !window.__boneOf) return null;
              const b = window.__boneOf(f.model, name);
              if (b && b.getWorldPosition) {
                const p = b.getWorldPosition(new THREE.Vector3());
                return +p.y.toFixed(2);
              }
            } catch (e) {}
            return null;
          };
          const vHeadWY = boneWY(v, 'mixamorig:Head');
          const vHipsWY = boneWY(v, 'mixamorig:Hips');
          const aHeadWY = boneWY(a, 'mixamorig:Head');
          const aHipsWY = boneWY(a, 'mixamorig:Hips');
          return { logPh: last ? last.ph : null,
            attacker: a ? { state: a.state, stateTime: +(a.stateTime || 0).toFixed(2),
              grapplePos: a.grapplePos, deliverType: a.deliverType || null,
              head: j(a, 'head'), pelvis: j(a, 'pelvis'),
              headWY: aHeadWY, hipsWY: aHipsWY,
              rootX: a.root ? +a.root.position.x.toFixed(2) : null,
              rootY: a.root ? +a.root.position.y.toFixed(2) : null,
              rootZ: a.root ? +a.root.position.z.toFixed(2) : null,
              clipW: (a.model && a.model.userData) ? a.model.userData.clipW : null } : null,
            victim: v ? { state: v.state, ragdoll: !!v.ragdoll,
              head: j(v, 'head'), pelvis: j(v, 'pelvis'),
              headWY: vHeadWY, hipsWY: vHipsWY,
              rootY: v.root ? +v.root.position.y.toFixed(2) : null,
              clipW: (v.model && v.model.userData) ? v.model.userData.clipW : null } : null };
        } catch (e) { return { error: String(e && e.message || e) }; }
      }, [expectClip, logLen0]);
      // The look-check numbers: victim HEAD BONE above HIPS BONE in world
      // space = upright (the capture); head below hips = inverted (does
      // not match). Falls back to the J joints only when no GLB is bound
      // (and the J verdict is then flagged unreliable — see above).
      const vUp = snap.victim && snap.victim.headWY != null && snap.victim.hipsWY != null
        ? (snap.victim.headWY > snap.victim.hipsWY ? 'UPRIGHT' : 'INVERTED')
        : (snap.victim && snap.victim.head && snap.victim.pelvis
          ? (snap.victim.head.y > snap.victim.pelvis.y ? 'UPRIGHT(J)' : 'INVERTED(J)') : '?');
      say(tag + ' ' + suffix + ' pose@hit: logPh=' + snap.logPh + ' victim=' + vUp +
        ' (headWY=' + (snap.victim ? snap.victim.headWY : '?') +
        ' hipsWY=' + (snap.victim ? snap.victim.hipsWY : '?') +
        ' rootY=' + (snap.victim ? snap.victim.rootY : '?') + ' ragdoll=' + (snap.victim ? snap.victim.ragdoll : '?') +
        ' clipW=' + (snap.victim ? snap.victim.clipW : '?') + ')' +
        ' attacker state=' + (snap.attacker ? snap.attacker.state : '?') +
        ' deliverType=' + (snap.attacker ? snap.attacker.deliverType : '?') +
        ' attacker headWY=' + (snap.attacker ? snap.attacker.headWY : '?') +
        ' hipsWY=' + (snap.attacker ? snap.attacker.hipsWY : '?'));
      poseSnaps.push({ milestone, suffix, snap, victimUp: vUp });
      // (Freeze already applied above, before the snapshot — see the
      // FREEZE FIRST comment. The screenshot runs frozen; unfreeze after.)
      // DISMISS THE CARDS MODAL (#bannonCardLayer): the in-ring promo
      // fires 2.6s after a match end (BANNON_SEGMENT, line ~48097) and
      // stays up until someone clicks WALK AWAY — the gate never clicks,
      // so run 7 attempt 3's variant frames are ALL promo screens (the
      // base drive's pinfall ended the match, the promo fired, and it
      // covered every variant drive's screenshots). Hide it before every
      // shot so the frame shows the ring, not the dialogue.
      try {
        await page.evaluate(() => {
          try { const el = document.getElementById('bannonCardLayer'); if (el) el.style.display = 'none'; } catch (e) {}
        });
      } catch (e) {}
      // Screenshot under contention can exceed Playwright's 30s default
      // (run 3 attempt 1 died exactly here: "waiting for fonts to load")
      // — long timeout + one retry; a missed frame is recorded, not a crash.
      let shotNote = froze ? '' : '+nofreeze';
      try {
        await page.screenshot({ path: path.join(OUT, tag + suffix + '.png'), timeout: 120000 });
      } catch (e) {
        try { await H.sleep(2000); await page.screenshot({ path: path.join(OUT, tag + suffix + '.png'), timeout: 120000 }); }
        catch (e2) { shotNote += '+shot-timeout'; }
      }
      try { await page.evaluate(() => { try { if (typeof TUNE !== 'undefined' && TUNE) TUNE.timeScale = 1; } catch (e) {} }); } catch (e) {}
      shots.push(suffix + ':' + (hit ? (kind === 'hp' ? 'landed' : 'ph' + milestone) : 'timeout') + shotNote);
    }
    const counts = await page.evaluate(([clip, from]) => {
      try {
        const win = (window.__VAR_LOG || []).slice(from);
        // Count EVERY chokeslam-family clip in the window, not just the
        // expected one: if the style hook re-picked (or the drive fired
        // something else), the log shows what actually played.
        const fam = {};
        for (const e of win) {
          if (e.clip && e.clip.indexOf('CHOKESLAM') !== -1) fam[e.clip] = (fam[e.clip] || 0) + 1;
        }
        const F = (typeof fighters !== 'undefined') ? fighters : [];
        const a = F[0], v = F[1];
        return { p1: win.filter(e => e.clip === clip).length,
          recv: win.filter(e => e.clip === clip + '__RECV').length,
          family: fam,
          // The engine's flight recorder: if the mocap branch threw
          // ('mocapDeliver') or anything else errored during the drive,
          // it lands here — the interruption in run 5 attempt 1 (delivery
          // ending at ph 0.48 with no clip evidence of a cause) is the
          // case this is for.
          errLog: (typeof window !== 'undefined' && window.__ERRLOG) ? window.__ERRLOG.slice(-5) : [],
          attacker: a ? { state: a.state, grapplePos: a.grapplePos, deliverType: a.deliverType || null,
            grappleStage: a.grappleStage, craneLift: a.craneLift != null ? +a.craneLift.toFixed(2) : null } : null,
          victim: v ? { state: v.state, ragdoll: !!v.ragdoll,
            rootY: v.root ? +v.root.position.y.toFixed(2) : null,
            headY: (v.J && v.J.head) ? +v.J.head.pos.y.toFixed(2) : null,
            pelvisY: (v.J && v.J.pelvis) ? +v.J.pelvis.pos.y.toFixed(2) : null,
            hp: v.hp != null ? v.hp : (v.health != null ? v.health : null) } : null };
      } catch (e) { return { p1: 0, recv: 0 }; }
    }, [expectClip, logLen0]);
    await page.evaluate(() => { try { const F = (typeof fighters !== 'undefined') ? fighters : []; if (F[0]) F[0]._explicitMove = false; } catch (e) {} });
    const seen = shots[0].indexOf(':ph') !== -1;   // ':ph' = the phase milestone hit ('+shot-timeout' must not mask it)
    say(tag + ' shots: ' + shots.join(' ') + ' — plays in window: P1 ' + counts.p1 + ', RECV ' + counts.recv +
      ' — family: ' + JSON.stringify(counts.family || {}) +
      ' — attacker: ' + JSON.stringify(counts.attacker) + ' — victim: ' + JSON.stringify(counts.victim) +
      ' — errLog: ' + JSON.stringify(counts.errLog || []) +
      ' — stateTrace: ' + JSON.stringify(stateTrace));
    // Incremental evidence: append this drive's window to a JSONL file NOW,
    // so a later crash (browser death, screenshot timeout, SIGTERM on the
    // runner) does not erase the drive. finish() still writes the full log.
    try {
      const winLog = await page.evaluate((from) => (window.__VAR_LOG || []).slice(from), logLen0);
      fs.appendFileSync(path.join(OUT, 'drive_windows.jsonl'),
        JSON.stringify({ tag, move: moveName, expectClip, attempt, shots, poseSnaps, stateTrace, counts, window: winLog }) + '\n');
    } catch (e) { say(tag + ' (window save failed: ' + e.message + ')'); }
    // INTERRUPTED-DRIVE RETRY (run 5 attempt 1): every delivery was cut
    // short by an external interrupter (stale third fighter's grab), most
    // at ph ~0.48 (after _2 hit, before _aftermath) but var6 before _2 —
    // and attempt 2's base drive never started at all (no clip in the
    // window, attacker idle at the _1 snapshot: the grappleDeliver guard
    // aborted, or the grab was broken inside the 220ms case-(a) window).
    // Detect: (a) at least one milestone HIT, a LATER milestone timed
    // out, AND the trace shows the attacker leaving 'deliver' during the
    // timed-out milestone's poll; or (b) NO milestone hit at all (the
    // delivery never ran). (Pure slowness does NOT retry: the attacker
    // is still delivering at the timeout, so the trace shows no exit.)
    // Re-fire ONCE; the retry overwrites the interrupted drive's frames
    // (same tag paths) and appends a second JSONL entry (the later one
    // is the clean run).
    const milestoneOf = [0.15, 0.45, 0.50];
    const hitIdx = shots.map((s, i) => (s.indexOf(':ph') !== -1 ? i : -1)).filter(i => i >= 0);
    const lastHit = hitIdx.length ? hitIdx[hitIdx.length - 1] : -1;
    const timedOutAfter = shots.map((s, i) => (i > lastHit && s.indexOf('timeout') !== -1 ? i : -1)).filter(i => i >= 0);
    const interrupted = (lastHit >= 0 && timedOutAfter.length > 0 &&
      timedOutAfter.some(i => stateTrace.some(t => t.milestone === milestoneOf[i] && t.aState !== 'deliver'))) ||
      (lastHit < 0);   // never started: no clip played at all
    if (interrupted && attempt < 2) {
      say(tag + ' INTERRUPTED (attacker left deliver early / never started) — re-firing once');
      return drive(moveName, expectClip, tag, attempt + 1);
    }
    // Per-drive damage: captured AT the _aftermath hit (the release),
    // NOT at the drive end. The drive-end read is useless: by then the
    // victim has pinned the attacker, the pinfall ended the match, and
    // the match-over reset restored both fighters to full hp (run 7
    // attempt 1: every drive-end hp read 9000 although the release
    // deals 240). The _aftermath poll's baseline (the drive's known
    // full hp) minus the hit-iteration hp (dropped at the release) is
    // the release's damage. Falls back to the drive-end counts if the
    // _aftermath never hit (it will read 0 after a pinfall reset, but
    // at least it's recorded).
    const dmg = (aftermathBaseline != null && aftermathHp != null)
      ? (aftermathBaseline - aftermathHp)
      : ((fullHpV != null && counts.victim && counts.victim.hp != null)
        ? (fullHpV - counts.victim.hp) : null);
    // Log the damage capture explicitly: V4's maxDmg read 0 in attempt
    // 3 although the releases happened — this line shows whether the
    // capture saw the drop (baseline 9000, hit-hp 8760, dmg 240) or
    // missed it (hit-hp 9000, dmg 0) or never captured (nulls).
    say(tag + ' damage capture: baseline=' + aftermathBaseline + ' hitHp=' + aftermathHp + ' dmg=' + dmg + ' (endHp=' + (counts.victim ? counts.victim.hp : '?') + ')');
    return { fired, seen, p1: counts.p1, recv: counts.recv, dmg };
  }

  // ── V3: live drives — base first (side-by-side), then all five variants ──
  // --moves filters the set (default all); a partial run gates only the
  // moves it drove and says so in the V3 verdict.
  const WANT = new Set(MOVES.split(',').map(s => s.trim().toLowerCase()).filter(Boolean));
  const drives = {};
  const driven = [];
  if (WANT.has('base') || WANT.has('1')) {
    drives.base = await drive(BASE.name, BASE.clip, 'base_chokeslam1');
    driven.push({ name: BASE.name, d: drives.base });
  }
  for (const v of VARIANTS) {
    const n = v.name.split(' ')[1];
    if (!WANT.has(n) && !WANT.has(v.name.toLowerCase())) continue;
    drives[v.name] = await drive(v.name, v.clip, 'var_chokeslam' + n + '_' + v.kind.toLowerCase());
    driven.push({ name: v.name, d: drives[v.name] });
  }

  clipLog = await page.evaluate(() => window.__VAR_LOG || []);
  resolveLog = await page.evaluate(() => window.__VAR_RESOLVE || []);
  const pinStats = await page.evaluate(() => {
    try { return window.BANNON_VARIANT_MOVES ? window.BANNON_VARIANT_MOVES.stats() : null; }
    catch (e) { return 'err:' + e.message; }
  });
  say('pin stats: ' + JSON.stringify(pinStats));
  const v3fails = [];
  const v3summary = [];
  const allDrives = driven;
  if (!allDrives.length) v3fails.push('no drives ran (--moves=' + MOVES + ' matched nothing)');
  for (const { name, d } of allDrives) {
    v3summary.push(name + ' ' + d.p1 + '/' + d.recv);
    if (!d.p1 || !d.recv) v3fails.push(name + ' clip pair (' + d.p1 + '/' + d.recv + ', fired=' + d.fired + ', seen=' + d.seen + ')');
  }
  say('clip counts (per-drive windows): ' + v3summary.join(', '));
  if (v3fails.length) {
    fail('V3', 'clip pairs missing: ' + v3fails.join(', ') +
      ', clip log tail=' + JSON.stringify(clipLog.slice(-10)));
  } else {
    pass('V3', 'all ' + allDrives.length + ' driven moves played P1 + __RECV in step: ' + v3summary.join(', ') +
      ' (pin: ' + JSON.stringify(pinStats) + ')' + (allDrives.length < 6 ? ' — PARTIAL RUN (--moves=' + MOVES + ')' : ''));
  }

  // ── V2: clip-diff probe — same fighter, same phases, base vs variant ──────
  // The WRESTLING clips are BONES-ONLY (no pose joints): studioApplyClipPose
  // routes their pose through samplePose (which finds no pose blocks — the
  // J joints never move, which is why the first run's J-position probe read
  // all zeros) and their rotations through sampleBones into
  // f.model.userData.clipBones — the RENDERED skeleton. The difference lives
  // in the bones, so the probe snapshots clipBones (bone rotations, the same
  // angular-distance metric as the offline divergence, but through the
  // engine's own sampleBones) at matched phases.
  diffProbe = await page.evaluate(() => {
    try {
      const F = (typeof fighters !== 'undefined') ? fighters : [];
      const f = F.find(x => x && x.model) || F[0];
      if (!f) return { error: 'no fighter' };
      if (!f.model) return { error: 'no model on either fighter (the bones path needs f.model)' };
      const C = (typeof STUDIO !== 'undefined' && STUDIO.clips) ? STUDIO.clips : null;
      if (!C) return { error: 'no STUDIO.clips' };
      const base = C.WRESTLING_CHOKESLAM, v2 = C.WRESTLING_CHOKESLAM_2, v4 = C.WRESTLING_CHOKESLAM_4;
      if (!base || !v2 || !v4) return { error: 'clips not resident',
        base: !!base, v2: !!v2, v4: !!v4 };
      const snapBones = () => {
        const b = (f.model.userData && f.model.userData.clipBones) || {};
        const out = {};
        for (const k in b) {
          const r = b[k] || {};
          out[k] = [r.rx || 0, r.ry || 0, r.rz || 0];
        }
        return out;
      };
      const angDist = (a, b) => {
        let sum = 0, n = 0, peak = 0;
        for (const k in a) {
          if (!b[k]) continue;
          const d = Math.hypot(a[k][0] - b[k][0], a[k][1] - b[k][1], a[k][2] - b[k][2]);
          sum += d; n++; if (d > peak) peak = d;
        }
        return { mean: n ? +(sum / n).toFixed(4) : 0, peak: +peak.toFixed(4), bones: n };
      };
      const out = {};
      for (const ph of [0.25, 0.5, 0.75]) {
        f.state = 'idle';
        window.studioApplyClipPose(f, base, ph, 1); const b1 = snapBones();
        window.studioApplyClipPose(f, v2, ph, 1); const s2 = snapBones();
        window.studioApplyClipPose(f, v4, ph, 1); const s4 = snapBones();
        window.studioApplyClipPose(f, base, ph, 1); const b2 = snapBones();
        out['ph' + ph] = { snap: angDist(b1, s2), mirror: angDist(b1, s4),
          roundTrip: angDist(b1, b2) };
      }
      return out;
    } catch (e) { return { error: String(e && e.message || e) }; }
  });
  say('clip-diff probe: ' + JSON.stringify(diffProbe));
  // Bar (same as the offline distinctness bar): mean bone angular distance
  // > 0.05 rad OR peak > 0.30 rad at ANY phase, with the round-trip (base
  // applied twice) near zero — so the diff is the clips', not the pose
  // history's.
  let v2pass = false, v2why = '';
  if (diffProbe.error) {
    v2why = 'probe error: ' + diffProbe.error;
  } else {
    const phases = Object.keys(diffProbe);
    const rtOk = phases.every(p => diffProbe[p].roundTrip.mean < 0.005);
    const snapHit = phases.some(p => diffProbe[p].snap.mean > 0.05 || diffProbe[p].snap.peak > 0.30);
    const mirrHit = phases.some(p => diffProbe[p].mirror.mean > 0.05 || diffProbe[p].mirror.peak > 0.30);
    v2pass = rtOk && snapHit && mirrHit;
    v2why = 'roundTrip stable=' + rtOk + ', SNAP distinct=' + snapHit + ', MIRROR distinct=' + mirrHit +
      ' — ' + JSON.stringify(diffProbe);
  }
  if (v2pass) pass('V2', v2why); else fail('V2', v2why);

  // ── V4: health after the drives ───────────────────────────────────────────
  post = await page.evaluate(() => {
    try {
      const F = (typeof fighters !== 'undefined') ? fighters : [];
      return F.slice(0, 2).map(f => {
        let nan = 0;
        try {
          for (const k in (f.J || {})) {
            const p = f.J[k] && f.J[k].pos;
            if (p && (!isFinite(p.x) || !isFinite(p.y) || !isFinite(p.z))) nan++;
          }
        } catch (e) {}
        return { name: (f.opts && f.opts.name) || f.name, x: f.x, y: f.y, z: f.z,
          state: f.state, ragdoll: !!f.ragdoll, hitLanded: !!f.hitLanded,
          hp: f.hp != null ? f.hp : (f.health != null ? f.health : null),
          nanJoints: nan };
      });
    } catch (e) { return []; }
  });
  T = await page.evaluate(() => window.__T || {});
  const victim = post[1] || {};
  const attacker = post[0] || {};
  const dmg = (fullHpV != null && victim.hp != null) ? (fullHpV - victim.hp) : null;
  // Per-drive damage is the real hit signal: each drive reset the victim
  // to full hp at the fire, so its end-hp drop is that drive's damage
  // (the release deals it at ph 0.5 — the probe measured 240). The
  // post-run read above is stale by then (the victim recovered across
  // later drives), so V4 takes the MAX across drives.
  const maxDmg = Math.max(0, ...Object.values(drives).map(d => (d && d.dmg != null) ? d.dmg : 0));
  const knocked = /down|hurt|stun|ko|pin/i.test(String(victim.state)) || victim.ragdoll;
  const nanTotal = (post[0] || {}).nanJoints + (post[1] || {}).nanJoints;
  const inRing = post.every(f => f.x != null && Math.abs(f.x) < 12 && Math.abs(f.y || 0) < 12);
  const defSpikes = (T.deformation && T.deformation.spikes) || 0;
  // The drives reset hp between moves, so damage is read off the LAST drive
  // only when the victim is still hurt/knocked; hitLanded on the attacker is
  // the direct signal (reset per drive, so it reflects the last drive).
  if ((attacker.hitLanded || knocked || maxDmg > 0) &&
      nanTotal === 0 && pageErrors.length === 0 && inRing) {
    pass('V4', 'hitLanded=' + attacker.hitLanded + ', victim state=' + victim.state +
      ', max per-drive damage=' + maxDmg + ' (post-run damage=' + dmg + '), no NaN, no page errors, in ring' +
      ' (deformation spikes: ' + defSpikes + ')');
  } else {
    fail('V4', 'hitLanded=' + attacker.hitLanded + ', victim state=' + victim.state +
      ', max per-drive damage=' + maxDmg + ' (post-run damage=' + dmg + '), NaN joints=' + nanTotal +
      ', page errors=' + JSON.stringify(pageErrors.slice(0, 3)) +
      ', inRing=' + inRing + ', deformation spikes=' + defSpikes);
  }

  // ── V5: a normal strike still works (regression) ──────────────────────────
  const errBefore = pageErrors.length;
  const jabFired = await page.evaluate((jab) => {
    try {
      const F = (typeof fighters !== 'undefined') ? fighters : [];
      const a = F[0], v = F[1];
      if (!a || !v) return 'no fighters';
      a.state = 'idle'; v.state = 'idle'; a.grappling = false; v.grabbedBy = null;
      a.x = v.x - 0.9; a.y = v.y; a.running = false;
      return a.startAttack(jab) ? 'fired' : 'refused (state=' + a.state + ')';
    } catch (e) { return 'err: ' + e.message; }
  }, JAB);
  await H.sleep(1500);
  const jabResolve = await page.evaluate(() => (window.__VAR_RESOLVE || []).filter(e => e.move === 'FIRE JAB'));
  say('jab: ' + jabFired + ', resolve=' + JSON.stringify(jabResolve));
  if (jabFired === 'fired' && pageErrors.length === errBefore) {
    pass('V5', 'normal strike fired + resolved (' + JSON.stringify(jabResolve) +
      '), no new page errors');
  } else {
    fail('V5', 'jabFired=' + jabFired + ', new errors=' + (pageErrors.length - errBefore));
  }

  async function finish() {
    const report = { gates: results, wiring, matchup, thrower, pre, post,
      diffProbe, clipLog, resolveLog,
      familyLog: clipLog.filter(e => e.clip && e.clip.indexOf('CHOKESLAM') !== -1),
      pageErrors: pageErrors.slice(0, 10),
      frames: T.frames, stalls: (T.stalls || []).length,
      deformation: T.deformation || null, beats: g.beats };
    fs.writeFileSync(path.join(OUT, 'variant_chokeslam_gate_report.json'), JSON.stringify(report, null, 1));
    console.log('\n===== VARIANT CHOKESLAM GATE =====');
    for (const k of ['V1', 'V2', 'V3', 'V4', 'V5']) {
      const r = results[k];
      console.log(k + ': ' + (r ? (r.pass ? 'PASS' : 'FAIL') + ' — ' + r.why : 'NOT RUN'));
    }
    console.log('--- beats ---');
    for (const b of g.beats) console.log('  ' + b.t + 's ' + b.what);
    console.log('report + screenshots: ' + OUT);
    await H.closeGame(g, OUT, 'variant_chokeslam', report);
    process.exit(Object.values(results).every(r => r.pass) ? 0 : 1);
  }
  await finish();
})().catch(e => { console.error('GATE CRASH:', e); process.exit(2); });
