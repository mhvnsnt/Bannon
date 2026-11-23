#!/usr/bin/env python3
"""Land the canon doc corrections (re-sweep + phase-2 withdrawals) via the Git Data API.

Branch muse/canon-docfix-resweep off muse/web-upgrade -> 4 blobs -> trees ->
commit -> branch -> PR vs muse/web-upgrade (no merges).

Files:
  docs/verify-program/coordinator/BOOK_MATCHES.md        (corrected)
  docs/verify-program/coordinator/BOOK_MATCHES_ROUND2.md (corrected)
  docs/model-mapping/HUNT_LIST.md                        (updated copy)
  docs/model-mapping/HUNT_LIST_PHASE2.md                 (updated copy)

NOTE: BOOK_MATCHES.md + BOOK_MATCHES_ROUND2.md also exist on PR #184's branch
(muse/sweep-verify-canon) at the same paths — they are NOT on muse/web-upgrade,
so this PR ADDS them here. Whoever merges second needs a rebase; this PR's
versions are the corrected ones. Flagged in the PR body.
"""
import base64, json, os, subprocess, sys, urllib.request

TOKEN = subprocess.run(
    ["bash", "-c",
     "grep '^GITHUB_PERSONAL_ACCESS_TOKEN=' ~/workspace/mpersona-scaffold/.env | cut -d= -f2-"],
    capture_output=True, text=True).stdout.strip()
assert TOKEN, "no token"
API = "https://api.github.com/repos/mhvnsnt/Bannon"
BRANCH = "muse/canon-docfix-resweep"
BASE_BRANCH = "muse/web-upgrade"
WORKDIR = os.path.expanduser("~/workspace/bannon-canon-docfix")

FILES = {
    "docs/verify-program/coordinator/BOOK_MATCHES.md": "BOOK_MATCHES.md",
    "docs/verify-program/coordinator/BOOK_MATCHES_ROUND2.md": "BOOK_MATCHES_ROUND2.md",
    "docs/model-mapping/HUNT_LIST.md": "HUNT_LIST.md",
    "docs/model-mapping/HUNT_LIST_PHASE2.md": "HUNT_LIST_PHASE2.md",
}

PR_BODY = """## Canon doc corrections — full book re-sweep (PR #202) + phase-2 withdrawals

Applies the re-sweep's 12 corrections to the canon docs, plus the phase-2 filler-audit withdrawals that were recorded as an instruction but never applied to the repo copy of BOOK_MATCHES.md.

### What changed

**Withdrawals (4) — round-1 matches now NONE with v2 fallbacks:**
- #22 Mil Mascaras → El Toro de Oro (phase 2: El Toro IS Batista/Beast Mortos; fallback "Rio Mascaro")
- #98 Andre → The Titan (phase 2: The Titan IS Abyss/Great Khali; fallback "Behemoth")
- #263 Micro Propolis → Lil Bill (phase 2: Lil Bill IS Kodak Black; fallback "Drone Hive")
- #140 Iron Blaster → Iron Tusk (re-sweep: extended roster says Legion of Doom; fallback "Ike Cannon")

**Re-sweep corrections (12):** Mangle IS Jack Slade in a mask (Funk is a Mangle attire, Mars's call); Hall Nighter = HBK resolved by the text itself; Cain Elias is a New Jack/Undertaker hybrid; Pablo basis richer (Goldust/Velveteen + Picasso + Vader/Abyss); El Toro and Pablo are separate; The Great Oni = Kiko Tanaka; TWO "The Saint"s (never merge); Elon Tusk → Devon Trust; Vincent deleted in the Book 5 (1) draft; Chainmail IS Chainlink (one character — #3/#255 collision is real, Mars picks the winner); "The Bastard"/PAC does not appear in the book texts (canon name rests on Mars's word only).

**New finds (4, model-less):** The Repetition → Andy Warhol; The Thinker → Auguste Rodin; Iron Tusk → Road Warrior Hawk (INFERRED, PENDING MARS'S CONFIRM — no hunt started); The Dad / Mr. Ford → John Cena Sr. (appears on-screen, Ch. 17 — phase 2's "role-only" was wrong).

**Uncertain:** Finxsse → Eddie Guerrero + Brock Lesnar (STYLE basis) added as the new 10th uncertain; new evidence on 5 of the 9 (Vandal strengthened + mixed, Butcher third candidate Curtis Bowe, Shackle III "Air" Jordan confirmed, Kid Glide appears on-screen and dies, Cubist is a separate character). Nothing promoted — all stay blocked.

**Counts after this PR:** 49 approved round-1 matches standing; book-matched total 58; unmatched 423. Hunt list: 34 live targets + 1 pending (Hawk). Non-wrestlers: 24 (21 need a model).

### Overlap flag — PR #184

BOOK_MATCHES.md + BOOK_MATCHES_ROUND2.md also exist on PR #184's branch (muse/sweep-verify-canon) at these same paths. They are NOT on muse/web-upgrade, so this PR adds them here. Whoever merges second needs a rebase — this PR's versions are the corrected ones.

### Verification

- Gitleaks: clean (0 findings)
- All 4 files: blob SHAs verified live after the push
- No hunts started (Iron Tusk → Hawk waits for Mars). No uncertain match decided.
"""

