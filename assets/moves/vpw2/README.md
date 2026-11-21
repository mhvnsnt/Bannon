# VPW2 movesets — Virtual Pro Wrestling 2 (N64, 2000)

All 98 VPW2 wrestler movesets, decoded from the game and wired into Bannon
as moves. The moves are the choreography; Bannon's physics goes ON TOP of
them (that work is not here).

## Source

- Western-heart `teardown/virtual-pro-wrestling-2/moveset/decoded_movesets.json`
  (branch `muse/jp-sourcing`, Lane W2 crack, 2026-11-19): the VPW2
  bit-packed moveset format, reverse-engineered from the ROM's own
  encoder/decoder (0x80005578 / 0x8000632C). All 98 movesets decode with
  0 invalid indices.
- `move_anim_labels.json` (same branch): W2's labels for the 734 anims the
  anim map leaves unlabeled (208 named, 526 categorized, 0 unresolved).
- `animations/manifest.json` (same branch): the 6,291 NPY clip index.
- `moveset/move_anim_map.json` (same branch): the full anim index, used
  for verified P1/P2 recv pairing.
- `roster/roster.json` (same branch): height/weight per wrestler.

Clips are REFERENCED by western-heart path
(`teardown/virtual-pro-wrestling-2/animations/clips/anim_XXXX.npy`), never
copied into Bannon. Clip ids are `VPW2_ANIM_<file_id>` (e.g.
`VPW2_ANIM_22F0`).

## Counts (verified by recounting the files in this directory)

| | |
|---|---|
| Wrestlers | 98 |
| Moves total | 14,118 |
| Moves linked to a clip | 10,765 |
| Moves unlinked (empty moveset slot, mod_value 0) | 3,353 |
| Linked moves with no name (clip known, name unknown) | 193 |
| Moves with a verified recv (P2) clip | 5,291 |
| Clips total (western-heart VPW2 animations) | 6,291 (4,813 move + 1,478 system) |
| Clips used by the 98 movesets | 1,101 |
| Clips unused | 5,190 (3,712 move + 1,478 system) |

Notes on the counts:

- The 193 unnamed-but-linked moves use 14 distinct anims, all in W2's
  labeled set — but all 14 are unnamed there too (method `menu-item-p1`,
  "P1 of an unnamed move", menu items 55 and 68). They are recorded with
  `clip` set, `move: null`, and a `note` explaining it. None of W2's 208
  named labels is used by the 98 shipped movesets — those labels cover
  edit-mode/unused anims.
- Menu item 55's anim (2851) sits between Counter Kick Special and Test
  of Strength anims; menu item 68's block (3603–3649) sits between
  Sitting Strike and Mounted Face Up Grapple. That is neighborhood
  context only — no category or slot is inferred from it.
- Recv clips are included ONLY where `move_anim_map.json` verifies the
  pairing (P1 at N, P2 at N+1, same move name): 516 anims, 5,291 moves.
  31 P1 anims have no verified partner (mostly submission "attempt"
  anims) and get no recv. No recv is ever guessed.

## Files

| File | What it is |
|---|---|
| `<slug>.json` (98) | Full-fidelity moveset per wrestler: every move with move_id, menu_item, VPW2 slot, Bannon slot, category, mod_value, flags, anim_id, file_id, NPY clip + frames, toki1 windows, full damage record, recv clip where verified, link status. |
| `moveset_sources_vpw2.json` | Engine registry in the sibling `moveset_sources.json` schema (see below). The engine-facing projection of the per-wrestler files. |
| `vpw2_slot_map.json` | Machine-readable menu_item → category → Bannon slot mapping (85 menu items used; 11 unmapped). |
| `vpw2_roster.json` | The 98 wrestlers: id4, Japanese + romanized names, slug, style, height/weight, per-wrestler counts. |
| `README.md` | This file. |

Regenerate everything with `tools/moves/build_vpw2_movesets.py`
(`VPW2_DIR` = directory holding the five western-heart source files above;
needs `pip install pykakasi` for the name romanization).

## Registry schema

