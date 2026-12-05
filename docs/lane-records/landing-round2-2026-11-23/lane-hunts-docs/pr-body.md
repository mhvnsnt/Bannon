# L2 PR bodies (round 2, hunts-docs)

## PR-1 — hunts (#493)

# Land hunts + joemashups docs (round 2): 316 files

Round 2 landing, survey lane S4 (hunts + docs). Lands the model/attire hunt
work product and the joemashups-pull docs — 316 files, ~68.7 MB, pure
additions, no existing file modified. Base `muse/web-upgrade`.

- `docs/hunts/hall-nash-hunt/` (new) — 63 files: Hall/Nash hunt
  (references for Scott Hall, Kevin Nash, Razor Ramon, nash-tna; 3 `.webp`
  reference images). The 3 media-generation `.json` sidecars are skipped
  (runtime artifacts with upload handles).
- `docs/hunts/keychain-liger-hunt/` (new) — 8 files: keychain/Liger hunt
  (7 PWM evidence JSONs + REPORT.md).
- `docs/hunts/newer-models-round2/` (new) — 228 files: newer-models round-2
  hunt (REPORT.md, ws1–ws7 workspaces, references for 10+ wrestlers, 93
  JSONs, 80 JPGs, incl. the WWE2K26-Backporter tool).
- `docs/joemashups-pull/` — 15 small hunt docs (REFRESH md, hunt logs /
  results / scripts / `.sha256` manifests) joining the 4 files already there.
- `docs/joemashups-pull/pwm-free-manifest.tsv` (new, generated) — manifest
  of the 614 pwm-free files (10.34 GiB) + perry-saturn RAR with sha256 for
  every file. The binaries themselves go to the 5TB Google Drive (separate
  job); 21 files exceed GitHub's 100 MB limit.
- `docs/gta-mods-manifest.tsv` (new, generated) — manifest of the 2 GTA5
  ped-mod RARs (27.4 MiB), also Drive-bound.

6 commits (hall-nash / keychain / joemashups+manifests / newer-models x3).
Every dest was re-verified absent from the fresh `muse/web-upgrade` tree
before pushing (heads moved during the survey; re-run 2026-11-23 ~12:2x EST);
blob SHAs verified against local files after push (see lane workdir
`landing-round2-2026-11-23/lane-hunts-docs/`).

Not landed here: the pwm-free / perry-saturn / gta-mods binaries (Drive +
manifest, separate job); the 418 raw headshot/portrait JPGs (repo already
holds better copies — S1 proof); the 8 media-generation `.json` sidecars.

**Do not merge here** — handoff to the Bannon merge coordinator (web-upgrade
merges belong to the coordinator, same as round 1).

## PR-2 — reports (#495)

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

## PR-3 — handoff records (#496)

# Land PR #359 push records (round 2): 12 files

Round 2 landing, survey lane S4 (hunts + docs). Lands the push record for
merged PR #359 (creator renders) — 12 files, ~0.1 MB, pure additions, no
existing file modified. Base `muse/wrestling-arcade`.

- `docs/handoffs/push-record-359/` (new) — PUSH-REPORT.md, 4 push scripts
  (chunk/decode-all/push_driver/stage_push), push-state.json,
  stage-report.json, 4 batch `.paths` files, snapshot-sync JSON.

1 commit. Every dest was re-verified absent from the fresh
`muse/wrestling-arcade` tree before pushing; blob SHAs verified against
local files after push (see lane workdir
`landing-round2-2026-11-23/lane-hunts-docs/`).

Not landed here: the 418 raw headshot/portrait JPGs (repo already holds
better copies — S1 proof: 196 byte-identical, 222 lower-quality re-encodes);
the 14 stale Nov-22 handoff docs (a fresh-docs phase writes new ones);
`repo_styles.css` — verified byte-identical to the repo's
`moveset-creator/app/styles.css` (blob `9ce7bdfa9a…`), so there is nothing
to land.

**Do not merge here** — report back to the round-2 coordinator, who merges
after checking.

## STAGED, NOT PUSHED — moves-grok (queued for next window)

# Land expanded-moves-pull + grok-declined-items (round 2): 2,007 files

Round 2 landing, survey lane S4 (hunts + docs). Lands the expanded-moves
research pull and the grok-declined work product — 2,007 files, ~110.8 MB,
pure additions, no existing file modified. Base `muse/web-upgrade`.

- `docs/expanded-moves-pull/` (new) — 754 files: DefJam / Urban Reign / AKI /
  Backyard Wrestling decomp sources + notes, with PROVENANCE.md + SHA256SUMS.
  Contains GPL-3.0 code (`thiagordsfx/urban-reign-recomp`,
  `jcsix694/def-jam-vendetta-recomp`) alongside MIT sources; repo is private
  with no distribution — landed with LICENSE files + PROVENANCE.md intact,
  GPL parts segregated as they already are (decision item D4, land as-is).
- `docs/grok-declined-items/` (new) — 1,253 files: lane-jp-sourcing (VPWStudio
  C#, vpw2-decomp asm, menubg/vpw2romid/vpwspal tools), lane-2k staging
  (push2–6), lane-multisource indexes. The "declined" label's meaning is
  unverified (no README explains it); the content is real work product and
  Mars ordered everything landed (decision item D5, land as-is).

16 commits (expanded x6 / grok x10). Every dest was re-verified absent from
the fresh `muse/web-upgrade` tree before pushing; blob SHAs verified against
local files after push (see lane workdir
`landing-round2-2026-11-23/lane-hunts-docs/`, batches `m-*.tsv`).

**Do not merge here** — handoff to the Bannon merge coordinator (web-upgrade
merges belong to the coordinator, same as round 1).
