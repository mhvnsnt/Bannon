# Bannon — to 100% of WWE 2K26 level, straight from the 2K26 files

Date: 2026-11-22/23. Owner order: get Bannon to 100% of 2K26 level using stuff straight from the WWE 2K26 files — no hand-built stand-ins where a real 2K26 file exists.

Quality bar (owner, 2026-11-22): everything must be as good as WWE 2K files, no worse, made to work on phones/PWA. Source real modding-community / real game assets first, label hand-built stand-ins clearly, never present them as real. Never show grey/untextured renders.

This record synthesises three parallel lanes run 2026-11-23:
- Audit: `bannon-real-2k26-audit-standins.md` — every GLB in all five dirs parsed fresh (JSON chunk).
- Replacements: `bannon-real-2k26-replacements.md` — workspace replacements + 11 renders, 1280x720, eye-checked.
- Locked/budget: `bannon-real-2k26-locked-budget.md` (50,855 B) — locked files + phone budget.

## 0. What is already at 2K26 level (real files, verified on disk)

- **2K26 ring kit, 17 GLBs — AT BAR.** Real geometry, real colour+normal+emissive textures, real scale (mat 5.959 m, top 1.067 m, posts ±2.943 m, ropes 0.46/0.91/1.37 m), skinned (rope 26 joints, apron 66, mat 19). Placed 121,076 tris file / 119,360 rendered. Only exception: `2k26_floor_mattress.glb` (1,003 tris, 0 images, deliberate dark flat).
- **TNA six-sided ring — REPLACED.** `tna_sixsided_ring.glb`, 1,482 tris, 17 meshes, 17 images, 100% textured from decoded TNA TIM PNGs (PHM decode). LUCHA variant 1,490 tris, 19 images. Caveats: mat top 0.692 m (authentic TNA, −0.375 m vs 2K26, deliberate), width +3.9%, ropes procedural hex loops, 0 joints.
- **Face Club arena — 85.0% textured.** `faceclub_arena.glb` now embeds 33 images, 33/36 meshes, 6,563/7,719 tris textured via the full GS part-1 decode (310 GIF uploads, unswizzle PSMCT32/PSMT8/PSMT4, CLUTs). Remaining 1,156 tris are shadow floor (correctly textureless) + vertex-colour dressing. Shinobi reskin matches at 6,563/7,719. Note: the 2-image / 384-tri file in `TEXTURED_FACECLUB.md` is a stale intermediate.
- **2K19 arenas — textured + repaired.** `glb-arena-textured/`: RAW/SD/WM-bowl/ceiling-light now 100% of tris textured (was 781/866 meshes; repair pass closed all 46 unmapped meshes with flat average-colour fallbacks from real 2K19 PNGs and planar-repaired 14 NaN-UV meshes). Remaining untextured ~52,700 tris are the 39 procedural `yModelMovie` screens (no static texture exists).
- **BANNON / LUCHA / OCTAGON retextures — DONE** (`glb-bannon/`, 6 files, Bannon canon branding, no WWE/AAA/IMPACT branding).
- **Shinobi lighting rig — BUILT, harness-only.** `shinobiRig()` in `render.html`, 5 lit renders eye-verified, 600 instanced fans ~28.8k tris. Procedural, not a game brick — still in the ranked table below.
- **Clips landed: 99, not 97** (99 JSONs, 71,130,093 B, on `muse/web-upgrade` @ `3e65f2ab`); only 1 live (chop 4662).
- **ERAS is COMPLETE, not truncated.** `eras-2k26-b4g.zip` resumed to exactly 1,588,452,459 B, sha256 `b7117bcf8ad950df979162891ccb79ae43a6e21215cf15020c8f8b391070fb04`, `unrar t` All OK, 26 entries incl. `ERAS.cak` 1,971,545,607 B. But `ERAS.cak` itself is still unextracted.

## 1. Ranked stand-ins still to replace (audit lane, fresh GLB parse)

