#!/usr/bin/env python3
"""Round-3 inventory reconciliation — step 4: verdicts for all 106,350 rows.
Compares local git blob SHAs against fresh trees + survey manifests.
Writes manifest.tsv, groups/, spot-check results, summary JSON. Read-only."""
import os, sys, json, csv, hashlib, random
from collections import Counter, defaultdict

W = os.path.expanduser("~/workspace/landing-round2-2026-11-23/survey/round3/inventory")
BASE = os.path.expanduser("~/workspace/landing-round2-2026-11-23/survey")
HOME = "/home/hatch"
TREES = os.path.join(W, "_trees")

def norm(p):
    p = p.strip()
    for pre in ("/home/hatch/workspace/", "~/workspace/", "workspace/"):
        if p.startswith(pre):
            return p[len(pre):]
    return p

# ---------------- load inventory + hashes ----------------
inv = {}
with open(os.path.expanduser("~/workspace/bannon-sweep-6/inventory/arcade.tsv")) as f:
    for line in f:
        parts = line.rstrip("\n").split("\t")
        inv[norm(parts[1])] = int(parts[0])

hashes = {}  # path -> (size, gitsha, source)
with open(os.path.join(W, "hashes.tsv")) as f:
    for line in f:
        p, size, sha, src = line.rstrip("\n").split("\t")
        hashes[p] = (int(size), sha, src)
print(f"inventory={len(inv)} hashed={len(hashes)}")

# ---------------- load trees into sha -> locations ----------------
def load_tree_file(fn, prefix, repo_label, blobmap):
    with open(os.path.join(TREES, fn)) as f:
        d = json.load(f)
    if isinstance(d, dict) and "blobmap" in d:
        items = d["blobmap"].items()
    else:
        items = [(e["path"], e["sha"]) for e in d.get("tree", []) if e.get("type") == "blob"]
    n = 0
    for p, sha in items:
        full = f"{prefix}{p}" if prefix else p
        blobmap.setdefault(sha, []).append(f"{repo_label}:{full}")
        n += 1
    return n

arcade_map, webup_map, wh_map, main_map, koc2raw_map = {}, {}, {}, {}, {}
# arcade full tree (repo-root-relative paths)
n = load_tree_file("Bannon__arcade_full.json", "", "Bannon@muse/wrestling-arcade", arcade_map)
print(f"arcade tree blobs: {n}")
# WH koc2-raw jp/ subtree (fresh; branch moved by 1 empty commit, tree unchanged)
n = load_tree_file("WH__koc2raw__raw__king-of-colosseum-2__jp.json",
                   "raw/king-of-colosseum-2/jp/", "western-heart@muse/koc2-raw", koc2raw_map)
print(f"koc2-raw jp/ blobs: {n}")
# web-upgrade targeted subtrees
for fn in sorted(os.listdir(TREES)):
    if fn.startswith("Bannon__webup__") and fn.endswith(".json"):
        sub = fn[len("Bannon__webup__"):-len(".json")].replace("__", "/")
        n = load_tree_file(fn, sub + "/", "Bannon@muse/web-upgrade", webup_map)
        print(f"  webup {sub}: {n}")
# WH teardown subtrees
for fn in sorted(os.listdir(TREES)):
    if fn.startswith("WH__main__teardown__") and fn.endswith(".json"):
        sub = "teardown/" + fn[len("WH__main__teardown__"):-len(".json")].replace("__", "/")
        n = load_tree_file(fn, sub + "/", "western-heart@main", wh_map)
        print(f"  WH {sub}: {n}")
# main baseline: sweep repo_tree.tsv @ 74d6a41c
with open(os.path.expanduser("~/workspace/bannon-sweep-6/inventory/repo_tree.tsv")) as f:
    for line in f:
        sha, size, path = line.rstrip("\n").split("\t")
        main_map.setdefault(sha, []).append(f"Bannon@main:{path}")
