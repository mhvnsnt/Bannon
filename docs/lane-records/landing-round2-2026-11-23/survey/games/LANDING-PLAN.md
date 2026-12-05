# Landing Plan — Round 2, Lane 3 (games + emulators + English patches)

Survey date: 2026-11-23 ~11:08–12:00 EST. Read-only survey; nothing was pushed,
merged, or deleted. Companion file: `manifest.tsv` in this directory
(35,836 rows: local path, size, sha256, status, action, destination, notes).

## Verified repo heads (at survey time)

| Repo / branch | Head | Tree state |
|---|---|---|
| Bannon `main` | `4f02c16435` | complete, 32,255 blobs |
| Bannon `muse/web-upgrade` | `2509b03a2d31` ⚠️ | TRUNCATED (49,046 blobs fetched) |
| Bannon `muse/wrestling-arcade` | `020c0a6779` | complete, 11,987 blobs |
| western-heart `main` | `72fead4357` | TRUNCATED (56,010 blobs fetched) |
| western-heart `muse/koc2-raw` | `22bbad2c77c1` | TRUNCATED (62,699 blobs fetched) |
| wrestling-game `main` | `9dd4c61e01` | complete, 10,919 blobs |
| steam-games-list `main` | `3f5e272e` | complete, 3 blobs |

⚠️ `muse/web-upgrade` moved since the 11:05 snapshot (`cc12d56668` → `2509b03a2d31`).
The landing lane MUST re-check every base head at push time (the web-upgrade base
moves every ~20 min while the coordinator merges).

**Truncation handling (important):** the recursive tree API returns `truncated:true`
for web-upgrade, western-heart main, and koc2-raw. Absence from a truncated tree
proves nothing. This survey verified the blind spots by fetching COMPLETE
recursive subtree trees for western-heart `teardown/virtual-pro-wrestling-2/`
(28,388 blobs), `teardown/wwf-no-mercy/` (24,041), `teardown/wmxix/` (14,090),
`teardown/wwe-wrestlemania-xix/` (160), `teardown/wwe2k19/` (1,678), and
`teardown/urban-reign/` (4,648), plus targeted contents-API checks. That pass
changed the verdicts materially: vpw2-english-complete went from 0/104 to 47/104
already in repo, no-mercy-reextract 81→117, moveside 16,677→19,054.

**Method:** every local file (28,316, 5.55 GB logical) was hashed (sha256 + git
blob sha1) and matched against 13 repo trees by exact blob sha. `same` = byte-identical
content already in a repo (location in manifest). `differs` = basename exists in a
repo but content differs — most are false positives (generic names like WORKLOG.md,
REPORT.md, manifest.json); the real same-file diffs were resolved individually by
commit date (see per-group notes). `missing` = content not found in any fetched tree
(incl. the complete subtrees above). `.git` dirs, `__pycache__`, and caches were
excluded as runtime junk.

## Known-state verification (from the task brief)

1. **KoC2 English / PR #1814 — CONFIRMED open + mergeable.** Head `22bbad2c77c1`,
   base `main`, title "Land KoC2 raw files (ISOs, extracts, kactusken v0.2)".
   The PR files endpoint 422s (too many files); verified via tree instead: the
   branch adds ONLY `raw/king-of-colosseum-2/` — `jp/` 44,090 files (full ISO
   extract), `english/` 48 files (English ISO in 47×99 MB parts + manifest),
   `hybrid/` 52 files, `README.md`. **The local `koc2-english/` workdir does NOT
   match the branch:** the branch holds raw ISO data only. The lane's tools/docs/
   data/work products (226 files, 88 MB) are NOT on the branch — only 3 files
   match (noop `.bin`s that are JP-extract files). 10 tools/data files exist in
   Bannon main under `docs/verify-program/lanes/w2-jp-re/work/` (a lane record,
   not a canonical home). This round lands the work products to a NEW
   `teardown/king-of-colosseum-2/` home on western-heart main (Branch B); the
   raw branch is untouched.
