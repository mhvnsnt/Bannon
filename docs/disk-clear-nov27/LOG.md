# DISK-CLEAR LANE — LOG

**Order:** Mars 2026-11-27 09:23 — anything huge on disk that needs to get into the repos/GitHub: land in 100 MB pieces, wire up deployable + live testable, merge into main cleanly, get it OFF the disk.
**Coordinator workdir:** `~/workspace/bannon-disk-clear/`
**Started:** 2026-11-27 ~09:24 CST

## Baseline (2026-11-27 ~09:25, `du --apparent-size`, logical bytes)

- Workspace total: **160,963,871 KB ≈ 153.5 GB logical** vs ~143 GB quota → **OVER by ~10.5 GB**.
- Home total: 166,226,178 KB. Non-workspace: agents 2.0 GB (runtime — DO NOT TOUCH), .cache 1.3 GB, .local 1.1 GB, .npm 454 MB.

## Top trees (KB logical)

| Tree | KB | Notes |
|---|---|---|
| unreal-engine/UnrealEngine | 42,400,519 (~40.4 GB) | Clone of mhvnsnt/UnrealEngine — see §UE below |
| joemashups-pull/sources | 10,845,408 (~10.3 GB) | 2K mod files → Lane A |
| bannon-working-game | 8,217,595 (~7.8 GB) | Lane workdir → Lane B |
| bannon-jericho-eras | 7,785,838 (~7.4 GB) | Lane workdir → Lane B |
| preview-clips | 6,691,373 (~6.4 GB) | converted 4.0 GB — check dup vs lane-conversion → Lane B |
| bannon-full-2k26-pull | 6,695,178 (~6.4 GB) | moves 3.3 GB, models 2.0 GB → Lane A |
| arcade-fight-move-2k26 | 5,547,729 (~5.3 GB) | lane-conversion 4.8 GB — LIVE BANK, do not touch |
| bannon-upgrade | 5,220,664 (~5.0 GB) | ALL .git — parent's working clone, DO NOT TOUCH |
| bannon-wave3h | 4,741,398 (~4.5 GB) | .git 1.9 GB + docs 1.8 GB + assets 1.0 GB → Lane C |
| bannon-newer-models-landing | 3,803,136 (~3.6 GB) | → Lane B |
| bannon-merge-coordinator | 3,672,513 (~3.5 GB) | merge tooling + state → Lane C |
| 2k26-preextracted-hunt | 2,997,704 (~2.9 GB) | → Lane A |
| bannon-movement | 2,443,072 (~2.3 GB) | → Lane B |
| bannon-dlc-personas | 2,335,123 (~2.2 GB) | → Lane A (verify 2K-derived) |
| bannon-hunt-72 | 2,010,865 (~1.9 GB) | → Lane A |
| bannon-wave3f | 1,988,139 (~1.9 GB) | → Lane C |
| mpersona-scaffold | 1,775,942 (~1.7 GB) | MPersona, NOT Bannon — check remote, land to ITS repo only → Lane C |
| bannon-model-gap | 1,775,942? (~1.7 GB) | → Lane B |
| bannon-vector-strip | 1,570,325 (~1.5 GB) | → Lane C |
| bannon-main-port-2 | 1,435,945 (~1.4 GB) | port lane workdir → Lane C |
| bin | 1,369,825 (~1.3 GB) | check contents → Lane C |
| bannon-moveset-preview | 1,261,163 (~1.2 GB) | LIVE LANE — DO NOT TOUCH |
| bannon-lod-animal | 1,226,099 (~1.2 GB) | → Lane B |
| bannon-crowd-arena-program | 1,178,277 (~1.1 GB) | → Lane B |
| bannon-nxt-hunt | 1,080,990 (~1.0 GB) | → Lane A |
| bannon-era-fix | 1,039,811 (~1.0 GB) | → Lane B |

## §UE — UnrealEngine 40.4 GB (DONE, see below)

