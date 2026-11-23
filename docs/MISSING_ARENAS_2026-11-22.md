# Bannon — Q7: Make all the missing arenas (Dynasty's Labyrinth first)

- Owner, 2026-11-22: arenas that don't exist yet we need to make them, start with Dynasty's Labyrinth, want to see all of those made, use all of those, use WWE 2K26 create-an-arena and create-a-show stuff for it, make images and stuff for them, and pull in extra assets and stuff to go with them that WWE 2K26 doesn't have or hidden assets throughout the game that it might not have let you use in creating arena, to use as props and decoration.
- Date: 2026-11-22. Method: synthesis of two research lanes (Labyrinth spec; 2K26 creator + hidden assets). No code changed, no PR opened, no images generated in this lane — image specs are in §5 and are ready to generate at measured canvases.
- Companion files: `bannon-dynasty-labyrinth-spec.md` (full Labyrinth spec), `bannon-creator-freedom.md`, `bannon-ottr-promotions-arenas.md` §5–§6, `bannon-2k26-show-universe-island.md`, `bannon-branding-measurements.md`, `bannon-weapons-cages-matchtypes-menus.md`.
- Honesty rule throughout: book-grounded vs proposed vs GAP is labelled per row. Nothing invented as canon.

## 1. The missing-arenas list — every one, in build order

Build order is the owner's Q7 answer: **Dynasty's Labyrinth first**, then the Warlord-Era arenas, then the rest. Within each group, most-specified first.

| # | Arena | Book | Status | Build order |
|---|---|---|---|---|
| 1 | **Dynasty's Labyrinth** — private Island → seven-layer walled Labyrinth → Tower roof | Bk 4 | No JSON. Most specified venue in the books. **BUILD FIRST** | 1 |
| 2 | **The Masterpiece** — painter-gatekeeper Labyrinth rings | Bk 4 | No JSON. Part of the Labyrinth (see §2) | 1 (with Labyrinth) |
| 3 | **Tower Roof — War Games** (50-person Tournament Turmoil, two rings, one cage) | Bk 4 | No JSON. Event structure, not a house ring | 1 (Labyrinth finale) |
| 4 | **Iron Directorate / The Citadel** | Bk 5 Warlord Era | No JSON. Catalog: "the Citadel… have no arena yet" | 2 |
| 5 | **The Gallery** (Jean/Pablo, gothic glamour-horror) | Bk 5 Warlord Era | No JSON | 2 |
| 6 | **The Noise** (Jager, anti-magic punk resistance) | Bk 5 Warlord Era | No JSON | 2 |
| 7 | **The Temple** (Warlord-Era Temple as its own venue; Bk 6 Temple tag match maps to LUCHA) | Bk 5–6 | No JSON as its own venue | 3 |
| 8 | **The Administration** (President Ronald Slump + Kennedy family) | Bk 5 | No JSON | 3 |
| 9 | **Straight Shooters / Sanctuary / Rebels** (Bk 5b; closest existing: `nwc.json`) | Bk 5b | No JSON | 3 |
| 10 | **Heaven / Invasion squad + The Mainland / Writers Room** (closest existing: `hollywood.json`) | Bk 6 | No JSON | 3 |
| 11 | **Level 99 Arena** — floating magnetic platform, AR cloud city, miles above the Pit | Bk 5 | No JSON. Owner: its own arena AND a place in Island mode AND inside the SHINOBI Island preset — all of that. Its own show: SATURDAY NIGHT LEVEL 99 (SHINOBI) | 3 |
| 12 | **Dynasty Authority** (corrupt police faction, Island) | Bk 4 | No JSON, no leader/size/uniform named | 4 (with Labyrinth, as a faction dressing, not a separate arena unless the Book 4 grep names one) |
| 13 | **Book 7** — everything | Bk 7 | Unknown — locate the 259-line file, write canon summary first | After the grep |

Already exist (do NOT rebuild, reuse as templates): 17 promotion presets + 3 themes + `canon_the_pit.json` + `modhunt_six_sided_ring.json` + 5 environments + 6 economy venue shells. Closest existing presets per missing arena are in §3.

## 2. First build: Dynasty's Labyrinth — book-grounded spec

Full spec: `bannon-dynasty-labyrinth-spec.md`.

### 2a. What the books actually say (exact, no invention)

