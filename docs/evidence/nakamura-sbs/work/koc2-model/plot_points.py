#!/usr/bin/env python3
"""Point-cloud plot of a parsed .mdl (front/side/top) for structure checks."""
import sys
sys.path.insert(0, "/home/hatch/workspace/nakamura-side-by-side/work/koc2-model")
from koc2_mdl_parse import parse_file
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt

path = sys.argv[1]
out = sys.argv[2]
m = parse_file(path)
fig, axes = plt.subplots(1, 3, figsize=(15, 5))
colors = plt.cm.tab20.colors
for si, s in enumerate(m["sections"]):
    xs, ys, zs = [], [], []
    for p in s["packets"]:
        for v in p["verts"]:
            xs.append(v["pos"][0])
            ys.append(v["pos"][1])
            zs.append(v["pos"][2])
    c = colors[si % 20]
    axes[0].scatter(xs, ys, s=1, c=[c], label="s%d t%d" % (si, s["type"]))
    axes[1].scatter(zs, ys, s=1, c=[c])
    axes[2].scatter(xs, zs, s=1, c=[c])
axes[0].set_title("front: x vs y")
axes[0].set_aspect("equal")
axes[0].invert_yaxis()
axes[1].set_title("side: z vs y")
axes[1].set_aspect("equal")
axes[1].invert_yaxis()
axes[2].set_title("top: x vs z")
axes[2].set_aspect("equal")
axes[0].legend(markerscale=5, fontsize=6, loc="upper right")
plt.tight_layout()
plt.savefig(out, dpi=100)
print("wrote", out)
