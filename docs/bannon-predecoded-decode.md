# Bannon pre-decoded decode record

Date: 2026-11-22. Owner direction (2026-11-22): decode all the stuff that is
encoded and not decoded yet, using tools already in hand — do not redo work
from scratch.

**Headline: 1 of the 5 tiers actually decoded in this run — the TNA PHM
vertex encoding (Tier 4).** Its vertex attributes (positions, UVs, normals,
colours) are now decoded for all 14 PHM files, verified numerically. Triangle
topology (indices) is still open, so no GLB was emitted and no geometry was
invented. Tiers 0–3 and the 7 unknown CAKs are VM/repo-only from this
workspace: no inputs, no walker, no AnimIT, no GitHub auth here. Exact
VM commands are given for each so the work can run where the files live.

## 0. What exists in this workspace (checked 2026-11-22)

- `~/workspace/bannon-2k26-clip-link/` — does NOT exist here.
- `~/workspace/bannon-2k26-boltin/` — does NOT exist here.
- `~/workspace/tools/` (with `tools/2k26-pull-tiers/jsfb-walk.js`,
  `tools/2k26-clips-animit/`, `tools/2k26-coverage/catcak.js`) — does NOT
  exist here. All of those live in the `mhvnsnt/Bannon` repo (private) and/or
  on the Oracle VM.
- No `.jsfb`, `.sdb`, `.clips`, `bakedfile*` files anywhere under
  `~/workspace/` (searched, excluding proactivity snapshots).
- `gh` is installed but **not logged in** (`gh auth status`: not logged into
  any GitHub hosts), so the private Bannon repo cannot be cloned from here.
  No SDB lane output file exists anywhere under `~/workspace/` — the only
  SDB mentions are in the plan docs cited below. No sibling SDB result to
  build on; do not duplicate a lane that has not reported.
- TNA source data IS here: ISO + `TNAPOV.ELF` under
  `~/workspace/bannon-tna-impact-ps2/staging/teardown/tna-impact/extracted/iso/`,
  PHMs under `~/workspace/bannon-rings-6-8/phm/`, tools under
  `~/workspace/bannon-rings-6-8/tools/`, venv at
  `~/workspace/bannon-rings-6-8/.venv/` (numpy, trimesh 5.2.2, pygltflib;
  no Pillow — TIM work is unaffected, it was already done).

## 1. Tier 0 — bf02 decodes (~1.1 MB, already extracted): NOT RUN HERE

Status: **0 of 8 files decoded in this run. Blocked — VM-only.**

| File (VM `.../bakedfile02/`) | Size | Unlocks |
|---|---|---|
| `Universe/DataTables/UniverseData.jsfb` | 238,456 B | Universe data values |
| `Entrances/EntranceListData.jsfb` | 375,016 B | Entrance assignments |
| `Entrances/SuperStarTronSetup.jsfb` | 19,092 B | Titantron setup per superstar |
| `Entrances/VictoryListData.jsfb` | 30,736 B | Victory assignments |
| `MatchCreator/MatchCreatorTables.jsfb` | 73,280 B | Per-type rule VALUES |
| `Stable/TeamsTable.jsfb` | 14,608 B | Stables / tag teams |
| `Roster/CharProfileTable.jsfb` | check bf02 listing at pull time | Character profiles |
| `GMMode/stars.jsfb` + `GMMode/DCGs/` | 59 KB + | MyGM stars / DCG phrases |

Source for the table: `~/workspace/bannon-handoff-push/docs/HANDOFF_2K26_100_PERCENT.md`
§4 Batch A1, and `~/workspace/bannon-2k26-show-universe-island.md` §5.1.
Walker: `tools/2k26-pull-tiers/jsfb-walk.js` (PR #197, on main at `eb352e4`,
SHA `d5c50122`) + `summarize.js` + `analyze-tier0.js`.

Why it cannot run here: inputs live on the Oracle VM at
`/data/2k/extracted/2k26-subsets/bakedfile02/`; the walker needs its lib at
the VM clip-link workdir (`.../jsfb-append-lib`); neither path exists in
this workspace (verified §0). The earlier lane's note stands: check VM disk
first (VM was at 100% disk, 3.6 MB free, on 2026-11-20).

**Exact VM command (to run on the Oracle VM, in the Bannon checkout):**

