# M2 — 2K DataTable animation wiring (UE side)

**Lane:** M2 moves (2K DataTable animation wiring). **Date:** 2026-11-19 ~18:06–19:00 EST.
**Directive (Mars, 2026-11-19 ~18:02):** "let's start getting the actual moves
from the actual games wired up and then adding our physics on top of them."
The moves are the choreography; Bannon's physics goes ON TOP.

**Branch:** `muse/m2-datatable-anim` (from main `e3f2d4b0`)
**PR:** [#127](https://github.com/mhvnsnt/Bannon/pull/127) — open, mergeable, **NOT merged** (Mars reviews first)
**Commit:** `6f693129` — 2 files, +338/−239

## Before / after (live main vs this PR)

`unreal/Content/Bannon/Data/DT_BannonMoves_2K.json` — 181 rows (175 moves + 6 positions), unchanged count.

| Field | Before (main) | After (PR #127) |
|---|---|---|
| AnimId filled | 10 | **31** (+21) |
| DamageIndex ≥ 0 | 0 | **31** (+31) |
| AnimConfidence High | 9 | 9 (unchanged) |
| AnimConfidence Medium | 1 | 22 (+21) |
| AnimConfidence None | 171 | 150 |
| MoveMontage filled | 0 | 0 — **blocked** (see below) |
| GrappleScenePath filled | 0 | 0 — **blocked** (see below) |
| PreviewThumbnail filled | 0 | 0 — **blocked** (see below) |

31 rows touched, linkage fields only: `AnimId`, `AnimFileId`,
`AnimConfidence`, `DamageIndex`, `SpiritGain`, `SpiritDrain`,
`BloodChance`, `KOChance`, `HeadDamage`, `BodyDamage`, `ArmDamage`,
`LegDamage`, `MoveType`, `AkiMenuLabel`. Every other field on every row is
byte-identical (verified by field-by-field diff). The 10 hand-verified
links were never overwritten — their AnimId/AnimFileId/AnimConfidence are
exactly as the No Mercy lane set them; they only gained damage + menu label.

## Per-source breakdown (where the 21 new links came from)

| Source | AnimId links | DamageIndex | Notes |
|---|---|---|---|
| **No Mercy move table** — western-heart main, `teardown/wwf-no-mercy/moves/moves.json` (1,682 entries: the game's own move→anim_id data) | **21** | 21 of the 31 | 19 exact-name matches with a single AnimID; 2 resolved by the 2K row's own required position (see below). All Medium. |
| **No Mercy damage table** — western-heart main, `teardown/wwf-no-mercy/moves/move-damage.json` (2,136 rows) | — | **31** (all linked moves) | Via each NM entry's `damage_info` pointer; values copied verbatim. |
| **61-row AKI anim map** — `DT_BannonMoveAnimMap_AKI.json` on main (parsed from western-heart `MOVE-ANIM-MAP.md`) | 0 new | — | Already fully written back by PR #106. Its other 29 MoveIds yield nothing (see below). |
| **"58-row" No Mercy map** | — | — | Same source as the 61-row map, counted two ways: MOVE-ANIM-MAP.md has 46 master-table rows + 12 Rock validation rows = 58 move→AnimID rows; the parsed DT has 61 clip rows because the frog-splash extra row (1 MD row) expands to 3 DT rows. Not a second map. |
| **move_clip_map.json** (235 web-engine clips, branch `wwe2k-wireup`) | 0 | 0 | No AnimID field anywhere (clip/engine/score only). See below. |
| **2K19 YANM clips** (W4: western-heart PR #1775 + Bannon PR #121) | 0 | 0 | Decode is structural; no clip is identified as a named move. See below. |

## The 21 new AnimId links (all Medium)

Machine-matched against the No Mercy move table itself. The table's
`anim_id` values were spot-checked 8/8 against the hand-verified map
(Stunner 1228, German 01 1360, German Pin 1416, Multiple German 1649,
Piledriver 01 191, Frog Splash 3517, Spear 2200, Senton 01 3468 — exact).
Medium = right move, best pick, visuals unconfirmed by hand.

| 2K move | No Mercy move | AnimId | Clip file | DmgIdx | NM menu |
|---|---|---|---|---|---|
| `backslide_pin` | Backslide Pin | 673 | anim_35C3.npy | 84 | [Move Names] Front Grapple Strong |
| `brainbuster` | Brainbuster | 775 | anim_3629.npy | 96 | [Move Names] Front Grapple Strong |
| `chokeslam` | Chokeslam | 3614 | anim_4140.npy | 48 | [Move Names] Running Front Grapple |
| `death_valley_driver` | Death Valley Driver | 415 | anim_34C1.npy | 82 | [Move Names] Front Grapple Strong |
| `diving_headbutt` | Diving Headbutt | 3541 | anim_40F7.npy | 80 | [Move Names] Flying Attack Strong Laying Opponent |
| `dragon_sleeper_hold` | Dragon Sleeper Hold | 3003 | anim_3EDD.npy | 40 | [Move Names] Upper Body Sitting Up Ground Grapple |
| `electric_chair_drop` | Electric Chair Drop | 1398 | anim_3898.npy | 98 | [Move Names] Back Grapple Special |
| `eye_rake` | Eye rake | 95 | anim_3381.npy | 32 | [Move Names] Front Grapple Weak (A) |
| `full_nelson_face_drop` | Full Nelson Face Drop | 1414 | anim_38A8.npy | 96 | [Move Names] Back Grapple Special |
| `full_nelson_slam` | Full Nelson Slam | 1374 | anim_3880.npy | 80 | [Move Names] Back Grapple Strong |
| `guillotine_drop` | Guillotine Drop | 3747 | anim_41C5.npy | 48 | [Move Names] (Apron) Strong Grapple From Apron |
| `knee_drop` | Knee Drop | 3463 | anim_40A9.npy | 35 | [Move Names] Running Ground Attack |
| `low_blow` | Low Blow | 2643 | anim_3D75.npy | 16 | [Move Names] Recovering Attack |
| `reverse_suplex` | Reverse Suplex | 1342 | anim_3860.npy | 80 | [Move Names] Back Grapple Strong |
| `roundhouse_kick` | Roundhouse Kick | 3772 | anim_41DE.npy | 16 | [Move Names] (Apron) Apron Attack to inside |
| `running_knee_strike` | Running Knee Strike | 375 | anim_3499.npy | 48 | [Move Names] Front Grapple Strong |
| `sharpshooter` | Sharpshooter | 3260 | anim_3FDE.npy | 24 | [Move Names] Special Ground Grapple Facing Up (Feet) |
| `small_package` | Small Package | 569 | anim_355B.npy | 84 | [Move Names] Front Grapple Strong |
| `standing_armbar` | Standing Armbar | 897 | anim_36A3.npy | 40 | [Move Names] Front Grapple Strong |
| `suplex` | Suplex | 145 | anim_33B3.npy | 48 | [Move Names] Weak Grapple (B) |
| `tombstone_piledriver` | Tombstone Piledriver | 1270 | anim_3818.npy | 131 | [Move Names] Front Grapple Special |

Two of the 21 were ambiguous names, resolved only because the 2K row's own
required position excludes every other candidate:

- `reverse_suplex` — NM has two "Reverse Suplex" entries (Front Grapple
  Strong 369, Back Grapple Strong 1342). The 2K move requires Rear
  (`STANDING_REAR`, `RequiredFacing: Rear`), so only the back-grapple entry
  can be the same move → 1342.
- `knee_drop` — NM has two "Knee Drop" entries (Running Ground Attack 3463,
  Flying Attack Strong 3553). The 2K move is a grounded Face-Up attack
  (Power 34, no top-rope context), so the flying/top-rope variant is a
  different move type → 3463.

Context notes on the rest: `chokeslam` is NM's only chokeslam but a
*running* front grapple; `guillotine_drop` and `roundhouse_kick` are NM
apron-context moves; `low_blow` is a recovering (getting-up) attack in NM.
The move name matches exactly and uniquely in each case — Medium covers
the context gap.

## The 10 hand-verified links (AnimId untouched; damage + menu label added)

| 2K move | No Mercy move | AnimId | Conf | DmgIdx | NM menu |
|---|---|---|---|---|---|
| `ankle_lock` | Ankle Lock | 3210 | High | 24 | [Move Names] Lower Body Facing Up Ground Grapple |
| `core_stunner` | Stone Cold Stunner | 1228 | High | 130 | [Move Names] Front Grapple Special |
| `frog_splash` | Frog Splash | 3517 | High | 84 | [Move Names] Flying Attack Weak Laying Opponent |
| `german_suplex` | German Suplex 01 | 1360 | High | 80 | [Move Names] Back Grapple Strong |
| `german_suplex_pin` | German Suplex Pin | 1416 | High | 84 | [Move Names] Back Grapple Strong |
| `gore` | Spear | 2200 | High | 48 | [Move Names] Running Attack (Opp standing) |
| `multiple_german_suplex` | Multiple German Suplex | 1649 | High | 80 | [Move Names] Back Grapple Special |
| `piledriver` | Piledriver 01 | 191 | High | 64 | [Move Names] Weak Grapple (B) |
| `senton_splash` | Senton Splash 01 | 3468 | Medium | 16 | [Move Names] Running Ground Attack |
| `spear` | Spear | 2200 | High | 48 | [Move Names] Running Attack (Opp standing) |

Damage for all 31 linked moves comes from the NM damage row each move
entry points at (`damage_info` → `damage_index`; `damage_index` == row
position verified for all 2,136 rows). Spirit/Blood/KO + Head/Body/Arm/Leg
+ MoveType are copied verbatim, following the converter's own AKI import
precedent (`spirit_drain` kept as stored — note two damage rows, 16 and 24,
store a *positive* `spirit_drain` of +3 while the rest are negative; copied
as-is, not "fixed"). The raw game damage numbers are small/odd in places
(e.g. Stunner `damage: 2`) — that is the source game's own data, recorded
faithfully, not rescaled. The full damage table itself is NOT in Bannon
(it lives in western-heart at the path above); the filled split fields make
each linked row self-contained.

## Still unlinked: 144 moves — why

- **~135 have no No Mercy counterpart at all.** Most of the 175 are
  Bannon-canon names (`shoulder_reckoning`, `solar_flare`, `spike_verdict`,
  `tap_protocol`, …) or 2K-library names NM never had (`superkick` — NM has
  no superkick; `figure four` — NM has none; `backbreaker` — NM has none).
  No Mercy is one game from 2000; it cannot cover a 175-move 2K library.
  These wait on other games' move tables (VPW2/KoC2 — same AKI engine and
  AnimID convention — or identified 2K19 clips).
- **Deliberately skipped ambiguous cases** (a link here would be a guess):
  - `boston_crab` — NM has two Boston Crabs (facing-up 3240, facing-down
    3360). The 2K row's `RequiredOpponentState: GroundedFaceUp` is a
    template default shared by nearly all ground subs, not a discriminating
    signal. No pick made.
  - `ddt`, `lifting_ddt`, `snap_ddt` (+ `spike_verdict`, `tornado_snap`,
    `full_nelson_face_drop` is linked) — NM has no plain "DDT", only
    DDT 01/02/03 (unlabelled variants) and named DDTs. No verified pick.
  - `powerbomb` + all powerbomb variants — NM has no plain "Powerbomb",
    only Powerbomb Pin 01–09, Snap Powerbomb 01–03, Jackknife, etc.
  - `double_axe_handle` — 4 NM candidates; two Sitting Ground Attack
    entries both fit and cannot be distinguished.
  - `forearm_smash` — 3 NM candidates, none a standing front strike
    (back grapple / back turnbuckle / running attack).
  - `camel_clutch_hold` — NM has "Camel Clutch" but no "Camel Clutch
    Hold", and NM itself treats "Hold"-suffixed names as distinct moves
    ("Dragon Sleeper" vs "Dragon Sleeper Hold" are separate entries).
    Not asserted equal.
  - AKI-map leftovers with no 2K counterpart: Angle Slam, Rock Bottom,
    Lou Thesz Press, People's Elbow, Rock taunts, Rock Spinning DDT,
    spinning wheel/heel kicks, generic `spinebuster` (2K has four
    *specific* spinebusters, no plain one — the generic clip is none of
    them), numbered German/Piledriver/Senton variants (visuals
    unconfirmed, no 2K variant identified).

## Why the other two named sources contributed 0 links

- **move_clip_map.json** (235 entries, `wwe2k-wireup`): it maps 2K display
  names to *web-engine* clip names (`clip`/`engine`/`score` — no AnimID
  field exists anywhere in it). 153/175 2K moves appear in it, 43 point at
  `WRESTLING_*` FBX clips — but those are 6 clips reused as scored
  auto-matches with known false friends (Core Stunner → `WRESTLING_SUPLEX`
  at score 9; Schoolboy Roll-Up, Sleeper Clamp also on WRESTLING clips),
  33 sit on the `'Climbing A Rope'` placeholder, 26 score ≤ 5. The DT's
  AnimId is AKI-bank-specific and the DT has no field for a web clip name,
  so there is nothing honest to write from this map. The 6 real FBX
  two-performer clips (Suplex, GermanSuplex, BrainBuster, Chokeslam, DDT,
  Tombstone) live in the web engine; a DT field for non-AKI clip linkage
  would be a schema change for a later lane.
- **2K19 YANM clips** (W4): the decode is structural — 18,862 moves clips
  unpacked, frame counts + rotation tracks decoded, 1 animated validation
  GLB (ch10002 + kick clip `00100000`, 110 frames). No clip is identified
  as a named move, characters are unidentified hash IDs, and western-heart
  PR #1775 + Bannon PR #121 are both still open. Even identified, a 2K19
  clip has no AKI AnimID, so it could not fill AnimId as the schema stands.

## Blocked (recorded, not faked)

- **MoveMontage / GrappleScenePath / PreviewThumbnail: still empty on all
  181 rows.** No UE montages, CAS scene assets, or thumbnails exist (0
  `.uasset` files in the repo). Blocked on the first UE compile + montage
  authoring (audit gap W4/W5). The schema itself says MoveMontage is a
  display/legacy field — the engine drives moves through physics, not
  canned montages — so this does not block the retarget lane, which reads
  AnimId.
- **No anim-map rows added for the 21 new links.** `GetAnimPairForMove`
  reads `DT_BannonMoveAnimMap_AKI.json`, and the 21 have no rows there yet
  (same pre-existing gap as `spear`). The victim (P2) clip is unverified
  for them — P1/P2 adjacency is "usually", with documented exceptions
  (gore/spear, spinebuster, Lou Thesz Press have no plain P2) — and the
  map is the No Mercy lane's hand-verified artifact. Adding P1-only rows
  is follow-up for the retarget lane; the moves-table AnimId is the
  documented quick lookup and is sufficient for it.
- **The full AKI damage table is not in Bannon** (`DT_BannonMoves_AKI.json`
  was never pushed, by the lane's decision). DamageIndex values point at
  western-heart's `move-damage.json`; the per-row split fields carry the
  values so linked rows are self-contained.

## DefaultMoveset — no change needed

The task asked to update `DefaultMoveset_2K.json` only if the linkage
changed which moves validate. It does not: ValidateMoveset
(`BannonMovesetDataLibrary.cpp:390`) checks slot existence, move-id
existence, and counts — none of which this PR touches (MoveIDs and slots
are unchanged). Replicated in Python from the C++ source: identical
results before and after — the single issue is the pre-existing
`Unknown slot in the moveset: carry_firemans` (PR #115, W1 lane, still
open). DefaultMoveset left untouched.

## Files changed in the PR

1. `unreal/Content/Bannon/Data/DT_BannonMoves_2K.json` — 31 rows, linkage
   fields only (+234/−234 lines; same `indent=1` dump as the converter).
2. `unreal/Tools/convert_moveset_to_ue.py` (+104/−5) — so a converter
   re-run reproduces this PR instead of wiping it:
   - `AKI_ANIM_JOIN_2K_TABLE` — the 21 new links (all Medium), with
     per-entry source comments. Hand-verified `AKI_ANIM_JOIN_2K` always
     wins on conflict (there is no overlap).
   - `AKI_DAMAGE_JOIN_2K` — the 31 damage joins (damage index, spirit,
     blood/KO, limb split, move type, menu label), machine-generated
     from the verified tables.
   - `link_aki_anims` extended to apply all three joins; returns
     `(linked, damaged)`; main()'s report line updated.

## Verification (all in-lane; no UE compile — no toolchain in the sandbox)

- JSON parses; 181 rows; row set identical; only the 14 linkage fields
  changed, on exactly 31 rows.
- `AnimId + 0x3322 == clip file id` asserted for every one of the 31 links
  (the No Mercy lane's proved numbering rule).
- Every damage value cross-checked against the raw damage table verbatim
  (including sign).
- Edited converter round-trips the new JSON exactly: importing it and
  running `link_aki_anims` on the original rows reproduces
  `DT_BannonMoves_2K.new.json` byte-for-byte in content (31 linked,
  31 damaged).
- ValidateMoveset (Python replication of the C++ logic) identical
  before/after.
- PR #127 verified live after push: open, mergeable, 2 files, base main.

## Follow-ups (not this lane)

- **Side-by-side move review (Mars, 2026-11-19 ~18:13):** study all moves
  from all games, build Bannon's animations from the real game data, and
  show Mars side-by-side views (Bannon vs source game) move by move so he
  confirms each one looks right. The 21 Medium links are the first
  candidates — their visuals are unconfirmed by hand, and that review is
  what would promote them to High.
- P1-only anim-map rows for the 21 (needs a P2 decision per move).
- VPW2/KoC2 move tables (same AKI AnimID convention) for the ~135 moves
  No Mercy cannot cover; 2K19 clip identification for the rest.
- A DT schema field for non-AKI clip linkage (the 6 FBX wrestling clips
  + future 2K19 clips) if the retarget lane needs it.
- First UE compile + montage authoring (unblocks MoveMontage /
  GrappleScenePath).

## Work files (lane-local, not in the PR)

- `lanes/moves-m2/work/build_links.py` — the link builder (sources,
  rules, assertions; re-runnable).
- `lanes/moves-m2/work/link_report.json` — machine-readable per-link
  report (31 links with all values).
- `lanes/moves-m2/work/` — fetched sources: `DT_BannonMoves_2K.json`
  (main), `DT_BannonMoveAnimMap_AKI.json`, `MOVE-ANIM-MAP.md`,
  `moves-nm.json`, `move-damage-nm.json`, `nm-anim-manifest.json`,
  `move_clip_map.json`, `convert_moveset_to_ue.py`,
  `BannonMovesetDataLibrary.cpp`, `BannonMoveData.h`.
