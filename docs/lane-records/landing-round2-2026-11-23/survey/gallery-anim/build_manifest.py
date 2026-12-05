import hashlib, json, os

WS = os.path.expanduser("~/workspace")
OUTDIR = os.path.join(WS, "landing-round2-2026-11-23/survey/gallery-anim")
os.makedirs(OUTDIR, exist_ok=True)

# --- repo reference trees (authoritative, truncated=False) ---
def load_tree(path, prefix):
    t = json.load(open(path))
    assert t.get("truncated") in (False, None), path
    return {prefix + e["path"]: e["sha"] for e in t.get("tree", []) if e["type"] == "blob"}
wu_gallery = load_tree("/tmp/wu_gallery.json", "docs/gallery/")
wu_evidence = load_tree("/tmp/wu_evidence.json", "docs/evidence/")
arcade = json.load(open("/tmp/tree_muse_wrestling-arcade.json"))
arcade_paths = {e["path"]: e["sha"] for e in arcade.get("tree", []) if e["type"] == "blob"}
repo = dict(wu_gallery); repo.update(wu_evidence)  # web-upgrade paths we can verify exactly

DIRS = ["version-gallery","anim-perfect-rigs","anim-real-models","anim-perfect-check",
        "anim-real-check","anim-proof-check","showme-sheets","nakamura-side-by-side",
        "vpw2-hidden25-renders","rope_fix_evidence","ppp-visuals"]

def skip(rel):
    parts = rel.split("/")
    if "__pycache__" in parts or ".git" in parts or "node_modules" in parts: return True
    if rel.endswith(".pyc"): return True
    if rel.startswith("nakamura-side-by-side/work/koc2-video/egl-extract/"): return True
    return False

def hashes(p):
    h256 = hashlib.sha256(); h1 = hashlib.sha1()
    size = os.path.getsize(p)
    h1.update(b"blob %d\0" % size)
    with open(p, "rb") as f:
        for c in iter(lambda: f.read(1 << 20), b""):
            h256.update(c); h1.update(c)
    return size, h256.hexdigest(), h1.hexdigest()

files = []  # (local_rel, size, sha256, gitsha)
skipped = 0
for d in DIRS:
    base = os.path.join(WS, d)
    for root, _, names in os.walk(base):
        for n in names:
            p = os.path.join(root, n)
            rel = os.path.relpath(p, WS)
            if skip(rel):
                skipped += 1; continue
            size, s256, gsha = hashes(p)
            files.append({"local": rel, "size": size, "sha256": s256, "gitsha": gsha})
print(f"enumerated {len(files)} files, skipped {skipped} junk")

# --- dup detection: anim-real-models scripts/clips identical to shared/ ---
shared_by_sha = {}
for f in files:
    if f["local"].startswith("anim-perfect-rigs/shared/"):
        shared_by_sha[f["sha256"]] = f["local"]
videos_by_sha = {}
for f in files:
    if f["local"].startswith("anim-perfect-rigs/videos/"):
        videos_by_sha[f["sha256"]] = f["local"]

