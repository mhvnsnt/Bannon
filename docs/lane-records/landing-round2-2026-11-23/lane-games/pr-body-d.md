Landing round 2, games lane — Branch D (arcade half, smallest first).

2 files, pure research + record-keeping, no binaries:

- `arcade/research/ps2/play-ps2-orig.html` — the original PS2 player page from
  the koc2-disk-decision workdir, preserved as research (the deployed
  `arcade/play-ps2.html` on this branch is byte-identical to the repo copy and
  needed no landing).
- `arcade/emulatorjs/VERSION.md` — adds a 4.3.0-pre record: prerelease archive
  `4.3.0-pre.7z` (272,494,929 bytes, SHA-256 `0949d75f…d3effd`) on local disk,
  unevaluated. The blob itself stays off GitHub per the VERSION.md policy;
  this commit records that it exists.

Base: `muse/wrestling-arcade` @ 695868bd7f (re-checked at push time).
Verified: both files blob-SHA-checked against the PR files endpoint.
Not merged — coordinator merges.
