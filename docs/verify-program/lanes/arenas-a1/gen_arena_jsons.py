#!/usr/bin/env python3
"""Generate the 4 WWE 2K19 reference arena JSONs (+ venue shells) for Bannon.

Template: buc.json (a validator-passing FBannonArenaSpec from main). Every
key in the output exists in buc.json, so the validator's unknown-key check
passes by construction; per-arena overrides touch values only.

GLB stats/bounds come from the merged GLB stats JSONs in glb/.
Run: python3 gen_arena_jsons.py  -> writes out/arenas/*.json + out/venues/*.json
"""
import copy, json, os

LANE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(LANE, "out")
GLB = "assets/reference/wwe2k19/glb/arenas/"
RENDER = "assets/reference/wwe2k19/arenas/renders/"

def stats(name):
    return json.load(open(os.path.join(LANE, "glb", name + ".stats.json")))

def footprint_cm(name):
    s = stats(name)
    fx = round((s["bounds_max"][0] - s["bounds_min"][0]) * 100)
    fz = round((s["bounds_max"][2] - s["bounds_min"][2]) * 100)
    ceil = round(s["bounds_max"][1] * 100)
    return {"x": fx, "y": fz}, ceil

def recolor(a, accent="#ff7a1a"):
    """Swap buc's gold (#ffcf33) for the Bannon default orange everywhere."""
    def walk(o):
        if isinstance(o, dict):
            return {k: walk(v) for k, v in o.items()}
        if isinstance(o, list):
            return [walk(v) for v in o]
        if isinstance(o, str):
            return o.replace("#ffcf33", accent).replace("BUC", "BANNON")
        return o
    return walk(a)

def prop(prop_id, glb_file):
    return {"propId": prop_id, "source": GLB + glb_file,
            "locationCm": {"x": 0, "y": 0, "z": 0},
            "yawDeg": 0, "scale": 1, "bPhysics": False}

