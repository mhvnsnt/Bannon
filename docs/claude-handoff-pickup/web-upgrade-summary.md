# Web-upgrade handoff inventory — `docs/handoff/` (Bannon repo, main)

**Source:** 28 files read from disk at `~/workspace/claude-handoff-pickup/docs-handoff/`
(~544 KB total). No re-download, no git commands, read-only.
**Compiled:** 2026-11-22. All dates, branches, PR numbers, SHAs and file paths below
are quoted from the docs themselves; nothing is invented. Where a doc is vague about
state, that is stated. Where two docs disagree, the disagreement is flagged in
"Contradictions" at the end.

**Headline counts**

- Files read: **28 of 28** (none missing).
- Unfinished-item mentions across the files: **~180** (counting each doc's own
  list separately; several items are named by more than one doc).
- Deduplicated distinct unfinished items: **~153** — **19 arcade-side**,
  **134 Bannon-side**. (Dedup merges the same item named in several docs, e.g.
  the dive-clip gap in physics/frontend/exertion-C, and G9 in physics/hosting/
  frontend; it drops items a later doc shows as resolved, listed separately.)
- Open/unmerged PRs named in the docs: **#95, #96, #129, #150, #151, #152,
  #153, #156, #157, #159, #160, #162** (12). One PR named as merged: **#99**
  (LIFTPHYS, merged 2026-11-19 14:16). Several branches have no PR number
  stated at all (see "PR & merge status").

---

## Per-file inventory

### 1. `HANDOFF_OWNER_CURRENT.md`
- **Covers:** Owner-requested source integrations that "BannonBot is not doing
  itself" — wire 2K26/2K source and systems into Bannon; wire in newer
  Wrestling Empire / MDickie world and files; pull in Neckbreaker: Visceral
  Pro Wrestling and Ultra Violence Pro Wrestling files if obtained. Plus
  Pantera/Yukihyō Tekken move data + animations still in western-heart, and
  WWE 2K arena-creator source/assets integration.
- **Date/version:** Entries dated 2026-11-19 (America/New_York). States the
  target engine is UE5 + Lyra, mobile-first (owner decision, Nov 19, 2026),
  and the Three.js web build `BANNON_v150.html` is legacy.
- **Claimed state:** All items **unfinished / awaiting an owner-assigned agent
  or person**. Open PRs #95 (zone height fix) and #96 (entrance sequence),
  neither merged; "the struggle/botch lifts PR is in progress"; "the Unreal
  migration plan is in progress."
- **Unfinished items:**
  1. Wire WWE 2K26/2K source and systems into Bannon (gameplay, controls and
     timing, character creation and body templates — some already in
     mhvnsnt/western-heart — camera logic and angles, entrances, lighting and
     environment, other new 2K26 features). Next step: owner-assigned agent
     or person does the integration; no branch or PR named.
  2. Wire in the newer Wrestling Empire / MDickie world and files. Local
     teardowns noted present at `/workspace/gre-fp/teardown/firepro` and
     `/workspace/gre-fp/teardown/wrestling-empire` (as of 2026-11-19).
  3. Pull in files from Neckbreaker and Ultra Violence Pro Wrestling "if
     obtained."
  4. PR #95 and PR #96 — both open, unmerged.
  5. Struggle/botch lifts PR — in progress (no number given).
  6. Unreal migration plan — in progress.
  7. Pantera/Yukihyō integration: move data (`game/assets/movesets/pantera.json`,
     `yukihyo.json`, `game/assets/king_moves.json`,
     `data/t7-frame-data/t7-king-lp-rp-lk-rk.json`,
     `game/assets/anim/dw/moves.pantera.pack.json`, T7/T8 clip-maps),
     animations (`game/assets/anim/t3/king/` etc., `t7/king/`,
     `anim/made/pantera/`, 42 T3 King clips embedded in
     `roster/pantera/attires/leoman/model-rigged.glb`, release asset
     `leoman-restore-20261020/pantera_leoman_t3real.glb`), and King
     voice/sfx `.ogg` files — all still in mhvnsnt/western-heart at commit
     `967495e630729e4713a6a306eafb41d6a4466d91`, not copied into Bannon.
     Bannon has only the names (`MOVE_NAMES.json`) plus the owner's position
     mapping (`assets/characters/pantera/moveset/pantera-moveset.json`).
     Note: `anim_ref` targets in `pantera-moveset.json` point at clip paths
     under western-heart `teardown/` (No Mercy clips) which were not copied.
  8. WWE 2K arena-creator source/files and arena assets — integration needed
     so Bannon's custom arenas can be rebuilt with them. Unreal side is
     stated ready to accept them (`UBannonArenaDefinition` in
     `unreal/Source/BannonEngine/Public/Arena/BannonArenaDefinition.h`;
     definitions in `unreal/Content/Data/Arenas/*.json`; design docs in
     `docs/arenas/ARENA_CREATOR_DESIGN.md`, `docs/arenas/ARENA_CATALOG.md`).

### 2. `web-upgrade-2k26-ui.md`
- **Covers:** 2K26 UI/HUD/menus/settings (workstream 4 of the FULL 2K26 PULL):
  UI inventory from bakedfile catalogs, GameClient tile menu, Options screen,
  HUD2K 2K26 two-meter layout, engine brick `BANNON_2K26_UI`.
- **Date/version:** 2026-11-20. Branch `muse/2k26-ui` (off `muse/web-upgrade` @
  `2bf2c80e`). Full inventory in `docs/2K26_UI_PULL.md`.
- **Claimed state:** "work complete, verified locally, awaiting Mars's review.
  NO merge — PR only." No PR number is stated in the doc.
- **Unfinished items:**
  1. The create_moveset UI files are NOT pulled (SPEC §5 G2 still open):
     `UI/Projects/2K21_CREATE/create_moveset/*.jsfb` (13 files) are in the
     bakedfile01/03 catalogs but in no extracted subset. The reader question
     is resolved (bakedfile01 opens with existing `cak-reader.js`), but the
     probe found the CAKs gutted: bakedfile01 ~12% present, all 13 payload
     spans are holes; bakedfile03's header is a hole; bakedfile02/50 deleted.
     Next step: disk relief AND a complete CAK source (re-complete the
     GameDrive torrent or unpack the FitGirl repack). Full record in
     `docs/2K26_CREATE_MOVESET_PULL.md` §5.3 (13 files = 6,512,304 B; with
     companions 144,259,128 B). Also noted: "the VM disk is at 11 MB free /
     100% full" at the time of writing.
  2. All other UI/Projects + UI/Screens files are catalogued, not extracted —
     same disk + source block.
  3. 2K26's 5+5 independent meters need a second engine meter. HUD layout is
     ready; the engine has one momentum number + the 3-stock bank. Next step:
     pass a real `signatureMeter` in `HudState`.
  4. No full GameClient-in-browser visual check (pre-existing: the React app
     has no servable entry in this repo). Phase B (iframe GameClient path)
     described in the verify script header but not implemented.
  5. Mode entry across the saves reload is untested end-to-end in the harness.
     Next step: live-check on the deployed game.
  6. Polish follow-up (not blocking): the engine settings panel's stored-only
     rows (Blood, Camera Shake) still render a bright red ON pill — the
     dimmed-toggle fix was applied to React `K2Options` only, not the brick's
     panel. Needs a brick edit + re-inject + verify re-run.
  7. PR/merge pending — "awaiting Mars's review," no PR number stated.

