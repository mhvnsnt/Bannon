# Probe evidence — 2026-11-19 / 2026-11-20

Loose probe scripts and run logs from the exertion / delivery / rope
verification work of 2026-11-19–20, swept off local disk by the repo sweep
(2026-11-20). The scripts live in `tools/harness/`; this directory holds
their run output.

## Scripts (in `tools/harness/`)

| Script | What it probes |
|---|---|
| `deliver_probe.cjs` | What interrupts a delivery: instruments `grappleDeliver` + `playerAttack` + `_releaseSlam`, polls attacker state through a `deliver_fresh` fixture. |
| `input_diag.cjs` | Why the probe's G press never locked up (probe 9): wrapper installed? synthetic keydown reach the handler? CDP keyboard? direct `playerAttack('grab')`? |
| `iframe_timing.cjs` | Frontend-verify Phase B race: does the iframe match go live before the first HUD heartbeat, and does having the ropes built change the timing? Scratch diagnostic. |

## Run output (this directory)

- `deliver_probe.json` / `deliver_probe.log` / `deliver_probe_stdout.log` —
  final deliver-probe run, 2026-11-20 ~07:26.
- `deliver_probe_r14.json` / `r15` / `r16` — earlier deliver-probe runs
  (~07:23–07:26).
- `exertion_b3.log` … `exertion_b7.log` — exertion-truth gate runs
  (EXERT vs LIFTPHYS block identity, K-table and shared-function checks),
  2026-11-20 07:38–08:24.
- `exertion_visual.log` — exertion visual run, 2026-11-20 08:39.
- `lift_truth.log` — lift-truth run (STICK_UP vs GOLEM, clean FALLAWAY_SLAM
  delivery), 2026-11-20 08:30. (The `lift_truth.cjs` harness itself is
  already in `tools/harness/`; the matching `lift_truth.json` is in
  `docs/evidence/struggle_botch_lifts_2026-11-19/`.)
- `iframe_timing.log` — 4 iframe-timing iterations, 2026-11-19 21:56
  (firstHud ~35–52s, verdicts FAIL/n/a — the Phase B race reproduced).
- `rope_probe_fixed_run2.log` — rope probe, fixed run 2, 2026-11-19 22:01
  (Rapier ready at 14.7s, 12 ropes / 108 bodies built).

Related evidence from the same program lives in
`docs/evidence/exertion_phase01_2026-11-19/`,
`docs/evidence/exertion_phase04_2026-11-20/`, and
`docs/evidence/ropefix_2026-11-19/` (see the upgrade-lanes sweep).
