# Bannon — real-2K26 stand-in audit (ranked)

Date: 2026-11-22 (evening). Auditor lane (Worker 1). Method: parsed the JSON
chunk of every GLB on disk in `bannon-rings-6-8/glb/`,
`bannon-actual-arenas/glb/`, `bannon-weapons-glb/glb/`,
`bannon-stages-textured/glb-textured/`, `bannon-stages-textured/glb-bannon/`
and `bannon-stages-textured/glb-arena-textured/` (meshes, tris, images,
materials, joints, bbox) with a fresh read-only parser, and read
`bannon-2k-quality-phone-pwa.md` §2, `bannon-rings-6-8/REAL_SOURCES.md`,
`bannon-hidden-assets-unhidden.md`, plus the newer-work records
(`bannon-all-textured-retextured.md`, `bannon-remaining-textures.md`,
`bannon-shinobi-lighting-crowd.md`, `bannon-list6-sketchfab-eras-chamber-done.md`,
`bannon-rings-6-8/TEXTURED_FACECLUB.md`, `bannon-rings-6-8/TNA_PHM_DECODED.md`,
`bannon-stages-textured/glb-arena-textured/repair-report.json`).

Scale reference (2K26, 1:1 m): mat 5.959×5.959 m, mat top 1.067 m,
posts ±2.943 m, ropes 0.46 / 0.91 / 1.37 m. Six-sided (TNA): 5.486 m
corner-to-corner, 2.7432 m/side, mat 1.016 m, ropes 0.508 / 0.965 / 1.422 m.
Eight-sided (UFC): 9.144 m corner-to-corner, fence 1.753 m (Bannon spec) /
1.676 m (UFC regulation).

Note on tri counts vs the quality doc (§2, 2026-11-22 morning): the stand-ins
were rebuilt during the day (UVs + extra meshes). sixsided 864 → **1,224** tris,
eightsided_ring 1,140 → **1,620**, eightsided_cage 660 → **1,140**,
faceclub_ring 864 → **1,224**. Geometry is still hand-built; only the mesh
counts changed.

## 0. Already replaced since the quality doc — do NOT re-list as unreplaced

