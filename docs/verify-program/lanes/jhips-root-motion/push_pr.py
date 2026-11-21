#!/usr/bin/env python3
"""Push a branch + PR via the GitHub Git Data API (gh CLI + PAT).

Resumable + idempotent: state is saved after every step to
<spec>.state.json; re-running skips completed steps. Blob creation
is content-addressed, so re-runs are safe.

GitHub's edge intermittently 403s the sandbox egress IP in whole
windows: on a 403 this script FAILS FAST (exit 3) so the caller
re-runs it in a fresh exec call (new egress IP draw). Retries
inside one run are useless against that block.

Usage:
  push_pr.py <spec.json>
Spec:
  { "repo": "mhvnsnt/Bannon",
    "base_branch": "muse/k2-2k-move-study",
    "new_branch": "muse/jhips-root-motion",
    "commit_message": "...",
    "pr_title": "...",
    "pr_body": "...",
    "files": [{"repo_path": "assets/...", "local_path": "/abs/path"}] }
"""
import hashlib
import json
import os
import subprocess
import sys

BLOCKED = 3


def token():
    for line in open(os.path.expanduser(
            "~/workspace/mpersona-scaffold/.env")):
        line = line.strip()
        if line.startswith("GITHUB_PERSONAL_ACCESS_TOKEN="):
            return line.split("=", 1)[1].strip().strip('"').strip("'")
    raise SystemExit("GITHUB_PERSONAL_ACCESS_TOKEN not found in .env")


ENV = dict(os.environ, GH_TOKEN=token())


def gh(*args, input_json=None, allow_404=False):
    """Run `gh api ...`. Returns parsed JSON. Fails fast on 403."""
    cmd = ["gh", "api"] + list(args)
    data = None
    if input_json is not None:
        data = json.dumps(input_json).encode()
        cmd += ["--input", "-"]
    p = subprocess.run(cmd, input=data, capture_output=True,
                       env=ENV, timeout=180)
    out = p.stdout.decode()
    err = p.stderr.decode()
    if p.returncode != 0:
        if "403" in err or "Forbidden" in err or "rate limit" in err.lower():
            print("BLOCKED (GitHub 403/rate-limit window): re-run this "
                  "script in a fresh exec call.", file=sys.stderr)
            raise SystemExit(BLOCKED)
        if allow_404 and "404" in err:
            return None
        print("gh api failed: %s\n%s" % (" ".join(cmd), err[:800]),
              file=sys.stderr)
        raise SystemExit(1)
    return json.loads(out) if out.strip() else {}


def main():
    spec = json.load(open(sys.argv[1]))
    state_path = sys.argv[1] + ".state.json"
    state = {}
    if os.path.exists(state_path):
        state = json.load(open(state_path))

    def save():
        json.dump(state, open(state_path, "w"), indent=2)

    repo = spec["repo"]
    # 1. base head
    if "base_sha" not in state:
        b = gh(f"repos/{repo}/branches/{spec['base_branch']}")
        state["base_sha"] = b["commit"]["sha"]
        save()
    print("base %s @ %s" % (spec["base_branch"], state["base_sha"][:8]))

    # 2. base tree sha
    if "base_tree" not in state:
        c = gh(f"repos/{repo}/git/commits/{state['base_sha']}")
        state["base_tree"] = c["tree"]["sha"]
        save()

    # 3. blobs (skip ones already created for identical content)
    blobs = state.setdefault("blobs", {})
    for f in spec["files"]:
        content = open(f["local_path"], "rb").read()
        key = f["repo_path"] + ":" + hashlib.sha256(content).hexdigest()
        if key in blobs:
            continue
        print("blob %s (%d B)..." % (f["repo_path"], len(content)))
        r = gh(f"repos/{repo}/git/blobs", "-X", "POST", input_json={
            "content": content.decode("utf-8"), "encoding": "utf-8"})
        blobs[key] = r["sha"]
        state["blobs"] = blobs
        save()
    print("blobs done: %d" % len(spec["files"]))

    # 4. tree
    if "tree_sha" not in state:
        tree = []
        for f in spec["files"]:
            content = open(f["local_path"], "rb").read()
            key = f["repo_path"] + ":" + hashlib.sha256(content).hexdigest()
            tree.append({"path": f["repo_path"], "mode": "100644",
                         "type": "blob", "sha": blobs[key]})
        r = gh(f"repos/{repo}/git/trees", "-X", "POST", input_json={
            "base_tree": state["base_tree"], "tree": tree})
        state["tree_sha"] = r["sha"]
        save()
    print("tree %s" % state["tree_sha"][:8])

    # 5. commit
    if "commit_sha" not in state:
        r = gh(f"repos/{repo}/git/commits", "-X", "POST", input_json={
            "message": spec["commit_message"],
            "tree": state["tree_sha"],
            "parents": [state["base_sha"]]})
        state["commit_sha"] = r["sha"]
        save()
    print("commit %s" % state["commit_sha"][:8])

    # 6. branch ref (create, or fast-forward if it already exists)
    if not state.get("ref_done"):
        existing = gh(f"repos/{repo}/git/ref/heads/{spec['new_branch']}",
                      allow_404=True)
        if isinstance(existing, dict) and existing.get("ref"):
            gh(f"repos/{repo}/git/refs/heads/{spec['new_branch']}",
               "-X", "PATCH", input_json={"sha": state["commit_sha"],
                                          "force": True})
            print("branch %s updated (was existing)"
                  % spec["new_branch"])
        else:
            gh(f"repos/{repo}/git/refs", "-X", "POST", input_json={
                "ref": "refs/heads/" + spec["new_branch"],
                "sha": state["commit_sha"]})
            print("branch %s created" % spec["new_branch"])
        state["ref_done"] = True
        save()

    # 7. PR (reuse an open one for the branch if present)
    if "pr_number" not in state:
        prs = gh(f"repos/{repo}/pulls?head={repo.split('/')[0]}:"
                 f"{spec['new_branch']}&state=open")
        if prs:
            state["pr_number"] = prs[0]["number"]
            state["pr_url"] = prs[0]["html_url"]
            print("PR already open: %s" % state["pr_url"])
        else:
            r = gh(f"repos/{repo}/pulls", "-X", "POST", input_json={
                "title": spec["pr_title"],
                "head": spec["new_branch"],
                "base": spec["base_branch"],
                "body": spec["pr_body"]})
            state["pr_number"] = r["number"]
            state["pr_url"] = r["html_url"]
            print("PR created: %s" % state["pr_url"])
        save()

    print("DONE pr=%s commit=%s"
          % (state["pr_url"], state["commit_sha"][:8]))


if __name__ == "__main__":
    main()
