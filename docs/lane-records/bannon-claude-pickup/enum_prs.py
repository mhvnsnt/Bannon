import json, os, subprocess, urllib.request

tok = subprocess.check_output(
    ["grep", "^GITHUB_PERSONAL_ACCESS_TOKEN=", "/home/hatch/workspace/mpersona-scaffold/.env"]
).decode().strip().split("=", 1)[1].strip('"').strip()

def api(path):
    req = urllib.request.Request(
        "https://api.github.com" + path,
        headers={"Authorization": "token " + tok, "Accept": "application/vnd.github+json",
                 "User-Agent": "bannon-claude-pickup-pass3"})
    with urllib.request.urlopen(req, timeout=60) as r:
        return json.loads(r.read()), r.headers.get("Link", "")

prs = []
page = 1
while True:
    data, link = api(f"/repos/mhvnsnt/Bannon/pulls?state=open&per_page=100&page={page}")
    prs.extend(data)
    if '"next"' not in link:
        break
    page += 1
print("total open PRs:", len(prs))

out = []
for p in prs:
    files, _ = api(f"/repos/mhvnsnt/Bannon/pulls/{p['number']}/files?per_page=100")
    fnames = [f["filename"] for f in files]
    out.append({
        "number": p["number"], "title": p["title"],
        "base": p["base"]["ref"], "base_sha": p["base"]["sha"],
        "head_ref": p["head"]["ref"], "head_sha": p["head"]["sha"],
        "mergeable": p.get("mergeable"), "draft": p.get("draft"),
        "file_count": len(fnames),
        "touches_html": "BANNON_v150.html" in fnames,
        "touches_src": "BANNON_v150.src.html" in fnames,
        "files": fnames,
    })
with open("prs_enum.json", "w") as f:
    json.dump(out, f, indent=1)
for o in sorted(out, key=lambda x: x["number"]):
    print(o["number"], "|", o["base"], "|", o["head_ref"], "|", o["file_count"], "files",
          "| html" if o["touches_html"] else "", "| src" if o["touches_src"] else "", "|", o["title"][:80])
