# fg-02.bin / bakedfile56 diagnostic note — 2026-11-20

**Question:** is fg-02.bin corrupt, or does bakedfile56 fail under Wine for another reason?
**Status: SOLVED + VERIFIED — fg-02 `t` test PASSES (exit 0, 2026-11-20 ~03:37 UTC).**
**Lane:** sourcing-2k25-2k26 · **VM:** bannon-oracle-vm (132.145.194.139)

## VERIFICATION — PASSED (2026-11-20 ~03:37 UTC)
The `t` test with the fixed arc.ini (launched 02:01 UTC, log
`/tmp/unarc-fg02-verify.log`, preserved from /dev/shm):
```
"total", 26568, 2089353039, ""
"filename", 12285, -2241731, "bakedfile56.cak"
"filename", 12256, -33143700, "bakedfile57.cak"
"filename", 5192, 1150215344, "bakedfile90.cak"
test exit: 0
```
All 3 files, exit 0, no errors. fg-02's file order is confirmed alphabetical
(56, 57, 90) and the sizes match the report's estimates (57 = 12.85 GB,
90 = 5.45 GB). Runtime ~1 hr 36 min — bzip3 single-threaded at ~4–5 MB/s under
Wine is the bottleneck (93% of one core for the whole run). The srep spill
redirect to /dev/shm was precautionary and correct (2 freearc tmp dirs were
created but stayed empty — srep held its 2.5 GB window in RAM). Temp dir
restored afterwards; slice files cleaned from /dev/shm; arc.ini backup at
`/dev/shm/arc.ini.bak`.
**Parallel-decode speedup TESTED + RULED OUT (03:40 UTC):** `bzip3 -dc -j 4` on
the 32 MB slice failed immediately (exit 1, 0 bytes, "Error: Corrupt file",
0.79 s) while plain `-dc` decoded the full slice. bzip3's parallel decode
needs seekable input and does not work in stdin/stdout pipe mode (a bzip3
design limit, not a Wine issue) — so the FreeArc pipeline cannot parallelize
this stage via arc.ini. fg-02 `t`/`x` passes stay ~1.5–2 hr. A future native
pipeline (Linux bzip3 + srep on the extracted solid block, bypassing Wine)
could go faster but is a separate engineering task for the lane.

## ROOT CAUSE (2026-11-20 ~01:45 UTC) — arc.ini passes an invalid arg to bzip3
**fg-02.bin is NOT corrupt** (MD5 exact match, see §1). bakedfile56's chain is
`srep:m3f:l256+bz3` (see §2) — decompression starts with **bzip3**. The live
arc.ini's bz3 section reads:
```
[External compressor:bz3s,bz3]
unpackcmd = bzip3.exe -dc -j fgrplc - - <stdin> <stdout>
```
This bzip3.exe is STOCK iczelia/bzip3, whose `-j N, --jobs=N` takes a NUMBER
(verified via `--help` under Wine, exit 0). `-j fgrplc` is rejected:
**`bzip3: invalid amount of jobs: fgrplc`**, exit 1, ZERO bytes out — so FreeArc
reports `ERROR: archive data corrupted (decompression fails)` on file 1, every
time, byte-identically. The data was never the problem; the first decompressor
in the chain never even started.
**Proof both stages work with correct args (slice tests, output to /dev/shm):**
- bzip3 WITHOUT `-j fgrplc` (plain `-dc`): decoded the full 32 MB slice to a
  valid srep stream (`SREP` magic at offset 4). Exit 1 only because the slice
  is truncated mid-stream ("Error: Corrupt file" — expected).
- stock srep64.exe `-d` on that output: produced 25,165,824 bytes starting with
  `FDIR` — real bakedfile56.cak content. Exit 4 only from the truncated input
  ("unexpected end of file" — expected).
