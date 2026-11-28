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
        with urllib.request.urlopen(r, timeout=60) as resp:
            return resp.status, json.loads(resp.read() or b"{}")
    except urllib.error.HTTPError as e:
        return e.code, json.loads(e.read() or b"{}")
st, pr = req("GET", "/repos/mhvnsnt/Bannon/pulls/365")
print("PR 365:", st, "| state:", pr.get("state"), "| title:", pr.get("title", "")[:80])
print("  head:", pr.get("head", {}).get("ref"), "@", pr.get("head", {}).get("sha"))
print("  base:", pr.get("base", {}).get("ref"), "@", pr.get("base", {}).get("sha"))
print("  mergeable:", pr.get("mergeable"), "| mergeable_state:", pr.get("mergeable_state"), "| files changed:", pr.get("changed_files"))
st, c = req("GET", "/repos/mhvnsnt/Bannon/git/commits/f29704ce59ced00b7417e5b6d1d3875c7f51d957")
print("commit f29704ce:", st, "| tree:", c.get("tree", {}).get("sha"), "| parents:", [p["sha"][:12] for p in c.get("parents", [])])
print("  message head:", (c.get("message") or "")[:60])
st, ref = req("GET", "/repos/mhvnsnt/Bannon/git/ref/heads/muse/tooling-2k26-landing")
print("branch ref:", st, ref.get("object", {}).get("sha"))
