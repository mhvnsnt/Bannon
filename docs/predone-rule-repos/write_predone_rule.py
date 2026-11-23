#!/usr/bin/env python3
"""Write Mars's pre-made parts first rule into his game repos, one PR per repo.

Adapted from the sourcing-rule push of 2026-11-19 (write_sourcing_rule.py).
Same pattern: GitHub REST API git-data calls (blob/tree/commit/ref) + PR API,
no clones. Resumable + parallel-safe: skips repos that already have an open
pre-made-parts PR, reuses the branch if it already carries the rule, retries
slow calls, writes results incrementally (JSONL).

Usage: python3 write_predone_rule.py <targets.json> <results-prefix>
  -> writes <prefix>.jsonl (incremental) and <prefix>.json (summary at end)
"""
import json, sys, os, time, urllib.request, urllib.error, base64

TOKEN = open(os.path.expanduser("~/workspace/mpersona-scaffold/.env")).read()
TOKEN = [l for l in TOKEN.splitlines() if l.startswith("GITHUB_PERSONAL_ACCESS_TOKEN=")][0].split("=", 1)[1].strip().strip('"')
OWNER = "mhvnsnt"

RULE_SECTION = """## Pre-made parts first (Mars, 2026-11-20)

Don't hand-build what already exists and works well. Before decoding/decrypting/reverse-engineering/building anything from scratch, go get the pre-made part from wherever it already exists and work FROM it.

Mars's machine metaphor: "you don't build a battery for a machine or a cog for a machine from scratch you order it online and you just replace the cog."

Spend the work on the innovative parts, not re-doing what's already well-built. Source categories: commercial games; open source; closed-source teardowns; fan translation / ROM hacking scene; modding community; fan-made tools and docs; decompilations (decomps) and recompilations (recomps); community knowledge (Xentax/ZenHAX, TCRF, wikis, FAQs, archive.org).
"""

BRANCH = "docs/premade-parts-first"
BRANCH_FALLBACK = "docs/premade-parts-first-2"
PR_TITLE = "Docs: pre-made parts first rule (Mars, 2026-11-20)"
PR_BODY = ("Adds Mars's pre-made parts first rule, in his own words (2026-11-20): don't hand-build "
           "what already exists and works well — before decoding/decrypting/reverse-engineering/building "
           "anything from scratch, go get the pre-made part from wherever it already exists and work from it. "
           "Spend the work on the innovative parts, not re-doing what's already well-built. No other rules added.")
COMMIT_MSG = "Docs: pre-made parts first rule (Mars, 2026-11-20)"
RULE_MARKER = "Pre-made parts first"

def api(path, method="GET", data=None, retries=3):
    body = json.dumps(data).encode() if data is not None else None
    last = None
    for attempt in range(retries):
        req = urllib.request.Request(
            "https://api.github.com" + path, data=body,
            headers={"Authorization": "token " + TOKEN, "Accept": "application/vnd.github+json",
                     "Content-Type": "application/json"},
            method=method)
        try:
            with urllib.request.urlopen(req, timeout=30) as r:
                return json.load(r)
        except urllib.error.HTTPError as e:
            raise RuntimeError(f"{method} {path} -> {e.code}: {e.read().decode()[:300]}")
        except Exception as e:
            last = e
            time.sleep(2 * (attempt + 1))
    raise RuntimeError(f"{method} {path} -> failed after {retries} tries: {last}")

def get_file(repo, path, ref):
    try:
        f = api(f"/repos/{OWNER}/{repo}/contents/{path}?ref={ref}")
        return base64.b64decode(f["content"]).decode()
    except RuntimeError as e:
        if "404" in str(e):
            return None
        raise

def open_predone_pr(repo):
    """Return the URL of an already-open pre-made-parts PR, or None."""
    for branch in (BRANCH, BRANCH_FALLBACK):
        prs = api(f"/repos/{OWNER}/{repo}/pulls?state=open&head={OWNER}:{branch}")
        for pr in prs:
            if "pre-made parts" in pr["title"].lower():
                return pr["html_url"]
    return None