**FIX (exact):** in `~/.wine/drive_c/arc.ini`, change the bz3 unpackcmd to
`bzip3.exe -dc - - <stdin> <stdout>` (drop `-j fgrplc`). Also fix the staging
copy in `/data/2k/tools/wine-tools/arc.ini` (and `fg-setup/arc.ini` if present)
so a re-copy doesn't resurrect the bug. Then re-run the fg-02 `t` test — it
should pass all 3 files (56, 57, 90), exit 0.
**Why it worked on Windows (presumed):** unknown — the shipped bzip3.exe rejects
`-j fgrplc` on any OS, so the real FitGirl installer must use a different
arc.ini at install time (e.g. one written dynamically by the Inno script) than
the copy innoextract recovered. Irrelevant to our pipeline; our arc.ini is fixed
directly.
**Verification RUNNING — fix CONFIRMED WORKING (03:34 UTC), then PASSED (03:37 UTC):**
see the Verification section at the top. Temp spill redirected to /dev/shm
(2 freearc tmp dirs created, 0 bytes — srep held 2.5 GB in RAM); Temp dir
restored after the test; slice files cleaned from /dev/shm.

## Verdicts
- **MD5: fg-02.bin GOOD** — computed `88f21c6727597114842aecaab321ad87`, exactly
  FitGirl's published hash (finished 01:40:34 UTC). Corruption theory DEAD.
- **qB force-recheck COMPLETE 01:58 UTC (confirms MD5):** final pausedDL 99.717%.
  Per-file: fg-01.bin **100%**, fg-02.bin **100%**, fg-03.bin 99.985%,
  fg-04.bin 0% (deleted), setup.exe 80.162%, MD5 files 0% (never downloaded).
  78 bad pieces (of 27,586, 4 MB each), ALL indices 27506–27583 — the region
  holding deleted fg-04 + the MD5 files. fg-03's 99.985% and setup.exe's
  80.162% are boundary-piece artifacts (their bytes share pieces 27506/27583
  with the deleted fg-04), NOT real corruption — fg-03's `t` test passed and
  setup.exe extracted fine via innoextract. Poller v2 log:
  `/dev/shm/qb-recheck-2k26.log`.
- **Method: SOLVED** — fg-02 chain `srep:m3f:l256+bz3` (single solid block, all
  3 files); fg-01 chain `xt3wwe+srep:m3yf+magic2` (passes — so srep/xtool/magic2
  all work under Wine; fg-02's failure is specific to its bz3 outer layer +
  the bad arc.ini arg, NOT to CLS plugins or xtool).
- **wrap64 instrumentation:** NOT needed — the slice tests already isolated the
  failing stage (bzip3's arg parsing, before any data flows). Kept as fallback
  if the verification `t` test still fails.

## Findings so far (verified live)

### 1. Bin location correction
Bins are NOT at `/data/2k/downloads/2k26fg/fg-XX.bin` — they are in the subfolder
`/data/2k/downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]/` (fg-01 61,895,801,021 B;
fg-02 27,859,156,815 B; fg-03 25,617,425,603 B; setup.exe 6,108,730 B). The report's
paths are stale on this point. The `t`-test scripts already use the subfolder path.

### 2. fg-02 `t` log (confirmed, both runs byte-identical, 167 B)
```
"total", 26568, 2089353039, ""
"filename", 12285, -2241731, "bakedfile56.cak"
"error", -11, 0, "ERROR: archive data corrupted (decompression fails)"
test exit: 255
```
bakedfile56: 12,285 MB compressed → 12,882,660,157 B (12.88 GB) uncompressed.
Error code -11, "decompression fails" — the failure happens DURING decompression of
file 1 (no later file is ever listed). fg-02 `l` log confirms exactly 3 files.

### 3. FreeArc structure (verified against the FA wiki + raw bytes)
- Archive = HEADER block (offset 0) + solid blocks + DIRECTORY block + FOOTER block;
  each control block is followed by a LOCAL DESCRIPTOR (`ArC\x01` + 1-byte type +
  NUL-terminated algorithm string + varint sizes + 2× CRC32).
- Header (30 bytes, IDENTICAL in fg-01 and fg-02 — same archiver): `ArC\x01` +
  version bytes + a second `ArC\x01` + type `02` + method string `"storing"` +
  sizes/CRCs. Solid data starts at offset 0x1F (31). (Earlier "0x1E" was off by
  one — the method string is "storing", 7 chars, not "string".)
- Tail (last 16 KB of fg-02): exactly 2 `ArC\x01` — type `06` at filesize-120 and
  type `08` at filesize-30, both method `lzma:mfbt4:d1m` (directory + footer
  descriptors). Same pattern in fg-01/fg-03. Block types confirmed by the
  decompressed footer: 02 = HEADER (method "storing"), 06 = DIRECTORY,
  08 = FOOTER. No other control blocks expected (header + 1 directory + 1
  footer = 3 descriptors total).
- **Directory blocks DECOMPRESSED (probe v3, LZMA1 raw, dict 1M, skip 13 — the
  stream carries a 13-byte LZMA-Alone-style header):**
  - fg-02 (126 B): method **`srep:m3f:l256+bz3`**, files 56/57/90 — ONE solid
    block, all 3 files. Decompression order: bzip3 → srep.
  - fg-01 (376 B): method **`xt3wwe+srep:m3yf+magic2`**, files 00/01/02/03/100/
    50/51/52/60/61/80 — ONE solid block, all 11 files. Decompression order:
    magic2 → srep → xtool. (Confirms the single-solid-block layout the srep
    spill notes implied.)
  - fg-03's directory was NOT recovered (probe filters for "bakedfile"; fg-03
    holds .pck files) — no longer needed.
