# TNA Impact! (PS2, SLES_551.50) — six-sided ring extraction

Date: 2026-11-22. Source disc: TNA iMPACT! Total Nonstop Action Wrestling,
Midway Studios Los Angeles, 2008 (European build, SLES_551.50, created 2008-07-22).
Goal: six-sided ring geometry for Bannon at 2K26 scale
(mat top 1.067 m, 18 ft / 5.486 m corner-to-corner, 2.7432 m/side, ropes at 20/38/56 in).

## Result summary

**Ring geometry was NOT extracted as a GLB.** No geometry was invented.
What was completed:

1. RAR reassembled + SHA verified; RAR5 extracted; ISO extracted (981 files).
2. Midway **WAD container format fully reverse-engineered** (working parser saved).
3. **TIM texture format fully decoded** (PSMT8 + CLUT, PCSX2 swizzle) — all ring
   textures for all 7 venues extracted as PNGs and visually verified.
4. Ring geometry **located**: the `PHM` model chunk inside each venue's level WAD
   (the whole arena incl. ring) + a shared turnbuckle `PHM` model.
5. `PHM` model format **partially mapped** (header, material table, node records)
   but its **vertex/index encoding is not decoded** — that is the blocker.

## 1. Archive / disc

| Item | Path | Size | SHA-256 |
|---|---|---|---|
| RAR pieces (36, kept) | `~/workspace/bannon-tna-impact-ps2/staging/teardown/tna-impact/tna-impact-ps2.rar.part000–035` | 3,516,743,481 B | — |
| Reassembled RAR5 | `…/tna-impact/reassembled/tna-impact-ps2.rar` | 3,516,743,481 B | `edc27224e45e168969125c5644bfb42ef5b445cdc1294423a02644304dcdd9b7` (matches MANIFEST.tsv) |
| ISO (UDF 1.5) | `…/tna-impact/extracted/TNA impact - Total Nonstop Action Wrestling.iso` | 3,780,509,696 B | — |
| ISO contents | `…/tna-impact/extracted/iso/` | 981 files, 3,755,382,069 B | — |

Install used: `apt-get install -y unrar` (unrar 7.0.7, RAR5 OK),
`apt-get install -y p7zip-full` (7z 23.01, ISO/UDF read OK).
`reassemble.sh` needed `sh reassemble.sh` (not executable as shipped).
Pieces were NOT deleted. Full ISO listing: `/tmp/iso_list.txt` (also `7z l`).

Game code: `SLES_551.50` (boot ELF, 3,570,576 B), `TNAPOV.ELF` (game ELF, 2,155,184 B).
ELF strings confirm ropes are **procedural physics capsules**, not meshes:
`SetRopeCapsuleTop/Bottom/Radius`, `RopeLockBone`, `RopeMassesFloatParam`,
`SetPawnInRing/OutOfRing`. So the ring mesh = mat + apron + posts + turnbuckles only.

## 2. WAD container format (decoded, parser saved)

Tool: `~/workspace/bannon-rings-6-8/tools/wad_parse.py`

- Sequence of entries. Entry = **16-byte ASCII name, NUL-padded**, then chunks.
- Chunk = 4-byte magic (`XXX\0`), u32 `size`, 8-byte sub-header
  (`u32 0`, `u32 0x80000000 | id`, ids increment by 2 per entry),
  then payload of `size + 8` bytes.
- Chunk types: `GAM` (level logic), `TIM` (texture), `PHM` (3D model).
- Parser validated end-to-end on all 7 level WADs, SHELL.WAD (706 entries),
  IGCOMMON.WAD (45 entries). Entry tables: `tools/<LEVEL>_entries.tsv`.

## 3. Ring assets found (per venue)

Level WADs: `extracted/iso/DATA/LEVELS/{ARMORY1,ENGLAND1,FREEDOM1,JAPAN1,MEXICO1,ORLANDO1,VEGAS1}.WAD`
(1.99–3.10 MB each). Every venue WAD contains:

- **One big `PHM`** = the whole arena incl. the six-sided ring.
- **One small `PHM`** = the turnbuckle model (15,192 B in 5 venues; Mexico 18,744 B;
  Armory 23,560 B).