2. **PS2 player push — CONFIRMED.** Commit `8a541623` (2026-11-21) modified ONLY
   `arcade/play-ps2.html` (+238/−21). `ps2-player-push/arcade/play-ps2.html` is
   byte-identical to the repo file — nothing left to land from that dir.
   `ps2-arcade/` still has 30 local-only files: 29 nav2/nav3/nav4 test PNGs
   (11.8 MB) + the nav2-B-circle fix (below).
3. **Toukon English — mostly landed already; flip still gated.** Local
   `toukon-english/` is 28/38 already in western-heart
   `teardown/toukon-retsuden/` (all 25 tools + WORKLOG + BROWSER-QUEUE). The
   CHD (`tr1-fullen.chd`, 372,039,105 B, file SHA-1 `6e2b31dc…`) lives on the
   Oracle VM (`/home/ubuntu/toukon-english/`) AND is already in the repo as
   `teardown/toukon-retsuden/work/tr1-fullen.chd.part000–003` (+ `.bin` parts,
   cues, QA shots). Only the 10 proof-shot PNGs (5.6 MB) are local-only.
   The **games.json flip is NOT committed**: `arcade/games.json` on
   `muse/wrestling-arcade` still has toukon `coming_soon` (blob `9049f2e8`,
   unchanged). The flip is prepared (spec in `toukon-english/BROWSER-QUEUE.md`;
   deployed test flip live on the VM) but BLOCKED on the live PCSX ReARMed
   browser test (needs the parent/browser — subagents have none). No
   `games.json.new` file exists locally; the flipped games.json lives deployed
   at `/var/www/arcade/games.json` on the VM (+ `games.json.bak-toukon-test`).
4. **2k26 dirs — overlap flagged, GLBs NOT planned.** `2k26-extraction/` (52 files,
   3.7 MB: arena `.jsfb` defs, render scripts, renders) and the hunt reports/
   tooling/manifests in `2k26-preextracted-hunt/` (228 files, 13.0 MB) are
   arcade-side and planned (Branch C). The 197 Bannon-side files (3.06 GB:
   `downloads/` mod packs 2.68 GB + `extracted/` `.mcd`/`.dds` 324 MB) are
   flagged `bannon-side` in the manifest and NOT planned here.
5. **Big binaries → Drive + manifest, NOT GitHub.** 13 files, 718.4 MB (list below).
   One precedent noted: `vpw2-english-complete.z64` (33.5 MB) is ALREADY in
   GitHub at `teardown/virtual-pro-wrestling-2/english-complete/` — the landing
   lane may follow that precedent for the other two VPW2 ROMs if Mars prefers,
   but the default per this brief is Drive.

## Totals

| Action | Files | Size |
|---|---|---|
| `land` (new files to GitHub) | 4,757 | 366.1 MB |
| `land-update` (overwrite/extend in repo) | 4 | 0.04 MB |
| `same` (already in a repo) | 21,472 | 317.3 MB |
| `drive` (Drive + manifest in repo) | 13 | 718.4 MB |
| `bannon-side` (flagged, not planned here) | 197 | 3,056.3 MB |
| `skip-junk` (runtime junk / temp / regenerable) | 423 | 294.5 MB |
| `skip-upstream` (re-downloadable / re-cloneable) | 1,397 | 783.7 MB |
| `skip-stale` (repo has a newer version) | 16 | 1.2 MB |
| `skip-dupe` (identical copy landed once) | 37 | 13.6 MB |
| `dangling` (symlinks, targets deleted) | 7,520 | 0 |
| **Total surveyed** | **35,836** | — |

## Per-group summary

