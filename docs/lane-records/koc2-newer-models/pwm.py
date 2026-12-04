#!/usr/bin/env python3
"""PWM (prowrestlingmods.io) API helper.

The API token is re-fetched from the public PWM homepage Nuxt config on every
run (same token the web client sends as X-API-Token). NEVER store it in a file.
"""
import json, re, sys, urllib.request, urllib.parse

BASE = "https://api.prowrestlingmods.io"
HOME = "https://prowrestlingmods.io/"

def get_token():
    req = urllib.request.Request(HOME, headers={"User-Agent": "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0 Safari/537.36"})
    html = urllib.request.urlopen(req, timeout=30).read().decode("utf-8", "replace")
    m = re.search(r'apiToken:"([0-9a-f]+)"', html)
    if not m:
        raise RuntimeError("token not found in homepage Nuxt config")
    return m.group(1)

def api(path, params=None, token=None):
    if token is None:
        token = get_token()
    url = BASE + path
    if params:
        url += "?" + urllib.parse.urlencode(params)
    req = urllib.request.Request(url, headers={
        "User-Agent": "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0 Safari/537.36",
        "X-API-Token": token,
    })
    with urllib.request.urlopen(req, timeout=60) as r:
        return json.loads(r.read().decode("utf-8", "replace"))

def search(query, per_page=25, token=None):
    """Global search over uploads. Returns parsed JSON."""
    return api("/api/data/2km_uploads", {"search": query, "approved": 1, "per_page": per_page}, token)

def by_owner(steamid, per_page=100, token=None):
    return api("/api/data/2km_uploads", {"owner": steamid, "approved": 1, "per_page": per_page}, token)

if __name__ == "__main__":
    q = sys.argv[1] if len(sys.argv) > 1 else "Nakamura"
    res = search(q)
    print("top-level keys:", list(res.keys()) if isinstance(res, dict) else type(res))
    data = res.get("data") if isinstance(res, dict) else res
    if isinstance(data, dict):
        print("data keys:", list(data.keys()))
        items = data.get("data") or data.get("uploads") or []
    else:
        items = data or []
    print("items:", len(items))
    for it in items[:10]:
        print(json.dumps(it, indent=1)[:1200])
