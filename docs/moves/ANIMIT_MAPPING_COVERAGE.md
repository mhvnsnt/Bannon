# AnimIT Full-Bank Mapping — Coverage Report

**Lane (h) ANIMAP · 2026-11-22 · WWE 2K26 v1.06 (FitGirl)**
**Tables:** `assets/moves/2k26/animit-move-map.json` (8,321 rows) ·
`animit-motion-map.json` (8,459 rows) · `animit-clip-map.json` (11,372 rows) ·
`animit-move-slots.json` (156,905 assignments) · `animit-coverage.json` (stats)
**Builder:** `tools/moves/build_animit_map.py` (reproducible from the fetch/staging dirs)

## 0. The bank, reconciled — read this first

Two numbers in circulation were conflated. Measured from the sources:

| Number | What it actually is | Source |
|---|---|---|
| **8,321** | 2K26 **library moves** (distinct named moves in the pooled Bannon move library) — NOT a clip count | `moveset-creator-features/app/data/library.json` |
| **1,952** | Of those 8,321, the moves with a VPW2/KoC2 **preview equivalent** (a cross-game preview clip for the moveset creator) — NOT AnimIT-mapped clips | `preview-clips/maps/k26-equivalence.json` |
| **11,372** | Distinct AnimIT **clip hashes parsed or decoded in hand** (the real mapped-clip universe) | clip-catalog (151 files) + lane (c) decode-report (13 banks) |
| **~74k–84k** | **Estimated full bank** of distinct AnimIT clips (see §5) | CAK census + two estimation methods |

So: the "8,321 bank" Mars ordered mapped is the **move bank** — every one of the
8,321 library moves resolved to its motion ID, its clip file, its moveset slots,
and its signature character. That table is `animit-move-map.json`, and §1 gives
its honest coverage. The clip-level universe is bigger than 8,321 and is counted
separately in §3 — never present 97 landed clips as the total, and never present
8,321 as a clip count.

Reconciliation detail: the 8,321 library entries carry 6,792 distinct motion IDs
(925 entries sit on the 65535 unassigned sentinel; 424 other IDs are shared by
>1 entry). CAMMoveData has 8,167 distinct motion IDs — **1,375 CAM motions have
no library entry** (1,284 TBD + 91 unnamed: real motions with real clips, no
display name). They are mapped in `animit-motion-map.json` alongside the 292
non-move motions (idles, grabs, system), for 8,459 motion rows total.

## 1. Move-level coverage — the 8,321 library moves

| Confidence | Moves | Meaning |
|---|---|---|
| **confirmed** | **7,394 (88.9%)** | Named motion + clip file known in the CAK catalogs |
| **unmapped** | **927 (11.1%)** | No MotionArea clip file exists for the motion (see below) |

By clip status: **verified 838** (clip records parsed in hand for the motion),
**file-known 6,556** (MotionArea file named by the range rule and present in the
bf01/bf03 catalogs, not yet extracted), **unlinked 927**.

The 927 unmapped break down as: **925 on sentinel 65535** (the unassigned-motion
bucket — includes real named moves: ambulance-match moves, "2K26 Back Elbow 3"
variants, etc.) + **2 out-of-range IDs** (68,214; 100,000, outside the u16
MotionArea space). Their clips, if any, live in the unparsed animbank files or
in `reversals.clips` — unresolvable until those are parsed (§4).

What else the table carries per move:

- **Parsed clip records in hand: 1,413 moves** have ≥1 clip record hash listed.
- **Signature/finisher: 970 moves** sit in someone's slots 38–47 (signatures /
  finishers) or 179–180 (tag finishers), with charId + name where the assembly
  knows it (533/673 moveset charIds named).
- **Sole user: 1,489 moves** are assigned to exactly one wrestler.
- **In movesets: 5,810 moves**; 2,511 appear in no wrestler's moveset
  (unused/system moves — still mapped to their clips).
- **Preview equivalent: 1,952 moves** keep their VPW2/KoC2 preview link
  (unchanged from the equivalence map; it is a preview fallback, not AnimIT identity).

