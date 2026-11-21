# M3 — No Mercy moves → Bannon

**Lane:** moves-m3 (Bannon verify-and-complete program)
**Branch:** `muse/m3-nomercy-moves` (off Bannon `main` @ `e3f2d4b0`)
**PR:** [#137](https://github.com/mhvnsnt/Bannon/pull/137) — "M3: No Mercy moves — 499 converted clips + 1,626-move universe" (open, mergeable, 510 files, +104,268/−0)
**Date:** 2026-11-19
**Status:** pushed, PR open, awaiting Mars's review (no merge).

Mars's directive (2026-11-19 ~18:02): "let's start getting the actual
moves from the actual games wired up and then adding our physics on top
of them." The moves are the choreography; Bannon's physics goes on top.

## Counts

| Scope | Count |
|---|---|
| No Mercy move universe (base moves) | **1,626** |
| Moves assigned a clip (label-verified) | **1,607** |
| Moves unassigned (counted, with reasons) | **19** |
| Clips converted by this lane | **499** |
| Clips already wired by the sibling lane | **46** (listed below; not double-counted) |
| Total No Mercy clips wired | **545** |
| Moves with ≥1 converted clip | **148** |
| Registry wrestlers | **47** (4 Bannon + 18 roster + 25 hidden) |
| Registry moves | **34** (32 with clip, 2 recorded-unassigned) |
| Roster moveset files | **99** (64 roster + 25 hidden + 3 old + 3 empty + 3 VPW2-leftover + 1 CAW) |

### Reconciling the brief's numbers

- The brief's **"2,875-move universe"** is mat-kings distinct `name`
  strings (2,900) minus the 25 unmanifested clips. It counts phase
  variants ("German Suplex Pin P1 (Repeat)") as separate moves. The
  true base-move universe is 1,626 (AKI category, move name) pairs.
- The brief's **"58-row verified map"**: the current
  `MOVE-ANIM-MAP.md` has 47 master-table rows + 12 Rock sanity-table
  rows = 59 rows (the doc's own "57" is version drift). The verified
  clip set is **112 file IDs**, all present in the bank, all
  master-table frame counts matching the new manifest exactly. 45 of
  the 112 were already wired by the sibling.

### Conversion tiers (499 clips)

| Tier | Clips | What |
|---|---|---|
| V (verified map remainder) | 69 | All verified-map clips not already wired (67) + 2 base-P2 completions (People's Elbow, Spinning Wheel Kick 01) |
| F (finishers + specials) | 430 new | All clips (P1/P2/single + phases + variants) of 112 moves in Front/Back Special Grapple or with a finisher slot |
| Overlap V∩F | 4 | Counted once |
| **Total** | **499** | 270 base + 229 phase; 14 one-frame clips |

## The 46 already-wired clips (sibling lane — referenced, never re-converted)

AKI_ANGLE_SLAM_P1, AKI_ANGLE_SLAM_P1__RECV, AKI_ANKLE_LOCK_BREAKUP,
AKI_ANKLE_LOCK_BREAKUP__RECV, AKI_ANKLE_LOCK_P1, AKI_ANKLE_LOCK_P1__RECV,
AKI_ANKLE_LOCK_RELEASE, AKI_ANKLE_LOCK_RELEASE__RECV, AKI_ANKLE_LOCK_REPEAT,
AKI_ANKLE_LOCK_REPEAT__RECV, AKI_ANKLE_LOCK_WIN, AKI_ANKLE_LOCK_WIN__RECV,
AKI_FROG_SPLASH_MISS_A, AKI_FROG_SPLASH_MISS_B, AKI_FROG_SPLASH_MISS_C,
AKI_FROG_SPLASH_P1, AKI_FROG_SPLASH_P1__RECV, AKI_GERMAN_SUPLEX_PIN_BREAKUP,
AKI_GERMAN_SUPLEX_PIN_BREAKUP__RECV, AKI_GERMAN_SUPLEX_PIN_P1,
AKI_GERMAN_SUPLEX_PIN_P1__RECV, AKI_GERMAN_SUPLEX_PIN_RELEASE,
AKI_GERMAN_SUPLEX_PIN_RELEASE__RECV, AKI_GERMAN_SUPLEX_PIN_REPEAT,
AKI_GERMAN_SUPLEX_PIN_REPEAT__RECV, AKI_GERMAN_SUPLEX_PIN_WIN,
AKI_GERMAN_SUPLEX_PIN_WIN__RECV, AKI_LOU_THESZ_PRESS_P1,
AKI_LOU_THESZ_PRESS_P1__RECV, AKI_PILEDRIVER_P1, AKI_PILEDRIVER_P1__RECV,
AKI_ROCK_BOTTOM_P1, AKI_ROCK_BOTTOM_P1__RECV, AKI_ROLLING_GERMANS_P1,
AKI_ROLLING_GERMANS_P1__RECV, AKI_ROLLING_GERMANS_REPEAT,
AKI_ROLLING_GERMANS_REPEAT__RECV, AKI_SENTON_SPLASH_P1, AKI_SPEAR_P1,
AKI_SPEAR_P1__RECV, AKI_SPINEBUSTER_P1, AKI_SPINEBUSTER_P1__RECV,
AKI_SPINNING_HEEL_KICK, AKI_STANCE, AKI_STUNNER_P1, AKI_STUNNER_P1__RECV

## The 19 unassigned moves

All phase-only: Repeat/Release/Win/Break Up/Reversal clips exist but no
base attacker clip, so no assignment is defensible. Each is recorded in
`no-mercy-move-assignments.json` with its reason.

Sweet Chin Music (Front Special Grapple); Underhook/Texas Cloverleaf
(Front Special Grapple); EMPTY (Front Special Turnbuckle Grapple);
Capture Suplex 01, Falcon Arrow 02 (Front Strong Grapple Grapple);
2nd Rope Counter Gut Punch, 2nd Rope Counter Head Butt (Front Strong
Turnbuckle Grapple); EMPTY, Grapple Release, Grapple Reversal
Push/Catapult, Grapple Reversal Sunset Flip, Grapple Reverse/Switch
(Front Weak Turnbuckle Grapple); EMPTY (Ground Head Grapple Facing Up);
Wheel Kick Reversal? (Irish Whip Attack); Small Package (Running
Attack); Chokeslam to Outside, Powerbomb to Outside (Special Grapple
from Apron); Armbar, Guillotine (Strong Striking).

## File layout (branch `muse/m3-nomercy-moves`)

```
assets/moves/no-mercy/
  README.md                        counts, method, naming rule, gaps, integration notes
  clips/NM_*.json            (499) converted Bannon clip JSONs
  no-mercy-move-assignments.json   full 1,626-move universe + clip refs + display names
  moveset_sources.no-mercy.json    registry, sibling moveset_sources.json schema
  no-mercy-roster.json             99 moveset files + params + hidden flags
  verified-map.json                112 verified move→clip rows
  batch-manifest.json              {clip_name: file_id} for the conversion (reproducible)
  batch-detail.json                per-clip provenance + G2 verdicts
  already-wired.json               the sibling's 46 clips (reference)
  g2-validation.json               G2 flags + source verdicts
  name-collisions.json             cross-source name collisions
  collision-source-names.json      the move-name sets checked
```

## Method (summary)

- **Universe:** (AKI category, move name) pairs from western-heart
  mat-kings (4,409 move clips). Assignment requires a base P1/single
  clip in the W3c-corrected bank whose FileTableDB label names the same
  move; 1,582/1,607 also corroborated by the game menu (AnimID).
- **Verified map first:** MOVE-ANIM-MAP.md is ground truth for
  signature moves; per-wrestler attribution comes ONLY from it.
- **Converter:** sibling's `tools/aki/aki_to_bannon.py`, reused
  unmodified — gates G1–G5 PASS on the corrected bank; Rock Bottom
  re-conversion is key-identical to the sibling's committed clip.
- **Indexing:** the animation bank is game-exact after the W3c
  re-extraction (PR #1755) — `anim_id = file_id − 0x3322` holds for all
  4,409 move clips; the 0-based caveat applies to extracted
  models/textures, not the animation bank.
- **Validation:** 499/499 clips pass structural checks. 82/499 trip the
  sibling's G2 spike/teleport bar; every flag traced to genuine fast
  source motion (worst: torso rotating 35–49°/frame sustained) — all
  verdicts `source-fast-motion`, recorded in `g2-validation.json`.
  Handedness UNVERIFIED (sibling's G5 note).

## Naming rule (Mars 2026-11-19 ~18:23 + refinement ~18:25)

Pulled moves keep their original names. `display_name` carries
"(No Mercy)" ONLY where the same base name also exists in another
wired source's move set — checked against M1 VPW2 (PR #128, 933 names),
M2 2K DataTable (PR #127, 181), Tekken (702), XIX specials (83), and
the Bannon library (144). KoC2 has no wired move names yet (slots +
string table only). **150 of 1,232 NM base names collide** (VPW2 120,
2K 30, XIX 25, Bannon 9, Tekken 3). Same name in several No Mercy
categories also gets the category. Result: 910 bare, 115 "(No Mercy)",
521 "(Category)", 87 "(No Mercy: Category)" — **zero display-name
duplicates** across all 1,626 moves. `move` (base name) and
`display_name` are separate fields everywhere.

## Honest gaps

- **Per-wrestler movesets NOT decoded.** The 99 movesets are 184-byte
  bit-packed u16 arrays; no parser exists (open RE item). Hidden-25
  and other roster entries carry file refs + the blocker, no guessed
  moves. Once the parser exists, moves resolve through the assignments
  file.
- **Angle's Armbar special / Rear Naked Choke** recorded unassigned
  (3 candidates each; variant not identified).
- **Remaining conversion:** 1,607 assigned moves hold 4,332 clips; 545
  are converted. Follow-up batches use the same assignments file +
  converter.
- **G2 flags** (82 clips) need Mars's side-by-side review as the real
  gate.
- **Registry slot vocabulary** is the sibling brick's COARSE set plus
  `taunt` (inert until the brick maps it); the AKI category rides in
  `aki_category`.

## Integration (for the merge lane)

Append `moveset_sources.no-mercy.json` into
`assets/moves/moveset_sources.json` at integration: same wrestler +
same `move` name REPLACES clip fields (one case: Perk Spangled's
Spangled Suplex, upgraded from "no AKI clip" to the plain German);
everything else appends. The loader needs the new
`assets/moves/no-mercy/clips/` path. No engine files touched; this
branch adds `assets/moves/no-mercy/` only.

## Lane workdir

`~/workspace/bannon-verify-and-complete/lanes/moves-m3/work/` —
builders (`build_universe.py`, `build_verified.py`, `build_batch.py`,
`build_registry.py`, `check_collisions.py`, `push_m3.py`), fetched
sources, and outputs. Staging mirror:
`~/workspace/bannon-verify-and-complete/lanes/moves-m3/staging/`.
