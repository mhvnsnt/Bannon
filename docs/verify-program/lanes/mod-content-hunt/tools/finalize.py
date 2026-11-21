#!/usr/bin/env python3
"""Finalize MEGA batch 2 re-run: update manifest.json + catalog.json +
MOD_CONTENT_HUNT.md in pr_content/ (and sync the lane-dir report copy).

Reads tools/state.json (done items + landed files). Does NOT download.
Run after the driver finishes (or for a partial update mid-run).
"""
import hashlib
import json
import os
import sys
from collections import Counter

LANE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
TOOLS = os.path.join(LANE, "tools")
PR = os.path.join(LANE, "pr_content", "assets", "reference", "modhunt")

# coordinator-verified: on disk AND in the manifest, but catalog says catalog_only.
# Matched by download_url, NOT title: "IWGP Heavyweight Championship (V4)"
# has TWO catalog entries (2K25 Drive = the staged one; 2K26 MEGA = not staged)
# and title matching flipped the wrong one on 2026-11-20 (fixed by hand).
MISLABELLED = {
    "https://drive.google.com/file/d/1g32DGStsfqG9KfZL5GIOI1TVD-nBJV-p/view?usp=sharing":
        "lane downloads/pwm_champs/iwgp-heavyweight-v4-2k25.zip; "
        "staged 2026-11-19, catalog label corrected 2026-11-20",
    "https://drive.google.com/file/d/1EMgkdSpekoL5sqojzPYii74wIJi1ZyfL/view?usp=sharing":
        "lane downloads/pwm_moves/dexters-move-pack-2k26.zip; "
        "staged 2026-11-19, catalog label corrected 2026-11-20",
    "https://mega.nz/file/BZcQQZLB#AfvPia6r1TAYQfAQn1Iln7wiLIJ0pDQbE3NZvjlbz9w":
        "lane downloads/pwm_matches/Punjabi Prison.rar; "
        "staged 2026-11-19, catalog label corrected 2026-11-20",
    "https://mega.nz/file/TJRAwAhK#GKDA9Zph4bR439JiVT0E-i1Dw3ClmsqHvoXL2c0H3E8":
        "lane downloads/pwm_matches/Ultimate X.7z; "
        "staged 2026-11-19, catalog label corrected 2026-11-20",
}


def sha256(path):
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()


def fmt_bytes(n):
    if n >= 1 << 30:
        return f"{n / (1 << 30):.1f} GB"
    return f"{n / (1 << 20):.0f} MB"