| Item | Then (quality doc) | Now (verified on disk this lane) |
|---|---|---|
| TNA six-sided ring | PHM locked, no GLB | **REPLACED.** `bannon-rings-6-8/glb/tna_sixsided_ring.glb`: 1,482 tris, 17 meshes, **17 images, 100% textured** from decoded TNA TIM PNGs. Decoded from `phm/ORLANDO1_ORLANDO.phm` (1,507,464 B) + `ORLANDO1_EG_TURN.phm` (15,192 B), `TNAPOV.ELF` Ghidra work. Bbox 5.698×1.422×4.936 m. Lucha retexture `tna_sixsided_ring_lucha.glb` (1,490 tris, 19 images) also exists. Remaining caveats: mat top 0.692 m (authentic TNA, deliberate, −0.375 m vs 2K26 1.067 m); width +3.9% vs 5.486 m; ropes are procedural hex loops at the game's own pad heights, 0 joints. |
| Face Club arena textures | 0 images, GS mapping undone | **REPLACED (full).** `bannon-rings-6-8/glb/faceclub_arena.glb` (22:47, 2,318,572 B) now embeds **33 images, 33/36 meshes textured, 6,563/7,719 tris (85.0%)** — the GS part-1 decoder DID land after `TEXTURED_FACECLUB.md` (which records only the 2-texture, 384-tri stage) was written. The 2-image `faceclub_arena.textured.glb` (384 tris) is the stale intermediate; the main file is the full decode. Untextured remainder 1,156 tris: parts 98/99 shadow floor (556 tris, correctly textureless in-game) + vertex-colour dressing. Shinobi reskin `shinobi_island_arena.glb` (rings dir, same 6,563/7,719) and `glb-textured/shinobi_island_arena.glb` (6 images, 8 meshes, same 6,563 tris) are the canon versions. |
| 2K19 arenas textured | 0 images, grey, do-not-show | **REPLACED (embed + repair).** `bannon-stages-textured/glb-arena-textured/`: 781/866 meshes embedded, then the fallback/UV repair ran 22:21 (`repair-report.json`, out_bytes match the files on disk). Verified this lane by re-parse: arstadium00029 162,604/162,604 tris textured, arstadium00022 162,603/162,603, arstadium00011 24,557/24,557 (was 23,146), arceilinglight00007 116,237/116,237 (was 90,431), arfloor00062 78,308/78,380, arentrance00018 49,213/60,852, arentrance00105 52,616/83,244, arledapron05 298/384. All 46 unmapped meshes got flat average-colour fallbacks from real 2K19 PNGs; 14 NaN-UV meshes got planar-projection UVs. Remaining untextured tris (~52.7k) are the 39 procedural `yModelMovie` video screens — no static texture exists in the game (see rank 7). |
| BANNON / LUCHA / OCTAGON retextures | Flat-colour stand-ins | **DONE.** `bannon-stages-textured/glb-bannon/`: `bannon_ring_bannon.glb` (11,610 tris, 4 images), `sixsided_lucha.glb` (1,224 tris, 6 images), `eightsided_octagon.glb` (1,620 tris, 6 images), `arfloor00062_bannon.glb` (78,380 tris, 26 images), `arstadium00029_bannon.glb` (162,604 tris, 16 images), `arledapron05_bannon.glb` (384 tris, 2 images). Branding is Bannon canon, no WWE/AAA/IMPACT marks. Geometry underneath is still the stand-in / 2K19 geometry — retexture does not fix geometry, scale, or skinning (see ranks 1, 2, 5). |
| Shinobi lighting rig | Not built | **BUILT (harness proof).** `shinobiRig()` in `bannon-rings-6-8/viewer/render.html`: hemisphere + ambient fill, FogExp2, 1 shadow spot, gradient AO discs, truss y=10.5 + 4 moving heads, 8 lasers, pyro, 600-fan instanced crowd (~28.8k tris, 3 draw calls), 24 AR HUD panels. 5 lit renders eye-verified. It is procedural (see rank 9) and harness-only, not wired into the game. |
| 2K26 ring kit | At bar | **Still at bar.** 16/17 files 100% textured, real geometry/scale/skinning. Only exception is the floor mattress (rank 11). |
| Weapons decimation | Cone/door ~23% of phone budget each | **Partly done.** `0046_safety_cone_dec.glb` 142,433 → 109,739 tris (still huge); `4412_large_door_dec.glb` 146,073 → 29,751 tris. Both still 0 images (rank 4). |

## 1. Ranked table — everything still hand-built / stand-in / procedural

Ranked by visual + gameplay impact. "Images 0 = grey risk" means the file as
shipped in its source dir renders flat/grey; textured copies in
`glb-textured/` / `glb-bannon/` are noted per row.

