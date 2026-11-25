# Lane A — How WWE 2K26 stores, loads, and renders its files

Date: 2026-11-23. Lane A (research). Game version measured: WWE 2K26 v1.06 (FitGirl / GameDrive) unless noted.

**Standing rule applied:** every claim below comes from a decrypted/extracted/deciphered file we actually hold, or from a catalogue built by reading a CAK's table of contents. Where the evidence runs out, it says so. Nothing is filled in with a guess about how 2K "probably" does it.

**Honesty correction first, because the owner was told "we have it all decrypted":** we do not. Measured state (`docs/2K26-COVERAGE.md` v1.06, 2026-11-20): **52,119 files / 60.71 GB mapped = 38.5% of the game (upper bound)**; **7,100 files / 2.90 GB extracted (≤1.8%, stale — understated since, but no re-audit has landed)**; **~0.36 GB decoded + verified (≤0.2%)**. The 7 unknown CAKs hold **95.94 GB stored, 87.6% of all CAK bytes**, and are not even catalogued — their contents are unknown, so every percentage is an upper bound and can only go down. Realistic expanded total is ~320–415 GB. Anything in this document that would need inside-CAK data is listed in §5 as blocked, with the exact file/table named.

---

## (a) STORAGE — as measured

### The pack table (all 14 CAKs, v1.06)

Source: `docs/2K26-COVERAGE.md` §1 (torrent file list + TOC reads with `tools/2k26-coverage/catcak.js` + Aurora CAK Foundry readers). Stored sizes are the torrent sizes; expanded sizes are from the catalogues.

| CAK | Stored | Status | Files | Expanded |
|---|---|---|---|---|
| bakedfile00 | 249 B | ✅ catalogued (TOC read) | 1 | 590,559,426 B (0.59 GB) — 1 external `.pck` |
| bakedfile01 | 4,316,569,388 B | ✅ catalogued | 41,298 | 15,901,019,272 B (15.90 GB) |
| bakedfile02 | 5,305,884 B | ✅ catalogued | 197 | 27,436,104 B (0.03 GB) |
| bakedfile03 | 1,656,355,688 B | ✅ catalogued | 7,800 | 4,442,313,816 B (4.44 GB) |
| bakedfile50 | 6,408 B | ✅ catalogued | 89 | 26,767,011,578 B (26.77 GB, all external `.pck`) |
| bakedfile51 | 12,886,159,034 B | ❌ UNKNOWN — no file on the VM | ? | ≥12.89 GB |
| bakedfile52 | 2,204,629,526 B | ✅ catalogued | 2,515 | 7,533,405,096 B (7.53 GB) |
| bakedfile56 | 12,882,660,157 B | ❌ UNKNOWN | ? | ≥12.88 GB |
| bakedfile57 | 12,851,758,188 B | ❌ UNKNOWN | ? | ≥12.85 GB |
| bakedfile60 | 12,886,739,214 B | ❌ UNKNOWN | ? | ≥12.89 GB |
| bakedfile61 | 12,991,547,947 B | ❌ UNKNOWN | ? | ≥12.99 GB |
| bakedfile80 | 9,752,997,791 B | ❌ UNKNOWN | ? | ≥9.75 GB |
| bakedfile90 | 5,445,116,260 B | ✅ catalogued (TOC read) | 219 | 5,445,095,828 B (5.45 GB, all `.bk2` video) |
| bakedfile100 | 21,687,134,664 B | ❌ UNKNOWN | ? | ≥21.69 GB |
| **Known (7 CAKs)** | 13,627,983,403 B | | **52,119** | **60,706,841,120 B (60.71 GB)** |
| **Unknown (7 CAKs)** | **95,938,996,995 B** | | **?** | **≥95.94 GB** |

Installed game total (torrent, exact): **137,811,025,270 B (137.81 GB)** = 14 CAKs 109.57 GB + 90 loose `.pck` sound banks 27.36 GB + exe/DLLs/txt 886 MB. Expanded-size floor: **≥157.53 GB**. A 15th Steam CAK (~12 GB, post-v1.06 patch, SteamDB depot 3717071) exists; its number and contents are not public. All percentages here are v1.06.

### What lives in which pack — as far as the catalogues say

Source: `assets/reference/wwe2k26/catalog-area-summary.json` (41 areas, built from the 7 known catalogues) + `docs/2K26-COVERAGE.md` §3. Only the match-relevant areas are tabulated; the full 41-area JSON is the source of record.

