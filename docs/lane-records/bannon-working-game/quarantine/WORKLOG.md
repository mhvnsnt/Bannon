# HEAL quarantine investigation — worklog (lane, 2026-11-22)

## Task
Investigate the ACTUAL trigger of the Rapier aliasing error
("recursive use of an object detected which would lead to unsafe aliasing
in rust") that HEAL-quarantines Fighter.update mid-match. Out of scope for
the deformation lane; this lane owns it. Branch muse/web-upgrade.
Do NOT chase worldJoint (ruled out by the baseline gate: zero worldJoint
calls, still quarantined).

## Prior evidence (from bannon-model-deform-fix)
- 3 of 4 runs quarantined `update`: baseline gate 71.1s (~24s after bell),
  run 2 125.5s (~39s after bell), run 1 ~102s. Post-fix run (457.8s, two
  matches) did NOT quarantine — intermittent, not deterministic.
- Baseline gate evidence: m21_fight30.png (7s after quarantine) shows the
  HEAL banner + one fighter mid-pose; m23 (match 2, post-quarantine) shows
  Locomotive frozen in bind pose at ring center. Match-2 probes: _cj all
  null, jLocal exactly REST values, meshBox IDENTICAL across 13s apart —
  fighters frozen, update never ran for match-2 fighters.
- v3 deploy lane's 16.7-min playtest never hit it (timing/luck).

## Static findings (this lane, from BANNON_v150.src.html @ cbcc3746 base)
- HEAL (line ~23896): wraps Fighter.prototype.update (+ applyShape,
  applyMesh, updateProcedural, poseGetup, updateRagdoll, updateWobble).
  >=8 throws in 2s -> q[name]=true, wrapper returns immediately FOREVER
  (no auto-restore for 'update'; only updateProcedural/poseGuard get an
  auto-clear at line ~20924). Quarantine = Fighter.update never runs again
  for the rest of the session.
- applyMesh is called ONLY from inside Fighter.update (line 5126) — so a
  quarantined update freezes the visual mesh completely. The game loop
  (line 16497) keeps calling f.update(sdt) every frame inside try/catch.
- Many post-HEAL re-assignments of update/updateRagdoll/updateProcedural/
  applyMesh all WRAP (capture prev) — HEAL stays nested inside. A throw in
  a post-HEAL wrapper's OWN code (after _orig.call) bypasses that method's
  HEAL wrapper and surfaces as an 'update' throw. A throw in the original
  body is caught under the callee's own name.
- Unprotected Rapier-touching callees of update: BPHYS.stepAR (called when
  ACTIVE_RAG||RK_BODY), updateActiveRagdoll, updateAerial. updateZone is
  try/caught inside update. BPHYS.step (world.step) runs BEFORE update in
  the loop, with its own try/catch (counts __rapierStepErrs).
- stepAR calls buildAR (create 11 bodies + 10 joints) on first run and on
  teleport (>1.4m) / stuck (>0.9m, <0.3m/s, 0.5s) re-anchor. buildAR drops
  then recreates the whole AR rig.
- NO callback-style Rapier APIs anywhere in src or dist (no forEach*,
  drain*, intersectionsWith*, castRay, EventQueue, hooks, stepWithEvents).
  The classic wasm-bindgen re-entrancy trigger is NOT present in engine
  code — the trigger must be something else (stuck borrow from a trap?
  cross-world handle mixup? double-drive? — to be determined empirically).
- Rapier 0.14.0 (esm.sh import, single import site line 1754). Verified
  against dimforge/rapier.js v0.14.0 source: all per-body methods live on
  RawRigidBodySet (rbTranslation &self, rbSetLinvel &mut self, ...);
  RawPhysicsPipeline::step takes &mut on ALL sets; stale handles panic
  with "Invalid RigidBody reference..." — a DIFFERENT message, so stale
  handles alone do not explain this error text.
- Dist-only dead code: createRagdoll (own World) is defined + exported
  but never called. BANNON_WH_PROPS uses the shared world for props/debris.
- Movement brick v1.0.11 wraps stepAR (RK_STAND scaling only, no Rapier
  calls) + sets integrationParameters.numSolverIterations once via timer.
- Ropes brick wraps the world instance's step (applySprings before,
  recoverRopes after, both try/caught; the step call itself NOT wrapped
  in try/catch — throws propagate to BPHYS.step's catch).

## Environment
- Oracle VM SSH timing out on banner exchange (3+ attempts 2026-11-22
  ~15:10-15:30 UTC) AND the public deployed URL times out from this VM —
  harness runs LOCALLY instead, against a verified local copy of the
  engine: local-bannon-v3/BANNON_v150.html, blob sha
  1d351ad5d872413888d5059c5bb0e0031ea37dec == c1ad11da (#336 audio,
  dist-only) == b91f33bf dist. Live build is d82585d2 (blob 439fe361);
  c1ad11da is one commit past it, same physics code.
- Local tree (7.5M, 18 files): engine + vendor JS + the two showcase
  GLBs (sting_havoc89, locomotive_albert_1999). Served by the harness
  itself (node http server, 127.0.0.1:8001). No manifest/roster needed
  (roster embedded; engine fetches only Rapier from esm.sh + guarded
  manifest fallbacks).
- Branch head at investigation start: 2bc4c15c (#350 merged). Verify the
  live head again before any push.
- /tmp was 100% full at one point (512M tmpfs) — caused curl write
  failures + exec session-metadata timeouts; cleared to 39% by itself.
  Keep downloads in the workdir, not /tmp.

## Harness
- gate_quarantine.cjs — adapts gate_deform.cjs boot/play flow; installs
  in-page instrumentation before play():
  * all RAPIER.RigidBody/Collider/ImpulseJoint/World prototype methods
    wrapped try/catch: on throw records {class, method, handle, msg,
    stack, fighter snapshot} + rethrows.
  * BPHYS lifecycle calls logged (buildAR/dropAR/buildKD/dropKD/linkGrab/
    unlink/launchSlam/stepGrapple/physStrike/visceralImpact/rebuildRing)
    + throw records; stepAR counter + throw record.
  * Fighter.update callees wrapped try/catch + rethrow (callee attribution).
  * Fighter.update call counter (proves the loop keeps calling it).
  * __bpw.step instance wrapper (step throws with stacks).
  * RAPIER.World constructor wrapper (world creation count + stacks).
  * Wraps re-installed every 30s (idempotent).
- On quarantine: frozen-state sampling (stateTime/x/z/meshBox/bone pos
  at +0/+5/+10/+20/+30s) + HEAL.restore test (resume? re-quarantine
  speed?) + screenshots throughout. Match 2 fallback if match 1 clean.
- Phone conditions: 412x915, mobile, CPU throttled 4x, 120s timeouts,
  guarded screenshots.

## Runs
- Run 1 (local, CPU_THROTTLE=4): KILLED. Boot 461s, engine-ready never
  arrived in 15+ min — 4x throttle on this 1.5-CPU VM is unusable.
  Log: run1-throttled-aborted.log.
- Run 2 (local, CPU_THROTTLE=0): ENGINE NEVER READY, exit 2 after 926s.
  Boot 359s (MENU), then the 90-iteration engine-ready loop expired.
  Local Chromium on this VM is too slow / RAPIER import stalls; abandoned
  local runs. Log: run2.log.
- Run 3 (ORACLE VM, tmux `quarantine`, live d82585d2 build): LAUNCHED
  2026-11-22 ~17:13 UTC. SSH recovered ~17:11 UTC after the VM was
  unreachable ~10:10–12:13 EST (known_hosts had been wiped by a VM
  replacement — re-added with StrictHostKeyChecking=accept-new, host
  verified as bannon-oracle-vm). Deployed build verified by git blob sha
  439fe361... == d82585d2 exactly (scp'd + git hash-object). Harness at
  ~/bannon-quarantine/gate_quarantine.cjs on the VM, chromium-1200,
  NODE_PATH=/home/ubuntu/bannon-scale-probe/node_modules,
  BANNON_URL=http://127.0.0.1/bannon-v3/BANNON_v150.html.
  NOTE: a camera-fix resume lane plans a re-deploy at current head — the
  run loads the page once at start, so a mid-run redeploy cannot affect
  the loaded page.

## Static findings, continued (this lane)
- Post-HEAL updateProcedural/applyMesh/updateRagdoll wrapper regions:
  ZERO Rapier calls. The only Rapier-touching code whose throws can
  quarantine 'update': BPHYS.stepAR (incl. buildAR), updateActiveRagdoll
  (buildKD/dropAR at 10066-10067), updateAerial (visceralImpact + direct
  linvel at 12521-12529), updateShadow (worldJoint only, no Rapier),
  updateAura (none).
- ONE wholesale replacement found: v81 updateWobble (line 30955) replaces
  Fighter.prototype.updateWobble WITHOUT calling the previous version —
  HEAL protection on 'updateWobble' is destroyed from that point on. The
  v81 body makes no Rapier calls, so it is not the aliasing source, but
  it is a latent HEAL-integrity defect (note in the report).
- Rapier 0.14.0 source (dimforge/rapier.js v0.14.0, verified by fetch):
  all per-body methods live on RawRigidBodySet; stale handles panic with
  "Invalid RigidBody reference..." (different message — stale handles do
  NOT explain this error text); VectorOps.fromRaw frees temp vectors (no
  leak); Cargo.toml has NO panic=abort (default unwind — a panic releases
  its borrow, so the stuck-borrow-from-panic theory is weak); the engine
  uses NO callback-style Rapier APIs (no forEach/drain/query/hooks), so
  the textbook re-entrancy trigger is absent from engine code. The
  mechanism must be determined empirically from the instrumented run.

## Run 3 analysis (lane f2, 2026-11-22 ~17:30-17:55 UTC)
Run 3 COMPLETED on the Oracle VM (tmux `quarantine`, 795.9s, live d82585d2
build, blob 439fe361). Report + log + m22 screenshot pulled to
evidence/run3_report.json, run3.log, evidence/run3_m22_quarantine.png.
- Match 1: NO QUARANTINE in 300s. Match 2: QUARANTINED at harness 738.8s
  (~149s after the match-2 bell; game t≈733.8).
- Onset sequence (in-page t, all performance.now): FIRST step throw
  t=733.840 (world.step, via ropes wrapper line 77391 -> raw step
  wasm-function[554]), then FIRST callee throw t=733.845 (BPHYS.stepAR,
  TOXIN, line 15778 pelvis.translation() -> rbTranslation
  wasm-function[789]). 8 callee throws (TOXIN+LOCOMOTIVE pairs) by
  t=733.975 -> HEAL quarantined 'update'. The poison was already active
  when that frame's world.step ran.
- The log's "FIRST RAPIER THROW ... via Fighter.worldJoint" (t=737.165)
  is a CAP ARTIFACT: the throws bucket capped at 300 and the onset flood
  (>300 throws in ~3s) shifted the true first throws out before the
  741.1s flush. worldJoint is a post-onset call site, NOT the trigger.
  The 7 earlier Collider.ensureShapeIsCached throws are an
  INSTRUMENTATION ARTIFACT (the VM harness read accessors off the
  prototype with this=prototype; the local harness already has the
  descriptor-based fix). Discard both.
- Totals: 300 Rapier throws (capped; translation 263, rotation 17,
  linvel 20 — ALL RigidBodySet methods), 240 step throws, 16 callee
  throws (ALL BPHYS.stepAR), 0 world creations. NO wrapped method ever
  threw anything but the aliasing error before onset: no trap, no panic,
  no stale-handle error was ever recorded by any wrapper (Rapier
  prototypes incl. World.create/remove, BPHYS lifecycle, stepAR, world
  instance step). The harness log shows NO throw lines between #7
  (724.4s, artifact) and #49 (736.5s, flood) — ~12s of silence before
  onset.
- MECHANISM (pinned): the world's RawRigidBodySet WasmRefCell is stuck
  in mut-borrowed state from onset, permanently. Evidence: step (takes
  &mut on all sets) and rbTranslation (&self) both fail with the
  borrow-check error; JS-side len() (Coarena map, no wasm) still works;
  single world, single Rapier import, no workers touch physics, no
  free() calls, no raw API use, no callback APIs (verified on the dist).
  A genuine re-entrancy would be transient (borrow releases on return);
  permanence means the flag never cleared — a trap/abort inside a
  borrow-holding call, or silent wasm-memory corruption of the flag.
  No trap error was ever recorded, so the poisoning call (if a trap)
  went through NO wrapped method — the remaining candidates are
  dropAR/dropKD/rebuildRing's silent per-body try/catch (which swallow
  removeRigidBody throws — BUT removeRigidBody IS a wrapped World
  prototype method and never threw, so this is now also unlikely) or
  silent corruption inside Rapier's solver from extreme sim state.
- HEAL.restore("update") test: restore SUCCEEDED (status nominal) but
  RE-QUARANTINED within +2s (8 more stepAR throws at t=779.8-780.5).
  The underlying Rapier state is broken, not transient — restore alone
  cannot fix it. A fix must rebuild the physics world, not just restore.
- Frozen samples (5, t=738.4-775.6): meshBox IDENTICAL across all
  samples for both fighters (mesh frozen — applyMesh never runs), but
  logical state keeps changing (TOXIN state attack->walk, x -0.878->
  0.427, stamina 434->410): post-HEAL wrappers' OWN code after
  _orig.call still executes when HEAL skips the body. Mesh frozen +
  logic drifting = desync, not a clean pause.
- TOXIN bone anomaly (UNRESOLVED, likely artifact): frozen samples show
  TOXIN hips/head at (-286.4, 0.54, -404.8) — ~500 units from the ring —
  while its mesh renders normally in m22 and its logical x/z is sane.
  Run 4's STATE_PROBE reads animJoint + AR pelvis directly and will
  settle whether any physics input is actually off-map. The m22 shot
  also shows a stale "TOXIN WINS" overlay from match 1 (separate UI bug:
  backToMenu didn't clear it) + a white T-pose mannequin at ring center.
- Deform-fix cross-check: d82585d2 INCLUDES the deform fix (#333) and
  still quarantined — the deform fix does not prevent it. The post-fix
  clean 457.8s run was luck (intermittent). The applyMesh/_cj path is
  ruled out as the trigger.

## Run 4 (lane f2, launched 2026-11-22 17:55:21 UTC)
Harness gate_quarantine4.cjs (local copy in workdir): buckets 300->5000,
events slice(-60)->all 5000, stepGrapple throttled to 1/2s, per-phase
report files (quarantine_report_<phase>.json), ALL console messages kept,
30s STATE_PROBE (animJoint pelvis/head, AR pelvis translation+vel,
world body/collider/joint counts), first-throw immediate flush to
first_throw.json. On the VM in ~/bannon-quarantine4/, tmux
`quarantine4`, same deployed d82585d2 build (blob 439fe361 re-verified
17:47 UTC — camera lane has NOT re-deployed yet).
- Interim (18:05 UTC, match 2 +181s, still clean): world counts STEADY
  at 272 bodies / 374 colliders / 60 joints (272 is the steady state —
  ring + ropes + 2xAR — NOT a leak; the +120s probe showed 283/385/70 =
  one transient KD rig, back to 272 by +150s). animPelvis sane (meters,
  near fighter) at every probe. updateCalls==stepARCalls until +120s,
  then diverge (KD frames where stepAR doesn't run). No throws, no
  stepErrs. If run 4 stays clean to +300s, that is negative data (routine
  lifecycle calls don't poison); a run 5 may be needed for the trigger.

## Fix design (lane f2, pending run 4)
Trigger-agnostic RECOVERY + hardening (works regardless of which
precipitating action run 4 names):
1. BPHYS.rebuildWorld(src): drop fighter _ar/_rk refs (null, no
   removeRigidBody against the new world), clear _links, null
   window.__bpw/__ring, best-effort old.free(), world() rebuilds
   (new World + buildRing), re-apply movement-brick solver iters via
   window.BANNON_MOVEMENT.cfg if present, reset __rapierStepErrs,
   HEAL.restore('update'). Guards: re-entrancy flag, >=5s between
   rebuilds, max 3 per page load — then let HEAL quarantine stand
   (no worse than today). Ropes brick already handles world
   recreation (ensureRopes: RP._world!==__bpw -> dropRopes+rebuild,
   dropRopes skips removal when the world changed). stepGrapple's
   alive-check drops dead links next tick. Props are never-throws
   (freeze, acceptable). One-move grapple glitch possible (throw
   without physical coupling) — noted as a limitation.
2. BPHYS.step catch: on the aliasing message (/recursive use|aliasing/),
   call rebuildWorld('step') — fires BEFORE update in the same frame,
   so update usually never throws/quarantines at all.
3. HEAL backstop: in record(), when name==='update' and the message is
   the aliasing error, call rebuildWorld('heal') + restore + update the
   banner — covers poison that starts mid-update.
4. Hardening: stepAR skips non-finite targets (continue) and rebuilds
   the rig on a non-finite body read; buildAR aborts on a non-finite
   anim pelvis and falls back to identity for a non-finite _rq.
   (visceralImpact, launchSlam, linkGrab, updateAerial recoil are all
   already try/caught — verified on the dist.)
5. Latent HEAL-integrity defect (from lane f): v81 updateWobble
   (~line 30955 src) replaces Fighter.prototype.updateWobble WITHOUT
   calling the previous version — HEAL protection on 'updateWobble'
   destroyed. No Rapier calls in the v81 body, so not the aliasing
   source — note in the report, do NOT fold into this fix (separate
   concern; keep the PR small).
Push via the Data API (adapt push_deform.cjs), identical splices in
BANNON_v150.html + BANNON_v150.src.html, verify base SHAs at push time.
Branch head moved: 2bc4c15c (investigation start) -> 7ff916fd (per
MEMORY 2026-11-22 ~12:45; rate limit cleared ~12:45, core 3837/5000).
Verify live head again before pushing.

## Run 4 — FINAL (completed 699.9s, exit 0, ~18:07 UTC)
ZERO throws of any kind across both matches (600s of fight). No quarantine.
Report + log pulled: evidence/run4_report_m2.json, run4.log.
- World counts STEADY: match 1 = 250 bodies / 352 colliders / 40 joints;
  match 2 = 272 / 374 / 60. The +22/+22/+20 between matches = exactly TWO
  AR rigs — CONFIRMED LEAK: match-1 AR rigs are never dropped. startFight()
  removes old fighters' models from the scene and clears the fighters array
  but never calls dropAR/dropKD. Each match leaks 22 bodies + 22 colliders
  + 20 joints. NOT the quarantine trigger (baseline gate quarantined in
  match 1 with no leak; run 4 ran clean WITH the leak), but fixed in the
  PR (one guarded dropAR+dropKD call in the startFight teardown loop).
- Lifecycle events: rebuildRing x6, stepGrapple x281, physStrike x20,
  visceralImpact x1, buildKD x1, dropAR x1, syncKD x60, dropKD x1. ZERO
  buildAR events — buildAR is a closure-local function; stepAR calls it
  directly, bypassing the BPHYS-object lifecycle wrapper. Internal
  re-anchors are INVISIBLE to the harness. The KD sequence is fully
  visible (buildKD t=496.389 -> dropAR t=496.423 -> syncKD x60 -> dropKD
  t=523.79, ~27s knockdown, all clean). No linkGrab/unlink/launchSlam
  events — no grapples happened in either match.
- animFinite=true at EVERY probe (24 probes, both fighters). animJoint
  NEVER returned non-finite values; AR pelvis values all sane meters.
  NaN-input and 100x-scale theories are DEAD.
- Ruled out as trigger by run 4 negative data: animJoint NaN/huge,
  body-count leak, buildKD/dropKD/syncKD, physStrike/visceralImpact,
  rebuildRing, grapples, worldJoint. Remaining: buildAR re-anchors
  (invisible — prime suspect), stepAR servo itself, rope springs, or a
  Rapier-internal stochastic event.

## Run 5 — ENVIRONMENT-BLOCKED (launched 18:21:26 UTC, died ~18:40 UTC)
Harness gate_quarantine5.cjs (workdir): adds HANDLE_PROBE — reads
f._ar.byName.pelvis.handle + torso handle + _rk pelvis handle per fighter
every 2s (plain property reads, no wasm, safe when poisoned); a handle
change = buildAR rebuilt the rig (teleport/stuck re-anchor). Logged as
RE-ANCHOR lines + reanchors array in flushes.
- First launch 18:11:13 UTC killed ~18:16 to add the handle tracking
  (tmux kill-session + PIDs 1242933, 1244295; a later pgrep hit 1244643
  was my own shell self-matching — the bracket-trick lesson).
- Relaunch 18:21:26 UTC in tmux quarantine5, ~/bannon-quarantine5/.
  NEVER GOT PAST BOOT: log shows only boot lines ([2.4s] boot in DOM ...
  [48s] daemon check), then "boot still loading" at 1061.6s / 1091.9s /
  1122.2s. tmux session + node process gone by 18:42 UTC.
- Cause: VM OVERLOAD, not the game. Load average 36.40 at 18:44 UTC
  (2-OCPU machine); new lanes k-bf52 (18:24) + k-push-fg04b3 (18:43)
  hammering the VM. No re-anchor data obtained. Run 5 needs a VM window
  with load < ~4 to relaunch; it informs the trigger story but does not
  change the fix (trigger-agnostic recovery).
- At 19:05 UTC load was still 24.52 / 18.19 / 19.00 with six Chromium
  processes from other lanes (dyndiag3, k-push-fg04w). Did NOT relaunch —
  would stall again and compete with the other lanes' runs.

## Fix — PR #377 (landed 2026-11-22 ~18:56 UTC)
https://github.com/mhvnsnt/Bannon/pull/377 — branch
muse/heal-quarantine-fix, commit 4df0ad0c35f81324b6a31d7b8af1ca1df2f379e6,
vs muse/web-upgrade. OPEN, mergeable: true (mergeable_state "unstable"),
2 files +102/-10 (+51/-5 each). Blobs verified on origin:
dist 7ba4f2ea3994d96a90b0eeeeb5102edac375941d,
src 1a1f414bfe96e41d546001ea0bb452555d807d52. Do NOT merge — the merge
coordinator owns sequencing.
- Splice script: splice_fix.py (workdir). 9 edits, identical in both
  files, each anchor asserted exactly-once; edited regions cross-checked
  byte-identical between src and dist. +46 lines each file.
  E1 export rebuildWorld; E2 rebuildWorld fn (+guards) after world();
  E3 step catch aliasing trigger; E4a buildAR pelvis guard; E4b _rq
  identity fallback; E5a stepAR target guard; E5b stepAR body guard;
  E6 HEAL backstop; E7 startFight leak fix.
- Syntax: 285/285 script blocks clean, 0 failed, both files (base
  control also clean). No secrets in edits (scanned). No "perfected"
  anywhere in the PR body, commit message, or scripts.
- Rebase history: built first on 1f569c53 (PR #342 merge; dist
  ed6a090e / src bf94d2b1). Push-time SHA check STOPPED the first push
  — head had moved to d3b3257b (PR #375 audio-2k26-v4, dist-only,
  +455KB). Re-fetched, re-spliced (anchors all still exactly-once),
  re-checked, pushed. During the push head moved AGAIN to cbfe3adb,
  but the engine files were unchanged, so the commit sits on the
  current head's tree — no revert risk. (The #309 lesson, twice.)
- Push script: push_quarantine_fix.cjs (workdir), adapted from
  push_deform.cjs. Staged files were in /tmp (qfix_dist.html /
  qfix_src.html — workspace is over quota); deleted after the push
  (reproducible from the branch).
- Exec backend instability during the push window: 3x "failed to store
  metadata" / dispatch timeouts. One timed-out splice command RAN
  ANYWAY (verified by hashes before proceeding — the AGENTS.md lesson).
  known_hosts was wiped by a runtime restart mid-session; re-added with
  StrictHostKeyChecking=accept-new, host verified as bannon-oracle-vm
  (up 3 days, same VM, not replaced).

## Validation OWED (blocked on VM capacity)
1. Deploy the fixed engine to a SCRATCH tree on the VM (NOT the live
   /bannon-v3/ tree — the camera-fix resume lane owns the v3 deploy) and
   run the harness against it: (a) standard run for regressions (clean
   match, probes sane); (b) synthetic-poison variant — harness wrapper
   throws a fake 'recursive use...' error from the step wrapper once,
   verifying rebuildWorld fires and play resumes. This proves the
   recovery path end-to-end. The workdir's local-bannon-v3/ (7.5MB,
   18 files) is the base tree to copy + swap the engine file into.
2. Run 5 relaunch (re-anchor tracking) when the VM has a quiet window.
   Best done after #377 merges + the camera lane re-deploys, so the
   validation runs against the merged build.
3. Latent defects NOT in this PR (report items): v81 updateWobble
   destroys HEAL protection on 'updateWobble' (no Rapier calls in the
   v81 body — not the aliasing source); stale "TOXIN WINS" overlay from
   match 1 persists into match 2 (backToMenu doesn't clear it — separate
   UI bug); TOXIN bone-position anomaly in run 3 frozen samples (~500
   units off, mesh renders normally) is likely a measurement artifact
   per run 4's sane STATE_PROBE readings.
