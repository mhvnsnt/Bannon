#!/usr/bin/env python3
import base64, hashlib, json, os, re, urllib.request
WORK = os.path.expanduser("~/workspace/joemashups-convert-wave3d")
API = "https://api.github.com/repos/mhvnsnt/Bannon"
BRANCH = "muse/wave3c-huntc"
def load_token():
    with open(os.path.expanduser("~/workspace/mpersona-scaffold/.env")) as f:
        for line in f:
            m = re.match(r"GITHUB_PERSONAL_ACCESS_TOKEN=(.+)", line.strip())
            if m: return m.group(1).strip().strip('"').strip("'")
    raise SystemExit("token not found")
def api_get(path, token):
    req = urllib.request.Request(API + path, headers={"Authorization": f"Bearer {token}", "Accept": "application/vnd.github+json"})
    try:
        with urllib.request.urlopen(req, timeout=60) as r: return json.load(r)
    except urllib.error.HTTPError as e:
        return {"_error": e.code}
tok = load_token()
# find jboy gate + texture + generator paths via tree
tree = api_get(f"/git/trees/{BRANCH}?recursive=1", tok)
for want in ("verify_gate_jboy", "texture_glbs", "gen_model_wiring"):
    hits = [t["path"] for t in tree.get("tree", []) if want in t["path"]]
    print(want, "->", hits)
for local, repo_path in [("verify_gate_jboy.py", None), ("texture_glbs.py", "tools/mcd2glb/texture_glbs.py"), ("gen_model_wiring.py", "tools/models/gen_model_wiring.py")]:
    if repo_path is None:
        hits = [t["path"] for t in tree.get("tree", []) if "verify_gate_jboy" in t["path"]]
        repo_path = hits[0] if hits else None
    if not repo_path:
        print("SKIP", local, "not on branch"); continue
    data = api_get(f"/contents/{repo_path}?ref={BRANCH}", tok)
    if "_error" in data:
        print("ERR", local, data); continue
    blob = base64.b64decode(data["content"])
    local_bytes = open(os.path.join(WORK, local), "rb").read()
    print(f"{'MATCH' if blob == local_bytes else 'DIFF '} {local}: branch {hashlib.sha256(blob).hexdigest()[:16]} local {hashlib.sha256(local_bytes).hexdigest()[:16]} ({repo_path})")
