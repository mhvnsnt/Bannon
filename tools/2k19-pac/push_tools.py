#!/usr/bin/env python3
"""Push tools/wwe/ into mhvnsnt/western-heart via the GitHub Data API.

Avoids cloning the whole ~700MB repo: builds the new tree from the
live base tree SHA, so nothing outside tools/wwe/ is touched. The
ref update is non-force (fast-forward only), so a concurrent push to
main would reject this instead of clobbering it.

Auth: GITHUB_PERSONAL_ACCESS_TOKEN from
~/workspace/mpersona-scaffold/.env (read at runtime, never printed).

Usage: push_tools.py [--dry-run]   (dry run prints what would be pushed)
"""
import base64
import json
import os
import sys
import urllib.request

OWNER = "mhvnsnt"
REPO = "western-heart"
API = f"https://api.github.com/repos/{OWNER}/{REPO}"
HERE = os.path.dirname(os.path.abspath(__file__))

# (repo path, local path) -- every file that goes into tools/wwe/
FILES = [
    ("tools/wwe/README.md", "README.md"),
    ("tools/wwe/pac_unpack.py", "pac_unpack.py"),
    ("tools/wwe/yuke_bpe.py", "yuke_bpe.py"),
    ("tools/wwe/oodle_krk.py", "oodle_krk.py"),
    ("tools/wwe/yobj.py", "yobj.py"),
    ("tools/wwe/yobj_to_gltf.py", "yobj_to_gltf.py"),
    ("tools/wwe/yanm.py", "yanm.py"),
    ("tools/wwe/catalog_yanm.py", "catalog_yanm.py"),
    ("tools/wwe/install.sh", "install.sh"),
    ("tools/wwe/docs/PAC-FORMAT.md", "docs/PAC-FORMAT.md"),
    ("tools/wwe/docs/YOBJ-YANM.md", "docs/YOBJ-YANM.md"),
    ("tools/wwe/samples/ch10002.glb", "test-ch10002.glb"),
    ("tools/wwe/samples/yanm-catalog-moves-summary.json",
     "yanm-catalog-moves-summary.json"),
]

COMMIT_MESSAGE = """Add WWE 2K19 PAC unpack toolchain (tools/wwe/)

Re-ported from publicly documented formats (WrestleMINUS/YukesBPE/ooz
studied as references; all code here is original). Unpacks HSPC/SHDC/
EPK8/EPAC/PACH/YANMPack containers with ZLIB, Yukes BPE, and Oodle
Kraken decompression; converts YOBJ character models to glTF; parses
YANM animation clips.

Verified 2026-11-19: moves pack (66 PACs) -> 217,901 files, 0 errors;
entrance pack (920 PACs) -> clean unpack, 0 errors; ch10002 YOBJ ->
GLB renders in Blender as a complete 1.96 m wrestler; 18,862 YANM
clips parse (497/500 sampled fully validate).

YANM keyframe values are not decoded yet -- see docs/YOBJ-YANM.md
for the build plan.
"""


def load_token():
    env_path = os.path.expanduser(
        "~/workspace/mpersona-scaffold/.env")
    with open(env_path) as f:
        for line in f:
            line = line.strip()
            if line.startswith("GITHUB_PERSONAL_ACCESS_TOKEN="):
                return line.split("=", 1)[1].strip().strip('"').strip("'")
    raise SystemExit("GITHUB_PERSONAL_ACCESS_TOKEN not found in .env")


def api(method, path, payload=None, token=None):
    req = urllib.request.Request(
        API + path,
        data=json.dumps(payload).encode() if payload is not None else None,
        method=method,
        headers={"Authorization": f"Bearer {token}",
                 "Accept": "application/vnd.github+json",
                 "User-Agent": "pac-toolchain-push"})
    with urllib.request.urlopen(req) as resp:
        return json.load(resp)


