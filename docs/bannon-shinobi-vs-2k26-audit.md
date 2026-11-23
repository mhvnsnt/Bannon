# Shinobi Island (lit) vs a real WWE 2K26 arena — audit

Date: 2026-11-22. Auditor lane (read-only; no GLB, render, or conversion run).
Sources read in full: `bannon-shinobi-lighting-crowd.md`, `bannon-faceclub-shinobi-island.md`,
`bannon-2k-quality-phone-pwa.md`, `bannon-how-2k-builds-it.md`, `bannon-hidden-assets-unhidden.md`,
`bannon-hidden-props-catalogue.md`. Cross-checked against `bannon-actual-arenas/arenaprofiles-2k26.json`
(37 profiles), `bannon-hidden-arenas-catalogue.md`, `bannon-crowd-plan.md`,
`bannon-hidden-systems-catalogue.md`, `bannon-2k19-texture-hunt.md`.

## 0. Comparator chosen

**Primary comparator: RAW 2026 NG — slot 186, byRev FREE PACK, template `SMALL VENUE`.**
Runner-up / second reference: the `NXT` template (7 of 37 profiles) and its 2K19 stage shell
`arentrance00018` (NXT stage, 60,852 tris).

### Why SMALL VENUE slot 186, not RAW/SmackDown stadium

| Fact | Shinobi Island | SMALL VENUE (slot 186) | RAW/SmackDown stadium shell |
|---|---|---|---|
| Venue class | Small nightclub (tables, chairs, people, hanging banners, centrepiece pyramid over the ring — Book 5) | Small weekly-TV venue template; the smallest venue class 2K26 profiles carry | 20k-seat stadium bowl |
| Ring | Six-sided, 8.083 m corner-to-corner, side 4.041 m, mat top 1.05 m | Four-sided 2K26 ring (see §1 caveat) in a small shell | Four-sided ring in a 172×54×206 m bowl |
| Crowd | 600 fans standing on the floor, annulus r 7–15.5 m, no tiers | Small-venue floor + low stands, not a tiered bowl | Tiered bowl, 1,500–9,000 fans |
| Shell tris in hand | 7,719 (arena) | No SMALL VENUE shell GLB exists in hand (see below) | `arstadium00029` RAW 162,604 tris / `arstadium00022` SD 162,603 tris, 0 embedded textures |

Template census of the 37 profiles (measured from `arenaprofiles-2k26.json` this lane):
`DEFAULT` 21, `NXT` 7, `GM METLIFE` 5, `SMALL VENUE` 4. The four SMALL VENUE profiles are
RAW 2026 NG (slot 186, in picker), RAW 2026 RTW (slot 181, in picker), JCW Lunacy (slotless),
GM Construct (slotless). The Colosseum profile is also SMALL VENUE but slotless and 64-field,
not 56/58-field — it is not in the 37.

### Honest limitation of the comparator

**There is no single "SMALL VENUE GLB" in hand.** A `.arenaprofile` is a single-line CSV of
part hashes, slot ids, announcer, logo, show, venue size, era — it carries **no geometry and
no textures**. So the 2K26 side of this audit is necessarily a **composite**:

- **Profile layer:** RAW 2026 NG, slot 186, SMALL VENUE template (6 part slots in the JSON).
- **Ring layer (venue-independent):** the measured 2K26 ring kit, 17 GLBs — placed total
  121,076 tris file / **119,360 tris rendered** after `dress()` removals.
- **Stage layer:** 2K19 `arentrance00018` (NXT stage, 60,852 tris, 74 meshes, 0 images) as the
  small-venue stage stand-in; `arceilinglight00007` (116,237 tris) as the lighting-truss scale
  reference. Both are geometry-only and render grey until textured.
- **Placement layer:** the 88 decoded PropsSets (128 prop placement points per arena in
  Create-An-Arena; only Prop 32 stairs censused — 28/88 place two stairs at
  (+304.4, 0, ±304.4) cm, 27/88 place none).
- **Prop layer:** the 819 `Props/` dirs in `bakedfile01` (809 with `.mcd`, 422.96 MB total).

Any score below that leans on the stadium shells is marked as such. Comparing Shinobi
against `arstadium00029` (162,604 tris, 172 m wide) would be comparing a nightclub against
a stadium and would flatter Shinobi on tris while punishing it on the wrong things.
The stadium shells are used in this audit only as the "what Shinobi is NOT" ceiling and
as the source of the ring-kit-independent parts (floor, entrance, ceiling light).

### The six-sided caveat (applies to every category)

