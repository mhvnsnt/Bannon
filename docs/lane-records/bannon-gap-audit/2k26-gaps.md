# 2K26 Data Gaps — itemized missing list for the Bannon gap audit

**Lane:** 2K26 data gap lane (read-only; catalogs analyzed, nothing extracted, nothing pushed)
**Date:** 2026-11-21 ~17:15 EST · **Version measured:** WWE 2K26 v1.06 (FitGirl / GameDrive)
**Deliverable:** `~/workspace/bannon-gap-audit/2k26-gaps.md` (this file)

## How to read this

Every item gives: **Source** (CAK + path pattern), **Has** (what Bannon holds today),
**Missing** (what it doesn't), **Needs** — one or more of:

- **PULL** — get the file out of a CAK / bin and into a repo (extraction work)
- **WIRE** — decoded data exists somewhere but is not in the engine / not joined
- **BUILD** — engine work to use the data once it exists (no file will fix it alone)

**Merge-state caveat (CORRECTED by the audit coordinator 2026-11-21 ~17:25 EST,
live GitHub API check):** `muse/web-upgrade` head is `87b5a42a` (#222 merged
2026-11-21T22:05:21Z). **PRs #169, #170, #174, #178, #188, #194, #209, #210
are MERGED into `muse/web-upgrade`** — all eight show
`merged_at=2026-11-21T18:24:59Z` (13:24:59 EST), base `muse/web-upgrade`.
The lane's original note (below, struck through in spirit) mistook the
10:34 EST bulk-close event for the current state: the PRs were re-opened
~13:22 EST and batch-merged at 13:24:59 EST. **Read every "VERIFY" mark
in this doc that rests on those eight PRs as "MERGED — content is on the
branch by merge; path-level presence in the live engine file is the
engine-state lane's check, not a merge question."** The remaining open
2K26 PRs are #224 (jtables, conflicted), #231 (AnimIT clips, conflicted),
#260 (ring kit), #266 (crowd), #264 (converter Euler fix), #268 (body
morph), #218 (26 arenas), plus #259/#239/#258/#256/#265/#271/#269/#274/#262.

