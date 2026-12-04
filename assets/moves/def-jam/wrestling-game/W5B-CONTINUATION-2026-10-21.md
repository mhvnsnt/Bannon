# W5b continuation state — Def Jam untouched archives + motion census (2026-10-21)

## Status: BLOCKED — archive.org item node still down; all IA-independent prep done

The W5a outage has NOT recovered. W5b probe evidence (all timestamps UTC):
- 15:30 metadata: HTTP 000 (timeout). CDN dn721808.ca.archive.org range: HTTP 500 (170B HTML page).
- ~15:32 ONE byte-exact success via the archive.org/download redirector: 160B range at
  ISO offset 32768 returned the PVD with `CD001` at the correct offset — the item and the
  range pipeline are valid; the node is intermittent, not gone.
- 15:34–15:38 rotating retry loop (probe2.log): endpoint A rc52 empty replies,
  endpoint B HTTP 500 — 0/16.
- 15:41–16:25 seize-window loop: 36 probes at ~72s intervals, endpoint A, ALL rc52/HTTP 000.
- 16:26 closing probes: A HTTP 000, B HTTP 500, metadata HTTP 000.

## IA-independent work completed in W5b
- Motion repo baselines VERIFIED on wrestling-game main (gh contents API):
  `motion/wres` = 423 files, `motion/base00` = 3 (base00.mnl/.ord/.orl),
  `motion/blazin` = 329. Census completion is now defined as: BIGF table (count +
  name/size) diffed against these dirs — extraction itself already sits on main
  from the 2026-10-13 lane.
- Extraction manifest for chunk 1 (912 entries): `W5B-EXTRACTION-MANIFEST.json`
  (per-archive entry counts from REMAINDER.json; entry0 + motion LBAs; LBA/size for
  chunk-1 archives to be filled by the ISO walk in the same live window).
- Converter batch plan: `W5B-CONVERTER-BATCH-PLAN.md` (groups G1 42 / G2 217 / G3 653;
  converter applies to EAGL .o parts only; other entries cataloged raw with honest status).
- Tools (in `tools/` here): `ia_fetch.py` (status-checked rotating range fetcher —
  rejects HTTP-500 HTML pages by status code, a bug caught in W5b probe 1),
  `seize_window.py` (probe loop that seizes ISO walk + entry0 bins + motion tables in
  the first live window), `extract_chunk.py` (per-archive sliced range fetch → BIGF
  extract → manifest; never stages the full ISO).

## Exact pickup (run in order, first live IA window)
1. `tools/seize_window.py` → writes iso_walk.json, entry0_*.bin (V2CP_1 LBA 1721502,
   V2CP_2 1771006, V2CP_3 1810795, V2IP 2002698, V2BG 1943736), motion tables
   (WRES_ALL LBA 1968777, BASE00 2001515, BLAZIN 2000109) into w5b/out.
2. Parse entry0 names from the bins (name sits after the 4-byte anomaly field) and
   settle against the by-elimination candidates in REMAINDER.json.
3. Diff motion tables vs the repo baselines above → motion census complete.
4. Chunk-1 extraction per manifest groups G1→G3 via `extract_chunk.py`
   (store → verify → clear per archive; log clears in
   ~/workspace/agent-ops/disk-cleanup-log.md), then J4 converter
   (western-heart customization/tools/convert_defjam_o.py) per batch plan,
   catalogs extended 1:1, one PR per group in instruction-gate format.