def dest_and_status(f):
    rel = f["local"]
    top, rest = rel.split("/", 1)
    # returns (dest, status, note)
    if top == "ppp-visuals":
        return ("HOLD — not Bannon (PPP project)", "hold", "PPP Physique-Lab verification visuals; route to PPP lane, do not land in Bannon")
    if top == "vpw2-hidden25-renders":
        return ("DRIVE — ROMs, never GitHub", "drive", "N64 ROM / zip; model+texture+tool sources already gone (empty dirs, only .pyc left)")
    if top == "version-gallery":
        return (f"docs/gallery/{rest}", None, "")
    if top == "showme-sheets":
        return (f"docs/gallery/showme/{rest}", None, "")
    if top == "anim-perfect-check":
        return (f"docs/evidence/anim-proof/checks/perfect-check/{rest}", None, "")
    if top == "anim-real-check":
        return (f"docs/evidence/anim-proof/checks/real-check/{rest}", None, "")
    if top == "anim-proof-check":
        return (f"docs/evidence/anim-proof/checks/proof-check/{rest}", None, "")
    if top == "anim-perfect-rigs":
        if rest.startswith("videos/"):
            return (f"docs/evidence/anim-proof/{rest[7:]}", None, "")
        if rest.startswith("part-b/videos/"):
            return ("— (dup of videos/)", "dup-local", f"byte-identical to {videos_by_sha.get(f['sha256'],'anim-perfect-rigs/videos/…')}")
        if rest in ("REPORT.md",):
            return ("docs/evidence/anim-proof/reports/perfect-rigs-REPORT.md", None, "")
        if rest == "blender.sh":
            return ("tools/animation/anim-retarget/blender.sh", None, "")
        if rest.startswith("shared/"):
            sub = rest[7:]
            if sub.startswith(("koc2-clips-v12/", "vpw2-clips-v13/")):
                return (f"tools/animation/anim-retarget/clips/{sub}", None, "")
            return (f"tools/animation/anim-retarget/{sub}", None, "")
        if rest.startswith("part-a/"):
            sub = rest[7:]
            if sub in ("REPORT.md", "WORKLOG.md"):
                return (f"docs/evidence/anim-proof/reports/part-a-{sub}", None, "")
            if sub.endswith("_flipped.glb"):
                return (f"docs/evidence/anim-proof/rigs/part-a/{sub}", None, "final re-rigged 2K26 rig (render input)")
            if sub.startswith(("frames/", "frames-check/")):
                return ("DRIVE — bulk frame dumps", "drive", "per-frame verification dumps")
            if sub.startswith("checks/"):
                return (f"docs/evidence/anim-proof/checks/part-a/{sub[7:]}", None, "")
            if sub.startswith(("koc2-clips-2k26", "vpw2-clips-2k26")):
                return (f"tools/animation/anim-retarget/part-a/clips/{sub}", None, "")
            if sub.endswith((".glb", ".map.json")):
                return ("DRIVE — intermediate rig variant", "drive", "superseded pipeline stage; final is *_flipped.glb")
            return (f"tools/animation/anim-retarget/part-a/{sub}", None, "")
        if rest.startswith("part-b/"):
            sub = rest[7:]
            if sub in ("REPORT.md", "WORKLOG.md"):
                return (f"docs/evidence/anim-proof/reports/part-b-{sub}", None, "")
            if sub.startswith("rigs/"):
                return (f"docs/evidence/anim-proof/rigs/part-b/{sub[5:]}", None, "final native-rig model" + (" (pre-fusion variant, documented)" if "prefusion" in sub else ""))
            if sub.startswith("renders/"):
                return ("DRIVE — bulk frame dumps", "drive", "per-frame render dumps")
            if sub.startswith("evidence/"):
                return (f"docs/evidence/anim-proof/evidence/part-b/{sub[9:]}", None, "")
            if sub.startswith(("koc2-clips/", "vpw2-clips/")):
                return (f"tools/animation/anim-retarget/part-b/clips/{sub}", None, "")
            if sub.startswith("scripts/"):
                return (f"tools/animation/anim-retarget/part-b/{sub}", None, "")
            return (f"tools/animation/anim-retarget/part-b/{sub}", None, "")
    if top == "anim-real-models":
        if rest.startswith("videos/"):
            return (f"docs/evidence/anim-proof/{rest[7:]}", None, "")
        if rest in ("REPORT.md", "WORKLOG.md"):
            return (f"docs/evidence/anim-proof/reports/real-models-{rest}", None, "")
        if rest == "pac_nxt_neville_flipped.glb":
            return ("docs/evidence/anim-proof/rigs/real-models/pac_nxt_neville_flipped.glb", None, "final flipped Neville (render input)")
        if rest.startswith("renders/"):
            return ("DRIVE — bulk frame dumps", "drive", "per-frame render dumps")
        if rest.endswith(".png"):
            return (f"docs/evidence/anim-proof/checks/real-models/{rest}", None, "")
        if rest.startswith(("koc2-clips-v12/", "vpw2-clips-v13/")) or rest.endswith((".py", ".json")):
            if f["sha256"] in shared_by_sha:
                return ("— (dup of shared/)", "dup-local", f"byte-identical to {shared_by_sha[f['sha256']]}")
            return (f"tools/animation/anim-retarget/real-models/{rest}", None, "DIFFERS from shared/ copy — pre-fix flip_2k26.py" if rest == "flip_2k26.py" else "")
        return (f"tools/animation/anim-retarget/real-models/{rest}", None, "")
    if top == "nakamura-side-by-side":
        if rest.startswith("WORKLOG"):
            return (f"docs/evidence/nakamura-sbs/{rest}", None, "")
        if rest.startswith("renders/"):
            return (f"docs/evidence/nakamura-sbs/{rest}", None, "")
        if rest.startswith("clips/2k26/"):
            return ("DRIVE — raw 2K26 motion dumps", "drive", "4 × .clips binary dumps, 2K26 half source data")
        if rest.startswith("clips/"):
            return (f"docs/evidence/nakamura-sbs/{rest}", None, "pass-1 mislabeled set, kept for provenance" if "anims_pass1_mislabeled" in rest else "")
        if rest.startswith("work/"):
            sub = rest[5:]
            if sub.startswith(("frames/", "frames-koc2-real/", "verify/", "koc2-video/verify/tmp/")):
                return ("DRIVE — bulk frame dumps", "drive", "intermediate frame dumps")
            if sub.startswith("koc2-video/test/"):
                return ("DRIVE — golden-frame test set", "drive", "golden-real frame set")
            return (f"docs/evidence/nakamura-sbs/work/{sub}", None, "")
    return ("UNCLASSIFIED", "missing", "no rule matched — needs a decision")

