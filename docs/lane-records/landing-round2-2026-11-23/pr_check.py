#!/usr/bin/env python3
"""PR state + checks for merge due diligence. Usage: pr_check.py <repo> <num> [<num> ...]
Prints state, draft, mergeable, head sha, base, and check-run conclusions for
the head SHA plus the base head SHA (failing checks must be a subset of the
base head's — pre-existing repo-wide CI breakage)."""
import sys
sys.path.insert(0, ".")
from gh_check import req

def checks(sha, repo):
    d = req(f"/repos/{repo}/commits/{sha}/check-runs?per_page=100")
    out = {}
    for r in d.get("check_runs", []):
        out[r["name"]] = (r["status"], r.get("conclusion"))
    return out

def main():
    repo = sys.argv[1]
    for num in sys.argv[2:]:
        p = req(f"/repos/{repo}/pulls/{num}")
        print(f"#{num} {p['title'][:70]}")
        print(f"  state={p['state']} draft={p['draft']} mergeable={p.get('mergeable')} merged={p.get('merged')}")
        print(f"  base={p['base']['ref']}@{p['base']['sha'][:10]} head={p['head']['ref']}@{p['head']['sha'][:10]}")
        print(f"  files={p.get('changed_files')} +{p.get('additions')}/-{p.get('deletions')} commits={p.get('commits')}")
        hc = checks(p["head"]["sha"], repo)
        bc = checks(p["base"]["sha"], repo)
        hfail = {k: v for k, v in hc.items() if v[1] in ("failure", "timed_out", "cancelled", "action_required")}
        bfail = {k: v for k, v in bc.items() if v[1] in ("failure", "timed_out", "cancelled", "action_required")}
        print(f"  head checks: {len(hc)} runs, failing={sorted(hfail)}")
        print(f"  base checks: {len(bc)} runs, failing={sorted(bfail)}")
        extra = set(hfail) - set(bfail)
        print(f"  failing-not-on-base: {sorted(extra) if extra else 'NONE — OK to merge'}")

if __name__ == "__main__":
    main()