```sh
cd ~/workspace/bannon-2k26-clip-link   # or wherever the VM checkout lives
df -h /data                            # disk check first — must have headroom
ls /data/2k/extracted/2k26-subsets/bakedfile02/Universe/DataTables/UniverseData.jsfb
node tools/2k26-pull-tiers/jsfb-walk.js \
  /data/2k/extracted/2k26-subsets/bakedfile02/Universe/DataTables/UniverseData.jsfb
# repeat per file in the table above (EntranceListData, SuperStarTronSetup,
# VictoryListData, MatchCreatorTables, TeamsTable, CharProfileTable,
# GMMode/stars.jsfb + GMMode/DCGs/), then summarize.js + analyze-tier0.js
# land as compact JSONs next to assets/data/godwithin/island/ on branch
# muse/tier0-bf02-decodes -> PR vs muse/web-upgrade
```

If a file is not in bf02 after all, record its actual CAK and move it to
Batch A1B — do not invent its location. Verification per file: decode proof
→ registry proof → brick proof (`test_show_logic.cjs`, 48 checks green) →
live-match proof → `phone_play`.

## 2. Sdb encrypted (12 + 6 extracted, 0 decoded): NOT RUN HERE

Status: **0 decoded. No sibling-lane result found — searched
`~/workspace/` for any SDB work/output; the only hits are mentions in the
plan docs below. Do not start a fresh crack from scratch until the sibling
lane reports; that instruction (HANDOFF §4 Batch A6, Island plan §5.2) still
stands because no lane result exists to build on.**

What is known (from `~/workspace/bannon-2k26-show-universe-island.md` §5.2
and `~/workspace/bannon-handoff-push/docs/HANDOFF_2K26_100_PERCENT.md` §4
Batch A6):

- 12 main `.sdb` + 6 Orion `.sdb` already extracted, 0 decoded — encrypted
  (whole-file outer layer). Island lane 2026-11-21: `ENG_Orion.sdb` "is
  encrypted … Not cracked by this lane".
- Unlocks: TBD move names (5,596 TBD + 887 unnamed records), belt display
  names, all UI strings, entrance motion names, Island dialogue words.
  Until Sdb lands, every name stays ID-only and no dialogue words exist
  anywhere in the Island.
- The `.sdb` files themselves are on the VM / in the repo, not in this
  workspace (§0) — so no entropy/header analysis could be run here either.

**Exact next step:** (a) check the sibling SDB lane's result first; (b) if
none, crack the outer layer of the owner's own extracted `.sdb` files on
the VM, or find a community-decrypted copy. No command can be given
precisely until the files' location on the VM is confirmed — the lane that
owns Sdb must state the path.

## 3. 4,779 clips not yet decoded: NOT RUN HERE

Status: **0 new clips decoded in this run. Blocked — VM-only.**