rows = []
for f in files:
    dest, status, note = dest_and_status(f)
    if status is None:
        if dest in repo:
            status = "same" if repo[dest] == f["gitsha"] else "differs"
        elif dest in arcade_paths:
            status = "same" if arcade_paths[dest] == f["gitsha"] else "differs"
            note = (note + " | present on muse/wrestling-arcade").strip(" |")
        else:
            status = "missing"
    rows.append((f["local"], f["size"], f["sha256"], dest, status, note))

# repo-only rows: repo paths in scope with no local counterpart
local_dests = {r[3] for r in rows if r[4] in ("same", "differs", "missing")}
repo_only = []
for prefix in ("docs/gallery/", "docs/evidence/anim-proof/", "docs/evidence/ropefix_2026-11-19/"):
    for p, sha in repo.items():
        if p.startswith(prefix) and p not in local_dests:
            repo_only.append(p)
for p in sorted(repo_only):
    rows.append(("(repo-only)", 0, "", p, "repo-only", "in muse/web-upgrade, no local counterpart" + ("; local sheets-v2/ is empty" if p.startswith("docs/gallery/sheets-v2/") else "") + ("; local rope_fix_evidence/ is empty" if p.startswith("docs/evidence/ropefix_2026-11-19/") else "")))

rows.sort(key=lambda r: (r[0].split("/")[0], r[0]))
with open(os.path.join(OUTDIR, "manifest.tsv"), "w") as fh:
    fh.write("local_path\tsize_bytes\tsha256\trecommended_destination\tstatus\tnote\n")
    for r in rows:
        fh.write("\t".join(str(x) for x in r) + "\n")

import collections
print("total rows:", len(rows))
agg = collections.defaultdict(lambda: [0, 0])
for r in rows:
    agg[r[4]][0] += 1; agg[r[4]][1] += r[1]
for k, v in sorted(agg.items()):
    print(f"{k}: {v[0]} files, {v[1]/1e6:.1f} MB")
# per-group github-bound
gh = collections.defaultdict(lambda: [0, 0])
for r in rows:
    if r[4] == "missing":
        gh[r[0].split("/")[0]][0] += 1; gh[r[0].split("/")[0]][1] += r[1]
print("--- missing (GitHub-bound) by dir:")
for k, v in sorted(gh.items()):
    print(f"  {k}: {v[0]} files, {v[1]/1e6:.1f} MB")
dv = collections.defaultdict(lambda: [0, 0])
for r in rows:
    if r[4] == "drive":
        dv[r[0].split("/")[0]][0] += 1; dv[r[0].split("/")[0]][1] += r[1]
print("--- drive by dir:")
for k, v in sorted(dv.items()):
    print(f"  {k}: {v[0]} files, {v[1]/1e6:.1f} MB")
print("--- differs/same rows:")
for r in rows:
    if r[4] in ("same", "differs"): print("  ", r[4], r[0], "->", r[3])
print("--- unclassified:", [r for r in rows if r[3]=="UNCLASSIFIED"])
json.dump({"agg": {k: v for k, v in agg.items()}}, open("/tmp/manifest_agg.json", "w"))
