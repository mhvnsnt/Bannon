#!/usr/bin/env python3
"""Merge the Edge JBOY GLBs into the wave-3f index (converted/index.json)
and write the final wave3f-index.json (same schema as the JOEMASHUPS /
wave-2/3c index). Byte counts are the TEXTURED (landed) GLBs.

Edge attire keys (no 'edge_' prefix — the character is Edge):
  edge_00 / edge_00_coat  (JOEMASHUPS Edge '00, ch34902+ch34904)
  <color> / <color>_coat   (MopeLovesAsians 9-pack, 10 colors)
  camo / camo_jacket       (WolfDanz white/gray camo, ch11002+ch11004)
"""
import json
import os
import struct

WORK = os.path.dirname(os.path.abspath(__file__))
JBOY = os.path.join(WORK, "jboy")

# (attire key, merged GLB path, source tag, source files)
EDGE = [("edge_00", "Edge_00-merged/edge_00_default.glb",
         "joemashups-2k19-pwm-free",
         ["EDGE_00_by_JOEMASHUPS_2K19.rar: ch34902.pac + ch34904.pac"]),
        ("edge_00_coat", "Edge_00-merged/edge_00_coat.glb",
         "joemashups-2k19-pwm-free",
         ["EDGE_00_by_JOEMASHUPS_2K19.rar: ch34902.pac + ch34904.pac"]),
        ("camo", "Edge_Camo-merged/edge_camo_default.glb",
         "wolfdanz-pwm-free",
         ["EDGE_WHITE_GRAY_CAMO_by_WolfDanz.zip: ch11002.pac"]),
        ("camo_jacket", "Edge_Camo-merged/edge_camo_jacket.glb",
         "wolfdanz-pwm-free",
         ["EDGE_WHITE_GRAY_CAMO_by_WolfDanz.zip: ch11004.pac"])]
COLORS = [("green", "Green"), ("blue", "Blue"), ("red", "Red"),
          ("yellow", "Yellow"), ("purple", "Purple"), ("black", "Black"),
          ("white", "White"), ("lightblue", "Light Blue"),
          ("fuschia", "Fuschia"), ("silver", "Silver")]
for slug, label in COLORS:
    cap = slug.capitalize() if slug != "lightblue" else "LightBlue"
    vdir = f"Edge_9pack_{cap}-merged"
    EDGE.append((slug, f"{vdir}/edge_9pack_{slug}_default.glb",
                 "mopelovesasians-pwm-free",
                 [f"EDGE_9_Attire_Pack_by_MopeLovesAsians.zip: "
                  f"{label} ch349*.pac"]))
    EDGE.append((f"{slug}_coat", f"{vdir}/edge_9pack_{slug}_coat.glb",
                 "mopelovesasians-pwm-free",
                 [f"EDGE_9_Attire_Pack_by_MopeLovesAsians.zip: "
                  f"{label} ch349*.pac"]))


def glb_stats(path):
    with open(path, "rb") as f:
        data = f.read()
    jlen, _ = struct.unpack_from("<II", data, 12)
    js = json.loads(data[20:20 + jlen])
    meshes = len(js.get("meshes", []))
    verts = tris = 0
    for m in js.get("meshes", []):
        for prim in m["primitives"]:
            pos = js["accessors"][prim["attributes"]["POSITION"]]
            verts += pos["count"]
            idx = js["accessors"][prim["indices"]]
            tris += idx["count"] // 3
    return meshes, verts, tris, os.path.getsize(path)


def main():
    index = json.load(open(os.path.join(WORK, "converted", "index.json")))
    # Refresh the .mcd byte counts to the TEXTURED (landed) GLBs.
    for slug, entry in index["characters"].items():
        for key, rec in entry["attires"].items():
            base = os.path.basename(rec["glb"])
            tex = os.path.join(WORK, "converted-textured", base)
            if os.path.exists(tex):
                rec["bytes"] = os.path.getsize(tex)
    edge = {"bakedfiles": [], "attires": {},
            "source": "joemashups-2k19-pwm-free"}
    for key, rel, source, files in EDGE:
        full = os.path.join(JBOY, rel)
        assert os.path.exists(full), f"missing {full}"
        meshes, verts, tris, nbytes = glb_stats(full)
        edge["attires"][key] = {
            "glb": f"assets/models/2k19/edge/{os.path.basename(full)}",
            "meshes": meshes, "verts": verts, "tris": tris,
            "bytes": nbytes, "sources": [source], "files": files,
        }
        print(f"edge/{key}: {meshes} meshes, {verts} verts, "
              f"{tris} tris, {nbytes:,} B")
    index["characters"]["edge"] = edge
    index["_doc"] = ("Wave-3f mods (Lane 4) — GLB conversion manifest. "
                     "Same schema as the JOEMASHUPS/wave-2/3c index. "
                     "Sources: Pro Wrestling Mods (free public files). "
                     ".mcd/.mdl via tools/mcd2glb (FIXED converter: "
                     "mdl-28B BONE variant + .mcd guard). Edge .pac via "
                     "tools/yobj2glb (JBOY pipeline). Byte counts are "
                     "the TEXTURED (landed) GLBs.")
    total_glbs = sum(len(e["attires"])
                     for e in index["characters"].values())
    total_bytes = sum(r["bytes"] for e in index["characters"].values()
                      for r in e["attires"].values())
    index["_totals"] = {"characters": len(index["characters"]),
                        "glbs": total_glbs, "bytes": total_bytes}
    out = os.path.join(WORK, "wave3f-index.json")
    with open(out, "w") as f:
        json.dump(index, f, indent=1)
    print(f"\nWROTE {out}: {len(index['characters'])} characters, "
          f"{total_glbs} GLBs, {total_bytes:,} bytes")


if __name__ == "__main__":
    main()
