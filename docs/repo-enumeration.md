# Bannon repo enumeration — Tripo-made models

Repo: `mhvnsnt/Bannon`. Branches checked: `main` and `muse/web-upgrade`.
Enumerated 2026-11-23 ~08:30 EST via the GitHub connector CLI (`/opt/hatch/bin/github call-read-tool`, read-only).
Method: `get_file_contents` directory listings, walked recursively; `search_code` for `tripo repo:mhvnsnt/Bannon`; the four docs fetched and read in full on both branches.

## ⚠️ Coverage caveat — READ FIRST (enumeration is PARTIAL)

During the parallel subdirectory walk the GitHub MCP server returned **HTTP 429 (too many requests)** for 55 of 294 subdirectory listings. Per the standing rate-limit rule a 429 is a hard stop for that provider in this task: **no retries were made, no further GitHub calls were issued after the 429s**, and the gaps below are reported exactly as they stand. A later run can finish the enumeration by fetching only the dirs listed in §12.

What IS complete and verified:
- `assets/models/` top level on both branches: **135 .glb files, identical file set AND identical SHAs** on both branches.
- `assets/models/2k19/`, `2k20/`, `2k26/` directory listings (names) on both branches.
- 239 of 294 second-level subdirectories fetched (66 dirs fetched on BOTH branches).
- All four docs below, byte-identical on both branches; full `tripo` code search (7 pages, 188 files); `assets/characters/` top-level listing.

What is NOT complete:
- **11 subdirectories on `main`** and **44 on `muse/web-upgrade`** failed with 429 and were never listed (exact lists in §12).
- **14 top-level subdirectories were never attempted** (they were missed by the stage-2 job builder, which only queued `2k19`/`2k20`/`2k26` children): `anims`, `arena_props`, `crowd`, `dropins`, `env`, `face`, `koc2`, `mdickie_bases`, `mdickie_char`, `parts`, `props`, `vpw2`, `wmxix` (plus `2k22`, web-only) — on either branch — and 3 nested `entrance/` dirs (`2k20/gangrel/entrance`, `2k26/locomotive/entrance`, `2k26/titus_oneil/entrance`).
- `assets/characters/` per-character subdirectories were never listed live (34 dirs); the 69 attire files in §8 come from `CHARACTER_IMPORT_LOG.md`, not a live listing.

**Therefore the .glb totals below are LOWER BOUNDS, not final totals.** The true totals are higher by however many .glb files live in the unlisted dirs.

## 1. Headline counts

| Scope | main | muse/web-upgrade |
|---|---|---|
|---|---|---|
| `assets/models/` top-level .glb files | **135** | **135** (identical set + SHAs) |
| .glb files found in all successfully fetched listings under `assets/models/` | **328** (partial) | **453** (partial) |
| All files found under `assets/models/` (fetched listings only) | 346 | 481 |
| Top-level subdirectories of `assets/models/` | 13 | 17 |
| `assets/models/2k26/` character subdirectories | 99 | 183 |
| `assets/models/2k19/` subdirectories | 1 (`osprey`) | 9 |
| `assets/models/2k20/` subdirectories | 1 (`gangrel`) | 1 (`gangrel`) |
| `assets/characters/` subdirectories (top-level listing only) | 34 | (not listed) |
| Files in repo mentioning `tripo` (code search, default branch) | 188 files (API `total_count` reported 187; 188 items returned across 7 pages) | — |

The parent task's '135' is the **top-level** count. The full tree holds far more .glb files (328+ on main, 453+ on web, both partial).

## 2. Branch comparison — `assets/models/`

### 2.1 Top level: IDENTICAL
Both branches have exactly the same 135 top-level .glb files with identical blob SHAs, plus `CANON_MODELS.md`. No top-level file is present on one branch only, and no top-level file differs in content.

### 2.2 Top-level subdirectories: web is a superset
- main (13): `2k19`, `2k20`, `2k26`, `anims`, `arena_props`, `crowd`, `dropins`, `env`, `face`, `mdickie_bases`, `mdickie_char`, `parts`, `props`
- web (17): all 13 above, plus `2k22`, `koc2`, `vpw2`, `wmxix`

### 2.3 `assets/models/2k26/`: web is a strict superset
- main: 99 character subdirectories + 17 files (0 .glb — all `.md`/`.json` manifests/indexes).
- web: 183 character subdirectories + 27 files (0 .glb). Web adds wave3d–3f and wave3i–3j index/meta files that main lacks.
- Every one of main's 99 `2k26` subdirectories also exists on web. Web adds 84 subdirectories (full list in §7).

### 2.4 `assets/models/2k19/` and `2k20/`
- `2k19`: main has only `osprey/` (4 .glb). Web has 9 subdirs: `brodie_lee`, `edge`, `iron_tusk`, `osprey`, `pylon`, `shaolin_shadow`, `shinsuke_nakamura`, `skip_sheffield`, `the_animal`. The `osprey/` contents are identical on both branches (same 4 files, same SHAs).
- `2k20`: both branches have only `gangrel/` with the same 2 .glb files; web's `gangrel/` additionally contains an `entrance/` subdirectory (contents not fetched).

### 2.5 Honest diff (only the 66 subdirectories fetched on BOTH branches compared)
To avoid counting 429-misses as differences, this diff is restricted to dirs successfully listed on both branches:
- Files present on main only: **0** (none).
- Files present on web only: **9**:
  - `assets/models/2k20/gangrel/entrance`
  - `assets/models/2k26/aj_styles/aj_styles_bfg_05.glb`
  - `assets/models/2k26/aj_styles/aj_styles_june_02.glb`
  - `assets/models/2k26/aj_styles/aj_styles_nov_02.glb`
  - `assets/models/2k26/aj_styles/aj_styles_unbreakable_05.glb`
  - `assets/models/2k26/big_e/big_e_2012.glb`
  - `assets/models/2k26/finn_balor/finn_balor_demon_20.glb`
  - `assets/models/2k26/kelly_kelly/2k26_stock.glb`
  - `assets/models/2k26/penta/penta_26.glb`
- Same-path files with different blob SHA (content differs): **79** — web copies are almost always LARGER (re-exports / re-bakes). Full list:
  - `assets/models/2k26/abyss/abyss_default.glb` — main 4701904 B → web 4717964 B
  - `assets/models/2k26/alexa_bliss_2019/default_attire.glb` — main 4433132 B → web 5940152 B
  - `assets/models/2k26/animal/animal_default.glb` — main 3957676 B → web 3965892 B
  - `assets/models/2k26/bianca_belair_2019/default_attire.glb` — main 2001208 B → web 3743648 B
  - `assets/models/2k26/bianca_belair_2019/default_attire__bakedfile01.glb` — main 3751956 B → web 5861516 B
  - `assets/models/2k26/booker_t_announcer/announcer_attire.glb` — main 3688284 B → web 4276372 B
  - `assets/models/2k26/cactus_jack/cactus_jack_alternate.glb` — main 8275168 B → web 8286464 B
  - `assets/models/2k26/cactus_jack/cactus_jack_classic.glb` — main 7901912 B → web 7913208 B
  - `assets/models/2k26/cactus_jack/cactus_jack_default.glb` — main 6674528 B → web 8059836 B
  - `assets/models/2k26/cactus_jack/cactus_jack_nowayout.glb` — main 7941304 B → web 7952600 B
  - `assets/models/2k26/chris_jericho/chris_jericho_wm28.glb` — main 7507896 B → web 7517688 B
  - `assets/models/2k26/chyna/chyna_default.glb` — main 9120136 B → web 9133536 B
  - `assets/models/2k26/cm_punk/aj_lee_husband.glb` — main 4010172 B → web 10787756 B
  - `assets/models/2k26/cm_punk/bad_blood_2024.glb` — main 4010172 B → web 10787756 B
  - `assets/models/2k26/cm_punk/bad_blood_2024__bakedfile01.glb` — main 4010128 B → web 10840552 B
  - `assets/models/2k26/cm_punk/default_attire.glb` — main 3693440 B → web 10524040 B
  - `assets/models/2k26/cm_punk/default_attire__bakedfile01.glb` — main 3682368 B → web 10480788 B
  - `assets/models/2k26/cm_punk/mutiny_faction.glb` — main 3359356 B → web 10126148 B
  - `assets/models/2k26/cm_punk/mutiny_faction__bakedfile01.glb` — main 3359312 B → web 10073688 B
  - `assets/models/2k26/cm_punk/raw_2026.glb` — main 3486056 B → web 10327708 B
  - `assets/models/2k26/cm_punk/raw_netflix_2025.glb` — main 3408836 B → web 10247204 B
  - `assets/models/2k26/cm_punk/raw_netflix_2025__bakedfile01.glb` — main 3408792 B → web 10204868 B
  - `assets/models/2k26/cm_punk/wargames_2025.glb` — main 2192100 B → web 8893408 B
  - `assets/models/2k26/cm_punk/wm41_2025.glb` — main 3485664 B → web 10324036 B
  - `assets/models/2k26/cm_punk/wm41_2025__bakedfile01.glb` — main 3485620 B → web 10371976 B
  - `assets/models/2k26/cody_rhodes/default_attire.glb` — main 2925144 B → web 4325692 B
  - `assets/models/2k26/cody_rhodes/default_attire__bakedfile01.glb` — main 2914820 B → web 4325720 B
  - `assets/models/2k26/cody_rhodes/suit.glb` — main 3206260 B → web 4347156 B
  - `assets/models/2k26/cody_rhodes/suit__bakedfile01.glb` — main 3206260 B → web 4226552 B
  - `assets/models/2k26/corey_graves/default_attire.glb` — main 3518864 B → web 4757896 B
  - `assets/models/2k26/iyo_sky/default_attire.glb` — main 5460388 B → web 11027712 B
  - `assets/models/2k26/jey_uso_2019/default_attire.glb` — main 3867352 B → web 5666328 B
  - `assets/models/2k26/jey_uso_2019/default_attire__bakedfile01.glb` — main 3867352 B → web 5666328 B
  - `assets/models/2k26/karl_anderson/karl_anderson_default.glb` — main 3579228 B → web 3588756 B
  - `assets/models/2k26/kevin_nash/kevin_nash_default.glb` — main 4757140 B → web 4768592 B
  - `assets/models/2k26/khali/khali_default.glb` — main 3090384 B → web 3095740 B
  - `assets/models/2k26/liv_morgan_2019/default_attire.glb` — main 1789932 B → web 2880012 B
  - `assets/models/2k26/liv_morgan_2019/default_attire__bakedfile01.glb` — main 3641244 B → web 5109364 B
  - `assets/models/2k26/locomotive/locomotive_albert_1999.glb` — main 3567656 B → web 3713224 B
  - `assets/models/2k26/locomotive/locomotive_albert_2000.glb` — main 3632128 B → web 3786544 B
  - `assets/models/2k26/locomotive/locomotive_albert_kanetaru.glb` — main 3110436 B → web 3253144 B
  - `assets/models/2k26/locomotive/locomotive_giant_bernard.glb` — main 9798764 B → web 9413924 B
  - `assets/models/2k26/locomotive/locomotive_prince_albert_2k18.glb` — main 10025064 B → web 9527528 B
  - `assets/models/2k26/locomotive/locomotive_prince_albert_tna.glb` — main 10110240 B → web 9612868 B
  - `assets/models/2k26/locomotive/locomotive_tensai_2012.glb` — main 4282608 B → web 4422504 B
  - `assets/models/2k26/penta/penta_2k25.glb` — main 6653020 B → web 6662720 B
  - `assets/models/2k26/penta/penta_default.glb` — main 6645940 B → web 6653452 B
  - `assets/models/2k26/priest/priest_default.glb` — main 6067676 B → web 6077868 B
  - `assets/models/2k26/referee_10_ecw_oldschool_2/base.glb` — main 807852 B → web 2133724 B
  - `assets/models/2k26/referee_2_00/base.glb` — main 791956 B → web 1923388 B
  - `assets/models/2k26/referee_30_2019/base.glb` — main 809888 B → web 2039088 B
  - `assets/models/2k26/referee_60_2019/base.glb` — main 820632 B → web 1903280 B
  - `assets/models/2k26/referee_70_2019/base.glb` — main 796028 B → web 2121908 B
  - `assets/models/2k26/referee_80_2019/base.glb` — main 802648 B → web 2155348 B
  - `assets/models/2k26/referee_90_2019/base.glb` — main 827720 B → web 1871576 B
  - `assets/models/2k26/referee_adrian_butler/default_attire.glb` — main 3854296 B → web 4672616 B
  - `assets/models/2k26/referee_aja_smith/default_attire.glb` — main 1395780 B → web 1595820 B
  - `assets/models/2k26/referee_chad_patton/default_attire.glb` — main 3229136 B → web 3960028 B
  - `assets/models/2k26/referee_charles_robinson/default_attire.glb` — main 3335012 B → web 4121504 B
  - `assets/models/2k26/referee_chip_danning/default_attire.glb` — main 3479292 B → web 4248868 B
  - `assets/models/2k26/referee_dallas_irvin/default_attire.glb` — main 2898628 B → web 3583516 B
  - `assets/models/2k26/referee_dan_engler/default_attire.glb` — main 3309884 B → web 4005428 B
  - `assets/models/2k26/referee_danilo_anfibio/default_attire.glb` — main 3630460 B → web 4284840 B
  - `assets/models/2k26/referee_derek_sanders/default_attire.glb` — main 2674068 B → web 3452500 B
  - `assets/models/2k26/referee_eddie_orengo/default_attire.glb` — main 2898176 B → web 3635412 B
  - `assets/models/2k26/referee_f_10/base.glb` — main 766436 B → web 4883812 B
  - `assets/models/2k26/referee_felix_fernandez/default_attire.glb` — main 3212276 B → web 3942544 B
  - `assets/models/2k26/referee_gary_wilson/default_attire.glb` — main 2898192 B → web 3661984 B
  - `assets/models/2k26/referee_jason_ayers/default_attire.glb` — main 3669400 B → web 4583916 B
  - `assets/models/2k26/referee_jeremy_marcus/default_attire.glb` — main 3127196 B → web 3813720 B
  - `assets/models/2k26/referee_jessika_carr/default_attire.glb` — main 3204928 B → web 3747248 B
  - `assets/models/2k26/referee_joey_gonzales/default_attire.glb` — main 3067356 B → web 3745056 B
  - `assets/models/2k26/referee_rod_zapata/default_attire.glb` — main 3147312 B → web 3964364 B
  - `assets/models/2k26/referee_ryan_tran/default_attire.glb` — main 3309872 B → web 4004776 B
  - `assets/models/2k26/referee_shawn_bennett/default_attire.glb` — main 3139300 B → web 3866348 B
  - `assets/models/2k26/roman_reigns/wm41_2025.glb` — main 3961140 B → web 5326276 B
  - `assets/models/2k26/roman_reigns/wm41_2025__bakedfile01.glb` — main 3961140 B → web 5323404 B
  - `assets/models/2k26/the_rock/the_rock_a0_2002.glb` — main 28624192 B → web 28631480 B
  - `assets/models/2k26/wade_barrett_announcer/announcer_attire.glb` — main 3924464 B → web 4811592 B

Notable: all 14 CM Punk files, all referee `base.glb`/`default_attire.glb` files, and several others differ between branches — the web branch carries newer/larger re-exports of the same 2K26 models.

### 2.6 The four docs: IDENTICAL on both branches
`assets/models/CANON_MODELS.md` (5,757 chars), `tools/statue-to-game/PIPELINE.md` (8,014 chars), `tools/models/tripo_session.cjs` (10,330 chars), and `assets/characters/CHARACTER_IMPORT_LOG.md` (36,831 chars) are byte-identical on `main` and `muse/web-upgrade`.

## 3. Top-level .glb files — `assets/models/*.glb` (135, identical on both branches)

