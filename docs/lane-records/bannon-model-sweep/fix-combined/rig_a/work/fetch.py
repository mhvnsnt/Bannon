#!/usr/bin/env python3
"""fetch.py — fetch shipped GLBs from repo main @ REF, SHA-verify.
Usage: fetch.py <csv> <outdir> [slug ...]
Appends manifest.jsonl (slug, shipped, sha, size) in outdir.
"""
import csv, json, os, subprocess, sys

WS = os.path.expanduser("~/workspace")
GH = os.path.join(WS, "bannon-merge-coordinator", "gh.sh")
REPO = "mhvnsnt/Bannon"
REF = "9ecf777b3d55d3487a2dfa240abec94ee52f7c45"


def gh_json(endpoint):
    p = subprocess.run([GH, "api", endpoint], capture_output=True,
                       text=True, timeout=120)
    if p.returncode != 0:
        raise RuntimeError(f"gh api {endpoint}: {p.stderr[:300]}")
    return json.loads(p.stdout)


def fetch_blob(shipped, dst):
    meta = gh_json(f"repos/{REPO}/contents/{shipped}?ref={REF}")
    sha = meta["sha"]
    cmd = [GH, "api", "-H", "Accept: application/vnd.github.raw",
           f"repos/{REPO}/contents/{shipped}?ref={REF}"]
    with open(dst, "wb") as f:
        p = subprocess.run(cmd, stdout=f, stderr=subprocess.PIPE,
                           timeout=300)
    if p.returncode != 0:
        raise RuntimeError(f"fetch {shipped}: {p.stderr[:300]}")
    h = subprocess.run(["git", "hash-object", dst], capture_output=True,
                       text=True).stdout.strip()
    if h != sha:
        raise RuntimeError(f"SHA mismatch {shipped}: {h[:8]} vs {sha[:8]}")
    return sha, meta.get("size")


def main():
    csvfile, outdir = sys.argv[1], sys.argv[2]
    only = set(sys.argv[3:])
    os.makedirs(outdir, exist_ok=True)
    man = os.path.join(outdir, "manifest.jsonl")
    done = set()
    if os.path.exists(man):
        for line in open(man):
            done.add(json.loads(line)["slug"])
    rows = list(csv.DictReader(open(csvfile)))
    for r in rows:
        slug = r["slug"]
        if only and slug not in only:
            continue
        dst = os.path.join(outdir, slug + ".glb")
        if slug in done and os.path.exists(dst):
            print(f"skip {slug} (have it)", flush=True)
            continue
        sha, size = fetch_blob(r["shipped"], dst)
        with open(man, "a") as f:
            f.write(json.dumps({"slug": slug, "shipped": r["shipped"],
                                "sha": sha, "size": size}) + "\n")
        print(f"fetched {slug} sha={sha[:8]} size={size}", flush=True)


if __name__ == "__main__":
    main()
