#!/usr/bin/env python3
"""Build assets/creation/wwe2k26-part-donors.json — the mesh-name -> donor
GLB index for the BANNON_CUSTOMIZE engine.

For every swappable mesh name (M_Hair, M_Tights, ...), which in-repo GLBs
carry it? The EDIT screens use this to offer real donor parts; setPart()
fetches the donor GLB and swaps the mesh in.

Repo paths are derived three ways, in order:
  1. The local file sits under an assets/ mirror (the wave-3h clone, the
     wave-3f workdir, ...) — the repo path is the path from assets/ on.
  2. Basename match against the LIVE muse/web-upgrade tree (GitHub API) —
     the file is already merged; verified=true.
  3. The PENDING table below — the file's PR is open but unmerged; the
     intended repo path is recorded with verified=false + the PR number.
Files matching none of the three are skipped and reported (the index is
regenerable — re-run this script as more waves merge).

Mesh names come from a header-only GLB scan (no full parse). Only meshes
in the slot map's mesh categories are indexed (plus M_Body/M_Head, the
texture targets, for completeness).

Each entry carries a `skinned` flag: whether that mesh in that GLB carries
JOINTS_0 + WEIGHTS_0. It matters because three.js r128's GLTFLoader
CRASHES on a GLB whose mesh nodes carry a skin but whose primitives have
no skinning data (reads skinWeight.normalized of undefined) — the whole
file fails to load, so the engine can't use it as a donor at all. The
`*_outfit.glb` static exports are the known case (Bret '96, Big E outfit,
Bron outfit). The EDIT screens should offer skinned donors first and grey
out (or hide) static ones for part swaps.

Usage:
  python3 build_part_index.py [--no-verify]
  --no-verify skips the live-tree fetch (all entries marked verified=null).
Output: wwe2k26-part-donors.json in this directory.
"""
import glob
import json
import os
import re
import struct
import sys
import urllib.request

WORK = os.path.dirname(os.path.abspath(__file__))

SCAN_ROOTS = [
    os.path.expanduser("~/workspace/bannon-wave3h/assets/models/2k26"),
    os.path.expanduser("~/workspace/bannon-wave3f/assets/models/2k26"),
    os.path.expanduser("~/workspace/bannon-wave3g"),
    os.path.expanduser("~/workspace/bannon-wave3e"),
    os.path.expanduser("~/workspace/bannon-wave3d"),
    os.path.expanduser("~/workspace/bannon-wave3b"),
    os.path.expanduser("~/workspace/joemashups-convert-wave3h/converted-textured"),
    os.path.expanduser("~/workspace/bannon-sting-rig/out"),
    os.path.expanduser("~/workspace/bannon-body-morphs/out"),
    os.path.expanduser("~/workspace/bannon-jayz-graft"),
]

# Intended repo paths for GLBs whose PRs are open but unmerged.
PENDING = {
    "melissa_kennedy_blend.glb":
        ("assets/models/2k26/melissa_kennedy/melissa_kennedy_blend.glb", 268),
    "melissa_kennedy_hairswap.glb":
        ("assets/models/2k26/melissa_kennedy/melissa_kennedy_hairswap.glb", 268),
    "melissa_hairswap.glb":
        ("assets/models/2k26/melissa_kennedy/melissa_kennedy_hairswap.glb", 268),
    "kray_z_default.glb":
        ("assets/characters/kray_z/kray_z_default.glb", 276),
}

# Basename-prefix rules for unmerged PRs (the workdir file is a duplicate
# of a file the PR lands at the rule's path; dedup by repo path applies).
PENDING_PREFIXES = [
    ("locomotive_", "assets/models/2k26/locomotive/", 269),
]

# Mesh names the engine can swap or paint onto. SINGLE SOURCE OF TRUTH:
# the slot map (wwe2k26-customize-slots.json, mesh-kind categories) plus
# M_Body/M_Head (the texture targets). A hardcoded copy used to live here
# and drifted from the slot map (M_Outfit/M_Underwear/M_Pierce/... were in
# the map but never indexed) — never hardcode the list again.
def indexed_meshes():
    slot_path = os.path.join(WORK, "wwe2k26-customize-slots.json")
    try:
        slots = json.load(open(slot_path))["slots"]
        out = set()
        for spec in slots.values():
            if spec.get("kind") == "mesh":
                out.update(spec.get("meshes", []))
        out.update({"M_Body", "M_Head"})
        print(f"indexed mesh names from slot map: {len(out)}")
        return out
    except Exception as e:
        print(f"WARNING: slot map unreadable ({e}) — using fallback mesh list")
        return set(_FALLBACK_INDEXED_MESHES)

