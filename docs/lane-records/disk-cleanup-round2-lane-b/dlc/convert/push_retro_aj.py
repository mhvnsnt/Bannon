#!/usr/bin/env python3
"""Push the retro AJ Styles conversion PR via the Git Data API.

Branch muse/dlc-retro-aj vs muse/web-upgrade (head fetched live).
4 NEW GLBs (base64 blobs) + 3 edited files (model_sources.json, both
engine files) + 1 NEW docs report.
NO-SPARSE-COMMIT: tree built on the base tree SHA; blob SHAs verified
locally (git blob hash) and on origin (via the recursive tree API — the
contents API caps at 1MB and the engine files are 5.7MB) before the PR
is opened.
"""
import base64
import hashlib
import json
import time
import urllib.request
import urllib.error

REPO = "mhvnsnt/Bannon"
BRANCH = "muse/dlc-retro-aj"
BASE_BRANCH = "muse/web-upgrade"
API = "https://api.github.com"
W = "/home/hatch/workspace/bannon-dlc-personas"

# (repo path, local path, encoding)
FILES = [
    ("assets/models/2k26/aj_styles/aj_styles_june_02.glb",
     f"{W}/convert/converted-textured/aj_styles_june_02.glb", "base64"),
    ("assets/models/2k26/aj_styles/aj_styles_nov_02.glb",
     f"{W}/convert/converted-textured/aj_styles_nov_02.glb", "base64"),
    ("assets/models/2k26/aj_styles/aj_styles_unbreakable_05.glb",
     f"{W}/convert/converted-textured/aj_styles_unbreakable_05.glb", "base64"),
    ("assets/models/2k26/aj_styles/aj_styles_bfg_05.glb",
     f"{W}/convert/converted-textured/aj_styles_bfg_05.glb", "base64"),
    ("src/data/model_sources.json",
     f"{W}/wire/repo/src/data/model_sources.json", "utf-8"),
    ("BANNON_v150.html", f"{W}/wire/repo/BANNON_v150.html", "utf-8"),
    ("BANNON_v150.src.html", f"{W}/wire/repo/BANNON_v150.src.html", "utf-8"),
    ("docs/models/retro-aj-styles.md",
     f"{W}/convert/RETRO_AJ_REPORT.md", "utf-8"),
]

COMMIT_MESSAGE = """Retro AJ Styles — Chep '02-'23 pack, June '02 is the new default

Mars 2026-11-21 ~19:38 (DLC/persona lane): retro AJ Styles + retro Jeff
Hardy (~2000) + every other persona. Jeff is PR #262; this is AJ.

Chep's AJ STYLES '02-'23 (2K23, PWM id 11012, free public file), 4
TNA-era attires converted with the FIXED converter only (PR #264: ZYX +
pal guard + top-4 parent-redistribution + BONE-variant detection), 199
joints each. Gates 4/4 PASS on both harnesses; front + posed renders
look-checked PASS against the modder's in-game reference JPGs.

Wiring: June '02 is the NEW DEFAULT for The Phenom (AJ_STYLES); the
Sept 2025 placeholder drops to the legacy later attire. Nov '02 /
Unbreakable '05 / Bound For Glory '05 as alts. target_height 1.988 ->
1.960 (measured from the June '02 GLB).

ObjectN meshes mapped to textures by bbox region + reference JPGs
(elbow pads, wristbands, necklace, boots + shin guards on the shoes
atlas, hood -> jacket, tops -> body). June '02's elbow-pad + necklace
meshes removed from the GLB — the game hides them for that attire
(modder's screenshot shows bare arms, no necklace); recorded in the
conversion index, gate honors it.

Diff verified: 0 dropped library URLs, 4 new AJ URLs,
CHAR_TARGET_HEIGHT change is AJ_STYLES only."""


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
    # Verify blobs on origin via the recursive tree API (contents API caps
    # at 1MB; the engine files are 5.7MB).
    rtree = api("GET", f"/repos/{REPO}/git/trees/{BRANCH}?recursive=1")
    by_path = {t["path"]: t["sha"] for t in rtree["tree"]}
    for repo_path, exp in expected.items():
        assert by_path.get(repo_path) == exp, (
            f"origin blob mismatch for {repo_path}: "
            f"{by_path.get(repo_path)} vs {exp}")
    print(f"all {len(FILES)} blobs verified on origin via recursive tree API")

    body = open(f"{W}/convert/pr-body.md", encoding="utf-8").read()
    pr = api("POST", f"/repos/{REPO}/pulls",
             {"title": "Retro AJ Styles — Chep '02-'23 pack, June '02 is the new default",
              "head": BRANCH, "base": BASE_BRANCH, "body": body})
    print(f"PR #{pr['number']}: {pr['html_url']}")
    print(f"  state={pr['state']} mergeable={pr.get('mergeable')} "
          f"mergeable_state={pr.get('mergeable_state')} head={pr['head']['sha'][:8]}")
    print(f"  additions={pr.get('additions')} deletions={pr.get('deletions')} "
          f"changed_files={pr.get('changed_files')}")

    with open(f"{W}/convert/PUSH_RECORD.json", "w", encoding="utf-8") as f:
        json.dump({"branch": BRANCH, "base": BASE_BRANCH, "base_sha": base_sha,
                   "tree_sha": tree["sha"], "commit_sha": commit["sha"],
                   "pr_number": pr["number"], "pr_url": pr["html_url"],
                   "mergeable": pr.get("mergeable"),
                   "mergeable_state": pr.get("mergeable_state"),
                   "files": [e["path"] for e in entries]}, f, indent=1)
    print("record written to convert/PUSH_RECORD.json")


if __name__ == "__main__":
    main()
