#!/usr/bin/env python3
"""Plot the Jolt ragdoll verification trace (test_jolt --csv out.csv).

    python3 tools/harness/jolt_drop_plot.py jolt_drop.csv jolt_drop.png

Two panels: pelvis height over time for both ragdolls (A drops 0.3 m and must
settle standing; B stands still), and the foot impact speed recorded by the
contact listener (the drop landing spike). The CSV has no rows for t = 2-4 s
(the hit test, elbow test and weld calm write no samples), so the traces are
plotted as separate segments with the gap left blank — no line is drawn
across it.
"""
import csv
import sys

import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt

csv_path, png_path = sys.argv[1], sys.argv[2]

t, pa, pb, imp = [], [], [], []
with open(csv_path, newline="") as f:
    for row in csv.DictReader(f):
        t.append(float(row["t"]))
        pa.append(float(row["pelvisA_y"]))
        pb.append(float(row["pelvisB_y"]))
        imp.append(float(row["footImpactA"]))

# Contiguous segments: split wherever the time gap exceeds 2 steps, so the
# unsampled 2-4 s window (hit/elbow/calm) is left blank instead of bridged
# by a straight line.
def segments(xs, ys):
    out, sx, sy = [], [xs[0]], [ys[0]]
    for i in range(1, len(xs)):
        if xs[i] - xs[i - 1] > 2 * (1.0 / 120.0):
            out.append((sx, sy))
            sx, sy = [], []
        sx.append(xs[i])
        sy.append(ys[i])
    out.append((sx, sy))
    return out

fig, (ax1, ax2) = plt.subplots(2, 1, figsize=(9, 6), sharex=True)
fig.suptitle("Bannon ragdoll on Jolt 5.7.0 — drop + settle + lift (test_jolt)")

for k, (sx, sy) in enumerate(segments(t, pa)):
    ax1.plot(sx, sy, color="#e8a33d", label="A pelvis (100 kg, drops 0.3 m)" if k == 0 else None)
for k, (sx, sy) in enumerate(segments(t, pb)):
    ax1.plot(sx, sy, color="#4aa3e8", label="B pelvis (80 kg, stands still)" if k == 0 else None)
ax1.axhline(0.95, color="#888", linestyle="--", linewidth=1, label="rest pelvis height 0.95 m")
ax1.set_ylabel("pelvis height (m)")
ax1.legend(loc="lower right", fontsize=9)
ax1.grid(alpha=0.3)

for sx, sy in segments(t, imp):
    ax2.plot(sx, sy, color="#d95d5d", linewidth=1)
ax2.set_ylabel("foot impact (m/s)")
ax2.set_xlabel("time (s)")
ax2.grid(alpha=0.3)

fig.tight_layout()
fig.savefig(png_path, dpi=140)
print(f"wrote {png_path} ({len(t)} samples)")
