#!/usr/bin/env python3
"""Lane (b) MODELS — push the TEXTURED 2K26 character GLBs PR via the Git
Data API (80 textured GLBs + updated index.json).

Steps (push_pr.py pattern):
  0. Re-verify head SHA + all 81 base file SHAs IMMEDIATELY before pushing
     (the #309 lesson). Base SHAs are fetched by walking the head tree
     down to assets/models/2k26/ (4 API calls) and compared against the
     expected SHAs recorded by build_textured_index.py (+ the head
     index.json blob SHA, fetched live at build time).
  1. Create blobs for the 81 files (base64). Largest ~7.7 MB — well under
     the ~25 MB blob limit.
  2. Create a tree (base_tree + 81 entries).
  3. Create a commit (single parent = head).
  4. Create branch ref muse/2k26-textured-models -> commit.
  5. Create the PR vs muse/web-upgrade.
  6. Verify the blobs on origin (branch tree SHAs == local blob SHAs).
  7. (with --merge) Merge via PUT /pulls/N/merge, retry once on 502.

Usage: push_textured.py [--merge]
Requires: out/index.json + out/expected_base_shas.json from
build_textured_index.py, textured-glb/ complete (80 files).
"""
import base64
import glob
import json
import os
import subprocess
import sys

W = os.path.dirname(os.path.abspath(__file__))
COORD = os.path.expanduser("~/workspace/bannon-merge-coordinator")
REPO = "repos/mhvnsnt/Bannon"
BRANCH = "muse/2k26-textured-models"
BASE = "muse/web-upgrade"
TEXDIR = os.path.join(W, "textured-glb")
INDEX_OUT = os.path.join(W, "out", "index.json")
INDEX_PATH = "assets/models/2k26/index.json"

PR_TITLE = "2K26 models: texture all 80 stock character GLBs (real .tex colour)"
PR_BODY = """Textured GLBs (lane (b) MODELS, full 2K26 pull program): all 80 stock
2K26 character GLBs now embed their REAL colour textures from the
bakedfile01/03 CAKs — the repo's "UN textured" state is over for
characters (arena GLBs still untextured — lane (e)).

What changed:
- 80 GLBs replaced in place (same paths): 203 MB -> ~263 MB total.
  Textures: real 2K26 .tex colour maps (raw BC blocks wrapped with a
  DX10 header via dds_wrap.py, embedded as JPEG q88 / PNG by
  texture_stock.py, the stock adaptation of the repo wave-3g
  texture_glbs.py). Shared referee outfits from
  Characters/_Shared/Textures/ (ref_m_*/ref_f_*, Raw 2025 shirts);
  generic refs' outfits from their npc_color atlas; ula fala from the
  shared ula_color.
- assets/models/2k26/index.json: per-attire bytes/md5/gate refreshed,
  _provenance.textures updated, _totals.bytes refreshed. Also fixes 2
  stale bytes/md5 entries (cody_rhodes + cm_punk default_attire — the
  index values never matched the repo blobs).

Verification:
- Wrap table validated by decode + eye-check on all 22 size classes
  (4 corrected from chain-arithmetic first guesses; coherent decodes:
  Punk's Chicago-flag shoes, Cody's brown suit shoes, Booker's jacket,
  CM Punk's head, the referee striped shirt).
- Texture run: 80/80 OK, 0 grey meshes (113 grey in the first run, all
  resolved via the _Shared textures + body->npc alias + named-ref
  overrides + flat blacks for the collar/socks).
- Gate A0-A8 PASS on all 80 (verify-gate-stock-report.json) — incl. A2
  UV orientation, A3 texture assignment (embedded textures match the
  source DDS pixel-for-pixel), A7/A8 skinning.
- Renders: front + 3/4 idle renders (REAL 2K26 idle frame, never the fake
  Euler pose) run as a spot check on the textured set and eye-checked —
  textured, full outfits, no grey clay. Full 71-model render set runs
  alongside and is spot-checked the same way.

Follow-ups (not this PR): the 14 female-referee .mcds in bf01 (260_F_*/
261_F_2_*) were never pulled — staged, flagged to the coordinator;
normal maps (_nrm) not wired yet (follow-up pass).
"""


