# Expanded-sources feasibility survey — preview clips

**Date:** 2026-11-21
**Scope:** Def Jam (Vendetta / Fight for NY / The Takeover), Toukon Retsuden,
King of Colosseum 1, other 2K games (2K23/2K24/2K25 AnimIT). Read-only survey
+ one proof-of-concept attempt per source where data is on disk.
**Rules honored:** fixed converters only; every joint the source drives must
move (no bone limiting); true proportions (no squash); PREVIEW_CLIPS.md
contract (`~/workspace/moveset-creator-features/app/PREVIEW_CLIPS.md`).
No purchases, no spending, no invented counts — every number traces to a
file read or a command run (paths cited). No faked clips.
**Workdir:** `~/workspace/preview-clips/expanded-survey/`
(nothing in `~/workspace/anim-real-models/`, `preview-clips/export/`,
`preview-clips/previews/`, or `maps/` was touched).

## Headline table

| Source | 3D source on disk? | Format decoded? | Moves with 3D source | Moves with NO 3D source | Moves needing fresh work | Verdict |
|---|---|---|---|---|---|---|
| Def Jam FFNY (PS2) | PARTIAL — 306 `.orl` + 143 `.mnl`, but only 1 of 306 `.ord` | Codecs YES (Xbox RE docs); PS2 serialization NO | 0 convertible today; 676 named + 82 Blazin' once `.ord` recovered | 0 (all moves have 3D data on disc) | `.ord` recovery + EAGL serialization decode + bone map | FEASIBLE with recovery step |
| Def Jam Vendetta | NO — docs only | DOCUMENTED (recomp mod kit + Blender plugin, not pulled) | 0 on disk; 1,500+ claimed + 82 Blazin' on disc | 0 | ISO + clone recomp + extract | BLOCKED on game files |
| Def Jam The Takeover (PSP) | NO | FFNY-derived (assumed, unverified) | 0 on disk; 67 Blazin' on disc | 0 | ISO + verify format carries over | BLOCKED on game files |
| Toukon Retsuden (PS1) | NO — tools only, game files gone | NO — container identified, records not decoded | 0 on disk; ~595 FAQ move entries exist as 3D anims in principle | 0 | Re-download + ACTP format RE from scratch | FRESH WORK, no pre-made parts |
| King of Colosseum 1 (PS2) | NO — nothing anywhere | NO — KoC2 tools plausibly apply, UNVERIFIED | 0 on disk; Red 96 chars + Green roster on disc | 0 | Both ISOs + verify MVS carryover | BLOCKED on game files |
| WWE 2K23 | NO | AnimIT decode exists for 2K26 only | 0 | 0 (3D anims exist in game) | Full game acquisition + AnimIT pull + retarget | NOT STARTED |
| WWE 2K24 | NO (not even staged) | AnimIT decode exists for 2K26 only | 0 | 0 | Full game acquisition + AnimIT pull + retarget | NOT STARTED |
| WWE 2K25 | PARTIAL downloads only (368 MB of ~50 GB+) | AnimIT decode exists for 2K26 only | 0 | 0 | Finish download + AnimIT pull + retarget | NOT STARTED |
| WWE 2K26 AnimIT (context) | YES — decoded | YES — 169 decoded, 97 landed (PR #231) | 169 decoded, 0 retargeted | 0 | Retargeter (see §4c) | DECODED, retarget owed |
| Fire Pro World / GBA | n/a — 2D games | n/a | 0 — NO 3D source exists | ALL (data only) | None — do NOT fake clips | NO-SOURCE (standing rule) |
| Backyard Wrestling 1+2 | Models YES, anims NO | NO — `.rtt` undecided | 0 | 0 (3D anims exist in game) | Fresh `.rtt` format work | FRESH WORK |

---

## 1. Def Jam

### 1a. What's on disk

Local teardown: `~/workspace/wrestling-full-pull/other-games/def-jam/`
(8.4 MB). **All game files there are FFNY PS2 only — no Vendetta or
Takeover game files exist anywhere reachable.**

| Item | Count / size | Evidence |
|---|---|---|
| FFNY `motion/wres/` (`.mnl` + `.orl`, NO `.ord`) | 282 files, 2.0 MB | `ls` count 2026-11-21 |
| FFNY `motion/blazin/` (`.orl` + 1 `.mnl`, NO `.ord`) | 165 files, 62 KB | `ls` count |
| FFNY `motion/base00/` (complete `.mnl` + `.ord` + `.orl`) | 3 files, 2.4 MB | `ls` count |
| Total `.orl` on disk | 306 (141 wres + 164 blazin + 1 base00) | `find -name "*.orl" \| wc -l` |
| Total `.ord` on disk | **1** (`base00.ord`, 2,197,856 B) | `find -name "*.ord"` over wrestling-full-pull, expanded-moves-pull, bannon-decrypted |
| Disc index `INDEX-motion.csv` | 759 entries, 70,363,258 B total; 306 `.ord` + 306 `.orl` + 143 `.mnl` on disc | parsed 2026-11-21 |
| `waza_names.txt` (WAZA move names) | **676 lines** (exactly matches the "676 named moves" claim) | `wc -l` |
| `MAIN_ALL.DAT` (WAZA db) / `ANIMTAGS.DAT` / `CAMERA.XML` | listed in index (282,904 / 474,898 / 143,489 B) — NOT in `motion/` on disk (index only) | INDEX-motion.csv |
| Blazin' move names (all 3 games) | Vendetta 82, FFNY 68, Takeover 67 | `sources/defjam/blazin-moves.md` § headers |

FFNY disc facts (from `ANIMATION-FINDINGS.md`, traced to the disc):
`MOTION/WRES_ALL.VIV` 64 MB, 423 files (`wres001`–`wres141` triplets);
`MOTION/BLAZIN.VIV` 2.9 MB; `MOTION/BASE00.VIV` 2 MB; move db
`MAIN_ALL.DAT` opens with magic `WAZA`; 142 fighter entries across
STF/MAR/WRE/SUB/KIC; `AUDIO/ANIMTAGS.DAT` has 1,919 tags.
Provenance: extracted 2026-10-13 from `SLUS_210.04.Def Jam - Fight for
NY.iso` (Archive.org, 4,694,573,056 B) via surgical ISO9660 range
extraction. **The ISO itself is not on disk locally or on the VM**
(VM `find` for `*def*jam*` at depth 3: zero hits).

Recomp docs pulled: `~/workspace/expanded-moves-pull/sources/defjam/`
(732 KB total):
- `ffny-recomp-vyanhursky/` — 28 files, ~444 KB: `docs/research/` with
  the full animation-format RE (bank records, quaternion/scalar/vector
  codecs, curve docs, Blazin registration, disc layout) + fighter-mod
  docs. MIT. **The repo itself (78 MB) was never cloned — disk quota.**
  The parser code (`setup/fighter_animation.py`, referenced by the docs)
  is NOT in the pulled files.
- `vendetta-recomp-jcsix694/` — 7 files, ~152 KB (README, CHANGELOG,
  LICENSE GPL-3.0, 3 tools scripts, `standard/mod.json`). **The mod kit +
  Blender plugin were NOT pulled** — the 61 MB clone failed on disk
  quota. INVENTORY says "full repo available on the Oracle VM later" —
  **verified false 2026-11-21: no def-jam files exist on the VM.**
- `ffny-recomp-comoria08/` + `ffny-recomp-vh-ssantos/` — README + LICENSE
  only.

### 1b. What the format docs give

The vyanhursky docs (Xbox FFNY) are the deepest animation-format RE in
this survey — read in full for this report:

- **Bank records** (`fighter-animation-bank-records-2026-11-04.md`):
  AnimationBank root layout (count at +0x04, record-pointer array at
  +0x10, name-pointer array at +0x14, binary search by name); MNL linkage
  (token `N` → banks `N_t` + `N_s`); type 15 container records (child
  curve records); **type 13** compressed four-scalar channel groups
  (descriptor + float32 triples + packed deltas + u16 time array, K≥2);
  **type 25** external sample-bank selectors (sample indices + times,
  samples live in an external bank). Retail wres001 traversal found
  types 13, 15, 18, 19, 20, 21, 25.
- **Type 18 quaternion codec** (oracle-verified: 53,760 scalar
  comparisons, zero byte differences): 6-byte seeds (four 12-bit
  components), 3-byte deltas per key per channel, per-channel offset/
  range descriptors. Interpolation is plain component-wise lerp, no
  SLERP. Type 19 uses different axis-constrained deltas — deliberately
  unsupported by that decoder.
- **Scalar codec FC3F0/FC8A0**: 4/8/16-bit quantized deltas, base/scale/
  offset triples, exact f32 rounding-order rules, oracle-verified
  (240 cases each).
- **Blazin registration**: 164 entries (local 0..163 → external ordinals
  709..872, base 709); choice 0..81 → paired motion family
  `10709+2*choice` (subject + counterpart). **The project has authored
  new Blazin' pairs and played them natively** (FBP1 adapter, 66–68
  focused tests) — the format is understood well enough to author
  full-rig quaternion tracks. This is the strongest "documented" claim
  in the survey.