print(f"main baseline blobs (sweep @74d6a41c): {len(main_map)}")
# main delta blobs (added after 74d6a41c)
delta_path = os.path.join(TREES, "Bannon__main_delta_blobs.json")
if os.path.exists(delta_path):
    with open(delta_path) as f:
        delta = json.load(f)
    for sha, paths in delta.items():
        for p in paths:
            main_map.setdefault(sha, []).append(f"Bannon@main:{p} (delta)")
    print(f"main delta blobs: {len(delta)}")

ALL_MAPS = [("arcade", arcade_map), ("web-upgrade", webup_map),
            ("WH-main", wh_map), ("main", main_map), ("koc2-raw", koc2raw_map)]

def lookup(sha):
    locs = []
    for label, m in ALL_MAPS:
        if sha in m:
            locs.extend(m[sha])
    return locs

# ---------------- load manifests ----------------
def load_tsv(path, path_col):
    rows = {}
    with open(path, newline="") as f:
        r = csv.DictReader(f, delimiter="\t")
        for row in r:
            p = row.get(path_col)
            if not p or p.startswith("#") or p == "(repo-only)":
                continue
            rows[norm(p)] = row
    return rows

games = load_tsv(f"{BASE}/games/manifest.tsv", "local_path")
hunts = load_tsv(f"{BASE}/hunts-docs/manifest.tsv", "local_path")
s1 = load_tsv(f"{BASE}/round3/hidden/manifest.tsv", "src")
s2 = load_tsv(f"{BASE}/round3/images/manifest.tsv", "src_path")

with open(f"{BASE}/round3/remainder/aki_banks_neither.json") as f:
    banks_neither = {norm(p) for p in json.load(f)}
with open(f"{BASE}/round3/remainder/aki_previews_neither.json") as f:
    previews_neither = {norm(p) for p in json.load(f)}

# games _matched.json: gitsha + repo_locs (for koc2-raw + other-branch 'same')
matched = {}
with open(f"{BASE}/games/_matched.json") as f:
    for e in json.load(f):
        matched[norm(e["path"])] = e

# S3 app-copy compare (the 12 differs = HOLD)
appcopy_differs = set()
ac_path = f"{BASE}/round3/remainder/appcopy_compare.json"
if os.path.exists(ac_path):
    with open(ac_path) as f:
        ac = json.load(f)
    print(f"appcopy_compare keys: {list(ac.keys())[:10]}")
    # structure discovered at runtime; handled below
    def walk(o, key):
        if isinstance(o, dict):
            if key in o and isinstance(o[key], list):
                return o[key]
            for v in o.values():
                r = walk(v, key)
                if r is not None:
                    return r
        return None
    # NOTE: S3's appcopy paths are relative to app-copy/app/ (the app root),
    # not app-copy/ — e.g. 'PREVIEW_CLIPS.md' == app-copy/app/PREVIEW_CLIPS.md.
    differs = walk(ac, "differs") or walk(ac, "differs_list") or []
    for item in differs:
        if isinstance(item, str):
            p = item if item.startswith("preview-clips/") else f"preview-clips/app-copy/app/{item}"
            appcopy_differs.add(norm(p))
        elif isinstance(item, dict):
            p = item.get("path", item.get("local", ""))
            p = p if p.startswith("preview-clips/") else f"preview-clips/app-copy/app/{p}"
            appcopy_differs.add(norm(p))
    print(f"app-copy differs paths found: {len(appcopy_differs)}")

# PC-1 slices + progress (sub-status for converted/)
with open(os.path.expanduser("~/workspace/landing-round2-2026-11-23/lane-pc1/slices.json")) as f:
    slices = json.load(f)
with open(os.path.expanduser("~/workspace/landing-round2-2026-11-23/lane-pc1/progress.json")) as f:
    progress = json.load(f)
pc1_order = []
with open(os.path.expanduser("~/workspace/landing-round2-2026-11-23/lane-pc1/pc1.tsv")) as f:
    for line in f:
        src, dest, size = line.rstrip("\n").split("\t")
        pc1_order.append((norm(src), dest))
