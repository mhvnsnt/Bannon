# AUDIT — King of Colosseum 2 (Bannon PR #104 + western-heart `muse/koc2`)

**Auditor:** read-only audit agent, verify-and-complete program.
**Date:** 2026-11-19 (~15:00–15:15 EST). **Method:** live GitHub API reads
(PR, commits, file contents from `main` / `muse/koc2`), independent
re-execution of the pushed LZSS decoder against raw archive bytes,
magic-scan counts and sha256 spot-checks against the lane workdir.
No commits, no pushes, no repo modifications. No UE compilation.

**Verdict in one line:** the KoC2 lane's claims hold up unusually well —
the extraction is real, the LZSS crack was independently reproduced,
and every counted claim I could check matched exactly. The real gaps
are the ones the lane itself documented: the file-02010 wrestler-record
layout (per-wrestler movesets/stats/COM Logic), `.mdl` geometry, MVS
motion layout, TIM2 colours, and the ~2.7 GiB of binaries with no repo
home. The Bannon side is specs + schemas + roster/text data — no UE
wiring and no per-wrestler movesets anywhere yet.

---

## 1. Bannon PR #104 — VERIFIED (with one count correction)

- **PR #104** "Land Muse: owner-koc2 (King of Colosseum 2 grappling +
  crowd specs) into main" — **state closed, merged 2026-11-19 16:16:10Z**,
  merge commit `c7629bfc74235c7f0b3b936e01aa99c5d7387589`.
