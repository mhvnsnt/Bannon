# God Within Sources — PROVENANCE

**Date:** 2026-11-20 · **Workdir:** `~/workspace/godwithin-sources/`
**Manifest:** `SHA256SUMS` (1,133 files, sha256, paths relative to the workdir).

Evidence labels (repo EVIDENCE-LABEL LAW):
- **FETCH-VERIFIED** — bytes pulled in this run; size + sha256 recorded.
- **SEARCH-VERIFIED** — page text seen, no artifact bytes pulled.
- **UNVERIFIED** — fetch failed; exact error recorded in WORKLOG.md.

A source is RANKABLE as shippable material only with a licence verdict.
"Study only" verdicts are RANKABLE as reference, NOT as code to ship.

---

## MDickie

| Source | Retrieved | Size | Evidence | Licence / terms |
|---|---|---|---|---|
| archive.org `mdickie_sourcecode` — `mdickie_sourcecodes.rar` | 2026-11-20, `sources/mdickie/archives/mdickie_sourcecodes.rar` | 4,746,075 B (matches archive.org metadata exactly) | FETCH-VERIFIED | Author-released Blitz3D source. Collection description: "Collection of all available source codes for Blitz3d games by MDickie (incl. Hard Time & some old wrestling games)". **Study/modding terms** (see below). |
| archive.org `mdickiesourcecodearchives` — `MDickie Source Code Archives.rar` | 2026-11-20, `sources/mdickie/archives/MDickie Source Code Archives.rar` | 4,557,423 B (matches metadata exactly) | FETCH-VERIFIED | Same source, organised by game + README.txt files. Collection description: **"The source code in this archive should be used for modding and study purposes only, unless you want to get in legal trouble, do not fork the game or part of the source code and claim it as your own."** |
| archive.org `hardtime_code` — `hardtime_code.zip` | 2026-11-20, `sources/mdickie/archives/hardtime_code.zip` | 144,326 B (matches metadata exactly) | FETCH-VERIFIED | "Source code of the game 'Hard Time' by MDickie." Same author-released terms. Extracted copy was byte-identical to `extracted/games/hardtime/` and removed as a duplicate; the zip is kept. |
| archive.org `mdickie_202307` — MDickie Preservation Project | NOT downloaded | 1,658,966,624 B total (22 files) | SEARCH-VERIFIED (metadata read via API) | Preservation collection: all PC games, mods, source code, patches, demos. Too big to pull whole; the two small collections above already contain the source. Individual files available on demand (e.g. `MDickie Source Code Mods Models Textures Some Demos And 2 More Games.zip`, 382,779,344 B). |
| mdickie.com `guides/hardtime3_mods.pdf` — MDickie Official Modding Guide (Unity) | 2026-11-20, `sources/mdickie/guides/mdickie-unity-modding-guide.pdf` | 1,064,320 B, 7 pages, PDF 1.4 | FETCH-VERIFIED | © MDickie. Official documentation — reference only. |
| mdickie.com code tutorials (`code_wm2008_promos.htm` etc.) | Read 2026-11-20 via browser | — | SEARCH-VERIFIED | © MDickie. Tutorial prose explaining Promos.bb/Career.bb/Values.bb usage. Not copied into the workdir (the .bb files themselves are the artifact). |

**MDickie licence verdict:** study + modding only. Do not fork the games,
do not claim the code as ours. Bannon's standing method (study from the
source, build original equivalents) is compatible. The `.bb` files are
reference material for the God Within build, not shippable code.