ARENAS = {
 "wwe2k19_raw": dict(
    display="Raw (WWE 2K19 Reference)", tagline="2K19 REFERENCE - RAW",
    arena_info="arenaInfo00001", stadium="arstadium00029",
    size="Arena", capacity=18000, mood="Arena", indoor=True,
    screenshot="arstadium00029.png",
    source="WWE 2K19 (Modding Militia Essential Pack) - misc04_arena arenaInfo00001 + pac/arena/arstadium00029.pac",
    notes=("Stadium 29 shell converted to GLB (57 YOBJ parts, 216 meshes, 191,917 verts, 162,604 tris). "
           "Raw's own apron (Apron 85 in arenaInfo) has NO PAC in the pack - ring uses Bannon parts. "
           "Floor -1 in arenaInfo (no floor PAC for this slot). Stadium 29 also serves Main Event '18, "
           "NXT TakeOver Brooklyn III, King of the Ring '96 and 4 more arenas. Reference only: reskin "
           "required before ship (ARENA_SUITE_WIRING.md 3.3). GLB coords are 2K19 world metres, ring at origin; "
           "importer must apply the glTF Y-up -> UE Z-up conversion."),
    props=[prop("wwe2k19_stadium29", "arstadium00029.glb")],
    legacy_values={"arenaInfo": "arenaInfo00001", "stadiumPac": "arstadium00029.pac",
                   "apronPac": "MISSING (arenaInfo Apron 85 has no PAC in the pack)",
                   "floorPac": "none (arenaInfo Floor -1)",
                   "glb": "arstadium00029.glb (216 meshes, 191917 verts, 162604 tris, 7894348 B)",
                   "render": "arstadium00029.png (untextured Blender validation render)"},
 ),
 "wwe2k19_smackdown": dict(
    display="SmackDown Live (WWE 2K19 Reference)", tagline="2K19 REFERENCE - SMACKDOWN",
    arena_info="arenaInfo00000", stadium="arstadium00022",
    size="Arena", capacity=18000, mood="Arena", indoor=True,
    screenshot="arstadium00022.png",
    source="WWE 2K19 (Modding Militia Essential Pack) - misc04_arena arenaInfo00000 + pac/arena/arstadium00022.pac",
    notes=("Stadium 22 shell converted to GLB (57 YOBJ parts, 215 meshes, 191,917 verts, 162,603 tris). "
           "Stadium 22 is the default shell - 89 arenas share it, and its geometry is nearly identical to "
           "Stadium 29 (Raw) apart from textures. SmackDown's own apron (Apron 74) has NO PAC in the pack - "
           "ring uses Bannon parts. Floor -1 in arenaInfo. Reference only: reskin required before ship. "
           "GLB coords are 2K19 world metres, ring at origin; importer must apply glTF Y-up -> UE Z-up."),
    props=[prop("wwe2k19_stadium22", "arstadium00022.glb")],
    legacy_values={"arenaInfo": "arenaInfo00000", "stadiumPac": "arstadium00022.pac",
                   "apronPac": "MISSING (arenaInfo Apron 74 has no PAC in the pack)",
                   "floorPac": "none (arenaInfo Floor -1)",
                   "glb": "arstadium00022.glb (215 meshes, 191917 verts, 162603 tris, 7893124 B)",
                   "render": "arstadium00022.png (untextured Blender validation render)"},
 ),
 "wwe2k19_wrestlemania34": dict(
    display="WrestleMania 34 (WWE 2K19 Reference)", tagline="2K19 REFERENCE - WRESTLEMANIA 34",
    arena_info="arenaInfo00015", stadium="arstadium00011",
    size="Stadium", capacity=78133, mood="Festival", indoor=False,
    screenshot="arstadium00011.png",
    source="WWE 2K19 (Modding Militia Essential Pack) - misc04_arena arenaInfo00015 + pac/arena/arstadium00011.pac",
    notes=("Stadium 11 outdoor bowl converted to GLB (73 YOBJ parts, 148 meshes, 34,262 verts, 24,557 tris). "
           "WM34's own apron (Apron 90) and ceiling lighting (21) have NO PACs in the pack. Floor -1 in "
           "arenaInfo. Real venue was the Mercedes-Benz Superdome (78,133); the 2K19 shell is an open bowl "
           "shared with WM29/31/32. Reference only: reskin required before ship. GLB coords are 2K19 world "
           "metres, ring at origin; importer must apply glTF Y-up -> UE Z-up."),
    props=[prop("wwe2k19_stadium11", "arstadium00011.glb")],
    legacy_values={"arenaInfo": "arenaInfo00015", "stadiumPac": "arstadium00011.pac",
                   "apronPac": "MISSING (arenaInfo Apron 90 has no PAC in the pack)",
                   "ceilingPac": "MISSING (arenaInfo CeilingLighting 21 has no PAC in the pack)",
                   "floorPac": "none (arenaInfo Floor -1)",
                   "glb": "arstadium00011.glb (148 meshes, 34262 verts, 24557 tris, 1508824 B)",
                   "render": "arstadium00011.png (untextured Blender validation render)"},
 ),
 "wwe2k19_wrestlemania31": dict(
    display="WrestleMania 31 (WWE 2K19 Reference)", tagline="2K19 REFERENCE - WRESTLEMANIA 31",
    arena_info="arenaInfo00105", stadium="arstadium00011",
    size="Stadium", capacity=76976, mood="Festival", indoor=False,
    screenshot="arentrance00105.png",
    source="WWE 2K19 (Modding Militia Essential Pack) - misc04_arena arenaInfo00105 + pac/arena/arstadium00011.pac + arentrance00105.pac + arceilinglight00007.pac",
    notes=("Most completely covered 2K19 arena in the pack: Stadium 11 + Entrance 105 (WM31 stage, 58 YOBJ "
           "parts, 77 meshes, 137,236 verts, 83,244 tris - includes the WRESTLEMANIA sign geometry) + "
           "CeilingLighting 7 (lighting truss rig, 32 parts, 57 meshes, 162,168 verts, 116,237 tris) all "
           "converted to GLB. Name evidence: arentrance00105 contains a WM31_logo texture; the Google Sheet "
           "arena list wrongly maps slot 15 to WM31 (locator filenames prove 15 is WM34). Apron 29 and LED "
           "Apron 5 PACs exist but are texture-only (no geometry) and were not converted. Floor -1. Real "
           "venue Levi's Stadium (76,976). Reference only: reskin required before ship. GLB coords are "
           "2K19 world metres, ring at origin; importer must apply glTF Y-up -> UE Z-up."),
    props=[prop("wwe2k19_stadium11", "arstadium00011.glb"),
           prop("wwe2k19_entrance105", "arentrance00105.glb"),
           prop("wwe2k19_ceiling07", "arceilinglight00007.glb")],
    legacy_values={"arenaInfo": "arenaInfo00105", "stadiumPac": "arstadium00011.pac",
                   "entrancePac": "arentrance00105.pac (WM31 stage)",
                   "ceilingPac": "arceilinglight00007.pac (lighting truss rig)",
                   "apronPac": "arapron00029.pac exists but is texture-only (no geometry)",
                   "floorPac": "none (arenaInfo Floor -1)",
                   "glb": "arstadium00011.glb + arentrance00105.glb + arceilinglight00007.glb",
                   "render": "arentrance00105.png (untextured Blender validation render)"},
 ),
}