_FALLBACK_INDEXED_MESHES = {
    "M_Hair", "M_Hair2", "M_Jacket", "M_Tops", "M_Tops1", "M_tops", "M_Vest",
    "M_Tights", "M_Bottoms", "M_Shoes",
    "M_L_Wrist", "M_R_Wrist", "M_L_Wrists", "M_R_Wrists",
    "M_L_wrist", "M_R_wrist",
    "M_Kneepads", "M_L_Kneepad", "M_R_Kneepad", "M_L_Kneepad_Chain",
    "M_L_Elbowpad", "M_R_Elbowpad", "M_R_ElbowPad",
    "M_L_A_Acce", "M_R_A_Acce", "M_U_Acce", "M_U_acce", "M_Ula_Fala",
    "M_Combinations",
    "M_Outfit", "M_Outfit_strapsDown", "outfit:skinned",
    "M_Glasses", "M_Socks",
    "M_EYE", "M_Teeth", "M_Teef",
    "M_transB_eyelash", "M_TransB_eyelash", "M_Eyelash",
    "M_transB_eyeshadow", "M_transB_eyesha",
    "M_Mask", "M_Cap", "M_Belt", "M_Underwear", "M_Brassiere", "M_Pierce",
    "M_Body", "M_Head",
}


def load_token():
    env_path = os.path.expanduser("~/workspace/mpersona-scaffold/.env")
    with open(env_path) as f:
        for line in f:
            m = re.match(r"GITHUB_PERSONAL_ACCESS_TOKEN=(.+)", line.strip())
            if m:
                return m.group(1).strip().strip('"').strip("'")
    raise SystemExit("GITHUB_PERSONAL_ACCESS_TOKEN not found in .env")


def fetch_live_tree():
    token = load_token()
    req = urllib.request.Request(
        "https://api.github.com/repos/mhvnsnt/Bannon/git/trees/"
        "muse/web-upgrade?recursive=1",
        headers={"Authorization": "Bearer " + token,
                 "Accept": "application/vnd.github+json",
                 "User-Agent": "muse-customize-lane"})
    with urllib.request.urlopen(req, timeout=300) as resp:
        data = json.load(resp)
    paths = {t["path"] for t in data.get("tree", []) if t.get("type") == "blob"}
    print(f"live web-upgrade tree: {len(paths)} blob paths (truncated={data.get('truncated')})")
    return paths


def mesh_names(path):
    with open(path, "rb") as f:
        data = f.read()
    if len(data) < 20 or data[:4] != b"glTF":
        return []
    jlen = struct.unpack("<I", data[12:16])[0]
    j = json.loads(data[20:20 + jlen])
    return [m.get("name") for m in j.get("meshes", []) if m.get("name")]


def mesh_skinned(path):
    """mesh name -> True if any primitive carries JOINTS_0 + WEIGHTS_0."""
    with open(path, "rb") as f:
        data = f.read()
    if len(data) < 20 or data[:4] != b"glTF":
        return {}
    jlen = struct.unpack("<I", data[12:16])[0]
    j = json.loads(data[20:20 + jlen])
    out = {}
    for m in j.get("meshes", []):
        if not m.get("name"):
            continue
        skinned = False
        for pr in m.get("primitives", []):
            attrs = pr.get("attributes", {})
            if "JOINTS_0" in attrs and "WEIGHTS_0" in attrs:
                skinned = True
                break
        out[m["name"]] = skinned
    return out


def character_of(repo_path):
    parts = repo_path.split("/")
    if len(parts) >= 4 and parts[0] == "assets" and parts[1] == "models":
        return parts[3]
    if len(parts) >= 3 and parts[0] == "assets" and parts[1] == "characters":
        return parts[2]
    return None


