# Bannon branding — surface measurements

**Date:** 2026-11-22 · **Task:** measure every surface that takes an image in Bannon / WWE 2K26, at base default and every variation, so branding images are made to the right size.
**Owner direction (2026-11-22):** measure the actual places — aprons for apron logos, Tron banners, Trons, all screens — measure everything at base default and anything that varies, so we know what size to make for everything, anything that gets an image on it, and understand all the 2K26 standard measurements and the things to add to all the standard measurements.

**Method:** every number below is read from a repo file, not invented. Sources are cited per row. Where two repo sources disagree, both are shown and §3 gives the ruling. Where no file states a dimension, it says so and §6 gives the exact step to measure it.

## Sources read (2026-11-22)

| Source | What it contributed |
|---|---|
| `docs/2K26-SCALE.md` (2026-11-20) | 2K26 GLB units are metres (MCD cm × 0.01); ring mat, apron, posts, ropes, barricade, chairs |
| `tools/scale/measurements_arena.json` | AABBs (m) of all 39 measured 2K26 arena GLBs |
| `src/data/arena_parts_2k.ts` | `CANVAS_SIZES` (12 surfaces, 2K23 community list), `RING_SIZES`, `RING_SIDES`, `RINGSIDE_LAYOUTS` |
| `src/data/arena_reskin.ts` | `LogoSwap` slots mat/apron/tron/barricade/stage; reskin target list |
| `assets/images/bannon_show_images.json` v1.0.0 | Logo registry: 73 slots, surfaces + px sizes |
| `unreal/Source/BannonEngine/Public/Arena/BannonArenaDefinition.h` (419 lines) | `FBannonArenaSpec` defaults: tron, mini-trons, stage, ramp, ring, barricade, ribbon, announce table |
| `docs/arenas/ARENA_CREATOR_DESIGN.md` §2 | Real-world dimensions (cm) with public sources |
| `docs/arenas/ARENA_SUITE_UI_FLOW.md` | Announce-table cover image 1024×256; cover/base separate |
| `tools/ring/BANNON_RING_2K.html` | Ring constants: MAT_TOP 1.067, RING_HALF_2K 2.943, ROPE_Y, BAR_X/Z |
| `~/workspace/bannon-branding/INDEX.md` + 97 PNGs | The 20-surface pack structure; actual pixel sizes measured with PIL |
| `~/workspace/bannon-branded-rings-rebrand.md` | Brand/surface mapping, registry gaps, 2K19 apron note (2 per file, 1024×256) |
| `~/workspace/bannon-creator-freedom.md` | Canvas list, announce-table count 1–3 (Bannon) vs 1–2 (2K), steps/announce-side frame |

---

## §1 — The measurement table: every surface that takes an image

Real-world sizes are metres unless noted. "Canvas" is the 2K image canvas in px (what the game accepts). "Aspect" is W:H of the canvas. "Varies" is what changes the size.

### Ring

