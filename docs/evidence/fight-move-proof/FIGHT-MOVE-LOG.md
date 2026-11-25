# FIGHT-MOVE LOG — arcade fight/move from 2K26 decoded work
Started: 2026-11-24T00:36:35Z

## Recon (2026-11-23 ~19:36-19:45 EST)
- Round-2 landing coordinator ACTIVE (lane-clips running, preview clips ~4,890 calls in flight). All lanes briefed: NO direct GitHub pushes; outputs to workdir + HANDOFF.md; coordinator consolidates.
- 166↔175 RESOLVED 2026-11-22 (FNV-1a 64 hashes; AnimIT 166 ⊂ universal 175; 9 face joints; 72 driven/clip; H_* helpers rigid) — retargeter lane to verify, not re-derive.
- AnimIT tooling: ~/workspace/2k26-preextracted-hunt/downloads/github/animit. Decoded format spec: preview-clips/expanded-survey/FEASIBILITY.md §4c.
- Live creator app.js = v10 switcher md5 ce047da8… (174,258 B). Local moveset-creator-v2/app/app.js is STALE (md5 9f6071da, 95 KB, Nov 21) — proof lane warned.
- Repo mechanics docs located (clone): docs/controls_and_mechanics_spec.md, docs/handoff/web-upgrade-physics-study.md + web-upgrade-physics.md, docs/physics-references/, godmode/BIOMECHANICAL_SIMULATION_SPEC.md, .claude/agents/combat_subagent.md + physics_subagent.md.
- Bannon handoff location for clips/spec still OPEN (Bannon to answer, per MEMORY).

## Lanes spawned 2026-11-23 ~19:45 EST
- A conversion (1,952 clips): f94ad16f — lane-conversion/
- B retargeter: 73168c5a — lane-retargeter/
- C playable proof: 1cf029a2 — lane-proof/
- D mechanics spec: 54aab261 — lane-mechanics/

