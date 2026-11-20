#!/usr/bin/env python3
"""Fetch the wired Bannon-side AKI clip JSONs (read-only) from the sibling
branch muse/web-upgrade (assets/moves/clips/<CLIP>.json) and sample them
into the viewer's compact Bannon-side FK format.

AKI clip format: {"dur", "keys": [{"t", "pose": {18 joints in meters, Y-up,
ground 0}}]}. Converted to the viewer's convention: cm, up = -Y, and the
X/Z axes swapped (in AKI coords Z is lateral, X is forward; in 2K coords
X is lateral) so the front/side views match the 2K19 side.

Only the 5 wired moves whose library refs name a clip file get Bannon
skeletons. german_suplex is 'wired' in K2 but its ref has clip=null, so
it has no Bannon skeleton. Mapped moves are NOT rendered: the
move_clip_map is judged weak (K2/M2) and rendering a guessed clip as
"Bannon's version" would mislead the review.
"""
import json, os, sys, urllib.request

WORK = os.path.dirname(os.path.abspath(__file__))
K2 = os.path.expanduser("~/workspace/bannon-verify-and-complete/lanes/moves-k2/work/out/ik/2k")

AKI_BONES = ["pelvis", "spineLow", "spineMid", "chest", "neck", "head",
             "shL", "shR", "elL", "elR", "haL", "haR",
             "hipL", "hipR", "knL", "knR", "ftL", "ftR"]
# parent index per bone (-1 = root): pelvis->spine chain; shoulders off chest;
# hips off pelvis.
AKI_PARENTS = [-1, 0, 1, 2, 3, 4, 3, 3, 6, 7, 8, 9, 0, 0, 12, 13, 14, 15]

def get_token():
    for line in open(os.path.expanduser("~/workspace/mpersona-scaffold/.env")):
        if line.startswith("GITHUB_PERSONAL_ACCESS_TOKEN="):
            return line.strip().split("=", 1)[1].strip().strip('"').strip("'")
    raise SystemExit("no GITHUB_PERSONAL_ACCESS_TOKEN in ~/workspace/mpersona-scaffold/.env")

def gh_raw(tok, path):
    req = urllib.request.Request(
        "https://api.github.com" + path,
        headers={"Authorization": "Bearer " + tok,
                 "Accept": "application/vnd.github.raw",
                 "User-Agent": "bannon-side-by-side"})
    with urllib.request.urlopen(req, timeout=60) as r:
        return r.read()

def sample_clip(d, n=5):
    """Sample n evenly spaced keys (always incl. first+last) -> compact kfs.

    Each kf: [t_s, flat 54 coords in cm, up=-Y, X/Z swapped vs AKI file].
    """
    keys = d["keys"]
    idxs = sorted(set(round(i * (len(keys) - 1) / (n - 1)) for i in range(n)))
    kfs = []
    for i in idxs:
        pose = keys[i]["pose"]
        flat = []
        for b in AKI_BONES:
            x, y, z = pose[b]
            flat.extend([round(z * 100, 1), round(-y * 100, 1), round(x * 100, 1)])
        kfs.append([round(keys[i]["t"], 3), flat])
    return {"dur": d["dur"], "nkeys": len(keys), "fps": (d.get("_aki") or {}).get("fps", 60),
            "file_id": (d.get("_aki") or {}).get("file_id"), "kf": kfs}

def main():
    tok = get_token()
    out = {}
    os.makedirs(os.path.join(WORK, "aki_clips"), exist_ok=True)
    for mid in ("ankle_lock", "core_stunner", "frog_splash", "german_suplex",
                "gore", "multiple_german_suplex"):
        d = json.load(open(os.path.join(K2, mid + ".json")))
        refs = d["bannon_clip"].get("library_move_refs") or []
        if not refs:
            print(f"{mid}: no library refs")
            continue
        r = refs[0]
        clip, recv = r.get("clip"), r.get("recv")
        if not clip:
            print(f"{mid}: wired but clip=null (library ref names no clip file)")
            continue
        entry = {"att_clip": clip, "recv_clip": recv}
        for side, name in (("att", clip), ("recv", recv)):
            if not name:
                continue
            fn = os.path.join(WORK, "aki_clips", name + ".json")
            if not os.path.exists(fn):
                raw = gh_raw(tok, f"/repos/mhvnsnt/Bannon/contents/assets/moves/clips/{name}.json?ref=muse/web-upgrade")
                open(fn, "wb").write(raw)
            entry[side] = sample_clip(json.load(open(fn)))
            entry[side]["clip"] = name
            print(f"{mid} {side}: {name} dur={entry[side]['dur']}s keys={entry[side]['nkeys']} -> {len(entry[side]['kf'])} sampled kfs")
        out[mid] = entry
    dest = os.path.join(WORK, "ban_fk.json")
    json.dump({"bones": AKI_BONES, "parents": AKI_PARENTS, "moves": out},
              open(dest, "w"), separators=(",", ":"))
    print(f"wrote {dest} ({os.path.getsize(dest)/1024:.0f} KB), {len(out)} moves with Bannon skeletons")

if __name__ == "__main__":
    main()