| Surface | Real-world size (base default) | Canvas (px) | Aspect | Source | What varies |
|---|---|---|---|---|---|
| Mat — full | **5.959 × 5.959 m**, top 1.067 m above floor, thickness 0.202 m | 1024×1024 | 1:1 | GLB `ring_mat` AABB; `2K26-SCALE.md`; CANVAS mat (Bannon — no 2K source states a mat size) | Ring size: 20 ft → 5.96 m square; 18 ft → 5.49 m inside ropes; 16 ft → 4.88 m. Hex rings scale ×1.20 (DJV) / ×1.75 (TNA) to contain Bannon's 7×5 m rect. Mat top stays 1.067 m in 2K; Bannon today 0.85 m deck |
| Mat — centre logo area | **No sub-zone exists** — UVs span the full texture (0.0013–0.9986 × 0.0014–0.9988), texture is 2048×2048 with no baked logo; the whole 5.959×5.959 m mat IS the canvas, logo prints wherever the mat image puts it (see §6 #2) | 1024×1024 (same canvas) | 1:1 | `2k26_ring_mat.glb` UV dump + embedded texture analysis, 2026-11-22 | Logo is the registry 512×512 logo composited onto the mat canvas; no separate centre-zone dimension |
| Apron — front / side / back (each side) | **5.774 × 1.092 m** (bf01) / **5.862 × 1.092 m** (bf03), one per side, 4 sides | 1024×256 | 4:1 | GLB `apron01` AABB; CANVAS apron | Per-side aprons in 2K (labelled Camera/Crowd, Stage/Announce); LED apron separate. 2K19 stores aprons **two per file (perpendicular sides)**, canvas 1024×256 — Bannon's 3 apron images (front/side/back) map onto 2 files, 4th side repeats. Ring size scales apron length with the ring |
| LED apron | **0.144 × 1.056 × 5.560 m** per side, ×4 sides at (0,0,±2.97)/(±2.97,0,0) | 1024×256 | 4:1 | GLB `led_apron` AABB; CANVAS ledApron; `BANNON_RING_2K.html` | Per-post LED since 2K25 1.07; LED mode (movie / always custom / entrance custom / off). Visible face 5.56×1.056 m = 5.27:1 — canvas 4:1 does not match the physical face (see §3) |
| Turnbuckle pads | Pad **0.427 × 0.090 × 0.427 m**; cover **0.249 × 0.231 × 0.253 m**; 12 pads | 512×512 (Bannon-defined, no 2K canvas) | 1:1 | GLB `turnbuckle` + `turnbuckle_cover` AABBs; UE header: "12 pads, colour + image" | Pads by tier (bottom/mid/top) and by post; colour + image per pad |
| Ring posts / LED posts | Centres **±2.943 m** (5.886 m apart); section 0.246×0.246 m; post top **1.398 m** above mat (2.465 m above floor); LED post group 6.101×2.469×6.101 m (all 4) | — (colour/LED, no image canvas) | — | GLB `corner_post` + `led_corner_post` AABBs; `2K26-SCALE.md` | Per-post LED colour since 2K25 1.07 |
| Ropes / trim | Span **4.992 m** between turnbuckles; Ø **0.032 m**; heights above mat **0.46 / 0.91 / 1.37 m** († derived, not measured — rope GLB carries no placement) | — (colour only) | — | GLB `rope` AABB; `2K26-SCALE.md` † | Per side (Ringside/Cameras
...[truncated 15820 chars]ide / Announceside / Crowdside) × tier (bottom/mid/top); rope type is Bannon-only (TapedRope / SteelCable / etc. — 2K has no rope type); rope thickness 2.5–3.8 cm real-world |
| Ring skirt | No separate skirt mesh in the 39 measured GLBs — the apron (1.092 m tall) *is* the skirt face | 1024×256 (same as apron) | 4:1 | GLB list has no skirt piece; apron AABB | Same as apron |

### Ringside

| Surface | Real-world size (base default) | Canvas (px) | Aspect | Source | What varies |
|---|---|---|---|---|---|
| Announce table — front (cover) | **2.40 × 0.75 × 0.76 m** (240×75×76 cm) — Bannon UE slot default, see note below. Count 1–2 in 2K, 1–3 in Bannon; cover and base set separately; 2K26 adds new table styles + a built-in library of past-event announce-table tops. **2K26 files:** `Props/0006_Announcer_Table/0006_Announcer_Table.mcd` (534,088 B) + `Props/0007_Announcer_Table_Cover/0007_Announcer_Table_Cover.mcd` (112,928 B), both in **bakedfile01** (`tools/2k26-everything-sweep/extracts/extract_props.txt`, 4,992 files). Variants in the same CAK: `4400_Announcer_Table_19` (.mcd 533,788 B), `4407_AT_22` (.mcd 626,776 B) + `4408_AT_Cover_22` (.mcd 31,448 B) + `4409_AT_Monitor_22` (.mcd 81,684 B). The cover is a **separate mesh** from the table — the logo face is the cover, not the table body | 1024×256 | 4:1 | `BannonArenaBuilder.cpp` BuildRingside (SizeCm `FVector(240, 75, 76)`, see §6 #1 for what is/isn't measured); `CANVAS_SIZES` announceTable; `ARENA_SUITE_UI_FLOW.md`; UE header `AnnounceTableCount = 1`, `AnnounceTable` + `AnnounceTableCover` parts (SizeCm default 0 = use slot default — the slot default IS the 240×75×76 above; no arena JSON overrides it) | Count, free placement (Bannon), cover image vs base colour-only, table style (0006/0007 current, 4400 '19, 4407–4409 '22 set). Sits ringside on the announce side (−Y in UE frame, Y−275.3 corner is the announce corner, next to the right-hand staircase). **Placement (20 ft ring, defaults):** centre Y = −(DeckHalf 335.3 + 244×0.55) = **−469.5 cm** (−4.695 m); table 1 centre X = −120 cm, table 2 centre X = +140 cm (260 cm spacing, 20 cm gap between tables); top Z = 76 cm, base Z = 0. Front (long) face 240×76 cm = 3.16:1 physical vs 4:1 canvas (see §3 C3-style stretch note, §6 #1). **True 2K26 mesh dimensions still pending** — the .mcd has not been extracted/converted yet; §6 #1 gives the exact VM step. Do not quote the 240×75×76 as a 2K26 mesh measurement until that step runs |
| Announce table — side (cover) | Same table: side face **75 × 76 cm** (≈1:1 physical), same canvas as front (2K has one announce-table canvas, front and side share it) | 1024×256 | 4:1 | Same as front | Same as front; the 4:1 art on a ~1:1 side face will read very differently per face — compose the side art knowing it is squeezed, or use a per-face crop. The cover .mcd (0007) measurement in §6 #1 will settle which faces the cover actually wraps |
| Barricade | Full installed ring **12.438 × 1.101 × 17.361 m**; per-segment **1.50 m** long, height **1.07 m** (UE) / 1.101 m (GLB); distance from ring **2.44 m** (UE, rule ≥ 1.83 m / 6 ft); first row ≥ 1.22 m (4 ft) behind it | 1024×768 (Bannon-defined, no 2K canvas listed) | 4:3 | GLB `barricade_modern_led` AABB; UE header `BarricadeSegmentCm 150`, `BarricadeHeightCm 107`, `BarricadeDistanceFromRingCm 244`; design doc §2 (Missouri rule) | Style: Broadcast / Guardrail / LED / Cage / Rope / None; LED barricades (2K26); climbable since 2K25; images + colour per 2K. Trap: `barricade_full_a` (38 tris) / `full_b` (40 tris) are a flat strip, NOT a full barricade |
| Fence (crowd-side, behind barricade) | **23.496 × 1.136 × 10.965 m** (installed set) | — (no image canvas in repo) | — | GLB `fence` AABB | Style/colour only in the files read |
| Floor — ringside mat | Mattress **12.10 × 0.057 × 16.78 m**; full arena floor **70.4 × 0.404 × 115.44 m** | 1024×1024 | 1:1 | GLB `floor_mattress` + `floor` AABBs; registry floor 1024×1024 ("2K26 Commonness Floor surface") | Floor mat colour/image/pattern per 2K; arena template (arena vs stadium vs hall) |
| Steel steps | Two staircases, 3 treads each, stage side, both corners (owner-confirmed default). 2K26 PropsSets: (+304.4, 0, ±304.4) cm → Bannon (+3.044, 0, ±3.044) m, yaw 45°/135°, tall end toward ring centre | — (no image) | — | `bannon-steps-placement.md`; UE builder (stage side −X, both corners) | Freely moveable in creator; count 0–2; per-staircase part in Bannon (split from one shared part) |

### Stage / screens

| Surface | Real-world size (base default) | Canvas (px) | Aspect | Source | What varies |
|---|---|---|---|---|---|
| Titantron / tron (main screen) | **Four conflicting sizes — see §3.** GLB mesh **19.544 × 5.954 × 2.152 m** at z −32.97; UE default **16.76 × 7.62 m** (55×25 ft), bottom 4.00 m above stage deck; registry note **8.4 × 4.2 m** (unattributed) | 1024×512 | 2:1 | GLB `titantron` AABB; UE header `ScreenSizeCm (1676, 762)`, `BottomHeightCm 400`; registry note; CANVAS titantron | Per arena template (RAW/SD/WM/NXT/ERAS/WM42/JCW/GM); LED display mode (movie / always custom / entrance custom / off); Move Part (screen placeable anywhere incl. above ring/seats) |
| Mini-trons | **6.00 × 3.40 m** each, ×2, lateral offset 9.00 m from stage centreline, bottom 2.50 m above deck | 1024×512 | 2:1 | UE header `FBannonMiniTronSlot`; CANVAS minitron | Count, placement (Move Part) |
| Centre-hung tron (4-face, above ring) | **6.40 × 3.60 m** per face, 15.00 m above floor | 1024×512 per face | 2:1 | UE header `CenterHungFaceCm (640, 360)`, `CenterHungHeightCm 1500` | Bannon web-build feature; on/off per arena |
| Stage deck + ramp | Deck **12.19 × 1.22 × 6.10 m** (40×20 ft live-event set); distance ring centre → stage front **24.00 m**; ramp **3.66 m** wide, 1.22 m high at stage, 0.30 m at ring, 1.80 m gap to apron; stadium stage deck 36.58 × 2.44 m (WM26, disputed — posters disagree whether that means stage or ramp top) | 1024×512 (stagePanel / wall canvas) | 2:1 | UE header `DeckSizeCm (1219, 122, 610)`, `DistanceFromRingCm 2400`, ramp slot; design doc §2 (WWE.com 2012 live-event set; WM26 forum) | Stage template, construction (header → walls, stage panels, titantron, mini-trons), Move Part; venue shell (arena/stadium/hall) |
| Stage header | **18.90 × 37.75 × 3.30 m** (whole installed header structure AABB) | 1024×256 | 4:1 | GLB `header` AABB; CANVAS header | Per template |
| Stage walls | **4.636 × 39.624 × 3.347 m** each side (L/R) | 1024×512 | 2:1 | GLB `wall_l` / `wall_r` AABBs; CANVAS wall | Per template; wall art is a registry surface (1024×1024, see §3) — canvas conflict, wall has two sizes in the repo |
| Curtain / entrance portal | **33.10 × 44.80 × 7.19 m** (installed set AABB) | 1024×512 (stagePanel) | 2:1 | GLB `curtain` AABB | Per template |

### Arena-wide / signage

| Surface | Real-world size (base default) | Canvas (px) | Aspect | Source | What varies |
|---|---|---|---|---|---|
| LED boards / ribbon boards | Ribbon height **0.90 m**; ribbon runs the bowl | 1024×128 | 8:1 | UE header `RibbonHeightCm 90`, "Ribbon — 1024x128 canvas"; CANVAS ribbon | Ribbon boards take entrance video in Create-an-Entrance |
| Electronic billboard | — (no GLB AABB isolated; part of the arena ad set below) | 1024×128 | 8:1 | CANVAS billboard | Per arena |
| Arena banners (hanging) | Installed double-banner ring **79.07 × 5.09 × 117.10 m** (whole set, not one banner); single-banner ring 79.07 × 1.32 × 117.10 m; arena ad boards 79.63 × 1.44 × 107.43 m | 1024×512 (Bannon-defined, no 2K canvas) | 2:1 | GLB `fleet_center_double_banner`, `fleet_center_single_banner`, `fleetcenter_ads` AABBs | Per arena/event; past-event banner library in 2K26 |
| Light-rig banners | Ceiling banner/lighting unit **8.412 × 5.757 × 8.412 m**; full ceiling lighting rig 20.69 × 28.12 × 21.06 m | 1024×768 (Bannon-defined) | 4:3 | GLB `modern_banner_ceiling_lighting` + `modern_ceiling_lighting` AABBs | Per arena; lighting truss on/off |
| Crowd signs (hand-held) | **Not dimensioned in any file.** Do NOT use the `wmmr26_sign_01` GLB for this — it is **7.23 × 60.64 × 0.31 m**, a venue sign tower, not a hand sign | 1024×1280 (Bannon-defined) | 4:5 | GLB `wmmr26_sign_01` AABB (what it is NOT); no hand-sign size in repo | Fan signs are props, not a 2K canvas surface |
| Promo posters | **Not dimensioned in any file** (no poster surface in 2K canvases or the registry) | 1024×1536 (Bannon-defined) | 2:3 | — | Bannon-only surface; standard poster ratio |
| Stadium ad | — | 512×512 | 1:1 | CANVAS stadiumAd | Per arena |

### Ring-size scaling (applies to every ring surface above)

| Ring | Inside ropes | Mat height | Rope heights above mat | Source |
|---|---|---|---|---|
| 20 ft (WWE standard) | 609.6 cm | 101.6 cm (40 in) | 50.8 / 96.5 / 142.2 cm | `RING_SIZES`, design doc §2, UE header |
| 18 ft (WCW/ECW/ROH/Impact) | 548.6 cm | 91.4 cm (36 in) | 40.8 / 81.4 / 122.0 cm | Same |
| 16 ft (WWE tent-tour / backyard) | 487.7 cm | 76.2 cm (30 in) | 40.8 / 81.4 / 122.0 cm | Same |
| Octagon cage (UFC-style) | 914.4 cm across (30 ft) | 91.4 cm | — (no ropes) | Fence 175.3 cm canvas-to-top |
| Six-sided (DJV / TNA) | Hex scaled ×1.20 (DJV) / ×1.75 (TNA) to contain Bannon's 7×5 m gameplay rect | — | — | `bannon-creator-freedom.md` |
| 2K26 measured (20 ft class) | Mat 5.959 m square; posts ±2.943 m; mat top 1.067 m | 1.067 m | 0.46 / 0.91 / 1.37 m († derived) | `2K26-SCALE.md` |

---
## §2 — 2K26 standard measurements table + what Bannon adds

### 2K26 standard (from the files)

**Image canvases** (`CANVAS_SIZES`, `src/data/arena_parts_2k.ts` — 2K23 community list, r/WWEGames):

| Surface | Canvas | Aspect |
|---|---|---|
| Titantron, mini-tron, wall, stage panel | 1024×512 | 2:1 |
| Header, apron, LED apron, announce table | 1024×256 | 4:1 |
| Ribbon board, electronic billboard | 1024×128 | 8:1 |
| Stadium ad | 512×512 | 1:1 |
| Ring mat | 1024×1024 — **Bannon's own, no 2K source states a mat size** | 1:1 |

**Creation limits (2K26):** 200 CAS slots; 2,000 image slots (5-digit IDs in family blocks); 128 prop points (placeable anywhere except ramp/ring/most of ringside); 20 stage parts is Bannon's web cap, not 2K's; 12 menu images; ring 14–20 ft validated range (UE `Validate()`); barricade ≥ 6 ft from ring, ≥ 4 ft from first row, ≥ 42 in high; props ≤ 128.

**2K26 arena deltas (official Ringside Report):** LED barricades, new announcer-table styles, more ring-mat/apron/table options, past-event apron library + announce-table-top library. 1.07 patch: scale limiter on images reduced so arena images may reach larger sizes — the 2K23 canvas list may be stale for 2K26; re-verify against a live 2K26 install when possible.

**Registry** (`assets/images/bannon_show_images.json` v1.0.0, 73 slots): logo 512×512 PNG transparent + SVG source (17 brands); apron 1024×128 PNG (17); titantron 1024×512 PNG/JPG (17); floor 1024×1024 (6 brands: BUC, BANNON, AWE, SHINOBI, STICKUP, LUCHA); wall 1024×1024 (same 6); tattoo 512×512 (6); clothing 512×512 (4). Model: "2K26 Create-An-Image (2,000 slots; 5-digit IDs in family blocks)". Slot blocks: 200xx logo, 201xx apron, 202xx titantron, 203xx floor, 204xx wall.

### What Bannon adds on top (creator freedom, not 2K)

- **Free placement:** move/place/scale/customize ANYTHING — ring 14–20 ft slider, any part anywhere, steps re-anchored from the new deck edge unless hand-moved, cameras reframed, hex scales recomputed.
- **Ring shapes 2K does not offer as a picker:** four-sided, six-sided (DJV/TNA), eight-sided, UFC-style octagon cage, WarGames two-ring/one-cage, VOID DOJO no-ropes/no-posts, The Pit steel-cable ropes.
- **Extra surfaces 2K has no canvas for:** turnbuckle pads (512×512), barricade panels (1024×768), arena banners (1024×512), light-rig banners (1024×768), promo posters (1024×1536), crowd signs (1024×1280), wordmark lockup (2048×512) — all Bannon-defined in §4.
- **Announce tables 1–3** (2K: 1–2), cover logo + base colour, free placement.
- **Reskin pipeline:** `LogoSwap` slots mat/apron/tron/barricade/stage; 17 canon brands with logo/apron/titantron art; no WWE/AAA/IMPACT branding ships.
- **Scale:** 2K26 GLB units are metres, Bannon units are metres — conversion is 1:1; only per-character billed/crown scale applies (fighters), not arenas.

---

## §3 — Conflicts in the repo (do not collapse these)

### C1. Apron canvas: 1024×256 vs 1024×128 — RULED: 1024×256
- **For 1024×256 (three sources):** `CANVAS_SIZES` apron 1024×256; `ARENA_CREATOR_DESIGN.md` §2 "header, apron/LED apron and announce table 1024x256"; `bannon-branded-rings-rebrand.md` §4.2 "apron textures, two per file (perpendicular sides), canvas 1024×256" (2K19 side).
- **For 1024×128 (one source):** registry `bannon_show_images.json` apron 1024×128, with the note "matches the game apron canvas slot (1024x128)" — unattributed, no citation.
- **Ruling:** spec is **1024×256 (4:1)**. The 17 registry apron PNGs at 1024×128 are undersized in height — re-make at 1024×256 (or correct the registry note with a cited source). The rebrand file itself already records both numbers side by side ("1024×256 / registry 1024×128").
- **Caveat:** the 1.07 patch reduced the image scale limiter, so 2K26 may accept larger apron art than the 2K23 list states. 1024×256 is the floor, not necessarily the ceiling.

### C2. Titantron real-world size: four numbers — RULED: canvas is fixed, display size is per-arena
| Size | Aspect | Source | Standing |
|---|---|---|---|
| 19.544 × 5.954 m | 3.28:1 | GLB `titantron` AABB (measured 2K26 mesh) | The actual 2K26 mesh. Use for 2K26 RAW-style arenas |
| 16.76 × 7.62 m (55×25 ft) | 2.2:1 | UE header default; design doc §2 "Raw titantron 55 x 25ft (fan model listing, cults3d); weak source" | Bannon spec default. Note the source is flagged WEAK in the design doc itself |
| 8.4 × 4.2 m | 2:1 | Registry note ("matches the 8.4x4.2 m in-game tron") | **Unattributed.** No file says where 8.4×4.2 comes from. Do not use as a measurement until sourced; likely a half-scale or web-build tron |
| 1676 × 762 cm | 2.2:1 | Design doc "Stadium tron 1676 x 762" | Same as the UE default (16.76×7.62 m) |
- **Ruling:** generate ALL tron art at **1024×512 (2:1)** — the canvas is unambiguous in every source. Never bake a real-world size into the art; the display size is a per-arena placement (GLB mesh for 2K26 arenas, UE default for Bannon spec). The registry's 8.4×4.2 m note needs a source or removal.

### C3. Apron / LED apron physical aspect vs canvas aspect — NOTED, not fixable in art
- Apron face is 5.77–5.86 × 1.09 m = **5.3:1**; canvas is 4:1. LED apron face is 5.56 × 1.056 m = **5.27:1**; canvas is 4:1. The game stretches the 4:1 canvas onto a 5.3:1 face. Art must be composed with that stretch in mind (keep logos/text away from the horizontal extremes, or pre-squeeze). Same applies to the titantron: canvas 2:1 vs GLB face 3.28:1 vs UE face 2.2:1 — the stretch factor depends on which arena displays it.

### C4. Wall canvas: 1024×512 vs 1024×1024 — RULED: both exist, different slots
- `CANVAS_SIZES` wall = 1024×512 (stage wall image). Registry wall = 1024×1024 (6 brands). These are different surfaces sharing a name: the 2K stage-wall canvas (1024×512) vs Bannon's registry wall art (1024×1024, "wall" slot 204xx). Keep them separate; do not resize one to match the other.

### C5. Floor/wall flagship count: 3 vs 6 — RULED: 6, rebrand file is stale
- `bannon-branded-rings-rebrand.md` says floor/wall art exists for "the three v1 flagships (BUC, STICKUP, SHINOBI)". The registry actually has floor + wall for **6 brands**: BUC, BANNON, AWE, SHINOBI, STICKUP, LUCHA. The other 11 brands have logo/apron/titantron only. Rebrand file needs the correction, not the registry.

### C6. Mat canvas: Bannon-only
- No 2K source states a mat size. `CANVAS_SIZES` mat 1024×1024 is explicitly Bannon's own ("no 2K source states a mat size"). Treat as Bannon spec, not a 2K measurement.

---

## §4 — Spec sheet: one row per branding image type (01–20)

Target px is what the file must be (re-)made or resized to. "OK-aspect" in §5 means the file already has this aspect and only needs a downscale.

| # | Surface | Target px | Aspect | Real-world size it maps to | Authority |
|---|---|---|---|---|---|
| 01 | logo-primary | **512×512** PNG transparent (+ SVG source) | 1:1 | Source asset; applied at mat centre, tron, apron | Registry logo slot |
| 02 | wordmark-lockup | **2048×512** | 4:1 | Horizontal lockup strip (apron family) | Bannon-defined — no 2K/registry slot |
| 03 | mat-centre | **1024×1024** | 1:1 | Full mat 5.959×5.959 m → 172 px/m; centre logo zone not dimensioned (§6) | CANVAS mat (Bannon) |
| 04 | apron-front | **1024×256** | 4:1 | Apron face 5.77–5.86 × 1.09 m (5.3:1 — see C3) | CANVAS apron (ruling C1) |
| 05 | apron-side | **1024×256** | 4:1 | Same face, Stage/Announce side | CANVAS apron |
| 06 | apron-back | **1024×256** | 4:1 | Same face, Crowd side | CANVAS apron |
| 07 | turnbuckle-pads | **512×512** | 1:1 | Pad cover face 0.249×0.231 m (≈1.08:1), 12 pads | Bannon-defined |
| 08 | announce-table-front | **1024×256** | 4:1 | Table cover, front long face 2.40×0.76 m (3.16:1 — see §3 C3 stretch); slot default, 2K26 mesh measurement pending (§6 #1) | CANVAS announceTable |
| 09 | announce-table-side | **1024×256** | 4:1 | Same canvas shared front/side; side face 0.75×0.76 m (≈1:1) — same 4:1 art squeezed | CANVAS announceTable |
| 10 | floor | **1024×1024** | 1:1 | Ringside mattress 12.10×16.78 m; full floor 70.4×115.44 m | Registry floor slot |
| 11 | titantron | **1024×512** | 2:1 | Display size per arena (§3 C2); do not bake a size in | CANVAS titantron + registry |
| 12 | led-apron | **1024×256** | 4:1 | LED face 5.56×1.056 m (5.27:1 — see C3) | CANVAS ledApron |
| 13 | stage-ramp | **1024×512** | 2:1 | Stage deck face 12.19×6.10 m (2:1 — matches); ramp 3.66 m wide | Bannon-defined from stagePanel canvas |
| 14 | barricade | **1024×768** | 4:3 | Per-segment 1.50×1.07 m (1.4:1); repeating panel | Bannon-defined — no 2K canvas |
| 15 | banner-arena | **1024×512** | 2:1 | Hanging banner face; installed ring 79.07 m around / 5.09 m tall (whole set) | Bannon-defined |
| 16 | banner-light-rig | **1024×768** | 4:3 | Ceiling banner unit 8.41×5.76 m (1.46:1) | Bannon-defined |
| 17 | poster-promo-1 | **1024×1536** | 2:3 | Standard poster ratio; no in-file size | Bannon-defined |
| 18 | poster-promo-2 | **1024×1536** | 2:3 | Same | Bannon-defined |
| 19 | crowd-sign-1 | **1024×1280** | 4:5 | Hand-held sign board ratio; NOT the 60.6 m `wmmr26_sign_01` venue sign | Bannon-defined |
| 20 | crowd-sign-2 | **1024×1280** | 4:5 | Same | Bannon-defined |

**Generation rule going forward:** the generator must be told the exact target px + aspect per surface before each image. The 97 already made were generated with no size enforcement, which is why 71 of 97 are the wrong aspect (§5).

---
## §5 — Verdict on the 97 already-generated images (measured with PIL, 2026-11-22)

Actual pixel sizes on disk: **(2736, 912): 39 · (1920, 1280): 28 · (1600, 1600): 27 · (2240, 1120): 2 · (1280, 1920): 1.** Total 97. The pipeline did not enforce size — aspect varies per brand for the same surface.

**Headline: 26 of 97 have the right aspect (downscale only, no re-generation). 71 of 97 are the wrong aspect and must be re-made at the §4 target.**

### Per-surface verdict

| Surface | Target | On disk | Verdict |
|---|---|---|---|
| 01 logo-primary (16 files) | 512×512 (1:1) | 1600×1600 ×15 → **OK aspect, downscale to 512×512** · 1920×1280 ×1 → **WRONG** | 15 keep (resize), 1 re-make: **RISING** `media-generation-01-logo-primary-0-ce6a8806-71a6-4ce2-b8dc-724dc710df7b.png` (1920×1280, 3:2) |
| 02 wordmark-lockup (16) | 2048×512 (4:1) | 2736×912 (3:1) ×4 · 1920×1280 (3:2) ×10 · 1600×1600 (1:1) ×1 · 2240×1120 (2:1) ×1 → **ALL WRONG** | All 16 re-make at 4:1. No wordmark on disk has the right aspect |
| 03 mat-centre (16) | 1024×1024 (1:1) | 1600×1600 ×11 → **OK aspect, downscale to 1024×1024** · 1920×1280 ×5 → **WRONG** | 11 keep (resize), 5 re-make: **BUC** `…03-mat-centre-0-0346bfa5…`, **MAPLE** `…03-mat-centre-0-5480357d…`, **NETFED** `…03-mat-centre-0-687e837b…`, **SANDLOT** `…03-mat-centre-0-b6d47b6e…`, **SHINOBI** `…03-mat-centre-0-a14f73d0…` (all 1920×1280, 3:2) |
| 04 apron-front (16) | 1024×256 (4:1) | 2736×912 (3:1) ×13 · 1920×1280 (3:2) ×3 → **ALL WRONG** | All 16 re-make at 4:1. A 3:1 source cannot be cropped to 4:1 without losing top/bottom — re-generate |
| 05 apron-side (9) | 1024×256 (4:1) | 2736×912 (3:1) ×7 · 1920×1280 (3:2) ×1 · **1280×1920 (2:3 portrait) ×1** → **ALL WRONG** | All 9 re-make. Worst file in the set: **STICKUP** `media-generation-05-apron-side-0-ed67e63e…` is portrait (1280×1920) for a 4:1 landscape surface |
| 06 apron-back (8) | 1024×256 (4:1) | 2736×912 (3:1) ×6 · 1920×1280 (3:2) ×2 → **ALL WRONG** | All 8 re-make at 4:1 |
| 07 turnbuckle-pads (8) | 512×512 (1:1) | 1920×1280 (3:2) ×5 · 2736×912 (3:1) ×2 · 2240×1120 (2:1) ×1 → **ALL WRONG** | All 8 re-make at 1:1 |
| 08 announce-table-front (8) | 1024×256 (4:1) | 2736×912 (3:1) ×7 · 1920×1280 (3:2) ×1 → **ALL WRONG** | All 8 re-make at 4:1 |

### Totals
- **Keep, resize only (downscale, no re-generation): 26** — 15 logos (1600² → 512²) + 11 mat-centres (1600² → 1024²).
- **Re-make at the §4 target aspect: 71** — all wordmarks (16), all apron-fronts (16), all apron-sides (9), all apron-backs (8), all turnbuckle-pads (8), all announce-table-fronts (8), plus RISING logo (1) and 5 mat-centres (BUC, MAPLE, NETFED, SANDLOT, SHINOBI).
- **Already at target px: 0.** Nothing on disk is exactly 512×512 or 1024×256 etc. — the 26 keepers still need a resize pass (mechanical downscale, not re-generation).
- **Not yet generated at all (243):** surfaces 09–20 for all brands except the 4-image brands (also missing 05–08) and STICKUP 01–04 + 06–08. Generate those at the §4 target from the start — do not repeat the unenforced-size mistake.

### Registry art (separate from the 97 — in the repo, not in `bannon-branding/`)
- 17 registry apron PNGs at **1024×128** are the wrong height against the ruled 1024×256 canvas (conflict C1) — re-make at 1024×256 or correct the registry with a cited source.
- Registry logo (512×512), titantron (1024×512), floor/wall (1024×1024) already match §4 — no change.

---

## §6 — Not in the files: dimensions still unknown + the exact step to get each

| # | Unknown | Why it is unknown | Measurement step (do this, in order) |
|---|---|---|---|
| 1 | **Announce table real-world W×H×D — RESOLVED, two layers (2026-11-22)** | **Layer A — the size already in the repo, found in the 2K26-file lane:** Bannon's UE builder (`unreal/Source/BannonEngine/Private/Arena/BannonArenaBuilder.cpp`, `BuildRingside`) builds the table as a 100-cm unit Cube scaled to `SizeCm FVector(240, 75, 76)` — **240 cm long × 75 cm deep × 76 cm high**, centre `FVector(-120 + i*260, -(DeckHalf + BarricadeDistance*0.55), 38)`. `AddPiece` treats SizeCm as literal cm (`Size / 100.f` scale on the unit cube; a part's own SizeCm overrides it, and `FBannonArenaPart.SizeCm = 0` means "use the slot default" — every arena JSON leaves it 0, so 240×75×76 is the live default everywhere). With the 20 ft ring defaults (`InsideRopesCm 609.6`, `ApronWidthCm 30.5` → DeckHalf 335.3 cm; `BarricadeDistanceFromRingCm 244`): centre Y = −469.5 cm, table 1 X = −120 cm, table 2 X = +140 cm, top Z = 76 cm. **This is a Bannon-authored slot default, NOT a measurement of the 2K26 mesh** — no citation in the builder code, and the earlier "no file states a size" verdict missed it because it lives in the builder, not in a data file. **Layer B — the 2K26 files DO have the table (owner was right):** bakedfile01, `Props/0006_Announcer_Table/0006_Announcer_Table.mcd` (534,088 B) + `Props/0007_Announcer_Table_Cover/0007_Announcer_Table_Cover.mcd` (112,928 B), listed in `tools/2k26-everything-sweep/extracts/extract_props.txt` (4,992 files, `[01]` = bakedfile01). Variants in the same CAK: `4400_Announcer_Table_19`, `4407_AT_22` + `4408_AT_Cover_22` + `4409_AT_Monitor_22` (the '22 set is table + cover + monitor). Textures on the base table: `ji_desk_*` (desk face), `ji_bl_*`, `ji_meta_*`, `ji_obj_*`; on the cover: `ji_top_*` (top face) + `ji_mon_*` (monitor). **What is still NOT measured:** the .mcd meshes themselves — they are still inside bakedfile01, not extracted to the repo (code search: `0006_Announcer_Table` hits only the extract list; the 39 measured 2K26 GLBs in `tools/scale/measurements_arena.json` contain no table; no table/desk/announce node in any of the 25 GLBs in hand; `.arenaprofile` files carry zero size fields — their "announcer" field is the ring-announcer's name, e.g. ALICIA TAYLOR, not the table; `arena_parts_2k.ts` has no dedicated announce-table row, only `wwe2k19_arena_commentary_seats` → `ringside.announceTable`, sourceCAK TBD, evidence UNVERIFIED). **Measurement step (VM, exact):** (a) On the VM against the owner's 2K26 install, extract bakedfile01 with Aurora CAK Foundry and pull `Props/0006_Announcer_Table/0006_Announcer_Table.mcd` + `Props/0007_Announcer_Table_Cover/0007_Announcer_Table_Cover.mcd` (+ the 4407–4409 '22 set). (b) Convert with the repo's own tool `tools/mcd2glb/mcd.py` (verified .mcd v4 parser; the MDL! header carries a 6-float bbox, so the size is readable even before full conversion) — same tool that made the ring-kit GLBs. (c) Measure with `tools/scale/measure_glb.py` — same method as `2K26-SCALE.md` (GLB units are metres). (d) Decode `0006_PropConfig.jsfb` / `0007_PropConfig.jsfb` with `tools/2k26-pull-tiers/jsfb-walk.js` (may carry scale/placement). (e) Read the cover DDS headers (`ji_top_color.dds`, bytes 12–16 = height/width) for the true cover-texture px — do NOT derive px from file size (174,776 B does not resolve to a clean DXT dimension). (f) Per-arena placement/count: `assets/reference/wwe2k26/arenas/wwe2k26-arena-propsets.json` on `muse/web-upgrade` (1,066,622 B, SHA `d7ddd2ca…`, head `94bc8a30`) holds all 88 PropsSets — grep it on a checkout for Prop 6/7 placements per arena (it is too large for the API read path here). **Until (b)–(c) run: quote 240×75×76 cm as "Bannon UE slot default", never as "2K26 mesh measured".** Canvas 1024×256 is confirmed and unchanged (§4 rows 08/09). Front long face 240×76 cm = 3.16:1 physical vs 4:1 canvas; side face 75×76 cm ≈ 1:1 vs the same 4:1 canvas — the stretch note in §3 C3 applies here too. PR #371 (commentary desk) could not be verified in this lane — it does not appear in the open-PR list readable here and the GitHub page fetch 404s; re-check its number/status before citing it. |
| 2 | **Mat centre logo zone (how big the logo prints on the mat) — RESOLVED, there is no sub-zone (2026-11-22)** | UV dump of `2k26_ring_mat.glb` (measured here): the mat's UVs span **0.0013–0.9986 × 0.0014–0.9988** — the full texture across the whole mat, no sub-region. The embedded `ring_mat_color` texture is **2048×2048** and near-uniform grey-blue (whole-image R 79–114, G 101–135, B 115–149; centre 512×512 region statistically identical to the corners) — **no logo is baked into the texture**. The mat has two meshes (`_ring_mat`, `GI_Mat`), both full-mat, no separate logo mesh. Conclusion: the whole 5.959×5.959 m mat IS the canvas; the logo prints wherever the mat image puts it. §4 row 03 (mat-centre 1024×1024 = full mat) already matches this — no spec change. The 2048×2048 texture vs 1024×1024 canvas means the game downsamples 2:1; art at 1024 is the floor, 2048 is the ceiling. |
| 3 | **Barricade per-panel image canvas (2K side)** | `CANVAS_SIZES` has no barricade entry; 2K barricade images are confirmed to exist (style/images/colour) but no canvas size is listed | Same CAK/PAC extraction as #1, or the 2K23 community size list updated for 2K26 (r/WWEGames thread). Until then the Bannon-defined 1024×768 stands |
| 4 | **Crowd-sign / poster / banner canvases (2K side)** | No 2K canvas exists for these — they are Bannon-only surfaces | No measurement needed; the §4 Bannon-defined sizes stand unless a 2K equivalent surfaces. If a 2K26 crowd-sign/prop texture is found in the CAKs, re-spec then |
| 5 | **Tron display size per arena — PARTLY RESOLVED (2026-11-22)** | The 2K26 titantron GLB in hand (`2k26_titantron.glb`, `titantron__bakedfile01`) measures **19.544 × 5.954 × 2.152 m** (face 19.544 wide × 5.954 high, y 0.267–6.221 m above floor, z −34.051…−31.898 m from ring centre) — that is the 2K26 RAW-style tron, and it replaces the unattributed registry 8.4×4.2 m as the measured 2K26 number. The UE default 16.76×7.62 m stays as the Bannon spec default. The 2K19 entrance GLBs (`arentrance00018` NXT, `arentrance00105` WM) cannot be split per-arena: their meshes are anonymised (`0000_sub00_yPBR` …) with no screen/tron-named mesh, so no tron face is isolable from them. Per-arena 2K26 trons (NXT/SD/WM/ERAS) need the remaining arena GLBs extracted from the CAKs, same step as #1. Until then, art stays 1024×512 and display size is per-arena: 19.544×5.954 m (2K26 RAW-style measured) vs 16.76×7.62 m (Bannon spec default). |
| 6 | **Apron canvas ceiling in 2K26** | 1.07 patch reduced the image scale limiter; the 2K23 list (1024×256) may be stale | Verify against a live 2K26 install: Create-an-Arena → Ring → apron image, attempt a 2048×512 upload and see if it is accepted at full res |
| 7 | **Six-sided / eight-sided ring surface sizes** | No hex/octagon GLB measured; hex scales are procedural (×1.20 DJV / ×1.75 TNA) | Generalise `assets/reference/modhunt/glb/rings/build_sixsided_ring.py` to emit an 8-sided ring, measure its AABBs with `measure_glb.py`, then re-run §1 for hex/octagon aprons, mats and LED aprons (6 or 8 faces, not 4) |

---

## §7 — What the resume run must do

1. **Resize pass (mechanical, no generation):** downscale the 26 keepers — 15 logos 1600² → 512², 11 mat-centres 1600² → 1024². Keep the originals.
2. **Re-make pass (71 files):** re-generate at the §4 target px + aspect, same brand prompts. Worst first: STICKUP 05 apron-side (portrait), RISING 01 logo, the 5 wrong mat-centres, then all 02/04/06/07/08.
3. **New generation (243 files):** surfaces 09–20, at §4 targets from the start. Add the target px to every generation prompt and verify with PIL before counting a file as done.
4. **Registry fix:** re-make the 17 registry apron PNGs at 1024×256 (ruling C1), or file a correction to the registry note with a cited source. Also correct `bannon-branded-rings-rebrand.md` §5: floor/wall art exists for 6 brands, not 3 (ruling C5).
5. **Do not regenerate** any of the 26 keepers or any file already at the right aspect — resize only.
6. **Measurement follow-ups:** §6 #1 (announce-table .mcd extract → `mcd2glb` → `measure_glb.py`, VM-only), #3 and #5 (per-arena trons) run when the CAK extraction unblocks (VM + Aurora); §6 #2 (mat centre-logo zone) and the 2K26 RAW tron size are **resolved** — see §6. Until the .mcd step runs, no table size may be quoted as a 2K26 mesh measurement — the live number is the Bannon UE slot default, 240×75×76 cm.
