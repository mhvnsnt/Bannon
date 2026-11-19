# unreal/Tools — data converters (run on a dev machine, not in the editor)

## convert_moveset_to_ue.py

Converts Bannon's web moveset library + 2K moveset system (+ AKI-family move
tables, + CAW catalogs) into the Unreal DataTable JSON files under
`unreal/Content/Bannon/Data/`. Run it from the repo root whenever the web
sources change — the generated JSON is never hand-edited.

```
python3 unreal/Tools/convert_moveset_to_ue.py --all --out unreal/Content/Bannon/Data
```

Inputs (defaults assume the repo root; override with flags):
- `assets/moves/bannon_move_library.json` — the 175-move catalogue
  (branch wwe2k-wireup until the coordinator merges it to main).
- `src/data/moveset2k.ts` — the 108 slots, 19 paybacks, default moveset.
- `--aki <moves-enriched.json> --aki-source VPW2` — an AKI-family table in the
  No Mercy lane's format. VPW2 arrives in this shape from Lane D.
- `assets/creation/wmxix-caw-catalog.tsv` — the XIX CAW catalog (wwe2k-wireup).
- `--wwe2k19-root <western-heart teardown/wwe2k19>` — the 2K19 CAW inventory.

Outputs: `DT_BannonMoves_2K.json`, `DT_BannonMovesetSlots_2K.json`,
`DT_BannonPaybacks_2K.json`, `DefaultMoveset_2K.json`,
`DT_BannonMoves_AKI.json` (when `--aki` is given),
`DT_BannonCreationParts_XIX.json`, `XIX_CAWTaxonomy.json`,
`DT_BannonCreationParts_2K19.json` (when `--wwe2k19-root` is given).

The script asserts the expected counts (181 move rows = 175 moves + 6
positions, 108 slots, 19 paybacks) and prints a run report, including any
AKI menu labels it could not map (those fall back to Standing / Grapples
Front and are listed so a human can fix the mapping). The full mapping
rules — including the documented AKI power heuristic — are in the script's
header comment and in `docs/UE_2K_SYSTEM_MAP.md`.