- `assets/models/AARON_RUBEN.glb`
- `assets/models/ATLAS_VANCE_rigged.glb`
- `assets/models/BANNON.glb`
- `assets/models/BANNON_muscular.glb`
- `assets/models/BANNON_muscular_rig28.glb`
- `assets/models/BANNON_muscular_rigready.glb`
- `assets/models/BANNON_muscular_skinned.glb`
- `assets/models/BANNON_repaired.glb`
- `assets/models/BANNON_rigged.glb`
- `assets/models/BRUTUS.glb`
- `assets/models/BRUTUS_repaired.glb`
- `assets/models/CAIN_ELIAS_gear.glb`
- `assets/models/CAIN_ELIAS_gear_repaired.glb`
- `assets/models/CAIN_ELIAS_godwithin.glb`
- `assets/models/CAIN_ELIAS_godwithin_repaired.glb`
- `assets/models/CAIN_ELIAS_ring.glb`
- `assets/models/CAIN_ELIAS_ring_repaired.glb`
- `assets/models/CAIN_ELIAS_snakeskin.glb`
- `assets/models/CAIN_ELIAS_snakeskin_repaired.glb`
- `assets/models/CIPHER.glb`
- `assets/models/CIPHER_feral.glb`
- `assets/models/CIPHER_feral_v2.glb`
- `assets/models/CIPHER_minion.glb`
- `assets/models/CIPHER_minion_repaired.glb`
- `assets/models/CIPHER_repaired.glb`
- `assets/models/CIPHER_rigged.glb`
- `assets/models/CIPHER_rigged_repaired.glb`
- `assets/models/CIPHER_rigged_rig28.glb`
- `assets/models/CODY_gear.glb`
- `assets/models/CODY_gear_rig28.glb`
- `assets/models/CODY_gear_rigready.glb`
- `assets/models/CODY_gear_skinned.glb`
- `assets/models/CODY_sober.glb`
- `assets/models/CODY_sober_repaired.glb`
- `assets/models/CODY_stressed.glb`
- `assets/models/CODY_stressed_repaired.glb`
- `assets/models/ECHO.glb`
- `assets/models/ECHO_repaired.glb`
- `assets/models/EDWIN_KENNEDY.glb`
- `assets/models/EDWIN_KENNEDY_repaired.glb`
- `assets/models/EDWIN_KENNEDY_unchained.glb`
- `assets/models/EDWIN_KENNEDY_unchained_rig28.glb`
- `assets/models/EDWIN_KENNEDY_unchained_v2.glb`
- `assets/models/EL_TORO_DE_ORO.glb`
- `assets/models/EL_TORO_DE_ORO_repaired.glb`
- `assets/models/GOLEM_rigged.glb`
- `assets/models/HALL_NIGHTER.glb`
- `assets/models/HALL_NIGHTER_repaired.glb`
- `assets/models/HOLLOW.glb`
- `assets/models/HOLLOW_repaired.glb`
- `assets/models/JAGER.glb`
- `assets/models/JAGER_beard.glb`
- `assets/models/JAGER_beard_repaired.glb`
- `assets/models/JAGER_coat.glb`
- `assets/models/JAGER_repaired.glb`
- `assets/models/KAGE_rigged.glb`
- `assets/models/KOBRA.glb`
- `assets/models/MAIME.glb`
- `assets/models/MAIME_repaired.glb`
- `assets/models/MAIME_tattered.glb`
- `assets/models/MASTER_SENSEI.glb`
- `assets/models/MASTER_SENSEI_repaired.glb`
- `assets/models/MASTER_SENSEI_rose.glb`
- `assets/models/MASTER_SENSEI_rose_repaired.glb`
- `assets/models/MORTUS_rigged.glb`
- `assets/models/NPC_FINXSSE.glb`
- `assets/models/NPC_FINXSSE_repaired.glb`
- `assets/models/ONYX.glb`
- `assets/models/ONYX_corset.glb`
- `assets/models/ONYX_corset_repaired.glb`
- `assets/models/ONYX_corset_rig28.glb`
- `assets/models/ONYX_corset_rigready.glb`
- `assets/models/ONYX_corset_skinned.glb`
- `assets/models/ONYX_rig28.glb`
- `assets/models/ONYX_rigready.glb`
- `assets/models/ONYX_skinned.glb`
- `assets/models/ONYX_straightjacket.glb`
- `assets/models/ONYX_straightjacket_repaired.glb`
- `assets/models/ONYX_street.glb`
- `assets/models/ONYX_street_repaired.glb`
- `assets/models/O_GODD_DAMME_rigged.glb`
- `assets/models/PABLO.glb`
- `assets/models/PABLO_blackreign.glb`
- `assets/models/PABLO_blackreign_repaired.glb`
- `assets/models/PABLO_goldenbull.glb`
- `assets/models/PABLO_goldenbull_repaired.glb`
- `assets/models/PABLO_repaired.glb`
- `assets/models/PERK_SPANGLED_rigged.glb`
- `assets/models/RONIN_rigged.glb`
- `assets/models/SOMBRA_NEGRA.glb`
- `assets/models/STAN_COMBS_gear.glb`
- `assets/models/STAN_COMBS_gear_repaired.glb`
- `assets/models/STATIC.glb`
- `assets/models/STATIC_alt.glb`
- `assets/models/STATIC_alt_repaired.glb`
- `assets/models/STATIC_repaired.glb`
- `assets/models/STICKUP.glb`
- `assets/models/STICKUP_HQ.glb`
- `assets/models/STICKUP_repaired.glb`
- `assets/models/STICKUP_v3.glb`
- `assets/models/STONE_CORE_rigged.glb`
- `assets/models/TARZANIAN_DEVIL_dec.glb`
- `assets/models/TARZANIAN_DEVIL_dec_rig28.glb`
- `assets/models/TARZANIAN_DEVIL_skinned.glb`
- `assets/models/TITAN.glb`
- `assets/models/TITAN_unmasked.glb`
- `assets/models/TITAN_unmasked_repaired.glb`
- `assets/models/TITAN_v2.glb`
- `assets/models/TITAN_white.glb`
- `assets/models/TITAN_white_v2.glb`
- `assets/models/TRIPLE_XXX.glb`
- `assets/models/TRIPLE_XXX_repaired.glb`
- `assets/models/TRIPLE_XXX_suit.glb`
- `assets/models/TRIPLE_XXX_suit_repaired.glb`
- `assets/models/TRIPLE_XXX_tights.glb`
- `assets/models/TRIPLE_XXX_tights_repaired.glb`
- `assets/models/TRIPLE_XXX_trunks.glb`
- `assets/models/TRIPLE_XXX_trunks_repaired.glb`
- `assets/models/TYNESHIA.glb`
- `assets/models/TYNESHIA_repaired.glb`
- `assets/models/TYNESHIA_street.glb`
- `assets/models/TYNESHIA_street_repaired.glb`
- `assets/models/VIPER.glb`
- `assets/models/WILDEBEEST_rigged.glb`
- `assets/models/WRECK_PATTERSON.glb`
- `assets/models/WRECK_PATTERSON_attire2.glb`
- `assets/models/WRECK_PATTERSON_attire2_repaired.glb`
- `assets/models/WRECK_PATTERSON_attire3.glb`
- `assets/models/WRECK_PATTERSON_attire3_repaired.glb`
- `assets/models/WRECK_PATTERSON_godwithin.glb`
- `assets/models/WRECK_PATTERSON_godwithin_repaired.glb`
- `assets/models/ZEPHYR_rigged.glb`
- `assets/models/wrestler_base.glb`
- `assets/models/wrestler_base_rig28.glb`
- `assets/models/xbot.glb`

## 4. ALL .glb files found under `assets/models/` — main branch (328, PARTIAL — see §12 for the 11 unlisted dirs + 14 never-attempted dirs)

