Landing round 2, games lane — Branch A (moveside + godwithin + UVPW).

3,700 files, 217.3 MB, pure additions except one 0-byte fix (below):

- `assets/moves/vpw2-koc2/source/anim-side-by-side/` (2,948) — VPW2/KoC2
  moveside clips, renders, work + proof docs, plus `source/work/koc2-rosterdb.json`.
- `docs/godwithin-sources/we-devilwithin/` (271) and
  `docs/godwithin-sources/sources/mdickie/{sourcecodes,archives,guides}/` +
  `sources/bethesda/xedit-dist/` (119).
- `docs/evidence/vm-sweep-2026-11-21/ps2test/` (30) — PS2 nav test PNGs,
  including the nav2-B-circle fix: the repo blob is 0 bytes, local has the
  real image.
- `docs/northstars/UVPW_DESIGN.md` + `docs/northstars/sources/uvpw/` (216).
- `docs/2k26-newer-models/` (32), `tools/pac-toolchain/{ooz,yukesbpe}/` (71),
  `tools/godwithin-we-dw/landing-record/` (8).
- `assets/moves/wmxix-{specials-99,dedupe-note,animations-FORMAT}.md`,
  `assets/creation/wmxix-caw-note.md`, `tools/gh_list.py` (5).

NOT included: 7,520 dangling symlinks (no content, reproducible from the
koc2-raw KC2FIRE archive) — skipped. Bannon-side 2K26 files (3.06 GB) are
Bannon's half, not this lane. Drive-bound big binaries go to Drive.

Base: `muse/web-upgrade` @ 92c598262e (re-checked at push time; redirected from `main`
by coordinator decision — web-upgrade holds the fullest `assets/moves/`, and
a 3,700-file direct-to-main PR would collide with sweep-5's main sequencing;
content flows to main via sweep 5).
Verified: all 3,700 files blob-SHA-checked against the PR files endpoint.
Not merged — handed to the Bannon merge coordinator.
