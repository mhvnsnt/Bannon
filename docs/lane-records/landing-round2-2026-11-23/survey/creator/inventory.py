#!/usr/bin/env python3
"""READ-ONLY survey v2: inventory 8 creator workdirs, compare vs repo trees
(muse/wrestling-arcade primary, muse/web-upgrade secondary), emit manifest.tsv.
No repo writes. Uses previously fetched tree JSONs only (no API calls).

Routing rules (see LANDING-PLAN.md for rationale):
- Variant app code (app.js/index.html/styles.css/WORKLOG.md) that DIFFERS from
  the repo's live app goes to moveset-creator/archive/<variant>/, never
  overwriting the live app (repo already holds the newest switcher app.js).
- Agreed data (roster.json + 7 wrestlers, identical in all 4 variants) lands
  once from v2 at the live path; other variants' copies are SKIP (dupe).
- Headshot/portrait JPGs: SKIP — repo holds originals as .b64 chunks
  (196 byte-identical, 222 smaller re-encodes, 12 features/v91 third encodes).
- koc2 renders/ + obj/ + elf/ -> DRIVE + manifest (regenerable / not products).
- .bak/.v9base, run logs, pr-staging, snapshot-sync metadata -> SKIP.
- Content-dedupe: same (destination, sha256) lands once, canonical source v2.
"""
import hashlib, json, os

WS = os.path.expanduser("~/workspace")
HERE = os.path.dirname(os.path.abspath(__file__))

DIRS = [
    "moveset-creator-v2", "moveset-creator", "moveset-creator-features",
    "moveset-creator-switcher", "moveset-creator-v91", "moveset-variants",
    "creator-koc2-renders", "creator-vpw2-renders",
]
# canonical-source priority for dedupe (earlier wins)
PRIORITY = {"moveset-creator-v2": 0, "moveset-creator-features": 1,
            "moveset-creator-v91": 2, "moveset-creator-switcher": 3,
            "moveset-creator": 4, "moveset-variants": 5,
            "creator-koc2-renders": 6, "creator-vpw2-renders": 7}
ARCHIVE_NAME = {"moveset-creator-v2": "v2", "moveset-creator": "v1",
                "moveset-creator-features": "features",
                "moveset-creator-switcher": "switcher",
                "moveset-creator-v91": "v91"}

MAP = {
    "moveset-creator-v2": "moveset-creator/",
    "moveset-creator": "moveset-creator/",
    "moveset-creator-features": "moveset-creator/",
    "moveset-creator-switcher": "moveset-creator/",
    "moveset-creator-v91": "moveset-creator/",
    "moveset-variants": "moveset-creator/variants/",
    "creator-koc2-renders": "moveset-creator/koc2-renders/",
    "creator-vpw2-renders": "moveset-creator/vpw2-renders/",
}

SKIP_DIRS = {".git", "__pycache__", "node_modules", ".chrome-profile",
             ".chrome-profile-pw"}

# files that must never overwrite the live app when they differ from repo
ARCHIVE_FILES = {"app/app.js", "app/index.html", "app/styles.css",
                 "WORKLOG.md", "shot6.js"}

def load_tree(fn, prefix):
    t = json.load(open(os.path.join(HERE, fn)))
    return {prefix + e["path"]: e["sha"] for e in t["tree"] if e["type"] == "blob"}

