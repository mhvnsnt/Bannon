# VM Sweep Lane B Round 3 — DONE (2026-11-21 ~18:05Z)

## Step 1 — Deletion accounting: COMPLETE, all ~1.82G accounted, zero unaccounted
(Details in final report. Evidence in evidence-r2/ + /home/ubuntu/vm-sweep-laneB/.)

## Step 2 — Pushes: ALL 6 JOBS DONE, 33 batches, all verified on origin, all sources deleted

| Job | Branch | Tip | PR | Deleted from VM |
|---|---|---|---|---|
| kocred (afs.py + pak.py) | muse/koc2 | 083ea360e0c0 | #1770 (pre-existing) | 31,947 B |
| vpw2 (.z64 + README) | muse/vpw2-english-complete | 24396838fa70 | #1784 (pre-existing) | 33,554,432 B |
| vpw2-readmefix | muse/vpw2-english-complete | 1340454affbe | #1784 | — (same dir) |
| wmxix (7 batches) | muse/vm-sweep-wmxix-2026-11-21 | be0803cd2ab0 | #1817 (created this lane) | 1,473,011,285 B |
| toukon (5 batches) | muse/toukon-english | 4fad2a8d9ed9 | #1783 (pre-existing) | 1,072,027,256 B |
| tna (18 batches) | muse/vm-sweep-tna-2026-11-21 | 56c358a910aa | #1818 (created this lane) | 3,516,743,481 B |

PR #1784 body updated (in-flight write landed): notes the .z64 now lives on the branch, superseding its "No ROM is stored in this repo, ever" line.

## Totals
- This lane pushed + deleted: 6,095,368,401 B (~5.68 GiB / ~6.10 GB)
- Prior lane deletions accounted: ~1.82 GB
- Combined off the VM disk: ~7.9 GB
- VM free disk at end: 23G (other lanes still churning)
- Lane workdir cleaned: /home/ubuntu/vm-sweep-laneB/ = 1.1M evidence + logs + scripts; tmux sessions killed; /tmp/fetchtest4+5 probe leftovers removed.