| Rank | Asset | Tris | Images | Scale error vs real 2K26 | Real 2K26 source | Status |
|---|---|---|---|---|---|---|
| 1 | Bannon's own ring (`bannon_ring.glb`, 60 meshes, 0 joints) | 11,610 | 0 (4 in textured/Bannon copies) | Bbox 7.1x6.7x5.1 m, y −3.35…+3.35 — vs 2K ring ~1.4 m tall, mat top 1.067 m. Reframe attempt made it worse: 8.314 m wide, x-centre +0.59 m, still 1 image. Pale-gold ropes/pads defect, apron UV-slice defect | 2K26 ring kit itself | In hand — retire in favour of the kit; no extraction needed. Replacements lane did this (see §2) |
| 2 | Six-sided stand-ins x3 (`sixsided_aaa/impact/bannon.glb`, 0 joints) | 1,224 ea. | 0 (6 in textured copies) | +0.883 m (+16.1% too wide) vs TNA 5.486 m; centre +0.09 m; mat top baked at y=0; ropes up to 5 cm off; no skinning; no separate pieces | Real TNA ring, already in hand | In hand — swap is a wiring decision, not extraction |
| 3 | Eight-sided cage (`eightsided_cage.glb`, 0 joints) | 1,140 | 0 (6 in textured copy) | +0.89 m (+9.7% wide) vs UFC 9.144 m; centre +0.115 m; fence 2.40 m vs 1.753 m spec (+37%) / 1.676 m UFC (+43%) | Sketchfab MMA Octagon, wesamtufail, CC-BY, 3.7k tris | Not extracted — needs free Sketchfab login + live browser task |
| 4 | Weapons x13 (real `.mcd` geometry, 1 flat mat ea.) | Cone 142,433 (dec 109,739); door 146,073 (dec 29,751); guitar 70,703; casket 46,054; table 40,989; RR chair 13,922; others ≤4,126 | 0 on all 13 (incl. `_dec` files) | Scale unverified (`.mcd` conversion not validated; cone bbox reads short at 0.41 m tall) | `bakedfile01.cak` Props/0005, 0046, 4112, 4124, 4125, 4128, 4328, 4412, 6333, 7962, 9299, 9426, 9431 — `.mcd` + `.dds` + `.hkt` | Geometry in hand; textures + colliders in CAK on VM (`.dds`→WebP and `.hkt`→Rapier not done). Correction: the 13 in `bannon-weapons-glb/` are all GREY; textured versions live in the separate List 3 set (6/13 textured, 7 grey). Sets disagree on table (40,989 vs 177,330 tris) and casket (46,054 vs 1,030) — unresolved |
| 5 | Eight-sided roped ring (`eightsided_ring.glb`, 0 joints) | 1,620 | 0 (6 in textured/OCTAGON copies) | +0.89 m (+9.7% wide); centre +0.115 m; mat top baked at y=0 | None — no real source anywhere found (re-confirmed by list-6 lane) | No real source exists — legitimately Bannon-original; still needs centre/rescale/26-joint ropes |
| 6 | Cages/structures x32, 0 converted (Chamber, HIAC, Wargames, steel cage…) | n/a (`.mcd`: Chamber 6312 12.38 MB, HIAC 2067 9.23 MB, Wargames 2080 3.08 MB, steel cage 2064 2.19 MB) | n/a | n/a — no geometry; owner rule: cages belong to no brand's arena | `bakedfile01.cak` Props/6312, 2065/66/67, 2080, 2064, 9288, 2511, 6315/16, 2818, 9435, 9284/85 | In CAK on VM (Oracle VM currently unreachable; `mcd2glb` VM-only) |
| 7 | 2K19 procedural video screens (39 `yModelMovie` meshes) | ~52,700 | 0 by nature | Real geometry/scale; render white in plain viewer, Bannon loader already consumes a procedural screen | None — no static texture exists | No real source — needs dark-screen fallback + runtime screen feed |
| 8 | Face Club ring (`faceclub_ring.glb`, 0 joints) | 1,224 | 1 (@22BE, 6 mat tris); Shinobi ring 2 imgs, 18/1,224 tris | Authentic Def Jam scale kept deliberately (8.083 m corner-to-corner, mat 1.05 m); do not rescale | None to extract — ring is procedural code in Def Jam, no stored mesh | No real source exists — faithful rebuild; ropes/pads/posts still untextured |
| 9 | Shinobi lighting rig (`shinobiRig()`, harness-only, not a game brick) | Rig ~8.3k arena / ~1.8k ring tris; crowd 600 fans ≈28.8k tris, 3 draw calls | Procedural (HUD canvas tex only) | Procedural placement (truss y=10.5, lasers r=13.5, crowd annulus r 7–15.5); no SSAO by design (phone cost) | Light rigs Props/9271, 9289, 9250, 9282, 9251; pyro 9108 (+6009/6070/6050); LED tex in hand | In CAK on VM — real `.mcd` rigs/pyro unconverted; game wiring not written, no PR |
| 10 | Crowd people (general) — no crowd-people GLB anywhere | ~28.8k / 600 fans (procedural, ~48 tris/fan, no arms) | 0 (shirt palette/atlas specified, not built) | No real mesh to compare; flat annulus, not real 2K19 bowl profiles | Props/6058_Arena_Seats (45.59 MB `.mcd`) is the seating bowl, not people; no people mesh identified. 2K26 chairs (632 + 212 tris, textured) loaded but never placed | Not extracted / no people source identified |
| 11 | 2K26 floor mattress (`2k26_floor_mattress.glb`, 22 meshes) | 1,003 | 0 — deliberate dark flat [0.09,0.09,0.10], not grey | Real geometry (12.1x16.778 m); only texture missing; low visibility | `bakedfile01.cak` mattress material; no texture in `textures-2k26/` (57 files) | In CAK on VM — re-extract or owner confirms keep-the-flat |
| 12 | Announce table + ring steps (no GLB at all) | n/a | n/a | Table quoted 240x75x76 cm as "Bannon UE slot default", never "2K26 measured". Steps default measured from PropsSets (+3.044, 0, ±3.044 m, yaw 45°/135°) but no steps GLB | Tables Props/0006/0007 (+4400/4407–4409); steps Props/0032–0034 | In CAK on VM — `.mcd` not converted; "stage side" corner (−Z vs −X) still unresolved |

