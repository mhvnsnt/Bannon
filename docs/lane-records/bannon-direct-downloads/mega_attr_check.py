#!/usr/bin/env python3
"""Check whether each PWM mod's Mega key actually decrypts its file's
attributes (cheap proof the key is good, before downloading anything)."""
import base64, json, subprocess, sys, urllib.request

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

ITEMS = {
    "matt_hardy": "20261018204532191",
    "shane_attitude": "20261101212153709224",
    "ospreay": "106351d36875b44f82d04dbda0e5f636",
    "fenix": "6ad01f414926344bef9ee2d359647912",
}
for name, token in ITEMS.items():
    try:
        mod = get_json(f"{PWM_BASE}/mod/{token}", headers={"X-API-Token": PWM_TOKEN, "Accept": "application/json"})
        url = mod["url"]
        file_id = url.split("/file/", 1)[1].split("#", 1)[0].split("?", 1)[0]
        key = b64d(url.split("#", 1)[1])
        resp = get_json(f"{MEGA_API}?id=1", data=json.dumps([{"a": "g", "p": file_id, "g": 1}]).encode(),
                        headers={"Content-Type": "application/json"})[0]
        if isinstance(resp, int):
            print(f"{name}: API error {resp}", flush=True)
            continue
        at = b64d(resp["at"])
        p = subprocess.run(["openssl", "enc", "-d", "-aes-128-cbc", "-K", key[:16].hex(),
                            "-iv", "00" * 16, "-nopad"], input=at, capture_output=True)
        ok = p.stdout.startswith(b"MEGA")
        print(f"{name}: size={resp['s']} attr_ok={ok} " + (p.stdout[:70].decode("utf-8", "ignore") if ok else p.stdout[:20].hex()), flush=True)
    except Exception as e:
        print(f"{name}: FAILED {e}", flush=True)
