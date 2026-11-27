# STEER — 3 more PRs for sweep 2 (2026-11-22 ~15:45)

The disk-cleanup sweep finished (~15:43, freed 34.72 GB logical) and
landed 3 NEW PRs vs muse/web-upgrade, all open + mergeable. ADD THEM TO
YOUR QUEUE (after the 9 open PRs + the wave-2 audit push if the queue is
hot; they are records/landing PRs, not urgent):

- #379 — disk-cleanup landing, 107 files
- #381 — disk-cleanup landing, 196 files
- #383 — disk-cleanup landing, 36 files

(#372, 335 files, is already in your queue from the original 9.)

NOTE: the cleanup lane's Lane C (Oracle VM) was BLOCKED — VM unreachable
(12 SSH attempts failed, MaxStartups once). Nothing was surveyed or
deleted on the VM. Do not retry SSH loops; the camera resume lane owns
VM work and reports separately.

The cleanup also left HELD items needing decisions (not yours): Downloads
~3.9 GB (needs a landing lane, not deletion), crowd/bannon-repo/ ~2.4 GB
(28 uncommitted files match NO repo tree), moveset-variants/movesets-run4/
108 MB (push approval-blocked), showcase-match/ ~275 MB (flag-blocked),
binary-retry resume (30 batches, ~84 MB — needs Mars present + ~30–35
approval cards), preview-clips landing kit (4,831 files / 1.43 GB, ~5,000
API calls — run when the rate limit is healthy). Full report:
~/workspace/disk-cleanup-round2/REPORT.md.
