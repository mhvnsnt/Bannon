import json, os, urllib.request, sys

def token():
    env = os.path.expanduser("~/workspace/mpersona-scaffold/.env")
    with open(env) as f:
        for line in f:
            if line.startswith("GITHUB_PERSONAL_ACCESS_TOKEN="):
                return line.strip().split("=",1)[1].strip("\"'")
    raise SystemExit("no token")

TOK = token()
def api(path):
    req = urllib.request.Request(f"https://api.github.com{path}", method="GET")
    req.add_header("Authorization", f"Bearer {TOK}")
    req.add_header("Accept", "application/vnd.github+json")
    req.add_header("User-Agent", "muse-m2-lane")
    with urllib.request.urlopen(req, timeout=120) as r:
        return json.loads(r.read().decode())

def raw(repo, branch, path):
    # use contents API with raw accept
    req = urllib.request.Request(f"https://api.github.com/repos/mhvnsnt/{repo}/contents/{path}?ref={branch}", method="GET")
    req.add_header("Authorization", f"Bearer {TOK}")
    req.add_header("Accept", "application/vnd.github.raw")
    req.add_header("User-Agent", "muse-m2-lane")
    with urllib.request.urlopen(req, timeout=300) as r:
        return r.read()

if __name__ == "__main__":
    repo, branch, path, out = sys.argv[1:5]
    data = raw(repo, branch, path)
    with open(out, "wb") as f:
        f.write(data)
    print(out, len(data), "bytes")
