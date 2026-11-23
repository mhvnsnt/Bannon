import json, os, re, urllib.request
def load_token():
    with open(os.path.expanduser("~/workspace/mpersona-scaffold/.env")) as f:
        for line in f:
            m = re.match(r"GITHUB_PERSONAL_ACCESS_TOKEN=(.+)", line.strip())
            if m:
                return m.group(1).strip().strip('"').strip("'")
    raise SystemExit("token not found")
def api_get(path, token):
    req = urllib.request.Request("https://api.github.com/repos/mhvnsnt/Bannon" + path,
        headers={"Authorization": f"Bearer {token}", "Accept": "application/vnd.github+json", "User-Agent": "muse-wave3f-lane"})
    with urllib.request.urlopen(req, timeout=120) as resp:
        return json.load(resp)
tok = load_token()
for pr in (216, 221):
    files = api_get(f"/pulls/{pr}/files?per_page=100", tok)
    print(f"=== PR #{pr}: {len(files)} files ===")
    for f in files:
        print("  ", f["filename"], f["status"])
