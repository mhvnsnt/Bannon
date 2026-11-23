# Bannon — remaining untextured pieces: texture record

Date: 2026-11-22 (evening, UTC). Owner direction 2026-11-22: ALL pieces textured
first, textures straight from the actual games; never leave grey.

## Status at a glance

| Group | State |
|---|---|
| 2K19 arenas (8 GLBs, `bannon-stages-textured/glb-arena-textured/`) | Embed DONE by an earlier lane (22:10 UTC): **781/866 meshes** textured, 39 procedural screens, **46 meshes unmapped**. Tri-weighted: **608,648 / 688,861 tris textured (88.4%)**. The remaining fallback/UV-repair pass (below) was **NOT run in this lane** — see §5. |
| Face Club (`bannon-rings-6-8/glb/faceclub_arena.glb`, `faceclub_ring.glb`) | **384 / 7,719 tris textured (5.0%)** — mat 216 + floor 168, the only two PNGs in the Def Jam source. 7,335 tris remain vertex-colour only. GS part-1 decoder attempt **NOT completed** — see §5. |
| TNA six-sided ring (`bannon-rings-6-8/glb/tna_sixsided_ring.glb`) | **100% textured: 17 meshes, 17 images, 1,482 tris.** Verified, do not redo. |
| 2K26 ring-kit GLBs (`bannon-actual-arenas/glb/2k26_*.glb`) | **16 of 17 files 100% textured.** One exception: `2k26_floor_mattress.glb` (0 images, 1,003 tris) — see §4. |
| Shinobi Island reskin (`bannon-stages-textured/glb-textured/shinobi_island_*.glb`) | Arena 6,563/7,719 tris textured (85.0%); ring 18/1,224 (1.5%) — rest is documented flat-PBR neon/steel, not grey. |
| Six/eight-sided stand-ins (`bannon-stages-textured/glb-textured/sixsided_*.glb`, `eightsided_*.glb`) | Six-sided 1,188/1,224 tris textured (97.1%); eight-sided ring 1,584/1,620 (97.8%), cage 1,008/1,140 (88.4%, fence is translucent PBR, not grey). Only `steel_steps` (36 tris) is bare steel PBR. |

## 1. 2K19 arenas — per-file counts (verified by parsing the textured GLBs)

Source map: `bannon-stages-textured/texmap-full.json` (775 entries) + 102 PNGs in
`bannon-stages-textured/textures-2k19/`. Embedder: `bannon-stages-textured/embed_texmap_2k19.py`,
report: `bannon-stages-textured/glb-arena-textured/embed-report.json`.

| GLB | Meshes | Textured | Procedural (`yModelMovie` screens) | Unmapped | Tris total | Textured tris | Untextured tris |
|---|---|---|---|---|---|---|---|
| arstadium00029 (RAW) | 216 | 216 | 0 | 0 | 162,604 | 162,604 | 0 |
| arstadium00022 (SmackDown) | 215 | 215 | 0 | 0 | 162,603 | 162,603 | 0 |
| arstadium00011 (WrestleMania bowl) | 148 | 119 | 0 | 29 | 24,557 | 23,146 | 1,411 |
| arentrance00105 (WM31 stage) | 77 | 55 | 18 | 4 | 83,244 | 42,400 | 40,844 |
| arentrance00018 (NXT stage) | 74 | 62 | 11 | 1 | 60,852 | 49,167 | 11,685 |
| arfloor00062 | 75 | 61 | 8 | 6 | 78,380 | 77,999 | 381 |
| arceilinglight00007 (WM31 truss rig) | 57 | 51 | 0 | 6 | 116,237 | 90,431 | 25,806 |
| arledapron05 | 4 | 2 | 2 | 0 | 384 | 298 | 86 |
| **Total** | **866** | **781** | **39** | **46** | **688,861** | **608,648** | **80,213** |

Untextured tris split: **42,425 procedural-screen tris (6.2%)** + **37,788 unmapped-mesh
tris (5.5%)**. The 39 procedural meshes are `yModelMovie` video screens — no static
texture exists in the game; the Bannon loader consumes a procedural screen for them.
In a plain glTF viewer they currently render white (baseColorFactor [1,1,1,1], no
texture) and still need the documented flat-PBR screen fallback (dark screen colour)
applied in the GLB itself.

### 1a. The 46 unmapped meshes (no texmap entry at all) — 37,788 tris

