#!/usr/bin/env python3
"""Round-3 S2: re-verify S1's 418-JPG proof against CURRENT repo heads.
Method A (S1's 2nd method, zero extra API calls): re-encode each local JPG
as base64 wrapped at 76 cols + newline, git-blob-sha the encoding, compare
to the repo's .b64.00 blob SHA from the fresh arcade tree.
Method B: direct git-blob-sha comparison of local JPG vs every plain JPG
blob in the fresh arcade/webup/main moveset-creator trees.
Validates the encoder against S1's headshot_match.txt (196 matches)."""
import base64, hashlib, json, os

WS = os.path.expanduser("~/workspace")
HERE = os.path.dirname(os.path.abspath(__file__))

def gsha(data):
    return hashlib.sha1(b"blob %d\0" % len(data) + data).hexdigest()

def b64_encode(data):
    """base64, wrapped at 76 cols, newline after every line incl. last.
    (matches `base64` CLI output; size check: 8763B -> 11684 chars + 154 NL = 11838)"""
    b = base64.b64encode(data).decode()
    return ("\n".join(b[i:i+76] for i in range(0, len(b), 76)) + "\n").encode()

def load_tree(fn):
    d = json.load(open(os.path.join(HERE, "_trees", fn)))
    return d["head"], {e["path"]: e["sha"] for e in d["tree"] if e["type"] == "blob"}

arc_head, arcade = load_tree("tree_mc_arcade_14f9b18a7e.json")
wu_head, webup = load_tree("tree_mc_webup_c5b5d1ab63.json")
mn_head, main = load_tree("tree_mc_main_882ed15b30.json")

# repo .b64.00 map: app/headshots/<name>.jpg -> blob sha
b64map = {}
for p, s in arcade.items():
    if p.endswith(".b64.00"):
        b64map[p[:-len(".b64.00")]] = s
print(f"repo .b64 originals (arcade): {len(b64map)}")

# plain-JPG blob sha -> repo path (all 3 branches; arcade wins ties)
jpg_sha2path = {}
for tree, tag in ((main, "main"), (webup, "web-upgrade"), (arcade, "arcade")):
    for p, s in tree.items():
        if p.lower().endswith((".jpg", ".jpeg")):
            jpg_sha2path[s] = f"{tag}:moveset-creator/{p}"
print(f"plain JPG blobs in repo mc trees: {len(jpg_sha2path)}")

# all-blob sha -> path for arcade mc (for arena-texture + general dupe checks)
arc_sha2path = {s: f"arcade:moveset-creator/{p}" for p, s in arcade.items()}

def classify_set(label, base_dir, subdirs=("headshots", "portraits")):
    """Returns list of dicts per file."""
    out = []
    for sub in subdirs:
        d = os.path.join(WS, base_dir, sub)
        if not os.path.isdir(d):
            print(f"  [{label}] {sub}: DIR MISSING")
            continue
        for f in sorted(os.listdir(d)):
            if not f.lower().endswith(".jpg"):
                continue
            p = os.path.join(d, f)
            data = open(p, "rb").read()
            key = f"app/{sub}/{f}"
            enc_sha = gsha(b64_encode(data))
            b64_match = b64map.get(key) == enc_sha
            plain_match = jpg_sha2path.get(gsha(data))
            out.append({"rel": f"{base_dir}/{sub}/{f}", "key": key,
                        "size": len(data), "sha256": hashlib.sha256(data).hexdigest(),
                        "gsha": gsha(data), "b64_match": b64_match,
                        "plain_match": plain_match})
    return out

# --- validate encoder against S1's 196 matches ---
hs_match = set(open(os.path.expanduser(
    "~/workspace/landing-round2-2026-11-23/survey/creator/headshot_match.txt")).read().split())
v2 = classify_set("v2", "moveset-creator-v2/app")
print(f"\nv2 files: {len(v2)}")
enc_ok = sum(1 for r in v2 if r["key"] in hs_match and r["b64_match"])
enc_bad_match = [r["key"] for r in v2 if r["key"] in hs_match and not r["b64_match"]]
enc_bad_nonmatch = [r["key"] for r in v2 if r["key"] not in hs_match and r["b64_match"]]
print(f"encoder validation vs S1 headshot_match.txt: {enc_ok}/196 S1-matches reproduce; "
      f"false-neg={len(enc_bad_match)} false-pos={len(enc_bad_nonmatch)}")
