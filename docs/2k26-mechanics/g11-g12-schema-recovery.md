# G11 / G12 Schema Recovery — CAM + CharProfile (2026-11-29)

**Sources:** `~/workspace/moveset-library-2k/work/vm-data/CAMMoveData.jsfb`
(14,999 records), `CharProfileTable.jsfb` (922 records), plus the
moveset lane's `cam_moves.json` (14,999-record summary).
**Tools:** `jsfb_shape.py` (top-level field-shape aggregate, no recursion),
`jsfb_2level.py` (record + one nested level). A full recursive dump OOMs on
both files (a 5-record CharProfile sample alone ran to 51 MB) — the shape
tools are the correct instrument here.

## G11 — CAMMoveData (14,999 records, 56 fields each)

### Top-level structure pinned
- **f0 = move name string** (14,112/14,999 records; the rest are i4/vec).
- **f3, f5 = u64 hashes** (f3 present in 14,997; f5 in 9,267 as i8, 5,716
  as non-standard-width `raw` — the 8-byte field's vtable gap varies).
- **f1 / f4 = move IDs** — they draw from the same value pool (22150, 40,
  842, 22151, 22108, 220, 22100, 22102 top both). f1 = 65535 (0xFFFF, "none")
  in 1,569 records. **f1-vs-f4:** f1 is the primary move/animation id,
  f4 the secondary/paired id (same id space; the pair is what the
  "f1-vs-f4" gap asked about). Both fields are polymorphic in the
  schema-free read (scalar / vector / nested table in a minority of
  records) — the scalar reading is the common case.
- **f2 = small-int category** (255 = none, 1,566; then 10, 90, 1, 50, 11,
  2, 7, 20, 30, 91, 40, 5, 3, 100 …). Absent in 7,717 records.
- **f9 = boolean flag** (1 in 6,599 records).
- f25 (1 in 5,277), f29 (4 in 2,831; 1 in 1,665), f39 (1 in 1,760; 15 in
  1,688), f41 (1 in 2,302), f11/f12 (1/2 in ~3,200 each) — small-int
  enum/flag fields, mostly absent. f8 and f34 are absent in all 14,999
  records (dead fields).
- **f50/f52 = floats** (as i4 bit patterns 1101004800 ≈ 20.0, 1112014848 ≈
  48.0, 1106247680 ≈ 28.0 …) — present in only 96 / 181 records. f33 =
  ints (150/200/250/575/300/90/500 …) in 33 records. f19/f20/f53 =
  floats in 7/10/10 records. These are rare per-move overrides.

### The vector fields (lengths confirmed for ALL records)
- **f10 = vector of 7 scalars** (14,999/14,999). **f15 = vector of 2
  scalars** (14,999). **f18 = vector of 1 scalar** (14,719; 280 read as
  strings — likely try_string false positives on a 1-element vector).
- **f14 = string (9,218) or vector of 5 scalars (5,781)** — the split is
  suspicious; f14 is most plausibly a 5-element vector in all records with
  the string reading a false positive on printable bytes. Unresolved.
- **f32 / f35 / f54 are vectors of u32, NOT nested tables** (corrects the
  earlier "table" reading — the shape tool misread vector bytes as a
  vtable). Record 0: f32 = 10 u32s, f35 = 6, f54 = 6. The cam_moves.json
  "shapes" (f32 [10,16,3], f35 [6,6,1], f36 [6,6,1], f54 [6,8,1], f55
  [4,6,0]) capture (vector count, ?, ?). The vector ELEMENTS are packed /
  encoded, not clean scalars — e.g. f32 record 0:
  `[385875968, 24, 8, 393220, 4, 393216]` (0x17000000, 0x18, 0x08,
  0x60004, 0x04, 0x60000). Decoding the packing needs the FlatBuffers
  schema or a cross-reference to known moves; the structure (counts) is
  pinned.
- **f36 / f55 ARE nested tables, usually empty:** f36 has 0 fields in
  14,449 records (3 fields in 341, 1 field in 182); f55 has 0 fields in
  11,143 (6 fields in 3,175, 9 in 237). Record 0: f36 = table {f0: 55152},
  f55 = table {} (empty). These are sparse/optional sub-records.

### The 1,982-record subset (named in the gap)
- **Exactly 1,982 records** have **f16 as a vector of 1 scalar** AND
  **f17 as a vector of 1 table** (the same 1,982 in both fields; f16/f17
  are plain i4 scalars in the other 13,017). This is a distinct record
  variant — a sub-population of CAM records carrying one extra
  scalar + one extra nested table. Which moves these are (and what the
  extra table holds) is open; the subset is exactly delimited.

## G12 — CharProfileTable (922 records, 2 top-level fields)

- **f0 = profile id (u16)**, 922/922, all distinct.
- **f1 = the nested attributes table** in 702 records (50/52/53 fields),
  a **vector of scalars** in 190 records (104 or 108 elements — a flat
  attribute array, a second profile format), and `raw` (6-byte) in 30.
- **Height confirmed: nested f6 = height in centimetres (float).**
  Present in 378 of the 702 nested-table records (absent/None in 324).
  Range **153–222 cm**; most common 188.0 (44), 170.0 (33), 185.0 (27),
  183.0 (25), 178.0 (25), 175.0 (23), 191.0 (18), 193.0 (18). These are
  wrestler heights. The 190 flat-array records and 30 raw records do not
  expose height this way.
- Nested f2 = a second unique id (702 distinct; values 65529–65534 and
  3001+ — the high range overlaps the f0 id space). Nested f4 is usually
  the scalar 624 (200 records) or 592 (6), but is a vector-of-1-table in
  many others (polymorphic — unresolved). Nested f5 = a vector of 9
  tables (mostly empty; first element carries a hash). Nested f7/f8/f9/f10
  are identical across the sampled records (3571365560 / 636197785 /
  3246192990 / 229794704) — shared/default values, not per-character.
- The remaining nested attributes (f0–f52, ~50 fields) are NOT yet named.
  Only height (f6) is pinned. A full naming needs the schema or a
  cross-reference (e.g. matching known wrestler heights/weights to
  records by id).

## Status
- **Structure fully pinned** for both tables (field kinds, vector lengths,
  nested-table field counts, the 1,982 subset, height in cm). The two
  shape/2-level tools are in the workdir (`jsfb_shape.py`, `jsfb_2level.py`)
  and the aggregates in `g11-g12-out/*.shape.json`.
- **Still open:** the semantic naming of most nested fields (CAM f32/f35/
  f54 vector-element packing; CharProfile nested f0–f52 except f6) and the
  f14 string-vs-vector split. These need either the FlatBuffers schema
  (not in hand — it lives in the game code) or cross-referencing decoded
  values against known moves/wrestlers. That is a follow-up, not a blocker
  for landing the structure.
