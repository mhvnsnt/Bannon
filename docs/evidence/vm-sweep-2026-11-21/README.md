# VM sweep C2 — evidence landed 2026-11-21

Oracle VM (`bannon-oracle-vm`, 132.145.194.139) disk sweep, Lane C2.
Mars's order 2026-11-21 ~09:01: everything on disk into its repo, then clear the disk.
Base: `muse/web-upgrade`. All files below were moved verbatim from the VM home directory
(same-filesystem renames into this branch, then pushed; VM originals deleted after
origin verification). `node_modules/` trees were NOT landed (reinstallable).

- `converterv3/` (106M) — Converter v3.1 capture evidence: `frames/` + `frames_v31/`
  (render frames), `stage/` (AKI clip JSONs + capture script), `v2clips_backup/`, capture logs.
- `feelvideo/` (82M) — Game-feel capture evidence: feel on/off videos + frames,
  `deliver/` (final reels), capture scripts (`feel_capture*.cjs`, `diag.cjs`, `probe_fps.cjs`), logs.
- `easymoves-stage/` (74M) — Easy-moves staging capture: `frames/` + capture script + logs.
- `deploy-harness/` (18M, node_modules excluded) — Deploy verify scripts
  (`deploy_verify_*.cjs`, `select_probe.cjs`) + `evidence/` + `evidence-live/` (screenshots, webm, repro reports).
- `deploy-v2-harness/` (14M) — `evidence/` (9 files; byte-identical to the copy in the
  local `bannon-deploy-v2` workdir — this is the single repo copy) + `evidence-select/`
  (real-select screenshots + `select_report.json`).
- `ps2test/` (~4M, node_modules excluded) — PS2/PSP emulator-hub test screenshots,
  run JSONs, diag scripts (`ps2-test.js`, `psp-test.js`, `input-diag*.js`).
- `gamefeel-verify/` — 3 gamefeel verification renders from `~/workspace/`
  (`bannon-upgrade-physicspull-verify/visuals/`). Note: `~/workspace/.pw-tmp/` belongs to
  a live playtest lane and was NOT touched.
- `BANNON_v150.html.ropefix` (4.2M) — Rope-fix variant of the deployed game. Its blob
  (`afecff1e…`) is on NEITHER `muse/web-upgrade` nor `main`, so it is landed here.
  The sibling `BANNON_v150.html.run8-backup` was NOT landed: its blob (`593e7966…`)
  is already `BANNON_v150.html` on `muse/web-upgrade` — it was deleted from the VM as a dupe.
- `vm-home-loose/` (~1M) — Loose scripts/docs/logs from the VM home dir: deploy + redeploy
  scripts, probe scripts, `fetch-list.json` (repo fetch manifest), `redeploy-handoff-web-upgrade.md`,
  `revert_e1e4.py`, `steam-login.sh` (prompts for credentials interactively; stores none —
  verified by reading before landing), `fetch_on_vm.py`, `pull-emulatorjs.sh`, capture/A-B logs.

Not in this PR (separate C2 branches/PRs): `s4tools` Gang Beasts research + push-driver
snapshots (`muse/vm-sweep-c2-research-2026-11-21`); `ppp-visuals` (physics-playground-pwa repo).
Deleted from the VM without landing (verified dupes / reinstallable / empty):
`mega-downloads/` (Scott Hall rar — sha256 matches verified local copy),
`mega-edge/` (Andre Chase — all 33 files sha256-match the local copy),
`~/DepotDownloader` (76M binary — sha256-identical to `~/depotdownloader/DepotDownloader`, kept),
`node_modules/` x3, `steam-downloads/`, `trump-fetch/` (empty/markers only).
`/data/steam` (empty) could NOT be removed: `/data` is root-owned, ubuntu has no write
permission there — needs root/sudo or leaving it (8K).
