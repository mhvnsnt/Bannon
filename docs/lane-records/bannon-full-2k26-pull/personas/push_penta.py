#!/usr/bin/env python3
"""Push the Penta '26 + persona survey PR via the Git Data API.

Branch muse/personas-penta26 vs muse/web-upgrade (head fetched live).
1 NEW GLB (base64 blob) + 3 edited files (model_sources.json, both
engine files) + 2 NEW docs.

#309 LESSON: the base moves fast. This script re-verifies the three
edited files' blob SHAs against the ones the wiring was built on
(b91f33bf-era) immediately before pushing, and ABORTS if any changed —
rebuild wiring on the new head instead of silently reverting.
"""
import base64
import hashlib
import json
import time
import urllib.request
import urllib.error

REPO = "mhvnsnt/Bannon"
BRANCH = "muse/personas-penta26"
BASE_BRANCH = "muse/web-upgrade"
API = "https://api.github.com"
W = "/home/hatch/workspace/bannon-full-2k26-pull/personas"

# blob SHAs the wiring was built against (head b91f33bf, 2026-11-22T15:01:47Z)
EXPECTED_BASE_BLOBS = {
    "BANNON_v150.html": "1d351ad5d872413888d5059c5bb0e0031ea37dec",
    "BANNON_v150.src.html": "932907dacb69d9380a63842bacabe8dc21e0c66d",
    "src/data/model_sources.json": "fefbe145e6de5218c265748b28fc0108ed4b4c73",
}

# (repo path, local path, encoding)
FILES = [
    ("assets/models/2k26/penta/penta_26.glb",
     f"{W}/converted-textured/penta_26.glb", "base64"),
    ("src/data/model_sources.json",
     f"{W}/out/model_sources.json", "utf-8"),
    ("BANNON_v150.html", f"{W}/out/BANNON_v150.html", "utf-8"),
    ("BANNON_v150.src.html", f"{W}/out/BANNON_v150.src.html", "utf-8"),
    ("docs/models/penta-26.md", f"{W}/out/penta-26.md", "utf-8"),
    ("docs/2K26-PERSONA-SURVEY.md",
     f"{W}/out/2K26-PERSONA-SURVEY.md", "utf-8"),
]

COMMIT_MESSAGE = """Penta '26 (thirteen) as The Matador's third attire + v1.06 persona survey

Lane (i) PERSONAS (full 2K26 pull).

Penta '26: thirteen's free public 2K26 mod (PWM id 14379), red gear +
black jacket — Persona Card Pack content (Penta WM41 is the pack's
premium persona). FIXED converter only (PR #330), 175-joint rig, 18
meshes / 47,317 verts / 82,998 tris. Verified NOT a duplicate of the
repo default (wave 3b LU-era Pentagon Jr.: 17 meshes / 35,852 verts /
61,642 tris, kneepads, no jacket/wristbands). Gates A0-A10 PASS on both
harnesses; front + real-2K26-idle renders look-checked PASS. Wired as
PENTAGON_JR ring2 ('26) by structural splice; LU-era default stays
(the '26 is +35% tris — default promotion is a canon call, flagged in
the PR body, not taken).

Survey: all 40 persona groups / 102 charIds in v1.06 joined against
the 7 catalogued CAK catalogs — 99 Tier 4-gated, 3 already landed, 0
new persona models convertible from official v1.06 files. The Hardys
have no charId in v1.06 at all (Season 4 DLC, Jul 22 2026, post-v1.06);
DODI v1.06 does not unblock them."""


def get_token():
    with open("/home/hatch/workspace/mpersona-scaffold/.env") as f:
        for line in f:
            if line.startswith("GITHUB_PERSONAL_ACCESS_TOKEN="):
                return line.split("=", 1)[1].strip().strip("\"'").strip()
    raise SystemExit("TOKEN MISSING")


TOKEN = get_token()


def api(method, path, payload=None, retries=2):
    url = API + path
    data = json.dumps(payload).encode("utf-8") if payload is not None else None
    for attempt in range(retries + 1):
        req = urllib.request.Request(url, data=data, method=method)
        req.add_header("Authorization", "Bearer " + TOKEN)
        req.add_header("Accept", "application/vnd.github+json")
        if data is not None:
            req.add_header("Content-Type", "application/json")
        try:
            with urllib.request.urlopen(req, timeout=180) as r:
                return json.loads(r.read().decode("utf-8"))
        except urllib.error.HTTPError as e:
            body = e.read().decode("utf-8", "replace")
            if e.code in (408, 502, 503) and attempt < retries:
                print(f"  transient HTTP {e.code} on {method} {path}, retrying...")
                time.sleep(5)
                continue
            raise SystemExit(f"HTTP {e.code} on {method} {path}: {body[:500]}")


