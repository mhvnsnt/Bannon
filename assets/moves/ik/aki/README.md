# AKI move study — IK / positioning / reaction data (K1 lane)

Per-move IK, positioning, and receiver-reaction data derived from the real
AKI animation banks — WWF No Mercy (N64, 2000) and Virtual Pro Wrestling 2
(N64, 2000). No hand-tooled values anywhere: every number in these files
comes from a clip in one of the two banks, run through the sibling
converter's FK (`tools/aki/aki_to_bannon.py`, branch `muse/web-upgrade`).

This is the data Mars asked for on 2026-11-19: "study all the wrestling
moves from all of the games to help you get the ik and the positioning and
the reaction ... to help build all our animations for all our moves."
The real game data replaces the hand-tooled guesses.

## Layout

```
assets/moves/ik/aki/
  README.md                        this file
  index.json                       coverage summary (all universes) + file manifest
  no-mercy/by-category/<slug>.json one file per No Mercy move category (120)
  no-mercy/gaps.json               NM gaps (menu entries with no AnimID, ...)
  vpw2/by-category/<slug>.json     one file per VPW2 move category
  vpw2/movesets.json               per-wrestler VPW2 moveset membership (IDs only)
  vpw2/gaps.json                   VPW2 moveset moves with no clip (M1 unlinked)
  system-reactions/no-mercy.json   generic receiver reactions (fall/getup/...)
  system-reactions/vpw2.json       generic receiver reactions
  bannon-datatable-coverage.json   Bannon move-library coverage via the registry
```

## Per-move entry

Every move entry carries:

