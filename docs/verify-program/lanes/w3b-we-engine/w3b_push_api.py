#!/usr/bin/env python3
"""Build the W3b commit via the GitHub Git Data API.

Adapted from the W3 lane's w3_push_api.py. Same reason: the lane worktree
is a sparse/partial checkout (308 files outside the sparse patterns show as
deleted — they are not). The repo's NO-SPARSE-COMMIT LAW says: build the
commit via the Git Data API from verified tree SHAs instead of trusting a
local checkout. Blobs for the changed files, trees built bottom-up from the
base tree with base_tree (unchanged entries carry over), commit, ref.

Usage: python3 w3b_push_api.py [--dry-run]
Reads the PAT from ~/workspace/mpersona-scaffold/.env (GITHUB_PERSONAL_ACCESS_TOKEN).
"""
import base64, json, os, sys, urllib.request

REPO = "mhvnsnt/Bannon"
WORKTREE = os.path.expanduser("~/workspace/bannon-verify-and-complete/lanes/w3b-we-engine/bannon")
BASE_BRANCH = "muse/w3-mdickie-ue"  # PR #120's branch — the top of the W3 stack
BRANCH = "muse/w3b-we-match-engine"
AUTHOR = {"name": "Muse", "email": "muse@users.noreply.github.com"}

FILES = [
    # native: new match + promo engine headers, corrected Atlas, tests
    "native/include/bannon_we_match.h",
    "native/include/bannon_we_promo.h",
    "native/include/bannon_atlas.h",
    "native/tests/test_we_match.cpp",
    "native/tests/test_atlas.cpp",
    "native/CMakeLists.txt",
    # data: WE move names + ranges
    "assets/data/we/moves.json",
    # UE: new rules wrapper + wiring
    "unreal/Source/BannonCore/Public/BannonWeMatchRules.h",
    "unreal/Source/BannonCore/Private/BannonWeMatchRules.cpp",
    "unreal/Source/BannonCore/Public/BannonMatchManager.h",
    "unreal/Source/BannonCore/Private/BannonMatchManager.cpp",
    "unreal/Source/BannonCore/Public/BannonAIBrain.h",
    "unreal/Source/BannonCore/Private/BannonAIBrain.cpp",
    "unreal/Source/BannonEngine/Public/BannonPromotionManager.h",
    "unreal/Source/BannonEngine/Private/BannonPromotionManager.cpp",
    # docs
    "docs/WE_MATCH_ENGINE.md",
    "docs/MDICKIE_UE_MAP.md",
]

MSG = """W3b: Wrestling Empire match engine — decompile + wiring (native + UE)

Decompiled the two missing WE v1.77 classes on the Oracle VM (ilspycmd 8.2):
DFOGOCNBECG (92k lines, the per-wrestler in-ring engine) and NEGAFEHECNL
(35k lines, the promo/meeting/dialogue engine), plus FFCEGMEAIBP (match
rules/finish), IMNHOCBFGHJ (post-show results), MBLIOKEDHHB (move DB).
Studied, not copied — Bannon's own equivalents throughout.

- SEIZE-RULE CORRECTION (W3 gap #5): the fans array IS the record — a show
  whose attendance beats a territory's fans sets fans = attendance and
  seizes the territory when it belonged to another fed (IMNHOCBFGHJ.
  LEHPBNDOJAP). No separate record array, no adjacency test in the seize
  check itself (adjacency is the travel/booking test). atlas.h corrected,
  test_atlas.cpp rewritten to the real rule; the promotion manager's
  AttendanceRecord kept as a legacy mirror of Fans. Plus AI-fed weekly
  expansion (atlasAiExpand), the court-case follow-up hook, and the
  best-attendance seed.
- Match engine (bannon_we_match.h): match rules + description, finish codes
  + sim gates, sim resolver (score/length/winner-loser/finish/falls), pin +
  count-out/10-count state machines, DQ witness rule, damage model (pain,
  pain points, KO, down time, finisher meter), reversal/break, pin attempts,
  strike AI + move ranges + derived FightStyle, post-match economy
  (popularity, stat drift, injuries), score/attendance, title-change rule.
- Promo engine (bannon_we_promo.h): promo dispatch ranges, invasion risk
  (1446-1450) + outcomes, court cases (818 territory verdict can return the
  territory), promo booking, post-match meetings and angles.
- Data: assets/data/we/moves.json — 387 WE move names (ids 208-1366) + the
  42-entry move-range table.
- UE (structural): UBannonWeMatchRules wraps the native laws for Blueprints;
  ABannonMatchManager owns one per match; UBannonAIBrain answers pin /
  finisher / reversal decisions; ABannonPromotionManager runs the corrected
  seize check, the invasion roll, AI expansion, best/worst attendance, and
  the court-case hook.
- Docs: WE_MATCH_ENGINE.md (full teardown, 13 sections); MDICKIE_UE_MAP.md
  §1 seize correction + §9 (W3b summary).
- Tests: test_we_match.cpp added (133 checks); ctest 21/21 pass
  (cmake 3.28.3 / g++ 13.3.0).

STRUCTURAL ONLY for the UE side — not compiled against the UE toolchain
(none in the sandbox). First real compile is on the Oracle VM.

Deletions: none."""


def load_token():
    env_path = os.path.expanduser("~/workspace/mpersona-scaffold/.env")
    for line in open(env_path):
        line = line.strip()
        if line.startswith("GITHUB_PERSONAL_ACCESS_TOKEN="):
            return line.split("=", 1)[1].strip().strip('"').strip("'")
    raise SystemExit("PAT not found in .env")


TOKEN = load_token()


