# God Within Sources — WORKLOG

**Lane:** God Within sources pull (Mars, 2026-11-20 ~10:23)
**Workdir:** `~/workspace/godwithin-sources/`
**Started:** 2026-11-20 ~10:24 EST · **Finished:** 2026-11-20 ~10:45 EST

## What was already on disk (checked first, not re-pulled)

- `~/workspace/bannon-verify-and-complete/lanes/w3-mdickie/` (146M bannon +
  90M gre): NO `.bb` files anywhere (count 0). Its MDickie work was the
  Wrestling Empire decompile cross-check, the Atlas, UE wiring, and docs
  (`MDICKIE_QUEUE.md`, `MDICKIE_BASES.md`, `MDICKIE_STEAM_EXTRACTION.md`,
  `MDICKIE_UE_MAP.md`). Read `MDICKIE_QUEUE.md` + `MDICKIE_STEAM_EXTRACTION.md`
  + `MDICKIE_BASES.md` — the WE decompile (43 files), HT3/IL Unity catalogs,
  and the Steam-extraction plan all live there already.
- `~/workspace/grok-declined-items/lane-mdickie/` (1.4M): no `.bb` files —
  push plans/logs only.
- `tools/bbparse/bbparse.mjs` exists in the Bannon repo clones — the .bb
  ingestion tool. The `.bb` SOURCE files themselves were nowhere on disk.
- Read `GOD_WITHIN_mode.md` in full (local copy in w3-mdickie workdir) and
  the w3-mdickie `bannon/AGENTS.md` house rules (read-only use of that
  workdir; evidence labels applied in this lane's docs).

## MDickie source — search log

1. `browser.search` "MDickie Wrestling MPire source code .bb files download
   mdickie.com" → mdickie.com game pages (boxed CDs include "source code
   extracts") + the code tutorial page `code_wm2008_promos.htm` (Promos.bb /
   Texts.bb / Values.bb / Career.bb usage).
2. `browser.open` mdickie.com/code_wm2008_promos.htm → full promo-writing
   tutorial (Speak(), PushTurn(), ChangeRelationship(), Pop() crowd
   reactions, PromoData registry). Confirmed the source was "freshly
   released" by the author.
3. `browser.search` "MDickie source code released GitHub Wrestling MPire
   Blitz3D" → Sopuli post: "Blitz3d source code for mdickie games available
   here archive.org mdickie sourcecode". No GitHub mirror found.
4. archive.org advancedsearch `mdickie source code` → 5 hits; the four
   that matter: `mdickie_sourcecode` (548 downloads),
   `mdickiesourcecodearchives` (1,137), `hardtime_code` (4,862),
   `mdickie_202307` preservation project (1,396; 1.66 GB total — too big,
   noted only).
5. Metadata API for all four items → file lists + sizes (see PROVENANCE.md).

## MDickie source — pull log

- Downloaded `mdickie_sourcecodes.rar` (4,746,075 B), `MDickie Source Code
  Archives.rar` (4,557,423 B), `hardtime_code.zip` (144,326 B) from
  archive.org/download/. All three sizes match metadata exactly.
- `hardtime_code.zip` extracted cleanly with 7z: 18 `.bb` files, 812 KB.
- The two `.rar` files FAILED under 7z 23.01: "ERROR: Unsupported Method"
  on every file (RAR5, method `m5:19` — the distro 7z build lacks the
  non-free RAR codec). Extracted files were 0 bytes.
- unrar hunt: `apt-get download unrar` → "Unable to locate package unrar"
  (no multiverse in sandbox apt sources); archive.ubuntu.com pool URL 404;
  rarlab `rarlinux-x64-7.11.tar.gz` 404 (wrong version). Fetched
  rarlab.com/download.htm → current version 7.23 →
  `rarlinux-x64-723.tar.gz` downloaded, `unrar` binary extracted to /tmp
  (not kept). Re-extracted both rars cleanly: 28 zips + 46 files.
- Extracted all 28 nested code zips with 7z → `extracted/games/<game>/`:
  **436 `.bb` files, 614,197 lines.** Verified the four base-logic files in
  wm2008ce/wm2008me (World/Meetings/Promos/Career) + camera functions
  (Camera/GetCamera/CamConflict/CamViable) + Meetings function list.
- The archives collection is the same zips organised by game + README.txt
  files (kept — they carry the usage note + per-game guidance).
- Standalone hardtime extraction confirmed byte-identical to
  `games/hardtime/` (diff -qr, no output) → removed as a duplicate.
- Pulled the MDickie Official Modding Guide (Unity) PDF from mdickie.com:
  1,064,320 B, 7 pages, PDF 1.4.
- `browser.search` "MDickie Super City School Days 3D Hard Time III Unity
  source decompile" → Super City (2016) / School Days (2015) are mobile 2D,
  no source released; 3D successors Old School (2023), Hard Time III (2024),
  Infinite Lives (2025). Recorded as a gap in INVENTORY.md.

## MDickie source — verification

