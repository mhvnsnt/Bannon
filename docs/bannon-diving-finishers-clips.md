# Bannon — Diving finishers: clip search (2K26 banks + everything in hand)

- Date: 2026-11-22
- Task: find clips for diving finishers off ladder / turnbuckle / top & middle rope / springboard / Elimination Chamber / cage top, into people and through tables — finisher must NOT default to a generic move.
- Context read: `~/workspace/bannon-removed-features.md` §1a L2–L20, §3–§4; `~/workspace/bannon-weapons-cages-matchtypes-menus.md` §1–§2; plus the ladder-cage lane `bannon-removed-features-ladder-cage.md` §§A–E (already concluded "no ladder/cage finisher clip is in hand yet; bank search not yet done").
- Patterns searched: `Ladder*`, `Cage*`, `Cell*`, `Chamber*`, `OMG*`, `Dive*`, `Superplex*`, `Bridge*`, `Swanton*`, `Frog*`, `Springboard*`, `Turnbuckle*`, `TopRope*`, `RKO*`, `Splash*`, `Stomp*` (plus `Moonsault`, `Shooting Star`, `450`, `Plancha`, `Tope`, `Senton`, `Apron Dive`).

## 0. Headline result — read first

**Zero ladder-launched, cage-launched, cell-launched or chamber-launched finisher clips are in hand anywhere in the workspace.** No clip named `Ladder*`, `Cage*`, `Cell*`, `Chamber*`, `OMG*`, `Bridge*`, `Swanton*` or `RKO*` exists in any searched source.

