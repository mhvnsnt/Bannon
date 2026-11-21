#!/usr/bin/env python3
"""Push the easymoves commit via the Git Data API (git-protocol push stalls:
treeless clone promisor fetch; send-pack disconnect after 300s).

Builds a commit on top of the CURRENT muse/web-upgrade head (2bf2c80e)
with the exact 35 files from local commit edee1e4. Base drift between
bcda83c and 2bf2c80e touches ONLY docs/HANDOFF_CURRENT_WORK.md (6 doc
commits), so there is no content conflict and no clobber risk.

Verification built in:
  - every created blob SHA must equal the local blob SHA (content-addressed)
  - after the ref is created, the compare API must show exactly the 35 files
Usage: python3 api_push.py <base_sha> <message_file> [--dry-run]
"""
import base64
import json
import os
import sys
import urllib.request

REPO = "mhvnsnt/Bannon"
API = "https://api.github.com/repos/" + REPO
WORKDIR = "/home/hatch/workspace/bannon-upgrade-easymoves"

FILES = ["BANNON_v150.html", "BANNON_v150.src.html",
         "assets/moves/bannon_move_library.json",
         "assets/moves/clips_available.json",
         "assets/moves/combat_clip_map.json",
         "assets/moves/fbx_move_map.json",
         "assets/moves/move_clip_map.json",
         "tools/aki/bricks/BANNON_AKI_MOVES.js",
         "tools/mocap/auto_map_moves.cjs",
         "tools/mocap/map_combat_moves.cjs",
         "tools/aki/build_easymoves_wiring.py",
         "tools/aki/easymoves_manifest.json",
         "tools/aki/inject_easymoves.py",
         "tools/aki/verify_easymoves.py",
         "docs/handoff/web-upgrade-easymoves.md"] + [
    "assets/moves/clips/AKI_%s.json" % n for n in
    ["BIG_BOOT", "CLOTHESLINE_FROM_HELL_P1", "CLOTHESLINE_P1",
     "CLOTHESLINE_P1__RECV", "DIVING_ELBOW_P1", "DOWNWARD_ELBOW",
     "ELBOW_DROP_P1", "FALLAWAY_SLAM_P1", "FALLAWAY_SLAM_P1__RECV",
     "FLYING_LARIAT_P1", "HOOK_PUNCH", "JAB", "LARIAT_P1",
     "LARIAT_P1__RECV", "RUNNING_KNEE_STRIKE_P1",
     "RUNNING_KNEE_STRIKE_P1__RECV", "STRAIGHT_PUNCH", "TIE_UP_P1",
     "TIE_UP_P1__RECV", "UPPERCUT"]]

LOCAL_BLOBS = json.load(open("/tmp/v2check/my35.json"))


def load_token():
    for line in open("/home/hatch/workspace/mpersona-scaffold/.env"):
        line = line.strip()
        if line.startswith("GITHUB_PERSONAL_ACCESS_TOKEN="):
            return line.split("=", 1)[1].strip().strip('"').strip("'")
    raise SystemExit("PAT not found in .env")


TOKEN = load_token()


def api(method, path, payload=None):
    req = urllib.request.Request(
        API + path, method=method,
        data=json.dumps(payload).encode() if payload is not None else None,
        headers={"Authorization": "Bearer " + TOKEN,
                 "Accept": "application/vnd.github+json",
                 "Content-Type": "application/json"})
    with urllib.request.urlopen(req, timeout=120) as r:
        return json.load(r)


