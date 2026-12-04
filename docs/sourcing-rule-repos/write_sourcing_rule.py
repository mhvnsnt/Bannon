#!/usr/bin/env python3
"""Write Mars's sourcing rule into his game repos, one PR per repo (v2).

Resumable + parallel-safe: skips repos that already have an open sourcing-rule
PR, reuses a docs/sourcing-rule branch if it already carries the rule, retries
slow calls, writes results incrementally (JSONL).

Usage: python3 write_sourcing_rule.py <targets.json> <results-prefix>
  -> writes <prefix>.jsonl (incremental) and <prefix>.json (summary at end)
"""
import json, sys, os, time, urllib.request, urllib.error, base64

TOKEN = open(os.path.expanduser("~/workspace/mpersona-scaffold/.env")).read()
TOKEN = [l for l in TOKEN.splitlines() if l.startswith("GITHUB_PERSONAL_ACCESS_TOKEN=")][0].split("=", 1)[1].strip().strip('"')
OWNER = "mhvnsnt"

STEAM_QUOTE = '"Anytime there\'s things that aren\'t in my Steam library just remember just go get them from wherever else they can be gotten from."'
XBOX_QUOTE = '"I own like hundreds of games on Xbox and anytime I mention certain games you just have to go get them because I own so many games that are like on disc and on Xbox and there\'s no way to actually get them to you but you have to go use the games in the commercial files and the actual source anyway."'

FULL_SECTION = f"""## Sourcing rule (Mars, 2026-11-19)

{STEAM_QUOTE}

{XBOX_QUOTE}
"""

PR_BODY_FULL = "Adds Mars's sourcing rule, in his own words (2026-11-19): if it isn't in his Steam library, go get it from wherever else it can be gotten from; he owns hundreds of games on Xbox/disc and there's no way to get those files to an agent, so go use the games' commercial files and actual source anyway. No other rules added."
PR_BODY_BANNON = "Extends the sourcing rule (PR #109) with the Xbox/disc part, in Mars's own words (2026-11-19 ~15:01): he owns hundreds of games on Xbox/disc and there's no way to get those files off an Xbox or a disc, so agents go get the commercial files and the actual source from anywhere else. No other rules added."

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

def open_sourcing_pr(repo):
    """Return the URL of an already-open sourcing-rule PR, or None."""
    for branch in ("docs/sourcing-rule", "docs/sourcing-rule-2", "docs/sourcing-rule-xbox"):
        prs = api(f"/repos/{OWNER}/{repo}/pulls?state=open&head={OWNER}:{branch}")
        for pr in prs:
            if "sourcing rule" in pr["title"].lower():
                return pr["html_url"]
    return None

def branch_has_rule(repo, branch, path):
    content = get_file(repo, path, branch)
    return content is not None and "Sourcing rule" in content

def write_repo(t):
    repo, base_branch, path, mode = t["repo"], t["branch"], t["file"], t["mode"]
    existing = open_sourcing_pr(repo)
    if existing:
        return {"repo": repo, "status": "skipped", "reason": "open sourcing-rule PR already exists", "pr": existing}
    work_branch = t.get("target_branch")
    base_ref = work_branch or base_branch
    head = api(f"/repos/{OWNER}/{repo}/git/refs/heads/{base_ref}")
    base_sha = head["object"]["sha"]
    commit = api(f"/repos/{OWNER}/{repo}/git/commits/{base_sha}")
    base_tree = commit["tree"]["sha"]

    content = get_file(repo, path, base_ref)
    if content is not None and "Sourcing rule" in content and mode == "full":
        return {"repo": repo, "status": "skipped", "reason": "file already has a sourcing rule"}
    if mode == "extend":
        if content is None:
            return {"repo": repo, "status": "failed", "reason": f"{path} not found on {base_ref}"}
        if "hundreds of games on Xbox" in content:
            return {"repo": repo, "status": "skipped", "reason": "Xbox part already present"}
        new_content = content.rstrip() + "\n\n" + XBOX_QUOTE + "\n"
    elif mode == "full":
        new_content = (content.rstrip() + "\n\n" + FULL_SECTION) if content is not None else FULL_SECTION
        if not new_content.endswith("\n"):
            new_content += "\n"
    elif mode == "create":
        if content is not None:
            return {"repo": repo, "status": "failed", "reason": f"{path} already exists (expected create)"}
        new_content = FULL_SECTION
    else:
        return {"repo": repo, "status": "failed", "reason": f"unknown mode {mode}"}

    blob = api(f"/repos/{OWNER}/{repo}/git/blobs", "POST",
               {"content": new_content, "encoding": "utf-8"})
    tree = api(f"/repos/{OWNER}/{repo}/git/trees", "POST",
               {"base_tree": base_tree,
                "tree": [{"path": path, "mode": "100644", "type": "blob", "sha": blob["sha"]}]})
    msg = ("Docs: extend sourcing rule with the Xbox/disc part (Mars, 2026-11-19)"
           if mode == "extend" else "Docs: sourcing rule (Mars, 2026-11-19)")
    new_commit = api(f"/repos/{OWNER}/{repo}/git/commits", "POST",
                     {"message": msg, "tree": tree["sha"], "parents": [base_sha],
                      "author": {"name": "Muse", "email": "muse@users.noreply.github.com"},
                      "committer": {"name": "Muse", "email": "muse@users.noreply.github.com"}})

    if work_branch:
        api(f"/repos/{OWNER}/{repo}/git/refs/heads/{work_branch}", "PATCH",
            {"sha": new_commit["sha"], "force": False})
        return {"repo": repo, "status": "pushed-to-existing-pr",
                "branch": work_branch, "commit": new_commit["sha"][:8],
                "pr": "https://github.com/mhvnsnt/western-heart/pull/1768"}

    # Pick a branch: reuse docs/sourcing-rule if it already carries the rule,
    # else create it; fall back to -2 on collision.
    branch = t.get("new_branch", "docs/sourcing-rule")
    try:
        api(f"/repos/{OWNER}/{repo}/git/refs", "POST",
            {"ref": f"refs/heads/{branch}", "sha": new_commit["sha"]})
    except RuntimeError as e:
        if "422" in str(e):
            if branch_has_rule(repo, branch, path):
                # Branch already has the rule (interrupted run) — just PR it.
                pass
            else:
                branch = "docs/sourcing-rule-2"
                api(f"/repos/{OWNER}/{repo}/git/refs", "POST",
                    {"ref": f"refs/heads/{branch}", "sha": new_commit["sha"]})
        else:
            raise
    title = ("Docs: sourcing rule — add the Xbox/disc part (Mars, 2026-11-19)"
             if mode == "extend" else "Docs: sourcing rule (Mars, 2026-11-19)")
    body = PR_BODY_BANNON if mode == "extend" else PR_BODY_FULL
    pr = api(f"/repos/{OWNER}/{repo}/pulls", "POST",
             {"title": title, "head": branch, "base": base_branch, "body": body})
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
    ok = sum(1 for r in results if r["status"] in ("pr-opened", "pushed-to-existing-pr"))
    sk = sum(1 for r in results if r["status"] == "skipped")
    fl = sum(1 for r in results if r["status"] == "failed")
    print(f"\nDONE: {ok} written, {sk} skipped, {fl} failed, of {len(results)}", flush=True)

if __name__ == "__main__":
    main()
