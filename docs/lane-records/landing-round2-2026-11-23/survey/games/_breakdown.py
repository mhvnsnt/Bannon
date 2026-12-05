#!/usr/bin/env python3
"""Per-group breakdown: where 'same' files live, what 'missing' files are."""
import json, os, collections

BASE = os.path.expanduser("~/workspace/landing-round2-2026-11-23/survey/games")
m = json.load(open(os.path.join(BASE, "_matched.json")))

out = []
for g in sorted(set(x["group"] for x in m)):
    rows = [x for x in m if x["group"] == g]
    out.append(f"\n{'='*100}\n## {g}  ({len(rows)} files, {sum(x['size'] for x in rows)/1e6:.1f} MB)")
    # same: where?
    same = [x for x in rows if x["status"] == "same"]
    if same:
        loc = collections.Counter()
        for x in same:
            # first repo loc's tree
            trees = sorted(set(l.split(":")[0] for l in x["repo_locs"]))
            loc[" + ".join(trees)] += 1
        out.append(f" SAME {len(same)}:")
        for k, v in loc.most_common(8):
            out.append(f"   {v:6d}  {k}")
        # sample repo paths for the most common tree
        top = loc.most_common(1)[0][0].split(" + ")[0]
        samp = [x for x in same if any(l.startswith(top + ":") for l in x["repo_locs"])][:6]
        for x in samp:
            rp = [l for l in x["repo_locs"] if l.startswith(top + ":")][0]
            out.append(f"     e.g. {x['path']}  ->  {rp}")
    diff = [x for x in rows if x["status"] == "differs"]
    if diff:
        out.append(f" DIFFERS {len(diff)} ({sum(x['size'] for x in diff)/1e6:.1f} MB):")
        for x in diff[:25]:
            out.append(f"   {x['size']:>10d} {x['path']}  | repo basename at: {x['repo_locs'][0] if x['repo_locs'] else '?'}")
        if len(diff) > 25:
            out.append(f"   ... +{len(diff)-25} more")
    miss = [x for x in rows if x["status"] == "missing"]
    if miss:
        out.append(f" MISSING {len(miss)} ({sum(x['size'] for x in miss)/1e6:.1f} MB):")
        # by subdir (first 2 components after group)
        sub = collections.Counter()
        subb = collections.Counter()
        for x in miss:
            parts = x["path"].split("/")
            key = "/".join(parts[1:3]) if len(parts) > 2 else "(root)"
            sub[key] += 1
            subb[key] += x["size"]
        for k, v in sub.most_common(20):
            out.append(f"   {v:6d} files {subb[k]/1e6:10.1f} MB  {k}")
        # biggest missing files
        big = sorted(miss, key=lambda x: -x["size"])[:12]
        out.append("   biggest missing:")
        for x in big:
            out.append(f"     {x['size']:>12d}  {x['path']}")
        # by extension
        ext = collections.Counter()
        extb = collections.Counter()
        for x in miss:
            e = os.path.splitext(x["path"])[1].lower() or "(none)"
            ext[e] += 1
            extb[e] += x["size"]
        out.append("   by extension: " + ", ".join(f"{e}:{c}({extb[e]/1e6:.0f}MB)" for e, c in ext.most_common(12)))

with open(os.path.join(BASE, "_breakdown.txt"), "w") as f:
    f.write("\n".join(out))
print("wrote _breakdown.txt", len(out), "lines")
