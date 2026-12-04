# Six- and eight-sided rings — got another way, adapted for Bannon

Owner, 2026-11-22: "You can get the six-sided mod and all the other mods
and all those things from one two three and four you can go get them another
way either from other games in 2k26 or other stuff pretty much you can make
it work you can go get that stuff you can go find someone else's or for a
different game and make it work for this game somehow"

"One two three and four" = the four still-not-in-hand items from
`INVENTORY.md` §5. This file records how each one was got another way.
Everything below is in `~/workspace/bannon-rings-6-8/`.

## 0. Correction to the earlier inventory

`INVENTORY.md` §1 said the Def Jam Face Club parameters "agree with the
TNA dimensions used to build the GLBs". They do not agree exactly:

| | TNA / AAA six-sided (build_rings.py) | Def Jam Face Club (arena.json) |
|---|---|---|
| Rope-line apothem | 2.743 m | 3.5 m |
| Side length | 2.743 m | 4.041 m |
| Corner-to-corner | 5.486 m (18 ft) | 8.083 m |
| Mat height | 1.016 m | 1.05 m |
| Rope heights above mat | 0.508 / 0.965 / 1.422 m | 1.36 / 0.88 / 0.40 m |
| Apron outer apothem | 3.048 m | 4.3 m |

The Face Club ring is a materially bigger ring. Both are real six-sided
rings from real games; they are different rings. Do not treat one as the
other's dimensions. The earlier `viewer/render.html` `sixsided` scene also
had a bug: it used the rope heights 24.1/19.3/14.5 dm as heights *above the
mat* — they are absolute heights from the floor. Above the mat they are
13.6/8.8/4.0 dm. `faceclub_ring.glb` uses the corrected values.

## 1. TNA Impact! PS2 ring geometry

**Partially done 2026-11-22 — the disc is fully extracted and the ring
assets are located, but no `tna_sixsided_ring.glb` was produced: the ring
geometry lives in a proprietary `PHM` model format whose vertex encoding
is not decoded yet. No geometry was invented.** Full report:
`TNA_EXTRACTION.md`.

### What was completed
1. **RAR reassembled + SHA verified; RAR5 extracted; ISO extracted
   (981 files).** Install used: `apt-get install -y unrar` (7.0.7,
   RAR5 OK), `apt-get install -y p7zip-full` (7z 23.01, ISO/UDF read
   OK). `reassemble.sh` needed `sh reassemble.sh` (not executable as
   shipped). Pieces were NOT deleted.
   - Reassembled RAR5: `~/workspace/bannon-tna-impact-ps2/staging/teardown/tna-impact/reassembled/tna-impact-ps2.rar`,
     3,516,743,481 B, SHA-256 `edc27224…` (matches MANIFEST.tsv).
   - ISO (UDF 1.5): `…/extracted/TNA impact - Total Nonstop Action Wrestling.iso`,
     3,780,509,696 B; contents `…/extracted/iso/`, 981 files.
   - Game: TNA iMPACT! Total Nonstop Action Wrestling, Midway Studios
     Los Angeles, 2008, European build SLES_551.50, created 2008-07-22.
     Boot ELF `SLES_551.50` (3,570,576 B), game ELF `TNAPOV.ELF`
     (2,155,184 B). ELF strings confirm ropes are **procedural physics
     capsules**, not meshes (`SetRopeCapsuleTop/Bottom/Radius`,
     `RopeLockBone`, `RopeMassesFloatParam`, `SetPawnInRing/OutOfRing`).
     So the ring mesh = mat + apron + posts + turnbuckles only, and
     `DATA/EO_ROPES.WAD` is 0 bytes — no rope mesh exists anywhere.
2. **Midway WAD container format fully reverse-engineered** (working
   parser saved: `tools/wad_parse.py`). Entry = 16-byte ASCII name,
   NUL-padded, then chunks; chunk = 4-byte magic (`XXX\0`), u32 size,
   8-byte sub-header (`u32 0`, `u32 0x80000000 | id`, ids increment by
   2 per entry), then payload. Chunk types: `GAM` (level logic), `TIM`
   (texture), `PHM` (3D model). Validated end-to-end on all 7 level
   WADs, SHELL.WAD (706 entries), IGCOMMON.WAD (45 entries). Entry
   tables: `tools/<LEVEL>_entries.tsv`.
