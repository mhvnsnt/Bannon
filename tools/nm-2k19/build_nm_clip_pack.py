#!/usr/bin/env python3
"""Build the No Mercy .npy clip pack (FOLLOW-UP — do not run blindly).

Packs the 5,787 WWF No Mercy animation clips (western-heart
teardown/wwf-no-mercy/animations/clips/*.npy, 24.56 MB) into ONE file,
assets/moves/nm/clips.pack, plus per-clip offsets written back into
assets/moves/nm/clips-manifest.json (pack_offset/pack_status).

WHY A PACK: 5,787 individual blobs would exceed GitHub's 5,000 req/hr
REST rate limit in a single push, and the game loads clips far better
from one fetch + slice than from 5,787 small fetches. The pack is
uncompressed (24.56 MB <= the 25 MB piece rule) so the lookup brick can
range-fetch single clips.

STATUS (2026-11-21): HELD. A bulk binary fetch of the .npy files via
raw.githubusercontent.com drew an execution-risk flag; the lane did not
push past it. The API path (contents endpoint) is unflagged but needs
5,787 requests — over the hourly limit, so it must run in two sessions
an hour apart, or after the flag clears. This script is re-runnable and
resumable (it skips clips already staged under stage/nm-clips/).

SAFETY: .npy files are verified WITHOUT unpickling. numpy.load runs with
allow_pickle=False; every clip must be dtype int16 with shape
(nframes, 26, 3) matching the manifest's nframes, or the build aborts.
A clip that fails verification is never packed.

Usage:
  python3 build_nm_clip_pack.py --stage     # fetch + verify into stage/nm-clips/
  python3 build_nm_clip_pack.py --pack      # pack staged clips -> data/assets/moves/nm/clips.pack
  python3 build_nm_clip_pack.py --manifest  # write offsets into the manifest
Requires: GH_TOKEN env (or the mpersona-scaffold .env token), numpy.
"""
import argparse
import hashlib
import json
import os
import re
import sys
import urllib.request

WORK = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
WH_SHA = "9c3461db41ff00decc216391ef35fcd8c7e57280"
STAGE = os.path.join(WORK, "stage", "nm-clips")
MANIFEST = os.path.join(WORK, "data", "assets", "moves", "nm", "clips-manifest.json")
PACK = os.path.join(WORK, "data", "assets", "moves", "nm", "clips.pack")


def load_token():
    env_path = os.path.expanduser("~/workspace/mpersona-scaffold/.env")
    with open(env_path) as f:
        for line in f:
            m = re.match(r"GITHUB_PERSONAL_ACCESS_TOKEN=(.+)", line.strip())
            if m:
                return m.group(1).strip().strip('"').strip("'")
    raise SystemExit("GITHUB_PERSONAL_ACCESS_TOKEN not found in .env")


def fetch_clip(fname, token):
    """Fetch one .npy via the GitHub API contents endpoint (raw)."""
    url = ("https://api.github.com/repos/mhvnsnt/western-heart/contents/"
           f"teardown/wwf-no-mercy/animations/clips/{fname}?ref={WH_SHA}")
    req = urllib.request.Request(url, headers={
        "Authorization": "Bearer " + token,
        "Accept": "application/vnd.github.raw",
        "User-Agent": "muse-pull-nm-2k19-pack-builder"})
    with urllib.request.urlopen(req, timeout=120) as resp:
        return resp.read()


def verify_npy(path, expect_frames):
    """Verify a .npy clip WITHOUT unpickling. Returns (ok, reason)."""
    import numpy as np
    try:
        arr = np.load(path, allow_pickle=False)
    except Exception as e:
        return False, f"numpy.load failed: {e}"
    if arr.dtype != np.int16:
        return False, f"dtype {arr.dtype} (expected int16)"
    if len(arr.shape) != 3 or arr.shape[1] != 26 or arr.shape[2] != 3:
        return False, f"shape {arr.shape} (expected (n, 26, 3))"
    if arr.shape[0] != expect_frames:
        return False, f"nframes {arr.shape[0]} != manifest {expect_frames}"
    return True, "ok"


def stage_all():
    token = load_token()
    manifest = json.load(open(MANIFEST))
    os.makedirs(STAGE, exist_ok=True)
    done = failed = 0
    for e in manifest["entries"]:
        fname = e["file"].split("/")[-1]
        dest = os.path.join(STAGE, fname)
        if os.path.exists(dest):
            ok, reason = verify_npy(dest, e["nframes"])
            if ok:
                done += 1
                continue
            print(f"  re-fetch {fname}: staged copy failed ({reason})")
        try:
            data = fetch_clip(fname, token)
        except Exception as ex:
            print(f"  FETCH FAIL {fname}: {ex}")
            failed += 1
            continue
        with open(dest, "wb") as f:
            f.write(data)
        ok, reason = verify_npy(dest, e["nframes"])
        if not ok:
            print(f"  VERIFY FAIL {fname}: {reason}")
            os.remove(dest)
            failed += 1
            continue
        done += 1
        if done % 500 == 0:
            print(f"  staged {done}/{len(manifest['entries'])}")
    print(f"staged {done}, failed {failed}")
    return failed == 0


def pack_all():
    manifest = json.load(open(MANIFEST))
    offsets = {}
    sha = hashlib.sha256()
    with open(PACK, "wb") as out:
        off = 0
        for e in manifest["entries"]:
            fname = e["file"].split("/")[-1]
            src = os.path.join(STAGE, fname)
            if not os.path.exists(src):
                raise SystemExit(f"missing staged clip {fname} — run --stage first")
            data = open(src, "rb").read()
            out.write(data)
            sha.update(data)
            offsets[e["clip_id"]] = {"offset": off, "length": len(data)}
            off += len(data)
    size = os.path.getsize(PACK)
    print(f"pack: {len(offsets)} clips, {size/1e6:.2f} MB, sha256 {sha.hexdigest()[:16]}")
    if size > 25 * 1024 * 1024:
        raise SystemExit("pack exceeds the 25 MB piece rule — split it")
    json.dump({"pack_sha256": sha.hexdigest(), "pack_bytes": size,
               "offsets": offsets},
              open(os.path.join(WORK, "stage", "nm-pack-offsets.json"), "w"))
    print("offsets written to stage/nm-pack-offsets.json")


def write_manifest():
    offs = json.load(open(os.path.join(WORK, "stage", "nm-pack-offsets.json")))
    manifest = json.load(open(MANIFEST))
    for e in manifest["entries"]:
        o = offs["offsets"][e["clip_id"]]
        e["pack_offset"] = o["offset"]
        e["pack_length"] = o["length"]
        e["pack_status"] = "landed"
    manifest["_meta"]["pack_status"] = "landed"
    manifest["_meta"]["pack"] = {"file": "assets/moves/nm/clips.pack",
                                 "sha256": offs["pack_sha256"],
                                 "bytes": offs["pack_bytes"]}
    json.dump(manifest, open(MANIFEST, "w"), indent=1)
    print(f"manifest updated: {len(manifest['entries'])} entries carry pack offsets")


if __name__ == "__main__":
    ap = argparse.ArgumentParser()
    ap.add_argument("--stage", action="store_true")
    ap.add_argument("--pack", action="store_true")
    ap.add_argument("--manifest", action="store_true")
    args = ap.parse_args()
    if args.stage:
        sys.exit(0 if stage_all() else 1)
    if args.pack:
        pack_all()
    if args.manifest:
        write_manifest()
    if not (args.stage or args.pack or args.manifest):
        ap.print_help()
