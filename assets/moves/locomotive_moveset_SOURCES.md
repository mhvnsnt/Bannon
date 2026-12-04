# LOCOMOTIVE moveset — sources


**Character:** LOCOMOTIVE — Matt Bloom, Albert 1999 (default). Hand-built real moveset for the Locomotive-perfected lane; the rig work runs in parallel.

**Companion file:** `locomotive_moveset.json` — the LOCOMOTIVE entry in `roster_movesets.json` format (fill slots + the 109 curated view + unfilled lists + move-clip-map additions). Merge it per the `_note` in that file.


## Key facts


- **Primary source: WWF No Mercy (N64, 2000), ROM moveset file `0x246`** (Albert) — 98 distinct moves, 119 slots, every move `clip_status: linked` to the western-heart NPY animation bank (5,787 clips). **All 98 are used in this set; none unused.**
- **Cross-check: WWF WrestleMania 2000 (N64, 1999)** — 93 moves; 42 shared with No Mercy (normalized names), 51 WM2000-only. Every WM2000 move is `clip_status: gap` (no WM2000 NPY bank exists yet), so WM2000 is cross-check only — no WM2000 move is used as a clip. No Mercy wins every conflict (later game, fuller set).
- **2K26 pooled library: 4 moves only, all gap-fillers.** Matt Bloom is NOT in WWE 2K26 stock — no 2K26-native moveset exists for him (confirmed: zero Bloom/Albert/Locomotive/A-Train/Tensai mentions in PR #278's `moveset_2k26_index.json`, 33 characters / 51 charIds). The 4 are: Sit-Out Powerbomb 1 (the Baldo Bomb, his real-life finisher — no Baldo Bomb exists in the 2K26 library and no powerbomb exists in either AKI set) + 3 leverage pins (School Boy 1, School Boy 3, 2K26 Small Package Hold — AKI has no pin moves at all).
- **No invented moves, no placeholder names, no procedural fillers.** Every move traces to a No Mercy anim file id or a 2K26 library move id. Moves keep their original names, including the prefixed pooled forms (`No Mercy …`, `2K26 Small Package Hold`) and the one unnamed move kept as decoded (`No Mercy Unnamed Move 0x3C5E`, Enzigiri Kick Reversal).
- **Slots are never renumbered.** The 109-slot curated view sits on the 439-slot fill model exactly as defined in `src/data/moveset2k.ts` (MOVESET_SLOTS) and `moveset_schema.json`.

## PR #278 alignment (verified via the GitHub API, 2026-11-21)


- PR [mhvnsnt/Bannon#278](https://github.com/mhvnsnt/Bannon/pull/278) (`muse/movesets-2k26-first` @ `e99d71ec`, base `muse/web-upgrade`) — branch name and head SHA confirmed through the API before fetching; both files fetched at that ref.
- `moveset_2k26_index.json` (33 characters, 51 charIds): **Matt Bloom has no 2K26 charId** — no mention of Bloom / Albert / Locomotive / A-Train / Tensai anywhere in the file.
- `moveset_priority.json` (294 characters): **LOCOMOTIVE is absent** — no entry under any key. The file's own rule still classifies him: he is a WWE person with no 2K26 moveset in hand, which is the file's `wwe_2k_legacy` class — precedent: `wildebeest`, `mokk_gnarly`, `sam_kennedy`, each `order: ["no_mercy", …]` with the note *"WWE person with no 2K26 moveset in hand — needs older-2K (2K25/2K24/2K23) moveset data; own-game moves stay first until it lands"* and `"needs_2k_moveset": true`. Recommended entry for LOCOMOTIVE: `class: wwe_2k_legacy`, `order: ["no_mercy", "wm2k", "2k26", "procedural"]`, `primary: no_mercy`, `needs_2k_moveset: true`. Flag to the priority lane to add him — this lane does not edit that file.
- **Mars's 2026-11-21 ~17:27 refinement, applied:** characters from other games keep their movesets fully from their own games; WWE/2K people get WWE 2K movesets (2K26 first). Bloom is a WWE person — and his No Mercy / WrestleMania 2000 sets ARE WWE games (WWF, 1999–2000), so the AKI-primary structure is consistent with the refinement, not in tension with it: his own-game moves are WWE moves, they lead the set, and the 2K26 pooled equivalents sit where his own games have a genuine gap (finisher powerbomb, pins) or as switchable alternatives. Hand-tooled/procedural moves are nowhere in this set (none used).

## Counts


| | Filled | Total |
|---|---|---|
| Curated 109 view | **65** | 109 |
| Fill slots | **109** | 439 (421 move slots + 18 AI sliders) |
| Fill assignments | **209** | — |
| Distinct moves | **102** | 98 No Mercy + 4 2K26 |
| No Mercy moves used | **98 / 98** | 0 unused |

For scale: the 2K26 build's median curated-109 fill across real 2K26 wrestlers is 75 (max 84, ceiling 91 — 18 curated slots have no 2K26 range at all). A 1999 AKI set has no carry system, no pins, no springboards and no match-type moves, so 65 is the honest ceiling for Albert's real data; every unfilled slot is named with its reason below.

## Clip status — read this before merging


Fill values in `locomotive_moveset.json` are **source-bank clip identifiers**, not Bannon runtime clips yet. This is deliberate: inventing `AKI_*` names for clips that do not exist would recreate the phantom references the 2026-11-20 repair cleaned out (3,754 of them).

- **No Mercy (98 moves): `NOMERCY_ANIM_<fid>`** — the clip exists as a decoded NPY in the western-heart bank (`teardown/wwf-no-mercy/animations/clips/anim_<fid>.npy`). Convert with `tools/aki/aki_to_bannon.py` to play in-engine. **0/98 are converted to Bannon `AKI_*` clips yet** — verified by scanning all 1,414 banked clips' `_aki.file_id` values (only 46 AKI clips are banked at all, covering other wrestlers' signatures). None of Albert's 98 moves is among the 16 `move_clip_map_additions.json` playable-now entries.
- **2K26 (4 moves): `2k26_<library_id>`** — the clip FILE is proven to exist in the CAK catalogs (`move-clip-linkage.json`, status `file-known`; the motion-ID join rule is verified on 4,543 records), but the file has not been extracted yet (Oracle VM disk). Only 194 of 8,167 2K26 moves are `verified` with clip records in hand, and none of the 4 used here is among them — the verified set is almost all unnamed/system moves. Extraction + AnimIT conversion is the 2K26 clip lane's work.
- **Receiver halves: none recorded.** 0/98 No Mercy moves carry a `recv_anim_file_id` in `source_clip_map.json` or a `recv` in `move_library.json`. The NPY bank may still hold the P2 halves (620 P1/P2 pairs were merged library-wide); pairing them is conversion-lane work.
- **Do NOT run the clip audit expecting these values to resolve** until conversion lands. The `_move_clip_map` section in the JSON carries the display-name → clip entries for `assets/moves/move_clip_map.json` wiring once the clips exist.

## Curated 109 — provenance


One move per slot (first-fit curated view, same rule as the 2K26 build). Directional strike slots (up/down/left/right) are an editorial distribution of Albert's real strikes — AKI has no directional variants; the moves are his, the directions are assignment, not source data. Same for the face-up/face-down split of his standing ground attacks (AKI ground strikes do not distinguish orientation).

| Slot | Move | Source | Clip | Clip status |
|---|---|---|---|---|
| apron_drag | No Mercy Club to Chest | NM 0x41BB (anim 3737) | NOMERCY_ANIM_41BB | linked (NPY) |
| apron_grapple_in | — | — | — | UNFILLED (see below) |
| apron_strike_in | — | — | — | UNFILLED (see below) |
| apron_strike_out | No Mercy Middle Kick | NM 0x41DD (anim 3771) | NOMERCY_ANIM_41DD | linked (NPY) |
| apron_suplex_out | — | — | — | UNFILLED (see below) |
| carry_cradle | — | — | — | UNFILLED (see below) |
| carry_firemans | — | — | — | UNFILLED (see below) |
| carry_powerbomb | — | — | — | UNFILLED (see below) |
| carry_shoulder | — | — | — | UNFILLED (see below) |
| carry_slam | — | — | — | UNFILLED (see below) |
| carry_throw | — | — | — | UNFILLED (see below) |
| corner_avalanche_front | — | — | — | UNFILLED (see below) |
| corner_avalanche_rear | — | — | — | UNFILLED (see below) |
| corner_choke | — | — | — | UNFILLED (see below) |
| corner_grapple_heavy | No Mercy Mudhole Stomping | NM 0x3CC6 (anim 2468) | NOMERCY_ANIM_3CC6 | linked (NPY) |
| corner_grapple_light | Multiple Chops | NM 0x3C8A (anim 2408) | NOMERCY_ANIM_3C8A | linked (NPY) |
| corner_running | No Mercy Body Attack | NM 0x3BA5 (anim 2179) | NOMERCY_ANIM_3BA5 | linked (NPY) |
| corner_strike | No Mercy Multiple Clothesline | NM 0x3C80 (anim 2398) | NOMERCY_ANIM_3C80 | linked (NPY) |
| corner_tree_of_woe | — | — | — | UNFILLED (see below) |
| dive_barricade | — | — | — | UNFILLED (see below) |
| dive_middle_rope | — | — | — | UNFILLED (see below) |
| dive_outside | No Mercy Asai Moonsault | NM 0x41B2 (anim 3728) | NOMERCY_ANIM_41B2 | linked (NPY) |
| dive_top_grounded | No Mercy Diving Elbow 3 | NM 0x41B1 (anim 3727) | NOMERCY_ANIM_41B1 | linked (NPY) |
| dive_top_standing | No Mercy Diving Moonsault | NM 0x40C3 (anim 3489) | NOMERCY_ANIM_40C3 | linked (NPY) |
| fin_1 | Sit-Out Powerbomb 1 | 2K26 #50488 (2k26_sit_out_powerbomb_1) | 2k26_sit_out_powerbomb_1 | 2K26 file-known |
| fin_2 | Tiger Suplex '85 Pin | NM 0x397E (anim 1628) | NOMERCY_ANIM_397E | linked (NPY) |
| fin_3 | No Mercy Diving Moonsault | NM 0x40C3 (anim 3489) | NOMERCY_ANIM_40C3 | linked (NPY) |
| fin_4 | — | — | — | UNFILLED (see below) |
| fin_5 | — | — | — | UNFILLED (see below) |
| foot_catch | — | — | — | UNFILLED (see below) |
| grapple_back_heavy | No Mercy Sideslam | NM 0x3862 (anim 1344) | NOMERCY_ANIM_3862 | linked (NPY) |
| grapple_back_light | No Mercy Back Rake | NM 0x386E (anim 1356) | NOMERCY_ANIM_386E | linked (NPY) |
| grapple_front_heavy | No Mercy Michinoku Driver | NM 0x3589 (anim 615) | NOMERCY_ANIM_3589 | linked (NPY) |
| grapple_front_light | No Mercy Scoop Slam | NM 0x339F (anim 125) | NOMERCY_ANIM_339F | linked (NPY) |
| ground_down_deadlift | — | — | — | UNFILLED (see below) |
| ground_down_grapple_heavy | — | — | — | UNFILLED (see below) |
| ground_down_grapple_light | No Mercy Rear Naked Choke /Delay | NM 0x3E7B (anim 2905) | NOMERCY_ANIM_3E7B | linked (NPY) |
| ground_down_strike | No Mercy Elbow Drop 06 | NM 0x4088 (anim 3430) | NOMERCY_ANIM_4088 | linked (NPY) |
| ground_down_submission | No Mercy Reverse Achilles Lock | NM 0x4038 (anim 3350) | NOMERCY_ANIM_4038 | linked (NPY) |
| ground_seated_grapple | No Mercy Camel Clutch 2 | NM 0x3F0F (anim 3053) | NOMERCY_ANIM_3F0F | linked (NPY) |
| ground_seated_strike | No Mercy Double Axe Handle 2 | NM 0x3F56 (anim 3124) | NOMERCY_ANIM_3F56 | linked (NPY) |
| ground_up_deadlift | — | — | — | UNFILLED (see below) |
| ground_up_grapple_heavy | — | — | — | UNFILLED (see below) |
| ground_up_grapple_light | No Mercy Choke Hold | NM 0x3DF3 (anim 2769) | NOMERCY_ANIM_3DF3 | linked (NPY) |
| ground_up_strike | Stomp 01 2 | NM 0x408A (anim 3432) | NOMERCY_ANIM_408A | linked (NPY) |
| ground_up_submission | No Mercy Figure 4 Leg Lock | NM 0x3FFC (anim 3290) | NOMERCY_ANIM_3FFC | linked (NPY) |
| hold_ground_sub_1 | No Mercy Sleeper Hold 3 | NM 0x3EB5 (anim 2963) | NOMERCY_ANIM_3EB5 | linked (NPY) |
| hold_ground_sub_2 | No Mercy Rear Naked Choke /Delay | NM 0x3E7B (anim 2905) | NOMERCY_ANIM_3E7B | linked (NPY) |
| hold_limb_arm | No Mercy Arm Breaker | NM 0x41C9 (anim 3751) | NOMERCY_ANIM_41C9 | linked (NPY) |
| hold_limb_leg | No Mercy Reverse Achilles Lock | NM 0x4038 (anim 3350) | NOMERCY_ANIM_4038 | linked (NPY) |
| hold_stand_sub_1 | No Mercy Guillotine Choke | NM 0x3659 (anim 823) | NOMERCY_ANIM_3659 | linked (NPY) |
| hold_stand_sub_2 | — | — | — | UNFILLED (see below) |
| hold_working_1 | No Mercy Choke Hold | NM 0x3DF3 (anim 2769) | NOMERCY_ANIM_3DF3 | linked (NPY) |
| hold_working_2 | — | — | — | UNFILLED (see below) |
| leverage_pin_1 | School Boy 1 | 2K26 #50480 (2k26_school_boy_1) | 2k26_school_boy_1 | 2K26 file-known |
| leverage_pin_2 | School Boy 3 | 2K26 #50994 (2k26_school_boy_3) | 2k26_school_boy_3 | 2K26 file-known |
| leverage_pin_3 | 2K26 Small Package Hold | 2K26 #50369 (2k26_2k26_small_package_hold) | 2k26_2k26_small_package_hold | 2K26 file-known |
| match_cage | — | — | — | UNFILLED (see below) |
| match_ladder | — | — | — | UNFILLED (see below) |
| match_rumble | — | — | — | UNFILLED (see below) |
| match_table | — | — | — | UNFILLED (see below) |
| match_weapons | — | — | — | UNFILLED (see below) |
| other_comeback | No Mercy Jumping Side Hook Kick | NM 0x3D76 (anim 2644) | NOMERCY_ANIM_3D76 | linked (NPY) |
| other_dirty_1 | No Mercy Back Rake | NM 0x386E (anim 1356) | NOMERCY_ANIM_386E | linked (NPY) |
| other_dirty_2 | — | — | — | UNFILLED (see below) |
| other_drag_attack | No Mercy Stomp 3 | NM 0x41E4 (anim 3778) | NOMERCY_ANIM_41E4 | linked (NPY) |
| other_run_grapple | No Mercy Bulldog 2 | NM 0x4172 (anim 3664) | NOMERCY_ANIM_4172 | linked (NPY) |
| other_run_strike | Front Round Dropkick | NM 0x3BD2 (anim 2224) | NOMERCY_ANIM_3BD2 | linked (NPY) |
| other_show_1 | Pimp Lariat | NM 0x3B5B (anim 2105) | NOMERCY_ANIM_3B5B | linked (NPY) |
| other_show_2 | — | — | — | UNFILLED (see below) |
| pre_attack | — | — | — | UNFILLED (see below) |
| pre_pose | Taunt 091 | NM 0x42CF (anim 4013) | NOMERCY_ANIM_42CF | linked (NPY) |
| pre_taunt | No Mercy Taunt 001 3 | NM 0x42FF (anim 4061) | NOMERCY_ANIM_42FF | linked (NPY) |
| rear_strike | — | — | — | UNFILLED (see below) |
| rope_lean_grapple | — | — | — | UNFILLED (see below) |
| rope_lean_strike | — | — | — | UNFILLED (see below) |
| rope_rebound_grapple | Rock Spinebuster | NM 0x3A7F (anim 1885) | NOMERCY_ANIM_3A7F | linked (NPY) |
| rope_rebound_strike | No Mercy Running Headbutt | NM 0x3BCE (anim 2220) | NOMERCY_ANIM_3BCE | linked (NPY) |
| rope_slingshot | — | — | — | UNFILLED (see below) |
| run_grapple | No Mercy Swinging Neck Breaker | NM 0x4154 (anim 3634) | NOMERCY_ANIM_4154 | linked (NPY) |
| run_strike | No Mercy Clothesline L 02 | NM 0x3B75 (anim 2131) | NOMERCY_ANIM_3B75 | linked (NPY) |
| sig_1 | No Mercy Michinoku Driver | NM 0x3589 (anim 615) | NOMERCY_ANIM_3589 | linked (NPY) |
| sig_2 | No Mercy Double Arm DDT | NM 0x34D7 (anim 437) | NOMERCY_ANIM_34D7 | linked (NPY) |
| sig_3 | No Mercy Knee Smash | NM 0x366F (anim 845) | NOMERCY_ANIM_366F | linked (NPY) |
| sig_4 | No Mercy Front Face Pancake | NM 0x3625 (anim 771) | NOMERCY_ANIM_3625 | linked (NPY) |
| sig_5 | Rock Spinebuster | NM 0x3A7F (anim 1885) | NOMERCY_ANIM_3A7F | linked (NPY) |
| spring_corner | — | — | — | UNFILLED (see below) |
| spring_outside | — | — | — | UNFILLED (see below) |
| spring_running | — | — | — | UNFILLED (see below) |
| spring_standing | — | — | — | UNFILLED (see below) |
| stand_heavy_down | Spinning Wheel Kick 02 | NM 0x3B3C (anim 2074) | NOMERCY_ANIM_3B3C | linked (NPY) |
| stand_heavy_left | No Mercy Jumping Front Dropkick | NM 0x3AD3 (anim 1969) | NOMERCY_ANIM_3AD3 | linked (NPY) |
| stand_heavy_neutral | Pimp Lariat | NM 0x3B5B (anim 2105) | NOMERCY_ANIM_3B5B | linked (NPY) |
| stand_heavy_right | No Mercy Throat Thrust 01 | NM 0x3AB9 (anim 1943) | NOMERCY_ANIM_3AB9 | linked (NPY) |
| stand_heavy_up | Backhand Blow 02 | NM 0x3B16 (anim 2036) | NOMERCY_ANIM_3B16 | linked (NPY) |
| stand_light_down | No Mercy Front Kick 01 | NM 0x333C (anim 26) | NOMERCY_ANIM_333C | linked (NPY) |
| stand_light_left | No Mercy Front Kick 05 | NM 0x3340 (anim 30) | NOMERCY_ANIM_3340 | linked (NPY) |
| stand_light_neutral | Chop 03 | NM 0x332A (anim 8) | NOMERCY_ANIM_332A | linked (NPY) |
| stand_light_right | No Mercy Stomp 2 | NM 0x41E2 (anim 3776) | NOMERCY_ANIM_41E2 | linked (NPY) |
| stand_light_up | No Mercy Elbow Strike | NM 0x3325 (anim 3) | NOMERCY_ANIM_3325 | linked (NPY) |
| super_finisher | — | — | — | UNFILLED (see below) |
| taunt_crowd | No Mercy Taunt 001 4 | NM 0x4301 (anim 4063) | NOMERCY_ANIM_4301 | linked (NPY) |
| taunt_favorite | No Mercy Taunt 019 | NM 0x443D (anim 4379) | NOMERCY_ANIM_443D | linked (NPY) |
| taunt_opponent | No Mercy Taunt 001 6 | NM 0x43D6 (anim 4276) | NOMERCY_ANIM_43D6 | linked (NPY) |
| taunt_wakeup | No Mercy Taunt 008 | NM 0x42F4 (anim 4050) | NOMERCY_ANIM_42F4 | linked (NPY) |
| whip_corner | — | — | — | UNFILLED (see below) |
| whip_normal | — | — | — | UNFILLED (see below) |
| whip_rebound_attack | Powerslam 01 | NM 0x3A2D (anim 1803) | NOMERCY_ANIM_3A2D | linked (NPY) |
| whip_strong | — | — | — | UNFILLED (see below) |

## Fill (439) — provenance


Lists are the moves available in that situation (cap 0 = unlimited per the schema). Single-move slots serialize as a plain string, multi-move as a list — the fill's own convention.

| Slot | Label | Moves (source) | Clip values |
|---|---|---|---|
| AP_DRAG | Drag to Apron | No Mercy Club to Chest [NM 0x41BB (anim 3737)] | NOMERCY_ANIM_41BB |
| AP_RS_STAND | To Ringside · vs Standing | No Mercy Strong Kick [NM 0x41E0 (anim 3774)] | NOMERCY_ANIM_41E0 |
| AP_RS_SUP | To Ringside · vs Supine | No Mercy Asai Moonsault [NM 0x41B2 (anim 3728)] | NOMERCY_ANIM_41B2 |
| AP_TR_GRAP | To Ring · Grapple | No Mercy Arm Breaker [NM 0x41C9 (anim 3751)] · No Mercy Guillotine [NM 0x41C7 (anim 3749)] | NOMERCY_ANIM_41C9, NOMERCY_ANIM_41C7 |
| AP_TR_HEAVY | To Ring · Heavy Attack | No Mercy Middle Kick [NM 0x41DD (anim 3771)] | NOMERCY_ANIM_41DD |
| BS_CELEBRATE | Post-Match Celebration | Taunt 152 [NM 0x42D0 (anim 4014)] · No Mercy Taunt 001 6 [NM 0x43D6 (anim 4276)] | NOMERCY_ANIM_42D0, NOMERCY_ANIM_43D6 |
| BS_DODGE | Dodge / Slip | No Mercy Cartwheel [NM 0x3BD9 (anim 2231)] | NOMERCY_ANIM_3BD9 |
| BS_WALK | Walking Style | GENERIC 01 [NM 0x4468 (anim 4422)] | NOMERCY_ANIM_4468 |
| BS_WIN | Winning Pose | Taunt 161 [NM 0x42BF (anim 3997)] · No Mercy Taunt 019 [NM 0x443D (anim 4379)] | NOMERCY_ANIM_42BF, NOMERCY_ANIM_443D |
| CN_F_HEAVY | Heavy Attack | No Mercy Thump 2 [NM 0x3CB0 (anim 2446)] · No Mercy Multiple Clothesline [NM 0x3C80 (anim 2398)] | NOMERCY_ANIM_3CB0, NOMERCY_ANIM_3C80 |
| CN_F_HGRAP | Heavy Grapple | No Mercy Mudhole Stomping [NM 0x3CC6 (anim 2468)] · No Mercy Rack Em Up [NM 0x3D6A (anim 2632)] | NOMERCY_ANIM_3CC6, NOMERCY_ANIM_3D6A |
| CN_F_LIGHT | Light Attack | Multiple Chops [NM 0x3C8A (anim 2408)] · Flury [NM 0x3C6A (anim 2376)] | NOMERCY_ANIM_3C8A, NOMERCY_ANIM_3C6A |
| CN_F_MOUNT | Corner Mount Strikes | Multiple Chops [NM 0x3C8A (anim 2408)] | NOMERCY_ANIM_3C8A |
| CN_F_RUN_H | Heavy Running | No Mercy Body Attack [NM 0x3BA5 (anim 2179)] | NOMERCY_ANIM_3BA5 |
| CN_R_HEAVY | Heavy Attack | No Mercy Forearm Smash 3 [NM 0x3D5A (anim 2616)] | NOMERCY_ANIM_3D5A |
| CN_R_HGRAP | Heavy Grapple | No Mercy Forearm Smash 3 [NM 0x3D5A (anim 2616)] | NOMERCY_ANIM_3D5A |
| CT_COUNTER_GRAP | Grapple Counter | No Mercy Counter Back Flip [NM 0x39B3 (anim 1681)] · No Mercy Counter Grapple [NM 0x39AF (anim 1677)] · Special Back Grapple [NM 0x3C5C (anim 2362)] | NOMERCY_ANIM_39B3, NOMERCY_ANIM_39AF, NOMERCY_ANIM_3C5C |
| CT_COUNTER_REAR | Rear Counter | No Mercy Super Back Drop [NM 0x3D6C (anim 2634)] | NOMERCY_ANIM_3D6C |
| CT_COUNTER_STRK | Strike Counter | Strong Attack [B] [NM 0x3BF0 (anim 2254)] · No Mercy Front Special Grapple [NM 0x3C2A (anim 2312)] · No Mercy Boot to Face [NM 0x3BED (anim 2251)] | NOMERCY_ANIM_3BF0, NOMERCY_ANIM_3C2A, NOMERCY_ANIM_3BED |
| DF_BRK_GRAP | Grapple Breaker | No Mercy Counter Grapple [NM 0x39AF (anim 1677)] · No Mercy Counter Back Flip [NM 0x39B3 (anim 1681)] | NOMERCY_ANIM_39AF, NOMERCY_ANIM_39B3 |
| DF_BRK_H | Heavy Combo Breaker | No Mercy Front Special Grapple [NM 0x3C2A (anim 2312)] | NOMERCY_ANIM_3C2A |
| DF_BRK_L | Light Combo Breaker | Strong Attack [B] [NM 0x3BF0 (anim 2254)] | NOMERCY_ANIM_3BF0 |
| DF_PARRY | Parry | No Mercy Elbow Crush Counter [NM 0x3C36 (anim 2324)] · No Mercy Back Kick Sweep Counter [NM 0x3C3A (anim 2328)] | NOMERCY_ANIM_3C36, NOMERCY_ANIM_3C3A |
| DF_ROLL | Combat Roll | No Mercy Cartwheel [NM 0x3BD9 (anim 2231)] | NOMERCY_ANIM_3BD9 |
| DV_TH_SUICIDE | Suicide Dive | No Mercy Baseball Slide [NM 0x41A0 (anim 3710)] | NOMERCY_ANIM_41A0 |
| DV_TR_H | Heavy Dive | No Mercy Diving Moonsault [NM 0x40C3 (anim 3489)] | NOMERCY_ANIM_40C3 |
| DV_TR_H_SUP | Heavy Dive · vs Supine | No Mercy Diving Elbow 3 [NM 0x41B1 (anim 3727)] | NOMERCY_ANIM_41B1 |
| DV_TR_L | Light Dive | No Mercy Diving Elbow 3 [NM 0x41B1 (anim 3727)] | NOMERCY_ANIM_41B1 |
| DV_TR_OUT | Dive to Ringside | No Mercy Asai Moonsault [NM 0x41B2 (anim 3728)] | NOMERCY_ANIM_41B2 |
| FC_REV | Reversal | No Mercy Back Kick Sweep Counter [NM 0x3C3A (anim 2328)] · No Mercy Elbow Crush Counter [NM 0x3C36 (anim 2324)] · No Mercy Unnamed Move 0x3C5E [NM 0x3C5E (anim 2364)] | NOMERCY_ANIM_3C3A, NOMERCY_ANIM_3C36, NOMERCY_ANIM_3C5E |
| FIN_RING | In-Ring | Sit-Out Powerbomb 1 [2K26 #50488 (2k26_sit_out_powerbomb_1)] · Tiger Suplex '85 Pin [NM 0x397E (anim 1628)] | 2k26_sit_out_powerbomb_1, NOMERCY_ANIM_397E |
| FIN_TAG | Tag Team | No Mercy Doomsday Device [NM 0x422C (anim 3850)] · Dudley Death Drop(3D) [NM 0x3AA5 (anim 1923)] | NOMERCY_ANIM_422C, NOMERCY_ANIM_3AA5 |
| FIN_TOP | Top Rope | No Mercy Diving Moonsault [NM 0x40C3 (anim 3489)] | NOMERCY_ANIM_40C3 |
| GG_BENT_GRAP | Grapple | No Mercy Front Face Pancake [NM 0x3625 (anim 771)] · No Mercy Double Arm DDT [NM 0x34D7 (anim 437)] · No Mercy Falling Neck Breaker 2 [NM 0x363F (anim 797)] | NOMERCY_ANIM_3625, NOMERCY_ANIM_34D7, NOMERCY_ANIM_363F |
| GG_BENT_STRK | Strike | No Mercy Throat Thrust 01 [NM 0x3AB9 (anim 1943)] · Backhand Blow 02 [NM 0x3B16 (anim 2036)] | NOMERCY_ANIM_3AB9, NOMERCY_ANIM_3B16 |
| GG_CORN_GRAP | Grapple | No Mercy Mudhole Stomping [NM 0x3CC6 (anim 2468)] · No Mercy Rack Em Up [NM 0x3D6A (anim 2632)] | NOMERCY_ANIM_3CC6, NOMERCY_ANIM_3D6A |
| GG_CORN_STRK | Strike | Multiple Chops [NM 0x3C8A (anim 2408)] · No Mercy Thump 2 [NM 0x3CB0 (anim 2446)] | NOMERCY_ANIM_3C8A, NOMERCY_ANIM_3CB0 |
| GG_STUN_FIN | Finisher Window | Tiger Suplex '85 Pin [NM 0x397E (anim 1628)] | NOMERCY_ANIM_397E |
| GG_STUN_GRAP | Grapple | No Mercy Knee Smash [NM 0x366F (anim 845)] · No Mercy Guillotine Choke [NM 0x3659 (anim 823)] | NOMERCY_ANIM_366F, NOMERCY_ANIM_3659 |
| GG_STUN_STRK | Strike | Pimp Lariat [NM 0x3B5B (anim 2105)] · Spinning Wheel Kick 02 [NM 0x3B3C (anim 2074)] | NOMERCY_ANIM_3B5B, NOMERCY_ANIM_3B3C |
| GP_LO_ATK | Lower · Attack | No Mercy Stomp [NM 0x40AA (anim 3464)] | NOMERCY_ANIM_40AA |
| GP_LO_GRAP | Lower · Grapple | No Mercy Reverse Achilles Lock [NM 0x4038 (anim 3350)] | NOMERCY_ANIM_4038 |
| GP_SD_ATK | Side · Attack | Stomp 01 2 [NM 0x408A (anim 3432)] | NOMERCY_ANIM_408A |
| GP_UP_ATK | Upper · Attack | No Mercy Elbow Drop 06 [NM 0x4088 (anim 3430)] | NOMERCY_ANIM_4088 |
| GP_UP_GRAP | Upper · Grapple | No Mercy Rear Naked Choke /Delay [NM 0x3E7B (anim 2905)] | NOMERCY_ANIM_3E7B |
| GS_LO_ATK | Lower · Attack | No Mercy Stomp [NM 0x40AA (anim 3464)] | NOMERCY_ANIM_40AA |
| GS_LO_GRAP | Lower · Grapple | No Mercy Figure 4 Leg Lock [NM 0x3FFC (anim 3290)] | NOMERCY_ANIM_3FFC |
| GS_RUN | Running | No Mercy Elbow Drop 01 2 [NM 0x40A6 (anim 3460)] · No Mercy Stomp [NM 0x40AA (anim 3464)] · No Mercy Stomp 3 [NM 0x41E4 (anim 3778)] | NOMERCY_ANIM_40A6, NOMERCY_ANIM_40AA, NOMERCY_ANIM_41E4 |
| GS_SD_ATK | Side · Attack | Stomp 01 2 [NM 0x408A (anim 3432)] | NOMERCY_ANIM_408A |
| GS_UP_ATK | Upper · Attack | Stomp 01 2 [NM 0x408A (anim 3432)] · No Mercy Elbow Drop 06 [NM 0x4088 (anim 3430)] | NOMERCY_ANIM_408A, NOMERCY_ANIM_4088 |
| GS_UP_GRAP | Upper · Grapple | No Mercy Choke Hold [NM 0x3DF3 (anim 2769)] | NOMERCY_ANIM_3DF3 |
| GT_F_GRAP | Front · Grapple | No Mercy Camel Clutch 2 [NM 0x3F0F (anim 3053)] · No Mercy Sleeper Hold 3 [NM 0x3EB5 (anim 2963)] | NOMERCY_ANIM_3F0F, NOMERCY_ANIM_3EB5 |
| GT_F_HEAVY | Front · Heavy Attack | No Mercy Jumping Punch [NM 0x3F4A (anim 3112)] · No Mercy Double Axe Handle 2 [NM 0x3F56 (anim 3124)] | NOMERCY_ANIM_3F4A, NOMERCY_ANIM_3F56 |
| IW_ACTION | Rebound Action | Powerslam 01 [NM 0x3A2D (anim 1803)] · Rock Spinebuster [NM 0x3A7F (anim 1885)] | NOMERCY_ANIM_3A2D, NOMERCY_ANIM_3A7F |
| IW_R_DUCK | Rebound · Duck / Leapfrog | No Mercy Cartwheel [NM 0x3BD9 (anim 2231)] | NOMERCY_ANIM_3BD9 |
| IW_R_GRAP | Rebound · Grapple | Back Toss 01 [NM 0x3A19 (anim 1783)] · No Mercy Double Handed Choke Lift [NM 0x3A12 (anim 1776)] · No Mercy Samoan Drop 02 [NM 0x3A52 (anim 1840)] · Powerslam 01 [NM 0x3A2D (anim 1803)] | NOMERCY_ANIM_3A19, NOMERCY_ANIM_3A12, NOMERCY_ANIM_3A52, NOMERCY_ANIM_3A2D |
| IW_R_HEAVY | Rebound · Heavy Attack | No Mercy Clothesline L 02 [NM 0x3B75 (anim 2131)] | NOMERCY_ANIM_3B75 |
| IW_R_LIGHT | Rebound · Light Attack | Front Round Dropkick [NM 0x3BD2 (anim 2224)] | NOMERCY_ANIM_3BD2 |
| MT_DOUBLE | Double Team | Dudley Death Drop(3D) [NM 0x3AA5 (anim 1923)] · No Mercy Double Face Crusher [NM 0x4207 (anim 3813)] · No Mercy Double Piledriver [NM 0x420D (anim 3819)] · No Mercy Doomsday Device [NM 0x422C (anim 3850)] | NOMERCY_ANIM_3AA5, NOMERCY_ANIM_4207, NOMERCY_ANIM_420D, NOMERCY_ANIM_422C |
| MT_TAG_ATK | Normal Tag Attacks | Dudley Death Drop(3D) [NM 0x3AA5 (anim 1923)] · No Mercy Double Face Crusher [NM 0x4207 (anim 3813)] · No Mercy Double Piledriver [NM 0x420D (anim 3819)] | NOMERCY_ANIM_3AA5, NOMERCY_ANIM_4207, NOMERCY_ANIM_420D |
| MT_TAG_FIN | Normal Tag Finishers | No Mercy Doomsday Device [NM 0x422C (anim 3850)] | NOMERCY_ANIM_422C |
| OA_COMEBACK | Comeback | No Mercy Jumping Side Hook Kick [NM 0x3D76 (anim 2644)] | NOMERCY_ANIM_3D76 |
| PM_STAREDOWN | Staredown | No Mercy Taunt 008 [NM 0x42F4 (anim 4050)] · No Mercy Taunt 019 [NM 0x443D (anim 4379)] | NOMERCY_ANIM_42F4, NOMERCY_ANIM_443D |
| PM_WARMUP | Warmup | No Mercy Taunt 001 3 [NM 0x42FF (anim 4061)] · Taunt 091 [NM 0x42CF (anim 4013)] · Taunt 152 [NM 0x42D0 (anim 4014)] | NOMERCY_ANIM_42FF, NOMERCY_ANIM_42CF, NOMERCY_ANIM_42D0 |
| PN_RR_SCHOOLBOY | Schoolboy Roll-Up | School Boy 1 [2K26 #50480 (2k26_school_boy_1)] · School Boy 3 [2K26 #50994 (2k26_school_boy_3)] | 2k26_school_boy_1, 2k26_school_boy_3 |
| PN_RU_SMALLPKG | Small Package | 2K26 Small Package Hold [2K26 #50369 (2k26_2k26_small_package_hold)] | 2k26_2k26_small_package_hold |
| RB_ELIM_GRAP | Rope Elimination Grapple | Back Toss 01 [NM 0x3A19 (anim 1783)] | NOMERCY_ANIM_3A19 |
| RB_ELIM_STRK | Elimination Strike | No Mercy Clothesline L 02 [NM 0x3B75 (anim 2131)] | NOMERCY_ANIM_3B75 |
| RS_F_HEAVY | Front · Heavy Attack | Pimp Lariat [NM 0x3B5B (anim 2105)] · Backhand Blow 02 [NM 0x3B16 (anim 2036)] | NOMERCY_ANIM_3B5B, NOMERCY_ANIM_3B16 |
| RS_F_LIGHT | Front · Light Attack | Chop 03 [NM 0x332A (anim 8)] · No Mercy Elbow Strike [NM 0x3325 (anim 3)] | NOMERCY_ANIM_332A, NOMERCY_ANIM_3325 |
| RS_F_SUB | Floor Submission | No Mercy Guillotine Choke [NM 0x3659 (anim 823)] · No Mercy Choke Hold [NM 0x3DF3 (anim 2769)] | NOMERCY_ANIM_3659, NOMERCY_ANIM_3DF3 |
| RS_F_TIEUP | Front Tie-Up | No Mercy Scoop Slam [NM 0x339F (anim 125)] · No Mercy Hip Toss [NM 0x342F (anim 269)] · No Mercy Drop Suplex 02 [NM 0x33CD (anim 171)] · No Mercy Stall Suplex [NM 0x33CF (anim 173)] | NOMERCY_ANIM_339F, NOMERCY_ANIM_342F, NOMERCY_ANIM_33CD, NOMERCY_ANIM_33CF |
| RS_G_GRAP | vs Grounded · Grapple | No Mercy Figure 4 Leg Lock [NM 0x3FFC (anim 3290)] · No Mercy Choke Hold [NM 0x3DF3 (anim 2769)] | NOMERCY_ANIM_3FFC, NOMERCY_ANIM_3DF3 |
| RS_G_STRK | vs Grounded · Strike | Stomp 01 2 [NM 0x408A (anim 3432)] · No Mercy Elbow Drop 06 [NM 0x4088 (anim 3430)] | NOMERCY_ANIM_408A, NOMERCY_ANIM_4088 |
| RS_R_TIEUP | Rear Tie-Up | No Mercy Atomic Drop [NM 0x382E (anim 1292)] · No Mercy Back Drop [NM 0x3826 (anim 1284)] · No Mercy Sideslam [NM 0x3862 (anim 1344)] · No Mercy Back Rake [NM 0x386E (anim 1356)] | NOMERCY_ANIM_382E, NOMERCY_ANIM_3826, NOMERCY_ANIM_3862, NOMERCY_ANIM_386E |
| SIG_CORNER | Corner | No Mercy Mudhole Stomping [NM 0x3CC6 (anim 2468)] · No Mercy Rack Em Up [NM 0x3D6A (anim 2632)] | NOMERCY_ANIM_3CC6, NOMERCY_ANIM_3D6A |
| SIG_RING | In-Ring | No Mercy Michinoku Driver [NM 0x3589 (anim 615)] · No Mercy Double Arm DDT [NM 0x34D7 (anim 437)] · No Mercy Knee Smash [NM 0x366F (anim 845)] · No Mercy Front Face Pancake [NM 0x3625 (anim 771)] · Rock Spinebuster [NM 0x3A7F (anim 1885)] | NOMERCY_ANIM_3589, NOMERCY_ANIM_34D7, NOMERCY_ANIM_366F, NOMERCY_ANIM_3625, NOMERCY_ANIM_3A7F |
| SIG_SIDE | Ringside | No Mercy Asai Moonsault [NM 0x41B2 (anim 3728)] · No Mercy Baseball Slide [NM 0x41A0 (anim 3710)] | NOMERCY_ANIM_41B2, NOMERCY_ANIM_41A0 |
| SIG_TOP | Top Rope | No Mercy Diving Moonsault [NM 0x40C3 (anim 3489)] · No Mercy Diving Elbow 3 [NM 0x41B1 (anim 3727)] | NOMERCY_ANIM_40C3, NOMERCY_ANIM_41B1 |
| ST_F_HEAVY | Heavy Attack | Backhand Blow 02 [NM 0x3B16 (anim 2036)] · No Mercy Jumping Front Dropkick [NM 0x3AD3 (anim 1969)] · No Mercy Throat Thrust 01 [NM 0x3AB9 (anim 1943)] · Pimp Lariat [NM 0x3B5B (anim 2105)] · Spinning Wheel Kick 02 [NM 0x3B3C (anim 2074)] | NOMERCY_ANIM_3B16, NOMERCY_ANIM_3AD3, NOMERCY_ANIM_3AB9, NOMERCY_ANIM_3B5B, NOMERCY_ANIM_3B3C |
| ST_F_HGRAP | Heavy Grapple | No Mercy Double Arm DDT [NM 0x34D7 (anim 437)] · No Mercy Falling Neck Breaker 2 [NM 0x363F (anim 797)] · No Mercy Front Face Pancake [NM 0x3625 (anim 771)] · No Mercy Guillotine Choke [NM 0x3659 (anim 823)] · No Mercy Knee Smash [NM 0x366F (anim 845)] · No Mercy Michinoku Driver [NM 0x3589 (anim 615)] | NOMERCY_ANIM_34D7, NOMERCY_ANIM_363F, NOMERCY_ANIM_3625, NOMERCY_ANIM_3659, NOMERCY_ANIM_366F, NOMERCY_ANIM_3589 |
| ST_F_LGRAP | Light Grapple | Head Butt 02 [NM 0x338D (anim 107)] · No Mercy Club to Neck [NM 0x3385 (anim 99)] · No Mercy Overhand Punch [NM 0x3377 (anim 85)] · No Mercy Scoop Slam [NM 0x339F (anim 125)] · No Mercy Drop Suplex 02 [NM 0x33CD (anim 171)] · No Mercy Gordbuster 02 [NM 0x3409 (anim 231)] · No Mercy Hip Toss [NM 0x342F (anim 269)] · No Mercy Piledriver 01 [NM 0x33E1 (anim 191)] · No Mercy Piledriver 03 [NM 0x33DF (anim 189)] · No Mercy Rib Breaker [NM 0x33FB (anim 217)] · No Mercy Stall Suplex [NM 0x33CF (anim 173)] | NOMERCY_ANIM_338D, NOMERCY_ANIM_3385, NOMERCY_ANIM_3377, NOMERCY_ANIM_339F, NOMERCY_ANIM_33CD, NOMERCY_ANIM_3409, NOMERCY_ANIM_342F, NOMERCY_ANIM_33E1, NOMERCY_ANIM_33DF, NOMERCY_ANIM_33FB, NOMERCY_ANIM_33CF |
| ST_F_LIGHT | Light Attack | Chop 03 [NM 0x332A (anim 8)] · No Mercy Elbow Strike [NM 0x3325 (anim 3)] · No Mercy Front Kick 01 [NM 0x333C (anim 26)] · No Mercy Front Kick 05 [NM 0x3340 (anim 30)] · No Mercy Stomp 2 [NM 0x41E2 (anim 3776)] | NOMERCY_ANIM_332A, NOMERCY_ANIM_3325, NOMERCY_ANIM_333C, NOMERCY_ANIM_3340, NOMERCY_ANIM_41E2 |
| ST_F_RUN_G | Running · Grapple | No Mercy Swinging Neck Breaker [NM 0x4154 (anim 3634)] | NOMERCY_ANIM_4154 |
| ST_F_RUN_H | Running · Heavy | No Mercy Clothesline L 02 [NM 0x3B75 (anim 2131)] | NOMERCY_ANIM_3B75 |
| ST_F_RUN_L | Running · Light | Front Round Dropkick [NM 0x3BD2 (anim 2224)] · No Mercy Running Headbutt [NM 0x3BCE (anim 2220)] | NOMERCY_ANIM_3BD2, NOMERCY_ANIM_3BCE |
| ST_R_HGRAP | Heavy Grapple | Tiger Suplex '85 Pin [NM 0x397E (anim 1628)] | NOMERCY_ANIM_397E |
| ST_R_LGRAP | Light Grapple | No Mercy Atomic Drop [NM 0x382E (anim 1292)] · No Mercy Back Drop [NM 0x3826 (anim 1284)] · No Mercy Back Rake [NM 0x386E (anim 1356)] · No Mercy Sideslam [NM 0x3862 (anim 1344)] | NOMERCY_ANIM_382E, NOMERCY_ANIM_3826, NOMERCY_ANIM_386E, NOMERCY_ANIM_3862 |
| ST_R_RUN_G | Running · Grapple | No Mercy Bulldog 2 [NM 0x4172 (anim 3664)] | NOMERCY_ANIM_4172 |
| ST_R_WAIST | Rear Waistlock | No Mercy Atomic Drop [NM 0x382E (anim 1292)] · No Mercy Back Drop [NM 0x3826 (anim 1284)] · No Mercy Sideslam [NM 0x3862 (anim 1344)] | NOMERCY_ANIM_382E, NOMERCY_ANIM_3826, NOMERCY_ANIM_3862 |
| SUB_LOWER | Lower Body Ground | No Mercy Figure 4 Leg Lock [NM 0x3FFC (anim 3290)] | NOMERCY_ANIM_3FFC |
| SUB_PRONE | Prone Ground | No Mercy Rear Naked Choke /Delay [NM 0x3E7B (anim 2905)] | NOMERCY_ANIM_3E7B |
| SUB_REST | Rest Hold | No Mercy Choke Hold [NM 0x3DF3 (anim 2769)] · No Mercy Camel Clutch 2 [NM 0x3F0F (anim 3053)] | NOMERCY_ANIM_3DF3, NOMERCY_ANIM_3F0F |
| SUB_STAND | Standing Submission | No Mercy Guillotine Choke [NM 0x3659 (anim 823)] | NOMERCY_ANIM_3659 |
| SUB_T_ARM | Arm Submission | No Mercy Arm Breaker [NM 0x41C9 (anim 3751)] | NOMERCY_ANIM_41C9 |
| SUB_T_BACK | Back Submission | No Mercy Camel Clutch 2 [NM 0x3F0F (anim 3053)] | NOMERCY_ANIM_3F0F |
| SUB_T_LEG | Leg Submission | No Mercy Figure 4 Leg Lock [NM 0x3FFC (anim 3290)] · No Mercy Reverse Achilles Lock [NM 0x4038 (anim 3350)] | NOMERCY_ANIM_3FFC, NOMERCY_ANIM_4038 |
| SUB_T_NECK | Neck Submission | No Mercy Guillotine Choke [NM 0x3659 (anim 823)] · No Mercy Sleeper Hold 3 [NM 0x3EB5 (anim 2963)] | NOMERCY_ANIM_3659, NOMERCY_ANIM_3EB5 |
| SUB_UPPER | Upper Body Ground | No Mercy Choke Hold [NM 0x3DF3 (anim 2769)] | NOMERCY_ANIM_3DF3 |
| TC_CORNER | Corner | Taunt 091 [NM 0x42CF (anim 4013)] · Taunt 152 [NM 0x42D0 (anim 4014)] | NOMERCY_ANIM_42CF, NOMERCY_ANIM_42D0 |
| TC_STAND | Standing | No Mercy Taunt 001 3 [NM 0x42FF (anim 4061)] · No Mercy Taunt 001 4 [NM 0x4301 (anim 4063)] · No Mercy Taunt 001 6 [NM 0x43D6 (anim 4276)] · No Mercy Taunt 008 [NM 0x42F4 (anim 4050)] | NOMERCY_ANIM_42FF, NOMERCY_ANIM_4301, NOMERCY_ANIM_43D6, NOMERCY_ANIM_42F4 |
| TG_DOUBLE | Standing Double Team | Dudley Death Drop(3D) [NM 0x3AA5 (anim 1923)] · No Mercy Double Face Crusher [NM 0x4207 (anim 3813)] · No Mercy Double Piledriver [NM 0x420D (anim 3819)] · No Mercy Doomsday Device [NM 0x422C (anim 3850)] | NOMERCY_ANIM_3AA5, NOMERCY_ANIM_4207, NOMERCY_ANIM_420D, NOMERCY_ANIM_422C |
| TG_FIN_STAND | Standing Tag Finisher | No Mercy Doomsday Device [NM 0x422C (anim 3850)] · Dudley Death Drop(3D) [NM 0x3AA5 (anim 1923)] | NOMERCY_ANIM_422C, NOMERCY_ANIM_3AA5 |
| TG_SAVE | Break Up the Count | No Mercy Pinning Reversal [NM 0x4218 (anim 3830)] | NOMERCY_ANIM_4218 |
| TO_STAND | To Standing | No Mercy Taunt 019 [NM 0x443D (anim 4379)] · Taunt 161 [NM 0x42BF (anim 3997)] | NOMERCY_ANIM_443D, NOMERCY_ANIM_42BF |
| TS_FIN | Finisher Taunt | Taunt 091 [NM 0x42CF (anim 4013)] | NOMERCY_ANIM_42CF |
| TS_MOCK | Mock the Opponent | No Mercy Taunt 001 6 [NM 0x43D6 (anim 4276)] | NOMERCY_ANIM_43D6 |
| TS_SIG | Signature Taunt | No Mercy Taunt 001 3 [NM 0x42FF (anim 4061)] | NOMERCY_ANIM_42FF |
| TW_RING | In Ring | No Mercy Taunt 008 [NM 0x42F4 (anim 4050)] | NOMERCY_ANIM_42F4 |

## Unfilled curated slots (44 of 109)


- **apron_grapple_in** — No from-ring grapple vs an apron opponent in either AKI set (his apron grapples are all from the apron).
- **apron_strike_in** — No from-ring strike vs an apron opponent in either AKI set (his apron strikes are all from the apron).
- **apron_suplex_out** — No apron-to-floor suplex in either AKI set.
- **carry_cradle** — AKI has no carry-position system; no cradle carry in either AKI set.
- **carry_firemans** — AKI has no carry-position system; no fireman's carry in either AKI set.
- **carry_powerbomb** — AKI has no carry-position system; no powerbomb carry in either AKI set.
- **carry_shoulder** — AKI has no carry-position system; no shoulder carry in either AKI set.
- **carry_slam** — AKI has no carry-position system; no carry slam in either AKI set.
- **carry_throw** — AKI has no carry-position system; no carry throw in either AKI set.
- **corner_avalanche_front** — No avalanche (top-rope throw) in either AKI set.
- **corner_avalanche_rear** — No avalanche (top-rope throw) in either AKI set.
- **corner_choke** — No dirty corner choke in either AKI set.
- **corner_tree_of_woe** — No tree-of-woe move in either AKI set.
- **dive_barricade** — No barricade dive in either AKI set.
- **dive_middle_rope** — No middle-rope dive in either AKI set.
- **fin_4** — No fourth finisher-grade move in his set; not padding with non-finishers.
- **fin_5** — No fifth finisher-grade move in his set; not padding with non-finishers.
- **foot_catch** — No foot-catch move in Albert's No Mercy set (his kick counters are reversals, not catches).
- **ground_down_deadlift** — No deadlift move in either AKI set.
- **ground_down_grapple_heavy** — No heavy face-down ground grapple in his set (face-down ground game is Rear Naked Choke + Reverse Achilles Lock + strikes).
- **ground_up_deadlift** — No deadlift move in either AKI set.
- **ground_up_grapple_heavy** — No heavy face-up ground grapple in his set (face-up ground game is Choke Hold + Figure 4 + strikes).
- **hold_stand_sub_2** — Only one standing submission (Guillotine Choke) in his set.
- **hold_working_2** — Only one working hold assigned (Choke Hold); not duplicating further.
- **match_cage** — No cage-match move in either AKI set.
- **match_ladder** — No ladder-match move in either AKI set.
- **match_rumble** — No rumble-specific move in either AKI set (eliminations use his throw/clothesline in the 439 view).
- **match_table** — No table-match move in either AKI set.
- **match_weapons** — No weapon move in either AKI set.
- **other_dirty_2** — Only one dirty move in his set (Back Rake); no second dirty move (WM2000 Low Blow / Eye Rake are clip-gap, unusable).
- **other_show_2** — Only one showmanship move assigned (Pimp Lariat); no second showy move in his set.
- **pre_attack** — No distinct pre-match attack in either AKI set.
- **rear_strike** — No rear strike in Albert's No Mercy set (his rear game is all grapples); no principled 2K26 pick.
- **rope_lean_grapple** — No rope-lean grapple in either AKI set.
- **rope_lean_strike** — No rope-lean strike in either AKI set (his rope game is rebound/whip, not leaning).
- **rope_slingshot** — No slingshot move in either AKI set.
- **spring_corner** — No springboard moves in either AKI set (Albert does not springboard).
- **spring_outside** — No springboard moves in either AKI set (Albert does not springboard).
- **spring_running** — No springboard moves in either AKI set (Albert does not springboard).
- **spring_standing** — No springboard moves in either AKI set (Albert does not springboard).
- **super_finisher** — No super-finisher (3-stock, setup-specific) move in his set.
- **whip_corner** — The whip throw itself is a system action, not a moveset move in AKI; engine default whip applies.
- **whip_normal** — The whip throw itself is a system action, not a moveset move in AKI; engine default whip applies.
- **whip_strong** — The whip throw itself is a system action, not a moveset move in AKI; engine default whip applies.

## Unfilled fill slots (330 of 439)


Grouped by category. The 18 `AI_*` slots are tendency sliders, not moves — no roster entry fills them. The 7 `CAF_*` slots are Create-A-Finisher parts, not source moves.

### AI (18)

- **AI_AERIAL** (Aerial Risk Bias) — AI tendency slider, not a move — no roster entry fills these.
- **AI_DIRTY** (Illegal Move Tendency) — AI tendency slider, not a move — no roster entry fills these.
- **AI_OB_ESCAPE** (Cage Escape Priority) — AI tendency slider, not a move — no roster entry fills these.
- **AI_OB_LADDER** (Ladder Climb Priority) — AI tendency slider, not a move — no roster entry fills these.
- **AI_OB_TABLE** (Table Setup Rate) — AI tendency slider, not a move — no roster entry fills these.
- **AI_OB_WEAPON** (Weapon Retrieval Rate) — AI tendency slider, not a move — no roster entry fills these.
- **AI_PIN_FREQ** (Pin Attempt Frequency) — AI tendency slider, not a move — no roster entry fills these.
- **AI_REVERSAL** (Reversal Aggression) — AI tendency slider, not a move — no roster entry fills these.
- **AI_RUN** (Running Attack Bias) — AI tendency slider, not a move — no roster entry fills these.
- **AI_SEQ** (Scripted Sequences) — AI tendency slider, not a move — no roster entry fills these.
- **AI_SEQ_LEN** (Moves per Sequence) — AI tendency slider, not a move — no roster entry fills these.
- **AI_STRIKE_GRAP** (Strike vs Grapple Ratio) — AI tendency slider, not a move — no roster entry fills these.
- **AI_SUB_FREQ** (Submission Frequency) — AI tendency slider, not a move — no roster entry fills these.
- **AI_TAUNT** (Taunt Frequency) — AI tendency slider, not a move — no roster entry fills these.
- **AI_TG_HURT** (Target the Hurt Limb) — AI tendency slider, not a move — no roster entry fills these.
- **AI_TG_MANAGER** (Manager Distraction Bias) — AI tendency slider, not a move — no roster entry fills these.
- **AI_TG_MULTI** (Multi-Man Threat Weighting) — AI tendency slider, not a move — no roster entry fills these.
- **AI_TG_PARTNER** (Legal Partner Focus) — AI tendency slider, not a move — no roster entry fills these.

### APRON (6)

- **AP_FR_GRAP** (Front · Grapple) — No from-ring grapple vs an apron opponent (his apron grapples are all from the apron).
- **AP_FR_HEAVY** (Front · Heavy Attack) — No from-ring attack vs an apron opponent (his apron moves are all from the apron).
- **AP_FR_HGRAP** (Front · Heavy Grapple) — No from-ring grapple vs an apron opponent (his apron grapples are all from the apron).
- **AP_FR_REAR** (Rear · Grapple) — No from-ring rear grapple vs an apron opponent in his set.
- **AP_UNDER_GET** (Grab from Under the Ring) — No under-ring move in his set.
- **AP_UNDER_PULL** (Pull Them Under) — No under-ring move in his set.

### BASES (33)

- **BS_APRON_UP** (Climb to Apron) — Climb-to-apron is system animation, not in his moveset file — engine default.
- **BS_BACK** (Backpedal) — No backpedal anim in his moveset file — system locomotion, engine default.
- **BS_BLOCK** (Block Pose) — No block pose in his set.
- **BS_CLIMB** (Climb Top Rope) — Top-rope climb is system animation, not in his moveset file — engine default.
- **BS_CRAWL** (Crawl) — No crawl anim in his moveset file — system locomotion, engine default.
- **BS_GU_BASE** (Standard Get-Up) — No get-up anim in his moveset file — engine default get-ups apply.
- **BS_GU_CORNER** (Corner Crawl-Up) — No corner crawl-up in his moveset file — engine default get-ups apply.
- **BS_GU_HAND** (Handspring Up) — No handspring get-up in his moveset file — engine default get-ups apply.
- **BS_GU_INSTANT** (Instant Recovery) — No instant-recovery anim in his moveset file — engine default get-ups apply.
- **BS_GU_KIP** (Kip-Up / Nip-Up) — No kip-up anim in his moveset file — engine default get-ups apply.
- **BS_GU_KNEE** (To One Knee) — No to-one-knee get-up in his moveset file — engine default get-ups apply.
- **BS_GU_ROLL** (Roll Away & Up) — No roll-away get-up in his moveset file — engine default get-ups apply.
- **BS_GU_ROPE** (Rope-Assisted) — No rope-assisted get-up in his moveset file — engine default get-ups apply.
- **BS_GU_SLOW** (Groggy Get-Up) — No groggy get-up in his moveset file — engine default get-ups apply.
- **BS_GU_ZOMBIE** (Sit-Up (Zombie)) — No sit-up (zombie) get-up in his moveset file — engine default get-ups apply.
- **BS_HURT_WALK** (Injured Walk) — No injured-walk anim in his moveset file — system locomotion, engine default.
- **BS_IDLE_G** (Idle · Groggy) — No groggy-idle anim in his set.
- **BS_IDLE_H** (Idle · Hurt) — No hurt-idle anim in his set.
- **BS_IDLE_T** (Idle · Taunting) — No taunting-idle anim in his set.
- **BS_IDLE_W** (Idle · Winded) — No winded-idle anim in his set.
- **BS_LOSE** (Losing Pose) — No losing pose in his set.
- **BS_RING_IN** (Enter Ring) — Ring entry is system animation, not in his moveset file — engine default.
- **BS_RING_OUT** (Exit Ring) — Ring exit is system animation, not in his moveset file — engine default.
- **BS_ROLL_IN** (Roll In) — Roll-in is system animation, not in his moveset file — engine default.
- **BS_RUN** (Running Style) — No running-style anim in his moveset file — system locomotion, engine default.
- **BS_SELL_H** (Heavy Hit Reaction) — No heavy sell/reaction anim in his moveset file — engine default reactions apply.
- **BS_SELL_KO** (Knockdown) — No knockdown anim in his moveset file — engine default reactions apply.
- **BS_SELL_L** (Light Hit Reaction) — No light sell/reaction anim in his moveset file — engine default reactions apply.
- **BS_SELL_STUN** (Stagger / Stun) — No stagger/stun anim in his moveset file — engine default reactions apply.
- **BS_SLIDE_OUT** (Slide Out) — Slide-out is system animation, not in his moveset file — engine default.
- **BS_SPRINT** (Sprint Style) — No sprint-style anim in his moveset file — system locomotion, engine default.
- **BS_STANCE** (Fighting Stance) — AMBIGUOUS — 8 Waiting Stance anims in his set, none identified as the fighting stance vs the taunts; needs the stance slot resolved from moveset file 0x246. Engine default stance applies meanwhile.
- **BS_STRAFE** (Strafe / Circle) — No strafe/circle anim in his moveset file — system locomotion, engine default.

### CORNER (15)

- **CN_EX_EXPOSE** (Expose the Buckle) — No exposed-buckle move in his set.
- **CN_EX_RAM** (Ram into Steel) — No exposed-buckle ram in his set.
- **CN_F_RUN_G** (Grab Running) — No running corner grapple in his set.
- **CN_F_RUN_L** (Light Running) — No light running corner attack (his running corner attack is the heavy Body Attack).
- **CN_R_LIGHT** (Light Attack) — No light rear-corner attack in his set (his only rear-corner move is the heavy Forearm Smash 3).
- **CN_R_RUN** (Running Attack) — No running rear-corner attack in his set.
- **CN_S_GRAP** (Grapple) — No seated-corner grapple in his set.
- **CN_S_HEAVY** (Heavy Attack) — No seated-corner attack in his set.
- **CN_S_RUN** (Running Attack) — No seated-corner running attack in his set.
- **CN_TF_GRAP** (Grapple) — No top-rope-stunned (avalanche) move in either AKI set.
- **CN_TF_HEAVY** (Heavy Attack) — No top-rope-stunned (avalanche) move in either AKI set.
- **CN_TR_GRAP** (Grapple) — No top-rope-stunned (avalanche) move in either AKI set.
- **CN_TR_HEAVY** (Heavy Attack) — No top-rope-stunned (avalanche) move in either AKI set.
- **CN_TW_HEAVY** (Heavy Attack) — No tree-of-woe move in either AKI set.
- **CN_TW_RUN** (Running Attack) — No tree-of-woe move in either AKI set.

### DEFENCE (9)

- **DF_BACKSTEP** (Back Step) — No back-step evasion in his set (his evasion is the Cartwheel, in DF_ROLL).
- **DF_BLK_HIGH** (High Block) — No high-block pose in his set.
- **DF_BLK_LOW** (Low Block) — No low-block pose in his set.
- **DF_BRK_SUB** (Submission Breaker) — No submission breaker in his set.
- **DF_CATCH** (Catch & Hold) — No catch-and-hold in his set.
- **DF_DROPDOWN** (Drop Down) — No drop-down evasion in his set (his evasion is the Cartwheel, in DF_ROLL).
- **DF_DUCK** (Duck) — No duck evasion in his set (his evasion is the Cartwheel, in DF_ROLL).
- **DF_LEAPFROG** (Leapfrog) — No leapfrog evasion in his set (his evasion is the Cartwheel, in DF_ROLL).
- **DF_SIDESTEP** (Sidestep / Matrix) — No sidestep evasion in his set (his evasion is the Cartwheel, in DF_ROLL).

### DIVING (13)

- **DV_BR_ST** (vs Standing) — No barricade dive in either AKI set.
- **DV_BR_SUP** (vs Supine) — No barricade dive in either AKI set.
- **DV_EB_ST** (vs Standing) — No equipment-box dive in either AKI set.
- **DV_EB_SUP** (vs Supine) — No equipment-box dive in either AKI set.
- **DV_LG_ST** (vs Standing) — No ledge dive in either AKI set.
- **DV_LG_SUP** (vs Supine) — No ledge dive in either AKI set.
- **DV_MR_H** (Heavy Dive) — No middle-rope dive in either AKI set.
- **DV_MR_H_SUP** (Heavy Dive · vs Supine) — No middle-rope dive in either AKI set.
- **DV_MR_L** (Light Dive) — No middle-rope dive in either AKI set.
- **DV_MR_L_SUP** (Light Dive · vs Supine) — No middle-rope dive in either AKI set.
- **DV_TH_TOPCON** (Tope Con Hilo) — No tope con hilo in his set.
- **DV_TH_TOPE** (Tope) — No tope (through-ropes dive) in his set — his through-ropes dive is the Baseball Slide (DV_TH_SUICIDE).
- **DV_TR_L_SUP** (Light Dive · vs Supine) — No light top-rope dive vs a supine opponent in his set.

### ELEVATED (15)

- **EL_CG_CLIMB** (Climbing Strike) — No cage / cell-roof / ladder-top / ledge move in either AKI set.
- **EL_CG_DROP** (Throw Off the Wall) — No cage / cell-roof / ladder-top / ledge move in either AKI set.
- **EL_CG_SCRAPE** (Mesh Scrape) — No cage / cell-roof / ladder-top / ledge move in either AKI set.
- **EL_CG_SLAM** (Slam into the Mesh) — No cage / cell-roof / ladder-top / ledge move in either AKI set.
- **EL_LD_DIVE** (Dive Off the Ladder) — No cage / cell-roof / ladder-top / ledge move in either AKI set.
- **EL_LD_FIGHT** (Ladder-Top Fighting) — No cage / cell-roof / ladder-top / ledge move in either AKI set.
- **EL_LD_THROW** (Throw Off the Ladder) — No cage / cell-roof / ladder-top / ledge move in either AKI set.
- **EL_LG_BAL** (Balancing Strike) — No cage / cell-roof / ladder-top / ledge move in either AKI set.
- **EL_LG_GRAP** (Ledge Grapple) — No cage / cell-roof / ladder-top / ledge move in either AKI set.
- **EL_LG_HANG** (Ledge-Hang Defence) — No cage / cell-roof / ladder-top / ledge move in either AKI set.
- **EL_LG_THROW** (Throw to the Floor) — No cage / cell-roof / ladder-top / ledge move in either AKI set.
- **EL_RF_GRAP** (Roof Grapple) — No cage / cell-roof / ladder-top / ledge move in either AKI set.
- **EL_RF_SLAM** (Roof Slam) — No cage / cell-roof / ladder-top / ledge move in either AKI set.
- **EL_RF_STRK** (Roof Strike) — No cage / cell-roof / ladder-top / ledge move in either AKI set.
- **EL_RF_THRU** (Through the Roof) — No cage / cell-roof / ladder-top / ledge move in either AKI set.

### FINISHER (16)

- **CAF_APPROACH** (Approach) — Create-A-Finisher part, not a source move — no CAF data for Albert.
- **CAF_GRAB** (Grab / Setup) — Create-A-Finisher part, not a source move — no CAF data for Albert.
- **CAF_IMPACT** (Impact) — Create-A-Finisher part, not a source move — no CAF data for Albert.
- **CAF_LANDING** (Landing) — Create-A-Finisher part, not a source move — no CAF data for Albert.
- **CAF_PIN** (Pin Combination) — Create-A-Finisher part, not a source move — no CAF data for Albert.
- **CAF_SLOTS** (Saved Finishers) — Create-A-Finisher part, not a source move — no CAF data for Albert.
- **CAF_TRANS** (Transitions) — Create-A-Finisher part, not a source move — no CAF data for Albert.
- **FIN_1V2** (1v2 Finisher) — No 1v2 finisher in his set.
- **FIN_CATCH** (Catching Finisher) — No catching finisher in his set.
- **FIN_CELL** (Break Cell Wall) — No cell-wall finisher in his set.
- **FIN_LADDER** (Ladder) — No ladder finisher in his set.
- **FIN_LEDGE** (Ledge Finisher) — No ledge finisher in his set.
- **FIN_RUMBLE** (Rumble) — No rumble finisher in his set.
- **FIN_SIDE** (Ringside) — No ringside finisher in his set.
- **FIN_SUB** (Submission Finisher) — No submission finisher (his holds are not finisher-grade).
- **FIN_TABLE** (Table) — No table finisher in his set.

### GROGGY (5)

- **GG_BENT_CARRY** (Lift to Carry) — No bent-over lift-to-carry (no carry system in AKI).
- **GG_CORN_SET** (Setup / Perch) — No corner-setup/perch move in his set.
- **GG_ROPE_GRAP** (Grapple) — No rope-groggy move in his set.
- **GG_ROPE_HOT** (Hotshot) — No rope-groggy move in his set.
- **GG_ROPE_STRK** (Strike) — No rope-groggy move in his set.

### GROUND (21)

- **GC_VS_GROUND** (Corner vs Grounded Opponent) — No corner-vs-grounded attack in his set.
- **GK_F_HEAVY** (Front · Heavy Attack) — No vs-kneeling-opponent moves in AKI (no kneeling situation in his set).
- **GK_F_HGRAP** (Front · Heavy Grapple) — No vs-kneeling-opponent moves in AKI (no kneeling situation in his set).
- **GK_F_LGRAP** (Front · Light Grapple) — No vs-kneeling-opponent moves in AKI (no kneeling situation in his set).
- **GK_F_LIGHT** (Front · Light Attack) — No vs-kneeling-opponent moves in AKI (no kneeling situation in his set).
- **GK_F_RUN** (Front · Running Attack) — No vs-kneeling-opponent moves in AKI (no kneeling situation in his set).
- **GK_R_HGRAP** (Rear · Heavy Grapple) — No vs-kneeling-opponent moves in AKI (no kneeling situation in his set).
- **GK_R_LGRAP** (Rear · Light Grapple) — No vs-kneeling-opponent moves in AKI (no kneeling situation in his set).
- **GP_LO_LIMB** (Lower · Limb) — No limb-targeting ground attack in his set.
- **GP_SD_GRAP** (Side · Grapple) — No side ground grapple distinguished in his set (his ground grapples are upper/lower body).
- **GP_SD_LIMB** (Side · Limb) — No limb-targeting ground attack in his set.
- **GP_TURN** (Turn Them Over) — No turn-them-over move in his set.
- **GP_UP_LIMB** (Upper · Limb) — No limb-targeting ground attack in his set.
- **GS_LO_LIMB** (Lower · Limb) — No limb-targeting ground attack in his set.
- **GS_MOUNT** (Mounted Strikes) — No mounted strikes in his set.
- **GS_SD_GRAP** (Side · Grapple) — No side ground grapple distinguished in his set (his ground grapples are upper/lower body).
- **GS_SD_LIMB** (Side · Limb) — No limb-targeting ground attack in his set.
- **GS_UP_LIMB** (Upper · Limb) — No limb-targeting ground attack in his set.
- **GT_F_RUN** (Front · Running) — No running attack vs a seated opponent in his set.
- **GT_R_GRAP** (Rear · Grapple) — No rear seated grapple in his set.
- **GT_R_HEAVY** (Rear · Heavy Attack) — No rear seated attack in his set.

### IRISH_WHIP (5)

- **IW_H_BARR** (To Barricade) — The whip throw itself is a system action, not a moveset move in AKI.
- **IW_H_CORNER** (To Corner) — The whip throw itself is a system action, not a moveset move in AKI.
- **IW_H_STEPS** (To Steel Steps) — The whip throw itself is a system action, not a moveset move in AKI.
- **IW_P_HEAVY** (Pullback · Heavy Attack) — No pullback move in his set.
- **IW_P_LIGHT** (Pullback · Light Attack) — No pullback move in his set.

### MATCH_TYPE (16)

- **MT_CAGE_CLIMB** (Cage Climb) — No cage-match move in either AKI set.
- **MT_CAGE_SLAM** (Cage Slam) — No cage-match move in either AKI set.
- **MT_CAGE_TOP** (Off the Cage) — No cage-match move in either AKI set.
- **MT_DM_BARBED** (Barbed Wire Spots) — No deathmatch move in either AKI set.
- **MT_DM_PANE** (Glass Pane Spots) — No deathmatch move in either AKI set.
- **MT_DM_THUMB** (Thumbtack Spots) — No deathmatch move in either AKI set.
- **MT_DM_TUBES** (Light Tube Spots) — No deathmatch move in either AKI set.
- **MT_HIAC_THROW** (Ledge Throw) — No Hell in a Cell move in either AKI set.
- **MT_HIAC_WALL** (Break Cell Wall) — No Hell in a Cell move in either AKI set.
- **MT_LADDER** (Ladder Moves) — No ladder-match move in either AKI set.
- **MT_MIX_ATK** (Mixed Tag Attacks) — No mixed-tag-specific moves in his set.
- **MT_MIX_FIN** (Mixed Tag Finishers) — No mixed-tag-specific finishers in his set.
- **MT_RUMBLE** (Rumble Moves) — No rumble-match move in either AKI set.
- **MT_TABLE** (Table Moves) — No table-match move in either AKI set.
- **MT_TAG_HOTTAG** (Hot Tag Sequence) — No hot-tag sequence in his set.
- **MT_TAG_LIFT** (Assisted Lift) — No assisted-lift tag move in his set.

### OTHER (18)

- **OA_BAR_GRAP** (Barricade · Grapple) — No barricade move in either AKI set.
- **OA_BAR_HEAVY** (Barricade · Heavy Attack) — No barricade move in either AKI set.
- **OA_BITE** (Bite) — No bite in either AKI set.
- **OA_CHOKE** (Choke) — No dirty choke (his Choke Hold is a legal ground grapple, not a dirty choke).
- **OA_CROWD** (Into the Crowd) — No into-the-crowd move in either AKI set.
- **OA_EYE** (Eye Rake) — No eye rake in his No Mercy set (WM2000 Eye Rake on Ropes is clip-gap).
- **OA_FREEZE** (Freeze) — No freeze sequence in his set.
- **OA_HAIR** (Hair Pull) — No hair pull in either AKI set.
- **OA_HULK** (Second Wind Sequence) — No second-wind (hulk-up) sequence in his set.
- **OA_LEDGE_FIN** (Ledge Finisher) — No ledge finisher in either AKI set.
- **OA_LOWBLOW** (Low Blow) — No low blow in his No Mercy set (WM2000 has one but it is clip-gap — no WM2000 NPY bank).
- **OA_POST** (Ring Post) — No ring-post move in either AKI set.
- **OA_REF** (Shove the Ref) — No shove-the-ref move in either AKI set.
- **OA_STEPS** (Steel Steps) — No steel-steps move in either AKI set.
- **OA_TABLE_FIN** (Announce Table Finisher) — No announce-table finisher in either AKI set.
- **OA_WEAP_GRAP** (Weapon Grapple) — No weapon move in either AKI set.
- **OA_WEAP_STRK** (Weapon Strike) — No weapon move in either AKI set.
- **OA_WEAP_THROW** (Weapon Throw) — No weapon move in either AKI set.

### OUTSIDERS (8)

- **NC_MG_ATTACK** (Attack the Manager) — No referee / manager move in his set.
- **NC_MG_DISTRACT** (Manager Distraction) — No referee / manager move in his set.
- **NC_MG_HAND** (Weapon Handoff) — No referee / manager move in his set.
- **NC_MG_TRIP** (Trip from Ringside) — No referee / manager move in his set.
- **NC_REF_HIDE** (Blind-Side Foul) — No referee / manager move in his set.
- **NC_REF_PULL** (Pull the Referee In) — No referee / manager move in his set.
- **NC_REF_SHIELD** (Shield the Referee) — No referee / manager move in his set.
- **NC_REF_SHOVE** (Shove the Referee) — No referee / manager move in his set.

### PINS (36)

- **PN_ARM_HOOK** (Arm Hook Cover) — Pin cover — a system action in AKI and 2K26, not a library move; engine default cover applies.
- **PN_DBL_LEG** (Double Leg Hook) — Pin cover — a system action in AKI and 2K26, not a library move; engine default cover applies.
- **PN_FOOT** (Foot-on-Chest) — Pin cover — a system action in AKI and 2K26, not a library move; engine default cover applies.
- **PN_GRAPEVINE** (Grapevine Cover) — Pin cover — a system action in AKI and 2K26, not a library move; engine default cover applies.
- **PN_IL_MASK** (Mask / Hair Grab) — No illegal pin move in either AKI set.
- **PN_IL_ROPES** (Feet on the Ropes) — No illegal pin move in either AKI set.
- **PN_IL_TIGHTS** (Handful of Tights) — No illegal pin move in either AKI set.
- **PN_JACKKNIFE** (Jackknife Cover) — Pin cover — a system action in AKI and 2K26, not a library move; engine default cover applies.
- **PN_KNEE** (Knee-on-Chest Cover) — Pin cover — a system action in AKI and 2K26, not a library move; engine default cover applies.
- **PN_LATERAL** (Lateral Press) — Pin cover — a system action in AKI and 2K26, not a library move; engine default cover applies.
- **PN_LEG_HOOK** (Leg Hook Cover) — Pin cover — a system action in AKI and 2K26, not a library move; engine default cover applies.
- **PN_LV_APRON** (Apron Drag Pin) — No such leverage pin in his set; his leverage pins are School Boy 1/3 + Small Package Hold (2K26).
- **PN_LV_CORNER** (Corner Leverage Pin) — No such leverage pin in his set; his leverage pins are School Boy 1/3 + Small Package Hold (2K26).
- **PN_LV_COUNTER** (Counter-to-Pin) — No such leverage pin in his set; his leverage pins are School Boy 1/3 + Small Package Hold (2K26).
- **PN_LV_REVERSE** (Reverse a Roll-Up) — No such leverage pin in his set; his leverage pins are School Boy 1/3 + Small Package Hold (2K26).
- **PN_LV_ROPE** (Rope-Assisted Roll) — No such leverage pin in his set; his leverage pins are School Boy 1/3 + Small Package Hold (2K26).
- **PN_LV_RUNNING** (Running Roll-Up) — No such leverage pin in his set; his leverage pins are School Boy 1/3 + Small Package Hold (2K26).
- **PN_ONE_ARM** (One-Arm Cover) — Pin cover — a system action in AKI and 2K26, not a library move; engine default cover applies.
- **PN_PRONE** (Cover vs Prone (turn)) — Pin cover — a system action in AKI and 2K26, not a library move; engine default cover applies.
- **PN_PUSHUP** (Push-Up Cover) — Pin cover — a system action in AKI and 2K26, not a library move; engine default cover applies.
- **PN_RR_BACKSLIDE** (Backslide) — No such rear roll-up in his set; his leverage pins are School Boy 1/3 + Small Package Hold (2K26).
- **PN_RR_CRADLE** (Rear Cradle) — No such rear roll-up in his set; his leverage pins are School Boy 1/3 + Small Package Hold (2K26).
- **PN_RR_OCONNOR** (O'Connor Roll) — No such rear roll-up in his set; his leverage pins are School Boy 1/3 + Small Package Hold (2K26).
- **PN_RR_ROLLPRAWN** (Rolling Prawn Hold) — No such rear roll-up in his set; his leverage pins are School Boy 1/3 + Small Package Hold (2K26).
- **PN_RR_SUNSET** (Rear Sunset Flip) — No such rear roll-up in his set; his leverage pins are School Boy 1/3 + Small Package Hold (2K26).
- **PN_RR_VICTORY** (Rear Victory Roll) — No such rear roll-up in his set; his leverage pins are School Boy 1/3 + Small Package Hold (2K26).
- **PN_RU_CRADLE** (Inside Cradle) — No such front roll-up in his set; his leverage pins are School Boy 1/3 + Small Package Hold (2K26).
- **PN_RU_CRUCIFIX** (Crucifix Pin) — No such front roll-up in his set; his leverage pins are School Boy 1/3 + Small Package Hold (2K26).
- **PN_RU_MAGISTRAL** (Magistral Cradle) — No such front roll-up in his set; his leverage pins are School Boy 1/3 + Small Package Hold (2K26).
- **PN_RU_OKLAHOMA** (Oklahoma Roll) — No such front roll-up in his set; his leverage pins are School Boy 1/3 + Small Package Hold (2K26).
- **PN_RU_PRAWN** (Prawn Hold) — No such front roll-up in his set; his leverage pins are School Boy 1/3 + Small Package Hold (2K26).
- **PN_RU_RANA** (Rana Pin) — No such front roll-up in his set; his leverage pins are School Boy 1/3 + Small Package Hold (2K26).
- **PN_RU_ROLLTHRU** (Roll-Through Pin) — No such front roll-up in his set; his leverage pins are School Boy 1/3 + Small Package Hold (2K26).
- **PN_RU_SUNSET** (Sunset Flip) — No such front roll-up in his set; his leverage pins are School Boy 1/3 + Small Package Hold (2K26).
- **PN_RU_VICTORY** (Victory Roll) — No such front roll-up in his set; his leverage pins are School Boy 1/3 + Small Package Hold (2K26).
- **PN_SEATED** (Seated Cover) — Pin cover — a system action in AKI and 2K26, not a library move; engine default cover applies.

### PREMATCH (3)

- **PM_LOCKUP** (Opening Lock-Up) — No opening lock-up move in his set.
- **PM_TITLE_C** (Title Match · Champion) — No title-match-specific warmup in his set.
- **PM_TITLE_X** (Title Match · Challenger) — No title-match-specific warmup in his set.

### RINGSIDE (1)

- **RS_G_PIN** (Floor Cover) — No floor pin in his set.

### ROPE (9)

- **RP_L_CHOKE** (Rope Choke) — No rope-lean / middle-rope / tangled move in either AKI set.
- **RP_L_HEAVY** (Heavy Attack) — No rope-lean / middle-rope / tangled move in either AKI set.
- **RP_L_HGRAP** (Heavy Grapple) — No rope-lean / middle-rope / tangled move in either AKI set.
- **RP_L_LIGHT** (Light Attack) — No rope-lean / middle-rope / tangled move in either AKI set.
- **RP_L_RUN** (Running Attack) — No rope-lean / middle-rope / tangled move in either AKI set.
- **RP_M_HEAVY** (Heavy Attack) — No rope-lean / middle-rope / tangled move in either AKI set.
- **RP_M_RUN** (Running Attack) — No rope-lean / middle-rope / tangled move in either AKI set.
- **RP_T_SPIN** (Rope Spin Attack) — No rope-lean / middle-rope / tangled move in either AKI set.
- **RP_T_TANGLE** (vs Tangled Opponent) — No rope-lean / middle-rope / tangled move in either AKI set.

### RUMBLE (4)

- **RB_ELIM_TEAM** (Team Elimination) — No team-elimination move in his set.
- **RB_SUR_APRON** (Apron Survival Defence) — No apron-survival defence in his set.
- **RB_SUR_HANG** (Rope Hang Recovery) — No rope-hang recovery in his set.
- **RB_SUR_SKIN** (Skin-of-the-Teeth Save) — No skin-of-the-teeth save in his set.

### SIGNATURE (1)

- **SIG_GROUND** (vs Grounded) — No ground signature in his set.

### SPRINGBOARD (6)

- **SB_BARR** (Off the Barricade) — No springboard moves in either AKI set (Albert does not springboard).
- **SB_RS_ST** (vs Standing) — No springboard moves in either AKI set (Albert does not springboard).
- **SB_RS_SUP** (vs Supine) — No springboard moves in either AKI set (Albert does not springboard).
- **SB_TR_ST** (vs Standing) — No springboard moves in either AKI set (Albert does not springboard).
- **SB_TR_SUP** (vs Supine) — No springboard moves in either AKI set (Albert does not springboard).
- **SB_WALL** (Off the Post) — No springboard moves in either AKI set (Albert does not springboard).

### STANDING (45)

- **CARRY_ARGENTINE** (Argentine Rack) — No carry-position system in AKI; no carry move in either AKI set.
- **CARRY_AR_DROP** (  ↳ Drop / Driver) — No carry-position system in AKI; no carry move in either AKI set.
- **CARRY_CRADLE** (Cradle Carry) — No carry-position system in AKI; no carry move in either AKI set.
- **CARRY_CR_DROP** (  ↳ Drop / Driver) — No carry-position system in AKI; no carry move in either AKI set.
- **CARRY_CR_ENV** (  ↳ Environmental) — No carry-position system in AKI; no carry move in either AKI set.
- **CARRY_CR_PIN** (  ↳ Pin Combination) — No carry-position system in AKI; no carry move in either AKI set.
- **CARRY_CR_TRANS** (  ↳ Transition) — No carry-position system in AKI; no carry move in either AKI set.
- **CARRY_DRAG** (Drag / Haul) — No carry-position system in AKI; no carry move in either AKI set.
- **CARRY_DR_THROW** (  ↳ Throw) — No carry-position system in AKI; no carry move in either AKI set.
- **CARRY_EC_DROP** (  ↳ Drop / Driver) — No carry-position system in AKI; no carry move in either AKI set.
- **CARRY_EC_PIN** (  ↳ Pin Combination) — No carry-position system in AKI; no carry move in either AKI set.
- **CARRY_ELECTRIC** (Electric Chair) — No carry-position system in AKI; no carry move in either AKI set.
- **CARRY_FIREMAN** (Fireman's Carry) — No carry-position system in AKI; no carry move in either AKI set.
- **CARRY_FM_DROP** (  ↳ Drop / Driver) — No carry-position system in AKI; no carry move in either AKI set.
- **CARRY_FM_ENV** (  ↳ Environmental) — No carry-position system in AKI; no carry move in either AKI set.
- **CARRY_FM_PIN** (  ↳ Pin Combination) — No carry-position system in AKI; no carry move in either AKI set.
- **CARRY_FM_TRANS** (  ↳ Transition) — No carry-position system in AKI; no carry move in either AKI set.
- **CARRY_PB_DROP** (  ↳ Drop / Driver) — No carry-position system in AKI; no carry move in either AKI set.
- **CARRY_PB_ENV** (  ↳ Environmental) — No carry-position system in AKI; no carry move in either AKI set.
- **CARRY_PB_PIN** (  ↳ Pin Combination) — No carry-position system in AKI; no carry move in either AKI set.
- **CARRY_PB_TRANS** (  ↳ Transition) — No carry-position system in AKI; no carry move in either AKI set.
- **CARRY_POWERBOMB** (Powerbomb Carry) — No carry-position system in AKI; no carry move in either AKI set.
- **CARRY_SHOULDER** (Shoulder Carry) — No carry-position system in AKI; no carry move in either AKI set.
- **CARRY_SH_DROP** (  ↳ Drop / Driver) — No carry-position system in AKI; no carry move in either AKI set.
- **CARRY_SH_ENV** (  ↳ Environmental) — No carry-position system in AKI; no carry move in either AKI set.
- **CARRY_SH_PIN** (  ↳ Pin Combination) — No carry-position system in AKI; no carry move in either AKI set.
- **CARRY_SH_TRANS** (  ↳ Transition) — No carry-position system in AKI; no carry move in either AKI set.
- **CARRY_TORTURE** (Torture Rack) — No carry-position system in AKI; no carry move in either AKI set.
- **CARRY_TR_DROP** (  ↳ Drop / Driver) — No carry-position system in AKI; no carry move in either AKI set.
- **CARRY_TR_SUB** (  ↳ Hold / Submission) — No carry-position system in AKI; no carry move in either AKI set.
- **CT_CATCH_DIVE** (Catch a Diver) — No catch-a-diver move in either AKI set.
- **CT_CATCH_RUN** (Catch a Runner) — No catch-a-runner move in either AKI set.
- **FC_HEAVY** (Heavy Attack) — No foot-catch heavy attack in his set.
- **FC_LIGHT** (Light Attack) — No foot-catch light attack in his set.
- **FC_SPIN** (Spin Out) — No foot-catch spin-out in his set.
- **FC_SUB** (Foot Catch Submission) — No foot-catch submission in his set.
- **ST_F_CHAIN** (Chain Wrestling) — No chain-wrestling sequence in either AKI set.
- **ST_F_COMBO** (Combo Chains) — No combo-chain data in AKI (No Mercy has no 2K-style combos).
- **ST_F_ENDER_O** (Combo Ender · Circle) — No combo-ender data in AKI.
- **ST_F_ENDER_SQ** (Combo Ender · Square) — No combo-ender data in AKI.
- **ST_F_ENDER_X** (Combo Ender · Cross) — No combo-ender data in AKI.
- **ST_F_STRUGGLE** (Collar-Elbow Struggle) — No collar-and-elbow struggle move in either AKI set.
- **ST_R_HEAVY** (Heavy Attack) — No rear strike in his No Mercy set.
- **ST_R_RUN_H** (Running · Heavy) — No running rear strike in his set (his running attacks are vs a front opponent).
- **ST_R_RUN_L** (Running · Light) — No running rear strike in his set (his running attacks are vs a front opponent).

### SUBMISSIONS (4)

- **SUB_FOOT** (Foot Catch Submission) — No foot-catch submission in his set.
- **SUB_REAR** (Rear Standing Submission) — No standing rear submission (his Rear Naked Choke is the ground version).
- **SUB_ROPE** (Rope-Break Hold) — No rope-break hold in his set.
- **SUB_SIDE** (Side Ground) — No side ground submission distinguished in his set.

### TAG (7)

- **TG_ASSIST** (Assisted Lift) — No assisted-lift tag move in his set.
- **TG_CORNER** (Corner Tag Tandem) — No corner tag tandem in his set (his 4 tag moves are standing double-teams).
- **TG_FIN_CORNER** (Corner Tag Finisher) — No corner tag finisher in his set.
- **TG_GROUND** (vs Grounded Double) — No vs-grounded double-team in his set.
- **TG_HOTTAG** (Hot Tag Sequence) — No hot-tag sequence in his set.
- **TG_ISOLATE** (Isolation Sequence) — No isolation sequence in his set.
- **TG_LAUNCH** (Launch / Catapult) — No launch/catapult tag move in his set.

### TAUNTS (16)

- **TC_AP_IN** (Apron · Facing Ring) — No apron taunt distinguished in his set (his 8 taunts are standing taunts).
- **TC_AP_OUT** (Apron · Facing Ringside) — No apron taunt distinguished in his set (his 8 taunts are standing taunts).
- **TC_MID** (Middle Rope) — No middle-rope taunt distinguished in his set (his 8 taunts are standing taunts).
- **TC_TOP** (Top Rope · Facing Ring) — No top-rope taunt distinguished in his set (his 8 taunts are standing taunts).
- **TO_AP_IN** (Apron · Facing Ring) — No apron taunt distinguished in his set (his 8 taunts are standing taunts).
- **TO_AP_OUT** (Apron · Facing Ringside) — No apron taunt distinguished in his set (his 8 taunts are standing taunts).
- **TO_CORNER** (Corner) — No corner taunt-vs-opponent distinguished in his set.
- **TO_GROUND** (To Ground) — No taunt-vs-grounded-opponent distinguished in his set.
- **TO_MID** (Middle Rope) — No middle-rope taunt distinguished in his set (his 8 taunts are standing taunts).
- **TO_TOP** (Top Rope · Facing Ring) — No top-rope taunt distinguished in his set (his 8 taunts are standing taunts).
- **TW_AP_R** (Apron → Ring) — No apron wake-up taunt distinguished in his set.
- **TW_AP_S** (Apron → Ringside) — No apron wake-up taunt distinguished in his set.
- **TW_CORNER** (Corner) — No corner wake-up taunt distinguished in his set.
- **TW_MID** (Middle Rope) — No middle-rope wake-up taunt distinguished in his set.
- **TW_TOP_R** (Top Rope → Ring) — No top-rope wake-up taunt distinguished in his set.
- **TW_TOP_S** (Top Rope → Ringside) — No top-rope wake-up taunt distinguished in his set.

## WM2000 cross-check


Normalized-name comparison (prefixes `WM2000 `/`No Mercy ` and trailing numbers stripped): 42 WM2000 moves shared with No Mercy, 51 WM2000-only. All 93 WM2000 moves are `clip_status: gap` (no WM2000 NPY bank), so none is used. Notable WM2000-only moves that No Mercy lacks (kept as data, not used — no clip): Double Powerbomb (Irish Whip), Mountain Bomb, Fireman Carry to Pancake, Canadian Crossface Headlock, Indian Deathlock, Abdominal Stretch, Release German Suplex, Low Blow, Eye Rake on Ropes. If a WM2000 NPY bank is ever built, these are the first candidates to revisit — especially Double Powerbomb / Mountain Bomb, which would give Albert a powerbomb from his own games.

## What changed vs the old LOCOMOTIVE entry


The old entry (generator output, 2026-11-20 repair) filled 373/439 slots with 640 assignments — but the assignments were random clip names with no connection to Albert: `FaceGouge` in a dozen slots, `Dancing Twerk` as a carry pin, `Ginga Forward`/`Ginga Backward` capoeira moves, `Lola B Styperek` and `JUNGLE_JUICE` as pins, `Tombstone` and `WRESTLING_TOMBSTONE` as his light grapples. **All 640 assignments are replaced.** The new entry fills fewer slots (109) because it only claims slots Albert's real data supports — coverage drops, honesty rises to 100%.

- **Corrected:** `_style` SHOOTER → POWERHOUSE (SHOOTER came from a `label/bio` generator guess; his set is a powerhouse set — 6 strong front grapples, 4 back grapples, moonsaults and power moves, no shoot-style holds); `_styleVia` → `moveset`. `_stance` CROUCH → WIDE (schema POWERHOUSE stance). `_gait` NORMAL → HEAVY (schema POWERHOUSE locomotion).
- **Kept:** `_archetype` powerhouse (was already right); `_gaitRun` / `_gaitHurt` DELIBERATE (fits a 6'7" 350 lb man; DELIBERATE is also the modal `_gaitHurt` value across the fill); `_pbMajor` PB_FREEZE / `_pbMajorV` FZ_TAPE / `_pbMinor` PB_OPPORTUNIST (paybacks are not moves and no source re-rolls them — out of this lane's scope, left as-is).
- **Added:** `_sources: ["no_mercy", "2k26"]` (moveset_sources.json convention, as in the hand-built STONE_CORE / PERK_SPANGLED / WILDEBEEST entries).
- **Dropped:** `_taunts`, `_ownedConditional`, `_skippedConditional` — generator bookkeeping about the old generated entry; the hand-built entries omit them, and their old values (2 / 29 / 34) describe an entry that no longer exists.
- **Oddity in the source data, kept as decoded:** Albert's highest-damage AKI move is `Tiger Suplex '85 Pin` (damage 40, Back Special Grapple) — his ROM special. It is his FIN_2. His real-life finisher, the Baldo Bomb, is not in either AKI set, so it comes from the 2K26 library as Sit-Out Powerbomb 1 (FIN_1, 2K26-first per Mars's rule). If the Tiger Suplex turns out to be a decoder mislabel, FIN_2 is the slot to revisit — the data is recorded here as decoded, not second-guessed.

## Follow-ups for the parent lane


1. **Convert the 98 NPY clips** (`tools/aki/aki_to_bannon.py` over the western-heart bank) into Bannon `AKI_*` clips, then re-point the fill values at the converted names (or wire the `_move_clip_map` entries). Until then this moveset is data-complete but not playable.
2. **Extract the 4 2K26 clip files** (all four sit in `Animation/Acts/Basic/MotionArea_50375_50990.clips`) and convert via AnimIT once the 166↔175 joint mapping lands (Toxin lane owns it).
3. **Resolve the fighting stance** — 8 Waiting Stance anims, none identified as the idle stance vs the taunts. The answer is in moveset file `0x246`'s stance slot (bitpack decoder or VPWStudio docs). `BS_STANCE` is deliberately unfilled until then; all 8 anims are used as taunts meanwhile.
4. **Pair the receiver (P2) halves** for the two-performer moves — none are recorded in this batch's `source_clip_map.json` / `move_library.json`.
5. **Flag LOCOMOTIVE to the priority lane** for `moveset_priority.json` (recommended: `wwe_2k_legacy`, `order: ["no_mercy", "wm2k", "2k26", "procedural"]`) and to the 2K26-first lane: if older-2K (2K25/2K24/2K23) moveset data ever lands a Matt Bloom set, his `needs_2k_moveset` flag clears and the 2K set leads.
6. **Carries are the biggest real gap** — no carry game at all (20 CARRY_* fill slots + 6 curated carry slots unfilled). A future pass could add 2K26 pooled carry moves, but only with a source saying Albert does them; this lane did not pick any.

## Sources (all read, none modified)


- `bannon-tier0-moves/aki-n64-five/output/aki-n64-five/nomercy/albert.json` — No Mercy moveset file 0x246 (98 moves).
- `bannon-tier0-moves/aki-n64-five/output/aki-n64-five/wm2k/albert.json` — WM2000 (93 moves).
- `bannon-tier0-moves/aki-n64-five/output/aki-n64-five/source_clip_map.json` + `move_library.json` + `move_clip_map_additions.json` — clip linkage (NPY bank ids, recv, playable-now additions).
- `bannon-2k26-movesets/out/library/2k26-moves.json` (14,999 records) + `slot-map.json` (358-slot map + Bannon-109 bridge) — 2K26 pooled library.
- `bannon-2k26-clip-link/move-clip-linkage.json` (8,167 move ids) — 2K26 clip linkage (file-known vs verified).
- `moveset-variants/2k26-mapping.json` + `mapping.json` — wrestler-level 2K26 mapping (no Bloom entry; confirms no 2K26 counterpart).
- `moveset-library-2k/SPEC.md` — **MISSING** (not at the briefed path; the directory holds only `sources/` + `work/`). Slot semantics were taken from `slot-map.json` + `src/data/moveset2k.ts` (MOVESET_SLOTS) instead. The 2K26-movesets README cites the same SPEC path, so the file is genuinely absent from the workspace, not misplaced by this lane.
- `bannon-upgrade/assets/moves/move_clip_map.json` + `clips_available.json` + `clips/` (1,414 banked clips, `_aki.file_id` metadata) + `tools/moves/build_moveset_sources.py` (COARSE bridge) + `src/data/moveset2k.ts` (109 curated slots) — read-only; note the checkout was removed by another lane mid-task (after these reads).
- GitHub API (MCP, read-only): PR mhvnsnt/Bannon#278 verified (`muse/movesets-2k26-first` @ `e99d71ec`); `assets/moves/moveset_2k26_index.json` + `assets/moves/moveset_priority.json` fetched at that ref (local copies: `moveset_2k26_index_pr278.json`, `moveset_priority_pr278.json`).
