#!/usr/bin/env python3
"""Commit 2 on muse/web-upgrade-easymoves via the Git Data API: the frame
verdicts handoff update (single file). Used because the local worktree is
compromised (another agent is actively working in it since 06:56 UTC) —
this route touches no local git state.
Usage: python3 api_push2.py <parent_sha> <file_path> <local_file> <message_file>
"""
import base64
import json
import sys
import urllib.request

REPO = "mhvnsnt/Bannon"
API = "https://api.github.com/repos/" + REPO


def load_token():
    for line in open("/home/hatch/workspace/mpersona-scaffold/.env"):
        line = line.strip()
        if line.startswith("GITHUB_PERSONAL_ACCESS_TOKEN="):
            return line.split("=", 1)[1].strip().strip('"').strip("'")
    raise SystemExit("PAT not found")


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


parent, fpath, local_file, msg_file = sys.argv[1:5]
message = open(msg_file).read()
parts = fpath.split("/")
fname = parts[-1]
dirs = parts[:-1]

base = api("GET", "/git/commits/" + parent)
tree_sha = base["tree"]["sha"]
print("parent:", parent, "tree:", tree_sha)

# Walk down to the file's directory, collecting tree SHAs.
chain = [(None, tree_sha)]  # (name, sha), root first
cur = tree_sha
for d in dirs:
    t = api("GET", "/git/trees/" + cur)
    e = next((x for x in t["tree"] if x["path"] == d), None)
    if e is None:
        raise SystemExit("dir not in tree: " + d)
    cur = e["sha"]
    chain.append((d, cur))

data = open(local_file, "rb").read()
blob = api("POST", "/git/blobs",
           {"content": base64.b64encode(data).decode(), "encoding": "base64"})
print("blob:", blob["sha"], len(data), "bytes")

# Build trees bottom-up.
new_sha = blob["sha"]
new_type = "blob"
new_name = fname
for name, sha in reversed(chain):
    item = {"path": new_name, "mode": "100644" if new_type == "blob" else "040000",
            "type": new_type, "sha": new_sha}
    t = api("POST", "/git/trees", {"base_tree": sha, "tree": [item]})
    new_sha, new_type, new_name = t["sha"], "tree", name
new_root = new_sha
print("root tree:", new_root)

commit = api("POST", "/git/commits", {
    "message": message, "tree": new_root, "parents": [parent],
    "author": {"name": "mhvnsnt", "email": "fmmg.mars@gmail.com"},
    "committer": {"name": "mhvnsnt", "email": "fmmg.mars@gmail.com"}})
print("commit:", commit["sha"])

ref = api("PATCH", "/git/refs/heads/muse/web-upgrade-easymoves",
          {"sha": commit["sha"], "force": False})
print("ref updated:", ref["ref"], "->", ref["object"]["sha"])

cmp_ = api("GET", "/compare/%s...%s" % (parent, commit["sha"]))
fnames = [f["filename"] for f in cmp_["files"]]
print("compare files:", fnames)
assert fnames == [fpath], "COMPARE MISMATCH: " + str(fnames)
print("COMPARE OK: exactly", fpath)
print("NEW_COMMIT_SHA=" + commit["sha"])
