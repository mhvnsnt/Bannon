#!/usr/bin/env python3
"""Batch-convert JOEMASHUPS 2K26 mods (extracted .mcd) to Bannon GLBs.

Pairs each mod's baseModel.mcd with its main attire .mcd, plus outfit
variants (*_Outfit.mcd) and the Cena towel prop. Skips untitled.mcd
(a duplicate baseModel packed in Cena's Textures folder).

Output: converted/<slug>_<attire>.glb + converted/index.json (same
schema as the 2K26-models payload index).
"""
import os, sys, json, subprocess

WORK = os.path.expanduser("~/workspace/joemashups-wireup")
EXT = os.path.join(WORK, "extracted")
OUT = os.path.join(WORK, "converted")
MCD2GLB = os.path.expanduser(
    "~/workspace/bannon-2k26-models/payload/tools/mcd2glb/mcd2glb.py")

# (mod dir, slug, [(attire_key, attire_mcd_basename_pattern, label)]) —
# pattern is a substring match on the .mcd filename; None = main attire
# (the non-base, non-outfit, non-untitled .mcd in the tree).
JOBS = [
    ("TEST", "test", [("default", None, "Test")]),
    ("Randy_Orton_Rated_RKO", "randy_orton",
     [("rated_rko", None, "Randy Orton (Rated RKO)")]),
    ("Edge_Rated_RKO", "edge",
     [("rated_rko", None, "Edge (Rated RKO)")]),
    ("Big_E_NXT", "big_e",
     [("nxt", "384_Attire", "Big E (NXT)"),
      ("outfit", "2937_Big_E_Outfit", "Big E (Outfit)")]),
    ("El_Grande_Americano", "el_grande_americano",
     [("default", None, "El Grande Americano")]),
    ("Kelly_Kelly", "kelly_kelly", [("default", None, "Kelly Kelly")]),
    ("Bron_Breakker_Backlash", "bron_breakker",
     [("backlash", "Attire", "Bron Breakker (Backlash)"),
      ("outfit", "2934_BronB_Outfit", "Bron Breakker (Outfit)")]),
    ("Torrie_Wilson", "torrie_wilson", [("default", None, "Torrie Wilson")]),
    ("Nic_Nemeth__26", "nic_nemeth", [("2026", None, "Nic Nemeth '26")]),
    ("Roman_Reigns", "roman_reigns",
     [("joemashups", None, "Roman Reigns (JOEMASHUPS)")]),
    ("CM_Punk", "cm_punk",
     [("joemashups", None, "CM Punk (JOEMASHUPS)")]),
    ("Kendal_Grey", "kendal_grey",
     [("default", "1027_Attire", "Kendal Grey"),
      ("outfit", "2938_JuliusC_Outfit", "Kendal Grey (Outfit)")]),
    ("Austin_Theory_Vision", "austin_theory",
     [("vision", None, "Austin Theory (Vision)")]),
    ("Logan_Paul_Vision", "logan_paul",
     [("vision", None, "Logan Paul (Vision)")]),
    ("John_Cena_SNME", "john_cena",
     [("snme", "139_Attire", "John Cena (SNME)")]),
    ("Roman_Reigns_WM42", "roman_reigns",
     [("wm42", None, "Roman Reigns (WM42)")]),
    ("CM_Punk_WM42", "cm_punk",
     [("wm42", None, "CM Punk (WM42)")]),
    ("Rusev_WM42", "rusev", [("wm42", None, "Rusev (WM42)")]),
    ("IshowSpeed_WM42", "ishowspeed",
     [("wm42", None, "IshowSpeed (WM42)")]),
    ("Finn_Balor__26", "finn_balor", [("2026", None, "Finn Balor '26")]),
    ("Randy_Orton_WM42", "randy_orton",
     [("wm42", None, "Randy Orton (WM42)")]),
]

def find_mcds(moddir):
    out = []
    for root, _, files in os.walk(os.path.join(EXT, moddir)):
        for f in files:
            if f.endswith(".mcd"):
                out.append(os.path.join(root, f))
    return out

def pick_attire(mcds, pattern):
    cands = [m for m in mcds
             if os.path.basename(m) != "baseModel.mcd"
             and "untitled.mcd" not in m
             and "_Outfit" not in os.path.basename(m)]
    if pattern:
        cands = [m for m in cands if pattern in os.path.basename(m)]
        # outfit patterns live in the _Outfit files — re-include them
        if not cands:
            cands = [m for m in mcds if pattern in os.path.basename(m)]
    return cands[0] if cands else None

