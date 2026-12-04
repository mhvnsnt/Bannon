#!/usr/bin/env python3
"""Land the canon re-sweep report + stream files on Bannon muse/web-upgrade.

Branch muse/canon-resweep -> PR vs muse/web-upgrade. NO merges.
Files (4, all under docs/model-mapping/canon-sweep/):
  RESWEEP_REPORT.md (synthesis)
  resweep/STREAM1_NEW_FINDS.md
  resweep/STREAM2_COMMERCIAL_GAMES.md
  resweep/STREAM3_FOLEY_MODELS.md
"""
import base64, json, os, subprocess, urllib.request

TOKEN = subprocess.check_output(
    ["bash", "-c",
     "grep '^GITHUB_PERSONAL_ACCESS_TOKEN=' ~/workspace/mpersona-scaffold/.env | cut -d= -f2-"],
    text=True).strip()
API = "https://api.github.com/repos/mhvnsnt/Bannon"
BRANCH = "muse/canon-resweep"
BASE_BRANCH = "muse/web-upgrade"

FILES = [
    ("docs/model-mapping/canon-sweep/RESWEEP_REPORT.md",
     os.path.expanduser("~/workspace/bannon-canon-resweep/RESWEEP_REPORT.md")),
    ("docs/model-mapping/canon-sweep/resweep/STREAM1_NEW_FINDS.md",
     os.path.expanduser("~/workspace/bannon-canon-resweep/stream1/STREAM1_NEW_FINDS.md")),
    ("docs/model-mapping/canon-sweep/resweep/STREAM2_COMMERCIAL_GAMES.md",
     os.path.expanduser("~/workspace/bannon-canon-resweep/stream2/STREAM2_COMMERCIAL_GAMES.md")),
    ("docs/model-mapping/canon-sweep/resweep/STREAM3_FOLEY_MODELS.md",
     os.path.expanduser("~/workspace/bannon-canon-resweep/stream3/STREAM3_FOLEY_MODELS.md")),
]

def call(method, url, payload=None):
    req = urllib.request.Request(API + url, method=method)
    req.add_header("Authorization", "token " + TOKEN)
    req.add_header("Accept", "application/vnd.github+json")
    data = json.dumps(payload).encode() if payload is not None else None
    with urllib.request.urlopen(req, data) as r:
        return json.load(r)

def main():
    # 1. Live head of the base branch.
    base = call("GET", f"/git/ref/heads/{BASE_BRANCH}")
    head = base["object"]["sha"]
    print("base head:", head)

    # 2. Create blobs.
    entries = []
    for repo_path, local_path in FILES:
        with open(local_path, "rb") as f:
            content = f.read()
        blob = call("POST", "/git/blobs", {
            "content": base64.b64encode(content).decode(), "encoding": "base64"})
        print(f"blob {repo_path}: {blob['sha'][:10]} ({len(content)} B)")
        entries.append({"path": repo_path, "mode": "100644",
                        "type": "blob", "sha": blob["sha"]})

    # 3. Tree on the base tree.
    commit = call("GET", f"/git/commits/{head}")
    tree = call("POST", "/git/trees", {
        "base_tree": commit["tree"]["sha"], "tree": entries})
    print("tree:", tree["sha"])

    # 4. Commit.
    new_commit = call("POST", "/git/commits", {
        "message": ("docs: full book re-sweep — 4 new finds, 12 corrections, "
                    "12 hard ones x commercial games, Foley search\n\n"
                    "Mars's order (2026-11-20 ~22:21): find everyone we're "
                    "still missing from the books. Stream 1 re-read all six "
                    "Off the Top Rope books in full text: 4 new real-person "
                    "characters with no model (The Repetition/Warhol, The "
                    "Thinker/Rodin, Iron Tusk/LOD-Hawk, The Dad/John Cena "
                    "Sr.) + 12 contradictions incl. Mangle IS Jack Slade "
                    "(the Terry Funk hunt as a separate character is "
                    "invalid) and Hall Nighter HBK resolved by the text. "
                    "Stream 2: only 4 of the 12 hard ones appear in any "
                    "commercial game; ASAP Rocky (NFS Unbound) is the only "
                    "feasible pull. Stream 3: Mars's own Foley models NOT "
                    "FOUND anywhere searched (Drive unsearched — connector "
                    "not connected)."),
        "tree": tree["sha"], "parents": [head]})
    print("commit:", new_commit["sha"])

    # 5. Branch.
    ref = call("POST", "/git/refs", {
        "ref": f"refs/heads/{BRANCH}", "sha": new_commit["sha"]})
    print("branch:", ref["ref"])

    # 6. PR vs muse/web-upgrade (NO merge).
    pr = call("POST", "/pulls", {
        "title": "docs: full book re-sweep — 4 new finds, 12 corrections, 12 hard ones, Foley search",
        "head": BRANCH, "base": BASE_BRANCH,
        "body": ("Mars's order (2026-11-20 ~22:21): find everyone we're still "
                 "missing from the books — real-life counterparts we haven't "
                 "gotten yet, findable in commercial games, wrestling games, "
                 "modding communities, and all over the place.\n\n"
                 "**4 new finds** (all model-less): The Repetition → Andy Warhol, "
                 "The Thinker → Auguste Rodin, Iron Tusk → Legion of Doom / Road "
                 "Warrior Hawk (Mars confirms Hawk), The Dad / Mr. Ford → John Cena Sr.\n\n"
                 "**12 contradictions/corrections**, incl. Mangle IS Jack Slade in a "
                 "mask (the Terry Funk hunt as a separate character is invalid — "
                 "Funk is a Mangle attire for Slade, Mars's call) and Hall Nighter "
                 "HBK vs Scott Hall RESOLVED by the text itself (no longer needs Mars's ruling).\n\n"
                 "**12 hard ones × commercial games:** only 4 appear in any game; "
                 "ASAP Rocky (NFS Unbound, Frosty → FBX) is the only feasible pull today; "
                 "Terrence Howard (Iron Man 2008) is hard; Kodak Black (GTA VI) is "
                 "blocked/long-term; 8 have no commercial-games route at all.\n\n"
                 "**Mars's own Foley models: NOT FOUND** — all 185 mhvnsnt repos, "
                 "Steam Workshop (0 uploads), PWM (0 uploads), GameBanana, itch.io, "
                 "ko-fi, Nexus, SmackTalks checked. Google Drive could not be searched "
                 "(connector not connected) — the #1 remaining place.\n\n"
                 "**10 uncertain awaiting Mars:** the 9 originals (new evidence recorded) "
                 "+ Finxsse → Eddie Guerrero + Brock Lesnar (style basis — does style-basis count?).\n\n"
                 "Files: RESWEEP_REPORT.md (synthesis) + resweep/STREAM1_NEW_FINDS.md + "
                 "STREAM2_COMMERCIAL_GAMES.md + STREAM3_FOLEY_MODELS.md (full evidence).")})
    print("PR #:", pr["number"], pr["html_url"])
    print("mergeable:", pr.get("mergeable"), "state:", pr.get("state"))

    # 7. Verify blobs live.
    for repo_path, _ in FILES:
        check = call("GET", f"/contents/{repo_path}?ref={BRANCH}")
        print("verified:", check["path"], check["size"], "bytes")
    print("DONE")

if __name__ == "__main__":
    main()
