#!/usr/bin/env python3
"""Full offline comparisons for round-3 S3 (no API calls).
1. app-copy with CORRECT path mapping (app-copy/app/X -> moveset-creator/app/X).
2. Full SHA comparisons: aki-n64 banks/clips/previews/intermediates,
   converted/ all, urban-reign clips/previews/intermediates.
3. Locate the earlier HIT files in repo trees (sha -> path).
"""
import os, json, hashlib

WS = os.path.expanduser("~/workspace")
SURV = os.path.join(WS, "landing-round2-2026-11-23/survey")
TREES = os.path.join(SURV, "round3/_trees")
GAMES_TREES = os.path.join(SURV, "games/_trees")

def git_blob_sha(path):
    h = hashlib.sha1()
    size = os.path.getsize(path)
    h.update(f"blob {size}\0".encode())
    with open(path, "rb") as f:
        while True:
            chunk = f.read(1 << 20)
            if not chunk:
                break
            h.update(chunk)
    return h.hexdigest()

def load_tree(path):
    with open(path) as f:
        d = json.load(f)
    pathmap, shaset, shatopath = {}, set(), {}
    for e in d.get("tree", []):
        if e.get("type") == "blob":
            pathmap[e["path"]] = e["sha"]
            shaset.add(e["sha"])
            shatopath.setdefault(e["sha"], e["path"])
    return {"truncated": d.get("truncated"), "pathmap": pathmap,
            "shaset": shaset, "shatopath": shatopath}

def walk_files(root):
    out = []
    for dirpath, _dirs, files in os.walk(root):
        for fn in files:
            out.append(os.path.join(dirpath, fn))
    return sorted(out)