- `assets/models/2k19/osprey/osprey_default.glb`
- `assets/models/2k19/osprey/osprey_entrance_rb.glb`
- `assets/models/2k19/osprey/osprey_entrance_wp.glb`
- `assets/models/2k19/osprey/osprey_white_purple.glb`
- `assets/models/2k20/gangrel/gangrel_default.glb`
- `assets/models/2k20/gangrel/gangrel_gear_full.glb`
- `assets/models/2k26/abyss/abyss_default.glb`
- `assets/models/2k26/aj_styles/aj_styles_default.glb`
- `assets/models/2k26/alexa_bliss_2019/default_attire.glb`
- `assets/models/2k26/animal/animal_default.glb`
- `assets/models/2k26/arena/apron01__bakedfile01.glb`
- `assets/models/2k26/arena/apron01__bakedfile03.glb`
- `assets/models/2k26/arena/arena_chair__bakedfile01.glb`
- `assets/models/2k26/arena/barricade_modern_led__bakedfile01.glb`
- `assets/models/2k26/arena/barricade_modern_led_full_a__bakedfile01.glb`
- `assets/models/2k26/arena/barricade_modern_led_full_b__bakedfile01.glb`
- `assets/models/2k26/arena/corner_post__bakedfile01.glb`
- `assets/models/2k26/arena/curtain__bakedfile01.glb`
- `assets/models/2k26/arena/fence__bakedfile01.glb`
- `assets/models/2k26/arena/fleet_center_double_banner__bakedfile01.glb`
- `assets/models/2k26/arena/fleet_center_single_banner__bakedfile03.glb`
- `assets/models/2k26/arena/fleetcenter_ads__bakedfile01.glb`
- `assets/models/2k26/arena/fleetcenter_new__bakedfile01.glb`
- `assets/models/2k26/arena/fleetcenter_new__bakedfile03.glb`
- `assets/models/2k26/arena/floor__bakedfile01.glb`
- `assets/models/2k26/arena/floor_mattress__bakedfile01.glb`
- `assets/models/2k26/arena/header__bakedfile01.glb`
- `assets/models/2k26/arena/led_apron__bakedfile01.glb`
- `assets/models/2k26/arena/led_corner_post__bakedfile01.glb`
- `assets/models/2k26/arena/light_00__bakedfile01.glb`
- `assets/models/2k26/arena/light_02__bakedfile01.glb`
- `assets/models/2k26/arena/light_03__bakedfile01.glb`
- `assets/models/2k26/arena/light_04__bakedfile01.glb`
- `assets/models/2k26/arena/light_11__bakedfile01.glb`
- `assets/models/2k26/arena/light_16__bakedfile01.glb`
- `assets/models/2k26/arena/light_17__bakedfile01.glb`
- `assets/models/2k26/arena/light_20__bakedfile01.glb`
- `assets/models/2k26/arena/light_22__bakedfile01.glb`
- `assets/models/2k26/arena/modern_banner_ceiling_lighting__bakedfile01.glb`
- `assets/models/2k26/arena/modern_ceiling_lighting__bakedfile01.glb`
- `assets/models/2k26/arena/ring_mat__bakedfile01.glb`
- `assets/models/2k26/arena/rope__bakedfile01.glb`
- `assets/models/2k26/arena/stadium_chair__bakedfile01.glb`
- `assets/models/2k26/arena/titantron__bakedfile01.glb`
- `assets/models/2k26/arena/turnbuckle__bakedfile01.glb`
- `assets/models/2k26/arena/turnbuckle_cover__bakedfile01.glb`
- `assets/models/2k26/arena/wall_l__bakedfile01.glb`
- `assets/models/2k26/arena/wall_r__bakedfile01.glb`
- `assets/models/2k26/arena/wmmr26_sign_01__bakedfile01.glb`
- `assets/models/2k26/austin_theory/austin_theory_vision.glb`
- `assets/models/2k26/bianca_belair_2019/default_attire.glb`
- `assets/models/2k26/bianca_belair_2019/default_attire__bakedfile01.glb`
- `assets/models/2k26/big_e/big_e_nxt.glb`
- `assets/models/2k26/big_e/big_e_outfit.glb`
- `assets/models/2k26/boogeyman/boogeyman_default.glb`
- `assets/models/2k26/booker_t_announcer/announcer_attire.glb`
- `assets/models/2k26/bron_breakker/bron_breakker_backlash.glb`
- `assets/models/2k26/bron_breakker/bron_breakker_outfit.glb`
- `assets/models/2k26/cactus_jack/cactus_jack_alternate.glb`
- `assets/models/2k26/cactus_jack/cactus_jack_classic.glb`
- `assets/models/2k26/cactus_jack/cactus_jack_default.glb`
- `assets/models/2k26/cactus_jack/cactus_jack_nowayout.glb`
- `assets/models/2k26/chris_jericho/chris_jericho_wm28.glb`
- `assets/models/2k26/chyna/chyna_default.glb`
- `assets/models/2k26/cm_punk/aj_lee_husband.glb`
- `assets/models/2k26/cm_punk/bad_blood_2024.glb`
- `assets/models/2k26/cm_punk/bad_blood_2024__bakedfile01.glb`
- `assets/models/2k26/cm_punk/cm_punk_joemashups.glb`
- `assets/models/2k26/cm_punk/cm_punk_wm42.glb`
- `assets/models/2k26/cm_punk/default_attire.glb`
- `assets/models/2k26/cm_punk/default_attire__bakedfile01.glb`
- `assets/models/2k26/cm_punk/mutiny_faction.glb`
- `assets/models/2k26/cm_punk/mutiny_faction__bakedfile01.glb`
- `assets/models/2k26/cm_punk/raw_2026.glb`
- `assets/models/2k26/cm_punk/raw_netflix_2025.glb`
- `assets/models/2k26/cm_punk/raw_netflix_2025__bakedfile01.glb`
- `assets/models/2k26/cm_punk/wargames_2025.glb`
- `assets/models/2k26/cm_punk/wm41_2025.glb`
- `assets/models/2k26/cm_punk/wm41_2025__bakedfile01.glb`
- `assets/models/2k26/cody_rhodes/default_attire.glb`
- `assets/models/2k26/cody_rhodes/default_attire__bakedfile01.glb`
- `assets/models/2k26/cody_rhodes/suit.glb`
- `assets/models/2k26/cody_rhodes/suit__bakedfile01.glb`
- `assets/models/2k26/corey_graves/default_attire.glb`
- `assets/models/2k26/edge/edge_rated_rko.glb`
- `assets/models/2k26/el_grande_americano/el_grande_americano_default.glb`
- `assets/models/2k26/finn_balor/finn_balor_2026.glb`
- `assets/models/2k26/ishowspeed/ishowspeed_wm42.glb`
- `assets/models/2k26/iyo_sky/default_attire.glb`
- `assets/models/2k26/jey_uso_2019/default_attire.glb`
- `assets/models/2k26/jey_uso_2019/default_attire__bakedfile01.glb`
- `assets/models/2k26/john_cena/cena_towel_prop.glb`
- `assets/models/2k26/john_cena/john_cena_snme.glb`
- `assets/models/2k26/karl_anderson/karl_anderson_default.glb`
- `assets/models/2k26/kelly_kelly/kelly_kelly_default.glb`
- `assets/models/2k26/kendal_grey/kendal_grey_default.glb`
- `assets/models/2k26/kendal_grey/kendal_grey_outfit.glb`
- `assets/models/2k26/kevin_nash/kevin_nash_default.glb`
- `assets/models/2k26/khali/khali_default.glb`
- `assets/models/2k26/liv_morgan_2019/default_attire.glb`
- `assets/models/2k26/liv_morgan_2019/default_attire__bakedfile01.glb`
- `assets/models/2k26/locomotive/locomotive_albert_1999.glb`
- `assets/models/2k26/locomotive/locomotive_albert_2000.glb`
- `assets/models/2k26/locomotive/locomotive_albert_kanetaru.glb`
- `assets/models/2k26/locomotive/locomotive_giant_bernard.glb`
- `assets/models/2k26/locomotive/locomotive_prince_albert_2k18.glb`
- `assets/models/2k26/locomotive/locomotive_prince_albert_tna.glb`
- `assets/models/2k26/locomotive/locomotive_tensai_2012.glb`
- `assets/models/2k26/logan_paul/logan_paul_vision.glb`
- `assets/models/2k26/matt_hardy/matt_hardy_default.glb`
- `assets/models/2k26/mike_rome/default_attire.glb`
- `assets/models/2k26/pac/pac_26_default.glb`
- `assets/models/2k26/pac/pac_26_outfit.glb`
- `assets/models/2k26/pac/pac_nxt_neville.glb`
- `assets/models/2k26/penta/penta_2k25.glb`
- `assets/models/2k26/penta/penta_default.glb`
- `assets/models/2k26/priest/priest_default.glb`
- `assets/models/2k26/referee_00_2019/base.glb`
- `assets/models/2k26/referee_10_ecw_oldschool_2/base.glb`
- `assets/models/2k26/referee_2_00/base.glb`
- `assets/models/2k26/referee_2_50/base.glb`
- `assets/models/2k26/referee_2_80_scratchlogo2/base.glb`
- `assets/models/2k26/referee_2_90_blocklogo2/base.glb`
- `assets/models/2k26/referee_30_2019/base.glb`
- `assets/models/2k26/referee_40_2019/base.glb`
- `assets/models/2k26/referee_50_2019/base.glb`
- `assets/models/2k26/referee_60_2019/base.glb`
- `assets/models/2k26/referee_70_2019/base.glb`
- `assets/models/2k26/referee_80_2019/base.glb`
- `assets/models/2k26/referee_90_2019/base.glb`
- `assets/models/2k26/referee_adrian_butler/default_attire.glb`
- `assets/models/2k26/referee_aja_smith/default_attire.glb`
- `assets/models/2k26/referee_chad_patton/default_attire.glb`
- `assets/models/2k26/referee_charles_robinson/default_attire.glb`
- `assets/models/2k26/referee_chip_danning/default_attire.glb`
- `assets/models/2k26/referee_dallas_irvin/default_attire.glb`
- `assets/models/2k26/referee_dan_engler/default_attire.glb`
- `assets/models/2k26/referee_danilo_anfibio/default_attire.glb`
- `assets/models/2k26/referee_derek_sanders/default_attire.glb`
- `assets/models/2k26/referee_eddie_orengo/default_attire.glb`
- `assets/models/2k26/referee_f_10/base.glb`
- `assets/models/2k26/referee_felix_fernandez/default_attire.glb`
- `assets/models/2k26/referee_gary_wilson/default_attire.glb`
- `assets/models/2k26/referee_jason_ayers/default_attire.glb`
- `assets/models/2k26/referee_jeremy_marcus/default_attire.glb`
- `assets/models/2k26/referee_jessika_carr/default_attire.glb`
- `assets/models/2k26/referee_joey_gonzales/default_attire.glb`
- `assets/models/2k26/referee_john_cone/default_attire.glb`
- `assets/models/2k26/referee_rod_zapata/default_attire.glb`
- `assets/models/2k26/referee_ryan_tran/default_attire.glb`
- `assets/models/2k26/referee_shawn_bennett/default_attire.glb`
- `assets/models/2k26/referee_victoria_dericco/default_attire.glb`
- `assets/models/2k26/rhea_ripley_2019/default_attire.glb`
- `assets/models/2k26/rhea_ripley_2019/default_attire__bakedfile01.glb`
- `assets/models/2k26/ric_flair/ric_flair_bash_at_the_beach_97.glb`
- `assets/models/2k26/ric_flair/ric_flair_clash_of_the_champions_xxxi.glb`
- `assets/models/2k26/ric_flair/ric_flair_great_american_bash_97.glb`
- `assets/models/2k26/ric_flair/ric_flair_starrcade_87.glb`
- `assets/models/2k26/ricochet/ricochet_pwg.glb`
- `assets/models/2k26/ring_bell_staff_2017/base.glb`
- `assets/models/2k26/roman_reigns/roman_reigns_joemashups.glb`
- `assets/models/2k26/roman_reigns/roman_reigns_wm42.glb`
- `assets/models/2k26/roman_reigns/wm41_2025.glb`
- `assets/models/2k26/roman_reigns/wm41_2025__bakedfile01.glb`
- `assets/models/2k26/rusev/rusev_wm42.glb`
- `assets/models/2k26/scott_hall/scott_hall_default.glb`
- `assets/models/2k26/scott_hall/scott_hall_kilt.glb`
- `assets/models/2k26/scott_hall/scott_hall_lone_wolf.glb`
- `assets/models/2k26/scott_hall/scott_hall_nwo.glb`
- `assets/models/2k26/scott_hall/scott_hall_white_nwo.glb`
- `assets/models/2k26/scott_hall/scott_hall_wolfpac_black.glb`
- `assets/models/2k26/scott_hall/scott_hall_wolfpac_red.glb`
- `assets/models/2k26/scott_steiner/scott_steiner_default.glb`
- `assets/models/2k26/shane/shane_invasion.glb`
- `assets/models/2k26/shane/shane_kotr_2001.glb`
- `assets/models/2k26/shane/shane_summerslam_2000.glb`
- `assets/models/2k26/shane/shane_wm_x7.glb`
- `assets/models/2k26/shane/shane_wm_xv.glb`
- `assets/models/2k26/sting/sting_cotc_xv.glb`
- `assets/models/2k26/sting/sting_havoc89.glb`
- `assets/models/2k26/sting/sting_havoc93.glb`
- `assets/models/2k26/sting/sting_iquit.glb`
- `assets/models/2k26/sting/sting_njpw_rude.glb`
- `assets/models/2k26/sting/sting_poster.glb`
- `assets/models/2k26/sting/sting_vs_rich91.glb`
- `assets/models/2k26/test/test_default.glb`
- `assets/models/2k26/the_miz/the_miz_default.glb`
- `assets/models/2k26/the_rock/the_rock_a0_2002.glb`
- `assets/models/2k26/titus_oneil/titus_oneil_2019.glb`
- `assets/models/2k26/titus_oneil/titus_oneil_default.glb`
- `assets/models/2k26/titus_oneil/titus_oneil_suit.glb`
- `assets/models/2k26/torrie_wilson/torrie_wilson_default.glb`
- `assets/models/2k26/wade_barrett_announcer/announcer_attire.glb`
- `assets/models/AARON_RUBEN.glb`
- `assets/models/ATLAS_VANCE_rigged.glb`
- `assets/models/BANNON.glb`
- `assets/models/BANNON_muscular.glb`
- `assets/models/BANNON_muscular_rig28.glb`
- `assets/models/BANNON_muscular_rigready.glb`
- `assets/models/BANNON_muscular_skinned.glb`
- `assets/models/BANNON_repaired.glb`
- `assets/models/BANNON_rigged.glb`
- `assets/models/BRUTUS.glb`
- `assets/models/BRUTUS_repaired.glb`
- `assets/models/CAIN_ELIAS_gear.glb`
- `assets/models/CAIN_ELIAS_gear_repaired.glb`
- `assets/models/CAIN_ELIAS_godwithin.glb`
- `assets/models/CAIN_ELIAS_godwithin_repaired.glb`
- `assets/models/CAIN_ELIAS_ring.glb`
- `assets/models/CAIN_ELIAS_ring_repaired.glb`
- `assets/models/CAIN_ELIAS_snakeskin.glb`
- `assets/models/CAIN_ELIAS_snakeskin_repaired.glb`
- `assets/models/CIPHER.glb`
- `assets/models/CIPHER_feral.glb`
- `assets/models/CIPHER_feral_v2.glb`
- `assets/models/CIPHER_minion.glb`
- `assets/models/CIPHER_minion_repaired.glb`
- `assets/models/CIPHER_repaired.glb`
- `assets/models/CIPHER_rigged.glb`
- `assets/models/CIPHER_rigged_repaired.glb`
- `assets/models/CIPHER_rigged_rig28.glb`
- `assets/models/CODY_gear.glb`
- `assets/models/CODY_gear_rig28.glb`
- `assets/models/CODY_gear_rigready.glb`
- `assets/models/CODY_gear_skinned.glb`
- `assets/models/CODY_sober.glb`
- `assets/models/CODY_sober_repaired.glb`
- `assets/models/CODY_stressed.glb`
- `assets/models/CODY_stressed_repaired.glb`
- `assets/models/ECHO.glb`
- `assets/models/ECHO_repaired.glb`
- `assets/models/EDWIN_KENNEDY.glb`
- `assets/models/EDWIN_KENNEDY_repaired.glb`
- `assets/models/EDWIN_KENNEDY_unchained.glb`
- `assets/models/EDWIN_KENNEDY_unchained_rig28.glb`
- `assets/models/EDWIN_KENNEDY_unchained_v2.glb`
- `assets/models/EL_TORO_DE_ORO.glb`
- `assets/models/EL_TORO_DE_ORO_repaired.glb`
- `assets/models/GOLEM_rigged.glb`
- `assets/models/HALL_NIGHTER.glb`
- `assets/models/HALL_NIGHTER_repaired.glb`
- `assets/models/HOLLOW.glb`
- `assets/models/HOLLOW_repaired.glb`
- `assets/models/JAGER.glb`
- `assets/models/JAGER_beard.glb`
- `assets/models/JAGER_beard_repaired.glb`
- `assets/models/JAGER_coat.glb`
- `assets/models/JAGER_repaired.glb`
- `assets/models/KAGE_rigged.glb`
- `assets/models/KOBRA.glb`
- `assets/models/MAIME.glb`
- `assets/models/MAIME_repaired.glb`
- `assets/models/MAIME_tattered.glb`
- `assets/models/MASTER_SENSEI.glb`
- `assets/models/MASTER_SENSEI_repaired.glb`
- `assets/models/MASTER_SENSEI_rose.glb`
- `assets/models/MASTER_SENSEI_rose_repaired.glb`
- `assets/models/MORTUS_rigged.glb`
- `assets/models/NPC_FINXSSE.glb`
- `assets/models/NPC_FINXSSE_repaired.glb`
- `assets/models/ONYX.glb`
- `assets/models/ONYX_corset.glb`
- `assets/models/ONYX_corset_repaired.glb`
- `assets/models/ONYX_corset_rig28.glb`
- `assets/models/ONYX_corset_rigready.glb`
- `assets/models/ONYX_corset_skinned.glb`
- `assets/models/ONYX_rig28.glb`
- `assets/models/ONYX_rigready.glb`
- `assets/models/ONYX_skinned.glb`
- `assets/models/ONYX_straightjacket.glb`
- `assets/models/ONYX_straightjacket_repaired.glb`
- `assets/models/ONYX_street.glb`
- `assets/models/ONYX_street_repaired.glb`
- `assets/models/O_GODD_DAMME_rigged.glb`
- `assets/models/PABLO.glb`
- `assets/models/PABLO_blackreign.glb`
- `assets/models/PABLO_blackreign_repaired.glb`
- `assets/models/PABLO_goldenbull.glb`
- `assets/models/PABLO_goldenbull_repaired.glb`
- `assets/models/PABLO_repaired.glb`
- `assets/models/PERK_SPANGLED_rigged.glb`
- `assets/models/RONIN_rigged.glb`
- `assets/models/SOMBRA_NEGRA.glb`
- `assets/models/STAN_COMBS_gear.glb`
- `assets/models/STAN_COMBS_gear_repaired.glb`
- `assets/models/STATIC.glb`
- `assets/models/STATIC_alt.glb`
- `assets/models/STATIC_alt_repaired.glb`
- `assets/models/STATIC_repaired.glb`
- `assets/models/STICKUP.glb`
- `assets/models/STICKUP_HQ.glb`
- `assets/models/STICKUP_repaired.glb`
- `assets/models/STICKUP_v3.glb`
- `assets/models/STONE_CORE_rigged.glb`
- `assets/models/TARZANIAN_DEVIL_dec.glb`
- `assets/models/TARZANIAN_DEVIL_dec_rig28.glb`
- `assets/models/TARZANIAN_DEVIL_skinned.glb`
- `assets/models/TITAN.glb`
- `assets/models/TITAN_unmasked.glb`
- `assets/models/TITAN_unmasked_repaired.glb`
- `assets/models/TITAN_v2.glb`
- `assets/models/TITAN_white.glb`
- `assets/models/TITAN_white_v2.glb`
- `assets/models/TRIPLE_XXX.glb`
- `assets/models/TRIPLE_XXX_repaired.glb`
- `assets/models/TRIPLE_XXX_suit.glb`
- `assets/models/TRIPLE_XXX_suit_repaired.glb`
- `assets/models/TRIPLE_XXX_tights.glb`
- `assets/models/TRIPLE_XXX_tights_repaired.glb`
- `assets/models/TRIPLE_XXX_trunks.glb`
- `assets/models/TRIPLE_XXX_trunks_repaired.glb`
- `assets/models/TYNESHIA.glb`
- `assets/models/TYNESHIA_repaired.glb`
- `assets/models/TYNESHIA_street.glb`
- `assets/models/TYNESHIA_street_repaired.glb`
- `assets/models/VIPER.glb`
- `assets/models/WILDEBEEST_rigged.glb`
- `assets/models/WRECK_PATTERSON.glb`
- `assets/models/WRECK_PATTERSON_attire2.glb`
- `assets/models/WRECK_PATTERSON_attire2_repaired.glb`
- `assets/models/WRECK_PATTERSON_attire3.glb`
- `assets/models/WRECK_PATTERSON_attire3_repaired.glb`
- `assets/models/WRECK_PATTERSON_godwithin.glb`
- `assets/models/WRECK_PATTERSON_godwithin_repaired.glb`
- `assets/models/ZEPHYR_rigged.glb`
- `assets/models/wrestler_base.glb`
- `assets/models/wrestler_base_rig28.glb`
- `assets/models/xbot.glb`

## 5. ALL .glb files found under `assets/models/` — muse/web-upgrade branch (453, PARTIAL — see §12 for the 44 unlisted dirs + 14 never-attempted dirs)