pc1_status = {}  # path -> (slice_id, status)
done_slices = set(progress.get("done", []))
for sl in slices:
    st = "pushed" if sl["id"] in done_slices else ("in-progress" if sl["id"] == "s05" else "queued")
    for src, dest in pc1_order[sl["start"]:sl["end"]]:
        pc1_status[src] = (sl["id"], sl["subgroup"], st, dest)

# fetch log (heads, koc2-raw check, pc1 branch head)
with open(os.path.join(W, "fetch_log.json")) as f:
    fetch_log = json.load(f)
# koc2-raw branch head moved (22bbad2c77c1 -> 95bce45209bd) but the compare shows
# 1 commit / 0 files changed — the TREE is identical, so the games survey's
# koc2-raw 'same' verdicts still hold (and jp/ is verified fresh above).
_cmp = fetch_log.get("koc2_raw_compare", {})
koc2_raw_unchanged = _cmp.get("files") == 0 and _cmp.get("behind_by", 0) == 0
print(f"koc2-raw tree unchanged since games survey: {koc2_raw_unchanged} (compare: {_cmp})")

# ---------------- verdict engine ----------------
MS1_PATHS = {"koc2-vpw2-moveside/sources/aki/SOURCES.md",
             "koc2-vpw2-moveside/sources/koc2/SOURCES.md"}
SECRET_SUFFIXES = (".pem", ".key", ".p12", ".pfx")
EMPTY_SHA = "e69de29bb2d1d6434b8b29ae775ad8c2e48c5391"

verdicts = {}   # path -> (verdict, dest_or_reason, evidence)
anomalies = []

def v(path, verdict, dest, ev=""):
    verdicts[path] = (verdict, dest, ev)