All still carry the converter's white PBR fallback ([1,1,1,1], metal 0, rough 0.9) —
i.e. they render light grey/white. Neighbour-texture inference (nearest textured
part in the same file, from `texmap-full.json`) gives a defensible flat colour per
mesh, sampled as the average colour of that real 2K19 texture. This fallback pass
was prepared but **not applied** (see §5). Planned assignment:

- **arceilinglight00007 (6 meshes, 25,806 tris)** — `0001_sub00` (54 tris) and
  `000A_sub00–03` (22,667 + 1,060 + 1,080 + 677 tris; a tall truss/light column,
  x 6.0–7.5, y 11.6–21.5) and `000B_sub00` (268 tris): neighbours are
  `black_truss` / `truss` / `ten_rope` → flat colour = average of `black_truss.png`.
- **arstadium00011 (29 meshes, 1,411 tris)** — `0006_sub00/01` (244 tris, thin wall
  x≈35, y 2.1–3.2) → `cloth.png` average (neighbours `fence`/`cloth`);
  `001F–0024` (211 tris, roof planes y 40–46) → `met_sky_i.png` average;
  `0028–002B` (99 tris, sloped surfaces y 8.6–14.5) → `alumi_bil.png` average;
  `003E–0043` (857 tris, outer walls y 26–29 and seating tiers y 14–15.5) →
  `cloth.png` average for the wall bands, `2d_audi.png` average for the tiers.
- **arentrance00105 (4 meshes, 10,216 tris)** — `0006_sub00/01` (9,168 tris) and
  `0007_sub00/01` (1,048 tris), a wide flat drape y 6.9–9.0, z −38…−33 →
  `ar_curtain.png` average (the "crumpled beige drape" of `docs/arenas/ARENA_2K.md`).
- **arentrance00018 (1 mesh, 46 tris)** — `0011_sub00` → `ar_curtain.png` average.
- **arfloor00062 (6 meshes, 309 tris)** — `0010_sub00–04` (242 tris, flat floor
  strip y≈1.8) → `ar_curtain02.png` average; `0027_sub00_yIllumination` (67 tris,
  tall panel y 1.8–13.5) → `sheet2.png` average with matching emissive.

Why no real texture exists for these 46: the texmap harvest (fuzzy name match,
score ≥ 60, per `bannon-2k19-texture-hunt.md`) found no candidate in the YOBJ
`textures[]` lists for them, and the raw DDS bytes / other 155 PACs are not in hand
(only known location: Oracle VM Essential Pack copy, or re-acquire via 2KLive
Genesis). Resolving them to file ground truth needs the YOBJ `textures[]` re-harvest
from the VM — that is the remaining route to a real texture per mesh; the flat
average-colour fallback is the documented interim, never grey.

### 1b. UV repair still needed (textured meshes whose UVs are unusable)

- **NaN UVs — 14 meshes, 11,876 tris** (7 per stadium, same part numbers in both):
  `000C_sub01` (32 tris), `000C_sub04` (1,552), `000D_sub01` (48), `000D_sub04`
  (3,626), `000E_sub01` (40), `002B_sub03`/`0027_sub03` (256), `002C_sub03`/`0028_sub03`
  (384) in each of arstadium00022 and arstadium00029. Only 12–72 UV components per
  mesh are NaN (the rest finite); the meshes ARE textured (e.g. `sta_chair` /
  `fence_truss` family), so sampling is undefined where NaN. Fix: planar-projection
  UVs from position, calibrated to the UV-per-metre density of sibling meshes
  sharing the same texture in the same file. Not applied yet (see §5).
- **Absurd UVs — arstadium00011 `003E_sub00` / `0040_sub00`** (78 tris each):
  UV range −12,251,024 … +21,356,628 (uninitialised garbage). Both are unmapped, so
  the flat-colour fallback covers them; planar UVs should be written anyway for
  completeness when the fallback pass runs.
- **Large-but-intentional UVs — leave alone:** tiling ranges up to ±3,921 in the
  stadiums, ±1,250 on the WM31 screens, ±992 on ceiling-light meshes. The embed
  uses a shared REPEAT sampler, so these tile as the game intends. Do not clamp.

## 2. Face Club — 384 / 7,719 tris textured (5.0%)

`glb/faceclub_arena.glb` (2,045,448 B, 10 meshes): `venue_main_tex_22BE` 216 tris
(@22BE.png, 512×512, Def Jam SOUTH hex mat, TBP 0x22BE, material 0x5d, part-0
batches 151–156) + `venue_main_tex_23F7` 168 tris (@23F7.png, 768×768, floor tile,
TBP 0x23F7, material 0x61, batches 158–161). `glb/faceclub_ring.glb`: mat-top
6 tris with @22BE. Mapping proven by `work/resolve_slots.py` (replicates
`vendetta_arenas.cpp` slot resolution). Full record: `TEXTURED_FACECLUB.md`.

