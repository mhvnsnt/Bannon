# 2K26 CAS jtable decoder

Turns WWE 2K26's Create-A-Superstar part tables (`.jsfb` / FlatBuffers)
into Bannon's CAW part data (`src/data/caw2k26-parts.ts`).

## The files

The jtables live in the extracted 2K26 subsets on the Oracle VM
(`/data/2k/extracted/2k26-subsets/`): 50 tables in `bakedfile02/CAS/jtables/`
+ 4 in `bakedfile01/CAS/jtables/` (BODY_TYPE, HEAD_TYPE, CASTextures,
SkinColors). A local copy (131 files, 16 MB, `.dds` textures excluded) was
pulled 2026-11-20 into the lane workdir `vm-data/` — the decode runs
against that copy, not the VM, so it costs no VM disk.

## Approval gate (read first) — CLEARED 2026-11-21

The pulled `.jsfb` files were flagged by an execution-risk check when they
were pulled (2026-11-20). **The gate was cleared 2026-11-21 ~06:49** by
Mars's "keep working on everything / get it all done" directive, which
explicitly named running this decoder. The run happened the same morning;
see `docs/2K26-JTABLE-DECODE.md` for the full record. The decoder only
reads bytes and writes JSON/TS.

## Run order (after approval)

```bash
# 1. Survey — record counts (= part counts) + which field holds names.
#    Writes survey.json; inspect it before going further.
python3 decode_jtables.py survey vm-data survey.json

# 2. Dump — full per-record field dump as JSON (one file per table).
python3 decode_jtables.py dump vm-data dumps/

# 3. Emit — generate the parts module for the game.
#    If the survey shows a table whose name field ISN'T the most-distinct
#    string field, pin it in field-map.json first:
#    { "HAIR": { "nameField": "f0", "idField": "f1" } }
python3 decode_jtables.py emit-ts dumps/ ../../src/data/caw2k26-parts.ts \
    --field-map field-map.json

# 4. Fill in partCount in assets/creation/wwe2k26-caw-catalog.json from
#    caw2k26-parts.ts.counts.json, then commit the generated module +
#    the updated catalog together.
```

## How it works

Every `.jsfb` is a Google FlatBuffers buffer (proven by the moveset lane on
CAMMoveData): u32 root offset, 4-byte file id, root table holding a vector
of record tables. No schema ships with the game, so the survey classifies
each field by following plausible forward uoffsets — string, vector, table,
or scalar — the same `classify_field` approach as
`moveset-library-2k/work/jsfb_stage2.py`.

`emit-ts` skips records named `TBD` or unnamed — they enter as ID-only
entries in a later pass, the same rule the moveset library uses (2K26's
move table is 37% TBD; the CAS tables may be the same).

## What "done" looks like

- `survey.json`: 54 tables, record counts for each (= the part counts).
- `caw2k26-parts.ts`: `CAW2K26_PARTS` with one entry per named part,
  `itemId` built from the category's `idPrefix` in `caw2k26.ts`
  (follows the save-loader prefix rules in `src/data/layers.ts`).
- `wwe2k26-caw-catalog.json`: every `partCount` filled in (no more nulls).
- The Creation Suite's hardcoded placeholder lists (4 hairs, 4 beards,
  8 scars, 4 paints, 3 teeth, 3 masks, 3 headwear, 4 body templates)
  replaced by `caw2k26PartsForCategory(...)` — see
  `src/pages/CreationSuite-2K26-WIRING.md`.

## Run record — 2026-11-21 (gate cleared, see above)

**54/54 jtables decoded, 14,440 parts.** Full record:
`docs/2K26-JTABLE-DECODE.md`. What the run changed about this decoder:

- The jtable root table has THREE fields (f0 = 1-byte flag, f1 = the part
  records, f2 = a same-count auxiliary vector). The original code assumed
  field 0 was the record vector and failed on all 54 tables; `root_vector`
  now scans every root field and picks the richest vector of tables.
- `classify_field` now requires `tgt + 4 <= len(d)` — 4 tables have a
  field pointing within 3 bytes of EOF (BRASSIERE, ELBOW_PADS, TIGHTS,
  UNDERWEAR).
- **The jtables carry NO part names** — the only strings are zero/bitmask
  flag fields. `emit-ts` therefore emits ID-only entries: f0 is the
  game's numeric part id (unique when present, ~82% of records), f13 is
  a 64-bit per-part hash (present + unique on 100%). Real names come
  from the SDB string pass (join on f13). Only CASTextures has real
  names (16 body slot names).
- `emit-ts` now takes `field-map.json` pins per category (`nameField`,
  `idField`, `hashField`); the landed `field-map.json` covers all 54.
  The itemId scheme is `<idPrefix><category lower>_<partId>` (or `h` +
  12 hash chars when f0 is absent) — the category is in the id because
  931 (prefix, partId) pairs collide across categories sharing a prefix.
- The generated module also exports `CAW2K26_PART_HASHES` (itemId →
  full f13 hash hex), the join key for the SDB name pass.
- `partCount` fills apply on top of PR #210 (the catalog and
  `src/data/caw2k26.ts` both live there, not on `muse/web-upgrade`):
  see `caw2k26-parts.ts.counts.json` and the doc.
