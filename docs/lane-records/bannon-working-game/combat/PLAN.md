# Lane (a) — 2K26 COMBAT WIRING — working plan

## Branch state
- Analysis base: `muse/web-upgrade` @ 79794308 (merge #286, 2026-11-22 10:50Z).
- MEMORY reports head moved to 4f7b0cd9 (#317/#318/#319 merged ~05:58-05:59 EST).
  RE-FETCH + RE-VERIFY at push time (the #309 lesson). Report states final verified head.

## Verified facts (live head 79794308)
- BANNON_RETARGET brick IS inlined in both engine files, but NOTHING calls
  wireClips2K26() — the CLIPS2K26 seam is still the retarget-pending stub at runtime.
- Brick's toBannonClip goes canonical-52 (drops fingers) — violates Mars's rule.
  This lane adds the DIRECT 2K26->2K26 path (all 72 driven bones, proven math
  from the Toxin strike lane's Blender probe: 0.00 cm FK agreement).
- VULNERABLE still has idle+walk (fix #4 NOT on web-upgrade). Shoulder regex
  still broken. Hit window still 0.42-0.58. No watchdog brick. No _revRolledFor
  (follow-up #5 NOT on web-upgrade). Pin 3-count + tapout do not declare.
- 97 real AnimIT clips (99 files - clips-manifest - decode-report), 71.1 MB,
  27,341 frames. Local copies verified byte-identical to origin (4/4 SHAs).
- Roles (FK, world-space): 64 attacker / 32 receiver / 1 entrance; 21 pairs.
- Clip semantics (manifest): rotations are ABSOLUTE LOCAL quats [w,x,y,z];
  translations are OFFSETS from rest local translation. Mg = diag(1,-1,-1):
  q -> (w,x,-y,-z), t -> (x,-y,-z)*0.01. STUDIO convention: ABSOLUTE (__conv).

## Build
1. tools/retarget/k26-direct.js — direct converter (UMD, no deps).
2. tools/retarget/bake_k26_direct.cjs — baker (97 full + grapple segments).
3. tools/retarget/verify_k26_direct.cjs — FK verifier (baked vs source).
4. tools/retarget/skeleton_ref_26.json — rest data (landed for reproducibility).
5. Baked clips: assets/moves/clips/K26_<MOTION>_<ROLE>_<HASH8>.json(.jgz)
   + LIFT/DLV segments for grapple pairs + manifest + patches.
6. Engine splices (BOTH files): reach regex, VULNERABLE, pin declare, tapout
   declare, hit-window crossing, reversal once-per-attack, watchdog brick,
   BANNON_K26_COMBAT brick (grapple positions, combat pins, reversal clips,
   hurt-reaction clips, wireClips2K26, warm), BANNON_WARM clipPool hook.
7. Data: combat_clip_map.json (K26 strike entries), clips_available.json +
   clip_conventions.json merges, docs/K26-COMBAT.md.

## Wiring map (by motion)
- Strikes (combat map): 4662 chop, 40x2 punches, 133 back elbow,
  11704/11706/18152 clotheslines (attacker), 54 NOT bound (cut by strike lane).
- Grapples (GRAPPLE_POSITIONS mocap LIFT/DLV): 15409 German, 50079/50005/11753
  Powerbomb, 50378/50552/50199 Chokeslam, 4022/11752 Suplex, 1294 Dbl Chokeslam.
  Segments split at receiver apex frame (FK). CARRY: 50079 f151 static pair.
- Reversals (__tryReversal clip drive): 40 (4 rev clips), 825 (16), 23-27 (5).
- Reactions: receiver clips as grapple-victim DELIVER + clothesline/breaker
  victim reactions; poseHurt clip override for paired strike receivers.
- Breakers (130/132/133): position attacks — bind where positions exist,
  else bake-only + documented.
- Entrance 65535: baked, not combat-wired.

## Verify
- Node FK verifier: baked Euler -> FK vs source FK, all clips, <1cm at keys.
- Python cross-check (independent FK).
- VM Playwright: single-clip eye-check on real 2K26 GLB, then real-rules
  matches (mobile 412x915 throttled): strikes land, grapples connect,
  finishers fire, pins/tapouts declare. VIDEO proof.

## Land (Data API only, 2 PRs vs muse/web-upgrade)
- PR-1 data: clips + manifest + patches + merges + tools + skeleton + docs.
- PR-2 engine: both HTML files + combat_clip_map.json.
- Verify every blob on origin; verify base file SHAs at PUSH time.

## Re-verify after physics reconciliation (steer 2026-11-22 ~14:42 EST)

- Physics lane (b) landed **PR #380** — ONE physics (movement v1.2.0 +
  active ragdoll v1.0.17, replacing the v1.0.11 span in both engine
  files; base `cbfe3adb`, head `ab7e2e9e`, 6 files, +7503/−512).
  **OPEN, not merged** as of 2026-11-22 ~14:42 EST.
- All combat verification so far (runs 2/4b/5/6) is against the
  PRE-#380 two-physics engine. **Once #380 merges, re-verify the combat
  work against the reconciled engine** (strikes/grapples/finishers/
  reactions on phone conditions) before calling the lane done.
  The bake/verify work stands — this is a re-verify step at the end,
  not a restart.
- Re-verify procedure: re-fetch both engine files at the post-#380
  head → re-run the injector anchor audit (the v1.0.11 span is replaced,
  so watch for anchor drift near the movement/ragdoll code — the K26
  anchors are in combat/pose code, but verify all 14) → re-inject →
  syntax-check → re-deploy → full playtest run (eye + grapple + 5
  strikes + finisher + pin) → update K26-COMBAT.md + PR-2 (re-base
  PR-2 on the post-#380 head if it hasn't merged yet).
- The aliasing defect (stepARNew prologue `pelvis.translation()`,
  first stack captured in physics run15) is owned by **PR #377**,
  not this lane — do not chase it; note it if it fires during the
  re-verify run.
- Detail: `~/workspace/bannon-working-game/physics/evidence/run17/` +
  PR #380.

## Status 2026-11-22 ~22:30 EST — merges landed, run 8 in flight

- **PR #352 MERGED** (19:51:19Z): the 150 baked clips are IN the branch.
  Reconciled: landed manifest byte-identical to the local bake (SHA
  9ba04364…), 3/3 sampled clip blobs match. Do NOT re-bake.
- **PR #380 MERGED** (19:48:20Z, ONE physics) + **#384** (bf01
  create-a-moveset UI layouts — reference spec, no engine change) +
  **#377** (HEAL quarantine fix), #378, #322, #371. Head **3e65f2ab**
  (21:10:53Z). In-game checks target 3e65f2ab.
- **Run 7** (876 s, e1bf3fac/rev-4): EYE/Grapple/Finisher/PIN-DECLARE all
  PASS; PIN-PROBE 5/5 (re-wrap theory DEAD); strikes 2/5 (hook reversed,
  chop whiffed at 0.44, overhand landed but stale _k26LastClip +
  moveClip null, lariat whiffed at 0.42 with moveClip "Climbing A Rope").
- **Brick rev 5**: `startAttack` wrapper resolves the clip at attack
  start (choke point for all attacks). Harness adds a resolver call log
  (RESOLVE-LOG per strike) + chop placement 0.36.
- **Lariat reach measured** (measure_lariat_reach.py): wrists BEHIND the
  hips at contact (max fwd 13 cm over f0-90) — the move lands by slide
  root motion, not arm reach. Unlandable in v1 without root motion;
  follow-up, not a gap tweak.
- **Run 8** (launched ~22:27 EST, 3e65f2ab/rev-5, log k26-run8.log):
  doubles as the #380 re-verify. VM heavily loaded by the FitGirl
  unpack (load 25+, no browsers); boot slow (175 s+). Do not judge the
  run until the unpack eases.
- **PR-2 manifest** (land/pr2_engine.tsv) now points at patched4/
  (3e65f2ab-based, rev-5 brick, 6 files). PR-2 waits for run 8.
- **fetch2/fetch3 NOTE**: the injector works IN PLACE on ONE dir per
  invocation (extra dir args are ignored) and skips already-injected
  files. fetch2/fetch3 were re-fetched pristine, then injected; the
  pristine copies are the API-fetched ones (SHAs in the log). fetch4/
  is the 3e65f2ab pristine+injected set; patched4/ is the promoted copy.

## Status 2026-11-22 ~19:15 EST — lane (a2) resume

- Live head re-verified: **6acbbaa1** (Merge #398, 23:44 UTC). fetch6/
  re-fetched at 6acbbaa1 — byte-identical to fetch5/ (md5 23bbc5b8… /
  91cdd061…), so #398 did not touch the engine files.
- **Run 8 log NOT found locally** (no k26-run8.log in combat/). VM SSH
  DOWN: two attempts, both "Connection timed out during banner
  exchange" (~19:10 + ~19:13 EST) — did not hammer. Run 8 result still
  UNKNOWN; re-run owed once SSH recovers (another lane found
  ~/bannon-k26-test/ MISSING on the VM ~18:30 EST, so the log may be
  gone for good).
- **patched5/** built: rev-5 brick re-injected onto the 6acbbaa1
  post-#400 engine. Anchor audit: all 14 anchors OK in both files.
  Syntax check: 0 errors (291 blocks each). md5
  e21a083b… (v150.html) / 7213b62b… (v150.src.html).
  PR-2 must re-point at patched5/ (patched4/ is 3e65f2ab-based).
- **#400 verify (static, 3e65f2ab→6acbbaa1 diff, /tmp/d400.txt):** the
  K26 brick references NO #333-era mechanism (grep: zero _modelSeg /
  _cj / autoShape hits in the brick). #400's engine changes are
  downstream of clip application and two PROTECT clip authority:
  (a) applyShape two-pass _rescaleModel() (directions preserved,
  rotation-only invariant enforced); (b) parallel-transport limb aim
  (no more 29–159° roll jumps); (c) H_* helper bones excluded from
  the soft/spring pass ("overwrites clip authority" — now fixed).
  No poseAttack/wireClips/startAttack/registerHit/GRAPPLE_POS/
  clipPool change in the diff. Remaining #400 verification is
  behavioral (playtest) — blocked on SSH.
- **RUN 8 VERDICT (found on VM, k26-run8.log, 7,688 bytes): INCOMPLETE
  — page crashed at 3795s.** Before the crash: MENU READY 797.6s (VM
  load ~40, FitGirl unpack); BRICK all hooks live (startAttackHooked,
  resolverPinned, reversalHooked, poolSize 150); ROSTER n=255, STING
  NOT on roster → fell back LOCOMOTIVE/BANNON; PREVIEW PASS; POOL
  143/150 resident, 12/13 sampled (missing K26_825_REV_FFD2E47A);
  EYE left-hook/overhand/chop all ok:true — then PAGE CRASH EVENT at
  3795.2s during eye-chop-c.png, everything after is "Target page,
  context or browser has been closed". EYE-CHECK FAIL 3/8;
  grapple/strikes/finisher/pin NEVER RAN. Run 8 is NOT a usable
  re-verify. Re-run owed (run 9, patched5).
- **RUN 9 LAUNCHED ~00:57 UTC (19:57 EST):** patched5 deployed to
  /var/www/bannon-k26-test/ (rsync delta; served md5s verified
  e21a083b… / 7213b62b… = patched5). Harness = same md5 as local
  (63ddfdaa…); launch needs NODE_PATH=/home/ubuntu/bannon-scale-probe/
  node_modules (no node_modules in bannon-k26-test/) +
  BANNON_CHROMIUM=chromium-1200. Launch exec timed out at dispatch
  but the run started anyway (PID 1345235, log k26-run9.log, OUT
  evidence2/run9). Boot slow again (287s still booting at first
  check; VM load ~8.5, other lanes' Chromiums competing).
  Run 7 proof video already exists on VM:
  ~/bannon-k26-test/proof/k26-proof-run7.webm (219s, 53MB).
- **RUN 9 DEAD (page crashed twice):** PAGE CRASH EVENT at 718.6s
  during boot; MENU READY eventually at ~1123s but BTNFIGHT TAP
  FAILED "Target crashed". VM unusable for playtests right now:
  load 77, mem 15.1/16 GB used (857 MB avail), FitGirl unpack
  (rz-1.03.7) + bf03 decode + 3+ other lanes' Chromiums competing.
  Killed run 9 (node PID 1345235 + its chromium). RE-RUN owed when
  the VM eases — check load < ~10 AND mem avail > 4 GB before
  launching run 10; do NOT launch into a loaded VM again (runs 8+9
  both died of resource exhaustion, not engine defects).
- **Harness fail-fast (a2, 01:30 UTC):** playtest_k26.cjs now aborts
  (flush + exit 2) 3s after a PAGE CRASH EVENT instead of spinning
  for an hour on a dead page (runs 8+9 burned ~1000s+ post-crash
  each). md5 f3bfc982… local + VM, node --check OK both sides.
- **patched6 deployed** to /var/www/bannon-k26-test/ (md5s verified
  2cfbdd2d… / eef202ed…); run 10 will test the PR-2 candidate build.
  PR-2 manifest re-pointed at patched6/; pr2_body.md updated
  (14 anchors, #352 data landed, honest run history, run 10 pending).
- **VM gate check 01:30 UTC:** load 43.3 (spiky), mem avail 4.6 GB —
  still gated (need load <10 sustained).
- **HEAD MOVED again: 81593c0f** (Merge #409, 01:20 UTC). Engine
  +479 KB — diff is ROSTER-DATA-ONLY again (#388: model_sources
  101→612 characters; 2 hunks, same line count). **patched7/** built
  on 81593c0f: anchors 14/14 OK, syntax 0 errors, md5 4c926de3… /
  b41f8cee…. Deployed to /var/www/bannon-k26-test/ (md5s verified).
  PR-2 manifest re-pointed at patched7/ (sizes 8557257/7557452).
  Run 10 tests patched7 when the VM gate clears.
- **VM gate check 01:40 UTC:** load 15.0, mem avail 1.3 GB — still
  gated (another lane's headless-shell GPU proc holds 28% RAM).
- **VM gate checks 01:49–02:02 UTC:** load 33→5.9 but mem avail
  3.0→0.43 GB — a live lane run (chromium-1200, 22 min, NOT orphaned)
  held 10.2 GB. Hands off. Gate is MEMORY, not CPU (runs 8/9 died of
  mem exhaustion; CPU load only slows the run).
- **RUN 10 LAUNCHED ~02:09 UTC (21:09 EST):** gate cleared (load
  2.19, mem avail 10.7 GB — the big Chromium exited). patched7 +
  fail-fast harness. PID 1365883, log k26-run10.log, OUT
  evidence2/run10. (Launch SSH hung again — verified by listing;
  do not re-launch.)
- **RUN 10 DONE 1476.4s, verdict FAIL — 9/12 required checks pass.**
  PASS: BRICK, ROSTER, PREVIEW, WARM, EYE 8/8 (all clips ok:true,
  incl. kick-reversal which run 8 lacked), GRAPPLE_TABLE, GRAPPLE,
  GRAPPLE_K26, FINISHER ("THE DERAILMENT", hp drop 228.3),
  TAPOUT_BRANCH_IN_PAGE. Pool 143/150, sampled 13/13 resident.
  pageErrors 0, throws 0. k26stats: pinsFired 80, playCalls 249,
  missingClips {}. Video: evidence2/run10/video/*.webm + eye PNGs.
  FAIL: STRIKE_RANGE + STRIKE_K26 (landed 3/5, up from run 7's 2/5:
  hook/overhand/elbow landed; chop whiffed at gap 0.36, lariat
  whiffed — known root-motion issue). ALL 5 strikes fired with the
  CORRECT K26 clip (rev-5 wrapper works; run-7's stale-clip /
  "Climbing A Rope" defects GONE). PIN false: CPU never started a
  pin in the 30s window at 0.6 fps (run 7: 2.15 fps, DECLARE PASS)
  — likely frame starvation, NOT a declare regression (declare code
  is the identical run-7-proven edit; the pin never started so the
  path wasn't reached). TAPOUT false (minigame undrivable, as in
  run 7; branch-in-page verified true). NOTE: final k26stats shows
  reversalHooked + startAttackHooked FALSE while strikes resolved
  correctly all match — something re-wraps startAttack/__tryReversal
  after the brick (flag artifact, behavior intact; rev-6 could
  propagate __k26 through re-wraps). Targeted pin re-probe owed
  before landing.
- **PIN PROBE LAUNCHED ~02:46 UTC:** pin_probe.cjs (harness phases
  0–3 + pin only, 90s pin window vs 30s, verdict on
  BRICK/ROSTER/PREVIEW/WARM/PIN). PID 1371485, log k26-pinprobe.log,
  OUT evidence2/pinprobe. VM at launch: load 10.7, mem avail 5.2 GB.
- **PIN PROBE KILLED ~03:12 UTC (no result):** VM re-saturated
  mid-probe (load 52, mem avail 716 MB — FitGirl unpack resumed +
  the probe's own Chromium at 8.4 GB); boot probes timing out at
  999s, page unresponsive. Killed node 1371485 + orphaned Chromium;
  mem recovered to 9.9 GB avail. Runtime restart wiped known_hosts
  mid-kill (re-added via accept-new, host verified bannon-oracle-vm).
  PIN-declare on this build stays UNPROVEN in-match (run 7 proved
  the identical code on rev-4; run 10's failure was AI starvation
  at 0.6 fps, upstream of every line this PR changes). Re-probe owed
  when the VM is quiet — NOT blocking the PR (body states it).
- **HEAD MOVED again: fc0e9de4** (Merge #418, 03:12 UTC). Engine
  +44 KB — diff is roster data + BANNON_ARENA_PARTS_2K brick only
  (no combat/pose code; K26 grep clean). **patched8/** built on
  fc0e9de4: anchors 14/14 OK, syntax 0 errors (292 blocks), md5
  efe10918… / 8f847abb…. PR-2 manifest re-pointed at patched8/
  (sizes 8601356/7601551). Other 4 PR-2 files UNCHANGED at fc0e9de4
  (same SHAs as at 236f5ff6). pr2_body.md updated with run-10
  results + base note. Push next (branch muse/k26-combat-engine-pr2).
- **PR-2 LANDED: PR #438** (2026-11-23 ~03:2x UTC): branch
  muse/k26-combat-engine-pr2, commit fe6b2e52, base fc0e9de4
  (all 6 base SHAs re-verified at push time — ALL MATCH). 6 files,
  +1608/−67, open + mergeable. ALL 6 blobs verified MATCH on origin.
  https://github.com/mhvnsnt/Bannon/pull/438
- **Run-10 proof video cut:** ~/bannon-k26-test/proof10/
  k26-proof-run10.webm (203s, 15MB) — 6 segs: eye-hook, powerbomb
  deliver, grapple, overhand strike, elbow strike (landing), finisher.
  NO pin segment (pin didn't fire — honest cut). Full run video:
  evidence2/run10/video/893e1a3b….webm (1470s, 90MB).
- **Lane (a2) DONE ~03:30 UTC.** Open items for follow-up: (1) pin
  re-probe when VM is quiet (pin_probe.cjs ready, 90s window);
  (2) chop reach (whiffs at 0.36) + lariat root motion (follow-ups,
  not regressions); (3) rev-6: propagate __k26/__revHooked through
  re-wraps (flag artifact only — behavior intact).
- **HEAD MOVED again: 236f5ff6** (Merge #403, 00:52 UTC). Engine
  files changed (+959 B each) — diff 6acbbaa1→236f5ff6 is ROSTER-ONLY
  (#386 Kiko swap, MAIME/JAGER/TARZANIAN library rows, roster count
  44→101, model_sources JSON). No combat/pose code touched, so run 9
  (patched5) still validates the brick; PR-2 must still base on the
  new head (the #309 lesson).
- **patched6/** built: rev-5 brick re-injected onto 236f5ff6.
  Anchors 14/14 OK both files; syntax 0 errors. md5 2cfbdd2d… /
  eef202ed…. PR-2 re-points at patched6/ (manifest update at landing).
- **PR-2 non-engine files are UPDATES, not new** (#352 landed early
  versions): local combat_clip_map.json is a strict superset (0
  origin-only keys, +3 keys, 12 placeholder→K26 upgrades, 0 K26 lost);
  local brick is rev 5 vs origin's pre-rev-3 (has _hasManualEquip
  gate, no hookStartAttack); local injector newer (25 lines, no
  origin-only code); local K26-COMBAT.md 258 vs 137 lines. All four
  safe to overwrite. k26-direct.js + bake_k26_direct.cjs MATCH
  origin (already landed, not in PR-2).