## Handoff location answered (Bannon side, ~19:39 EST, via parent)
- Converted clips → established AnimIT paths (same place the 97 landed clips live, PR #231 branch muse/animit-k26-clips).
- Mechanics spec → doc under docs/.
- Land through round-2 landing coordinator (handoff note in its workdir); parent relays PR numbers to Bannon, who wires in-engine from there.
- Bannon Phase 2 wiring lane spawning now.
- Steers sent to lanes A (conversion), B (retargeter), D (mechanics spec). Lane C (proof) unchanged — its brief already routes the deploy diff through the coordinator.

## API-first correction steered to all 4 lanes (~19:45 EST)
- AGENTS.md lesson (2026-11-23): local bannon-upgrade clone refs go stale — the 39 arena GLBs ARE on origin's main (assets/models/2k26/arena/, landed Nov 21) though the local clone's main showed none. All lanes steered: verify repo contents via GitHub API (origin) contents/tree/compare endpoints, never the local clone alone; use landing-round2 gh_check.py read pattern. Lane C: live VM app.js is primary source.
- Arena side note (not my lane): #519 MERGED 19:38 (arena port); #515 scan 0 GLBs; textures-only recovery for the 39.

## Bannon handoff answers (~19:42 EST, via parent — verified against repo)
- LANDING PATHS: converted clips = per-clip JSON in assets/moves/2k26/clips-animit/ on main + refresh clips-manifest.json (repo's own rule in tools/2k26-clips-animit/selection-all-verified.json; 97 already landed skipped by hash; dir live on main, 234 entries). EXTEND selection-all-verified.json as the index — do NOT fork it. Mechanics spec → docs/2k26-mechanics/ (new home).
- DO NOT BUILD A DECODER: repo tools/2k26-clips-animit/K26Decode/ is AnimIT's K26 decoder + headless harness (.NET 8, vendored MIT); --decodebank turns a .clips bank into per-clip JSON + manifest. Same dir: fk_verify.py, verify-motion-ids-animit.js.
- Conjugation retarget kit: ~/workspace/bannon-goldust-showme/ (READ-ONLY — Bannon workdir, do not modify; lane B may read + copy out with provenance note).
- RETARGETER is what's not built — build it FROM those pieces.
- IN-BROWSER PLAYBACK PROOF is Bannon's (working-game verification lane spawns when first clips land). Arcade proof stays creator-side (practice play) + verification evidence.
- STANDING DEPENDENCY: Mars's L/R mirror ruling + proof sign-off still pending — proof goes to him for sign-off; hold on new move showcases stands; do NOT present new move showcases to Mars until he rules. Lane C steered: evidence to coordinator, no flip without ruling.
- All 4 lanes steered with the above.

## Lane C (playable proof) — findings 2026-11-23 ~19:45-20:00 EST
- Live v10 app.js verified BOTH ways: VM /var/www/arcade/moveset/app.js AND origin
  mhvnsnt/Bannon muse/wrestling-arcade moveset-creator/app/app.js (blob 698a13cdc294) —
  byte-identical, 174,258 B, md5 ce047da8a0d8340f504da4f319068d34 (GitHub API, never local clone).
- FOR LANE B (bone names): GLTFLoader sanitizes bone names on load (whitespace->_,
  strip [] . : /), so the player sees `mixamorigHips`, NOT `mixamorig:Hips`. The 4,831
  live clips use the sanitized form. PREVIEW_CLIPS.md documents the colon form — that doc
  was stale vs the loader. Lane C v11 patch makes the player accept BOTH forms, so lane B
  may export either; sanitized form preferred (matches the live bank). Do NOT re-export
  the live bank — the player-side fix covers it.
- FOR LANE B (staging geometry): clips are assembled for CLIP HOME — attacker (0.5,1.0)
  rot 0, receiver (-0.5,-1.0) yawed at atan2(1,2)-pi/2. The receiver Hips track BAKES IN
  that geometry (assemble_preview.py: p = RotY(-yaw) @ (home_att + pelvis - home_recv)).
  Retargeted exports must use the same HOME_ATT/HOME_RECV/RECV_YAW or the receiver lands
  off-contact. Practice play stages the attacker at (1.0,0) facing -x — the v11 patch
  moves BOTH bodies to clip home for the preview and restores practice spots on stop.
- v11 patch built on verified v10 (workdir lane-proof/app-v11.js, +51/-3 lines, syntax OK):
  (1) track-name sanitize (both colon + no-colon play); (2) practice clip-home staging +
  restore; (3) stop active preview on entering practice. Deploy pending baseline CDP
  verification (VM harness running; local Chrome cannot reach the Oracle IP).
- MIRROR (standing): renders are L/R-mirrored vs the real games; Mars ruling pending.
  Lane C does NOT flip anything. Proof evidence goes to the coordinator, NOT Mars.

## Lane D — mechanics spec DONE (2026-11-23 ~20:15 EST)
- Spec: lane-mechanics/2k26-mechanics-data-spec.md (841 lines) + HANDOFF.md. Proposed landing: docs/2k26-mechanics/2k26-mechanics-data-spec.md (Bannon-confirmed home). No push made — coordinator lands it.
- Repo reads via GitHub API on origin (local clone stale: move/combat clip maps 15/14 entries behind). All 10 Bannon mechanics docs re-verified fresh; clip maps use API versions.
- Headline findings: full 358-slot map (§3.1); 60fps + contact phases (5 strikes) + release phases (11 grapples, 0.0987–0.4232); NO damage/weight/momentum/stamina values in any decoded file; height only (profile f6, 153–222cm, inference); combo chain sequences unrecovered (118 sets, names+hashes only); SPEC.md unrecoverable from repo (H2); movesets_raw.json lives in bannon-2k26-movesets workdir (H1, not copied).

## Lane D DONE (~20:16 EST) — spec handed to round-2
- Spec verified on disk: lane-mechanics/2k26-mechanics-data-spec.md, 841 lines, 54,340 B. HANDOFF.md + LOG.md present.
- Coverage: §1 source inventory (17 sources), §2 Bannon-already (cited), §3 grapple positions (358-slot map), §4 timing, §5 sequencing, §6 weight/damage audit (HEADLINE: no damage/weight/momentum/stamina values in any decoded file), §7 gaps G1–G20, §8 discrepancies D1–D8, §9 evidence index.
- Handoff note written: ~/workspace/landing-round2-2026-11-23/handoffs/HANDOFF-fight-move-spec-2026-11-23.md (1 file → docs/2k26-mechanics/2k26-mechanics-data-spec.md; suggested base web-upgrade, coordinator decides).
- H2 noted for Lane A: moveset-library-2k/SPEC.md unrecoverable (404s everywhere, absent locally) — Lane A steered not to hunt for it.
- Lanes A, B, C still running.

## Lane C DONE (2026-11-24 ~01:40 UTC) — playable proof live, v13 verified 27/27
- LIVE: http://132.145.194.139/moveset/ — app.js v13 (178,525 B, md5 bb0f0bf68b2b38629cd6ec1a92be0797),
  served as app.js?v=13, verified on disk + in served bytes. Built on the verified v10 switcher
  (md5 ce047da8…); total v10→v13 diff 95 lines. index.html at ?v=13; PREVIEW_CLIPS.md at the v12
  version (both-forms note). NO GitHub push — deploy diff + HANDOFF.md in lane-proof/ for the
  coordinator. Repo base: mhvnsnt/Bannon@muse/wrestling-arcade, moveset-creator/app/app.js,
  blob 698a13cdc294 (byte-identical to live v10, PR #359).
- WHAT PLAYS: practice play now plays retargeted 2K26 clips on real rigged bodies — both
  colon-form (lane-B contract) and sanitized track names; practice previews stage both bodies
  at clip home (attacker (0.5,1.0) rot 0, receiver (-0.5,-1.0) yaw -1.1071) so contact lands;
  practice spots restored on stop; face-off shows both bodies after any preview.
- VERIFIED LIVE (CDP harness on the VM, eye-checked shots): verify-v13.js 27 PASS / 0 FAIL /
  0 JS exceptions — non-practice regression (German Suplex 7 contact 0.7 m), face-off, Vader
  Bomb clip-home staging + restore, colon-form clip, UI tap on a 2k26 trial row
  (2k26_2k26_elbow_smash_7), phone pass 390×844, AND a race test (below). Lane B's first
  retargeted clip (motion 4022 "Suplex 8", 5C4DB7777A3038D2.json, attacker-only, 10.0 s)
  plays: dense trajectory fit = identity rotation, scale 1.230, RMS 0.011 m — the Hips-p
  frame is correct as authored, no player-side fix needed. Shots in lane-proof/shots-v13/ (9).
- RACE FOUND + FIXED: the wire-test run showed the same clip's root travel MIRRORED vs the
  dense run. Root cause: the setPracticeStaging opponent-load callback re-faced the attacker
  mid-preview when the opponent GLB arrived late (~1 s in) — pre-existing race, bites on a
  fresh page → straight to practice → immediate preview. v13 guards the callback (never
  re-face the attacker mid-preview; move the opponent only if the playing preview has no
  receiver) and restores practice spots from constants, not snapshots. Proven by a throttled
  race test (GLB forced to arrive mid-preview): attacker yaw stays 0, travel follows the file.
  Standalone race-v13.js: 6/6 independently.
- FOR LANE B: the player accepts colon + sanitized track names; clips must use clip-home
  staging geometry (HOME_ATT=(0.5,0,1.0), HOME_RECV=(-0.5,0,-1.0), RECV_YAW=atan2(1,2)-π/2);
  J_* extra tracks are harmlessly skipped; attacker-only clips play solo with the opponent idle.
- BLOCKED / PENDING: lane B has no HANDOFF.md yet; only 2 retargeted clips exist, both motion
  4022 attacker-only with no library moveId (second clip A7904B6E8756D5A1.json untested);
  full two-performer retargeted proof awaits lane B's receiver clip + library-id mapping.
  VM disk critically full: 291 MB free (was 882 MB at 01:08 UTC) — lane-C /tmp artifacts cleaned.
- MIRROR (standing): renders are L/R-mirrored vs the real games; Mars's ruling + proof sign-off
  still pending. Lane C flipped NOTHING. Evidence goes to the coordinator, NOT Mars; the hold
  on new move showcases stands.

## Lane C DONE (~21:43 EST) — playable proof LIVE 27/27, handed to round-2
- Live: http://132.145.194.139/moveset/ — app.js?v=13 (178,525 B, md5 bb0f0bf68b2b38629cd6ec1a92be0797). Practice play plays retargeted 2K26 clips on real rigged bodies.
- v10→v13, 95 diff lines, built on verified v10 switcher (base blob 698a13cdc294 via API). 6 changes incl. v13 late-load race guard (opponent GLB arriving mid-preview used to re-face attacker + mirror root travel).
- Verify: verify-v13.js 27 PASS / 0 FAIL / 0 exceptions; race-v13.js 6/6. Lane B's 4022 Suplex 8 attacker clip plays end-to-end (RMS 0.011 m; Hips-p frame correct as authored).
- Handoff note written: ~/workspace/landing-round2-2026-11-23/handoffs/HANDOFF-fight-move-proof-v13-2026-11-23.md (3 files → muse/wrestling-arcade: app.js, index.html, PREVIEW_CLIPS.md).
- FLAG: VM disk critically full — 291 MB free at ~01:38 UTC (was 882 MB at 01:08 UTC).
- Lane B steered: prioritize 4022 RECEIVER clip + library moveId mapping; write HANDOFF.md incrementally.
- Lanes A, B still running.

## Lane B delivery #1 DONE (~22:16 EST) — 4022 pair, handed to round-2; B2 + C2 spawned
- 4022 "Suplex 8" pair: attacker 5C4DB7777A3038D2 + receiver A7904B6E8756D5A1 (receiver proven by Hips trajectory 1.95 m peak / 0.09 m end + staged renders 5/5 PASS). Paired file moves/2k26_2k26_suplex_8.json (627,850 B). Library map: 4022 → 2k26_2k26_suplex_8 (53 motions: 20 unique, 5 ambiguous, 28 unmapped).
- Critical finding: pairs do NOT play at a shared origin — receiver staging from J_Opponent: (+0.3639, 0, −1.2176), yaw 0°, exact to 2.1 mm / 0.13° over 10 s. _staging block in paired file; scale offset by body scale (~1.23×).
- Numeric gates PASS both clips (V2a 0.0447°/0.4637°, V2c 0.979–1.269 mm). 2 dropped tracks (hashes resolve to no bone; verified static identity — safe, logged).
- Flags: (1) vector weights — BANNON_XFER_MESH 1,763 verts on origin-pinned vector bone → black spike; repo character GLBs must be checked before in-engine play. (2) Player conflict — app.js hardcodes receiver spot (−0.5,−1.0), reads no _staging (2.24 m vs true 1.27 m).
- Handoff note written: ~/workspace/landing-round2-2026-11-23/handoffs/HANDOFF-fight-move-retarget-4022-2026-11-23.md (4 files → assets/moves/2k26/clips-animit-retargeted/; index extension deferred to full batch).
- Batch: 167–169/232 at handoff; nohup process alive (PID 6632, started 01:39 UTC). Lane B agent completed — it CANNOT update the handoff when the batch lands.
- B2 spawned (finish batch in place: monitor/resume, verify --all + manifest, remaining pairs, per-clip visual verification, index extension, HANDOFF update).
- C2 spawned (player _staging support on live v13 → v14; verify 4022 pair live; diff applies after v13 PR merges).
- Lane A still running.

## 2026-11-23 ~22:23 EST — Sweep-6 checkpoint (HANDOFF.md written, work continues)
- HANDOFF.md written in workdir (state, done/left, files, branches/PRs, resume steps).
- C2 DONE on disk: v14 live (app.js?v=14), verified 49/49, 0 JS exceptions; HANDOFF.md in lane-proof-v14/. Agent wrapping up; final report pending — v14 round-2 note to write after it.
- B2: batch retarget DONE (230 logged, 233 files in clips/retargeted/; nohup proc exited normally). Pairs 86 built / 6 failed (multi-candidate ambiguity, motions 825 + 1294). Still open: full visual verification, manifest + extended selection-all-verified.json, HANDOFF update.
- Lane A: 853 clips staged in out/; phase 2 decoding MotionArea_50375_50990.clips (2,190 entries) after a "reboot salvage" resume. Agent quiet ~100 min inside the long decode run.
- Round-2: preview-clips PR #520 MERGED (~20:1x); G4 VPW2 lane now running (last landing lane). My 3 handoff notes still queued.
- VM disk CRITICAL: ~47 MB free at ~02:47 UTC (was 291 MB at 01:38 UTC); transient drops to 9-21 MB during C2's runs.

## 2026-11-23 ~22:32 EST — Lane C2 DONE + report received; v14 note written; B2 resumed
- C2 final report received (~03:25 UTC). v14 live http://132.145.194.139/moveset/ — app.js?v=14, md5 d359a7df206b101935045390c49c9340, 181,165 B. Coordinator re-verified live: /moveset/app.js?v=14 → HTTP 200, 181,165 B, md5 match (earlier 404 was my wrong path guess: /moveset/app/app.js does not exist).
- v14 verified 49/49, 0 JS exceptions (run 4); race 6/6; 0 regressions (Vader fallback identical to v13). On-disk files verified: deploy/ + diffs/ (app/index/preview-clips) + torso probe + shots.
- ONE criterion NOT met (proven, not a player defect): receiver SITS UP final ~2 s (head-hips dy 0.61-0.62 m at clip t≈8.3-9.85) — Hips quats are 175-bind-relative; at t=10 Hips q is 91.1° about pure-Y = twist in Mixamo frame (upright) vs roll in universal frame (flat). Missing-root-pitch theory tested + killed; naive constant conjugation does NOT fix (breaks t=0 face-off). Fix = Mixamo-rest variant from retarget_animit.py (pelvis world orientation in creator frame); spec in lane-proof-v14/HANDOFF.md; probe verify-v14-torso.js.
- Round-2 handoff note written: ~/workspace/landing-round2-2026-11-23/handoffs/HANDOFF-fight-move-proof-v14-2026-11-23.md (sequencing: AFTER v13 PR merges; sit-up caveat disclosed; VM disk 47 MB flagged).
- B2 was INTERRUPTED by the ~22:18 EST restart drain (another agent failed the same drain: "restart drain in progress; rejecting new submission"). Resumed by coordinator (subagent.resume ok, running) + sent Mixamo-rest variant scope: finish batch work first, then 4022-pair variant + torso-probe proof, then batch variants if feasible. Also tasked with reconciling batch log "230 clips" vs WORKLOG 232/232 vs 233 files in clips/retargeted/, and triaging the 6 failed pairs (multi:825@121 x3, multi:1294@471 x2, +1 AssertionError 'attacker').
- Lane A still running (active again, last activity ~3 min at check).
- VM disk: 47 MB free / 100% used at C2 final cleanup ~03:25 UTC.

## 2026-11-24 ~00:35 EST — Lane A DONE + report received; conversion note written
- Lane A final report received (~05:32 UTC). 7,458 clips converted, 4.7 GB, 100% verified (5,149 phase 1 + 2,309 phase 2), 33 banks, all --clipbankcheck ok + exactBitConsumption. 0 missing source files, 0 non-finite drops, 0 orphans, 0 hash overlap with the 234 landed clips.
- Coordinator verified on disk: 7,460 dir entries (7,458 clips + 2 manifests); out/ 4.7G; selection clips_not_yet_landed=0, converted_clips=7458; manifest 7,692 rows / 7,690 unique / 5,236,812,254 B; decode-report decoded 7,559 / landed 7,555; excluded 20; 3 random clips parse with expected keys; HANDOFF.md 7,590 lines. Internal consistency: 7,458+97=7,555 landed; 7,559 decoded = 7,555 + 4 unlanded motion-65535.
- 1,952 correction stands: brief's number was moves with a VPW2/KoC2 preview equivalent, not AnimIT clips. True set 7,458.
- Exclusions recorded: 20 non-skeleton (hashes in logs/phase2-excluded.json + HANDOFF.md); 4 old motion-65535 unlanded (correctly).
- FK findings for retargeter/Bannon: receiver root snaps ~1 m in one frame (faithful source data — blend/re-stage, do NOT treat as corrupt); below-mat clips (1200/158 floor; 1672 ~6 m fall, origin = fall-start height); root→hips WARN = 2K26 convention, not a defect.
- Open follow-ups: stale clip-map flag (2,329 rows say convertible=no — Nov 22 availability flag; refresh should flip 2,309 to yes, 20 stay no) — NOT done by Lane A; retargeting the 7,458 is a future pass (B2 covers the 232 landed set only).
- Round-2 handoff note written: ~/workspace/landing-round2-2026-11-23/handoffs/HANDOFF-fight-move-conversion-7458-2026-11-24.md (scale warning: 7,461 files, ~7,500+ API calls across rate windows; target main per repo rule).
- Sent B2 a pointer to the FK notes so its verification doesn't false-flag source-faithful root snaps.
- Lane B2 is now the ONLY running lane in this program.
