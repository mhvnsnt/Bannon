#!/usr/bin/env python3
"""Push the converter-v3 commit via the Git Data API (local git is
quota-blocked in this lane's workdir: the sparse checkout died on
EDQUOT and index writes fail; the API route is the AGENTS.md-sanctioned
fallback, same pattern as the easymoves + retargetfix lanes).

Builds ONE commit on top of muse/web-upgrade-retargetfix @ 0f6ed999
with the 16 files of this lane (converter v3 + verify script +
manifest + handoff + 12 regenerated clips), then creates branch
muse/web-upgrade-converterv3 pointing at it.

Verification built in:
  - every created blob SHA must equal the locally computed git blob
    SHA (content-addressed: sha1("blob <len>\\0" + bytes))
  - after the ref is created, the compare API must show exactly the
    16 files, no deletions
Usage:
  python3 api_push_v3.py <message_file> [--dry-run] [--create-pr <pr_body_file>]
"""
import base64
import hashlib
import json
import os
import sys
import urllib.request

REPO = "mhvnsnt/Bannon"
API = "https://api.github.com/repos/" + REPO
BASE_SHA = "0f6ed9998e6b62ab2d77448e0ada494ab44215cd"
BRANCH = "muse/web-upgrade-converterv3"
WORKDIR = "/home/hatch/workspace/bannon-upgrade-converterv3"

# repo path -> local workdir path
FILES = {
    "tools/aki/aki_to_bannon.py": "aki_to_bannon_v3.py",
    "tools/aki/verify_converterv3.py": "verify_converterv3.py",
    "tools/aki/converterv3_manifest.json": "converterv3_manifest.json",
    "docs/handoff/web-upgrade-converterv3.md": "web-upgrade-converterv3.md",
}
for n in ["BACK_ELBOW", "BIG_BOOT", "CLOTHESLINE_FROM_HELL_P1",
          "CLOTHESLINE_P1", "DOWNWARD_ELBOW", "ELBOW_DROP_P1",
          "FLYING_LARIAT_P1", "LARIAT_P1", "LARIAT_P1__RECV",
          "RUNNING_KNEE_STRIKE_P1", "SPINNING_ELBOW", "STRAIGHT_PUNCH"]:
    FILES[f"assets/moves/clips/AKI_{n}.json"] = f"clips_v3/AKI_{n}.json"


def load_token():
    for line in open("/home/hatch/workspace/mpersona-scaffold/.env"):
        line = line.strip()
        if line.startswith("GITHUB_PERSONAL_ACCESS_TOKEN="):
            return line.split("=", 1)[1].strip().strip('"').strip("'")
    raise SystemExit("PAT not found in .env")


TOKEN = load_token()


def api(method, path, payload=None, ok_status=(200, 201)):
    req = urllib.request.Request(
        API + path, method=method,
        data=json.dumps(payload).encode() if payload is not None else None,
        headers={"Authorization": "Bearer " + TOKEN,
                 "Accept": "application/vnd.github+json",
                 "Content-Type": "application/json"})
    try:
        with urllib.request.urlopen(req, timeout=120) as r:
            return json.load(r)
    except urllib.error.HTTPError as e:
        body = e.read().decode(errors="replace")[:500]
        raise SystemExit(f"API {method} {path} -> HTTP {e.code}: {body}")


def git_blob_sha(data: bytes) -> str:
    h = hashlib.sha1()
    h.update(f"blob {len(data)}\0".encode())
    h.update(data)
    return h.hexdigest()


