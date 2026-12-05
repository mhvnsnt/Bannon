import sys, os, hashlib, json
sys.path.insert(0, '..')
from gh_check import req

ROOT = os.path.expanduser("~/workspace/landing-round2-2026-11-23/lane-handoffs-round3")

def git_blob_sha(path):
    with open(path, 'rb') as f:
        data = f.read()
    return hashlib.sha1(b"blob %d\0" % len(data) + data).hexdigest()

# expected: dest -> sha from current local files
expected = {}
for dirpath, dirs, files in os.walk(ROOT):
    dirs.sort()
    for fn in sorted(files):
        if fn in ("push.tsv", "push-fixup.tsv", "pr-body.md", "push.log", "push-fixup.log",
                  "blob-state.jsonl", "blob-state-fixup.jsonl", "state.tsv", "state-fixup.tsv",
                  "verify_pr574.py", "verify.log", "verify.json"):
            continue
        p = os.path.join(dirpath, fn)
        rel = os.path.relpath(p, ROOT)
        expected["docs/handoffs/round2-round3/" + rel] = git_blob_sha(p)
print(f"expected: {len(expected)} files")

# fetch PR files (paginated)
import urllib.request
from gh_check import TOKEN, API
files = {}
page = 1
while True:
    r = urllib.request.Request(
        f"{API}/repos/mhvnsnt/Bannon/pulls/574/files?per_page=100&page={page}",
        headers={"Authorization": f"Bearer {TOKEN}", "Accept": "application/vnd.github+json",
                 "User-Agent": "landing-round2"})
    with urllib.request.urlopen(r, timeout=60) as resp:
        batch = json.load(resp)
    if not batch:
        break
    for e in batch:
        files[e["filename"]] = (e["sha"], e["status"])
    page += 1
print(f"PR files endpoint: {len(files)} files")

missing, mismatch, extra, nonadded = [], [], [], []
for dest, sha in expected.items():
    if dest not in files:
        missing.append(dest)
    elif files[dest][0] != sha:
        mismatch.append((dest, sha[:10], files[dest][0][:10]))
    elif files[dest][1] != "added":
        nonadded.append((dest, files[dest][1]))
for dest in files:
    if dest not in expected:
        extra.append(dest)
print(f"missing={len(missing)} mismatch={len(mismatch)} extra={len(extra)} non-added={len(nonadded)}")
for x in missing + mismatch + extra + nonadded:
    print("  PROBLEM:", x)

# PR state + branch head
p = req("/repos/mhvnsnt/Bannon/pulls/574")
print(f"PR #574: state={p['state']} merged={p.get('merged')} draft={p['draft']} mergeable={p.get('mergeable')} base={p['base']['ref']} head={p['head']['sha']} commits={p['commits']} changed_files={p.get('changed_files')}")
b = req("/repos/mhvnsnt/Bannon/branches/muse/land-handoffs-round3")
print(f"branch head: {b['commit']['sha']}")
ok = len(missing) == 0 and len(mismatch) == 0 and len(extra) == 0 and len(nonadded) == 0
print(f"VERIFY: {'PASS' if ok else 'FAIL'} {len(expected) - len(missing) - len(mismatch)}/{len(expected)} blob SHAs")
with open("verify.json", "w") as fh:
    json.dump({"expected": len(expected), "pr_files": len(files), "missing": missing,
               "mismatch": mismatch, "extra": extra, "nonadded": nonadded,
               "pr_head": p['head']['sha'], "branch_head": b['commit']['sha'],
               "mergeable": p.get('mergeable'), "state": p['state']}, fh, indent=2)
