# G17 Small Tables — Decoded (2026-11-29)

**Files (already local):** `~/workspace/moveset-library-2k/work/vm-data/`
**Dumper:** `jsfb_dump_fixed.py` (copy of
`bannon-full-2k26-pull/data-code/tools/jsfb_dump.py` with the root-vector
validation fix — see below). Outputs in `g17-out/`.

## The crash — fixed

`jsfb_dump.py dump CAMoveSet_Blocker.jsfb` crashed with
`struct.error: unpack_from requires a buffer of at least 3043148910 bytes …
at offset 3043148906 (actual buffer size is 272)`.

**Root cause:** `dump_file` assumed field 0 of the root table is always a
vector of records and dereferenced it unchecked:
`vec = vec_pos + u32(d, vec_pos)`. In CAMoveSet_Blocker the root table is a
**single record, not a vector of records** — field 0 is a scalar hash
`0xB562C45A` (3043148890), not a uoffset. So `vec = 16 + 3043148890` and the
read went out of bounds. (`read_field` already validates vectors this way;
`dump_file`/`survey_file` did not.)

**Fix (`jsfb_dump_fixed.py`):** added `root_vector(d, root_off, offs)` —
returns `(count, vec)` only if field 0 is a valid vector of tables (target
in bounds, `0 < count <= 100000`, elements resolve to sane vtables, first
two elements checked). Otherwise `dump_file`/`survey_file` fall back to
dumping the root table itself. The fix should be ported back to
`bannon-full-2k26-pull/data-code/tools/jsfb_dump.py`.

## CAMoveSet_Blocker.jsfb (272 bytes, file_id `Game`) — single root table

The root is ONE record (no record vector). Decoded:

| field | value |
|---|---|
| f0 | `3043148890` (0xB562C45A) — hash, likely the blocked move/set id |
| f1 | null |
| f2 | vector of 1 table: f0 `2930883785` (0xAEB1BCC9, hash), f1 null, f2 `156`, f3 vector of 2 tables, f4/f5 null, f6 vec_scalars `[15]` |
| f3 | vector of 1 table: f0 null, f1 `16`, f2 vec_scalars `[33554432, 1, 24, 1179648, 262164, 524288]` |
| f4, f5 | null |
| f6 | vec_scalars `[15]` |

f2's nested f3 holds two tables: the first has f1 `1` and an f2 vector of 9
elements (partially decoded — one element is three `1.0` floats, the rest hit
`vec-table-err`, so that nested vector is not cleanly a vector of tables);
the second has f1 `8` and an f2 vec_scalars of 6 u32s
`[2217152359, 2389157351, 655360, 14, 524294, 10]`.

**Semantics (best reading):** a single blocker entry — one move/set (hash
0xB562C45A) blocked, with a nested payload (hash 0xAEB1BCC9, scalar 156, two
sub-records keyed 1 and 8, and the trailing `[15]` / `[33554432, 1, 24,
1179648, 262164, 524288]` scalar lists). Which move the hashes name is
unresolved — the hashes are not in the decoded CAM/move-name tables in hand.
The nested f2 vector's partial decode is the one loose end; it may be a
vector of a different element type (not tables).

## MoveSetPatch.jsfb (536 bytes, file_id `Move`) — 9 records

Each record: f0 = an id, f1 = a slot/small int, f2 = the patch payload.

| idx | f0 | f1 | f2 |
|---|---|---|---|
| 0 | 630 | 15 | vector of tables (partial: values 50782, plus `vec-table-err` tail) |
| 1 | 368 | 258 | vector of tables (partial: 16720, 16706, plus err tail) |
| 2 | 109 | 33 | table { f0: table { f0: 40002 }, f1: table { f0: 50236 } } |
| 3 | 271 | 33 | same payload (40002 / 50236) |
| 4 | 958 | 33 | same payload (40002 / 50236) |
| 5 | 109 | 34 | same payload (40002 / 50236) |
| 6 | 271 | 34 | same payload (40002 / 50236) |
| 7 | 958 | 34 | same payload (40002 / 50236) |
| 8 | null | 181 | table { f0: vec_scalars 8×u32 `[28462, 4294967010, 2229182, 4, 4294967056, 16, 4, 4294966978]`, f1: table { f0: 45272 } } |

**Semantics:** a patch table — records 2–7 are a clean 3×2 grid: moves
**109, 271, 958** at slots **33 and 34** all patched to the same pair
(**40002 / 50236**). That is a deliberate override (six records, one payload),
most plausibly replacing a move pair at two slots for three movesets (or
three characters). Records 0–1 use the vector form instead of the nested-table
form and decode only partially (their vectors' tails hit `vec-table-err`,
same classification looseness as the Blocker's nested vector). Record 8 is a
different shape (null id, slot 181, an 8-u32 scalar list + a 45272 value).

## InvalidMovesetMoves.jsfb (56 bytes, file_id `Inva`) — 1 record

A single record with one field: f0 = `7912694156743218062` (u64,
0x6DD7… — one 64-bit hash). The sweep's "single hash" is confirmed: this file
is exactly one invalid-moveset-move hash, not a list. Which move it names is
unresolved (hash not in the decoded tables in hand).

## Status
- G17 is **decoded as far as the schema-free dumper can take it**. The three
  files' structures and all scalar values are captured in `g17-out/*.dump.json`.
- Loose ends (same root cause in two files): nested vectors whose tails hit
  `vec-table-err` — the dumper's vector-of-tables classification is too eager
  for those fields; they may be vectors of a different element type. A
  schema-aware pass (or a FlatBuffers schema recovered from the game) would
  settle them. The hash→move-name resolution for 0xB562C45A, 0xAEB1BCC9 and
  the u64 7912694156743218062 is also open — the hashes are not in
  `cam_moves.json` or the decoded CAM tables in hand.
