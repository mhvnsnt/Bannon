# VM sweep round 2 — verify-harness evidence (Lane C)

Landed 2026-11-22 from the Oracle VM (`bannon-oracle-vm`) by Disk Cleanup
Lane C (re-run). These are the scripts, logs, reports and screenshots of
finished verification lanes whose workdirs sat on the VM disk. The VM copies
were deleted only after this PR's blobs were verified on origin
(clear-after-verified).

## What's here

- `movement-probe/` — freeze-repro harness: `freeze-repro*.cjs` (15 variants),
  `probe2-knockdown.cjs`, `rapier-api-probe.cjs`, `repro-nan.cjs`, and the
  `repro/` run evidence (JSONs, logs, PNGs). The two capture `.webm` files
  (~59 MB) were NOT landed (regenerable, large) and stay on the VM for now.
- `showcase-match/` — Toxin vs Locomotive showcase capture scripts
  (`showcase_capture.cjs`, `showcase_finish_test.cjs`), capture/finish logs,
  `showcase_report.json`, `finish_report.json`, and evidence PNGs. The two
  showcase `.webm` files (~39 MB) were NOT landed.
- `model-deform-fix/` — deform-gate harness (PR #333 verification): gate +
  measure scripts, logs, and `evidence2/` / `evidence3/` /
  `evidence3-baseline/` PNGs + measure reports.
- `v3-deploy/` — v3 verification harness (`v3_verify.cjs`, logs) and the
  current `evidence/` PNGs + `v3_verify_report.json`. The `evidence_old_*`
  run and the `.webm` captures were NOT landed.
- `physics-reconcile/` — physics-reconciliation harness
  (`verify-reconcile.cjs`, `diag-ar.cjs`, `probe-ar-error.cjs`) plus the
  per-run `recorder.json` / `verify_report.json` / run logs under `repro/`.
  The per-run `frames/` PNGs and `video/` `.webm` files were NOT landed.
- `scale-probe/` — scale probe script (`scale_probe_vm.cjs`), probe logs,
  and `probe-v2/` + `probe-live/` PNGs + `scale_report.json` files.
  The `node_modules/` (Playwright, regenerable) was deleted, not landed.
- `skinning-harness/` — skinning play harness (`play_skinning.cjs`) and the
  `live-m1/` / `live-m2/` / `v2-m1/` skin reports + run logs.

- `preview-clips-harness/` — the harness that verified the 4,831-clip
  preview bank deploy on the VM (`check-clips-vm.js`, `harness-vm.log`,
  `chrome.log`, `shots/`). The `.chrome-profile/` browser cache (~110 MB)
  was deleted, not landed.
- `v91-verify/` — the harness that verified creator v9.1 live
  (`verify91-vm.js`, `verify91-vm.log`, `chrome.log`, `shots/`). The
  `chrome-profile/` browser cache (~48 MB) was deleted, not landed.

## Also in this PR (outside this directory)

- `assets/reference/wwe2k19/arenas/` — six arena manifests from the VM `a1/`
  dir that were missing from the repo (`arena-sheet.csv`,
  `arena-small-meta.json`, `essential-files.txt`, `smallpack-files.txt`,
  `smallpack-pacs.txt`, `logs/index.log`). The `a1/` GLBs, renders and
  JSONs already matched repo blobs byte-for-byte and were deleted as
  verified duplicates.
- `docs/lane-records/toxin-perfected/gates/evidence/run4/toxin-run4-vm.log`
  — the VM's run-4 toxin log (differs from the repo's run-4 log; kept under
  a distinct name). The VM's `playtest_toxin.cjs` was NOT landed: the repo
  version is newer (it documents run 14) and the VM copy is a strict subset
  of it. The seven VM `sting_*_rigged_fixed.glb` files were NOT landed
  either — they are byte-identical to the repo's
  `assets/models/2k26/sting/sting_*.glb` files (same blob SHAs).

## Held on the VM (deliberately not landed, not deleted)

- Capture `.webm` files (movement repro, showcase, v3-deploy, physics
  repro runs) — regenerable recordings, ~330 MB total.
- `test-root/assets/` files whose content differs from the repo (mostly
  `assets/moves/*` JSONs — the repo holds newer versions; the VM copies are
  stale snapshots, not duplicates).
- All live lanes' workdirs, `/data/2k`, `/var/www`, runners, and the
  Nov 21 sweep's own audit records.
