# 2K26 create-a-moveset layout files (bf01)

The 13 create-a-moveset screen-layout `.jsfb` files from `UI/Projects/2K21_CREATE/create_moveset/` in bakedfile01.cak (FitGirl v1.06 re-extract, lane (k), 2026-11-22).

- `raw/` — the 13 original .jsfb files (6.5 MB).
- `decoded/` — FlatBuffers dumps via `tools/jsfb_dump.py` (lane (f)'s decoder, PR #325). file_id `Scre` (screen layouts).

Every missing creator feature has its layout file here: swap move (`moveset_swap_moves_select` / `moveset_swap_moves_replace`), practice play (`moveset_practice_match_options`), combo screen (`moveset_combo_select`, `moveset_mainmenu_combo`), AI attributes (`CAM_ai_attributes`, `moveset_ai_select`), copy-from-superstar (`moveset_copy_from_superstar`), move previews (`moveset_preview_moves`).
