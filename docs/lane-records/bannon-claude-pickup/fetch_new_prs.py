import json, subprocess, urllib.request
tok = subprocess.check_output(["grep", "^GITHUB_PERSONAL_ACCESS_TOKEN=", "/home/hatch/workspace/mpersona-scaffold/.env"]).decode().strip().split("=",1)[1].strip('"').strip()
def api(path):
    req = urllib.request.Request("https://api.github.com"+path, headers={"Authorization":"token "+tok,"Accept":"application/vnd.github+json","User-Agent":"bannon-claude-pickup-pass3"})
    with urllib.request.urlopen(req, timeout=60) as r:
        return json.loads(r.read())
recheck={o["number"]:o for o in json.load(open("prs_recheck.json"))}
enum=json.load(open("prs_enum.json"))
for n in (205,206,207,208,209):
    p=recheck[n]
    files=api(f"/repos/mhvnsnt/Bannon/pulls/{n}/files?per_page=100")
    fn=[f["filename"] for f in files]
    enum.append({"number":n,"title":p["title"],"base":p["base"],"base_sha":p["base_sha"],"head_ref":p["head_ref"],"head_sha":p["head_sha"],"mergeable":None,"draft":p.get("draft"),"file_count":len(fn),"touches_html":"BANNON_v150.html" in fn,"touches_src":"BANNON_v150.src.html" in fn,"files":fn})
    print(n, "|", p["head_ref"], "|", p["head_sha"][:8], "|", len(fn), "files", "| html" if "BANNON_v150.html" in fn else "", "| src" if "BANNON_v150.src.html" in fn else "", "|", p["title"][:90])
json.dump(enum, open("prs_enum.json","w"), indent=1)
print("enum now", len(enum), "entries")
