# HANDOFF — arcade fight/move program, Lane B2: full retarget batch (232 clips + 89 pairs + Mixamo variant)

**From:** arcade fight/move coordinator (`~/workspace/arcade-fight-move-2k26/`, Mars's order 2026-11-23 ~19:35)
**Date:** 2026-11-24 ~01:05 EST
**To:** round-2 landing coordinator — please land the retargeted batch below. Nothing was pushed by the lane; the coordinator lands from the workdir.

## SUPERSEDES + MERGE — read first

1. **This note SUPERSEDES `HANDOFF-fight-move-retarget-4022-2026-11-23.md`** (delivery #1). The 4022 pair + `moveid_map.json` from that note are included in this batch (the 4022 pair is one of the 89; the map is the final version). Land this batch; skip the delivery-#1 files. (If delivery #1 already landed, this batch overwrites with identical content — harmless.)
2. **The `selection-all-verified.json` MUST BE MERGED, not landed as-is.** Lane B2 extended the ORIGINAL file (`clips_not_yet_landed` = 4779, no `converted_clips` key); Lane A extended it with the conversion fields (`clips_not_yet_landed` = 0, `converted_clips` = 7458, no `retarget` key). The final file needs BOTH: Lane A's conversion fields + B2's `retarget` key. Do NOT land either version over the other — merge the two extensions into one file. (Coordinator-verified: B2's file has `retarget` + 4779 + no `converted_clips`; Lane A's has 0 + 7458 + no `retarget`.)

## Deliverables (644 files + merged index, repo `mhvnsnt/Bannon`, target **main**)

| Source (workdir `~/workspace/arcade-fight-move-2k26/lane-retargeter/`) | Destination | Count |
|---|---|---|
| `clips/retargeted/<hash>.json` | `assets/moves/2k26/clips-animit-retargeted/<hash>.json` | 232 clips, 42,616,506 B |
| `clips/retargeted/clips-manifest.json` | `assets/moves/2k26/clips-animit-retargeted/clips-manifest.json` | 1 (232 entries, verify 135/97/0, 89 paired moves, mixamo complete) |
| `moves/<moveId>.json` | `assets/moves/2k26/clips-animit-retargeted/moves/<moveId>.json` | 89 paired moves |
| `code/moveid_map.json` | `assets/moves/2k26/clips-animit-retargeted/moveid-map.json` | 1 (53 motions: 20 unique, 5 ambiguous, 28 unmapped) |
| `clips/retargeted-mixamo/<hash>.json` | `assets/moves/2k26/clips-animit-retargeted/mixamo/<hash>.json` | 232 Mixamo-rest variant clips |
| `moves-mixamo/<moveId>.json` | `assets/moves/2k26/clips-animit-retargeted/mixamo/moves/<moveId>.json` | 89 Mixamo variant pairs |
| `code/selection-all-verified.json` (`retarget` key) | `tools/2k26-clips-animit/selection-all-verified.json` | MERGE with Lane A's version (see above) |

**NOT for landing:** `clips/retargeted-pre-flip/` (3 old sunk clips, preserved as evidence only), `_retarget-log.json` files, `renders/` (452 files — verification evidence only), `verify/` reports (the manifest carries the summary), `logs/`, `code/` scripts (the retargeter itself lives in the workdir; Bannon can pull `code/retarget_animit.py` if the wiring lane wants it).

Full detail: `~/workspace/arcade-fight-move-2k26/lane-retargeter/HANDOFF.md` (final numbers pass done, status LANE COMPLETE, landing paths §2, verification §3, opens §7) + `WORKLOG.md`.

## What it is

Decoded AnimIT clips retargeted onto the universal 175-joint rig by conjugation per joint (`C_j = R_t^-1 G R_s`); quats bind-relative XYZW; `mixamorig:*` track names; **NO L/R flip** (Mars's mirror ruling pending). Paired moves carry `_staging` (J_Opponent method, J_anim_origin fallback where the clip has no J_Opponent track). Universal variants are canonical for in-engine use; Mixamo variants are creator-path only.

## Verification (coordinator-verified on disk)

- **Counts:** 232/232 universal clips (234 files in dir = 232 + manifest + `_retarget-log.json`); 232/232 Mixamo (233 files = 232 + log); 89 + 89 pairs; manifest 232 entries, `total_bytes` 42,616,506, `verify_pass` 135 / `verify_fail` 97 / `verify_unrun` 0; selection `retarget` key status complete, 89 pairs, 4 failed, 20/5/28 moveId split, mixamo 232. All pre-existing selection keys intact.
- **Numeric** (`verify/verify-all-report.json`, re-run after the root-Y fix): **135/232 PASS, 0 errors.** V1/V3 pass on all 232; V2a passes on all 232 (mean ≤0.12°, max ≤0.53°). The 97 fails are V2b-max (62) and/or V2c (47) only (V2b-only 50, V2c-only 35, both 12). Mechanisms documented in HANDOFF §3 + the manifest's `verify_note`: V2b-max is rest-difference amplification on fingertips/toes + small-displacement noise (proven by chain walk; V2b mean passes on 223/232); V2c is keyframe-reduction stack-up (2.02–3.09 mm vs the 2 mm bar, visually irrelevant). **The 3 root-Y-flipped clips fail V2b BY DESIGN** (mean 67–85°): the flip deliberately inverts the root's vertical displacement vs the source frame — they passed before the flip (2.8–4.3°) while rendering sunk. Regression check confirms exactly those 3 clips differ from the pre-flip report (preserved as `verify/verify-all-report-pre-flip.json`). Renders are the decisive gate throughout.
- **Visual** (`code/render_check.json` — coordinator counted the verdicts): **pairs 89/89 PASS; solos 51/54 PASS, 3 FLAG; failed controls 4/4 CONFIRMED-REJECT.** Main batch 383/383 frames + fix-up batch 125/125 + root-Y batch 9/9, all eye-checked on real rigged bodies. All root-gap flags resolved; 17/17 cutoff frames fixed; the solo-hide bug fixed and verified (17-solo spot sample, exactly one body per tile); 8 DEFERRED solos all PASS.
- **Reconciliations (both closed):** (a) batch log "retargeted 230" + 2 pre-existing 4022 files skipped by `--resume` = 232; the 233rd file is `_retarget-log.json` (same for Mixamo). (b) 6 failed pairs → 89 built + 4 rejected: 5 multi-group builds failed on the role assert (driver bug) + 1 probe failure (1294 A9338F+FEC548, 1275 mm drift). Hand-resolved: 1294 → one built pair (A9338F att, B3EF54 rec, drift 1.6 mm); 825 → one built pair (FFD2E3 att, 073675 rec, contact 0.08 m). The 4 rejects are recorded with reasons in `code/pair_build_report.json` and confirmed by the failed-control renders.
- **Lane A FK notes applied:** 69/232 batch clips carry Lane A's root-Y snap class (>25 cm in one frame); **66/69 are handled correctly by the FK** (retargeted Hips smooth, max step 3–18 cm — the root step is a datum change compensated by the Hips-local step, proven on 3F4D42E9). Lane A's named snap clips and motions 711/158/1200/1672 are NOT in this batch.

## Mixamo-rest variant — complete, proven live

The creator-path end-pose defect from lane C2 (receiver sits up — Hips q 91.1° about pure-Y reads as twist in the Mixamo frame, roll in the universal frame) is FIXED by this variant. Formula `q_mixamo = W_rel @ R_u` in `code/retarget_animit.py --mixamo` (only the Hips track q differs; `_root`/`_hipsLocal` identical, Hips p same curve to ≤0.6 mm). **4022 pair proven LIVE on the VM** (torso probe ~04:08 UTC, log `verify/torso-mixamo-live.log`): receiver dy −0.05 at t=9.93 vs +0.61 universal — FLAT; attacker unchanged. Offline probe (`code/probe_mixamo.py`) matched live to the 1.23× model scale. Full batch: 232 clips + 89 pairs (88 built, 1 skipped — the live-verified 4022 pair, 0 failed); staging parity 89/89 vs universal (≤2 mm, ≤0.05°).

## KNOWN DEFECTS — disclosed (follow-up, not this lane)

1. **TELEPORT on the 3 root-Y-flipped clips** (`A343801F` 55256__080 "Standing Shooting Star", `9BC5551F` 55256__100, `8747AFF0` 55257__025 "Running Avalanche Splash"): the `--flip-root-y` fix (negate J_Root Y + mirror J_Opponent local Y about maxRootY/2) restored the jumps and the 3 pairs rebuilt clean (staging Y −1.40/−1.51 → +0.001/+0.002/0.000, renders 9/9 PASS) — BUT the flip breaks the source root/Hips-local step compensation, so the retargeted Hips **teleports +109/+172/+221 cm in ONE frame** at f16/f13/f20. The 3 sampled render frames straddle it, so renders pass — live 60 fps playback would show a 1-frame jump at 0.22–0.33 s. A full root+Hips flip was tested and REJECTED (teleport gone, but f0 floats to Hips +2.12). Fix direction: step-aware flip or Lane A's root blending. Applies to universal + Mixamo variants + the 3 rebuilt pairs. Recorded in HANDOFF §3/§7, `render_check.json`, WORKLOG.
2. **3 traverse solos stay FLAG** (`3F4D42E9`, `D5875712`, `D5875812`): their plunge is a smooth fast drop, not a snap — the FLAG is the end rest (−0.34/−0.36), which matches no level in the batch (mat cluster +0.07, no floor cluster). Per-clip fix pass owed (a blanket negation does NOT fix a both-signs traverse).
3. **MoveId gaps — library owner's call, NOT invented:** 5 ambiguous (40, 54, 130, 133, 65535) + 28 unmapped; provisional `animit_<motion>` used throughout. Full list in `code/moveid_map.json`.
4. Lane A's 7,458 new clips are a future retarget pass (the retargeter + flip + snap findings carry over directly). Optional: V2c gate tightening (1 mm Hips reduction); IK contact pass if renders ever show >~10 cm contact misses.

## Notes for the coordinator

- No GitHub push made by the lane. Verify blob SHAs on origin after landing and report the PR number(s) back — the parent relays PR numbers to Bannon.
- **VM disk CRITICAL:** Oracle VM at 46 MB free / 100% used (B2's cleanup ~04:08 UTC). The +200 GB expansion is still parked on Mars's Oracle console sign-in.
- **Mirror standing:** nothing was flipped; Mars's L/R ruling + proof sign-off still pending. No evidence went to Mars.
- This is the LAST lane of the arcade fight/move program — all 6 lanes are now complete (A conversion, B/B2 retargeter, C v13, C2 v14, D spec). Six round-2 handoff notes total (this one supersedes the 4022 delivery-#1 note, so 5 live landings + 1 superseded).
