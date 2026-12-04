#!/usr/bin/env python3
"""gen_2k26_ui_catalog.py — build the compact 2K26 UI catalog JSON from the
full UI path inventory (tools/frontend/data/wwe2k26_ui_paths.txt).

2K26 UI pull (workstream 4 of the FULL 2K26 PULL), 2026-11-20.

SOURCE: the path list was pulled from the bakedfile catalogs on the Oracle VM
(bakedfile01/02/03/50/52-catalog.json.gz) with a UI-path zgrep — NO new CAK
extraction (the VM sits at 2.2 GB free; the remaining 8 CAKs are disk-blocked).
8,073 unique UI paths. Paths only — no game files, no textures, no code.

The compact JSON (wwe2k26_ui_catalog.json) is what the repo reads: the screen
map (UI/Screens), the project groups (UI/Projects), the state-machine UI
flows, the in-game HUD layouts, and the main-menu tile names (the tile names
ARE 2K26's main-menu structure — HOME / CREATE / EXTRAS / ONLINE).

Regenerate: python3 tools/frontend/gen_2k26_ui_catalog.py
"""
import json
import re
from pathlib import Path

DATA = Path(__file__).resolve().parent / "data"
PATHS = DATA / "wwe2k26_ui_paths.txt"
OUT = DATA / "wwe2k26_ui_catalog.json"

# Counts per catalog, as pulled (before dedup across catalogs). Kept as
# constants because the per-catalog files live on the VM, not in the repo.
BY_BAKEDFILE = {
    "bakedfile01": 6676,
    "bakedfile02": 2,
    "bakedfile03": 2113,
    "bakedfile50": 0,
    "bakedfile52": 1405,
}


def top(p, n):
    return "/".join(p.split("/")[:n])


def main():
    paths = [line.strip() for line in PATHS.read_text().splitlines() if line.strip()]
    screens = sorted(set(p for p in paths if p.startswith("UI/Screens/") and p.endswith(".jsfb")))
    projects = sorted(set(top(p, 3) for p in paths if p.startswith("UI/Projects/")))
    flows = sorted(set(p for p in paths if p.startswith("StateMachine/UI/") and p.endswith(".jsfb")))
    hud = sorted(set(p for p in paths if p.startswith("UI/Projects/ingame_HUD/") and p.endswith(".jsfb")))
    hud2 = sorted(set(p for p in paths if p.startswith("UI/Projects/2k22_HUD/") and p.endswith(".jsfb")))
    tiles = set()
    for p in paths:
        m = re.search(r"MM_Tile_[A-Za-z0-9_]+", p)
        if m:
            t = re.sub(r"_(AtmosphereBase|ChannelMask|LightBase|Glass|Logo|Logo_D|Logo_H|D|H)$", "", m.group(0))
            if not t.endswith("_Logo"):
                tiles.add(t)
    extras = set()
    for p in paths:
        m = re.search(r"Extras_Tile_[DH]_([A-Za-z0-9]+)", p)
        if m:
            extras.add(m.group(1))
    createset = sorted(set(p for p in paths if "/create_moveset/" in p and p.endswith(".jsfb")))
    out = {
        "generated_from": "bakedfile01/02/03/50/52 catalogs (zgrep UI paths, 2026-11-20)",
        "note": ("Paths only — no game files. create_moveset + all UI/Projects + "
                 "UI/Screens files are CATALOGUED, not extracted (VM disk 2.2G free). "
                 "Only bakedfile02/UI/Screens/CAS/CAS_Screens.jsfb is extracted."),
        "counts": {
            "total_unique_ui_paths": len(paths),
            "by_bakedfile": BY_BAKEDFILE,
            "ui_screens_jsfb": len(screens),
            "ui_projects_groups": len(projects),
            "state_machine_ui_flows_jsfb": len(flows),
            "ingame_hud_layouts_jsfb": len(hud),
            "hud_2k22_layouts_jsfb": len(hud2),
            "main_menu_tiles": len(tiles),
        },
        "ui_screens_jsfb": screens,
        "ui_projects_groups": projects,
        "state_machine_ui_flows_jsfb": flows,
        "ingame_hud_layouts_jsfb": hud,
        "hud_2k22_layouts_jsfb": hud2,
        "main_menu_tiles": sorted(tiles),
        "extras_tiles": sorted(extras),
        "create_moveset_jsfb_catalogued_not_extracted": createset,
    }
    OUT.write_text(json.dumps(out, indent=1) + "\n")
    print(f"wrote {OUT}: {len(paths)} paths, {len(screens)} screens, "
          f"{len(projects)} project groups, {len(hud)} HUD layouts, "
          f"{len(tiles)} menu tiles")


if __name__ == "__main__":
    main()
