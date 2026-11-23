#!/usr/bin/env python3
"""Batch-convert D1 .mcd/.mdl mods to Bannon GLBs with the UNION fixed converter
(PR #264 mcd2glb.py: Euler ZYX + dropped-weight redistribution; PR #264 mcd.py:
pal guard fix; wave-3h BONE-variant detection spliced in).

Output: converted/<slug>_<attire>.glb + converted/index.json (same schema as
wave-2/3c/3g/3h — texture_glbs.py + verify_gate.py read it).
"""
import json
import os
import subprocess
import sys

WORK = os.path.expanduser("~/workspace/bannon-hunt-72/batch-d1")
EXT = os.path.join(WORK, "extracted")
OUT = os.path.join(WORK, "converted")
MCD2GLB = os.path.join(WORK, "tools", "mcd2glb.py")

# (slug, attire_key, label, base_rel, attire_rel, source_tag)
JOBS = [
    ("akon_warrior", "default", "Akon Warrior (Umaga 2K26)",
     "umaga/967_Umaga/BaseModel/baseModel.mcd",
     "umaga/967_Umaga/967_Default_Attire/947_Attire.mcd",
     "foste244-pwm"),
    ("finance_demon", "default", "Finance Demon (Chono 2K23)",
     "chono/486_Masahiro_Chono/BaseModel/baseModel.mdl",
     "chono/486_Masahiro_Chono/486_Attire/486_Attire.mdl",
     "tkn57-pwm"),
    ("celtic_fury", "default", "Celtic Fury (Joe Hendry 2K26)",
     "hendry/Characters/1500_Joe_Hendry/BaseModel/baseModel.mcd",
     "hendry/Characters/1500_Joe_Hendry/Default_Attire/Attire.mcd",
     "jackcrimsoncaws-pwm"),
    ("chip", "default", "Chip (Miz '26 2K26)",
     "miz2026/218_The_Miz_2026/BaseModel/baseModel.mcd",
     "miz2026/218_The_Miz_2026/218_Default_Attire/218_Attire.mcd",
     "breezus-pwm"),
    ("dice", "default", "Dice (Miz Not Cursed 2K26)",
     "miznotcursed/218_The_Miz_Not_Cursed/BaseModel/baseModel.mcd",
     "miznotcursed/218_The_Miz_Not_Cursed/218_Default_Attire/218_Attire.mcd",
     "breezus-pwm"),
    ("auditor_prime", "default", "Auditor Prime (Vince '98 Suit 2K26)",
     "vince/Vince McMahon suit/BaseModel/baseModel.mcd",
     "vince/Vince McMahon suit/173_Alt_Attire/173_Attire.mcd",
     "jeb-pwm"),
    ("general_vance", "default", "General Vance (Gen. Hugh G. Rection 2K25)",
     "misfits/mia2k25/168_GENERALHUGHGRECTION/basemodel/basemodel.mcd",
     "misfits/mia2k25/168_GENERALHUGHGRECTION/168_Default_Attire/168_Attire.mcd",
     "willywardorion-pwm"),
    ("astrid", "default", "Astrid (Maryse Raw 09 2K26)",
     "maryse/Maryse Raw 09/BaseModel/baseModel.mcd",
     "maryse/Maryse Raw 09/291_Alt_Attire/291_Attire.mcd",
     "antcorex-pwm"),
    ("lady_rhiannon", "default", "Lady Rhiannon (Paige Port 2K22)",
     "paige/815_Mia_Yim_2019/Basemodel/baseModel.mdl",
     "paige/815_Mia_Yim_2019/815_Default_Attire/815_Attire.mdl",
     "robert-pwm"),
]


def main():
    only = sys.argv[1:] or None
    os.makedirs(OUT, exist_ok=True)
    index = {"_doc": "Batch D1 (hunt-72) — 2K mod conversions with the UNION "
                     "fixed converter (PR #264 ZYX + pal fix + wave-3h BONE "
                     "variant). Source: Pro Wrestling Mods (free public files).",
             "characters": {}, "failures": [], "_totals": {}}
    total_bytes = 0
    for slug, att, label, base_rel, att_rel, tag in JOBS:
        if only and slug not in only:
            continue
        out_name = f"{slug}_{att}.glb"
        out_path = os.path.join(OUT, out_name)
        base = os.path.join(EXT, base_rel)
        attp = os.path.join(EXT, att_rel)
        if not os.path.exists(base) or not os.path.exists(attp):
            print(f"SKIP {slug}/{att}: missing input")
            index["failures"].append({"slug": slug, "attire": att,
                                      "error": "missing input file"})
            continue
        r = subprocess.run([sys.executable, MCD2GLB, out_path, label, base, attp],
                           capture_output=True, text=True)
        if r.returncode != 0:
            print(f"FAIL {slug}/{att}:\n{r.stdout}\n{r.stderr}")
            index["failures"].append({"slug": slug, "attire": att,
                                      "error": (r.stdout + r.stderr)[-2000:]})
            continue
        print(f"OK {slug}/{att}: {r.stdout.strip()}")
        if r.stderr.strip():
            print(f"   stderr: {r.stderr.strip()[-500:]}")
        total_bytes += os.path.getsize(out_path)
        index["characters"].setdefault(slug, {"attires": {}})["attires"][att] = {
            "glb": out_name,
            "files": [base_rel, att_rel],
            "source": tag,
            "label": label,
        }
    index["_totals"] = {"glbs": sum(len(c["attires"]) for c in index["characters"].values()),
                        "bytes": total_bytes,
                        "failures": len(index["failures"])}
    idx_path = os.path.join(OUT, "index.json")
    if os.path.exists(idx_path) and only:
        # merge with existing index when running a subset
        prev = json.load(open(idx_path))
        prev["characters"].update(index["characters"])
        prev["failures"].extend(index["failures"])
        index = prev
        index["_totals"] = {"glbs": sum(len(c["attires"]) for c in index["characters"].values()),
                            "bytes": sum(os.path.getsize(os.path.join(OUT, a["glb"]))
                                         for c in index["characters"].values()
                                         for a in c["attires"].values()
                                         if os.path.exists(os.path.join(OUT, a["glb"]))),
                            "failures": len(index["failures"])}
    json.dump(index, open(idx_path, "w"), indent=1)
    print(f"index -> {idx_path}: {index['_totals']}")


if __name__ == "__main__":
    main()
