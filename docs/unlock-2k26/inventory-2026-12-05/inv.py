#!/usr/bin/env python3
"""Read-only GitHub inventory walker for Bannon / WWE-2k-repo via ./gh.sh.
Recreated 2026-12-06 after a runtime restart wiped /tmp/inv.py."""
import json, subprocess, sys, time

GH = ["./workspace/bannon-merge-coordinator/gh.sh", "api"]
_cache = {}

def gh_api(path, retries=3):
    """Single gh api call; returns parsed JSON or None on 404."""
    for attempt in range(retries + 1):
        r = subprocess.run(GH + [path], cwd="/home/hatch",
                           capture_output=True, text=True, timeout=120)
        out = r.stdout.strip()
        if r.returncode == 0:
            return json.loads(out) if out else None
        if "404" in (r.stderr + out) or "Not Found" in (r.stderr + out):
            return None
        if ("502" in (r.stderr + out) or "500" in (r.stderr + out) or "Server Error" in (r.stderr + out)) and attempt < retries:
            time.sleep(5 * (attempt + 1))
            continue
        raise RuntimeError(f"gh api {path} failed rc={r.returncode}: {r.stderr[:500]} {out[:500]}")

def tree(repo, sha):
    key = (repo, sha)
    if key not in _cache:
        _cache[key] = gh_api(f"repos/{repo}/git/trees/{sha}")
    return _cache[key]

def root_tree_sha(repo):
    t = gh_api(f"repos/{repo}/git/trees/main")
    return t["sha"]

def resolve(repo, path):
    """Return tree SHA for path ('' = root) or None if missing."""
    sha = root_tree_sha(repo)
    if not path:
        return sha
    for part in path.strip("/").split("/"):
        t = tree(repo, sha)
        nxt = None
        for e in t.get("tree", []):
            if e["path"] == part:
                nxt = e
                break
        if nxt is None or nxt["type"] != "tree":
            return None
        sha = nxt["sha"]
    return sha

def recsum(repo, path):
    """ONE-call recursive tree fetch for a subtree."""
    sha = resolve(repo, path)
    if sha is None:
        return {"path": path, "exists": False}
    t = gh_api(f"repos/{repo}/git/trees/{sha}?recursive=1")
    if t is None:
        return {"path": path, "exists": False, "error": "tree fetch returned nothing"}
    total_files, total_bytes = 0, 0
    breakdown = {}
    for e in t.get("tree", []):
        if e["type"] != "blob":
            continue
        total_files += 1
        total_bytes += e.get("size", 0)
        key = e["path"].split("/")[0]
        breakdown.setdefault(key, [0, 0])
        breakdown[key][0] += 1
        breakdown[key][1] += e.get("size", 0)
    return {"path": path, "exists": True, "files": total_files,
            "bytes": total_bytes, "truncated": t.get("truncated", False),
            "entries": len(t.get("tree", [])),
            "children": {k: {"files": v[0], "bytes": v[1]} for k, v in sorted(breakdown.items())}}

def summarize(repo, path):
    """Per-directory recursive walk (many calls); fault-tolerant."""
    sha = resolve(repo, path)
    if sha is None:
        return {"path": path, "exists": False}
    total_files, total_bytes, trunc = 0, 0, False
    breakdown = {}
    failed = []
    def walk(tsha, prefix):
        nonlocal total_files, total_bytes, trunc
        try:
            t = tree(repo, tsha)
        except Exception as ex:
            failed.append({"tree_sha": tsha, "prefix": prefix, "error": str(ex)[:200]})
            return
        if t.get("truncated"):
            trunc = True
        for e in t.get("tree", []):
            if e["type"] == "blob":
                total_files += 1
                total_bytes += e.get("size", 0)
                breakdown.setdefault(prefix, [0, 0])
                breakdown[prefix][0] += 1
                breakdown[prefix][1] += e.get("size", 0)
            elif e["type"] == "tree":
                walk(e["sha"], prefix)
    t0 = tree(repo, sha)
    if t0.get("truncated"):
        trunc = True
    for e in t0.get("tree", []):
        key = e["path"]
        if e["type"] == "blob":
            total_files += 1
            total_bytes += e.get("size", 0)
            breakdown.setdefault(key, [0, 0])
            breakdown[key][0] += 1
            breakdown[key][1] += e.get("size", 0)
        else:
            walk(e["sha"], key)
    return {"path": path, "exists": True, "files": total_files,
            "bytes": total_bytes, "truncated": trunc, "failed_subtrees": failed,
            "children": {k: {"files": v[0], "bytes": v[1]} for k, v in sorted(breakdown.items())}}

def listdir(repo, path):
    sha = resolve(repo, path)
    if sha is None:
        return {"path": path, "exists": False}
    t = tree(repo, sha)
    return {"path": path, "exists": True, "truncated": t.get("truncated", False),
            "entries": [{"type": e["type"], "name": e["path"],
                         "size": e.get("size")} for e in t.get("tree", [])]}

def fileinfo(repo, path):
    parts = path.strip("/").split("/")
    sha = root_tree_sha(repo)
    for part in parts[:-1]:
        t = tree(repo, sha)
        nxt = [e for e in t.get("tree", []) if e["path"] == part and e["type"] == "tree"]
        if not nxt:
            return None
        sha = nxt[0]["sha"]
    t = tree(repo, sha)
    for e in t.get("tree", []):
        if e["path"] == parts[-1] and e["type"] == "blob":
            return {"path": path, "size": e.get("size"), "sha": e["sha"]}
    return None

def pr(repo, n):
    d = gh_api(f"repos/{repo}/pulls/{n}")
    if d is None:
        return {"repo": repo, "number": n, "exists": False}
    return {"repo": repo, "number": n, "exists": True, "title": d.get("title"),
            "state": d.get("state"), "merged": d.get("merged"),
            "merged_at": d.get("merged_at"), "merge_commit_sha": d.get("merge_commit_sha"),
            "head_ref": (d.get("head") or {}).get("ref"),
            "head_sha": (d.get("head") or {}).get("sha"),
            "base_ref": (d.get("base") or {}).get("ref")}

def branch(repo, name):
    d = gh_api(f"repos/{repo}/branches/{name}")
    if d is None:
        return {"repo": repo, "branch": name, "exists": False}
    return {"repo": repo, "branch": name, "exists": True,
            "sha": d.get("commit", {}).get("sha"),
            "protected": d.get("protected")}

def pulls_head(repo, head):
    d = gh_api(f"repos/{repo}/pulls?head=mhvnsnt:{head}&state=all&per_page=100")
    if d is None:
        return []
    return [{"number": p["number"], "title": p.get("title"), "state": p.get("state"),
             "merged": p.get("merged_at") is not None, "merged_at": p.get("merged_at"),
             "head_ref": (p.get("head") or {}).get("ref")} for p in d]

if __name__ == "__main__":
    cmd, repo, arg = sys.argv[1], sys.argv[2], sys.argv[3] if len(sys.argv) > 3 else ""
    fn = {"summarize": summarize, "recsum": recsum, "listdir": listdir, "fileinfo": fileinfo,
          "pr": pr, "branch": branch, "pulls_head": pulls_head}[cmd]
    print(json.dumps(fn(repo, arg), indent=1))