| Rank | Asset (file on disk) | Tris | Images | Scale error vs real 2K26 | Real 2K26 file that supplies it | Extraction status |
|---|---|---|---|---|---|---|
| 1 | **Bannon's own ring** — `bannon-actual-arenas/glb/bannon_ring.glb` (60 meshes, 8 flat mats, 0 joints) | 11,610 | 0 (orig); 4 in `glb-textured/` copy, 4 in `glb-bannon/` copy | Bbox 7.1×**6.7**×5.1 m, y −3.35…+3.35 m — a 6.7 m tall ring frame vs a 2K ring ~1.4 m floor-to-post-top, mat top 1.067 m. Does not drop into 2K placement at all. Reframe attempt `bannon_ring.reframed.glb` made it worse: bbox 8.314×3.28×5.14 m, x −3.564…+4.75 (**centre +0.59 m**), still 1 image, still 0 joints. Known defects: ropes/pads render pale gold (proven pre-existing, needs mesh rebuild), apron skirt maps to a thin texture slice (no legible banner art). | The 2K26 ring kit itself — `2k26_ring_mat/apron01/rope/turnbuckle/corner_post/barricade_modern_led/floor/titantron.glb`, already in hand in `bannon-actual-arenas/glb/` | **In hand** — replacement exists; this file should be retired in favour of the kit as the canonical 4-sided ring (or fully re-framed + split into kit pieces). No extraction needed. |
| 2 | **Six-sided stand-ins ×3** — `bannon-rings-6-8/glb/sixsided_aaa.glb`, `sixsided_impact.glb`, `sixsided_bannon.glb` (7 meshes, 6 flat mats, 0 joints each) | 1,224 each | 0 (orig); 6 in `glb-textured/` copies (real 2K26 mat/apron/rope/post/turnbuckle textures) | 6.369 m wide vs TNA 5.486 m corner-to-corner = **+0.883 m (+16.1% too wide)**; centre off **+0.09 m** (x −3.095…+3.274); mat top baked at y=0 frame, not 1.067 m; rope heights TNA 0.508/0.965/1.422 vs 2K 0.46/0.91/1.37 (up to 5 cm off); no skinning (2K rope = 26 joints, these = rigid tubes); no separate turnbuckle/apron/barricade pieces. | Real TNA ring — `tna_sixsided_ring.glb` (PHM decode, **already in hand**, §0). ChucketCharls64 2K26 six-sided mod (Patreon $5/mo, owner call — now moot for shape, TNA landed). | **In hand** — the replacement geometry exists on disk; swap is a wiring/owner decision, not an extraction. Stand-ins persist only as AAA/IMPACT/Bannon brand variants of a shape that now has a real file. |
| 3 | **Eight-sided cage** — `bannon-rings-6-8/glb/eightsided_cage.glb` (7 meshes, 6 flat mats, 0 joints) | 1,140 | 0 (orig); 6 in `glb-textured/` copy | 10.034 m wide vs UFC 9.144 m = **+0.89 m (+9.7%)**; centre off **+0.115 m** (x −4.902…+5.132, measured; quality doc said +0.23 m); fence **2.40 m** vs Bannon spec 1.753 m (**+37%**) / UFC regulation 1.676 m (**+43%**); 0 joints. | Sketchfab **MMA Octagon by wesamtufail, CC-BY, 3.7k tris** — https://sketchfab.com/3d-models/mma-octagon-a7aef586a9c34fe789c9b2c4acb45588 | **Not extracted** — not downloaded. Needs a free Sketchfab login + live browser task (parent lane). NOT a browser-free job. Note: it is a fenced cage, not a roped ring — fence→ropes conversion is still Bannon-original work. |
| 4 | **Weapons ×13** — `bannon-weapons-glb/glb/*.glb` (real `.mcd` geometry, 1 flat mat each, 0 textures, no colliders) | Table 40,989; cone 142,433 (dec 109,739); kendo 3,728; icepick 1,312; clown shoe 4,126; crowbar 272; RR chair 13,922; door 146,073 (dec 29,751); guitar 70,703; mic 412; casket 46,054; thumbtack 109; pouch 596 | **0 on all 13** (incl. both `_dec` files) — grey risk on every weapon | Scale unverified: `.mcd` conversion scale not validated against 2K26 (cone bbox 1.089×0.411×1.084 m reads short for a traffic cone; door 2.339 m long plausible). No per-weapon 2K26 measurement exists yet. | `bakedfile01.cak` → `Props/0005_table`, `0046_safety_cone`, `4112_kendo_stick`, `4124_icepick`, `4125_clown_shoe`, `4128_crowbar`, `4328_rr_chair`, `4412_large_door`, `6333_guitar`, `7962_microphone`, `9299_casket`, `9426_thumbtack`, `9431_thumbtacks_pouch` — `.mcd` + `.dds` textures (2,221 `.dds` in bakedfile01) + `.hkt` Havok colliders | Geometry **in hand** (converted GLBs on disk). Textures **in CAK on VM** (`.dds` → WebP embed not done); colliders **not extracted** (`.hkt` → Rapier rebuild not done). Cone/door still phone-busting even after decimation. |
| 5 | **Eight-sided roped ring** — `bannon-rings-6-8/glb/eightsided_ring.glb` (7 meshes, 6 flat mats, 0 joints) | 1,620 | 0 (orig); 6 in `glb-textured/` copy and in `glb-bannon/eightsided_octagon.glb` (OCTAGON retexture) | 10.034 m wide vs UFC 9.144 m = **+0.89 m (+9.7%)**; centre off **+0.115 m**; 0 joints; mat top baked at y=0, not 1.067 m. | **None** — no eight-sided roped wrestling ring exists anywhere found (PWM 0 results, all mod sites, other games; list-6 lane re-confirmed 2026-11-22). Closest real thing is a physical product (FightBro Octagon Ring, $18k+). | **No real source exists** — the one legitimately hand-built item. Stays Bannon-original, labelled. Still needs: centre, rescale to 9.144 m, 26-joint rope spans (textures already applied in the `glb-textured/` copy). |
| 6 | **Cages / structures ×32 (0 converted)** — Chamber, HIAC, Wargames, steel cage, shark cage, pods | n/a (no GLB) — `.mcd` sizes: Chamber 2017 `6312` 12.38 MB, HIAC Rust `2067` 9.23 MB, Wargames `2080` 3.08 MB, steel cage `2064` 2.19 MB, large cage `9288` 2.98 MB, Chamber `2511` 1.80 MB, Chamber game `6315` 4.25 MB | n/a | n/a — no geometry to measure. Owner rule: cage matches belong to NO brand's arena (any brand, any arena, random or PPV; UFC-type always octagon). | `bakedfile01.cak` → `Props/6312_Elimination_Chamber2017`, `2065/2066/2067_Hell_in_the_Cell*`, `2080_Wargames_Cage`, `2064_Real_size_Steel_Cage`, `9288_Large_Cage`, `2511_Elimination_Chamber`, `6315/6316_Chamber2017_*`, `2818_Elimination_Chamber_with_stair`, `9435_Shark_Cage`, `9284/9285_Small_Cage` (+ HIAC collision-only `0193/0194/0199/0200`, `.hkt` only, no mesh — do not ship as geometry) | **In CAK on VM** — `.mcd` in bakedfile01 on the (currently unreachable) Oracle VM; `mcd2glb` is a VM-only step. 0/32 converted. Rev-pack Chamber `.cak` (532.8 MB) is also in hand as an arena pack, unextracted. |
| 7 | **2K19 procedural video screens** — 39 `yModelMovie` meshes in `glb-arena-textured/` (entrances + floor + LED apron) | ~52,700 tris: arentrance00105 30,628 (18 meshes), arentrance00018 11,639 (11), arfloor00062 72 (8), arledapron05 86 (2) | 0 by nature — no static texture exists in the game | Real 2K19 geometry at real scale; screens are where the game plays video. In a plain glTF viewer they render white (baseColorFactor [1,1,1,1]); the Bannon loader already consumes a procedural screen for them, so in-game impact is lower than viewer impact. | None — there is no texture file to extract. The fix is a runtime Bannon screen feed, not an asset. | **No real source exists** (static texture). Needs the documented dark-screen fallback in the GLB + the runtime screen feed for the big stage screen (noted as branding-remaining in the retexture record). |
| 8 | **Face Club ring** — `bannon-rings-6-8/glb/faceclub_ring.glb` (8 meshes, 6 mats, 0 joints) | 1,224 | 1 (@22BE mat logo, 6 top-cap tris only); 5 flat mats. Shinobi ring reskin `shinobi_island_ring.glb`: 2 images, 18/1,224 tris textured, rest documented flat-PBR neon/steel (not grey). | Authentic Def Jam scale kept deliberately: bbox 9.93×2.57×8.6 m (incl. steps) vs authentic 8.083 m corner-to-corner, side 4.041 m, mat 1.05 m, ropes 1.36/0.88/0.40 m. Do NOT rescale real parameters. 0 joints (ropes rigid). | **None to extract** — in Def Jam the ring is procedural code (`vendetta_ring.cpp` `buildRing`), not a stored mesh. This GLB is a faithful rebuild of the real parameters, not a conversion. Textures: Def Jam GS `@22BE` (in hand). | **No real source exists** (no stored mesh). Texture the ropes/pads/posts from the Face Club / TNA texture sets; keep authentic scale. |
| 9 | **Shinobi lighting rig** — `shinobiRig()` in `bannon-rings-6-8/viewer/render.html` (harness proof, NOT a game brick) | Rig adds ~8,307 tris arena scene / ~1,764–1,812 ring scene; crowd 600 fans ≈ 28.8k tris, 3 draw calls | Procedural (canvas textures for HUD panels only) | Procedural placement, no real file to compare: truss y=10.5, lasers to r=13.5, crowd annulus r 7–15.5 at floor level (nightclub, not a tiered bowl). Deliberately no SSAO (phone cost). | Light rigs `Props/9271_Light_Rig`, `9289`, `9250`, `9282` (searchlight), `9251`; pyro `9108_Pyro_Cannon` (+ `6009`/`6070`/`6050`); LED textures `LED_Bulb_01` / `LED_Bake_Proxy` (in hand, extracted to `textures-2k26/`). Truss, moving-head fixtures, beam cones, lasers, pyro cones, crowd bodies, HUD panels are all procedural stand-ins built to the 2K prop specs. | **In CAK on VM** — real `.mcd` rigs/pyro exist only inside bakedfile01 on the unreachable Oracle VM; `mcd2glb` VM-only. Swap plan documented in `bannon-shinobi-lighting-crowd.md` §3. Game wiring (`BANNON_SHINOBI_RIG` brick, animated sweep, crowd-reaction link) not written, no PR. |
| 10 | **Crowd people (general)** — no crowd-people GLB anywhere; procedural fans per `BANNON_CROWD_2K` FIX 3 + the Shinobi 600-fan instanced crowd (torso cylinder + head sphere, ~48 tris/fan, no arms, phones on ~10%) | ~28.8k tris for 600 fans (Shinobi harness); phone budget crowd ≤30k | 0 (procedural; 24-colour shirt palette + pattern atlas specified, not built) | No real crowd mesh to measure against. Fans sit in a flat annulus, not on the real 2K19 bowl profiles the crowd plan cites. | `Props/6058_Arena_Seats` (45.59 MB `.mcd`, 34 tex) is the **seating bowl**, not people. No 2K26 crowd-people mesh identified in hand. 2K26 arena/stadium chairs (`2k26_arena_chair.glb` 632 tris, `2k26_stadium_chair.glb` 212 tris, both textured) are **loaded but never placed** — wiring them into the crowd layout is the cheapest seating win. | **Not extracted / no people source** — seats `.mcd` in CAK on VM; crowd-people source unidentified (may not exist as a Props mesh — check the 2K26 crowd system, not Props). |
| 11 | **2K26 floor mattress** — `bannon-actual-arenas/glb/2k26_floor_mattress.glb` (22 meshes, 1 flat mat, 0 joints) | 1,003 | **0** — single dark flat `[0.09, 0.09, 0.10]`, deliberate from the source conversion, NOT grey | Real 2K26 geometry (bbox 12.1×0.057×16.778 m, ramp/mattress pieces around the ring). Scale is real; only the texture is missing. Low visibility (under ramp, mostly hidden). | `bakedfile01.cak` mattress/ramp material — no mattress texture exists in `textures-2k26/` (57 files) or in the source GLB. | **In CAK on VM** — needs a CAK re-extract of the mattress material, or a confirmed keep-the-dark-flat owner decision. |
| 12 | **Announce table + ring steps (no GLB at all)** — UE slot defaults used instead of measured meshes | n/a | n/a | Announce table quoted as 240×75×76 cm, centre Y −469.5 cm, tables X −120/+140 cm — labelled "Bannon UE slot default", **never** "2K26 mesh measured" until the `.mcd`→GLB step runs. Steps default confirmed by owner (2 staircases, 3 treads, stage side, entry + announce corners) and measured from PropsSets (28/88 place two stairs at (+304.4, 0, ±304.4) cm → (+3.044, 0, ±3.044) m, yaw 45°/135°) — but no steps GLB exists. | Announce tables `Props/0006_table` + `0007_cover` (+ `4400`/`4407–4409` variants); steps `Props/0032–0034` (stairs). | **In CAK on VM** — `.mcd` in bakedfile01, not converted to GLB. Which PropsSet corner is "stage side" still unresolved (−Z vs −X stage-axis conflict). |

