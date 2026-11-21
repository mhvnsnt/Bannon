#!/usr/bin/env python3
"""Extract DDS/texture entries from WWE 2K19 TextureLibrary .bin blobs.

Arena PACs keep their textures in ONE TextureLibrary blob per PAC (the
A1 index found them as `lib_blobs`). pac_unpack.py's texlib detector
caps the entry count at 64, but arena libs hold 90-140 entries, so the
blob comes out as a single .bin. This script parses the same 32-byte
entry table WITHOUT the cap and slices each entry out as its own file.

Layout (little-endian): u32 count @0, 12 bytes header, then count x
32-byte entries @0x10: name (16 bytes, NUL-padded), type (3 chars +
NUL @+0x10), length u32 @+0x14, offset u64 @+0x18.

Usage:
  tex_extract.py <unpacked-pac-dir>... --out <dir>
  tex_extract.py --inventory <dds-dir>   (print FourCC/dims per DDS)
"""
import argparse
import os
import struct
import sys


def parse_texlib(data):
    """Return [(name.ext, offset, length)] or None if not a texlib."""
    if len(data) < 16:
        return None
    count = struct.unpack_from("<I", data, 0)[0]
    if count <= 0 or count > 2000:
        return None
    if 16 + count * 32 > len(data):
        return None
    out = []
    for i in range(count):
        base = 0x10 + i * 32
        name = data[base:base + 16].split(b"\x00")[0].decode("latin1")
        ftype = data[base + 0x10:base + 0x13].decode("latin1").lower()
        ln = struct.unpack_from("<I", data, base + 0x14)[0]
        off = struct.unpack_from("<Q", data, base + 0x18)[0]
        if not name or not all(32 <= ord(c) < 127 for c in name):
            return None
        if ln == 0 or off + ln > len(data):
            return None
        out.append((f"{name}.{ftype}", off, ln))
    return out


def extract_tree(root, out_dir):
    """Walk an unpacked PAC dir; extract every texlib .bin found."""
    found = []
    for dirpath, _, filenames in os.walk(root):
        for fn in filenames:
            if not fn.endswith(".bin"):
                continue
            p = os.path.join(dirpath, fn)
            try:
                data = open(p, "rb").read()
            except OSError:
                continue
            tbl = parse_texlib(data)
            if not tbl:
                continue
            rel = os.path.relpath(dirpath, root).replace(os.sep, "_")
            dest = os.path.join(out_dir, rel)
            os.makedirs(dest, exist_ok=True)
            for name, off, ln in tbl:
                blob = data[off:off + ln]
                with open(os.path.join(dest, name), "wb") as f:
                    f.write(blob)
                found.append((name, ln, blob[:4]))
    return found


def dds_info(path):
    """Read a DDS header: (fourcc, width, height, mipmaps, dx10_format)."""
    with open(path, "rb") as f:
        hdr = f.read(148)
    if hdr[:4] != b"DDS ":
        return ("NOT-DDS", 0, 0, 0, None)
    height, width = struct.unpack_from("<II", hdr, 12)
    mipmaps = struct.unpack_from("<I", hdr, 28)[0]
    fourcc = hdr[84:88].decode("latin1")
    dx10 = None
    if fourcc == "DX10":
        dx10 = struct.unpack_from("<I", hdr, 128)[0]
    return (fourcc, width, height, mipmaps, dx10)


def inventory(dds_dir):
    rows = []
    for dirpath, _, filenames in os.walk(dds_dir):
        for fn in sorted(filenames):
            if not fn.lower().endswith(".dds"):
                continue
            p = os.path.join(dirpath, fn)
            fourcc, w, h, mips, dx10 = dds_info(p)
            rows.append((fn, fourcc, w, h, mips, dx10, os.path.getsize(p)))
    return rows


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("inputs", nargs="*")
    ap.add_argument("--out", default=None)
    ap.add_argument("--inventory", action="store_true")
    args = ap.parse_args()
    if args.inventory:
        for d in args.inputs:
            for fn, fourcc, w, h, mips, dx10, sz in inventory(d):
                print(f"{fn}\t{fourcc}\t{w}x{h}\tmips={mips}\tdx10={dx10}\t{sz}")
        return
    if not args.out:
        raise SystemExit("need --out <dir>")
    os.makedirs(args.out, exist_ok=True)
    total = 0
    for root in args.inputs:
        found = extract_tree(root, args.out)
        ok = sum(1 for _, _, magic in found if magic == b"DDS ")
        print(f"{root}: {len(found)} entries, {ok} with DDS magic", flush=True)
        total += len(found)
    print(f"total extracted: {total}", flush=True)


if __name__ == "__main__":
    main()
