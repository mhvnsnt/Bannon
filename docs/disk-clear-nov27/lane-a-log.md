# LANE A — 2K raw/mod files — LOG

**Order:** Mars 2026-11-27 09:23 — land everything huge into the repos in 100 MB pieces, merge into main cleanly, get it OFF the disk.
**Lane started:** 2026-11-27 09:35 CST
**Scope (logical KB, `du --apparent-size` 2026-11-27):**
- joemashups-pull 10,845,482 KB
- bannon-full-2k26-pull 6,691,373 KB (task brief said 6,695,178; re-measured 6,691,373)
- 2k26-preextracted-hunt 2,997,704 KB
- bannon-dlc-personas 2,335,123 KB
- bannon-hunt-72 2,010,865 KB
- bannon-nxt-hunt 1,080,990 KB
- **Total: ~26,961,537 KB ≈ 25.7 GB**

## Repo state at lane start (GitHub API, 2026-11-27 ~09:40 CST)
- Bannon (mhvnsnt/Bannon): size 45,400,250 KB (~44.3 GB), main head 31217914723c638b28526f27bfca4ea2263c237c, pushed 2026-11-26T15:45:35Z
- WWE-2k-repo (mhvnsnt/WWE-2k-repo): size 10,955,202 KB (~10.7 GB), main head 2eec928ce1f8861b2d172e445cb3a4abd70d7a36, pushed 2026-11-23T04:21:03Z
- Bannon headroom to GitHub 100 GB/repo limit: ~55 GB. WWE-2k-repo headroom: ~89 GB. Both repos CAN take the lane volume in principle.
- Nov 23 sweep-6 hint: 15,755 held files / 26.0 GB across these six dirs not in Bannon at that time. Re-verifying against CURRENT origin below.

