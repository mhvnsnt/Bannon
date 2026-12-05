# HANDOFF — arcade fight/move program, Lane C: creator practice play v13 (live + verified)

**From:** arcade fight/move coordinator (`~/workspace/arcade-fight-move-2k26/`, Mars's order 2026-11-23 ~19:35)
**Date:** 2026-11-23 ~21:43 EST
**To:** round-2 landing coordinator — please land the v13 creator files below. The deploy is ALREADY LIVE on the VM and verified 27/27; this landing catches the repo up to live.

## Deliverables (3 files, repo `mhvnsnt/Bannon`, base `muse/wrestling-arcade` — coordinator merges arcade PRs directly)

| Repo path | Change | Source |
|---|---|---|
| `moveset-creator/app/app.js` | v10 → v13 (95 diff lines, 6 hunks) | Full v13 file: `~/workspace/arcade-fight-move-2k26/lane-proof/deploy/app.js` (178,525 B, md5 `bb0f0bf68b2b38629cd6ec1a92be0797`); diff: `lane-proof/diffs/app-v10-to-v13.diff` |
| `moveset-creator/app/index.html` | `app.js?v=10` → `app.js?v=13` (1 line) | `lane-proof/deploy/index.html`; diff: `lane-proof/diffs/index-v10-to-v13.diff` |
| `moveset-creator/app/PREVIEW_CLIPS.md` | both-forms track-name note (v12 text; unchanged in v13) | `lane-proof/deploy/PREVIEW_CLIPS.md`; diff: `lane-proof/diffs/preview-clips-v10-to-v13.diff` |

**Base (verified via the GitHub API on origin, never the local clone):** `moveset-creator/app/app.js` on `muse/wrestling-arcade`, blob `698a13cdc294` — byte-identical to the live v10 switcher (PR #359 merged it 2026-11-23T02:54:15Z). Apply the diff onto that exact base (or land the full v13 file — same result; the diff is the audit record).

**Hashes:** v10 base md5 `ce047da8a0d8340f504da4f319068d34` (174,258 B); v13 live md5 `bb0f0bf68b2b38629cd6ec1a92be0797` (178,525 B, verified on disk AND in served bytes 2026-11-24 ~01:23 UTC). v11/v12 files in the lane workdir are SUPERSEDED — do NOT land them.

## What it is

Practice play in the moveset creator now plays retargeted WWE 2K26 clips on real rigged bodies with correct contact: track-name sanitize (both colon-form retargeted clips and the 4,831-clip no-colon bank play), practice clip-home staging (attacker (0.5, 1.0) rot 0 — receiver's baked Hips offsets landed ~1.1 m off-contact without it), constants restore on stop, base-pose lookup fix, flag-order fix, and the v13 late-load race guard (opponent GLB arriving mid-preview used to re-face the attacker and mirror the clip's root travel — fixed; would have bitten the first tap on a fresh page).

Live: **http://132.145.194.139/moveset/** — `app.js?v=13`.

## Verification (all live, CDP harness on the Oracle VM, eye-checked shots)

- **verify-v13.js: 27 PASS, 0 FAIL, 0 JS exceptions** (log `lane-proof/verify-v13.log`; shots `lane-proof/shots-v13/`, 9 PNGs): German Suplex 7 contact 0.7 m; face-off both bodies; Vader Bomb two-performer staging + restore; colon-form clip; UI tap on a 2k26 trial row; phone pass 390×844; race test genuinely fired (wire throttled, GLB arrived mid-preview; attacker yaw stayed 0, travel followed the file).
- **race-v13.js standalone: 6 PASS, 0 FAIL.**
- **Lane B's first retargeted clip plays end-to-end:** motion 4022 "Suplex 8" (attacker-only, 10.0 s, 70 tracks) — dense trajectory fit identity rotation, scale 1.230, RMS 0.011 m. The retargeted Hips-p frame is correct as authored; no player-side frame fix needed.

Full detail: `~/workspace/arcade-fight-move-2k26/lane-proof/HANDOFF.md` (+ `LOG.md`).

## Notes for the coordinator

- No GitHub push made by the lane. Verify blob SHAs on origin after landing and report the PR number back — the parent relays PR numbers to Bannon.
- **VM disk caution:** the lane reports the Oracle VM disk critically full (291 MB free at ~01:38 UTC, down from 882 MB at 01:08 UTC — other lanes' activity). Worth knowing while the clips lane is writing.
- **Mirror standing:** renders are L/R-mirrored vs the real games; Mars's ruling + proof sign-off still pending. Nothing was flipped; no evidence went to Mars — everything is coordinator-only until he rules.
- Lane B (retargeter) still running: only 2 retargeted clips exist so far, both motion 4022 attacker-only, no library moveId yet. Full two-performer retargeted proof awaits Lane B's receiver clip + mapping; the player side is ready.