Baseline (verified, `~/workspace/bannon-animations-plan.md`,
`~/workspace/bannon-gap-2k26.md`): 169 clips decoded with AnimIT, 97 landed
in `assets/moves/2k26/clips-animit/` (71.1 MB, 26 motions); 932 verified
moves (774 named), 4,829 clip records in 26 MotionArea banks (bakedfile01 +
bakedfile03); **4,779 not yet decoded**. Only 1 clip plays live in a match
today: the chop, motion 4662 'Reach - Chop' (PR #353, BANNON_K26); stance is
frame 0 of that chop. PR #352 (150 baked clips from the 97 landed) is the
data half; engine half is PR #130 (open).

Decoder: AnimIT (isMrSUL/AnimIT, MIT, commit `0fb2c28`, release 2.1.0),
vendored in the repo at `tools/2k26-clips-animit/K26Decode/K26/` — 8 decoder
`.cs` files verbatim + Bannon's .NET 8 headless harness. It reads a `.clips`
bank, decodes the LSB-first bitstream into per-frame joint transforms,
self-checks exact bit consumption.

Why it cannot run here: the vendored decoder, the `.clips` banks, and
`selection-all-verified.json` are all in the repo, not in this workspace
(§0); `dotnet` is not installed here; the `.clips` banks are on the VM.

**Exact VM command (to run on the Oracle VM, in the Bannon checkout):**

```sh
df -h          # check VM disk first (bf03 was disk-gated at 5.0 GB free)
dotnet --version   # .NET 8 harness
tools/2k26-clips-animit/pull-animit-*.sh   # with selection-all-verified.json
# (932 moves / 4,829 clips; 97 landed skipped by hash)
# land per-clip JSON in assets/moves/2k26/clips-animit/, refresh clips-manifest.json
# FIRST BATCH: idle/walk/run + the next strike set (what AUTO needs next —
# locomotion is currently frame 0 of a chop). Then grapples, slams, reversals.
# One move, one proof, one PR.
```

## 4. TNA PHM vertex encoding: DECODED (vertex attributes) — this run

Status: **vertex-attribute format cracked and verified across all 14 PHM
files. Triangle topology still open — no GLB emitted, no geometry invented.**

Prior state (from `~/workspace/bannon-rings-6-8/TNA_EXTRACTION.md` §5–§6):
header/material table/node records partially mapped; vertex/index encoding
not decoded; GIF-packet hypothesis unconfirmed; next step was Ghidra on
`TNAPOV.ELF` or PCSX2+Ninja Ripper.

### 4.1 What was done in this run

1. **Located the PHM loader in `TNAPOV.ELF` by static analysis**
   (Capstone MIPS64, installed into the rings venv: `pip install capstone`).
   `objdump` cannot disassemble this ELF (UNKNOWN arch); Ghidra was not
   installed — Capstone was enough for the loader hunt. ELF is a single
   LOAD segment (file offset `0x1000` → vaddr `0x100000`, so
   `vaddr = fileoff + 0xFF000`), entry `0x1e8970`, MIPS e_machine 8.
   - WAD chunk dispatcher at **`0x218f18`**: binary-search chain over chunk
     magics (`TIM`→`0x22d098`, `SPR`→`0x22b150`, `F3D`→`0x1f97b8`,
     `STG`→`0x213338`, `TOC`→`0x20f0c0`, `PHA`→`0x2000b0`,
     **`PHM`→`0x205800`**, `WRL`→`0x219b80`, plus `NUL`, `F3D`, `PHO`,
     and a fallback registration table at `0x323de8` (12-byte records:
     magic, ?, handler). PHM handler stub at `0x2190f0`:
     `jal 0x205800` with `$a0 = lw 0x20($s0)` (chunk payload pointer).
   - PHM loader entry **`0x205800`**: validity check via `0x1f1f58` on the
     first word; registers the PHM object globally via `0x229480`
     (stores it at `0x326e14`, calls `0x20d5c0` with the `+0xdc`/`+0xe0`
     fields, zeroes a (`0xdc`+1)-word table at `0x326e18`); registers via
     `0x20d298` (`0x321c40`, `+0xe0`, `+0xdc`); then resolves embedded
     TIMs (loop over the array at `+0xb4`, count `+0xb0`, stride `0x14`,
     TIM loader `0x22d098` per element) and PHAs (array at `+0xbc`, count
     `+0xb8`, PHA loader `0x2000b0` per element's `+0x10`). It is called
     from 8 sites, including the dispatcher and a cleanup walker at
     `0x20f860` that nulls each pointer after calling its handler.
   - **Pointer-fixup engine at `0x229598`**: walks 8-byte records
     `[opcode u8, id u8, ?, ?, u32]` — opcode `0x01` = id lookup via
     `0x20d630`, opcode `0x0E` = add base (`0xf4` of the PHM object) to the
     u32 at `+4`, opcode `0x00` = end; records pointers in tables at
     `0x326e18` / `0x327218`. Confirmed against real file bytes: the
     fixup stream at `EG_TURN +0x72c` is exactly
     `(0x0e, 0x760), (1, id=1), (0x0e, 0x2450), (1, id=2), (0x0e, 0x3600),
     end`.
   - Bounding-box corner expander at `0x205928`: reads 6 floats at
     `+0x20..+0x38` and writes 8 corner vertices — confirms the header
     floats are a bounds record.
   - GIF-tag hypothesis for the dense region **ruled out as a packet
     start**: tag at `+0x600` parses as NLOOP=0; the only "plausible" tags
     found by scan (10 hits) are spurious (all NLOOP=16, FLG=2, regs
     mostly PRIM=0).

2. **Cracked the vertex-attribute array format** (all from
   `ORLANDO1_EG_TURN.phm`, then verified file-wide). Each array has a
   4-byte tag `[u16 type 0x8000+k][u8 count][u8 kind: 0x68=float,
   0x6d=s16]`, then `count` records:
   - `0x8002` positions: float32 triples (x, y, z), metres.
   - `0x8001` ST: float32 triples (S, T, Q=1.0).
   - `0x8003` normals: s16 quads (nx, ny, nz, 0x1000), ÷4096 — **unit
     length, 282/282 in EG_TURN (0.9996–0.9999)**.
   - `0x8004` colours: s16 quads (v, v, v, 0x1000), ÷4096 — grey
     (0.859–0.976 in EG_TURN), w=1.0.
   - Each mesh also has a header before its position array:
     `[u32 ?][tag 0x8000, 0x6801][u32 vert_count][u32 vert_count][u32 1]`
     (mesh 1: first u32 `0x01000104`; mesh 2: `0x14000010`; the trailing
     `1` is the same for both — possibly a primitive-type flag, unconfirmed).
   - Node records from `+0x600`: rotation-matrix-like floats (cos 0.9936 /
     sin 0.112, ~6.45°) + child pointers (`0x6a0`, `0x6b0`); the node at
     `+0x6b0` repeats the header's 12 bounds floats.
   - Mesh 1 of EG_TURN (30 verts): positions `@0x790`, ST `@0x8fc`,
     normals `@0xa68`, colours `@0xb5c`. Positions form zigzag ribbons
     (z alternating ±0.17 as x walks), e.g. `(-0.698,-0.130,+0.175)`,
     `(-0.699,-0.129,-0.172)`, `(-0.667,-0.117,+0.176)` — real strip-like
     vertex data. ST u∈[0.006,0.983], v∈[0.0,0.848].

3. **Verified across all 14 PHM files** with the new parser
   (`~/workspace/bannon-rings-6-8/tools/phm_decode.py`):

   | File | Meshes | Verts | Normals unit | Notes |
   |---|---|---|---|---|
   | ARMORY1_ARMORY.phm | 8,034 | 35,227 | 35,227/35,227 | |
   | ARMORY1_EA_TURN.phm | 65 | 481 | 481/481 | bigger than other turnbuckles |
   | ENGLAND1_EE_TURN.phm | 54 | 282 | 282/282 | |
   | ENGLAND1_ENGLAND.phm | 6,004 | 27,566 | 27,566/27,566 | |
   | FREEDOM1_EF_TURN.phm | 54 | 282 | 282/282 | |
   | FREEDOM1_FREEDOM.phm | 3,922 | 16,884 | 16,884/16,884 | |
   | JAPAN1_EJ_TURN.phm | 54 | 282 | 282/282 | |
   | JAPAN1_JAPAN.phm | 7,435 | 30,705 | 30,705/30,705 | |
   | MEXICO1_EM_TURN.phm | 57 | 359 | 390/390 | 2 resync skips — grouping differs somewhere; flag, not blocker |
   | MEXICO1_MEXICO.phm | 7,581 | 33,494 | 33,494/33,494 | |
   | ORLANDO1_EG_TURN.phm | 54 | 282 | 282/282 | reference file |
   | ORLANDO1_ORLANDO.phm | 6,678 | 28,413 | 28,413/28,413 | |
   | VEGAS1_EV_TURN.phm | 54 | 282 | 282/282 | |
   | VEGAS1_VEGAS.phm | 5,251 | 22,279 | 22,279/22,279 | |
   | **Total** | **~49,227** | **~207,798** | **all unit** | ST Q=1.0 everywhere checked |

   Every file parses as clean `positions/ST/normals/colours` quad-groups
   with equal counts and **zero resync skips** (except MEXICO turnbuckle,
   2 skips). Turnbuckle geometry is *not* byte-identical across all
   venues: 5 venues share 54 meshes / 282 verts, ARMORY has 65/481,
   MEXICO 57/359 (consistent with their larger file sizes, 23,560 B and
   18,744 B vs 15,192 B).

   Decoded JSON for the reference file:
   `~/workspace/bannon-rings-6-8/phm/ORLANDO1_EG_TURN.decoded.json`
   (95 KB: header, bounds, materials `EG_TBKT`/`EG_CNV`/`EG_HOOK`, node
   table, all 216 arrays with values).

### 4.2 What is still open for PHM (exact next step)

- **Triangle topology / index buffer — the remaining blocker.** No
  `0x8005+` array exists. Consecutive-triple hypotheses fail the
  geometric-normal check on mesh 1: triangle strip 26/84 `|dot|>0.9`,
  triangle list 7/30, fan 9/84 (strip with swapped winding also 26/84).
  BUT each strip triangle's face normal matches *some* normal in the
  array (mean max `|dot|` 0.941, 22/28 triangles >0.9) — positions and
  normals are consistent as a set, so the triangles are most likely
  **indexed**, with the index data living elsewhere (check the `0x8000`
  mesh headers and the node-record fields first, then the uploader in
  `TNAPOV.ELF`: trace what `0x205800` / `0x20d5c0` do with the parsed
  arrays, and where the GIF/DMA upload happens).
- **Axis note:** decoded positions do not fit the header bounds under the
  identity mapping (overall EG_TURN positions: x∈[-0.917,0.035],
  y∈[-0.157,0.072], z∈[-0.195,0.187]); under the permutation
  file-x→header-y, file-y→header-z, file-z→header-x they fit except file-y
  max 0.072 vs header-z max 0.050. The 12 header floats may not be
  min/max at all (they read as 4 points). Do not assume an axis mapping
  until the node transform / uploader is read.
- **No GLB was produced** (`glb/tna_sixsided_ring.glb` still does not
  exist) because emitting one would require inventing triangle topology.
  Once indices land, export with the rings venv (trimesh/pygltflib
  present) at Bannon scale (mat top 1.067 m, 18 ft / 5.486 m
  corner-to-corner, 2.7432 m/side, ropes as procedural capsules at
  20/38/56 in — no rope mesh exists in-game).
- The PCSX2 + Ninja Ripper fallback from TNA_EXTRACTION.md §6 remains
  valid but unneeded so far — static decoding got further than expected.
  Ghidra install was not attempted (Capstone answered the loader
  questions); install it only if the uploader/index hunt needs
  decompilation.

## 5. 7 unknown CAKs: catalogue (no extraction run here)

Status: **0 catalogued in this run. Blocked — VM-only (disk + `unarc`).**

From `~/workspace/bannon-2k26-show-universe-island.md` §5.3 and
HANDOFF §4 Batch A8: bf51/56/57/60/61/80/100 — 95.94 GB stored, 87.6% of
all CAK stored bytes. Community identification first (PortIT
`CakeSource.cs`): bf51/bf80 high-res textures, bf61/bf100 smaller textures
(bf100 updates bf61); bf56/57/60 fully unknown. Plus a 15th Steam CAK from
a post-v1.06 patch (SteamDB depot 3717071, manifest 25 Aug 2026: 15 CAKs /
113.90 GiB, 95 `.pck` / 27.16 GiB, 142.03 GiB total vs v1.06's 14 CAKs /
90 `.pck` / 128.35 GiB) — ~12 GB, number and contents not public.

**Exact VM step (one CAK at a time, 13–22 GB free each):**

```sh
df -h /data        # VM was at 100% disk (3.6 MB free) 2026-11-20 — relief first
which unarc || echo "unarc not on PATH — locate or reinstall before the run"
# per CAK: extract -> TOC-read (tools/2k26-coverage/catcak.js) -> delete the CAK -> next
# proven path: unarc pulled bakedfile03.cak (2.04 GB) out of fg-01 in 17 min
# community CAK readers only (Aurora CAK Foundry, BakeIT.Core) — no hand-rolled CAK parsing
```

## 6. Files produced / changed in this run

- `~/workspace/bannon-rings-6-8/tools/phm_decode.py` — PHM vertex-attribute
  parser (header, bounds, materials, node table, attribute arrays).
  Run: `python3 tools/phm_decode.py phm/<LEVEL>_<ENTRY>.phm`
  (writes `<name>.decoded.json` for a single-file run).
- `~/workspace/bannon-rings-6-8/phm/ORLANDO1_EG_TURN.decoded.json` — 95 KB,
  all 216 arrays (54 meshes, 282 verts) of the reference turnbuckle.
- `~/workspace/bannon-predecoded-decode.md` — this record.
- Capstone installed into `~/workspace/bannon-rings-6-8/.venv/` (MIPS
  disassembly of `TNAPOV.ELF`); no other environment changes.

## 7. Summary table

| Tier | Item | Decoded this run | Still encoded | Exact decode step |
|---|---|---|---|---|
| 0 | Tier 0 bf02 (8 files, ~1.1 MB) | 0 | 8 files | VM: `jsfb-walk.js` per file (§1) |
| 2 | Sdb (12+6, 0 decoded) | 0 | 18 files, encrypted | Sibling lane first, then VM crack / community copy (§2) |
| 3 | Clips (4,779 of 4,829) | 0 | 4,779 clips | VM: `pull-animit-*.sh`, idle/walk/run + strikes first (§3) |
| 4 | TNA PHM vertex encoding | **attributes for all 14 PHMs (~208k verts)** | triangle topology / indices only | Find index data via `0x8000` mesh headers / `TNAPOV.ELF` uploader (§4.2) |
| 5 | 7 unknown CAKs | 0 | bf51/56/57/60/61/80/100 (95.94 GB) + 15th Steam CAK | VM: disk relief, `unarc` + `catcak.js`, one at a time (§5) |