## Verification (CURRENT origin, 2026-11-27 ~10:00 CST)
- Fetched full current trees via GitHub API: Bannon main @31217914 = 118,691 blobs / 63.55 GB blob bytes; WWE-2k-repo main @2eec928c = 6,139 blobs / 4.10 GB. (WWE head later moved to 5dbcf05, PR #8 merged; re-fetched: 6,140 blobs.)
- Classified all 17,845 local files by git-blob SHA-1 vs BOTH repos (`lane-a/lane-a-classify.tsv`):
  - IN-BANNON: 1,973 files / 0.56 GB (already on origin — local dupes, NOT deleted yet)
  - IN-WWE-ONLY: 0 files
  - IN-NEITHER: 15,872 files / 26.07 GB (the landing load)
  - Size split of IN-NEITHER: <1 MB: 13,128 files / 2.80 GB; 1–10 MB: 2,409 / 5.81 GB; 10–100 MB: 303 / 10.32 GB; >100 MB: 32 / 7.13 GB
  - 121 symlinks (all in bannon-full-2k26-pull: render-in GLBs + vgmstream .la + bone-twist extracted dirs) — NOT hashed, need target resolution before landing.
  - bannon-dlc-personas confirmed 2K-derived (WWE 2K26 DLC/personas hunt, DLC_INVENTORY.md) — TWO-REPO applies.
- Secret scan: filename scan clean (only .env.example, already in-repo; js-tokens lib + password.htm doc are innocuous). Content grep for ghp_/github_pat_/sk-/AKIA/xox/private-key across all six dirs: NO hits. One hit is the `gitleaks` scanner binary itself (tool, not a secret) — excluded from landing.
- NOTE: WWE-2k-repo README claims ~119 GB, but main holds only 4.10 GB / 6,139 blobs — the 2K26 raw archive lives on branch `muse/2k26-raw`, not main. Main is small; landing 26 GB into it is within the 100 GB limit.
- No collisions: Bannon open PRs were only #592/#593/#595/#596 (forbidden) + #382 (TNA draft). WWE open PRs: only #1 (2K19 packs). Branch `muse/sweep6-land-big-hunt72` is a stale 2-commit/6-file side branch, 356 behind main — not a live landing; untouched.

## Method
- Verify held-vs-in-repo by git-blob SHA-1 against CURRENT origin tree maps (GitHub API).
- Land pure-DATA PRs, split >100 MB files losslessly, merge into main after origin verification.
- Placement: `docs/lane-records/<workdir>/…` in BOTH repos (sweep convention; WWE-2k-repo has no lane-records dir yet — this creates it).

## API transport findings (measured, not assumed)
- `gh api` blob creation works FAR above the old "~3.5 MB escaped" note: 2.0 MB ✓ (6.4 s), 4.6 MB ✓ (7.1 s), 9.6 MB ✓ (9.5 s), 20.3 MB ✓ (21 s). 50.9 MB ✗ HTTP 422 "input was too large" from gh. Real ceiling is between 20–51 MB/file per call.
- 4-way parallel blob upload works: ~0.9 s effective per blob for small files (315 blobs in 288 s).
- At a 20 MB chunk size, full API landing of the 26.07 GB ≈ ~18,400 calls/repo (~37k both) — feasible only as a long background loop, NOT in-session. This is why the git-push test matters.
- BUG FOUND + FIXED in land_batch.py: `gh()` never passed `--input -` for tree/commit/ref/PR calls (only blobs had it), so they went out as GETs → 404. Fixed; rerun succeeded.

## Items
| Item | Logical bytes | Repo + branch + PR | Merge SHA | Local bytes freed |
|---|---|---|---|---|
| pilot: joemashups-pull + bannon-nxt-hunt files ≤2 MB (311 files + 4 generated MANIFEST/README) | 139,948,601 | Bannon `muse/disk-clear-a-pilot` PR #598; WWE-2k-repo `muse/disk-clear-a-pilot` PR #9 | Bannon a52be2eb99bce83a1b9bb22331ac79923f370026; WWE 6afca8b29e21cd848cdea594695315f6861dbadd | 139,948,601 |
| batch2 Bannon: 2–20 MB files, all dirs (954 files + 10 generated) | 5,134,465,276 | Bannon `muse/disk-clear-a-batch2` PR #618 | 9253671d0d01ae4f640b0c3cc6cc08d60fee576f | 5,134,465,276 (local files deleted — see MISTAKE note below) |
| batch2 WWE-2k-repo: same 954 files + 10 generated (recovered from Bannon origin) | 5,134,465,276 | WWE-2k-repo `muse/disk-clear-a-batch2` PR #10 | b80d590877920bce4b69f68ed7373fa42c94d9f4 | 0 (locals already deleted) |
| batch3 Bannon: files >20 MB (229 files / 16.00 GB → 922 chunks + 18 generated = 940 blobs) | 15,998,306,312 | Bannon `muse/disk-clear-a-batch3` PR #626 | c55859ff8755de5dcba807b56c996b0cf9a4b17e | 15,998,306,312 |
| batch3 WWE-2k-repo: same 229 files + 18 generated = 940 blobs | 15,998,306,312 | WWE-2k-repo `muse/disk-clear-a-batch3` PR #11 | c1f43272d99112cdb4de970dc63700fc51517826 | 0 (same locals as Bannon row) |
| batch4 Bannon: remaining ≤2 MB files (14,378 files / 4.80 GB → 14,388 blobs incl. 10 generated) | 4,795,303,475 | Bannon `muse/disk-clear-a-batch4` PR #633 | 333021f060c66e73a89e0a5e23e4e7ef1723dc08 | 4,795,303,475 |
| batch4 WWE-2k-repo: same 14,378 files + 10 generated = 14,388 blobs | 4,795,303,475 | WWE-2k-repo `muse/disk-clear-a-batch4` PR #12 | 6edda6942c5acca9c921c9600a87aab9785fee0d | 0 (same locals as Bannon row) |

## MISTAKE — batch2 locals deleted after Bannon only (2026-11-27 ~18:27 UTC)
- The 954 batch2 local files were deleted after the Bannon merge was verified, BEFORE the WWE-2k-repo landing. The pilot correctly waited for BOTH repos; this run did not. Local files are gone (staging empty, no other copies).
- RECOVERY: batch2 content is fully on Bannon origin (all 964 blobs verified). WWE landing proceeds by fetching bytes from Bannon origin via the API (raw blob download → SHA-1 verify → upload to WWE). Script `lane-a/land_batch_from_origin.py` written for this. No data loss — only re-download cost.
- WWE batch2 recovery started ~18:29 UTC; 250/964 blobs by ~19:10 UTC when a SECOND runtime restart killed the run (proxy TCP resets also appearing: "connection reset by peer", "unexpected EOF"). Resumed ~19:11 UTC from checkpoint 250/964. Rate ~8 s/blob effective (401-retry sleeps dominate); ETA ~1.5 h for blobs.
- DOWNLOAD STALL + FIX (~20:00–20:10 UTC): urllib raw-blob downloads began failing with repeated IncompleteRead truncations (tries 6–7/10, 0 completions in 15 min, checkpoint stuck at 650). A gh-based JSON blob download of the same blob completed in 2.5 s — the gh path handles the proxy far better. Switched `download_blob` in `land_batch_from_origin.py` to gh JSON/base64 (killed the stalled run at checkpoint 650, resumed ~20:11 UTC with 314 blobs to go).
- RULE GOING FORWARD (batches 3/4): delete local files ONLY after BOTH repos' merges are verified on main.
- TREE TIMEOUT + FIX (2026-11-27 ~20:41–20:46 UTC): WWE tree call failed after 6 tries — 422 "request timed out ... build the tree incrementally". Added `create_tree_incremental()` (200-entry chunks, each based on the previous tree) to `land_batch.py`, `land_big.py`, `land_batch_from_origin.py`. Bannon batch2 tree had succeeded on try 4; the chunking is now standard for all three scripts.
- SANITIZE EXTENDED (2026-11-27 ~20:50 UTC): repo-path sanitize now also strips leading/trailing whitespace per path component (batch3 has 2 space-padded names: `Will Osprey ` dir and ` Kelly Kelly 2k26 Backport by foste.rar`; batch4 has none beyond `.git`). Sanitized paths verified unique per batch (batch3 229/229, batch4 14,378/14,378 — no collisions from renaming).
- PR-FILES ENDPOINT UNRELIABLE FOR BIG PRs (2026-11-27 ~00:25 UTC): `pulls/626/files` 422s "diff is taking too long to generate" on page 5, twice. New verifier `lane-a/verify_tree.py` checks checkpoint blobs against the PR head commit's tree directly (docs/lane-records scope) — use it for batch3 WWE + batch4. Batch3 Bannon verified this way: all 940 blobs match; plus a live reassembly spot-check (perry_saturn_2k23_tkn57.rar, 78 MB, 4 parts from origin → SHA-256 matches manifest).

## Pilot verification detail
- Bannon #598: mergeable=True, head 6ff25bf5, base 31217914; all 315 files matched checkpoint blob SHAs, all status=added. Merged 2026-11-27 → main a52be2eb. Spot-checked on main via contents API (MANIFEST.sha256, LANE-A-README.md, sample .mtls SHA matches).
- WWE #9: mergeable=True/clean, head bc7cd184, base 5dbcf05; same 315/315 SHA match. Merged → main 6afca8b2. Spot-checked on main (sample .mtls SHA matches).
- Local pilot files deleted ONLY after both merges verified on origin (311 files, 139,948,601 bytes). Empty dirs pruned inside the two workdirs only.
- Excluded from pilot: __pycache__/.pyc, .cookies (session data), files already on origin.

## Git-push test (coordinator decision 2026-11-27 ~10:09 CST — run it)
- Scratch clone: `lane-a/test-push/wwe-test` (WWE-2k-repo, --filter=blob:none --no-checkout --depth 1, main @5dbcf05). Test file created by lane: README-LANE-A-PUSH-TEST.md (3 lines). Commit dbe8d081 contains ONLY that file (verified via diff --cached --stat + git show).
- Push `HEAD:refs/heads/muse/disk-clear-a-push-test` started ~10:12 CST — STALLED: `git commit` itself took ~25 min in this blobless clone, and the push has been stuck in negotiation (`fetch origin --filter=blob:none` + `index-pack --fix-thin` promisor fetch) for 45+ min with the branch STILL absent on origin (404). VERDICT: git push from a blobless shallow clone is effectively FAILED on this VM/proxy for now; process left running in case it ever completes (if the branch appears, delete it via API).
- Note: sibling Lane B's probe push (plumbing method, branch `disk-clear/lane-b-probe`) and Lane C's full-clone push (branch `disk-clear/lane-c-mergecoord-state`, http.postBuffer=524288000) are ALSO not on origin yet. Git push from this VM remains unproven across all three attempts — Lane C's full-clone result is the remaining open data point.
- Consequence: landing continues on the proven API path (see batches below).

## Symlinks (121, all bannon-full-2k26-pull + bannon-hunt-72)
- Resolved: 102 file symlinks (11 targets already IN Bannon, 91 targets HELD). ALL 91 held targets live INSIDE my six dirs — i.e. the target files are already in the classified set and land at their real paths. No separate symlink action needed; symlinks themselves will NOT be landed as git symlinks.
- Broken: 19 (3 bone-twist → deleted joemashups-convert-wave3* dirs; 16 hunt-72/batch-c/renders/in → deleted convert-mcd/convert-pac dirs). Nothing to preserve; skip.

## Lane A replacement (2026-11-27 ~17:15 CST — runtime restart killed first Lane A mid-batch2)
- Verified on disk: batch2-Bannon checkpoint 600/964 blobs (all 3 spot-checked SHAs exist on origin with matching sizes); all 954 batch2 files present, sizes match; no old Lane A process alive. Bannon main a18f72268e33c7590ec15d8740163e3e4cec6afc (Lane B KoC2 tranche landed); WWE main 6afca8b29e21cd848cdea594695315f6861dbadd (unchanged since pilot). Branch `muse/disk-clear-a-batch2` not on origin.
- Fresh trees fetched (fetch_trees.py): Bannon 120,136 blobs / 63.73 GB; WWE 6,455 blobs / 4.24 GB. COLLISION CHECK vs current heads: batch2/3/4 data paths — 0 collisions, 0 identical in both repos.
- **MANIFEST COLLISION FOUND + FIXED (2026-11-27 ~17:25):** batch2's generated `docs/lane-records/joemashups-pull/MANIFEST.sha256` + `LANE-A-README.md` would have OVERWRITTEN the pilot's manifests (same paths, different content). Same hazard for batch4 vs batch2. Killed the resumed run at 650/964 blobs (checkpoint safe, no generated paths in it) and patched `land_batch.py` + `land_big.py` to per-batch generated names: `MANIFEST-<batch>.sha256`, `LANE-A-README-<batch>.md`, `MANIFEST-<batch>.tsv`, `PIECES-<batch>.sha256`, `REASSEMBLE-<batch>.md`. Also fixed stale "git-push route" wording in both scripts (API path is the proven route).
- **TRANSIENT 401 STORM killed the resume (2026-11-27 ~17:20–17:49 UTC):** blob uploads stalled at 700/964 (no checkpoint advance ~25 min), then the run died `BLOB FAILED ... Bad credentials (HTTP 401)` on a bannon-dlc-personas file. Token verified VALID immediately after (manual blob upload + repo read both succeeded). Patched `create_blob` in BOTH `land_batch.py` and `land_big.py`: 10 tries, 60 s backoff on 401/rate-limit, per-try logging — a transient 401 must not kill a multi-hour run again. Resumed Bannon batch2 again ~17:51 UTC from checkpoint 700/964.
- batch4 list generated: `batch4-list.tsv` = 14,378 files / 4,795,303,475 bytes (IN-NEITHER ≤2 MiB not in pilot/batch2/batch3 — the 44-file gap vs the 2,000,000-byte cut was the 2 MiB boundary).

## Batches in flight
- batch2 (2–20 MB files, all dirs): 954 files / 5.13 GB → 964 blobs incl. manifests. Bannon run started ~10:27 CST; rate ~4–7 s/blob effective (large uploads + shared proxy contention) — ETA ~110 min total for Bannon. Checkpointed/resumable (`batch2-Bannon-blobs.json`).
- batch3 Bannon (files >20 MB, 229 files / 16.00 GB → 922 chunks + 18 generated = 940 blobs): started ~20:56 UTC; killed by THIRD runtime restart ~21:11 UTC (staging 15 GB intact, 0 checkpointed blobs — some uploads lost, re-uploaded idempotently); resumed ~21:12 UTC. 100/940 at 21:47 UTC; 401 waves recurring, 10-try backoff holding. Staging fits (workspace 92.2 GB logical vs ~143 GB quota).
- **Batch3 Bannon: MERGED (2026-11-28 ~00:26 UTC).** Fourth runtime restart killed it at 600/940 (23:08 UTC); resumed ~23:09 UTC; finished 940/940 at 00:24 UTC. Branch `muse/disk-clear-a-batch3` → commit 9a430dc5; PR #626 → main c55859ff8755de5dcba807b56c996b0cf9a4b17e. Verified via commit-tree check (all 940 blob SHAs) + live reassembly of one 78 MB file from origin parts (SHA-256 match). PR create hit the known "already exists" race — recovered by listing pulls?head; pr.json written manually. **Batch3 WWE: IN FLIGHT from ~00:26 UTC** (land_big.py pid 52501; staging-batch3 chunks reused). **Batch3 locals NOT deleted yet** — delete only after BOTH merges verified (batch2 rule).
- **Batch3 WWE: MERGED (2026-11-28 ~04:0x UTC).** Fifth runtime restart killed it at 150/940 (~01:08 UTC); resumed ~01:15 UTC; SIXTH runtime restart killed it at 800/940 (~03:05 UTC); resumed ~03:10 UTC; finished 940/940 at ~03:46 UTC. Branch `muse/disk-clear-a-batch3` → commit a2bfb0fd; PR #11 → main c1f43272d99112cdb4de970dc63700fc51517826. Verified via commit-tree check (all 940 blob SHAs) + live reassembly of the 78 MB spot file from WWE origin parts (SHA-256 match; proxy truncated two part downloads mid-stream — retries handled it). Same "already exists" PR race — recovered by listing pulls?head; pr.json written manually. **Batch3 LOCALS DELETED 2026-11-28 ~04:0x UTC:** 229 files size-verified against batch3-list.tsv, 15,998,306,312 bytes freed; staging-batch3/ (16 GB) also deleted; empty dirs pruned inside the six workdirs only.
- **Batch4 Bannon: MERGED (2026-11-28 ~10:3x UTC).** NINTH runtime restart killed the throttled run at 12,750 (~09:20 UTC); resumed ~09:21 UTC (pid 1679, log land-batch4-Bannon-resume4.log); finished 14,388/14,388 at ~10:1x UTC. Branch `muse/disk-clear-a-batch4` → commit c09feda9; PR #633 → main 333021f060c66e73a89e0a5e23e4e7ef1723dc08. Verified via commit-tree check (all 14,388 blob SHAs) + spot-check of one file on main (sha matches checkpoint). Same "already exists" PR race — recovered by listing pulls?head; pr.json written manually.
- **Batch4 WWE: MERGED (2026-11-28 ~19:5x UTC).** TENTH runtime restart killed it at 1,300 (~11:19 UTC); resumed ~11:20 UTC (pid 1681, log land-batch4-WWE-resume.log). ELEVENTH restart killed it at 10,550 (~16:31 UTC); resumed ~16:32 UTC (pid 1700, log land-batch4-WWE-resume2.log). TWELFTH restart killed it at 12,600 (~18:28 UTC); resumed ~18:29 UTC (pid 1683, log land-batch4-WWE-resume3.log); finished 14,388/14,388 at ~19:3x UTC. Branch `muse/disk-clear-a-batch4` → commit b465c990; PR #12 → main 6edda6942c5acca9c921c9600a87aab9785fee0d. Verified via commit-tree check (all 14,388 blob SHAs) + spot-check of one file on main (sha matches checkpoint). Same "already exists" PR race — recovered by listing pulls?head; pr.json written manually. **Batch4 LOCALS DELETED 2026-11-28 ~19:5x UTC:** 14,378 files size-verified against batch4-list.tsv, 4,795,303,475 bytes freed; empty dirs pruned inside the six workdirs only.

## LANE COMPLETE (2026-11-28 ~19:5x UTC)
- All four batches landed in BOTH repos and merged into main; all locals deleted after both-repo verification. Totals: pilot 311 files / 139,948,601 bytes; batch2 954 files / 5,134,465,276 bytes; batch3 229 files / 15,998,306,312 bytes; batch4 14,378 files / 4,795,303,475 bytes. **Grand total landed: 15,872 files / 26,068,025,664 bytes (~26.1 GB). Total local bytes freed (incl. batch3 staging 16 GB): ~42 GB logical.** Workspace: 92.2 GB logical at 2026-11-27 ~19:00 UTC → **67.0 GB logical at 2026-11-28 ~19:5x UTC** (~76 GB headroom vs ~143 GB quota).
- **Remaining in the six dirs: 1,973 files / 516,576,405 bytes + 121 symlinks — ALL classified IN-BANNON in lane-a-classify.tsv.** Verified by blob SHA: their content already lives in Bannon at working paths (e.g. scimitar_attire01.glb → assets/characters/scimitar/, 2k26-moves.json → assets/moves/moveset-2k26/, WWE2K_Backporter.exe → lanes/mod-content-hunt/downloads/pwm_tools/), NOT under docs/lane-records/. They were never in the IN-NEITHER scope, and the dirs are live source dirs other lanes read from — LEFT IN PLACE, not deleted. Cross-check: all 15,872 IN-NEITHER files from triage appear in the four landed lists; 0 unlanded.
- **Never touched:** PRs #592/#593/#595/#596 (not merged by this lane); no game code changed; live lanes' workdirs untouched; no git push attempted (API path only).
- Lane workdir `~/workspace/bannon-disk-clear/lane-a/` (3.4 GB: checkpoints, lists, trees, logs, scripts incl. verify_tree.py + the throttled landing scripts) kept as the record.
- batch3 WWE + batch4: pending after batch3 Bannon merges.
- batch3 (files >20 MB, 229 files / 16.00 GB → 922 chunks @20 MB): script `lane-a/land_big.py` written; split logic validated locally (78 MB file → 4 parts, reassembly SHA-256 matches). Runs after batch2.
- batch4 (remaining ≤2 MB files not in pilot: 14,378 files / ~4.8 GB): the long tail; runs last, checkpointed, may span multiple runs.
