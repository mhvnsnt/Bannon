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
msg = ("V2 playtest: move grapple watchdog to a final brick (base update is dead code)\n\n"
       "Playtest run 3 proved the watchdog from the first commit never ran: a stage-2\n"
       "hold lasted 30s+ with no input and never resolved. Root cause: the base\n"
       "Fighter.prototype.update (line 5044) is superseded by later bricks that\n"
       "redefine update — 25 definitions in the file — so code placed in the base\n"
       "update is dead. The watchdog moves to a brick at the end of the file that\n"
       "wraps the LIVE update, whatever it is by then. It also uses its own\n"
       "accumulator (_gwT, reset on stage change) instead of stateTime, which stage\n"
       "transitions reset. Same behavior: stage 2/3 auto-delivers after 6s of game\n"
       "time in one stage, stage 1 breaks apart.\n")
new_commit = api(BASE+"/git/commits", "POST",
                 {"message": msg, "tree": tree["sha"], "parents": [head]})
print("commit", new_commit["sha"])
# 5. move the branch ref
api(BASE+"/git/refs/heads/"+BRANCH, "PATCH", {"sha": new_commit["sha"], "force": False})
print("branch updated")
json.dump({"commit": new_commit["sha"], "tree": tree["sha"], "parent": head},
          open("land_followup_results.json", "w"), indent=2)
print("saved land_followup_results.json")