- **Disc layout** (Xbox USA): `Def Jam - Fight for NY (USA).xiso.iso`
  3,023,831,040 B; `motion/` 67 MB (`base00.viv`, `blazin.viv`,
  `wres_all.viv`, `main_all.dat`); full Redump ISO 7,825,162,240 B,
  SHA-1 `1380355c5e3bc5f8e4ef8f2fc15e36a3d00e7774`.

Caveat: **all of this RE is the XBOX version.** The local game files are
PS2. The bank-record layouts and codecs are engine-level (EAGL
AnimationBank) and very likely shared, but the PS2 on-disc serialization
differs (see PoC below) — that bridge is unverified.

Skeleton: `EAGL-FORMAT-SPEC.md` documents a ~94–95 bone shared CAW
skeleton (`__Bone:::root.<name>`, 16 B palette records, 112 B bone
records incl. face + hair bones). **The block→bone map is undecoded**
(spec lines 342–349, 430–437) — this is the missing channel→joint map
for any converter.

### 1c. Proof-of-concept attempt — one Blazin' move (N0607_A)

Attempted 2026-11-21. Tool: `orl_survey.py` in this workdir (read-only
tokenizer). **No clip was produced — and no fake clip was produced.
The attempt established exactly where conversion blocks.**

What worked:
- Parsed the `.orl` headers: `10 fb` magic (= EA SHPS container magic
  per `EAGL-FORMAT-ANALYSIS.md`), section names `.data`, `.shstrtab`,
  `#rel`, `__EAGL_TOOLLIB_VERSION::`, class string `AnimationBan[k]` —
  confirmed in all three sampled files (wres001, N0607_A, base00).
