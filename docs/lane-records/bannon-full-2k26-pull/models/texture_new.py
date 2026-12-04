#!/usr/bin/env python3
"""Lane (b)2 — texture the 14 female-ref GLBs + 5 pre-extracted GLBs.

Reuses texture_stock.py's proven machinery (same JPEG q88/PNG embed,
same alias/override/flat tables) with per-job overrides:
  - femrefs: CONVERTED=converted-femref, OUTDIR=textured-femref,
    textures from tex/ (wrapped .dds) via the stock collect_textures.
  - prex: CONVERTED=converted-prex, OUTDIR=textured-prex,
    textures from the extracted pack dirs (real .dds) via a pack-aware
    collect_textures (scans each .mcd's own Textures/ + the char dir).

Hair colours: the 14 female refs take referee_f_10's value; Goldust is
bald (fallback); Garcia dark brown; Eddie black; HBK '97 dirty blond;
Kelly Kelly already in the table (blonde).
"""
import json, os, sys

W = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, W)
import texture_stock as ts

PREX = os.path.expanduser("~/workspace/2k26-preextracted-hunt/extracted")

FEMREFS = [
    ("260_Referee_F_00", "referee_f_00"),
    ("260_Referee_F_20", "referee_f_20"),
    ("260_Referee_F_30", "referee_f_30"),
    ("260_Referee_F_40", "referee_f_40"),
    ("260_Referee_F_50", "referee_f_50"),
    ("260_Referee_F_60", "referee_f_60"),
    ("260_Referee_F_70", "referee_f_70"),
    ("260_Referee_F_80", "referee_f_80"),
    ("260_Referee_F_90", "referee_f_90"),
    ("261_Referee_F_2_00", "referee_f_2_00"),
    ("261_Referee_F_2_10", "referee_f_2_10"),
    ("261_Referee_F_2_20", "referee_f_2_20"),
    ("261_Referee_F_2_30", "referee_f_2_30"),
    ("261_Referee_F_2_40", "referee_f_2_40"),
]

PREX_MODELS = [
    ("goldust", "default_attire",
     ["goldust/BaseModel/baseModel.mcd",
      "goldust/1509_Alt_Attire/1509_Attire.mcd"],
     os.path.join(PREX, "goldust")),
    ("daniel_garcia", "default_attire",
     ["Daniel Garcia by JoeMashups/BaseModel/baseModel.mcd",
      "Daniel Garcia by JoeMashups/536_Alt_Attire/536_Attire.mcd"],
     os.path.join(PREX, "daniel_garcia")),
    ("eddie_guerrero", "summerslam_2005",
     ["118_Eddie_Guerrero_2018Eddie_Guerrero__summerslam_2005/BaseModel/baseModel.mcd",
      "118_Eddie_Guerrero_2018Eddie_Guerrero__summerslam_2005/118_WM20/118_Attire.mcd"],
     os.path.join(PREX, "eddie_ss2005")),
    ("shawn_michaels", "survivor_series_1997",
     ["Shawn Michaels survivor series 1997 backport from 2k26 to wwe2k25/365_Shawn_Michaels_2005/BaseModel/baseModel.mcd",
      "Shawn Michaels survivor series 1997 backport from 2k26 to wwe2k25/365_Shawn_Michaels_2005/365_WM21/365_Attire.mcd"],
     os.path.join(PREX, "hbk_ss97")),
    ("kelly_kelly", "2k26_stock",
     ["Kelly Kelly 2k26 Backport/147_Stephanie_McMahon_2018/BaseModel/baseModel.mcd",
      "Kelly Kelly 2k26 Backport/147_Stephanie_McMahon_2018/147_Default_Attire/147_Attire.mcd"],
     os.path.join(PREX, "kelly_kelly")),
]

ts.HAIR_COLOR.update({slug: (0.20, 0.15, 0.10) for _, slug in FEMREFS})
ts.HAIR_COLOR.update({
    "goldust": (0.05, 0.04, 0.035),
    "daniel_garcia": (0.09, 0.07, 0.05),
    "eddie_guerrero": (0.05, 0.04, 0.035),
    "shawn_michaels": (0.42, 0.32, 0.18),
})