**2K26 has no six-sided ring.** The whole 2K26 ring kit is four-sided, 18–20 ft validated
range, mat 5.959×5.959 m. Shinobi's six-sided geometry is real, but its source is
**Def Jam Vendetta's Face Club** (`model.arena` DJARENA1, GPL-3.0, via the recomp's own
`vendetta_arenas.cpp`), not 2K. The closest real six-sided sources anywhere in hand are
Face Club itself and the TNA ring (PHM decode still locked, Ghidra on the VM; ChucketCharls64
mod is $5/mo Patreon, owner call). So every "ring" row below compares a real six-sided
Def Jam ring against a real four-sided 2K26 ring — shape itself is a 0/10 gap that no
2K26 file can close, only a TNA/ChucketCharls64 replacement or a labelled Bannon-original
can.

## 1. Side-by-side gap table

Shinobi numbers are harness-measured (`shinobiRig()` in `bannon-rings-6-8/viewer/render.html`,
renders 1280×520) unless marked "wiring" (not yet in the game). 2K26 numbers are measured
from the GLBs / profiles / PropsSets in the sources above.

| Category | Shinobi Island now | Real 2K26 (SMALL VENUE composite) | Gap |
|---|---|---|---|
| **Geometry — arena shell** | Face Club real geometry, 7,719 tris, 11 meshes, 8 scenery parts; venue bbox (dm-scale file units) x −179.3…+187.0, z −372.2…+330.8; shadow floor ±80.425; floor plane 600 tris | No SMALL VENUE shell GLB in hand. Nearest small shells: `arentrance00018` NXT stage 60,852 tris / 74 meshes; `arstadium00011` WM bowl 24,557 tris / 148 meshes; `arfloor00062` 78,380 tris / 75 meshes | No 2K small-venue shell exists to drop in; Shinobi's shell is real but from Def Jam, not 2K, and is ~8–21× lighter than the nearest 2K shells (which are also untextured) |
| **Geometry — ring** | Six-sided, 1,224 tris (ring GLB, 8 meshes; was 864 before the turnbuckle fix, 3 pads + 3 covers/post at all 3 rope heights). Side 4.041 m, corner-to-corner 8.083 m, mat top 1.05 m, ropes 1.36/0.88/0.40 m above mat | Four-sided kit, placed 121,076 tris file / 119,360 rendered, ~114–135 meshes. Mat 5.959×5.959 m, top 1.067 m, posts ±2.943 m, ropes 0.46/0.91/1.37 m, rope span 5.032 m Ø 0.032 m. Rope alone 48,768 rendered (12×4,064); barricade 48,448 | Shape: six-sided vs four-sided — no 2K file closes it. Scale: Shinobi mat top is 1.7 cm off 2K (1.05 vs 1.067 m) — effectively matching. Rope heights differ by up to ~0.9 m (Face Club's own heights, kept deliberately) |
| **Tris — whole scene** | Lit arena scene ~8,307 tris; ring scene ~1,764–1,812 tris; crowd 600 fans ~28.8k tris; lit arena + crowd ≈ **37k tris**. Phone budget ~150k total; game currently 617k | Ring kit alone 119,360 rendered. NXT stage 60,852 + ceiling light 116,237 + floor 78,380 = 255,469 before crowd, before decimation. Phone targets: ring ≤40k (stretch ≤36k), arena ≤25–30k, crowd ≤30k | Shinobi is far *under* 2K's raw tris — but that is lightness, not quality: 2K spends its tris on rope tube (48,768) and barricade (48,448) silhouette + normal maps. Shinobi has no barricade, no real rig, no stage to spend tris on |
| **Textures** | 85% textured (6,563/7,719 tris per brief — see §4 note). 7 PNGs. Mat centre: Shinobi branding image downscaled 1024→512²; floor tile @23F7 re-tinted 768²; walls: real 2K26 Diamond_Plate darkened; crowd/tables/chairs: real 2K26 stadium-chair texture darkened + neon grid. **No normal maps, no emissive maps** (flat emissive factor only), no GI maps. Branding 4/20 surfaces done | 2K26 kit: 56 files / 42 unique blobs. Every visible part colour + normal (+ emissive where it glows): mat colour 2048² JPEG (305 KB) + normal 2048² PNG (4.87 MB) + GI 64²; apron 2048×512 + normal; barricade straight normal 2048² (5.67 MB); tron 1024² + LED emissive; rope 512×256 + normal. 2K19 shells: 814/866 mesh objects textured per texmap (94.4% of triangles), 46 mesh names unmapped — see §4 | Biggest texture gap is **maps, not coverage**: Shinobi has colour only. No normal map anywhere (2K's surface detail lives in the normal map — the 2K mat is only 464 tris *because* the weave is in the normal). No emissive texture on any LED surface (2K LED bulb emissive is 256²). 16/20 Shinobi branding surfaces still missing |
| **Lighting rig** | Procedural stand-in truss at y=10.5 (two 11 m bars) + 4 moving heads (lens disc + sweeping SpotLight 60, angle 0.35, green/cyan alternating + additive beam cone opacity 0.05/0.04 + floor pool 0.28) + 8 lasers (radius 0.012, out to r 13.5) + pyro sprites per 9108 spec + 1 shadow spot 1024 (#d8ffd0, 90, from (4,13,4)) + green hemisphere 1.05 + ambient #0a1a0a 0.9 + FogExp2 0.004 + gradient AO discs (15 m ring disc + 6 post + 2 step). **No SSAO, deliberate** (~30–50% phone frame cost) | Real rigs exist only as `.mcd` in `bakedfile01`, **not converted**: `9271_Light_Rig` 1.35 MB / 4 tex / 1 `.hkt`, `9289_Light_Rig_Light` 1.23 MB, `9250_Light_Stand` 1.19 MB, `9251_Production_Light` 962.5 KB (has emissive), `9282_Search_Light` 1.18 MB / 6 tex. Ceiling-light shell `arceilinglight00007` 116,237 tris / 57 meshes. In-game: Arena Lighting + Visual Condition categories in Create-An-Arena, not a single rig GLB | The *look* is proven (5 lit renders, eye-verified); the *geometry* is 100% procedural stand-in. Real 9271-family rigs are VM-only (`mcd2glb` on the Oracle VM, currently unreachable). No measured 2K light count / lux / beam angle exists in hand to compare against — the comparison is file-presence, not photometrics |
| **Crowd** | 600 fans, instanced, 3 draw calls (torso/head/phones), ~48 tris/fan ≈ 28.8k tris, annulus r 7–15.5 at floor level, ~10% hold glowing phones, baked bob, 2 low green point lights at crowd level. No reactions wired (`crowdReaction` owed), no tiers, no seats, no arms, no impostors, no signs | 2K ships **no crowd people as geometry** in the files in hand (2K19 PACs have only `crowdseats` textures; 2K26 crowd geometry is in the unmapped 8–25 GB CAKs). Bannon's 2K-style crowd brick: low 1,500 / medium 3,000 / high 9,000 fans on real 2K19 bowl profiles, 32 instanced meshes, 0 skinned; FIX 3 target ~110 tris/fan (unverified in the live brick); near fans (r ≤ 16 m) articulated; camera-side ±50° wedge cleared (PR #354). Real seats: `6058_Arena_Seats` 45.59 MB `.mcd` / 34 tex — whole bowl + VIP/ad/EXIT, never converted; kit chairs `2k26_arena_chair.glb` 632 tris + `2k26_stadium_chair.glb` 212 tris, 679 KB, **never placed** | Shinobi's crowd is 600 vs 2K-brick low 1,500 — right *scale* for a nightclub, wrong *construction*: floor-standing ring of identical torso+head fans with no seats, no tiers, no variation (no 24-colour shirt palette / pattern atlas / skin / hair variation the crowd plan requires), no reaction wiring, no far-fan impostors. The real 6058 bowl would swamp a nightclub if placed whole — it needs splitting by stand + heavy decimation, not a straight drop-in |
| **Stage / tron / ramp** | **No stage geometry.** `model.arena` has no stage — floor in front of the ring + tron backdrop *are* the stage. Tron is a generated image (SHINOBI 99 / LEVEL 99, neon frame, from mat-centre crop + DejaVu Bold) applied to backdrop panels, 1024×512 canvas. No ramp, no entrance lift, no stage platform | 2K26 `titantron.glb` 364 tris / 4 meshes / 7 images (metal 1024² colour+normal, tron 1024², LED emissive 1024², CAA 1024×512) — face **19.544×5.954 m**, floor-standing. 2K19 `arentrance00018` NXT stage 60,852 tris; `arentrance00105` WM31 stage 83,244 tris. Entrance hardware in Props: `2925_SM_Entrance_Lift` 140 KB, `2926_BL_Platform` 21 KB, `9338_Riser` 590 KB. Ramp geometry in the crowd brick: `stageZ = -(HZ + 8.5)` | Tron is the single most visible missing *real* part — and the 2K26 titantron GLB is already in hand, so this is a wiring job, not an extraction job. Stage/ramp have no in-hand small-venue geometry beyond the untextured NXT entrance shell |
| **Barricade** | **None.** No barricade mesh, no barricade collider, no barricade art | 2K26 `barricade_modern_led.glb` 48,448 tris / 24 meshes / 6 images (straight 2048² + normal, curved 1024², T 512²), 12.438×1.101×17.361 m, segment 1.50 m, height 1.07 m, 2.44 m from ring. `barricade_full_a/b` (38/40 tris) are a flat LED strip, NOT a barricade — do not substitute. Phone target 8,000 tris (measured floor with current tool at error 0.001 is 35,551 — target unproven) | A full missing ring-side system: geometry, LED emissive, and collider. GLB is in hand; needs hex-line placement (apothem, not the square 6.2 m line), Shinobi barricade art (1024×768 canvas, branding surface — missing), and decimation before phone use |
| **Announce table** | **None.** Not in Face Club geometry | Props `0006_Announcer_Table` 534.1 KB `.mcd` / 8 tex / 3 `.hkt` + separate cover `0007_Announcer_Table_Cover` 112,928 B (the logo face is the cover, not the body). Variants `4400_Announcer_Table_19`, `4407_AT_22` + `4408_AT_Cover_22` + `4409_AT_Monitor_22`, `9422_Announcer_Table_WM41`. Bannon UE slot default 240×75×76 cm (NOT a measured 2K26 mesh — quote as slot default only). Commentator chairs `0012` 466 KB | VM-only: `.mcd` → GLB via `tools/mcd2glb/mcd.py` → `measure_glb.py` → PropConfig.jsfb decode. No mesh exists in the workspace to place today. Announce-table front art is a missing Shinobi branding surface (1024×256) |
| **Props** | 24 AR HUD panels (procedural, canvas texture, far side only, billboarded, gated off in close view), centrepiece pyramid (Face Club part, reskinned with Shinobi logo), hanging banners (tron texture), LED-strip walls, glowing hex floor outline. No prop picker, no PropsSet placement, no 128-point system | 819 props in `bakedfile01` (809 with `.mcd`, 533 with `.hkt`, 2,221 `.dds`, 252 with PropConfig); 88 PropsSets, 128 placement points per arena; 309 distinct part hashes across the 37 profiles, **103 of 222 part slots empty**. Only 19 props are creator-known; 800 are "hidden" (provisional flag — PropsSets were never decoded to prop ids). 13 weapon GLBs converted; **0/819 props as GLB in the repo, 0/819 in any picker** | Shinobi has ~4 procedural dressing systems and zero real 2K props placed. The gap is breadth, not just one prop: no crowd signs (`9363_Crowd_Sign` 2.8 KB, `6090_Placard`, `9354_Large_Sign`), no cameras (`9213_4k_Camera_01b` 1.91 MB), no tube men (`6056/6057`), no balloon arch (`9234` 5.04 MB), no throne (`9343`), no arcade machines (`9350`), no ring bell (`0003`), no turnbuckle-cover prop (`9331`) |
| **Audio** | **None.** No entrance theme, no crowd bed, no commentary, no pyro audio, no AR/HUD audio | 90 loose `.pck` sound banks, 27.16 GB, catalogued not decoded; `MusicList.jsfb` 64 KB missing (track list unknown — do not invent one); repo has 75 audio entries, 35.6 MB (`theme_2k26_01–20.ogg`, `vo_1–6`, `comm_1–28`, chant/pop/hit/bed), **not wired**; `BANNON_JUKEBOX` exists; commentary desk PR #371 merged but broken on arrival (field-name mismatch), fix PR #387 open | Entire layer missing on the Shinobi side. Nothing in the lit-rig lane touches audio. Lowest visual impact (it is not visible) but a full sensory gap vs a real 2K26 arena |
| **Camera** | Preset scale factor by bounding radius, hex ×0.744 (wiring plan §5, **as arithmetic — explicitly not verified in a live match**). Arena-close camera sits above the pyramid (dist 11, el 0.5, target (0,2.5,0)); close view gates HUD panels off (streak-bug fix) | 2K camera data lives in clips (3-track camera clips carry no skeleton joints) and in the engine's broadcast/high cameras; **no measured 2K26 camera preset (distance, height, FOV, cut set) exists in any source read** — the comparison here is "verified live" vs "arithmetic only" | Cannot be scored against a 2K number that is not in hand. What is known: Shinobi's camera factor is unproven in a live match, and the arena-close framing is pyramid-led with the ring at the bottom edge (owner call owed if the ring should lead) |
| **Physics** | Rapier: `BPHYS.buildRingModel` bakes trimesh colliders from every arena mesh (ignores visibility, skips InstancedMesh and `rope_*`). Mat/apron/barricade/turnbuckles/posts/floor/steps bake; ropes do not (18 rope chains `run:'h'` at Face Club heights 1.36/0.88/0.40 m). Pads are colliders; ropes terminate into them. Steps: two staircases, 3 treads, stage side, measured 2K26 default (+304.4, 0, ±304.4) cm, yaw 45°/135°, tall end toward ring centre. **Not wired yet** — arena spec, showprofile, creator picker, deploy lists all open; `phone_play` census owed | 2K collision is `.hkt` Havok per prop (533/819 props have one) + PropConfig.jsfb placement; Bannon rebuilds colliders in Rapier, never ships Havok. 2K ring: ropes 0.46/0.91/1.37 m, posts ±2.943 m, barricade ≥ 6 ft from ring / ≥ 4 ft from first row / ≥ 42 in high (CAS validation) | Structure is right and the steps default is measured-real. Gaps: (a) nothing wired — the rig is a harness proof, not a game brick; (b) no barricade/table/step colliders exist to bake because the meshes do not exist; (c) rope visual-vs-physics heights use Face Club heights, not 2K heights — correct for this ring, but the live ropes must be built at those heights or they sit up to ~90 cm off the GLB ropes; (d) no `.hkt`→Rapier rebuild has been done for any Shinobi prop |

## 2. Closeness scores (per category, X/10 — no single overall %)

Scores judge *closeness to the real 2K26 composite*, not effort or look. A nightclub
deliberately differs from a stadium; where Shinobi differs by design (small venue,
dark club), that is noted rather than penalised twice.

| Category | Score | Reasoning |
|---|---|---|
| Geometry — arena shell | **6/10** | Real geometry (Face Club, converted from real game files) at real scale, fully placed — but it is Def Jam geometry, not 2K, and there is no 2K small-venue shell in hand to be closer to. Loses points only for provenance + missing stage/ramp geometry, not for shape quality. |
| Geometry — ring | **5/10** | Real parameters, correct mat-top height (1.7 cm off 2K), 3 pads/post at all 3 heights, centred. Loses 5 for: six-sided vs 2K's four-sided (uncloseable from 2K files), 1,224 tris vs a skinned 2K kit (no skinning — 0 joints vs rope 26 / apron 66 / mat 19), ropes are rigid tubes, not skinned spans. |
| Tris / phone budget | **8/10** | Lit arena + crowd ≈ 37k tris vs a ~150k phone budget — comfortably inside, and the rig's cost discipline (1 shadow map, 3 crowd draw calls, no SSAO, additive beams not volumetrics) is exactly the right phone trade. Loses 2 because the lightness is partly *absence* (no barricade/stage/rig/table to pay for) — adding the missing real parts will cost tris that are not yet budgeted. |
| Textures | **6/10** | 85% textured, zero grey, all from real sources (2K26 Diamond_Plate, stadium-chair texture, Shinobi branding images) — the "no grey" bar is met. Loses 4 for: no normal maps anywhere, no emissive maps (LED look is flat emissive factor), 16/20 branding surfaces missing, mat texture downscaled 1024→512² against a 2048² 2K bar. |
| Lighting rig | **7/10** | Best-scoring lit category: the *effect* is proven by eye (5 renders — dark with depth, lasers, moving heads, pyro, haze, contact shadows). Loses 3 because every fixture is a procedural stand-in to a 2K spec; zero real 9271-family geometry is converted, and no 2K photometric reference exists to check beam angle/intensity against. |
| Crowd | **4/10** | 600 fans at nightclub scale with phones is the right *idea* and the instancing discipline is right (3 draw calls). Loses 6 for: no seats/tiers (floor annulus only), no variation (torso+head, no arms, no shirt/skin/hair palette), no reactions wired, no impostors, 600 vs the 2K brick's 1,500 low — and the real 6058 bowl is entirely unconverted. |
| Stage / tron / ramp | **2/10** | Tron exists only as a generated image on backdrop panels; no stage geometry, no ramp, no entrance lift/platform. The one saving grace: the real 2K26 titantron GLB (19.544×5.954 m, emissive) is already in hand, so the fix is wiring, not extraction. |
| Barricade | **0/10** | Nothing exists: no mesh, no LED, no art, no collider. The real GLB is in hand (48,448 tris) — but unplaced, undecimated, untextured-for-Shinobi. |
| Announce table | **0/10** | Nothing exists. Real props 0006/0007 are VM-only (`.mcd` in `bakedfile01`, no GLB in the workspace). |
| Props (breadth) | **3/10** | HUD panels + pyramid + banners + LED strips are good dressing and on-canon (AR cloud-city). Loses 7 for: zero real 2K props placed out of 819, no prop picker, no PropsSet placement, no ring bell / cameras / signs / tube men / throne / arcade machines. |
| Audio | **0/10** | Entire layer absent. (Visual-impact weight: low — it is not visible — but the gap vs a real 2K26 arena is total.) |
| Camera | **4/10** | Cameras exist, are guarded against the NaN-box failure, and the close-view HUD gate is a real fix — but the hex ×0.744 preset is arithmetic only, never verified in a live match, and no 2K26 camera reference exists in hand to score against. Score reflects verification state, not framing quality. |
| Physics | **5/10** | Design is correct (Rapier trimesh bake rules, rope chains at Face Club heights, measured steps default, pads as colliders). Loses 5 because none of it is wired into the game yet, and the colliders for the missing parts (barricade, table) cannot exist until the meshes do. |

No overall percentage is given: the categories measure different things (a 0/10 on audio
and a 0/10 on barricade are not commensurate), and averaging them would invent a precision
the sources do not support. The honest summary is: **look and lighting are close; real
2K parts and wiring are far.**

## 3. Everything missing, ranked by visual impact

Rank = what a viewer notices first in a wide shot, then in a close shot, then in play.
Each row names the real 2K file/prop supplying it, or procedural stand-in, or VM/CAK extraction.

| # | Missing thing | Visual impact | Real 2K source (prop ID where known) | Path |
|---|---|---|---|---|
| 1 | **Real titantron + stage** — tron is a flat generated image on backdrop panels; no stage, no ramp, no depth behind the ring | Highest — the backdrop is the whole rear of every wide shot | `2k26_titantron.glb` (364 tris, 7 images, face 19.544×5.954 m) — **in hand**; stage: `arentrance00018` NXT stage (60,852 tris, untextured) | Wire the in-hand tron GLB into the arena spec; texture the NXT entrance shell from the 2K19 texmap (814/866 meshes) — needs the stages-lane embed |
| 2 | **LED barricade** — entire ring-side system absent | Highest — the ring floats with no ringside boundary in any wide shot | `2k26_barricade_modern_led.glb` (48,448 tris, 24 meshes) — **in hand** | Place at the hex line (apothem, not square 6.2 m); Shinobi barricade art 1024×768 (branding surface, missing — generate); decimate toward 8,000 tris (measured floor 35,551 at error 0.001 — target unproven, may need looser error / per-mesh simplify / instanced rebuild) |
| 3 | **Real light-rig geometry** — truss + moving heads are procedural stand-ins | High — the rig *is* the ceiling of every wide/inside shot | `9271_Light_Rig` (1.35 MB `.mcd`, 4 tex, 1 `.hkt`) + `9289` / `9250_Light_Stand` / `9251_Production_Light` (emissive) / `9282_Search_Light` | **Needs VM/CAK extraction**: Aurora extract → `mcd2glb` → measure → decimate → swap stand-ins at the same mounts. VM currently unreachable |
| 4 | **Seated / tiered crowd + real seats** — fans stand in a flat floor annulus; no seats, no tiers, no variation | High — the crowd ring is the whole mid-ground | `6058_Arena_Seats` (45.59 MB `.mcd`, 34 tex — whole bowl + VIP/ad/EXIT) + kit chairs `2k26_arena_chair.glb` 632 tris / `2k26_stadium_chair.glb` 212 tris (679 KB, never placed) | **Needs VM/CAK extraction** for 6058, then split by stand + heavy decimation (a whole bowl would swamp a nightclub); kit chairs are in hand — place them. Plus: shirt palette / pattern atlas / skin / hair variation, `crowdReaction` wiring, far-fan impostors (no impostor code exists) |
| 5 | **Announce table (+ cover + monitor)** | High in ringside shots — the empty corner near the steps reads as unfinished | `0006_Announcer_Table` (534 KB `.mcd`, 8 tex, 3 `.hkt`) + `0007_Announcer_Table_Cover` (112,928 B) + `4408_AT_Cover_22` / `4409_AT_Monitor_22`; chairs `0012_Commentators_chair` | **Needs VM/CAK extraction** (`mcd2glb` → measure → PropConfig.jsfb). Announce-table front art 1024×256 is a missing Shinobi branding surface |
| 6 | **Normal + emissive maps** — every surface is colour-only; LED has no emissive texture | Medium-high — the difference between "neon" (flat glow) and 2K's LED (bulb relief + emissive) in every close shot | 2K26 kit maps, in hand: mat normal 2048² (4.87 MB), barricade straight normal 2048² (5.67 MB), LED bulb emissive 256², tron LED emissive 1024² | Embed/wire the real kit maps (phone: downscale normals to 1024 max, keep emissives at 256²); do not delete normal maps to save bytes — compress them |
| 7 | **Pyro hardware** — bursts are sprites + cones; no cannon mesh | Medium — visible at entrances / pyro moments, invisible the rest of the time | `9108_Pyro_Cannon` (167.8 KB `.mcd`) + `6009_DX_pyro_cannons` / `6070_Goldberg_Pyro_Cannons` / `6050_Kane_Ring_Pyro` / `6041_Blayze_Pyro` | **Needs VM/CAK extraction**. The 9108 *spec* is already followed procedurally, so this is a geometry swap, not a look change |
| 8 | **Ramp / entrance** — no ramp geometry, no lift, no platform | Medium — entrances walk in from nowhere | `2925_SM_Entrance_Lift` (140 KB), `2926_BL_Platform` (21 KB), `9338_Riser` (590 KB, `.hkt`); ramp in crowd brick (`stageZ = -(HZ + 8.5)`) | **Needs VM/CAK extraction** for the lift/platform; ramp is procedural in the crowd brick already |
| 9 | **Branding surfaces 05–20 (16 missing)** — apron side/back, turnbuckle pads, announce-table front/side, floor, titantron, LED apron, stage/ramp, barricade, arena banner, light-rig banner, 2 promo posters, 2 crowd signs | Medium — each is a small surface, together they are the difference between "a reskinned club" and "Shinobi Island" | Branding spec canvases (measured): apron 1024×256, tron 1024×512, floor 1024×1024, wall 1024×1024, barricade 1024×768, turnbuckle pads 512×512, announce table 1024×256 | Procedural/generative stand-in (generate at measured canvases, batches of 4 — HTTP 429 hit the branding lane). Only 4/20 done |
| 10 | **Crowd dressing props** — no signs, no cameras, no inflatables, no ring bell | Medium-low — the crowd reads as a mass, not a crowd of people | `9363_Crowd_Sign` (2.8 KB), `6090_Placard`, `9354_Large_Sign`, `9213_4k_Camera_01b` (1.91 MB), `6056/6057_Wacky_Tube_Men`, `9234_Balloon_Arch` (5.04 MB), `0003_Ringbell` (42 KB) | **Needs VM/CAK extraction** (all are `.mcd` in `bakedfile01`, none converted) |
| 11 | **Skinned ropes / apron / mat** — ropes are rigid tubes, 0 joints; 2K rope is a 26-joint skinned span, apron 66 joints, mat 19 | Medium-low in stills, high in motion — ropes cannot bow/whip; visual rope and physics chains will disagree | 2K26 `rope.glb` (4,145 tris file, 26 joints) / `apron01.glb` (66 joints) / `ring_mat.glb` (19 joints) — in hand, but four-sided | Procedural stand-in: build 26-joint rope spans at Face Club heights (1.36/0.88/0.40 m) — or rescale to 2K heights and record it. Owner call owed on the rope-skinned question before building the segmented-rope version |
| 12 | **Wiring — the whole rig is harness-only** | Not visible in a render, blocks everything in play | N/A — Bannon-side work | `BANNON_SHINOBI_RIG` / arena-spec entry (`arenas/shinobi_island.json`), loader, animated sweep over time (not fixed T=3.1), close-view HUD rule, `.showprofile` for SATURDAY NIGHT LEVEL 99, creator picker, **both** deploy lists (`build_deploy_tree.py` WHOLE_DIRS + `bundle_apk_assets.cjs`), branch → PR, CHECKPOINT first, `phone_play` census |
| 13 | **Steps texture/placement polish** — steps exist in the renders (dark steel) but carry a stand-in texture | Low — steps are present and the default is measured-real | Props `0032/0033/0034` silver stairs (creator-known, `.hkt` present) + `9286_Stairs`; measured default (+304.4, 0, ±304.4) cm, yaw 45°/135° | Keep TNA/2K26 steel-steps texture (already the plan); placement is the measured 2K26 default — this one is nearly closed |
| 14 | **Audio** — no themes, crowd bed, commentary, pyro sound | Zero visual impact; full sensory gap | 90 `.pck` banks (27.16 GB, catalogued not decoded); `MusicList.jsfb` 64 KB missing; repo 75 audio entries (35.6 MB) unwired; `BANNON_JUKEBOX` exists | Decode `MusicList.jsfb` (VM) → wire track list into `BANNON_JUKEBOX`; wire the 75 in-repo clips; do not invent a track list |
| 15 | **Camera verification** — hex ×0.744 preset is arithmetic only; arena-close framing is pyramid-led | Low — framing is good, proof is missing | No 2K26 camera preset in hand (camera lives in 3-track clip data + engine cameras) | Verify in a live match (`phone_play`); owner call if the ring should lead the arena-close frame instead of the pyramid |

### What is NOT missing (do not re-do)

- **Mat-top height** — 1.05 m vs 2K 1.067 m (1.7 cm). Do not stretch the geometry.
- **Dark-with-depth lighting** — hemisphere + ambient + FogExp2 0.004 + AO discs + 1 shadow map is the right phone trade; SSAO's absence is documented and deliberate, not an oversight.
- **Crowd cost discipline** — 600 fans / 3 draw calls / ~48 tris per fan is cheaper than the 2K-brick FIX 3 target (~110/fan) and inside the ≤30k crowd budget.
- **The "no grey" bar** — met: every mesh is textured or real black. Do not re-open the texture pass to chase the 2K19 shells; the shells are a separate lane.
- **Steps default** — measured from 28/88 PropsSets, owner-confirmed (two staircases, 3 treads, stage side, entry corner + far corner by the announce table).

## 4. Figure checks / discrepancies found while auditing

1. **"2K19 shells textured 781/866 meshes" (brief) vs 814/866 (sources).** The catalogue and
   the texture-hunt file agree: **814/866 mesh objects textured, 94.4% of triangles**,
   46 unique mesh names unmapped. The brief's 781 figure could not be verified in any
   source read and conflicts with the measured 814 — use 814/866. (Possible origin: 781
   may count a subset, e.g. excluding one shell — not established; do not use it.)
2. **"85% textured (6,563/7,719)" (brief).** 6,563/7,719 = 85.0% — arithmetic checks out.
   Note the reskin doc's own claim is stronger ("no grey anywhere… every mesh is either
   textured or real black"), i.e. 100% of meshes are *covered*; 85% is the share of tris
   carrying a texture image vs flat/black PBR. Both statements can be true; keep them
   distinct — do not upgrade 85% to 100% textured.
3. **"2K26 textures 56 files" — confirmed**, with the dedupe note: 56 files / **42 unique
   blobs** (md5-verified). Ship the 42, not the 56.
4. **"Arena/stadium chairs 679 KB never placed" — confirmed as stated** in the hidden-assets
   file (4 files never placed). Note the kit GLBs on disk sum slightly higher
   (`arena_chair` 500,944 B + `stadium_chair` 274,820 B ≈ 776 KB) — the 679 KB figure is
   the catalogue's; treat it as the catalogue's number, not re-measured here.
5. **"88 PropsSets 128 spots each" — slightly imprecise.** 128 is the number of prop
   *placement points* per arena in Create-An-Arena, not "spots each PropsSet carries".
   88 PropsSets are decoded; only Prop 32 (stairs) has been censused. Corrected in §0.
6. **"Tron 19.544×5.954 m floor-standing" — confirmed** (measured titantron GLB face).
7. **"Pyro 9108 spec" — confirmed as a spec followed procedurally**, not as converted
   geometry. The real `9108_Pyro_Cannon.mcd` (167.8 KB) is unconverted.
8. **"600 instanced fans ~28.8k tris" — confirmed** (~48 tris/fan × 600). Note this is
   cheaper than the crowd plan's FIX 3 target (~110 tris/fan) — the fans have no arms.
9. **"Truss y=10.5, 4 moving heads, 8 lasers" — confirmed** from the lighting doc.
10. **"24 AR HUD panels" — confirmed** (far side only, billboarded, gated off in close view).
11. **Ring-kit placed totals:** brief's 121,076 tris placed is the *file* total; the
    *rendered* total after `dress()` removals is **119,360**. Both are used above with the
    distinction stated.

## 5. Recommended order of work (audit view, not a plan)

1. Wire the in-hand real parts first (tron GLB, LED barricade GLB, kit chairs) — no
   extraction needed, biggest visual lift per hour.
2. Generate the 16 missing branding surfaces at the measured canvases (batches of 4).
3. VM extraction batch 1 (when the VM is back): 9271 rig family, 9108 pyro family,
   0006/0007 announce table, 6058 seats (split + decimate), 9363/6090/9354 signs,
   9213 camera, 0003 ring bell.
4. Normal + emissive maps onto the Shinobi materials (phone: normals ≤1024, emissives 256²).
5. Crowd variation + `crowdReaction` wiring + far-fan impostors.
6. Skinned rope spans at Face Club heights (owner call on the rope-skinned question first).
7. Audio last (no visual impact, but the gap is total — `MusicList.jsfb` decode → jukebox).
8. `phone_play` census on the hosted build after wiring — no merge on a harness census alone.
