# Bannon .CAK / Mod-Zip Extraction Report

**Date:** 2026-11-22 (owner go-ahead given 2026-11-22: process the .cak and mod zip packs, Colosseum first)
**Source dir:** `~/workspace/bannon-mods/`
**Extract root:** `~/workspace/bannon-cak-extracted/` (nothing was extracted into `/tmp`; home disk had ~126 GB free)
**Registry:** `~/workspace/bannon-cak-extracted/registry.json` (machine-readable: every pack, .cak and .arenaprofile with sizes + sha256, plus the full raw profile strings)
**Rules followed:** no `.exe`/installer was run (none found in the extracted tree; two Windows DLL plugins in the Rev pack were inventoried only, not executed). Def Jam originals and existing GLBs were not touched or overwritten.

## Summary

8 of 10 packs extracted cleanly (5 true ZIPs via 7z, 3 RAR5 via unrar 7.00 — installed with apt: `unrar`, `unar`, `libarchive-tools`; the package named `bsdtar` does not exist, per brief). **8 .cak files (1,391,560,722 B total) and 16 .arenaprofile files** inventoried with sha256. 2 packs are dead/blocked (see §5).

## 1. Packs extracted

| # | Pack | Format | Archive size | Contents |
|---|---|---|---|---|
| 1 | `the-colosseum-xeno.zip` | ZIP | 262,617,017 B | Colosseum by Xeno — 4 files |
| 2 | `hell-in-a-cell-2009.zip` | ZIP | 74,731,344 B | Hell in a Cell 2009 by RedWolf — 2 files |
| 3 | `wrestlemania-30.zip` | ZIP | 23,156,666 B | WrestleMania 30 by RedWolf — 1 files |
| 4 | `light-tube-deathmatch-propset.zip` | ZIP | 5,325 B | Simple Light Tube Deathmatch by WildJumbo2K — 4 files |
| 5 | `arenas-free-pack-1-rev.zip` | ZIP | 533,574,431 B | 2K26 Free Pack by Rev — 13 files |
| 6 | `tlc-2009-ses.zip` | RAR5 | 126,555,759 B | TLC 2009 SEs — 3 files |
| 7 | `wrestlemania-20.zip` | RAR5 | 89,482,457 B | WrestleMania 20 (BITW, FIXED) — 4 files |
| 8 | `wrestlemania-42-heisenfick.zip` | RAR5 | 214,167,658 B | WrestleMania 42 by Heisenfick/MF — 6 files |

## 2. .cak inventory (verified — name, size, sha256, magic)

7 of 8 .caks are standard WWE 2K CAK containers: magic `FDIR` + bytes `09 09 00 81`, then obfuscated/compressed payload. `7z l` cannot open them as archives. Readable strings inside are sparse: `Created Using ArenaFX addon` (LIGHTTUBE, HIAC09), Havok texture markers (`hkxTextureInplace`, `hkxTextureFile`, `inplaceTextures`, `externalTextures`) in HIAC09, and one `LED_Arena_010_e` string in WM30. **No file listing can be produced on Linux — the directory inside is not readable without Aurora CAK Foundry (Windows-only). Contents below are therefore what the pack's README/profile proves, not a listing of the .cak internals.**

The 8th .cak is different: `Rev_Free_Pack_2026.cak` starts with magic `RVFREE01`, version 1 — a Rev-specific container, not FDIR. Its payload strings are random-looking (encrypted/obfuscated); no internal filenames are readable.

| .cak | Size (B) | Magic | sha256 |
|---|---|---|---|
| `Rev_Free_Pack_2026.cak` | 532,799,912 | RVFREE01 | `2afcbb7687a8cd7f82326c8dc81d536b66c1c140506872202076cdef3a46e4a0` |
| `fbx_Colosseum_Flat.cak` | 277,716,278 | FDIR\t\t\x00\x81 | `601a1cfb08427cb5d5ce10e9bafa355c86aed6f37b02add599532e735bb20843` |
| `WRESTLEMANIA_42_MF.cak` | 239,209,480 | FDIR\t\t\x00\x81 | `17d6440374fde5a81c7c2cda9d587feccb7c2f0f23d804e5197454800a656378` |
| `TLC2009_SEs.cak` | 148,970,023 | FDIR\t\t\x00\x81 | `cd7506adbce7282c1cf6c38fa2223c9cccfae0296a3a779b0de89d367d3e66e1` |
| `BITW_WM20.cak` | 94,008,179 | FDIR\t\t\x00\x81 | `57542f1de7d1788f3a63561bb803e76cbd1530f7f5b35a3b384700091c084adf` |
| `RedWolf_5_HIAC09.cak` | 75,634,723 | FDIR\t\t\x00\x81 | `4862e705315e49131e2e7145c69b8d7c40755bf6c9fff85d2c45fc751a6279c5` |
| `RedWolf_1_WrestleMania30.cak` | 23,220,852 | FDIR\t\t\x00\x81 | `5c15b5870a0df9cf350c5d9e18ab33313d45dce8c618cb89ea1377d6ee36240c` |
| `LIGHTTUBE.cak` | 1,275 | FDIR\t\t\x00\x81 | `cd75727f851aa9375e9823e1dd9208d0dcf78d87f0168fc95e4cd993fd1df59c` |

