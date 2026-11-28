#!/usr/bin/env python3
"""Download the 80 repo character GLBs (assets/models/2k26/*) from
mhvnsnt/Bannon@muse/web-upgrade into models/repo-glb/ (slug/attire paths
preserved). These are the TEXTURING BASE — the repo GLBs carry the fixed
converter output (ZYX skeleton, unflipped UVs); the Nov 20 payload GLBs
must NOT be used as the base (old converter, flipped UVs + XYZ skeleton).

Auth: sources ~/workspace/mpersona-scaffold/.env for
GITHUB_PERSONAL_ACCESS_TOKEN. Verifies each download's size against the
repo index.json (models/head/index.json)."""
import json
import os
import subprocess
import sys

ROOT = os.path.dirname(os.path.abspath(__file__))
IDX = os.path.join(ROOT, "head", "index.json")
OUT = os.path.join(ROOT, "repo-glb")
REF = "muse/web-upgrade"


def token():
    env = os.path.expanduser("~/workspace/mpersona-scaffold/.env")
    for line in open(env):
        if line.startswith("GITHUB_PERSONAL_ACCESS_TOKEN="):
            return line.strip().split("=", 1)[1]
    raise SystemExit("token not found in .env")


def main():
    idx = json.load(open(IDX))
    tok = token()
    jobs = []
    for slug, ch in idx["characters"].items():
        for name, a in ch["attires"].items():
            jobs.append((a["glb"], a.get("bytes", 0), a.get("md5", "")))
    print(f"{len(jobs)} GLBs to download")
    os.makedirs(OUT, exist_ok=True)
    ok = skip = 0
    for path, want, want_md5 in jobs:
        dst = os.path.join(OUT, path.replace("assets/models/2k26/", ""))
        if os.path.exists(dst) and os.path.getsize(dst) == want:
            skip += 1
            continue
        os.makedirs(os.path.dirname(dst), exist_ok=True)
        url = f"https://raw.githubusercontent.com/mhvnsnt/Bannon/{REF}/{path}"
        tmp = dst + ".tmp"
        r = subprocess.run(
            ["curl", "-sL", "-H", f"Authorization: Bearer {tok}",
             "-o", tmp, url], capture_output=True, text=True)
        if r.returncode != 0:
            print(f"FAIL curl {path}: {r.stderr[:200]}")
            continue
        got = os.path.getsize(tmp)
        if got != want:
            print(f"FAIL size {path}: got {got}, want {want}")
            os.unlink(tmp)
            continue
        if want_md5:
            import hashlib
            h = hashlib.md5(open(tmp, "rb").read()).hexdigest()
            if h != want_md5:
                print(f"FAIL md5 {path}: got {h}, want {want_md5}")
                os.unlink(tmp)
                continue
        os.rename(tmp, dst)
        ok += 1
        if ok % 20 == 0:
            print(f"  ...{ok} downloaded")
    print(f"done: {ok} downloaded, {skip} already present")
    # final verify
    bad = 0
    for path, want, want_md5 in jobs:
        dst = os.path.join(OUT, path.replace("assets/models/2k26/", ""))
        if not os.path.exists(dst) or os.path.getsize(dst) != want:
            bad += 1
            print("MISSING/BAD:", path)
    print("verify:", "ALL OK" if bad == 0 else f"{bad} BAD")


if __name__ == "__main__":
    main()