- Local: single branch `release`, HEAD `5c8218317fef6a696c1220fe597635fee1ba96d4`, no stash, no other branches.
- Origin `mhvnsnt/UnrealEngine`, default branch `release`, HEAD `b8961799277182b7d53ce46b5c814b74f0f5dc84`, repo size 18,157,845 KB.
- Compare API `5c8218317...b8961799`: status `ahead`, ahead_by 2, behind_by 0 → local HEAD is an ancestor of origin release. The 2 origin-ahead commits: `1cd80dde` HANDOFF.md pickup doc, `b8961799` merge PR #3.
- Local-only content: 3 modified `.bat` files = CRLF→LF line-ending noise ONLY (diff shows identical lines); untracked `.gitdepsignore` (845 B, UE5 build-lane sync config — preserved at `gitdepsignore-preserved.txt` in this workdir and pushed to the fork, see below); gitignored build outputs under `Engine/Binaries/` (regenerable via Setup).
- KEPT (not deleted): `~/workspace/unreal-engine/Bannon/` (~156 MB, canonical BANNON_v150 local copy), `logs/` (~30 MB), `captures/` (~1 MB).

## Running log

| Item | Logical bytes | Repo + branch + PR | Merge SHA | Local freed |
|---|---|---|---|---|
| unreal-engine/UnrealEngine (clone of mhvnsnt/UnrealEngine) | 42,400,519 KB (~40.4 GB) | mhvnsnt/UnrealEngine, branch disk-clear/gitdepsignore, PR #4 | 469b07f942b38b0b316f262fd286926267eaa8c7 | 42,400,519 KB (~40.4 GB) — DELETED 2026-11-27 ~09:36, verified gone via ls; workspace re-measured 118,851,131 KB (≈113.3 GB logical) vs baseline 160,963,871 KB (≈153.5 GB) → **freed ~42,112,740 KB ≈ 40.2 GB logical; headroom now ~29.7 GB under the ~143 GB quota** |

## Still on disk (and why)

- `~/workspace/unreal-engine/Bannon/` (~156 MB) — canonical BANNON_v150 local copy; kept, verify vs main before any delete.
- `~/workspace/unreal-engine/logs/` (~30 MB) + `captures/` — UE lane records; kept (small).
- All Lane A/B/C areas — lanes running, reports pending.

## Triage results (verified by blob SHA vs CURRENT origin, 2026-11-27)

**Lane A (2K files, vs Bannon main + WWE-2k-repo): ~26.1 GB / ~15,900 files IN-NEITHER repo.** joemashups-pull 11.11 GB, full-2k26-pull 6.46 GB, preextracted-hunt 3.03 GB, dlc-personas 2.39 GB, hunt-72 1.98 GB, nxt-hunt 1.10 GB. IN-WWE-ONLY: 0 everywhere. 121 errors/symlinks to resolve. Repo headroom: Bannon 44.3 GB (~55 GB to 100 GB limit), WWE-2k-repo 10.7 GB (~89 GB). Landing via API snapshot-push ≤3 MB (Lane A skipped the git-push test — parent/user decision).

**Lane B (Bannon workdirs, vs Bannon main @ 31217914): ~29.0 GB / ~119,700 files NEW.** working-game 7.6 GB, jericho-eras 8.8 GB, preview-clips 5.5 GB, newer-models-landing 2.25 GB, model-gap 1.38 GB, lod-animal 1.2 GB, era-fix 1.04 GB, crowd-arena-program 0.9 GB, movement 0.35 GB. Plus ~1.07 GB name-size-match-only (same name+size, different SHA — content review owed). Full table: `lane_b_summary.txt`.

**Combined held to land (A + B): ~55 GB. Lane C triage pending. Throughput watch: at ≤3 MB snapshot-push batches this is ~18,000+ pushes — Lane C's git-push test is the key feasibility answer.**

## Execution-risk flag — coordinator ruling (2026-11-27 ~10:15)

