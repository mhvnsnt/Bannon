#!/usr/bin/env python3
"""Download a public MEGA folder via direct API + mega.py, handling multi-pair
k fields (each node key may be encrypted under several ancestor keys).
Usage: mega_folder_dl.py <folder_url> <dest_dir>
Recreates the folder tree under dest_dir/<root-folder-name>/."""
import json
import os
import random
import sys

import requests
from mega import Mega
from mega.crypto import (a32_to_base64, base64_to_a32, base64_url_decode,
                         decrypt_attr, decrypt_key)


def fold(key8):
    return (key8[0] ^ key8[4], key8[1] ^ key8[5], key8[2] ^ key8[6],
            key8[3] ^ key8[7])


def try_decrypt_attr(attr_b64, key):
    try:
        k4 = fold(key) if len(key) == 8 else key
        attrs = decrypt_attr(base64_url_decode(attr_b64), k4)
        if isinstance(attrs, dict) and "n" in attrs:
            return attrs
    except Exception:
        pass
    return None


def parse_k(kfield):
    """k field: 'handle1:b64key1/handle2:b64key2/...' -> [(handle, b64key)]"""
    pairs = []
    for part in kfield.split("/"):
        if ":" in part:
            h, b = part.split(":", 1)
            pairs.append((h, b))
    return pairs


url = sys.argv[1]
dest_dir = sys.argv[2]
handle = url.split("/folder/")[1].split("#")[0]
folder_key_b64 = url.split("#")[1]
root_key = base64_to_a32(folder_key_b64)

seq = random.randint(0, 2**31 - 1)
resp = requests.post(
    "https://g.api.mega.co.nz/cs?id=%d&n=%s" % (seq, handle),
    json=[{"a": "f", "c": 1, "ca": 1, "r": 1}],
    timeout=60,
)
resp.raise_for_status()
data = resp.json()
nodes = data[0]["f"] if isinstance(data, list) else data["f"]
print("NODES %d" % len(nodes), flush=True)

# Resolve keys top-down: root key known; a node's key may be encrypted under
# the root key or under any ancestor folder key. Iterate until stable.
by_handle = {n["h"]: n for n in nodes}
resolved = {}   # handle -> (key_a32, attrs)
known_keys = {"ROOT": root_key}  # label -> key; root key decrypts root-encrypted pairs

progress = True
while progress:
    progress = False
    for n in nodes:
        h = n["h"]
        if h in resolved:
            continue
        for kh, kb64 in parse_k(n["k"]):
            for label, anc_key in list(known_keys.items()):
                try:
                    cand = decrypt_key(base64_to_a32(kb64), anc_key)
                except Exception:
                    continue
                attrs = try_decrypt_attr(n["a"], cand)
                if attrs is not None:
                    resolved[h] = (cand, attrs)
                    known_keys[h] = cand
                    progress = True
                    print("RESOLVED %s name=%r type=%d size=%s (via %s)"
                          % (h, attrs["n"], n["t"], n.get("s"), label),
                          flush=True)
                    break
            if h in resolved:
                break

unresolved = [n["h"] for n in nodes if n["h"] not in resolved]
if unresolved:
    print("UNRESOLVED: %s" % unresolved, flush=True)

# Build paths: parent chain up to the (absent) root. Root folder name unknown
# from listing; use dest_dir itself as the root.
def node_path(h):
    parts = []
    cur = h
    while cur in by_handle:
        parts.append(resolved[cur][1]["n"])
        cur = by_handle[cur].get("p")
    return os.path.join(*reversed(parts)) if parts else ""

mega = Mega()
m = mega.login()

# Folder file nodes are NOT public files: the 'g' call must carry the folder
# handle as the 'n' query param (same as the listing call). Patch requests.post
# AFTER login (the login call itself rejects the extra param with EACCESS).
_orig_post = requests.post


def _post_with_folder(url, params=None, **kw):
    if "g.api.mega.co.nz/cs" in url:
        params = dict(params or {})
        params.setdefault("n", handle)
    return _orig_post(url, params=params, **kw)


requests.post = _post_with_folder

for n in nodes:
    if n["t"] != 0 or n["h"] not in resolved:
        continue
    key, attrs = resolved[n["h"]]
    rel = node_path(n["h"])
    out_path = os.path.join(dest_dir, rel)
    os.makedirs(os.path.dirname(out_path), exist_ok=True)
    print("DOWNLOADING %s (%s bytes) -> %s"
          % (rel, n.get("s"), out_path), flush=True)
    file_dict = {
        "h": n["h"],
        "k": fold(key),
        "iv": key[4:6] + (0, 0),
        "meta_mac": key[6:8],
    }
    got = m._download_file(
        file_handle=n["h"], file_key=None,
        dest_path=os.path.dirname(out_path),
        dest_filename=os.path.basename(out_path),
        file=file_dict)
    print("GOT %s size=%d" % (got, os.path.getsize(got)), flush=True)

print("DONE", flush=True)
