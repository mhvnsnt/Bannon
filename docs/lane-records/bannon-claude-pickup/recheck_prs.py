import json, subprocess, urllib.request
tok = subprocess.check_output(["grep", "^GITHUB_PERSONAL_ACCESS_TOKEN=", "/home/hatch/workspace/mpersona-scaffold/.env"]).decode().strip().split("=",1)[1].strip('"').strip()
def api(path):
    req = urllib.request.Request("https://api.github.com"+path, headers={"Authorization":"token "+tok,"Accept":"application/vnd.github+json","User-Agent":"bannon-claude-pickup-pass3-recheck"})
    with urllib.request.urlopen(req, timeout=60) as r:
        return json.loads(r.read()), r.headers.get("Link","")
prs=[]; page=1
while True:
    data, link = api(f"/repos/mhvnsnt/Bannon/pulls?state=open&per_page=100&page={page}")
    prs.extend(data)
    if '"next"' not in link: break
    page+=1
print("total open PRs:", len(prs))
old={o["number"]:o for o in json.load(open("prs_enum.json"))}
newnums=set(); changed=[]
for p in prs:
    n=p["number"]; newnums.add(n)
    o=old.get(n)
    if o is None:
        print("NEW PR:", n, p["base"]["ref"], p["head"]["ref"], p["head"]["sha"][:8], "|", p["title"][:90])
    elif o["head_sha"]!=p["head"]["sha"] or o["base"]!=p["base"]["ref"]:
        print("CHANGED PR:", n, "base", o["base"],"->",p["base"]["ref"], "head", o["head_sha"][:8],"->",p["head"]["sha"][:8], "|", p["title"][:70])
        changed.append(n)
for n in sorted(set(old)-newnums):
    print("CLOSED/MISSING PR:", n, old[n]["base"], old[n]["head_ref"], "|", old[n]["title"][:70])
print("changed:", changed)
json.dump([{"number":p["number"],"title":p["title"],"base":p["base"]["ref"],"base_sha":p["base"]["sha"],"head_ref":p["head"]["ref"],"head_sha":p["head"]["sha"],"draft":p.get("draft")} for p in prs], open("prs_recheck.json","w"), indent=1)
