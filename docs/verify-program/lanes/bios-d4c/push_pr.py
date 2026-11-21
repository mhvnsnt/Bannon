#!/usr/bin/env python3
"""D4c lane: push Section C bios to Bannon via the Git Data API (no clone).

Creates branch muse/d4c-bios-c from main with a single commit adding
canon/bios/section-c/ (168 bio JSON files + README.md), then opens a PR.
NO merge. Token read from ~/workspace/mpersona-scaffold/.env (never printed).
"""
import json
import re
import urllib.request
from pathlib import Path

LANE = Path.home() / "workspace" / "bannon-verify-and-complete" / "lanes" / "bios-d4c"
OUT = LANE / "out" / "section-c"
REPO = "mhvnsnt/Bannon"
BRANCH = "muse/d4c-bios-c"

env = Path.home() / "workspace" / "mpersona-scaffold" / ".env"
TOKEN = re.search(r"^GITHUB_PERSONAL_ACCESS_TOKEN=(.+)$",
                  env.read_text(), re.MULTILINE).group(1).strip()

API = "https://api.github.com"


def call(method, path, payload=None):
    data = json.dumps(payload).encode() if payload is not None else None
    req = urllib.request.Request(
        API + path, data=data, method=method,
        headers={"Authorization": f"Bearer {TOKEN}",
                 "Accept": "application/vnd.github+json",
                 "Content-Type": "application/json",
                 "User-Agent": "BannonCanonBot/1.0"})
    with urllib.request.urlopen(req, timeout=120) as r:
        return json.load(r)


# 1. main HEAD + its tree
ref = call("GET", f"/repos/{REPO}/git/refs/heads/main")
main_sha = ref["object"]["sha"]
commit = call("GET", f"/repos/{REPO}/git/commits/{main_sha}")
base_tree = commit["tree"]["sha"]
print(f"main HEAD: {main_sha[:8]}  tree: {base_tree[:8]}")

# 2. new tree: 169 files under canon/bios/section-c/
files = sorted(OUT.iterdir())
assert len(files) == 169, len(files)
tree_entries = []
for f in files:
    tree_entries.append({
        "path": f"canon/bios/section-c/{f.name}",
        "mode": "100644",
        "type": "blob",
        "content": f.read_text(encoding="utf-8"),
    })
tree = call("POST", f"/repos/{REPO}/git/trees",
            {"base_tree": base_tree, "tree": tree_entries})
print(f"new tree: {tree['sha'][:8]}")

# 3. commit
msg = ("D4c: Section C bios (canon #308-481) — 168 wrestler bios\n\n"
       "Game-only Numbered / On-Engine bios for Section C (KoC2 entries,\n"
       "second half), in the coordinator common schema (union of A + B).\n"
       "148 with verified birth data + numbers (29 Fire Pro model-mapped per\n"
       "L1, 1 provisional #389, 8 version variants, 36 master-part entries),\n"
       "20 NO-SOURCE (numbers pending, nothing invented). Birthplaces 148/148\n"
       "(Wikidata P19). All 148 triples re-verified against the D3 engine and\n"
       "the L1 landed data (PR #134). 6 entries excluded: 2 approved round-1\n"
       "book matches (#332, #340) + 4 pending round-2 primaries (#325, #335,\n"
       "#362, #363). See canon/bios/section-c/README.md for the full caveat list.")
new_commit = call("POST", f"/repos/{REPO}/git/commits",
                  {"message": msg, "tree": tree["sha"], "parents": [main_sha]})
print(f"new commit: {new_commit['sha']}")

# 4. branch ref
call("POST", f"/repos/{REPO}/git/refs",
     {"ref": f"refs/heads/{BRANCH}", "sha": new_commit["sha"]})
print(f"branch {BRANCH} created")

# 5. PR
body = """## D4c: Section C bios (canon #308–481) — 168 wrestler bios

Game-only Numbered / On-Engine bios for Section C (KoC2 entries, second half), in the **coordinator common schema** (union of the Section A + Section B schemas — Section C complies from the start; A + B get normalized by a separate lane).

**NO merge** — Mars reviews first.

### Counts
- **168 bios**: 148 with verified birth data + numbers, 20 NO-SOURCE (numbers pending, nothing invented)
- 29 Fire Pro model-mapped (L1 flag, pending Mars's ruling — flip to NO-SOURCE if he rejects the principle)
- 1 provisional (#389 Camphor, single-source face-part link to Katsumi Usuda)
- 8 version variants (same person, shared numbers: Liger ×3, Hashimoto ×3, Fujinami ×2, Muto, AKIRA, Hirata)
- 36 master-part entries (alt Exp in each bio; 5 change the final Exp: #401/#404/#433/#434 → 33, #473 11→2)
- Birthplaces 148/148 (Wikidata P19; #315 from the ja.wiki infobox)
- Excluded (no bio): 2 approved round-1 book matches (#332 → Tightrope, #340 → The Finance Demon — they BECOME book characters) + 4 pending round-2 primaries (#325, #335, #362, #363 — bios wait for Mars's ruling)

### Model-mapping count — resolved (L1 is the authority)
L1's landed JSON (PR #134) counts **29** model-mapped in Section C. The first D4c parse counted 30 (it added #476, whose Table 1 note cites the Fire Pro Returns FAQ — L1 lands #476 as plain `verified`, a direct ring-name identification, not a parody-model mapping). The "31" figure adds #389, which is PROVISIONAL, not model-mapped. Triples are identical under every count — only the flag differs. The bios follow L1's flags.

### Caveats carried (all in the bio files + the section README)
- #328 Zenith collides with the uncertain filler book character Zenith — flagged, not fixed unilaterally
- #480 Waka Snow = TAKA Michinoku — MALE (verified); Fire Pro X in-game birthday is fictional
- #456 Abe year dispute (1972 infobox vs 1974 everywhere else — using 1974); #461 Takahashi Mar 12 vs 13 (using Mar 13)
- #462–465 The First/Second/Fourth/Fifth Demon — Mars likes these WITH "the"; they're a set (no Third Demon)
- Birth-name drivers, alt-form triples, same-person groups, and all D2 notes carried verbatim

### Verification
- All 148 triples re-computed with the validated D3 script and compared against BOTH the D2c parse and the L1 landed JSON: 148/148 exact (LP, Exp, SU, sun sign, su_raw, exp_parts)
- All 36 master-part alt-Exp values cross-checked against L1's `alt_exp_keep_master`
- All 168 JSON files validate (2–4 bio paragraphs, numbers present/null as appropriate, no duplicate names, slugs unique, all common-schema keys present)
- Sun sign only — birth time unknown for everyone; no Moon/Rising, nothing invented

### Files
- `canon/bios/section-c/<nnn>-<slug>.json` (168) + `canon/bios/section-c/README.md`
- Lane report: `lanes/bios-d4c/D4C_BIOS.md` (in the workspace, not this PR)

### Boundaries respected
- Did NOT touch `canon/bios/section-a/`, `canon/bios/section-b/`, `canon/book_identity_assignments.md`, `canon/pulled_in_roster.md`, `canon/canon_name_suggestions.md`, the `muse/web-upgrade` branch, HTML engine files, or any Grok Bot branch.
- Push via the Git Data API (no local clone/checkout of repo content).
"""
pr = call("POST", f"/repos/{REPO}/pulls",
          {"title": "D4c: Section C bios (canon #308–481) — 168 wrestler bios in the common schema",
           "head": BRANCH, "base": "main", "body": body})
print(f"PR #{pr['number']}: {pr['html_url']}")
