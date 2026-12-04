#!/usr/bin/env python3
"""rebuild_mirrors.py — rebuild landing_dist.html + landing_src.html from the
verified bases + the current brick file (BANNON_ARENAS_2K26.html).

Construction (verified byte-exact 2026-11-21): landing = base minus its
trailing '\\n</html>\\n' + brick file bytes + '</html>\\n'. The brick block in
each landing file is byte-identical to the brick file.
  dist base: reconcile/inputs/cur_dist.html (committed dist at e3cec610)
  src base:  reconcile/reconciled_src.html (reconciled src, no brick)
Also syncs stage/BANNON_v150.html + stage/BANNON_v150.src.html (the stage src
was stale at resume — v2-unfixed brick — so both are re-synced every rebuild).
Verifies: prefix byte-identical to base, brick block byte-identical, and prints
git hash-object SHAs for the land step. Run build_web.cjs --check separately
in a verify dir (see WORKLOG).
Usage: python3 rebuild_mirrors.py
"""
import hashlib, os, subprocess, sys

W = os.path.expanduser("~/workspace/bannon-arenas-shows/arenas")
BRICK = os.path.join(W, "BANNON_ARENAS_2K26.html")
TAIL = b"\n</html>\n"
TAIL2 = b"</html>\n"

def git_sha(path):
    return subprocess.check_output(["git", "hash-object", path], text=True).strip()

def build(base_path, out_path):
    base = open(base_path, "rb").read()
    brick = open(BRICK, "rb").read()
    assert base.endswith(TAIL), f"{base_path} does not end with trailing newline+</html>"
    prefix = base[:-len(TAIL)]
    out = prefix + brick + TAIL2
    open(out_path, "wb").write(out)
    # verify construction
    reread = open(out_path, "rb").read()
    assert reread[:len(prefix)] == prefix, "prefix mismatch"
    assert reread[len(prefix):len(prefix)+len(brick)] == brick, "brick block mismatch"
    assert reread.endswith(TAIL2), "tail mismatch"
    print(f"{os.path.basename(out_path)}: {len(out)} bytes, sha {git_sha(out_path)}")
    return out

def main():
    build(os.path.join(W, "reconcile/inputs/cur_dist.html"), os.path.join(W, "landing_dist.html"))
    build(os.path.join(W, "reconcile/reconciled_src.html"), os.path.join(W, "landing_src.html"))
    # sync stage (dist is the capture copy; src was stale — sync both)
    for src, dst in [("landing_dist.html", "stage/BANNON_v150.html"),
                     ("landing_src.html", "stage/BANNON_v150.src.html")]:
        data = open(os.path.join(W, src), "rb").read()
        open(os.path.join(W, dst), "wb").write(data)
        print(f"synced {dst} ({len(data)} bytes)")
    print("mirrors rebuilt + stage synced")

if __name__ == "__main__":
    main()
