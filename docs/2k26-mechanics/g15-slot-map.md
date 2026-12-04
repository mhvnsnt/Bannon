# G15 Official Slot Map — Create-A-Moveset UI Files (2026-11-29)

**Status: files pulled (NOT blocked) — but the slot-name table is not in them.**

## What was pulled (read-only, from the VM — no new extraction needed)
The 13 Create-A-Moveset screen-layout `.jsfb` files were already extracted
on the VM under `/data/2k/extracted/2k26-subsets/bakedfile01/UI/Projects/
2K21_CREATE/create_moveset/` (and the bf03 equivalents). Pulled to
`g15-ui/bf01/` (6.3 MB) plus the lane-(f) decoded dumps
`g15-ui/decoded/` (13 files, 105 MB, PR #325 decoder) and the CAM screen
index `g15-ui/CAM_Screens.jsfb` + `AISettings_Strings.jsfb`.

The 13 screens (file_id `Scre`):
`moveset_mainmenu`, `moveset_mainmenu_combo`, `moveset_combo_select`,
`moveset_swap_moves_select`, `moveset_swap_moves_replace`,
`moveset_copy_from_superstar`, `moveset_preview_moves`,
`moveset_practice_match_options`, `moveset_ai_select`,
`CAM_ai_attributes`, `CAM_attributes`, `moveset_help`,
`moveset_superstar_nameplate_placement`.

`CAM_Screens.jsfb` is an index of the moveset screens (paths:
`moveset_combo_select`, `moveset_mainmenu`, `moveset_swap_select`,
`moveset_swap_replace`, `moveset_copy_from_superstar`,
`moveset_preview_moves`, `moveset_help`, plus `menu_layout/basic_header/
title` and `DebugAreaInfo`/`DebugTagInfo` nodes).

## What the UI files do and do not contain
- They are **screen layouts** (element positions, images, text references,
  screen flow) — e.g. `moveset_mainmenu` root table has 4 fields, and the
  dumps contain UI element names (`Background`, `CornerBG`, `CUI_FS_…`),
  not move data.
- **No "slot" string appears in any of the 13 decoded dumps.** No slot
  names, no slot-index table. The display labels for slots (e.g.
  "Standing Strike") are not stored in these layout files — they live in
  a localization string table, which is not among the extracted UI files
  (the only strings file found, `AISettings_Strings.jsfb`, is 400 bytes
  of non-text/binary data).
- Therefore the **official slot map (slot index → display name) cannot be
  recovered from the Create-A-Moveset UI files alone**. The working slot
  map remains the mechanics spec's 358-slot grapple map, derived from
  CAM/CharMoveSet data — the UI files confirm the screen inventory and
  flow, not the slot names.

## What would resolve it
The slot display labels live in the game's localization/string database
(not extracted here) or are derivable by cross-referencing the CAM slot
indices against the in-game Create-A-Moveset screen (which needs the game
running, or the string DB extracted from a CAK that holds it — a
disk-gated extraction, not attempted here). G15 stays open on that basis,
but it is **not blocked on VM disk for the UI files themselves** — those
are in hand.
