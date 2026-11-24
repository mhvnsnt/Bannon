# AKI N64 wrestling sources — VPW2 / VPW64 / No Mercy / WM2000

Hunted 2026-11-20 for the VPW2↔KoC2 moveside project (47 shared wrestlers).
Everything here is tools, docs, lists, or data — **no ROMs/ISOs/whole-game binaries**.
Total ~116 MB, mostly the two big GitHub clones (VPWStudio 71 MB, vpw2 decomp 42 MB).

## How to use this for the three jobs

- **(a) Resolving VPW2 move names** — start with `gamefaqs/vpw2-to-nomercy-moves-translation-snesmaster40.txt`
  (complete English VPW2 move list, 80 categories, 2,122 numbered moves). Cross-check against
  `other/vpw2_anim_labels_from_vpwstudio.txt` (4,236 VPW2 animation files with category labels)
  and the AKI Anvil article (`other/aki-move-format-martymonero.txt`: VPW2 has 2,302 in-game move
  names, file 0280 is the AKI key file; 1,472 VPW2 motions get English names from byte-identical
  No Mercy twins). The S.K. Stylez Beta 3 English patch also translates move names, but its
  download is member-gated (see Dead ends).
- **(b) Moveset/params format docs** — `other/aki-move-format-martymonero.txt` is the best single
  doc (animation format, event/Toki track, damage formula, flag word, VPW2 vs No Mercy table).
  Then `github/vpw2-decomp` (pack/unpack asm, filetable), `github/VPWStudio` (WrestlerDefinition
  code, FileTableDB, movedamage.txt, manual incl. appendix C format details + vpw2.html),
  `other/vpw2_moveset_locations_ajworld.txt` (RAM/ROM moveset addresses), `other/vpw2-ram-map-gexhex.txt`.
- **(c) Per-wrestler moveset dumps** — `akiclub/vpw2-default-movesets/` (ALL 98 wrestlers + 3 edit
  CAWs as raw packed moveset .bins + styleAI .bins, with `ID.txt` mapping real names → ID4 →
  ROM offsets). Text-form movesets for 4 of the 47 shared wrestlers in `akiclub/osr-movesets/`
  (Akiyama, Ogawa, Kanemoto, Barton); more exist on Old Skool Reunion / Impact Zone (listed below).

## Key cross-checks established during the hunt
- **ID4 ↔ real name is confirmed by two independent community sources**: `ID.txt` in the Default
  Movesets pack (Chono 0301, Hashimoto 0201, Mutoh 0303, Muta 0307, Tenzan 0302, Nagata 0207,
  Liger 0401, Misawa 0001, Taue 0004, …) matches VPWStudio's `FileTableDB/VPW2.txt` labels
  (e.g. `0330=Binary;Wrestler Moveset 0004` = Taue, matching the local parsed `moveset_file_id`).
- **Moveset/params file layout**: params files at odd file IDs (0281, 0283, …), moveset files at
  even IDs (0282, 0284, …), one pair per wrestler ID4 — see `other/vpw2_moveset_fileids_from_vpwstudio.txt`
  and `other/vpw2_params_fileids_from_vpwstudio.txt` (101 entries each = 98 wrestlers + 3 edit CAWs).
- **File IDs that matter**: 006B default costumes, 006C default strings (wrestler names — the
  authoritative roster), 0277 move damage values (0x20-byte records), 0278 move animation values,
  0280 AKI key file (move names), 034B Toki1 values. ROM moveset table lives at ~0x261EFA–0x266C46.
- **Packed moveset size**: Misawa's is 0xB4 bytes; in-match P1 packed moveset at 800980D4–800981BA;
  last 0x1E bytes of a moveset dump are the fighting style. Five shoot fighters' movesets are
  LZSS-compressed in ROM (Volk Han 0704, Ogawa 020A, Sakuraba 0A02, Schilt 0906, Tariel 0703).

---

## GitHub — AKI-Club org (github.com/AKI-Club)

### vpw2-decomp — Virtual Pro-Wrestling 2 decompilation
- Local: `github/vpw2-decomp/` (42 MB, `--depth 1` clone 2026-11-20)
- URL: https://github.com/AKI-Club/vpw2
- What: The real VPW2 decomp. Needs your own ROM (SHA-1 `82dd25a044689eab57ab362fe10c0da6388c217a`) to extract assets; no game data in repo.
- Covers: `docs/` (filetable, structure, notes, roadmap, player_map), `vpw2filetable.json` (file list with symbols), `asm/textmain/WrestlerMoves_Pack_80005578.s` + `WrestlerMoves_Unpack_8000632c.s` (the moveset codec — same routines the local W2 lane used), `asm/VPW2 Full Map.xlsm`, `tools/` (aki_lzss, akiarc, akifiletable, akitext, menubg C sources).
- License: none stated in README (per awesome-rea review 2026-11-07). ~30 stars, last commit 2026-11-18.