| Group | Total | Same | Land | Drive | Skip | B-side | Dangling | Land MB |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| 2k26-extraction | 52 | 0 | 52 | 0 | 0 | 0 | 0 | 3.7 |
| 2k26-preextracted-hunt | 425 | 0 | 228 | 0 | 0 | 197 | 0 | 13.0 |
| duckstation | 1 | 0 | 0 | 0 | 1 | 0 | 0 | 0 |
| emulatorjs-upstream | 2 | 0 | 0 | 0 | 2 | 0 | 0 | 0 |
| godwithin-build | 14 | 1 | 8 | 0 | 5 | 0 | 0 | 0.1 |
| godwithin-sources | 147 | 0 | 119 | 0 | 28 | 0 | 0 | 28.3 |
| godwithin-we-devilwithin | 318 | 47 | 271 | 0 | 0 | 0 | 0 | 11.0 |
| koc2-bodytex-map | 156 | 72 | 84 | 0 | 0 | 0 | 0 | 1.0 |
| koc2-disk-decision | 406 | 15 | 391 | 0 | 0 | 0 | 0 | 35.5 |
| koc2-download-link | 1 | 0 | 1 | 0 | 0 | 0 | 0 | 0.0 |
| koc2-english | 633 | 13 | 226 | 6 | 388 | 0 | 0 | 88.3 |
| koc2-newer-models | 33 | 1 | 32 | 0 | 0 | 0 | 0 | 4.8 |
| koc2-vpw2-moveside | 30,915 | 19,054 | 2,948 | 0 | 1,393 | 0 | 7,520 | 150.7 |
| no-mercy-reextract | 162 | 117 | 19 | 1 | 25 | 0 | 0 | 1.4 |
| no-mercy-rom | 2 | 0 | 0 | 2 | 0 | 0 | 0 | 0 |
| pac-toolchain | 71 | 0 | 71 | 0 | 0 | 0 | 0 | 0.8 |
| ps2-arcade | 78 | 47 | 30 | 0 | 1 | 0 | 0 | 11.9 |
| ps2-player-push | 1 | 1 | 0 | 0 | 0 | 0 | 0 | 0 |
| steam-games-list | 2 | 2 | 0 | 0 | 0 | 0 | 0 | 0 |
| toukon-english | 38 | 28 | 10 | 0 | 0 | 0 | 0 | 5.6 |
| uvpw-reverse-engineering | 312 | 70 | 216 | 0 | 26 | 0 | 0 | 9.8 |
| vpw2-english-complete | 104 | 47 | 50 | 4 | 3 | 0 | 0 | 0.4 |
| wrestling-full-pull | 1,945 | 1,939 | 5 | 0 | 1 | 0 | 0 | 0.0 |
| wrestling-game-coverage | 18 | 18 | 0 | 0 | 0 | 0 | 0 | 0 |

## Landing batches

### Branch A — Bannon `muse/landing-round2-games`, base `main@4f02c16435`
**3,700 files, 217.3 MB, ~3,715 API calls** (1 blob call per file + ~15 overhead).

| Group | Files | Size | Destination on branch |
|---|---:|---:|---|
| koc2-vpw2-moveside | 2,948 | 150.7 MB | `assets/moves/vpw2-koc2/source/anim-side-by-side/` (clips, renders, work, proof docs) + `source/work/koc2-rosterdb.json` |
| godwithin-we-devilwithin | 271 | 11.0 MB | `docs/godwithin-sources/we-devilwithin/` (structure preserved) |
| godwithin-sources | 119 | 28.3 MB | `docs/godwithin-sources/sources/mdickie/{sourcecodes,archives,guides}/` + `sources/bethesda/xedit-dist/` |
| ps2-arcade | 30 | 11.9 MB | `docs/evidence/vm-sweep-2026-11-21/ps2test/` (flattened names, incl. nav2-B-circle fix) |
| uvpw-reverse-engineering | 216 | 9.8 MB | `docs/northstars/UVPW_DESIGN.md`, `docs/northstars/sources/uvpw/{wayback,wayback-gack,tools,transcripts}/` |
| koc2-newer-models | 32 | 4.8 MB | `docs/2k26-newer-models/` |
| pac-toolchain | 71 | 0.8 MB | `tools/pac-toolchain/{ooz,yukesbpe}/` |
| godwithin-build | 8 | 0.1 MB | `tools/godwithin-we-dw/landing-record/` |
| wrestling-full-pull | 5 | 0.02 MB | `assets/moves/wmxix-{specials-99,dedupe-note,animations-FORMAT}.md`, `assets/creation/wmxix-caw-note.md`, `tools/gh_list.py` |

