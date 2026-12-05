#!/usr/bin/env python3
"""PC-1 manifest builder: pc1.tsv (19,999 rows) + slices.json (15 fixed slices).

Sources (from survey manifest.tsv, group PC-1):
  preview-clips/converted/vpw2/        -> teardown/virtual-pro-wrestling-2/preview-clips/converted/vpw2/
  preview-clips/converted/koc2/        -> teardown/king-of-colosseum-2/preview-clips/converted/koc2/
  preview-clips/converted/koc2-chained/-> teardown/king-of-colosseum-2/preview-clips/converted/koc2-chained/
  preview-clips/converted/koc2-phases/ -> teardown/king-of-colosseum-2/preview-clips/converted/koc2-phases/
Order in pc1.tsv: vpw2, koc2, koc2-chained, koc2-phases (smallest first).
Slices are FIXED (deterministic boundaries) so a timed-out run can be checked
against the branch tip message before any retry. Each slice <= ~300 MB and
<= ~1,500 files so one api_push.py run stays well under the ~5 min exec limit.
Phases slices split on subdir boundaries (2,927 per-move subdirs).
"""
import json, os

WS = os.path.expanduser("~/workspace")
LANE = os.path.expanduser("~/workspace/landing-round2-2026-11-23/lane-pc1")
CONV = os.path.join(WS, "preview-clips/converted")

GROUPS = [
    ("vpw2", "teardown/virtual-pro-wrestling-2/preview-clips/converted/vpw2"),
    ("koc2", "teardown/king-of-colosseum-2/preview-clips/converted/koc2"),
    ("koc2-chained", "teardown/king-of-colosseum-2/preview-clips/converted/koc2-chained"),
    ("koc2-phases", "teardown/king-of-colosseum-2/preview-clips/converted/koc2-phases"),
]

rows = []  # (src, dest, size, subgroup)
group_ranges = {}
for sub, dest_base in GROUPS:
    start = len(rows)
    d = os.path.join(CONV, sub)
    for r, _, fs in os.walk(d):
        for f in sorted(fs):
            p = os.path.join(r, f)
            rel = os.path.relpath(p, d)
            rows.append((p, f"{dest_base}/{rel}", os.path.getsize(p), sub))
    # sort within subgroup by dest path (groups phases subdirs together)
    rows[start:] = sorted(rows[start:], key=lambda t: t[1])
    group_ranges[sub] = (start, len(rows))
    n = len(rows) - start
    b = sum(x[2] for x in rows[start:])
    print(f"  {sub}: {n} files, {b} bytes")

with open(os.path.join(LANE, "pc1.tsv"), "w") as out:
    for src, dest, size, _ in rows:
        out.write(f"{src}\t{dest}\t{size}\n")
print(f"pc1.tsv: {len(rows)} rows, {sum(r[2] for r in rows)} bytes")
assert len(rows) == 19999, f"expected 19999, got {len(rows)}"
assert len({d for _, d, _, _ in rows}) == len(rows), "duplicate dests"
assert all(s.endswith(".json") for s, _, _, _ in rows), "non-json file present"
print("sanity OK: 19,999 rows, no duplicate dests, all .json")

# Fixed slices. Flat groups: split by count (~1,300 files). Phases: split by
# subdir (~488 subdirs per slice).
slices = []
def add_slice(sub, i0, i1, n_subdirs):
    sub_rows = rows[i0:i1]
    n = len(sub_rows)
    b = sum(x[2] for x in sub_rows)
    # estimated API calls: 1 blob/file + 1 tree/leaf-subdir + ~6 ancestors/root
    # + ~5 (branch/base/commit-get/commit/ref) per push invocation.
    est_calls = n + n_subdirs + 11
    sid = f"s{len(slices)+1:02d}"
    msg = (f"Round 3 PC-1 [{sid}]: land converted/{sub} "
           f"files {i0 - group_ranges[sub][0] + 1}-{i1 - group_ranges[sub][0]} "
           f"of {group_ranges[sub][1] - group_ranges[sub][0]} ({n} files)")
    slices.append({"id": sid, "subgroup": sub, "start": i0, "end": i1,
                   "files": n, "bytes": b, "est_calls": est_calls,
                   "message": msg})
    print(f"  {sid} {sub}: rows {i0}-{i1} ({n} files, {b/1e6:.1f} MB, ~{est_calls} calls)")

for sub, _ in GROUPS:
    g0, g1 = group_ranges[sub]
    if sub == "vpw2":
        add_slice(sub, g0, g1, 1)
    elif sub == "koc2-phases":
        # subdir boundaries: dest = .../koc2-phases/<move>/<file>
        bounds = [g0]
        cur = None
        for i in range(g0, g1):
            move = rows[i][1].split("/koc2-phases/")[1].split("/")[0]
            if move != cur:
                cur = move
                bounds.append(i)
        bounds.append(g1)
        # bounds[0]=g0, then one entry per subdir start; merge into 6 slices
        subdir_starts = bounds[1:-1]  # start index of each subdir (after the first)
        n_sub = len(subdir_starts) + 1
        per = (n_sub + 5) // 6
        cut_points = [g0]
        for k in range(1, 6):
            cut_points.append(subdir_starts[min(k * per, n_sub - 1)])
        cut_points.append(g1)
        for a, b in zip(cut_points, cut_points[1:]):
            n_subdirs = sum(1 for s in subdir_starts if a <= s < b) + (1 if a == g0 else 0)
            add_slice(sub, a, b, n_subdirs)
    else:
        n = g1 - g0
        per = 1300
        for a in range(g0, g1, per):
            add_slice(sub, a, min(a + per, g1), 1)

with open(os.path.join(LANE, "slices.json"), "w") as f:
    json.dump(slices, f, indent=1)
total_est = sum(s["est_calls"] for s in slices)
print(f"slices.json: {len(slices)} slices, ~{total_est} estimated API calls total")
print(f"NOTE: phases leaf trees add ~2,927 calls vs the plan's ~20,150 estimate.")
