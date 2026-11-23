#!/usr/bin/env python3
"""Recursive MEGA public-folder downloader (handles nested subfolders + multi-pair k).
Usage: mega_folder_dl2.py <folder_url> <dest_dir>
The MEGA 'f' call returns only immediate children for folder links, so each
subfolder is re-listed with its own handle as 'n'."""
import json, os, random, sys
import requests
from mega import Mega
from mega.crypto import base64_to_a32, base64_url_decode, decrypt_attr, decrypt_key

def fold(key8):
    return (key8[0] ^ key8[4], key8[1] ^ key8[5], key8[2] ^ key8[6], key8[3] ^ key8[7])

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
    pairs = []
    for part in kfield.split("/"):
        if ":" in part:
            h, b = part.split(":", 1)
            pairs.append((h, b))
    return pairs

def list_folder(handle):
    seq = random.randint(0, 2**31 - 1)
    resp = requests.post("https://g.api.mega.co.nz/cs?id=%d&n=%s" % (seq, handle),
                         json=[{"a": "f", "c": 1, "ca": 1, "r": 1}], timeout=60)
    resp.raise_for_status()
    data = resp.json()
    return data[0]["f"] if isinstance(data, list) else data["f"]

url, dest_dir = sys.argv[1], sys.argv[2]
handle = url.split("/folder/")[1].split("#")[0]
root_key = base64_to_a32(url.split("#")[1])

by_handle = {}
resolved = {}
known_keys = {"ROOT": root_key}

def resolve_nodes(nodes):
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
                        print("RESOLVED %s name=%r type=%d size=%s (via %s)" % (h, attrs["n"], n["t"], n.get("s"), label), flush=True)
                        break
                if h in resolved:
                    break

# BFS over folders
queue = [handle]
all_nodes = []
seen_handles = set()
while queue:
    h = queue.pop(0)
    if h in seen_handles:
        continue
    seen_handles.add(h)
    try:
        nodes = list_folder(h)
    except Exception as e:
        print("LIST FAIL %s: %s" % (h, e), flush=True)
        continue
    print("LIST %s: %d nodes" % (h, len(nodes)), flush=True)
    for n in nodes:
        by_handle[n["h"]] = n
        all_nodes.append(n)
    resolve_nodes(nodes)
    for n in nodes:
        if n["t"] == 1 and n["h"] in resolved:
            queue.append(n["h"])

unresolved = [n["h"] for n in all_nodes if n["h"] not in resolved]
if unresolved:
    print("UNRESOLVED: %s" % unresolved, flush=True)

def node_path(h):
    parts = []
    cur = h
    while cur in by_handle:
        parts.append(resolved[cur][1]["n"])
        cur = by_handle[cur].get("p")
    return os.path.join(*reversed(parts)) if parts else ""

mega = Mega()
m = mega.login()
_orig_post = requests.post
def _post_with_folder(u, params=None, **kw):
    if "g.api.mega.co.nz/cs" in u:
        params = dict(params or {})
        params.setdefault("n", handle)
    return _orig_post(u, params=params, **kw)
requests.post = _post_with_folder

n_dl = 0
for n in all_nodes:
    if n["t"] != 0 or n["h"] not in resolved:
        continue
    key, attrs = resolved[n["h"]]
    rel = node_path(n["h"])
    out_path = os.path.join(dest_dir, rel)
    os.makedirs(os.path.dirname(out_path), exist_ok=True)
    if os.path.exists(out_path) and os.path.getsize(out_path) == n.get("s"):
        print("SKIP exists %s" % rel, flush=True)
        n_dl += 1
        continue
    print("DOWNLOADING %s (%s bytes) -> %s" % (rel, n.get("s"), out_path), flush=True)
    file_dict = {"h": n["h"], "k": fold(key), "iv": key[4:6] + (0, 0), "meta_mac": key[6:8]}
    try:
        got = m._download_file(file_handle=n["h"], file_key=None,
                               dest_path=os.path.dirname(out_path),
                               dest_filename=os.path.basename(out_path),
                               file=file_dict)
        n_dl += 1
        print("  OK %s" % rel, flush=True)
    except Exception as e:
        print("  FAIL %s: %s" % (rel, e), flush=True)
print("DONE: %d files" % n_dl, flush=True)
