#!/usr/bin/env python3
"""Pass 3 merge driver. Usage: merge_driver.py <PR#> [<PR#> ...]
For each PR (in argv order): ancestor-check, then merge by head SHA.
On conflict: record conflicted files, abort, mark NEEDS-RESOLUTION, continue.
Appends JSON lines to merge_log.jsonl in the workdir. Never pushes (caller does).
"""
import json, os, subprocess, sys

WORKDIR = "/home/hatch/workspace/bannon-claude-pickup"
WT = WORKDIR + "/worktree"
ENV = dict(os.environ, GIT_ASKPASS=WORKDIR + "/askpass.sh",
           GIT_TERMINAL_PROMPT="0", GIT_EDITOR="true")

def run(args, timeout=300):
    try:
        r = subprocess.run(args, cwd=WT, env=ENV, capture_output=True,
                           text=True, timeout=timeout)
        return r.returncode, r.stdout + r.stderr
    except subprocess.TimeoutExpired as e:
        return -99, f"TIMEOUT after {timeout}s: " + (e.stdout or "") + (e.stderr or "")

def head():
    rc, out = run(["git", "rev-parse", "HEAD"])
    return out.strip()

enum = {o["number"]: o for o in json.load(open(WORKDIR + "/prs_enum.json"))}
log = open(WORKDIR + "/merge_log.jsonl", "a")

for n in [int(a) for a in sys.argv[1:]]:
    o = enum[n]
    sha = o["head_sha"]
    rec = {"pr": n, "branch": o["head_ref"], "head_sha": sha,
           "pre_head": head(), "status": None}
    # ensure objects present
    rc, out = run(["git", "fetch", "origin", o["head_ref"]], timeout=300)
    if rc != 0:
        # maybe already have the object; check
        rc2, _ = run(["git", "cat-file", "-e", sha])
        if rc2 != 0:
            rec["status"] = "FETCH-FAILED"
            rec["detail"] = out[-2000:]
            print(f"PR #{n}: FETCH-FAILED", flush=True)
            log.write(json.dumps(rec) + "\n"); log.flush()
            continue
    rc, _ = run(["git", "merge-base", "--is-ancestor", sha, "HEAD"])
    if rc == 0:
        rec["status"] = "SKIPPED-ANCESTOR"
        print(f"PR #{n}: SKIPPED-ANCESTOR ({o['head_ref']} @{sha[:8]} already in HEAD)", flush=True)
        log.write(json.dumps(rec) + "\n"); log.flush()
        continue
    title = o["title"].replace("\n", " ")[:100]
    msg = f"Merge PR #{n} ({o['head_ref']}) into claude-pickup-integration\n\n{o['title']}"
    rc, out = run(["git", "merge", "--no-ff", "-m", msg, sha], timeout=600)
    if rc == 0:
        rec["status"] = "MERGED"
        rec["post_head"] = head()
        print(f"PR #{n}: MERGED -> {rec['post_head'][:8]}", flush=True)
    else:
        rc2, files = run(["git", "diff", "--name-only", "--diff-filter=U"])
        conflicted = [f for f in files.splitlines() if f.strip()]
        run(["git", "merge", "--abort"])
        rec["status"] = "NEEDS-RESOLUTION"
        rec["conflicted_files"] = conflicted
        rec["detail"] = out[-3000:]
        print(f"PR #{n}: NEEDS-RESOLUTION — {len(conflicted)} conflicted: {conflicted[:8]}", flush=True)
    log.write(json.dumps(rec) + "\n"); log.flush()
log.close()
print("driver done. HEAD:", head())
