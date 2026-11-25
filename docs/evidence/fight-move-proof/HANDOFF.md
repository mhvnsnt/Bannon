# HANDOFF — Arcade Fight/Move Program Coordinator (sweep-6 checkpoint)

**Checkpoint written:** 2026-11-23 ~22:23 EST (2026-11-24 ~03:23 UTC), by the coordinator
(session `5c3ab2a7`, depth 1/2, spawned by the main agent 2026-11-23 ~19:36 EST).
**Workdir:** `~/workspace/arcade-fight-move-2k26/` — log: `FIGHT-MOVE-LOG.md` (this file).
**Program:** Mars's order 2026-11-23 ~19:35 — while Bannon builds the arena, the ARCADE side
gets models fighting/moving correctly: our mechanics/physics/innovative stuff, BUT using WWE
2K26 code + rigs + skeletons + animations, straight from the DECODED / ALREADY-DECRYPTED work.
**Standing rule:** NEVER do from scratch what's already been done. From-scratch only for a
genuine gap where nothing exists.

**Scope split (do not cross):** this program = animation + data supply line (arcade side):
convert clips, build the retargeter, creator-side playable proof, mechanics-data spec, land
via round-2. Bannon owns in-engine combat/physics/movement, rig/mechanics program, part-swap,
movement/LIFTPHYS lanes, and in-browser playback proof. Do NOT touch `~/workspace/bannon-*`
workdirs (Goldust conjugation kit at `~/workspace/bannon-goldust-showme/` is READ-ONLY).

**Landing route:** NO direct GitHub pushes from my lanes. All outputs go to workdir +
HANDOFF.md; I consolidate into handoff notes in
`~/workspace/landing-round2-2026-11-23/handoffs/` for the round-2 landing coordinator
(still active — preview-clips PR #520 merged ~20:1x EST; G4 VPW2 lane now running as its
last landing lane). If round-2 finishes before my lanes do, land directly via Data API
(`api_push.py` + PAT, sequential, ≤3 MB batches, verify blob SHAs, no MCP, no approval cards).

---

## Lane status at checkpoint

