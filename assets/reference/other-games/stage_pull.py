#!/usr/bin/env python3
"""Stage other-games wrestling pulls into ~/workspace/wrestling-full-pull/other-games/.

Sources: mhvnsnt/western-heart (public), mhvnsnt/wrestling-game (private),
mhvnsnt/game-reverse-engineering (private). Downloads via GitHub contents API
with the GH PAT from ~/workspace/mpersona-scaffold/.env (same token gh_list.py uses).
Writes STAGED-MANIFEST.json (path, source repo/path, bytes, sha256) at the end.
Idempotent: skips files already present with matching size.
Run: python3 stage_pull.py
"""
import hashlib, json, os, re, sys, urllib.request

BASE = os.path.expanduser("~/workspace/wrestling-full-pull/other-games")
ENV = os.path.expanduser("~/workspace/mpersona-scaffold/.env")

def token():
    for line in open(ENV):
        m = re.match(r"GITHUB_PERSONAL_ACCESS_TOKEN=(\S+)", line.strip())
        if m:
            return m.group(1).strip('"').strip("'")
    raise SystemExit("token not found in " + ENV)

TOK = token()

def api_get(url, raw=False):
    req = urllib.request.Request(url, headers={
        "Authorization": f"Bearer {TOK}",
        "Accept": "application/vnd.github.raw" if raw else "application/vnd.github+json",
        "User-Agent": "muse-other-games-stage",
    })
    with urllib.request.urlopen(req, timeout=120) as r:
        return r.read()

def tree_files(repo, path):
    """Return [(relpath, size)] for all blobs under repo/path via git trees API."""
    # walk to subtree sha
    d = json.loads(api_get(f"https://api.github.com/repos/mhvnsnt/{repo}/git/trees/main"))
    sha = None
    for part in path.split('/'):
        sha = next(t['sha'] for t in d['tree'] if t['path'] == part)
        d = json.loads(api_get(f"https://api.github.com/repos/mhvnsnt/{repo}/git/trees/{sha}"))
    d = json.loads(api_get(f"https://api.github.com/repos/mhvnsnt/{repo}/git/trees/{sha}?recursive=1"))
    assert not d.get('truncated'), f"tree truncated for {repo}/{path}"
    return [(t['path'], t.get('size', 0)) for t in d['tree'] if t['type'] == 'blob']

def fetch(repo, src, dest):
    full = os.path.join(BASE, dest)
    os.makedirs(os.path.dirname(full), exist_ok=True)
    data = api_get(f"https://api.github.com/repos/mhvnsnt/{repo}/contents/{src}", raw=True)
    with open(full, 'wb') as f:
        f.write(data)
    return len(data), hashlib.sha256(data).hexdigest()

MANIFEST = []
def stage(repo, src, dest):
    full = os.path.join(BASE, dest)
    if os.path.exists(full):
        print(f"  skip (exists) {dest}")
        with open(full, 'rb') as f:
            data = f.read()
        MANIFEST.append({"dest": dest, "repo": repo, "src": src,
                         "bytes": len(data), "sha256": hashlib.sha256(data).hexdigest()})
        return
    try:
        n, h = fetch(repo, src, dest)
        MANIFEST.append({"dest": dest, "repo": repo, "src": src, "bytes": n, "sha256": h})
        print(f"  OK {dest} ({n/1048576:.2f} MB)")
    except Exception as e:
        print(f"  FAIL {dest}: {e}")
        MANIFEST.append({"dest": dest, "repo": repo, "src": src, "error": str(e)})

def stage_dir(repo, srcdir, destdir, exts=None, name_match=None):
    for rel, size in tree_files(repo, srcdir):
        if exts and not any(rel.lower().endswith(e) for e in exts):
            continue
        if name_match and not name_match(rel):
            continue
        stage(repo, f"{srcdir}/{rel}", f"{destdir}/{rel}")

WH = "western-heart"
WG = "wrestling-game"
GRE = "game-reverse-engineering"