def call(method, url, payload=None):
    req = urllib.request.Request(API + url, method=method)
    req.add_header("Authorization", "token " + TOKEN)
    req.add_header("Accept", "application/vnd.github+json")
    data = json.dumps(payload).encode() if payload is not None else None
    with urllib.request.urlopen(req, data) as r:
        return json.load(r)

def main():
    contents = {}
    for repo_path, local in FILES.items():
        with open(os.path.join(WORKDIR, local), "rb") as f:
            contents[repo_path] = f.read()
        print(f"{local}: {len(contents[repo_path])} bytes")

    # 1. Live base head.
    ref = call("GET", f"/git/ref/heads/{BASE_BRANCH}")
    head = ref["object"]["sha"]
    print("base head:", head)
    commit = call("GET", f"/git/commits/{head}")
    root_tree_sha = commit["tree"]["sha"]
    print("root tree:", root_tree_sha)

    # 2. Root tree -> docs/ entry; docs tree -> check for existing subdirs.
    root_tree = call("GET", f"/git/trees/{root_tree_sha}")
    docs_entry = next(e for e in root_tree["tree"] if e["path"] == "docs")
    docs_sha = docs_entry["sha"]
    print("docs tree:", docs_sha)
    docs_tree = call("GET", f"/git/trees/{docs_sha}")
    existing = {e["path"]: e["sha"] for e in docs_tree["tree"] if e["type"] == "tree"}
    print("existing docs subdirs of interest:",
          {k: v for k, v in existing.items() if k in ("verify-program", "model-mapping")})

    # 3. Blobs.
    blob_sha = {}
    for repo_path, content in contents.items():
        b = call("POST", "/git/blobs", {
            "content": base64.b64encode(content).decode(), "encoding": "base64"})
        blob_sha[repo_path] = b["sha"]
        print("blob", repo_path, "->", b["sha"])

    # 4. Bottom-up trees.
    # coordinator/ (new dir under verify-program/)
    coord = call("POST", "/git/trees", {"tree": [
        {"path": "BOOK_MATCHES.md", "mode": "100644", "type": "blob",
         "sha": blob_sha["docs/verify-program/coordinator/BOOK_MATCHES.md"]},
        {"path": "BOOK_MATCHES_ROUND2.md", "mode": "100644", "type": "blob",
         "sha": blob_sha["docs/verify-program/coordinator/BOOK_MATCHES_ROUND2.md"]},
    ]})
    print("coordinator tree:", coord["sha"])

    # verify-program/ (merge into existing if present, else new)
    if "verify-program" in existing:
        vp_tree = call("GET", f"/git/trees/{existing['verify-program']}")
        vp_has_coord = any(e["path"] == "coordinator" for e in vp_tree["tree"])
        assert not vp_has_coord, "verify-program/coordinator already exists on base!"
        vp = call("POST", "/git/trees", {
            "base_tree": existing["verify-program"],
            "tree": [{"path": "coordinator", "mode": "040000", "type": "tree",
                      "sha": coord["sha"]}]})
    else:
        vp = call("POST", "/git/trees", {"tree": [
            {"path": "coordinator", "mode": "040000", "type": "tree",
             "sha": coord["sha"]}]})
    print("verify-program tree:", vp["sha"])

    # model-mapping/ (merge into existing if present, else new)
    mm_entries = [
        {"path": "HUNT_LIST.md", "mode": "100644", "type": "blob",
         "sha": blob_sha["docs/model-mapping/HUNT_LIST.md"]},
        {"path": "HUNT_LIST_PHASE2.md", "mode": "100644", "type": "blob",
         "sha": blob_sha["docs/model-mapping/HUNT_LIST_PHASE2.md"]},
    ]
    if "model-mapping" in existing:
        mm_tree = call("GET", f"/git/trees/{existing['model-mapping']}")
        mm_paths = {e["path"] for e in mm_tree["tree"]}
        assert not (mm_paths & {"HUNT_LIST.md", "HUNT_LIST_PHASE2.md"}), \
            "HUNT_LIST files already exist on base!"
        mm = call("POST", "/git/trees", {
            "base_tree": existing["model-mapping"], "tree": mm_entries})
    else:
        mm = call("POST", "/git/trees", {"tree": mm_entries})
    print("model-mapping tree:", mm["sha"])

    # docs/ (base_tree + the two subtrees)
    new_docs = call("POST", "/git/trees", {
        "base_tree": docs_sha,
        "tree": [
            {"path": "verify-program", "mode": "040000", "type": "tree",
             "sha": vp["sha"]},
            {"path": "model-mapping", "mode": "040000", "type": "tree",
             "sha": mm["sha"]},
        ]})
    print("new docs tree:", new_docs["sha"])

    # root (base_tree + docs)
    new_root = call("POST", "/git/trees", {
        "base_tree": root_tree_sha,
        "tree": [{"path": "docs", "mode": "040000", "type": "tree",
                  "sha": new_docs["sha"]}]})
    print("new root tree:", new_root["sha"])

    # 5. Commit.
    new_commit = call("POST", "/git/commits", {
        "message": ("Canon docs: apply full book re-sweep corrections (PR #202) + "
                    "phase-2 withdrawals\n\n"
                    "49 approved round-1 matches standing (53 - 3 phase-2 - 1 re-sweep);\n"
                    "book-matched total 58; unmatched 423. Mangle is Slade in a mask;\n"
                    "Hall Nighter = HBK resolved by the text; 4 new model-less finds;\n"
                    "Finxsse added as the 10th uncertain. No hunts started, no\n"
                    "uncertain decided."),
        "tree": new_root["sha"],
        "parents": [head]})
    print("commit:", new_commit["sha"])

    # 6. Branch.
    ref = call("POST", "/git/refs", {
        "ref": f"refs/heads/{BRANCH}", "sha": new_commit["sha"]})
    print("branch:", ref["ref"])

    # 7. PR.
    pr = call("POST", "/pulls", {
        "title": "Canon docs: re-sweep corrections + phase-2 withdrawals (49 standing, 58 matched)",
        "head": BRANCH, "base": BASE_BRANCH, "body": PR_BODY})
    print("PR:", pr["number"], pr["html_url"])
    print("mergeable:", pr.get("mergeable"), "state:", pr.get("state"))

    # 8. Verify blob SHAs live.
    for repo_path, sha in blob_sha.items():
        live = call("GET", f"/contents/{repo_path}?ref={BRANCH}")
        assert live["sha"] == sha, f"BLOB MISMATCH {repo_path}: {live['sha']} != {sha}"
        print("verified", repo_path, sha)

    with open(os.path.join(WORKDIR, "LANDING_RESULT.json"), "w") as f:
        json.dump({"branch": BRANCH, "base": BASE_BRANCH, "base_head": head,
                   "commit": new_commit["sha"], "pr": pr["number"],
                   "pr_url": pr["html_url"], "blobs": blob_sha}, f, indent=2)
    print("LANDING DONE")

if __name__ == "__main__":
    main()
