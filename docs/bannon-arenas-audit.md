# Bannon — arena audit (every arena in hand)

Date: 2026-11-22. Auditor method: parsed every GLB on disk (size / meshes / tris /
embedded images, counted from GLB accessors), read the lane records listed below,
and cross-checked render reports. No GLB was re-rendered, re-textured, or modified
in this lane; no git push / merge. Eye-check verdicts below are the lane records'
own verdicts, cited per row — this audit did not re-eye-check renders.

Sources read: `bannon-shinobi-lighting-crowd.md`, `bannon-faceclub-shinobi-island.md`,
`bannon-all-textured-retextured.md`, `bannon-list-1-to-6-done.md`,
`bannon-2k26-show-universe-island.md`, `bannon-missing-arenas.md`,
`bannon-gap5-rebrands.md`, `bannon-remaining-textures.md`, `bannon-2k26-mods-pull-in.md`,
`~/MEMORY.md` (Bannon arena/lighting notes), plus on-disk
`bannon-actual-arenas/INVENTORY.md`, `bannon-stages-textured/renders-2k19/RENDER_REPORT.md`,
`bannon-stages-textured/glb-arena-textured/repair-report.json`,
`bannon-hidden-arenas-catalogue.md`, `bannon-dynasty-labyrinth-spec.md`.

## Reading guide — what "lit / crowd / stage" mean here

- **Lit?** Only Shinobi Island has a dedicated lighting rig (`shinobiRig`).
  Every other arena was rendered under the generic harness viewer lights only
  (same lights + tone mapping in `bannon-actual-arenas/render.html` /
  `bannon-stages-textured/viewer-2k19/render.html`); none has a baked or
  designed lighting rig, moving heads, lasers, or pyro in its GLB.
- **Crowd?** Only Shinobi has fans (600 instanced). 2K19 stadiums have empty
  seat geometry (chair meshes), not fans. No other arena has any crowd.
- **Textured?** "Real" = textures decoded/embedded from the actual game files.
  "Flat-PBR" = solid-colour material, no image. "Procedural stand-in" =
  Bannon-built geometry, labelled as such — never presented as real 2K geometry.
