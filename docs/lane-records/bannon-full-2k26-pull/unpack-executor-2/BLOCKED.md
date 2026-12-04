# BLOCKED.md — lane (k5) bf03 remainder (2026-11-22)

Workdir: `~/workspace/bannon-full-2k26-pull/unpack-executor-2/`
VM: /data/2k/extracted/ (scripts), /data/2k/extracted/2k26-subsets/bakedfile03/ (pull target)

## Status
- (k5) RESUMED 2026-11-22 ~22:26 UTC from (k4)'s state (k4 killed 22:21 UTC
  by a daemon restart — backend failure, not task failure).
- (k4) verified locally: 5 selection JSONs partition the 4,260-file
  pullable remainder exactly (0 dupes, 0 missing, 0 extra) vs catalog +
  k3-bf03-ondisk.txt. Remainder report matches desk check (with its 19
  external-ref corrections: .jsfb 2796, .mfc 77, .ycl 16, .jmtl 1, +.midb/.tdb).
- (k4) WROTE pull-bf03-remainder.sh (read in full by k5) — re-extracts
  bakedfile03.cak (2,044,979,990 B) from fg-01.bin, pulls 4,260 files
  (clips 228, mcds 107, jsfb 2796, dds 788, rest 341; 3,368,611,919 B),
  verifies (cak-verify + planner PICKED gate), writes .mcd + .clips
  handoffs, deletes the CAK. Disk gate 10 GB.
