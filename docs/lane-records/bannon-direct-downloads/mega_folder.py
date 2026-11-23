#!/usr/bin/env python3
"""Mega public-folder downloader using only stdlib + curl + openssl.

Usage: mega_folder.py <folder_url> <outdir>

- Lists the folder via POST [{"a":"f","c":1,"r":1}] to cs?id=1&n=<handle>.
- Folder key (16 bytes, from URL fragment) ECB-decrypts every node key.
- Folder keys decrypt folder attrs (AES-CBC, zero IV); file keys are
  32-byte XOR-folded (aes = k[0:16]^k[16:32], iv = k[16:24]).
- Each file is fetched via {"a":"g","p":handle,"g":1} + AES-128-CTR.
- Preserves the folder tree under outdir; verifies byte counts.
"""
import base64, json, os, subprocess, sys, urllib.request

MEGA_API = "https://g.api.mega.co.nz/cs"
UA = {"User-Agent": "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0 Safari/537.36"}

def b64d(s):
    s = s.replace("-", "+").replace("_", "/")
    return base64.b64decode(s + "=" * (-len(s) % 4))

def api_call(reqs, seq=1, node=None):
    url = f"{MEGA_API}?id={seq}" + (f"&n={node}" if node else "")
    data = json.dumps(reqs).encode()
    req = urllib.request.Request(url, data=data,
                                 headers={**UA, "Content-Type": "application/json"})
    with urllib.request.urlopen(req, timeout=60) as r:
        return json.load(r)

def openssl(args, data):
    p = subprocess.run(["openssl"] + args, input=data, capture_output=True)
    if p.returncode != 0:
        raise RuntimeError(f"openssl {' '.join(args[:3])} failed: {p.stderr[:200]}")
    return p.stdout

def ecb_dec(key16, data):
    return openssl(["enc", "-d", "-aes-128-ecb", "-K", key16.hex(), "-nopad"], data)

def cbc_dec(key16, data):
    return openssl(["enc", "-d", "-aes-128-cbc", "-K", key16.hex(), "-iv", "00" * 16, "-nopad"], data)

def attr_name(key16, at_b64):
    raw = cbc_dec(key16, b64d(at_b64))
    if not raw.startswith(b"MEGA"):
        return None
    try:
        return json.loads(raw[4:].rstrip(b"\x00").decode("utf-8", "ignore")).get("n")
    except Exception:
        return None

def main():
    url, outdir = sys.argv[1], sys.argv[2]
    assert "/folder/" in url, "not a folder link"
    handle = url.split("/folder/", 1)[1].split("#", 1)[0].split("?", 1)[0]
    folder_key = b64d(url.split("#", 1)[1])
    assert len(folder_key) == 16, f"folder key is {len(folder_key)} bytes, expected 16"

    resp = api_call([{"a": "f", "c": 1, "r": 1}], node=handle)
    if isinstance(resp, list) and isinstance(resp[0], int):
        print(f"folder list API error {resp[0]}")
        sys.exit(2)
    nodes = resp[0].get("f", [])
    print(f"{len(nodes)} nodes in folder")

    # decrypt node keys + names (k can hold several "handle:key" parts
    # separated by "/"; try each and keep the one whose attrs validate)
    by_handle = {}
    for n in nodes:
        n["_name"] = None
        n["_key"] = None
        for kpart in n["k"].split("/"):
            if ":" not in kpart:
                continue
            try:
                nkey = ecb_dec(folder_key, b64d(kpart.split(":", 1)[1]))
            except Exception:
                continue
            if n["t"] == 1:
                name = attr_name(nkey, n["a"])
                if name is not None:
                    n["_key"], n["_name"] = nkey, name
                    break
            else:
                if len(nkey) != 32:
                    continue
                aes = bytes(a ^ b for a, b in zip(nkey[:16], nkey[16:32]))
                name = attr_name(aes, n["a"])
                if name is not None:
                    n["_key"], n["_aes"], n["_name"] = nkey, aes, name
                    break
        if n["_name"] is None:
            n["_name"] = n["h"]
        by_handle[n["h"]] = n

    # build paths (root folder's parent is the shared handle itself or absent)
    def path_of(n):
        parts = []
        cur = n
        while cur is not None:
            parts.append(cur.get("_name") or cur["h"])
            cur = by_handle.get(cur.get("p"))
        parts.reverse()
        return os.path.join(*parts)

    files = [n for n in nodes if n["t"] == 0]
    total = sum(n.get("s", 0) for n in files)
    print(f"{len(files)} files, {total} bytes total")
    if not files:
        print("folder contains no files")
        return

    ok, bad = 0, []
    for n in files:
        rel = path_of(n)
        if n.get("_key") is None:
            print(f"  SKIP {rel}: no usable key")
            bad.append(rel)
            continue
        dest = os.path.join(outdir, rel)
        os.makedirs(os.path.dirname(dest), exist_ok=True)
        # folder files are NODE handles: 'g' takes 'n', not 'p' (mega.py _download_file)
        g = api_call([{"a": "g", "n": n["h"], "g": 1}], node=handle)
        if isinstance(g, list):
            g = g[0]
        if isinstance(g, int):
            print(f"  SKIP {rel}: API error {g}")
            bad.append(rel)
            continue
        enc = dest + ".enc"
        subprocess.run(["curl", "-sL", "-o", enc, g["g"]], check=True)
        iv_hex = n["_key"][16:24].hex() + "00" * 8
        subprocess.run(["openssl", "enc", "-d", "-aes-128-ctr",
                        "-K", n["_aes"].hex(), "-iv", iv_hex,
                        "-in", enc, "-out", dest], check=True)
        os.remove(enc)
        got = os.path.getsize(dest)
        if got != n.get("s"):
            print(f"  SIZE MISMATCH {rel}: got {got}, expected {n.get('s')}")
            bad.append(rel)
        else:
            ok += 1
    print(f"done: {ok} ok, {len(bad)} failed")
    for b in bad:
        print("  failed:", b)
    sys.exit(1 if bad else 0)

if __name__ == "__main__":
    main()
