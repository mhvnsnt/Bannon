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
