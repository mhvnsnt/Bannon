# Landing Plan — Round-3 Inventory Reconciliation (arcade half)

**Survey date:** 2026-11-24 ~02:22–03:0x EST. **Read-only survey; nothing was
pushed, merged, modified, or deleted.** Companion files in this directory:
`manifest.tsv` (all 106,350 rows), `groups/` (per-group file lists),
`verdicts.json`, `summary.json`, `anomalies.tsv` (empty — 0 anomalies),
`spotcheck.json`, `hashes.tsv`, `fetch_log.json`, `_trees/` (fresh trees),
scripts `01_load.py`–`07_plan.py`.

**Scope:** the Bannon sweep-6 `arcade.tsv` inventory — 106,350 files /
8,211,611,227 B (7.65 GiB) flagged ARCADE-OWNED — reconciled against every
round-2 + round-3 survey manifest and against FRESH repo trees. The question
this survey answers: of the 106,350 files the sweep flagged, what is genuinely
still unlanded after all the coordinator's round-2/round-3 landings?

**Headline answer: almost nothing is left.** 47,691 files (45%) are already in
the repos; 47,138 more are already planned or in flight (PC-1 lane running,
PC-2 queued, Drive job prepped); 514 are skips and 15 are holds. The genuinely
NEW GitHub landing is **5 files / 6,248 bytes** (one tiny group, PS2-REC).

## Repo heads at survey time (re-check at push time)

| Repo / branch | Head | Tree fetched |
|---|---|---|
| Bannon `main` | `435ef503c7ee` | sweep tree @ `74d6a41c` (78,940 distinct blobs) + delta of 17 merged PRs (219 blobs) |
| Bannon `muse/web-upgrade` | `d572784cff75` | 11 targeted subtrees, all `truncated: false` (7,658 blobs) |
| Bannon `muse/wrestling-arcade` | `4c182554f5ff` | full recursive tree, `truncated: false` (31,502 blobs) |
| western-heart `main` | `a130bdf46024` | 8 `teardown/` subtrees, all `truncated: false` (75,962 blobs) |
| western-heart `muse/koc2-raw` | `95bce45209bd` | `raw/king-of-colosseum-2/jp/` subtree, `truncated: false` (49,363 blobs) |
| western-heart `muse/land-converted-r3` (PC-1) | `93ab2db1a39e` | head check only (= s04 commit; s01–s04 pushed) |

**API calls: 60 total** (55 in `02_fetch_trees.py` + 5 koc2-raw follow-up).
Rate 4,927 → 4,865. No truncated tree was trusted anywhere.

## Verdict totals

| Verdict | Files | Bytes | Meaning |
|---|---:|---:|---|
| **ALREADY-IN-REPO** | **47,691** | 2,056,362,733 (1.92 GiB) | Blob-identical content already on a repo branch (see §1) |
| **PLANNED-PC2** | **27,173** | 762,201,814 (0.71 GiB) | S3's PC-2 (aki-n64 → WH); L4 lane queued after PC-1 — NOT re-planned here, lists ready (§2) |
| **IN-FLIGHT-PC1** | **19,965** | 4,117,711,909 (3.83 GiB) | S3's PC-1 (converted/ → WH); L3 lane running now (§3) |
| **LAND-DRIVE** | **10,985** | 566,337,689 (0.53 GiB) | PC-2D + PC-3D intermediates; Drive job U6/U7 prepped, resume pending (§4) |
| **SKIP** | **514** | 708,652,438 (0.66 GiB) | Regenerable / upstream / junk / dupes (§6) |
| **HOLD** | **15** | 304,191 | 14 stale handoff docs + 1 repo-newer doc (§5) |
| **LAND-GITHUB (NEW)** | **5** | 6,248 | PS2-REC — the only genuinely new GitHub landing (§2) |
| **IN-FLIGHT-OPEN-PR** | **2** | 34,205 | MS-1 SOURCES.md ×2 on Bannon PR #545 (open, with sweep) |
| **TOTAL** | **106,350** | **8,211,611,227** | |
| MISSING (vanished since sweep) | 0 | — | Every inventory file is still on disk, same size |

## §1 — ALREADY-IN-REPO (47,691 files / 1.92 GiB)

Blob-SHA matches against the fresh trees. First-listed branch (a file matching
several branches counts under the first checked: arcade, web-upgrade, WH main,
Bannon main, koc2-raw):

