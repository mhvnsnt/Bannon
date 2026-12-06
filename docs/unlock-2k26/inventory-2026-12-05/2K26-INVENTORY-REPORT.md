# 2K26 accounting — repo inventory (API-only, read-only)

Measured 2026-12-06 00:37–01:52 UTC via `./gh.sh` (GitHub API only, no clones, no merges/pushes/deletes).
Raw per-path JSON: `~/workspace/bannon-merge-coordinator/inventory-2026-12-05/` (`inv.py` = the walker script).

## Repo totals + main heads

| Repo | API size | Main head | Head date (UTC) | Head subject |
|---|---|---|---|---|
| mhvnsnt/Bannon | 90,400,720 KB (86.21 GiB / 90.40 GB) | `fd8ec78a22efdb98e3ed1e25b8022e2e66c3085e` | 2026-12-05 23:24:19 | Merge PR #686 — 2K26 bf57: entrance/UI videos |
| mhvnsnt/WWE-2k-repo | 66,119,559 KB (63.06 GiB / 66.12 GB) | `ca7125ebf09d1ca4045ce5781a9b3efb66e5f37f` | 2026-12-05 23:28:01 | Merge PR #111 — 2K26 bf57: entrance/UI videos |

API `size` is the repo's git size (all history), not the main-tree working size. Bannon `pushed_at` 2026-12-06T00:37:24Z is later than its head commit — the bf100 wave-1 branch push (see §4).

## Bannon — 2K26 content landed (measured total ≈ 36.03 GB / 36,310 files, EXCLUDING clips-animit — see caveats)