Full paths are in `registry.json`.

### What each .cak is (verified from README / profile / pack context — not guessed)

- **fbx_Colosseum_Flat.cak (277,716,278 B)** — The Colosseum by Xeno. README (read in full, §4): a Roman colosseum arena — sand floor, travertine stands, gate tunnels, torches, emperor's box, spear racks, marble statues, own baked lighting. Install: drop the .cak in `WWE 2K26\mods` (keep the exact name), import the .arenaprofile in TRIBUTE, BakeMe-bake in TRIBUTE. Torch fires reuse in-game effects. Deletes older `AMK_Colosseum_Flat.cak` / `Colosseum_Flat.cak` first if present. ArenaShare installs must restore the stock `gamejptclconfig.jsfb` fire-effect list or the game can crash on arena load.
- **RedWolf_5_HIAC09.cak (75,634,723 B)** — Hell in a Cell 2009 by RedWolf, with `RedWolf_5_HIAC09.arenaprofile` (arena id 905, PPV, announcer MIKE ROME). No README in the pack.
- **RedWolf_1_WrestleMania30.cak (23,220,852 B)** — WrestleMania 30 by RedWolf. **No .arenaprofile shipped in this pack** — profile must come from elsewhere before this arena can be imported.
- **LIGHTTUBE.cak (1,275 B)** — WildJumbo2K's Simple Light Tube Deathmatch propset. Tiny because it is only a props hook, not an arena: HOW TO INSTALL says move it to mods, copy the supplied `BakeMe/Environment/...` files (`PropsPositions.jsfb`, `PropsSet_ExtremeRules.jsfb`) into your own BakeMe folder (back up first), then load an Extreme Rules match. The PropsSet file can be renamed to another match type (e.g. `PropsSet_IQuit.jsfb`).
- **Rev_Free_Pack_2026.cak (532,799,912 B)** — Rev's 2K26 Free Pack (RVFREE01 container). Ships with 7 .arenaprofile files (Elimination Chamber 2026, Raw 2026 MSG / NG / RTW, SmackDown 2026 MSG / NG / RTW) plus a `.propmaps` (Rev_0501_Amblance), two tutorial PDFs (image-based, no extractable text: `add_arena_with_tribute_updated`, `add_props_with_tribute`, both 2026-04-28), and two Windows plugin DLLs — `revap_plug_free.asi` and `revap_plug_free.dlp` (PE32+ x86-64 DLLs, Discovery Hook / PWM Hook variants). **DLLs inventoried only, never executed.**
- **TLC2009_SEs.cak (148,970,023 B)** — TLC 2009 SEs, with `TLC 2009_888.arenaprofile` (arena id 888, PPV, LARGE VENUE, MIKE ROME) and `TLC2009.propsprofile` — **45 PROP placements** (prop types 4×16, 5×3, 11×26; prop-set ids 15001×23, 15010×22) with X/Y/Z coordinates, e.g. first `4,-298.235,-592.620,0.000,…,15010`.
- **BITW_WM20.cak (94,008,179 B)** — WrestleMania 20 (BITW, FIXED), with `Wrestlemania_20_BITW.arenaprofile` (arena id 4, WRESTLEMANIA, LARGE VENUE, MIKE ROME), an `Old_WWElogo_Cover.propmaps` in `Arena Props/`, and a 4-line README: install prop from Arena Props, put .cak in mods, install arena profile. Credit `@newdiscord` (as written in the README).
- **WRESTLEMANIA_42_MF.cak (239,209,480 B)** — WrestleMania 42 by Heisenfick/MF (MetLife). 4 .arenaprofile files, ids **990–993** exactly as the pack's README states: 990 Saturday Afternoon, 991 Saturday Night, 992 Sunday Night, 993 Sunday Afternoon. README's only instruction: **new SDB hashes must be created when installing**.