def main():
    tmpl = json.load(open(os.path.join(LANE, "bannon-docs/main/buc.json")))
    os.makedirs(os.path.join(OUT, "arenas"), exist_ok=True)
    os.makedirs(os.path.join(OUT, "venues"), exist_ok=True)
    for aid, cfg in ARENAS.items():
        a = recolor(copy.deepcopy(tmpl))
        a["_comment"] = ("WWE 2K19 reference arena (A1 lane, 2026-11-19). " + cfg["source"] +
                         ". NOT generated by export_web_arenas.cjs - hand-authored from the buc.json template; "
                         "the exporter --check gate ignores files it does not generate, and _index.json is untouched.")
        a["arenaId"] = aid
        a["displayName"] = cfg["display"]
        b = a["branding"]
        b["promotionKey"] = "BANNON"; b["label"] = "BANNON"; b["tagline"] = cfg["tagline"]
        b["realWorldParallel"] = ("WWE 2K19 " + cfg["arena_info"] + " geometry (reference only - reskin required before ship)")
        a["canon"]["source"] = cfg["source"]
        a["canon"]["notes"] = cfg["notes"]
        fs, ceil = footprint_cm(cfg["stadium"])
        v = a["venue"]
        v["size"] = cfg["size"]; v["shellId"] = aid; v["capacity"] = cfg["capacity"]
        v["floorSizeCm"] = fs; v["ceilingHeightCm"] = ceil
        v["floorColor"] = "#1a1a22"; v["backgroundColor"] = "#0c0a10"; v["bIndoor"] = cfg["indoor"]
        a["stage"]["templateId"] = aid
        a["titantron"]["label"] = "BANNON"; a["titantron"]["tagline"] = "2K19 REFERENCE"
        a["lighting"]["mood"] = cfg["mood"]
        a["crowd"]["density"] = 0.9
        a["crowd"]["seatingTiers"] = 3 if cfg["size"] == "Arena" else 4
        a["signage"]["apronSkirtText"] = "BANNON"
        a["props"] = cfg["props"]
        lw = a["legacyWeb"]
        lw["file"] = ""; lw["builder"] = "none (2K19 reference - no web build)"
        lw["presetKey"] = ""; lw["themeIndex"] = 0
        lw["screenshot"] = RENDER + cfg["screenshot"]
        lw["values"] = cfg["legacy_values"]
        out = os.path.join(OUT, "arenas", aid + ".json")
        json.dump(a, open(out, "w"), indent=2); open(out, "a").write("\n")
        venue = {"_comment": ("Venue shell for " + aid + ". floorSizeCm/ceilingHeightCm are the MEASURED " +
                              cfg["stadium"] + " GLB shell footprint (building), not the playable floor."),
                 "size": cfg["size"], "shellId": aid, "displayName": cfg["display"],
                 "capacity": cfg["capacity"], "floorSizeCm": fs, "ceilingHeightCm": ceil,
                 "bIndoor": cfg["indoor"]}
        vout = os.path.join(OUT, "venues", aid + ".json")
        json.dump(venue, open(vout, "w"), indent=2); open(vout, "a").write("\n")
        print("wrote", out, "and", vout)

if __name__ == "__main__":
    main()
