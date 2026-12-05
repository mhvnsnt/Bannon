# Landing Plan — Survey Lane 4 (hunts + reports + docs + misc)

**Survey date:** 2026-11-23 ~11:10–12:25 EST. **Survey only — no pushes, merges, repo writes, or deletions were made.**
**Manifest:** `manifest.tsv` in this directory (4,974 rows: local path, size, sha256, recommended destination, status, note).
**Method:** per-file git-blob-SHA1 comparison against repo subtree trees fetched via the GitHub Data API (reads only). All fetched trees were `truncated: false` except western-heart's recursive root tree — that one was replaced with a non-recursive root listing + per-file verification, so no absence conclusion rests on a truncated tree.

## Heads at survey end (all moved during the survey — RE-VERIFY at push time)

| Repo | Branch | Head at 11:05 brief | Head at ~12:25 |
|---|---|---|---|
| Bannon | main | 4f02c16435 | 71d9545209 |
| Bannon | muse/web-upgrade | cc12d56668 | c6a95cf24c |
| Bannon | muse/wrestling-arcade | 020c0a6779 | 5be20e52c6 |
| western-heart | main | 72fead4357 | befde070a4 |

Rate limit at survey end: **3,876 / 5,000 core remaining**, reset 2026-11-23 12:23 EST. Survey used ~335 calls.

## Totals

| Status | Files | Size | Meaning |
|---|---|---|---|
| missing (GitHub landing) | 3,133 | 208.48 MiB | Not in any repo; land per branches below (minus 8 sidecars → 3,125 files) |
| same | 237 | 37.91 MiB | Already in repos, blob-identical |
| differs | 3 | 0.20 MiB | western-heart stale local copies — **DO NOT PUSH** (see §7) |
| drive | 617 | 10,618.64 MiB (10.37 GiB) | pwm-free + perry-saturn + gta-mods → Google Drive + repo manifest |
| paused | 13 | 372.09 MiB | concretedragon-itch + money-machine — decision items, no push planned |
| survey-only | 971 | 31.91 MiB | Duplicates of merged content, conversion waves, bookkeeping — see §8/§9 |

## 1. Round-1 verification — COMPLETE (with two corrections to the brief)

### PR #428 (Kishin references) — MERGED 2026-11-23 03:57 UTC, 23/23 files verified SAME
Local `kishin-references/` (23 files, 5.61 MiB) is blob-identical to `docs/kishin-references/` on `muse/web-upgrade`. Nothing outstanding.

### PR #429 (full-sweep images + reports) — MERGED 2026-11-23 04:00 UTC, 194/196 files verified SAME
Local `google-pro-max/` (196 files, 24.95 MiB) maps 1:1 onto #429 + #479:
- 192 files SAME on `muse/web-upgrade` (`docs/full-sweep-2026-11-21/` + `assets/branding/`).
- 2 files SAME on the #479 branch (`assets/branding/nwc-arena-bw.png`, `nwc-logo-bw.png` — also on web-upgrade now, see below).
- **2 files NOT landed:** `images/media-generation-nwc-arena-bw-1795401566.json` + `images/media-generation-nwc-logo-bw-1795401565.json` (1,262 bytes total). Runtime media-generation sidecars (`text`/`attachments` keys, upload handles). **Recommend SKIP — decision item D1.**

