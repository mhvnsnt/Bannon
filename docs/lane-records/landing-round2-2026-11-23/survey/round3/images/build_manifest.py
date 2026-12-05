#!/usr/bin/env python3
"""Round-3 S2: build manifest.tsv + summary stats. Read-only.
Groups: A v2-418, B switcher-418, C app-copy-418, D app-copy arena tex,
E live-images-418, F features/v91 portraits, G fight-move (fresh re-scan),
H preview-clips shots, I arena-textures renders, J ppp, K concretedragon,
L hidden-25 photos, M console-screenshots, N browser download, O S2 dup-local,
P S1 SKIP-dest non-headshot images."""
import csv, hashlib, json, os
from collections import Counter, defaultdict

WS = os.path.expanduser("~/workspace")
HERE = os.path.dirname(os.path.abspath(__file__))
IMG_EXTS = (".png", ".jpg", ".jpeg", ".gif", ".webp", ".bmp", ".tif", ".tiff",
            ".svg", ".mp4", ".webm", ".mov", ".mkv", ".avi", ".m4v")

def sha256_file(p):
    h = hashlib.sha256()
    with open(p, "rb") as f:
        for c in iter(lambda: f.read(1 << 20), b""):
            h.update(c)
    return h.hexdigest()

def gsha_file(p):
    data = open(p, "rb").read()
    return hashlib.sha1(b"blob %d\0" % len(data) + data).hexdigest()

def scan_dir(rel_dir, exts=IMG_EXTS):
    out = []
    base = os.path.join(WS, rel_dir)
    for root, dirs, files in os.walk(base):
        for f in sorted(files):
            if f.lower().endswith(exts):
                p = os.path.join(root, f)
                out.append((os.path.relpath(p, WS), os.path.getsize(p)))
    return sorted(out)

# --- repo trees (fresh) ---
arc = json.load(open(os.path.join(HERE, "_trees/tree_mc_arcade_14f9b18a7e.json")))["tree"]
arc_sha2path = {e["sha"]: f"arcade:moveset-creator/{e['path']}" for e in arc if e["type"] == "blob"}
arc_shots = {e["path"] for e in arc if e["type"] == "blob" and e["path"].startswith("shots/")}
docs = json.load(open(os.path.join(HERE, "_trees/tree_docs_webup_c5b5d1ab63.json")))["tree"]
docs_paths = {e["path"] for e in docs if e["type"] == "blob"}

rows = []  # (src, size, sha256, dest, verdict, notes)
def add(src, size, sha, dest, verdict, notes=""):
    rows.append([src, size, sha, dest, verdict, notes])

# --- A/B/C/E: the 418 sets (from jpg_analysis.json) ---
ja = json.load(open(os.path.join(HERE, "jpg_analysis.json")))
v2 = {r["key"]: r for r in ja["v2"]}
for r in ja["v2"]:
    pm = r["plain_match"]
    if r["b64_match"]:
        dest = f"DUPE {pm}"
        notes = (f"byte-identical to repo .b64 original "
                 f"arcade:moveset-creator/{r['key']}.b64.00 AND to plain JPG {pm}")
    else:
        dest = f"DUPE {pm}"
        notes = (f"lower-quality re-encode vs .b64 original, but byte-identical to "
                 f"G3-landed plain JPG {pm}; do not re-push")
    add(r["rel"], r["size"], r["sha256"], dest, "DUPE", notes)
for label, key in (("switcher", "switcher"), ("app-copy", "app_copy")):
    for r in ja[key]:
        v = v2[r["key"]]
        add(r["rel"], r["size"], r["sha256"],
            f"DUPE {v['plain_match']}",
            "DUPE",
            f"byte-identical local copy of moveset-creator-v2/{r['key']}; "
            f"content in repo at {v['plain_match']}")
for r in ja["live_images"]:
    add(r["rel"], r["size"], r["sha256"],
        f"DUPE {r['plain_match']}",
        "DUPE",
        f"round-1 original; byte-identical to repo .b64 original "
        f"arcade:moveset-creator/{r['key']}.b64.00 AND plain JPG {r['plain_match']}; "
        f"S4's planned *-raw/ dest superseded by dupe rule (decision item D3)")

