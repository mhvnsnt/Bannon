#!/usr/bin/env python3
"""SURVEY LANE 4 — Part B: compare local inventory vs repo trees, emit manifest.tsv.

Status values: same | differs | missing | repo-only | survey-only | paused | drive
- same: blob sha matches the repo blob at the mapped destination
- differs: path exists in repo but blob sha differs
- missing: destination path absent from repo (or destination dir absent)
- repo-only: in repo tree but no local file (reported per group, not per file)
- survey-only / paused / drive: group-level disposition, no repo comparison
"""
import json
import os

HERE = os.path.dirname(os.path.abspath(__file__))

# local relpath -> repo path mapping for the round-1 groups.
# Returns (repo_tree_key, repo_path) or None if no repo destination.
def map_google_pro_max(rel):
    rest = rel[len("google-pro-max/"):]
    if rest.startswith("images/"):
        name = rest[len("images/"):]
        if name.startswith("media-generation-"):
            return None  # sidecar — no repo destination
        if name in ("nwc-arena-bw.png", "nwc-logo-bw.png"):
            return ("branding@nwc-branch", "assets/branding/" + name)
        return ("branding@web-upgrade", "assets/branding/" + name)
    if rest == "report.md":
        return ("fullsweep@web-upgrade", "docs/full-sweep-2026-11-21/report.md")
    return ("fullsweep@web-upgrade", "docs/full-sweep-2026-11-21/" + rest)


def map_kishin(rel):
    return ("kishin@web-upgrade", "docs/" + rel)


def map_nwc(rel):
    rest = rel[len("nwc-souled-out-study/"):]
    if rest == "NWC-ARENA-SPEC.md":
        return ("PROBE:nwc-spec@nwc-branch", "docs/nwc-arena-spec.md")
    if rest in ("nwc-arena-boombox.png", "nwc-arena-souled-out.png"):
        return ("branding@nwc-branch", "assets/branding/" + rest)
    return None  # media-generation sidecars — no repo destination


def map_handoffs(rel):
    # only docs/handoffs/*.md map to the repo; the rest is staging/scripts
    if rel.startswith("arcade-handoffs-2026-11-22/docs/handoffs/"):
        name = rel[len("arcade-handoffs-2026-11-22/docs/handoffs/"):]
        return ("HANDOFFS", "docs/handoffs/" + name)
    return ("LOCAL-ONLY", None)


def map_western_heart(rel):
    # working docs at the repo root of western-heart (skip .git — already excluded)
    rest = rel[len("western-heart-sourcing-rule/"):]
    if "/" in rest:
        return ("LOCAL-ONLY", None)
    return ("western-heart@main-root", rest)


