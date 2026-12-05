#!/usr/bin/env python3
"""Compare .sweep-staging files against repo dests via contents-API dir listings.
Saves listings under survey/round3/_trees/ for reuse. NEVER prints the token."""
import os, sys, json, hashlib, urllib.request
sys.path.insert(0, os.path.expanduser("~/workspace/landing-round2-2026-11-23"))
from gh_check import req

TREES = os.path.expanduser("~/workspace/landing-round2-2026-11-23/survey/round3/_trees")
WS = os.path.expanduser("~/workspace")

def blob_sha(path):
    with open(path, "rb") as f:
        data = f.read()
    return hashlib.sha1(b"blob %d\0" % len(data) + data).hexdigest()

def listing(repo, branch, path, name):
    out = os.path.join(TREES, name)
    if os.path.exists(out):
        with open(out) as f:
            return json.load(f)
    d = req(f"/repos/{repo}/contents/{path}?ref={branch}")
    with open(out, "w") as f:
        json.dump(d, f, indent=1)
    return d

def entries(d):
    # contents API returns a list for dirs, or a dict with message on error
    if isinstance(d, dict):
        return None, d.get("message", "error")
    return {e["name"]: e for e in d}, None

# (local_rel, repo, branch, repo_dir, repo_name)
CHECKS = [
    # koc2-m3-stage -> WH teardown/king-of-colosseum-2/
    (".sweep-staging/koc2-m3-stage/teardown/king-of-colosseum-2/MOVESET-FORMAT.md", "mhvnsnt/western-heart", "main", "teardown/king-of-colosseum-2", "MOVESET-FORMAT.md"),
    (".sweep-staging/koc2-m3-stage/teardown/king-of-colosseum-2/WORKLOG.md", "mhvnsnt/western-heart", "main", "teardown/king-of-colosseum-2", "WORKLOG.md"),
    (".sweep-staging/koc2-m3-stage/teardown/king-of-colosseum-2/faq-koc2-jerrold.txt", "mhvnsnt/western-heart", "main", "teardown/king-of-colosseum-2", "faq-koc2-jerrold.txt"),
    (".sweep-staging/koc2-m3-stage/teardown/king-of-colosseum-2/faq-neoseeker.html", "mhvnsnt/western-heart", "main", "teardown/king-of-colosseum-2", "faq-neoseeker.html"),
    (".sweep-staging/koc2-m3-stage/teardown/king-of-colosseum-2/data/koc2-roster-fixed.json", "mhvnsnt/western-heart", "main", "teardown/king-of-colosseum-2/data", "koc2-roster-fixed.json"),
    (".sweep-staging/koc2-m3-stage/teardown/king-of-colosseum-2/data/romanize_report.txt", "mhvnsnt/western-heart", "main", "teardown/king-of-colosseum-2/data", "romanize_report.txt"),
    (".sweep-staging/koc2-m3-stage/teardown/king-of-colosseum-2/tools/koc2_lang_toggle.py", "mhvnsnt/western-heart", "main", "teardown/king-of-colosseum-2/tools", "koc2_lang_toggle.py"),
    (".sweep-staging/koc2-m3-stage/teardown/king-of-colosseum-2/tools/toggle_patch.py", "mhvnsnt/western-heart", "main", "teardown/king-of-colosseum-2/tools", "toggle_patch.py"),
    (".sweep-staging/koc2-m3-stage/teardown/king-of-colosseum-2/work/toggle_data.json", "mhvnsnt/western-heart", "main", "teardown/king-of-colosseum-2/work", "toggle_data.json"),
    # toukon-stage -> WH teardown/toukon-retsuden/
    (".sweep-staging/toukon-stage/teardown/toukon-retsuden/BROWSER-QUEUE.md", "mhvnsnt/western-heart", "main", "teardown/toukon-retsuden", "BROWSER-QUEUE.md"),
    (".sweep-staging/toukon-stage/teardown/toukon-retsuden/WORKLOG.md", "mhvnsnt/western-heart", "main", "teardown/toukon-retsuden", "WORKLOG.md"),
    (".sweep-staging/toukon-stage/teardown/toukon-retsuden/tools/build_en_atlas.py", "mhvnsnt/western-heart", "main", "teardown/toukon-retsuden/tools", "build_en_atlas.py"),
    (".sweep-staging/toukon-stage/teardown/toukon-retsuden/tools/build_en_t2.py", "mhvnsnt/western-heart", "main", "teardown/toukon-retsuden/tools", "build_en_t2.py"),
    (".sweep-staging/toukon-stage/teardown/toukon-retsuden/tools/find_menu_calls.py", "mhvnsnt/western-heart", "main", "teardown/toukon-retsuden/tools", "find_menu_calls.py"),
    (".sweep-staging/toukon-stage/teardown/toukon-retsuden/tools/find_texptr_writes.py", "mhvnsnt/western-heart", "main", "teardown/toukon-retsuden/tools", "find_texptr_writes.py"),
    (".sweep-staging/toukon-stage/teardown/toukon-retsuden/tools/rebuild_dpac.py", "mhvnsnt/western-heart", "main", "teardown/toukon-retsuden/tools", "rebuild_dpac.py"),
    (".sweep-staging/toukon-stage/teardown/toukon-retsuden/tools/rebuild_wres.py", "mhvnsnt/western-heart", "main", "teardown/toukon-retsuden/tools", "rebuild_wres.py"),
    (".sweep-staging/toukon-stage/teardown/toukon-retsuden/tools/scan_atlas.py", "mhvnsnt/western-heart", "main", "teardown/toukon-retsuden/tools", "scan_atlas.py"),
    (".sweep-staging/toukon-stage/teardown/toukon-retsuden/tools/scan_atlas_file.py", "mhvnsnt/western-heart", "main", "teardown/toukon-retsuden/tools", "scan_atlas_file.py"),
    (".sweep-staging/toukon-stage/teardown/toukon-retsuden/tools/vgamepad.py", "mhvnsnt/western-heart", "main", "teardown/toukon-retsuden/tools", "vgamepad.py"),
    (".sweep-staging/toukon-stage/teardown/toukon-retsuden/work/pmpw-usa.cue", "mhvnsnt/western-heart", "main", "teardown/toukon-retsuden/work", "pmpw-usa.cue"),
    (".sweep-staging/toukon-stage/teardown/toukon-retsuden/work/test-fullen.cue", "mhvnsnt/western-heart", "main", "teardown/toukon-retsuden/work", "test-fullen.cue"),
    (".sweep-staging/toukon-stage/teardown/toukon-retsuden/work/test-v6.cue", "mhvnsnt/western-heart", "main", "teardown/toukon-retsuden/work", "test-v6.cue"),
    (".sweep-staging/toukon-stage/teardown/toukon-retsuden/work/testFINAL.cue", "mhvnsnt/western-heart", "main", "teardown/toukon-retsuden/work", "testFINAL.cue"),
    (".sweep-staging/toukon-stage/teardown/toukon-retsuden/work/tr1-jp/Shin Nihon Pro Wrestling - Toukon Retsuden (Japan).cue", "mhvnsnt/western-heart", "main", "teardown/toukon-retsuden/work/tr1-jp", "Shin Nihon Pro Wrestling - Toukon Retsuden (Japan).cue"),
    # creator-v8 -> Bannon arcade moveset-creator/
    (".sweep-staging/creator-v8/moveset-creator/MEASURED_GEOMETRY.md", "mhvnsnt/Bannon", "muse/wrestling-arcade", "moveset-creator", "MEASURED_GEOMETRY.md"),
    (".sweep-staging/creator-v8/moveset-creator/MEASURED_GEOMETRY_V8.md", "mhvnsnt/Bannon", "muse/wrestling-arcade", "moveset-creator", "MEASURED_GEOMETRY_V8.md"),
    (".sweep-staging/creator-v8/moveset-creator/WORKLOG.md", "mhvnsnt/Bannon", "muse/wrestling-arcade", "moveset-creator", "WORKLOG.md"),
    (".sweep-staging/creator-v8/moveset-creator/make_sbs8.py", "mhvnsnt/Bannon", "muse/wrestling-arcade", "moveset-creator", "make_sbs8.py"),
    (".sweep-staging/creator-v8/moveset-creator/shot8.js", "mhvnsnt/Bannon", "muse/wrestling-arcade", "moveset-creator", "shot8.js"),
    (".sweep-staging/creator-v8/moveset-creator/shots/v8-measure.json", "mhvnsnt/Bannon", "muse/wrestling-arcade", "moveset-creator/shots", "v8-measure.json"),
]

