# TNA iMPACT! (PS2) — PHM ring decode

**Game:** TNA iMPACT!, Midway LA, 2008 — PS2 disc `SLES_551.50`.
**Source:** `~/workspace/bannon-tna-impact-ps2/staging/teardown/tna-impact/extracted/iso/`
(981 files; RAR reassembled SHA-256 `edc27224…`, verified).
**Venue decoded:** ORLANDO (Impact Zone) — `DATA/LEVELS/ORLANDO1.WAD` (2,469,056 B).
**Level PHM:** `phm/ORLANDO1_ORLANDO.phm`, 1,507,464 B, SHA-256 `d0f4b84f31b2…`
**Turnbuckle PHM:** `phm/ORLANDO1_EG_TURN.phm`, 15,192 B, SHA-256 `5d72a101e536…`
**Output:** `glb/tna_sixsided_ring.glb`, 1,066,044 B, 1,482 triangles.
**Decoded:** 2026-11-22. **Status:** ring geometry fully decoded and exported; see
§11 for what is still unresolved.

## 1. The PHA ≠ PHM correction (read first)

An earlier lane assumed a `0x200020` pointer-fixup routine decoded PHM vertices.
That is wrong. The fixup belongs to **PHA (animation)** data, which lives only in
ANIM WADs. PHM geometry is consumed directly by the renderer as raw **VIF packet
streams** for VU1; no fixup is applied to it.

- WAD chunk dispatcher: `0x218ae0` in `TNAPOV.ELF`.
- PHM handler: `0x204b58` — **lookup-only**: looks up `(name, "PHM")`, increments a
  refcount at `+0x20`, returns `*(object+0x28)`. It does not parse geometry.
- PHA handler: `0x1fff38`; fixup routine `0x200020` walks 36-byte records stepping
  `0x24` — that is the PHA record fixup, not a PHM vertex fixup.
- Other handlers (same dispatcher): BIN `0x1f16d0`, STG `0x213290`, F3D `0x1f9d80`,
  WRL `0x219a50`, TIM `0x22c998`, PAT `0x208d28`, GRP `0x205bc8`, SPP `0x22a8c8`,
  TXT `0x216c30`, FNT `0x1f9680`, SFX `0x21b7c0`, PHG `0x204b58`.

ELF: `TNAPOV.ELF`, 2,155,184 B, ELF32 LE MIPS, entry `0x1e8970`, single `PT_LOAD`
(file offset `0x1000`, vaddr `0x100000`; file offset = vaddr − `0xFF000`).
The binary uses 64-bit ops (`ld`/`sd`/`daddu`): disassemble in MIPS64 mode.
Ghidra 11.4.2 headless import with `MIPS:LE:64:default` succeeded
(project `tna64` in `work/ghidra64/`; analysis 97 s; decompile output
`/tmp/decomp.txt`, 1,235 lines). The older `tools/phm_decode.py` is superseded by
the strip finding in §3 — do not use it.

## 2. PHM layout

- Header + material table at `+0x118` (63-entry name table at `0x6b0`, 20-byte
  records, 12-byte name at `+8`).
- Node-table records: 16 bytes `{u32 b, u32 packet_start, u32 c, u32 d}`;
  `b & 0xffff == 0x000e`; `packet_start` points at a chain prologue (28 bytes
  before its first UNPACK at offset 0). A valid table record was found for all
  850 chains in ORLANDO.
- **Material index = `c >> 8`** (into the 63-entry name table); `c & 0xff ∈ {0,1}`;
  `c == 0` for 290 chains. Values 63–66 also occur (31 chains): IDX65 = exactly
  6 packets, all post-top caps (flat quads at Y=2.73, one per corner); IDX63/64/66
  are arena geometry (stands/barricade), not ring.
- Material blocks are `0x190` bytes starting at `0xc60`, but they are **not** in
  name-table order (e.g. block 62 = EG_SHADOW). Ordering unresolved; irrelevant
  to the GLB, which uses the name table.

### Material name table (63 entries, file order)

