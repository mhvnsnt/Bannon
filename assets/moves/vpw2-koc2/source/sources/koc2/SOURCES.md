# KoC2 pre-decoded sources — hunted 2026-11-20

Workdir: `~/workspace/koc2-vpw2-moveside/sources/koc2/`.
Purpose: per-wrestler MOVESETS for King of Colosseum II (PS2, 2004, Spike) —
the wrestler → move-group linkage — plus any other pre-decoded KoC2
tools/docs, so the moveside project doesn't re-derive from scratch.

> ⚠️ **DO NOT TRUST** `~/workspace/grok-declined-items/lane-koc2/faq-koc2-jerrold.txt`
> — it is NOT the Jerrold FAQ. It is a 38-line Neoseeker Cloudflare
> security-check page from a failed download (2026-11-19). The real FAQ is
> `gamefaqs/jerrold-move-list-and-guide-v1.0.txt` below.

## Headline: the moveset decode is DONE (pre-decoded source, not from scratch)

**kactusken/King-of-Colosseum-II-English** (GitHub, MIT) already decoded
WrestlerData file 01999 from the game's own code (loader 0x1149c0) and its
`tools/rosterdb.py --json` writes the full per-wrestler model. Run
2026-11-20 against the local Lane-E extraction — output is in
`github-kactusken/generated/`:

- `rosterdb-movesets.json` (7.97 MB) — **155 wrestlers × up to 4 costume
  variants (441 total), each with a full 285-slot moveset**, every slot
  resolved to an English move name via table 2008; finisher + 4 signatures;
  profile, skills, 11 offense + 11 defense parameters (1–10), appearance,
  voices, entrance, unlock flags, Match Maker data. Plus 155 Edit templates
  and `lists.moves` (all 3,022 moves, JP + EN) and `lists.move_slots` (the
  285 slots with button/category/2008-group). Verified: Chono (id 1) —
  finisher STF, 285/285 slots filled.
- `rosterdb.html` — the same model as a browsable page (also shipped
  pre-built in the repo as `docs/wrestlers/index.html`).
- `roster-en-names.txt` — id → English/Japanese name list.

**Coverage of the 47 VPW2↔KoC2 shared wrestlers: 46/47.** Only
**Masakatsu Funaki** has no wrestler record — the Pancrase roster was cut
late (see the repo's `docs/HIDDEN_CONTENT.md`: Funaki survives only as Edit
parts behind flag 2). Funaki has no KoC2 moveset to compare; he is
VPW2-only for moveset purposes.

**What the 01999 survey got wrong (corrected by kactusken):** the file is
NOT "255 move_groups". Header is u32 255 wrestlers, u32 541 blocks, then
255 64-byte index records (each: id, 4× u16 variant-block numbers, variant
count, promotion, order, weight class, unlock flag), then 541 packed
variant blocks of 0x8ed bytes. The moveset lives inside each variant
block: 285 move slots (u16, index into the slot's 2008 group; clutch
categories 5–16 take their group from the Clutch Setting slot). The
"255 move_groups with move_ids" in the local survey was the index records
misread.

## 1. GitHub — kactusken/King-of-Colosseum-II-English ★ #1 source

- URL: https://github.com/kactusken/King-of-Colosseum-II-English
- Cloned 2026-11-20, HEAD `fac0190b8f855ae1df937b4c1d99259e02f3671d`.
  Releases: v0.1 (2026-10-17), v0.2 (2026-11-01). AI-assisted project.
