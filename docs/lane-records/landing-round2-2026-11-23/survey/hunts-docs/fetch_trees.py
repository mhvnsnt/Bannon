#!/usr/bin/env python3
"""Fetch repo-side trees for survey-lane-4 verification (READ-ONLY, v2).
Strategy: one recursive fetch of docs/ per Bannon branch covers kishin,
full-sweep, all candidate dest dirs, and handoffs. Plus branding on the
two relevant branches, western-heart root, and 3 single-file probes.
Saves repo_trees.json in the same shape compare.py expects.
"""
import json
import os
import sys
import urllib.error
import urllib.request

sys.path.insert(0, os.path.expanduser("~/workspace/landing-round2-2026-11-23"))
from gh_check import req  # noqa: E402  (token never printed)


def tree_for_ref(repo, ref):
    b = req(f"/repos/{repo}/branches/{ref}")
    c = req(f"/repos/{repo}/git/commits/{b['commit']['sha']}")
    return c["tree"]["sha"]


def subtree_sha(repo, root_sha, path):
    parts = [p for p in path.split("/") if p]
    sha = root_sha
    for part in parts:
        t = req(f"/repos/{repo}/git/trees/{sha}")
        nxt = None
        for e in t.get("tree", []):
            if e["path"] == part and e["type"] == "tree":
                nxt = e["sha"]
                break
        if nxt is None:
            return None
        sha = nxt
    return sha


def recursive_tree(repo, sha):
    t = req(f"/repos/{repo}/git/trees/{sha}?recursive=1")
    out = {}
    for e in t.get("tree", []):
        if e["type"] == "blob":
            out[e["path"]] = e["sha"]
    return out, bool(t.get("truncated"))


def fetch_subtree(repo, ref, path, key, store, roots):
    rk = (repo, ref)
    if rk not in roots:
        roots[rk] = tree_for_ref(repo, ref)
    sha = subtree_sha(repo, roots[rk], path)
    if sha is None:
        store[key] = {"exists": False}
        print(f"{key}: MISSING in {repo}@{ref}", flush=True)
        return
    blobs, trunc = recursive_tree(repo, sha)
    store[key] = {"exists": True, "truncated": trunc,
                  "files": {f"{path}/{p}" if path else p: s for p, s in blobs.items()}}
    print(f"{key}: {len(blobs)} blobs, truncated={trunc}", flush=True)


def probe_file(repo, ref, path):
    try:
        d = req(f"/repos/{repo}/contents/{path}?ref={ref}")
        return d.get("sha")
    except urllib.error.HTTPError as e:
        if e.code == 404:
            return None
        raise


def main():
    store = {"trees": {}, "probes": {}}
    roots = {}
    B = "mhvnsnt/Bannon"
    WU = "muse/web-upgrade"
    WA = "muse/wrestling-arcade"
    NWC = "muse/land-nwc-bw-2026-11-23"

    # docs/ recursive per branch (covers kishin, fullsweep, candidates, handoffs)
    fetch_subtree(B, WU, "docs", "docs@web-upgrade", store["trees"], roots)
    fetch_subtree(B, WA, "docs", "docs@wrestling-arcade", store["trees"], roots)
    fetch_subtree(B, "main", "docs", "docs@main", store["trees"], roots)
    # branding on web-upgrade + nwc branch
    fetch_subtree(B, WU, "assets/branding", "branding@web-upgrade", store["trees"], roots)
    fetch_subtree(B, NWC, "assets/branding", "branding@nwc-branch", store["trees"], roots)
    # western-heart root
    fetch_subtree("mhvnsnt/western-heart", "main", "", "western-heart@main-root",
                  store["trees"], roots)
    # single-file probes
    store["probes"]["nwc-spec@nwc-branch"] = probe_file(B, NWC, "docs/nwc-arena-spec.md")
    store["probes"]["nwc-spec@web-upgrade"] = probe_file(B, WU, "docs/nwc-arena-spec.md")
    store["probes"]["money-machine-hq-plan"] = probe_file(
        "mhvnsnt/money-machine-hq", "main", "plan/top-10-money-software-2026-plain-terms.md")
    print("probes:", {k: (v[:10] if v else None) for k, v in store["probes"].items()}, flush=True)

    # Derive the per-dir views compare.py expects from the docs/ trees.
    docs_wu = store["trees"]["docs@web-upgrade"]
    if docs_wu.get("exists") and not docs_wu.get("truncated"):
        files = docs_wu["files"]

        def sub(prefix):
            return {p: s for p, s in files.items() if p.startswith(prefix + "/")}

        store["trees"]["kishin@web-upgrade"] = {"exists": True, "truncated": False,
                                                "files": sub("docs/kishin-references")}
        store["trees"]["fullsweep@web-upgrade"] = {"exists": True, "truncated": False,
                                                   "files": sub("docs/full-sweep-2026-11-21")}
        for cand in ("docs/hunts/hall-nash-hunt", "docs/hunts/keychain-liger-hunt",
                     "docs/hunts/newer-models-round2", "docs/expanded-moves-pull",
                     "docs/research-notes", "docs/claude-handoff-pickup",
                     "docs/grok-declined-items", "docs/gta-mods", "docs/hunts",
                     "docs/joemashups-pull", "docs/nwc-souled-out-study",
                     "docs/predecoded-rule-rollout", "docs/predone-rule-repos",
                     "docs/sourcing-rule-repos", "docs/github-evaluation",
                     "docs/gpu-inventory", "docs/money-machine",
                     "docs/concretedragon-itch"):
            got = sub(cand)
            store["trees"][f"cand:{cand}"] = {"exists": bool(got), "truncated": False,
                                              "files": got}
        store["trees"]["handoffs@web-upgrade"] = {"exists": True, "truncated": False,
                                                  "files": sub("docs/handoffs")}
    for tag, key in (("wrestling-arcade", "docs@wrestling-arcade"), ("main", "docs@main")):
        d = store["trees"][key]
        if d.get("exists") and not d.get("truncated"):
            store["trees"][f"handoffs@{tag}"] = {
                "exists": True, "truncated": False,
                "files": {p: s for p, s in d["files"].items()
                          if p.startswith("docs/handoffs/")}}

    out = os.path.join(os.path.dirname(os.path.abspath(__file__)), "repo_trees.json")
    with open(out, "w") as f:
        json.dump(store, f, indent=1)
    print("wrote repo_trees.json", flush=True)


if __name__ == "__main__":
    main()