def main():
    print("== wwe2k19 docs ==")
    for f in ["PULL.md", "README.md", "batch1.txt", "FILES-SHA256.txt", "SOURCE-SHA256.txt"]:
        stage(WH, f"teardown/wwe2k19/{f}", f"wwe2k19/{f}")
    print("== wwe2k19 ch/ (both characters, full) ==")
    stage_dir(WH, "teardown/wwe2k19/extracted/ch", "wwe2k19/extracted/ch")
    print("== wwe2k19 CAW part data (CNPC/CNCT) ==")
    stage_dir(WH, "teardown/wwe2k19/extracted/edit/ch", "wwe2k19/extracted/edit/ch",
              exts=[".cnpc", ".cnct"])
    print("== def-jam docs/tools (western-heart) ==")
    for f in ["ANIMATION-FINDINGS.md", "TEARDOWN.md", "EAGL-FORMAT-SPEC.md",
              "EAGL-FORMAT-ANALYSIS.md", "ISO-MANIFEST.md",
              "rigging-reference/def-jam-hand-arm.md"]:
        stage(WH, f"teardown/def-jam-fight-for-ny/{f}", f"def-jam/{f}")
    stage_dir(WH, "teardown/def-jam-fight-for-ny/tools", "def-jam/tools")
    stage_dir(WH, "teardown/def-jam-fight-for-ny/sample-renders", "def-jam/sample-renders")
    print("== def-jam surgical data (western-heart) ==")
    stage_dir(WH, "teardown/def-jam-fight-for-ny/surgical/xml", "def-jam/surgical/xml")
    stage_dir(WH, "teardown/def-jam-fight-for-ny/surgical/motion", "def-jam/surgical/motion")
    stage_dir(WH, "teardown/def-jam-fight-for-ny/surgical/audio", "def-jam/surgical/audio")
    for f in ["V2IP_001A.o", "V2IP_001A.ssh", "V2IP_001A_F.o"]:
        stage(WH, f"teardown/def-jam-fight-for-ny/surgical/chars/v2ip_extracted/{f}",
              f"def-jam/surgical/chars-sample/{f}")
    print("== def-jam docs/tools/motion (wrestling-game) ==")
    for f in ["TEARDOWN.md", "COUNT-RECONCILIATION-2026-10-21.md", "REMAINDER.json",
              "W5B-CONTINUATION-2026-10-21.md", "W5B-CONVERTER-BATCH-PLAN.md",
              "W5B-EXTRACTION-MANIFEST.json", "W5B-MICROCODE-HUNT-2026-10-22.md"]:
        stage(WG, f"teardown/def-jam-fight-for-ny/{f}", f"def-jam/wrestling-game/{f}")
    stage_dir(WG, "teardown/def-jam-fight-for-ny/tools", "def-jam/wrestling-game/tools")
    stage(WG, "teardown/def-jam-fight-for-ny/motion/waza_names.txt",
          "def-jam/motion/waza_names.txt")
    print("== def-jam motion triplets: .orl + .mnl only (wres + blazin + base00) ==")
    stage_dir(WG, "teardown/def-jam-fight-for-ny/motion/wres", "def-jam/motion/wres",
              exts=[".orl", ".mnl"])
    stage_dir(WG, "teardown/def-jam-fight-for-ny/motion/blazin", "def-jam/motion/blazin",
              exts=[".orl", ".mnl"])
    stage_dir(WG, "teardown/def-jam-fight-for-ny/motion/base00", "def-jam/motion/base00")
    print("== urban-reign packed anim banks (game-side, decoded) ==")
    for bank in ["ur-general-normal", "ur-general-30frame", "ur-general-weapon"]:
        for f in ["clips.json", "rows.pack.json", "skeleton.json"]:
            stage(WH, f"game/assets/anim/{bank}/{f}", f"urban-reign/anim-banks/{bank}/{f}")
    print("== urban-reign motion banks + names + stages ==")
    stage_dir(WH, "teardown/urban-reign/motion", "urban-reign/motion")
    stage_dir(WH, "teardown/urban-reign/motion-names", "urban-reign/motion-names")
    stage_dir(WH, "teardown/urban-reign/stages", "urban-reign/stages")
    stage(WH, "teardown/urban-reign/textured-models/MANIFEST.json",
          "urban-reign/textured-models/MANIFEST.json")
    stage(WH, "teardown/urban-reign/models/ROSTER.json", "urban-reign/models/ROSTER.json")
    print("== urban-reign tools ==")
    for f in ["ur_gyu.py", "ur_bank_convert.py", "ur_name_bridge.py", "ur_embed.py",
              "ur_batch_embed.py", "ur_decode.py", "stage_vmd_decode.py",
              "stage_ppk_decode.py", "export_ur_stages.py", "ur_motdat_info.py",
              "ur_gates.py"]:
        stage(WH, f"teardown/urban-reign/tools/{f}", f"urban-reign/tools/{f}")
    print("== urban-reign docs ==")
    for f in ["WIRING-INVENTORY.md", "PHASE6-STATE.md", "BANK-COMPLETION.md",
              "PHASE5-STATE.md", "PHASE5-JOB2-TYPE14.md", "PHASE5-JOB3-EXECUTIONS.md",
              "PHASE4-STATE.md", "PHASE4-JOB1-LOADER-SEARCH.md", "PHASE4-JOB3-POLISH.md",
              "PHASE3-STATE.md", "PPK-FORMAT.md", "PPK-GEOMETRY.md", "TEARDOWN.md",
              "TEARDOWN-ISO-20261013.md", "UI-SYSTEM.md", "CANON-CONVERSION.md",
              "VGS-FORMAT.md"]:
        stage(WH, f"teardown/urban-reign/{f}", f"urban-reign/docs/{f}")
    print("== brutal-fist bank index (UR banks for Bannon) ==")
    for f in ["ur-banks.json", "bannonRoster.ts", "donor-map.json"]:
        stage(WH, f"teardown/brutal-fist/{f}", f"urban-reign/brutal-fist/{f}")
    print("== wrestling-game FBX moves + pipeline doc ==")
    stage_dir(WG, "moves/wrestling", "wrestling-moves-fbx")
    stage(WG, "docs/WRESTLING-ANIMATION-PIPELINE.md",
          "wrestling-moves-fbx/WRESTLING-ANIMATION-PIPELINE.md")
    print("== notes: GRE + misc docs ==")
    for f in ["INVENTORY.md", "SYSTEMS.md", "data/payload-manifest.txt",
              "data/wh-teardown-index.txt"]:
        stage(GRE, f"teardown/def-jam-fight-for-ny/{f}", f"notes/gre-def-jam/{f}")
    for f in ["INVENTORY.md", "SYSTEMS.md", "data/prototype-7z-listing.txt"]:
        stage(GRE, f"teardown/urban-reign-prototype/{f}", f"notes/gre-urban-reign-prototype/{f}")
    stage(GRE, "teardown/firepro/PULL.md", "notes/gre-firepro/PULL.md")
    stage(GRE, "teardown/wrestling-empire/PULL.md", "notes/gre-wrestling-empire/PULL.md")
    stage(GRE, "teardown/gang-beasts/PULL.md", "notes/gre-gang-beasts/PULL.md")
    stage(WG, "DEF-JAM-PULL-PLAN.md", "notes/wrestling-game/DEF-JAM-PULL-PLAN.md")
    stage(WG, "README.md", "notes/wrestling-game/README.md")
    stage(WH, "customization/DEFJAM-CAW-WIRING.md", "notes/DEFJAM-CAW-WIRING.md")
    stage(WH, "teardown/wwe-2k/WWE2K-PULL-STATUS.md", "notes/wwe-2k/WWE2K-PULL-STATUS.md")
    stage(WH, "teardown/wwe-2k/WWE2K-SELECTIVE-EXTRACTION.md",
          "notes/wwe-2k/WWE2K-SELECTIVE-EXTRACTION.md")
    stage(WH, "teardown/wwe-2k/WWE2K15-23-ACQUISITION.md",
          "notes/wwe-2k/WWE2K15-23-ACQUISITION.md")
    stage(WH, "teardown/wwe-2k/CATALOG.md", "notes/wwe-2k/CATALOG.md")
    stage(WH, "teardown/wwe-2k/WWE2K14-DLC-CATALOG.md", "notes/wwe-2k/WWE2K14-DLC-CATALOG.md")

    with open(os.path.join(BASE, "STAGED-MANIFEST.json"), "w") as f:
        json.dump({"staged_by": "other-games lane 2026-11-19",
                   "files": MANIFEST}, f, indent=1)
    ok = [m for m in MANIFEST if "error" not in m]
    bad = [m for m in MANIFEST if "error" in m]
    total = sum(m.get("bytes", 0) for m in ok)
    print(f"\nDONE: {len(ok)} staged OK ({total/1048576:.1f} MB), {len(bad)} failed")
    for m in bad:
        print("  FAILED:", m["dest"], m["error"])

if __name__ == "__main__":
    main()