`EG_MT, EG_ANOUNCWALL, EG_CYLINDER, EG_POSTER01, EG_STANDS01, EG_STANDS03,
EG_VIDSCREEN, EG_TBKN, EG_TBKA, EG_CNV, EG_ANOUNCTBLE, EG_POSTER02, EG_POSTER05,
EG_SHADOW, EG_STANDS05, EG_STP, EG_RING4, EG_RING3, EG_RING2, EG_RING1, EG_RING7,
EG_RING6, EG_RING8, EG_RING5, EG_TNACOM, EG_FMAT, EG_FMAT2, EG_RP, EG_HOOK,
EG_LIGHTBLOOM, EG_CONFLOOR, EG_BRCDA, EG_STANDS02, EG_STANDS04, EG_STANDS06,
EG_BMLT, EO_PILLAR, EG_TNASIGN, EG_MPT, EG_POSTER04, EO_WALL, EG_BARRICADE,
EG_CTN1, EG_CTN2, EG_TUNNELFACE02, EG_ENTRNCHEEL, EG_ENTGLASS, EG_ENTSIDE,
EG_LIGHTSPOT, EG_ENTRNCTUBE, EG_ENTRNCWALK02, EG_RAMPHEELSUP, EG_RAMPHEELSLOW,
EG_SCAFFOLD, EG_ENTRNCSTAGE, EG_TUNNELFACE01, EO_ENTRANCESTRC, EO_ENTRANCEBACK,
EG_ENTRNCWALK01, EG_RAMPFACES, EG_LTCN, EG_LIGHTFLARE, EG_RAMPUPPER`

## 3. VIF packet stream (the vertex encoding)

The dense region is a continuous stream of PS2 VIF packets for VU1, each ending
in `MSCAL 0x10`. No GIF-tag scan matched; the data is VIF, not GIF.

Packet template (verified by exact-offset parsing):

| Step | VIF command | Data |
|---|---|---|
| prologue (optional, at chain/node boundaries) | `NOP, NOP, UNPACK S-32 (0x60) NUM=0 IMM=<addr>`, 1 word `0.0f`, `NOP, NOP, STCYCL 0x01000104` | — |
| header | `UNPACK V3-32 (0x68) NUM=1 IMM=0x8000` | 3 u32s `(N, N, 1)` — N = vertex count |
| positions | `UNPACK V3-32 NUM=N IMM=0x8002` | N float triplets (X, Y, Z), already in model/world space |
| UVs | `UNPACK V3-32 NUM=N IMM=0x8001` | N float triplets (U, V, 1.0) |
| normals | `UNPACK V4-16 (0x6d) NUM=N IMM=0x8003` | N × 4× s16 ÷ 4096; 4th always 4096 |
| vertex colors | `UNPACK V4-16 NUM=N IMM=0x8004` | N × 4× u16 ÷ 4096; 4th = 4096 |
| end | `MSCAL 0x14000010` | next packet starts immediately after, except at node boundaries where a prologue intervenes |

Counts, ORLANDO level: **6,678 packets, 28,413 verts, 850 chains**
(S-32 count = STCYCL count = 850). Turnbuckle: **54 packets, 282 verts, 3 chains**
(S-32 IMMs `0x1ce`, `0x11a`, `0x54` = 462, 282, 84).

### Topology — triangle strip (confirmed empirically)

N values include 4, 5, 7, 8, 10, 11 (not divisible by 3), ruling out a triangle
list. A mat quad packet (`@0x555ac`, N=4) gives the rectangle
[0..−2.622]×[0..−4.54] as a strip; a turnbuckle packet (`@0xc50`, N=8) traces a
ribbon wrapping a tube; strips chain across packets. Standard strip
triangulation applies: triangles (v0,v1,v2), (v1,v3,v2), (v2,v3,v4), …
alternating winding. **Winding verified in the builder: 469 packets agree with
the file normals, 0 disagree — no flip needed.** The VU program at MSCAL `0x10`
has NOT been disassembled; strip topology rests on this empirical evidence, not
on the VU code.

UV direction: V increases downward (V=0.124 at top Y=1.246, V≈1.0 at bottom
Y=0.034, from skirt packet `0x48f8c`), matching glTF convention — no V flip.
U reads left-to-right as seen from outside the edge — no U flip.

## 4. Ring geometry (game units; 1 unit = 0.5231 m at the chosen scale)

Regular hexagon, centre (0, ~1.323, 0), corner radius **R ≈ 5.244 units**.
Corners: (±5.245, 0), (±2.622, ±4.54). Positions are already in model/world
space — no per-node transform (or identity).