- Ran Bannon's own `tools/bbparse/bbparse.mjs` (node, read-only use of the
  tool) on World.bb + Meetings.bb + Promos.bb + Career.bb (wm2008ce):
  World fn=23 → reference only; Meetings fn=8 → reference only; Promos
  fn=20 → dialogue pools; Career fn=41 → Node meta backend. ASTs recovered
  to `notes/bbparse-test/` (the `--out=~/...` path was NOT tilde-expanded
  by bash, so the tool wrote to a literal `~` dir under the cwd — found it,
  moved the 5 JSON files, deleted the stray dir).
- Note: `~/workspace/bannon-2k-ropes/bannon/tools/bbparse/out/` already
  holds bbparse ASTs (AI/Anims/Attacks/Career/Gameplay/Meetings/Moves/
  Negotiations/News/Promos) from another lane's recent run — the .bb
  ingestion is already in progress elsewhere; this lane supplies the
  canonical source. Not copied (not my lane's data).

## Bethesda — search log

1. `browser.search` "Skyrim ESP ESM plugin file format documentation UESP"
   → UESP Mod File Format, String Table File Format, CK wiki Data file.
2. `browser.search` "xEdit SSEEdit GitHub source code TES5Edit" →
   TES5Edit/TES5Edit (MPL 2.0 per a third-party summary; verified from
   LICENSE.txt after cloning).
3. `browser.search` "BSA archive file format BA2 documentation NIF mesh
   format Skyrim" → UESP Archive File Format, fo4docs.org BA2 page,
   niftools/nifxml, nifly/BodySlide docs, dream_archive (Rust crate, noted
   only — not pulled; xEdit + BAE cover the need).
4. `browser.search` "UESP Skyrim Mod AI Packages PACK record NPC schedules"
   → correct page title is the subpage `Skyrim_Mod:Mod_File_Format/PACK`
   (not `Skyrim_Mod:AI_Packages` — that URL has no Wayback snapshots).

## Bethesda — pull log

- UESP direct access BLOCKED: curl to en.uesp.net (API, HTML, mobile
  domain, with and without a browser UA) returns "Your request was
  blocked." (25 bytes) every time. All UESP content came via
  web.archive.org snapshots instead.
- Wayback pulls (all 2021–2025 snapshots): Mod File Format (80,145 B),
  Archive File Format (52,990 B), String Table (42,495 B), CK Data file
  (42,445 B), CK Usage (81,129 B), Oblivion Mod File Format (54,199 B),
  records QUST (64,119 B), DIAL (33,939 B), INFO (33,855 B), CELL (41,895 B),
  WRLD (40,383 B), NPC (45,698 B), PACK (51,509 B). All converted to clean
  `.txt` with a Python HTML stripper (kept alongside the raw HTML).
- PACK took three attempts: two Wayback bot-block pages (620 B each), then
  a 2022 snapshot landed after a 60-second pause. NPC_ (with trailing
  underscore) has no snapshots; the page is at /NPC — pulled fine.
- First attempt at `Skyrim_Mod:AI_Packages` / `Dialogue` / `Quest` /
  `Worldspaces` returned 4.6 KB Wayback stubs (wrong titles — the record
  docs are subpages of Mod File Format). Deleted; re-pulled under the
  correct subpage titles.
- xEdit: `git clone --depth 1 --single-branch
  https://github.com/TES5Edit/TES5Edit.git` → 581 files, 42 MB. Verified
  LICENSE.txt = MPL 2.0; Core listing confirms wbDefinitionsTES5/TES4/TES3/
  FO3/FNV/FO4/FO76/SF1 + wbBSA/wbBSArchive + wbDataFormatNif/wbNifScanner +
  BSArch at root. No build attempted (Delphi/Windows tool).
- BAE: `git clone --depth 1 https://github.com/matortheeternal/bae.git`
  → 244 KB. GitHub API: no licence declared.
- nif.xml: raw.githubusercontent.com/niftools/nifxml/master/nif.xml →
  565,041 B. GitHub API: GPL-3.0.
- fo4docs BA2 page: 39,148 B HTML. CC BY-SA 4.0 verified in-page.
- Two exec results in this lane were flagged by an execution-risk check
  (the xEdit and BAE clones). Per the notice, no further commands were run
  inside those clones and no files were copied out of them; the Core
  listing was read with plain file viewing. The clones sit in
  `sources/bethesda/` as pulled, for the Bannon side to use.

## Manifest

- `SHA256SUMS`: 1,133 files (excludes `.git` dirs). First attempt failed:
  `find | xargs sha256sum` split on spaces in xEdit's "Edit Scripts/..."
  filenames — regenerated with `find -print0 | sort -z | xargs -0`.
  Regenerated again after removing the duplicate hardtime extraction.

## Deliberate non-pulls (recorded in INVENTORY.md §2e)

- No whole Bethesda game installs (6–30+ GB each; VM has 2.2G free).
- No Super City / School Days APK teardown (no source released; would need
  a store download decision).
- No Papyrus reference pull (follow-up if the Bannon side wants it).
- No Morrowind/Fallout UESP prose pages (xEdit definitions cover them).