def collect_prex(mcd_files):
    """Pack-aware collector: mcd_files are paths RELATIVE to the current
    pack root (ts.EXTRACTED is monkeypatched per pack). Scans each .mcd's
    own Textures/ dir (last-wins: base -> attire) + the whole pack tree
    as fallback (first-wins, never shadows the .mcd dirs)."""
    own, all_tex = {}, {}

    def scan(d, target, last_wins=False):
        if not os.path.isdir(d):
            return
        for fn in os.listdir(d):
            if fn.lower().endswith(".dds"):
                k = fn.rsplit(".", 1)[0].lower().rstrip(".")
                if last_wins:
                    target[k] = os.path.join(d, fn)
                else:
                    target.setdefault(k, os.path.join(d, fn))

    for rel in mcd_files:
        d = os.path.join(ts.EXTRACTED, os.path.dirname(rel), "Textures")
        scan(d, own, last_wins=True)
        scan(d, all_tex, last_wins=True)
    for dirpath, _dirs, _files in os.walk(ts.EXTRACTED):
        if os.path.basename(dirpath) == "Textures":
            scan(dirpath, all_tex)
    return own, all_tex


def main():
    report = {"glbs": {}}
    # ---- female refs (stock path) ----
    ts.CONVERTED = os.path.join(W, "converted-femref")
    ts.OUTDIR = os.path.join(W, "textured-femref")
    os.makedirs(ts.OUTDIR, exist_ok=True)
    for char_dir, slug in FEMREFS:
        glb_rel = f"assets/models/2k26/{slug}/base.glb"
        files = [f"bakedfile01/Characters/{char_dir}/BaseModel/baseModel.mcd"]
        log = {"slug": slug, "attire": "base"}
        try:
            ts.texture_glb(slug, glb_rel, files, log)
            print(f"OK {slug}/base: {log['materials']} materials, "
                  f"{len(log.get('textured', []))} textured, "
                  f"{len(log.get('flat', []))} flat, "
                  f"{len(log.get('unresolved_grey', []))} grey, "
                  f"{log['in_bytes']//1024}K -> {log['out_bytes']//1024}K",
                  flush=True)
        except Exception as e:
            print(f"FAIL {slug}/base: {e}", flush=True)
            log["error"] = str(e)
        report["glbs"][f"{slug}/base"] = log
    # ---- pre-extracted (pack path) ----
    ts.CONVERTED = os.path.join(W, "converted-prex")
    ts.OUTDIR = os.path.join(W, "textured-prex")
    os.makedirs(ts.OUTDIR, exist_ok=True)
    ts.collect_textures = collect_prex
    for slug, attire, files, pack_root in PREX_MODELS:
        ts.EXTRACTED = pack_root
        glb_rel = f"assets/models/2k26/{slug}/{attire}.glb"
        log = {"slug": slug, "attire": attire}
        try:
            ts.texture_glb(slug, glb_rel, files, log)
            print(f"OK {slug}/{attire}: {log['materials']} materials, "
                  f"{len(log.get('textured', []))} textured, "
                  f"{len(log.get('flat', []))} flat, "
                  f"{len(log.get('unresolved_grey', []))} grey, "
                  f"{log['in_bytes']//1024}K -> {log['out_bytes']//1024}K",
                  flush=True)
        except Exception as e:
            print(f"FAIL {slug}/{attire}: {e}", flush=True)
            log["error"] = str(e)
        report["glbs"][f"{slug}/{attire}"] = log
    json.dump(report, open(os.path.join(W, "texture-new-report.json"), "w"),
              indent=1)
    n_grey = sum(len(l.get("unresolved_grey", []))
                 for l in report["glbs"].values())
    n_fail = sum(1 for l in report["glbs"].values() if "error" in l)
    print(f"DONE: {len(report['glbs'])} GLBs, {n_fail} failures, "
          f"{n_grey} unresolved-grey meshes total")


if __name__ == "__main__":
    main()