def main():
    os.makedirs(OUT, exist_ok=True)
    index = {"_doc": "JOEMASHUPS 2K26 mods — GLB conversion manifest. "
                     "Same schema as assets/models/2k26/index.json. "
                     "Source: Pro Wrestling Mods (free public files), "
                     "extracted .mcd pairs converted with tools/mcd2glb.",
             "characters": {}, "failures": [], "_totals": {}}
    total_glbs = total_bytes = 0
    for moddir, slug, attires in JOBS:
        mcds = find_mcds(moddir)
        base = [m for m in mcds if os.path.basename(m) == "baseModel.mcd"]
        if not base:
            index["failures"].append(f"{moddir}: no baseModel.mcd")
            continue
        base = base[0]
        char = index["characters"].setdefault(
            slug, {"bakedfiles": [], "attires": {}, "source": "joemashups"})
        for key, pattern, label in attires:
            att = pick_attire(mcds, pattern)
            if not att:
                index["failures"].append(f"{moddir}/{key}: no attire .mcd")
                continue
            outname = f"{slug}_{key}.glb"
            outpath = os.path.join(OUT, outname)
            # Outfit variants are PARTIAL files (one mesh — M_Outfit, the
            # singlet) meant to layer over the default attire. Convert as a
            # 3-way merge [base, default, outfit]; the converter's
            # last-wins dedup lets the outfit's M_Outfit override the
            # default's. (Outfit-only conversion renders a bald barefoot
            # mannequin with singlet fragments — proven on PAC, 2026-11-20.)
            srcs = [base, att]
            if key == "outfit":
                default_att = pick_attire(mcds, None)
                if default_att and default_att != att:
                    srcs = [base, default_att, att]
            r = subprocess.run(
                [sys.executable, MCD2GLB, outpath, label] + srcs,
                capture_output=True, text=True)
            if r.returncode != 0 or not os.path.exists(outpath):
                index["failures"].append(
                    f"{moddir}/{key}: converter failed: {r.stderr[-300:]}")
                continue
            # parse the converter's summary line for counts
            meshes = verts = tris = 0
            for line in r.stdout.splitlines():
                if "meshes," in line and "verts" in line:
                    try:
                        parts = line.split(":")[1].split(",")
                        meshes = int(parts[0].split()[0])
                        verts = int(parts[1].split()[0])
                        tris = int(parts[2].split()[0])
                    except Exception:
                        pass
            nbytes = os.path.getsize(outpath)
            char["attires"][key] = {
                "glb": f"assets/models/2k26/{slug}/{outname}",
                "meshes": meshes, "verts": verts, "tris": tris,
                "bytes": nbytes,
                "sources": ["joemashups-pwm-free"],
                "files": [os.path.relpath(s, EXT) for s in srcs],
            }
            total_glbs += 1
            total_bytes += nbytes
            print(f"OK {outname}: {meshes} meshes, {verts} verts, "
                  f"{tris} tris, {nbytes} bytes")
    # towel prop (standalone, 2 bones — not a wrestler attire)
    towel = os.path.join(EXT, "John_Cena_SNME/6385_John_Cena_Towel/"
                              "6385_John_Cena_Towel.mcd")
    if os.path.exists(towel):
        outpath = os.path.join(OUT, "cena_towel_prop.glb")
        r = subprocess.run(
            [sys.executable, MCD2GLB, outpath, "John Cena Towel (prop)",
             towel], capture_output=True, text=True)
        if r.returncode == 0 and os.path.exists(outpath):
            print(f"OK cena_towel_prop.glb: {os.path.getsize(outpath)} bytes")
            index.setdefault("props", {})["cena_towel"] = {
                "glb": "assets/models/2k26/john_cena/cena_towel_prop.glb",
                "bytes": os.path.getsize(outpath),
                "files": [os.path.relpath(towel, EXT)],
            }
            total_glbs += 1
            total_bytes += os.path.getsize(outpath)
        else:
            index["failures"].append(f"towel prop failed: {r.stderr[-300:]}")
    index["_totals"] = {"characters": len(index["characters"]),
                        "glbs": total_glbs, "bytes": total_bytes}
    with open(os.path.join(OUT, "index.json"), "w") as f:
        json.dump(index, f, indent=1)
    print(f"\nDONE: {total_glbs} GLBs, {total_bytes} bytes, "
          f"{len(index['failures'])} failures")
    for fail in index["failures"]:
        print("FAIL:", fail)

if __name__ == "__main__":
    main()