- Tokenized the body stream: the bulk is `11 07 VV` triplets
  (wres001.orl: 4,476 triplets = 74.9% of the file, in 580 runs; longest
  runs 62–63 triplets at exact 192-byte spacing = repeating 64-triplet
  blocks). Separators are structured (`32 ff fc 8N` with N counting down
  0x89, 0x88, 0x87…; `0e 07` 2-byte values; `10 07` variants).
- Confirmed the `.mnl` linkage layer is on disk: `wres001.mnl` (8,496 B)
  contains move IDs (`N04F4_A`, …) + a TLV stream.
- Confirmed blazin A/B pairing on disk: 82 unique `N06xx` names × 2
  (A/B) = 164 `.orl` files, matching the docs' 164 Blazin entries /
  82 choices × subject+counterpart.

What blocks a conversion (all three must be solved):
1. **The payload banks are missing.** Blazin `.orl` files are ~340 B
   each with only 37 `11 07` triplets in 7 short runs — far too little
   for a multi-second full-body finisher. The bulk animation payload
   lives in the `.ord` files (blazin `.ord` = 7–32 KB each per the disc
   index; wres `.ord` = 300–755 KB each), and **305 of 306 `.ord` files
   are not on disk**. The `.orl` stream values are also suspicious as
   raw motion: long monotonic ramps descending by exactly 4
   (0x40→0x00, then 0xf8→0x00) read as index/time tables, not rotation
   samples. The type-25 external-sample-bank design (docs) explains
   it: `.orl` holds structure + selectors, `.ord` holds the samples.
2. **The PS2 serialization layer is undocumented locally.** The
   `11 07` / `10 07` / `0e 07` tags are EAGL serialization opcodes whose
   semantics (which field/channel each tag addresses, time base) appear
   in no local doc. The vyanhursky docs decode records *after* the bank
   is loaded (post-relocation guest pointers) — they do not cover the
   PS2 SHPS-serialized form. The missing piece is the recomp's parser
   (`setup/fighter_animation.py`, in the un-cloned 78 MB repo) or fresh
   EAGL-serialization RE.
3. **No channel→bone map.** The 94-bone palette is documented but the
   block→bone map is undecoded (EAGL spec §342–349). Without it, decoded
   curves cannot be assigned to joints — and the no-bone-limiting rule
   forbids guessing.

What a converter needs (in order): (i) recover the `.ord` files —
   re-extract from the FFNY PS2 ISO (`SLUS_210.04`, Archive.org,
   4,694,573,056 B, the same source as the 2026-10-13 extraction) with
   the existing `bigf_extract.py`/`iso_tree.py` tools, or pull the Xbox
   ISO (Redump SHA-1 above) and follow the vyanhursky path;
   (ii) clone `vyanhursky/DefJamFFNY-recomp` (MIT, 78 MB — to the VM,
   local disk quota blocked it) for `setup/fighter_animation.py`;
   (iii) decode the EAGL serialization tags + the channel→bone map
   against the 94-bone palette; (iv) retarget to Mixamo bones and emit
   PREVIEW_CLIPS.md JSON (attacker + receiver performers — the A/B
   pairs map directly).

### 1d. Counts (Def Jam)

| Game | Moves claimed / named | Blazin' | 3D source on disk | Convertible today |
|---|---|---|---|---|
| Vendetta | 1,500+ (manual); 44 chars | 82 (41 fighters × front+rear) | 0 files | 0 |
| FFNY | 676 WAZA names (verified: 676-line file); 141 wres sets; 142 fighter entries | 82 moves × 2 roles = 164 banks | 306 `.orl` + 143 `.mnl`, 1/306 `.ord` | 0 (blocked on `.ord` + serialization + bone map) |
| The Takeover | — (same FFNY lists) | 67 | 0 files | 0 |
| Icon (EA Chicago, NOT AKI) | — | — | 0 files; recomp barely started (0 stars, playtest stage) | 0 — lowest priority per INVENTORY §2e |

Pipeline proof (not pulled, paid): GORILLA Modding Tools "Def Jam
Finishers Pack for WWE 2K26" (8 finishers, "real Def Jam animation,
frame for frame") proves Def Jam anim → 2K conversion works. NOT pulled
— paid, and no spending is allowed. Recorded as proof only
(INVENTORY §2c).

---

## 2. Toukon Retsuden (PS1, Yuke's — NOT AKI)

### 2a. What's on disk

Local workdir `~/workspace/toukon-english/` (5.8 MB): **tools + docs
only. No game files.**
- `tools/` — 24 Python tools, all text/translation-focused: `dpac.py`
  (DPAC archive parser), `bpe.py`/`bpe_compress.py` (Gage BPE codec,
  78/78 roundtrip proven), `psx_iso.py` (PS1 BIN/CUE reader),
  `rebuild_wres.py`/`rebuild_dpac.py`/`rebuild_gamemes.py`,
  `tim2png.py`, `sjis_strings.py`, `yukes_encode.py`, etc.
- `data/` — **empty.**
- `docs/faq-wbaker.txt` — WBaker's GameFAQs FAQ v1.1 (1,748 lines):
  full roster (12 + 4 hidden), per-wrestler move lists with English
  names. **595 move-entry lines** in the Wrestler Moves List section
  (counted 2026-11-21, lines 319–1748; 15 wrestler sections incl. Great
  Muta, Power Warrior, Tiger Hattori; hidden "rush" moves explicitly NOT
  in the FAQ). Move instances, not distinct animations — many are shared
  across wrestlers. Box copy (PMPW, Metacritic): "Over 58 authentic
  pro-wrestling moves and combos."
