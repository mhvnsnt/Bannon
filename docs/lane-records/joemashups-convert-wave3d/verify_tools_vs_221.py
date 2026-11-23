#!/usr/bin/env python3
"""Verify local pipeline files match PR #221 branch blobs (muse/wave3c-huntc)."""
import hashlib, json, os, re, urllib.request
WORK = os.path.expanduser("~/workspace/joemashups-convert-wave3d")
API = "https://api.github.com/repos/mhvnsnt/Bannon"
BRANCH = "muse/wave3c-huntc"
FILES = {
    "mcd.py": "tools/mcd2glb/mcd.py",
    "mcd2glb.py": "tools/mcd2glb/mcd2glb.py",
    "dds_load.py": "tools/mcd2glb/dds_load.py",
    "verify_gate.py": "tools/mcd2glb/verify_gate.py",
    "verify_gate_jboy.py": "tools/mcd2glb/verify_gate_jboy.py",
    "texture_glbs.py": "tools/mcd2glb/texture_glbs.py",
    "gen_model_wiring.py": "tools/models/gen_model_wiring.py",
}
def load_token():
    with open(os.path.expanduser("~/workspace/mpersona-scaffold/.env")) as f:
        for line in f:
            m = re.match(r"GITHUB_PERSONAL_ACCESS_TOKEN=(.+)", line.strip())
            if m: return m.group(1).strip().strip('"').strip("'")
    raise SystemExit("token not found")
def api_get(path, token):
    req = urllib.request.Request(API + path, headers={"Authorization": f"Bearer {token}", "Accept": "application/vnd.github+json"})
    with urllib.request.urlopen(req, timeout=60) as r: return json.load(r)
tok = load_token()
for local, repo_path in FILES.items():
    data = api_get(f"/contents/{repo_path}?ref={BRANCH}", tok)
    import base64
    blob = base64.b64decode(data["content"])
    local_bytes = open(os.path.join(WORK, local), "rb").read()
    h_blob = hashlib.sha256(blob).hexdigest()[:16]
    h_local = hashlib.sha256(local_bytes).hexdigest()[:16]
    print(f"{'MATCH' if blob == local_bytes else 'DIFF '} {local}: branch {h_blob} local {h_local} (branch sha {data['sha'][:12]})")