| Part | Game units | Metres (×0.5231) |
|---|---|---|
| Mat top (flat, normals +Y, UVs full [0,1] per tile) | Y = 1.323 | **0.692 m** |
| Arena floor (flat) | Y = 0.000 | 0.000 m |
| Posts: vertical square columns at all 6 corners | Y 0.015 → 2.734 | 0.008 → 1.430 m (0.738 m above mat) |
| Post outer faces | radius ≈ 5.35 units | ≈ 2.80 m |
| Turnbuckle pad bands (3 per corner) | Y ≈ 1.71–1.81, 2.15–2.25, 2.60–2.69 (centres 1.769, 2.209, 2.651) | 0.925, 1.155, 1.386 m |
| Apron top band | Y 1.266–1.323 | 0.662–0.692 m |
| Skirt panels (full height, whole hexagon) | Y ≈ 0.03 → 1.25/1.35 | 0.016 → 0.654/0.706 m |
| Corner-to-corner | 10.488 units | **5.486 m (18.0 ft)** |
| Flat-to-flat | 9.08 units | 4.752 m |

- **Mat:** 8 flat pieces — 4 inner quads + 4 half-triangles (hexagon = rectangle
  X[−2.622, 2.622] × Z[−4.54, 4.54] + 2 side triangles, each split top/bottom).
  Mapped chains: 188 = EG_RING7, 189 = EG_RING8 (left-bottom corner tri),
  297 = EG_RING6, 298 = EG_RING8 (right-bottom), 490 = EG_RING3 (left-top),
  495 = EG_MT, 637 = EG_RING3, 638 = EG_RING8 (right-top).
- **Posts:** materials EO_PILLAR (4 corners) and EG_BMLT (2 corners).
- **Apron:** top edge band (RING1/2/5/8 + MT/TNASIGN decals) plus 21 mid-edge tall
  skirt faces + corner patches, alternating EG_MT (grey) and EG_TNASIGN (red
  logo) panels, hanging slightly outside the mat edge (Z ≈ −4.6 vs mat edge −4.54).
- **Turnbuckle pads:** 3 stacked bands per corner (materials RING4/5/8, FMAT,
  FMAT2, STANDS02, SHADOW) plus EG_MT vertical straps Y 1.33–2.67 (2 per corner).
  The level PHM already contains post/turnbuckle geometry at all 6 corners.
- **Under the mat:** essentially nothing — only 1 tiny 0.1×0.1 quad at the origin
  (Y=0, EO_PILLAR), excluded as a centre marker. The ring underside is open in
  the file.
- **Ropes:** procedural physics capsules in-game (ELF strings
  `SetRopeCapsuleTop/Bottom/Radius`, `RopeLockBone`, …); `DATA/EO_ROPES.WAD` is
  0 bytes. **No rope mesh exists in the file.** See §8 for what the GLB does.

## 5. Turnbuckle file (`ORLANDO1_EG_TURN.phm`)

54 packets, 282 verts, 174 strip tris, 3 chains:

| Chain | Packets | Verts | Tris | Material |
|---|---|---|---|---|
| 1 (pro `0x760`, S-32 IMM `0x1ce`) | 24 | 163 | 115 | EG_CNV |
| 2 (pro `0x2450`, S-32 IMM `0x11a`) | 25 | 90 | 40 | EG_HOOK |
| 3 (pro `0x3600`, S-32 IMM `0x54`) | 5 | 29 | 19 | EG_TBKT |

Local bounds: X[−0.917, 0.035], Y[−0.157, 0.072], Z[−0.195, 0.187]
(span 0.952 × 0.229 × 0.382 units). **Placement/orientation in the level is NOT
established**, and the level's baked corner geometry already includes
turnbuckle pads/posts, so EG_TURN is **not separately instanced in the GLB**
(documented as redundant/unresolved, not guessed).

## 6. Textures (decoded TIM PNGs — the only texture source used)

All ring materials have PNGs in `tim/`, decoded with `tools/tim_decode.py`
from the ORLANDO1 WAD. Fresh decodes matched existing PNGs byte-for-byte for
EG_CNV, EG_HOOK, EG_RP (md5-verified) — the decode path is verified.
Decoded this session: EG_MT (32×32, solid mid-grey, mean RGB 90/93/98),
EG_TNASIGN (32×128, red logo on transparent), EG_TBKN (128×128), EG_TBKA
(128×128), EG_STANDS02 (64×64), EG_SHADOW (64×64, black with soft alpha
falloff — a shadow decal), EG_BMLT (32×32), EO_PILLAR (64×64).
Already present: EG_RING1–8 (128×256, light-grey canvas, mean RGB ~197–205,
verified smooth), EG_CNV, EG_HOOK, EG_MPT, EG_RP (red rope texture),
EG_FMAT/FMAT2 (dark floor mat).

