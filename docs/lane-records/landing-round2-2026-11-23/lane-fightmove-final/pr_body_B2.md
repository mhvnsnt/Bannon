Round 3 fight/move — Lane B2: full retarget batch (232 clips + 89 pairs + Mixamo variant; arcade fight/move program, Mars's order 2026-11-23). This batch SUPERSEDES the delivery-#1 note (the 4022 pair + moveid-map from #529 are included here, byte-identical to #529's branch blobs — verified before pushing).

645 files, branch `muse/land-retarget-batch-r3`, base `muse/web-upgrade` @ `d572784cff75bbf8bd5900b582aff6cd666dc2ad`:
- 232 universal retargeted clips → `assets/moves/2k26/clips-animit-retargeted/<hash>.json` (42,616,506 B) + `clips-manifest.json` (232 entries, verify 135 pass / 97 fail-triaged / 0 unrun)
- 89 paired moves → `.../clips-animit-retargeted/moves/<moveId>.json` + `moveid-map.json` (53 motions: 20 unique, 5 ambiguous, 28 unmapped)
- 232 Mixamo-rest variant clips → `.../clips-animit-retargeted/mixamo/<hash>.json` + 89 variant pairs → `.../mixamo/moves/<moveId>.json` (creator path only; the 4022 pair was proven LIVE on the VM — receiver flat at t=9.93)
- MERGED `tools/2k26-clips-animit/selection-all-verified.json` = Lane A's conversion fields (`clips_not_yet_landed` 0, `converted_clips` 7458) + B2's `retarget` key (status complete, 89 pairs, 4 failed, 20/5/28 moveId split, mixamo 232). Merge verified key-by-key: the only differences between the two local versions were the conversion fields + the `retarget` key.

MERGE ORDER — merge AFTER the Lane A conversion PR (`muse/land-conversion-7458-r3`). If `selection-all-verified.json` conflicts at merge time, take THIS PR's version (superset: Lane A's conversion fields + B2's `retarget` key).

Method: conjugation retarget per joint onto the universal 175-joint rig; quats bind-relative XYZW; `mixamorig:*` track names; NO L/R flip (Mars's mirror ruling pending). Paired moves carry `_staging` (J_Opponent method, J_anim_origin fallback). Universal variants are canonical for in-engine use; Mixamo variants are creator-path only.

Verification: 135/232 numeric PASS, 0 errors (the 97 fails are V2b-max and/or V2c only, triaged in the lane HANDOFF — rest-difference amplification + keyframe-reduction stack-up, visually irrelevant). Visual: pairs 89/89 PASS, solos 51/54 PASS, failed controls 4/4 CONFIRMED-REJECT, all on real rigged bodies. All 645 files verified on the branch by git blob SHA. Head `__HEAD_SHA__`.

DISCLOSED DEFECTS (follow-up, not this lane):
1. TELEPORT on the 3 root-Y-flipped clips (`A343801F` 55256__080 "Standing Shooting Star", `9BC5551F` 55256__100, `8747AFF0` 55257__025 "Running Avalanche Splash"): the flip restores the jumps but the retargeted Hips teleports +109/+172/+221 cm in ONE frame at f16/f13/f20 (live 60 fps playback would show a 1-frame jump at 0.22–0.33 s; the 3 sampled render frames straddle it, so renders pass). Applies to universal + Mixamo variants + the 3 rebuilt pairs. Fix direction: step-aware flip or Lane A's root blending.
2. 3 traverse solos stay FLAG (`3F4D42E9`, `D5875712`, `D5875812`): end rest −0.34/−0.36 matches no level in the batch; per-clip fix pass owed (a blanket negation does NOT fix a both-signs traverse).
3. MoveId gaps — library owner's call, NOT invented: 5 ambiguous (40, 54, 130, 133, 65535) + 28 unmapped; provisional `animit_<motion>` used throughout.

NOT landed: `clips/retargeted-pre-flip/` (3 old sunk clips, evidence only), `_retarget-log.json` files, `renders/` (452 files — coordinator HOLD F4 stands), `verify/` reports, `logs/`, `code/` scripts.
