Landing round 2, games lane — Branch C (2K26 hunt + arena extraction).

280 files, 16.7 MB, pure additions:

- `docs/2k26-preextracted-hunt/` (228) — hunt report + docs, HUNT-*.sha256
  manifests, scripts, `raw/` PWM dumps.
- `2k26-raw/extracted/2k26/arena-defs/` (32 `.jsfb` + walk json) and
  `docs/2k26-arena-extraction/` (20) — arena definition extraction report,
  scripts, renders, logs.

NOT included (Bannon side's half, flagged in the survey, not planned here):
the 197 Bannon-side files (3.06 GB: `downloads/` mod packs + `extracted/`
`.mcd`/`.dds`) — those go through Bannon's own landing.

Base: `muse/web-upgrade` @ 37b41ee993 (re-checked at push time).
Verified: all 280 files blob-SHA-checked against the PR files endpoint.
Not merged — handed to the Bannon merge coordinator.
