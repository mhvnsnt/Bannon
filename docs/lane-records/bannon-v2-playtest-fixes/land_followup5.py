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

br = api(BASE+"/branches/"+BRANCH)
head = br["commit"]["sha"]
commit = api(BASE+"/git/commits/"+head)
base_tree = commit["tree"]["sha"]
print("branch head", head[:12], "tree", base_tree[:12])
files = [("BANNON_v150.html", "fixed_BANNON_v150.html"),
         ("BANNON_v150.src.html", "fixed_BANNON_v150.src.html")]
entries = []
for repo_path, local in files:
    content = open(local, "rb").read()
    blob = api(BASE+"/git/blobs", "POST",
               {"content": base64.b64encode(content).decode(), "encoding": "base64"})
    print(repo_path, len(content), "blob", blob["sha"][:12])
    entries.append({"path": repo_path, "mode": "100644", "type": "blob", "sha": blob["sha"]})
tree = api(BASE+"/git/trees", "POST", {"base_tree": base_tree, "tree": entries})
print("tree", tree["sha"][:12])
msg = ("V2 playtest: AI reversal rolls once per attack, not once per 90ms tick\n\n"
       "Run 7 proved it: both of P1's attacks were reversed (announce showed\n"
       "REVERSAL!, P1 went to 'stumble', registerHit never fired, 0 damage).\n"
       "The reversal brick's setInterval runs on REAL time (90ms) while the attack\n"
       "runs on GAME time (dt clamped to 0.05s), so at 1fps the 0.10-0.40 phase\n"
       "window lasts 2-3 real seconds and the CPU rolled ~25 times per attack —\n"
       "about a 95% reversal rate. On a 60fps phone the window lasts ~0.13s\n"
       "(1-2 rolls, ~11-21%). One roll per attack is frame-rate independent and\n"
       "matches the phone behaviour; the per-attack marker clears when the attack\n"
       "ends so the next attack gets a fresh roll.\n")
new_commit = api(BASE+"/git/commits", "POST",
                 {"message": msg, "tree": tree["sha"], "parents": [head]})
print("commit", new_commit["sha"])
api(BASE+"/git/refs/heads/"+BRANCH, "PATCH", {"sha": new_commit["sha"], "force": False})
print("branch updated")
json.dump({"commit": new_commit["sha"], "tree": tree["sha"], "parent": head},
          open("land_followup5_results.json", "w"), indent=2)
print("saved land_followup5_results.json")