## 3. .arenaprofile registry (16 profiles)

All profiles are single-line comma-separated `ProfileStart,...` records (not JSON). Fields parsed positionally: field 2 = arena id, field 3 = base/template, field 4 = display name (a bare number like `4294957743` is a hash id — the display name resolves in-game), announcer, brand, venue size. Full raw strings are in `registry.json`.

| Arena id | Name | Base/template | Brand | Venue size | Announcer | Profile file |
|---|---|---|---|---|---|---|
| 181 | RAW 2026 RTW | SMALL VENUE | RAW | NORMAL | ALICIA TAYLOR | `RAW_2026_withSign_byRev.arenaprofile` |
| 182 | SMACKDOWN 2026 RTW | NXT | SMACKDOWN | NORMAL | ALICIA TAYLOR | `Smackdown_2026_withSign_byRev.arenaprofile` |
| 183 | ELIMINATION CHAMBER 2026 | DEFAULT | PPV | NORMAL | ALICIA TAYLOR | `ELIMINATION CHAMBER 2026_byRev.arenaprofile` |
| 186 | RAW 2026 NG | SMALL VENUE | RAW | NORMAL | ALICIA TAYLOR | `RAW_2026_NEW_GRAPHICS_byRev&TheImmortal.arenaprofile` |
| 187 | SMACKDOWN 2026 NG | DEFAULT | SMACKDOWN | NORMAL | ALICIA TAYLOR | `SMACKDOWN_2026_NEW GRAPHICS_byRev&TheImmortal.arenaprofile` |
| 188 | RAW 2026 MSG | DEFAULT | RAW | LARGE VENUE | ALICIA TAYLOR | `RAW 2026 MADISON SQUARE GARDEN byRev.arenaprofile` |
| 189 | SMACKDOWN 2026 MSG | DEFAULT | SMACKDOWN | LARGE VENUE | ALICIA TAYLOR | `SMACKDOWN 2026 MADISON SQUARE GARDEN byRev.arenaprofile` |
| 4 | 547290321 | DEFAULT | WRESTLEMANIA | LARGE VENUE | MIKE ROME | `Wrestlemania_20_BITW.arenaprofile` |
| 888 | 4294957761 | DEFAULT | PPV | LARGE VENUE | MIKE ROME | `TLC 2009_888.arenaprofile` |
| 905 | 4294957743 | DEFAULT | PPV | NORMAL | MIKE ROME | `RedWolf_5_HIAC09.arenaprofile` |
| 990 | 4294957769 | GM METLIFE | WRESTLEMANIA | LARGE VENUE | ALICIA TAYLOR | `MF_WRESTLEMANIA_42_SATURDAY_AFTERNOON.arenaprofile` |
| 991 | 4294957771 | GM METLIFE | WRESTLEMANIA | LARGE VENUE | ALICIA TAYLOR | `MF_WRESTLEMANIA_42_SATURDAY_NIGHT.arenaprofile` |
| 992 | 4294957772 | GM METLIFE | WRESTLEMANIA | LARGE VENUE | ALICIA TAYLOR | `MF_WRESTLEMANIA_42_SUNDAY_NIGHT.arenaprofile` |
| 993 | 4294957770 | GM METLIFE | WRESTLEMANIA | LARGE VENUE | ALICIA TAYLOR | `MF_WRESTLEMANIA_42_SUNDAY_AFTERNOON.arenaprofile` |
|  | THE COLOSSEUM | SMALL VENUE | RAW | NORMAL | ALICIA TAYLOR | `THE COLOSSEUM_.arenaprofile` |
|  | THE COLOSSEUM | SMALL VENUE | RAW | NORMAL | ALICIA TAYLOR | `THE COLOSSEUM_USEIFNORMALONEISBROKEN.arenaprofile` |

Notes:
- The two Colosseum profiles are **byte-identical** (both 598 B, same sha256) — the `...USEIFNORMALONEISBROKEN` copy is a spare of the same profile, not a different arena.
- WM42 night profiles (991, 992) are shorter (431/433 B) and reference the matching day profile (990/993) — they are variants, not standalone arenas.
- WM30 has no profile; HIAC09 / TLC2009 / WM20 / WM42 display names are hash ids, so their in-game names come from the SDB, not the profile text.

