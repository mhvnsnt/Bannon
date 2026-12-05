## Owner instruction (verbatim quote)

> "get EVERYTHING to the repos, pushed AND merged, everything on all computers merged cleanly into main, nothing held hostage anywhere in any file, plus handoff documents for all the other agents working on stuff."

Mars's land-everything round 2 order, 2026-11-23 ~10:57 EST (sent to both chats). This PR is the arcade half's games lane, Branch B: KoC2 / VPW2 / No Mercy / Toukon teardown work products to western-heart `main`.

## Method the owner specified

Survey the local workdirs against the repo trees, land everything landable via the Data API only (api_push.py + PAT), new branch, sequential pushes, batches at most about 3 MB escaped, verify every file on origin by blob SHA before opening the PR, never delete anything from any computer.

## Method actually used

Survey the local workdirs against the repo trees, land everything landable via the Data API only (api_push.py + PAT), new branch, sequential pushes, batches at most about 3 MB escaped, verify every file on origin by blob SHA before opening the PR, never delete anything from any computer.

## Deviations (none / list, each with owner approval link)

None

## Proof (paths to files, frames, test output)

`https://github.com/mhvnsnt/western-heart/pull/1854`
`32b3c976967a7521a331bb03b5e6a2840da3ad5c`
`fa9ff8e13decc073de3bb9cb2d9f23d65ad6b58e`
`8ce54ca3aa01cfe6d49f652fbe186cccc46aa8d7`
`2b8fea93a9d177b701428de26fb2bfcb0a64b3e4`
`2a75fc2214c67bcd222e63d37853b8d121c687a8`
`92a31a72712ca9581e2ed7350d5150000d9677ed`

## Self-check: I verified the result against the literal instruction

- [x] I verified the result against the literal instruction: all 780 files blob-SHA-checked against the PR files endpoint on origin (780/780 match, 0 missing, 0 mismatches); base head re-checked at push time; nothing deleted anywhere; the 13 Drive-bound big binaries (718 MB) and the 7,520 content-free dangling symlinks were excluded per the plan, not dropped silently.

## Landing record

Landing round 2, games lane — Branch B (teardown work products).

780 files, 132.1 MB, under `teardown/` on western-heart `main`:

- `teardown/king-of-colosseum-2/disk-decision/` (390) — disk-decision batches,
  reports, inventories (structure preserved).
- `teardown/king-of-colosseum-2/english/` (226) — KoC2 English tools, data,
  docs, work products, sources (incl. kactusken v0.2 zip, built `-en`/`-fw`/`-f`
  bins, 138 PCSX2 QA shots, logs). Complements the raw ISO branch (`muse/koc2-raw`,
  PR #1814) with no path conflicts.
- `teardown/king-of-colosseum-2/bodytex-map/` (84) and `download-link/` (1).
- `teardown/virtual-pro-wrestling-2/english-complete/work/` (50) — beta3-text,
  still-jp, clean-text (incl. `0068.txt` preserved as a work copy; the repo's
  `text/0068.txt` is untouched), beta3 bins + survey.
- `teardown/wwf-no-mercy/tools/` + `misc/` (19) — 3 tool updates + 3 new `wh_`
  variants + inventories/checks. The 3 updates are one-line ROM-path changes
  each (hardcoded relative path → `NOMERCY_ROM` env var); local Nov 19 is
  newer than the repo's Oct 19/24 versions — diff verified before landing.
- `teardown/toukon-retsuden/work/nav5-*.png` (10) — proof shots.

NOT included: 13 Drive-bound big binaries (718 MB — patched AFS builds, PS2
BIOS, VPW2/No Mercy ROMs + zips) go to Drive + manifest, not GitHub. The
7,520 dangling symlinks in the moveside workdir carry no content and were
skipped. No deletions.

Base: `main` @ 38b0b4de68 (re-checked at push time).
Verified: all 780 files blob-SHA-checked against the PR files endpoint.
Not merged — coordinator merges.
