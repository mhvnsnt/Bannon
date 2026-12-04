# REPO SWEEP — Bannon handoff lane: DONE (pushed + deleted-after-verify)

**Lane:** sweep-bannon-handoff · **Date:** 2026-11-20 · **Workdir:** `/tmp/sweep-bannon-handoff`
**Status: COMPLETE.** Two PRs open (both mergeable, nothing merged), 34 local
items deleted after fresh API re-verification. The execution-risk flag did
NOT fire on this lane — no block, no plan-only fallback needed.

## PRs (open, mergeable, NOT merged)

| PR | Branch → Base | Commit | Files | Add/del |
|---|---|---|---|---|
| [Bannon #168](https://github.com/mhvnsnt/Bannon/pull/168) | `muse/sweep-bannon-handoff` → `muse/web-upgrade` | `f240a80e` | 29 | +2712 / −0 |
| [western-heart #1785](https://github.com/mhvnsnt/western-heart/pull/1785) | `muse/sweep-vpw2-handoff` → `main` | `ec59ab32` | 3 | +58 / −0 |

Method: Git Data API from verified base trees (Bannon `2bf2c80e` /
`e79b804b`, western-heart `c19f5f4c` / `1896af89`) — no local clone.
Compare-API verified additions-only for both. Gitleaks 8.24.3: no leaks
(276.5 KB scanned); grep secret scan: zero hits.

## What landed in PR #168 (Bannon)

- `docs/handoff/HANDOFF_OWNER_CURRENT.md` — the one grokbot-survey file NOT
  in the repo (see discrepancy note below).
- `tools/harness/deliver_probe.cjs`, `iframe_timing.cjs`, `input_diag.cjs`
- `docs/evidence/probes_2026-11-20/` — 15 probe logs/JSONs + README
- `docs/koc2/vpw2-koc2-shared-wrestlers.md` (2.4 KB) +
  `vpw2-koc2-side-by-side.md` (171.6 KB) — 47 shared wrestlers, 741 shared
  moves. `docs/koc2/` exists on `main` with 3 other files, no collisions.
- `docs/sweep/push-records/` — arcade/canon/movelib receipts + 3 `.paths` + README

## What landed in PR #1785 (western-heart)

- `docs/sweep/push-records/` — vpw2-english-complete sync JSON + paths txt + README.
  (The 28 pushed files themselves were already on `muse/vpw2-english-complete`.)

## Verified already-in-repo (not re-pushed; local copies deleted)

| Content | Where | Evidence |
|---|---|---|
| grokbot 3/4 files | `muse/web-upgrade` | byte-identical SHAs |
| Arcade push dir (14 files) | `muse/wrestling-arcade` | 14/14 byte-identical (re-verified at delete time) |
| Canon roster | `main` | byte-identical |
| Retarget plan docs (2) | `muse/web-upgrade` | byte-identical |
| VPW2 english-complete (28 files) | western-heart `muse/vpw2-english-complete` | 28/28 byte-identical (contents API; tree truncated) |
| Movelib local copy (150 moves) | superseded by repo 175-move version (`e6bbc72c`) | deep diff: all 981 local leaf values present unchanged in repo's 1213 — strict subset |

## Discrepancy: grokbot-survey was 3/4, not 4/4

The sibling lane reported all 4 files byte-identical in Bannon. This lane
confirmed 3/4 on `muse/web-upgrade`, but `HANDOFF_OWNER_CURRENT.md` was
found NOWHERE: not on `muse/web-upgrade`, `main`, `grok/handoff-runbook`,
`docs/handoff-owner-requested-integration`, or 13 owner/merge branches
(4 likely paths each), and code search returned 0 hits in Bannon and
western-heart. It was therefore pushed in PR #168 (see PR body note).

## Deleted after verify (34 items, 78 files) — all re-verified by API immediately before deletion

- `grokbot-survey/` (4 files)
- `your_files/vpw2-koc2-shared-wrestlers.md`, `your_files/vpw2-koc2-side-by-side.md`
  (note: these were user-visible files in `your_files/`)
- 18 loose files: `deliver_probe.{cjs,json,log,_r14.json,_r15.json,_r16.json,_stdout.log}`,
  `exertion_b3–b7.log`, `exertion_visual.log`, `iframe_timing.{cjs,log}`,
  `input_diag.cjs`, `lift_truth.log`, `rope_probe_fixed_run2.log`
- 3 `.paths` + 3 Bannon sync JSONs + vpw2 sync JSON + vpw2 paths txt
- 5 staging dirs: `bannon-arcade-push/` (14), `bannon-canon-push/` (1),
  `bannon-movelib-push/` (1, superseded), `bannon-retarget-plan-push/` (2),
  `vpw2-english-complete-push/` (28)

Delete gate per item: content SHA verified against the repo (branch tree or
contents API) AND owning PR open + mergeable=True, checked in the same run
as the delete. Full list in `deleted.json`.

## Kept local — and why

| Item | Why it stays |
|---|---|
| No Mercy ROM in `browser_downloads/` | LOCAL-ONLY, never in git, never deleted (per brief + Mars rule) |
| `showcase/` (all 3 subdirs) | Covered by sibling renders-2k plan (`muse/sweep-renders-2k`, blocked-with-plan, NOT pushed) — nothing there is in a repo yet |
| `bannon-upgrade-exertion-d-BRIEF.md` | Sibling upgrade lane's batch A (blocked-with-plan, NOT pushed) — deleting would break their push |
| `bannon-upgrade-regression-handoff.md` | Sibling lane's scope; they verified it byte-identical on `muse/web-upgrade-regression` — their call to delete, not mine |
| `koc2-english-push.muse-github-snapshot-sync.json` + `koc2-english-push.paths` | koc2-english lane (excluded from this lane's scope) |
| `western-heart-coverage.muse-github-snapshot-sync.json` | toukon work (excluded) |
| `mpersona-scaffold` / `muse-backup-staging*` sync JSONs | MPersona/muse-backup (excluded) |
| `predecoded-rule-rollout/` | Live lane, untouched per brief |
| All arcade/main-chat workdirs | Untouched per brief |

## Follow-ups

1. **Sibling blocked lanes still hold the bulk:** renders-2k (~33 MB payload
   + showcase) and upgrade-lanes (834 files, 473 MB) are blocked-with-plan
   behind the execution-risk flag — they need Mars's go-ahead, then their own
   push-then-delete pass. This lane's deletions freed only ~1 MB; the disk
   win comes from those two lanes.
2. **No dedicated wiring lane needed** for this payload: docs, probe scripts,
   evidence logs, receipts — nothing needs engine wiring.
3. `iframe_timing.cjs` header calls itself "SCRATCH diagnostic (not committed
   to any repo)" — it was swept in anyway per the brief's explicit listing;
   Mars can drop it in PR review if he agrees with the author.