# --- D: app-copy arena textures (42) ---
for rel, size in scan_dir("preview-clips/app-copy/app/arena/textures"):
    g = gsha_file(os.path.join(WS, rel))
    rp = arc_sha2path.get(g, "NOT-FOUND")
    add(rel, size, sha256_file(os.path.join(WS, rel)),
        f"DUPE {rp}" if rp != "NOT-FOUND" else "CHECK",
        "DUPE" if rp != "NOT-FOUND" else "CHECK",
        "byte-identical to G1-landed arena texture" if rp != "NOT-FOUND"
        else "WARNING: no blob match in arcade moveset-creator tree")

# --- F: features/v91 portraits (24) ---
for variant in ("moveset-creator-features", "moveset-creator-v91"):
    for rel, size in scan_dir(f"{variant}/app/portraits", exts=(".jpg",)):
        name = os.path.basename(rel)
        if variant == "moveset-creator-features":
            add(rel, size, sha256_file(os.path.join(WS, rel)),
                f"arcade:moveset-creator/archive/features/app/portraits/{name}",
                "LAND",
                "third encode; genuinely new bytes (0 b64 match, 0 plain-JPG match); "
                "land once from features (v91 copy byte-identical)")
        else:
            add(rel, size, sha256_file(os.path.join(WS, rel)),
                f"DUPE moveset-creator-features/app/portraits/{name}",
                "DUPE",
                "byte-identical to features copy; land once from features")

# --- G+H: fight-move + preview-clips shots (fresh scan + dedup) ---
# canonical priority for fight-move proof shots: newest version wins
def fm_priority(rel):
    if "/shots-v14/" in rel and "run3" not in rel: return 0
    if "/shots-v14-run3/" in rel: return 1
    if "/shots-v13/" in rel: return 2
    if "/shots-v12/" in rel: return 3
    if "/shots-baseline/" in rel: return 4
    if "/shots-animit/" in rel: return 5
    if "/shots-photos/" in rel: return 6
    if "/renders/" in rel: return 7
    if "/logs/" in rel: return 8
    return 9

fm_files = scan_dir("arcade-fight-move-2k26")
fm_by_sha = defaultdict(list)
for rel, size in fm_files:
    fm_by_sha[sha256_file(os.path.join(WS, rel))].append((rel, size))
fm_collisions = []
for sha, items in sorted(fm_by_sha.items()):
    items.sort(key=lambda it: fm_priority(it[0]))
    canon, csize = items[0]
    # dest by lane
    if "/lane-proof" in canon or "/lane-proof-v14/" in canon:
        dest = f"arcade:moveset-creator/shots/fight-move/{os.path.basename(canon)}"
        note = "proof shot for creator practice player (v13/v14 landed #526/#527)"
        # v12 note
        if "/shots-v12/" in canon:
            note += "; v12 code superseded but shot kept as run evidence"
    elif "/lane-retargeter/" in canon:
        sub = canon.split("lane-retargeter/renders/", 1)[1]
        dest = f"web-upgrade:docs/evidence/fight-move-retarget/{sub}"
        note = "proof render for retargeted 2K26 clips (4022 pair landed #529; batch in progress)"
    elif "/lane-conversion/" in canon:
        dest = f"web-upgrade:docs/evidence/fight-move-conversion/{os.path.basename(canon)}"
        note = "FK diagnostic screenshot from conversion lane"
    else:
        dest, note = "CHECK", "unrouted lane"
    # collision check for arcade shots dest
    if dest.startswith("arcade:moveset-creator/shots/"):
        if "shots/" + dest.split("shots/", 1)[1] in arc_shots:
            fm_collisions.append(dest)
    add(canon, csize, sha, dest, "LAND", note)
    for rel, size in items[1:]:
        add(rel, size, sha, f"DUPE {canon}", "DUPE",
            "byte-identical local copy; land once from canonical copy")
print(f"fight-move: {len(fm_files)} files, {len(fm_by_sha)} unique; collisions: {fm_collisions}")

