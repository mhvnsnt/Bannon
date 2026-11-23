#!/usr/bin/env python3
"""gen_manifest.py — build the land.py manifests for the BANNON_ARENAS_2K26 payload.
Run AFTER the capture run completes (evidence dir must be full).
Usage: python3 gen_manifest.py [evidence_dir]
Writes:
  manifest_reconcile.json — commit 1 (src only, reconciled, no brick)
  manifest.json           — commit 2 (wiring: both HTML mirrors + brick + docs +
                            harness + evidence + the 57 PR #208 show images)
Defaults: evidence dir = stage/evidence
"""
import json, os, sys

W = os.path.expanduser("~/workspace/bannon-arenas-shows/arenas")
EVID = sys.argv[1] if len(sys.argv) > 1 else os.path.join(W, "stage/evidence")

# --- commit 1: reconcile (src only; dist untouched) ---
rec = [{"local": f"{W}/reconcile/reconciled_src.html", "repo": "BANNON_v150.src.html"}]
json.dump(rec, open(os.path.join(W, "manifest_reconcile.json"), "w"), indent=1)
print(f"reconcile manifest: 1 file -> manifest_reconcile.json")

# --- commit 2: wiring ---
items = [
    {"local": f"{W}/landing_dist.html", "repo": "BANNON_v150.html"},
    {"local": f"{W}/landing_src.html", "repo": "BANNON_v150.src.html"},
    {"local": f"{W}/BANNON_ARENAS_2K26.html", "repo": "tools/wwe2k26/bricks/BANNON_ARENAS_2K26.html"},
    {"local": f"{W}/BANNON_ARENAS_2K26.md", "repo": "docs/arenas/BANNON_ARENAS_2K26.md"},
    {"local": f"{W}/2k-base-mapping.json", "repo": "docs/arenas/2k-base-mapping.json"},
    {"local": f"{W}/capture_bannon_arenas.cjs", "repo": "tools/harness/capture_bannon_arenas.cjs"},
]
# show images (PR #208, byte-identical): 17 titantron + 17 logo + 17 apron + 6 floor
img_root = os.path.join(W, "images208")
n_img = 0
for show in sorted(os.listdir(os.path.join(img_root, "assets/images/shows"))):
    d = os.path.join(img_root, "assets/images/shows", show)
    if not os.path.isdir(d):
        continue
    for name in sorted(os.listdir(d)):
        if name in ("apron.png", "logo.png", "floor.png") or name.startswith("titantron."):
            items.append({"local": os.path.join(d, name),
                          "repo": f"assets/images/shows/{show}/{name}"})
            n_img += 1
assert n_img == 57, f"expected 57 show images, found {n_img}"
# evidence: every .jpg + the checkpoint json (top level only — v1/ subdir excluded)
for name in sorted(os.listdir(EVID)):
    p = os.path.join(EVID, name)
    if os.path.isfile(p) and (name.endswith(".jpg") or name == "capture_bannon_arenas.json"):
        items.append({"local": p, "repo": f"docs/arenas/img-2k26-bannon/{name}"})
missing = [i["local"] for i in items if not os.path.exists(i["local"])]
assert not missing, f"missing files: {missing}"
total = sum(os.path.getsize(i["local"]) for i in items)
json.dump(items, open(os.path.join(W, "manifest.json"), "w"), indent=1)
print(f"wiring manifest: {len(items)} files, {total/1e6:.1f} MB total -> manifest.json")
print(f"  show images: {n_img}, evidence: {sum(1 for i in items if 'img-2k26-bannon' in i['repo'])} files")
