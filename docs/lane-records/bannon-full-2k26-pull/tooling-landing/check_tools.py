import json, urllib.request, urllib.error
def load_token():
    for line in open("/home/hatch/workspace/mpersona-scaffold/.env"):
        line = line.strip()
        if line.startswith("GITHUB_PERSONAL_ACCESS_TOKEN="):
            return line.split("=", 1)[1].strip().strip('"').strip("'")
    raise SystemExit("PAT not found")
T = load_token()
def req(method, path, body=None):
    r = urllib.request.Request("https://api.github.com"+path,
        data=json.dumps(body).encode() if body is not None else None, method=method,
        headers={"Authorization": f"Bearer {T}", "Accept": "application/vnd.github+json",
                 "X-GitHub-Api-Version": "2022-11-28", "User-Agent": "tooling-landing"})
    try:
        with urllib.request.urlopen(r) as resp:
            return resp.status, json.loads(resp.read() or b"{}")
    except urllib.error.HTTPError as e:
        return e.code, json.loads(e.read() or b"{}")
st, tools = req("GET", "/repos/mhvnsnt/Bannon/contents/tools?ref=muse/web-upgrade&per_page=100")
names = sorted([t["name"] for t in tools]) if st==200 else tools
print("Bannon tools/ count:", len(names) if isinstance(names, list) else names)
print(names)
for probe in ["auroraforge-nt100-2.2.25","portit","animit","backporter","vcmodel","stringdb-cryptor","cakeview","HANDOFF-2K26-TOOLING.md"]:
    print("  collision?", probe, probe in names if isinstance(names, list) else "?")
st, ref = req("GET", "/repos/mhvnsnt/WWE-2k-repo/git/ref/heads/main")
print("WWE-2k-repo main:", st, ref.get("object",{}).get("sha") if st==200 else ref)
st, tools2 = req("GET", "/repos/mhvnsnt/WWE-2k-repo/contents/tools?ref=main&per_page=100")
print("WWE-2k-repo tools/:", st, sorted([t["name"] for t in tools2]) if st==200 else str(tools2)[:300])
st, root = req("GET", "/repos/mhvnsnt/WWE-2k-repo/contents/?ref=main&per_page=100")
print("WWE-2k-repo root:", st, sorted([t["name"] for t in root]) if st==200 else str(root)[:300])
