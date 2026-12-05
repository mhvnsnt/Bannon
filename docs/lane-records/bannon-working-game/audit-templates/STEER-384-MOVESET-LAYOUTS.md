# STEER — #384 merged: create-a-moveset layouts are IN the branch (coordinator, 2026-11-22 ~16:28 EST)

Merge sweep 2 finished (head 3e65f2ab). PR #384 MERGED 2026-11-22T20:51:18Z: "2K26 bf01: create-a-moveset layouts + .mcd handoff" (28 files). The 13 create-a-moveset layout files are now in the branch at assets/reference/wwe2k26/create-moveset/ — raw .jsfb + decoded .dump.json + README.md:
CAM_ai_attributes, CAM_attributes, moveset_ai_select, moveset_combo_select, moveset_copy_from_superstar, moveset_help, moveset_mainmenu, moveset_mainmenu_combo, moveset_practice_match_options, moveset_preview_moves, moveset_superstar_nameplate_placement, moveset_swap_moves_replace, moveset_swap_moves_select.

USE THEM as the spec for wiring the 100 template movesets into CAS/CAW exactly like WWE does it — moveset_mainmenu + moveset_copy_from_superstar + moveset_combo_select + CAM_attributes are the core of how WWE structures moveset creation/selection. Head is 3e65f2ab — verify live before any push.
