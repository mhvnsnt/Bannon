#!/usr/bin/env python3
"""Second commit on the handoff-docs PR branch: Mars's ~10:11-10:14 orders
(Raja/NOAH swap, John Ford fix, in-game defects, era-attires program done).
Data API only; fast-forward update of our own branch ref, no force."""
import base64
import json
import os
import sys
import urllib.request

REPO = "mhvnsnt/Bannon"
BRANCH = "muse/handoff-docs-2026-11-22"
DOC_DIR = os.path.expanduser("~/workspace/bannon-handoff-docs/docs/handoff")
FILES = ["01-state-of-the-game.md", "02-workstreams.md", "05-pickup-guide.md"]

TOKEN = None
with open(os.path.expanduser("~/workspace/mpersona-scaffold/.env")) as f:
    for line in f:
        line = line.strip()
        if line.startswith("GITHUB_PERSONAL_ACCESS_TOKEN="):
            TOKEN = line.split("=", 1)[1].strip().strip('"').strip("'")


def api(method, path, body=None):
    req = urllib.request.Request(
        "https://api.github.com" + path,
        method=method,
        data=json.dumps(body).encode() if body is not None else None,
        headers={"Authorization": "Bearer " + TOKEN,
                 "Accept": "application/vnd.github+json",
                 "X-GitHub-Api-Version": "2022-11-28",
                 "Content-Type": "application/json",
                 "User-Agent": "bannon-handoff-docs-lane"},
    )
    with urllib.request.urlopen(req) as resp:
        return json.loads(resp.read().decode())


def main():
    ref = api("GET", f"/repos/{REPO}/git/ref/heads/{BRANCH}")
    head_sha = ref["object"]["sha"]
    head_commit = api("GET", f"/repos/{REPO}/git/commits/{head_sha}")
    base_tree = head_commit["tree"]["sha"]
    print(f"branch head: {head_sha[:8]} tree: {base_tree[:8]}")

    blobs = {}
    for name in FILES:
        with open(os.path.join(DOC_DIR, name), "rb") as f:
            content = base64.b64encode(f.read()).decode()
        blob = api("POST", f"/repos/{REPO}/git/blobs",
                   {"content": content, "encoding": "base64"})
        blobs[name] = blob["sha"]
        print(f"blob {name}: {blob['sha'][:8]}")

    tree = api("POST", f"/repos/{REPO}/git/trees", {
        "base_tree": base_tree,
        "tree": [{"path": f"docs/handoff/{n}", "mode": "100644",
                  "type": "blob", "sha": blobs[n]} for n in FILES],
    })
    print(f"tree: {tree['sha'][:8]}")

    commit = api("POST", f"/repos/{REPO}/git/commits", {
        "message": ("Handoff docs: add Mars's ~10:11-10:14 orders (Raja/NOAH swap, "
                    "John Ford fix, in-game defects, era-attires done)"),
        "tree": tree["sha"],
        "parents": [head_sha],
    })
    print(f"commit: {commit['sha'][:8]}")

    api("PATCH", f"/repos/{REPO}/git/refs/heads/{BRANCH}",
        {"sha": commit["sha"], "force": False})
    print(f"branch {BRANCH} updated (fast-forward)")

    ok = True
    for name in FILES:
        got = api("GET", f"/repos/{REPO}/git/blobs/{blobs[name]}")
        match = got["sha"] == blobs[name]
        ok = ok and match
        print(f"verify {name}: {'OK' if match else 'MISMATCH'}")
    print("ALL VERIFIED" if ok else "VERIFICATION FAILED")
    return 0 if ok else 1


if __name__ == "__main__":
    sys.exit(main())
