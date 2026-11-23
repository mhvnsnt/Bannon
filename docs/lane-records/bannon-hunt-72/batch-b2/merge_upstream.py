#!/usr/bin/env python3
"""Merge muse/web-upgrade into muse/hunt72-celebs2 (forward-merge, Data API).

Resolves PR #311's dirty state: #268 merged after my branch forked and both
sides regenerated the BANNON_MODEL_SOURCES brick lines + appended to
model_sources.json. The resolution takes MY side for all 9 of my files —
my files already contain #268's content (rebased onto f74d7506) and are the
101-character superset — and the HEAD side for everything else.

Creates a 2-parent merge commit (no rebase, no force-push):
  parents = [branch tip, current web-upgrade head]
  tree    = head tree overlaid with my 9 files (blob SHAs reused from my
            branch tip — no re-upload).
"""
import posixpath
import sys
import time

sys.path.insert(0, ".")
import api_push
from api_push import api

REPO = "mhvnsnt/Bannon"
BRANCH = "muse/hunt72-celebs2"
BASE = "muse/web-upgrade"

MY_FILES = [
    "assets/models/2k26/chris_bey/chris_bey_default.glb",
    "assets/models/2k26/carmelo_hayes/carmelo_hayes_mitb.glb",
    "assets/models/2k26/keith_lee/keith_lee_default.glb",
    "assets/models/2k26/trick_williams/trick_williams_rr26.glb",
    "src/data/model_sources.json",
    "BANNON_v150.html",
    "BANNON_v150.src.html",
    "tools/models/gen_model_wiring.py",
    "docs/hunt72-batch-b2-celebs.md",
]


def main():
    api_push.TOKEN = api_push.load_token()
    _, br = api("GET", f"/repos/{REPO}/branches/{BRANCH}")
    tip = br["commit"]["sha"]
    _, hd = api("GET", f"/repos/{REPO}/branches/{BASE}")
    head = hd["commit"]["sha"]
    print(f"branch tip: {tip[:12]}")
    print(f"base head:  {head[:12]} ({hd['commit']['commit']['message'].splitlines()[0][:80]})")
    _, tip_commit = api("GET", f"/repos/{REPO}/git/commits/{tip}")
    _, head_commit = api("GET", f"/repos/{REPO}/git/commits/{head}")
    # my files' blob SHAs from my branch tip's tree (recursive)
    _, tree = api("GET", f"/repos/{REPO}/git/trees/{tip}?recursive=1")
    by_path = {e["path"]: e for e in tree["tree"]}
    entries = []
    for path in MY_FILES:
        e = by_path.get(path)
        assert e and e["type"] == "blob", f"missing blob for {path}"
        entries.append({"path": path, "mode": "100644", "type": "blob", "sha": e["sha"]})
    print(f"reusing {len(entries)} blob SHAs from branch tip")
    parent_tree = head_commit["tree"]["sha"]

    tree_cache = {}
    dir_sha_cache = {"": parent_tree}

    def fetch_tree(sha):
        if sha not in tree_cache:
            _, t = api("GET", f"/repos/{REPO}/git/trees/{sha}")
            tree_cache[sha] = {e["path"]: (e["type"], e["sha"]) for e in t["tree"]}
        return tree_cache[sha]

    def get_dir_sha(path):
        if path in dir_sha_cache:
            return dir_sha_cache[path]
        parent, _, name = path.rpartition("/")
        parent_sha = get_dir_sha(parent)
        if parent_sha is None:
            dir_sha_cache[path] = None
            return None
        ent = fetch_tree(parent_sha).get(name)
        sha = ent[1] if ent and ent[0] == "tree" else None
        dir_sha_cache[path] = sha
        return sha

    def create_tree(payload, label):
        for attempt in range(4):
            try:
                _, t = api("POST", f"/repos/{REPO}/git/trees", payload)
                return t["sha"]
            except SystemExit as e:
                if "HTTP 404" in str(e) and attempt < 3:
                    time.sleep((5, 15, 30)[attempt])
                    continue
                raise

    files_by_dir = {}
    all_dirs = set()
    for ent in entries:
        d = posixpath.dirname(ent["path"])
        files_by_dir.setdefault(d, []).append(ent)
        while d:
            all_dirs.add(d)
            d = posixpath.dirname(d)
    built = {}
    for d in sorted(all_dirs, key=lambda p: p.count("/"), reverse=True):
        sub = [{"path": posixpath.basename(ent["path"]), "mode": "100644",
                "type": "blob", "sha": ent["sha"]} for ent in files_by_dir.get(d, [])]
        for child in sorted(all_dirs):
            if posixpath.dirname(child) == d and child in built:
                sub.append({"path": posixpath.basename(child), "mode": "040000",
                            "type": "tree", "sha": built[child]})
        payload = {"tree": sub}
        base_sha = get_dir_sha(d)
        if base_sha:
            payload["base_tree"] = base_sha
        built[d] = create_tree(payload, d or "(root)")
    root_entries = [{"path": ent["path"], "mode": "100644",
                     "type": "blob", "sha": ent["sha"]} for ent in files_by_dir.get("", [])]
    for d in sorted(all_dirs):
        if "/" not in d and d in built:
            root_entries.append({"path": d, "mode": "040000",
                                 "type": "tree", "sha": built[d]})
    root_sha = create_tree({"base_tree": parent_tree, "tree": root_entries}, "(root)")
    print(f"merged tree: {root_sha}")

    _, commit = api("POST", f"/repos/{REPO}/git/commits", {
        "message": ("Merge muse/web-upgrade into muse/hunt72-celebs2\n\n"
                    "Resolve PR #311 conflicts from #268 (Melissa body-morph):\n"
                    "both sides regenerated the BANNON_MODEL_SOURCES brick lines\n"
                    "and appended to model_sources.json. Resolution takes the b2\n"
                    "side for all 9 b2 files (rebased onto f74d7506 already, the\n"
                    "101-character superset incl. Melissa) and the web-upgrade\n"
                    "side for everything else."),
        "tree": root_sha,
        "parents": [tip, head],
    })
    new_sha = commit["sha"]
    print(f"merge commit: {new_sha}")
    _, ref = api("PATCH", f"/repos/{REPO}/git/refs/heads/{BRANCH}", {"sha": new_sha})
    print(f"branch {BRANCH} updated to {ref['object']['sha'][:12]} (fast-forward)")


if __name__ == "__main__":
    main()