3. **Ring assets located, per venue.** Level WADs:
   `extracted/iso/DATA/LEVELS/{ARMORY1,ENGLAND1,FREEDOM1,JAPAN1,MEXICO1,ORLANDO1,VEGAS1}.WAD`
   (1.99–3.10 MB each). Every venue WAD contains one big `PHM` (the
   whole arena incl. the six-sided ring) + one small `PHM` (the
   turnbuckle model) + one `GAM` (level logic, waypoint graph ~115
   `G_Waypoint_NN` + lights; no ring geometry — GAM tail floats include
   2.7/2.8, close to the 2.7432 m ring radius but not confirmed as ring
   data). Raw PHMs saved: `phm/<LEVEL>_<ENTRY>.phm` (7 level PHMs,
   961,144–1,798,600 B; 7 turnbuckle PHMs, 15,192 B in 5 venues,
   Mexico 18,744 B, Armory 23,560 B).
   - **Cross-venue proof:** ORLANDO `EG_TURN` vs ENGLAND `EE_TURN`
     differ in only **22 of 15,192 bytes** — sub-header id + material
     names + 2 material-slot records. The turnbuckle geometry is
     byte-identical across venues, so one decode serves all.
4. **TIM texture format fully decoded** (PSMT8 + CLUT, PCSX2 swizzle;
   tool `tools/tim_decode.py`). All ring textures for all 7 venues
   extracted as PNGs and visually verified (160 PNGs in `tim/`):
   8 mat/canvas tiles `*MAT1–8` / `*RING1–8` (128×256, all 8 distinct
   per venue), `*APRON1/2` (256×128, 3 mips), `*FMAT/FMAT2` (256×128,
   floor mat), `*TURNPOST` / `*TURN*` / `*TURNPAD` / `*POST`
   (turnbuckle + post), plus `*MATEDGE1/2` (Mexico), `*RINGSTEPS`
   (England), `*RP` (ring post? 128×64, 2 mips). ORLANDO set as
   `tim/EG_RING*.png`, `EG_TBKT.png`, `EG_CNV.png`, `EG_HOOK.png`,
   `EG_MPT.png`, `contact_sheet.png`. Verified visually: `EG_POSTER01`
   unswizzles to a coherent crowd photo, `EG_MPT` to brushed metal,
   `EG_RING1–8` to light-grey speckled canvas.

### The blocker — PHM vertex/index encoding, not decoded
- `PHM` partially mapped (header, material table, node records) from
  ORLANDO `EG_TURN` (15,192 B) and the ORLANDO level PHM: 8-byte
  sub-header, `+0x08`: `u32 0, u32 8`, `+0x10`: `u32 0x00400000` then
  12 floats (bounds/transform record, not a rotation matrix), table at
  `+0x50…` of offsets into the data region (0x600 = start of dense
  data), material name table at `+0x118` (20-byte records), material
  slots at `+0x200`, `+0x390`, …, region `+0x158…` of 1.0/0.0 floats
  (UV/colour data), dense data `+0x600` to end (13,592 B in the
  turnbuckle).
- Ruled out by exhaustive scan: no run of ≥50 consecutive float XYZ
  triples in [−3,3] at any start offset, any stride 12–48; no s16
  fixed-point (÷4096) vertex runs; only 10 float runs ≥36 floats in the
  whole file, all before 0xC00. Vertices are NOT plain strided
  float/s16 XYZ — the dense region is most likely GIF-packet records
  or a packed/quantized layout that needs the loader code to interpret.
- No public tool decodes it: MKSM Studio (OGmidway) application source
  is NOT distributed (docs repo only); mksm-recomp (GPL-3.0, cloned to
  /tmp/mksm-recomp) covers recompilation/runtime and WAD boot, not PHM;
  no Noesis plugin exists for TNA PHM.

