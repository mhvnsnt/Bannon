# Bannon — Real 2K26 files still locked + phone/PWA budget per file

Date: 2026-11-22. Owner direction: 100% of 2K26, level straight from the 2K26 files.
Scope: **only real 2K26 files**. Nothing here is claimed extracted when it is not.
"No listing" means exactly that — the inside of a `.cak` has not been seen on Linux.

Sources read for this file:
`bannon-hidden-assets-unhidden.md` §8, `bannon-cak-extracted-report.md`,
`bannon-unblock-everything.md`, `bannon-2k-quality-phone-pwa.md` §4,
plus `bannon-hidden-props-catalogue.md`, `bannon-hidden-arenas-catalogue.md`,
`bannon-hidden-systems-catalogue.md`, `bannon-cak-extracted/registry.json`,
`bannon-list6-sketchfab-eras-chamber-done.md` (ERAS verification).

## Corrections applied (do not use the old claims)

- **ERAS is COMPLETE, not truncated.** `eras-2k26-b4g.zip` (actually RAR5) resumed
  `curl -C -` from 533,102,592 B to exactly **1,588,452,459 B**,
  sha256 `b7117bcf8ad950df979162891ccb79ae43a6e21215cf15020c8f8b391070fb04`,
  `unrar t` All OK, 26 entries incl. `ERAS.cak` 1,971,545,607 B uncompressed.
  Re-verified on disk this run: file is 1,588,452,459 B, sha256 matches.
  The 24 `.arenaprofile` files + `.sharesdb` are extracted to
  `~/workspace/bannon-mods/extracted/eras-2k26-b4g/`. **The `ERAS.cak` inside is
  still unextracted** — that is Aurora/Windows work (§1). The old
  "~1.06 GB short / truncated" claim is superseded.
- **806 vs 796 props — both numbers, reconciled.** 819 real props, 809 with `.mcd`,
  13 converted to GLB. So **806 props have no GLB at all**, of which **796 have a
  `.mcd` waiting to convert** (809 − 13). The other 10 of the 806 have no `.mcd`
  (see §4d). Do not quote either number without the other.
- **Clips landed: 99, not 97.** 99 JSONs, 71,130,093 B, verified on `muse/web-upgrade`
  @ `3e65f2ab`; only 1 live (chop 4662). Do not add 169 + 99.
- **819 vs 821 props:** 819 real props + 2 meta dirs (`PropsData`, `Shared_PropConfigs`)
  = 821 `Props/` dirs in the bakedfile01 listing. Use 819 for real props.
- **OG Elimination Chamber pack is dead** (1,652 B HTML 404 page, re-checked).
  Replacement in hand: Rev Free Pack includes Elimination Chamber 2026 (§1).

## 0. The one tool that unlocks almost everything

**Aurora CAK Foundry v1.7.5** — free, Windows-only. No Linux tool can list or
open an FDIR (`09 09 00 81`) or RVFREE01 payload: `7z` cannot open them,
payload entropy ≈7.95 bits/byte, only legible string is
`Created Using ArenaFX addon`. QuickBMS is **not** a substitute — no
FDIR/RVFREE01 BMS script exists.
- **Blocker 1:** the official GitHub release URL returns **HTTP 404** (verified
  2026-11-22). Source now: Patreon post
  `patreon.com/dgranletmwo/posts/aurora-cak-v1-7-168370678`, SHA-256 `9616EFF6…`
  (per post, unverified — no file in hand), Discord `discord.gg/pBuHF4mugQ`.
- **Blocker 2:** Aurora needs **Oodle from the owner's own 2K26 install**
  (game is 142 GB per SteamDB). No 2K26 install / Oodle DLL is in hand here.
- **Blocker 3:** needs a **Windows host**. Azure B2s Windows $0.0496/hr
  (~$36/mo left on; a few dollars for a weekend), B2ms $0.0912/hr, B4ms $0.182/hr.
  "Oracle Always Free Windows" does not exist — Oracle Windows licence is
  $0.092/OCPU-hr ($67.16/mo/OCPU). Wine 9.0 uninstalled/unproven — not the plan.
- **Unblocks it:** owner fetches Aurora from Patreon/Discord + verifies SHA,
  and provides a Windows host + 2K26 install (or its Oodle DLL). Do not buy
  2K26 again if the owner already owns it on Steam/PC.
- **Never extract a `.cak` into `/tmp`** — 512 MB tmpfs; two copies filled it
  in the arenas lane. Use the VM disk. VM disk was at 100% / 3.6 MB free on
  2026-11-20 — check disk before any pull.

---

## 1. Locked arena `.cak` files — the full table

9 `.cak` files on disk in `~/workspace/bannon-cak-extracted/` (+ ERAS inside its
archive). 8 are arena packs; LIGHTTUBE is a 1,275 B props-hook stub, not an arena.
Arena `.cak` total ≈ **3.36 GB** (1,391,560,722 B for the 8 extracted packs
incl. the stub, + 1,971,545,607 B ERAS.cak uncompressed inside its archive).
**0 of 9 have had their internals listed or extracted. 0 arena shell / stage /
ramp / tron GLBs exist from any of them.**