- **One `GAM`** = level logic (waypoint graph ~115 `G_Waypoint_NN` + `G_SceneLight_NN`
  + `G_Graph_01/02/03`; no ring geometry — GAM tail floats include 2.7 / 2.8,
  close to the 2.7432 m ring radius but not confirmed as ring data).
- **Ring textures** (all `TIM`, 8-bit indexed + 256×RGBA32 CLUT, PSMT8-swizzled):
  8 mat/canvas tiles `*MAT1–8` / `*RING1–8` (128×256, all 8 distinct per venue),
  `*APRON1/2` (256×128, 3 mips), `*FMAT/FMAT2` (256×128, floor mat),
  `*TURNPOST` / `*TURN*` / `*TURNPAD` / `*POST` (turnbuckle + post),
  `*MATEDGE1/2` (Mexico), `*RINGSTEPS` (England), `*RP` (ring post? 128×64, 2 mips).
- `DATA/EO_ROPES.WAD` is **0 bytes** — empty placeholder, no rope mesh exists.
- `DATA/IGCOMMON.WAD` has a `CHAIR` entry with a `PHM` (0x3230) — chairs are PHM too.

Extracted PHM binaries (raw, for future decoding):
`~/workspace/bannon-rings-6-8/phm/<LEVEL>_<ENTRY>.phm`

| Level PHM | Payload bytes | SHA-256 (first 12) |
|---|---|---|
| ARMORY1 `ARMORY` | 1,798,600 | ab3ffb3b4d7a |
| ENGLAND1 `ENGLAND` | 1,436,072 | b68af0e20838 |
| FREEDOM1 `FREEDOM` | 961,144 | 74415ce1fa96 |
| JAPAN1 `JAPAN` | 1,625,304 | 81231cbe7932 |
| MEXICO1 `MEXICO` | 1,756,760 | f0be1f0d3257 |
| ORLANDO1 `ORLANDO` | 1,507,464 | d0f4b84f31b2 |
| VEGAS1 `VEGAS` | 1,230,712 | 1639cb9be4d5 |

Turnbuckle PHMs: ORLANDO `EG_TURN` 15,192 B (sha `5d72a101e536`),
ENGLAND `EE_TURN` 15,192 B (`6a1b37a6cdfe`), FREEDOM `EF_TURN` 15,192 B,
JAPAN `EJ_TURN` 15,192 B, VEGAS `EV_TURN` 15,192 B, MEXICO `EM_TURN` 18,744 B,
ARMORY `EA_TURN` 23,560 B.

**Cross-venue proof:** ORLANDO `EG_TURN` vs ENGLAND `EE_TURN` differ in only
**22 of 15,192 bytes** — the sub-header id + the material names
(`EG_TBKT/EG_CNV/EG_HOOK` vs `EE_TBKL/EE_TURNPAD/...`) + 2 material-slot records.
The turnbuckle geometry is byte-identical across venues.

## 4. TIM texture format (decoded, tool saved)

Tool: `~/workspace/bannon-rings-6-8/tools/tim_decode.py` (needs Pillow).
Verified visually: `EG_POSTER01` (64×64) unswizzles to a coherent crowd photo;
`EG_MPT` to brushed metal; `EG_RING1–8` to light-grey speckled canvas.

- Payload after 8-byte sub-header: `+0x08` flags (82 = 1 mip, 114 = 3 mips),
  `+0x18` width, `+0x1c` height, `+0x20` bpp = 8, `+0x24` mip count,
  `+0x28` float lod (−3/−4/−6), `+0x2c` = 52, `+0x34` total size,
  `+0x40` width, `+0x44` height, `+0x48` bpp, `+0x4c` image bytes,
  `+0x50` image-data offset (1120, or 1184 with 3 mips), `+0x54` CLUT colors (256),
  `+0x58` header size = palette offset (96, or 160 with 3 mips).
- Palette: 256 × RGBA32 at `+header_size`; alpha byte 0x80 = opaque.
- Mip0 indices at `+image_offset`, `width × height` bytes; further mips follow
  (EG_MPT 256×128: mip0 32768 + mip1 8192 + mip2 2048 = total − header − palette).
