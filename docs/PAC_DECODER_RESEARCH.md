# WWE 2K .pac decoder — research + chosen route (2026-12-14)

Blocker: 1,100+ `.pac` files in mhvnsnt/Bannon (entrance-full 919,
entrance 185, moves 13), no decoder in repo, `pac-decode.yml` only
inventoried and failed. Boss law applied: blocker → research → top
industry free route → apply. **Applied:** `workflows/pac-decode.yml`
now actually decodes headless on `ubuntu-latest`; decoder source of
truth is `tools/pac_decode.py` (embedded byte-identical in the
workflow, verified by extraction diff).

## Headline findings

1. **CakeTools is the wrong tool.** It opens `.cak` baked files from
   WWE 2K20+ (Visual Concepts era); Yuke's-era games (≤2K19) use
   `.pac`. Evidence: fileinfo `.CAK` page ("Previous versions of WWE
   2K, developed by Yuke's, store assets in .PAC files… You can use
   CakeTools (Windows) to view, extract… a CAK file").
2. **`.pac` is only an extension.** Inside is a recursive container:
   `HSPC` (2K17–2K19) containing `SHDC`, or older `EPK8`/`EPAC`
   containing `PACH`; leaves are raw (YOBJ/JBOY, 0FOP, YANM, DDS…)
   or compressed with `ZLIB`, `BPE`, or `OODL` (Oodle Kraken).
   Evidence: Pro Wrestling Mods file-types wiki; WrestleMINUS README.
3. **No existing tool runs headless on Linux.** Every named tool is a
   Windows GUI with no CLI (table below). Wine/dotNet GUI automation
   in Actions would be fragile and unprovable — rejected.
4. **The open reference implementation exists:** WrestleMINUS
   (Pozzum, **MIT**, VB.NET WinForms, .NET Framework 4.7.2). Cloned
   and read 2026-12-14: `PackageInformation.vb` (1,408 lines) holds
   every container table layout; `PackUnpack.vb` (423 lines) holds
   ZLIB/BPE/OODL header layouts. It shells out to `unrrbpe.exe` for
   BPE and P/Invokes `oo2core_6_win64.dll` (shipped with 2K19, "I do
   not have rights to redistribute this dll") for OODL.
5. **Chosen route (top free industry route): port the layouts to
   pure Python** (stdlib zlib + reimplemented Gage BPE) and use the
   PyPI `kraken-decompressor` package (Linux manylinux wheels,
   `decompress(src, dst_len)`) for OODL/Kraken leaves. No Wine, no
   .NET, no proprietary DLL, runs anywhere Python 3.12 runs.

## Candidate table (all checked 2026-12-14)

| Tool | What it is | Source / CLI? | Verdict |
|---|---|---|---|
| CakeTools | 2K20+ `.cak` baked-file GUI (Windows, Patreon builds) | No | Wrong format for 2K19 `.pac` |
| PacEditor (v6.7.1) | Free GUI: PAC/DPAC, PACH/EPAC, DPK8/EPK8, SHDC, HSPC; mass extract, inject-as-BPE | No source found, GUI only | Format coverage confirms HSPC/SHDC/EPK8; not automatable |
| rePac | GUI drag-and-drop mass extract/inject, OODL support | No source found, GUI only | Same |
| WrestleMINUS 2.4.0 | GUI file reader/editor, HSPC/SHDC/EPK8/EPAC/PACH/ZLIB/BPE/OODL | **MIT source on GitHub**, no CLI, WinForms .NET 4.7.2, needs unrrbpe.exe + oo2core DLL | **Reference implementation — ported** |
| X-Packer | Paid GUI, same coverage | Closed, paid | Rejected (paid + GUI) |
| Genesis (2KLive) | Modern 2K19 suite, `.ch.pac` import, chunk regen; `Genesis.exe` from Releases | Repo is README/PDF only, binary distribution | GUI, not headless |
| Aurora Forge PAC Explorer v1.7.5 | Portable Windows tool, verified HSPC/SHDC extract/rebuild | GitHub repo not public (clone demands auth 2026-12-14), Patreon | GUI, Windows, closed |
| ARC Multipurpose I/O Tool | Listed in awesome-game-file-format-reversing as recursive PAC I/O (OODLE/ZLIB) | No repo/download located from the listing | Unverifiable — not used |
| QuickBMS + `yuke.bms` | Script extractor; QuickBMS itself runs on Linux | Script is pre-2K17 era: reported **0 files extracted** on 2K17 `.pac` (format changed) | Wrong era for HSPC |
| YukesBPE (xhp-creations) | C++ BPE DLL (`yukes_bpe`, `BPE ` magic, sizes at 0x8/0xC) | Source on GitHub, no LICENSE file found, Windows DLL | Algorithm reference only; BPE reimplemented from Gage's algorithm |
| kraken-decompressor 0.2.1 | PyPI Oodle/Kraken decompressor, cp310–cp314 manylinux+musl wheels | Open package, single `decompress()` API | **Used for OODL leaves** |

## Format map (little-endian, from WrestleMINUS source)

| Magic | Layout |
|---|---|
| `HSPC` | count u32@0x38; name-table len u32@0x18 → entry table at `len-(len%0x800)+0x1000`; names 8-byte hex at 0x800+i·0x14; entry 0xC: offset·0x800, length·0x100; trailing FileNames ZLIB at u32@0x3C+0x2000 |
| `SHDC` | header type u32@0xC ∈ {1, 0x10, 0x800} selects info-table index (u32@0x1C / align16(u32@0x18)+0x50 / u32@0x1C·0x800); info len u32@0x20; entry 0x10: name-id u32 (hex), offset u32, length u64; 0xFFFFFFFF = skip |
| `EPK8` | header len u32@4; dirs at 0x800: name 4 chars, count u16@+4 ÷4; entry 0x10: name 8 chars, offset·0x800+0x4000, length·0x100 |
| `EPAC` | as EPK8 but count ÷3, entry 0xC: name 4, offset@+4, length@+8 |
| `PACH` | count u32@4; entry 0xC at 8+i·0xC: name-id u32 (hex), offset+8+count·0xC, length |
| `ZLIB` | 16-byte header; compressed len u32@8, raw len u32@12, zlib stream @16 |
| `BPE ` | 16-byte header; compressed len u32@8, raw len u32@12, Gage byte-pair blocks @16 (output zero-padded to raw len) |
| `OODL` | 0x18 header (v6, 2K19); raw len u32@0x10, compressed len u32@0x14, Kraken stream @0x18 |

Notes: HSPC/EPK8 lengths are padded (·0x100), so raw leaves may carry
trailing zero padding — same as WrestleMINUS extraction; inner
formats carry their own lengths. Recursion depth capped at 8;
per-leaf decompressed cap 512 MB; every table bounds-checked.

## What the decoder does (`tools/pac_decode.py`)

- Recursively walks containers, decompresses ZLIB/BPE/OODL leaves,
  recurses into decompressed content (e.g. SHDC inside HSPC, PACH
  inside EPK8, container inside ZLIB).
- Writes leaves as `<pac-stem>/<inner path>.<ext-by-magic>`
  (`.yobj/.0fop/.yanm/.dds/.bin`…), dedupes name collisions.
- `DECODED-MANIFEST.tsv`: source, inner path, output, magic, bytes,
  sha256, **status** per leaf. Partial leaves (OODL Kraken failure,
  container table error, out-of-bounds entry) are kept raw and
  flagged — never renamed and called decoded.
- `summary.json`: inputs, failed_inputs, leaves, containers,
  decompressed, partial, errors, top-level magics, `have_kraken`.
- Exit 2 if any input is an unknown top-level magic or produces no
  leaves (sample gate fails loud, full run never starts).

## Proof so far (local, 2026-12-14)

No `.pac` sample exists on this VM, so proof is synthetic-but-exact:
built byte-level fixtures from the layouts above —
`entrance_synth.pac` = HSPC → SHDC → (ZLIB→YANM leaf, raw YOBJ) +
raw 0FOP + FileNames footer; `moves_synth.pac` = EPK8 → PACH →
BPE→YOBJ. Results (`proofs/pac-decode-synth-{manifest.tsv,summary.json}`):

- 2 inputs → 5 leaves, 4 containers, 3 decompressed, 0 partial,
  0 errors, exit 0.
- Payload equality asserted byte-for-byte for ZLIB, BPE and raw
  leaves.
- Unknown-magic input → exit 2, named in `failed_inputs`.
- `kraken-decompressor==0.2.1` pip-installed in a venv on this
  Linux/Python 3.12 box and imported OK. **OODL round-trip is NOT
  yet proven** (no Kraken compressor or real OODL sample locally);
  the workflow sample gate on real Bannon files is that proof, and
  any OODL failure lands as flagged partial, not silent success.
- Workflow YAML parses; embedded decoder extracted and diffed
  byte-identical to `tools/pac_decode.py`; workflow sample step
  simulated locally end-to-end (manifest → decode → summary).

## Test plan (first real run)

1. Dispatch `pac-decode` with `set=moves, sample_count=5, full=false`
   (smallest set, 13 files). Check artifact: inventory magics
   (expect `HSPC` = 48535043 hex), sample-summary leaves > 0,
   partial count, leaf magics (expect YANM/0FOP/YOBJ/DDS family).
2. If sample passes: `set=moves, full=true, publish=artifact`.
   Verify DECODED-MANIFEST statuses; spot-check a leaf header.
3. Then `entrance`, then `entrance-full` (743 MB — artifact size /
   sibling publish decision at that point; chunking already wired).
4. If top-level magics are NOT HSPC/EPK8 family: inventory artifact
   names them; decoder exits 2 and the magic list is the next
   research input — do not force it.

## Risks / open items

- OODL via kraken-decompressor unproven on real 2K19 leaves until
  step 1 above. Fallback if it fails: leaves stay raw+flagged;
  next route is `linoodle`-style DLL loading (needs the game's
  oo2core DLL, not redistributable) or windows-latest + WrestleMINUS
  GUI — both worse; only if evidence demands it.
- SHDC header types beyond {1, 0x10, 0x800} and any big-endian
  console-era files will surface as flagged container errors.
- Entrance/moves inner payloads (YANM/0FOP animation data) are
  extracted, not yet converted to Bannon clip format — separate lane.

## Evidence links

- WrestleMINUS source + README: https://github.com/pozzum/wrestleminus/blob/HEAD/README.md
- WrestleMINUS site (formats, prerequisites): https://pozzum.github.io/WrestleMINUS/
- Pro Wrestling Mods file types (PAC/HSPC/SHDC/BPE/PACH): https://www.prowrestlingmods.io/wiki/link/7
- CakeTools = CAK (2K20+), PAC = Yuke's era: https://fileinfo.com/extension/cak
- PacEditor coverage/versions: https://smacktalks.org/forums/topic/66514-pac-editor/
- PacEditor/rePac/WrestleMinus in 2K19 workflows: https://smacktalks.org/forums/topic/74813-replacing-wwe-logos-in-the-main-menu-and-in-universe-mode-menus/
- Genesis (2K19 suite, Genesis.exe): https://github.com/2KLive/Genesis
- Aurora Forge PAC Explorer v1.7.5 (Windows portable, HSPC/SHDC): https://www.patreon.com/dgranletmwo/posts/aurora-forge-wwe-168374386
- ARC tool catalog listing: https://velocityra.github.io/awesome-game-file-format-reversing/games/0-9-a/
- QuickBMS yuke.bms fails on 2K17 format change: https://reshax.com/profile/7273-zenhax/content/page/1316/?type=forums_topic_post
- kraken-decompressor (PyPI, Linux wheels, API): https://pypi.org/project/kraken-decompressor/
- linoodle (rejected fallback): https://github.com/McSimp/linoodle
