#!/usr/bin/env python3
"""Chunk one binary file into base64 text pieces for push-files transport.

Usage: chunk.py <src_abs> <stage_dir> <repo_rel_dir> [chunk_raw_bytes]
- Splits raw bytes into chunk_raw_bytes pieces (default 1_800_000 -> ~2.4 MB b64 each).
- Writes into <stage_dir>/<repo_rel_dir>/:
    <name>.b64.00, .01, ...   (base64 text, 76-col wrapped)
    <name>.manifest.json       (original name, size, sha256, piece list)
    decode-<name>.sh           (rebuild + SHA-256 verify)
- Prints JSON summary to stdout.
"""
import base64
import hashlib
import json
import os
import sys

DEFAULT_CHUNK = 1_800_000


def chunk_file(src, stage_dir, repo_rel_dir, chunk_raw=DEFAULT_CHUNK):
    name = os.path.basename(src)
    outdir = os.path.join(stage_dir, repo_rel_dir)
    os.makedirs(outdir, exist_ok=True)
    size = os.path.getsize(src)
    h = hashlib.sha256()
    pieces = []
    with open(src, "rb") as f:
        idx = 0
        while True:
            data = f.read(chunk_raw)
            if not data:
                break
            h.update(data)
            b64 = base64.b64encode(data).decode()
            wrapped = "\n".join(b64[i:i + 76] for i in range(0, len(b64), 76)) + "\n"
            pname = f"{name}.b64.{idx:02d}"
            with open(os.path.join(outdir, pname), "w") as out:
                out.write(wrapped)
            pieces.append(pname)
            idx += 1
    sha = h.hexdigest()
    manifest = {
        "original": name,
        "size": size,
        "sha256": sha,
        "piece_raw_bytes": chunk_raw,
        "pieces": pieces,
        "reassemble": f"cat {name}.b64.* | base64 -d > {name}",
    }
    with open(os.path.join(outdir, f"{name}.manifest.json"), "w") as f:
        json.dump(manifest, f, indent=1)
    # No per-file decode script: each chunked dir gets one shared
    # decode-all.py (see decode-all.py in this workdir).
    total_b64 = sum(os.path.getsize(os.path.join(outdir, p)) for p in pieces)
    return {"name": name, "size": size, "sha256": sha, "pieces": pieces,
            "total_b64_bytes": total_b64,
            "rel_dir": repo_rel_dir}


if __name__ == "__main__":
    src, stage_dir, repo_rel_dir = sys.argv[1], sys.argv[2], sys.argv[3]
    chunk_raw = int(sys.argv[4]) if len(sys.argv) > 4 else DEFAULT_CHUNK
    print(json.dumps(chunk_file(src, stage_dir, repo_rel_dir, chunk_raw), indent=1))
