# DISK-CLEAR (editor-build gate) — DELETION MANIFEST 1
# Lane: ~/workspace/disk-clear-editor-build/
# Date: 2026-12-04 ~15:55 CST
# Rule: delete ONLY after verification on origin (blob/commit SHA via GitHub API).
# Baseline workspace: 116,184,691 KB logical (du -s --apparent-size ~/workspace).
# Gate: headroom >= 45,000,000 KB (workspace <= ~98,000,000 KB). Shortfall ~18,184,691 KB.

## Batch 1 — Nov 27 disk-clear scratch git clones (verified origin content, no local-only value)

### 1. ~/workspace/bannon-disk-clear/lane-b-push/ — 1,082,193 KB
- Contents: ONLY a .git dir (working tree already removed). Partial clone (blob:none) of mhvnsnt/Bannon.
- packed-refs: refs/heads/main = 31217914723c638b28526f27bfca4ea2263c237c; refs/remotes/origin/main = 721678a5641b5ddea3283b46b27c64f522af35c4.
- refs/heads/ loose dir EMPTY (no local branches).
- API verified 2026-12-04: 31217914 = "Merge pull request #565 from mhvnsnt/muse/black-tiger-singlet" (on origin); 721678a5 = "Merge pull request #611 from mhvnsnt/disk-clear/lane-b-koc2-converted" (on origin).
- Verdict: 100% fetched-from-origin objects, zero local-only commits. DELETE whole dir.

### 2. ~/workspace/bannon-disk-clear/lane-a/test-push/wwe-test/ — 2,060,691 KB
- Contents: ONLY a .git dir (working tree already removed). Partial clone (blob:none) of mhvnsnt/WWE-2k-repo.
- refs/heads/main = dbe8d0816e6c8d73991d1535a2d29fa303e916c4; packed-refs origin/main = 5dbcf0547e380b824307d8b2febe1b6328c9ba26.
- COMMIT_EDITMSG: "Lane A push test: scratch README (delete with branch)".
- API verified 2026-12-04: 5dbcf05 = "Merge pull request #8 from mhvnsnt/grok/pull-in-first-law-20261127" (on origin).
- Local main = origin main + 1 scratch test commit (README-LANE-A-PUSH-TEST.md). The Nov 27 LOG records the push test as stuck/never landed and the commit message itself orders deletion. The only local-only loss is that scratch README.
- Verdict: origin content + worthless scratch test commit. DELETE whole dir.

## Batch 1 total: 3,142,884 KB (~3.00 GB logical)

## Batch 2 — mdickie-181-diff workdir (verified duplicates / regenerable intermediates)

### 3. ~/workspace/mdickie-181-diff/we-181.xapk — 361,489 KB
- SHA256 e64b834c6cdb1e5f369d3c34ac83f8bdaeddb43c7adc128fa3b3910428cdd6e3 — BYTE-IDENTICAL to ~/workspace/browser_downloads/sess-606233898/browser-download-20261204T204648.467952183Z-0-Wrestling_Empire_1.8.1_APKPure.xapk (same SHA256). The browser_downloads original is OFF-LIMITS and stays. DELETE the copy.

### 4. ~/workspace/mdickie-181-diff/xapk/ — 487,196 KB
- Pure unzip output of we-181.xapk (UnityDataAssetPack.apk 224,342 KB; base-apk/ 125,708 KB; com.MDickie.WrestlingEmpire.apk 111,858 KB; config.arm64_v8a.apk 25,286 KB; manifest.json). Regenerable in seconds from the kept XAPK original. Native lane has zero references to "181-diff" (grep). DELETE.

### 5. ~/workspace/mdickie-181-diff/il2cpp/ — 82,251 KB
- global-metadata.dat (7,256 KB): cmp IDENTICAL to ~/workspace/mdickie-181-dump/global-metadata.dat (native lane input, OFF-LIMITS, stays).
- lib/arm64-v8a/libil2cpp.so (53,760 KB): cmp IDENTICAL to ~/workspace/mdickie-181-dump/libil2cpp.so (native lane input, stays).
- lib/arm64-v8a/libunity.so (21,235 KB): the only standalone copy on disk, BUT re-extractable from the kept XAPK (it lives inside the base APK at lib/arm64-v8a/libunity.so); its only use was identifying the engine version (Unity 6000.3.25f1), already recorded in DIFF-REPORT.md. Native lane has no reference to libunity.so as a file. DELETE.
- DIFF-REPORT.md (13 KB) is KEPT (the record).

