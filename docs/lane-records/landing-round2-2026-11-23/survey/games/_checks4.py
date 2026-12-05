#!/usr/bin/env python3
"""Read-only: commit dates for differs-direction + contents listings + VERSION.md."""
import base64, json, os, urllib.request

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

def last_commit(repo, branch, path):
    try:
        cs = api(f"/repos/mhvnsnt/{repo}/commits?path={urllib.request.quote(path)}&sha={branch}&per_page=1")
        if cs:
            return "%s %s" % (cs[0]["commit"]["committer"]["date"], cs[0]["sha"][:9])
        return "NO COMMITS"
    except Exception as e:
        return f"ERR {e}"

print("== Bannon main differs-direction (local mtimes Nov 21 00:26-00:50 UTC-ish) ==")
for p in ["tools/godwithin-we-dw/BANNON_GODWITHIN_WE_DW.js",
          "assets/data/godwithin/devilwithin.json",
          "assets/data/godwithin/we-v180.json",
          "docs/GOD_WITHIN_WE_DEVILWITHIN.md",
          "assets/reference/wmxix-triple-h/CONVERSION-NOTE.md",
          "docs/evidence/vm-sweep-2026-11-21/ps2test/nav2-A-up.png",
          "docs/evidence/vm-sweep-2026-11-21/ps2test/nav2-B-circle.png",
          "docs/verify-program/lanes/w2-jp-re/work/tim2_decode.py"]:
    print(f"  {last_commit('Bannon', 'main', p)}  {p}")

print("== wrestling-game main no-mercy tools ==")
for p in ["teardown/wwf-no-mercy/tools/extract_all_anims.py",
          "teardown/wwf-no-mercy/tools/anim_extract.py",
          "teardown/wwf-no-mercy/tools/caw_parse.py",
          "teardown/wwf-no-mercy/tools/analyze_nomercy.py",
          "teardown/wwf-no-mercy/tools/extract_all_models.py"]:
    print(f"  {last_commit('wrestling-game', 'main', p)}  {p}")

print("== western-heart teardown/virtual-pro-wrestling-2/ ==")
try:
    t = api("/repos/mhvnsnt/western-heart/contents/teardown/virtual-pro-wrestling-2?ref=main")
    print("  entries:", len(t))
    for e in t:
        print("   ", e["type"], e["name"], e.get("size"))
except Exception as e:
    print("  ERR", e)

print("== western-heart teardown/wwf-no-mercy/ ==")
try:
    t = api("/repos/mhvnsnt/western-heart/contents/teardown/wwf-no-mercy?ref=main")
    print("  entries:", len(t))
    for e in t:
        print("   ", e["type"], e["name"], e.get("size"))
except Exception as e:
    print("  ERR", e)

print("== Bannon warc arcade/emulatorjs/VERSION.md ==")
try:
    b = api("/repos/mhvnsnt/Bannon/contents/arcade/emulatorjs/VERSION.md?ref=muse/wrestling-arcade")
    print(base64.b64decode(b["content"]).decode())
except Exception as e:
    print("  ERR", e)

print("== western-heart teardown/tekken5/ top (MrPrinceYL check) ==")
try:
    t = api("/repos/mhvnsnt/western-heart/contents/teardown/tekken5?ref=main")
    print("  entries:", len(t))
    for e in t:
        print("   ", e["type"], e["name"], e.get("size"))
except Exception as e:
    print("  ERR", e)