| Area | Files | Expanded | CAKs | File types inside |
|---|---|---|---|---|
| characters_models | 5,194 | 7,819.6 MB | 01 (2,795), 52 (1,796), 03 (601), 02 (2) | `.mcd!` 1,078 · `.tex!` 2,779 · `.jsfb` 1,051 · `.ycl!` 82 · `.mtls` 204 |
| animation | 697 | 3,003.0 MB | 01 (437), 03 (260) | `.clip` 691 · `.jsfb` 4 |
| arena_stadium | 3,198 | 187.1 MB | 01 (2,212), 03 (984), 02 (2) | `.jsfb` 2,842 · `.tex!` 264 · `.mtls` 51 · `.ycl!` 4 |
| audience_crowd | 828 | 3,621.3 MB | 01 (745), 03 (83) | `.tex!` 695 · `.jsfb` 111 · `.mtls` 22 |
| audio_commentary | 187 | 24,915.8 MB | 50 (87), 01 (64), 03 (26), 02 (7), 52 (3) | 123 extensionless (`.pck` payloads) · `.jsfb` 51 · `.clip` 2 |
| championship_belts | 8,508 | 2,333.8 MB | 01 (8,018), 03 (480), 52 (8), 02 (2) | `.tex!` 6,299 · `.mski` 1,042 · `.mcd!` 378 · `.mtls` 366 · `.cacd` 243 |
| entrance_cae | 9,149 | 100.0 MB | 01 (8,440), 03 (702), 52 (3), 02 (4) | `.jsfb` 8,864 · `.clip` 106 |
| props | 4,119 | 3,091.5 MB | 01 (3,940), 03 (170), 52 (8), 02 (1) | `.tex!` 2,192 · `.mtls` 813 · `.jsfb` 275 · `.ycl!` 103 |
| ui_general | 4,100 | 3,195.7 MB | 01 (2,700), 03 (1,017), 52 (382), 02 (1) | `.jsfb` 2,197 · `.tex!` 1,870 |
| orion_island | 973 | 784.3 MB | 03 (829), 01 (122), 02 (18), 50 (2), 52 (2) | `.jsfb` 909 |
| sdb_database | 12 | 90.4 MB | 01 (6), 03 (6) | `.xloc` 12 (the `.sdb` string databases) |
| movies_titantron | 482 | 78.8 MB | 01 (345), 03 (134), 02 (3) | `.mkrs` 246 · `.tex!` 233 · `.jsfb` 3 |
| lightshow_pyro | 2,365 | 177.4 MB | 01 (2,266), 03 (80), 52 (19) | `.jsfb` 2,243 · `.pkfx` 42 |
| cutscene_story | 3,919 | 2.9 MB | 01 (3,662), 03 (256), 02 (1) | `.jsfb` 3,919 |
| myrise_career | 2,717 | 334.3 MB | 01 (1,739), 03 (959), 02 (10), 52 (9) | `.jsfb` 2,640 |
| universe | 558 | 92.7 MB | 01 (316), 03 (231), 52 (10), 02 (1) | `.jsfb` 531 |
| mygm | 447 | 541.6 MB | 01 (212), 03 (95), 52 (138), 02 (2) | `.jsfb` 274 · `.tex!` 173 |
| myfaction | 613 | 765.7 MB | 01 (393), 03 (149), 52 (71) | `.jsfb` 293 · `.tex!` 320 |
| match_types_rules | 70 | 20.2 MB | 01 (58), 03 (8), 52 (3), 02 (1) | `.jsfb` 67 |
| gameplay_tables | 30 | 2.5 MB | 01 (23), 03 (5), 02 (2) | `.jsfb` 30 |
| roster_profiles | 12 | 0.7 MB | 01 (6), 03 (4), 02 (2) | `.jsfb` 12 |
| creation_cas | 192 | 36.3 MB | 01 (136), 02 (52), 03 (4) | `.jsfb` 131 · `.tex!` 61 |
| highlight_reel | 189 | 30.6 MB | 01 (162), 03 (17), 52 (9), 02 (1) | `.jsfb` 173 |
| settings_options | 149 | 99.7 MB | 01 (112), 03 (33), 52 (3), 02 (1) | `.jsfb` 98 · `.tex!` 48 |

What the catalogues say about the unknown CAKs (community identification only — denominator evidence, not pulled data; PortIT `CakeSource.cs`, isMrSUL/PortIT): **bf51 and bf80 carry high-resolution textures** (bf52, which we can check, is 2,514 `.dds` + 1 `.tdb` — pure textures, corroborating the pattern); **bf61 and bf100 carry smaller textures, and bf100 updates bf61**. bf56, bf57, bf60 have no community identification at all. No published file list exists for any of the seven.

