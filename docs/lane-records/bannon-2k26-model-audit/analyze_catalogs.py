#!/usr/bin/env python3
"""Wave-1 catalog analysis: enumerate bf01/bf02/bf50 catalogs.
- .mcd files by path prefix (bf01's 1,237 arena/props/belts .mcds)
- extension histogram, top-level directory histogram
- character-related paths + hidden/unusual file hunt
Output: output/catalog_analysis.json + printed summary.
"""
import gzip, json, re
from collections import Counter, defaultdict

W = "/home/hatch/workspace/bannon-2k26-model-audit"

def load_cat(name):
    with gzip.open(f"{W}/inputs/{name}-catalog.json.gz", "rt", encoding="utf-8") as f:
        return json.load(f)

def file_names(cat):
    """Normalize the catalog to a list of path strings."""
    if isinstance(cat, list):
        out = []
        for e in cat:
            if isinstance(e, str):
                out.append(e)
            elif isinstance(e, dict):
                out.append(e.get("name") or e.get("path") or e.get("filename") or str(e))
        return out
    if isinstance(cat, dict):
        # could be {files: [...]} or {path: {...}}
        if "files" in cat and isinstance(cat["files"], list):
            return file_names(cat["files"])
        return list(cat.keys())
    return []

out = {}
for name in ["bakedfile01", "bakedfile02", "bakedfile50"]:
    cat = load_cat(name)
    names = file_names(cat)
    exts = Counter()
    tops = Counter()
    for n in names:
        m = re.search(r"\.([A-Za-z0-9]{1,8})$", n)
        exts[m.group(1).lower() if m else "<noext>"] += 1
        tops[n.split("/")[0].split("\\")[0]] += 1
    out[name] = {"total": len(names), "extensions": dict(exts.most_common(40)),
                 "top_dirs": dict(tops.most_common(40)), "sample": names[:5]}
    print(f"{name}: {len(names)} files; top exts: {exts.most_common(12)}")
    print(f"  top dirs: {tops.most_common(15)}")

# ---- bf01 .mcd deep dive ----
bf01 = file_names(load_cat("bakedfile01"))
mcds = [n for n in bf01 if n.lower().endswith(".mcd")]
print(f"\nbf01 .mcd files: {len(mcds)}")
mcd_prefix = Counter()
for n in mcds:
    parts = re.split(r"[/\\]", n)
    mcd_prefix["/".join(parts[:2]) if len(parts) > 1 else parts[0]] += 1
print("mcd path prefixes:", mcd_prefix.most_common(25))
# any .mcd NOT under arena/props/belts-ish paths?
suspect = [n for n in mcds if not re.search(r"arena|prop|belt|ring|stage|crowd|weapon|chair|table|ladder|env|set", n, re.I)]
print("mcd outside arena/props/belts pattern:", len(suspect))
for n in suspect[:30]:
    print("  ", n)

# ---- character-related paths anywhere in bf01 ----
char_pat = re.compile(r"char|superstar|wrestler|roster|persona|referee|announcer|gm_|manager|trainer", re.I)
char_paths = [n for n in bf01 if char_pat.search(n)]
print(f"\nbf01 character-related paths: {len(char_paths)}")
for n in char_paths[:40]:
    print("  ", n)

# ---- hidden/unusual hunt: dev/test/unused/odd names ----
odd_pat = re.compile(r"test|dev|debug|unused|old|backup|temp|placeholder|dummy|hidden|secret|cut|unused|proto|wip|sample", re.I)
odd = [n for n in bf01 if odd_pat.search(n)]
print(f"\nbf01 odd/dev/test-ish paths: {len(odd)}")
for n in odd[:40]:
    print("  ", n)

# ---- .jsfb / data files in bf01 ----
jsfb = [n for n in bf01 if n.lower().endswith(".jsfb")]
print(f"\nbf01 .jsfb files: {len(jsfb)}")
for n in jsfb[:30]:
    print("  ", n)

# ---- bf02 full listing (197 files, small) ----
bf02 = file_names(load_cat("bakedfile02"))
print(f"\nbf02 files ({len(bf02)}):")
for n in sorted(bf02):
    print("  ", n)

out["bf01_mcd_total"] = len(mcds)
out["bf01_mcd_prefixes"] = dict(mcd_prefix.most_common(25))
out["bf01_mcd_outside_arena_props"] = suspect
out["bf01_char_paths"] = char_paths
out["bf01_odd_paths"] = odd
out["bf01_jsfb"] = jsfb
out["bf02_files"] = sorted(bf02)
json.dump(out, open(f"{W}/output/catalog_analysis.json", "w"), indent=1)
print("\nwrote output/catalog_analysis.json")
