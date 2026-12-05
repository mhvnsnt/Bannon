#!/usr/bin/env python3
"""Build manifest.tsv: per-file status + action + recommended destination."""
import json, os, subprocess

BASE = os.path.expanduser("~/workspace/landing-round2-2026-11-23/survey/games")
WS = os.path.expanduser("~/workspace")
m = json.load(open(os.path.join(BASE, "_matched.json")))

B_MAIN = "Bannon@main"
B_WU = "Bannon@muse/web-upgrade"
B_WARC = "Bannon@muse/wrestling-arcade"
WH_MAIN = "western-heart@main"

def rel_after(path, group):
    return path[len(group) + 1:]

def decide(x):
    """Return (action, destination, notes)."""
    g, p, st = x["group"], x["path"], x["status"]
    r = rel_after(p, g)
    if st == "same":
        dest = x["repo_locs"][0] if x["repo_locs"] else "?"
        return ("same", dest, "")
    # ---- ps2-arcade ----
    if g == "ps2-arcade":
        if p.endswith("nav2-B-circle.png"):
            return ("land-update", f"{B_MAIN}:docs/evidence/vm-sweep-2026-11-21/ps2test/nav2-B-circle.png",
                    "repo blob is 0 bytes; local has the real image")
        if p.endswith("nav2-A-up.png"):
            return ("skip-stale", "", "repo has newer Nov 21 capture (98,603 B vs local 98,654 B)")
        return ("land", f"{B_MAIN}:docs/evidence/vm-sweep-2026-11-21/ps2test/{os.path.basename(p)}", "")
    # ---- toukon-english ----
    if g == "toukon-english":
        return ("land", f"{WH_MAIN}:teardown/toukon-retsuden/work/{os.path.basename(p)}",
                "WORKLOG references work/nav5-*.png")
    # ---- vpw2-english-complete ----
    if g == "vpw2-english-complete":
        if r.startswith("beta3-text/") or r.startswith("still-jp/"):
            return ("land", f"{WH_MAIN}:teardown/virtual-pro-wrestling-2/english-complete/work/{r}", "")
        if r == "clean-text/0068.txt":
            return ("land", f"{WH_MAIN}:teardown/virtual-pro-wrestling-2/english-complete/work/clean-text/0068.txt",
                    "do NOT overwrite text/0068.txt (repo has a different 6,925 B variant); diff first")
        if r.startswith("beta3-") and r.endswith(".bin"):
            return ("land", f"{WH_MAIN}:teardown/virtual-pro-wrestling-2/english-complete/work/{r}", "")
        if r == "beta3-survey.json":
            return ("land", f"{WH_MAIN}:teardown/virtual-pro-wrestling-2/english-complete/work/beta3-survey.json", "")
        if r in ("tools/akitext", "tools/aki_lzss"):
            return ("skip-upstream", "", "compiled binaries; C sources already in repo english-complete/tools/")
        if r == "temp_out.lzss":
            return ("skip-junk", "", "temp file")
        if r.endswith((".z64", ".zip")):
            return ("drive", "", "ROM/archive binary; Drive + manifest (note: english-complete.z64 already in GitHub as precedent)")
        return ("land", f"{WH_MAIN}:teardown/virtual-pro-wrestling-2/english-complete/work/{r}", "")
    # ---- koc2-english ----
    if g == "koc2-english":
        if "squashfs-root" in r or r.endswith(".AppImage"):
            return ("skip-junk", "", "upstream PCSX2 binary / its extraction")
        if r.startswith("pcsx2/bios/"):
            return ("drive", "", "PS2 BIOS firmware; Drive + manifest")
        if r.startswith("pcsx2/memcards/"):
            return ("skip-junk", "", "regenerable test memcards")
        if r in ("work/KC2FIRE.000.test", "work/built/KC2FIRE-f.000"):
            return ("drive", "", "244 MB built AFS archive; Drive + manifest (rebuildable via kc2_rebuild.py)")
        dest_root = f"{WH_MAIN}:teardown/king-of-colosseum-2/english"
        if r.startswith("tools/") or r.startswith("data/") or r.startswith("docs/") \
           or r.startswith("work/") or r.startswith("sources/") or r == "WORKLOG.md":
            return ("land", f"{dest_root}/{r}", "")
        if r.startswith("pcsx2/shots/"):
            return ("land", f"{dest_root}/pcsx2/shots/{os.path.basename(p)}", "QA evidence for the English patch")
        if r.startswith("pcsx2/"):
            return ("land", f"{dest_root}/pcsx2/{os.path.basename(p)}", "")
        return ("land", f"{dest_root}/{r}", "")
    # ---- koc2-vpw2-moveside ----
    if g == "koc2-vpw2-moveside":
        if "/sources/" in p or r.startswith("sources/"):
            if r.endswith("rosterdb-movesets.json"):
                return ("skip-dupe", "", "identical to work/koc2-rosterdb.json (land that copy)")
            return ("skip-upstream", "", "vendored public clone (VPWStudio/vpw2-decomp/kactusken/etc.); documented in SOURCES.md")
        if r == "work/koc2-rosterdb.json":
            return ("land", f"{B_MAIN}:assets/moves/vpw2-koc2/source/work/koc2-rosterdb.json", "")
        if r.startswith("anim-side-by-side/"):
            sub = r[len("anim-side-by-side/"):]
            return ("land", f"{B_MAIN}:assets/moves/vpw2-koc2/source/anim-side-by-side/{sub}", "")
        return ("land", f"{B_MAIN}:assets/moves/vpw2-koc2/source/{r}", "")
    # ---- no-mercy-reextract ----
    if g == "no-mercy-reextract":
        if r in ("full-rom/tools/anim_extract.py", "full-rom/tools/extract_all_models.py",
                 "full-rom/tools/extract_textures.py"):
            return ("land-update", f"{WH_MAIN}:teardown/wwf-no-mercy/tools/{os.path.basename(p)}",
                    "local Nov 19 newer than repo Oct 19/24; diff first (small path-handling deltas)")
        if r in ("full-rom/tools/wh_analyze_nomercy.py", "full-rom/tools/wh_caw_parse.py",
                 "full-rom/tools/wh_extract_all_anims.py"):
            return ("land", f"{WH_MAIN}:teardown/wwf-no-mercy/tools/{os.path.basename(p)}", "distinct wh_ variant")
        if r.startswith("full-rom/tools/wh_") or r.startswith("full-rom/tools/wm_"):
            return ("skip-dupe", "", "identical to a wh_ or plain version being landed")
        if r in ("full-rom/work/fixups.py", "full-rom/work/full_pass.py",
                 "full-rom/work/game_data.py", "full-rom/work/phaseA.py"):
            return ("skip-stale", "", "work/tools-rewired/ versions already in repo are newer")
        if r == "mapping/MOVE-ANIM-MAP.md":
            return ("skip-stale", "", "Bannon main copy newer (Nov 21 sweep)")
        if r == "work/FORMAT.md":
            return ("skip-stale", "", "Bannon web-upgrade copy newer (Nov 22)")
        if r == "work/extract_all_anims_w3c.py":
            return ("skip-stale", "", "wh vpw2 copy newer (Nov 19 16:06Z)")
        if r == "retarget-research/manifest.json":
            return ("skip-stale", "", "superseded by wh animations/manifest.json (W3c re-extract Nov 19 13:12Z)")
        if r == "work/manifest-old.json":
            return ("skip-dupe", "", "identical to retarget-research/manifest.json (itself stale)")
        if r == "full-rom/reference/wh_assembly_manifest.json":
            return ("skip-stale", "", "wh arenas/assembly_manifest.json newer (Nov 19 14:09Z, PR #1759)")
        if r.startswith("fresh-clone/") or r.startswith("work/guards/"):
            return ("skip-junk", "", "scratch copy of western-heart repo / guard scripts; live versions in repo")
        if r.startswith("work/pr17") and r.endswith("-body.md"):
            return ("skip-junk", "", "PR bodies already on GitHub (#1758-61 merged, #1762 open)")
        if r.endswith(".err"):
            return ("skip-junk", "", "error log")
        if r.endswith(".z64"):
            return ("drive", "", "ROM binary; Drive + manifest (dup of no-mercy-rom/ copy — one Drive copy)")
        if r.startswith("work/"):
            return ("land", f"{WH_MAIN}:teardown/wwf-no-mercy/misc/{os.path.basename(p)}", "")
        return ("land", f"{WH_MAIN}:teardown/wwf-no-mercy/{r}", "")
    # ---- no-mercy-rom ----
    if g == "no-mercy-rom":
        return ("drive", "", "ROM binary; Drive + manifest (.z64 dups reextract/run/ copy)")
    # ---- duckstation ----
    if g == "duckstation":
        return ("skip-upstream", "", "upstream AppImage; re-downloadable from DuckStation releases (version unrecorded)")
    # ---- emulatorjs-upstream ----
    if g == "emulatorjs-upstream":
        if "4.2.3" in r:
            return ("skip-upstream", "", "exact release recorded in arcade/emulatorjs/VERSION.md (sha256 matches); binaries never in git per that file")
        return ("skip-upstream", "", "prerelease archive; add a version-record entry to arcade/emulatorjs/VERSION.md instead (see plan)")
    # ---- godwithin-sources ----
    if g == "godwithin-sources":
        if r.startswith("sources/mdickie/archives/") and r.endswith(".rar"):
            return ("land", f"{B_MAIN}:docs/godwithin-sources/sources/mdickie/archives/{os.path.basename(p)}", "")
        if r == "sources/mdickie/archives/hardtime_code.zip":
            return ("skip-dupe", "", "identical to sourcecodes/hardtime_code.zip")
        if "/extracted/sourcecodes/" in r:
            return ("land", f"{B_MAIN}:docs/godwithin-sources/sources/mdickie/sourcecodes/{os.path.basename(p)}", "")
        if "/extracted/archives/" in r:
            return ("skip-dupe", "", "identical to sourcecodes/ copy")
        if r.startswith("sources/mdickie/guides/"):
            return ("land", f"{B_MAIN}:docs/godwithin-sources/sources/mdickie/guides/{os.path.basename(p)}", "")
        if r.startswith("sources/bethesda/xedit/"):
            sub = r[len("sources/bethesda/xedit/"):]
            return ("land", f"{B_MAIN}:docs/godwithin-sources/sources/bethesda/xedit-dist/{sub}",
                    "partial xEdit distribution (no main exe); kept apart from the 510-file source checkout")
        return ("land", f"{B_MAIN}:docs/godwithin-sources/sources/{r}", "")
    # ---- godwithin-build ----
    if g == "godwithin-build":
        if r in ("brick/BANNON_GODWITHIN_WE_DW.js", "data/devilwithin.json", "data/we-v180.json",
                 "docs/GOD_WITHIN_WE_DEVILWITHIN.md", "verify/harness.cjs"):
            return ("skip-stale", "", "pre-landing input; main has newer post-landing versions (commit 8044e5334+)")
        return ("land", f"{B_MAIN}:tools/godwithin-we-dw/landing-record/{os.path.basename(p)}", "landing record")
    # ---- godwithin-we-devilwithin ----
    if g == "godwithin-we-devilwithin":
        return ("land", f"{B_MAIN}:docs/godwithin-sources/we-devilwithin/{r}", "")
    # ---- wrestling-full-pull ----
    if g == "wrestling-full-pull":
        if r.endswith("CONVERSION-NOTE.md"):
            return ("skip-stale", "", "repo copy newer (Nov 19 13:48Z commit 4e342c4df)")
        if r == "xix/animations/FORMAT.md":
            return ("land", f"{B_MAIN}:assets/moves/wmxix-animations-FORMAT.md", "")
        if r == "xix/moves/wmxix-specials-99.md":
            return ("land", f"{B_MAIN}:assets/moves/wmxix-specials-99.md", "")
        if r == "xix/moves/DEDUPE-NOTE.md":
            return ("land", f"{B_MAIN}:assets/moves/wmxix-dedupe-note.md", "")
        if r == "xix/caw-parts/CAW-NOTE.md":
            return ("land", f"{B_MAIN}:assets/creation/wmxix-caw-note.md", "")
        if r == "gh_list.py":
            return ("land", f"{B_MAIN}:tools/gh_list.py", "")
        return ("land", f"{B_MAIN}:assets/moves/{r}", "")
    # ---- 2k26-extraction ----
    if g == "2k26-extraction":
        if r.startswith("arena-defs/"):
            return ("land", f"{B_WU}:2k26-raw/extracted/2k26/arena-defs/{os.path.basename(p)}", "")
        return ("land", f"{B_WU}:docs/2k26-arena-extraction/{r}", "")
    # ---- 2k26-preextracted-hunt ----
    if g == "2k26-preextracted-hunt":
        if r.startswith("downloads/") or r.startswith("extracted/"):
            return ("bannon-side", "", "Bannon-side overlap (.mcd/.dds conversions + mod packs); NOT planned here — see plan")
        return ("land", f"{B_WU}:docs/2k26-preextracted-hunt/{r}", "hunt report/tooling/manifest (arcade-side)")
    # ---- pac-toolchain ----
    if g == "pac-toolchain":
        return ("land", f"{B_MAIN}:tools/pac-toolchain/{r}", "")
    # ---- koc2-disk-decision ----
    if g == "koc2-disk-decision":
        if r in ("play-ps2-orig.html", "play-ps2-repo.html"):
            return ("land", f"{B_WARC}:arcade/research/ps2/{r}", "PS2 player variant; arcade-side")
        return ("land", f"{WH_MAIN}:teardown/king-of-colosseum-2/disk-decision/{r}", "")
    # ---- koc2-download-link ----
    if g == "koc2-download-link":
        return ("land", f"{WH_MAIN}:teardown/king-of-colosseum-2/download-link/WORKLOG.md", "")
    # ---- koc2-newer-models ----
    if g == "koc2-newer-models":
        return ("land", f"{B_MAIN}:docs/2k26-newer-models/{r}", "")
    # ---- koc2-bodytex-map ----
    if g == "koc2-bodytex-map":
        return ("land", f"{WH_MAIN}:teardown/king-of-colosseum-2/bodytex-map/{r}", "")
    # ---- uvpw-reverse-engineering ----
    if g == "uvpw-reverse-engineering":
        if r == "UVPW_DESIGN.md":
            return ("land", f"{B_MAIN}:docs/northstars/UVPW_DESIGN.md", "")
        if r.startswith("work/wb/"):
            return ("land", f"{B_MAIN}:docs/northstars/sources/uvpw/wayback/{os.path.basename(p)}", "Wayback captures of tweets")
        if r.startswith("work/wb_gack/"):
            return ("land", f"{B_MAIN}:docs/northstars/sources/uvpw/wayback-gack/{os.path.basename(p)}", "Wayback captures (Gackdaw)")
        if r == "work/crit100.html":
            return ("land", f"{B_MAIN}:docs/northstars/sources/uvpw/wayback/crit100.html", "")
        if r in ("work/transcribe_setup.sh", "work/transcribe_crit100.py", "work/transcribe_chunks.py"):
            return ("land", f"{B_MAIN}:docs/northstars/sources/uvpw/tools/{os.path.basename(p)}", "")
        if r.endswith(".vtt"):
            return ("land", f"{B_MAIN}:docs/northstars/sources/uvpw/transcripts/{os.path.basename(p)}", "")
        return ("skip-junk", "", "transient yt-dlp artifact (.err/.log/.done/_capt_url)")
    # ---- fallback ----
    return ("land", f"TODO:{p}", "no rule — needs a destination decision")

