# Bannon upgrade program — sweep index

Leftover work from the Bannon web-upgrade program (2026-11-20), swept
into the repo by the disk-clear lane. The game code itself (bricks, clips,
models) landed via PRs #150–#163; this sweep holds the coordinator notes,
capture/harness scripts, and evidence (frames, sheets, renders, reels)
that those PRs did not carry.

## Where things landed

- Coordinator notes + logs: `docs/upgrade-program/` (NOTES.md is the master
  record of the whole program)
- Capture / harness scripts: `tools/harness/` (capture_*.cjs, feel_*.cjs,
  probe_*.cjs, diag.cjs, check_inline_scripts.py)
- Converter analysis: `tools/aki/analysis/` (probe_axes.py,
  probe_relative.py, v3_regression.py, v3alpha.py)
- Deploy scripts: `tools/hosting/` (redeploy-deploy.sh, redeploy-merge.sh)
- Push-helper scripts: `tools/sweep/` (the lanes' Git Data API push method)
- Model sources helper: `tools/models/apply_model_sources.py`
- Physics licenses: `docs/physics-pullin/licenses/`
- Handoffs: `docs/handoff/web-upgrade-{feelvideo,redeploy}.md`,
  `docs/handoff/web-upgrade-exertion-d-BRIEF.md` (brief only — the lane
  never ran)

## Evidence (per lane, dated)

- `docs/evidence/program_2026-11-20/` — coordinator visuals (boot-fail,
  feel-video verification, VM captures, playtest reports)
- `docs/evidence/easymoves_2026-11-20/` — easy-moves v2 frames, sheets,
  renders, frame verdicts
- `docs/evidence/converterv3_2026-11-20/` — converter v3 evidence frames
  (rounds 1 + 2), frame verdicts
- `docs/evidence/feelvideo_2026-11-20/` — game-feel video reels (webm),
  frames, verification
- `docs/evidence/variants_2026-11-20/` — variant chokeslam run frames
  (runs 3–8)
- `docs/evidence/exertion_phase01_2026-11-19/` — exertion phase-01 mid-lift
  frames (joins the strips from PR #160)
- `docs/evidence/exertion_phase04_2026-11-20/` — exertion phase-04 gates +
  frames
- `docs/evidence/retargetfix_gore_2026-11-20/` — retarget-fix gore frames
- `docs/evidence/ropefix_2026-11-19/` — rope-fix run evidence
- `docs/evidence/gamefeel_2026-11-20/` — game-feel gate runs + reports
- `docs/evidence/redeploy_2026-11-20/` — redeploy evidence
- `docs/evidence/theory-model_2026-11-20/` — Theory model before/after
  renders + rig log

Branch: `muse/sweep-upgrade-lanes`. PR vs `muse/web-upgrade`.
