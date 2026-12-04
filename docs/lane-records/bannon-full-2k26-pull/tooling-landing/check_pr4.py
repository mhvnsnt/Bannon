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
st, pr = req("GET", "/repos/mhvnsnt/WWE-2k-repo/pulls/4")
print("PR 4:", st, "| state:", pr.get("state"), "| head:", pr.get("head", {}).get("ref"), "@", (pr.get("head", {}).get("sha") or "")[:12])
print("  base:", pr.get("base", {}).get("ref"), "@", (pr.get("base", {}).get("sha") or "")[:12])
print("  mergeable:", pr.get("mergeable"), "| mergeable_state:", pr.get("mergeable_state"), "| files changed:", pr.get("changed_files"))
st, rl = req("GET", "/rate_limit")
print("core remaining:", rl["resources"]["core"]["remaining"], "/", rl["resources"]["core"]["limit"])