`moveset_sources_vpw2.json` follows the sibling web-game lane's
`assets/moves/moveset_sources.json` schema so it drops into the web engine
at integration merge: top-level `_note` / `version` / `generated` /
`generator` / `wrestlers`; each wrestler has `name` + `movesets`; each
moveset has `source_game` / `source_ref` / `coverage` / `moves`; each move
has `slot` / `move` / `clip` / `clip_status` (when unlinked) plus
source-specific fields (here `vpw2_*`, `damage`, `active_frames`,
`frames`, `recv`).

Differences from the sibling file, all deliberate:

- The sibling file's slots are 12 Tekken/No-Mercy-centric names. VPW2 has
  79 move categories, so the slot vocabulary is extended to 85 slots in
  the same `position_strength_type` convention (e.g.
  `grapple_front_weak`, `ground_sub_head_up`, `tag_sandwich`). Where a
  sibling slot fits, it is reused (`stand_light_neutral`,
  `stand_heavy_neutral`, `grapple_front_heavy`, `grapple_back_heavy`,
  `run_strike`, `corner_strike`, `dive_top_grounded`). The full mapping
  is in `vpw2_slot_map.json`.
- `kind: "special"` marks VPW2's own Special/Maximum categories (Front /
  Back Special Grapple, Special Corner Grapple, Special Irish Whip
  Grapple, Special Grapple from Apron, Front Maximum Grapple). It is
  VPW2's term, not a finisher claim — the VPW2 flag bits that might mark
  finishers are still undeciphered, so no move is labeled finisher or
  signature.
- Menu items 55 and 68 (and the never-set items 29, 46, 60, 70, 92–95,
  130) have no identified Bannon slot. Following the sibling file's
  Tekken 8 precedent, those moves carry `slot_ref: "vpw2_menu_NN"` and a
  `slot_status` note instead of a `slot`. The original menu item is
  always preserved in `vpw2_menu_item`.
- Unset slots (mod_value 0) are included with `clip: null` and a
  `clip_status` reason, per the sibling file's rule: never silently
  dropped. The registry therefore recounts exactly to 14,118 moves.

## Display names (N1, 2026-11-19)

Mars's rule: moves pulled from other games KEEP their original names.
When the same move name exists in two or more source games, the DISPLAY
name gains the source game in parentheses — e.g. `Chokeslam (VPW2)`.
The base name is never modified: per-wrestler files keep the original
in `move_name`, the registry keeps it in `move`, and the parenthetical
form lives in a NEW `display_name` field right after it. Names unique
to VPW2 stay bare (no `display_name` field at all).

126 VPW2 names collide with No Mercy, the 2K library, and/or Tekken
(2,574 move records carry `display_name` here and in the registry).
The full cross-source index — every name, which sources it appears in,
and which display name each source uses — is
`assets/moves/move_name_index.json` (same branch). Check a new name
there before wiring it in.

Caveat: `tools/moves/build_vpw2_movesets.py` does not yet read the
index, so regenerating from scratch would drop the `display_name`
fields. Until the generator consumes the index, re-run the N1 step
after a regeneration (or keep edits in place).

## Wrestler names

Names are romanized from the Japanese roster names. Sources:
12 from the KoC2 FAQ/override set (same wrestlers, verified spellings),
9 explicit overrides (Taue, Vader, Garou, Mitsuru Takenaka, Eison
Inoshita, Shinobu Ogawara, Maunakea Mossman, Muran Nanba, Ninja Tasuke),
77 machine pykakasi Hepburn. Every record keeps the Japanese name, the
`name_source`, and the wrestler id4, so a wrong romanization is
recoverable. Eight machine names carry a `name_note` flagging an
uncertain reading or spelling (Bracey, Lassen, Tamwell, Gurjan, Elwin,
Mennai, Shintani, Shitaokami, Cry).

Note: only the AJPW wrestlers are real names in the ROM. The rest of the
roster uses the game's generic/parody names (Asmik Ace was only licensed
for AJPW talent); they are romanized as-is, NOT mapped to the real
wrestlers they resemble.
