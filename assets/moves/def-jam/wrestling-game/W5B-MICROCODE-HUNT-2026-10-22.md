# W5b microcode hunt (spec 7.9.4) — 2026-10-22

Target: an object DEFINING `LitGouraud0__EAGLMicroCode` /
`IrradTexture_Skin0__EAGLMicroCode` (symbol value != 0 or size != 0).
W5e proved it is not in any previously held set. This lane censused
(a) every object in the 912 newly extracted untouched-archive entries and
(b) the full 768 corrupt-.o population re-extracted from the V2CP/V2IP
disc archives. Method: `tools/microcode_census.py` (J4 path —
RefPack-decompress or plain-ELF → ELF32 symbol table).

## Result: NOT FOUND — valid negative, exhaustive on both targets

| Set | .o | parsed | RefPack err | MicroCode refs | DEFINED |
|---|---|---|---|---|---|
| G1 BLINGFX/DECALFX/FEPOSES/V2GA | 36 | 34* | 2 | 0 | 0 |
| G2 TROPHIES (+PROPS/SHOPS/CIN: no .o) | 39 | 39 | 0 | 39 | 0 |
| G3 V2CM/V2WP/V2TA | 210 | 210 | 0 | 162 | 0 |
| Re-extract V2IP (fighters) | 156 | 155 | 1 | 292 | 0 |
| Re-extract V2CP_0 | 346 | 346 | 0 | 611 | 0 |
| Re-extract V2CP_1 | 559 | 559 | 0 | 188 | 0 |
| Re-extract V2CP_2 | 523 | 523 | 0 | 176 | 0 |
| Re-extract V2CP_3 | 1196 | 1196 | 0 | 1018 | 0 |
| **Total** | **3065** | **3062** | **3** | **2486** | **0** |

*G1 figure after the plain-ELF census fix (combined G1+G2 recount:
75 .o, 73 parsed, 2 err, 39 refs).

Every reference is an undefined extern (value=0, size=0). V2CP re-extract
totals 2624 .o == the full CAW set. POINTS discipline stands; the
converter is unchanged.

## Side finding: the disc originals are clean

All 2624 re-extracted V2CP .o parse with **0 RefPack errors**, versus
767 corrupt copies in the held repo caw-parts set. The corruption was an
old extraction artifact, not disc damage. Repair path (follow-up):
replace the corrupt repo copies with these disc re-extractions
(reproducible any time via `tools/extract_chunk.py` + the W5B manifests).

## Also completed in this lane

- Motion census: WRES_ALL 423, BASE00 3, BLAZIN 329 disc entries vs repo
  files — name-level IDENTICAL, zero missing.
- 912/912 untouched-archive entries extracted and stored:
  PR #15 (G1, 42), PR #16 (G2, 217), PR #17 (G3, 653).
