# Lane records — disk-cleanup-round2, Lane B (local survey + landings)

Collected 2026-11-22 by the disk-cleanup-round2 Lane B sweep. These are the
small unique records (reports, manifests, push records, evidence renders,
lane tooling) from finished local workdirs whose bulk was verified in-repo
and deleted from disk. Each subdirectory is one source lane/workdir.

## Contents

| dir | source | what's here |
|---|---|---|
| `2k26-models/` | `bannon-2k26-models/` | LANDING.md, WORKLOG.md, docs/2K26-MODELS.md, renders, the 10 mcd-pull files NOT in any repo (meta manifests + AuroraForge fixtures/tool JS). The 316 other mcd-pull files are on `muse/2k26-raw` under `2k26-raw/extracted/2k26-subsets/`. |
| `reconvert-119/` | `bannon-2k26-boltin/reconvert-119/` | 9 spot-check renders + reconvert/build_payload/gate scripts + PIPELINE_GATE.md + jobs.json from PR #211 (119 GLBs, UV un-flip). |
| `batch-a/` | `bannon-pull-batch-a/` | REPORT.md, texture/verify-gate reports, 28 renders, converter + verify scripts, STATUS.md, PR body, download manifest. Models in repo via merged PR #308. |
| `dlc/` | `bannon-dlc-personas/` | PUSH_RECORDs for PR #309 (retro AJ) + #289 (DLC movesets), 8 AJ renders, convert tools, wiring script, DLC inventory. Models + movesets in repo. |
| `sdb/` | `bannon-sdb-namepass/` | Resolved-key JSONs (resolved_keys, verified_keys, DCS dialogue/play rows, key resolution), pipeline scripts, PR body. The named CAW catalog is in the repo; these resolution intermediates were not. |
| `gta/` | `bannon-gta-convert/` | 3 conversion reports + graft wiring (gen_model_wiring_221.py, model_sources_221.json). Graft GLBs in repo via PR #239/#308. |
| `hunt-72/` | `bannon-hunt-72/` | COORDINATOR.md + per-batch REPORTs/manifests/PR bodies/evidence. Models in repo via merged PRs #293/#295/#310/#311/#313/#314. `batch-d2/raja_ascendant_nakamura_fullcolor.glb` is the un-reskinned KoC2 Nakamura source for the Raja blue-Krishna re-skin (kept for reference per the D2 STATUS.md; not in any PR). |
| `nxt/` | `bannon-nxt-hunt/` | LANDING-RECORD.md, batch manifests (b1–b4.tsv), blob state, mcd.diff, 62 eye-check renders, 28 lane scripts incl. `repair_yobj_skin.py` (pass-3 skin repair). Models in repo via merged PR #296. |
| `canon-alias/` | `bannon-canon-alias/` | PR body, harness/verify outputs, gitleaks report. |
| `auto-rig/` | `bannon-auto-rig/` | PIPELINE.md, TOOL.md, UNIVERSAL_RIG_NOTE.md, transfer/validate/pose/render scripts, 10 evidence renders, pip freeze. Rigged outputs in repo via PR #207. |

## Deletion record

The sweep's per-file deletion log (with byte counts) lives in the lane
workdir, not in this repo. Bytes freed by Lane B are recorded in
`~/workspace/disk-cleanup-round2/lane-b-local/REPORT.md` and
`delete-log.tsv` on the sweep VM.