def main():
    base_sha = sys.argv[1]
    message = open(sys.argv[2]).read()
    dry = "--dry-run" in sys.argv
    base = api("GET", "/git/commits/" + base_sha)
    base_tree = base["tree"]["sha"]
    print("base commit:", base_sha, "tree:", base_tree)

    # Fetch the trees for every directory we touch (bottom-up later).
    def get_tree(sha):
        return api("GET", "/git/trees/" + sha)

    root = get_tree(base_tree)
    entries = {e["path"]: e for e in root["tree"]}

    def subdir(parent_entries, name):
        e = parent_entries.get(name)
        if e is None:
            return None, None
        return e["sha"], get_tree(e["sha"])

    def ent_map(tree):
        return {e["path"]: e for e in tree["tree"]}

    docs_sha, docs_tree = subdir(entries, "docs")
    docs_e = ent_map(docs_tree)
    handoff_sha, handoff_tree = subdir(docs_e, "handoff")
    assets_sha, assets_tree = subdir(entries, "assets")
    assets_e = ent_map(assets_tree)
    moves_sha, moves_tree = subdir(assets_e, "moves")
    moves_e = ent_map(moves_tree)
    clips_sha, clips_tree = subdir(moves_e, "clips")
    tools_sha, tools_tree = subdir(entries, "tools")
    tools_e = ent_map(tools_tree)
    aki_sha, aki_tree = subdir(tools_e, "aki")
    aki_e = ent_map(aki_tree)
    bricks_sha, bricks_tree = subdir(aki_e, "bricks")
    mocap_sha, mocap_tree = subdir(tools_e, "mocap")
    print("dirs fetched; docs/handoff exists:", handoff_sha is not None)

    # Create blobs; verify SHAs match local content-addressed SHAs.
    blob_sha = {}
    for f in FILES:
        data = open(os.path.join(WORKDIR, f), "rb").read()
        b = api("POST", "/git/blobs", {"content": base64.b64encode(data).decode(),
                                       "encoding": "base64"})
        blob_sha[f] = b["sha"]
        if b["sha"] != LOCAL_BLOBS[f]:
            raise SystemExit("BLOB MISMATCH %s api=%s local=%s -- STOP"
                             % (f, b["sha"], LOCAL_BLOBS[f]))
    print("35/35 blobs created, SHAs match local")

    if dry:
        print("DRY RUN -- stopping before tree/commit/ref creation")
        return

    def mk_tree(base, items):
        # items: list of (path, mode, type, sha)
        t = [{"path": p, "mode": m, "type": ty, "sha": s} for p, m, ty, s in items]
        payload = {"tree": t}
        if base:
            payload["base_tree"] = base
        return api("POST", "/git/trees", payload)["sha"]

    def blob_item(f):
        name = f.rsplit("/", 1)[-1]
        return (name, "100644", "blob", blob_sha[f])

    # Bottom-up. clips <- moves <- assets; bricks <- aki; mocap; handoff <- docs.
    clips_files = [f for f in FILES if f.startswith("assets/moves/clips/")]
    new_clips = mk_tree(clips_sha, [blob_item(f) for f in clips_files])
    moves_files = [f for f in FILES if f.startswith("assets/moves/")
                   and "/" not in f[len("assets/moves/"):]]
    new_moves = mk_tree(moves_sha,
                        [blob_item(f) for f in moves_files]
                        + [("clips", "040000", "tree", new_clips)])
    new_assets = mk_tree(assets_sha, [("moves", "040000", "tree", new_moves)])
    new_bricks = mk_tree(bricks_sha, [blob_item("tools/aki/bricks/BANNON_AKI_MOVES.js")])
    aki_files = [f for f in FILES if f.startswith("tools/aki/")
                 and "/" not in f[len("tools/aki/"):]]
    new_aki = mk_tree(aki_sha, [blob_item(f) for f in aki_files]
                      + [("bricks", "040000", "tree", new_bricks)])
    mocap_files = [f for f in FILES if f.startswith("tools/mocap/")]
    new_mocap = mk_tree(mocap_sha, [blob_item(f) for f in mocap_files])
    new_tools = mk_tree(tools_sha, [("aki", "040000", "tree", new_aki),
                                    ("mocap", "040000", "tree", new_mocap)])
    new_handoff = mk_tree(handoff_sha,
                          [blob_item("docs/handoff/web-upgrade-easymoves.md")])
    new_docs = mk_tree(docs_sha, [("handoff", "040000", "tree", new_handoff)])
    new_root = mk_tree(base_tree,
                       [blob_item("BANNON_v150.html"),
                        blob_item("BANNON_v150.src.html"),
                        ("assets", "040000", "tree", new_assets),
                        ("docs", "040000", "tree", new_docs),
                        ("tools", "040000", "tree", new_tools)])
    print("root tree:", new_root)

    commit = api("POST", "/git/commits", {
        "message": message, "tree": new_root, "parents": [base_sha],
        "author": {"name": "mhvnsnt", "email": "fmmg.mars@gmail.com"},
        "committer": {"name": "mhvnsnt", "email": "fmmg.mars@gmail.com"}})
    print("commit:", commit["sha"])

    ref = api("POST", "/git/refs",
              {"ref": "refs/heads/muse/web-upgrade-easymoves",
               "sha": commit["sha"]})
    print("ref created:", ref["ref"], "->", ref["object"]["sha"])

    # Verify via compare: exactly the 35 files, no deletions.
    cmp_ = api("GET", "/compare/%s...%s?per_page=100" % (base_sha, commit["sha"]))
    fnames = sorted(f["filename"] for f in cmp_["files"])
    print("compare: %d files, +%d -%d" % (len(fnames), sum(f.get("additions", 0) for f in cmp_["files"]), sum(f.get("deletions", 0) for f in cmp_["files"])))
    print("statuses:", sorted(set(f["status"] for f in cmp_["files"])))
    if fnames != sorted(FILES):
        print("MISMATCH vs expected file list:")
        print("  extra:", [f for f in fnames if f not in FILES])
        print("  missing:", [f for f in FILES if f not in fnames])
        raise SystemExit("COMPARE MISMATCH -- inspect before opening PR")
    print("COMPARE OK: exactly the 35 files, statuses:",
          sorted(set(f["status"] for f in cmp_["files"])))
    print("NEW_COMMIT_SHA=" + commit["sha"])


main()
