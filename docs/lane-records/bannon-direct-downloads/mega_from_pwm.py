#!/usr/bin/env python3
"""Fetch a PWM mod's Mega URL straight from the API (no transcription)
and download+decrypt it. Usage: mega_from_pwm.py <mod_token> <out_name>"""
import base64, json, os, subprocess, sys, urllib.request

PWM_TOKEN = "5b9c67439c74afa50637ebeb8360d21e49a49cc2277dec657ebe8dd1c47f45e6"
PWM_BASE = "https://api.prowrestlingmods.io/api"
MEGA_API = "https://g.api.mega.co.nz/cs"
UA = {"User-Agent": "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0 Safari/537.36"}

def b64d(s):
    s = s.replace("-", "+").replace("_", "/")
    return base64.b64decode(s + "=" * (-len(s) % 4))

def get_json(url, data=None, headers=None):
    h = dict(UA)
    if headers: h.update(headers)
    req = urllib.request.Request(url, data=data, headers=h)
    with urllib.request.urlopen(req, timeout=60) as r:
        return json.load(r)

token, out_name = sys.argv[1], sys.argv[2]
mod = get_json(f"{PWM_BASE}/mod/{token}", headers={"X-API-Token": PWM_TOKEN, "Accept": "application/json"})
url = mod["url"]
print(f"mod: {mod.get('title')} | {mod.get('platform')}")
print(f"url: {url}")
assert "/file/" in url, "not a mega file link"
file_id = url.split("/file/", 1)[1].split("#", 1)[0].split("?", 1)[0]
key = b64d(url.split("#", 1)[1])
# Mega stores the file key XOR-folded: real AES key = key[0:16] ^ key[16:32]
aes_key = bytes(a ^ b for a, b in zip(key[:16], key[16:32]))
print(f"handle: {file_id}, key bytes: {len(key)}")
resp = get_json(f"{MEGA_API}?id=1", data=json.dumps([{"a": "g", "p": file_id, "g": 1}]).encode(),
                headers={"Content-Type": "application/json"})[0]
if isinstance(resp, int):
    print(f"API error {resp}")
    sys.exit(2)
print(f"size: {resp['s']}")
# attribute check FIRST (cheap proof the key is right)
at = b64d(resp["at"])
p = subprocess.run(["openssl", "enc", "-d", "-aes-128-cbc", "-K", aes_key.hex(),
                    "-iv", "00" * 16, "-nopad"], input=at, capture_output=True)
print("attr plaintext:", p.stdout[:80])
if not p.stdout.startswith(b"MEGA"):
    print("KEY MISMATCH: attributes do not decrypt — aborting before download")
    sys.exit(5)
enc_path, out_path = out_name + ".enc", out_name
subprocess.run(["curl", "-sL", "-o", enc_path, resp["g"]], check=True)
iv_hex = key[16:24].hex() + "00" * 8
subprocess.run(["openssl", "enc", "-d", "-aes-128-ctr", "-K", aes_key.hex(),
                "-iv", iv_hex, "-in", enc_path, "-out", out_path], check=True)
os.remove(enc_path)
print(f"done: {out_path} ({os.path.getsize(out_path)} bytes)")