Missing entirely: 0 2K26 arena-shell GLBs beyond the ring kit (8 `.cak` packs in hand, geometry unextracted), 806/819 hidden props unconverted, 99 belts / 219 `.bk2` videos / 4,779 clips undecoded, Sketchfab Raw Ring (FoxnomBoy, 15.5k tris, also undownloaded).

Caveats: tri counts for stand-ins changed since the quality doc (sixsided 864→1,224, eightsided ring 1,140→1,620, cage 660→1,140, faceclub ring 864→1,224) — rebuilds added meshes/UVs, geometry still hand-built. Face Club 33-image decode verified by parse, not eye-verified per mesh.

## 2. What got replaced with real 2K26 files (replacements lane, workspace only, no repo push)

### 2a. Bannon four-sided ring — REPLACED with the real 2K26 kit, Bannon-branded
Four new GLBs in `bannon-real-2k26-replacements/glb/`, built by image-byte replacement only (geometry/tris/normals/skins untouched, originals untouched):
- `2k26_ring_mat_bannon.glb` — 464 tris, Bannon blueprint mat (colour avg 104.7,125.9,140.1 → 50.0,51.3,52.4; normal + GI kept)
- `2k26_apron01_bannon.glb` — 3,648 tris, Bannon banner apron
- `2k26_rope_bannon.glb` — 4,145 tris, rope red → Bannon orange (254,122,27 ≈ #ff7a1a), 26 joints kept
- `2k26_turnbuckle_cover_bannon.glb` — 346 tris, pads orange

Old `bannon_ring.glb` (11,610 tris, 0 images, wrong frame y −3.35…+3.35) is superseded, **not deleted**. The prior `bannon_ring.reframed.glb` is not the canonical path (still y 0.087…3.367, x to 4.75, 1 texture). New `bannon2k` harness scene assembles the full kit at true 2K scale (mat top 1.067 m, posts ±2.943 m, ropes 0.46/0.91/1.37 m), 119,788 scene tris.

**Real bug found by eye:** 2K26 mat/apron UVs are v-flipped vs the retexture builders — unrotated art rendered upside-down; a 180° rotation then swapped left/right, proving a vertical flip. Fix is `FLIP_TOP_BOTTOM` on both images; verified upright from hardcam and above. Also fixed a harness bug where the ringkit camera branch swallowed `view==='top'` (every "top" shot was secretly a close shot).

### 2b. Six-sided — VERIFIED, not redone
Real TNA ring rebranded LUCHA ETERNAL (`tna_sixsided_ring_lucha.glb`, 1,490 tris, 19 images) confirmed in hand; re-shot wide/close/top, all PASS. Stand-ins (1,224 tris, 0 images) superseded for LUCHA.

### 2c. Lighting/crowd — partially replaced
Real pieces now wired/rendered: 2K26 LED posts/apron/barricade/titantron in the `bannon2k` assembly; 2K26 arena chair (632 tris) + stadium chair (212 tris) rendered; real textured 2K19 ceiling rig (116,237 tris, 13 images) rendered. **9271 Light Rig / 9108 Pyro / 6058 Arena Seats have NO GLB and NO .mcd anywhere in the workspace** — registry entries only, source `bakedfile01` on the unreachable VM. Their shinobiRig pieces stay procedural and labelled as such.

### 2d. Weapons — correction
13 GLBs = 470,729 tris exactly, but **all 13 in `bannon-weapons-glb/` are GREY (0 images)**. Textured versions live in the separate List 3 set (6/13 textured, 7 grey). Crowbar from the textured set rendered as proof (272 tris, PASS). The two sets disagree on table and casket tri counts — flagged unresolved.

### 2e. Renders (all 1280x720, eye-checked)
11 PNGs in `bannon-real-2k26-replacements/renders/`: `bannon2k_wide/close/top` (PASS — BANNON upright from hardcam and above), `apron_bannon_wide` (PASS — "BANNON / THE ARCHITECT"), `tna_lucha_wide/close/top` (PASS), `realchairs_wide` (PASS), `realrig_wide` (PASS), `weapon_crowbar_wide` (PASS), `ringkit_top` (control). Notes: floor slab reads very bright vs the dark rig (real 2K26 floor under key light); near-left turnbuckle covers read as floating orange pads because the post behind is black-on-black (pre-existing ringkit placement). No render is grey-as-finished.

Files: record `bannon-real-2k26-replacements.md`; GLBs in `bannon-real-2k26-replacements/glb/`; scripts `work/build_bannon_kit.py`, `work/shoot_replacements.py`; harness edits `bannon-rings-6-8/viewer/render.html` (`bannon2k` rig + 5 new scenes, top-view fix, JS syntax-checked) + viewer symlinks/crowbar copy. No other workspace files modified; no originals deleted.

## 3. Could NOT replace (and why)
- **Eight-sided cage: BLOCKED** — Sketchfab MMA Octagon (wesamtufail, CC-BY, 3.7k tris) needs a free Sketchfab login; generic subagent cannot do browser login. Not downloaded, not faked. The 3DAssets.dev alternatives in hand are 0-image parts, not a cage. Needs a browser lane.
- Eight-sided roped ring: no real source exists (three lanes agree) — stays Bannon-original, labelled.
- 9271/9108/6058: need VM restore + Aurora CAK Foundry (Windows-only, Oodle from owner's 2K26 install) + `mcd2glb`.
- 7 grey weapons: need the `.mtls` parsing pass; mattress texture: CAK re-extract or keep-the-flat decision still owed.

## 4. Locked real files — arena .caks (0 of 9 internals listed/extracted)

| `.cak` | Size (B) | Arena / profiles | Extraction step | Blocker → what unblocks it |
|---|---|---|---|---|
| `Rev_Free_Pack_2026.cak` | 532,799,912 | Elimination Chamber 2026 (183), Raw 2026 MSG 188 / NG 186 / RTW 181, SmackDown MSG 189 / NG 187 / RTW 182 | Aurora on Windows → list → extract → YOBJ→GLB → re-skin → picker | FDIR/RVFREE01 opaque on Linux; Aurora release URL 404; needs Oodle from owner's 2K26 install (142 GB) + Windows host → owner fetches Aurora v1.7.5 from Patreon / Discord + provides Windows host + 2K26 install/Oodle |
| `fbx_Colosseum_Flat.cak` | 277,716,278 | THE COLOSSEUM — 2 byte-identical 598 B profiles; sand floor, travertine stands, torches, emperor's box, baked lighting; most buildable | Aurora → extract → YOBJ→GLB → slot + re-skin; in-game: `.cak` in `WWE 2K26\mods`, import profile in TRIBUTE, BakeMe-bake; restore stock `gamejptclconfig.jsfb` or crash on load | Same Aurora/Oodle/Windows blocker |
| `WRESTLEMANIA_42_MF.cak` | 239,209,480 | WrestleMania 42 MetLife — slots 990 Sat Afternoon, 991 Sat Night, 992 Sun Night, 993 Sun Afternoon | Aurora → extract → YOBJ→GLB → re-skin | Same Aurora blocker + new SDB hashes must be created on install |
| `TLC2009_SEs.cak` | 148,970,023 | TLC 2009 — slot 888, PPV/LARGE VENUE; `TLC2009.propsprofile` (2,726 B) in hand: 45 prop placements, the only placed-prop data for any mod arena | Aurora → extract → YOBJ→GLB → wire 45 placements | Same Aurora blocker |
| `BITW_WM20.cak` | 94,008,179 | WrestleMania 20 — slot 4, WRESTLEMANIA/LARGE VENUE; `Old_WWElogo_Cover.propmaps` | Aurora → extract → YOBJ→GLB → re-skin | Same Aurora blocker |
| `RedWolf_5_HIAC09.cak` | 75,634,723 | Hell in a Cell 2009 — slot 905, PPV; only profile with `ATTITUDE ERA SCRATCH LOGO`; Chamber 183xx part_slots | Aurora → extract → YOBJ→GLB → re-skin | Same Aurora blocker |
| `RedWolf_1_WrestleMania30.cak` | 23,220,852 | WrestleMania 30 — no `.arenaprofile` shipped; one `LED_Arena_010_e` string visible | Aurora → extract → find/make a profile first → re-skin | Same Aurora blocker + missing profile |
| `ERAS.cak` (in `eras-2k26-b4g.zip`) | 1,971,545,607 uncompressed; archive 1,588,452,459 B | ERAS 26 V4 — 24 profiles, slots 801–824: WM 1–12 (801–812), NWA on TBS 813, Sat Night 94/95 (814/815), MGM 816, Bash at the Beach 95 (817), World War 3 (818), Halloween Havoc 98/99 (819/820), Starrcade 93 (821), Raw 93 (822), Boston Garden 88 (823), Collision in Korea 95 (824). Profiles + `.sharesdb` extracted/readable; geometry locked | Aurora → extract → YOBJ→GLB per arena (24) → re-skin | Same Aurora blocker; archive itself no longer blocked |
| `LIGHTTUBE.cak` | 1,275 | Simple Light Tube Deathmatch propset — stub, not an arena; ships `PropsPositions.jsfb` 2,360 B + `PropsSet_ExtremeRules.jsfb` 32 B | In-game install (mods + BakeMe files, Extreme Rules match) | Windows game install only; no Aurora extraction needed |

Arena `.cak` total ≈ 3.36 GB. Extraction order conflict to flag: Rev Chamber first, then HIAC → TLC → WM42/20/30 → Colosseum → ERAS (phone-PWA doc) vs Colosseum first (CAK report go-ahead). Rev pack also holds Windows-only `revap_plug_free.asi`/`.dlp` (34,816 B each, inventoried only, never executed). OG Elimination Chamber pack is dead (1,652 B HTML 404); Rev Chamber 2026 is the replacement in hand.

## 5. Locked real files — extraction ceiling, props, non-geometry

- **7 unknown CAKs `bf51/56/57/60/61/80/100`: 95.94 GB, 87.6% of CAK bytes.** Disk relief (13–22 GB free each, one at a time) → `unarc` (proven, bf03 in 17 min 2026-11-20; not on PATH now) → TOC-read `tools/2k26-coverage/catcak.js` → delete CAK → next; Aurora/BakeIT.Core only. VM disk was 100% / 3.6 MB free 2026-11-20; Aurora not in hand (`bannon-sdks/modding-tools/aurora-cak-foundry/` empty). bf51/bf80 = hi-res textures, bf61/bf100 = smaller textures, bf56/57/60 fully unknown.
- **15th Steam CAK: ~12 GB**, number/contents not public. Post-v1.06 patch, SteamDB depot 3717071, manifest 25 Aug 2026: 15 CAKs / 113.90 GiB vs v1.06 14 CAKs / 128.35 GiB total.
- **`bakedfile01.cak` (bf01): listing only in hand.** `extract_props.txt`: 4,992 files, 821 `Props/` dirs, 823 `.mcd`, 2,221 `.dds`, 738 `.hkt`, 278 `.jsfb`, 103 `.ycl`. Only 2K26 arena geometry in hand is the 17-file ring kit (~30 MB); no shell/stage/ramp/tron GLB exists. VM-only `.mcd`s; no SSH path from sandbox (blocked by sandbox egress proxy).
- **806 unconverted props (819 real; 809 with `.mcd` 422.96 MB; 533 `.hkt`; 2,221 `.dds` ~3.4 GB; 254 PropConfig `.jsfb`).** By category: entrance/costume 242, backstage 151, weapon 149, arena furniture 88, vehicle 59, food/misc 38, cage/structure 32, crowd/signage 19, ring piece 14, unknown 27. Chain: `mcd2glb` (use `mcd2glb_dup.py` — stock tool dropped the casket's 45k-tri main mesh) → `measure_glb.py` → `.dds`→WebP → `.hkt`→Rapier rebuild (never ship Havok) → PropConfig via `jsfb-walk.js` → register → BOTH deploy lists → PR → `phone_play`. VM-only; 0 `.mcd` in workspace; converter is repo-only. 0/819 in any picker, 0/819 as GLB in repo. "Hidden" is provisional (800/819 not in any creator list in hand; 19 creator-known) — exact library needs 88 PropsSets decoded to prop ids or an in-game menu check. **806 vs 796 reconciled: 806 have no GLB, 796 of those have a `.mcd`; the other 10 have no `.mcd`.**
- Top locked props: `6058_Arena_Seats` 45.59 MB / 34 tex; `9361_Truck_316` 24.21 MB (2 `.mcd`s); `6312_Elimination_Chamber2017` 12.38 MB / 22 tex; `2067_Hell_in_the_Cell_Rust` 9.23 MB; `2754_Goldberg_Backstage` 7.70 MB / 59 tex; `9234_Balloon_Arch` 5.04 MB; `9301_M4_Tank` 4.33 MB; `6315_Chamber2017_Game` 4.25 MB; `6454_Ambulance` 3.34 MB; `2501_Eddie_Convertible` 3.35 MB (2502/2503 same-mesh variants, ship one); `9437_Time_Bomb` 3.22 MB; `2080_Wargames_Cage` 3.08 MB; `9288_Large_Cage` 2.98 MB; `2064_Real_size_Steel_Cage` 2.19 MB; `2511_Elimination_Chamber` 1.80 MB; `9435_Shark_Cage` 283 KB.
- 12 props with no `.mcd`: HIAC collision-only 0193/0194/0199/0200 (`.hkt` only, no mesh — do not ship as geometry); reskin-only 4044/4132/4225/4327; `0170_table` (dup of 0005); `2974_Naomi_Jacket` (21.96 MB Alembic cloth).
- Announce table `0006_Announcer_Table` (534,088 B, 8 `.dds`, `.hkt` x3) + `0007_Announcer_Table_Cover` (112,928 B, 6 `.dds`, `.hkt` x2). VM-only. **240x75x76 cm is the Bannon UE slot default, NOT a 2K26 mesh measurement** — never quote it as measured.
- Undecoded clips: **4,779 / 4,829**; 932 verified moves (774 named); 26 banks; 93,859,816 compressed bytes. AnimIT K26 decoder (vendored repo, MIT, .NET 8 harness). VM-only; decoder repo-only, not in workspace. 72 decoded-but-unlanded clips in a lane workdir, not in repo. Order: idle/walk/run, then strikes/grapples/slams. Paired moves via J_Opponent; dive gap + submission gap open.
- Belts: **99 belts, 2.3 GB geometry, unextracted** (bf01/02/03). Videos: **219 `.bk2`, 5.45 GB** (FFmpeg cannot decode Bink 2; RAD Video Tools 2026.11 decodes for study, commercial encoder licence quote-only; web build ships MP4).
- Tier 0 `.jsfb`: 8 bf02 files ~1.1 MB, already extracted on VM. Note: a later lane records A1 done 2026-11-20 — verify before re-running; remaining work is append, not re-decode.
- Sdb names: 12+6 Orion `.sdb` encrypted, 0 decoded in older record; later lane records Sdb done 2026-11-21 (PR #227, AuroraForge 2.2.25, 714,104 strings) — verify first. PR #385 "247 slots unmasked" is a name-join, not "Sdb decoded".
- UI/menus, systems, Island, PropsSets, characters: UI 8,073 paths, 83 screens (1/83 parsed), 96 projects, 29 state machines, 48 tiles (31/48 mapped). Systems: 16 score 0, 12 score 1, 0 score 2 (GhostWriter 22 files highest-value missing). Island: 408 `.jsfb` decoded but `Story_*.jsfb` x16, Ranks/Towers/Events/Badges, `Subtitle_Orion.jsfb` have NO SOURCE anywhere. PropsSets: 88 decoded, only Prop 32 censused. Characters: 936 charIds; 80 stock GLBs to texture.
- Whole game (v1.06, stale): mapped 38.5%, extracted ≤1.8%, decoded ≤0.2%.

## 6. Phone / PWA budget — per real file

Budget: current Wave 5 phone state **617,185 tris / 77 skinned / 75 shader programs** (412x915); budget **~150k tris total, skinned = wrestlers + ref only, <60 shader programs** (75 already over); cut ~467k (~76%). Revised allocation: fighters+ref ≤54k (18k each) + ring ≤36k + arena ≤25k stretch / ≤30k accept + crowd ≤25k + UI/props/slack 10k = **150k stretch / 155k accept — over by 5k, take it from crowd/arena, not the ring**. Decimation does not cut mesh/draw-call count (ring stays ~135 meshes). No LOD system, no impostor code, no KTX2 exists. Ship phone GLBs as a separate decimated set (e.g. `assets/models/2k26/phone/`), never overwriting the full-quality reference set. Every new GLB dir must go in BOTH deploy lists or it 404s on phone/APK (WHOLE_DIRS at `eb352e4` is still just `["assets/moves/clips", "assets/mocap"]`).

2K26 ring kit: placed 121,076 tris file / 119,360 rendered (`dress()` removes 1,716 tris).

| Part | Tris (file / placed) | Texture MB | Phone target | Measured trial → verdict |
|---|---|---|---|---|
| Rope x12 | 4,145 / 49,740 (rendered 48,768) | colour+normal 512x256 (327 KB) | 4,800 (400/span) | `--tris=1000` → **980/span** (11,760 total), 26 joints preserved. **400/span NOT reached at error 0.001** — looser error or procedural 8-sided rebuild |
| Barricade modern LED | **48,448** | 6 images, straight-panel normal 2048² **5.67 MB**; file 10.0 MB | 8,000 (plan) / 12,000 (trial) | `--tris=12000` → **35,551** (−27%; byte win mostly WebP). **12k NOT reached at error 0.001** — error-bound limited, no single driver mesh (top `polySurface52` 5,698). **Whole ring budget hinges on unproven barricade 12k.** Do NOT swap in `barricade_full_a/b` (38/40 tris, flat LED strip) |
| Turnbuckles x12 / covers x12 | 842 / 10,104; 346 / 4,152 | 512² colour (+596 KB normal on cover) | 3,600 (300 ea) / 1,800 (150 ea) | Targets, **NOT run** |
| LED corner posts | 3,876 (rendered 3,852) | LED 256² + post 1024x512 | 2,000 | Target NOT run; texture pass **rejected by tool's own verify** (prims 4→3) — investigate `prune()` |
| LED apron x4 / mat / floor / mattress / titantron | 432 / 464 / 1,197 / 1,003 / 364 | mat normal 2048² **4.87 MB**; apron normal 2048x512 **2.14 MB**; floor normal 1.96 MB; tron metal normal 2.07 MB; ~30 MB embedded images in the 17 kit GLBs, mostly normal PNGs | Keep | Do not decimate mat/floor (colliders); LED apron UVs remapped by `applyScreenArt()`. Texture pass: mat 5.0→0.53 MB PASS (GI 64x64 dropped, no rendered loss); fabric apron 2.4→0.26 MB PASS. **Titantron texture pass DO NOT SHIP — silently drops the screen texture (`Stage_Tron_01`) and `caa_ptn_1`; tool reported success** |
| **Ring total after trials** | **119,360 → 69,455** (rope+barricade, file-level, NOT a phone saving — no fresh `phone_play` census run) | — | ≤36k | **Still over 36k.** + turnbuckle/cover/post targets (NOT run) → ~57,347, still over ≤40k. + barricade at 12k (NOT measured) → ~33,796, under 36k |

Converted weapons (workspace only, NOT in repo; still owed `.dds`→WebP, `.hkt`→Rapier, decimation): `0005_table` 40,989; `0046_Safety_Cone` **142,433**; `4112_kendo` 3,728; `4124_icepick` 1,312; `4125_clown_shoe` 4,126; `4128_crowbar` 272; `4328_RR_chair` 13,922; `4412_Large_Door` **146,073**; `6333_guitar` 70,703; `7962_microphone` 412; `9299_casket` 46,054; `9426_thumbtack` 109; `9431_pouch` 596. Proposed ≤~30k/weapon budget is **not yet an owner decision**.

Too heavy to ship as-is: cone 142,433 (~23% of old 617k budget; meshopt stalls ~109k, Blender Decimate 0.2 → 70,719, still over — manual retopo or acceptance); door 146,073 (~23%; **proven fix:** weld → simplify 0.10/0.01 → **29,751 tris, 6.85→1.62 MB**); guitar 70,703; casket 46,054; table 40,989; barricade 48,448 (measured floor 35,551); rope 48,768 rendered (floor 980/span); ceiling light `arceilinglight00007.glb` **116,237 tris, 0 textures** (bigger than the whole ring); RAW/SD shells `arstadium00029/00022` 162,604/162,603 tris, 216/215 materials, 0 textures (optimizer `--tris=30000 --dry` **rejected**, nodes 216→201 — bake skins first, fix `prune()`, or per-part `decimate_mesh.cjs`); floor 78,380 / entrance 83,244 / NXT entrance 60,852, all 0 textures; WM bowl `arstadium00011` 24,557 tris (inside arena target on tris, but 0 textures + 148 materials); `6058_Arena_Seats` 45.59 MB `.mcd`, 34 textures, tris/texture MB unknown until conversion — split by stand + heavy decimation. 2K19 texture embed recorded DONE but with a denominator discrepancy (729/775 vs 781/866 — flag for spot-check, quote neither as final); 46 unmapped meshes need a VM re-harvest or fallback decision. Crowd: FIX 3 ~110 tris/fan unverified in live brick; target ≤25k, impostors (~20 tris/fan far) do not exist yet. Face Club arena 7,719 tris, 0 images in older record (now 85% textured, see §0). TNA six-sided real geometry now in hand (1,482 tris) — the older "still locked (PHM/Ghidra on VM)" line is superseded for ORLANDO; other venues still locked.

## 7. Owner-action checklist (what unblocks the rest)
1. VM SSH / fine-grained PAT (browser, or VM key via Secure Vault, never chat) — a GitHub sign-in browser task is in flight.
2. The 3 A3 script names (not in repo).
3. Aurora binary from Patreon/Discord, verify SHA.
4. Windows host + 2K26 install/Oodle — Azure B2s Windows $0.0496/hr recommended, Oracle has no Always Free Windows ($0.092/OCPU-hr).
5. 2K25 Steam $59.99 before ~early-2027 delisting if wanted, skip 2K22–24 reseller keys ($422–$1,210).
6. Free Sketchfab/Epic account for MMA Octagon (CC-BY, 3.7k tris) + free Patreon sign-in for DUST pack (free post verified, PAID-LIST-ONLY label stale).
7. Merge queue review and web-upgrade→main sync.
8. Decisions: TNA 3.5 GB hosting route, Face Club textured-GLB overwrite, per-prop tri budget, extraction-order conflict, rope-skinned question, mattress keep-the-flat vs re-extract, 2K19 embed denominator spot-check.

## 8. What is NOT done / not claimed
- Nothing in this run was pushed to the repo, appended to `BANNON_v150.html`, or merged to main. All replacements are workspace-only. Live state remains ring kit (PR #351) + chop clip 4662 (PR #353) only.
- No clip is claimed decoded, no model claimed fighting, no FK check claimed beyond the lanes' own records.
- Merged ≠ live is still the biggest blocker (show/mode PRs merged to `web-upgrade`, none appended to `BANNON_v150.html`).