rows = []
for x in m:
    action, dest, notes = decide(x)
    rows.append({"path": x["path"], "size": x["size"], "sha256": x["sha256"],
                 "status": x["status"], "action": action, "dest": dest, "notes": notes})

# dangling symlinks in koc2-vpw2-moveside
out = subprocess.run(["find", os.path.join(WS, "koc2-vpw2-moveside"), "-type", "l"],
                     capture_output=True, text=True).stdout.splitlines()
ndang = 0
for p in sorted(out):
    target = os.path.realpath(p)
    exists = os.path.exists(p)
    rel = os.path.relpath(p, WS)
    rows.append({"path": rel, "size": 0, "sha256": "DANGLING",
                 "status": "dangling" if not exists else "symlink-ok",
                 "action": "dangling",
                 "dest": "",
                 "notes": f"symlink -> {os.readlink(p)}; target {'MISSING' if not exists else 'exists'}"})
    if not exists:
        ndang += 1
print(f"symlinks enumerated: {len(out)}, dangling: {ndang}")

rows.sort(key=lambda r: (r["path"]))
with open(os.path.join(BASE, "manifest.tsv"), "w") as f:
    f.write("local_path\tsize_bytes\tsha256\tstatus\taction\tdestination\tnotes\n")
    for r in rows:
        f.write("%s\t%d\t%s\t%s\t%s\t%s\t%s\n" % (
            r["path"], r["size"], r["sha256"], r["status"], r["action"],
            r["dest"], r["notes"].replace("\t", " ")))

