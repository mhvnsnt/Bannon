# Land reports + handoff docs (round 2): 360 files

Round 2 landing, survey lane S4 (hunts + docs). Lands the report/handoff
documentation set — 360 files, ~24.0 MB, pure additions, no existing file
modified. Base `muse/web-upgrade`.

- `docs/claude-handoff-pickup/` (new) — 109 files: 28 web-upgrade handoff
  docs, root handoff docs, western-heart docs, pr-staging, mocap-test
  (MediaPipe pose_landmarker task + test mp4s + scripts/outputs), plus the
  top-level `claude-handoff-commercial-grade.md` + `claude-handoff-merge.md`.
- `docs/research-notes/` (new) — 78 md: product/MPersona research notes
  (16 study dirs). Bannon `docs/` preserves them now; MPersona-repo
  placement is the alternative once MPersona resumes.
- `docs/github-evaluation/` (new) — 5 files (SUMMARY.md + 4 JSONs).
- `docs/gpu-inventory/` (new) — 2 files.
- `docs/predecoded-rule-rollout/` (new) — 131 files: AGENTS template,
  WORKLOG, check scripts, per-repo staging + manifests + `.orig` backups.
- `docs/predone-rule-repos/` (new) — 18 files.
- `docs/sourcing-rule-repos/` (new) — 17 files.

4 commits (pickup / research / predecoded / rest). Every dest was
re-verified absent from the fresh `muse/web-upgrade` tree before pushing
(heads moved during the survey; re-run 2026-11-23 ~12:2x EST); blob SHAs
verified against local files after push (see lane workdir
`landing-round2-2026-11-23/lane-hunts-docs/`).

Not landed here: the 14 stale Nov-22 handoff docs (a fresh-docs phase writes
new ones); MPersona scaffold + manifests (paused — hold); concretedragon-itch
(paused — hold); western-heart-sourcing-rule (already merged via WH PR #1768;
pushing stale copies would revert main).

**Do not merge here** — handoff to the Bannon merge coordinator (web-upgrade
merges belong to the coordinator, same as round 1).