### Branch B — western-heart `muse/landing-round2-games`, base `main@72fead4357`
**780 files, 132.1 MB, ~795 API calls.**

| Group | Files | Size | Destination on branch |
|---|---:|---:|---|
| koc2-disk-decision | 390 | 35.5 MB | `teardown/king-of-colosseum-2/disk-decision/` (structure preserved; the 2 play-ps2 htmls go to Branch D, see below — only `play-ps2-orig.html` needs landing, `play-ps2-repo.html` is byte-identical to Bannon `arcade/play-ps2.html`) |
| koc2-english | 226 | 88.3 MB | `teardown/king-of-colosseum-2/english/{tools,data,docs,work,sources,pcsx2}/` (incl. kactusken v0.2 zip, built `-en/-fw/-f` bins, 138 PCSX2 QA shots, logs) |
| koc2-bodytex-map | 84 | 1.0 MB | `teardown/king-of-colosseum-2/bodytex-map/` |
| vpw2-english-complete | 50 | 0.4 MB | `teardown/virtual-pro-wrestling-2/english-complete/work/{beta3-text,still-jp,clean-text}/` + `work/beta3-*.bin`, `work/beta3-survey.json` |
| no-mercy-reextract | 19 | 1.4 MB | `teardown/wwf-no-mercy/tools/` (3 updates + 3 new wh_ variants) + `misc/` (inventories/checks) |
| toukon-english | 10 | 5.6 MB | `teardown/toukon-retsuden/work/nav5-*.png` |
| koc2-download-link | 1 | 0.003 MB | `teardown/king-of-colosseum-2/download-link/WORKLOG.md` |

### Branch C — Bannon `muse/landing-round2-2k26`, base `muse/web-upgrade@2509b03a2d31`
**280 files, 16.7 MB, ~295 API calls.** (Re-check the head at push time — this base moves fast.)

| Group | Files | Size | Destination on branch |
|---|---:|---:|---|
| 2k26-preextracted-hunt | 228 | 13.0 MB | `docs/2k26-preextracted-hunt/` (REPORT, hunt docs, HUNT-*.sha256, scripts, `raw/` PWM dumps) |
| 2k26-extraction | 52 | 3.7 MB | `2k26-raw/extracted/2k26/arena-defs/` (32 `.jsfb` + walk json) + `docs/2k26-arena-extraction/` (REPORT, scripts, renders, logs) |

### Branch D — Bannon `muse/landing-round2-arcade`, base `muse/wrestling-arcade@020c0a6779`
**2 files, ~10 API calls.**
- `koc2-disk-decision/play-ps2-orig.html` → `arcade/research/ps2/play-ps2-orig.html`
- Edit `arcade/emulatorjs/VERSION.md`: add a 4.3.0-pre record — file
  `4.3.0-pre.7z`, 272,494,929 bytes, SHA-256
  `0949d75fa5cff05c47e0431443dad6b65e2ebc5f1517cbb09f3d671236d3effd`,
  status: prerelease archive on local disk, unevaluated (blob stays off GitHub
  per the VERSION.md policy; the 4.2.3 blob's sha256 was verified to match the
  recorded `07d451bc…`).

**Total GitHub landing: 4,761 files, 366.1 MB, ~4,815 API calls.** Push tooling
note: keep transport batches ≤ ~3 MB escaped (known 413 limit) — the 366 MB
splits into ~122 batches by size, but blob creation is one call per file either way.

