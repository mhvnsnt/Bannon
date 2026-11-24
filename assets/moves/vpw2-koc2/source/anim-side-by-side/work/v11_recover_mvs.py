#!/usr/bin/env python3
"""Recover the KoC2 MVS motion files + MoveBase from the local JP ISO 7z.

The lane-koc2 extract dir was deleted in the 2026-11-21 repo landing; the
JP 7z (~1.7 GB) is still local. This script:
  1. extracts the ISO from the 7z (py7zr) to /tmp (deleted at the end),
  2. pulls KC2FIRE.MVS + KC2FIRE.000 out of the ISO (pycdlib),
  3. slices every MVS entry via kc2_extract.parse_index into work/v11_mvs/
     (raw blobs, exactly as the old lane-koc2 extract had them),
  4. slices + LZSS-decompresses KC2FIRE.000 entries 2006 (MoveBase) and
     2007 (MotionBase) into work/v11_mvs/kc2fire000/,
  5. verifies SHA256 of a sample against the repo-landing manifests,
  6. deletes the ISO + containers.

Usage: python3 v11_recover_mvs.py
"""
import hashlib
import os
import shutil
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, "/home/hatch/workspace/koc2-english/tools")
from kc2_extract import parse_index  # noqa: E402
from koc2_lzss import decompress as lzss_decompress  # noqa: E402

SEVENZ = ("/home/hatch/workspace/grok-declined-items/lane-koc2/iso/"
          "King of Colosseum II (Japan).7z")
TMP = os.path.join(HERE, "v11_scratch")  # /tmp too small for the 4.3G ISO
OUT = os.path.join(HERE, "v11_mvs")
MANIFEST = ("/home/hatch/workspace/koc2-disk-decision/vm-indexes/root/"
            "MANIFEST-kc2firemvs.txt")


def main():
    import py7zr
    import pycdlib

    os.makedirs(TMP, exist_ok=True)
    os.makedirs(OUT, exist_ok=True)
    iso = os.path.join(TMP, "King of Colosseum II (Japan).iso")
    if os.path.exists(iso) and os.path.getsize(iso) > 4_000_000_000:
        print("ISO already extracted, skipping 7z step", flush=True)
    else:
        print("extracting ISO from 7z ...", flush=True)
        with py7zr.SevenZipFile(SEVENZ, "r") as z:
            names = z.getnames()
            print("7z contents:", names, flush=True)
            z.extractall(path=TMP)
        iso = None
        for n in names:
            p = os.path.join(TMP, n)
            if p.lower().endswith(".iso"):
                iso = p
        if iso is None:
            # maybe nested dir
            for root, _, files in os.walk(TMP):
                for f in files:
                    if f.lower().endswith(".iso"):
                        iso = os.path.join(root, f)
    print("ISO:", iso, os.path.getsize(iso), flush=True)

    print("opening ISO ...", flush=True)
    cd = pycdlib.PyCdlib()
    cd.open(iso)
    # list root
    root_names = []
    for child in cd.list_children(iso_path="/"):
        name = child.file_identifier().decode("utf-8", "replace")
        root_names.append(name)
    print("ISO root:", root_names, flush=True)

    def extract_iso(iso_path, out_path):
        cd.get_file_from_iso(out_path, iso_path=iso_path)
        print(f"extracted {iso_path}: {os.path.getsize(out_path)} B",
              flush=True)

    data_names = [c.file_identifier().decode("utf-8", "replace")
                  for c in cd.list_children(iso_path="/DATA")]
    print("ISO /DATA:", data_names, flush=True)
    mvs_iso = next(n for n in data_names
                   if n.upper().startswith("KC2FIRE.MVS"))
    f000_iso = next(n for n in data_names
                    if n.upper().startswith("KC2FIRE.000"))
    mvs_path = os.path.join(TMP, "KC2FIRE.MVS")
    f000_path = os.path.join(TMP, "KC2FIRE.000")
    extract_iso("/DATA/" + mvs_iso, mvs_path)
    extract_iso("/DATA/" + f000_iso, f000_path)
    cd.close()

    # slice MVS entries
    print("slicing MVS entries ...", flush=True)
    data = open(mvs_path, "rb").read()
    base, entries = parse_index(data)
    print(f"MVS: {len(entries)} entries, data base 0x{base:x}", flush=True)
    for e in entries:
        blob = data[e["abs_offset"]: e["abs_offset"] + e["decomp_size"]]
        with open(os.path.join(OUT, f"file{e['id']:05d}.bin"), "wb") as f:
            f.write(blob)
    print(f"wrote {len(entries)} MVS files to {OUT}", flush=True)

    # slice + decompress KC2FIRE.000 entries 2006/2007
    print("slicing KC2FIRE.000 entries 2006/2007 ...", flush=True)
    d0 = open(f000_path, "rb").read()
    base0, entries0 = parse_index(d0)
    print(f"000: {len(entries0)} entries, data base 0x{base0:x}", flush=True)
    out000 = os.path.join(OUT, "kc2fire000")
    os.makedirs(out000, exist_ok=True)
    for fid in (2006, 2007, 2008, 2010, 2011):
        e = entries0[fid]
        blob = d0[e["abs_offset"]: e["abs_offset"] + e["stored_size"]]
        if e["compressed"]:
            blob = lzss_decompress(blob, e["decomp_size"])
        else:
            blob = blob[:e["decomp_size"]]
        with open(os.path.join(out000, f"file{fid:05d}.bin"), "wb") as f:
            f.write(blob)
        print(f"  file{fid:05d}.bin: {len(blob)} B (compressed="
              f"{e['compressed']})", flush=True)

    # verify SHA256 sample against the landing manifest
    print("verifying SHA256 sample ...", flush=True)
    want = {}
    with open(MANIFEST) as f:
        for line in f:
            h, p = line.split()
            want[p.strip("./")] = h
    bad = 0
    checked = 0
    for fid in [0, 1, 4, 21, 7641, 7642, 7643, 7644, 7645, 7646,
                7707, 7708, 7709, 7710, 7711, 7712, 7101, 7102,
                7125, 7130, 100, 1000, 5000, 10000, 16000]:
        name = f"file{fid:05d}.bin"
        h = hashlib.sha256(open(os.path.join(OUT, name), "rb").read()).hexdigest()
        checked += 1
        if want.get(name) != h:
            bad += 1
            print(f"  MISMATCH {name}: got {h[:16]} want "
                  f"{(want.get(name) or '?')[:16]}", flush=True)
    print(f"SHA256: {checked - bad}/{checked} match", flush=True)

    # cleanup
    print("cleaning up ISO + containers ...", flush=True)
    shutil.rmtree(TMP, ignore_errors=True)
    print("DONE", flush=True)


if __name__ == "__main__":
    main()