- `assets/models/2k19/brodie_lee/brodie_grix_40102.glb`
- `assets/models/2k19/brodie_lee/brodie_grix_40104.glb`
- `assets/models/2k19/brodie_lee/brodie_lee_40102.glb`
- `assets/models/2k19/brodie_lee/brodie_lee_40104.glb`
- `assets/models/2k19/edge/edge_00_coat.glb`
- `assets/models/2k19/edge/edge_00_default.glb`
- `assets/models/2k19/edge/edge_9pack_black_coat.glb`
- `assets/models/2k19/edge/edge_9pack_black_default.glb`
- `assets/models/2k19/edge/edge_9pack_blue_coat.glb`
- `assets/models/2k19/edge/edge_9pack_blue_default.glb`
- `assets/models/2k19/edge/edge_9pack_fuschia_coat.glb`
- `assets/models/2k19/edge/edge_9pack_fuschia_default.glb`
- `assets/models/2k19/edge/edge_9pack_green_coat.glb`
- `assets/models/2k19/edge/edge_9pack_green_default.glb`
- `assets/models/2k19/edge/edge_9pack_lightblue_coat.glb`
- `assets/models/2k19/edge/edge_9pack_lightblue_default.glb`
- `assets/models/2k19/edge/edge_9pack_purple_coat.glb`
- `assets/models/2k19/edge/edge_9pack_purple_default.glb`
- `assets/models/2k19/edge/edge_9pack_red_coat.glb`
- `assets/models/2k19/edge/edge_9pack_red_default.glb`
- `assets/models/2k19/edge/edge_9pack_silver_coat.glb`
- `assets/models/2k19/edge/edge_9pack_silver_default.glb`
- `assets/models/2k19/edge/edge_9pack_white_coat.glb`
- `assets/models/2k19/edge/edge_9pack_white_default.glb`
- `assets/models/2k19/edge/edge_9pack_yellow_coat.glb`
- `assets/models/2k19/edge/edge_9pack_yellow_default.glb`
- `assets/models/2k19/edge/edge_camo_default.glb`
- `assets/models/2k19/edge/edge_camo_jacket.glb`
- `assets/models/2k19/iron_tusk/iron_tusk_hawk_nwa.glb`
- `assets/models/2k19/iron_tusk/iron_tusk_hawk_nwa_entrance.glb`
- `assets/models/2k19/osprey/osprey_default.glb`
- `assets/models/2k19/osprey/osprey_entrance_rb.glb`
- `assets/models/2k19/osprey/osprey_entrance_wp.glb`
- `assets/models/2k19/osprey/osprey_white_purple.glb`
- `assets/models/2k19/pylon/pylon_default.glb`
- `assets/models/2k19/shaolin_shadow/shaolin_shadow_default.glb`
- `assets/models/2k19/shinsuke_nakamura/shinsuke_nakamura_50602.glb`
- `assets/models/2k19/shinsuke_nakamura/shinsuke_nakamura_50604.glb`
- `assets/models/2k19/shinsuke_nakamura/shinsuke_nakamura_era_koc2.glb`
- `assets/models/2k19/skip_sheffield/skip_sheffield_90902.glb`
- `assets/models/2k19/skip_sheffield/skip_sheffield_90904.glb`
- `assets/models/2k19/the_animal/the_animal_nwa.glb`
- `assets/models/2k20/gangrel/gangrel_default.glb`
- `assets/models/2k20/gangrel/gangrel_gear_full.glb`
- `assets/models/2k26/abyss/abyss_default.glb`
- `assets/models/2k26/agent_canuck/agent_canuck_gedo.glb`
- `assets/models/2k26/agent_canuck/agent_canuck_gedo_koc2.glb`
- `assets/models/2k26/air_jordan/air_jordan_americano_dark.glb`
- `assets/models/2k26/aj_styles/aj_styles_bfg_05.glb`
- `assets/models/2k26/aj_styles/aj_styles_default.glb`
- `assets/models/2k26/aj_styles/aj_styles_june_02.glb`
- `assets/models/2k26/aj_styles/aj_styles_nov_02.glb`
- `assets/models/2k26/aj_styles/aj_styles_unbreakable_05.glb`
- `assets/models/2k26/akon_warrior/akon_warrior_default.glb`
- `assets/models/2k26/alexa_bliss_2019/default_attire.glb`
- `assets/models/2k26/animal/animal_default.glb`
- `assets/models/2k26/arena/apron01__bakedfile01.glb`
- `assets/models/2k26/arena/apron01__bakedfile03.glb`
- `assets/models/2k26/arena/arena_chair__bakedfile01.glb`
- `assets/models/2k26/arena/barricade_modern_led__bakedfile01.glb`
- `assets/models/2k26/arena/barricade_modern_led_full_a__bakedfile01.glb`
- `assets/models/2k26/arena/barricade_modern_led_full_b__bakedfile01.glb`
- `assets/models/2k26/arena/corner_post__bakedfile01.glb`
- `assets/models/2k26/arena/curtain__bakedfile01.glb`
- `assets/models/2k26/arena/fence__bakedfile01.glb`
- `assets/models/2k26/arena/fleet_center_double_banner__bakedfile01.glb`
- `assets/models/2k26/arena/fleet_center_single_banner__bakedfile03.glb`
- `assets/models/2k26/arena/fleetcenter_ads__bakedfile01.glb`
- `assets/models/2k26/arena/fleetcenter_new__bakedfile01.glb`
- `assets/models/2k26/arena/fleetcenter_new__bakedfile03.glb`
- `assets/models/2k26/arena/floor__bakedfile01.glb`
- `assets/models/2k26/arena/floor_mattress__bakedfile01.glb`
- `assets/models/2k26/arena/header__bakedfile01.glb`
- `assets/models/2k26/arena/led_apron__bakedfile01.glb`
- `assets/models/2k26/arena/led_corner_post__bakedfile01.glb`
- `assets/models/2k26/arena/light_00__bakedfile01.glb`
- `assets/models/2k26/arena/light_02__bakedfile01.glb`
- `assets/models/2k26/arena/light_03__bakedfile01.glb`
- `assets/models/2k26/arena/light_04__bakedfile01.glb`
- `assets/models/2k26/arena/light_11__bakedfile01.glb`
- `assets/models/2k26/arena/light_16__bakedfile01.glb`
- `assets/models/2k26/arena/light_17__bakedfile01.glb`
- `assets/models/2k26/arena/light_20__bakedfile01.glb`
- `assets/models/2k26/arena/light_22__bakedfile01.glb`
- `assets/models/2k26/arena/modern_banner_ceiling_lighting__bakedfile01.glb`
- `assets/models/2k26/arena/modern_ceiling_lighting__bakedfile01.glb`
- `assets/models/2k26/arena/ring_mat__bakedfile01.glb`
- `assets/models/2k26/arena/rope__bakedfile01.glb`
- `assets/models/2k26/arena/stadium_chair__bakedfile01.glb`
- `assets/models/2k26/arena/titantron__bakedfile01.glb`
- `assets/models/2k26/arena/turnbuckle__bakedfile01.glb`
- `assets/models/2k26/arena/turnbuckle_cover__bakedfile01.glb`
- `assets/models/2k26/arena/wall_l__bakedfile01.glb`
- `assets/models/2k26/arena/wall_r__bakedfile01.glb`
- `assets/models/2k26/arena/wmmr26_sign_01__bakedfile01.glb`
- `assets/models/2k26/ass_man_billy/billy_gunn.glb`
- `assets/models/2k26/astrid/astrid_default.glb`
- `assets/models/2k26/auditor_prime/auditor_prime_default.glb`
- `assets/models/2k26/auditor_second/auditor_second_default.glb`
- `assets/models/2k26/austin_theory/austin_theory_vision.glb`
- `assets/models/2k26/bianca_belair_2019/default_attire.glb`
- `assets/models/2k26/bianca_belair_2019/default_attire__bakedfile01.glb`
- `assets/models/2k26/big_e/big_e_2012.glb`
- `assets/models/2k26/big_e/big_e_nxt.glb`
- `assets/models/2k26/big_e/big_e_outfit.glb`
- `assets/models/2k26/blue_p6/blue_p6_keith_lee_2k24.glb`
- `assets/models/2k26/boogeyman/boogeyman_default.glb`
- `assets/models/2k26/booker_t_announcer/announcer_attire.glb`
- `assets/models/2k26/bradshaw/bradshaw_acolytes99.glb`
- `assets/models/2k26/bray_wyatt/bray_wyatt_2013.glb`
- `assets/models/2k26/bray_wyatt/bray_wyatt_2016.glb`
- `assets/models/2k26/bray_wyatt/bray_wyatt_2018.glb`
- `assets/models/2k26/bray_wyatt/bray_wyatt_2023.glb`
- `assets/models/2k26/bray_wyatt/bray_wyatt_joe_2013.glb`
- `assets/models/2k26/bray_wyatt/bray_wyatt_joe_2014.glb`
- `assets/models/2k26/bray_wyatt/bray_wyatt_joe_2018.glb`
- `assets/models/2k26/bray_wyatt/bray_wyatt_joe_ffh.glb`
- `assets/models/2k26/bray_wyatt/bray_wyatt_joe_ffh_red.glb`
- `assets/models/2k26/bray_wyatt/bray_wyatt_joe_mgs_house.glb`
- `assets/models/2k26/bray_wyatt/bray_wyatt_joe_promo.glb`
- `assets/models/2k26/bret_hart/bret_hart_1997.glb`
- `assets/models/2k26/bret_hart/bret_hart_wrestlemania_12_96.glb`
- `assets/models/2k26/brisk_cj/brisk_cj_lio_rush_2k22.glb`
- `assets/models/2k26/bron_breakker/bron_breakker_backlash.glb`
- `assets/models/2k26/bron_breakker/bron_breakker_outfit.glb`
- `assets/models/2k26/cactus_jack/cactus_jack_alternate.glb`
- `assets/models/2k26/cactus_jack/cactus_jack_classic.glb`
- `assets/models/2k26/cactus_jack/cactus_jack_default.glb`
- `assets/models/2k26/cactus_jack/cactus_jack_nowayout.glb`
- `assets/models/2k26/captain_unity/captain_unity_fully_loaded.glb`
- `assets/models/2k26/captain_unity/captain_unity_judgement_day.glb`
- `assets/models/2k26/captain_unity/captain_unity_no_way_out.glb`
- `assets/models/2k26/carmelo_hayes/carmelo_hayes_mitb.glb`
- `assets/models/2k26/cassian_thorne/cassian_thorne_danielson_2k22.glb`
- `assets/models/2k26/celtic_fury/celtic_fury_default.glb`
- `assets/models/2k26/chip/chip_default.glb`
- `assets/models/2k26/chris_benoit/chris_benoit_attire10.glb`
- `assets/models/2k26/chris_benoit/chris_benoit_attire2.glb`
- `assets/models/2k26/chris_benoit/chris_benoit_attire3.glb`
- `assets/models/2k26/chris_benoit/chris_benoit_attire4.glb`
- `assets/models/2k26/chris_benoit/chris_benoit_attire5.glb`
- `assets/models/2k26/chris_benoit/chris_benoit_attire6.glb`
- `assets/models/2k26/chris_benoit/chris_benoit_attire7.glb`
- `assets/models/2k26/chris_benoit/chris_benoit_attire8.glb`
- `assets/models/2k26/chris_benoit/chris_benoit_attire9.glb`
- `assets/models/2k26/chris_benoit/chris_benoit_default.glb`
- `assets/models/2k26/chris_benoit_2006/chris_benoit_2006_attire1.glb`
- `assets/models/2k26/chris_benoit_2006/chris_benoit_2006_attire10.glb`
- `assets/models/2k26/chris_benoit_2006/chris_benoit_2006_attire2.glb`
- `assets/models/2k26/chris_benoit_2006/chris_benoit_2006_attire3.glb`
- `assets/models/2k26/chris_benoit_2006/chris_benoit_2006_attire4.glb`
- `assets/models/2k26/chris_benoit_2006/chris_benoit_2006_attire5.glb`
- `assets/models/2k26/chris_benoit_2006/chris_benoit_2006_attire6.glb`
- `assets/models/2k26/chris_benoit_2006/chris_benoit_2006_attire7.glb`
- `assets/models/2k26/chris_benoit_2006/chris_benoit_2006_attire8.glb`
- `assets/models/2k26/chris_benoit_2006/chris_benoit_2006_attire9.glb`
- `assets/models/2k26/chris_bey/chris_bey_default.glb`
- `assets/models/2k26/chris_jericho/chris_jericho_wm28.glb`
- `assets/models/2k26/chyna/chyna_default.glb`
- `assets/models/2k26/cierra/cierra_statlander_2k24.glb`
- `assets/models/2k26/cm_punk/aj_lee_husband.glb`
- `assets/models/2k26/cm_punk/bad_blood_2024.glb`
- `assets/models/2k26/cm_punk/bad_blood_2024__bakedfile01.glb`
- `assets/models/2k26/cm_punk/cm_punk_joemashups.glb`
- `assets/models/2k26/cm_punk/cm_punk_wm42.glb`
- `assets/models/2k26/cm_punk/default_attire.glb`
- `assets/models/2k26/cm_punk/default_attire__bakedfile01.glb`
- `assets/models/2k26/cm_punk/mutiny_faction.glb`
- `assets/models/2k26/cm_punk/mutiny_faction__bakedfile01.glb`
- `assets/models/2k26/cm_punk/raw_2026.glb`
- `assets/models/2k26/cm_punk/raw_netflix_2025.glb`
- `assets/models/2k26/cm_punk/raw_netflix_2025__bakedfile01.glb`
- `assets/models/2k26/cm_punk/wargames_2025.glb`
- `assets/models/2k26/cm_punk/wm41_2025.glb`
- `assets/models/2k26/cm_punk/wm41_2025__bakedfile01.glb`
- `assets/models/2k26/cody_rhodes/default_attire.glb`
- `assets/models/2k26/cody_rhodes/default_attire__bakedfile01.glb`
- `assets/models/2k26/cody_rhodes/suit.glb`
- `assets/models/2k26/cody_rhodes/suit__bakedfile01.glb`
- `assets/models/2k26/cold_frost/cold_frost_hase_koc2.glb`
- `assets/models/2k26/corey_graves/default_attire.glb`
- `assets/models/2k26/crux/crux_christian_2k22.glb`
- `assets/models/2k26/daniel_garcia/default_attire.glb`
- `assets/models/2k26/dice/dice_default.glb`
- `assets/models/2k26/eddie_guerrero/summerslam_2005.glb`
- `assets/models/2k26/edge/edge_rated_rko.glb`
- `assets/models/2k26/el_grande_americano/el_grande_americano_default.glb`
- `assets/models/2k26/farooq/farooq_default.glb`
- `assets/models/2k26/fiend/fiend_2k25_port.glb`
- `assets/models/2k26/fiend/fiend_joe.glb`
- `assets/models/2k26/fiend/fiend_joe_2k23.glb`
- `assets/models/2k26/fiend/fiend_mallet_default.glb`
- `assets/models/2k26/finance_demon/finance_demon_default.glb`
- `assets/models/2k26/finn_balor/finn_balor_2026.glb`
- `assets/models/2k26/finn_balor/finn_balor_demon_20.glb`
- `assets/models/2k26/general_vance/general_vance_default.glb`
- `assets/models/2k26/goldberg/goldberg_default.glb`
- `assets/models/2k26/goldust/default_attire.glb`
- `assets/models/2k26/gorgon/gorgon_big_daddy_v.glb`
- `assets/models/2k26/gorgon/gorgon_big_daddy_voodoo.glb`
- `assets/models/2k26/gorgon/gorgon_mabel_wwf.glb`
- `assets/models/2k26/gorgon/gorgon_viscera_1999.glb`
- `assets/models/2k26/gorgon/gorgon_viscera_2006.glb`
- `assets/models/2k26/gorgon/gorgon_viscera_ministry.glb`
- `assets/models/2k26/hammer/hammer_default.glb`
- `assets/models/2k26/husky_harris/husky_harris_default.glb`
- `assets/models/2k26/iron_tusk/iron_tusk_hawk_2k23.glb`
- `assets/models/2k26/ishowspeed/ishowspeed_wm42.glb`
- `assets/models/2k26/iyo_sky/default_attire.glb`
- `assets/models/2k26/jeff_hardy/jeff_hardy_default.glb`
- `assets/models/2k26/jey_uso_2019/default_attire.glb`
- `assets/models/2k26/jey_uso_2019/default_attire__bakedfile01.glb`
- `assets/models/2k26/john_cena/cena_towel_prop.glb`
- `assets/models/2k26/john_cena/john_cena_snme.glb`
- `assets/models/2k26/john_ford/john_ford_default.glb`
- `assets/models/2k26/john_ford/john_ford_stubble_blonde.glb`
- `assets/models/2k26/karl_anderson/karl_anderson_default.glb`
- `assets/models/2k26/karma/karma_default.glb`
- `assets/models/2k26/keith_lee/keith_lee_default.glb`
- `assets/models/2k26/kelly_kelly/2k26_stock.glb`
- `assets/models/2k26/kelly_kelly/kelly_kelly_default.glb`
- `assets/models/2k26/kendal_grey/kendal_grey_default.glb`
- `assets/models/2k26/kendal_grey/kendal_grey_outfit.glb`
- `assets/models/2k26/kevin_nash/kevin_nash_default.glb`
- `assets/models/2k26/khali/khali_default.glb`
- `assets/models/2k26/kid_glide/kid_glide_neville_nxt.glb`
- `assets/models/2k26/lady_rhiannon/lady_rhiannon_default.glb`
- `assets/models/2k26/lion_of_punjab/lion_of_punjab_default.glb`
- `assets/models/2k26/lita/lita_default.glb`
- `assets/models/2k26/liv_morgan_2019/default_attire.glb`
- `assets/models/2k26/liv_morgan_2019/default_attire__bakedfile01.glb`
- `assets/models/2k26/locomotive/locomotive_albert_1999.glb`
- `assets/models/2k26/locomotive/locomotive_albert_2000.glb`
- `assets/models/2k26/locomotive/locomotive_albert_kanetaru.glb`
- `assets/models/2k26/locomotive/locomotive_giant_bernard.glb`
- `assets/models/2k26/locomotive/locomotive_prince_albert_2k18.glb`
- `assets/models/2k26/locomotive/locomotive_prince_albert_tna.glb`
- `assets/models/2k26/locomotive/locomotive_tensai_2012.glb`
- `assets/models/2k26/logan_paul/logan_paul_vision.glb`
- `assets/models/2k26/luke_gallows/luke_gallows_default.glb`
- `assets/models/2k26/luke_harper/luke_harper_bladez_2k24.glb`
- `assets/models/2k26/luke_harper/luke_harper_zeepybee_2k22.glb`
- `assets/models/2k26/machine_tiger/machine_tiger_kawada.glb`
- `assets/models/2k26/marquis/marquis_kushida_2k25.glb`
- `assets/models/2k26/melissa_kennedy/melissa_kennedy_blend.glb`
- `assets/models/2k26/melissa_kennedy/melissa_kennedy_chyna_build.glb`
- `assets/models/2k26/melissa_kennedy/melissa_kennedy_hairswap.glb`
- `assets/models/2k26/muta/muta_default.glb`
- `assets/models/2k26/penta/penta_26.glb`
- `assets/models/2k26/penta/penta_2k25.glb`
- `assets/models/2k26/penta/penta_default.glb`
- `assets/models/2k26/priest/priest_default.glb`
- `assets/models/2k26/raja_ascendant/raja_ascendant_default.glb`
- `assets/models/2k26/raja_ascendant/raja_ascendant_era_koc2.glb`
- `assets/models/2k26/randy_orton/randy_orton_rated_rko.glb`
- `assets/models/2k26/randy_orton/randy_orton_retro.glb`
- `assets/models/2k26/randy_orton/randy_orton_retro_polo.glb`
- `assets/models/2k26/randy_orton/randy_orton_retro_tee.glb`
- `assets/models/2k26/randy_orton/randy_orton_wm42.glb`
- `assets/models/2k26/referee_10_2019/base.glb`
- `assets/models/2k26/referee_10_ecw_oldschool_2/base.glb`
- `assets/models/2k26/referee_20_2019/base.glb`
- `assets/models/2k26/referee_2_00/base.glb`
- `assets/models/2k26/referee_2_10/base.glb`
- `assets/models/2k26/referee_2_20/base.glb`
- `assets/models/2k26/referee_2_30/base.glb`
- `assets/models/2k26/referee_2_40/base.glb`
- `assets/models/2k26/referee_30_2019/base.glb`
- `assets/models/2k26/referee_60_2019/base.glb`
- `assets/models/2k26/referee_70_2019/base.glb`
- `assets/models/2k26/referee_80_2019/base.glb`
- `assets/models/2k26/referee_90_2019/base.glb`
- `assets/models/2k26/referee_adrian_butler/default_attire.glb`
- `assets/models/2k26/referee_aja_smith/default_attire.glb`
- `assets/models/2k26/referee_chad_patton/default_attire.glb`
- `assets/models/2k26/referee_charles_robinson/default_attire.glb`
- `assets/models/2k26/referee_chip_danning/default_attire.glb`
- `assets/models/2k26/referee_dallas_irvin/default_attire.glb`
- `assets/models/2k26/referee_dan_engler/default_attire.glb`
- `assets/models/2k26/referee_danilo_anfibio/default_attire.glb`
- `assets/models/2k26/referee_derek_sanders/default_attire.glb`
- `assets/models/2k26/referee_eddie_orengo/default_attire.glb`
- `assets/models/2k26/referee_f_00/base.glb`
- `assets/models/2k26/referee_f_10/base.glb`
- `assets/models/2k26/referee_f_20/base.glb`
- `assets/models/2k26/referee_f_2_00/base.glb`
- `assets/models/2k26/referee_f_2_10/base.glb`
- `assets/models/2k26/referee_f_2_20/base.glb`
- `assets/models/2k26/referee_f_2_30/base.glb`
- `assets/models/2k26/referee_f_2_40/base.glb`
- `assets/models/2k26/referee_f_30/base.glb`
- `assets/models/2k26/referee_f_40/base.glb`
- `assets/models/2k26/referee_f_50/base.glb`
- `assets/models/2k26/referee_f_60/base.glb`
- `assets/models/2k26/referee_f_70/base.glb`
- `assets/models/2k26/referee_f_80/base.glb`
- `assets/models/2k26/referee_f_90/base.glb`
- `assets/models/2k26/referee_felix_fernandez/default_attire.glb`
- `assets/models/2k26/referee_gary_wilson/default_attire.glb`
- `assets/models/2k26/referee_jason_ayers/default_attire.glb`
- `assets/models/2k26/referee_jeremy_marcus/default_attire.glb`
- `assets/models/2k26/referee_jessika_carr/default_attire.glb`
- `assets/models/2k26/referee_joey_gonzales/default_attire.glb`
- `assets/models/2k26/referee_rod_zapata/default_attire.glb`
- `assets/models/2k26/referee_ryan_tran/default_attire.glb`
- `assets/models/2k26/referee_shawn_bennett/default_attire.glb`
- `assets/models/2k26/roman_reigns/roman_reigns_joemashups.glb`
- `assets/models/2k26/roman_reigns/roman_reigns_wm42.glb`
- `assets/models/2k26/roman_reigns/wm41_2025.glb`
- `assets/models/2k26/roman_reigns/wm41_2025__bakedfile01.glb`
- `assets/models/2k26/shane_mcmahon/shane_mcmahon_king_of_the_ring_99.glb`
- `assets/models/2k26/stephanie_mcmahon/stephanie_mcmahon_raw_2002.glb`
- `assets/models/2k26/stephanie_mcmahon/stephanie_mcmahon_wm16_2018.glb`
- `assets/models/2k26/the_rock/the_rock_a0_2002.glb`
- `assets/models/2k26/vince_m/vince_m_1980s_announcer.glb`
- `assets/models/2k26/vince_m/vince_m_1998.glb`
- `assets/models/2k26/vince_m/vince_m_1998_suit.glb`
- `assets/models/2k26/wade_barrett_announcer/announcer_attire.glb`
- `assets/models/AARON_RUBEN.glb`
- `assets/models/ATLAS_VANCE_rigged.glb`
- `assets/models/BANNON.glb`
- `assets/models/BANNON_muscular.glb`
- `assets/models/BANNON_muscular_rig28.glb`
- `assets/models/BANNON_muscular_rigready.glb`
- `assets/models/BANNON_muscular_skinned.glb`
- `assets/models/BANNON_repaired.glb`
- `assets/models/BANNON_rigged.glb`
- `assets/models/BRUTUS.glb`
- `assets/models/BRUTUS_repaired.glb`
- `assets/models/CAIN_ELIAS_gear.glb`
- `assets/models/CAIN_ELIAS_gear_repaired.glb`
- `assets/models/CAIN_ELIAS_godwithin.glb`
- `assets/models/CAIN_ELIAS_godwithin_repaired.glb`
- `assets/models/CAIN_ELIAS_ring.glb`
- `assets/models/CAIN_ELIAS_ring_repaired.glb`
- `assets/models/CAIN_ELIAS_snakeskin.glb`
- `assets/models/CAIN_ELIAS_snakeskin_repaired.glb`
- `assets/models/CIPHER.glb`
- `assets/models/CIPHER_feral.glb`
- `assets/models/CIPHER_feral_v2.glb`
- `assets/models/CIPHER_minion.glb`
- `assets/models/CIPHER_minion_repaired.glb`
- `assets/models/CIPHER_repaired.glb`
- `assets/models/CIPHER_rigged.glb`
- `assets/models/CIPHER_rigged_repaired.glb`
- `assets/models/CIPHER_rigged_rig28.glb`
- `assets/models/CODY_gear.glb`
- `assets/models/CODY_gear_rig28.glb`
- `assets/models/CODY_gear_rigready.glb`
- `assets/models/CODY_gear_skinned.glb`
- `assets/models/CODY_sober.glb`
- `assets/models/CODY_sober_repaired.glb`
- `assets/models/CODY_stressed.glb`
- `assets/models/CODY_stressed_repaired.glb`
- `assets/models/ECHO.glb`
- `assets/models/ECHO_repaired.glb`
- `assets/models/EDWIN_KENNEDY.glb`
- `assets/models/EDWIN_KENNEDY_repaired.glb`
- `assets/models/EDWIN_KENNEDY_unchained.glb`
- `assets/models/EDWIN_KENNEDY_unchained_rig28.glb`
- `assets/models/EDWIN_KENNEDY_unchained_v2.glb`
- `assets/models/EL_TORO_DE_ORO.glb`
- `assets/models/EL_TORO_DE_ORO_repaired.glb`
- `assets/models/GOLEM_rigged.glb`
- `assets/models/HALL_NIGHTER.glb`
- `assets/models/HALL_NIGHTER_repaired.glb`
- `assets/models/HOLLOW.glb`
- `assets/models/HOLLOW_repaired.glb`
- `assets/models/JAGER.glb`
- `assets/models/JAGER_beard.glb`
- `assets/models/JAGER_beard_repaired.glb`
- `assets/models/JAGER_coat.glb`
- `assets/models/JAGER_repaired.glb`
- `assets/models/KAGE_rigged.glb`
- `assets/models/KOBRA.glb`
- `assets/models/MAIME.glb`
- `assets/models/MAIME_repaired.glb`
- `assets/models/MAIME_tattered.glb`
- `assets/models/MASTER_SENSEI.glb`
- `assets/models/MASTER_SENSEI_repaired.glb`
- `assets/models/MASTER_SENSEI_rose.glb`
- `assets/models/MASTER_SENSEI_rose_repaired.glb`
- `assets/models/MORTUS_rigged.glb`
- `assets/models/NPC_FINXSSE.glb`
- `assets/models/NPC_FINXSSE_repaired.glb`
- `assets/models/ONYX.glb`
- `assets/models/ONYX_corset.glb`
- `assets/models/ONYX_corset_repaired.glb`
- `assets/models/ONYX_corset_rig28.glb`
- `assets/models/ONYX_corset_rigready.glb`
- `assets/models/ONYX_corset_skinned.glb`
- `assets/models/ONYX_rig28.glb`
- `assets/models/ONYX_rigready.glb`
- `assets/models/ONYX_skinned.glb`
- `assets/models/ONYX_straightjacket.glb`
- `assets/models/ONYX_straightjacket_repaired.glb`
- `assets/models/ONYX_street.glb`
- `assets/models/ONYX_street_repaired.glb`
- `assets/models/O_GODD_DAMME_rigged.glb`
- `assets/models/PABLO.glb`
- `assets/models/PABLO_blackreign.glb`
- `assets/models/PABLO_blackreign_repaired.glb`
- `assets/models/PABLO_goldenbull.glb`
- `assets/models/PABLO_goldenbull_repaired.glb`
- `assets/models/PABLO_repaired.glb`
- `assets/models/PERK_SPANGLED_rigged.glb`
- `assets/models/RONIN_rigged.glb`
- `assets/models/SOMBRA_NEGRA.glb`
- `assets/models/STAN_COMBS_gear.glb`
- `assets/models/STAN_COMBS_gear_repaired.glb`
- `assets/models/STATIC.glb`
- `assets/models/STATIC_alt.glb`
- `assets/models/STATIC_alt_repaired.glb`
- `assets/models/STATIC_repaired.glb`
- `assets/models/STICKUP.glb`
- `assets/models/STICKUP_HQ.glb`
- `assets/models/STICKUP_repaired.glb`
- `assets/models/STICKUP_v3.glb`
- `assets/models/STONE_CORE_rigged.glb`
- `assets/models/TARZANIAN_DEVIL_dec.glb`
- `assets/models/TARZANIAN_DEVIL_dec_rig28.glb`
- `assets/models/TARZANIAN_DEVIL_skinned.glb`
- `assets/models/TITAN.glb`
- `assets/models/TITAN_unmasked.glb`
- `assets/models/TITAN_unmasked_repaired.glb`
- `assets/models/TITAN_v2.glb`
- `assets/models/TITAN_white.glb`
- `assets/models/TITAN_white_v2.glb`
- `assets/models/TRIPLE_XXX.glb`
- `assets/models/TRIPLE_XXX_repaired.glb`
- `assets/models/TRIPLE_XXX_suit.glb`
- `assets/models/TRIPLE_XXX_suit_repaired.glb`
- `assets/models/TRIPLE_XXX_tights.glb`
- `assets/models/TRIPLE_XXX_tights_repaired.glb`
- `assets/models/TRIPLE_XXX_trunks.glb`
- `assets/models/TRIPLE_XXX_trunks_repaired.glb`
- `assets/models/TYNESHIA.glb`
- `assets/models/TYNESHIA_repaired.glb`
- `assets/models/TYNESHIA_street.glb`
- `assets/models/TYNESHIA_street_repaired.glb`
- `assets/models/VIPER.glb`
- `assets/models/WILDEBEEST_rigged.glb`
- `assets/models/WRECK_PATTERSON.glb`
- `assets/models/WRECK_PATTERSON_attire2.glb`
- `assets/models/WRECK_PATTERSON_attire2_repaired.glb`
- `assets/models/WRECK_PATTERSON_attire3.glb`
- `assets/models/WRECK_PATTERSON_attire3_repaired.glb`
- `assets/models/WRECK_PATTERSON_godwithin.glb`
- `assets/models/WRECK_PATTERSON_godwithin_repaired.glb`
- `assets/models/ZEPHYR_rigged.glb`
- `assets/models/wrestler_base.glb`
- `assets/models/wrestler_base_rig28.glb`
- `assets/models/xbot.glb`

