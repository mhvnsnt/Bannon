# HANDOFF — arcade fight/move program, Lane A: 7,458 converted 2K26 AnimIT clips (verified, landing-ready)

**From:** arcade fight/move coordinator (`~/workspace/arcade-fight-move-2k26/`, Mars's order 2026-11-23 ~19:35)
**Date:** 2026-11-24 ~00:35 EST
**To:** round-2 landing coordinator — please land the converted clips below. Nothing was pushed by the lane; the coordinator lands from the workdir.

## Scale warning — read first

This is the biggest landing in the program: **7,461 files, ~4.7 GB of new clips** (plus 3 refreshed manifests). For scale, the preview-clips landing was 4,831 files / 1.43 GB in 13 commits (~4,890 calls). Expect **~7,500+ API calls, split across rate windows**; sequential Data API batches per the established pattern (api_push.py + PAT, ≤3 MB batches, verify blob SHAs). Individual clip blobs average ~630 KB (fine); the refreshed `clips-manifest.json` (2.76 MB) and `decode-report.json` (1.29 MB) are single blobs under the transport limit.

## Deliverables (repo `mhvnsnt/Bannon`, target **main** — the repo's own rule)

Per `tools/2k26-clips-animit/selection-all-verified.json`: "land per-clip JSON in `assets/moves/2k26/clips-animit/` + refresh `clips-manifest.json`." Bannon confirmed these landing paths. The lane extended `selection-all-verified.json` in place — do NOT fork it.

| Destination | Change | Source |
|---|---|---|
| `assets/moves/2k26/clips-animit/<clip>.json` | 7,458 NEW per-clip JSONs (4.7 GB), pure addition | `~/workspace/arcade-fight-move-2k26/lane-conversion/out/assets/moves/2k26/clips-animit/` (7,460 entries = 7,458 clips + 2 manifests below) |
| `assets/moves/2k26/clips-animit/clips-manifest.json` | Refresh (7,692 rows / 7,690 unique files / 5.24 GB total) | Same dir, 2,759,471 B |
| `assets/moves/2k26/clips-animit/decode-report.json` | Refresh (decoded 7,559, landed 7,555) | Same dir, 1,288,532 B |
| `tools/2k26-clips-animit/selection-all-verified.json` | Extended in place: `clips_not_yet_landed` 4,779 → **0**, `converted_clips` 7,458 | `~/workspace/arcade-fight-move-2k26/lane-conversion/out/tools/2k26-clips-animit/selection-all-verified.json` (3,333 B) |

Full file list (7,461 files with exact destination paths): `~/workspace/arcade-fight-move-2k26/lane-conversion/HANDOFF.md` (7,590 lines). Lane log: `lane-conversion/LOG.md`.

## Counts (coordinator-verified on disk)

- **Phase 1 (mapped set):** 5,149 staged, 5,149/5,149 verified, 0 failures, worst quat-norm drift 9.5e-07.
- **Phase 2 (selection completion):** 2,309 staged (2,329 decoded, 20 excluded — see below), 2,309/2,309 verified, 0 failures, worst quat drift 9.63e-07.
- **Total: 7,458 clips, 4.7 GB.** 33 banks decoded, all `--clipbankcheck` ok + exactBitConsumption. 0 non-finite drops, 0 orphans.
- **0 hash overlap** with the 234 already-landed clips — no re-landing.
- Internal consistency checked by the coordinator: 7,458 new + 97 old landed = 7,555 landed ✓; decoded 7,559 = 7,555 landed + 4 unlanded motion-65535 ✓; manifest 7,692 rows / 7,690 unique / 5,236,812,254 B ✓; selection `clips_not_yet_landed` = 0, `converted_clips` = 7458 ✓; 3 random clips parse as valid JSON with expected keys ✓.
- Decoder: the repo's own `tools/2k26-clips-animit/K26Decode/` (`--decodebank`, .NET 8, vendored MIT) — no decoder was built. 3 VM reboots hit the lane; resume + raw-dir salvage worked each time.

## The 1,952 correction (stands — the brief's number was wrong)

The brief's "1,952 mapped-not-converted" was the count of moves with a VPW2/KoC2 **preview** equivalent, not AnimIT clips. The true convertible set from files in hand was 5,149 mapped-not-converted + the 2,309 selection completion = **7,458 landed-ready clips**, far larger than the brief assumed.

## Exclusions — recorded, not silent drops

- **20 decoded but non-skeleton, excluded from the landing set:** 14 low-track clips (2–6 tracks, motions 1980/1935/540/560/541/708/33060/706) + 6 clips with 66–67 tracks resolving to **zero** joints of the 166-joint wrestler skeleton (motions 264–268, bank `MotionArea_00240_00290.clips` — a different rig). Staged files deleted; all 20 hashes in `lane-conversion/logs/phase2-excluded.json` + HANDOFF.md. Re-decode from the listed bank if a use appears.
- **4 old clips still unlanded** (motion 65535, entrance non-skeleton/partial tracks from `1008407.clips`) — correctly never landed; 165 of the old 169 are now landed.

## FK findings — for the retargeter / Bannon wiring lane (in lane HANDOFF.md)

- **Receiver root snaps** (~1 m vertical root-Y snap in ONE frame, faithful source data): Brainbuster 2 f178, Seated Cannonball f20, N.L. Suplex f224, Dropkick 8 f39, both rope climbs, motions 711/158. Poses are continuous and physical; only the root Y snaps at the lift/climb. Landed attacker controls are clean (max step 2.5–2.7 cm). The retargeter must blend or re-stage the root at the snap; **do NOT treat it as corrupt data**.
- **Below-mat clips:** motion 1200 (feet −111 cm), motion 158 (−126 cm) are floor/ringside moves; **motion 1672 (`D2DCAFEEC8485F90`) is a ~6 m continuous fall** — clip origin is the fall-start height, not the mat. Stage by clip; do not assume mat-top origin for every clip.
- Root→hips WARN on nearly every clip including landed controls = known 2K26 root convention (ground-projected root; hips translate), not a defect. FK plots: `lane-conversion/logs/fk-*.png` (32/33 banks; `00023_00028` had no new clips).

## Open follow-ups (NOT done by this lane)

- **Stale clip-map flag:** all 2,329 Phase-2 rows in the repo clip-map say `convertible=no` with block "bank not extracted" — a Nov 22 availability flag, not a content verdict. The content test (bone-hash resolution) proves 2,309 are skeleton clips. A clip-map refresh should flip those rows to skeleton/convertible=yes; the 20 excluded rows stay non-convertible. Coordinator/Bannon follow-up — the lane did not touch the repo clip-map.
- **Retargeting the 7,458:** lane B2 is retargeting the 232 already-landed clips only. Retargeting this new 7,458-clip set onto the universal 175-joint rig is the next retarget pass (same proven retargeter + conjugation fix; FK notes above apply).

## Notes for the coordinator

- No GitHub push made by the lane. Verify blob SHAs on origin after landing and report the PR number(s) back — the parent relays PR numbers to Bannon.
- Cosmetic: the first 869 staged clips use stdlib `json.dump` float spelling, the rest orjson — identical values after re-parse, both valid JSON.
- Phase-2 banks deleted from the workdir after verification; all banks remain on the Oracle VM if a re-decode is ever needed. Decoder toolchain (`decoder-src/`, `dotnet-extract/`) kept for reproducibility.
- **VM disk CRITICAL:** Oracle VM at 47 MB free / 100% used (last reading ~03:25 UTC). The +200 GB expansion is still parked on Mars's Oracle console sign-in.
- **Mirror standing:** nothing was flipped; Mars's L/R ruling + proof sign-off still pending. No evidence went to Mars.
- Lane B2 (retarget batch + Mixamo-rest variant) still running — the only lane left in this program.
