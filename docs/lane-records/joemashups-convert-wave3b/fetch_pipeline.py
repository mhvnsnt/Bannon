#!/usr/bin/env python3
"""Wave-3b: fetch the canonical pipeline from PR branches via the GitHub API.

- PR #215 branch (muse/wave2-models): tools/mcd2glb/*, tools/models/gen_model_wiring.py,
  tools/models/merge_wave2_models.py
- PR #216 branch (muse/jboy-gangrel): tools/yobj2glb/*
- muse/web-upgrade: src/data/model_sources.json (read-only check)

Reads the PAT from ~/workspace/mpersona-scaffold/.env. Never prints the token.
"""
import base64
import json
import os
import re
import urllib.request

WORK = os.path.expanduser("~/workspace/joemashups-convert-wave3b")
API = "https://api.github.com/repos/mhvnsnt/Bannon"


def load_token():
    with open(os.path.expanduser("~/workspace/mpersona-scaffold/.env")) as f:
        for line in f:
            m = re.match(r"GITHUB_PERSONAL_ACCESS_TOKEN=(.+)", line.strip())
            if m:
                return m.group(1).strip().strip('"').strip("'")
    raise SystemExit("PAT not found")


TOKEN = load_token()


def api_get(path):
    req = urllib.request.Request(
        API + path,
        headers={"Authorization": f"Bearer {TOKEN}",
                 "Accept": "application/vnd.github+json",
                 "User-Agent": "muse-wave3b-lane"})
    with urllib.request.urlopen(req, timeout=120) as resp:
        return json.load(resp)


def fetch_file(repo_path, ref, dest):
    data = api_get(f"/contents/{repo_path}?ref={ref}")
    if isinstance(data, list):
        raise SystemExit(f"{repo_path} is a directory on {ref}")
    content = base64.b64decode(data["content"])
    os.makedirs(os.path.dirname(dest), exist_ok=True)
    with open(dest, "wb") as f:
        f.write(content)
    print(f"OK {repo_path}@{ref} -> {dest} ({len(content)} B, sha {data['sha'][:12]})")
    return data["sha"]


def list_dir(repo_path, ref):
    data = api_get(f"/contents/{repo_path}?ref={ref}")
    return [(d["name"], d["type"], d["path"]) for d in data]


def main():
    # 1. List the tool dirs on both branches
    for ref, d in [("muse/wave2-models", "tools/mcd2glb"),
                   ("muse/wave2-models", "tools/models"),
                   ("muse/jboy-gangrel", "tools/yobj2glb")]:
        print(f"--- {d} @ {ref} ---")
        for name, typ, path in list_dir(d, ref):
            print(f"  {typ} {name}")
    # 2. Fetch the mcd2glb pipeline from PR #215
    for name in ["mcd.py", "mcd2glb.py", "verify_gate.py", "dds_load.py",
                 "texture_glbs.py"]:
        try:
            fetch_file(f"tools/mcd2glb/{name}", "muse/wave2-models",
                       os.path.join(WORK, "tools", "mcd2glb", name))
        except Exception as e:
            print(f"SKIP tools/mcd2glb/{name}: {e}")
    # 3. Fetch the generator + merge template from PR #215
    for name in ["gen_model_wiring.py", "merge_wave2_models.py"]:
        try:
            fetch_file(f"tools/models/{name}", "muse/wave2-models",
                       os.path.join(WORK, "tools", "models", name))
        except Exception as e:
            print(f"SKIP tools/models/{name}: {e}")
    # 4. Fetch the yobj pipeline from PR #216
    for name, typ, path in list_dir("tools/yobj2glb", "muse/jboy-gangrel"):
        if typ != "file":
            continue
        try:
            fetch_file(path, "muse/jboy-gangrel",
                       os.path.join(WORK, "tools", "yobj2glb", name))
        except Exception as e:
            print(f"SKIP {path}: {e}")
    # 5. model_sources.json from web-upgrade (read-only)
    fetch_file("src/data/model_sources.json", "muse/web-upgrade",
               os.path.join(WORK, "verify", "model_sources_webupgrade.json"))
    print("DONE")


if __name__ == "__main__":
    main()
