Round-3 fight/move proof + mechanics evidence (survey S3, groups FM-1 + MS-1) — 39 files / 0.36 MB, pure additions. Hand to the Bannon sweep (web-upgrade rule).

Contents:
- `docs/evidence/fight-move-proof/v13/` — lane-proof evidence (HANDOFF/LOG, verify/race/probe scripts + logs, diffs/, dense-series.json).
- `docs/evidence/fight-move-proof/v14/` — lane-proof-v14 evidence (HANDOFF/LOG, PREVIEW_CLIPS-v14.md, verify-v14*.js + logs, diffs/).
- `docs/evidence/fight-move-proof/HANDOFF.md` + `FIGHT-MOVE-LOG.md` — program checkpoint + log (snapshot; program still running, final version lands at completion).
- `docs/2k26-mechanics/` — lane-mechanics supporting files (HANDOFF.md, LOG.md, gh_read.py, jsfb_walk.py) alongside the landed spec (#528).
- `assets/moves/vpw2-koc2/source/sources/{aki,koc2}/SOURCES.md` (MS-1) — the two local-authored provenance maps for the vendored sources.

Deconfliction (one file lands in exactly ONE PR): S3's FM-1 set was 80 files; 43 of them are proof shots S2's images manifest marks LAND — those land in the round-3 images arcade PR (`moveset-creator/shots/fight-move/`) instead, so they are excluded here by manifest join on source path. 80 - 43 + 2 (MS-1) = 39.

Exclusions already applied (S3): v11/v12 SUPERSEDED files (15, incl. `verify-v12.js` — the 15th v11/v12-named file: 6 top-level + 8 shots-v12 + the verify script), v10 base dupes (3), deploy dupes (6), app/index dupes of #526/#527 (4), `pair_4022.json` dupe of #529 (1), `api-reads/` repo copies (33), run-log junk (2), 14 local-dupe shots (S2 content-hash de-dup).

Source: round-3 survey S3 manifest + plan (`survey/round3/remainder/`) joined against S2's images manifest (`survey/round3/images/`). All dests verified absent on the base head at push time.
