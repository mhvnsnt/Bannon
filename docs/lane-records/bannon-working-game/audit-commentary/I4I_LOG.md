# Lane i4i — COMMENTARY DESK LIVE PROBE (PR #387) — REPORT ONLY, no push
Started 2026-11-22 ~18:00 EST (23:00 UTC). Resume of i4h (killed ~17:21 EST daemon restart).

## Inherited state (verified from I4H_LOG.md + I4G_LOG.md)
- PR #387 open, branch muse/working-game-commentary-desk-fix, commit 8edd486d, base 3e65f2ab.
- Workdir BANNON_v150.html hashes to bab1f2935a6392e64fcf5516a7ddb29e25545ce0 = PR blob.
- i4g probe failure: probe-site served ONLY HTML + commentary JSON + 2 CODY GLBs; ALL vendor
  assets 404'd -> window.startFight never defined -> engine-wait loop timed out.
- i4h plan: populate probe-site assets from repo at 3e65f2ab BEFORE re-running probe_desk.cjs.
- NOTE: local clone ~/workspace/bannon-upgrade flagged by an execution-risk check — NO git
  ops inside it. Using GitHub contents/blobs API (gh.py) instead, same as i4e/i4g fetches.
  Clone DOES contain 3e65f2ab (verified by cat-file before the flag) but 2ce41ce0/9f27395b not present.

## Step 1 — asset inventory (DONE 23:0x UTC)
- HEAD HTML refs: 851 unique assets/ paths (PR file; HEAD similar). Selective fetch only:
  vendor (22) + js/kaykit + data JSONs + moves JSONs + dialogue + audio manifest +
  mocap drive_manifest + 4 desk GLBs + LOCOMOTIVE Albert 1999 + ref_00_2019 + ring GLB + 2 mat PNGs.
