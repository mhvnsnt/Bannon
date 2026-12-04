# Bannon — Hidden 2K26 assets, unhidden and wired (draft)

Date: 2026-11-22. Owner: "all the hidden stuff that you find in WWE 2K26 let's find a way to make it usable either somewhere in the game somehow especially if it can be used as props or arena or show creation stuff and anything usable that's findable hidden, wire it up as usable and unhide it. Go real deep into the files to do that."

## Sources (three lanes, synthesised here)

- [bannon-hidden-props-catalogue.md](sandbox://workspace/bannon-hidden-props-catalogue.md) — 133 KB, 1,192 lines, full parse of `extract_props.txt` (4,992 files, 821 `Props/` dirs).
- [bannon-hidden-systems-catalogue.md](sandbox://workspace/bannon-hidden-systems-catalogue.md) — 87 KB, 350 lines, 172 table rows (jsfb / UI / clips / modes / music / belts).
- [bannon-hidden-arenas-catalogue.md](sandbox://workspace/bannon-hidden-arenas-catalogue.md) — 45 KB, 287 lines (profiles, PropsSets, textures, `.cak` packs).
- My own parse of `extract_props.txt`: 4,993 lines, **821 `Props/` dirs, 823 `.mcd`, 2,221 `.dds`, 738 `.hkt`, 278 `.jsfb`, 103 `.ycl`** — confirms the props lane's recount (819 real props + 2 meta dirs `PropsData` / `Shared_PropConfigs`).
- Draft wiring in this run: [bannon-wiring-hidden-assets/BANNON_HIDDEN_ASSETS.json](sandbox://workspace/bannon-wiring-hidden-assets/BANNON_HIDDEN_ASSETS.json) (20 top picks + already-converted list + hidden profiles/systems) and [bannon-wiring-hidden-assets/BANNON_HIDDEN_ASSETS.html](sandbox://workspace/bannon-wiring-hidden-assets/BANNON_HIDDEN_ASSETS.html) (draft brick — loader skeleton, skip-missing-never-404 contract).

## Headline counts

| Bucket | Found hidden | Wired as usable (this run) | Still VM-only / blocked |
|---|---|---|---|
| Props (`Props/` dirs, bakedfile01) | **819 real props**, 809 with `.mcd` (422.96 MB), 533 with Havok `.hkt`, 2,221 `.dds` | **13 weapon GLBs already converted** (20.5 MB, in `~/workspace/bannon-weapons-glb/glb/`, NOT in repo yet) + draft registry/brick for 20 top picks | 806 props not yet converted to GLB; 0/819 in any picker, 0/819 as GLB in repo |
| Arena profiles | **37 in picker + 5 more on disk not in it** (HIAC 905, TLC 888, WM20, Colosseum, WM30 has none) + 2 slotless (JCW Lunacy, GM Construct) | Draft: 5 profiles listed in registry, ready to add to the 37-profile JSON | Extraction of their `.cak` geometry; WM20 slot unknown until `unrar` |
| PropsSets | **88 decoded**, only Prop 32 (stairs) censused; 27/88 place no stairs; every other placement unwired, no PropsSet picker exists | — (census data only) | Decode PropsSets to prop ids, or in-game menu check |
| Part slots | **309 distinct part hashes** across the 37 profiles; **103 of 222 part slots empty** (free attachment points) | — | Fill from hidden props |
| Textures | 2K26 kit 56 files / 42 blobs — **4 files never placed** (arena/stadium chairs, 679 KB); 2K19 102 PNGs in repo, **36 on disk here, 0 used in live build** (grey GLBs); 46 mesh names unmapped in texmap | 56 2K26 textures extracted to `bannon-stages-textured/textures-2k26/` + catalogue | Embed step blocked on fresh owner go-ahead (given 2026-11-22 16:52 ET for the stages lane — resume lane `01a7a77b` is running it) |
| `.jsfb` tables | **8 Tier 0 bf02 files (~1.1 MB)**, 0 decoded; **12+6 `.sdb` encrypted, 0 decoded**; only 1 UI `.jsfb` ever parsed (`CAS_Screens.jsfb`, 159,872 B) | — | VM-only decode (`jsfb-walk.js`); Sdb: check sibling SDB lane first |
| UI / menus | **8,073 paths, 83 screens, 96 projects, 29 state machines, 48 main-menu tiles** — 1/83 parsed; 31/48 tiles mapped | — | Parse + wire per screen |
| Clips / moves | **4,779 / 4,829 undecoded** (932 verified moves); **99 landed, 1 live** (chop 4662); 150 baked STUDIO clips, 0 live; paired moves, dive gap, submission gap open | — | VM-only AnimIT decode; wire one move / one proof / one PR |
| Modes / systems (28) | **16 at score 0, 12 at score 1, 0 at score 2** — Wizard, Draft, Watch Show, GhostWriter (22 files, highest-value missing), Stables, MyStats, Director, post effects, Hide/culling, Tutorials, Community Creations, Online, Sdb, Store/DLC, locker codes | — | Append batches A0–A3 first (merged ≠ live is the biggest blocker) |
| Characters | **936 charIds** audited (waves 1+2 merged to web-upgrade); **80 stock GLBs** to texture (queue #359–#367 not re-verified) | — | Texture + decimate to 18k |
| Music / videos / belts | **99 belts, 2.3 GB belt geometry** unextracted; **219 `.bk2` videos (5.45 GB)**; `MusicList.jsfb` 64 KB missing; 75 audio entries in repo | — | Extract bf01/02/03 (VM) |
| `.cak` packs | **8 arena `.cak`s unextracted (~3.36 GB)** — Rev, HIAC, TLC, WM42, WM20, WM30, Colosseum, ERAS; **7 unknown CAKs (95.94 GB, 87.6% of CAK bytes) + 15th Steam CAK (~12 GB)** | — | Aurora CAK Foundry (VM); `unrar`/WinRAR first — all 4 RARv5 packs (ERAS, WM42, WM20, TLC) are unreadable by 7z 23.01 here (`Unsupported Method`, every file). ERAS confirmed truncated (533 MB on disk vs 1,588 MB physical, ~1.06 GB short) — resume with `curl -C -` first. `og-elimination-chamber-fixed.zip` is a 1,652 B HTML doc, not an archive. |
| 2K26 arena shell/stage/tron GLBs beyond ring kit | **0** — nothing exists to wire until a `.cak` is extracted | — | `.cak` extraction |

**Totals: ~819 hidden props + 5 hidden profiles + 16 score-0 systems + 4,779 undecoded clips + 8,073 UI paths + 99 belts + 219 videos + 8 unextracted arena `.cak`s. Wired as usable in this run: 13 weapon GLBs (converted, workspace-only) + a draft registry/brick covering the top 20 props + 5 profiles + top hidden systems. Nothing new was merged to the repo in this run — no branch/PR was opened here; the wiring is draft, the conversions are VM-only.**

## 1. Props — 819 hidden, by category

From the props catalogue (name-based classification + overrides; spot-check each GLB after conversion — e.g. `4313_Motorcycle_Chair`, `6093_Turn_Table` are name traps; `.mcd` size is a file-size proxy, not tri counts — run `measure_glb.py` after conversion):

| Category | n | `.mcd` total | Usable as |
|---|---:|---|---|
| entrance / costume | 242 | 85.04 MB | Entrance props, attire pieces, masks/hats/jackets/towels (Story Mode + Create-A-Superstar dressing) |
| backstage dressing | 151 | 51.32 MB | Backstage / Island / Story Mode dressing (vending machines, laptop, contract, stretcher, urn, Slammy, belt stands) |
| weapon | 149 | 50.65 MB | Weapons (see §2; 13 already GLB) |
| arena furniture | 88 | 78.05 MB | Arena pieces: seats, tables, barricades, light rigs, pyro, thrones, balloon arches |
| vehicle | 59 | 82.26 MB | Entrance/backstage vehicles (SUV, ambulance, Audi, Eddie convertible, bike, ATV, truck, tank, sedan parts) |
| food / drink / misc | 38 | 3.07 MB | Backstage dressing (bottles, cans, pancakes, cereal, money) |
| cage / structure | 32 | 58.09 MB | Cages — see §3 |
| crowd / signage | 19 | 4.95 MB | Crowd signs, placards, flags, banners |
| ring piece | 14 | 1.90 MB | Ring pieces (turnbuckle covers, collision meshes, Tag Rope) |
| unknown | 27 | 7.60 MB | Dev/test meshes, collision meshes, Island/Orion quest markers (`9226 Mercy` / `9227 Abby`, ~1.9/1.4 MB, unidentified) |

**Hidden flag caveat (from the props lane, stated prominently):** no PropsSets prop-id list was in the workspace to check against, and 128 is the number of prop *placement points*, not the library size. So the flag is provisional: **800/819 are "hidden"** (not in any creator list in hand); only **19 are "creator-known"** (stairs 0032–0034, announce tables 0006/0007/4400/4407–4409, ring bell 0003, stock weapons 0004/0005/0011/0020/0021/0046/0088/0102/0161, per prior lanes). A "hidden" prop may still appear in the in-game creator library — the exact library needs the 88 PropsSets decoded to prop ids or an in-game menu check.
**12 props have no `.mcd`:** 4 HIAC collision-only parts (0193/0194/0199/0200, `.hkt`+config only), 4 reskin-only variants (4044/4132/4225/4327 `_RS_Shimmering_Mitochondria`), `0170_table` (config-only dup of 0005), `2974_Naomi_Jacket` (21.96 MB Alembic cloth, no `.mcd`).

### Top 30 hidden props (all hidden; `.mcd` sizes)

1. `6058_Arena_Seats` — 45.59 MB, 34 tex — whole seating bowl + VIP/ad/EXIT dressing; needs heavy decimation. **Cheapest win: chairs are loaded but never placed — wiring them into the crowd layout gives the stadium bowls seating.**
2. `6312_Elimination_Chamber2017` — 12.38 MB, 22 tex — biggest cage mesh.
3. `2067_Hell_in_the_Cell_Rust` — 9.23 MB (pick one HIAC of 2065/2066/2067).
4. `2754_Goldberg_Backstage` — 7.70 MB, 59 tex — an entire backstage room in one prop.
5. `9361_Truck_316` — 24.21 MB (2 `.mcd`s), `.hkt` — Stone Cold's truck.
6. `9301_M4_Tank` — 4.33 MB, 10 tex, `.hkt`.
7. `2080_Wargames_Cage` — 3.08 MB, 11 tex — Tower-roof finale structure, do not build from scratch.
8. `2511_Elimination_Chamber` — 1.80 MB (light Chamber option).
9. `2064_Real_size_Steel_Cage` — 2.19 MB — the cage-match source.
10. `9288_Large_Cage` — 2.98 MB, 12 tex, `.hkt`.
11. `9234_Balloon_Arch` — 5.04 MB.
12. `6454_Ambulance` — 3.34 MB, 11 tex, `.hkt`.
13. `2501_Eddie_Guerrero_Convertible` — 3.35 MB, 8 tex, `.hkt` (2502/2503 are same-mesh variants — ship one).
14. `9437_Time_Bomb` — 3.22 MB, emissive screen textures.
15. `6315_Chamber2017_Game` — 4.25 MB, 14 tex.
16. `9435_Shark_Cage` — 283 KB, `.hkt`.
17. `6030_Austin_GlassWall` — 1.31 MB.
18. `2925_SM_Entrance_Lift` — 140 KB.
19. `2926_BL_Platform` — 21 KB.
20. `9271_Light_Rig` (+ 9289/9250/9251/9282 light kit).
21. `9108_Pyro_Cannon` (+ 6009/6070/6041/6050 pyro).
22. `9343_Throne` (+ 9365).
23. `9350_Arcade_Machine` (+ 9386) — Bannon Arcade dressing.
24. `6056_Wacky_Tube_Men_Tall` (tall+low, ×2 id ranges).
25. `9363_Crowd_Sign` (+ 6090/9354).
26. `0049_Vending_Machine` (+ 0050/9403/9351).
27. `2141_Stretcher`.
28. `2155_urn` (+ broken pieces 9391–9394, 9398 openable).
29. `9438_Title_Belt_Pedestal` (+ 9232/9264/9368).
30. `9310_Elevator` (+ 9468/9465 doors).

Full top-150 table (all 32 cages + all 14 ring pieces + top 38 furniture + 22 vehicles + 18 backstage + all 19 signage + 7 largest unconverted weapons) and the full 819-prop catalogue are in the props catalogue file §3–§4, each row with dir, `.mcd` size, texture count, `.hkt`, usable-how, and wire-up step. Per-arena hidden-prop mapping (Labyrinth, Masterpiece, Tower Roof, Citadel, Gallery, Noise, Temple, Administration, Sanctuary, Heaven/Mainland, Level 99) is in its §7. 21 vehicle-part dirs (Sedan/SedanAlt doors/hoods/trunks/glass, Ambulance doors/lights) are parts of base vehicles, listed in §4, not in the top 150.

## 2. Weapons — 149 hidden, 13 already GLB

- 149 weapon-class props in `Props/` (50.65 MB `.mcd` total). 13 already converted to GLB, verified, in `~/workspace/bannon-weapons-glb/glb/` (20.5 MB): 0005 table, 0046 safety cone, 4112 kendo stick, 4124 icepick, 4125 clown shoe, 4128 crowbar, 4328 RR chair, 4412 large door, 6333 guitar, 7962 microphone, 9299 casket, 9426 thumbtack, 9431 thumbtacks pouch. Still to do for those 13: `.dds` → WebP, `.hkt` → Rapier collider rebuild, decimation (safety cone + large door are each ~23% of the 617k-tri live budget — cone 142,433 tris, door 146,073 tris, un-decimated/untextured as converted).
- Stock weapons (chair/table/ladder/kendo/sledgehammer/bat/barbwire bat/shovel/steel steps/announce desk/crate/box) extract from bakedfiles — do not remodel.
- Wire-up: `BANNON_WEAPONS_2K26.html` (draft brick in `bannon-wiring-weapons-cages-mitb/`) + Rapier rebuild; loader skips missing GLBs with a warning, never a 404.

## 3. Cages / structures — 32 hidden, the match-type hardware

All 32 cage/structure props are in the props catalogue top 150. The big ones: `6312_Elimination_Chamber2017` (12.38 MB), `2067_Hell_in_the_Cell_Rust` (9.23 MB; also 2065 classic, 2066), `2080_Wargames_Cage` (3.08 MB), `2511_Elimination_Chamber` (1.80 MB), `2064_Real_size_Steel_Cage` (2.19 MB), `9288_Large_Cage` (2.98 MB), `6315_Chamber2017_Game` (4.25 MB), `6316_Chamber2017_Pod` (8 files), `2818_Elimination_Chamber_with_stair` (17 files), `9435_Shark_Cage`, `9284/9285_Small_Cage`, plus HIAC collision-only parts 0193/0194/0199/0200 (`.hkt` only — no mesh, do not ship as geometry).
Wire-up: `BANNON_CAGES.html` (draft brick) — colliders GLB-derived at load; `chamberStart()` refuses without decoded `EntranceInterval` (pending Tier 0 `MatchCreatorTables.jsfb`).
**Owner correction (2026-11-22) — cage matches do NOT belong to a brand's arena:** any brand can have Chamber/HIAC/cage matches, at any arena, at random or during PPVs. Exception: UFC-type show always in the octagon, and a Pride-style one that fights like Pride. Do NOT assign cages to brands.
**Latest owner decision (from MEMORY.md, added 2026-11-22):** gap-list item 5 APPROVED — JCW Lunacy → NETFED, GM Construct → PROVING GROUND, Nuketown → SANDLOT — yes, do those, but NOT paying for them (Nuketown is paid $10/mo Patreon — free-only, closest free equivalent). Sources traced: GM Construct + JCW Lunacy are community 2K26 mod packs (not WWE, not books); Nuketown is a paid community mod arena; NetFed + Sandlot are Bannon's own brands; the arrows were Bannon's own parallel-mapping table (`bannon-branded-rings-rebrand.md` §4.2), not a WWE/book file. (This supersedes the earlier "drop them, they have no meaning" note — the owner has now approved the three assignments, free-only.)

## 4. Arena profiles — 5 hidden, plus empty slots to fill

- The 37-profile picker JSON is the creator's whole universe. Not in it, on disk in `~/workspace/bannon-mods/`:
  - **Hell in a Cell 2009** (`RedWolf_5_HIAC09.arenaprofile`, 509 B, true ZIP) — slot **905**, only profile anywhere with `ATTITUDE ERA SCRATCH LOGO`, part_slots use the Chamber 183xx family.
  - **TLC 2009** (`TLC 2009_888.arenaprofile`, 550 B, RAR5) — slot **888**, PPV / LARGE VENUE; its `.propsprofile` (2,726 B) is the only placed-prop data in hand for any mod arena — not re-readable on this VM (RAR5 blocker).
  - **WrestleMania 20** (`Wrestlemania_20_BITW.arenaprofile`, 490 B, RAR5) — slot, template, show, logo all unknown until `unrar` on the VM.
  - **Colosseum** (64-field format) — **most buildable hidden arena**: true ZIP, README with install steps, only non-wrestling shell in hand (sand floor, travertine stands, torches, emperor's box, baked lighting). Needs only a slot + extraction.
  - **WM30** — has **no `.arenaprofile` at all**.
- 2 more in the 37 are slotless / un-installable as-is: JCW Lunacy, GM Construct.
- **103 of 222 part slots are empty** across the 37 profiles — free attachment points for hidden props.
- PropsSets: 88 decoded (repo-only file); only Prop 32 stairs censused — 28/88 place two stairs at (+304.4, 0, ±304.4) cm, 27/88 place no stairs at all; every other placement unwired, no PropsSet picker exists.
- `.cak` packs (all 8 unextracted, ~3.36 GB): Rev Chamber 532.8 MB, HIAC 75.6 MB, TLC 149.0 MB, WM42 239.2 MB, WM20 94.0 MB, WM30 23.2 MB, Colosseum 277.7 MB, ERAS (truncated — resume ~1.06 GB left). Plus 1 stub (LIGHTTUBE, 1,275 B) + 1 dead HTML file posing as a zip. **0** 2K26 arena shell/stage/tron GLBs beyond the ring kit.
- Wire-up per profile: add to the 37-profile JSON → extract its `.cak` (Aurora, VM; `unrar` first for RARv5) → YOBJ→GLB → re-skin to Bannon canon → picker entry → both deploy lists → branch → PR.

## 5. Hidden systems — the biggest unlocks are not props

From the systems catalogue (172 rows; full per-item what/where/usable-how/wire-up in that file):

1. **Tier 0 is the cheapest unlock in the program** — 8 bf02 files (~1.1 MB, already extracted on the VM): `UniverseData.jsfb` 238 KB, `EntranceListData.jsfb` 375 KB, `MatchCreatorTables.jsfb` 73 KB (per-type rule values for all 33 match types), `TeamsTable.jsfb` 14 KB, `stars.jsfb` 59 KB, plus Tron/Victory/CharProfile. Walker is PR #197 `jsfb-walk.js`; Batch A1 cannot run in this workspace (inputs + walker lib are VM-only).
2. **Merged ≠ live is the biggest blocker** — show/mode PRs #169/#170/#174/#178/#186/#188/#196 plus #352/#356/#369/#371/#372/#374/#375/#376/#384/#385 are merged to `muse/web-upgrade` (head `3e65f2a`, ~20 merges ahead of main `eb352e4`) but **none appended** to `BANNON_v150.html`; only the ring kit (#351) + chop (#353) are live. Append batches A0–A3 are the first work that moves live % off 0%.
3. **Sdb blocks every name** — 12+6 Orion `.sdb` encrypted, 0 decoded: 5,596 TBD + 887 unnamed move records, all belt/UI/entrance names, all Island dialogue words. Check the sibling SDB lane first; PR #385's "247 slots unmasked" is a name-join, **not** "Sdb decoded".
4. **Island is the most-decoded system, still blocked** — 408 `.jsfb` decoded (registries 12/12, OrionRewards 861 rows, 5 quest-reward superstars 1465–1469 named), but `Story_*.jsfb` ×16, Ranks/Towers/Events/Badges and `Subtitle_Orion.jsfb` have NO SOURCE anywhere.
5. **GhostWriter (22 files) is the highest-value missing system**; Wizard/Draft/Watch Show, Stables, MyStats, Director, post effects, Hide/culling, Tutorials, Community Creations, Online, Store/DLC, locker codes are all at score 0.
6. **Clips:** 4,779/4,829 undecoded; 99 landed, 1 live; 150 baked STUDIO clips, 0 live.
7. **Belts/music/video:** 99 belts (2.3 GB geometry unextracted in bf01/02/03), 219 `.bk2` videos (5.45 GB), `MusicList.jsfb` 64 KB missing.
8. **Extraction ceiling:** 7 unknown CAKs (95.94 GB, 87.6% of CAK bytes) + 15th Steam CAK (~12 GB); whole game mapped 38.5% / extracted ≤1.8% / decoded ≤0.2% (v1.06, stale — understated after #352/#356/#384/#385).

Caveats from the systems lane: clip count 97 landed (plan docs at `eb352e4`) vs **99 JSONs** verified-live on `web-upgrade` @ `3e65f2ab` — use 99, do not add 169 + 99. Branding: 97 vs **127 PNGs** on disk — use 127. `selection-all-verified.json` was not found at its cited path on `3e65f2ab`; #384 contents and #385's join were not re-read; append status on `web-upgrade` was never verified (search index pinned to main). No new extraction, code change, or live GitHub re-check was done in that lane; PR states are as recorded in the sources.

## 6. How to wire it up — the standard path (draft, not yet run)

Per use type, from the props catalogue §6 + the draft registry:

1. **Arena / show prop:** extract `.cak` (Aurora, VM; `unrar` first for RARv5) → `.mcd` → GLB via `tools/mcd2glb/mcd.py` → `measure_glb.py` (tri budget — decimate: rope 4,064→400/span, barricade 48,448→8,000 pattern; safety cone / large door each ~23% of the 617k budget, decimate first) → `.dds` → WebP (max 1024 on phone, 2048 desktop) → `.hkt` → Rapier collider rebuild (never ship Havok) → register in `BANNON_HIDDEN_ASSETS.json` → picker entry in `arena_parts_2k.ts` / `ArenaCustomizer.tsx` (raise cap 20 → 128 prop points, 2K26 parity; today the web creator offers 6 stage kinds only) → add GLB dir to **BOTH** deploy lists (`build_deploy_tree.py` WHOLE_DIRS + `bundle_apk_assets.cjs`) or it 404s on phone/APK → branch → PR, CHECKPOINT first → `phone_play` census on the hosted build.
2. **Weapon:** same conversion, then `BANNON_WEAPONS_2K26.html` + Rapier collider; loader skips missing GLBs with a warning, never a 404.
3. **Cage:** same conversion, then `BANNON_CAGES.html`; colliders GLB-derived at load.
4. **Entrance / costume prop:** GLB → Create-A-Superstar / entrance dressing; masks/hats/jackets are attire pieces on the same rig.
5. **Backstage / Island / Story Mode dressing:** GLB → backstage set / Island shop/booth/landmark (`9374–9378` are Island quest markers: AvailQuest, UnDiscoveredQuest, Landmark, Shop, MyBooth — wire to Island mode, not the arena picker).
6. **System / UI / clip / mode:** decode (Tier 0 first, VM-only) → append bricks (`append_bricks.py` / `append_bricks_modes.py` / `append_bricks_creation.py`) → deploy-tree check in BOTH lists → fresh `phone_play` census + `report.json`.
7. **Profile:** add to the 37-profile JSON → extract `.cak` → YOBJ→GLB → re-skin to Bannon canon → picker entry.

**Never extract a `.cak` into `/tmp`** — it is a 512 MB tmpfs here; two copies briefly filled it in the arenas lane (both deleted). Use the VM disk. **Never show a grey/untextured render as finished** — texture first (2K26 embedded textures, 2K19 texmap PNGs, TNA TIMs, Def Jam GS textures).

## 7. Best finds (top 10, ranked by lift)

1. **Tier 0 bf02 decodes** (~1.1 MB) — unlocks up to +5 systems at score 2; cheapest unlock in the program.
2. **The append (A0–A3)** — everything merged to web-upgrade but not in `BANNON_v150.html`; first work that moves live % off 0%.
3. **Colosseum arena** — most buildable hidden arena; true ZIP + README, only non-wrestling shell in hand.
4. **`6058_Arena_Seats`** — whole seating bowl; wiring the never-placed chairs into the crowd layout gives the stadium bowls seating.
5. **`2080_Wargames_Cage` + `6312_Elimination_Chamber2017` + HIAC** — the cage-match hardware, already in the files; do not build from scratch.
6. **`2754_Goldberg_Backstage`** — an entire backstage room in one prop.
7. **GhostWriter (22 files)** — highest-value missing system.
8. **Sdb** — blocks every name; unblocks belts, UI, entrances, Island dialogue.
9. **99 belts / 2.3 GB belt geometry + 219 `.bk2` videos (5.45 GB)** — the biggest unextracted content mass after the unknown CAKs.
10. **Island quest markers `9374–9378` + medallions `9442–9445` + tarot cards `9446/9479–9485`** — Island mode dressing already in the Props catalogue, wire to Island, not the arena picker.

## 8. Still blocked / VM-only — exact next steps

1. `.cak` extraction (Aurora; `unrar` first; ERAS resume ~1.06 GB) — VM-only.
2. Tier 0 decode (Batch A1) — VM-only.
3. `.mcd` → GLB batch for the 806 unconverted props — VM-only (13 weapons done in workspace; the rest need the VM run + `measure_glb.py`).
4. Sdb — check sibling SDB lane first, then VM crack or community-decrypted copy.
5. Append + `phone_play` census — VM / hosted build.
6. GLB/binary git pushes (weapons, rings PR #389, TNA pieces) — VM git push; text push cannot carry binaries.
7. 2K19 texture embed — resume lane running (owner go-ahead 2026-11-22 16:52 ET).
8. PropsSets decode to prop ids — needs the 88 PropsSets file from the repo, or an in-game menu check, to confirm exactly which of the 800 "hidden" props are truly absent from 2K26's creator library.
