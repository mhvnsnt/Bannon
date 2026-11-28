#!/usr/bin/env python3
"""Lane (b)4 — push the 19-model new batch PR via the patched api_push.py.

Steps:
  0. Re-verify head + the 4 wiring-file base SHAs IMMEDIATELY before
     pushing (#309 lesson: base moves every ~20 min) + assert the 19 GLB
     paths do NOT already exist at head. Abort (exit 2) on any move —
     rebuild wiring on the new head first, never force.
  1. api_push.py with push-new-manifest.tsv (23 files, resumable blobs)
     + --create-pr.
  2. Merge via PUT /pulls/N/merge, retry once on 502 (with --merge).
  3. Verify all 23 blobs on origin at the new head + merged_at set.
  4. Delete the branch.
  5. Record pr-new.json.

Usage: push_new.py [--merge]
Requires: out3/ (wiring built on head3) + push-new-manifest.tsv +
push-new-body.md + the 19 textured GLBs.
"""
import json
import os
import subprocess
import sys
import time

W = os.path.dirname(os.path.abspath(__file__))
COORD = os.path.expanduser("~/workspace/bannon-merge-coordinator")
REPO = "repos/mhvnsnt/Bannon"
BRANCH = "muse/2k26-newbatch-femref-prex"
BASE = "muse/web-upgrade"
API_PUSH = os.path.expanduser(
    "~/workspace/bannon-full-2k26-pull/reconvert-waves/tools/api_push.py")

# base file SHAs at head4 (2ce41ce047b2ab2e1404e9c6d50996ae3cc2c125),
# fetched live when the wiring was built — re-checked in step 0.
EXPECTED_BASE = {
    "src/data/model_sources.json":
        "1bb8653fae6716f517b28209d6499739ae356864",
    "BANNON_v150.html": "ac4b8949dab0b2be27ea15a987266dcfb4128070",
    "BANNON_v150.src.html": "738ddd2936400d6a2f8e40267940c162145a5299",
    "assets/models/2k26/index.json":
        "48644b109f517ccb2db5a4d0d652e5c8ac168a6b",
}
HEAD3 = "2ce41ce047b2ab2e1404e9c6d50996ae3cc2c125"

PR_TITLE = ("2K26 models batch 2: 14 female refs + 5 pre-extracted "
            "(Goldust, Garcia, Eddie, HBK, Kelly)")


def gh(*args, input_json=None, ok_codes=(0,)):
    cmd = [os.path.join(COORD, "gh.sh"), "api"] + list(args)
    if input_json is not None:
        cmd += ["--input", "-"]
    p = subprocess.run(
        cmd,
        input=json.dumps(input_json) if input_json is not None else None,
        capture_output=True, text=True)
    if p.returncode not in ok_codes:
        print(f"GH FAILED: {' '.join(cmd)}\n{p.stdout}\n{p.stderr}",
              file=sys.stderr)
        sys.exit(1)
    return json.loads(p.stdout) if p.stdout.strip() else {}


def tree_entries(sha):
    return {e["path"]: e for e in gh(f"{REPO}/git/trees/{sha}")["tree"]}