| field | what it is |
|---|---|
| `move_id` | `nm:<category-slug>:<move-slug>` or `vpw2:<anim_id>` |
| `name` | original base name from the source game, unrenamed (Mars's rule) |
| `display_name` | library display name — see "Naming" below; unique across this output |
| `source` | `no-mercy` or `vpw2` |
| `coverage` | `full` / `partial` / `gap` (see below) |
| `gap_reason` | why it is not full (only when not full) |
| `attacker` / `receiver` | clip refs: `file_id`, `anim_id`, `nframes`, `duration_s`, `clip_file` (western-heart path), `bannon_clip` where wired |
| `pairing` | how the pair was identified + whether verified |
| `ik` | per-side IK: driving joints (top 5 by rotation range), per-joint rotation ranges (deg, delta from stance), joint start/end angles, reach targets (hand/foot max height, forward reach, speed, in Bannon meters) |
| `positioning` | keyframes on the shared timeline: start / lift_peak / impact / mid / end. Each keyframe: per-side pelvis height (m), OM travel (raw units), FK pose (7 joints, Bannon meters), and `rel_height_m` (receiver pelvis − attacker pelvis) |
| `reaction` | receiver trajectory (start/peak/impact/end heights), fall (drop, frames, max down speed), bounce (count, max rebound), sell joints, reaction-start frame |
| `phases` | NM only: Repeat/Release/Win/Break Up/Reversal phase pairs with their own IK + reaction |
| `bannon_registry_uses` | where the sibling registry uses this move's clips (wrestler/slot/library_move) — the side-by-side pairing |

## Naming (Mars's rule, 2026-11-19)

Moves pulled from other games KEEP THEIR ORIGINAL NAMES — nothing is
renamed. Every move entry carries both `name` (original, unrenamed) and
`display_name`. The display name gets a parenthetical only where needed
for uniqueness:

- `" (No Mercy)"` / `" (VPW2)"` where the same base name also exists in
  another source's move set — checked against M1's VPW2 movesets
  (Bannon PR #128), M2's 2K DataTable (PR #127), and the Bannon move
  library. Example: `Chokeslam (No Mercy)` vs `Chokeslam (VPW2)`.
- `", <Category>"` where the same base name appears in more than one
  category of the same game (210 No Mercy names, 253 VPW2 names).
- `" #<number>"` for VPW2 same-name moves in one category with
  different move numbers.
- Names unique to one source stay bare.

No two display names in this output are the same (asserted at build
time). `index.json` carries the collision counts under `naming`.

## Coverage

- **full** — attacker clip + receiver clip both present in the bank.
- **partial** — only one side: P1-only, P2-only, single-performer (strikes /
  solo motion), or phase-only. The reason is recorded; single-performer
  moves point at `system-reactions/*.json` for the generic receiver side.
- **gap** — no clip data at all. Never invented, never hand-tooled.

## How the numbers are derived

- **Rotations**: per-joint channel-1 values, unwrapped modulo 1024, one
  `[1,2,1]/4` despike pass (the converter's cleanup), delta from the
  stance clip (No Mercy `0x2DD9`, VPW2 `0x1A90` `[Stance] Wrestling`),
  in degrees. Driving joints = largest rotation ranges.
- **FK positions**: the converter's `fk_clip` (rotation-only FK, 1-DOF
  hinges about assumed anatomical axes on top of Bannon REST). Pelvis
  height from the OM-y channel, scale calibrated per game on its own
  stance clip (NM 0.02096 m/unit, VPW2 0.02086 m/unit).
- **Pairing**: No Mercy P1 at AnimID N pairs with P2 at N+1 of the same
  base move (verified on the 58-row verified map). VPW2 P1 at anim_index
  N pairs with P2 at N+1, same category/move_number/move_name, labels
  `(P1)`/`(P2)` (M1's verified rule). Reversal P2s (roles swapped) are
  recorded as candidates, never as the primary pair.
- **Events**: lift peak = max receiver pelvis height; impact = lowest
  receiver pelvis after the peak; reaction start = first frame the
  receiver's body deviates from its frame-0 pose (pelvis >0.05 m or any
  joint >20°). Bounce = post-impact OM-y rebounds ≥0.05 m.
- **System reactions**: classified by pelvis-height motion signature
  (fall / getup / grounded / standing / crouch / transitional), not by
  label — 1,307 of 1,353 No Mercy system clips are unlabeled.

## Caveats (read before using the numbers)

1. **OM-x/z are raw 10-bit units.** Their meter scale was never
   recovered (the sibling converter drops them in v1). Horizontal travel
   is comparable within a game, not across games, and not in meters.
2. **FK poses are per-performer local** (root at origin, facing +X).
   The two sides of a pair are NOT in a shared world frame: the start
   offset comes from the grapple setup (engine data), and the receiver
   faces the attacker (opposite facing), which the bank does not encode.
   `rel_height_m` (pelvis-height difference) IS frame-independent.
3. **Handedness is UNVERIFIED.** No label in either bank says
   left/right (converter G5). The mapping is identity by construction.
4. **60 fps assumed** (N64 display rate) for all `*_s` timings.
5. **Pivot/MV channels are not used.** Their geometric role was never
   recovered from the ROM player code (converter module docstring). IK
   here is the rotation (PR) channels + OM.
6. **AKI move clips are trimmed to the action.** The receiver is
   already in motion at frame 0–3; the grapple setup is a separate
   system clip, not part of the pair.
7. **VPW2 Bannon clip names (`VPW2_ANIM_XXXX`) are M1 registry names
   only.** No VPW2 clip JSONs have been converted into Bannon
   `assets/moves/clips/` yet (the sibling converter is No Mercy-only).
8. **Indexing is game-exact.** The old 0x19 shift (repo clip = game
   file + 0x19) was fixed by the W3c re-extract; spot-checked frame
   counts match (Rock Bottom 70f, Stunner 36f, Spear 26f, Frog Splash
   15f). The 0-based offset that affected extracted models/textures
   does NOT apply to this animation bank.

## Side-by-side review (Mars 2026-11-19 addendum)

Each move entry carries BOTH refs so the viewer lane can pair
mechanically: the source-game clip (`clip_file`, western-heart path)
and the Bannon-side clip (`bannon_clip`, a converted JSON in
`assets/moves/clips/` for No Mercy; a registry name for VPW2).
`bannon_registry_uses` says which wrestler/slot/library move uses it.

## Sources

- No Mercy bank: WWF No Mercy (USA) (Rev-A), 5,787 clips, W3c-corrected
  decode — western-heart `teardown/wwf-no-mercy/animations/` (push
  staging; main still holds the old shifted decode).
- VPW2 bank: Virtual Pro Wrestling 2, 6,291 clips — western-heart
  `muse/jp-sourcing`, `teardown/virtual-pro-wrestling-2/animations/`.
- Move lists + pairings: M3 lane `universe_assignments.json` (No Mercy
  base moves) and M1 lane `assets/moves/vpw2/*.json` + `move_anim_map.json`
  (VPW2) — reused as inputs, not rebuilt.
- Bannon refs: `tools/aki/signature_manifest.json` (46 clips) and
  `assets/moves/moveset_sources.json` (branch `muse/web-upgrade`);
  M1 `moveset_sources_vpw2.json` for VPW2.
- Converter: `tools/aki/aki_to_bannon.py` (branch `muse/web-upgrade`),
  reused via import — not rebuilt, not modified.