## 6. Non-.glb files under `assets/models/` (fetched listings only)

### main (18 files)
- `assets/models/2k26/README.md`
- `assets/models/2k26/index.json`
- `assets/models/2k26/joemashups-index.json`
- `assets/models/2k26/roster-meta-joemashups.json`
- `assets/models/2k26/roster-meta-wave2.json`
- `assets/models/2k26/roster-meta-wave3a.json`
- `assets/models/2k26/roster-meta-wave3b.json`
- `assets/models/2k26/roster-meta-wave3c.json`
- `assets/models/2k26/roster-meta-wave3g.json`
- `assets/models/2k26/roster-meta-wave3h.json`
- `assets/models/2k26/verify-gate-report.json`
- `assets/models/2k26/wave2-index.json`
- `assets/models/2k26/wave3a-index.json`
- `assets/models/2k26/wave3b-index.json`
- `assets/models/2k26/wave3c-index.json`
- `assets/models/2k26/wave3g-index.json`
- `assets/models/2k26/wave3h-index.json`
- `assets/models/CANON_MODELS.md`

### muse/web-upgrade (28 files)
- `assets/models/2k26/README.md`
- `assets/models/2k26/index.json`
- `assets/models/2k26/joemashups-index.json`
- `assets/models/2k26/roster-meta-joemashups.json`
- `assets/models/2k26/roster-meta-wave2.json`
- `assets/models/2k26/roster-meta-wave3a.json`
- `assets/models/2k26/roster-meta-wave3b.json`
- `assets/models/2k26/roster-meta-wave3c.json`
- `assets/models/2k26/roster-meta-wave3d.json`
- `assets/models/2k26/roster-meta-wave3e.json`
- `assets/models/2k26/roster-meta-wave3f.json`
- `assets/models/2k26/roster-meta-wave3g.json`
- `assets/models/2k26/roster-meta-wave3h.json`
- `assets/models/2k26/roster-meta-wave3i.json`
- `assets/models/2k26/roster-meta-wave3j.json`
- `assets/models/2k26/verify-gate-report.json`
- `assets/models/2k26/wave2-index.json`
- `assets/models/2k26/wave3a-index.json`
- `assets/models/2k26/wave3b-index.json`
- `assets/models/2k26/wave3c-index.json`
- `assets/models/2k26/wave3d-index.json`
- `assets/models/2k26/wave3e-index.json`
- `assets/models/2k26/wave3f-index.json`
- `assets/models/2k26/wave3g-index.json`
- `assets/models/2k26/wave3h-index.json`
- `assets/models/2k26/wave3i-index.json`
- `assets/models/2k26/wave3j-index.json`
- `assets/models/CANON_MODELS.md`