- `WORKLOG.md` — full sourcing + format notes (see §2b).

**The Oracle VM copy is GONE.** The brief cited
`/home/ubuntu/toukon-english/tr1-fullen.chd`; verified 2026-11-21:
`/home/ubuntu/toukon-english/` does not exist, and `find` for
`*toukon*` across `/data`, `/home/ubuntu/workspace`,
`/home/ubuntu/sourcing` (depth 4) returns nothing. Almost certainly
lost in the VM replacement of 2026-11-20 ~01:35 UTC (WORKLOG records
that replacement wiping apt tools; the toukon dir evidently went with
it). No Toukon files exist on disk anywhere reachable right now.

### 2b. What the format docs give

From `WORKLOG.md` (the English-build lane's own RE):
- Disc: `TOK/DTPAC.PAC` (JP 2,955,264 B, 145 entries; US 2,621,440 B,
  106 entries). DPAC container **parsed** (`tools/dpac.py`, layout
  verified, rebuild proven).
- Contents: 31 TIMs, **15 YMD models**, 17 `PAC_*` nested WRES
  containers, SE00–18, script tables.
- WRES container: magic `WRES`, ver 0x100, 32 records × 0x40
  (wrestler slots + move-index bytes); data area from 0x810. Section
  table decoded 2026-11-20.
- **Animation container IDENTIFIED, not decoded: `PAC_ACT`, magic
  `ACTP`, with animation names (`OKIA8`, `OKIUT`, `AO_DOWN`, …).**
  That is the only animation-format lead in the workdir. No skeleton
  doc, no motion decode, no animation extraction tool exists.
- The game is 3D in principle: FAQ line 19 — "shaded polygon wrestlers";
  SmackDown Hotel / CAGEMATCH confirm PS1 polygonal wrestling. Moves
  ARE 3D animations in the game — the data exists on disc, undecided.

### 2c. Pre-made parts search (per the rule — GitHub FIRST)

- Web search "github Toukon Retsuden animation motion extraction tool
  PS1 Yuke's" (2026-11-21): **zero tools.** Results are general info
  (company histories, game databases, Instagram).
- `site:github.com toukon retsuden` (2026-11-21): 11 results, **all
  emulator/MAME mentions** (Toukon Retsuden 3/4 arcade sets in ReSys12,
  naomi2dreamcast, historic-mame) or compatibility lists. **No format
  doc, no extractor, no animation tool for any Toukon game.**
- `gh search repos` unavailable (gh CLI not authenticated in this
  session); the two web searches above are the evidence. A future lane
  with authed `gh` should re-run `gh search repos toukon` to be
  thorough, but the web-visible GitHub surface is empty.

### 2d. What a converter needs

Fresh work, in order: (1) **re-acquire the game** — TR1 (Japan):
archive.org item `2024-sony-playstation-jap-hearto-1g1r-collection`,
file "Shin Nihon Pro Wrestling - Toukon Retsuden (Japan).zip",
456,447,924 B, SHA-1 `a63d2bf861cb5b3f60fc54df7e50a116b8ee8260`
(WORKLOG-verified 2026-11-20; zip uses Zstandard method 93 —
`tools/zstd_unzip.py` handles it). US version Power Move Pro Wrestling:
archive.org item `psx_pmpwrest`, `playstationdisc.chd`, 150,380,461 B,
SHA-1 `bb9639d052365a9e31e06afcb07e2f176032107c` — same engine,
English names, the comparison point. Both free, no purchase.
(2) Extract `DTPAC.PAC` with the existing `dpac.py` + `psx_iso.py`.
(3) **RE the ACTP record format from scratch** (no docs, no tools):
record layout, keyframe encoding, time base, channel→bone map — plus
the YMD model/skeleton format for the bone map and true proportions.
The WRES move-index bytes + PAC_ACT animation names give the
move→animation linkage once records decode. (4) Retarget to Mixamo
bones, emit PREVIEW_CLIPS.md JSON. This is the largest fresh-RE item
in the survey after BYW `.rtt`.

### 2e. Counts (Toukon)

| Item | Count |
|---|---|
| Wrestlers with move lists in FAQ | 15 sections (12 roster + Muta + Power Warrior + referee Hattori) |
| Move-entry lines in FAQ | 595 (instances; distinct animations unknown until ACTP decodes) |
| Hidden "rush" moves | Unknown count — explicitly excluded from the FAQ |
| 3D source on disk | 0 — game files gone from VM, never local |
| Decoded animations | 0 |

---

## 3. King of Colosseum 1 (PS2, Spike)

### 3a. What's on disk

**Nothing. Anywhere.** Local: `find` for `*koc1*` / `*colosseum-1*` /
`*king-of-colosseum-1*` (depth 3–4) — zero hits; the only `koc1`
text hits in the workspace are MEMORY.md copies in
`self_improvement/staging/` (memory text, not game files). VM: `find`
for `*koc1*` / `*colosseum*` (depth 3, `/home/ubuntu` + `/data`) —
zero hits. No ISO, no extracts, no tools, no docs specific to KoC1.

### 3b. The game (verified facts)

- Two separate discs (Spike, PS2, Japan-only): **Red** — Dec 19, 2002
  (NJPW × AJPW × Pancrase; 96 characters per SmackDown Hotel);
  **Green** — Mar 6, 2003 (NOAH × ZERO-ONE). Fusion combines both
  rosters (~120+ licensed wrestlers combined; plan was ~250 total).
  Sources: Wikipedia Fire Pro Wrestling spin-offs table; GameFAQs
  review; CAGEMATCH (Red 19.12.2002, Green 06.03.2003).
- Engine lineage: 3D grappling system based on the PS1 All Japan game
  **King's Soul** (SmartMarks forum, contemporary preview; GameFAQs
  review: "that same engine sticks, only slightly touched… in the
  spiritual sequel to King's Soul, King of Colosseum"). KoC2 (Sep 9,
  2004) is the direct sequel. Same developer (Spike), same series,
  same engine family — the carryover hypothesis has a real basis.
