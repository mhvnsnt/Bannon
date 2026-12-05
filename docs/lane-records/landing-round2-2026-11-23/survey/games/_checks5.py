#!/usr/bin/env python3
"""Read-only final verification batch: vpw2 english-complete, wh no-mercy shas."""
import json, os, urllib.request

API = "https://api.github.com"

def load_token():
    env_path = os.path.expanduser("~/workspace/mpersona-scaffold/.env")
    key = "GITHUB_" + "PERSONAL_ACCESS_" + "TOKEN"
    with open(env_path) as f:
        for line in f:
            line = line.strip()
            if line.startswith(key + "="):
                val = line.split("=", 1)[1].strip().strip('"').strip("'")
                if val:
                    return val
    raise SystemExit("token not found")

TOKEN = load_token()

def api(path):
    req = urllib.request.Request(API + path, headers={
        "Authorization": "Bearer " + TOKEN,
        "Accept": "application/vnd.github+json",
        "User-Agent": "survey-lane3-readonly",
    })
    with urllib.request.urlopen(req, timeout=60) as r:
        return json.load(r)

def listing(repo, path, ref="main"):
    try:
        t = api(f"/repos/mhvnsnt/{repo}/contents/{path}?ref={ref}")
        if isinstance(t, dict):
            return [("file", t["name"], t.get("size"), t.get("sha"))]
        return [(e["type"], e["name"], e.get("size"), e.get("sha")) for e in t]
    except Exception as e:
        return [("ERR", str(e), None, None)]

print("== wh teardown/virtual-pro-wrestling-2/english-complete/ ==")
for row in listing("western-heart", "teardown/virtual-pro-wrestling-2/english-complete"):
    print("  ", row)
print("== wh teardown/virtual-pro-wrestling-2/tools/ ==")
for row in listing("western-heart", "teardown/virtual-pro-wrestling-2/tools"):
    print("  ", row)
print("== wh teardown/virtual-pro-wrestling-2/text/ ==")
for row in listing("western-heart", "teardown/virtual-pro-wrestling-2/text"):
    print("  ", row)
print("== wh teardown/wwf-no-mercy/tools/ ==")
for row in listing("western-heart", "teardown/wwf-no-mercy/tools"):
    print("  ", row)
print("== wh teardown/wwf-no-mercy key-file shas (compare vs local gitsha) ==")
for f in ["FILE-TABLE-CATALOGUE.md", "WIRING-INVENTORY.md", "file-table.csv",
          "AKI-TEKKEN3-RETARGET.md", "TEARDOWN.md"]:
    print("  ", f, listing("western-heart", f"teardown/wwf-no-mercy/{f}"))
print("== wh teardown/virtual-pro-wrestling-2 key-file shas ==")
for f in ["FILE-TABLE-CATALOGUE.md", "file-table.csv", "census.json"]:
    print("  ", f, listing("western-heart", f"teardown/virtual-pro-wrestling-2/{f}"))
print("== Bannon commit 4e342c4df (CONVERSION-NOTE.md) ==")
try:
    c = api("/repos/mhvnsnt/Bannon/commits/4e342c4df")
    print("  ", c["commit"]["committer"]["date"], "|", c["commit"]["message"].splitlines()[0])
    for fl in c.get("files", [])[:10]:
        print("   ", fl["status"], fl["filename"])
except Exception as e:
    print("  ERR", e)
print("== wh teardown/virtual-pro-wrestling-2/english-complete recursive? check raw/ ==")
for row in listing("western-heart", "teardown/virtual-pro-wrestling-2/raw"):
    print("  ", row)
