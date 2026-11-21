# No Mercy moves → Bannon (M3 lane)

WWF No Mercy (N64, 2000) move choreography, wired as data + converted
clips. The moves are the choreography; Bannon's physics goes ON TOP
(Mars, 2026-11-19 ~18:02). This lane expands the wired No Mercy move set
beyond the sibling web-game lane's 46 clips.

## Counts

| Scope | Count |
|---|---|
| No Mercy move universe (base moves) | **1,626** |
| Moves assigned a clip (label-verified) | **1,607** |
| Moves unassigned (counted, with reasons) | **19** |
| Clips converted by this lane | **499** |
| Clips already wired by the sibling lane | **46** (not double-counted) |
| Total No Mercy clips wired | **545** |
| Moves with ≥1 converted clip | **148** |
| Registry wrestlers (4 Bannon + 18 roster + 25 hidden) | **47** |
| Registry moves (32 with clip, 2 recorded-unassigned) | **34** |
| Roster moveset files (64 roster + 25 hidden + 3 old + 3 empty + 3 VPW2-leftover + 1 CAW) | **99** |

About the brief's "2,875-move universe": that figure is mat-kings
distinct `name` strings (2,900) minus the 25 unmanifested clips. It
counts phase variants ("German Suplex Pin P1 (Repeat)") as separate
moves. The true base-move universe is 1,626 (AKI category, move name)
pairs; this lane assigns all of them. The 58-row verified map is 47
master-table rows + 12 Rock sanity-check rows = 59 rows in the current
doc text (the doc's "57" is version drift); the verified clip set is
112 file IDs, 45 of them already wired by the sibling.

## Files

| File | What it is |
|---|---|
| `clips/NM_*.json` (499) | Converted Bannon clip JSONs (same schema as `assets/moves/clips/*.json`) |
| `no-mercy-move-assignments.json` | The full universe: all 1,626 moves, assigned/unassigned, with clip refs, phases, menu corroboration, display names |
| `moveset_sources.no-mercy.json` | Registry in the sibling `moveset_sources.json` schema (merge at integration — see below) |
| `no-mercy-roster.json` | All 99 moveset files + params + hidden flags |
| `verified-map.json` | The 112 verified move→clip rows from MOVE-ANIM-MAP.md |
| `batch-manifest.json` | `{clip_name: file_id}` used for the conversion (reproducibility) |
| `batch-detail.json` | Per-clip provenance (tier, move, role, phase, flags, G2 verdict) |
| `already-wired.json` | The sibling's 46 clips (reference; never re-converted) |
| `g2-validation.json` | G2-style spike/teleport flags + source verdicts |
| `name-collisions.json` | Cross-source name collisions behind the display names |
| `collision-source-names.json` | The move-name sets checked (VPW2, 2K, Tekken, XIX, Bannon) |

## Method

**Universe.** Base moves are (AKI category, move name) pairs from
western-heart `moveset-library/movesets/mat-kings-move-database.json`
(4,409 move clips). A move is ASSIGNED iff it has a base (non-phase) P1
clip or a single-performer clip in the W3c-corrected bank whose
FileTableDB label names the same move. 1,582/1,607 assigned moves are
also corroborated by the game's move menu (`moves-enriched.json`
AnimID). The 19 unassigned moves are phase-only (Repeat/Release/Win/
Break Up/Reversal clips with no base attacker clip) — listed with
reasons in the assignments file, never silently dropped.

**Verified map first.** `MOVE-ANIM-MAP.md` (western-heart
`teardown/wwf-no-mercy/animations/`) is the ground truth for the
signature moves: 112 file IDs, all present in the bank, all master-table
frame counts matching the new manifest exactly. Per-wrestler attribution
comes ONLY from that map (itself grounded in the Prima guide +
GameFAQs movesets).

**Conversion tiers.** Tier V = all verified-map clips not already wired
(67 + 2 base-P2 completions = 69). Tier F = the roster's signature
moves: every universe move in Front/Back Special Grapple or with a
finisher slot (112 moves, 430 new clips), all clips per move (P1/P2/
single + every phase + every unlabeled variant, named `_V1`, `_V2`… in
AnimID order). Unused-labeled moves are excluded from Tier F.

