# DISK-CLEAR LANE B — LOG

**Lane:** B (Bannon lane workdirs) · **Order:** Mars 2026-11-27 09:23 — land everything huge into the repos in 100 MB pieces, merge into main cleanly, get it OFF the disk.
**Workdir:** `~/workspace/bannon-disk-clear/` (scripts, trees, manifests) · **Started:** 2026-11-27 ~09:35 CST
**Repo:** mhvnsnt/Bannon · **Main head at start:** `31217914` (verified via API + ls-remote) · **Repo size at start:** 45,400,250 KB (~43.3 GB; GitHub 100 GB/repo limit → ~56 GB headroom).

## Baseline (logical bytes, `du --apparent-size`, re-measured 2026-11-27)

Workspace total at lane start: 118,858,278 KB (~113.4 GB — already under the ~143 GB quota after the coordinator's UE-clone delete).

| Dir | KB | Notes |
|---|---|---|
| bannon-working-game | 8,217,595 | universal-rig 2.9 GB, part-swap 1.4 GB, audits, phone-speed, combat |
| bannon-jericho-eras | 7,785,838 | PR #470 merged 2026-11-23; workdir intermediates |
| preview-clips | 7,155,178 | converted 4.0 GB (KoC2/VPW2), aki-n64 1.3 GB, previews 1.3 GB, urban-reign 245 MB |
| bannon-newer-models-landing | 3,803,136 | conv-* model workstreams, repo/ working copy |
| bannon-movement | 2,443,072 | fix/ 2.37 GB incl. a blob:none clone (fix/repo) |
| bannon-model-gap | 1,775,942 | build-list, d2-blends, misc, archive |
| bannon-lod-animal | 1,226,099 | PR #454 merged 2026-11-23; workdir intermediates |
| bannon-crowd-arena-program | 1,178,277 | arena parts, announce-desk, crowd-upgrade, creator-build |
| bannon-era-fix | 1,039,811 | universal-audit, test_repair, Black Tiger tops |
| **Lane B total** | **~37,500,000 KB (~35.8 GB)** | |

## Verification method (all against CURRENT origin, never the stale Nov 23 sweep-6 inventory)

- Fresh main tree fetched via GitHub API (per-directory walk, `fetch_repo_tree.py`): 118,691 blobs @ `31217914`. The script's resume logic initially read the OLD sweep-6 log and skipped 57 dirs — caught, fixed, re-fetched clean.
- Web-upgrade branch tree fetched the same way (`292c1095`): **byte-identical to main's tree (0 diff lines)** — main has fully absorbed web-upgrade, so one tree verifies everything.
- Triage: every file in all 9 dirs matched against the main tree by (basename, size), then confirmed by git blob SHA1 (`lane_b_triage.py` → `lane_b_triage.tsv` + `lane_b_summary.txt`). 2,944 `.glb` files also checked name-independently by SHA (`glb_check.py` → `glb_inrepo.tsv`): 1,626 GLBs byte-identical to main.
- Main moved twice during the lane: `31217914` → `a52be2e` (Lane A docs, additions only — no file in the delete set was touched) → `a18f7226` (my own VPW2 merge, PR #603). Each landing re-checks the head immediately before commit/push.

## Key findings

- **PR #470 (Jericho) MERGED** 2026-11-23 17:18 UTC (merge `1b3f8510`) into web-upgrade; **PR #454 (LOD) MERGED** 2026-11-23 06:19 UTC (merge `09eb8c99`). Both branches still exist. Their GLBs are in main — but at NEWER SHAs than the lanes' push logs (the Nov 24–25 model sweep re-exported them; even the crush-fix SHAs are not in main). Local Jericho/LOD final GLBs are superseded revisions, NOT byte-verified — kept, not deleted (see "Still on disk").
- **preview-clips/converted vs live bank: NOT duplicates.** `converted/` (19,999 files, KoC2/VPW2 named clips) has ZERO filename overlap with `arcade-fight-move-2k26/lane-conversion/out` (7,474 files, 2K26 hash-named clips). Different banks. `converted/` itself is NOT in the Bannon repo (only 34/19,999 files matched by SHA — those were VPW2 files already covered by the previews bank).
- **preview-clips/previews/ (3,656 files, 1.28 GB) + nm-deploy/ (1,175 files) ARE in main** under `arcade/moveset/data/previews/` — deleted after SHA verification. Also deployed live on the Oracle VM (2026-11-22).
- **bannon-movement/fix/repo is a blob:none partial clone** of Bannon (HEAD `2bf2c80e`, muse/web-upgrade, clean status per the lane's own record). 6,890 of its files verified byte-identical to main; 122 files (203 MB) are local-only work NOT in main or web-upgrade — kept.
- **bannon-newer-models-landing/repo/ is a working copy WITH a .git** (pack files 134+87+80 MB). Its files: 1,499 IN-REPO (452 MB) deleted; 115 "new" (339 MB) kept (includes .git objects — never delete .git contents blindly). STEER-DO-NOT-RE-LAND-RAJA-NOAH honored (raja_ascendant_default.glb differs by one material from the landed file — not re-landed).
- **Secret scan:** filename scan across all 9 dirs found only `.env.example` templates and pip `cacert.pem` bundles (public CA certs) — no real secrets. The VPW2 + KoC2 tranches were also content-scanned for token/password patterns — clean.
- **Code found in lane dirs:** many copies of `BANNON_v150.html` (working-game 1.5 GB of .html, crowd-arena 329 MB, model-gap 201 MB, newer-models 121 MB) — engine-file COPIES in lane workdirs, NOT landed (DATA-only lane; code changes are out of scope, reported here).

## Transport (proven this lane)

- `git ls-remote` + `git push` work from this VM via `bannon-merge-coordinator/gh-credential-helper.sh`. Probe: root-commit scratch branch pushed + verified + deleted (commit `793b08a4`).
- **BUT:** `git write-tree` / `read-tree` on a blobless clone stalls — its lazy promisor fetch never delivers objects through the proxy (two stalls, 7+ min each, 0 bytes). Lane A hit the same stall. Workaround (proven): build trees MANUALLY in Python (raw git tree object bytes) + `git hash-object -w -t tree --stdin` (no object validation), self-checked by rebuilding an unchanged level and reproducing its known tree SHA. `git mktree` also fails (it validates referenced objects; the clone lacks the 208 root blobs, 103 MB).
- `hatch-git` strips `credential.helper` from repo `.git/config` — pass it via `-c` flags AND `GIT_CONFIG_COUNT/GIT_CONFIG_KEY_0/GIT_CONFIG_VALUE_0` env (env form is inherited by child git processes incl. the lazy fetch).
- Snapshot-push (gh api) was NOT needed — git push handles bulk. `gh api` POST/PUT calls need `--input -` for the JSON body (missing it → HTTP 422); GET calls don't.

## Running log

| Item | Logical bytes | Repo + branch + PR | Merge SHA | Local freed |
|---|---|---|---|---|
| Verified IN-REPO deletes (21,205 files, SHA re-checked at delete time vs main @ 31217914; additions-only head move to a52be2e did not touch the set) | 7,567,186,217 B (7,216.6 MB) | mhvnsnt/Bannon main (already landed) | — (pre-existing) | 7,567,186,217 B |
| Regenerable junk (2 venvs, 359 __pycache__ dirs, 2,780 .pyc) | 299,028,954 B (285.2 MB) | — (regenerable, no user content) | — | 299,028,954 B |
| VPW2 converted clip bank (988 JSONs) → `arcade/moveset/data/converted/vpw2/` | 30,509,401 B (29.1 MB) | mhvnsnt/Bannon, branch `disk-clear/lane-b-vpw2-converted`, **PR #603** | `a18f72268e33c7590ec15d8740163e3e4cec6afc` (new main head) | 30,509,401 B |
| KoC2 converted clip bank (5,090 JSONs) → `arcade/moveset/data/converted/koc2/` | 1,184,226,724 B (1,129.4 MB) | mhvnsnt/Bannon, branch `disk-clear/lane-b-koc2-converted`, **PR #611** | `721678a5641b5ddea3283b46b27c64f522af35c4` (new main head) | 1,184,226,724 B |
| KoC2-chained converted clip bank (5,090 JSONs) → `arcade/moveset/data/converted/koc2-chained/` | 1,140,531,116 B (1,087.7 MB) | mhvnsnt/Bannon, branch `disk-clear/lane-b-koc2-chained-converted`, **PR #615** | `6f5f55e3852a43bf341bacfa2e14461062b10c46` (new main head) | 1,140,531,116 B |
| KoC2-phases converted clip bank (8,797 JSONs, 2,927 move dirs) → `arcade/moveset/data/converted/koc2-phases/` | 1,762,444,668 B (1,680.8 MB) | mhvnsnt/Bannon, branch `disk-clear/lane-b-koc2-phases-converted`, **PR #617** | `e60adb16baa81fdac355ca7e18d1a4e02f8185d2` (new main head) | 1,762,444,668 B |

**Freed so far: 11,983,927,080 B ≈ 11.16 GiB (11.98 decimal GB)** (verified deletes + junk + VPW2 + KoC2 + KoC2-chained + KoC2-phases landings).

## KoC2 tranche status — DONE 2026-11-27

- Commit `59765ee932639c8f2cbc4f5776238a527ee55cd6` built (Plan D, self-check OK), parent `a18f7226`.
- First push attempt killed by a service/runtime restart mid-upload; branch NOT on origin (verified 404) — no partial state. Push retry (1.1 GB pack) took ~15 min (pack-objects delta compression under shared-CPU contention) and succeeded.
- PR #611 created; PR files API caps at 3,000 files — branch-tree verification used instead (5,090 blobs, all SHAs verified). Merged `721678a5641b5ddea3283b46b27c64f522af35c4`; new main head `721678a5`; 5,090/5,090 blob SHAs verified on new main; local `converted/koc2/` deleted (1,184,226,724 B).
- Note for follow-up tranches: reuse an existing open PR for the branch instead of creating a duplicate (the resume script now does this).

## Still on disk (and why)

- `preview-clips/converted/` — FULLY LANDED + DELETED 2026-11-27 (all four sub-banks: vpw2 PR #603, koc2 PR #611, koc2-chained PR #615, koc2-phases PR #617; 19,965 files, 3,927,190,185 B). Empty dirs removed; `converted/` no longer exists on disk.
- `preview-clips/aki-n64/` (1.3 GB: 35,357 JSON + 21,501 .npy) + `urban-reign/` (245 MB) — other-games converted clips; not triaged for landing (moveset-lane scope question: are AKI/Urban Reign banks wanted in Bannon, or in the WWE-2k-repo?); kept.
- Jericho/LOD final GLBs — superseded revisions (main holds newer sweep revisions at the same paths); local pre-fix copies kept pending a coordinator decision (delete superseded vs keep as rollback). Jericho: `final/` 2k19 GLBs (~250 MB) + `.bak`/`.prelat`/`.prepad` intermediates; LOD: `final/` + `fixed/` + `jboy-final/` (~50 MB).
- `bannon-working-game/universal-rig/` NOT-IN GLBs (404 files, ~2.3 GB: w6-map pilot/stage rigs incl. Michiko + Doc Frank — non-canon Tripo characters flagged in the canon audit, must NOT be landed as game models) + `.html` engine copies + `.webm` playtest videos + `.dds`/`.png` renders — intermediates, not deployable; kept pending coordinator call (delete-as-junk vs archive).
- `bannon-newer-models-landing/conv-*/` NOT-IN GLBs (139 files, ~1.2 GB: finished gated models in conv-2k19a/b, ws3, ws7, etc.) — genuinely new models awaiting landing + wiring (wiring is the coordinator's per the PENDING briefs; landing GLBs without model_sources.json entries is a dead archive). Needs a landing decision: target paths under `assets/models/` + wiring PR sequencing. NOT deleted (they're the only copies).
- `bannon-model-gap/` NOT-IN GLBs (88 files, ~596 MB) + `bannon-era-fix/test_repair/` + `universal-audit/decomp/` GLBs (~810 MB, mostly decomposed audit copies) — intermediates/audit outputs, not landable as-is.
- `bannon-crowd-arena-program/` NOT-IN (80 GLBs, ~70 MB + .html engine copies 329 MB + renders) — arena parts; some may be landable later, none verified deployable this session.
- `bannon-movement/` local-only files (122 files, 203 MB: fix/repo branch work + recovered/npm-rapier + repro outputs) + `bannon-model-gap/new_BANNON_v150.html` + `new_canon_model_alias.js` (CODE — out of DATA lane scope) — kept, flagged.
- Nested `.git/` dirs (newer-models/repo, working-game/defects-flow/repo, movement/fix/repo) — never touched; their objects mirror origin except local-only commits/work.
- Scratch clone `lane-b-push/` (~66 MB + grown objects) + all `lane_b_*.py/tsv/log` working files in `bannon-disk-clear/` — lane tooling, small.

## Blockers / decisions needed (for coordinator + Mars)

1. **Converted bank DONE** — all four sub-banks landed and deleted 2026-11-27 (PRs #603/#611/#615/#617). Two transport lessons: (a) a 502'd PR-create may still have created the PR server-side — PR #617 existed when the resume script checked, so ALWAYS check for an existing open PR before creating one; (b) koc2-phases has 2,927 move subdirs — one hash-object per dir stalls for >1h; `git mktree --batch` (one call per depth level) builds all 2,927 leaf trees in seconds. Both fixes are in `lane_b_land_tranche.py` (batch builder + recursive branch-tree verification) and `lane_b_land_koc2phases_resume.py`.
2. **newer-models conv GLBs (~1.2 GB)** — land to `assets/models/`? Needs target paths + wiring (model_sources.json/roster) sequencing by the coordinator; the models are gated PASS per the PENDING briefs but render-owed in some workstreams.
3. **aki-n64 / urban-reign banks** — Bannon repo or WWE-2k-repo? Moveset-lane call.
4. **Superseded Jericho/LOD GLBs + universal-rig test rigs + era-fix audit GLBs** — delete as junk, or keep? Coordinator call.
5. **Repo headroom check:** Bannon was 43.3 GB at lane start; this lane added ~3.9 GB (converted bank) → ~47 GB from this lane alone (plus other lanes' concurrent landings). The remaining Lane B "new" data is ~26 GiB — landing ALL of it would take the repo to ~73 GB, still under the 100 GB limit, but most of it is intermediates that should NOT land. Recommend landing only the deployable subsets above.

## Files produced (this lane, all under `~/workspace/bannon-disk-clear/`)

- `lane-b-log.md` (this file)
- `repo_tree.tsv` (118,691 blobs, main @ 31217914) + `wu_tree.tsv` (web-upgrade, identical)
- `lane_b_triage.tsv` + `lane_b_summary.txt` (per-file held-vs-inrepo)
- `glb_inrepo.tsv` (1,626 name-independent GLB matches)
- `delete_manifest.tsv` (21,205 deleted, with SHAs) + `delete_skipped.tsv` (107) + `delete_junk.tsv` (361)
- `lane_b_delete.py`, `lane_b_triage.py`, `glb_check.py`, `fetch_repo_tree.py`, `fetch_wu_tree.py`
- `lane_b_land_tranche.py` (generic Plan D lander), `lane_b_land_vpw2d.py`, `lane_b_land_vpw2_resume.py`, `lane_b_verify_vpw2.py`
- `lane_b_vpw2_land.log` (PR #603, merge a18f7226, 988 files, 30,509,401 B freed)


## Lane status 2026-11-27 (end of session)
- Converted clip bank: COMPLETE — all four sub-banks in main under `arcade/moveset/data/converted/` (vpw2/koc2/koc2-chained/koc2-phases), 19,965 files, 3,927,190,185 B; locals deleted; `preview-clips/converted/` gone.
- Total freed this lane: **11,983,927,080 B ≈ 11.16 GiB (11.98 decimal GB)**.
- Workspace: 118,858,278 KB → 96,473,169 KB logical (other lanes freed the rest in parallel).
- Main head at lane end: `e60adb16baa81fdac355ca7e18d1a4e02f8185d2` (PR #617 merge).
- Remaining on disk in Lane B scope (~22.9 GB across the 9 dirs): aki-n64 + urban-reign banks, superseded Jericho/LOD GLBs, universal-rig test rigs, conv-* NOT-IN GLBs (~1.2 GB, needs wiring decision), model-gap/era-fix audit GLBs, crowd-arena parts, movement local-only files, code files (out of DATA scope), nested .git dirs. All need coordinator/Mars decisions listed above — none deleted without a call.