def main():
    print("loading trees...")
    arcade = load_tree(os.path.join(TREES, [f for f in os.listdir(TREES) if f.startswith("bannon_arcade_full_")][0]))
    bmain = load_tree(os.path.join(GAMES_TREES, "Bannon__main.json"))
    wh_trees = {}
    for name in ["teardown_virtual-pro-wrestling-2", "teardown_wwf-no-mercy",
                 "teardown_urban-reign", "teardown_wmxix", "teardown_wwe2k19",
                 "teardown_wwe-wrestlemania-xix"]:
        wh_trees[name] = load_tree(os.path.join(GAMES_TREES, f"western-heart__main__{name}.json"))
    wh_main = load_tree(os.path.join(GAMES_TREES, "western-heart__main.json"))
    wh_all = set()
    wh_shatopath = {}
    for t in list(wh_trees.values()) + [wh_main]:
        wh_all |= t["shaset"]
        for k, v in t["shatopath"].items():
            wh_shatopath.setdefault(k, v)
    bannon_all = arcade["shaset"] | bmain["shaset"]
    bannon_shatopath = dict(arcade["shatopath"])
    for k, v in bmain["shatopath"].items():
        bannon_shatopath.setdefault(k, v)

    # ---- 1. app-copy corrected ----
    print("\n=== 1. app-copy CORRECTED (app-copy/app/X -> moveset-creator/app/X) ===")
    root = os.path.join(WS, "preview-clips/app-copy")
    same = differs = missing = elsewhere = 0
    diff_list, miss_list, else_list = [], [], []
    for p in walk_files(root):
        rel = os.path.relpath(p, root)
        assert rel.startswith("app" + os.sep), rel
        stripped = rel[4:]
        sha = git_blob_sha(p)
        repo_path = "moveset-creator/app/" + stripped.replace(os.sep, "/")
        if repo_path in arcade["pathmap"]:
            if arcade["pathmap"][repo_path] == sha:
                same += 1
            else:
                differs += 1
                diff_list.append(stripped)
        elif sha in arcade["shaset"]:
            elsewhere += 1
            else_list.append(stripped)
        else:
            missing += 1
            miss_list.append(stripped)
    print(f"  same_path_sha={same} path_differs={differs} missing={missing} sha_elsewhere={elsewhere}")
    print("  differs:", diff_list)
    print("  missing:", miss_list)
    print("  elsewhere sample:", else_list[:10])
    # where do the 'elsewhere' ones live? (first 5)
    for rel in else_list[:5]:
        sha = git_blob_sha(os.path.join(root, "app", rel))
        print(f"    {rel} -> arcade path: {arcade['shatopath'].get(sha)}")

    # ---- 2. full group comparisons ----
    print("\n=== 2. full group SHA comparisons ===")
    pc = os.path.join(WS, "preview-clips")

    def full_check(label, rootdir, trees=("wh", "bannon")):
        files = walk_files(rootdir)
        in_wh = in_ban = neither = 0
        for p in files:
            sha = git_blob_sha(p)
            w = sha in wh_all
            b = sha in bannon_all
            if w:
                in_wh += 1
            if b:
                in_ban += 1
            if not w and not b:
                neither += 1
        total_bytes = sum(os.path.getsize(p) for p in files)
        print(f"  {label}: files={len(files)} bytes={total_bytes} in_WH={in_wh} in_Bannon={in_ban} in_neither={neither}")
        return {"files": len(files), "bytes": total_bytes, "in_WH": in_wh, "in_Bannon": in_ban, "neither": neither}

    res = {}
    res["aki-n64/banks"] = full_check("aki-n64/banks", os.path.join(pc, "aki-n64/banks"))
    res["aki-n64/clips"] = full_check("aki-n64/clips", os.path.join(pc, "aki-n64/clips"))
    res["aki-n64/previews"] = full_check("aki-n64/previews", os.path.join(pc, "aki-n64/previews"))
    res["aki-n64/intermediates"] = full_check("aki-n64/intermediates", os.path.join(pc, "aki-n64/intermediates"))
    res["converted"] = full_check("converted ALL", os.path.join(pc, "converted"))
    res["urban-reign/clips"] = full_check("urban-reign/clips", os.path.join(pc, "urban-reign/clips"))
    res["urban-reign/previews"] = full_check("urban-reign/previews", os.path.join(pc, "urban-reign/previews"))
    res["urban-reign/intermediates"] = full_check("urban-reign/intermediates", os.path.join(pc, "urban-reign/intermediates"))
    res["urban-reign/wh-non-git"] = full_check("urban-reign/wh (non-.git)", os.path.join(pc, "urban-reign/wh"))

    with open(os.path.join(os.path.dirname(__file__), "full_compare.json"), "w") as f:
        json.dump(res, f, indent=1)

    # ---- 3. locate earlier HITs ----
    print("\n=== 3. locate earlier HIT files ===")
    probes = [
        "preview-clips/aki-n64/previews/nomercy/nomercy_nm_reverse_suplex_2.json",
        "preview-clips/check-clips-vm.js",
        "preview-clips/shots-vm3/ui-tap-german.png",
        "preview-clips/shots-vm3/vpw2_vpw2_superplex-t12.png",
        "preview-clips/shots-vm4/nm_flipping_dropkick-t12.png",
        "preview-clips/urban-reign/wh/teardown/urban-reign/models/char001/char001.glb",
    ]
    for rel in probes:
        p = os.path.join(WS, rel)
        if not os.path.exists(p):
            print(f"  {rel}: NOT ON DISK")
            continue
        sha = git_blob_sha(p)
        print(f"  {rel}")
        print(f"    Bannon: {bannon_shatopath.get(sha, '—')}")
        print(f"    WH: {wh_shatopath.get(sha, '—')}")

    # aki-n64 previews: where do the Bannon hits live? (per-game breakdown)
    print("\n=== 4. aki-n64/previews per-game Bannon overlap ===")
    for game in sorted(os.listdir(os.path.join(pc, "aki-n64/previews"))):
        gdir = os.path.join(pc, "aki-n64/previews", game)
        if not os.path.isdir(gdir):
            continue
        files = walk_files(gdir)
        hits = sum(1 for p in files if git_blob_sha(p) in bannon_all)
        print(f"  {game}: files={len(files)} in_Bannon={hits}")
    print("\n=== 5. aki-n64/banks per-game WH overlap ===")
    for game in sorted(os.listdir(os.path.join(pc, "aki-n64/banks"))):
        gdir = os.path.join(pc, "aki-n64/banks", game)
        if not os.path.isdir(gdir):
            continue
        files = walk_files(gdir)
        hits = sum(1 for p in files if git_blob_sha(p) in wh_all)
        print(f"  {game}: files={len(files)} in_WH={hits}")

if __name__ == "__main__":
    main()