### PR #479 (B&W NWC branding) — still OPEN but CONTENT ALREADY ON `muse/web-upgrade`
Local `nwc-souled-out-study/` (6 files, 6.79 MiB): the spec + 2 PNGs verified SAME (spec blob `600177941d…` identical on both the #479 branch and web-upgrade; `assets/branding` trees are **identical** — 26 blobs, zero diff — between the two branches). The content landed on web-upgrade directly, bypassing #479:
- `4e48b930d2` (05:57 EST) — B&W branding (arena-bw + logo-bw)
- `81a369bc15` (09:46 EST) — boombox arena + `docs/nwc-arena-spec.md`
- `81a57afced` (09:57 EST) — souled-out arena image
- **#479 is redundant.** Recommend closing it as superseded (Bannon-side sweep-5 decision — do not merge blindly; a merge would be a no-op at best). **Decision item D2.**
- **3 files NOT landed:** the 3 media-generation `.json` sidecars in the study dir (1,309 bytes: `media-generation-last-upload-handles.json` + 2 per-image sidecars). Same SKIP recommendation as D1.
- **Spec reference-image URLs:** the spec references 6 external images (wrestlecrap ×2, cloudfront, sonyliv, smackdownhotel, wwe.com) as research links only. None are local files; nothing to land. The spec itself is landed byte-identical.

### Correction to the brief: PR #359 was NOT the handoffs PR
#359 (merged 2026-11-23 02:54 UTC) is the **creator renders** PR (846 files: 418 headshots + 418 portraits as `.b64` chunks + app code). The 13 handoff docs + INDEX were **never pushed anywhere** — see §5.

## 2. pwm-free — LOCATED

**Location:** `~/workspace/joemashups-pull/sources/pwm-free/` (the task's "~1.2 GB" estimate was stale — it is **10.34 GiB**).
- **171 top-level entries, 614 files, 10,768,797 KB (10,514 MiB) apparent size.**
- Contents: 265 `.dds` textures, 105 `.rar`, 54 `.zip`, 48 `.jmtl`, 26 `.pac`, 23 `.mtls`, 17 `.mcd`, 11 `.png`, 9 `.ycl`, 8 `.mdl`, 8 `.7z`, 6 `.jpg`, 6 `.hpl`, 4 `.wdf`, 12 `.ywa` variants, 4 `.ctg`, 1 `.wem`, 1 `.txt`, 1 `.mskinfo`, 1 `.blend`. Mix of packed mod archives and extracted-in-place mod files (some entries are subdirectories with extracted contents).
- **21 files exceed GitHub's 100 MB hard limit** (largest: `EDGE_9_Attire_Pack_by_MopeLovesAsians.zip`, 548 MB). GitHub is impossible for the full set.
- **Call: Google Drive + repo manifest.** Upload the whole tree to the 5TB Drive (marquiswhitacre@gmail.com); land a manifest in the repo at `docs/joemashups-pull/pwm-free-manifest.tsv` (Branch A) derived from this survey's `manifest.tsv` (sha256 for all 614 files already computed). 8 existing `.sha256` manifests in `joemashups-pull/` cover only 214 files — this survey's manifest supersedes them.
- Sibling: `joemashups-pull/sources/perry-saturn-2k23-smacktalks/` — 1 file, `perry_saturn_2k23_tkn57.rar` (74.8 MiB) → Drive with pwm-free; same manifest.
- The 15 small hunt docs at `joemashups-pull/` top level (77 KB: REFRESH md, hunt logs/results, scripts, `.sha256` manifests) → **GitHub**, Branch A, `docs/joemashups-pull/` (joins 4 files already there: `INVENTORY.md`, `WORKLOG.md`, `gary-venus.md`, `sources/PROVENANCE.md` — repo-only, written by another lane).

## 3. GitHub landing branches (all via `~/workspace/disk-clear/api_push.py`, ≤3 MB batches, sequential)

| Branch | Base | Groups | Files | Size | Est. API calls | Est. batches |
|---|---|---|---|---|---|---|
| `muse/land-hunts-r2` | muse/web-upgrade | hall-nash-hunt, keychain-liger-hunt, newer-models-round2, joemashups-pull docs | 314 | 68.6 MiB | ~325 | ~24 |
| `muse/land-reports-r2` | muse/web-upgrade | claude-handoff-pickup, research_notes, github-evaluation, gpu-inventory, predecoded-rule-rollout, predone-rule-repos, sourcing-rule-repos, claude-handoff-*.md | 360 | 24.0 MiB | ~370 | ~9 |
| `muse/land-moves-grok-r2` | muse/web-upgrade | expanded-moves-pull, grok-declined-items | 2,007 | 110.8 MiB | ~2,020 | ~39 |
| `muse/land-handoffs-r2` | muse/wrestling-arcade | 14 handoff docs, 418 raw JPGs, 12 push-record files | 444 | 5.1 MiB | ~455 | ~3 |
| **Total** | | | **3,125** | **~208.5 MiB** | **~3,170** | **~75** |

Destinations (all under the branch base unless noted):
- hall-nash-hunt → `docs/hunts/hall-nash-hunt/` (63 files; **skip the 3 media-generation `.json` sidecars**, land the 3 `.webp` reference images). Note: `downloads/` is empty (0 files).
- keychain-liger-hunt → `docs/hunts/keychain-liger-hunt/` (8 files: 7 PWM evidence JSONs + REPORT.md).
- newer-models-round2 → `docs/hunts/newer-models-round2/` (228 files: REPORT.md, ws1/, references/ for 10+ wrestlers, 93 JSONs, 80 JPGs).
- joemashups-pull docs → `docs/joemashups-pull/` (15 files) + the pwm-free Drive manifest (generated by the landing lane from `manifest.tsv`).
- claude-handoff-pickup → `docs/claude-handoff-pickup/` (107 files, 22.0 MiB: 28 web-upgrade handoff docs, root handoff docs, western-heart docs, pr-staging, mocap-test). mocap-test is 18.9 MiB (MediaPipe `pose_landmarker_full.task` 9.4 MB + 2 test mp4s 9.5 MB + scripts/outputs); `libs/` + `deb-extract/` are 146 KB of system `.so` copies — land as-is (tiny) or skip; either is fine.
- research_notes → `docs/research-notes/` (78 md, 1.2 MiB, 16 study dirs). **Decision item D3:** this is mostly MPersona/product research — Bannon `docs/` preserves it now; MPersona-repo placement is the alternative once MPersona resumes.
- github-evaluation → `docs/github-evaluation/` (5 files: SUMMARY.md + 4 JSONs).
- gpu-inventory → `docs/gpu-inventory/` (2 files).
- predecoded-rule-rollout → `docs/predecoded-rule-rollout/` (131 files: AGENTS template, WORKLOG, check scripts, per-repo staging + manifests + `.orig` backups).
- predone-rule-repos → `docs/predone-rule-repos/` (18 files). sourcing-rule-repos → `docs/sourcing-rule-repos/` (17 files).
- claude-handoff-commercial-grade.md + claude-handoff-merge.md (top-level) → `docs/claude-handoff-pickup/`.
- expanded-moves-pull → `docs/expanded-moves-pull/` (754 files, 21.5 MiB: DefJam/Urban Reign/AKI/Backyard Wrestling decomp sources + notes with PROVENANCE.md + SHA256SUMS). **Flag (not a blocker):** contains GPL-3.0 code (`thiagordsfx/urban-reign-recomp`, `jcsix694/def-jam-vendetta-recomp`) alongside MIT sources. Repo is private with no distribution; land with LICENSE files + PROVENANCE.md intact, GPL parts clearly segregated as they already are. **Decision item D4** if the coordinator wants a second look.
- grok-declined-items → `docs/grok-declined-items/` (1,253 files, 90.3 MiB: lane-jp-sourcing 112 MB — VPWStudio C#, vpw2-decomp asm, menubg/vpw2romid/vpwspal tools; lane-2k 413 KB staging/push2–6; lane-multisource 440 KB indexes). **Note:** the "declined" label's meaning is unverified (no README explains it — presumably items a Grok lane declined to take on). Content is real work product; Mars ordered everything landed. **Decision item D5** only if the coordinator wants the label explained first.
- Handoffs branch (base **muse/wrestling-arcade**): `docs/handoffs/01–13 + INDEX.md` (14 files, 300 KB) + `moveset-creator/app/headshots-raw/` (209 JPGs) + `moveset-creator/app/portraits-raw/` (209 JPGs) + `docs/handoffs/push-record-359/` (12 files: PUSH-REPORT.md, 4 scripts, push-state.json, stage-report.json, 4 batch `.paths`, sync JSON).

## 4. Drive landings (no GitHub push for the binaries themselves)

| Set | Files | Size | Drive action | Repo manifest |
|---|---|---|---|---|
| pwm-free | 614 | 10,514 MiB | Upload tree to 5TB Drive | `docs/joemashups-pull/pwm-free-manifest.tsv` (Branch A) |
| perry-saturn rar | 1 | 74.8 MiB | Same Drive folder | Same manifest |
| gta-mods (2 GTA5 ped-mod RARs: Jay-Z 1.1 MB, Kanye West 27.6 MB) | 2 | 27.4 MiB | Same Drive area | `docs/gta-mods-manifest.tsv` (Branch A) — GitHub would fit (<100 MB each) but Drive keeps third-party mod binaries out of the repo |
| **Total Drive** | **617** | **10,618.6 MiB (10.37 GiB)** | | |

Drive upload needs the Drive transfer path (lane 5 is surveying Drive transfer state — coordinate with it; do not start a second transfer blind).

## 5. Handoffs staleness (all 14 docs written 2026-11-22; none mentions 2026-11-23)

All 14 are MISSING from all three Bannon branches (`docs/handoffs/` on main, web-upgrade, and wrestling-arcade contains only the 2 STICKUP_V2 files). Land as-is on Branch D; round 2 refreshes them afterwards. Staleness per doc (grounded in the landing log + repo state):

| Doc | Staleness |
|---|---|
| 01-moveset-creator | **STALE** — #359 merged 02:54 UTC Nov 23 (renders + switcher live); #399/#229 still open |
| 02-koc2-color-renders | **PARTLY STALE** — KoC2 phone fix deployed Nov 23, retest pending |
| 03-preview-clips | **STALE** — preview-clips kit verified intact; landing queued LAST in round 2 |
| 04-animations | **STALE** — Mars corrected the 'perfected' label + 97-clip framing Nov 23; full 8,321-clip mapping ordered |
| 05-newer-models-hunts | **STALE** — round-2 workdir now 228 files; 44 newer mods ordered wired as front/default attires Nov 23 |
| 06-2k26-extraction | **STALE** — DODI repack thread re-opened Nov 23 06:23; Oracle VM disk 99% |
| 07-ps2-player | **PARTLY STALE** — KoC2 phone black-screen fix deployed with diagnostics box; retest pending |
| 08-toukon-english | **LIKELY CURRENT** — no Nov-23 Toukon events found; verify on refresh |
| 09-joemashups-patreon | **STALE** — pwm-free now located (171 entries, 10.34 GiB); Mark Henry mod inside it |
| 10-downloads | **STALE** — downloads state changed (disk-clear round 3, Nov 23) |
| 11-drive-transfer | **STALE** — transfer log tail shows 9,319 objects / 304 GiB; lane 5 investigating |
| 12-terabox-oracle | **STALE** — Oracle lock (Nov 22 05:43) + lift (~07:04) + failed sign-ins through Nov 23 05:15 (IDCS error); 8443/resize still blocked |
| 13-disk-cleanup | **STALE** — disk-clear round 3 ran Nov 23; quota numbers changed |
| INDEX.md | **STALE** — indexes the above |

## 6. Paused work — survey only, RECOMMEND, no pushes planned

### MPersona (PAUSED — do not push to the MPersona repo)
- `mpersona-scaffold/`: **1.88 GB / 69,206 files, but 1.83 GB / 68,778 files is `.venv/` — runtime junk, NEVER land.** Real content is ~420 files / ~6.3 MiB: `src/` (250 files, 3.2 MiB), `tests/` (125 files, 2.7 MiB), `docs/` (21 files, 188 KB), `data/` (17 files, 79 KB), top-level docs. **`.env` (2.5 KB) contains secrets including the GitHub PAT — NEVER land.** `data/costs.db` + `data/index/` are runtime data — recommend excluding.
- Top-level bookkeeping (13 files, ~50 KB): `mpersona-batch3/4/5-manifest.txt` (Batch 5 manifest lists the full scaffold file set), `mpersona-v02…v04-paths.txt`, `muse-backup-staging*.manifest`. Keep local until MPersona resumes; they are push bookkeeping, not work product.
- **Recommendation:** when MPersona resumes, land the scaffold (minus `.venv`, `.env`, runtime data) to the MPersona repo per the batch manifests; until then, no action. **Decision item D6 (Mars).**

### money-machine (paused side project)
- 1 file: `top-10-money-software-2026-plain-terms.md` (22 KB). **Already in money-machine-hq PR #36** (branch `add-top10-plain-terms-2026-11-17`, open + mergeable, also modifies README.md) — local file is **byte-identical** to the PR branch blob (`adb3e3dec4…`). No new landing needed. **Decision item D7: merge PR #36.**

### concretedragon-itch (paused side project)
- 12 files, 372 MB: 5 docs + 3 screenshots (373 KB — landable to Bannon `docs/concretedragon-itch/` if resumed) + 4 builds (390 MB: `concrete-dragon-3d.zip` 41 MB, `concrete-dragon-3d-itch.zip` 41 MB, `street-brawl-android.zip` 204 MB, `street-brawl.apk` 103 MB). Two builds exceed GitHub's 100 MB limit → Drive if ever landed. **Recommendation:** hold entirely until Mars resumes it; nothing to push now. **Decision item D8 (Mars).**

## 7. western-heart-sourcing-rule — NOTHING TO LAND (do not push)

- Local dir is a shallow partial clone on branch `docs/sourcing-rule` with 1 local commit `472f0de8` ("docs: sourcing rule — if it isn't on Steam, get it from anywhere else", 2026-11-19).
- **That commit and branch are already on the remote**, and the work was **merged via western-heart PR #1768 (2026-11-19 21:22 UTC)**. Compare `main...docs/sourcing-rule`: ahead 0, behind 382, 0 files differ.
- The 3 "differs" files (AGENTS.md, CANON.md, ROSTER.md) are **stale Nov-19 local copies** — main has moved on (382 commits). Pushing them would revert later edits. 17 other files are blob-identical to current main.
- The local `.git` (11.4 MB index) is not landable. No action. (The `sourcing-rule-repos/` rollout kit itself IS in Branch B — that is separate work product, not this clone.)

## 8. Survey-only: conversion waves (Bannon-side via central wiring PR #484 — no GLB landings planned here)

- `joemashups-convert-wave2/` (34 files, 9.1 MiB): 2 GLBs in `rerender_in/` (boogeyman_default, ricochet_pwg — re-render INPUTS), 11 render PNGs, WAVE2_CONVERSION/CANON docs, converter + gate + texture scripts, logs, REPORT.md, PR_BODY.md, roster-meta-wave2.json.
- `joemashups-convert-wave3b/` (80 files, 16.1 MiB): 0 GLBs, 19 render PNGs, verify/ (incl. model_sources_webupgrade.json), tools (mcd2glb, yobj2glb with PAC-FORMAT/YOBJ-YANM docs, model merge/wiring scripts), fetch_pipeline.py.
- `wave3c`–`wave3h`: **do not exist** as top-level workspace dirs (Bannon-side or never created — not this lane's scope).
- **Arcade-side unlanded: none.** Renders are Bannon-side evidence; GLBs go through central wiring. No arcade-side landing planned from these dirs.

## 9. Skipped / not landed (deliberate)

| Item | Files | Size | Why skipped |
|---|---|---|---|
| media-generation `.json` sidecars (google-pro-max 2, nwc-study 3, hall-nash 3) | 8 | ~5 KB | Runtime artifacts with upload handles; no repo value (D1) |
| `arcade-handoffs/push-staging/` | 842 | 6.8 MiB | Exact duplicates of merged PR #359 content |
| `arcade-handoffs/push-progress.log` | 1 | 896 B | Ephemeral log |
| `arcade-handoffs/repo_styles.css` | 1 | 30.8 KB | Creator v8 stylesheet — landing lane to verify vs `moveset-creator/app` CSS in repo first; land only if missing/differs |
| `mpersona-scaffold/.venv/` | 68,778 | 1.83 GiB | Runtime venv — never land |
| `mpersona-scaffold/.env` | 1 | 2.5 KB | Secrets (incl. GitHub PAT) — never land |
| `western-heart-sourcing-rule/.git/` | — | ~14 MiB | Clone metadata — not landable |
| `__pycache__` / `*.pyc` / `.git` / caches everywhere | ~200 | — | Runtime junk, excluded from manifest |

## 10. Blockers

1. **Rate limit:** ~3,170 calls needed for the 4 GitHub branches; 3,876 remaining at survey end (reset 12:23 EST). Fits, but the coordinator must sequence this lane's pushes against the other survey/landing lanes sharing the same token budget.
2. **Batch count:** ~75 Data-API batches (≤3 MB escaped) for ~208 MiB. Slow but routine. A clone + `git push` alternative would collapse this to a few pushes — coordinator decision; the standing pattern is Data API only.
3. **Moving bases:** every repo head moved during this survey (see table above). The landing lane MUST re-check base SHAs immediately before pushing (AGENTS.md lesson: verify at push time, not fetch time) and re-run the blob comparison for anything it lands.
4. **Drive upload path:** pwm-free (10.37 GiB) needs the 5TB Drive transfer route — coordinate with lane 5 (VM cleanup / Drive transfer survey); do not start a parallel transfer blind.
5. **#479 decision (D2):** close as superseded vs merge-as-noop — Bannon-side sweep-5 call.
6. **GPL-3.0 code in expanded-moves-pull (D4):** flag, not a blocker (private repo, no distribution).

## 11. Decision items (for coordinator / Mars)

| # | Item | Recommendation |
|---|---|---|
| D1 | 8 media-generation `.json` sidecars (~5 KB) | SKIP — runtime artifacts with upload handles |
| D2 | Bannon PR #479 (open, content already on web-upgrade) | Close as superseded (Bannon-side sweep-5) |
| D3 | `research_notes/` destination | Bannon `docs/research-notes/` now; MPersona repo later if resumed |
| D4 | GPL-3.0 code in `expanded-moves-pull` | Land as-is (private repo, LICENSE + PROVENANCE intact) |
| D5 | `grok-declined-items` "declined" label meaning | Land as-is (real work product; Mars ordered everything landed) |
| D6 | MPersona scaffold + manifests | Hold until MPersona resumes; then land minus `.venv`/`.env`/runtime data |
| D7 | money-machine-hq PR #36 (open + mergeable, byte-identical) | Merge it |
| D8 | concretedragon-itch (paused) | Hold entirely until resumed |
| D9 | Snapshot-sync JSONs (`koc2-english-push…`, `western-heart-coverage…`) | Land to Bannon `docs/landing-records/` (5 KB, bookkeeping) — or keep local; koc2 one overlaps S3 games lane |
| D10 | `repo_styles.css` (creator v8 stylesheet) | Landing lane verifies vs repo creator CSS, lands if missing/differs |

## 12. Survey artifacts (this directory)

- `manifest.tsv` — 4,974 rows, the per-file record (path, size, sha256, destination, status, note).
- `inventory.json` — local inventory with sha256 + git-blob-SHA1 per file.
- `repo_trees.json` — repo subtree trees + probes used for comparison.
- `compare.json` — per-group status counts + byte totals.
- `survey.py`, `fetch_trees.py`, `compare.py`, `patch_manifest.py` — the survey scripts (re-runnable; the landing lane can re-run `fetch_trees.py` + `compare.py` to re-verify against moved heads).
