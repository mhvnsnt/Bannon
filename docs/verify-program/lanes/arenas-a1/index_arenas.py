#!/usr/bin/env python3
"""A1 lane: index every 2K19 arena PAC.

For each PAC: unpack to a scratch dir, summarize contents (file counts
by extension, YOBJ count/sizes, DDS names incl. names inside
TextureLibrary .bin blobs, internal dir names, unpacker errors),
record one JSON entry, delete the scratch dir.

Usage: index_arenas.py <pac-dir-or-file>... --out <index.json>
         [--work <scratch-dir>]
"""
import argparse
import json
import os
import re
import shutil
import struct
import subprocess
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)


def parse_name_table(data):
    """Try the 32-byte-entry name table (arenaInfo .jsn / TextureLibrary
    .DDS): u32 count, 12 bytes header, then count x (16-byte name,
    4-byte tag, u32 size, u32 offset). Returns [(name, tag, size)] or
    None when the layout does not validate."""
    if len(data) < 16:
        return None
    (count,) = struct.unpack_from("<I", data, 0)
    if count <= 0 or count > 2000:
        return None
    if 16 + count * 32 > len(data):
        return None
    out = []
    for i in range(count):
        off = 16 + i * 32
        name = data[off:off + 16].rstrip(b"\x00")
        tag = data[off + 16:off + 20].rstrip(b"\x00")
        size, doff = struct.unpack_from("<II", data, off + 20)
        if not name or not all(32 <= c < 127 for c in name):
            return None
        if doff + size > len(data) or size == 0:
            return None
        out.append((name.decode(), tag.decode("latin1"), size))
    return out


def summarize_tree(root):
    """Walk an unpacked PAC dir. Returns a summary dict."""
    counts = {}
    bytes_by_ext = {}
    yobj_sizes = []
    dds_names = []
    lib_names = []  # texture names found inside TextureLibrary .bins
    lib_blobs = 0
    internal_dirs = set()
    total_files = 0
    total_bytes = 0
    biggest_bin = []
    for dirpath, dirnames, filenames in os.walk(root):
        rel = os.path.relpath(dirpath, root)
        if rel != ".":
            internal_dirs.add(rel.split(os.sep)[0])
        for fn in filenames:
            if fn == "FILES-SHA256.txt":
                continue
            p = os.path.join(dirpath, fn)
            try:
                sz = os.path.getsize(p)
            except OSError:
                continue
            total_files += 1
            total_bytes += sz
            ext = os.path.splitext(fn)[1].lower().lstrip(".") or "noext"
            counts[ext] = counts.get(ext, 0) + 1
            bytes_by_ext[ext] = bytes_by_ext.get(ext, 0) + sz
            if ext == "yobj":
                yobj_sizes.append(sz)
            elif ext == "dds":
                dds_names.append(fn)
            elif ext == "bin":
                biggest_bin.append((sz, os.path.relpath(p, root)))
    # TextureLibrary scan: only .bin files that parse as a name table.
    for dirpath, dirnames, filenames in os.walk(root):
        for fn in filenames:
            if not fn.endswith(".bin"):
                continue
            p = os.path.join(dirpath, fn)
            try:
                if os.path.getsize(p) > 64 * 1024 * 1024:
                    continue
                data = open(p, "rb").read()
            except OSError:
                continue
            tbl = parse_name_table(data)
            if tbl:
                lib_blobs += 1
                for name, tag, size in tbl:
                    lib_names.append(f"{name}.{tag.lower()}")
    biggest_bin.sort(reverse=True)
    return {
        "files": total_files,
        "bytes": total_bytes,
        "counts": counts,
        "bytes_by_ext": bytes_by_ext,
        "yobj_count": len(yobj_sizes),
        "yobj_bytes": sum(yobj_sizes),
        "yobj_max_bytes": max(yobj_sizes) if yobj_sizes else 0,
        "dds_names": sorted(set(dds_names)),
        "lib_blobs": lib_blobs,
        "lib_names": sorted(set(lib_names)),
        "internal_dirs": sorted(internal_dirs),
        "biggest_bin": biggest_bin[:5],
    }


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("pacs", nargs="+")
    ap.add_argument("--out", required=True)
    ap.add_argument("--work", default="/home/ubuntu/a1/unpack/idx")
    ap.add_argument("--unpacker", default="/tmp/pac_unpack.py")
    args = ap.parse_args()

    pac_files = []
    for p in args.pacs:
        if os.path.isdir(p):
            for dirpath, _, fns in os.walk(p):
                for fn in sorted(fns):
                    if fn.endswith(".pac"):
                        pac_files.append(os.path.join(dirpath, fn))
        else:
            pac_files.append(p)
    pac_files.sort()
    print(f"{len(pac_files)} PACs to index", flush=True)

    index = {}
    if os.path.exists(args.out):
        index = json.load(open(args.out))
        print(f"loaded {len(index)} existing entries", flush=True)

    for i, pac in enumerate(pac_files):
        key = os.path.basename(pac)
        if key in index and index[key].get("done"):
            continue
        work = os.path.join(args.work, "one")
        shutil.rmtree(work, ignore_errors=True)
        os.makedirs(work, exist_ok=True)
        proc = subprocess.run(
            ["python3", args.unpacker, pac, "--out", work],
            capture_output=True, text=True, timeout=600)
        out = proc.stdout + proc.stderr
        errors = []
        for line in out.splitlines():
            if "Error" in line or "error" in line or "failed" in line:
                errors.append(line.strip()[:200])
        # unpacker writes to work/<pac-stem>/
        subdirs = [d for d in os.listdir(work)
                   if os.path.isdir(os.path.join(work, d))]
        summary = {"files": 0, "bytes": 0}
        if subdirs:
            summary = summarize_tree(os.path.join(work, subdirs[0]))
        summary["pac_bytes"] = os.path.getsize(pac)
        summary["pac_rel"] = pac
        summary["errors"] = errors[:5]
        summary["done"] = True
        index[key] = summary
        shutil.rmtree(work, ignore_errors=True)
        if (i + 1) % 10 == 0 or i == len(pac_files) - 1:
            json.dump(index, open(args.out, "w"), indent=1)
            print(f"  {i + 1}/{len(pac_files)} {key}: "
                  f"{summary['files']} files, {summary['yobj_count']} yobj, "
                  f"{summary['bytes'] // 1024} KiB unpacked", flush=True)
    json.dump(index, open(args.out, "w"), indent=1)
    print(f"index written: {args.out} ({len(index)} entries)", flush=True)


if __name__ == "__main__":
    main()