for path, size in sorted(inv.items()):
    hsize, sha, hsrc = hashes.get(path, (size, "NOHASH", "missing"))
    # 0. missing / unreadable on disk
    if sha in ("MISSING", "SYMLINK", "UNREADABLE", "NOHASH"):
        v(path, "MISSING", f"not hashable on disk ({sha}); inventory size {size}",
          "stat/hash failed at survey time")
        continue
    # 1. blob in a fresh tree (any branch) — but empty blob matches everything;
    #    empty files are trivially 'in repo'; still record as ALREADY-IN-REPO
    locs = lookup(sha)
    if locs:
        shown = "; ".join(locs[:3]) + (f" (+{len(locs)-3} more)" if len(locs) > 3 else "")
        v(path, "ALREADY-IN-REPO", shown, f"git blob {sha[:12]} in fresh tree")
        continue
    # 2. koc2-raw / other-branch 'same' from games survey (head verified unchanged)
    m = matched.get(path)
    if m and m.get("status") == "same" and m.get("repo_locs"):
        locs2 = m["repo_locs"]
        if any("koc2-raw" in L for L in locs2) and koc2_raw_unchanged:
            v(path, "ALREADY-IN-REPO", "; ".join(locs2[:2]) + " [WH muse/koc2-raw, open PR #1814 — NOT on main]",
              f"games survey blob match (gitsha {m.get('gitsha','')[:12]}); branch head unchanged")
            continue
        if any("wrestling-game" in L for L in locs2):
            v(path, "ALREADY-IN-REPO", "; ".join(locs2[:2]) + " [wrestling-game repo]",
              "games survey blob match")
            continue
        # 'same' on a branch I fetched but blob not found -> anomaly (file may have changed)
        anomalies.append((path, "games-same-not-in-fresh-trees", locs2, size, sha))
    # 3. PC-1 converted/ (in flight, L3 lane running)
    if path in pc1_status:
        sl, subgroup, st, dest = pc1_status[path]
        v(path, "IN-FLIGHT-PC1", f"WH main:{dest} [{sl}/{subgroup} {st}]",
          "S3 PC-1; L3 lane pushing (s01-s04 done, s05 in progress)")
        continue
    # 4. PC-2 sets (S3 planned; L4 queued after L3)
    if path.startswith("preview-clips/aki-n64/"):
        rel = path[len("preview-clips/aki-n64/"):]
        if rel.startswith("clips/"):
            v(path, "PLANNED-PC2", "WH main:teardown/aki-n64/clips/ (S3 PC-2; L4 queued)",
              "S3 full SHA check 0 in repo")
            continue
        if rel.startswith("banks/"):
            if path in banks_neither:
                v(path, "PLANNED-PC2", "WH main:teardown/aki-n64/banks/ (S3 PC-2 neither-subset; L4 queued)",
                  "S3 banks-neither list")
            else:
                v(path, "SKIP", "S3: byte-identical to WH teardown anims (in-WH subset)",
                  "S3 full check vs complete WH subtrees")
            continue
        if rel.startswith("previews/"):
            if path in previews_neither:
                v(path, "PLANNED-PC2", "WH main:teardown/aki-n64/previews/ (S3 PC-2 neither-subset; L4 queued)",
                  "S3 previews-neither list")
            else:
                v(path, "SKIP", "S3: nomercy preview already in Bannon (#520 nm-deploy set)",
                  "S3 full check")
            continue
        if rel.startswith("intermediates/"):
            v(path, "LAND-DRIVE", "Drive Bannon/aki-n64-intermediates/ (U6 prepped; manifest lands with PC-2)",
              "S3 PC-2D: Blender exports, regenerable from clips/")
            continue
        if rel.startswith("maps/"):
            v(path, "PLANNED-PC2", "WH main:teardown/aki-n64/maps/ (S3 PC-2; L4 queued)", "S3")
            continue
        if rel.startswith(("previews-proof/", "intermediates-proof/")):
            v(path, "SKIP", "S3: byte-identical proof subset of previews//intermediates/ (land once)",
              "S3")
            continue
        if rel.startswith("__pycache__/") or rel.endswith(".pyc"):
            v(path, "SKIP", "bytecode cache", "S3")
            continue
        if rel.startswith("logs-") and rel.endswith(".txt"):
            v(path, "SKIP", "S3: run log, summarized in REPORT.md (0 failures)", "S3")
            continue
        if "/" not in rel:
            # top-level work product (REPORT.md, 5 .py, 12 .json)
            v(path, "PLANNED-PC2", "WH main:teardown/aki-n64/ (S3 PC-2 top-level work product; L4 queued)", "S3")
            continue
        anomalies.append((path, "aki-n64-no-rule", "", size, sha))
    # 5. urban-reign
    if path.startswith("preview-clips/urban-reign/"):
        rel = path[len("preview-clips/urban-reign/"):]
        if rel.startswith("intermediates/"):
            v(path, "LAND-DRIVE", "Drive Bannon/urban-reign-intermediates/ (U7 prepped; manifest landed with PC-3 #1855)",
              "S3 PC-3D: Blender exports, regenerable from clips/")
            continue
        if rel.startswith("wh/"):
            v(path, "SKIP", "S3: stale WH clone snapshot (76 in-WH; 3 root docs would REGRESS WH main); .git never lands",
              "S3")
            continue
        # clips/previews/top-level/shots should have hit step 1 (PC-3 #1855 merged)
        anomalies.append((path, "urban-reign-land-not-in-tree", "", size, sha))
        v(path, "LAND-GITHUB?", "WH main:teardown/urban-reign/preview-clips/ — PC-3 file NOT found in fresh WH tree; needs review",
          "ANOMALY: S3 PC-3 landed via #1855 but blob absent from fresh tree")
        continue
    # 6. preview-clips misc (PC-4 / #520 sets should have hit step 1)
    if path.startswith("preview-clips/"):
        if path.startswith("preview-clips/.chrome-profile-live/"):
            v(path, "SKIP", "S1: Chromium profile state (cache/cookies/storage); regenerable",
              "S1 hidden survey §8")
            continue
        if path.startswith("preview-clips/app-copy/"):
            if path in appcopy_differs:
                v(path, "HOLD", "S3: repo strictly newer (v14 app via #526/#527 + post-pin data); landing would regress",
                  "S3 app-copy HOLD (12 differs)")
            else:
                anomalies.append((path, "appcopy-not-in-tree", "", size, sha))
                v(path, "LAND-GITHUB?", "S3 says 0/691 app-copy files missing, but blob not in fresh trees — needs review",
                  "ANOMALY")
            continue
        # previews/, nm-deploy/, pins/, maps/, manifests/, export/, expanded-survey/,
        # shots*/, top-level jobs/scripts: landed in #520/#544/#538 — blob absence
        # is anomalous UNLESS an S1/S2 verdict covers it (e.g. S2's 3 solid-black
        # SKIP captures, which are correctly absent from every repo).
        if path in s2:
            r = s2[path]
            vv = r.get("verdict", "")
            if vv == "SKIP":
                v(path, "SKIP", f"S2 images SKIP: {r.get('notes','')[:160]}", "S2")
                continue
            if vv == "DUPE":
                v(path, "SKIP", f"S2 images DUPE of {r.get('dest_or_dupe','')[:120]} (land once from canonical)", "S2")
                continue
        if path in s1:
            v(path, "SKIP", f"S1 hidden: {s1[path].get('verdict','')} — {s1[path].get('notes','')[:160]}", "S1")
            continue
        anomalies.append((path, "preview-clips-land-not-in-tree", "", size, sha))
        v(path, "LAND-GITHUB?", "preview-clips file not in fresh trees; expected landed via #520/#544/#538 — needs review",
          "ANOMALY")
        continue
    # 7. MS-1 override (S3 overrules games skip-upstream): open PR #545
    if path in MS1_PATHS:
        v(path, "IN-FLIGHT-OPEN-PR", "Bannon web-upgrade PR #545 (FM-1+MS-1, open+mergeable, 39/39 verified)",
          "S3 MS-1; coordinator-verified")
        continue
    # 8. games manifest verdicts
    g = games.get(path)
    if g:
        action = g.get("action", "")
        status = g.get("status", "")
        dest = g.get("destination", "")
        if action == "land":
            # round-2 Branch A/B/C/D all merged — blob absence is anomalous
            anomalies.append((path, f"games-land-not-in-tree ({dest})", "", size, sha))
            v(path, "LAND-GITHUB?", f"{dest} — games survey LAND, PR merged, but blob not in fresh trees; needs review",
              "ANOMALY")
        elif action in ("skip-upstream", "skip-dupe", "skip-junk", "skip-stale"):
            v(path, "SKIP", f"games survey {action}: {g.get('notes','')[:160]}", f"games {status}/{action}")
        elif action == "same":
            anomalies.append((path, "games-same-no-loc", "", size, sha))
            v(path, "SKIP", "games survey 'same' but no repo location recorded; treat as dupe — see anomalies",
              "ANOMALY")
        elif action == "drive":
            v(path, "LAND-DRIVE", f"games survey drive: {dest}", "games")
        elif action == "bannon-side":
            v(path, "BANNON-HALF", "games survey bannon-side", "games")
        elif action == "dangling":
            v(path, "SKIP", "dangling symlink, no content", "games")
        else:
            v(path, "SKIP", f"games survey action={action} status={status}", "games")
        continue
    # 9. hunts manifest verdicts
    hh = hunts.get(path)
    if hh:
        status = hh.get("status", "")
        if status == "survey-only":
            v(path, "SKIP", f"hunts survey-only: {hh.get('note','')[:160]}", "hunts-docs")
        elif status == "missing":
            if "/docs/handoffs/" in path or path.endswith("INDEX.md"):
                v(path, "HOLD", "handoff-docs phase: stale Nov-22 handoff doc, never pushed; FRESH doc lands instead (coordinator rule)",
                  "hunts-docs §5 + HANDOFF handoff-docs phase")
            else:
                anomalies.append((path, "hunts-missing-not-in-tree", "", size, sha))
                v(path, "LAND-GITHUB?", "hunts survey 'missing' but blob not in fresh trees — needs review", "ANOMALY")
        elif status == "same":
            anomalies.append((path, "hunts-same-not-in-tree", "", size, sha))
            v(path, "SKIP", "hunts survey 'same' but blob not in fresh trees — see anomalies", "ANOMALY")
        else:
            v(path, "SKIP", f"hunts status={status}", "hunts-docs")
        continue
    # 10. S1 / S2 verdicts
    if path in s1:
        v(path, "SKIP", f"S1 hidden: {s1[path].get('verdict','')} — {s1[path].get('notes','')[:160]}", "S1")
        continue
    if path in s2:
        r = s2[path]
        vv = r.get("verdict", "")
        if vv == "SKIP":
            v(path, "SKIP", f"S2 images SKIP: {r.get('notes','')[:160]}", "S2")
        elif vv == "DUPE":
            v(path, "SKIP", f"S2 images DUPE of {r.get('dest_or_dupe','')[:120]} (land once from canonical)", "S2")
        else:
            anomalies.append((path, f"s2-{vv}-not-in-tree", "", size, sha))
            v(path, "LAND-GITHUB?", f"S2 verdict {vv} but blob not in fresh trees — needs review", "ANOMALY")
        continue
    # 11. NEW — genuinely unplanned, not in any repo, no manifest verdict
    base = path.split("/")[-1].lower()
    if base == ".env" or base.startswith(".env.") or base.endswith(".env") or base.endswith(SECRET_SUFFIXES) or "credentials" in base:
        v(path, "HOLD-SECRET", "secret material — never lands", "filename rule")
    elif "/.git/" in path or path.endswith("/.git") or "__pycache__" in path or base.endswith(".pyc"):
        v(path, "SKIP", "git metadata / bytecode — never lands", "filename rule")
    elif size > 100 * 1024 * 1024:
        v(path, "LAND-DRIVE", "Drive (proposed Bannon/arcade-round3/): exceeds GitHub 100 MB file limit", "size rule")
    elif base.endswith((".log", ".err", ".done", ".out", ".pid", ".lock", ".tmp")):
        v(path, "SKIP", "transient log/output file", "filename rule")
    else:
        v(path, "LAND-GITHUB-NEW", "NEW — no manifest coverage, not in any repo; dest TBD in grouping",
          "no prior verdict")
        continue