| # | `.cak` file | Size (B) | sha256 | Magic | Arena / profile(s) | Source pack (archive) | Extraction step | Blocker | What unblocks it |
|---|---|---|---|---|---|---|---|---|---|
| 1 | `Rev_Free_Pack_2026.cak` | 532,799,912 | `2afcbb7687a8cd7f82326c8dc81d536b66c1c140506872202076cdef3a46e4a0` | RVFREE01 v1 | Elimination Chamber 2026 (slot 183), Raw 2026 MSG (188) / NG (186) / RTW (181), SmackDown 2026 MSG (189) / NG (187) / RTW (182) — 7 profiles, all in hand | `arenas-free-pack-1-rev.zip` 533,574,431 B, true ZIP, extracted | Aurora CAK Foundry on Windows → list → extract arena geometry/textures/lighting/props → YOBJ→GLB → re-skin to Bannon canon → picker entry | FDIR/RVFREE01 opaque on Linux; Rev container is proprietary, not FDIR; Aurora release URL 404; needs Oodle from owner's 2K26 install + Windows host | Owner: Aurora binary (Patreon/Discord, verify SHA `9616EFF6…`) + Windows host + 2K26 install/Oodle |
| 2 | `fbx_Colosseum_Flat.cak` | 277,716,278 | `601a1cfb08427cb5d5ce10e9bafa355c86aed6f37b02add599532e735bb20843` | FDIR `09 09 00 81` | THE COLOSSEUM — 2 byte-identical profiles (598 B each, same sha256; `...USEIFNORMALONEISBROKEN` is a spare, not a different arena). Most buildable hidden arena: true ZIP + README, sand floor, travertine stands, torches, emperor's box, baked lighting | `the-colosseum-xeno.zip` 262,617,017 B, true ZIP, extracted | Aurora → extract → YOBJ→GLB → slot + re-skin. Install in-game: drop `.cak` in `WWE 2K26\mods` (exact name), import profile in TRIBUTE, BakeMe-bake; ArenaShare installs must restore stock `gamejptclconfig.jsfb` fire-effect list or game can crash on arena load | Same Aurora/Oodle/Windows blocker as #1. No internal file list exists | Same as #1. First in the owner-approved order (Colosseum first) |
| 3 | `WRESTLEMANIA_42_MF.cak` | 239,209,480 | `17d6440374fde5a81c7c2cda9d587feccb7c2f0f23d804e5197454800a656378` | FDIR `09 09 00 81` | WrestleMania 42 (MetLife) — 4 profiles, slots 990 Sat Afternoon, 991 Sat Night, 992 Sun Night, 993 Sun Afternoon. Night profiles (991/992, 431/433 B) reference the matching day profile — variants, not standalone arenas | `wrestlemania-42-heisenfick.zip` 214,167,658 B, **RAR5** (unrar 7.00; 7z 23.01 `Unsupported Method`) | Aurora → extract → YOBJ→GLB → re-skin. README: **new SDB hashes must be created when installing** — TRIBUTE/SDB step after extraction | Same Aurora blocker + SDB-hash step | Same as #1 + SDB hash creation in TRIBUTE on install |
| 4 | `TLC2009_SEs.cak` | 148,970,023 | `cd7506adbce7282c1cf6c38fa2223c9cccfae0296a3a779b0de89d367d3e66e1` | FDIR `09 09 00 81` | TLC 2009 — slot **888**, PPV / LARGE VENUE, MIKE ROME. `TLC2009.propsprofile` (2,726 B) in hand: **45 prop placements** (prop types 4×16, 5×3, 11×26; prop-set ids 15001×23, 15010×22) with X/Y/Z — the only placed-prop data in hand for any mod arena | `tlc-2009-ses.zip` 126,555,759 B, **RAR5** (unrar; 7z fails) | Aurora → extract → YOBJ→GLB → re-skin; wire the 45 `.propsprofile` placements | Same Aurora blocker | Same as #1 |
| 5 | `BITW_WM20.cak` | 94,008,179 | `57542f1de7d1788f3a63561bb803e76cbd1530f7f5b35a3b384700091c084adf` | FDIR `09 09 00 81` | WrestleMania 20 (BITW, FIXED) — slot **4**, WRESTLEMANIA / LARGE VENUE, MIKE ROME. `Old_WWElogo_Cover.propmaps` in `Arena Props/` | `wrestlemania-20.zip` 89,482,457 B, **RAR5** (unrar; 7z fails) | Aurora → extract → YOBJ→GLB → re-skin. Slot/template/show/logo all in the profile (490 B) — readable once extracted from RAR5, which is done | Same Aurora blocker | Same as #1 |
| 6 | `RedWolf_5_HIAC09.cak` | 75,634,723 | `4862e705315e49131e2e7145c69b8d7c40755bf6c9fff85d2c45fc751a6279c5` | FDIR `09 09 00 81` | Hell in a Cell 2009 — slot **905**, PPV, MIKE ROME. Only profile anywhere with `ATTITUDE ERA SCRATCH LOGO`; part_slots use the Chamber 183xx family. Havok texture markers (`hkxTextureInplace`, `hkxTextureFile`) visible in strings | `hell-in-a-cell-2009.zip` 74,731,344 B, true ZIP, extracted | Aurora → extract → YOBJ→GLB → re-skin | Same Aurora blocker | Same as #1 |
| 7 | `RedWolf_1_WrestleMania30.cak` | 23,220,852 | `5c15b5870a0df9cf350c5d9e18ab33313d45dce8c618cb89ea1377d6ee36240c` | FDIR `09 09 00 81` | WrestleMania 30 — **NO `.arenaprofile` shipped in this pack**. One `LED_Arena_010_e` string visible. Cannot be imported into TRIBUTE until a profile is found or made | `wrestlemania-30.zip` 23,156,666 B, true ZIP, extracted | Aurora → extract → YOBJ→GLB → **find/make a profile first** → re-skin | Same Aurora blocker + missing profile | Same as #1 + a profile for WM30 (find in community packs or author one; slot unknown) |
| 8 | `ERAS.cak` (inside `eras-2k26-b4g.zip`, RAR5) | 1,971,545,607 uncompressed; archive 1,588,452,459 B | archive sha256 `b7117bcf8ad950df979162891ccb79ae43a6e21215cf15020c8f8b391070fb04` | (not yet read — `.cak` verified by `unrar t` All OK, header not re-read in this run) | ERAS 26 V4 (B4G.TV) — **24 profiles, slots 801–824** (see §2). 24 `.arenaprofile` files + `ERAS '26 V4_20260705.sharesdb` already extracted and readable | `eras-2k26-b4g.zip` 1,588,452,459 B, RAR5, `unrar t` All OK, 26 entries | Aurora → extract → YOBJ→GLB per arena (24 arenas) → re-skin | Same Aurora blocker. Archive itself is **no longer** blocked (resume complete — see Corrections) | Same as #1 |
| 9 | `LIGHTTUBE.cak` | 1,275 | `cd75727f851aa9375e9823e1dd9208d0dcf78d87f0168fc95e4cd993fd1df59c` | FDIR `09 09 00 81` | Simple Light Tube Deathmatch propset (WildJumbo2K) — **stub, not an arena**: only a props hook. Ships `PropsPositions.jsfb` (2,360 B) + `PropsSet_ExtremeRules.jsfb` (32 B) | `light-tube-deathmatch-propset.zip` 5,325 B, true ZIP, extracted | In-game install, not Aurora-first: move `.cak` to mods, copy BakeMe `Environment/...` files into own BakeMe folder (back up first), load an Extreme Rules match. PropsSet file can be renamed to another match type (e.g. `PropsSet_IQuit.jsfb`) | Tiny by design; still needs the Windows/game install to use | Windows game install + TRIBUTE/BakeMe; no Aurora extraction needed for the hook itself |

Owner-approved extraction order (from the phone-PWA doc §5): Rev Chamber first,
then HIAC → TLC → WM42/20/30 → Colosseum → ERAS. The CAK report's go-ahead
says Colosseum first. The two orders conflict — owner to confirm; either way
all 8 wait on the same Aurora/Oodle/Windows unblock.

Also in the Rev pack, inventoried only, never executed: `revap_plug_free.asi`
+ `revap_plug_free.dlp` (PE32+ x86-64 DLLs, Discovery Hook / PWM Hook variants,
34,816 B each) — Windows-only plugins for the game install, not extractable
content. And `Rev_0501_Amblance.propmaps` (128 B): prop **0501 does not exist**
in the bakedfile01 Props/ listing — a mod-added ambulance prop; placement map
readable only as binary `.propmaps`.

## 2. ERAS 26 V4 — the 24 profiles (extracted, readable; geometry still locked in ERAS.cak)

Archive: `~/workspace/bannon-mods/eras-2k26-b4g.zip`, 1,588,452,459 B,
sha256 `b7117bcf8ad950df979162891ccb79ae43a6e21215cf15020c8f8b391070fb04`.
Extracted profiles: `~/workspace/bannon-mods/extracted/eras-2k26-b4g/ERAS 26 V4/Arena Profiles/`
+ `ERAS '26 V4_20260705.sharesdb`.

| Slot | Arena | Slot | Arena |
|---|---|---|---|
| 801 | WrestleMania 1 | 813 | NWA on TBS |
| 802 | WrestleMania 2 | 814 | WCW Saturday Night 94 |
| 803 | WrestleMania 3 | 815 | WCW Saturday Night 95 |
| 804 | WrestleMania 4 | 816 | WCW MGM |
| 805 | WrestleMania 5 | 817 | WCW Bash at the Beach 95 |
| 806 | WrestleMania 6 | 818 | WCW World War 3 |
| 807 | WrestleMania 7 | 819 | WCW Halloween Havoc 98 |
| 808 | WrestleMania 8 | 820 | WCW Halloween Havoc 99 |
| 809 | WrestleMania 9 | 821 | WCW Starrcade 93 |
| 810 | WrestleMania 10 | 822 | Raw 93 |
| 811 | WrestleMania 11 | 823 | Boston Garden 88 |
| 812 | WrestleMania 12 | 824 | Collision in Korea 95 |

