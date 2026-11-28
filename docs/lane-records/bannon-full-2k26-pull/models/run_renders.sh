#!/bin/bash
# run_renders.sh — idle renders for the textured stock GLBs (lane (b)).
# Builds a flat symlink dir of UNIQUE geometries (71 — the 9
# __bakedfile01 twins are geometrically identical to their bf03
# counterparts) then runs render_stock.py under xvfb with the Blender
# env fixes (XDG_RUNTIME_DIR + LD_LIBRARY_PATH; persistent Blender path).
set -u
MODELS="$(cd "$(dirname "$0")" && pwd)"
cd "$MODELS" || exit 1

# Build render-in/ (flat symlinks, unique geometries only).
python3 - "$MODELS" <<'EOF'
import json, os, sys
models = sys.argv[1]
idx = json.load(open(os.path.join(models, "head", "index.json")))
rin = os.path.join(models, "render-in")
os.makedirs(rin, exist_ok=True)
# clear stale symlinks
for f in os.listdir(rin):
    p = os.path.join(rin, f)
    if os.path.islink(p):
        os.unlink(p)
n = skipped = 0
for slug, ch in sorted(idx["characters"].items()):
    seen = set()
    for att, a in sorted(ch["attires"].items()):
        base = att.replace("__bakedfile01", "")
        key = (base, a.get("tris"), a.get("meshes"))
        if key in seen:
            skipped += 1
            continue
        seen.add(key)
        src = os.path.join(models, "textured-glb", slug, att + ".glb")
        if not os.path.exists(src):
            print(f"MISSING textured GLB: {slug}/{att}")
            continue
        dst = os.path.join(rin, f"{slug}__{att}.glb")
        os.symlink(os.path.abspath(src), dst)
        n += 1
print(f"render-in: {n} symlinks, {skipped} twins skipped")
EOF

mkdir -p /tmp/xdg-runtime
export XDG_RUNTIME_DIR=/tmp/xdg-runtime
unset WAYLAND_DISPLAY
export LD_LIBRARY_PATH=$HOME/workspace/.blender-libs/usr/lib/x86_64-linux-gnu
exec xvfb-run -a /home/hatch/workspace/bin/blender-4.0.2-linux-x64/blender -b \
  --python "$MODELS/render_stock.py" -- "$MODELS/render-in" "$MODELS/renders" \
  /home/hatch/workspace/bannon-idle-rig-fix/idle_pose.json