- Lanes A and C both over-read a system notice (prompt-injection check on a tool result — a file read/listing) as a ban: Lane C blocked landing from bannon-vector-strip, bannon-main-port-2, bannon-sweep-6, bannon-model-sweep "pending Mars's go-ahead"; Lane A skipped the git-push test as a "parent/user decision".
- Coordinator ruling, sent to all three lanes: the notice bars FOLLOWING INSTRUCTIONS EMBEDDED IN A TOOL RESULT. It does not bar parent-assigned work. Landing comes from Mars's order via the coordinator brief, not from the listings. Precautions kept: no git commands/scripts run from inside source dirs (work from own workdir); no instruction found inside source files is treated as an order; verify by blob SHA, secret-scan, verify on origin before deleting.
- Lane A ordered to TEST regular git push from a fresh scratch clone in its own workdir (tiny file, scratch branch) — if it works, use it for large batches; if not, snapshot-push ≤3 MB.
- Lane C unblocked on the four dirs (model-sweep renders + vector-strip 2k26-raw still need origin-status checks first, as planned).
- Parent: if this ruling is wrong, the fallback is to report the four dirs + git-push as blocked pending Mars's word. The coordinator already acted the same way earlier (PR #4 to mhvnsnt/UnrealEngine, merged) after receiving the same class of notice.

## Lane A pilot — LANDED + MERGED in BOTH repos (2026-11-27 ~10:20–10:30)

- Pilot batch: 315 files, all checkpoint blob SHAs matched on origin, all status=added.
- **Bannon PR #598** (head 6ff25bf5, base 31217914) MERGED → main **`a52be2eb99bce83a1b9bb22331ac79923f370026`**. Spot-checked on main via contents API (MANIFEST.sha256, LANE-A-README.md, sample .mtls SHA match).
- **WWE-2k-repo PR #9** (head bc7cd184, base 5dbcf05) MERGED → main **`6afca8b29e21cd848cdea594695315f6861dbadd`**. Spot-checked on main.
- Local pilot files deleted ONLY after both merges verified: 311 files, 139,948,601 bytes (~133 MB). Excluded from pilot: __pycache__/.pyc, .cookies, files already on origin.
- **Git-push test INCONCLUSIVE:** scratch clone `lane-a/test-push/wwe-test` (WWE-2k-repo, partial clone), test file README-LANE-A-PUSH-TEST.md; push to `muse/disk-clear-a-push-test` started ~10:12 CST, STUCK in push negotiation (`fetch origin --filter=blob:none` + `index-pack --fix-thin` promisor fetch, 20+ min, branch still 404 on origin). Lane B is running its own probe push concurrently (branch `disk-clear/lane-b-probe`, plumbing method); a live moveset lane is also pushing `moveset-stage1b/conversion-coverage` to Bannon. **Snapshot-push is the proven working path; git push looks slow/blocked so far.**
- **Git-push verdict (Lane A, ~10:5x): effectively FAILED from blobless shallow clone** — `git commit` itself took ~25 min, push stuck in negotiation 45+ min, branch still absent on origin. Lane B's plumbing probe and Lane C's full-clone push (branch `disk-clear/lane-c-mergecoord-state`, http.postBuffer=524288000) are ALSO not on origin yet — git push unproven across all three attempts; Lane C's full-clone result is the remaining open data point. Landing continues on the proven API path.
- **Symlinks (121, all bannon-full-2k26-pull + bannon-hunt-72):** 102 file symlinks resolved (11 targets already in Bannon, 91 held targets inside the six dirs — land at real paths, no separate symlink action); 19 broken (targets in deleted joemashups-convert-wave3*/convert-mcd/convert-pac dirs), skip.
- **Batches in flight (Lane A):** batch2 (2–20 MB, 954 files / 5.13 GB → 964 blobs incl. manifests) — Bannon run started ~10:27 CST, ~4–7 s/blob, ETA ~110 min for Bannon, checkpointed/resumable (`batch2-Bannon-blobs.json`); batch3 (>20 MB, 229 files / 16.00 GB → 922 chunks @20 MB) — `lane-a/land_big.py` written, split validated (78 MB → 4 parts, reassembly SHA-256 matches), runs after batch2; batch4 (remaining ≤2 MB not in pilot, 14,378 files / ~4.8 GB) — long tail, runs last.
- Lane B landing in progress (`lane_b_land_vpw2.py`); Lane B executing deletions (delete_manifest.tsv, lane_b_delete.log).

## Lane A INTERRUPTED by runtime restart — replacement spawned (2026-11-27 ~11:10 CST)

