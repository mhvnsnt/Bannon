# PRE-EXTRACTED 2K26 HUNT — REPORT

**Date:** 2026-11-22 · **Order:** Mars ~10:06 — find 2K26 content already decrypted/extracted/unpacked/cracked online and pull it in instead of doing it from scratch (decrypted-first rule).
**Workdir:** `~/workspace/2k26-preextracted-hunt/` · **Coordinator + 4 parallel hunters** (GitHub / modding sites / archive.org+web / community+tools).
**Disk note:** workspace measured **148G logical** (apparent size) at hunt start — past the ~143G quota figure. Downloads were capped hard (~150 MB total); everything bigger is link + size + contents.

## Bottom line

**No bulk pre-extracted dump of the blocked Tier 4 CAKs exists anywhere public.** No extracted bf51/52/56/57/60/61/80/90/100 contents, no `.jsfb` table dump, no sound `.pck` set, no extracted-set torrent — across GitHub (32 repo searches, 9 code searches, 24 repos tree-inspected), PWM (full 446-mod 2K26 census + 60+ searches), archive.org (advancedsearch + full uploader sweep), general web, file hosts, and torrent indexes. **None of the 14 named priority stock charIds** (Foley 144/245/246/247, Angle 105, Austin 101, RVD 116, Abyss 1347, New Jack 1349, Khali 419, Muta 1117, Boogeyman 970, Lita 124, Rey Fenix 1453, Elias brothers) has a pre-extracted stock file anywhere found.

**But the hunt was not empty — three real wins:**