if enc_bad_match: print("  false-neg:", enc_bad_match[:5])
if enc_bad_nonmatch: print("  false-pos:", enc_bad_nonmatch[:5])

v2_dupe = [r for r in v2 if r["b64_match"] or r["plain_match"]]
v2_land = [r for r in v2 if not r["b64_match"] and not r["plain_match"]]
print(f"v2: DUPE {len(v2_dupe)} (b64-match {sum(1 for r in v2 if r['b64_match'])}, "
      f"plain-jpg-match {sum(1 for r in v2 if r['plain_match'])})  LAND {len(v2_land)}")
print(f"  LAND bytes: {sum(r['size'] for r in v2_land)}  DUPE bytes: {sum(r['size'] for r in v2_dupe)}")
pm = [r for r in v2 if r["plain_match"]]
if pm:
    print(f"  plain-jpg matches (first 5): {[(r['key'], r['plain_match']) for r in pm[:5]]}")

# --- other copies ---
sw = classify_set("switcher", "moveset-creator-switcher/app")
v2_by_key = {r["key"]: r for r in v2}
sw_same_v2 = sum(1 for r in sw if v2_by_key.get(r["key"], {}).get("sha256") == r["sha256"])
print(f"\nswitcher: {len(sw)} files, identical to v2: {sw_same_v2}")

ap = classify_set("app-copy", "preview-clips/app-copy/app")
ap_same_v2 = sum(1 for r in ap if v2_by_key.get(r["key"], {}).get("sha256") == r["sha256"])
ap_b64 = sum(1 for r in ap if r["b64_match"])
print(f"app-copy: {len(ap)} files, identical to v2: {ap_same_v2}, b64-match: {ap_b64}")

li = classify_set("live-images", "arcade-handoffs-2026-11-22/live-images")
li_b64 = sum(1 for r in li if r["b64_match"])
li_plain = sum(1 for r in li if r["plain_match"])
li_same_v2 = sum(1 for r in li if v2_by_key.get(r["key"], {}).get("sha256") == r["sha256"])
print(f"live-images: {len(li)} files, b64-match: {li_b64}, plain-jpg-match: {li_plain}, identical to v2: {li_same_v2}")
li_nonb64 = [r for r in li if not r["b64_match"]]
if li_nonb64:
    print(f"  live-images NOT matching b64 ({len(li_nonb64)}): {[r['key'] for r in li_nonb64[:10]]}")

# features/v91 third encodes (portraits only, 12 each)
for variant in ("moveset-creator-features", "moveset-creator-v91"):
    rows = classify_set(variant, f"{variant}/app", subdirs=("portraits",))
    same_v2 = sum(1 for r in rows if v2_by_key.get(r["key"], {}).get("sha256") == r["sha256"])
    b64m = sum(1 for r in rows if r["b64_match"])
    print(f"{variant}: {len(rows)} portraits, identical to v2: {same_v2}, b64-match: {b64m}")

# features vs v91 identical?
feat = {r["key"]: r["sha256"] for r in classify_set("f", "moveset-creator-features/app", subdirs=("portraits",))}
v91 = {r["key"]: r["sha256"] for r in classify_set("v", "moveset-creator-v91/app", subdirs=("portraits",))}
print(f"features==v91 portraits: {sum(1 for k in feat if feat[k]==v91.get(k))}/{len(feat)}")

# app-copy arena textures vs landed arcade arena textures
n_match = n_total = 0
for f in sorted(os.listdir(os.path.join(WS, "preview-clips/app-copy/app/arena/textures"))):
    p = os.path.join(WS, "preview-clips/app-copy/app/arena/textures", f)
    if not os.path.isfile(p): continue
    n_total += 1
    if gsha(open(p, "rb").read()) in arc_sha2path: n_match += 1
print(f"\napp-copy arena textures: {n_match}/{n_total} byte-identical to landed arcade blobs")

json.dump({"v2": v2, "switcher": sw, "app_copy": ap, "live_images": li},
          open(os.path.join(HERE, "jpg_analysis.json"), "w"), indent=1)
print("\nwrote jpg_analysis.json")
