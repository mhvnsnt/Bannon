#!/usr/bin/env python3
"""render_flagged.py — fetch flagged GLBs, Blender-render front+threeq
(JPEG) in the real 2K26 idle pose, delete the GLBs.

Input: a CSV with columns shipped,slug (slug = safe render basename).
Renders go to renders/<slug>_idle_front.jpg / _idle_threeq.jpg.
Resumable: skips slugs whose two renders already exist.
Blender runs once per batch (all fetched GLBs in render_glbs/).
"""
import argparse, csv, json, os, shutil, subprocess, sys

WS = os.path.expanduser("~/workspace")
WD = os.path.join(WS, "bannon-model-sweep", "scan-gap193")
sys.path.insert(0, WD)
from scan_gap import fetch_blob, is_meshopt, DECOMP_PY, DECOMP_VENV

BLENDER = os.path.join(WS, "bin", "blender-4.0.2-linux-x64", "blender")
POSE = os.path.join(WS, "bannon-newer-models-landing", "conv-ws3",
                    "idle_pose_2k26.json")


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("csvfile")
    ap.add_argument("--limit", type=int, default=0)
    args = ap.parse_args()
    rows = list(csv.DictReader(open(args.csvfile)))
    renders = os.path.join(WD, "renders")
    glbdir = os.path.join(WD, "render_glbs")
    os.makedirs(renders, exist_ok=True)
    os.makedirs(glbdir, exist_ok=True)
    todo = []
    for r in rows:
        slug = r["slug"]
        if (os.path.exists(os.path.join(renders, slug + "_idle_front.jpg"))
                and os.path.exists(os.path.join(renders, slug + "_idle_threeq.jpg"))):
            continue
        todo.append(r)
    if args.limit:
        todo = todo[:args.limit]
    print(f"render queue: {len(todo)}", flush=True)
    fetched = []
    for r in todo:
        dst = os.path.join(glbdir, r["slug"] + ".glb")
        if os.path.exists(dst):
            fetched.append(r["slug"])
            continue
        try:
            fetch_blob(r["shipped"], dst)
            if is_meshopt(dst):
                dec = dst + ".decomp.glb"
                p = subprocess.run([DECOMP_VENV, DECOMP_PY, dst, dec],
                                   capture_output=True, text=True,
                                   timeout=300)
                if p.returncode != 0:
                    raise RuntimeError("decomp failed: " + p.stderr[-200:])
                os.replace(dec, dst)
            fetched.append(r["slug"])
            print(f"fetched {r['slug']}", flush=True)
        except Exception as e:
            print(f"FETCH-FAIL {r['slug']}: {e}", flush=True)
    if not fetched:
        print("nothing to render", flush=True)
        return
    env = dict(os.environ)
    env["BANNON_IDLE_POSE"] = POSE
    env["XDG_RUNTIME_DIR"] = "/tmp/xdg-runtime"
    env.pop("WAYLAND_DISPLAY", None)
    env["LD_LIBRARY_PATH"] = os.path.join(
        WS, ".blender-libs", "usr", "lib", "x86_64-linux-gnu")
    os.makedirs("/tmp/xdg-runtime", exist_ok=True)
    cmd = ["xvfb-run", "-a", BLENDER, "-b", "--python",
           os.path.join(WD, "render_gap.py"), "--", glbdir, renders
           ] + fetched
    print("running blender:", " ".join(cmd[:6]), "...", flush=True)
    p = subprocess.run(cmd, env=env)
    print(f"blender exit {p.returncode}", flush=True)
    # delete GLBs (disk discipline)
    for slug in fetched:
        try:
            os.remove(os.path.join(glbdir, slug + ".glb"))
        except OSError:
            pass
    done = sum(1 for s in fetched
               if os.path.exists(os.path.join(renders, s + "_idle_front.jpg"))
               and os.path.exists(os.path.join(renders, s + "_idle_threeq.jpg")))
    print(f"rendered {done}/{len(fetched)}", flush=True)


if __name__ == "__main__":
    main()
