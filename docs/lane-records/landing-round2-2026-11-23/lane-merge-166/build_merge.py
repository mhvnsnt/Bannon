#!/usr/bin/env python3
"""Build + execute the #166 manual merge commit via the GitHub Data API.
Plan (d) from SCOPE-166.md: merge as-is, union README, no rebase/split/close.
Usage:
  python3 build_merge.py --dry-run        # compute + print the plan, create nothing
  python3 build_merge.py --execute        # create blob/trees/commit, update main ref, verify, close PR
Safety: --execute re-checks the main head immediately before the commit AND
before the ref update; aborts if main moved (re-run reverify.py + rebuild).
"""
import os, sys, json, argparse, time, urllib.request, urllib.error

def load_token():
    env_path = os.path.expanduser("~/workspace/mpersona-scaffold/.env")
    with open(env_path) as f:
        for line in f:
            line = line.strip()
            if line.startswith("GITHUB_PERSONAL_ACCESS_TOKEN="):
                return line.split("=", 1)[1].strip().strip('"').strip("'")
    raise SystemExit("GITHUB_PERSONAL_ACCESS_TOKEN not found in .env")

TOKEN = load_token()
API = "https://api.github.com"
REPO = "mhvnsnt/Bannon"
CALLS = [0]

class ApiError(Exception):
    def __init__(self, code, msg):
        super().__init__(f"HTTP {code}: {msg}")
        self.code = code

def req(method, path, body=None):
    CALLS[0] += 1
    data = json.dumps(body).encode() if body is not None else None
    r = urllib.request.Request(API + path, data=data, method=method, headers={
        "Authorization": f"Bearer {TOKEN}",
        "Accept": "application/vnd.github+json",
        "User-Agent": "merge-166",
    })
    try:
        with urllib.request.urlopen(r, timeout=180) as resp:
            return resp.status, json.load(resp)
    except urllib.error.HTTPError as e:
        raw = e.read().decode(errors="replace")[:800]
        raise ApiError(e.code, f"{method} {path}: {raw}")

def post_retry(path, body, attempts=3):
    """POST with retry on transient/timeout errors. Safe for blobs+trees
    (content-addressed: identical input -> identical SHA)."""
    last = None
    for i in range(attempts):
        try:
            return req("POST", path, body)
        except ApiError as e:
            last = e
            if e.code in (422, 500, 502, 503, 504) and i < attempts - 1:
                print(f"  POST {path} failed {e.code}, retry {i+1}/{attempts-1} in {15*(i+1)}s...", flush=True)
                time.sleep(15 * (i + 1))
                continue
            raise
    raise last

def get(path):
    return req("GET", path)[1]

README_PATH = "docs/evidence/vm-sweep-2026-11-22-round2/README.md"
MIXED_DIRS = ["arcade", "docs", "moveset-creator", "tools"]
NEW_DIRS = ["ts-spaces", "space-versions", "voices"]

def load_json(fn):
    with open(fn) as f:
        return json.load(f)

# ---------- local tree model ----------
def dir_entries(recursive_tree, prefix=""):
    """Map dir path -> {name: (mode, type, sha)}; also dir -> subtree sha."""
    entries = {}
    subtrees = {}
    for e in recursive_tree["tree"]:
        p = (prefix + "/" + e["path"]) if prefix else e["path"]
        parent, _, name = p.rpartition("/")
        entries.setdefault(parent, {})[name] = (e["mode"], e["type"], e["sha"])
        if e["type"] == "tree":
            subtrees[p] = e["sha"]
    return entries, subtrees

