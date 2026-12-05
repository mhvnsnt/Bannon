#!/usr/bin/env python3
"""Fetch the full Bannon main tree via GitHub API, one subtree at a time.

The recursive tree API truncates on this repo, so we walk per-directory:
top-level tree, then recursive=1 per top-level tree; any truncated subtree
is recursed into directory by directory. Writes repo_tree.tsv:
sha<TAB>size<TAB>path
"""
import json
import subprocess
import sys
import time

GH = ["/home/hatch/workspace/bannon-merge-coordinator/gh.sh", "api"]
OUT = "/home/hatch/workspace/bannon-disk-clear/wu_tree.tsv"
PROGRESS = "/home/hatch/workspace/bannon-disk-clear/wu_tree_progress.txt"

calls = [0]


def api(path):
    calls[0] += 1
    r = subprocess.run(GH + [path], capture_output=True, text=True, timeout=120)
    if r.returncode != 0:
        raise RuntimeError(f"gh api {path} failed: {r.stderr[:500]}")
    return json.loads(r.stdout)


def fetch_tree(sha, recursive=False):
    p = f"repos/mhvnsnt/Bannon/git/trees/{sha}"
    if recursive:
        p += "?recursive=1"
    return api(p)


def walk_dir(sha, prefix, out, depth=0):
    """Fetch one directory (non-recursive) and descend; blobs written to out."""
    t = fetch_tree(sha)
    for e in t["tree"]:
        path = f"{prefix}{e['path']}" if prefix else e["path"]
        if e["type"] == "blob":
            out.write(f"{e['sha']}\t{e.get('size', -1)}\t{path}\n")
        elif e["type"] == "tree":
            walk_dir(e["sha"], path + "/", out, depth + 1)


def main():
    blobs = 0
    # resume: parse already-done top-level dirs from the log
    done = set()
    try:
        with open("/home/hatch/workspace/bannon-disk-clear/wu_tree.log") as lf:
            for line in lf:
                if line.startswith("done "):
                    done.add(line.split()[1])
    except FileNotFoundError:
        pass
    try:
        with open(OUT) as f:
            blobs = sum(1 for _ in f)
    except FileNotFoundError:
        pass
    print(f"resuming: {len(done)} top-level dirs done, {blobs} blobs already saved", flush=True)
    with open(OUT, "a") as out:
        top = fetch_tree("292c109532f8d49124ee3aedbeab30da40fb5464")
        print(f"top-level entries: {len(top['tree'])}", flush=True)
        for e in top["tree"]:
            if e["type"] == "blob":
                if "TOPLEVEL_BLOBS" in done:
                    continue
                out.write(f"{e['sha']}\t{e.get('size', -1)}\t{e['path']}\n")
                blobs += 1
                continue
            if e["type"] != "tree":
                continue
            if e["path"] in done:
                continue
            # try recursive first for this subtree
            try:
                t = fetch_tree(e["sha"], recursive=True)
            except Exception as ex:
                print(f"ERR recursive {e['path']}: {ex}", flush=True)
                walk_dir(e["sha"], e["path"] + "/", out)
                continue
            if t.get("truncated"):
                print(f"truncated: {e['path']} — recursing dir by dir", flush=True)
                walk_dir(e["sha"], e["path"] + "/", out)
            else:
                for b in t["tree"]:
                    if b["type"] == "blob":
                        out.write(f"{b['sha']}\t{b.get('size', -1)}\t{e['path']}/{b['path']}\n")
                        blobs += 1
            with open(PROGRESS, "w") as pf:
                pf.write(f"calls={calls[0]} blobs={blobs} last={e['path']}\n")
            print(f"done {e['path']} calls={calls[0]} blobs={blobs}", flush=True)
    print("done TOPLEVEL_BLOBS", flush=True)
    print(f"TOTAL calls={calls[0]} blobs={blobs}", flush=True)


if __name__ == "__main__":
    main()
