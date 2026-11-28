import json, subprocess, sys, base64

def api(path):
    r = subprocess.run(["gh","api",path], capture_output=True, text=True)
    if r.returncode != 0:
        print("API FAIL", path, r.stdout[:200], r.stderr[:200]); sys.exit(1)
    return json.loads(r.stdout)

REPO="repos/mhvnsnt/Bannon"
PR_HEAD="6e520a1c23ba8138d171f8e7cc532b5f97a90c70"
MERGE="63e7c58b7e191acbade35ca8895aa5d212661b2f"
CUR="cd5e8fdee1b2dd674321d5555dafb130804f656e"
for p in ["src/modules/BANNON_AUDIO_2K26.js","src/modules/manifest.json"]:
    for ref,label in [(PR_HEAD,"pr-head"),(MERGE,"merge"),(CUR,"cur-head")]:
        d = api(f"{REPO}/contents/{p}?ref={ref}")
        print(f"{p} [{label}] sha={d['sha']} size={d['size']}")
# dist: fetch merged version, check v5 module content present
d = api(f"{REPO}/contents/BANNON_v150.html?ref={MERGE}")
print("dist@merge sha", d["sha"], "size", d["size"])
# contents API returns base64 for files < 1MB; dist is ~3.8MB -> need blob API
blob = api(f"{REPO}/git/blobs/{d['sha']}")
content = base64.b64decode(blob["content"]).decode("utf-8", "replace")
for needle in ["comm_29","comm_36","theme_2k26_21","theme_2k26_30","BANNON_AUDIO_2K26"]:
    print(f"dist@merge contains {needle}: {needle in content}")
# also check the v5 module file content matches local repo-files-v5 copy
loc = open("repo-files-v5/src/modules/BANNON_AUDIO_2K26.js","rb").read()
d2 = api(f"{REPO}/contents/src/modules/BANNON_AUDIO_2K26.js?ref={MERGE}")
blob2 = api(f"{REPO}/git/blobs/{d2['sha']}")
remote = base64.b64decode(blob2["content"])
print("module@merge == local v5 build:", remote == loc, "sizes:", len(remote), len(loc))
# manifest rows on merge
d3 = api(f"{REPO}/contents/assets/audio/2k26/clips-manifest.json?ref={MERGE}")
blob3 = api(f"{REPO}/git/blobs/{d3['sha']}")
man = json.loads(base64.b64decode(blob3["content"]))
rows = man if isinstance(man, list) else man.get("clips") or man.get("rows") or []
print("manifest@merge rows:", len(rows))