## 7. Directory inventory

### 7.1 `assets/models/2k26/` subdirectories on main (99)
`abyss`, `aj_styles`, `alexa_bliss_2019`, `animal`, `arena`, `austin_theory`, `bianca_belair_2019`, `big_e`, `boogeyman`, `booker_t_announcer`, `bron_breakker`, `cactus_jack`, `chris_jericho`, `chyna`, `cm_punk`, `cody_rhodes`, `corey_graves`, `edge`, `el_grande_americano`, `finn_balor`, `ishowspeed`, `iyo_sky`, `jey_uso_2019`, `john_cena`, `karl_anderson`, `kelly_kelly`, `kendal_grey`, `kevin_nash`, `khali`, `liv_morgan_2019`, `locomotive`, `logan_paul`, `matt_hardy`, `michael_cole`, `mike_rome`, `muta`, `nia_jax_2019`, `nic_nemeth`, `pac`, `penta`, `priest`, `randy_orton`, `referee_00_2019`, `referee_10_2019`, `referee_10_ecw_oldschool_2`, `referee_20_2019`, `referee_2_00`, `referee_2_10`, `referee_2_20`, `referee_2_30`, `referee_2_40`, `referee_2_50`, `referee_2_80_scratchlogo2`, `referee_2_90_blocklogo2`, `referee_30_2019`, `referee_40_2019`, `referee_50_2019`, `referee_60_2019`, `referee_70_2019`, `referee_80_2019`, `referee_90_2019`, `referee_adrian_butler`, `referee_aja_smith`, `referee_chad_patton`, `referee_charles_robinson`, `referee_chip_danning`, `referee_dallas_irvin`, `referee_dan_engler`, `referee_danilo_anfibio`, `referee_derek_sanders`, `referee_eddie_orengo`, `referee_f_10`, `referee_felix_fernandez`, `referee_gary_wilson`, `referee_jason_ayers`, `referee_jeremy_marcus`, `referee_jessika_carr`, `referee_joey_gonzales`, `referee_john_cone`, `referee_rod_zapata`, `referee_ryan_tran`, `referee_shawn_bennett`, `referee_victoria_dericco`, `rhea_ripley_2019`, `ric_flair`, `ricochet`, `ring_bell_staff_2017`, `roman_reigns`, `rusev`, `scott_hall`, `scott_steiner`, `shane`, `sting`, `test`, `the_miz`, `the_rock`, `titus_oneil`, `torrie_wilson`, `wade_barrett_announcer`

### 7.2 `assets/models/2k26/` subdirectories ONLY on muse/web-upgrade (84)
`agent_canuck`, `air_jordan`, `akon_warrior`, `ass_man_billy`, `astrid`, `auditor_prime`, `auditor_second`, `blue_p6`, `bradshaw`, `bray_wyatt`, `bret_hart`, `brisk_cj`, `captain_unity`, `carmelo_hayes`, `cassian_thorne`, `celtic_fury`, `chip`, `chris_benoit`, `chris_benoit_2006`, `chris_bey`, `cierra`, `cold_frost`, `crux`, `daniel_garcia`, `dice`, `eddie_guerrero`, `farooq`, `fiend`, `finance_demon`, `general_vance`, `goldberg`, `goldust`, `gorgon`, `hammer`, `husky_harris`, `iron_tusk`, `jeff_hardy`, `john_ford`, `karma`, `keith_lee`, `kid_glide`, `lady_rhiannon`, `lion_of_punjab`, `lita`, `luke_gallows`, `luke_harper`, `machine_tiger`, `marquis`, `mdickie_legend`, `melissa_kennedy`, `nexus_prime`, `raja_ascendant`, `red_cloud`, `referee_f_00`, `referee_f_20`, `referee_f_2_00`, `referee_f_2_10`, `referee_f_2_20`, `referee_f_2_30`, `referee_f_2_40`, `referee_f_30`, `referee_f_40`, `referee_f_50`, `referee_f_60`, `referee_f_70`, `referee_f_80`, `referee_f_90`, `road_dogg`, `ryback`, `shane_mcmahon`, `shawn_michaels`, `skip_sheffield`, `solaris_justice`, `stephanie_mcmahon`, `terry_funk`, `the_cubist`, `the_vandal`, `trevor_lee`, `trick_williams`, `triple_h`, `vader`, `vince_m`, `weapons`, `x_kid`

### 7.3 `assets/models/2k26/` index/meta files
- main (17): README.md, index.json, joemashups-index.json, roster-meta-joemashups.json, roster-meta-wave2.json, roster-meta-wave3a.json, roster-meta-wave3b.json, roster-meta-wave3c.json, roster-meta-wave3g.json, roster-meta-wave3h.json, verify-gate-report.json, wave2-index.json, wave3a-index.json, wave3b-index.json, wave3c-index.json, wave3g-index.json, wave3h-index.json
- web (27): README.md, index.json, joemashups-index.json, roster-meta-joemashups.json, roster-meta-wave2.json, roster-meta-wave3a.json, roster-meta-wave3b.json, roster-meta-wave3c.json, roster-meta-wave3d.json, roster-meta-wave3e.json, roster-meta-wave3f.json, roster-meta-wave3g.json, roster-meta-wave3h.json, roster-meta-wave3i.json, roster-meta-wave3j.json, verify-gate-report.json, wave2-index.json, wave3a-index.json, wave3b-index.json, wave3c-index.json, wave3d-index.json, wave3e-index.json, wave3f-index.json, wave3g-index.json, wave3h-index.json, wave3i-index.json, wave3j-index.json

## 8. Character models elsewhere — `assets/characters/`

Top-level listing on `main` (35 entries): `CHARACTER_IMPORT_LOG.md` (37,041 B) plus 34 character subdirectories:
`_contact_sheets`, `awa_pop`, `bruno`, `buffalo_bill`, `cain_elias`, `cornerstone`, `cyborg_stick_up`, `doc_frank`, `edwin_kennedy`, `jager`, `kevin`, `kiko_tanaka`, `king_tyrant`, `kinpo`, `kray_z`, `kronos`, `master_sensei`, `michiko`, `pablo`, `pantera`, `purple_rain`, `ronye`, `scimitar`, `silvertongue`, `skull`, `star`, `tarzanian_devil`, `theory`, `titan`, `trap_shinobi`, `vain_abel`, `wreck_patterson`, `yukihyo`, `zui`

Per-subdirectory contents were NOT listed live (blocked by the 429 hard stop — see §12). The file list below is taken from `CHARACTER_IMPORT_LOG.md` (import dated 2026-11-19), which is the repo's own record of what was imported into these directories. 69 Bannon-side attire files are named in the log (all under `assets/characters/`):
- `assets/characters/awa_pop/awa_pop_attire01.glb`
- `assets/characters/awa_pop/awa_pop_attire02.glb`
- `assets/characters/bruno/bruno_attire01.glb`
- `assets/characters/bruno/bruno_attire02.glb`
- `assets/characters/buffalo_bill/buffalo_bill_attire01.glb`
- `assets/characters/buffalo_bill/buffalo_bill_attire02.glb`
- `assets/characters/buffalo_bill/buffalo_bill_attire03.glb`
- `assets/characters/cain_elias/cain_elias_attire01.glb`
- `assets/characters/cain_elias/cain_elias_attire02.glb`
- `assets/characters/cain_elias/cain_elias_attire03.glb`
- `assets/characters/cain_elias/cain_elias_attire04.glb`
- `assets/characters/cain_elias/cain_elias_attire05.glb`
- `assets/characters/cornerstone/cornerstone_attire01.glb`
- `assets/characters/cyborg_stick_up/cyborg_stick_up_attire01.glb`
- `assets/characters/cyborg_stick_up/cyborg_stick_up_attire02.glb`
- `assets/characters/doc_frank/doc_frank_attire01.glb`
- `assets/characters/doc_frank/doc_frank_attire02.glb`
- `assets/characters/doc_frank/doc_frank_attire03.glb`
- `assets/characters/edwin_kennedy/edwin_kennedy_attire01.glb`
- `assets/characters/edwin_kennedy/edwin_kennedy_attire02.glb`
- `assets/characters/jager/jager_attire01.glb`
- `assets/characters/jager/jager_attire02.glb`
- `assets/characters/jager/jager_attire03.glb`
- `assets/characters/kevin/kevin_attire01.glb`
- `assets/characters/kiko_tanaka/kiko_tanaka_attire01.glb`
- `assets/characters/kiko_tanaka/kiko_tanaka_attire02.glb`
- `assets/characters/king_tyrant/king_tyrant_attire01.glb`
- `assets/characters/king_tyrant/king_tyrant_attire02.glb`
- `assets/characters/king_tyrant/king_tyrant_attire03.glb`
- `assets/characters/king_tyrant/king_tyrant_attire04.glb`
- `assets/characters/kinpo/kinpo_attire01.glb`
- `assets/characters/kinpo/kinpo_attire02.glb`
- `assets/characters/kronos/kronos_attire01.glb`
- `assets/characters/kronos/kronos_attire02.glb`
- `assets/characters/kronos/kronos_attire03.glb`
- `assets/characters/master_sensei/master_sensei_attire01.glb`
- `assets/characters/michiko/michiko_attire01.glb`
- `assets/characters/michiko/michiko_attire02.glb`
- `assets/characters/pablo/pablo_attire01.glb`
- `assets/characters/pablo/pablo_attire02.glb`
- `assets/characters/pantera/pantera_attire01.glb`
- `assets/characters/pantera/pantera_attire02.glb`
- `assets/characters/pantera/pantera_attire03.glb`
- `assets/characters/pantera/pantera_tail.glb`
- `assets/characters/purple_rain/purple_rain_attire01.glb`
- `assets/characters/scimitar/scimitar_attire01.glb`
- `assets/characters/silvertongue/silvertongue_attire01.glb`
- `assets/characters/skull/skull_attire01.glb`
- `assets/characters/star/star_attire01.glb`
- `assets/characters/star/star_attire02.glb`
- `assets/characters/star/star_attire03.glb`
- `assets/characters/tarzanian_devil/tarzanian_devil_attire01.glb`
- `assets/characters/theory/theory_attire01.glb`
- `assets/characters/theory/theory_attire02.glb`
- `assets/characters/theory/theory_attire03.glb`
- `assets/characters/theory/theory_attire04.glb`
- `assets/characters/titan/titan_attire01.glb`
- `assets/characters/titan/titan_attire02.glb`
- `assets/characters/vain_abel/vain_abel_attire01.glb`
- `assets/characters/vain_abel/vain_abel_attire02.glb`
- `assets/characters/vain_abel/vain_abel_attire03.glb`
- `assets/characters/vain_abel/vain_abel_attire04.glb`
- `assets/characters/wreck_patterson/wreck_patterson_attire01.glb`
- `assets/characters/wreck_patterson/wreck_patterson_attire02.glb`
- `assets/characters/wreck_patterson/wreck_patterson_attire03.glb`
- `assets/characters/yukihyo/yukihyo_attire01.glb`
- `assets/characters/yukihyo/yukihyo_attire02.glb`
- `assets/characters/yukihyo/yukihyo_attire03.glb`
- `assets/characters/zui/zui_attire01.glb`

The log's table has 137 rows mentioning a `.glb`; 69 rows mention 'Tripo' and 67 rows say 'Tripo material' in the Notes column. The remaining rows are AshLane / western-heart / Drive sources (see §10.4). Note the log also names files that were NOT imported (contact-sheet candidates) and source paths in other repos — the 69 above are the Bannon-side destinations only.

## 9. `tripo` mentions across the repo (code search)

