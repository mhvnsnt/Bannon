#!/usr/bin/env python3
"""Follow-up: WH muse/koc2-raw moved since the games survey (22bbad2c77c1 ->
95bce45209bd). Fetch the CURRENT raw/king-of-colosseum-2/jp/ subtree so the
16,665 .bin 'same' verdicts rest on a fresh tree, not a stale one. Read-only."""
import os, sys, json, urllib.request, urllib.error

W = os.path.expanduser("~/workspace/landing-round2-2026-11-23/survey/round3/inventory")
TREES = os.path.join(W, "_trees")

def load_token():
    env_path = os.path.expanduser("~/workspace/mpersona-scaffold/.env")
    with open(env_path) as f:
        for line in f:
            line = line.strip()
            if line.startswith("GITHUB_PERSONAL_ACCESS_TOKEN="):
                return line.split("=", 1)[1].strip().strip('"').strip("'")
    raise SystemExit("no token")

TOKEN = load_token()
API = "https://api.github.com"
CALLS = [0]

def req(path):
    CALLS[0] += 1
    r = urllib.request.Request(API + path, headers={
        "Authorization": f"Bearer {TOKEN}",
        "Accept": "application/vnd.github+json",
        "User-Agent": "landing-round3-inventory",
    })
    with urllib.request.urlopen(r, timeout=180) as resp:
        return resp.status, json.load(resp)

def tree_sha(repo, parent_sha, name):
    s, d = req(f"/repos/{repo}/git/trees/{parent_sha}")
    for e in d.get("tree", []):
        if e["path"] == name and e["type"] == "tree":
            return e["sha"]
    return None

def fetch_tree(repo, sha, name, prefix_blobs):
    s, d = req(f"/repos/{repo}/git/trees/{sha}?recursive=1")
    if d.get("truncated"):
        print(f"  .. {name}: TRUNCATED, recursing per-subdir")
        s2, d2 = req(f"/repos/{repo}/git/trees/{sha}")
        for e in d2.get("tree", []):
            if e["type"] == "blob":
                prefix_blobs[e["path"]] = e["sha"]
            elif e["type"] == "tree":
                sub = {}
                fetch_tree(repo, e["sha"], f"{name}/{e['path']}", sub)
                for p, sh in sub.items():
                    prefix_blobs[f"{e['path']}/{p}"] = sh
        return prefix_blobs
    for e in d.get("tree", []):
        if e.get("type") == "blob":
            prefix_blobs[e["path"]] = e["sha"]
    print(f"  ok {name}: {len(prefix_blobs)} blobs truncated=False")
    return prefix_blobs

def main():
    log = json.load(open(os.path.join(W, "fetch_log.json")))
    head = log["koc2_raw_head"]
    print(f"koc2-raw head: {head}")
    # what changed since the games survey?
    s, d = req(f"/repos/mhvnsnt/western-heart/compare/22bbad2c77c1...{head}")
    print(f"compare 22bbad2c77c1...{head[:10]}: status={d.get('status')} "
          f"ahead={d.get('ahead_by')} behind={d.get('behind_by')} commits={d.get('total_commits')} files={len(d.get('files', []))}")
    log["koc2_raw_compare"] = {"status": d.get("status"), "ahead_by": d.get("ahead_by"),
                               "behind_by": d.get("behind_by"),
                               "total_commits": d.get("total_commits"),
                               "files": len(d.get("files", [])),
                               "commits": [(c["sha"][:10], c["commit"]["message"][:100])
                                           for c in d.get("commits", [])[:10]]}
    # navigate to raw/king-of-colosseum-2/jp/
    raw = tree_sha("mhvnsnt/western-heart", head, "raw")
    koc2 = tree_sha("mhvnsnt/western-heart", raw, "king-of-colosseum-2") if raw else None
    jp = tree_sha("mhvnsnt/western-heart", koc2, "jp") if koc2 else None
    print(f"raw={raw[:10] if raw else None} koc2={koc2[:10] if koc2 else None} jp={jp[:10] if jp else None}")
    if not jp:
        print("jp/ subtree NOT FOUND on current koc2-raw head")
        log["koc2_raw_jp"] = "ABSENT"
    else:
        blobs = {}
        fetch_tree("mhvnsnt/western-heart", jp, "WH__koc2raw__raw/king-of-colosseum-2/jp", blobs)
        json.dump({"blobmap": blobs},
                  open(os.path.join(TREES, "WH__koc2raw__raw__king-of-colosseum-2__jp.json"), "w"))
        log["koc2_raw_jp"] = {"entries": len(blobs), "head": head}
    log["calls"] = log.get("calls", 0) + CALLS[0]
    json.dump(log, open(os.path.join(W, "fetch_log.json"), "w"), indent=1)
    print(f"follow-up calls: {CALLS[0]}; total now {log['calls']}")

if __name__ == "__main__":
    main()
