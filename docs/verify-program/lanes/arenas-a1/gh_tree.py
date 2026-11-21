import json, os, sys, urllib.request
env = os.path.expanduser("~/workspace/mpersona-scaffold/.env")
tok = None
for line in open(env):
    if line.startswith("GITHUB_PERSONAL_ACCESS_TOKEN="):
        tok = line.strip().split("=",1)[1].strip("\"'")
def api(path):
    req = urllib.request.Request(f"https://api.github.com{path}", method="GET")
    req.add_header("Authorization", f"Bearer {tok}")
    req.add_header("Accept", "application/vnd.github+json")
    req.add_header("User-Agent", "muse-a1-lane")
    with urllib.request.urlopen(req, timeout=120) as r:
        return json.loads(r.read().decode())
repo, branch = sys.argv[1], sys.argv[2]
t = api(f"/repos/mhvnsnt/{repo}/git/trees/{branch}?recursive=1")
paths = [e["path"] for e in t.get("tree", [])]
print(f"total paths: {len(paths)} truncated={t.get('truncated')}")
for p in paths:
    if "arena" in p.lower():
        print(p)
