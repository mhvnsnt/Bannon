Round-3 preview-clips tooling landing (survey S3, group PC-4) — 380 files / 52.3 MB, pure additions under new dir `tools/preview-clips/`.

Contents:
- Top-level jobs/scripts/docs (60) — jobs-*.json batches, build/validate/convert drivers, DEPLOY-FULL-BANK.md, PIPELINE-NOTES.md, SEQUENCING.md.
- `maps/` (19) — equivalence + move maps (koc2/vpw2/k26/nm) + builders.
- `manifests/` (3) — vpw2 bank membership / first-batch / full-bank JSON.
- `export/` (11) — export/convert scripts (koc2/vpw2 to Bannon, Blender render, preview assembly).
- `expanded-survey/` (2) — FEASIBILITY.md + orl_survey.py.
- `pins/` (285) — pin pipeline work product (converted/ 126, intermediates/ 54, pin-intermediates/ 79, logs/ 10, scripts + jobs + manifests). Pins is FINISHED (2026-11-21, 79 pins built, 0 blocked) — not an active pipeline; no writes since Nov 21 23:52.

NOT in this PR (deconfliction — one file lands in exactly ONE PR):
- The 15 `shots*` verification screenshots — they land in the round-3 images arcade PR (`moveset-creator/shots/preview-clips/`) instead of here. S3's PC-4 set was 395; this PR is 395 - 15 = 380.
- `check-clips-vm.js` — already in Bannon at `docs/evidence/vm-sweep-2026-11-22-round2/preview-clips-harness/` (blob-identical, re-verified against the fresh base head); not re-pushed.
- The 3 solid-black failed captures in `shots/` (SKIP, no evidence value) and `__pycache__` / `.pyc` files (never land).

Source: round-3 survey S3 manifest + plan (`survey/round3/remainder/`). All dests verified absent on the base head at push time.