- Pixels are PS2 GS-swizzled (PSMT8: page 128×64, block 16×16). Unswizzle uses
  PCSX2 `GSTables.cpp` `blockTable8[4][8]` + `columnTable8[16][16]`
  (https://raw.githubusercontent.com/dsyo2008/Gsdx-cutie/master/GSTables.cpp):
  `src = (page * nblocks_per_page + rank(block)) * 256 + columnTable8[y&15][x&15]`,
  `page = (y//64) * max(1, w//128) + (x//128)`,
  `block = blockTable8[(y>>4)&3][(x>>4)&7]`, compacted for sub-128-wide textures
  (only touched blocks are stored).
- All ring TIMs for all 7 venues decoded to PNG:
  `~/workspace/bannon-rings-6-8/tim/<LEVEL>_<NAME>.png`
  plus ORLANDO set as `tim/EG_RING*.png`, `EG_TBKT.png`, `EG_CNV.png`,
  `EG_HOOK.png`, `EG_MPT.png`, and `tim/contact_sheet.png`.
  The 8 ORLANDO `EG_RING1–8` payloads are all distinct (8 unique SHA-256s) —
  8 different canvas tiles, not copies.

## 5. PHM model format (partially mapped — BLOCKER)

What is known (from `ORLANDO1 EG_TURN`, 15,192 B, and `ORLANDO` level PHM):

- `+0x00`: 8-byte sub-header (`0`, `0x80000000|id`).
- `+0x08`: `u32 0`, `u32 8`.
- `+0x10`: `u32 0x00400000`, then 12 floats. Turnbuckle:
  `0.5097, 0.0040, 0.0496, −0.4427, 0, −0.1867, −0.0594, −0.9197, 0, 0.1948, 0.1586, 0.0344`
  (bounds/transform record — not a rotation matrix: rows/cols are not orthonormal;
  as 4 points it bounds x∈[−0.443,0.510], y∈[−0.920,0.159], z∈[−0.187,0.050]).
  The same 12 floats recur at data offsets 0x6a0/0x6b0 — pointer-linked node records.
- `+0x50…`: table of small ints + values ≈ 0x600–0x6b0 (offsets into the data region;
  0x600 = start of dense data) and counts (1, 3).
- Material name table at `+0x118` (20-byte records: 16-byte name + u32 0):
  turnbuckle uses `EG_TBKT`, `EG_CNV`, `EG_HOOK`.
- Material-slot records at `+0x200`, `+0x390`, …: `u32 1` + 16-byte material name
  + `u32 1, u32 1` — per-mesh material assignment.
- Region `+0x158…` is 1.0/0.0 floats (UV/colour data).
- Dense data from `+0x600` to end (13,592 B in the turnbuckle): high entropy,
  many `1.0f` (0x3F800000, ×264) and `0x1000` u16 (×572) values, plus
  `0x8000–0x8004` u16 runs — consistent with PS2 GIF-packet-style vertex records
  (ST/RGBAQ/XYZ2 quads) but the register layout is unconfirmed.

What was ruled out (turnbuckle PHM, exhaustive scan):
- No run of ≥50 consecutive float XYZ triples in [−3,3] at any start offset
  (0x600/0x690/0x6a0/0x6b0/0x71c/0x800/…), any stride 12–48, any offset 0/4/8/12.
- No s16 fixed-point (÷4096) vertex runs at 0x600 either.
- Only 10 float runs ≥36 floats exist in the whole file, all before 0xC00;
  after 0xC00 there is no sustained float-vector data in [−3,3].
- So vertices are NOT plain strided float/s16 XYZ in this file; the dense region
  is most likely GIF-packet records or a packed/quantized layout that needs the
  loader code to interpret.

## 6. What is still blocked / exact next step

**Blocker:** PHM vertex/index decoding. No public tool decodes it:
- MKSM Studio (OGmidway, same Midway LA engine lineage) — application source is
  NOT distributed (docs repo only); its Blender Bridge handles exported GLBs, not PHM.
- mksm-recomp (OGmidway/mksm-recomp, GPL-3.0, cloned to /tmp/mksm-recomp) covers the
  PS2 recompilation/runtime and WAD archive boot (EWDF payloads), not the PHM model
  format. No PHM documentation found in it.
- No Noesis plugin exists for TNA Impact! PHM (leeao's MK plugins cover DFF/MKA,
  a different Midway-Chicago format).

**Next step (exact):**
1. Install Ghidra on the VM, load `extracted/iso/TNAPOV.ELF` (PS2 MIPS, 2,155,184 B).
2. Find the PHM loader: search for the `PHM` chunk-magic comparison and the
   `0x80000000`-based pointer fixups; the loader reads the node records at PHM
   `+0x50…` and the material table at `+0x118` and walks the pointer-linked nodes
   (offsets 0x600/0x690/0x6a0/0x6b0 seen in EG_TURN).
3. Recover the vertex record layout from that function (expected: GIF-packet
   ST/RGBAQ/XYZ2 quads or a packed VU1 layout), then decode:
   - `phm/ORLANDO1_ORLANDO.phm` (whole arena, incl. ring) — isolate the ring
     sub-meshes by material (`EG_RING*` / `EG_TBKT` / `EG_CNV` / `EG_HOOK` and
     the `EG_TURN` model), and
   - `phm/ORLANDO1_EG_TURN.phm` (turnbuckle, 15,192 B; geometry proven identical
     across venues, so one decode serves all).
4. Scale to Bannon units and export GLB to
   `~/workspace/bannon-rings-6-8/glb/tna_sixsided_ring.glb`
   (mat top 1.067 m, 18 ft / 5.486 m corner-to-corner, 2.7432 m/side,
   3 ropes at 20/38/56 in — ropes are procedural capsules in-game, so build them
   as cylinders at those heights; do not look for a rope mesh, none exists).
5. Alternative shortcut if Ghidra work stalls: run the game in PCSX2 on a machine
   with a GPU and capture the ring with Ninja Ripper / RenderDoc-style frame
   capture, then clean up — but that needs a Windows/GPU host, not this VM.

## 7. Files produced in this run

- `~/workspace/bannon-rings-6-8/TNA_EXTRACTION.md` — this file.
- `~/workspace/bannon-rings-6-8/tools/wad_parse.py` — WAD container parser.
- `~/workspace/bannon-rings-6-8/tools/tim_decode.py` — TIM→PNG decoder (PSMT8 unswizzle).
- `~/workspace/bannon-rings-6-8/tools/<LEVEL>_entries.tsv` — full WAD entry tables, all 7 venues.
- `~/workspace/bannon-rings-6-8/tim/<LEVEL>_<NAME>.png` — all ring-related TIMs, all venues
  (160 PNGs total: MAT/RING ×8, APRON ×2, FMAT ×2, TURN/POST/TURNPAD per venue).
- `~/workspace/bannon-rings-6-8/tim/EG_RING1–8.png`, `EG_TBKT.png`, `EG_CNV.png`,
  `EG_HOOK.png`, `EG_MPT.png`, `contact_sheet.png` — ORLANDO ring texture set.
- `~/workspace/bannon-rings-6-8/phm/<LEVEL>_<ENTRY>.phm` — raw PHM payloads
  (7 level PHMs + 7 turnbuckle PHMs).
- `~/workspace/bannon-rings-6-8/glb/` — no `tna_sixsided_ring.glb` was produced in this
  run (geometry not decoded). Note: `glb/` already contains earlier rings from prior
  work (`sixsided_impact.glb`, `sixsided_bannon.glb`, `sixsided_aaa.glb`,
  `eightsided_ring.glb`, `eightsided_cage.glb`, `faceclub_ring.glb`,
  `faceclub_arena.glb` — see `ADAPTED.md`/`INVENTORY.md`/`build_rings.py`); none of
  those are from the TNA disc extracted here.
- Source data (not deleted): RAR pieces + reassembled RAR + ISO under
  `~/workspace/bannon-tna-impact-ps2/staging/teardown/tna-impact/`.
- Python venv with trimesh/pygltflib (for the GLB step once PHM is decoded):
  `~/workspace/bannon-rings-6-8/.venv/`.

## 8. Tri counts / GLB

None — no GLB was produced because the PHM vertex encoding is not decoded.
Do not use invented geometry. Ring texture inventory (the part that IS done):
8 mat tiles 128×256 + 2 apron 256×128 + 2 floor-mat 256×128 + turnbuckle/post
textures per venue, all as PNGs in `tim/`.
