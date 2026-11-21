#!/usr/bin/env python3
"""Download files from mhvnsnt/game-reverse-engineering (or Bannon) via the
GitHub MCP CLI, writing bytes straight to disk. Content never passes through
the agent's context except for listings.

Usage:
  dl.py list <repo> <path> [--recursive] [--out FILE]
  dl.py get <repo> <path> <dest> [--ref REF]
  dl.py get-list <repo> <paths-file> <dest-root> [--ref REF]
"""
import base64, json, os, subprocess, sys
from concurrent.futures import ThreadPoolExecutor

GH = "/opt/hatch/bin/github"

def gh_call(name, args):
    p = subprocess.run([GH, "call-read-tool", "--name", name,
                        "--arguments-json", json.dumps(args)],
                       capture_output=True, text=True, timeout=300)
    if p.returncode != 0:
        raise RuntimeError(f"github CLI failed rc={p.returncode}: {p.stderr[:500]}")
    d = json.loads(p.stdout)
    if not d.get("ok"):
        raise RuntimeError(f"github call not ok: {p.stdout[:500]}")
    return d["result"]

def list_dir(repo, path, ref=None):
    args = {"owner": "mhvnsnt", "repo": repo, "path": path}
    if ref:
        args["ref"] = ref
    r = gh_call("get_file_contents", args)
    txt = r["content"][0]["text"]
    try:
        return json.loads(txt)
    except Exception:
        raise RuntimeError(f"not a dir listing: {txt[:300]}")

def download(repo, path, dest, ref=None):
    args = {"owner": "mhvnsnt", "repo": repo, "path": path}
    if ref:
        args["ref"] = ref
    r = gh_call("get_file_contents", args)
    for c in r["content"]:
        if c.get("type") == "resource":
            res = c["resource"]
            os.makedirs(os.path.dirname(dest) or ".", exist_ok=True)
            if "text" in res:
                with open(dest, "w", encoding="utf-8") as f:
                    f.write(res["text"])
            elif "blob" in res:
                with open(dest, "wb") as f:
                    f.write(base64.b64decode(res["blob"]))
            else:
                raise RuntimeError(f"resource has neither text nor blob: {res.keys()}")
            return os.path.getsize(dest)
    raise RuntimeError(f"no resource in response for {path}: {str(r)[:300]}")

def cmd_list(repo, path, recursive, out):
    items = []
    def walk(p):
        for it in list_dir(repo, p):
            items.append(it)
            if recursive and it["type"] == "dir":
                walk(it["path"])
    walk(path)
    lines = [f"{i['type']:4} {i.get('size',0):>9} {i['path']}" for i in items]
    text = "\n".join(lines) + "\n"
    if out:
        with open(out, "w") as f:
            f.write(text)
    print(text, end="")
    print(f"# {len(items)} entries", file=sys.stderr)

def cmd_get_list(repo, paths_file, dest_root, ref=None, workers=5):
    with open(paths_file) as f:
        paths = [l.strip() for l in f if l.strip() and not l.startswith("#")]
    def one(path):
        dest = os.path.join(dest_root, path)
        try:
            n = download(repo, path, dest, ref)
            return f"OK   {n:>9} {path}"
        except Exception as e:
            return f"FAIL {path}: {e}"
    with ThreadPoolExecutor(max_workers=workers) as ex:
        for line in ex.map(one, paths):
            print(line, flush=True)

if __name__ == "__main__":
    cmd = sys.argv[1]
    if cmd == "list":
        repo, path = sys.argv[2], sys.argv[3]
        rec = "--recursive" in sys.argv
        out = None
        if "--out" in sys.argv:
            out = sys.argv[sys.argv.index("--out") + 1]
        cmd_list(repo, path, rec, out)
    elif cmd == "get":
        repo, path, dest = sys.argv[2], sys.argv[3], sys.argv[4]
        ref = sys.argv[sys.argv.index("--ref") + 1] if "--ref" in sys.argv else None
        print(download(repo, path, dest, ref), "bytes ->", dest)
    elif cmd == "get-list":
        repo, pf, root = sys.argv[2], sys.argv[3], sys.argv[4]
        ref = sys.argv[sys.argv.index("--ref") + 1] if "--ref" in sys.argv else None
        cmd_get_list(repo, pf, root, ref)
    else:
        sys.exit("unknown cmd")
