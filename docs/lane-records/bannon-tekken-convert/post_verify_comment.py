#!/usr/bin/env python3
"""Post the verification record as a comment on PR #219."""
import json
import re
import urllib.request

ENV_PATH = "/home/hatch/workspace/mpersona-scaffold/.env"
with open(ENV_PATH) as f:
    m = re.search(r"^GITHUB_PERSONAL_ACCESS_TOKEN=(.+)$", f.read(), re.M)
token = m.group(1).strip().strip('"').strip("'")

comment = """## Verification record (live, after push)

- **Branch head** `muse/trap-shinobi-tekken8` @ `3a12191d642decfebb995b19b469f318b07e4c3f` — local head == remote head.
- **Blob SHAs verified live via the Git Data API: 6/6 match** local `git hash-object`:
  - `trap_shinobi.glb` `57b37d4a…`
  - `README.md` `b56c20d2…`
  - `TEKKEN_PIPELINE.md` `a98d2731…`
  - `renders/front.png` `5f0b7b03…`
  - `renders/back.png` `c8586c71…`
  - `renders/final_verify.png` `c1982491…`
- **GLB sha256** `31881e293da0e3b9202b1546eba336078d7bec354cc6a31551dbcacdf5df68f2` (73,825,892 bytes) — matches the conversion lane's record exactly.
- **Tree diff vs `muse/web-upgrade` @ `2bf2c80e`**: exactly these 6 additions, 0 deletions, 0 modifications (tree 11,995 → 12,001 paths). No sparse-commit damage.
- **Gitleaks**: 0 findings on the new files.
- **PR**: 6 files changed, +213/−0. Mergeable: yes (`mergeable_state: unstable` is the same systemic CI pattern the other open PRs show — failing checks on the base commit, not a conflict from this PR).
"""

payload = json.dumps({"body": comment}).encode()
req = urllib.request.Request(
    "https://api.github.com/repos/mhvnsnt/Bannon/issues/219/comments",
    data=payload,
    headers={
        "Authorization": f"Bearer {token}",
        "Accept": "application/vnd.github+json",
        "Content-Type": "application/json",
        "User-Agent": "muse-tekken-pr-lane",
    },
    method="POST",
)
with urllib.request.urlopen(req, timeout=60) as resp:
    data = json.load(resp)
print("COMMENT_ID:", data["id"])
print("COMMENT_URL:", data["html_url"])