## 2. Motion-level coverage — all 8,459 motions

| | Count |
|---|---|
| CAM motions | 8,167 |
| Non-move motions (idles, grabs, system) | 292 |
| Named (all in the library) | 6,792 |
| TBD / unnamed (clips exist, no name, no library entry) | 1,284 / 91 |
| Clip status: verified / file-known / cae-only / unlinked | 1,224 / 7,224 / 8 / 3 |
| With parsed clip records | 1,879 |
| In at least one moveset | 5,405 |
| Someone's signature/finisher | 886 |

The 1,375 TBD/unnamed motions are the honest naming gap: their clips are
mapped by motion ID, but no display name exists in CAMMoveData, and the SDB
text that might name them is outer-encrypted (see §4).

## 3. Clip-level coverage — 11,372 distinct clips in hand

The clip universe is the union of the clip-catalog (151 files parsed on the VM,
11,343 records → 9,542 distinct hashes) and lane (c)'s decode-report (13 banks,
5,277 clips, 1,830 hashes not in the catalog). Deduped by clip hash: **11,372**.

| | Count |
|---|---|
| Motion resolved (motion ID + move name) | **8,454 (74.3%)** |
| Motion unresolved | 2,918 (25.7%) |
| — of which CaeAdvanced, named via .adefs | 707 (codes like `6185_a_00_m`; entrance/CAW sets, not moves) |
| — of which reversals, no name at all | 2,211 |
| Convertible now (decoded skeleton, lane (c)) | **5,263** |
| Partial decode | 9 |
| Not convertible | 6,100 |

Not-convertible reasons: **bank not extracted 5,890** (the .clips file is
catalogued but not pulled — VM pull, disk-gated), **facial 131**,
**camera 79** (non-skeleton by nature, not body motion).

By kind: MotionArea 8,312 · CaeAdvanced 707 · reversals 2,353 (79 hashes live
in both a MotionArea file and `reversals.clips` and are counted under MotionArea).
In hand (bank extracted locally): 5,277 — **every in-hand bank is fully decoded**;
there is no "in hand but not decoded" remainder. Landed in the repo: 97.

### Reversals: the biggest identified hole

`reversals.clips` holds **2,432 distinct clips, of which 221 (9.1%) are
identified** — via hash-twins: the same clip hash also appears in a MotionArea
bank, which carries the header motion ID (174 twins in the catalog + decode
overlap). The other **2,211 have no header motion ID and no name** (SDB
outer-encrypted). They are real reversal animations, parsed and counted, but
unattributed to any move. Closing this needs the SDB outer decrypt or
content-based motion matching — a decode problem, not a file problem.

### CaeAdvanced: fully resolved to names

All **80 CaeAdvanced .clips files are parsed** (1,040 records, 707 distinct
hashes), and **707/707 resolve to .adefs clip names** via FNV-1a-64
(`6185_a_00_m`, `6185_00_r47`, `…_facial`, …). These are entrance/CAW-advanced
sets; they carry no motion ID by design, so they never join to a CAM move —
that is expected, not a gap.

## 4. What is blocked, and why

1. **Extraction-gated (the big one).** 350 of 393 MotionArea files and 40 of 41
   other animbank files are catalogued but unextracted. This gates conversion
   of the 5,890 parsed-but-unextracted clips AND mapping of the ~62k–73k
   unparsed clips (§5). Needs the VM unarc/Wine pipeline + disk headroom
   (VM ~12G free; a bf01 re-extract needs a ~7GB gate). This is a pull job,
   not a decode problem.
2. **Reversals identity (2,211 clips).** File parsed; names unknown (SDB outer
   encryption); no header motion IDs. Needs SDB outer decrypt or
   content-based matching.
3. **TBD/unnamed motions (1,375).** Clips mapped by motion ID; no display name
   anywhere in hand. Same SDB root cause as (2).
4. **Sentinel moves (927 library moves).** No MotionArea file by construction;
   resolvable only once the animbank files / reversals are attributed.