1. **~78 extracted 2K26 `.mcd` files located, 7 in hand + 2 converted to GLB.** archive.org holds 24 character-mod packs (~69 `.mcd`s: ~20 wrestlers' stock base models + ~45 era/alt attire `.mcd`s), all free, all contents verified by Range-request listing. PWM holds 5 stock-2K26 backports (2K26 models ported to 2K25/2K19). Two models were converted with the project's own `mcd2glb.py` as proof: **Eddie Guerrero Summerslam 2005 (73,961 tris)** and **Goldust (67,052 tris)** — both landing right in the measured 2K band (round-2 WS6: 2K mean 72,562 tris).
2. **The extraction tooling is now fully in hand.** AuroraForge NT100 2-Series full source v2.2.25 (41.6 MB, SHA-verified against the publisher's own SHA256SUMS) — the free 2K26-native CAK extractor/baker tested on all 15 CAKs incl. both bf100 builds — plus PortIT source (new to the project, reads `bakedfile*.cak` directly), AnimIT source, VCModel format tables, StringDB_Cryptor, the WWE2K Backporter tool, and the free 2K26 Sound Editor (smacktalks) + free CakeView (archive.org). Once the disk expansion lands, nothing tooling-wise blocks extracting bf100 + fg-02 ourselves.
3. **A clean-bf51 lead.** The ext.to full portable game torrent (128.3 GB, 2 seeders) lists an intact bf51 (12 GB) + all other Tier 4 CAKs; per-file torrent selection could fetch just bf51 (~12 GB) after the expansion. Version unclear — verify before trusting.

**Net effect on the unpack:** the blocked CAKs are NOT unblocked by pre-extracted content — the expansion (bf100 + fg-02) + DODI (bf51 + four behind it) routes still stand. But ~25 wrestlers' stock base models no longer need the unpack at all, and the extraction tooling gap is closed.

## Downloaded + verified (29 files, ~150 MB — all manifests re-verified by the coordinator)

| Front | Files | Size | Manifest | Verify |
|---|---|---|---|---|
| GitHub | 25 | 50 MB | `HUNT-GITHUB-2026-11-22.sha256` | **25/25 OK** (re-checked) |
| Modding | 2 | 49 MB | `HUNT-MODDING-2026-11-22.sha256` | **2/2 OK** (re-checked) |
| Web / archive.org | 2 | 51 MB | `HUNT-WEB-2026-11-22.sha256` | **2/2 OK** (re-checked) |
| Community | 0 | — | `HUNT-COMMUNITY-2026-11-22.sha256` | zero downloads by design (disk); link checks recorded |

**Conversion proof (coordinator-verified, `verify/`):**
- `eddie_ss2005_check.glb` — Eddie Guerrero Summerslam 2005, **16 meshes, 48,833 verts, 73,961 tris**, unified skeleton 207 base + 72 attire bones. Source `.mcd`s are MDL v2.9 (2K25 format — expected: it's a backport to 2K25) carrying 2K26 stock geometry.
- `goldust_check.glb` — Goldust, **11 meshes, 37,426 verts, 67,052 tris**. Attire `.mcd` carries MDL v2.15 (0x2f = native 2K26).

## Find 1 — archive.org: 24 character-mod packs, ~69 `.mcd`s (web front)

One uploader (`carlamirianst98@gmail.com`), July–August 2026, all free. Every pack content-listed via HTTP Range requests (ZIP central directory / RAR5+RAR4 header walker — `rarwalk.py` + `rar-results-A/B/C.txt` in this dir). Base URL: `https://archive.org/download/<identifier>/<filename>`.

| # | Item | Size | Contents (verified) |
|---|---|---|---|
| 1 | `goldust` | 25.3 MB | Goldust: 1509_Attire.mcd + baseModel.mcd — **downloaded + converted** |
| 2 | `422-randy-orton-10` | 29.1 MB | Randy Orton '10: 422_Attire.mcd + baseModel.mcd |
| 3 | `1310-ted-di-biase-2018` | 46.7 MB | Ted DiBiase 2018: 136_Attire.mcd + baseModel.mcd + .ywa/.wdf/.ycl |
| 4 | `chris-jericho-08-joemashups` | 46.6 MB | **JOEMASHUPS** Jericho '08: 154_Attire.mcd (9.07 MB) + baseModel.mcd |
| 5 | `evan-bourne-09` | 78.0 MB | Evan Bourne '09: 148_Attire.mcd + baseModel.mcd + moveset/profile/entvic JSONs |
| 6 | `undashing-cody-rhodes` | 69.8 MB | Cody Rhodes '11: 543_Attire.mcd + baseModel.mcd + GFX .bk2 + moveset JSON |
| 7 | `undertaker-big-evil-2003` | 72.9 MB | Undertaker Big Evil 2003: 210_Attire.mcd (10.66 MB) + baseModel.mcd |
| 8 | `santina_202607` | 65.5 MB | Santina Marella (1102) + Santino Marella (496): **4 .mcds** + .mdl + .wem theme |
| 9 | `miz-11` | 67.3 MB | The Miz '11 (1422, 2 variants): **4 .mcds** |
| 10 | `summer-slam-09-jeff-hardy` | 53.0 MB | Jeff Hardy '09 (112): baseModel + Attire + prop shirt .mcd (3029) |
| 11 | `kenta-update-daz` | 96.7 MB | KENTA (510, 3 variants): **6 .mcds** |
| 12 | `daniel-garcia-by-joe-mashups.-7z` | 26.0 MB | **JOEMASHUPS** Daniel Garcia: 536_Attire.mcd + baseModel.mcd — **downloaded** |
| 13 | `hornswoggle-2-k-26` | 33.8 MB | Hornswoggle (1536): 1536_Attire.mcd + baseModel.mcd |
| 14 | `billy-chuck-rico-2-k-26` | 80.8 MB | Billy/Chuck/Rico 3-pack, 179 entries (RAR4 names partially garbled by walker) |
| 15 | `1371-cm-punk` | 53.1 MB | CM Punk '11 (1371): baseModel.mcd + WM27_2011 Attire.mcd |
| 16 | `279-sheamus-2019` | 43.5 MB | Sheamus '10 (279): 279_Attire.mcd + baseModel.mcd + .ywa/.wdf/.ycl + .wem |
| 17 | `xxx-kenny-omega` | 47.2 MB | Kenny Omega: 112_Attire.mcd (11.02 MB) + baseModel.mcd |
| 18 | `wednesday-addams-2k-26` | 21.6 MB | Wednesday Addams (slot 248): 248_Attire.mcd + baseModel.mcd |
| 19 | `liv-morgan-dirt` | 82.3 MB | **JOEMASHUPS** Liv Morgan: 129_Attire.mcd (**20.96 MB**) + baseModel.mcd |
| 20 | `ted-dibiase-jr` | 30.8 MB | Ted DiBiase Jr (342): 342_Attire.mcd + baseModel.mcd |
| 21 | `grix-rhett-titus` | 68.8 MB | Rhett Titus (625): 625_Attire.mcd (12.85 MB) + baseModel.mcd |
| 22 | `grix-all-in-18-more` | 221.9 MB | **Nested RAR — inner contents NOT listable without download** |
| 23 | `scottish-warrior-pack` | 521.5 MB | Drew McIntyre (278): **6 .mcds** (Default, Backlash '25, Bad Blood '24, WarGames, WM39 + base) |
| 24 | `the-visionary-pack` | 266.9 MB | Seth Rollins: **8 attire .mcds** (Netflix Debut, SNME XL, WM41, Messiah, SS2015, SHIELD, Kingslayer 2017, Default) |

**Totals: ~69 `.mcd`s across 24 packs** (~1.5 GB combined). Every pack also carries `.mtls` (+`.jmtl`) and full DDS texture sets; several carry `.hpl`/`.ywa`/`.wdf`/`.ycl`, moveset/profile JSONs, `.bk2` GFX, `.wem` themes. **3 JOEMASHUPS mods** (Jericho '08, Daniel Garcia, Liv Morgan). The era attires (Jericho '08, Cody '11 Undashing, Big Evil Taker 2003, Punk '11 WM27, Orton '10, Sheamus '10, Miz '11, Hardy '09, Bourne '09, McIntyre ×5, Rollins ×8, KENTA ×3) are the exact era-attire class the Bannon era-attires program builds. Note: Goldust is NOT in 2K26 stock per the model audit wave 1 (he's a mod character) — his baseModel is still a genuine 2K26-format model file.

## Find 2 — PWM: 5 stock-2K26 backports, ~507 MB (modding front)

Full 446-mod 2K26 census via the PWM public API + 60+ targeted searches. Exactly 5 free backports exist (2K26 models ported to 2K25/2K19); the big port libraries run the WRONG direction (old-game models into 2K26).

| Mod | PWM id | Size | Source | Status |
|---|---|---|---|---|
| Eddie Guerrero Summerslam 2005 Backport | 14195 | 33.4 MB | MEGA | **Downloaded, verified, converted to GLB** |
| Kelly Kelly WWE2K26 Backport | 14197 | 32.3 MB | https://mega.nz/file/GyIBTb4a#mvj0S-RR3dHWxof_EuYOp0pBzYdYD7D83b9s4upBPrc | Link-only (size verified via MEGA API) |
| HBK Survivor Series 97 Backport | 14196 | 31.8 MB | https://mega.nz/file/vm5QxB6b#sopXsFKH0VwnxZCJYrym_T2FyBUDGxkfos_XVWHnWBw | Link-only (size verified via MEGA API) |
| Rey Mysterio 2k26 ported to 25, no mask | 14089 | 76.1 MB | https://drive.google.com/file/d/1DfeDgees-aRCmb4m4CwmSQr7H6fU7Pk0/view?usp=sharing | Link-only (Drive HEAD verified) |
| The Fiend 2K26 Backport | 14533 | 317.7 MB | https://drive.google.com/file/d/1ov5tvr0XuVZ9Uzw6bId79vW-HXHdY6AD/view?usp=sharing | Link-only (Drive HEAD verified) |

The Kelly Kelly / HBK / Eddie trio share one author (foste). The Backporter tool (PWM id 14498, Oct 2026, 286 downloads) is the workflow behind these — more backports may appear over time; worth a re-check in a few weeks.

## Find 3 — Tooling (GitHub + community fronts)

| Tool | What it does | 2K26? | Status in hand |
|---|---|---|---|
| **AuroraForge NT100 2-Series source v2.2.25** | Full CAK extractor/baker source (2,122 entries incl. `cak-foundry/`), tested on all 15 CAKs incl. both bf100 builds | Yes, native | **Downloaded, SHA-verified vs publisher SHA256SUMS** (`downloads/github/auroraforge-nt100-2series/`). Bumps the 2.1.14 source lanes already hold. 307 MB Linux x64 binary + 258 MB Windows setup are link-only (see github-hunt.md). |
| **PortIT source** (isMrSUL) | Reads `bakedfile*.cak` directly (BakeIT.Core) + `.mcd` reader; ports to SvR 2011 | Yes | **Downloaded — NEW to the project** (no copy anywhere in workspace). |
| **AnimIT source** (isMrSUL) | Animation splicer/porter reading 2K26 CAKs | Yes | Downloaded (version pinning; lanes already use it). |
| **WWE2K Backporter** (detourneme) | 2K26→2K25 converter + generic 2K25 `baseModel.mcd` (6.31 MB, header-verified `MCD!`/`MDL!` v2.9) + `.mtls`/`.hpl`/converter code | Yes | Downloaded (exe + repo files). 2K25 generic, not a 2K26 stock wrestler — a format reference. |
| **VCModel** (PWMods) | C++ `.mdl`/`.mcd` library; `meshtags.h` magic/version table (2K26 = MDL v2.15/0x2F) | Yes | Key headers downloaded. Prebuilt libs link-only. |
| **StringDB_Cryptor** (PWMods) | 2K26 SDB encrypt/decrypt exe + full source | Yes | Downloaded. |
| **WWE 2K26 Sound Editor** (smacktalks, community release) | Browse/export/replace 2K26 Wwise `.pck` archives; ships `data.xml` (~376 tracks + 28,000+ announcer entries) | Yes | **Not downloaded** — forum attachment; direct thread URL not captured (needs a browser visit to smacktalks.org). |
| **Gorilla Model Formatter 1.1.2** | Converts 2K25/2K24 wrestlers → 2K26 (model, skeleton, skin weights, materials) | Yes (target) | Free Patreon public post (link in community-hunt.md). Not downloaded. |
| **CakeView v1.0.0.52224 + v1.14.1** | Standard CAK browser/baker + Material Editor | Yes | **Free on archive.org** (25.6 MB + 255.6 MB w/ 220-file tools dir) — normally Patreon-gated. Not downloaded by this lane. |

**Correction to an interim finding:** the community hunter reported Aurora distribution "broken" (old repo 404 + auroraforge.live links 404 — both verified). The GitHub hunter then found the **NT100 repos supersede the old repo**, and the 2-Series source is freely available on GitHub — downloaded + hash-verified. The v1.7.5 standalone CAK Foundry is gone, but nothing tooling-wise is missing: the NT100 source + PortIT + our existing AuroraCakHelper.exe (already on the VM per PROGRESS.md) cover extraction.

**Gated (noted, not chased):** TRIBUTE 26, SoundFactory, CakeView/CakeHook latest, X-Packer (paid), Perry Saturn 2K26 (still Patreon-only), Prince arenas ($10/mo).

## Find 4 — Clean-bf51 lead (report-only, community + web fronts)

ext.to torrent "WWE 2K26 Monday Night War Edition FULL UNLOCKED (Uncracked) [PORTABLE]" (128.3 GB, 2 seeders / 5 leechers per ext.to; TGx 1/0) lists intact `bakedfile51.cak` (12 GB) + bf52 (2.1 GB), bf56 (12 GB), bf57 (12 GB), bf60 (12 GB), bf61 (12.1 GB), bf80 (9.1 GB), bf90 (5.1 GB), bf100 (20.2 GB). A torrent client can select individual files — bf51 alone is ~12 GB. **Not downloaded** (disk + whole-game rule). **Version risk:** the listing is sloppy ("(2023)"), so its CAKs may not match v1.06 — verify before trusting any file pulled from it. URL: https://ext.to/wwe-2k26-monday-night-war-edition-2023-full-unlocked-uncracked-portable-20279086/ — infohash NOT retrieved (ext.to page open failed on a browser-service error). Note: this is the GameDrive set, already staged — the value is per-file selection of bf51, not the whole set.

## Per-CAK coverage table (the required deliverable)

| Blocked CAK | Size | What it holds | Pre-extracted coverage | Still needs |
|---|---|---|---|---|
| **bf51** | 12.89 GB | Stock models — **CORRUPT in FitGirl as authored** | **NONE.** No extracted copy anywhere. | DODI repack (primary) OR ext.to portable per-file pull (~12 GB, version risk) |
| **bf52** | ~2.1–9.5 GB | Stock models | **NONE.** (One hunter cited a doc claiming our lane extracted bf52 — **conflicts with PROGRESS.md**, which says bf52 is blocked behind bf51 with only a sparse 12% GameDrive copy. PROGRESS.md governs; treat bf52 as blocked.) | DODI repack |
| **bf56** | 12.88 GB | Stock models | **NONE** (no CAK attribution on any find) | Disk expansion → extract from our own clean fg-02 (tools now in hand) |
| **bf57** | 12.85 GB | Stock models | **NONE** | Same as bf56 |
| **bf60** | ~12 GB | Textures + models | **NONE** | DODI repack |
| **bf61** | ~12.1 GB | Textures + models | **NONE** | DODI repack |
| **bf80** | ~9.1–9.75 GB | High-res textures | **NONE** | DODI repack |
| **bf90** | 5.45 GB | Catalogued already (219 entries, .bk2) | N/A — TOC already read | Disk expansion → extract from our own clean fg-02 |
| **bf100** | 22.26 GB | Stock models + updates | **NONE** | Disk expansion → extract (AuroraForge verified on both bf100 builds) |
| **fg-03 sound** | 27.36 GB | 90 sound `.pck` files | **Tools only** — free Sound Editor + data.xml (376 tracks, 28k+ announcer IDs). No audio files found. | Disk expansion → extract from our own verified fg-03 |
| **fg-04 exe layer** | 0.78 GB | Exe + DenuvOwO + coldclient | N/A — enumerated + verified | Extraction is a separate decision (no lane waiting on it) |

**Model-granularity coverage (the real progress):** backports and mod packs carry no CAK attribution, so coverage can't be mapped per-CAK — but **~25 wrestlers' stock base models are located online and no longer need the unpack**: Goldust, Orton, Ted DiBiase, Jericho, Evan Bourne, Cody Rhodes, Undertaker, Santino/Santina, Miz, Jeff Hardy, KENTA, Daniel Garcia, Hornswoggle, Billy/Chuck/Rico, CM Punk, Sheamus, Kenny Omega, Liv Morgan, Ted DiBiase Jr, Rhett Titus, Drew McIntyre, Seth Rollins (attires only), Eddie Guerrero, Kelly Kelly, HBK, Rey Mysterio, The Fiend. Of the 43 stock `.mcds` from PR #234, **0 of the 14 named priority targets** were found (Foley family, Angle, Austin, RVD, Abyss, New Jack, Khali, Muta, Boogeyman, Lita, Fenix, Elias brothers). Boogeyman '05 (slot 970) is already in hand in pwm-free/ as a 2K26 mod, but it's a 2005 attire mod, not confirmed stock.

## Honest gaps

1. **No Tier 4 CAK contents anywhere.** The unpack + DODI routes remain the only path for the 43 stock `.mcds`.
2. **No `.jsfb` tables, no sound `.pck` sets, no texture dumps** as standalone downloads anywhere.
3. **No extracted-set torrent** — every 2K26 torrent is a full game / repack / portable / PS5 FPKG.
4. **Inside-Discord visibility: zero.** No client, no joins. If extracted stock files are shared anywhere, it would be inside TRIBUTE (discord.gg/tributemodding, ~26.5k members), GORILLA (discord.gg/e9r6WPMsSF), or PWM (discord.gg/pwmods) member channels. A human joining those three servers and searching "extracted / base files / mcd / bakedfile" is the only way to close this.
5. **4 link-only backports unverified inside** (sizes check out; contents unconfirmed — only Eddie was opened). Kelly Kelly + HBK (~64 MB combined) are the cheapest to verify when disk allows.
6. **Grix All In '18 inner RAR unlisted** (221.85 MB nested RAR; needs a download to inventory).
7. **Billy/Chuck/Rico RAR4 filenames partially garbled** (walker encoding quirk); entry count (179) and file classes confirmed.
8. **SmackTalks Sound Editor direct thread URL not captured** — needs a browser visit.
9. **GameBanana hub page fetch failed** (browser-worker error, not a site block) — characterized via search only. Low risk: no GB-hosted 2K26 mod appeared in any search.
10. **GitHub code search is capped at 30 returned items** per query — a small unstarred repo could theoretically hide below the cutoff on the huge queries. Mitigated (the `baseModel.mcd` query returned all 23 hits; every plausible repo was tree-inspected). Residual risk low but nonzero.
11. **Other archive.org uploaders not exhaustively swept** — the sweep covered all `2k26`/`wwe 2k26`/`bakedfile` hits + the full 31-item list of the one mod uploader. A differently-titled upload could exist.
12. **Web search is index-limited** — private Drive/MEGA folders and Discord attachments are invisible by construction.

## Follow-ups (in priority order)

1. **Download the remaining archive.org packs when disk allows** (~1.5 GB total for all 24; the big ones are Scottish Warrior 521 MB, Visionary 267 MB, Grix All In 222 MB). Priority: the 3 JOEMASHUPS packs + the era attires (Jericho '08, Cody '11, Big Evil Taker, Punk '11). The 2 downloaded packs + 2 proof GLBs are already in hand.
2. **Verify Kelly Kelly + HBK backports** (~64 MB combined) — cheapest unverified finds.
3. **AuroraForge NT100 Linux binary** (307 MB, link in github-hunt.md) when disk allows — or build from the verified source in hand.
4. **Browser visit to smacktalks.org** for the Sound Editor download link.
5. **Human Discord check** (TRIBUTE / GORILLA / PWM) for extracted-file shares.
6. **Re-check PWM in a few weeks** — the Backporter tool (Oct 2026) means more 2K26→2K25 backports may appear.
7. **ext.to portable per-file bf51 pull** — after the disk expansion, with version verification against v1.06.
8. **Resolve the bf52 discrepancy** — PROGRESS.md says blocked; a Bannon `SOURCING_2K25_2K26.md` doc reportedly says extracted. Check that doc before any lane assumes bf52 is done.

## Per-front reports

- `github-hunt.md` — 32 repo searches, 9 code searches, 24 repos inspected; tooling downloads + verification; full repo table.
- `modding-hunt.md` — full 446-mod PWM census + 60+ searches; 5 backports; GameBanana/Nexus/SmackTalks/YouTube.
- `web-hunt.md` — archive.org sweep (24 packs, Range-verified listings), web search, file hosts, torrent indexes.
- `community-hunt.md` — Discord/forum map with public invites, full tools catalog, clean-bf51 lead.
- Raw API/search dumps in `raw/` (GitHub `repo*`/`code*`/`meta_*`/`rel_*`/`tree_*`; PWM `pwm_*`; RAR listings `rar-results-A/B/C.txt`).
- Manifests: `HUNT-GITHUB-2026-11-22.sha256`, `HUNT-MODDING-2026-11-22.sha256`, `HUNT-WEB-2026-11-22.sha256`, `HUNT-COMMUNITY-2026-11-22.sha256` (zero downloads).
