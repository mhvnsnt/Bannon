Hidden sweep-staging work files (round-3 survey S1, group H1) — 30 files / 385 KB from `.sweep-staging/` + `.mega-staging/`, landed under `docs/sweep-staging/` (new dir, verified absent on the base).

Contents: sweep-compare WORKLOGs (KoC2, Toukon, VPW2 remote worklogs + Toukon rebuild script), snapshot-push driver tooling (driver.py, fetch_remote.py, push_binary.py, push_png.py, stage.py, verify.py, watchdog.sh, driver-state.json), deletion manifests + records (godwithin, moveset-fill), snapshot-sync state + path lists (joemashups-pull, moveset-creator-v2 b1/b2, terabox-2k-move), MEGA evidence (dl_mega_file.py helper, apt-megatools install log, mega-jebus download log).

NOT included: `.mega-staging/mega-breezus.log` — HELD by coordinator decision (contains a mega.nz share URL with a `#`-key fragment = access credential; secrets never land). The 31 staging copies of teardown/creator content were already in the repo (byte-identical blobs, verified by S1) and are not re-pushed.

Source: round-3 survey S1 manifest + plan (`survey/round3/hidden/`). Read-only survey; this PR is the landing.
