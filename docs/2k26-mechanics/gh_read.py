#!/usr/bin/env python3
"""Lane D (mechanics spec) — read-only GitHub API fetcher.
Pattern from ~/workspace/landing-round2-2026-11-23/gh_check.py.
NEVER prints the token — only file contents / SHAs / counts.
Usage:
  gh_read.py heads
  gh_read.py file <repo> <branch> <path> [out-file]
  gh_read.py pr <repo> <number>
  gh_read.py branch <repo> <branch>
  gh_read.py tree <repo> <branch> <path-prefix>
"""
import os, sys, json, base64, urllib.request, urllib.error

def load_token():
    env_path = os.path.expanduser("~/workspace/mpersona-scaffold/.env")
    with open(env_path) as f:
        for line in f:
            line = line.strip()
            if line.startswith("GITHUB_PERSONAL_ACCESS_TOKEN="):
                return line.split("=", 1)[1].strip().strip('"').strip("'")
    raise SystemExit("GITHUB_PERSONAL_ACCESS_TOKEN not found in .env")

TOKEN = load_token()
API = "https://api.github.com"

def req(path):
    r = urllib.request.Request(API + path, headers={
        "Authorization": f"Bearer {TOKEN}",
        "Accept": "application/vnd.github+json",
        "User-Agent": "lane-mechanics-spec",
    })
    try:
        with urllib.request.urlopen(r, timeout=60) as resp:
            return json.load(resp)
    except urllib.error.HTTPError as e:
        body = e.read().decode("utf-8", "replace")[:300]
        raise SystemExit(f"HTTP {e.code} {path}: {body}")

def cmd_heads():
    for repo in ("mhvnsnt/Bannon", "mhvnsnt/western-heart"):
        for branch in ("main", "muse/web-upgrade", "muse/wrestling-arcade"):
            try:
                d = req(f"/repos/{repo}/branches/{branch}")
                print(f"{repo}@{branch} {d['commit']['sha'][:12]} date={d['commit']['commit']['committer']['date']}")
            except SystemExit as e:
                print(f"{repo}@{branch} ERROR {e}")

def cmd_raw(repo, branch, path, out):
    r = urllib.request.Request(
        f"{API}/repos/{repo}/contents/{path}?ref={branch}",
        headers={"Authorization": f"Bearer {TOKEN}",
                 "Accept": "application/vnd.github.raw",
                 "User-Agent": "lane-mechanics-spec"})
    try:
        with urllib.request.urlopen(r, timeout=120) as resp:
            data = resp.read()
    except urllib.error.HTTPError as e:
        body = e.read().decode("utf-8", "replace")[:300]
        raise SystemExit(f"HTTP {e.code} raw {path}: {body}")
    with open(out, "wb") as f:
        f.write(data)
    print(f"RAW {repo}@{branch}:{path} -> {out} ({len(data)} bytes)")

def cmd_file(repo, branch, path, out=None):
    d = req(f"/repos/{repo}/contents/{path}?ref={branch}")
    if isinstance(d, list):
        print(f"DIRECTORY {path}: {len(d)} entries")
        for e in d:
            print(f"  {e['type']:4} {e['size']:>10} {e['name']}")
        return
    print(f"FILE {repo}@{branch}:{path} sha={d['sha'][:12]} size={d['size']}")
    content = base64.b64decode(d["content"]).decode("utf-8", "replace")
    if out:
        with open(out, "w") as f:
            f.write(content)
        print(f"  -> wrote {out} ({len(content)} chars)")
    else:
        print(content)

def cmd_pr(repo, number):
    d = req(f"/repos/{repo}/pulls/{number}")
    print(json.dumps({
        "number": d["number"], "title": d["title"], "state": d["state"],
        "merged": d.get("merged"), "merged_at": d.get("merged_at"),
        "base": d["base"]["ref"], "head": d["head"]["ref"],
        "head_sha": d["head"]["sha"][:12], "merge_commit_sha": (d.get("merge_commit_sha") or "")[:12],
        "changed_files": d.get("changed_files"), "additions": d.get("additions"),
        "deletions": d.get("deletions"),
    }, indent=2))
    files = req(f"/repos/{repo}/pulls/{number}/files?per_page=100")
    print(f"files (page 1, {len(files)}):")
    for f in files:
        print(f"  {f['status']:8} {f['filename']}")

def cmd_branch(repo, branch):
    d = req(f"/repos/{repo}/branches/{branch}")
    print(f"{repo}@{branch} sha={d['commit']['sha'][:12]} date={d['commit']['commit']['committer']['date']}")
    print(f"  msg: {d['commit']['commit']['message'].splitlines()[0][:120]}")

def cmd_tree(repo, branch, prefix):
    d = req(f"/repos/{repo}/git/trees/{branch}?recursive=1")
    print(f"tree {repo}@{branch} truncated={d.get('truncated')}")
    hits = [t for t in d.get("tree", []) if t["path"].startswith(prefix)]
    print(f"  {len(hits)} entries under {prefix}")
    for t in hits:
        print(f"  {t['type']:4} {t.get('size', 0):>10} {t['path']}")

if __name__ == "__main__":
    cmd = sys.argv[1]
    if cmd == "heads":
        cmd_heads()
    elif cmd == "file":
        cmd_file(sys.argv[2], sys.argv[3], sys.argv[4], sys.argv[5] if len(sys.argv) > 5 else None)
    elif cmd == "raw":
        cmd_raw(sys.argv[2], sys.argv[3], sys.argv[4], sys.argv[5])
    elif cmd == "pr":
        cmd_pr(sys.argv[2], sys.argv[3])
    elif cmd == "branch":
        cmd_branch(sys.argv[2], sys.argv[3])
    elif cmd == "tree":
        cmd_tree(sys.argv[2], sys.argv[3], sys.argv[4])