### Exact next step
1. Install Ghidra on the VM, load `extracted/iso/TNAPOV.ELF` (PS2 MIPS,
   2,155,184 B).
2. Find the PHM loader: search for the `PHM` chunk-magic comparison
   and the `0x80000000`-based pointer fixups; the loader reads the node
   records at PHM `+0x50…` and the material table at `+0x118` and walks
   the pointer-linked nodes (offsets 0x600/0x690/0x6a0/0x6b0 seen in
   EG_TURN).
3. Recover the vertex record layout from that function (expected:
   GIF-packet ST/RGBAQ/XYZ2 quads or a packed VU1 layout), then decode
   `phm/ORLANDO1_ORLANDO.phm` (whole arena, isolate ring sub-meshes by
   material `EG_RING*` / `EG_TBKT` / `EG_CNV` / `EG_HOOK` and the
   `EG_TURN` model) and `phm/ORLANDO1_EG_TURN.phm`.
4. Scale to Bannon units and export GLB to
   `glb/tna_sixsided_ring.glb` (mat top 1.067 m, 18 ft / 5.486 m
   corner-to-corner, 2.7432 m/side, 3 ropes at 20/38/56 in built as
   cylinders at those heights — ropes are procedural capsules in-game,
   do not look for a rope mesh).
5. Alternative shortcut if Ghidra stalls: run the game in PCSX2 on a
   machine with a GPU and capture the ring with Ninja Ripper /
   RenderDoc-style frame capture — needs a Windows/GPU host, not this VM.

### Files from the TNA lane
- `TNA_EXTRACTION.md`, `tools/wad_parse.py`, `tools/tim_decode.py`,
  `tools/<LEVEL>_entries.tsv`, `tim/` (160 PNGs + contact sheet),
  `phm/` (14 raw PHMs), `.venv/` (trimesh/pygltflib, for the GLB step
  once PHM is decoded).

## 2. Def Jam Face Club — model.arena converted to GLB

**Done 2026-11-22.** The conversion is real, not a rebuild from parameters.

