#!/usr/bin/env python3
"""Measure the 2K tier sample (converted GLBs on disk) with game labels.
Saves 2k_measured.json + prints per-generation stats for the tier ladder.
"""
import glob
import json
import statistics
import sys

sys.path.insert(0, "/home/hatch/workspace/newer-models-round2/ws6")
from measure_glb import measure_file  # noqa: E402

WS = "/home/hatch/workspace/newer-models-round2/ws6"
ZH = "/home/hatch/workspace/bannon-hunt-72/batch-zh/bannon/assets/models/2k26"
W3B = "/home/hatch/workspace/joemashups-convert-wave3b/converted"
BC = "/home/hatch/workspace/bannon-hunt-72/batch-c/convert-mcd/converted"

# (game, label, glob pattern) — full variants only; partial/baked duplicates noted
SAMPLES = [
    ("2K26", "Scott Hall (Jeb mod)", ZH + "/scott_hall/*.glb"),
    ("2K26", "Sting", ZH + "/sting/*.glb"),
    ("2K26", "CM Punk (stock)", ZH + "/cm_punk/*.glb"),
    ("2K26", "JOEMASHUPS wave3b", W3B + "/*.glb"),
    ("2K25", "Penta 2K25", W3B + "/penta_2k25.glb"),
    ("2K25", "Kushida 2K25", BC + "/marquis_kushida_2k25.glb"),
    ("2K24", "2K24 mods", BC + "/*_2k24.glb"),
    ("2K23", "Komander 2K23", BC + "/solaris_justice_komander_2k23.glb"),
    ("2K22", "2K22 mods (mcd2glb)", BC + "/*_2k22.glb"),
    ("2K19", "2019 models (full variants)", None),  # handled below
]
# 2K22 Sketchfab rips (measured remotely, from tripo_measured_remote.json)
REMOTE_2K22 = {
    "models/Models tripo3d/wwe-rhea_ripley_2k22.glb": "Rhea Ripley 2K22 (Sketchfab rip)",
    "models/Models tripo3d/wwe_brock_lesnar_2k22.glb": "Brock Lesnar 2K22 (Sketchfab rip)",
    "models/Models tripo3d/wwe_damian_priest_2k22.glb": "Damian Priest 2K22 (Sketchfab rip)",
    "models/Models tripo3d/wwe_goldberg_2k22.glb": "Goldberg 2K22 (Sketchfab rip)",
}
# 2K19 full variants (the __bakedfile01 files carry the full mesh; non-baked are partial)
K19_FULL = [
    ZH + "/rhea_ripley_2019/default_attire__bakedfile01.glb",
    ZH + "/alexa_bliss_2019/default_attire.glb",
    ZH + "/jey_uso_2019/default_attire.glb",
    ZH + "/nia_jax_2019/default_attire__bakedfile01.glb",
    ZH + "/nia_jax_2019/queen_of_the_ring_2024__bakedfile01.glb",
]

out = []
for game, label, pat in SAMPLES:
    if pat is None:
        continue
    for p in sorted(glob.glob(pat)):
        # skip the 2K25 penta file when measuring the 2K26 wave3b set (counted under 2K25)
        if game == "2K26" and p.endswith("penta_2k25.glb"):
            continue
        m = measure_file(p)
        out.append({"game": game, "label": label, "file": p,
                    "verts": m["verts"], "tris": m["tris"],
                    "prims": m["primitives"], "joints": m["joints"],
                    "method": "measured (converted GLB on disk)"})
for p in K19_FULL:
    m = measure_file(p)
    out.append({"game": "2K19", "label": "2019 model (full variant)", "file": p,
                "verts": m["verts"], "tris": m["tris"],
                "prims": m["primitives"], "joints": m["joints"],
                "method": "measured (converted GLB on disk)"})
remote = json.load(open(WS + "/tripo_measured_remote.json"))
for rel, label in REMOTE_2K22.items():
    m = remote[rel]
    out.append({"game": "2K22", "label": label,
                "file": "mhvnsnt/Bannon:muse/web-upgrade:" + rel,
                "verts": m["verts"], "tris": m["tris"],
                "prims": m["primitives"], "joints": m["joints"],
                "method": "measured (JSON chunk via Range fetch)"})

json.dump(out, open(WS + "/2k_measured.json", "w"), indent=1)
for game in ["2K26", "2K25", "2K24", "2K23", "2K22", "2K19"]:
    vals = [o["tris"] for o in out if o["game"] == game]
    print("%s n=%d mean=%.0f median=%d min=%d max=%d" % (
        game, len(vals), statistics.mean(vals), statistics.median(vals),
        min(vals), max(vals)))
allv = [o["tris"] for o in out]
print("ALL 2K n=%d mean=%.0f median=%d min=%d max=%d" % (
    len(allv), statistics.mean(allv), statistics.median(allv),
    min(allv), max(allv)))