| Path | Files | Size |
|---|---|---|
| `assets/reference/wwe2k26/` | 9,954 | 26.144 GB |
| `assets/reference/wwe2k26/bf03-jsfb/` | 4,457 | 3,084.35 MB |
| `assets/reference/wwe2k26/bf56-videos/` | 1,593 | 9,789.20 MB |
| `assets/reference/wwe2k26/bf57-videos/` | 1,719 | 11,631.11 MB |
| `assets/reference/wwe2k26/bf90-videos/` | 172 | 1,276.07 MB |
| `assets/reference/wwe2k26/fg04/` | 1,554 | 84.23 MB |
| `assets/reference/wwe2k26/glb/` | 220 | 99.47 MB |
| `assets/reference/wwe2k26/create-moveset/` | 27 | 115.65 MB |
| `assets/reference/wwe2k26/arenas/` | 54 | 2.60 MB |
| `assets/reference/wwe2k26/audience/` | 140 | 56.35 MB |
| `assets/reference/wwe2k26/entrances/` | 1 | 1.62 MB |
| `assets/reference/wwe2k26/` catalogs + handoffs (bakedfile*.json.gz, *.md) | ~14 | ~2.9 MB |
| `assets/moves/2k26/` (excl. clips-animit) | 10,438 | 2,003.14 MB |
| `assets/moves/2k26/clips-animit-retargeted/` | 10,409 | 1,968.99 MB |
| `assets/moves/2k26/pairs-animit/` | 5 | 3.93 MB |
| `assets/moves/2k26/staging/` (2k26-staging.json) | 1 | 0.04 MB |
| `assets/moves/2k26/` manifests + maps (23 JSON/MD files) | 23 | ~29 MB |
| `assets/moves/2k26/clips-animit/` (raw decoded clips) | **NOT enumerable via API** | **unknown** |
| `assets/moves/moveset-2k26/` | 685 | 73.82 MB (movesets/ 676 files / 56.35 MB; 2k26-moves.json 11.44 MB; sources/ 2 files / 5.70 MB) |
| `assets/retargeted-2k26rig/` (split .glb parts: cain_elias, cornerstone) | 219 | 406.00 MB |
| `2k26-raw/` | 67 | 725.27 MB |
| `2k26-raw/extracted/2k26/` | 36 | 5.34 MB (arena-defs 33 files; bakedfile02.cak 5.30 MB; bakedfile50.cak; manifest) |
| `2k26-raw/extracted/fg04/` | 31 | 719.94 MB (DenuvOwO_SRC_V4.rar 11 MB; WWE2K26_x64.exe.part000–028) |
| `docs/` top-level 2K26-named files (91 files: 38× `2K26-*.md`, `2K26_*.md`, `bannon-*-2k26*.md`, MDickie/VPW2/KoC2 files) | 91 | 1.74 MB |
| `docs/` 2K26 subdirs (18 dirs, subtotal) | 845 | ~196.01 MB |
| `docs/2k26-customize/` | 301 | 56.56 MB |
| `docs/2k26-decoded-tables/` | 27 | 60.72 MB |
| `docs/2k26-preextracted-hunt/` | 228 | 13.01 MB |
| `docs/mdickie-181-native/` | 111 | 20.14 MB |
| `docs/2k26-body-morphs/` | 17 | 14.18 MB |
| `docs/2k-skinning/` | 22 | 9.48 MB |
| `docs/2k26-donor-blend-bake/` | 10 | 8.08 MB |
| `docs/2k26-newer-models/` | 32 | 4.83 MB |
| `docs/2k26-arena-extraction/` | 19 | 3.64 MB |
| `docs/2k26-mechanics/` | 19 | 1.36 MB |
| `docs/2k26-boltin-modes/` | 19 | 1.26 MB |
| `docs/2k26-boltin-creation/` | 15 | 1.09 MB |
| `docs/2k26-everything/` | 8 | 0.80 MB |
| `docs/2k26-entrance-victory/` | 8 | 0.58 MB |
| `docs/koc2/` | 5 | 0.20 MB |
| `docs/mdickie/` | 2 | 0.06 MB |
| `docs/2k26-clip-link/` | 1 | 0.01 MB |
| `docs/mdickie-steam-181-pull/` | 1 | 0.01 MB |
| `docs/reversals/` (#680: REVERSALS-MANIFEST.md + reversals-manifest.json 0.77 MB + expansion-report.md) | 3 | 0.82 MB |
| `docs/unlock-2k26/` (#679 + #684) | 7 | 1.43 MB |
| `docs/unlock-2k26/2k22/` (5 files: cam22.tsv, cam26.tsv, cam22-gone.json, depot filelist, pulled-files-manifest) | 5 | 1.36 MB |
| `docs/unlock-2k26/lane3-removed-moves-catalogue.md` (#679) | 1 | 27,651 B |
| `docs/unlock-2k26/lane3b-2k22-addendum.md` (#684) | 1 | 36,077 B |
| `docs/godwithin-sources/we-devilwithin/` (#681: 44 of its files; subtree total) | 315 | 11.86 MB |
| `docs/mdickie-181-counter-tables.json` + `docs/mdickie-181-move-names.json` + `docs/mdickie-animation-blending.md` (#681) | 3 | 55,358 B |
| `docs/lane-records/bannon-full-2k26-pull/` | 13,669 | 6,458.70 MB (moves/ 5,517 files / 3,479.95 MB; models/ 2,547 / 2,012.53 MB; wk1-wk2/ 862 / 374.56 MB; bone-twist/ 149 / 254.96 MB; audio/ 3,142 / 184.88 MB; arena-files 999 / 19.41 MB; personas 33 / 55.08 MB) |
| `docs/lane-records/bannon-2k26-movesets/` | 14 | 3.00 MB |
| `arcade/moveset/data/converted/vpw2/` (#682: vpw2_german_suplex__P1/P2.json) | 2 | 43,152 B |
| `2K26_STOCK_COVERAGE.md` (repo root) | 1 | 48,540 B |

Not 2K26 (context only, excluded above): `assets/moves/clips/` — 1,636 files / 306.34 MB of AKI/authored clip JSONs.

## WWE-2k-repo — 2K26 content landed (measured total ≈ 30.25 GB / 34,746 files)

| Path | Files | Size |
|---|---|---|
| `assets/reference/wwe2k26/` | 9,531 | 25.981 GB |
| `assets/reference/wwe2k26/bf03-jsfb/` | 4,457 | 3,084.35 MB |
| `assets/reference/wwe2k26/bf56-videos/` | 1,593 | 9,789.20 MB |
| `assets/reference/wwe2k26/bf57-videos/` | 1,719 | 11,631.11 MB |
| `assets/reference/wwe2k26/bf90-videos/` | 172 | 1,276.07 MB |
| `assets/reference/wwe2k26/fg04/` | 1,554 | 84.23 MB |
| `assets/reference/wwe2k26/create-moveset/` | 27 | 115.65 MB |
| `assets/reference/wwe2k26/` top-level catalogs + handoffs (9 blobs) | 9 | 375,452 B |
| `2k26-raw/` | 41 | 725.26 MB |
| `2k26-raw/extracted/2k26/` | 3 | 5.31 MB (2 caks + manifest — NO arena-defs; Bannon has 33 more files here) |
| `2k26-raw/extracted/fg04/` | 31 | 719.94 MB (identical to Bannon) |
| `docs/mdickie-180-dll/` (#106: Assembly-CSharp.dll 2.92 MB + README.md) | 2 | 2.92 MB |
| `docs/mdickie-181-dump/` (NOT from #106 — predates it; cpp2il_isil 7,218 files / 251.38 MB; cpp2il_diffable 6,327 / 8.46 MB; cpp2il_out 74 / 4.33 MB; libil2cpp.so.part00–27, global-metadata.dat.part00–03, method_map.csv.part00–04, cpp2il.part00–08) | 13,679 | 352.62 MB |
| `docs/lane-records/lane3b-2k22/` (#109, 2K22 docs) | 6 | 1.40 MB |
| `docs/lane-records/lane3-removed-moves/` (REMOVED-MOVES-CATALOGUE.md, same 27,651 B as Bannon's) | 1 | 27,651 B |
| `docs/lane-records/bannon-moveset-preview/` (move-preview pipeline stages) | 10,156 | 110.69 MB |
| `docs/lane-records/bannon-moveset-preview/stages/stage1/` | 8,170 | 7.52 MB |
| `docs/lane-records/bannon-moveset-preview/stages/stage1b/` | 422 | 12.72 MB |
| `docs/lane-records/bannon-moveset-preview/stages/stage3/` | 146 | 20.65 MB |
| `docs/lane-records/bannon-moveset-preview/stages/stage4/` | 200 | 47.55 MB (sheets/ 190 files / 47.09 MB) |
| `docs/lane-records/bannon-moveset-preview/stages/stage5/` | 1,207 | 20.95 MB (merge/ 136 files / 20.21 MB; staging-block-pr/ 1,053 / 0.65 MB) |
| `docs/lane-records/bannon-2k26-movesets/` | 55 | 6.79 MB |
| `docs/lane-records/bannon-2k26-clip-link/` | 954 | 38.95 MB (decoded-eng-sdb 8 files / 13.98 MB; samples 7 / 7.49 MB; aurora 898 / 4.61 MB) |
| `docs/lane-records/2k26-preextracted-hunt/` | 305 | 3,030.61 MB (downloads/ 155 files / 2,706 MB; extracted/ 142 / 324.55 MB) |
| `docs/lane-records/bannon-2k26-raw/` (manifests/scripts only) | 3 | 23,730 B |
| `tools/2k22-cak/` (#109, 2K22 pull tools) | 9 | 43,148 B |
| `tools/animit/` (AnimIT-main.tar.gz 1,171,568 B + sha + CONTENTS + README) | 4 | 1.18 MB |

WWE has NO `assets/moves/2k26/`, no clips, no movesets, no `docs/` 2K26 top-level files — its 2K26 content is `assets/reference/wwe2k26/` + `2k26-raw/` + the MDickie dumps + lane-records + tools. WWE's `assets/reference/wwe2k26/` is a strict subset of Bannon's (same 6 subdirs, byte-identical counts; missing Bannon's arenas/, audience/, glb/, entrances/).

## Named unlock-2k26 PRs — all merged 2026-12-05

| PR | Title (short) | Merged (UTC) |
|---|---|---|
| Bannon #679 | Lane 3: removed-moves catalogue (18 moves, 0 collisions) | 23:17:52 |
| Bannon #680 | Lane 2: reversal manifest (2,432 clips, 541 moves, 173 pairings, 23 chains) | 23:17:59 |
| Bannon #681 | Lane 4: MDickie animation/blending + 1.8.0 decompile recovery (47 files) | 23:18:04 |
| Bannon #682 | Lane 5: VPW2 German Suplex 27E8/27E9 (2 files) | 23:18:08 |
| Bannon #683 | bf90 videos (PR files endpoint: 174 files, all under assets/reference/wwe2k26) | 23:21:35 |
| Bannon #684 | Lane 3b: 2K22 pull + cross-check (27 more removed moves) | 23:18:12 |
| Bannon #685 | bf56 videos (PR files: 1,595 files) | 23:22:36 |
| Bannon #686 | bf57 videos (PR files endpoint 422s partway; ≥1,500 files seen) | 23:24:19 |
| WWE #106 | Lane 4: Steam 1.8.0 DLL landing + §9 reversal-doc corrections (3 files) | 23:18:20 |
| WWE #108 | bf90 videos | 23:24:28 |
| WWE #109 | Lane 3b: 2K22 pull + cross-check (15 files) | 23:18:27 |
| WWE #110 | bf56 videos | 23:26:15 |
| WWE #111 | bf57 videos | 23:28:02 |

PR-title vs landed-file discrepancies (landed counts are ground truth from the tree):
bf90 title "219 .bk2" vs 172 landed; bf56 title "1,641 .bk2" vs 1,593 landed; bf57 title "1,748 .bk2" vs 1,719 landed.

## Move previews — only partly landed

- The merged preview set per `assets/moves/2k26/moveset-preview-merge-manifest.json` (Bannon): **1,027 files / 335.17 MB** (891 pair + 136 solo). The 1,027 files themselves live only as workdir-relative paths (`stages/stage5/merge/…`) in the manifest.
- Actually in a repo: **only the 136 solo files (20.21 MB)**, in WWE `docs/lane-records/bannon-moveset-preview/stages/stage5/merge/` — verified filename-for-filename against the manifest (136/136 solo, 0/891 pair).
- The **891 pair merged previews (314.96 MB) are in NEITHER repo**.
- In Bannon only the preview manifests/logs are landed (`assets/moves/2k26/moveset-preview-*.json/md`, ~9.5 MB) plus the source clips (`clips-animit-retargeted/`, 10,409 files / 1.97 GB).

## bf100 wave-1 branch / PR status

- **Bannon:** branch `muse/lane1-bf100-wave1` **EXISTS** at `d3f9adcef5c71df35bd67a1898898bac27021fe5`. **No PR** with that head exists in Bannon (open or closed). Not merged.
- **WWE-2k-repo:** branch does **NOT exist**. No PR with that head exists. Nothing pushed there yet.
- (Bannon's `pushed_at` 00:37:24Z vs head commit 23:24:19Z is consistent with this branch having been pushed after the bf57 merge.)

## Caveats — what could NOT be enumerated, and why

1. **`assets/moves/2k26/clips-animit/` (Bannon) — exact count/size UNKNOWN via API.** The git/trees endpoint for this tree (SHA `93c19242…`) returns a body `gh` cannot parse ("unexpected end of JSON input"), both plain and `?recursive=1`, across retries — the single-directory tree is too large. The contents API caps directory listings at 1,000 entries (returned exactly 1,000; flat dir of hash-named `.json` files) and intermittently 500s. Best available proxy (NOT a tree measurement): landed `assets/moves/2k26/animit-clip-map.json` records **5,263 distinct `decoded_file` names** with a `bytes` sum of **1.451 GB** — but that field's meaning (decoded JSON size vs source clip size) is not established in the file, and the retargeted dir holds 10,409 files, so the map is not a reliable proxy for the raw dir.
2. **Bannon `docs/lane-records/` (142 entries): only 2 of its 22 2K26-named lane dirs quantified** (`bannon-full-2k26-pull`, `bannon-2k26-movesets`). Remaining 2K26-named dirs, by name only: `2k-wireup`, `2k26-extraction`, `2k26-preextracted-hunt`, `2k26-ui`, `bannon-2k-arena-program`, `bannon-2k-arena`, `bannon-2k-crowd`, `bannon-2k26-caw`, `bannon-2k26-clip-link`, `bannon-2k26-model-audit`, `bannon-2k26-raw`, `bannon-2k26-stock-audit`, `bannon-idle-rig-koc2-celeb`, `bannon-movesets-2k26-first`, `creator-koc2-renders`, `koc2-bodytex-map`, `koc2-disk-decision`, `koc2-newer-models`, `koc2-vpw2-moveside`, `tekken-koc2-2026-11-22`.
3. **WWE `docs/lane-records/` (~300+ subdirs) and WWE `docs/` as a whole: not totaled** — the recursive tree fetch fails the same way as (1). Only the 2K26-named lane dirs listed in §WWE were quantified; the other ~290 lane-record dirs (mostly `bannon-*` historical lane records) were not sized.
4. **KoC2/VPW2 verdict doc itself is NOT in either repo.** PR #682 landed only the 2 VPW2 German Suplex JSONs. The verdict report lives in local workspace (`~/workspace/western-heart-model-quality/REPORT.md` per memory), not in a repo.
5. **Rate limits hit twice** during this inventory (API core 0/5000 at 2026-12-06 00:11 UTC and again 00:57 UTC); work resumed after the hourly resets (00:36 and 01:36 UTC). The token is shared — ~4,681 requests were consumed in ~21 min during one window, not all by this inventory. Per-directory tree walks were replaced partway through by single-call `?recursive=1` fetches to cut request volume.
6. **Bannon's ~36.03 GB 2K26 total is a lower bound**: it excludes clips-animit (unknown) and the 20 unquantified Bannon lane-record dirs in (2).
7. Sizes are git blob sizes in bytes (1 GB = 10^9 B in this report; repo totals use the API's KB = 10^3 B field, with GiB equivalents noted).
