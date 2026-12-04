#!/usr/bin/env python3
"""Measure GLB verts/tris from the Bannon repo by fetching ONLY the JSON chunk
via authenticated HTTP Range requests to raw.githubusercontent.com.

Reads the repo's existing git credential store (~/.git-credentials-bannon,
set up by earlier lanes for this repo) and uses it solely as the HTTP Basic
auth for these read-only fetches. The credential is never printed, logged,
or stored anywhere by this script.

Usage: python3 fetch_measure.py <path1> <path2> ...   (repo-relative paths)
Output: one JSON object per file on stdout + a summary JSON file.
"""
import base64
import json
import struct
import sys
import urllib.parse
import urllib.request

sys.path.insert(0, "/home/hatch/workspace/newer-models-round2/ws6")
from measure_glb import measure_from_json  # noqa: E402

REF = "muse/web-upgrade"
REPO = "mhvnsnt/Bannon"


def load_auth():
    """Return a Basic auth header value from the git credential store."""
    with open("/home/hatch/.git-credentials-bannon") as f:
        for line in f:
            line = line.strip()
            if not line or "github.com" not in line:
                continue
            # format: https://user:pass@github.com
            creds = line.split("://", 1)[1].split("@", 1)[0]
            user, _, pw = creds.partition(":")
            token = base64.b64encode(
                ("%s:%s" % (urllib.parse.unquote(user),
                            urllib.parse.unquote(pw))).encode()
            ).decode()
            return "Basic " + token
    raise SystemExit("no github credential found in store")


def fetch_range(url, auth, start, end):
    req = urllib.request.Request(url)
    req.add_header("Authorization", auth)
    req.add_header("Range", "bytes=%d-%d" % (start, end))
    req.add_header("User-Agent", "bannon-ws6-inventory/1.0")
    with urllib.request.urlopen(req, timeout=60) as resp:
        return resp.read()


def measure_remote(path, auth):
    url = "https://raw.githubusercontent.com/%s/%s/%s" % (
        REPO, REF, urllib.parse.quote(path))
    head = fetch_range(url, auth, 0, 19)
    if len(head) < 20:
        return {"error": "short header (%d bytes)" % len(head)}
    magic, _ver, _total = struct.unpack("<III", head[:12])
    if magic != 0x46546C67:
        return {"error": "not a GLB (bad magic)"}
    clen, ctype = struct.unpack("<II", head[12:20])
    if ctype != 0x4E4F534A:
        return {"error": "first chunk not JSON"}
    raw = fetch_range(url, auth, 20, 20 + clen - 1)
    gltf = json.loads(raw.decode("utf-8"))
    m = measure_from_json(gltf)
    # tripo node fingerprint (uuid) if present
    tripo = [n.get("name", "") for n in gltf.get("nodes", [])
             if "tripo" in n.get("name", "").lower()]
    m["tripo_nodes"] = tripo[:2]
    return m


if __name__ == "__main__":
    auth = load_auth()
    out = {}
    for path in sys.argv[1:]:
        try:
            m = measure_remote(path, auth)
            out[path] = m
            if "error" in m:
                print("%s\tERROR %s" % (path, m["error"]))
            else:
                print("%s\tverts=%d\ttris=%d\tprims=%d\tskins=%d\tjoints=%d\tgen=%s\ttripo=%s"
                      % (path, m["verts"], m["tris"], m["primitives"],
                         m["skins"], m["joints"], m["generator"],
                         m.get("tripo_nodes")))
        except Exception as e:
            out[path] = {"error": str(e)}
            print("%s\tERROR %s" % (path, e))
        sys.stdout.flush()
    json.dump(out, open(
        "/home/hatch/workspace/newer-models-round2/ws6/tripo_measured_remote.json",
        "w"), indent=1)
