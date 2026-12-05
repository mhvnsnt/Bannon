# Lane (j5b) — Character-specific action system + Kishin Liger transform — LOG

Spawned 2026-11-22 ~16:24 EST. Second attempt; (j5) died ~16:23 in daemon restart, left no files.
Workdir: ~/workspace/bannon-working-game/kishin-transform/
Branch: muse/web-upgrade (repo mhvnsnt/Bannon). PR vs muse/web-upgrade, branch only, NO merges.
Engine: BANNON_v150.html (build output of BANNON_v150.src.html + src/modules/*.js) — splice identical edits into BOTH, never rebuild dist.
Live head per task: 3e65f2ab (21:10 UTC) — RE-VERIFY before cutting.

## 16:24 — Start
- Read STEER-KISHIN-TRANSFORM.md + keychain-liger-hunt/REPORT.md + combat/PLAN.md + combat/STEER-380-MERGED.md.
- Facts so far:
  - Kishin Liger: NO 3D model exists anywhere; gap lane builds it on 2K25 Liger base (PWM 13245). 4 appearances: 1996 vs Muta (green mist + spike), 2006 vs Hido, 2012 vs Taichi (Dominion 6.16), 2019 vs Suzuki (Destruction in Kobe, spike, white fur collar). REFERENCES.md done at ~/workspace/kishin-references/REFERENCES.md.
  - Combat lane (a): PR-1 data + PR-2 engine planned; #380 MERGED 19:48 UTC (ONE physics); (a) must re-verify vs reconciled engine. Live head per steer 6f0e50d1 at 20:51 UTC — task says 3e65f2ab at 21:10 UTC (later). RE-VERIFY.
  - kishin-transform/evidence + fetch/ dirs exist but EMPTY (j5 left nothing).

## Next
1. Check gap-lane status for Kishin model (bannon-model-gap?).
2. Verify live head via GitHub API; fetch both engine files at head.
3. Find 2K26 decoded data: CharMoveSetDataTable / create_moveset layout / input config — verify the REAL character-specific-action input (Mars recalls LT+Down — do NOT trust).
4. Read (a)'s combat wiring (patched engine files in combat/patched*?) for anchors: moveset system, input handling, model-swap hook.
5. Build: src/modules/char_action.js (registry + dispatch) + engine splice (both HTMLs) + transform definition for Liger→Kishin (model swap + moveset shift + mist effect) + placeholder-swap verification if model not ready.
6. Verify in real match, phone 412x915, video proof. Land PR (Data API only).

## 16:30 — Head + merge sweep
- Live head VERIFIED via API: 3e65f2ab738e2092cc42db92bf7c7c60ca4258ad ("Merge PR #385", audit wave 2). Matches task.
- Merge sweep 2 (MEMORY ~16:26): 17 PRs merged incl. #380 physics, #384 bf01 create-a-moveset layouts (!), #352 150 baked clips. Rate limit healthy 4,936/5,000.
- Gap lane: Kishin model NOT built yet — pending landed GLB (2K25 Liger base converting via landing lane); donor staged is KoC2 Liger (49 joints) per build-list WORKLOG. So: mechanic plugs in when model lands; verify transform path against placeholder swap + flag.
- BUTTON_INPUTS_SPEC.md (moveset-creator-v2) is the existing 2K26 input bible: LT = run modifier (LT THEN B/X = running attack), D-pad = taunts, RT+X sig / RT+A finisher. NO character-specific action entry — that system is unmapped. Its §5: inputs live in the control scheme, not the move data (CAMMoveData/CharMoveSetDataTable describe slot situations, not buttons).
- Local worktree ~/workspace/bannon-movement/fix/repo is muse/web-upgrade @ 2bf2c80ef (older than head; #384 layouts NOT in it).

## 16:50 — INPUT VERIFIED (file + primary-source). Mars's recall is WRONG on the trigger.
- OFFICIAL WWE 2K25 PS5 manual (2K, cdn.2k.com, fetched 2.8MB PDF, pdftotext -layout), GAME CONTROLS table p.5:
  - "STRAP REMOVAL (ONLY AVAILABLE FOR CERTAIN CHARACTERS)  R+V" where R=R2, V=D-pad Down
    (calibrated: WAKE UP TAUNT=C/D-pad Up, TAUNT CROWD=Z/D-pad Left, TAUNT OPPONENT=X/D-pad Right,
    CHANGE PAYBACK=V/D-pad Down; RUN=W(HOLD)=L2 — LT is RUN, not the strap modifier).
  - => Xbox: RT + D-pad Down. PS5: R2 + D-pad Down. PC: Space + 4.
- Corroborated by 4 independent 2K26 guides (all agree, scheme unchanged 2K25->2K26):
  SmackDown Hotel 2K26 controls ("Pull Down Straps (certain superstars) | R2 + down | RT + down"),
  games.gg 2K26, Magic Game World 2K26 ("Drop the Straps: Space + 4"), GameRant 2K24 (same input;
  feature returned in 2K24 after 2K19; NOT available for custom superstars = gated by character flag, not a moveset slot).
- MARS'S RECALL CORRECTION: "left trigger + down" -> RIGHT trigger + D-pad Down. LT/L2 = run in 2K26.
  "Down" = D-pad Down (D-pad Down ALONE = Change Payback; RT+D-pad Down = strap removal).
- DISPATCH MODEL (2K): control-scheme action, NOT a moveset slot. Standing-only. Per-character gate
  ("ONLY AVAILABLE FOR CERTAIN CHARACTERS" — attire/character flag; singlet-wearers in 2K26:
  Big E, Bron Breakker, Chad Gable, Damian Priest, Julius Creed, Kurt Angle, Mr. Perfect, Rick Steiner,
  Scott Steiner '93, Undertaker, Undertaker '03). Plays a character-specific taunt animation; cosmetic in 2K.
- FILE CHECK (decoded 2K26 data in repo): create_moveset layout dumps (#384, head) contain NO input
  bindings — string extraction over moveset_mainmenu (93 strs) + CAM_attributes (58) + moveset_help (37)
  = zero strap/taunt/input entries. CharMoveSetDataTable.jsfb = 358 move slots/char, no bindings either.
  Consistent with BUTTON_INPUTS_SPEC §5: inputs live in the control scheme, not the move data.
  The binding is therefore verified from 2K's own published control scheme (official manual + 2K26 guides),
  the authoritative source for a control-scheme action.
- MARS'S FULL DESIGN (MEMORY ~16:33-16:35, NEW): build ALL FOUR Kishin attires (1996/2006/2012/2019);
  transform ALWAYS available from ANY Jushin attire (Kishin always underneath, torn from underneath);
  tear-off transformation ANIMATION for all attires; can ALSO start the match as Kishin directly
  (enter-as-Kishin = attire choice); presentation per appearance (mid-match tear-off '96/'12,
  enter-as-Kishin '06/'19). Mechanic must support: any-attire transform + enter-as-Kishin flag +
  transform-animation hook (clip if present, else instant swap + effect).

## 17:05 — ENGINE SEAMS MAPPED (head 3e65f2ab, BANNON_v150.src.html fetched + sha256'd)
- (a) NOT landed: BANNON_K26_COMBAT = 0 hits in head engine. Combat brick absent; wireClips2K26 exists (11 hits) but PLAN.md says nothing calls it. My action system hooks the LIVE engine (in-engine movesets + performTaunt + loadFighterModel) and adds a forward hook for (a)'s K26 moveset swap when it lands.
- INPUT: NO gamepad API anywhere (0 getGamepads). Keyboard map (line 19684): J/K/L/SPACE/U/G attacks, SHIFT=dodge/reversal (LT mod), TAB=ZONE (LB), V=submit, F=block, T=taunt (dir from held move keys), M=creator, R=run. Touch: 6 .act-btn (block/jab/cross/special/kick/grab, lines 2565-2570) + btnZone. Taunt dispatch: window.performTaunt(dir) @15073 — standing-only gate (no ragdoll/down/grabbed/grappling), BANNON_TAUNTS.kitOf(p) per-character kits, impact-taunt vs crowd-taunt by equipped entry.
- BINDING IMPLEMENTATION (2K-faithful, Bannon terms): 2K = RT + D-pad Down. Bannon has no RT key and no gamepad. Implementation: (1) dedicated touch button (7th act-btn, data-btn="charaction") — primary on phone; (2) keyboard chord: hold SHIFT? NO — SHIFT is dodge. Use key 'C' (free) as the Character Action key + ALSO a minimal gamepad poller for the literal RT+D-pad Down chord (buttons[7]+buttons[13]) so a plugged-in pad does exactly what 2K does. Document both; the chord semantics (modifier + down) preserved via gamepad path.
- MODEL SWAP SEAM: window.loadFighterModel(side, url, name) @19238 — async GLB load + _bindFighterGltf, stale-load guard, parse cache, CDN fallback; removes current model first (no procedural flash). setAttire(f, charKey, slotOrUrl) @94601 wraps it via B.listAttires(charKey) @94579. Transform = loadFighterModel(side, kishinGlbUrl, 'KISHIN LIGER').
- MOVESET SEAM: window.movesets keyed by fighter name; getMoves(name) @3669 (creates from customMoves if absent); startAttack/AI read getMoves(f.opts.name) per attack (39504, 41042). Mid-match shift = replace movesets[fighterKey] contents (keep array identity? NO — replace contents in place so live references see it; verify) + swap signature/finisher refs if any. Forward hook for (a): when BANNON_K26_COMBAT lands, also swap the K26 moveset index entry.
- EFFECTS: NO mist/particle system (mist hits are all false positives: mistimed/mistral). FX available: flashScreen(amt) @12936, camShake, triggerHitStop, chromAb, THREE.PointsMaterial @44430 (some particle usage exists — check context). MIST MUST BE BUILT: small THREE.Points burst in the char-action module (green for 1996, white/grey default), plus flash+shake+hitstop for the transform beat.
- LIGER NOT IN ROSTER at head: 0 JUSHIN/Jushin hits in src.html; "Liger" only as move name "Spinning/Liger Bomb". 2K25 Liger converting in landing lane conv-2k25 (render_liger.log exists) — NOT landed yet. So the transform registry entry points at the PLANNED Kishin GLB path with modelReady:false, and verification uses a placeholder swap (rostered fighter -> alternate attire GLB) to prove the path.
- changeCostume @76543 is God Within roam-only (feed log, not a real swap). Devil Within transform is roam data only. Neither is the match-time seam.
- Engine files: BANNON_v150.html 7,967,036 B sha256 e4d094a8...; BANNON_v150.src.html 6,968,945 B sha256 fb11c913... (both @3e65f2ab, in fetch/).

## 17:58 — MODULE WRITTEN + SPLICED (both engine files)
- stage/BANNON_CHAR_ACTION.js (31,872 B, node --check OK): window.BANNON_CHAR_ACTION v1.0.0.
  Registry: JUSHIN_THUNDER_LIGER transform (4 variants 1996/2006/2012/2019, modelReady:false, mist green/white,
  tear-off clip hook null) + 4 rostered strap superstars (BIG_E, BRON_BREAKKER, SCOTT_STEINER, DAMIAN_PRIEST).
  Kishin moveset: 12 moves, engine schema only (STRIKE/KICK/GRAPPLE/THROW/GROUND). Own mist particle system
  (spray + cloud, cap 240, rAF-stepped — NOT BANNON_FX pyro, per owner's no-pyro-mid-match rule).
  Gamepad poller: literal 2K chord RT(btn7)+D-pad Down(btn13) edge. Gates mirror performTaunt (standing only).
  Model resolution: model_sources KISHIN_LIGER attires -> base char attires -> planned GLB (only if modelReady)
  -> placeholder (harness only). NEVER attempts an unlanded URL (loadFighterModel strips the old model first).
  applyStartForms for enter-as-Kishin; forward hook BANNON_K26_COMBAT.setMoveset (no-op until (a) lands).
  selfTest() + MANIFESTO registration + LOG audit trail.
- Splice (stage/splice.py, all anchors asserted unique pre/post): E1 CSS .act-charaction (mist green),
  E2 7th touch button data-btn="charaction" (✦ CHAR ACTION), E3 act-btn branch, E4a keymap comment + E4b 'C' key
  ('C' verified free — only other 'c' check is a body-region code), E5 startFight applyStartForms hook,
  E6 tail brick after BANNON_CROWD_PLACEMENT (identical tails verified). Both files +32,822 chars.
  Patched SHAs: BANNON_v150.html 41e17a01...; BANNON_v150.src.html 269588ba...
  NOTE: module header originally contained a literal "</script>" in a comment — FIXED before splicing
  (would have terminated the script block in HTML parsing).
- FX seam confirmed: window.BANNON_FX (pyroBurst ceremony-gated, smokePuff ungated, step() every frame @14564).
  Chose own mist system over reusing smokePuff (need color + spray direction + transform timing).
- Proof plan: harness registers a TEST-ONLY transform for CAIN_ELIAS (default attire01 -> ring2 Snakeskin
  attire04 GLB + test moveset + green mist) via register() at runtime — NOT in shipped registry.
  Verifies: input (C key + touch button) -> dispatch -> model swap + moveset shift + mist + nameplate.

## 18:15 — DOCS + HARNESS WRITTEN
- stage/manifest.json: 36 modules (BANNON_CHAR_ACTION appended, sha c4ffe1eb..., 622 lines).
- stage/CHAR_ACTION_SYSTEM.md: full doc (verified binding, Mars-recall correction, dispatch model, registry, Kishin design, graceful degradation, files).
- Parse validation: all 306 script blocks in BOTH patched files compile (vm.Script); the 1 flagged block is type="module" top-level await (pre-existing, identical in fetch originals).
- stage/playtest_charaction.cjs (node --check OK): M1 Cain Elias test-transform via C key (model swap + moveset + mist + nameplate + one-way gate); Liger graceful-path in-page check (resolve null, trigger ok with swap skipped); M2 Big E strap via CHAR ACTION touch button. Phone 412x915, 2x CPU, 375KB/s, video on. Report: evidence/charaction_report.json.
- NEXT: VM deploy (inspect bannon-k26-test setup, mirror for bannon-charaction-test, rsync patched HTML + harness, run in tmux, pull report + shots; video stays on VM).

## 18:30 — VM DEPLOY IN PROGRESS (SSH flaky)
- VM inspected OK (bannon-oracle-vm, 9.9G free, node v22.23.5, playwright + chromium-1200 present).
  /var/www/bannon-v3/ is the docroot; bannon-k26-test/ does NOT exist (cleaned) — created my own approach:
  /var/www/bannon-v3/bannon-charaction-test/ + symlinks to ../assets ../src ../data ../app ../docs + manifest/roster.
- rsync OK: patched BANNON_v150.html (8MB) + playtest_charaction.cjs -> ~/bannon-charaction-test/ on VM.
- Setup SSH (mkdir web dir + cp + symlinks + curl check + tmux start) TIMED OUT at tool dispatch (180s) —
  unknown whether it ran (sudo may have hung on a password prompt). Verification SSH then failed:
  "Connection timed out during banner exchange" (same flakiness Lane C saw ~15:43 — MaxStartups/saturation).
  DO NOT hammer. Retry once after a pause; verify by listing (web dir? tmux charaction? run.log?) before re-running setup.
- If sudo needs a password: ubuntu may own /var/www/bannon-v3/ already (v3 lane rsynced there) — retry setup WITHOUT sudo first.

## 18:45 — VM HARNESS 55/55 + REFACTOR + RE-SPLICE
- stage/harness_charaction.cjs: node vm sandbox, stubbed engine — 55/55 checks PASS:
  registry/selfTest, all gates, full transform path (model resolve via model_sources, rename, 12-move
  shift, original saved, mist x2 scene adds, announce, nameplate, delayed loadFighterModel call,
  one-way gate, revert), Liger graceful path (resolve null, swap skipped, NO load call, mist+moveset
  still fire, variants), strap (down-taunt, momentum 58, one-way), enter-as-Kishin 2019 (applies once,
  no reload, idempotent), no-THREE degradation, register validation.
- Refactor from the harness: resolveModelUrl(def, variantId, baseKey) now takes the base key as a
  parameter (was hidden def._baseKey state); doTransform passes charKey. Re-spliced both files
  (+32,851 chars each, identical). Parse check: 306 classic blocks, 0 failures, both files
  (module script skipped properly this time). Manifest SHA updated (97e9e17d...).
- Patched SHAs (current): BANNON_v150.html 42ee7aa1...; BANNON_v150.src.html 15473627...
- VM STILL HAS THE OLD PATCHED HTML (pre-refactor) — MUST re-rsync before any VM run.
- VM UNREACHABLE as of ~18:35 (HTTP 000 + SSH banner timeout, both). Lane C saw the same pattern
  earlier today (down, then responding again). Do not hammer; retry periodically.
- DECISION (recorded for coordinator): do NOT push the PR until the VM Playwright run lands —
  #177 was merged despite a must-not-merge flag, so an open PR is not safe from the sweep.
  Everything is staged (stage/pr.tsv + api_push.py + PR body below); push is one command once
  the live run passes.

## 19:05 — VM RUN STARTED (after 3 failures)
- VM came back ~18:50 (HTTP 200). URL layout learned: /var/www/bannon-v3/ serves at /bannon-v3/
  (live head engine 7,967,036 B = 3e65f2ab already deployed there). Correct test URL:
  http://132.145.194.139/bannon-v3/bannon-charaction-test/BANNON_v150.html (NOT /bannon-charaction-test/).
- The timed-out setup command HAD run (root-owned web dir + symlinks + OLD html 41e17a01).
  Re-copied NEW html with sudo (SHA 42ee7aa1 verified on disk + HTTP 200, 7,999,935 B; Cain attire04 GLB 200).
- Playwright 1.65.1 wants chromium_headless_shell-1255 (absent); VM has chromium-1200 only.
  Fix: BANNON_CHROMIUM=/home/ubuntu/.cache/ms-playwright/chromium-1200/chrome-linux64/chrome.
- RUN STARTED in tmux `charaction` (NODE_PATH=/dev/shm/bannon-pw/node_modules). Evidence:
  /home/ubuntu/bannon-charaction-test/evidence/ + run.log. Video stays on VM (disk).
- PR body written (stage/pr-body.md) with a DO-NOT-MERGE-UNTIL-RUN-LANDS note.

## Lane (j5c) — RESUME 2026-11-22 ~19:09 EST
- (j5b) completed without a final report; this lane finishes + pushes. Head RE-VERIFIED via API: 6acbbaa1fd6bf15ca7fcdce90b1874d45d90ef33 (Merge #398) — matches task. Rate 3,785/5,000.
- VM run check: SSH FAILED twice (banner-exchange timeout, 19:10 + 19:12) — known flapping, NOT hammering. Run started 19:05 in tmux `charaction`; status unknown until SSH recovers.
- Plan while SSH is down: fetch head engine files at 6acbbaa1 + re-splice (needed regardless of run outcome); retry SSH after a longer pause.

## 19:15 (j5c) — RE-SPLICE ONTO HEAD 6acbbaa1 DONE (while SSH down)
- VM HTTP is UP (test URL 200, slow 12.6s — VM busy, likely the Playwright run itself).
- Fetched head files via git-blob API (contents API returns empty >1MB): HTML 8,038,516 B blob b1af154b859f..., src 7,038,711 B blob 8073a25c0a0f..., both git-sha verified. Both grew ~71KB since 3e65f2ab (merges #386-#398).
- Re-spliced (stage/splice_head.py, old patched archived to patched-3e65f2ab/): ALL anchors unique in both head files, +32,851 chars each, identical. New SHAs: HTML ccffe815c217..., src 5b402f160209...
- Parse check: 307 script blocks (was 306 — one new block merged), 288 classic compiled, 0 FAILURES, both files.
- Manifest REBUILT from head bytes (not (j5b)'s reformatted copy — that was a full re-serialization, noisy): append-only diff, 36 modules, BANNON_CHAR_ACTION sha 97e9e17d... Fixed stale "+32822" -> "+32851" in BUILD_SAFE. BEHAVIOR_VERIFIED still PENDING — update when the run lands.
- PR staging ready (pr.tsv unchanged, 5 files). DO NOT PUSH until the VM run passes (recorded decision).

## 19:35 (j5c) — HARNESS RE-CHECK + DOC BASE UPDATES
- Sandbox harness re-run on the current module: 55/55 PASS (unchanged).
- Playtest script reviewed: 18 checks (BOOT, BRICK, M1 x9, LIGER x2, M2 x5). Run started 19:05; two matches + boots at 2x CPU throttle could take 15-30+ min.
- pr-body.md + CHAR_ACTION_SYSTEM.md base refs updated 3e65f2ab -> 6acbbaa1. PR-body [RESULT] placeholder still open pending the run.
- SSH attempt #3 (~19:33) also banner-timeout. VM HTTP was 200 at 19:15. Waiting longer between single attempts.

## 19:45 (j5c) — VM RUN FAILED — ENVIRONMENTAL, NOT A MODULE DEFECT
- SSH recovered ~19:44 (attempt #4). tmux `charaction` is GONE (session exited when the harness died).
- run.log timeline: boot to menu took 1234.9s (~20.5 min; gs=undefined until 1214s, pct/phase undefined throughout) — the 5s poll sleeps took ~47s each, i.e. the node process itself was CPU-starved. SHOT FAILED menu.png at 1875.8s. BRICK evaluate at 2785s: "Target page, context or browser has been closed". M1 never ran. HARNESS FATAL at ~2845s (~47 min in). Report = 237-byte fatal JSON in evidence/.
- VM state at diagnosis: load avg 6.59 / 15.04 / 46.88 on a 2-OCPU box — catastrophic saturation. Culprits: a repack unpack running NOW (rz-1.03.7-stdio 79% CPU, unarc_cmd.exe + srep64.exe under wine) + at least 4 other lanes' chrome processes (one at 189% CPU). Disk 97% full (7.6G free) but not full. Mem OK (7.2G avail), NO OOM in dmesg. Video file stops at 23:57 UTC (~21 min in, right at MENU READY) — the browser died then.
- Verdict: the page DID boot to menu (gs=menu) — engine + splice load fine. The browser died under VM saturation before the BRICK check ever ran. No module defect is implicated; nothing in the log points at BANNON_CHAR_ACTION. The defect to fix is the RUN ENVIRONMENT: re-run with video OFF (less CPU/disk) and deploy the NEW head-based patched HTML (test what the PR ships).
- Deployed web HTML is still the OLD 42ee7aa1 (3e65f2ab-based) build.

## 19:50 (j5c) — RE-RUN STARTED (run 2)
- New head-based patched HTML deployed to VM test dir: SHA ccffe815c217... verified on disk + HTTP 200 (8,071,415 B). Old run artifacts archived: run.log -> run1.log, evidence/ cleared (19MB stale video removed; disk 97% full).
- Run 2 started in tmux `charaction` (00:38:41 UTC): BANNON_NO_VIDEO=1 (video off to cut CPU/disk under saturation), BANNON_URL=<test URL>, BANNON_CHROMIUM=chromium-1200, NODE_PATH=/dev/shm/bannon-pw/node_modules. Phone conditions unchanged (412x915, 2x CPU, 375KB/s). Load at start: 9.25/12.42/40.39 and falling.
- NOTE for resume: run 2 tests the HEAD-based splice (ccffe815), i.e. exactly what the PR ships. Run 1 tested the stale 3e65f2ab build and died environmentally before BRICK.

## 20:00 (j5c) — RUN 2: BOOT+BRICK PASS, M1 PICK FAILED ON NAME FORM — HARNESS FIXED, RUN 3 NEXT
- Run 2 (head-based HTML ccffe815): MENU READY 501.5s; BRICK TRUE — module live in the real engine: v1.0.0, registry all 5 entries, Liger transform, modelReady:false, 12 Kishin moves, selfTest 9/9 ok, CHAR ACTION button in DOM. Checks so far: BOOT true, BRICK true.
- M1 pick FAILED: ROSTER n=273 has Cain Elias=false Bannon=false. ROOT CAUSE (harness, not module): ROSTER_ALL() iterates MOVESET_DB keys — uppercase + underscores (CAIN_ELIAS, BANNON, JAGER, BIG_E, BRON_BREAKKER). The harness matched exact 'Cain Elias'/'Bannon'. Verified in fetch-head HTML (ROSTER_ALL def + key forms). roster.json (59 entries, 'Cain Elias') is NOT what ROSTER_ALL returns.
- Killed run 2 (tmux kill-session; orphaned node 1342797 survived SIGHUP with NO children — killed by PID; its chromium was already gone. The fresh chrome 1345247 belongs to the combat lane's playtest_k26.cjs — left alone). Run 2 artifacts saved on VM: run2.log, run2_report.json, run2_menu.png.
- HARNESS FIX (stage/playtest_charaction.cjs, node --check OK): normName() (uppercase, strip non-alphanumerics) for the roster check + card pick; pick now records the matched card's actual .nm text. Nameplate check needs no change — the module itself writes newName.replace(/_/g,' ').

## 20:05 (j5c) — RUN 3 STARTED 00:59 UTC; VM LOAD SPIKED TO 100
- Run 3 (fixed harness) started in tmux `charaction` 00:59:04 UTC. Load at start 11.4/11.4/18.9.
- A daemon/service restart hit my monitor exec ~20:03 — run 3 unaffected (lives in VM tmux).
- Load then SPIKED to 100.5/49.6/31.0 (16 users): 5+ concurrent Playwright chrome runs (combat k26, cawtpl templates, 3 others incl. one that just started) + jsfb decode worker + rz unpack still going (20:30 elapsed). Boot will crawl; the boot loop tolerates slowness (48 iterations, no wall-clock cap). Main risk is browser death as in run 1.

## 20:20 (j5c) — RUN 3 KILLED: PAGE CRASH AT 1136s, VM SATURATED
- Run 3: boot crawled (85s -> 425s -> 836s -> 1047s polls) under load 100 -> 44 -> 22. PAGE CRASH EVENT at 1136.6s; probes after returned gs=undefined (dead page). The boot loop would have burned 15-35 more min before reporting MENU NEVER READY, so I killed it. Artifacts saved on VM: run3.log (+run3_report.json if flushed).
- VM at kill time: mem 12G/15G used (2.1G free, 3.5G avail), disk 98% (5.7G free, falling), load 20/35/36. No kernel OOM kills — the renderer died from its own allocation pressure under 5+ concurrent chromes + rz unpack (34 min) + jsfb decode. Run 1 died the same way (browser closed, load ~47); run 2 SURVIVED boot+BRICK at load ~10-20.
- Orphan node 1347571 was already gone when I went to kill it (exited on its own). No orphans left.
- PATTERN (for resume): runs survive at load ~10-20 with mem headroom; they die at load 25+ / mem <4G avail. Do NOT start run 4 until 1-min load <15 AND available mem >5G.
- RUN 4 COMMAND (when quiet): tmux new-session -d -s charaction "cd /home/ubuntu/bannon-charaction-test && BANNON_URL=http://132.145.194.139/bannon-v3/bannon-charaction-test/BANNON_v150.html BANNON_CHROMIUM=/home/ubuntu/.cache/ms-playwright/chromium-1200/chrome-linux64/chrome BANNON_NO_VIDEO=1 NODE_PATH=/dev/shm/bannon-pw/node_modules node playtest_charaction.cjs > run.log 2>&1" — clear evidence/ + mv run.log first. Deployed HTML is already the head-based ccffe815; fixed harness already rsynced.
- STATUS: re-splice + parse + manifest + docs all DONE and staged (pr.tsv, api_push.py, pr-body.md). BOOT+BRICK proven live (run 2). M1/M2/Liger live checks still owed — blocked ONLY on VM saturation. DO NOT PUSH until a live run passes M1+M2 (recorded decision).

## 20:30 (j5c) — HANDING BACK: LIVE RUN BLOCKED ON VM SATURATION, EVERYTHING ELSE DONE
- Waited ~10 min after killing run 3: conditions WORSENED (mem avail 3.5G -> 2.2G -> 949M; free 298M; load 16/19/28; disk 98%). Big jobs still running (rz unpack 43 min, chrome-headless pair 17 min, chrome renderer 18.8% mem and growing). Starting run 4 now would crash and could OOM another lane's job. NOT starting it.
- Run artifacts pulled locally: evidence/vm-runs/ (run1.log, run2.log, run2_report.json, run2_menu.png, run3.log).
- FINAL STATE for resume lane / parent:
  - RE-SPLICE DONE on head 6acbbaa1: stage/patched/ SHAs HTML ccffe815c217..., src 5b402f160209... (+32,851 each). Parse: 307 blocks, 288 classic, 0 failures, both files.
  - MANIFEST rebuilt from head bytes, append-only, 36 modules, CA sha 97e9e17d...
  - HARNESS 55/55 (sandbox). Live BOOT+BRICK proven (run 2). Harness name-match bug fixed + deployed to VM.
  - Deployed VM test HTML = ccffe815 (head-based). Fixed harness on VM. Run 4 = one tmux command (see 20:20 entry). Gate: 1-min load <15 AND avail mem >5G.
  - PR staged: stage/pr.tsv (5 files) + stage/api_push.py + stage/pr-body.md ([RESULT] placeholder still open; manifest BEHAVIOR_VERIFIED still PENDING — fill both from run 4). Re-verify head + base file SHAs at PUSH time (#309 lesson).
  - DO NOT PUSH until run 4 passes M1+M2+Liger (recorded decision, honored).
