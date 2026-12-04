#!/usr/bin/env python3
"""Build the face-paint design registry (assets/creation/face-paint/).

The paint library starts with the 31 real face-paint designs extracted
from Virtual Pro Wrestling 2 (PS2) by the VPW2 render lane — real paint
artwork from a real wrestling game, used as the first designs the engine
can put on a face. 2K26's own 270 FACE_PAINT parts have no texture assets
in hand (their DDS files sit in the unextracted Tier 4 CAKs), so they are
listed as pending, not faked.

Designs are named by number only ("VPW2 Paint 01" ...) — the source files
carry texture ids, not names, and no name is invented.

Usage: python3 build_face_paint_registry.py
Input: face-paint/*.png (this dir — copied from the VPW2 render lane).
Output: face-paint-registry.json in this directory.
"""
import glob
import json
import os

from PIL import Image

WORK = os.path.dirname(os.path.abspath(__file__))
PAINT_DIR = os.path.join(WORK, "face-paint")


def main():
    files = sorted(glob.glob(os.path.join(PAINT_DIR, "*.png")))
    designs = []
    for i, p in enumerate(files, 1):
        im = Image.open(p).convert("RGBA")
        alpha = im.getchannel("A")
        px = list(alpha.getdata())
        transparent = sum(1 for v in px if v == 0)
        designs.append({
            "id": f"vpw2_{i:02d}",
            "name": f"VPW2 Paint {i:02d}",
            "file": f"assets/creation/face-paint/vpw2/{os.path.basename(p)}",
            "source_file": os.path.basename(p),
            "source_game": "Virtual Pro Wrestling 2 (PS2)",
            "width": im.width,
            "height": im.height,
            "transparent_px": transparent,
            "total_px": len(px),
            "transparent_fraction": round(transparent / len(px), 3),
        })
    out = {
        "_meta": {
            "source": ("VPW2 face-paint textures extracted by the VPW2 "
                       "render lane (~/workspace/creator-vpw2-renders/"
                       "textures/face_paint/)"),
            "built_by": "tools/customize/build_face_paint_registry.py",
            "note": ("2K26 FACE_PAINT parts (270 in the CAS catalog) have "
                     "no texture assets in hand — their DDS files are in "
                     "the unextracted Tier 4 CAKs. They join this registry "
                     "when extracted; nothing is faked meanwhile."),
        },
        "designs": designs,
    }
    dest = os.path.join(WORK, "face-paint-registry.json")
    with open(dest, "w") as f:
        json.dump(out, f, indent=1)
    print(f"wrote {dest} ({os.path.getsize(dest)} bytes)")
    print(f"designs: {len(designs)}")
    for d in designs:
        print(f"  {d['id']} {d['source_file']} "
              f"{d['width']}x{d['height']} "
              f"transparent {d['transparent_fraction']:.0%}")


if __name__ == "__main__":
    main()