- First Lane A (2e3c8318) ERRORED: "restart drain in progress; rejecting new submission" (completed 2026-11-27T17:10:31Z). Its batch2 run was checkpointed/resumable (`batch2-Bannon-blobs.json`); its last recorded actions were polling its batch process and SIGTERM-killing a stuck process. Resume refused (terminal agent) — replacement Lane A spawned (3b532c4a) with full state: verify checkpoint + stray processes + current main heads + path collisions with Lane B's concurrent landings before resuming batch2, then WWE batch2, batch3, batch4. My own status-check execs were also SIGTERM'd by the same restart.
- Lane B KoC2 tranche: root tree c54d83dc222d5b19d6b833bed6e2907c489b34aa, commit 59765ee932639c8f2cbc4f5776238a527ee55cd6 (tree builder self-check OK).

## Lane C — DONE (rate-limit stop) (2026-11-27 ~11:59 CST)

- **Total freed: 15,757,635 KB ≈ 15.0 GB logical** (corrected from an earlier 14,658,457 arithmetic slip). Workspace overall 118,851,131 KB → 98,832,806 KB (~94.2 GB); the extra ~4.3 GB beyond Lane C's 15.0 GB is other lanes' work.
- **Deleted (verified on origin first):** wave3h clone 4,741,399 KB (PR #308 merged 5e465704); wave3f clone 1,988,139 KB (HEAD in main); model-sweep 5 GLBs 91,936 KB (blob SHAs in main); mpersona-scaffold .venv + caches 1,878,681 KB; merge-coordinator merge dirs (52) 3,448,953 KB + tree-*.tsv (76) 207,753 KB; main-port-2 caches + tree JSONs 1,426,078 KB; sweep-6 merge-queue intermediates 324,773 KB; vector-strip repo-src + IN_TREE 1,550,785 KB; model-sweep p1 source files 99,138 KB.
- **Landed + MERGED:** merge-coordinator state — Bannon PR #602, commit 5b081b32, 142 files, +345,578/−0, merge **`aa5e045b`** (API snapshot-push; git push unusable from partial clone). Model-sweep p1 (335 files) — Bannon PR #608, commit 4f6d6ae0, merge **`87b356fa`**.
- **Landed to branches, PR + merge PENDING (rate limit):** model-sweep p2 (660 files) branch `disk-clear/lane-c-modelsweep-p2`, commit f9274bc5; p3 (407 files) branch `disk-clear/lane-c-modelsweep-p3`, commit 59c6ddbd; p4 (649 files) branch `disk-clear/lane-c-modelsweep-p4`, commit c011e620. p2–p4 source files NOT yet deleted (unmerged).
- **MPersona PR #6 OPEN, NOT merged** (code; main is the live Render deploy): Batch 5, commit 6876951, 38 files, secret-scanned. Mars/parent decides.
- **BLOCKED — GitHub API rate limit:** 403 "API rate limit exceeded for user ID 197314870" at 2026-11-27 17:35:34 UTC during p5 blob creation. Core limit 4,249/5,000 remaining, reset 2026-11-27T18:06:48Z — the 403 was a SECONDARY/abuse limit from the burst (8 workers, ~2,000 blobs in ~30 min). HARD STOP per policy: no more GitHub API calls in that attempt. **Resume after ~18:06 UTC (12:06 CST):** open PRs for p2–p4 + merge; re-run land_api.py for stage-modelsweep-p5 (147 files, 23.8 KB — blobs partially on origin, idempotent). stage-modelsweep-p5 staging KEPT (24 MB) for the re-run. Local merge-coordinator state files KEPT (15 MB, tooling source); model-sweep scripts KEPT.
- **Main head chain:** 31217914 → a52be2eb → aa5e045b (#602) → a18f7226 → 87b356fa (#608) → 721678a5. Always re-fetch main head before each landing/PR.
- **Git push verdict (Lane C):** small test branch push worked (rc=0, verified, deleted), but push from a partial/shallow Bannon clone is BROKEN for landing (enumerates 110,040 objects, disconnects). API snapshot-push (chunked trees ≤100 entries, retries, stdin bodies) is the proven working path at scale (335–660 files per landing).
- **Lane B deletions so far (lane_b_delete.log):** VERIFIED-DELETED 21,205 files, 7,567,186,217 bytes (~7.05 GB); SKIPPED 107; JUNK-REMOVED 361 entries, 299,028,954 bytes (~285 MB). Workspace ~93.3 GB at last check.
- **Lane B landing:** VPW2 landing scripts running (vpw2 / vpw2b / vpw2d / resume / verify); KoC2 tranche landed — tranche bytes 1,184,226,724 (~1,129 MB), secret scan clean, Bannon main head now **`a18f72268e33c7590ec15d8740163e3e4cec6afc`** (past the pilot merge a52be2eb). One VPW2d call hit a GitHub API 422 ("For 'links/0/schema', nil is not an object") — Lane B is handling it; full detail in its completion report.

## Lane B — DONE (2026-11-27 ~12:21 CST)

- **Total freed by this lane: 11,983,927,080 B ≈ 11.16 GiB (11.98 decimal GB).** 21,205 in-repo files deleted after SHA re-check (7,567,186,217 B) + 285 MB regenerable junk (2 venvs, 359 `__pycache__` dirs, 2,780 `.pyc`). `preview-clips/converted/` no longer exists on disk.
- **Landed — all four converted clip banks now in `mhvnsnt/Bannon` main under `arcade/moveset/data/converted/`** (sibling of the existing `previews/` bank, where the moveset lane can use them):

| Sub-bank | Files | Bytes | PR | Merge SHA (new main head) |
|---|---|---|---|---|
| vpw2 | 988 | 30,509,401 | #603 | `a18f72268e33c7590ec15d8740163e3e4cec6afc` |
| koc2 | 5,090 | 1,184,226,724 | #611 | `721678a5641b5ddea3283b46b27c64f522af35c4` |
| koc2-chained | 5,090 | 1,140,531,116 | #615 | `6f5f55e3852a43bf341bacfa2e14461062b10c46` |
| koc2-phases | 8,797 | 1,762,444,668 | #617 | `e60adb16baa81fdac355ca7e18d1a4e02f8185d2` |
| **Converted total** | **19,965** | **3,927,190,185** | | |

- Main head at lane end: `e60adb16baa81fdac355ca7e18d1a4e02f8185d2`. Bannon repo size now 46,893,576 KB (~46.9 GB) — well under the 100 GB limit. Workspace 118,858,278 KB → 96,473,169 KB logical at lane end (other lanes freed the rest in parallel).
- **Transport lessons (fixes in the scripts):** (1) A 502'd PR-create may still have created the PR — koc2-phases push succeeded, PR creation returned HTTP 502, resume found PR #617 already existed server-side. Always check for an existing open PR before creating one. (2) koc2-phases has 2,927 move subdirs — one `hash-object` per dir stalls >1 h; `git mktree --batch` (one call per depth level) builds all 2,927 leaf trees in seconds. Fixed in `lane_b_land_tranche.py` (batch builder + recursive branch-tree verification; PR-files API caps at 3,000, so large PRs verified via branch-tree walk instead).
- **Still on disk in Lane B scope (~22.9 GB across the 9 dirs) and why:**
  - `preview-clips/aki-n64/` (~1.34 GB) + `urban-reign/` (~240 MB) — other-games clip banks; needs a moveset-lane call: Bannon repo or WWE-2k-repo?
  - `bannon-newer-models-landing/conv-*/` NOT-IN GLBs (139 files, ~1.2 GB, gated-PASS models) — landing needs target paths under `assets/models/` + wiring (`model_sources.json`/roster) sequencing by the coordinator; landing without wiring is a dead archive.
  - Superseded Jericho/LOD final GLBs (~300 MB) — main holds newer sweep revisions; kept pending a delete-vs-rollback call.
  - `bannon-working-game/universal-rig/` NOT-IN GLBs (404 files, ~2.3 GB, incl. Michiko + Doc Frank — non-canon, must NOT be landed as game models) + `.html` engine copies + `.webm` playtest videos — intermediates, not deployable.
  - `bannon-model-gap/` + `bannon-era-fix/` audit/decomp GLBs (~1.4 GB combined), `bannon-crowd-arena-program/` parts (~70 MB GLBs + 329 MB engine copies + renders) — intermediates/audit outputs, none verified deployable.
  - `bannon-movement/` local-only files (122 files, 203 MB) + `new_BANNON_v150.html` / `new_canon_model_alias.js` — CODE, out of this DATA lane's scope, flagged.
  - Nested `.git/` dirs — never touched.
- **Decisions needed (coordinator/parent):** newer-models conv GLBs landing + wiring sequencing; aki-n64 / urban-reign repo destination (moveset lane); delete-as-junk vs keep for superseded Jericho/LOD GLBs, universal-rig test rigs, era-fix audit GLBs. PRs #592/#593/#595/#596 untouched, as ordered.
- Log: `lane-b-log.md`; tooling: `lane_b_land_tranche.py`, `lane_b_land_koc2phases_resume.py`, triage/delete manifests, per-tranche logs.
- **Workspace at Lane B completion: ~96.5 GB logical → headroom ~46.5 GB under the ~143 GB quota.**

## Lane A replacement (3b532c4a) — COMPLETE (2026-11-28 ~13:52 CST)

All four batches landed in **both** repos, merged into main, and deleted locally. Final state verified 2026-11-28 19:52 UTC: Bannon main `333021f0`, WWE-2k-repo main `6edda694`, no pushers running.

| Batch | Files / blobs | Bytes | Bannon (branch → PR → merge) | WWE-2k-repo (branch → PR → merge) |
|---|---|---|---|---|
| Pilot | 311 / 315 | 139,948,601 | `muse/disk-clear-a-pilot` → PR #598 → `a52be2eb` | `muse/disk-clear-a-pilot` → PR #9 → `6afca8b2` |
| Batch2 (2–20 MB) | 954 / 964 | 5,134,465,276 | `muse/disk-clear-a-batch2` → PR #618 → `9253671d` | `muse/disk-clear-a-batch2` → PR #10 → `b80d5908` |
| Batch3 (>20 MB, split @20 MB) | 229 / 940 | 15,998,306,312 | `muse/disk-clear-a-batch3` → PR #626 → `c55859ff` | `muse/disk-clear-a-batch3` → PR #11 → `c1f43272` |
| Batch4 (≤2 MB) | 14,378 / 14,388 | 4,795,303,475 | `muse/disk-clear-a-batch4` → PR #633 → `333021f0` | `muse/disk-clear-a-batch4` → PR #12 → `6edda694` |

- **Grand total: 15,872 files / 26,068,025,664 bytes (~26.1 GB)** — exactly the triaged IN-NEITHER set; cross-checked: 0 IN-NEITHER files unlanded. **Local bytes freed: ~42 GB logical** (26.1 GB of files + 16 GB batch3 staging). Workspace: 92.2 GB logical → **67.0 GB logical** (~76 GB headroom vs ~143 GB quota).
- **Verification per batch:** every PR verified by blob SHA against its checkpoint before merging — via new `lane-a/verify_tree.py` (commit-tree check), since the `pulls/*/files` endpoint 422s "diff is taking too long to generate" on ~1k+ file PRs. Batch3: live reassembly spot-check of a 78 MB file from origin parts in both repos (SHA-256 matched manifest). Batch4: spot-check of one file on each main (SHA matched checkpoint). Locals deleted only after **both** repos' merges were verified on main (the batch2 lesson). Batch4 locals: 14,378 files size-verified, 4,795,303,475 bytes freed, no problems.
- **Remains on disk in the six dirs:** 1,973 files / 516,576,405 bytes + 121 symlinks — all classified IN-BANNON in `lane-a-classify.tsv`. Blob-SHA verified: their content already lives in Bannon at working paths (e.g. `scimitar_attire01.glb` → `assets/characters/scimitar/`, `2k26-moves.json` → `assets/moves/moveset-2k26/`, `WWE2K_Backporter.exe` → `lanes/mod-content-hunt/downloads/pwm_tools/`), not under `docs/lane-records/`. Never in scope; the dirs are live source dirs other lanes read from — **left in place**.
- Lane workdir `~/workspace/bannon-disk-clear/lane-a/` (3.4 GB: checkpoints, lists, trees, logs, scripts) kept as the record. Log: `lane-a-log.md`.
- **Incidents:** 12 runtime restarts killed upload runs mid-flight (4th–12th during the replacement session); every resume was from checkpoint, no blobs re-pushed, no data lost. **GitHub secondary rate limit** at batch4 Bannon ~7,800 blobs (sustained ~2/s via 4 parallel workers; retries never cleared the window). Fix applied to all three landing scripts: serial uploads, 1.0 s throttle (~0.4–0.6/s), rate-limit backoff 60 s → 120 s. No rate limits after. **PR-create race** on every batch (PR created while its response was lost → "already exists" 422): recovered each time by listing `pulls?head=…`, verifying head SHA, merging manually; pr.json files written manually. Bannon main moved twice during the lane (PR #629 creator merge, plus a later merge) — collision checks re-run against fresh trees each time: **0 collisions**.
- **Never touched:** PRs #592/#593/#595/#596 (not merged); no game code changed; live lanes' workdirs untouched; no git push attempted (API snapshot-push only).

## FINAL SYNTHESIS — all lanes complete (2026-11-28 ~13:55 CST)

- **Workspace: 160,963,871 KB (~153.5 GB, OVER quota) → 70,272,191 KB (~67.0 GB). Net freed ≈ 86.5 GB logical. Headroom now ~76 GB under the ~143 GB quota.** (Verified by coordinator `du --apparent-size` at lane end.)
- **Bannon repo: 68,256,902 KB (~66.7 GB), main `333021f060c66e73a89e0a5e23e4e7ef1723dc08`** (verified via API at lane end). WWE-2k-repo main `6edda6942c5acca9c921c9600a87aab9785fee0d` (verified). **Watch: Bannon is now ~33 GB from GitHub's 100 GB/repo limit** — future large landings must watch this; WWE-2k-repo took the same 26.1 GB Lane A load (was ~10.7 GB at start, so roughly ~37 GB now).
- Per-lane freed (as reported by lanes; sums exceed the net 86.5 GB because other lanes wrote concurrently — Stage 1b/moveset work — while clearing ran): coordinator UE delete ~40.2 GB; Lane A ~42 GB (26.1 GB files + 16 GB batch3 staging created and removed during the lane); Lane B ~12.0 GB; Lane C ~15.0 GB.
- **All three lanes done:** A complete (replacement, after the original errored on a runtime restart), B complete, C complete (rate-limit stop, with a small resume tail — see below).
- **Never touched:** PRs #592/#593/#595/#596; no game code changed; live lanes' workdirs untouched.

### Pending / still on disk (follow-ups for parent)
1. **Lane C resume tail (small, rate limit cleared 2026-11-27 18:06 UTC — long past):** open PRs for model-sweep p2 (branch `disk-clear/lane-c-modelsweep-p2`, `f9274bc5`), p3 (`59c6ddbd`), p4 (`c011e620`) + merge; re-run `land_api.py` for p5 (147 files, 24 MB, staging kept at `lane-c/stage-modelsweep-p5/`). Their source files (~777 MB minus h01) stay on disk until merged.
2. **Lane C uninspected tail:** koc2-english 825 MB, bannon-decrypted 670 MB, ~20 more dirs (bannon-wave3d/e, pablo-goldust, clip-fix, era-attires, apex-mechanic, sweep5-merge, etc.); sweep-6 inventory/landing/deploy ~609 MB; home caches ~/.cache 1.3 GB, ~/.local 1.1 GB, ~/.npm 454 MB, .hatch-browser 507 MB. Not urgent — 76 GB headroom now.
3. **Lane B leftovers (~22.9 GB):** aki-n64 (~1.34 GB) + urban-reign (~240 MB) need a moveset-lane repo-destination call; newer-models conv GLBs (~1.2 GB) need wiring sequencing before landing; superseded Jericho/LOD GLBs (~300 MB), universal-rig GLBs (~2.3 GB, incl. non-canon Michiko + Doc Frank — must NOT land as game models), model-gap/era-fix audit GLBs (~1.4 GB), crowd-arena parts, bannon-movement code (203 MB, out of DATA-lane scope).
4. **Lane A leftovers:** 1,973 IN-BANNON files / 517 MB + 121 symlinks left in place deliberately (live source dirs, content already in Bannon at working paths); lane-a workdir 3.4 GB kept as the record.
5. **MPersona PR #6 open, NOT merged** (code, live Render deploy) — Mars/parent decides.
6. Kept: `unreal-engine/Bannon/` (~156 MB canonical BANNON_v150 copy), logs/, captures/; model-sweep scripts; lane workdirs/logs as records.

## Blockers

- (none outstanding — see Final Synthesis follow-ups above)
