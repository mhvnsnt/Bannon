#!/usr/bin/env python3
"""Convert the DDS textures referenced by texmap3.json to PNG.

Routing (proven on the VM 2026-11-20):
  DXT1 / DXT5 / DX10-BC1 -> Pillow (DdsImagePlugin)
  ATI2/BC5 (normal maps) / DX10-BC7 (AO maps) -> texconv.exe under Wine
    (ImageMagick 6 fails on both; Pillow cannot decode BC5/BC7)
  Anything Pillow chokes on falls back to texconv.
Normal maps get Z reconstructed (BC5 stores X,Y only):
  B = sqrt(max(0, 1 - X^2 - Y^2)) in linear 0..1, via numpy.

DDS lookup is case-insensitive across BOTH the lib-extracted dir and
the unpack tree (standalone DDS files like LED_frame.dds live there).

Usage (on the VM):
  convert_tex.py texmap3.json /tmp/tex-test/dds /tmp/tex-test/unpack \
      --out /tmp/tex-test/png --texconv /tmp/texconv.exe
"""
import argparse
import json
import os
import struct
import subprocess
import sys

from PIL import Image


def dds_info(path):
    with open(path, "rb") as f:
        hdr = f.read(148)
    if hdr[:4] != b"DDS ":
        return ("NOT-DDS", None)
    fourcc = hdr[84:88].decode("latin1")
    dx10 = struct.unpack_from("<I", hdr, 128)[0] if fourcc == "DX10" else None
    return (fourcc, dx10)


def find_dds(stem, roots):
    want = stem.lower() + ".dds"
    for root in roots:
        for dirpath, _, fns in os.walk(root):
            for fn in fns:
                if fn.lower() == want:
                    return os.path.join(dirpath, fn)
    return None


def pil_convert(src, dst):
    im = Image.open(src)
    im.load()
    if im.mode not in ("RGB", "RGBA"):
        im = im.convert("RGBA")
    im.save(dst, "PNG")
    return True


def texconv_batch(files, out_dir, texconv):
    """files: [(src_unix_path, stem)]. Returns {stem: ok}."""
    if not files:
        return {}
    results = {}
    # winepath all inputs + out dir in one call each
    def wpath(p):
        return subprocess.run(["winepath", "-w", p], capture_output=True,
                              text=True, check=True).stdout.strip()
    wout = wpath(out_dir)
    wfiles = []
    for src, stem in files:
        wfiles.append((wpath(src), stem))
    # texconv in chunks of 40 (arg-length safety)
    for i in range(0, len(wfiles), 40):
        chunk = wfiles[i:i + 40]
        cmd = ["wine", texconv, "-f", "R8G8B8A8_UNORM", "-ft", "png",
               "-o", wout, "-y"] + [w for w, _ in chunk]
        proc = subprocess.run(cmd, capture_output=True, text=True,
                              timeout=1200)
        for _, stem in chunk:
            results[stem] = os.path.exists(
                os.path.join(out_dir, stem + ".png"))
        if proc.returncode != 0:
            print("texconv chunk failed rc=", proc.returncode,
                  proc.stdout[-500:], proc.stderr[-500:], file=sys.stderr)
    return results


def reconstruct_normal_z(png_path):
    """BC5->RGBA PNGs carry X,Y in R,G and 0 in B; rebuild Z."""
    try:
        import numpy as np
    except ImportError:
        return False
    im = Image.open(png_path).convert("RGBA")
    a = np.asarray(im).astype(np.float32) / 255.0
    x = a[:, :, 0] * 2.0 - 1.0
    y = a[:, :, 1] * 2.0 - 1.0
    z = np.sqrt(np.clip(1.0 - x * x - y * y, 0.0, 1.0))
    a[:, :, 2] = (z + 1.0) / 2.0
    a[:, :, 3] = 1.0
    Image.fromarray((a * 255.0).astype("uint8"), "RGBA").save(png_path)
    return True


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("texmap")
    ap.add_argument("roots", nargs="+")
    ap.add_argument("--out", required=True)
    ap.add_argument("--texconv", default="/tmp/texconv.exe")
    args = ap.parse_args()
    os.makedirs(args.out, exist_ok=True)
    tm = json.load(open(args.texmap))
    refs = set()
    for pac, meshes in tm["map"].items():
        for mesh, e in meshes.items():
            for k in ("map", "emissiveMap", "normalMap", "roughnessMap",
                      "glossMap", "patternMap"):
                if k in e:
                    refs.add(e[k][:-4])  # stem, keep map's case
    print(f"{len(refs)} distinct DDS referenced", flush=True)
    pil_ok, tc_ok, fail, missing = [], [], [], []
    tc_queue = []
    for stem in sorted(refs):
        src = find_dds(stem, args.roots)
        dst = os.path.join(args.out, stem + ".png")
        if os.path.exists(dst):
            pil_ok.append(stem)
            continue
        if not src:
            missing.append(stem)
            continue
        fourcc, dx10 = dds_info(src)
        needs_tc = fourcc in ("ATI2",) or (fourcc == "DX10" and dx10 == 98)
        if needs_tc:
            tc_queue.append((src, stem))
            continue
        try:
            pil_convert(src, dst)
            pil_ok.append(stem)
        except Exception as e:  # noqa: BLE001
            print(f"PIL fail {stem} ({fourcc}/{dx10}): {e}", flush=True)
            tc_queue.append((src, stem))
    print(f"PIL done: {len(pil_ok)} ok, texconv queue: {len(tc_queue)}, "
          f"missing: {len(missing)}", flush=True)
    if tc_queue:
        res = texconv_batch(tc_queue, args.out, args.texconv)
        for src, stem in tc_queue:
            (tc_ok if res.get(stem) else fail).append(stem)
        # normal maps: rebuild Z channel
        import numpy  # noqa: F401  (fail fast if absent)
        for stem in tc_ok:
            if stem.lower().endswith("_n"):
                reconstruct_normal_z(os.path.join(args.out, stem + ".png"))
    print(f"texconv: {len(tc_ok)} ok, {len(fail)} failed", flush=True)
    for s in missing:
        print("  MISSING-DDS", s)
    for s in fail:
        print("  CONVERT-FAIL", s)
    total = sum(os.path.getsize(os.path.join(args.out, f))
                for f in os.listdir(args.out))
    print(f"PNG total: {total / 1e6:.1f} MB in "
          f"{len(os.listdir(args.out))} files", flush=True)


if __name__ == "__main__":
    main()
