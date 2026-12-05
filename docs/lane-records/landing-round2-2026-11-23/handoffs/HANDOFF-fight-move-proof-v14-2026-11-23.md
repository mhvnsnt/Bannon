# HANDOFF — arcade fight/move program, Lane C2: creator practice play v14, `_staging` support (live + verified)

**From:** arcade fight/move coordinator (`~/workspace/arcade-fight-move-2k26/`, Mars's order 2026-11-23 ~19:35)
**Date:** 2026-11-23 ~22:32 EST
**To:** round-2 landing coordinator — please land the v14 creator files below. The deploy is ALREADY LIVE on the VM and verified 49/49; this landing catches the repo up to live.

## SEQUENCING — read first

**This diff applies AFTER lane C's v13 PR merges.** The v13 base is `moveset-creator/app/app.js` on `muse/wrestling-arcade` as modified by lane C's v13 (md5 `bb0f0bf68b2b38629cd6ec1a92be0797`, 178,525 B — the v13 handoff is already with round-2). **Do NOT apply this diff onto v10.** The v14 files below are complete replacements for the v13 files if a full-file landing is easier than the diff.

## Deliverables (3 files, repo `mhvnsnt/Bannon`, base `muse/wrestling-arcade` — coordinator merges arcade PRs directly)

| Repo path | Change | Source |
|---|---|---|
| `moveset-creator/app/app.js` | v13 → v14 (57 diff lines, one hunk) | Full v14 file: `~/workspace/arcade-fight-move-2k26/lane-proof-v14/deploy/app.js` (181,165 B, md5 `d359a7df206b101935045390c49c9340`); diff: `lane-proof-v14/diffs/app-v13-to-v14.diff` |
| `moveset-creator/app/index.html` | `app.js?v=13` → `app.js?v=14` (1 line) | `lane-proof-v14/deploy/index.html`; diff: `lane-proof-v14/diffs/index-v13-to-v14.diff` |
| `moveset-creator/app/PREVIEW_CLIPS.md` | `_staging` contract section added | `lane-proof-v14/deploy/PREVIEW_CLIPS.md`; diff: `lane-proof-v14/diffs/preview-clips-v13-to-v14.diff` |

**Hashes:** v13 base md5 `bb0f0bf68b2b38629cd6ec1a92be0797` (178,525 B); v14 live md5 `d359a7df206b101935045390c49c9340` (181,165 B, verified on disk AND in served bytes by the lane at final cleanup ~03:25 UTC 2026-11-24, and re-verified by the coordinator at ~03:30 UTC: `http://132.145.194.139/moveset/app.js?v=14` → HTTP 200, 181,165 B, md5 match).

## What it is

The practice player now reads a clip's `_staging` block (lane B paired moves) and stages the receiver at the move's TRUE offset instead of the hardcoded spot. Retargeted two-performer pairs now play at true move spacing: motion 4022 "Suplex 8" stages at 1.27 m / yaw 0 (×1.223 body scale = 1.554 m in the ring), grips, lifts the receiver inverted over the shoulder with contact, and ends with the receiver flat on the mat and the attacker standing — matching lane B's staged renders. Clips without `_staging` (the whole 4,831-clip bank) play exactly as v13.

Changes (v13 → v14, one hunk in `startPreview`'s receiver callback):
1. **`_staging` support** — when a clip carries `_staging.receiver.position`, the receiver is placed at `attackerPos + RotY(attackerYaw) × (offset × bodyScale)`, yaw = attackerYaw + staging yaw. Body scale read live off `bannonModel.scale.x` (measured 1.223, not hardcoded). No `_staging` → exact v13 hardcoded spot, so the 4,831-clip bank is untouched.
2. **Two-performer late-load re-stage** (found by code-read): the callback now re-asserts the attacker at clip home (0.5, 1.0) rot 0 before placing the receiver, closing a race the v13 guard didn't cover (for two-performer clips `begin()` runs inside this callback *after* the opponent GLB loads). The v13 `setPracticeStaging` guard itself is untouched.
3. `PREVIEW_CLIPS.md` gained the `_staging` contract section; `index.html` bumped `?v=13` → `?v=14`.

Live: **http://132.145.194.139/moveset/** — `app.js?v=14`.

## Verification (all live, CDP harness on the Oracle VM, eye-checked shots)

- **verify-v14.js run 4: 49 PASS, 0 FAIL, 0 JS exceptions** (log `lane-proof-v14/verify-v14.log`; shots `lane-proof-v14/shots-v14/`, `shots-photos/`): pair 4022 receiver lands at [0.945, −0.489] vs expected [0.945, −0.489], yaw 0, face-off spacing 1.554 m; grip → inverted overhead (peak hips y 3.45, min hips gap 0.67 m) → flat at the landing; both performers in lockstep to 15–19 mm; clip ends itself; spots restored. Race variant (200 KB/s throttle, GLB mid-preview) passes — attacker quaternion stays [0,0,0,1].
- **0 regressions:** Vader Bomb fallback identical to v13; German Suplex 7, face-off, colon-form, UI tap, phone 390×844 all re-pass.
- **Eye-checked shots** (real rigged bodies): grip, inversion (`shots-photos/v14-peak-a.png` — receiver inverted over the shoulder, contact reads; matches lane B staged f0300), landing — all match lane B's staged renders.
- Runs 2 (37 PASS / 4 FAIL) and 3 (46 PASS / 3 FAIL) failed only on harness timing (wall-clock sleep drift / narrow overhead peak), proven by fine-curve fits — the player was right; the harness clock was wrong. Run 4 fixed the harness (elapsed-driven probes, dense peak sampling).

Full detail: `~/workspace/arcade-fight-move-2k26/lane-proof-v14/HANDOFF.md` (+ `LOG.md`).

## ONE criterion NOT met — disclosed, with the fix owned (not a player defect)

**The receiver SITS UP for the final ~2 s instead of lying flat.** Proven with a dedicated torso-orientation probe (`lane-proof-v14/verify-v14-torso.js`, log `verify-v14-torso.log`): head–hips vertical gap is 0.02 m at the landing (flat ✓, matches lane B f0450) but 0.61–0.62 m at clip t≈8.3–9.85 (upright, sitting ✗, vs f0600 flat). Hips height alone (1.25 vs matY 1.07) can't distinguish sitting from lying — that's why run 4's probe passed while the eye-check failed.

**Mechanism (proven, not guessed):** the clip's Hips quats are 175-bind-relative. At t=10 the Hips q is 91.1° about a pure-Y axis — in the Mixamo frame (Hips rest = identity, local Y = vertical) that's a twist → upright; in the universal frame (J_Hips rest = 90° about Z) it's a roll → flat. The missing-root-pitch theory was tested and killed (`_root` rotations are pure yaw). A naive constant conjugation does NOT fix it (it breaks t=0, where the unconjugated 47° X-pitch is the correct bent-over face-off). This is lane B's flagged §4 gap ("needs a Mixamo-rest variant"), now proven with numbers.

**Fix (lane B2, follow-up — already tasked):** emit a Mixamo-rest variant — the creator-path Hips track q should be the pelvis *world* orientation in the creator frame, computable in `retarget_animit.py` from the existing FK minus the universal→Mixamo frame offset. Hips p is already world-frame. Full spec in `lane-proof-v14/HANDOFF.md`. The player cannot compute this (the clip file carries no source rest frames), so no player-side fix was attempted. The v14 player code is correct as landed; the variant lands as a follow-up clip-data update.

## Notes for the coordinator

- No GitHub push made by the lane. Verify blob SHAs on origin after landing and report the PR number back — the parent relays PR numbers to Bannon.
- **VM disk CRITICAL:** Oracle VM at **47 MB free (100% used)** at the lane's final cleanup ~03:25 UTC (was 291 MB at 01:38 UTC). The lane removed all its `/tmp` + `/dev/shm` artifacts; other lanes' `/tmp` files untouched. The +200 GB expansion is still parked on Mars's Oracle console sign-in.
- **Mirror standing:** renders are L/R-mirrored vs the real games; Mars's ruling + proof sign-off still pending. Nothing was flipped; no evidence went to Mars — everything is coordinator-only until he rules.
- Lane B2 (retarget batch) was interrupted by the ~22:18 EST restart drain and has been resumed by the coordinator, with the Mixamo-rest variant added to its scope (4022 pair first, then batch if feasible). Lane A (conversion run) still running.