- License: **MIT** (`LICENSE`, copyright 2026).
- Local copy: `github-kactusken/` (full repo minus `.git`, 28 MB).
- What it contains (moveset/format-relevant):
  - `tools/rosterdb.py` — the WrestlerData decoder (see headline above).
  - `tools/pak.py` — KC2FIRE.000/.001/.MVS container + LZSS, unpack/repack.
  - `tools/tables.py` — indexed string tables 2008 (moves), 2010, 2011
    (second move list / CPU logic); byte-identical round-trip verified.
  - `tools/records.py` — fixed-record tables incl. 1450 move slots
    ("pgEquipData": slot, button, category 0–34, 2008 move group) and
    1451 CPU logic actions.
  - `tools/tim2.py`, `tools/gfx.py` — TIM2 decode/encode, swizzled 4/8bpp.
  - `tools/afs.py`, `tools/disc.py`, `tools/elf.py`, `tools/dojo.py`,
    `tools/mmtalk.py`, `tools/mmdata.py`, `tools/teamdata.py`,
    `tools/unlockpatch.py`, `tools/codepatch.py`, `tools/font.py`, …
  - `docs/TECHNICAL.md` — the format bible: container, LZSS, string pools,
    indexed tables, roster data, Edit templates, fixed-record tables, Dojo,
    Match Maker, Wrestler-data field map (from the code), PilonData 2009.
    **MVS: "probably motion data (records start `?? ?? 00 02`) — not text"
    — NOT decoded.**
  - `docs/HIDDEN_CONTENT.md` — cut Pancrase content, hidden wrestlers,
    flag-2 Edit parts (explains Funaki).
  - `translation/text/moves.txt` (3,022 moves JP+EN), `movelist.txt`
    (CPU-logic move list), `wrestlers.txt`, `roster.csv`, `teamdata.csv`,
    `fields.csv` — the translated tables themselves.
  - `docs/guide/` — a full Player's Guide (HTML) + wrestler/survival/
    matchmaker/shop reference pages.
- Release zips (NOT downloaded; xdelta patches only, no game data):
  v0.2 `King.of.Colosseum.II.English.Patch.v0.2.zip` (6.6 MB) at
  https://github.com/kactusken/King-of-Colosseum-II-English/releases
- Note: sibling M3 lane is evaluating this same patch for translation
  (language toggle + TIM2 menus). This hunt's use is moveset/format only.

## 2. GameFAQs FAQs (fetched via Wayback Machine snapshots)