All 24 profiles are **extracted and readable** (`ProfileStart,801,…`).
All 24 arenas' **geometry is still locked inside `ERAS.cak`** (§1 #8).
Do not claim any ERAS arena is extracted.

## 3. The extraction ceiling — 7 unknown CAKs + 15th Steam CAK (contents unknown)

| Source | Size | What is known | Extraction step | Blocker / unblock |
|---|---|---|---|---|
| 7 unknown CAKs: `bf51 / bf56 / bf57 / bf60 / bf61 / bf80 / bf100` | **95.94 GB stored, 87.6% of all CAK stored bytes** | Not even catalogued; contents unknown. Community identification (PortIT `CakeSource.cs`): bf51/bf80 high-res textures, bf61/bf100 smaller textures (bf100 updates bf61); bf56/57/60 fully unknown | Disk relief first (13–22 GB free per CAK, one at a time) → `unarc` path (proven — bf03 pulled in 17 min 2026-11-20; `unarc` is not on PATH at present — locate or reinstall) → TOC-read (`tools/2k26-coverage/catcak.js`) → delete the CAK → next. Community CAK readers only (Aurora CAK Foundry, BakeIT.Core) — no hand-rolled CAK parsing | VM disk was 100% / 3.6 MB free 2026-11-20 — check disk before any pull. Aurora CAK Foundry itself is **not in hand here** (`~/workspace/bannon-sdks/modding-tools/aurora-cak-foundry/` is an empty dir). Owner: disk + Aurora + Windows/Oodle as §0 |
| 15th Steam CAK | **~12 GB**, number and contents not public | Arrived in a post-v1.06 patch (SteamDB depot 3717071, manifest 25 Aug 2026: 15 CAKs / 113.90 GiB, 95 `.pck` / 27.16 GiB, 142.03 GiB total vs v1.06's 14 CAKs / 90 `.pck` / 128.35 GiB) | Map it with the 7 unknown CAKs above | Same as above; all whole-game percentages are v1.06 |
| `bakedfile01.cak` (bf01) | (size not re-stated in sources read; part of the 14-CAK v1.06 set) | **Listing in hand only**: `extract_props.txt` — 4,992 files, 821 `Props/` dirs, 823 `.mcd`, 2,221 `.dds`, 738 `.hkt`, 278 `.jsfb`, 103 `.ycl`. The only 2K26 arena geometry in hand is the 17-file ring kit from bf01 (~30 MB). No 2K26 arena shell/stage/ramp/tron GLB exists anywhere | Aurora (bf01) → per-file `.mcd` → GLB (see §4). Stock 2K26 arena shells/stages live in bf01 + bf51/56/57/60/61/80/100 — part_hash → part-name resolution still open (do not invent hashes) | VM-only: no `.mcd` files in this workspace; converter is repo-only. Owner: VM SSH path (see §7) |
| bf02 / bf03 (+ bf50) | — | bf02: Tier 0 `.jsfb` tables (8 files, ~1.1 MB, already extracted on VM — see §5); bf03: belts geometry (see §5). PR #356 (bf02+bf50) in flight | `unarc` / Aurora per CAK | Same VM/Aurora blockers |
| Whole game (v1.06, stale) | — | Mapped 38.5%, extracted ≤1.8%, decoded ≤0.2% — understated after PRs #352/#356/#384/#385, but no fresher whole-game count exists | — | — |

## 4. Hidden props — 806 unconverted, `.mcd`-only on the VM

Source: bakedfile01 `Props/` listing (`extract_props.txt`, 4,992 files).
**819 real props, 809 with `.mcd` (422.96 MB total), 533 with Havok `.hkt`,
2,221 `.dds` (~3.4 GB across the catalogue), 254 with PropConfig `.jsfb`.**
**0/819 in any picker, 0/819 as GLB in the repo. 13 converted (workspace only,
§4c). 806 unconverted.**

Common chain for every prop (VM-only — no `.mcd` is converted in this workspace):
`python3 tools/mcd2glb/mcd.py <file>.mcd -o <file>.glb`
(use `mcd2glb_dup.py` — the stock tool silently drops dup-named meshes; it
dropped the casket's 45k-tri main mesh) → `tools/scale/measure_glb.py`
(tri count + dimensions — `.mcd` size is a file-size proxy, **not** tri counts)
→ `.dds` → WebP (texconv / ToFromDDS; convert per prop, not in bulk)
→ `.hkt` → **Rapier collider rebuild (never ship Havok)**
→ PropConfig decode with `tools/2k26-pull-tiers/jsfb-walk.js` where a `.jsfb` exists
→ register in `BANNON_HIDDEN_ASSETS.json` / `arena_parts_2k.ts` Props[]
(raise cap 20 → 128 prop points, 2K26 parity; today the web creator offers
6 stage kinds only) → add GLB dir to **BOTH** deploy lists
(`build_deploy_tree.py` WHOLE_DIRS + `bundle_apk_assets.cjs`) or it 404s on
phone/APK → branch → PR → CHECKPOINT first → `phone_play` census.
**Hidden-flag caveat:** 800/819 are "hidden" (not in any creator list in hand);
only 19 are "creator-known" (stairs 0032–0034, announce tables
0006/0007/4400/4407–4409, ring bell 0003, stock weapons
0004/0005/0011/0020/0021/0046/0088/0102/0161). A "hidden" prop may still appear
in the in-game creator library — the exact library needs the 88 PropsSets
decoded to prop ids or an in-game menu check. 103 of 222 part slots are empty
across the 37 profiles — free attachment points.

### 4a. Props by category (all 819; all unconverted except the 13 in §4c)

| Category | n | `.mcd` total | Usable as | Phone note |
|---|---|---|---|---|
| Entrance / costume | 242 | 85.04 MB | Entrance props, attire pieces, masks/hats/jackets/towels (Story Mode + Create-A-Superstar) | Per-prop measure after conversion; attire pieces ride the fighter rig — count against the 54k fighters+ref budget, not the arena budget |
| Backstage dressing | 151 | 51.32 MB | Backstage / Island / Story Mode dressing (vending machines, laptop, contract, stretcher, urn, Slammy, belt stands) | Dressing only; LOD/cull when off-camera |
| Weapon | 149 | 50.65 MB | Weapons (§4c for the 13 done; 136 still `.mcd`-only) | See §6b — cone/door each ~23% of the old 617k budget un-decimated |
| Arena furniture | 88 | 78.05 MB | Seats, tables, barricades, light rigs, pyro, thrones, balloon arches | Heaviest category per file — see §4b |
| Vehicle | 59 | 82.26 MB | Entrance/backstage vehicles (SUV, ambulance, Audi, Eddie convertible, bike, ATV, truck, tank, sedan parts) | Largest `.mcd` total; ship one variant only (e.g. 2502/2503 are same-mesh variants of 2501) |
| Food / drink / misc | 38 | 3.07 MB | Backstage dressing | Light; lowest priority for decimation |
| Cage / structure | 32 | 58.09 MB | Cage-match hardware (§4b) — do not build from scratch | See §6c |
| Crowd / signage | 19 | 4.95 MB | Crowd signs, placards, flags, banners | Light |
| Ring piece | 14 | 1.90 MB | Turnbuckle covers, collision meshes, Tag Rope | Small; wire with the ring kit |
| Unknown | 27 | 7.60 MB | Dev/test meshes, collision meshes, Island/Orion quest markers (`9226 Mercy` / `9227 Abby`, ~1.9/1.4 MB, unidentified) | Identify after conversion; do not ship unidentified |

### 4b. Top locked props — heaviest / highest-value first (all `.mcd`-only on VM)

`.mcd` size is **not** tris. Tri counts are unknown until `measure_glb.py`
runs after conversion. Texture counts are `.dds` counts from the listing.

| Prop ID + name | `.mcd` size | Tex (`.dds`) | `.hkt` | Usable as | Phone budget (see §6) |
|---|---|---|---|---|---|
| `6058_Arena_Seats` | **45.59 MB** | 34 | — | Whole seating bowl + VIP/ad/EXIT dressing. Cheapest crowd win: chairs are loaded but never placed | **TOO HEAVY AS-IS — do not ship.** Split by stand; heavy decimation; texture MB unknown until conversion (34 textures incl. seat/VIP/ad/EXIT). See §6d |
| `9361_Truck_316` | 24.21 MB (2 `.mcd`s) | — | Y | Stone Cold's truck | Too heavy as-is (largest vehicle); decimate + one LOD, or static dressing only |
| `6312_Elimination_Chamber2017` | 12.38 MB | 22 | — | Biggest cage mesh | Cage budget §6c; decimate, collider from decimated mesh |
| `2067_Hell_in_the_Cell_Rust` | 9.23 MB | — | — | HIAC (pick one of 2065 classic / 2066 / 2067) | Cage budget §6c |
| `2754_Goldberg_Backstage` | 7.70 MB | 59 | — | An entire backstage room in one prop | 59 textures — texture MB is the phone cost, not just tris; WebP ≤1024 on phone |
| `9234_Balloon_Arch` | 5.04 MB | — | — | Arena dressing | Decimate before phone |
| `9301_M4_Tank` | 4.33 MB | 10 | Y | Vehicle / entrance | Decimate; static dressing |
| `6315_Chamber2017_Game` | 4.25 MB | 14 | — | Lighter Chamber option | Cage budget §6c |
| `6454_Ambulance` | 3.34 MB | 11 | Y | Vehicle | Decimate; ship one variant |
| `2501_Eddie_Guerrero_Convertible` | 3.35 MB | 8 | Y | Vehicle (2502/2503 same-mesh variants — ship one) | Decimate; ship one variant |
| `9437_Time_Bomb` | 3.22 MB | — | — | Emissive screen textures | Keep emissive; decimate shell |
| `2080_Wargames_Cage` | 3.08 MB | 11 | — | Tower-roof finale structure | Cage budget §6c |
| `9288_Large_Cage` | 2.98 MB | 12 | Y | Cage | Cage budget §6c |
| `2064_Real_size_Steel_Cage` | 2.19 MB | — | — | The cage-match source | Cage budget §6c |
| `2511_Elimination_Chamber` | 1.80 MB | — | — | Light Chamber option | Cage budget §6c |
| `9435_Shark_Cage` | 283 KB | — | Y | Cage | Small; likely shippable after measure |
| `6030_Austin_GlassWall` | 1.31 MB | — | — | Entrance/backstage | Measure first |
| `2925_SM_Entrance_Lift` | 140 KB | — | — | Entrance lift | Likely light |
| `2926_BL_Platform` | 21 KB | — | — | Platform | Likely light |
| `9271_Light_Rig` (+ 9289/9250/9251/9282 light kit) | — | — | — | Light rigs | Measure; emissive where present |
| `9108_Pyro_Cannon` (+ 6009/6070/6041/6050 pyro) | — | — | — | Pyro | Measure; effects, not just mesh |
| `9343_Throne` (+ 9365) | — | — | — | Throne | Measure |
| `9350_Arcade_Machine` (+ 9386) | — | — | — | Bannon Arcade dressing | Measure |
| `6056_Wacky_Tube_Men_Tall` (tall+low, ×2 id ranges) | — | — | — | Arena dressing | Measure |
| `9363_Crowd_Sign` (+ 6090/9354) | — | — | — | Crowd signs | Light |
| `0049_Vending_Machine` (+ 0050/9403/9351) | — | — | — | Backstage dressing | Measure |
| `2141_Stretcher` | — | — | — | Backstage | Measure |
| `2155_urn` (+ broken pieces 9391–9394, 9398 openable) | — | — | — | Backstage / Story Mode | Measure |
| `9438_Title_Belt_Pedestal` (+ 9232/9264/9368) | — | — | — | Belt stands | Measure |
| `9310_Elevator` (+ 9468/9465 doors) | — | — | — | Entrance/backstage | Measure |
| `6316_Chamber2017_Pod` (8 files) | — | — | — | Chamber pods | Measure per pod |
| `2818_Elimination_Chamber_with_stair` (17 files) | — | — | — | Chamber + stair | Measure |
| `9284/9285_Small_Cage` | — | — | — | Small cages | Measure |
| `9374–9378` Island quest markers (AvailQuest, UnDiscoveredQuest, Landmark, Shop, MyBooth) + medallions `9442–9445` + tarot `9446/9479–9485` | — | — | — | **Island mode dressing — wire to Island, not the arena picker** | Measure |

Full 819-prop catalogue (every row with dir, `.mcd` size, texture count,
`.hkt`, usable-how, wire-up step) is in `bannon-hidden-props-catalogue.md`
§3–§4. This file lists the top/heaviest + every category; it does not
re-print all 819 rows, and no row here is claimed converted.

### 4c. The 13 converted weapons — converted, NOT shipped (workspace only)

In `~/workspace/bannon-weapons-glb/glb/` (20.5 MB total), **NOT in the repo yet**.
Still owed on all 13: `.dds` → WebP, `.hkt` → Rapier collider rebuild,
decimation for phone. Tri counts are measured (from `bannon-hidden-systems-catalogue.md`).

| Prop | GLB tris (measured) | `.mcd` size | Phone verdict |
|---|---|---|---|
| `0005_table` | 40,989 | — | Over a single-weapon budget; decimate |
| `0046_Safety_Cone` | **142,433** | 57.4 KB | **TOO HEAVY AS-IS.** ~23% of the old 617k live budget alone. Meshoptimizer stalls at ~109k tris (error-limited); Blender Decimate ratio 0.2 → 70,719 tris, 2.70 MB — still over any ≤30k/weapon proposal; needs manual retopo or acceptance + eyeball check. glTF-Transform `weld` first halved file size at identical tris |
| `4112_kendo_stick` | 3,728 | — | Shippable after texture + collider |
| `4124_icepick` | 1,312 | — | Shippable after texture + collider |
| `4125_clown_shoe` | 4,126 | — | Shippable after texture + collider |
| `4128_crowbar` | 272 | — | Shippable after texture + collider |
| `4328_RR_chair` | 13,922 | — | Decimate to ≤~8k or accept as hero weapon |
| `4412_Large_Door_Breakable` | **146,073** | 959.2 KB | **TOO HEAVY AS-IS.** ~23% of the old 617k budget alone. Proven decimation: glTF-Transform `weld` → `simplify --ratio 0.10 --error 0.01` → **29,751 tris (−80%), 6.85 → 1.62 MB**. Adopt as default recipe; needs textured look-check + Rapier re-check |
| `6333_guitar` | 70,703 | — | Too heavy as-is; decimate (target ≤~30k/weapon proposal, not yet an owner decision) |
| `7962_microphone` | 412 | — | Shippable after texture + collider |
| `9299_casket` | 46,054 | — | Decimate; note `mcd2glb_dup.py` needed — stock tool dropped its 45k-tri main mesh |
| `9426_thumbtack` | 109 | — | Shippable after texture + collider |
| `9431_thumbtacks_pouch` | 596 | — | Shippable after texture + collider |

Proposed per-weapon tri budget ≤~30k is **not yet an owner decision**.

### 4d. Props with NO `.mcd` — 12 props, nothing to convert

4 HIAC collision-only parts (0193/0194/0199/0200, `.hkt`+config only — no mesh,
do not ship as geometry); 4 reskin-only variants (4044/4132/4225/4327
`_RS_Shimmering_Mitochondria`); `0170_table` (config-only dup of 0005);
`2974_Naomi_Jacket` (21.96 MB Alembic cloth, no `.mcd`).

### 4e. Announce table — the named VM-only pair

| Prop | `.mcd` size | `.dds` | `.hkt` | Status |
|---|---|---|---|---|
| `0006_Announcer_Table` | 534,088 B (534.1 KB) | 8 (incl. `ji_bl_color/nrm`, `ji_desk_color/nrm`, `ji_meta_color/nrm` +2) | Y (3) | **VM-only.** Not extracted to GLB. Real size unknown until `measure_glb.py` |
| `0007_Announcer_Table_Cover` | 112,928 B (112.9 KB) | 6 (incl. `ji_mon_color/nrm`, `ji_top_bl_color/nrm`, `ji_top_color/nrm`) | Y (2) | **VM-only.** Not extracted to GLB |

Chain: extract bf01 (Aurora) → `tools/mcd2glb/mcd.py` → `measure_glb.py` →
decode PropConfig `.jsfb` → read cover DDS headers → grep the 88 PropsSets
for Prop 6/7 placements. **Bannon UE slot default 240×75×76 cm is NOT a 2K26
mesh measurement** — quote it only as "Bannon UE slot default", never as
"2K26 mesh measured", until that step runs. Announce-table canvas is
1024×256 per the branding measurements.

## 5. Locked non-geometry 2K26 files (VM / unextracted / undecoded)

| Item | Count / size | Source in game | Extraction / decode step | Blocker / unblock |
|---|---|---|---|---|
| Undecoded clips | **4,779 / 4,829** undecoded; 932 verified moves (774 named); 26 banks; 93,859,816 compressed bytes | `.clips` banks in hand (repo `tools/2k26-clips-animit/` maps: `animit-clip-map.json`, `move-clip-map.json`, etc.) | AnimIT K26 decoder (vendored in repo `tools/2k26-clips-animit/`, MIT, isMrSUL/AnimIT, release 2.1.0, commit `0fb2c28`; `.NET 8` harness) — run `pull-animit-*.sh` on VM; land per-clip JSON in `assets/moves/2k26/clips-animit/`; refresh manifest; wire one move at a time (`rig2k_probe.cjs` → `k26_play_truth.cjs` → live match → `phone_play`) | VM-only decode; decoder is repo-only, **not in this workspace**. 72 decoded-but-unlanded clips live in a lane workdir, re-decodable, not in the repo. Order: idle/walk/run loops first, then strikes, grapples, slams, reversals. Paired moves via J_Opponent; dive gap (`poseDive` procedural, Frog Splash data-only) and submission gap (no `poseHold`/`poseSub`) are separate owed items |
| Landed clips, only 1 live | 99 landed (26 motions, 71.1 MB); 1 live: chop 4662 (138f, 73 tracks), stance = frame 0 of chop | `assets/moves/2k26/clips-animit/` | One AUTO entry per move into `K26_AUTO` | Merged ≠ live; append + wiring, not decoding |
| 150 baked STUDIO clips | 150, 0 live | PR #352 | Same AnimIT/wiring path | Same as above |
| Belts | **99 belts, 2.3 GB belt geometry, unextracted** | bf01/02/03 | Extract bf01/02/03 (VM, Aurora/`unarc`) → geometry → GLB | VM/Aurora blocker; Sdb blocks belt names (see below) |
| Videos | **219 `.bk2` videos, 5.45 GB** | bf01/02/03 | Extract bf01/02/03 (VM); RAD Video Tools 2026.11 can decode Bink 2 for study ($0 download; commercial encoder licence is quote-only — Bannon web build ships MP4, not BK2) | VM/Aurora blocker; FFmpeg still cannot decode Bink 2 |
| Music list | `MusicList.jsfb` 64 KB, missing | — | Extract + decode (Tier 0 path) | VM-only |
| Tier 0 `.jsfb` tables | 8 bf02 files, ~1.1 MB, **already extracted on the VM**: `UniverseData.jsfb` 238 KB, `EntranceListData.jsfb` 375 KB, `MatchCreatorTables.jsfb` 73 KB (per-type rule values, all 33 match types), `TeamsTable.jsfb` 14 KB, `stars.jsfb` 59 KB, + Tron/Victory/CharProfile | bf02 | Walker PR #197 `jsfb-walk.js`; Batch A1. **Note:** a later lane records A1 Tier 0 decodes as done 2026-11-20 (`docs/2K26-PULL-TIERS.md`, all 8 bf02 files) — what remains is wiring (append), not re-decoding. Do not re-run without checking that doc | VM-only (inputs + walker lib are VM-only); then append batches A0–A3 |
| Sdb (names) | 12+6 Orion `.sdb` encrypted, 0 decoded: 5,596 TBD + 887 unnamed move records; all belt/UI/entrance names; all Island dialogue words | Orion `.sdb` | Check sibling SDB lane first; then VM crack or community-decrypted copy. PR #385's "247 slots unmasked" is a name-join, **not** "Sdb decoded". A later lane records Sdb decode done 2026-11-21 (`docs/2K26-SDB-DECODED.md`, PR #227, AuroraForge 2.2.25, 714,104 strings) — verify that doc before re-running | Sdb blocks every name; verify PR #227 doc first |
| UI / menus | 8,073 paths, 83 screens, 96 projects, 29 state machines, 48 main-menu tiles — 1/83 parsed; 31/48 tiles mapped | `.jsfb` UI tables | Parse + wire per screen (VM) | VM-only |
| Hidden systems (28 modes) | 16 at score 0, 12 at score 1, 0 at score 2 — Wizard, Draft, Watch Show, GhostWriter (22 files, highest-value missing), Stables, MyStats, Director, post effects, Hide/culling, Tutorials, Community Creations, Online, Sdb, Store/DLC, locker codes | `.jsfb` / bf02 | Tier 0 decode first, then append batches A0–A3 | Merged ≠ live is the biggest blocker: show/mode PRs #169/#170/#174/#178/#186/#188/#196 (+ #352/#356/#369/#371/#372/#374/#375/#376/#384/#385) merged to `muse/web-upgrade` but **none appended** to `BANNON_v150.html`; only ring kit (#351) + chop (#353) are live |
| Island | 408 `.jsfb` decoded, but `Story_*.jsfb` ×16, Ranks/Towers/Events/Badges, `Subtitle_Orion.jsfb` have NO SOURCE anywhere | — | Find source or rebuild | No source anywhere — not a VM-run problem |
| PropsSets | 88 decoded (repo-only file); only Prop 32 (stairs) censused — 28/88 place two stairs at (+304.4, 0, ±304.4) cm, 27/88 place no stairs; every other placement unwired, no PropsSet picker exists | Repo-only file | Decode PropsSets to prop ids, or in-game menu check | Needs the 88 PropsSets file from the repo, or an in-game menu check |
| Characters | 936 charIds audited; **80 stock GLBs to texture** (queue #359–#367, not re-verified) | — | Texture + decimate to 18k each | Texture source is the unknown-CAK hi-res textures (§3) |
| Arena profiles (hidden) | 5 more on disk not in the 37-profile picker (HIAC 905, TLC 888, WM20, Colosseum, WM30 has none) + 2 slotless (JCW Lunacy, GM Construct) | `~/workspace/bannon-mods/` | Add to 37-profile JSON → extract `.cak` → YOBJ→GLB → re-skin → picker entry | §1 Aurora blocker; WM30 has no profile at all |

## 6. Phone / PWA budget — per real file

### 6a. The budget (measured, not assumed)

- **Current measured phone state (Wave 5, 412×915 phone): 617,185 tris /
  77 skinned / 75 shader programs.** Budget: **~150k tris total, skinned =
  wrestlers + ref only, <60 shader programs** (75 already over).
  Cut needed: ~467k (~76%). The stated 323k + 233k + 198k = 754k does
  **not** add up to 617k — do not allocate from 754k. Re-run
  `phone_play.cjs` first and read `census.groups` + `census.heaviest`;
  that is the only honest per-group breakdown. No Wave 5 `report.json`
  is in the repo.
- **Revised allocation (from the measured ring, §6b):** fighters+ref ≤54k
  (18k each, `decimate_rigs.cjs --target 18000`) + ring ≤36k + arena
  ≤25k (stretch) / ≤30k (accept) + crowd ≤25k + UI/props/slack 10k =
  **150k at the stretch arena target, 155k at the accept target — over
  by 5k, take it from the crowd or the arena, not the ring.**
- **Draw calls:** decimation does **not** reduce mesh/primitive count —
  the ring stays ~135 meshes after simplify. Draw-call / skinned-mesh
  reduction is a separate plan (fewer clones, merged static meshes,
  non-skinned rope). Do not claim a draw-call win from decimation alone.
- **Textures are the biggest phone payload after geometry.** Normal maps
  dominate (see §6b). Ship phone GLBs as a **separate, decimated set**
  (e.g. `assets/models/2k26/phone/`), not as an overwrite of the
  full-quality reference set — desktop/Unreal keeps the full 2K files.
- **Deploy rule:** every new GLB dir must be added to **BOTH**
  `tools/hosting/build_deploy_tree.py` WHOLE_DIRS and
  `scripts/bundle_apk_assets.cjs` in the same PR, or it 404s on phone/APK.
  WHOLE_DIRS at head `eb352e4` is still just
  `["assets/moves/clips", "assets/mocap"]` — neither the 2K26 kit dir nor
  any rings dir is listed.
- **No LOD system, no impostor code, no KTX2** — none exists today.
  Do not claim any of them as done. KTX2 is not wired in
  `optimize_gltf` (WebP only).

### 6b. 2K26 ring kit — measured per file (the canonical ring; already extracted, phone-cost problem only)

Placed ring total, recomputed from the measured reference set:
**121,076 tris file-placed / 119,360 tris rendered** (after the brick's
`dress()` removals: GI proxies, `_caa_scroll` overlays, `_rope_low` 81 tris —
1,716 file tris never render). Fabric variant rendered: 125,416.
Classic posts rendered: 126,908. LED stays the cheaper default.

| Part (GLB) | Tris (measured, file) | Placed tris | Meshes | Embedded texture MB (measured) | Phone target | Decimation / LOD needed |
|---|---|---|---|---|---|---|
| `2k26_rope.glb` | 4,145 (rendered 4,064; `_rope_low` 81 removed) | 49,740 (12×4,145); rendered 48,768 | 2 | colour 512×256 JPEG + normal 512×256 PNG (327 KB) | **4,800** (400/span) | **Measured floor: 980/span, not 400** (`--tris=1000`, error 0.001 → file 4,145→1,061, rendered 980/span, 26 joints + JOINTS_0/WEIGHTS_0 preserved). 400/span NOT reached at error 0.001. Next: looser error, or procedural 8-sided rebuild (25 rings, same bones). Rope is one 4,064-tri mesh — a 32 mm tube at ~10× an 8-sided tube, one ring per bone (~400 tris). Skinning must survive (26 joints) |
| `2k26_barricade_modern_led.glb` | **48,448** | 48,448 | 24 | 6 images: colours 512²/2048²/1024² JPEG + normals 512²/2048² (**5.67 MB**)/1024² PNG; total file 10.0 MB | **8,000** (plan) / 12,000 (trial) | **Measured floor: 35,551, not 12,000** (`--tris=12000`, error 0.001 → 10.0→3.32 MB, −27% geometry; most byte win is WebP textures). Error bound, not ratio, is the limiter. No single driver mesh (top: `polySurface52` 5,698, `Straight_Barricade_Steel1` 5,394, `Straight_Barricade_Steel` 4,650, `_Barricade_i`/`_Barricade_i1` 4,558 each). Next: looser error, per-mesh simplify, or instanced-segment rebuild. **The whole ring budget hinges on the unproven barricade 12k.** Do NOT swap in `barricade_full_a/b` (38/40 tris) — flat LED strip, not a barricade; content change, not optimisation. Colliders bake from the decimated mesh — playtest a body thrown into it |
| `2k26_turnbuckle.glb` | 842 | 10,104 (12×) | 1 | colour 512×512 JPEG | 3,600 (300 each) | Simplify; keep small logo texture readable. **Target, NOT run** |
| `2k26_turnbuckle_cover.glb` | 346 | 4,152 (12×) | 1 | colour 512×512 JPEG + normal 512×512 PNG (596 KB) | 1,800 (150 each) | Simplify. **Target, NOT run** |
| `2k26_led_corner_post.glb` | 3,876 (rendered 3,852) | 3,876 | 4 | LED bulb colour/normal/emissive 256² + post colour/normal 1024×512 + CAA 32×32 | 2,000 | Simplify only if needed; LED strips are the show. **Target, NOT run.** Note: `--mode=texture --max=1024` on this file was **REJECTED by the tool's own verify** (primitive count 4→3) — investigate which primitive `prune()` dropped before retrying |
| `2k26_corner_post.glb` (classic) | 2,728 | 10,912 if used (4×) | 1 | colour 512×512 JPEG | — | Classic variant costs more than LED (rendered 126,908 vs 119,360); LED stays default |
| `2k26_led_apron.glb` | 432 (rendered 388/side) | 1,728 (4×) | 4 | LED display 256² + bulb colour/normal/emissive 256² + CAA 1024×512 | Keep | Already small; LED apron UVs are remapped by `applyScreenArt()` — decimation that moves its bounds moves the canvas. Do not decimate |
| `2k26_apron01.glb` (+ SD2024, same) | 3,648 (rendered 1,824/side; GI bake 1,824 removed) | 7,296 fabric variant | 2 | colour 2048×512 JPEG + normal 2048×512 PNG (**2.14 MB**) + GI 256×256 | Keep (LED default) | Fabric variant rendered total 125,416 — more than LED. Texture pass `--max=1024`: 2.4→0.26 MB (−89%), all 3 images kept — PASS |
| `2k26_ring_mat.glb` | 464 (rendered 232; GI 232 removed) | 464 | 2 | colour 2048×2048 JPEG (305 KB) + normal 2048×2048 PNG (**4.87 MB**) + GI 64×64 | Keep | **Do not decimate** — mat is a collider fighters stand on. Texture pass `--max=1024`: 5.0→0.53 MB (−89%); GI texture (valid 64×64 JPEG) dropped by the tool — no rendered loss (GI mesh removed by `dress()`), but a tool defect to note |
| `2k26_floor.glb` | 1,197 (rendered 1,029; GI proxy 168 removed) | 1,197 | 15 | 6 images: 1024² colour/normal/emissive, diamond plate 1024² (normal 1.96 MB) | Keep | Do not decimate (collider) |
| `2k26_floor_mattress.glb` | 1,003 | 1,003 | 22 | **0 images** (flat material only) | Keep | Below the texture bar as a file, but small; texture it before showing, do not decimate |
| `2k26_titantron.glb` | 364 (rendered 220; GI 72 + `_caa_scroll` 72 removed) | 364 | 4 | 7 images: metal 1024² colour/normal (normal 2.07 MB), tron 1024², LED emissive 1024², CAA 1024×512; total file 2.6 MB | Keep | **DO NOT SHIP the texture-optimised copy.** `--mode=texture --max=1024` silently dropped the tron screen image (`Stage_Tron_01` baseColorTexture) and `caa_ptn_1` base texture; tool reported success. Caught only by a per-material texture-slot diff. Needs a tool fix or per-slot hand pass |
| `2k26_arena_chair.glb` | 632 (high 352 + middle 148 + low1 112 + low2 20) | 0 (never placed by the ring brick) | 4 | colour 512×512 JPEG + normal 512×512 PNG (414 KB) | Lazy-load / exclude on phone | Variants loaded but never placed cost load time, not drawn tris |
| `2k26_stadium_chair.glb` | 212 | 0 (never placed) | 3 | colour 512×256 JPEG + normal 512×256 PNG (248 KB) | Lazy-load / exclude on phone | Same as above |
| `2k26_barricade_full_a/b.glb` | 38 / 40 | — | 1 each | LED bulb colour/normal/emissive 256² | — | Not a barricade substitute (see barricade row) |
| **Ring total** | **121,076 file-placed / 119,360 rendered** | — | ~135 file / ~114 rendered | ~30 MB embedded images in the 17 kit GLBs, most of it normal-map PNGs | **~25k–36k** | **Measured after rope+barricade trials: 119,360 → 69,455 (file-level, NOT a phone saving — no fresh `phone_play` census was run). Still over the 36k target.** + turnbuckles/covers/posts targets (NOT run) → ~57,347. Still over any ≤40k ring target. + barricade at 12k (target, NOT measured) → ~33,796, under 36k |

Texture rules (phone): `optimize_gltf --mode=texture --max=1024` (WebP,
geometry untouched, safe on rigs). Normal maps downscale to 1024 max on
phone, keep 2048 desktop/Unreal — mat + barricade normals together are
~10.5 MB of PNG. Colour JPEGs stay (already small). Emissive stays at 256².
GI/`_caa_scroll`/`_rope_low` are removed by `dress()` already — do not ship
them to the phone at all.

### 6c. Cages — too heavy as-is until measured + decimated

No cage has a measured tri count — `.mcd` sizes only (§4b). Budget rule:
a cage is a match-type set piece, not a per-frame prop; it shares the arena
≤25–30k budget with the shell, not the 10k props slack. All cages need
`measure_glb.py` first, then decimation to fit inside the arena budget,
colliders from the decimated mesh, and a look-check from the broadcast +
high camera (decimation can open holes). HIAC collision-only parts
0193/0194/0199/0200 have no mesh — do not ship as geometry.
Owner rule: cage matches do NOT belong to a brand's arena — any brand can
have Chamber/HIAC/cage matches, at any arena, at random or during PPVs
(exception: UFC-type show always in the octagon; Pride-style fights like Pride).
`chamberStart()` refuses without decoded `EntranceInterval` (pending Tier 0
`MatchCreatorTables.jsfb`).

### 6d. Arena Seats + 2K19 shells — the heaviest real files

| File | Tris (measured) | Meshes / materials | Textures | Phone verdict |
|---|---|---|---|---|
| `6058_Arena_Seats` (.mcd, VM-only) | **Unknown — 45.59 MB `.mcd`, 34 textures** | Unknown until conversion | 34 `.dds` incl. seat, VIP, ad-board, EXIT (+28 more) | **TOO HEAVY AS-IS — do not ship.** Split by stand if possible; heavy decimation; texture MB unknown until conversion. Largest single prop in the catalogue |
| `arstadium00029.glb` (RAW, 2K19) | 162,604 | 216 meshes / 216 materials; 18 skins / 27 joints | **0 images — grey, do not show** | Too heavy + untextured + 216 draw-call materials. Bake skins to static, merge materials, re-attach real 2K19 PAC textures first. Optimizer trial: `--mode=simplify --tris=30000 --dry` **REJECTED** (renderable nodes 216→201 — `prune()` drops nodes in simplify mode too). Bake first, fix `prune()`, or decimate per-part with `decimate_mesh.cjs` |
| `arstadium00022.glb` (SmackDown, 2K19) | 162,603 | 215 / 215; 18 / 27 | 0 images — grey | Same as RAW |
| `arstadium00011.glb` (WrestleMania bowl, 2K19) | 24,557 | 148 / 148; 12 / 12 | 0 images — grey | Inside the ≤30k arena target on tris, but untextured + 148 materials; texture + merge materials first |
| `arfloor00062.glb` (2K19) | 78,380 | 75 / 75; 11 / 29 | 0 images — grey | Too heavy as-is; bake + decimate + texture |
| `arentrance00105.glb` (2K19) | 83,244 | 77 / 77; 22 / 40 | 0 images — grey | Too heavy as-is; bake + decimate + texture |
| `arentrance00018.glb` (NXT, 2K19) | 60,852 | 74 / 74; 12 / 48 | 0 images — grey | Too heavy as-is; bake + decimate + texture |
| `arceilinglight00007.glb` (2K19) | **116,237** | 57 / 57; 31 / 52 | 0 images — grey | **TOO HEAVY AS-IS — bigger than the whole placed 2K26 ring (119,360 is the ring; the ceiling light alone is 116,237).** Decimate hard (mostly above/behind the fight camera); look-check from broadcast + high camera for holes. Bake skins to static first |
| 2K19 arena sub-pieces (from phone plan §4d) | `fleetcenter_new` 43,092; fence 37,102; curtain 10,872; header 8,784 | — | 0 images | Decimate with `optimize_gltf --mode=simplify` (static, so `--mode=full` also allowed) after baking; arena target ≤30k tris, 0 skinned |

2K19 shells note: a later lane records the 2K19 texture embed as DONE
(cluster B re-parse: 729/775 meshes textured in `glb-arena-textured/`, 46
unmapped got documented fallback textures). Earlier report said 781/866 —
**denominator discrepancy, flag for spot-check, do not quote either as final.**
Remaining: 46 unmapped meshes need a VM re-harvest or fallback decision;
spot-check whether normal/emissive maps made it into the 8 arena GLBs
(only base-colour confirmed).

### 6e. Crowd, fighters, other real files (budget context)

- **Crowd:** instanced (32 instanced meshes, 0 skinned in hosted census).
  FIX 3 (~110 tris/fan, touch default low 1,500) is **unverified in the live
  brick** — measure per-fan tris from the next census. Medium→low saves
  339,368 tris at 227/fan, ~165,000 at 110/fan. Far fans: impostors/billboards
  (~20 tris/fan) instead of articulated humanoids; near fans (r ≤ 16 m) stay
  articulated. **Target: crowd ≤25k tris.** No impostor/billboard code exists
  today — it must be built. Fans need the 24-colour shirt palette + pattern
  atlas, not flat grey.
- **Fighters / ref:** `tools/assets/decimate_rigs.cjs --target 18000`,
  skinqa + validate, Toxin-vs-Locomotive probe. Target: 2 fighters + ref
  ≤54k tris. Never decimate the whole 80-attire library in one PR; match
  bodies first. Rope-skinned question is an owner call (if "skinned =
  wrestlers + ref" is strict, the 12 skinned ropes must become segmented
  rigid meshes driven by the live chain transforms).
- **Face Club arena** (`faceclub_arena.glb`, real Def Jam geometry):
  7,719 tris, 8 meshes, 1 material, vertex colours only, 0 images — below
  the bar until GS-slot texture mapping is done (@22BE mat logo 512×512,
  @23F7 floor 768×768). Authentic scale (side 4.041 m) — do not rescale.
- **TNA six-sided ring:** real geometry still locked — PHM decode, Ghidra
  on the VM against `TNAPOV.ELF` (only ORLANDO decoded → `tna_sixsided_ring.glb`
  1,482 tris). Hand-built stand-ins (864 tris, 0 textures, 0 joints,
  0.9 m too wide, off-centre +0.09 m) stay labelled stand-ins, not shown
  as finished renders.
- **Sketchfab MMA Octagon** (wesamtufail, CC-BY, 3.7k tris, 1.9k verts):
  needs a free Sketchfab/Epic account + API token, or a browser lane with
  the login. $0 + attribution. Not downloaded — needs auth.

### 6f. Too-heavy-to-ship-as-is — summary list

| File | As-is cost | Why it fails phone | Fix (proven / next) |
|---|---|---|---|
| `0046_Safety_Cone` (converted GLB) | 142,433 tris | ~23% of old 617k budget alone; meshopt stalls ~109k | Blender Decimate 0.2 → 70,719 (still over); manual retopo or acceptance + eyeball check |
| `4412_Large_Door_Breakable` (converted GLB) | 146,073 tris, 6.85 MB | ~23% of old 617k budget alone | **Proven:** weld → simplify 0.10/0.01 → 29,751 tris, 1.62 MB |
| `6333_guitar` (converted GLB) | 70,703 tris | Over ≤30k/weapon proposal | Decimate; look-check |
| `9299_casket` (converted GLB) | 46,054 tris | Over ≤30k/weapon proposal | Decimate (use `mcd2glb_dup.py` — stock tool dropped its main mesh) |
| `0005_table` (converted GLB) | 40,989 tris | Over ≤30k/weapon proposal | Decimate |
| `2k26_barricade_modern_led.glb` | 48,448 tris, 10.0 MB file, 5.67 MB normal | Ring budget hinges on it; measured floor 35,551, not 12k | Looser error / per-mesh simplify / instanced-segment rebuild |
| `2k26_rope.glb` ×12 | 48,768 rendered | Measured floor 980/span (11,760), not 400/span (4,800) | Looser error / procedural 8-sided rebuild |
| `arceilinglight00007.glb` | 116,237 tris, 0 textures | Bigger than the whole ring; grey | Bake skins, decimate hard, texture from 2K19 PACs |
| `arstadium00029/00022.glb` | 162,604 / 162,603 tris, 216/215 materials, 0 textures | 5× the arena budget; grey; draw-call disaster | Bake, merge materials, texture, decimate; optimizer rejects as-is |
| `arfloor00062 / arentrance00105 / arentrance00018.glb` | 78,380 / 83,244 / 60,852 tris, 0 textures | 2–3× the arena budget; grey | Same as above |
| `6058_Arena_Seats` (.mcd) | 45.59 MB `.mcd`, 34 textures, tris unknown | Largest prop; unknown tris/texture MB until conversion | Split by stand, heavy decimation after `measure_glb.py` |
| `2k26_titantron.glb` (texture-optimised copy) | Screen texture dropped by tool | Tool defect, not a tri problem | **Do not ship** the optimised copy; fix tool or hand-pass per slot |
| `2k26_led_corner_post.glb` (texture pass) | Tool rejects (prims 4→3) | Tool defect | Investigate `prune()` before retrying |

## 7. Owner-action checklist (the only things that actually need the owner)

1. **VM SSH / PAT** — fine-grained PAT in the browser (or VM key via Secure
   Vault, never in chat) so a git-authed machine can run the A3 append,
   census, `.mcd`→GLB batch, and binary pushes. $0. Sandbox SSH is blocked
   by the sandbox egress proxy, not necessarily by the VM.
2. **3 A3 script names** — the three append scripts are not in the repo
   (live only in workspace run sheets); supply them or point to the run
   sheet that names them. $0.
3. **Aurora binary** — fetch from Patreon/Discord (GitHub release 404s),
   verify SHA `9616EFF6…`. $0.
4. **Windows host + 2K26 install for Aurora** — Azure B2s Windows $0.0496/hr
   (a few dollars for a weekend) recommended; $300 Oracle credit is an
   alternative, but Oracle has no Always Free Windows image. Do NOT buy
   2K26 again if the owner already owns it on Steam/PC.
5. **2K25 on Steam, $59.99** — buy before its ~early-2027 delisting if 2K25
   Showcase files are wanted; skip 2K22–24 reseller keys ($422–$1,210).
   (Showcase files, not a 2K26 lock — listed here because it was in the
   unblock lane.)
6. **Sketchfab/Epic free account + API token** (or browser-lane delegation)
   for the MMA Octagon; **free Patreon sign-in** for the DUST weapons pack
   (free post verified — the PAID-LIST-ONLY label for DUST is stale). $0.
7. **Mars review** of the merge queue (#387 → #388 → #198 → #148 → #130 →
   #147) and of the web-upgrade→main sync PR. (#391 already merged,
   #389 already closed — do not re-ask those.)
8. **Decisions, not purchases:** TNA 3.5 GB hosting route (Release-split vs
   VM-hosted, not git); Face Club textured-GLB overwrite confirmation;
   per-prop tri budget (proposed ≤~30k/weapon, not yet decided);
   extraction order conflict (Rev Chamber first vs Colosseum first);
   rope-skinned question (§6e).

## 8. What is NOT locked (do not re-claim these as blocked)

- ERAS archive download/resume — **complete + verified** (§Corrections).
- OTTR `.txt` files — resolved, on disk (`~/workspace/bannon-ottr-txt/`,
  18 TXTs, 4.2 MB, 41,876 lines, 62 distinct `Match:` headings).
- 2K19 texture embed — recorded DONE (with the 729/775 vs 781/866
  denominator discrepancy flagged in §6d — spot-check, do not quote either).
- Voiceover/TTS + music picks — already landed, licences re-verified.
  (Piper licence changed: rhasspy/piper archived, now OHF-Voice/piper1-gpl,
  GPL-3.0 — do not treat Piper as MIT.)
- Decimation tooling — **unblocked, proven**: glTF-Transform 4.5.1 +
  Blender 5.0.1 headless Decimate verified; `.dds`→WebP proven (Pillow:
  699 KB DDS → 127 KB WebP, −81%). InstaLOD Pioneer (free, <$100k) is the
  commercial-grade fallback — Simplygon's free tier ended 2024-03-31.
- `.mcd`→GLB converter — compiles today (`tools/mcd2glb/mcd.py` +
  `mcd2glb_dup.py`); the gap is logistical (VM-only `.mcd`s + no SSH path),
  not a tool gap.
- 13 weapon GLBs — converted and measured (§4c); owed work is texture /
  collider / decimation / landing in the repo, not conversion.
- 2K26 ring kit (17 GLBs) — extracted and measured; phone-cost problem only.
- Oracle VM — UP, HTTP 200, build current (Last-Modified 2026-11-22
  16:49:46 GMT). HTTPS fails, HTTP only.
- PR #391 rings wiring — **merged 2026-11-22 22:23:35Z, commit `39413de`**;
  #389 closed unmerged (superseded). Do not re-ask.