def main():
    dry = "--dry-run" in sys.argv
    token = load_token()
    # default branch + base commit
    import urllib.request as u
    req = u.Request(
        API, headers={"Authorization": f"Bearer {token}",
                      "Accept": "application/vnd.github+json",
                      "User-Agent": "pac-toolchain-push"})
    with u.urlopen(req) as resp:
        repo_info = json.load(resp)
    branch = repo_info["default_branch"]
    print(f"repo: {OWNER}/{REPO}  default branch: {branch}")
    ref = api("GET", f"/git/refs/heads/{branch}", token=token)
    base_sha = ref["object"]["sha"]
    base_commit = api("GET", f"/git/commits/{base_sha}", token=token)
    base_tree = base_commit["tree"]["sha"]
    print(f"base commit: {base_sha[:12]}  base tree: {base_tree[:12]}")

    # refuse to clobber: tools/wwe must not already exist upstream
    root_tree = api("GET", f"/git/trees/{base_tree}", token=token)
    tools_entry = next((e for e in root_tree["tree"]
                        if e["path"] == "tools"), None)
    if tools_entry is None:
        raise SystemExit("tools/ does not exist upstream -- this script "
                         "adds tools/wwe/ under the existing tools/ tree")
    tools_tree = api("GET", f"/git/trees/{tools_entry['sha']}",
                     token=token)
    if any(e["path"] == "wwe" for e in tools_tree["tree"]):
        raise SystemExit("tools/wwe/ already exists upstream -- aborting, "
                         "check first")
    print(f"tools/ tree: {tools_entry['sha'][:12]} "
          f"({len(tools_tree['tree'])} entries, no wwe/ -- clear)")

    total = 0
    for repo_path, local in FILES:
        p = os.path.join(HERE, local)
        sz = os.path.getsize(p)
        total += sz
        print(f"  {repo_path}  ({sz:,} bytes)")
    print(f"{len(FILES)} files, {total:,} bytes total")
    if dry:
        print("dry run -- nothing pushed")
        return

    # blobs
    blob_sha = {}
    for repo_path, local in FILES:
        with open(os.path.join(HERE, local), "rb") as f:
            raw = f.read()
        b = api("POST", "/git/blobs",
                {"content": base64.b64encode(raw).decode(),
                 "encoding": "base64"}, token=token)
        blob_sha[repo_path] = b["sha"]
        print(f"  blob {repo_path}: {b['sha'][:12]}")

    def tree(entries, base=None):
        payload = {"tree": entries}
        if base:
            payload["base_tree"] = base
        return api("POST", "/git/trees", payload, token=token)["sha"]

    docs_sha = tree([
        {"path": "PAC-FORMAT.md", "mode": "100644", "type": "blob",
         "sha": blob_sha["tools/wwe/docs/PAC-FORMAT.md"]},
        {"path": "YOBJ-YANM.md", "mode": "100644", "type": "blob",
         "sha": blob_sha["tools/wwe/docs/YOBJ-YANM.md"]},
    ])
    samples_sha = tree([
        {"path": "ch10002.glb", "mode": "100644", "type": "blob",
         "sha": blob_sha["tools/wwe/samples/ch10002.glb"]},
        {"path": "yanm-catalog-moves-summary.json", "mode": "100644",
         "type": "blob",
         "sha": blob_sha["tools/wwe/samples/yanm-catalog-moves-summary.json"]},
    ])
    wwe_entries = [
        {"path": "docs", "mode": "040000", "type": "tree", "sha": docs_sha},
        {"path": "samples", "mode": "040000", "type": "tree",
         "sha": samples_sha},
    ]
    for repo_path, _ in FILES:
        if repo_path.count("/") == 2:  # directly under tools/wwe/
            mode = "100755" if repo_path.endswith("install.sh") else "100644"
            wwe_entries.append(
                {"path": repo_path.split("/")[-1], "mode": mode,
                 "type": "blob", "sha": blob_sha[repo_path]})
    wwe_sha = tree(wwe_entries)
    new_tools = tree([{"path": "wwe", "mode": "040000", "type": "tree",
                       "sha": wwe_sha}], base=tools_entry["sha"])
    new_root = tree([{"path": "tools", "mode": "040000", "type": "tree",
                      "sha": new_tools}], base=base_tree)

    commit = api("POST", "/git/commits",
                 {"message": COMMIT_MESSAGE, "tree": new_root,
                  "parents": [base_sha]}, token=token)
    print(f"commit: {commit['sha']}")
    api("PATCH", f"/git/refs/heads/{branch}",
        {"sha": commit["sha"], "force": False}, token=token)
    print(f"pushed to {branch}: {commit['sha']}")
    print(f"https://github.com/{OWNER}/{REPO}/commit/{commit['sha']}")


if __name__ == "__main__":
    main()