**Texture-decode caveat (not blocking):** detailed TIMs (posters, TNASIGN, TBKN)
show fine speckle/static at full resolution while large-scale structure is
correct (TBKN horizontal bands, TNASIGN red vertical band, SHADOW black/white
dither, RING tiles smooth). Tested and ruled out: full-page vs compact
unswizzle, blockTable vs linear block order, columnTable transpose/identity,
CLUT-permutation hypotheses — none produced a coherent poster/logo; the palette
structure itself is clean (TNASIGN palette = transparent + gold gradient +
opaque red gradient). The fine-detail speckle may be a swizzle subtlety in the
decoder or genuine grunge/photo content at 64×64. The big visible surfaces
(RING canvas, MT, FMAT, RP) are verified smooth/correct. The textures used are
from the real game files either way.

**Vertex colours were skipped in the GLB** (mostly grey shading ~0.87–1.0;
textures carry the appearance). Mat-quad colours checked: 0.941 grey, one
vertex 0.98/0.972/0.878 — all bright; skipping them does not change the look
materially.

## 7. The GLB — `glb/tna_sixsided_ring.glb`

Builder: `work/build_tna_ring.py` (venv `.venv/`, trimesh 5.2.2, pygltflib),
from `/tmp/orlando_packets.json` (all 6,678 packets) and
`/tmp/orlando_chains.json`.

- **Size:** 1,066,044 B. **Triangles:** 1,482 (1,194 from PHM packets + 288 rope
  tris). **Verts:** 2,424 (2,136 PHM + 288 rope). **17 meshes / 17 materials /
  17 embedded textures / 17 nodes.** All textured, doubleSided; TNASIGN and
  SHADOW use alphaMode BLEND.
- **Reload verified** (venv python, trimesh): scene bounds X ±2.849 m,
  Y 0.008–1.430 m, Z ±2.469 m. Mat tiles at Y = 0.692 m. Post tops at 1.430 m.
- Ring packet selection (471 packets, 2,136 verts): MAT 8 pkts / 28 verts;
  BAND (apron top band + edge decals) 68 / 298; SKIRT 29 / 154; POSTS 24 / 96
  (EO_PILLAR 16, EG_BMLT 8); STRAPS 12 / 48; PADS 324 / 1,488 (STANDS02 135,
  FMAT 78, FMAT2 33, RING5 26, RING8 26, SHADOW 13, RING4 13); CAPS 6 / 24
  (IDX65 post-top caps — see §11).
- Per-material mesh counts (verts/tris): EG_BMLT 40/20, EG_FMAT 300/144,
  EG_FMAT2 177/111, EG_MT 254/138, EG_RING1 4/2, EG_RING2 4/2, EG_RING3 7/3,
  EG_RING4 50/24, EG_RING5 104/50, EG_RING6 4/2, EG_RING7 4/2, EG_RING8 125/59,
  EG_SHADOW 50/24, EG_STANDS02 711/441, EG_TNASIGN 222/132, EO_PILLAR 80/40,
  ropes 288/288.
- **Textured verification renders** (software rasterizer, no GL needed;
  `work/renders/`): aerial 3/4 and side views. Own-eyes check: hexagonal
  light-grey mat (7 light tiles + 1 mid-grey EG_MT tile, faithful to the file),
  red rope loops, grey posts, dark skirt with red TNASIGN panels. All 8 mat
  tiles sampled at their centroids and confirmed rendering with the correct
  texture. No grey/untextured render was produced or shown in this lane, per
  the owner correction (2026-11-22).
- The existing `glb/sixsided_impact.glb` (138,616 B) is a **procedural
  placeholder** ring, not the decoded ring. It was not overwritten.

## 8. Scale decision (flagged — see §9)

Uniform **×0.5231** (5.486 / 10.490), from the owner hex-scale decision recorded
2026-11-22: "scale it how actual games do it — ×1.0 true scale, shrink gameplay
rect to hex bbox (5.486 × 4.752 m), do not inflate ring to 31.5 ft."
Mat top lands at **0.692 m**, post top at 1.430 m absolute (0.738 m above mat).
This **conflicts with the task's "mat 1.067 m"**: the game's ring is
proportionally wider/lower than the 2K26 ring (uniform scale from radius gives
mat 0.693 m; uniform scale from mat height gives corner-to-corner 8.45 m /
27.7 ft). Non-uniform scaling was rejected — it distorts posts/turnbuckles and
contradicts "×1.0 true scale". **Do not present either scale as owner-approved
for this ring; the owner has not ruled on the discrepancy.**

## 9. Rope decision (flagged — owner decision point)