`search_code` query `tripo repo:mhvnsnt/Bannon`, default branch: **188 files** contain the string `tripo` (case-insensitive; API `total_count` reported 187, 188 items were returned across 7 pages of 30/30/30/30/30/30/8). Full file list:
- `.claude/agents/caw_generation_subagent.md`
- `.env.example`
- `000_BANNON_PRIME_DIRECTIVE.md`
- `BANNON_CONTEXT.md`
- `CLAUDE.md`
- `CharacterModelGen.ts`
- `DaemonCore.ts`
- `OPEN_SOURCE_STACK.md`
- `Off The Top Rope Book 5_ Level 99.txt`
- `UNIFY.md`
- `app/src/main/cpp/NexusWatchdog.cpp`
- `app/src/main/cpp/comms/TwoWayCommandParser.cpp`
- `app/src/main/cpp/engine/RefereeAI.cpp`
- `app/src/main/cpp/engine/RefereeAI.h`
- `assets/characters/CHARACTER_IMPORT_LOG.md`
- `assets/creation/wwe2k26-caw-catalog.json`
- `assets/creation/wwe2k26-creation-suite-extended.json`
- `assets/models/2k26/roster-meta-wave3b.json`
- `assets/models/CANON_MODELS.md`
- `assets/reference/env_snapshots/README.md`
- `assets/reference/other-games/other-repos.md`
- `assets/retargeted-2k26rig/cornerstone_report.json`
- `assets/retargeted-2k26rig/michiko_report.json`
- `bannon_blender_rig.py`
- `bannon_customizer.js`
- `bannon_research_matrix.md`
- `box3d-0.1.0/src/triangle_manifold.c`
- `canon/godwithin/GOD_WITHIN_mode.md`
- `docs/AI_WORKING_CONTRACT.md`
- `docs/ASSET_RENAME_PLAN.md`
- `docs/CUSTOMIZER.md`
- `docs/FORGE_blueprint.md`
- `docs/HANDOFF_CURRENT_WORK.md`
- `docs/MODEL_GEN_STATUS.md`
- `docs/MODEL_RIGGING.md`
- `docs/agent-handoff/PRODUCERBOT_WORKFLOW.md`
- `docs/bannon-gap-2k26.md`
- `docs/bannon-hidden-props-catalogue.md`
- `docs/bannon-missing-append-merge.md`
- `docs/bannon-missing-list-done.md`
- `docs/bannon-put-together-fighters-animations.md`
- `docs/bannon-put-together-like-2k26.md`
- `docs/bannon-unblock-cluster-a-access-repo.md`
- `docs/bannon-visual-check-wh-prs.md`
- `docs/bannon-wired-append-a1.md`
- `docs/evidence/vm-sweep-2026-11-21/vm-home-loose/models_verify.log`
- `docs/full-pull/INVENTORY-OTHER-GAMES.md`
- `docs/handoff/web-upgrade-coverage.md`
- `docs/handoff/web-upgrade-frontend.md`
- `docs/handoff/web-upgrade-models.md`
- `docs/handoff/web-upgrade-theory-model.md`
- `docs/lane-records/2k-wireup/orig/CharacterModelGen.ts`
- `docs/lane-records/2k-wireup/orig/assets/models/CANON_MODELS.md`
- `docs/lane-records/2k-wireup/orig/docs/CUSTOMIZER.md`
- `docs/lane-records/2k-wireup/orig/src/components/BannonSandbox.tsx`
- `docs/lane-records/2k-wireup/orig/unreal/Source/BannonCore/Public/BannonArena.h`
- `docs/lane-records/grok-declined/lane-arena-suite/audit/bannon-main/BannonArena-core.h`
- `docs/lane-records/grok-declined/lane-arena-suite/audit/wh/COMBINED-CREATION-SUITE.md`
- `docs/lane-records/grok-declined/lane-arena-suite/audit/wh/WWE2K-CREATION-SUITE-TARGETS.md`
- `docs/lane-records/grok-declined/lane-arena-suite/audit/wh/pull-2k19.json`
- `docs/lane-records/grok-declined/lane-arena-suite/audit/wh/pull-2k22.json`
- `docs/lane-records/grok-declined/lane-arena-suite/audit/wh/pull-2k26.json`
- `docs/lane-records/grok-declined/lane-northstars/native-test/include/bannon_anim_bridge.h`
- `docs/lane-records/rig-mechanics/PROOFSET.md`
- `docs/lane-records/rig-mechanics/SKIN_HEALTH.md`
- `docs/lane-records/rig-mechanics/land.py`
- `docs/lane-records/rig-mechanics/proofset/cornerstone_report.json`
- `docs/lane-records/rig-mechanics/proofset/michiko_report.json`
- `docs/lane-records/rigfix/analysis/DIAGNOSIS.md`
- `docs/lane-records/rigfix/analysis/FIX_DESIGN.md`
- `docs/lane-records/rigfix/repro/REPRO_REPORT.md`
- `docs/lane-records/rigfix/scripts/rigfix_step1.py`
- `docs/lane-records/sweep-meta/build_staging_new.py`
- `docs/lane-records/sweep-meta/staging-new/docs/evidence/rigfix-2026-11-20/README.md`
- `docs/lane-records/we-theme/roster.json`
- `docs/model-mapping/HUNT_LIST.md`
- `docs/model-mapping/HUNT_LIST_PHASE2.md`
- `docs/model-mapping/MODEL_MAPPING.md`
- `docs/model-mapping/WAVE3B_REPORT.md`
- `docs/model-mapping/auto-rig/PIPELINE.md`
- `docs/model-mapping/auto-rig/evidence/pose_cain_a1.log`
- `docs/model-mapping/auto-rig/evidence/pose_vain_a1.log`
- `docs/model-mapping/auto-rig/evidence/pose_vain_a2.log`
- `docs/model-mapping/auto-rig/evidence/pose_vain_a3.log`
- `docs/model-mapping/auto-rig/evidence/pose_vain_a4.log`
- `docs/model-mapping/build-queue/BUILD_QUEUE.md`
- `docs/model-mapping/build-queue/HUNT_LEADS.md`
- `docs/model-mapping/canon-sweep/RESWEEP_REPORT.md`
- `docs/model-mapping/canon-sweep/SWEEP_MAP.md`
- `docs/model-mapping/canon-sweep/resweep/STREAM1_NEW_FINDS.md`
- `docs/model-mapping/roster-completeness/ROSTER_GAP_LIST.md`
- `docs/model-mapping/wh-pullover/WH_PULLOVER_CAIN_VAIN.md`
- `docs/model-mapping/wh-pullover/cain-elias-ATTIRE-SLOTS.md`
- `docs/model-mapping/wh-pullover/cain-elias-CANON.md`
- `docs/model-mapping/wh-pullover/vainabel-ATTIRE-SLOTS.md`
- `docs/model-mapping/wh-pullover/vainabel-CANON.md`
- `docs/model-mapping/wh-pullover/vainabel-attire1-tripo-pull-manifest.json`
- `docs/production-bible/RIG_REPAIR_PIPELINE.md`
- `docs/rig-mechanics/PROOFSET.md`
- `docs/rig-mechanics/SKIN_HEALTH.md`
- `docs/upgrade-program/NOTES.md`
- `docs/verify-program/coordinator/BOOK_MATCHES.md`
- `docs/verify-program/lanes/model-upgrade-sourcing/wh_branches.json`
- `docs/verify-program/lanes/model-upgrade-sourcing/wh_branches5.json`
- `docs/verify-program/lanes/model-upgrade-sourcing/wh_branches6.json`
- `docs/verify-program/lanes/model-upgrade-sourcing/wh_branches7.json`
- `docs/verify-program/lanes/model-upgrade-sourcing/wh_branches8.json`
- `forge_server/README.md`
- `forge_server/app.py`
- `godmode/src/components/QuantumChat.tsx`
- `hunyuan3d_batch_generator.py`
- `imports/MANIFEST.md`
- `imports/codedummy/TRIPO3D_BLUEPRINT.md`
- `imports/modly/README.md`
- `imports/modly/api/README.md`
- `logs/patch_notes/patch_v1.1.0_conversation_log.json`
- `logs/patch_notes/patch_v1.1.1_conversation_log.json`
- `logs/patch_notes/patch_v1.1.2_conversation_log.json`
- `logs/patch_notes/patch_v1.1.4_conversation_log.json`
- `model_forge_module.html`
- `native/include/bannon_anim_bridge.h`
- `out/QA_BASELINE.md`
- `roadmap/Evolution_Tracker.md`
- `roster.json`
- `server/caw/CharacterGenerator.cjs`
- `server/caw/CharacterGenerator.js`
- `server/caw/Tripo3DAlternative.cjs`
- `server/caw/Tripo3DAlternative.js`
- `src/components/BannonSandbox.tsx`
- `src/data/model_sources.json`
- `src/data/roster.json`
- `src/modules/sculpt.html`
- `src/pipeline/NexusMeshForge.cpp`
- `src/pipeline/NexusMeshForge.h`
- `src/scripts/scrape-nextgen-pipelines.ts`
- `src/services/TelegramBotService.ts`
- `stickup/STICKUP_CHARACTER_CARD.md`
- `tools/2k26-everything-sweep/build_bricks.py`
- `tools/2k26-everything-sweep/build_payloads.py`
- `tools/2k26-everything-sweep/extracts/extract_props.txt`
- `tools/assets/decimate_rigs.cjs`
- `tools/assets/optimize_gltf.cjs`
- `tools/bricks-2k26/BANNON_2K26_CREATION_EXT.html`
- `tools/forge/FORGE.md`
- `tools/forge/generate.py`
- `tools/forge/work/FORGE_TEST_DUMMY/manifest.json`
- `tools/gen/hf_pipeline.py`
- `tools/generative/GENERATIVE_PIPELINE.md`
- `tools/harness/models_verify.cjs`
- `tools/hidden-assets/BANNON_HIDDEN_PROPS_WIRED.json`
- `tools/mocap/move_sheet.py`
- `tools/model_diag/fix_texture_slots.cjs`
- `tools/model_diag/rig_audit.cjs`
- `tools/model_diag/skinqa.cjs`
- `tools/model_diag/strip_satellites.cjs`
- `tools/model_preview/README.md`
- `tools/model_preview/autorig.js`
- `tools/models/image_to_3d.py`
- `tools/models/ingest_character.sh`
- `tools/models/merge_wave3b_models.py`
- `tools/models/render_portraits.py`
- `tools/models/rig_theory.py`
- `tools/models/setup_image_to_3d.sh`
- `tools/models/tripo_session.cjs`
- `tools/promo-pack-kit/promo_gates.py`
- `tools/promo-pack-kit/rig_measure.py`
- `tools/rigging/auto-rig/transfer_rig.py`
- `tools/rigging/auto-rig/validate_rigged.py`
- `tools/rigging/rom_qa.cjs`
- `tools/rigready/skin.cjs`
- `tools/rigready/split.cjs`
- `tools/show-mode-play/bricks/262_k26_systems_data.js`
- `tools/statue-to-game/AGENTS.md`
- `tools/statue-to-game/PIPELINE.md`
- `tools/statue-to-game/mesh_intake_check.py`
- `tools/sweep/theory/open_pr.py`
- `tools/tripo-pull/README.md`
- `tools/tripo-pull/requirements.txt`
- `tools/tripo-pull/tripo-pull.py`
- `tools/tripo/generate.mjs`
- `tools/tripo/pull_library.mjs`
- `tools/unirig/batch_rerig.py`
- `tools/unirig/tripo_normalize.cjs`
- `unreal/CONVERSION.md`
- `unreal/Source/BannonCore/Private/BannonDNAParser.cpp`
- `unreal/Source/BannonCore/Public/BannonArena.h`
- `unreal/Source/BannonCore/Public/BannonDNAParser.h`
- `visuals/models_verify_report_after.json`

### 9.1 Matched snippets for the most Tripo-central files (from the search API's `text_matches`)

```
unique files with matches: 188
## assets/models/CANON_MODELS.md
   ... These GLBs were generated by Tripo3D and uploaded with **Claude-assigned filenames that were partly wrong** (Tripo names files generically; earlier passes mislabeled several Maime meshes as "BANNON_*"). Identity here is established from the **baked texture atlas** (the only ground truth —
   ... ## Rig state — why some are "static" Every Tripo GLB ships **zero skinned bones**. The *rigready* exports split the body into 15 mesh nodes named exactly `pelvis/chest/head/shL/shR/elL/elR/haL/haR/hipL/hipR/knL/knR/ftL/ftR`. The
## assets/characters/CHARACTER_IMPORT_LOG.md
   ...  **Compression.** Most Tripo-derived files use `EXT_meshopt_compression` + `KHR_mesh_quantization`. three.js needs `GLTFLoader.setMeshoptDecoder(MeshoptDecoder)` to load them. 
   ... |---|---|---|---|---|---|---|---|---| | Cain Elias | `cain_elias/cain_elias_attire01.glb` | WH Tripo attire 1 (rigged) | western-heart : `roster/cain-elias/attires/attire1/model-rigged.glb` | 1.82 | 2.03 (Undertaker reference in WH canon; current Bannon CAIN_ELIAS_ring = 1.85) | 50-joint Mixamo-style names (Hips/Spine/LeftArm...) | CMU135_04_boxing (CMU mocap #135_04, public CMU database) | GLB he
## tools/models/tripo_session.cjs
   ... #!/usr/bin/env node /* tripo_session.cjs — use the OWNER'S OWN Tripo account through a LOGIN, not an API key.  *  *   TRIPO_EMAIL=... TRIPO_PASSWORD=... node tools/models/tripo_session.cjs --login  *   node tools/models/tripo_session.cjs --check  *   node tools/models/tripo_session.cjs --list            # what is in the account's workspace  *   node tools/models/tripo_session.cjs --pull <id> --nam
## tools/statue-to-game/PIPELINE.md
   ...  **What this is:** You make "statue" models with Tripo AI — they look great standing still, but they can't move, fight, or play. This pipeline turns a statue into a
   ... ### 1. INTAKE — "Is this statue usable?" **What:** We load your Tripo file and check the basics: how big is it, how many parts, is it standing in a neutral pose, are there holes, does it have textures.
## tools/statue-to-game/AGENTS.md
   ...  ## STAGE 0b — RECEIVE  - Input: owner drops a Tripo export (`.glb` or `.obj`) into   `assets/models/intake/<character>_statue.<ext>`. Never rename or move it. - Write a checkpoint FIRST (`~/workspace/agent-ops/ckpt.sh`) with a complete   `resume_brief`, heartbeat every 15 min, per the checkpoint-first law.
## tools/tripo-pull/tripo-pull.py
   ... """ tripo-pull — Download 3D models from Tripo3D Studio. 
   ...  Tripo locked free exports behind a paywall / their site has Cloudflare and auth issues, but models shared via public links expose their files through
## tools/tripo-pull/README.md
   ...  Tripo Studio locked free exports behind a paywall, and their site has Cloudflare / auth weirdness that blocks exports even when you have them.
   ...    download URL. Works with no sign-in for any model that has a public    share link (free-tier Tripo models are public by default). 2. **Page HTML scrape** — fallback that extracts embedded model URLs from
## tools/tripo/generate.mjs
   ... #!/usr/bin/env node // BANNON Tripo generator — text->3D for the AGENT-OWNED game-only fighters (CLAUDE.md directive). // Full loop: prompt -> Tripo task -> poll -> download GLB -> auto-SKIN (v4.2) -> bank to assets/models/. // Needs TRIPO_API_KEY (tsk_…) with CREDITS. Usage: //   node tools/tripo/generate.mjs VIPER            # one character from gen_prompts.json //   node tools/tripo/generate.mj
## tools/tripo/pull_library.mjs
   ... #!/usr/bin/env node // Pull the owner's generated models from the Tripo platform via the official API. // Needs TRIPO_API_KEY (a tsk_… key from platform.tripo3d.ai -> API Keys). tcli_ CLI tokens do NOT work. //   node tools/tripo/pull_library.mjs            # list recent tasks //   node tools/tripo/pull_library.mjs --pull     # download every successful model to assets/models/incoming/ // Multiple
## tools/unirig/tripo_normalize.cjs
   ...          // Calculate the exact floor-anchor offset: Y_Offset = (Tripo_Y_Max * Scale_M) / 2         // Wait, the prompt says: Y_Offset = (Tripo_Y_Max * Scale_M) / 2
   ...         }, null, 2));         console.log(`\nNo arguments provided. Generating sample run with Tripo_Y_Max = 5.42...`);         processTripoBounds(sampleIn, sampleOut);
## tools/models/image_to_3d.py
   ...  OWNER: "We would have more models if u had got a good tripo 3d alternative working." 
   ...  The alternative is TripoSR, and the joke is that it IS Tripo — Stability AI built it WITH Tripo AI and released the weights MIT (stabilityai/TripoSR, 167k downloads). Single image in, textured mesh
## tools/models/rig_theory.py
   ... """CPU auto-rig for Theory's Tripo Attire 1 (Blender 4.0.2, no GPU).  Same method as the models lane's rig_numbered.py (rigid part assignment, NOT
   ... Numbered, see docs/handoff/web-upgrade-models.md), adapted for a SINGLE fused 1M-vert T-pose Tripo mesh instead of 22 separate part meshes: 
## docs/MODEL_GEN_STATUS.md
   ... they're not generated yet:  ## The blocker is the generation BACKEND, not the pipeline The pipeline is built and ready (`tools/tripo/generate.mjs` + curated `gen_prompts.json`, then `tools/rigready/skin.cjs` v4.4 auto-skins the result). What's missing is a working text→3D service: - **Tripo:** the REST key authenticates, but the account balance is **0 credits** — every generate   returns code 2010
## docs/MODEL_RIGGING.md
   ... auto-rigger: **UniRig**.  ## Why UniRig - **UniRig** — *One Model to Rig Them All* (SIGGRAPH 2025), by Tsinghua University + VAST/Tripo —   the same VAST/Tripo lineage as our existing Tripo generation pipeline (`tools/tripo/`).   - Repo: https://github.com/VAST-AI-Research/UniRig   - Checkpoint: https://huggingface.co/VAST-AI/UniRig (auto-downloaded by the scripts)
## docs/model-mapping/wh-pullover/vainabel-attire1-tripo-pull-manifest.json
   ...   "owner": "eqqq57218",   "published": null,   "resolved_via": "public-api",   "model_url": "https://tripo-data.rg1.data.tripo3d.com/tripo-studio/20261017/be70c31c-5381-49f8-9456-c62a4c8dffaa/tripo_pbr_model_be70c31c-5381-49f8-9456-c62a4c8dffaa_meshopt.glb?Key-Pair-Id=K1676C64NMVM2J&Policy=eyJTdGF0ZW1lbnQiOlt7IlJlc291cmNlIjoiaHR0cHM6Ly90cmlwby1kYXRhLnJnMS5kYXRhLnRyaXBvM2QuY29tL3RyaXBvLXN0dWRpby8yM
## imports/MANIFEST.md
   ... # imports/ — folded-in projects (added as organized modules; wire in as needed)  - **modly/** — Modly: open-source image/model generation project (Tripo/Meshy-style). Aligns with the   BANNON self-hosted gen pipeline (gen_selfhosted_server.mjs + Hunyuan3D notebook). Its api/ has the 3D   post-processing (uv_unwrapper, texture_baker) reference. Windows build .obj artifacts stripped. - **kinetic-san
## tools/forge/FORGE.md
   ... |---|---|---|---|---|---|---|---| | **TripoSR** | Tripo/Stability | **MIT** | image → mesh | ✅ (`--bake-texture`) | **~6 GB** | decent (2024-era) | **DEFAULT** | | **TRELLIS** | Microsoft | **MIT** | text/image → mesh | ✅ PBR | ~16 GB | top tier | upgrade path (`--backend trellis`) |
   ...  `tools/tripo/generate.mjs` (Tripo API, paid credits, `TRIPO_API_KEY`) still works and is untouched. The Forge is the free alternative in front of the same
## docs/FORGE_blueprint.md
   ... - **DAEMON** — `CharacterModelGen.ts`: `self` provider hits **our** forge via `OWN_GEN_URL`; `meshy`   / `tripo` are only fallbacks. Runs on Railway (CPU) so it's always-on and cheap; the API keys/URLs   never touch the client.
   ... - **Daemon** → Railway (CPU, always-on). Set `OWN_GEN_URL=https://<gpu-host>` (+ optional   `OWN_GEN_KEY`). No Meshy/Tripo keys needed once `self` is up. - **Forge** → a GPU host you control:
