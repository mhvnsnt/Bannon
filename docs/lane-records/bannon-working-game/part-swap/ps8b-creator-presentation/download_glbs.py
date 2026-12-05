#!/usr/bin/env python3
"""PS-8b: download the donor hair GLBs + proof bases from main via the
GitHub contents API (raw media type — no base64 overhead).

Sources:
  donor_hair_picks.json — one skinned M_Hair donor per distinct character
  (83), picked from the repo's assets/creation/wwe2k26-part-donors.json.
  Plus BANNON_rigged.glb (default preview base) and
  kevin_nash_default.glb (Big Cash proof base).

Layout mirrors the repo: proof/<repo-path>, so the harness serves
the same relative URLs the app uses in production (the harness serves
proof/ as its root).

Resume-safe: files already on disk with a valid glTF magic are skipped.
Missing paths (the 16 unverified picks whose PRs never landed) are
recorded, not fatal — the gallery is generated only from what lands.

Writes download_log.json in this workdir.
Usage: GH_TOKEN=... python3 download_glbs.py
"""
import json
import os
import subprocess
import sys

WORK = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(WORK, "proof")
PICKS = os.path.join(WORK, "donor_hair_picks.json")
EXTRA = [
    "assets/models/BANNON_rigged.glb",
    "assets/models/2k26/kevin_nash/kevin_nash_default.glb",
]
LOG = os.path.join(WORK, "download_log.json")


def valid_glb(path):
    try:
        with open(path, "rb") as f:
            return f.read(4) == b"glTF"
    except OSError:
        return False


def main():
    if not os.environ.get("GH_TOKEN"):
        print("GH_TOKEN not set", file=sys.stderr)
        sys.exit(1)
    picks = json.load(open(PICKS))
    want = {}
    for ch, entry in picks.items():
        want[entry["glb"]] = ch
    for extra in EXTRA:
        want.setdefault(extra, "(extra)")
    print(f"{len(want)} GLBs wanted")
    log = {"ok": {}, "missing": [], "failed": []}
    if os.path.exists(LOG):
        log = json.load(open(LOG))
    total_bytes = 0
    for i, (glb, ch) in enumerate(sorted(want.items()), 1):
        out = os.path.join(OUT, glb)
        if os.path.exists(out) and valid_glb(out):
            sz = os.path.getsize(out)
            log["ok"][glb] = {"character": ch, "bytes": sz}
            total_bytes += sz
            print(f"[{i}/{len(want)}] SKIP (on disk) {glb} {sz}B")
            continue
        os.makedirs(os.path.dirname(out), exist_ok=True)
        r = subprocess.run(
            ["gh", "api", "-H", "Accept: application/vnd.github.raw",
             f"repos/mhvnsnt/Bannon/contents/{glb}"],
            capture_output=True, timeout=600)
        if r.returncode != 0:
            err = r.stderr.decode(errors="replace")[:300]
            if "404" in err or "Not Found" in err:
                log["missing"].append(glb)
                print(f"[{i}/{len(want)}] MISSING {glb}")
            else:
                log["failed"].append({"glb": glb, "err": err})
                print(f"[{i}/{len(want)}] FAILED {glb}: {err[:120]}")
            continue
        with open(out, "wb") as f:
            f.write(r.stdout)
        if not valid_glb(out):
            log["failed"].append({"glb": glb, "err": "bad glTF magic"})
            print(f"[{i}/{len(want)}] FAILED {glb}: bad glTF magic")
            os.remove(out)
            continue
        sz = os.path.getsize(out)
        log["ok"][glb] = {"character": ch, "bytes": sz}
        total_bytes += sz
        print(f"[{i}/{len(want)}] OK {glb} {sz}B")
        json.dump(log, open(LOG, "w"), indent=1)
    json.dump(log, open(LOG, "w"), indent=1)
    print(f"\ndone: {len(log['ok'])} ok ({total_bytes} bytes), "
          f"{len(log['missing'])} missing, {len(log['failed'])} failed")
    if log["missing"]:
        print("missing:", *log["missing"], sep="\n  ")


if __name__ == "__main__":
    main()