**The one real find: two top-rope double-foot-stomp finisher clip sets ARE in hand, undecoded, inside mod-pack zips** — Coup De Grace (Finn Bálor's top-rope stomp finisher) in both the Dexter pack (5 `.clip` files) and the Golden Modders pack (6 `.clip` files, rope-walk variant). They are 2K26-format `.clip` files, decodable with the AnimIT K26 decoder Bannon already vendors. That is the cheapest next decode step (§5).

**The 2K26 bank clip-name search itself could NOT be run from this workspace.** The bank manifests (`selection-all-verified.json`, `clip-catalog.json`, `animit-clip-map.json`, `animit-move-map.json`, `move-clip-linkage.json`, `k26-clip-roles.json`, etc.) live in the Bannon repo under `assets/moves/2k26/` only — a filename search across the whole workspace found no local copy of any of them. The 4,829-clip bank therefore remains unsearched for these names. Same for the 97 landed clips: they live in the repo (`assets/moves/2k26/clips-animit/`), and the workspace only quotes a partial motion list (§2). The search must run where the manifests live (repo / VM), not here.

## 1. Hits — every match found, with exact name, source, and status

### 1a. 2K26-format mod-pack clips (in hand, inside zips, NOT decoded)

| # | Exact clip / move name | Clip files (exact) | Source file/path | Status |
|---|---|---|---|---|
| 1 | **Coup De Grace 2** — top-rope double foot stomp finisher (Finn Bálor) | `Clip #54889 [45000b050].clip`, `[45000b140].clip`, `[45139a000].clip`, `[45139a040].clip`, `[45139a140].clip` (5 files) + `Coup_de_Grâce_2.move` + Adefs `54889_0_0_0.json`, `54889_50_0_0.json`, `54889_50_1_0.json`, `54889_140_0_0.json`, `54889_140_1_0.json` | `~/workspace/bannon-mods/dexter-move-pack.zip` → `Debut Pack - South and Dex/Coup De Grace 2/` (listing: `~/workspace/bannon-mods/listings/dexter-move-pack.txt`) | **IN HAND, undecoded.** 2K26 `.clip`, AnimIT-decodable. Top-rope finisher, not ladder-launched. |
| 2 | **Rope Walk Coup De Grace** — top-rope walk + double foot stomp finisher | `Clip #40944 [40944a000].clip`, `[40944a001].clip`, `[40944a030].clip`, `[40944a040].clip`, `[40944b030].clip`, `[40944b040].clip` (6 files) + `Rope_Walking_Coup_De_Grace.move` + defs `40944_0_0_0.json`, `40944_1_0_0.json`, `40944_30_0_0.json`, `40944_30_1_0.json`, `40944_40_0_0.json`, `40944_40_1_0.json` | `~/workspace/bannon-mods/golden-modders-move-weapon-pack.zip` → `GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rope Walk Coup De Grace/` (listing: `~/workspace/bannon-mods/listings/golden-modders-move-weapon-pack.txt`) | **IN HAND, undecoded.** 2K26 `.clip`, AnimIT-decodable. Top-rope finisher, not ladder-launched. |
| 3 | **Standing Shooting Star Kamigoye** — Shooting Star Press variant (standing launch, not top-rope) | `Clip #55256 [55144a080].clip`, `[55144a100].clip`, `[55144b000].clip`, `[55144b080].clip`, `[55144b100].clip`, `[55155a000].clip`, `[55155a080].clip`, `[55155b000].clip`, `[55155b080].clip` (9 files) + `Standing_Shooting_Star_Press_Kamigoye.move` | `~/workspace/bannon-mods/dexter-move-pack.zip` → `Debut Pack - South and Dex/Standing Shooting Star Kamigoye/` | **IN HAND, undecoded.** Aerial finisher, but standing launch — does NOT prove a top-rope or ladder launch. |
| 4 | **Stinger Splash – Butterfly Suplex** — corner running splash (turnbuckle splash) + suplex | `Clip #55257 [42208a025].clip`, `[42208b025].clip`, `[50200a000].clip`, `[50200b000].clip` (4 files) + `Stinger_Splash_+_Butterfly_Suplex.move` | `~/workspace/bannon-mods/dexter-move-pack.zip` → `Debut Pack - South and Dex/Stinger Splash - Butterfly Suplex/` | **IN HAND, undecoded.** Turnbuckle/corner splash, not a top-rope dive. |
| 5 | **Middle Rope Bomaye** — middle-rope dive finisher (Big E) | **NO `.clip` files in the pack.** Only `Middle_Rope_Bomaye.move` + defs `40960_0_0_0.json`, `40960_0_1_0.json`, `40960_1_0_0.json` | `~/workspace/bannon-mods/golden-modders-move-weapon-pack.zip` → `.../Manual Install/Middle Rope Bomaye/` | **NOT in hand as a clip.** Defs + `.move` only — do not count as a clip. |

Other Dexter moves (no dive relevance, listed so the pack is fully accounted for): Chaotic Dragon Suplex — Clip #60213 (10 `.clip` files); CX '02 — Clip #54890 (4); Gourdbuster Knee Strike 2 — Clip #55255 (4); Helluva Kick – Blue Thunder Bomb — Clip #52259 (7); Kyle Fletcher Scoop Slam — Clip #60217 (4); Powerbomb H-Bomb 1 — Clip #55251 (6); Powerbomb H-Bomb 2 — Clip #55252 (6). Total Dexter pack: 10 moves, 60 `.clip` files.

Other Golden Modders moves (25 distinct modded moves, 77 `.clip` files): no `Ladder*` / `Cage*` / `Cell*` / `Chamber*` / `OMG*` / `Dive*` / `Superplex*` / `Bridge*` / `Swanton*` / `Frog*` / `Springboard*` / `RKO*` / `Splash*` names among the other 23 (Rainmaker ×5, Raintrigger ×2, Chaos Theory Backbreaker, Military Press GTS, Naomi's Extended Letter, Overwatch, Project Angle, Psychosurgery, Remigiri, Resident Evil, Sacred Silence, Saiba Express, Sandie Driver 3, Snap Snatch Northern Lights Bomb, Standing Lawn Dart, Switchblade Combo, Threetrigger, Total Karnage). `.clip` counts per move verified in the listing (e.g. Rope Walk Coup De Grace 6, Snap Snatch Northern Lights Bomb 6, Rainmaker variants 4–6 each).

### 1b. VPW2 / AKI — dive move names + IDs in hand (decomp table); clips in repo pipeline, NOT in Bannon format

Source: `~/workspace/bannon-sdks/aki/vpw2-decomp/asm/data_000/editmoveid.s` (2,622 lines, move-name → animation-ID table). VPW2 clip bank per `bannon-universal-animations-plan.md` §1: 6,291 clips (4,813 move + 1,478 system), 1,101 used by the 98 movesets, 5,291 with verified receiver (P2) clip — **repo only, PR #128 open, unmerged, Mars reviews first**; NPY → Bannon clip conversion + retarget VPW2 skeleton → Bannon rig both owed. So these are **named moves with a clip in the repo pipeline, not decoded clips in hand**.

Top-rope grapples (incl. the superplex family):

| Move name | Anim ID | Move name | Anim ID |
|---|---|---|---|
| Superplex | 0x2C25 | Top Rope DDT | 0x2C23 |
| Top Rope Double Arm Suplex | 0x2C3F | Top Rope Fisherman's Buster | 0x2C2D |
| Top Rope Front Suplex | 0x2C45 | Top Rope Samoan Drop | 0x2C41 |
| Top Rope Uranage | 0x2C43 | Top Rope Dragon Screw | 0x2C1B |
| Top Rope Frankensteiner | 0x2C33 | Top Rope Brainbuster | 0x2C31 |
| Top Rope Kiss Frankensteiner | 0x2C39 | Top Rope Death Valley Driver | 0x2C63 |
| Top Rope Hip Swivel Frankensteiner | 0x2C37 | Top Rope Ace Crusher | 0x2C55 |
| Top Rope Cross Armbar (+ loop) | 0x2C47 / 0x2C49 | Top Rope Dragonsteiner | 0x2C3B |
| Top Rope Powerbomb | 0x2C65 | Top Rope Mist Frankensteiner | 0x2C2F |
| Top Rope Backdrop | 0x2C79 | Top Rope Reverse Frankensteiner | 0x2C7D |
| Top Rope Reverse Spider German Suplex | 0x2C8D | Turnbuckle Powerbomb | 0x2BF5 |
| Diving Rolling Neckbreaker Drop | 0x2C67 | — | — |

Diving attacks — top rope to standing opponent ("Flying Attack to Stand"): Diving Elbow Attack 0x2FCD, Diving Shoulder Attack 0x2FC8, Diving Double Axe Handle 0x2FC4, Diving Front Dropkick 0x2FC9, Diving Missile Dropkick 0x2FCC, Diving Tope Con Hilo 0x2FCF, Diving Tope Con Hilo (Sasuke) 0x2FD0, Diving Brain Chop 0x2FC3, Diving Knee Attack 0x2FC6, Diving Kneel Kick 0x2FCE, Diving Hip Attack 0x2FC7, Diving Body Attack 0x2FCB, Diving Moonsault Attack 0x2FD1, Diving Mongolian Chop 0x2FC5, Diving Lariat 0x2FCA, Diving ? Lariat 0x2FD3, Diving Corkscrew Attack 0x2FD2, Diving Lariat 0x2A4F.

Diving attacks — top rope to downed opponent ("Flying Attack to Downed"): Diving Front Elbowdrop 0x3025, Diving Back Elbowdrop 0x3009, Diving Kneedrop 0x3011, Diving Double Kneedrop 0x3015, Diving Legdrop 0x3019, Diving Rolling Legdrop 0x3029, Diving Headbutt 0x3005, Diving Footstomp 0x300D, Diving Senton 0x301D, Rolling Senton 0x3021, **Moonsault Press 0x2FDE**, **Moonsault Press (Heavyweight) 0x2FD9**, Diving Body Press 0x2FE8, **Frog Splash 0x2FED**, Rounding Body Press 0x2FF2, **Shooting Star Press 0x2FE3**, Firebird Splash 0x2FFC, Phoenix Splash 0x2FF7, Mad Splash 0x2FD4, Cancun Tornado 0x3001.

Grounded / running splash + stomp family (for completeness, not top-rope): Stinger Splash 0x2AF1, Senton 0x2FA3, Flipping Senton 0x2FA4, Moonsault Press 0x2FAD, Double Foot Stomp 0x2FB5, Frog Jump Head Drop 0x2FB4, Jumping Foot Stomp 0x2FB7, Jumping Senton 0x2FBE, Flipping Senton 0x2FBA / 0x2FC2 (Kimala), King Kong Kneedrop 0x2FBB, People's Elbow 0x2FC1, Splash Mountain (Release Splash Mountain) 0x2736.

Running dives / tope family: Baseball Slide 0x3092, Tope Suicida 0x3090, Tope con Hilo 0x3082, Elbow Suicida 0x308E, Flying Body Attack 0x308C, Top Rope Plancha 0x308A, Tornillo 0x3094, Sasuke Special 1 0x3084, Sasuke Special 2 0x3086, Space Flying Tiger Drop 0x3088, Vuelo de Aguila 0x3098, Plancha 0x309C, Top Rope Plancha 0x309D, Alien Quebrada 0x309E, Tiger Fake Plancha 0x309F.

Corner / apron / springboard: Rope Splash — Moonsault Press 0x30A0; Corner Splash — Reverse Splash 0x30A1, Diving Elbowdrop 0x30A4, Diving Legdrop 0x30A3, Vader Splash 0x30A2; Apron Dive — Elbowdrop 0x30A7, La Quebrada 0x30A5, Praying Quebrada 0x30A6; Running Apron Dive — con Hilo 0x30A8, Dropkick 0x30AB, Elbow Suicida 0x30A9, Hip Attack 0x30AA; Apron grapples — Apron Choke Slam 0x30C6, Apron Powerbomb 0x30C8, Apron Tiger Driver 0x30CA; Springboard to Standing — Springboard Dropkick 0x30D9, Springboard Missile Dropkick 0x30DA, Springboard Shoulder Attack 0x30DC, Springboard Kneel Kick 0x30DB; Double Impact Springboard — Sky High Springboard Missile Dropkick 0x30DD; Springboard to Grounded — Springboard Tope Atomico 0x30DE, Springboard Leg Drop 0x30E0, Springboard Walking Elbowdrop 0x30DF; Rope Rebound — Moonsault 0x30E1, Rebound Elbow 0x30E2.

VPW2 gaps (name search returned nothing): **no `Swanton`, no `Ladder`, no `Cage`, no `Cell`, no `Chamber`, no `OMG`, no `RKO`** anywhere in `editmoveid.s`. VPW2 has no ladder/cage match types, so no ladder/cage finisher clip can exist there by construction.

### 1c. 2K26 landed clips (repo only — partial list quoted in workspace docs)

Only the chop is live: motion **4662 'Reach - Chop'** (138 frames, 73 tracks), stance = frame 0 of that chop (`bannon-animations-plan.md` §1). The other 96 landed clips (97 landed / 169 decoded / 26 motions, 71.1 MB, PR #231) are decoded but have **no AUTO wiring, no move-execution wiring**. Motions named in workspace docs: powerbombs 50005 / 50079 / 11753, suplexes 4022 / 11752 / 15409, clotheslines 11704 / 11706 / 18152, chokeslams 1294 / 50378 / 50552 / 50199, ground reversals 23–27, breakers 130 / 132 / 133, kick reversal 825, entrance 8407 (`bannon-2k26-data-live-wiring.md` §2a). **None of those is a dive / ladder / cage / cell / chamber clip by name or number.** Caveat: the full 26-motion list lives in the repo (`docs/2K26-CLIPS-ANIMIT.md`) — not in the workspace — so this is a partial-list check, not a proof that zero dive clips sit among the 97. The 150 baked STUDIO clips (PR #352, open, data half only) are likewise repo-only and unlisted here.

### 1d. Registry entries (NOT clips — listed so they are not mistaken for clips)

`~/workspace/bannon-wiring-weapons-cages-mitb/BANNON_2K26_MATCHTYPES_WIRING.json` contains `mitb_ladder` (win `GrabHangingObject`, `Ladder_Minigame.jsfb`), `steel_cage` (win `ClimbOutOfTheCage` / `ForceOutOfTheCage`, `cage_escape_meter.jsfb`), `hiac` (`HIACType` only — no HIAC HUD/minigame file exists), `elimination_chamber`, `wargames` — all **simulated only, no live win checks, no clips**. Ladder climb+grab win check and cage-escape win checks are **not built** (`bannon-weapons-cages-matchtypes-menus.md` §2, `bannon-gap-2k26.md` §(e)).

Geometry in hand (not clips): table GLB `0005_table.glb` (`~/workspace/bannon-weapons-glb/glb/`); HIAC `.cak` unextracted (`bannon-mods/hell-in-a-cell-2009.zip` → `RedWolf_5_HIAC09.cak`, 75,634,723 B); TLC `.cak` unextracted (`bannon-mods/tlc-2009-ses.zip` → `TLC2009_SEs.cak`, 148,970,023 B); Chamber `.cak` in Rev Free Pack, unextracted (`bannon-mods/arenas-free-pack-1-rev.zip` → `Rev_Free_Pack_2026.cak`, 532,799,912 B); OG Chamber zip is a dead 1.7 KB HTML file — do not re-attempt; ladder prop mesh stock in 2K26 bakedfiles, extraction pending; six/eight-sided cage GLBs are Bannon-built (`bannon-rings-6-8/glb/eightsided_cage.glb`, 660 tris), not 2K clips.

### 1e. Sources searched with NO hits

- **TNA Impact! PS2 teardown** (`~/workspace/bannon-tna-impact-ps2/`, `~/workspace/bannon-rings-6-8/tools/*_entries.tsv` — 7 WAD entry lists): no dive / ladder / cage / superplex / springboard move names; entries are arena/texture data only. PHM geometry undecoded; no TNA clip bank exists in the workspace.
- **2K19 973-clip bank** (`assets/moves/clips/*.json` in repo; YANM 279): repo-only, no clip-name list in the workspace; not searchable from here. Move study (175 moves: FULL 3 / PARTIAL 138 / GAP 34) names no dive clips in workspace docs.
- **2K19/2K20/2K25 game files**: none in hand anywhere (per `bannon-removed-features.md` §3). The exact OMG-era clips (2K19/2K20) and the 2K25 ladder-finisher-return clips are not in the workspace.
- **Tribute move packs** (TheGougus, Mega folders, 426 MB + 317.5 MB): not in hand — Mega client needed, not pulled (`bannon-2k26-mods-pull-in.md` §6).
- **DUST Weapons Pack**: not in hand (Patreon login-gated browser fetch); contains an Attitude Era Ladder prop, not clips.
- **Wrestling Empire / MDickie / Fire Pro / Tekken**: no dive-finisher clip bank in the workspace (WE = engine logic only; Tekken = fighting-game aerials, not wrestling dives; no clip-name hits for the searched patterns in their workspace files).

## 2. Missing — launch spot × finisher (no clip in hand for each)

| Launch spot | Finisher | Status |
|---|---|---|
| Ladder top | Frog Splash | **MISSING** — no clip in any in-hand source |
| Ladder top | Swanton Bomb | **MISSING** — no "Swanton" clip/name in any searched source |
| Ladder top | Super Stomp / Coup De Grace (stomp) | **MISSING as a ladder launch** — Coup De Grace clips exist (§1a #1–2) but are top-rope launches, not ladder launches; no ladder-launch variant in hand |
| Ladder top | RKO | **MISSING** — no RKO clip/name in any searched source |
| Ladder top | Shooting Star / Moonsault / 450 | **MISSING as a ladder launch** — VPW2 has Shooting Star 0x2FE3 / Moonsault 0x2FDE as top-rope launches (repo pipeline only); no ladder variant |
| Ladder top | Any finisher through a table below | **MISSING** — no paired ladder-dive + table-break clip; table GLB in hand only |
| Turnbuckle / top rope | Frog Splash | **PARTIAL (repo pipeline only)** — VPW2 Frog Splash 0x2FED, clip in repo NPY bank, PR #128 unmerged, retarget owed; no 2K26 Frog Splash clip in hand |
| Turnbuckle / top rope | Swanton Bomb | **MISSING** — no Swanton anywhere |
| Turnbuckle / top rope | Super Stomp (Coup De Grace) | **IN HAND, undecoded** — Dexter #54889 (5 clips) + Golden #40944 (6 clips) (§1a #1–2). Closest thing to a finished diving finisher in the workspace |
| Turnbuckle / top rope | Shooting Star Press | **PARTIAL** — Dexter Standing Shooting Star #55256 is a standing launch (9 clips, in hand, undecoded); VPW2 Shooting Star 0x2FE3 is top-rope (repo pipeline only) |
| Turnbuckle / top rope | Moonsault / 450 Splash | **PARTIAL (repo pipeline only)** — VPW2 Moonsault Press 0x2FDE / 0x2FAD, Firebird Splash 0x2FFC, Phoenix Splash 0x2FF7; no 450 Splash anywhere; no 2K26 clip in hand |
| Turnbuckle / top rope | RKO | **MISSING** — no RKO clip anywhere |
| Turnbuckle / top rope | Superplex (incl. apron / outside superplex, through table) | **PARTIAL (repo pipeline only)** — VPW2 Superplex 0x2C25 + 20 top-rope grapple variants (§1b); no 2K26 superplex clip in hand (landed 97 include regular suplexes 4022/11752/15409, not superplex) |
| Middle rope | Bomaye / any middle-rope finisher | **MISSING as a clip** — Golden Middle Rope Bomaye is defs-only, no `.clip` (§1a #5) |
| Springboard | Any finisher (springboard stomp / splash / cutter) | **MISSING in 2K26/mod packs** — VPW2 springboard moves exist as IDs only (0x30D9–0x30E2, repo pipeline); no springboard *finisher* clip in hand |
| Cage top / steel cage | Finisher throw / dive / push-off | **MISSING** — no cage-top clip in any source; cage mesh stock extraction pending |
| HIAC cell roof | Finisher / throw off cell, incl. through announce table | **MISSING** — no cell-top clip; HIAC `.cak` unextracted (geometry only, no moves) |
| HIAC cell wall | Break-Out / Escape Artist (throw through wall = win) | **MISSING** — Break-Out Finisher last in 2K20, no 2K19/2K20 files in hand; no wall-break finisher clip anywhere |
| Elimination Chamber | Pod People (spear through pod) / dive off pod | **MISSING** — no pod clip; Chamber `.cak` unextracted, OG zip dead |
| WarGames cage | Dive / throw-off to win | **MISSING** — no WarGames clip; registry only |
| Into people (ringside) | Top-rope plancha / tope / dive to floor | **PARTIAL (repo pipeline only)** — VPW2 Top Rope Plancha 0x308A/0x309D, Tope Suicida 0x3090, Tornillo 0x3094, etc.; no 2K26 ringside-dive clip in hand |
| Through table | Any diving finisher through announce/regular table | **MISSING** — no paired dive + table-break clip in hand |

Note on the owner's rule: **no in-hand clip is currently wired as a finisher at all** — the only 2K26 clip live in a match is the chop (4662), and `poseDive` is fully procedural with Frog Splash data-only (`bannon-universal-animations-plan.md` §1b). Until a dive clip is decoded + wired through the move-execution seam (PR #130, open), any diving finisher would fall back to the procedural pose — exactly the generic-move default the owner forbade.

## 3. Where the unsearched clips actually are

- **2K26 banks: 4,829 clip records in 26 MotionArea banks, 4,779 not yet decoded** (`selection-all-verified.json`, repo `tools/2k26-clips-animit/`). If 2K26 kept the 2K25 ladder-finisher return, the ladder/cage/cell/chamber dive clips are in there — but the manifests are repo-only, so the name search in this task's brief has never actually been run. This is the single biggest open search.
- **2K19 bank: 973 clips in Bannon format** (repo `assets/moves/clips/*.json`) — searchable in principle, no dive-name list in the workspace.
- **VPW2: 6,291 NPY clips** (repo, PR #128 open) — names known (§1b), conversion + retarget owed.
- **Not in hand at all: 2K19/2K20/2K25 game files** — the only sources for the exact OMG-era Break-Out Finisher, Steel Cage Superplex (last 2K18), Cell Breaker OMG (last 2K18), and the 2K25 ladder-finisher return in its original form.

## 4. Cheapest next decode step

1. **Decode the two Coup De Grace `.clip` sets first — cheapest possible win.** Dexter Clip #54889 (5 clips) + Golden Clip #40944 (6 clips), both 2K26-format, using the already-vendored AnimIT K26 decoder (`tools/2k26-clips-animit/`, same pipeline as the 97 landed clips). No new tooling, no VM disk crisis (files are tens of KB), no purchase, no acquisition. Land as `<clip_hash>.json` in `assets/moves/2k26/clips-animit/` alongside the 97, then wire ONE of them through `BANNON_K26` / the move-execution seam as the first real top-rope finisher — this is what turns `poseDive` from procedural into a real clip and proves the dive-finisher path end to end. Then, same batch: Standing Shooting Star #55256 (9 clips) + Stinger Splash #55257 (4 clips).
2. **Run the actual bank name search where the manifests live.** On the repo/VM, grep `selection-all-verified.json` (+ `clip-catalog.json` / `animit-clip-map.json`) for `Ladder*`, `Cage*`, `Cell*`, `Chamber*`, `OMG*`, `Dive*`, `Superplex*`, `Bridge*`, `Swanton*`, `Frog*`, `Springboard*`, `Turnbuckle*`, `TopRope*`, `RKO*`, `Splash*`, `Stomp*` across all 4,829 records; decode hits with `pull-animit-*.sh` (`.NET` harness, `.clips` banks in hand; disk check first — bf03 was disk-gated at 5.0 GB free). This is the only route to ladder/cage/cell/chamber-launch clips — nothing in the workspace substitutes for it.
3. **VPW2 dives second, not first.** After PR #128 merges (Mars review), convert the NPY clips for Frog Splash 0x2FED, Shooting Star Press 0x2FE3, Moonsault Press 0x2FDE, Superplex 0x2C25 + top-rope grapple variants, and the springboard set 0x30D9–0x30E2, retarget VPW2 skeleton → Bannon rig, use the already-verified receiver (P2) clips. Blocked on the merge review — do not start the conversion before it lands.
4. **Do NOT do:** buy/acquire 2K19/2K20/2K25 files yet (owner's own copies only, separate acquisition); re-attempt the dead OG Chamber zip; treat Middle Rope Bomaye as in hand (defs-only); treat registry entries (`mitb_ladder`, `steel_cage`, `hiac`) as clips — they are simulated match-type rows with no animation behind them.

## 5. Files / sources used (no invented files)

- `~/workspace/bannon-removed-features.md` (§1a L2–L20, §3–§4)
- `~/workspace/bannon-weapons-cages-matchtypes-menus.md` (§1–§2)
- `~/workspace/bannon-removed-features-ladder-cage.md` (§§A–E)
- `~/workspace/bannon-animations-plan.md`, `~/workspace/bannon-universal-animations-plan.md`, `~/workspace/bannon-2k26-data-live-wiring.md`, `~/workspace/bannon-gap-2k26.md`, `~/workspace/bannon-2k26-mods-pull-in.md`, `~/workspace/bannon-predecoded-inventory.md`
- `~/workspace/bannon-mods/listings/dexter-move-pack.txt` (163 entries, 60 `.clip`, 10 `.move`)
- `~/workspace/bannon-mods/listings/golden-modders-move-weapon-pack.txt` (533 entries, 77 `.clip`, 50 `.move`)
- `~/workspace/bannon-sdks/aki/vpw2-decomp/asm/data_000/editmoveid.s` (2,622 lines)
- `~/workspace/bannon-wiring-weapons-cages-mitb/BANNON_2K26_MATCHTYPES_WIRING.json`
- `~/workspace/bannon-tna-impact-ps2/` + `~/workspace/bannon-rings-6-8/tools/*_entries.tsv` (7 files, no hits)
- Negative filename search: no `selection-all-verified.json`, `clip-catalog.json`, `animit-*.json`, `move-clip-linkage.json`, `k26-clip-roles.json`, or any `*.clip` / `*.move` file exists anywhere in the workspace outside `~/workspace/bannon-mods/` (verified by `find`).
