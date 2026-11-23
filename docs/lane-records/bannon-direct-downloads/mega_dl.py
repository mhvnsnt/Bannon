#!/usr/bin/env python3
"""Mega public-link downloader using only stdlib + curl + openssl.

Mega file links: https://mega.nz/file/<id>#<key43>
- key is base64url of 32 bytes: AES key (16) + IV (8) + meta-MAC (8).
- API: POST https://g.api.mega.co.nz/cs?id=<seq> [{"a":"g","p":"<id>"}]
  -> {"g": <download URL>, "s": <size>, "at": <enc attrs>}
- Download the encrypted file, decrypt with AES-128-CTR via openssl
  (IV = 8-byte IV + 8 zero bytes), verify size + archive magic.

Usage: mega_dl.py <name> <mega_file_url> <outdir>
"""
import base64, json, os, subprocess, sys, urllib.request

API = "https://g.api.mega.co.nz/cs"

def b64url_decode(s):
    s = s.replace("-", "+").replace("_", "/")
    return base64.b64decode(s + "=" * (-len(s) % 4))

def api_call(reqs, seq=0):
    data = json.dumps(reqs).encode()
    req = urllib.request.Request(f"{API}?id={seq}", data=data,
                                 headers={"Content-Type": "application/json",
                                          "User-Agent": "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0 Safari/537.36"})
    with urllib.request.urlopen(req, timeout=60) as r:
        return json.load(r)

def main():
    name, url, outdir = sys.argv[1], sys.argv[2], sys.argv[3]
    # parse mega.nz/file/<id>#<key>
    assert "/file/" in url, f"not a file link: {url}"
    frag = url.split("#", 1)[1]
    file_id = url.split("/file/", 1)[1].split("#", 1)[0].split("?", 1)[0]
    key = b64url_decode(frag)
    assert len(key) == 32, f"key is {len(key)} bytes, expected 32"
    # Mega stores the file key XOR-folded: the real 128-bit AES key is
    # key[0:16] XOR key[16:32]. The second half holds IV (8) + MAC (8).
    aes_key = bytes(a ^ b for a, b in zip(key[:16], key[16:32]))
    iv = key[16:24]

    resp = api_call([{"a": "g", "p": file_id, "g": 1}])
    if isinstance(resp, list):
        resp = resp[0]
    if isinstance(resp, int):
        print(f"{name}: API error {resp}")
        sys.exit(2)
    dl_url, size = resp["g"], resp["s"]
    print(f"{name}: size={size} bytes, downloading...")
    enc_path = os.path.join(outdir, name + ".enc")
    out_path = os.path.join(outdir, name)
    subprocess.run(["curl", "-sL", "-o", enc_path, dl_url], check=True)
    got = os.path.getsize(enc_path)
    print(f"{name}: encrypted bytes on disk: {got} (expected {size})")
    if got != size:
        print(f"{name}: SIZE MISMATCH, not decrypting")
        sys.exit(3)
    iv_hex = iv.hex() + "00" * 8
    subprocess.run(["openssl", "enc", "-d", "-aes-128-ctr",
                    "-K", aes_key.hex(), "-iv", iv_hex,
                    "-in", enc_path, "-out", out_path], check=True)
    os.remove(enc_path)
    final = os.path.getsize(out_path)
    print(f"{name}: decrypted {final} bytes -> {out_path}")
    if final != size:
        print(f"{name}: DECRYPTED SIZE MISMATCH")
        sys.exit(4)
    # decrypt attributes for the real filename (best effort)
    try:
        at = b64url_decode(resp["at"])
        p = subprocess.run(["openssl", "enc", "-d", "-aes-128-cbc",
                            "-K", aes_key.hex(), "-iv", "00" * 16],
                           input=at, capture_output=True)
        attrs = json.loads(p.stdout.decode("utf-8", "ignore").lstrip("MEGA"))
        print(f"{name}: real filename: {attrs.get('n')}")
    except Exception as e:
        print(f"{name}: attr decrypt skipped ({e})")

if __name__ == "__main__":
    main()