| Branch | Files | Main content |
|---|---:|---|
| western-heart `main` | 19,833 | aki-n64 banks in-WH 15,753; moveside "same" 2,171 + sources 205; urban-reign PC-3 1,693 + wh/ 10; godwithin-we-devilwithin 1 |
| western-heart `muse/koc2-raw` | 16,665 | v11_mvs `.bin` files — see the #1814 caveat below |
| Bannon `muse/wrestling-arcade` | 7,535 | #520 previews/nm-deploy 4,831; aki-n64 nomercy previews + proof dupes 1,184; #544 PC-4 373; shots 26 (15 via #538, 11 in vm-sweep evidence); #359 push-staging 840 + push-record 13; app-copy 231; PC-1 dupes 34 (pins copies); ps2-player 2; check-clips-vm.js 1 |
| Bannon `muse/web-upgrade` | 3,658 | #515 Branch A + #507 grok copies: moveside 2,928; godwithin-we-devilwithin 264; uvpw 216; godwithin-sources 147; pac-toolchain 70; ps2-arcade 27; godwithin-build 6 |
| Bannon `main` | 0 | By construction: the sweep built arcade.tsv as NOT-in-main. The 219 delta blobs matched nothing — 0 inventory files match any main blob. |

Per-directory confirmation (all counts exact vs the surveys):
- `preview-clips/previews/` 3,656 + `nm-deploy/` 1,175 = #520's 4,831, all present.
- `pins/` 285, `maps/` 19, `manifests/` 3, `export/` 4, `expanded-survey/` 2,
  top-level jobs/scripts 60 — all present (#544 PC-4); the 61st top-level file
  (`check-clips-vm.js`) is present in the vm-sweep evidence harness.
  `shots*` 26/29 present (15 via #538, 11 in vm-sweep evidence; the other 3
  are the solid-black SKIP captures).
- `app-copy/` 231/232 present; the 1 exception is HOLD (§5).
- `urban-reign/` clips 834 + previews 832 + shots 9 + top-level 18 = 1,693
  present (#1855 PC-3; the 19th top-level file was never in arcade.tsv).
  `wh/` 10/59 present (the rest SKIP, §6).
- `aki-n64/banks/` 15,753 present in WH; `aki-n64/previews/` 1,175 present
  (the nm-deploy set); 9 `previews-proof/` files present (dupes of in-repo
  nomercy previews).
- `koc2-vpw2-moveside/anim-side-by-side/` **all 21,764 present** (16,665 on
  koc2-raw + 2,948 via #515 + 2,151 other same). `sources/` 205/403 present.
- `godwithin-sources/` 147/147, `godwithin-we-devilwithin/` 265/265,
  `pac-toolchain/` 70/70, `uvpw-reverse-engineering/` 216/242 (26 SKIP),
  `ps2-arcade/` 27/28 (1 SKIP), `godwithin-build/` 6/11 (5 SKIP),
  `arcade-handoffs-2026-11-22/` 853/870 (14 HOLD + 3 SKIP),
  `ps2-player-push/` 1/1, `ps2-https-stopgap/player/play-ps2.html` 1/1.

**#1814 caveat (flag, not a blocker):** the 16,665 v11_mvs `.bin` files are
preserved ONLY on western-heart `muse/koc2-raw` (open PR #1814, 44,191 files)
— not on WH main. The branch head moved since the games survey
(`22bbad2c77c1` → `95bce45209bd`), but the compare shows 1 commit / 0 files
changed ("chore: re-trigger checks"), and the `jp/` subtree was re-fetched
fresh (49,363 blobs) — all 16,665 blobs verified present on the current head.
If #1814 never merges, that content lives only on a PR branch. No action for
this round (the content is in git, which is what "landed" means), but the
coordinator should know the branch is the only copy.

## §2 — LAND-GITHUB groups

### PS2-REC — PS2 player push records → Bannon `muse/wrestling-arcade` (NEW)

**5 files, 6,248 B, ~11 API calls.** The only genuinely new GitHub landing in
the entire 106,350-row inventory. Work product of the Nov 21–22 PS2-player
HTTPS-stopgap program: the pushed `site/` files themselves are already in the
repo (the sync record proves it; `player/play-ps2.html` matches
`arcade/play-ps2.html`), but these 5 program records were never landed.

| File | Bytes | What it is |
|---|---:|---|
| `ps2-https-stopgap/paths-batch1.txt` | 58 | Batch-1 push path list (`Play.wasm.b64.00/.01`) |
| `ps2-https-stopgap/paths-batch2.txt` | 105 | Batch-2 push path list (`.02`, `play-ps2.html`, `decode-wasm.sh`, README) |
| `ps2-https-stopgap/site.muse-github-snapshot-sync.json` | 566 | Snapshot-sync record: 2 arcade commits (`3fe9c3b63ca4`, `3131686756b9`) |
| `ps2-https-stopgap/verify-render.js` | 5,498 | Puppeteer verification harness for the Render HTTPS PS2 player (runs on the VM) |
| `ps2-player-push-paths.txt` | 21 | Push path list for the ps2-player-push (`arcade/play-ps2.html`) |

**Dest:** `docs/handoffs/ps2-player-push/` (all 5 files, flat names) — follows
the push-record-359 precedent (#496 → `docs/handoffs/push-record-359/`, which
also landed scripts alongside the record). **Base:** `muse/wrestling-arcade`
(the pushes went to arcade; coordinator merges arcade PRs). **Branch
suggestion:** `muse/land-ps2-player-records-r3`. **Dependencies:** none — can
land any time; no interaction with PC-1/PC-2. File list:
`groups/PS2-REC.tsv` (api_push.py manifest format).

### PLANNED-PC2 — aki-n64 → western-heart `main` (S3's plan; L4 queued)

**27,173 files, 762,201,814 B, ~27,310 API calls.** NOT re-planned here — S3's
groups, dests, and order stand; this survey re-verified every file's absence
from the fresh trees (20-file sample re-hashed + re-checked, §8) and produced
ready-to-push per-group file lists so the L4 lane does not re-derive them.

| Subgroup | Files | Bytes | Dest (WH main) | Est. calls | List |
|---|---:|---:|---|---:|---|
| `clips/` | 12,411 | 340,957,060 | `teardown/aki-n64/clips/` | ~12,470 | `groups/PC2-clips.tsv` |
| `previews/` (neither) | 8,978 | 391,806,189 | `teardown/aki-n64/previews/` | ~9,020 | `groups/PC2-previews.tsv` |
| `banks/` (neither) | 5,755 | 24,880,618 | `teardown/aki-n64/banks/` | ~5,780 | `groups/PC2-banks.tsv` |
| `maps/` | 11 | 2,650,393 | `teardown/aki-n64/maps/` | ~15 | `groups/PC2-maps.tsv` |
| top-level work product | 18 | 1,907,554 | `teardown/aki-n64/` | ~22 | `groups/PC2-toplevel.tsv` |

S3's order stands (banks-neither + maps + top-level first, then clips, then
previews); WH instruction-gate body required (6 sections, simulate locally).
`teardown/aki-n64/` confirmed ABSENT on WH main (fresh check) — no collision.
**Dependency:** spawns after PC-1 (L3) finishes, per the coordinator's
sequencing. The L4 lane MUST re-check base heads + re-run blob comparison at
push time (standing rule).

## §3 — IN-FLIGHT-PC1 (19,965 files / 3.83 GiB)

`preview-clips/converted/` → WH main, L3 lane (`lane-pc1/`, branch
`muse/land-converted-r3`) running now. Branch head verified =
s04 commit `93ab2db1a39e` (s01–s04 pushed, s05 in progress, s06–s15 queued).

| Slice | Subgroup | Files | Status |
|---|---:|---:|---|
| s01 | vpw2 | 988 | pushed |
| s02–s04 | koc2 (1–3900) | 3,900 | pushed |
| s05 | koc2 (3901–5090) | 1,190 | in progress |
| s06–s09 | koc2-chained | 5,090 | queued |
| s10–s15 | koc2-phases | 8,797 | queued |

**34-file note:** 34/1,022 vpw2 clips are byte-identical to files already on
Bannon arcade under `tools/preview-clips/pins/converted/vpw2/` (landed via
#544 PC-4 — the pins pipeline kept copies of 34 clips). They are counted
ALREADY-IN-REPO above, not here (19,965 + 34 = 19,999). Recommendation: the
PC-1 lane lands them anyway at the canonical WH dest — the master bank should
be complete at its home, and a copy under a different home in a different repo
is not a reason to drop them. Coordinator to confirm (decision D2).

## §4 — LAND-DRIVE (10,985 files / 0.53 GiB)

Regenerable Blender intermediates; Drive + repo manifest, per S3. Both sets
are already prepped by the Drive lane (U6/U7 manifests generated + verified);
**no new Drive work is planned here.**

| Group | Files | Bytes | Drive dest | Repo manifest |
|---|---:|---:|---|---|
| PC-2D `aki-n64/intermediates/` | 10,153 | 480,599,346 | `Bannon/aki-n64-intermediates/` | lands with PC-2 (`teardown/aki-n64/intermediates-manifest.tsv`) |
| PC-3D `urban-reign/intermediates/` | 832 | 85,738,343 | `Bannon/urban-reign-intermediates/` | already landed with PC-3 (#1855) |

File lists: `groups/PC2D-intermediates-drive.tsv`,
`groups/PC3D-intermediates-drive.tsv` (mirror the Drive lane's U6/U7
manifests in `lane-drive-round3/`). **Dependency:** the Drive job resume
(blocked on the shared rclone per-minute quota; coordinator/parent decision,
already flagged — dedicated OAuth client needs Mars's sign-in). Never delete
sources until verified on Drive AND Mars says so (standing rule).

## §5 — HOLD (15 files / 304,191 B)

| Files | Reason |
|---|---|
| `arcade-handoffs-2026-11-22/docs/handoffs/01–13.md` + `INDEX.md` (14 files, 300,385 B) | Stale Nov-22 handoff docs, never pushed. The handoff-docs phase writes FRESH docs — these bytes do not land (coordinator rule; hunts-docs §5 staleness table). |
| `preview-clips/app-copy/app/PREVIEW_CLIPS.md` (3,806 B) | One of S3's 12 app-copy differs: repo strictly newer (`moveset-creator/app/PREVIEW_CLIPS.md` on arcade, blob `b147f7c6ae1a` vs local `d0d1e2540b`). Landing would regress. The other 11 differs files are NOT in this inventory (they match Bannon-main blobs). |

No secrets in this inventory (the sweep found exactly 1 genuinely sensitive
file on the whole machine — `mpersona-scaffold/.env` — which is not an
arcade-topdir file). No active-lane files, no paused-program files: the
inventory's topdirs contain no live-lane workdirs.

## §6 — SKIP (514 files / 708,652,438 B)

| Reason | Files | Bytes | Detail |
|---|---|---:|---|
| games survey skip-upstream | 199 | 690,588,178 | moveside `sources/` vendored clones 196 (VPWStudio, vpw2-decomp, akiarc, akitext, kactusken, Duda, xentax, RHDN… — re-cloneable; the 2 `SOURCES.md` docs are MS-1, not skipped) + DuckStation AppImage 96 MB + EmulatorJS 7z ×2 576 MB (hashes verified vs repo `VERSION.md` #508) |
| S3 (aki-n64/urban-reign) | 165 | 10,289,032 | aki-n64 proof dupes 91 (byte-identical to previews//intermediates/ — land once) + run logs 25 (summarized in REPORT.md, 0 failures) + urban-reign `wh/` stale clone snapshot 49 (3 root docs would REGRESS WH main; `.git` never lands) |
| S1 (browser state) | 112 | 7,338,283 | `preview-clips/.chrome-profile-live/` — Chromium profile state, regenerable |
| games survey skip-junk | 26 | 11,564 | UVPW transient yt-dlp artifacts (`.err`/`.log`/`.done`/URL files) |
| games survey skip-stale | 6 | 224,667 | godwithin-build pre-landing inputs 5 (main has newer post-landing versions, commit `8044e5334+`) + ps2-arcade `nav2-A-up.png` (repo has the newer Nov 21 capture) |
| hunts survey-only | 3 | 179,480 | push-staging `app.js` + `index.html` (pre-push app code, differs from landed #359 blobs) + `push-progress.log` (ephemeral) |
| S2 images SKIP | 3 | 21,234 | `preview-clips/shots/` 3 solid-black failed captures (7,078 B each, byte-identical) |

Note: 9 `previews-proof/` files and 70 `wh/` files that S3 classed SKIP are
counted ALREADY-IN-REPO here instead — their blobs matched the fresh trees
(proof dupes of in-repo nomercy previews; wh/ files byte-identical to WH main).
The stronger verdict governs; nothing is lost either way.

## §7 — BANNON-HALF misclassifications: NONE

The sweep's "arcade-owned" flag is purely path-based (`ARCADE_TOP`: the 13
topdirs + `ps2-player-push-paths.txt` in `classify.py`), and this survey finds
**zero misclassifications**: no `bannon-*` workdir paths, no Bannon-side
content, no files the coordinator's records assign to the Bannon half. Two
judgment calls, both resolved against reclassification:

- `godwithin-*` (412 files) is Bannon's story-mode content by topic, but the
  coordinator's records treat it as arcade scope (round-2 games lane #515
  landed it to web-upgrade; the sweep's ARCADE_TOP lists it explicitly). All
  412 are ALREADY-IN-REPO regardless — reclassification would change nothing.
- `2k26-preextracted-hunt/` (Bannon-side, S3 HOLD) and the `bannon-*`
  workdirs are correctly ABSENT from arcade.tsv — the sweep never flagged them.

## §8 — Spot-checks (absence proofs)

The task asks for 20-file samples on the 5 largest LAND-GITHUB groups. There
is exactly ONE new LAND-GITHUB group (PS2-REC, 5 files), so the spot-check was
extended to the largest not-in-repo verdict groups — every sampled file
re-hashed fresh from disk (bypassing `hashes.tsv`) and re-looked-up against
the combined fresh trees (172,791 distinct blobs):

| Group | Sampled | Pass | Fail |
|---|---:|---:|---:|
| PLANNED-PC2 (absence) | 20 | 20 | 0 |
| IN-FLIGHT-PC1 (absence from main branches) | 20 | 20 | 0 |
| LAND-DRIVE (absence) | 20 | 20 | 0 |
| LAND-GITHUB-NEW / PS2-REC (absence; all 5) | 5 | 5 | 0 |
| ALREADY-IN-REPO (positive control — presence) | 20 | 20 | 0 |
| **Total** | **85** | **85** | **0** |

Full results in `spotcheck.json`. Separately: 52,166 reused sweep hashes were
spot-checked by re-hashing 200 files — 0 mismatches (`hash_report.json`).

## §9 — Decisions needed (coordinator)

- **D1 — PS2-REC dest:** `docs/handoffs/ps2-player-push/` on
  `muse/wrestling-arcade` proposed (push-record-359 precedent). Alternatives:
  `docs/evidence/ps2-player-push/` or split the verify script to `tools/`.
  5 files, ~11 calls, no dependencies — land any time.
- **D2 — PC-1's 34 byte-dupes:** land anyway at the canonical WH dest
  (recommended — master bank complete at its home) or drop from PC-1? The L3
  lane is mid-push (s05); a drop decision must reach it before s01 is
  re-verified — but s01 already pushed, so dropping now would mean a follow-up
  cleanup, not a save. Recommend: land anyway, note the dupes in the PR body.
- **D3 — PC-2 spawn timing:** L4 spawns after PC-1 finishes (standing
  sequence). The per-group lists in `groups/` are ready; the lane re-checks
  heads + re-runs blob comparison at push time.
- **D4 — Drive resume (U6/U7 + the rest):** already with the coordinator/
  parent (shared rclone quota; dedicated OAuth client needs Mars's sign-in).
  Nothing new from this survey.
- **D5 — #1814 (koc2-raw) merge:** the 16,665 v11_mvs `.bin` files live ONLY
  on that open PR branch. Merging #1814 (or otherwise preserving `raw/`) is a
  western-heart decision, not this round's — flagged here so it isn't lost.

## §10 — Open questions

- None blocking. Minor accounting note: ~2,450 files exist on disk under the
  13 arcade topdirs but are NOT in arcade.tsv (e.g. moveside `sources/` .git
  internals 1,437; arcade-handoffs 420; godwithin-we-devilwithin 169). The
  sweep classified those IN-REPO (vs main) or EXCLUDED (.pyc/.git/venv) — they
  are accounted for, not unlanded work, and out of this survey's scope.
- `.chrome-profile-live/` is a LIVE dir (112 files at sweep walk, 199 on disk
  now). The verdict (SKIP, browser state) holds regardless of growth.

## §11 — Surprises

1. **Only 5 genuinely new GitHub files in 106,350 rows.** Rounds 2+3 + prior
   work had already covered the arcade inventory almost completely — this
   reconciliation's main finding is how little is left.
2. **45% already in-repo** (47,691), including ALL of godwithin-* (412),
   pac-toolchain (70), anim-side-by-side (21,764), previews/nm-deploy (4,831),
   and the full PC-4 set — the round-2 lanes + #520/#544 did the bulk of it.
3. **The 16,665 `.bin` files are on a PR branch, not main** (#1814) — preserved
   in git, but a single open PR is their only home (§1 caveat).
4. **34 PC-1 clips duplicate pins/ copies** already on arcade (#544) — the
   pins pipeline kept its own converted/ copies (§3).
5. **Zero anomalies, zero missing, zero size-changed.** All 106,350 files are
   still on disk exactly as the sweep walked them ~7 hours earlier; every
   survey verdict that predicted a repo match was confirmed by fresh-tree blob
   comparison, and every predicted absence was confirmed too.
6. **The sweep's classification was exact:** 0 inventory files match any
   Bannon-main blob (78,940 + 219 delta checked) — arcade.tsv is precisely the
   not-in-main set it claims to be.
7. **app-copy's 12 "differs" files are not in this inventory at all** — they
   match Bannon-main blobs (the snapshot's older app files == main's live
   files). Only `app/PREVIEW_CLIPS.md` is in scope, as HOLD.

## §12 — Method + caveats

- **Hashes:** git blob SHA1 (`sha1("blob <len>\\0" + bytes)`), streaming.
  52,166 reused from the sweep's `hash_results.tsv` (file unchanged: size
  match + mtime ≤ sweep end 2026-11-24T03:54Z; 200/200 re-hash spot-checks
  match); 54,184 hashed fresh. 0 missing, 0 unreadable, 0 size-changed.
- **Trees:** arcade full recursive (fresh); WH 8 `teardown/` subtrees +
  koc2-raw `jp/` subtree (fresh); web-upgrade 11 targeted subtrees (fresh) —
  the subtrees covering every dest the round-2/3 surveys used on web-upgrade
  (Branch A, #507, #493/#495, #509 homes). A full web-upgrade tree was not
  fetched (recursive truncates at ~50k entries; a per-topdir walk would cost
  ~40 more calls); the targeted set covers every plausible home for arcade
  content, and the 0-anomaly result (every games-survey "same"/"land" verdict
  confirmed) corroborates the coverage. Residual risk: an arcade.tsv blob
  sitting on web-upgrade outside the 11 fetched subtrees would read as
  not-in-repo — bounded to files no survey ever placed on web-upgrade, and the
  L4/PS2-REC landing lanes re-run blob comparison at push time anyway.
- **Main:** the sweep's complete @ `74d6a41c` tree (78,940 distinct SHAs) plus
  the full delta to `435ef503c7` (17 merged PRs, 219 blobs via PR files
  endpoints). Removals from main in the delta cannot create false
  ALREADY-IN-REPO verdicts (arcade.tsv files were not in main to begin with).
- **Manifests joined:** creator (0 hits — no overlap), games (22,934),
  hunts-docs (870), gallery-anim (0 — no overlap), S1 hidden (13), S2 images
  (260), S3 remainder (group rules + both neither-lists, 14,733), PC-1 lane
  manifest (19,999). 58,798 rows covered by ≥1 per-file source; the rest by
  S3 group rules + fresh-tree comparison.
- **Heads move:** all verdicts rest on the heads in the table above. Landing
  lanes re-check heads + re-run blob comparison at push time (standing rule).

## §13 — Files produced (this directory)

- `manifest.tsv` — per-file rows for all 106,350 files (src, size, git SHA,
  verdict, dest-or-reason, evidence).
- `LANDING-PLAN.md` — this file.
- `groups/PS2-REC.tsv` — the 5 NEW files (api_push.py manifest format).
- `groups/PC2-{clips,previews,banks,maps,toplevel}.tsv` — PC-2 subgroup lists
  (27,173 files, ready for the L4 lane).
- `groups/PC2D-intermediates-drive.tsv`, `groups/PC3D-intermediates-drive.tsv`
  — Drive set lists (mirror the Drive lane's U6/U7 manifests).
- `verdicts.json`, `summary.json`, `anomalies.tsv` (0 rows),
  `spotcheck.json` (85/85), `hash_report.json`, `fetch_log.json`,
  `coverage_summary.json`, `uncovered_paths.txt`.
- `_trees/` — the fresh trees fetched for this survey.
- `01_load.py`–`07_plan.py` — the survey scripts (re-runnable).