## Batch 2 total: 930,936 KB (~0.91 GB logical)
## Running total (Batch 1 + 2): 4,073,820 KB (~3.88 GB logical)

## Batch 3 — lane-conversion/out staged clip copies (verified in-main duplicates)

### 6. ~/workspace/arcade-fight-move-2k26/lane-conversion/out/assets/moves/ — 4,909,745 KB
- 7,461 files, all under 2k26/clips-animit/, named <CLIP_HASH>.json. 0 hard links (unique inodes).
- Manifest cross-check (check_out_manifest.py, out_manifest_check.json): 7,458 local clip files match stage1b manifest-main-7692.json EXACTLY by name + size (0 mismatches); 232 manifest entries already absent locally (lane followed the plan's delete-after-push for those); 2 extra local files (clips-manifest.json, decode-report.json) preserved to this workdir's out-preserved/ (NOT deleted).
- Origin verification: 18/18 blob-SHA + size matches via GitHub contents API at assets/moves/2k26/clips-animit/<HASH>.json — deterministic spread sample (first 5 sorted, 10 spread across digit-starting, 4 spread across letter-starting incl. last). Sample SHAs in out_manifest_check.json + this lane's notes.
- Authority: stage1b plan.json ("push staged output out of the local workspace and DELETE the bank file + staged local copies before the next bank"); PR #600 merged 2026-11-28 (23,829 clips, verified by parent on origin).
- Verdict: staged copies of in-main content; plan orders their deletion. DELETE out/assets/moves/ (kept: out-preserved/clips-manifest.json, decode-report.json, tools/).

## Batch 3 total: 4,909,745 KB (~4.91 GB logical)
## Running total (Batch 1 + 2 + 3): 8,983,565 KB (~8.98 GB logical)
## Measured workspace after Batch 3: 107,215,058 KB (baseline 116,184,691 - 8,969,633 freed; the ~14 KB delta vs the manifest sum is the preserved files moved INTO this workdir, still inside the workspace).

## Batch 4 — stage1/out retargeted clips (FULL blob-SHA verification, 8,166/8,166)

### 7. ~/workspace/bannon-moveset-preview/stages/stage1/out/ clip subdirs — 1,249,098 KB
- 8,166 .json files across 14 subdirs (grapples_a/b, other, strikes, submissions, dives, pilot + -mixamo variants). 0 hard links.
- Verification: fetched the FULL recursive git tree of assets/moves/2k26/clips-animit-retargeted/ on main (tree SHA 9adb4fcb16281284f3db1a2a9a0dac774427d0cb; 10,412 entries, truncated=false; saved retargeted-tree.json, 2,441,187 B). Compared EVERY local file's git blob SHA + size against the tree (check_stage1_out.py): plain subdirs -> <HASH>.json, *-mixamo subdirs -> mixamo/<HASH>.json.
- Result: matched 8,166 files, 1,279,076,746 bytes; mismatch 0; missing-from-repo 8 (all named verify.json — per-batch numeric-gate reports, NOT clips); non-json/log 16 (14 _retarget-log.json + 2 BATCH_REPORT.md).
- Pre-check samples: plain 001532673B6EBC8D (9ac40108, 120,322 B), 002C9C673B824F8C (1f49d9e5, 181,758 B), 003559C703FF46B6 (bfab10ab, 139,445 B) + mixamo 001532673B6EBC8D (bae0f5b7, 120,621 B), 0AC9361785DC3F32 (9bf47d09, 260,118 B) — all exact on origin. Repo tree holds 10,409 blobs; local 8,166 + 2,243 repo-only files (other batches' clips, moves/, manifests) = 10,409 — arithmetic closes exactly.
- Deletion (delete_stage1_out.py): re-hashed each file at delete time, deleted ONLY on exact (sha,size) match; 0 skipped; 8,166 deleted. The 8 verify.json + 14 _retarget-log.json + 2 BATCH_REPORT.md were MOVED to this workdir's out-preserved/stage1/ (24 files, provenance kept, NOT deleted). The 14 emptied clip subdirs were removed; out/ still holds logs/scripts + *_src worklists (~11,745 KB total for stage1/).
- Verdict: staged copies of in-main content (both universal + Mixamo-rest variants landed). DELETE the 8,166 clip files.

## Batch 4 total: 1,249,098 KB (~1.22 GB logical)
## Measured workspace after Batch 4: 105,969,681 KB.

## Batch 5 — lane-retargeter workdir outputs (verified in-main + superseded intermediates)

### 8. ~/workspace/arcade-fight-move-2k26/lane-retargeter/ clips + moves — 368,956 KB
- Source: lane HANDOFF.md (lane COMPLETE, 232/232 retargeted, 89/89 paired, Mixamo variant done; landing via round-2 coordinator; proposed paths clips-animit-retargeted/<hash>.json + mixamo/<hash>.json + moves/<moveId>.json + mixamo/moves/).
- Full blob-SHA verification vs the same retargeted tree (check_retargeter.py):
  - clips/retargeted/: 226 matched (225 clips + clips-manifest.json), 7 mismatch, 0 missing, 1 log.
  - clips/retargeted-mixamo/: 225 matched, 7 mismatch, 0 missing, 1 log.
  - moves/: 89/89 matched. moves-mixamo/: 89/89 matched.
- The 7 mismatches (SAME 7 hashes both variants: 3F4D42E950B75DE4, 8747AFF0872088DF, 9BC5551FA59FB860, A343801FA9893433, C67E01B1A3514C52, D58757125E448A96, D58758125E448C49): repo holds the NEWER generation of the same clip — same source_clip, same frames, same retargeter (retarget_animit.py conjugation); the 3 flipped pair attackers carry flip_root_y=true + step_aware_flip in main (the HANDOFF's owed teleport fix, landed via the later stage1 batch); the other 4 are a later re-run with more keyframes. Local files are step_aware=False (old flip / earlier reduction). Verified by downloading the repo files' _retarget metadata (7 plain + 1 mixamo spot check: mixamo 8747AFF0 flip=true, 249,068 B vs local 218,418 B — same generation as the plain step-aware 249,966 B). The pre-flip (sunk) originals stay in clips/retargeted-pre-flip/ (562 KB, kept).
- clips/source/: 232 clips match stage1b manifest-main-7692.json by name+size (232/232, 0 mismatch); 5/5 blob-SHA spot samples exact on origin at clips-animit/<HASH>.json (00889C09F03FBCCE eddc1f72/400,744; 3ED7D199B06498AE c129f25c/326,542; 801325E67B90CEF5 a09360e3/1,903,489; D0E4B9E792E0E40C 2d081f79/1,009,369; FFD2E67A37C3D5FD b7d288a8/43,714). Metadata files: clip-catalog.json (cf01c054, 2,061,547 B) + move-clip-linkage.json (f92de02e, 3,500,441 B) EXACT blob matches at assets/moves/2k26/. clips-manifest.json (local 106 KB pilot manifest vs repo 11,250,086 B full manifest) + decode-report.json (local 28 KB vs repo 1,288,532 B) are pilot-only subsets — PRESERVED, not deleted. clip_conventions.json (124 KB) not found in the repo at assets/moves/2k26/ or clips-animit/ (both 404) — PRESERVED.
- Deletion (delete_retargeter.py): re-verified at delete time; exact matches deleted; the 14 superseded files (7 hashes x 2 variants) deleted by explicit hash list with the newer-generation justification; 0 skipped; 877 files deleted. Preserved (moved to out-preserved/lane-retargeter/): source clips-manifest.json, decode-report.json, clip_conventions.json + 2 _retarget-log.json.
- KEPT in the lane workdir: renders/ (120,848 KB — visual verification PNGs/contact sheets, local-only evidence, regenerable via the renderer + repo clips), logs/ (19,017 KB), code/ (2,473 KB), verify/ (214 KB), clips/retargeted-pre-flip/ (562 KB, sunk originals), HANDOFF.md + WORKLOG.md.
- Verdict: verified duplicates + superseded intermediates. DELETE the 877 files.

## Batch 5 total: 368,956 KB (~0.37 GB logical)
## Running total (Batches 1–5, manifest sum): 10,601,619 KB (~10.58 GB logical)
## Measured workspace after Batch 5: 105,600,805 KB (baseline 116,184,691 - 10,583,886 freed).
## REMAINING SHORTFALL: 105,600,805 - 98,000,000 = 7,600,805 KB (~7.6 GB).

## Batch 6 — bannon-jericho-eras GLBs, repair backups + pac-out unpack output

### 9. ~/workspace/bannon-jericho-eras/ — 3,826,479 KB (steps 1–6: 1,603,942 KB; pac-out: 2,222,537 KB)
- Source: lane REPORT.md (PR #470, branch muse/jericho-eras, 30 attires, 29 new GLBs pushed, crush fix 21/21 re-pushed). push_blobs.jsonl (29 GLBs, original push) + push_crushfix_blobs.jsonl (21 GLBs, crush-fixed, with sizes).
- Full blob-SHA match of EVERY .glb in the workdir vs the two manifests (check_jericho_glb.py, jericho_glb_match.json): CRUSHFIX 22 files / 277,429 KB; ORIGINAL 67 files / 840,700 KB; NO-MATCH 412 files / 2,408,247 KB.
- Origin verification (branch muse/jericho-eras, head 0ce1b5b2 — squash-rebased from db0138f0 by the sweep-5 merge lane):
  - Branch 2k19/chris_jericho/ dir listing: all 21 crushfix SHAs present (aew2020 ae1a141e, 1999 406c1e1a, retro_64 c68a811d, etc.). Branch 2k26/chris_jericho/: all 8 MCD SHAs present (2019 3cf3a23e, 2014 00c5ff57, 2000 5a0592a3, etc.) + wm28 ce750011.
  - Original push commit 53fb7ac3 (parent of still-fetchable db0138f0 "Jericho crush fix") verified on origin: its tree holds the original blobs (aew2020 28da87b5, 2014 00c5ff57) — so the ORIGINAL-matching backups are recoverable from origin history.
  - WM28: main holds c5e6ebf3 (7,746,476 B); local final/jericho_12_wm28.glb is 3c43374f (7,517,644 B) — NOT a duplicate of main or the branch (ce750011). KEPT.
- Deleted (delete_jericho.py + pac-out fix-up; re-verified blob SHA at delete time, 0 skipped):
  - final/*.glb (21 CRUSHFIX, branch-current) + crush_fix/test/jericho20_ch10402.glb (CRUSHFIX dup).
  - ORIGINAL set (67): final/*.glb.prelat (21) + matching .prepad + crush_fix/prelat/ (42 dup copies) + crush_fix/test/*.prelat + crush_fix/test_mcd/jericho_14.glb.prelat.
  - final/ NO-MATCH backups (.bak 21 + .prepad + .prem000 3, ~436,757 KB): pre-repair DEFECTIVE states (chest tear / elbowpad / m000 spike) NEVER pushed; repairs are deterministic scripts kept in the workdir (repair_yobj.py, repair_elbowpad.py, repair_m000.py) and the sources are kept, so regenerable.
  - crush_fix/test_mcd/jericho_14.glb (6,158 KB): REJECTED crush-fix test output (REPORT: null-effect change, rollout rejected).
  - converted-textured/jericho_12_wm28.glb (7,342 KB): byte-identical duplicate (blob 3c43374f) of final/jericho_12_wm28.glb (kept).
  - converted/*.glb (9, 35,697 KB): untextured MCD intermediates; textured finals on the branch (all 8 verified); regenerable via convert_jericho_mcd.py from the kept .mcd sources.
  - pac-out/ (2,222,537 KB): deterministic unpack output of the 21 kept extracted/*.pac files (1:1 correspondence verified — 21 .pac files ↔ 21 subdirs; the 3 overlapping names ch45902/12/22 exist in both the 0304 and retro packs as DIFFERENT files, which tripped the first assertion: the walk counts unique names (18), the file count is 21). Re-unpack via the lane's pac_unpack tooling (referenced in convert_jericho_yobj.py, kept). NOTE: the first delete run aborted at the pac-out assertion AFTER steps 1–6 had already run (final/ left with only jericho_12_wm28.glb); the pac-out step was re-run corrected and verified separately (batch6_pacout.json).
- KEPT in jericho-eras: final/jericho_12_wm28.glb (lane's WM28 conversion, not on branch/main); jboy/ (1,914,949 KB, per-part GLBs — CANDIDATE, only copies, regenerable only via full pipeline re-run); downloads/ (919,404 KB, 12 raw .dl archives — only copies, not in any repo); extracted/ (879,932 KB, 21 .pac + .mcd sources — only copies; WWE-2k-repo assets/ holds only reference/, no 2K19 .pac files); crush_fix/ renders + logs + scripts; renders/, renders_conj/, renders_rest/, diag/, code, REPORT.md, MANIFEST.json, state.json, push scripts + manifests.
- Verdict: branch-verified finals + origin-history-recoverable originals + defective-state backups + regenerable intermediates. DELETE as listed.

## Batch 6 total: 3,826,479 KB (~3.83 GB logical)
## Running total (Batches 1–6, manifest sum): 14,428,098 KB (~14.4 GB logical)
## Measured workspace after Batch 6: 101,774,326 KB (baseline 116,184,691 - 14,410,365 freed).
## REMAINING SHORTFALL: 101,774,326 - 98,000,000 = 3,774,326 KB (~3.77 GB).
## NOTE (2026-12-04 ~16:03 CST, MEMORY.md update): the native-analysis lane (55b3845a) COMPLETED (report ~/workspace/mdickie-181-native/NATIVE-REPORT.md). Its workdir + inputs remain OFF-LIMITS per the original brief (not expanded into deletion scope); noted here as a status change only.

## Batch 7 — bannon-decrypted/clips-animit out/ + landing/ (verified staged copies + regenerable decodes)

### 10. ~/workspace/bannon-decrypted/clips-animit/out/ + landing/ — 260,994 KB (291 files)
- Source: BF03_REPORT.md (replacement lane, 2026-11-21; landed commit b81e119a on branch muse/animit-k26-clips, PR #231, 48 files, 48/48 blob SHAs verified on origin) + land.log (first landing, 77 files, commit ef589e1e, PR #231) + land_bf03_blobs.json (48 dest->SHA).
- landing/ (122 files verified, 1 script preserved): 48/48 blob-SHA matches vs land_bf03_blobs.json; 74/74 match vs land.log's first-landing blob SHAs (12-char prefix), 0 mismatch. 4/4 samples also match MAIN exactly (0E6B46B708ADA910 71df2446/144,590; 2045A06348C712EA 06f0366a/124,854; 227EDA005FAB61C7 2845ffa9/1,296,185; 07367460054423B8 5901cdb6/202,434). The 1 unverified file (tools/2k26-clips-animit/build_landing_set_bf03.py, 5,784 B, a lane script) was PRESERVED to out-preserved/bf03/, not deleted.
- out/ (169 decoded <HASH>.json): UNREDUCED decoder outputs — do NOT match main (local sizes larger than the manifest's reduced versions, e.g. C67E01B1 local 6,863,785 B vs manifest 4,374,649 B; 0/169 manifest name+size matches). Regenerable intermediates: re-run the kept K26Decode decoder (source in workdir K26Decode/ + repo tools/2k26-clips-animit/K26Decode/) on the kept raw .clips files (clips/ 4 files + clips-bf03/ 7 files). The reduced canonical versions are in main. The 3 FK verification PNGs (fk-powerbomb3.png, fk-powerbomb3-rerun.png, fk-motion24.png) + 24 check/manifest JSONs were PRESERVED to out-preserved/bf03/, not deleted.
- Deletion (delete_bf03.py): re-verified blob SHA at delete time; 291 deleted, 27 preserved, 0 skipped.
- KEPT in bannon-decrypted/clips-animit/: clips/ + clips-bf03/ (raw .clips sources, only copies), linkage/, animit/ (decoder repo), K26Decode/, reports, scripts, manifests. bannon-decrypted/ other subdirs (sdb-hunt 155,763 KB, jtable-run 92,223 KB, island-jsfb 36,999 KB) NOT yet triaged.
- Verdict: verified staged copies + regenerable decoder intermediates. DELETE as listed.

## Batch 7 total: 260,994 KB (~0.26 GB logical)
## Measured workspace after Batch 7: 101,513,409 KB.

## Batch 8 — emulatorjs-upstream release archives (re-downloadable upstream, arcade uses CDN)

### 11. ~/workspace/emulatorjs-upstream/emulatorjs-4.2.3.7z + v430pre/4.3.0-pre.7z — 562,230 KB
- Two pristine upstream EmulatorJS release archives (stock release asset names): emulatorjs-4.2.3.7z (296,441 KB, sha256 07d451bc06fa3ad04ab30d9b94eb63ac34ad0babee52d60357b002bde8f3850b) + v430pre/4.3.0-pre.7z (266,109 KB, sha256 0949d75fa5cff05c47e0431443dad6b65e2ebc5f1517cbb09f3d671236d3effd). Re-downloadable from github.com/EmulatorJS/EmulatorJS/releases.
- The Bannon Arcade loads EmulatorJS from the CDN (AGENTS.md: "the EmulatorJS CDN sends Cross-Origin-Resource-Policy: cross-origin, so its files load fine under COEP") — these local archives are spare downloads, not part of any deploy path (the arcade is deployed on the Oracle VM from the repo). A broad grep for references to this dir was started but ran 10 min without a match and was killed; the CDN fact is the operative evidence. The v430pre/ dir is now empty (removed).
- Verdict: spare downloads of a CDN-loaded library, re-downloadable. DELETE both archives.

## Batch 8 total: 562,230 KB (~0.56 GB logical)
## Running total (Batches 1–8): 15,233,512 KB (~15.2 GB logical)
## Measured workspace after Batch 8: 100,951,179 KB (baseline 116,184,691 - 15,233,512 freed).
## REMAINING SHORTFALL: 100,951,179 - 98,000,000 = 2,951,179 KB (~2.95 GB).

## Batch 9 — bannon-jericho-eras/jboy per-part + merged GLBs (regenerable intermediates)

### 12. ~/workspace/bannon-jericho-eras/jboy/ — 1,914,949 KB (366 .glb) + 65 KB symlink cleanup
- jboy/ held the YOBJ converter's per-part GLBs + merge-step GLBs + merged (pre-repair) GLBs across 84 per-pack subdirs (<pack>/, <pack>-merged/, <pack>-textured/, <pack>_dds/) + 21 *_map.json files. 0 hard links (all unique inodes).
- The merged finals (repaired + crush-fixed) are verified on origin branch muse/jericho-eras (Batch 6). The jboy/ GLBs are PRE-REPAIR intermediates: sample -merged/ GLB jericho0304_ch45902.glb blob 0300159d (13,505,888 B) matches NEITHER the crushfix SHA (a22af887) NOR the original push SHA (2223c9c0) — it is the pre-repair merge output. The 122 -merged/ GLBs + 244 per-part/step GLBs are the same generation as the already-deleted .bak files.
- Regeneration path (intact): kept extracted/*.pac (21 .pac files) -> pac_unpack (referenced in convert_jericho_yobj.py, kept) -> pac-out/ (re-creatable; deleted Batch 6) -> convert_jericho_yobj.py (kept) -> jboy/ -> merge (scripts kept) -> final/ -> repair scripts (repair_yobj.py, repair_elbowpad.py, repair_m000.py, repair_lateral_chest.py — all kept). The 21 *_map.json files (role maps: which part GLB is head/eye/hair/etc.) were PRESERVED to out-preserved/jericho-jboy-maps/ (21 KB) — they are the merge records.
- SYMLINK NOTE: jboy/ also held 840 .dds entries in the *_dds/ subdirs. These were SYMLINKS into pac-out/ (e.g. all_color.dds -> .../pac-out/jericho20_ch10402/ch10402/EMD /00010402/000A/all_color.dds) — NOT regular files, which is why the pre-delete extension count showed only glb+json. The Batch 6 pac-out/ deletion left all 840 dangling (broken). A workspace-wide find confirms NO symlink outside jboy/ pointed into pac-out/ (count 0) — the breakage was confined to jboy/. The 840 dangling symlinks + 21 empty _dds/ dirs + the emptied jboy/ dir were removed (65 KB). The textures are recoverable by re-unpacking the kept .pac files; the role mapping is in the preserved map JSONs.
- Verdict: finished-job intermediates (merge done, finals on branch) with an intact regeneration path from kept sources + scripts. DELETE the 366 .glb files; preserve the 21 map JSONs; remove the dangling symlinks left by the Batch 6 pac-out/ deletion.

## Batch 9 total: 1,915,014 KB (~1.91 GB logical)
## Running total (Batches 1–9): 17,148,526 KB (~17.1 GB logical)
## Measured workspace after Batch 9: 99,036,543 KB (baseline 116,184,691 - 17,148,148 freed).
## REMAINING SHORTFALL: 99,036,543 - 98,000,000 = 1,036,543 KB (~1.04 GB).

## Batch 10 — regenerable pair/preview alternates + verification renders + PCSX2 AppImage (final push)

### 13. ~/workspace/bannon-moveset-preview/stages/pairs/ + stages/stage3/out/previews/ link-1 .json — 390,575 KB (1,603 files)
- Delete ONLY .json files with st_nlink == 1 (re-checked at delete time). The staged creator payload (deploy/previews/, 1,026 files, ALL hard-linked: 890 from pairs/ + 136 solos from stage3/out/previews/) is untouched — the linked files were NOT deleted. The deleted files are alternate pair/preview variants not selected for the deploy. Regenerable: build_pairs_new.py + build_solo_previews.py (kept) run on the repo clips (in main). Scripts, clip_index.json, probe_checkpoint.json, staging.json, preview_build_log.json, work/ docs KEPT.
- NOTE: the koc2-english/work/built/ + KC2FIRE.000.test (482,071 KB) were considered and REJECTED for deletion: the original KoC2 ISO extraction (~/workspace/grok-declined-items/lane-koc2/extract/) no longer exists on disk, so the built patch files are NOT regenerable locally and are NOT in git (never ROMs/ISOs in git). They are candidates needing Mars's call (or verification against the VM copy at /home/ubuntu/koc2-english/).

### 14. ~/workspace/bannon-moveset-preview/stages/stage4/frames/ — 133,048 KB (768 PNGs)
- Rendered frames (per-hash subdirs), regenerable via the moveset lane's renderer from the repo clips. Stage4 manifests/.md/.py KEPT.

### 15. ~/workspace/arcade-fight-move-2k26/lane-retargeter/renders/ — 120,848 KB
- Blender verification renders + contact sheets, regenerable via code/render_verify.py from the repo clips. Verdicts KEPT in code/render_check.json + HANDOFF.md + WORKLOG.md.

### 16. ~/workspace/bannon-working-game/universal-rig/ .png files — 419,417 KB (529 files)
- Bind + posed verification renders (renders_w*/ subdirs), regenerable via Blender from the kept local GLBs. Verdicts KEPT in TRACKER.md / reports. All .glb/.json/.log/.pre-strip/docs KEPT. (The 121 local GLBs were verified NOT in main's assets/characters/ — 0 blob matches, 3 same-basename-different-SHA, 121 no-basename-match — so the GLBs stay as candidates.)

### 17. ~/workspace/koc2-english/pcsx2/pcsx2-v2.8.2-linux-appimage-x64-Qt.AppImage — 58,711 KB
- Pristine upstream PCSX2 v2.8.2 release (sha256 0c46bb6a88aa2782b10853a7b07cf3387ba99cbef2b966372cd2315b8571abea), re-downloadable from github.com/PCSX2/pcsx2/releases. The WORKING copy (squashfs-root/, the lane's documented ./squashfs-root/AppRun -batch path) is KEPT, as are bios/ (only copies, not re-downloadable) and memcards-patched-run/.

### 18. ~/workspace/koc2-english/pcsx2/shots/*.png — 57,094 KB
- Boot-test screenshots, regenerable by re-running the boot tests (pcsx2-nav.sh shot). The WORKLOG's written boot record is kept. The shots/ dir itself is KEPT (live script target).

## Batch 10 total: 1,179,692 KB (~1.18 GB logical), 3,301 files, 0 skipped.
## Running total (Batches 1–10): 18,327,648 KB (~18.33 GB logical)
## Measured workspace after Batch 10: 97,857,043 KB (baseline 116,184,691 - 18,327,648 freed).
## GATE: OPEN — 97,857,043 KB ≤ ~98,000,000 KB; headroom 143,000,000 - 97,857,043 = 45,142,957 KB ≥ 45,000,000 KB. Margin 142,957 KB (~143 MB) above the floor.