cache = {}
results = []
for local_rel, repo, branch, repo_dir, repo_name in CHECKS:
    key = (repo, branch, repo_dir)
    if key not in cache:
        fname = f"{repo.split('/')[1]}-{branch.replace('/', '_')}-{repo_dir.replace('/', '_')}.json"
        d = listing(repo, branch, repo_dir, fname)
        cache[key] = entries(d)
    ents, err = cache[key]
    lp = os.path.join(WS, local_rel)
    lsha = blob_sha(lp)
    size = os.path.getsize(lp)
    if ents is None:
        verdict = f"DIR-ERROR:{err}"
        rsha = ""
    elif repo_name not in ents:
        verdict = "ABSENT"
        rsha = ""
    else:
        rsha = ents[repo_name]["sha"]
        verdict = "SAME" if rsha == lsha else "DIFFERS"
    results.append((local_rel, size, lsha[:10], repo, branch, repo_dir + "/" + repo_name, verdict, rsha[:10]))
    print(f"{verdict:10s} {local_rel} ({size} B) local={lsha[:10]} repo={rsha[:10]}")

with open("sweep_compare.json", "w") as f:
    json.dump(results, f, indent=1)

# Absence check: docs/sweep-staging/ on arcade + spot checks for already-landed dotfiles
d = listing("mhvnsnt/Bannon", "muse/wrestling-arcade", "docs", "Bannon-muse_wrestling-arcade-docs.json")
ents, err = entries(d)
print("docs/ on arcade:", "ERROR " + str(err) if ents is None else ("sweep-staging present" if "sweep-staging" in ents else "no sweep-staging entry (new home clear)"))

for repo, branch, path, names in [
    ("mhvnsnt/Bannon", "main", "docs/godwithin-sources/we-devilwithin/sources/IngoHHacks_CLWEAR", [".gitignore", ".gitattributes"]),
    ("mhvnsnt/Bannon", "main", "tools/pac-toolchain/ooz", [".clang-format", ".editorconfig", ".gitignore", ".gitmodules"]),
    ("mhvnsnt/Bannon", "main", "docs/grok-declined-items/lane-jp-sourcing/pulls/VPWStudio", [".gitignore"]),
    ("mhvnsnt/Bannon", "main", "docs/expanded-moves-pull/sources/urban-reign-recomp", [".gitignore", ".gitattributes", ".recomp.json"]),
]:
    fname = f"{repo.split('/')[1]}-{branch.replace('/', '_')}-{path.replace('/', '_')}.json"
    dd = listing(repo, branch, path, fname)
    ee, err2 = entries(dd)
    if ee is None:
        print(f"SPOT {path}: ERROR {err2}")
    else:
        found = [n for n in names if n in ee]
        print(f"SPOT {path}: {len(found)}/{len(names)} present {found}")