**Converter.** The sibling's `tools/aki/aki_to_bannon.py` (from
`muse/web-upgrade`), reused unmodified — no fix was needed. Bank:
`~/workspace/no-mercy-reextract/push/western-heart/teardown/wwf-no-mercy/animations/`
(the W3c-corrected staging bank; its manifest is byte-identical to
western-heart main's). Gates G1–G5 PASS on this bank. Determinism check:
this lane's Rock Bottom re-conversion is key-identical to the sibling's
committed `AKI_ROCK_BOTTOM_P1.json`.

**Indexing.** The repos' extracted models/textures used 0-based
indexing (label N = game file N+1). The animation bank does NOT have
that shift: it was re-extracted with the W3c correction (PR #1755) and
is game-exact — verified three ways: `anim_id = file_id − 0x3322` holds
for all 4,409 move clips, all 57+ master-table frame counts match the
new manifest, and 76 spot-checked NPY files match their manifest frame
counts (including all 46 sibling fids).

## Naming rule (Mars, 2026-11-19 ~18:23 + refinement ~18:25)

Pulled moves KEEP their original names. `display_name` carries the
"(No Mercy)" parenthetical ONLY where the same base name also exists in
another wired source's move set — checked against M1's VPW2 movesets
(PR #128, 933 names), M2's 2K DataTable (PR #127, 181 names), Tekken
(702), XIX specials (83), and the Bannon library (144). KoC2 has no
wired move names yet (slots + string table only), so nothing to check
there. **150 of 1,232 NM base names collide** (VPW2 120, 2K 30, XIX 25,
Bannon 9, Tekken 3). Where one name is several moves inside No Mercy
(multiple AKI categories), the category is added too. Result: 910 bare,
115 "(No Mercy)", 521 "(Category)", 87 "(No Mercy: Category)" — zero
display-name duplicates across all 1,626 moves. `move` (base name) and
`display_name` are separate fields everywhere.

## What is NOT here (honest gaps)

- **Per-wrestler movesets are NOT decoded.** The 99 movesets are
  184-byte bit-packed u16 arrays and no parser exists (VPWStudio has
  none; open RE item). The hidden 25 and the other roster wrestlers
  have registry entries with their moveset file references and the
  blocker noted — no moves guessed. Once the parser exists, moves
  resolve through `no-mercy-move-assignments.json`.
- **Angle's two submissions are recorded, not assigned.** The map names
  "the Armbar special" and the Rear Naked Choke but not the variant
  (3 Armbar specials, 3 RNCs in the pool). Both sit in Angle's registry
  entry with `clip: null` + `clip_status`.
- **Remaining conversion.** 1,607 assigned moves hold 4,332 clips; 545
  are converted. The rest convert in follow-up batches from the same
  assignments file + the same converter (extend `batch-manifest.json`).
- **G2 flags.** 82/499 converted clips trip the sibling's G2
  spike/teleport bar (worst step 1.33 m, Dragon Screw victim hand).
  Every flag was traced to genuine fast source motion (35–49°/frame
  torso rotation sustained over frames in the worst case) — the
  converter is faithful; the source moves that fast. All 82 verdicts
  are `source-fast-motion` in `g2-validation.json`. Mars's side-by-side
  review (2026-11-19 ~18:13) is the real gate for these.
- **Handedness is UNVERIFIED** (sibling's G5 note): no left/right labels
  exist in the AKI bank; the mapping is identity by construction.

## Integration (for the merge lane)

- **Merge rule.** Append this file's moves into
  `assets/moves/moveset_sources.json` (sibling's file, on
  `muse/web-upgrade`): same wrestler + same `move` name REPLACES the
  sibling entry's clip fields (exactly one such case: Perk Spangled's
  "The Spangled Suplex", whose `clip_status` said "no AKI clip" — the
  plain German now exists). Everything else appends; `nm_*` wrestlers
  are new keys. Each moveset carries its own `merge` note.
- **Clip path.** Clips live in `assets/moves/no-mercy/clips/` (NM_*).
  The loader currently reads `assets/moves/clips/` — teach it the new
  path at integration, or move the clips. Clip JSONs are the same schema
  as the sibling's.
- **Slots.** Registry `slot` values use ONLY the sibling brick's COARSE
  vocabulary, except `taunt` (M3 addition, inert until the brick maps
  it). The AKI category rides in `aki_category` so no information is
  lost. `kind: signature/finisher` seeds the SIG/FIN pools as before.
- **Phases.** Each move entry carries a `phases` map (Repeat/Release/
  Win/Break Up/Reversal → `{clip, recv}`) for the move-library wiring;
  unconverted phases are `null` (follow-up batches fill them in).
- **No engine files touched.** This branch adds `assets/moves/no-mercy/`
  only. The sibling's bricks, the HTML engine, and `muse/web-upgrade`
  are untouched.