- **File count: 8, not 7.** The lane commit `38635405` ("Lane E: wire
  King of Colosseum 2 systems into Bannon") has exactly the 7 claimed
  files; the PR merged via branch `merge/muse-owner-koc2` (`a4c88503`)
  and added an 8th file, the coordinator's merge-evidence log
  `docs/evidence/muse-merge-20261119/muse-owner-koc2.txt` (63 lines,
  2,091 B — native ctest 13/13 passed, headless Chrome boot smoke).
  2,834 additions, 0 deletions.
- **Bannon main head confirmed live: `e3f2d4b098`** (Merge PR #109).
  All 7 lane files fetched from `main` and read in full (see §2).

## 2. Bannon side — the 7 lane files (all fetched live from `main`)

| File | Size | Lines | What it actually is |
|---|---|---|---|
| `docs/koc2/KOC2-GRAPPLING-WIRING-SPEC.md` | 13,616 B | 246 | Real, substantive spec: clutch (12 types × 7 moves), escalation gate, fatigue/breathing/reversals, Powerballs, 34-category move families, shoot mounts, skills/params/styles, COM Logic AI-as-data. §9 checklist honestly marks 5 open items (timing windows, move table, per-wrestler movesets, per-wrestler stats, COM Logic values, tuning) — all in the undecoded file-02010 record region. |
| `docs/koc2/KOC2-CROWD-WIRING-SPEC.md` | 9,973 B | 173 | Real spec: Audience Ranking, 7 scoring factors with Bannon signals, live-heat bridge to Lane C P8, Powerball regain as crowd mechanic, Match Maker, shared `crowd_state` accumulator set. §7: formula partially found (threshold tables), weights explicitly provisional. |
| `docs/koc2/README.md` | 4,280 B | 73 | Real index + extraction status + references (CAGEMATCH, FAQ, GameSpot, ResHax, modding FAQ). Open items listed, not claimed. |
| `assets/moves/koc2-moveset-slots.json` | 9,439 B | 497 | **Schema only, not movesets.** 34 categories; slot counts summed independently = **271** ✓ (incl. 12 clutch selectors + 28 shoot-mount slots). Slot labels are button/position names (e.g. `R1+SQ`, `DIR+CI`); no actual move is assigned to any slot for any wrestler. Source: Jerrold Ng FAQ structure, summarized. |
| `assets/moves/koc2-systems.json` | 5,518 B | 1 (single-line) | Research-derived system lists, all counts verified: **26 wrestle styles** ✓, **40 counter styles** ✓, **20 COM Logic table names** ✓ (names only — no percentages/values), **19 titles** ✓ (AJPW 4, NJPW 6, NOAH 4, WJ 2, ZERO-1 3), 7 modes, 11 offense + 11 defense params, 9 skill-grade keys, 4 shoot mounts, Powerball rules + 4 regain conditions, 7 audience-ranking factors, 6 federations. FAQ-sourced, not extracted values. |
| `assets/moves/koc2-roster.json` | 24,723 B | 1,581 | **Real roster from game data** (KC2FIRE.000 file 02010, string category 0). `total_entries` 429, `distinct_wrestlers` 363, `wrestlers_with_versions` 52 — **all verified by counting the array (363 entries)**. 361 names readable Japanese (e.g. 藤波 辰爾, カズ・ハヤシ, 小橋 健太); **2 names hex-escaped** (`<0x837d…8756>` / `…8757`) because the lane's strict-Shift-JIS decoder choked on the Roman-numeral bytes — they decode under cp932 as **マスク・ド・パンサーⅢ and Ⅳ** (Masked Panther III/IV), so no names are actually lost, just mis-encoded. **Names + version suffixes ONLY — no stats, no movesets, no styles, no COM Logic per wrestler.** |
| `assets/moves/koc2-text-data.json` | 3,237 B | 197 | Real counts/summaries only (full data is in western-heart): string table 25 categories / 4,021 strings (category counts sum to 4,021 ✓), music 483 slots / 240 titles (see footnote †), commentary 8,983 lines + 20 ADX refs, threshold tables (8 files, 44 blocks), grade grids (16 × 5×5). |

† **Music count footnote:** `koc2-music.json` has 483 slots of which 243
are empty strings and 1 is `なし` ("none") — so **239 real theme titles**,
240 non-empty strings. The "240 titles" claim counts the `なし` entry.
Immaterial, but the precise figure is 239.

**Marker grep** over all fetched Bannon + western-heart files:
zero TODO / STUB / FIXME hits. The single "placeholder" hit is a
disclosure sentence in the grappling spec §9 ("placeholder ranges
clearly marked as such — never presented as extracted values").

## 3. western-heart `muse/koc2` — VERIFIED (306 files, unmerged)

- **Branch head confirmed live: `2dc2f31403`** ("Lane E: KoC2 teardown —
  sha256 manifest (3/3)"). 3 commits, **306 unique files** ✓:
  - `3d5fa7fd` — TEARDOWN, research, tools, parsed data, ACW scripts:
    **300 files**, 101,222 additions.
  - `bc2230be` — indexes: **5 files**, 49,219 additions.
  - `2dc2f314` — FILES-SHA256.txt: **1 file**, 49,214 additions.
- **Breakdown:** `teardown/king-of-colosseum-2/` = TEARDOWN.md (271
  lines, 16,688 B) + `research/KOC2-RESEARCH.md` (320 lines, 19,002 B,
  11 sections incl. clutch, Powerball, crowd, roster, Edit mode, COM
  Logic, modes, community modding state) + `tools/` (8 `.py` files) +
  `data/` (6 JSONs + 284 ACW `.txt`) + `indexes/` (5 CSVs) +
  `FILES-SHA256.txt` (49,214 lines, 4,448,649 B ✓).
- **NOT merged into western-heart main. No PR exists** for `muse/koc2`
  (API: 0 PRs). Compare `main...2dc2f314`: status **diverged, 3 ahead,
  9 behind** (WH main head `12bac0a031`, PR #1767). The KoC2 teardown
  lives on the branch only.
- The full-repo tree API call returns `truncated: true` (60,365 entries);
  the 306-file count was verified via the per-commit file lists instead.

### 3a. LZSS crack — INDEPENDENTLY REPRODUCED (strongest check in this audit)

`tools/koc2_lzss.py` (132 lines, 5,326 B) is present and real: flag-byte
LSB-first, bit 1 = literal, bit 0 = match, offset = 1-based absolute
into a 4096 ring, length = (b2>>4)+2, zero-extension past truncated
(0,0) runs. I imported the **pushed** decoder and re-decoded stored
blobs straight from the raw archives in the workdir (`extract/iso/DATA/
KC2FIRE.001` / `.000`, offsets from the pushed index CSVs):

- **15/15 re-decodes matched** both the extracted file on disk and the
  sha256 in the pushed `FILES-SHA256.txt` — including the three claimed
  known-plaintext files (`.001` 15972/15973/15975, all TIM2, magic
  confirmed) plus 12 random compressed files from both archives.
- Compressed-file count from the pushed indexes: `.000` 4,167 +
  `.001` 16,015 = **20,182 exactly** ✓ (MVS + MODULES are 0 compressed).
- The 1,492 truncated-(0,0)-match files are not individually
  re-verified, but the zero-extension code path is in the pushed tool
  and every sampled decode landed exactly on catalogued size.

### 3b. Parsed data — all counts verified

| File (in `data/`) | Size | Verified content |
|---|---|---|
| `koc2-commentary.json` | 761,321 B | `line_count` 8,983; **lines array length 8,983** ✓, real Japanese lines with situation codes (`a1` パンチを打ち込んでまいります … `os175` …), 8,469 unique codes, 20 ADX header refs. |
| `koc2-strings.json` | 131,688 B | 25 categories, `total_strings` 4,021, category counts sum to 4,021 ✓. Cat 0 = 429 wrestler names; cat 15 = second 429-name list (not identical to cat 0). Minor: `strings_found` field reads 4,023 vs 4,021 total, and TEARDOWN §5 says "4,020 SJIS strings" — off-by-one/two inconsistencies, immaterial. |
| `koc2-music.json` | 9,762 B | 483 slots; 239 real titles + 1 `なし` (see † above). Samples: `ＤＲＡＧＯＮ ＳＵＰＬＥＸ`, `ｎＷｏクラッシュ`, `ＭＩＳＳＯＮＢＬＯＷ`. |
| `afs-ids.json` | 667,275 B | `count` 9,003; **entries length 9,003** ✓, ids sequential 0–9002 ✓, first `K06_ADX (0) k06.adx`, last `KACHINUKIOP_SFD (9002) KachinukiOP.sfd`. |
| `threshold-tables.json` | 12,255 B | 8 files, blocks 6+6+5+5+5+4+4+9 = **44 blocks** ✓, 8 rows each (scores 90→50), scales incl. 60,000. Venue-scale reading marked as interpretation. |
| `grade-grids.json` | 5,542 B | 2 files × 8 grids = **16 grids** ✓ of 5×5 letter grades (D/C/B/BC/CD/BCD); purpose unidentified, honestly stated. |
| `data/acw/` (284 `.txt`) | — | Sampled 2: `file02031.txt` is the full 9,003-line AFS C header verbatim; `file02266.txt` is an 8-line ACW camera script (`MaxFrame`, `_iAugment`, `ACWDATA` keyframes). 273 camera scripts + 11 text tables per TEARDOWN. |

### 3c. Indexes + manifest — exact

| File | Lines | Verified |
|---|---|---|
| `indexes/kc2fire000.csv` | 7,520 | 7,519 rows + header ✓ (cols: id, offset, stored/decomp size, flags, compressed, abs_offset) |
| `indexes/kc2fire001.csv` | 16,018 | 16,017 rows + header ✓ |
| `indexes/kc2fireafs.csv` | 9,004 | 9,003 rows + header ✓ (id, offset, size, name, disk_name) |
| `indexes/kc2firemvs.csv` | 16,661 | 16,660 rows + header ✓ |
| `indexes/modules.csv` | 16 | 15 rows + header ✓ |
| `FILES-SHA256.txt` | 49,214 | ✓; **random 25/25 sampled hashes match the files on disk** in the workdir |

**AFS dedup fix verified:** the pushed AFS index shows `on0232.adx`
×158 and `oc0234.adx` ×156 (exactly as the worklog claimed), 8,658
unique names but **9,003 unique `disk_name`s** — the dedup bug fix is
real and in the data.

### 3d. Tools — all 8 present, real code (read, not just listed)

`koc2_lzss.py` (132 lines, verified by execution — §3a),
`kc2_extract.py` (110), `kc2_afs.py` (114, mmap-based),
`kc2fire_inspect.py` (77), `koc2_strings.py` (115),
`koc2_text.py` (112), `koc2_tables.py` (132 — note: same line/byte
count as `koc2_lzss.py` by coincidence; diffed, they are different
files), `tim2_decode.py` (186, handles the 0x80 header + mode-from-size
quirks). `koc2_strings.py` docstring confirms the file-02010 record
region (0xD8–0x1F778) is "only partially mapped". No `__pycache__`
in the pushed tree.

### 3e. TEARDOWN.md — thorough and honest

271 lines: provenance table with hashes, ISO layout (12 files, sizes
match the workdir), Spike container format, LZSS format + crack story,
format table, per-format findings, pull inventory, Bannon wiring list,
tools table, **§9 open items** (TIM2 colours, `.mdl` geometry, MVS
layout, file-02010 records, threshold/grade purpose, ResHax/Discord
gated items), evidence labels. The open items match what this audit
found missing — the lane did not overclaim.

## 4. Workdir cross-checks (lane workdir `~/workspace/grok-declined-items/lane-koc2/`)

- **49,214 extracted files on disk** ✓ (per-archive manifests sum to
  49,214; per-dir counts match: `kc2fire000/` 7,519 + index.csv,
  `kc2fire001/` 16,017, `kc2fireafs/` 9,003, `kc2firemvs/` 16,660,
  `modules/` 15).
- **Magic-scan counts exact:** TIM2 = 4,641 in `.001` + 3,282 in `.000`
  ✓; IECS = 759 in `.000` ✓ ("~759+"); 128-byte template records =
  2,145 in `.001` ✓.
- **`.mdl` section structure spot-checked:** `.001` file 0 (56,576 B)
  tiles into **18 sections** with types [0,0,0,0,1,2,1×12,4] and three
  identity quaternions at +16 — exactly as TEARDOWN §5 describes
  (tile ends 16 bytes short of EOF; trailing 16 bytes unaccounted).
  The "~6,413 models" figure is the lane's classification count; no
  classifier tool is in the repo, so I could not reproduce the full
  count — plausible (16,017 − 4,641 TIM2 − 2,145 templates = 9,231
  remaining files, of which ~6,413 are models + misc data), but
  **unverified by me**.
- **Stage dirs match pushed content:** `stage-wh/` TEARDOWN.md and
  `koc2_lzss.py` byte-identical to the pushed versions;
  `stage-bannon/` README identical to `main`. (The `data/` diff showed
  only ACW files I hadn't fetched — not a real difference.)
- ISO layout in `extract/iso/` matches TEARDOWN §2 (SLPM_656.02
  3,048,408 B, KC2FIRE.AFS 1,874,507,776 B, .000/.001/.MVS sizes exact,
  HELLO.FOR/GOOD.BYE 1 GB each, LAST.DAY 34,603,008 B).

## 5. What is only a spec / stub / placeholder

- **Both Bannon specs** are design documents from FAQ/community
  research (SEARCH-VERIFIED), not extracted data — explicitly labeled
  as such. They contain **no UE C++ and no executable wiring**; C++
  needs are flagged to Lane A. The clutch timing profiles, escalation
  values, and crowd-formula weights are schemas/provisional, not
  measured game values.
- **`koc2-moveset-slots.json`**: a 271-slot *schema*. No move table
  exists anywhere (no move IDs, names, damage, strength tiers, or
  Powerball flags per move), and no wrestler has any move assigned.
- **`koc2-systems.json`**: FAQ-derived lists. COM Logic = 20 table
  *names* only; the actual (situation × injury → weighted actions)
  percentages are not in any repo.
- **`koc2-roster.json`**: names only. A "roster" in the Bannon sense
  (stats, movesets, styles, AI) does not exist yet for any KoC2
  wrestler.
- **`tim2_decode.py`**: texture layout cracked, **colour mapping only
  partially solved** (palette dark, output speckled — the lane's own
  words; test PNGs in the workdir show the state).
- **Threshold tables' venue-scale reading** and the crowd formula are
  interpretation, honestly flagged.

## 6. What is missing entirely

1. **Per-wrestler data (the big gap):** movesets, skills, parameters,
   styles, size/weight, popularity, COM Logic values. All live in the
   binary record region of `.000` file 02010 (offsets 0xD8–0x1F778).
   Record family identified (32-byte records, one family starting
   `04 04 05 05 00 00 00 <index>`, 208 occurrences); **field layout
   still open RE** — confirmed still open in TEARDOWN §9, grappling
   spec §9, crowd spec §7, and `koc2_strings.py`.
2. **`.mdl` geometry:** section map only; vertex/face/bone layout open
   (community open problem since May 2026 per ResHax).
3. **MVS motion layout:** 16,660 files extracted, packed format open.
   No per-clutch timing windows, no animation data usable by Bannon.
4. **Move table:** no move IDs/names/damage/tiers anywhere.
5. **KoC2 binaries — no repo home:** ~2.7 GiB decompressed files
   (468.1 + 341.5 + 38.0 MiB + 1.86 GiB AFS) plus the ISO (4.3 GB),
   the 7z (1.7 GB), and the extracted ISO contents — **the lane
   workdir totals ~13.7 GB and is the only copy**. Nothing binary is
   in either repo (by design — text-only push path). The workdir copy
   is the single point of failure.
6. **western-heart `muse/koc2` unmerged** — no PR, 3 ahead / 9 behind
   `main`.
7. **No UE wiring** of any KoC2 system into Bannon (specs only).
8. **No English/romanized text:** roster, commentary, music, and
   string tables are Japanese-only; no translations in either repo.
9. **ResHax attachments + modding Discord/Drive** still gated
   (see `BROWSER-QUEUE.md`): community LZSS/compression scripts,
   sample `.mdl`, English menu mod, texture packs, save files.
10. **No crowd heat/reaction event table**, no Survival Road reward
    thresholds, no Match Maker show targets (crowd spec §7).

## 7. Workdir-only vs in-repo

| Item | Location | Size |
|---|---|---|
| In Bannon `main` (PR #104) | 7 files, docs + JSON | ~73 KB |
| In western-heart `muse/koc2` (branch only) | 306 files: tools, docs, parsed JSON, ACW, indexes, manifest | ~9.7 MB |
| Workdir only — 7z | `lane-koc2/iso/` | 1.7 GB |
| Workdir only — ISO | `lane-koc2/extract/*.iso` | 4.3 GB |
| Workdir only — ISO contents (archives + 2×1 GB zero padding) | `lane-koc2/extract/iso/` | 4.3 GB |
| Workdir only — 49,214 decoded files | `lane-koc2/extract/kc2fire*/` | ~2.7 GiB |
| Workdir only — staging copies, logs, manifests, TIM2 test PNGs | `lane-koc2/stage-*/`, `extract/*.log`, `*.png` | ~10 MB |
| **Lane workdir total** | `~/workspace/grok-declined-items/lane-koc2/` | **~13.7 GB** |

## 8. Gaps to pull/wire next

Per Mars's generalized sourcing rule (2026-11-19 ~15:01): he owns
hundreds of games on Xbox and disc, and the files can't come off those
— so source every gap from wherever it can be gotten (archive.org,
modding communities, repacks, file-sharing, anywhere). Don't ask, don't
wait, and never treat a game as purchase-gated.

1. **File 02010 record layout → per-wrestler movesets/stats/COM Logic.**
   Source: already-extracted `kc2fire000/file02010.bin` (197,125 B) in
   the lane workdir + the ELF `SLPM_656.02` (contains `WrestlerData`,
   `MoveBase`, `MotionBase` symbols — disassemble the record reader).
   Cross-check against the Jerrold Ng FAQ's per-wrestler data and the
   KoC2 modding community (Discord/Drive via Pejiseven). This unblocks
   the roster, the move table, COM Logic, and the clutch timing data.
2. **`.mdl` geometry → usable models.** Source: already-extracted
   ~6,413 model files in `kc2fire001/`; ResHax attachments
   (`File1_mdl.zip` sample model, topic 18443 — login-gated fetch);
   the KoC2 modding community's texture/model work; VIF/GIF DMA
   packet decoding from the section payloads.
3. **MVS motion layout → clutch timing + animations.** Source:
   already-extracted 16,660 MVS files in `kc2firemvs/`; compare
   against the AKI/No Mercy animation work already in western-heart
   (26-joint system, proven retarget pipeline) for layout ideas.
4. **TIM2 colour mapping.** Source: already-extracted 7,923 TIM2s +
   `tim2_decode.py`; Brienj's 2013 KOC2 TIM2 tool (XHP Creations);
   ResHax thread 18443; the ELF's TIM2 loader strings
   (`Tim2CheckFileHeaer`, `Illegal clut and texture combination`).
5. **Give the ~2.7 GiB binaries a home.** Source: the lane workdir
   (only copy — move it before anything else). Candidates: Oracle VM
   (200 GB disk, direct internet) as the binary store, a
   western-heart GitHub Release, or git-lfs. The ISO + 7z can be
   re-fetched from archive.org (`ps2-isos-and-translations`) if ever
   lost, but the decoded 49,214 files can only be regenerated with
   the pushed tools — keep at least one full copy off this VM.
6. **Merge western-heart `muse/koc2` → `main`.** No PR exists; open
   one (branch is 3 ahead / 9 behind — rebase first).
7. **UE wiring (Lane A):** clutch state machine + timed confirm,
   escalation gate, Powerball currency + crowd regain check, crowd
   accumulator set from crowd spec §5. All spec'd; nothing built.
8. **English/romanized names.** Source: romanize the 363 names from
   the in-repo JSONs (machine pass + spot-check); the community
   English menu mod + save file (Discord/Drive, DM Pejiseven) for
   translated menu strings; the FAQ's romanized wrestler names as a
   cross-check.
9. **ResHax attachments** (`KoC2.zip` LZSS script, `COCK2COMPRESSION.py`,
   `File1_mdl.zip`) — login-gated; fetch via browser agent with a
   ResHax account. Validates the LZSS variant independently and may
   crack `.mdl` compression.
10. **Crowd-system remainder** (heat event table, Survival Road
    thresholds, Match Maker targets, Crowd Favor values): likely in
    the file-02010 records or the ELF — falls out of gap 1, or needs
    targeted ELF RE.

## 9. Evidence notes

- All repo reads were live GitHub API calls in this audit session
  (PR #104, commits `38635405`/`3d5fa7fd`/`bc2230be`/`2dc2f314`,
  file contents from Bannon `main` @ `e3f2d4b098` and western-heart
  `muse/koc2` @ `2dc2f31403`). Fetched copies kept in this workdir
  under `bannon-live/` and `wh-live/` for re-checking.
- Independent checks performed by this audit (not trusting lane
  reports): LZSS re-decode 15/15 vs disk + manifest; slot sum 271;
  roster count 363; commentary 8,983; strings 4,021; afs-ids 9,003;
  compressed files 20,182; TIM2 magic counts 4,641/3,282; IECS 759;
  128-byte records 2,145; AFS repeat-name counts 158/156; manifest
  hash spot-check 25/25; `.mdl` file-0 section tile 18 sections.
- Minor discrepancies found: PR #104 is 8 files not 7 (merge-evidence
  file); music is 239 real titles (+1 `なし`); 2 roster names
  hex-escaped but cp932-recoverable (Panther III/IV); string-count
  fields differ by 1–2 (4,020 vs 4,021 vs 4,023); `.mdl` ~6,413 count
  not independently reproduced.