Ropes are procedural 8-sided hexagonal prisms (18 edges: 6 per loop × 3 loops),
r = 0.02 m, EG_RP texture, at the game's own turnbuckle-pad band heights —
absolute Y 0.925, 1.155, 1.386 m (0.233, 0.463, 0.694 m above the mat). **NOT**
the literal 20/38/56 in (0.508/0.965/1.422 m above mat), because the decoded
posts top out at 0.738 m above the mat — 20/38/56 in ropes would float above
the posts (top rope 1.422 m above mat vs post top 0.738 m). The pad bands ARE
the rope attachment points in the file. **Owner call needed: keep ropes at the
pad heights (faithful to the file) or raise posts/ropes to 20/38/56 in.**

## 10. Decisions flagged for the owner

1. **Mat height:** 0.692 m (uniform ×0.5231 from the 5.486 m hex bbox) vs the
   task's 1.067 m. Uniform-from-height would make the ring 8.45 m / 27.7 ft
   corner-to-corner.
2. **Rope heights:** at the pad bands (0.233/0.463/0.694 m above mat) vs
   20/38/56 in (0.508/0.965/1.422 m above mat) — the latter floats above the
   decoded posts.
3. **Branding:** per the owner direction, all TNA/IMPACT branding must be
   rebranded to Bannon canon before this ring ships in Bannon — no
   WWE/AAA/IMPACT branding stays. The GLB currently carries the real TNA
   textures (EG_TNASIGN etc.) as decoded; rebranding is a separate step.

## 11. Unresolved / assumptions (do not present as fact)

- The VU program at MSCAL `0x10` has **not** been disassembled; strip topology
  rests on empirical packet evidence + the 469/0 winding check.
- S-32 IMM values (462/282/84 in the turnbuckle; 850 values in ORLANDO),
  node-table `b` field (high-half values 0–25 seen), node-header counts
  (171 in the turnbuckle node), and the 12-float header/node records are
  observed but unexplained.
- **IDX65 cap material assumption:** the 6 post-top cap packets (flat quads at
  Y=2.73) have material index 65, outside the 63-entry name table. In the GLB
  each cap is assigned the nearest post's material (EO_PILLAR or EG_BMLT) — a
  documented fallback, not from the file.
- Turnbuckle `EG_TURN.phm` placement/orientation in the level is not
  established; not instanced in the GLB (§5).
- TIM fine-detail swizzle caveat (§6).
- Vertex colours skipped in the GLB (§6).
- Material-block ordering (blocks at `0xc60` not in name-table order) unresolved.
- Only the ORLANDO venue was decoded. The other 6 venue WADs
  (ARMORY1, ENGLAND1, FREEDOM1, JAPAN1, MEXICO1, VEGAS1) each have their own
  big + turnbuckle PHM; ENGLAND's EE_TURN differs from ORLANDO's EG_TURN in
  only 22 of 15,192 bytes. Cross-venue decode was not attempted.

## 12. Files

- `TNA_EXTRACTION.md` — prior lane's extraction notes.
- `tools/wad_parse.py`, `tools/tim_decode.py` — WAD/TIM tooling.
- `tools/phm_decode.py` — older, partial; **superseded**, do not use.
- `phm/` — 14 raw PHM files (7 venues × level + turnbuckle).
- `tim/` — 160+ decoded PNGs (incl. 8 decoded this session).
- `glb/tna_sixsided_ring.glb` — the decoded ring (1,066,044 B, 1,482 tris).
- `glb/sixsided_impact.glb` — procedural placeholder (not the decoded ring).
- `work/build_tna_ring.py` — the GLB builder.
- `work/ghidra64/` — Ghidra project `tna64` (MIPS64, good).
- `work/ghidra/` — Ghidra project `tna` (MIPS32, disassembly broken) + `DecompileFuncs.py`.
- `work/renders/tna_ring_aerial.png`, `work/renders/tna_ring_side.png` —
  textured verification renders.
- Tools: `~/workspace/tools/ghidra_11.4.2_PUBLIC/` (Ghidra 11.4.2),
  `~/workspace/tools/jdk-21.0.13.1+2/` (Temurin JDK 21).
- Scratch: `/tmp/orlando_packets.json` (6,678 packets), `/tmp/orlando_chains.json`
  (850 chains), `/tmp/orlando_chain_mat.json`, `/tmp/decomp.txt` (1,235 lines),
  `/tmp/render_tna.py` (software rasterizer), `/tmp/ghidra64-*.log`.
- ELF: `~/workspace/bannon-tna-impact-ps2/staging/teardown/tna-impact/extracted/iso/TNAPOV.ELF`.