- **Show-worthy?** Verdict = could it be shown to the owner / put in a match
  today, as-is, on the phone/PWA build. "No" usually means "not wired / not in
  the playable build", not "bad geometry" — almost nothing in this audit is
  wired into the live build yet (live = ring kit PR #351 + chop only).

## 0. Summary counts

| Group | Count | Show-worthy now |
|---|---|---|
| 2K19 arena GLBs (textured copies) | 8 | 3 PASS, 5 PASS WITH DEFECTS (as renders; none wired into the game) |
| 2K26 ring-kit GLBs | 17 (1 kit) | Yes as a kit — but 1 part untextured, total 120k tris is 80% of the phone budget |
| Face Club / Shinobi Island | 2 arenas + 2 rings (several builds) | **Shinobi: YES — the only fully lit + crowded arena**; Face Club original: yes as a render |
| TNA six-sided ring (orig + LUCHA rebrand) | 2 | **LUCHA: YES** (render-proven) |
| Six/eight-sided procedural rings | 6 variants + cage | Yes as renders; 8-sided is Bannon-original (no real source exists) |
| Bannon-canon retextures | 6 | 3 rings PASS by eye; RAW shell/stage PASS WITH DEFECTS |
| 2K26 `.arenaprofile` presets | 37 (+ 5 hidden profiles) | Data only — no geometry, not renderable alone |
| Gap-5 arena specs (NETFED / PROVING / SANDLOT) | 3 JSON specs | No — spec only, no geometry, not wired |
| Missing arenas (Dynasty's Labyrinth first) | 13 spec-only | No — spec only, several book facts still GAP |
| `.cak` arena packs in hand, unextracted | 8 (+ ERAS, now verified) | No — geometry locked inside opaque `.cak`s |
| Octagon alternatives (3DAssets.dev) | 3 reference GLBs | No — reference parts only |

**Headline: exactly one arena is lit + crowded + textured + eye-verified end to
end — Shinobi Island.** Everything else is either (a) textured but unlit /
crowdless, (b) a ring with no arena around it, (c) data/spec only, or (d)
locked in an unextracted `.cak`.

---

## 1. 2K19 arenas — 8 GLBs, real geometry, textured from the actual game

Textured copies: `bannon-stages-textured/glb-arena-textured/` (8 files, 54 MB total).
Untextured originals in `bannon-actual-arenas/glb/` (same tri counts, 0 images).
Embed: 102 real 2K19 PNGs + 775-entry texmap. Repair pass applied 2026-11-22
(list-5 lane, `repair-report.json`): 14 NaN-UV meshes planar-repaired, 2 absurd-UV
meshes repaired, all 46 unmapped meshes given real-2K19-texture flat fallbacks —
so post-repair every non-screen mesh is non-white. The 39 procedural
`yModelMovie` video screens remain textureless by design (screens-off near-black
in the viewer, never grey).

| Arena | File (textured copy) | Size | Meshes | Tris | Textured | Lit? | Crowd? | Stage / tron? | Renders (eye-checked) | Verdict |
|---|---|---|---|---|---|---|---|---|---|---|
| RAW stadium shell | `arstadium00029.glb` | 9,124,352 B | 216 | 162,604 | 216/216 meshes, 100% tris | Generic viewer lights only | Empty seat geometry only | No stage in file (pairs with `arfloor00062`) | `renders-2k19/arstadium00029_{wide,close,inside}.png`, 1280×720 | **PASS** — defects: floor/roof UV smear (diagonal streaks); pixel-identical to 00022 (same 16-image set — plausibly Raw/SD share one shell, confirm intended) |
| SmackDown stadium shell | `arstadium00022.glb` | 9,123,036 B | 215 | 162,603 | 215/215, 100% | Generic viewer lights only | Empty seats only | No stage in file | `renders-2k19/arstadium00022_{wide,close,inside}.png` | **PASS** — same defects as 00029; renders pixel-identical to 00029 |
| WrestleMania bowl | `arstadium00011.glb` | 3,009,216 B | 148 | 24,557 | 119/148 real + 29 fallback-covered (post-repair) | Generic viewer lights only | Empty seats only | No stage in file (pairs with 00105 + 00007) | `renders-2k19/arstadium00011_{wide,close,inside}.png` | **PASS WITH DEFECTS** — seating wears a wall texture (`met_st_wall2.png` zebra striping); giant sky dome dominates wide/close, inside view is the informative one |
| WM31 stage | `arentrance00105.glb` | 10,443,716 B | 77 | 83,244 | 55/77 real + 18 procedural screens + 4 fallback-covered | Generic viewer lights only | None | **Stage itself** — WRESTLEMANIA lettering legible; striped/hatch screen panels (textured meshes, not screens) | `renders-2k19/arentrance00105_{wide,close}.png` | **PASS WITH DEFECTS** — floor UV smear; striped panels |
| NXT stage | `arentrance00018.glb` | 5,030,336 B | 74 | 60,852 | 62/74 real + 11 procedural screens + 1 fallback-covered | Generic viewer lights only | None | **Stage itself** — curtain, ramp, ribbon strips read well | `renders-2k19/arentrance00018_{wide,close}.png` | **PASS WITH DEFECTS** — centre screen white diagonal hatch (likely an `mlight*` texture); floor UV smear |
| Arena floor | `arfloor00062.glb` | 8,397,996 B | 75 | 78,380 | 61/75 real + 8 procedural screens + 6 fallback-covered | Generic viewer lights only | None | Floor + stage base, blue LED strips read well | `renders-2k19/arfloor00062_{wide,close}.png` | **PASS WITH DEFECTS** — floor UV smear; floating white zigzag light-rig shapes above the stage |
| WM31 ceiling / truss rig | `arceilinglight00007.glb` | 10,489,940 B | 57 | 116,237 | 51/57 real + 6 fallback-covered (incl. a 22,667-tri truss column) | Generic viewer lights only | None | **This IS the light rig** (geometry only — no lights, no beams in the GLB) | `renders-2k19/arceilinglight00007_{wide,close}.png` | **PASS** — truss reads correctly, very dark; it is a lighting *structure*, not a lighting rig |
| LED apron board | `arledapron05.glb` | 115,876 B | 4 | 384 | 2/4 real + 2 procedural screens | Generic viewer lights only | None | LED frame correct; screens stand rotated ~90° out of the apron plane (source node rotation on `032A/032B_movie_81x`) | `renders-2k19/arledapron05_{wide,close}.png` | **PASS WITH DEFECTS** — rotated screens |

Presets (from `INVENTORY.md`): RAW_2K = 00029+00062 (240,984 tris);
SD = 00022+00062; WM = 00011+00105+00007 (224,038 tris);
NXT = 00018+00062 (139,232 tris). **None is wired into the playable build.**
Tri note: RAW/SD shells alone (162k tris each) already exceed the ~150k phone
target before any ring is added; the RAW shell to ≤30k by decimation was proven
unreachable (list-5 lane) — part-culling/LOD is an owner content decision.

---

## 2. 2K26 ring kit — 17 GLBs, real geometry + real textures

Location: `bannon-actual-arenas/glb/2k26_*.glb` (~30 MB). Placed-ring total
120,080 tris / 135 meshes (re-measured 121,076 in the quality lane).
Stage/tron: `2k26_titantron.glb` is the real 2K26 tron (19.544 × 5.954 m measured).
Lighting: none in the kit (no rig GLB). Crowd: none — chairs are props, not fans.
Renders: `bannon-actual-arenas/renders/ringkit_{wide,close}{,_fixed}.png`,
`ringmat_*`, `titantron_*`, `barricade_*` (eye-checked in the arenas lane;
ringkit close was re-shot fixed).

| File | Size | Meshes | Tris | Images | Textured? |
|---|---|---|---|---|---|
| `2k26_ring_mat.glb` | 5,200,276 B | 2 | 464 | 3 | 100% real 2K26 |
| `2k26_apron01.glb` | 2,519,204 B | 2 | 3,648 | 3 | 100% |
| `2k26_apron01_sd2024.glb` | 2,788,184 B | 2 | 3,648 | 3 | 100% |
| `2k26_led_apron.glb` | 118,736 B | 4 | 432 | 6 | 100% |
| `2k26_corner_post.glb` | 140,364 B | 1 | 2,728 | 1 | 100% |
| `2k26_led_corner_post.glb` | 1,205,620 B | 4 | 3,876 | 6 | 100% (3,852 in INVENTORY.md; 3,876 parsed locally) |
| `2k26_turnbuckle.glb` | 94,644 B | 1 | 842 | 1 | 100% |
| `2k26_turnbuckle_cover.glb` | 640,216 B | 1 | 346 | 2 | 100% |
| `2k26_rope.glb` | 524,680 B | 2 | 4,145 | 2 | 100% (4,064 in INVENTORY.md; 4,145 parsed locally) |
| `2k26_barricade_modern_led.glb` | 10,537,400 B | 24 | 48,448 | 6 | 100% |
| `2k26_barricade_full_a.glb` | 53,996 B | 1 | 38 | 3 | 100% (flat strip, NOT a full barricade) |
| `2k26_barricade_full_b.glb` | 53,916 B | 1 | 40 | 3 | 100% (flat strip) |
| `2k26_arena_chair.glb` | 500,944 B | 4 | 632 | 2 | 100% (352 in INVENTORY.md; 632 parsed locally — shipped, not placed) |
| `2k26_stadium_chair.glb` | 274,820 B | 3 | 212 | 2 | 100% (shipped, not placed) |
| `2k26_floor.glb` | 3,049,264 B | 15 | 1,197 | 6 | 100% (14/15 prims textured; `Stage` mesh UVs −13.5…22.4, REPEAT tiling, left alone) |
| `2k26_floor_mattress.glb` | 69,752 B | 22 | 1,003 | **0** | **0% — the kit's one exception.** Single material `2k26_mattress_flat` [0.09,0.09,0.10], a deliberate dark flat, not grey. No mattress texture exists in `textures-2k26/` (57 files) — needs a CAK re-extract or a keep-the-flat decision |
| `2k26_titantron.glb` | 2,717,960 B | 4 | 364 | 7 | 100% (3/4 prims textured) |

**Verdict: SHOW-WORTHY as a kit (it is the live ring in PR #351), with two
caveats — the mattress is untextured, and the placed total (~120k tris) is
~80% of the whole ~150k phone budget before any arena shell, crowd, or lighting
is added.** Optimizer lane got the ring to 27,662 rendered tris (−77%) in
workspace files, not yet in the live build.

---

## 3. Face Club / Shinobi Island — Def Jam real geometry, reskinned

Geometry source: Def Jam Vendetta recomp (GPL-3.0), real `model.arena`
(DJARENA1). Arena 7,719 tris (real), ring hand-built from real parameters
(`vendetta_ring.cpp` `buildRing` — the ring is procedural code in Def Jam,
not a stored mesh). Scale: side 4.041 m, corner-to-corner 8.083 m, mat top
1.05 m, ropes 1.36/0.88/0.40 m above mat.

| File | Size | Meshes | Tris | Images | Textured? | Lit? | Crowd? | Stage/tron? | Renders (eye-checked) | Verdict |
|---|---|---|---|---|---|---|---|---|---|---|
| `bannon-rings-6-8/glb/faceclub_arena.glb` (full GS build) | 2,318,572 B | 36 | 7,719 | 33 | **6,563/7,719 (85.0%)** — GS decoder built this run (`work/gs/gs_decode.py`, 310 GIF uploads replayed, 32 textures); remaining 1,156 tris untextured by design (556 shadow-floor = real black shadow, 600 `floor_plane` translucent tint) | Generic viewer lights only | People meshes are real Def Jam crowd silhouettes (tables/chairs/people as geometry, not animated fans) | No tron in `model.arena` — stage = floor + tron backdrop, added from 2K26 kit at wiring time | `renders/faceclub_arena_{wide,close,inside}.png`, 1280×720, eye-checked | **SHOW-WORTHY as a render** — the Def Jam original; not the Bannon ship version (Def Jam branding) |
| `bannon-rings-6-8/glb/faceclub_arena.textured.glb` | 2,045,296 B | 10 | 7,719 | 2 | 384/7,719 (5.0%) — mat @22BE + floor @23F7 only | Generic viewer lights only | As above | As above | `renders/faceclub_arena_textured_{wide,close}.png` | **STALE — superseded** by the full 85% build above; do not show as current |
| `bannon-rings-6-8/glb/faceclub_ring.glb` | 591,072 B | 8 | 1,224 | 1 | Mat-top textured (@22BE); rest flat PBR | Generic viewer lights only | — | — | `renders/faceclub_ring_{wide,close}{,_fixed}.png` | Show-worthy as a render (Def Jam original) |
| `bannon-rings-6-8/glb/shinobi_island_arena.glb` (v2, full) | 2,853,124 B | 36 | 7,719 | 33 | 6,563/7,719 (85.0%) real textures re-graded near-black + neon green | **YES — `shinobiRig`** (see §3a) | **YES — 600 instanced fans, 3 draw calls, ~28.8k tris, ~10% with glowing phones** | Tron/backdrop = generated SHINOBI 99 titantron image; centrepiece pyramid + SHINOBI/LEVEL 99 banners; stage from 2K26 kit at wiring time (not in GLB) | `renders/shinobi_arena_{wide,close,inside}.png` + `*_lit.png` (5 lit renders, 1280×520, eye-checked) | **SHOW-WORTHY — the only fully lit + crowded arena in hand** |
| `bannon-rings-6-8/glb/shinobi_island_ring.glb` | 1,668,060 B | 8 | 1,224 | 2 | Mat-centre SHINOBI 99/LEVEL 99 + neon ropes/pads; rest flat-PBR neon/steel, not grey | **YES — `shinobiRig`** | Via arena crowd | Apron = SHINOBI apron-front branding image | `renders/shinobi_ring_{wide,close,top}.png` + `*_lit.png`, eye-checked | **SHOW-WORTHY** |
| `bannon-stages-textured/glb-textured/shinobi_island_arena.glb` (v1) | 3,510,724 B | 11 | 7,719 | 6 | 6,563/7,719 claimed (85%) with real 2K26 textures + flat-PBR fallbacks | Generic viewer lights only | As Face Club | As above | `renders/shinobi_arena_{wide,close,inside}.png` (v1 set) | Superseded by v2 + lit renders; v1 renders still valid as the pre-lighting record |

### 3a. Shinobi lighting + crowd — DONE harness proof (NOT redone in this audit)

Per `bannon-shinobi-lighting-crowd.md`, verified by eye 2026-11-22: `shinobiRig()`
in `bannon-rings-6-8/viewer/render.html`, fixed show time T=3.1. Green hemisphere
+ faint dark-green ambient, FogExp2 0.004, one shadow-casting spot (1024 map),
gradient AO discs (15 m ring disc + 6 post + 2 step discs), glowing hex floor
outline, truss at y=10.5 with 4 moving-head fixtures (sweeping spots + volumetric
beam cones + floor pools), 8 lasers fanning outward, pyro at stage corners
(2K 9108 spec), 600 instanced fans, 24 billboarded AR HUD panels (wide/inside
only — gated off in close views after the laser-wall/HUD-streak bug fix).
Arena scene ~8,307 tris lit; ring scene ~1,764–1,812 tris lit; crowd ~28.8k tris.
**Not yet a game brick** — wiring (`BANNON_SHINOBI_RIG` / arena-spec entry /
loader / animated sweep) is not written, not in any PR; no `phone_play` census.
**Stand-ins, labelled:** truss, moving heads, beams, lasers, pyro cones, crowd
bodies are procedural, built to 2K prop specs (light rigs 9271/9289/9250/9282/9251,
pyro 9108). The real `.mcd` rigs are unconverted, inside `bakedfile01` on the
(unreachable) Oracle VM; `mcd2glb` is a VM-only step.

---

## 4. TNA six-sided ring — real TNA geometry, 100% textured

Source: TNA iMPACT! PS2 `phm/ORLANDO1_ORLANDO.phm` decoded; textures from
decoded TNA TIM PNGs (ORLANDO set). Mat top 0.692 m (the game's own proportions,
not 2K26's 1.067 m); rope bands 0.228/0.459/0.694 m above mat; hex bbox
5.486 × 4.752 m at ×1.0 true scale; apron overhang 0.106 m; no baked steps.

| File | Size | Meshes | Tris | Images | Textured? | Lit? | Crowd? | Stage/tron? | Renders (eye-checked) | Verdict |
|---|---|---|---|---|---|---|---|---|---|---|
| `bannon-rings-6-8/glb/tna_sixsided_ring.glb` | 1,066,044 B | 17 | 1,482 | 17 | **100%** — all 17 meshes, real TNA textures | Generic viewer lights only | None (ring only, no arena) | None (ring only) | `renders/tna_orig_{wide,close,top}.png`, eye-checked | **SHOW-WORTHY as a ring** — TNA branding intact, so not the ship version |
| `bannon-rings-6-8/glb/tna_sixsided_ring_lucha.glb` | 1,117,360 B | 19 | 1,490 | 19 | 100% — real TNA textures kept except branding surfaces: skirt → "LUCHA ETERNAL" once per face, ropes/pads → flat LUCHA orange, mat centre → baked hexagon decal. Zero `TNA`/`EG_`/`EO_` strings survive | Generic viewer lights only | None (ring only) | None (ring only) | `renders/tna_lucha_{wide,close,top}.png`, 1280×720, all PASS | **SHOW-WORTHY — LUCHA ETERNAL's six-sided ring.** Wiring: `wiring/arenas/lucha_six_sided.json` FINAL + `BANNON_RING_NSIDED.html` `lucha_tna` variant; not yet landed in repo (no clone/`gh` auth in that lane) |

---

## 5. Six / eight-sided procedural rings — Bannon-original stand-ins, labelled

Builders are procedural (no real 2K/TNA geometry). All in `bannon-rings-6-8/glb/`
and `bannon-stages-textured/glb-textured/` / `glb-bannon/`.

| File | Size | Meshes | Tris | Images | Textured? | Lit? | Crowd? | Stage/tron? | Renders (eye-checked) | Verdict |
|---|---|---|---|---|---|---|---|---|---|---|
| `sixsided_aaa.glb` / `sixsided_bannon.glb` / `sixsided_impact.glb` (textured copies) | 743,868–743,872 B each | 7 | 1,224 | 6 | 6/7 prims textured (97.1% tris); only `steel_steps` (36 tris) bare steel PBR | Generic viewer lights only | None | None | `renders/six_{aaa,bannon,impact}_{wide,close}{,_fixed}.png` | Show-worthy as renders; AAA/IMPACT variants carry non-Bannon branding — rebrand before shipping |
| `sixsided_aaa/bannon/impact.glb` (rings-6-8 originals) | 138,560–138,616 B each | 7 | 1,224 | 0 | 0% — untextured PBR originals | Generic viewer lights only | None | None | As above (fixed renders) | Superseded by textured copies |
| `eightsided_ring.glb` (textured) | 786,656 B | 7 | 1,620 | 6 | 6/7 prims, 1,584/1,620 tris (97.8%) | Generic viewer lights only | None | None | `renders/eight_ring_{wide,close}{,_fixed}.png` | Show-worthy as a render |
| `eightsided_cage.glb` (textured) | 734,812 B | 7 | 1,140 | 6 | 5/7 prims, 1,008/1,140 tris (88.4%); fence is translucent PBR, not grey | Generic viewer lights only | None | None | `renders/eight_cage_{wide,close}{,_fixed}.png` | Show-worthy as a render. **Caveat: fence 2.40 m in GLB vs spec 1.753 m — rebuild GLB at 1.753 m before shipping** |
| `eightsided_ring.glb` / `eightsided_cage.glb` (rings-6-8 originals) | 181,396 / 129,552 B | 7 | 1,620 / 1,140 | 0 | 0% PBR | Generic viewer lights only | None | None | As above | Superseded by textured copies |
| `glb-bannon/eightsided_octagon.glb` (OCTAGON rebrand) | 1,522,900 B | 7 | 1,620 | 6 | 6/7 prims textured; OCTAGON #11cfff, NO ESCAPE | Generic viewer lights only | None | None | `renders-bannon/eight_octagon_{wide,close,top}.png`, PASS by eye | **SHOW-WORTHY as a ring** (rebrand; see §6) |
| `glb-bannon/sixsided_lucha.glb` (LUCHA rebrand of `sixsided_aaa`) | 1,865,424 B | 7 | 1,224 | 6 | 6/7 prims; LUCHA #e67e22/#ffd24a | Generic viewer lights only | None | None | `renders-bannon/six_lucha_{wide,close,top}.png`, PASS by eye | **SHOW-WORTHY as a ring** — note: this is the *procedural* LUCHA ring; the *real-geometry* LUCHA ring is the TNA rebrand in §4, which is the one wired |

**Honesty note (three lanes agree): no real eight-sided roped ring exists
anywhere public** — PWM searches (0 hits), Sketchfab/CGTrader/3D Warehouse/
Free3D/3DExport all return MMA cages, never a roped 8-sided ring. The
eight-sided ring is and stays Bannon-original. Closest real reference:
FightBro Octagon Ring (ropes, 7.1 m corner-to-corner, $18k+ physical product —
dimensions only). Octagon alternatives on disk (`bannon-mods/octagon-alternatives/`:
`octagonal-cage-panel-18029.glb` 480 tris / 25 KB, `boxing-ring-18032.glb`
504 tris / 28 KB, `wrestling-ring-18034.glb` 376 tris / 21 KB, 3DAssets.dev,
free no-attribution commercial licence) are **reference parts only** — a cage
panel, not ropes — not ship assets.

---

## 6. Bannon-canon retextures — 6 GLBs in `bannon-stages-textured/glb-bannon/`

Builder: `work-bannon/retexture_bannon.py` (image-byte replacement, Shinobi-lane
pattern; geometry/UVs/tri counts unchanged, asserted). No WWE/AAA/IMPACT branding
stays on the retextured pieces. Renders: 15 files, 1280×720, in
`bannon-stages-textured/renders-bannon/`, zero Playwright errors.
Lighting: generic viewer lights only. Crowd: none. Stage/tron: BANNON tron
panel composed on the stage (titantron art doesn't exist yet for these brands);
procedural video screens carry no static texture (big black screen on stage
needs a runtime Bannon screen feed, not a texture swap).

| File | → Brand | Size | Meshes | Tris | Images | Textured? | Renders (eye-checked) | Verdict |
|---|---|---|---|---|---|---|---|---|
| `bannon_ring_bannon.glb` | BANNON #ff7a1a, THE ARCHITECT | 2,378,656 B | 60 | 11,610 | 4 | 32/60 prims textured | `renders-bannon/bannon_ring_{wide,close,top}.png` + skirt/top | **PASS WITH DEFECTS** — mat reads upright in top view; ropes/pads render pale gold in the viewer, not orange (pre-existing defect, also in the untouched original; embedded images verified solid #ff7a1a, avg RGB 254,121,26 — needs a rope/pad mesh rebuild in the Blender source, re-embedding won't help); skirt is solid orange, not banner art (apron box maps each face to a thin slice — legible mark is the mat) |
| `sixsided_lucha.glb` | LUCHA ETERNAL #e67e22/#ffd24a | 1,865,424 B | 7 | 1,224 | 6 | 6/7 prims | `renders-bannon/six_lucha_{wide,close,top}.png` | **PASS** by eye — mat/apron/ropes all pass |
| `eightsided_octagon.glb` | OCTAGON #11cfff, NO ESCAPE | 1,522,900 B | 7 | 1,620 | 6 | 6/7 prims | `renders-bannon/eight_octagon_{wide,close,top}.png` | **PASS** by eye |
| `arfloor00062_bannon.glb` | BANNON (RAW stage/floor) | 9,212,720 B | 75 | 78,380 | 26 | 67/75 prims | `renders-bannon/bannon_arena_{wide,inside,stage}.png` | **PASS WITH DEFECTS** — arena inside view shows the BANNON ring in the bowl with orange stage panels + BANNON tron panel; stage wordmarks fragment across the 2K19 atlases (not legible — proper fix is re-UVing those stage meshes) |
| `arledapron05_bannon.glb` | BANNON LED apron | 181,084 B | 4 | 384 | 2 | 2/4 prims | `renders-bannon/led_apron_bannon_wide.png` | PASS WITH DEFECTS (inherits the rotated-screen defect from §1) |
| `arstadium00029_bannon.glb` | BANNON (RAW shell, byte copy) | 9,124,352 B | 216 | 162,604 | 16 | 216/216 prims | `renders-bannon/bannon_arena_wide.png` | PASS WITH DEFECTS (inherits §1 RAW shell defects; byte copy of the textured shell) |

Not done here: the other 14 brands' rings; SD→JPCW / WM→AWE/HOLLYWOOD /
NXT→PROVING retextures; `.arenaprofile` logo-field hygiene; 2K26 ring-kit
branding audit; barricade/announce-table art (surfaces 08/09/13/14 don't exist
yet for these brands).

---

## 7. 2K26 arena profiles — 37 real profiles + 5 hidden, data only, NO geometry

File: `bannon-actual-arenas/arenaprofiles-2k26.json` — 37 profiles, single-line
CSV, `ProfileStart`, 56/58 fields (slot_id, template, name, 7 part_hashes —
not decoded to part names, part_slots, menu_image, announcer, logo, show,
venue_size, era). **A profile cannot be rendered as a 3D arena by itself**;
it renders through Bannon's procedural arena or the mapped 2K19 GLB sets,
driven by profile fields. Lit? N/A (no geometry). Crowd? N/A. Stage/tron? N/A
(fields only). Renders: none possible. **Show-worthy: NO — data only.**
Packs: Rev FREE PACK (7: RAW/SD 2026 slots 181/182/186/187/188/189,
Elimination Chamber 2026 slot 183), ERAS 26 V4 (24: WM 1–12, NWA/WCW/
Halloween Havoc/Starrcade/RAW 93/Boston Garden/Collision in Korea),
WM42 by MF (4: slots 990–993), JCW Lunacy (slot null), GM Construct
(slot null). Templates: DEFAULT 21, NXT 7, GM METLIFE 5, SMALL VENUE 4.
Venue: NORMAL 31, LARGE 6. 35/37 map onto 2K19 GLB sets; 2 render procedurally.
Logo field values: NONE / CLASSIC WWE LOGO / GOLDEN ERA / CURRENT WWE LOGO —
rewrite to NONE on Bannon export (reskin rule). 309 distinct part/slot hashes;
the two most-shared (`18286450576905894712` ×24, `16737847512115217581` ×18)
run through nearly the whole ERAS pack — one conversion unlocks most of ERAS.

Hidden profiles NOT in the 37 (from `bannon-hidden-arenas-catalogue.md`):

| Profile | Slot | Template / venue | Logo | Status |
|---|---|---|---|---|
| Hell in a Cell 2009 (`RedWolf_5_HIAC09.arenaprofile`, 509 B) | **905** | DEFAULT / NORMAL, PPV | ATTITUDE ERA SCRATCH LOGO (only profile anywhere with this value) | Name field is an ID (`4294957743`); 6 part_hashes + 1 blank; part_slots use the 183xx Chamber family — the cell likely reuses chamber-structure parts |
| TLC 2009 (`TLC 2009_888.arenaprofile`, 550 B) | **888** | PPV / **LARGE VENUE** | ATTITUDE ERA SCRATCH LOGO | Raw file extracts as 0 bytes on this VM (RAR5 blocker); values from earlier lane. Its `.propsprofile` (2,726 B) is the only placed-prop data in hand for any mod arena (table/ladder/chair rows) — not re-readable here |
| The Colosseum (`THE COLOSSEUM_.arenaprofile`, 598 B; second file byte-identical fallback copy) | **(blank — empty slot field)** | SMALL VENUE / RAW / NORMAL | NONE | **64 fields, not 56/58** — different/later format; needs a slot assigned + format-aware import. Part_slots 35325–35330 (seen nowhere else). Closest existing shell to Dynasty's Labyrinth (sand floor, travertine stands, gate tunnels, torches, emperor's box, spear racks, marble statues, baked lighting per README) |
| WrestleMania 20 | (unknown — profile unreadable, RAR5) | — | — | Identity lives only in the unextracted `.cak`; pack also carries `Old_WWElogo_Cover.propmaps` — **never convert that file** (literal WWE logo cover) |
| WrestleMania 30 | **No `.arenaprofile` exists at all** | — | — | `.cak` only (23,220,852 B); slot/template/show/logo all inside the `.cak` — least-known pack despite being smallest |

---

## 8. `.cak` arena packs in hand — 8 packs, ALL unextracted

All in `~/workspace/bannon-mods/`. Geometry is locked inside opaque `.cak`s
(FDIR v9.9, Oodle-compressed, filename-dependent key; Rev starts `RVFREE01`).
Only Aurora CAK Foundry v1.7.5 (Windows-only, needs Oodle from the owner's own
2K26 install) opens them; Aurora could not be downloaded here (release URLs
404 through the text fetcher). **No `.cak` geometry is in hand for any of these.**

| Pack | `.cak` size | Profile | Status |
|---|---|---|---|
| Rev Free Pack #1 (RAW/SD/Chamber 2026) | 532,799,912 B | 7 profiles (slots 181–189, incl. Chamber 183) | Unextracted |
| Hell in a Cell 2009 | 75,634,723 B | Slot 905 (§7) | Unextracted |
| TLC 2009 | 148,970,023 B | Slot 888 (§7) + `.propsprofile` | Unextracted; archive RAR5, unreadable here |
| WrestleMania 42 (heisenfick) | 239,209,480 B | 4 profiles (990–993) | Unextracted |
| WrestleMania 20 | 94,008,179 B | Unreadable (RAR5) | Unextracted |
| WrestleMania 30 | 23,220,852 B | None exists | Unextracted |
| The Colosseum (Xeno) | 277,716,278 B | 64-field, blank slot (§7) | Unextracted; most buildable hidden arena (true-ZIP, README, readable profile) |
| ERAS 26 V4 (B4G.TV) | 1,971,545,607 B uncompressed | 24 profiles in the 37 | **PULLED+VERIFIED this run** — resumed `curl -C -` to exactly 1,588,452,459 B, `unrar t` all OK, sha256 `b7117bcf8ad950df979162891ccb79ae43a6e21215cf15020c8f8b391070fb04`; `.cak` itself verified but not yet extracted |
| OG Elimination Chamber (fixed cak) | — (1,652 B Google 404 HTML page) | — | **Dead, 3rd confirmation.** Do not re-attempt. Chamber is already in hand via Rev Free Pack #1 |
| Light-tube deathmatch propset | 1,275 B stub `.cak` | — | Stub only, not an arena |

Extraction order (cages first): Rev Chamber → HIAC → TLC → WM42/20/30 +
Colosseum → ERAS. Do not commit raw `.cak`s.

---

## 9. Gap-5 rebrand specs — 3 JSON specs, APPROVED, free-only, NO geometry

Owner approval 2026-11-22, free-only (Nuketown NOT bought/pulled — Sandlot is
Bannon-original, zero Call of Duty/Nuketown branding/files/geometry).
All in `~/workspace/bannon-gap5/arenas/` (each ~87 KB, `FBannonArenaSpec`-shaped,
128 props, valid JSON) + `~/workspace/bannon-gap5/shows/*.showprofile`
(`ShowProfileStart`, 9 Create-A-Show sections; weekly show names GAP — TBD,
not invented) + `bannon-gap5/RESKIN_PLANS.md`. Branding images: 54 generated
this run, all PIL-verified at exact target px; all three brands 20/20 surfaces.
PR #392 (`muse/gap5-rebrands`, branch from `muse/web-upgrade`) — reskin targets
only, no arena geometry.

| Spec | Brand / show | Ring | Source profile | Geometry in hand? | Lit? / Crowd? / Stage? | Verdict |
|---|---|---|---|---|---|---|
| `netfed.json` (87 KB) | NETFED "GONE VIRAL" #2980f0, Warehouse, FourSided 18 ft (mat 5.363 m, posts ±2.649 m) | 18 ft | `JCW LUNACY` — SMALL VENUE, NORMAL, menu 12, announcer DISABLED, logo already NONE, show MAIN EVENT, 58 fields, part hashes verbatim | **No** — profile data + 2K26 ring-kit build only | Spec only (steps at measured (+3.044, 0, ±3.044) m, yaw 45°/135°; 2 announce tables; chair banks in the 128 props) | **NO — spec only, not wired, no RUN SHOW / SIM SHOW** |
| `proving_ground.json` (87 KB) | PROVING GROUND "PROVE IT" #7f8c8d, Gym, FourSided 20 ft (mat 5.959 m, posts ±2.943 m) | 20 ft | `GM CONSTRUCT` — SMALL VENUE, NORMAL, menu 12, announcer MIKE ROME, variant of slot 670, logo CURRENT WWE LOGO → NONE on export | **No** — profile data + ring-kit build only | Spec only | **NO — spec only, not wired** |
| `sandlot.json` (86 KB) | SANDLOT "BACKYARD WARFARE" #b8862f, Backyard, FourSided 16 ft (mat 4.767 m, posts ±2.354 m) | 16 ft | None — fresh Bannon custom, SMALL VENUE / NORMAL template, no part hashes claimed | **No** — Bannon-original backyard (fence, truck, tables, trash can, 2×4, crowbar, chairs) from ring kit + in-hand weapon GLBs (table 0005, crowbar 4128, kendo 4112, chair 4328) | Spec only | **NO — spec only, not wired** |

Gaps: capacities are design placeholders (NetFed 2,500 / Proving 800 /
Sandlot 600 — no book capacity exists); all dressing props citing `Props/<id>`
are placement specs only (extraction VM-only); `.showprofile` 19-field
order/schema must be verified against the repo parser before export.

---

## 10. Missing arenas — 13 spec-only, Dynasty's Labyrinth first

Full spec: `bannon-dynasty-labyrinth-spec.md`. **No arena JSON exists for any
of these; no GLB, no renders, no lighting, no crowd, no stage.** Build order
is the owner's Q7 answer: Labyrinth first, then Warlord-Era arenas, then rest.

| # | Arena | Book | Status / what exists | Nearest template |
|---|---|---|---|---|
| 1 | **Dynasty's Labyrinth** — private Island → seven-layer walled Labyrinth → Tower roof | Bk 4 | Spec only. **4-vs-7 problem unresolved:** seven layers but only four Masterpiece gatekeepers named (Minotaur, Radiant Child, Starry Knight, Surrealist — painters NOT named; do NOT assign Starry Knight = Van Gogh etc.). No Dynasty accent/capacity/logo/weekly show name exists. Book 4 `.txt` grep still owed | Halloween Havoc 98/99 (819/820) + `stickup.json` |
| 2 | The Masterpiece — painter-gatekeeper Labyrinth rings | Bk 4 | Spec only, part of the Labyrinth | `canon_the_pit.json` |
| 3 | Tower Roof — War Games (50-person Tournament Turmoil, two rings, one cage) | Bk 4 | Spec only. Gaps: team split (25v25 NOT stated), entry interval/order, win condition, roofed vs roofless cage, Tower identity vs Tower of Babel. Scale warning: 50 exceeds every commercial reference; prove 30 live before promising 50; live play today is 1v1 only | Elimination Chamber 2026 (183) + `octagon.json` |
| 4 | Iron Directorate / The Citadel | Bk 5 Warlord Era | No JSON | RAW 93 (822) / WCW Saturday Night + `legacy.json` |
| 5 | The Gallery (Jean/Pablo, gothic glamour-horror) | Bk 5 Warlord Era | No JSON | Halloween Havoc 99 (820) + `stickup.json` |
| 6 | The Noise (Jager, anti-magic punk resistance) | Bk 5 Warlord Era | No JSON | NWA ON TBS (813) + `sandlot.json` |
| 7 | The Temple (Warlord-Era Temple as its own venue) | Bk 5–6 | No JSON as its own venue | Collision in Korea 95 (824) + `lucha.json` |
| 8 | The Administration (President Ronald Slump + Kennedy family) | Bk 5 | No JSON | GM METLIFE template + `awe.json` |
| 9 | Straight Shooters / Sanctuary / Rebels | Bk 5b | No JSON | RAW 2026 + `nwc.json` |
| 10 | Heaven / Invasion squad + The Mainland / Writers Room | Bk 6 | No JSON | WM42 (990–993) + `hollywood.json` |
| 11 | **Level 99 Arena** — floating magnetic platform, AR cloud city, miles above the Pit | Bk 5 | No JSON as its own arena. Owner: its own arena AND a place in Island mode AND inside the SHINOBI Island preset — all of that. Show: SATURDAY NIGHT LEVEL 99 (SHINOBI) | WM42 night (993) + NXT template + `shinobi.json` |
| 12 | Dynasty Authority (corrupt police faction, Island) | Bk 4 | No JSON, no leader/size/uniform named — faction dressing, not a separate arena unless the Book 4 grep names one | — (with Labyrinth) |
| 13 | Book 7 — everything | Bk 7 | Unknown — locate the 259-line file, write canon summary first | — |

Image specs exist for all of these (§5 of `bannon-missing-arenas.md`, 20 images
per arena at measured canvases) — **no images were generated in that lane.**
Hidden props to dress them (819→821 `Props/` dirs, listing only, meshes NOT
extracted; VM-only `mcd2glb`): WarGames cage 2080, steel cage 2064, HIAC
2065/2066/2067, Chamber 2511, announce tables 0006/0007, stairs 0032/0033/0034,
plus per-arena lists in `bannon-missing-arenas.md` §4b.

---

## 11. What is NOT in this audit / not claimed

- **No real 2K26 arena shell/stage/tron GLB is in hand** beyond the 17 ring-kit
  files — 2K26 arena geometry beyond the ring kit is 0 files.
- **No `.mcd` light rig / pyro geometry converted** — `shinobiRig` stand-ins
  only; real rigs (9271/9289/9250/9282/9251, pyro 9108) are VM-only.
- **No crowd anywhere except Shinobi** — the fans plan
  (`bannon-fans-implementation-plan.md`, all 5 steps owner-approved) is not
  executed here; real 2K26 crowd geometry cannot be executed literally today
  (2K26 CAKs need 8–25 GB each to extract, VM disk-blocked; 2K19 PACs have
  only crowd-seat textures, no crowd people).
- **Nothing in this audit is wired into the playable build.** Live state
  remains ring kit (PR #351) + chop clip 4662 (PR #353) only. All arena GLBs,
  specs, and bricks above are workspace-verified work awaiting a git-checkout
  landing lane (CHECKPOINT first, branch → PR, both deploy lists or phone/APK
  404s), then a fresh `phone_play` census (last attempt failed on relay-proxy
  timeout; needs owner go-ahead to retry).
- **Counts this audit verified by parsing (not copied from records):**
  2K19 textured GLBs 688,861 tris total; 2K26 kit 17 files; Face Club arena
  7,719 tris / ring 1,224 tris in every build; TNA 1,482 / LUCHA 1,490 tris;
  six-sided 1,224 tris; eight-sided ring 1,620 / cage 1,140 tris;
  BANNON ring 11,610 tris. Where a parsed count differs from a lane record
  (rope 4,145 vs 4,064; arena chair 632 vs 352; LED corner post 3,876 vs 3,852),
  the parsed local-file count is the one in the tables above and the record's
  figure is noted beside it.

## 12. Show-worthy verdicts (one line each)

- **SHOW-WORTHY NOW (as renders / ring kit):** Shinobi Island arena + ring
  (lit, crowded, textured); LUCHA TNA six-sided ring (real geometry, wired spec
  ready); LUCHA/OCTAGON procedural rebrand rings (PASS by eye); 2K26 ring kit
  (live, minus mattress); 2K19 RAW/SD/WM-truss arenas (PASS, as renders).
- **SHOW-WORTHY WITH DEFECTS (fix first):** 2K19 WM bowl / WM31 stage / NXT
  stage / floor / LED apron (texture/UV defects listed in §1); BANNON ring
  (pale-gold ropes/pads, solid-orange skirt); BANNON RAW stage/floor (fragmented
  wordmarks); eight-sided cage (fence height 2.40 m vs spec 1.753 m).
- **NOT SHOW-WORTHY YET:** all 37+5 `.arenaprofile`s (data only); all 3 Gap-5
  specs (spec only); all 13 missing arenas (spec only); all 8 `.cak` packs
  (unextracted); Face Club stale 2-texture build (superseded); AAA/IMPACT
  six-sided variants (non-Bannon branding); 2K26 mattress (untextured).
- **Single biggest gap:** only Shinobi has lighting + crowd. Every other arena
  that is textured is still unlit and crowdless, and none of them is in the
  playable build.
