# WEB HUNT — Pre-extracted WWE 2K26 files (archive.org + web + file hosts + torrents)

**Date:** 2026-11-22 | **Front:** archive.org + general web + file hosts + torrent/magnet indexes (EXTRACTED sets only)
**Hunter note:** disk was tight (workspace 148G logical; /tmp tmpfs 100% full), so contents were verified
by HTTP Range-request inspection (ZIP central directories, RAR5/RAR4 header walks) wherever possible instead
of downloading. Only 2 small files were downloaded (~49 MB total, under the 100 MB cap).

## TL;DR

- **No complete or partial extracted dump of the Tier 4 CAKs exists anywhere found** — no `bakedfile51/52/56/57/60/61/80/90/100`
  contents, no `.jsfb` tables, no sound `.pck` sets, no "WWE 2K26 extracted" dump on archive.org, the web, file hosts,
  or torrent indexes. The blocked CAKs are **not unblocked** by this front.
- **Big real find: 24 archive.org character-mod packs = ~69 extracted 2K26 `.mcd` files** (base models + era attires,
  with `.mtls`/`.hpl`/`.ywa`/`.wdf`/`.ycl`/`.jmtl` + full DDS textures), all free, all contents verified by
  Range-request listing. Includes 3 JOEMASHUPS mods (Jericho '08, Daniel Garcia, Liv Morgan).
- **None of the 43 priority stock charIds** (Foley 144, Cactus 245, Mankind 246, Dude Love 247, Angle 105, Austin 101,
  RVD 116, Abyss 1347, New Jack 1349, Khali 419, Muta 1117, Boogeyman 970, Lita 124, Rey Fenix 1453, Elias bros.) is
  in this set — but the baseModel.mcd in each pack IS that wrestler's stock 2K26 base model, so 20+ wrestlers'
  stock base models are already extracted online (see table).
- **No extracted-set torrent exists.** Every 2K26 torrent found is a full game / repack / portable (GameDrive,
  FitGirl, DODI, InsaneRamZes) or a PS5 FPKG. No magnet/infohash for an extracted set to report.
- **Free CakeView on archive.org** (v1.0.0.52224 + v1.14.1 with a 220-file tools dir) — the mod installer is normally
  Patreon-gated; flagging for the tools front, not downloaded by this lane.

---

## 1. DOWNLOADED + VERIFIED (2 files, 51,361,969 bytes total)

| File | Size (bytes) | SHA-256 | Verified |
|---|---|---|---|
| `downloads/web/goldust.zip` | 25,348,896 | `22dfcc7943c0502211fb8484ba43b0e34ee0036863225b91b6992c9929bfebae` | size exact vs archive.org metadata; `unzip -t` clean; contents match Range listing exactly |
| `downloads/web/Daniel Garcia by JoeMashups.7z` | 26,013,073 | `2fbc6267e7e8a114752278a6184bdd251e4bfd1e45b6c975912745fbd86dde51` | size exact vs metadata; `7z t` → "Everything is Ok"; 35 files |

Manifest: `HUNT-WEB-2026-11-22.sha256` (in this directory).

- **goldust.zip** — Goldust: `1509_Attire.mcd` (1,678,480) + `BaseModel/baseModel.mcd` (6,978,748) + `.hpl`/`.mtls` + 15 DDS textures.
- **Daniel Garcia by JoeMashups.7z** — Daniel Garcia: `536_Attire.mcd` (2,780,352) + `BaseModel/baseModel.mcd` (6,871,056) + `.hpl`/`.mtls`/`.jmtl` + DDS textures. Solid LZMA 7z, 56,714,896 bytes uncompressed.

---

## 2. ARCHIVE.ORG — CHARACTER MOD PACKS (contents verified, link-only unless §1)

All from one uploader (`carlamirianst98@gmail.com`), published July–August 2026, mediatype `data`.
Every pack below was content-listed via HTTP Range requests (ZIP central directory, or a RAR5/RAR4 header
walker — `rarwalk.py` in this directory; raw listings in `rar-results-A/B/C.txt`). Base URL pattern:
`https://archive.org/download/<identifier>/<filename>` — item page: `https://archive.org/details/<identifier>`.

| # | Item (identifier) | File / size | Contents (verified) |
|---|---|---|---|
| 1 | `goldust` | goldust.zip, 25.3 MB | Goldust: 1509_Attire.mcd + baseModel.mcd — **downloaded §1** |
| 2 | `422-randy-orton-10` | 422_RandyOrton10.zip, 29.1 MB | Randy Orton '10: 422_Attire.mcd (452 KB) + baseModel.mcd (6.76 MB), 30 entries |
| 3 | `1310-ted-di-biase-2018` | 1310_Ted_DiBiase_2018.zip, 46.7 MB | Ted DiBiase 2018: 136_Attire.mcd (3.09 MB) + baseModel.mcd (6.87 MB) + .ywa/.wdf/.ycl, 67 entries |
| 4 | `chris-jericho-08-joemashups` | Chris Jericho '08 JOEMASHUPS.zip, 46.6 MB | **JOEMASHUPS** Jericho '08: 154_Attire.mcd (9.07 MB) + baseModel.mcd (6.88 MB), 49 entries |
| 5 | `evan-bourne-09` | Evan Bourne '09.zip, 78.0 MB | Evan Bourne '09: 148_Attire.mcd (4.34 MB) + baseModel.mcd (8.41 MB) + moveset/profile/entvic JSONs, 62 entries |
| 6 | `undashing-cody-rhodes` | Undashing Cody Rhodes.zip, 69.8 MB | Cody Rhodes '11: 543_Attire.mcd (2.45 MB) + baseModel.mcd (7.06 MB) + GFX .bk2 (titantron/stage/apron/barricade/banner) + moveset JSON, 49 entries |
| 7 | `undertaker-big-evil-2003` | Undertaker_BigEvil_2003.zip, 72.9 MB | Undertaker Big Evil 2003: 210_Attire.mcd (10.66 MB) + baseModel.mcd (6.81 MB), 56 entries |
| 8 | `santina_202607` | SANTINA.zip, 65.5 MB | Santina Marella (1102) + Santino Marella (496): **4 .mcds** + .mdl files + .wem theme, 76 entries |
| 9 | `miz-11` | MIZ_11.zip, 67.3 MB | The Miz '11 (1422, 2 variants): **4 .mcds**, 106 entries |
| 10 | `summer-slam-09-jeff-hardy` | Summer Slam '09 Jeff Hardy.zip, 53.0 MB | Jeff Hardy '09 (112): baseModel.mcd + Attire.mcd + prop shirt .mcd (3029), 70 entries |
| 11 | `kenta-update-daz` | KENTA UPDATE DAZ.zip, 96.7 MB | KENTA (510, 3 variants): **6 .mcds**, 182 entries |
| 12 | `daniel-garcia-by-joe-mashups.-7z` | Daniel Garcia by JoeMashups.7z, 26.0 MB | **JOEMASHUPS** Daniel Garcia: 536_Attire.mcd + baseModel.mcd — **downloaded §1** |
| 13 | `hornswoggle-2-k-26` | Hornswoggle 2K26.rar, 33.8 MB | Hornswoggle (1536): 1536_Attire.mcd (534 KB) + baseModel.mcd (4.89 MB), 27 entries, RAR5 |
| 14 | `billy-chuck-rico-2-k-26` | Billy, Chuck & Rico 2K26.rar, 80.8 MB | Billy/Chuck/Rico 3-pack, RAR4, 179 entries, .mcd/.ywa/.bk2/.wem (charId 183 visible; my RAR4 name parser garbles filenames — structure confirmed, names partially unreadable) |
| 15 | `1371-cm-punk` | 1371_CM_Punk.rar, 53.1 MB | CM Punk '11 (1371): baseModel.mcd (7.06 MB) + WM27_2011 Attire.mcd (5.19 MB), 49 entries, RAR5 (+4 preview PNGs in item) |
| 16 | `279-sheamus-2019` | 279_Sheamus_2019.rar, 43.5 MB | Sheamus '10 (279): 279_Attire.mcd (4.40 MB) + baseModel.mcd (7.12 MB) + .ywa/.wdf/.ycl + .wem theme, 70 entries, RAR5 |
| 17 | `xxx-kenny-omega` | XXX_Kenny_Omega.rar, 47.2 MB | Kenny Omega: 112_Attire.mcd (11.02 MB) + baseModel.mcd (6.90 MB), 45 entries, RAR5 |
| 18 | `wednesday-addams-2k-26` | WednesdayAddams2k26.rar, 21.6 MB | Wednesday Addams (slot 248): 248_Attire.mcd (3.04 MB) + baseModel.mcd (5.79 MB) + Wedtest.json, 44 entries, RAR5 |
| 19 | `liv-morgan-dirt` | LIV MORGAN (DIRT).rar, 82.3 MB | **JOEMASHUPS** Liv Morgan: 129_Attire.mcd (**20.96 MB**) + baseModel.mcd (6.82 MB), 87 entries, RAR5 |
| 20 | `ted-dibiase-jr` | Ted Dibiase JR.rar, 30.8 MB | Ted DiBiase Jr (342): 342_Attire.mcd (5.92 MB) + baseModel.mcd (6.82 MB), 40 entries, RAR5 |
| 21 | `grix-rhett-titus` | Grix - Rhett Titus.rar, 68.8 MB | Rhett Titus (625): 625_Attire.mcd (12.85 MB) + baseModel.mcd (6.99 MB), 56 entries, RAR5 |
| 22 | `grix-all-in-18-more` | Grix - All In '18 (+More).rar, 221.9 MB | **Nested RAR**: outer holds `All_IN_18.json` (5,747 B) + inner `Grix - All In '18 (+More).rar` (221.85 MB) — inner contents NOT listable without download; link-only |
| 23 | `scottish-warrior-pack` | SCOTTISH WARRIOR PACK.rar, 521.5 MB | Drew McIntyre (278): **6 .mcds** (Default, Backlash '25, Bad Blood '24, WarGames, WM39 attires + base), 240 entries + .bk2/.wem/.png, RAR5 |
| 24 | `the-visionary-pack` | THE VISIONARY PACK.rar, 266.9 MB | Seth Rollins: **8 attire .mcds** (Netflix Debut, SNME XL, WM41, Messiah, SummerSlam 2015, SHIELD, Kingslayer 2017, Default; ~28–31 MB each), 291 entries, attire-only (no baseModel), RAR5 |

**Totals: ~69 `.mcd` files across 24 packs** (Billy/Chuck/Rico counted as 6; Grix All In '18 inner RAR uncounted).
Every pack also carries `.mtls` (+`.jmtl` materials) and full DDS texture sets; several carry `.hpl`/`.ywa`/`.wdf`/`.ycl`,
moveset/profile JSONs, `.bk2` GFX, and `.wem` themes.

**Character/slot IDs present:** 112 (Jeff Hardy / Omega attire), 129 (Liv Morgan), 136 (DiBiase attire), 148 (Bourne),
1509 (Goldust attire), 1536 (Hornswoggle), 154 (Jericho), 183 (Billy/Chuck/Rico), 210 (Undertaker), 248 (Wednesday),
278 (McIntyre), 279 (Sheamus), 342 (Ted Jr), 422 (Orton), 496 (Santino), 510 (KENTA), 536 (Garcia), 543 (Cody),
625 (Rhett Titus), 1102 (Santina), 1310 (DiBiase pack slot), 1371 (Punk), 1422 (Miz).

### Archive.org — tools found (flag for tools front, NOT downloaded here)

| Item | File / size | Contents (verified by Range listing) |
|---|---|---|
| `cakeview-release-v-1.0.0.52224` | Cakeview-release-v1.0.0.52224.zip, 25.6 MB | CakeView.exe + Qt5 DLLs + MaterialEditor.exe + oo2core_9_win64.dll + material_templates.json, 76 entries |
| `cakewview-1.14.1` | Cakewview 1.14.1.zip, 255.6 MB | CakeView 1.14.1, 488 entries incl. `tools/` (220 files) + `logs/bake-report.tsv` |

### Archive.org — other items checked, NOT 2K26 extracted content

| Item | What it is | Verdict |
|---|---|---|
| `forbidden-door-titavius` | FORBIDDEN DOOR TITAVIUS.zip, 1.95 GB | Custom-baked mod CAK (`titavius_aew_2026.cak`, 1.99 GB uncompressed) + 6 AEW arena discovery-profile JSONs + README. A baked mod archive, NOT extracted stock files. Link-only. |
| `download-wwe-2-k-26-v-1.06-6-dlcs-for-pc-full-version` | Cover JPEG only (361 KB) + description linking to FitGirl repack mirrors | Not extracted content. No game files on archive.org. |
| `tc-2026-r-f` | TC2026 rF.rar, 355 MB | **NASCAR rFactor mod** (GameData/Vehicles/TC2026/CAMARO/CAMRYNG .mas/.gen/.gmt) — not WWE. Walk aborted partway on a fetch timeout after 192 entries; enough to identify it. |
| `4ad1ff2f-b395-43a2-814f-3305d9f57e88` | Gameplay video (MP4, 1.38 GB) | Not files. |
| `lucky-ultimate-2-k-26-patch-mod` | LUCKY ULTIMATE 2K26 PATCH MOD (software) | PPSSPP patch mod, not PC 2K26 files. |
| `wiki-garmr-liam-wwe-2k26-universe.fandom.com-20261112` | Fandom wiki dump | Text only. |
| `wwe-2k-23` | "WWE Collection" (WWE 2016–2023) | Older games, not 2K26. |
| `2k-26-roster-load`, assorted `youtube-*`, `twitch-*`, podcasts, trailers | Videos/audio | Not files. |
| Advancedsearch `bakedfile` | 0 hits | No bakedfile content on archive.org at all. |
| Advancedsearch `wwe 2k26` / `2k26` / `wwe 2k` | 16 / 132 / 296 hits | All data-mediatype WWE items above accounted for; rest is video/audio/text. |

---

## 3. GENERAL WEB SEARCH — no extracted dump found

Queries run (browser.search): "WWE 2K26 extracted files download", "\"WWE 2K26\" unpacked game files",
"\"bakedfile\" WWE 2K26", "2K26 decrypted .mcd download character models",
"\"WWE 2K26\" files mega OR \"google drive\" OR pixeldrain OR gofile",
"\"bakedfile51\" OR \"bakedfile100\" OR \"bakedfile56\" WWE",
"WWE 2K26 extracted torrent 1337x OR torrentgalaxy OR ext.to unpacked",
"\"WWE 2K26\" \".mcd\" OR \"jsfb\" OR \"extracted\" reddit OR forum download",
"filemood OR torrentfunk \"WWE 2K26\" torrent magnet",
"\"WWE 2K26\" archive.org mod download", "\"WWE 2K26\" 1337x torrent",
"\"WWE 2K26\" extracted game files reddit download models".

**What the web actually returns for these queries:**
- **PPSSPP fan mods dominate** (shelaf.net, gamehelptech.com, mokoweb.com, luckyultimate.blogspot.com,
  bornforgamer.blogspot.com, olatix.blogspot.com): "WWE 2K26 PPSSPP ISO" 2–6 GB fan rebuilds of old PSP games
  (SmackDown vs Raw 2011 base). NOT PC 2K26 files. MediaFire links for these are 3.81 GB / 5.24 GB / 5.28 GB
  PSP archives — irrelevant.
- **Community Creations guides** (athlonsports.com, operationsports.com, umatechnology.org): in-game downloads,
  not files. OperationsSports notes Tribute/CakeView installers are Patreon-gated (see §2 tools note).
- **Full-game repack/portable pages** (gamepciso.com ElAmigos Hypervisor bypass, ovagames.com, repack-igruha.net,
  itorrents-igruha.org): whole-game downloads with MediaFire/Google/Gofile/Datanodes/Pixeldrain/Megaup links —
  NOT extracted content. Not downloaded (we have the game).
- **Aurora CAK Foundry v1.7.5 / Aurora Forge v1.7.5** (Patreon posts by Dgran98, releases on
  github.com/davegranlet/AuroraForge_WWE_PC-Game_Modding_Tool): standalone 2K26 CAK extractor/baker, tested on
  all 15 CAKs from v1.06 and v1.14 incl. both bakedfile100 variants. **Tool, not content** — tools/GitHub front
  territory; noted here only because it proves the community CAN extract Tier 4 CAKs. No extracted files ship with it.
- **2K25 torrents only** on magnet indexes (filemood.com, magnetlink.net, yhg007.com): WWE 2K25 sets with
  bakedfile51/56/57/60/61/100 listed — wrong game, not pursued.
- **No hits at all** for: extracted `.jsfb` tables, sound `.pck` sets, "2K26 unpacked" dumps, per-CAK downloads,
  or any Google Drive / MEGA / pixeldrain / gofile link to extracted 2K26 content.

## 4. FILE HOSTS — checked via search results

| Host / link | What it is | Verdict |
|---|---|---|
| mediafire.com `WWE.2K26.v1.14-DenuvOwO.7z` (19.97 MB, 2026-07-23) | v1.14 update/crack (DenuvOwO) | Not extracted content. Not downloaded. |
| mediafire.com PPSSPP files (3.81–5.33 GB) | PSP fan-mod archives, Wii ISO | Irrelevant. |
| gamepciso.com ElAmigos page | Full game + v1.14 update via MediaFire/Google/Gofile/Datanodes/Pixeldrain/Megaup/1fichier | Whole game, not extracted. |
| tms.ogpc.info "TEAM CUBED Google Drive" links | Unrelated Google Drive folders (character/texture/audio models for some other project) | Not WWE. Surfaced by a keyword search; not 2K26. |
| ko-fi.com NBA 2K26 cyberface pack ($23.99) | Paid NBA mod, encrypted via Modium | Wrong game + paid. Noted only. |

## 5. TORRENTS / MAGNETS — no extracted set exists

| Torrent | Source | Size | Seeds/Leeches | Verdict |
|---|---|---|---|---|
| WWE 2K26 Monday Night War Edition FULL UNLOCKED (Uncracked) [PORTABLE] — GameDrive | ext.to + torrentgalaxy.net | 128.3 GB, 101 files (all 14 CAKs + sound .pck set + exe) | ext.to: 2/5; TGx: 1/0 | **This is the GameDrive set — already staged. NOT extracted.** Full installed game with packed CAKs. Infohash NOT retrieved: browser.open of the ext.to page failed (browser-service error, not retried per instructions); no magnet appeared in any search result. |
| WWE 2K26 (v1.06 + 6 DLCs) [FitGirl Hypervisor Monkey Repack] | ext.to related | 107.8 GB, 9 files | 70/50 | Our own repack. Not extracted. |
| WWE 2K26: King of Kings Edition (v1.06 + All DLCs) [DODI / DenuvOwO Repack] | ext.to related | 108.7 GB, 4 files | 3/7 | Repack. Not extracted. |
| WWE 2K26 [P] (24604914 + 12 DLC) [Portable] — InsaneRamZes | ext.to related | 141.36 GB, 120 files | 0/2 | Portable full game. Not extracted. |
| WWE 2K26: King of Kings Edition v01.018.000 FPKG — Alex_Paradox | ext.to related | 131.85 GB, 14 files | 0/0 | PS5. Not extracted, wrong platform. |
| 1337x / TorrentFunk / filemood / magnetlink.net | search | — | — | No 2K26 extracted-set entries found anywhere; only the repacks above and 2K25 sets. |

**No torrent download was started** (per task rules; another lane owns qBittorrent). There is no extracted-set
torrent to hand that lane — if one appears later, this section is where its infohash belongs.

---

## 6. WHAT THIS UNBLOCKS (mapping to blocked CAKs)

**Directly: nothing on the blocked Tier 4 CAKs.** No bf51/52/56/57/60/61/80/90/100 contents were found
anywhere on this front, and none of the 43 priority stock `.mcd` charIds is in the archive.org set.

**Indirectly — real value:**
- **~20 wrestlers' stock base models are already extracted online** (the `baseModel.mcd` in each pack is the
  stock 2K26 base model the modder built on): Goldust, Orton, Ted DiBiase, Jericho, Evan Bourne, Cody Rhodes,
  Undertaker, Santino/Santina, Miz, Jeff Hardy, KENTA, Daniel Garcia, Hornswoggle, Billy/Chuck/Rico, CM Punk,
  Sheamus, Kenny Omega, Wednesday Addams (custom), Liv Morgan, Ted DiBiase Jr, Rhett Titus, Drew McIntyre.
  Plus **~45 era/alt attire `.mcd`s** (Jericho '08, Cody '11 Undashing, Big Evil Taker 2003, Punk '11 WM27,
  Orton '10, Sheamus '10, Miz '11, Hardy '09, Bourne '09, McIntyre ×5, Rollins ×8, KENTA ×3, etc.) —
  the exact era-attire class Bannon builds.
- **3 JOEMASHUPS mods** (Jericho '08, Daniel Garcia, Liv Morgan) — Mars's named priority modder.
- **Free CakeView** (both versions) removes the Patreon gate on the installer for anyone pulling these packs.
- The packs prove the extraction pipeline works end-to-end for 2K26 (baseModel + attire + textures + physics
  files), and give the Bannon converter ~69 real 2K26 `.mcd` test cases without touching the blocked CAKs.

## 7. HONEST GAPS

1. **No Tier 4 CAK contents anywhere.** bf51 (corrupt in FitGirl) / bf52 / bf56 / bf57 / bf60 / bf61 / bf80 / bf90 / bf100
   extracted contents: zero finds. The unpack + DODI routes remain the only path for the 43 stock `.mcd`s.
2. **No `.jsfb` tables, no sound `.pck` sets, no texture dumps** found as standalone downloads.
3. **No extracted-set torrent** (no infohash/seed counts to report — nothing exists to seed).
4. **Grix All In '18 inner RAR unlisted** (221.85 MB nested RAR; needs a download to inventory).
5. **Billy/Chuck/Rico RAR4 filenames partially garbled** by my walker (encoding quirk); entry count (179) and
   file classes are confirmed, individual names are not all readable.
6. **GameDrive torrent infohash not retrieved** (ext.to page open failed with a browser-service error; not retried).
   Low value — the set is already staged — but the hash is missing from this report.
7. **TC2026 rF walk aborted mid-file** on a fetch timeout (192/unknown entries) — enough to identify it as NASCAR,
   not WWE; no further value.
8. **Other archive.org uploaders not exhaustively swept**: the sweep covered all `2k26`/`wwe 2k26`/`bakedfile`
   hits plus the full 31-item list of the one mod uploader. A differently-titled upload (no "2k26" in metadata)
   could exist and would not have matched.
9. **Web search is index-limited**: file-host links that aren't indexed (private Drive/MEGA folders, Discord
   attachments) are invisible to this front by construction.

## 8. METHOD NOTE (reproducibility)

- archive.org: `advancedsearch.php` (queries `wwe 2k26`, `2k26`, `bakedfile`, `wwe 2k`, uploader filter) +
  `archive.org/metadata/<id>` for file lists/sizes.
- Content verification without downloading: ZIPs via Range-fetched EOCD + central directory parse;
  RARs via a Range-request header walker (`rarwalk.py`, RAR5+RAR4; note the RAR5 gotcha — `header_size`
  excludes the size varint itself and the CRC, so block end = pos + 4 + len(size varint) + header_size + data_size).
- Downloads: `curl -sSL --fail` (the `-L` matters — archive.org download URLs 302 to `ia*.us.archive.org`;
  without it curl saves a 0-byte file). Verified by byte size vs metadata + `unzip -t` / `7z t` + SHA-256.
- Disk: workspace measured 148G logical (apparent size) at hunt start; /tmp is a 512 MB tmpfs at 100% —
  all work was done in the workspace hunt dir, no /tmp writes.
