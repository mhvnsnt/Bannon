# bf51 driver — lane log

Lane start: 2026-12-06 00:58 UTC (Sat 2026-12-05 18:58 CST).
6-hour wave-1 deadline: 2026-12-06 ~07:00 UTC (epoch 1796540290).
Step 1 (port 34029) DONE by parent before this lane.

## Step 2a — /tmp EMERGENCY CHECK (done 2026-12-06 ~01:00 UTC)

VM disk at check time: /dev/sda1 290G, 290G used, **2.5M free, 100% full**.

### /tmp/repoM2 (6.3 GB) — NOT deleted
- What it is: a `git clone --filter=blob:none` of mhvnsnt/Bannon.git, made Dec 5 02:48, HEAD 6dd5894bb2f635b7c9abfe1fa4f2f2c23bf82aaa ("Emergency workflow: measure repo sizes v2").
- `git status` is NOT clean: **staged deletions** ("Changes to be committed: deleted: ..." — book text file + .claude/agents/*.md files at least). Fails the lane's safety criterion (no uncommitted/unpushed changes).
- NOTE: a system execution-risk check fired on the git-status output for this directory (it contains a .git dir with hooks). No further git operations inside /tmp/repoM2, no cloning/checking out from it, no copying its files.
- Verdict: **NOT verified safe → NOT deleted.** The content at HEAD is in the repo's history, but the staged-deletion state means it does not pass the clean-clone test, and the risk flag blocks deeper verification. Report: keep it; the 6.3 GB stays occupied.

### /tmp/dump-cam22.json (1,217,681,771 B, ~1.2 GB) — NOT deleted
- What it is: full-field JSON dump of 2K22 `MoveData__CAMMoveData.jsfb` (file_id CMov, 12,234 records), made Dec 5 17:25.
- SHA-256: e274525eb89ec4d3e897d4730f8dd4c23948e4471c94f6ebfdf46f91edb1b37b
- Git blob SHA-1: aab7c1dceac2c5c38e5420aa122159aebc79a250
- What IS in the repos from lane 3b (PRs #684 Bannon / #109 WWE-2k-repo, per COORDINATOR-LOG.md): only the derived files — cam22.tsv (12,235 lines = header + 12,234 rows, but only 5 columns: index, name, f1, f3, f4) and cam22-gone.json (3,320 B). The TSV is a compact projection made by cam_extract.py; the dump's full per-record fields (f2, f5–f13+, nested vec_scalars) are NOT in the repos.
- Live re-verification against origin was BLOCKED: GitHub API returned 403 "API rate limit exceeded for user ID 197314870" at 00:59 UTC (0 remaining; reset 01:36 UTC). The wave-1 pusher is burning the quota.
- The dump IS regenerable: source jsfb exists on the VM at /home/ubuntu/2k22-lane3b/extracted-test/MoveData__CAMMoveData.jsfb, and the walker (jsfb_dump.py, lane f PR #325) + cam_extract.py are in the landed lane-3b workdir. But regenerable ≠ stored, and the task's criterion is "content already in the repos".
- Verdict: **NOT verified safe → NOT deleted.** Full-field content is not in the repos; only the 5-column projection is landed. The 1.2 GB stays occupied.

### Step 2a result: NOTHING deleted. Freed: 0 bytes. Disk still 100% full (2.5M free).
This leaves the wave-1 push at risk (it has been running against a full disk; its resume data has not saved cleanly since Nov 27). No other deletions are authorized by this lane.

## Step 2b — WAVE-1 MONITOR (running)
- Bannon push live: branch muse/lane1-bf100-wave1, chunk 5/25 (727 files, 416.9 MB; 600/727 blobs uploaded at last check 01:00 UTC), then repeated 2460s sleeps on low rate budget. API quota resets 01:36 UTC.
- Wave-1 PRs do NOT exist yet (lane1-push-cak.sh creates the PR at the end of the push, after all chunks; then the WWE-2k-repo push runs).
- Watch: cron `bf51-wave1-watch` every 30 min runs ~/workspace/bf51-torrent/wave1-check.sh, logging to ~/workspace/bf51-torrent/wave1-watch.log. It reports to the Bannon chat only when both PRs show merged=true (writes WAVE1-LANDED) or when the 07:00 UTC deadline passes without landing (writes WAVE1-TIMEOUT).
- After the deadline, if not landed: stop waiting, delete nothing, report.

## Step 2c — CLEANUP (pending wave-1 landed in BOTH repos)
Delete ONLY: bf100 CAK (~21G) + pushed wave-1 files (~11G) on the VM. Verify ≥15 GB free after.

## Step 3 — BF51 DOWNLOAD (pending disk)
Resume torrent 941c3f0d… in qBittorrent-2k: bakedfile51.cak Normal, all other files Do Not Download, force recheck, start. Lands at /data/2k/downloads/2k26/WWE 2K26/bakedfile51.cak. Verify piece hashes. Swarm was 0 confirmed seeders at prep — may stall; leave running and report honestly. Never Steam.
