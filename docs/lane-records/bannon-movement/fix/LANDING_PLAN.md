# Landing plan — Bannon movement fix (muse/web-upgrade-movement)

Branch: `muse/web-upgrade-movement`, based on `muse/web-upgrade` (2bf2c80e).
PR target: `muse/web-upgrade`. NO merges (task overrides the MERGE-IT-YOURSELF law).

## State (updated 2026-11-20 ~23:20 by verify+land lane — CORRECTED)

- Canonical brick: `~/workspace/bannon-movement/fix/BANNON_MOVEMENT.js` (v1.0.8,
  combat-live gate — see the v1.0.8 note below; v1.0.7 is superseded).
- Node self-test: 14/14 math/AF/arVPos PASS, 8 wrap checks fail as EXPECTED in
  node (no engine globals). In-browser selfTest 22/22 (v1.0.7 repro).
- *** v1.0.7 STAGING VERDICT IS RAGGED *** — the handoff premise ("nearly
  landable") is WRONG. `repro/v1.0.7/repro_report.json`: staged rag=true/true,
  verdict RAGGED. The STUDIO.clips Proxy did NOT fix the staging knockdown.
  DO NOT LAND v1.0.7 as-is: it ragdolls both fighters before the bell.
- Bisection state (stage-only repros, REPRO_CFG overrides):
  - v1.0.6 full: RAGGED (rag=true/false). v1.0.7 full: RAGGED (true/true).
  - bisect-impulse-off {balance:false, rootFF:0, footPin:false}: CLEAN
    (rag=false/false, 23:06) — rebase ON (69 clips), stiffness ON. So the
    knockdown is in ONE of {impulse balance, root feedforward, foot pin},
    NOT the rebase and NOT stiffness.
  - bisect-footpin-off {footPin:false} only: KILLED at 405.6s (browser
    closed, restart drain) — INCONCLUSIVE, must re-run. Next after that:
    {balance:false} alone, then {rootFF:0} alone, to isolate the culprit.
- *** v1.0.8 BUILT 2026-11-20 ~00:15 (verify+land lane) ***: combat-live gate.
  isMatchLive() now prefers window.__combatLive (engine's "may a body be
  driven at all" signal, false during entrances), falling back to
  __matchLive / gameState / fail-open. stats() reports live gate values.
  Node self-test 14/14 math PASS (8 wrap fails expected in node);
  gate-test.cjs 9/9 PASS (entrance OFF, bell ON, all fallbacks). Injected
  into test-root/ + test-root-wu/ (byte-identical, once each). DO NOT LAND
  until a live stage-only repro of v1.0.8 stages CLEAN.
- BISECTION CHAIN KILLED 00:13 (load): footpin-off crashed (renderer OOM,
  "Target crashed" at 652s); balance-off got NO menu in 29 min (renderer
  starved to ~1.4% CPU — VM load 50 on 4 CPUs: UE5 build + 2 Blender
  renders + select-opt profiling + several Chromes). Rootff-off never
  started. The v1.0.7 singles are MOOT if v1.0.8 verifies CLEAN (the gate
  hole affects all three layers); re-run bisect-chain.sh only if v1.0.8
  still ragdolls (it skips dirs with a report).
- v1.0.8 LIVE VERIFICATION: BLOCKED BY VM SATURATION (2026-11-20 ~00:43).
  Two attempts, both killed: (1) headless-shell run crashed ("Target
  crashed") at ~399s; (2) full-chrome retry (BANNON_CHROMIUM=chromium-1255)
  starved — renderer got 7s CPU in 16 min, no MENU in 810s+. VM load 30-50
  on 4 CPUs (UE5 build + 2 Blender renders + select-opt profiling + several
  Chromes), 152MB RAM free. Both runs' node+chrome killed to free ~800MB.
  Logs: repro/v1.0.8/log-crashed-0023.txt + repro/v1.0.8/log.txt.
  RESUME (next lane, when load is low — check `uptime` first, want 1-min
  load < 10 sustained): run the stage-only verifier detached:
    cd ~/workspace/bannon-movement/fix && nohup setsid env
    NODE_PATH=/home/hatch/workspace/bannon-2k-wireup/harness/node_modules
    BANNON_CHROMIUM=/home/hatch/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome
    REPRO_STAGE_ONLY=1 REPRO_OUT=$PWD/repro/v1.0.8 node repro-nan.cjs
    > repro/v1.0.8/log.txt 2>&1 < /dev/null &
  Then read repro/v1.0.8/repro_report.json — want verdict CLEAN +
  selfTest 22/22 + gate {combatLive:true, gate:true}. If CLEAN: re-capture
  the after-evidence (harness/capture.cjs -> evidence/after-v1.0.8/, move
  the stale evidence/after/ aside first), run harness/analyze.cjs, fill
  the PR table, look-check frames, THEN land per the steps below.
  If v1.0.8 still ragdolls: re-run ./bisect-chain.sh (v1.0.7 singles;
  it skips dirs with a report) to name the layer.
  NOTHING IS LANDED YET. No branch created, no commit, no push, no PR.
  The execution-risk flag never fired (no git/push step was reached).
- WAIT STATUS (2026-11-21 ~03:54 UTC / 22:54 EST, verify lane): waited
  3h05m for a quiet window (1-min load <10 sustained, two consecutive
  checks) — NONE came. Load samples (load-watch.log, 5-min cadence):
  range 2.62–67.26, typical 14–35; sub-10 dips were all SINGLE samples
  (4.39, 7.36, 6.04, 2.62) lasting <2 min before spiking back to 25–35.
  Two VM reboots during the wait (01:18, 03:12 UTC) — lanes relaunch
  within ~5 min of each reboot, so the post-reboot window is too short.
  Current load 45–56 (git pack-objects + 2 Blender renders + Chromes +
  GTA-convert venv setup + misc). Load monitor still running
  (load-watch.sh, samples every 5 min, writes QUIET on two consecutive
  sub-10 samples — restart it after any reboot: it does not survive).
  Prep is DONE and verified: brick v1.0.8 in both test overlays,
  repo worktree clean on muse/web-upgrade @ 2bf2c80e, gitleaks at
  ~/workspace/bannon-build-queue/tools/gitleaks, repro/capture/analyze
  scripts in place, BEFORE_NUMBERS.md read. ESCALATED to parent
  03:54 UTC: threshold unachievable under current lane load — parent
  to decide (keep waiting / relax threshold / coordinate a quiet
  period / defer).
- VERIFY LANE 2 (2026-11-21 ~04:00–04:58 UTC): parent relaxed the
  threshold to load1 <20 on two consecutive checks 5 min apart. Lane 2
  built watch-load-launch.sh (samples every 60s, launches the verifier
  on a qualifying pair, MemAvailable >= 1000 MB gate). 1-min data
  showed dips last ~3-4 min (e.g. 04:28:59–04:32:00), so lane 2
  tightened the rule to a SUSTAINED dip: two checks 3-6 min apart AND
  every sample between them <20 (stricter than two point checks, which
  ignore the middle; a crashed/starved run reports UNKNOWN, never a
  false verdict, so the failure mode is safe). ATTEMPT 04:37: the OLD
  watcher (point-pair rule) fired first, pairing 04:32:00 (9.38) with
  04:37:02 (13.81) ACROSS a 29–43 spike — launch condition was bad.
  The run starved: 11 consecutive 60s EV_TIMEOUTs, no MENU in 19 min,
  Chrome main process got 9s CPU in 19:09 elapsed. Killed 04:56–04:58
  (node + chromes), log preserved as repro/v1.0.8/log-starved-0437.txt.
  LESSON: never launch on a point-pair that spans a spike — the
  sustained rule is the right one. Watcher relaunched 04:58 (pid
  48092, deadline 07:58Z) with the sustained rule + timestamped log
  rotation. Lane 2's own 3h window ends ~07:00 UTC — report back then
  if no window came.
- ATTEMPT 05:19 (verify lane 2): VM REBOOTED ~05:17 UTC (3rd tonight)
  — both watchers died. Load was 5.01 right after boot, so lane 2
  launched the verifier IMMEDIATELY (no watcher wait — the post-reboot
  window is the best there is) at 05:19:11, RAM 193 MB free / 1024 MB
  available. The window closed in ~2 min: load 5 → 14 → 78 as lanes
  relaunched. Run starved (3 EV_TIMEOUTs in 226s), then the renderer
  CRASHED — "Target crashed" from 361s on (OOM: RAM kept dropping as
  lanes relaunched). Killed 05:27, log preserved as
  repro/v1.0.8/log-starved-0437.txt's sibling log-crashed-0519.txt.
  LESSONS: (1) the post-reboot window is a TRAP — load is low but RAM
  gets eaten within minutes by relaunching lanes; (2) RAM gate raised
  to MemAvailable >= 1500 MB. Watcher relaunched 05:28 (pid 5573,
  deadline 08:28Z) with the sustained-dip rule + 1500 MB gate.
  load-watch.sh also restarted after the reboot (pid 2912).
- ATTEMPT 05:44 (verify lane 2): the watcher fired on a GENUINE
  sustained dip — 15.66, 6.42, 2.71, 13.64 over 05:41:43–05:44:43, RAM
  2.38 GB at launch. Best launch conditions of the night. STILL
  STARVED: 5 EV_TIMEOUTs by 474s, no MENU, load back to 40.74, RAM
  down to 1068 MB available, node itself at 0.3% CPU (node's own
  event loop starved — one menu iteration took 180s instead of 65s).
  Killed 05:53, log preserved as repro/v1.0.8/log-starved-0544.txt.
- VERDICT AFTER 3 ATTEMPTS (lane 2, 05:53 UTC): the opportunistic-
  window approach DOES NOT WORK under the current load regime.
  Dips last 3-4 min; the run needs 7-11 min; every launch's dip
  breaks mid-boot. Load is 30-45 sustained with ~15 lanes; RAM
  crunches coincide with dips (lanes wake, eat RAM, spike load).
  RECOMMENDATION: a COORDINATED QUIET PERIOD (~15 min, heavy lanes
  pause) is the only viable path to a live verification — or defer
  to a quieter time (early morning as lanes finish). Watcher NOT
  running (lane 2 stopped it deliberately — no unmonitored launches
  after the lane ends). load-watch.sh still running. All prep
  intact: brick v1.0.8 in both overlays, worktree clean @ 2bf2c80e,
  repro/capture/analyze scripts in place. NOTHING LANDED. No branch,
  no commit, no push, no PR. Logs: repro/v1.0.8/log-starved-0437.txt,
  log-crashed-0519.txt, log-starved-0544.txt; watch-load-launch.sh +
  watch-launch.log (60s samples) in fix/.
- ATTEMPT 4 (quiet-window lane, 2026-11-21 11:54 UTC): watcher fired on a
  genuine sustained dip (8.83/14.74/14.11/7.20, memavail 5.6 GB) — and the
  run COMPLETED in 653.5s, the first completion. VERDICT: RAGGED
  (staged rag=true/true) — v1.0.8 does NOT fix the staging knockdown.
  selfTest 22/22 PASS, gate {combatLive:true, gate:true} PASS. menuAt
  410s, selectAt 551s, fightAt 599.8s, COMBAT LIVE 622s, STAGE 625.6s.
  Stats: launchClamps 0, teleports 0, govClamps 11, rebased 51, errs 0.
  NOTE: the run completed DESPITE load spiking to 22 mid-run — runs DO
  complete under load if given ~11 min; the earlier "starved, never
  completes" framing was partly the lanes killing runs at 9-19 min.
- GATE ANALYSIS (code-read, 2026-11-21 ~12:10 UTC): H1 (gate fails open
  during the entrance) is REFUTED. Engine sets S.combat='NONE' at match
  start (overlay line 64155); combatActive() is false until PRE_BELL/
  OFFICIAL (64206); __combatLive=false during the entrance (15761-65);
  all three suspect layers are gated on isMatchLive() in the brick
  (lines 881-883). H2 STANDS: the knockdown happens in the seconds AFTER
  the bell, before the stage read (3.6s wall in attempt 4). Prime
  suspect: STALE STATE accumulated UNGATED during the entrance —
  f._mvRootV (smoothed root velocity) updates every frame regardless of
  inMatch (brick lines 849-857), so at bell time rootFF blends the
  pelvis toward stale entrance-slide velocity; footPin anchors may be
  similarly stale. The near-zero clamp counts (govClamps 11 vs 470-2626
  in v1.0.7 RAGGED runs) say this is a QUIET TIP-OVER, not a throw.
  Likely fix is v1.0.9 (reset rv + foot anchors on the gate transition),
  NOT a gate rework — but the bisect names the layer first.
- BISECT CHAIN RUNNING (2026-11-21 ~12:10 UTC, quiet-window lane):
  ./bisect-chain.sh on the v1.0.8 overlays — footpin-off, balance-off,
  rootff-off singles, sequential, ~11 min each. Log: repro/bisect-chain.log.
  (Old chain log preserved as repro/bisect-chain-prev-1208.log.)
  RESULTS SO FAR: footpin-off RAGGED (rag=true/true, menuAt 441.8s,
  selectAt 658.1s, fightAt 780.2s, STAGE 1064.1s) — footPin is NOT the
  sole culprit. Report RECONSTRUCTED from log.txt (see RECONSTRUCTED.txt
  in that dir — stats evals froze under load 30+, node killed after the
  staged string was known; cfgEcho unverified, override rests on the
  proven addInitScript mechanism). balance-off: NO VERDICT — renderer
  OOM-crashed ("Target crashed" 981.8s, MENU NOT REACHED 1098.8s;
  memavail ~1.9G, 2 Blender renders + K26Decode active). Chain PAUSED
  ~13:00 UTC for RAM: memavail swings 1.5-3.9 GB in minutes (4 Blender
  renders from other lanes). RELAUNCH when memavail >= 3000 MB sustained
  + load1 < 20: ./bisect-chain.sh resumes (skips footpin-off via its
  report; balance-off + rootff-off still to run).
  NODE_MODULES DELETED (2026-11-21 ~13:00-13:36 UTC): a disk-clear lane
  deleted bannon-2k-wireup/harness/node_modules — the 13:36 chain
  relaunch failed instantly on both runs (Cannot find module
  'playwright', EXIT:1 in ~2s). FIXED: bisect-chain.sh now uses
  NODE_PATH=.pw-tmp/node_modules (Playwright 1.55.0) + explicit
  BANNON_CHROMIUM=chromium-1255 (smoke-tested: launch OK 13:43 UTC).
  WARNING: watch-load-launch.sh still points NODE_PATH at the dead
  bannon-2k-wireup path — update it the same way before any reuse.
  The .pw-tmp copy is also a disk-clear target; if it vanishes, the
  fallback is npm install in bannon-2k-wireup/harness (package.json
  pins playwright ^1.65.1, PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD=1).
  balance-off OOM-CRASHED A SECOND TIME (2026-11-21 ~13:55 UTC,
  "Target crashed" 555.6s, memavail cratered to ~1.9G; 3 Blender
  renders active). Chain killed by the lane before rootff-off started.
  Bisect stands: footpin-off RAGGED, balance-off NO VERDICT (2x OOM),
  rootff-off NOT RUN. Both singles + job (b) await a real window; the
  lane pivoted to job (b) (run-job-b.sh, resilient 5-step driver) at
  ~13:57 UTC. If job (b) also OOM-crashes, the machine cannot do Chrome
  work until the Blender/render wave passes or lanes pause.
- REPLACEMENT LANE (2026-11-21 ~14:45 UTC): the first quiet-window lane
  died at ~14:42 UTC on a daemon restart ("no live runtime handle or
  restart checkpoint"). Resumed from state, not from zero:
  (a) v1.0.8 verify is DONE — attempt 4 (11:54Z) completed, VERDICT
  RAGGED, selfTest 22/22, gate {combatLive:true, gate:true}. NO LANDING
  (needs CLEAN). Bisect stands: footpin-off RAGGED, balance-off NO
  VERDICT (2x OOM), rootff-off NOT RUN.
  (b) Job (b): probe_killswitch PASSED rc=0 (14:27Z, RAW_2K ready, bowl
  transform correct, kill-switch fallback + re-enable work, errors []);
  probe_raw was killed mid-run at the restart (only "[probe] gameState:
  menu" logged); captures not started.
  RESUME ACTIONS: watch-load-launch.sh NODE_PATH fixed to .pw-tmp
  (bannon-2k-wireup copy deleted by a disk-clear lane); run-job-b.sh
  made resumable (skips steps whose log shows EXIT:0); wait-relaunch-
  chain.sh relaunched 14:57Z (pid 81978, deadline ~17:57Z, 3GB RAM
  gate); new wait-job-b.sh launched 15:05Z (pid 84553, deadline
  18:05Z) — gates job (b) on the bisect chain finishing first, then
  a load<20 + mem>=1.5GB window. BUG CAUGHT 15:02Z: the first
  wait-job-b version grepped bare "CHAIN DONE", which matches the
  STALE 13:36:57 line from the failed playwright-missing run — killed
  before it could fire; gate now requires the CHAIN DONE line to come
  after the latest chain-run start (or the rootff report to exist).
  V2 playtest lane coordination: their workdir shows NO v1.0.8 test
  yet (local runs died on ERR_BLOCKED_BY_CLIENT; they pivoted to
  running on the VM, vm-run1/). No duplicate verification.
- SECOND REPLACEMENT LANE (2026-11-21 ~16:20 UTC): the first replacement
  died ~15:57 UTC on a SECOND daemon restart; the VM also rebooted
  (~16:13 UTC, up 2 min at check). All waiters dead on arrival (pids
  81978/84553 gone, no chain/job-b/watcher procs). Resumed from state:
  v1.0.8 verify CONFIRMED DONE from repro/v1.0.8/repro_report.json
  (RAGGED, selfTest 22/22) — watch-load-launch.sh NOT relaunched, its
  target job is complete; the pending work is the bisect chain
  (balance-off + rootff-off) + job (b). Relaunched 16:20Z:
  load-watch.sh (pid 5402), wait-relaunch-chain.sh (pid 5414,
  deadline 19:20:27Z, 3GB RAM gate), wait-job-b.sh (pid 5432,
  deadline 19:20:28Z, gated on chain done + 1.5GB). Conditions at
  relaunch: load1 24.99, memavail 2.2 GB — no window; 3+ Blender
  renders already relaunched post-reboot (mangle, creator-koc2,
  koc2-moveside). .pw-tmp/node_modules intact; chromium-1255 intact.
  V2 playtest lane: local log stale 13:38Z, vm-run1 log 14:42Z — they
  run on the VM, no overlap with this lane's stage-only repro +
  PR #209 probes. No duplicate verification.
  FALSE-POSITIVE KILL 16:33Z: the relaunched chain waiter got 3 good
  samples (load 3.86/2.17/15.82, mem 3.4/3.7/3.0 GB) — then exited on
  its own "chain already running" guard, which pgrep-matched the
  MONITORING exec's cmdline (it contained 'bisect-chain.log' from a
  tail command). Window lost; load back to 24 by 16:36Z. FIXED:
  both waiters' guards now match the script filename only
  ('bisect-chain.sh' / 'run-job-b.sh'), and monitoring checks use the
  bracket trick. Chain waiter + job-b waiter relaunched 16:38Z
  (pids 13239/13260, deadlines 19:38:42Z/19:38:43Z). Conditions at
  relaunch: load1 7.82, memavail 4.2 GB — a window was forming.
  BISECT RESULT 17:04Z — balance-off VERDICT: CLEAN (staged
  rag=false/false, menuAt 1060s, selectAt 1141.8s, fightAt 1253.5s,
  STAGE 1264.7s, REPRO DONE 1319.8s, EXIT:0; cfgEcho confirms
  balance:false with rebase/stiffness/rootFF/footPin on; selfTest
  22/22; govClamps 18, launchClamps 0, teleports 0, errs 0).
  THE BISECT NAMES THE LAYER: impulse-balance is the culprit —
  footpin-off RAGGED, balance-off CLEAN. (The run looked starved
  for 17 min — 12 EV_TIMEOUTs, no MENU until 1060s — then a load
  dip to 3.69 let it through; the lesson holds: do not kill early.)
  Rootff-off started 17:04:35 (node 22416) to complete the set;
  chain will write CHAIN DONE, then wait-job-b.sh fires job (b).
  BISECT COMPLETE 17:25Z — rootff-off VERDICT: CLEAN (staged
  rag=false/false, menuAt 733s, selectAt 884.7s, fightAt 928.4s,
  REPRO DONE 1110.4s, EXIT:0; cfgEcho confirms rootFF:0 with
  balance/footPin on; selfTest 22/22; govClamps 44, launchClamps 0,
  teleports 0, errs 0). CHAIN DONE 17:25:00. FINAL BISECT:
  v1.0.8 full RAGGED, footpin-off RAGGED, balance-off CLEAN,
  rootff-off CLEAN. The knockdown needs BOTH impulse-balance AND
  root feedforward — removing either one stages clean. So the
  v1.0.9 fix must cover both layers (stale _mvRootV + stale
  balance support), not one. Job (b) waiter passed its chain-done
  gate at 17:25:01 and is now waiting on a load<20 + mem>=1.5GB
  window (deadline 19:38:43Z).
  JOB (b) 17:30Z — waiter fired (load 5.27/2.72, mem 2.98/3.03 GB),
  run-job-b.sh launched (pid 30380). probe_killswitch SKIP (already
  EXIT:0). probe_raw PASSED EXIT:0 17:47:04Z — RAW_2K ready:true,
  attached:true at t+10s (arstadium00029 + arfloor00062 ready,
  texmap:true). capture_raw started 17:47:04, brick present, but a
  VM REBOOT ~18:14-18:15Z (3rd today) killed the driver + capture
  mid-run with no EXIT line. Bisect reports + both probe EXIT:0s
  survive on disk. Relaunched 18:20Z: load-watch.sh (pid 5898) +
  wait-job-b.sh (pid 5913, deadline 21:20:24Z) — chain-done gate
  passes immediately (rootff report exists); the resumable driver
  will skip both probes and run capture_raw → capture_nxt →
  capture_baseline on the next window. .pw-tmp + chromium-1255
  intact after the reboot.
  JOB (b) RELAUNCH 18:29Z — waiter fired (load 4.75/2.12, mem
  2.41/1.64 GB); both probes SKIP (EXIT:0). capture_raw 2nd attempt
  HUNG: 32 min, zero output past the header — a bare page.evaluate
  in capture_2k_arenas.cjs's G() has NO timeout, so one hung eval
  froze the run past every budget (max possible if evals resolved:
  ~26 min). Killed node 9567 19:02Z (SIGTERM sufficed); driver
  recorded capture_raw EXIT:1 and advanced to capture_nxt (node
  21194, 19:02:16Z). PATCHED the harness first (same file): G()
  now races each eval against a 60 s timeout returning the string
  'undefined' (safe for all callers — see the comment in the file);
  capture_nxt + capture_baseline run with the patch. RAW shots
  still owed (a future run-job-b.sh re-run retries capture_raw —
  EXIT:1 is not skipped).
  capture_nxt 19:02–19:23Z: 2/3 SHOTS DONE + LOOK-CHECKED — wide (19:20)
  + ring (19:23), both 2.0 MB, NXT_2K ready:true attached:true
  texmap:true, 318 meshes. The shots ARE the real NXT 2K arena: the ring
  apron reads "NXT 2K" repeatedly, gold stage + truss + big screen
  behind, crowd blocks in the stands. Bowl shot missing. DAEMON
  RESTART ~19:23–19:29Z killed the driver (9560) + node (21194) +
  load-watch (5898) mid-run — NO reboot (uptime 1:15 → boot 18:14Z,
  the known reboot), no OOM in dmesg; my own poll exec was interrupted
  in the same window. No EXIT recorded for capture_nxt, so the driver
  re-runs it. WAITERS RELAUNCHED 19:30:40Z: wait-job-b.sh pid 31583
  (deadline 22:30:40Z) + load-watch.sh pid 31643; on the next window
  (3× load<20 + mem≥1500 MB) the driver re-runs capture_raw →
  capture_nxt → capture_baseline.
  WAITER FALSE-POSITIVE 19:35:41Z (MY FAULT): the relaunched waiter
  hit 3 good samples (load 4.83, mem 3.8 GB) but exited "job-b
  already running" — its unanchored pgrep -f 'run-job-b.sh' matched
  MY OWN monitoring exec, whose cmdline contained the filename as a
  literal (my poll used unbracketed 'run-job-b.sh'). HARDENED the
  guard to the anchored exact cmdline '^/bin/bash \./run-job-b\.sh$'
  (regex-tested: matches the driver, rejects monitoring shells) and
  relaunched the waiter 19:36:08Z (pid 33608, deadline 22:36:08Z).
  LESSON: bracket the driver name in EVERY monitoring command
  ('run-job-[b].sh'), never the literal filename.
  JOB B DONE 20:01:25Z — ALL 5 STEPS EXIT:0. Waiter fired 19:38:09Z
  (load 13.51, mem 3.67 GB). capture_raw RETRY PASSED 19:43:16Z
  (patched G() — 5 min, all 3 shots, RAW_2K ready/attached/texmap,
  arstadium00029 + arfloor00062, 459 meshes). capture_nxt PASSED
  19:53:53Z (all 3 incl. the bowl). capture_baseline PASSED
  20:01:25Z (2 BUC shots, is2K:false, 289 meshes). LOOK-CHECKED all
  6 new shots: RAW wide (red stage accents, real RAW set), RAW bowl
  (full arena bowl + "RAW 2K" apron), NXT bowl (gold stage + "NXT
  2K" apron), baseline (plain procedural BUC with gold "BUC" sign —
  the control that proves the 2K shots are real 2K geometry).
  CAVEAT: entrance screens render BLACK (no video in harness) and
  some white crumpled-looking set geometry floats near the stages
  (untextured/misplaced set dressing) — arenas load/attach/brand
  correctly; the dressing is a follow-up, not a verification fail.
  capture_2k.json: 16 shot records, 14 distinct PNGs on disk (NXT
  wide/ring recorded twice — killed run + re-run, same files).
- *** v1.0.9 BUILT 2026-11-21 ~21:43 UTC (fix lane 7a20a524) ***:
  GATE-TRANSITION RESET, covering BOTH bisect layers. On the false->true
  combat-gate edge, per fighter: _mvRootV zeroed (it tracked the entrance
  slide all through the gate-closed window, below the 10 m/s teleport
  threshold, so at the bell rootFF blended the pelvis toward stale
  entrance velocity), _mvSup dropped (re-seeds from the live feet on the
  next balance frame; it otherwise persists across matches), and a
  1000 ms settle window (CFG.settleMs) opens in which impulseBalance
  uses the CURRENT support point only — no velocity prediction on the
  still-sliding entrance support. FootPin untouched (footpin-off still
  ragdolled — not implicated). Node tests: selfTest 19/19 math PASS
  (14 original + 5 new gate-reset checks; 8 wrap fails expected in
  node), gate-test 9/9 PASS. Brick injected into test-root/ +
  test-root-wu/ (byte-identical, once each). ST.gateResets counted in
  stats(). LIVE VERIFICATION LAUNCHED 21:46:52Z (node 47821, load1
  8.42, memavail 2.57 GB): stage-only repro, repro/v1.0.9/. VERDICT
  BAR: CLEAN on the full build (selfTest 27/27 in-browser — 22 + 5
  new — + gate {combatLive:true, gate:true}); RAGGED or UNKNOWN =
  NO LANDING, diagnose from the report + log. NOTE: the worktree
  repo/ is on STALE web-upgrade @ 2bf2c80e — the base has since
  moved (#221 + #246 merged, head e49bde1b per parent). At landing
  time, fetch + re-checkout current web-upgrade BEFORE injecting, or
  the PR lands against a stale base and conflicts.
- *** v1.0.9 LIVE VERDICT: RAGGED (2026-11-21 21:54 UTC) — NO LANDING ***
  repro/v1.0.9/repro_report.json: menuAt 296.3, selectAt 374.5, fightAt
  425.4, COMBAT LIVE 445.3, STAGE 447.7, staged rag=true/true. selfTest
  27/27 PASS in-browser (22 + 5 new), gate {combatLive:true, gate:true},
  cfgEcho confirms settleMs:1000 + v1.0.9 brick. gateResets: 2 — the
  edge reset FIRED for both fighters. govClamps 64 (higher than v1.0.8's
  11, balance-off's 18, rootff-off's 44), teleports 0, launchClamps 0,
  errs 0, badVals 0. CONCLUSION: the stale-state hypothesis is REFUTED
  as implemented — zeroing _mvRootV + dropping _mvSup + the settle
  window at the bell does NOT stop the knockdown. The "reset fired too
  early" escape is also closed: the engine sets __combatLive from
  BANNON_PHASE.combatActive() EVERY FRAME (overlay lines 15760-65), so
  the gate was closed through the entrance and the reset fired at the
  bell, once per fighter. The knockdown is a LIVE post-bell interaction
  of balance + rootFF with FRESH state, inside ~2.4s of the bell.
  DIAGNOSIS PROBE LAUNCHED 21:59Z (node 56652, probe-knockdown.cjs,
  repro/probe-v109/): same boot + P2 freeze, samples gate + both
  fighters every 2s from FIGHT through 20s past combat-live (ragdoll,
  state, x/z, rv, af, pelvis Y/vel, feet Y, pelvis-support distance,
  gov/teleports/gateResets), then stages + verdicts. It discriminates:
  order-fight (rootFF setLinvel overwriting balance impulses),
  standup-pose (pelvis far from support at the bell), P1-AI attack.
  DO NOT build v1.0.10 until the probe names the mechanism.
- *** PROBE #1 RESULT (2026-11-21 22:12 UTC, repro/probe-v109/) ***:
  STAGE rag=true/false (only P1 ragdolled this run — nondeterministic
  between runs), mvStats gov 227 / tel 2 / gr 2. Only 4 samples (node-
  side evals 3-7s apart under load; the bell window was missed — first
  sample 26.7s after FIGHT, combat already live). SMOKING GUN'S SHAPE:
  pelvis-to-support distance supD 3.88m (f0, ragdolled) and 3.67m (f1,
  STANDING, rag=false) — the _arV feet are ~3.7m from the pelvis even
  for a standing fighter; f1's left foot 0.41m above the floor, f0's
  0.15m below it. Standing f1's pelvis Rapier body moving at 4.4 m/s
  horizontally. Samples identical across 10s wall (sim frozen by load).
  HYPOTHESIS F (fits ALL evidence incl. the bisect): the _arV foot
  positions are NOT the feet's world positions (lagging/stale after the
  entrance teleports, or frame-mismatched), so impulseBalance computes
  a PHANTOM support ~3.7m away and shoves the pelvis toward it at up
  to 1 m/s dv/frame while the legs take the opposite impulse; rootFF
  holds the pelvis (rv=0 while standing) so the legs leave from under
  the body and it tips. balance-off CLEAN (no phantom shove), rootff-
  off CLEAN (pelvis free to follow the shove, no split), footpin-off
  RAGGED (pin irrelevant). Engine facts (test-root source): _arV is
  the active-ragdoll Verlet skeleton, motored toward animJoint() and
  re-synced from Rapier bodies each stepAR (0.26m/frame rate limit in
  the 0.26-1.0m band, snap if >=1.0m); re-seed only if the PELVIS is
  >2.0m from animJoint pelvis (feet can lag metres without reseeding).
  PROBE #2 (probe2-knockdown.cjs) records FULL positions (x,y,z) for
  _arV feet/pelvis + Rapier pelvis + animJoint pelvis/feet + J pelvis
  via a PAGE-SIDE 500ms recorder (window.__probeLog) — catches the
  bell window despite starvation. VM REBOOTED ~22:13-22:14Z (uptime
  reset); memavail cratered to 1.17GB (Blender wave) — probe #2 NOT
  launched directly. WAITER wait-probe2.sh running (pid 11586,
  deadline 01:26:48Z): fires on 3 consecutive 60s samples load1<20 +
  memavail>=2500MB, launches probe2 into repro/probe2-v109/.
  V1.0.10 CANDIDATE (draft only, do not build until probe #2 lands):
  support-validation guard in impulseBalance — skip the impulse when
  the support point is implausibly far from the pelvis (>1.5m; legit
  max ~1.3m in a slide, phantom ~3.7m), same class as the badVal
  guards (never feed a poisoned body).
- *** OVERLAY BREAKAGE + VM MOVE (2026-11-21 ~23:05-23:20Z, 2026-11-22
  ~00:00Z) ***: local quiet window NEVER came — memavail sawtoothed
  0.96-2.6GB under 8 Blender renders (KoC2 full-color batch re-running
  to ~01:55Z per MEMORY.md). Waiter still running (pid 19853, deadline
  01:54:31Z, relaxed rule 2x load1<30 + memavail>=2.2GB) as a backup.
  ~23:18Z the bannon-upgrade landing lane EMPTIED ~/workspace/
  bannon-upgrade/ (working tree deleted; .git intact @ 945cd423) — ALL
  test-root symlinks dangled (assets, node_modules/rapier, src) and
  test-root-wu's node_modules too. RECOVERY 23:57Z: both overlays
  re-pointed — assets/src/roster.json/index.html -> repo/ (web-upgrade
  @ 2bf2c80e, 2.2GB assets; BANNON_rigged.glb + VIPER.glb +
  bannon_ring.glb verified present), node_modules ->
  fix/recovered/node_modules (rapier 0.14.0 reinstalled via npm:
  rapier.es.js 2,059,628 B + rapier_wasm3d_bg.wasm 1,439,831 B).
  HTML is self-contained (0 refs to roster.json / src/modules) — only
  assets/ + rapier are runtime deps. Full `git archive` restore
  ABANDONED (starved: 116MB pack-read in 8.5 min, 0 files out, load
  37). BASE-MIX NOTE: playability HTML (945cd423) + web-upgrade assets
  (2bf2c80e); the 200MB asset delta is JOEMASHUPS mod GLBs the default
  fight never loads. VM MOVE: Oracle VM quiet (load 0.85-4.58, 11.2GB
  avail, 38GB disk), node v22.23.5 + playwright 1.55.0
  (/home/ubuntu/bannon-scale-probe/node_modules) + chromium-1200
  (chrome-linux64/chrome, v143.0.7499.4, launch VERIFIED). Small files
  rsynced (HTMLs byte-identical, rapier, probe2 + repro-nan) to
  /home/ubuntu/bannon-movement-probe/. ASSETS RSYNC (2.2GB, repo/assets
  -> VM test-root/assets/) LAUNCHED 2026-11-22 ~00:00Z background
  (proc_ad923b13f3e2, no -z, --partial); tunnel ~430KB/s -> ETA
  20-90 min. NEXT: when rsync completes, run probe2 ON THE VM
  (REPRO_ROOT=/home/ubuntu/bannon-movement-probe/test-root,
  REPRO_OUT=/home/ubuntu/bannon-movement-probe/repro/probe2-v109,
  NODE_PATH=/home/ubuntu/bannon-scale-probe/node_modules,
  BANNON_CHROMIUM=/home/ubuntu/.cache/ms-playwright/chromium-1200/
  chrome-linux64/chrome), detached; retrieve probe_report.json.
  CLEANUP: fix/recovered/npm-rapier/ is scratch — delete after the VM
  run; keep fix/recovered/node_modules/ while overlays point at it.
  LOCAL PROBE2 ATTEMPT 00:05Z (repro/probe2-v109/): waiter fired
  00:05:43Z (load 20.24, mem 2.65GB) on the REPAIRED overlay — log
  log-partial-0005-reboot-killed.txt: 5x EV_TIMEOUT under load, then
  MENU at 620.6s (vs 296s for v1.0.9 — heavier load + rsync contention
  doubled boot). KILLED by a LOCAL VM REBOOT ~00:16-00:17Z (uptime
  reset) before select/fight — NO probe data, but the repaired overlay
  PROVES it boots to the menu. The earlier 23:47Z attempt failed
  MENU NOT REACHED at 342.8s on the BROKEN overlay (log-failed-2347-
  broken-overlay.txt). ASSETS RSYNC interrupted by the same reboot at
  1,023MB/2.2GB (64 files) — RESUMED 00:17Z (proc_44a540e9d02a,
  --partial delta-transfer). Waiter relaunched 00:17:52Z (pid 2273,
  deadline 03:17:52Z) as backup. VM load 0.66, quiet.
  RUNTIME RESTART #2 ~00:34Z killed the rsync resume at 2.1GB/2.2GB
  (broken pipe in moves/datasets/) AND the local probe2 (00:20:54
  launch — log-partial-0020-restart-killed.txt: 7x EV_TIMEOUT, NO menu
  by 835.6s; setsid nohup does NOT survive runtime restarts, AGENTS.md
  confirmed again). RSYNC RESUME-2 COMPLETED 00:37Z in 74s (sent
  111MB, total 2,254,121,928 B, vendor/pp last) — VM overlay COMPLETE.
  *** VM PROBE2 LAUNCHED 2026-11-22 ~00:37Z (pid 1085087) ***:
  /home/ubuntu/bannon-movement-probe/, REPRO_ROOT=.../test-root,
  REPRO_OUT=.../repro/probe2-v109, REPRO_PORT=8941,
  NODE_PATH=/home/ubuntu/bannon-scale-probe/node_modules (playwright
  1.55.0), BANNON_CHROMIUM=chromium-1200/chrome-linux64/chrome.
  VM probe is immune to local runtime restarts (separate machine).
  Local waiter relaunched 00:36:09Z (deadline 03:36:09Z); memavail
  spiked to 5.68GB post-restart — a local launch may race the VM run.
  Retrieve: rsync/scp .../repro/probe2-v109/probe_report.json +
  log.txt back to fix/repro/probe2-v109-vm/.
- *** PROBE #2 RESULT (2026-11-22 ~00:40Z, VM run, repro/probe2-v109-vm/)
  ***: COMPLETED in 110s (menu 34.8, select 42.4, fight 57.3, COMBAT
  LIVE 87.3, STAGE 108.3, staged rag=false/false, verdict CLEAN — BUT
  the CLEAN is a TIMING ARTIFACT: probe2 stages 20s after the bell and
  the fighters got up at t=100.6s, before the stage). 39 full-XYZ
  records. MECHANISM NAMED: the _arV skeleton FREEZES while the fighter
  is ragdolled (engine does not maintain it in ragdoll mode) — _arV
  feet/pelvis IDENTICAL at seed values (x~+/-2.2, z~0) from t=58.3 to
  t=99.8 while the anim/Rapier body is at the real ring position
  (x~+/-3.2, z~-2.2); pelvis-to-support ~5.9 m. Feet START far and stay
  far — Fix B signature (no near-to-far divergence, no Fix A). Both
  fighters rag=true from the entrance through +13s, getup at +13.3s.
  gateResets 3 (v1.0.9 reset fired — but it drops _mvSup while the
  CURRENT support re-seeds from the same frozen feet, so it cannot
  help). govClamps 1442, teleports 21, launchClamps 21. selfTest 27/27,
  gate OK, cfgEcho v1.0.9. HYPOTHESIS F CONFIRMED.
- *** v1.0.10 BUILT (2026-11-22 ~00:50Z, Fix B ONLY) ***: support-
  validation guard in impulseBalance — skip the impulse when the _arV
  support midpoint is > CFG.supMaxDist (1.5 m) from the live Rapier
  pelvis; log badVal 'balance-support-far', count ST.supSkips, drop
  _mvSup. 3 new selfTest checks (30 total). Node: 22/22 math PASS
  (8 wrap fails expected), gate-test 9/9 PASS. Injected into test-root
  + test-root-wu (byte-identical, once each). VM REPRO (repro-nan.cjs
  stage-only, ~00:55Z): CLEAN, staged rag=false/false AT the bell
  (61.8s, 0s stage latency on the fast VM), selfTest 30/30, gate OK,
  cfgEcho supMaxDist:1.5. CAVEAT: supSkips=0 — the guard NEVER fired,
  so the phantom did not appear in that run (nondeterministic) and the
  CLEAN does NOT prove the fix. govClamps 380, teleports 21 (violent
  physics, standing at stage). PROOF RUN: probe2 with v1.0.10 launched
  on the VM ~00:57Z (pid 1087737, repro/probe2-v1010) — the harness
  that caught the phantom with v1.0.9. Bar: phantom appears (frozen
  _arV in samples) + supSkips > 0 + fighters recover (or never go
  down). If the phantom does not appear, re-run until it does.
- *** FIX B REFUTED + v1.0.11 BUILT (2026-11-22 ~01:15-01:30Z) ***:
  probe2/v1.0.10 (66 records) + 2 loaded runs B (31) + C (15): ALL
  CLEAN, but supSkips=0 in ALL FOUR v1.0.10 VM runs — the guard NEVER
  fired. Root-cause analysis: _arV is synced FROM Rapier (arPel ===
  rapPel, mean diff 0-2.4 cm over 128 samples with both present; max
  0.6 m) — so the _arV feet and the Rapier pelvis are ALWAYS coherent
  when both exist, and the guard's supD can never reach 1.5 m. The
  "phantom" (arFeet vs animPel, 3-9 m) is an ANIMATION desync, not
  what the guard measures. Hypothesis F AS IMPLEMENTED is refuted;
  the v1.0.10 CLEANs are nondeterminism (the freeze is timing-
  dependent), NOT proof. The REAL mechanism is the ORDER-FIGHT
  (refined Hypothesis A, confirmed in code): postUpdate ran
  impulseBalance FIRST (pelvis += dv toward support) then rootFF
  SECOND (pelB.setLinvel OVERWRITES velocity, blending 40% x af
  toward rv) — rootFF wiped 40% of balance's impulse every frame, the
  pelvis could never close the error, balance fired max impulses
  forever, legs took the opposite impulses, tip-over. Fits the bisect
  (needs BOTH layers). v1.0.11 = Fix A1: rootFF BEFORE impulseBalance
  (balance's impulse is the final word each frame); footPin stays
  last; Fix B guard RETAINED as a safety net. Node: 22/22 math + 9/9
  gate PASS. Injected both overlays. VM REPRO v1.0.11 (~01:38Z):
  CLEAN (rag=false/false, 0.1s stage), selfTest 30/30 (verify in
  report), gate OK — AND physics much calmer: govClamps 21 (vs
  v1.0.10's 380), teleports 2 (vs 21). 2 more VM repros launched
  (B/C, pids 1092027/1092205) to confirm the calm pattern. LOCAL
  REPRO v1.0.11 (pid 32278, 01:36Z) CRASHED: renderer OOM ("Target
  crashed" from 568s, memavail 1.64GB, load 27) — no verdict, log
  preserved (log-crashed-0136-oom.txt). Local waiter relaunched
  (wait-repro-v1011.sh, pid ~01:48Z, deadline 04:48Z) for a post-
  KoC2-batch window — the local machine is the DECISIVE test (it
  reproduces RAGGED consistently for v1.0.8/v1.0.9). NOTE 02:38Z:
  web-upgrade head is now 9270efa3 (merge of PR #279 packs landing) —
  repo/ (@ 2bf2c80e) is well behind; landing must fetch + re-checkout
  the CURRENT head first.
- v1.0.11 VM VERIFICATION (~02:00-02:10Z, 4/4 CLEAN): repro A/B/C all
  CLEAN, selfTest 30/30, gate OK, gateResets 2, errs 0, supSkips 0
  (gov 21/164/89, tel 2/10/6). probe2 (70 records) CLEAN — KEY
  MECHANISM DATUM: BOTH fighters ragdolled 38.7-58.0s (entrance) and
  GOT UP at t=58.0, 5.4s BEFORE the bell (63.4s); v1.0.9 stayed
  ragdolled 13s PAST the bell (getup t=100.6). The reorder lets the
  getup complete during the entrance — the layers no longer fight the
  recovery. max supD vs rapPel 1.40 m (closest the guard has come to
  firing; still no fire). Reports: repro/v1.0.11-vm/, v1.0.11-b/,
  v1.0.11-c/, probe2-v1011-vm/ (probe_report.json).
- LOCAL WAITER relaunched 01:59:52Z (pid 38909, deadline 04:59:52Z).
  The 01:48Z waiter exited at 01:49 because its guard saw the old
  crashed repro still alive (killed 01:50Z) — relaunch after a kill.
  Memavail still 1.3-1.7GB at 02:08Z (Blender renders running) —
  no window yet.
- LOCAL REPRO v1.0.11 #2 (pid 18878, launched 03:02:18Z, load 9.56,
  mem 2.67GB) — CRASHED AGAIN on renderer OOM ("Target crashed" from
  1018.8s; 7x EV_TIMEOUT, NO MENU reached; memavail fell to 1.26GB
  mid-run). Log preserved (log-crashed-0302-oom.txt). The local
  machine CANNOT run the browser reliably right now (2 OOM crashes,
  memavail sawtooths 0.7-3.1GB under other lanes' Blender renders).
  VM evidence stands as the verification: 4/4 CLEAN + the getup-
  before-bell mechanism datum. The local decisive test is BLOCKED
  BY MACHINE LOAD, not by the fix. DO NOT relaunch the local waiter
  until the render lanes wind down; the VM is the verification path.
  v1.0.11 LANDING DECISION: VM-verified (4/4 CLEAN, selfTest 30/30,
  gate OK, mechanism datum) — landing is the parent's call given
  the local test is load-blocked, not failed.
  teleports=0; RAGGED runs have launchClamps 2/30/61, teleports 4/3/14,
  govClamps 470/817/2626 (vs 420/580 clean). Full-brick runs throw bodies
  out of the ring at >12 m/s BEFORE staging. Prime suspects in code order:
  footPin (pins shins to stale anchors across teleports/entrance slide —
  feet SHOULD slide in ZONE_SLIDE_IN_A; pin skips no entrance state),
  impulseBalance (1 m/s dv/frame toward support; wrong/stale support =
  sustained shove + opposite leg impulses), rootFF (blends pelvis to
  smoothed root vel; teleport guard may miss slow entrance drift).
- *** MATCH-GATE HOLE (found 2026-11-20 ~23:35, engine source) ***: the
  v1.0.5 "match gate" does NOT protect the entrance. The engine sets
  `window.__matchLive = (gameState==='fight')` every frame, but startFight
  sets gameState='fight' BEFORE the entrance fires (400ms timer) and before
  startRound/the bell — the engine's own comment (test-root line ~15750):
  "'fight' means 'this match will eventually contain a fight', not 'combat
  may execute now'". The engine gates INPUT + AI on `window.__combatLive`
  (BANNON_PHASE.combatActive()) instead, and holds them during entrances
  because they "must not touch a body during an entrance". The brick's
  physics layers run through the whole ~35s entrance window (FIGHT state
  -> combat live), fighting the entrance choreography (incl. the
  ZONE_SLIDE_IN_A slide, where feet must slide and the body is low).
  The repro stages AFTER combatActive() — so rag=true/true at staging
  means the knockdown happened DURING the entrance. Likely minimal fix
  (v1.0.8, AFTER the bisection names the layer): gate the physics layers
  on combat-live (`window.__combatLive`, falling back to the current match
  gate when the signal is absent — same failsafe-by-construction as the
  engine: absent signal = true). Rebase + stiffness stay always-on.
- After-evidence `evidence/after/` is STALE + INCOMPLETE: captured 20:48-20:55
  against a pre-v1.0.5 brick (no version stamp; report shows the same staging
  knockdown, rag=true/true, "P1 did not stand in 150s", ALL screenshots
  FAILED, no phases ran, no analysis.json). MUST re-capture against the fixed
  brick (walk, run, strike, grapple, Gore, phone 412x915) before landing.
  PR_BODY_DRAFT.md before/after table is still [TO FILL].
- Worktree: `~/workspace/bannon-movement/fix/repo/` on `muse/web-upgrade`
  (2bf2c80e), clean tree, full tree (NOT sparse — NO-SPARSE-COMMIT LAW).
- Test overlays test-root/ + test-root-wu/ both have v1.0.7 injected once each.
- Network git WORKS with the credential helper (verified 2026-11-20 ~21:30 by
  the successor lane: `ls-remote` + `fetch` of `muse/movement-research`
  succeeded): `GIT_CONFIG_COUNT=1 GIT_CONFIG_KEY_0=credential.helper
  GIT_CONFIG_VALUE_0="store --file $HOME/.git-credentials-bannon"`.
  The earlier "network git is UNAVAILABLE" note was a missing-helper issue.
  PR via the GitHub API with the PAT from
  ~/workspace/mpersona-scaffold/.env (source it, NEVER print it).
- Execution-risk flag has NOT fired yet (no push attempted). If it fires at
  git/push: STOP immediately, do NOT route around it, do NOT ask another agent
  to push — Mars's word is required. This plan + the staged worktree is the
  report.

## Steps (in order)

1. Inject the brick into the worktree files (byte-identical in both):
   `node inject-brick.cjs repo` (from `~/workspace/bannon-movement/fix/`).
   Verifies: exactly once each, byte-identical, ends with `</html>`.
2. Boot smoke test on the web-upgrade base (worktree files): build a second
   overlay from `repo/` + brick, run the smoke script against it, confirm
   install + selfTest 22/22. (Full second capture too expensive; the
   playability-base capture is the evidence.)
3. Commit on `muse/web-upgrade-movement`:
   ```
   cd ~/workspace/bannon-movement/fix/repo
   git checkout -b muse/web-upgrade-movement
   git add BANNON_v150.html BANNON_v150.src.html   # specific files only, NEVER -A
   git status --short   # deletion check: must show exactly 2 modified files, 0 deletions
   gitleaks detect --source . --no-git   # (or the repo's usual gitleaks invocation)
   git commit -m "Movement fix: rebased clips, revived stiffness, balance controller, root-motion drive, launch guards"
   ```
   Commit message names every deletion (there are none).
4. Push + open PR vs `muse/web-upgrade`:
   - `git push -u origin muse/web-upgrade-movement` with the credential-helper
     env (verified working). Open the PR via the GitHub API (PAT from
     ~/workspace/mpersona-scaffold/.env — source, never print).
   - PR body: `~/workspace/bannon-movement/fix/PR_BODY_DRAFT.md` (fill the
     before/after table first).
   - If the execution-risk flag fires at ANY step: STOP, report back with this
     plan + the staged worktree path. Do not route around it.

## Verification before landing

- [ ] After-capture complete, analysis run, before/after table filled in
      PR_BODY_DRAFT.md.
- [ ] Frames look-checked (walk/run/strike/grapple/Gore vs diagnosis frames).
- [x] FK bake validation run (`node fk-bake-2k.js`, VALIDATION.md).
- [ ] Web-upgrade-base smoke test passed (step 2 above).
- [ ] `git status` shows exactly the 2 HTML files modified, 0 deletions.
- [ ] Manual secret grep clean (gitleaks binary NOT on this VM).

## Post-landing cleanup (Mars directive 2026-11-20 ~15:36, parent ~15:38)

Once the PR is verified OPEN + MERGEABLE + CONTENT-VERIFIED (brick bytes in
the PR match the canonical `BANNON_MOVEMENT.js` v1.0.7): delete local workdir
copies in `~/workspace/bannon-movement/fix/` and
`~/workspace/bannon-movement/evidence/` — BUT delete ONLY what is safely in
the repo. That means:
- The brick itself (in the PR via both HTML files) — safe to delete the local
  canonical copy AFTER verifying the PR bytes.
- The harness/scripts/FK-bake outputs/evidence (capture.webm, telemetry,
  analysis) are NOT in the PR — do NOT delete them under this step unless
  they have been landed elsewhere first (parent owns the research-lane PR
  `muse/movement-research` and will not touch fix/ or evidence/).
- The test overlays (test-root/, test-root-wu/) and the worktree (repo/) are
  regenerable from the repo + the brick — safe to delete after verification.

## Sources-tree question (parent ~15:38)

Do I still need `study-gangbeasts/sources/` (120M) / `study-hff/sources/`
(24M)? NO. Verified 2026-11-20 ~15:38: nothing in fix/ references those
trees (grep, zero hits). The brick was built entirely from the distilled
study write-ups (STUDY_GANGBEASTS.md, STUDY_HFF.md) + the diagnosis. The
parent may delete the local trees once my work is done; the manifests
(URLs + SHAs) they are landing are sufficient for reproducibility.