def main():
    with open(os.path.join(TOOLS, "items.json")) as f:
        items = {i["id"]: i for i in json.load(f)["items"]}
    with open(os.path.join(TOOLS, "state.json")) as f:
        state = json.load(f)

    man_path = os.path.join(PR, "manifest.json")
    with open(man_path) as f:
        manifest = json.load(f)
    cat_path = os.path.join(PR, "catalog.json")
    with open(cat_path) as f:
        catalog = json.load(f)

    summary = {"added": [], "catalog_flips": [], "warnings": [],
               "failed_items": [], "quota_blocked": state.get("quota_blocked", False)}

    # --- sanity: existing manifest entries still on disk? ---
    for e in manifest["files"]:
        p = os.path.join(LANE, e["path"])
        if not os.path.exists(p):
            summary["warnings"].append(f"manifest file missing on disk: {e['path']}")
        elif os.path.getsize(p) != e["size_bytes"]:
            summary["warnings"].append(
                f"manifest size mismatch: {e['path']} disk={os.path.getsize(p)} manifest={e['size_bytes']}")

    existing_paths = {e["path"] for e in manifest["files"]}

    # --- add newly landed files ---
    by_url = {i["download_url"]: i for i in catalog["items"]}
    for iid, st in state["items"].items():
        if st.get("status") == "failed":
            summary["failed_items"].append(iid)
            continue
        if st.get("status") != "done":
            continue
        item = items[iid]
        landed = st.get("landed", {})
        for rel, size in sorted(landed.items()):
            relpath = f"{item['dest']}/{rel}"
            if relpath in existing_paths:
                continue
            full = os.path.join(LANE, relpath)
            if not os.path.exists(full):
                summary["warnings"].append(f"landed file gone: {relpath}")
                continue
            actual = os.path.getsize(full)
            entry = {"path": relpath, "title_match": item["title"],
                     "size_bytes": actual, "sha256": sha256(full)}
            manifest["files"].append(entry)
            existing_paths.add(relpath)
            summary["added"].append(entry)
        # flip the catalog item (matched by URL — titles repeat)
        cat = by_url.get(item["url"])
        if cat is None:
            summary["warnings"].append(f"no catalog entry for URL {item['url']}")
            continue
        if len(landed) == 1:
            relpath = f"{item['dest']}/{next(iter(landed))}"
            note = f"lane {relpath}; staged 2026-11-20 (MEGA batch 2 re-run)"
        else:
            note = (f"lane {item['dest']}/ ({len(landed)} files); "
                    f"staged 2026-11-20 (MEGA batch 2 re-run)")
        if cat["status"] != "staged":
            cat["status"] = "staged"
            cat["status_note"] = note
            summary["catalog_flips"].append(cat["title"])

    # --- flip the 4 mislabelled items (matched by URL, see MISLABELLED) ---
    for url, note in MISLABELLED.items():
        cat = by_url.get(url)
        if cat is None:
            summary["warnings"].append(f"mislabelled URL not in catalog: {url}")
            continue
        if cat["status"] != "staged":
            cat["status"] = "staged"
            cat["status_note"] = note
            summary["catalog_flips"].append(cat["title"])

    manifest["total_staged_bytes"] = sum(e["size_bytes"] for e in manifest["files"])
    catalog["status_counts"] = dict(Counter(i["status"] for i in catalog["items"]))

    with open(man_path, "w") as f:
        json.dump(manifest, f, indent=2)
        f.write("\n")
    with open(cat_path, "w") as f:
        json.dump(catalog, f, indent=2)
        f.write("\n")

    n_files = len(manifest["files"])
    n_bytes = manifest["total_staged_bytes"]
    summary["total_files"] = n_files
    summary["total_bytes"] = n_bytes
    summary["staged_catalog"] = catalog["status_counts"].get("staged")

    # --- update the report (lane-dir copy is the corrected source of truth) ---
    lane_md = os.path.join(LANE, "MOD_CONTENT_HUNT.md")
    with open(lane_md) as f:
        md = f.read()
    old_head = "27 files staged locally (~927 MB)"
    new_head = f"{n_files} files staged locally (~{fmt_bytes(n_bytes)})"
    assert old_head in md, "headline anchor missing"
    md = md.replace(old_head, new_head, 1)
    old_21 = "### 2.1 Staged locally (27 files, ~927 MB)"
    new_21 = f"### 2.1 Staged locally ({n_files} files, ~{fmt_bytes(n_bytes)})"
    assert old_21 in md, "2.1 anchor missing"
    md = md.replace(old_21, new_21, 1)
    old_9 = "(27 files, ~927 MB; see `manifest.json`)"
    new_9 = f"({n_files} files, ~{fmt_bytes(n_bytes)}; see `manifest.json`)"
    assert old_9 in md, "§9 anchor missing"
    md = md.replace(old_9, new_9, 1)
    anchor = "The catalog already lists every item with its URL.\n"
    assert anchor in md, "§2.3 anchor missing"
    failed = summary["failed_items"]
    outcome = (
        "**UPDATE (re-run agent, 2026-11-20): the tail finished. "
        f"{len(summary['added'])} new file(s) landed "
        f"(~{fmt_bytes(sum(e['size_bytes'] for e in summary['added']))}), "
        f"bringing the staged total to {n_files} files "
        f"(~{fmt_bytes(n_bytes)}); the catalog now marks "
        f"{catalog['status_counts'].get('staged')} items staged. "
        + ("All 20 tail items landed." if not failed and not summary["quota_blocked"]
           else f"Failed: {', '.join(failed) or 'none'}. "
           + ("MEGA transfer quota hit — remaining items not attempted."
              if summary["quota_blocked"] else ""))
        + " Tooling rebuilt in this lane dir (`tools/` — venv + scripts + "
        "state), never /tmp again.**\n")
    if "UPDATE (re-run agent, 2026-11-20)" not in md:
        md = md.replace(anchor, outcome + anchor, 1)
    with open(lane_md, "w") as f:
        f.write(md)
    # sync pr_content copy from the lane-dir copy
    with open(os.path.join(PR, "MOD_CONTENT_HUNT.md"), "w") as f:
        f.write(md)

    with open(os.path.join(TOOLS, "finalize_summary.json"), "w") as f:
        json.dump(summary, f, indent=2)
    print(json.dumps({k: v for k, v in summary.items() if k != "added"}, indent=1))
    print(f"added {len(summary['added'])} manifest entries; "
          f"total {n_files} files / {n_bytes} bytes")
    return 0


if __name__ == "__main__":
    sys.exit(main())
