#!/usr/bin/env python3
"""reconcile_manual.py — replicate scripts/reconcile_src_dist.cjs steps 2-5 for base e3cec610,
skipping only the history walk (base 58ed2fd1 is already established by PR #208 + the script's
own header). Same merge (git merge-file --diff3), same checks, same conflict policy (DIST wins).
Usage: python3 reconcile_manual.py [--resolve] [--write]
  (no flags)  dry run: build + merge + report conflicts, write nothing but merged_*.html
  --resolve   resolve conflicts to DIST (after inspection) + verify resolved == committed dist
  --write     also regenerate + verify the reconciled src (writes reconciled_src.html)
"""
import json, os, subprocess, sys

W = os.path.expanduser("~/workspace/bannon-arenas-shows/arenas/reconcile")
I = W + "/inputs"
MARKER = "<!--@BANNON_MODULES@-->\n"

cur_dist = open(f"{I}/cur_dist.html").read()
cur_src = open(f"{I}/cur_src.html").read()
base_dist = open(f"{I}/base_dist.html").read()
man = json.load(open(f"{I}/modules/manifest.json"))
mods = "".join(open(f"{I}/modules/{m['file']}").read() for m in man["modules"])
print(f"modules inlined: {[m['file'] for m in man['modules']]} ({len(mods)} bytes)")
assert cur_src.count(MARKER) == 1, f"marker count {cur_src.count(MARKER)}"
cur_build = cur_src.replace(MARKER, mods)
print(f"curDist {len(cur_dist.splitlines())} lines, fresh build {len(cur_build.splitlines())} lines, base {len(base_dist.splitlines())} lines")
assert cur_build != cur_dist, "already in sync?!"

os.makedirs(W + "/merge", exist_ok=True)
open(f"{W}/merge/ours_dist.html", "w").write(cur_dist)
open(f"{W}/merge/base.html", "w").write(base_dist)
open(f"{W}/merge/theirs_srcbuild.html", "w").write(cur_build)
r = subprocess.run(["git", "merge-file", "-p", "--diff3", "-L", "dist", "-L", "base", "-L", "src-build",
                    f"{W}/merge/ours_dist.html", f"{W}/merge/base.html", f"{W}/merge/theirs_srcbuild.html"],
                   capture_output=True, text=True)
merged = r.stdout
open(f"{W}/merge/merged.html", "w").write(merged)
print(f"merge-file exit: {r.returncode} (number of conflicts)")
n_conf = merged.count("<<<<<<< dist")
print(f"conflict markers: {n_conf}")
if r.returncode == 0:
    print("CLEAN MERGE (no conflicts)")
    resolved = merged
else:
    # show a summary of each conflict region (first line of each side)
    lines = merged.split("\n")
    i = 0
    k = 0
    while i < len(lines):
        if lines[i].startswith("<<<<<<< dist"):
            k += 1
            j = i + 1
            d0 = lines[j][:100] if j < len(lines) else ""
            while not lines[j].startswith("||||||| base"):
                j += 1
            b0 = lines[j + 1][:100] if j + 1 < len(lines) else ""
            while not lines[j].startswith("======="):
                j += 1
            s0 = lines[j + 1][:100] if j + 1 < len(lines) else ""
            print(f"  C{k}: dist|{d0}|| base|{b0}|| src|{s0}")
            i = j
        i += 1
    if "--resolve" not in sys.argv:
        print("dry run — inspect merge/merged.html, then re-run with --resolve")
        sys.exit(0)
    # resolve to DIST (same as the logos lane's resolve_conflicts.py)
    out = []
    i = 0
    n = 0
    while i < len(lines):
        if lines[i].startswith("<<<<<<< dist"):
            n += 1
            j = i + 1
            dl = []
            while not lines[j].startswith("||||||| base"):
                dl.append(lines[j]); j += 1
            while not lines[j].startswith("======="):
                j += 1
            j += 1
            while not lines[j].startswith(">>>>>>> src-build"):
                j += 1
            out.extend(dl)
            i = j + 1
        else:
            out.append(lines[i]); i += 1
    resolved = "\n".join(out)
    assert "<<<<<<< " not in resolved and ">>>>>>> " not in resolved and "|||||||" not in resolved
    print(f"resolved {n} conflicts to DIST")
open(f"{W}/merge/resolved.html", "w").write(resolved)
# the key check: resolved dist must be byte-identical to the committed dist
if resolved == cur_dist:
    print("RESOLVED == COMMITTED DIST (byte-identical, +0/-0). The shipped game is unchanged.")
else:
    d = subprocess.run(["diff", f"{W}/merge/ours_dist.html", f"{W}/merge/resolved.html"],
                       capture_output=True, text=True).stdout
    add = sum(1 for l in d.split("\n") if l.startswith(">"))
    dele = sum(1 for l in d.split("\n") if l.startswith("<"))
    print(f"!!! RESOLVED DIFFERS from committed dist: +{add} -{dele} — STOP, inspect before proceeding")
    open(f"{W}/merge/resolved_vs_dist.diff", "w").write(d)
    sys.exit(3)
if "--write" not in sys.argv:
    print("re-run with --resolve --write to regenerate the src")
    sys.exit(0)
# regenerate src: module block occurs exactly once in the dist -> replace with marker
hits = resolved.count(mods)
assert hits == 1, f"module block occurs {hits} times"
new_src = resolved.replace(mods, MARKER)
assert new_src.replace(MARKER, mods) == resolved, "round trip failed"
assert new_src.count(MARKER) == 1
open(f"{W}/reconciled_src.html", "w").write(new_src)
print(f"wrote reconciled_src.html ({len(new_src.splitlines())} lines); build(newSrc) == dist byte-exact.")
print(f"src grew by {len(new_src.splitlines()) - len(cur_src.splitlines())} lines vs committed src")