def build_union_readme():
    main_txt = open("conflict-readme-main.md").read()
    arc_txt = open("conflict-readme-arcade.md").read()
    # arcade's two list items: everything from the first bullet to EOF
    start = arc_txt.index("- `preview-clips-harness/`")
    arc_items = arc_txt[start:].rstrip("\n") + "\n"
    title_old = "# VM sweep round 2 — finished-lane harness evidence (Lane C)"
    title_new = "# VM sweep round 2 — verify-harness evidence (Lane C)"
    assert title_old in main_txt, "main README title not found verbatim"
    out = main_txt.replace(title_old, title_new, 1)
    anchor = "## Also in this PR (outside this directory)"
    assert anchor in out, "anchor not found in main README"
    out = out.replace(anchor, arc_items + "\n" + anchor, 1)
    # sanity: union must contain both versions' substance
    for probe in ("movement-probe/", "skinning-harness/", "preview-clips-harness/",
                  "v91-verify/", "Held on the VM", title_new):
        assert probe in out, f"union README missing {probe!r}"
    assert "finished-lane harness evidence" not in out
    return out

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--dry-run", action="store_true")
    ap.add_argument("--execute", action="store_true")
    args = ap.parse_args()
    assert args.dry_run ^ args.execute, "pass exactly one of --dry-run / --execute"

    heads = load_json("heads.json")
    main_head, arc_head = heads["main"], heads["arcade"]
    assert len(main_head) == 40 and len(arc_head) == 40, "heads must be full 40-char SHAs"
    cls = load_json("classification2.json")
    diff_files = {r["path"]: r for r in cls}
    print(f"diff files: {len(diff_files)}  main={main_head[:12]} arcade={arc_head[:12]}")

    # No root-level diff files (all under the 7 top dirs)?
    root_level = [p for p in diff_files if "/" not in p]
    assert not root_level, f"root-level diff files: {root_level}"

    # Load trees
    arc_tree = load_json("tree-arcade.json")
    arc_entries, arc_subtrees = dir_entries(arc_tree)
    arc_blobs = {e["path"]: e for e in arc_tree["tree"] if e["type"] == "blob"}
    main_root = load_json("tree-main-root.json")
    main_root_entries = {e["path"]: (e["mode"], e["type"], e["sha"]) for e in main_root["tree"]}
    main_entries, main_subtrees = {}, {}
    for d in MIXED_DIRS:
        sub = load_json(f"tree-main-{d}.json")
        e, s = dir_entries(sub, prefix=d)
        main_entries.update(e)
        main_subtrees.update(s)
    # main's top-level subtree SHAs (from root tree)
    for d in MIXED_DIRS:
        assert d in main_root_entries and main_root_entries[d][1] == "tree"
        main_subtrees[d] = main_root_entries[d][2]
    # arcade's top-level subtree SHAs
    for d in MIXED_DIRS + NEW_DIRS:
        assert d in arc_entries.get("", {}), f"arcade missing top dir {d}"
        assert d not in arc_subtrees or True
    for d in NEW_DIRS:
        assert d not in main_root_entries, f"{d} unexpectedly on main now"

    # Dirs containing diff files (all ancestors of diff paths)
    mixed = set()
    for p in diff_files:
        parts = p.split("/")[:-1]
        for i in range(1, len(parts) + 1):
            mixed.add("/".join(parts[:i]))
    print(f"dirs containing diff files: {len(mixed)}")

    # Union README
    union_text = build_union_readme()
    print(f"union README: {len(union_text)} bytes")
    with open("union-readme.md", "w") as f:
        f.write(union_text)

    # Overlay blob for each diff file: arcade blob, except the README -> union blob
    overlay = {}
    for p, r in diff_files.items():
        if p == README_PATH:
            overlay[p] = ("100644", "blob", "UNION_BLOB")
        else:
            e = arc_blobs[p]
            overlay[p] = (e["mode"], "blob", e["sha"])

    # Recursive merged-subtree computation. Returns ("reuse", sha) or ("new", entries).
    plan = {}  # dirpath -> entries dict for trees to CREATE
    def merged_sha(dirpath):
        if dirpath not in mixed:
            # No diff files beneath: reuse whichever side has it (main first).
            if dirpath in main_subtrees:
                return main_subtrees[dirpath]
            return arc_subtrees[dirpath]
        if dirpath not in main_subtrees:
            # Entirely new subtree: reuse arcade's wholesale.
            return arc_subtrees[dirpath]
        # Mixed dir present on main: rebuild from main's entries + overlay.
        entries = dict(main_entries.get(dirpath, {}))
        # diff files directly in this dir
        for p, ent in overlay.items():
            parent, _, name = p.rpartition("/")
            if parent == dirpath:
                entries[name] = ent
        # subdirs containing diff files
        for sub in sorted({d for d in mixed if d.rpartition("/")[0] == dirpath}):
            name = sub.rpartition("/")[2]
            entries[name] = ("040000", "tree", merged_sha(sub))
        plan[dirpath] = entries
        return f"NEW:{dirpath}"

    # Compute merged SHAs for the 4 mixed top dirs (fills plan bottom-up via recursion)
    merged_top = {}
    for d in MIXED_DIRS:
        merged_top[d] = merged_sha(d)
    print(f"trees to create (mixed dirs): {len(plan)}")
    for d in sorted(plan):
        print(f"  {d}/ ({len(plan[d])} entries)")

    # Root tree entries
    root_entries = dict(main_root_entries)
    for d in MIXED_DIRS:
        root_entries[d] = ("040000", "tree", merged_top[d])
    for d in NEW_DIRS:
        root_entries[d] = ("040000", "tree", arc_subtrees[d])
    print(f"root tree entries: {len(root_entries)} (was {len(main_root_entries)})")

    # Expected merged blob counts per mixed dir (verification target)
    for d in MIXED_DIRS:
        main_n = sum(1 for e in load_json(f"tree-main-{d}.json")["tree"] if e["type"] == "blob")
        diff_n = sum(1 for p in diff_files if p.split("/")[0] == d)
        already = sum(1 for p, r in diff_files.items()
                      if p.split("/")[0] == d and r["class"] == "ALREADY-ON-MAIN")
        print(f"  {d}/: main blobs {main_n} + diff {diff_n} - already-on-main {already} = {main_n + diff_n - already} expected")

    if args.dry_run:
        with open("merge-plan.json", "w") as f:
            json.dump({"plan_dirs": sorted(plan),
                       "plan_entry_counts": {d: len(e) for d, e in plan.items()},
                       "root_entries": len(root_entries),
                       "main_head": main_head, "arcade_head": arc_head}, f, indent=2)
        print("DRY RUN complete — nothing created.")
        return

    # ---------- EXECUTE ----------
    # Re-check main head immediately before creating anything.
    live_main = get(f"/repos/{REPO}/git/refs/heads/main")["object"]["sha"]
    if live_main != main_head:
        raise SystemExit(f"ABORT: main moved {main_head[:12]} -> {live_main[:12]}. Re-run reverify.py + rebuild.")
    live_arc = get(f"/repos/{REPO}/git/refs/heads/muse/wrestling-arcade")["object"]["sha"]
    if live_arc != arc_head:
        raise SystemExit(f"ABORT: arcade moved {arc_head[:12]} -> {live_arc[:12]}. Re-run reverify.py + rebuild.")
    print(f"heads confirmed live: main={live_main[:12]} arcade={live_arc[:12]}")

    # Resume state (content-addressed: re-creating yields the same SHAs, so a
    # re-run after a timeout is safe; the resume file just saves calls).
    resume = {}
    if os.path.exists("created-trees.json"):
        resume = load_json("created-trees.json")
    created = dict(resume.get("trees", {}))
    union_sha = resume.get("union_blob")

    def save_resume():
        with open("created-trees.json", "w") as f:
            json.dump({"union_blob": union_sha, "trees": created}, f, indent=2)

    # 1. Union README blob (re-POST returns the same SHA)
    if not union_sha:
        st, blob = post_retry(f"/repos/{REPO}/git/blobs", {"content": union_text, "encoding": "utf-8"})
        union_sha = blob["sha"]
        print(f"union README blob: {union_sha} (HTTP {st})")
        assert len(union_sha) == 40
        save_resume()
    else:
        print(f"union README blob (resumed): {union_sha}")
    # Patch the overlay + plan entries that reference the placeholder
    for d, entries in plan.items():
        for name, ent in list(entries.items()):
            if ent[2] == "UNION_BLOB":
                entries[name] = (ent[0], ent[1], union_sha)

    # 2. Create trees bottom-up via base_tree + diff-only entries (each POST is
    # a handful of entries, so the 422 timeout on the 572-entry docs/ tree
    # cannot recur). Deepest first so child SHAs exist.
    main_root_sha = main_root["sha"]

    def create_tree(dirpath):
        if dirpath in created:
            return created[dirpath]
        entries = plan[dirpath]
        base_entries = main_entries.get(dirpath, {})
        # merged names must be a superset of main's (0 deletions in the diff)
        assert set(entries) >= set(base_entries), f"{dirpath}: merged tree drops main entries!"
        tree_list = []
        for name in sorted(entries):
            mode, typ, sha = entries[name]
            if isinstance(sha, str) and sha.startswith("NEW:"):
                sha = create_tree(sha[4:])
            if base_entries.get(name) != (mode, typ, sha):
                tree_list.append({"path": name, "mode": mode, "type": typ, "sha": sha})
        st, t = post_retry(f"/repos/{REPO}/git/trees",
                           {"base_tree": main_subtrees[dirpath], "tree": tree_list})
        assert len(t["sha"]) == 40, f"bad tree sha for {dirpath}: {t}"
        created[dirpath] = t["sha"]
        save_resume()
        print(f"created tree {dirpath}/ -> {t['sha']} ({len(tree_list)} diff entries, HTTP {st})", flush=True)
        return t["sha"]

    merged_top_sha = {}
    for d in MIXED_DIRS:
        merged_top_sha[d] = create_tree(d)
    # Root tree via base_tree + the 7 changed top-level entries
    root_list = []
    for name in sorted(root_entries):
        mode, typ, sha = root_entries[name]
        if isinstance(sha, str) and sha.startswith("NEW:"):
            sha = created[sha[4:]]
        if main_root_entries.get(name) != (mode, typ, sha):
            root_list.append({"path": name, "mode": mode, "type": typ, "sha": sha})
    print(f"root tree: {len(root_list)} diff entries over base {main_root_sha[:12]}")
    st, root_t = post_retry(f"/repos/{REPO}/git/trees",
                            {"base_tree": main_root_sha, "tree": root_list})
    root_sha = root_t["sha"]
    print(f"created root tree -> {root_sha} (HTTP {st})")
    assert len(root_sha) == 40

    # 3. Merge commit (re-check main head once more right before)
    live_main2 = get(f"/repos/{REPO}/git/refs/heads/main")["object"]["sha"]
    if live_main2 != main_head:
        raise SystemExit(f"ABORT before commit: main moved {main_head[:12]} -> {live_main2[:12]}. "
                         f"Trees created (root {root_sha}); re-run reverify.py + rebuild. No ref moved.")
    msg = ("Merge pull request #166 from mhvnsnt/muse/wrestling-arcade\n"
           "\n"
           "Land-everything round 3: merge the arcade landing branch into main.\n"
           "20,610 files (2.39 GB) — VPW2/KoC2 renders, the 4,831-clip moveset bank,\n"
           "the creator app, spaces, preview-clips tooling, handoff docs. 99.9% of the\n"
           "content exists nowhere else. The only conflict was one 777-byte README\n"
           "(docs/evidence/vm-sweep-2026-11-22-round2/README.md, both-added), resolved\n"
           "to the union of both versions — no content dropped.\n"
           "\n"
           "The PR body's \"Do not merge — Mars reviews first\" (Nov 20, when #166 was a\n"
           "4-file console PR) is superseded by Mars's land-everything round-3 order\n"
           "(2026-11-23 22:08): merge all branches cleanly into main.\n")
    st, commit = req("POST", f"/repos/{REPO}/git/commits",
                     {"message": msg, "tree": root_sha, "parents": [main_head, arc_head]})
    merge_sha = commit["sha"]
    print(f"merge commit: {merge_sha} (HTTP {st})")
    assert len(merge_sha) == 40
    with open("merge-commit.json", "w") as f:
        json.dump({"merge_commit": merge_sha, "root_tree": root_sha,
                   "union_readme_blob": union_sha, "parents": [main_head, arc_head],
                   "created_trees": created}, f, indent=2)

    # 4. Ref update (final head re-check immediately before)
    live_main3 = get(f"/repos/{REPO}/git/refs/heads/main")["object"]["sha"]
    if live_main3 != main_head:
        raise SystemExit(f"ABORT before ref update: main moved {main_head[:12]} -> {live_main3[:12]}. "
                         f"Merge commit {merge_sha} exists but main was NOT moved. Re-run reverify.py + rebuild.")
    try:
        st, ref = req("PATCH", f"/repos/{REPO}/git/refs/heads/main",
                      {"sha": merge_sha, "force": False})
        new_head = ref["object"]["sha"]
    except ApiError as e:
        # A failed call sometimes ran anyway — check the ref before concluding.
        new_head = get(f"/repos/{REPO}/git/refs/heads/main")["object"]["sha"]
        print(f"ref PATCH raised {e}; live main head is now {new_head}")
    print(f"ref update -> {new_head}")
    assert new_head == merge_sha, f"ref did not move to merge commit (at {new_head})"
    print(f"MAIN MOVED to {merge_sha}")
    print(f"API calls used: {CALLS[0]}")

if __name__ == "__main__":
    main()
