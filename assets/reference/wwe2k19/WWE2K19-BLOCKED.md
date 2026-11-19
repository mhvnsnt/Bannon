# WWE 2K19 — BLOCKED: reference only, nothing usable yet

Staged 2026-11-19 by the wrestling full-pull wiring lane. Two YOBJ
character directories + 5 CAW part sets + the full index, from the
western-heart 2K19 teardown (batch 1, Steam app 817130, owner license).
**Nothing here is wired into the game.** Do not present these files as
working models, motion, or CAW parts — they are unconverted extracts.

## What's here

| Path | What it is |
|---|---|
| `extracted/ch/ch10002/`, `extracted/ch/ch10102/` | 2 character dirs: 6 YOBJ models (incl. 19.1 / 19.3 MB mains), 25 `.bin` sub-blocks (mostly motion data), 1 `.onet`. |
| `extracted/edit/ch/` (5 dirs) | 5 CNPC + 5 CNCT (CAW part data). |
| `INDEX.csv` (1,673 rows) | Full index: 597 DDS textures + 1,000 motion `.bin` + 34 body/head/hair blobs are INDEXED ONLY, not staged. |
| `FILES-SHA256.txt`, `SOURCE-SHA256.txt` | Verification hashes (every file + source PACs). |
| `PULL.md`, `README.md`, `batch1.txt` | Pull notes + the DepotDownloader filelist (42 PACs). |

## Why it's blocked (three separate blockers)

1. **The PAC toolchain is missing.** Batch 1 was unpacked with
   `tools/wwe/pac_unpack.py` (a port of WrestleMINUS HSPC/SHDC/ZLIB/OODL/
   BPE logic) — but that tool is MISSING from every mhvnsnt repo
   (code-search verified 2026-11-19: zero hits for `pac_unpack`). It ran
   somewhere once and was never committed. No further batches can be
   unpacked until the tool is recovered or rewritten.
2. **No YOBJ→glTF converter exists.** The 6 YOBJ models cannot become
   Bannon GLBs until someone writes one.
3. **No YANM decode for the motion `.bin` blocks.** The ~1,059
   unidentified Yuke's sub-blocks (mostly motion data) are undecodable
   today.

## The characters are unidentified

Names are hash IDs (HSPC 16-hex, SHDC 4-hex). No readable wrestler names
were imported in this batch. **Do not guess who ch10002 / ch10102 are.**
Identifying them is open work (D8 — Mars + the wiring lane), blocked on
the tooling regardless.

## Repo rule — resolved

The 2K19 README says "Raw game files → PRIVATE repo." Bannon IS private
(verified via the GitHub API 2026-11-19 — earlier notes calling it public
were wrong), so staging these extracts here complies with the README's
own rule. The blockers above are technical, not policy.
