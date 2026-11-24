#!/usr/bin/env python3
"""Stage files into a sweep stage dir laid out as repo paths; write NUL manifest."""
import os, sys, shutil, json

STAGE_ROOT = os.path.expanduser("~/workspace/.sweep-staging")

def stage(name, mapping):
    """mapping: list of (src_abs, repo_rel_path). Returns (stage_dir, manifest_path, total_bytes)."""
    sd = os.path.join(STAGE_ROOT, name + "-stage")
    os.makedirs(sd, exist_ok=True)
    total = 0; paths = []
    for src, rel in mapping:
        dst = os.path.join(sd, rel)
        os.makedirs(os.path.dirname(dst), exist_ok=True)
        shutil.copyfile(src, dst)
        total += os.path.getsize(dst)
        paths.append(rel)
    mf = os.path.join(STAGE_ROOT, name + ".paths")
    with open(mf, "wb") as f:
        for p in paths:
            f.write(p.encode("utf-8") + b"\x00")
    return sd, mf, total, paths

def record(stage_dir, commit_sha, paths):
    rec_path = stage_dir.rstrip("/") + ".muse-github-snapshot-sync.json"
    entries = []
    if os.path.exists(rec_path):
        entries = json.load(open(rec_path))
    entries.append({"owner":"mhvnsnt","repo":"Bannon","branch":"muse/wrestling-arcade",
                    "source_dir": os.path.abspath(stage_dir), "commit_sha": commit_sha,
                    "paths": paths})
    tmp = rec_path + ".tmp-" + os.urandom(4).hex()
    with open(tmp, "w") as f: json.dump(entries, f, indent=2)
    os.replace(tmp, rec_path)
    return rec_path