## 2. Missing entirely (no stand-in, no GLB) — for completeness

These are not stand-ins, but they are the same "not 2K26 level yet" gap and the
owner's 100% direction covers them:

- **2K26 arena shells / stages / trons beyond the ring kit: 0 GLBs.**
  8 `.cak` packs in hand on disk (`~/workspace/bannon-mods/` + `~/workspace/bannon-cak-extracted/`):
  Rev Free Pack #1 532.8 MB, HIAC 2009 75.6 MB, TLC 2009 149.0 MB, WM42 239.2 MB,
  WM20 94.0 MB, WM30 23.2 MB, Colosseum 277.7 MB, ERAS 1.97 GB (resume complete,
  sha256 `b7117bcf…fb04`, `unrar t` All OK, 24 `.arenaprofile`s readable).
  Archives are unpacked; **`.cak` geometry is not extracted** (Aurora CAK Foundry,
  VM-only). 5 hidden profiles (HIAC slot 905, TLC slot 888, WM20, Colosseum,
  WM30 with no profile) + 2 slotless (JCW Lunacy, GM Construct) are registered
  in the draft registry only. ERAS `.cak` itself verified but not extracted.
- **806 of 819 hidden props unconverted** (13 weapons done, §rank 4). Top
  unconverted: `6058_Arena_Seats` 45.59 MB, `9361_Truck_316` 24.21 MB,
  `2754_Goldberg_Backstage` 7.70 MB, `9301_M4_Tank`, `6454_Ambulance`,
  `2501_Eddie_Guerrero_Convertible`, `9437_Time_Bomb`, `9435_Shark_Cage`.
  All in bakedfile01 on the VM; `.mcd`→GLB is VM-only.