import collections
print("\n== action summary ==")
c = collections.Counter(r["action"] for r in rows)
cb = collections.Counter()
for r in rows:
    cb[r["action"]] += r["size"]
for k in sorted(c):
    print(f"  {k:14s} {c[k]:6d} files {cb[k]/1e6:12.1f} MB")
print(f"  TOTAL {len(rows)} rows")
print("\n== land/land-update by destination repo ==")
cd = collections.Counter()
cdb = collections.Counter()
for r in rows:
    if r["action"] in ("land", "land-update"):
        repo = r["dest"].split(":")[0]
        cd[repo] += 1
        cdb[repo] += r["size"]
for k in sorted(cd):
    print(f"  {k:40s} {cd[k]:6d} files {cdb[k]/1e6:10.1f} MB")
print("\n== land/land-update by group ==")
cg = collections.Counter()
cgb = collections.Counter()
for r in rows:
    if r["action"] in ("land", "land-update"):
        cg[r["path"].split("/")[0]] += 1
        cgb[r["path"].split("/")[0]] += r["size"]
for k in sorted(cg):
    print(f"  {k:28s} {cg[k]:6d} files {cgb[k]/1e6:10.1f} MB")
print("\n== drive by group ==")
dg = collections.Counter()
dgb = collections.Counter()
for r in rows:
    if r["action"] == "drive":
        dg[r["path"].split("/")[0]] += 1
        dgb[r["path"].split("/")[0]] += r["size"]
for k in sorted(dg):
    print(f"  {k:28s} {dg[k]:6d} files {dgb[k]/1e6:10.1f} MB")
print("\n== TODO destinations (need decision) ==")
for r in rows:
    if r["dest"].startswith("TODO"):
        print("  ", r["path"])