### Source
- `source/defjam-face-club-six-sides/def-jam-vendetta-recomp-master/standard/arenas/THE FACE CLUB SIX SIDES/model.arena`
  (2,774,816 B, Def Jam Vendetta recomp v0.7.3, GPL-3.0,
  https://github.com/jcsix694/def-jam-vendetta-recomp)
- `arena.json` in the same folder: 6 sides, rope distance 35 dm, mat
  height 10.5 dm, rope heights 24.1/19.3/14.5 dm, slump 31 dm, apron
  inner 34 / line 38.5 / outer 43 dm, ring side 41 dm, outside wall 77 dm.
  All Def Jam units are decimetres (1 dm = 0.1 m).

### How the format was decoded
`model.arena` is the recomp's `DJARENA1` format, documented in the
recomp's own source
(`overrides/vendetta_arenas.cpp`, `loadModArena` / `readMesh` /
`readBatch` / `sceneParts`, and `overrides/vendetta_ring.cpp`,
`buildRing` / `parse`):
- Header (0x40 bytes): magic `DJARENA1`, venue id 7 at 0x0C, then
  offset/length pairs at 0x10 scene, 0x18 textures, 0x30 crowd people,
  0x38 crowd clips. (0x20/0x28 are not scene data — see below.)
- Scene: u32 part count, then entries `{id i32, rel-offset u32}` at
  0x14 + 8i; object file offset = entry + 4 + rel-offset. 29 parts.
- Each mesh object: u32 QWC at +0, VIF1 stream at +0x80, length
  QWC×16 bytes. Batches are VIF `UNPACK V4-32` (FLG) to VU0 followed
  by `MSCALF 0xC` (stride 3, with colour) or `0x10` (stride 2).
  A batch: bounding box (2 quads), `{strips, loose, vertex count,
  material}` (4 u32), then vertices of 3 quads each
  `{(s,t,1,1), colour, position}` (stride 3) or 2 quads (stride 2),
  then triangle strips (u32 VU-address indices, resolved as
  `(address − (top+3)) / stride`, top = 0x200 even / 0x100 odd) and
  loose triangles. Strip triangulation flips every other triangle,
  as the VU kernel does.
- Vertex positions are already venue-space (the matrix the kernel
  applies holds view×projection, not an object transform), Y-up,
  w = 1.0 for every vertex checked. Colours are PS2 floats 0–127.
  UVs are (s, t) as stored.

Parser: `work/djarena_parse.py` (follows the C++ exactly).
Converter: `work/djarena_to_glb.py`. Summary:
`work/faceclub_summary.json`, raw batches `work/faceclub_batches.pkl`.

### What is in the scene, and what was left out
- Real scenery meshes (8 parts, kept): part 0 venue main (6,247 tris),
  11 (112), 12 (168), 50 floor plane (600), 60 venue sign (10),
  61 venue backdrop (26), 98 shadow floor (124), 99 shadow floor (432).
  **Total: 7,719 tris, 10,856 verts.**
- Left out, with reason: parts −1 (`BBD ` picture-card directory) and
  −2 (`LIT ` lights) are header structs, not meshes; part 2 is the
  ropes object (rope bones, not a VIF mesh — its first u32, 5248, is
  not a stream length: 5248×16 B far exceeds its 12,464 B slot);
  parts 1000–1005 / 1020–1025 / 1040–1045 are small float-data objects
  (lights/pictures, 8–21 QWC, stream starts with float data, no VIF
  mesh codes). A first parse that did not validate QWC against the
  next object's boundary misread −1/−2 as the whole venue — that
  result was wrong and was discarded, not kept.
- Venue extents (from the geometry): x ±17.9 m, z −37.2…+33.1 m,
  y up to 18.7 m. Shadow floor: ±8.04 m, y 0…1.05 m — the 1.05 m top
  is exactly the arena.json mat height, which confirms the dm scale
  and the world-space reading.
- Textures are NOT mapped yet: batch material slots (values 0, 83–103,
  …) are GS texture slots; the two PNGs in the arena's `textures/`
  folder (`@22BE.png`, `@23F7.png`) are named by GS address and are
  kept as source. The GLB carries the real vertex colours (0–127 → /127)
  and real UVs instead. Black patches in the renders are dark vertex
  colours on untextured quads, not missing geometry.

### Files
| File | What | Tris | Bytes |
|---|---|---|---|
| `glb/faceclub_arena.glb` | Face Club venue scenery, real geometry from model.arena, 8 meshes (venue_main, venue_part11/12, floor_plane, venue_sign, venue_backdrop, shadow_floor, shadow_floor_b), POSITION/NORMAL/TEXCOORD_0/COLOR_0, dm→m | 7,719 | 621,240 |
| `glb/faceclub_ring.glb` | The fight ring built from arena.json exactly as the recomp builds it (vendetta_ring.cpp buildRing): 6 sides, side 4.041 m, mat 1.05 m, ropes 1.36/0.88/0.40 m above mat, posts at 4.1 m apothem, apron to 4.3 m apothem, steel steps. Colours are Bannon's (dark mat, red ropes/pads), not the original's — original textures unmapped, see above. | 864 | 77,124 |

### Renders — real geometry, not schematics
`renders/faceclub_arena_wide.png`, `faceclub_arena_close.png`,
`renders/faceclub_ring_wide.png`, `renders/faceclub_ring_close.png`
(1280×720, three.js r160 GLTFLoader, headless Chromium/SwiftShader,
same pipeline as the other rings; scenes `faceclub_arena` /
`faceclub_ring` added to `viewer/render.html`, GLBs copied to
`viewer/glb/`). Render tri counts match the GLB counts exactly
(7,719 / 864), 0 errors. Visually checked: the arena is a coherent
club interior (walls, trusses, tables, chairs, people figures, stage);
the ring is a clean hexagon, 6 posts, 3 ropes at the right heights,
pads, steps. Caveat: the viewer sets materials DoubleSide, so the
renders do not prove single-sided winding — verify winding in
Bannon's loader if it uses single-sided materials.

## 3. ChucketCharls64 six-sided mod — the alternative, not the file

**Not bought, not bypassed.** The actual 2K26 six-sided mod file is
ChucketCharls64's, Patreon early access ($5/mo starting, Discord
`#early-access-mods`), no public download found. The closest
equivalents now in hand, adapted to the mod footage's look:

