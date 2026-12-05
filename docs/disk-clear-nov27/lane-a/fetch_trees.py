#!/usr/bin/env python3
"""Fetch current origin tree maps for Bannon + WWE-2k-repo via GitHub API.
Writes <repo>-tree.tsv: sha\t size\t path  (blobs only) and prints counts.
Token is read from ~/workspace/mpersona-scaffold/.env, never printed."""
import json, os, sys, urllib.request

HOME = os.path.expanduser("~")
OUT = os.path.join(HOME, "workspace/bannon-disk-clear/lane-a")

def get_token():
    tok = None
    with open(os.path.join(HOME, "workspace/mpersona-scaffold/.env")) as f:
        for line in f:
            line = line.strip()
            if line.startswith("GITHUB_PERSONAL_ACCESS_TOKEN="):
                tok = line.split("=", 1)[1].strip().strip('"').strip("'")
    if not tok:
        raise SystemExit("no GH_TOKEN in .env")
    return tok

TOK = get_token()

def api(path):
    req = urllib.request.Request(
        "https://api.github.com" + path,
        headers={"Authorization": "token " + TOK,
                 "Accept": "application/vnd.github+json",
                 "User-Agent": "lane-a-disk-clear"})
    with urllib.request.urlopen(req, timeout=120) as r:
        return json.load(r)

def api_retry(path, tries=3):
    import time
    for i in range(tries):
        try:
            return api(path)
        except Exception as e:
            if i == tries - 1:
                raise
            time.sleep(2 * (i + 1))

def fetch_subtree(sha, prefix, out, depth=0):
    try:
        data = api_retry(f"/repos/mhvnsnt/{REPO}/git/trees/{sha}?recursive=1")
    except Exception:
        data = None
    if data and not data.get("truncated"):
        for e in data.get("tree", []):
            e2 = dict(e)
            e2["path"] = prefix + e["path"] if prefix else e["path"]
            out.append(e2)
        return
    # recursive failed or truncated: walk one level, recurse per child
    data2 = api_retry(f"/repos/mhvnsnt/{REPO}/git/trees/{sha}")
    for e in data2.get("tree", []):
        p = (prefix + e["path"]) if prefix else e["path"]
        if e["type"] == "tree":
            fetch_subtree(e["sha"], p + "/", out, depth + 1)
        else:
            e2 = dict(e); e2["path"] = p; out.append(e2)

def fetch_tree(repo, ref):
    global REPO
    REPO = repo
    root = api_retry(f"/repos/mhvnsnt/{repo}/git/trees/{ref}")
    out = []
    for e in root.get("tree", []):
        if e["type"] == "tree":
            print(f"  {repo}/{e['path']} ...", flush=True)
            fetch_subtree(e["sha"], e["path"] + "/", out)
        else:
            out.append(e)
    return out

heads = {}
for repo in ["Bannon", "WWE-2k-repo"]:
    heads[repo] = api(f"/repos/mhvnsnt/{repo}/git/ref/heads/main")["object"]["sha"]
    print(repo, "main head:", heads[repo], flush=True)
for repo, ref in [("Bannon", heads["Bannon"]), ("WWE-2k-repo", heads["WWE-2k-repo"])]:
    entries = fetch_tree(repo, ref)
    blobs = [e for e in entries if e["type"] == "blob"]
    total = sum(e.get("size", 0) for e in blobs)
    with open(os.path.join(OUT, f"{repo}-tree.tsv"), "w") as f:
        for e in blobs:
            f.write(f"{e['sha']}\t{e.get('size', 0)}\t{e['path']}\n")
    print(f"{repo}: {len(blobs)} blobs, {total} bytes ({total/1e9:.2f} GB)")
