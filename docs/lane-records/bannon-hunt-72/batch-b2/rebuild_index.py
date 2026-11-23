#!/usr/bin/env python3
"""Rebuild converted/index.json in the wave-3h schema from the converter log.

The batch converter writes the flat per-slug index; texture_glbs.py and
verify_gate.py read the wave-3h schema (characters[slug].attires[key] with
glb repo path + files list). Re-run after every conversion.
"""
import json
import os
import re

WORK = os.path.expanduser("~/workspace/bannon-hunt-72/batch-b2")

JOBS = {
    "chris_bey": ("default",
                  "assets/models/2k26/chris_bey/chris_bey_default.glb",
                  ["chris_bey/CHRIS BEY by thirteen/2K26/BaseModel/baseModel.mcd",
                   "chris_bey/CHRIS BEY by thirteen/2K26/719_Alt_Attire/719_Attire.mcd"],
                  ["thirteen-pwm-free-2k26"]),
    "carmelo_hayes": ("mitb",
                      "assets/models/2k26/carmelo_hayes/carmelo_hayes_mitb.glb",
                      ["carmelo/947_Carmelo_Hayes/BaseModel/baseModel.mdl",
                       "carmelo/947_Carmelo_Hayes/947_Default_Attire/947_Attire.mdl"],
                      ["dwebb199-pwm-free-2k24"]),
    "keith_lee": ("default",
                  "assets/models/2k26/keith_lee/keith_lee_default.glb",
                  ["keith_lee/placeholder_127_a0/BaseModel/BaseModel.mdl",
                   "keith_lee/placeholder_127_a0/127_alt_attire/127_Attire.mdl"],
                  ["breezus-pwm-free-2k24"]),
    "trick_williams": ("rr26",
                       "assets/models/2k26/trick_williams/trick_williams_rr26.glb",
                       ["trick_rr26/Trick Williams RR26 by Jebuscrisps/1046_Trick_Williams/BaseModel/baseModel.mcd",
                        "trick_rr26/Trick Williams RR26 by Jebuscrisps/1046_Trick_Williams/1046_Default_Attire/1046_Attire.mcd"],
                       ["jebuscrisps-pwm-free-2k26"]),
}

log = ""
for name in ("convert_b2c.log", "convert_b2b.log", "convert_b2.log"):
    p = os.path.join(WORK, name)
    if os.path.exists(p):
        log += open(p).read()
stats = {}
for m in re.finditer(r"(\w+\.glb): (\d+) meshes, (\d+) verts, (\d+) tris, (\d+) bytes", log):
    stats[m.group(1)] = {"meshes": int(m.group(2)), "verts": int(m.group(3)),
                         "tris": int(m.group(4)), "bytes": int(m.group(5))}
# Bytes always come from disk (logs may be stale across re-runs).
for base in list(stats):
    p = os.path.join(WORK, "converted", base)
    if os.path.exists(p):
        stats[base]["bytes"] = os.path.getsize(p)
idx = {"_doc": "Batch-b2 celeb stand-ins — GLB conversion manifest (wave-3h schema). "
               "Fixed converter PR #264 + wave-3h BONE-variant detection (union).",
       "characters": {}, "failures": [], "_totals": {}}
total = 0
for slug, (key, glb, files, sources) in JOBS.items():
    base = os.path.basename(glb)
    if base not in stats:
        idx["failures"].append(f"{slug}/{key}: no converter stats for {base}")
        continue
    s = stats[base]
    total += s["bytes"]
    idx["characters"][slug] = {"bakedfiles": [], "attires": {key: {
        "glb": glb, "meshes": s["meshes"], "verts": s["verts"], "tris": s["tris"],
        "bytes": s["bytes"], "sources": sources, "files": files, "source_files": files}}}
idx["_totals"] = {"glbs": len(idx["characters"]), "bytes": total}
json.dump(idx, open(os.path.join(WORK, "converted", "index.json"), "w"), indent=1)
print(f"index rebuilt: {len(idx['characters'])} chars, {total} bytes, "
      f"{len(idx['failures'])} failures")
