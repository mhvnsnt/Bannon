#!/usr/bin/env python3
"""Push the era-attires pipeline doc via the Git Data API (no local clone).

Single pure-add file: docs/models/era-attires-pipeline.md -> branch
muse/era-attires-pipeline-doc. A pure add cannot revert other lanes' work,
so no base-guard abort — the base SHA is recorded in push_result.json.
The PR itself is created afterwards with gh api.
"""
import base64
import json
import os
import re
import urllib.request

WORK = os.path.dirname(os.path.abspath(__file__))
BRANCH = "muse/era-attires-pipeline-doc"
BASE_BRANCH = "muse/web-upgrade"
FILES = [
    ("docs/models/era-attires-pipeline.md",
     os.path.join(WORK, "era-attires-pipeline.md")),
]
COMMIT_MSG = """Docs: era-attires-on-modern-models pipeline

Mars's rule (2026-11-22): old-era looks get applied onto the newest model
as alternate attires. This doc records the pipeline proven by the three
test cases (Nakamura PR #342, Vader PR #331, Black Tiger PR #339) so the
next lane can run the same play for any wrestler: newest-model sourcing,
era-look sourcing (KoC2 glb_fullcolor only; VPW2 when the wrestler is not
in KoC2), the three proven transfer methods (node-hide + retexture, part
graft + texture paint, hair trim + recolor) with the technique notes each
lane paid for (scalp-cap cut, YOBJ winding fix, drawn-graphics labeling,
UV-compatibility rule), the honest renderer rule, gates, hand-splice
wiring, and the re-base rule for when a newer model lands.
"""


def load_token():
    env_path = os.path.expanduser("~/workspace/mpersona-scaffold/.env")
    with open(env_path) as f:
        for line in f:
            m = re.match(r"GITHUB_PERSONAL_ACCESS_TOKEN=(.+)", line.strip())
            if m:
                return m.group(1).strip().strip('"').strip("'")
    raise SystemExit("GITHUB_PERSONAL_ACCESS_TOKEN not found in .env")


TOKEN = load_token()


def api(path, data=None, method="GET"):
    payload = json.dumps(data).encode() if data is not None else None
    req = urllib.request.Request(
        "https://api.github.com" + path, data=payload,
        headers={"Authorization": "Bearer " + TOKEN,
                 "Accept": "application/vnd.github+json",
                 "Content-Type": "application/json",
                 "User-Agent": "muse-era-attires-pipeline-doc"},
        method=method)
    with urllib.request.urlopen(req, timeout=600) as resp:
        return json.load(resp)


def main():
    for rp, lp in FILES:
        assert os.path.exists(lp), f"missing: {lp}"
    head = api(f"/repos/mhvnsnt/Bannon/branches/{BASE_BRANCH}")
    base_sha = head["commit"]["sha"]
    tree_sha = head["commit"]["commit"]["tree"]["sha"]
    print(f"base {BASE_BRANCH}: {base_sha}")
    entries = []
    blob_state = []
    for rp, lp in FILES:
        with open(lp, "rb") as f:
            raw = f.read()
        blob = api("/repos/mhvnsnt/Bannon/git/blobs",
                   {"content": base64.b64encode(raw).decode(),
                    "encoding": "base64"}, method="POST")
        entries.append({"path": rp, "mode": "100644", "type": "blob",
                        "sha": blob["sha"]})
        blob_state.append({"dest": rp, "sha": blob["sha"]})
        print(f"  blob {rp} ({len(raw)} bytes -> {blob['sha']})")
    tree = api("/repos/mhvnsnt/Bannon/git/trees",
               {"base_tree": tree_sha, "tree": entries}, method="POST")
    print(f"tree {tree['sha']}")
    commit = api("/repos/mhvnsnt/Bannon/git/commits",
                 {"message": COMMIT_MSG, "tree": tree["sha"],
                  "parents": [base_sha]}, method="POST")
    print(f"commit {commit['sha']}")
    api("/repos/mhvnsnt/Bannon/git/refs",
        {"ref": f"refs/heads/{BRANCH}", "sha": commit["sha"]},
        method="POST")
    print(f"branch {BRANCH} created at {commit['sha']}")
    with open(os.path.join(WORK, "push_result.json"), "w") as f:
        json.dump({"branch": BRANCH, "base_sha": base_sha,
                   "commit": commit["sha"], "tree": tree["sha"],
                   "blobs": blob_state}, f, indent=2)
    print("API PUSH DONE")


if __name__ == "__main__":
    main()