### 3. `web-upgrade-converterv3.md`
- **Covers:** Converter v3/v3.1 (yaw-capable AKI converter) — the diagnosis
  that AKI rotation channels are (near-)absolute segment orientations, the
  relativization fix, gate G7 (posture), and regeneration of 12 clips
  (0/309 folded keys vs v2's 159/309).
- **Date/version:** 2026-11-20. Branch `muse/web-upgrade-converterv3` (off
  `muse/web-upgrade-retargetfix` @ `0f6ed999`).
- **Claimed state:** "converter v3.1 built, gates G1–G7 ALL PASS, 12 clips
  regenerated, verification script ALL CHECKS PASS (V1–V5 + V7). Round-2
  harness capture (v3.1 clips): 66 frames, 11/11 PASS. Ready to push + open
  the PR." PR listed as "(TBD — vs `muse/web-upgrade`)".
- **Unfinished items:**
  1. PR not yet opened ("Ready to push + open the PR").
  2. The 11 P1 clips have no live bindings yet — move/combat maps,
     `clips_available.json`, library, CAPTURES/PAIRS, brick bindings were
     NOT changed. Next step (coordinator's integration step): wire them back
     in, replacing the "Climbing A Rope" mappings the easymoves trim left
     behind.
  3. Re-shipping Jab/Uppercut as v3 is the coordinator/easymoves lane's call —
     v3 also fixes them (Jab 2/11 → 0/11 folds; Uppercut 7/16 → 0/16) but
     this PR does not touch their (v2, BORDERLINE-ship) bindings.
  4. Pivot channels (pivot_x/pivot_z) and MV joints still unused — geometric
     role needs the unrecovered player code (AKI-RETARGET-PLAN.md §5 Q1/Q2).
     Consequence noted: Big Boot foot 0.80 m is "a boot to the gut/chest,
     not the face (face height would need the pivot channels, still unused)."
  5. Repaired knee can still dip below the floor for 2–3 frames during deep
     sit-outs (Stunner f20–f22: knee y −0.17 to −0.27 m). Ungated (G6 checks
     feet only), same class as v2's accepted knee signature.
  6. Handedness (G5) still UNVERIFIED — no labeled left/right ground truth in
     the bank; needs footage comparison (move-review lane's job).
  7. Footage comparison pending for all 12 clips: no claim is made that they
     match No Mercy footage, only that the frames show the moves reading
     correctly.
  8. The live/capture engine carries the PR #152 rope-tangle regression
     (ropefix lane's job) — noted as context, not this lane's work.
  - Stale note inside the doc: "Evidence paths" says round-2 frames in
    `evidence/round2/` are "PENDING until the round-2 capture finishes,"
    while the round-2 section above it reports 11/11 PASS.

### 4. `web-upgrade-coverage-locate.json`
- **Covers:** Machine-readable locate table for the coverage lane: 11 original
  cast members, GLB sources, rigs, measured vs target heights, verdicts
  (wire-legacy / build / already-wired / wire-legacy-attires).
- **Date/version:** Generated "2026-11-19/20 (successor lane)", lane
  `web-upgrade-coverage`.
- **Claimed state:** Data file, no state claim of its own. Its six BUILD
  verdicts (KAGE, ZEPHYR, MORTUS, GOLEM, RONIN, ATLAS_VANCE) were executed
  in the companion `web-upgrade-coverage.md` (all six built).
- **Unfinished items:** None named by this file itself.

### 5. `web-upgrade-coverage.md`
- **Covers:** MODEL COVERAGE for the 11 original cast + real portraits +
  select-screen visual pass. Successor lane (previous agent killed by a
  runtime restart 2026-11-20 03:33 UTC mid-build on ZEPHYR).
- **Date/version:** 2026-11-19/20. Branch `muse/web-upgrade-coverage` (base
  `muse/web-upgrade`). PR #157 (commit `208b9ecc`, opened 2026-11-20 ~06:55
  UTC; NOT merged — Mars reviews first).
- **Claimed state:** Steps 1–4 DONE and verified (locate table; 6 parts-mix
  builds; wiring; 11 baked portraits + select-screen wiring). Spawn checks
  11/11 PASS; `models_verify.cjs` default 5-sample 5/5. Workdir restore
  after disk-quota deletions DONE 2026-11-20 ~06:30 UTC.
- **Unfinished items:**
  1. PR #157 unmerged (Mars reviews first).
  2. ATLAS_VANCE's model is a parts-mix (Rhino donor + CAW 13EF flat-top):
     "if Mars knows a real Atlas Vance model, it replaces the Rhino build."
  3. Known minor artifacts accepted, not fixed: CAW mask flat top corners
     read as two small "horns" from behind on short-hair heads; left upper
     arm looks slightly detached at the shoulder in the twist pose
     (rigid-part rigging). Built models are N64-fidelity by design.

### 6. `web-upgrade-easymoves.md`
- **Covers:** Easy-move retarget — 20 new No Mercy clips with converter v2,
  map/library/combat wiring, harness frame verdicts (5 PASS, 2
  BORDERLINE-ship, 9 FAIL), and the UNBINDING commit that removes the 9 FAIL
  moves' bindings while keeping all 20 clip JSONs as data for the v3 lane.
- **Date/version:** 2026-11-19/20. Branch `muse/web-upgrade-easymoves` (off
  `muse/web-upgrade` @ `bcda83cd`). PR #156 (against `muse/web-upgrade`,
  opened 2026-11-20 by the successor lane; pushed via Git Data API as
  `fcd57124`, parent `2bf2c80e`; local branch `edee1e4`).
- **Claimed state:** Unbound shipping set delivered; the 9 FAIL moves are
  "BLOCKED on a yaw-capable converter, v3." The v3 lane (converterv3 doc)
  has since regenerated those clips — the re-binding is the follow-up.
- **Unfinished items:**
  1. Seven mappings still wrong, awaiting v3 re-bind: Lariat Takedown,
     Scorpio Lariat, Big Boot Toll, Running Big Boot, Running Knee Strike
     stay on "Climbing A Rope"; Roaring Elbow stays on AlternatingForearms;
     Grounded Elbow Drop stays on "Drop Kick". (The Downward Elbow
     substitute for Roaring Elbow ALSO failed the frame check.)
  2. Footage comparison PENDING for all moves (step 3 of Mars's standard) —
     the move-review lane owns it when it resumes. No move in this batch is
     claimed to match No Mercy footage yet.
  3. "Toss From Ring" also maps to "Climbing A Rope" (score 12) — same
     wrong-map family, not in this batch's list.
  4. Combat-table OVERHAND BOMB plays an elbow clip for an overhand cross —
     wrong; AKI Overhand Punch (0x55) wasn't converted in this batch. Future
     candidate, along with standing Knee Strike (0x77) for SAG KNEE.
  5. SPINNING BACKFIST (combat table): unmapped, no AKI clip in this batch
     (a spin — the converter can't retarget it).
  6. Verdict disagreement FLAGGED to the coordinator (2026-11-20): the
     unbinding agent (v1 frames) called Elbow Drop SHIP, Flying Lariat
     BORDERLINE-ship, Jab NOT SHIP, Uppercut NOT SHIP — the opposite of the
     v2 verdicts on all four. Coordinator directed the v2 verdicts as the
     lane record; the PR reviewer is invited to re-judge the four moves
     from the frames.
  7. PR #156 merge status not stated in the doc (opened; the unbinding commit
     is "sequenced after `655606d2`").

### 7. `web-upgrade-exertion-a.md`
- **Covers:** Lane A — Exertion Phase 0 (core generalization) + Phase 1
  (grapples): `BANNON_EXERT` brick, one muscle model, effort profiles,
  delivery/instant/reposition/tie-up under the model, botch-frequency knob.
- **Date/version:** 2026-11-19/20. Branch `muse/web-upgrade-exertion-a`
  (base `muse/web-upgrade`). PR listed as "(link below, once opened)" in
  this doc, but the exertion-d brief records PR #160 as OPEN at head
  `050d073a0f7a9f54d8ac66291c6ce7c75bd709e0`.
- **Claimed state:** Phase 0+1 done; Node preamble 13/13 PASS; browser gates
  (a)–(d) + gassed-delivery PASS; `lift_truth.cjs` regression PASS.
  "Phases 2–7 are NOT in this PR."
- **Unfinished items:**
  1. PR #160 open, unmerged (per the exertion-d brief; this doc's own PR line
     is stale).
  2. Phases 2–7 not in this PR (strikes, running, dives, ground/subs, pins,
     transitions/taunts/AI reads belong to later lanes — B, C, E done per
     their docs; D blocked).
  3. Native twin DEFERRED (plan-sanctioned): the generalized effort sim has
     no native mirror yet; the JS model is the reference.
  4. Victim's own exertion: resistance reads the victim's stamina/poise, not
     their `_exert` state directly — partial coverage; full victim-side
     exertion is a later-lane refinement.
  5. Interrupted deliveries — probed, NOT reproduced (2026-11-20): three
     deliveries ended `'interrupted'` with hpDelta 0; the blind-retry theory
     was fixed yet one still interrupted. Working theory is a race/timing
     cause (possibly load-dependent). The harness now wires in a probeLog so
     a rerun interruption carries its own call trace.
  6. Taunts rest slightly (plan default, DI-24) — Phase 7, Lane E. AI
     exertion reads — Lane E.
  7. `.src.html` is missing ~2,800 lines vs v150 — only the brick was
     mirrored, no full re-mirror attempted.
  8. Base-game note (not this lane's to fix): the BASE game has no input lock
     during `'deliver'` — a second attack input mid-throw starts a strike
     and abandons the throw. Pre-existing base-game behavior.

### 8. `web-upgrade-exertion-b.md`
- **Covers:** Lane B — Exertion Phase 2 (strikes) + Phase 3 (running): strike
  cost/slowdown/weakening, whiff-stumble, run drain, gassed running slowdown,
  running moves under the model; the Gore as test case. Includes the v128
  stuck-state watchdog diagnosis and exemption fix.
- **Date/version:** 2026-11-20. Branch `muse/web-upgrade-exertion-b` (base
  `muse/web-upgrade-exertion-a` @ `050d073a`, PR #160).
- **Claimed state:** "All 9 Lane B gates pass" (4 strikes in batch 3, 2 runs
  in batch 4, 3 runmoves/Gore in batch 5c); lift regression no-regression;
  visual proof strips done. PR listed as "(link below, once opened)" — no PR
  number stated.
- **Unfinished items:**
  1. PR not yet opened (no number in the doc).
  2. Native twin DEFERRED (plan-sanctioned, same as Lane A).
  3. Victim's own exertion partial (same as Lane A).
  4. Blocked strikes: resistance couples into running drives but not into
     blocked strikes (a blocked strike costs the same as a landed one).
     Later lane.
  5. Taunts rest slightly — Phase 7, Lane E. AI exertion reads — Lane E.
  6. Note: the gassed whiff's exact outcome varies run to run (batch 2: crash
     at maxTeeter 1.029; batch 3: struggle + stumble at 0.63) — both satisfy
     the gate; recorded as expected variance, not a defect.

### 9. `web-upgrade-exertion-c.md`
- **Covers:** Lane C — Exertion Phase 4 (dives): climb + perch cost, launch +
  rotation as Hill efforts, landing impact scaling with achieved force.
- **Date/version:** 2026-11-20. Branch `muse/web-upgrade-exertion-c` (base
  `muse/web-upgrade-exertion-a` @ `050d073a`, PR #160). PR #162 (vs
  `muse/web-upgrade`, stacks on #160).
- **Claimed state:** Node preamble 19/19 PASS; all 8 dive browser gates PASS
  (batches 1c/2c/3); `lift_truth.cjs` PASS, exit 0. Visual proof strips done.
- **Unfinished items:**
  1. PR #162 open (merge status not stated beyond "stacks on #160").
  2. Native twin DEFERRED (plan-sanctioned, same as Lane A).
  3. Dive-clip gap NOT fixed (per the task): poseDive is fully procedural; no
     dive mocap clips exist (the Frog Splash AKI clip is data-only). Clip-phase
     Hill control lands when the clips land.
  4. The perch auto-exit (3.4 s corner / 4.0 s rope) is base-game; a perch
     crash needs ~2.9 s of teeter growth — a slower box or milder fixture can
     time out first (the gate accepts a high teeter as well as a crash).
  5. Victim's own exertion unchanged from Lane A.
  6. A single 16-scenario full run was attempted but the exec session was
     SIGTERM'd at ~25 min (runtime wall-clock ceiling) after the 8 inherited
     scenarios; the 8 dive gates are verified in per-family batches instead.

### 10. `web-upgrade-exertion-d-BRIEF.md`
- **Covers:** Lane D BRIEF ONLY — LIFTPHYS Phases 5+6 (ground/subs + pins):
  grounding, engine facts at base `050d073a`, scope, harness sketch,
  verification checklist, next steps after approval.
- **Date/version:** Written 2026-11-20 ~04:40 EST by the EXERTION-D lane after
  grounding only.
- **Claimed state:** **BLOCKED — needs Mars's explicit go-ahead before any
  repo work.** "No engine code was written, no branch was cut, no PR was
  opened." Two system execution-risk notices fired during setup (on git-related
  tool results); the notice's procedure is to ask the user in plain words
  whether to go ahead, and wait.
- **Unfinished items:**
  1. The entire lane: Phases 5+6 unimplemented — ground-and-pound exertion,
     mount stability as a pendulum problem, getup cost; submission holder
     drain + victim struggle effort + tap/escape outcomes; pin exertion,
     kick-out effort vs fatigue, physics setting the 2K26 minigame
     escape-window size.
  2. The ask for Mars (via the coordinator): "The Bannon repo work for the
     ground/submission/pin exertion lane was stopped by a security check on
     the repo's git files — the check says processing them can run code.
     Should I go ahead and work in the repo clone anyway (checkout, edit,
     test, push)?" A yes unblocks the whole lane.
  3. Open questions Mars hasn't answered (plan defaults, do NOT decide):
     taunts rest-or-cost (Phase 7); botch-frequency knob (severity exists,
     keep 1.0); muscle-model visibility (default invisible, keep it).
  4. Grounding notes for the pickup: base is PR #160 head `050d073a`; plan
     doc `docs/LIFTPHYS-EVERY-MOVE-PLAN.md` on PR #129 branch
     (`muse/web-upgrade-exertion-plan`, head `d32f7a72`, OPEN);
     `muse/web-upgrade` head `2bf2c80ef78430da48fb801d4ad70f38714be147`;
     fresh `--no-checkout` clone exists at
     `~/workspace/bannon-upgrade-exertion-d`; disk quota still tight.
  5. Known submission-clip gap (do NOT fix here): `poseHold`/`poseSub` do NOT
     exist; the exertion layer sits on top of whatever submission animation
     exists.

### 11. `web-upgrade-exertion-e.md`
- **Covers:** Lane E — Exertion Phase 7 (transitions/getups/taunts) + AI reads:
  `BANNON_EXERT7` brick; getups under the Hill rate with collapse-on-getup;
  rope running/rebound; Irish whip; taunts rest (plan default); AI move
  selection/pacing/rest-taunts/pressing.
- **Date/version:** 2026-11-20. Branch `muse/web-upgrade-exertion-e` (base
  `muse/web-upgrade-exertion-a` @ `050d073a`, PR #160). PR listed as "(link
  below, once opened)" — no number stated.
- **Claimed state:** All gates PASS (e1–e9 + lift_truth regression 6/6);
  Node preamble 17/17 PASS; syntax sweep 224 + 216 blocks, 0 failures.
  "Lands LAST in the exertion program."
- **Unfinished items:**
  1. PR not yet opened (no number in the doc).
  2. **Taunts rest-or-cost is STILL OPEN for Mars.** This lane implements the
     PLAN's default (pure taunts REST the muscle model slightly). "Do not
     present the rest behavior as his decision." Flip is a one-line profile
     change (`EX.FAMILY.taunt.load` −0.10 → positive, plus the rest step
     becomes a cost step).
  3. Ringtoss (zoneAction CASE 1 / hammer over-the-top) has no exertion
     effort: it sets `state='deliver'` + `_slamPending` directly without
     calling `grappleDeliver`, so Phase 1's delivery effort never engages.
     A delivery-family gap (Lane A's family), noted for a later lane.
  4. Native twin DEFERRED (plan-sanctioned, same as Lane A).
  5. General sprinting cost is Lane B's (Phase 3 run-up); this lane charges
     rope running (rebound) only — a SHIFT+dir sprint outside a rebound is
     untouched.
  6. The AI never whips (no BT whip node); the whip hook covers every whip
     path if one is ever added.
  7. `instant_fresh` 'interrupted' in batch 4 (Lane A gate b FAIL) — diagnosed
     as a pre-existing flake (watchdog `_stuckT` carried over), NOT a Lane E
     regression; same signature as Lane A's batch-2 interruptions.

### 12. `web-upgrade-feelvideo.md`
- **Covers:** FEEL-VIDEO capture-only lane: video proof of the
  `BANNON_GAMEFEEL` brick (PR #151) working in the LIVE deployed game
  (http://132.145.194.139/bannon/BANNON_v150.html). Matchup VIPER (P1, driven)
  vs BANNON (P2 CPU), phone viewport 390×844.
- **Date/version:** No explicit date in the doc; covers PR #151's deployed
  brick. Evidence under `~/workspace/bannon-upgrade-feelvideo/` (~28 MB) and
  VM copies at `/home/ubuntu/bannon-feelvideo/`.
- **Claimed state:** Capture lane complete — reels delivered (`feel-on_reel.webm`
  17 s, `feel-on_big-hits.webm` 10 s, `feel-off_reel.webm` 19 s,
  `feel-on_slowmo-replay.webm` 8.8 s) with frame-by-frame verified timestamps.
  No repo changes, no deploy changes.
- **Unfinished items / flags:**
  1. Rope-tangle regression IS visible in these videos (a rope hangs diagonally
     across the ring). "PR #159 fixes it but is not deployed yet. Noted, not
     fixed, per lane instructions."
  2. There is NO full kill-switch for the brick: `BANNON_GAMEFEEL.enabled=false`
     restores legacy white-noise shake only; hit-stop law and finisher-KO
     slow-mo are NOT gated by `enabled` and keep firing. The OFF video is a
     shake-only contrast. No engine change was made to add a fuller switch.
  3. Post-KO flow (observation, not a failure of this lane): after a KO, the
     match does NOT end — both fighters come back around 55% hp and the fight
     continues (gameState stays 'fight'). "Worth a look by the gameplay lane."
  4. The engine has an hp-restore mechanic whose exact source is unidentified
     (~600 hp/s real-time; the round system is infinite-time so it is not
     `nextRound`).
  5. Suggested follow-up, not done: a closer camera (e.g. a narrower
     `__baseFov`) would make individual hits read bigger.
  6. Direct `applyDamage()` call from the console throws a Rapier (Rust/WASM)
     aliasing error — only the direct console call; in-game damage paths are
     unaffected.

### 13. `web-upgrade-frontend.md`
- **Covers:** Frontend lane (workstream 4): HUD2K wired into GameClient,
  `BANNON_HUD_BRIDGE` in the engine, per-wrestler MODEL + MOVESET pickers,
  CreationSuite model + parts mixing, upgraded defaults, sculpt fixes (9a/9b),
  canon backfill (9 canon cast members into the spawnable roster).
- **Date/version:** 2026-11-19. Branch `muse/web-upgrade-frontend` (off
  `muse/web-upgrade` @ `3d085da2`).
- **Claimed state:** "work complete, verified locally, awaiting coordinator
  merge. The hosting lane runs the live play test — nothing here was verified
  in a real browser against the deployed Pages site." `frontend_verify` run 6:
  40/41 PASS (single FAIL: rope-build flakiness); `models_verify` 5/5 PASS
  (sculpt fixes); rope truth 10/10 PASS. No PR number stated.
- **Unfinished items:**
  1. Merge pending — awaiting coordinator merge (no PR number in the doc).
  2. No full GameClient-in-browser visual check: the React app has NO servable
     entry in this repo (root `index.html` contains no `main.tsx` reference
     or root div — it is the stale v116 engine file; root `package.json` has
     only 8 server deps). "Serve GameClient" is an open item for the hosting
     lane.
  3. `.src.html` lacks `BANNON_SCULPT` entirely (pre-existing drift) and has
     older default URLs. Porting the whole sculpt system to `.src.html` is
     out of scope; the sculpt fixes are v150-only.
  4. `SYNC_SUPERSTAR_DNA` has no engine consumer (pre-existing dead path).
     CreationSuite model/part picks persist in the profile but are not
     applied in-ring yet — engine-side application is future work.
  5. Per-limb damage percentages don't exist in the engine (only dislocation)
     — HUD2K limb damage shows dislocation only until a limb-damage system
     lands.
  6. No KO match type → `danger` always false. No in-match manager vitality
     → `managers` always [].
  7. p3/p4 multi-man slots: the engine select-screen cyclers dim (the active
     character can't be determined); per-character picks still apply at spawn
     once set from p1/p2.
  8. Quick-fight path (no `MATCH_SETUP`): stored PROCEDURAL picks don't apply
     (only via select-screen / `MATCH_SETUP` paths); GLB picks apply
     everywhere via `CHAR_MODEL`.
  9. `driveAttireTo` clicks trigger `spawnPreview` per click (up to 12, heavy
     but user-initiated; 0 clicks in the common case).
  10. The model lab's `assignCharModel(ck, null)` clear is overridden at next
      boot by the per-key restore (documented behavior).
  11. Rapier loads from the esm.sh CDN at runtime; in offline/sandboxed
      contexts ropes stay unbuilt. A vendored Rapier for production is a
      hosting-lane call.
  12. Dive-clip playback gap and submission-clip path gap (from the physics
      handoff — not this lane). G9 (eyes on the Gore) still needs a live look.
      HUD2K's header notes a future 2K26 two-meter extension (5 sig + 5 fin)
      — the engine has a 3-stock bank, so the 2K25 meter is the right fit now.
  13. Live play test for the hosting lane (later done by the hosting lane —
      see web-upgrade-hosting.md; the frontend doc predates it).
  14. Theory's spawn body: she spawns in the shared brawler body
      (`assets/models/WRECK_PATTERSON.glb`) because the engine's female branch
      never fires for roster characters — models-lane data-model fix (later
      resolved by the theory lane, PR #150, per web-upgrade-theory-model.md).
  15. Rope visual finding — TOP open item at the time: in-fight ropes tangled
      zigzag (later addressed by ropes-fix + ropefix lanes).
  16. Performance: no perf change shipped — boot is parse-bound (~26–32 s to
      DOMContentLoaded; a player tapping FIGHT in the first ~25 s gets the
      base game without the upgraded systems). "A future lane could split the
      file or defer the default model load — that is engine surgery, not
      frontend work."

### 14. `web-upgrade-hosting.md`
- **Covers:** HOSTING lane: deploy of the game to the Oracle VM
  (http://132.145.194.139/bannon/), nginx location, deploy tree builder,
  phone-sized play test, two deploy gaps found and fixed (KayKit 404s,
  `.jgz` probe storm).
- **Date/version:** 2026-11-19. Branch `muse/web-upgrade-hosting` (off
  `muse/web-upgrade` @ `6eec7cde`).
- **Claimed state:** "DEPLOYED + PLAY-TESTED." Final run 8: 56/56 PASS
  (run 6 also 56/56; run 5 46/56 pre-`.jgz` fix; run 7 54/56 — ropes
  tangled that fight). Deploy tree 3,297 files, 3,427.5 MB; engine sha256
  `d50844dc6237791c...`.
- **Unfinished items (the doc's own numbered open items 1–14):**
  1. GameClient-serving gap — React app has no build/serve entry.
  2. Rapier still loads from the esm.sh CDN (vendoring deferred).
  3. Env-venue GLBs (`assets/models/env/`, 195.5 MB) not deployed — free-roam
     only; deploy if free-roam ships on the web.
  4. G9 ultimately needs Mars's eyes (Gore clip-log PASS, mid-flight frame
     NOT captured — the 0.43 s clip plays in 1–2 game-frames at ~1 fps under
     SwiftShader).
  5. Public HTTPS for the game waits on the arcade lane's OCI 8443 ingress
     rule (needs Mars's Oracle sign-in). Local 8443 smoke check passed.
  6. Phone browsers with HTTPS-First may upgrade the http:// game link to
     https://132.145.194.139/ — port 443 is the ttyd terminal (another lane; no
     auth on it as of 2026-11-19).
  7. VM disk was 5.6 GB free (98% used) at the last check (2026-11-19) —
     watch disk before the next big deploy.
  8. `assets/BANNON_mocap_full_data.json` + `assets/audio/dbz.m4a` are
     referenced by the engine but absent from the repo (pre-existing).
  9. **Ropes CAN tangle during a real fight (REAL game defect, intermittent —
     for the ropes-fix/physics lane, NOT hosting).** Run 7 measured rope 5 at
     maxAdjY 0.499 m / maxDisp 2.909 m with visibly crossed ropes; run 8 was
     straight. (Later addressed by the ropefix lane, PR #159.)
  10. White pixelated blob, center-frame (unresolved, likely a SwiftShader
      artifact — most likely the FIRE PIT fire/particle effect rendering
      wrong under SwiftShader). Needs a real-GPU look (Mars's phone).
  11. 100 moveset moves have no clip file (content gap, for the physics lane)
      — e.g. `MADE_PANTERA_BATTLE_ITSELF`, `MADE_PANTERA_HONEST_HOLD`,
      `T7_KING_*`, `DIVING_HEADBUTT_GABLE__RECV`. ~514 of the ~600 failed
      requests per run are these.
  12. Select-screen plates clip at 390 px (P1/P2 plates run past both screen
      edges) — a frontend-layout item.
  13. Pantera/Yukihyō default GLBs are large vs the engine's 60 s model
      ceiling (Pantera attire01 23.6 MB static; Yukihyō attires ~33 MB each)
      — the models lane may want smaller defaults.
  14. Daemon API not deployed (by design): the engine calls
      `/api/commentary/*`, `/api/forge/characters`, `/api/list-mocap-files`,
      `/health` — no backend runs on the VM, so these 404; the engine
      tolerates the failure. Deploying `bannon-daemon` is a separate decision.

### 15. `web-upgrade-loadorder.md`
- **Covers:** LOAD ORDER lane: real GLB models load fast; procedural body
  opt-in only (never first, never while loading, never on stall/failure).
  9 leaks found and fixed (S1–S15), parse cache, `BANNON_LOAD_GATE` brick,
  background roster preload, loading indicator.
- **Date/version:** 2026-11-20. Branch `muse/web-upgrade-loadorder` (off
  `muse/web-upgrade` @ `bcda83c`, the integration-branch head). Base for the
  PR: `muse/web-upgrade`. (The redeploy doc identifies this lane's PR as
  #153, head `1c17f1b`.)
- **Claimed state:** "IMPLEMENTATION COMPLETE — verified, committed on
  `muse/web-upgrade-loadorder`." Syntax sweep 225 + 217 blocks, 0 failures;
  lean match run PASS (match binds from cache in 744 ms); `models_verify`
  5/5 PASS. "NO MERGES — Mars reviews first."
- **Unfinished items:**
  1. PR #153 — merged only into the redeploy lane's local VM merge; "Nothing
     was pushed to any branch. Nothing was merged into any remote branch"
     (per the redeploy doc). Remote merge pending.
  2. Select-open latency (186 s in the baseline run) is dominated by
     `renderRoster` + portrait pumping on a loaded box, not by model loading.
     "A select screen that takes 3 minutes to open after the FIGHT tap is its
     own bug — it belongs to a frontend/perf lane, not the load path."
  3. Portrait busts: characters with no GLB default get a procedural-bust
     thumbnail (`buildBust`) on their card. "Mars may read a bald bust as
     'procedural' on the select screen. A portraits-lane follow-up could
     render archetype-base bodies for the bust cases (the data exists:
     `archetypeBodyFor`)."
  4. `_modelFailed` staleness (fixed for the watchdog path, noted generally):
     any code reading `_modelFailed` as "this fighter has no model" is wrong
     — it is a sticky diagnostic that used to survive a successful bind.

### 16. `web-upgrade-mocapkit.md`
- **Covers:** MOCAP KIT lane: expanded the mocap/animation toolkit —
  `clean_clip.py` (cleanup + foot-lock), `smpl_to_clip.py` (SMPL bridge),
  `inbetween.py` (transitions), `motion_match.py` (query half),
  `fetch_datasets.sh` (licence-gated downloads), registry + wiring edits.
  Plus teardown/research verdicts on GPU video-mocap tools and free-tier AI
  animation tools.
- **Date/version:** 2026-11-19. Branch `muse/web-upgrade-mocapkit` (off
  `muse/web-upgrade` @ `5526397`).
- **Claimed state:** Tools built, wired, smoke-tested (4/4 PASS twice).
  "Nothing here was merged; the coordinator merges." No PR number stated.
- **Unfinished items:**
  1. Merge pending (coordinator merges; no PR number in the doc).
  2. Run the downloads: `fetch_datasets.sh 100style cmu` (2.6 GB total —
     100STYLE 1.47 GB + CMU BVH ~1.1 GB) — "best on the Oracle VM, then
     ingest into the repo." URLs verified reachable (HEAD 200 + Zenodo API
     record) but downloads NOT run in this lane.
  3. Browser queue (6 items, needs a live browser): (1) WHAM licence page —
     confirm model-weights licence; (2) OpenCap Monocular repo — resolve the
     Apache-2.0 vs PolyForm NC conflict; (3) Truebones Gumroad — re-confirm
     CC0 packs + bulk download; (4) KinemIQ — 285 cleaned clips, bulk pull
     needs clicking through the export flow; (5) ACCAD bulk — check for a
     bulk/zip download; (6) Plask terms — confirm commercial use on the free
     tier (currently unstated). "WHAM weights + OpenCap licence are the two
     that could change a verdict."
  4. A real video through `video_to_clip.py --clean` (needs footage + the
     MediaPipe model download) to confirm the cleanup pass on a real capture.
     No live video capture tested in this lane (no camera, no test footage).
  5. GPU lane (when a GPU exists): WHAM or GVHMR for world-frame capture,
     outputs converted through the SMPL bridge — study-only motion, reference
     and dev builds only.
  6. Motion2MixamoRig as a candidate second capture path if a Mixamo-rigged
     output is ever wanted directly (CPU-able, study-only via GVHMR/SMPL-X).
  7. CLIFF (mesh recovery): UNVERIFIED — repo `hs-yn/CLIFF` returns 404 via
     the GitHub API; GPU + SMPL-gated anyway, "so no loss to the pipeline."
  8. 4D-Humans / ROMP licences: SEARCH-VERIFIED only (GitHub API metadata;
     no LICENSE file at either repo root). Both SMPL-gated and study-only
     regardless.

### 17. `web-upgrade-models.md`
- **Covers:** MODELS lane (workstream 1): imported GLB models as the default
  roster/appearance for the live web engine; canonical data
  `src/data/model_sources.json` (34 characters, 76 model sources, 33
  defaults); engine wiring generator; roster JSONs (32 → 59 entries); CPU
  auto-rig of the four Numbered (rigid part assignment).
- **Date/version:** 2026-11-19. Branch `muse/web-upgrade-models` (off
  `muse/web-upgrade` @ `1c72d11c` — NOT the brief's `4404c360`; the base
  moved during the lane).
- **Claimed state:** "COMPLETE — code complete, verified, committed on
  `muse/web-upgrade-models`." Headless harness run 7: 4/5 PASS (Pantera FAIL
  on height only — later fixed by the frontend lane's sculpt height lock,
  per web-upgrade-frontend.md). skinqa 4/4 PASS; model-wiring audit PASS.
  No PR number stated.
- **Unfinished items:**
  1. PR/merge status not stated in the doc (committed on the branch; no PR
     number given).
  2. `skinqa` `handMoved` is always 0 (script bug — it reads the hand position
     after the pose rotations are set both times). Harmless to the verdict,
     but the metric is vacuous.
  3. Canon discrepancy (NOT changed by this lane): the import log groups
     Titan, Wreck Patterson and Master Sensei under the canon book cast, but
     the engine flags all three `canon:false`. Recorded as `engine_canon`;
     "the canon call belongs to Mars/the coordinator."
  4. `BANNON_v150.src.html` is an older snapshot: pre-existing default/alt
     URLs use older filenames (e.g. `CAIN_ELIAS_gear.glb` vs
     `CAIN_ELIAS_gear_repaired.glb`).
  5. `CHAR_MODEL_DEFAULTS` already had duplicate keys (JAGER, MAIME — last
     row wins). This lane replaced only the effective (last) row per changed
     key and left shadowed duplicates untouched.
  6. 91 of 143 characters have no model wired (procedural by design,
     pre-existing).
  7. UniRig remains the documented upgrade path for the Numbered rigs (needs
     GPU) — the shipped rigs are rigid-segment, "not as smooth as UniRig's
     learned skinning."
  8. Resolved by the frontend lane (not counted as unfinished): the two
     sculpt findings (Pantera a2 +15% stretch; sculpt poisoning bounding
     boxes of quantized GLBs) were fixed in web-upgrade-frontend.md items
     9a/9b, verified 5/5. Theory's missing default was resolved by the theory
     lane (PR #150).

### 18. `web-upgrade-physics-study.md`
- **Covers:** Physics references study (research only, no code): Casual Pro
  Wrestling, Gang Beasts, Human Fall Flat — grab, momentum, weight,
  floppiness, recovery — from public sources only. Deliverable:
  `docs/physics-references/` (one file per game + synthesis + verify log).
- **Date/version:** 2026-11-19. Branch `muse/web-upgrade-physics-study` (off
  `muse/web-upgrade` @ `6eec7cde`).
- **Claimed state:** Study complete. 27 design inputs (DI-01–DI-27) mapped to
  the exertion plan's Phases 0–7. Evidence labels: 27 FETCH-VERIFIED, 2
  SEARCH-VERIFIED (full page text), 8 SEARCH-VERIFIED (snippets), 0
  UNVERIFIED, 0 BROWSER-GATED. "The author has not played any of the three
  games; every feel claim is traced to a cited source."
- **Unfinished items (research gaps — "What could NOT be verified"):**
  1. CPW's exact lift formula (Strength vs. Weight) — described in the manual,
     never published in full. Only the counter formula is published.
  2. Whether CPW's v0.14.20 counter formula is still current at 0.19.3.
  3. Gang Beasts grab-break forces, lift forces, body masses — never published;
     non-KO get-up timing has no source; the 2018 KO numbers carry the
     developer's own "some values have changed" caveat.
  4. Human Fall Flat joint torques, grab force limits, body mass — never
     published; get-up mechanics inferred from control lists, not stated.
  5. Note: the exertion plan lives in the program workdir
     (`~/workspace/bannon-upgrade-program/liftphys-every-move-plan.md`), not
     in the repo — the synthesis maps to its Phases 0–7 by section reference.

### 19. `web-upgrade-physics.md`
- **Covers:** Workstream 3 (PHYSICS MOVES): AKI retarget in — No Mercy / VPW2
  clips drive Bannon's physics (Rapier motors chase per-frame joint-position
  targets), plus Pantera/Yukihyō's King movesets from Tekken. Converters,
  429 new clips, data wiring, engine bricks, gates G1–G10.
- **Date/version:** Last updated 2026-11-19. Branch `muse/web-upgrade-physics`
  (off `muse/web-upgrade` @ `4404c360`). No PR number stated.
- **Claimed state:** "The AKI retarget is IN." G1–G5 ALL PASS; T1–T5 ALL PASS;
  G6/G7/G8/G10 PASS (2026-11-19, headless gate). G9 NOT YET SHOWN TO MARS.
- **Unfinished items (the doc's own 13 open items):**
  1. G5 handedness (AKI): no labels in the bank. Needs a footage/browser check.
     (Tekken T5 verified the coordinate swap + L/R mapping.)
  2. G9: show Mars the Gore capture (screenshots + report under
     `dist/playtest/`). The headless harness CANNOT produce a full-speed
     capture — "The full-speed read needs Mars's eyes on the live game (or a
     capture from a real machine)."
  3. Dive-clip playback gap: `poseDive` is fully procedural and never consults
     `DIVE_TYPES[].clip` — the Frog Splash clip is wired as data but a
     dive-clip player doesn't exist yet. Follow-up engine work (phase-map the
     0.25 s impact clip over the 0.78 s dive).
  4. Submission-clip path gap: no dedicated clip path for submissions was
     found (no poseHold/poseSub). Ankle Lock wires data-level; live sub
     animation stays procedural.
  5. Pivot/MV channels' geometric role still unrecovered (plan §5 Q1/Q2) —
     the v1 converter is rotation-only. OM-x/z are dropped in v1 (per plan).
  6. fps assumption: 60 fps for the AKI bank (dur = nframes/60). Unverified
     against footage.
  7. Rock Bottom: converted + validated + in the catalog (editor-available),
     but NOT wired to a library move or position (binding SIDE_SLAM.mocap to
     it would change all side slams).
  8. King voice/sfx `.ogg` + `pantera_leoman_t3real.glb` release asset: listed
     in the handoff, NOT yet fetched.
  9. T8: data-only references in the registry (western-heart holds T8
     clip-maps, no T8 clip data packs).
  10. Yukihyō canon moves (Storm Shadow's Lesson, Whiteout) have no clips —
      recorded in the registry without them. Whiteout's community base FBX is
      pending GPU retarget.
  11. `.src.html` drift: the full-pull lane's FBX CAPTURES/PAIRS entries are
      missing from `BANNON_v150.src.html` (pre-existing, not this lane's).
  12. The four + Pantera/Yukihyō are not in the HTML engine's spawnable roster
      (they're 2K-system characters). Spawning them in-engine is a
      roster-integration task for another lane.
  13. `assets/mocap/` is not in this lane's sparse checkout, so the combat
      mapper's scored entries can't be regenerated from here (the override
      path was verified separately).

### 20. `web-upgrade-physicspull.md`
- **Covers:** Physics + game-feel pull-in: the `BANNON_GAMEFEEL` brick
  (hit-stop law, Eiserloh trauma shake, impact router, finisher-KO slow-mo,
  DI-06 victim resistance), calibrated from live measurement.
- **Date/version:** No explicit date in the doc; branch
  `muse/web-upgrade-physicspull` (off `muse/web-upgrade`). PR #151 (open, NOT
  merged — Mars reviews first).
- **Claimed state:** "DONE — brick injected, slope calibrated from live
  measurement, smoke test 43/43, in-engine gate 8/8 green (run 6, exit 0)."
- **Unfinished items:**
  1. PR #151 open, NOT merged (Mars reviews first).
  2. Roll is a documented follow-up: the trauma shake is translation-only in
     v1; roll needs the `lookAt`-line edit in 2 functions × 2 files. The
     brick's structure supports it.
  3. Pre-existing Rapier WASM error: "recursive use of an object detected
     which would lead to unsafe aliasing in rust" fires ~3/s during a match
     (167 in one calibration run). Never stopped the game. Not caused by this
     lane. "Worth a look by the physics lane."
  4. Move-name resolution is non-deterministic: the move object is mutated
     between `startAttack` and `applyDamage` (CAL JAB arrived as "SHOVEL
     HOOK"; powers are post-multiplier values). Any future harness depending
     on a move name at `applyDamage` time must handle this.
  5. `Fighter.stamina` is a rate-gated accessor (Brick 128): a plain
     `v.stamina = 0` only drains 55% of the gap. Harnesses needing exact
     stamina must write `_staminaRaw` directly.
  6. three-mesh-bvh DEFERRED (mobile perf risk). Not pulled in: Jolt (native
     lane owns it); MuJoCo/Bullet/Box2D/PhysX/fullik; Havok/PhysX teardowns
     (transferable architecture is what Bannon already has).
  7. If the native laws change, the brick's mirrored constants should be
     re-checked against them (Jolt overlap / mirror pattern).
  8. 52 gitleaks `generic-api-key` hits in the engine files are ALL
     pre-existing (verbatim in HEAD, none in added lines). Flagged, not
     introduced here.

### 21. `web-upgrade-redeploy.md`
- **Covers:** Redeploy lane: merging PRs #150–#153 into the LIVE game on the
  Oracle VM (local-only merge, never pushed), incremental redeploy (51 files
  + 46 gzip twins), two 56-check phone playtests (55/56 both times), and the
  rope-tangle regression investigation.
- **Date/version:** 2026-11-20 (00:03–06:40 EST). Live game
  http://132.145.194.139/bannon/. Local merge branch
  `muse/web-upgrade-redeploy-local`, base `muse/web-upgrade` @ `c84407a0`.
- **Claimed state:** "All four open PRs are now in the DEPLOYED game. Merge
  was clean (4/4, zero conflicts)." BUT: the only failing check is "ropes
  straight in-fight," which the lane "proved is a real regression introduced
  by PR #152's engine fixes (E1–E4)." **This attribution was later disproven
  by the ropefix lane (see Contradictions).** "I did NOT roll back — that
  decision belongs to the coordinator / Mars."
- **Unfinished items (the doc's own open items 1–5):**
  1. Rope regression (PR #152, E1–E4) — "the one real blocker. Retarget lane
     to fix; re-run the rope settle probe to confirm before calling the deploy
     done." Suspects in order: E1 poseGuard gate, E2 spring tightening, E3
     model-Y follow, E4 `_calm`. (Superseded: ropefix lane exonerated E1–E4
     and fixed the underlying fragility in PR #159 — see
     web-upgrade-ropefix.md.)
  2. Decide on rollback vs. ship-with-known-issue. Rollback is ready (live
     run-8 engine backed up at `/home/ubuntu/BANNON_v150.html.run8-backup`,
     sha256 `d50844dc…`; old clips in git at `6eec7cde`).
  3. Rapier error storm — watch item: run 1 logged 685 identical page errors
     (`recursive use of an object...`); run 2 had 0 and four focused probes
     had 0. "If it recurs with the rope fix in place, it is a separate bug."
  4. PR review still pending with Mars — "nothing here changes that: no branch
     was pushed or merged remotely. The deployed game is a deploy artifact of
     the local merge, not a branch state."
  5. The playtest's own Gore frames (08–10) are byte-identical (frozen at ~1
     fps SwiftShader during entrances) — the phase-posed capture is the real
     Gore evidence, not those three frames.
  - VM disk: 2.8 GB free at the end of the lane.

### 22. `web-upgrade-regression.md`
- **Covers:** Regression investigation — Mars's report that the physics "was
  kind of halfway built... usually really good like three or four months ago
  but then it got broken like the sine wave struggle lift." Exhaustive diff of
  `BANNON_v150.html` between the known-good August engine and the current base.
- **Date/version:** 2026-11-19. Branch `muse/web-upgrade-regression` (off
  `muse/web-upgrade` @ `6eec7cde`). Investigator: regression lane (subagent
  session 06d1159e).
- **Claimed state:** "INVESTIGATION COMPLETE — NO ENGINE BREAK FOUND. No
  engine files changed on this branch. This doc is the deliverable. Do not
  merge as a fix — there is no fix here, because the engine code was never
  broken." Core proof: base `poseGrab` byte-identical Aug 4 → Sep 5 → Oct 23;
  all 5 `poseGrab` definitions call through; first `poseGrabbed`
  byte-identical Aug 4 → Nov 19; DSS/stamina/springs/`BANNON_REACH.liftCheck`
  unchanged. Leading hypothesis for the perceived break: the Oct 5 model
  promotion (`ae9cf1aea8`, 46 model URLs swapped to repaired 58-joint GLBs)
  changed how visibly the physics reaches the screen.
- **Unfinished items (verification NOT done — blocked by an execution-risk
  notice 2026-11-19 ~23:07 EST; the go-ahead "has NOT arrived"):**
  1. Get the go-ahead, then reproduce: run `lift_truth.cjs` on the base AND
     on the Aug 4 snapshot in the same harness, with the teeter instrumented
     (log the sine teeter value + chest joint x per frame).
  2. Side-by-side model test: same lift with the August default models
     (`STICKUP.glb`, `BANNON_rigged.glb`) vs the current defaults (cyborg
     STICK-UP, `BANNON_muscular_skinned.glb`). Tests the leading hypothesis.
  3. Ask Mars which surface he plays on (PWA on his phone? APK? local file?
     which wrestlers? which moves?).
  4. Fix the deploy pipeline (billing-blocked Actions) so the PWA stops
     serving the Oct 14 engine: last SUCCESSFUL Pages deploy was
     2026-10-14T19:27Z, head `9df376ec`; every deploy since has FAILED.
     "Mars has NOT seen any November work (LIFTPHYS, presentation standard,
     new models) on his phone."
  5. Re-mirror `.src.html` to `BANNON_v150.html` (missing ~2,800 lines of
     Sep–Oct work) and enforce the mirror rule going forward.
  6. Consider the stamina-scale wart as a follow-up: DSS and the tremble
     wrapper divide by 100 while the tank is ~400, so fatigue effects engage
     only below ~25% tank. Pre-existing since before August — NOT the break —
     but it dulls exactly the struggle feel Mars is asking about.
  7. If the harness shows the teeter IS weak/absent for specific
     wrestlers/moves, the fix goes in as a brick layered like LIFTPHYS did
     (on top of the sine teeter, never replacing it), mirrored to `.src.html`,
     verified by the harness with eyes on frames.
  8. Not run on this branch: `node --check` sweep; lift-suite re-run
     (`lift_truth.cjs` / `lift_model_parity.cjs`); gitleaks pass (should be
     run by the coordinator before merge). No local git commands at all —
     the branch was created and pushed via the GitHub Git Data API.
  - The go-ahead needed (for the parent to request from Mars in plain words):
    permission to run git commands and the Playwright harness inside the
    local clone (`~/workspace/bannon-upgrade-regression`).

### 23. `web-upgrade-retargetfix.md`
- **Covers:** Retarget Fix — the Gore / AKI spear launch + sell: converter v2
  (whole-body ride + floor-aware leg IK + gate G6), engine fixes E1–E4
  (poseGuard clip gate, Spring3 tightening, model-Y follow, `_calm` false
  during clip drive), all 46 v1 AKI clips regenerated.
- **Date/version:** 2026-11-20. Branch `muse/web-upgrade-retargetfix` (off
  `muse/web-upgrade`). PR #152 (base `muse/web-upgrade`, 1 commit, 51 files;
  pushed via the Git Data API).
- **Claimed state:** "DONE — fix implemented, verified (syntax + converter
  gates G1–G6 + two re-captures + live-path gate G6–G8/G10 all pass), PR open
  for Mars's review."
- **Unfinished items:**
  1. PR #152 open, awaiting Mars's review (merge status not stated).
  2. `driveReceiver` contact-phase offset: the receiver clip plays at the same
     phase as the attacker, so the live sell starts reacting before contact.
     Offset the recv phase to start at CONTACT. (Candidate follow-up, out of
     scope for this lane.)
  3. Full knockdown sell: the generic recv clip sinks to 0.53 m but never
     falls to the mat. A physics-driven fall layered on the reaction (or a
     better receiver clip from the bank) would complete the sell.
  4. G3's lean threshold (0.03) passes with a thin margin (true gain 0.035)
     because the Rock Bottom's real signature is the arch-back, not a forward
     pitch — a future gate could assert the backward lean instead.
  5. Run-1 one-frame tan/unattired figure beside the attacker at f13 — most
     likely the procedural body peeking through during the fastest pose
     transition. Did NOT recur in run 2 (`proc=none` everywhere). "Recorded
     as an open item for the models lane, not a retarget failure."
  6. Note: the receiver clip's limits are data, not fixable in the converter —
     `AKI_SPEAR_P1__RECV` (0x3BB9, 12 frames, 0.2 s) is the GENERIC impact
     reaction; No Mercy has NO dedicated P2 victim clip for Spear.

### 24. `web-upgrade-ropefix.md`
- **Covers:** Rope-Tangle Fix — the PR #152 E1–E4 regression investigation and
  fix. M1/M2/M2b/M2c mirror ablations, the re-anchor diagnosis, and the fix
  (rope recovery net + stuck-body re-anchor), commit `ff10c83`.
- **Date/version:** 2026-11-20. Branch `muse/web-upgrade-ropefix` (off
  `muse/web-upgrade-retargetfix` @ `0f6ed999`). PR #159 (vs `muse/web-upgrade`,
  stacks on #152; fix commit `ff10c83`).
- **Claimed state:** Fix done and verified — stress probe PASS on the fixed
  mirror (worst 0.514 / 0.643 vs M2c unfixed 0.695 / 3.349); settle probes ×2
  PASS in substance; Gore capture PASS (receiver pelvis peak 1.015 m);
  `models_verify` 5/5; full 56-check phone playtest run 2: 55/56 with the
  ROPE CHECK PASSING (maxAdjY 0.148, maxDisp 0.192). **Key finding: E1–E4 are
  EXONERATED** (M1 mirror still tangles); the v2 clips are NOT the trigger
  either (zero AKI drives in the stress probe, yet ropes tangle 3/3). The
  tangle is a chaotic event in a fragile system (spawn/teleport drag-back +
  non-recovering ropes); the old engine tangles too (playtest run 7).
  - Internal inconsistency: the doc's TL;DR says "the fix, verification, and
    PR are still to come," but §4–5 describe the fix commit, PR #159, and
    full verification. The TL;DR is stale relative to the body.
- **Unfinished items:**
  1. PR #159 — merge/deploy status: the feelvideo doc states "PR #159 fixes
     it but is not deployed yet." This lane does NOT touch the live game.
  2. Settle bar, honestly: the strict ≤0.08-on-all-samples bar is exceeded by
     transient lean bows (worst 0.258 adjY in settle #1, 0.141 in #2). These
     are physical and recover fully; the tangle signature is gone with an
     order of magnitude of margin. "If a future lane wants the settle numbers
     lower, the knob is tensionXZ — but the rope brick's own comment warns
     against stiffening it."
  3. Hierarchy check: the one playtest failure (both runs) is pre-existing in
     the #152 stack (identical on pristine #152 — p1Alt is dropped by the
     card-UI select path, so `_forceProc` is never set). "Confirm it passes
     on the merged integration branch (the redeploy lane's merged runs passed
     it)."
  4. VM mirrors cleanup pending: `/home/ubuntu/bannon-ab-ropefix` (:8937),
     `bannon-ab-m1` (:8933), `bannon-ab-m2` (:8934), `bannon-ab-m3` (:8935),
     `bannon-ab-m4` (:8936), `bannon-ab-152pristine` (:8938),
     `/home/ubuntu/bannon-gore-ropefix` (port 8917), probe logs/JSONs in
     `/home/ubuntu/bannon-playtest/`. "Remove them when the coordinator is
     done verifying — VM disk was ~1.9 GB free."
  5. Attribution correction (important): "Do not describe this PR as
     'reverting/fixing E1–E4' — E1–E4 are intact and load-bearing for the
     Gore."

### 25. `web-upgrade-ropes-fix.md`
- **Covers:** Ropes fix lane — the two defects the frontend lane found:
  (1) tangled ropes in-game (frame-dt spring evaluation unconditionally
  unstable past dt = 2/ω ≈ 0.033 s); (2) flaky build at menu (race between
  two world-creation paths, no menu retry). Fix: per-substep springs +
  reliable build.
- **Date/version:** 2026-11-19. Branch `muse/web-upgrade-ropes-fix` (off
  `muse/web-upgrade` @ `1a5eaf96`). No PR number stated.
- **Claimed state:** "both defects fixed and verified. Ropes are provably
  straight in-game and reliably built at menu. Hosting lane still runs the
  live play test." Truth harness 14/14 PASS; `frontend_verify` run 1: 41/41
  PASS; syntax sweep 222 + 214 blocks, 0 failures.
- **Unfinished items:**
  1. PR/merge status not stated in the doc (no PR number given).
  2. Hosting lane live play test — still to run after merge (per the task).
     (The hosting lane's runs 7–8 later ran against the deployed game; run 7
     still showed a tangle — see web-upgrade-hosting.md and ropefix.)
  3. P1f boundary: a world destroyed by hand AFTER a successful build does not
     rebuild at menu (the boot retry is bounded by design). No engine path
     destroys the world post-boot; ropes DO rebuild on the next fight.
     Documented as a boundary test, not a gate.
  4. Timestep mismatch — a physics-lane/coordinator decision: `world.timestep`
     defaults to 1/60 and the game never sets it, while `BPHYS.step`'s
     accumulator counts each `w.step()` as 1/120 — so the world advances 2×
     the rate BPHYS's bookkeeping assumes. "Leave as-is (everything is tuned
     under it) vs set `world.timestep = 1/120` engine-wide with full
     re-validation of all physics feel." "Do NOT 'correct' the spring dt to
     1/60 without re-validating the bow/lean/rebound tuning."
  5. `frontend_verify` HUD-sample race (frontend lane's harness, not touched
     here): in runs 2–3 the check "iframe: HUD sample names the right
     fighters" failed with `hudSample: null` — a snapshot-vs-heartbeat race,
     not a product failure. Suggested fix for the harness owner: wait for a
     *live* sample instead of any message. "Left untouched — the frontend
     lane owns that harness."
  6. Transient overshoot: after a fresh build the sag overshoots to
     ~0.07–0.09 m in the first ~3 s before settling to ~0.054 m. Pre-existing
     tuning (weak damping 0.25), not a defect of the fix.

### 26. `web-upgrade-ropes.md`
- **Covers:** Workstream 2 — ROPES + RING: real Rapier physics ropes
  (`BANNON_ROPES_RAPIER`, 12 ropes, 108 bodies), real ring GLB as default
  (`BANNON_RING_GLB`, `assets/ring/bannon_ring.glb`, 818 KB, built in
  Blender), arena creator ring builder on the K2 kit.
- **Date/version:** 2026-11-19. Branch `muse/web-upgrade-ropes` (off
  `muse/web-upgrade` @ `4404c360`). No PR number stated.
- **Claimed state:** "done, pushed, verified headless. Live in-browser check
  still needed — no Chrome/Playwright on this VM, so the game itself was
  never opened here." Rope truth harness 10/10 PASS; syntax 218 + 210 blocks,
  0 failures.
- **Unfinished items:**
  1. PR/merge status not stated in the doc (no PR number given).
  2. NOT verified (needs a browser): the game actually loading the GLB
     in-page, the ropes reacting in a live match, the panel buttons, the
     creator-to-game localStorage flow. "The live check is the parent/
     coordinator's job (or Mars on his phone)." (Partially covered later:
     the hosting lane verified `BANNON_RING_GLB.info().status === 'glb'` and
     ropes built live in run 8.)
  3. The GLB mat is solid dark canvas + accent border/ring — no baked BANNON
     logo texture (the procedural ring's canvas texture has one). A baked mat
     texture is a follow-up.
  4. The octagon has no GLB; `switchArena('octagon')` still falls back to the
     procedural ring. An octagon GLB is a separate build.
  5. The Unreal JSONs' square 20 ft ring vs the web's rectangular 7.0 × 5.0 m
     ring is a standing mismatch (pre-existing, not introduced here).
  6. `ROPE_PHYS=false` (rigid ropes) is a console-level toggle; the panel
     offers Rapier on/off, not the rigid fallback.
  7. 2K drop-in: pending the full-pull lane. "No 2K pieces were sourced here
     (that lane owns it, per the brief). When the 2K ring pieces land, they
     drop into the Ring Parts slots."

### 27. `web-upgrade-theory-model.md`
- **Covers:** Theory's model upgrade: she was the ONLY one of 34 characters
  with no rigged model and no default (spawned as the shared male brawler
  body). Path 3 taken: rig + cleanup of her best static
  (`theory_attire01.glb`, Mars's Tripo model) into
  `theory_attire01_rigged.glb` (31.4 MB meshopt, 22-joint Mixamo-style rigid-
  part rig). Paths 1 (modded model search) and 2 (parts-mix) attempted and
  documented as failed/not viable.
- **Date/version:** 2026-11-19. Branch `muse/web-upgrade-theory-model` (base
  `muse/web-upgrade`, head `bcda83c`). PR #150 (commit `dc12184`, 13 files,
  +924/−28, no deletions). "NO merge — Mars reviews first."
- **Claimed state:** Done and verified — height PASS (1.757 m vs 1.70 target,
  ratio 1.034); skin QA PASS; in-game spawn PASS (bound the rigged GLB, 22
  bones, mapped 19); syntax sweep 222 + 214 blocks, 0 failures; gitleaks no
  new leaks. Before/after frames viewed (LOOK-CHECK passed).
- **Unfinished items:**
  1. PR #150 open, unmerged (Mars reviews first).
  2. Known gap left in skinqa: positions are NOT denormalized yet — a model
     with KHR-quantized positions would mis-measure the same way (none
     sampled today). (The weights denormalization fix IS in.)
  3. Attire 2 has a floor-length red cape that "would rigidify into a board
     under a rigid rig — better as a later entrance attire." (Implied
     follow-up; not stated as a committed item.)
  4. ToeBase bones carry ~0 verts (boot toes assign to Foot) — harmless, same
     as the proven Numbered rigs; bones still exist and map.
  5. The rigged GLB's meshopt output has no fallback buffers (unlike the
     Tripo originals) — the decoder path must be exercised.

### 28. `web-upgrade-variants.md`
- **Covers:** Move Variants lane: the variant system (variants as first-class
  library entries with lineage/provenance, numbered naming, display-name
  computation) + the first family — Chokeslam 2–6 derived from the real
  `WRESTLING_CHOKESLAM` capture — and the V1–V5 harness gate.
- **Date/version:** 2026-11-19 (runs into 2026-11-20). Branch
  `muse/web-upgrade-variants` (off `muse/web-upgrade` @ `6eec7cde`). No PR
  number stated.
- **Claimed state:** "IN PROGRESS — data + engine wiring done; base verified
  at ph 0.16 + 0.46 on the rigged GLBs; all 5 variants pass the look-check at
  ph 0.15/0.45. Gate run 5 attempt 1: V1/V2/V3/V5 PASS, V4 FAIL." Run 7
  attempt 1 and attempt 3: V1/V2/V3/V5 PASS, V4 FAIL (maxDmg=0). "The lane's
  core is DONE (variant system + 5 real variants, wired, V1/V2/V3/V5 PASS,
  look-checked at ph 0.15/0.45 in run 5); V4 (gate damage read) + true landing
  frames remain open, blocked on the quota + the two gate fixes above."
- **Unfinished items:**
  1. V4 (gate damage read) still FAIL: max per-drive damage read 0 in attempts
     1 and 3. Attempt 1's cause was the drive-END hp read (wiped by the
     pinfall match-over reset); attempt 3 (with the at-hit capture) STILL
     read 0 — the capture is being diagnosed (run 8). The release itself
     deals 240 (probe-measured, no-freeze).
  2. True landing frames remain open: ALL `_aftermath` sheets from run 5 are
     MISSING (the gate keyed `_aftermath` to ph 0.75, which a mocap delivery
     can never reach — the clip stops at the ph-0.50 release by engine
     design). Run 7 attempt 1 keyed it to the landing STATE but fired late
     (both men standing, not the landing).
  3. In-page freeze hook NOT yet implemented: wrap `_releaseSlam` at gate
     setup to set `TUNE.timeScale=0` the moment the release fires, so the
     game freezes AT the release and the slow poll finds it already frozen.
     Blocked by the disk-quota outage (2026-11-20 ~05:00–05:30 UTC).
  4. Match-end screen fix NOT yet implemented: click REMATCH (or hide the
     result overlay) between drives — the previous drive's pinfall ends the
     match and the result screen (`#btnRematch` / `#btnRematch2`) stays up,
     so later drives' screenshots catch the result screen.
  5. German Suplex Pin family (spec status: queued): derive from
     `AKI_GERMAN_SUPLEX_PIN_P1` (No Mercy decode). Activate by flipping the
     spec status + adding variants, then re-running derivation + builder +
     injector (the brick's VARIANTS table needs the new rows).
  6. KNEELING + SLOW kinds for the Chokeslam family (harvest.py has the
     recipes; not derived in v1).
  7. Editor display_name switch: when the first real collision lands,
     pickers/editors must prefer `display_name` over `name`. The field +
     computation are in place; the display switch is a one-line change per
     surface, deliberately deferred. Note: node `--check` sweep re-run
     pending after the displayName re-injection (~21:40 EST).
  8. Full combat-mapper regen in a checkout with `assets/mocap/` present (the
     FBX download stalled twice in this sparse checkout; running the mapper
     here saw 0 clips and would have wiped the map, so it was restored and
     the override verified by direct application test instead).
  9. CHOKESLAM `.mocap` side effects: binding the base position's delivery
     clip means every move resolving to pos CHOKESLAM now plays the
     WRESTLING_CHOKESLAM clip in delivery instead of the procedural fallback
     — Gooseneck Hoist, Deadlift Chokeslam, and the GHOST_OF_LAHORE / KOBRA
     signatures included. "A behavior change for those moves worth a look in
     the side-by-side review lane."
  10. Procedural-body limitation (proposed engine fix OUT OF SCOPE for this
      lane): `_slamVictimKin` and `poseDeliver`'s mocap branch should take
      the procedural path when the fighter has no model bound
      (`if (f.model && .mocap…)`), so procedural fighters fall back to the
      animated slave rotation instead of freezing in the carry pose. Flagged
      for the engine lane.
  11. Setup-phase poses: the variant positions fall to the generic collar-tie
      setup (the st===1 branches check `gp==='CHOKESLAM'` etc. by exact key).
      Same as the AKI precedent — noted, not fixed.
  12. The delivery-interruption follow-through is still unexplained: why the
      attacker idles right after the release instead of playing the
      procedural follow-through to t>=dur. Every `state='idle'` path was
      reviewed and none fits the evidence. "It does not block the lane...
      Flagged for the engine lane as a follow-up."
  13. The delivery abort (run 4 attempt 2) is UNRESOLVED, flaky: the base
      drive played the clip EXACTLY ONCE (P1 ph 0.02 + RECV ph 0.02), then
      the attacker went to a taunt and idled, the victim walked away, 0
      damage. Attempt 3's drive progressed to ph 0.46 with no abort, so it
      is timing/contention dependent, not a deterministic engine bug. The
      gate now traces the attacker's state every 0.5 s during each drive.
  14. PR status not stated in the doc (no PR number given); the doc mentions a
      deletion check "before push."

---

## Consolidated unfinished work (deduplicated)

Items below merge duplicates named in several docs (each bullet cites its
source docs). Counts: **19 arcade-side, 134 Bannon-side = 153 distinct items**
(versus ~180 per-file mentions — the difference is dedup plus items a later doc
shows resolved; resolved items are listed after the two groups).

### (a) ARCADE-SIDE — moveset creator, console/creator surfaces, hunts, renders, preview clips, animation proofs

**Moveset creator / 2K26 UI pull**
1. Create-a-moveset UI files NOT pulled — `UI/Projects/2K21_CREATE/create_moveset/*.jsfb`
   (13 files, 6,512,304 B; with companions 144,259,128 B). Blocked on disk relief
   AND a complete CAK source (bakedfile01 ~12% present, payload spans are holes;
   bakedfile03 header is a hole; bakedfile02/50 deleted). [2k26-ui]
2. All other UI/Projects + UI/Screens files catalogued (8,073 paths), not
   extracted — same disk + source block. [2k26-ui]
3. CreationSuite model/part picks persist in the profile but are NOT applied
   in-ring yet — engine-side application is future work. (`SYNC_SUPERSTAR_DNA`
   has no engine consumer.) [frontend]

**Console / creator surfaces (GameClient)**
4. GameClient-serving gap — the React app has no build/serve entry in this repo
   (root `package.json` is the `bannon-daemon` Express backend; `vite.config.ts`
   exists but vite/react are not installed; root `index.html` has no `main.tsx`
   reference). [frontend, hosting]
5. No full GameClient-in-browser visual check — standalone renders are the only
   React-side visual evidence; the iframe GameClient path (Phase B) is described
   but not implemented in the verify script. [frontend, 2k26-ui]

**Animation proofs / footage comparison**
6. Footage comparison PENDING for all easymoves moves and all 12 converter-v3
   clips, plus AKI G5 handedness (no labeled ground truth) — the move-review
   lane owns it. No move is claimed to match No Mercy footage yet.
   [easymoves, converterv3, physics]
7. G9 — the Gore at full speed needs Mars's eyes on the live game (or a capture
   from a real machine). Headless harness cannot produce it (clip plays in 1–2
   game-frames at ~1 fps under SwiftShader; mid-flight frame never captured).
   [physics, hosting, frontend]
8. Variants V4 gate damage read still FAIL (maxDmg=0 in attempts 1 and 3) —
   the at-hit capture is being diagnosed (run 8). [variants]
9. Variants true landing frames still open — all run-5 `_aftermath` sheets
   missing; run-7 state-keyed attempt fired late. [variants]
10. Variants in-page freeze hook NOT implemented (wrap `_releaseSlam` to set
    `TUNE.timeScale=0` at the release). Blocked by the disk-quota outage.
    [variants]
11. Variants match-end screen fix NOT implemented (click REMATCH / hide the
    result overlay between drives). [variants]
12. Easymoves verdict disagreement — re-judge 4 borderline moves from the frames
    (Elbow Drop, Flying Lariat, Jab, Uppercut); v1-frame calls vs v2 verdicts
    disagree on all four. [easymoves]
13. Feel-video follow-up: a closer camera (e.g. narrower `__baseFov`) would make
    individual hits read bigger. [feelvideo]

**Hunts / datasets / mocap tooling**
14. Dataset downloads NOT run: `fetch_datasets.sh 100style cmu` (2.6 GB total) —
    best on the Oracle VM, then ingest into the repo. [mocapkit]
15. Mocap-kit browser queue (6 items): WHAM weights licence; OpenCap Monocular
    licence conflict (Apache-2.0 vs PolyForm NC); Truebones CC0 re-confirm;
    KinemIQ bulk pull (285 clips, needs clicking through the export flow);
    ACCAD bulk download check; Plask commercial terms (unstated). WHAM weights
    + OpenCap are the two that could change a verdict. [mocapkit]
16. A real video through `video_to_clip.py --clean` (needs footage + the
    MediaPipe model download). No live video capture tested. [mocapkit]
17. GPU lane (when a GPU exists): WHAM or GVHMR for world-frame capture, outputs
    via the SMPL bridge — study-only motion, reference/dev only. [mocapkit]
18. Motion2MixamoRig as a candidate second capture path (CPU-able, study-only
    via GVHMR/SMPL-X). [mocapkit]

**Renders / portraits**
19. Portrait busts: characters with no GLB default get a procedural-bust
    thumbnail on their select card — a portraits-lane follow-up could render
    archetype-base bodies for the bust cases (`archetypeBodyFor`).
    [loadorder]

### (b) BANNON-SIDE — game engine, physics, arenas, waves, canon, UE5

**Owner integrations / UE5 (HANDOFF_OWNER_CURRENT.md)**
1. Wire WWE 2K26/2K source and systems into Bannon (gameplay, controls/timing,
   character creation/body templates, camera logic/angles, entrances, lighting
   and environment, other new 2K26 features).
2. Wire in the newer Wrestling Empire / MDickie world and files.
3. Pull in Neckbreaker: Visceral Pro Wrestling and Ultra Violence Pro Wrestling
   files if obtained.
4. Pantera/Yukihyō Tekken integration: move data, animations (incl. 42 T3 King
   clips and release asset `leoman-restore-20261020/pantera_leoman_t3real.glb`),
   King voice/sfx `.ogg` — all still in western-heart @
   `967495e630729e4713a6a306eafb41d6a4466d91`, not copied into Bannon.
5. WWE 2K arena-creator source/files and arena assets integration (Unreal side
   ready: `UBannonArenaDefinition`, `unreal/Content/Data/Arenas/*.json`).
6. Unreal migration plan — in progress.
7. PR #95 (zone height fix) and PR #96 (entrance sequence) — both open,
   unmerged.
8. Struggle/botch lifts PR — in progress (no number given).

**Exertion program (Lanes A–E)**
9. PR #160 (Lane A, Phases 0+1) — open, unmerged. [exertion-a, exertion-d]
10. Lane B PR not yet opened (no number stated). [exertion-b]
11. PR #162 (Lane C, Phase 4 dives) — open; stacks on #160. [exertion-c]
12. Lane E PR not yet opened (no number stated). [exertion-e]
13. Lane D BLOCKED — Phases 5+6 (ground/subs + pins) entirely unimplemented;
    needs Mars's explicit go-ahead after the execution-risk notices. No branch
    cut, no PR opened. [exertion-d-BRIEF]
14. Native twin DEFERRED for the whole exertion program (plan-sanctioned) — the
    JS model is the reference; no native mirror for Phases 0–7.
    [exertion-a/b/c/e]
15. Victim's own exertion is partial — resistance reads stamina/poise, not the
    victim's `_exert` state directly. Full victim-side exertion is a later-lane
    refinement. [exertion-a/b/c]
16. Interrupted deliveries — probed, NOT reproduced (3 cases, hpDelta 0);
    intermittent race/timing cause suspected; harness now carries a probeLog.
    [exertion-a] (Lane E found the same signature in batch 4: watchdog
    `_stuckT` carried over — pre-existing flake, not a Lane E regression.)
17. Blocked strikes: resistance couples into running drives but not into blocked
    strikes. Later lane. [exertion-b]
18. Ringtoss (zoneAction CASE 1) has no exertion effort — delivery-family gap
    for a later lane. [exertion-e]
19. General sprinting cost outside a rebound is untouched (Lane B's Phase 3
    run-up; Lane E charges rope running only). [exertion-e]
20. Taunts rest-or-cost STILL OPEN for Mars (plan default implemented: pure
    taunts rest; do not present as his decision). [exertion-e, exertion-d]
21. Perch auto-exit window is base-game (3.4 s corner / 4.0 s rope); a perch
    crash needs ~2.9 s of teeter growth — a slower box or milder fixture can
    time out first. [exertion-c]

**Moves / converter / clips**
22. Converter v3 PR not yet opened (TBD vs `muse/web-upgrade`). [converterv3]
23. The 11 v3 P1 clips have no live bindings yet — wire them back in (maps,
    library, CAPTURES/PAIRS, brick bindings), replacing the "Climbing A Rope"
    mappings the easymoves trim left behind. [converterv3]
24. Re-ship Jab/Uppercut as v3 — coordinator/easymoves lane's call (v3 fixes
    both; PR doesn't touch their v2 BORDERLINE-ship bindings). [converterv3]
25. Pivot channels (pivot_x/pivot_z) and MV joints still unused — geometric
    role needs the unrecovered player code (AKI-RETARGET-PLAN.md §5 Q1/Q2).
    Face-height Big Boot needs the pivot channels. [converterv3, physics]
26. Repaired knee can dip below the floor 2–3 frames during deep sit-outs
    (Stunner f20–f22: −0.17 to −0.27 m). Ungated. [converterv3]
27. Seven easymoves mappings still wrong, awaiting v3 re-bind: Lariat Takedown,
    Scorpio Lariat, Big Boot Toll, Running Big Boot, Running Knee Strike on
    "Climbing A Rope"; Roaring Elbow on AlternatingForearms; Grounded Elbow
    Drop on "Drop Kick." [easymoves]
28. "Toss From Ring" also maps to "Climbing A Rope" (score 12). [easymoves]
29. OVERHAND BOMB plays an elbow clip for an overhand cross; AKI Overhand Punch
    (0x55) not converted. Standing Knee Strike (0x77) for SAG KNEE also a
    future candidate. [easymoves]
30. SPINNING BACKFIST unmapped, no AKI clip in the batch. [easymoves]
31. Dive-clip playback gap: `poseDive` is fully procedural, never consults
    `DIVE_TYPES[].clip`; Frog Splash clip is data-only. Clip-phase Hill control
    lands when the clips land. [physics, frontend, exertion-c]
32. Submission-clip path gap: no dedicated clip path (no poseHold/poseSub);
    Ankle Lock is data-level; live sub animation stays procedural.
    [physics, frontend, exertion-d]
33. Rock Bottom converted + validated + in the catalog, but NOT wired to a
    library move or position. [physics]
34. King voice/sfx `.ogg` + `pantera_leoman_t3real.glb` release asset: listed,
    NOT yet fetched. [physics]
35. T8: data-only references in the registry (western-heart holds T8 clip-maps,
    no T8 clip data packs). [physics]
36. Yukihyō canon moves (Storm Shadow's Lesson, Whiteout) have no clips;
    Whiteout's community base FBX is pending GPU retarget. [physics]
37. The four Numbered + Pantera/Yukihyō are not in the HTML engine's spawnable
    roster (2K-system characters) — roster-integration task for another lane.
    [physics]
38. 60 fps assumption for the AKI bank (dur = nframes/60) unverified against
    footage. [physics]
39. `assets/mocap/` absent from sparse checkouts, so the combat mapper's scored
    entries can't be regenerated from them (override path verified separately).
    [physics, variants]
40. 100 moveset moves have no clip file (content gap) — e.g.
    `MADE_PANTERA_BATTLE_ITSELF`, `T7_KING_*`, `DIVING_HEADBUTT_GABLE__RECV`.
    ~514 of ~600 failed requests per playtest run. [hosting]
41. `driveReceiver` contact-phase offset: receiver clip plays at the same phase
    as the attacker, so the live sell reacts before contact. [retargetfix]
42. Full knockdown sell: the generic recv clip sinks to 0.53 m but never falls
    to the mat — needs a physics-driven fall layered on the reaction, or a
    better receiver clip from the bank. [retargetfix]
43. G3 lean threshold (0.03) passes with a thin margin (true gain 0.035) — a
    future gate could assert the backward lean instead. [retargetfix]
44. Run-1 one-frame tan-figure anomaly (procedural body peeking through at f13)
    — open item for the models lane. [retargetfix]
45. Variants: German Suplex Pin family queued (derive from
    `AKI_GERMAN_SUPLEX_PIN_P1`). [variants]
46. Variants: KNEELING + SLOW kinds for the Chokeslam family not derived in v1.
    [variants]
47. Variants: editor display_name switch — when the first real collision lands,
    pickers/editors must prefer `display_name` over `name` (one-line change per
    surface, deliberately deferred). Node `--check` sweep re-run pending after
    the displayName re-injection. [variants]
48. Variants: CHOKESLAM `.mocap` side effects — every move resolving to pos
    CHOKESLAM now plays the WRESTLING_CHOKESLAM clip in delivery (Gooseneck
    Hoist, Deadlift Chokeslam, GHOST_OF_LAHORE / KOBRA signatures). Worth a
    look in the side-by-side review lane. [variants]
49. Variants: procedural-body limitation — `_slamVictimKin` and `poseDeliver`'s
    mocap branch should take the procedural path when the fighter has no model
    bound (`if (f.model && .mocap…)`). Proposed engine fix, OUT OF SCOPE for
    the variants lane; flagged for the engine lane. [variants]
50. Variants: setup-phase poses fall to the generic collar-tie setup (st===1
    branches check `gp==='CHOKESLAM'` by exact key). Noted, not fixed.
    [variants]
51. Variants: the follow-through after a mocap release is unexplained (attacker
    idles instead of playing the procedural follow-through to t>=dur). Flagged
    for the engine lane. [variants]
52. Variants: the delivery abort (run 4 attempt 2) is UNRESOLVED, flaky —
    timing/contention dependent; the gate now traces attacker state every 0.5 s
    during each drive. [variants]
53. Variants: PR status not stated (no PR number in the doc). [variants]

**Engine / physics / ropes**
54. PR #151 (gamefeel brick) open, NOT merged — Mars reviews first.
    [physicspull]
55. PR #152 (retarget fix) open, awaiting Mars's review. [retargetfix]
56. PR #159 (rope fix) — merge/deploy pending; "fixes it but is not deployed
    yet" (feelvideo). The ropefix lane does not touch the live game.
    [ropefix, feelvideo]
57. Gamefeel roll follow-up: trauma shake is translation-only in v1; roll needs
    the `lookAt`-line edit in 2 functions × 2 files. [physicspull]
58. Pre-existing Rapier WASM error ("recursive use of an object detected which
    would lead to unsafe aliasing in rust") fires ~3/s during a match; the
    redeploy lane saw a 685-error storm in run 1 that did not reproduce (run 2:
    0). "Worth a look by the physics lane" / watch item — if it recurs after
    the rope fix, it is a separate bug. [physicspull, redeploy]
59. Move-name resolution is non-deterministic (move object mutated between
    `startAttack` and `applyDamage`). Future harnesses must handle it.
    [physicspull]
60. `Fighter.stamina` is a rate-gated accessor (Brick 128) — a plain
    `v.stamina = 0` only drains 55% of the gap; harnesses must write
    `_staminaRaw`. [physicspull]
61. three-mesh-bvh DEFERRED (mobile perf risk). [physicspull]
62. No full kill-switch for the gamefeel brick (`enabled=false` restores legacy
    shake only; hit-stop and slow-mo keep firing). [feelvideo]
63. Post-KO flow: after a KO the match does NOT end — both fighters come back
    around 55% hp and the fight continues. Worth a look by the gameplay lane.
    [feelvideo]
64. The engine's hp-restore mechanic source is unidentified (~600 hp/s
    real-time). [feelvideo]
65. Rollback vs. ship-with-known-issue decision pending (coordinator / Mars) —
    rollback is ready (run-8 engine backup + old clips at `6eec7cde`).
    [redeploy]
66. Rapier timestep mismatch — physics-lane/coordinator decision: leave as-is
    (everything tuned under it) vs set `world.timestep = 1/120` engine-wide
    with full re-validation. [ropes-fix]
67. Ropes-fix P1f boundary: a world destroyed by hand AFTER a successful build
    does not rebuild at menu (bounded by design). [ropes-fix]
68. Ropes-fix transient overshoot: sag overshoots to ~0.07–0.09 m in the first
    ~3 s after a fresh build (pre-existing weak damping 0.25). [ropes-fix]
69. Ropefix settle bar: strict ≤0.08-on-all-samples bar exceeded by transient
    lean bows (worst 0.258 adjY). Physical, recovering; the knob is tensionXZ
    (brick comment warns against stiffening). [ropefix]
70. Ropefix hierarchy check: confirm it passes on the merged integration branch
    (pre-existing #152-stack issue — p1Alt dropped by the card-UI select path,
    so `_forceProc` is never set). [ropefix]
71. `frontend_verify` HUD-sample race: wait for a *live* sample instead of any
    message. Frontend lane owns that harness. [ropes-fix]
72. Base game has no input lock during `'deliver'` — a second attack input
    mid-throw starts a strike and abandons the throw. Pre-existing base-game
    behavior, not any lane's to fix. [exertion-a]
73. Direct console `applyDamage()` throws a Rapier aliasing error (in-game
    damage paths unaffected). [feelvideo]
74. Boot is parse-bound (~26–32 s to DOMContentLoaded; a player tapping FIGHT
    in the first ~25 s gets the base game without the upgraded systems). A
    future lane could split the file or defer the default model load — "engine
    surgery, not frontend work." [frontend]
75. Stamina-scale wart: DSS and the tremble wrapper divide by 100 while the tank
    is ~400, so fatigue effects engage only below ~25% tank. Pre-existing since
    before August — NOT the break — but it dulls the struggle feel.
    [regression]
76. `.src.html` drift / mirror problem (named in many docs, counted once):
    `.src.html` is missing ~2,800 lines of Sep–Oct work; lacks `BANNON_SCULPT`
    entirely; lacks the full-pull lane's FBX CAPTURES/PAIRS entries; has older
    default URLs. Re-mirror to `BANNON_v150.html` and enforce the mirror rule.
    [regression, exertion-a, frontend, models, physics]

**Frontend / HUD / select screen**
77. Frontend lane merge pending — awaiting coordinator merge (no PR number).
    [frontend]
78. 2K26 two-meter HUD extension: 2K26's 5+5 independent meters need a second
    engine meter (HUD layout ready; engine has one momentum number + 3-stock
    bank). [2k26-ui, frontend]
79. Engine settings panel polish: stored-only rows (Blood, Camera Shake) still
    render a bright red ON pill (dimmed-toggle fix applied to React only).
    Needs a brick edit + re-inject + verify re-run. [2k26-ui]
80. Mode entry across the saves reload untested end-to-end — live-check on the
    deployed game. [2k26-ui]
81. `SYNC_SUPERSTAR_DNA` has no engine consumer (pre-existing dead path).
    [frontend]
82. Per-limb damage percentages don't exist in the engine (only dislocation).
    [frontend]
83. No KO match type → `danger` always false. No in-match manager vitality →
    `managers` always []. [frontend]
84. p3/p4 multi-man slots: select-screen cyclers dim (active character can't be
    determined). [frontend]
85. Quick-fight path (no `MATCH_SETUP`): stored PROCEDURAL picks don't apply.
    [frontend]
86. `driveAttireTo` clicks trigger `spawnPreview` per click (up to 12).
    [frontend]
87. Model lab's `assignCharModel(ck, null)` clear is overridden at next boot by
    the per-key restore. [frontend]
88. Select-screen plates clip at 390 px (P1/P2 plates past both screen edges) —
    frontend-layout item. [hosting]
89. Select-open latency (186 s baseline) dominated by `renderRoster` + portrait
    pumping — belongs to a frontend/perf lane. [loadorder]
90. `_modelFailed` staleness noted generally: any code reading it as "this
    fighter has no model" is wrong. [loadorder]

**Models / roster / canon**
91. PR #150 (Theory model) open, unmerged — Mars reviews first.
    [theory-model]
92. PR #157 (coverage) open, NOT merged — Mars reviews first. [coverage]
93. PR #153 (load order) merged only into the redeploy lane's local VM merge;
    nothing pushed or merged remotely. [loadorder, redeploy]
94. Models lane: PR/merge status not stated (committed on the branch; no PR
    number). [models]
95. ATLAS_VANCE's model is a parts-mix — if Mars knows a real Atlas Vance
    model, it replaces the Rhino build. [coverage]
96. Canon discrepancy: import log groups Titan, Wreck Patterson, Master Sensei
    under the canon book cast, but the engine flags all three `canon:false`.
    The canon call belongs to Mars/the coordinator. [models]
97. `CHAR_MODEL_DEFAULTS` duplicate keys (JAGER, MAIME — last row wins);
    shadowed duplicates left untouched. [models]
98. 91 of 143 characters have no model wired (procedural by design,
    pre-existing). [models]
99. UniRig upgrade path for the Numbered rigs needs GPU (shipped rigs are
    rigid-segment). [models]
100. `skinqa` `handMoved` always 0 (script bug). [models]
101. `skinqa` positions NOT denormalized yet — a model with KHR-quantized
    positions would mis-measure (none sampled today). [theory-model]
102. Theory attire 2 cape "better as a later entrance attire" (implied
    follow-up). [theory-model]
103. Pantera/Yukihyō default GLBs large vs the engine's 60 s model ceiling
    (Pantera attire01 23.6 MB; Yukihyō ~33 MB each) — models lane may want
    smaller defaults. [hosting]
104. Theory's rigged GLB meshopt output has no fallback buffers — the decoder
    path must be exercised. [theory-model]

**Arenas / ring**
105. 2K ring-piece drop-in pending the full-pull lane (Ring Parts slots ready;
    no 2K pieces sourced). [ropes]
106. Baked BANNON logo texture for the GLB mat (procedural ring's canvas has
    one; the GLB mat doesn't). [ropes]
107. Octagon GLB — `switchArena('octagon')` still falls back to the procedural
    ring. [ropes]
108. Unreal JSONs' square 20 ft ring vs the web's rectangular 7.0 × 5.0 m ring —
    standing mismatch (pre-existing). [ropes]
109. `ROPE_PHYS=false` (rigid ropes) is a console-level toggle only; the panel
    offers Rapier on/off, not the rigid fallback. [ropes]
110. Ropes live in-browser check (game loading the GLB in-page, ropes reacting
    in a live match, panel buttons, creator-to-game localStorage flow) —
    partially covered later by the hosting lane (run 8 verified ring GLB +
    ropes built live). [ropes]

**Hosting / deploy / infra**
111. Public HTTPS waits on the OCI 8443 ingress rule (needs Mars's Oracle
    sign-in). Local 8443 smoke check passed. [hosting]
112. Phone browsers with HTTPS-First may upgrade the http:// game link to
    https://132.145.194.139/ — port 443 is the ttyd terminal (no auth as of
    2026-11-19). [hosting]
113. VM disk watch: 5.6 GB free (98% used) at last hosting check; 2.8 GB free
    after redeploy; ~1.9 GB free after ropefix. Watch before the next big
    deploy. [hosting, redeploy, ropefix]
114. Referenced-but-absent assets: `assets/BANNON_mocap_full_data.json` +
    `assets/audio/dbz.m4a` (15/16 jukebox tracks exist). [hosting]
115. White pixelated blob, center-frame — unresolved, likely a SwiftShader
    artifact (FIRE PIT fire/particle effect). Needs a real-GPU look (Mars's
    phone). [hosting]
116. Env-venue GLBs (`assets/models/env/`, 195.5 MB) not deployed — free-roam
    only; deploy if free-roam ships on the web. [hosting]
117. Daemon API not deployed (by design) — `/api/commentary/*`,
    `/api/forge/characters`, `/api/list-mocap-files`, `/health` 404; deploying
    `bannon-daemon` is a separate decision. [hosting]
118. Rapier still loads from the esm.sh CDN (vendoring deferred — three.js /
    GLTFLoader / FBXLoader also come from jsDelivr, so vendoring Rapier alone
    wouldn't remove the CDN dependency). [hosting, frontend]
119. Fix the deploy pipeline (billing-blocked Actions) so the PWA stops serving
    the Oct 14 engine (last successful Pages deploy 2026-10-14T19:27Z, head
    `9df376ec`; every deploy since FAILED). Mars has not seen any November work
    on his phone. [regression]
120. Ropefix VM mirrors cleanup pending (7 mirrors + probe logs on the VM).
    [ropefix]
121. Redeploy lane's VM leftovers (intentional, for coordinator/fix lanes):
    `/home/ubuntu/bannon-redeploy` (local-only merge, 1.3 GB — NEVER push),
    mirrors, backups, logs. [redeploy]
122. Playtest's own Gore frames (08–10) byte-identical (frozen at ~1 fps
    SwiftShader during entrances) — the phase-posed capture is the real Gore
    evidence. [redeploy]

**Regression investigation follow-ups**
123. Fresh harness reproduction blocked — go-ahead from Mars not arrived
    (execution-risk notice 2026-11-19 ~23:07 EST). `lift_truth.cjs` not run on
    this branch or the base; no `node --check` sweep; no lift-suite re-run;
    no gitleaks. [regression]
124. Side-by-side model test: August default models vs current defaults — tests
    the leading hypothesis (Oct 5 model promotion changed how visibly the
    physics reaches the screen). [regression]
125. Ask Mars which surface he plays on (PWA? APK? local file? which wrestlers?
    which moves?). [regression]
126. If the harness shows the teeter IS weak/absent for specific
    wrestlers/moves, the fix goes in as a brick layered like LIFTPHYS (on top
    of the sine teeter, never replacing it), mirrored to `.src.html`, verified
    with eyes on frames. [regression]

**Mocap kit (Bannon-side remainder)**
127. Mocap-kit merge pending (coordinator merges; no PR number). [mocapkit]
128. CLIFF (mesh recovery) UNVERIFIED — repo `hs-yn/CLIFF` 404 via GitHub API.
    GPU + SMPL-gated anyway. [mocapkit]

**Physics-study research gaps**
129. CPW's exact lift formula (Strength vs. Weight) — never published in full.
    [physics-study]
130. Whether CPW's v0.14.20 counter formula is still current at 0.19.3.
    [physics-study]
131. Gang Beasts grab-break forces, lift forces, body masses — never published;
    non-KO get-up timing has no source; 2018 KO numbers carry the developer's
    "some values have changed" caveat. [physics-study]
132. Human Fall Flat joint torques, grab force limits, body mass — never
    published; get-up mechanics inferred from control lists. [physics-study]

**Branches with no PR number stated (merge status unclear from the docs)**
133. Branches whose docs name no PR: `muse/2k26-ui` ("PR only", no number),
    `muse/web-upgrade-converterv3` (TBD), `muse/web-upgrade-exertion-b`,
    `muse/web-upgrade-exertion-e`, `muse/web-upgrade-frontend` (awaiting
    coordinator merge), `muse/web-upgrade-hosting`, `muse/web-upgrade-mocapkit`
    (coordinator merges), `muse/web-upgrade-models`, `muse/web-upgrade-physics`,
    `muse/web-upgrade-physics-study`, `muse/web-upgrade-regression` (branch
    created via Git Data API), `muse/web-upgrade-ropes`,
    `muse/web-upgrade-ropes-fix`, `muse/web-upgrade-variants`. Counted here as
    one consolidated item; each is noted in its per-file section.
134. Exertion plan doc lives in the program workdir
    (`~/workspace/bannon-upgrade-program/liftphys-every-move-plan.md`), not in
    the repo (the synthesis maps to its Phases 0–7 by section reference).
    [physics-study] (PR #129, `muse/web-upgrade-exertion-plan` head
    `d32f7a72`, is OPEN per the exertion-d brief — the plan PR itself is
    unmerged.)

### Items a later doc shows as RESOLVED (not counted as unfinished)

- **Pantera a2 height FAIL (sculpt stretch +15%)** — models lane finding;
  fixed by the frontend lane's sculpt height lock (9a) + quantized path (9b),
  verified 5/5 in `models_verify`. [models → frontend]
- **Sculpt poisoning bounding boxes of quantized GLBs** — same, fixed by
  frontend 9b. [models → frontend]
- **Theory's spawn body (shared male brawler)** — frontend lane's open item;
  resolved by the theory lane (PR #150, rigged `theory_attire01_rigged.glb`).
  [frontend → theory-model]
- **Coverage locate-table BUILD verdicts (6)** — all six parts-mix models built
  in the coverage lane. [coverage-locate.json → coverage]
- **Rope tangle in the #150–153 deploy** — redeploy lane's blocker; ropefix
  lane fixed the underlying fragility (PR #159, commit `ff10c83`); playtest
  rope check now passes. (PR #159 itself still unmerged/undeployed — counted
  above as Bannon #56.) [redeploy → ropefix]
- **Rope build flakiness at menu + frame-dt instability** — frontend lane's
  findings; fixed by the ropes-fix lane (per-substep springs + reliable build),
  truth harness 14/14. [frontend → ropes-fix]
- **Frontend lane's live play test** — done by the hosting lane (run 8: 56/56).
  [frontend → hosting]
- **Easymoves 9 FAIL clips (folded attackers)** — converter v3 regenerated all
  12 clips (0/309 folded keys; 11/11 harness frames PASS). Re-binding is still
  open (Bannon #23). [easymoves → converterv3]
- **2K26 UI lane's `BANNON_SETTINGS_MENU` surface** — the store existed with no
  panel/button; the brick added the surface. (Done in-lane; listed here only
  because the doc flags it as a before/after.) [2k26-ui]

---

## Contradictions and stale notes

1. **Rope-tangle attribution — redeploy vs ropefix (RESOLVED in favor of
   ropefix).** The redeploy doc (2026-11-20) states the tangle is "a real
   regression introduced by PR #152's engine fixes (E1–E4)," prime suspects E1
   poseGuard gate + E2 spring tightening. The ropefix doc (2026-11-20, later)
   EXONERATES E1–E4 (M1 mirror: deployed engine minus E1–E4 + new clips still
   tangles; CLIP_HL_MUL=1 ablation still tangles) and also exonerates the v2
   clips as the trigger (zero AKI drives in the stress probe, yet ropes tangle
   3/3; settle probe on old-engine + new-clips is clean). Ropefix's reframed
   conclusion: the tangle is a chaotic event in a fragile system
   (spawn/teleport drag-back + non-recovering ropes); the old engine tangles
   too (playtest run 7). Do not describe PR #159 as "reverting/fixing E1–E4."
2. **Ropefix TL;DR is stale vs its own body.** The TL;DR says "the fix,
   verification, and PR are still to come," but §4–5 describe fix commit
   `ff10c83`, PR #159, and full verification (stress probe PASS, settle
   probes PASS, Gore PASS, playtest 55/56 with the rope check passing).
3. **Easymoves verdict disagreement (recorded, not silently resolved).** The
   unbinding agent (v1 frames) called Elbow Drop SHIP, Flying Lariat
   BORDERLINE-ship, Jab NOT SHIP, Uppercut NOT SHIP; the v2 verdicts say the
   opposite on all four. The coordinator directed the v2 verdicts as the lane
   record. [easymoves]
4. **Exertion-A PR status is stale in its own doc.** Exertion-a says PR "(link
   below, once opened)"; the exertion-d brief (grounded 2026-11-20) records
   PR #160 as OPEN at head `050d073a`. Trust the brief.
5. **Converterv3 evidence note is stale.** "Evidence paths" says round-2 frames
   are "PENDING until the round-2 capture finishes," while the round-2 section
   reports 11/11 PASS.
6. **Ropes: fixed, then tangled again — sequential, not contradictory.** The
   ropes-fix lane (Nov 19) fixed the dt-instability and verified straight
   ropes; the hosting lane's run 7 (Nov 19) still showed a tangle in a real
   fight; the redeploy lane (Nov 20) found tangles in every fight of the
   #150–153 merge; the ropefix lane (Nov 20) diagnosed a different mechanism
   (spawn/teleport drag-back + non-recovery) and fixed that. Each doc is
   consistent with its own date; the later finding supersedes the earlier
   "fixed" claim for in-fight conditions.
7. **Strategic tension (not a factual contradiction).** HANDOFF_OWNER_CURRENT
   states the target engine is UE5 + Lyra, mobile-first, and the Three.js web
   build is legacy — while every other doc in this directory is working on the
   web engine (`BANNON_v150.html`). No doc reconciles the two.
8. **Gore mid-flight frame.** The physics doc says the harness cannot capture
   the spear mid-flight; the hosting doc says the same (G9 clip-log PASS,
   frame not captured); the retargetfix doc's phase-posed capture DOES show
   the launch (f07, pelvis 0.281 m). These agree: posed capture proves the
   launch; a live full-speed capture is still owed (G9).

---

## PR & merge status (as stated in the docs)

| PR | Lane / subject | State per docs |
|---|---|---|
| #95 | Zone height fix | Open, unmerged |
| #96 | Entrance sequence | Open, unmerged |
| #99 | LIFTPHYS (Grok Bot) | **MERGED 2026-11-19 14:16** |
| #129 | Exertion plan (`muse/web-upgrade-exertion-plan` @ `d32f7a72`) | Open |
| #150 | Theory model (`dc12184`) | Open, NO merge — Mars reviews first |
| #151 | Gamefeel brick (`e43f23f`) | Open, NOT merged — Mars reviews first |
| #152 | Retarget fix (`0f6ed999`) | Open, PR open for Mars's review |
| #153 | Load order (`1c17f1b`) | In the live deploy via local-only VM merge; nothing pushed/merged remotely |
| #156 | Easymoves (`fcd57124`) | Opened 2026-11-20; merge status not stated |
| #157 | Coverage (`208b9ecc`) | Open, NOT merged — Mars reviews first |
| #159 | Rope fix (`ff10c83`) | Open; stacks on #152; not deployed yet |
| #160 | Exertion A (`050d073a`) | Open |
| #162 | Exertion C (dives) | Open; stacks on #160 |

Branches with work done but no PR number in their docs: `muse/2k26-ui`,
`muse/web-upgrade-converterv3` (TBD), `muse/web-upgrade-exertion-b`,
`muse/web-upgrade-exertion-e`, `muse/web-upgrade-frontend`,
`muse/web-upgrade-hosting`, `muse/web-upgrade-mocapkit`,
`muse/web-upgrade-models`, `muse/web-upgrade-physics`,
`muse/web-upgrade-physics-study`, `muse/web-upgrade-regression`,
`muse/web-upgrade-ropes`, `muse/web-upgrade-ropes-fix`,
`muse/web-upgrade-variants`. Exertion-D has no branch at all (blocked).

**Live deploy state (per hosting + redeploy + feelvideo docs):** the live game
at http://132.145.194.139/bannon/ runs a local-only VM merge of PRs #150–153
(never pushed to any branch); PR #159's rope fix is not deployed yet; the PWA
at mhvnsnt.github.io/Bannon serves the Oct 14 engine (last successful Pages
deploy 2026-10-14T19:27Z, head `9df376ec`; deploys since have failed on
billing-blocked Actions).

---

## Notes on method

- One read result (web-upgrade-exertion-e.md) carried a system execution-risk
  notice; the work stayed read-only plain file viewing throughout, per the
  task (no git commands, no execution, no downloads).
- Counts: per-file mentions (~180) count each doc's own list; the consolidated
  counts (19 arcade / 134 Bannon / 153 total) deduplicate across docs and drop
  items a later doc shows resolved. Items whose status is "not stated" in the
  docs (e.g. several PR numbers, several merge states) are flagged as such
  rather than assumed.
- "Arcade-side" follows the task's definition (moveset creator, universal
  console/emulators, hunts, renders, preview clips, animation proofs).
  Boundary calls: GameClient serving + CreationSuite in-ring application are
  counted arcade-side (creator/console surfaces); the 2K26 create_moveset UI
  pull is arcade-side (moveset creator); footage comparison, G9, and the
  variants gate/proof work are arcade-side (animation proofs); everything
  engine/physics/arena/canon/UE5/deploy is Bannon-side.
