import json, os, base64, urllib.request, urllib.error

env = open(os.path.expanduser("~/workspace/mpersona-scaffold/.env")).read()
import re
tok = re.search(r"GITHUB_PERSONAL_ACCESS_TOKEN=([^\s'\"]+)", env).group(1)
BASE = "https://api.github.com/repos/mhvnsnt/Bannon"
BRANCH = "muse/v2-playtest-fixes"

def api(url, method="GET", data=None):
    body = json.dumps(data).encode() if data is not None else None
    req = urllib.request.Request(url, data=body, method=method, headers={
        'Authorization': 'Bearer '+tok,
        'Accept': 'application/vnd.github+json',
        'X-GitHub-Api-Version': '2022-11-28',
        'User-Agent': 'bannon-v2-playtest',
        'Content-Type': 'application/json'})
    try:
        with urllib.request.urlopen(req, timeout=300) as r:
            return json.load(r)
    except urllib.error.HTTPError as e:
        raise SystemExit("HTTP %d %s %s: %s" % (e.code, method, url, e.read()[:500]))

# 1. current branch head + tree
br = api(BASE+"/branches/"+BRANCH)
head = br["commit"]["sha"]
commit = api(BASE+"/git/commits/"+head)
base_tree = commit["tree"]["sha"]
print("branch head", head[:12], "tree", base_tree[:12])
# 2. blobs (only the two HTML files changed; index.html redirect is unchanged)
files = [("BANNON_v150.html", "fixed_BANNON_v150.html"),
         ("BANNON_v150.src.html", "fixed_BANNON_v150.src.html")]
entries = []
for repo_path, local in files:
    content = open(local, "rb").read()
    blob = api(BASE+"/git/blobs", "POST",
               {"content": base64.b64encode(content).decode(), "encoding": "base64"})
    print(repo_path, len(content), "blob", blob["sha"][:12])
    entries.append({"path": repo_path, "mode": "100644", "type": "blob", "sha": blob["sha"]})
# 3. tree
tree = api(BASE+"/git/trees", "POST", {"base_tree": base_tree, "tree": entries})
print("tree", tree["sha"][:12])
# 4. commit
msg = ("V2 playtest: watchdog + downed safety run on the wall clock, not game dt\n\n"
       "The game loop clamps dt to 0.05s, so at 1fps game time runs 20x slow: a 6s\n"
       "game-time watchdog is 2 real minutes on a slow rig, and the 8s downed safety\n"
       "is nearly 3 minutes. Playtest runs 4-5 proved it — P1 stayed 'down' for 170s+\n"
       "with the safety armed but its game-time clock barely moving. A watchdog guards\n"
       "the player's real-time experience, so both accumulators now use performance.now.\n"
       "On a real phone (60fps) game time == real time, so this changes nothing there.\n")
new_commit = api(BASE+"/git/commits", "POST",
                 {"message": msg, "tree": tree["sha"], "parents": [head]})
print("commit", new_commit["sha"])
# 5. move the branch ref
api(BASE+"/git/refs/heads/"+BRANCH, "PATCH", {"sha": new_commit["sha"], "force": False})
print("branch updated")
json.dump({"commit": new_commit["sha"], "tree": tree["sha"], "parent": head},
          open("land_followup4_results.json", "w"), indent=2)
print("saved land_followup4_results.json")