- The full-file `ArC\x01` scan died with its SSH session (exit 255, ~13.6 min in,
  no hits printed) — NOT re-run: low marginal value now that the tail layout is known.

### 4. bakedfile56's chain is srep + bzip3 (NO CLS plugin, NO xtool)
fg-02 solid data at offset 0x1F starts with `BZ3v1` (bzip3 stream magic) —
consistent with the directory's `srep:m3f:l256+bz3` (bzip3 outermost). fg-01's
first solid block starts `44 48...` (magic2 stream, outermost for fg-01).
The CLS-magic2/lollypop theory is REFUTED for fg-02 (it uses neither); the
failure is the bzip3 stage's bad arc.ini arg (see Root Cause above).
- bakedfile00.cak (kept copy) starts `FDIR` and is NOT stored raw in fg-01
  (fg-01's bytes at the solid-block start differ) — all fg-01 files share the
  one `xt3wwe+srep:m3yf+magic2` solid block.

### 5. Live toolchain (C: drive) — srep fix in place, CLS DLLs present for magic2/lollypop
- `srep64.exe` + `srep64-stock.exe` present; NO `CLS-srep.dll` in C: (fix live).
- `cls-magic2.dll`, `cls-magic2l.dll`, `cls-lollypop.dll` + their `_x64`/`_x86` exes
  ARE in C: — if an inner layer uses magic2/lollypop, the CLS-under-Wine failure
  mode (same as srep's) is still live for those. arc.ini has NO sections for them.
- `bzip3.exe`, `xtool.exe`, `oo2core_9_win64.dll`, `rz-1.03.7-stdio.exe` present.
- Prior wrap logs confirm the pattern: `CLS-srep_x64.wrap.log` = 2× SPAWN
  `CLS-srep_x64-real.exe d - - -idx=00`, EXIT 4294967295 (-1). rz wrap log has a
  SPAWN with no EXIT line (run was killed before it returned).
- No `*-real.exe` files in C: — the prior wrap64 instrumentation was fully
  removed/restored after the fg-04 diagnosis.

### 6. FitGirl's own MD5s (from `MD5/fitgirl-bins.md5` in the torrent content)
- fg-01: `13fdd8b73f8d8debb150a443524073c5`
- fg-02: `88f21c6727597114842aecaab321ad87`
- fg-03: `c8e6e3bd9c76838e5da963397b37279d`
- fg-04: `b646dce5a32db0ef23530eab20a994f7` (bin deleted; hash kept for reference)

### 7. DISK FULL event (2026-11-20 ~01:36 UTC) — blocks extraction, NOT diagnosis
- df at 01:17 UTC: 3.8 GB free (99% used). At ~01:36 UTC a 3 KB script write to
  /tmp failed with `No space left on device` — the disk hit 100% (32K free at
  ~01:42 UTC; inodes fine at 2%). NOT this lane: this lane's writes are KBs of
  logs; recheck/md5sum/scan are reads.
- Cause (call 6, `find` of +50M files modified in 90 min): other lanes —
  Playwright Chromium install (`~/.cache/ms-playwright/chromium-1187`, 460 MB
  + headless shell 304 MB, 01:21) + apt cache refresh (130 MB, 01:21) +
  bannon-capture git repack (two packs, 451 MB + 59 MB, 01:38) = ~1.4 GB
  identified; the rest is smaller files / other lanes' writes in the same
  window. Largest consumers overall: /data/2k 112G, /data/alt-sources 22G,
  actions-runner-bannon/ppp 12G each, bannon-capture 3.4G, sourcing 3.3G.
- Impact: probe v2 never ran (script file was empty); poller v1 died ~01:36
  (its /tmp json writes failed — recheck itself unaffected, now observed by
  poller v2 in /dev/shm); any `t`/wrap64 run needs its srep spill redirected
  to /dev/shm (see Verification plan). NOTHING deleted — read-only task;
  other lanes' dirs untouched. The coordinator must clear space before ANY
  extraction (fg-02's CAKs still need ~15.6 GB free for the 12.9 GB ones even
  once the `t` test passes).

## Recipes on file (for the next agent)
- qB recheck: login (password `/data/2k/qb2k-pw.txt`, strip newline) → POST
  `/api/v2/torrents/recheck` with `hashes=c034bc2a7d567b742041ddb54c95596808708861`
  → poll `/api/v2/torrents/info?hashes=...`; per-file: `/api/v2/torrents/files?hash=...`;
  per-piece states (bad-piece locations): `/api/v2/torrents/pieceStates?hash=...`.
- wrap64 fg-02 run (fallback, only if the verification `t` test still fails):
  rename each candidate exe in C: to `*-real.exe`, copy `tools/wrap64.exe`
  over its name, run the `t` test exactly as `/tmp/unarc-wrap.sh` does but
  with fg-02.bin (log to /dev/shm while the disk is full), read the
  `*.wrap.log` SPAWN/EXIT lines, then RESTORE all real exes. Candidates:
  bzip3.exe, srep64.exe (the only two stages in fg-02's chain).
- Verification `t` run (after the arc.ini fix): back up C: arc.ini; edit the
  bz3 unpackcmd to `bzip3.exe -dc - - <stdin> <stdout>` (same fix in
  `/data/2k/tools/wine-tools/arc.ini`); mkdir `/dev/shm/wine-temp`; move
  `~/.wine/drive_c/users/ubuntu/Temp` aside and symlink it to
  `/dev/shm/wine-temp`; run `timeout 7200 wine unarc_cmd.exe t
  "Z:\data\2k\downloads\2k26fg\WWE 2K26 [FitGirl HV Repack]\fg-02.bin"` with
  output to `/dev/shm/unarc-fg02-verify.log` (nohup + detached); expect all 3
  files + exit 0; restore the Temp dir afterwards.
- Directory parse (no disk writes): read last 16 KB of the bin; descriptors at
  filesize-120 (type 06) and filesize-30 (type 08); brute-force LZMA-decompress
  regions ending at those offsets (FORMAT_RAW LZMA1, dict 1M/8M, lc3/lp0/pb2,
  skips 0/4/5/9/13 — skip 13 = the 13-byte LZMA-Alone-style header) and look
  for `bakedfile` in the output. Probe v3: local
  `lzprobe3.py` in this workdir, copy on the VM at `/dev/shm/lzprobe3.py`.

## Log / artifact paths (VM)
- Recheck poller v2 log: `/dev/shm/qb-recheck-2k26.log` · poller:
  `/dev/shm/qb-recheck-poll2.sh` (v1 log: `/tmp/qb-recheck-2k26.log`, died ~01:36)
- MD5 log: `/tmp/md5-fg02.log` · qB cookie: `/tmp/qb-cookies-diag.txt`
- fg-02 logs: `/tmp/unarc-fg-02.log`, `/tmp/unarc-fg-02-first-run.log`
- Slice-test artifacts (RAM, /dev/shm): `fg02-head.bz3` (32 MB solid head),
  `fg02-head.out` (empty — bad args), `fg02-head.out2` (32 MB srep stream),
  `fg02-head.srepout` (25 MB CAK data), `bzip3-help.log`, `bzip3-slice*.err`,
  `srep-slice.err`, `lzprobe3.py`
- Wrap recipe: `/tmp/unarc-wrap.sh` · `t` recipe: `/tmp/unarc-one.sh`, `/tmp/unarc-mapall.sh`