## Drive + manifest (13 files, 718.4 MB)

Upload to Drive; put a manifest (path, size, sha256 — all in `manifest.tsv`)
in the repo next to the related work (Branch B for KoC2/No Mercy/VPW2 items).

| File | Size | Notes |
|---|---:|---|
| `koc2-english/work/built/KC2FIRE-f.000` | 244,441,088 | Final built patched AFS (English). Rebuildable via `kc2_rebuild.py` |
| `koc2-english/work/KC2FIRE.000.test` | 244,441,088 | Test build of the patched AFS |
| `koc2-english/pcsx2/bios/ps2_bios_official.zip` | 13,380,830 | Sony PS2 BIOS firmware |
| `koc2-english/pcsx2/bios/scph39001.bin` | 4,194,304 | PS2 BIOS |
| `koc2-english/pcsx2/bios/scph39001.NVM` | 1,024 | BIOS NVM |
| `koc2-english/pcsx2/bios/scph39001.MEC` | 4 | BIOS MEC |
| `vpw2-english-complete/vpw2-clean.z64` | 33,554,432 | Clean VPW2 ROM |
| `vpw2-english-complete/Virtual Pro Wrestling 2 - Oudou Keishou (Japan)(English Patch).z64` | 33,554,432 | Beta-3-patched ROM |
| `vpw2-english-complete/vpw2-english-complete.zip` | 25,954,991 | Complete patch distribution |
| `vpw2-english-complete/vpw2-english-beta3.zip` | 25,887,786 | Beta-3 distribution |
| `no-mercy-rom/WWF No Mercy (USA) (Rev-A).z64` | 33,554,432 | No Mercy ROM (same file as reextract/run copy — ONE Drive copy) |
| `no-mercy-rom/no-mercy-rev-a.zip` | 25,911,506 | No Mercy ROM zip |
| `no-mercy-reextract/run/WWF No Mercy (USA) (Rev-A).z64` | 33,554,432 | Duplicate of the no-mercy-rom copy — do not upload twice |

## Bannon-side overlap — flagged, NOT planned (197 files, 3,056.3 MB)

`2k26-preextracted-hunt/downloads/` (30 files, 2.68 GB: community mod-pack
`.rar`/`.zip` incl. SCOTTISH WARRIOR PACK 521 MB, Fiend Port 333 MB, VISIONARY
PACK 267 MB; plus `downloads/github/` tool checkouts incl. a 41 MB AuroraForge
zip) and `extracted/` (167 files, 324 MB: `.mcd` 53 MB + `.dds` 277 MB +
`.mtls`/`.hpl`/`.jmtl` for 5 backports: Goldust, Daniel Garcia, Eddie SS2005,
Kelly Kelly, HBK SS97). These are the Bannon side's conversion inputs.
Recommendation for that side: Drive + manifest (the packs are re-downloadable
from PWM/modding sources; the extracted `.mcd`/`.dds` are the pre-extracted
2K26 models awaiting GLB conversion). The `downloads/github/` tools
(backporter, portit, animit, vcmodel, stringdb_cryptor) are public GitHub
repos — re-cloneable; Bannon already has its own AnimIT copy
(`tools/2k26-clips-animit/`).

## Skips (1,873 files, 1,093 MB) — rationale

- **skip-upstream (1,397 / 783.7 MB):** vendored public clones — moveside
  `sources/aki/` (VPWStudio incl. 48 MB NuGet package cache, vpw2-decomp incl.
  `qemu-irix` binary, akiarc, akitext) + `sources/koc2/` (kactusken, Duda,
  xentax, RHDN…); DuckStation AppImage (96 MB, re-downloadable); EmulatorJS
  7z archives (576 MB, upstream releases); VPW2 compiled `akitext`/`aki_lzss`
  (C sources already in repo). All documented in the lanes' SOURCES.md files.
