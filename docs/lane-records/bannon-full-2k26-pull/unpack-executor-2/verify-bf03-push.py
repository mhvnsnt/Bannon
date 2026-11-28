#!/usr/bin/env python3
"""verify-bf03-push.py — verify EVERY pushed blob on origin (lane k5).

Runs ON the VM (needs the local files to hash). For each row of the TSV
manifest (src TAB dest TAB size): compute the git blob SHA of the local
file, fetch the branch's assets/reference/wwe2k26/ subtree recursively
from the GitHub API, and compare SHAs. Reports OK / MISSING / MISMATCH
counts + the first mismatches. Exit 0 only if every manifest file is
present with the exact blob SHA.

Token: same loader as api_push_vm.py (GITHUB_TOKEN env ->
~/.git-credentials PAT -> local .env fallback). Never printed.

Usage:
  python3 verify-bf03-push.py --repo mhvnsnt/Bannon --branch muse/k5-bf03-remainder \
      --manifest /data/2k/extracted/bf03-manifest.tsv
"""
import argparse, hashlib, json, os, re, sys, time, urllib.request, urllib.error

API = "https://api.github.com"

def load_token():
    t = os.environ.get("GITHUB_TOKEN")
    if t:
        return t
    cred = os.path.expanduser("~/.git-credentials")
    if os.path.exists(cred):
        for line in open(cred):
            m = re.search(r'https?://[^:]+:([^@]+)@github\.com', line.strip())
            if m:
                return m.group(1)
    env_path = os.path.expanduser("~/workspace/mpersona-scaffold/.env")
    if os.path.exists(env_path):
        for line in open(env_path):
            line = line.strip()
            if line.startswith("GITHUB_PERSONAL_ACCESS_TOKEN="):
                val = line.split("=", 1)[1].strip().strip('"').strip("'")
                if val:
                    return val
    raise SystemExit("no GitHub token")

TOKEN = load_token()

def api(method, path, payload=None):
    for attempt in range(5):
        req = urllib.request.Request(
            API + path,
            data=json.dumps(payload).encode() if payload is not None else None,
            headers={"Authorization": "Bearer " + TOKEN,
                     "Accept": "application/vnd.github+json",
                     "X-GitHub-Api-Version": "2022-11-28"},
            method=method)
        try:
            with urllib.request.urlopen(req, timeout=120) as r:
                return json.loads(r.read().decode()) if r.status != 204 else {}
        except urllib.error.HTTPError as e:
            body = e.read().decode()[:300]
            if e.code == 403 and "rate limit" in body.lower():
                reset = e.headers.get("X-RateLimit-Reset")
                rem = e.headers.get("X-RateLimit-Remaining")
                if rem == "0" and reset:
                    wait = int(reset) - int(time.time()) + 10
                    print(f"  rate limit (remaining=0) — sleeping {wait}s", flush=True)
                    time.sleep(max(wait, 10))
                else:
                    print(f"  403 rate limit (remaining={rem}) — sleeping 60s", flush=True)
                    time.sleep(60)
                continue
            if e.code in (502, 503) and attempt < 4:
                time.sleep(5 * (attempt + 1))
                continue
            raise RuntimeError(f"{method} {path} -> HTTP {e.code}: {body}")

def git_blob_sha(path):
    h = hashlib.sha1()
    size = os.path.getsize(path)
    h.update(b"blob %d\x00" % size)
    with open(path, "rb") as fh:
        while True:
            chunk = fh.read(1 << 20)
            if not chunk:
                break
            h.update(chunk)
    return h.hexdigest()

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--repo", required=True)
    ap.add_argument("--branch", required=True)
    ap.add_argument("--manifest", required=True)
    args = ap.parse_args()

    rows = []
    with open(args.manifest) as f:
        for line in f:
            line = line.rstrip("\n")
            if not line or line.startswith("#"):
                continue
            parts = line.split("\t")
            rows.append((parts[0], parts[1]))
    print(f"manifest: {len(rows)} files; verifying on {args.repo}@{args.branch}", flush=True)

    # Branch head -> root tree -> walk down to assets/reference/wwe2k26,
    # then fetch that subtree recursively (our files + bf01's, ~5.7k entries).
    br = api("GET", f"/repos/{args.repo}/branches/{args.branch}")
    head = br["commit"]["sha"]
    print(f"branch head: {head}", flush=True)
    commit = api("GET", f"/repos/{args.repo}/git/commits/{head}")
    tree_sha = commit["tree"]["sha"]
    for part in ["assets", "reference", "wwe2k26"]:
        t = api("GET", f"/repos/{args.repo}/git/trees/{tree_sha}")
        ent = next((e for e in t["tree"] if e["path"] == part), None)
        if not ent:
            raise SystemExit(f"missing tree part {part} under {tree_sha}")
        tree_sha = ent["sha"]
    sub = api("GET", f"/repos/{args.repo}/git/trees/{tree_sha}?recursive=1")
    if sub.get("truncated"):
        raise SystemExit("subtree listing truncated — cannot verify fully")
    on_origin = {}
    for e in sub["tree"]:
        if e["type"] == "blob":
            on_origin["assets/reference/wwe2k26/" + e["path"]] = e["sha"]
    print(f"origin subtree blobs: {len(on_origin)}", flush=True)

    ok = missing = mismatch = 0
    bad = []
    for i, (local, dest) in enumerate(rows):
        want = git_blob_sha(local)
        got = on_origin.get(dest)
        if got is None:
            missing += 1
            bad.append((dest, "MISSING"))
        elif got != want:
            mismatch += 1
            bad.append((dest, f"MISMATCH want {want[:12]} got {got[:12]}"))
        else:
            ok += 1
        if (i + 1) % 1000 == 0:
            print(f"  hashed {i+1}/{len(rows)} (ok {ok}, missing {missing}, mismatch {mismatch})", flush=True)
    print(f"RESULT: ok {ok} | missing {missing} | mismatch {mismatch} | total {len(rows)}", flush=True)
    for dest, why in bad[:20]:
        print(f"  BAD: {dest}: {why}", flush=True)
    sys.exit(0 if (missing == 0 and mismatch == 0) else 1)

if __name__ == "__main__":
    main()
