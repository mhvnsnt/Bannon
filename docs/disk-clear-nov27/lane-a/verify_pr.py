#!/usr/bin/env python3
"""Verify a landing PR: mergeable, head/base SHAs, and every file's blob SHA
against the batch checkpoint. Usage: verify_pr.py <Repo> <PR#> <checkpoint-json>"""
import json, os, subprocess, sys

HOME = os.path.expanduser("~")
COORD = os.path.join(HOME, "workspace/bannon-merge-coordinator")
REPO, PR, CKPT = sys.argv[1], sys.argv[2], sys.argv[3]

def gh(*args):
    p = subprocess.run([os.path.join(COORD, "gh.sh"), "api"] + list(args),
                       capture_output=True, text=True, cwd=COORD, timeout=120)
    if p.returncode != 0:
        raise SystemExit(f"gh failed {args}: {p.stdout} {p.stderr}")
    return json.loads(p.stdout)

pr = gh(f"repos/mhvnsnt/{REPO}/pulls/{PR}")
print(f"PR #{PR}: {pr['title']}")
print(f"  state={pr['state']} merged={pr['merged']} mergeable={pr.get('mergeable')} "
      f"mergeable_state={pr.get('mergeable_state')}")
print(f"  head={pr['head']['sha']} branch={pr['head']['ref']}")
print(f"  base={pr['base']['sha']} branch={pr['base']['ref']}")
ckpt = json.load(open(CKPT))
files = []
page = 1
while True:
    batch = gh(f"repos/mhvnsnt/{REPO}/pulls/{PR}/files?per_page=100&page={page}")
    if not batch:
        break
    files.extend(batch)
    page += 1
print(f"  PR files: {len(files)} (checkpoint blobs: {len(ckpt)})")
bad = []
for f in files:
    exp = ckpt.get(f["filename"])
    if exp is None:
        bad.append((f["filename"], "NOT-IN-CHECKPOINT", f["sha"]))
    elif exp != f["sha"]:
        bad.append((f["filename"], f"SHA-MISMATCH exp={exp} got={f['sha']}", ""))
    if f["status"] != "added":
        bad.append((f["filename"], f"STATUS={f['status']}", ""))
missing = set(ckpt) - {f["filename"] for f in files}
for m in sorted(missing):
    bad.append((m, "IN-CHECKPOINT-NOT-IN-PR", ""))
if bad:
    print(f"  PROBLEMS: {len(bad)}")
    for b in bad[:20]:
        print("   ", b)
    sys.exit(1)
print("  OK: every PR file matches checkpoint blob SHA, all status=added")