def main():
    inv = json.load(open(os.path.join(HERE, "inventory.json")))
    trees = json.load(open(os.path.join(HERE, "repo_trees.json")))
    T = trees["trees"]
    P = trees["probes"]

    def tree_files(key):
        t = T.get(key, {})
        return t.get("files", {}) if t.get("exists") else {}

    # handoffs: union of the three branches' trees (report which branch has it)
    handoff_trees = {}
    for tag in ("wrestling-arcade", "main", "web-upgrade"):
        handoff_trees[tag] = tree_files(f"handoffs@{tag}")

    rows = []  # (local_path, size, sha256, dest, status, note)
    group_stats = {}

    def record(group, f, dest, status, note=""):
        rows.append((f["path"], f["size"], f["sha256"], dest, status, note))

    def compare(group, f, tree_key, repo_path, dest_label):
        if tree_key.startswith("PROBE:"):
            want = P.get(tree_key[len("PROBE:"):])
            if want is None:
                record(group, f, dest_label, "missing", "probe 404")
            elif want == f["blob_sha"]:
                record(group, f, dest_label, "same", "")
            else:
                record(group, f, dest_label, "differs", "blob sha differs")
            return
        files = tree_files(tree_key)
        if repo_path in files:
            if files[repo_path] == f["blob_sha"]:
                record(group, f, dest_label, "same", "")
            else:
                record(group, f, dest_label, "differs", "blob sha differs")
        else:
            record(group, f, dest_label, "missing", "path absent from repo tree")

    for group, g in sorted(inv["groups"].items()):
        if not g["exists"]:
            group_stats[group] = {"exists": False}
            continue
        dest = g["dest"]
        base = g["base"]
        for f in g["files"]:
            rel = f["path"]
            if group == "google-pro-max":
                m = map_google_pro_max(rel)
                if m is None:
                    record(group, f, "— (no repo destination; runtime sidecar)", "missing",
                           "media-generation sidecar, never landed")
                else:
                    tk, rp = m
                    compare(group, f, tk, rp, f"Bannon:{rp}@{base if 'nwc' not in tk else 'muse/land-nwc-bw-2026-11-23'}")
            elif group == "kishin-references":
                tk, rp = map_kishin(rel)
                compare(group, f, tk, rp, f"Bannon:{rp}@muse/web-upgrade")
            elif group == "nwc-souled-out-study":
                m = map_nwc(rel)
                if m is None:
                    record(group, f, "— (no repo destination; runtime sidecar)", "missing",
                           "media-generation sidecar, never landed")
                else:
                    tk, rp = m
                    compare(group, f, tk, rp, f"Bannon:{rp}@muse/land-nwc-bw-2026-11-23")
            elif group == "arcade-handoffs-2026-11-22":
                tk, rp = map_handoffs(rel)
                if tk == "HANDOFFS":
                    # check each branch
                    hits = [tag for tag, tf in handoff_trees.items()
                            if rp in tf and tf[rp] == f["blob_sha"]]
                    present = [tag for tag, tf in handoff_trees.items() if rp in tf]
                    if hits:
                        record(group, f, f"Bannon:{rp}@{','.join(hits)}", "same",
                               f"present on {','.join(hits)}")
                    elif present:
                        record(group, f, f"Bannon:{rp}@{','.join(present)}", "differs",
                               "present but blob differs")
                    else:
                        record(group, f, f"Bannon:{rp}@muse/wrestling-arcade (proposed)", "missing",
                               "docs/handoffs absent from all 3 Bannon branches")
                else:
                    record(group, f, "— (staging/scripts/logs; see plan)", "survey-only",
                           "push staging for merged PR #359 / work scripts")
            elif group == "western-heart-sourcing-rule":
                tk, rp = map_western_heart(rel)
                if tk == "LOCAL-ONLY":
                    record(group, f, "— (subdirectory; see plan)", "survey-only", "")
                else:
                    compare(group, f, tk, rp, f"western-heart:{rp}@main")
            elif g["repo"] in ("DRIVE", "PAUSED", "SURVEY-ONLY"):
                record(group, f, dest, g["repo"].lower(),
                       "paused/survey-only/Drive candidate — no repo comparison")
            else:
                # Unlanded-group default: compare against the probed candidate
                # dest dir when it exists; otherwise every file is missing.
                cand_key = f"cand:{dest}"
                cand = T.get(cand_key, {})
                repo_path = f"{dest}/{rel.split('/', 1)[1]}"
                dest_label = f"Bannon:{repo_path}@{base}"
                if cand.get("exists"):
                    compare(group, f, cand_key, repo_path, dest_label)
                else:
                    record(group, f, dest_label, "missing",
                           "destination dir absent from repo (candidate probe)")
        # group stats
        gr = [r for r in rows if r[0].split("/")[0] == group]
        from collections import Counter
        group_stats[group] = {
            "exists": True,
            "files": len(gr),
            "total_bytes": g["total_bytes"],
            "status_counts": dict(Counter(r[4] for r in gr)),
            "bytes_by_status": {s: sum(r[1] for r in gr if r[4] == s)
                                for s in set(r[4] for r in gr)},
        }

    # top-level files: no repo comparison (decision items) — record as survey-only
    for f in inv["toplevel"]:
        rows.append((f["path"], f["size"], f["sha256"],
                     "— (see plan: MPersona / snapshot-sync decision items)",
                     "survey-only", "top-level file"))

    # repo-only detection for verified trees
    repo_only = {}
    for key in ("kishin@web-upgrade", "fullsweep@web-upgrade",
                "branding@web-upgrade", "branding@nwc-branch"):
        files = tree_files(key)
        mapped = set()
        for r in rows:
            d = r[3]
            if d.startswith("Bannon:"):
                mapped.add(d.split("Bannon:", 1)[1].split("@")[0])
        repo_only[key] = sorted(set(files) - mapped)
    for tag in ("wrestling-arcade", "main", "web-upgrade"):
        files = handoff_trees[tag]
        mapped = set(r[3].split("Bannon:", 1)[1].split("@")[0]
                     for r in rows if r[3].startswith("Bannon:docs/handoffs/"))
        repo_only[f"handoffs@{tag}"] = sorted(set(files) - mapped)

    with open(os.path.join(HERE, "manifest.tsv"), "w") as fh:
        fh.write("local_path\tsize_bytes\tsha256\trecommended_destination\tstatus\tnote\n")
        for r in rows:
            fh.write("\t".join(str(x) for x in r) + "\n")

    summary = {"group_stats": group_stats, "repo_only": repo_only,
               "total_rows": len(rows)}
    with open(os.path.join(HERE, "compare.json"), "w") as fh:
        json.dump(summary, fh, indent=1)
    print(f"manifest.tsv: {len(rows)} rows")
    for g, s in sorted(group_stats.items()):
        print(f"{g}: {s}")
    print("repo_only:", {k: v for k, v in repo_only.items() if v})


if __name__ == "__main__":
    main()
