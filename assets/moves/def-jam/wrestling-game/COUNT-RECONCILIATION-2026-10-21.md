# Def Jam: Fight for NY — Count Reconciliation (2026-10-21)

**Lane:** gap-closure W5a (owner GO 2026-10-21 08:19 CDT: extract ALL remaining
Def Jam parts). **Game:** Def Jam: Fight for NY (PS2, **SLUS_210.04** — the
`SLUS-20946` in the dispatch brief is a different disc; every on-disc source
uses 210.04). **Source:** Internet Archive item
`slus-210.04.-def-jam-fight-for-ny`, ISO 4,694,573,056 bytes (metadata API
verified 2026-10-21).

## Verdict

**There are no 19,736 unextracted CAW parts. The 22,360 figure is a counting
bug in the index, and the extraction it was compared against is complete.**
The gap-closure order's premise (22,360 − 2,624 = 19,736 remaining) compares a
duplicated index against a subset count. Item by item:

| Number | What it actually counts | Source |
|---|---|---|
| **22,360** | Rows in `western-heart` `customization/parts/defjam/PARTS-INDEX.json` — but only **344 unique part_ids, each repeated exactly 65 times** (344 × 65 = 22,360; consecutive 344-row blocks are identical). Counts `.o` files only, codes 110/111/112/113 only. | Direct parse of the index file on main, 2026-10-21 |
| **7,948** | **All files** in `wrestling-game` `teardown/def-jam-fight-for-ny/models/caw-parts/`: 5,319 `.ssh` textures + 2,624 `.o` parts + 5 `.xml`. | Git tree census of `mhvnsnt/wrestling-game` main (9,846 entries, not truncated) |
| **2,624** | The `.o` subset of the 7,948 — the J4 converter's census scope (`western-heart` PR #411, `customization/parts-converted/defjam/CATALOG.json`: 1,201 converted / 654 compiled_variant / 767 no_valid_refpack_record / 2 pose_palette_only / 0 errors). The catalog's id set is **exactly** the 2,624 `.o` filenames on disk (verified both directions). | J4 catalog vs git tree |

And the disc itself, censused 2026-10-21 by surgical Range reads of every
BIGF entry table (tool: `tools/iso_range_census.py` in this directory's repo
folder; ISO tree: 127 files, LBAs cross-match `tools/resilient_fetch.py`
exactly):

| Archive | Disc entries | In wrestling-game | Missing names |
|---|---|---|---|
| `ASSETS/V2CP_0..3.VIV` (CAW) | **7,960** | **7,948 files** | **0** (delta = duplicates, below) |
| `ASSETS/V2IP.VIV` (fighters) | 234 | 234 | 0 |
| `ASSETS/V2BG.VIV` (venues) | 858 | 858 | 0 |

CAW delta accounting: 7,960 disc entries − 7,948 files = 12, of which **11 are
duplicate entries** (same name, same size — `cp_def0/1/2.xml` in both
V2CP_0 and V2CP_3, `createplayer_parts.xml` in V2CP_0+V2CP_3, seven
`V2CP_141_*_C1.o` listed twice inside V2CP_3) that collapse to one file each
in the flat extraction dir. The last 1 sits inside the entry0 accounting
(one name per archive is stored behind the BIGF entry0 4-byte field; five of
the six are accounted for by elimination, one — `createplayer_parts.xml` —
is hex-proven). Full itemization: `REMAINDER.json` next to this doc.
No (name, size) pair on the disc disagrees with the file in wrestling-game.

The index's 344 unique parts are a **subset** of what's extracted: all 344
are present in wrestling-game, and the extracted `.o` set spans the wider
taxonomy (codes 110–581 + 2 templates) that the index never covered
(2,280 extracted `.o` files have no index row at all). The corrected index
(total_parts 2,624, one row per extracted `.o`) is PR'd to western-heart
with this reconciliation.

## Pipeline proof (before the source outage)

- Metadata API: item `slus-210.04.-def-jam-fight-for-ny`, ISO size
  4,694,573,056 ✓ (matches TEARDOWN.md).
- Range fetch of sector 16 parses as ISO9660 PVD (`CD001`, volume
  2,292,272 sectors × 2048 = 4,694,573,056 ✓); root dir at LBA 261 ✓
  (matches the J4 spec §7.1 note independently).
- **Byte proof:** `V2CP_532_0001_C_F.o` re-fetched from the disc
  (V2CP_0.VIV, LBA 1716969 per `resilient_fetch.py`, entry offset from the
  BIGF table) — SHA-256
  `82af98b20427bafb1cbae493b83820ce9fd226167eeb933370baaa667b870824`
  (1,693 bytes), **byte-identical** to the copy in wrestling-game.
- The full-table census ran over the same Range pipeline (78 archives
  censused; tables for the motion family and a few audio/cinema archives
  errored on server drops and are listed as census-pending in
  `REMAINDER.json`).

## The TRUE remainder

Not CAW parts — the parts extraction is done. What was never extracted is
the rest of the disc: **78 untouched BIGF archives** (cinema/cutscene
packs, `SHOPS.VIV` shop data, `V2TA`/`V2WP`/`V2CM` model packs, the
`_CIN` model variants, audio, screens, motion-table re-verification) —
itemized with entry counts in `REMAINDER.json`. Per TEARDOWN.md, audio
(1.65GB) and FMV were documented-but-deferred by design; the
parts-relevant chunk 1 (≈912 entries: SHOPS, V2TA, V2WP, V2CM, PROPS,
TROPHIES, FEPOSES, V2GA, BLINGFX, DECALFX, V2IP_CIN, V2BG_CIN) is queued
first in the chunk plan.

## Blocker (2026-10-21, after the census)

The archive.org item node began failing mid-lane: HTTP 500 from the CDN
node (`dn721808.ca.archive.org`) and empty replies (curl rc=52) from
`archive.org/download`, on both hosts, after ~1 hour of census traffic.
Chunk-1 extraction and the 5 remaining entry0 header reads (160-byte
fetches, offsets in `REMAINDER.json`) wait on the node recovering; the
continuation state is in checkpoint `gap-closure-w5-defjam.json`.
Nothing was killed or left half-written: the census is complete for every
parts-relevant archive, and every number above comes from tool output
(the git tree, the index file itself, the BIGF tables, or a hash).
