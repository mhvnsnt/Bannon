#!/usr/bin/env python3
"""wrap_tex.py — wrap raw 2K26 .tex data (BC blocks, no header) into valid
DDS files (DX10 header, mip 0 only) so texture_glbs.py / dds_load can read
them. Lane (b) MODELS, full 2K26 pull.

The CAK extracts land named *.dds (the CAK `name` field) but contain RAW BC
data — no DDS header. This script wraps them IN PLACE (raw is recoverable
from the VM subsets tree, which keeps the raw extracts).

(size, name) -> (format, w, h) table — derived from chain arithmetic and
pinned by the texture NAMES in each size class (see analysis 2026-11-22):
  trailer variants of the same (format, dims) wrap identically — only mip 0
  matters. Ambiguous sizes disambiguate by suffix: _color -> BC1,
  _nrm -> BC7.

Usage:
  wrap_tex.py --survey          list distinct sizes + counts, flag unknowns
  wrap_tex.py --validate        wrap one sample per (size, format, dims)
                                class into validation/ + decode to PNG
                                for eye-checking (DO THIS FIRST)
  wrap_tex.py --wrap            wrap everything in place
  wrap_tex.py --wrap --only-size 5592424   wrap one size class only
"""
import argparse
import os
import struct
import sys
from collections import Counter, defaultdict

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)),
                                "repo-tools"))

# Header writer inlined from repo tools/crowd/dds_wrap.py (CLI-only script):
# DX10 header declaring ONE mip level (mip 0 only) + the mip-0 bytes.
_DXGI = {"BC1": 71, "BC3": 77, "BC5": 83, "BC7": 98}
_BPP = {"BC1": 8, "BC3": 16, "BC5": 16, "BC7": 16}


