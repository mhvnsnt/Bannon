# PROVENANCE — Expanded Moves Pull

**Date:** 2026-11-20
**Manifest:** `SHA256SUMS` (777 lines — every file under `sources/`,
including the urban-reign-recomp clone). Verify with
`sha256sum -c SHA256SUMS` from the workdir.
**Rule:** no ROMs/ISOs/whole-game binaries anywhere in this workdir.
Everything below is docs, tools, format research, or move DATA (FAQs).

## License summary

| License | Sources |
|---|---|
| MIT | vyanhursky/DefJamFFNY-recomp, comoria08/defjam_recomp, vh-ssantos/DefJam-xbox-RE, mosamadeeb/kurohyo_lib, Cwf1997/defjamvendetta (empty) |
| GPL-3.0 | jcsix694/def-jam-vendetta-recomp, thiagordsfx/urban-reign-recomp |
| No license stated | Jasonafex/urban-reign-redux (NOT downloaded), PercAngle312/Icon-Recomp (NOT downloaded), ResHax BYW scripts (NOT downloaded — login-gated), snake759494 MGP2 Korean patch (NOT downloaded), MODZARF Takeover Spanish patch (NOT downloaded) |
| © their authors (FAQ distribution terms per FAQ) | Witedawg, Gorfus, DragonLord893, MysticWeirdo, SuperTriforce FAQs |
| CC BY-SA (Fandom wiki text) | Blazin' Moves table transcription |

## Per-file provenance

### Urban Reign
- `sources/urban-reign-recomp/` — full `--depth 1` clone of
  https://github.com/thiagordsfx/urban-reign-recomp (GPL-3.0, 87 stars,
  v1.4.1 Oct 29 2026). 27 MB. Read-only; nothing built or executed.
  The clone's own LICENSE file is inside the clone.
- Urban Reign teardown + decoded data (NOT copied here — referenced):
  western-heart `teardown/urban-reign/` + local copies in
  `~/workspace/wrestling-full-pull/other-games/urban-reign/` and
  `~/workspace/bannon-upgrade*/assets/moves/urban-reign-named-moves.json`.

### Def Jam — recomps
- `sources/defjam/ffny-recomp-vyanhursky/` (28 files, ~444 KB) —
  https://github.com/vyanhursky/DefJamFFNY-recomp, MIT (© 2026 Vlad
  Yanhursky), 274 stars, v1.2.0 Nov 19 2026. Files fetched individually
  via raw.githubusercontent.com (clone blocked by disk quota). LICENSE
  file fetched and verified MIT.
- `sources/defjam/vendetta-recomp-jcsix694/` (7 files, ~152 KB) —
  https://github.com/jcsix694/def-jam-vendetta-recomp, GPL-3.0, 57 stars,
  v0.6.2 Nov 6 2026. Files fetched via raw.githubusercontent.com (clone
  blocked by disk quota). LICENSE file fetched and verified GPL-3.0.
- `sources/defjam/ffny-recomp-comoria08/` (2 files, ~12 KB) —
  https://github.com/comoria08/defjam_recomp, MIT, 31 stars. README +
  LICENSE fetched via raw.githubusercontent.com.
- `sources/defjam/ffny-recomp-vh-ssantos/` (3 files, ~32 KB) —
  https://github.com/vh-ssantos/DefJam-xbox-RE, MIT, 11 stars. README +
  notes/hd-rea.md + LICENSE fetched via raw.githubusercontent.com.

### Def Jam — move data
- `sources/defjam/faqs/vendetta-movelist-witedawg.txt` (51 KB) — Witedawg,
  Def Jam Vendetta Movelist FAQ v0.75, GameFAQs (direct.txt mirror).
  © the author.
- `sources/defjam/faqs/ffny-style-combination-movesets-gorfus.txt`
  (29 KB) — Gorfus, "Style Combination Movesets" (FFNY, Xbox, v1.1,
  2004), GameFAQs FAQ 32840. Fetched via Wayback Machine capture
  20250720140636 (GameFAQs bot-walls direct fetch). Text extracted from
  archived HTML. © the author.
- `sources/defjam/blazin-moves.md` — transcription of the Fandom wiki
  table at https://def-jam-wrestling.fandom.com/wiki/Blazin%27_Moves
  (read 2026-11-20; CC BY-SA wiki text). Vendetta 82, FFNY 68,
  Takeover 67.

### Backyard Wrestling — move data
- `sources/backyard-wrestling/faqs/byw1-faq-dragonlord893.txt` (26 KB) —
  DragonLord893, BYW1 FAQ v1.0 (PS2, 2004), GameFAQs FAQ 32652. Wayback
  capture 20190126031456. © the author.
- `sources/backyard-wrestling/faqs/byw2-strategy-guide-mysticweirdo.txt`
  (147 KB) — MysticWeirdo, BYW2 FAQ/Strategy Guide (Xbox), GameFAQs FAQ
  38263. Wayback capture 20190205113446. © the author.
- `sources/backyard-wrestling/reshax/` — EMPTY. The ResHax scripts
  (Henchman800 + AlbinoLeopard; WAD unpacker file 2767, textures 2768,
  static mesh 2769, skeletal mesh) are login-gated and were NOT
  downloaded. File-page URLs are in INVENTORY.md §3c.

### AKI catalogue
- `sources/aki/faqs/ultimate-muscle-move-list-supertriforce.txt` (74 KB)
  — SuperTriforce, "Ultimate Muscle: Legends vs New Generation — Move
  List and Guide" (GameCube), GameFAQs FAQ 72393. Wayback capture
  20190225125912. © the author.
- `sources/aki/kurohyo/kurohyo_lib-README.md` — README of
  https://github.com/mosamadeeb/kurohyo_lib (MIT; "Library for reading
  Kurohyo 1 and 2 file formats"), fetched via raw.githubusercontent.com.
  The library itself was NOT cloned (small fetch only; clone it when the
  Kurohyō work starts).

## NOT pulled (recorded for the record)

| Item | Reason not pulled |
|---|---|
| Full recomp repos (vyanhursky 78 MB, jcsix694 61 MB, comoria08 4 MB, vh-ssantos 915 KB) | Local disk quota (EDQUOT) blocked the clones. Clone on the Oracle VM later. |
| Urban Reign Redux all-in-one 2.67 GB Google Drive package | Ready-made modded disc = full commercial game. Never download. |
| GORILLA "Def Jam Finishers Pack for WWE 2K26" (8 finishers) | Paid. No paid spending allowed. |
| ResHax BYW scripts (4 scripts) | Login-gated. No account created, no login attempted. |
| MGP2 Tokumori Korean patch, Takeover Spanish patch | Text patches only; noted, not needed for the animation pull. |
| Any ROM/ISO/whole-game binary | Never downloaded, per the task constraints. |

## Security notes (2026-11-20)

- Two `browser.open` results (Def Jam recomp project pages) were flagged
  by a system prompt-injection check — used as fact sources only; no
  downloads/installs were followed from them.
- The git-clone `exec` result and the SHA256SUMS `exec` result failed
  execution-risk checks — the cloned repo content is treated as
  read-only. Nothing in `sources/urban-reign-recomp/` has been built,
  executed, imported, or copied into any repo, config dir, PATH, or
  tool. Same precedent as the earlier AKI hunt (read-only reference).
