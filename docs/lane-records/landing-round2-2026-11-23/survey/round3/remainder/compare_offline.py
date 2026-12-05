#!/usr/bin/env python3
"""Offline blob-SHA comparison for round-3 S3 remainder survey.
Compares local files against cached/fresh repo trees. No API calls.
Git blob SHA = sha1("blob <len>\\0" + bytes).
"""
import os, sys, json, hashlib, random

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
    entries = d.get("tree", [])
    pathmap = {}
    shaset = set()
    for e in entries:
        if e.get("type") == "blob":
            pathmap[e["path"]] = e["sha"]
            shaset.add(e["sha"])
    return {"truncated": d.get("truncated"), "n": len(entries),
            "pathmap": pathmap, "shaset": shaset}

def main():
    print("loading trees...")
    arcade = load_tree(os.path.join(TREES, [f for f in os.listdir(TREES) if f.startswith("bannon_arcade_full_")][0]))
    print(f"  arcade fresh: truncated={arcade['truncated']} blobs={len(arcade['pathmap'])}")
    bmain = load_tree(os.path.join(GAMES_TREES, "Bannon__main.json"))
    print(f"  Bannon main (cached ~11:11 EST): truncated={bmain['truncated']} blobs={len(bmain['pathmap'])}")
    wh_trees = {}
    for name in ["teardown_virtual-pro-wrestling-2", "teardown_wwf-no-mercy",
                 "teardown_urban-reign", "teardown_wmxix", "teardown_wwe2k19",
                 "teardown_wwe-wrestlemania-xix"]:
        t = load_tree(os.path.join(GAMES_TREES, f"western-heart__main__{name}.json"))
        wh_trees[name] = t
        print(f"  WH {name}: truncated={t['truncated']} blobs={len(t['pathmap'])}")
    wh_main = load_tree(os.path.join(GAMES_TREES, "western-heart__main.json"))
    print(f"  WH main (cached, TRUNCATED): truncated={wh_main['truncated']} blobs={len(wh_main['pathmap'])}")

    wh_all_shas = set()
    for t in list(wh_trees.values()) + [wh_main]:
        wh_all_shas |= t["shaset"]
    bannon_all_shas = arcade["shaset"] | bmain["shaset"]

    # ---- A. app-copy full re-verify vs fresh arcade tree ----
    print("\n=== A. app-copy (691 files) vs arcade moveset-creator/app/ ===")
    appcopy_root = os.path.join(WS, "preview-clips/app-copy")
    subdirs = {}
    results = {"same_path_sha": [], "path_differs": [], "missing": [], "sha_elsewhere": []}
    for dirpath, _dirs, files in os.walk(appcopy_root):
        for fn in files:
            p = os.path.join(dirpath, fn)
            rel = os.path.relpath(p, appcopy_root)
            top = rel.split(os.sep)[0]
            subdirs[top] = subdirs.get(top, 0) + 1
            sha = git_blob_sha(p)
            repo_path = "moveset-creator/app/" + rel.replace(os.sep, "/")
            if repo_path in arcade["pathmap"]:
                if arcade["pathmap"][repo_path] == sha:
                    results["same_path_sha"].append(rel)
                else:
                    results["path_differs"].append(rel)
            elif sha in arcade["shaset"]:
                results["sha_elsewhere"].append(rel)
            else:
                results["missing"].append(rel)
    print("  subdirs:", subdirs)
    for k, v in results.items():
        print(f"  {k}: {len(v)}")
    print("  sample path_differs:", results["path_differs"][:15])
    print("  sample missing:", results["missing"][:15])
    print("  sample sha_elsewhere:", results["sha_elsewhere"][:10])
    # also: how many app-copy files exist in Bannon main at same path?
    in_main = sum(1 for rel in results["missing"] + results["sha_elsewhere"]
                  if ("moveset-creator/app/" + rel.replace(os.sep, "/")) in bmain["pathmap"])
    print(f"  of missing+elsewhere, present in Bannon main at same path: {in_main}")
    with open(os.path.join(os.path.dirname(__file__), "appcopy_compare.json"), "w") as f:
        json.dump({k: v for k, v in results.items()}, f, indent=1)

    # ---- B. sample blob checks ----
    print("\n=== B. sample blob checks vs cached trees ===")
    random.seed(20261123)

    def sample_files(root, n, ext=None):
        allf = []
        for dirpath, _dirs, files in os.walk(root):
            for fn in files:
                if ext and not fn.endswith(ext):
                    continue
                allf.append(os.path.join(dirpath, fn))
        allf.sort()
        return random.sample(allf, min(n, len(allf))) if allf else []

    def check_group(label, files):
        in_wh = in_bannon = in_none = 0
        hits = []
        for p in files:
            sha = git_blob_sha(p)
            w = sha in wh_all_shas
            b = sha in bannon_all_shas
            if w:
                in_wh += 1
                hits.append((os.path.relpath(p, WS), "WH"))
            if b:
                in_bannon += 1
                hits.append((os.path.relpath(p, WS), "Bannon"))
            if not w and not b:
                in_none += 1
        print(f"  {label}: n={len(files)} in_WH={in_wh} in_Bannon={in_bannon} in_neither={in_none}")
        for h in hits[:8]:
            print(f"    HIT {h[1]}: {h[0]}")
        return in_wh, in_bannon, in_none

    pc = os.path.join(WS, "preview-clips")
    check_group("converted/koc2", sample_files(os.path.join(pc, "converted/koc2"), 10))
    check_group("converted/koc2-chained", sample_files(os.path.join(pc, "converted/koc2-chained"), 10))
    check_group("converted/koc2-phases", sample_files(os.path.join(pc, "converted/koc2-phases"), 10))
    check_group("converted/vpw2", sample_files(os.path.join(pc, "converted/vpw2"), 10))
    check_group("aki-n64/clips", sample_files(os.path.join(pc, "aki-n64/clips"), 10))
    check_group("aki-n64/previews", sample_files(os.path.join(pc, "aki-n64/previews"), 10))
    check_group("aki-n64/banks", sample_files(os.path.join(pc, "aki-n64/banks"), 10))
    check_group("aki-n64/maps+jobs", sample_files(os.path.join(pc, "aki-n64/maps"), 5) +
                [os.path.join(pc, "aki-n64", f) for f in os.listdir(os.path.join(pc, "aki-n64")) if f.startswith("jobs-")][:5])
    check_group("urban-reign/clips", sample_files(os.path.join(pc, "urban-reign/clips"), 10))
    check_group("urban-reign/previews", sample_files(os.path.join(pc, "urban-reign/previews"), 10))
    check_group("urban-reign/wh root docs", [os.path.join(pc, "urban-reign/wh", f) for f in
                ["AGENTS.md", "CANON.md", "ROSTER.md", "WORKLOG.md", "MISSION.md"]])
    check_group("urban-reign/wh teardown", sample_files(os.path.join(pc, "urban-reign/wh/teardown"), 10))
    # pins: hash ALL (287 files, 45M)
    pins_files = []
    for dirpath, _dirs, files in os.walk(os.path.join(pc, "pins")):
        for fn in files:
            pins_files.append(os.path.join(dirpath, fn))
    check_group("pins/ ALL", pins_files)
    # preview-clips top-level jobs/scripts/docs: ALL (small)
    top_files = [os.path.join(pc, f) for f in os.listdir(pc)
                 if os.path.isfile(os.path.join(pc, f))]
    check_group("preview-clips top-level ALL", top_files)
    # maps/manifests/export/expanded-survey/shots: ALL (small)
    small_files = []
    for sub in ("maps", "manifests", "export", "expanded-survey", "shots", "shots-vm", "shots-vm2", "shots-vm3", "shots-vm4"):
        for dirpath, _dirs, files in os.walk(os.path.join(pc, sub)):
            if "__pycache__" in dirpath:
                continue
            for fn in files:
                small_files.append(os.path.join(dirpath, fn))
    check_group("preview-clips maps/manifests/export/etc ALL", small_files)

    # ---- C. filename presence in WH trees (converted/aki names) ----
    print("\n=== C. filename checks ===")
    wh_paths = set()
    for t in list(wh_trees.values()) + [wh_main]:
        wh_paths |= set(t["pathmap"].keys())
    for probe in ["koc2_10_10_chop__full__P1.json", "vpw2_ace_crusher__P1.json"]:
        print(f"  {probe} in WH paths: {any(probe in p for p in wh_paths)}")
    for probe in ["nomercy_", "aki-n64", "preview-clips"]:
        print(f"  substring '{probe}' in WH paths: {sum(1 for p in wh_paths if probe in p)}")
    arcade_paths = set(arcade["pathmap"].keys())
    for probe in ["preview-clips", "converted/", "aki-n64"]:
        print(f"  substring '{probe}' in arcade paths: {sum(1 for p in arcade_paths if probe in p)}")
    print(f"  arcade has tools/preview-clips: {any(p.startswith('tools/preview-clips') for p in arcade_paths)}")
    print(f"  arcade has arcade/moveset/data/previews: {sum(1 for p in arcade_paths if p.startswith('arcade/moveset/data/previews/'))} files")

if __name__ == "__main__":
    main()