def write_dds(src, dst, fmt, w, h):
    raw = open(src, "rb").read()
    mip0_len = (w // 4) * (h // 4) * _BPP[fmt]
    assert len(raw) >= mip0_len, f"{src} too small ({len(raw)} < {mip0_len})"
    mip0 = raw[:mip0_len]
    hdr = bytearray()
    hdr += b"DDS "
    hdr += struct.pack("<I", 124)
    hdr += struct.pack("<I", 0xA1007)
    hdr += struct.pack("<I", h)
    hdr += struct.pack("<I", w)
    hdr += struct.pack("<I", len(mip0))
    hdr += struct.pack("<I", 0)
    hdr += struct.pack("<I", 1)
    hdr += b"\x00" * 44
    hdr += struct.pack("<I", 32)
    hdr += struct.pack("<I", 0x4)
    hdr += b"DX10"
    hdr += struct.pack("<5I", 0, 0, 0, 0, 0)
    hdr += struct.pack("<I", 0x1000)
    hdr += struct.pack("<4I", 0, 0, 0, 0)
    assert len(hdr) == 128
    hdr += struct.pack("<5I", _DXGI[fmt], 3, 0, 1, 0)
    open(dst, "wb").write(bytes(hdr) + mip0)

ROOT = os.path.dirname(os.path.abspath(__file__))
TEX_ROOT = os.path.join(ROOT, "tex")

# size -> (format, w, h). None format = decide by name (see by_name()).
SIZE_TABLE = {
    2744: ("BC1", 64, 64),
    10936: ("BC1", 128, 128),
    21864: ("BC1", 256, 128),
    21872: ("BC7", 128, 128),
    43704: ("BC1", 256, 256),
    43728: ("BC7", 256, 128),
    87400: ("BC1", 512, 256),   # FIXED 2026-11-22: was BC7 256^2 (garbage);
    87408: ("BC7", 256, 256),   # BC1 512x256 chain sum is EXACT; eye-checked
    174776: ("BC1", 512, 512),  # (Cody brown suit shoes, coherent).
    174800: ("BC7", 512, 256),  # FIXED: was BC1 512^2 (block noise); BC7
    349544: ("BC1", 1024, 512),  # 512x256 chain sum EXACT (shoe normal).
    349552: ("BC7", 512, 512),  # FIXED: was BC7 512^2 (garbage); BC1
                                # 1024x512 chain sum EXACT (Punk Chicago
                                # flag shoes, coherent).
    699064: ("BC1", 1024, 1024),
    699088: ("BC1", 1024, 1024),
    1398120: ("BC1", 2048, 1024),  # FIXED: was BC7 1024^2 (green noise);
    1398128: ("BC7", 1024, 1024),  # BC1 2048x1024 chain sum EXACT (Booker T
                                   # announcer jacket, coherent).
    2796216: (None, None, None),   # by name: _color BC1 2048^2 / _nrm BC7 2048x1024
    2796240: (None, None, None),
    5592424: (None, None, None),   # by name: _color BC1 4096x2048 / _nrm BC7 2048^2
    5592432: (None, None, None),
    11184848: ("BC7", 4096, 2048),
}

# NAME_OVERRIDES — per-file resolutions for AMBIGUOUS sizes (2026-11-22).
# Several raw sizes collide across BC1/BC3/BC7: BC3 and BC7 share the
# 16 B/block chain sums exactly, and a BC1 chain + trailer lands on the
# same size (87408 = BC1 512x256 chain 87400 + 8 = BC7/BC3 256x256 chain;
# 11184848 = BC1 4096x4096 chain 11184808 + 40 = BC7/BC3 4096x2048 chain).
# The table default (BC7) is right for the _nrm files but WRONG for these
# _color files — proven by decode: Pillow decodes real BC7 fine, but
# mislabeled BC1/BC3 blocks decode as BLACK (all 13 Punk GLBs got a black
# body; Cody/Punk/Nia got black eyes). Eye-checked proofs in
# validation/bc1fix-*.png + bc3fix-*.png; the fix script is rewrap_bc.py.
# Keyed by (raw size, filename stem suffix): checked before SIZE_TABLE.
NAME_OVERRIDES = {
    (87408, "eye_color"): ("BC3", 256, 256),
    (174800, "socks_color"): ("BC3", 512, 256),
    (1398128, "npc_color"): ("BC3", 1024, 1024),
    (1398128, "jacket_color"): ("BC3", 1024, 1024),
    (1398128, "shoes_color"): ("BC3", 1024, 1024),
    (1398128, "u_acce_color"): ("BC3", 1024, 1024),
    (11184848, "body_color"): ("BC1", 4096, 4096),
}

# Never wrapped: not color maps (masks, hair flow/rai, flush, emissive).
SKIP_SUFFIXES = ("_mask", "_flow", "_rai", "_flush", "_emissive")


def is_skip(name):
    stem = os.path.splitext(os.path.basename(name))[0]
    return stem.endswith(SKIP_SUFFIXES) or "emissive" in stem


def infer(path):
    """Return (format, w, h) or None if skipped, or raise on unknown size."""
    name = os.path.basename(path)
    if is_skip(name):
        return None
    size = os.path.getsize(path)
    stem = os.path.splitext(name)[0]
    if (size, stem) in NAME_OVERRIDES:
        return NAME_OVERRIDES[(size, stem)]
    if size not in SIZE_TABLE:
        raise ValueError(f"unknown size {size}: {path}")
    fmt, w, h = SIZE_TABLE[size]
    if fmt is not None:
        return (fmt, w, h)
    if size in (2796216, 2796240):
        if stem.endswith("_color"):
            return ("BC1", 2048, 2048)
        if stem.endswith("_nrm"):
            return ("BC7", 2048, 1024)
    if size in (5592424, 5592432):
        if stem.endswith("_color"):
            return ("BC1", 4096, 2048)
        if stem.endswith("_nrm"):
            return ("BC7", 2048, 2048)
    raise ValueError(f"ambiguous size {size} with unhandled name: {path}")


def all_dds():
    out = []
    for dirpath, _, files in os.walk(TEX_ROOT):
        for f in files:
            if f.lower().endswith(".dds"):
                out.append(os.path.join(dirpath, f))
    return sorted(out)


def is_wrapped(path):
    with open(path, "rb") as fh:
        return fh.read(4) == b"DDS "


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--survey", action="store_true")
    ap.add_argument("--validate", action="store_true")
    ap.add_argument("--wrap", action="store_true")
    ap.add_argument("--only-size", type=int, default=None)
    args = ap.parse_args()

    files = all_dds()
    print(f"{len(files)} .dds files under {TEX_ROOT}")

    if args.survey:
        sizes = Counter(os.path.getsize(p) for p in files)
        print(f"distinct sizes: {len(sizes)}")
        for s in sorted(sizes):
            tag = ""
            if s in SIZE_TABLE:
                fmt, w, h = SIZE_TABLE[s]
                tag = f"-> {fmt or 'BY-NAME'} {w}x{h}" if fmt else "-> BY-NAME"
            else:
                tag = "-> UNKNOWN"
            print(f"  {s} x {sizes[s]} {tag}")
        skipped = [p for p in files if is_skip(p)]
        print(f"skipped (mask/flow/rai/flush/emissive): {len(skipped)}")
        return

    if args.validate:
        # One sample per (size, format, dims) class -> validation/<label>.dds
        # + decode to PNG via dds_load for eye-checking.
        from dds_load import load_dds_image
        vdir = os.path.join(ROOT, "validation")
        os.makedirs(vdir, exist_ok=True)
        seen = {}
        for p in files:
            if args.only_size and os.path.getsize(p) != args.only_size:
                continue
            if is_wrapped(p):
                continue
            try:
                inf = infer(p)
            except ValueError as e:
                print("VALIDATE-SKIP:", e)
                continue
            if inf is None:
                continue
            key = (os.path.getsize(p),) + inf
            if key in seen:
                continue
            seen[key] = p
        print(f"{len(seen)} classes to validate")
        for (size, fmt, w, h), p in sorted(seen.items()):
            label = f"{size}_{fmt}_{w}x{h}_{os.path.basename(p)}"
            out = os.path.join(vdir, label)
            write_dds(p, out, fmt, w, h)
            try:
                im = load_dds_image(out)
                png = out + ".png"
                im.save(png)
                print(f"  {label}: decoded {im.size} {im.mode} -> {png}")
            except Exception as e:
                print(f"  {label}: DECODE FAILED: {e}")
        print("eye-check the validation/*.png files before --wrap")
        return

    if args.wrap:
        n = skip = already = 0
        for p in files:
            if args.only_size and os.path.getsize(p) != args.only_size:
                continue
            if is_wrapped(p):
                already += 1
                continue
            inf = infer(p)
            if inf is None:
                skip += 1
                continue
            fmt, w, h = inf
            tmp = p + ".wrapped"
            write_dds(p, tmp, fmt, w, h)
            os.replace(tmp, p)
            n += 1
        print(f"wrapped {n}, skipped {skip}, already-wrapped {already}")
        return

    ap.print_help()


if __name__ == "__main__":
    main()
