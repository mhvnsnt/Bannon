# Bannon — Hidden / unused arena content catalogue

Date: 2026-11-22. Question: what exists in the 2K26 arena files in hand but is NOT in the creator picker, NOT used in the live build, or NOT yet extracted — and what is the extraction path for each.

## Sources read (this lane, read-only + archive listings only)

- `~/workspace/bannon-actual-arenas/arenaprofiles-2k26.json` — 37 parsed `.arenaprofile` presets (the picker the `BANNON_CREATE_ARENA_2K26` brick actually offers).
- `~/workspace/bannon-actual-arenas/BANNON_RING_2K.html` — the live ring-kit loader (which GLBs are loaded vs placed by default).
- `~/workspace/bannon-actual-arenas/INVENTORY.md` + `glb/` (25 GLBs) — what geometry is in hand.
- `~/workspace/bannon-mods/` — all 24 archives listed with `unzip -l` / `7z l` / `file`; small files (`.arenaprofile`, `.propsprofile`, `.propmaps`, README) extracted to `/tmp` and read. **No `.cak` was extracted** (see §4 — tool + hold).
- `~/workspace/bannon-stages-textured/textures-2k26/` (56 files + `_index.csv`) and `textures-2k19/` (36 PNGs), `texture-catalogue.md`, `~/workspace/bannon-stages-textured-complete.md` — texture state.
- `~/workspace/bannon-2k26-announce-table/extract_props.txt` — the bakedfile01 `Props/` listing (4,992 files).
- `~/workspace/bannon-missing-arenas.md` §3–§4, `~/workspace/bannon-branding-measurements.md`, `~/workspace/bannon-cak-mcd-extraction.md`, `~/workspace/bannon-creator-freedom.md` — prior claims, checked against the files where possible.
- `~/workspace/bannon-weapons-glb/INVENTORY.md`, `~/workspace/bannon-rings-6-8/` (TNA TIMs, Def Jam Face Club) — adjacent texture/geometry sets.

Method note: `/tmp` here is a 512 MB tmpfs. Two `.cak` copies briefly filled it during this lane; both were deleted, only small profile/text files were kept. **Never extract a `.cak` into `/tmp` — use the VM disk.**

## §0 — Counts dashboard

| Hidden / unused thing | Count |
|---|---|
| `.arenaprofile` presets in the 37-profile JSON (the picker) | 37 |
| Extra `.arenaprofile` files on disk NOT in the 37 | 5 (HIAC 905, TLC 888, WM20, Colosseum ×2 files = 1 profile) + WM30 has **none** |
| Profiles in the 37 that are slotless / un-installable as-is | 2 (JCW Lunacy, GM Construct) |
| Distinct part/slot hashes across the 37 profiles | 309 (286 unique to one profile, 23 shared) |
| Empty part slots across the 37 profiles | 103 of 222 |
| PropsSets decoded (repo-only file) | 88 — only Prop 32 (stairs) census is in hand here; 27/88 place no stairs |
| `Props/` directories in bakedfile01 listing | **821** (recount this lane; prior docs said 819 — see §1c) — 0 in any picker, 0 as GLB |
| 2K26 ring-kit textures: files / unique blobs | 56 / 42 — default-placed 39 files (33 blobs); variant-only 13 files (5 new blobs); never-placed 4 files (4 blobs) |
| 2K19 texmap PNGs: in repo / on disk here / used in live build | 102 / 36 / **0** (grey GLBs, embed blocked) |
| 2K19 texmap entries / procedural-screen entries / unmapped mesh names | 775 / 39 / 46 |
| Arena `.cak` packs in hand, unextracted | 8 (Rev, HIAC, TLC, WM42, WM20, WM30, Colosseum, ERAS) + 1 stub (LIGHTTUBE, 1,275 B) + 1 dead HTML file posing as a zip |
| 2K26 arena shell / stage / tron GLBs beyond the ring kit | **0** — nothing exists to wire until a `.cak` is extracted |
| RARv5 archives 7z 23.01 cannot open at all on this VM | 4 of 4 (ERAS, WM42, WM20, TLC) — every file, not just the `.cak` |

---

## §1 — (a) What exists in the files but is NOT in the creator picker

### 1a. The two pickers, so "not in the picker" is precise

There is no single picker. Three different things are called "the creator":