# preview-clips shots (exclude app-copy: handled above)
pc_files = [x for x in scan_dir("preview-clips") if "/app-copy/" not in x[0]]
pc_by_sha = defaultdict(list)
for rel, size in pc_files:
    pc_by_sha[sha256_file(os.path.join(WS, rel))].append((rel, size))
BLANK_SHA = None
for sha, items in sorted(pc_by_sha.items()):
    items.sort()
    canon, csize = items[0]
    # the 3x 7KB black captures: all 7078 bytes
    if csize == 7078 and len(items) == 3:
        for rel, size in items:
            add(rel, size, sha, "SKIP", "SKIP",
                "byte-identical 780x1688 solid-black capture (failed/blank screenshot); "
                "no evidence value")
        continue
    sub = canon.split("preview-clips/", 1)[1]
    dest = f"arcade:moveset-creator/shots/preview-clips/{sub}"
    note = "VM verification screenshot for the preview-clips bank (landed #520)"
    if "urban-reign" in canon:
        note = ("Urban Reign reference frames from the preview-clips kit; alternate home "
                "docs/expanded-moves-pull/ (decision item D5)")
    add(canon, csize, sha, dest, "LAND", note)
    for rel, size in items[1:]:
        add(rel, size, sha, f"DUPE {canon}", "DUPE",
            "byte-identical local copy; land once from canonical copy")
print(f"preview-clips shots: {len(pc_files)} files, {len(pc_by_sha)} unique")

# --- I: arena-textures renders (29) HOLD ---
for rel, size in scan_dir("bannon-2k26-arena-textures/renders"):
    add(rel, size, sha256_file(os.path.join(WS, rel)),
        "HOLD re-brand", "HOLD",
        "proof renders of the corporate-branded textured arenas; HELD per Mars re-brand "
        "order (~22:31 2026-11-23); re-skinned set gets fresh renders")

# --- J: ppp-visuals (15) + disk-clear ppp-verify-dl (2) HOLD ---
for rel, size in scan_dir("ppp-visuals"):
    add(rel, size, sha256_file(os.path.join(WS, rel)),
        "HOLD PPP-decision", "HOLD",
        "PPP Physique Lab visual-verification output, NOT Bannon; needs PPP destination decision (S2 Group H)")
for rel, size in scan_dir("disk-clear/ppp-verify-dl"):
    add(rel, size, sha256_file(os.path.join(WS, rel)),
        "HOLD PPP-decision", "HOLD",
        "PPP verification download (pond_boots); PPP program, not Bannon")

# --- K: concretedragon-itch screenshots (3) HOLD ---
for rel, size in scan_dir("concretedragon-itch/screenshots"):
    add(rel, size, sha256_file(os.path.join(WS, rel)),
        "HOLD paused-program", "HOLD",
        "ConcreteDragon paused (S4 D8); hold until Mars resumes it")

# --- L: hidden-25 photos (25) + photos.json companion ---
for rel, size in scan_dir("showcase/hidden-25/photos"):
    add(rel, size, sha256_file(os.path.join(WS, rel)),
        f"web-upgrade:docs/jp-sourcing/vpw2-hidden25/photos/{os.path.basename(rel)}",
        "LAND",
        "real-life reference photo for the No Mercy hidden-25 program "
        "(reference only, not in-game models — Mars's show-me rule stands)")
pj = "showcase/hidden-25/photos.json"
add(pj, os.path.getsize(os.path.join(WS, pj)), sha256_file(os.path.join(WS, pj)),
    "web-upgrade:docs/jp-sourcing/vpw2-hidden25/photos.json",
    "LAND",
    "COMPANION (not an image): name->photo index; rewrite absolute local paths to "
    "repo-relative dest paths before landing")

# --- M: console-screenshots (9) ---
for rel, size in scan_dir("console-screenshots"):
    note = "Universal Console (Bannon Arcade) UI evidence"
    if "vpw2-english-ingame" in rel:
        note += "; game area black in this capture (emulator not rendering)"
    add(rel, size, sha256_file(os.path.join(WS, rel)),
        f"web-upgrade:docs/evidence/universal-console/{os.path.basename(rel)}",
        "LAND", note)

