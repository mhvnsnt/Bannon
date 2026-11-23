"""Fetch base files for the Mangle PR via the Git Data API (no local clone —
the repo's NO-SPARSE-COMMIT LAW prescribes the API route over a partial
checkout). Pulls the web-upgrade versions of the wiring inputs + the wave3a
branch's model_sources.json (to copy the Cactus entries verbatim).

Usage: python3 api_fetch.py
Outputs: api_tree/src/data/model_sources.json, api_tree/BANNON_v150.html,
api_tree/BANNON_v150.src.html, api_tree/tools/models/gen_model_wiring.py,
api_tree/wave3a_model_sources.json, api_tree/base_tree.json
"""
import base64
import json
import os
import re
import urllib.request

WORK = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(WORK, "api_tree")
os.makedirs(os.path.join(OUT, "src", "data"), exist_ok=True)
os.makedirs(os.path.join(OUT, "tools", "models"), exist_ok=True)

BASE_BRANCH = "muse/web-upgrade"
WAVE3A_BRANCH = "muse/wave3a-hunta"
WANT = ["src/data/model_sources.json", "BANNON_v150.html",
        "BANNON_v150.src.html", "tools/models/gen_model_wiring.py"]


def load_token():
    env_path = os.path.expanduser("~/workspace/mpersona-scaffold/.env")
    with open(env_path) as f:
        for line in f:
            m = re.match(r"GITHUB_PERSONAL_ACCESS_TOKEN=(.+)", line.strip())
            if m:
                return m.group(1).strip().strip('"').strip("'")
    raise SystemExit("GITHUB_PERSONAL_ACCESS_TOKEN not found in .env")


TOKEN = load_token()


def api(path):
    req = urllib.request.Request(
        "https://api.github.com" + path,
        headers={"Authorization": "Bearer " + TOKEN,
                 "Accept": "application/vnd.github+json",
                 "User-Agent": "muse-mangle-lane"})
    with urllib.request.urlopen(req, timeout=300) as resp:
        return json.load(resp)


def get_blob(sha):
    data = api(f"/repos/mhvnsnt/Bannon/git/blobs/{sha}")
    assert data["encoding"] == "base64", data.get("encoding")
    return base64.b64decode(data["content"])


def main():
    head = api(f"/repos/mhvnsnt/Bannon/branches/{BASE_BRANCH}")
    base_sha = head["commit"]["sha"]
    tree_sha = head["commit"]["commit"]["tree"]["sha"]
    print(f"base {BASE_BRANCH}: {base_sha[:12]} tree {tree_sha[:12]}")
    tree = api(f"/repos/mhvnsnt/Bannon/git/trees/{tree_sha}?recursive=1")
    if tree.get("truncated"):
        raise SystemExit("tree truncated — cannot build the commit safely")
    by_path = {t["path"]: t for t in tree["tree"]}
    with open(os.path.join(OUT, "base_tree.json"), "w") as f:
        json.dump({"base_sha": base_sha, "tree_sha": tree_sha,
                   "entries": len(tree["tree"])}, f)
    for path in WANT:
        t = by_path.get(path)
        assert t, f"missing from tree: {path}"
        data = get_blob(t["sha"])
        dest = os.path.join(OUT, path)
        with open(dest, "wb") as f:
            f.write(data)
        print(f"fetched {path} ({len(data)} bytes, blob {t['sha'][:12]})")
    # wave3a branch's model_sources.json (cactus entries to copy verbatim)
    w3 = api(f"/repos/mhvnsnt/Bannon/branches/{WAVE3A_BRANCH}")
    w3_tree = w3["commit"]["commit"]["tree"]["sha"]
    tree3 = api(f"/repos/mhvnsnt/Bannon/git/trees/{w3_tree}?recursive=1")
    by3 = {t["path"]: t for t in tree3["tree"]}
    t = by3["src/data/model_sources.json"]
    data = get_blob(t["sha"])
    with open(os.path.join(OUT, "wave3a_model_sources.json"), "wb") as f:
        f.write(data)
    print(f"fetched wave3a model_sources.json ({len(data)} bytes)")
    print("API FETCH DONE")


if __name__ == "__main__":
    main()
