#!/usr/bin/env python3
"""Batch driver for build_pose_render_tex.py: runs Blender in chunks of N
wrestlers, resuming from whatever is already rendered. Safe to re-run:
skips wrestlers whose fullcolor_png + fullcolor_head + glb_fullcolor all exist.

Usage: run_chunks_fullcolor.py <half> [chunk_size]
  half 0 = first half of the missing list, half 1 = second half
  (run two drivers concurrently, one per half).
Logs to batch_fullcolor_half<half>.log. Progress: count renders/fullcolor_png/*.png.
"""
import json
import os
import subprocess
import sys
import time

WORKDIR = "/home/hatch/workspace/creator-koc2-renders"
BLENDER = "/home/hatch/workspace/bin/blender-4.0.2-linux-x64/blender"


def missing():
    man = json.load(open(os.path.join(WORKDIR, "manifest.json")))
    out = []
    for e in man:
        rid = e["roster_id"]
        ok = (os.path.exists(os.path.join(WORKDIR, "renders", "fullcolor_png", rid + ".png"))
              and os.path.exists(os.path.join(WORKDIR, "renders", "fullcolor_head", rid + ".png"))
              and os.path.exists(os.path.join(WORKDIR, "glb_fullcolor", rid + ".glb")))
        if not ok:
            out.append(rid)
    return out


def run_chunk(ids, half, logf):
    env = dict(os.environ)
    env["XDG_RUNTIME_DIR"] = "/tmp/xdg-runtime"
    env.pop("WAYLAND_DISPLAY", None)
    env["LD_LIBRARY_PATH"] = (os.path.expanduser("~")
                              + "/workspace/.blender-libs/usr/lib/x86_64-linux-gnu")
    os.makedirs("/tmp/xdg-runtime", exist_ok=True)
    cmd = ["xvfb-run", "-a", BLENDER, "-b", "--python",
           os.path.join(WORKDIR, "build_pose_render_tex.py"), "--"] + ids
    logf.write(f"\n=== chunk {ids[0]}..{ids[-1]} ({len(ids)}) {time.strftime('%H:%M:%S')} ===\n")
    logf.flush()
    r = subprocess.run(cmd, env=env, stdout=subprocess.PIPE,
                       stderr=subprocess.STDOUT, text=True)
    for line in r.stdout.splitlines():
        if line.startswith("DONE ") or "Error" in line or "Traceback" in line or line.startswith("WROTE") or line.startswith("WARN"):
            logf.write(line + "\n")
    logf.write(f"chunk exit={r.returncode} {time.strftime('%H:%M:%S')}\n")
    logf.flush()
    return r.returncode


def main():
    half = int(sys.argv[1])
    chunk_size = int(sys.argv[2]) if len(sys.argv) > 2 else 10
    todo = missing()
    print(f"missing total: {len(todo)}", flush=True)
    mid = (len(todo) + 1) // 2
    mine = todo[:mid] if half == 0 else todo[mid:]
    print(f"half {half}: {len(mine)} wrestlers", flush=True)
    logf = open(os.path.join(WORKDIR, f"batch_fullcolor_half{half}.log"), "a")
    for i in range(0, len(mine), chunk_size):
        chunk = mine[i:i + chunk_size]
        rc = run_chunk(chunk, half, logf)
        if rc != 0:
            print(f"chunk {chunk[0]}.. FAILED exit={rc}, continuing", flush=True)
    logf.write("ALL DONE\n")
    logf.close()
    print(f"half {half} done", flush=True)


main()