# ---------------- outputs ----------------
counts = Counter(vd for vd, _, _ in verdicts.values())
byt = Counter()
for p, (vd, _, _) in verdicts.items():
    byt[vd] += inv[p]
print("\n== VERDICT TOTALS ==")
for vd, c in counts.most_common():
    print(f"  {vd:22s} {c:7d} files  {byt[vd]:14d} bytes ({byt[vd]/1e9:.2f} GB)")
print(f"  {'TOTAL':22s} {len(verdicts):7d} files  {sum(inv.values()):14d} bytes")
print(f"anomalies: {len(anomalies)}")
ac = Counter(a[1] for a in anomalies)
for k, c in ac.most_common():
    print(f"  anomaly {k}: {c}")

with open(os.path.join(W, "anomalies.tsv"), "w") as f:
    f.write("path\tsize\tkind\tgitsha\textra\n")
    for path, kind, extra, size, sha in sorted(anomalies):
        f.write(f"{path}\t{size}\t{kind}\t{sha}\t{extra}\n")

# manifest.tsv: all rows
with open(os.path.join(W, "manifest.tsv"), "w") as f:
    f.write("src\tsize\tgit_sha\tverdict\tdest_or_reason\tevidence\n")
    for path in sorted(inv):
        vd, dest, ev = verdicts[path]
        _, sha, _ = hashes.get(path, (inv[path], "NOHASH", ""))
        f.write(f"workspace/{path}\t{inv[path]}\t{sha}\t{vd}\t{dest}\t{ev}\n")

summary = {
    "verdict_counts": dict(counts),
    "verdict_bytes": dict(byt),
    "anomalies": len(anomalies),
    "anomaly_kinds": dict(ac),
    "koc2_raw_unchanged": koc2_raw_unchanged,
}
json.dump(summary, open(os.path.join(W, "summary.json"), "w"), indent=1)
json.dump({p: list(v) for p, v in verdicts.items()},
          open(os.path.join(W, "verdicts.json"), "w"))
print("WROTE manifest.tsv, anomalies.tsv, summary.json, verdicts.json")