5. **NOT blocked on Tier 4 / DODI.** All 393 MotionArea files live in
   bf01/bf03 (proven: MotionAreaData names exactly 393, all present in the
   bf01/bf03 catalogs). The unmapped Tier 4 CAKs are documented as
   textures/models. The 15th CAK (Patch 1.10, ~4 GiB, uncatalogued) may add
   clips — the census covers v1.06's 14 CAKs as catalogued.

## 5. Full-bank estimate: ~74,000–84,000 distinct clips

| Component | Estimate | Basis |
|---|---|---|
| MotionArea (393 files) | **~43,000** | Bytes-scaled 44,219 and per-motion 42,768 — two methods agree within 3.4% |
| Other animbanks (41 files) | ~28,000–37,000 | Scaled at the MA rate (19.6 KB/record) and the reversals rate (25.6 KB/record); 0/41 parsed — roughest figure, includes facial/camera/crowd clips |
| CaeAdvanced (80 files) | 707 | Actual — fully parsed |
| reversals.clips | 2,432 | Actual — fully parsed |
| **Total** | **~74,000–84,000** | |
| Parsed in hand | 11,372 | ~14–15% of the estimated bank |

This is an **estimate, not a count**: bytes/record varies across banks and
variant counts vary per motion (one motion has 95 clip variants). The exact
total requires extracting all 393 MotionArea + 41 animbank files.

## 6. Joins verified by this lane

- **FNV-1a-64 path hash (lane (f)'s key): 799/799** `.clips` catalog entries
  verify — `fnv1a64(lowercased catalog path) == catalog hash`.
- **CaeAdvanced name join: 1,040/1,040 records, 707/707 distinct hashes**
  resolve to `.adefs` clip names via FNV-1a-64.
- **MotionArea census: 393/393 files** in bf01/bf03, matching MotionAreaData's
  393 areas exactly (ranges tile motion IDs 0–65534 with no gaps).
- **Decode/catalog agreement: 3,396/3,447** overlapping hashes agree on motion
  ID; all 51 disagreements are `reversals.clips` records (catalog 65535,
  decode-report carries the real motion from the MotionArea twin) — the
  hash-twin join, working as designed.
- **Character names:** 533/673 moveset charIds named via the character
  assembly table (#325); 140 charIds remain unnamed (assembly covers 567
  characters; movesets include CAW/test slots).

## 7. Files

| File | Rows | What it is |
|---|---|---|
| `assets/moves/2k26/animit-move-map.json` | 8,321 | One row per library move: name, motion ID, clip file + status, clip hashes, slots, signature chars, preview equivalent, confidence |
| `assets/moves/2k26/animit-motion-map.json` | 8,459 | One row per motion ID: CAM + nonmove, incl. the 1,375 TBD/unnamed motions with no library entry |
| `assets/moves/2k26/animit-clip-map.json` | 11,372 | One row per distinct clip hash: files, motion, move name, class, in-hand/decoded/landed, convertible verdict + block reason — **lane (c)'s conversion input** |
| `assets/moves/2k26/animit-move-slots.json` | 156,905 assignments | motion_id → [[charId, slot], …] full assignment index |
| `assets/moves/2k26/animit-coverage.json` | — | Machine-readable version of this report's numbers |
| `tools/moves/build_animit_map.py` | — | The builder (inputs: working-game fetch/ + lane (c) staging + lane (f) stage + preview-clips/maps + library.json) |

Confidence values (`animit-move-map.json`): `confirmed` = named motion + clip
file known in the catalogs; `partial` = clip file known but the motion is
TBD/unnamed (occurs only in the motion map — every library move is named by
construction); `unmapped` = no MotionArea clip file (sentinel / out-of-range).

Convertible values (`animit-clip-map.json`): `yes` = decoded skeleton, convert
now; `partial` = partial decode (lane (c)); `pending` = bank in hand, not yet
decoded on this copy (currently 0 — everything in hand is decoded); `no` +
`block_reason` = why not.