| Mod-footage look | Equivalent in hand | File |
|---|---|---|
| AAA six-sided, yellow mat, BARDAHL, turquoise ropes | Bannon-built GLB to the mod's published dimensions and footage colours | `glb/sixsided_aaa.glb` (864 tris) |
| IMPACT six-sided, blue ropes | Bannon-built GLB, same dimensions | `glb/sixsided_impact.glb` (864 tris) |
| Six-sided ring, real game geometry | Def Jam Face Club ring, converted from the real file (bigger ring — see §0) | `glb/faceclub_ring.glb` (864 tris) |
| Six-sided ring, real game geometry | TNA Impact! PS2 ring | §1 — pending extraction lane |

These are mod replicas / adapted equivalents, labelled as such. Per
the rebrand direction (no WWE/AAA/IMPACT branding stays on a ring in
Bannon), the Bannon-canon rebrand of these rings (LUCHA ETERNAL
six-sided, OCTAGON eight-sided) is a **separate step**, not done here.

## 4. Wiring the 6/8-sided GLBs into Bannon

**Research + draft patch done 2026-11-22, nothing pushed to the repo.**
Full plan: `wiring/WIRING_PLAN.md`. Draft brick + 7 patches + 2 arena
specs in `wiring/`.

### What the repo already has
- Unreal side is already shaped for this: `EBannonRingShape` is
  `{FourSided, SixSided, Octagon, None}`, `FBannonRingSlot` already has
  `FenceHeightCm`, `arena_spec_bridge.ts` already handles `ringShape` /
  octagon.
- Rope chains for N-sided rings already exist and work: the procedural
  hex brick (`tools/wwe2k26/bricks/BANNON_CREATE_ARENA_2K26.html`)
  builds 18 chains with `run:'h'` and wraps `coupleRopes` / `_ropeEdge`
  / `ropeHit` / `updateRopes` with N-gon nearest-edge math. The draft
  brick reuses that format, generalised 6 → N sides.

### Gaps the patch closes
1. **No creator picker at all** — `ArenaCustomizer.tsx` has no ring
   size/shape control and nothing ever sets the bridge's `ringSizeId` /
   `ringShape`. Patch adds Size + Shape + GLB-variant rows in the Ring
   & Mat tab (per `ARENA_SUITE_UI_FLOW.md` §1.7).
2. **No web loader** for the GLBs — draft brick
   `wiring/BANNON_RING_NSIDED.html`: single-GLB ring swap, exclusive
   with the 2K kit, mat-top offset, stage-side yaw (−120° hex /
   −112.5° oct), N-sided `'h'` chains (18/24), N-gon rope-catch wraps,
   `rebuildRing()` after attach, barricade-trigger remap (hex 5.49 m /
   oct 7.01 m), hex 14–20 ft XZ scale, `localStorage
   'bannon_ring_variant'`.
3. **No UE builder path for SixSided** — `BuildRing` builds a square
   mat + 4-corner posts for it, and the octagon cage branch returns
   before the steel steps. Patch adds an N-gon `BuildRing` branch
   (N posts/ropes/pads/aprons/steps) and steps to the caged-octagon
   branch.
4. **Neither deploy list contains the rings dir** — patch adds
   `assets/reference/modhunt/glb/rings` to **both**
   `build_deploy_tree.py` `WHOLE_DIRS` and `bundle_apk_assets.cjs`.
   The lane also found a discrepancy: HANDOFF/CLAUDE.md claim "all six
   dirs" were added to `WHOLE_DIRS`, but at head `eb352e4` it is still
   just `["assets/moves/clips", "assets/mocap"]` — neither the 2K26 kit
   dir nor any rings dir is listed. The patch adds the rings dir; the
   2K kit gap is flagged, not fixed here.