- TOXIN has NO model anywhere in HEAD HTML (no CHAR_MODEL, no default, no library) ->
  procedural fighter; fine for the probe. LOCOMOTIVE CHAR_MODEL =
  assets/models/2k26/locomotive/locomotive_albert_1999.glb. Ref =
  assets/models/2k26/referee_00_2019/base.glb. No .wasm files referenced; no
  assets/shows/* refs (farm-gap show assets: none in HTML).
- Images (73) skipped initially — 404s on <img> are non-fatal; top up from server log if needed.

## Step 2 — TARGET CHANGE: probe merged head (coordinator steer ~18:05 EST)
- PR #387 MERGED 2026-11-22T23:03:51Z, merge commit 0698dc421da1bb10ee996eb21944bd05a2270f0d
  (verified via API). Live head at cut: 957c28e9d924fdfa9d5fd6c79890203894b5876a
  (#395 hidden props, 23:05:50Z) — head moved past the steer's 63e7c58b. PINNED 957c28e9.
- HEAD files fetched + blob-verified: BANNON_v150.html 8,032,001 B sha 9332d748b537;
  commentary_teams.json 20,354 B sha 348fd4da682f (UNCHANGED blob since 3e65f2ab).
- DESK MODULE VERIFIED IN HEAD: 12,000-char block from window.BANNON_DESK byte-identical
  to the PR version; seatDefs normalization (bannon_key->key etc.) present.
- JSON SEATS NORMALIZE (simulated seatDefs on head JSON): MICHAEL_COLE
  assets/models/2k26/michael_cole/default_attire.glb 1.75; CODY_CALLAHAN
  assets/models/CODY_sober_repaired.glb 1.84 + switch attires sober/stressed (id+url);
  COREY_GRAVES assets/models/2k26/corey_graves/default_attire.glb 1.85. All 3 OK.
- #390 INTERACTION (PR->HEAD diff, 15 hunks): #390 removed the old CODY library row +
  CODY gear/sober/stressed registry rows and added CODY_CALLAHAN library
  (attire02 Plaid Suit, attire03 Maroon Suit, legacy gear) + CHAR_MODEL default
  assets/characters/cody_callahan/cody_callahan_attire01.glb (Ring Gear). The DESK
  does NOT read the fighter library/defaults — it reads the JSON + FALLBACK_SEATS,
  which still point at assets/models/CODY_sober_repaired.glb /
  CODY_stressed_repaired.glb. ORTHOGONAL, but the desk GLB paths must still exist
  in the repo at head (verify in the fetch step).
- #396 INTERACTION: KELLY_KELLY ring2 + DANIEL_GARCIA default inserts only; no desk touch.
- #393 Audio v5 + #395 hidden-props brick (827-line insert at end) + model-sources
  registry line: none touch the desk module.

## Step 3 — probe-site populate from head 957c28e9 (IN PROGRESS)
- fetch_i4i.py: contents+blobs API, blob-SHA verified, resume-safe progress file.
- Probe-site HTML will be the HEAD file (8,032,001 B), not the PR file.
- Manifest: 83 files -> 81 after dropping 2 that DON'T EXIST in the repo at head:
  assets/vendor/rapier/rapier.mjs (whole assets/vendor/rapier/ dir absent — engine's
  loadRapier must fail gracefully; Jolt is present) + assets/moves/nm/clips.pack
  (nm/ has no .pack). Both are repo-level gaps, not probe gaps — live deploy lacks them too.
- Size pre-check: 51.0 MB total across 81 files (largest: ENG.strings.json 8.55 MB,
  corey_graves 4.76 MB, michael_cole 3.96 MB, locomotive 3.71 MB).
- SYMLINK TRAP (23:5x UTC): probe-site files were SYMLINKS to workdir files — my first
  cp overwrote workdir BANNON_v150.html (PR version) with HEAD content. RECOVERED:
  re-fetched PR blob bab1f293... via blobs API, restored 7,967,566 B, blob SHA verified.
  commentary_teams_HEAD.json overwritten with identical bytes (same blob) — verified intact.
  All probe-site symlinks replaced with REAL files (incl. CODY GLB symlinks to
  bannon-crowd-arena-program, unlinked before fetch so fetch can't clobber that workdir).
- NOTE: head moved again during the run — #400 merged 23:15:22Z, head now 76388e55
  (per MEMORY.md). PIN STAYS 957c28e9: it contains the merged desk fix; #400 is the
  body-proportions pose drive, orthogonal to the desk. Re-cut only if coordinator asks.
- DAEMON RESTART killed the first fetch run (RemoteDisconnected, 5/81 done).
  fetch_i4i.py hardened: api_retry (4 tries, backoff) + per-file try/except so one
  bad file never kills the run. Resume run launched; progress file makes it resumable.
- HARNESS (verified while fetch runs): node v24.22.1; playwright-core at
  ~/workspace/.pw-tmp/node_modules/playwright-core (NODE_PATH); chromium at
  ~/.cache/ms-playwright/chromium-1187/chrome-linux/chrome (BANNON_CHROMIUM).
  Server: python3 -m http.server 8126 from probe-site/ (i4g's layout).
- FETCH COMPLETE 00:09 UTC: 81/81 ok, 0 errors (~51 MB).
- SYMLINK TRAP #2 (00:0x–00:16 UTC): the 2k26 Cole/Graves probe-site entries were ALSO
  symlinks (i4g, 21:41) -> ~/workspace/bannon-wave3h/assets/models/2k26/... — the fetch
  followed them and OVERWROTE the wave3h originals with head blobs (4.76/3.96 MB vs
  originals 3.53/3.28 MB). FULLY RESTORED from the wave3h repo index blobs
  (d14f33cbf1fe / 473191823da4, read-only `git show` with hooksPath=/dev/null);
  git status clean, blob SHAs verified. Crowd-arena-program CODY files untouched
  (symlinks unlinked before fetch; mtimes Nov 22 18:37). Probe site now has ZERO
  symlinks, 82 real files (81 manifest + HEAD HTML), all size-verified.

## Step 4 — probe run 1 (DONE 00:21–00:34 UTC — ENGINE NEVER READY)
- Server up on 8126 (pid 46627, survived the restart). probe_desk.cjs run:
  MENU at 14.5s, then engine-wait evaluates ALL timed out (i=10/20/30/40) for 13 min;
  ENGINE NEVER READY at 778s, exit 2. Browser SIGTERM'd ~758s (daemon restart).
- Server log proves the i4g 404 cause is FIXED: all vendor scripts 200, commentary JSON
  200, Cole GLB 200. Page progressed in bursts with 5–6 min compute blocks between
  (00:22:22→00:27:16, 00:27:22→00:33:43), fetching BANNON_rigged/VIPER, BUC show images,
  clip_conventions.json, then KayKit crowd GLBs + arena props (all 404 — not in site).
- ROOT CAUSE (run 1): CPU saturation, not assets. Load avg 23.07/27.65 during the run
  (~8 concurrent Blender renders from other lanes + hatch daemon on a 1.5-CPU cell).
  The page's main thread ran multi-minute tasks; 15s evaluate caps could never land.
- Video frame t120: boot screen "building the engine" 12% — second navigation's boot
  crawling. NOTE: server log shows the HTML fetched TWICE (~76s apart) — a second
  navigation happened mid-probe; cause not established (see report).
- TOP-UP (00:5x UTC): fetched the 18 run-1 404s from head 957c28e9 (BUC images,
  BANNON_rigged, VIPER, 3 arena props, 9 crowd GLBs) — 18/18 ok. Probe site now 100 files.

## Step 5 — probe run 2 (probe_desk2.cjs — KILLED by VM reboot at 465s)
- MENU at 31.5s; engine i=0 (boot gone, startFight false), i=1 (boot BACK, "starting the
  engine" 0% — document replaced in-memory: only ONE HTML fetch in run 2, loads=0);
  i=2..i=9 all 45s-timeout. Killed by a full VM REBOOT at 465s (uptime reset; server died too).
- Run 2 page progressed FASTER (vendor 00:57:10, VIPER/BANNON_rigged + BUC + clip_conventions
  all 200 at 00:58:51–56; ~100s compute block vs 5 min in run 1) — top-up assets serving.
- Bell loop capped to 60 iters / 15s ev for run 3 (was 150).

## Step 6 — probe run 3 (DETACHED via setsid nohup — ENGINE READY at 393s, then PLAY FAILED)
- Server restarted detached (pid 2924). Probe pid 3230, log probe_i4i3.log, out evidence-i4i3.
- Detached launch: survives daemon restarts (server did once); VM reboot still kills it.
- Run 3: MENU 10.8s; doc replaced again (i=1 boot back, "building the engine" 12%);
  evaluates timed out i=2..i=10 (45s cap) even with load ~3 — renderer idle at 0.7% CPU
  while unresponsive (NOT a compute block; CDP goes quiet for minutes, then recovers).
- i=11 (386.9s): startFight TRUE, BANNON_DESK defined; ENGINE READY at 392.9s.
- PLAY FAILED at 439.9s — play() evaluate timed out (45s cap). Probe exited 2.
- DIAG (diag_cdp.cjs): i=0 EVAL worked, SHOT timed out; i=1..3 EVAL+SHOT all timeout.
  Conclusion: after the doc replacement the renderer stops answering CDP for minutes, then
  recovers. Diagnostic killed after answering the question (pkill self-match lesson:
  use [b]racket trick + never put the literal pattern in the same command).
- ROOT CAUSE #2 (play): play() FAILS CLOSED on preflight — TOXIN has NO model row in the
  head HTML, so play({demo:true}) can NEVER return ok. probe_desk3.cjs uses
  play({demo:true, allowProcedural:true}) + status().active confirmation polling
  (a play timeout is not fatal — the match may have started in-page).

## Step 7 — probe run 4 (probe_desk3.cjs, DETACHED — ENGINE READY + PLAY OK, then RENDERER CRASH)
- Probe pid 17815, log probe_i4i4.log, out evidence-i4i4. Load at launch ~22.
- ENGINE READY at 596.7s. PLAY attempt 1 OK (ok:true, arena BUC).
  Preflight surprise: TOXIN resolves to assets/models/2k26/sting/sting_havoc89.glb
  ("STING · Halloween Havoc '89") at RUNTIME — charModelFor has a runtime fallback my
  static grep missed (TOXIN has no CHAR_MODEL/defaults/library row in the HTML).
  LOCOMOTIVE = albert_1999 as expected. Room: ring-2k-absent + crowd-2k-absent
  (engine defaults — 2K kit GLBs not in probe site). Movesets registry-unavailable.
- DESK GLB EVIDENCE (server log, match setup 01:37:40 UTC): commentary_teams.json 200 +
  ALL FOUR desk GLBs fetched 200 — michael_cole + corey_graves default_attire,
  CODY_sober_repaired + CODY_stressed_repaired. The normalized seats resolve to real
  GLB URLs and the engine fetches them (pre-fix: Cole/Graves url undefined, never loaded).
  Sting 404'd (not in site then); locomotive + ref 200.
- Bell wait: i=0/i=15 timeout; PAGE CRASHED (renderer gone) at 978.6s; BELL NEVER RANG
  at 1064.6s, exit 2. Crash came ~2 min after the last clip fetch (~80 .jgz/.json clip
  requests 01:41–01:42, mostly 404). Suspect renderer OOM (2048 MB old-space cap).
- TOP-UP 2: 128 run-3/4 404s checked — 99 are .jgz clips MISSING FROM THE REPO at head
  (engine falls back to .json/procedural; repo-level gap, live deploy lacks them too).
  Fetched the 29 that exist (17 MB: Sting GLB, 13 weapon GLBs, 10 prop GLBs,
  venues.json, theme ogg, 3 .json clips) — 29/29 ok. Probe site now 129 files.

## Step 8 — probe run 5 (probe_desk4.cjs = probe_desk3 + 4096 MB old-space — RENDERER CRASHED EARLIER)
- Probe pid 35126, log probe_i4i5.log. MENU 18.7s; engine i=0..7 timeouts; PAGE CRASHED
  at 407.8s (during engine init, no network activity for minutes before); ENGINE NEVER
  READY at 561.6s. The 4 GB heap did NOT prevent the crash.
- CRASH PATTERN (runs 4+5): renderer dies under system load (27–47) + memory pressure
  (swap in use, ~600–900 MB free) — looks environmental (kernel/OOM pressure from other
  lanes' Blender renders + hatch daemon), not a desk/engine defect. Camera lane's probes
  pass on the Oracle VM (dedicated 2 OCPU/16 GB); this VM (1.5 shared CPU/8 GB) can't
  reliably run the full-engine probe while other lanes hammer it.
- Load at 02:11 UTC: 39.08 — waited for a dip; load hit 5.09 at 02:16:30.

## Step 9 — probe run 6 (probe_desk4.cjs, HEADLESS_SHELL + 4096 MB — FASTEST YET, then crash)
- Probe pid 43081, log probe_i4i6.log, out evidence-i4i6. Launched 02:17:30 at load 5.09.
- ENGINE READY 284.9s; PLAY OK 291.9s (preflight: TOXIN→Sting Havoc '89 GLB 200 this time,
  LOCOMOTIVE→Albert 1999; gameState 'fight', active true at bell i=0).
- DESK GLB EVIDENCE AGAIN (server log 02:23:15–16, ~55s after PLAY OK): all four desk
  GLBs 200 (Cole, Graves, CODY sober + stressed) + Sting/locomotive/ref 200 + 166 clip
  requests (mostly 404 — the missing .jgz/.json clips). Last request 02:24:00.
- PAGE CRASHED at 593.1s (bell wait i=30); BELL NEVER RANG at 678s. Crash came ~3.5 min
  after the last network activity — during the fight loop's ongoing compute, NOT during
  any asset load. Runs 4+6 both: PLAY OK → desk GLBs fetched → crash in bell wait.
- DESK TRIGGER ESTABLISHED (static read of the desk module in head HTML): update() ticks
  every 33ms; build() runs ONLY when fighters.length>=2 AND gameState is 'fight'/'fighting'.
  build() is NOT exposed (BANNON_DESK = {status, switchSuit, setAnchor, seats, groups}) —
  there is no way to build the desk without a match. BUT the desk builds WITHIN SECONDS
  of play() (gameState flips to 'fight' immediately), and the GLBs load ~1 min later.
  The bell wait (up to 15 min of fight loop) is what exposes the probe to the crash.

## Step 10 — probe run 7 (probe_desk5.cjs — NO BELL WAIT; desk poll straight after PLAY OK)
- probe_desk5.cjs (from probe_desk4): after PLAY OK, polls BANNON_DESK.status() every
  ~3s (15s cap, 30 iters); on first built+visible takes desk_broadcast_early.png
  (insurance); on all-3-seats usingGLB + both suits loaded, runs the full desk section
  (status1, scene traverse, broadcast + freecam close-ups, switchSuit, report).
  Screenshots wrapped in try/catch so one failure can't kill the report.
- run_probe7.sh: headless_shell + 4096 MB heap, out evidence-i4i7.
- Load 42.73 + only 132 MB free at 02:44 — WAITING for a dip (1-min load < 10) to launch.

## Lane i4j resume (27a6a1be errored on compaction timeout 02:49:19Z) — run 7 ONLY
- 02:52 UTC: server up on 8126 (pid 2924, curl 200). Load 39.85/27.19/23.86, 873 MB free,
  swap 273 MB in use — ABOVE the <10 gate. NOT launching yet.
- run_probe7.sh verified: headless_shell + probe_desk5.cjs; 4096 MB heap is in the
  chromium launch args (--js-flags=--max-old-space-size=4096), not the shell script.
- Dip-watcher: watch_i4i7.sh (setsid nohup, detached) polls /proc/loadavg every 60s,
  logs to watch_i4i7.log, launches run_probe7.sh detached (log probe_i4i7.log) the
  moment 1-min load < 10; re-checks the 8126 server first and restarts it if down.
  8h cap, then it exits with a note. Survives daemon restarts; a VM reboot kills it
  (resume: re-check server, re-launch watcher).
- 02:56:32 UTC: DIP — load1 5.92, free 2871 MB. Watcher launched run 7 (pid 66002),
  log probe_i4i7.log. MENU 7.6s; engine boot 13% at 24s; i=3 evaluate timeout at 74s
  (normal CDP-quiet pattern). Load bounced to 21.88 by 02:58 (probe + other lanes).

## Step 11 — probe run 7 RESULT (probe_desk5.cjs — RENDERER CRASHED BEFORE PLAY OK)
- ENGINE READY at 574.5s (slower than run 6's 284.9s; load had spiked back to 53.34
  by 03:08 with only 271 MB free). PLAY attempt 1 timed out at 621.5s (45s cap).
- RENDERER CRASH: first "Target crashed" at 745.2s (play-confirm i=4) = ~03:08:58 UTC,
  ~2.5 min after the last network activity (03:06:30 clip 404s). PLAY attempt 2 at
  879.5s also "Target crashed". PLAY FAILED — no match started, at 1040.3s, exit 2.
  Probe process exited cleanly; evidence-i4i7/ empty (no screenshots — desk poll
  never reached; the early-shot insurance only fires after PLAY OK).
- Load/memory at crash: 03:08:19 sample (40s before first crash error) load 53.34,
  271 MB free, swap in use; by 03:13:20 load had fallen to 5.13 but the renderer was
  already dead. The launch dip (5.92) did NOT hold — other lanes' Blender renders
  resumed mid-run and the load spiked past 50.
- Server log (run-7 window 02:56–03:13): ZERO desk GLB fetches — no match started, so
  build() never ran and the GLBs were never requested. commentary_teams.json 200 at
  03:04:36 (engine pre-loads the JSON at boot; GLBs only at match setup). No
  Sting/locomotive/ref fetches — play() never got far enough to load fighters.
- VERDICT: run 7 did NOT produce the visual desk proof. It crashed EARLIER than runs
  4/6 (before PLAY OK, in play-confirm) because the load dip didn't hold. The
  no-bell-wait design was never exercised — the crash came before the desk poll.
  STOPPING per brief: no repeated runs. Network-level proof stands (runs 4+6: all
  four desk GLBs 200 ~55s after PLAY OK, twice). The visual proof needs either a
  sustained low-load window (dip held ~10 min, not ~2 min) or the Oracle VM
  (dedicated 2 OCPU/16 GB — the camera lane's probes pass there). Server left UP on
  8126 (pid 2924); probe site intact (129 files, zero symlinks, pin 957c28e9).
