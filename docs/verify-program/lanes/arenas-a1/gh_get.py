import base64, json, os, sys, urllib.request
env = os.path.expanduser("~/workspace/mpersona-scaffold/.env")
tok = None
for line in open(env):
    if line.startswith("GITHUB_PERSONAL_ACCESS_TOKEN="):
        tok = line.strip().split("=",1)[1].strip("\"'")
def api(path):
    req = urllib.request.Request(f"https://api.github.com{path}", method="GET")
    req.add_header("Authorization", f"Bearer {tok}")
    req.add_header("Accept", "application/vnd.github+json")
    with urllib.request.urlopen(req, timeout=120) as r:
        return json.loads(r.read().decode())
repo, branch, path, out = sys.argv[1], sys.argv[2], sys.argv[3], sys.argv[4]
d = api(f"/repos/mhvnsnt/{repo}/contents/{path}?ref={branch}")
content = base64.b64decode(d["content"]).decode("utf-8", "replace")
os.makedirs(os.path.dirname(out), exist_ok=True)
open(out, "w").write(content)
print(f"{path} ({branch}) -> {out} {len(content)} chars")
