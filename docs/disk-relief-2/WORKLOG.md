# Disk relief #2 + KoC2 hybrid ISO delivery — WORKLOG

**Task (parent agent, Mars's order 2026-11-20 ~13:13):** get the disk cleared, get
everything into the repos, get everything up on the servers. Clear the PPP runner
`_work` again (it re-filled after the 12:33 clear), then deliver the KoC2 hybrid
JP/EN ISO to the VM.

**VM:** bannon-oracle-vm, 132.145.194.139. SSH only via the HTTP CONNECT tunnel
(`nc -X connect -x 198.19.0.1:3128`).

**Standing rules:** never clear under a running job (check for Runner.Worker first
and re-check immediately before deleting); survey first, push anything not stored
before clearing; leave both runner listeners running and untouched; clear contents
of `_work` only.

## 0. Baseline (2026-11-20 ~13:15 EST)

- Local hybrid ISO verified BEFORE any copy: `King of Colosseum II (Hybrid JP-EN).iso`,
  4,593,778,688 B, SHA-256 `4519330547d1974a7f5a40cb4731885a86522129dad6d063e6803c836a082d5c` — MATCHES expected.
- VM disk: `/dev/sda1 193G, 191G used, 2.2G free, 99%`.
- **PPP job RUNNING: Runner.Worker PID 309970** (`Runner.Worker spawnclient 161 166`).
  Job dir created 17:46 UTC (12:46 EST), checkout dir last modified 18:13 UTC.
  → NO clear. Polling every ~10 min until the worker exits.
- Listeners up: Bannon 36517, PPP 156950.
- `_work` = 12G (`physics-playground-pwa`, `_tool`, `_actions`, `_PipelineMapping`, `_temp`).

## 1. Polls (job status)

- **13:15 EST (18:15 UTC):** Runner.Worker PID 309970 RUNNING (`spawnclient 161 166`),
  job started 17:46 UTC. Disk 2.2G free (99%). _work 12G. No action taken.
- **13:26 EST (18:26 UTC):** Runner.Worker NONE. Latest Worker log (18:19:46 UTC):
  "Job completed." _work grew to 14G; disk at **1.6M free (100%)**. Job finished
  ~18:19 UTC (~35 min run). Proceeded to survey.

## 2. Survey (read-only, after the job finished)

2026-11-20 ~13:27 EST. Ran `survey_work.py` on the VM (stdin, plain reads only —
no git commands inside the checkout, `.git/config` never read).

- HEAD: `main` → `4265cc42207a7dec497defb3e0d3f139584d71d0` (newer than the 12:33
  job's `9b9e245a` — this job checked out a later main).
- Tracked files in index: **17,551**. All present in the worktree (0 missing).
- Stat mismatches (size/mtime vs index): **0**.
- Truly modified tracked files (blob SHA-1 verified): **0**. The job modified nothing.
- Untracked files: **6,892 — all under `dist/`** (0 non-dist).
- `dist/` vs tracked set: **all 6,892 dist/ files are copies of tracked repo files;
  0 dist-only files.** dist/ is a pure subset-mirror, fully regenerable.
- Reflog check (before clearing): `.git/logs/HEAD` contains checkout entries only
  (clone/checkout by `muse-redeploy`, moving between `main`/`HEAD`/`4265cc42`) —
  **no local commits**. No unpushed content.
- GitHub API HEAD check: unauthenticated API returned 404 (repo is private; `gh`
  CLI is not logged in on this VM). Not a blocker: the checkout came from
  actions/checkout (clone origin), every tracked blob matches the index, the job
  modified nothing and created only regenerable copies — nothing in _work is
  unique. Parent can confirm commit `4265cc42` on main via the GitHub connector
  if wanted.

**Conclusion: NOTHING in _work needed preserving.** No repo pushes needed, none made.

## 3. Clear

2026-11-20 ~13:27 EST. Worker re-checked in the same remote call immediately
before deleting (none running); reflog re-verified clean in the same call.
Removed the contents of `_work` only (5 entries: `physics-playground-pwa`,
`_tool`, `_actions`, `_PipelineMapping`, `_temp`); the `_work` directory itself,
the runner installation, and both listener services untouched.

- DF before clear: 193G used, **1.6M free, 100%**.
- DF after clear: 180G used, **14G free, 94%**. Freed ~14G.
- `_work/` after: 4.0K (empty directory).
- Listeners confirmed still up afterwards (Bannon 36517, PPP 156950).

## 4. KoC2 hybrid ISO delivery

Copy `~/workspace/koc2-english/work/m3/work/King of Colosseum II (Hybrid JP-EN).iso`
to `/home/ubuntu/koc2-english/` on the VM (rsync via the tunnel, absolute key path
`/home/hatch/.ssh/id_ed25519` in rsync's `-e`), then verify SHA-256 on the VM.

- **Attempt 1 (13:28–14:33 EST): FAILED.** rsync `--partial --progress` died with
  SSH error 255 after ~65 min, having transferred only 1,071,808,512 B (~23%).
  Throughput ~2.35 MB/s when flowing, but the tunnel stalls for long stretches
  and the connection eventually died. `--partial` kept the 1.07 GB partial on
  the VM (`/home/ubuntu/koc2-english/King of Colosseum II (Hybrid JP-EN).iso`,
  1,071,808,512 B). Pre-retry check 14:33 EST: disk 12G free, no Runner.Worker,
  `_work` still empty (no new PPP job during the transfer).
- **Attempt 2 (from 14:33 EST):** retry loop, up to 8 attempts, resuming from the
  partial: `rsync -a --partial --timeout=120` + SSH
  `ServerAliveInterval=15 ServerAliveCountMax=3` so dead connections are
  detected in ~45 s instead of hanging for an hour. Attempts 1–2 died on
  broken pipe / timeout; **attempt 3 COMPLETED 19:47 UTC (14:47 EST)**.
  Total loop time ~17.5 min.
- **Verification on the VM (14:48 EST):** size 4,593,778,688 B ✓;
  SHA-256 `4519330547d1974a7f5a40cb4731885a86522129dad6d063e6803c836a082d5c` ✓
  MATCHES the local hash and the expected value. ISO delivered to
  `/home/ubuntu/koc2-english/King of Colosseum II (Hybrid JP-EN).iso`.
- **Final state:** disk 7.8G free (96%) after the ISO landed; no Runner.Worker;
  `_work` still empty (4.0K); both listeners up.

## Summary

| Step | Result |
|---|---|
| PPP job | Finished 18:19 UTC; never touched while running |
| Survey | 17,551 tracked, 0 missing, 0 modified; 6,892 untracked all in dist/, 0 dist-only; reflog clean — nothing to preserve, no pushes needed |
| Clear | 1.6M free → 14G free (freed ~14G); listeners untouched |
| ISO delivery | Delivered + SHA-256 verified on the VM |
| Disk now | 7.8G free (96%) |

## 5. Third clear (2026-11-20 ~15:25 EST) — disk full again

- **Baseline:** disk 100% full, **27M free**. `_work` = 7.8G (5 entries as before).
  **No Runner.Worker running** (verified 3×, including in the same call as the
  clear). Listeners up: Bannon 36517, PPP 324225.
- **What filled it:** a NEW PPP job ran 19:59–20:14 UTC (five Worker attempts)
  and died of ENOSPC — the 20:14 Worker log says "Job initialize failed:
  No space left on device"; the 20:06 attempt failed writing a step log
  (ENOSPC). The job never completed any productive step.
- **Survey deviation (important):** the standard index-based survey could NOT
  run — this checkout has **no `.git/index`** (disk filled mid-checkout), no
  local branch refs (HEAD → `master` unresolved), and no `.git/logs/HEAD`.
  FETCH_HEAD proves origin `github.com/mhvnsnt/physics-playground-pwa` (full
  fetch of all branches); `.git/objects` is a single 4.1G pack (26,088
  objects, 0 loose).
- **Adapted verification** (`verify_worktree_vs_pack.py`, plain reads only, no
  git commands): hashed all **12,398 worktree files (3.89 GB)** and checked
  each blob SHA-1 against the pack's object set — **12,398/12,398 in the repo
  object store, 0 files with unique local content.** No `dist/`, no
  `node_modules`, no build outputs in the worktree. `_actions` 2.7M (cached
  action repos, regenerable), `_temp`/`_tool` empty, `_PipelineMapping` 16K
  (runner metadata). **Conclusion: nothing in _work needed preserving.**
- **Clear:** worker re-checked in the same call immediately before deleting
  (none running); removed the 5 `_work` entries only; `_work` dir, runner
  install, and both listeners untouched.
  - DF before: 193G used, **27M free, 100%**.
  - DF after: 185G used, **7.8G free, 96%**. Freed ~7.8G.
  - `_work/` after: 4.0K (empty directory). Listeners confirmed still up
    afterwards (Bannon 36517, PPP 324225).
