#!/usr/bin/env python3
"""Verify a landing by commit tree, not the pulls/files endpoint (which 422s
"diff is taking too long to generate" on ~1000-file PRs).
Usage: verify_tree.py <Repo> <commit-sha> <checkpoint-json> [scope-prefix]
  Checks every checkpoint entry (repo-path -> blob sha) exists in the commit's
  tree under scope-prefix with the same sha. Scope defaults to docs/lane-records.
"""
import json, os, subprocess, sys

HOME = os.path.expanduser("~")
COORD = os.path.join(HOME, "workspace/bannon-merge-coordinator")
REPO, COMMIT, CKPT = sys.argv[1], sys.argv[2], sys.argv[3]
SCOPE = sys.argv[4] if len(sys.argv) > 4 else "docs/lane-records"

def gh(*args, tries=6):
    import time
    for i in range(tries):
        p = subprocess.run([os.path.join(COORD, "gh.sh"), "api"] + list(args),
                           capture_output=True, text=True, cwd=COORD, timeout=300)
        if p.returncode == 0 and p.stdout.strip():
            return json.loads(p.stdout)
        out = p.stdout + p.stderr
        if any(s in out for s in ("502", "503", "504", "Bad credentials", "Server Error")):
            time.sleep(30)
            continue
        time.sleep(3 * (i + 1))
    raise SystemExit(f"gh failed {args}: {p.stdout} {p.stderr}")

commit = gh(f"repos/mhvnsnt/{REPO}/git/commits/{COMMIT}")
root_tree = commit["tree"]["sha"]
print(f"commit {COMMIT[:8]} tree {root_tree[:8]}", flush=True)

# walk down to the scope subtree
scope_parts = SCOPE.split("/")
cur = root_tree
for part in scope_parts:
    t = gh(f"repos/mhvnsnt/{REPO}/git/trees/{cur}")
    match = [e for e in t["tree"] if e["path"] == part and e["type"] == "tree"]
    if not match:
        raise SystemExit(f"scope part {part} not found under tree {cur[:8]}")
    cur = match[0]["sha"]
print(f"scope {SCOPE} tree {cur[:8]}", flush=True)
data = gh(f"repos/mhvnsnt/{REPO}/git/trees/{cur}?recursive=1")
if data.get("truncated"):
    raise SystemExit("recursive tree truncated; narrow the scope")
on_origin = {}
for e in data["tree"]:
    if e["type"] == "blob":
        on_origin[f"{SCOPE}/{e['path']}"] = e["sha"]
print(f"blobs under scope on origin: {len(on_origin)}", flush=True)

ckpt = json.load(open(CKPT))
bad = []
for rp, sha in ckpt.items():
    if rp not in on_origin:
        bad.append((rp, "MISSING-ON-ORIGIN", ""))
    elif on_origin[rp] != sha:
        bad.append((rp, f"SHA-MISMATCH exp={sha} got={on_origin[rp]}", ""))
if bad:
    print(f"PROBLEMS: {len(bad)}")
    for b in bad[:20]:
        print("   ", b)
    sys.exit(1)
print(f"OK: all {len(ckpt)} checkpoint blobs present in commit {COMMIT[:8]} with matching SHAs")