- Archive.org: `SOURCES.md` §8 (koc2-vpw2-moveside) records that
  archive.org advancedsearch for "King of Colosseum" returns game ISOs
  including **"KoC1 Green/Red discs"**. The Japan Redump sets live at
  `archive.org/details/redump-ps2-jpn` (parts 1–3). No purchase needed.

### 3c. Do KoC2's tools plausibly apply? (verified from docs, not assumed)

KoC2's motion pipeline, as decoded by our own lanes:

- **Pack container** (`tools/pak.py`, kactusken TECHNICAL.md):
  `KC2FIRE.MVS` — no magic, u32 `0x800`, u32 count N, N × 16 B entries
  (offset, stored size, size, flags); 16,660 entries, all uncompressed;
  "probably motion data (records start `?? ?? 00 02`)". Same pack
  format for `.000` / `.001` (LZSS-compressed entries; 4 KB ring,
  written from position 1, copy-from-0 = end marker).
- **Motion record format** (`koc2_mvs_parse.py`, reverse-engineered from
  `SLPM_656.02`): 16-byte header (`total_frames`, `event_count`,
  `events_offset`, ?); root track (keyframes `[u32 time][f32 x][f32 y]
  [f32 z]`); joint tracks, sequential, u32 state (low byte = keyframe
  count, high u16 ≠ 0 = LAST track); 12-byte entries packing 2 keys
  with **11-bit angles** (scale π/1024, A/B/C Euler channels); event
  markers after tracks. `koc2_to_bannon_v12.py` drives **53 tracks**
  (incl. wrists, hands, ankles, toes, fingers — v1.2 fixed the v1
  bone-limiting defect).
- **What is NOT public:** SOURCES.md §"What rosterdb does NOT cover"
  #1: "MVS motion data (KC2FIRE.MVS, 16,660 files) — no public format
  doc, tool, or dump found anywhere." The record format above is OUR
  lane's RE, not a public doc. KoC1 has no equivalent work anywhere.