| Picker | What it offers | What it does NOT offer |
|---|---|---|
| 2K26 in-game Create-An-Arena | Venue / Crowd / Movie / Lighting / **Arena Props — 128 prop points**, anywhere except ramp/ring/most of ringside / Stage / Ring / Ring Side / Ribbons | The 819/821 bakedfile01 `Props/` meshes are **not** a pick list — only props the game shipped as placeable appear; `.cak` mod parts appear only after install + bake |
| Bannon web `ArenaCustomizer.tsx` (live) | 11 tabs; stage parts: **6 kinds only** (`tron_screen`, `led_pillar`, `pyro_rig`, `banner`, `ramp_panel`, `spotlight`), **cap 20** (not 128), placed by x/y % sliders; `MAX_LOGOS = 20`; single `ropeColor`; **no ring size/shape picker** | No prop catalogue at all; no PropsSet picker; no per-part editing; no ropes-by-side, lighting, barricade images, mat parts |
| Bannon brick `BANNON_CREATE_ARENA_2K26` (branch only, PR #188) | The 37 `.arenaprofile` presets grouped by pack, pick-to-apply; six-sided quick buttons; `.arenaprofile` export/import (58-field round-trip) | No per-part editing, no props, no barricade/mat/lighting screens — profile fields only |

Net: **nothing in §1b–§1d is in any Bannon picker.** The 128 prop slots exist in the UE spec (`Props[128]`) and in 2K26's creator, but the live web creator exposes 20 stage parts of 6 kinds. Every hidden item below needs (i) extraction/conversion to GLB, then (ii) a picker entry — the picker work is the gap, not just the files.

### 1b. Arena profiles NOT in the 37 (5 profiles + WM30 with none)

The 37-profile JSON is the picker's whole universe. These raw `.arenaprofile` files sit on disk in `~/workspace/bannon-mods/` and are **not** in it:

| Profile | Slot | Template | Show / venue | Logo | Announcer | Menu img | Fields | Why it is hidden / anomaly |
|---|---|---|---|---|---|---|---|---|
| **Hell in a Cell 2009** (`RedWolf_5_HIAC09.arenaprofile`, 509 B, true ZIP) | **905** | DEFAULT | PPV / NORMAL | **ATTITUDE ERA SCRATCH LOGO** — the only profile anywhere with this logo value | MIKE ROME | 1 | 57 | Name field is an ID (`4294957743`, name-is-id); 6 part_hashes + 1 blank (field 6 empty); part_slots use the **183xx series** (18312/18313/18315/18317 — same slot family as Elimination Chamber 183). The HIAC cell geometry is therefore referenced from the Chamber slot family, not its own 905xx family |
| **TLC 2009** (`TLC 2009_888.arenaprofile`, 550 B, RAR5 — raw file unreadable here, values from earlier lane) | **888** | (not re-verified here) | PPV / **LARGE VENUE** | ATTITUDE ERA SCRATCH LOGO | (not re-verified here) | (n/a) | (n/a) | Raw file extracts as 0 bytes on this VM (RAR5 blocker, §3). Slot 888 / PPV / LARGE VENUE / scratch logo per `bannon-hidden-systems-catalogue.md:258`. Its `.propsprofile` (2,726 B) is the only placed-prop data in hand for any mod arena — rows e.g. `PROP,4,…15010`, `PROP,11,…15001` (table/ladder/chair-class props) per the same source; **not re-readable on this VM** (see §3) |
| **WrestleMania 20** (`Wrestlemania_20_BITW.arenaprofile`, 490 B, RAR5) | unknown | unknown | unknown | unknown | unknown | unknown | unknown | Raw file extracts as 0 bytes on this VM (RAR5 blocker). **Slot, template, show, logo all unknown until `unrar` on the VM.** Only the filename (`BITW` = Best In The World?) and the sibling `Old_WWElogo_Cover.propmaps` are readable. Do not guess a slot |
| **The Colosseum** (`THE COLOSSEUM_.arenaprofile`, 598 B, true ZIP) | **(blank — empty slot field)** | SMALL VENUE | RAW / NORMAL | NONE | ALICIA TAYLOR | 6 | **64** | **64 fields, not 56/58** — a different/later profile format (extra trailing fields `6509, 6509`). Slot is empty, so it cannot install by slot as-is; needs a slot assigned or a format-aware import. Part_slots are **35325–35330** (a slot family seen nowhere else in the 37). Shares `shared_hash 8091133708028862293` with all 6 Rev-pack profiles, and part_hash `3260463908106786938` with all 4 WM42 profiles. The second file (`…_USEIFNORMALONEISBROKEN.arenaprofile`) is **byte-identical** — a fallback copy, not a second profile |
| **WrestleMania 30** | — | — | — | — | — | — | — | **No `.arenaprofile` exists at all.** `wrestlemania-30.zip` contains exactly one file: `RedWolf_1_WrestleMania30.cak` (23,220,852 B). WM30's arena identity (slot, template, show, logo) lives only inside the unextracted `.cak` |

Also in the 37 but **un-installable as-is** (slotless — in the JSON, not usable in the picker without repair):

| Profile | Slot | Anomaly |
|---|---|---|
| **JCW Lunacy** (`JCW LUNACY_.arenaprofile`, T-MAX_X-H pack) | **null (empty in raw)** | Only profile with announcer **DISABLED**; only profile with show **MAIN EVENT**; only profile with all five `flags_a` true; `logo_position NONE`; `field_56 = 44` (every other profile: 0). Part_slots all have hashes but no slot numbers. Needs a slot assigned before it can be picked |
| **GM Construct** (`GM_CONSTRUCT.arenaprofile`, `gm_construct_2k26` pack) | **null (empty in raw)** | Name is an ID (`4294957748`); show **null**, era **null**; `variant_of_slot = 670` (the only nonzero variant outside WM42's 991→990 / 992→993); 5 of 6 part_slots null (only one hash, `12152663738823265974`); `flag_final = true` (the only one). This reads as an unfinished/template profile, not a finished arena |

WM42 detail (in the 37, for completeness — these ARE in the picker, via the JSON): slots **990** Sat Afternoon / **991** Sat Night (variant of 990) / **993** Sun Afternoon / **992** Sun Night (variant of 993); all GM METLIFE template, LARGE VENUE, CURRENT WWE LOGO, ALICIA TAYLOR, menu_image 1, **56 fields** (the only 56-field profiles besides 3 others — the 37 split 33×58-field / 4×56-field).

Other profile-level hidden facts (from the 37 JSON, verified this lane):

- **309 distinct part/slot hashes; 286 appear in exactly one profile, 23 are shared.** The two most-shared hashes (`18286450576905894712` ×24 profiles, `16737847512115217581` ×18) run through nearly the whole ERAS pack — they are the shared ERAS shell/stage parts, i.e. one conversion unlocks most of ERAS.
- **103 of 222 part_slots are empty (null hash).** Every ERAS profile has 3–4 empty slots (slots 12001–12140 range); Chamber 183 has 1 empty (18302). Empty slots are free attachment points — a Bannon prop can be wired into an existing profile without displacing anything.
- `shared_hash`: one value per pack (Rev `8091133708028862293`, ERAS `13279105045830735302`) — pack-level shared geometry. Colosseum carries the Rev value (see above).
- Menu images: only 3 values exist in the 37 (12 ×30, 1 ×5, 6 ×2). The `.arenaprofile` field [26] offers 12 menu-image options in the creator, so 9 menu-image options have no profile using them.

### 1c. PropsSets — 88 decoded, only stairs ever used

File (repo-only, not on this VM): `assets/reference/wwe2k26/arenas/wwe2k26-arena-propsets.json` (1,066,622 B). Census in hand covers **Prop 32 (stairs) only**:

- 28/88 place TWO stairs at (+304.4, 0, ±304.4) cm; 21 place one at +304.4/+304.4; 9 place one at +304.4/−304.4; 3 diagonal variants; **61/88 place stairs at all, always on corner slots |x| = |z| = 304.4 cm**.
- **27/88 PropsSets place NO stairs at all** — a hidden gap: over a quarter of stock/custom arenas ship with no ringside steps in their PropsSet.
- Only use in Bannon so far: PR #369 (open) places both steps from PropsSet data. **Every other prop placement in all 88 PropsSets is unwired** — no PropsSet picker exists in any creator, and no per-PropsSet prop census beyond Prop 32 exists on this VM. The full prop-ID census is a repo-checkout job (read `wwe2k26-arena-propsets.json`, list every prop ID + count per set).

### 1d. The big hidden prop catalogue — `Props/` in bakedfile01 (0 in any picker, 0 as GLB)

Source: `~/workspace/bannon-2k26-announce-table/extract_props.txt` (4,992 files). **Recount this lane: 821 distinct `Props/<id>_<name>` directories** (prior docs said 819 — recount before quoting 819 again). None of these 821 meshes exists in the repo as a GLB yet.

| File type | Count |
|---|---|
| `.mcd` meshes | 823 files in 809 dirs |
| `.mtls` materials | 822 |
| `.dds` textures | 2,221 in 801 dirs |
| `.hkt` Havok colliders | 738 in 533 dirs |
| `.jsfb` (incl. `PropConfig.jsfb`) | 278 (PropConfig in 251 dirs) |
| `.ycl` | 103 |
| `.alembic` / `.mskinfo` / `.inst` | 4 / 2 / 1 |

Keyword census of the 821 directory names (overlapping — a dir can match several):

| Category | Dirs | Notes |
|---|---|---|
| Cage / chamber / cell / WarGames | 18 | The cage set — see below |
| Vehicles (car / SUV / ambulance / Audi / bike / ATV / convertible) | 41 | Exterior / parking / entrance dressing |
| Ladder / table / chair (weapon-class) | 45 | Overlaps the 13 converted weapon GLBs (§1e) |
| Entrance / costume props (hat / mask / jacket / outfit / ent) | 79 | Tron / entrance dressing, incl. scepters, swords, dog tags |
| Light / truss / stage / LED / screen / tron | 17 | Stage dressing the creator's 6 stage kinds cannot express |
| Flag / banner / sign | 12 | |
| Backstage / misc (vending, laptop, desk, contract, stretcher, urn, belt, snake) | 29 | |
| Announce / table | 7 | |

**Cage / structure props (the highest-value hidden set — all unextracted):**

`2064_Real_size_Steel_Cage`, `2065_Hell_in_the_Cell`, `2066_Hell_in_the_Cell_Classic`, `2067_Hell_in_the_Cell_Rust`, `2080_Wargames_Cage`, `2511_Elimination_Chamber`, `2818_Elimination_Chamber_with_stair`, `6312_Elimination_Chamber2017`, `6315_Chamber2017_Game`, `6316_Chamber2017_Pod`, `0193__HIC_Top_CellFrame`, `0194_0195_0196_0197__HIC_Top_SeparateMesh`, `0199__HIC_Door_Frame`, `0200_0201_0202_203__HIC_Break_Fence0` (+ 4 more cell/chamber matches in the 18).

**Announce / ringside:** `0006_Announcer_Table` (534,088 B `.mcd`), `0007_Announcer_Table_Cover` (112,928 B), `4400_Announcer_Table_19`, `4407_AT_22` + `4408_AT_Cover_22` + `4409_AT_Monitor_22`, `0012_Commentators_chair`, `0099_Camera`, `0112_InterviewTV`.
**Steps:** `0032_silver_stair`, `0033_silver_upper_stair`, `0034_silver_lower_berth_stair` (Prop 32 = `0032_silver_stair_low.mcd`).
**Vehicles:** `0126_SUV`, `0135_Ambulance`, `0150_Audi`, `2501_Eddie_Guerrero_Convertible`, `2540_Chuck_bike`, `2701_Austin_ATV`, `2500_car_jbl` (+ `6454_Ambulance`, `6455/6456_Ambulance_Door_L/R`, `6458_Ambulance_Lights`, `6513_Ambulance_Decay` in the 8000/6000-series tail).
**Backstage / misc:** `0047_Pedestrians_Sign`, `0048_Rockin_Chair`, `0049_Vending_Machine`, `0050_Shock_Soda_Machine`, `0058_HHH_water_bottle`, `0070_Laptop`, `0075_Desk_Light`, `0094_Contract`, `0115_Distribution_Board`, `0162_EquipBox`, `2141_Stretcher`, `2155_urn`, `2648_US_flag`, `2708_Slammy_Award`, `2710_Miss_WWE_Crown`, `0317_Belt`, `2550_snake` + `2551_snake_bag`, `0300_Alpha_Emissive`, `0308_Shader_Ball`, `0309_Mirror_Plane`, `0310_Floor_Plane`, `0312_Char_StandIn`, `0158_Tag_Rope`, `0160_Attache_Case_Black`.
**Entrance / costume:** `2071_Taker_hat`, `2403_JBL_hat`, `2591/2592_Fandango_ENT`, `2692_AT_Jacket`–`2698_KurtAngle_Outfit`, `2711_Camerons_Hat`–`2716_Rey_JR_Mask`, headsets 2528/2529/2537/2538, scepters 2666/2667/2675, `2671_Big_BossMan_Knight_Stick`, `2673_RH_Blackjack`, `2674_DM_Sword`, `2590_John_Cena_Dog_Tag_with_Chain`.
**Weapons-as-props:** `0003_Ringbell`, `0004_Dent_able_Chair_Black`, `0005_table`, `0011_Ladder`, `0020_Money_in_the_bank_case`, `0021_Bat`, `0102_Sledgehammer`, `0114_Cardboard_Box`, `0123_Door`, `0151_2x4`, `0161_Ladder_12ft`, `0167_Trash_Can`, `0170_table`, `0088_Shinai`, `0139_Fire_Extinguisher`, `0072_Knuckle_duster`, `2293_brass_knuckle`, `2617_Crowbar`, `2559_Short_Lead_Pipe`, `2560_Money_in_the_Bank_hook_and_line`, `0046_Safety_Cone`.

**Mod-pack `.propmaps` NOT in the stock Props/ list (hidden prop placements only the mod packs carry):**

| File | Content | Note |
|---|---|---|
| `Rev_0501_Amblance.propmaps` (128 B, Rev Free Pack) | Binary, name `0501_Amblance` | Prop **0501 does not exist** in the bakedfile01 Props/ listing — a mod-added ambulance prop (note the mod's own spelling, `Amblance`). Placement map for it, readable only as a binary `.propmaps` |
| `Old_WWElogo_Cover.propmaps` (136 B, WM20 pack) | Binary, name `Old_WWElogo_Cover` | Not in the stock Props/ list either. **Per `bannon-branded-rings-rebrand.md`: never convert this file** — it is a literal WWE logo cover; strip/replace before any WM20 asset is converted |

### 1e. Ring-kit variants + 2K19 shells + weapon GLBs — in hand, not in the creator picker

- **Ring-kit variants (in the ring brick as localStorage variants, NOT in `ArenaCustomizer`):** fabric apron `apron01` (205 Live) / `apron01_sd2024` (SmackDown 2024), classic corner posts (`corner_post` ×4) vs LED posts, barricade `full_a` / `full_b` (flat strips, 38/40 tris — NOT a full barricade) vs `barricade_modern_led`. The customizer has no apron/barricade/post picker, so these variants are unreachable from the creator UI.
- **Arena chairs — loaded but never placed anywhere:** `arena_chair.glb` (352 tris) + `stadium_chair.glb` (152 tris) are fetched by `BANNON_RING_2K.html` (`ensureKit` loads all 17 GLBs) but the brick's own comment says "chairs ship but are NOT placed by this brick — crowd layout owns them", and no crowd layout places them. Seating for the 2K19 stadium bowls is therefore an unplaced asset, not a missing one.
- **2K19 arena shells (8 GLBs, geometry only, 0 embedded images):** `arstadium00029` RAW 162,604 tris, `arstadium00022` SmackDown 162,603, `arstadium00011` WM bowl 24,557, `arfloor00062` 78,380, `arentrance00105` WM31 stage 83,244, `arentrance00018` NXT stage 60,852, `arceilinglight00007` WM31 truss 116,237, `arledapron05` 384. They render only in the `bannon-actual-arenas` viewer (grey); **none is wired into any creator as a venue shell**. Presets that exist only on paper: RAW_2K = 00029+00062, SD = 00022+00062, WM = 00011+00105+00007, NXT = 00018+00062.
- **Weapon `.mcd` meshes already converted (13 GLBs, `~/workspace/bannon-weapons-glb/glb/`, 20,543,216 B, 13/13 verified):** 0005 table 40,989 tris, 0046 safety cone 142,433, 4112 kendo 3,728, 4124 icepick 1,312, 4125 clown shoe 4,126, 4128 crowbar 272, 4328 RR chair 13,922, 4412 door 146,073, 6333 guitar 70,703, 9299 casket 46,054, 9426 thumbtack 109, 9431 pouch 596, 7962 microphone 412. Usable as ringside props, but **not in the arena prop picker**; still need `.dds` → WebP, `.hkt` → Rapier collider rebuild, and decimation — 0046 and 4412 are each ~23% of the 617k-tri live-build budget.

---

## §2 — (b) Textures / materials unused in the live build

### 2a. 2K26 ring-kit textures — 56 files / 42 unique blobs (verified by md5 this lane)

The live build loads all 17 ring-kit GLBs but places only some by default (`BANNON_RING_2K.html`: defaults `apronVariant='led'`, `barricadeVariant='modern'`, `postsVariant='led'`).

| Status in live build | Files | Unique blobs | GLBs |
|---|---|---|---|
| **Default-placed** (rendered on load) | 39 | 33 | ring_mat 3, floor 6, titantron 7, led_corner_post 6, barricade_modern_led 6, led_apron 6, turnbuckle 1, turnbuckle_cover 2, rope 2 (floor_mattress 0 images) |
| **Variant-only** (rendered only if the user picks that variant in the ring brick; unreachable from `ArenaCustomizer`) | 13 | 8, of which **5 are new blobs** not in the default set | apron01 3, apron01_sd2024 3, corner_post 1, barricade_full_a 3, barricade_full_b 3 |
| **Never placed** (loaded into cache, added to no scene group) | **4** | **4** (679,082 B) | arena_chair 2 (`PChair01_color.jpg`, `PChair016fdfee98_nrm.png`), stadium_chair 2 (`sta_chair_color.jpg`, `sta_chaircb244e8e_nrm.png`) |
| **Redundant duplicates** (byte-identical copies of a blob already used elsewhere) | **14 files** in 7 duplicate groups | — | `LED_Bulb_01_emissive` ×5, `LED_Bulb_01_color` ×4, `LED_Bulb_01_nrm` ×4, `apron_01_nrm` ×2, `apron_01_GI_color` ×2, `LED_Bake_Proxy_emissive` ×2, `caa_ptn_1_color` ×2 |

The 5 variant-only new blobs (the actual hidden texture value in the kit): the two `apron_01_color` variants (205 Live purple-grey 2048×512 vs SmackDown 2024 dark grey 2048×2048 — different images, not duplicates), the shared `apron_01_nrm`, the shared `apron_01_GI_color`, and `rin_pos00_color` (classic silver corner post, 512²). Everything else variant-only is a duplicate of a default blob (the full_a/full_b barricades reuse the LED-bulb set verbatim).

Dedupe before wiring: ship the 42 unique blobs, not the 56 files.

Untextured GLBs in hand (0 images — nothing to mark unused, but nothing to show either): `2k26_floor_mattress.glb` (1 material, 1,003 tris), `bannon_ring.glb` (Blender-built, 8 materials), the six/eight-sided stand-ins (vertex colours only), `faceclub_arena.glb` / `faceclub_ring.glb` (0 images; Def Jam textures exist but are unmapped — see §2c).

### 2b. 2K19 texmap PNGs — 102 in repo, 36 on disk here, 0 used in the live build

- `assets/reference/wwe2k19/textures/texmap.json` (62,060 B, repo main `eb352e4`): **775 entries** keyed by GLB mesh name; 736 with PNG maps, **39 `{"procedural": "screen"}`** (all `yModelMovie` video-screen subs — no static texture exists for these; the loader already consumes a procedural screen); shaders yPBR 605 / yIllumination 131 / yModelMovie 39. All 775 keys match a real mesh name in the 8 GLBs (0 orphans); all 102 PNGs in the dir are referenced (exact closure).
- **On disk here: 36 of 102** (`~/workspace/bannon-stages-textured/textures-2k19/`): `08_led_frame(+_n)`, `09_led_frame(+_n)`, `28_raw02(_n/_ti/_ti_n)`, `2d_audi`, `_st_vip07_25/26`, `alumi_bil`, `alumi_exit`, `ar_curtain(+02)(+_n)`, `ar_sak0(+_n)`, `baddblood3_3_n`, `black_truss(+_n)`, `chair01(+_n)`, `cloth(+_n)`, `ent_letters(+_n)`, `ent_st01`, `et_st_lig_01_i`, `exit_i`, `fence(+_n)`, `fence_truss(+_n)`, `fleet_roof1`, `hw_trashcan`. **66 still to fetch**, including `fleet_roof1_n.png` (one fetch failed with a JSON parse error — retry on resume).
- **Used in the live build: 0 of 36.** All 7 grey 2K19 GLBs are still grey (0 embedded images); the embed step was stopped by an execution-risk check and needs a fresh plain-words owner go-ahead (`bannon-stages-textured-complete.md`). These 36 PNGs are staged, not live.
- **46 unique mesh names have no texmap entry at all** (worst: `arstadium00011`, 29) — 814/866 mesh objects textured, 94.4% of triangles per `docs/arenas/ARENA_2K.md`; the rest need re-harvest from the YOBJ `textures[]` lists or a flat-PBR fallback. **7 meshes in each of `arstadium00022` and `arstadium00029` have NaN UVs**; `arstadium00011` has extreme UVs (≈ −12,251,024 to +21,356,628) — planar-projection UV repair or colour fallback needed. Texmap itself is heuristic (fuzzy match, score ≥ 60, manual overrides; per-entry scores not committed) — spot-check after embedding; known-bad case class: black/white striped object on the WM mat.

### 2c. Other texture sets — all unused in the live build

| Set | Count | Location | Status |
|---|---|---|---|
| TNA Impact TIM decodes | **160 PNGs** (159 textures + contact sheet) | `~/workspace/bannon-rings-6-8/tim/` | On disk, unused. 64 ring-canvas tiles (8 arenas × 8), 12 floor mats, 10 aprons, 10 turnbuckle/pads, 10 posts, 7 barricades, 16 posters, 1 ring-steps texture (ENGLAND only — the only steps texture in hand), 3 mat edge/straps, 17 raw/unswizzled intermediates, 2 upscales. Low-res PS2-era (mostly 128×256) |
| Def Jam Face Club | **2 PNGs** | `…/def-jam-vendetta-recomp-master/standard/arenas/THE FACE CLUB SIX SIDES/textures/` | On disk, unused. `@22BE.png` (512², mat logo, tan) + `@23F7.png` (768², floor/shadow, grey). Not mapped to the Face Club GLB materials — recomp maps textures by GS slot; mapping lives in `~/workspace/bannon-rings-6-8/work/faceclub_batches.pkl`, unread |
| WMXIX stage textures | **1,167 PNGs** in 19 subdirs | Repo `assets/stages/wmxix/textures/` | **In repo only, not downloaded.** All stage/arena, no wrestler textures (keyword sweep 0 hits). Japanese terms: `kabe` wall 135, `yuka` floor 87, `hasira` pillar, `katen` curtain, `ita` board. Content unverified from names alone — fetch a sample and eyeball before using. The WMXIX OBJs themselves are point clouds (0 faces, not playable) — textures only, no geometry |
| Branding images | 97 generated, **26 keep / 71 re-make** | `bannon-branding/` | Measured in `bannon-branding-measurements.md` §5; apron canvas is 1024×256 (not 1024×128), mat has no centre-logo sub-zone. Not arena-file textures, listed here because they are the other unused/mis-sized image stock |

Honest gaps (no texture in hand anywhere): **no true concrete, wood, or carpet.** Nearest candidates: `Diamond_Plate_color` (metal, not concrete), WMXIX `yuka_*` / `kabe_*` (unverified, not downloaded), WMXIX `ita_*` (likely wood planks, unverified), TNA `FMAT` (soft-floor stand-in, not carpet).

---

## §3 — (c) `.cak` packs unextracted + likely hidden arenas/shows inside each

**All 8 arena `.cak`s are unextracted. None has been converted to GLB.** Extraction tool (Aurora CAK Foundry v1.7.5) is absent here — `~/workspace/bannon-sdks/modding-tools/aurora-cak-foundry/` is an empty directory — and the lane that inventoried them stopped on an execution-risk hold; the parent needs a direct user confirmation through the approval channel (or a VM run) before extraction/conversion proceeds. Do not commit raw `.cak`s.

### 3a. Pack table

| # | Pack / `.cak` | Archive (type + size) | `.cak` size | Profiles with it | Status |
|---|---|---|---|---|---|
| 1 | Rev Free Pack — `Rev_Free_Pack_2026.cak` | `arenas-free-pack-1-rev.zip` — true ZIP, 533,574,431 B, 22 files | 532,799,912 B | 7 (slots 181/182/183/186/187/188/189) | Unextracted |
| 2 | Hell in a Cell 2009 — `RedWolf_5_HIAC09.cak` | `hell-in-a-cell-2009.zip` — true ZIP, 74,763,444 B, 2 files | 75,634,723 B | 1 (slot 905) | Unextracted |
| 3 | TLC 2009 — `TLC2009_SEs.cak` | `tlc-2009-ses.zip` — **RAR v5**, 126,555,759 B, 3 files | 148,970,023 B | 1 (slot 888) + `.propsprofile` | Unextracted; archive unreadable here (§3b) |
| 4 | WrestleMania 42 — `WRESTLEMANIA_42_MF.cak` | `wrestlemania-42-heisenfick.zip` — **RAR v5**, 214,167,658 B, 6 files | 239,209,480 B | 4 (slots 990–993) | Unextracted; archive unreadable here (§3b) |
| 5 | WrestleMania 20 — `BITW_WM20.cak` | `wrestlemania-20.zip` — **RAR v5**, 89,482,457 B, 4 files | 94,008,179 B | 1 (slot unknown) + `Old_WWElogo_Cover.propmaps` | Unextracted; archive unreadable here (§3b) |
| 6 | WrestleMania 30 — `RedWolf_1_WrestleMania30.cak` | `wrestlemania-30.zip` — true ZIP, 23,156,666 B, 1 file | 23,220,852 B | **0 — no profile** | Unextracted |
| 7 | The Colosseum — `fbx_Colosseum_Flat.cak` | `the-colosseum-xeno.zip` — true ZIP, 262,617,017 B, 5 files | 277,716,278 B | 1 (slot blank, 64-field) ×2 identical files | Unextracted |
| 8 | ERAS 26 V4 — `ERAS.cak` | `eras-2k26-b4g.zip` — **RAR v5**, 533,102,592 B, 26 files | 1,971,545,607 B stored / 1,588,441,548 B compressed | 24 (slots 801–824) + `.sharesdb` | **SUSPECT-TRUNCATED — do not trust; resume first** (§3b) |
| — | Light Tube Deathmatch — `LIGHTTUBE.cak` | `light-tube-deathmatch-propset.zip` — true ZIP, 5,325 B, 9 files | **1,275 B** | 0 (a `PropsSet_ExtremeRules.jsfb` + `PropsPositions.jsfb`, not an arena) | Stub/marker `.cak`, not an arena pack |
| — | OG Elimination Chamber (fixed) | `og-elimination-chamber-fixed.zip` — **1,652 B, HTML document, not an archive** | — | — | Dead download page saved as `.zip`. Do not re-attempt the same link; re-download from source |

Total arena `.cak` bytes in hand: **~3.36 GB** (1,971,545,607 ERAS stored + the other seven).

### 3b. New findings this lane — the RAR problem is worse than recorded

1. **All 4 RARv5 archives are unreadable by 7z 23.01 on this VM — every file, not just the `.cak`.** `7z x` fails with `ERROR: Unsupported Method` on `.arenaprofile`, `.propsprofile`, `.txt` and `.sharesdb` alike, and writes 0-byte placeholders. Earlier docs said "7z fails on RAR5" for the `.cak`; the failure is total. **Extraction path for these four packs starts with `unrar` (non-free) or WinRAR on the VM/Windows — 7z is not a fallback.**
2. **ERAS is truncated, confirmed two ways.** `7z l` reports `ERRORS: Unexpected end of archive`, Physical Size 1,588,452,261 vs 533,102,592 B on disk (~1.06 GB short). A `7z t` full test was started and killed after ~3 min without finishing (1.97 GB stored / slow CRC) — the listing error alone already proves truncation; do not trust this copy. Resume with `curl -C -` (~1.06 GB left), then `7z t` must pass. Note the truncation corrupts even the tiny files: **all 24 ERAS `.arenaprofile`s and the `.sharesdb` extract as 0 bytes from this copy** — the 37-profile JSON is currently the only surviving source for the ERAS profiles.
3. **WM42 / WM20 / TLC small files are likewise 0 bytes here** for the same reason (their profile data survives only via the JSON for WM42, and via earlier-lane notes for TLC 888; WM20's profile data survives nowhere — slot unknown).
4. `og-elimination-chamber-fixed.zip` is HTML (1,652 B, one 1,648-char line) — a failed download page, not an archive. Already recorded in `bannon-cak-mcd-extraction.md`; re-confirmed here.

### 3c. Likely hidden arenas / shows inside each `.cak` (inference from profiles + pack contents — the `.cak` interiors are unverified until extraction)

| Pack | Hidden arenas/shows likely inside | Basis |
|---|---|---|
| **Rev Free Pack** | **Elimination Chamber 2026** (slot 183) — chamber pods + structure; **RAW 2026** ×3 variants (RTW/withSign, NG/new graphics, MSG) and **SmackDown 2026** ×3 (same three variants) — i.e. 2 distinct 2026 weekly-show stages + 1 chamber, not 7 distinct arenas. Plus an **ambulance prop** (`0501_Amblance`, mod-added, not stock) and the `revap_plug_free` loader plugin (`.asi`/`.dlp`) | 7 profiles, one `.cak`; shared_hash across all 6 weekly profiles; tutorial PDFs (`TUTORIAL_ADD_ARENA_WITH_TRIBUTE.pdf`, `TUTORIAL_ADD_PROPS_WITH_TRIBUTE.pdf`) describe the bake flow |
| **HIAC 2009** | **Hell in a Cell 2009** arena + cell (slot 905, PPV, ATTITUDE ERA SCRATCH LOGO). The profile's 183xx part_slots tie it to the Chamber slot family — the cell likely reuses chamber-structure parts | 1 profile; 2009-era cell geometry is the prize (stock `Props/` has 2065/2066/2067 HIAC meshes, but this is the full 2009 arena) |
| **TLC 2009** | **TLC 2009** arena (slot 888, PPV, LARGE VENUE, scratch logo) + placed table/ladder/chair props at the `.propsprofile` coordinates (`PROP,4,…15010`, `PROP,11,…15001`, …) | 1 profile + `.propsprofile` (the only placed-prop data in hand for a mod arena). TLC is a ladder-match variant in 2K26 (win = `GrabHangingObject` / `TableBreak`), so this pack is the geometry for both |
| **WM42** | **WrestleMania 42** — 4 day/night variants (Sat Afternoon 990, Sat Night 991, Sun Afternoon 993, Sun Night 992), GM METLIFE template, LARGE VENUE, CURRENT WWE LOGO. One stage, 4 lighting/time variants (nights are variants of the afternoons) | 4 profiles, one `.cak`; variant_of 991→990, 992→993 |
| **WM20** | **WrestleMania XX (2004)** arena, Madison Square Garden-era. Contents unknown beyond the name — profile unreadable, `.cak` unextracted. The `Old_WWElogo_Cover.propmaps` warns the pack carries a literal old-WWE-logo cover (never convert) | 1 profile (unreadable) + `.propmaps`; BITW = Best In The World (modder tag) |
| **WM30** | **WrestleMania XXX (2014)** arena. No profile, so slot/template/show/logo are all inside the `.cak` only — the least-known pack despite being the smallest (23 MB) and the only true-ZIP single-file pack | `.cak` only; 23 MB suggests a single arena with no video/stage extras, or a heavily compressed one — verify on extraction, do not assume |
| **Colosseum** | **The Colosseum** — a Roman colosseum arena, not a wrestling venue: sand floor, travertine stands, gate tunnels, torches, emperor's box, spear racks, marble statues, baked lighting (per README). Install = drop `.cak` in `WWE 2K26\mods` (name-sensitive), import profile in TRIBUTE, BakeMe. Torch fires use stock game effects; Arena Share installs also need the pack's `gamejptclconfig.jsfb` copied back or the game can crash on load | README (1,146 B, read this lane) + 64-field profile; the only non-wrestling arena in hand — the closest existing shell to Dynasty's Labyrinth / a walled compound |
| **ERAS** | **24 historic arenas** in one `.cak`: WrestleMania 1–12 (801–812), NWA ON TBS (813), WCW Saturday Night 94/95 (814/815), WCW MGM (816), Bash at the Beach 95 (817), World War 3 (818), Halloween Havoc 98/99 (819/820), Starrcade 93 (821), RAW 93 (822), Boston Garden 88 (823), Collision in Korea 95 (824). All CLASSIC WWE LOGO, GOLDEN ERA, MIKE ROME. The two most-shared part hashes (×24 / ×18 profiles) suggest one shared shell/stage under most of them — extraction likely yields fewer distinct geometries than 24 | 24 profiles in the JSON + `.sharesdb` (`ERAS '26 V4_20260705.sharesdb`, 1,074 B — arena-share database, unreadable here). **Blocked on the truncated download — resume first** |
| **Light Tube** | No arena — a deathmatch **propset** (`PropsSet_ExtremeRules.jsfb` + `PropsPositions.jsfb` + 1,275 B stub `.cak`) | 9-file ZIP; propset mod, not an arena pack |

Extraction order (cages first, per prior lane — unchanged): Rev Chamber → HIAC → TLC → WM42 / WM20 / WM30 → Colosseum → ERAS (after resume + `7z t` pass).

### 3d. Adjacent tools in `bannon-mods/` (not arenas, relevant to arenas)

- **AudienceLab** (`audiencelab-2k26.zip`, 40 MB: `AudienceLab.exe` + `texconv.exe`) — crowd tool; the crowd is the missing half of every arena shell. Tool to run, not data to vendor.
- **BoothLab 1.1.1 beta** (`boothlab-2k26.zip`, 14 MB: `BoothLab.exe` + manual) — announce-booth tool.
- Wrestler/move packs (EnzoAndCass 1.1 GB, Elias 167 MB, FinnBalorEntrance 83 MB, Golden Modders 127 MB, Dexter 1.7 MB, Too Cool 3.4 MB, Jumbo deathmatch 17 MB, Icepick Rulz 14 MB, Running With Scissors 7.3 MB, Halloween Pumpkin 2.6 MB, IRL BakeMe 2.5 MB, AltBelts 42 MB) — out of scope for this catalogue except that Jumbo/LightTube/Icepick carry deathmatch props that double as arena dressing.

---

## §4 — (d) Hidden arena geometry: no 2K26 arena shell/stage/tron GLB beyond the ring kit — extraction path for each

Confirmed: **the only 2K26 arena geometry in hand is the 17-file ring kit** (`assets/reference/wwe2k26/glb/arena/`, ~30 MB, from `bakedfile01.cak`). No 2K26 arena shell, stage, ramp, or tron GLB exists anywhere in the workspace or (per the repo inventory) in the repo. Every path below starts from an unextracted container.

| Geometry | Source container | Extraction path (tool → output) | Blocker on this VM | Where it lands |
|---|---|---|---|---|
| Mod-arena shells/stages/trons (Rev Chamber, HIAC, TLC, WM42/20/30, Colosseum, ERAS) | The 8 `.cak`s in §3a | **Aurora CAK Foundry v1.7.5** (free CAK browser/extractor/rebuilder/baker/verifier; owner's install supplies Oodle; never edits an original `.cak`) → YOBJ → **GLB** (repo `tools/wwe/yobj_to_gltf.py`) → textures (`.dds` → WebP) → re-skin to Bannon canon → branch → PR (CHECKPOINT first, no raw `.cak` committed) | Aurora dir is **empty** here; 4/8 packs are in RAR5 archives 7z cannot open (**`unrar`/WinRAR first**); ERAS truncated (resume `curl -C -`, `7z t` must pass); execution-risk hold needs a direct user confirmation via the approval channel (or VM run) | `assets/reference/wwe2k26/glb/arena/` (pattern of the ring kit) + `.arenaprofile` clones in §1b |
| Stock 2K26 arena shells/stages (the 37 profiles' geometry — the part_hashes point here) | `bakedfile01.cak` (and bf51/56/57/60/61/80/100 — 95.94 GB, 7 of 14 CAKs uncatalogued; 15th Steam CAK ~12 GB, contents not public) | Same Aurora path as above, against the owner's own 2K26 install / `bakedfile01.cak` | Same as above + VM disk was at 100% / 3.6 MB free on 2026-11-20 — check disk before any pull; whole-game mapped 38.5%, extracted ≤1.8%, decoded ≤0.2% | Same as above; part_hash → part-name resolution is still open (do not invent hashes) |
| Stock props (821 `Props/` meshes) | `bakedfile01.cak` → `Props/<id>_<name>/` (listing in hand) | **`tools/mcd2glb/mcd.py <file>.mcd -o <file>.glb`** (verified `.mcd` v4 parser, repo-only) → `tools/scale/measure_glb.py` per mesh → `.dds` → WebP → `.hkt` → **Rapier collider rebuild** (do not ship Havok) → PropConfigs via `tools/2k26-pull-tiers/jsfb-walk.js` | VM-only: no `.mcd` files and no `mcd.py` in this workspace; 0 of 821 converted | Arena prop picker (needs building — §1a) + per-missing-arena prop lists in `bannon-missing-arenas.md` §4b |
| 2K19 arena shells/stages (already GLB, just untextured) | `assets/reference/wwe2k19/glb/arenas/` (8 GLBs) + `assets/reference/wwe2k19/textures/` (102 PNGs + `texmap.json`) | **Embed step** (no extraction needed): fetch remaining 66 PNGs from the repo → apply `texmap.json` (775 entries) → UV repair for the 7 NaN-UV meshes per stadium + `arstadium00011` extremes → re-render and eyeball (known-bad: striped WM-mat object) | **Blocked on a fresh plain-words owner go-ahead** (execution-risk check in the texturing lane; the 2026-11-22 16:36 go-ahead covered the earlier lane only) | `bannon-actual-arenas/glb/` re-render + creator venue-shell picker |
| 2K19 PAC textures (raw DDS behind the texmap) | 2K19 game files / Oracle VM Essential Pack copy, or 2KLive Genesis ("Modding Militia Essential Arenas") | `tools/wwe/pac_unpack.py` → YOBJ `textures[]` lists (re-harvest for the 46 unmapped mesh names) | No `.pac` files in this workspace; 155 PACs not in either repo | `assets/reference/wwe2k19/textures/` |
| WMXIX arenas | Repo `assets/stages/wmxix/` — 40 OBJ **point clouds (0 faces)** + 1,167 PNG textures | **No geometry path** — point clouds are not playable arenas; textures only (fetch a sample, eyeball, use as concrete/wood/curtain candidates per §2c) | — | Texture palette only |
| TNA Impact arenas | `bannon-tna-impact-ps2/` teardown (ISO + WADs) | TIMs already decoded (160 PNGs, §2c); **geometry via PHM topology — still blocked** | PHM topology unresolved | Texture palette only until PHM lands |
| Def Jam Face Club (six-sided) | Recomp tree in `bannon-mods/def-jam-vendetta-recomp-master/` | GLBs exist (`faceclub_arena.glb` 7,719 tris, `faceclub_ring.glb` 864 tris); texture mapping = read `~/workspace/bannon-rings-6-8/work/faceclub_batches.pkl`, match batch material slots to GS addresses `0x22BE`/`0x23F7`, split materials, embed, re-render, verify by eye | Blocked by the same execution-risk hold as the 2K19 embed | Six-sided ring template (already a picker quick-button in the brick) |
| Six/eight-sided + octagon stand-ins | `~/workspace/bannon-rings-6-8/glb/` (procedural builds) | Already GLB; assign 2K26 ring textures (mat/apron) in the same pass as the 2K19 embed | Same hold as above | Ring-shape picker (UE spec: 4/6/octagon; web: no picker yet) |
| Tier 0 data that gates arena/show wiring (not geometry, but blocks the show side) | Oracle VM `/data/2k/extracted/2k26-subsets/bakedfile02/` (~1.1 MB) | `.jsfb` walker from PR #197 (`tools/2k26-pull-tiers/jsfb-walk.js`, SHA `d5c50122`) + `summarize.js` + `analyze-tier0.js` | VM-only; VM disk was full — check first | Compact JSONs next to `assets/data/godwithin/island/` (408 Island `.jsfb` → 637 KB precedent) |

Also blocked (not geometry, recorded so nobody plans on it): 12 main `.sdb` + 6 Orion `.sdb` encrypted (0 decoded — blocks display names, belt names, UI strings, Island dialogue); Island/Orion props (19 Props + 396 Features/Orion files; quest `Story_*.jsfb` ×16, Ranks/Prestige/XP, TowerMode, Events, Badges/Boosts/ModsAndStips have **no source**).

---

## §5 — Top finds (ranked)

1. **The Colosseum is the most buildable hidden arena.** True-ZIP (extractable here), README with install steps, a readable 64-field profile, and the only non-wrestling shell in hand (sand floor, travertine stands, gate tunnels, torches, emperor's box, spear racks, marble statues, baked lighting). Only needs a slot assigned + the `.cak` extracted. Closest existing shell to Dynasty's Labyrinth.
2. **HIAC 2009 slot 905 is a complete hidden arena with the only `ATTITUDE ERA SCRATCH LOGO` profile** — and its 183xx part_slots tie the cell to the Chamber slot family, which matters for how the cell is built.
3. **TLC 888's `.propsprofile` is the only placed-prop data in hand for any mod arena** — table/ladder/chair coordinates before any extraction. It is currently unreadable on this VM (RAR5); re-read on the VM with `unrar`.
4. **821 hidden props, 0 in any picker** (recount corrects 819 → 821) — including a full cage set (18 dirs: real-size steel cage, 3 HIAC variants, WarGames, 3 Chamber variants + pods) that the missing-arenas build needs first.
5. **The 4 RARv5 archives are totally unreadable here** (7z "Unsupported Method" on every file) — the extraction path for ERAS/WM42/WM20/TLC starts with `unrar`/WinRAR, and ERAS additionally needs a ~1.06 GB resume. The profile data for these packs survives only in the 37-profile JSON (ERAS, WM42) or earlier-lane notes (TLC); WM20's slot is unknown anywhere.
6. **Chairs are the cheapest win in the live build**: 4 texture files (679 KB, 4 unique blobs) for seats that are loaded but never placed — wire `arena_chair`/`stadium_chair` into the crowd layout and the 2K19 stadium bowls stop being seat-less.
7. **103 empty part slots across the 37 profiles** — free attachment points for Bannon props without displacing anything; ERAS profiles alone hold most of them.
8. **WM30 has no profile at all** — its identity is inside the `.cak` only. Smallest pack (23 MB), least known.
9. **JCW Lunacy + GM Construct are slotless** — in the picker JSON but uninstallable; JCW is the only `DISABLED`-announcer / `MAIN EVENT` profile, GM Construct the only `variant_of_slot = 670` / `flag_final` profile.
10. **36 of 102 2K19 PNGs are on disk and 0 are used** — the embed step is the only thing between the grey arenas and textured ones, and it is gated on a fresh owner go-ahead, not on missing files (except the 66 PNGs still to fetch).

---

## §6 — Exact next steps (in order)

1. **VM: install `unrar` (non-free) or WinRAR** — unblocks all 4 RARv5 packs' small files first (profiles, `.propsprofile`, `.sharesdb`, READMEs), then the `.cak`s. Verify with `unrar t` on each.
2. **VM: resume ERAS** (`curl -C -`, ~1.06 GB left), then `7z t` must pass before anything trusts it. Re-extract the 24 profiles + `.sharesdb` (currently 0-byte here) and diff against the 37-profile JSON.
3. **VM: obtain Aurora CAK Foundry v1.7.5**, extract in cage order (Rev Chamber → HIAC → TLC → WM42/20/30 → Colosseum → ERAS). Owner confirmation through the approval channel first (execution-risk hold). Check VM disk before any pull.
4. **Convert**: YOBJ→GLB (`yobj_to_gltf.py`), `mcd2glb` for the 819/821 `Props/` meshes starting with the cage set (§1d) + stairs 0032/0033/0034, `measure_glb.py` per mesh, `.dds` → WebP, `.hkt` → Rapier rebuild. No raw `.cak` committed.
5. **Repair the profiles**: assign slots to Colosseum (blank), JCW Lunacy (null), GM Construct (null); decide the Colosseum 64-field format handling; add HIAC 905 + TLC 888 + WM20 (once read) + WM30 (once extracted) to `arenaprofiles-2k26.json` and the brick picker. Set logo → NONE on Bannon export (reskin rule).
6. **Textures**: resume the 66 missing 2K19 PNGs (retry `fleet_roof1_n.png`); get the fresh plain-words owner go-ahead for the embed step; embed per `texmap.json`, UV-repair the NaN/extreme meshes, spot-check the striped WM-mat case; dedupe the 2K26 set to 42 blobs; place the chairs.
7. **Picker**: raise the web creator from 20 stage parts / 6 kinds to the 128-prop model with a real prop catalogue (starting with the cage/announce/steps/vehicle categories in §1d), add a PropsSet picker (88 sets), and surface the ring-kit variants (apron/barricade/post) in `ArenaCustomizer`, not just the ring brick.
8. **PropsSet census**: read `wwe2k26-arena-propsets.json` from the repo and list every prop ID referenced across the 88 sets (only Prop 32 is censused here); note the 27 no-stairs sets.

## Corrections to prior docs (found this lane)

- `Props/` count is **821** directories, not 819 (`extract_props.txt` recount: 4,992 files, 823 `.mcd`, 2,221 `.dds`, 738 `.hkt`).
- The RAR5 failure is total (every file, "Unsupported Method"), not `.cak`-only; the ERAS/WM42/WM20/TLC small files extract as **0 bytes** here, so the JSON / earlier-lane notes are the surviving sources for those profiles.
- The Colosseum's two `.arenaprofile` files are **byte-identical** (fallback copy, not two profiles); the profile is **64 fields** with a blank slot.
- `og-elimination-chamber-fixed.zip` re-confirmed as an HTML document (1,652 B), not an archive.
- WM30 has no `.arenaprofile` anywhere — not recorded as explicitly before.
- `7z t` on the ERAS RAR was started and killed unfinished (~3 min, 1.97 GB stored) — truncation is already proven by the `7z l` "Unexpected end of archive" + size mismatch, so no re-test is needed before the resume; test after the resume.
