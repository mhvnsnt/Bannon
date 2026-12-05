#!/usr/bin/env python3
"""Pre-push checks for R3-L1: fresh base heads, dest absence on current heads,
F1 re-verification vs fresh arcade, check-clips-vm.js presence vs fresh arcade.
Usage: prepush_check.py <prnum>   (1..5)
Exits non-zero on any failure. Uses gh_check.req (same PAT loading).
"""
import hashlib, json, os, sys
sys.path.insert(0, os.path.expanduser("~/workspace/landing-round2-2026-11-23"))
from gh_check import req

REPO = "mhvnsnt/Bannon"
LANE = os.path.expanduser("~/workspace/landing-round2-2026-11-23/lane-r3-small")
BASES = {1: "muse/wrestling-arcade", 2: "muse/web-upgrade", 3: "muse/wrestling-arcade",
         4: "muse/wrestling-arcade", 5: "muse/web-upgrade"}
FILES = {1: "pr1-images-arcade.tsv", 2: "pr2-images-webup.tsv", 3: "pr3-spaces.tsv",
         4: "pr4-pc4.tsv", 5: "pr5-fightmove.tsv"}

def blob_sha(path):
    with open(path, "rb") as f:
        data = f.read()
    return hashlib.sha1(b"blob %d\0" % len(data) + data).hexdigest()

def contents(path, ref):
    """GET contents listing; returns None on 404, list of entries otherwise."""
    import urllib.request, urllib.error
    from gh_check import TOKEN, API
    url = f"{API}/repos/{REPO}/contents/{path}?ref={ref}"
    r = urllib.request.Request(url, headers={
        "Authorization": f"Bearer {TOKEN}",
        "Accept": "application/vnd.github+json",
        "User-Agent": "landing-round2"})
    try:
        with urllib.request.urlopen(r, timeout=60) as resp:
            return json.load(resp)
    except urllib.error.HTTPError as e:
        if e.code == 404:
            return None
        raise

def main():
    pr = int(sys.argv[1])
    base = BASES[pr]
    head = req(f"/repos/{REPO}/branches/{base}")
    base_sha = head["commit"]["sha"]
    print(f"PR{pr} base {base} @ {base_sha}")
    rows = [l.rstrip("\n").split("\t") for l in open(os.path.join(LANE, FILES[pr]))]
    dests = sorted(d for _, d, _ in rows)
    print(f"  manifest: {len(dests)} files")
    # Collect the parent dirs to check (top 2-3 levels are enough: if a parent
    # dir is absent, everything under it is absent).
    parents = set()
    for d in dests:
        parts = d.split("/")
        for i in range(1, len(parts)):
            parents.add("/".join(parts[:i]))
    # Check from shallowest: a dir's absence covers all deeper paths.
    absent = set()
    present_files = {}  # dir -> {name: sha}
    problems = []
    for p in sorted(parents, key=lambda x: (x.count("/"), x)):
        if any(p == a or p.startswith(a + "/") for a in absent):
            continue
        listing = contents(p, base)
        if listing is None:
            absent.add(p)
            print(f"  ABSENT (new): {p}/")
        else:
            present_files[p] = {e["name"]: e.get("sha") for e in listing if e.get("type") == "file"}
    # Now check each dest file is not already present.
    for src, dest, _ in rows:
        parent, _, name = dest.rpartition("/")
        if parent in present_files and name in present_files[parent]:
            problems.append(f"DEST EXISTS: {dest} (blob {present_files[parent][name][:10]})")
    if problems:
        print("  !! PROBLEMS:")
        for p in problems:
            print("   ", p)
        sys.exit(1)
    print(f"  all {len(dests)} dests absent on {base}@{base_sha[:10]}")
    if pr == 1:
        # Re-verify F1 vs FRESH arcade: the 10 dropped shots must still be in
        # the harness shots dir (blob-identical).
        shots = contents("docs/evidence/vm-sweep-2026-11-22-round2/preview-clips-harness/shots", base)
        assert shots is not None, "harness shots dir missing on fresh arcade!"
        repo_shas = {e["sha"] for e in shots if e.get("type") == "file"}
        f1 = ["preview-clips/shots-vm3/koc2_avalanche_dragon_screw-t12.png",
              "preview-clips/shots-vm3/koc2_avalanche_dragon_screw-t25.png",
              "preview-clips/shots-vm3/koc2_frog_diving_body_attack-t12.png",
              "preview-clips/shots-vm3/koc2_frog_diving_body_attack-t25.png",
              "preview-clips/shots-vm3/ui-tap-german.png",
              "preview-clips/shots-vm3/vpw2_vpw2_superplex-t12.png",
              "preview-clips/shots-vm3/vpw2_vpw2_superplex-t25.png",
              "preview-clips/shots-vm4/nm_flipping_dropkick-t12.png",
              "preview-clips/shots-vm4/nm_flipping_dropkick-t25.png",
              "preview-clips/shots-vm4/nm_german_suplex_pin-t12.png"]
        ok = 0
        for rel in f1:
            if blob_sha(os.path.join(os.path.expanduser("~/workspace"), rel)) in repo_shas:
                ok += 1
            else:
                print(f"  !! F1 file NOT in fresh harness shots: {rel}")
        print(f"  F1 re-verified vs fresh arcade: {ok}/10 in harness shots dir")
        if ok != 10:
            sys.exit(1)
    if pr == 4:
        harness = contents("docs/evidence/vm-sweep-2026-11-22-round2/preview-clips-harness", base)
        assert harness is not None
        by_name = {e["name"]: e.get("sha") for e in harness if e.get("type") == "file"}
        local = blob_sha(os.path.expanduser("~/workspace/preview-clips/check-clips-vm.js"))
        print(f"  check-clips-vm.js fresh-arcade blob match: {by_name.get('check-clips-vm.js') == local}")
        if by_name.get("check-clips-vm.js") != local:
            sys.exit(1)
    print(f"PREPUSH PR{pr} OK — base {base_sha}")

if __name__ == "__main__":
    main()
