# K1 — AKI move study: IK / positioning / reaction (No Mercy + VPW2)

**Lane:** K1 (AKI bank), Bannon verify-and-complete program · **Date:** 2026-11-19
**Branch / PR:** `muse/k1-aki-move-study` — [PR #139](https://github.com/mhvnsnt/Bannon/pull/139) (open, NOT merged; commit `f28a01f5`, 216 files, +3,002,969 lines)
**Output in repo:** `assets/moves/ik/aki/` (216 files, 60 MB)

Mars's directive (2026-11-19 ~18:13): *"study all the wrestling moves from
all of the games to help you get the ik and the positioning and the reaction
... to help build all our animations for all our moves."* His words: *"a lot
of hand tooling and guessing and amateur b******* went into this game that
using real commercial game stuff is going to fix."*

This lane derives per-move IK, positioning, and receiver-reaction data from
the real AKI animation banks — every number comes from a clip, nothing is
hand-tooled or invented. Where a move has no clip data it is a GAP, stated
plainly.

## Sources

| Source | What it is | Used for |
|---|---|---|
| No Mercy bank, 5,787 clips (W3c-corrected decode, game-exact) | `western-heart teardown/wwf-no-mercy/animations/` (push staging) | NM clip data (rotations, OM, FK) |
| VPW2 bank, 6,291 clips | `western-heart muse/jp-sourcing`, `teardown/virtual-pro-wrestling-2/animations/` | VPW2 clip data |
| M3 `universe_assignments.json` (1,626 base moves) | M3 lane work dir (current as of 18:20 EST — see note) | NM move list + clip roles/phases |
| M1 `assets/moves/vpw2/*.json` (98 wrestlers, 14,118 moves) + `move_anim_map.json` | M1 lane = Bannon PR #128 (verified identical) | VPW2 move list + pairings |
| Sibling converter `tools/aki/aki_to_bannon.py` | Bannon `muse/web-upgrade`, via GitHub API | FK — reused by import, not rebuilt |
| `signature_manifest.json` (46 clips) + `moveset_sources.json` registry | Bannon `muse/web-upgrade`, via GitHub API | Bannon-side clip refs (side-by-side) |
| M2 2K DataTable `DT_BannonMoves_2K.json` | Bannon main + PR #127 | The 175-move DataTable + AnimId join |

**Indexing check (task requirement):** the 0-based offset that affected
extracted models/textures does **NOT** apply to the animation bank. The old
0x19 shift (repo clip = game file + 0x19) was fixed by the W3c re-extract;
spot-checked frame counts match the verified values exactly (Rock Bottom
70f, Rock Bottom P2 68f, Stunner 36f, Spear 26f, Frog Splash 15f). Clip IDs
in this lane's output are game-exact.

**M3 universe version note:** M3's `universe_assignments.json` changed
mid-lane (18:20 EST): 1,648 → 1,626 base moves (11 P1-only and all 11
P2-only entries removed by M3's rebuild). This lane's output uses the
current 1,626-move universe. The task brief's "2,875 moves" figure does not
match any current count; the closest recounts are 2,900 distinct names in
mat-kings (2,871 excluding 29 placeholder/unused names) — see § Coverage.

## Coverage

### No Mercy

| Universe | Total | Full (P1+P2) | Partial (one side) | Gap (no data) |
|---|---|---|---|---|
| Base moves (M3 universe) | 1,626 | **605** (37%) | **1,021** (63%) | **0** |
| Name universe (mat-kings distinct names) | 2,900 | 563 (19%) | 2,337 (81%) | 0 |
| Menu entries (`nm_moves.json`) | 1,682 | — | — | 1 (no AnimID) |

NM partial breakdown (1,021): **782 single-performer** (strikes / solo
motion — no dedicated receiver exists by design), **220 P1-only** (no
dedicated P2 — running attacks and Irish-whip grapples, where AKI plays a
generic system-range reaction), **19 phase-only** (Repeat/Release/Win/
Break Up clips only, no base P1/P2).

The name universe counts phases as separate names (e.g. "German Suplex Pin
P1 (Repeat)" is its own name), which is why its full rate is lower — the
base-move universe is the rigorous count.

**NM gaps (explicit):** zero base moves lack clips entirely. The single
menu gap is one menu entry with AnimID −1 (see `no-mercy/gaps.json`).
The 19 phase-only and 220 P1-only moves are partials, not gaps — real clip
data exists for them.

### VPW2

| Universe | Total | Full | Partial | Gap |
|---|---|---|---|---|
| Unique moves (move_anim_map groups) | 2,543 | **1,512** (59%) | **1,031** (41%) | **0** |
| Moveset entries (98 wrestlers × slots) | 14,118 | **5,291** (37%) | **5,474** (39%) | **3,353** (24%) |

VPW2 partial breakdown (1,031 unique moves): 960 P1/single-only, 71
P2-only.

**VPW2 gaps — read this before quoting 3,353:** all 3,353 unlinked
moveset entries are **unnamed slots** (move_name null, 0 named). They are
empty/unused moveset slots (springboard, diving, apron, double-team and
reversal categories dominate), not real named moves missing clips. **Zero
named VPW2 moves lack clips.** The 52 distinct gap groups are listed in
`vpw2/gaps.json`; the largest are: (no category) 690, Springboard Standing
170, Grapple to Apron 160, Diving Attack to Ground 137, Diving Attack to
Standing 126, Rope Splash Attack 92, Corner Splash Attack 89, Springboard
Grounded 89, Run Evasion 88, Running Tope Feint 87, Rope Rebound Attack 87.

### Bannon 2K DataTable — the 175-move DataTable

`unreal/Content/Bannon/Data/DT_BannonMoves_2K.json`: 181 rows = **175
moves** + 6 Position entries (Irish Whip, Strong Irish Whip,
Collar-and-Elbow Lockup, Toss From Ring, Roll Into Ring, Apron Drag-Out).
This is the DataTable the brief's "175" refers to (181 − 6 = 175).

| Join | Full | Partial | Gap |
|---|---|---|---|
| **Main** (10 AnimId-wired rows) | **7** | **3** | **165** |
| **PR #127** (M2, 31 AnimId-wired rows) | **24** | **7** | **144** |

Join method is the row's own AnimId → NM file_id (M2's verified wiring);
the registry join added no further rows (registry library_move names that
match DT rows already carry AnimIds).

**Full on main (7):** Core Stunner, Piledriver, Multiple German Suplex,
German Suplex Pin, German Suplex, Frog Splash, Ankle Lock.
**Partial on main (3):** Gore, Spear, Senton Splash (attacker clip only —
Spear/Gore have no plain P2 by design; Senton Splash is a running ground
attack).

**Full added by PR #127 (+17):** Full Nelson Slam, Electric Chair Drop,
Reverse Suplex, Death Valley Driver, Full Nelson Face Drop, Tombstone
Piledriver, Brainbuster, Suplex, Guillotine Drop, Diving Headbutt,
Standing Armbar, Dragon Sleeper Hold, Sharpshooter, Running Knee Strike,
Eye Rake, Small Package, Backslide Pin.
**Partial added by PR #127 (+4):** Chokeslam, Roundhouse Kick, Low Blow,
Knee Drop.

**Gaps on main (165, explicit):** Apron 450, Armbar Verdict, Avalanche
Verdict, Backslide Driver, Backslide Pin, Backspin Spike, Barricade
Moonsault, Big Boot Toll, Boston Crab, Brainbuster, Broken Architect Bomb,
Broken Halo, Buckle Verdict, Butterfly Verdict, Camel Clutch Hold, Chair of
Judgment, Championship Strut, Chokehold Verdict, Chokeslam, Cobra Clutch,
Comet Fallaway, Corkscrew Comet, Corkscrew Splash, Corner Dropkick, Corner
Foot Choke, Corner Monkey Flip, Cranium Driver, Crowd Roar, Crucifix Bomb,
Crucifix Cradle, DDT, Deadlift Chokeslam, Deadlift German, Deadlift
Powerbomb, Deadlift Spinebuster, Death Valley Driver, Diving Crossbody,
Diving Elbow Drop, Diving Headbutt, Double Axe Handle, Dragon Sleeper Hold,
Elbow of Judgment, Electric Chair Drop, Elevated Crab, Executioner's Drop,
Eye Rake, Face Wash Stomp, Falling Leg Drop, Fault Line, Fireman's
Spinebuster, Forearm Smash, Full Nelson Face Drop, Full Nelson Slam, Full
Rotation, Gooseneck Hoist, Grapevine Choke, Gravity's Debt, Ground Pound
Fists, Ground-to-Air Suplex, Guillotine Drop, Half Crab Lock, Hamstring
Chop, High Angle Rolling Clutch Pin, Hip Toss Reversal, Indefinite
Suspension, Iron Anaconda, Jab Flurry, Japanese Rolling Clutch Pin, Kidney
Breaker, Kidney Stomp, Kimura Clause, Knee Drop, Knife-Edge Chop,
Knife-Edge Sermon, Lariat Takedown, Lateral Collapse, Leap of Faith, Leg
Stomp, Lifting DDT, Low Blow, Meteor Stomp, Middle Rope Stomp, Moonsault
Verdict, Mounted Elbow Drop, Mounted Hammer, Mudhole Liturgy, Package
Spinebuster, Phoenix Comet, Power of the Punch, Powerbomb, Pumphandle
Driver, Pumphandle Fall, Quadrant Lock, Rear Avalanche, Rear Facebuster,
Rear Skyfall, Rebound Powerbomb, Rebound Spinebuster, Reverse DDT, Reverse
Momo Clutch Pin, Reverse Suplex, Ring of Saturn, Rise and Shine, Roaring
Elbow, Roll-Up Counter, Roundhouse Kick, Running Big Boot, Running Knee
Strike, Running Leg Drop, Running Powerslam, Saturn Ring Bridge, Schoolboy
Roll-Up, Scorpio Lariat, Scorpion Clamp, Self-Destruct Headbutt,
Sharpshooter, Shooting Star Splash, Shoulder Reckoning, Shoulder Reckoning
Block, Shoulder Tackle, Showboat Dropkick, Showboat Slap, Sideswipe Falling
Power Bomb, Signature Pose, Silent Sleeper, Sit Down Power Bomb, Skyfall
Suplex, Sleeper Clamp, Sliding Dropkick, Slingshot Comet, Small Package,
Snake Eyes Drop, Snap DDT, Solar Flare, Spike Verdict, Spinning Back Fist,
Spinout Power Bomb Pin, Spiral Verdict, Springboard Bulldog, Springboard
Crossbody, Springboard Moonsault, Standing Armbar, Starfall Press, Stiff
Palm, Stomping Combo, Suicide Comet, Superkick, Superkick Verdict, Suplex,
Tap Protocol, Taunt the Fallen, The Structural Collapse, Throat Slash
Taunt, Tilt Slam, Tilt-a-Whirl Slam, Title Belt Pose, Toe Hold Twist,
Tombstone Piledriver, Top Rope Brainbuster, Tornado Snap, Turnbuckle Choke,
Turnbuckle Shoulder, Tusk Driver, Victory Roll, Wake-Up Call.

(PR #127 closes 21 of these — the 17 full + 4 partial listed above —
leaving 144 gaps. 39 DT rows have a normalized-name match to an AKI move —
recorded as `name_potential` in the coverage file, NOT counted as coverage:
a human must confirm the AKI move is the same move before it counts.)

### Bannon move library JSON (secondary)

| Library | Total | Full | Partial | Gap |
|---|---|---|---|---|
| `bannon_move_library.json`, `muse/web-upgrade` | 180 | 4 | 4 | 172 |
| `bannon_move_library.json`, main | 53 | 0 | 0 | 53 |

Web-upgrade full (4, via registry join): Core Stunner, Angle Slam, Frog
Splash, Ankle Lock. Partial (4): Spinebuster, Gore, Lou Thesz Press,
Rolling Thunder. Main's 53 names do not match any registry `library_move`
(the registry was built against the web-upgrade library names), so main
scores 0 — the DT is the meaningful DataTable target, not the main JSON.

## Headline findings — what the data shows that the guesses got wrong

Measured across the 2,117 full attacker+receiver pairs (both games):

1. **Falls run at ~2× real gravity.** For drops over 0.3 m (n=1,237),
   the game's fall time is half the free-fall time for the same drop
   (median ratio 1.95, mean 2.24). AKI slams the receiver down about
   twice as fast as physics would. If Bannon's physics uses real gravity
   timing for move falls, moves will feel floaty and slow next to the
   source games. Median max fall speed 9.4 m/s; fastest 39.9 m/s.
2. **Receivers do not bounce.** 1,999 of 2,117 pairs (94%) show zero
   post-impact bounce; 112 bounce once, 6 twice. The sell is a dead drop
   and stay down — not a bouncy ragdoll. Any bounce in Bannon's physics
   past the first impact is unfaithful to the source.
3. **The clips are trimmed to the action.** The receiver is already in
   motion by frame 2 (median reaction-start frame; 84% by frame 3).
   There is no wind-up or setup inside the move clips — the grapple
   setup is a separate system clip. Animations built from these clips
   must not add a wind-up the games never had.
4. **Most moves barely lift.** Median receiver lift (peak minus start
   pelvis height) is 0.07 m; mean 0.21 m; max 1.64 m. The big lifts are
   the exception: Rock Bottom peaks at 1.33 m, German Suplex Pin at
   1.24 m. A physics pass that lifts on every grapple is wrong — most
   AKI grapples are throws/takedowns from standing height.
5. **Hands and arms drive the moves, not the torso.** The #1 driving
   joint (largest rotation range) is a hand in 1,442 of 4,234 sides
   (RightHand 812, LeftHand 630), then the upper arms (985). The torso
   joints rarely lead. Same pattern on the sell side (receiver's #1 sell
   joint: hands 725, arms 854). IK effort belongs in the arms/hands and
   the OM (root) motion, not in spine bending.
6. **Pairs share a timeline — mostly.** P1 and P2 clips are the same
   length in 52% of pairs (1,092/2,117); P1 is longer in 29%, P2 longer
   in 19%. Don't assume equal lengths — the pair files record each
   side's frames separately.
7. **Half the No Mercy universe has no receiver clip by design.** 782 of
   1,626 base moves (48%) are single-performer; another 220 are P1-only
   (running attacks, Irish-whip grapples). AKI's engine plays a generic
   system-range reaction for these — confirmed structurally, not a
   research gap. This lane ships a system-reaction catalog (NM: 117 fall
   clips, 29 getups, 172 grounded, 834 standing; VPW2: 144 falls, 47
   getups, 238 grounded, 818 standing) classified by pelvis-height
   motion signature, since 1,307 of 1,353 NM system clips are unlabeled.
8. **Spear / Spinebuster / Lou Thesz Press have no plain P2.** Verified
   in the data (MOVE-ANIM-MAP § "No dedicated P2"): the nearest
   victim-side clips are the (Reversal 1) P2s, recorded as candidates in
   the move files, never as the pair. The sibling's signature batch
   already uses them that way (AKI_SPEAR_P1__RECV = 0x3BB9, the Reversal
   1 clip).
9. **Hand speeds reach 40 m/s.** The fastest hand whips in the bank hit
   ~40 m/s (Stunner P1 left hand). The clip pipeline's Spring3 targets
   must handle very fast joint motion — the converter's G2 gate already
   found this on the proof set; it holds across the bank.
10. **VPW2's 3,353 "gaps" are all unnamed slots.** Zero named VPW2 moves
    lack clips (see § Coverage). The gap count is a moveset-slot count,
    not missing content.
11. **NM and VPW2 share one calibration.** Stance OM-y: NM 42.94 units,
    VPW2 43.15 units; pelvis-height scale 0.02096 vs 0.02086 m/unit —
    the same engine, the same ruler. The sibling converter's NM method
    transfers to VPW2 directly (same 26 joints, same format).
12. **The pin is in the data.** German Suplex Pin's receiver ends at
    0.59 m pelvis height — held in the bridge, not flat on the mat
    (0.18 m for Rock Bottom's victim). The end pose distinguishes pins
    from throws without any label.

## Method

- **FK:** the sibling converter's `fk_clip` (rotation-only FK, 1-DOF
  hinges about assumed anatomical axes on top of Bannon REST), imported
  from `tools/aki/aki_to_bannon.py` (`muse/web-upgrade`) — reused, not
  rebuilt. Pelvis height from OM-y, scale calibrated per game on its own
  stance clip. Full FK run on all 12,078 clips (5,787 NM + 6,291 VPW2).
- **IK:** per-joint rotation deltas from the stance clip (unwrapped
  modulo 1024, one `[1,2,1]/4` despike pass), in degrees; driving joints
  = largest ranges; reach targets = FK hand/foot height, forward reach,
  speed in Bannon meters.
- **Pairing:** NM P1 at AnimID N pairs with P2 at N+1 of the same base
  move (verified on the 58-row verified map: Rock Bottom 1240/1241,
  Stunner 1228/1229, …). VPW2 P1 at anim_index N pairs with P2 at N+1,
  same category/move_number/move_name, labels `(P1)`/`(P2)` (M1's
  verified rule). Reversal P2s are candidates, never the primary pair.
- **Events:** lift peak = max receiver pelvis height; impact = lowest
  receiver pelvis after the peak; reaction start = first frame the
  receiver's body deviates from its frame-0 pose (pelvis >0.05 m or any
  joint >20°); bounce = post-impact OM-y rebounds ≥0.05 m.
- **Positioning keyframes:** start / lift_peak / impact / mid / end on
  the shared timeline (both clips start at t=0). Per-side pelvis height
  (m), OM travel (raw 10-bit units), FK pose (7 joints, Bannon meters),
  and `rel_height_m` (receiver − attacker pelvis height).
- **System reactions:** classified by pelvis-height motion signature
  (fall / getup / grounded / standing / crouch / transitional).
- **Validation:** schema checks on all 4,169 moves (required fields,
  coverage rules, keyframe completeness); all 6,267 clip refs resolve
  to real bank files; all 4,076 Bannon clip refs check out against the
  signature manifest; spot checks on Rock Bottom, Stunner, Spear, Frog
  Splash, Lou Thesz Press, German Suplex Pin, VPW2 Elbow (see
  `k1_validate.py` — all checks pass).

## Naming rule (Mars 2026-11-19 ~18:23)

Pulled moves keep their original names. Every move entry carries `name`
(original, unrenamed) and `display_name`. The display name adds
`(No Mercy)` / `(VPW2)` where the same base name also exists in another
source's move set — checked against M1's VPW2 movesets (Bannon PR #128,
verified identical to the local M1 build), M2's 2K DataTable (PR #127),
and the Bannon move library. Same-name moves in different categories of
one game get `, <Category>`; VPW2 same-name moves in one category with
different move numbers get ` #<number>`. Names unique to one source stay
bare. No two display names are the same (asserted at build; re-verified
from the files: 4,169/4,169 unique).

Collision counts: 186 base names shared NM↔VPW2, 30 NM↔2K DT, 24
VPW2↔2K DT; 210 NM names and 253 VPW2 names appear in more than one
category of their own game. Display-name stats: 547 entries carry a game
parenthetical, 1,266 a category suffix, 108 a VPW2 move number, 2,601
stay bare. Examples: `Chokeslam (No Mercy)` / `Chokeslam (VPW2, Front
Strong Grapple)` / `Chokeslam (VPW2, Front Running Grapple)`;
`Ankle Lock (No Mercy, Ground Leg Grapple (Facing Up))` /
`Ankle Lock (No Mercy, Special Ground Leg Grapple (Facing Down))` /
`Ankle Lock (VPW2)`.

## Files delivered

Under `assets/moves/ik/aki/` on branch `muse/k1-aki-move-study`:

| File(s) | Contents |
|---|---|
| `README.md` | Schema, method, naming rule, caveats |
| `index.json` | Coverage summary (all universes) + file manifest + naming stats |
| `no-mercy/by-category/*.json` (120 files) | 1,626 NM base moves with full IK/positioning/reaction |
| `vpw2/by-category/*.json` (88 files) | 2,543 VPW2 unique moves |
| `vpw2/movesets.json` | 98 wrestlers × 14,118 moveset entries (IDs + display names) |
| `vpw2/gaps.json` | 3,353 unlinked entries, 52 distinct groups (all unnamed) |
| `no-mercy/gaps.json` | 0 base-move gaps; 1 menu entry with no AnimID |
| `system-reactions/no-mercy.json` (1,353) / `vpw2.json` (1,478) | Generic receiver reactions by motion signature |
| `bannon-datatable-coverage.json` | DataTable (main + PR #127) + library (web-upgrade + main) coverage |

Every per-move file carries both refs for the side-by-side review: the
source-game clip (`clip_file`, western-heart path) and the Bannon-side
clip (`bannon_clip` — a converted JSON in `assets/moves/clips/` for No
Mercy, an M1 registry name for VPW2), plus `bannon_registry_uses`
(wrestler/slot/library_move). The viewer lane can pair mechanically; this
lane builds no viewer (per the addendum).

## Caveats

- OM-x/z are raw 10-bit units; their meter scale was never recovered
  (the sibling converter drops them in v1). Horizontal travel is
  comparable within a game, not across games, and not in meters.
- FK poses are per-performer local (root at origin, facing +X). The two
  sides of a pair are NOT in a shared world frame: the start offset
  comes from the grapple setup (engine data), and the receiver faces the
  attacker (opposite facing), which the bank does not encode.
  `rel_height_m` IS frame-independent and safe to use directly.
- Handedness (left/right) is UNVERIFIED — no label in either bank says
  left/right (converter G5). Mapping is identity by construction.
- All timings assume 60 fps (N64 display rate).
- Pivot/MV channels are not used — their geometric role was never
  recovered from the ROM player code. IK here is the rotation (PR)
  channels + OM.
- VPW2 Bannon clip names (`VPW2_ANIM_XXXX`) are M1 registry names only
  — no VPW2 clip JSONs have been converted into Bannon
  `assets/moves/clips/` yet (the sibling converter is No Mercy-only).
- The 2K DataTable coverage uses main's 10 AnimId wirings; PR #127's 31
  are M2's unmerged work, reported as the delta.

## Open items / follow-ups

1. **VPW2 conversion run** — the sibling converter (or a VPW2 run of
   it) needs to produce `VPW2_ANIM_*.json` clips before the VPW2
   side-by-side views can use converted Bannon clips. The calibration
   transfers directly (finding 11).
2. **Viewer lane** — builds the side-by-side views from these files
   (`clip_file` + `bannon_clip` per move).
3. **Handedness** — needs footage comparison (converter G5).
4. **OM-x/z meter scale + pivot/MV geometry** — needs the ROM player
   code; until then, horizontal positioning stays in raw units.
5. **M3 universe drift** — M3's universe changed mid-lane (1,648 →
   1,626). If M3 rebuilds again, re-run `k1_assemble.py` (inputs are
   read fresh each run; Stage A clip summaries are cached in `build/`).
6. **DT wiring** — 165 of 175 DT moves have no AKI wiring on main.
   39 have a normalized-name match to an AKI move (`name_potential` in
   the coverage file) awaiting human confirmation; the rest are Bannon
   canon names with no AKI equivalent, or need M2-style AnimId wiring.