def git_blob_sha(content_bytes):
    h = hashlib.sha1()
    h.update(f"blob {len(content_bytes)}\0".encode("ascii"))
    h.update(content_bytes)
    return h.hexdigest()


def main():
    base_branch = api("GET", f"/repos/{REPO}/branches/{BASE_BRANCH}")
    base_sha = base_branch["commit"]["sha"]
    print(f"base {BASE_BRANCH} head {base_sha}")

    # #309 lesson: re-verify the edited files' base SHAs right now.
    for path, exp in EXPECTED_BASE_BLOBS.items():
        cur = api("GET", f"/repos/{REPO}/contents/{path}?ref={BASE_BRANCH}")
        assert cur["sha"] == exp, (
            f"BASE MOVED for {path}: {cur['sha']} vs build-time {exp} — "
            "ABORTING, rebuild wiring on the new head")
        print(f"  base blob OK {path} {exp[:8]}")

    base = api("GET", f"/repos/{REPO}/git/commits/{base_sha}")
    base_tree = base["tree"]["sha"]
    print(f"base commit {base_sha[:8]} tree {base_tree[:8]}")

    entries = []
    expected = {}
    for repo_path, local, enc in FILES:
        content = open(local, "rb").read()
        exp = git_blob_sha(content)
        expected[repo_path] = exp
        if enc == "base64":
            payload = {"content": base64.b64encode(content).decode("ascii"),
                       "encoding": "base64"}
        else:
            payload = {"content": content.decode("utf-8"), "encoding": "utf-8"}
        blob = api("POST", f"/repos/{REPO}/git/blobs", payload)
        assert blob["sha"] == exp, (
            f"blob SHA mismatch for {repo_path}: api {blob['sha']} vs local {exp}")
        entries.append({"path": repo_path, "mode": "100644",
                        "type": "blob", "sha": blob["sha"]})
        print(f"  blob {repo_path} {blob['sha'][:8]} ({len(content)} B) VERIFIED")

    tree = api("POST", f"/repos/{REPO}/git/trees",
               {"base_tree": base_tree, "tree": entries})
    print(f"tree {tree['sha']}")

    commit = api("POST", f"/repos/{REPO}/git/commits",
                 {"message": COMMIT_MESSAGE, "tree": tree["sha"],
                  "parents": [base_sha]})
    print(f"commit {commit['sha']}")

    ref = api("POST", f"/repos/{REPO}/git/refs",
              {"ref": f"refs/heads/{BRANCH}", "sha": commit["sha"]})
    print(f"ref {ref['ref']} -> {ref['object']['sha'][:8]}")

    br = api("GET", f"/repos/{REPO}/branches/{BRANCH}")
    assert br["commit"]["sha"] == commit["sha"], "branch head mismatch"
    br_commit = api("GET", f"/repos/{REPO}/git/commits/{commit['sha']}")
    assert br_commit["tree"]["sha"] == tree["sha"], "branch tree SHA mismatch"
    print(f"branch tree SHA matches created tree: {tree['sha'][:8]}")
    rtree = api("GET", f"/repos/{REPO}/git/trees/{BRANCH}?recursive=1")
    by_path = {t["path"]: t["sha"] for t in rtree["tree"]}
    for repo_path, exp in expected.items():
        assert by_path.get(repo_path) == exp, (
            f"origin blob mismatch for {repo_path}: "
            f"{by_path.get(repo_path)} vs {exp}")
    print(f"all {len(FILES)} blobs verified on origin via recursive tree API")

    body = open(f"{W}/pr-body.md", encoding="utf-8").read()
    pr = api("POST", f"/repos/{REPO}/pulls",
             {"title": "Penta '26 (thirteen) as The Matador's third attire + v1.06 persona survey",
              "head": BRANCH, "base": BASE_BRANCH, "body": body})
    print(f"PR #{pr['number']}: {pr['html_url']}")
    print(f"  state={pr['state']} mergeable={pr.get('mergeable')} "
          f"mergeable_state={pr.get('mergeable_state')} head={pr['head']['sha'][:8]}")
    print(f"  additions={pr.get('additions')} deletions={pr.get('deletions')} "
          f"changed_files={pr.get('changed_files')}")

    with open(f"{W}/PUSH_RECORD.json", "w", encoding="utf-8") as f:
        json.dump({"branch": BRANCH, "base": BASE_BRANCH, "base_sha": base_sha,
                   "tree_sha": tree["sha"], "commit_sha": commit["sha"],
                   "pr_number": pr["number"], "pr_url": pr["html_url"],
                   "mergeable": pr.get("mergeable"),
                   "mergeable_state": pr.get("mergeable_state"),
                   "files": [e["path"] for e in entries]}, f, indent=1)
    print("record written to PUSH_RECORD.json")


if __name__ == "__main__":
    main()