- Job #0 (stream-cak.sh Temp fix): **DONE + VERIFIED 23:06 + 23:31 UTC.**
  (a) VM copy md5 8624a765ea2715c22d93de82aa9a39e8 == local
  stream-cak.sh.patched EXACTLY (applied by (k3) ~21:20 UTC);
  verify_stream_cak_patch.py PASS (7/7 checks). (b) FUNCTIONAL test
  test-temp-guard.sh (in this workdir, copy on VM at
  /data/2k/extracted/test-temp-guard-k5.sh): v1 5/5 PASS + v2 (clean
  single extraction) 5/5 PASS 23:31 UTC — with TEMP_REDIRECTED=0 a
  second lane's Temp symlink + shm spill SURVIVE restore_temp; with =1
  own redirect restores + shm cleans; live k4 Temp symlink untouched.
  (v1's double log line was a sed-extraction artifact, confirmed by v2.)
- Staged on the VM (/data/2k/extracted/, all parse OK): decode-bf03-jsfb.py
  (resumable decoder + --sample expansion projection), jsfb_dump.py
  (lane (f)'s decoder), build-bf03-manifests.py (handoff docs + README +
  TSV manifest + PR body), api_push_vm.py (api_push.py + VM token loader:
  GITHUB_TOKEN env -> ~/.git-credentials -> .env; ONLY the token loader
  differs from reconvert-waves/tools/api_push.py, diff-verified).
- bf03 re-extract + pull: **COMPLETE 23:32:19 UTC — 4260/4260 VERIFIED.**
  Full log verified by k5 (local copy logs/k4-bf03-pull.log): unarc exit
  255 at 23:30:54 (EXPECTED bf51 corruption, 69-min walk), CAK complete +
  FDIR; catalog 7,800 entries; PICKED gates all exact (clips 228, mcds
  107, jsfb 2796, dds 788, rest 341) + cak-verify 0 missing/0 wrong-size
  on all five; final 7,781 on disk (.clips 290, .mcd 227, .jsfb 5466,
  .dds 961 — all exact); handoffs written (227 .mcd + 290 .clips paths);
  CAK deleted; Temp restored. Disk 9.34 GB at completion, 8.78 GB by
  23:38 (audio lane's fg-03 unarc now holds the slot: music_7/8.pck).
- .jsfb DECODE — SAMPLE FINDINGS (23:4x UTC, 50 files): projection
  **~8.17 GB decoded (9.77x)** — does NOT fit the ~6 GB free disk and
  cannot land whole (single dumps up to 1.69 GB: MyF_FW_Stage;
  448 MB OR_Towers_Stage; 290 MB MyF_WorldTour_Map). DECISION (k5):
  decode with a 25 MB per-file cap (blob-API limit); over-cap files get
  a survey_file() structural summary in the manifest instead of a dump;
  errors likewise. Raw (836 MB) + capped decoded + survey land in the
  PRs. Sample outputs (~2.7 GB incl. the 1.69 GB monster) MUST be
  deleted from the VM decoded dir before the full run.
  Also seen: CaeAdvanced cutscene .jsfbs + CharAI_TopNode.jsfb FAIL to
  decode (struct unpack errors — likely non-FlatBuffers content); some
  big UI files decode to ~190 B (root table parses near-empty — decoder
  behavior, recorded in the manifest, not a driver bug).
- Driver v2 (decode-bf03-jsfb.py, in workdir): per-file 25 MB cap via
  counting-writer abort + partial delete + survey fallback; sample-count
  math fixed; syntax + CapWriter smoke-tested. build-bf03-manifests.py
  updated for over_cap entries. BOTH NEED RE-SCP to the VM (v1 is there).
- Push tooling READY in workdir (syntax-checked, not yet on VM):
  verify-bf03-push.py (hashes every manifest file, compares against the
  branch's assets/reference/wwe2k26/ subtree on origin; exit 0 iff all
  match) + run-bf03-push.sh (api_push_vm.py Bannon then WWE, branch
  muse/k5-bf03-remainder, --workers 4, blob-state resume, verify after
  each; do NOT merge either PR).
- .jsfb DECODE **COMPLETE 01:46:17 UTC** (v3 worker design, watchdog attempt 1,
  3,208s, ZERO kills): 2,796/2,796 attempted — 1,659 dumps written (2.25 GB),
  1,006 errors (36% — non-FlatBuffers content per jsfb_dump's assumptions:
  behavior-tree binaries, CaeAdvanced cutscenes, UI screen files whose root
  vector overruns the buffer), 131 over the 25 MB cap (survey only). Raw
  0.84 GB. All raw files land in the PRs regardless — no data lost; errors
  + over-caps documented in decode-manifest.json (landed) + README.
  OOM root cause PROVEN via sudo dmesg (8.2 GB + 9.2 GB anon RSS kills):
  CPython retains freed arenas, so in-process RSS grew monotonically across
  monster files. v3 (worker subprocess + 2 GB RLIMIT_AS + 300s timeout)
  fixes it — parent RSS stayed ~205 MB.
- BANNON PUSH **DONE + VERIFIED 03:15 UTC**: commit b43f2de913b8232fbd329be81d15186c20c466c5
  on branch muse/k5-bf03-remainder (parent 58ce1c4f9e8f, base muse/web-upgrade).
  **PR #432 OPEN** (https://github.com/mhvnsnt/Bannon/pull/432). The PR-create
  422 ("already exists") was the #374 precedent exactly — the first POST
  created the PR, the retry 422'd; verified by LISTING, no blind retry.
  Blob verification: **4,459/4,459 OK, 0 missing, 0 mismatch** (exit 0).
  Do NOT merge (merge sweep owns Bannon sequencing). The runner aborted
  on the 422 ("FATAL: push failed for bannon") so WWE did NOT auto-start.
- WWE PUSH **DONE + VERIFIED 04:11 UTC**: commit 812af7aa26e389a8166782c71163a074ce3b8770
  on branch muse/k5-bf03-remainder (base main 7a362363).
  **PR #7 OPEN** (https://github.com/mhvnsnt/WWE-2k-repo/pull/7). Same 422-on-
  retry pattern as Bannon (first POST created it; verified by LISTING).
  Blob verification: **4,459/4,459 OK, 0 missing, 0 mismatch** (exit 0).
  Leave open + mergeable for the coordinator (who merges WWE PRs).
- **LANE (k5) COMPLETE 04:14 UTC 2026-11-23.** All six job items done:
  stream-cak verified (already patched), bf03 re-extract + 4,260-file
  remainder pulled + verified, 2,796 .jsfb decoded (1,659 dumps landed),
  .clips/.mcd handoffs written + landed, Bannon PR #432 + WWE PR #7 open
  with every blob verified on origin. Nothing blocked. Final report
  delivered to the parent orchestrator.
- Staged on the VM for owner lanes (NOT deleted): bf03 .clips 290 (1.39 GB
  pulled + 62 already there), .mcd 227, .dds 961, decoded .jsfb dir 2.3 GB
  (incl. full 404 MB decode manifest w/ surveys), bf03 CAK deleted.
  VM disk 3.0 GB free (99%) at 04:13 UTC — expansion still pending on the
  main chat's Oracle console sign-in, NOT this lane.
