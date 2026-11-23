#!/usr/bin/env python3
"""fetch_reconcile_inputs.py — download the blobs the reconcile needs via the Git Data API.
Outputs into reconcile/inputs/: base_dist.html, cur_dist.html, cur_src.html,
modules/manifest.json + module files. Verifies every blob SHA vs the tree.
"""
import json, base64, hashlib, os, urllib.request

W = os.path.expanduser("~/workspace/bannon-arenas-shows/arenas/reconcile/inputs")
os.makedirs(W + "/modules", exist_ok=True)
API = "https://api.github.com/repos/mhvnsnt/Bannon"

def get_token():
    env = {}
    with open(os.path.expanduser("~/workspace/mpersona-scaffold/.env")) as f:
        for line in f:
            line = line.strip()
            if not line or line.startswith("#") or "=" not in line:
                continue
            k, v = line.split("=", 1)
            env[k.strip()] = v.strip().strip('"').strip("'")
    return env.get("GITHUB_PERSONAL_ACCESS_TOKEN") or env.get("GH_PERSONAL_ACCESS_TOKEN")

TOKEN = get_token()

def api(path):
    req = urllib.request.Request(API + path, headers={
        "Authorization": f"Bearer {TOKEN}", "Accept": "application/vnd.github+json",
        "X-GitHub-Api-Version": "2022-11-28"})
    with urllib.request.urlopen(req, timeout=300) as r:
        return json.loads(r.read() or b"{}")

def get_blob(sha, dest):
    d = api(f"/git/blobs/{sha}")
    raw = base64.b64decode(d["content"])
    h = hashlib.sha1(b"blob " + str(len(raw)).encode() + b"\x00" + raw).hexdigest()
    assert h == sha, f"SHA mismatch for {dest}: got {h}, want {sha}"
    open(dest, "wb").write(raw)
    print(f"ok {dest} {len(raw)} bytes sha {sha[:12]}")
    return raw

def tree_entry(tree_sha, name):
    d = api(f"/git/trees/{tree_sha}")
    for e in d["tree"]:
        if e["path"] == name:
            return e
    raise SystemExit(f"{name} not in tree {tree_sha[:8]}")

BASE = "58ed2fd1ad70dd44db09cbe7d67411f5e677fbfe"
E3 = "e3cec6106dcc4751d8645333ca706ae638fe06de"

# base dist + cur dist + cur src (SHAs from the root trees)
t58 = api(f"/git/trees/{BASE}")["tree"]
t_e3 = api(f"/git/trees/{E3}")["tree"]
by_path = lambda t, p: next(e["sha"] for e in t if e["path"] == p)
get_blob(by_path(t58, "BANNON_v150.html"), f"{W}/base_dist.html")
get_blob(by_path(t_e3, "BANNON_v150.html"), f"{W}/cur_dist.html")
get_blob(by_path(t_e3, "BANNON_v150.src.html"), f"{W}/cur_src.html")

# modules at e3cec610: src tree -> modules tree -> manifest + files
src_tree = by_path(t_e3, "src")
mod_tree = tree_entry(src_tree, "modules")["sha"]
mt = api(f"/git/trees/{mod_tree}")["tree"]
manifest_raw = None
for e in mt:
    if e["path"] == "manifest.json":
        manifest_raw = get_blob(e["sha"], f"{W}/modules/manifest.json")
    else:
        get_blob(e["sha"], f"{W}/modules/{e['path']}")
man = json.loads(manifest_raw)
print("manifest modules:", [m["file"] for m in man.get("modules", [])])
print("ALL INPUTS FETCHED")
