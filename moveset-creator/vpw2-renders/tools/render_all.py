#!/usr/bin/env python3
"""Batch driver: render assembled OBJs with Blender, convert to 300x400 JPEGs.

Usage: render_all.py [--only id1,id2,...] [--skip-masks] [--masks-only] [--no-blender]
  --no-blender: only do the PNG->JPEG conversion (for re-runs after tweaking conversion).

Blender env fixes (Blender 4.0.2 aborts without these):
  XDG_RUNTIME_DIR=/tmp/xdg-runtime, WAYLAND_DISPLAY unset,
  LD_LIBRARY_PATH=$HOME/workspace/.blender-libs/usr/lib/x86_64-linux-gnu, xvfb-run -a.
"""
import argparse, json, os, subprocess, sys

WD = "/home/hatch/workspace/creator-vpw2-renders"
BLENDER = os.path.expanduser("~/workspace/bin/blender-4.0.2-linux-x64/blender")

def blender_cmd(obj, prefix, head_top, chest_top, scale):
    env = dict(os.environ)
    os.makedirs("/tmp/xdg-runtime", exist_ok=True)
    env["XDG_RUNTIME_DIR"] = "/tmp/xdg-runtime"
    env.pop("WAYLAND_DISPLAY", None)
    lib = os.path.expanduser("~/workspace/.blender-libs/usr/lib/x86_64-linux-gnu")
    env["LD_LIBRARY_PATH"] = lib + ":" + env.get("LD_LIBRARY_PATH", "")
    return (["xvfb-run", "-a", BLENDER, "-b", "--python",
             f"{WD}/tools/render_obj.py", "--", obj, prefix,
             str(head_top), str(chest_top), str(scale)], env)

def convert(prefix, rid):
    from PIL import Image
    os.makedirs(f"{WD}/renders", exist_ok=True)
    for src, dst in ((f"{prefix}_full.png", f"{WD}/renders/{rid}.jpg"),
                     (f"{prefix}_head.png", f"{WD}/renders/{rid}-head.jpg")):
        if not os.path.exists(src):
            print(f"  !! missing {src}")
            return False
        im = Image.open(src)
        if im.mode == 'RGBA':
            # composite over the exact reference background sRGB (58,60,72)
            bg = Image.new('RGBA', im.size, (58, 60, 72, 255))
            bg.alpha_composite(im)
            im = bg.convert('RGB')
        else:
            im = im.convert('RGB')
        im = im.resize((300, 400), Image.LANCZOS)
        im.save(dst, 'JPEG', quality=92)
    return True

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--only', default=None)
    ap.add_argument('--skip-masks', action='store_true')
    ap.add_argument('--masks-only', action='store_true')
    ap.add_argument('--no-blender', action='store_true')
    args = ap.parse_args()

    mapping = json.load(open(f"{WD}/work/mapping.json"))
    info = json.load(open(f"{WD}/work/assemble_info.json")) if os.path.exists(
        f"{WD}/work/assemble_info.json") else {}
    only = set(args.only.split(',')) if args.only else None
    os.makedirs(f"{WD}/work/png", exist_ok=True)
    done, failed = [], []
    for rid, v in mapping.items():
        if only and rid not in only:
            continue
        if args.skip_masks and v['mask']:
            continue
        if args.masks_only and not v['mask']:
            continue
        obj = f"{WD}/assembled/{rid}.obj"
        if not os.path.exists(obj):
            print(f"SKIP {rid}: no OBJ (not assembled)")
            failed.append((rid, "no OBJ"))
            continue
        prefix = f"{WD}/work/png/{rid}"
        if not args.no_blender:
            inf = info.get(rid, {}).get('info', {})
            ht = inf.get('head_top', 172)
            ct = inf.get('chest_top', 147)
            sc = info.get(rid, {}).get('scale', 1.0)
            cmd, env = blender_cmd(obj, prefix, ht, ct, sc)
            r = subprocess.run(cmd, env=env, capture_output=True, text=True, timeout=600)
            if r.returncode != 0:
                print(f"BLENDER FAIL {rid}:\n{r.stdout[-1500:]}\n{r.stderr[-1500:]}")
                failed.append((rid, "blender exit %d" % r.returncode))
                continue
        if convert(prefix, rid):
            done.append(rid)
            print(f"OK {rid}")
        else:
            failed.append((rid, "convert failed"))
    print(f"rendered {len(done)}, failed {len(failed)}")
    for rid, e in failed:
        print(f"  !! {rid}: {e}")

if __name__ == '__main__':
    main()
