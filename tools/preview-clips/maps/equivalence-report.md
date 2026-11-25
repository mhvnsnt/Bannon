# 2K26 → VPW2/KoC2 Move-Equivalence Map — Report

Built 2026-11-21 by `build_equivalence.py` (same directory). Mapping only — no converter was run, nothing in `anim-real-models/` was touched.

Mars's rule: moves come from EVERY game, freely mixable — so a 2K26 move with no same-game 3D clip yet previews with the SAME move performed in VPW2 or KoC2 (real 3D performance, not faking). A wrong clip is worse than no clip: anything unverifiable is an honest gap.

## Headline counts

| Pass | Total | Mapped | Gaps | Coverage |
|---|---|---|---|---|
| 2K26 → VPW2/KoC2 | 8,321 | 1952 | 6369 | 23.5% |
| 2K26 pins (hand-reviewed) | 111 | 79 | 32 | 71.2% |
| No Mercy → VPW2 | 1,255 | 474 | 781 | 37.8% |
| KoC Red + WK2 check | 17 | 15 | 2 | 88.2% |

### 2K26 by source and confidence

| | exact-name | same-move | same-family | Total |
|---|---|---|---|---|
| VPW2 | 53 | 537 | 525 | 1115 |
| KOC2 | 139 | 297 | 401 | 837 |
| **Total** | **192** | **834** | **926** | **1952** |

### 2K26 by method

| Method | Count | What it means |
|---|---|---|
| pin (hand override) | 79 | One of the 111 pins, hand-reviewed individually |
| name_exact | 188 | Full name matches a VPW2/KoC2 move name exactly |
| name_base | 662 | Name matches after stripping the 2K26 variant number |
| synonym | 400 | Hand-verified synonym table (WWE name → generic/Japanese name) |
| family | 623 | Modifiers stripped, variant previews with its base move |

### 2K26 by category (mapped / total)

| Category | Mapped | Gaps | Total |
|---|---|---|---|
| grapple_front | 522 | 2784 | 3306 |
| strike_stand | 383 | 950 | 1333 |
| taunt | 2 | 1123 | 1125 |
| ground | 230 | 424 | 654 |
| corner | 236 | 416 | 652 |
| dive | 262 | 227 | 489 |
| rope | 74 | 112 | 186 |
| grapple_back | 52 | 102 | 154 |
| strike_run | 61 | 83 | 144 |
| system | 0 | 83 | 83 |
| carry | 41 | 24 | 65 |
| apron | 33 | 22 | 55 |
| springboard | 33 | 17 | 50 |
| whip | 23 | 2 | 25 |

### No Mercy → VPW2 by confidence

| exact-name | same-move | same-family | Total |
|---|---|---|---|
| 124 | 212 | 138 | 474 |

No Mercy maps VPW2-only per the task (even when a KoC2 clip exists — e.g. 'slap', 'spin kick', 'crossface of jado', 'elbow smash', 'palm strike' are KoC2-only, so those nm moves gap honestly).

## Method

1. **Clip usability first.** A clip only counts if it has a real animation: VPW2 moves need a bank clip (623 of 973 usable — 323 have no bank clip, the rest are 'attempt' setup anims), KoC2 moves need `motion_count > 0` (2,927 of 2,933 usable — 4 have no motions, 2 are fully-generic placeholders whose preview would show only a generic grapple).
2. **Pins first.** The 111 pins in `pinned-193.json` are hand-overridden one by one (see the pin table below). Everything else is programmatic + spot-checked.
3. **Name stages.** Exact full name, then base name (variant number stripped), then a trailing L/R hand designation stripped (No Mercy's 'Clothesline R 02' → 'clothesline').
4. **Synonym table.** Hand-verified WWE-name → generic/Japanese-name mappings (see the table below). Verified entries are marked VERIFIED — those were checked against real sources (Wikipedia, fandom, the KoC2 roster DB), not assumed.
5. **Family stage.** A strip ladder tries synonym + direct pick at EVERY level of stripping, longest core first: leading modifiers (diving/avalanche/top-rope/running/springboard/pull-back/…) → trailing phrases ('to arm', 'to the outside', 'with slide') → suffixes (hold/pin/cover/slam/drop/takedown) → plural. Trying every level matters: 'Pull-Back Samoan Drop' must hit the 'samoan drop' synonym BEFORE the 'drop' suffix strip turns it into 'samoan'. At each level the direct pick runs before the synonym, so a literal core match beats a synonym ('facebuster' → KoC2 facebuster, not the jawbreaker synonym).
6. **Category gate.** The library's `cat` labels are noisy (proven: Lo Down is labelled `grapple_front` but is a top-rope legdrop finisher; DDT 5 is labelled `ground` but is a DDT), so for exact/base-name and synonym matches the NAME is ground truth and the front/back orientation check is skipped. Still enforced: no dive/springboard clip for a non-dive move (corner moves may use dive clips as a last resort), no tag clips for 2K26 moves, taunt↔taunt only, no 'attempt' setup anims, no fully-generic placeholders. For family matches, front/back orientation IS enforced unless the core name fixes it (german/tiger suplex/dragon suplex/half nelson/back suplex are back moves; northern lights is a front move).
7. **System clips are a last resort.** Counter/reversal/hidden-move versions of a clip are banked as a fallback and only returned if no later stage finds a clean clip. Variant numbers are unrelated across games, so 'Diamond Cutter 2' in 2K26 must not preview with KoC2's 'Diamond Cutter 2' (a German Clutch Reversal) when the clean VPW2 diamond cutter exists. 34 2K26 matches still use a system clip because no clean clip exists anywhere — 21 of them are spinebusters (the only spinebuster clip in either game is KoC2's Ground Clutch Reversal version), 5 are foot stomps, the rest are armlock, eye poke, shoulder throw, salute and shadow boxing. Every one carries a flag in its note.
8. **GAP verdicts are final.** The synonym table includes verdicts for moves with no equivalent (arm drag, stun gun, Muta Lock, flatliner, …) — those return a gap immediately instead of falling through to a wrong family match.

## The 111 pins, pin by pin