def main():
    arcade = {}
    for fn, prefix in [("tree_mc_arcade.json", "moveset-creator/"),
                       ("tree_models_arcade.json", "models/"),
                       ("tree_assets_arcade.json", "assets/"),
                       ("tree_imports_arcade.json", "imports/"),
                       ("tree_workspace_arcade.json", "workspace/"),
                       ("tree_public_arcade.json", "public/"),
                       ("tree_app_arcade.json", "app/")]:
        arcade.update(load_tree(fn, prefix))
    webup = load_tree("tree_mc_webup.json", "moveset-creator/")
    hs_match = set()
    hs_path = os.path.join(HERE, "headshot_match.txt")
    if os.path.exists(hs_path):
        hs_match = set(open(hs_path).read().split())

    rows = []
    matched_local = set()
    for d in DIRS:
        base = os.path.join(WS, d)
        for root, subdirs, files in os.walk(base):
            subdirs[:] = [s for s in subdirs if s not in SKIP_DIRS]
            for f in sorted(files):
                p = os.path.join(root, f)
                rel = os.path.relpath(p, WS)
                sub = os.path.relpath(p, base)
                dest = MAP[d] + sub
                data = open(p, "rb").read()
                size = len(data)
                sha256 = hashlib.sha256(data).hexdigest()
                gsha = hashlib.sha1(b"blob %d\0" % size + data).hexdigest()
                note = ""
                if dest in arcade:
                    matched_local.add(dest)
                    status = "same" if arcade[dest] == gsha else "differs"
                elif dest in webup:
                    status = "same-wu" if webup[dest] == gsha else "differs-wu"
                    note = "in web-upgrade only, not in arcade branch"
                else:
                    status = "missing"
                dest_out = dest
                # --- routing ---
                if d in ("moveset-creator-v2", "moveset-creator-switcher",
                         "moveset-creator-features", "moveset-creator-v91") \
                        and sub.startswith(("app/headshots/", "app/portraits/")) \
                        and sub.endswith(".jpg"):
                    key = sub
                    if d in ("moveset-creator-features", "moveset-creator-v91"):
                        # verified: 12 portraits, byte-identical between features/v91,
                        # differ from BOTH the v2 copy and the repo .b64 original
                        note = ("THIRD ENCODE: differs from v2 copy and from repo .b64 "
                                "original (smaller); repo holds best copy; SKIP")
                    elif key in hs_match:
                        note = "CONTENT-DUPE: byte-identical to repo .b64 chunk (sha256 verified); SKIP"
                    else:
                        note = ("RE-ENCODE: smaller than repo original in .b64 chunk "
                                "(same 300x300 dims); repo holds better copy; SKIP")
                    dest_out = "SKIP"
                elif d == "creator-koc2-renders" and (
                        sub.startswith("renders/") or sub.startswith("obj/") or
                        sub.startswith("elf/")):
                    kind = sub.split("/")[0]
                    if kind == "renders":
                        note = "DRIVE: bulk PNG renders, regenerable from glb/ + build_pose_render*.py + koc2_mdl_parse.py (lives in nakamura-side-by-side/work/koc2-model/ - must land in repo for regenerability); land manifest in repo"
                    elif kind == "obj":
                        note = "DRIVE: intermediate OBJs, regenerable from mdl/ + assemble_all.py + koc2_mdl_parse.py (lives in nakamura-side-by-side/work/koc2-model/ - must land in repo for regenerability); land manifest in repo"
                    else:
                        note = "DRIVE: KoC2 game ELF binary (source artifact, not a work product)"
                    dest_out = "DRIVE"
                elif f.endswith((".bak", ".v9base")):
                    note = "backup copy; git history covers it; SKIP"
                    dest_out = "SKIP"
                elif f.endswith(".log") or f.endswith(".out"):
                    note = "run log; SKIP unless lane wants diagnostics"
                    dest_out = "SKIP"
                elif "pr-staging" in sub.split(os.sep):
                    note = "snapshot-sync staging; SKIP"
                    dest_out = "SKIP"
                elif f.endswith(".muse-github-snapshot-sync.json"):
                    note = "snapshot-sync metadata; SKIP"
                    dest_out = "SKIP"
                elif d in ("moveset-creator-features", "moveset-creator-v91",
                           "moveset-creator-switcher", "moveset-creator") \
                        and sub.startswith("app/arena/"):
                    note = "DUPE of moveset-creator-v2/app/arena (land once from v2)"
                    dest_out = "SKIP (dupe)"
                elif d == "moveset-creator" and sub == "data/moveset-data.json":
                    note = "DUPE of moveset-creator/app/data/moveset-data.json (same bytes); land once at app/data"
                    dest_out = "SKIP (dupe)"
                elif d in ARCHIVE_NAME and sub in ARCHIVE_FILES and status == "differs":
                    dest_out = (f"moveset-creator/archive/{ARCHIVE_NAME[d]}/{sub}")
                    note = ("ARCHIVE: variant copy differs from repo live app; "
                            "preserved under archive/, does not overwrite live app")
                rows.append([rel, size, sha256, dest_out, status, note])

    # content-dedupe: same (destination, sha256) among landable rows -> keep
    # canonical source (lowest PRIORITY), mark the rest SKIP (dupe)
    seen = {}
    for r in sorted(rows, key=lambda r: PRIORITY.get(r[0].split("/")[0], 9)):
        if r[3] in ("SKIP", "SKIP (dupe)", "DRIVE") or r[4] not in ("missing", "differs", "differs-wu"):
            continue
        key = (r[3], r[2])
        if key in seen:
            r[3] = "SKIP (dupe)"
            r[5] = f"DUPE of {seen[key]} (same bytes, same destination); land once"
        else:
            seen[key] = r[0]

    for rp in sorted(arcade):
        if rp.startswith("moveset-creator/") and rp not in matched_local:
            rows.append(["—", 0, "", rp, "repo-only",
                         "in repo (arcade branch), no local counterpart in surveyed dirs"])

    rows.sort(key=lambda r: (r[0] == "—", r[0]))
    out = os.path.join(HERE, "manifest.tsv")
    with open(out, "w") as fh:
        fh.write("local_path\tsize_bytes\tsha256\trepo_destination\tstatus\tnotes\n")
        for r in rows:
            fh.write("\t".join(str(x) for x in r) + "\n")
    print("wrote", out, len(rows), "rows")

    from collections import Counter, defaultdict
    print("by status:", dict(Counter(r[4] for r in rows)))
    land = [r for r in rows if r[3] not in ("SKIP", "SKIP (dupe)", "DRIVE")
            and r[4] in ("missing", "differs", "differs-wu")]
    drive = [r for r in rows if r[3] == "DRIVE"]
    skip = [r for r in rows if r[3] in ("SKIP", "SKIP (dupe)")]
    same = [r for r in rows if r[4] in ("same", "same-wu")]
    print(f"GITHUB land: {len(land)} files, {sum(r[1] for r in land)/1048576:.1f} MB")
    print(f"DRIVE: {len(drive)} files, {sum(r[1] for r in drive)/1048576:.1f} MB")
    print(f"SKIP: {len(skip)} files, {sum(r[1] for r in skip)/1048576:.1f} MB")
    print(f"already in repo: {len(same)} files, {sum(r[1] for r in same)/1048576:.1f} MB")
    per = defaultdict(lambda: [0, 0])
    for r in land:
        d = r[0].split("/")[0]
        per[d][0] += 1; per[d][1] += r[1]
    for d in sorted(per):
        print(f"  github {d}: {per[d][0]} files, {per[d][1]/1048576:.1f} MB")

if __name__ == "__main__":
    main()
