# tools/2k22-cak — WWE 2K22 CAK / moveset / string-table tools (Lane 3b)

From-scratch tools written in Lane 3b (unlock-2k26, 2026-12-05) to pull
and read WWE 2K22's files. All are this lane's own fresh code.

- `cak83.py` — FDIR v8.3 CAK reader (catalog + extract).
  `cak83.py <cak> [out-catalog.json]` prints the catalog summary and
  writes the full catalog JSON; `cak83.py <cak> extract <outdir>
  <name-or-substring> [...]` extracts files (Oodle via `oodledec.exe`
  under wine + the pulled `oo2core_9_win64.dll`, else raw). Format
  knowledge came from reading the public CakeTool C# source as text.
  The cloned Bakery repo was NOT built, run, or executed (it tripped an
  execution-risk check); nothing from it is vendored here.
- `oodledec.c` — minimal Oodle decompressor (`OodleLZ_Decompress`),
  built with mingw-w64-gcc, run under wine next to the pulled
  `oo2core_9_win64.dll`.
- `parse_manifest.py` — pure-Python DepotDownloader manifest parser
  (depot file list + sizes).
- `sdb_parse.py` — `.sdb` string-database parser (12-byte records:
  u32 id, u32 offset, u32 length).
- `cam_extract.py` — compact `CAMMoveData.jsfb` extractor (reuses the
  proven `tools/jsfb_dump.py` walker with recursion off): per record,
  f0 name, f1 move id, f3 record hash, f4.
- `cam_join.py` — the corrected 2K22↔2K26 CAMMoveData join (raw-name +
  record-id, f3 normalised to u64). See the addendum §6 for the two
  bugs the first pass had.
- `siblings.py` — numbered-sibling / type-change analysis for the gone
  list, against raw 2K26 CAM names.
- `head.py` — hexdump heads of files (format sniffing).

Data these tools produced (in `docs/unlock-2k26/2k22/`):
`cam22.tsv`, `cam26.tsv`, `cam22-gone.json`,
`depot-1255631-filelist.tsv`, `pulled-files-manifest.md`. Full findings
in `docs/unlock-2k26/lane3b-2k22-addendum.md`.
