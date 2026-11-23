#!/usr/bin/env python3
"""Land docs/HANDOFF_TO_CLAUDE_MERGE.md on main via the Git Data API.

Mars's order (2026-11-20 ~21:18): put the Claude handoff doc INTO THE
REPO so Claude sees it when it resumes (11:31 PM). Claude fetches +
merges origin/main every turn, so the doc must be ON MAIN to be visible.
Mars reviewed the doc's contents (attached to him in chat) and said to
put it in — that is his review + approval for this specific doc.

Flow: branch muse/claude-handoff-merge off main @ d7ee5ce4e0 -> blob ->
tree -> commit -> branch -> PR vs main -> merge -> verify on main.
"""
import base64, json, os, subprocess, sys, urllib.request

TOKEN = subprocess.check_output(
    ["bash", "-c",
     "grep '^GITHUB_PERSONAL_ACCESS_TOKEN=' ~/workspace/mpersona-scaffold/.env | cut -d= -f2-"],
    text=True).strip()
API = "https://api.github.com/repos/mhvnsnt/Bannon"
BRANCH = "muse/claude-handoff-merge"
PATH = "docs/HANDOFF_TO_CLAUDE_MERGE.md"
BASE = "d7ee5ce4e0ba9614a56ec5546b0a11a5ad441e09"  # main head (PR #185 merge)

def call(method, url, payload=None):
    req = urllib.request.Request(API + url, method=method)
    req.add_header("Authorization", "token " + TOKEN)
    req.add_header("Accept", "application/vnd.github+json")
    data = json.dumps(payload).encode() if payload is not None else None
    with urllib.request.urlopen(req, data) as r:
        return json.load(r)

def main():
    with open(os.path.expanduser("~/workspace/claude-handoff-merge.md"), "rb") as f:
        content = f.read()
    print("doc bytes:", len(content))

    # 1. Confirm base is still main's head.
    main = call("GET", "/git/ref/heads/main")
    head = main["object"]["sha"]
    print("main head:", head)
    assert head == BASE, f"main moved: {head} != {BASE}"

    # 2. Create blob.
    blob = call("POST", "/git/blobs", {
        "content": base64.b64encode(content).decode(), "encoding": "base64"})
    print("blob:", blob["sha"])

    # 3. Get base tree, create new tree with the doc.
    commit = call("GET", f"/git/commits/{BASE}")
    tree = call("POST", "/git/trees", {
        "base_tree": commit["tree"]["sha"],
        "tree": [{"path": PATH, "mode": "100644", "type": "blob",
                  "sha": blob["sha"]}]})
    print("tree:", tree["sha"])

    # 4. Create commit.
    new_commit = call("POST", "/git/commits", {
        "message": ("docs: handoff to Claude — merge your copy in, "
                    "don't hold work in your container\n\n"
                    "Mars's order (2026-11-20): Claude's integration work "
                    "(reconcile, roster repair, gate corrections, streaming, "
                    "web-upgrade merge, pass 3) sat unpushed in its container "
                    "when the session hit its limit. Muse is building the "
                    "same work here; Claude merges its copy in when it "
                    "resumes and the two fold together."),
        "tree": tree["sha"], "parents": [BASE]})
    print("commit:", new_commit["sha"])

    # 5. Create branch.
    ref = call("POST", "/git/refs", {
        "ref": f"refs/heads/{BRANCH}", "sha": new_commit["sha"]})
    print("branch:", ref["ref"])

    # 6. Create PR vs main.
    pr = call("POST", "/pulls", {
        "title": "docs: handoff to Claude — merge your copy in",
        "head": BRANCH, "base": "main",
        "body": ("Mars's order: this handoff doc tells Claude to merge its "
                 "integration-branch copy in when it resumes (11:31 PM), "
                 "that it was told to merge everything over anyway, and not "
                 "to hold work in its container again. Muse is building the "
                 "same work here; the two copies fold together on merge.\n\n"
                 "Mars reviewed this doc in chat and said to put it in the "
                 "repo so Claude sees it on resume (Claude fetches main "
                 "every turn).")})
    print("PR #:", pr["number"], pr["html_url"])

    # 7. Merge (Mars approved this specific doc for main).
    merged = call("PUT", f"/pulls/{pr['number']}/merge", {
        "merge_method": "merge",
        "commit_title": f"Merge PR #{pr['number']}: handoff to Claude — merge your copy in",
        "commit_message": "Mars-approved: the doc must be on main for Claude to see it on resume."})
    print("merged:", merged.get("merged"), merged.get("sha"))

    # 8. Verify on main.
    check = call("GET", f"/contents/{PATH}?ref=main")
    print("on main:", check["path"], check["size"], "bytes, sha:", check["sha"][:10])
    print("DONE")

if __name__ == "__main__":
    main()