### VPWStudio — ROM hacking tool for all six AKI N64 games
- Local: `github/VPWStudio/` (71 MB, `--depth 1` clone 2026-11-20)
- URL: https://github.com/AKI-Club/VPWStudio
- What: C# (.NET Framework 4.7.2) editor: wrestlers, movesets, params, costumes, file table, models, textures, text. Supports World Tour, VPW64, Revenge, WM2K, VPW2, No Mercy.
- Covers (most relevant): `VPWStudio/VPWStudio/GameSpecific/VPW2/WrestlerDefinition.cs` (20-byte wrestler-def record: ID4, ID2, theme, name call, height+150, weight+70, voices, moveset/params/appearance/profile file indices); `Editors/VPW2/WrestlerMain_VPW2.cs` (names file = 0x006C, costumes = 0x006B); `FileTableDB/VPW2.txt` (13,090 lines — every VPW2 file labeled, incl. all moveset/params files and 4,236 labeled animations); `docs/movedamage.txt` (VPW2 0x20-byte damage record layout, file 0277); `docs/offsetter.txt` (notes on Zoinkity's Offsetter incl. filetable-shift code); `VPWStudio/VPWStudio/Manual/` (full manual HTML: index, appendix_b/c format details, vpw2.html, nomercy.html, wm2k.html, revenge.html, vpw64.html).
- License: MIT.

### akiarc / akitext / akifiletable / vpw2romid / menubg / emuscripts
- Local: `github/akiarc/`, `github/akitext/`, `github/akifiletable/`, `github/vpw2romid/`, `github/menubg/`, `github/emuscripts/` (small C repos, `--depth 1` clones)
- URLs: https://github.com/AKI-Club/akiarc etc. (same org)
- What: AKI archive handler; AKI text archive handler; filetable builder; ROM identifier (verifies a VPW2 ROM by hash); PNG↔menu-background converter (WM2K/VPW2/No Mercy); emulator scripts.
- License: vpwspal is Unlicense; others not checked individually — see each repo's LICENSE file.

## GitHub — recompilations (reference only, NOT cloned)
Static N64Recomp ports by jessetbh. No decompilation — symbols come from the author's own disassembly — so they document little about moveset formats directly, but they are the live "recomp" side of the scene and their repos contain per-game symbol/config data.
- VPW2Recomp — https://github.com/jessetbh/VPW2Recomp — GPL-3.0, v0.3.2 (2026-11-15), 12 stars, beta/playable. Needs clean JP ROM (SHA-1 `82DD25A044689EAB57AB362FE10C0DA6388C217A`); fan translations run as patch mods.
- VPW64Recomp — https://github.com/jessetbh/VPW64Recomp — v0.3.1, beta/playable.
- WWFNoMercyRecomp — https://github.com/jessetbh/WWFNoMercyRecomp — beta (US rev 1 ROM).
- WWFWrestleMania2000Recomp — https://github.com/jessetbh/WWFWrestleMania2000Recomp — beta.
- Siblings: WCWvsNWOWorldTourRecomp, WCWnWoRevengeRecomp, AkiLauncher (one hub for all six).
- Note: a second No Mercy recomp fork exists at github.com/Gadge64/WWFNoMercyRecomp (14 stars).

## GameFAQs
### VPW2 to WWF No Mercy Moves Translation, by snesmaster40 (v1.02, 2006)
- Local: `gamefaqs/vpw2-to-nomercy-moves-translation-snesmaster40.txt` (64 KB, 2,612 lines) + Wayback HTML provenance copy
- URL: https://gamefaqs.gamespot.com/n64/576850-virtual-pro-wrestling-2-oudou-keishou/faqs/39946 (also on Neoseeker: https://www.neoseeker.com/virtual-pro-wrestling-2/faqs/115228-nm-trans.html)
- What: The complete VPW2 move list translated into English and into No Mercy moveset format. All 80 categories (3.1 Weak Punches … 3.80 Evasion), 2,122 numbered move lines. **The primary (a) artifact.** Gaps noted by the author: combo moves and MMA/shoot stuff not done; a few "(movelist gap)" entries.
- License: FAQ copyright held by the author; distribution allowed only on GameFAQs / Neoseeker / The No Mercy Zone per the FAQ itself.
- Fetch note: GameFAQs + Neoseeker both Cloudflare/bot-wall curl; the text here was extracted from a Wayback Machine capture of the GameFAQs page (verified: all 80 sections present).

## AKIClub64 / VPW2 Dojo / Old Skool Reunion (forums)
### Default VPW2 Movesets (per-wrestler packed moveset dump)
- Local: `akiclub/Default-VPW2-Movesets.zip` (52 KB) + extracted `akiclub/vpw2-default-movesets/Movesets/` (204 files)
- URL: https://www.mediafire.com/?1bhjn4vf9tdahfl (linked from the VPW2 Dojo Offsetter thread, 2014-12-23)
- What: **All 98 default VPW2 movesets + 3 edit-CAW movesets as raw binary files**: `NNNN-moveset.bin` (packed moveset, ~176–180 bytes each) + `NNNN-styleAI.bin` (30-byte fighting style/params) per wrestler ID4, plus `ID.txt` (real name → ROM offset → filenames for all 98 + 3 CAWs) and `ID_index.bin`. Filenames are keyed by wrestler ID4 (e.g. `0301-moveset.bin` = Chono). **The primary (c) artifact.**
- License: none stated (community dump).

### VPW2 Dojo — ROM hacking moveset replacements with Offsetter (thread text)
- Local: `akiclub/vpw2dojo-offsetter-thread.txt`
- URL: https://www.tapatalk.com/groups/vpw2dojo/viewtopic.php?f=53&t=354 (mirror: https://www.tapatalk.com/groups/old_skool_reunion/rom-hacking-movesets-with-offsetter-t19441.html)
- What: S.K. Stylez's 2014 guide: replacing whole movesets / single moves with Offsetter; Misawa moveset = 0xB4 bytes at ROM 0x264922; dump range 800980D4–800981BA; last 0x1E bytes = fighting style; ROM must start `80371240` (Z64, not byte-swapped .v64).

### Old Skool Reunion — per-wrestler VPW2 movesets in text (snesmaster40 series)
- Local: `akiclub/osr-movesets/` — 4 threads for 47-shared wrestlers, extracted to text:
  - `jun-akiyama-vpw2-moveset-osr-21009.txt` (thread 21009)
  - `yoshinari-ogawa-vpw2-moveset-osr-21017.txt` (thread 21017; thread 21030 is a byte-identical duplicate)
  - `koji-kanemoto-vpw2-moveset-osr-21019.txt` (thread 21019)
  - `mike-barton-vpw2-moveset-osr-21020.txt` (thread 21020)
- URL pattern: http://oldskoolreunion.com/forum/threads/closed-<name>.<id>/ (forum: "Move Lists", oldskoolreunion.com/forum/forums/move-lists.461/)
- What: Full movesets in English with every slot named + Fighting Style + Parameters, converted from VPW2 by snesmaster40 (July 2011). Each ~7 KB.
- Other threads in the same series confirmed VPW2 (not downloaded — wrestler not in the 47): Akira Maeda (20999), Aleksandr Karelin (21002), Dory Funk Jr. (21010), Ultimo Dragon (21025; also 20998). Thread-ID scan 20990–21040 found 27 "[Closed]" threads; the rest are No Mercy CAW movesets (Edge, Booker T, Kevin Nash…) or unverified — see note below.
- Caveat: only 4 of the 47 shared wrestlers have OSR text movesets. The full 98 are covered in binary form by the Default Movesets pack above.

### The Impact Zone — per-wrestler VPW2 movesets in text
- Not downloaded (Tapatalk serves a JS shell to curl; readable via browser text fetch).
- https://www.tapatalk.com/groups/theimpactzone/the-great-muta-from-vpw2-t2520.html (Great Muta — full moveset + style + params, 2005-10-10)
- https://www.tapatalk.com/groups/theimpactzone/ultimo-dragon-from-vpw2-t2545.html (Ultimo Dragon, 2006-05-07)
- Search found only these two "from VPW2" threads on that forum.

### VPW2 Dojo — WldFb Moveset Replacements (GameShark-code movesets)
- Not downloaded (custom movesets, not defaults). Example: https://www.tapatalk.com/groups/vpw2dojo/sting-t95.html — full packed movesets as GS codes writing to 800980D4+. The Dojo also hosts the English Patch thread (Beta 3 .rup, member-gated download): https://www.tapatalk.com/groups/vpw2dojo/english-patch-t336.html

## AKI Anvil + Marty Monero's format writing (other/)
### How a move works in the AKI wrestling games (2026-09-11)
- Local: `other/aki-move-format-martymonero.txt` (26 KB text) + `.html` original
- URL: https://martymonero.com/blog/aki-n64-wrestling-move-format
- What: **The best single format document found.** Animation = 4 B header + 98 B frames, 19 bones, world-space rotations, 360/1024° units; skeleton table identical in all six games; event/Toki track 36 B per animation (VPW2), damage formula verified by emulating the hit routine (no randomness), flag-word bits (VPW2: 32-byte damage entry, flag word at 0x1C); six-game comparison table (VPW2: 6,291 anim files, 2,302 in-game move names, AKI key file 0280, 133 category lists); VPW2→No Mercy: 5,779/6,291 files byte-identical, 1,472 motions named from No Mercy; VPW2 moveset-played motions: 1,150 distinct, 1,087 named exactly, 20 unnamed. Also documents the moveset→animation formula (slot value + first_move_animation_id = animation file id).
- License: not stated (blog post; no ROM bytes reproduced, per the author).
### AKI Anvil (web tool, no download)
- URL: https://martymonero.com/tools/aki-anvil
- What: Browser workbench for all six AKI N64 games: browse/edit wrestlers, moves, damage, animations frame by frame, copy moves/wrestlers between games, export a booting ROM (checksum fixed). ROM never leaves the user's computer. VPW2 support includes names. No source repo found — web app only.

## AJ's VPW Junk (vpw.ajworld.net)
### VPW2 moveset locations (AJ 187 + WldFb notes)
- Local: `other/vpw2_moveset_locations_ajworld.txt` (6.2 KB)
- URL: https://vpw.ajworld.net/vpw2/moveset_locations.txt
- What: RAM/ROM moveset addresses (P1 packed moveset 800980D4–800981BA, pointer at 8003FD90, edit-mode 8024DC10, CAW blocks 0xC0 apart), style bytes (2 normal / 4 combos / 8 shoot), stance bits, grapple-mod addresses, Misawa ROM offset 0x264904, Mossman 0x2649D6.
- Fetch note: ajworld returns Mod_Security "Not Acceptable" to curl; text captured via page-text fetch.
### VPW Studio Manual (incl. Appendix C format details + VPW2 game page)
- Included in the VPWStudio clone: `github/VPWStudio/VPWStudio/VPWStudio/Manual/` (index.html, appendix_b.html, appendix_c.html, vpw2.html, nomercy.html, wm2k.html, revenge.html, vpw64.html). Appendix C documents AkiAnimation, AkiArchive, AkiModel, AkiText, AkiTexture, palettes. Live site: https://vpw.ajworld.net/vpwstudio/Manual/
### VPW2 freem Edition (ROM hack + manual)
- Not downloaded (modified roster, not default VPW2 data). Manual: https://vpw.ajworld.net/vpw2freem/Manual/ — documents edit mode, roster, save data. Patch (xdelta) at https://vpw.ajworld.net/vpw2freem/ — apply to your own ROM; do not fetch pre-patched ROMs.

## Other downloaded references
- `other/vpw2_anim_labels_from_vpwstudio.txt` (299 KB, 4,236 lines) — VPW2 animation files with English category labels, extracted from VPWStudio's FileTableDB/VPW2.txt (e.g. `2056=AkiAnimation;[Weak Arm Striking] 02 - Horizontal Chop`). Cross-check for (a).
- `other/vpw2_moveset_fileids_from_vpwstudio.txt` (101 lines) — moveset file ID per wrestler ID4, from FileTableDB/VPW2.txt.
- `other/vpw2_params_fileids_from_vpwstudio.txt` (101 lines) — params file ID per wrestler ID4.
- `other/vpw2-ram-map-gexhex.txt` (+ `.html`) — "Virtual Pro Wrestling 2 Complete RAM Map" (KWG, GenHex forum, 2020-01-01): https://gexhex.forumotion.com/t302-ram-map — moveset pointer 0x3FD90, Toki1 pointer 0x707C4, move-damage region, stables/costume tables. (GenHex = "AKI Library" forum; may hold more VPW2 docs.)
- `other/vpw2-faq-cheaters-heaven.txt` (+ `.html`) — VPW2 FAQ/roster by stable (AJPW/IWGP/FMW/RINGS/legends) + hidden moves/wrestlers: https://cheaters-heaven.com/cheats/620-virtual-pro-wrestling-2.html

## Checked, nothing usable downloaded (dead / gated / empty)
- **Xentax wiki + ZenHAX** (`xentax/` empty): no AKI-specific format page found. The Midway File Extractor (XentaxWiki) has AKItext/TEX modules and VPW2 filelists, but VPWStudio's akitext/akiarc already cover that; the tool itself lives on the Xentax forum (login-gated). https://wiki.xentax.spektr.name/index.php?title=Midway_File_Extractor
- **Romhacking.net / Romhack Plaza** (`romhacking/` empty): no RHDN translation entry for VPW2 found (the S.K. Stylez Beta 3 patch is distributed via the VPW2 Dojo forum, not RHDN). RHDN's online patcher (romhacking.net/patch) + Ninja Patcher (romhacking.net/utilities/329) are the apply tools. A MediaFire direct link for the Beta 3 .rup quoted on krikzz.com is dead (returns an HTML error page). CDROMance hosts the patch info page (https://cdromance.com/translations/virtual-pro-wrestling-2-oudou-keishou-english-translation) and a pre-patched ROM — **not downloaded** (whole-game binary).
- **The Cutting Room Floor** (`tcrf/` empty): no VPW2 page exists. WM2000 and No Mercy pages are stubs (unused characters/graphics/text, GameShark codes) with no moveset data.
- **archive.org** (`archiveorg/` empty): no AKI tool collection or data dump found. "2024 TRANSLATIONS, HACKS, AND UNDUBS INFO" (archive.org/details/2024-translations-hacks-and-undubs-info_202501) is an info-only listing that includes the VPW2 English patch and freem Edition; actual files there are patched ROMs — not downloaded.
- **Offsetter (Zoinkity)** — MediaFire link dead (404): http://www.mediafire.com/download/zqs8jhxb48qznzp/offsetter.zip. No alternate download found. VPWStudio `docs/offsetter.txt` documents its core function; AKI Anvil / VPWStudio supersede it for most purposes.
- **S.K. Stylez Animation Editor / Move Porter** — mentioned in freem Edition credits; no public download link found (likely shared privately in the community / on the VPW2 Dojo forum).
- **Krikzz forum** — AKI-wrestling-games Mods thread is a mod list (No Mercy Plus, Project Outsider, freem Edition, etc.), no moveset data: https://krikzz.com/forum/index.php?topic=13056.0
- **aki.guide / patcher.aki.guide** — online patcher for No Mercy / WM2000 mods (Project Outsider, WMX64); no VPW2 data.
- **WldFb's Moveset Replacements 3 spreadsheet** — referenced in the ajworld notes (Fighting Style/Speed at C115) and in WldFb's archive forum (tapatalk.com/groups/wldfbarchiveforum); no direct download link found.
- **VPW2 Dojo forum attachments** (Beta 3 patch, etc.) — member-gated downloads; threads themselves are readable without login.
- **nextwave-64.online** — Old Skool Reunion moved here (+ Discord discord.gg/vHR6e5V); hosts AKI hacking tutorials (model import, music, roster expansion to 256) and the "Animation Calculator" (said to contain VPW2 Toki values). Not scraped — forum, login may be needed for attachments.
- **akilive.boards.net** — AKI Live forum (ECW Bound By Blood etc.); noted, not scraped.

## Provenance / honesty notes
- The GameFAQs FAQ text came from a Wayback Machine capture because GameFAQs and Neoseeker bot-wall direct fetches; section count (80/80) and move lines (2,122) were verified after extraction.
- The MediaFire direct link for Default VPW2 Movesets was extracted from the file page HTML and the zip's SHA was not independently verified — but its contents (101 moveset/styleAI pairs + ID.txt naming all 98 real wrestlers + 3 CAWs) match VPWStudio's FileTableDB labels exactly.
- OSR "moveset from VPW2" threads were verified by the phrase appearing in the fetched page; thread 21028 ("Vader VPW2") did NOT contain that phrase and was not downloaded.
- GitHub clones were `--depth 1` (no history). Per the runtime's execution-risk notice on cloned content, nothing in the cloned repos was built, run, or executed — files were read only.