def gh(*args, input_json=None):
    cmd = [os.path.join(COORD, "gh.sh"), "api"] + list(args)
    if input_json is not None:
        cmd += ["--input", "-"]
    p = subprocess.run(
        cmd,
        input=json.dumps(input_json) if input_json is not None else None,
        capture_output=True, text=True)
    if p.returncode != 0:
        print(f"GH FAILED: {' '.join(cmd)}\n{p.stdout}\n{p.stderr}",
              file=sys.stderr)
        sys.exit(1)
    return json.loads(p.stdout) if p.stdout.strip() else {}


def tree_entries(sha):
    return {e["path"]: e for e in gh(f"{REPO}/git/trees/{sha}")["tree"]}


def main():
    do_merge = "--merge" in sys.argv
    files = sorted(glob.glob(os.path.join(TEXDIR, "**", "*.glb"),
                             recursive=True))
    assert len(files) == 80, f"expected 80 textured GLBs, found {len(files)}"
    assert os.path.exists(INDEX_OUT), "out/index.json missing — run build_textured_index.py"
    expected = json.load(open(os.path.join(W, "out", "expected_base_shas.json")))
    assert len(expected) == 80

    # ---- 0. re-verify head + base file SHAs ----
    br = gh(f"{REPO}/branches/{BASE}")
    head_sha = br["commit"]["sha"]
    head_tree = br["commit"]["commit"]["tree"]["sha"]
    print(f"head: {head_sha}")
    # walk down to assets/models/2k26/ and fetch its recursive tree
    t = tree_entries(head_tree)["assets"]["sha"]
    t = tree_entries(t)["models"]["sha"]
    t = tree_entries(t)["2k26"]["sha"]
    sub = gh(f"{REPO}/git/trees/{t}?recursive=1")["tree"]
    live = {f"assets/models/2k26/{e['path']}": e["sha"]
            for e in sub if e["type"] == "blob"}
    print(f"live 2k26 subtree: {len(live)} blobs")
    moved = []
    for path, exp in expected.items():
        got = live.get(path)
        if got != exp:
            moved.append((path, exp[:12] if exp else None,
                          got[:12] if got else None))
    # index.json base SHA: compare against the head/index.json blob
    # (fetched at build time — stored next to the expected SHAs).
    idx_head_sha = json.load(open(os.path.join(W, "out", "index_base_sha.json")))["sha"]
    if live.get(INDEX_PATH) != idx_head_sha:
        moved.append((INDEX_PATH, idx_head_sha[:12],
                      (live.get(INDEX_PATH) or "?")[:12]))
    if moved:
        print("FATAL: base moved for these files — rebuild on the new "
              "head before pushing (#309 lesson):", file=sys.stderr)
        for path, exp, got in moved:
            print(f"  {path}: expected {exp}, live {got}", file=sys.stderr)
        sys.exit(2)
    print("all 81 base SHAs match head.")
    p = subprocess.run([os.path.join(COORD, "gh.sh"), "api",
                        f"{REPO}/branches/{BRANCH}"],
                       capture_output=True, text=True)
    if p.returncode == 0:
        print(f"FATAL: branch {BRANCH} already exists.", file=sys.stderr)
        sys.exit(2)
    print(f"branch {BRANCH}: free")

    # ---- 1. blobs ----
    entries = []
    jobs = [(f"assets/models/2k26/{os.path.relpath(f, TEXDIR)}", f)
            for f in files]
    jobs.append((INDEX_PATH, INDEX_OUT))
    for path, local in jobs:
        with open(local, "rb") as f:
            data = f.read()
        blob = gh(f"{REPO}/git/blobs", input_json={
            "content": base64.b64encode(data).decode(), "encoding": "base64"})
        entries.append({"path": path, "sha": blob["sha"], "mode": "100644",
                        "type": "blob"})
        if len(entries) % 20 == 0:
            print(f"  ...{len(entries)} blobs")
    print(f"81 blobs created")

    # ---- 2. tree ----
    tree = gh(f"{REPO}/git/trees",
              input_json={"base_tree": head_tree, "tree": entries})
    print(f"tree: {tree['sha']}")

    # ---- 3. commit ----
    commit = gh(f"{REPO}/git/commits", input_json={
        "message": ("2K26 models: texture all 80 stock character GLBs "
                    "(real .tex colour)\n\n"
                    "Embeds the real 2K26 .tex colour textures (bf01/bf03) "
                    "into all 80 stock character GLBs; index.json bytes/md5/"
                    "gate refreshed (+ 2 stale entries fixed). Gate A0-A8 "
                    "PASS. Arena GLBs still untextured (lane (e))."),
        "tree": tree["sha"],
        "parents": [head_sha],
    })
    print(f"commit: {commit['sha']}")

    # ---- 4. branch ref ----
    gh(f"{REPO}/git/refs", input_json={
        "ref": f"refs/heads/{BRANCH}", "sha": commit["sha"]})
    print(f"branch {BRANCH} -> {commit['sha']}")

    # ---- 5. PR ----
    pr = gh(f"{REPO}/pulls", input_json={
        "title": PR_TITLE, "head": BRANCH, "base": BASE, "body": PR_BODY})
    pr_number = pr["number"]
    print(f"PR #{pr_number}: {pr['html_url']}")

    # ---- 6. verify blobs on origin ----
    br_tree = gh(f"{REPO}/branches/{BRANCH}")["commit"]["commit"]["tree"]["sha"]
    t = tree_entries(br_tree)["assets"]["sha"]
    t = tree_entries(t)["models"]["sha"]
    t = tree_entries(t)["2k26"]["sha"]
    sub2 = gh(f"{REPO}/git/trees/{t}?recursive=1")["tree"]
    live2 = {f"assets/models/2k26/{e['path']}": e["sha"]
             for e in sub2 if e["type"] == "blob"}
    bad = 0
    for e in entries:
        if live2.get(e["path"]) != e["sha"]:
            print(f"  MISMATCH on origin: {e['path']}")
            bad += 1
    assert bad == 0, f"{bad} blobs mismatch on origin"
    print("all 81 blobs verified on origin.")
    pr_state = gh(f"{REPO}/pulls/{pr_number}")
    print(f"PR #{pr_number}: mergeable={pr_state.get('mergeable')} "
          f"state={pr_state['state']}")

    with open(os.path.join(W, "pr-textured.json"), "w") as f:
        json.dump({"pr": pr_number, "head": head_sha,
                   "commit": commit["sha"], "branch": BRANCH,
                   "url": pr["html_url"]}, f, indent=2)
    print(f"PR #{pr_number} created.")

    if not do_merge:
        print("merge not requested (pass --merge).")
        return
    # ---- 7. merge via endpoint ----
    import time
    for attempt in (1, 2):
        p = subprocess.run(
            [os.path.join(COORD, "gh.sh"), "api", "-X", "PUT",
             f"{REPO}/pulls/{pr_number}/merge", "--input", "-"],
            input=json.dumps({"merge_method": "merge"}),
            capture_output=True, text=True)
        if p.returncode == 0:
            res = json.loads(p.stdout)
            print(f"merged: sha={res.get('sha')} merged={res.get('merged')}")
            break
        print(f"merge attempt {attempt} failed: {p.stdout} {p.stderr}")
        if attempt == 1:
            print("retrying once...")
            time.sleep(5)
        else:
            sys.exit(1)
    br2 = gh(f"{REPO}/branches/{BASE}")
    print(f"new {BASE} head: {br2['commit']['sha']}")
    pr2 = gh(f"{REPO}/pulls/{pr_number}")
    assert pr2["merged_at"] is not None, f"PR #{pr_number} NOT merged!"
    print(f"PR #{pr_number} MERGED at {pr2['merged_at']}")


if __name__ == "__main__":
    main()