**Extraction note:** the two `.rar` collections are RAR5 with method
`m5:19`, which the distro `7z` (23.01) cannot extract ("Unsupported
Method" — the distro build lacks the non-free RAR codec). Extracted with
the official `unrar` binary from rarlab (rarlinux-x64-7.23.tar.gz,
downloaded to /tmp for this run, not kept). All 28 nested code zips then
extracted cleanly with 7z.

---

## Bethesda

| Source | Retrieved | Size | Evidence | Licence / terms |
|---|---|---|---|---|
| GitHub `TES5Edit/TES5Edit` — xEdit, shallow clone `--depth 1` | 2026-11-20, `sources/bethesda/xedit/` | 581 files, 42 MB | FETCH-VERIFIED | **MPL 2.0** — verified from `LICENSE.txt` in the repo ("Mozilla Public License Version 2.0"). |
| GitHub `matortheeternal/bae` — Bethesda Archive Extractor, shallow clone `--depth 1` | 2026-11-20, `sources/bethesda/bae/` | 244 KB | FETCH-VERIFIED | **No licence declared** (GitHub API: `license: null`). Reference only — do not reuse code until clarified. |
| GitHub `niftools/nifxml` — `nif.xml` (raw, master) | 2026-11-20, `sources/bethesda/niftools/nif.xml` | 565,041 B | FETCH-VERIFIED | **GPL-3.0** (GitHub API). |
| UESP wiki pages (13) via Wayback Machine snapshots 2021–2025 | 2026-11-20, `sources/bethesda/uesp/` (`.wayback.html` + converted `.txt`) | ~370 KB HTML / ~150 KB text | FETCH-VERIFIED (via Wayback) | **Not confirmed from the pulled copy** — the licence footer did not survive the Wayback conversion (grep for "CC BY-SA" in the pulled HTML returned nothing). UESP wiki content is generally CC BY-SA; verify before republication. Reference use only for now. |
| fo4docs.org — BA2 Archives page | 2026-11-20, `sources/bethesda/fo4docs/ba2-archives.html` | 39,148 B | FETCH-VERIFIED | **CC BY-SA 4.0** — verified in the page ("licensed under … CC BY-SA 4.0"). |

**UESP access note:** direct curl to en.uesp.net (API, HTML, mobile domain)
returns "Your request was blocked." (25-byte response) — the sandbox egress
is blocked by UESP's bot protection. All UESP content came via
web.archive.org snapshots. Wayback rate-limited the PACK page twice (bot-block
page, 620 B) before a 2022 snapshot landed on the third attempt with a
60-second pause.

**xEdit note:** xEdit is a Delphi/Windows tool. Pulled as format reference
(`wbDefinitions*.pas`) + archive/NIF code to study. No build attempted on
this Linux box. The clone's `.git` directory is excluded from SHA256SUMS.

---

## Already on disk (referenced, not re-pulled)

| Source | Location | Evidence |
|---|---|---|
| Wrestling Empire decompile (43 C# files) | `mhvnsnt/game-reverse-engineering` `teardown/wrestling-empire/decompiled/Assembly-CSharp/`; local `~/workspace/bannon-verify-and-complete/lanes/w3-mdickie/gre/teardown/wrestling-empire/` | SEARCH-VERIFIED (directory listing read; contents owned by the w3-mdickie lane) |
| Hard Time III / Infinite Lives Unity catalogs | Bannon lane work, `assets/mdickie_extracted/{infinite_lives,hard_time_iii}_catalog.json` (per `MDICKIE_QUEUE.md`) | SEARCH-VERIFIED (doc read) |
| Bannon `tools/bbparse/bbparse.mjs` | Bannon repo `tools/bbparse/` (used read-only; run against the pulled .bb files, output in `notes/bbparse-test/`) | FETCH-VERIFIED (ran in this lane: 4 files, ASTs written) |
| Urban Reign teardown + Def Jam / AKI inventory | `~/workspace/expanded-moves-pull/INVENTORY.md` | SEARCH-VERIFIED |
| GOD_WITHIN_mode.md (build plan) | Bannon repo `docs/GOD_WITHIN_mode.md`; local copy in w3-mdickie workdir | FETCH-VERIFIED (read in full) |

---

## Not pulled (deliberate gaps)

| Item | Why not | What would unblock it |
|---|---|---|
| Skyrim / Oblivion / Morrowind / Fallout game installs | 6–30+ GB each; task said formats/tools/docs only; VM has 2.2G free | A specific named asset need + a download decision (Steam purchase or archive.org) |
| Super City / School Days source | Never released (mobile 2D era) | APK teardown (not started; needs a store download decision) |
| Papyrus scripting reference (CK wiki) | Beyond the format pull; only needed if daemon-core quest scripting goes the Papyrus route | A follow-up pull if the Bannon side asks for it |
| Morrowind/Fallout UESP prose pages | xEdit definitions cover all games in code; Oblivion's page pulled as the bridge | Nothing — covered |