def api(method, path, payload=None):
    url = f"https://api.github.com{path}"
    data = json.dumps(payload).encode() if payload is not None else None
    req = urllib.request.Request(url, data=data, method=method)
    req.add_header("Authorization", f"Bearer {TOKEN}")
    req.add_header("Accept", "application/vnd.github+json")
    req.add_header("X-GitHub-Api-Version", "2022-11-28")
    req.add_header("User-Agent", "muse-w3b-lane")
    try:
        with urllib.request.urlopen(req) as r:
            return json.loads(r.read().decode())
    except urllib.error.HTTPError as e:
        body = e.read().decode()
        raise SystemExit(f"API {method} {path} failed: {e.code}\n{body}")


def ref_exists(branch):
    url = f"https://api.github.com/repos/{REPO}/git/ref/heads/{branch}"
    req = urllib.request.Request(url, method="GET")
    req.add_header("Authorization", f"Bearer {TOKEN}")
    req.add_header("Accept", "application/vnd.github+json")
    req.add_header("X-GitHub-Api-Version", "2022-11-28")
    try:
        with urllib.request.urlopen(req) as r:
            return r.status == 200
    except urllib.error.HTTPError as e:
        if e.code == 404:
            return False
        raise SystemExit(f"ref check failed: {e.code}\n{e.read().decode()}")


def get_tree_map(commit_sha):
    """Full recursive tree: returns {dir_path: tree_sha} and {file_path: blob_sha}."""
    print(f"fetching recursive tree for {commit_sha} ...", flush=True)
    t = api("GET", f"/repos/{REPO}/git/trees/{commit_sha}?recursive=1")
    if t.get("truncated"):
        raise SystemExit("recursive tree truncated — cannot build safely")
    dirs, files = {"": t["sha"]}, {}
    for e in t["tree"]:
        if e["type"] == "tree":
            dirs[e["path"]] = e["sha"]
        else:
            files[e["path"]] = e["sha"]
    print(f"  tree has {len(files)} files, {len(dirs)} dirs", flush=True)
    return dirs, files


def build_commit(parent_sha, branch, files, message, dry_run=False):
    print(f"\n=== {branch} (parent {parent_sha[:8]}) ===")
    blobs = {}
    for f in files:
        p = os.path.join(WORKTREE, f)
        if not os.path.isfile(p):
            raise SystemExit(f"MISSING on disk: {f}")
        with open(p, "rb") as fh:
            blobs[f] = fh.read()
        print(f"  read {f} ({len(blobs[f])} bytes)")
    if dry_run:
        dirs = {}
    else:
        dirs, _ = get_tree_map(parent_sha)
    blob_sha = {}
    for f, data in blobs.items():
        if dry_run:
            blob_sha[f] = "dry-run"
            continue
        b = api("POST", f"/repos/{REPO}/git/blobs",
                {"content": base64.b64encode(data).decode(), "encoding": "base64"})
        blob_sha[f] = b["sha"]
        print(f"  blob {f} -> {b['sha'][:8]}")
    from collections import defaultdict
    by_dir = defaultdict(list)
    for f in files:
        d, name = os.path.split(f)
        by_dir[d].append((name, blob_sha[f], "blob", "100644"))
    need = set(by_dir.keys())
    for d in list(need):
        parts = d.split("/")
        for i in range(1, len(parts)):
            need.add("/".join(parts[:i]))
    need.add("")
    new_tree_sha = {}
    for d in sorted(need, key=lambda x: (x == "", -x.count("/"))):
        entries = []
        for name, sha, typ, mode in by_dir.get(d, []):
            entries.append({"path": name, "mode": mode, "type": typ, "sha": sha})
        for sub, sub_sha in new_tree_sha.items():
            parent = os.path.dirname(sub)
            if parent == d:
                entries.append({"path": os.path.basename(sub), "mode": "040000",
                                "type": "tree", "sha": sub_sha})
        base = dirs.get("") if d == "" else dirs.get(d)
        payload = {"tree": entries}
        if base:
            payload["base_tree"] = base
        if dry_run:
            print(f"  [dry-run] tree {d or '/'}: {len(entries)} entries (base {str(base)[:8]})")
            new_tree_sha[d] = "dry-run-" + (d or "root")
            continue
        t = api("POST", f"/repos/{REPO}/git/trees", payload)
        new_tree_sha[d] = t["sha"]
        print(f"  tree {d or '/'} -> {t['sha'][:8]} ({len(entries)} changed entries)")
    root_tree = new_tree_sha[""]
    if dry_run:
        print("  [dry-run] skipping commit + ref")
        return None
    c = api("POST", f"/repos/{REPO}/git/commits",
            {"message": message, "tree": root_tree, "parents": [parent_sha],
             "author": AUTHOR, "committer": AUTHOR})
    print(f"  commit {c['sha']}")
    if ref_exists(branch):
        api("PATCH", f"/repos/{REPO}/git/refs/heads/{branch}", {"sha": c["sha"], "force": False})
        print(f"  updated ref heads/{branch}")
    else:
        api("POST", f"/repos/{REPO}/git/refs",
            {"ref": f"refs/heads/{branch}", "sha": c["sha"]})
        print(f"  created ref heads/{branch}")
    _, new_files = get_tree_map(c["sha"])
    bad = [f for f in files if new_files.get(f) != blob_sha[f]]
    if bad:
        raise SystemExit(f"VERIFICATION FAILED — mismatched files: {bad}")
    print(f"  VERIFIED: all {len(files)} files present with matching blob SHAs")
    return c["sha"]


def main():
    dry_run = "--dry-run" in sys.argv
    base = api("GET", f"/repos/{REPO}/commits/{BASE_BRANCH}")
    base_sha = base["sha"]
    print(f"base {BASE_BRANCH} -> {base_sha}")
    build_commit(base_sha, BRANCH, FILES, MSG, dry_run)


if __name__ == "__main__":
    main()