### Two must-fix findings in the GLBs — both fixed in this lane
1. **Steel steps were inverted** (ascended away from the ring: 0.30 m
   step nearest the apron, 0.90 m farthest — the 2K stairs GLB has its
   tall end toward centre, and PR #369 agrees). Fixed in
   `build_rings.py`: nearest step is now the top tread (0.90 m),
   farthest the bottom tread (0.30 m). All 6 ring GLBs rebuilt
   (tri counts unchanged), steps verified numerically (nearest 2.82 m
   from centre / 0.90 m top; farthest 3.38 m / 0.30 m top) and
   visually in the re-render. The same fix is in
   `wiring/patches/build_sixsided_ring-steps.patch` for the repo's own
   builder, which had the same bug.
2. **GLBs carried no UVs**, so no canvas mat/apron art could be
   applied. Fixed: `build_glb` now writes planar `TEXCOORD_0`, 0–1
   over the mesh bbox on each face's dominant plane (mat top / skirt
   get usable canvas UVs; ropes/posts get a planar projection).
   Verified present in all rebuilt GLBs.

### GLB placement
`assets/reference/modhunt/glb/rings/` (alongside the existing
`sixsided_ring.glb`), **not** `assets/reference/wwe2k26/glb/arena/`
(that is for CAK-extracted files). Binaries cannot go through the
GitHub text push — push via git from the VM (`cp` the GLBs,
`git add/commit/push` on `muse/web-upgrade`); exact commands are in
the plan §3. Total for the 5 original GLBs ~0.4 MB; with the two Face
Club GLBs ~1.1 MB. Note: the wiring lane did not cover
`faceclub_ring.glb` / `faceclub_arena.glb` (not in its task list) —
they are placed the same way, same dir.

### Verification done by the wiring lane
All 7 patches dry-run OK against files fetched at head `eb352e4`,
then applied in a sandbox copy and re-checked (`node --check` /
`py_compile` clean, patched `octagon.json` parses, braces balanced).
The brick's JS passes `node --check` and a stub-harness run: hex
attaches at y=−1.016, yaw −120°, 18 chains, apothem 2.376; 14 ft →
scale 0.778; cage → 0 chains; off → detaches.

### Still blocked / owner decisions (wiring plan §7)
- **Hex scale — the blocking decision**: at true 18 ft the hexagon
  does **not** contain the 7×5 m gameplay rect (rect corner 4.30 m vs
  hex apothem 2.376 m). The procedural hex brick scales ×1.75 to a
  31.5 ft ring (apothem 4.158 m, corner 4.80 m); DJV scale is ×1.20.
  Options: scale the GLB ×1.75, scale ×1.20, or shrink the gameplay
  rect. Owner call — not decided here.
- **LUCHA rebrand** (Bannon GLB is a stand-in; AAA/IMPACT replicas must
  not be canon) and **roped-octagon brand** (RISING vs IRONDOJO is open;
  only LUCHA six-sided is owner-confirmed).
- **Cage fence 2.40 m vs spec 1.753 m**; **octagon mat 1.067 vs
  `octagon.json` 91.4 cm**; **one vs two staircases** (GLBs bake one;
  square default is two).
- **Live match camera**: `BANNON_v150.html` is 7.97 MB — too large for
  the read tool and not code-search-indexed, so no live-camera change
  is drafted; plan §5 gives preset scale factors by bounding radius
  (oct ×1.178, hex ×0.744, hex×1.75 ×1.301) as arithmetic only.
- **No in-browser test, no `tsc`, no UE compile** in this environment;
  barricade *visuals* (not just triggers) still sit at the square line;
  `ringPostColors` is still a 4-tuple for 6/8-post rings.