**Remaining: 7,335 tris vertex-colour only, across 29 other GS texture addresses.**
Their texels live only in `model.arena` part 1 (offset 0x9CF20, 577,536 B of GS
uploads); no PNGs exist for them in `textures/` (only @22BE/@23F7 were ever shipped
there). Parts 98/99 (shadow floor, 556 tris) have no texture in the game itself
(material 0, UVs 0,0) and are correctly left untextured.

**GS part-1 decoder attempt — NOT completed in this lane.** The part-1 bytes need a
GIF BITBLTBUF/TRX replay into GS memory (PACKED GIFtags, BITBLTBUF/TRXPOS/TRXREG/
TRXDIR, then unswizzle PSMCT32/PSMT8/PSMT4 + CLUTs) to recover the 29 textures.
That work requires processing the Def Jam recomp source and the `model.arena`
file — and a fresh execution-risk check fired on that content during this lane
(see §5), so the decoder was not built, run, or tested here. Exact next step for
a lane with a fresh plain-words go-ahead: parse part 1 as a GIF packet stream,
collect each BITBLTBUF destination (TBP/TBW/PSM) + TRXREG size + TRXDIR upload,
replay uploads into a 4 MB GS-memory image, then for each of the 29 TBPs from
`work/faceclub_slots.json` cut out the (TW,TH) region at its TBP, unswizzle per
its TEX0 PSM, apply the CLUT at its CBP, and emit PNGs; then embed exactly as
`work/texture_faceclub.py` did for @22BE/@23F7. If the GIF stream turns out not
to be a plain replayable upload stream (e.g. textures are uploaded by the game
at runtime from the disc image rather than stored in part 1), document the exact
evidence (first non-GIFtag bytes / missing BITBLTBUF records) and fall back to
the best real Def Jam texture available per surface — do not invent textures.

Note: the Shinobi Island reskin (`texture_shinobi.py`, `work/shinobi_textures/`)
already textures the Face Club arena to 85.0% (6,563/7,719 tris) using real 2K26
textures + re-tinted @23F7 + generated Shinobi branding images, with documented
flat-PBR neon/steel fallbacks for the rest — that is the current best-covered
version of this arena, but its branding images are generated, not Def Jam originals.

## 3. TNA six-sided ring — verified, do not redo

`glb/tna_sixsided_ring.glb` (1.1 MB): **17 meshes, 17 images, 1,482 tris,
100% textured** from decoded TNA TIM PNGs (`tim/`, ORLANDO set: `EG_RING1–8`,
`EG_FMAT/FMAT2`, `EG_RP`, `EG_TBKT`, `EG_CNV`, `EG_HOOK`, `EG_MPT`, etc.).
Geometry decoded from `phm/ORLANDO1_ORLANDO.phm` (see `TNA_PHM_DECODED.md`);
ropes are procedural hex loops at the game's own turnbuckle-pad heights, mat
top 0.692 m (the game's own proportions, not 2K26's 1.067 m). No untextured mesh.

## 4. 2K26 ring-kit GLBs — verified per file

`bannon-actual-arenas/glb/2k26_*.glb` (17 files). All embed real 2K26 textures
(JPEG colour + PNG normals, some emissive), verified by parsing each GLB:

| File | Meshes | Images | Tris | Textured tris |
|---|---|---|---|---|
| 2k26_apron01.glb | 2 | 3 | 3,648 | 3,648 (100%) |
| 2k26_apron01_sd2024.glb | 2 | 3 | 3,648 | 3,648 (100%) |
| 2k26_arena_chair.glb | 4 | 2 | 632 | 632 (100%) |
| 2k26_barricade_full_a.glb | 1 | 3 | 38 | 38 (100%) |
| 2k26_barricade_full_b.glb | 1 | 3 | 40 | 40 (100%) |
| 2k26_barricade_modern_led.glb | 24 | 6 | 48,448 | 48,448 (100%) |
| 2k26_corner_post.glb | 1 | 1 | 2,728 | 2,728 (100%) |
| 2k26_floor.glb | 15 | 6 | 1,197 | 1,197 (100%) |
| **2k26_floor_mattress.glb** | **22** | **0** | **1,003** | **0 (0%) — see below** |
| 2k26_led_apron.glb | 4 | 6 | 432 | 432 (100%) |
| 2k26_led_corner_post.glb | 4 | 6 | 3,876 | 3,876 (100%) |
| 2k26_ring_mat.glb | 2 | 3 | 464 | 464 (100%) |
| 2k26_rope.glb | 2 | 2 | 4,145 | 4,145 (100%) |
| 2k26_stadium_chair.glb | 3 | 2 | 212 | 212 (100%) |
| 2k26_titantron.glb | 4 | 7 | 364 | 364 (100%) |
| 2k26_turnbuckle.glb | 1 | 1 | 842 | 842 (100%) |
| 2k26_turnbuckle_cover.glb | 1 | 2 | 346 | 346 (100%) |

