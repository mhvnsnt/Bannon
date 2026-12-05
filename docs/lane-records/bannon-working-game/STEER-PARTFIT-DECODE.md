# STEER — Part-Fit Decode (for the working-game coordinator)

**From:** part-fit decode lane (bannon-partfit-decode), 2026-11-23 ~07:00 EST
**Full report:** `~/workspace/bannon-partfit-decode/REPORT.md`
**Basis:** Mars authorized do-it-ourselves decode 2026-11-23 06:17 (no existing public answer to the runtime part-fit question). Strings-only on the exe; no decompilation, no downloads.

## What you can port NOW (data is decoded and on disk)

1. **The fit weight grid — `CASBodyAdjustments`.** 8,850 rows: (source body, region 2–11, target body) → weight float. Source/target are BODY_TYPE partIds (proven). Rows: `~/workspace/bannon-partfit-decode/tables/CASBodyAdjustments.rows.json`. Key it by f2 index as-is — the f2→region-name mapping is still unknown (§12.2 in the report), but the grid works indexed by number. f4 = 1.0 in 7,613 rows; the other 1,237 carry the real per-region scaling (0.2–0.99).
2. **The 12 morph-region keys.** Opaque u32s mapped to regions via the CasGlobalData registry (report §3.4 — copy the table from there). Use them as region IDs for the morph system; their hash function is unknown and doesn't matter.
3. **The coexistence rules — `CorrelationControl`.** 110 groups (103 named + 7 rule-records), 2 conflict domains (mask `0xFF00` = body, `0xFF0000` = head/cover) × 16 layers (0–15). Port as the which-parts-hide-each-other rules. Names + vectors are decoded in the report (§7); re-derive from `~/workspace/bannon-2k26-caw/vm-data/bakedfile02-CAS/CorrelationControl.jsfb` with `analyze8.py`/`analyze9.py` in the workdir if you need the machine-readable form.
4. **The body-texture registry — CasGlobalData group 2.** 64 body texture paths (per-part detailzones/dm/mask1/muscle/nrm/translucency). Pairs: `tables/CasGlobalData.pairs.json`.
5. **The hash scheme: `FNV-1a-64(lowercase full path)`.** Verified 200/200 + 3/3 CAS paths. Any jtable u64 can now be resolved to a file path once the owning CAK's catalog exists. This is project-wide infrastructure, not just this lane — use it wherever a u64 needs a name.

## What is still unknown (do NOT re-derive; these need new data)

- **Per-vertex morph geometry.** The Body_Morph pointer files hold 20 asset-hash u32s per region, not geometry. The morph targets live in the body `.mcd` files as Havok blend-shape channels. **Keep Bannon's procedural morph/fit (morph_torso.py etc.) as the interim** — do not block the creator on this.
- **The f2→region-name mapping** (which of the 10 BODYADJUSTMENT regions is f2=2, 3, …). The report's §4 f4-profile table is the fingerprint for identifying it later.
- **The aux u64s** (per-part asset hashes, 72,793 distinct) don't resolve against bf01/bf03 catalogs — they need the **bakedfile02 catalog** (not yet built). Whoever builds it: re-run the intersection in `analyze5.py` §2.
- **11 jtables not in hand** (named in report §2): `STITCH`, `FULLBODY_BLEND`, `BODY`, `HEAD` are the highest-value for fit. They live in unextracted CAKs; extract once the DODI copy / Oracle expansion lands. Exact paths: `CAS/jtables/<NAME>.jsfb`.
- **Runtime per-vertex fit math** (`CCasTaskFitting` in the exe) — strings-only scope; targeted disassembly needs Mars's explicit authorization and is probably unnecessary if the data port works.

## Do not redo

- `decode_jtables.py` was already run 2026-11-21 (PR #224) — reuse `~/workspace/bannon-decrypted/jtable-run/`, don't re-run the base decode.
- The part-swap report's four pillars stand; this lane decoded the tables behind pillars 2–4 and corrected 7 specific errors (report §11 — notably CASBodySetDefinitions is 93 records not 2, and the category "packed ints" were read artifacts).
- The exe strings pass is done (820 matches in `exe-strings/fit-strings.txt`); the 15 MB full dump was deleted to save disk.

## Suggested order for the coordinator

1. Port the adjustments grid + region keys + correlation groups into the creator data (all on disk, no new extraction needed).
2. Commission the bakedfile02 catalog (unblocks aux-u64 resolution + the 27 CasGlobalData misses).
3. Commission the body-`.mcd` blend-shape decode (unblocks real morph geometry + the BodyMorphTypes hash mapping).
4. Extract the 11 missing jtables when the DODI copy lands (STITCH + FULLBODY_BLEND first).