**Disk / source state (FitGirl unpack lane, 2026-11-21 ~19:57 UTC):** fg-01/02/03/04
all md5-verified and test-clean except **bf51, genuinely corrupt ~20% in** (a
FitGirl defect — the bin's md5 matches, so re-download cannot fix it). bf52/60/61/80
are unreachable behind bf51's corruption in the same solid block; recovery is the
DODI 2K26 v1.06 repack (10–13 peers, staged paused, needs the +200 GB expansion)
or Steam (needs Mars's ruling — conflicts with "2K26 NOT from Steam"). fg-02's
bf56/57/90 test CLEAN, extraction queued post-expansion (one 2 h unfiltered run).
bf100 extraction aborted on disk, re-queued post-expansion. bf01/02/50 extracted +
catalogued (bf01 deleted after cataloguing; bf02 + bf50 staged KEEP on the VM).

## Headline (measured by this lane over all 7 catalogs)

| Rung | Amount |
|---|---|
| Catalogued (7 CAKs: 00/01/02/03/50/52/90) | **52,119 files / 60.71 GB expanded** |
| Uncatalogued (7 CAKs: 51/56/57/60/61/80/100) | **95.94 GB stored**, contents unknown except PortIT's texture IDs |
| Extracted (VM subsets, COVERAGE.md) | 7,100 files / 2.90 GB — **13.6% of known files, ≤1.8% of the game** |
| Decoded + verified | ~0.36 GB — **≤0.2%** |
| Merged into `muse/web-upgrade` (2K26 data) | Only the #220/#221/#222/#225/#226/#227/#255/#257 content — see items |

## Catalog counts measured by this lane (7 catalogs)

| Type | Files | Expanded | Bannon's position |
|---|---|---|---|
| `.jsfb` (data tables) | 28,290 | 1.76 GB | A handful decoded; ~27,000+ untouched |
| `.tex!` → `.dds` (textures) | 16,461 | 20.40 GB | 1,109 extracted (6.7%); ~64 embedded in #260; rest 0 |
| `.mcd` (models) | 1,464 | 1.92 GB | 157 extracted; 119 GLBs converted (workdir + waves) |
| `.clips` (animation banks) | 799 | 3.17 GB | 151 extracted; 169 clips decoded, 97 landed, **0 playable** |
| `.mtls` (materials) | 1,466 | ~0 | 483 extracted (46.9%) |
| `.mskinfo` | 1,049 | ~0 | 1 extracted |
| `.bk2` (video) | 219 | 5.45 GB | **0 pulled** |
| `.pck` (sound banks) | 90 | 27.36 GB | **0 samples pulled** |
| `.adefs` (anim defs) | 157 | 28.4 MB | 155 extracted (98.7%) |
| `.cacd` (belt data) | 243 | 31.1 MB | 0 decoded |
| `.xloc` (SDB) | 18 | 0.10 GB | 12 `.sdb` decoded (714,104 strings) |
| `.mkrs` | 246 | ~0 | 0 |
| `.ycl!` | 189 | 0.03 GB | 59 extracted |
| `.hkt` | 871 | — | 19 extracted (2.2%) |

Top folders (files / expanded): Cutscene 12,728 / 28 MB · UI 6,544 / 5.89 GB ·
Logo 5,285 / 0.92 GB · Props 4,992 / 3.74 GB · Characters 4,309 / 7.64 GB ·
Belts 4,147 / 1.47 GB · Features 3,379 / 11 MB · Arena 3,306 / 0.30 GB ·
LightShow 1,255 / 5.5 MB · Particle 1,167 / 0.18 GB · Animation 958 / 3.17 GB ·
Audience 880 / 3.99 GB · Environment 772 / 0.9 MB · Movies 651 / 5.26 GB ·
Orion 226 / 4.1 MB · CAS 198 / 41 MB · sound 90 / 27.36 GB · Sdb 19 / 98 MB.

---

## 1. Stock wrestler models (.mcd) — the core gap

**Source:** Tier 4 CAKs bf51/56/57/60/61/80/100 (bf52 is catalogued: pure textures,
2,514 `.dds` + 1 `.tdb`, no `.mcd`; bf90 is all `.bk2` video). Path pattern:
`Characters/<charId>_<Name>/<Attire>/BaseModel/*.mcd` (overlay rule: higher CAK wins).

**Has:** 40 character slots in hand — 10 current wrestlers (CM Punk 312, Jey Uso 333,
Roman Reigns 368, Alexa Bliss 620, Nia Jax 629, Liv Morgan 734, Bianca Belair 753,
Iyo Sky 814, Rhea Ripley 816, Cody Rhodes 1025), 24 referees, 6 announcers/staff.
119 GLBs / 57 characters converted (models workdir + wave lanes; Sting/Toxin 7
attires, Locomotive 7 attires via mods). 71 character folders with a `.mcd` exist
in the known catalogs (bf01 70 BaseModel folders, bf03 67 — mostly the same refs/
announcers/10 wrestlers); 147 distinct `Characters/` top folders total.

**Missing:** **894 of 936 charId slots have no `.mcd` located in any catalog held**
(stock audit, PR #234). All **43 STOCK `.mcd` slots Bannon needs for its book
characters** (30 people: Austin 101, Angle 105, RVD 116, Undertaker 103/210/962/1412,
Kane 107/348/951, Rock 100/344/1157/1413/1497, all four Foley personas 144/245/246/247,
Lesnar 343/1423, Eddie 118/957, Abyss 1347, New Jack 1349, Khali 419, Muta 1117,
Boogeyman 970, Lita 124, Fénix 1453, Vader 337, etc.) — **0 of 43 in hand**.
1 slot sits in a catalogued CAK (Referee F 2 00, charId 261, bf01) and is
extractable now.

**Needs:** **PULL** — catalog bf56/57/100 (fg-02 clean + bf100 clean, gated on the
+200 GB expansion), then extract the stock `.mcd` set; recover bf51/52/60/61/80
via the DODI repack (or Steam with Mars's ruling). Then **WIRE** — convert with
the fixed converter (PR #264: Euler ZYX + pal guard + weight fix — **open, not
merged**; every GLB converted before it has a scrambled skeleton) and land on the
2K26 175-joint rig. **Do not re-convert with the old converter.**

## 2. Character textures (HD + standard)

**Source:** bf51/80 = high-res textures, bf61/100 = smaller textures (PortIT
`CakeSource.cs`); bf52 catalogued (1,796 `Characters/` `.dds`); bf01/bf03 hold
982 more. `Characters/` total: **2,778 `.dds` / 6.54 GB**, of which **947 are
`_nrm` normal maps**. `Characters/_Shared`: 57 files / 105.6 MB (bf01 43 + bf03 14).

**Has:** 1,109 `.dds` extracted (6.7% of 16,461); 64 `.dds` decoded + embedded in
the #260 ring kit (arena parts only). Converted character GLBs are **untextured**
except the wave lanes' textured work (Sting, Locomotive, C_00's shirt).

**Missing:** ~15,350 `.dds` unextracted, including **all HD character textures**
(bf51/80, unreachable/corrupt) and all bf61/100 smaller textures. 947 character
`_nrm` files: effectively 0 applied to character GLBs.

**Needs:** **PULL** (same Tier 4 recovery as §1) + **WIRE** (texture pass over
converted GLBs; PortIT/BakeIT already converts `.tex` → DDS — use it, don't
hand-build). **BUILD** — none; the GLB pipeline already embeds textures once pulled.

## 3. Arena data — 2K26 arena .jsfb + arena geometry

**Source:** `Arena/` — **3,306 files / 0.30 GB** (bf01 2,301 + bf02 2 + bf03 1,003):
**2,884 `.jsfb`**, 288 `.dds`, 39 `.mcd`, 51 `.mtls`. 8 distinct `Arena/` subfolders.
Plus `CAA/CAAParameters.jsfb` (75,568 B, bf01) and `CreateShow/` (42 files).

**Has:** Ring kit from 39 arena `.mcd` sources — PR #260 (open): 17 textured GLBs
(ring_mat, 2 aprons, LED apron, posts, turnbuckles ×12, 25-bone skinned ropes ×12,
LED barricades, Titantron, 2 crowd chairs), BANNON_RING_2K brick, harness 68/68.
37 community `.arenaprofile` profiles decoded (PR #188 — **closed unmerged**;
VERIFY whether the profiles reached the game via #220). 2K19 arena shells in PR
#209 (**closed unmerged**; content believed in via #220 — VERIFY). 18 presets +
3 themes + 5 envs in PR #218 (**still open**). Scale brick from #178 (**closed
unmerged**; SCALE_2K is live in the game, so its content is believed in via #220 —
VERIFY).

**Missing:** **0 of 2,884 arena `.jsfb` decoded** — no real 2K26 arena layout,
seating, ramp, stage, or arena-assembly data in the engine. 2K26 arena shells
(geometry) still missing — current arenas use the 2K19 substitute. Per-show /
per-promotion ring colors (Mars 2026-11-21 ~17:03 order) not built. Ring assembly
from the game's own layout data (Mars ~17:00 order) not done — current ring kit
is placed, not assembled from 2K's layout tables. In-game verification for #260
still owed (v3 deploy).

**Needs:** **PULL** — extract the arena `.jsfb` set from bf01/bf03 subsets (already
on the VM in part; bf01 needs re-extract — it was deleted after cataloguing) +
arena `.mcd`/`.dds` (39 + 288 files, small). **WIRE** — decode arena layout tables,
build the 2K-assembly ring builder (ring-assembly lane in flight). **BUILD** —
per-show/per-promotion color system; 2K26 lighting (see §17).

## 4. Crowd — bodies, faces, normals, animation, AI

**Source:** `Audience/` — **880 files / 3.99 GB** (bf01 783 + bf03 97): 22 `.mcd`,
723 `.dds`, 113 `.jsfb`, 22 `.mtls`. Bodies: `Audience/{Man_00..06,Female_00..03,
Child_00..02}/{M|F|C}_0X.mcd` (14 bodies). Animation: `Animation/animbanks/ingame/
crowd/crowd.clips` (bf01 + bf03). AI: `AI/BehaviorTree/CrowdAI/CrowdAI.jsfb`
(bf01 + bf03). Defs: `Audience/AudienceDefs.jsfb` (×2), `Audience/AudienceDefs/`
(5 files), `Audience/Animation/LegacyActLookup.jsfb`.

**Has:** **1 of 14 bodies** — C_00 (child), re-converted with the Euler fix,
textured with the real `c_00_b0_color` shirt map, seated pose measured (seat height
0.145 m), PR #266 (open, mergeable, head 758413ba). Body registry lists the other
13 as MISSING (never silently replaced). Crowd layout + scale from #177/#178
(live). 6 shirt packs landed, 296 `.dds` in community-textures/.

**Missing:**
- **13 of 14 crowd bodies** (M_00–M_06, F_00–F_03, C_01, C_02) — `.mcd` files are
  in bf01's catalog and extractable, but unextracted. A C_00-only crowd is all
  children, so the real-body crowd stays opt-in preview.
- **All head textures** — measured in catalogs: **28 `_h0` files** (bf01) in
  `Audience/`; the crowd lane counts **167 head-texture paths** (likely
  `.mtls`-referenced, incl. paths outside the known catalogs — discrepancy
  unresolved; the catalog-measured 28 are the floor). C_00's head is flat today.
- **All normal maps** — measured: **52 `_nrm`** in `Audience/` (bf01); the crowd
  lane counts **131 `_nrm` paths** (same caveat as above). 0 applied.
- **Crowd animation**: `crowd.clips` (bf01 + bf03 copies) — not extracted, not
  decoded. Crowd arms are static in v1.
- **CrowdAI**: `CrowdAI.jsfb` (bf01 + bf03) — not extracted, not decoded. No
  crowd AI / reactions in the engine.
- **Crowd props**: 8 prop `.mcd` in bf01 (`Prop/board/00/board.mcd`,
  `Prop/Camera/00/Camera.mcd`, 2× `CameraFlash`, 3× `FoamHand` 03/04/05,
  `Prop/Mobile/00/Mobile.mcd`) — 0 pulled. No signs/boards in the crowd.
- **Audience defs**: `AudienceDefs.jsfb` + `AudienceTextureParameters` (52 files)
  — not decoded.

**Needs:** **PULL** — the 13 body `.mcd` + 723 `.dds` + `crowd.clips` +
`CrowdAI.jsfb` from bf01 (all catalogued; bf01 re-extract needed — 21-min
whole-block walk per file set). **WIRE** — convert bodies with the fixed converter,
apply head textures + normals, decode `crowd.clips` + CrowdAI, land props.
**BUILD** — crowd animation system + crowd AI reactions + sign/prop spawning.
Face-texture hunt lane (a2316089) is in flight for the head textures.

## 5. Creation parts (CAW) — 14,440 parts, named but not built

**Source:** `CAS/jtables/` — **58 files / 13.0 MB** (bf01 5 + bf02 50 + bf03 3);
54 jtable categories. `CAS/SuperstarDataTable.jsfb` (bf02),
`UI/Screens/CAS/CAS_Screens.jsfb` (bf02, 0.2 MB). Part geometry: **no `.mcd`
under `CAS/`** — part models live in `Characters/` attire folders + Tier 4 CAKs
(unlocated).

**Has:** 54/54 categories decoded (PR #224 — **open + conflicted**, not merged):
**14,440 parts, ID-only** in `src/data/caw2k26-parts.ts`. **14,404 / 14,404 named
(100%)** via PR #255 (**merged**): the game's own `"Category NNN"` scheme from
66 SDB `"%03d"` format strings (e.g. Hair 015). **12,333 / 14,404 internal keys
verified (85.6%)** — f13 = FNV-1a-64 of `cas_<category>_<id:05d>` (cracked).
Wiring brick + runtime parts JSON (14,440 parts) in PR #257 (**merged**). Island
registry join: 2,819/2,837 rows match jtable parts (99.4%).

**Missing:**
- **2,071 parts (14.4%) without a verified internal key** — key format resists
  all tried variants. Unblocker: `CAS_Screens.jsfb` (bf02 — **extracted 2026-11-21
  18:13 UTC, staged on the VM**) + part asset filenames. Join still to run.
- **Per-part descriptive names** ("Ponytail", "Mohawk") — **proven absent from the
  SDB** (0 joins; the SDB holds no per-part display names). Only fix is part-asset
  filenames when Tier 4 lands, or accept "Category NNN".
- **Part geometry: 0** — no CAS part `.mcd`/`.mtls`/`.dds` pulled or converted.
  The creator lists parts it cannot render.
- **6 body-morph sliders missing in Bannon**: back, buttocks, armsUpper, armsLower,
  legsUpper, legsLower (12 morph regions mapped; PR #268 body-morph unlock is open).
- **Face deformation**: 9 tables mapped, not wired into the creator.
- **CAS-adjacent systems** (17: defaults/archetypes/personas, FullBodyPaintingBrushes,
  materials, cameras/poses, body-type matrix, part tags, LicensedItemTable, samples,
  CorrelationControl, SuperstarDataTable, _MasterLookupList, _Global, NGSS,
  thumbnails, body adjust, face structure, general) — inventoried in PR #174
  (**closed unmerged** — VERIFY whether the registry reached the game via #220).
- **Face paint wearing off** during matches (Mars ~17:05 order) — not built.
- **Full customization system** (clothes/attires/colors/logos/face paint — Mars
  ~17:05 order) — engine lane in flight on #268 + #255 + #257 + CAS_Screens.jsfb.

**Needs:** **PULL** — part geometry from Tier 4 + `Characters/` attire folders.
**WIRE** — run the 2,071-key join against CAS_Screens.jsfb (now in hand); merge
#224; wire morph sliders + face tables. **BUILD** — creator rendering of parts,
face-paint wear system, full customization UI (arcade owns the 2K26 EDIT screens).

## 6. Movesets + AnimIT clips — linkage done, playback at zero

**Source:** `Animation/` — **799 `.clips` / 3.17 GB** (bf01 509 + bf03 290):
Acts 612, animbanks 81, CaeAdvanced 106. `.adefs`: **157 files** (bf01 76 +
bf03 81). Moveset tables: `Roster/CharMoveSetDataTable.jsfb` + `MoveSetPatch.jsfb`
(bf02), `CAM/MoveData.jsfb` (12,436 B, bf01), `CAM/PreviewData.jsfb` (14,336 B,
bf01), `CAM/Features/SwapMoveSlotData.jsfb` (1,024 B, bf01),
`UI/Projects/2K21_CREATE/create_moveset/` (13 layout files, bf01 — confirmed
present, see §11).

**Has:** CAMMoveData decoded: **14,999 records, 8,167 move IDs, 673 wrestlers ×
358 slots** (movesets workdir; branch never landed — VERIFY whether the library
reached the game via #220). Move→clip linkage **8,164 / 8,167 (99.96%)** in PR
#169 (**closed unmerged** — VERIFY). 147 `.clips` parsed (8,015 records),
**194 record-verified (2.4%)**. AnimIT decode: **169 clips decoded, 97 landed,
26 motions, 71.1 MB** (PR #231 — **open + conflicted**). 155/157 `.adefs`
extracted. Moveset fill: 235/358 slots across 209 movesets (pooled library).
Move previews on hover/select in the creator: **not built** (Mars's requirement).

**Missing:**
- **648 of 799 `.clips` files unextracted** (81.1%) — 3.0 GB of animation still
  in the CAKs. Only 151 extracted.
- **Playable 2K26 clips in Bannon: 0.** The 97 landed clips are JSON in
  `assets/moves/2k26/clips-animit/` — decoded + numerically verified, **never seen
  moving in Bannon**. Retarget is the blocker.
- **166-vs-175 joint mapping unresolved** — AnimIT clips are 166-joint 2K26
  skeleton space; the universal rig is 175 joints. The Toxin lane owns this for
  the strike showcase; the general mapping is still open.
- **FK + rotation-frame retarget** from AnimIT clip shape (`{t, q}` per track) to
  Bannon clip shape (`{dur, keys:[{t, pose, bones}]}`) — `toBannonClip()` in #257
  returns `{ok:false, reason:'retarget-pending'}` by design.
- **5,596 TBD + 887 unnamed move records** — move names live in no joined table
  (move_id does not map to SDB ids; name-pass lane scoped it out).
- **Moveset editor move lists** — `CAM/MoveData.jsfb` + `CAM/PreviewData.jsfb`
  values undecoded; swap-move / practice-play / combo-screen / AI-attributes /
  copy-from-superstar features have their layout files (bf01) but no data wiring.
- **CharMoveSetDataTable + MoveSetPatch** (bf02, extracted on VM) — not decoded.

**Needs:** **PULL** — the remaining 648 `.clips` (bf01 re-extract + bf03) +
bf02 moveset tables from the VM staging. **WIRE** — decode the rest via AnimIT's
`ClipDecoder` (community tool, in hand), land the linkage + library in the game
(verify #169/#224-era content first), join move names. **BUILD** — the retarget
(FK + 166→175 mapping + rotation frames) and the moveset-editor features; move
previews on hover/select. This is the single biggest gameplay gap: the moves exist
as data, none play yet.

## 7. SDB text — 714,104 strings decoded, partially wired

**Source:** `Sdb/` — **19 files / 98.2 MB**: 6 main `.sdb` (ARA/ENG/FRA/GER/ITA/SPA)
in bf01 + 6 in bf03 (newer build), 6 `*_Orion.sdb` (bf03), `Sdb/StringDatabases.jsfb`
(bf02). ENG.sdb: 7,103,601 B (bf01) / 7,170,379 B (bf03).

**Has:** **12 `.sdb` decoded — 714,104 strings** (PR #227, **merged**). ENG:
112,310 strings. Wired via PR #257 (**merged**): SDB brick (feature-detecting),
StarPhrases join **63/63**, 66 `"%03d"` format strings driving part names,
Island dialogue join (see §8). Known IDs verified: Spear 1347023978, Suplex
315326906, Sharpshooter 978258772, Sweet Chin Music 3973874651.

**Missing:**
- **401 unnamed charIds** — names live in the decoded ENG.sdb but the charId→name
  join was never run (the #255 name pass did CAW parts + Island dialogue, not
  charIds). The stock audit's 4 POSSIBLE verdicts (charId 1343 Chris, 1097 Matt,
  453 Jay) are still undecided.
- **Move names** — 5,596 TBD + 887 unnamed records (see §6); no move_id→SDB join.
- **Belt display names** — live in Sdb/`.cacd`; belts are still ID-only.
- **Entrance motion names** — 79 of 80 CaeAdvanced motions are ID-only (only 6291
  Bianca Belair named); the SDB join is now possible but not run.
- **UI strings in the engine** — SDB strings are in the repo but the engine's UI
  does not resolve text through them (no SDB refs on web-upgrade before #257; #257
  wires the lookup, UI adoption is follow-up).
- **Team / belt name hash functions** — still unknown.
- **Non-English languages** — ARA/FRA/GER/ITA/SPA decoded (5 more languages) but
  unused; no language switching.
- **bf01 vs bf03 ENG.sdb delta** — the two builds differ by 66,778 B; the delta was
  never diffed (which strings changed between builds is unknown).
- **Subtitle files** — `Subtitles/` 13 files (Promo 329,536 B, Universe 118,656 B,
  Career 19,316 B, Showcase 16,968 B, FTUE, etc.) — 0 decoded.

**Needs:** **WIRE** — run the charId→name join, move-name join, belt-name join,
entrance-motion-name join; adopt SDB lookups in UI; diff the bf01/bf03 SDBs.
**PULL** — subtitle `.jsfb` files from bf01 (small). No new CAK work needed for
the joins — the strings are already in the repo.

## 8. The Island (Orion) — dialogue joined, world missing

**Source:** `Orion/` **226 `.jsfb`** (bf02 12 + bf03 214) + `Features/Orion`
**396 `.jsfb`** (bf03) = **622 files**; 354 DCS files total (bf01 50 + bf02 1 +
bf03 303); `Sdb/*_Orion.sdb` (6 files); `sound/orion*.pck` (bf50); `Orion/` has
**0 `.mcd`** in the known catalogs.

**Has:** PR #226 (**merged**): `island.json` + 6 files (~600 KB) — 32 named
characters, locations, quests-dcs, registries, rewards-matches, public-guide.
PR #255 (**merged**): dialogue join — **2,729 / 3,021 Play_ rows (90.3%)** carry
real dialogue, 100% of f3 pointers resolve in ENG_Orion.sdb (2,690 distinct SDB
ids, 2,486 distinct lines); the 292 non-dialogue rows are all accounted for
(268 PLACEHOLDER, 5 CUSTOM, 4 SFX, 9 SILENCE, 6 real lines / 4 distinct lines
without pointers). PR #257 (**merged**): island content brick; #196 brick QUESTS
ids == #226 story ids (16/16). Island maps onto God Within free roam.

**Missing:**
- **4 real dialogue lines without f3 pointers** (Dahlia Hex, Odette Beaumont,
  Bobby Newton, Byron Saxton — in 3 test files). Pointer lives elsewhere or is
  missing in the data.
- **Island world geometry: 0** — no Orion `.mcd` in any known catalog; world art
  (127 worlds per the sweep) lives in Tier 4 CAKs or `Props/`/`Arena/`.
- **Island NPC models** — 32 named characters have data, no models.
- **Island audio** — `sound/orion*.pck` unextracted; no Island voice/music in Bannon.
- **Quest/match playable wiring** — registries + dialogue only; quests, challenges
  (4), events (3), ranks (3), TowerMode (3), matches (2), rewards (2) are data,
  not playable systems. Story 101A faction anarchy→tradition correction noted but
  verify it was applied.
- **DCS u64s** (`f0f2`/`f0f3`/`f0f10`) — proven NOT per-line hashes (scene/clip-level
  identifiers); their use is still undecoded.
- **26 DCS files with no Play_ rows** (of 247 decoded) — contents unexamined.

**Needs:** **PULL** — Island geometry + audio from Tier 4 (world models) and
fg-03 (orion `.pck`). **WIRE** — the 4 unpointed dialogue lines; quest/match data
into God Within systems. **BUILD** — playable Island quests/matches/ranks in God
Within free roam.

## 9. Audio — 27.36 GB of banks, zero samples in Bannon

**Source:** `sound/` — **90 `.pck` / 27.36 GB** (bf00 1 + bf50 89): 57 `lines_*`
(commentary), 9 `game_*`, 8 `music_*`, 2 `crowdchants_lines`, 2 `ssvo`, 1 each
`crowds`, `ra` (ring announcer, 1.61 GB — largest single bank), `orion`, `sfx`,
`story`, `streaming_install`. Audio tables: `Audio/` **65 files** (bf01 44 +
bf03 21) incl. `AudioMoveData.jsfb` (479,324 B bf01 / 481,580 B bf03),
`MusicList.jsfb` (64,392 B, bf01 + bf03), `LINES_*.adb2` listings, `PyroSFXData.jsfb`
(12,812 B), `VoiceTypes`, `WwiseEvents`, `bank_config`, `BnkPckData`.
`.wem` samples live **inside** the `.pck` Wwise banks — they are not separately
catalogued.

**Has:** Registry only (PR #174 — **closed unmerged**, VERIFY): bank list,
MusicList refs, commentary bank names. bf50 manifest cross-checked PERFECT
against fg-03 (all 89 banks present, 0 missing — the repack's sound set is
complete by the game's own manifest). fg-03 "t" exit 0 — all 90 `.pck` verified
clean in the bin.

**Missing:** **0 audio samples pulled. 0 `.wem` extracted. 0 banks decoded.**
No entrance music, no commentary, no crowd chants, no ring-announcer audio, no
superstar VO, no move-impact audio, no pyro SFX in Bannon. `MusicList.jsfb`
values (entrance music names) undecoded. `AudioMoveData.jsfb` values undecoded.
`LINES_*.adb2` commentary listings undecoded. Jukebox track list missing.

**Needs:** **PULL** — extract fg-03's 90 `.pck` (27 GB, post-expansion decision) +
audio tables from bf01/bf03. **WIRE** — decode Wwise banks (`.wem` extraction is
a solved community problem — ww2ogg/vgmstream class tools; no hand-built decoder),
join `MusicList`/`AudioMoveData`/LINES listings. **BUILD** — Bannon audio engine
hooks (entrance music, commentary triggers, crowd beds, impact sounds).

## 10. Entrances + victories

**Source:** `Entrances/` (bf02, 3 files): `EntranceListData.jsfb` (375,016 B),
`VictoryListData.jsfb` (30,736 B), `SuperStarTronSetup.jsfb` (19,092 B).
`Animation/animbanks/CaeAdvanced/` — **106 `.clips`** (bf01 + bf03). `CAE/` 7 files.
`LightShow/Chases/` — 1,202 files (see §17). `Movies/SS/` titantrons (see §16).
`Cutscene_Light/Entrance/<charId>_<Name>/` per-superstar lighting (bf01).

**Has:** 80 CaeAdvanced motions decoded (155 `.adefs`), registry + brick wired
(PR #174 — **closed unmerged**, VERIFY): motion clips, endFrame, events, SFX;
286 non-move motions summarized (PR #169 — **closed unmerged**, VERIFY). 225
titantron slugs wired. 1,179 light chases inventoried. Brick does single-motion +
3-phase beats (walk-out 60% / ring-in 25% / pose 15%).

**Missing:**
- **Per-wrestler entrance assignments** — `EntranceListData.jsfb` (bf02) is
  **extracted on the VM** (2026-11-21) but **not decoded, not landed**. The brick
  takes user picks until this lands.
- **Per-wrestler victory assignments** — `VictoryListData.jsfb` (bf02, extracted
  on VM, not decoded).
- **Per-superstar titantron setup** — `SuperStarTronSetup.jsfb` (bf02, extracted
  on VM, not decoded).
- **79 of 80 motions ID-only** (only 6291 Bianca Belair named) — SDB join pending
  (strings now in repo, see §7).
- **Titantron videos** — 0/219 `.bk2` pulled (see §16).
- **Interactive entrances** (2K26 feature: D-pad babyface/heel emotes + stage/ring
  pyro, 3 options per direction) — HUD layouts exist (`Entrance_Dpad_Controls`,
  `AS_EntranceDpadGlow`, `AS_EntranceDpadPip`), feature not built.
- **CAE multi-motion timeline** — real 2K26 mixes up to 5 motions in phases
  (patch 1.10); Bannon's brick does single-motion only.
- **Per-superstar entrance lighting** — `Cutscene_Light/Entrance/*/` (bf01) not pulled.
- **Entrance music names** — `MusicList.jsfb` undecoded (see §9).
- **Pyro values** — `PyroSFXData.jsfb` (12,812 B, bf01) undecoded; 383 Superstar
  particle files + 780 Popcorn indexed only.

**Needs:** **WIRE** — decode the three bf02 tables (already on the VM; cheapest
unlock in the program after the SDB joins) + SDB motion-name join. **PULL** —
titantron videos, per-superstar lighting, pyro values from bf01. **BUILD** —
interactive entrances, multi-motion timeline, victory scenes.

## 11. UI / menus / screens

**Source:** `UI/` — **6,544 files / 5.89 GB**: 3,685 `.jsfb`, 2,774 `.dds`,
50 `.bk2` (bf90). `UI/Projects/2K21_CREATE/create_moveset/` — **26 files**
(13 bf01 + 13 bf03). `UI/Screens/CAS/CAS_Screens.jsfb` (bf02),
`UI/Screens/CAE/CAEScreens.jsfb`, `UI/Screens/CAC/CAC_Screens.jsfb`,
`CommonUI/` (15 files), `ScreenSpaceFonts/` (16 files).

**Has:** **8,073 UI paths inventoried** (PR #170 — **closed unmerged**, VERIFY):
83 screens, 69+37 HUD layouts, tile menu, options, two-meter HUD, engine
settings. 13 create-a-moveset layout files **confirmed present** in bf01
(CAM_ai_attributes, CAM_attributes, moveset_ai_select, moveset_combo_select,
moveset_copy_from_superstar, moveset_help, moveset_mainmenu_combo,
moveset_mainmenu, moveset_practice_match_options, moveset_preview_moves,
moveset_superstar_nameplate_placement, moveset_swap_moves_replace,
moveset_swap_moves_select). `CAS_Screens.jsfb` extracted (bf02, on VM) —
customization engine lane is working from it.

**Missing:**
- **UI art: 0 pulled** — 2,774 `.dds` (3.76 GB) + 50 `.bk2` UI movies (263 MB)
  still in the CAKs. No real 2K26 menu art, icons, backgrounds, or nameplates.
- **The 13 create-a-moveset layout files are confirmed but NOT extracted** —
  bf01 was deleted after cataloguing; they need a targeted re-extract (21-min
  whole-block walk). Every missing creator feature (swap move, practice play,
  combo screen, AI attributes, copy-from-superstar, move previews) has its
  layout file here.
- **CAS_Screens.jsfb values** — extracted but not yet decoded/wired (lane in flight).
- **CAE/CAC screens** — inventoried only, values inside unextracted `.jsfb`.
- **Nameplates** — `UI/Projects/ShowAssets/superstar_nameplates/` files exist
  (bf03 has unresolved-name entries here — the bf03 catalog has 19 `Unresolved/`
  entries, incl. nameplates); not pulled.
- **Default options values** — `MSC/Global/DefaultOptions.jsfb` (380 B, bf01)
  undecoded.

**Needs:** **PULL** — bf01 re-extract for the 13 moveset layouts + UI art batches;
bf90 (fg-02, post-expansion) for the 50 UI `.bk2`. **WIRE** — decode CAS/CAE/CAC
screens + moveset layouts into the creator; adopt SDB strings in UI (§7).
**BUILD** — the 2K26 EDIT screens (arcade owns), move previews, creator features.

## 12. Championships / belts

**Source:** `Belts/` — **4,147 files / 1.47 GB**: 375 `.mcd`, 2,574 `.dds`,
243 `.cacd`, 1,042 `.mskinfo`, 366 `.mtls`. `CAC/` — 7 files incl.
`BeltPlateModifyData.jsfb` (584,280 B, bf01), `BeltViewData.jsfb` (3,568 B),
`LogoPlacementDefaults.jsfb` (1,704 B), `LogoPlacementOffsets.jsfb` (1,740 B),
`CustomSidePlateData.jsfb` (68 B). `Logo/CAC/` — **4,245 files / 893 MB**
(12 logo groups).

**Has:** Registry wired (PR #174 — **closed unmerged**, VERIFY): **99 belts**,
96 with geometry, 12 logo groups, title-change hooks (`setChampion`/`champion`
wrapping `BANNON_UNIVERSE.applyResult`). CAC editor shell with procedural belt
preview (labeled placeholder).

**Missing:** **Belt geometry: 0 pulled** — 375 `.mcd` + 2,574 `.dds` still in
bf01/bf03. **Belt display names: 0** — live in Sdb/`.cacd`, unjoined (SDB now in
repo — join is WIRE work). **243 `.cacd` files: 0 decoded.** Plate-modify /
view / logo-placement values undecoded. `renderBelt3D` returns null without
real geometry.

**Needs:** **PULL** — belt `.mcd`/`.dds` (2.3 GB per the sweep; the bf01 subset
is the visible-first batch). **WIRE** — belt-name join (SDB + `.cacd`), decode
plate-modify/view/placement tables. **BUILD** — real 3D belt rendering in the
CAC editor + in-match belt display.

## 13. Props + weapons

**Source:** `Props/` — **4,992 files / 3.74 GB**: 823 `.mcd`, 2,192 `.dds`,
813 `.mtls`, 275 `.jsfb`, 103 `.ycl!`, 4 `.abc!`. Notables: Elimination Chamber,
Goldberg backstage set, Austin glass wall, sports car, sedan, Mini Cart.
`CAProp/` — 3 files (Create-A-Prop, new in 2K26).

**Has:** Engine has `BANNON_PROPS` + `BANNON_WEAPONS` (procedural). Ring-kit
props (barricades, chairs, Titantron) landed via #260 (open). A weapons/physics
lane extracted bf03 on 2026-11-21 ~19:25 UTC (results not in this lane's sources
— verify with that lane before citing).

**Missing:** **823 prop `.mcd` — effectively 0 pulled** (minus whatever the
weapons lane just took). 2,192 prop `.dds` unextracted. Chamber/cell structures,
backstage sets, vehicles — none in the engine. Create-A-Prop data (3 files)
undecoded.

**Needs:** **PULL** — prop `.mcd`/`.dds` by priority (weapons first, then
match-structure props, then backstage/vehicles). **WIRE** — convert + register
in `BANNON_PROPS`/`BANNON_WEAPONS`. **BUILD** — prop physics (weapons lane owns
body/weapon physics; ring-surface physics is the arena-systems lane).

## 14. Gameplay / rules / tuning tables

**Source:** `Gameplay/` (16 files), `Rules/`, `MatchCreator/` (38 files),
`MatchMake/`, `Roster/` (16 files), `MSC/Game/StrikeReaction/`, `AI/` (23 files),
`Havok/` (22 files), `StateMachine/` (90 files), `AnimSystem/` (17 files),
`SharedGameplay/` (18 files). Key files (all bf01 unless noted):
`AttackData.jsfb` (473,392 B), `Gameplay/GameplayData.jsfb` (533,856 B),
`GameplayGroup.jsfb` (283,840 B), `MotionParameterGroup.jsfb` (1,202,184 B),
`Rules/GameTypeData.jsfb` (27,936 B), `Rules/TagRuleData.jsfb` (55,748 B),
`MatchCreator/MatchCreatorTables.jsfb` (73,280 B, **bf02 — extracted on VM**),
`MatchMake/MatchTableData.jsfb` (12,056 B), `Roster/RefereeSelect.jsfb` (3,200 B),
`Roster/WeightClassData.jsfb` (316 B), `Roster/TagFinisherData.jsfb` (552 B),
`Roster/LocationsData.jsfb` (25,744 B), `Gameplay/Reversal/`,
`Gameplay/MirrorMoves.jsfb`, `Gameplay/PartyMode*.jsfb`,
`Gameplay/CharacterPositioner.jsfb`, `MSC/Game/StrikeReaction/*.jsfb`
(46,728 + 54,056 B), `Hide/HideCtrlData.hidelink.jsfb` (6,866,656 B),
`Director/director2_wwe.iff` (1,783,272 B), `Program/Parameter/` + `Program/PostEffect/`
(8Bit, 16Bit, BadVHS, BadVHS90s, Sepia, Vignette, CrossLensFilter, OvalBlur,
ScreenFilters, Light ColorizeByShowSetting/LightColorSetting, TitanUVScroll).

**Has:** Match-type framework wired (PR #174 — **closed unmerged**, VERIFY):
33 match types, 15 win conditions, 16 rule settings, 5 env settings, 11 minigames
(listed). The brick sets only values that follow directly from a type's definition.

**Missing:** **Every values table above is undecoded** — damage numbers, gameplay
tuning, reversal system, strike reactions, tag rules, weight classes, tag
finishers, per-type rule values, referee select, locations, mirror moves, party
mode, character positioner, hide/culling data, camera director file, post effects.
`MatchCreatorTables.jsfb` (bf02) is extracted on the VM but not decoded — it's
the match creator's missing half. Pre-match actions (new 2K26 feature) not built.
Minigame mechanics (pin, submission, ladder, cage escape, rumble, comeback,
trading blows, LMS, quit, super finisher, hotspot) listed, not implemented from
2K data.

**Needs:** **WIRE** — decode `MatchCreatorTables.jsfb` first (already on the VM),
then the bf01 gameplay tables. **PULL** — the bf01 gameplay/rule files (all small;
one targeted bf01 re-extract batch). **BUILD** — minigames, reversal system,
pre-match actions, post effects, camera director behavior.

## 15. Modes — Universe / MyGM / MyRISE / Showcase / GhostWriter / Cutscene

**Source:** `Universe/DataTables/UniverseData.jsfb` (238,456 B, **bf02**);
`GMMode/` 44 files (incl. `stars.jsfb` 59 KB + `DCGs/`, **bf02**);
`Features/MyCAREER/` **2,505 files** (MyRISE); `Features/Showcase/` **92 files**
(PNK000/PNK010/PNK020… CM Punk showcase); `GhostWriter/` **22 files**;
`Cutscene/` **12,728 files** (CutsceneAssembly 3,610 + CdefDatabase + CsaDatabase
+ Lights 246 + Sequences 19 + ListData 35); `Features/Tournament/` 16 files;
`Features/HighlightReel/` 189 files; `Features/Orion/` (see §8);
`Stable/TeamsTable.jsfb` (14,608 B, **bf02**); `MyFMode/` 9 files;
`BattlePass/` 6 files; `MyStatsDB/MyStats_Database.db` (139,264 B, bf01);
`MSC/Credits/CreditsTable.jsfb` (144,328 B, bf01).

**Has:** Registries wired (PR #174 — **closed unmerged**, VERIFY): Universe 167
story actions, MyGM 30 tables, MyRISE structure (2,451 CurrentYear files),
Showcase structure (89 files / 56 distinct), tournament structure, 13 Performance
Center drills (list), 11 promo files (structure), highlight reel refs, cutscene
engine refs. Modes brick drives `BANNON_UNIVERSE.rivalry` + localStorage log.

**Missing:**
- **Universe data** — `UniverseData.jsfb` (bf02, extracted on VM, not decoded);
  `Subtitle_Universe.jsfb` (118,656 B, bf01) not pulled.
- **MyGM values** — `stars.jsfb` + `DCGs/` (bf02, extracted on VM, not decoded);
  Dramas table (358,372 B), PowerCards (70 KB), Perks, ShakeUps, Scouting, Trades,
  HallOfFame, Logistics — all inventoried, values inside unextracted `.jsfb`.
  No playable MyGM loop (booking/draft) — BUILD.
- **MyRISE contents** — 2,505 files, **0 decoded**. Chapter contents, pivotal
  choices (M/F), CareerHUB screens — all inside unextracted `.jsfb`.
  `Subtitle_Career.jsfb` (19,316 B) not pulled.
- **Showcase contents** — 92 files, **0 decoded**. ShowcaseMaster/Config values
  missing; PNK chapter objectives unknown. `Subtitle_Showcase.jsfb` (16,968 B)
  not pulled. No playable Showcase — BUILD.
- **GhostWriter** — 22 files, **0 decoded**. 2K's story/cutscene authoring system
  (CameraPresets, CameraZooms, Cameras, Costumes, GlobalFlagOption, HubPresets,
  Locations, MatchIDs, StorySystemAnimations, Talk tables, MoveSlotPresets) —
  high value for God Within story work, completely untouched.
- **Cutscene engine** — 12,728 files, **0 decoded**. Assembly contents, Cdef/Csa
  databases, lights, sequences — none in Bannon.
- **Stables/teams** — `TeamsTable.jsfb` (bf02, extracted on VM, not decoded);
  `StableAnnounceStrings.jsfb` (5,552 B, bf01) not pulled.
- **MyFACTION** — 757 UI paths + MyFMode (9 files) inventoried; card values inside
  unextracted files; live-service parts not replicable offline (Bannon equivalent
  `BANNON_CARDS` is offline-only).
- **MyStats / Credits / Tutorials** — `MyStats_Database.db`, `CreditsTable.jsfb`,
  `TutorialModes.jsfb` (4,492 B) + `Subtitle_FTUE.jsfb` — not pulled.
- **Online** — 94 files (OnlineMenu, lobbies, matchmaking); play itself is
  live-service, but the rule/lobby config tables are reusable offline and undecoded.

**Needs:** **WIRE** — decode the bf02 mode tables first (UniverseData, stars+DCGs,
TeamsTable — all already on the VM). **PULL** — MyRISE/Showcase/GhostWriter/
Cutscene `.jsfb` sets from bf01/bf03 (small files, big counts). **BUILD** — playable
MyGM loop, playable Showcase, MyRISE chapter player, GhostWriter-driven God Within
story system, cutscene player.

## 16. Video — titantrons + UI movies

**Source:** bf90 — **219 `.bk2` / 5.45 GB**: 169 `Movies/` (titantron/show videos)
+ 50 `UI/` movies. `Movies/SS/` — **569 files** (341 bf01 + 94 bf90 + 134 bf03):
titantron `.jsfb` + `.mkrs` + `.bk2`. `Movies/fullscreen/` (bf90).

**Has:** 225 titantron slugs wired (PR #174 — **closed unmerged**, VERIFY);
237 slugs / 475 files inventoried. Titantron registry drives `BANNON_TRON`.

**Missing:** **0 of 219 `.bk2` files pulled.** No real titantron videos, no
fullscreen show videos, no UI movies in Bannon. The tron shows slugs/canvases,
not 2K26 video. bf90's FitGirl copy is 66,380 B larger than the GameDrive copy —
the FitGirl catalog will differ slightly from the catalogued one (re-catalog on
extraction).

**Needs:** **PULL** — bf90 is in fg-02 (test CLEAN); extract with the post-expansion
fg-02 all-3-in-one run (~2 h), then pull the 219 `.bk2`. **WIRE** — wire videos to
the titantron registry + UI movie slots. **BUILD** — Bink video playback in the
engine (or transcode to a web-playable format at landing time — a transcode step,
not a runtime Bink decoder, is the sane path).

## 17. LightShow / particles / environment

**Source:** `LightShow/` **1,255 files** (bf01 1,206 + bf03 49): 1,202 chase files
(`LightShow/Chases/chaseXXXX.jsfb`), 2 scenes, 50 PostProcess, LightShowBase,
`CAE_LightShow.jsfb`. `Particle/` **1,167 files / 180 MB** (bf01 1,100 + bf03 48 +
bf52 19): 383 Superstar particle files + 780 Popcorn + fireworks/sparks; 42 `.pkfx`.
`Environment/` **772 files** (all `.jsfb`). `Cutscene_Light/` (per-superstar
entrance lighting, bf01). `MaterialLibrary/` 32 files / 406 MB.

**Has:** 1,179 light chases inventoried with IDs (PR #174 — **closed unmerged**,
VERIFY); particle index wired; lightshow refs wired.

**Missing:** **Chase file contents: 0 decoded** — the 1,179 chase IDs are a list,
not light data. **Particle contents: 0 decoded** — no real pyro/fireworks/sparks
FX in Bannon. **Environment: 0 decoded** (772 `.jsfb`). **2K26 lighting** (Mars
~17:03 order: lighting from 2K26) — not pulled. Per-superstar entrance lighting
not pulled. PostProcess + LightShowBase values not pulled.

**Needs:** **PULL** — chase + particle + environment `.jsfb` from bf01/bf03
(small files). **WIRE** — decode chase data into the lighting system, particle
data into the FX system. **BUILD** — the 2K26 lighting rig in arenas (arena-systems
lane in flight) + pyro/FX playback.

## 18. Logos / images

**Source:** `Logo/` — **5,285 files / 917 MB** (bf01 4,839 + bf02 4 + bf03 442):
`Logo/CAC/` 4,245 files (belt plates, see §12); the rest are show logos, brand
marks, and image assets. `UI/` image assets (see §11). Create-An-Image: 2,000
slots, `UI/Screens/Creations/Image/ScreenList.jsfb`.

**Has:** CAC logo groups wired (12 groups, PR #174 — **closed unmerged**, VERIFY).
Create-A-Sign / Create-An-Image editor shells (labels only).

**Missing:** Non-CAC logos (~1,040 files) uninventoried by use; no logo art pulled
(0 `.dds` from `Logo/` in the engine). Custom image upload flow not built
(2,000-slot system is a BUILD). Logo placement values undecoded (see §12).

**Needs:** **PULL** — logo `.dds` batches by use (show logos first — Bannon shows
need real 2K26 show-logo art as reference, then Bannon's own branding per book
canon). **WIRE** — logo placement tables. **BUILD** — image upload + sign creator.

## 19. The uncatalogued CAKs + the 15th Steam CAK (the meta-gap)

**Source:** bf51 (12.89 GB, high-res textures), bf56 (12.88 GB, unidentified),
bf57 (12.85 GB, unidentified), bf60 (12.89 GB, unidentified), bf61 (12.99 GB,
smaller textures), bf80 (9.75 GB, high-res textures), bf100 (21.69 GB, smaller
textures; updates bf61) — **95.94 GB stored, 87.6% of all CAK bytes**.
Plus the **15th Steam CAK** (~12 GB, post-v1.06 patch; SteamDB depot 3717071,
manifest 25 Aug 2026: 15 CAKs / 113.90 GiB, 95 `.pck` vs v1.06's 14 CAKs /
90 `.pck`) — number and contents unknown. All percentages in this document are
v1.06.

**Has:** bf90 + bf00 catalogued (this program). PortIT identification for 4 of 7
(bf51/80 high-res textures, bf61/100 smaller textures). bf56/57/90 test CLEAN in
fg-02; bf100 tests CLEAN in fg-01; bf51 corrupt; bf52/60/61/80 untested (behind
bf51). No published file list exists for any of the seven (GitHub + web searched).

**Missing:** The contents of 7 CAKs — including **all stock wrestler `.mcd`**
(§1), **all HD textures** (§2), Island world geometry (§8), and whatever bf56/57/60
hold (fully unknown — could include more characters, arenas, or modes data).
The 15th CAK's post-v1.06 content (newer MyFACTION personas, DLC) is invisible
to this audit entirely.

**Needs:** **PULL** — the catalog-first pass: extract → TOC-read (`catcak.js` +
cak-foundry readers) → delete, one CAK at a time, 13–22 GB free each. Order:
bf80 (smallest, proves the pipeline) → bf51 (blocked: corrupt; DODI/Steam) →
bf61 → bf100 → bf56/57/60. fg-02's three (bf56/57/90) go in ONE unfiltered run
(~2 h, post-expansion — never 3 separate runs). **The +200 GB Oracle expansion
(Mars-authorized, console step pending his 2FA) is the gate for all of it.**
After cataloguing, re-run this gap list — the denominator will move and new
items will appear.

## 20. Decoded-but-unlanded work (WIRE-only gaps)

These need no new extraction — the data is decoded and sitting on branches or in
workdirs. They are gaps because they are not in the game.

| Work | State | Needs |
|---|---|---|
| #224 jtables: 14,440 parts (ID-only TS) | Open + conflicted | Merge (resolve conflicts; #255's named catalog is already merged, so the merge must not clobber it) |
| #231 AnimIT clips: 97 landed / 169 decoded / 26 motions | Open + conflicted | Merge, then retarget (§6) |
| #260 ring kit: 17 textured GLBs + brick | Open, mergeable | Merge + in-game v3 verification |
| #266 crowd: C_00 real-body factory + registry | Open, mergeable | Merge + in-game v3 verification |
| #264 converter Euler fix (ZYX + pal guard + weight fix) | Open, mergeable | Merge — blocks every future conversion; all pre-fix GLBs need re-conversion |
| #268 body-morph unlock + Melissa Kennedy blend | Open | Merge |
| #218 26 arenas from 2K26 pieces | Open | Merge (was never folded into #220) |
| Models lane: 119 GLBs / 57 chars | Workdir only, no branch | Land on a branch + PR (re-convert with the fixed converter first) |
| Movesets lane: 14,999 records / 8,167 IDs | Workdir only, no branch | Land on a branch + PR |
| #169 linkage / #170 UI / #174 sweep / #178 scale / #188 arena-show | Closed unmerged | VERIFY what reached the game via #220; re-land what's missing from the branches |
| bf02 tables on the VM (EntranceListData, VictoryListData, SuperStarTronSetup, MatchCreatorTables, UniverseData, TeamsTable, stars+DCGs, CharMoveSetDataTable+MoveSetPatch, CAS_Screens) | Extracted on VM, not decoded | Decode + land (the cheapest unlocks in the program — ~1.1 MB total) |
| Raw push: FitGirl bins → both repos (58 batches, 118.8 GB) | At batch-005/006 (fix proven: `pack.window=0` + `--no-thin`) | Finish the push — the bins are the recovery path for every Tier 4 item above |

---

## Ranked summary (most impactful first)

1. **Retarget + play the 97 landed AnimIT clips (§6) — BUILD.** The only 2K26
   animation in the repo can't move a body yet. 166→175 joint mapping + FK/rotation
   retarget unlocks real 2K26 moves on real rigs — the core of the game feel.
   Unblocks the Toxin strike showcase and the showcase match.
2. **Merge the converter fix (#264) + re-convert (§1, §20) — WIRE.** Every GLB
   converted before it has a scrambled skeleton. Nothing else converts correctly
   until this lands.
3. **Catalog + pull the Tier 4 CAKs (§1, §2, §19) — PULL.** 894 unlocated
   character models + all HD textures + Island geometry. Gated on the +200 GB
   expansion (console step) and the DODI repack for bf51/52/60/61/80. This is
   the critical path for the whole roster.
4. **Decode the bf02 tables already on the VM (§10, §14, §15, §20) — WIRE.**
   Entrance/victory/tron assignments, match-creator values, Universe data,
   teams, MyGM stars, moveset tables, CAS_Screens — ~1.1 MB, no CAK work, no
   disk. The cheapest unlocks in the program.
5. **Run the SDB joins (§7) — WIRE.** 714,104 strings are in the repo; 401 charIds
   are still unnamed, 79/80 entrance motions are ID-only, belts are ID-only,
   6,483 move records are TBD/unnamed. All joins, no pulls.
6. **Merge the open 2K26 PRs (§20) — WIRE.** #224, #231, #260, #266, #268, #218 —
   decoded work sitting on branches while the game ships without it. Plus verify
   what the closed-unmerged #169/#170/#174/#178/#188 actually contributed via #220.
7. **Crowd bodies + faces + animation (§4) — PULL + WIRE + BUILD.** 13 bodies,
   head textures, normals, `crowd.clips`, CrowdAI — all catalogued in bf01, all
   extractable now. The crowd is the most visible thing in every arena shot.
8. **Arena .jsfb decode + 2K26 shells (§3) — PULL + WIRE.** 0 of 2,884 arena
   tables decoded; arenas still use 2K19 shells. Needed for Mars's ring-assembly
   and lighting orders.
9. **Pull the remaining 648 `.clips` (§6) — PULL.** 81% of 2K26's animation banks
   are still in the CAKs. Decode via AnimIT's ClipDecoder once extracted.
10. **Audio banks (§9) — PULL + WIRE.** 27 GB, 0 samples. Lowest per-byte visibility,
    but entrances without music and matches without crowd/commentary read as broken.
    Extract fg-03 post-expansion; decode `.wem` with community Wwise tools.
11. **Titantron videos (§16) — PULL.** 219 `.bk2` in bf90 (fg-02, clean). One
    extraction run + transcode; high visibility in entrances and menus.
12. **Belts + props geometry (§12, §13) — PULL + WIRE.** 375 belt `.mcd` + 823 prop
    `.mcd` in catalogued CAKs. Visible in every match (belts) and every hardcore/
    backstage moment (props).
13. **Island world + playable systems (§8) — PULL + BUILD.** Data and dialogue are
    in; geometry and playable quests/matches are not. God Within's free roam needs
    the world, not just the words.
14. **Modes content (§15) — PULL + WIRE + BUILD.** MyRISE (2,505 files), Showcase
    (92), GhostWriter (22), Cutscene (12,728) — all 0 decoded. Universe/MyGM values
    first (bf02, already on the VM), then the big `.jsfb` sets.
15. **UI art + moveset layouts (§11) — PULL + WIRE.** 2,774 UI `.dds` + the 13
    create-a-moveset layouts (bf01 re-extract). Unlocks the missing creator features.
16. **Creation part geometry (§5) — PULL.** 14,440 parts named, 0 renderable. Needs
    Tier 4 + `Characters/` attire pulls; the 2,071-key join runs first (CAS_Screens
    is in hand).
17. **LightShow / particles / environment (§17) — PULL + WIRE.** Chase + particle
    contents undecoded; needed for the 2K26 lighting order.
18. **15th Steam CAK (§19) — PULL (decision needed).** Post-v1.06 content is
    invisible to this audit. Needs Mars's ruling on the Steam route (or a newer
    repack) before anyone can scope it.

## Sources

- Catalogs analyzed by this lane (7 files, 52,119 entries — counts in this doc are
  measured, not copied): `bannon-2k26-boltin/coverage/bakedfile{00,01,90}-catalog.json.gz`,
  `bannon-2k26-boltin/pull-tiers/bakedfile{01,02,03}-catalog.json.gz`,
  `bannon-fenix-stock/bakedfile{50,52}-catalog.json.gz`.
- `bannon-2k26-boltin/coverage/COVERAGE.md` + `sweep-doc.md` +
  `catalog-area-summary.json`; `bannon-2k26-boltin/pull-tiers/TIER4_PLAN.md`;
  `bannon-fitgirl-unpack/PROGRESS.md`; `bannon-2k26-raw/{INVENTORY,LANDING,
  BATCH006_DIAGNOSIS}.md`; `bannon-decrypted-wiring/STATUS.md`;
  `bannon-sdb-namepass/2K26-SDB-NAME-PASS.md`;
  `bannon-2k-arena-program/COORDINATOR.md`;
  `bannon-2k26-stock-audit/2K26_STOCK_COVERAGE.md`;
  `bannon-decrypted/clips-animit/BF03_REPORT.md`;
  `bannon-merge-coordinator/{MERGE_LOG.md,open-prs-now.tsv,closed-unmerged.tsv}`.
- Counts that differ between sources are flagged in place (crowd `_nrm`/head-texture
  path counts: catalog-measured 52/28 vs the crowd lane's 131/167 — the lane's
  figures likely include `.mtls`-referenced paths outside the known catalogs).