79 mapped, 32 gaps. The 20 first-batch name matches were kept except two corrections: **Great Muta 4** is now a gap (the VPW2 Great Muta taunt has no bank clip — the first batch matched a clip that doesn't exist), and **Big Boot 4** was switched from KoC2 Big Boot 4 (a Counter Moves version) to the clean base Big Boot. Spinebuster 14 keeps KoC2's spinebuster with a note — it is the only spinebuster clip in either game.

| # | 2K26 move | Clip / gap | Conf | Note |
|---|---|---|---|---|
| 1 | 2K26 Apron Powerbomb | vpw2_vpw2_apron_powerbomb (vpw2) | exact-name | exact name match (first batch) |
| 2 | 2K26 Big Boot 4 | koc2_koc2_big_boot (koc2) | same-move | first batch picked Big Boot 4, but that KoC2 entry is a Counter Moves version; base Big Boot is the clean standing strike clip |
| 3 | 2K26 DDT 5 | vpw2_vpw2_ddt (vpw2) | same-move | base name match (first batch); kneeling vs standing DDT, same core |
| 4 | 2K26 Diving Moonsault 2 | vpw2_vpw2_moonsault_press (vpw2) | same-move | diving moonsault = moonsault press |
| 5 | 2K26 Diving Moonsault 6 | vpw2_vpw2_moonsault_press (vpw2) | same-move | diving moonsault = moonsault press |
| 6 | 2K26 Double Axe Handle 10 | vpw2_vpw2_double_axe_handle (vpw2) | same-move | base name match (first batch) |
| 7 | 2K26 Elbow Smash 7 | koc2_koc2_elbow_smash (koc2) | same-move | base name match (first batch) |
| 8 | 2K26 Eye Rake 6 | vpw2_vpw2_eye_rake (vpw2) | same-move | base name match (first batch) |
| 9 | 2K26 German Suplex 7 | vpw2_vpw2_german_suplex (vpw2) | same-move | base name match (first batch) |
| 10 | 2K26 Great Muta 4 | **GAP** | — | VPW2 Great Muta taunt has no bank clip; no KoC2 equivalent taunt |
| 11 | 2K26 Headbutt 8 | koc2_koc2_headbutt (koc2) | same-move | base name match (first batch) |
| 12 | 2K26 Kitchen Sink 2 | koc2_koc2_kitchen_sink_2 (koc2) | exact-name | exact name match (first batch) |
| 13 | 2K26 Powerbomb 7 | vpw2_vpw2_powerbomb (vpw2) | same-move | base name match (first batch) |
| 14 | 2K26 Rock Bottom 3 | vpw2_vpw2_uranage (vpw2) | same-move | Rock Bottom is a side slam; uranage is the Japanese name for a side slam |
| 15 | 2K26 Samoan Drop 1 | vpw2_top_rope_samoan_drop (vpw2) | same-family | only Samoan Drop clip in either game is VPW2's top-rope variant; corner position matches |
| 16 | 2K26 Samoan Drop 9 | vpw2_top_rope_samoan_drop (vpw2) | same-family | only Samoan Drop clip in either game is VPW2's top-rope variant; standing drop previews with it |
| 17 | 2K26 Scoop Slam 3 | koc2_koc2_scoop_slam_3 (koc2) | exact-name | exact name match (first batch) |
| 18 | 2K26 Shining Wizard 2 | koc2_koc2_shining_wizard_2 (koc2) | exact-name | exact name match (first batch) |
| 19 | 2K26 Sky High 1 | vpw2_vpw2_liger_bomb (vpw2) | same-family | VERIFIED: Sky High is D'Lo Brown's Rydeen Bomb — a high-lifting sitout powerbomb/spinebuster; Liger Bomb is a sitout powerbomb |
| 20 | 2K26 Sky High 2 | vpw2_vpw2_liger_bomb (vpw2) | same-family | VERIFIED: Sky High is D'Lo Brown's Rydeen Bomb — a high-lifting sitout powerbomb/spinebuster; Liger Bomb is a sitout powerbomb (corner variant) |
| 21 | 2K26 Snake Eyes 2 | vpw2_vpw2_snake_eyes (vpw2) | same-move | base name match (first batch) |
| 22 | 2K26 Spinebuster 14 | koc2_koc2_spinebuster (koc2) | same-move | base name match (first batch); note: the only spinebuster clip in either game is KoC2's Ground Clutch Reversal version — the reversal is the setup, the spinebuster is the move |
| 23 | 2K26 Superplex 3 | vpw2_vpw2_superplex (vpw2) | same-move | base name match (first batch) |
| 24 | 2K26 Suplex 11 | vpw2_vpw2_suplex (vpw2) | same-move | base name match (first batch) |
| 25 | 2K26 Suplex 12 | vpw2_vpw2_suplex (vpw2) | same-move | base name match (first batch) |
| 26 | 2K26 Suplex 9 | vpw2_vpw2_suplex (vpw2) | same-move | base name match (first batch) |
| 27 | 2K26 Tope Con Hilo 1 | vpw2_vpw2_tope_con_hilo (vpw2) | same-move | base name match (first batch) |
| 28 | Alley Oop 2 | **GAP** | — | no alley oop in VPW2/KoC2 |
| 29 | Apron Hung Jumping Knee Drop | vpw2_jumping_double_kneedrop (vpw2) | same-family | jumping knee drop core; apron-hung position stripped; clip is the double-knee version |
| 30 | Argentine Knee Strike 1 | **GAP** | — | no argentine knee strike; argentine moves in both games are rack throws |
| 31 | Arm Crusher | **GAP** | — | no ground arm-strike equivalent; KoC2 Leg Hook Arm Crusher is a submission hold, not a strike |
| 32 | Avalanche Back Body Drop | koc2_koc2_backdrop_3 (koc2) | same-family | back body drop = backdrop; avalanche/top-rope position stripped; KoC2 Backdrop 3 is the front-grapple backdrop |
| 33 | Avalanche German Suplex 1 | vpw2_vpw2_german_suplex (vpw2) | same-family | avalanche variant previews with the base german suplex |
| 34 | Avalanche Half & Half Suplex | vpw2_vpw2_half_nelson_suplex (vpw2) | same-family | half & half suplex = half nelson suplex; avalanche position stripped |
| 35 | Avalanche Hurricanrana 1 | koc2_koc2_hurricanrana (koc2) | same-family | avalanche variant previews with the top-rope hurricanrana |
| 36 | Avalanche Samoan Drop 1 | vpw2_top_rope_samoan_drop (vpw2) | same-family | avalanche = top rope; only Samoan Drop clip available |
| 37 | Avalanche Samoan Drop 2 | vpw2_top_rope_samoan_drop (vpw2) | same-family | avalanche = top rope; only Samoan Drop clip available |
| 38 | Avalanche Shove | **GAP** | — | no shove in either game |
| 39 | Back Stabber 5 | **GAP** | — | no backstabber in VPW2/KoC2 |
| 40 | Back Superplex 2 | **GAP** | — | no back superplex clip; the standard superplex is front-facing (orientation mismatch) |
| 41 | Backbreaker 3 | vpw2_vpw2_schmidt_backbreaker (vpw2) | same-family | no bare 'backbreaker' clip exists; Schmidt is a front-grapple backbreaker variant |
| 42 | Backbreaker 6 | vpw2_vpw2_pendulum_backbreaker (vpw2) | same-family | no bare 'backbreaker' clip exists; Pendulum is the back-grapple backbreaker variant (orientation matches) |
| 43 | Backdrop Suplex 6 | koc2_koc2_backdrop_2 (koc2) | same-family | ground backdrop from a pick-up; backdrop = backdrop suplex family |
| 44 | Baseball Slide 'Rana | koc2_huracanrana (koc2) | same-family | standing hurricanrana; baseball-slide entry stripped (the top-rope hurricanrana clip is a dive, this move is a front grapple) |
| 45 | Belly Stomp 2 | vpw2_vpw2_stomping_2 (vpw2) | same-family | belly stomp = stomp on a downed opponent |
| 46 | Clubbing Chest Strike | vpw2_vpw2_club_to_chest (vpw2) | same-family | same named action; the VPW2 clip is the apron version |
| 47 | Corner Choke 1 | vpw2_vpw2_foot_choke (vpw2) | same-family | corner choke = choke applied in the corner; VPW2 foot choke is the corner choke clip |
| 48 | D'Lo Brown 4 | **GAP** | — | wrestler-specific taunt; no equivalent |
| 49 | Decapitator 2 | **GAP** | — | rope-leaning neck attack (2K support lists it under Ropes/Leaning); no rope-leaning neckbreaker clip |
| 50 | Decapitator 3 | **GAP** | — | rope-leaning neck attack (2K support lists it under Ropes/Leaning); no rope-leaning neckbreaker clip |
| 51 | Diving Body Splash 4 | koc2_pearl_harbor_splash (koc2) | same-family | diving body splash = top-rope splash; Pearl Harbor Splash is KoC2's top-rope diving splash |
| 52 | Diving Senton Bomb 3 | vpw2_vpw2_diving_senton (vpw2) | same-move | diving senton bomb = diving senton |
| 53 | Drifter Stomps | koc2_corner_stomping (koc2) | same-family | corner stomps (Elias's Drifter stomps are corner stomps) |
| 54 | Elbow Drop Knee Crusher | **GAP** | — | two-part combo (elbow drop + knee crusher); no combo equivalent |
| 55 | Forehead Bite 1 | koc2_bite (koc2) | same-family | bite core; rope-hung position stripped |
| 56 | Frying Pan Chop 2 | vpw2_vpw2_brain_chop_2 (vpw2) | same-family | frying pan chop is a flat-hand chop to the head; brain chop is the closest chop |
| 57 | Headbutt to the Gut | koc2_stomach_headbutt_2 (koc2) | same-move | headbutt to the gut = stomach headbutt |
| 58 | Ilja Dragunov 3 | **GAP** | — | wrestler-specific taunt; no equivalent |
| 59 | Inverted Powerslam 2 | **GAP** | — | VPW2 powerslam is a front grapple; no inverted/back powerslam clip |
| 60 | Inverted Suplex 1 | **GAP** | — | no inverted suplex; VPW2 suplex is a standing front grapple, this move is a kneeling ground move |
| 61 | Kinshasa 1 | koc2_busaiku_knee (koc2) | same-family | VERIFIED: Nakamura's KoC2 moveset (2004, pre-Boma Ye) has no Boma Ye/Kinshasa; Busaiku Knee is KENTA's running knee strike to the face — the same technique |
| 62 | Kinshasa 2 | koc2_busaiku_knee (koc2) | same-family | VERIFIED: Nakamura's KoC2 moveset (2004, pre-Boma Ye) has no Boma Ye/Kinshasa; Busaiku Knee is KENTA's running knee strike to the face — the same technique |
| 63 | Kinshasa 3 | koc2_busaiku_knee (koc2) | same-family | VERIFIED: Nakamura's KoC2 moveset (2004, pre-Boma Ye) has no Boma Ye/Kinshasa; Busaiku Knee is KENTA's running knee strike to the face — the same technique (corner variant) |
| 64 | Kinshasa '72 | koc2_busaiku_knee (koc2) | same-family | VERIFIED: Nakamura's KoC2 moveset (2004, pre-Boma Ye) has no Boma Ye/Kinshasa; Busaiku Knee is KENTA's running knee strike to the face — the same technique |
| 65 | Kneeling Back Sledge 1 | vpw2_vpw2_double_axe_handle (vpw2) | same-family | sledge = double axe handle strike |
| 66 | Landslide | vpw2_vpw2_death_valley_driver (vpw2) | same-family | VERIFIED: Landslide IS a Samoan driver (Nakamura's former finisher); Death Valley Driver is the nearest fireman's-carry driver — family, not the same move (DVD tosses forward off the shoulders; Samoan Driver pulls over the shoulder into a sitout) |
| 67 | Leg Drop Guillotine | **GAP** | — | guillotine leg drop on a rope-hung opponent; no rope-hung leg drop clip |
| 68 | Leg Stomp | vpw2_vpw2_stomping_2 (vpw2) | same-family | leg stomp = stomp on a downed opponent |
| 69 | Leg Toss | **GAP** | — | no leg toss in VPW2/KoC2; mechanics unclear from the name alone |
| 70 | Lo Down 1 | vpw2_diving_legdrop (vpw2) | same-move | VERIFIED: Lo Down is D'Lo Brown's top-rope legdrop finisher (occupies a finisher slot in 2K26 movesets) |
| 71 | Lo Down 2 | vpw2_diving_legdrop (vpw2) | same-move | VERIFIED: Lo Down is D'Lo Brown's top-rope legdrop finisher (occupies a finisher slot in 2K26 movesets) |
| 72 | Middle Rope Kinshasa | koc2_busaiku_knee (koc2) | same-family | VERIFIED: Nakamura's KoC2 moveset has no Boma Ye/Kinshasa; Busaiku Knee is the running knee strike to the face — the same technique (middle-rope variant) |
| 73 | Middle Rope Senton 1 | vpw2_vpw2_diving_senton (vpw2) | same-family | middle-rope variant of the diving senton |
| 74 | Military Press Drop 3 | koc2_koc2_gorilla_slam (koc2) | same-family | gorilla slam = press overhead + slam; military press drop = press + drop |
| 75 | Muta Lock 1 | **GAP** | — | VERIFIED: the Muta Lock is an inverted-STF bridge hold (legs crossed, bridge back, facelock) — not figure-four; no equivalent in VPW2/KoC2 (STF is a different hold) |
| 76 | Nakamura 2 | **GAP** | — | wrestler-specific taunt; no equivalent |
| 77 | Psych Out Rebound Lariat | vpw2_vpw2_lariat_2 (vpw2) | same-family | rebound lariat = running lariat; VPW2 base 'lariat' is a counter-move version, lariat 2 is the clean running lariat |
| 78 | Rapid Knee Lifts | koc2_body_knee_lift (koc2) | same-family | knee lift core; rope position stripped |
| 79 | Reverse Mat Slam 2 | vpw2_reverse_facebuster (vpw2) | same-family | reverse mat slam = reverse facebuster (face into the mat from behind); kneeling vs standing |
| 80 | Right Forearm Club | **GAP** | — | no forearm club in either game |
| 81 | Right Kick to Leg | vpw2_vpw2_low_kick (vpw2) | same-move | a kick to the leg IS a low kick |
| 82 | Ripcord Forearm Smash | **GAP** | — | no forearm smash in either game |
| 83 | Rope-Assisted Senton | vpw2_vpw2_senton (vpw2) | same-family | rope assist stripped; ground senton |
| 84 | Rope Assisted Stomp | vpw2_vpw2_stomping_2 (vpw2) | same-family | rope assist stripped; ground stomp |
| 85 | Rope Choke 3 | **GAP** | — | no rope-hung choke clip; nearest chokes are ground/corner, not rope-hung |
| 86 | Rope Clothesline | vpw2_vpw2_lariat_2 (vpw2) | same-family | clothesline = lariat; rope rebound = running lariat |
| 87 | Rope Hung Knee Lift 1 | koc2_body_knee_lift (koc2) | same-family | knee lift core; rope-hung position stripped |
| 88 | Running Powerslam 1 | vpw2_vpw2_powerslam (vpw2) | same-family | running variant previews with the base powerslam |
| 89 | Sami Zayn 1 | **GAP** | — | wrestler-specific taunt; no equivalent |
| 90 | Samoan Driver 1 | vpw2_vpw2_death_valley_driver (vpw2) | same-family | VERIFIED: Samoan Driver is a fireman's-carry driver (pull over the shoulder, sitout, opponent lands upper back/neck); Death Valley Driver is the nearest fireman's-carry driver — family, not the same move |
| 91 | Samoan Splash | koc2_pearl_harbor_splash (koc2) | same-family | Samoan Splash is a top-rope splash; Pearl Harbor Splash is KoC2's top-rope diving splash |
| 92 | Sheamus 2 | **GAP** | — | wrestler-specific taunt; no equivalent |
| 93 | Springboard Poison 'Rana | koc2_koc2_hurricanrana (koc2) | same-family | springboard poison rana is a hurricanrana variant; top-rope hurricanrana clip |
| 94 | Stone Cold 3 | **GAP** | — | wrestler-specific taunt; no equivalent |
| 95 | Strong Punch | vpw2_jaw_punch (vpw2) | same-family | strong punch = hard punch; jaw punch is the standing strong punch clip |
| 96 | Strong Style Stomp | koc2_corner_stomping (koc2) | same-family | corner stomp |
| 97 | Stump Puller Leg Snap | **GAP** | — | no stump puller in VPW2/KoC2; nearest leg locks are different holds |
| 98 | Stun Gun 3 | **GAP** | — | no stun gun clip; KoC2 'Stun Gun Peace Crusher' is a different move (Barton's finisher, apron category) |
| 99 | The Last Ride 1 | koc2_koc2_last_ride (koc2) | same-move | exact base name after stripping 'The' |
| 100 | Tidal Wave 1 | koc2_koc2_body_splash (koc2) | same-family | Tidal Wave is Typhoon's corner body avalanche; KoC2 corner body splash is the same corner-splash action |
| 101 | Top Rope Choke 3 | **GAP** | — | no top-rope/rope-hung choke clip |
| 102 | Top Rope Snapmare | koc2_koc2_snapmare (koc2) | same-family | top-rope variant previews with the base snapmare |
| 103 | Trouble In Paradise | koc2_high_roundhouse (koc2) | same-family | Trouble in Paradise is a jumping roundhouse kick; High Roundhouse is the closest roundhouse kick |
| 104 | Vader Bomb | koc2_pearl_harbor_splash (koc2) | same-family | Vader Bomb is a top-rope splash; Pearl Harbor Splash is KoC2's top-rope diving splash |
| 105 | Wake Up 19 | **GAP** | — | wrestler-specific taunt; no equivalent |
| 106 | Wake Up 20 | **GAP** | — | wrestler-specific taunt; no equivalent |
| 107 | Wake Up 36 | **GAP** | — | wrestler-specific taunt; no equivalent |
| 108 | Wake Up 37 | **GAP** | — | wrestler-specific taunt; no equivalent |
| 109 | Wake Up 38 | **GAP** | — | wrestler-specific taunt; no equivalent |
| 110 | Whiplash Neckbreaker 1 | vpw2_vpw2_neckbreaker (vpw2) | same-family | neckbreaker core; whiplash variant, corner position stripped |
| 111 | Wrecking Ball Dropkick 2 | koc2_koc2_dropkick (koc2) | same-family | wrecking ball dropkick is a dropkick variant; VPW2 dropkick is a dive-cat apron move, KoC2 dropkick is the standing strike |

## Synonym table (reviewable)

Each row: 2K26 name → index key(s) tried, in order → confidence. Notes marked VERIFIED were checked against a real source; the rest are standard wrestling terminology (same move, different name).

| 2K26 name | Clip key(s) | Conf | Why |
|---|---|---|---|
| 450 splash | `phoenix splash` | same-family | 450 splash = forward 450-degree top-rope splash; Phoenix Splash is the closest 450-style splash |
| achilles lock | `achilles hold` | same-move | Achilles lock = Achilles hold (ankle lock) |
| atomic drop | `manhattan drop` | same-family | atomic drop = Manhattan drop (opponent dropped tailbone-first onto the knee) |
| attitude adjustment | `death valley driver` | same-family | VERIFIED: the Attitude Adjustment is a fireman's-carry takeover (toss off the shoulders onto the back); Death Valley Driver is the same fireman's-carry driver family |
| austin elbow drop | `elbow drop` | same-move | Austin's elbow drop = elbow drop |
| axe handle | `double axe handle` | same-family | axe handle is the single-hand overhead chop; double axe handle is the closest axe-handle clip |
| back body drop | `backdrop` | same-move | back body drop = backdrop |
| back choke | `rear naked choke` | same-move | a back choke IS a rear naked choke |
| back elbow strike | `back elbow` | same-move | back elbow strike = back elbow |
| back kick | `spin kick` | same-family | back kick is a spinning back/heel kick; spin kick is the closest clip |
| back sledge | `double axe handle` | same-family | back sledge = double axe handle strike to the back |
| back sleeper | `sleeperhold` | same-family | sleeper applied from behind |
| back spinning wheel kick | `spin kick` | same-family | back spinning wheel kick = spin kick |
| back suplex | `backdrop` | same-move | back suplex = backdrop (the Japanese name for a back suplex) |
| backbreaker | `schmidt backbreaker`, `pendulum backbreaker`, `canadian backbreaker`, `argentine backbreaker` | same-family | no bare 'backbreaker' clip exists in either game; nearest named backbreaker variant in a compatible category |
| belly stomp | `stomping` | same-family | belly stomp = stomp on a downed opponent |
| big splash | `body splash` | same-family | big splash = body splash |
| bionic elbow | `elbow smash` | same-family | bionic elbow is a running/jumping elbow smash |
| body avalanche | `body splash` | same-family | body avalanche = corner body splash |
| book end | `uranage` | same-move | Book End is Booker T's side slam = uranage |
| boss man slam | `uranage` | same-family | Boss Man Slam is a spinning side slam; uranage is the side slam |
| choke toss | `chokeslam` | same-family | choke toss = choke + throw; chokeslam is the closest choke throw |
| chop block | `low kick` | same-family | chop block is a kick/block to the leg; low kick is the closest leg kick |
| clothesline | `lariat` | same-move | clothesline = lariat |
| clubbing chest strike | `club to chest` | same-family | same named action; the VPW2 clip is the apron version |
| corner choke | `foot choke` | same-family | corner choke = choke applied in the corner; VPW2 foot choke is the corner choke clip |
| crippler crossface | `crossface of jado` | same-family | Crippler Crossface is a crossface; Crossface of JADO is the crossface clip |
| cross arm lock | `cross armbar` | same-move | cross arm lock = cross armbar |
| cross body | `flying body attack` | same-family | crossbody is a flying body attack (jump onto the opponent, body-first, arms crossed) |
| crossbody | `flying body attack` | same-family | crossbody is a flying body attack (jump onto the opponent, body-first, arms crossed) |
| crossface | `crossface of jado` | same-family | crossface; Crossface of JADO is the crossface clip |
| cutter | `diamond cutter` | same-family | cutter = Diamond Cutter |
| diving body splash | `pearl harbor splash` | same-family | diving body splash = top-rope splash; Pearl Harbor Splash is KoC2's top-rope diving splash |
| diving lariat | `flying lariat` | same-family | diving lariat = flying lariat |
| diving moonsault | `moonsault press` | same-move | a diving moonsault IS a moonsault press |
| diving senton bomb | `diving senton` | same-move | diving senton bomb = diving senton |
| elbow strike | `elbow smash` | same-family | elbow strike = elbow smash |
| exploder suplex | `exploder` | same-move | the Exploder IS a suplex; Japanese games call it just 'Exploder' |
| f u | `death valley driver` | same-family | the F-U was Cena's name for the Attitude Adjustment = fireman's-carry takeover |
| facebreaker | `jawbreaker` | same-family | facebreaker drives the face into the attacker's body; jawbreaker is the closest face/jaw impact clip |
| fireman s carry takeover | `death valley driver` | same-family | fireman's-carry takeover = Death Valley Driver family |
| forehead bite | `bite` | same-family | forehead bite = bite |
| front neck lock | `front choke` | same-family | front neck hold; front choke is the closest front neck hold |
| frying pan chop | `brain chop` | same-family | frying pan chop is a flat-hand chop to the head; brain chop is the closest chop |
| gorilla press | `gorilla slam` | same-family | gorilla press lift + drop = gorilla slam |
| half half suplex | `half nelson suplex` | same-family | half & half suplex = half nelson suplex |
| head kick | `high kick` | same-family | a head kick IS a high kick |
| head scissor | `hurricanrana`, `huracanrana` | same-family | head scissors takedown = hurricanrana |
| head scissors | `hurricanrana`, `huracanrana` | same-family | head scissors takedown = hurricanrana |
| headbutt to the gut | `stomach headbutt` | same-move | headbutt to the gut = stomach headbutt |
| headscissor | `hurricanrana`, `huracanrana` | same-family | head scissors takedown = hurricanrana |
| headscissors | `hurricanrana`, `huracanrana` | same-family | headscissors takedown = hurricanrana |
| heel kick | `high kick` | same-family | heel kick is a high kick variant; no dedicated heel-kick clip |
| hook punch | `jaw punch` | same-family | hook punch; jaw punch is the standing punch clip |
| hurricanrana | `huracanrana` | same-move | spelling variant; the standing hurricanrana (the 'hurricanrana' key is the top-rope dive version) |
| jumping cutter | `diamond cutter` | same-family | jumping cutter = Diamond Cutter |
| jumping knee | `jumping knee attack` | same-family | jumping knee = jumping knee attack |
| jumping knee drop | `jumping double kneedrop` | same-family | jumping knee drop; closest clip is the jumping double kneedrop |
| jumping knee strike | `jumping knee attack` | same-family | VPW2's jumping knee strike has no bank clip; jumping knee attack is the usable jumping-knee clip |
| kane diving lariat | `flying lariat` | same-family | diving lariat = flying lariat |
| kick to leg | `low kick` | same-move | a kick to the leg IS a low kick |
| kinshasa | `busaiku knee` | same-family | VERIFIED: Nakamura's KoC2 moveset (2004, pre-Boma Ye) has no Boma Ye/Kinshasa; Busaiku Knee is KENTA's running knee strike to the face — the same technique |
| knee drop | `jumping double kneedrop` | same-family | knee drop onto a downed opponent; closest clip is the jumping double kneedrop |
| knee lift | `knee lift`, `body knee lift` | same-family | knee lift |
| knee lifts | `knee lift`, `body knee lift` | same-family | knee lifts |
| knee strikes | `body grab knee strikes` | same-family | knee strikes from a tie-up/grab |
| landslide | `death valley driver` | same-family | VERIFIED: Landslide IS a Samoan driver (Nakamura's former finisher); Death Valley Driver is the nearest fireman's-carry driver — family, not the same move |
| left hook | `hook` | same-move | a left hook IS a hook |
| leg stomp | `stomping` | same-family | leg stomp = stomp on a downed opponent |
| liontamer | `boston crab` | same-family | the Liontamer is Jericho's Boston crab variant |
| lo down | `diving legdrop` | same-move | VERIFIED: Lo Down is D'Lo Brown's top-rope legdrop finisher (occupies a finisher slot in 2K26 movesets) |
| lo down leg drop | `diving legdrop` | same-move | Lo Down leg drop = diving legdrop |
| low down | `diving legdrop` | same-move | Low Down is No Mercy's spelling of D'Lo Brown's Lo Down = diving legdrop |
| military press drop | `gorilla slam` | same-family | gorilla slam = press overhead + slam; military press drop = press + drop |
| military press slam | `gorilla slam` | same-family | gorilla slam = press overhead + slam |
| minoru special | `minoru special ii`, `minoru special i` | same-move | Minoru Special 2 = Minoru Special II (KoC2 uses roman numerals) |
| moonsault | `moonsault press` | same-move | moonsault = moonsault press |
| overhand punch | `jaw punch` | same-family | overhand punch; jaw punch is the standing punch clip |
| poison rana | `hurricanrana`, `huracanrana` | same-family | poison rana is a hurricanrana variant |
| psych out rebound lariat | `lariat` | same-family | rebound lariat = running lariat |
| punch | `jaw punch` | same-family | generic punch; jaw punch is the standing punch clip |
| rana | `hurricanrana`, `huracanrana` | same-family | 'rana = hurricanrana |
| rear ankle lock | `ankle lock` | same-family | ankle lock from behind |
| reverse ankle lock | `ankle lock` | same-family | reverse ankle lock; ankle lock is the closest ankle-lock clip |
| reverse anklelock | `ankle lock` | same-family | reverse ankle lock; ankle lock is the closest ankle-lock clip |
| reverse mat slam | `reverse facebuster` | same-family | reverse mat slam = reverse facebuster (face into the mat from behind) |
| right hook | `hook` | same-move | a right hook IS a hook |
| rko | `diamond cutter` | same-family | RKO is a jumping cutter; Diamond Cutter is THE cutter |
| rock bottom | `uranage` | same-move | Rock Bottom is a side slam; uranage is the Japanese name for a side slam |
| roundhouse | `high roundhouse`, `high kick` | same-family | roundhouse kick; High Roundhouse is the roundhouse kick clip |
| roundhouse kick | `high roundhouse`, `high kick` | same-family | roundhouse kick; High Roundhouse is the roundhouse kick clip |
| russian sweep | `russian leg sweep` | same-move | Russian sweep = Russian legsweep |
| samoan driver | `death valley driver` | same-family | VERIFIED: Samoan Driver is a fireman's-carry driver (pull over the shoulder, sitout, opponent lands upper back/neck); Death Valley Driver is the nearest fireman's-carry driver (tosses forward off the shoulders) — family, not the same move |
| samoan drop | `top rope samoan drop` | same-family | only Samoan Drop clip in either game is VPW2's top-rope variant; the standing drop previews with it |
| samoan splash | `pearl harbor splash` | same-family | Samoan Splash is a top-rope splash; Pearl Harbor Splash is KoC2's top-rope diving splash |
| senton bomb | `diving senton` | same-move | senton bomb = diving senton |
| senton splash | `senton` | same-family | senton splash = senton |
| short kick | `low kick` | same-family | short kick is a short low kick |
| shoulder block | `shoulder tackle` | same-family | shoulder block = shoulder tackle |
| shoulder thrust | `shoulder tackle` | same-family | shoulder thrust = shoulder tackle |
| side ankle lock | `ankle lock` | same-family | ankle lock from the side |
| side anklelock | `ankle lock` | same-family | ankle lock from the side |
| side headlock | `headlock` | same-family | side headlock = headlock |
| side slam | `uranage` | same-move | side slam = uranage |
| sidewalk slam | `uranage` | same-family | sidewalk slam is a one-armed side slam; uranage is the closest side-slam clip |
| sky high | `liger bomb` | same-family | VERIFIED: Sky High is D'Lo Brown's Rydeen Bomb — a high-lifting sitout powerbomb/spinebuster; Liger Bomb is a sitout powerbomb |
| sledge | `double axe handle` | same-family | sledge = double axe handle strike |
| spinning heel kick | `high kick` | same-family | spinning heel kick is a high kick variant |
| spinning wheel kick | `spin kick` | same-family | spinning wheel kick = spin kick |
| stone cold stunner | `sc stunner` | same-move | SC Stunner is the Stone Cold Stunner |
| strong punch | `jaw punch` | same-family | strong punch = hard punch; jaw punch is the standing strong punch clip |
| stunner | `sc stunner` | same-move | SC Stunner is the Stone Cold Stunner |
| tidal wave | `body splash` | same-family | Tidal Wave is Typhoon's corner body avalanche; KoC2 corner body splash is the same corner-splash action |
| trouble in paradise | `high roundhouse` | same-family | Trouble in Paradise is a jumping roundhouse kick; High Roundhouse is the closest roundhouse kick |
| twist of fate | `diamond cutter` | same-family | Twist of Fate is a front-facelock cutter; Diamond Cutter is the closest cutter |
| two handed chokeslam | `chokeslam` | same-move | a two-handed chokeslam IS a chokeslam |
| undertaker punch | `jaw punch` | same-family | Undertaker's big punch; jaw punch is the standing punch clip |
| vader bomb | `pearl harbor splash` | same-family | Vader Bomb is a top-rope splash; Pearl Harbor Splash is KoC2's top-rope diving splash |
| walls of jericho | `boston crab` | same-move | the Walls of Jericho IS a Boston crab (elevated) |
| whiplash neckbreaker | `neckbreaker` | same-family | whiplash neckbreaker is a neckbreaker variant |
| wrecking ball dropkick | `dropkick` | same-family | wrecking ball dropkick is a dropkick variant |

### Synonym GAP verdicts (no equivalent exists)

| 2K26 name | Why there is no equivalent |
|---|---|
| 1 d | Dudleys' 1-D (flapjack/cutter combo); no equivalent |
| 1916 | named move with no VPW2/KoC2 equivalent |
| 619 | Rey Mysterio's rope signature; no equivalent |
| alley oop | no alley oop in VPW2/KoC2 |
| argentine knee strike | no argentine knee strike; argentine moves in both games are rack throws |
| arm crusher | no ground arm-strike equivalent; KoC2 Leg Hook Arm Crusher is a submission hold, not a strike |
| arm drag | no arm drag in either game's mapped library (VPW2/KoC2 pool has no arm-drag clip; it may exist in the unreferenced VPW2 bank clips — follow-up, not mapped here) |
| avalanche shove | no shove in either game |
| back stabber | no backstabber in VPW2/KoC2 |
| back superplex | no back superplex clip; the standard superplex is front-facing (orientation mismatch) |
| bronco buster | no bronco buster in VPW2/KoC2 |
| decapitator | rope-leaning neck attack (2K support lists it under Ropes/Leaning); no rope-leaning neckbreaker clip |
| drop toe hold | no drop toe hold in VPW2/KoC2 |
| elbow drop knee crusher | two-part combo (elbow drop + knee crusher); no combo equivalent |
| flatliner | no flatliner in VPW2/KoC2 |
| gory special | no Gory special in VPW2/KoC2 |
| great muta | VPW2 Great Muta taunt has no bank clip; no KoC2 equivalent |
| inverted powerslam | VPW2 powerslam is a front grapple; no inverted/back powerslam clip |
| inverted suplex | no inverted suplex; VPW2 suplex is a standing front grapple |
| leg drop guillotine | guillotine leg drop on a rope-hung opponent; no rope-hung leg drop clip |
| leg toss | no leg toss in VPW2/KoC2; mechanics unclear from the name alone |
| muta lock | VERIFIED: the Muta Lock is an inverted-STF bridge hold (legs crossed, bridge back, facelock) — not figure-four; no equivalent in VPW2/KoC2 (STF is a different hold) |
| reverse armbar | no reverse armbar; a plain armbar is a different hold |
| rope choke | no rope-hung choke clip; nearest chokes are ground/corner, not rope-hung |
| russian neck drop | Russian neck drop lands the opponent neck-first; the legsweep clip would show a different landing |
| shove | no shove in either game |
| snapmare driver | snapmare + driver combo; a snapmare clip would show only half the move |
| stump puller | no stump puller in VPW2/KoC2; nearest leg locks are different holds |
| stun gun | no stun gun clip; KoC2 'Stun Gun Peace Crusher' is a different move (Barton's finisher, apron category) |
| thesz press | no Thesz press in VPW2/KoC2 |
| top rope choke | no top-rope/rope-hung choke clip |

### Strip lists used by the family stage

**Leading modifiers stripped** (repeatable, longest core tried first): `top rope`, `middle rope`, `second rope`, `2nd rope`, `rope assisted`, `rope hung`, `apron hung`, `diving`, `avalanche`, `springboard`, `slingshot`, `running`, `jumping`, `jump`, `super`, `flying`, `corner`, `standing`, `kneeling`, `delayed`, `snap`, `suicide`, `rebound`, `basement`, `front`, `short arm`, `pull back`, `butterfly`, `capture`, `swinging`, `freefall`, `glorious`, `right`, `left`, `wrist clutch`, `lift`, `lifting`, `spinning`, `rolling`, `tornado`, `corkscrew`, `roundhouse`, `tie up`, `sumo`, `overhead`, `apron`, `release`, `hammerlock`, `deadlift`, `twisting`, `sliding`, `low angle`, `low altitude`, `catapult`, `seated`, `high dive`, `cornered`, `road dogg`, `round`, `low`, `spin out`, `spin`, `extended`, `headlock`, `crucifix`, `sit out`, `sitout`, `elevated`, `falling`, `handstand`.

**NOT stripped, deliberately** — they change the move, its orientation, or its performer count: `back`, `inverted`, `reverse`, `double`, `assisted`.

**Trailing phrases stripped**: `to the outside`, `to outside`, `with slide`, `to the gut`, `to the head`, `to the back`, `to the leg`, `to the arm`, `to the chest`, `to the knee`, `to arm`, `to leg`, `to head`, `to back`, `to chest`, `to gut`, `to knee`, `from ring`, `onto announce table`.

**Trailing suffixes stripped**: `hold`, `pin`, `cover`, `slam`, `drop`, `takedown`.

**Environment prefixes stripped** (backstage/ringside — clip shows the in-ring version): `reach`, `trench`, `barricade`, `beam grapple`.

## Gap analysis — 2K26 (6,369 gaps)

Most gaps are structural, not missing knowledge: taunts, reversals, combos, situational and match-type moves have no VPW2/KoC2 equivalent by nature. The full gap list (every move + reason) is in `k26-equivalence.json` under `gaps`.

### Gap reasons, ranked

| Reason | Count |
|---|---|
| taunt — no matching taunt clip in vpw2/koc2 | 1073 |
| reversal entry — no standalone move to preview | 426 |
| combo move (two moves chained) — no combo equivalent | 208 |
| situational vs-environment move — no standalone clip | 176 |
| situational sync move — no standalone clip | 88 |
| system entry (idle/entrance/get-up/comeback/reversal) — no preview clip | 83 |
| entrance/victory pose or idle stance — not a move | 60 |
| stereo double-team move (two attackers at once) — no stereo clip | 51 |
| weapon move — no weapon moves in VPW2/KoC2 | 51 |
| casket-match move — no equivalent in VPW2/KoC2 | 49 |
| chain-wrestling sequence — not a standalone move | 48 |
| wrestler-specific taunt — no equivalent | 36 |
| miss variant (whiffed move) — no clip | 27 |
| inferno-match move — no equivalent in VPW2/KoC2 | 21 |
| ambulance-match move — no equivalent in VPW2/KoC2 | 20 |
| no VPW2/KoC2 equivalent — no name, synonym or family match for 'forearm smash' | 14 |
| combination (multiple strikes chained) — no combo equivalent | 11 |
| wrestler-specific taunt; no equivalent | 11 |
| no arm drag in either game's mapped library (VPW2/KoC2 pool has no arm-drag clip; it may exist in the unreferenced VPW2 bank clips — follow-up, not mapped here) | 10 |
| name matches 'gutwrench suplex' but the clip(s) have no bank clip / no motions / are setup anims | 10 |
| no VPW2/KoC2 equivalent — no name, synonym or family match for 'chelsea green' | 9 |
| no flatliner in VPW2/KoC2 | 9 |
| no VPW2/KoC2 equivalent — no name, synonym or family match for 'take a swing' | 8 |
| no VPW2/KoC2 equivalent — core 'trapped punch' (from 'corner trapped punches') has no match | 7 |
| no VPW2/KoC2 equivalent — no name, synonym or family match for 'crouching' | 7 |
| no drop toe hold in VPW2/KoC2 | 7 |
| no VPW2/KoC2 equivalent — no name, synonym or family match for 'inamura' | 7 |
| positioning entry — not a move | 7 |
| no VPW2/KoC2 equivalent — no name, synonym or family match for 'samoan werewolf' | 7 |
| no VPW2/KoC2 equivalent — no name, synonym or family match for 'shotgun dropkick' | 7 |
| no VPW2/KoC2 equivalent — core 'knee strike' (from 'running knee strike') has no match | 6 |
| no VPW2/KoC2 equivalent — no name, synonym or family match for 'sharpshooter' | 6 |
| no VPW2/KoC2 equivalent — no name, synonym or family match for 'torture rack' | 6 |
| no VPW2/KoC2 equivalent — no name, synonym or family match for 'backdrop suplex' | 6 |
| no VPW2/KoC2 equivalent — no name, synonym or family match for 'flammer' | 6 |
| no VPW2/KoC2 equivalent — no name, synonym or family match for 'joe hendry' | 6 |
| no VPW2/KoC2 equivalent — core 'arm clothesline' (from 'left arm clothesline') has no match | 6 |
| no VPW2/KoC2 equivalent — no name, synonym or family match for 'milan miracle' | 6 |
| no VPW2/KoC2 equivalent — core 'forearm smash' (from 'running forearm smash') has no match | 6 |
| no VPW2/KoC2 equivalent — core 'meteora' (from 'running meteora') has no match | 6 |

### Notable honest gaps (worth knowing, not fixable from VPW2/KoC2)

- **Arm drag (10+ moves)** — NO arm drag exists in either game's mapped library (VPW2/KoC2 pools have no arm-drag clip; KoC2 'giant arm whip' is a whip, not a drag). Follow-up: the arm drag may exist in the unreferenced VPW2 bank clips or the full VPW2 move list, but it is not addressable via the maps — flagged, not faked.
- **Forearm smash / forearm club (14+)** — no forearm smash or club in either index (only KoC2 flying forearm + forearm rake).
- **Gutwrench suplex (10)** — the name exists in both games but every clip is unusable (no bank clip / no motions / setup anim).
- **Stunner variants** — only 'SC Stunner' exists; other stunner names gap.
- **Inverted DDT / inverted suplex / inverted powerslam** — 'inverted' is never stripped; no inverted variants exist in either game.
- **Gory Special, Flatliner, Thesz Press, 619, 1-D, 1916** — named moves with no VPW2/KoC2 equivalent.
- **Russian Neck Drop** — deliberately NOT synonymed to the Russian legsweep: the neck landing is the move's identity.
- **Taunts (1,123)** — wrestler-specific taunts and signature poses; only 2 taunts matched (exact-name taunt clips).
- **Combos (208) + combinations (11)** — two moves chained; no combo equivalents.
- **Reversals (426)** — reversal entries, not standalone moves.
- **vs-environment (176) + sync (88) + inferno (21) + ambulance (20) + casket (49) + weapon (51) + stereo double-team (51) + chain wrestling (48)** — situational or match-type moves with no standalone clip.

## Gap analysis — No Mercy (781 gaps)

| Reason | Count |
|---|---|
| taunt — no matching taunt clip in vpw2 | 145 |
| system entry (idle/entrance/get-up/comeback/reversal) — no preview clip | 77 |
| synonym target 'spin kick' has no usable clip in a compatible category | 14 |
| name matches 'dropkick' but the clip categories (dive/springboard) are incompatible with strike_stand | 9 |
| synonym target 'body splash' has no usable clip in a compatible category | 5 |
| no VPW2/KoC2 equivalent — no name, synonym or family match for 'slap' | 5 |
| reversal entry — no standalone move to preview | 4 |
| synonym target 'elbow smash' has no usable clip in a compatible category | 4 |
| synonym target 'hurricanrana/huracanrana' has no usable clip in a compatible category | 4 |
| name matches 'body splash' but the clip(s) have no bank clip / no motions / are setup anims | 4 |
| no VPW2/KoC2 equivalent — no name, synonym or family match for 'thump' | 4 |
| combination (multiple strikes chained) — no combo equivalent | 4 |
| no VPW2/KoC2 equivalent — no name, synonym or family match for 'back flip splash' | 3 |
| name matches 'body press' but the clip(s) have no bank clip / no motions / are setup anims | 3 |
| no VPW2/KoC2 equivalent — no name, synonym or family match for 'buchanan stomp' | 3 |
| no VPW2/KoC2 equivalent — no name, synonym or family match for 'cocky kick' | 3 |
| no VPW2/KoC2 equivalent — no name, synonym or family match for 'eastern stretch' | 3 |
| no VPW2/KoC2 equivalent — no name, synonym or family match for 'empty' | 3 |
| no VPW2/KoC2 equivalent — no name, synonym or family match for 'hard headbutt' | 3 |
| no VPW2/KoC2 equivalent — no name, synonym or family match for 'head butt' | 3 |
| no VPW2/KoC2 equivalent — no name, synonym or family match for 'knee strike' | 3 |
| name matches 'elbow attack' but the clip categories (dive) are incompatible with strike_run | 3 |
| no VPW2/KoC2 equivalent — core 'headbutt' (from 'falling headbutt') has no match | 3 |
| no VPW2/KoC2 equivalent — no name, synonym or family match for 'forearm smash' | 3 |
| no VPW2/KoC2 equivalent — no name, synonym or family match for 'yakuza kick' | 3 |

Notable nm gaps: taunts (145) and system entries (77) are structural. VPW2-only holes: 'slap' and 'spin kick' are KoC2-only; VPW2's body splash and throat chop have no bank clip; VPW2's dropkick is a dive-cat apron move, so standing nm dropkicks gap; VPW2 has no hurricanrana, so head-scissor takedowns gap.

## KoC Red + WK2 check (15/17 matched)

| Move | Clip | Conf | Note |
|---|---|---|---|
| Back Choke | vpw2_vpw2_rear_naked_choke (vpw2) | same-move | a back choke IS a rear naked choke |
| Back Sleeper | vpw2_sleeperhold_2 (vpw2) | same-family | sleeper applied from behind |
| Cross Arm Lock | vpw2_vpw2_cross_armbar (vpw2) | same-move | cross arm lock = cross armbar |
| Front Neck Lock | koc2_front_choke (koc2) | same-family | front neck hold; front choke is the closest front neck hold |
| KoC Red Palm Strike | koc2_koc2_palm_strike (koc2) | exact-name | exact name match |
| KoC Red Right Hook | koc2_hook (koc2) | same-move | a right hook IS a hook |
| Punch and Knee Combination | **GAP** | — | combination (multiple strikes chained) — no combo equivalent |
| Rear Ankle Lock | vpw2_vpw2_ankle_lock (vpw2) | same-family | ankle lock from behind |
| Reverse Anklelock | vpw2_vpw2_ankle_lock (vpw2) | same-family | reverse ankle lock; ankle lock is the closest ankle-lock clip |
| Right Uppercut | vpw2_vpw2_uppercut (vpw2) | same-family | variant previews with its base move (stripped: right) |
| Side Ankle Lock | vpw2_vpw2_ankle_lock (vpw2) | same-family | ankle lock from the side |
| Side Anklelock | vpw2_vpw2_ankle_lock (vpw2) | same-family | ankle lock from the side |
| Uppercut Combination | **GAP** | — | combination (multiple strikes chained) — no combo equivalent |
| Minoru Special 2 | koc2_minoru_special_ii (koc2) | same-move | Minoru Special 2 = Minoru Special II (KoC2 uses roman numerals) |
| Palm-strikes | koc2_koc2_palm_strike (koc2) | same-family | variant previews with its base move (stripped: plural) |
| WK2 Choke Sleeper | koc2_koc2_choke_sleeper (koc2) | exact-name | exact name match |
| Wrist Clutch Fisherman Buster | vpw2_vpw2_fisherman_buster (vpw2) | same-family | variant previews with its base move (stripped: wrist clutch) |

## Files

- `k26-equivalence.json` — every 2K26 move: `mapped` (clip_move_id, source, confidence, note, clip_cat) and `gaps` (move_id, name, cat, reason).
- `nm-equivalence.json` — same shape for the 1,255 No Mercy moves (VPW2-only).
- `kocred-wk2-check.json` — the 13 KoC Red + 4 WK2 moves with match or gap reason.
- `equivalence-counts.json` — the headline numbers in machine-readable form.
- `build_equivalence.py` — the builder. Re-run it to regenerate all four outputs; the synonym table, pin overrides, strip lists and gap rules all live in it.

## Verification notes

- Kinshasa: Nakamura IS in KoC2 (rosterdb id 11) but his 2004 moveset has no Boma Ye/Kinshasa (he adopted it ~2009); his special is 'Shining Triangle'. Busaiku Knee is KENTA's running knee strike to the face — the same technique. Verified via the KoC2 roster DB.
- Sky High: verified via the prowrestling fandom Powerbomb page — D'Lo Brown's Sky High is a Rydeen Bomb (high-lifting sitout powerbomb/spinebuster).
- Samoan Driver / Landslide: verified via Wikipedia's 'Professional wrestling throws' — Samoan Driver is a fireman's-carry driver; Landslide IS a Samoan driver (Nakamura's former finisher). Samoan Drop is a different move (fall backward).
- Muta Lock: verified via fandom/WhatCulture/411mania — an inverted-STF bridge hold, NOT figure-four as the task suggested. No equivalent in VPW2/KoC2 → gap.
- Lo Down: verified — occupies a finisher slot in 2K26 moveset files; D'Lo Brown's top-rope legdrop finisher.
- Attitude Adjustment: Wikipedia's fireman's-carry-takeover section explicitly names Cena's Attitude Adjustment as a fireman's-carry takeover.
- Tidal Wave: Tidal Wave 2 is a double-team move; Typhoon's Tidal Wave is a corner body avalanche → corner body splash (family).
- The VPW2↔KoC2 side-by-side doc lived at `~/workspace/koc2-vpw2-moveside/side-by-side.md` (741 shared moves), not at the path in the task — its family-matching philosophy (variant-level differences are NOT matched) was followed here.