### Compression / encryption — what is actually verified

- **Container format:** 7 of the 8 mod `.cak` files in hand start with magic `FDIR` + bytes `09 09 00 81`, then an obfuscated/compressed payload (measured: payload entropy ≈ 7.95 bits/byte; `7z` cannot open them; no internal listing readable on Linux). Source: `bannon-cak-extracted-report.md` §2 + `bannon-cak-extracted/registry.json` (sha256 per file).
- **Compression is Oodle:** Aurora CAK Foundry v1.7.5 notes (Patreon post, 2026-09-02, SHA-256 `9616EFF638E195763CE6260DA5416F6902BC58684C7F3A0D789381F2B65F3748) state "Real stored and Oodle-compressed extraction passed" on all 15 CAKs, and that **the user's own WWE 2K26 installation supplies Oodle — no Oodle DLL is included** with the tool. That is the whole of the verified Oodle evidence: the codec is Oodle, the decoder lives in the game install, and no Oodle bytes are in our hands. The exact Oodle variant / compression level per CAK is **not** measured — it is inside the locked CAKs.
- **Overlay rule (measured + community-documented):** CAKs overlay — a higher-numbered archive wins for the same path ("03 updates 01, 100 updates 61"). Measured across the 7 known catalogues: **5,976 paths appear in more than one CAK** (biggest overlap bf01×bf03: 5,475 paths); unique known content is **56.78 GB**, not the 60.71 GB per-CAK sum (dedup saves 3.93 GB / 6.5%). Source: `docs/2K26-COVERAGE.md` §2.
- **Expansion ratios (measured):** known CAKs expand at 2.68× (bf03) to 3.68× (bf01) of stored size. bf90 is the edge case: expanded is 20,432 B *under* its stored size (video barely compresses).
- **The mod `.cak`s use the same container:** the 8 arena-mod `.cak`s in hand (1,391,560,722 B total) are FDIR containers except Rev's `RVFREE01` proprietary container (532,799,912 B). Their contents are proven only by README/`.arenaprofile`, never by an internal listing. Source: `bannon-cak-extracted-report.md`.
- **bf00 is special:** 1 file, `streaming_install.pck`, 590,559,426 B expanded. The name is the only evidence about it (see §b).

### What the game has to open to get one thing

These are derived from the file layout in the catalogues — which files hold the pieces — not from observed runtime opens (those are unmeasured; see §5).

- **One character:** a `Characters/<id>/` folder holding a BaseModel `.mcd` + Attire `.mcd` files + `.mtls` + `.ycl` + per-garment `.dds` textures. Measured examples from converted files: a wrestler is 10–20 meshes, 46k–58k verts, 72k–90k tris, 175–462 joints, 10–16 texture maps (see `bannon-2k26-model-spec-measured.md`). The catch, measured in the catalogues: the known CAKs hold only **71 character BaseModel folders vs a 400+ roster** — most character models live in the unmapped CAKs. And the textures are split by resolution tier: the model (`.mcd`) sits in bf01, low/mid textures in bf52, high-res textures in bf51/bf80, smaller textures in bf61/bf100. So one full-quality character spans **at least bf01 + bf52 + bf51/bf80** — three or more archives. No single CAK contains a whole character.
- **One arena:** the `Arena/` area is 3,198 files / 187.1 MB, but it is 89% `.jsfb` tables (2,842) — the arena's *definition* is tables, while its geometry is props: the `Props/` listing (`bannon-2k26-announce-table/extract_props.txt`, 4,992 files) holds the prop `.mcd` files in bf01. Game arena geometry is **0 decoded** — no arena shell has ever been extracted from a CAK. The only arena `.cak` contents ever seen are mod packs (one `.cak` per arena, 23–533 MB each; e.g. Colosseum 277,716,278 B, WM42 239,209,480 B). A mod arena also needs its `.arenaprofile` (a ~500 B CSV line: arena id, base/template, brand, venue size, announcer) imported in TRIBUTE, and its display name resolves from the SDB by hash.
- **One animation:** animation lives in `.clips` banks — 799 `.clips` files / 3.17 GB in the known catalogues, 691 of them `.clip` files in the `animation` area alone. Banks are chunked by motion-id range (`MotionArea_26000_26500.clips`, `MotionArea_10330_10900.clips`, …). Measured from the decode batch (`bannon-2k26-extract-batch.md` §1b): **78 distinct banks, 676,505,032 B, 25,454 entries, 7,735,414 samples**; `--clipbankcheck` 78/78 ok with exact bit consumption. One landed clip JSON is ~0.5–1 MB (97 landed clips = 71,130,093 B). Move *definitions* are separate small files: `.adefs`, 155/157 extracted (98.7%). So one move = one `.adef` + one entry inside one range bank — the game opens one bank file, not the whole 3.17 GB. (That the game opens the bank lazily at move time rather than at match start is **not** proven by the files — see §5 Q10.)

---

## (b) LOADING — as evidenced

### What the files prove about loading

1. **The install itself is "streaming".** `bakedfile00` contains exactly one file: `streaming_install.pck` (590,559,426 B expanded). The name is the evidence: the game's own install package is labelled a streaming install. What streams, in what order, and what is playable before the rest arrives is **not** in any file we hold — the `.pck` itself is an external payload, never extracted.
2. **Audio is loose, not packed.** 90 `.pck` sound banks (27,357,571,004 B) sit as **loose files in the install**, outside every CAK — and the bf00/bf50 catalogue entries for them match the torrent names/sizes 90/90, 0 mismatches. The layout fact is measured; the loading implication is stated as layout evidence only: audio does not need a CAK opened to be read. When a given bank loads (boot, menu, match, entrance) is unmeasured.
3. **Animation is chunked by motion-id range.** The `.clips` banks are per-range files, and the decode batch proves the chunking is real: 78 distinct banks, some the same range in different cuts (three distinct `MotionArea_26000_26500` banks by content sha), intra-bank duplicate entries verified by parsing bank tables. The `animit-coverage.json` map has 11,372 clip-map rows; 5,277 parsed records; 5,890 bank-not-extracted. The file layout supports loading one range at a time. It does not prove when the game opens a bank.
4. **Move definitions are individual files.** `.adefs` are 155/157 extracted — per-move definition files, not one monolithic moveset blob.
5. **The whole mode/rules layer is ~1 MB of tables.** Tier 0 bf02 (fully extracted, 197/197 files, 27,436,104 B total) holds the tables that drive modes: `UniverseData.jsfb` 238,456 B, `MatchCreatorTables.jsfb` 73,280 B, `TeamsTable.jsfb` 14,608 B, `EntranceListData.jsfb` 375,016 B, `SuperStarTronSetup.jsfb` 19,092 B, `VictoryListData.jsfb` 30,736 B, `GMMode/stars.jsfb` 59 KB. All decoded 2026-11-20/21 (40 teams, 156 match-creator configs, 29 shows, 479 MyGM stars, 631 entrance sets). These are small, cheap, and separable from the multi-GB geometry/animation/audio layers.
6. **Strings are a separate small layer.** Sdb: 12 main + 6 Orion `.sdb`, **714,104 strings** (674,030 main + 40,074 Orion; ENG 112,310 keys, 8,548,195 B). Decoded PR #227. The `.sdb` area in the catalogues is 12 files / 90.4 MB. Names, UI text, belt names, and Island dialogue all resolve through this one layer.
7. **Entrances are table-driven per superstar.** `entrance_cae` is 9,149 files / 100.0 MB, of which 8,864 are `.jsfb` — entrance data is overwhelmingly small tables, plus 106 `.clip` files and 3 `.mcd`. Titantron videos are `.bk2` in bf90 (169 `Movies/` + 50 `UI/`, 5.45 GB), catalogued, never extracted.

### Boot → menu → match timeline — what can and cannot be said

| Phase | What the files show | Source |
|---|---|---|
| Boot | **Nothing decoded.** The executable + DLLs (886,473,868 B, 12 files) are not decompiled, not disassembled, and no loading-screen or boot-sequence file has been decoded. No file in hand says what loads at boot. | §5 Q1 |
| Main menu | **Almost nothing.** The real main-menu file is `SmartMenu_Screens.jsfb` (39,560 B, bf01) — it exists, it is catalogued, it is **unparsed** (only `CAS_Screens.jsfb`, 159,872 B, 332 strings, has ever been parsed; 82/83 screens unparsed). `MainMenu_Screens.jsfb` does not exist. UI paths: 8,073 inventoried, art 0 pulled. | `bannon-2k26-percent-to-100.md` §6 |
| Live menu (owner's 2K23 question) | **No evidence in the files we hold.** Nothing decoded describes what stays resident in the menu scene (arena? fighters? which ones?), or what loads when you enter a match vs what is already there. The menu lane owns the 2K23 code research (`~/workspace/bannon-main-menu-2k.md` — not yet written at the time of this lane). The only adjacent facts: `SmartMenu_Screens.jsfb` is the unparsed menu file, and entrance staging is table-driven (see above). | §5 Q4 |
| Character select | **Indirect only.** `CharProfileTable.jsfb` (bf02, 14,999 records) exists on the VM workdir, deliberately not re-decoded. The 936-charId audit (waves 1+2, merged to web-upgrade) proves the roster is addressed by charId, and the model audit proves only 71 BaseModel folders are in the known catalogues. Whether select loads only the picked fighters' `.mcd`/textures, or preloads the roster, is **not** in any file we hold. | §5 Q2 |
| Match start | **Indirect only.** A match needs: 2–4 fighters' `.mcd` + textures (bf01 + bf52 + bf51/bf80), the arena's `.jsfb` tables + props (bf01/bf03), the match-type rules (`MatchCreatorTables.jsfb`, 73 KB, decoded), the clips for the fighters' movesets (range banks, §a), commentary banks (loose `.pck`), and the referee. Which of those the game opens at the bell vs earlier is **not** in any file we hold. | §5 Q3 |
| Mid-match | **One measured fact:** clips are per-move entries in range banks, and the `.adef` per move is a separate file — the data layout is consistent with loading a move's clip when the move is called. But the runtime trigger (bank opened at match start vs at move input) is unproven. The only live-match evidence from our own side is Bannon's: 1 clip (chop 4662) plays in a match; the other 96 landed clips have no wiring. | §5 Q10 |

**What "on-demand vs preloaded" can actually be claimed from the files:** the *storage layout* is on-demand-shaped — small tables (Tier 0, Sdb), per-range clip banks, per-character folders, loose audio banks, per-arena profiles. Nothing in the layout requires opening a whole CAK, a whole roster, or a whole clip corpus to get one thing. But **no load order, no preload list, and no residency set is proven by any file we hold**. Any claim about what 2K26 preloads would be a guess, and this lane does not make it.

---

## (c) RENDERING / CULLING / LOD — as evidenced

### LODs — measured in the files, precisely

Source: the repo's own `.mcd` parser, `bannon-list3-work/mcd2glb/mcd.py` (`_parse_lods`, lines 11, 436–527), and the converter `bannon-list3-work/mcd2glb/mcd2glb.py` (lines 136–140, 208, 220, 462–469).

- Every `.mcd` model file carries a **`LODs` chunk: `[u32 lodCount=4]`** — 4 LOD levels per model, declared in the file header.
- **Character files report `lodCount=4` yet store all models in one section**, with the further LOD levels trailing unparsed (parser comment, verified on Chad Gable baseModel — 7 models, section 0). The parser's walk is driven by models remaining, not by `lodCount`.
- **Crowd files hold one section per LOD level: 6 sections × 2 models for `C_00`**, with footers up to ~10 KB. Crowd models therefore ship 6 LOD levels.
- The converter has a `--lod0` flag: crowd files carry 6 LOD levels (`C0/L0–L4`) that overlap in space, and "a near-use GLB keeps LOD0 (`C0_*`) only". Applied per file.
- **Shadow/LOD proxies are separate models:** `S_*` models are low-poly shadow/LOD proxies of the `M_*` part — the converter skips them (`mcd2glb.py` line 208).
- **What Bannon actually carries:** only LOD0. The converter exports the first section; the trailing LOD levels are unparsed and never land in any GLB. Every stock GLB in the repo (30,084–103,798 tris) is the highest-detail level only. 2K26 ships the lower levels in the same file; Bannon drops them at conversion.
- **LOD switch distances are not in any file we hold.** The levels exist; the distance/threshold table that picks between them is not decoded. See §5 Q9.

### What stays out of memory until needed — file-layout evidence only

- **Unpicked characters:** their `.mcd` + textures live in bf01/bf52/bf51/bf80 and are only opened when addressed — there is no roster blob to preload (the roster is a 14,999-record table + per-folder models). But no preload list is proven; see §5 Q2.
- **Crowd:** the `audience_crowd` area is 828 files / 3,621.3 MB, of which 695 are textures (`.tex!`) — crowd cost is dominated by textures, not geometry, and crowd models carry 6 LOD levels. The crowd `.jsfb` tables (111 files) that would say how the crowd is assembled are undecoded.
- **Entrance staging:** entrance data is 8,864 small `.jsfb` tables + 106 clips; titantron videos are `.bk2` in bf90. Nothing decoded says when entrance staging loads relative to the match.
- **Unpicked arenas:** each arena is its own `.cak` (mod packs) or its own `Arena/` tables + props (game data). No arena geometry is decoded, so no arena residency claim can be made.

### Culling, frustum, per-part visibility

- **Hide/culling system exists by name and size:** `HideCtrlData`, **6.8 MB, catalogued, not extracted** (28-system table, system #24, score 0). It is the file that would say what gets hidden and when. Its contents are inside the locked bf01. Nothing about its rules is known. See §5 Q5.
- **Camera:** `director2_wwe.iff`, **1.78 MB, missing** (system #22, score 0). No camera data is decoded, so no frustum-culling claim can be made. See §5 Q6.
- **Per-part visibility:** characters are 10–20 separate meshes per file (measured: referees 9–10 meshes, wrestlers 14–20), and arenas place props per-arena via PropsSets (88 decoded, 1,066,622 B). The *mechanism* for hiding a part exists in the file structure (separate meshes, per-arena placement), but the *rules* (what hides when) live in HideCtrlData. Not claimed beyond that.
- **Post effects / palettes:** missing, in bf01 (8Bit, 16Bit, BadVHS, Sepia, Vignette, CrossLensFilter… — names only, from the catalogue). System #23, score 0.

### Texture streaming / mips — measured in the files

Measured this lane by reading DDS headers of 308 `.dds` files in the workspace (10 distinct files sampled):

| File | Size | Mip levels | Mip flag |
|---|---|---|---|
| `design_nrm.dds` | 1024×1024 | 11 | yes |
| `blue_color.dds` / `blue_nrm.dds` / `green_*` / `red_*` | 1024×1024 | 11 | yes |
| `jumbochair_color.dds` / `jumbochair_nrm.dds` | 512×512 | 10 | yes |
| `design_color.dds` | 1254×1254 | 1 | no |

So 2K26 textures ship as **mipmapped DDS**: a 1024×1024 texture carries a full 11-level mip chain, 512×512 carries 10. The format supports mip streaming. **Whether the engine streams mips on demand (loads low mips first, pages high mips in) is not proven by any file we hold** — that is runtime behaviour, and the hi-res textures that would show the top of the chain live in the unknown bf51/bf80. See §5 Q7. One file (`design_color.dds`, 1254×1254, non-power-of-two) ships with no mips at all — mip chains are per-texture, not universal.

### What 2K26 draws vs culls — the honest summary

The files prove the *assets* for LOD (4 levels per character model, 6 for crowd, separate shadow proxies), mipmapped textures, per-part meshes, per-arena prop placement, and the *existence* of a HideCtrlData culling system and a director camera file. They do **not** prove any runtime culling decision: no frustum test, no LOD distance, no hide rule, no draw-call budget is in any decoded file. Those are all §5.

---

## (d) What 2K26 does NOT do that Bannon currently does

Contrasts that are measured on both sides (Bannon side from `bannon-2k26-data-live-wiring.md`, the 2026-11-22 audit, and the live-build census):

1. **2K26 never ships its content as one monolithic file; Bannon's engine is one 5,614,597 B HTML file.** 2K26's content is split across 14 CAKs + 90 loose audio banks + per-folder models + per-range clip banks + ~1 MB tables. Bannon appends bricks into a single `BANNON_v150.html` that the phone must fetch whole (owner playtest 2026-11-23: ~5 min before he can move). The 2K26 layout has no single-file equivalent to fetch.
2. **2K26 ships 4 LODs per character model and 6 for crowd; Bannon ships LOD0 only and has no LOD switching.** Our converter drops the trailing LOD levels at conversion, and the engine has no distance-based model swap. Bannon's fighters are always full-detail (30k–104k tris each) — the live census was 617,185 tris / 77 skinned / 75 shader programs (Wave 5, stated, no `report.json` in repo).
3. **2K26 textures are mipmapped DDS (11 levels at 1024²); Bannon converts DDS → WebP, which has no mip chain.** Bannon's texture pipeline drops mipmaps at conversion, so there is no texture mip streaming to do — the format that would carry it is gone before the game loads.
4. **2K26 clips live in per-range banks inside CAKs; Bannon landed 97 clips as individual JSONs (71.1 MB) and fetches them by hash.** The fetch-by-hash pattern is actually similar in shape to 2K26's per-entry addressing — but Bannon's deploy tree ships all 97, and only 1 (chop 4662) is wired to play. 2K26's equivalent corpus is 799 `.clips` files / 3.17 GB in known catalogues, of which we have decoded a fraction.
5. **2K26 audio is 27.36 GB of loose `.pck` banks; Bannon has 0 decoded audio and a jukebox with no track list.** `MusicList.jsfb` (64,392 B, bf01) is missing. Bannon has no audio streaming layer at all.
6. **2K26's mode/rules layer is ~1 MB of tables; Bannon's equivalent bricks are unappended.** Tier 0 (Universe, match types, entrances, MyGM) is decoded and in the repo but the bricks are not appended to the engine — the 2026-11-22 audit found `BANNON_2K26_TIER0` 0 hits in the live build. 2K26's tables are small enough to be resident; Bannon hasn't even loaded them.
7. **2K26's ring is 17 real GLBs from bf01; Bannon's ring kit is live but places no steps.** PR #369 (open) places both steps from PropsSet data. The steps default is a Bannon-authored slot default, not a 2K26 measurement.
8. **What cannot be claimed as a contrast:** whether 2K26 preloads a whole roster, whether it compiles all shaders at the bell, and whether it fetches a whole clip corpus at match start. No file we hold proves any of those either way — they are §5 questions, not contrasts. Do not present them as "2K26 doesn't do X".

---

## (e) Blocked questions — every question the locked CAKs still block

Each entry names the exact file/table that would answer it, and where that file lives (or is believed to live).

| # | Question | Exact file/table that would answer it | Where it lives / blocker |
|---|---|---|---|
| Q1 | What loads at boot, and in what order? | The game executable + DLLs (`WWE2K26.exe` + 11 others, 886,473,868 B total) — needs decompilation/disassembly or a runtime trace on a Windows install. No data file describes boot order. | Exe/DLLs undecoded; runtime observation needs a Windows host with the game installed. |
| Q2 | Does character select load only the picked fighters, or preload the roster? What does one fighter's load cost? | `CharProfileTable.jsfb` (bf02, 14,999 records — extracted, on the VM workdir, deliberately not re-decoded) + `Characters/<id>/` BaseModel folders + the bf51/bf80/bf61/bf100 texture catalogues. | CharProfileTable needs a VM decode run; texture CAKs are 4 of the 7 unknown CAKs. |
| Q3 | What loads at match start vs earlier (arena, fighters, referee, commentary, rules)? | `Arena/` files (3,198 files, bf01/bf03, 0 decoded) + `MatchCreatorTables.jsfb` (decoded — rules are known, load timing is not) + runtime observation. | Arena `.jsfb` tables need extraction + decode; load timing needs a runtime trace. |
| Q4 | Live menu: what stays resident in the menu scene (arena? fighters? which ones?), what loads on entering a match vs what is already there? (2K23 + 2K26) | `SmartMenu_Screens.jsfb` (39,560 B, bf01 — catalogued, unparsed) + 2K23's equivalent menu files (menu lane owns this research; 2K23 code is not in this lane's hands). | SmartMenu needs a decode run; 2K23 files are the menu lane's scope, not duplicated here. |
| Q5 | What are the hide/culling rules — what gets hidden, when, per match type / camera? | `HideCtrlData` (6.8 MB, bf01 — catalogued, not extracted). | Inside locked bf01; needs Aurora extraction on Windows + decode. |
| Q6 | Camera / frustum culling — what is drawn vs culled per camera? | `director2_wwe.iff` (1.78 MB — catalogued, not extracted). | Inside locked bf01 (per the 28-system table); needs extraction + decode. |
| Q7 | Does the engine stream texture mips on demand, and what are the mip-switch distances? | The hi-res texture CAKs (bf51/bf80) + the texture streaming tables — file format proves mips exist (11 levels at 1024², measured), runtime behaviour is unproven. | bf51/bf80 are unknown CAKs; behaviour needs a runtime trace. |
| Q8 | When are shaders compiled — at boot, at match load, or on first use? | No shader files are identified in any known catalogue; the answer lives in the exe/DLLs or in a shader cache format not yet catalogued. | Needs exe analysis or a runtime trace; no file in hand even names the shader system. |
| Q9 | What are the LOD switch distances for characters, crowd, and arenas? | The LOD levels exist in `.mcd` files (lodCount=4 characters, 6 crowd sections — measured in `mcd.py`), but the distance/threshold table is not decoded; likely in `audience_crowd` `.jsfb` (111 files, undecoded) or engine code. | Needs the crowd/arena `.jsfb` decode +/− exe analysis. |
| Q10 | When is a clip bank opened — at match start, at moveset load, or at move input? | The `.clips` bank files themselves are in hand (78 banks decoded, 25,454 entries) and the move→bank map is `animit-coverage.json` (11,372 rows) — but the *trigger* is runtime behaviour, not file data. | Needs a runtime trace on a Windows install; no file in hand records load triggers. |
| Q11 | When does audio stream — which `.pck` bank loads for entrances, commentary, crowd, match? | `MusicList.jsfb` (64,392 B, bf01 — missing) + the 90 loose `.pck` banks (27.36 GB, catalogued, 0 samples decoded). | MusicList needs extraction + decode; `.pck` contents need a decoder. |
| Q12 | What does one full-quality character cost, and which CAKs does it span? | The bf51/56/57/60/61/80/100 catalogues — the texture tiers (bf51/bf80 hi-res, bf61/bf100 smaller) are community-identified only. | 7 unknown CAKs; needs one-at-a-time extract → TOC-read (`tools/2k26-coverage/catcak.js`), 13–22 GB free each, VM disk relief first. |
| Q13 | When do entrance staging, titantron videos, and victory scenes load? | `EntranceListData.jsfb` / `SuperStarTronSetup.jsfb` / `VictoryListData.jsfb` (decoded — assignments known, timing not) + bf90 `.bk2` videos (219 files, 5.45 GB, catalogued, 0 extracted). | `.bk2` extraction + transcode + runtime observation. |
| Q14 | What is in the 15th Steam CAK (~12 GB, post-v1.06)? | Unknown — number and contents not public (SteamDB depot 3717071). | Needs a current Steam install or a published manifest; no file in hand names it. |
| Q15 | What is `streaming_install.pck` (bf00, 590,559,426 B) — what streams, in what order, what is playable first? | The `.pck` itself (external payload, never extracted) + the installer's manifest. | Needs extraction of the bf00 payload; the name is the only evidence in hand. |
| Q16 | How are the 3,198 `Arena/` files used at load — which tables drive arena geometry vs props vs lighting? | `Arena/` `.jsfb` tables (2,842 files, bf01/bf03, 0 decoded) + `Props/` `.mcd` geometry (4,992-file listing in hand, `.mcd` files themselves inside bf01). | Needs bf01 extraction + `.jsfb` decode + `.mcd`→GLB conversion. |

---

## Sources (all read this lane)

- `docs/2K26-COVERAGE.md` v1.06 (2026-11-20) — CAK table, denominator math, per-category table, community sources. Repo `mhvnsnt/Bannon`, branch `muse/web-upgrade`.
- `assets/reference/wwe2k26/catalog-area-summary.json` — 41 areas from the 7 known catalogues (this lane re-read it live).
- `~/workspace/bannon-2k26-model-spec-measured.md` — measured GLB spec (meshes/tris/joints/textures), 2026-11-23.
- `~/workspace/bannon-cak-extracted-report.md` + `~/workspace/bannon-cak-extracted/registry.json` — 8 mod `.cak`s, FDIR/RVFREE01, entropy, sha256.
- `~/workspace/bannon-unblock-vm-prep.md` §1 — Aurora CAK Foundry v1.7.5/1.7.5a, Oodle supplied by the game install, SHA `9616EFF6…`, GitHub 404.
- `~/workspace/bannon-2k26-extract-batch.md` — 78 clip banks (25,454 entries), 25 new GLBs, 117 WebPs, 7 new `.jsfb` decodes, motionarea manifests.
- `~/workspace/bannon-2k26-percent-to-100.md` — Sdb 714,104 strings, Tier 0 decodes, UI screens (SmartMenu 39,560 B, 82/83 unparsed), PropsSets, live-build census.
- `~/workspace/bannon-all-clips-100.md` — clip inventory (11,372 rows, 5,277 parsed, 5,890 bank-not-extracted, 97 landed, 1 live).
- `~/workspace/bannon-2k26-100-percent-execution.md` — Tier 0 file list + sizes, 28-system table (HideCtrlData, director2, MusicList, GameTypeData).
- `~/workspace/bannon-2k26-data-live-wiring.md` — Bannon-side loader map, deploy rule, live footholds.
- `bannon-list3-work/mcd2glb/mcd.py` (`_parse_lods`) + `mcd2glb.py` (`--lod0`) — LOD chunk format, lodCount=4, crowd 6 sections, S_* shadow proxies.
- DDS header reads this lane (308 `.dds` files in workspace; 10 distinct sampled) — mip levels 11 @ 1024², 10 @ 512², 1 @ 1254².
- `bannon-hidden-systems-catalogue.md` — HideCtrlData 6.8 MB, system inventory.
