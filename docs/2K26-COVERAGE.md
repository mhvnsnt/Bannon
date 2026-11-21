# WWE 2K26 — COVERAGE: how much is pulled, how much is missing

**Date:** 2026-11-20 · **Lane:** `bannon-2k26-boltin/coverage/` (Stream 2) · **Repo:** mhvnsnt/Bannon, branch `muse/2k26-boltin-coverage` (PR vs `muse/web-upgrade`, no merge)
**Question (Mars, 2026-11-20):** "what percentage is missing?"
**Version measured:** WWE 2K26 v1.06 (FitGirl / GameDrive) — the version every pull lane worked from. See §7 for the newer Steam build.
**Community pass:** per Mars's 2026-11-20 ~22:13 standing directive (community-cracked work first, always), community sources were checked for CAK contents and format decodes before any claim of "unknown" — see §9. Community identification counts as **denominator** evidence, never as pulled data.

**Units:** decimal GB (1 GB = 10^9 bytes) throughout, with exact byte counts. The sweep doc's "50.92 GB" for the five catalogs was GiB (54.67 decimal GB) — this doc restates it.

---

## The answer

| Rung | What it means | Amount | % of the game |
|---|---|---|---|
| **Mapped** (catalogued) | We know the file list + sizes | 52,119 files / 60.71 GB expanded | **38.5%** of bytes (upper bound) |
| **Extracted** | Files out of the CAKs, on the VM | 7,100 files / 2.90 GB | **≤1.8%** |
| **Decoded + verified** | Usable Bannon-side outputs (GLBs, JSONs, registries) | ~0.36 GB | **≤0.2%** |
| **On an open PR branch** | Decoded work staged for review | tens of MB | **<0.1%** |
| **Merged into `muse/web-upgrade`** | In the game | 0 | **0%** |

**Missing: ~98% by extraction, ~99.8% by decoded-usable work, 100% by merged-into-the-game.** And 61% of the game's bytes (the 7 biggest CAKs, 95.94 GB stored) aren't even mapped yet — their contents are unknown, so every percentage above is an **upper bound**: the true "have" percentages can only go down as the unknown CAKs get mapped.

The denominator floor: total expanded size **≥157.53 GB** (see §2 for the math). Realistically the game expands to **~320–415 GB** if the unknown CAKs compress like the known ones (2.7–3.7×), which would put extraction at ~0.7–0.9% and decoded work at ~0.1%.

---

## 1. The CAK table — all 14

| CAK | Stored size (torrent) | Status | Files | Expanded bytes |
|---|---|---|---|---|
| bakedfile00 | 249 B | ✅ catalogued (this lane, TOC read) | 1 | 590,559,426 (0.59 GB) — 1 external `.pck` |
| bakedfile01 | 4,316,569,388 | ✅ catalogued (sourcing lane; re-read verified identical) | 41,298 | 15,901,019,272 (15.90 GB) |
| bakedfile02 | 5,305,884 | ✅ catalogued (sourcing lane) | 197 | 27,436,104 (0.03 GB) |
| bakedfile03 | 1,656,355,688 | ✅ catalogued (sourcing lane; TOC re-read failed — see §6) | 7,800 | 4,442,313,816 (4.44 GB) |
| bakedfile50 | 6,408 | ✅ catalogued (sourcing lane) | 89 | 26,767,011,578 (26.77 GB, all external `.pck`) |
| bakedfile51 | 12,886,159,034 | ❌ UNKNOWN — no file on the VM | ? | ≥12.89 GB |
| bakedfile52 | 2,204,629,526 | ✅ catalogued (sourcing lane; TOC re-read failed — see §6) | 2,515 | 7,533,405,096 (7.53 GB) |
| bakedfile56 | 12,882,660,157 | ❌ UNKNOWN | ? | ≥12.88 GB |
| bakedfile57 | 12,851,758,188 | ❌ UNKNOWN | ? | ≥12.85 GB |
| bakedfile60 | 12,886,739,214 | ❌ UNKNOWN | ? | ≥12.89 GB |
| bakedfile61 | 12,991,547,947 | ❌ UNKNOWN | ? | ≥12.99 GB |
| bakedfile80 | 9,752,997,791 | ❌ UNKNOWN | ? | ≥9.75 GB |
| bakedfile90 | 5,445,116,260 | ✅ catalogued (**this lane**, TOC read on the sparse copy) | 219 | 5,445,095,828 (5.45 GB, all `.bk2` video) |
| bakedfile100 | 21,687,134,664 | ❌ UNKNOWN | ? | ≥21.69 GB |
| **Known (7 CAKs)** | 13,627,983,403 | | **52,119** | **60,706,841,120 (60.71 GB)** |
| **Unknown (7 CAKs)** | **95,938,996,995** | | **?** | **≥95.94 GB** |