## tools/rigready/split.cjs
   ... #!/usr/bin/env node /* BANNON rigready splitter — makes ANY single-mesh humanoid GLB (Tripo "clean" export) engine-riggable.  * Splits the mesh into the 15 named parts (pelvis/chest/head/shL/…) the auto-rig binds by name, so the  * output loads in-game fully articulated — the same thing Tripo's own "rigready" export does, but OURS,  * so we never wait on Tripo again. Usage: node split.cjs <in.glb>
## tools/model_preview/README.md
   ... | Already has Bones (Mixamo/FBX/authored GLB) | **skinned** | used as-is | | Mesh nodes named `pelvis/chest/head/shL/…` (Tripo *rigready*) | **named-parts** | synthetic REST skeleton, each part attached to its like-named joint | | Several unnamed meshes | **chunks** | nearest-centroid attach (Goro) |
   ...   auto-rig treats the converted skinned/named result like any other. - **Single-mesh Tripo previews**: re-export as *rigready* (named-part split) to make them animate. 
## tools/model_preview/autorig.js
   ...  *   B. named-parts — mesh nodes named pelvis/chest/head/shL/… -> synthetic REST skeleton,  *                    each part attached to its LIKE-NAMED joint (the Tripo "rigready" case).  *   C. chunks      — several unnamed meshes -> nearest-centroid attach (Goro case).
   ...     meshes.forEach(function(mesh){       // name-match first (Tripo), else nearest centroid (Goro)       var named=null; for(var k in nm.by){ if(nm.by[k]===mesh){ named=BN[k]; break; } }
## server/caw/Tripo3DAlternative.cjs
   ... class Tripo3DAlternative {     constructor() { this.dnaPayload = null; }     loadDNAPayload(dna) { this.dnaPayload = dna; console.log("[CAW Pipeline] Loaded DNA Payload:", dna); }
   ...     generateGLBMorphs(opts) { console.log("[CAW Pipeline] Generating Base GLB Morphs using DNA modifiers for " + (opts ? opts.character : 'base') + "..."); return "/models/caw_generated_base.glb"; } } module.exports = { Tripo3DAlternative };
## docs/model-mapping/MODEL_MAPPING.md
   ... |---|---:|---:|---|---| | Tripo3D / western-heart character GLBs | 30 | 69 | `assets/characters/<name>/` (hosting checkout + repo) | Mars's own builds + western-heart Tripo work. cain_elias 5, pantera 4, king_tyrant 4, theory 4, vain_abel 4, buffalo_bill 3, doc_frank 3, jager 3, kronos 3, star 3, wreck_patterson 3, yukihyo 3, others 1–2. | | Top-level game GLBs | 34 base names | 570 files | `asset
   ... | Brisk CJ | Tripo3D build (original character) | | Blue P6 | Tripo3D build (original character) | | Red Cloud | Book match #147 Nakota exists (KoC2 UNDECODABLE) — the KoC2 decoder fills it; or a Tripo3D build of the book character |
## docs/model-mapping/auto-rig/PIPELINE.md
   ...  - **S1 — normalized rig space.** The twin's mesh POSITIONs. Tripo normalized   the mesh to a unit cube before rigging (Cain: Y ∈ [-1, 1]).
   ... The twin's mesh can be ROTATED against its own skeleton — Vain a2 ~13°, a3 ~45° about Y (Tripo source damage; the twins render with their skeletons off their meshes). Proven by joint-vs-weighted-centroid distances: clean
## docs/handoff/web-upgrade-models.md
   ... is vendored and the engine patches every GLTFLoader with `setMeshoptDecoder`. This lane's job was verification (a meshopt Tripo GLB loads — see below), not vendoring.
   ...   static — a mapped bone is driven by the physics skeleton every frame).   Sample: Cain a1 (meshopt Tripo), Titan a1 (AshLane 0.98 m), Pantera a2   (22-joint rig, via attire slot), Theory a1 (static), Perk Spangled
```

## 10. What the four docs say about Tripo (quotes)

### 10.1 `assets/models/CANON_MODELS.md` — the canon identity manifest (4 'Tripo' mentions)

> "These GLBs were generated by Tripo3D and uploaded with **Claude-assigned filenames that were partly wrong** (Tripo names files generically; earlier passes mislabeled several Maime meshes as "BANNON_*"). Identity here is established from the **baked texture atlas** (the only ground truth — material UUID is stable across every duplicate export) plus the owner's tells:"

> "Every Tripo GLB ships **zero skinned bones**. The *rigready* exports split the body into 15 mesh nodes named exactly `pelvis/chest/head/shL/shR/elL/elR/haL/haR/hipL/hipR/knL/knR/ftL/ftR`."

> "Files marked **single-mesh** are one un-split mesh — they load but stay a static prop until a *rigready* (named-part) export of the same mesh is provided by the Tripo pipeline."

The 5 distinct Tripo meshes by material UUID (6 attires): `386f14fb` BANNON (`BANNON.glb`, named-part rig), `f8bae5d8` BANNON Muscular alt (`BANNON_muscular.glb`, single-mesh), `efcf3606` MAIME (`MAIME.glb`, named-part rig), `816d669b` MAIME Tattered alt (`MAIME_tattered.glb`, named-part rig), `2554cf43` ONYX Chola/Spiked (`ONYX.glb`, single-mesh), `7079dc00` ONYX Corset/Vamp (`ONYX_corset.glb`, single-mesh). Batch 2–4 owner-made auto-skinned additions are also Tripo-sourced: STICK-UP (`STICKUP.glb`), CIPHER (`CIPHER.glb`, `CIPHER_feral.glb`, `CIPHER_minion.glb`), ECHO (`ECHO.glb`), ONYX Street (`ONYX_street.glb`), CODY (`CODY_sober.glb`, `CODY_stressed.glb`), CAIN ELIAS (`CAIN_ELIAS_ring.glb`, `CAIN_ELIAS_snakeskin.glb`, `CAIN_ELIAS_gear.glb`), HALL NIGHTER (`HALL_NIGHTER.glb`), STATIC (`STATIC.glb`, `STATIC_alt.glb`), ONYX straightjacket (`ONYX_straightjacket.glb`).

### 10.2 `tools/statue-to-game/PIPELINE.md` — Statue → Game Character Pipeline (4 'Tripo' mentions)

> "**What this is:** You make "statue" models with Tripo AI — they look great standing still, but they can't move, fight, or play. This pipeline turns a statue into a working game character."

> "**What:** We load your Tripo file and check the basics: how big is it, how many parts, is it standing in a neutral pose, are there holes, does it have textures."

> "Scale the statue to real-world size (meters) … reduce the triangle count if it's absurdly heavy (Tripo statues are often 500k+ triangles; games want ~15–30k)."

Nine stages: intake → cleanup → auto-rig (Mixamo / AccuRIG / Rigify) → skinning → weight fixes → animation (retargeted mocap) → export as `.glb` → 7-gate verification → owner approval. Intake drops go in `assets/models/intake/<character>_statue.<ext>` (per `tools/statue-to-game/AGENTS.md`).

### 10.3 `tools/models/tripo_session.cjs` — owner's Tripo account via login (18 'Tripo' mentions)

> "`tripo_session.cjs` — use the OWNER'S OWN Tripo account through a LOGIN, not an API key."

> "OWNER: "could hook up my tripo 3d account to this through logins and not API keys"."

> "WHY THIS IS THE SECOND CHOICE, NOT THE FIRST: tools/models/image_to_3d.py generates a mesh here in ~25 seconds on CPU with no account, no credits and no queue, and it is MIT. Use the Tripo account when its quality is worth the credits — for hero characters — and generate locally for the long tail."

> "CREDENTIALS COME FROM THE ENVIRONMENT, ARE USED ONCE, AND ARE NEVER WRITTEN TO DISK. The session lands in .claude/tripo/session.json, and .claude/ is gitignored, so a token never reaches the repo."

Commands: `--login` (TRIPO_EMAIL/TRIPO_PASSWORD env), `--check`, `--list` (workspace contents), `--pull <id> --name KAGE`. Logs in at `https://www.tripo3d.ai/login`, app at `https://www.tripo3d.ai/app`.

### 10.4 `assets/characters/CHARACTER_IMPORT_LOG.md` — character import log, 2026-11-19 (72 'Tripo' mentions)

> "Import of character models from the owner's other repos into Bannon, 2026-11-19 (America/New_York). Every file below is a straight copy of the source GLB except where the Notes column says otherwise."

> "Static Tripo exports come out about 0.98 m tall (Tripo normalises to a unit box), and the AshLane builds also sit at about 0.98 m, so both need a uniform scale at load time: scale = target ÷ measured."

> "**Compression.** Most Tripo-derived files use `EXT_meshopt_compression` + `KHR_mesh_quantization`. three.js needs `GLTFLoader.setMeshoptDecoder(MeshoptDecoder)` to load them."

Per-row Notes examples: `WH Tripo attire 1 (rigged)` (Cain Elias attire01), `WH Tripo attire 2 (static)`, `Drive Tripo, rigged`, `Robed / hooded (Tripo)`, `Attire 1 "Leo man" (owner Tripo original, static)` (Pantera), `Attire 2 "Leopard King" (Tripo, refit rig + 4-bone tail)`. Sources: western-heart commit `967495e63072`, AshLanev2 `a707d2593cbb`, drive-storage `7a7d947efec4`, western-heart release `leoman-restore-20261020`. Several rows carry `share_url=https://studio.tripo3d.ai/3d-model/…` / `tripo_url=…` (Vain Abel, Yukihyō).

## 11. Determination — which files are Tripo-made

The repo does **not** tag each .glb with provenance, so this is a per-doc determination, not a per-file flag in the repo:

- **Tripo-made, documented:** the top-level canon families in `CANON_MODELS.md` (BANNON / MAIME / ONYX + `_muscular`, `_tattered`, `_corset`, `_street`, `_straightjacket`, `_rigready` / `_repaired` derivatives, plus CAIN ELIAS, CIPHER, ECHO, STICK-UP, CODY, HALL NIGHTER, STATIC attires) and the 69 `assets/characters/*_attire*.glb` files in the import log whose Notes say 'Tripo material' / 'Tripo' (67 + 2 rows). These are the files the owner's 'log EVERY Tripo-made model' instruction is about.
- **NOT Tripo — 2K-extracted:** everything under `assets/models/2k19/`, `2k20/`, `2k22/` (web only), `2k26/` — these are WWE 2K19/2K20/2K22/2K26 extraction outputs (the 2k26 per-character dirs hold the stock 2K26 roster, referees, announcers, `weapons`, etc.).
- **Unknown provenance (never listed):** the 14 top-level dirs in §12 (`anims`, `arena_props`, `crowd`, `dropins`, `env`, `face`, `koc2`, `mdickie_bases`, `mdickie_char`, `parts`, `props`, `vpw2`, `wmxix`, `2k22`) — names suggest arena/props/crowd/MD-Verse content, but their contents were never fetched, so no provenance claim can be made for them yet.
- **Tooling that touches Tripo:** `tools/tripo/generate.mjs` (text→3D via Tripo API, needs `TRIPO_API_KEY` + credits), `tools/tripo/pull_library.mjs` (pull owner's Tripo library via API), `tools/tripo-pull/tripo-pull.py` + `README.md` (download via public share links, no sign-in), `tools/models/tripo_session.cjs` (owner's account via browser login), `tools/unirig/tripo_normalize.cjs`, `tools/rigready/split.cjs` (recreates Tripo 'rigready' splits locally), `tools/statue-to-game/*` (statue→game pipeline), `tools/models/image_to_3d.py` (TripoSR local alternative). Per `docs/MODEL_GEN_STATUS.md`: 'the REST key authenticates, but the account balance is **0 credits** — every generate returns code 2010'.

## 12. Gaps — exactly what a follow-up run still needs to fetch (no retries were made after the 429)

### 12.1 Subdirectories that returned HTTP 429 (never listed)
**main — 11 dirs:**
- `assets/models/2k26/michael_cole`
- `assets/models/2k26/muta`
- `assets/models/2k26/nia_jax_2019`
- `assets/models/2k26/nic_nemeth`
- `assets/models/2k26/randy_orton`
- `assets/models/2k26/referee_10_2019`
- `assets/models/2k26/referee_20_2019`
- `assets/models/2k26/referee_2_10`
- `assets/models/2k26/referee_2_20`
- `assets/models/2k26/referee_2_30`
- `assets/models/2k26/referee_2_40`
**muse/web-upgrade — 44 dirs:**
- `assets/models/2k26/matt_hardy`
- `assets/models/2k26/mdickie_legend`
- `assets/models/2k26/michael_cole`
- `assets/models/2k26/mike_rome`
- `assets/models/2k26/nexus_prime`
- `assets/models/2k26/nia_jax_2019`
- `assets/models/2k26/nic_nemeth`
- `assets/models/2k26/pac`
- `assets/models/2k26/red_cloud`
- `assets/models/2k26/referee_00_2019`
- `assets/models/2k26/referee_2_50`
- `assets/models/2k26/referee_2_80_scratchlogo2`
- `assets/models/2k26/referee_2_90_blocklogo2`
- `assets/models/2k26/referee_40_2019`
- `assets/models/2k26/referee_50_2019`
- `assets/models/2k26/referee_john_cone`
- `assets/models/2k26/referee_victoria_dericco`
- `assets/models/2k26/rhea_ripley_2019`
- `assets/models/2k26/ric_flair`
- `assets/models/2k26/ricochet`
- `assets/models/2k26/ring_bell_staff_2017`
- `assets/models/2k26/road_dogg`
- `assets/models/2k26/rusev`
- `assets/models/2k26/ryback`
- `assets/models/2k26/scott_hall`
- `assets/models/2k26/scott_steiner`
- `assets/models/2k26/shane`
- `assets/models/2k26/shawn_michaels`
- `assets/models/2k26/skip_sheffield`
- `assets/models/2k26/solaris_justice`
- `assets/models/2k26/sting`
- `assets/models/2k26/terry_funk`
- `assets/models/2k26/test`
- `assets/models/2k26/the_cubist`
- `assets/models/2k26/the_miz`
- `assets/models/2k26/the_vandal`
- `assets/models/2k26/titus_oneil`
- `assets/models/2k26/torrie_wilson`
- `assets/models/2k26/trevor_lee`
- `assets/models/2k26/trick_williams`
- `assets/models/2k26/triple_h`
- `assets/models/2k26/vader`
- `assets/models/2k26/weapons`
- `assets/models/2k26/x_kid`

### 12.2 Directories never attempted (job-builder miss, not 429s)
- Top-level (both branches where present): `assets/models/2k22` (web only), `assets/models/anims`, `assets/models/arena_props`, `assets/models/crowd`, `assets/models/dropins`, `assets/models/env`, `assets/models/face`, `assets/models/koc2`, `assets/models/mdickie_bases`, `assets/models/mdickie_char`, `assets/models/parts`, `assets/models/props`, `assets/models/vpw2`, `assets/models/wmxix`
- Nested: `assets/models/2k20/gangrel/entrance`, `assets/models/2k26/locomotive/entrance`, `assets/models/2k26/titus_oneil/entrance`
- `assets/characters/` — all 34 per-character subdirectories (live listing; the log-derived list in §8 is not a substitute).

### 12.3 Notes for the follow-up run
- Fetch sequentially or at low concurrency — the 429s began after ~240 rapid parallel `get_file_contents` calls in ~4 minutes.
- The 8 extra `2k19` subdirs on web (`brodie_lee`, `edge`, `iron_tusk`, `pylon`, `shaolin_shadow`, `shinsuke_nakamura`, `skip_sheffield`, `the_animal`) and the 84 extra `2k26` subdirs on web (§7.2) were listed at the directory level but their contents were only fetched where they appear in §5's web list; the 44 failed web dirs in §12.1 are the missing ones.
- No repo writes were made by this enumeration (read-only CLI calls only).