## 4. Other files in the packs (inventoried, not executed)

- Rev pack: `revap_plug_free.asi`, `revap_plug_free.dlp` (Windows PE32+ DLLs — not run); `Rev_0501_Amblance.propmaps`; 2 tutorial PDFs (image-only, no text layer).
- WM20: `Old_WWElogo_Cover.propmaps`. Light Tube: `PropsPositions.jsfb`, `PropsSet_ExtremeRules.jsfb`. TLC: `TLC2009.propsprofile` (45 props, §2).
- No `.exe`, `.msi` or `.bat` files exist anywhere in the extracted tree.

## 5. Blocked / dead packs (not extracted, per brief)

| Pack | Size on disk | Status | What is needed |
|---|---|---|---|
| `eras-2k26-b4g.zip` | 533,102,592 B | **TRUNCATED RAR5** — `unrar l` (listing only, no extraction attempted) reports `Unexpected end of archive`. The archive's own directory lists 24 `.arenaprofile` files (ERAS 26 V4: Boston Garden 88, Collision in Korea 95, NWA on TBS, Raw 93, WCW Bash at the Beach 95, Halloween Havoc 98/99, MGM, Saturday Night 94/95, Starrcade 93, World War 3, WrestleMania 1–12) plus `ERAS.cak` at **1,971,545,607 B** uncompressed. On disk is ~533 MB vs ~1,588 MB physical — ~1.06 GB short. | Full re-download. Do not try to repair by extraction. |
| `og-elimination-chamber-fixed.zip` | 1,652 B | **DEAD** — file is an HTML Google `Error 404 (Not Found)` page, not an archive. | A new working source/link for the fixed Elimination Chamber pack. |

## 6. What is still blocked and why

1. **.cak contents cannot be listed on Linux.** 7 of 8 .caks are FDIR containers with an obfuscated payload; `7z` cannot open them and `strings` yields only a handful of markers (ArenaFX tag, Havok texture tokens). The Rev .cak is a proprietary `RVFREE01` container, likewise opaque. **Next step: open each .cak in Aurora CAK Foundry on Windows** (or an equivalent CAK tool) and list/extract the internal files — arena geometry, textures, lighting, props. Nothing about the inside of any .cak beyond the FDIR/RVFREE01 headers and the few strings above has been verified; do not treat any assumed internal file list as fact.
2. **WrestleMania 30 has no .arenaprofile** — the arena cannot be imported into TRIBUTE until a profile for `RedWolf_1_WrestleMania30.cak` is found or made.
3. **WM42 needs new SDB hashes on install** (per its README) — a TRIBUTE/SDB step, not something extraction can do.
4. **ERAS 26 V4 (24 profiles + ERAS.cak) is unavailable** until the pack is fully re-downloaded (§5).
5. **Elimination Chamber fixed pack is a dead link** — needs a new source (§5).
6. **Rev pack DLLs (.asi/.dlp) are Windows-only plugins** — they cannot be tested or run on this Linux VM; they are for the Windows game install only.
7. Nothing here has been installed into a game, baked in TRIBUTE/BakeMe, or rendered — that is all downstream Windows/game work.

## 7. Out of scope / provenance notes

- Other zips present in `~/workspace/bannon-mods/` but NOT in this task's pack list were **not** extracted here: EliasPorts, EnzoAndCassPorts, FinnBalorEntrancePort, altbelts-2k26, audiencelab-2k26, boothlab-2k26, def-jam-vendetta-recomp-main, dexter-move-pack, golden-modders-move-weapon-pack, halloween-pumpkin-weapon-prop, icepick-rulz-weapons-pack, irl-bakeme-folder, jumbo-deathmatch-starter-pack-vol1, running-with-scissors-weapons-pack, too-cool-victory.
- A concurrent lane appears to be working in the same source dir (`~/workspace/bannon-mods/extracted/` and `listings/` appeared during this run, covering all packs). This run wrote only to `~/workspace/bannon-cak-extracted/` (plus one misdirected 7z output caused by an unexpanded `~` in the `-o` flag, which was moved to the correct location and the stray directory removed). No files in `bannon-mods/` were modified.
- Tools installed for this run: `unrar` 7.00, `unar`, `libarchive-tools` (via apt).

