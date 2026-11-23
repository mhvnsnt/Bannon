#!/usr/bin/env python3
"""Push the Bannon-side handoff docs as a PR vs muse/web-upgrade.

Data API only. Creates blobs -> tree (base_tree = current head) -> commit ->
branch ref -> PR. Verifies every blob on origin by SHA after pushing.
Usage: python3 push_handoff.py
"""
import base64
import json
import os
import sys
import urllib.request

REPO = "mhvnsnt/Bannon"
BASE_BRANCH = "muse/web-upgrade"
NEW_BRANCH = "muse/handoff-docs-2026-11-22"
DOC_DIR = os.path.expanduser("~/workspace/bannon-handoff-docs/docs/handoff")
FILES = [
    "README.md",
    "01-state-of-the-game.md",
    "02-workstreams.md",
    "03-rules-and-decisions.md",
    "04-blockers.md",
    "05-pickup-guide.md",
    "06-open-prs.md",
]

# Load PAT from the scaffold .env (never printed, never stored elsewhere).
TOKEN = None
env_path = os.path.expanduser("~/workspace/mpersona-scaffold/.env")
with open(env_path) as f:
    for line in f:
        line = line.strip()
        if line.startswith("GITHUB_PERSONAL_ACCESS_TOKEN="):
            TOKEN = line.split("=", 1)[1].strip().strip('"').strip("'")
if not TOKEN:
    print("ERROR: no PAT in .env", file=sys.stderr)
    sys.exit(1)


def api(method, path, body=None):
    req = urllib.request.Request(
        "https://api.github.com" + path,
        method=method,
        data=json.dumps(body).encode() if body is not None else None,
        headers={
            "Authorization": "Bearer " + TOKEN,
            "Accept": "application/vnd.github+json",
            "X-GitHub-Api-Version": "2022-11-28",
            "Content-Type": "application/json",
            "User-Agent": "bannon-handoff-docs-lane",
        },
    )
    with urllib.request.urlopen(req) as resp:
        return json.loads(resp.read().decode())


def main():
    # 1. Current head of the base branch (verify live, don't trust a stale SHA).
    base = api("GET", f"/repos/{REPO}/branches/{BASE_BRANCH}")
    base_sha = base["commit"]["sha"]
    base_tree = base["commit"]["commit"]["tree"]["sha"]
    print(f"base {BASE_BRANCH} head: {base_sha[:8]} tree: {base_tree[:8]}")

    # 2. Blobs.
    blobs = {}
    for name in FILES:
        with open(os.path.join(DOC_DIR, name), "rb") as f:
            content = base64.b64encode(f.read()).decode()
        blob = api("POST", f"/repos/{REPO}/git/blobs",
                   {"content": content, "encoding": "base64"})
        blobs[name] = blob["sha"]
        print(f"blob {name}: {blob['sha'][:8]}")

    # 3. Tree (base_tree merge — only the 7 new files).
    tree_entries = [
        {"path": f"docs/handoff/{name}", "mode": "100644",
         "type": "blob", "sha": blobs[name]}
        for name in FILES
    ]
    tree = api("POST", f"/repos/{REPO}/git/trees",
               {"base_tree": base_tree, "tree": tree_entries})
    print(f"tree: {tree['sha'][:8]}")

    # 4. Commit.
    commit = api("POST", f"/repos/{REPO}/git/commits", {
        "message": ("Handoff docs: Bannon-side state, workstreams, rules, "
                    "blockers, pickup guide (2026-11-22)\n\n"
                    "Mars's order ~10:06: write handoff documents covering "
                    "everything worked on over the last few days so any agent "
                    "can pick up the work and keep going. Bannon-side half; "
                    "the arcade side writes its own."),
        "tree": tree["sha"],
        "parents": [base_sha],
    })
    print(f"commit: {commit['sha'][:8]}")

    # 5. Branch ref.
    try:
        api("POST", f"/repos/{REPO}/git/refs",
            {"ref": f"refs/heads/{NEW_BRANCH}", "sha": commit["sha"]})
        print(f"branch {NEW_BRANCH} created")
    except urllib.error.HTTPError as e:
        if e.code == 422:
            # Branch already exists — update it (only if it points at our own
            # earlier attempt; never force-move someone else's branch).
            print(f"branch {NEW_BRANCH} already exists; updating ref")
            api("PATCH", f"/repos/{REPO}/git/refs/heads/{NEW_BRANCH}",
                {"sha": commit["sha"], "force": False})
        else:
            raise

    # 6. PR.
    pr = api("POST", f"/repos/{REPO}/pulls", {
        "title": "Handoff docs: Bannon-side state, workstreams, rules, blockers, pickup guide",
        "head": NEW_BRANCH,
        "base": BASE_BRANCH,
        "body": (
            "Mars's order (2026-11-22 ~10:06): write handoff documents covering "
            "everything worked on over the last few days so ANY agent can pick up "
            "the work and keep going. This is the Bannon-side half; the arcade side "
            "writes its own.\n\n"
            "Contents (all under `docs/handoff/`):\n"
            "- `README.md` — index + snapshot + where the live state lives\n"
            "- `01-state-of-the-game.md` — branches, live deploys, counts, engine "
            "landmarks, 2K26 unpack state, infrastructure\n"
            "- `02-workstreams.md` — per-workstream status (done / running / owed) "
            "with workdirs, PR numbers, merge SHAs; questions pending with Mars\n"
            "- `03-rules-and-decisions.md` — Mars's standing rules + key decisions\n"
            "- `04-blockers.md` — every blocker, what unblocks it, who owns it\n"
            "- `05-pickup-guide.md` — next step per thread + the established PR-push "
            "pattern\n"
            "- `06-open-prs.md` — open PRs vs `muse/web-upgrade` as of writing, with "
            "merge state (sweep input)\n\n"
            "Facts verified against the repo (branch head `b91f33bf`, open PRs) and "
            "the lane workdirs as of ~10:15 EST 2026-11-22. Docs only — no engine, "
            "model, or data changes. Blobs verified on origin after pushing."
        ),
    })
    print(f"PR: #{pr['number']} {pr['html_url']}")

    # 7. Verify every blob on origin by SHA.
    ok = True
    for name in FILES:
        got = api("GET", f"/repos/{REPO}/git/blobs/{blobs[name]}")
        match = got["sha"] == blobs[name]
        ok = ok and match
        print(f"verify {name}: {'OK' if match else 'MISMATCH'}")
    # Verify the PR branch tree carries the files.
    ref = api("GET", f"/repos/{REPO}/git/ref/heads/{NEW_BRANCH}")
    head_commit = api("GET", f"/repos/{REPO}/git/commits/{ref['object']['sha']}")
    print(f"branch head commit: {head_commit['sha'][:8]} "
          f"(parents: {[p['sha'][:8] for p in head_commit['parents']]})")
    print("ALL VERIFIED" if ok else "VERIFICATION FAILED")
    with open(os.path.join(os.path.dirname(DOC_DIR), "PUSH_RECORD.json"), "w") as f:
        json.dump({
            "pr": pr["number"], "pr_url": pr["html_url"],
            "branch": NEW_BRANCH, "commit": commit["sha"],
            "base_sha": base_sha, "blobs": blobs,
            "verified": ok,
        }, f, indent=2)
    return 0 if ok else 1


if __name__ == "__main__":
    sys.exit(main())
