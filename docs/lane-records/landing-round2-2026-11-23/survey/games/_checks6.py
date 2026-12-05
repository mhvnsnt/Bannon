#!/usr/bin/env python3
"""Final direction checks: repo commit dates for differs + PR states."""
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

def last_commit(repo, branch, path):
    try:
        cs = api(f"/repos/mhvnsnt/{repo}/commits?path={urllib.request.quote(path)}&sha={branch}&per_page=1")
        if cs:
            return "%s %s %s" % (cs[0]["commit"]["committer"]["date"], cs[0]["sha"][:9],
                                 cs[0]["commit"]["message"].splitlines()[0][:80])
        return "NO COMMITS"
    except Exception as e:
        return f"ERR {e}"

print("== no-mercy differs direction (local mtimes Nov 19 13:07-13:16 UTC) ==")
print("  Bannon main moves-m2 MOVE-ANIM-MAP.md:", last_commit("Bannon", "main", "docs/verify-program/lanes/moves-m2/work/MOVE-ANIM-MAP.md"))
print("  Bannon web-upgrade nm FORMAT.md:", last_commit("Bannon", "muse/web-upgrade", "assets/moves/nm/FORMAT.md"))
print("  wh vpw2/tools/extract_all_anims_w3c.py:", last_commit("western-heart", "main", "teardown/virtual-pro-wrestling-2/tools/extract_all_anims_w3c.py"))
print("  wh no-mercy/tools/anim_extract.py:", last_commit("western-heart", "main", "teardown/wwf-no-mercy/tools/anim_extract.py"))
print("  wh no-mercy/tools/extract_all_models.py:", last_commit("western-heart", "main", "teardown/wwf-no-mercy/tools/extract_all_models.py"))
print("  wh no-mercy/tools/extract_textures.py:", last_commit("western-heart", "main", "teardown/wwf-no-mercy/tools/extract_textures.py"))
print("  wh vpw2/tools/analyze_nomercy.py:", last_commit("western-heart", "main", "teardown/virtual-pro-wrestling-2/tools/analyze_nomercy.py"))
print("  wh vpw2/tools/caw_parse.py:", last_commit("western-heart", "main", "teardown/virtual-pro-wrestling-2/tools/caw_parse.py"))

print("== western-heart PRs 1758-1762 ==")
for n in [1758, 1759, 1760, 1761, 1762]:
    try:
        pr = api(f"/repos/mhvnsnt/western-heart/pulls/{n}")
        print(f"  PR #{n}: state={pr['state']} merged={pr.get('merged_at') is not None} title={pr['title'][:90]!r}")
    except Exception as e:
        print(f"  PR #{n}: ERR {e}")

print("== Bannon main: assets/moves/nm/FORMAT.md on main too? ==")
print("  Bannon main nm FORMAT.md:", last_commit("Bannon", "main", "assets/moves/nm/FORMAT.md"))