| Lane | Agent | Status | Deliverable |
|---|---|---|---|
| A — Conversion run (7,458 clips) | `f94ad16f` | **DONE + handed to round-2** (final report received ~00:35 EST; conversion note written) | 7,458 clips + refreshed manifests |
| B — AnimIT retargeter | `73168c5a` | **DONE** (delivery #1) | 4022 pair + retargeter; batch handed to B2 |
| B2 — Finish retarget batch | `cf251f0c` | **RESUMED** (interrupted by ~22:18 EST restart drain; resumed ~22:32 EST + Mixamo-rest variant scope added) | Full batch + pairs + manifest + index extension + Mixamo variant |
| C — Playable proof (v13) | `1cf029a2` | **DONE + handed to round-2** | v13 live on the VM |
| C2 — Player `_staging` support (v14) | `4648136c` | **DONE + handed to round-2** (final report received ~22:32 EST; v14 note written) | v14 live on the VM, verified 49/49 |
| D — Mechanics-data spec | `54aab261` | **DONE + handed to round-2** | Spec doc |

## What's DONE (verified)

### Lane B — Retargeter + motion 4022 "Suplex 8" pair (delivery #1, verified on disk)
- Retargeter built: conjugation retarget per joint onto the universal 175-joint rig; quats
  bind-relative XYZW; `mixamorig:*` track names; **NO L/R flip** (Mars's mirror ruling pending).
- Motion 4022 pair: attacker `5C4DB7777A3038D2` + receiver `A7904B6E8756D5A1` (receiver proven
  by Hips trajectory: peaks 1.95 m, ends 0.09 m flat; attacker 0.66–1.03 m, ends 0.94 m
  standing; staged renders confirm). Paired file `moves/2k26_2k26_suplex_8.json` (627,850 B).
- Library map `code/moveid_map.json` (53 motions: 20 unique, 5 ambiguous, 28 unmapped;
  4022 → `2k26_2k26_suplex_8`).
- Numeric gates PASS (V2a 0.0447°/0.4637°; V2c 0.979–1.269 mm); 5/5 staged Blender renders
  eye-checked PASS on real rigged bodies (`renders/pair_4022_staged_f*.png`).
- **Critical finding:** pairs do NOT play at a shared origin — receiver staging from the
  attacker's `J_Opponent` locator: (+0.3639, 0, −1.2176), yaw 0°, exact to max 2.1 mm / 0.13°
  over 10 s; carried in the paired file's `_staging` block; scale offset by body scale
  (~1.23× for practice-play Bannon).
- 2 dropped tracks (hashes resolve to no bone; verified static identity — safe, logged).
- Workdir: `lane-retargeter/`; `lane-retargeter/HANDOFF.md` written.
- Handoff note: `~/workspace/landing-round2-2026-11-23/handoffs/HANDOFF-fight-move-retarget-4022-2026-11-23.md`
  (4 files → `assets/moves/2k26/clips-animit-retargeted/`; index extension deferred to the
  full batch — B2's job).

### Lane C — Playable proof v13 (DONE, live, handed to round-2)
- Live http://132.145.194.139/moveset/ — `app.js?v=13` (178,525 B,
  md5 `bb0f0bf68b2b38629cd6ec1a92be0797`). Practice play plays retargeted 2K26 clips on real
  rigged bodies. v10→v13, 95 diff lines, built on verified v10 switcher (base blob
  `698a13cdc294` via API). 6 changes incl. v13 late-load race guard.
- Verification: `verify-v13.js` 27 PASS / 0 FAIL / 0 exceptions; `race-v13.js` 6/6.
  Lane B's 4022 attacker clip plays end-to-end (RMS 0.011 m; Hips-p frame correct as authored).
- Handoff note: `~/workspace/landing-round2-2026-11-23/handoffs/HANDOFF-fight-move-proof-v13-2026-11-23.md`
  (3 files → `mhvnsnt/Bannon`, branch `muse/wrestling-arcade`: `moveset-creator/app/app.js`,
  `index.html`, `PREVIEW_CLIPS.md`). Workdir `lane-proof/` (untouched since delivery).

### Lane C2 — Player `_staging` support v14 (DONE, live, verified 49/49, handed to round-2)
- The player now reads a clip's `_staging` block and stages the receiver at the move's TRUE
  offset instead of the hardcoded spot (−0.5, −1.0) — 2.24 m diagonal + extra yaw vs the
  move's true 1.27 m / yaw 0. Clips without `_staging` (the whole 4,831-clip bank) play
  exactly as v13 (fallback intact).
- Live http://132.145.194.139/moveset/ — `app.js?v=14` (181,165 B,
  md5 `d359a7df206b101935045390c49c9340` — verified on disk AND in served bytes by the lane
  at ~03:25 UTC and re-verified by the coordinator at ~03:30 UTC: `/moveset/app.js?v=14` →
  HTTP 200, md5 match). Motion 4022 stages at 1.27 m / yaw 0
  (×1.223 body scale = 1.554 m in the ring), grips, lifts the receiver inverted over the
  shoulder with contact, ends receiver flat / attacker standing — matching lane B's renders.
- Verification: **49/49 PASS, 0 JS exceptions** (run 4; run 3 was 46 PASS / 3 FAIL, all three
  proven harness-timing artifacts — fine-curve fit showed both performers in lockstep, lag
  0.4 s; race section 6/6 PASS). Run 2's 4 FAILs were likewise wall-clock sleep drift, not
  player errors. Eye-checks: t25 receiver inverted over the shoulder with contact; t0 face-off
  approach, both upright, receiver faces attacker (no 180° problem); Vader mid = fallback intact.
- **ONE criterion NOT met — proven clip-data defect, fix owned by B2:** the receiver SITS UP
  for the final ~2 s (head–hips dy 0.61–0.62 m at clip t≈8.3–9.85) instead of lying flat.
  Mechanism proven: Hips quats are 175-bind-relative; at t=10 Hips q is 91.1° about pure-Y =
  twist in the Mixamo frame (upright) vs roll in the universal frame (flat). Missing-root-pitch
  theory tested and killed; naive constant conjugation does NOT fix it (breaks t=0 face-off).
  Fix = Mixamo-rest variant from `retarget_animit.py` (pelvis world orientation in creator
  frame); spec in `lane-proof-v14/HANDOFF.md`; probe `verify-v14-torso.js` + log. The v14
  player code is correct as landed; the variant lands as a follow-up clip-data update.
- Workdir: `lane-proof-v14/` (lane-proof/ stays untouched as Lane C's delivered package).
  `lane-proof-v14/HANDOFF.md` written; diffs in `lane-proof-v14/diffs/`
  (`app-v13-to-v14.diff`, 57 lines, one hunk; `index-v13-to-v14.diff`, 1 line;
  `preview-clips-v13-to-v14.diff`); complete replacements in `lane-proof-v14/deploy/`.
- **SEQUENCING: the v14 diff applies AFTER lane C's v13 PR merges.** Base is LIVE v13
  (md5-verified `bb0f0bf68b2b38629cd6ec1a92be0797`); NEVER v10 or the stale local file
  (`moveset-creator-v2/app/app.js`, Nov 21, md5 `9f6071da`, 95 KB).
- Handoff note written ~22:32 EST: `~/workspace/landing-round2-2026-11-23/handoffs/HANDOFF-fight-move-proof-v14-2026-11-23.md`
  (sit-up caveat disclosed; VM disk 47 MB flagged).

### Lane D — Mechanics-data spec (DONE, handed to round-2)
- Spec [2k26-mechanics-data-spec.md](sandbox://workspace/arcade-fight-move-2k26/lane-mechanics/2k26-mechanics-data-spec.md)
  (841 lines, ~8,300 words, 54,340 B) → lands at `docs/2k26-mechanics/2k26-mechanics-data-spec.md`
  (Bannon-confirmed home).
- Coverage: §1 source inventory (17 sources: 14,999 CAM records, 8,167 motion IDs, 673×358
  movesets / 156,905 assignments, 922 profiles, 118 combo linkers, 393 MotionAreas, 11,343
  clip records, 97 landed AnimIT clips → 150 baked); §2 Bannon-already (cited, not duplicated);
  §3 grapple positions (full 358-slot map); §4 timing (all clips 60 fps; ATK ~5.0 s, VIC
  ~6.4 s, REV ~1.85 s median; release phases 0.0987–0.4232); §5 sequencing;
  **§6 headline: no damage, weight, momentum, or stamina values exist in any decoded file**;
  §7 gaps G1–G20; §8 discrepancies D1–D8; §9 evidence index.
- Handoff note: `~/workspace/landing-round2-2026-11-23/handoffs/HANDOFF-fight-move-spec-2026-11-23.md`.
- Open: H1 — `bannon-2k26-movesets/out/movesets_raw.json` not copied (brief constraint; Phase 2
  proceeds from repo derived products). H2 — `moveset-library-2k/SPEC.md` UNRECOVERABLE
  (404s on all branches, absent locally) — do not hunt for it; use repo clip maps (API) +
  `fill_movesets.py`. Workdir `lane-mechanics/`.

## What's IN PROGRESS

### Lane A — Conversion run (DONE, handed to round-2)
- Uses the repo's decoder `tools/2k26-clips-animit/K26Decode/` (`--decodebank`, .NET 8,
  vendored MIT) — no decoder was built. Landing: per-clip JSON in
  `assets/moves/2k26/clips-animit/` on main + refresh `clips-manifest.json` (repo's own rule
  in `tools/2k26-clips-animit/selection-all-verified.json`; 97 already landed skipped by
  hash). `selection-all-verified.json` EXTENDED in place — not forked
  (`clips_not_yet_landed` 4,779 → 0, `converted_clips` 7,458).
- **Final counts (coordinator-verified on disk): 7,458 clips, 4.7 GB, 100% verified.**
  Phase 1 (mapped set) 5,149/5,149, worst quat drift 9.5e-07; Phase 2 (selection completion)
  2,309/2,309 (2,329 decoded, 20 excluded), worst drift 9.63e-07. 33 banks decoded, all
  `--clipbankcheck` ok + exactBitConsumption. 0 missing source files, 0 non-finite drops,
  0 orphans, 0 hash overlap with the 234 landed clips. Manifest refreshed: 7,692 rows /
  7,690 unique files / 5,236,812,254 B. Decode-report: decoded 7,559, landed 7,555.
- **The 1,952 correction (stands):** the brief's "1,952 mapped-not-converted" was the count
  of moves with a VPW2/KoC2 preview equivalent, not AnimIT clips. True convertible set:
  5,149 + 2,309 = 7,458.
- Exclusions recorded (not silent drops): 20 non-skeleton (hashes in
  `logs/phase2-excluded.json` + HANDOFF.md); 4 old motion-65535 clips correctly unlanded.
- FK findings for retargeter/Bannon: receiver root snaps ~1 m in one frame (faithful source
  data — blend/re-stage, do NOT treat as corrupt); below-mat clips (1200/158 floor;
  1672 ~6 m fall, origin = fall-start height); root→hips WARN = 2K26 convention.
  (B2 sent a pointer to these notes so its verification doesn't false-flag root snaps.)
- Open follow-ups: stale clip-map flag (2,329 rows say convertible=no — Nov 22 availability
  flag; refresh should flip 2,309 to yes, 20 stay no) — NOT done by Lane A; retargeting the
  7,458 is a future pass (B2 covers the 232 landed set only).
- Handoff note written ~00:35 EST: `~/workspace/landing-round2-2026-11-23/handoffs/HANDOFF-fight-move-conversion-7458-2026-11-24.md`
  (scale warning: 7,461 files, ~7,500+ API calls across rate windows; target main).
  Workdir `lane-conversion/`; log `lane-conversion/LOG.md`; HANDOFF.md 7,590 lines.

### Lane B2 — Finish the retarget batch (RESUMED ~22:32 EST after restart-drain interruption)
- **Interrupted by the ~22:18 EST restart drain** (another agent failed the same drain:
  "restart drain in progress; rejecting new submission"). Resumed by the coordinator;
  Mixamo-rest variant scope added (see below).
- **Batch retarget DONE:** WORKLOG ticks 232/232; log line says `retargeted 230 clips`
  (233 files in `lane-retargeter/clips/retargeted/`); the background nohup process
  (PID 6632, started 01:39 UTC) has exited — it finished, it was not killed.
  **Open reconciliation (tasked to B2):** account for every clip — 230 (log) vs 232 (WORKLOG)
  vs 233 (files on disk).
- **Pairs:** `logs/build-all-pairs.log` — **86 built, 6 failed, 0 duplicate, 92 candidates**.
  Failures: `multi:825@121:073675+FFD2E3`, `multi:825@121:073675+FE26CD`,
  `multi:1294@471:A9338F+B3EF54`, `multi:825@121:FE26CD+FFD2E3`,
  `multi:1294@471:B3EF54+FEC548` (+ 1 `AssertionError: attacker`). Multi-candidate
  ambiguity, not a retarget failure — B2 to triage each as fixed or stays-open.
- **NEW SCOPE — Mixamo-rest variant** (C2 proved the gap; fix lives in `retarget_animit.py`):
  creator-path Hips track q = pelvis WORLD orientation in the Mixamo frame
  (from existing FK minus universal→Mixamo frame offset); Hips p already world-frame.
  Priority: (1) finish batch work; (2) 4022-pair variant + torso-probe proof
  (`lane-proof-v14/verify-v14-torso.js`); (3) batch variants if feasible, else follow-up.
  Universal variants stay canonical for Bannon in-engine use; Mixamo variants are
  creator-path only. Naming decision + manifest entry are B2's.
- Still open per `lane-retargeter/WORKLOG.md`: pair builds, full-batch numeric verification
  (`verify_retarget.py --all`), visual verification for ALL clips
  (`render_verify.py --jobs` mode ready; staging wired into the render batch driver);
  retarget manifest + extended `selection-all-verified.json`; `HANDOFF.md` update with final
  numbers; report back.
- Workdir `lane-retargeter/` (in place; lane B's agent completed and cannot update it).
- **Resume:** if B2 dies, re-spawn with the same brief: batch output is on disk, no resume
  of the batch process is needed — the remaining work is verification + manifest + pairs
  triage + HANDOFF update. (If a future batch run is ever needed: re-run with `--resume`;
  nohup does NOT survive runtime restarts.)

## Files changed / deliverable inventory (this workdir)

```
~/workspace/arcade-fight-move-2k26/
├── HANDOFF.md                  <- this checkpoint (sweep 6)
├── FIGHT-MOVE-LOG.md           <- coordinator log
├── lane-conversion/            <- Lane A (running): out/ 853 staged clips; manifests/; logs/; run_convert.py; verify_outputs.py; build_handoff.py
├── lane-retargeter/            <- Lanes B + B2: code/ (retargeter + moveid_map.json); moves/ (paired 4022 file); clips/retargeted/ (233 files); renders/ (5 staged 4022 renders); verify/; logs/ (batch + pairs); HANDOFF.md; WORKLOG.md
├── lane-proof/                 <- Lane C (done): v13 package, verify-v13.js, race-v13.js
├── lane-proof-v14/             <- Lane C2 (done): app-v14.js, index-v14.html, diffs/, deploy/, verify-v14*.js, shots-v14*/ (eye-check renders), HANDOFF.md, PREVIEW_CLIPS-v14.md
└── lane-mechanics/             <- Lane D (done): 2k26-mechanics-data-spec.md
```

Round-2 handoff notes written by me (in `~/workspace/landing-round2-2026-11-23/handoffs/`):
- `HANDOFF-fight-move-spec-2026-11-23.md` (spec → `docs/2k26-mechanics/`)
- `HANDOFF-fight-move-proof-v13-2026-11-23.md` (v13 → `muse/wrestling-arcade`)
- `HANDOFF-fight-move-retarget-4022-2026-11-23.md` (4022 pair → `assets/moves/2k26/clips-animit-retargeted/`)
- `HANDOFF-fight-move-proof-v14-2026-11-23.md` (v14 → `muse/wrestling-arcade`, AFTER the v13 PR merges; sit-up caveat disclosed)
- `HANDOFF-fight-move-conversion-7458-2026-11-24.md` (7,458 clips → `assets/moves/2k26/clips-animit/` on main + refreshed manifests + extended index; scale warning)
- PENDING: retarget-batch note (after B2, incl. Mixamo-rest variant).

## Branches / PRs

**None created by this program.** All landings go through the round-2 coordinator (handoff
notes above). Repo targets: `mhvnsnt/Bannon` — converted clips → `assets/moves/2k26/clips-animit/`
on main + `clips-manifest.json` refresh + extended `selection-all-verified.json`; retargeted
clips/pairs → `assets/moves/2k26/clips-animit-retargeted/` + manifest + index extension;
spec → `docs/2k26-mechanics/2k26-mechanics-data-spec.md`; v13/v14 → branch
`muse/wrestling-arcade` (`moveset-creator/app/app.js`, `index.html`, `PREVIEW_CLIPS.md`).
V14 applies AFTER the v13 PR merges. Round-2 context: preview-clips PR #520 MERGED
(4,831 files); arcade head `03343de2e1` at that merge.

## Flags for Bannon / sweep (parent relays)

1. **`vector`-weights flag:** `BANNON_XFER_MESH` carries 1,763 verts weighted to the
   origin-pinned `vector` bone → black spike/streak when the body walks away on root motion.
   Repo character GLBs must be checked for `vector` weights before in-engine play.
2. **Mixamo-rest variant flag:** the creator app's Mixamo-rigged model needs a Mixamo-rest
   variant of these clips (quats are 175-bind-relative) — flagged for the wiring lane.
3. **VM disk CRITICAL:** Oracle VM ~47 MB free at ~02:47 UTC 2026-11-24 (was 291 MB at
   01:38 UTC; C2's runs saw transient drops to 9–21 MB). Needs relief (Drive transfer /
   expansion) before big writes fail. C2 kept its footprint ~0 by using /dev/shm.
4. **L/R mirror ruling + proof sign-off still pending from Mars** — proof goes to him for
   sign-off; hold on new move showcases stands until he rules. Do NOT flip anything
   (renders are L/R-mirrored vs the real games). Do NOT present new move showcases to Mars.
5. **No bone limiting:** every joint the source animation drives must move (fingers, wrists,
   ankles, clavicles, every spine segment). Proof = real rigged bodies, never stick figures;
   eye-check renders/video before reporting.
6. **Repo reads via GitHub API on origin only** — the local `bannon-upgrade` clone's refs go
   stale (proven 2026-11-23: its `main` showed no 2K26 arena GLBs while all 39 were on
   origin's main). Never verdict "not in the repo" from the local clone alone.

## How to resume from this checkpoint

1. Read this file + `FIGHT-MOVE-LOG.md` (coordinator log, same dir).
2. Check lane agents via `subagent.list` (direct children): A `f94ad16f`, B2 `cf251f0c`,
   C2 `4648136c`. Completed agents CANNOT be messaged — spawn a fresh lane with full context
   if one dies; each lane's workdir + LOG/HANDOFF/WORKLOG carries its state.
3. Lane A: check `lane-conversion/logs/convert.log` tail + `out/` file count; resume via
   `run_convert.py` (raw decodes in `tmp/` are reusable — "reboot salvage" pattern).
4. Lane B2: check `lane-retargeter/logs/` + `WORKLOG.md`; batch output is on disk —
   remaining work is verification + manifest + pairs triage + HANDOFF update.
5. Lane C2: on its final report, verify `lane-proof-v14/HANDOFF.md` claims on disk, then
   write the v14 round-2 handoff note (sequencing: AFTER the v13 PR merges).
6. When A and B2 report: verify deliverables on disk, write their round-2 handoff notes,
   then report the final consolidated results to the parent (counts + verification evidence,
   what landed, what's handed to Bannon, what's blocked + why).
7. If round-2 has finished by then, land directly via Data API (sequential, ≤3 MB batches,
   verify blob SHAs). Check `~/workspace/landing-round2-2026-11-23/LANDING-LOG.md` first.

## Pre-made parts this program builds from (do not redo)

8,321 mapped clips; decode selection 932 verified moves / 4,829 clips; 1,952 convertible
from files in hand; AnimIT 169 decoded / 97 landed (PR #231); repo decoder
`tools/2k26-clips-animit/K26Decode/` + `fk_verify.py` + `verify-motion-ids-animit.js`;
perfect-rigs proofs (`~/workspace/anim-perfect-rigs/`, German Suplexes on the universal
175-joint rig, 16/16 frame checks PASS); conjugation retarget fix (raw-converter GLB
skeletons have MIRRORED rest frames vs universal rig, spine rest off by exactly 180°);
`flip_2k26.py` fix (accept `_L_`/`_R_` mid-name bones — endswith-only missed 46 bones);
166↔175 resolved 2026-11-22 (clip hashes are FNV-1a 64 of bone name; AnimIT 166 ⊂ universal
175; 72 bones driven per clip; 94 undriven joints are engine-driven H_* helpers riding
rigidly); VPW2/KoC2 drivers v2/v3 (two-bone IK, 0.000 m error) + four systematic flaws fixed;
moveset creator data (209 wrestlers, 55,438 slots, 34,924 clip-linked; 193 real 2K26 pins,
PR #433); 4,831 preview clips live at `/var/www/arcade/moveset/data/previews/` (1.4 GB,
PR #520 merged).