- **99 belts (2.3 GB geometry), 219 `.bk2` videos (5.45 GB), 4,779/4,829 clips
  undecoded, 8 Tier-0 `.jsfb` files (~1.1 MB) undecoded** — systems, not
  geometry; see `bannon-hidden-assets-unhidden.md`.
- **Sketchfab WWE Raw Ring (FoxnomBoy, CC-BY, 15.5k tris)** — real 4-sided
  community ring, also not downloaded (same free-login browser task as rank 3).
- **ChucketCharls64 six-sided mod** — paywalled ($5/mo Patreon), owner call,
  not bought, not bypassed. Moot for shape now that the TNA ring landed.

## 3. What "real" means per row (so the next lane doesn't re-audit)

- **Retired/replaced, don't touch:** TNA ring, Face Club full decode,
  2K19 embed+repair, BANNON/LUCHA/OCTAGON retextures, Shinobi reskin + rig
  (harness), 2K26 ring kit (16/17).
- **Swap, no extraction:** rank 1 (use the kit), rank 2 (use the TNA ring).
- **Browser task (free login, no payment):** rank 3 (Sketchfab MMA Octagon)
  + FoxnomBoy Raw Ring.
- **VM-only extraction (Oracle VM currently unreachable):** ranks 4 (textures +
  colliders), 6, 9 (real rigs/pyro), 10 (seats), 11 (mattress material),
  12 (announce table + steps GLBs), §2 `.cak` geometry + 806 props.