def branch_has_rule(repo, branch, path):
    content = get_file(repo, path, branch)
    return content is not None and RULE_MARKER in content

def write_repo(t):
    repo, base_branch, path = t["repo"], t["branch"], t["file"]
    existing = open_predone_pr(repo)
    if existing:
        return {"repo": repo, "status": "skipped", "reason": "open pre-made-parts PR already exists", "pr": existing}
    head = api(f"/repos/{OWNER}/{repo}/git/refs/heads/{base_branch}")
    base_sha = head["object"]["sha"]
    commit = api(f"/repos/{OWNER}/{repo}/git/commits/{base_sha}")
    base_tree = commit["tree"]["sha"]

    content = get_file(repo, path, base_branch)
    if content is not None and RULE_MARKER in content:
        return {"repo": repo, "status": "skipped", "reason": "file already has the pre-made parts rule"}
    new_content = (content.rstrip() + "\n\n" + RULE_SECTION) if content is not None else RULE_SECTION
    if not new_content.endswith("\n"):
        new_content += "\n"

    blob = api(f"/repos/{OWNER}/{repo}/git/blobs", "POST",
               {"content": new_content, "encoding": "utf-8"})
    tree = api(f"/repos/{OWNER}/{repo}/git/trees", "POST",
               {"base_tree": base_tree,
                "tree": [{"path": path, "mode": "100644", "type": "blob", "sha": blob["sha"]}]})
    new_commit = api(f"/repos/{OWNER}/{repo}/git/commits", "POST",
                     {"message": COMMIT_MSG, "tree": tree["sha"], "parents": [base_sha],
                      "author": {"name": "Muse", "email": "muse@users.noreply.github.com"},
                      "committer": {"name": "Muse", "email": "muse@users.noreply.github.com"}})

    # Pick a branch: create docs/premade-parts-first; fall back to -2 on
    # collision; reuse the branch if it already carries the rule.
    branch = BRANCH
    try:
        api(f"/repos/{OWNER}/{repo}/git/refs", "POST",
            {"ref": f"refs/heads/{branch}", "sha": new_commit["sha"]})
    except RuntimeError as e:
        if "422" in str(e):
            if branch_has_rule(repo, branch, path):
                # Branch already has the rule (interrupted run) — just PR it.
                pass
            else:
                branch = BRANCH_FALLBACK
                api(f"/repos/{OWNER}/{repo}/git/refs", "POST",
                    {"ref": f"refs/heads/{branch}", "sha": new_commit["sha"]})
        else:
            raise
    pr = api(f"/repos/{OWNER}/{repo}/pulls", "POST",
             {"title": PR_TITLE, "head": branch, "base": base_branch, "body": PR_BODY})
    return {"repo": repo, "status": "pr-opened", "branch": branch,
            "commit": new_commit["sha"][:8], "pr": pr["html_url"], "pr_number": pr["number"]}

def main():
    targets = json.load(open(sys.argv[1]))
    prefix = sys.argv[2]
    jsonl = open(prefix + ".jsonl", "w")
    results = []
    for t in targets:
        try:
            r = write_repo(t)
        except Exception as e:
            r = {"repo": t["repo"], "status": "failed", "reason": str(e)[:400]}
        results.append(r)
        jsonl.write(json.dumps(r) + "\n"); jsonl.flush()
        print(f"{r['repo']}: {r['status']} {r.get('pr', '')} {r.get('reason', '')}", flush=True)
    json.dump(results, open(prefix + ".json", "w"), indent=2)
    ok = sum(1 for r in results if r["status"] == "pr-opened")
    sk = sum(1 for r in results if r["status"] == "skipped")
    fl = sum(1 for r in results if r["status"] == "failed")
    print(f"\nDONE: {ok} written, {sk} skipped, {fl} failed, of {len(results)}", flush=True)

if __name__ == "__main__":
    main()
