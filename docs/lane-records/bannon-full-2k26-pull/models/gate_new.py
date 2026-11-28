#!/usr/bin/env python3
"""Lane (b)2 — gate the 14 female-ref + 5 pre-extracted textured GLBs.

Reuses gate_stock.py's Stage-A checks (A0/A1/A5/A7/A8/A2/A3/A4 — the
fixed gate with the resize-before-RGB A3 order) with per-model texture
and source roots:
  - femrefs: textures from tex/bakedfile01 (char dir + _Shared),
    sources from tex/ (the .mcds live there, not mcd-pull/all).
  - prex: textures + sources from the extracted pack dir.
The FIXED conv-tools mcd.py is forced into sys.modules['mcd'] so A4
parses with the 3-variant BONE detection (repo-tools/mcd.py is stale).
"""
import json, os, sys

W = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(W, "conv-tools"))
import mcd as fixed_mcd  # noqa: F401  (fixed parser)
sys.modules["mcd"] = fixed_mcd
sys.path.insert(0, W)
import gate_stock as gs

PREX = os.path.expanduser("~/workspace/2k26-preextracted-hunt/extracted")
TEX = os.path.join(W, "tex")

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


def collect_tex_color(root):
    out, seen = [], set()
    for dirpath, _, files in os.walk(root):
        if os.path.basename(dirpath) != "Textures":
            continue
        for f in files:
            if f.lower().endswith("_color.dds"):
                p = os.path.join(dirpath, f)
                if p not in seen:
                    seen.add(p)
                    out.append(p)
    return out


def tex_names(root):
    names = set()
    for dirpath, _, files in os.walk(root):
        if os.path.basename(dirpath) == "Textures":
            names.update(f.lower() for f in files)
    return names


def gate_model(slug, att, glb_path, source_root, source_files, tex_roots,
               report):
    key = f"{slug}/{att}"
    entry = {"glb": f"assets/models/2k26/{slug}/{att}.glb", "checks": []}
    report[key] = entry
    if not os.path.exists(glb_path):
        entry["checks"].append(("exists", False, "GLB missing"))
        return False
    js, binary = gs.load_glb(glb_path)
    log = entry["checks"]
    gs.check_indices(js, binary, log)
    gs.check_structure(js, binary, log)
    gs.check_normals_winding(js, binary, log)
    gs.check_skinning(js, binary, log)
    gs.check_skin_complete(js, log)
    names = set()
    for r in tex_roots:
        names |= tex_names(r)
    body_is_npc = ("npc_color.dds" in names
                   and "body_color.dds" not in names)
    gs.check_uv_orientation(js, binary, log, body_is_npc=body_is_npc)
    tex_files = []
    for r in tex_roots:
        tex_files += collect_tex_color(r)
    gs.check_texture_assignment(js, binary, slug, att, log, tex_files)
    gs.EXT = source_root
    gs.check_parts_complete(js, source_files, log)
    ok = all(c[1] for c in log)
    print(f"[{'PASS' if ok else 'FAIL'}] {key}")
    for name, cok, detail in log:
        print(f"    {'ok ' if cok else 'BAD'} {name}: {detail}")
    return ok


def main():
    report = {}
    n_pass = n_fail = 0
    for char_dir, slug in FEMREFS:
        glb = os.path.join(W, "textured-femref", slug, "base.glb")
        files = [f"bakedfile01/Characters/{char_dir}/BaseModel/baseModel.mcd"]
        char_root = os.path.join(TEX, "bakedfile01", "Characters", char_dir)
        shared_root = os.path.join(TEX, "bakedfile01", "Characters", "_Shared")
        ok = gate_model(slug, "base", glb, TEX, files,
                        [char_root, shared_root], report)
        n_pass += ok
        n_fail += (not ok)
    for slug, att, files, pack_root in PREX_MODELS:
        glb = os.path.join(W, "textured-prex", slug, att + ".glb")
        ok = gate_model(slug, att, glb, pack_root, files,
                        [pack_root], report)
        n_pass += ok
        n_fail += (not ok)
    json.dump(report, open(os.path.join(W, "verify-gate-new-report.json"),
                           "w"), indent=1)
    print(f"\nGATE: {n_pass} PASS, {n_fail} FAIL")
    print("report -> verify-gate-new-report.json")
    sys.exit(0 if n_fail == 0 else 1)


if __name__ == "__main__":
    main()