- Rope heights: GLB ropes are TNA 0.508/0.965/1.422 m above the mat,
  **not** the 2K 0.46/0.91/1.37 m — chains must be built at the TNA
  heights or the live ropes will sit up to 5 cm off the GLB ropes.

### Wiring deliverables
- `wiring/WIRING_PLAN.md` — full plan, geometry table, camera numbers,
  owner decisions (§7), work order.
- `wiring/BANNON_RING_NSIDED.html` — draft web brick.
- `wiring/patches/` — `arena-customizer.patch`,
  `arena_parts_2k.patch`, `arena_spec_bridge.patch`,
  `unreal-builder.patch`, `deploy.patch`,
  `build_sixsided_ring-steps.patch`, `octagon-json.patch`.
- `wiring/arenas/lucha_six_sided.json` (LUCHA six-sided spec draft,
  Bannon GLB stand-in; `lucha.json` itself untouched pending owner
  approval), `wiring/arenas/octagon_roped.json` (roped octagon spec
  draft).

## 5. Hand-off to the actual-arenas artifact

[To be completed by the parent agent: add six/eight-sided sections
to the `bannon-actual-arenas-from-game-files` artifact with the real
renders below. The artifact builder owns that page; this file is the
handoff package.]

- Face Club arena (real Def Jam file): `renders/faceclub_arena_wide.png`
  + `renders/faceclub_arena_close.png`, GLB `glb/faceclub_arena.glb`
  (7,719 tris, 621,240 B), source
  `source/defjam-face-club-six-sides/.../THE FACE CLUB SIX SIDES/model.arena`
- Face Club ring (real arena.json): `renders/faceclub_ring_wide.png` +
  `renders/faceclub_ring_close.png`, GLB `glb/faceclub_ring.glb`
  (864 tris, 77,124 B)
- AAA / IMPACT / Bannon six-sided + eight-sided ring/cage:
  `renders/six_aaa_*.png`, `six_impact_*.png`, `six_bannon_*.png`,
  `eight_ring_*.png`, `eight_cage_*.png`, GLBs in `glb/` (see
  `INVENTORY.md` §3). Label the AAA/IMPACT ones as mod replicas.
- Still not in hand: the actual ChucketCharls64 mod file ($5/mo
  Patreon, owner call); TNA ring geometry — **disc fully extracted,
  WAD + TIM decoded, ring located in PHM, vertex encoding still
  blocked (see §1)**; Face Club textures (§2, unmapped); wiring into
  Bannon — **research + draft patch done, see ADAPTED.md §4** (nothing
  pushed; GLBs need a VM git push, and the hex-scale owner decision
  blocks the hexagon).
- **v2 fix, 2026-11-22 (after the wiring lane's review): the steel
  steps in all 6 ring GLBs were inverted** (ascended away from the
  ring). Fixed in `build_rings.py` — nearest step is now the top tread
  (0.90 m), farthest the bottom (0.30 m); all GLBs rebuilt, tri counts
  unchanged, verified numerically and in the re-render. **Planar
  `TEXCOORD_0` UVs were also added** to all ring GLBs (mat top / skirt
  get usable canvas UVs) — the wiring lane found the GLBs had none.

## Sources
- Def Jam Vendetta recomp v0.7.3, GPL-3.0:
  https://github.com/jcsix694/def-jam-vendetta-recomp
  (zip in `~/workspace/bannon-mods/def-jam-vendetta-recomp-main.zip`;
  format docs are the recomp's own `overrides/vendetta_arenas.cpp`
  and `overrides/vendetta_ring.cpp`, read in this lane)
- TNA Impact! PS2: Western Heart PR #1818 / Bannon PR #382 (draft),
  `~/workspace/bannon-tna-impact-ps2/`
- ChucketCharls64 Patreon: https://www.patreon.com/ChucketCharls
  ($5/mo starting, 1,517 members, 53 exclusive posts)
- Bannon six-sided builder:
  `assets/reference/modhunt/glb/rings/build_sixsided_ring.py`
  (SHA 6f445e4f), generalised in `build_rings.py`
