# WWE 2K26 Combat Mechanics — Data Spec

**For:** Bannon Phase 2 wiring lane (in-engine combat/physics).
**From:** Arcade lane D — mechanics-data spec (Mars's order 2026-11-23 ~19:35).
**Date:** 2026-11-23. **Status:** SPEC ONLY — no engine code; Bannon owns all
in-engine combat/physics/wiring.
**Landing home:** `docs/2k26-mechanics/` (per Bannon side, 2026-11-23 ~19:43).
Proposed filename: `2k26-mechanics-data-spec.md`.

## How to read this spec

Every claim carries its grounding. Three labels are used throughout:

- **FILE** — measured from a decoded file. Cited as `path : field/record`.
  Reproduce it from the cited file; §9 lists every source with its API
  branch + SHA.
- **INFERENCE** — a reasoned reading of file data, with the reasoning shown.
  Do not wire an INFERENCE as if it were FILE; treat it as a hypothesis the
  wiring lane may accept, reject, or verify.
- **BANNON-ALREADY** — mapped by Bannon's own mechanics program. Cited here
  with a pointer, **not duplicated**. §2 is the citation index for that work.

Repo reads for this spec went through the GitHub API on origin (never the
local clone alone — the local `bannon-upgrade` clone sits at `945cd4235`,
2026-11-21, and is stale: its `move_clip_map.json`/`combat_clip_map.json`
are 15/14 entries behind origin main). Origin state at read time:
`mhvnsnt/Bannon@main 74d6a41cabd8` (2026-11-24T00:38:31Z),
`muse/web-upgrade 022ff2359989`, `muse/wrestling-arcade 177078e1b8b2`.
All ten Bannon mechanics docs listed in §2 were re-fetched from origin main
and diffed against the clone: the seven prose docs are byte-identical; the
two clip maps differ (API versions used throughout).

Game version for all decoded data: **WWE 2K26 v1.06 (FitGirl)** unless noted.

---

## 1. Source inventory — what the decoded files actually contain

| # | Source | Contents (measured) | Location |
|---|---|---|---|
| S1 | `CAMMoveData.jsfb` → `cam_moves.json` | **14,999 move records; 8,167 distinct motion IDs** (`f1`, sentinel 65535 excluded); 8,516 real names, 5,596 `TBD`, 887 unnamed | `~/workspace/moveset-library-2k/work/vm-data/` |
| S2 | `CharMoveSetDataTable.jsfb` | **673 wrestlers × 358 slots; 156,905 assignments** (avg 233.1 filled/wrestler, min 0, max 283); 5,441 distinct mids used (5,443 per `animit-move-slots.json` — see §8.1) | same dir; slot semantics in repo `docs/moveset-fill/` |
| S3 | `CharProfileTable.jsfb` | **922 profiles**, 53-field profile table; char-ID key space shared with S2 (e.g. 265145 in both) | same dir |
| S4 | `MoveSetComboLinkersTable.jsfb` | **118 combo-linker sets**, named (113 named + 5 unnamed); 2 opaque 32-bit hashes per set, no chain payload | same dir |
| S5 | `MoveSetPatch.jsfb` | 9 patch records (IDs + one 8-vector in 2 records); semantics unrecovered | same dir |
| S6 | `InvalidMovesetMoves.jsfb` | 1 record, 1 hash field; effectively empty | same dir |
| S7 | `CAMoveSet_Blocker.jsfb` | 272 bytes, file id `Game`; root is not a vector-of-tables — **not decoded** by the available dumper | same dir |
| S8 | `MotionAreaData.jsfb` → `motion-areas.json` | **393 MotionArea ranges tiling motion IDs 0..65534 exactly** (no gaps/overlaps); range → `.clips` file | repo `assets/moves/2k26/motion-areas.json` |
| S9 | `clip-catalog.json` | **151 `.clips` files, 11,343 clip records**, all fps=60; 1,225 distinct motion IDs | repo `assets/moves/2k26/clip-catalog.json` |
| S10 | AnimIT landed clips (PR #231, merged 2026-11-22) | **97 source clips** → **150 baked clips** (97 full + 24 LIFT + 24 DLV + 5 windowed strikes) | repo `assets/moves/2k26/clips-animit/` + `k26-baked-manifest.json` |
| S11 | `k26-clip-roles.json` | Per-clip roles for the 97: ATK 46 / VIC 27 / REV 23 / ENT 1; frames, hips heights, root travel | repo `assets/moves/2k26/` |
| S12 | `k26-contact-timing.json` | Contact phases for **5 strikes**, release phases for **11 grapples** | repo `assets/moves/2k26/` |
| S13 | `k26-opponent-tracks.json` | Victim root-offset tracks in attacker-anchor frame (LIFT segments) | repo `assets/moves/2k26/` |
| S14 | `animit-coverage.json` + `linkage-index.json` | Bank reconciliation: 8,321 library moves, 6,792 library motion IDs, 1,375 CAM motions with no library entry, 292 nonmove motions; clip universe 11,372 records; full-bank estimate 73,986–84,138 clips | repo `assets/moves/2k26/` |
| S15 | PR #433 pin pass (merged 2026-11-23) | **193 real 2K26 moves pinned** into 7 wrestlers; slot-range evidence (finisher block 38–47, pins 177–178, dive ranges) | repo `docs/moveset-fill/` (`VARIANTS-REPORT.md`, `pin-plan.json`, `2k26-mapping.json`) |
| S16 | Moveset-fill program | Full 358-slot situation map (`SLOT_RANGES` + `SYSTEM_RANGES`), per-slot fill stats, system-move table | repo `docs/moveset-fill/fill_movesets.py` + `system_slots.json` + `system_move_table.json` |
| S17 | `move_clip_map.json` / `combat_clip_map.json` (origin main) | 256 move→clip entries / 133 mapped combat moves (15 K26, score 99 exact) | repo `assets/moves/` |

**Counts that reconcile (use these, not the brief's round numbers):**
14,999 CAM records; 8,167 distinct motion IDs (8,168 distinct `f1` values
including sentinel 65535); 673 movesets; 156,905 assignments; 5,441 mids in
movesets; 922 profiles; 936 charIds in the charId inventory (VARIANTS-REPORT
§Mapping — 936 vs 922 vs 673 is a real discrepancy, §8.1).

**The one identity rule the whole bank hangs on (FILE, S14):**
`CAMMoveData f1 == motion ID`; clip-record header u32 @ 0x08 == motion ID
(verified on all 4,543 parsed MotionArea records: 100% inside their file
range); CaeAdvanced `.adefs` clip names → FNV-1a-64 → clip ID (1,634/1,634
refs resolve). Motion IDs live in 0..65534; `f1` values above that
(65535 sentinel, 68214, 100000) are unlinked/system IDs.

---

## 2. What Bannon already had — cited, not duplicated

Do not re-derive any of the following. This spec fills gaps around it.

| Bannon work | What it covers (one line) | Where |
|---|---|---|
| Controls + mechanics spec | Mars's control scheme (2K26-mirrored mobile gamepad), momentum/spirit meter, stun/daze gauges, 5 sig / 5 fin slots, positions list, blood/cut system, anatomical hitboxes | `docs/controls_and_mechanics_spec.md` (origin main `e0e480318679`) |
| Physics references study | CPW / Gang Beasts / Human Fall Flat feel study → 7 principles + 27 design inputs (DI-01–DI-27) mapped to the exertion plan Phases 0–7 | `docs/physics-references/` + `docs/handoff/web-upgrade-physics-study.md` |
| Web-upgrade physics handoff | AKI (No Mercy) + Tekken retarget into Bannon physics; 429 clips; `GRAPPLE_POSITIONS` (STUNNER, PILEDRIVER, GERMAN_PIN, ANGLE_SLAM, ROLLING_GERMANS, SPINEBUSTER); AKI-EXACT PIN; gates G1–G10 | `docs/handoff/web-upgrade-physics.md` |
| Biomechanical sim spec | Aspirational godmode spec (autonomic/saturation model, mesh bulge, sweat shaders, procedural audio). **Not 2K data** — do not treat its formulas as file-grounded | `godmode/BIOMECHANICAL_SIMULATION_SPEC.md` |
| Combat / physics subagents | Thin stubs pointing at `BANNON_CONTEXT.md` (native C++ / Jolt / GGPO). No mechanics data in them | `.claude/agents/combat_subagent.md`, `physics_subagent.md` |
| Moveset-fill program | 358-slot map, fill pipeline, 209 wrestlers, 55,410 slots, extended-slot design (522 positions, 16 banks), pin pass | `docs/moveset-fill/` (all on origin main) |
| Clip maps | Move→mocap-clip and combat→clip mappings incl. AKI overrides and the 5 verified K26 strikes | `assets/moves/move_clip_map.json`, `combat_clip_map.json` |
| K26 retarget/bake pipeline | AnimIT decode → roles → baked clips (`k26-direct/1.1.0`, keyStep 2) → contact timing → opponent tracks | `assets/moves/2k26/` + `tools/retarget/` |

**What this spec adds on top:** the 2K26-native slot→situation table (§3.1),
the timing numbers from the clip bank (§4), the sequencing structures the
files do and don't carry (§5), the honest damage/weight audit (§6), and the
gaps list (§7).

---

## 3. Grapple positions — what positions exist in the data

### 3.1 The 358-slot situation map (FILE, S16)

2K26 movesets are **358 positional slots**. The situation labels are
INFERRED from the moves assigned to each slot across all 673 wrestlers
(`fill_movesets.py` header: "SPEC §5 gap G2: the official map lives in the
un-pulled Create-A-Moveset UI files"). The ranges below are the pipeline's
`SLOT_RANGES` — the best available map, and the one the wiring lane should
implement against. `bannon_slot` is the existing 109-slot curated-view ID.

**Wrestling slots (184):**

| Slots | Situation | Curated `bannon_slot` |
|---|---|---|
| 0–2 | Standing strike (light) | `stand_light_neutral` |
| 3–5 | Standing strike (heavy) | `stand_heavy_neutral` |
| 6–7 | Running strike | `run_strike` |
| 8–11 | Running grapple | `run_grapple` |
| 12–22 | Front grapple | `grapple_front_light` |
| 23–32 | Rear grapple | `grapple_back_light` |
| 33–34 | Corner grapple (light) | `corner_grapple_light` |
| 35–37 | Top-rope grapple | `corner_grapple_heavy` |
| 38–41 | Front grapple (power) | `grapple_front_heavy` |
| 42–44 | Avalanche grapple | `dive_top_standing` |
| 45–47 | Front grapple (power) | `grapple_front_heavy` |
| 48–49 | Kneeling strike | `ground_seated_strike` |
| 50–55 | Kneeling grapple | `ground_seated_grapple` |
| 57–61 | Ground strike (seated / face-up) | `ground_up_strike` |
| 62–68 | Ground strike (face-down) | `ground_down_strike` |
| 69–73 | Ground limb attack | `ground_limb_attack` |
| 74–81 | Ground grapple (face-up) | `ground_up_grapple` |
| 83–86 | Ground grapple (face-down) | `ground_down_grapple` |
| 87–89 | Rebound grapple | `rope_rebound_grapple` |
| 92–93 | Whip counter grapple | `whip_normal` |
| 94–97 | Carry grapple | `grapple_front_heavy` |
| 98–99 | Corner strike | `corner_strike` |
| 100–107 | Corner grapple (heavy) | `corner_grapple_heavy` |
| 108, 114 | Corner running attack | `corner_running` |
| 109–111 | Ring post grapple | `corner_grapple_heavy` |
| 112–113 | Corner choke | `corner_grapple_heavy` |
| 116–119 | Top-rope grapple (superplex) | `dive_top_standing` |
| 120 | Rope choke | `rope_choke` |
| 121 | Tree of woe strike | `corner_tree_of_woe` |
| 122–123 | Rope-assisted strike | `rope_rebound_strike` |
| 124 | Running rope attack | `rope_rebound_strike` |
| 125–127 | Rope-hung grapple | `rope_rebound_grapple` |
| 128 | Rope choke/grapple | `rope_choke` |
| 130–136 | Apron grapple/strike | `apron_grapple_in` |
| 138–143 | Middle-rope dive | `dive_middle_rope` |
| 144–149 | Top-rope dive | `dive_top_standing` |
| 150–153 | Springboard dive | `spring_standing` |
| 156–160 | Slingshot / springboard | `spring_running` |
| 163–168 | Outside dive | `dive_outside` |
| 171–176 | Submission hold | `hold_ground_sub` |
| 177–178 | **Pin** | `pin_cradle` |
| 184–192 | Carry / power grapple | `grapple_front_heavy` |
| 220 | Submission hold (limb/leg) | `hold_limb_leg` |
| 225–227, 229–230 | Power grapple | `grapple_front_heavy` |
| 238–240 | Top-rope dive (grounded target) | `dive_top_grounded` |

**Taunt slots (51):** 241–251, 255–279, 283–294, 296–298
(`taunt_crowd`). Allocation order: 276–285 first, then 255–275, 241–251,
286–294, 296–298. Real 2K26 fills taunts to a mean of 47.9/51; the 3
wake-up taunts are filled for 99% of wrestlers (FILL-REPORT §slot map).

**The finisher block is positional, not designated (FILE, S15):**
slots **38–47** are the finisher block (38–41 + 45–47 front power grapples,
42–44 avalanche). The pin pass verified this by signature evidence
(Nakamura charId 630: Landslide at 39, Kinshasa 1/2/3 + Middle Rope
Kinshasa + Kinshasa '72 at 40–47). **No finisher vector exists in the
decoded data** — no field designates "this move is a finisher"; the
designation is positional (VARIANTS-REPORT §"Fin/sig designations
unchanged"). Bannon's `fin`/`sig` fields must come from Bannon's own
rules, not from the files.

**How moves chain from positions (FILE):** variation in 2K26 is
*situational*, not per-move. One move family spreads across slots by
situation — Clothesline's 24 variants sit in 13 slots (standing 3–7,
ground 87–88, running 99/103–105, chain 189–190); DDT's 15 in 21 slots;
Spear's 17 in 13; Spinebuster's 21 in 22
(`BANNON-EXTENDED-SLOTS.md` §1.1). The engine must therefore resolve a
move **by (situation, wrestler)** — the slot IS the position, and the
same family name in two slots is two different moves with different
motion IDs. 2,429 of 8,166 motion IDs carry >1 CAM record (mean 1.64
records/ID, max 35); the extra records are mostly TBD-named animation
variants of one move ID — the moveset references the ID, the game picks
the variant (ibid. §6.2).

### 3.2 System slots — the engine's fixed vocabulary (FILE, S16)

50 slots are filled for ≥50% of all 673 wrestlers with a clear modal move
(42 at ≥90%). These are 2K26's **system moves** — the engine should treat
them as shared infrastructure, not per-wrestler content:

| Slots | System | Modal move (fill rate) |
|---|---|---|
| 82 | Reversal (ground stomp) | Ankle Stomp Reversal, 469/673 (70%) |
| 90–91 | Evasion (running) | **Drop Down** 577 (86%) / **Leapfrog** 444 (66%) — the Irish-whip dodge pair |
| 137 | Apron dive | Apron Splash 2, 286 (98% filled, 3 distinct) |
| 170 | Barricade grapple | Head Slam, 249 |
| 193 | Dual (tag) move | Dual Powerbombs, 310 |
| 195 | Comeback | Fighting Spirit Comeback, 283 |
| 196 | Get-up | "Normal" (mid 9151), modal 507; slot 98% filled |
| 198–202 | Ring in/out | Normal Ring In 1/2, Normal Ring Out 1/2, Normal Apron Out 1 |
| 203–204 | Rope climb | Normal Rope Climb (mid 155, 664, 14 clips verified) / Quick Rear Rope Climb (mid 154, 664, 3 clips verified) |
| 205–212 | Tag (stereo/aided) | Stereo Suplex, Tag Punch, Stereo Flapjack 2, Stereo Russian Leg Sweep, Stereo Back Body Drop 1, Flying Shoulder Block, Aided Shoulder Block, Pinioning Body Blow |
| 213–216 | Dual (tag) move | Dual Suplexes, Dual Chops, Dual Spears, Dual DDTs |
| 217–218 | Leg-caught counter | Leg Caught Clothesline 2 / Leg Caught Dragon Screw |
| 221 | Reversal | Shove Back Reversal, 244 |
| 222–223 | Environment strike | Head Punch 2 / Powerful Punch (592) |
| 224 | Ladder attack | Ladder Smash 1, 273 |
| 228 | Buckle attack | Buckle Bomb 2, 379 |
| 232 | Table attack | Powerbomb 13, 332 |
| 234 | Barricade attack | Whipped into Barricade, 232 |
| 237 | Top-rope dive | Diving Double Axe Handle 4, modal 363; slot 99% filled |
| 252–254, 280–282, 295 | Taunt (system) | Front Row Finger Point (mid 17600), ~641 each |
| 308–310 | Idle stance | Pacing 1 |
| 311–313 | Entrance/victory pose | Champion 5 / Challenger 1 |

Slots that stay empty (73): 56, 115 (reversal, 7% filled, no clear move),
129, 154–155, 161–162, 169 (dive, 17%, no modal), 179–180 (tag finishers
Midnight Hour / 1-D), 181 (announce-table, 74% filled but 112 distinct),
182 (double-team finisher), 183 (mixed/unknown), 194 (dual tag, 11%),
197 (intro animation, 72% but 38 distinct), 219 (n=6), 231, 233, 235–236,
299–307 (entrance/victory themes), 314–324 (no assignments), **325–349
(unused/reserved, 0% fill)**, 350–357 (n≤10). 41 slots have zero
assignments across all 673 wrestlers.

### 3.3 The Reach subsystem — grapple initiation (FILE, S1)

**153 named moves** begin `Reach - ` (e.g. `Reach - Slap from Apron`,
`Reach - Leg Lariat`, `Reach - Right Body Blow vs Corner Front`,
`Reach - Prone Side Gutwrench`, `Reach - Grap Top Rope Both Hands`,
`Reach - Reach for Irish Whip - Mirrored`,
`Reach - Beam Nav - Rear Hand to Head - Reversal`,
`Reach - Supine Side - Both Hands to Both Feet`). This is 2K26's
grab-attempt layer: the named positions inside Reach names give the
engine's grapple-initiation vocabulary — apron, corner front, prone side,
supine side, top rope, Irish whip — plus a Mirrored variant axis and a
`Beam Nav` (navigation?) sub-family. SPEC §2.4 lists "Reach" as a
2K26-only system with no Bannon bank. **INFERENCE:** Reach moves are the
tie-up/grab attempts that precede a grapple slot's delivery; the files do
not state the transition rule from a Reach attempt to a slotted grapple
(§7).

### 3.4 Chain wrestling + pins (FILE, S1/S2/S16)

- **Chain wrestling:** slots **189–190** are the chain slots — Clothesline
  19 sits there for 169 + 143 wrestlers (near-universal). 48 named moves
  contain "chain". No separate chain-wrestling state machine exists in the
  decoded tables; the slots are the evidence.
- **Pins:** slots **177–178** only (2 slots). The 193-move pin pass (S15)
  verified pins classify outside 177–178 + ground grapple at 0. Pin *moves*
  are few in the name data (8 names contain "pin" as a word) — most pin
  finishes are the pin *slots'* moves, not a large named family.
- **Submissions:** slots 171–176 (ground) + 220 (limb/leg); 78
  submission-family names; 6 names contain the word "submission".

### 3.5 Bannon's engine positions vs 2K26 slots (FILE, S17)

Bannon's `move_clip_map.json` (origin main, 256 entries) already binds
move names to engine positions. Its 36-position vocabulary (count =
entries):

ROPE 40, STRIKE_PUNCH 31, VERTICAL_SUPLEX 25, SELL 23, SUBMISSION 22,
REAR_SUPLEX 16, STRIKE_KICK 12, DDT 9, REVERSE_DDT 8, POWERBOMB 7,
CROSS_POWERBOMB 6, BACK_SUPLEX 6, SPINEBUSTER 6, STRIKE_RUN 6, CHOKESLAM
4, BRAINBUSTER 4, PILEDRIVER 4, GORILLA_PRESS 3, SWANTON 3, VAULT 3,
BLOCK 3, DIVING_LEG_DROP 1, STUNNER 1, ROLLING_GERMANS 1, GERMAN_PIN 1,
ANGLE_SLAM 1, CHOKESLAM_2–6 1 each, WHIP 1, WAKEUP 1, FALLAWAY_SLAM 1,
STANDARD 1, (one null). **Note:** 0 of the 256 entries point at a K26
clip — the move map is still FBX/AKI (28 AKI entries). The K26 wiring
lives in `combat_clip_map.json` (15 entries, §4.3) and the `2k26/` maps,
not here. The wiring lane must decide the 2K26-slot → Bannon-engine-position
bridge (e.g. slots 12–22 → front-grapple positions); no such bridge table
exists in the files (§7).

### 3.6 Position vocabulary in move names (FILE, S1)

Counts of named moves (8,516 real names) mentioning each position — a
check on the slot map's coverage: running 302, rope 272, corner 181,
springboard 163, apron 127, diving 118, middle rope 103, standing 71,
seated 70, kneeling 66, top rope 63, table 62, ringside 43, chair 31,
ground 17, behind 16, turnbuckle 11, grounded 5, outside 1. Weapon moves:
97 names. Casket-match moves: 78. The long tail (table/chair/casket/
barricade) confirms environment positions are first-class in the data,
matching the system environment slots (§3.2).

---

## 4. Timing windows — frames and durations from the clip + moveset data

### 4.1 Frame rate and clip durations (FILE, S9/S10/S11)

- **All 2K26 clips are 60 fps.** `clip-catalog.json`: 11,343/11,343 records
  `fps: 60`. Every frame number in this spec converts at 60 fps.
- **Clip lengths (all 11,343 catalog records):** frameValue min 2, max
  2,837, mean 375.0, median 257 → **0.03 s / 47.28 s / 6.25 s / 4.28 s**.
  The long tail is entrances/system clips, not combat moves.
- **By motion-ID band (median frames):** 0–999: 171 (2.85 s); 1000–1999:
  211 (3.52 s); 2000–2999: 361 (6.02 s); 33000–33999: 156 (2.60 s);
  42000–42999: 194 (3.23 s); 50000–50999: 301 (5.02 s); 65000–65999: 389
  (6.48 s, mean 669 — long tail).
- **Track counts** (joints driven per clip): 26 tracks (5,124 records),
  73 (3,643), 64 (1,485), 5/3/8/4/28 (remainder). The 26-track clips are
  the reduced/body-only set; 73-track is the fuller rig.
- **Baked clips (150, S10):** duration median 3.90 s, mean 4.29 s, range
  0.33–22.67 s (the 22.67 s entry is the single entrance clip). Frame
  spans median 234, mean 258, max 1,360. Mapped joints: 72 (70 clips),
  25 (64), 63 (16); every baked clip drops exactly 1 joint. Baked with
  `k26-direct/1.1.0`, keyStep 2 (every 2nd frame keyed).

### 4.2 Durations by combat role (FILE, S11/S10)

From the 97 landed clips' roles (frames @60fps; root travel = attacker
root displacement over the clip):

| Role | n | Frames median (range) | Seconds median (range) | Root travel median (range) |
|---|---|---|---|---|
| ATK (attacker) | 46 | 302.5 (93–601) | 5.04 (1.55–10.02) | 1.12 m (0.00–5.92) |
| VIC (victim) | 27 | 381 (93–601) | 6.35 (1.55–10.02) | 0.83 m (0.00–3.01) |
| REV (reversal) | 23 | 111 (21–231) | 1.85 (0.35–3.85) | 0.58 m (0.05–2.23) |
| ENT (entrance) | 1 | 1,361 | 22.68 | 1.94 m |

Baked-clip durations by role agree: ATK median 4.58 s (1.00–10.00),
VIC median 4.77 s (1.48–10.00), REV median 1.83 s (0.33–3.83).
**Design read (INFERENCE):** reversals are the fastest combat unit in the
bank (~1.8 s median, fastest 0.33 s); a full grapple delivery runs ~5 s
attacker-side. Any reversal window the engine implements must fit inside
the attacker's delivery — the REV clips' own lengths are the only
file-grounded bound on reversal timing (§7).

### 4.3 Contact timing — when hits register (FILE, S12)

`k26-contact-timing.json` (generated 2026-11-23, tool
`tools/retarget/compute_contact_timing.cjs`) gives the engine's hit
moments. Conventions (from the file): strikes — `contactPhase` is the
phase **within the baked (windowed) clip** at which the hit registers
(engine writes it into `__authoredHits`); grapples — `releasePhase` is
the phase **within the DELIVER segment** at which the victim is released
into the ragdoll (the clip impact moment); engine default 0.5 when no
entry exists.

**Strikes (5, all score-99 exact in the combat map, §4.4):**

| Clip | Strike | Motion | Contact frame | Frame range | Contact phase |
|---|---|---|---|---|---|
| K26_4662_ATK_17926A6C_WIN | OVERHAND CHOP | 4662 | 45 | 10–80 | 0.5000 |
| K26_40_ATK_5D92D846_WIN | LEFT HOOK | 40 | 54 | 20–80 | 0.5667 |
| K26_11704_ATK_650300B7_WIN | SLIDING CLOTHESLINE | 11704 | 16 | 0–90 | 0.1778 |
| K26_133_ATK_A4ABFD99_WIN | BACK ELBOW TO GUT | 133 | 200 | 170–230 | 0.5000 |
| K26_40_ATK_A872E43D_WIN | RIGHT OVERHAND PUNCH | 40 | 59 | 25–85 | 0.5667 |

**Grapples (11, hips-impact method):** releasePhase range **0.0987–
0.4232** — the victim leaves the attacker's hands EARLY in the DELIVER
segment, never past halfway:

| Move | Motion | Release phase | Release/impact/land frame | Frame range |
|---|---|---|---|---|
| Powerbomb 9 | 50079 | 0.1887 | 40 / 40 / 38 | 0–212 |
| Powerbomb 9 (DLV) | 50079 | 0.4232 | 295 / 295 / 295 | 171–464 |
| Chokeslam 1 | 50199 | 0.2320 | 241 | 199–380 |
| Suplex 8 | 4022 | 0.2887 | 393 / 391 / 393 | 309–600 |
| German Suplex 7 | 15409 | 0.1436 | 275 / 265 / 275 | 249–430 |
| Powerbomb 3 | 50005 | 0.2303 | 283 / 277 / 283 | 245–410 |
| Powerbomb 16 | 11753 | 0.0987 | 328 / 326 / 328 | 306–529 |
| Chokeslam 2 | 50378 | 0.2366 | 226 / 224 / 226 | 182–368 |
| Chokeslam 4 | 50552 | 0.3820 | 333 / 329 / 333 | 299–388 |
| Suplex 11 | 11752 | 0.1538 | 302 / 298 / 302 | 266–500 |
| Double Chokeslam 2 | 1294 | 0.2906 | 387 / 385 / 387 | 353–470 |

Impact and land frames agree within 0–10 frames (German Suplex 7:
impact 265 vs land 275 — the 10-frame gap is the victim's airborne
settle). **Only 16 of 150 baked clips have measured timing** — everything
else uses the engine's 0.5 default. Extending this table is the highest-
value timing work remaining on the arcade side.

### 4.4 The five verified strikes in the combat map (FILE, S17)

`combat_clip_map.json` (origin main) maps **15 combat-table moves** to the
5 windowed K26 strike clips, all `score: 99, exact: true`:

- `K26_40_ATK_5D92D846_WIN` (LEFT HOOK, motion 40) → BODY HOOK, CHECK
  HOOK, GAZELLE HOOK, LEFT HOOK, LIVER SHOT, SCORPIO HOOK
- `K26_40_ATK_A872E43D_WIN` (RIGHT OVERHAND PUNCH, motion 40) →
  HAMMERFIST, OVERHAND BOMB
- `K26_133_ATK_A4ABFD99_WIN` (BACK ELBOW TO GUT, motion 133) → BACK
  ELBOW, BACK ELBOW · CORNER, LEAD ELBOW
- `K26_4662_ATK_17926A6C_WIN` (OVERHAND CHOP, motion 4662) → KNIFE-EDGE
  CHOP, KNIFE-EDGE CHOP · CORNER
- `K26_11704_ATK_650300B7_WIN` (SLIDING CLOTHESLINE, motion 11704) →
  RUNNING LARIAT, RUNNING SCORPIO LARIAT

The combat map's limb/traj vocabulary (133 mapped moves): limbs RIGHT
KICK 34, RIGHT CROSS 24, LEFT KICK 13, ELBOW 13, LEFT JAB 8, BODY 8,
KNEE 7, LEFT HOOK 7, KICK 5, HEADBUTT 3, RIGHT UPPERCUT 3, LEFT UPPERCUT
2, SHOULDER 2, BOTH 1; trajectories STRAIGHT 39, HOOK 25, OVERHAND 17,
SPINNING 16, FLYING 9, UPPERCUT 7, SWEEP 6, RUNNING 3, HOOKING 2, SPIKE
1. 40 entries are `exact: true`.

### 4.5 Lift / deliver segmentation (FILE, S10/S13)

Grapples bake as segments: 24 LIFT + 24 DELIVER baked clips exist
alongside the 97 full clips. Opponent tracks (`k26-opponent-tracks.json`)
give the victim's root offset in the **attacker-anchor frame** (J-space
meters [forward, up, left], shoulder-scaled), keyed every 2 frames
(`keyStep: 2`), with `anchorFrame`, `apexFrame`, `impactFrame`,
`landFrame` per track. Key constants (from the file's conventions):
**capture starts 1.28 m apart; the engine starts docked; the track blends
in over the first 25% of the LIFT; dock median J = [0.759, 0, −0.032]**;
yaw = engine facing delta (radians) added to attacker facing. Example:
Powerbomb 9 LIFT, motion 50079, frameRange [0, 92], anchorFrame 14,
apexFrame 78, meanSc 0.9913.

### 4.6 What the files do NOT give on timing (FILE — absence)

- No reversal **window** (frames in which a reversal input is accepted).
- No stun / daze / down durations (Bannon's stun/daze gauges are
  Bannon-side design, §2).
- No pin-escape / kickout timing, no submission-escape timing.
- No get-up duration (slot 196 "Normal" is a move ID, not a time).
- No per-move damage tick or hitstop values.
All of §4's numbers are clip lengths and measured contact/release phases,
not game-logic windows. The windows are Bannon's to set (§7).

---

## 5. Move sequencing — how moves connect

### 5.1 Chains and combo linkers (FILE, S4/S2)

- **118 combo-linker sets** exist (`MoveSetComboLinkersTable.jsfb`).
  Names are per-archetype or per-wrestler, mostly in triples:
  `Triple H 1/2/3`, `Powerhouse 1/2/3`, `Rey Mysterio 1/2/3`,
  `John Cena 1/2/3`, `Technician 1–10`, `Striker 1–3/5–10`,
  `High Flyer 1/2/3`, `Brawler 1/2/3`, `Kofi Kingston 1/2/3`,
  `Charlotte 1/2/3`, `Asuka 1/2/3`, `Seth Rollins 1/2/3`,
  `Iyo Sky 1/2/3`, `Booker T 1/2/3`, `Nakamura 1`, `Vader 1`,
  `Eddie Guerrero 1`, plus gimmick sets (`Gold Standard`, `Puma Combo`,
  `Rude Man Combo 1/2/3`, `Get These Hands 1/2/3`, `Future Shock 1/2`,
  `Without Limit 1/2/3`, `Days End 1/2/3`, `Memphis King 1/2/3`,
  `Kiwi Cutie 1/2/3`, `Iconic 1/2/3`, `SoCal Samoan 1/2/3`,
  `Withdrawal`, `Aleister Black`). Full list: Appendix B. 5 records are
  unnamed.
- **Each set carries only 2 opaque 32-bit hashes** (fields f0/f2). This
  lane verified: neither hash is the FNV-1a-32/64 of the set name (0/113
  matches), and neither matches any CAMMoveData f3/f5 32-bit half (0/236
  values). The **chain step sequences are NOT in this table** and were not
  found in any other arcade-side source. `BANNON-EXTENDED-SLOTS.md` §4.2
  already records this: "linkage to movesets still open (SPEC §1.3)".
  Bannon's design (same §): chains are move *references*, never slots —
  the 118 sets become preset chain *templates*.
- **The f2 36-vector (FILE, S2/S15/S16):** each moveset's 7-field table
  carries f2 = a **36-entry vector of assigned move IDs** (939 distinct
  values across wrestlers). The pin pass established f2 holds the 36
  combo moves (e.g. Forearm Smash Combo, STO 2) — **not** finishers.
  Bannon's `assigned_moves_36` + sig/fin pool cap of 36 derive from this
  vector (`BANNON-EXTENDED-SLOTS.md` §4.1). The f0 vector of the same
  table is the **358-entry slot vector** (verified this lane: record 1's
  f0 vector has count 358; each entry is a 5-field table with only f4
  set, pointing at an empty placeholder table — the per-slot move-ID
  attachment was decoded by the Bannon-side movesets lane into
  `movesets_raw.json`, see §7 HANDOFF NEED H1).
- **Combo-named moves (FILE, S1):** 222 names contain "combo"; the
  `MoveSetComboLinkersTable` name "Forearm Smash Combo" pattern and
  VPW2's Combo Strike category (Funaki: 5 combo strikes) both feed
  chains in Bannon's model. No in-2K26 chain-timing data (input windows
  between chain steps) exists in the decoded files.

### 5.2 Reversals — a first-class data class (FILE, S1/S9/S11/S14)

- **575 named moves** contain "revers" (6.8% of all named moves); 263
  names end in the suffix ` - Reversal` (+40 lowercase ` - reversal`).
  "Reversal" is the 3rd most common first word (138).
- **2,353 reversal clip records** in the clip map; 2,432 distinct
  reversal file hashes; only **221 identified, 2,211 unidentified**
  (`animit-coverage.json`). The reversal bank is the least-identified
  part of the clip universe.
- **23 REV-role clips** among the 97 landed (median 111 frames / 1.85 s).
  Reversal clip names in the bank include `Ground Reversal`,
  `Ground Attack Reversal - Head`, `Kick Reversal - Holding Foot`
  (motion 825, three baked variants: 2.67 s / 2.00 s VIC, 0.53 s REV).
- System reversal slots: **82** (Ankle Stomp Reversal), **221** (Shove
  Back Reversal), **115** (reversal slot, 7% filled, no clear move).
  Leg-caught counters: slots 217–218. Whip counters: slots 92–93.
- **No reversal window, no reversal success formula, no reversal cost**
  in any decoded file. (Contrast: CPW's published counter formula is in
  Bannon's physics study, §2 — that is CPW's formula, not 2K26's.)

### 5.3 Move phases in names — the outcome vocabulary (FILE, S1)

1,414 names carry a ` - ` suffix. The top suffixes are a phase/outcome
vocabulary the engine can use for move-state naming:

| Suffix | n | Read |
|---|---|---|
| Reversal / reversal | 263 + 40 | Counter move |
| Sync / sync | 80 + 11 | Synchronized two-actor move |
| Miss | 66 | Whiffed variant (paired with Success) |
| Transition | 24 | Positional transition |
| Escape | 20 | Hold escape (38 names contain "escape" overall) |
| Loop | 8 | Looping hold |
| Knockdown | 8 | Knockdown outcome |
| Success | 6 | Successful outcome |
| Front / Behind / Side / Prone / Rear | 15 / 6 / 5 / 6 / 4 | Positional qualifiers |
| Standing Near Corner | 8 | Positional qualifier |
| Wall Collision | 5 | Environment outcome |

**INFERENCE:** 2K26 models moves as (base move) × (phase/outcome):
Sync/Miss/Transition/Escape/Loop/Success are the game's own state words.
A Bannon move-state machine using these six phase names would match the
source data's vocabulary. The files do not give the transition *rules*
between phases (e.g. when a Sync becomes a Miss).

### 5.4 Paired clips — attacker/victim coupling (FILE, S10/S11)

Grapples ship as **ATK + VIC pairs** driven from one motion ID
(German Suplex 7 motion 15409: ATK + VIC baked clips, frameRange
[0, 430] both). The baked manifest's naming is the contract:
`K26_<motionId>_<ROLE>_<hash8>[_DLV|_WIN]` where ROLE ∈ {ATK, VIC, REV,
ENT}. The engine pairs by motionId + segment, not by name. The 5
windowed strikes (`_WIN`) are the only clips with measured contact
phases (§4.3). The AKI precedent (BANNON-ALREADY, §2) is the PAIRS
mechanism driving receiver in step with attacker; the K26 equivalent is
the LIFT/DLV segment split + opponent tracks (§4.5).

### 5.5 Sequencing the files DO show, end to end (FILE)

One complete, file-grounded sequence the wiring lane can implement today:

1. **Evasion:** running opponent → Drop Down (slot 90) / Leapfrog
   (slot 91) — system slots, modal moves, 86%/66% fill.
2. **Grab:** Reach move (153 named) → front/rear grapple slot
   (12–22 / 23–32).
3. **Lift:** LIFT segment + opponent track (dock 1.28 m → 0.759 m
   median, blend over first 25% of LIFT).
4. **Deliver:** DLV segment; victim released at measured releasePhase
   (0.10–0.42, §4.3); hips-impact = release moment.
5. **Pin:** slots 177–178.
6. **Get-up:** slot 196 ("Normal"); **comeback:** slot 195
   (Fighting Spirit Comeback).
7. **Reversal (any point):** REV-role clip (~1.85 s median) — but the
   *window* is Bannon's call (§7).

---

## 6. Weight-shift / damage data — what the files carry (and don't)

### 6.1 The honest headline (FILE)

**No damage values, no weight/mass values, no momentum values, and no
stamina values were found in any decoded 2K26 file examined for this
spec.** The CAM record's 56 fields contain no labeled damage/weight field;
the profile table's 53 fields contain no labeled weight/attribute field;
no moveset field carries a damage number. Every damage/weight number in
Bannon today is Bannon-side design (§2), not 2K26 data. The subsections
below record exactly what *was* found that bears on weight and damage,
so the wiring lane does not go hunting for numbers that are not there.

### 6.2 Height — the one body measure found (INFERENCE, strong)

`CharProfileTable.jsfb`, profile-table field **f6**: a float present in
563/922 profiles, **all integral**, range **153–222**, 50 distinct values,
modes 188 (64), 170 (54), 185 (46), 183 (40), 175 (37), 178 (37).
Reasoning for height-in-cm: 153–222 cm spans 5'0"–7'3", the full WWE
roster height range (tallest ~221 cm), with mode 188 cm (6'2") the most
common male wrestler height. As weight in lbs the range would cap at 222
lbs and exclude every heavyweight — implausible for WWE. **INFERENCE:
f6 = height in centimetres.** Present in only 563 profiles (359 lack it —
likely template/system profiles or a second profile subtype). No second
all-sane float field exists in the profile table, so **no weight field
was found alongside it**. If the wiring lane needs weight, it must come
from elsewhere (roster data, or Bannon-side assignment) — see §7.

### 6.3 Weight classes — name evidence only (FILE)

No weight-class field exists in the decoded tables. The only
weight-related evidence is nominal: a move named `Giant Rope Climb`
(system_slots modal for slot 203; the system_move_table calls the same
slot's mid-155 move `Normal Rope Climb` — discrepancy, §8.1), the
`Giant Override` system named in SPEC §2.4 (via
`BANNON-EXTENDED-SLOTS.md` §2.4), and weight-flavored archetype names
in the combo linkers (`Powerhouse`, `High Flyer`). **No weight-class
thresholds, no lift gating by weight, and no weight-vs-strength formula
exist in the files.** (Contrast: CPW's Strength-vs-Weight lift tax is in
Bannon's physics study — CPW's rule, not 2K26's.)

### 6.4 Candidate numeric fields — measured, unresolved (FILE)

These CAM fields carry numbers in damage-like ranges but have **no
labels in any decoded source**. Recorded here so the wiring lane can see
them and NOT mistake them for damage:

| Field | Presence | Values (measured this lane) | Why not damage (yet) |
|---|---|---|---|
| CAM **f2** | 7,282/14,999 (49%) | 255 sentinel (1,566); 10 (827), 90 (749), 1 (624), 50 (245), 11 (219), 2 (209), 7 (198), 20 (179), 30 (178), 91 (165), 40 (161), 5 (128), 3 (121), 100 (113), 25 (101)… | Present in 84% of TBD and 89% of unnamed records but only 21% of real-named moves — a damage field would be on combat moves, not on unnamed/system records. Clusters by name class (reversals→90, escapes→7, weapons→255, sync→10) suggest a **type/class code**, not damage. **Unresolved.** |
| CAM **f54** (nested pair) | 14,999/14,999 | Empty 5,350; (35,40) 3,616; single 40 (759), 30 (736), 50 (574); (35,35) 368; single 10 (354), 3 (341)… | Pair shape (35,40) suggests a range (min/max?) but of what is unknown. **Unresolved.** |
| CAM **f14** (5×u16) | 14,999/14,999 | Modal (15934,15934,62,0,7) 8,957; 201 distinct combos; 0x3E-pattern values | Looks like flags/bitfields, not a scalar stat. **Unresolved.** |
| CAM **f10** (7×u16) | 14,999/14,999 | All-zero 11,167; (112,0,…) 729; 244 distinct | Sparse flags/params. **Unresolved.** |
| CAM **f15** (2×u32) | 14,999/14,999 | (0,0) 8,817; (7,0) 477; (1,0) 378; (2³¹,0) 135 (flag bit); 1,067 distinct | Second element almost always 0; first looks like a small enum + one flag bit. **Unresolved.** |
| CAM **f18** (1×u32) | 14,999/14,999 | 0 in 14,270; 4 (129), 1 (71), 64 (66)…; 42 distinct | Near-constant 0. **Unresolved.** |
| CAM **f32/f35/f36/f55** (nested tables) | 14,999/14,999 | f32: 3-field tables 12,688 / 4-field 2,243 / 5-field 68 (top shapes (10,16,3) 9,385; (12,20,4) 2,240; (14,16,5) 65); f35/f36/f55 mostly empty placeholder tables | Fields point at empty tables in sampled records — placeholder/optional sub-records. **Contents unrecovered.** |
| CAM **f1 vs f4** | f1≠f4 in 4,981 | f4 sometimes = f1 (10,018), sometimes a different ID (incl. >65535 values like 66058, 69016, 26550122) | f4 is not a motion ID (exceeds the 0..65534 tile). **Unresolved** — possibly a linked/variant reference. |
| CAM **f3 / f5** | 14,998 / 14,998 | f3: 14,998 distinct (unique per record — likely a record hash/ID). f5: 9,692 distinct; top value 6588786786821377987 ×1,133 (likely a default/family hash) | 64-bit hashes; f5 "families" noted in SPEC (unrecoverable, §7). **Unresolved.** |
| Profile **f37 / f38** | 516 / 511 of 922 | f37: 5–99,953 (490 distinct); f38: 5–6,325 (424 distinct) | Small ints, could be IDs. **Unresolved.** |
| Profile **f49** | 922/922 | Always −1 | Constant sentinel. |
| Profile f4/f5/f21–f29/f31–f35/f45/f47/f48 | 922/922 | Values decrease by fixed steps across fields (f4−f5 = 84 exactly; f47 = f45 − 8) | **These are uoffsets (pointers), not stats** — the values are distances to nested tables. Do not read as attributes. |

**The 1,982-record subset (FILE):** exactly 1,982 CAM records have both
f17 = a 1-element table vector and f16 = a single u32 (4: 1,541; 3: 274;
2: 166; 1: 1); the other 13,017 have f17 empty. This subset is a
structurally distinct move class (possibly moves with a follow-up or a
linked sub-move) — its identity is unresolved.

**Strength order (BANNON-ALREADY, not 2K data):** the fill pipeline's
`STRENGTH_ORDER` (weak 0, strong 1, submission 1, special 2, finisher 3,
maximum 3, combo 1, system 1) is a Bannon pipeline ordering for slotting,
not a 2K26 file value. Do not cite it as 2K26 damage tiers.

### 6.5 Weight-shift in the clips — what the motion says (FILE, S11/S13)

What the files *do* carry about weight in motion:

- **Hips height tracks** per landed clip (`hips_start_m`,
  `hips_end_m`, `hips_min_m`, `hips_max_m` in `k26-clip-roles.json`) —
  the victim's vertical travel through a move, in metres. Roles were
  assigned from world-space FK (hips height + root travel).
- **Root travel** per clip (§4.2): ATK median 1.12 m, VIC 0.83 m, REV
  0.58 m; max 5.92 m (an ATK clip — a running throw).
- **Opponent tracks** (§4.5): the victim's root offset through the
  LIFT, in the attacker frame, with anchor/apex/impact/land frames.
- **LIFT/DLV split** (§4.5): the lift is a separate baked segment from
  the delivery — the engine can scale, interrupt, or fail the lift
  independently of the delivery.

**INFERENCE:** 2K26's "weight" in a move is expressed *kinematically*
(hips height, root travel, lift duration), not as a mass stat in the
move tables. A Bannon lift model driven off the LIFT segment + hips
track + the attacker's/victim's heights (f6, §6.2) is the closest
file-grounded approximation of weight-shift available.

### 6.6 Momentum / stamina / health (FILE — absence)

No momentum, stamina, health, or spirit-meter values exist in the
decoded 2K26 tables. Bannon's momentum/spirit meter, stun/daze gauges,
and health/stamina pacing are Bannon-side design
(`docs/controls_and_mechanics_spec.md`, §2) and must stay that way until
a 2K26 source for them is found. The nearest file evidence: slot 195
`Fighting Spirit Comeback` (a comeback *move*, not a meter) and the
taunt ranges (taunts build momentum in Bannon's design; in 2K26's data
they are just slotted moves).

---

## 7. Gaps — what the files DON'T say (Bannon must decide)

| # | Gap | Evidence of absence | Who decides |
|---|---|---|---|
| G1 | **Damage numbers.** No per-move damage in any table. | §6.1, §6.4 (f2/f54 unresolved, not damage) | Bannon: own damage model (§2 controls spec + physics study DI-09/DI-12) |
| G2 | **Weight / mass / weight classes.** No weight field; height only (§6.2). No lift gating, no weight-vs-strength formula. | §6.2, §6.3 | Bannon: own weight model (CPW lift-tax precedent is CPW's, not 2K26's) |
| G3 | **Momentum / stamina / health math.** No meters in the files. | §6.6 | Bannon: controls spec's meters stand |
| G4 | **Reversal windows.** No accept-window frames; only REV clip lengths (~1.85 s median). | §4.2, §5.2 | Bannon: window design (note owner veto on timing minigames — synthesis P-rules, §2) |
| G5 | **Stun / daze / down / pin-escape / submission-escape durations.** None in the files. | §4.6 | Bannon |
| G6 | **Finisher/signature designation.** No finisher vector; only positional block 38–47. | §3.1 | Bannon: own designation rules |
| G7 | **Combo chain step sequences.** 118 linker sets have names + hashes only; sequences unrecovered; hashes match no CAM record. | §5.1 | Bannon: chains-as-references design stands; arcade follow-up could hunt the chain payload in other tables |
| G8 | **2K26-slot → Bannon-engine-position bridge.** No mapping table in the files. | §3.5 | Bannon wiring lane |
| G9 | **Reach → grapple transition rule.** Reach moves exist; the trigger rule doesn't. | §3.3 | Bannon |
| G10 | **Phase transition rules** (Sync→Miss→Escape etc.). Vocabulary exists; rules don't. | §5.3 | Bannon |
| G11 | **CAM nested-table semantics** (f32/f35/f36/f54/f55, f2, f14, f10, f15, f18, f1-vs-f4, f3/f5, the 1,982-record subset). Fields measured, meanings unknown. | §6.4 | Arcade follow-up decode (schema recovery) — or Bannon proceeds without them |
| G12 | **CharProfile nested attributes.** Most profile fields are offsets/hashes; nested tables undecoded. Height (f6) is the only attribute recovered. | §6.2 | Arcade follow-up decode |
| G13 | **48 unnamed mids** used in real movesets but unnamed in every decoded source (busiest: 60115, 84 users, slots 189–190; 45559, 38 users, slot 166; 51328, 12 users, slot 88). | S15 VARIANTS-REPORT | Arcade: names may surface from a future decode; do not invent names |
| G14 | **2,211 unidentified reversal clips** of 2,432 reversal hashes; **3,461 named moves (42.4%) in no moveset**. | S14, §3.1 | Arcade: identification work; Bannon: the moves exist in the library regardless |
| G15 | **Official slot map.** Situation labels are inferred; the official map lives in the un-pulled Create-A-Moveset UI files (SPEC §5 gap G2). | S16 `fill_movesets.py` header | Arcade: pull the UI files, or Bannon accepts the inferred map |
| G16 | **Timing coverage.** Only 16/150 baked clips have measured contact/release phases; the rest default to 0.5. | §4.3 | Arcade: extend `compute_contact_timing` coverage |
| G17 | **Undecoded small tables.** `CAMoveSet_Blocker.jsfb` (root shape differs — dumper crashes); `MoveSetPatch.jsfb` semantics; `InvalidMovesetMoves.jsfb` single hash. | S5–S7 | Arcade: targeted decode (low priority — small files) |
| G18 | **Clip bank coverage.** 97 landed of 5,277 decoded of ~74k–84k estimated total clips; 5,890 records blocked on VM extraction (disk-gated). | S14 | Arcade: lane A conversion program (in flight) |
| G19 | **41 zero-fill slots + 73 stay-empty slots** have no situation evidence. | §3.2 | Bannon: `2k26_unused` compat flag exists for these (extended-slots §2.5) |
| G20 | **Entrance/victory/theme slots** (197, 299–307, 311–313) are wrestler-specific with no modal — no reusable system. | §3.2 | Bannon |

### HANDOFF NEEDS (sources that exist only outside this lane's reach)

- **H1 — `bannon-2k26-movesets/out/movesets_raw.json`** (673 real movesets
  as slot→move-ID arrays) and **`bannon-2k26-movesets/out/library/
  2k26-moves.json`** (14,999 records with display names): the per-slot
  move-ID attachment for `CharMoveSetDataTable.jsfb` was decoded there.
  This lane did not copy from that workdir (brief constraint). The repo
  already carries the derived products (`animit-move-slots.json`,
  `system_slots.json`, `real2k26_movesets.json` — Nakamura + Rock only),
  so Phase 2 can proceed; the raw file is needed only if Phase 2 must
  re-derive slot semantics. **Do not re-decode from the .jsfb — use the
  repo products.**
- **H2 — `moveset-library-2k/SPEC.md`** ("the 2K26 file truth",
  SPEC §1.4/§1.5/§2/§3/§4/§5 cited throughout the moveset-fill docs):
  **not found** — absent from local `~/workspace/moveset-library-2k/`
  (only `sources/` + `work/vm-data/` remain), the `moveset-library-2k`
  branch does not exist on origin, and the path 404s on main,
  `muse/web-upgrade`, and `muse/wrestling-arcade`. Its slot table
  (§1.4) survives in `fill_movesets.py` SLOT_RANGES (§3.1) and its
  gap list (§5) is partially quoted in the fill docs — but the full
  SPEC is unrecoverable from the repo as of this writing. Also missing
  locally: `work/cam_move_names.json`, `work/vm-data/slot_topmoves.json`,
  `work/moveset2k.ts` (all cited by the extended-slots evidence index).
  If any lane holds a copy, it should be landed under `docs/2k26-mechanics/`
  alongside this spec.
- **H3 — Handoff location for clips/spec is the repo** (`docs/2k26-mechanics/`
  for this spec, confirmed 2026-11-23 ~19:43). Clip handoff location was
  still open at write time — the parent coordinator holds that answer.

---

## 8. Discrepancies flagged (not silently resolved)

| # | Conflict | Sources |
|---|---|---|
| D1 | Distinct mids in movesets: **5,441** (VARIANTS-REPORT) vs **5,443** (`animit-move-slots.json` `motions`). Off by 2. | S15 vs `assets/moves/2k26/animit-move-slots.json` |
| D2 | Slot 203 modal: **"Giant Rope Climb"** (`system_slots.json`) vs **"Normal Rope Climb"**, mid 155 (`system_move_table.json`). Same slot, different display name for (probably) the same move. | S16 |
| D3 | Character counts: **936** charIds in inventory vs **922** profiles vs **673** movesets. | S15 vs S3 vs S2 |
| D4 | Distinct base names: **5,352** (SPEC, quoted) vs **5,351** (extended-slots recount). One-name regex edge. | `BANNON-EXTENDED-SLOTS.md` App. B |
| D5 | KoC2 differing-variant wrestlers: **24** (SPEC) vs **26** (two independent recounts). | `BANNON-EXTENDED-SLOTS.md` App. B |
| D6 | VPW2 "2,543 unique moves" (SPEC/K1) not reproduced from M1 files (934 names / 1,039 name+category / 1,087 name+anim / 1,101 anim IDs). | `BANNON-EXTENDED-SLOTS.md` App. B |
| D7 | Slots 325–349 "0.0% fill" (SPEC) vs 4 assignments (slots 339–342) = 0.02% in `slot_topmoves.json`. | `BANNON-EXTENDED-SLOTS.md` App. B |
| D8 | Local clone staleness: `move_clip_map.json` 241 entries (clone) vs 256 (origin main); `combat_clip_map.json` 119 vs 133 + 11 changed entries (the K26 re-maps). Any lane reading the clone alone will miss the K26 strike wiring. | §0 (this lane's diff) |

---

## 9. Evidence index — every source, where to find it

Repo files verified via the GitHub API on origin (branch + blob SHA at
read time). Local files measured on this VM.

| ID | File | Branch / location | SHA / size |
|---|---|---|---|
| S1 | `moveset-library-2k/work/vm-data/cam_moves.json` (+ `CAMMoveData.jsfb`) | local `~/workspace/moveset-library-2k/work/vm-data/` | 5,011,632 B / 3,698,880 B |
| S2 | `CharMoveSetDataTable.jsfb` | local, same dir | 5,230,920 B |
| S3 | `CharProfileTable.jsfb` | local, same dir | 670,216 B |
| S4 | `MoveSetComboLinkersTable.jsfb` | local, same dir | 5,304 B |
| S5–S7 | `MoveSetPatch.jsfb` / `InvalidMovesetMoves.jsfb` / `CAMoveSet_Blocker.jsfb` | local, same dir | 536 / 56 / 272 B |
| S8 | `assets/moves/2k26/motion-areas.json` | main | `b03c262935d8`* |
| S9 | `assets/moves/2k26/clip-catalog.json` | main | `cf01c0542839`, 2,061,547 B |
| S10 | `assets/moves/2k26/k26-baked-manifest.json` | main | `9ba0436433a2`, 50,841 B |
| S11 | `assets/moves/2k26/k26-clip-roles.json` | main | `3cd7824dac68`, 35,784 B |
| S12 | `assets/moves/2k26/k26-contact-timing.json` | main | `93842be88b87`, 4,494 B |
| S13 | `assets/moves/2k26/k26-opponent-tracks.json` | main | `72a9e9ec2b2e`, 380,268 B |
| S14 | `assets/moves/2k26/animit-coverage.json`, `linkage-index.json`, `animit-move-slots.json` | main | `5d892c3f005f` / `7e957dafa2d2` / `27f227c52b73` |
| S15 | `docs/moveset-fill/VARIANTS-REPORT.md`, `pin-plan.json`, `2k26-mapping.json` | `muse/wrestling-arcade` | `1edd2f984fc4` / `761355f65afc` / `3b81cfa0c561` |
| S16 | `docs/moveset-fill/fill_movesets.py`, `system_slots.json`, `system_move_table.json`, `real2k26_movesets.json`, `BANNON-EXTENDED-SLOTS.md`, `FILL-REPORT.md` | `muse/wrestling-arcade` (fill docs also on main) | `b7e954bb477c` (slots doc) |
| S17 | `assets/moves/move_clip_map.json`, `combat_clip_map.json` | main | `849172bf8e7b` / `30bb53069879` |
| §2 | `docs/controls_and_mechanics_spec.md` | main | `e0e480318679` |
| §2 | `docs/handoff/web-upgrade-physics-study.md`, `web-upgrade-physics.md` | main | `d5022367986e` / `68cbbbbed294` |
| §2 | `docs/physics-references/` (4 files) | main | synthesis `b3b9cab5cb2a` |
| §2 | `godmode/BIOMECHANICAL_SIMULATION_SPEC.md` | main | `cb5cd982285e` |
| §2 | `.claude/agents/combat_subagent.md`, `physics_subagent.md` | main | `94e08af9568e` / `98da128da8a7` |

\* `motion-areas.json` was read via API but its blob SHA was not recorded
in this lane's notes — re-fetch to confirm. All other SHAs above are the
blob SHAs returned by the contents API at read time.

**Lane workdir (analysis scripts + fetched copies, not for landing):**
`~/workspace/arcade-fight-move-2k26/lane-mechanics/` —
`gh_read.py` (read-only API fetcher), `jsfb_walk.py` (recursive .jsfb
walker built on `~/workspace/2k26-extraction/jsfb_fields.py`),
`api-reads/` (all API-fetched files), `LOG.md`.

---

## Appendix A — The 358-slot quick table (situation only)

```
0-2    standing strike (light)      122-123 rope-assisted strike
3-5    standing strike (heavy)      124     running rope attack
6-7    running strike               125-127 rope-hung grapple
8-11   running grapple              128     rope choke/grapple
12-22  front grapple                130-136 apron grapple/strike
23-32  rear grapple                 138-143 middle-rope dive
33-34  corner grapple (light)       144-149 top-rope dive
35-37  top-rope grapple             150-153 springboard dive
38-41  front grapple (power) ★      156-160 slingshot/springboard
42-44  avalanche grapple ★          163-168 outside dive
45-47  front grapple (power) ★      171-176 submission hold
48-49  kneeling strike              177-178 pin
50-55  kneeling grapple             184-192 carry/power grapple
57-61  ground strike (seated)       220     submission hold (limb)
62-68  ground strike                225-227 power grapple
69-73  ground limb attack           229-230 power grapple
74-81  ground grapple (face-up)     238-240 top-rope dive (grounded)
83-86  ground grapple (face-down)   241-251 taunt
87-89  rebound grapple              255-279 taunt
92-93  whip counter grapple         283-294 taunt
94-97  carry grapple                296-298 taunt
98-99  corner strike
100-107 corner grapple (heavy)      ★ = finisher block (38-47)
108,114 corner running attack
109-111 ring post grapple           System slots: 82, 90-91, 137, 170,
112-113 corner choke                193, 195-196, 198-204, 205-218,
116-119 top-rope grapple (superplex) 221-224, 228, 232, 234, 237,
120    rope choke                   252-254, 280-282, 295, 308-313
121    tree of woe strike
```

## Appendix B — The 118 combo-linker sets (FILE, S4)

Triple H 1, Triple H 2, Triple H 3, Powerhouse 1, Powerhouse 2,
Powerhouse 3, Rey Mysterio 1, Rey Mysterio 2, Rey Mysterio 3,
John Cena 1, John Cena 2, John Cena 3, Technician 1, Technician 2,
Technician 3, Kofi Kingston 1, Kofi Kingston 2, Kofi Kingston 3,
Gold Standard, Striker 1, Striker 2, Striker 3, The Miz 1,
Technician 4, Puma Combo, SoCal Samoan 1, SoCal Samoan 2,
SoCal Samoan 3, Tyler Breeze 1, Get These Hands 1, Get These Hands 2,
Get These Hands 3, Charlotte 1, Charlotte 2, Charlotte 3, Asuka 1,
Asuka 2, Asuka 3, Rude Man Combo 1, Rude Man Combo 2, Rude Man Combo 3,
Johnny Gargano 1, Johnny Gargano 2, Johnny Gargano 3,
Cedric Alexander 1, Cedric Alexander 2, Cedric Alexander 3,
Aleister Black, High Flyer 1, High Flyer 2, High Flyer 3,
Angelo Dawkins 1, Future Shock 1, Future Shock 2, Ivar 1, Ivar 2,
Ivar 3, Erik 1, Erik 2, Erik 3, Humberto Carrillo 1,
Humberto Carrillo 2, Humberto Carrillo 3, Technician 8, Technician 9,
Technician 10, Without Limit 1, Without Limit 2, Without Limit 3,
Days End 1, Days End 2, Days End 3, Striker 5, Striker 6, Striker 7,
Nakamura 1, Seth Rollins 1, Seth Rollins 2, Seth Rollins 3,
Iyo Sky 1, Iyo Sky 2, Iyo Sky 3, Withdrawal, Iconic 1, Iconic 2,
Iconic 3, Eddie Guerrero 1, Memphis King 1, Memphis King 2,
Memphis King 3, Booker T 1, Booker T 2, Booker T 3, Apollo Crews 1,
Apollo Crews 2, Apollo Crews 3, Tommaso Ciampa 1, Road Dogg 1,
Road Dogg 2, Road Dogg 3, Kiwi Cutie 1, Kiwi Cutie 2, Kiwi Cutie 3,
Technician 5, Technician 6, Technician 7, Striker 8, Striker 9,
Striker 10, Brawler 1, Brawler 2, Brawler 3, Vader 1.
(113 named + 5 unnamed records = 118. Trailing spaces in two source
names — `Without Limit 3  `, `Withdrawal ` — preserved in the file.)

## Appendix C — Clip-bank numbers at a glance (FILE)

- Clip records: 11,343 (151 files), all 60 fps; frameValue median 257
  (4.28 s), mean 375 (6.25 s).
- Landed AnimIT: 97 source → 150 baked (97 full + 24 LIFT + 24 DLV +
  5 windowed strikes); baked durations median 3.90 s.
- Roles: ATK 46 / VIC 27 / REV 23 / ENT 1 (source); baked ATK 75 /
  VIC 51 / REV 23 / ENT 1.
- Contact timing measured: 5 strikes + 11 grapples (table in §4.3).
- Bank reconciliation: 8,321 library moves; 6,792 library motion IDs;
  1,375 CAM motions with no library entry; 292 nonmove motions; 5,263
  convertible clips; 5,277 in hand / decoded; 97 landed; full-bank
  estimate 73,986–84,138 clips.
- Reversals: 2,353 clip records, 2,432 distinct hashes, 221 identified.
- Moves in movesets: 5,810 of 8,321 library moves (69.8%); 5,405 of
  8,459 motions in movesets.