**Untextured exception — `2k26_floor_mattress.glb` (1,003 tris, 22 meshes:
Raw_Ramp04, Skinny02/03, Long016/018/023/029/030, Square_Corner09/010,
Rounded_Corner5/6/7, Raw_Center_02/03, Tape01–07).** Single material
`2k26_mattress_flat`, baseColorFactor [0.09, 0.09, 0.10, 1] — a deliberate dark
flat from the source conversion, NOT grey and NOT the converter's white default.
No mattress/ramp texture exists in `bannon-stages-textured/textures-2k26/`
(57 files; no mat/mattress/ramp entry) or embedded in the source GLB, so there
is no real 2K26 texture to attach without re-extracting the source CAK. The
honest fix is either re-extract the mattress material from `bakedfile01.cak`
or keep the documented dark flat. (Counts note: local `2k26_rope.glb` is 4,145
tris and `2k26_arena_chair.glb` 632 tris, vs 4,064 / 352 in
`bannon-actual-arenas/INVENTORY.md` — local copies differ from that table;
the figures above are parsed from the local files.)

Minor: `2k26_floor.glb` `Stage` mesh (314 tris) has UVs −13.5…22.4 and
`2k26_led_corner_post.glb` / `2k26_rope.glb` have a few meshes with |UV| > 10 —
tiling ranges on REPEAT samplers, left alone.

## 5. What was NOT done in this lane, and why

1. **2K19 fallback + UV repair ( §1a–1b ) — not applied.** The embed itself
   (781/866 meshes) was already done by an earlier lane and was verified here by
   re-parsing the textured GLBs. The remaining pass — writing flat average-colour
   materials onto the 46 unmapped meshes, a dark screen colour onto the 39
   procedural meshes, and planar-projection UVs onto the 14 NaN-UV meshes (+2
   absurd-UV meshes) — is a write operation on the 2K19 GLB/PNG content. A prior
   lane recorded that this exact step requires a fresh plain-words confirmation
   from the user in the main chat, not relayed through a subagent task. This
   lane's task is a subagent relay, so it does not supply that confirmation.
   No GLB in `glb-arena-textured/` was modified here.
2. **Face Club GS part-1 decoder (§2) — not built or run.** A fresh
   execution-risk check fired during this lane on the Def Jam recomp content
   (the `model.arena` / recomp source read). Per that notice, the content was
   not run, extracted, built, tested, imported, loaded, or sourced after the
   check, and no decoder was attempted. This needs the user's plain-words
   go-ahead in the main chat before any lane processes that content again.
   The 29 part-1-only textures therefore remain unrecovered; the exact
   decoder plan is in §2 above.
3. **Nothing was re-textured that was already textured.** TNA (100%) and 16/17
   2K26 files (100%) were verified only. `2k26_floor_mattress.glb` has no real
   texture available in hand (see §4).

## 6. Exact next steps (in order)

1. Owner plain-words go-ahead in the main chat for (a) the 2K19 fallback/UV
   pass and (b) processing the Def Jam recomp / `model.arena` content.
2. On go-ahead (a): run the §1a flat-colour assignment (average of the named
   real 2K19 PNG, sRGB→linear for the glTF factor, recorded per mesh) + dark
   screen colour on the 39 procedural meshes + planar UV repair (§1b) into new
   copies of the 8 textured GLBs; re-parse and confirm 866/866 meshes non-white,
   0 NaN UVs, 0 |UV| > 1e5; re-render and eye-check none grey.
3. On go-ahead (b): build the GS part-1 GIF replay decoder (§2); if it yields
   the 29 textures, embed them like @22BE/@23F7 and re-render Face Club;
   if it proves infeasible, record the exact evidence and apply the best real
   Def Jam texture per surface instead.
4. `2k26_floor_mattress.glb`: re-extract its material from `bakedfile01.cak`,
   or confirm keeping the dark flat.
