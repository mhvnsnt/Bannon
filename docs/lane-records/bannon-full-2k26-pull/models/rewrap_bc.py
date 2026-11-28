#!/usr/bin/env python3
"""rewrap_bc.py — fix the 12 miswrapped .dds files (lane (b), 2026-11-22).

ROOT CAUSE: several raw sizes are AMBIGUOUS across BC1/BC3/BC7 — the
chain sums collide (BC3 and BC7 are both 16 B/block, so their chains are
identical; BC1 at 2x pixels + a trailer lands on the same size too).
wrap_tex.py mapped those sizes to BC7 unconditionally, which is right for
the _nrm files but wrong for 12 _color files. Pillow decodes real BC7
fine, but mislabeled BC1/BC3 blocks decode as BLACK — so texture_stock.py
embedded black textures into the affected GLBs (all 13 CM Punk GLBs got a
black body; Cody/Punk/Nia got black eyes; etc.). The gate caught Punk via
A2 (0% skin); the rest would only have shown in the renders.

PROOF (all eye-checked 2026-11-22):
- Punk body_color (11184848) is BC1 4096x4096: the decode shows his full
  tattoo set (playing cards, cobra, STRAIGHT EDGE, Pepsi, No gimmicks
  needed). As BC7 it decodes black.
- eye_color (87408) is BC3 256x256: clean eye, no stripes. As BC1 it
  shows alternating black block-columns (16-byte blocks read as 8-byte).
- npc/jacket/shoes/u_acce (1398128) + socks (174800) are BC3 at the
  BC7 dims: coherent outfit/jacket/shoe/sock textures, no stripes.

FIX: header-only rewrite in place. The mip-0 byte length is IDENTICAL
for all interpretations of an ambiguous size (that is WHY the sizes
collide), so only the 148-byte header changes: DXGI format code + dims.
The data bytes are untouched.

After running this, re-run texture_stock.py (full batch) + gate_stock.py.
"""
import os
import struct
import sys

ROOT = os.path.dirname(os.path.abspath(__file__))
TEX = os.path.join(ROOT, "tex")

_DXGI = {"BC1": 71, "BC3": 77, "BC7": 98}

# (cak-relative path, format, w, h)
FIXES = [
    # Punk body_color x3 -> BC1 4096x4096 (tattoo proof).
    ("bakedfile01/Characters/312_CM_Punk/BaseModel/Textures/body_color.dds",
     "BC1", 4096, 4096),
    ("bakedfile03/Characters/312_CM_Punk/BaseModel/Textures/body_color.dds",
     "BC1", 4096, 4096),
    ("bakedfile03/Characters/312_CM_Punk/BaseModel/Textures_withLarryTattoo/body_color.dds",
     "BC1", 4096, 4096),
    # eye_color x3 -> BC3 256x256.
    ("bakedfile01/Characters/1025_Cody_Rhodes/BaseModel/Textures/eye_color.dds",
     "BC3", 256, 256),
    ("bakedfile01/Characters/312_CM_Punk/BaseModel/Textures/eye_color.dds",
     "BC3", 256, 256),
    ("bakedfile01/Characters/629_Nia_Jax_2019/BaseModel/Textures_629_Queen_of_the_Ring_2024/eye_color.dds",
     "BC3", 256, 256),
    # ring bell npc + jackets + shoes + socks + u_acce -> BC3 at BC7 dims.
    ("bakedfile01/Characters/273_Ring_Bell_Staff_2017/BaseModel/Textures/npc_color.dds",
     "BC3", 1024, 1024),
    ("bakedfile01/Characters/333_Jey_Uso_2019/333_Default_Attire/Textures/socks_color.dds",
     "BC3", 512, 256),
    ("bakedfile01/Characters/368_Roman_Reigns/WM41_2025/Textures/u_acce_color.dds",
     "BC3", 1024, 1024),
    ("bakedfile01/Characters/684_Mike_Rome/684_Default_Attire/Textures/jacket_color.dds",
     "BC3", 1024, 1024),
    ("bakedfile01/Characters/753_Bianca_Belair_2019/753_Default_Attire/Textures/jacket_color.dds",
     "BC3", 1024, 1024),
    ("bakedfile03/Characters/814_Iyo_Sky/814_Default_Attire/Textures/shoes_color.dds",
     "BC3", 1024, 1024),
]


def rewrap(path, fmt, w, h):
    with open(path, "r+b") as fh:
        d = fh.read(148)
        assert d[:4] == b"DDS ", f"{path}: not a wrapped DDS"
        old_fmt = struct.unpack("<I", d[128:132])[0]
        old_w, old_h = struct.unpack("<II", d[16:24])
        assert old_fmt == 98, f"{path}: expected BC7 header, got {old_fmt}"
        # height @12, width @16, DXGI format @128. Pitch @20 unchanged
        # (mip-0 length is identical across interpretations).
        fh.seek(12)
        fh.write(struct.pack("<II", h, w))
        fh.seek(128)
        fh.write(struct.pack("<I", _DXGI[fmt]))
    return old_fmt, old_w, old_h


def main():
    sys.path.insert(0, os.path.join(ROOT, "repo-tools"))
    from dds_load import load_dds_image
    import numpy as np
    n = 0
    for rel, fmt, w, h in FIXES:
        p = os.path.join(TEX, rel)
        if not os.path.exists(p):
            print(f"MISSING: {rel}")
            continue
        old_fmt, old_w, old_h = rewrap(p, fmt, w, h)
        # verify: decodes coherent now (Pillow handles BC1/BC3 natively).
        im = load_dds_image(p).convert("RGB")
        a = np.asarray(im).astype(float)
        print(f"{rel}: BC7 {old_w}x{old_h} -> {fmt} {w}x{h} | "
              f"decode {im.size} mean {a.mean():.1f} "
              f"pct>20 {(a.max(axis=2) > 20).mean():.1%}")
        assert a.mean() > 5, f"{rel}: still black after rewrap!"
        n += 1
    print(f"rewrapped {n}/{len(FIXES)}")


if __name__ == "__main__":
    main()