def main():
    do_merge = "--merge" in sys.argv
    manifest = os.path.join(W, "push-new-manifest.tsv")
    assert os.path.exists(manifest), "push-new-manifest.tsv missing"
    assert os.path.exists(API_PUSH), "api_push.py missing"
    jobs = []
    with open(manifest) as f:
        for line in f:
            line = line.rstrip("\n")
            if not line:
                continue
            src, dest, _size = line.split("\t")
            jobs.append((src, dest))
    assert len(jobs) == 23, f"expected 23 manifest files, got {len(jobs)}"
    glb_paths = [d for _s, d in jobs if d.endswith(".glb")]
    assert len(glb_paths) == 19, len(glb_paths)

    # ---- 0. re-verify head + base file SHAs ----
    br = gh(f"{REPO}/branches/{BASE}")
    head_sha = br["commit"]["sha"]
    head_tree = br["commit"]["commit"]["tree"]["sha"]
    print(f"head: {head_sha} (wiring built on {HEAD3[:12]})")
    moved = []
    for path, exp in EXPECTED_BASE.items():
        got = gh(f"{REPO}/contents/{path}?ref={BASE}")["sha"]
        status = "OK" if got == exp else "MOVED!"
        print(f"  base {path}: {got[:12]} {status}")
        if got != exp:
            moved.append(path)
    # 19 GLB paths must NOT exist at head (they are new files)
    t = tree_entries(head_tree)["assets"]["sha"]
    t = tree_entries(t)["models"]["sha"]
    t = tree_entries(t)["2k26"]["sha"]
    sub = gh(f"{REPO}/git/trees/{t}?recursive=1")["tree"]
    live = {f"assets/models/2k26/{e['path']}": e["sha"]
            for e in sub if e["type"] == "blob"}
    print(f"live 2k26 subtree: {len(live)} blobs")
    clashes = [p for p in glb_paths if p in live]
    if clashes:
        print("FATAL: these GLB paths ALREADY exist at head:", file=sys.stderr)
        for p in clashes:
            print(f"  {p}", file=sys.stderr)
        sys.exit(2)
    print("all 19 GLB paths are new at head.")
    if moved:
        print("FATAL: base moved for these files — rebuild wiring on the "
              "new head before pushing (#309 lesson):", file=sys.stderr)
        for p in moved:
            print(f"  {p}", file=sys.stderr)
        sys.exit(2)
    print("all 4 base SHAs match head.")
    p = subprocess.run([os.path.join(COORD, "gh.sh"), "api",
                        f"{REPO}/branches/{BRANCH}"],
                       capture_output=True, text=True)
    if p.returncode == 0:
        print(f"FATAL: branch {BRANCH} already exists.", file=sys.stderr)
        sys.exit(2)
    print(f"branch {BRANCH}: free")

    # ---- 1. push via api_push.py ----
    cmd = [sys.executable, API_PUSH,
           "--repo", "mhvnsnt/Bannon", "--base", BASE, "--branch", BRANCH,
           "--manifest", manifest,
           "--message",
           ("2K26 models batch 2: 14 female refs + 5 pre-extracted "
            "(Goldust, Garcia, Eddie, HBK, Kelly)\n\n"
            "19 new textured character GLBs + wiring (223 -> 241 "
            "characters; library 474 -> 493; index 57 -> 71). Gate A0-A8 "
            "PASS 19/19; conjugation retarget verified 19/19 before "
            "posed renders."),
           "--blob-state", os.path.join(W, "push-new-blobs.jsonl"),
           "--state-file", os.path.join(W, "push-new-state.txt"),
           "--create-pr", "--pr-title", PR_TITLE,
           "--pr-body-file", os.path.join(W, "pr-new-body.md")]
    print("running api_push.py ...", flush=True)
    r = subprocess.run(cmd)
    if r.returncode != 0:
        print("FATAL: api_push.py failed.", file=sys.stderr)
        sys.exit(1)
    # read the PR number from the state file
    pr_number = None
    pr_url = None
    with open(os.path.join(W, "push-new-state.txt")) as f:
        for line in f:
            if line.startswith("PR\t"):
                parts = line.rstrip("\n").split("\t")
                pr_number = int(parts[1])
                pr_url = parts[2]
    assert pr_number, "no PR line in push-new-state.txt"
    print(f"PR #{pr_number}: {pr_url}")

    # ---- 2. verify blobs on origin (branch) ----
    br_tree = gh(f"{REPO}/branches/{BRANCH}")["commit"]["commit"]["tree"]["sha"]
    t = tree_entries(br_tree)["assets"]["sha"]
    t = tree_entries(t)["models"]["sha"]
    t = tree_entries(t)["2k26"]["sha"]
    sub2 = gh(f"{REPO}/git/trees/{t}?recursive=1")["tree"]
    live2 = {f"assets/models/2k26/{e['path']}": e["sha"]
             for e in sub2 if e["type"] == "blob"}
    # expected blob SHAs = git hash-object of the local files
    bad = 0
    for src, dest in jobs:
        want = subprocess.run(["git", "hash-object", src],
                              capture_output=True, text=True).stdout.strip()
        if dest.startswith("assets/models/2k26/"):
            got = live2.get(dest)
        else:
            got = gh(f"{REPO}/contents/{dest}?ref={BRANCH}")["sha"]
        if got != want:
            print(f"  MISMATCH on origin: {dest} (want {want[:12]}, "
                  f"got {(got or '?')[:12]})")
            bad += 1
    assert bad == 0, f"{bad} blobs mismatch on origin"
    print("all 23 blobs verified on origin (branch).")
    pr_state = gh(f"{REPO}/pulls/{pr_number}")
    print(f"PR #{pr_number}: mergeable={pr_state.get('mergeable')} "
          f"state={pr_state['state']}")
    head_commit = gh(f"{REPO}/branches/{BRANCH}")["commit"]["sha"]

    with open(os.path.join(W, "pr-new.json"), "w") as f:
        json.dump({"pr": pr_number, "head": head_sha,
                   "commit": head_commit, "branch": BRANCH,
                   "url": pr_url}, f, indent=2)
    print(f"PR #{pr_number} created.")

    if not do_merge:
        print("merge not requested (pass --merge).")
        return
    # ---- 3. merge via endpoint ----
    merged_sha = None
    for attempt in (1, 2):
        p = subprocess.run(
            [os.path.join(COORD, "gh.sh"), "api", "-X", "PUT",
             f"{REPO}/pulls/{pr_number}/merge", "--input", "-"],
            input=json.dumps({"merge_method": "merge"}),
            capture_output=True, text=True)
        if p.returncode == 0:
            res = json.loads(p.stdout)
            merged_sha = res.get("sha")
            print(f"merged: sha={merged_sha} merged={res.get('merged')}")
            break
        print(f"merge attempt {attempt} failed: {p.stdout} {p.stderr}")
        if attempt == 1:
            print("retrying once...")
            time.sleep(5)
        else:
            sys.exit(1)
    # the merged flag can false-fail ~15-25s after the ref updates — poll
    merged_at = None
    for _ in range(6):
        pr2 = gh(f"{REPO}/pulls/{pr_number}")
        if pr2.get("merged_at"):
            merged_at = pr2["merged_at"]
            break
        time.sleep(5)
    assert merged_at, f"PR #{pr_number} NOT merged!"
    print(f"PR #{pr_number} MERGED at {merged_at}")
    br2 = gh(f"{REPO}/branches/{BASE}")
    new_head = br2["commit"]["sha"]
    print(f"new {BASE} head: {new_head}")

    # ---- 4. verify all 23 blobs on origin at the NEW head ----
    t = tree_entries(br2["commit"]["commit"]["tree"]["sha"])["assets"]["sha"]
    t = tree_entries(t)["models"]["sha"]
    t = tree_entries(t)["2k26"]["sha"]
    sub3 = gh(f"{REPO}/git/trees/{t}?recursive=1")["tree"]
    live3 = {f"assets/models/2k26/{e['path']}": e["sha"]
             for e in sub3 if e["type"] == "blob"}
    bad = 0
    for src, dest in jobs:
        want = subprocess.run(["git", "hash-object", src],
                              capture_output=True, text=True).stdout.strip()
        if dest.startswith("assets/models/2k26/"):
            got = live3.get(dest)
        else:
            got = gh(f"{REPO}/contents/{dest}?ref={BASE}")["sha"]
        if got != want:
            print(f"  POST-MERGE MISMATCH: {dest}")
            bad += 1
    assert bad == 0, f"{bad} blobs mismatch after merge"
    print("all 23 blobs verified on origin after merge.")

    # ---- 5. delete the branch ----
    p = subprocess.run([os.path.join(COORD, "gh.sh"), "api", "-X", "DELETE",
                        f"{REPO}/git/refs/heads/{BRANCH}"],
                       capture_output=True, text=True)
    print(f"branch delete: rc={p.returncode}")
    with open(os.path.join(W, "pr-new.json"), "w") as f:
        json.dump({"pr": pr_number, "head": head_sha,
                   "commit": head_commit, "branch": BRANCH,
                   "url": pr_url, "merged_at": merged_at,
                   "merge_commit_sha": merged_sha,
                   "new_head": new_head,
                   "gate": "19 PASS / 0 FAIL (run 2)"}, f, indent=2)
    print(f"PR #{pr_number} MERGED ({merged_sha}); branch deleted.")


if __name__ == "__main__":
    main()
