# K2 — 2K Move Library: IK / Positioning / Reaction Coverage

**Lane:** moves-k2 (2K move library) · **Date:** 2026-11-19 · **Branch:** `muse/k2-2k-move-study` · **PR:** [#142](https://github.com/mhvnsnt/Bannon/pull/142)
**Measured against:** the 175-move Bannon DataTable (`unreal/Content/Bannon/Data/DT_BannonMoves_2K.json` on Bannon main; 181 rows minus 6 Position rows).
**Per-move files:** `assets/moves/ik/2k/<move_id>.json` (175 files, 5.6 MB) on the branch.

Mars's directive (2026-11-19 ~18:13): study all the wrestling moves from all the games to get the IK, positioning, and reaction right — deliverer AND receiver, every move — so Bannon's animations are built from real commercial game data instead of hand-tooled guesses. His words: "a lot of hand tooling and guessing and amateur b******* went into this game that using real commercial game stuff is going to fix."

## Headline counts

| Coverage | Count | Meaning |
|---|---|---|
| **FULL** | **3** | Complete data for the move's nature: solo taunts — attacker IK complete; positioning/reaction N/A (no receiver exists). |
| **PARTIAL** | **138** | Attacker + receiver IK and receiver reaction present; attacker↔receiver relative **positioning unavailable** (root motion undecoded — see the blocker below). |
| **GAP** | **34** | No defensible 2K19 mapping. No clip data was invented. |
| **Total** | **175** | |

141 of 175 moves (81%) now have real 2K19 clip data. Every PARTIAL file carries paired attacker+receiver FK (22-bone lean skeleton, sampled keyframes, joint-angle series, fall/reaction metrics) from the actual YANM clips.

## The one big finding: most DT moves ARE standard moves under flavor names

Passes 1–3 (name matching) found 56 matches. The fourth pass — matching on the DT **EngineKey** — found 61 more, and a fifth gap re-adjudication found 25 more. The DT is full of Bannon-original flavor names (Verdict / Judgment / Comet / Saturn / Reckoning / Halo / Liturgy families) whose engine keys name the real move: `REAR_SUPLEX` is the german suplex family, `VERTICAL_SUPLEX` is the Suplex family, `CROSS_POWERBOMB` is the crucifix powerbomb, `SHOOTING_STAR` is the Shooting Star Press, `PHOENIX` is the Phoenix Splash, `SWANTON` is the Swanton Bomb, `FOURFIFTY` is the 450 Splash, `T_BONE` is the T-Bone Suplex, `SPIRAL_TAP` is the corkscrew splash, `BRIDGING_CHINLOCK` is the chin lock (the bridge is in the clip — attacker ends arched back 147°). The engine key has been reliable throughout; where it conflicted with the display name (`moonsault_verdict`: name says Moonsault, key says Swanton), the key won and the conflict is flagged in the file.

## Coverage definitions

- **FULL** — all data the move's nature requires. Only the 3 solo taunts qualify: attacker IK is complete, and positioning/reaction are N/A because no receiver exists.
- **PARTIAL** — paired attacker+receiver IK + receiver reaction present; positioning absent (see blocker). This is the ceiling for every paired move until root motion is decoded.
- **GAP** — no defensible mapping to a 2K19 motion, or the matched motion has no clips present locally. Each gap file records the specific reason, the nearest 2K19 motions (fuzzy score), and a review candidate where one exists.

## The positioning blocker (why nothing paired is FULL)

Attacker↔receiver relative **translation** over time is NOT recoverable from 2K19 clips this lane:

- `J_Hips` Part B (root motion) remains undecoded (W4 open item; P1 suplex clip: 62 records, i16 values jumping by thousands between adjacent records; P2's J_Hips Part B is absent entirely).
- The `0DAECC2D` Part A values are tiny (range about −13..+10, first≈last≈0) — NOT a position trajectory.
- `Ch_rotation` Part A is real but tiny (±few units).

What exists instead, and is recorded in every PARTIAL file: facing yaw per performer (and their difference at 0/25/50/75/100%), plus the raw param event tables (0006/0007/0008) whose first columns are frame-like and SHARED between the two performers (candidate sync/impact frames; semantics unverified, recorded raw only). Falls are measured by spine inclination + head height relative to the hips, not by descent (hips height is constant without root motion). **Decoding J_Hips Part B is the single unlock that would move all 138 PARTIAL moves to FULL.**

## How the 2K19 motions were identified (the key)

The local moves pack's param files name every motion: `.../<NN>_param/<hash>/<HEXID>/<SUBDIR>/0000.bin` is a text file with lines `1, 0, 0, 1, <motion_id>, <variant>, <role>, <seq>, <id><letter><variant>.yma, <name>, <take>`. Motion ID = the hex ID as a decimal (category×1000 + offset, e.g. 0x3E80 = 16000, cat 16). Roles: 0 = attacker, 1 = receiver, 2/3 = third/fourth performers, plus rare special roles. The YANM filename formula (variant + role as raw digit strings zero-padded to 4) verifies 18,541/18,764 param-described clips present locally (98.8%). Final inventory: 18,764 rows, 4,867 named motions, 3,707 with at least one complete (variant, role0+role1) pair.

Variant numbers are **phase codes**, not just alternates: grapples 0/1/2/3/80 (0 = application, higher = holds/releases); dives 30/35/40/45/50/130/140/150s (30 = flight, 50 = impact); strikes 10/90; submissions 0/1/2/4/6/7/10/11/12. The variant-arc scan (start/end/max inclination per primary × real-pair variant) confirmed the lowest-variant rule almost everywhere — with 7 overrides where the lowest variant was a phase fragment, not the move (see below).

## Matching passes

1. **Direct fuzzy name match** (number-stripped, case/punctuation-insensitive): 48 moves.
2. **AKI/No Mercy chain** (via M2's verified link report): `core_stunner` → NM "Stone Cold Stunner" → 2K19 Stone Cold Stunner 1/2; `gore` → NM "Spear" → 2K19 Spear motions. Both High confidence, corroborated by the DT rows' own descriptions. (Gore IS a spear — 2K19 has only a Gore MISS motion.)
3. **Third pass** (6 accepts): session-label matches (`backslide_pin`, `rebound_spinebuster`), abbreviation (`deadlift_german`), hold-suffix base forms (`camel_clutch_hold`, `dragon_sleeper_hold` — 2K19 has only the base form, unlike NM which has both), `small_package` (weakest accept, flagged low-confidence).
4. **Fourth pass — engine key + flavor rename** (61 moves): Rule E (DT EngineKey = a 2K19 motion name, via suffix matching, plus 4 manual prefix cases the script missed: KIMURA→Kimura Lock, ARM_TRIANGLE→Anaconda Vise, SHOOTING_STAR→Shooting Star Press, T_BONE→T-Bone Suplex) and Rule F (DT DisplayName contains a 2K19 motion name as a contiguous word-substring). Includes the 3 solo taunts (see below).
5. **Fifth pass — gap re-adjudication** (25 moves): re-examined all 59 remaining gaps against the nearest-miss data and the motion index. Found real matches the earlier passes missed: `leap_of_faith` (engine key SWANTON → Swanton Bomb, superseding the pass-1 name match to 45/B046 whose 0/17 clips are present locally), the SHOOTING_STAR/PHOENIX/FOURFIFTY prefix-key moves (`broken_halo`, `starfall_press`, `phoenix_comet`, `solar_flare`, `apron_450`, `full_rotation`), `half_crab_lock` (a half crab IS a single-leg Boston Crab), `sliding_dropkick` (a baseball dropkick IS a sliding dropkick), `sleeper_clamp`/`silent_sleeper` (Sleeper Hold family), `scorpion_clamp` (Scorpion Deathlock), `schoolboy_roll_up` (School Boy), `spinout_power_bomb_pin` (Spin-Out Powerbomb, pin unconfirmed — flagged).

## Primary selection rules (R0–R5 + R1b)

Applied identically in all passes. **R0:** candidates need ≥1 complete REAL pair present (both clips >1 frame — 1-frame = pose, 0-frame = undecodable). **R1b:** drop candidates whose primary-pair clips carry a special-spot take (word-boundary OMG/HIAC/THRU_/MISS/COMBO). **R1:** take-name semantic match (take must add NEW words beyond the motion name AND be covered by DT EngineKey/Description words — only `suplex` → 50/C520 "Suplex 7", take "Vertical Suplex", fired). **R2b/R2c:** deprioritize non-ASCII names and underscore session-label names. **Category sanity:** keep rank<99 if any exist. **R3:** unnumbered over numbered. **R2:** category matches DT context (CAT_PREF table). **R4:** most real pairs, then most clips. **R5:** tie → lowest (category, hexid) + AMBIGUOUS flag. Primary pair variant = lowest real pair, with overrides below.

**Variant overrides (7):** `running_big_boot` 0→10 (var 0 starts 75° bent, ends inverted — never upright); `frog_splash` 9→10 (var 9 is the static post-splash cover pose); `springboard_bulldog` 30→50 (var 30 is flight-phase only); `gravity_s_debt` 9→10 (same motion as frog_splash, same finding); `corkscrew_comet` 30→50 and `corkscrew_splash`/`spiral_verdict` 30→130 (var 30 is flight-phase-only — attacker near-static horizontal, receiver already down; the override variants show the full rotation and the receiver falling). The distinguishing test: a near-static attacker arc (range ≤13°) = flight-only; a large range (47–93°) = the complete move.

**Selection subtleties worth knowing:**
- The German Suplex family splits into **bridging** (51-series: C778/C779/C784, end ~150–175°) and **releasing** (50-series: C3B2/C408/C6E1, end standing ~22–31°). `german_suplex_pin`/`multiple_german_suplex`/`rear_skyfall` share the bridging C779; `reverse_suplex` uses the releasing C6E1 by explicit override (flagged for review).
- `spear` and `gore` share 42/A448 "Spear" var 10 (correct — Gore IS a spear). `ddt`/`lifting_ddt`/`spike_verdict` share 50/C389 "DDT"; `frog_splash`/`gravity_s_debt` share 33/824B; `ankle_lock`/`tap_protocol` share 58/E37E; `brainbuster`/`cranium_driver` share 54/D58F; `shooting_star_splash`/`broken_halo`/`starfall_press` share 45/B03A; `swanton` moves share 45/B041. Shared motions are recorded in each file's `shared_motion_with`.
- `tilt_slam` vs `tilt_a_whirl_slam` are DIFFERENT moves: tilt_slam is the rear T-Bone (EK=T_BONE, STANDING_REAR → 50/C442), tilt_a_whirl_slam is the front tilt-a-whirl (EK=SIDE_SLAM, STANDING_FRONT → 51/C893).
- `full_nelson_face_drop` → 51/C79E 'Full Nelson Facebuster' (unnumbered, R3) over the sit-out 50/C6C7.
- `deadlift_spinebuster` → 51/C941 'Spinebuster' (unnumbered) — the deadlift lift phase differs from the clip (flagged).
- `shoulder_reckoning` → Fireman's Carry (the carry clips show lift → carry → backward drop; the attacker ends arched/inverted at 161–164°).
- `the_structural_collapse` → Chin Lock 1 (the bridge IS in the clip).

## FK extraction and validation

Lean 22-bone FK (20 named skeleton bones + J_Spine2 + J_Chest, rest-only) over the YANM Part A tracks, W4-validated math, 60 fps assumed, no root motion. Rest-pose validation passed: standing figure 177.6 cm, feet ~0, T-pose arms, neck–hips direction (0,−1,0) confirming up = −Y. Stick-figure check confirmed coherent poses (suplex receiver after the flip). Per-clip outputs: joint-angle series stats (elbow/knee/shoulder/hip), spine inclination, head/foot height above hips, reach, Ch_rotation yaw, reaction metrics (fall onset at incl>45°, max incl + frame, end state, sell duration), sampled keyframes at 0/25/50/75/100% + fall-onset + max-incl frames, key counts, event tables, facing yaw per keyframe. Knee angles read ~176° constant (knee blocks undecoded — a known limitation, stated in every file).

**Root-frame flip (major finding):** some clips store the J_Hips Part A v0 channel in a frame rotated 180° about the pitch axis — the figure renders upside-down although no move starts inverted. The v0 value alone CANNOT detect it (a bent start is ambiguous: stored 57 could be true 57 or true −71 — proven by camel_clutch). Decision rule (start-state veto): a reading whose start inclination is >120° is impossible and vetoed; if exactly one reading survives, it wins; otherwise start/end scores decide (start/end pts: <60° = 2, 60–120° = 1, >120° = 0; ties keep raw). A >120° end scores 0 either way (a bridge end and a headstand end are indistinguishable without root motion — the german suplex attacker bridge end reads feet-up in the no-root-motion FK). No sustained-inversion penalty (driver moves legitimately invert the receiver for a long phase). Flipped inclination is exactly 180 − raw; flipped foot height is exactly −raw. Prone/supine for lying figures is NOT decided (knee test dead in v1; toe test confounded by sell-rolls) — lying ties keep raw, flagged, with the toe diagnostic recorded. Across all 141 FK'd moves (279 clips), the flip was applied to **139 clips** and **77 clips across 68 moves** are flagged `root_frame_ambiguous` (close scores ≤1 pt apart with a bent start >90° or arched end >120°) — they need Mars's visual confirmation; the files flag them, they are not resolved by fiat.

## Taunts (the 3 FULL moves)

`rise_and_shine` + `wake_up_call` (EK=wakeup) → the 26 'Wake Up N' motions (cat 16, role-0 only, no takes). The clip arcs prove they are **standing taunts, not get-ups**: flipped, the figure is upright throughout (incl ~10–11°), 195–370 frames (3–6 s, taunt length). Both DT taunts share the primary 16/3E85 'Wake Up 19' (lowest key per R5) with a 26-way AMBIGUOUS flag — no evidence distinguishes the 26 'Wake Up' motions from each other, and Mars's review picks. `crowd_roar` → 'Roar' (37/91A0, solo, upright throughout, head thrown back mid-taunt to 170°). The other 5 taunts are GAP: no strut/throat-slash/belt-pose/signature-pose/taunt-the-fallen motion exists in 2K19 (searched all categories).

## Bannon-side refs (side-by-side review enablement)

Every per-move file carries the Bannon-side clip reference alongside the source-game clip ref, so the viewer lane can pair Bannon vs source game mechanically:

| Bannon status | Count | Meaning |
|---|---|---|
| wired | 6 | `library_move` entry in the sibling's `moveset_sources.json` (branch `muse/web-upgrade`): Core Stunner, Multiple German Suplex, German Suplex, Ankle Lock, Frog Splash, Gore — with AKI clip/recv refs, wrestler, moveset, slot. |
| mapped | 143 | `move_clip_map.json` entry only (clip + engine + score). M2 judged this map weak (43 on WRESTLING_* FBX with known false friends, 33 on 'Climbing A Rope' placeholder, 26 score ≤ 5) — treat as a hint, not a wire. |
| none | 26 | No Bannon-side clip wired yet; the viewer cannot pair these until the sibling wires one. |

5 of the sibling's 11 `library_move` entries have NO DT counterpart (Angle Slam, Lou Thesz Press, Rolling Thunder, Spinebuster, Van Daminator) — they exist in the sibling's No Mercy movesets but not in the 175-move 2K DataTable. The `move_clip_map.json` header says count 249 but `map` has 235 entries (noted, not resolved).

## Naming-rule compliance (Mars, 2026-11-19 ~18:23)

Pulled moves KEEP their original names, unrenamed. Every file carries both `base_name` (original 2K19 motion name, or the DT DisplayName for gaps) and `display_name`. The display name gets the "(2K19)" parenthetical where the same base name also exists in another source's move set (checked against M1's VPW2 movesets in PR #128 — 1,032 distinct names — and M2's No Mercy set — 1,220 distinct names). **23 files carry "(2K19)"** (e.g. "Ankle Lock (2K19)", "Frog Splash (2K19)", "DDT (2K19)", "450 Splash (2K19)", "Phoenix Splash (2K19)"). Names unique to one source stay bare.

**Shared-motion display names (for the N1 lane):** several DT moves share one 2K19 motion and therefore share its display name (e.g. "DDT (2K19)" for ddt, lifting_ddt, and spike_verdict). This is intentional — the display name identifies the source motion, and the file's `move_id` identifies the DT move. The `shared_motion_with` field makes it explicit. These are not collisions to fix.

**Gap collisions (for N1):** `piledriver` (DT name collides with VPW2 'Piledriver') and `senton_splash` (collides with No Mercy 'Senton Splash') — flagged in their files with `name_collisions`.

## 2K22 status: 0 mapped moves this lane

The bf00 extract on the Oracle VM (`/data/alt-sources/wwe2k22/bf00/`, 3.9 GB) was inspected: the 413 `.anims` files (778 MB) are `MINA6` containers with no move names and an undecoded format — a new reverse-engineering job, not YANM. The `.jsfb` tables are binary (headers: u32 length + 4-char tag — "Char", "CAtt", "Prof" — offset tables); decoding them is wiring-phase work. **2K22 contributes 0 mapped moves this lane.** Untested hypothesis for later: 2K22 MotionArea ID ranges (e.g. 15805, 62205) may share 2K19's motion-ID space (category×1000+offset) — if so, the 2K19 name index could identify 2K22 clips later. VM disk was 8.5 GB free / 96% used at last check (tighter than the 14 GB in the brief) — do not download anything big; work from what is already on the VM.

## What the later CAKs (bf01–bf07, 2K20) are expected to add

The CAK chain is still running (a continuation agent is pulling bf01–bf07 + 2K20); this lane worked from what has landed (bf00 + the staged 2K19 files).

- **bf01–bf07 (2K22):** more 2K22 content — additional wrestlers' movesets, more `.anims` files, more `.jsfb` tables. Expected to add: (a) 2K22 versions of moves already covered from 2K19 (newer mocap, same move names — the naming rule's "(2K22)" parenthetical exists for exactly this); (b) 2K22-only moves (newer finishers/signatures not in 2K19) that could fill some of the 34 gaps — most plausibly the double-stomp moves (`meteor_stomp`, `middle_rope_stomp`: no Double Stomp exists in 2K19, but 2K22 has a larger move set), the rolling-clutch pins, and the piledriver variants; (c) more taunts (the 5 taunt gaps — strut/pose/belt/throat-slash — may exist in 2K22's larger taunt library). None of this is verifiable until the CAKs land AND the MINA6 format is decoded — the format work is the gating item, not the downloads.
- **2K20:** a second 2K19-era game (same engine family as 2K19, YANM-adjacent). If its motion format matches 2K19's, the same identification key (param files naming motions) and the same FK pipeline should apply directly, and 2K20 could fill gaps where 2K19 has no motion (double stomps, rolling clutches, the plain piledriver, the submission toe hold, the elevated crab) plus provide alternate takes for ambiguous primaries. If 2K20's format differs, it needs its own W4-style decode pass first.
- **What later CAKs will NOT fix:** the positioning blocker (root motion decoding is a format problem, not a content problem — more clips of the same format don't decode J_Hips Part B); the 2K22 MINA6 decode (a new RE job regardless of how many CAKs land).

## Ambiguous primaries and low-confidence matches (need Mars's side-by-side confirmation)

- **36 ambiguous primaries** (tied on every measured dimension — same pair count, same clip count): including the 9-way `chokeslam` tie, the 11-way `knee_drop` tie, the 26-way Wake Up tie, `boston_crab` (E358/E37B, identical on every dimension — likely the same mocap stored twice), `lariat_takedown` (3-way), `deadlift_chokeslam`/`gooseneck_hoist` (9-way), `kidney_breaker` (4-way), `butterfly_verdict` (3-way), `mounted_elbow_drop`/`elbow_of_judgment` (4-way), `ground_pound_fists`/`mounted_hammer` (3-way), `spinout_power_bomb_pin` (2-way), `iron_anaconda` (2-way), `schoolboy_roll_up` (2-way), `half_crab_lock` (2-way), `tilt_slam` (2-way), `indefinite_suspension` (2-way), `snake_eyes_drop` (2-way), `shoulder_reckoning` (2-way), `backspin_spike` (2-way), `broken_architect_bomb`/`rebound_powerbomb`/`sideswipe_falling_power_bomb` (2-way, C47E vs C6B7). The tied candidates are listed in each file's `mapping.tied`.
- **Low-confidence matches** (flagged in their files): `small_package` (weakest accept — 'Small Package Hold' vs the DT 'Small Package'), `big_boot_toll`, `scorpio_lariat`, `corner_dropkick`, `shoulder_reckoning_block`, `superkick_verdict`, `showboat_dropkick`, `elbow_of_judgment`, `mounted_hammer`, `executioner_s_drop` (DT description is literally 'Bannon placeholder finisher family' — the engine key is the only evidence), `spinout_power_bomb_pin` (pin unconfirmed in the clip), `moonsault_verdict` (name/key conflict), `reverse_suplex` (release-variant override).
- **Root-frame-ambiguous clips:** 77 clips across 68 moves, flagged per performer in each file (`root_frame_ambiguous_attacker` / `_receiver`) — the flip scoring was close (≤1 pt apart) with a bent start or arched end.
- **Rejected matches (staying GAP, with reasons in their files):** see the GAP list below; notable: `piledriver` (no plain 2K19 piledriver; DT says AKI covers it), `fireman_s_spinebuster` (no fireman's-carry spinebuster), `face_wash_stomp` (position mismatch: corner vs ground), `knife_edge_sermon`/`mudhole_liturgy` (partial name matches), `senton_splash` (no plain senton; position mismatch), `tusk_driver` (variant unidentified), `roaring_elbow` (Rolling Elbow is a different technique).

## Coverage lists

FULL (3):
  - crowd_roar — Roar (37/91A0 var 0)
  - rise_and_shine — Wake Up 19 (16/3E85 var 0)
  - wake_up_call — Wake Up 19 (16/3E85 var 0)

PARTIAL (138):
  - ankle_lock — Ankle Lock (58/E37E var 0, 309f)
  - apron_450 — 450 Splash (45/B032 var 30, 508f)
  - armbar_verdict — Armbar 3 (58/E428 var 20, 170f)
  - backslide_driver — Backslide Driver (50/C5E5 var 0, 282f)
  - backslide_pin — PIN_LEVERAGE_BACKSLIDE_3COUNT_01_170216_T02 (50/C733 var 0, 197f)
  - backspin_spike — Reverse DDT 1 (50/C3CB var 0, 323f)
  - barricade_moonsault — Swanton Bomb 1 (45/B041 var 30, 115f)
  - big_boot_toll — Big Boot 3 (42/A410 var 10, 98f)
  - boston_crab — Boston Crab (58/E358 var 0, 165f)
  - brainbuster — BRAINBUSTER (54/D58F var 0, 425f)
  - broken_architect_bomb — Powerbomb 2 (50/C47E var 0, 412f)
  - broken_halo — Shooting Star Press 1 (45/B03A var 30, 320f)
  - buckle_verdict — Buckle Bomb 1 (59/EA00 var 0, 497f)
  - butterfly_verdict — Butterfly DDT 1 (50/C42F var 0, 239f)
  - camel_clutch_hold — Camel Clutch 2 (58/E3BC var 0, 180f)
  - chair_of_judgment — Electric Chair Drop (51/C73F var 0, 288f)
  - chokehold_verdict — Choke Hold 1 (55/D76D var 0, 345f)
  - chokeslam — Chokeslam 1 (50/C417 var 0, 380f)
  - cobra_clutch — Cobra Clutch (58/E2C4 var 0, 169f)
  - comet_fallaway — Fallaway Slam 1 (50/C5D6 var 0, 351f)
  - core_stunner — Stone Cold Stunner 1 (50/C473 var 0, 189f)
  - corkscrew_comet — Tornillo 1 (45/B0F5 var 50, 143f)
  - corkscrew_splash — Spiral Tap (45/B061 var 130, 200f)
  - corner_dropkick — Corner Running Dropkick 2 (42/A764 var 25, 290f)
  - corner_foot_choke — Corner Foot Choke (59/EA03 var 0, 455f)
  - corner_monkey_flip — Monkey Flip 2 (56/DAE4 var 0, 489f)
  - cranium_driver — BRAINBUSTER (54/D58F var 0, 425f)
  - crucifix_bomb — Sit-Out Crucifix Powerbomb (50/C6A1 var 0, 865f)
  - crucifix_cradle — Crucifix 1 (50/C4B9 var 0, 223f)
  - ddt — DDT (50/C389 var 0, 526f)
  - deadlift_chokeslam — Chokeslam 1 (50/C417 var 0, 380f)
  - deadlift_german — Deadlift German Suplex (55/D9A1 var 0, 540f)
  - deadlift_powerbomb — DEADLIFT_POWERBOMB (55/D958 var 0, 451f)
  - deadlift_spinebuster — Spinebuster (51/C941 var 0, 290f)
  - death_valley_driver — Death Valley Driver 2 (50/C526 var 0, 326f)
  - diving_crossbody — Diving Crossbody 4 (45/AFF2 var 50, 150f)
  - diving_elbow_drop — Diving Elbow Drop 1 (45/B02C var 30, 248f)
  - diving_headbutt — Diving Headbutt 1 (45/B037 var 30, 210f)
  - double_axe_handle — Double Axe Handle 7 (40/9EB2 var 15, 165f)
  - dragon_sleeper_hold — Dragon Sleeper 1 (58/E2F5 var 0, 137f)
  - elbow_of_judgment — Elbow Drop 5 (55/D6E2 var 0, 203f)
  - electric_chair_drop — Electric Chair Drop (51/C73F var 0, 288f)
  - executioner_s_drop — Sit-Out Crucifix Powerbomb (50/C6A1 var 0, 865f)
  - eye_rake — Eye Rake 1 (50/C459 var 0, 98f)
  - falling_leg_drop — Diving Leg Drop 2 (45/B034 var 30, 396f)
  - fault_line — Crossface (58/E294 var 0, 161f)
  - forearm_smash — Forearm Smash 6 (40/9C68 var 10, 234f)
  - frog_splash — Frog Splash (33/824B var 10, 272f)
  - full_nelson_face_drop — Full Nelson Facebuster (51/C79E var 0, 257f)
  - full_nelson_slam — Full Nelson Slam 1 (51/C783 var 0, 296f)
  - full_rotation — 450 Splash (45/B032 var 30, 508f)
  - german_suplex — German Suplex 2 (51/C779 var 0, 226f)
  - german_suplex_pin — German Suplex 2 (51/C779 var 0, 226f)
  - gooseneck_hoist — Chokeslam 1 (50/C417 var 0, 380f)
  - gore — Spear (42/A448 var 10, 270f)
  - gravity_s_debt — Frog Splash (33/824B var 10, 272f)
  - ground_pound_fists — Mounted Punches 1 (55/D756 var 0, 363f)
  - ground_to_air_suplex — Suplex 7 (50/C520 var 0, 528f)
  - guillotine_drop — Diving Leg Drop 2 (45/B034 var 30, 396f)
  - half_crab_lock — Single Leg Boston Crab 1 (58/E35F var 0, 185f)
  - hip_toss_reversal — Atomic Drop 1 (51/C739 var 0, 227f)
  - indefinite_suspension — Gorilla Press Slam 1 (50/C3E0 var 0, 442f)
  - iron_anaconda — Anaconda Vise 1 (58/E295 var 0, 315f)
  - kidney_breaker — Backbreaker 1 (50/C352 var 0, 265f)
  - kimura_clause — Kimura Lock (58/E4B1 var 0, 470f)
  - knee_drop — Knee Drop 3 (55/D6D9 var 0, 217f)
  - knife_edge_chop — Knife Edge Chop 7 (40/9EE3 var 10, 303f)
  - lariat_takedown — Lariat Takedown (42/A426 var 10, 163f)
  - lateral_collapse — Side Slam 1 (51/C869 var 0, 416f)
  - leap_of_faith — Swanton Bomb 1 (45/B041 var 30, 115f)
  - leg_stomp — Leg Stomp (55/D7A8 var 0, 213f)
  - lifting_ddt — DDT (50/C389 var 0, 526f)
  - low_blow — Low Blow 1 (50/C55B var 0, 500f)
  - moonsault_verdict — Swanton Bomb 1 (45/B041 var 30, 115f)
  - mounted_elbow_drop — Elbow Drop 5 (55/D6E2 var 0, 203f)
  - mounted_hammer — Mounted Punches 1 (55/D756 var 0, 363f)
  - multiple_german_suplex — German Suplex 2 (51/C779 var 0, 226f)
  - package_spinebuster — Pumphandle Slam 3 (50/C6AA var 0, 500f)
  - phoenix_comet — Phoenix Splash (45/B0CD var 30, 214f)
  - power_of_the_punch — Power of the Punch (50/C38B var 0, 510f)
  - powerbomb — Powerbomb 2 (50/C47E var 0, 412f)
  - pumphandle_driver — Pumphandle Slam 3 (50/C6AA var 0, 500f)
  - pumphandle_fall — Pumphandle Slam 3 (50/C6AA var 0, 500f)
  - quadrant_lock — Figure Four (58/E37D var 0, 346f)
  - rear_facebuster — Reverse DDT 3 (51/C74C var 0, 220f)
  - rear_skyfall — German Suplex 2 (51/C779 var 0, 226f)
  - rebound_powerbomb — Powerbomb 2 (50/C47E var 0, 412f)
  - rebound_spinebuster — REBOUND_GRAPPLE_SPINEBUSTER_02_170511_T03 (51/C932 var 0, 289f)
  - reverse_ddt — Reverse DDT 3 (51/C74C var 0, 220f)
  - reverse_suplex — German Suplex 8 (50/C6E1 var 0, 310f)
  - roundhouse_kick — Roundhouse Kick 1 (40/9C75 var 10, 144f)
  - running_big_boot — Running Big Boot (33/8223 var 10, 106f)
  - running_knee_strike — Running Knee Strike 3 (42/A4F7 var 25, 114f)
  - running_leg_drop — Running Leg Drop 5 (33/82DD var 10, 137f)
  - running_powerslam — Running Powerslam (50/C4BA var 0, 360f)
  - saturn_ring_bridge — Back Suplex 3 (51/C774 var 0, 223f)
  - schoolboy_roll_up — School Boy 1 (50/C530 var 0, 168f)
  - scorpio_lariat — Lariat (42/A67C var 10, 142f)
  - scorpion_clamp — Scorpion Deathlock 1 (58/E2AF var 0, 399f)
  - sharpshooter — Sharpshooter 3 (58/E359 var 0, 255f)
  - shooting_star_splash — Shooting Star Press 1 (45/B03A var 30, 320f)
  - shoulder_reckoning — Fireman's Carry 2 (50/C42E var 0, 144f)
  - shoulder_reckoning_block — Running Shoulder Block (42/A4F3 var 25, 121f)
  - shoulder_tackle — Shoulder Tackle 3 (42/A422 var 10, 160f)
  - showboat_dropkick — Dropkick (60/EA67 var 0, 167f)
  - sideswipe_falling_power_bomb — Powerbomb 2 (50/C47E var 0, 412f)
  - silent_sleeper — Sleeper Hold 2 (58/E29C var 0, 268f)
  - sit_down_power_bomb — Sit-Out Powerbomb (54/D5B3 var 0, 506f)
  - skyfall_suplex — Suplex 7 (50/C520 var 0, 528f)
  - sleeper_clamp — Sleeper Hold 2 (58/E29C var 0, 268f)
  - sliding_dropkick — Baseball Dropkick (42/A54C var 20, 325f)
  - small_package — Small Package Hold (50/C4C1 var 0, 227f)
  - snake_eyes_drop — Snake Eyes 1 (56/DAE8 var 0, 523f)
  - snap_ddt — Snap DDT 1 (50/C406 var 0, 490f)
  - solar_flare — Phoenix Splash (45/B0CD var 30, 214f)
  - spear — Spear (42/A448 var 10, 270f)
  - spike_verdict — DDT (50/C389 var 0, 526f)
  - spinning_back_fist — Spinning Backfist 2 (40/9EDB var 10, 119f)
  - spinout_power_bomb_pin — Spin-Out Powerbomb 2 (51/C753 var 0, 329f)
  - spiral_verdict — Spiral Tap (45/B061 var 130, 200f)
  - springboard_bulldog — Springboard Bulldog 1 (45/B0FD var 50, 345f)
  - springboard_crossbody — Springboard Crossbody (45/B2EE var 50, 485f)
  - springboard_moonsault — Springboard Moonsault 1 (45/B0F4 var 30, 220f)
  - standing_armbar — Armbar 3 (58/E428 var 20, 170f)
  - starfall_press — Shooting Star Press 1 (45/B03A var 30, 320f)
  - suicide_comet — CROSSBODY (45/B129 var 50, 430f)
  - superkick — Superkick 9 (40/9ED4 var 10, 195f)
  - superkick_verdict — Superkick 9 (40/9ED4 var 10, 195f)
  - suplex — Suplex 7 (50/C520 var 0, 528f)
  - tap_protocol — Ankle Lock (58/E37E var 0, 309f)
  - the_structural_collapse — Chin Lock 1 (58/E420 var 0, 175f)
  - tilt_a_whirl_slam — Tilt-A-Whirl Slam (51/C893 var 0, 226f)
  - tilt_slam — T-Bone Suplex 1 (50/C442 var 0, 263f)
  - tombstone_piledriver — Tombstone Piledriver 1 (50/C475 var 0, 464f)
  - top_rope_brainbuster — Top Rope Brainbuster (56/DB9C var 0, 679f)
  - tornado_snap — TORNADO_DDT (45/B28F var 50, 315f)
  - turnbuckle_choke — Corner Choke (56/DB3E var 0, 680f)
  - victory_roll — Victory Roll 3 (50/C4C2 var 0, 93f)

GAP (34):
  - avalanche_verdict — Avalanche Verdict
  - championship_strut — Championship Strut
  - elevated_crab — Elevated Crab
  - face_wash_stomp — Face Wash Stomp
  - fireman_s_spinebuster — Fireman's Spinebuster
  - grapevine_choke — Grapevine Choke
  - hamstring_chop — Hamstring Chop
  - high_angle_rolling_clutch_pin — High Angle Rolling Clutch Pin
  - jab_flurry — Jab Flurry
  - japanese_rolling_clutch_pin — Japanese Rolling Clutch Pin
  - kidney_stomp — Kidney Stomp
  - knife_edge_sermon — Knife-Edge Sermon
  - meteor_stomp — Meteor Stomp
  - middle_rope_stomp — Middle Rope Stomp
  - mudhole_liturgy — Mudhole Liturgy
  - piledriver — Piledriver
  - rear_avalanche — Rear Avalanche
  - reverse_momo_clutch_pin — Reverse Momo Clutch Pin
  - ring_of_saturn — Ring of Saturn
  - roaring_elbow — Roaring Elbow
  - roll_up_counter — Roll-Up Counter
  - self_destruct_headbutt — Self-Destruct Headbutt
  - senton_splash — Senton Splash
  - showboat_slap — Showboat Slap
  - signature_pose — Signature Pose
  - slingshot_comet — Slingshot Comet
  - stiff_palm — Stiff Palm
  - stomping_combo — Stomping Combo
  - taunt_the_fallen — Taunt the Fallen
  - throat_slash_taunt — Throat Slash Taunt
  - title_belt_pose — Title Belt Pose
  - toe_hold_twist — Toe Hold Twist
  - turnbuckle_shoulder — Turnbuckle Shoulder
  - tusk_driver — Tusk Driver

## Per-move file schema

Each `assets/moves/ik/2k/<move_id>.json` carries: `move_id`, `display_name`, `base_name`, `source` (2k19/null), `datatable_ref` (DisplayName/MoveClass/PositionGroup/FromPosition/EngineKey/Description), `coverage` + `gap_reason` + `flags`, `shared_motion_with` (where applicable), `name_collisions` (VPW2/NM, where applicable), `source_game_clips` (motion key/name/ID, variant, attacker+receiver yanm file/path/yma/seq/take/frames/duration/param_dir, pair summary with shared event frames + facing, alternates), `bannon_clip` (status wired/mapped/none, library_move refs, move_clip_map entry, source ref), `ik` (method + coordinates + limitations + attacker/receiver metrics and keyframes), `positioning` (status + reason + facing + shared event frames + raw event tables), `reaction` (receiver sell/fall metrics + note), `mapping` (method, engine key, NM chain name where applicable, take-match flag, ambiguity + tied candidates, variant override, note, full candidate list). Gap files carry the same schema with source=null, a specific gap_reason, the nearest 2K19 motions, and a review candidate where one exists.

## Work files (lane workdir)

`~/workspace/bannon-verify-and-complete/lanes/moves-k2/work/`: `motion_match_v5.json` (motion index + presence + fuzzy matches), `clip_inventory.json` (18,764 param rows), `primaries.json` / `primaries_fourth.json` / `primaries_fifth.json` (selection results), `pair_frames*.json` (frame-count scans), `variant_arcs*.json` (variant-arc scans), `fk/` (141 per-move FK JSONs), `fk_extract.py` (FK pipeline), `gap_nearest.json`, `bannon_refs.json`, `naming.json`, `fourth_candidates.py` / `fifth_candidates.py` (adjudicated candidate sets with reasons), `generate_files.py` (file generator).

## PR

Branch `muse/k2-2k-move-study` (from Bannon main, commit `1e4898e7`). PR [#142](https://github.com/mhvnsnt/Bannon/pull/142). No merge (Mars reviews first).