- **skip-junk (423 / 294.5 MB):** koc2-english `pcsx2/squashfs-root/` (384 files,
  234 MB — extracted AppImage) + PCSX2 AppImage (60 MB) + test memcards;
  UVPW transient yt-dlp artifacts (`.err`/`.log`/`.done`/`_capt_url.txt`, 26);
  no-mercy PR-body `.md`s (bodies already on GitHub — #1758–61 merged, #1762
  open), `fresh-clone/` (scratch western-heart clone), `guards/` copies,
  `v3.err`; VPW2 `temp_out.lzss`. (`.git` dirs + `__pycache__` were excluded
  from the inventory entirely.)
- **skip-stale (16 / 1.2 MB):** repo has a newer version — godwithin-build's 4
  landed files + harness (main edited post-landing, commit `8044e5334+`);
  no-mercy `MOVE-ANIM-MAP.md` (Bannon Nov 21), `FORMAT.md` (Bannon Nov 22),
  `extract_all_anims_w3c.py` (wh Nov 19 16:06Z), `manifest.json` (superseded by
  the W3c re-extract), `wh_assembly_manifest.json` (wh Nov 19 14:09Z, PR #1759),
  full-rom/work tool variants (tools-rewired versions already in repo);
  ps2 `nav2-A-up.png` (repo has the newer Nov 21 capture); full-pull
  `CONVERSION-NOTE.md` (repo Nov 19 13:48Z).
- **skip-dupe (37 / 13.6 MB):** identical content landed once — godwithin-sources
  27 `extracted/archives/*.zip` == `sourcecodes/*.zip` (+ `hardtime_code.zip`
  dup); moveside `rosterdb-movesets.json` == `work/koc2-rosterdb.json`;
  no-mercy `wm_*` tools == `wh_*` tools, `manifest-old.json` == `manifest.json`.

## Dangling symlinks — 7,520, no action

`koc2-vpw2-moveside/work/kc2-extracted/DATA/KC2FIRE_000/*.bin` (7,519) + 1 more
elsewhere in the group are ALL dangling: they point at
`/home/hatch/workspace/grok-declined-items/lane-koc2/extract/kc2fire000/fileNNNNN.bin`,
a directory that no longer exists (removed by an earlier cleanup). There is no
content to land. The underlying data is reproducible from the KC2FIRE archive
already on the koc2-raw branch (`raw/king-of-colosseum-2/jp/KC2FIRE.000`) via
`kc2_extract.py`, and 16,665 of the sibling MVS-extract files are already in
that branch. Listed individually in `manifest.tsv` (status `dangling`).

## Nothing to do (already fully landed)

- `ps2-player-push/` — 1/1 in repo (commit `8a541623`).
- `wrestling-game-coverage/` — 18/18 in `wrestling-game@main`. NOTE: the local
  clone is 2 commits BEHIND origin (HANDOFF.md + merge of PR #24) — it needs a
  `pull`, not a push.
- `steam-games-list/` — 2/2 in `steam-games-list@main`. NOTE: local clone is 2
  commits BEHIND origin (HANDOFF.md + merge of PR #2) — pull, not push.

## Blockers / open questions for the landing lane

1. **Toukon games.json flip — BLOCKED on the live browser test.** Do not commit
   the flip until PCSX ReARMed boots `tr1-fullen.chd` in the console (spec:
   `toukon-english/BROWSER-QUEUE.md`, URL `http://132.145.194.139/play.html?game=toukon`).
   On PASS: commit the flipped `arcade/games.json` to `muse/wrestling-arcade`
   (base blob `9049f2e8`); toukon → `playable`, core `psx`, rom
   `roms/toukon-fullen.chd`, romSha1 `6e2b31dc418a2f1134f93ebbc77603c8d6246390`,
   romSize `372039105`. On FAIL: revert the deployed games.json from
   `games.json.bak-toukon-test`; do not commit. The hybrid card needs its own
   test before its flip. (Per the WORKLOG; no merges without Mars's visual
   confirmation.)
2. **Diff-first items (small deltas — verify before overwriting):**
   `no-mercy-reextract/full-rom/tools/{anim_extract,extract_all_models,extract_textures}.py`
   vs the repo versions (local Nov 19, repo Oct 19/24; the anim_extract delta
   is a ROM-path change to an env var); `vpw2-english-complete/work/clean-text/0068.txt`
   vs repo `text/0068.txt` (different sizes — land local as a preserved copy,
   do not overwrite); `godwithin-we-devilwithin/.../Manual.pdf` vs the
   alt-sources copy (land with the set, do not overwrite the alt-sources one).
3. **PR #1814 (western-heart `muse/koc2-raw`) is still open + mergeable.** This
   round does not touch that branch. After it merges, Branch B's
   `teardown/king-of-colosseum-2/` complements `raw/king-of-colosseum-2/` with
   no path conflicts.
4. **Wrestling-game mirror drift (noted, not actioned):** `wrestling-game`
   `teardown/wwf-no-mercy/tools/` holds the same Oct 19 tool versions this round
   updates in western-heart. The mirror process owns syncing them; this round
   updates western-heart only (the fuller set: 14 tools vs 7).
5. **Heads move:** re-verify every base head at push time, especially
   `muse/web-upgrade` (moved during this survey) and `main` (coordinator merges
   every ~20 min). Verify base file SHAs at push time, not just fetch time.

## Repo-only content (in repos, not in these workdirs — no action)

Counts are repo blobs whose content is absent from the local inventory, in the
surveyed subtrees (a sanity signal that the repos hold far more than these dirs):

- Bannon main: `arcade/` 52 files (4.4 MB), `assets/data/godwithin/` 14,
  `docs/godwithin-sources/` 993 (43.3 MB), `docs/GOD_WITHIN_WE_DEVILWITHIN.md`,
  `docs/lane-records/uvpw-wireup/` 1.
- Bannon web-upgrade: `2k26-raw/` 34 (725 MB), `alt-sources/wwe2k19/` 1,102
  (2.74 GB), `alt-sources/wwe2k22/` 11,931 (5.70 GB).
- Bannon wrestling-arcade: `arcade/` 237 (252 MB — the EmulatorJS cores + covers).
- western-heart main: `teardown/toukon-retsuden/` 95 (1.07 GB — the CHD/BIN parts),
  `teardown/urban-reign/` 4,554 (1.60 GB, complete subtree count).
- western-heart koc2-raw: `raw/` 32,266+ (21.4 GB in the fetched prefix; full
  `raw/` is 44,191 files).
- western-heart subtrees (complete): `teardown/virtual-pro-wrestling-2/` 25,625
  (127.6 MB), `teardown/wwf-no-mercy/` 21,813 (87.6 MB), `teardown/wmxix/`
  12,703 (165 MB), `teardown/wwe2k19/` 1,504 (684 MB),
  `teardown/wwe-wrestlemania-xix/` 154 (3 MB).
- wrestling-game: `teardown/wwf-no-mercy/` 6 (31 KB).

## Survey artifacts (in this directory)

- `manifest.tsv` — the per-file manifest (35,836 rows).
- `_inventory.json` — local file inventory with sha256 + git blob sha1.
- `_matched.json` — match results with repo locations per file.
- `_breakdown.txt` — per-group breakdown (same/differs/missing detail).
- `_trees/` — fetched repo tree JSONs (5 branch trees + 2 small-repo trees +
  6 complete western-heart teardown subtree trees).
- `_fetch_trees.py`, `_inventory.py`, `_match.py`, `_breakdown.py`,
  `_build_manifest.py`, `_checks*.py`, `_fetch_subtrees.py` — the survey scripts
  (read-only; token loaded from `~/workspace/mpersona-scaffold/.env`, never printed).