def main():
    verify = "--no-verify" not in sys.argv
    indexed = indexed_meshes()
    live = fetch_live_tree() if verify else set()
    by_base = {}
    for p in live:
        by_base.setdefault(os.path.basename(p), []).append(p)

    files = []
    for r in SCAN_ROOTS:
        if os.path.isdir(r):
            files.extend(glob.glob(os.path.join(r, "**", "*.glb"), recursive=True))
    files = sorted(set(files))
    print(f"scanning {len(files)} GLBs")

    index = {}
    n_verified = n_pending = n_skipped = 0
    skipped = []
    seen_repo = {}
    for p in files:
        base = os.path.basename(p)
        repo = None
        pr = None
        # 1. assets/ mirror
        if "/assets/" in p:
            repo = "assets/" + p.split("/assets/", 1)[1]
        # 2. basename match on the live tree (exact, then with a trailing
        # "_rigged" stripped — PR #222 landed Sting's rigged GLBs without
        # the suffix: sting_havoc89_rigged.glb -> sting_havoc89.glb)
        for cand_base in (base, base.replace("_rigged.glb", ".glb")):
            if repo is None and cand_base in by_base:
                cands = by_base[cand_base]
                pref = [c for c in cands if c.startswith("assets/models/2k26/")
                        or c.startswith("assets/characters/")]
                repo = (pref or cands)[0]
                break
        # 3. pending table / prefix rules
        if repo is None and base in PENDING:
            repo, pr = PENDING[base]
        if repo is None:
            for prefix, dest, pr_no in PENDING_PREFIXES:
                if base.startswith(prefix):
                    repo, pr = dest + base, pr_no
                    break
        if repo is None:
            n_skipped += 1
            skipped.append(p)
            continue
        if repo in seen_repo:
            continue
        seen_repo[repo] = p
        verified = (repo in live) if verify else None
        if verified:
            n_verified += 1
        else:
            n_pending += 1
        try:
            names = mesh_names(p)
            skinned = mesh_skinned(p)
        except Exception as e:
            print(f"  skip {p}: {e}")
            continue
        entry = {"glb": repo, "character": character_of(repo),
                 "verified_on_web_upgrade": verified}
        if pr:
            entry["pr"] = pr
        for m in set(names):
            if m in indexed:
                e = dict(entry)
                e["skinned"] = bool(skinned.get(m, False))
                index.setdefault(m, []).append(e)

    for m in index:
        index[m].sort(key=lambda e: (not e["verified_on_web_upgrade"], e["glb"]))
    out = {
        "_meta": {
            "source": "GLB header scan of the wave workdirs + wave-3h clone snapshot",
            "built_by": "tools/customize/build_part_index.py",
            "verified": verify,
            "note": ("verified_on_web_upgrade=true means the path was in the live "
                     "muse/web-upgrade tree at build time. false means the path is "
                     "the PR's intended landing path (PR number recorded) — usable "
                     "once that PR merges. Re-run the builder to refresh."),
        },
        "donors": index,
    }
    dest = os.path.join(WORK, "wwe2k26-part-donors.json")
    with open(dest, "w") as f:
        json.dump(out, f, indent=1, sort_keys=True)
    print(f"wrote {dest} ({os.path.getsize(dest)} bytes)")
    print(f"donor GLBs: {len(seen_repo)} ({n_verified} verified, "
          f"{n_pending} pending, {n_skipped} skipped-no-path)")
    print(f"indexed mesh names: {len(index)}")
    n_static = 0
    for m in sorted(index):
        v = sum(1 for e in index[m] if e["verified_on_web_upgrade"])
        s = sum(1 for e in index[m] if e.get("skinned"))
        n_static += len(index[m]) - s
        print(f"  {m}: {len(index[m])} donors ({v} verified, {s} skinned)")
    print(f"static (unskinned) donor entries: {n_static} — unusable as swap donors until re-rigged")
    if skipped:
        print("skipped (no repo path found):")
        for s in skipped[:20]:
            print(f"  {s}")
        if len(skipped) > 20:
            print(f"  ... +{len(skipped) - 20} more")


if __name__ == "__main__":
    main()
