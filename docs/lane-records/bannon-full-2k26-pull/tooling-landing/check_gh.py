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
            return resp.status, json.loads(resp.read() or b"{}"), dict(resp.headers)
    except urllib.error.HTTPError as e:
        return e.code, json.loads(e.read() or b"{}"), dict(e.headers)
st, rl, h = req("GET", "/rate_limit")
print("rate_limit status:", st)
if st == 200:
    print(" core:", rl["resources"]["core"]["remaining"], "/", rl["resources"]["core"]["limit"], "reset:", rl["resources"]["core"]["reset"])
    print(" search:", rl["resources"]["search"]["remaining"], "/", rl["resources"]["search"]["limit"])
else:
    print(rl)
for repo in ["mhvnsnt/Bannon", "mhvnsnt/WWE-2k-repo"]:
    st, info, _ = req("GET", f"/repos/{repo}")
    print(repo, "->", st, info.get("default_branch"), "size_kb:", info.get("size"))
    st, branches, _ = req("GET", f"/repos/{repo}/branches?per_page=100")
    names = [b["name"] for b in branches] if st == 200 else branches
    print("  branches:", names if st==200 else (st, names))
    st, ref, _ = req("GET", f"/repos/{repo}/git/ref/heads/muse/web-upgrade")
    print("  muse/web-upgrade:", st, ref.get("object", {}).get("sha") if st==200 else ref)
    st, tools, _ = req("GET", f"/repos/{repo}/contents/tools?ref=muse/web-upgrade")
    if st == 200:
        print("  tools/ on web-upgrade:", [(t["name"], t["type"]) for t in tools][:30])
    else:
        print("  tools/ on web-upgrade:", st, str(tools)[:200])