# --- N: browser_downloads Tekken 3 (1) HOLD ---
for rel, size in scan_dir("browser_downloads"):
    add(rel, size, sha256_file(os.path.join(WS, rel)),
        "HOLD no-home", "HOLD",
        "single misc browser download (Tekken 3 title screenshot, 2026-11-20); "
        "no owning workdir; confirm home before landing (candidate: console set)")

# --- O: S2 dup-local videos (4) ---
s2dup = [
    ("anim-perfect-rigs/part-b/videos/koc2-rig-neville-vs-ronye.gif",
     "web-upgrade:docs/evidence/anim-proof/videos/koc2-rig-neville-vs-ronye.gif"),
    ("anim-perfect-rigs/part-b/videos/koc2-rig-neville-vs-ronye.mp4",
     "web-upgrade:docs/evidence/anim-proof/videos/koc2-rig-neville-vs-ronye.mp4"),
    ("anim-perfect-rigs/part-b/videos/vpw2-rig-bannon-vs-viper.gif",
     "web-upgrade:docs/evidence/anim-proof/videos/vpw2-rig-bannon-vs-viper.gif"),
    ("anim-perfect-rigs/part-b/videos/vpw2-rig-bannon-vs-viper.mp4",
     "web-upgrade:docs/evidence/anim-proof/videos/vpw2-rig-bannon-vs-viper.mp4"),
]
for rel, repo in s2dup:
    p = os.path.join(WS, rel)
    add(rel, os.path.getsize(p), sha256_file(p), f"DUPE {repo}", "DUPE",
        "byte-identical to anim-perfect-rigs/videos/ copy landed in #491 (S2 dup-local)")

# --- P: S1 SKIP-dest non-headshot images (cross-variant dupes etc.) ---
s1 = os.path.expanduser("~/workspace/landing-round2-2026-11-23/survey/creator/manifest.tsv")
n_p = 0
with open(s1) as fh:
    r = csv.DictReader(fh, delimiter="\t")
    for row in r:
        lp = row["local_path"]
        if not lp.lower().endswith(IMG_EXTS):
            continue
        if row["repo_destination"] in ("SKIP", "SKIP (dupe)"):
            if "/app/headshots/" in lp or "/app/portraits/" in lp:
                continue  # handled in groups A/B/F
            p = os.path.join(WS, lp)
            if not os.path.exists(p):
                continue
            add(lp, int(row["size_bytes"]), row["sha256"],
                f"DUPE {row['notes']}", "DUPE",
                f"S1 SKIP-dest: {row['notes']}")
            n_p += 1
print(f"S1 SKIP-dest non-headshot images: {n_p}")

# --- write manifest ---
rows.sort(key=lambda r: (r[4], r[0]))
out = os.path.join(HERE, "manifest.tsv")
with open(out, "w") as fh:
    fh.write("src_path\tsize_bytes\tsha256\tdest_or_dupe\tverdict\tnotes\n")
    for r in rows:
        fh.write("\t".join(str(x) for x in r) + "\n")
print(f"wrote {out}: {len(rows)} rows")

tot = Counter()
sizes = Counter()
for r in rows:
    tot[r[4]] += 1
    sizes[r[4]] += r[1]
print("\nverdict totals:")
for v in sorted(tot):
    print(f"  {v}: {tot[v]} files, {sizes[v]/1048576:.1f} MB")
# LAND by branch
land = [r for r in rows if r[4] == "LAND"]
lb = Counter()
for r in land:
    lb[r[3].split(":")[0]] += 1
print("LAND by branch:", dict(lb))
print("LAND bytes:", sum(r[1] for r in land))
# LAND by dest dir
ld = Counter()
for r in land:
    d = r[3].split(":", 1)[1].rsplit("/", 1)[0] if "/" in r[3].split(":", 1)[1] else r[3]
    ld[d] += 1
for d, c in sorted(ld.items()):
    print(f"  LAND {c:4d}  {d}")
json.dump({"totals": {k: [tot[k], sizes[k]] for k in tot},
           "land_by_branch": dict(lb),
           "land_total_bytes": sum(r[1] for r in land)},
          open(os.path.join(HERE, "manifest_totals.json"), "w"), indent=1)