Carryover assessment: **PLAUSIBLE, UNVERIFIED.** The pack container
(u32 0x800 header) and the record layout could both carry over — KoC1
and KoC2 are 21 months apart, same team, same engine lineage. But
KoC1 predates KoC2 and Green already differs from Red ("Green featured
some gameplay enhancements over Red, most notably Rope-Break"), so
record-format drift between discs is possible. **The verification test
is cheap once an ISO exists:** extract the pack with `pak.py`, check
the `0x800` header + entry table, LZSS-decompress one motion entry,
run `parse_motion()`, and check for a sane header (total_frames > 0,
events_offset consistent), ~53 joint tracks, and angles in range.
If that passes, `koc2_to_bannon_v12.py` applies with at most a
stance-reference change (KoC2 uses MVS file 21 as the stance ref;
KoC1's equivalent file must be identified empirically). If it fails,
the record format needs its own RE pass (same method as the KoC2 lane:
EXE sampler functions + empirical track identification).

### 3d. What a converter needs

(1) Both ISOs (Red + Green) from the archive.org Japan Redump set —
free, no purchase. (2) Run the carryover test above. (3) If it passes:
extract MVS entries, identify the stance-reference file + the
move→MVS linkage (KoC2's `MoveBase` equivalent for KoC1 — the
moveset/move-index tables need locating), convert with the v1.2
converter pattern, emit PREVIEW_CLIPS.md JSON. (4) If it fails: fresh
record-format RE (same method as KoC2, est. comparable effort).

### 3e. Counts (KoC1)

| Item | Count |
|---|---|
| Characters (Red) | 96 (SmackDown Hotel) |
| Characters (Green) | Roster not counted here — NOAH × ZERO-ONE disc; combined 120+ licensed (GameFAQs review) |
| Moves / motions | UNKNOWN — no move counts exist until the ISOs are in hand |
| 3D source on disk | 0 |
| Decoded animations | 0 |

---

## 4. Other 2K games (2K23 / 2K24 / 2K25 AnimIT)

### 4a. Are ANY 2K23/2K24/2K25 clips decoded anywhere? — NO

- `~/workspace/bannon-decrypted/` contains only `clips-animit` (2K26),
  `island-jsfb`, `jtable-run`, `sdb-hunt` — no 2K23/24/25 clip dirs.
- `~/workspace/bannon-2k26-clip-link/clip-catalog.json`: **0** mentions
  of 2k23/2k24/2k25. `move-clip-linkage.json`: **0** mentions of 2k25.
- The only 2K25 hits in the workspace are **tooling, not data**: the
  AuroraForge animation-converter toolchain in `bannon-2k26-clip-link/
  aurora/` has `append-2k25-*` scripts (for ADDING 2K25 CAMMoveData /
  character-mapping / charmoveset entries) — no decoded 2K25 clips
  behind them.
- `~/workspace/moveset-library-2k/`: SPEC.md is from real **2K26**
  files (14,999 CAMMoveData records, 8,167 move IDs, 673 wrestlers);
  no 2K25 data in `work/`.
- No 2K23/2K24/2K25 workdirs exist at workspace root.

### 4b. What game files do we have for 2K23/2K24/2K25?

Oracle VM, `/data/2k/` (verified 2026-11-21 by SSH listing):

| Game / source | State on VM | Evidence |
|---|---|---|
| 2K25 FitGirl v128 | **PARTIAL — 368 MB** (`fg-01.bin`, `fg-02.bin` only; a full repack is ~50–100 GB) | `du -sh /data/2k/downloads/wwe2k25-fitgirl-v128` |
| 2K25 RUNE (Saturday Night's Main Event) | **STUB — 300 KB** (torrent entry only, no data) | `du -sh /data/2k/downloads/2k25` |
| 2K25 torrents | 3 torrent files present (`wwe2k25-fitgirl-v128`, `wwe2k25-rune`, `wwe2k25-portable-v129`) + search pages | `ls /data/2k/torrents/` |
| 2K24 v1.24 | **NOTHING** — no files, no torrent, no directory | `find /data -maxdepth 3 -iname "*2k24*"` empty; `ls /data/2k/torrents/ \| grep 2k24` empty |
| 2K23 | **NOTHING** — no files, no torrent, no directory | `find` for `*2k23*` empty (local + VM) |
| 2K26 FitGirl | Complete on VM (`/data/2k/downloads/` 110 GB total; `/data/2k/extracted/` 3.0 GB of 2K26 extracts incl. AnimIT pulls) | `du -sh`, `ls /data/2k/extracted/` |

**Correction to the brief:** the brief said 2K24 v1.24 was "staged-paused
in qBittorrent." The VM's qBittorrent has exactly ONE torrent staged
(`BT_backup/075a8349….torrent`, fastresume dated Nov 21 15:42) — and its
name is **`Casual.Pro.Wrestling.rar`** (419,963,635 B, uTorrent/3.6,
created Jan 2024), NOT a 2K game. No 2K24 torrent is staged anywhere I
could find. Either the 2K24 staging was removed, or it lives somewhere
else — as of now, 2K24 has to be re-sourced from scratch (same swarm
search as the 2K25 lane did; Mars's rule: if it's not in his Steam
library, get the files from wherever else they exist; no purchases).

### 4c. What unblocks AnimIT retargeting (2K26 first; same retargeter then applies to 23/24/25)

Source: `~/workspace/bannon-decrypted/clips-animit/BF03_REPORT.md` +
the decoded clips themselves + `land_pr.py` / `fk_verify.py`.
**The retargeter was NOT started — this is the requirements summary.**

State of the decoded clips (2K26, PR #231 `muse/animit-k26-clips`):
- **169 decoded, 97 landed, 26 motions, 71.1 MB.** Landed motions:
  Powerbomb 3/9/16, Chokeslam 1, Suplex 8/11, German Suplex 7, Sliding
  Clothesline 1/2, Kneeling Clothesline, Reach–Chop.
- Decoded clip JSON (sampled `out/decoded-bf03-04020/5C4DB7777A3038D2.json`,
  motion 4022 Suplex 8): `{clip_hash, motion_id, frames: 601, fps: 60,
  duration_s: 10.016666, tracks: 73, bones: [{hash, t: [601×[x,y,z]],
  q: [601×[w,x,y,z]]}]}`. Bones keyed by **FNV-1a-64 hash** (e.g.
  `9A7CE19BAA54C278`), NOT by name. Quaternions are absolute-local
  (`clip_world()` semantics: local t = rest_t + clip offset).
- Verification done: `verify_bf03.py` (checks/manifests/finite/quats/
  bone hashes) + `verify_bf03_doc.py` (track resolution, rounding drift)
  both pass; FK check re-run on Powerbomb 3 reproduces the doc numbers.
  `fk_verify.py` FK-verifies against **AnimIT's 166-joint rest
  skeleton** (bone lengths constant, root path continuity, feet heights
  sane, 6-frame 3D skeleton plots — internal eyes-only, NOT a showcase).

What the retargeter needs:
1. **Resolve the 166-vs-175 joint discrepancy** (AnimIT skeleton vs
   universal rig — still open per BF03 report). Decide the joint-set
   mapping: which AnimIT joints map to which universal-rig joints, what
   the 9 extra rig joints do when the source has no driver (hold bind
   pose? driven by parent?), and prove no driven joint is dropped
   (no-bone-limiting rule).
2. **Complete the hash→bone-name map.** Current state (per `land_pr.py`):
   25/26 tracks resolve to named joints on the 166-joint skeleton
   (63/64 on the entrance body clip) — i.e. nearly complete but with
   unresolved tracks remaining. Every hash in every landed clip must
   resolve, or the clip ships with a silent missing joint.
3. **Bind-pose / rest alignment.** AnimIT quaternions are relative to
   AnimIT's rest skeleton; PREVIEW_CLIPS.md wants quaternions relative
   to the Bannon model's bind-pose rotation. The rest-pose delta per
   joint must be computed from the 166-joint rest skeleton vs the
   Bannon Mixamo rest (same class of problem the KoC2 v1.2 converter
   solved with per-rig RESTs).
4. **Root motion + staging.** Clips carry root translation (t arrays);
   the preview player stages attacker at (x +0.5, z +1.0) and receiver
   opposite — the retargeter must decide how root travel maps into clip
   space (ring metres, mat top y=0) without breaking contact geometry.
5. **Attacker/receiver pairing.** Decoded clips are single-performer
   JSONs; manifests show multiple clips per motion_id (e.g. two clips
   for motion 4022 in `MotionArea_04020_04050.clips`). The retargeter
   must verify whether clips pair as attacker/receiver (and which is
   which) before emitting two-performer preview clips — do not assume.
6. **Per-clip visual verification on a real rigged body.** BF03: "Clips
   decoded + numerically verified, NOT yet seen moving in Bannon."
   The FK skeleton plots are not proof — each retargeted clip needs a
   render on the real Bannon body, checked against the source motion
   (same bar as the German Suplex proof).
7. **PREVIEW_CLIPS.md export**: 60 fps source → clip JSON (`fps`,
   `duration`, `loop`, `performers[{role, tracks}]`, Mixamo bone names,
   quaternions XYZW + Hips position, keyframes sorted by `t`).

Once the 2K26 retargeter exists, 2K23/2K24/2K25 need only their own
AnimIT pulls (same `.clips` decode path, per-game CAK extraction) —
the retargeter itself should carry over if the AnimIT skeleton is
shared across the 2K23–2K26 engine generation (to be verified per game
when its clips land: check the bone-hash set matches 2K26's).

### 4d. Counts (2K)

| Game | Clips decoded | Clips landed | Clips retargeted | Game files on disk |
|---|---|---|---|---|
| 2K26 | 169 (26 motions) | 97 (PR #231) | 0 | Complete (FitGirl, VM) |
| 2K25 | 0 | 0 | 0 | Partial (368 MB FitGirl + 300 KB RUNE stub) |
| 2K24 | 0 | 0 | 0 | None — not even staged |
| 2K23 | 0 | 0 | 0 | None |

---

## 5. Honest-gap list (for the per-game coverage report)

**2D-only — NO 3D source, data only, do NOT fake clips:**
- **Fire Pro Wrestling World** (Spike Chunsoft, 2017) — 2D sprites;
  the series "return[ed] to its roots, in terms of graphical
  presentation" (Wikipedia, Fire Pro Wrestling). No local workdir, no
  files. Move DATA only.
- **Fire Pro Wrestling (GBA)** — Fire Pro Wrestling 2 (GBA, 2002), 2D
  by platform. Move DATA only.
- (Same rule already recorded for the 2D-only AKI titles Animastar GB /
  GBC — INVENTORY §4, "excluded as animation sources".)

**3D games with NO decoded animation source — fresh work, not no-source:**
- **Backyard Wrestling 1 + 2** (Paradox, PS2/Xbox): 31 wrestlers / 23
  styles (BYW1); 25 supermoves (BYW2). Models decoded (GAMEDATA.WAD
  unpack + mesh scripts on ResHax, login-gated; Models Resource has
  nearly all models). **Animations UNDECODED — the `.rtt` format +
  debug-menu animation player is the fresh-work lead** (INVENTORY §3c,
  per Henchman800). Move DATA pulled (GameFAQs FAQs, 26 KB + 147 KB).
- **Toukon Retsuden** — see §2 (ACTP format RE from scratch).
- **AKI PS1 pair** (Virtual Pro-Wrestling 1996, WCW vs. the World 1997):
  FRESH — no format work exists; move DATA exists as FAQs
  (~1,800–2,400 instances for WCW vs. the World). (INVENTORY §4e.)
- **Kinnikuman Muscle Grand Prix series** (×4, arcade/PS2 2006–2008):
  FRESH — different (fighting-game) engine, no format work.
  (INVENTORY §4e.)
- **Ready 2 Rumble Revolution** (Wii 2009): FRESH, lowest priority —
  boxing only. (INVENTORY §4e.)

**3D games with a nearer path (not in this survey's four, noted for the
coverage report):**
- **Kurohyō 1 + 2** (PSP): format library EXISTS (`mosamadeeb/
  kurohyo_lib`, MIT — `pose` = animations, skeletons + cameras) —
  extract + convert. (INVENTORY §4b.)
- **Ultimate Muscle / Galactic Wrestling / Muscle Generations**: SAME-
  FAMILY (N64-engine lineage) — verify format per game, then extract.
  (INVENTORY §4b/§4e.)
- **Def Jam Icon**: barely-started recomp (0 stars, playtest stage) —
  lowest priority. (INVENTORY §2e.)

---

## 6. What each source needs, in one list (no purchases anywhere)

| Source | Next step | Where from (free) |
|---|---|---|
| FFNY PS2 `.ord` recovery | Re-extract MOTION `.ord` files (305 missing) from the PS2 ISO with existing `bigf_extract.py` / `iso_tree.py` | `SLUS_210.04` ISO, Archive.org, 4,694,573,056 B (same source as the 2026-10-13 extraction) |
| FFNY parser code | Clone `vyanhursky/DefJamFFNY-recomp` (MIT, 78 MB) for `setup/fighter_animation.py` + full `docs/research/` | GitHub — clone to the VM (local disk quota blocked it) |
| FFNY EAGL serialization + bone map | Decode `11 07` tag semantics + block→bone map against the 94-bone palette | Fresh RE, using the cloned parser as the reference |
| Vendetta | PS2 ISO (SLUS-20639, the recomp's target) or GC ISO; clone `jcsix694/def-jam-vendetta-recomp` (GPL-3.0, 61 MB) for the mod kit + Blender plugin | Archive.org PS2 set (ISO); GitHub (recomp) |
| Takeover | PSP ISO; verify the FFNY format carries over | PSP archives; vyanhursky roadmap lists a Takeover expansion (future pre-made part) |
| Toukon | Re-download TR1 zip (456 MB, SHA-1 known) + PMPW CHD (150 MB); RE the ACTP format from scratch | Archive.org (items in §2d) |
| KoC1 | Both ISOs (Red + Green); run the MVS carryover test (§3c) | Archive.org Japan Redump set (`redump-ps2-jpn` parts 1–3) |
| 2K25 | Finish the FitGirl v128 download (368 MB → full) or the RUNE ISO; then AnimIT pull | Existing torrents on the VM (`/data/2k/torrents/`) |
| 2K24 | Re-source from scratch (no torrent staged; the one staged torrent is Casual Pro Wrestling, not 2K24) | Swarm search as the 2K25 lane did; Mars's rule if not in his Steam library |
| 2K23 | Source from scratch (nothing anywhere) | Same as 2K24 |
| 2K26 AnimIT retargeter | Build the retargeter per §4c (joint-map resolution, hash→name completion, rest alignment, root handling, pairing check, visual verification, PREVIEW_CLIPS export) | Follow-up lane — NOT started by this survey |

## 7. Evidence index (files read / commands run)

- `~/workspace/expanded-moves-pull/INVENTORY.md` (§1–§5, incl. §2 Def
  Jam, §3 BYW, §4 AKI catalogue) — the baseline for all Def Jam/BYW
  counts.
- `~/workspace/wrestling-full-pull/other-games/def-jam/ANIMATION-FINDINGS.md`,
  `EAGL-FORMAT-SPEC.md` (758 lines, bone palette §65–72/§342–349),
  `EAGL-FORMAT-ANALYSIS.md`, `INDEX-motion.csv` (759 entries, parsed),
  `motion/waza_names.txt` (676 lines), `motion/wres|blazin|base00`
  (file counts + sizes by `ls`/`find`).
- `~/workspace/expanded-moves-pull/sources/defjam/ffny-recomp-vyanhursky/docs/research/`
  — bank-records, quaternion-codec, scalar-codec, blazin-registration,
  disc-layout (read in full).
- `~/workspace/expanded-moves-pull/sources/defjam/blazin-moves.md`
  (82 / 68 / 67 counts), `vendetta-recomp-jcsix694/` (7 files listed).
- `~/workspace/preview-clips/expanded-survey/orl_survey.py` — the PoC
  tokenizer (this workdir); hexdump/token analysis of `wres001.orl`
  (18,030 B), `N0607_A.orl` (347 B), `base00.orl` (220,656 B),
  `wres001.mnl` (8,496 B).
- `~/workspace/toukon-english/WORKLOG.md` (DPAC/ACTP/YMD notes,
  sourcing SHA-1s), `tools/` (24 files listed), `docs/faq-wbaker.txt`
  (595 move-entry lines counted; 15 wrestler sections).
- `~/workspace/koc2-vpw2-moveside/sources/koc2/SOURCES.md` §8 (KoC1
  ISOs on archive.org) + "What rosterdb does NOT cover" #1 (MVS
  undecoded publicly); `sources/koc2/github-kactusken/docs/TECHNICAL.md`
  (pack format, MVS 16,660 entries); `anim-side-by-side/work/
  koc2_mvs_parse.py` (record format, read in full);
  `~/workspace/preview-clips/export/koc2_to_bannon_v12.py` (53 tracks,
  v1.2 no-bone-limiting fix).
- `~/workspace/bannon-decrypted/clips-animit/BF03_REPORT.md` (169/97/26),
  `out/decoded-bf03-04020/5C4DB7777A3038D2.json` (clip structure sampled),
  `fk_verify.py`, `land_pr.py` (25/26 + 63/64 hash resolution).
- `~/workspace/bannon-2k26-clip-link/clip-catalog.json` +
  `move-clip-linkage.json` (0 × 2k25), `~/workspace/moveset-library-2k/`
  (2K26-only), `~/workspace/bannon-decrypted/` (dir listing).
- Oracle VM SSH listings 2026-11-21 (3 calls): no toukon/def-jam/koc1
  files; `/data/2k/downloads` sizes; `/data/2k/torrents/` contents;
  `/data/2k/extracted/` contents (2K26 only); qBittorrent staged
  torrent identified as `Casual.Pro.Wrestling.rar` (bencode strings).
- Web searches 2026-11-21: Toukon GitHub animation tools (none);
  `site:github.com toukon retsuden` (emulator mentions only); KoC1
  Red/Green dates + rosters (Wikipedia, GameFAQs, CAGEMATCH, SmackDown
  Hotel); archive.org PS2 Japan Redump sets; Fire Pro 2D roots
  (Wikipedia).
- `~/workspace/moveset-creator-features/app/PREVIEW_CLIPS.md` (contract)
  and `~/workspace/preview-clips/export/vpw2_to_bannon_v13.py`
  (intermediate joint set — read for the PoC target format).