- **Progression:** the Dynasty's **private Island → seven-layer walled Labyrinth (each ring guarded by a Masterpiece gatekeeper, a Key required) → Tower roof**.
- **The Dynasty:** Kray-Z, Ronye, Stan Combs, Edwin Kennedy, enforcer Krusha P ("real-world-inspired moguls"). Core vs Dynasty.
- **The Masterpiece:** chaotic agents tied to the Dynasty — **The Minotaur, The Radiant Child, The Starry Knight, The Surrealist**, described only as **"(famous-painter models)"**. No painter is named for any of them.
- **Dynasty Authority:** corrupt police faction on the Island. No leader, size, uniform, or arena named.
- **The Resistance:** Maime + Finxsse ("twin"), vs the Dynasty. Shinobi and Jager are carefree mercenaries.
- **Warden Jack Slade runs the Tower/Labyrinth** and sets the War Games stipulation. (He separately runs The Pit in Bk 5 — same man, two venues; sources don't say it's the same job.)
- **Finale:** **50-person "War Games" Tournament Turmoil, Book 4 finale, on the Tower roof — two rings, one cage.**
- **Show rule (Book 4's own text):** every show/PLE/PPV, even weekly/recurring, is a full-card event broadcast with intros, low/mid/high-card matches, openers, promos and backstage segments.
- **Build status:** no arena JSON for Dynasty, Masterpiece, Dynasty Authority, the seven rings, or the Tower roof. No Dynasty accent, capacity, logo, or weekly show name exists anywhere.

### 2b. The 4-vs-7 problem — do not paper over

**Seven layers/rings, but only four Masterpiece members named.** "Each ring guarded by a Masterpiece gatekeeper" implies seven gatekeepers; only four names exist in any accessible source. Possible readings: three more gatekeepers are in the full Book 4 text but unquoted in the summary; only four rings have a named gatekeeper; or the summary condensed it. **No gatekeeper may be assigned to any specific layer until the Book 4 `.txt` is grepped.**

Per-layer table as the sources actually support it: all seven layers — name UNKNOWN, gatekeeper UNASSIGNED (pool of 4: Minotaur, Radiant Child, Starry Knight, Surrealist), Key UNKNOWN, ring UNKNOWN (FourSided "undecided" for Masterpiece generally), look UNKNOWN, props UNKNOWN. Do NOT assert Starry Knight = Van Gogh or Surrealist = Dalí — no source says so. Do NOT import the Greek-myth Minotaur as book fact. Key: only "a Key required" per ring is stated — no Key names, appearance, or earning mechanic. **Do NOT conflate Labyrinth Keys with Book 5's Admin Keys** (THE CRASH winner-take-all War Games) — different keys, book, event.

### 2c. Tower roof / War Games — grounded vs gap

- Grounded: Tower roof venue; two rings + one cage; 50 persons; Slade's stipulation; Bk 4 finale.
- Gap: team split (25v25 is NOT stated), entry interval/order, win condition, roofed vs roofless cage, bracket shape, participants, Tower name/height/look, how Labyrinth connects to Tower.
- Unresolved, do NOT merge: whether Book 4's Tower is Book 2's Tower of Babel (seven-stage tournament; TLC Scaffold Match atop the Tower vs "The Executioner" Cain Elias). No source says same or different.
- 2K26 reference only, not book canon: 2K26 WarGames type #13 is `PinSubmission`, alternating team entries, `TeamAdvantage` + `EntranceInterval` (values pending `MatchCreatorTables.jsfb` decode). Map the book event onto that + a 50-person tournament wrapper in `BANNON_UNIVERSE`, via the shared entry-queue/Gauntlet state machine. **Scale warning:** 50 exceeds every commercial reference (AKI 40, Wrestling Empire 30); prove 30 live before promising 50; live play today is 1v1 only.
- Island distinction: Dynasty's private Island (Bk 4) ≠ Shinobi's Island/Neon Olympus (Bk 5, `shinobi.json`) ≠ 2K26's Island/Orion (folded into God Within).
- Real WarGames reference (design only, not canon): Dusty Rhodes, JCP 1987 — two rings side-by-side in one cage, originally roofed, staggered alternating entries, win by submission/surrender only; modern WWE version roofless with pinfalls allowed. The roof question for a Tower-*roof* War Games is an explicit design call.

### 2d. Labyrinth — first-build arena spec (draft, `FBannonArenaSpec` pattern)

This is the build to write as `unreal/Content/Data/Arenas/dynasty_labyrinth.json` (new file, branch → PR, CHECKPOINT first):

- **Venue shell:** Island / walled Labyrinth — venue class Outdoor / walled compound, capacity GAP (no book number; use the economy-shell scale: Grand Arena 18,000 as the placeholder, flagged). Seven concentric walled rings as **7 arena variants in one spec** (one per layer, same shell, different gatekeeper dressing) + Tower roof as the 8th variant.
- **Ring:** FourSided 20 ft default per layer (Masterpiece "undecided" — 20 ft is the Bannon default, flagged); Tower roof: **two rings, one cage** (War Games structure, `Props/2080_Wargames_Cage/` once extracted; do not build the cage from scratch).
- **Stage / tron / ramp:** Island entrance portal → Labyrinth gate (each layer's gate is its stage); Tower roof: open-air, no stage, tron on the Tower wall. Tron canvas 1024×512, header 1024×256.
- **Ringside:** Dynasty Authority as ringside dressing (police faction, no uniform named — GAP, design); steel steps: owner-confirmed default (two staircases, 3 treads, stage side, both corners; 2K26 re-based table X −403/−373/−343, Y ±234, H 35.6/71.1/106.7).
- **Lighting / crowd:** Labyrinth — low, walled, torch/gothic (design, flagged); Tower roof — open sky, daylight-to-dusk. Crowd: Labyrinth layers — small, walled-in (design); Tower roof — 50-person Turmoil crowd, full.
- **Props (128 points, from §4):** walls / gates per layer, keys (design), Masterpiece painter props (easel, canvas, palette — from `Props/` backstage dressing once extracted), War Games cage, Tower roof edge / crane (Book 2 crane-match reference, design).
- **Branding:** Dynasty accent/logo/capacity — GAP (no book value). Do NOT invent a colour; use the Bannon orange `#ff7a1a` as a placeholder only if flagged as such, or leave `bCanonOnly` with no accent until the grep.
- **Show:** War Games Tournament Turmoil, 50-person, Bk 4 finale — `.showprofile` as an event (not a weekly), full-card broadcast per the Book 4 show rule.

### 2e. What must be designed (owner decisions, after the grep)

1. Resolve 4-vs-7 (grep first; if the text truly names only four, owner decides the other three layers). 2. Layer names/order and gatekeeper→layer assignment. 3. Key names/appearance/mechanics. 4. Which painters the four model, plus looks/attires/movesets. 5. Per-layer ring spec, look, walls, props. 6. Island/Tower look, height, roof dimensions, travel between zones. 7. Dynasty branding (colour/logo/tron/capacity). 8. War Games team split, entry order, win condition, roof, 50-person live-vs-sim scope. 9. Tower identity vs Tower of Babel. 10. Dynasty weekly show name (if wanted).

### 2f. Exact step to settle the gaps (VM / checkout, no owner action)

From a machine with a Bannon checkout or the Drive `.txt` books, grep `Off The Top Rope Book 4_ Core Unlocked.txt` + `pt 2.txt` for `labyrinth|seven|layer|gatekeeper|masterpiece|minotaur|radiant|starry|surrealist|key|tower|warden|slade|dynasty authority|war games|tournament turmoil`, recording file + line per fact. Anything that grep does not return stays GAP and goes to the owner as a design decision — it must not be filled from the summaries.

## 3. Build each missing arena on the 2K26 creator structure

### 3a. Creator categories (2K26)

Venue (~10 shells) · Crowd (look, chair images, crowd-side weapons) · Movie (per-surface video, LED modes: movie / always custom / entrance custom / off) · Arena Lighting (Ceiling/Ring/Stage, Visual Condition Hue/Fog/Contrast/Saturation, match vs construction toggle) · Arena Props (**128 prop points**, anywhere except ramp/ring/most of ringside) · Stage (template, construction header→walls→panels→tron→mini-trons, **Move Part** — giant screen anywhere incl. above ring/seats, LED options) · Ring (LED apron, per-post LED, aprons Camera/Crowd + Stage/Announce, mat, **steel steps**, ropes by side × tier, turnbuckle pads by tier; 2K26 new: past-event apron graphics + announce-table tops library, LED corner posts) · Ring Side (announce table 1–2, cover/base separate, barricade style/images/colour, **climbable since 2K25**, fence, floor mat, ringside layout) · Ribbons/signage (ribbon boards take entrance video) · Image canvases (§5) · Menu image (12 options, `.arenaprofile` field [26]).

Bannon extensions already specced (beyond 2K): rope type/diameter, ring size/shape picker (14–20 ft + 4/6/octagon), free move/rotate/scale on **every** part, props 128 drag-to-move in 3D, search/sort/filter, reskin pipeline.

### 3b. Template base — the 37 `.arenaprofile` presets

`assets/reference/wwe2k26/arenas/arenaprofiles-2k26.json` — 37 real profiles, data only, no geometry. Packs: 2K26 FREE PACK byRev (7: RAW/SD 2026, ELIMINATION CHAMBER 2026 slot 183), ERAS 26 V4 (24: WM 1–12, NWA/WCW/Halloween Havoc/Starrcade/RAW 93/Boston Garden/Collision in Korea), WM42 by MF (4), JCW Lunacy, GM Construct. Templates: DEFAULT 21, NXT 7, GM METLIFE 5, SMALL VENUE 4. Venue: NORMAL 31, LARGE 6. 35/37 map onto 2K19 GLB sets; 2 render procedurally. Format: single-line CSV, header `ProfileStart`, 56 or 58 fields; slot_id, template, name, 7 part_hashes (not decoded to part names — do not invent hashes), part_slots, menu_image, announcer, logo (rewrite to NONE on Bannon export — reskin rule), show, venue_size, era, logo_position.

**Per missing arena:** clone the nearest of the 37 profiles (same template + venue size + era), keep slot/template/menu_image/announcer/show/venue_size/era/logo_position from the clone, set `name` to the Bannon arena name, set `logo` to `NONE`, keep the clone's part_hashes/part_slots until part-hash resolution lands, pair with a Bannon `FBannonArenaSpec` JSON + reskin plan (LogoSwap mat/apron/tron/barricade/stage + NameSwap + TrimSwap). A custom ring size has no field in the 58-field profile — a scaled ring exports as a Bannon custom, not a 2K profile.

Nearest-profile clones per missing arena:

| Missing arena | Nearest `.arenaprofile` clone | Nearest existing Bannon preset | Why |
|---|---|---|---|
| Dynasty's Labyrinth | Halloween Havoc 98/99 (819/820, ERAS) — dark, walled, horror | `stickup.json` (Cathedral) + `legacy.json` | Dark walled compound; Slaughterhouse gothic |
| Masterpiece rings | Same as Labyrinth (per-layer variant) | `canon_the_pit.json` | Painter-gatekeeper rings, one per layer |
| Tower Roof War Games | ELIMINATION CHAMBER 2026 (183) — cage event | `octagon.json` (cage) | Cage event, two rings + one cage |
| Iron Directorate / Citadel | RAW 93 (822) / WCW Saturday Night (814/815) — brute-force territory | `legacy.json` | Brute force, territory |
| Gallery | Halloween Havoc 99 (820) — gothic glamour-horror | `stickup.json` | Gothic glamour-horror |
| Noise | NWA ON TBS (813) — punk / anti-magic | `sandlot.json` | DIY punk resistance |
| Temple | Collision in Korea 95 (824) — lucha / temple | `lucha.json` | El Jefe's Temple |
| Administration | GM METLIFE template (5 profiles) — political / corporate | `awe.json` | Attitude-Era political dynasty |
| Straight Shooters / Sanctuary / Rebels | RAW 2026 (181/186/188) | `nwc.json` | Sanctuary/NWC roster war |
| Heaven / Mainland / Writers Room | WM42 (990–993) — Hollywood / Mainland | `hollywood.json` | Hollywood Wars, Mainland |
| Level 99 Arena | WM42 night (993) + NXT template — floating / neon | `shinobi.json` (Neon Olympus) | Owner: own arena + Island mode + SHINOBI preset |

### 3c. Placement base — the 88 PropsSets

`assets/reference/wwe2k26/arenas/wwe2k26-arena-propsets.json` (1,066,622 B) — all 88 decoded. Prop 32 = stairs, `0032_silver_stair_low.mcd`: 28/88 place two stairs at (+304.4, 0, ±304.4) cm; 61/88 place stairs at all, always on corner slots |x| = |z| = 304.4 cm. Frame map to Bannon ring space: `pos_ring = (x, −y, −z)/100`, `yaw_ring = −yaw_propset` → (+3.044, 0, +3.044) yaw 45°, (+3.044, 0, −3.044) yaw 135°. Use the nearest PropsSet per arena for steps + prop placements; do not invent placements.

### 3d. Measured sizes to build to (2K26, metres 1:1)

Ring: mat 5.959 × 5.959 m, top 1.067 m; posts ±2.943 m; rope span 4.992 m, Ø 0.032 m, heights 0.46/0.91/1.37 m; apron 5.774–5.862 × 1.092 m; LED apron 0.144 × 1.056 × 5.560 m ×4; turnbuckle pad 0.427 × 0.090 × 0.427 m, cover 0.249 × 0.231 × 0.253 m, 12 pads. Ring sizes: 20 ft — inside ropes 609.6 cm, mat 101.6 cm; 18 ft — 548.6 cm, 91.4 cm; 16 ft — 487.7 cm, 76.2 cm. Barricade: full ring 12.438 × 1.101 × 17.361 m, segment 1.50 m, height 1.07 m, distance from ring 2.44 m. Announce table: Bannon UE slot default 240 × 75 × 76 cm (NOT a 2K26 mesh measurement). Stage: deck 12.19 × 1.22 × 6.10 m, ring→stage 24.00 m, ramp 3.66 m wide. Titantron: measured 2K26 mesh 19.544 × 5.954 × 2.152 m; UE default 16.76 × 7.62 m. Mini-trons 6.00 × 3.40 m ×2. Centre-hung 4-face tron 6.40 × 3.60 m/face at 15.00 m.

### 3e. Show structure (Create-A-Show — inside Universe, not standalone)

9 sections, one-for-one in `BANNON_CREATE_SHOW_2K26`: Show Details (name, arena, theme song, graphics, slogan, colours, graphics theme, day) · GM · Participants · Number of Matches · Match Table · Championships + MITB (up to **8 titles**, **2 briefcases**) · Divisions · Power Rankings · Day. Plus Universe Wizard, Draft (max 8 drafted), Watch Show, MITB cash-ins, promo types, matchmaking sliders. **No `.showprofile` exists in 2K** — Bannon-defined, header `ShowProfileStart`, 19 fields, parser + 48 checks passing. One `.showprofile` per show, carrying all 9 sections. The 7 Book 5 weekly shows are the template (MONDAY NIGHT NWC, WEDNESDAY NIGHT SLAUGHTERHOUSE, FRIDAY NIGHT JPCW, SATURDAY NIGHT LEVEL 99, SUNDAY NIGHT CORE UNLOCKED, MONDAY NIGHT IRON, WEDNESDAY NIGHT VOGUE — two Mondays + two Wednesdays is canon). PLEs/supercards (Life in Limbo, Ascension, Tower of Babel, THE CRASH, King of the Pit, The Last Bell & Kayfabe Protocol, War Games Tournament Turmoil) use the same `.showprofile`, flagged as events, not weeklies. Weekly show names for the other 10 brands do not exist in the repo — owner-only unless the book `.txt` grep finds them.

### 3f. Per-arena build recipe (apply to every row in §1)

1. Pick nearest `.arenaprofile` clone (§3b) + nearest PropsSet (88) for placements (steps §3c, plus cage/weapon props from §4 by prop id).
2. Build the `FBannonArenaSpec` (venue shell → stage/tron/ramp → ring size/shape → ringside → lighting → crowd → signage → `Props[128]`, every part with `OffsetCm`/`Rotation`/`SizeCm`).
3. Dress it from §4a/§4c GLBs first, then §4b props once extracted, then §4d `.cak` geometry.
4. Generate branding art at §5 canvases and apply the reskin plan (logo → NONE, Bannon canon marks).
5. Ship one `.showprofile` (§3e) + arena + reskin plan per show, proven by RUN SHOW + SIM SHOW on the hosted build.
6. Branch → PR, CHECKPOINT first, add-only, no force. Every new GLB dir goes in **both** deploy lists in the same PR or it 404s on phone/APK.

## 4. Hidden / extra assets — props and decoration 2K26 doesn't let you use in the creator

### 4a. In hand, textured, usable now

**2K26 ring kit** — `assets/reference/wwe2k26/glb/arena/` (17 GLBs, ~30 MB, textures embedded): ring_mat 464 tris, apron01 3,648, led_apron 432, corner_post 2,728, led_corner_post 3,852, turnbuckle 842, turnbuckle_cover 346, rope 4,064 (25-bone skinned), barricade_modern_led 48,448, arena_chair 352, stadium_chair 152, floor 1,197, floor_mattress 1,003, titantron 364. Placed ring total 120,080 tris / 135 meshes (re-measured 121,076 in the quality lane — re-base decimation on the measured manifest). 56 extracted textures (42 unique blobs, ~25.2 MB) in `bannon-stages-textured/textures-2k26/`.

**2K19 arena shells** — `assets/reference/wwe2k19/glb/arenas/` (geometry only, ZERO embedded textures — honest grey until textured from `assets/reference/wwe2k19/textures/` 102 PNGs + `texmap.json`, 775 keys match real mesh names, 0 orphans, 46 mesh names unmapped): arstadium00029 RAW 162,604 tris, arstadium00022 SD 162,603, arstadium00011 WM bowl 24,557, arfloor00062 78,380, arentrance00105 WM31 stage 83,244, arentrance00018 NXT stage 60,852, arceilinglight00007 WM31 truss 116,237, arledapron05 384. Presets: RAW_2K = 00029+00062, SD = 00022+00062, WM = 00011+00105+00007, NXT = 00018+00062.

### 4b. The big hidden prop catalogue — `Props/` in bakedfile01 (listing only, meshes NOT extracted)

`tools/2k26-everything-sweep/extracts/extract_props.txt` (4,992 files) — **819 distinct `Props/<id>_<name>` directories**. Each typically `.mcd` + `.mtls` + `PropConfig.jsfb` + `.dds` (+ `.hkt`). Conversion: `python3 tools/mcd2glb/mcd.py <file>.mcd -o <file>.glb`, then `tools/scale/measure_glb.py`; PropConfigs decode with `tools/2k26-pull-tiers/jsfb-walk.js`. **None of these 819 prop meshes is in the repo as a GLB yet** — extraction is VM-only.

Arena-usable highlights (paths verbatim; use as props/decoration for the missing arenas):

- **Cages / structures:** `Props/2064_Real_size_Steel_Cage/`, `Props/2065_Hell_in_the_Cell/`, `Props/2066_Hell_in_the_Cell_Classic/`, `Props/2067_Hell_in_the_Cell_Rust/`, `Props/2080_Wargames_Cage/`, `Props/2511_Elimination_Chamber/`, `Props/0193__HIC_Top_CellFrame/`, `Props/0194_0195_0196_0197__HIC_Top_SeparateMesh/`, `Props/0199__HIC_Door_Frame/`, `Props/0200_0201_0202_203__HIC_Break_Fence0/`, `Props/6312_Elimination_Chamber2017` (verify on checkout).
- **Announce / ringside:** `Props/0006_Announcer_Table/` (.mcd 534,088 B), `Props/0007_Announcer_Table_Cover/` (.mcd 112,928 B), `Props/4400_Announcer_Table_19/`, `Props/4407_AT_22/` + `4408_AT_Cover_22/` + `4409_AT_Monitor_22/`, `Props/0012_Commentators_chair/`, `Props/0099_Camera/`, `Props/0112_InterviewTV/`.
- **Steps / stairs:** `Props/0032_silver_stair/`, `Props/0033_silver_upper_stair/`, `Props/0034_silver_lower_berth_stair/`.
- **Vehicles / set dressing (exterior / parking / entrance):** `Props/0126_SUV/`, `Props/0135_Ambulance/`, `Props/0150_Audi/`, `Props/2501_Eddie_Guerrero_Convertible/` (+ static + collision), `Props/2540_Chuck_bike/`, `Props/2701_Austin_ATV/`, `Props/2500_car_jbl/`.
- **Backstage / misc dressing:** `Props/0047_Pedestrians_Sign/`, `Props/0048_Rockin_Chair/`, `Props/0049_Vending_Machine/`, `Props/0050_Shock_Soda_Machine/`, `Props/0058_HHH_water_bottle/`, `Props/0070_Laptop/`, `Props/0075_Desk_Light/`, `Props/0094_Contract/`, `Props/0115_Distribution_Board/`, `Props/0162_EquipBox/`, `Props/2141_Stretcher/`, `Props/2155_urn/`, `Props/2648_US_flag/`, `Props/2708_Slammy_Award/`, `Props/2710_Miss_WWE_Crown/`, `Props/0317_Belt/`, `Props/2550_snake/` + `2551_snake_bag/`, `Props/0300_Alpha_Emissive/`, `Props/0308_Shader_Ball/`, `Props/0309_Mirror_Plane/`, `Props/0310_Floor_Plane/`, `Props/0312_Char_StandIn/`, `Props/0158_Tag_Rope/`, `Props/0160_Attache_Case_Black/`.
- **Entrance / costume props (tron dressing):** `Props/2071_Taker_hat/`, `Props/2403_JBL_hat/`, `Props/2591_Fandango_ENT/` + `2592_Fandango_ENT/`, `Props/2692_AT_Jacket/`–`2698_KurtAngle_Outfit/`, `Props/2711_Camerons_Hat/`–`2716_Rey_JR_Mask/`, headsets 2528/2529/2537/2538, scepters 2666/2667/2675, `Props/2671_Big_BossMan_Knight_Stick/`, `Props/2673_RH_Blackjack/`, `Props/2674_DM_Sword/`, `Props/2590_John_Cena_Dog_Tag_with_Chain/`.
- **Weapons-as-props:** `Props/0003_Ringbell/`, `Props/0004_Dent_able_Chair_Black/`, `Props/0005_table/`, `Props/0011_Ladder/`, `Props/0020_Money_in_the_bank_case/`, `Props/0021_Bat/`, `Props/0102_Sledgehammer/`, `Props/0114_Cardboard_Box/`, `Props/0123_Door/`, `Props/0151_2x4/`, `Props/0161_Ladder_12ft/`, `Props/0167_Trash_Can/`, `Props/0170_table/`, `Props/0088_Shinai/`, `Props/0139_Fire_Extinguisher/`, `Props/0072_Knuckle_duster/`, `Props/2293_brass_knuckle/`, `Props/2617_Crowbar/`, `Props/2559_Short_Lead_Pipe/`, `Props/2560_Money_in_the_Bank_hook_and_line/`, `Props/0046_Safety_Cone/`.

**Hidden-asset mapping per missing arena (first pass — prop ids to pull on the VM):**

| Missing arena | Hidden props to pull |
|---|---|
| Dynasty's Labyrinth | `2080_Wargames_Cage`, `2064_Real_size_Steel_Cage`, `0032/0033/0034` stairs, `2141_Stretcher`, `2155_urn`, `0317_Belt`, backstage dressing (`0049/0050` machines, `0070_Laptop`, `0115_Distribution_Board`), `0309_Mirror_Plane`, `0310_Floor_Plane` |
| Masterpiece rings | `2071_Taker_hat`, scepters/swords (`2666/2667/2675`, `2674_DM_Sword`), `0308_Shader_Ball`, `0312_Char_StandIn`, entrance costume props |
| Tower Roof War Games | `2080_Wargames_Cage`, `2065/2066/2067` HIAC, `2511_Elimination_Chamber`, `0161_Ladder_12ft`, `0123_Door`, `0005_table` |
| Citadel | `2064_Steel_Cage`, `2648_US_flag`, `2708_Slammy_Award`, `0150_Audi`, `0126_SUV` |
| Gallery | `2155_urn`, `2071_Taker_hat`, `0317_Belt`, `0300_Alpha_Emissive`, costume props |
| Noise | `0047_Pedestrians_Sign`, `0167_Trash_Can`, `0151_2x4`, `2617_Crowbar`, `2559_Short_Lead_Pipe`, `2540_Chuck_bike` |
| Temple | `0317_Belt`, `2550_snake` + `2551_snake_bag`, `2674_DM_Sword`, `0309_Mirror_Plane` |
| Administration | `0094_Contract`, `0070_Laptop`, `0075_Desk_Light`, `2648_US_flag`, `2708_Slammy_Award`, `0150_Audi` |
| Sanctuary / Rebels | `2141_Stretcher`, `0048_Rockin_Chair`, `0160_Attache_Case_Black`, `0099_Camera` |
| Heaven / Mainland | `0112_InterviewTV`, `0099_Camera`, headsets, `2501_Eddie_Guerrero_Convertible`, `2701_Austin_ATV` |
| Level 99 Arena | `0300_Alpha_Emissive`, `0308_Shader_Ball`, `0309_Mirror_Plane`, `0310_Floor_Plane`, LED props, `0006/0007` announce tables |

### 4c. Weapon `.mcd` meshes already converted to GLB — usable as arena / ringside props

`~/workspace/bannon-weapons-glb/glb/` — 13 meshes, 20,543,216 B, 13/13 verified: 0005 table 40,989 tris, 0046 safety cone 142,433, 4112 kendo 3,728, 4124 icepick 1,312, 4125 clown shoe 4,126, 4128 crowbar 272, 4328 RR chair 13,922, 4412 door 146,073, 6333 guitar 70,703, 9299 casket 46,054, 9426 thumbtack 109, 9431 pouch 596, 7962 microphone 412. Still to do before use: `.dds` → WebP, `.hkt` → Rapier collider (rebuild, do not ship Havok), decimation for phone — 0046 and 4412 are each ~23% of the 617k-tri live-build budget.

### 4d. Cage / arena `.cak` packs on disk — extraction pending, NOT build jobs

`~/workspace/bannon-mods/`, none converted to GLB yet (Aurora CAK Foundry absent here; VM-only): Rev Free Pack — `Rev_Free_Pack_2026.cak` 532,799,912 B (Chamber, slot 183); HIAC 2009 — `RedWolf_5_HIAC09.cak` 75,634,723 B; TLC 2009 — `TLC2009_SEs.cak` 148,970,023 B + `.propsprofile` (placement rows already readable); WM42 — `WRESTLEMANIA_42_MF.cak` 239,209,480 B; WM20 — `BITW_WM20.cak` 94,008,179 B; WM30 — `RedWolf_1_WrestleMania30.cak` 23,220,852 B; Colosseum — `fbx_Colosseum_Flat.cak` 277,716,278 B (sand floor, travertine stands, gate tunnels, torches, emperor's box, spear racks, marble statues, baked lighting). ERAS — `ERAS.cak` SUSPECT-TRUNCATED, resume `curl -C -`, ~1.06 GB left, do not trust until `7z t` passes. OG Chamber zip is dead HTML — do not re-attempt. Extraction order (cages first): Rev Chamber → HIAC → TLC → WM42/20/30 + Colosseum → ERAS resume. Do not commit raw `.cak`s.

### 4e. Built (non-2K26) rings usable as arena bases

`~/workspace/bannon-rings-6-8/glb/`: six-sided ×3 (864 tris, 18 ft), eight-sided roped ring (1,140 tris, 30 ft), UFC-style octagon cage (660 tris, 914.4 cm — fence 2.40 m in GLB vs spec 1.753 m, rebuild GLB at 1.753 m), Def Jam Face Club arena 7,719 tris + ring 864 tris (GPL-3.0). TNA six-sided ring: not extracted — PHM topology still blocked. Hex scale: owner decision recorded in the code audit is **×1.0 true scale, shrink the gameplay rect to the hex bbox (5.486 × 4.752 m)** — actual games do not inflate a ring to 31.5 ft; the earlier "ship two variants" recommendation is superseded.

### 4f. What is NOT available as hidden decoration (do not plan on it)

- 7 of 14 CAKs uncatalogued (bf51/56/57/60/61/80/100, 95.94 GB); 15th Steam CAK ~12 GB, contents not public. Whole-game: mapped 38.5%, extracted ≤1.8%, decoded ≤0.2%.
- 12 main `.sdb` + 6 Orion `.sdb` encrypted (0 decoded) — blocks all display names, belt names, UI strings, Island dialogue.
- Island / Orion props: 19 Props in the Island inventory + 396 Features/Orion files; 408 `.jsfb` decoded, but quest `Story_*.jsfb` (16), Ranks/Prestige/XP, TowerMode, Events, Badges/Boosts/ModsAndStips have **NO SOURCE**.
- Tier 0 bf02 (~1.1 MB, cheapest unlock, VM-only): `UniverseData.jsfb`, `EntranceListData.jsfb`, `SuperStarTronSetup.jsfb`, `VictoryListData.jsfb`, `MatchCreatorTables.jsfb` (per-type rule values for all 33 match types), `TeamsTable.jsfb`, `GMMode/stars.jsfb`, MITB tiny files.
- 2K26 arena geometry beyond the ring kit: only the 17 ring-kit GLBs are extracted; no other 2K26 arena shell/stage/tron GLB is in hand.

## 5. Images for each missing arena — make them at the measured canvases

No images were generated in this lane. Generate each arena's set at the §5 canvases below (from `bannon-branding-measurements.md` §4, `CANVAS_SIZES` in `src/data/arena_parts_2k.ts`), 20 images per arena in the branding-pipeline pattern (logo, wordmark, mat, apron front/side/back, turnbuckle pads, announce-table front/side, floor, titantron, LED apron, stage/ramp, barricade, arena banner, light-rig banner, 2 promo posters, 2 crowd signs). Do NOT generate at the wrong sizes — the 97 existing branding images are 26 keep / 71 re-make for exactly this reason (apron is 1024×256, not 1024×128; mat has no centre-logo sub-zone, whole mat is the canvas).

| Surface | Target px | Notes |
|---|---|---|
| 01 logo primary | 512×512 | |
| 02 wordmark lockup | 2048×512 | Bannon-defined |
| 03 mat centre | 1024×1024 | Whole 5.959 m mat IS the canvas |
| 04/05/06 aprons (front/side/back) | 1024×256 | Face 5.3:1 vs canvas 4:1 — keep logos/text away from horizontal extremes |
| 07 turnbuckle pads | 512×512 | Bannon-defined |
| 08/09 announce table (front/side) | 1024×256 | Front 240×76 cm = 3.16:1; side 75×76 cm ≈ 1:1 — same canvas, different crop |
| 10 floor | 1024×1024 | |
| 11 titantron | 1024×512 | Canvas 2:1 vs GLB face 3.28:1 vs UE face 2.2:1 — keep text centred |
| 12 LED apron | 1024×256 | |
| 13 stage / ramp | 1024×512 | |
| 14 barricade | 1024×768 | |
| 15 arena banner | 1024×512 | |
| 16 light-rig banner | 1024×768 | |
| 17/18 promo posters | 1024×1536 | |
| 19/20 crowd signs | 1024×1280 | |

Per-arena image briefs (palette / look — book-grounded where stated, flagged where designed):

| Arena | Palette / look | Image brief |
|---|---|---|
| Dynasty's Labyrinth | GAP — no book colour. Placeholder Bannon orange `#ff7a1a`, flagged | Walled labyrinth, seven gates, Tower roof, Dynasty mogul branding, Keys, Masterpiece painter motifs (no painter named — abstract easel/canvas, not a named painting) |
| Masterpiece rings | GAP | One per gatekeeper: Minotaur (maze/bull, abstract), Radiant Child (light), Starry Knight (night sky), Surrealist (melting / dream) — abstract, no named painter |
| Tower Roof War Games | GAP | Two rings, one cage, open sky, Tower roof edge, 50-person Turmoil |
| Citadel | GAP — brute force | Fortress / citadel, iron, Kennedy brute-force |
| Gallery | Gothic glamour-horror | Jean/Pablo, gothic, glamour-horror, gallery frames |
| Noise | Anti-magic punk | Jager, punk, DIY, anti-magic |
| Temple | Lucha / Mayan (Bk 6 Temple tag) | El Jefe's Temple, Mayan, lucha |
| Administration | Political / corporate | Slump/Kennedy, presidential, Attitude-Era political dynasty |
| Sanctuary / Rebels | NWC-adjacent | Sanctuary, rebels, Banyan Tree (Battle of the Banyan) |
| Heaven / Mainland | Hollywood / Mainland | Writers Room, Hollywood, Mainland invasion |
| Level 99 Arena | Neon `#39ff14` (SHINOBI) | Floating magnetic platform, AR cloud city, miles above the Pit, neon |

All branding must be Bannon canon — no WWE/AAA/IMPACT branding stays on any ring or arena (owner rule). Reskin plan per arena: LogoSwap (mat/apron/tron/barricade/stage) + NameSwap + TrimSwap, `applyReskinPlan()`.

## 6. What is NOT done in this lane (exact next steps)

1. **Book 4 grep** (§2f) — settles the 4-vs-7 problem, layer names, keys, painters, Tower identity. VM/checkout step, no owner action.
2. **Write the arena JSONs** — `dynasty_labyrinth.json` first (draft spec §2d), then one per row in §1, branch → PR, CHECKPOINT first. Each JSON needs its `.arenaprofile` clone (§3b) + `.showprofile` (§3e) + reskin plan.
3. **Generate the images** (§5) — 20 per arena at target px, PIL-verified before counting done. Rate limit: batches of 4 (HTTP 429 hit the branding lane).
4. **Extract the hidden props** (§4b/§4d) — VM-only: Aurora CAK Foundry (Rev Chamber first), `mcd2glb` for the 819 `Props/` meshes, `measure_glb.py` per mesh, `.dds` → WebP, `.hkt` → Rapier collider rebuild.
5. **Wire into the creator** — 26 UE arenas as templates + new arenas in `ArenaCustomizer.tsx` (11 tabs today, no ring size/shape picker, stage parts capped at 20 not 128, logos capped at 20 not 2,000), merge `ShowCreator.tsx` + `BANNON_CREATE_SHOW_2K26`, append bricks to `BANNON_v150.html`, deploy lists in BOTH places, fresh `phone_play` census.
6. **Prove it** — RUN SHOW + SIM SHOW per arena on the hosted build, screenshot before/after, live match in each new arena (climb-in via steps, War Games on the Tower roof once 30-person live is proven).
7. **Owner decisions still open for Q7:** §2e (10 items, after the grep); Dynasty branding (colour/logo/capacity); War Games team split / entry / win / roof / 50-person scope; Tower vs Tower of Babel; hex scale is settled (§4e, ×1.0 true scale).

## Sources

- `bannon-ottr-promotions-arenas.md` §4–§6; `bannon-dynasty-labyrinth-spec.md`; `bannon-decisions-clarified.md` §4; `bannon-creator-freedom.md` §1–§3, §5; `bannon-2k26-show-universe-island.md` §4.1; `bannon-branding-measurements.md` §1, §4; `bannon-weapons-cages-matchtypes-menus.md` + part files; `bannon-2k26-announce-table/announce-table-measurements.md`; `bannon-rings-6-8/wiring/WIRING_PLAN.md`; `bannon-actual-arenas/INVENTORY.md`; `bannon-weapons-glb/INVENTORY.md`; `bannon-cak-mcd-extraction.md`.
