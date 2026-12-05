Round-3 Muse spaces landing (surveys S3 SP-1 + S1 H2, one PR) — 325 files / 61.3 MB, pure additions, mirrored layout at repo root.

Contents:
- SP-1: the 9 spaces' non-hidden content (197) -> `ts-spaces/<name>/` — built interactive web apps + definitions (index.html + space.json + icon.webp + AGENTS.md x9) + `audits/` QA evidence (160 files / 55.3 MB of per-build screenshots + logs).
- SP-1: version history (80) -> `space-versions/<name>/` — v1/v2/v3/live + digests.json x9 spaces (Muse-platform versions; git has no copy).
- H2: harness state (45) -> `ts-spaces/<name>/.harness/` — build/audit JSONs (5 per space x 9), meaningful only adjacent to the spaces they describe.
- H2: voices (3) -> `voices/` — voice-pick history + greeting/preview-line configs (voice IDs + descriptions + hashes only, no secrets).

NOT included (coordinator decision D8, SKIP — regenerable previews):
- `space_data/*/.previews/` (57 files: 48 preview images + 9 `current.json` pointers — this lane reconciled the 9-file delta by manifest row; all 9 are generated pointers, no non-generated config among them).
- `avatars/.frames/` + `.thumbnails/` (14 files).
- `.space-build*` build output (regenerable) and the 9 `probe-ui/sock` Unix sockets (not files).

Note: S1's hidden manifest truncates the `.harness` src/dest paths (space-name prefix cut off); this lane built H2 from a disk walk and cross-checked the count against S1's rows (45 LAND) and the plan's "5 per space x 9 spaces" structure.

Home verdict (coordinator D1/D2, confirmed by S3): Bannon `muse/wrestling-arcade`, mirrored layout. Sources: round-3 surveys S3 (`survey/round3/remainder/`) + S1 (`survey/round3/hidden/`). All dests verified absent on the base head at push time.
