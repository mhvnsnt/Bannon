#!/usr/bin/env python3
"""p-systems port lane, stage 1: fetch current heads + trees, classify the 55 files.
API-only. No git clone. Token comes from env GH_TOKEN (never printed)."""
import json, os, sys, urllib.request

REPO = "mhvnsnt/Bannon"
API = "https://api.github.com"
MAIN_SHA = "a27baf73"
WU_BRANCH = "muse/web-upgrade"
PORT_BRANCH = "muse/port-main-systems"
WORKDIR = os.path.expanduser("~/workspace/bannon-main-port/lanes/p-systems")
LANE_FILES = os.path.expanduser("~/workspace/bannon-main-port/lane-files/p-systems.json")
SURFACE = os.path.expanduser("~/workspace/bannon-main-port/PORT_SURFACE.json")

TOKEN = os.environ.get("GH_TOKEN", "")
if not TOKEN:
    sys.exit("GH_TOKEN not set")

def api(path, method="GET", payload=None):
    req = urllib.request.Request(API + path, method=method)
    req.add_header("Authorization", "Bearer " + TOKEN)
    req.add_header("Accept", "application/vnd.github+json")
    req.add_header("User-Agent", "bannon-port-lane-p-systems")
    data = None
    if payload is not None:
        data = json.dumps(payload).encode()
        req.add_header("Content-Type", "application/json")
    try:
        with urllib.request.urlopen(req, data=data, timeout=120) as r:
            return r.status, json.loads(r.read().decode())
    except urllib.error.HTTPError as e:
        body = e.read().decode(errors="replace")
        return e.code, {"error": body[:500]}

def main():
    files = json.load(open(LANE_FILES))
    print(f"lane files: {len(files)}")

    # 1. current web-upgrade head
    st, wu = api(f"/repos/{REPO}/branches/{WU_BRANCH}")
    assert st == 200, f"wu branch fetch failed: {st} {wu}"
    wu_head = wu["commit"]["sha"]
    wu_tree = wu["commit"]["commit"]["tree"]["sha"]
    print(f"web-upgrade head: {wu_head}")
    print(f"web-upgrade tree: {wu_tree}")

    # 2. port branch must not exist yet
    st, ref = api(f"/repos/{REPO}/git/ref/heads/{PORT_BRANCH}")
    print(f"port branch ref check: HTTP {st} (expect 404)")
    if st == 200:
        print("!! port branch ALREADY EXISTS at", ref.get("object", {}).get("sha"))
        sys.exit(2)

    # 3. fetch current web-upgrade tree (recursive) — reuse fresh fetch if present
    wu_tree_file = os.path.join(WORKDIR, "wu-tree-fresh.json")
    if os.path.exists(wu_tree_file):
        wut = json.load(open(wu_tree_file))
        assert wut["sha"] == wu_tree, "saved wu tree is for a different head!"
    else:
        st, wut = api(f"/repos/{REPO}/git/trees/{wu_tree}?recursive=1")
        assert st == 200, f"wu tree fetch failed: {st}"
        assert not wut.get("truncated"), "wu tree truncated!"
        json.dump(wut, open(wu_tree_file, "w"))
    wu_map = {e["path"]: e for e in wut["tree"] if e["type"] == "blob"}
    print(f"wu tree blobs: {len(wu_map)}")

    # 4. fetch main tree @ a27baf73 (recursive) — reuse if present
    main_tree_file = os.path.join(WORKDIR, "main-tree-fresh.json")
    if os.path.exists(main_tree_file):
        mt = json.load(open(main_tree_file))
    else:
        st, mt = api(f"/repos/{REPO}/git/trees/{MAIN_SHA}?recursive=1")
        assert st == 200, f"main tree fetch failed: {st}"
        assert not mt.get("truncated"), "main tree truncated!"
        json.dump(mt, open(main_tree_file, "w"))
    main_map = {e["path"]: e for e in mt["tree"] if e["type"] == "blob"}
    print(f"main tree blobs: {len(main_map)}")

    # 5. snapshot classification for comparison
    surface = json.load(open(SURFACE))
    snap_add = {e[0] for e in surface["add"]}
    snap_mod = set(surface["mod_clean"])

    # 6. classify each lane file against CURRENT web-upgrade tree
    plan = {}
    problems = []
    total_size = 0
    for p in files:
        m = main_map.get(p)
        if m is None:
            problems.append(f"MISSING ON MAIN: {p}")
            continue
        total_size += m.get("size", 0)
        if m.get("size", 0) > 25 * 1024 * 1024:
            problems.append(f"OVERSIZE >25MB: {p} ({m['size']})")
        w = wu_map.get(p)
        if w is None:
            cls = "ADD"
            if p not in snap_add:
                problems.append(f"CLASS CHANGE: {p} was not ADD in snapshot")
        elif w["sha"] == m["sha"]:
            cls = "ALREADY-SAME"
            problems.append(f"ALREADY-SAME (no port needed): {p}")
        else:
            cls = "MOD-clean?"
            if p not in snap_mod:
                problems.append(f"CLASS CHANGE: {p} MOD but not mod_clean in snapshot")
        plan[p] = {"main_sha": m["sha"], "main_size": m.get("size"),
                   "mode": m["mode"], "wu_sha": (w["sha"] if w else None),
                   "class": cls}
    json.dump({"wu_head": wu_head, "wu_tree": wu_tree, "plan": plan,
               "problems": problems},
              open(os.path.join(WORKDIR, "stage1-plan.json"), "w"), indent=1)
    n_add = sum(1 for v in plan.values() if v["class"] == "ADD")
    n_mod = sum(1 for v in plan.values() if v["class"] == "MOD-clean?")
    print(f"ADD={n_add} MOD={n_mod} total_size={total_size} bytes")
    print("PROBLEMS:" if problems else "no problems")
    for pr in problems:
        print(" -", pr)
    # also verify snapshot mod_clean SHAs on wu are unchanged (head moved since snapshot?)
    # snapshot tree-webupgrade.json holds the old wu SHAs; compare where available
    try:
        old_wu = json.load(open(os.path.expanduser("~/workspace/bannon-main-port/tree-webupgrade.json")))
        old_map = {e["path"]: e["sha"] for e in old_wu["tree"] if e["type"] == "blob"}
        moved = [p for p in files if p in old_map and p in wu_map and old_map[p] != wu_map[p]["sha"]]
        new_on_wu = [p for p in files if p not in old_map and p in wu_map]
        print(f"files whose wu version changed since snapshot: {moved}")
        print(f"files newly present on wu since snapshot: {new_on_wu}")
    except Exception as e:
        print("snapshot wu tree compare skipped:", e)

main()