def main():
    if len(sys.argv) < 2:
        raise SystemExit("usage: api_push_v3.py <message_file> [--dry-run] [--create-pr <pr_body_file>]")
    message = open(sys.argv[1]).read()
    dry = "--dry-run" in sys.argv
    pr_body_file = None
    if "--create-pr" in sys.argv:
        pr_body_file = sys.argv[sys.argv.index("--create-pr") + 1]

    base = api("GET", "/git/commits/" + BASE_SHA)
    base_tree = base["tree"]["sha"]
    print("base commit:", BASE_SHA[:8], "tree:", base_tree[:8])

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
    handoff_sha, _ = subdir(ent_map(docs_tree), "handoff")
    assets_sha, assets_tree = subdir(entries, "assets")
    moves_sha, moves_tree = subdir(ent_map(assets_tree), "moves")
    clips_sha, _ = subdir(ent_map(moves_tree), "clips")
    tools_sha, tools_tree = subdir(entries, "tools")
    aki_sha, _ = subdir(ent_map(tools_tree), "aki")
    print("dirs fetched; handoff:", bool(handoff_sha), "clips:", bool(clips_sha),
          "aki:", bool(aki_sha))
    assert handoff_sha and clips_sha and aki_sha, "a target dir is missing at the base"

    # Create blobs; verify SHAs match locally computed git blob SHAs.
    blob_sha = {}
    for repo_path, local_rel in FILES.items():
        data = open(os.path.join(WORKDIR, local_rel), "rb").read()
        want = git_blob_sha(data)
        b = api("POST", "/git/blobs", {"content": base64.b64encode(data).decode(),
                                       "encoding": "base64"})
        blob_sha[repo_path] = b["sha"]
        if b["sha"] != want:
            raise SystemExit(f"BLOB MISMATCH {repo_path} api={b['sha']} local={want} -- STOP")
    print(f"{len(FILES)}/{len(FILES)} blobs created, SHAs match local")

    if dry:
        print("DRY RUN -- stopping before tree/commit/ref creation")
        return

    def mk_tree(base, items):
        t = [{"path": p, "mode": m, "type": ty, "sha": s} for p, m, ty, s in items]
        payload = {"tree": t}
        if base:
            payload["base_tree"] = base
        return api("POST", "/git/trees", payload)["sha"]

    def blob_item(repo_path):
        return (repo_path.rsplit("/", 1)[-1], "100644", "blob", blob_sha[repo_path])

    # Bottom-up. clips <- moves <- assets; aki <- tools; handoff <- docs.
    clips_files = [f for f in FILES if f.startswith("assets/moves/clips/")]
    new_clips = mk_tree(clips_sha, [blob_item(f) for f in clips_files])
    new_moves = mk_tree(moves_sha, [("clips", "040000", "tree", new_clips)])
    new_assets = mk_tree(assets_sha, [("moves", "040000", "tree", new_moves)])
    aki_files = [f for f in FILES if f.startswith("tools/aki/")]
    new_aki = mk_tree(aki_sha, [blob_item(f) for f in aki_files])
    new_tools = mk_tree(tools_sha, [("aki", "040000", "tree", new_aki)])
    new_handoff = mk_tree(handoff_sha,
                          [blob_item("docs/handoff/web-upgrade-converterv3.md")])
    new_docs = mk_tree(docs_sha, [("handoff", "040000", "tree", new_handoff)])
    new_root = mk_tree(base_tree,
                       [("assets", "040000", "tree", new_assets),
                        ("docs", "040000", "tree", new_docs),
                        ("tools", "040000", "tree", new_tools)])
    print("root tree:", new_root[:8])

    commit = api("POST", "/git/commits", {
        "message": message, "tree": new_root, "parents": [BASE_SHA],
        "author": {"name": "mhvnsnt", "email": "fmmg.mars@gmail.com"},
        "committer": {"name": "mhvnsnt", "email": "fmmg.mars@gmail.com"}})
    print("commit:", commit["sha"])

    # Create the branch ref (PATCH if it already exists).
    try:
        api("GET", "/git/ref/heads/" + BRANCH)
        ref_exists = True
    except SystemExit as e:
        if "HTTP 404" in str(e):
            ref_exists = False
        else:
            raise
    if ref_exists:
        ref = api("PATCH", "/git/refs/heads/" + BRANCH,
                  {"sha": commit["sha"], "force": False})
        print("ref updated:", ref["ref"], "->", ref["object"]["sha"][:8])
    else:
        ref = api("POST", "/git/refs",
                  {"ref": "refs/heads/" + BRANCH, "sha": commit["sha"]})
        print("ref created:", ref["ref"], "->", ref["object"]["sha"][:8])

    # Verify via compare: exactly the 16 files, no deletions.
    cmp_ = api("GET", "/compare/%s...%s?per_page=100" % (BASE_SHA, commit["sha"]))
    fnames = sorted(f["filename"] for f in cmp_["files"])
    print("compare: %d files, +%d -%d" % (len(fnames),
          sum(f.get("additions", 0) for f in cmp_["files"]),
          sum(f.get("deletions", 0) for f in cmp_["files"])))
    print("statuses:", sorted(set(f["status"] for f in cmp_["files"])))
    if fnames != sorted(FILES):
        print("MISMATCH vs expected file list:")
        print("  extra:", [f for f in fnames if f not in FILES])
        print("  missing:", [f for f in FILES if f not in fnames])
        raise SystemExit("COMPARE MISMATCH -- inspect before opening PR")
    if "removed" in set(f["status"] for f in cmp_["files"]):
        raise SystemExit("COMPARE SHOWS DELETIONS -- STOP")
    print("COMPARE OK: exactly the 16 files, no deletions")
    print("NEW_COMMIT_SHA=" + commit["sha"])

    if pr_body_file:
        body = open(pr_body_file).read()
        pr = api("POST", "/pulls", {
            "title": "Converter v3 (yaw-capable): fix the torso folds, regenerate 12 clips",
            "head": BRANCH, "base": "muse/web-upgrade", "body": body})
        print("PR:", pr["html_url"], "number:", pr["number"])


main()