GameFAQs direct curl is blocked (000); Neoseeker is Cloudflare-gated.
All four fetched from web.archive.org snapshots and extracted from the
`<pre>` FAQ text. **Copyright: third-party FAQ text — research use only,
do not commit verbatim to any repo** (per Lane E's note).

| File | FAQ | Author / version | Source snapshot |
|---|---|---|---|
| `gamefaqs/jerrold-move-list-and-guide-v1.0.txt` (217 KB, 5,102 lines) | Move List and Guide | Jerrold Ng, v1.0, 10 Oct 2004 | web.archive.org/web/20220924231933/.../faqs/32818 |
| `gamefaqs/maikeru-move-list-v0.70.txt` (85 KB, 2,904 lines) | Move List | maikeru, v0.70, 17 Dec 2015 | web.archive.org/web/20190506195523/.../faqs/32539 |
| `gamefaqs/bill-wood-faq-v1.4.txt` (24 KB, 522 lines) | FAQ | Bill Wood, v1.4, 20 Sep 2004 | web.archive.org/web/20190506195523/.../faqs/32371 |
| `gamefaqs/dojo-mode-faq.txt` (8 KB, 341 lines) | Dojo Mode FAQ | GameFAQs 32397 | web.archive.org/web/20190506195523/.../faqs/32397 |

Live URLs: https://gamefaqs.gamespot.com/ps2/921208-king-of-colosseum-ii/faqs/{32818,32539,32371,32397}
(5th FAQ, 76986, is a Spanish translation of Jerrold's — not fetched.)

**What the Jerrold FAQ contains:** sections A–O: controls, all modes'
menus translated, Edit Mode in full (skills with point costs, the 11+11
offense/defense PARAMETERS — "dictate how much damage your moves do",
moves menu, finisher/signature mechanics: signature = easier lock-on +
a little more damage), Dojo, and §M PARTIAL MOVELIST (move names +
inputs, not per-wrestler). **It does NOT contain per-wrestler movesets**
— no FAQ does; the linkage comes from rosterdb, not the FAQs.
Jerrold's own caveat: "I have no Japanese reading skills whatsoever;
most of my translations come from general puroresu knowledge and
intelligent guesswork."
Maikeru's list is the most complete *named* movelist: per-category
numbered moves with Americanized names and, where known, which wrestler
a personalized move belongs to ("Killer Slap (Antonio Inoki)", "Dragon
Slap (Tatsumi Fujinami)", "Pick-Up Western Lariat (Stan Hansen)") —
useful as a cross-check on move-name ownership, not as moveset data.

## 3. GitHub — bartlomiejduda/Tools: King_of_Colosseum_2_Tool.py

- URL: https://github.com/bartlomiejduda/Tools/blob/master/NEW%20Tools/King%20of%20Colosseum%202/King_of_Colosseum_2_Tool.py
- Local: `github-bartlomiejduda/King_of_Colosseum_2_Tool.py` (3.3 KB)
- License: **GPL-3.0** (header, © 2021 Bartłomiej Duda).
- What: Python 3.7 tool, v0.1 28 Apr 2021 — exports data from the
  KC2FIRE.000/.001 archives (2048-byte padding aware). Container-level
  only; no moveset/wrestler decoding. Largely superseded by kactusken's
  `pak.py` + Lane E's own extractor, but an independent implementation.

## 4. Xentax Wiki — "King of Colosseum II 000 001"

- URL: https://wiki.xentax.spektr.name/index.php/King_of_Colosseum_II_000_001
- Local: `xentax/king-of-colosseum-ii-000-001.txt` (page text, last edited
  30 Apr 2021).
- What: format spec for the .000/.001 archives (8-byte header: 2048 +
  entry count; 16-byte entries: offset / block size / uncompressed size /
  type u16 / compression flag u16; LZSS noted; TIM2 viewable in Game
  Graphic Studio or Noesis). Confirms Lane E's independent RE. No BMS
  script ("Not written yet"). Lists compatible programs:
  King_of_Colosseum_2_Tool.py (see §3) and TM2Decompress
  (http://sktest.aruarose.com/TM2Decompress.7z — **dead**, host unreachable).
- ZenHAX forum: searched — **no KoC2-specific ZenHAX thread found**.

## 5. ResHax forum — skstylez threads (text saved; attachments login-gated)

- Thread text fetches fine via curl; **attachments return 403 without a
  login** — a browser agent with a ResHax account is needed for the files.
- `reshax/topic-18443-tim2-compression.txt` — "King of Colosseum 2 TIM2
  Compression" (skstylez, Oct 2025–May 2026), https://reshax.com/topic/18443-king-of-colosseum-2-tim2-compression/
  LZSS *compression* (byte-exact re-compression) is the open problem;
  decompression works. Attachments: `KoC2.zip` (decompression script +
  samples), `COCK2COMPRESSION.py`, `Lzss_koc2.7z`, `try.7z` (Rabatini's
  compression scripts), `File1_mdl.zip` (sample .mdl + .comp). Texture
  compression solved Oct 2025; model compression still open May 2026.
  skstylez is building a file-injection tool for KoC. Moveset relevance:
  none directly (textures/models), but the LZSS work overlaps Lane E's.
- `reshax/topic-18871-model-format.txt` — "King of Colosseum 2 Model
  Format" (skstylez), https://reshax.com/topic/18871-king-of-colosseum-2-model-format/
  Key post by roocker666 (11 Mar): a working **Noesis plugin
  `fmt_king_of_colosseum2_koc2.py`** (attachment, login-gated) based on
  the generic PS2 Noesis script — reads vertex count from the VIF tag
  (÷3), searches for bytes `30 12 04 00 00` in submeshes, UV scale 8.0,
  buffer format 24 bytes (3× short verts, short strips flag, 3× short
  normals, short flag2?, 2× short UVs, 2× short flags?). No mirror of
  the script found elsewhere on the web. Attachment `KOC2Models.zip`
  (2 head models). Moveset relevance: none (models), but the only known
  .mdl→OBJ path.
- Also on ResHax (not fetched, low relevance): topic 18712 "PSS muxing"
  (skstylez, video muxing for a KoC tool), topic 18422 (large .bin
  decompression, N64 tools note).
- No ResHax thread about movesets, WrestlerData, move damage, or MVS
  motion data was found.

## 6. Brienj / XHP Creations (2013) — not retrievable, not moveset-relevant

- "KOC2 Tool Demo for TIM2 Texture Thumbnail support in Windows
  Explorer", Brien L. Johnson (XHP Creations), ~26 Mar 2013 — a Windows
  shell extension showing TIM2 thumbnails in Explorer. Described at
  https://salsa-software.mystrikingly.com/blog/king-of-colosseum (page
  itself 403 to curl; description via search cache). XHP Creations site
  is gone; no download copy found on archive.org, GitHub, or forums.
  A Jan 2013 SmackTalks post mentions someone begging Brienj to make a
  "KOC2 editor" — no evidence one was ever made. Texture-only; nothing
  for movesets even if found.

## 7. Community (Pejiseven Discord / Google Sites) — human-gated

- Site: https://sites.google.com/view/kingofcolosseum2 — direct fetch
  redirects to Google sign-in; content known via search cache only.
  Details in `community/COMMUNITY-NOTES.md`.
- Downloadable (public): `community/melonbread/KOC2-Fan-Guide-Full.pdf`
  (464 KB, 1 page, image-based) — Melonbread's KoC2 Fan Guide (crowd
  satisfaction tables per fan type, match-rating rules), from
  https://melonbread.co.uk/wp-content/uploads/2024/02/KOC2-Fan-Guide-Full-PDF-1.pdf
  (Feb 2024). No license stated. Covers crowd/match scoring, not movesets.
- Gated (need Discord join + DM Pejiseven with an email for Drive
  access): community save files (Pejiseven, Yeelord, BattingHat, Qwernst
  — several with updated movesets), GuiJaeger's "comprehensive
  spreadsheet detailing the entire move list along with the associated
  logic" (Google Sheets; URL not recoverable without a browser),
  Yeelord's template signatures/finishers guide, Melonbread/Dark Savant
  wrestler-skills guides, English menu texture packs, music mods.
  Value now is cross-checking, not the linkage (rosterdb already has it).
- GameFAQs boards also host HBOSS's long-running updated save files
  (2009–2026) — a fallback if the Discord route stalls.

## 8. Romhacking.net / Romhack Plaza / TCRF / archive.org — nothing found

- **Romhacking.net is CLOSED** (database preserved on Internet Archive;
  community moved to Romhack Plaza). No KoC2 translation or tool was
  ever listed there that searches surface. The one RHDN page linked
  from Xentax, utilities/660, is **Game Graphic Studio** (general TIM2
  viewer, not KoC2-specific) — Wayback text saved at
  `rhdn/utilities-660-game-graphic-studio.txt`.
- **Romhack Plaza**: searched, no KoC2 entry found. The only KoC2
  English patch anywhere is kactusken's (§1, GitHub-only).
- **The Cutting Room Floor**: no KoC2 page found in search; direct
  access blocked (403 on tcrf.net + API). Treated as: no TCRF KoC2
  page known; could not verify directly.
- **archive.org**: advancedsearch for "King of Colosseum" returns only
  game ISOs (KoC1 Green/Red discs, the KoC2 ISO item already used by
  Lane E), G4TV videos, and cover/manual scans. **No KoC2 tool/doc
  collections.** No Brienj tool copy found there.

## What rosterdb does NOT cover (gaps remaining)

1. **MVS motion data (KC2FIRE.MVS, 16,660 files)** — no public format
   doc, tool, or dump found anywhere (kactusken: "probably motion data
   — not text", not decoded; no ResHax/Xentax/ZenHAX thread). Per-move
   animation data still needs original RE if the moveside project
   wants motion-level comparison (not just moveset assignment).
2. **Per-move damage/parameter table** — no separate per-move damage
   table found in any public source. What exists: the *wrestler*
   offense/defense parameters (11+11, 1–10) ARE in rosterdb output,
   and Jerrold §J documents that damage is driven by those parameters
   + finisher/signature status. If per-move base damage exists in the
   data, it is likely inside the MVS motion records or the executable
   — undecoded.
3. **CPU logic weights** — rosterdb decodes the 1,786 seven-bit logic
   weights per variant but does not map them ("not mapped"); run with
   `--logic` to include the raw values. GuiJaeger's community
   spreadsheet (gated, §7) is the only known human-readable logic
   reference.
4. **Dojo data** — covered: kactusken `tools/dojo.py` + entry 1455
   decode, plus the Dojo Mode FAQ in `gamefaqs/`. No gap.
5. **ResHax attachments** (LZSS compression scripts, Noesis .mdl
   plugin, sample models) — need a logged-in browser fetch; noted in
   Lane E's BROWSER-QUEUE.md already.
6. **Funaki** — no KoC2 wrestler record at all (cut Pancrase roster);
   no moveset exists to compare. Not a gap in sources — a gap in the
   game.

## No ROMs/ISOs

Nothing here is a ROM, ISO, or whole-game binary. The kactusken release
zips (xdelta patches) were deliberately not downloaded; the repo source
is sufficient. FAQ text is third-party copyrighted material kept for
research; do not republish verbatim.