- **No real source — Bannon-original, label it:** rank 5 (8-sided roped ring),
  rank 8 (Face Club ring rebuild), rank 7 screens (runtime feed, not a file).
- **Owner decisions still owed:** keep-the-dark-flat vs re-extract for the
  mattress (rank 11); hex gameplay scale (true 18 ft hex does not contain the
  7×5 m rect — ×1.75 / ×1.20 / shrink-rect, or ship both variants);
  ChucketCharls64 $5/mo (moot for shape, still the only real 2K26 six-sided mod).

## Sources (measured this lane)

- GLB parses (this lane, fresh parser): all files in the five dirs above;
  per-mesh textured-tri counts for `glb-arena-textured/` and Face Club/Shinobi.
- `bannon-2k-quality-phone-pwa.md` §2 (baseline audit, morning 2026-11-22).
- `bannon-rings-6-8/REAL_SOURCES.md`, `bannon-hidden-assets-unhidden.md`.
- `bannon-all-textured-retextured.md`, `bannon-remaining-textures.md`,
  `bannon-shinobi-lighting-crowd.md`,
  `bannon-list6-sketchfab-eras-chamber-done.md`,
  `bannon-rings-6-8/TEXTURED_FACECLUB.md`,
  `bannon-rings-6-8/TNA_PHM_DECODED.md`,
  `bannon-stages-textured/glb-arena-textured/repair-report.json`.
