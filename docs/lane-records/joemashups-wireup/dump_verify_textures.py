#!/usr/bin/env python3
"""Dump each model's key source textures as small PNGs for verification.

For every GLB in converted/index.json, find the mod's _color DDS files
(body, head, outfit, bottoms, shoes, etc.) and save 512px-max PNGs under
diag/verify-textures/<slug>_<attire>/ so renders can be cross-checked
against the source texture files (the only ground truth for the
JOEMASHUPS mods — their archives hold no reference screenshots).
"""
import json, os
from PIL import Image

WORK = os.path.expanduser("~/workspace/joemashups-wireup")
EXT = os.path.join(WORK, "extracted")
OUT = os.path.join(WORK, "diag", "verify-textures")
os.makedirs(OUT, exist_ok=True)

idx = json.load(open(os.path.join(WORK, "converted", "index.json")))

def mod_root(files):
    # first path component under extracted/ (the mod dir)
    return files[0].split("/")[0]

done = 0
for slug, ch in sorted(idx["characters"].items()):
    for att, a in sorted(ch["attires"].items()):
        root = os.path.join(EXT, mod_root(a["files"]))
        texs = []
        for dirpath, _, files in os.walk(root):
            for f in files:
                if f.lower().endswith("_color.dds"):
                    texs.append(os.path.join(dirpath, f))
        # dedupe by basename (same texture in multiple subdirs)
        seen = {}
        for t in sorted(texs):
            seen.setdefault(os.path.basename(t).lower(), t)
        outdir = os.path.join(OUT, f"{slug}_{att}")
        os.makedirs(outdir, exist_ok=True)
        for base, path in sorted(seen.items()):
            try:
                im = Image.open(path)
                im.load()
                im = im.convert("RGB")
                if max(im.size) > 512:
                    im.thumbnail((512, 512), Image.LANCZOS)
                im.save(os.path.join(outdir, base.replace(".dds", ".png")
                                     .replace(".DDS", ".png")))
            except Exception as e:
                print(f"WARN {slug}/{att} {base}: {e}")
        done += 1
        print(f"{slug}_{att}: {len(seen)} textures")
print(f"DONE: {done} models")
