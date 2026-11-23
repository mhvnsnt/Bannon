import json, sys, base64, os, urllib.request, urllib.error
from concurrent.futures import ThreadPoolExecutor, as_completed

TOK = os.environ["GH_TOKEN"]
OUT = os.environ.get("OUT", "survey-out.json")
ROOT_ONLY = set(os.environ.get("ROOT_ONLY", "").split(",")) - {""}

def get(path):
    req = urllib.request.Request("https://api.github.com/" + path, headers={
        "Authorization": f"token {TOK}", "Accept": "application/vnd.github+json",
        "User-Agent": "bannon-inventory"})
    try:
        with urllib.request.urlopen(req, timeout=60) as r:
            return json.loads(r.read().decode())
    except urllib.error.HTTPError as e:
        try: body = e.read().decode()[:200]
        except Exception: body = ""
        return {"_error": f"HTTP {e.code} {body}"}
    except Exception as e:
        return {"_error": str(e)[:200]}

def survey_repo(repo):
    info = {}
    meta = get(f"repos/mhvnsnt/{repo}")
    if isinstance(meta, dict) and "size" in meta:
        info["meta"] = {k: meta.get(k) for k in
            ("size", "language", "archived", "private", "pushed_at", "created_at",
             "default_branch", "description", "topics", "open_issues_count")}
    else:
        info["meta"] = {"_error": str(meta)[:200]}
    rd = get(f"repos/mhvnsnt/{repo}/readme")
    if isinstance(rd, dict) and "content" in rd:
        try:
            info["readme"] = base64.b64decode(rd["content"]).decode("utf-8", "replace")[:4000]
        except Exception as e:
            info["readme"] = f"(decode fail {e})"
    else:
        info["readme"] = "(no README: %s)" % str(rd)[:150]
    root = get(f"repos/mhvnsnt/{repo}/contents")
    if isinstance(root, list):
        info["root"] = [{"name": e["name"], "type": e["type"], "size": e.get("size", 0)} for e in root]
        info["subdirs"] = {}
        if repo not in ROOT_ONLY:
            for d in [e["name"] for e in root if e["type"] == "dir"][:12]:
                sub = get(f"repos/mhvnsnt/{repo}/contents/{d}")
                if isinstance(sub, list):
                    info["subdirs"][d] = [{"name": e["name"], "type": e["type"], "size": e.get("size", 0)} for e in sub][:40]
                else:
                    info["subdirs"][d] = {"_error": str(sub)[:120]}
    else:
        info["root"] = {"_error": str(root)[:300]}
    return repo, info

repos = sys.argv[1:]
out = {}
if os.path.exists(OUT):
    try:
        out = json.load(open(OUT))
    except Exception:
        out = {}
todo = [r for r in repos if r not in out]
print(f"resuming: {len(out)} done, {len(todo)} to go -> {OUT}", flush=True)
with ThreadPoolExecutor(max_workers=8) as ex:
    futs = {ex.submit(survey_repo, r): r for r in todo}
    for f in as_completed(futs):
        r, info = f.result()
        out[r] = info
        json.dump(out, open(OUT, "w"), indent=1)  # incremental save
        root = info.get("root")
        n = len(root) if isinstance(root, list) else 0
        print(f"{r}: root={n} readme={len(info.get('readme',''))}", flush=True)
print("DONE", len(out), "->", OUT)