The 8 "uncatalogued" CAKs from the sweep doc are now **7**: `bakedfile90` was catalogued by this lane (219 `.bk2` files: 169 `Movies/` + 50 `UI/`, 5.45 GB — titantron/show videos and UI movies). `bakedfile00` was also newly catalogued (1 file: the `streaming_install.pck` external payload). The 7 remaining unknown CAKs hold **87.6% of all CAK stored bytes**.

**Community knowledge narrows four of the seven** (PortIT's `CakeSource.cs`, isMrSUL/PortIT — see §9; this identifies *contents*, it is denominator evidence, not pulled data): **bf51 and bf80 carry high-resolution textures** (like bf52, which our catalog confirms is 2,514 `.dds` + 1 `.tdb` — pure textures); **bf61 and bf100 carry smaller textures**, and **bf100 updates bf61** (the CAKs overlay: a higher-numbered archive wins for the same path — "03 updates 01, 100 updates 61"). bf56, bf57, bf60 have no community identification found — fully unknown. No published file list exists for any of the seven (searched GitHub + web, §9).

---

## 2. The denominator (the math)

Installed game, exact, from the `wwe2k26-gamedrive.torrent` file list (116 files):

| Part | Bytes |
|---|---|
| 14 CAKs (stored) | 109,566,980,398 |
| 90 loose `.pck` sound banks | 27,357,571,004 |
| exe / DLLs / txt (12 files) | 886,473,868 |
| **Installed total** | **137,811,025,270 (137.81 GB)** |

Expanded-size floor (decompressed bytes — the honest denominator for "how much game is there"):

| Part | Bytes | Basis |
|---|---|---|
| 7 known CAKs, expanded | 60,706,841,120 | Catalogs (measured) |
| 7 unknown CAKs, expanded | ≥95,938,996,995 | Expanded ≥ stored (within KBs of TOC overhead — bf90 proves the edge: expanded is 20,432 B *under* its file size) |
| exe / DLLs / txt (uncompressed) | 886,473,868 | Torrent (exact) |
| **Total expanded, floor** | **≥157,532,311,983 (157.53 GB)** | |

(The 90 loose `.pck` files are the bf00/bf50 external payloads — already counted inside the 60.71 GB. They are not double-counted: torrent `.pck` names + sizes match the bf00/bf50 catalog entries exactly, 90/90, 0 mismatches.)

Realistic total: known CAKs expand at 2.68× (bf03) to 3.68× (bf01) of stored size. At those ratios the unknown CAKs expand to ~257–353 GB, for a **likely total of ~320–415 GB expanded**. The headline percentages use the 157.53 GB floor, so they are the most generous possible reading — the real percentages are lower.

**Dedup (measured).** The CAKs overlay: a higher-numbered archive wins for the same path (PortIT documents "03 updates 01, 100 updates 61"). Measured across the 7 known catalogs: 5,976 paths appear in more than one CAK (biggest overlap bf01×bf03: 5,475 paths), and the **unique known content is 56.78 GB** (highest-CAK rule), not the 60.71 GB per-CAK sum — dedup saves 3.93 GB (6.5%). Dedup can only *shrink* the denominator, which would *raise* the true percentages — but even assuming 15% overall dedup, extraction is still ≤2.2% and decoded work ≤0.3%. The conclusion doesn't move.

No file-count total can be stated: known CAKs range from 40 files/GB stored (bf90, video) to 37,000 files/GB (bf02, tiny tables). The unknown CAKs could hold anywhere from hundreds to hundreds of thousands of files.

---

## 3. Per-category table

"Total" = the 7 known catalogs unless noted. "Extracted" = files out of the CAKs in `/data/2k/extracted/2k26-subsets/` on the Oracle VM. "Decoded" = turned into verified usable Bannon-side data. Tiers: **merged** = in `muse/web-upgrade`; **open PR** = on an open PR branch; **workdir** = decoded + verified in a lane workdir only.

| Category | Total (known catalogs) | Extracted | Decoded + verified | Tier of the decoded work | % decoded of known total |
|---|---|---|---|---|---|
| **Models** | 1,464 `.mcd` (1.92 GB) — but the known catalogs hold only **71 character BaseModel folders vs a 400+ roster**, so most character models live in the unmapped CAKs and the true `.mcd` total is much bigger | 157 (10.7% of known) | 119 GLBs, 57 characters, untextured | workdir (`bannon-2k26-models/`, no branch) | **8.1%** of known `.mcd`; ~14% of the 400+ roster |
| **Rigs** | inside `.mcd` (1,464 known) | 157 | 119 skinned GLBs, unified skeletons, joints checked | workdir (same lane) | **8.1%** of known |
| **Animations** | 799 `.clips` (3.17 GB) | 151 files (18.9%) | 147 files parsed, 8,015 records; 8,164/8,167 moves file-linked (99.96%), **194 record-verified (2.4%)**; playable 2K26 clips in Bannon: **0** (a community `.clips` decoder exists — AnimIT's `ClipDecoder.cs`, §9 — the path to close this, not yet used) | open PR #169 (linkage JSONs) | **18.4%** parsed; **0%** playable |
| **UI** | 8,123 paths known (8,073 + 50 new bf90 `.bk2`) | paths inventoried, art not pulled | 8,073 paths inventoried (99.4% of known); UI art (`.dds`/`.bk2`) 0 | open PR #170 | **99.4%** paths; **0%** art |
| **Audio** | 90 `.pck`, 27.36 GB | 0 samples | 0 (registry inventoried only) | open PR #174 (registry) | **0%** |
| **Tables** | 27,260 `.jsfb` (1.76 GB) | 4,849 (17.8%) | values decoded from a handful: CAMMoveData 14,999 records (100% of that table), MotionAreaData 393 ranges (100%); Sdb 0/18 decoded (12 extracted) | workdir (movesets, no branch); registries on open PR #174 | **<0.1%** by file; the two biggest tables 100% |
| **Art** | 16,464 `.dds` (20.40 GB) + 219 `.bk2` (5.45 GB) | 1,109 `.dds` (6.7%), 0 `.bk2` | 0 converted/landed (GLBs untextured) | extracted files sit on the VM only | **0%** |
| **Arenas** | 3,198 `Arena/` files | (in the 4,849 `.jsfb`) | game arena data **0** decoded; 37 **community** `.arenaprofile` decoded (mod packs, not CAK data — see §5) | open PR #188 | **0%** game data; 37/37 community profiles |
| **CAW / creation** | 199 CAS files, 54 jtable categories | (in the 4,849 `.jsfb`) | 54/54 categories mapped; part counts null (jtable decode pending) | workdir (`bannon-2k26-caw/`, no branch) | mapped 100%, decoded **0%** |
| **Modes / match types / belts / entrances** (derived data) | inventoried from catalogs | — | 33 match types, 15 win conditions, 167 Universe actions, 30 MyGM tables, 99 belts, 80 entrance motions, 225 titantrons, 1,179 light chases — wired as registries + bricks | open PR #174 | inventoried 100% of known; values inside unextracted `.jsfb` still missing |

### Extracted subsets, per CAK (VM, `/data/2k/extracted/2k26-subsets/`, measured 2026-11-20)

| CAK | Files extracted | Bytes | % of that CAK's catalogued files |
|---|---|---|---|
| bf01 | 3,156 | 876,060,941 | 7.6% |
| bf02 | 197 | 27,436,104 | **100%** (fully extracted) |
| bf03 | 3,383 | 978,876,949 | 43.4% |
| bf52 | 364 | 1,016,699,504 | 14.5% |
| bf00 / bf50 / bf90 | 0 | 0 | 0% (bf00/bf50 payloads are loose `.pck` in the install; bf90 `.bk2` not pulled) |
| **Total** | **7,100** | **2,899,073,498 (2.90 GB)** | **13.6% of 52,119 known files** |

Extracted by extension (of known): `.jsfb` 4,849/27,260 (17.8%) · `.dds` 1,109/16,464 (6.7%) · `.jmtl` 483/1,029 (46.9%) · `.mcd` 157/1,464 (10.7%) · `.adefs` 155/157 (98.7%) · `.clips` 151/799 (18.9%) · `.mtls` 88/1,466 (6.0%) · `.ycl` 59/189 (31.2%) · `.hkt` 19/871 (2.2%) · `.sdb` 12/18 (66.7%) · `.bdy` 6/6 · `.idx` 6/6 · `.mskinfo` 1/1,049 · `.bk2` 0/219 · `.pck` 0/90.

---

## 4. Where the pulled work sits (repo state, verified 2026-11-20)

**Merged into `muse/web-upgrade`: nothing.** Zero PRs have ever been merged vs `muse/web-upgrade`, and all five spot-checked 2K26 paths 404 on the branch head (`2bf2c80e`): `assets/moves/2k26/move-clip-linkage.json`, `assets/models/2k26/index.json`, `docs/2K26-EVERYTHING-SWEEP.md`, `assets/creation/wwe2k26-entrance-registry.json`, `docs/2K26-MODELS.md`.

| Work | Tier | Branch / PR |
|---|---|---|
| Move→clip linkage (8,164/8,167) | open PR | `muse/2k26-cliplink` `fb620573` — PR #169 |
| UI (8,073 paths, HUD, menus) | open PR | `muse/2k26-ui` `8bc900b4` — PR #170 |
| Everything sweep (entrances, belts, match types, modes, registries) | open PR | `muse/2k26-everything-sweep` `45daad5f` — PR #174 |
| SCALE (measurements, scale brick) | open PR | `muse/2k26-scale` `3937776b` — PR #178 |
| Arena + show creator (37 profiles, 2K19 arenas, creator bricks) | open PR | `muse/2k26-arena-show` `e3cec610` — PR #188 (200 files) |
| Models (119 GLBs) | workdir only | `~/workspace/bannon-2k26-models/` — branch `muse/2k26-models` does not exist (404) |
| CAW catalog (54 categories) | workdir only | `~/workspace/bannon-2k26-caw/` — branch does not exist (404) |
| Movesets (14,999 records) | workdir only | `~/workspace/bannon-2k26-movesets/` — branch does not exist (404) |

The arenas lane's own workdir (`bannon-2k26-arenas/`) has no branch, but its full payload (37 profiles + brick + docs) is on PR #188 via the sibling arena+show lane — so arenas counts as open-PR tier, not workdir-only.

---

## 5. Corrections to numbers already in circulation

1. **"PR #169 / #170 LANDED"** (sweep doc) means the PRs were *opened*, not merged. Both are open with `merged: false`. Nothing from the 2K26 pull is in `muse/web-upgrade`.
2. **"157 .mcd files"** is the count *extracted on the VM* (verified: 157 `.mcd` in the subsets). The models workdir holds 166 `.mcd` files (158 unique by MD5).
3. **"973 banked clips" is not a 2K26 number.** It is Bannon's pre-existing clip bank (`assets/moves/clips`, 269.7 MB across 973 files, per the engine's own comments). 2K26 animation clips converted to playable Bannon form: **0**. The 2K26 animation work is linkage metadata (PR #169), not playable clips.
4. **"119 GLBs / 57 characters"** — verified: 120 `.glb` files in `converted/` (119 unique + 1 duplicate `cm_punk__default_attire.glb`); 80 character + 39 arena GLBs.
5. **"50.92 GB expanded"** (sweep doc, 5 catalogs) is GiB. Decimal: 54.67 GB. The 7-catalog total is 60.71 GB decimal (56.54 GiB).
6. **The 37 `.arenaprofile` files are community mod-pack profiles** (byRev, ERAS 26 V4, T-MAX_X-H, WrestleMania 42 MF, GM Construct) — not data extracted from the game's CAKs. They are decoded and real, but they are a separate track from the game's own arena data (3,198 `Arena/` files, 0 decoded).
7. **"8 uncatalogued CAKs" is now 7** (bf90 done this lane; bf00 also newly catalogued).
8. **bf02 is fully extracted** (197/197 files) — the cheapest unlocks in the program (Tier 0 tables: EntranceListData, MatchCreatorTables, UniverseData, TeamsTable, ~1.1 MB) are already on the VM waiting to be decoded.

---

## 6. What's unknown and why (no guessing)

- **The 7 unknown CAKs (51, 56, 57, 60, 61, 80, 100).** No copies exist on the Oracle VM — the only copies are inside the FitGirl bins (`fg-01/02/03.bin`, 115.4 GB). Community knowledge narrows four of them (bf51/80 high-res textures, bf61/100 smaller textures — §1, §9); bf56/57/60 have no identification at all. Reading a TOC requires extracting the CAK first: the kinshasa lane proved the path on 2026-11-20 (`unarc` pulled `bakedfile03.cak`, 2.04 GB, out of `fg-01` in 17 minutes, then TOC-read it). Each unknown CAK needs **13–22 GB free, one at a time**. The VM is at **100% disk (3.6 MB free)** right now, so this cannot run today. `unarc` is also not on `PATH` at present (the kinshasa lane used it earlier the same day — locate or reinstall the binary before the run). Once disk is freed, this is a mechanical job: extract → TOC-read (`tools/2k26-coverage/catcak.js`, this PR) → delete the CAK → next.
- **bf03 / bf52 TOC re-reads failed** on the sparse VM copies (`Aurora Forge could not recognize this CAK catalog version`) — the torrent pieces holding the catalog region were never downloaded (bf03 is 10.6% complete on disk, bf52 13.3%). Their sourcing-lane catalogs (built from FitGirl CAKs) stand; the failure is in the local sparse copies, not the catalogs. bf01's re-read on its sparse copy worked and matched the sourcing catalog **exactly** (41,298 files, 0 diffs), which validates the method.
- **The 15th Steam CAK.** SteamDB depot 3717071 (manifest 25 Aug 2026) lists **15 CAKs / 113.90 GiB** and 95 `.pck` / 27.16 GiB (142.03 GiB total) vs v1.06's 14 CAKs / 90 `.pck` (128.35 GiB). A ~12 GB CAK arrived in a post-v1.06 patch; its number and contents are not public. All percentages here are v1.06.
- **File counts inside the unknown CAKs** cannot be bounded usefully (see §2).

---

## 7. Evidence trail

| Number | Source |
|---|---|
| 5 catalogs (01/02/03/50/52): 51,899 files | `~/workspace/bannon-verify-and-complete/lanes/sourcing-2k25-2k26/bakedfile{01,02,03,50,52}-catalog.json.gz` (sourcing lane, Aurora CAK Foundry headless list, FitGirl v1.06) |
| bf00 + bf90 catalogs (new) | `assets/reference/wwe2k26/bakedfile00-catalog.json.gz`, `bakedfile90-catalog.json.gz` (this PR); built on the VM 2026-11-20 with `tools/2k26-coverage/catcak.js` + the cak-foundry readers at `/data/2k/tools/cak-src/` (TOC reads only, no extraction) |
| All 14 CAK sizes + installed total | `wwe2k26-gamedrive.torrent` file list (parsed locally; cross-checked against the ext.to listing, which agrees on all 14 CAKs + sizes) |
| bf01 re-read == sourcing catalog | 41,298 files, 0 diffs (name + expandedSize) — method validation |
| `.pck` torrent == catalogs | 90/90 names, 0 size mismatches, 27,357,571,004 B both sides |
| Extracted subsets (7,100 files / 2.90 GB, per-CAK + per-extension) | SSH to the Oracle VM 2026-11-20, `find` + `du --apparent-size` over `/data/2k/extracted/2k26-subsets/` (read-only) |
| 119 GLBs / 57 chars / 166 `.mcd` (158 unique MD5) | `~/workspace/bannon-2k26-models/` (`converted/`, `mcd-pull/`, `LANDING.md`) |
| 14,999 records / 8,167 IDs / 673 wrestlers | `~/workspace/bannon-2k26-movesets/out/library/index.json` (`counts`) |
| 147 `.clips` parsed / 8,015 records / 155 `.adefs` | `~/workspace/bannon-2k26-clip-link/` (`clip-catalog-v2.json`, `linkage-index.json`); linkage statuses from PR #169's body |
| 8,073 UI paths | `~/workspace/bannon-2k26-ui/research/ui_paths_all.txt` (`wc -l` = 8073); also `tools/frontend/data/wwe2k26_ui_paths.txt` in PR #170 |
| 54 CAW categories / 41 system files / 12 morph regions / 9 face tables | `~/workspace/bannon-2k26-caw/payload/assets/creation/wwe2k26-caw-catalog.json` (`_meta.totals`) |
| 37 `.arenaprofile` (community) | `~/workspace/bannon-2k26-arenas/profiles/raw/` + PR #188 file list (37 `.arenaprofile` paths) |
| 973 banked clips = Bannon's own bank | Engine comments in `BANNON_v150.html` ("assets/moves/clips is 269.7 MB across 973 files") |
| Repo state (0 merged, branches, PR heads) | GitHub REST API 2026-11-20: `GET /repos/mhvnsnt/Bannon/pulls?state=closed&base=muse/web-upgrade` (0 merged), branch checks (models/caw/arenas/movesets 404), 5 content spot-checks 404 on `muse/web-upgrade@2bf2c80e` |
| VM disk 100% (3.6 MB free) | SSH `df -h /` 2026-11-20 |
| Steam 15-CAK figure | SteamDB depot 3717071 (manifest 25 Aug 2026); Aurora CAK Foundry v1.7.5 notes ("all 15 CAKs … original release and v1.14") |
| bf51/80 high-res textures; bf61/100 smaller; overlay rule | PortIT `app/Core/CakeSource.cs` (isMrSUL/PortIT, GitHub, public) — doc comment + `Index()` dedup logic |
| Dedup: 5,976 multi-CAK paths; unique known 56.78 GB; 71 BaseModel folders; 43 `_Shared` paths / 105.6 MB | Computed over the 7 catalogs (this lane, `analyze.py` follow-up run 2026-11-20) |
| AnimIT 2K26 `.clips` decoder exists | isMrSUL/AnimIT `app/Core/K26/ClipDecoder.cs` (+ `ClipBank.cs`, `CakeBridge.cs`), GitHub, public |
| Per-area breakdown (5 catalogs) | PR #174 `assets/reference/wwe2k26/catalog-area-summary.json` + `docs/2K26-EVERYTHING-SWEEP.md` (not redone here) |

Analysis scripts (workdir `~/workspace/bannon-2k26-boltin/coverage/`, not all landed): `catcak.js` (VM TOC reader), `analyze.py` (torrent + catalog totals), `checks2.py` (`.pck` comparison, moveset counts).

---

## 8. What closes the gap, in order

1. **Free VM disk, then catalog the 7 unknown CAKs** (extract → TOC-read → delete, one at a time, 13–22 GB free each). This turns the denominator from a floor into a measurement. Use the community CAK readers (Aurora CAK Foundry, BakeIT.Core) — no hand-rolled CAK parsing.
2. **Tier 0 bf02 pulls** — already extracted, ~1.1 MB: EntranceListData, SuperStarTronSetup, VictoryListData, MatchCreatorTables, UniverseData, TeamsTable, CharProfileTable. The cheapest unlock in the program.
3. **Sdb decode** — 12 `.sdb` already extracted; unlocks move names, belt names, UI strings, entrance motion names.
4. **Texture pass** — 1,109 `.dds` already extracted; the GLBs are untextured until this lands. PortIT/BakeIT already converts `.tex` → DDS — use it, don't hand-build a converter.
5. **Models: use PortIT/BakeIT for the remaining characters** — the community tool already reads 2K26 `.mcd` + HD textures + face animation across all CAKs. Our hand-built `mcd2glb` covered 57 characters; the community path is how the other ~340 get done.
6. **Animations: use AnimIT's `ClipDecoder`** for the remaining `.clips` files — the community 2K26 clip decoder already exists; playable 2K26 clips in Bannon are at 0 until a conversion pass runs on it.
7. **Merge decisions** (Mars's call) — five open 2K26 PRs (#169, #170, #174, #178, #188) plus three workdir-only lanes (models, CAW, movesets) are all waiting on review. The merged tier is 0% until the first one lands.

---

## 9. Community sources (Mars's 2026-11-20 ~22:13 directive: community-cracked work first, always)

The rule for this table: a community source that *identifies contents* is evidence for the **denominator**; only decoded data actually **in hand** counts toward the **numerator**. Nothing below is counted as "pulled" unless the decoded data itself is in a workdir or on a PR branch.

| Source | What it provided | Denominator or numerator |
|---|---|---|
| **Aurora CAK Foundry** (davegranlet; source on the VM at `/data/2k/tools/cak-src/`; GitHub repo currently 404) | The CAK readers behind **all 7 catalogs** (5 sourcing + 2 this lane); v1.7.5 notes confirm 15 CAKs tested (original + v1.14) | Denominator (tooling + version evidence) |
| **PortIT / BakeIT.Core** (isMrSUL/PortIT, GitHub, public) | `CakeSource.cs` documents bf51/52/80 = high-res textures, bf61/100 = smaller textures, the overlay rule (higher CAK wins; 03 updates 01, 100 updates 61), the `Characters/` layout, `Characters/_Shared` 45 files / 106 MB (our catalogs: 43 unique paths / 105.6 MB — corroborated). BakeIT.Core.dll ships in the repo. PortIT already decodes 2K26 `.mcd` + HD textures + face animation | Denominator (content identification); tooling path for models (numerator unchanged) |
| **AnimIT** (isMrSUL/AnimIT, GitHub, public) | `app/Core/K26/ClipDecoder.cs` + `ClipBank.cs` + `CakeBridge.cs`: a community **2K26 `.clips` decoder** | Tooling path for animations (numerator unchanged: 0 playable clips) |
| **AuroraForge NT100 Animation Toolchain 2.1.14** (auroraforge.live; source zips in `bannon-2k26-clip-link/`) | The `.adefs`/`.clips` toolchain the clip-link lane's decode method rests on (FNV-1a clip IDs, motion-ID record headers) | Numerator support (already recorded in PR #169) |
| **SteamDB depot 3717071** | Public depot counts: 15 CAKs / 113.90 GiB, 95 `.pck`, 142.03 GiB total (current build) | Denominator (version caveat, §6) |
| **GameDrive torrent manifest + ext.to listing** | The 14-CAK file list + sizes (denominator backbone) + an independent cross-check that agrees on all 14 | Denominator |
| **Community arena mod packs** (byRev "2K26 FREE PACK", ERAS 26 V4, T-MAX_X-H JCW Lunacy, WrestleMania 42 MF, GM Construct) | The 37 `.arenaprofile` files, decoded by the arenas lane | Numerator, community track only (flagged: NOT CAK data) |
| **CakeTools-AlphaPreview v0.9.a** | Consulted — 2K20-only, not applicable to 2K26 | Consulted, not used |

**Sought but not found (recorded so nobody re-searches):** no published full file list / catalog for bf51/56/57/60/61/80/100 anywhere (GitHub repo + code search, web search); no modding-wiki CAK→content map (SmackTalks not reached — Cloudflare; Discord not accessible to this lane); the AuroraForge tool GitHub repo (`davegranlet/AuroraForge_WWE_PC-Game_Modding_Tool`) returns 404 despite Patreon linking it — the VM's local `cak-src` copy is the working source. The 7 unknown CAKs still need the extract → TOC-read path (§6).
